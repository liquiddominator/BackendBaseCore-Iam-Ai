# Guia de Ejecucion de Core Platform

Guia para compilar, instalar y verificar el modulo `core-platform`.

## Requisitos

- Java 21 o superior.
- Maven 3.8.1 o superior. Se recomienda usar el wrapper incluido.
- PowerShell en Windows o una terminal compatible con `mvnw` en Linux/macOS.

## Comandos desde la raiz del agregador

```powershell
cd C:\Users\liquido\Desktop\PeopleSchool-Backend\core-plataform
.\mvnw.cmd clean install
```

Compilar sin ejecutar tests:

```powershell
.\mvnw.cmd -DskipTests clean install
```

Ejecutar solo el modulo `core-platform` junto con lo necesario del reactor:

```powershell
.\mvnw.cmd -pl core-platform -am clean install
```

Reanudar desde el modulo si Maven fallo luego del parent:

```powershell
.\mvnw.cmd clean install -rf :core-platform
```

## Comandos desde la carpeta del modulo

```powershell
cd C:\Users\liquido\Desktop\PeopleSchool-Backend\core-plataform\core-platform
..\mvnw.cmd clean install
```

## Formato

Spotless se ejecuta en `validate`. La configuracion usa `googleJavaFormat` estilo `AOSP`, remueve imports no usados, limpia espacios al final y fuerza `lineEndings` a `UNIX`.

```powershell
.\mvnw.cmd spotless:check
.\mvnw.cmd spotless:apply
```

## Artefacto generado

```text
core-platform/target/core-platform-1.0.0-SNAPSHOT.jar
```

Tambien instala el artefacto en:

```text
%USERPROFILE%\.m2\repository\com\solveria\core-platform\1.0.0-SNAPSHOT\
```

## Uso desde otros servicios

```xml
<dependency>
    <groupId>com.solveria</groupId>
    <artifactId>core-platform</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```
