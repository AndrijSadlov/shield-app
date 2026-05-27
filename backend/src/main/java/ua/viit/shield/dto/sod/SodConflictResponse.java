package ua.viit.shield.dto.sod;

import ua.viit.shield.model.enums.PermissionAction;

public record SodConflictResponse(
        Long id,
        PermissionAction actionA,
        Long resourceAId,
        String resourceAName,
        PermissionAction actionB,
        Long resourceBId,
        String resourceBName,
        String description
) {}
