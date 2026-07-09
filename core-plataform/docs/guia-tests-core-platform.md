# Guia de Tests de Core Platform

Guia de tests existentes para `core-platform`.

## Comandos

Desde la raiz `core-plataform`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean install
.\mvnw.cmd -pl core-platform -am test
```

## Suite existente

Actualmente existe una suite:

```text
core-platform/src/test/java/com/solveria/core/architecture/CoreArchitectureTest.java
```

Es una suite ArchUnit que importa el paquete `com.solveria.core`.

## Tests activos

### domainMustNotDependOnOtherLayers

Verifica que las clases en paquetes `..domain..` no dependan de:

- `..application..`
- `..infrastructure..`
- `..api..`

Esta regla protege la independencia del dominio.

### applicationMustNotDependOnInfrastructure

Verifica que las clases en paquetes `..application..` no dependan de `..infrastructure..`.

Esta regla protege el sentido de dependencias de la arquitectura hexagonal: la aplicacion puede definir puertos, pero no acoplarse a adapters concretos.

## Test documentado pero deshabilitado

### domainShouldNotDependOnJpa_DISABLED_KNOWN_DEBT

Este test esta comentado con `// @Test`.

Objetivo futuro:

```text
domain no debe depender de jakarta.persistence.. ni javax.persistence..
```

Esta deshabilitado porque existe deuda tecnica conocida documentada en:

```text
adr/ADR-001-jpa-en-dominio.md
```

Cuando la separacion JPA/domain este terminada, se debe reactivar el `@Test` y habilitar `rule.check(classes)`.

## Interpretacion de fallos

Si falla `domainMustNotDependOnOtherLayers`, alguna clase de dominio esta importando o usando tipos de aplicacion, infraestructura o API. La correccion suele ser mover contratos al dominio o invertir la dependencia mediante puertos.

Si falla `applicationMustNotDependOnInfrastructure`, algun caso de uso o servicio de aplicacion depende directamente de una implementacion concreta. La correccion habitual es depender de un port en `application/port` e implementar ese port en `infrastructure`.

## Agregar nuevos tests

- Ubicar tests de arquitectura en `src/test/java/com/solveria/core/architecture`.
- Usar ArchUnit para reglas de dependencia entre capas.
- Agregar tests unitarios cerca del dominio funcional cuando aparezca logica de negocio no trivial.
- Evitar tests que dependan de `target/`, del orden del filesystem o de estado local de IDE.
