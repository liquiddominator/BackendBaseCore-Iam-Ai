# Scripts de AI Service

Este documento detalla para que sirve cada script de `ai-service/scripts`.

Los scripts estan pensados para ejecutarse desde la raiz de `ai-service` con PowerShell:

```powershell
.\scripts\<script>.ps1
```

## Resumen Rapido

| Script | Uso principal |
| --- | --- |
| `_lib.ps1` | Libreria compartida para scripts nuevos de dev. No se ejecuta directamente. |
| `dev-build.ps1` | Compila todos los modulos sin correr tests. |
| `dev-run.ps1` | Compila `ai-bootstrap` y ejecuta la app en foreground con perfil `dev`. |
| `dev-up.ps1` | Levanta PostgreSQL/pgvector con Docker Compose y espera healthcheck. |
| `dev-down.ps1` | Baja PostgreSQL/pgvector con Docker Compose. |
| `dev.ps1` | Build completo sin tests y ejecucion en `dev` en foreground. |
| `dev_db_up.ps1` | Levanta la DB con verificaciones avanzadas y asegura extension `vector`. |
| `dev_db_down.ps1` | Baja la DB; opcionalmente elimina volumenes. |
| `dev_up.ps1` | Compila, arranca el jar en background y espera `/actuator/health`. |
| `dev_down.ps1` | Detiene el proceso background iniciado por `dev_up.ps1`. |
| `dev_smoke.ps1` | Valida que `/actuator/health` responda `UP`. |
| `kill-port.ps1` | Mata el proceso que escucha en un puerto concreto. |
| `test.ps1` | Ejecuta `mvnw.cmd -q -B test`. |

## Scripts de Soporte

### `_lib.ps1`

Libreria interna usada por `dev_up.ps1` y `dev_down.ps1`.

Incluye funciones para:

- resolver la raiz del repo;
- crear directorios `.runtime`;
- validar si un puerto esta libre;
- consultar HTTP con `curl.exe`;
- esperar healthcheck;
- leer colas de logs;
- detener procesos por PID.

No debe ejecutarse directamente.

## Build y Tests

### `dev-build.ps1`

Compila el proyecto completo sin ejecutar tests:

```powershell
.\mvnw.cmd -DskipTests clean install
```

Uso recomendado cuando se quiere validar compilacion e instalar artefactos locales rapidamente.

### `test.ps1`

Ejecuta tests Maven en modo batch y quiet:

```powershell
.\mvnw.cmd -q -B test
```

Uso recomendado para validacion automatizada local.

## Ejecucion de la Aplicacion

### `dev-run.ps1`

Compila `modules/ai-bootstrap` con sus dependencias y luego ejecuta Spring Boot con perfil `dev` en foreground.

Parametros:

| Parametro | Default | Descripcion |
| --- | --- | --- |
| `-Port` | `0` | Si se informa, pasa `--server.port=<Port>` a Spring Boot. |

Ejemplos:

```powershell
.\scripts\dev-run.ps1
.\scripts\dev-run.ps1 -Port 8092
```

Este script mantiene la consola ocupada mientras la aplicacion corre.

### `dev.ps1`

Script simple de build y ejecucion en foreground.

Hace:

1. `.\mvnw.cmd -DskipTests clean install`
2. configura defaults de entorno:
   - `AI_SERVICE_PORT=8091` si no existe;
   - `IAM_ISSUER_URI=http://localhost:8080/realms/solveria` si no existe;
3. ejecuta `modules/ai-bootstrap` con `--spring.profiles.active=dev`.

Uso:

```powershell
.\scripts\dev.ps1
```

### `dev_up.ps1`

Script mas completo para levantar la aplicacion en background desde el jar.

Hace:

- valida que el puerto este libre;
- crea `.runtime/pids`, `.runtime/logs` y `.runtime/tmp`;
- compila `modules/ai-bootstrap` con `clean package` salvo que se use `-SkipBuild`;
- busca el jar en `modules/ai-bootstrap/target`;
- arranca `java -jar` en background;
- guarda el PID en `.runtime/pids/ai-bootstrap.pid`;
- redirige logs a `.runtime/logs/ai-bootstrap.out.log` y `.runtime/logs/ai-bootstrap.err.log`;
- espera que `/actuator/health` responda `UP`.

Parametros:

| Parametro | Default | Descripcion |
| --- | --- | --- |
| `-Profile` | `dev` | Perfil Spring activo. |
| `-Port` | `8091` | Puerto HTTP usado por la app. |
| `-BaseUrl` | `http://localhost:<Port>` | URL base para healthcheck. |
| `-HealthTimeoutSec` | `180` | Tiempo maximo de espera del healthcheck. |
| `-SkipBuild` | `false` | Omite compilacion y usa el jar existente. |
| `-KeepRunningOnFailure` | `false` | Si health falla, deja el proceso vivo para diagnostico. |

Ejemplo:

```powershell
.\scripts\dev_up.ps1 -Port 8091
```

### `dev_down.ps1`

Detiene la aplicacion iniciada por `dev_up.ps1`.

Hace:

