package ua.viit.shield.assessment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ua.viit.shield.model.Permission;
import ua.viit.shield.model.enums.PermissionAction;
import ua.viit.shield.repository.PermissionRepository;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * M1 — Надмірність привілеїв.
 * Частка прав ADMIN+DELETE серед усіх granted прав.
 */
@Component
@RequiredArgsConstructor
public class PrivilegeRedundancyMetric implements MetricCalculator {

    private final PermissionRepository permissionRepository;

    @Override public String getCode() { return "M1"; }
    @Override public String getName() { return "Надмірність привілеїв"; }
    @Override public double getWeight() { return 0.20; }

    @Override
    public MetricResult calculate(Long systemId) {
        List<Permission> perms = permissionRepository.findAllBySystemIdAndGrantedTrue(systemId);
        int total = perms.size();
        long adminDelete = perms.stream()
                .filter(p -> p.getAction() == PermissionAction.ADMIN || p.getAction() == PermissionAction.DELETE)
                .count();

        Set<String> redundantSubjects = new LinkedHashSet<>();
        perms.stream()
                .filter(p -> p.getAction() == PermissionAction.ADMIN || p.getAction() == PermissionAction.DELETE)
                .forEach(p -> redundantSubjects.add(p.getSubject().getName()));

        double rawValue = total == 0 ? 0.0 : (double) adminDelete / total;
        double score = rawValue * 100.0 * getWeight();

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("totalPermissions", total);
        details.put("adminDeleteCount", adminDelete);
        details.put("redundantSubjects", redundantSubjects);

        return new MetricResult(rawValue, score, JsonHelper.toJson(details));
    }
}
