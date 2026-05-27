package ua.viit.shield.dto.assessment;

import ua.viit.shield.model.enums.ResilienceLevel;

import java.time.LocalDateTime;
import java.util.List;

public record AssessmentResponse(
        Long id,
        Long systemId,
        String systemName,
        double overallScore,
        ResilienceLevel resilienceLevel,
        LocalDateTime createdAt,
        String createdByName,
        List<AssessmentItemResponse> items
) {}
