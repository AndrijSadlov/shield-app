package ua.viit.shield.dto.graph;

import ua.viit.shield.model.enums.ResourceCriticality;
import ua.viit.shield.model.enums.SubjectType;

public record NodeDto(
        String id,
        String label,
        String type,
        SubjectType subjectType,
        ResourceCriticality criticality
) {}
