package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.dto.subject.SubjectRequest;
import ua.viit.shield.dto.subject.SubjectResponse;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.Subject;
import ua.viit.shield.repository.SubjectRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final SecurityHelper sec;

    @Transactional(readOnly = true)
    public List<SubjectResponse> list(Long systemId) {
        sec.ownedSystem(systemId);
        return subjectRepository.findAllBySystemIdOrderByName(systemId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SubjectResponse create(Long systemId, SubjectRequest req) {
        AccessSystem system = sec.ownedSystem(systemId);
        Subject parent = resolveParent(req.parentRoleId(), systemId);
        Subject subject = Subject.builder()
                .system(system)
                .name(req.name())
                .type(req.type())
                .description(req.description())
                .parentRole(parent)
                .build();
        return toResponse(subjectRepository.save(subject));
    }

    @Transactional
    public SubjectResponse update(Long systemId, Long sid, SubjectRequest req) {
        sec.ownedSystem(systemId);
        Subject subject = subjectRepository.findById(sid)
                .filter(s -> s.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Суб'єкт не знайдено"));
        subject.setName(req.name());
        subject.setType(req.type());
        subject.setDescription(req.description());
        if (req.parentRoleId() != null && req.parentRoleId().equals(sid)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Суб'єкт не може бути батьком сам собі");
        }
        subject.setParentRole(resolveParent(req.parentRoleId(), systemId));
        return toResponse(subjectRepository.save(subject));
    }

    @Transactional
    public void delete(Long systemId, Long sid) {
        sec.ownedSystem(systemId);
        Subject subject = subjectRepository.findById(sid)
                .filter(s -> s.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Суб'єкт не знайдено"));
        subjectRepository.delete(subject);
    }

    private Subject resolveParent(Long parentId, Long systemId) {
        if (parentId == null) return null;
        return subjectRepository.findById(parentId)
                .filter(s -> s.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Батьківську роль не знайдено"));
    }

    private SubjectResponse toResponse(Subject s) {
        return new SubjectResponse(
                s.getId(),
                s.getName(),
                s.getType(),
                s.getDescription(),
                s.getParentRole() == null ? null : s.getParentRole().getId(),
                s.getParentRole() == null ? null : s.getParentRole().getName()
        );
    }
}
