package ua.viit.shield.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.viit.shield.dto.graph.EdgeDto;
import ua.viit.shield.dto.graph.GraphResponse;
import ua.viit.shield.dto.graph.NodeDto;
import ua.viit.shield.model.Permission;
import ua.viit.shield.model.Resource;
import ua.viit.shield.model.Subject;
import ua.viit.shield.repository.PermissionRepository;
import ua.viit.shield.repository.ResourceRepository;
import ua.viit.shield.repository.SubjectRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GraphService {

    private final SubjectRepository subjectRepository;
    private final ResourceRepository resourceRepository;
    private final PermissionRepository permissionRepository;
    private final SecurityHelper sec;

    @Transactional(readOnly = true)
    public GraphResponse build(Long systemId) {
        sec.ownedSystem(systemId);

        List<Subject> subjects = subjectRepository.findAllBySystemIdOrderByName(systemId);
        List<Resource> resources = resourceRepository.findAllBySystemIdOrderByName(systemId);
        List<Permission> permissions = permissionRepository.findAllBySystemIdAndGrantedTrue(systemId);

        List<NodeDto> nodes = new ArrayList<>();
        for (Subject s : subjects) {
            nodes.add(new NodeDto("s_" + s.getId(), s.getName(), "subject", s.getType(), null));
        }
        for (Resource r : resources) {
            nodes.add(new NodeDto("r_" + r.getId(), r.getName(), "resource", null, r.getCriticality()));
        }

        List<EdgeDto> edges = new ArrayList<>();
        for (Permission p : permissions) {
            edges.add(new EdgeDto(
                    "p_" + p.getId(),
                    "s_" + p.getSubject().getId(),
                    "r_" + p.getResource().getId(),
                    p.getAction().name()
            ));
        }
        // Role hierarchy edges
        for (Subject s : subjects) {
            if (s.getParentRole() != null) {
                edges.add(new EdgeDto(
                        "role_" + s.getParentRole().getId() + "_" + s.getId(),
                        "s_" + s.getId(),
                        "s_" + s.getParentRole().getId(),
                        "inherits"
                ));
            }
        }

        return new GraphResponse(nodes, edges);
    }
}
