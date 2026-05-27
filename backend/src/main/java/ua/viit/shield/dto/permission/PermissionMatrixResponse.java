package ua.viit.shield.dto.permission;

import ua.viit.shield.dto.resource.ResourceResponse;
import ua.viit.shield.dto.subject.SubjectResponse;
import ua.viit.shield.model.enums.PermissionAction;

import java.util.List;

public record PermissionMatrixResponse(
        List<SubjectResponse> subjects,
        List<ResourceResponse> resources,
        List<MatrixCell> cells
) {
    public record MatrixCell(
            Long subjectId,
            Long resourceId,
            PermissionAction action,
            boolean granted,
            Long permissionId
    ) {}
}
