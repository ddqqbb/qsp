# M1 Completion Report — M1-EXIT-B01

Date: 2026-10-02  
Milestone: M1  
State: **READY_FOR_REVIEW — Attempt 2**  
Source Revision: `8106b7ca26e47500c26e323ca03c351bdc6f403b` (`main`, `origin/main`; Attempt 2 source and tracking changes uncommitted)  
Ready For Review: **YES**

Human confirmed M1-W01-B01 through M1-W07-B01 accepted, committed and pushed, with remote CI green. W07 acceptance is reported by Human in the M1-EXIT task; this review did not independently query remote CI. M0 was previously accepted by Human. This report reviews only M1-EXIT-B01; M2 remains NOT_STARTED.

**Attempt 1 is preserved below, from “Module Architecture” through its “Ready For Review: NO” conclusion.** Its result remains `REWORK_REQUIRED`: the §495 checklist passed but the mandatory observability baseline outside that checklist was missing. The later “Attempt 2” section records the bounded rework and current exit result; it does not retroactively change Attempt 1.

## Module Architecture

- discovered modules: 13 (11 business, `common`, `infrastructure`); all 11 business roots have `api/application/domain/internal` package metadata.
- boundary verification: `ApplicationModules.of(QspApplication.class).verify()` passed; named `api` interfaces exist. ArchUnit production rules and isolated negative fixtures passed.
- cycles: negative Modulith fixture was rejected; current production tree passed.
- internal access: cross-module `internal` and outside-named-interface negative fixtures were rejected.
- domain restrictions: web/servlet/jOOQ/global infrastructure and direct wall-clock guards passed, including negative fixtures. `common` has no business-module dependency. There are no production business classes or controllers yet, so later real dependencies remain a continuing gate.

## Time

- QspClock: `com.qsp.common.time.QspClock` supplies `Instant`.
- production implementation: exactly one Spring `QspClock` bean, `SystemQspClock`, uses `Clock.systemUTC()`.
- test clock: `MutableTestQspClock` passed deterministic tests; no deterministic test uses `Thread.sleep`.
- UTC: canonical timestamps are `Instant`; JVM default timezone changes did not change the result. `QspClock` is documented as wall-clock time, not monotonic elapsed-time authority.
- serialization: UTC ISO-8601 `Instant` JSON round trip passed.

## Decimal

- BigDecimal: Java financial/precision baseline; SQL convention is `NUMERIC`; no production financial `double`/`float` authority or global `setScale`/rounding policy found.
- JSON strings: Spring mapper writes `BigDecimal` as a JSON string and rejects JSON number input.
- precision: high-precision and JavaScript-unsafe values round tripped exactly; output is plain decimal.
- invalid values: malformed, non-plain, NaN/Infinity and non-string tokens are rejected.
- scientific notation: input is rejected; output contains no exponent.

## Persistence

- PostgreSQL: fresh Testcontainers PostgreSQL 18.6 used; no H2 or manual developer database was used as SQL proof.
- Flyway: migration and `validateWithResult()` passed on empty PostgreSQL; Flyway is schema authority.
- migrations: V001/V002 are versioned, committed, and unchanged after their respective introduction; no schema reset or auto-DDL path found.
- jOOQ: generated types remain under `com.qsp.infrastructure.jooq.generated`; no domain/controller use found.
- generation: `scripts/generate-jooq.sh` passed from disposable PostgreSQL 18.6; generated source diff remained empty. `JooqGenerationIT` independently passed committed-source consistency.
- repository rules: no business repositories, JPA/Hibernate stack or business tables exist; persistence conventions define internal adapters and application-owned transactions.
- transactions: PostgreSQL `READ COMMITTED`, commit/rollback, `Instant`/`TIMESTAMPTZ` and high-precision `BigDecimal`/`NUMERIC` integration assertions passed.
- network boundary: no production external gateway or network-in-transaction pattern exists. The future-gateway enforcement risk remains open as `M1-PERSIST-01`.

