package ua.viit.shield.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.viit.shield.dto.system.SystemRequest;
import ua.viit.shield.dto.system.SystemResponse;
import ua.viit.shield.service.AccessSystemService;

import java.util.List;

@RestController
@RequestMapping("/api/systems")
@RequiredArgsConstructor
public class SystemController {

    private final AccessSystemService systemService;

    @GetMapping
    public List<SystemResponse> list() {
        return systemService.list();
    }

    @GetMapping("/{id}")
    public SystemResponse get(@PathVariable Long id) {
        return systemService.get(id);
    }

    @PostMapping
    public SystemResponse create(@Valid @RequestBody SystemRequest req) {
        return systemService.create(req);
    }

    @PutMapping("/{id}")
    public SystemResponse update(@PathVariable Long id, @Valid @RequestBody SystemRequest req) {
        return systemService.update(id, req);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        systemService.delete(id);
    }
}
