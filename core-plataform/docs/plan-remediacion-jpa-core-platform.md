# Plan de Remediacion JPA de Core Platform

Este plan describe como remover de forma incremental las dependencias JPA del modelo de dominio de `core-platform`.

## Objetivo

Mover las responsabilidades de persistencia fuera de las clases de dominio y llevarlas a infraestructura.

Forma esperada:

- Los modelos de dominio contienen solo estado y comportamiento de negocio.
- Las entidades JPA viven en `infrastructure/persistence/entity`.
- Los mappers traducen entre modelos de dominio y entidades JPA.
- Los adapters de repositorio aislan Spring Data JPA de los puertos de aplicacion/dominio.
- ArchUnit hace cumplir el limite cuando la remediacion este completa.

## Modelos afectados

Orden recomendado:

1. `Action`
2. `Field`
3. `Module`
4. `Resource`
5. `User`
6. `Role`
7. `Permission`
8. `AuditLog`

Conviene empezar por los modelos mas simples para validar el patron antes de tocar modelos con relaciones pesadas.

## Patron de refactor

Para cada modelo:

1. Dejar el modelo de dominio libre de persistencia.
2. Crear o actualizar la entidad JPA en `infrastructure/persistence/entity`.
3. Crear o actualizar un mapper en `infrastructure/persistence/mapper`.
4. Actualizar el repositorio Spring Data para que use la entidad JPA.
5. Actualizar el adapter para convertir entre JPA y dominio.
6. Asegurar que los casos de uso dependan de puertos, no de repositorios JPA.
7. Ejecutar tests antes de avanzar al siguiente modelo.

## Ejemplo de forma esperada

Dominio puro:

```java
public class Action {
    private final Long id;
    private String name;
    private String description;

    public Action(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
}
```

Entidad JPA:

```java
@Entity
@Table(name = "iam_action")
public class ActionJpaEntity extends BaseEntity {
    @Column(nullable = false)
    private String name;

    private String description;
}
```

Mapeador:

```java
@Component
public class ActionJpaMapper {
    public Action toDomain(ActionJpaEntity entity) {
        return new Action(entity.getId(), entity.getName(), entity.getDescription());
    }
}
```

## Lista de Verificacion de Pruebas

Para cada modelo:

- Compilar `core-platform`.
- Ejecutar tests unitarios del codigo de dominio/aplicacion afectado.
- Ejecutar tests de repositorio o adapter si existen.
- Ejecutar la suite completa del modulo.
- Ejecutar servicios dependientes que consumen el modelo cambiado, especialmente `iam-service`.

Comandos:

```powershell
.\mvnw.cmd -pl core-platform -am test
.\mvnw.cmd clean install
```

Al validar un servicio dependiente:

```powershell
cd ..\iam-service
.\mvnw.cmd clean verify
```

## Desafios conocidos

Relaciones:

`Role`, `User` y `Permission` contienen relaciones. Deben refactorizarse despues de los modelos simples. Es preferible hacer fetch explicito en adapters y evitar supuestos de lazy loading en codigo de dominio.

Entidad base:

Si `BaseEntity` tiene anotaciones JPA, debe quedarse en el modelo de persistencia o separarse en una abstraccion pura de dominio y una clase base JPA.

Consumidores aguas abajo:

Los servicios pueden importar modelos de dominio directamente. Hay que preservar APIs publicas de dominio cuando sea posible y mover los cambios exclusivos de persistencia detras de adapters.

## Definicion de terminado

- No hay imports `jakarta.persistence.*` ni `javax.persistence.*` en paquetes de dominio.
- Las entidades JPA viven bajo infraestructura.
- Existen mappers para traducir persistencia/dominio.
- Los adapters exponen puertos y ocultan Spring Data JPA.
- El build de `core-platform` pasa.
- Los servicios dependientes compilan correctamente.
- ArchUnit incluye una regla activa que impide dependencias JPA en paquetes de dominio.
