# Arquitectura de IAM Service

`iam-service` esta construido como un microservicio Spring Boot con separacion por capas. La organizacion busca mantener los controladores delgados, concentrar los flujos en aplicacion y dejar la persistencia aislada en infraestructura.

## Vista General

```text
API REST
  -> Application DTOs / Orchestration / Services
      -> Core Platform Ports and Shared Components
      -> Infrastructure Persistence
          -> PostgreSQL, H2 en desarrollo, Flyway
```

## Capas

### API

Ubicacion principal:

```text
src/main/java/com/solveria/iamservice/api/
```

La capa API expone los endpoints REST, valida requests con Bean Validation y delega el trabajo a servicios u orquestadores.

Incluye:

- controladores REST;
- manejadores globales de excepciones;
- estructura estandar de errores;
- anotaciones OpenAPI.

Los controladores no deben contener logica de negocio. Su trabajo es recibir HTTP, validar entradas, llamar a aplicacion y devolver respuestas.

### Application

Ubicacion principal:

```text
src/main/java/com/solveria/iamservice/application/
```

Contiene la logica de aplicacion del servicio:

- DTOs de entrada y salida;
- servicios de usuarios, roles, permisos, branches, tokens y autorizacion;
- orquestadores para casos de uso que reutilizan componentes de `core-platform`;
- excepciones propias de la aplicacion.

Esta capa coordina reglas de IAM y valida restricciones como tenant, alcance de usuario y existencia de entidades relacionadas.

### Config

Ubicacion principal:

```text
src/main/java/com/solveria/iamservice/config/
```

Centraliza configuracion transversal:

- CORS;
- OpenAPI;
- imports explicitos desde `core-platform`;
- seguridad JWT;
- generacion y validacion de tokens;
- rate limiting;
- wiring de casos de uso.

`IamCoreImportsConfig` es relevante porque conecta explicitamente beans de `core-platform` sin escanear todo el paquete del core. Esto mantiene clara la relacion entre el microservicio y la libreria comun.

### Infrastructure

Ubicacion principal:

```text
src/main/java/com/solveria/iamservice/infrastructure/
```

Contiene persistencia JPA propia del servicio:

- entidades locales;
- repositorios Spring Data;
- proyecciones.

Tambien se usan entidades y repositorios de `core-platform`, registrados desde `IamServiceApplication` con `@EntityScan` y `@EnableJpaRepositories`.

## Persistencia

En desarrollo local el perfil `dev` usa H2 en memoria:

```text
jdbc:h2:mem:iam_dev
```

En Docker y produccion se usa PostgreSQL:

```text
jdbc:postgresql://iam-postgres:5432/iam_service
```

Las migraciones se gestionan con Flyway:

```text
src/main/resources/db/migration/
```

## Seguridad

El servicio usa JWT cuando `security.jwt.enabled=true`.

Componentes principales:

- `SecurityConfig`: cadenas de seguridad HTTP.
- `TokenSecurityConfig`: generacion y validacion criptografica de tokens.
- `JwtTokenService`: emision de access tokens y refresh tokens.
- `RevokedTokenValidator`: validacion de tokens revocados.
- `AccessTokenRevocationService`: registro de tokens invalidados.

Los endpoints publicos principales son login, refresh, health, info y documentacion OpenAPI. El resto de rutas se protege segun configuracion y authorities.

## Rate Limiting

El rate limit se aplica a rutas sensibles configuradas:

```text
/auth/login
/auth/refresh
```

Por defecto permite 5 requests por ventana de 60 segundos. Al exceder el limite responde `429 Too Many Requests`.

## Internacionalizacion

IAM usa la capa i18n comun de `core-platform`.

Los bundles locales viven en:

```text
src/main/resources/i18n/
```

Idiomas actuales:

- `messages_es.properties`
- `messages_de.properties`
- `messages_en.properties`
- `messages_pt.properties`

El soporte minimo planificado del proyecto es espanol y aleman.

## Observabilidad

El servicio expone Actuator:

- `/actuator/health`
- `/actuator/info`
- `/actuator/prometheus`

Los logs siguen formato estructurado con claves como `event=...`.

## Pruebas

Las pruebas estan organizadas en:

- arquitectura;
- servicios de aplicacion;
- rate limit;
- contratos MockMvc;
- Pact provider.

La validacion completa esperada es:

```powershell
.\mvnw.cmd clean install
```
