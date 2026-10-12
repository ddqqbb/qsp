# QSP Repository Instructions for Codex

This repository contains **QSP — Quant Strategy Platform / 量化策略平台**.

This file defines repository-wide working rules for Codex and other coding agents.
Detailed product, domain, architecture, governance, frontend, acceptance, and milestone specifications live under `docs/`.

Do **not** copy or reinterpret the full specification set into this file.

---

## 1. Source of Truth

The formal QSP specification set is under:

```text
docs/
```

Always use these navigation documents first:

```text
docs/QSP-INDEX-开发文档索引与Codex实施导航-v1.4.md
docs/QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md
docs/QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md
```

QSP-INDEX v1.4 is an Issue #59 **candidate**. Until independent Human Review, explicit merge authorization/manual merge, exact-main backend/frontend SUCCESS and Human Post-Merge ACCEPTED, the accepted `docs/QSP-INDEX-开发文档索引与Codex实施导航-v1.3.md` remains the current navigation authority. Read v1.4 for Issue #59 review; use v1.3 for current implementation authority until that gate completes.

Do **not** read all QSP documents for every task.

For each task:

```text
INDEX
→ active Milestone
→ active Work Unit
→ active Batch
→ current Milestone Execution Spec
→ only the directly relevant formal source specs
```

Development baseline: `docs/QSP-00-开发总基线-v1.0.md`.

Current INDEX v1.3 selects QSP-05B/05D v1.1, QSP-05F v1.2, QSP-15G v1.3 and the remaining 94 formal IDs v1.0. After the complete Issue #59 gate only, INDEX v1.4 selects QSP-05B/05D v1.1, QSP-05F v1.3, QSP-15G v1.4 and the remaining 94 formal IDs v1.0. Older versions remain immutable history.

Issue #44 / PR #45 established accepted INDEX v1.3. [Issue #57 Post-Merge ACCEPTED](https://github.com/ddqqbb/qsp/issues/57#issuecomment-6132337554) followed [PR #58](https://github.com/ddqqbb/qsp/pull/58) merge at `c29959c0a1651ec658a7d2b87c61cffc1f229f54` and exact-main CI #207 backend/frontend SUCCESS. The `NOT CANONICAL` text in the accepted QSP-05F v1.3 and QSP-15G v1.4 file headers records their earlier candidate state; this Issue #59 navigation gate controls their future selection without editing those historical headers. No production frozen exit-fee issuer is approved; missing fee evidence stays non-READY. W08-B01/B02 remain NOT_STARTED.


If formal specifications conflict:

```text
STOP
→ report SPEC_CONFLICT
→ identify the exact conflicting documents/requirements
→ do not invent a resolution
```

Do not silently rewrite formal specifications.

A future formal revision must be explicit, such as `v1.1`.

---

## 2. Repository Identity

Repository:

```text
qsp
```

Frontend:

```text
unm
```

Backend:

```text
unx
```

Java root package:

```text
com.qsp
```

Main application class:

```text
com.qsp.QspApplication
```

Never introduce:

```text
com.ai.qsp
```

---

## 3. Architecture Baseline

QSP is a:

```text
Monorepo
Modular Monolith
Domain/Application Event driven system
```

Do not introduce microservices unless a future formal specification explicitly changes the architecture.

Do not introduce:

```text
Spring Cloud
Kafka
Kubernetes
a separate Python service
```

in V1 unless a formal revision explicitly requires it.

Business modules:

```text
market
account
portfolio
strategy
trading
research
backtest
experiment
shadow
ai
evolution
```

Technical modules:

```text
common
infrastructure
```

Module structure:

```text
module/
├── api/
├── application/
├── domain/
└── internal/
```

Rules:

```text
api          = cross-module public contract
application  = use cases / transactions / orchestration
domain       = aggregates / entities / value objects / domain rules / events
internal     = repositories / adapters / mappers / framework integration
```

Other modules must not depend on another module's `internal` package.

Do not create circular module dependencies.

Prefer:

```text
public module API
+
application/domain events
```

over private repository access.

`common` must not become a dumping ground for business logic.

---

## 4. Canonical Trading Flow

Preserve this separation:

```text
Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ Strategy Runtime
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ Capital Reservation
→ ExecutionRequest
→ Order
→ Fill
→ Position
→ Portfolio / PnL
```

Never collapse this into:

```text
Signal → Exchange Order
```

Important:

