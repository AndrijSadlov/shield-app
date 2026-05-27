package ua.viit.shield.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.viit.shield.dto.assessment.AssessmentResponse;
import ua.viit.shield.service.AssessmentService;

import java.util.List;

@RestController
@RequestMapping("/api/systems/{id}")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    @PostMapping("/assess")
    public AssessmentResponse run(@PathVariable Long id) {
        return assessmentService.runAssessment(id);
    }

    @GetMapping("/assessments")
    public List<AssessmentResponse> list(@PathVariable Long id) {
        return assessmentService.list(id);
    }

    @GetMapping("/assessments/{aid}")
    public AssessmentResponse get(@PathVariable Long id, @PathVariable Long aid) {
        return assessmentService.get(id, aid);
    }
}