## API

- `/api/v1`: fixed convention, exercised by test-only MVC adapters; no production business endpoint exists.
- requestId: each request gets a server-generated UUID and response header; replay can have a new transport requestId.
- correlationId: bounded, canonical incoming UUID is propagated or replaced; distinct from requestId and ActorContext.
- MDC: populated for the request and cleared in `finally`; sequential-request test passed. **Formal M1 log-field baseline is not yet demonstrated**, described below.
- error envelope: validation, not-found, conflict, invalid cursor and sanitized INTERNAL_ERROR MVC tests passed; no rejected secret, stack trace or SQL is returned.
- cursor: opaque versioned token and typed invalid-cursor failure passed; endpoint-specific stable sort/filter binding is deferred because no business list exists.
- revision: non-negative `long` primitive passed; Instant and Decimal serialization are reused.

## HTTP Idempotency

- table: PostgreSQL `http_idempotency_record` from V002 is authoritative; no Redis authority.
- scope: server operation ID plus SHA-256 digest of a bounded `Idempotency-Key` has a database unique constraint.
- fingerprint: deterministic SHA-256 over method, operation ID and typed command; excludes transport IDs, auth and cookie when adapters supply only stable command fields.
- concurrency: same key executes one handler; different keys run independently in PostgreSQL tests.
- response replay: same logical result replays with a fresh transport request ID; changed request conflicts. LOCAL_ATOMIC mutation and snapshot commit together; rollback leaves no false terminal row. Snapshot is bounded, JSON-only, excludes 401/403 and 5xx, and rejects forbidden secret/transport field names.
- external ambiguous behavior: `DOMAIN_RECOVERABLE` and `EXTERNAL_AMBIGUOUS` are contract-only; committed `IN_PROGRESS` is never generically re-executed, including after expiry.
- retention: default seven days, maximum 30 days; expired terminal key conflicts and expired `IN_PROGRESS` is not blindly deleted. Cleanup job/tombstone governance remains deferred.
- **Missing formal requirement:** no production idempotency counters or low-cardinality metric instrumentation exist, despite QSP-15D §§391, 467 and acceptance item 99. Request/correlation IDs are put in MDC, but no explicit log fields/pattern or test proves the §391 requestId/correlationId log baseline; database operation names are likewise not logged or verified. The 5xx logger does not explicitly include those IDs or a safe message (§442). These are M1 observability rework items.

## Tests and Verification

| Area | Actual result |
|---|---|
| architecture | `ModularityTest` 6/6 and `LayerArchitectureTest` 3/3 PASS, including negative fixtures |
| unit / MVC | Surefire 32/32 PASS, including Time, Decimal, API/MDC and idempotency primitives |
| PostgreSQL / concurrency | Failsafe 11/11 PASS: HTTP idempotency 9, jOOQ generation 1, persistence 1; PostgreSQL 18.6 |
| full backend | `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify` PASS in approved current-user Docker context |
| deterministic generation | `scripts/generate-jooq.sh` PASS; generated source unchanged |
| M0 regression | `scripts/verify-frontend.sh` PASS: lint, typecheck, Vitest 2/2, Node identity 1/1, build and dist integrity; Playwright bootstrap 1/1 PASS in approved context |
| source checks | production wall-clock/financial shortcut search, forbidden stack/dependency search, migration history review, `git diff --check` PASS |

Environment failure history is retained: the first wrapper call could not write read-only `~/.m2`; using the established `/tmp` Maven home/cache resolved that. Restricted-sandbox `verify` passed all 32 Surefire tests but its three Testcontainers classes could not access Docker (`ENVIRONMENT_FAILURE`); approved current-user execution passed all 11 integration tests. Restricted-sandbox Playwright could not bind `127.0.0.1:4173` (`ENVIRONMENT_FAILURE`); approved execution passed 1/1. No sudo/root, Docker configuration change, test retry, skip or assertion weakening was used.

