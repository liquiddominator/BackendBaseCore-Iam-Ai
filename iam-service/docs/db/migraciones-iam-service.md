# Migraciones de Base de Datos de IAM Service

Las migraciones actuales viven en:

```text
src/main/resources/db/migration/
```

Flyway las ejecuta en orden por version cuando `spring.flyway.enabled=true`.

## Inventario Actual

| Version | Archivo | Proposito |
| --- | --- | --- |
| V1 | `V1__init_iam_schema.sql` | Crea el esquema base de IAM, credenciales, refresh tokens, auditoria e indices iniciales. |
| V2 | `V2__seed_default_actions.sql` | Inserta acciones base del tenant `SYSTEM`: create, read, update, delete y execute. |
| V3 | `V3__enterprise_user_scope_and_global_admin.sql` | Agrega jerarquia de roles, branches, scopes de usuario y compatibilidad de auditoria con el modelo de `core-platform`. |
| V4 | `V4__seed_global_admin_user.sql` | Inserta rol `ADMIN_GLOBAL`, usuario bootstrap global, credencial, asignacion de rol y scope global. |

## V1 - Esquema Inicial

Tablas creadas:

- `iam_module`
- `iam_resource`
- `iam_action`
- `iam_field`
- `iam_role`
- `iam_user`
- `iam_permission`
- `iam_user_roles`
- `iam_user_credential`
- `iam_refresh_token`
- `audit_log`

Tambien crea indices por tenant, usuario, rol, token y auditoria.

## V2 - Acciones Base

Inserta acciones para el tenant `SYSTEM`:

- `CREATE`
- `READ`
- `UPDATE`
- `DELETE`
- `EXECUTE`

Cada insert evita duplicados usando `WHERE NOT EXISTS`.

## V3 - Alcance Empresarial

Modifica `iam_role` agregando:

- `hierarchy_level`
- `parent_role_id`
- foreign key del rol padre

Crea:

- `iam_branch`
- `iam_user_scope`

Ajusta `audit_log` agregando:

- `action`
- `entity`
- `occurred_at`

Tambien relaja `event_type` para permitir compatibilidad con el modelo de auditoria compartido.

## V4 - Usuario Bootstrap

Crea datos iniciales para el tenant global:

```text
00000000-0000-0000-0000-000000000000
```

Datos insertados:

- rol `ADMIN_GLOBAL`;
- usuario `admin.global`;
- email `admin.global@gmail.com`;
- hash de password BCrypt;
- relacion usuario-rol;
- scope `GLOBAL`.

## Script Consolidado

En `docs/db/schema-postgresql-consolidado.txt` hay un script PostgreSQL armado a partir de estas migraciones.

Ese archivo sirve como referencia o bootstrap manual, pero Flyway sigue siendo la fuente operativa recomendada para ambientes de aplicacion.
