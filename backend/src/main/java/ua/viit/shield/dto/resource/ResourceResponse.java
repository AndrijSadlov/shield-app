package ua.viit.shield.dto.resource;

import ua.viit.shield.model.enums.ResourceCriticality;

public record ResourceResponse(
        Long id,
        String name,
        String description,
        ResourceCriticality criticality
) {}
