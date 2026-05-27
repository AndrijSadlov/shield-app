package ua.viit.shield.dto.assessment;

public record AssessmentItemResponse(
        String metricCode,
        String metricName,
        double rawValue,
        double weight,
        double score,
        String details
) {}
