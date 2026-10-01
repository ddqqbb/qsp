# QSP local PostgreSQL and Redis

This Compose stack is for local development only. It uses PostgreSQL `18.6` and Redis `8.10.2`. PostgreSQL data lives in a named volume; Redis is disposable and does not persist data. Both published ports bind only to `127.0.0.1`.

From the repository root:

```sh
docker compose -f docker/compose.yml config
docker compose -f docker/compose.yml pull
docker compose -f docker/compose.yml up -d --wait
docker compose -f docker/compose.yml ps
```

Health and version checks:

```sh
docker compose -f docker/compose.yml exec postgres pg_isready -U qsp_local -d qsp
docker compose -f docker/compose.yml exec postgres psql -U qsp_local -d qsp -tAc 'SHOW server_version'
docker compose -f docker/compose.yml exec redis redis-cli ping
docker compose -f docker/compose.yml exec redis redis-cli INFO server
```

The defaults are local-only: database `qsp`, user `qsp_local`, password `qsp_local_only_change_me`, and ports `5432` / `6379`. Override them through `QSP_DB_NAME`, `QSP_DB_USERNAME`, `QSP_DB_PASSWORD`, `QSP_POSTGRES_PORT`, and `QSP_REDIS_PORT` in the environment. To use a Git-ignored `docker/.env` file, add `--env-file docker/.env` to each Compose command. Use `QSP_COMPOSE_PROJECT` to isolate another checkout. Do not reuse production credentials. The backend `local` profile reads `QSP_DB_URL`, `QSP_DB_USERNAME`, `QSP_DB_PASSWORD`, `QSP_REDIS_HOST`, and `QSP_REDIS_PORT`; set `QSP_DB_URL` to `jdbc:postgresql://localhost:5432/qsp` for the defaults and adjust it if the port or database name changes. Redis has no application client yet and is never authoritative business storage.

PostgreSQL initializes its user, password, and database only when the named volume is empty. Changing those variables later does not rewrite an existing database.

Stop the stack while keeping PostgreSQL data:

```sh
docker compose -f docker/compose.yml down
```

Restart it with `docker compose -f docker/compose.yml up -d --wait`. To discard the named PostgreSQL volume, run `docker compose -f docker/compose.yml down -v` **only after confirming the project namespace and volume**. **DELETES LOCAL DEVELOPMENT DATA.** The integration test uses its own Testcontainers PostgreSQL instance and does not depend on this Compose stack.
