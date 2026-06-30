# Backend Deployment

## Local Docker

From `gestobra-backend`:

```bash
docker compose up --build
```

This starts:

- PostgreSQL on port `5432`
- Backend API on port `8080`

## Environment Variables

Required or recommended variables:

```text
SPRING_PROFILES_ACTIVE
DB_HOST
DB_PORT
DB_NAME
DB_USER
DB_PASSWORD
JWT_SECRET
JWT_EXPIRATION_MINUTES
JWT_REFRESH_EXPIRATION_DAYS
CORS_ALLOWED_ORIGINS
FILE_STORAGE_PATH
EVIDENCE_STORAGE_PATH
EVIDENCE_MAX_SIZE_BYTES
```

Use strong production secrets outside the repository. `.env.example` is only a template.

## CI/CD

GitHub Actions workflow:

```text
.github/workflows/ci.yml
```

The workflow checks out the repository, sets up Java 21, caches Maven dependencies, runs tests and builds the package.

## Production Notes

- Use `SPRING_PROFILES_ACTIVE=prod`.
- Set a strong `JWT_SECRET`.
- Configure persistent PostgreSQL storage.
- Configure persistent evidence file storage.
- Restrict CORS to trusted frontend origins.
