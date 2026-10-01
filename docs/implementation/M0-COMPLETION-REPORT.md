# M0 Completion Report — M0-EXIT-B01

Date: 2026-10-01  
Milestone: M0  
Exit review state: **ACCEPTED — Human decision**
Accepted revision: `61c58ba7b5e43cbe5a4340204e8be04477baf58c`
Earlier review revision: `0da3666a5f2d9423e723841135f83b2b7e4eb6d7`
Attempt 1/2 entry working tree: CLEAN; attempt 3 entry includes the uncommitted attempt 2 tracking report

## Work Units and attempts

Human confirmed M0-W01-B01 through M0-W06-B01 and the latest pushed GitHub Actions workflow as passed. The workflow's `backend-quality` and `frontend-quality` jobs are present; remote green status is Human-provided evidence, not a new remote CI query in this review.

- Attempt 1: **BLOCKED / ENVIRONMENT_FAILURE**. Codex sandbox could not access `/var/run/docker.sock`; review stopped. This was not classified as a QSP product failure.
- Attempt 2: **REWORK_REQUIRED / TEST_DEFECT**. Human independently verified daemon/current-user access. Sandbox retry still denied; approved current-user execution made `docker info` and `docker ps` succeed. The full review found that Playwright smoke asserted obsolete W06 placeholder text. No sudo/root, Docker configuration change, group change, restart, or autostart change.
- Attempt 3: **READY_FOR_REVIEW**. Only `unm/tests/e2e/bootstrap.spec.ts` was changed in source. L1 targeted smoke, L2 frontend checks, and the full M0 exit regression passed. Previous failed attempts remain recorded in this report, WORK-UNIT-LOG and RISK-REGISTER.

## Toolchains

| Item | Verified result |
|---|---|
| Java / javac | Temurin 25.0.4 |
| Maven Wrapper | 3.9.14; wrapper files tracked |
| Spring Boot / Modulith | 4.1.1 / 2.1.1 in POM |
| Node / npm | 24.21.0 / 11.19.0 |
| Vue / Vite | 3.5.43 / 8.3.2 |
| PostgreSQL / Redis | Compose and actual runtime 18.6 / 8.10.2 |
| Docker / Compose | Engine 29.6.1 / Compose v5.2.0 |

## Backend

`./mvnw verify`, `scripts/verify-backend.sh`, and `scripts/verify-all.sh` passed. Surefire: 4 tests; Failsafe: 1 PostgreSQL 18.6 Testcontainers test; zero failures, errors, skips. Root package `com.qsp`, main class `com.qsp.QspApplication`; no `com.ai.qsp`. Flyway migration directory and empty-schema baseline exist; no business migrations yet. PostgreSQL Testcontainers and Flyway provide SQL/infrastructure smoke; H2 is not the sole proof. jOOQ is configured as M0 baseline, business schema generation deferred.

The built JAR started on a temporary local port. `/actuator/health` returned `UP`, `/actuator/info` returned application version `0.0.1-SNAPSHOT`, actual source revision and verified build identity hash; `/actuator/env` returned 404. Only `health,info` are exposed. The process was stopped after the smoke.

## Frontend

`npm ci` installed 323 packages from the tracked lockfile. Lint/Prettier, strict TypeScript typecheck, 2 Vitest tests, 1 Node identity test, Vite production build, and `npm run verify:dist` passed. `scripts/verify-all.sh` passed. Vite manifest and content-hashed JS/CSS exist. No public `.map`, Service Worker, Workbox runtime, or remote script in the built HTML; dist integrity passed.

Attempt 2 Playwright smoke **failed as a TEST_DEFECT**: `unm/tests/e2e/bootstrap.spec.ts` asserted obsolete `Build identity pending M0-W06` text while the built page displayed actual W06 identity. In attempt 3 the test was updated to verify the visible bootstrap heading/content and the three public runtime fields (`Frontend build`, `Source revision`, `Build identity hash`) with valid value formats. It does not fix a Git SHA, identity hash or `builtAt`. The first L1 test run exposed template whitespace in the test regex; after correcting only that test pattern, targeted smoke passed. The first L2 run caught a Prettier issue in the test; after formatting it, the complete L2 sequence passed: lint, typecheck, tests, build, dist integrity and `test:e2e` (1 browser test). No assertion was removed, test skipped, timeout increased, or retry added.