```text
Indicator != Signal
Signal != Decision
Decision != Execution
BUY_TRIGGER != Order
SELL_CANDIDATE != Sell
```

Signal states:

```text
GREEN
RED
NEUTRAL
```

Signal edges:

```text
RED → GREEN       = BUY_TRIGGER
NEUTRAL → GREEN   = BUY_TRIGGER
GREEN → RED       = SELL_CANDIDATE
GREEN → GREEN     = no retrigger
```

M3 Strategy Runtime/domain contracts are I/O-free and do not read `QspClock`,
wall-clock time, or random business identifiers. Application orchestration supplies
frozen time and inputs. Formal indicators use CLOSED Klines only. Keep Indicator,
Signal, Signal Edge, Decision, and Trading distinct; a Decision is not an Order or
Fill. Recovery reconstruction cannot become a fresh Live trigger. Once frozen,
StrategyVersion and ConfigSnapshot are immutable.

---

## 5. Market Data Rules

Market Domain 不依赖 Binance DTO。后端规范 Kline 状态是 `OPEN` / `CLOSED`；只有 CLOSED 可以成为正式 Strategy 输入。Market 不直接调用 Strategy 或 Trading，其他模块不得跨模块访问 `market.internal`。

Formal strategy evaluation uses:

```text
closed candles only
```

Open/provisional candles may be observed by UI or monitoring but must not drive formal strategy decisions.

Never synthesize missing OHLCV data.

A market-data gap must remain explicit.

Recovery/backfill data must preserve provenance.

Critical rule:

```text
recovery replay edge
!= fresh Live trigger
```

---

## 6. Time Rules

Canonical business time uses:

```text
QspClock
Instant
UTC
```

Do not use business code with:

```java
Instant.now()
LocalDateTime.now()
System.currentTimeMillis()
```

Use `QspClock`.

Use monotonic time only for elapsed-duration measurement where appropriate.

Do not use wall-clock timestamps as substitutes for revisions or ordering guarantees.

---

## 7. Financial Precision Rules

Authoritative financial values use:

```text
Java      = BigDecimal
Database  = NUMERIC
API       = decimal string
```

Do not use:

```text
double
float
JavaScript Number
```

for authoritative financial calculations.

Do not add arbitrary blanket precision such as:

```text
setScale(8)
```

without a formal domain reason.

Rounding must occur only at explicitly defined business/exchange boundaries.

Canonical PnL formulas:

```text
AcquisitionCost
= BuyQuoteAmount + BuyFeeQuoteValue

NetSellIncome
= SellQuoteAmount - SellFeeQuoteValue

NetProfit
= NetSellIncome - ReleasedAcquisitionCost

NetProfitRate
= NetProfit / AcquisitionCost
```

Capital:

```text
CostBasisCapital
= availableCapital + frozenCapital + positionCapital

CostBasisCapital
= initialCapital + realizedPnL

Equity
= CostBasisCapital + unrealizedPnL
```

Capital utilization:

```text
(frozenCapital + positionCapital)
/
(availableCapital + frozenCapital + positionCapital)
```

---

## 8. Persistence Rules

PostgreSQL is the durable source of truth.

Redis must remain:

```text
rebuildable
non-authoritative
```

Use Flyway for schema evolution.

Do not rewrite already-applied/shared Flyway migrations.

Add a new migration instead.

Do not use schema reset as a replacement for proper migrations.

jOOQ generated types are persistence types, not domain models.

Do not hand-edit generated jOOQ source code.

Regenerate it from the source schema.

Do not introduce JPA/Hibernate as a parallel business persistence stack unless a formal revision requires it.

Application/use-case layers own transaction boundaries.

Do not hold a database transaction open across an external network call.

---

## 9. Idempotency and External Side Effects

Keep these concepts separate:

```text
HTTP Idempotency
!= Domain Idempotency
!= Job Idempotency
!= Exchange Idempotency
!= Fill Idempotency
```

Never add a generic retry around external financial side effects.

For Exchange order submission:

```text
persist local Order/clientOrderId
→ commit
→ perform network side effect
```

If submission may have been sent and the result is ambiguous:

```text
Order = UNKNOWN
```

Then:

```text
recover using the same logical Order/clientOrderId
```

Never:

```text
UNKNOWN
→ create new clientOrderId
→ submit again
```

Generic job retry must not resubmit ambiguous Exchange submit/cancel operations.

A timeout does not prove that the server/exchange did nothing.

