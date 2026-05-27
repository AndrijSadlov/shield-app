package ua.viit.shield.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.viit.shield.dto.sod.SodConflictRequest;
import ua.viit.shield.dto.sod.SodConflictResponse;
import ua.viit.shield.service.SodConflictService;

import java.util.List;

@RestController
@RequestMapping("/api/systems/{id}/sod-conflicts")
@RequiredArgsConstructor
public class SodConflictController {

    private final SodConflictService sodService;

    @GetMapping
    public List<SodConflictResponse> list(@PathVariable Long id) {
        return sodService.list(id);
    }

    @PostMapping
    public SodConflictResponse create(@PathVariable Long id, @Valid @RequestBody SodConflictRequest req) {
        return sodService.create(id, req);
    }

    @DeleteMapping("/{cid}")
    public void delete(@PathVariable Long id, @PathVariable Long cid) {
        sodService.delete(id, cid);
    }
}
