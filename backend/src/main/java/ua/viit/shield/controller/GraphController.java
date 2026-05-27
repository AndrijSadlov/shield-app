package ua.viit.shield.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.viit.shield.dto.graph.GraphResponse;
import ua.viit.shield.service.GraphService;

@RestController
@RequestMapping("/api/systems/{id}/graph")
@RequiredArgsConstructor
public class GraphController {

    private final GraphService graphService;

    @GetMapping
    public GraphResponse get(@PathVariable Long id) {
        return graphService.build(id);
    }
}