- lee `.runtime/pids/ai-bootstrap.pid`;
- detiene ese proceso;
- elimina el archivo PID;
- opcionalmente mata cualquier proceso que escuche en el puerto indicado.

Parametros:

| Parametro | Default | Descripcion |
| --- | --- | --- |
| `-Port` | `0` | Si es mayor a 0, tambien detiene procesos que escuchen en ese puerto. |

Ejemplos:

```powershell
.\scripts\dev_down.ps1
.\scripts\dev_down.ps1 -Port 8091
```

## Base de Datos

### `dev-up.ps1`

Levanta los servicios definidos en `docker-compose.yml` y espera a que el servicio `postgres` quede `healthy`.

Uso:

```powershell
.\scripts\dev-up.ps1
```

Notas:

- Usa `docker compose up -d`.
- Espera hasta 60 intentos con intervalos de 2 segundos.
- Es una variante simple enfocada en levantar PostgreSQL/pgvector.

### `dev-down.ps1`

Baja los servicios de Docker Compose:

```powershell
docker compose down
```

Uso:

```powershell
.\scripts\dev-down.ps1
```

No elimina volumenes.

### `dev_db_up.ps1`

Levanta PostgreSQL/pgvector con controles adicionales.

Hace:

- valida que exista `docker-compose.yml`;
- valida Docker y `docker compose`;
- revisa conflictos del puerto host;
- ejecuta `docker compose -p ai-service -f docker-compose.yml up -d postgres`;
- resuelve el container id;
- espera healthcheck o `pg_isready`;
- ejecuta `CREATE EXTENSION IF NOT EXISTS vector`;
- verifica que la extension `vector` exista;
- imprime JDBC URL, DB URL enmascarada y comando `psql`.

Parametros:

| Parametro | Default | Descripcion |
| --- | --- | --- |
| `-ProjectName` | `ai-service` | Nombre de proyecto Docker Compose. |
| `-ServiceName` | `postgres` | Servicio Compose a levantar. |
| `-HealthTimeoutSec` | `180` | Timeout de healthcheck. |
| `-SkipVectorExtension` | `false` | No crea ni verifica extension `vector`. |
| `-ShowLogsOnFail` | `false` | Muestra logs del contenedor si falla health. |

Variables leidas:

| Variable | Default | Uso |
| --- | --- | --- |
| `AI_PG_BIND_HOST` | `127.0.0.1` | Host publicado por Docker. |
| `AI_PG_HOST_PORT` | `5434` | Puerto host de PostgreSQL. |
| `AI_PG_DB` | `ai_service` | Nombre de base. |
| `AI_PG_USER` | `postgres` | Usuario de base. |

Ejemplo:

```powershell
.\scripts\dev_db_up.ps1 -ShowLogsOnFail
```

### `dev_db_down.ps1`

Baja PostgreSQL/pgvector usando Docker Compose.

Parametros:

| Parametro | Default | Descripcion |
| --- | --- | --- |
| `-ProjectName` | `ai-service` | Nombre de proyecto Docker Compose. |
| `-ServiceName` | `postgres` | Servicio de referencia. |
| `-WithVolumes` | `false` | Ejecuta `docker compose down -v` y borra datos persistidos. |

Ejemplos:

```powershell
.\scripts\dev_db_down.ps1
.\scripts\dev_db_down.ps1 -WithVolumes
```

Usar `-WithVolumes` solo cuando se quiere reiniciar la base desde cero y reejecutar scripts de inicializacion.

## Validacion y Diagnostico

### `dev_smoke.ps1`

Valida el endpoint de salud de la aplicacion.

Hace:

- prueba `/actuator/health`;
- si la URL usa `localhost`, tambien intenta `127.0.0.1` y `[::1]`;
- verifica conectividad TCP antes de hacer HTTP;
- valida que el HTTP status sea `200`;
- valida que el JSON tenga `status=UP`.

Parametros:

| Parametro | Default | Descripcion |
| --- | --- | --- |
| `-BaseUrl` | `$env:AI_BASE_URL` o `http://localhost:8091` | URL base del servicio. |
| `-TimeoutSec` | `5` | Timeout por request HTTP. |
| `-Retries` | `1` | Reintentos por URL candidata. |

Ejemplo:

```powershell
.\scripts\dev_smoke.ps1 -BaseUrl http://localhost:8091 -Retries 3
```

### `kill-port.ps1`

Busca procesos escuchando en un puerto y los mata con `Stop-Process -Force`.

Parametros:

| Parametro | Default | Descripcion |
| --- | --- | --- |
| `-Port` | `8091` | Puerto a liberar. |

Ejemplos:

```powershell
.\scripts\kill-port.ps1
.\scripts\kill-port.ps1 -Port 8092
```

Usarlo como herramienta de diagnostico cuando una ejecucion falla porque el puerto ya esta ocupado.

## Nota Sobre Nombres

Existen dos familias de scripts:

- `dev-up.ps1` / `dev-down.ps1`: manejan Docker Compose de forma simple.
- `dev_up.ps1` / `dev_down.ps1`: manejan la aplicacion Java en background con PID, logs y healthcheck.

La diferencia entre guion medio y guion bajo es importante.
