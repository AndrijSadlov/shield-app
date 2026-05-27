package ua.viit.shield.dto.system;

import ua.viit.shield.model.enums.AccessModelType;
import ua.viit.shield.model.enums.ResilienceLevel;

import java.time.LocalDateTime;

public record SystemResponse(
        Long id,
        String name,
        String description,
        AccessModelType modelType,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        long subjectsCount,
        long resourcesCount,
        Double lastScore,
        ResilienceLevel lastResilienceLevel
) {}
