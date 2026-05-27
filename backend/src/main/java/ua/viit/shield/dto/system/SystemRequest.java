package ua.viit.shield.dto.system;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ua.viit.shield.model.enums.AccessModelType;

public record SystemRequest(
        @NotBlank String name,
        String description,
        @NotNull AccessModelType modelType
) {}
