package ua.viit.shield.dto.resource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ua.viit.shield.model.enums.ResourceCriticality;

public record ResourceRequest(
        @NotBlank String name,
        String description,
        @NotNull ResourceCriticality criticality
) {}
