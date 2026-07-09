# Guia de Ejecucion de AI Service

Esta guia describe como compilar, ejecutar y validar `ai-service`.

## Requisitos

- Java 21.
- Maven Wrapper incluido (`mvnw.cmd`).
- Docker Desktop para levantar PostgreSQL con pgvector.
- PowerShell en Windows.
- `core-platform` instalado localmente si se hicieron cambios recientes en el core.

## Instalar Core Platform Localmente

Desde la raiz de `core-plataform`:

```powershell
.\mvnw.cmd clean install
```

Esto instala `com.solveria:core-platform:1.0.0-SNAPSHOT` en el repositorio Maven local.

## Variables de Entorno Principales

| Variable | Uso | Valor por defecto |
| --- | --- | --- |
| `AI_SERVICE_PORT` | Puerto HTTP del servicio | `8091` |
| `AI_PG_HOST_PORT` | Puerto host de PostgreSQL Docker | `5434` |
| `AI_PG_DB` | Base Docker | `ai_service` |
| `AI_PG_USER` | Usuario Docker | `postgres` |
| `AI_PG_PASSWORD` | Password Docker | `postgres` |
| `AI_DB_HOST` | Host DB usado por Spring dev | `127.0.0.1` |
| `AI_DB_PORT` | Puerto DB usado por Spring dev | `5434` |
| `AI_DB_NAME` | Base usada por Spring dev | `ai_service` |
| `AI_DB_USER` | Usuario DB usado por Spring dev | `postgres` |
| `AI_DB_PASSWORD` | Password DB usado por Spring dev | `postgres` |
| `OPENAI_API_KEY` | API key OpenAI para perfil `openai` | vacio |
| `SPRINGDOC_ENABLED` | Habilita OpenAPI/Swagger | `true` |
| `JWT_ENABLED` | Flag de JWT del servicio | `false` |

## Levantar Base de Datos

Desde la raiz de `ai-service`:

```powershell
.\scripts\dev-up.ps1
```

Esto ejecuta Docker Compose y espera a que PostgreSQL quede saludable.

El contenedor publica PostgreSQL en:

```text
127.0.0.1:5434
```

Para detener la base:

```powershell
.\scripts\dev-down.ps1
```

## Compilar

Build completo sin tests:

```powershell
.\scripts\dev-build.ps1
```

Equivalente:

```powershell
.\mvnw.cmd -DskipTests clean install
```

## Ejecutar en Desarrollo

```powershell
.\scripts\dev-run.ps1
```

El perfil usado es `dev` y el puerto por defecto es `8091`.

Puerto alternativo:

```powershell
.\scripts\dev-run.ps1 -Port 8092
```

## Ejecutar con OpenAI

El perfil `openai` habilita modelos OpenAI para chat y embeddings.

```powershell
$env:OPENAI_API_KEY="sk-..."
.\mvnw.cmd -f modules/ai-bootstrap/pom.xml -Dspring-boot.run.profiles=dev,openai spring-boot:run
```

En `dev` puro se usan stubs y no se requiere `OPENAI_API_KEY`.

## URLs del Servicio

Base local:

```text
http://localhost:8091
```

Health:

```text
GET http://localhost:8091/actuator/health
GET http://localhost:8091/actuator/info
```

Swagger y OpenAPI en perfil `dev`:

```text
GET http://localhost:8091/swagger-ui.html
GET http://localhost:8091/v3/api-docs
```

Endpoints AI:

```text
POST http://localhost:8091/api/v1/ai/complete
POST http://localhost:8091/api/v1/ai/rag/qa
```

## Ejemplos

Completion:

```powershell
curl.exe -X POST "http://localhost:8091/api/v1/ai/complete" `
  -H "Content-Type: application/json" `
  -H "Authorization: Bearer <token>" `
  -d "{\"prompt\":\"Resume el tema de fotosintesis en tres puntos\"}"
```

RAG QA:

```powershell
curl.exe -X POST "http://localhost:8091/api/v1/ai/rag/qa" `
  -H "Content-Type: application/json" `
  -H "Authorization: Bearer <token>" `
  -d "{\"question\":\"Que dice el reglamento sobre evaluaciones?\",\"namespace\":\"tenant-demo\"}"
```

## Tests

```powershell
.\mvnw.cmd test
```

Build instalando artefactos y omitiendo tests:

```powershell
.\mvnw.cmd -DskipTests clean install
```

Nota actual: los tests de arquitectura de `ai-domain` pueden fallar por reglas ArchUnit que evalúan capas vacias o clases de test dentro del paquete de dominio. La compilacion con `-DskipTests` funciona correctamente.

## Troubleshooting

Si PowerShell bloquea scripts:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

Si PostgreSQL no responde:

```powershell
docker ps
docker compose ps
docker logs ai-service-postgres
```
