package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.dto.permission.PermissionMatrixResponse;
import ua.viit.shield.dto.permission.PermissionRequest;
import ua.viit.shield.dto.permission.PermissionResponse;
import ua.viit.shield.dto.resource.ResourceResponse;
import ua.viit.shield.dto.subject.SubjectResponse;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.Permission;
import ua.viit.shield.model.Resource;
import ua.viit.shield.model.Subject;
import ua.viit.shield.model.enums.PermissionAction;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.ResourceRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final SubjectRepository subjectRepository;
    private final ResourceRepository resourceRepository;
    private final SecurityHelper sec;

    @Transactional(readOnly = true)
    public List<PermissionResponse> list(Long systemId) {
        sec.ownedSystem(systemId);
        return permissionRepository.findAllBySystemId(systemId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PermissionResponse create(Long systemId, PermissionRequest req) {
        AccessSystem system = sec.ownedSystem(systemId);
        Subject subject = subjectRepository.findById(req.subjectId())
                .filter(s -> s.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Суб'єкт не знайдено"));
        Resource resource = resourceRepository.findById(req.resourceId())
                .filter(r -> r.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ресурс не знайдено"));

        // Look for existing — toggle / update granted flag
        Permission existing = permissionRepository.findAllBySystemId(systemId).stream()
                .filter(p -> p.getSubject().getId().equals(subject.getId())
                        && p.getResource().getId().equals(resource.getId())
                        && p.getAction() == req.action())
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setGranted(req.granted() == null ? true : req.granted());
            return toResponse(permissionRepository.save(existing));
        }

        Permission permission = Permission.builder()
                .system(system)
                .subject(subject)
                .resource(resource)
                .action(req.action())
                .granted(req.granted() == null ? true : req.granted())
                .build();
        return toResponse(permissionRepository.save(permission));
    }

    @Transactional
    public void delete(Long systemId, Long pid) {
        sec.ownedSystem(systemId);
        Permission permission = permissionRepository.findById(pid)
                .filter(p -> p.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Право не знайдено"));
        permissionRepository.delete(permission);
    }

    @Transactional(readOnly = true)
    public PermissionMatrixResponse matrix(Long systemId) {
        sec.ownedSystem(systemId);
        List<Subject> subjects = subjectRepository.findAllBySystemIdOrderByName(systemId);
        List<Resource> resources = resourceRepository.findAllBySystemIdOrderByName(systemId);
        List<Permission> permissions = permissionRepository.findAllBySystemId(systemId);

        List<PermissionMatrixResponse.MatrixCell> cells = new ArrayList<>();
        for (Subject s : subjects) {
            for (Resource r : resources) {
                for (PermissionAction action : PermissionAction.values()) {
                    Permission p = permissions.stream()
                            .filter(x -> x.getSubject().getId().equals(s.getId())
                                    && x.getResource().getId().equals(r.getId())
                                    && x.getAction() == action)
                            .findFirst().orElse(null);
                    cells.add(new PermissionMatrixResponse.MatrixCell(
                            s.getId(), r.getId(), action,
                            p != null && p.isGranted(),
                            p == null ? null : p.getId()
                    ));
                }
            }
        }

        List<SubjectResponse> subjectDtos = subjects.stream()
                .map(s -> new SubjectResponse(
                        s.getId(), s.getName(), s.getType(), s.getDescription(),
                        s.getParentRole() == null ? null : s.getParentRole().getId(),
                        s.getParentRole() == null ? null : s.getParentRole().getName()))
                .toList();

        List<ResourceResponse> resourceDtos = resources.stream()
                .map(r -> new ResourceResponse(r.getId(), r.getName(), r.getDescription(), r.getCriticality()))
                .toList();

        return new PermissionMatrixResponse(subjectDtos, resourceDtos, cells);
    }

    private PermissionResponse toResponse(Permission p) {
        return new PermissionResponse(
                p.getId(),
                p.getSubject().getId(), p.getSubject().getName(),
                p.getResource().getId(), p.getResource().getName(),
                p.getAction(), p.isGranted()
        );
    }
}
