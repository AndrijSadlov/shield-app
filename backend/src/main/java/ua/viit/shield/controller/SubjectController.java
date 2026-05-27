package ua.viit.shield.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.viit.shield.dto.subject.SubjectRequest;
import ua.viit.shield.dto.subject.SubjectResponse;
import ua.viit.shield.service.SubjectService;

import java.util.List;

@RestController
@RequestMapping("/api/systems/{id}/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @GetMapping
    public List<SubjectResponse> list(@PathVariable Long id) {
        return subjectService.list(id);
    }

    @PostMapping
    public SubjectResponse create(@PathVariable Long id, @Valid @RequestBody SubjectRequest req) {
        return subjectService.create(id, req);
    }

    @PutMapping("/{sid}")
    public SubjectResponse update(@PathVariable Long id, @PathVariable Long sid, @Valid @RequestBody SubjectRequest req) {
        return subjectService.update(id, sid, req);
    }

    @DeleteMapping("/{sid}")
    public void delete(@PathVariable Long id, @PathVariable Long sid) {
        subjectService.delete(id, sid);
    }
}
