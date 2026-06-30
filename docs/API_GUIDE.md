# Backend API Guide

Base URL:

```text
http://localhost:8080/api/v1
```

## Authentication

1. `POST /auth/login` with demo credentials in local/demo environments.
2. Use the returned access token as `Authorization: Bearer <token>`.
3. Use `GET /auth/me` to load the authenticated user and permissions.
4. Use `POST /auth/refresh-token` when a refresh token is available.

## Response Format

Successful responses use:

```json
{
  "timestamp": "2026-06-30T12:00:00",
  "status": 200,
  "message": "Operation completed successfully",
  "data": {},
  "traceId": "trace-id"
}
```

Errors use the global error format with `validationErrors` when Bean Validation fails.

## Pagination

List endpoints commonly support:

- `page`
- `size`
- `sort`
- `search`

Domain filters are documented in the README and OpenAPI.

## Main API Areas

- `/auth`
- `/users`, `/roles`, `/permissions`
- `/clients`, `/projects`, `/workers`, `/projects/{projectId}/workers`
- `/materials`, `/inventory`, `/suppliers`, `/purchases`
- `/progress-reports`, `/evidences`, `/files`
- `/tasks`, `/daily-logs`
- `/costs`, `/dashboard`, `/reports`

## Reporting

Report endpoints return filtered JSON data. `POST /reports/export` currently returns `PREPARED`; binary file generation is intentionally not enabled in this version.
