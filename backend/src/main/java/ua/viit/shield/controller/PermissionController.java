package ua.viit.shield.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.viit.shield.dto.permission.PermissionMatrixResponse;
import ua.viit.shield.dto.permission.PermissionRequest;
import ua.viit.shield.dto.permission.PermissionResponse;
import ua.viit.shield.service.PermissionService;

import java.util.List;

@RestController
@RequestMapping("/api/systems/{id}/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    public List<PermissionResponse> list(@PathVariable Long id) {
        return permissionService.list(id);
    }

    @PostMapping
    public PermissionResponse create(@PathVariable Long id, @Valid @RequestBody PermissionRequest req) {
        return permissionService.create(id, req);
    }

    @DeleteMapping("/{pid}")
    public void delete(@PathVariable Long id, @PathVariable Long pid) {
        permissionService.delete(id, pid);
    }

    @GetMapping("/matrix")
    public PermissionMatrixResponse matrix(@PathVariable Long id) {
        return permissionService.matrix(id);
    }
}
