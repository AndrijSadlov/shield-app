package ua.viit.shield.assessment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.viit.shield.model.Permission;
import ua.viit.shield.model.enums.PermissionAction;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * M6 — Індекс привілейованості. Частка суб'єктів з ADMIN правом.
 */
@Component
@RequiredArgsConstructor
public class PrivilegeIndexMetric implements MetricCalculator {

    private final PermissionRepository permissionRepository;
    private final SubjectRepository subjectRepository;

    @Override public String getCode() { return "M6"; }
    @Override public String getName() { return "Індекс привілейованості"; }
    @Override public double getWeight() { return 0.10; }

    @Override
    public MetricResult calculate(Long systemId) {
        List<Permission> perms = permissionRepository.findAllBySystemIdAndGrantedTrue(systemId);
        long totalSubjects = subjectRepository.countBySystemId(systemId);

        Set<Long> adminIds = new LinkedHashSet<>();
        Set<String> adminNames = new LinkedHashSet<>();
        for (Permission p : perms) {
            if (p.getAction() == PermissionAction.ADMIN) {
                adminIds.add(p.getSubject().getId());
                adminNames.add(p.getSubject().getName());
            }
        }

        double rawValue = totalSubjects == 0 ? 0.0 : (double) adminIds.size() / totalSubjects;
        double score = rawValue * 100.0 * getWeight();

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("adminSubjects", adminIds.size());
        details.put("totalSubjects", totalSubjects);
        details.put("adminSubjectNames", adminNames);

        return new MetricResult(rawValue, score, JsonHelper.toJson(details));
    }
}
