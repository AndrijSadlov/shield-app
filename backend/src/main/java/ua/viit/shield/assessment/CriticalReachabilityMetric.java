package ua.viit.shield.assessment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.viit.shield.model.Permission;
import ua.viit.shield.model.Resource;
import ua.viit.shield.model.Subject;
import ua.viit.shield.model.enums.ResourceCriticality;
import ua.viit.shield.model.enums.SubjectType;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.ResourceRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.*;

/**
 * M4 — Зв'язність критичних ресурсів.
 * Скільки USER суб'єктів можуть досягти CRITICAL ресурсу.
 */
@Component
@RequiredArgsConstructor
public class CriticalReachabilityMetric implements MetricCalculator {

    private final ResourceRepository resourceRepository;
    private final SubjectRepository subjectRepository;
    private final PermissionRepository permissionRepository;

    @Override public String getCode() { return "M4"; }
    @Override public String getName() { return "Зв'язність критичних ресурсів"; }
    @Override public double getWeight() { return 0.15; }

    @Override
    public MetricResult calculate(Long systemId) {
        List<Resource> critical = resourceRepository.findAllBySystemIdOrderByName(systemId).stream()
                .filter(r -> r.getCriticality() == ResourceCriticality.CRITICAL)
                .toList();
        List<Subject> subjects = subjectRepository.findAllBySystemIdOrderByName(systemId);
        List<Permission> perms = permissionRepository.findAllBySystemIdAndGrantedTrue(systemId);

        long totalUsers = subjects.stream().filter(s -> s.getType() == SubjectType.USER).count();

        // Build subject -> set of resource IDs (direct + inherited)
        Map<Long, Subject> byId = new HashMap<>();
        for (Subject s : subjects) byId.put(s.getId(), s);

        Map<Long, Set<Long>> directResourceAccess = new HashMap<>();
        for (Permission p : perms) {
            directResourceAccess.computeIfAbsent(p.getSubject().getId(), k -> new HashSet<>()).add(p.getResource().getId());
        }

        Map<Long, Set<Long>> effective = new HashMap<>();
        for (Subject s : subjects) {
            Set<Long> acc = new HashSet<>();
            Subject cursor = s;
            int safety = 0;
            while (cursor != null && safety++ < 32) {
                acc.addAll(directResourceAccess.getOrDefault(cursor.getId(), Set.of()));
                cursor = cursor.getParentRole() == null ? null : byId.get(cursor.getParentRole().getId());
            }
            effective.put(s.getId(), acc);
        }

        Set<Long> reachableUsers = new HashSet<>();
        Map<String, List<String>> accessMap = new LinkedHashMap<>();
        for (Resource r : critical) {
            List<String> users = new ArrayList<>();
            for (Subject s : subjects) {
                if (s.getType() == SubjectType.USER && effective.getOrDefault(s.getId(), Set.of()).contains(r.getId())) {
                    reachableUsers.add(s.getId());
                    users.add(s.getName());
                }
            }
            accessMap.put(r.getName(), users);
        }

        double rawValue = totalUsers == 0 ? 0.0 : (double) reachableUsers.size() / totalUsers;
        double score = rawValue * 100.0 * getWeight();

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("criticalResources", critical.stream().map(Resource::getName).toList());
        details.put("reachableCount", reachableUsers.size());
        details.put("totalUsers", totalUsers);
        details.put("accessMap", accessMap);

        return new MetricResult(rawValue, score, JsonHelper.toJson(details));
    }
}
