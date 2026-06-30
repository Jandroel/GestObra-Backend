# Backend Commit Plan

The environment blocked Git initialization, so this file records the recommended branch and commit sequence for the independent `gestobra-backend` repository.

## Branches

- `main`
- `develop`
- `feature/authentication`
- `docs/initial-readme`
- `ci/initial-pipeline`

## Suggested Commit Sequence

1. `chore: initialize Spring Boot project`
   - `pom.xml`
   - `.gitignore`
   - base application class
   - base resource configuration

2. `chore: configure PostgreSQL and Flyway`
   - `application.yml`
   - `application-dev.yml`
   - `application-prod.yml`
   - Flyway migrations
   - Docker Compose PostgreSQL setup

3. `feat: add users and roles domain model`
   - `User`, `Role`, `Permission`
   - enums
   - repositories
   - DTOs and mappers

4. `feat: implement JWT authentication`
   - auth DTOs
   - `AuthService`
   - `JwtService`
   - auth controller
   - current user and password change endpoints

5. `feat: add role-based authorization`
   - security config
   - JWT filter
   - custom user details service
   - user, role and permission controllers

6. `test: add authentication service tests`
   - JWT tests
   - auth service tests
   - user service tests

7. `docs: add backend setup instructions`
   - `README.md`
   - `.env.example`
   - `LICENSE`
   - commit plan

8. `ci: add backend GitHub Actions workflow`
   - `.github/workflows/ci.yml`
   - Dockerfile

## Notes

- Keep `develop` as the integration branch.
- Merge `feature/authentication` into `develop` after tests pass.
- Merge `develop` into `main` only for a stable Phase 1 milestone.

## Phase 2 Suggested Commits

1. `feat: add client management module`
2. `feat: add project management module`
3. `feat: add worker management module`
4. `feat: implement worker assignment to projects`
5. `test: add project management service tests`
6. `docs: update project management API documentation`

## Phase 5 Suggested Commits

1. `feat: add project cost tracking`
   - Project expenses, cost summaries, breakdowns and over-budget listings.
   - Cost derivation from purchases, inventory, labor and expenses.

2. `feat: add dashboard and reports APIs`
   - Dashboard KPIs, cost summary, alerts and recent activity.
   - Report endpoints and prepared export response.

3. `test: cover costs dashboard reports services`
   - Expense rules, cost calculation and report filtering.

4. `docs: document costs dashboard reports backend`
   - README endpoints, rules, demo data and validation notes.

## Phase 6 Suggested Commits

1. `chore: verify backend production configuration`
   - Review Docker, `.env.example`, file storage variables and CI workflow.

2. `test: add backend final polish coverage`
   - Dashboard service tests.
   - Global exception handler tests.

3. `docs: complete backend technical docs`
   - API guide, architecture, security, database, testing, deployment and release checklist.

4. `docs: complete backend README for release`
   - Final setup, CI/CD, testing and documentation links.