---

## 10. Order / Fill Rules

Fill records are immutable and idempotent.

Actual Exchange Fill data is authoritative for:

```text
executed quantity
executed price
commission amount
commission asset
actual fee
```

Configured/simulated fee rates must never overwrite actual Fill fees.

Partial fills must remain partial.

Do not mark dust or residual quantity as closed unless formal rules say it is actually closed.

Existing Position lineage must retain its originating `StrategyVersion`.

A later Champion change must not relabel existing Positions.

---

## 11. Live Safety Rules

Keep these concepts distinct:

```text
RiskPolicy
OperationalRestriction
Kill Switch
ProductionSideEffectGuard
LiveTradingControl
TradeEligibility
```

Always preserve:

```text
cause recovered
!= restriction cleared
!= Guard armed
!= Live enabled
```

Automatic safety logic may tighten permissions/risk.

Automatic safety logic must not relax permissions/risk.

Live is disabled by default until the formal M16 workflow authorizes it.

Never introduce a shortcut that directly bypasses:

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Risk
→ ExecutionRequest
→ Order
```

Never place real-money Production orders during development or CI.

---

## 12. AI Boundary

AI is research authority, not production authority.

AI may:

```text
analyze
review
hypothesize
propose
compare
generate research artifacts
create typed mutation proposals for DRAFT strategies
```

AI must not:

```text
place Live orders
enable Live
arm Guard
approve Promotion
switch Champion
activate RiskPolicy
clear operational restrictions
read plaintext secrets
approve Production Readiness
approve Go-Live
```

Candidate validation remains:

```text
Backtest
→ Walk-Forward
→ Shadow
→ Promotion Gate
```

Deterministic production execution must not depend on AI availability.

---

## 13. Frontend Authority Rules

Frontend state is never business authority.

Keep separate:

```text
Navigation Visibility != Authorization
SSE Connected != State Synchronized
HTTP 202 != Business Success
HTTP Timeout != Server Did Nothing
UNKNOWN != FAILED
STALE != ERROR
Signal GREEN != Success
Signal RED != Error
```

Do not calculate authoritative:

```text
PnL
Risk
Capital
Readiness
Order status
Fill status
```

in the browser.

For production-sensitive mutations:

```text
backend contract
+ permission
+ environment
+ Idempotency-Key
+ expectedRevision
+ reason if required
+ authoritative verification
```

must be preserved.

Do not add generic automatic POST retry.

A reconnecting SSE stream must resynchronize from authoritative REST state where required.

---

## 14. Security Rules

Never store plaintext secrets in:

```text
PostgreSQL
Redis
logs
audit records
events
metrics
traces
frontend state
localStorage
URLs
AI context
evidence packs
```

Store references/metadata such as `SecretRef`, never raw secret material.

Do not expose:

```text
generic SQL console
generic shell
arbitrary command execution
force-enable Live endpoint
force-pass readiness endpoint
```

Do not use untrusted `v-html`, `eval`, or runtime remote JavaScript in the frontend.

---

## 15. Acceptance Rules

Keep these separate:

```text
Fixture Precondition
!= Behavior Under Test

Scenario Exists
!= Requirement Covered

Test PASS
!= System Acceptance PASS

SystemAcceptanceGate
!= ReleaseCoverageGate
!= RC ValidationGate

Evidence Fresh
!= Evidence Applicable

EvidencePack VALID
!= Release Approved

