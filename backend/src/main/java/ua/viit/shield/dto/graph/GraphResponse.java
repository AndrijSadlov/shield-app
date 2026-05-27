package ua.viit.shield.dto.graph;

import java.util.List;

public record GraphResponse(
        List<NodeDto> nodes,
        List<EdgeDto> edges
) {}
