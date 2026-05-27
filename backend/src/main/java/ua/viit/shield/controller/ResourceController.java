package ua.viit.shield.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.viit.shield.dto.resource.ResourceRequest;
import ua.viit.shield.dto.resource.ResourceResponse;
import ua.viit.shield.service.ResourceService;

import java.util.List;

@RestController
@RequestMapping("/api/systems/{id}/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    @GetMapping
    public List<ResourceResponse> list(@PathVariable Long id) {
        return resourceService.list(id);
    }

    @PostMapping
    public ResourceResponse create(@PathVariable Long id, @Valid @RequestBody ResourceRequest req) {
        return resourceService.create(id, req);
    }

    @PutMapping("/{rid}")
    public ResourceResponse update(@PathVariable Long id, @PathVariable Long rid, @Valid @RequestBody ResourceRequest req) {
        return resourceService.update(id, rid, req);
    }

    @DeleteMapping("/{rid}")
    public void delete(@PathVariable Long id, @PathVariable Long rid) {
        resourceService.delete(id, rid);
    }
}
