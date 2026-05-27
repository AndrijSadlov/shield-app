package ua.viit.shield.dto.graph;

public record EdgeDto(
        String id,
        String source,
        String target,
        String label
) {}