## Infrastructure and build identity

`docker compose config` parsed. PostgreSQL and Redis became Healthy; SQL `SHOW server_version` yielded `18.6`, Redis `INFO server` yielded `8.10.2`, and Redis PING returned PONG. Both published ports bind `127.0.0.1`. Local credential defaults are development placeholders. Compose was stopped with `down`; `qsp-local_postgres_data` remains. In attempt 3, `scripts/verify-all.sh` ran while Compose was stopped and independently started PostgreSQL 18.6 Testcontainers on ephemeral port `32787`, distinct from Compose 5432. Compose was then started, both services and actual versions checked again, and stopped while preserving the volume.

Attempt 2 build info used actual HEAD and `CLEAN`, with backend/frontend hashes `d391ce451d246564336043f4622a36e26eb7e69d13a92aa0ba4207679325e263` / `3d8cd359a665ba0ce4903ce1d129b95127206e6f5138e631cfe655fab4af75c5`. Attempt 3 regenerated build info uses the same actual HEAD and truthfully records `DIRTY` because the test and review tracking are uncommitted; recomputed NUL-delimited SHA-256 identities match `1b79ac64e9b32639f0ae365c8c8071a3dfac09e24e8707f2499f40f5681dc394` (backend) and `e41617607bc338eadddf714bbe26a8ed8a3150bc73403cb6ad4161819c52b6fe` (frontend). POM, dependency-tree and lockfile hashes match their current files. Public frontend build info contains only its allowed three fields.

## Security, requirements, and rejection review

The obvious-secret scan passed; no tracked private-key/production credential artifacts were found. Default backend Live flag and CI `LIVE_TRADING_ENABLED` are false. No Market, Strategy, Trading, AI, Live order code, business data authority, microservice infrastructure or production side effect was introduced. README, `.gitignore`, wrappers, lockfile and tracking exist and match the repository. CI is pinned to Java 25/Node 24 and contains no silent test retry.

QSP-15C M0 rejection conditions were reviewed again. The Playwright smoke defect has been corrected and passed; no other tested rejection condition remains. QSP-15C's frontend runtime identity fields are visible in the browser, and dist contains no public source maps, Service Worker, or remote runtime JavaScript. No formal spec conflict or formal-spec deviation was found. The repository CI workflow remains unchanged and its latest pushed run was Human-confirmed green before this uncommitted test repair; this review did not claim a new remote CI run for attempt 3.

## Known limitations, deferred work, and next step

M0 has only engineering baselines; there are no business tables or business capabilities. Redis client smoke is deferred because no Redis client exists. Formal Spring Modulith declarations, QspClock, domain precision and API policies, Flyway business schema, jOOQ business generation, and idempotency persistence belong to M1 or later formal batches.

At attempt 3, blockers were none; the prior Docker sandbox failure and Playwright TEST_DEFECT remained in the attempt history. At that time the files were uncommitted, so the report recorded DIRTY build identity and no new remote CI result. The final committed candidate and Human acceptance are recorded below. M1 remains NOT_STARTED.

## Final post-commit confirmation and Human acceptance

Final candidate `61c58ba7b5e43cbe5a4340204e8be04477baf58c` was checked with a CLEAN working tree before and after verification. The corrected Playwright bootstrap smoke passed (1/1). `scripts/verify-all.sh` passed, including PostgreSQL 18.6 Testcontainers, backend tests, frontend lint/typecheck/tests/build and dist integrity. Separate `npm run verify:dist` passed. Regenerated BackendBuildIdentity and FrontendBuildIdentity both recorded `sourceRevision` equal to the final HEAD and `sourceTreeState=CLEAN`; deterministic identity hashes, POM/dependency-tree/lockfile hashes and public frontend projection were verified. No public sourcemap, Service Worker or remote runtime JavaScript was found. No blockers remained. Human separately confirmed GitHub Actions PASS for the accepted revision.

Human decision: **M0 ACCEPTED** and **M0-EXIT-B01 ACCEPTED** for the exact revision above. Attempts 1 (BLOCKED / ENVIRONMENT_FAILURE), 2 (REWORK_REQUIRED / TEST_DEFECT), and 3 (READY_FOR_REVIEW) remain part of the historical record. Suggested next work: M1-W01-B01 READY. M1 is NOT_STARTED; this tracking update does not execute it.
