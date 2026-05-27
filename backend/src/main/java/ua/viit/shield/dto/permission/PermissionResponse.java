package ua.viit.shield.dto.permission;

import ua.viit.shield.model.enums.PermissionAction;

public record PermissionResponse(
        Long id,
        Long subjectId,
        String subjectName,
        Long resourceId,
        String resourceName,
        PermissionAction action,
        boolean granted
) {}
