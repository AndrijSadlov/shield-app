package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.dto.resource.ResourceRequest;
import ua.viit.shield.dto.resource.ResourceResponse;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.Resource;
import ua.viit.shield.repository.ResourceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final SecurityHelper sec;

    @Transactional(readOnly = true)
    public List<ResourceResponse> list(Long systemId) {
        sec.ownedSystem(systemId);
        return resourceRepository.findAllBySystemIdOrderByName(systemId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ResourceResponse create(Long systemId, ResourceRequest req) {
        AccessSystem system = sec.ownedSystem(systemId);
        Resource resource = Resource.builder()
                .system(system)
                .name(req.name())
                .description(req.description())
                .criticality(req.criticality())
                .build();
        return toResponse(resourceRepository.save(resource));
    }

    @Transactional
    public ResourceResponse update(Long systemId, Long rid, ResourceRequest req) {
        sec.ownedSystem(systemId);
        Resource resource = resourceRepository.findById(rid)
                .filter(r -> r.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ресурс не знайдено"));
        resource.setName(req.name());
        resource.setDescription(req.description());
        resource.setCriticality(req.criticality());
        return toResponse(resourceRepository.save(resource));
    }

    @Transactional
    public void delete(Long systemId, Long rid) {
        sec.ownedSystem(systemId);
        Resource resource = resourceRepository.findById(rid)
                .filter(r -> r.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ресурс не знайдено"));
        resourceRepository.delete(resource);
    }

    private ResourceResponse toResponse(Resource r) {
        return new ResourceResponse(r.getId(), r.getName(), r.getDescription(), r.getCriticality());
    }
}
