# Backend Database

GestObra uses PostgreSQL with Flyway migrations.

## Flyway

Migration files live in:

```text
src/main/resources/db/migration
```

Current migration sequence:

```text
V1  users, roles and permissions schema
V2  base role and permission seed
V3  demo user placeholder seed
V4  project management schema
V5  project management demo data
V6  inventory and purchases schema
V7  inventory and purchases demo data
V8  site progress schema
V9  site progress demo data
V10 costs schema
V11 costs, dashboard and reports demo data
```

Do not rewrite an applied migration. Add a new numbered migration for future schema changes.

## Demo Data

Demo data is fictitious and designed for local/demo environments:

- demo users and roles
- clients, projects, workers and assignments
- materials, suppliers, purchases and inventory movements
- progress reports, evidence metadata, tasks and daily logs
- project expenses and reporting permissions

## JPA

`spring.jpa.hibernate.ddl-auto=validate` is used so Flyway remains the source of truth for schema creation.
