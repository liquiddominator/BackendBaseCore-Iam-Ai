# Descripcion de IAM Service

`iam-service` es el microservicio responsable de la identidad, autenticacion, autorizacion y administracion de accesos dentro de PeopleSchool.

Su objetivo es centralizar las capacidades relacionadas con usuarios, roles, permisos, sedes, tokens y reglas de acceso por tenant, para que el resto de servicios no tengan que implementar esta logica por separado.

## Para Que Sirve

IAM Service sirve para:

- Autenticar usuarios y emitir tokens de acceso.
- Renovar tokens mediante refresh tokens.
- Revocar sesiones o tokens cuando un usuario cierra sesion.
- Administrar usuarios de un tenant.
- Administrar roles de un tenant.
- Asignar permisos a roles.
- Consultar permisos disponibles.
- Administrar sedes o branches.
- Controlar el alcance de acceso de un usuario, por ejemplo acceso global o limitado a sedes.
- Registrar eventos relevantes de auditoria relacionados con operaciones IAM.
- Aplicar seguridad JWT sobre endpoints protegidos.
- Responder errores de forma consistente e internacionalizada.

## Responsabilidades Principales

### Autenticacion

El servicio recibe credenciales, valida usuarios y genera tokens JWT. Tambien permite renovar tokens y cerrar sesion mediante revocacion del access token o refresh token segun corresponda.

### Autorizacion

El servicio modela permisos, roles y reglas de acceso. Permite consultar permisos y asignarlos a roles, ademas de verificar restricciones por tenant y alcance de usuario.

### Gestion de Usuarios

Permite crear, consultar y actualizar usuarios, asociandolos a roles y a un alcance de acceso.

### Gestion de Sedes

Permite crear y consultar sedes por tenant. Esta informacion se usa para limitar accesos cuando un usuario no tiene alcance global.

### Internacionalizacion

Los errores y validaciones visibles por API usan claves i18n. Actualmente el proyecto esta preparado como minimo para espanol y aleman, apoyandose en la capa comun provista por `core-platform`.

### Auditoria

El servicio registra acciones relevantes en `audit_log` usando la infraestructura comun disponible en `core-platform`.

## Relacion con Core Platform

`iam-service` consume `core-platform` como dependencia de libreria. No ejecuta `core-platform` como servicio.

Desde `core-platform` reutiliza piezas comunes como:

- modelos y puertos base de IAM;
- adaptadores y repositorios compartidos;
- excepciones comunes;
- auditoria;
- internacionalizacion;
- soporte transversal de arquitectura.

## Lo Que No Hace

Este servicio no debe encargarse de:

- reglas academicas o escolares especificas;
- procesamiento de IA;
- logica de otros dominios funcionales;
- frontend o experiencia de usuario;
- ejecutar `core-platform` como proceso independiente.

Su limite natural es proveer identidad, permisos y acceso para el resto de la plataforma.
