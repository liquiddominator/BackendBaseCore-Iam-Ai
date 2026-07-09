# Estructura de Core Platform

Estructura actual de `core-plataform`, incluyendo el agregador Maven, la documentacion centralizada y el modulo `core-platform`.

Se excluyen artefactos generados (`target/`) y metadata local de IDE/build wrapper (`.idea/`, `.vscode/`, `.mvn/`).

```text
core-plataform/
|-- .gitignore
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
|-- adr/
|   `-- ADR-001-jpa-en-dominio.md
|-- docs/
|   |-- descripcion-core-platform.md
|   |-- estructura-core-platform.md
|   |-- guia-ejecucion-core-platform.md
|   |-- guia-tests-core-platform.md
|   `-- plan-remediacion-jpa-core-platform.md
`-- core-platform/
    |-- pom.xml
    `-- src/
        |-- main/
        |   |-- java/
        |   |   `-- com/solveria/core/
        |   |       |-- audit/
        |   |       |   |-- application/
        |   |       |   |   |-- AuditQueryService.java
        |   |       |   |   `-- port/out/
        |   |       |   |       `-- AuditLogQueryPort.java
        |   |       |   |-- domain/
        |   |       |   |   |-- event/
        |   |       |   |   |   `-- AuditEvent.java
        |   |       |   |   `-- model/
        |   |       |   |       `-- AuditLog.java
        |   |       |   `-- infrastructure/
        |   |       |       |-- adapter/
        |   |       |       |   `-- AuditLogQueryAdapter.java
        |   |       |       |-- listener/
        |   |       |       |   `-- AuditEventListener.java
        |   |       |       `-- repository/
        |   |       |           `-- AuditLogRepository.java
        |   |       |-- iam/
        |   |       |   |-- application/
        |   |       |   |   |-- command/
        |   |       |   |   |   |-- AssignPermissionsToRoleCommand.java
        |   |       |   |   |   |-- AssignRolesToUserCommand.java
        |   |       |   |   |   `-- CreateRoleCommand.java
        |   |       |   |   |-- port/
        |   |       |   |   |   |-- ActionRepositoryPort.java
        |   |       |   |   |   |-- FieldRepositoryPort.java
        |   |       |   |   |   |-- ModuleRepositoryPort.java
        |   |       |   |   |   |-- PermissionRepositoryPort.java
        |   |       |   |   |   |-- ResourceRepositoryPort.java
        |   |       |   |   |   |-- RoleRepositoryPort.java
        |   |       |   |   |   `-- UserRepositoryPort.java
        |   |       |   |   |-- query/
        |   |       |   |   |   `-- GetRoleByIdQuery.java
        |   |       |   |   `-- usecase/
        |   |       |   |       |-- AssignPermissionsToRoleUseCase.java
        |   |       |   |       |-- AssignRolesToUserUseCase.java
        |   |       |   |       `-- CreateRoleUseCase.java
        |   |       |   |-- domain/
        |   |       |   |   |-- exception/
        |   |       |   |   |   |-- PermissionNotFoundException.java
        |   |       |   |   |   `-- RoleNotFoundException.java
        |   |       |   |   |-- model/
        |   |       |   |   |   |-- Action.java
        |   |       |   |   |   |-- Field.java
        |   |       |   |   |   |-- Module.java
        |   |       |   |   |   |-- Permission.java
        |   |       |   |   |   |-- Resource.java
        |   |       |   |   |   |-- Role.java
        |   |       |   |   |   `-- User.java
        |   |       |   |   |-- service/
        |   |       |   |   |   `-- PermissionEvaluatorService.java
        |   |       |   |   `-- valueobject/
        |   |       |   |       `-- PermissionDefinition.java
        |   |       |   `-- infrastructure/
        |   |       |       `-- persistence/
        |   |       |           |-- adapter/
        |   |       |           |   |-- ActionRepositoryAdapter.java
        |   |       |           |   |-- FieldRepositoryAdapter.java
        |   |       |           |   |-- ModuleRepositoryAdapter.java
        |   |       |           |   |-- PermissionRepositoryAdapter.java
        |   |       |           |   |-- ResourceRepositoryAdapter.java
        |   |       |           |   |-- RoleRepositoryAdapter.java
        |   |       |           |   `-- UserRepositoryAdapter.java
        |   |       |           |-- entity/
        |   |       |           |   |-- ActionJpaEntity.java
        |   |       |           |   |-- FieldJpaEntity.java
        |   |       |           |   |-- ModuleJpaEntity.java
        |   |       |           |   |-- PermissionJpaEntity.java
        |   |       |           |   |-- ResourceJpaEntity.java
        |   |       |           |   |-- RoleJpaEntity.java
        |   |       |           |   |-- RoleJpaEntityExample.java
        |   |       |           |   |-- UserJpaEntity.java
        |   |       |           |   `-- package-info.java
        |   |       |           |-- mapper/
        |   |       |           |   |-- ActionJpaMapper.java
        |   |       |           |   |-- FieldJpaMapper.java
        |   |       |           |   |-- ModuleJpaMapper.java
        |   |       |           |   |-- PermissionJpaMapper.java
        |   |       |           |   |-- ResourceJpaMapper.java
        |   |       |           |   |-- RoleJpaMapper.java
        |   |       |           |   |-- RoleJpaMapperExample.java
        |   |       |           |   `-- UserJpaMapper.java
        |   |       |           |-- repository/
        |   |       |           |   |-- ActionJpaRepository.java
        |   |       |           |   |-- FieldJpaRepository.java
        |   |       |           |   |-- ModuleJpaRepository.java
        |   |       |           |   |-- PermissionJpaRepository.java
        |   |       |           |   |-- ResourceJpaRepository.java
        |   |       |           |   |-- RoleJpaRepository.java
        |   |       |           |   `-- UserJpaRepository.java
        |   |       |           `-- specification/
        |   |       |               `-- IamSpecifications.java
        |   |       |-- i18n/
        |   |       |   |-- CoreI18nAutoConfiguration.java
        |   |       |   |-- CoreI18nProperties.java
        |   |       |   |-- DefaultI18nMessageResolver.java
        |   |       |   `-- I18nMessageResolver.java
        |   |       |-- observability/
        |   |       |   |-- context/
        |   |       |   |   `-- CorrelationIdContext.java
        |   |       |   |-- filter/
        |   |       |   |   `-- CorrelationIdFilter.java
        |   |       |   |-- logging/
        |   |       |   |   `-- LoggingContext.java
        |   |       |   `-- metrics/
        |   |       |       `-- UseCaseMetricsService.java
        |   |       |-- security/
        |   |       |   |-- context/
        |   |       |   |   |-- SecurityTenantContext.java
        |   |       |   |   `-- SecurityUserContext.java
        |   |       |   `-- filter/
        |   |       |       `-- SecurityContextFilter.java
        |   |       `-- shared/
        |   |           |-- base/
        |   |           |   `-- BaseEntity.java
        |   |           |-- events/
        |   |           |   |-- DomainEvent.java
        |   |           |   |-- DomainEventListener.java
        |   |           |   |-- DomainEventPublisher.java
        |   |           |   `-- SpringDomainEventPublisher.java
        |   |           |-- exceptions/
        |   |           |   |-- ApplicationException.java
        |   |           |   |-- BusinessRuleViolationException.java
        |   |           |   |-- DomainException.java
        |   |           |   |-- EntityNotFoundException.java
        |   |           |   |-- PermissionDeniedException.java
        |   |           |   |-- SolverException.java
        |   |           |   `-- SolverExceptionImpl.java
        |   |           `-- specifications/
        |   |               `-- TenantSpecifications.java
        |   `-- resources/
        |       |-- ai/
        |       |   |-- models.yml
        |       |   `-- providers.yml
        |       |-- application/
        |       |   |-- application-dev.yml
        |       |   |-- application-prod.yml
        |       |   `-- application.yml
        |       |-- cache/
        |       |   `-- redis.yml
        |       |-- i18n/
        |       |   |-- messages_de.properties
        |       |   |-- messages_en.properties
        |       |   |-- messages_es.properties
        |       |   `-- messages_pt.properties
        |       |-- core-i18n/
        |       |   |-- messages_de.properties
        |       |   `-- messages_es.properties
        |       |-- META-INF/spring/
        |       |   `-- org.springframework.boot.autoconfigure.AutoConfiguration.imports
        |       |-- multitenancy/
        |       |   |-- strategies.yml
        |       |   `-- tenants.yml
        |       |-- observability/
        |       |   |-- metrics.yml
        |       |   `-- tracing.yml
        |       `-- security/
        |           |-- permissions.yml
        |           |-- policies.yml
        |           `-- roles.yml
        `-- test/
            `-- java/com/solveria/core/architecture/
                `-- CoreArchitectureTest.java
```

## Areas Principales

- `audit`: servicios, puertos y adapters para consultar y registrar auditoria.
- `iam`: modelo base de identidad, permisos, roles, usuarios, recursos y persistencia JPA asociada.
- `i18n`: autoconfiguracion comun de internacionalizacion para resolver mensajes por `Accept-Language`, con espanol como idioma base y aleman como idioma soportado.
- `observability`: correlation id, contexto de logging y metricas para casos de uso.
- `security`: contexto de usuario/tenant y filtro base de seguridad.
- `shared`: eventos de dominio, excepciones, especificaciones y entidades base reutilizables.
- `resources`: configuracion compartida para AI, application profiles, cache, i18n, multitenancy, observability y security.