## Documentation

- `MODULE-BOUNDARIES.md`: present; matches module list and architecture gate.
- `TIME-CONVENTIONS.md`: present; corrected stale future-tense persistence reference; matches QspClock, Instant/UTC and non-monotonic caveat.
- `DECIMAL-CONVENTIONS.md`: present; matches JSON string contract and precision policy.
- `PERSISTENCE-CONVENTIONS.md`: present; corrected stale W05-only table description to reflect V002, matching Flyway, jOOQ and transaction boundaries.
- `API-FOUNDATION.md`: present; matches HTTP request/error and primitive contracts.
- `HTTP-IDEMPOTENCY.md`: present; matches implemented local atomic flow and deferred recovery.
- `AGENTS.md`: module/public API, clock, decimal, Flyway, generated jOOQ and HTTP idempotency separation constraints remain in force; backend conventions and architecture tests explicitly prohibit jOOQ in domain/controller and network calls in DB transactions.

## QSP-15D §495 M1 Exit Review Checklist

Every item below was evaluated against this revision. `PASS` records the stated check only; the separate §391/§467 observability gap prevents overall readiness.

| # | Item | Result | Evidence |
|---:|---|---|---|
| 1 | M0 still green | PASS | frontend verification and Playwright; M0 backend baseline included in full Maven verify |
| 2 | module list correct | PASS | 13 discovered |
| 3 | api/application/domain/internal structure correct | PASS | package shape test |
| 4 | Spring Modulith verify passes | PASS | `ModularityTest` |
| 5 | no module cycles | PASS | production verification and negative fixture |
| 6 | internal access blocked | PASS | negative Modulith fixture |
| 7 | QspClock implemented | PASS | interface and production bean |
| 8 | direct clock rule documented/tested | PASS | ArchUnit guard and negative fixture |
| 9 | Instant/UTC canonical | PASS | TimeFoundation tests |
| 10 | BigDecimal/NUMERIC policy documented | PASS | conventions and PostgreSQL probe |
| 11 | decimal JSON string serializer active | PASS | mapper tests |
| 12 | high precision tests pass | PASS | Decimal and PostgreSQL probes |
| 13 | Flyway authority active | PASS | V001/V002 migration and validate |
| 14 | jOOQ generation deterministic | PASS | generation command and consistency test |
| 15 | no JPA business persistence | PASS | source/POM search |
| 16 | PostgreSQL Testcontainers pass | PASS | 11/11 Failsafe |
| 17 | transaction conventions documented | PASS | `PERSISTENCE-CONVENTIONS.md` |
| 18 | no network-in-transaction pattern | PASS | current production source inspection; no gateway yet |
| 19 | requestId/correlationId active | PASS | MVC headers/context test |
| 20 | canonical error envelope active | PASS | MVC error tests |
| 21 | MDC cleanup tested | PASS | sequential MVC request test |
| 22 | cursor/revision primitives active | PASS | API primitive/MVC tests |
| 23 | HTTP idempotency persisted in PostgreSQL | PASS | V002 and integration test |
| 24 | same-key replay works | PASS | PostgreSQL and test HTTP adapter |
| 25 | same-key/different-payload conflicts | PASS | PostgreSQL integration test |
| 26 | concurrent same-key executes once | PASS | PostgreSQL concurrency test |
| 27 | external ambiguous generic retry blocked | PASS | executor scope and stale-state test |
| 28 | no SecretMaterial persisted | PASS | schema/key hash/snapshot guards and no business adapter |
| 29 | no business capability accidentally implemented | PASS | production source inspection |
| 30 | docs updated | PASS | this report and implementation tracking; six backend convention pages reviewed |
| 31 | PROJECT_STATUS updated | PASS | M1-EXIT rework state |
| 32 | WORK-UNIT-LOG updated | PASS | exit attempt and W07 Human acceptance |
| 33 | mvnw verify passed | PASS | approved Docker context, 32 + 11 tests |

