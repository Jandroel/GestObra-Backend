# Backend Architecture

GestObra backend is a modular Spring Boot API organized by business domain.

## Modules

- `auth`, `security`: login, refresh tokens, current user, JWT validation and Spring Security.
- `users`, `roles`: internal accounts, roles and permissions.
- `clients`, `projects`, `workers`, `projectworkers`: core project management.
- `materials`, `inventory`, `suppliers`, `purchases`: warehouse and purchasing.
- `progress`, `files`, `tasks`, `dailylogs`: site operations.
- `costs`, `dashboard`, `reports`: financial control, KPIs and reporting.
- `common`, `config`: shared responses, pagination, exceptions, tracing, OpenAPI and demo seeding.

## Conventions

- Controllers return `ApiResponse<T>` and paginated endpoints return `PageResponse<T>`.
- DTOs are used for all public API contracts.
- Services own business rules and transactions.
- Repositories are Spring Data JPA interfaces with explicit query methods when filters are needed.
- `GlobalExceptionHandler` is the single error response layer.
- Security is enforced by JWT plus `@PreAuthorize` role checks.

## Package Shape

Most feature modules use:

```text
controller/
dto/
entity/
enums/
mapper/
repository/
service/
```

Small read-only modules, such as `dashboard`, only include the layers they need.

## API Documentation

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

Bearer authentication is configured in OpenAPI through `bearerAuth`.
