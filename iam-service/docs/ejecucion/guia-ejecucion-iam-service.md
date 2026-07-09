# Guia de Ejecucion de IAM Service

Esta guia describe como ejecutar `iam-service`, que perfiles usa y que URLs ocupa.

## Requisitos

- Java 21.
- Maven Wrapper incluido en el proyecto.
- Docker Desktop si se va a ejecutar con `docker compose`.
- `core-platform` instalado localmente si se hicieron cambios recientes en el core.

## Instalar Core Platform Localmente

Desde la raiz de `core-plataform`:

```powershell
.\mvnw.cmd clean install
```

Esto instala `com.solveria:core-platform:1.0.0-SNAPSHOT` en el repositorio Maven local.

## Compilar IAM Service

Desde la raiz de `iam-service`:

```powershell
.\mvnw.cmd clean compile
```

## Ejecutar Tests

```powershell
.\mvnw.cmd test
```

## Build Completo

```powershell
.\mvnw.cmd clean install
```

Este comando ejecuta limpieza, Spotless, compilacion, tests, empaquetado e instalacion local del artefacto.

## Ejecutar en Local

```powershell
.\mvnw.cmd spring-boot:run
```

Perfil por defecto:

```text
dev
```

En `dev` se usa H2 en memoria:

```text
jdbc:h2:mem:iam_dev
```

## Ejecutar con Docker Compose

```powershell
docker compose up --build
```

Servicios levantados:

- `iam-service`: API HTTP.
- `iam-postgres`: base de datos PostgreSQL.
- `iam-redis`: Redis.

Para detener:

```powershell
docker compose down
```

Para detener y eliminar volumenes:

```powershell
docker compose down -v
```

## Puertos

| Componente | Puerto host | Puerto contenedor | Uso |
| --- | ---: | ---: | --- |
| IAM Service | 8080 | 8080 | API REST, Swagger y Actuator |
| PostgreSQL | 5432 | 5432 | Base de datos Docker |
| Redis | 6379 | 6379 | Cache o soporte operacional |

## URLs Principales

Base local:

```text
http://localhost:8080
```

Documentacion:

```text
http://localhost:8080/swagger-ui.html
http://localhost:8080/v3/api-docs
```

Actuator:

```text
http://localhost:8080/actuator/health
http://localhost:8080/actuator/info
http://localhost:8080/actuator/prometheus
```

Autenticacion:

```text
POST http://localhost:8080/auth/login
POST http://localhost:8080/auth/refresh
POST http://localhost:8080/auth/logout
```

Usuarios:

```text
GET  http://localhost:8080/users
GET  http://localhost:8080/users/{id}
POST http://localhost:8080/users
PUT  http://localhost:8080/users/{id}
```

Roles:

```text
GET  http://localhost:8080/roles
POST http://localhost:8080/roles
PUT  http://localhost:8080/api/v1/iam/roles/{roleId}/permissions
```

Permisos:

```text
GET http://localhost:8080/permissions
```

Sedes:

```text
GET  http://localhost:8080/branches
POST http://localhost:8080/branches
```

## Cabeceras Importantes

Tenant:

```text
X-Tenant-Id: <tenant-id>
```

Autenticacion JWT:

```text
Authorization: Bearer <token>
```

Idioma:

```text
Accept-Language: es
Accept-Language: de
```

## Variables de Entorno Relevantes

| Variable | Descripcion | Valor por defecto |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Perfil activo de Spring | `dev` |
| `IAM_DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/iam_service` |
| `IAM_DB_USERNAME` | Usuario de base de datos | `iam_user` |
| `IAM_DB_PASSWORD` | Password de base de datos | `iam_password` |
| `IAM_REDIS_HOST` | Host Redis | `localhost` |
| `IAM_REDIS_PORT` | Puerto Redis | `6379` |
| `IAM_JWT_ISSUER` | Issuer de tokens JWT | `iam-service` |
| `IAM_JWT_SECRET` | Secreto de firma JWT | requerido en prod |
| `IAM_ACCESS_TOKEN_MINUTES` | Duracion del access token | `15` |
| `IAM_REFRESH_TOKEN_DAYS` | Duracion del refresh token | `7` |

## Validacion Rapida

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health"
Invoke-RestMethod -Uri "http://localhost:8080/v3/api-docs"
```

## Notas de Seguridad

- En `application.yml` la seguridad JWT esta habilitada.
- En produccion `IAM_JWT_SECRET` debe ser fuerte y no debe quedar hardcodeado.
- Los endpoints protegidos requieren token con authorities compatibles.
- `/auth/login` y `/auth/refresh` tienen rate limit por defecto.
