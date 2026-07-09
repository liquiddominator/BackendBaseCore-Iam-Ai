package com.solveria.iamservice.application.orchestration;

import com.solveria.core.iam.application.command.AssignPermissionsToRoleCommand;
import com.solveria.core.iam.application.usecase.AssignPermissionsToRoleUseCase;
import com.solveria.core.iam.domain.model.Role;
import com.solveria.core.shared.exceptions.EntityNotFoundException;
import com.solveria.core.shared.exceptions.SolverException;
import com.solveria.iamservice.application.dto.AssignPermissionsToRoleRequest;
import com.solveria.iamservice.application.dto.AssignPermissionsToRoleResponse;
import com.solveria.iamservice.application.exception.IamServiceException;
import com.solveria.iamservice.application.exception.LocalizedValidationException;
import com.solveria.iamservice.application.service.AuditTrailService;
import com.solveria.iamservice.infrastructure.persistence.repository.TenantPermissionRepository;
import com.solveria.iamservice.infrastructure.persistence.repository.TenantRoleRepository;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AssignPermissionsToRoleOrchestrator {

    private static final Logger log =
            LoggerFactory.getLogger(AssignPermissionsToRoleOrchestrator.class);

    private final AssignPermissionsToRoleUseCase assignPermissionsToRoleUseCase;
    private final TenantRoleRepository tenantRoleRepository;
    private final TenantPermissionRepository tenantPermissionRepository;
    private final AuditTrailService auditTrailService;

    public AssignPermissionsToRoleOrchestrator(
            AssignPermissionsToRoleUseCase assignPermissionsToRoleUseCase,
            TenantRoleRepository tenantRoleRepository,
            TenantPermissionRepository tenantPermissionRepository,
            AuditTrailService auditTrailService) {
        this.assignPermissionsToRoleUseCase = assignPermissionsToRoleUseCase;
        this.tenantRoleRepository = tenantRoleRepository;
        this.tenantPermissionRepository = tenantPermissionRepository;
        this.auditTrailService = auditTrailService;
    }

    public AssignPermissionsToRoleResponse execute(AssignPermissionsToRoleRequest request) {
        log.info(
                "event=IAM_ASSIGN_PERMISSIONS_REQUEST_RECEIVED tenantId={} roleId={} permissionIdsCount={}",
                request.tenantId(),
                request.roleId(),
                request.permissionIds() != null ? request.permissionIds().size() : 0);

        try {
            tenantRoleRepository
                    .findByIdAndTenantId(request.roleId(), request.tenantId())
                    .orElseThrow(
                            () -> new EntityNotFoundException("Role", request.roleId().toString()));

            Set<Long> permissionIds =
                    request.permissionIds() == null
                            ? Set.of()
                            : new HashSet<>(request.permissionIds());
            if (!permissionIds.isEmpty()) {
                int found =
                        tenantPermissionRepository
                                .findByIdInAndTenantId(permissionIds, request.tenantId())
                                .size();
                if (found != permissionIds.size()) {
                    throw new LocalizedValidationException("IAM_PERMISSIONS_NOT_FOUND_FOR_TENANT");
                }
            }

            AssignPermissionsToRoleCommand command =
                    new AssignPermissionsToRoleCommand(request.roleId(), request.permissionIds());

            Role role = assignPermissionsToRoleUseCase.execute(command);

            log.info("event=IAM_ASSIGN_PERMISSIONS_SUCCESS roleId={}", role.getId());
            auditTrailService.record(
                    "ROLE_PERMISSIONS_UPDATED",
                    "Role",
                    role.getId().toString(),
                    request.tenantId(),
                    "system");
            return mapToResponse(role);
        } catch (SolverException e) {
            log.error(
                    "event=IAM_ASSIGN_PERMISSIONS_ERROR errorCode={} roleId={}",
                    e.getCode(),
                    request.roleId(),
                    e);
            throw e;
        } catch (LocalizedValidationException e) {
            log.warn(
                    "event=IAM_ASSIGN_PERMISSIONS_VALIDATION_ERROR roleId={}", request.roleId(), e);
            throw e;
        } catch (Exception e) {
            log.error("event=IAM_ASSIGN_PERMISSIONS_ERROR roleId={}", request.roleId(), e);
            throw new IamServiceException("IAM_ASSIGN_PERMISSIONS_FAILED", null, e);
        }
    }

    private AssignPermissionsToRoleResponse mapToResponse(Role role) {
        return new AssignPermissionsToRoleResponse(
                role.getId(),
                role.getName(),
                role.getDescription(),
                role.getPermissionIds().stream().toList());
    }
}
