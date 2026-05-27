package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.viit.shield.dto.system.SystemRequest;
import ua.viit.shield.dto.system.SystemResponse;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.Assessment;
import ua.viit.shield.model.User;
import ua.viit.shield.repository.AccessSystemRepository;
import ua.viit.shield.repository.AssessmentRepository;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.ResourceRepository;
import ua.viit.shield.repository.SodConflictRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccessSystemService {

    private final AccessSystemRepository systemRepository;
    private final SubjectRepository subjectRepository;
    private final ResourceRepository resourceRepository;
    private final PermissionRepository permissionRepository;
    private final SodConflictRepository sodRepository;
    private final AssessmentRepository assessmentRepository;
    private final SecurityHelper sec;

    @Transactional(readOnly = true)
    public List<SystemResponse> list() {
        User user = sec.currentUser();
        return systemRepository.findAllByOwnerOrderByUpdatedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SystemResponse get(Long id) {
        return toResponse(sec.ownedSystem(id));
    }

    @Transactional
    public SystemResponse create(SystemRequest req) {
        AccessSystem system = AccessSystem.builder()
                .name(req.name())
                .description(req.description())
                .modelType(req.modelType())
                .owner(sec.currentUser())
                .build();
        return toResponse(systemRepository.save(system));
    }

    @Transactional
    public SystemResponse update(Long id, SystemRequest req) {
        AccessSystem system = sec.ownedSystem(id);
        system.setName(req.name());
        system.setDescription(req.description());
        system.setModelType(req.modelType());
        return toResponse(systemRepository.save(system));
    }

    @Transactional
    public void delete(Long id) {
        AccessSystem system = sec.ownedSystem(id);
        // Cascade-delete dependent rows manually since we don't use JPA cascade
        permissionRepository.deleteAll(permissionRepository.findAllBySystemId(id));
        sodRepository.deleteAll(sodRepository.findAllBySystemId(id));
        assessmentRepository.deleteAll(assessmentRepository.findAllBySystemIdOrderByCreatedAtDesc(id));
        resourceRepository.deleteAll(resourceRepository.findAllBySystemIdOrderByName(id));
        subjectRepository.deleteAll(subjectRepository.findAllBySystemIdOrderByName(id));
        systemRepository.delete(system);
    }

    private SystemResponse toResponse(AccessSystem s) {
        Assessment last = assessmentRepository.findFirstBySystemIdOrderByCreatedAtDesc(s.getId()).orElse(null);
        return new SystemResponse(
                s.getId(),
                s.getName(),
                s.getDescription(),
                s.getModelType(),
                s.getCreatedAt(),
                s.getUpdatedAt(),
                subjectRepository.countBySystemId(s.getId()),
                resourceRepository.countBySystemId(s.getId()),
                last == null ? null : last.getOverallScore(),
                last == null ? null : last.getResilienceLevel()
        );
    }
}
