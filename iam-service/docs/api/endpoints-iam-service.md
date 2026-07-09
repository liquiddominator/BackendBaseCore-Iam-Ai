# Endpoints Actuales de IAM Service

Base local por defecto:

```text
http://localhost:8080
```

Cabeceras comunes:

```text
Content-Type: application/json
X-Tenant-Id: <tenant-id>
Authorization: Bearer <token>
Accept-Language: es | de
```

`X-Tenant-Id` es requerido en operaciones con alcance de tenant, salvo que el usuario autenticado tenga alcance global y el flujo pueda resolver el tenant de otra forma.

## Documentacion y Salud

| Metodo | Ruta | Seguridad | Descripcion |
| --- | --- | --- | --- |
| `GET` | `/actuator/health` | Publico | Estado de salud del servicio. |
| `GET` | `/actuator/info` | Publico | Informacion del servicio. |
| `GET` | `/actuator/prometheus` | JWT con authority `SCOPE_operations.read` | Metricas para Prometheus. |
| `GET` | `/v3/api-docs` | Publico | Especificacion OpenAPI en JSON. |
| `GET` | `/swagger-ui.html` | Publico | Interfaz Swagger UI. |
| `GET` | `/swagger-ui/**` | Publico | Recursos de Swagger UI. |

## Autenticacion

### `POST /auth/login`

Autentica credenciales y devuelve tokens.

Seguridad: publico, con rate limit.

Headers:

```text
X-Tenant-Id: <tenant-id>   opcional segun flujo
```

Body:

```json
{
  "username": "admin.global",
  "password": "password"
}
```

Respuesta exitosa: `200 OK`.

### `POST /auth/refresh`

Renueva tokens usando un refresh token.

Seguridad: publico, con rate limit.

Body:

```json
{
  "refreshToken": "<refresh-token>"
}
```

Respuesta exitosa: `200 OK`.

### `POST /auth/logout`

Cierra sesion y revoca tokens.

Seguridad: JWT requerido.

Headers:

```text
Authorization: Bearer <access-token>
```

Body:

```json
{
  "refreshToken": "<refresh-token>"
}
```

Respuesta exitosa: `204 No Content`.

## Usuarios

### `GET /users`

Lista usuarios.

Seguridad: JWT requerido.

Headers:

```text
X-Tenant-Id: <tenant-id>
Authorization: Bearer <token>
```

Respuesta exitosa: `200 OK`.

### `GET /users/{id}`

Obtiene un usuario por identificador.

Seguridad: JWT requerido.

Parametros:

- `id`: identificador numerico del usuario.

Respuesta exitosa: `200 OK`.

### `POST /users`

Crea un usuario.

Seguridad: JWT requerido.

Body:

```json
{
  "username": "docente.global",
  "email": "docente.global@example.com",
  "password": "StrongPass123",
  "tenantId": "tenant-001",
  "active": true,
  "roleIds": [1],
  "scopeType": "GLOBAL",
  "branchIds": []
}
```

Respuesta exitosa: `201 Created`.

### `PUT /users/{id}`

Actualiza un usuario.

Seguridad: JWT requerido.

Parametros:

- `id`: identificador numerico del usuario.

Body:

```json
{
  "email": "docente.actualizado@example.com",
  "active": true,
  "roleIds": [1, 2],
  "scopeType": "BRANCH",
  "branchIds": [10, 11]
}
```

Respuesta exitosa: `200 OK`.

## Roles

### `GET /roles`

Lista roles.

Seguridad: JWT requerido.

Respuesta exitosa: `200 OK`.

### `POST /roles`

Crea un rol.

Seguridad: JWT requerido.

Body:

```json
{
  "name": "ADMIN_TENANT",
  "description": "Administrador del tenant",
  "tenantId": "tenant-001",
  "hierarchyLevel": 10,
  "parentRoleId": null
}
```

Respuesta exitosa: `201 Created`.

### `PUT /api/v1/iam/roles/{roleId}/permissions`

Asigna permisos a un rol.

Seguridad: JWT requerido.

Parametros:

- `roleId`: identificador numerico del rol.

Body:

```json
{
  "permissionIds": [1, 2, 3, 4]
}
```

Respuesta exitosa: `200 OK`.

## Permisos

### `GET /permissions`

Lista permisos.

Seguridad: JWT requerido.

Respuesta exitosa: `200 OK`.

## Sedes

### `GET /branches`

Lista sedes del tenant.

Seguridad: JWT requerido.

Headers:

```text
X-Tenant-Id: <tenant-id>
```

Respuesta exitosa: `200 OK`.

### `POST /branches`

Crea una sede.

Seguridad: JWT requerido.

Body:

```json
{
  "code": "SUC-001",
  "name": "Sede Central",
  "tenantId": "tenant-001",
  "active": true
}
```

Respuesta exitosa: `201 Created`.

## Respuestas de Error

La respuesta de error principal usa `ApiErrorResponse`:

```json
{
  "errorCode": "VALIDATION_ERROR",
  "message": "Error de validacion",
  "timestamp": "2026-07-08T23:04:28Z",
  "path": "/users",
  "details": {
    "username": "El nombre de usuario es obligatorio"
  }
}
```

Codigos comunes:

- `VALIDATION_ERROR`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `RATE_LIMIT_EXCEEDED`
- `UNEXPECTED_ERROR`
- codigos propios de reglas IAM.

## Notas de Seguridad

- `/auth/login` y `/auth/refresh` tienen rate limit.
- En modo JWT habilitado, los endpoints protegidos requieren token Bearer.
- `/actuator/prometheus` requiere `SCOPE_operations.read`.
- Las respuestas de error usan i18n con `Accept-Language`.
