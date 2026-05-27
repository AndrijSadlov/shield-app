package ua.viit.shield.dto.subject;

import ua.viit.shield.model.enums.SubjectType;

public record SubjectResponse(
        Long id,
        String name,
        SubjectType type,
        String description,
        Long parentRoleId,
        String parentRoleName
) {}
