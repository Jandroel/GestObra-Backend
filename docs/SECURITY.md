# Backend Security

## Authentication

- Stateless JWT authentication.
- Access token and refresh token are signed JWTs.
- Passwords are stored with BCrypt.
- `/api/v1/auth/login`, `/api/v1/auth/refresh-token`, Swagger and OpenAPI are public.
- All other API routes require authentication.

## Authorization

Endpoint authorization is enforced with `@PreAuthorize`.

Primary roles:

- `ADMIN`
- `MANAGER`
- `SUPERVISOR`
- `WAREHOUSE_MANAGER`
- `CLIENT` is modeled for future limited access.

## CORS

Allowed origins are configured through:

```text
CORS_ALLOWED_ORIGINS
```

Multiple origins can be comma-separated.

## Files

Evidence files are stored under the configured storage path. API responses expose file API URLs, not operating-system paths.

Supported storage variables:

```text
FILE_STORAGE_PATH
EVIDENCE_STORAGE_PATH
EVIDENCE_MAX_SIZE_BYTES
```

`EVIDENCE_STORAGE_PATH` remains supported for backwards compatibility; `FILE_STORAGE_PATH` is documented as the general deployment alias.

## Secrets

Do not commit `.env` files, real JWT secrets, database passwords, private keys, personal email addresses or production credentials. Use `.env.example` as a placeholder-only template.
