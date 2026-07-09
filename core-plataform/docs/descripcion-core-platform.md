# Que es Core Platform

`core-platform` es la libreria base reutilizable para los servicios de Solveria. Su objetivo es concentrar capacidades transversales y modelos comunes para que los microservicios verticales no repitan infraestructura, convenciones ni reglas base.

No es una aplicacion ejecutable por si misma. Es un modulo Maven con empaquetado `jar` que otros servicios consumen como dependencia.

## Para que sirve

- IAM base: modelos de roles, permisos, usuarios, recursos, modulos, acciones y campos.
- Puertos de aplicacion: contratos para repositorios y casos de uso.
- Persistencia JPA reusable: entidades, repositories, adapters, mappers y specifications.
- Auditoria: eventos, logs, query service, repository y adapter de consulta.
- Observabilidad: correlation id, logging context y metricas para ejecucion de casos de uso.
- Seguridad contextual: contexto de usuario, contexto de tenant y filtro de seguridad.
- Shared kernel: excepciones base, eventos de dominio, publicador de eventos, specifications y `BaseEntity`.
- Recursos comunes: configuraciones YAML para seguridad, cache, multitenancy, observabilidad, i18n y AI.

## Rol arquitectonico

El modulo funciona como un shared kernel controlado. Define conceptos estables y reutilizables que pueden ser usados por servicios como `iam-service`, `ai-service` u otros verticales futuros.

La intencion es que cada servicio vertical mantenga su caso de negocio propio, mientras `core-platform` aporta piezas comunes: contratos compartidos, modelos transversales, adapters reutilizables y convenciones uniformes.

## Capas

- `domain`: modelos, value objects, servicios de dominio y excepciones.
- `application`: comandos, queries, puertos y casos de uso.
- `infrastructure`: adapters, repositories, mappers, entities y detalles de persistencia.
- `shared`: elementos comunes de bajo nivel.
- `observability` y `security`: capacidades transversales.

## Limites

`core-platform` no deberia contener reglas especificas de un producto vertical concreto. Si una regla pertenece solamente a un servicio, debe vivir en ese servicio.

Tampoco deberia convertirse en un modulo donde todo lo reusable acaba por defecto. La regla practica es mover algo al core solo cuando mas de un servicio lo necesita o cuando representa una convencion de plataforma que debe ser uniforme.

## Deuda tecnica conocida

Existe una deuda documentada en `adr/ADR-001-jpa-en-dominio.md`: algunas clases de dominio aun conviven con dependencias JPA. La suite de arquitectura ya tiene una regla preparada para documentar ese problema, pero esta deshabilitada hasta completar la separacion.
