package ua.viit.shield.dto.sod;

import jakarta.validation.constraints.NotNull;
import ua.viit.shield.model.enums.PermissionAction;

public record SodConflictRequest(
        @NotNull PermissionAction actionA,
        @NotNull Long resourceAId,
        @NotNull PermissionAction actionB,
        @NotNull Long resourceBId,
        String description
) {}
