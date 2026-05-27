package ua.viit.shield.assessment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.viit.shield.model.Permission;
import ua.viit.shield.model.SodConflict;
import ua.viit.shield.model.Subject;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.SodConflictRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.*;

/**
 * M3 — Порушення SoD.
 * Кількість суб'єктів які мають обидва права з несумісної пари.
 */
@Component
@RequiredArgsConstructor
public class SodViolationMetric implements MetricCalculator {

    private final SodConflictRepository sodRepository;
    private final PermissionRepository permissionRepository;
    private final SubjectRepository subjectRepository;

    @Override public String getCode() { return "M3"; }
    @Override public String getName() { return "Порушення SoD"; }
    @Override public double getWeight() { return 0.25; }

    @Override
    public MetricResult calculate(Long systemId) {
        List<SodConflict> rules = sodRepository.findAllBySystemId(systemId);
        List<Permission> perms = permissionRepository.findAllBySystemIdAndGrantedTrue(systemId);
        long totalSubjects = subjectRepository.countBySystemId(systemId);

        // Effective permissions: include inherited via parentRole chain
        Map<Long, Set<String>> effective = buildEffectivePermissions(systemId, perms);

        int violations = 0;
        List<Map<String, Object>> violatingSubjects = new ArrayList<>();

        for (SodConflict rule : rules) {
            String keyA = rule.getActionA().name() + ":" + rule.getResourceA().getId();
            String keyB = rule.getActionB().name() + ":" + rule.getResourceB().getId();

            for (Map.Entry<Long, Set<String>> e : effective.entrySet()) {
                if (e.getValue().contains(keyA) && e.getValue().contains(keyB)) {
                    violations++;
                    Subject s = subjectRepository.findById(e.getKey()).orElse(null);
                    Map<String, Object> v = new LinkedHashMap<>();
                    v.put("subject", s == null ? "?" : s.getName());
                    String desc = rule.getDescription() == null
                            ? rule.getActionA() + " на " + rule.getResourceA().getName()
                              + " ⨯ " + rule.getActionB() + " на " + rule.getResourceB().getName()
                            : rule.getDescription();
                    v.put("conflictDescription", desc);
                    violatingSubjects.add(v);
                }
            }
        }

        double denom = Math.max(rules.size() * Math.max(totalSubjects, 1L), 1L);
        double rawValue = violations / denom;
        double score = Math.min(violations * 20.0, 100.0) * getWeight();

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("totalRules", rules.size());
        details.put("violations", violations);
        details.put("violatingSubjects", violatingSubjects);

        return new MetricResult(rawValue, score, JsonHelper.toJson(details));
    }

    private Map<Long, Set<String>> buildEffectivePermissions(Long systemId, List<Permission> perms) {
        Map<Long, Set<String>> direct = new HashMap<>();
        for (Permission p : perms) {
            String key = p.getAction().name() + ":" + p.getResource().getId();
            direct.computeIfAbsent(p.getSubject().getId(), k -> new HashSet<>()).add(key);
        }

        // Inherit through parent roles
        List<Subject> subjects = subjectRepository.findAllBySystemIdOrderByName(systemId);
        Map<Long, Subject> byId = new HashMap<>();
        for (Subject s : subjects) byId.put(s.getId(), s);

        Map<Long, Set<String>> effective = new HashMap<>();
        for (Subject s : subjects) {
            Set<String> acc = new HashSet<>();
            Subject cursor = s;
            int safety = 0;
            while (cursor != null && safety++ < 32) {
                acc.addAll(direct.getOrDefault(cursor.getId(), Set.of()));
                cursor = cursor.getParentRole() == null ? null : byId.get(cursor.getParentRole().getId());
            }
            effective.put(s.getId(), acc);
        }
        return effective;
    }
}