Checklist totals: **33 PASS, 0 FAIL, 0 NOT RUN, 0 INDETERMINATE**. This checklist does not enumerate every formal M1 requirement.

## QSP-15D Requirements

- covered: §495 checklist items 1–33, §345–350 core exit verification, the applicable §357–362 rejection review, and the tested architecture/time/decimal/persistence/API/LOCAL_ATOMIC contracts above.
- missing: §391 `idempotency counters` and §467 claim/replay/conflict/in-progress metrics. §391 requestId/correlationId and DB operation name log baseline, plus §442 safe 5xx log fields, also lack implementation/proof. Acceptance item 99 cannot be claimed.
- indeterminate: metrics' future operational labels/values and actual business-adapter safety cannot be measured before implementation. The latter is already tracked as `M1-IDEMP-01` for later endpoint batches; it does not by itself implement business capability in M1.

## Known Limitations, Deferred Work, Blockers

- Known Limitations: only foundation and technical idempotency table exist; no real business mutation adapter, external gateway, Actor/RBAC, or production business endpoint. Current response sanitizer is a guard, not proof that every future adapter is safe. Existing open risks remain in `RISK-REGISTER.md`.
- Deferred To M2+: Market data and later business authority, endpoint-specific cursor binding, domain/exchange recovery, retention cleanup/tombstones, and real-gateway transaction enforcement. No M2 work began.
- Blockers: **M1-EXIT-OBS-01**, missing formal M1 observability baseline; classify as `REWORK_REQUIRED`. The sandbox failures above were `ENVIRONMENT_FAILURE` and were resolved in approved execution context.
- Recommended Next: complete and verify M1 observability requirements in a bounded rework batch, then repeat M1 exit review. After Human accepts M1, M2 — Market Data Foundation may start.

Ready For Review: **NO**. Codex does not mark M1 `ACCEPTED`.

## Attempt 2 — Bounded Observability Rework and Full M1 Exit

Date: 2026-10-02  
Milestone: M1  
State: **READY_FOR_REVIEW**  
Source Revision: `8106b7ca26e47500c26e323ca03c351bdc6f403b` plus the uncommitted Attempt 1 tracking and Attempt 2 observability changes  
Ready For Review: **YES**

The bounded rework adds no business capability, migration, generated-source edit, or M2 code. It retains PostgreSQL authority, LOCAL_ATOMIC transaction and state behavior, request fingerprinting, replay, stale-state denial, QspClock, Decimal and module boundaries. Attempt 1 remains `REWORK_REQUIRED` in the preceding historical record.

### Observability

