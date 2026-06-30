# GestObra Backend

API REST de **GestObra**, una aplicación web orientada a la gestión operativa de obras de construcción. El backend centraliza la lógica de negocio, seguridad, persistencia y exposición de servicios para administrar proyectos, clientes, trabajadores, materiales, inventario, compras, avances, tareas, bitácoras, costos, paneles e informes.

Repositorio: https://github.com/Jandroel/GestObra-Backend

## Objetivo del Proyecto

GestObra busca reemplazar el uso disperso de hojas de cálculo, mensajes, archivos sueltos y controles manuales en pequeñas y medianas empresas constructoras. La aplicación permite dar seguimiento a la ejecución de obras, controlar materiales, registrar compras, monitorear costos y consultar indicadores operativos desde una plataforma integrada.

Este repositorio contiene exclusivamente el backend. El frontend se mantiene en un repositorio independiente:

```text
https://github.com/Jandroel/GestObra-Frontend
```

## Funcionalidades Principales

- Autenticación con JWT y tokens de refresco.
- Control de acceso por roles y permisos.
- Administración de usuarios del sistema.
- Gestión de clientes y proyectos de obra.
- Registro de trabajadores y asignaciones a proyectos.
- Catálogo de materiales con umbrales de stock.
- Movimientos de inventario: entradas, salidas, devoluciones, pérdidas y ajustes.
- Gestión de proveedores y órdenes de compra.
- Registro de avances de obra y evidencias.
- Tareas por proyecto con prioridad, estado, responsables y vencimientos.
- Bitácoras diarias con actividades, incidencias y materiales usados.
- Costos por proyecto: compras, inventario, mano de obra y gastos adicionales.
- Panel operativo con indicadores, alertas y actividad reciente.
- Reportes para avance, costos, compras, inventario, trabajadores y tareas.

## Tecnologías

- Java 21
- Spring Boot 3.3
- Spring Web
- Spring Security
- Spring Data JPA
- Bean Validation
- Flyway
- PostgreSQL
- H2 para ejecución local sin Docker
- JWT
- Springdoc OpenAPI
- Maven
- JUnit y Mockito

## Arquitectura General

```text
src/main/java/com/gestobra
  auth/             Autenticación y tokens
  users/            Usuarios del sistema
  roles/            Roles y permisos
  clients/          Clientes
  projects/         Proyectos
  workers/          Trabajadores
  projectworkers/   Asignaciones de trabajadores
  materials/        Materiales
  inventory/        Inventario y movimientos
  suppliers/        Proveedores
  purchases/        Compras
  progress/         Avances y evidencias
  tasks/            Tareas
  dailylogs/        Bitácoras
  costs/            Costos
  dashboard/        Indicadores del panel
  reports/          Reportes
  common/           Respuestas, errores y utilidades
  config/           Configuración
  security/         Seguridad transversal
```

La API trabaja con DTOs de entrada y salida para evitar exponer entidades JPA directamente.

## Perfiles

| Perfil | Uso |
| --- | --- |
| `local` | Ejecuta la aplicación con H2 en memoria. Es útil cuando no se dispone de Docker o PostgreSQL. |
| `dev` | Habilita datos de ejemplo y configuración cómoda para desarrollo. |
| `prod` | Configuración orientada a despliegue con variables externas. |

Para desarrollo local se recomienda:

```bash
export SPRING_PROFILES_ACTIVE=local,dev
```

## Variables de Entorno

| Variable | Descripción |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | Perfiles activos de Spring. |
| `DB_HOST` | Host de PostgreSQL. No se usa con el perfil `local`. |
| `DB_PORT` | Puerto de PostgreSQL. |
| `DB_NAME` | Nombre de la base de datos. |
| `DB_USER` | Usuario de la base de datos. |
| `DB_PASSWORD` | Contraseña de la base de datos. |
| `JWT_SECRET` | Secreto para firmar tokens JWT. Debe definirse fuera del repositorio. |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos para el frontend. |
| `EVIDENCE_STORAGE_PATH` | Ruta de almacenamiento local para evidencias. |
| `EVIDENCE_MAX_SIZE_BYTES` | Tamaño máximo permitido para evidencias. |

El archivo `.env.example` sirve como plantilla. No se deben subir archivos `.env` reales al repositorio.

## Ejecución Local Sin Docker

Desde la raíz del repositorio backend:

```bash
export SPRING_PROFILES_ACTIVE=local,dev
export JWT_SECRET=local_development_secret_replace_before_production_0123456789
export CORS_ALLOWED_ORIGINS=http://localhost:4200

mvn spring-boot:run
```

URLs útiles:

```text
API:        http://localhost:8080/api/v1
Swagger:    http://localhost:8080/swagger-ui/index.html
H2 Console: http://localhost:8080/h2-console
```

Para el perfil `local`, la consola H2 usa:

```text
JDBC URL: jdbc:h2:mem:gestobra_local
User:     sa
Password: dejar vacío
```

## Ejecución Con Docker

Docker es opcional. Si está disponible:

```bash
docker compose up --build
```

Este comando levanta PostgreSQL y la API en el puerto `8080`.

## Datos de Desarrollo

El perfil `dev` puede cargar datos de ejemplo para facilitar pruebas funcionales y visuales. Por seguridad, las credenciales de acceso no se documentan en el README público. En un entorno real deben ser entregadas por el administrador del sistema o configuradas mediante el proceso interno de despliegue.

## Pruebas

```bash
mvn test
```

## Build

```bash
mvn -DskipTests package
```

El artefacto se genera en:

```text
target/
```

## Documentación de API

Con la aplicación ejecutándose:

```text
http://localhost:8080/swagger-ui/index.html
```

## CI/CD

El repositorio incluye un workflow de GitHub Actions en:

```text
.github/workflows/ci.yml
```

El pipeline ejecuta:

- Configuración de Java 21.
- `mvn test`.
- Empaquetado con Maven.

## Ramas

- `main`: rama estable.
- `develop`: rama de integración.

Flujo recomendado:

```bash
git init
git branch -M main
git remote add origin https://github.com/Jandroel/GestObra-Backend.git

git add .
git commit -m "feat: agregar base del backend de gestobra"
git push -u origin main

git checkout -b develop
git push -u origin develop
```

Si el remoto ya existe:

```bash
git remote set-url origin https://github.com/Jandroel/GestObra-Backend.git
```

## Recomendaciones de Producción

- Usar PostgreSQL y no el perfil `local`.
- Definir `JWT_SECRET` mediante variables de entorno o gestor de secretos.
- Configurar CORS con el dominio real del frontend.
- Usar almacenamiento persistente para evidencias.
- No versionar `.env`, logs, bases locales, archivos subidos ni datos sensibles.
