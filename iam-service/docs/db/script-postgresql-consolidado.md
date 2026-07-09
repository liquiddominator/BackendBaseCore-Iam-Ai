# Script PostgreSQL Consolidado

El archivo `schema-postgresql-consolidado.txt` contiene un script SQL armado a partir de las migraciones actuales de Flyway (`V1` a `V4`).

## Objetivo

El script sirve para:

- entender el esquema final esperado de IAM en PostgreSQL;
- revisar tablas, indices, constraints y datos bootstrap en un solo lugar;
- levantar manualmente una base de referencia si fuera necesario;
- facilitar auditorias tecnicas o revisiones de infraestructura.

## Que Incluye

Incluye:

- tablas base de IAM;
- tablas de credenciales y refresh tokens;
- tabla de auditoria;
- jerarquia de roles;
- branches;
- scopes de usuario;
- indices;
- acciones base del tenant `SYSTEM`;
- rol y usuario bootstrap `ADMIN_GLOBAL`;
- scope global del usuario bootstrap.

## Como Ejecutarlo Manualmente

Ejemplo con `psql`:

```powershell
psql -h localhost -p 5432 -U iam_user -d iam_service -f docs/db/schema-postgresql-consolidado.txt
```

Si se ejecuta dentro del contenedor de PostgreSQL:

```powershell
docker exec -i iam-postgres psql -U iam_user -d iam_service < docs/db/schema-postgresql-consolidado.txt
```

## Relacion con Flyway

Este script no reemplaza las migraciones de Flyway.

En ejecucion normal del servicio, la fuente operativa debe seguir siendo:

```text
src/main/resources/db/migration/
```

El script consolidado es una vista acumulada. Si se agregan nuevas migraciones, este archivo debe actualizarse manualmente para seguir representando el estado final esperado.

## Consideraciones

- El script usa `CREATE TABLE IF NOT EXISTS` e inserts con `WHERE NOT EXISTS` para reducir riesgo de duplicados.
- No registra entradas en `flyway_schema_history`.
- Si se usa en una base que luego ejecutara Flyway, puede haber conflicto porque Flyway no sabra que esos cambios ya fueron aplicados.
- Para ambientes reales se recomienda crear la base vacia y dejar que Flyway ejecute las migraciones.