| Required evidence | Attempt 2 result |
|---|---|
| requestId logging | PASS: `RequestContextFilter` INFO completion event contains the server-generated ID; `ApiFoundationMvcTest` captures the actual Logback event and matches the response header. |
| correlationId logging | PASS: the same event contains the propagated canonical ID; test matches the response header and supplied safe correlation ID. |
| MDC safety | PASS: captured event has only `requestId` and `correlationId`; `finally` cleanup remains and has a nested `finally` even if logging fails. Sequential-request test passes. |
| internal 5xx logging | PASS: unexpected exception emits a server ERROR event; HTTP response stays the existing sanitized `INTERNAL_ERROR` envelope. |
| exception-class logging | PASS: log event contains `java.lang.IllegalStateException` in the negative fixture. |
| safe-message policy | PASS: fixed `Internal server error`; original exception message and throwable are not logged. |
| secret/raw-SQL log safety | PASS: captured request/error events omit the fixture's `fake-secret`, `fake-key`, `SELECT secret`, `credentials`, request headers and throwable; response also omits them. No raw request/response body is logged. |
| DB operation names | PASS: actual JDBC claim/find/complete calls use Micrometer timer `qsp.db.operation` with fixed enum values `api.idempotency.claim`, `api.idempotency.find`, `api.idempotency.complete`; integration test records timer counts for all three. |
| operation-name cardinality | PASS: test checks the registry has exactly these three names, generated internally, with no key, UUID, raw SQL or bind value. No general DB registry/listener was introduced. |
| idempotency claim counter | PASS: `qsp.http.idempotency.claim` increases once after a newly owned LOCAL_ATOMIC execution commits; rollback does not increase it. |
| idempotency replay counter | PASS: `qsp.http.idempotency.replay` increases for stored terminal replay; handler count remains one. |
| idempotency conflict counter | PASS: `qsp.http.idempotency.conflict` increases for same operation/key with a different fingerprint; handler does not run. |
| idempotency in-progress counter | PASS: `qsp.http.idempotency.in.progress` increases when duplicate sees committed `IN_PROGRESS`, including `EXTERNAL_AMBIGUOUS`; handler does not run. |
| metric labels | PASS: four HTTP counters have no tags. The DB timer's only tag is fixed `operationName`. Test checks no raw key, requestId, correlationId, SQL or request-specific value appears in any tag. Java Micrometer Counter names omit `_total`; no Prometheus exporter is installed in M1, so exposition itself was not claimed as tested. |
| Idempotency-Key used as metric label | **NO**; the test passes a real random key and asserts it is absent from all registry tags. |

### Verification and unchanged semantics

| Check | Actual Attempt 2 result |
|---|---|
| Focused API/logging | `-Dtest=ApiFoundationMvcTest test`: 6/6 PASS; includes real log-event/MDC capture and fake secret/SQL negative fixture. |
| Focused PostgreSQL/idempotency | `-Dit.test=HttpIdempotencyIT verify`: 10/10 PASS on PostgreSQL 18.6, including actual `SimpleMeterRegistry` counters/timers, same-key once, replay, conflict, rollback, independent keys, stale `EXTERNAL_AMBIGUOUS` denial and local Spring wiring. |
| Full backend exit | Java 25 Maven Wrapper `./mvnw -o -Dmaven.repo.local=/tmp/qsp-m2 verify`: 33/33 Surefire and 12/12 PostgreSQL 18.6 Failsafe PASS. This includes architecture negative fixtures, time/decimal, MVC, Flyway/jOOQ and idempotency concurrency regression. |
| Deterministic jOOQ | `scripts/generate-jooq.sh`: PASS; disposable PostgreSQL 18.6 migrated V001/V002 and generated sources remain unchanged. |
| M0/frontend regression | `scripts/verify-frontend.sh`: lint, typecheck, Vitest 2/2, Node identity 1/1, build and dist integrity PASS. Playwright bootstrap 1/1 PASS in approved current-user context. |
| Source/diff review | `git diff --check` PASS; no formal `docs/QSP-*.md`, migration or generated jOOQ changes; no business module classes, financial float, direct business wall clock, Redis authority, JPA, Kafka, Kubernetes or Live gateway introduced. |

The same `main`/`origin/main` commit remains the source base. Changes are uncommitted for Human Review. Full PostgreSQL and browser runs used the previously approved current-user Docker/local-port execution context; no sudo/root, Docker configuration changes, test skip, retry-until-green or assertion weakening. Attempt 1's sandbox environment failures remain above; they were not rewritten as product passes.

### QSP-15D §495 Checklist — Attempt 2

Every formal checklist item was re-evaluated against the Attempt 2 tree. The earlier table remains Attempt 1 evidence.

