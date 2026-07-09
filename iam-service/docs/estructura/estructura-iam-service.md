# Estructura de IAM Service

Estructura actual de `iam-service`, incluyendo configuracion, codigo fuente, recursos, pruebas y documentacion operativa.

Se excluyen artefactos generados (`target/`) y metadata local del wrapper o del IDE (`.git/`, `.mvn/`).

```text
iam-service/
|-- .dockerignore
|-- .gitignore
|-- Dockerfile
|-- docker-compose.yml
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
|-- docs/
|   |-- descripcion-iam-service.md
|   |-- api/
|   |   `-- endpoints-iam-service.md
|   |-- arquitectura/
|   |   `-- arquitectura-iam-service.md
|   |-- db/
|   |   |-- migraciones-iam-service.md
|   |   |-- schema-postgresql-consolidado.txt
|   |   `-- script-postgresql-consolidado.md
|   |-- ejecucion/
|   |   `-- guia-ejecucion-iam-service.md
|   `-- estructura/
|       `-- estructura-iam-service.md
`-- src/
    |-- main/
    |   |-- java/
    |   |   `-- com/solveria/iamservice/
    |   |       |-- IamServiceApplication.java
    |   |       |-- api/
    |   |       |   |-- exception/
    |   |       |   |   |-- ErrorCodes.java
    |   |       |   |   |-- GlobalExceptionHandler.java
    |   |       |   |   `-- dto/
    |   |       |   |       `-- ApiErrorResponse.java
    |   |       |   `-- rest/
    |   |       |       |-- AssignPermissionsToRoleController.java
    |   |       |       |-- AuthController.java
    |   |       |       |-- BranchController.java
    |   |       |       |-- PermissionController.java
    |   |       |       |-- RoleController.java
    |   |       |       `-- UserController.java
    |   |       |-- application/
    |   |       |   |-- dto/
    |   |       |   |   |-- AssignPermissionsToRoleRequest.java
    |   |       |   |   |-- AssignPermissionsToRoleResponse.java
    |   |       |   |   |-- AuthTokenResponse.java
    |   |       |   |   |-- BranchResponse.java
    |   |       |   |   |-- CreateBranchRequest.java
    |   |       |   |   |-- CreateRoleRequest.java
    |   |       |   |   |-- CreateUserRequest.java
    |   |       |   |   |-- LoginRequest.java
    |   |       |   |   |-- LogoutRequest.java
    |   |       |   |   |-- PermissionIdsRequest.java
    |   |       |   |   |-- PermissionResponse.java
    |   |       |   |   |-- RefreshTokenRequest.java
    |   |       |   |   |-- RoleResponse.java
    |   |       |   |   |-- UpdateUserRequest.java
    |   |       |   |   |-- UserResponse.java
    |   |       |   |   `-- UserScopeResponse.java
    |   |       |   |-- exception/
    |   |       |   |   |-- AuthServiceException.java
    |   |       |   |   |-- LocalizedAccessDeniedException.java
    |   |       |   |   |-- IamServiceException.java
    |   |       |   |   `-- LocalizedValidationException.java
    |   |       |   |-- model/
    |   |       |   |   |-- IamConstants.java
    |   |       |   |   `-- UserScopeType.java
    |   |       |   |-- orchestration/
    |   |       |   |   |-- AssignPermissionsToRoleOrchestrator.java
    |   |       |   |   `-- CreateRoleOrchestrator.java
    |   |       |   `-- service/
    |   |       |       |-- AccessTokenRevocationService.java
    |   |       |       |-- AuditTrailService.java
    |   |       |       |-- AuthService.java
    |   |       |       |-- BranchManagementService.java
    |   |       |       |-- JwtTokenService.java
    |   |       |       |-- PermissionQueryService.java
    |   |       |       |-- PrincipalAccessService.java
    |   |       |       |-- RoleManagementService.java
    |   |       |       |-- TenantAuthorizationService.java
    |   |       |       `-- UserManagementService.java
    |   |       |-- config/
    |   |       |   |-- CorsConfig.java
    |   |       |   |-- IamCoreImportsConfig.java
    |   |       |   |-- OpenApiConfig.java
    |   |       |   |-- UseCaseConfig.java
    |   |       |   |-- ratelimit/
    |   |       |   |   |-- InMemoryRateLimitingFilter.java
    |   |       |   |   |-- RateLimitConfig.java
    |   |       |   |   `-- RateLimitProperties.java
    |   |       |   `-- security/
    |   |       |       |-- JwtProperties.java
    |   |       |       |-- RevokedTokenValidator.java
    |   |       |       |-- SecurityConfig.java
    |   |       |       |-- TokenProperties.java
    |   |       |       `-- TokenSecurityConfig.java
    |   |       `-- infrastructure/
    |   |           `-- persistence/
    |   |               |-- entity/
    |   |               |   |-- BranchEntity.java
    |   |               |   |-- RefreshTokenEntity.java
    |   |               |   |-- UserCredentialEntity.java
    |   |               |   `-- UserScopeEntity.java
    |   |               `-- repository/
    |   |                   |-- BranchRepository.java
    |   |                   |-- RefreshTokenRepository.java
    |   |                   |-- RoleHierarchyRepository.java
    |   |                   |-- TenantPermissionRepository.java
    |   |                   |-- TenantRoleRepository.java
    |   |                   |-- TenantUserRepository.java
    |   |                   |-- UserCredentialRepository.java
    |   |                   |-- UserScopeRepository.java
    |   |                   `-- projection/
    |   |                       `-- RoleHierarchyView.java
    |   `-- resources/
    |       |-- application-dev.yml
    |       |-- application-docker.yml
    |       |-- application-prod.yml
    |       |-- application.yml
    |       |-- db/
    |       |   `-- migration/
    |       |       |-- V1__init_iam_schema.sql
    |       |       |-- V2__seed_default_actions.sql
    |       |       |-- V3__enterprise_user_scope_and_global_admin.sql
    |       |       `-- V4__seed_global_admin_user.sql
    |       `-- i18n/
    |           |-- messages_de.properties
    |           |-- messages_en.properties
    |           |-- messages_es.properties
    |           `-- messages_pt.properties
    `-- test/
        |-- java/
        |   `-- com/solveria/iamservice/
        |       |-- application/service/
        |       |   `-- TenantAuthorizationServiceTest.java
        |       |-- architecture/
        |       |   `-- IamArchitectureTest.java
        |       |-- config/ratelimit/
        |       |   `-- InMemoryRateLimitingFilterTest.java
        |       |-- contract/
        |       |   |-- AssignPermissionsToRoleContractTest.java
        |       |   `-- UserAdminFlowContractTest.java
        |       `-- pact/
        |           `-- AssignPermissionsToRoleProviderPactTest.java
        `-- resources/
            |-- application-test.yml
            `-- pacts/
                `-- iam-service-consumer-iam-service.json
```

## Areas Principales

- `api`: controladores REST, DTOs de error y manejadores globales de excepciones.
- `application`: DTOs, orquestadores y servicios de aplicacion para roles, usuarios, permisos, autenticacion, sedes, auditoria y autorizacion por tenant.
- `config`: configuracion de CORS, OpenAPI, casos de uso, seguridad JWT, tokens y rate limiting.
- `infrastructure`: persistencia JPA y repositorios usados por el servicio.
- `resources`: perfiles de configuracion, migraciones Flyway e internacionalizacion.
- `test`: pruebas de arquitectura, contrato, pact, rate limit y servicios de aplicacion.
