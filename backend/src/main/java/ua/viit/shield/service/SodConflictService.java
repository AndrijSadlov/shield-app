package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.dto.sod.SodConflictRequest;
import ua.viit.shield.dto.sod.SodConflictResponse;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.Resource;
import ua.viit.shield.model.SodConflict;
import ua.viit.shield.repository.ResourceRepository;
import ua.viit.shield.repository.SodConflictRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SodConflictService {

    private final SodConflictRepository sodRepository;
    private final ResourceRepository resourceRepository;
    private final SecurityHelper sec;

    @Transactional(readOnly = true)
    public List<SodConflictResponse> list(Long systemId) {
        sec.ownedSystem(systemId);
        return sodRepository.findAllBySystemId(systemId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SodConflictResponse create(Long systemId, SodConflictRequest req) {
        AccessSystem system = sec.ownedSystem(systemId);
        Resource ra = loadResource(req.resourceAId(), systemId);
        Resource rb = loadResource(req.resourceBId(), systemId);

        SodConflict conflict = SodConflict.builder()
                .system(system)
                .actionA(req.actionA())
                .resourceA(ra)
                .actionB(req.actionB())
                .resourceB(rb)
                .description(req.description())
                .build();
        return toResponse(sodRepository.save(conflict));
    }

    @Transactional
    public void delete(Long systemId, Long cid) {
        sec.ownedSystem(systemId);
        SodConflict conflict = sodRepository.findById(cid)
                .filter(c -> c.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Конфлікт не знайдено"));
        sodRepository.delete(conflict);
    }

    private Resource loadResource(Long rid, Long systemId) {
        return resourceRepository.findById(rid)
                .filter(r -> r.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ресурс не знайдено"));
    }

    private SodConflictResponse toResponse(SodConflict c) {
        return new SodConflictResponse(
                c.getId(),
                c.getActionA(), c.getResourceA().getId(), c.getResourceA().getName(),
                c.getActionB(), c.getResourceB().getId(), c.getResourceB().getName(),
                c.getDescription()
        );
    }
}