Production Handoff
!= Deployment
```

Do not mark a product failure invalid merely to obtain a green result.

Reruns must preserve historical failed attempts.

Coverage percentages must never hide a missing Q0 requirement.

Same Git commit does not imply the same Release Candidate.

Exact artifact identity matters.

---

## 16. Production / Go-Live Rules

Preserve the lifecycle:

```text
Build
!= Release
!= Deployment
!= Production Acceptance
!= Production Readiness
!= Go-Live Approval
!= Guard ARM
!= Live ENABLE
```

First Live launch must use restrictive launch-stage caps.

A launch-stage cap may only tighten the active RiskPolicy.

Do not automatically expand capital because:

```text
the first trade was profitable
```

Do not force a trade because:

```text
no BUY_TRIGGER occurred
```

Launch Abort:

```text
!= Cancel All
!= Force Sell
```

Rollback/Restore must never automatically re-enable Live.

---

## 17. Codex Execution Discipline

Work on exactly one Execution Batch at a time.

Before modifying files:

```text
1. Read QSP-INDEX.
2. Read QSP-15B.
3. Read the active Milestone Execution Spec.
4. Read only source specs relevant to the active Batch.
5. Inspect repository state.
6. Inspect git status.
7. Identify existing contracts/code/tests/migrations.
8. Verify Batch entry conditions.
9. State the bounded implementation scope.
```

Then implement only that Batch.

Do not opportunistically implement later Work Units or Milestones.

If the active Batch is unclear:

```text
inspect docs/implementation/WORK-QUEUE.md
```

If `WORK-QUEUE.md` does not yet exist, follow the current Milestone Execution Spec.

---

## 18. Scope Discipline

Prefer:

```text
minimal correct change
```

over:

```text
large refactor
```

Do not:

```text
rename unrelated code
reformat unrelated files
upgrade unrelated dependencies
change toolchains opportunistically
rewrite architecture outside task scope
```

Do not create generic frameworks unless the current Batch actually requires them.

Avoid premature abstractions.

---

## 19. Git Safety

Do not use destructive commands such as:

```text
git reset --hard
git clean -fd
```

unless the Human explicitly instructs it.

Do not discard or overwrite unrelated user changes.

Before making changes, inspect:

```text
git status
git diff
```

At completion, inspect the diff again.

Do not commit unless the Human explicitly asks Codex to commit.

---

## 19A. GitHub Issue / PR Handoff Mode

This mode is active only when the Human explicitly asks Codex to implement a GitHub Issue. That Issue is authorization to use one dedicated branch for its bounded Batch, commit the completed changes, push the branch, and open one Pull Request against `main`. Fill the repository PR template with verification evidence and reference the source Issue.

During Human Review, `REWORK_REQUIRED` means fix the findings on the same Issue, branch, and PR; push new commits so GitHub Actions reruns, then return the same PR for review. Do not open a second PR for ordinary rework.

The handoff lifecycle is:

```text
PLANNED -> CODEX_RUNNING -> COMPLETED_READY_FOR_REVIEW -> HUMAN_REVIEW
HUMAN_REVIEW -> REWORK_REQUIRED -> same PR updated -> HUMAN_REVIEW
HUMAN_REVIEW -> PASS -> WAITING_HUMAN_APPROVAL
WAITING_HUMAN_APPROVAL -> Human explicitly approves merge -> merge
merge -> required main CI green -> next Batch may be created
```

Human Review PASS does not authorize automatic merge. A merged PR does not establish next-Batch acceptance until required `main` CI is green. The Human retains final approval and merge authority.

Never push directly to `main`, merge a PR, enable auto-merge, bypass GitHub Actions, declare a Milestone `ACCEPTED`, modify unrelated scope, or discard unrelated user changes. Outside this mode, the Git Safety rule above still requires an explicit Human request before committing.

---

## 20. Branch / Batch Discipline

Prefer one reviewable Batch per branch or isolated worktree for non-trivial work.

Especially isolate R2/R3 changes involving:

```text
financial accounting
capital reservation
schema migrations
idempotency
external side effects
UNKNOWN recovery
credentials
Risk
Kill Switch
Live execution
DR
Production Readiness
Go-Live
```

Avoid parallel agents modifying the same:

```text
aggregate
schema
public API
financial authority
Live authority
```

at the same time.

---

## 21. Test Discipline

Never fix a failing test by:

```text
retry until green
disable test
weaken assertion
skip test
hide failure
```

Classify failures as:

```text
REGRESSION_CAUSED_BY_BATCH
PRE_EXISTING_FAILURE
ENVIRONMENT_FAILURE
FLAKY_TEST
SPEC_CONFLICT
TEST_DEFECT
UNKNOWN
```

Use:

```text
L1 = targeted verification
L2 = scope verification
L3 = milestone/shared regression
```

Run L3 when a Batch changes:

```text
shared infrastructure
public contracts
database migrations
financial semantics
strategy runtime
external side effects
Live / safety behavior
```

Use PostgreSQL/Redis Testcontainers for SQL/infrastructure correctness where required.

H2 is not sufficient as the sole database proof.

Tests must be deterministic.

Do not use sleeps to make deterministic business tests pass if `QspClock` or controlled synchronization can be used.

---

## 22. Completion Discipline

At the end of a Batch:

```text
1. Run required tests.
2. Run required verification commands.
3. Inspect git diff.
4. Check forbidden shortcuts.
5. Update required implementation tracking files.
6. Report changed files.
7. Report verification results.
8. Report deviations/blockers.
9. Report remaining risks.
10. Stop.
```

Allowed Batch completion states:

```text
COMPLETED_READY_FOR_REVIEW
PARTIAL
BLOCKED
FAILED
```

Codex may report:

```text
READY_FOR_REVIEW
```

but must never self-declare a Milestone:

```text
ACCEPTED
```

Human review controls acceptance.

---

## 23. Implementation Tracking

Maintain these files when introduced by the milestone plan:

```text
PROJECT_STATUS.md
docs/implementation/MILESTONE-PLAN.md
docs/implementation/WORK-QUEUE.md
docs/implementation/WORK-UNIT-LOG.md
docs/implementation/RISK-REGISTER.md
docs/implementation/KNOWN-DEVIATIONS.md
```

Rules:

```text
WORK-QUEUE
= operational next-work authority

