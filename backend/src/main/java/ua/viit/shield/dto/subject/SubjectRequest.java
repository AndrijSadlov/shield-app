package ua.viit.shield.dto.subject;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ua.viit.shield.model.enums.SubjectType;

public record SubjectRequest(
        @NotBlank String name,
        @NotNull SubjectType type,
        String description,
        Long parentRoleId
) {}
