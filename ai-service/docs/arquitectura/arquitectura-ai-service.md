# Arquitectura de AI Service

`ai-service` es un proyecto Maven multi-modulo con Clean Architecture y puertos/adaptadores.

La intencion arquitectonica es que el dominio y la aplicacion no dependan de Spring ni de proveedores concretos de IA. Spring Boot, Spring AI, PostgreSQL, Redis y otros frameworks quedan en infraestructura o bootstrap.

## Modulos

```text
ai-service
|-- ai-domain
|-- ai-application
|-- ai-infrastructure
|-- ai-api
`-- ai-bootstrap
```

## Dependencias Entre Modulos

```text
ai-domain
    ^
    |
ai-application
    ^
    |
    +-- ai-api
    |
    +-- ai-infrastructure
              ^
              |
          ai-bootstrap
```

`ai-bootstrap` ensambla la aplicacion final y depende de API e infraestructura.

## ai-domain

Contiene el nucleo de dominio: `Prompt`, `Completion` y `ContentPolicy`.

Reglas:

- no debe depender de Spring;
- no debe depender de Spring AI;
- no debe conocer controladores, base de datos ni proveedores externos.

## ai-application

Contiene casos de uso, DTOs internos y puertos.

Puertos de entrada:

- `CompletePromptUseCase`
- `RagQaUseCase`

Puertos de salida:

- `LlmPort`
- `LlmChatPort`
- `VectorStorePort`
- `TenantContextPort`
- `AuditPort`

Servicios:

- `CompletePromptService`
- `RagQaService`

Esta capa coordina el flujo de aplicacion sin conocer detalles de HTTP, Spring AI, PostgreSQL o Redis.

## ai-api

Expone la API REST:

- `CompleteController`
- `RagQaController`
- requests y responses HTTP;
- manejo global de errores;
- configuracion OpenAPI.

Tambien consume `core-platform` para usar la capa comun de i18n en respuestas de error.

## ai-infrastructure

Contiene adaptadores concretos:

- LLM con Spring AI;
- stubs de LLM para desarrollo;
- vector store con pgvector;
- vector store con Mongo Atlas;
- cache Redis;
- stubs de vector store.

Esta capa implementa puertos definidos en `ai-application`.

## ai-bootstrap

Es el modulo ejecutable. Contiene:

- `AiServiceApplication`;
- configuracion de seguridad;
- wiring de casos de uso;
- CORS;
- tenant context;
- auditoria;
- stubs para perfiles `dev` y `test`;
- recursos `application.yml`, `application-dev.yml`, `application-openai.yml`.

## Seguridad

La configuracion actual usa Spring Security en modo stateless.

Rutas publicas:

- `/actuator/health/**`
- `/actuator/info/**`

En perfil `dev` tambien son publicas:

- `/v3/api-docs/**`
- `/swagger-ui/**`
- `/swagger-ui.html`

El resto requiere autenticacion Bearer/JWT mediante resource server.

## Internacionalizacion

Los mensajes de validacion y errores de API se apoyan en `core-platform`.

Bundles actuales:

```text
modules/ai-bootstrap/src/main/resources/i18n/messages_es.properties
modules/ai-bootstrap/src/main/resources/i18n/messages_de.properties
```

El soporte minimo planificado es espanol y aleman.

## Persistencia e Infraestructura

En desarrollo se usa PostgreSQL con pgvector levantado por Docker Compose.

El contenedor usa:

```text
pgvector/pgvector:pg16
```

El script inicial:

```text
docker/postgres/init/001_pgvector.sql
```

prepara la extension pgvector cuando se inicializa el volumen.