PROJECT_STATUS
= current implementation state

KNOWN-DEVIATIONS
= explicit deviations from formal specs

RISK-REGISTER
= unresolved implementation/project risks
```

Do not hide Q0/R3 unfinished work in a source-code `TODO`.

---

## 24. Documentation Discipline

Do not modify files under `docs/QSP-*.md` unless the Human explicitly asks for a formal specification revision.

Implementation documentation may be updated as required.

Do not create new design documents merely because implementation is difficult.

When implementation reveals a true specification problem:

```text
report the conflict/gap
→ stop affected work
→ request formal clarification/revision
```

---

## 25. Build / Toolchain Discipline

Follow the formal QSP baseline.

Backend baseline:

```text
Java 25 LTS
Spring Boot 4.1.1
Spring Modulith 2.1.1
Spring AI 2.0.1
Maven
jOOQ
Flyway
PostgreSQL 18.x
Redis 8.x
JUnit 5
Testcontainers
```

Frontend baseline:

```text
Vue 3
TypeScript
Vite 8
Node.js 24 LTS
Pinia
Vue Router
Element Plus
Apache ECharts
Vitest
Playwright
ESLint
Prettier
```

Do not downgrade the project baseline merely because the local machine currently has an older tool version.

Do not upgrade toolchains beyond the specification without explicit approval.

---

### Codex / Non-Interactive Toolchain Execution

- 后端命令使用仓库的 `scripts/mvnw25.sh`，前端命令使用 `scripts/npm24.sh`；不信任系统默认 Java/Node，也不依赖交互 shell 初始化。
- 昂贵验证前运行 `scripts/check-toolchain.sh`；后端全量验证在 Maven 启动前检查 Docker/Testcontainers。Docker socket 在受限环境不可访问时归类为 `ENVIRONMENT_FAILURE`，立即请求当前用户权限重跑，同一受限环境不重复尝试。
- 权限审批或工具服务在 Maven 启动前失败时，记录 `TOOLING_ENVIRONMENT_FAILURE`，Maven 状态为 `NOT RUN`。确认环境故障后最多执行一次获批的当前用户重跑。
- 明确由受限沙箱导致的 Mockito/JVM attach 权限失败也归类为环境故障；真实代码或测试失败仍按真实失败处理。
- 不使用 sudo/root，不自动安装工具；开发时先用 `scripts/mvnw25.sh -Dtest=<TestClass> test` 定向验证。普通/迭代后端验证用 `scripts/verify-backend.sh`；最终后端及 `scripts/verify-all.sh` 聚合验证用 `scripts/verify-backend-clean.sh` 清除旧 `unx/target` 后转调权威验证，避免每次微小修改都运行干净全量验证。

---

## 26. Production Defaults

Unless a formal later milestone explicitly changes it:

```text
LiveTradingControl = DISABLED
ProductionSideEffectGuard = BLOCKED
```

When introduced, keep `LIVE_TRADING_ENABLED=false` by default.

Development, CI, acceptance, and ordinary local execution must remain safe by default.

---

## 27. Working Principle

Always prefer:

```text
Correctness First
Replayability First
Authority Before UI
Determinism Before AI
Paper Before Live
Recovery Before Risk Increase
Audit Before Production Mutation
Acceptance Before Release
```

And always execute work as:

```text
One Bounded Goal
→ Exact Specs
→ Repository Inspection
→ Minimal Change
→ Tests
→ Verification
→ Diff Review
→ Tracking
→ READY_FOR_REVIEW
```
