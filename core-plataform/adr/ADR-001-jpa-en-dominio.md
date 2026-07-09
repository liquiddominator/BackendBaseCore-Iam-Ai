# ADR-001: JPA en el Dominio como Deuda Tecnica Temporal

## Estado

Aceptado temporalmente.

Esta decision debe revisarse antes de una salida a produccion que requiera limites estrictos de Clean Architecture.

## Contexto

`core-platform` es una libreria Java reutilizable para servicios de Solveria. Esta construida sobre Spring Boot, JPA, DDD, arquitectura hexagonal y convenciones de Clean Architecture.

El modelo de dominio actual todavia contiene responsabilidades de persistencia en algunos puntos:

- Anotaciones JPA como `@Entity`, `@Table`, anotaciones de relaciones y mapeos de columnas.
- Clases de dominio que extienden clases base orientadas a persistencia.
- Specifications JPA o supuestos de persistencia cerca del codigo compartido o de dominio.

Las areas afectadas incluyen el dominio IAM y el modelo de auditoria:

- `Action`
- `Field`
- `Module`
- `Resource`
- `User`
- `Role`
- `Permission`
- `AuditLog`

Esto crea una dependencia real desde el dominio hacia tecnologia de infraestructura.

## Decision Arquitectonica

Se acepta el acoplamiento actual entre JPA y dominio como deuda tecnica temporal.

El proyecto puede seguir usando el modelo actual durante desarrollo, pero el trabajo nuevo debe evitar profundizar ese acoplamiento. Cualquier decision de preparacion para produccion debe revisar explicitamente este ADR y elegir una de estas rutas:

- completar el plan de remediacion, o
- registrar un nuevo ADR que explique por que este acoplamiento es aceptable en produccion.

## Justificacion

Sacar JPA de todos los modelos afectados es valioso, pero no es un cambio menor. Impacta entidades, repositorios, mappers, adapters, casos de uso y servicios que consumen `core-platform`.

Hacer el refactor de forma incremental es mas seguro que reescribir todos los limites de persistencia de una sola vez.

## Consecuencias

Positivas:

- El desarrollo puede continuar sin un refactor disruptivo.
- La deuda queda explicita y verificable.
- El equipo cuenta con una ruta clara de migracion.

Negativas:

- Los modelos de dominio no son totalmente agnosticos a persistencia.
- Cambiar la tecnologia de persistencia seria mas dificil.
- Los tests de dominio pueden cargar acoplamiento innecesario con framework.
- Nuevos colaboradores podrian copiar el patron si el limite no esta documentado.

## Criterios de Control

- Mantener activos los tests ArchUnit de capas existentes.
- No introducir nuevas dependencias JPA en modelos de dominio nuevos salvo justificacion explicita.
- Preferir puertos en `application` y adapters en `infrastructure`.
- Mantener ejemplos y notas de migracion en el plan de remediacion.

## Remediacion

El plan operativo vive en:

```text
docs/plan-remediacion-jpa-core-platform.md
```

El objetivo final es:

- Modelos de dominio puros, sin imports JPA.
- Entidades JPA ubicadas en `infrastructure/persistence/entity`.
- Mappers entre entidades JPA y modelos de dominio.
- Adapters de repositorio que dependan internamente de repositorios JPA y expongan puertos de aplicacion/dominio hacia afuera.
- Una regla ArchUnit activa que impida dependencias JPA dentro de paquetes de dominio.
