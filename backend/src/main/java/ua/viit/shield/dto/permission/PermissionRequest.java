package ua.viit.shield.dto.permission;

import jakarta.validation.constraints.NotNull;
import ua.viit.shield.model.enums.PermissionAction;

public record PermissionRequest(
        @NotNull Long subjectId,
        @NotNull Long resourceId,
        @NotNull PermissionAction action,
        Boolean granted
) {}