| # | Item | Result | Attempt 2 evidence |
|---:|---|---|---|
| 1 | M0 still green | PASS | frontend verification, Playwright and backend baseline |
| 2 | module list correct | PASS | 13 discovered in architecture tests |
| 3 | api/application/domain/internal structure correct | PASS | package shape test |
| 4 | Spring Modulith verify passes | PASS | 6/6 ModularityTest |
| 5 | no module cycles | PASS | production verify and negative fixture |
| 6 | internal access blocked | PASS | negative fixture |
| 7 | QspClock implemented | PASS | production/test clock tests |
| 8 | direct clock rule documented/tested | PASS | ArchUnit negative fixture |
| 9 | Instant/UTC canonical | PASS | TimeFoundation tests |
| 10 | BigDecimal/NUMERIC policy documented | PASS | conventions and PostgreSQL probe |
| 11 | decimal JSON string serializer active | PASS | Decimal mapper tests |
| 12 | high precision tests pass | PASS | Decimal and PostgreSQL probes |
| 13 | Flyway authority active | PASS | V001/V002 migration and validate |
| 14 | jOOQ generation deterministic | PASS | generation script and consistency test |
| 15 | no JPA business persistence | PASS | source/POM search |
| 16 | PostgreSQL Testcontainers pass | PASS | 12/12 Failsafe |
| 17 | transaction conventions documented | PASS | persistence conventions reviewed |
| 18 | no network-in-transaction pattern | PASS | current production source review; no gateway |
| 19 | requestId/correlationId active | PASS | MVC, headers and captured logs |
| 20 | canonical error envelope active | PASS | MVC validation/conflict/5xx tests |
| 21 | MDC cleanup tested | PASS | sequential and logging safety tests |
| 22 | cursor/revision primitives active | PASS | API primitive/MVC tests |
| 23 | HTTP idempotency persisted in PostgreSQL | PASS | V002 and integration test |
| 24 | same-key replay works | PASS | PostgreSQL/HTTP adapter test |
| 25 | same-key/different-payload conflicts | PASS | PostgreSQL/metric test |
| 26 | concurrent same-key executes once | PASS | PostgreSQL concurrency test |
| 27 | external ambiguous generic retry blocked | PASS | stale-state test and counter test |
| 28 | no SecretMaterial persisted | PASS | schema/key hash/snapshot guards; no business adapter |
| 29 | no business capability accidentally implemented | PASS | production source inspection |
| 30 | docs updated | PASS | six backend conventions reviewed; three updated; this report |
| 31 | PROJECT_STATUS updated | PASS | Attempt 2 review state |
| 32 | WORK-UNIT-LOG updated | PASS | both attempt histories preserved |
| 33 | mvnw verify passed | PASS | 33 Surefire + 12 Failsafe |

Checklist totals for Attempt 2: **33 PASS, 0 FAIL, 0 NOT RUN, 0 INDETERMINATE**.

### Formal Requirement and Rejection Review

- Covered: QSP-15D §§391, 442, 467–469 now have actual log/meter evidence in addition to the 33 checklist items; §§246–249 and QSP-12J stable operation-name principles are met narrowly by the three current JDBC calls. The §357–362 rejection conditions were checked against source/tests and none was found.
- Missing: none among the mandatory M1 requirements reviewed for the current foundation. No general database performance platform, cleanup scheduler, business endpoint or external recovery is required in this batch.
- Indeterminate/deferred: future real business adapters and gateways must preserve safe response construction and no network call within a DB transaction (`M1-IDEMP-01`, `M1-PERSIST-01`); no such production code exists yet. Prometheus exposition was not run because M1 has no exporter; actual Micrometer registry names/counts/tags were tested.
- Known limitations: the M1 modules remain skeletons; no Market, Strategy, Portfolio, Trading, Backtest, Shadow, AI or Live behavior is implemented. Existing long-term idempotency cleanup risk `M1-IDEMP-02` remains deferred.
- Blockers: none for M1 Exit Attempt 2. The earlier observability blocker `M1-EXIT-OBS-01` is resolved by the tests above, subject to Human Review.
- Recommended Next: Human review of M1-EXIT-B01 Attempt 2. Only after Human accepts M1 may M2 — Market Data Foundation begin.

Ready For Review: **YES**. Codex does not mark M1 `ACCEPTED`.
