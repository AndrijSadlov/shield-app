package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.assessment.MetricCalculator;
import ua.viit.shield.assessment.MetricResult;
import ua.viit.shield.dto.assessment.AssessmentItemResponse;
import ua.viit.shield.dto.assessment.AssessmentResponse;
import ua.viit.shield.model.AccessSystem;
import ua.viit.shield.model.Assessment;
import ua.viit.shield.model.AssessmentItem;
import ua.viit.shield.model.enums.ResilienceLevel;
import ua.viit.shield.repository.AssessmentRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final List<MetricCalculator> calculators;
    private final AssessmentRepository assessmentRepository;
    private final SecurityHelper sec;

    @Transactional
    public AssessmentResponse runAssessment(Long systemId) {
        AccessSystem system = sec.ownedSystem(systemId);

        Assessment assessment = Assessment.builder()
                .system(system)
                .createdBy(sec.currentUser())
                .overallScore(0)
                .resilienceLevel(ResilienceLevel.HIGH)
                .build();

        List<AssessmentItem> items = new ArrayList<>();
        double totalPenalty = 0.0;

        List<MetricCalculator> sorted = calculators.stream()
                .sorted(Comparator.comparing(MetricCalculator::getCode))
                .toList();

        for (MetricCalculator calc : sorted) {
            MetricResult r = calc.calculate(systemId);
            AssessmentItem item = AssessmentItem.builder()
                    .assessment(assessment)
                    .metricCode(calc.getCode())
                    .metricName(calc.getName())
                    .rawValue(r.rawValue())
                    .weight(calc.getWeight())
                    .score(r.score())
                    .details(r.detailsJson())
                    .build();
            items.add(item);
            totalPenalty += r.score();
        }

        double overall = Math.max(0.0, Math.min(100.0, 100.0 - totalPenalty));
        ResilienceLevel level = overall >= 80 ? ResilienceLevel.HIGH
                : overall >= 50 ? ResilienceLevel.MEDIUM
                : ResilienceLevel.LOW;

        assessment.setOverallScore(round2(overall));
        assessment.setResilienceLevel(level);
        assessment.getItems().addAll(items);

        Assessment saved = assessmentRepository.save(assessment);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AssessmentResponse> list(Long systemId) {
        sec.ownedSystem(systemId);
        return assessmentRepository.findAllBySystemIdOrderByCreatedAtDesc(systemId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssessmentResponse get(Long systemId, Long aid) {
        sec.ownedSystem(systemId);
        Assessment a = assessmentRepository.findById(aid)
                .filter(x -> x.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Оцінювання не знайдено"));
        return toResponse(a);
    }

    private AssessmentResponse toResponse(Assessment a) {
        List<AssessmentItemResponse> items = a.getItems().stream()
                .sorted(Comparator.comparing(AssessmentItem::getMetricCode))
                .map(it -> new AssessmentItemResponse(
                        it.getMetricCode(), it.getMetricName(), round2(it.getRawValue()),
                        it.getWeight(), round2(it.getScore()), it.getDetails()))
                .toList();
        return new AssessmentResponse(
                a.getId(),
                a.getSystem().getId(),
                a.getSystem().getName(),
                round2(a.getOverallScore()),
                a.getResilienceLevel(),
                a.getCreatedAt(),
                a.getCreatedBy() == null ? null : a.getCreatedBy().getFullName(),
                items
        );
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
