# Backend Testing

Run tests from `gestobra-backend`:

```bash
mvn test
```

## Covered Areas

- JWT generation and validation.
- Auth service login and user state rules.
- User, client, project, worker and assignment rules.
- Material, inventory, supplier and purchase rules.
- Progress reports, evidence storage, tasks and daily logs.
- Project expenses and project cost calculations.
- Dashboard summary mapping.
- Reports export and pending task filtering.
- Global exception mapping.

## Local Environment Note

In this desktop environment, Maven execution has been blocked by Windows group policy error `1260`. The tests are present and should be run on a machine or CI runner without that restriction.

## Recommended CI Command

```bash
mvn test
```

The GitHub Actions workflow also builds the package with:

```bash
mvn -DskipTests package
```
