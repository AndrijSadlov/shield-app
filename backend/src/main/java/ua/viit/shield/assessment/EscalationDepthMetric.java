package ua.viit.shield.assessment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.viit.shield.model.Permission;
import ua.viit.shield.model.Subject;
import ua.viit.shield.model.enums.PermissionAction;
import ua.viit.shield.model.enums.SubjectType;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.*;

/**
 * M2 — Глибина ескалації привілеїв.
 * Найдовший шлях від USER через ланцюжок ролей до ресурсу з ADMIN правом.
 */
@Component
@RequiredArgsConstructor
public class EscalationDepthMetric implements MetricCalculator {

    private final SubjectRepository subjectRepository;
    private final PermissionRepository permissionRepository;

    @Override public String getCode() { return "M2"; }
    @Override public String getName() { return "Глибина ескалації привілеїв"; }
    @Override public double getWeight() { return 0.20; }

    @Override
    public MetricResult calculate(Long systemId) {
        List<Subject> subjects = subjectRepository.findAllBySystemIdOrderByName(systemId);
        List<Permission> permissions = permissionRepository.findAllBySystemIdAndGrantedTrue(systemId);

        // Build subject -> ADMIN permissions map
        Map<Long, List<Permission>> adminBySubject = new HashMap<>();
        for (Permission p : permissions) {
            if (p.getAction() == PermissionAction.ADMIN) {
                adminBySubject.computeIfAbsent(p.getSubject().getId(), k -> new ArrayList<>()).add(p);
            }
        }

        int maxDepth = 0;
        List<Map<String, Object>> escalationPaths = new ArrayList<>();

        for (Subject user : subjects) {
            if (user.getType() != SubjectType.USER) continue;

            // BFS through parentRole chain
            List<Subject> chain = new ArrayList<>();
            chain.add(user);
            Subject cursor = user.getParentRole();
            int safety = 0;
            while (cursor != null && safety++ < 32) {
                chain.add(cursor);
                cursor = cursor.getParentRole();
            }

            // For each subject in the chain, check ADMIN permissions
            for (int depth = 0; depth < chain.size(); depth++) {
                Subject node = chain.get(depth);
                List<Permission> admins = adminBySubject.getOrDefault(node.getId(), List.of());
                if (!admins.isEmpty()) {
                    int pathLen = depth; // 0 means direct, depth = number of role hops
                    if (pathLen > maxDepth) maxDepth = pathLen;
                    if (pathLen >= 1) {
                        Map<String, Object> p = new LinkedHashMap<>();
                        p.put("from", user.getName());
                        p.put("path", chain.subList(0, depth + 1).stream().map(Subject::getName).toList());
                        p.put("to", admins.get(0).getResource().getName());
                        escalationPaths.add(p);
                    }
                }
            }
        }

        double rawValue = maxDepth;
        double score = Math.min(maxDepth * 15.0, 100.0) * getWeight();

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("maxDepth", maxDepth);
        details.put("escalationPaths", escalationPaths);

        return new MetricResult(rawValue, score, JsonHelper.toJson(details));
    }
}
