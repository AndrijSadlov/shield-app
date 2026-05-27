package ua.viit.shield.assessment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.viit.shield.model.Permission;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * M5 — Відхилення від принципу мінімальних привілеїв.
 */
@Component
@RequiredArgsConstructor
public class LeastPrivilegeMetric implements MetricCalculator {

    private final PermissionRepository permissionRepository;
    private final SubjectRepository subjectRepository;

    private static final double BASELINE_IDEAL = 2.0;

    @Override public String getCode() { return "M5"; }
    @Override public String getName() { return "Відхилення від мінімальних привілеїв"; }
    @Override public double getWeight() { return 0.10; }

    @Override
    public MetricResult calculate(Long systemId) {
        List<Permission> perms = permissionRepository.findAllBySystemIdAndGrantedTrue(systemId);
        long totalSubjects = subjectRepository.countBySystemId(systemId);
        int totalPermissions = perms.size();

        double avg = totalSubjects == 0 ? 0.0 : (double) totalPermissions / totalSubjects;
        double deviation = Math.max(avg - BASELINE_IDEAL, 0.0);

        // Worst subjects by permission count
        Map<String, Long> bySubject = perms.stream()
                .collect(Collectors.groupingBy(p -> p.getSubject().getName(), Collectors.counting()));
        List<Map<String, Object>> worst = bySubject.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", e.getKey());
                    m.put("permCount", e.getValue());
                    return m;
                })
                .toList();

        double rawValue = deviation;
        double score = Math.min(deviation * 10.0, 100.0) * getWeight();

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("avgActionsPerSubject", round2(avg));
        details.put("baselineIdeal", BASELINE_IDEAL);
        details.put("deviation", round2(deviation));
        details.put("worstSubjects", worst);

        return new MetricResult(rawValue, score, JsonHelper.toJson(details));
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
