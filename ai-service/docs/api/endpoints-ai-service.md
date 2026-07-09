# Endpoints Actuales de AI Service

Base local por defecto:

```text
http://localhost:8091
```

Cabeceras comunes:

```text
Content-Type: application/json
Authorization: Bearer <token>
Accept-Language: es | de
```

`Authorization` es requerido para los endpoints funcionales cuando `security.jwt.enabled=true` (`JWT_ENABLED=true`). Con el valor por defecto actual (`false`), la cadena de seguridad permite las rutas funcionales para facilitar desarrollo y pruebas locales. En perfil `dev`, la documentacion OpenAPI/Swagger queda publica; `health` e `info` son publicos en todos los perfiles segun la configuracion actual.

## Documentacion y Salud

| Metodo | Ruta | Seguridad | Descripcion |
| --- | --- | --- | --- |
| `GET` | `/actuator/health` | Publico | Estado de salud del servicio. |
| `GET` | `/actuator/info` | Publico | Informacion del servicio. |
| `GET` | `/actuator/metrics` | JWT requerido si esta expuesto | Metricas Actuator. En `dev` no queda expuesto por la configuracion actual. |
| `GET` | `/actuator/prometheus` | JWT requerido si esta expuesto | Metricas para Prometheus. En `dev` no queda expuesto por la configuracion actual. |
| `GET` | `/v3/api-docs` | Publico solo en `dev`; JWT requerido fuera de `dev` | Especificacion OpenAPI en JSON. |
| `GET` | `/swagger-ui.html` | Publico solo en `dev`; JWT requerido fuera de `dev` | Interfaz Swagger UI. |
| `GET` | `/swagger-ui/**` | Publico solo en `dev`; JWT requerido fuera de `dev` | Recursos de Swagger UI. |

## Completion

### `POST /api/v1/ai/complete`

Completa un prompt de texto usando el caso de uso `CompletePromptUseCase`.

Seguridad: JWT Bearer requerido cuando `JWT_ENABLED=true`.

Headers:

```text
Content-Type: application/json
Authorization: Bearer <token>
```

Body:

```json
{
  "prompt": "Resume el tema de fotosintesis en tres puntos"
}
```

Validaciones:

- `prompt`: obligatorio, no puede estar vacio.

Respuesta exitosa: `200 OK`.

```json
{
  "content": "Respuesta generada por el modelo",
  "model": "stub-dev",
  "tokensUsed": 42
}
```

Notas:

- En perfil `dev` puro se usan stubs y no se requiere `OPENAI_API_KEY`.
- Con perfil `openai` se habilitan modelos OpenAI mediante Spring AI y se requiere configurar `OPENAI_API_KEY`.

## RAG QA

### `POST /api/v1/ai/rag/qa`

Responde una pregunta usando flujo RAG sobre un `namespace` documental.

Seguridad: JWT Bearer requerido cuando `JWT_ENABLED=true`.

Headers:

```text
Content-Type: application/json
Authorization: Bearer <token>
```

Body:

```json
{
  "question": "Que dice el reglamento sobre evaluaciones?",
  "namespace": "tenant-demo"
}
```

Validaciones:

- `question`: obligatorio, no puede estar vacio.
- `namespace`: obligatorio, no puede estar vacio.

Respuesta exitosa: `200 OK`.

```json
{
  "answer": "Respuesta generada con contexto recuperado",
  "promptTokens": 120,
  "completionTokens": 35
}
```

Notas:

- El flujo pasa por `RagQaUseCase`.
- La aplicacion esta preparada para usar vector store por pgvector, Mongo Atlas o stubs segun el wiring activo.

## Respuestas de Error

La respuesta de error principal usa `ApiErrorResponse`:

```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Error de validacion",
  "path": "/api/v1/ai/complete",
  "timestamp": "2026-07-08T23:04:28Z",
  "details": [
    "prompt: {validation.ai.prompt.required}"
  ]
}
```

Codigos manejados directamente por la API:

- `VALIDATION_ERROR`: errores de validacion de request body.
- `BAD_REQUEST`: argumentos invalidos lanzados como `IllegalArgumentException`.

Errores de seguridad esperados por Spring Security:

- `401 Unauthorized`: token ausente, invalido o no aceptado por el resource server.
- `403 Forbidden`: token valido sin permisos suficientes, si se agregan reglas de autorizacion mas especificas.

## Notas de Seguridad

- La cadena de seguridad es stateless.
- `POST /api/v1/ai/complete` y `POST /api/v1/ai/rag/qa` requieren token Bearer cuando `JWT_ENABLED=true`.
- `/actuator/health/**` y `/actuator/info/**` son publicos.
- En perfil `dev`, `/v3/api-docs/**`, `/swagger-ui/**` y `/swagger-ui.html` son publicos.
- La configuracion OpenAPI declara esquema global `bearerAuth` para JWT.
