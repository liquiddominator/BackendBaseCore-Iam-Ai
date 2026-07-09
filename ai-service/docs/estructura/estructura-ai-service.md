# Estructura de AI Service

Estructura actual de `ai-service`, incluyendo modulos Maven, scripts, configuracion Docker y documentacion.

Se excluyen artefactos generados (`target/`) y metadata local (`.git/`, `.mvn/`).

```text
ai-service/
|-- .env
|-- .gitignore
|-- docker-compose.yml
|-- mvnw.cmd
|-- pom.xml
|-- docker/
|   `-- postgres/
|       `-- init/
|           `-- 001_pgvector.sql
|-- docs/
|   |-- descripcion/
|   |   `-- descripcion-ai-service.md
|   |-- arquitectura/
|   |   `-- arquitectura-ai-service.md
|   |-- ejecucion/
|   |   `-- guia-ejecucion-ai-service.md
|   `-- estructura/
|       `-- estructura-ai-service.md
|-- scripts/
|   |-- _lib.ps1
|   |-- dev.ps1
|   |-- dev-build.ps1
|   |-- dev-run.ps1
|   |-- dev-up.ps1
|   |-- dev-down.ps1
|   |-- dev_db_up.ps1
|   |-- dev_db_down.ps1
|   |-- dev_smoke.ps1
|   |-- kill-port.ps1
|   `-- test.ps1
`-- modules/
    |-- ai-domain/
    |-- ai-application/
    |-- ai-infrastructure/
    |-- ai-api/
    `-- ai-bootstrap/
```

## Modulos

- `ai-domain`: modelo y politicas puras del dominio IA.
- `ai-application`: casos de uso, DTOs y puertos.
- `ai-api`: API REST, OpenAPI, errores, requests y responses.
- `ai-infrastructure`: adaptadores concretos para LLM, vector store y cache.
- `ai-bootstrap`: aplicacion ejecutable y configuracion Spring.
- `docker`: base local PostgreSQL con pgvector.
- `scripts`: automatizacion de desarrollo en PowerShell.

## Archivos Clave por Modulo

### ai-domain

- `model/Prompt.java`
- `model/Completion.java`
- `policy/ContentPolicy.java`

### ai-application

- `port/in/CompletePromptUseCase.java`
- `port/in/RagQaUseCase.java`
- `port/out/LlmPort.java`
- `port/out/LlmChatPort.java`
- `port/out/VectorStorePort.java`
- `port/out/TenantContextPort.java`
- `port/out/AuditPort.java`
- `service/CompletePromptService.java`
- `service/RagQaService.java`

### ai-infrastructure

- `llm/springai/SpringAiLlmChatAdapter.java`
- `llm/springai/LlmPortFromChatAdapter.java`
- `llm/stub/DevLlmChatPortStub.java`
- `llm/stub/StubLlmChatAdapter.java`
- `vector/pgvector/PgVectorStoreAdapter.java`
- `vector/mongodb_atlas/MongoAtlasVectorStoreAdapter.java`
- `vector/stub/StubVectorStoreAdapter.java`
- `cache/redis/RedisCacheAdapter.java`

### ai-api

- `controller/CompleteController.java`
- `controller/RagQaController.java`
- `error/GlobalExceptionHandler.java`
- `error/ApiErrorResponse.java`
- `request/CompleteRequest.java`
- `request/RagQaRequest.java`
- `response/CompleteResponse.java`
- `response/RagQaResponse.java`

### ai-bootstrap

- `AiServiceApplication.java`
- `config/SecurityConfig.java`
- `config/UseCaseConfig.java`
- `config/CorsConfig.java`
- `config/TenantContextConfig.java`
- `config/AuditConfig.java`
- `config/DevTestStubsConfig.java`
- `config/DevWiringSanityConfig.java`
- `resources/application.yml`
- `resources/application-dev.yml`
- `resources/application-openai.yml`
- `resources/i18n/messages_es.properties`
- `resources/i18n/messages_de.properties`
