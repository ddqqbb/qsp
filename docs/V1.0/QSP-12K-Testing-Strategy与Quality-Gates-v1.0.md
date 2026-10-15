# QSP-12K Testing Strategy 与 Quality Gates v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Test Strategy / Quality Gates / Determinism / Fault Injection / Contract & Architecture Validation  
> **Primary Areas**: all modules, `unx`, `unm`, `scripts/`, CI pipeline, test infrastructure  
> **Backend**: Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **Frontend**: Vue 3 / TypeScript / Vite 8 / Vitest / Playwright  
> **Persistence**: PostgreSQL 18.x / Redis 8.x / Testcontainers  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A` ～ `QSP-12J` 全部正式规格
> - 特别依赖：
>   - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
>   - `QSP-04C-Signal与Signal-Edge-v1.0.md`
>   - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
>   - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
>   - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
>   - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
>   - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
>   - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
>   - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
>   - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
>   - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
>   - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
>   - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
>   - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
>   - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`

---

# 1. Objective

QSP 不是普通 CRUD 系统。

它同时具有：

```text
financial arithmetic
event ordering
concurrent state mutation
external Exchange side effects
network ambiguity
recovery / reconciliation
strategy determinism
backtest reproducibility
risk controls
human approval workflows
AI research boundaries
database contention
restart / crash recovery
backup / restore / DR
```

如果测试策略只停留在：

```text
controller test
service unit test
happy-path integration test
```

将无法证明最危险的问题：

```text
重复下单
重复 Fill
资本重复释放
Position 被错误关闭
Kline recovery 重复触发 BUY
Signal baseline 在重启后改变
Backtest 同输入不同结果
UNKNOWN Order 被自动重试
Kill Switch 恢复后自动 Live
Risk breach 后错误强平
数据库 deadlock 导致 external call 被重复执行
API 超时后产生第二个 command
Job lease reclaim 后旧 worker 仍提交结果
Backup Restore 后隐私删除数据被“复活”
Research/AI 获得生产权限
Schema/Config/API contract 静默漂移
```

12K 正式建立：

```text
Requirement / Invariant
→ Test Classification
→ Deterministic Fixture
→ Automated Test
→ Quality Evidence
→ Quality Gate
→ Release Candidate
→ Production Acceptance
```

核心原则：

> **QSP 的质量门禁不是“测了多少代码”，而是“哪些关键不变量被自动化证明、哪些风险场景被可重复复现、失败后是否真正阻断错误版本进入下一阶段”。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Test
≠ Production Proof

Coverage
≠ Correctness

Coverage %
≠ Quality Score

Unit Test
≠ Integration Test

Integration Test
≠ End-to-End Test

End-to-End Test
≠ Production Acceptance

CI PASS
≠ Production Acceptance

Production Acceptance PASS
≠ Profitability

Backtest PASS
≠ Strategy Promotion

Determinism Test
≠ Strategy Quality

Performance Test
≠ Capacity Forecast

Security Test
≠ Security Guarantee

Mock
≠ Exchange Reality

Test Double
≠ Authoritative Production Fact

Fault Injection
≠ Random Chaos Everywhere

Flaky Test
≠ Acceptable Test

Retrying Test
≠ Fixing Flakiness

Test Data
≠ Production Data

Synthetic Market Data
≠ Real Historical Market Evidence

Snapshot Test
≠ Blind Golden File Update

Mutation Testing
≠ Required V1 Quality Gate

Quality Gate
≠ Human Approval

Human Approval
≠ Test Bypass
```

---

# 3. Core Invariants

必须永久成立：

```text
critical safety invariant
must have at least one automated test

financial formula
must have deterministic unit/property tests

external side-effect ambiguity
must have crash/fault tests

idempotency
must have duplicate/concurrency tests

recovery path
must have restart/reconciliation tests

architecture boundary
must have automated architecture tests

database constraint
must be tested against real PostgreSQL

Redis behavior
must be tested against real Redis where relevant

API contract
must be tested from generated contract

frontend critical workflow
must have Playwright E2E coverage

Backtest replay
must have deterministic repeat tests

time-sensitive logic
must use FixedQspClock / ReplayQspClock

test code
must not call real production Exchange

CI tests
must never place real production order

test credentials
must never be production credentials

test failures
must fail the relevant quality gate

flaky tests
must not be silently rerun until green

test retry
must not hide deterministic defect

quarantined test
must be explicit, time-bounded, owned, audited

golden/snapshot changes
must be reviewed, not blindly regenerated

coverage thresholds
must not incentivize meaningless tests

production-sensitive behavior
must not be exempted from tests because “hard to mock”

same deterministic input
must produce same deterministic business result where specified

randomized/property tests
must record seed on failure

parallel tests
must not depend on execution order

test fixtures
must be isolated and repeatable

test data
must not contain real secrets or unnecessary PII

quality evidence
must bind exact source revision/build artifact
```

---

# 4. Scope

本规格定义：

```text
Test Taxonomy
Test Pyramid
Quality Risk Classes
Requirement-to-Test Traceability
Unit Tests
Property-Based Tests
Architecture Tests
Module Tests
Repository Tests
Integration Tests
Testcontainers Tests
Contract Tests
API Tests
SSE Tests
Frontend Component Tests
Frontend E2E
Determinism Tests
Concurrency Tests
Crash-Point Tests
Fault Injection
Recovery Tests
Security Tests
Permission Matrix Tests
Performance Tests
Capacity Tests
Migration Tests
Backup/Restore Tests
DR Tests
AI Boundary Tests
Research Determinism Tests
Test Data Governance
Fixture Management
Golden/Snapshot Tests
Flaky Test Governance
Test Quarantine
Coverage Policy
Quality Gate
CI Stages
Release Evidence
Production Acceptance Integration
Observability Of Test Pipeline
RBAC
Persistence if needed
Runbooks
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
full formal verification
model checker for entire platform
production chaos engineering platform
mutation testing as mandatory gate
fuzzing every endpoint continuously
commercial test management suite
manual QA ticketing system
real-money automated acceptance tests
real production Binance order tests
massive cloud load-testing platform
100% line coverage target
100% branch coverage target
browser matrix across every historical version
mobile native testing
cross-region resilience test infrastructure
```

---

# 6. Quality Risk Classes

测试优先级不按文件数量，而按风险。

正式：

```text
Q0_CRITICAL
Q1_HIGH
Q2_STANDARD
Q3_LOW
```

---

# 7. Q0_CRITICAL

包括：

```text
Order submit ambiguity
Fill idempotency
Position accounting
Capital reservation
PnL formulas
Live Risk admission
LiveTradingControl
Kill Switch / Re-arm
Account Reconciliation
UNKNOWN Order recovery
ProductionSideEffectGuard
Backup/Restore correctness
DR cutover safety
Identity/RBAC production permissions
Secrets
API idempotency
Job fencing / external mutation retry prohibition
Database external-call transaction boundary
```

---

# 8. Q1_HIGH

包括：

```text
Market Kline recovery
Signal Edge
StrategyDecision persistence
Paper execution
Backtest determinism
Walk-Forward
Shadow isolation
Promotion Gate
AI authority boundaries
Config activation
Deployment rollback compatibility
Incident lifecycle
Retention/Purge holds
SSE recovery
Database query/index critical paths
```

---

# 9. Q2_STANDARD

包括：

```text
operator dashboards
research reports
non-critical config
archive browsing
normal API list/search
observability projections
```

---

# 10. Q3_LOW

例如：

```text
pure display formatting
non-critical cosmetic UI
```

但不能因为 Q3 就完全不测。

---

# 11. Test Pyramid

QSP 推荐：

```text
many deterministic unit/property tests
many module/repository/integration tests
targeted contract/architecture tests
targeted full-stack E2E
few expensive fault/DR/performance suites
```

---

# 12. Test Layer

正式：

```text
UNIT
PROPERTY
ARCHITECTURE
MODULE
REPOSITORY
INTEGRATION
CONTRACT
SYSTEM
E2E
FAULT
PERFORMANCE
RECOVERY
DR
```

---

# 13. Unit Tests

适合：

```text
pure domain rule
value objects
financial formulas
state transition
Signal Edge
Indicator calculator
Reason Code selection
hash/canonicalization
policy evaluator
```

---

# 14. Unit Test Requirements

必须：

```text
no network
no DB
no Redis
no wall clock
no uncontrolled randomness
```

---

# 15. QspClock

所有时间逻辑：

```text
FixedQspClock
ReplayQspClock
```

测试。

---

# 16. Random

若算法需 random：

必须：

```text
explicit seed
```

---

# 17. Property-Based Testing

适合：

```text
financial conservation
quantity bounds
capital invariants
idempotency
monotonic fields
rounding
canonical hashes
state-machine legal transitions
```

---

# 18. Suggested Library

Codex可使用：

```text
jqwik
```

或与 Java 25/JUnit 5兼容的项目批准 property-test library。

如不新增依赖，也可自己做 seeded parameterized property loops。

---

# 19. Financial Properties

至少：

```text
Σ releasedCostBasis + remainingCostBasis
= originalAcquisitionCost

0 <= remainingQuantity <= acquiredQuantity

CLOSED → remainingQuantity == 0

available + frozen + positionCapital
= initialCapital + realizedPnL

Equity
= CostBasisCapital + unrealizedPnL
```

允许：

```text
explicit rounding tolerance only where domain defined
```

不能用模糊 epsilon 代替 BigDecimal exact semantics。

---

# 20. Signal Properties

至少：

```text
first observation never emits edge
GREEN→GREEN = NONE
RED→RED = NONE
RED→GREEN = BUY_TRIGGER
NEUTRAL→GREEN = BUY_TRIGGER
GREEN→RED = SELL_CANDIDATE
```

---

# 21. Indicator Properties

至少：

```text
minimumBarsRequired
warm-up
deterministic same input/output
no future-bar access
```

---

# 22. State Machine Tests

每个状态机至少：

```text
all legal transitions
all illegal transitions
terminal-state behavior
duplicate command behavior
stale revision behavior
```

---

# 23. Architecture Tests

必须自动化验证模块边界。

推荐：

```text
ArchUnit
Spring Modulith verification
custom package rules
```

---

# 24. Architecture Rules

至少断言：

```text
other modules cannot access internal/
domain does not depend on infrastructure
StrategyRuntime cannot depend on Exchange gateway
AI cannot depend on Live execution mutation APIs
Research cannot enable Live
Controller cannot access repository directly
Controller cannot access Binance gateway
Redis cannot be authoritative trading repository
Job framework cannot create StrategyDecision
Config module cannot change Live/Risk authority
```

---

# 25. Architecture Test Is Quality Gate

Q0/Q1 boundary violation：

```text
CI FAIL
```

不允许 warning-only。

---

# 26. Module Tests

每个 Spring Modulith module需要：

```text
module bootstrap test
public API test
application use-case test
event publication test where applicable
forbidden dependency test
```

---

# 27. Repository Tests

必须使用：

```text
real PostgreSQL Testcontainers
```

不使用 H2 模拟 PostgreSQL语义。

---

# 28. Why No H2 For Persistence

QSP依赖：

```text
NUMERIC
JSONB
TIMESTAMPTZ
unique constraints
partial indexes
SKIP LOCKED
locking
Flyway
PostgreSQL query plans
```

H2不能作为真实证明。

---

# 29. PostgreSQL Testcontainers

版本：

```text
PostgreSQL 18-compatible
```

---

# 30. Redis Testcontainers

与缓存/lease/ephemeral projection相关测试：

```text
Redis 8-compatible
```

---

# 31. Container Reuse

本地开发可：

```text
Testcontainers reuse
```

CI必须：

```text
isolated deterministic environment
```

---

# 32. Flyway In Tests

集成测试数据库：

```text
must migrate using real Flyway migrations
```

不能由 ORM auto-create schema替代。

---

# 33. Schema Fresh-Install Test

每次 CI至少验证：

```text
empty PostgreSQL
→ Flyway migrate latest
→ application repository tests
```

---

# 34. Migration Upgrade Test

至少从：

```text
supported previous schema baseline
→ latest
```

执行 migration。

---

# 35. Migration Roll-Forward Test

不可只测试：

```text
fresh install
```

还需：

```text
realistic old data fixture
→ migrate
→ invariants preserved
```

---

# 36. Migration Failure Test

危险 migration应测试：

```text
lock timeout
partial/failed state
no auto repair
```

---

# 37. Contract Tests

必须覆盖：

```text
REST OpenAPI
Error Catalog
SSE Event Catalog
Frontend generated types
```

---

# 38. OpenAPI Golden

保存受控 baseline。

变更：

```text
diff
classify
review
```

---

# 39. Golden Update

禁止：

```text
test failed
→ regenerate golden
→ commit without review
```

---

# 40. API Fixtures

关键 Endpoint至少有：

```text
valid request
valid response
validation error
authorization error
domain conflict
idempotent replay
```

---

# 41. SSE Contract Tests

必须：

```text
event type/version
payload schema
resume
duplicate
out-of-order revision
RESYNC_REQUIRED
```

---

# 42. Frontend Unit / Component

Vitest覆盖：

```text
stores
formatting
API mapping
errorCode handling
DecimalString handling
state projections
critical forms
```

---

# 43. Playwright E2E

关键 operator journey必须有：

```text
login
Dashboard
Market
Signals
Positions
Orders
Strategies
Backtests
System Status
Incidents
Config
Jobs
Database/Capacity
```

---

# 44. Critical E2E

至少：

```text
view Live control status
view restriction cause
view UNKNOWN Order warning
run manual reconciliation
acknowledge incident
resolve incident with evidence
config change approval/activation
job dead-letter inspection
API idempotency unknown status UX
```

---

# 45. No Real Exchange In E2E

E2E使用：

```text
fake/simulated exchange adapter
```

或：

```text
testnet in dedicated non-production suite
```

绝不使用生产账户。

---

# 46. Exchange Adapter Contract Tests

`BinanceExecutionGateway` 与 `BinanceMarketGateway`：

使用：

```text
recorded/synthetic HTTP/WebSocket fixtures
contract-level mock server
```

验证：

```text
request shape
signature input construction
response parse
error mapping
timeout
duplicate/out-of-order events
```

---

# 47. Testnet

Binance Testnet：

```text
optional external integration suite
```

不作为普通 PR gate的唯一依赖。

---

# 48. Why

外部服务：

```text
unstable
rate-limited
network-dependent
```

不能让核心 CI随第三方波动。

---

# 49. Testnet Suite Purpose

验证：

```text
adapter compatibility
authentication
market/order protocol
```

不是验证：

```text
QSP internal correctness
```

---

# 50. Production Credential Test

禁止。

---

# 51. Determinism Tests

QSP必须有独立 deterministic suite。

---

# 52. Strategy Runtime Determinism

同：

```text
StrategyContext
StrategyVersion
runtime revision
```

输出：

```text
same StrategyEvaluationResult
```

---

# 53. Backtest Determinism

同：

```text
DatasetRevision
StrategyVersion
ExecutionModel
FeeModel
SlippageModel
Clock
RandomSeed
InitialPortfolio
runtimeRevision
```

必须得到：

```text
same decision sequence
same fill sequence
same portfolio result
same metric values
```

---

# 54. Identity Exception

允许：

```text
UUID
createdAt
DB sequence
```

不同，

但 deterministic comparison必须忽略非经济 identity。

---

# 55. Semantic Fingerprint

建议：

```text
BacktestSemanticFingerprint
```

覆盖：

```text
ordered decisions
orders/fills
position lifecycle
PnL
metrics
reason codes
```

---

# 56. Double Run Test

同 fixture至少：

```text
run A
run B
compare fingerprint
```

---

# 57. Replay Isolation

并行两个 Backtest：

```text
signal state
portfolio
clock
random
```

不能串扰。

---

# 58. No Look-Ahead Tests

必须构造 fixture：

```text
future Kline changed
→ previous decision remains unchanged
```

---

# 59. Warm-Up Tests

测试：

```text
before evaluationStart
no TradingIntent
indicators warmed
signal baseline established
```

---

# 60. NEXT_BAR_OPEN Test

决策 N close：

```text
cannot fill using N+1 data before execution phase
```

---

# 61. End-of-Dataset Test

无 future bar：

```text
BACKTEST_NO_FUTURE_BAR
```

不伪造 Fill。

---

# 62. Signal Replay Recovery

历史 recovery：

```text
rebuild baseline
```

不能把旧 edge当新 Live trigger。

---

# 63. Concurrency Tests

Q0领域必须有真实 DB并发测试。

---

# 64. Concurrency Scenarios

至少：

```text
two BUY admissions race for last capital
two BUY admissions race for last position slot
two SELL intents same Position
duplicate Fill arrival
duplicate Order event
parallel API same Idempotency-Key
parallel Job claim
lease reclaim vs stale completion
Champion promotion race
RiskPolicy activation race
Config activation same expected revision
```

---

# 65. Expected Property

所有并发测试关注：

```text
one logical winner
no duplicate economic effect
consistent final state
```

---

# 66. Thread Scheduling

不要通过：

```text
sleep 100ms
```

“碰运气”制造 race。

使用：

```text
barrier/latch
transaction coordination
```

---

# 67. Crash-Point Tests

Q0 external-side-effect流程必须明确 crash points。

---

# 68. Execution Crash Points

至少：

```text
Order persisted
SUBMITTING persisted
network request may-have-sent
exchange response received before DB write
private inbox committed
Fill committed before downstream update
Position update committed before job complete
```

---

# 69. Expected Crash Behavior

重启后：

```text
recover
reconcile
deduplicate
```

不得：

```text
second economic effect
```

---

# 70. Crash Injection

推荐：

```text
Failpoint abstraction
```

测试 profile only。

---

# 71. Failpoint

例如：

```text
AFTER_ORDER_PERSIST
AFTER_SUBMITTING_COMMIT
AFTER_EXCHANGE_CALL_BEFORE_RESULT_PERSIST
AFTER_FILL_PERSIST
```

---

# 72. Production Failpoints

必须：

```text
disabled
not externally triggerable
```

---

# 73. No Sleep-Based Crash Tests

---

# 74. Fault Injection

V1针对已知关键依赖：

```text
Exchange timeout
Exchange 5xx
WebSocket disconnect
DB connection loss
DB deadlock
Redis loss
AI provider timeout
Notification provider failure
Archive repository failure
Backup repository failure
```

---

# 75. Fault Injection Is Targeted

不做：

```text
random kill everything
```

作为普通 CI。

---

# 76. Exchange Ambiguity Test

模拟：

```text
server receives order
client loses response
```

期望：

```text
Order UNKNOWN
no second submit
query same clientOrderId
reconcile
```

---

# 77. Private Stream Gap Test

模拟：

```text
disconnect
fills occur
reconnect
```

期望：

```text
entry blocked
reconciliation imports missed facts
readiness restored only after consistency
```

---

# 78. Market Gap Test

模拟：

```text
missing closed Klines
```

期望：

```text
GAP_DETECTED
RECOVERING
REST backfill
no new Live BUY
```

---

# 79. Redis Loss Test

期望：

```text
no authoritative fact loss
cache rebuild
bounded DB fallback
```

---

# 80. AI Outage Test

期望：

```text
production core continues
AI research degraded only
```

---

# 81. Notification Outage Test

期望：

```text
Incident remains
notification retry bounded
```

---

# 82. Security Tests

至少：

```text
authentication
authorization
role/permission matrix
Human-only actions
CSRF
CORS
secret redaction
path/URI validation
SSRF rules
unsafe headers
test credentials
```

---

# 83. Permission Matrix Test

自动生成：

```text
Role × Permission × Endpoint/Command
```

验证：

```text
allow/deny
```

---

# 84. Sensitive Commands

至少：

```text
Live enable
Kill/Re-arm
Promotion approve
Risk activate
Deployment execute
Rollback
Config activate
Feature flag sensitive activate
Purge
Hold release
Incident resolve
Critical Job requeue
```

---

# 85. AI Actor Negative Tests

所有生产 authority：

```text
AI_SESSION → DENY
```

---

# 86. Automation Actor Negative Tests

所有 Human-only：

```text
AUTOMATION → DENY
```

---

# 87. Secret Sentinel Tests

在：

```text
logs
API
SSE
metrics
audit
archive
backup metadata
test reports
fixtures
```

搜索：

```text
known fake secret sentinel
```

必须不泄露。

---

# 88. Test Secret

只使用：

```text
synthetic obvious fake values
```

例如：

```text
TEST_ONLY_SECRET_DO_NOT_USE
```

---

# 89. Never Use Real Secret In Fixture

---

# 90. PII Test Data

默认：

```text
synthetic
```

不用真实 Email/姓名。

---

# 91. Data Masking

如果未来生产快照用于测试：

必须：

```text
de-identify first
```

12F治理。

V1默认不允许直接复制生产 DB到开发测试。

---

# 92. API Idempotency Tests

必须包含：

```text
same key/same body
same key/different body
same key/in progress
same key/after restart
same key/domain rejection
same key/external ambiguity
expired key
concurrent same key
multi-instance same key
```

---

# 93. Job Idempotency Tests

必须包含：

```text
duplicate enqueue
worker crash
lease expiry
fencing token
stale completion
retry exhaustion
dead letter
manual rerun lineage
external mutation no generic retry
```

---

# 94. Database Safety Tests

必须包含：

```text
constraint enforcement
deadlock
serialization failure
lock timeout
statement timeout
query/index plan
no network in transaction
```

---

# 95. Database Migration Tests

每个 Flyway migration至少：

```text
fresh apply
upgrade apply
schema assertions
data preservation where relevant
```

---

# 96. Destructive Migration

必须额外：

```text
backup precondition
rollback/forward-fix analysis
representative data migration fixture
```

---

# 97. Backup Tests

至少：

```text
create backup metadata
artifact checksum
restore isolated DB
verify critical tables
Flyway state
Order/Fill/Position linkage
```

---

# 98. Restore Is Mandatory Test

不能只有：

```text
backup command success
```

---

# 99. DR Tests

至少：

```text
restore
startup guard
job reconciliation
account reconciliation
lifecycle tombstone replay
privacy resurrection prevention
Live remains disabled
```

---

# 100. Incident Tests

至少：

```text
Alert → Incident
Ack
Recovery Evidence
Resolve
restriction remains latched
separate re-arm
```

---

# 101. Kill Switch Tests

必须：

```text
BLOCK_ENTRIES
HALT_STRATEGY_EXECUTION
QUARANTINE_ACCOUNT
```

以及：

```text
kill vs submit race
```

---

# 102. Live Risk Tests

至少：

```text
capital utilization
pending entry reservation
daily notional
daily loss
drawdown
midnight rollover
UNKNOWN reservation
late fill
policy tightening
policy loosening
no forced SELL
```

---

# 103. PnL Tests

必须：

```text
entry fee
exit fee
base-asset fee
partial entry
partial exit
dust
rounding
cost basis conservation
realized/unrealized
```

---

# 104. Position Tests

必须：

```text
all states
partial fills
PENDING_EXIT
DEEP_HOLD
RETIRED StrategyVersion exits
close only at zero remaining
```

---

# 105. Trading Eligibility Tests

必须覆盖所有 reason codes。

---

# 106. Signal Tests

必须覆盖：

```text
NOT_READY vs NEUTRAL
baseline
edges
duplicate asOf
stale asOf
recovery replay
```

---

# 107. Indicator Tests

每个 calculator：

```text
known fixture
warm-up
edge values
NaN avoidance
determinism
```

---

# 108. Market Tests

至少：

```text
closed-only strategy input
open candle display-only
duplicate Kline
REST backfill
out-of-order WS
reconnect
revision
readiness
```

---

# 109. Paper Tests

必须：

```text
same business chain
virtual isolation
fee included budget
slippage
full fill V1
no force-close on stop
```

---

# 110. Backtest Tests

必须：

```text
dataset revision
warm-up
NEXT_BAR_OPEN
fees
slippage
determinism
end-of-data
run isolation
```

---

# 111. Experiment Tests

必须：

```text
parameter typing
candidate generation determinism
no ranking/winner
budget
dedup
```

---

# 112. Walk-Forward Tests

必须：

```text
window chronology
no leakage
NO_SELECTION = CASH
OOS aggregation
PASS/FAIL/INDETERMINATE
```

---

# 113. Shadow Tests

必须：

```text
same effectiveStartAt
same event barrier
isolated portfolio
no late join
forward-only
evidence hashes
```

---

# 114. Promotion Tests

必须：

```text
one Champion
stale request
Human approval
rollback exception
positions retain original version
promotion does not enable Live
```

---

# 115. AI Research Tests

必须：

```text
AI cannot write numeric authoritative metrics
evidence refs valid
structured output validation
budget
provider failure
no production tool
memory provenance
```

---

# 116. Mutation Engine Tests

必须：

```text
same plan same semantic output
typed operation only
hidden protected field rejected
duplicate semantic target rejected
NO_OP no Draft
lineage
```

---

# 117. Evolution Tests

必须：

```text
Backtest→WF→Shadow order
budget stop
generation barrier
FAIL ≠ system failure
INDETERMINATE holds
no automatic Promotion
```

---

# 118. Counterfactual Tests

如果 11D 已实现：

```text
baseline/treatment isolation
no hidden dimension
no look-ahead
full replay for economic claim
event local analysis limits
same design deterministic
AI cannot claim causal proof
```

---

# 119. Research Orchestrator Tests

必须：

```text
Research queue only
budget
pause/stop
no Live/Promotion/Risk authority
no hidden recursive autonomy
```

---

# 120. Identity / RBAC Tests

必须：

```text
all built-in roles
explicit permissions
Human-only
SYSTEM actor ceilings
AI actor ceilings
role changes
disabled principal
audit actor snapshots
```

---

# 121. Secrets Tests

必须：

```text
SecretProvider
SecretRef
no plaintext persistence
redaction
rotation metadata
startup validation
production/testnet separation
```

---

# 122. Observability Tests

必须：

```text
metrics labels bounded
secret sentinel absent
alerts
incident
SLO missing data
monitoring blindness
no auto re-arm
```

---

# 123. Release / Deployment Tests

必须：

```text
artifact digest
dirty build
release manifest
change approval
migration
restart
post verification
rollback compatibility
Live remains disabled
```

---

# 124. Retention / Privacy Tests

必须：

```text
archive checksum
hold
reference protection
purge
tombstone
journal
post-restore replay
no privacy resurrection
```

---

# 125. Config / Feature Flag Tests

必须：

```text
source precedence
snapshot hash
atomic activation
convergence
drift
feature expiry
flag no auth expansion
flag no Live/Risk bypass
```

---

# 126. API Tests

必须：

```text
DecimalString
errors
pagination
idempotency
ETag/revision
SSE
contract diff
```

---

# 127. Database Performance Tests

必须：

```text
critical index presence
query plan
pool admission
workload isolation
safe retry
capacity forecast
Redis authority boundaries
```

---

# 128. Test Data Categories

正式：

```text
SYNTHETIC_UNIT
SYNTHETIC_INTEGRATION
SYNTHETIC_MARKET
RECORDED_EXTERNAL_FIXTURE
PUBLIC_HISTORICAL_MARKET
SANITIZED_PRODUCTION_LIKE
```

---

# 129. Default

V1：

```text
SYNTHETIC_*
PUBLIC_HISTORICAL_MARKET
```

优先。

---

# 130. Recorded External Fixture

例如：

```text
Binance JSON payload
WebSocket event
```

必须：

```text
remove auth/account identifiers
version fixture
record source/spec date
```

---

# 131. Fixture Manifest

```text
TestFixtureManifest
├── fixtureId
├── type
├── schemaVersion
├── sourceType
├── sourceRef nullable
├── generatedBy
├── seed nullable
├── recordCount
├── hash
└── createdAt
```

---

# 132. Fixture Immutability

被 deterministic/golden tests引用后：

```text
immutable
```

修改：

```text
new fixture version
```

---

# 133. Fixture Hash

SHA-256。

---

# 134. Historical Market Fixture

必须明确：

```text
symbol
interval
time range
source
closed-only status
quality/gap
```

---

# 135. Dataset Fixture

应使用：

```text
HistoricalDatasetRevision
```

语义，

不把散落 CSV 当唯一 authority。

---

# 136. Fixture Size Classes

```text
TINY
SMALL
MEDIUM
LARGE_LOCAL
```

---

# 137. CI Fixture Bound

PR CI：

```text
TINY/SMALL/MEDIUM bounded
```

LARGE_LOCAL：

```text
nightly/manual
```

---

# 138. Test Isolation

每个 test：

```text
own transaction rollback
or
own schema/database/container namespace
```

按类型选择。

---

# 139. No Order-Dependent Tests

单测顺序随机化后仍通过。

---

# 140. Fixed IDs

可使用：

```text
deterministic UUID fixture
```

提高断言可读性。

---

# 141. Fixed Time

固定：

```text
Instant.parse(...)
```

不要：

```text
now()
sleep()
```

做业务断言。

---

# 142. Awaitility

异步测试可使用：

```text
Awaitility
```

或等价 bounded polling。

---

# 143. Async Test Rule

必须：

```text
bounded timeout
condition-based
```

不使用裸：

```text
Thread.sleep(3000)
```

---

# 144. Flaky Test Definition

若在相同 source/input/environment下：

```text
非预期间歇成功/失败
```

即 flaky。

---

# 145. Flaky Test Is Defect

不标：

```text
sometimes fails, ignore
```

---

# 146. Test Retry

CI可以对：

```text
known external testnet suite
```

做 infrastructure-level retry。

普通 deterministic tests：

```text
不自动 retry 来隐藏失败
```

---

# 147. Quarantine

必要时：

```text
TestQuarantineRecord
├── testId
├── reason
├── owner
├── introducedAt
├── expiresAt
├── linkedIssue
├── gateImpact
└── recordHash
```

---

# 148. Quarantine Rules

必须：

```text
owner
reason
expiry
issue
```

缺一不可。

---

# 149. Q0 Test Quarantine

默认：

```text
forbidden
```

如紧急：

```text
Human exceptional approval
release blocked unless alternative evidence exists
```

---

# 150. Q1 Quarantine

短期允许，

但 Release Gate默认：

```text
FAIL
```

除非正式 waiver。

---

# 151. Quality Waiver

```text
QualityGateWaiver
├── waiverId
├── gateId
├── failedEvidenceRefs
├── reason
├── riskAssessment
├── compensatingEvidence
├── expiresAt
├── approvedByActorSnapshotId
└── waiverHash
```

---

# 152. Waiver Is Exceptional

生产：

```text
HUMAN only
```

---

# 153. No AI Waiver

---

# 154. No Permanent Waiver

必须：

```text
expiresAt
```

---

# 155. Q0 Safety Invariant Waiver

默认：

```text
not allowed
```

尤其：

```text
duplicate order
Fill idempotency
capital accounting
Live re-arm
secret leakage
RBAC
```

---

# 156. Coverage Policy

Coverage用于：

```text
gap indicator
```

不是质量排名。

---

# 157. Coverage Types

至少：

```text
line
branch
```

---

# 158. Coverage Threshold

不在文档硬编码一个全局 magic %。

由：

```text
QualityGatePolicyVersion
```

配置。

---

# 159. Critical Package Coverage

可设置：

```text
higher minimum
```

但仍不能替代 scenario tests。

---

# 160. Generated Code

从 coverage排除：

```text
jOOQ generated
OpenAPI generated
simple DTO boilerplate
```

---

# 161. Coverage Drop

CI可检查：

```text
unexpected material drop
```

---

# 162. No Coverage Gaming

禁止：

```text
tests without assertions only to execute lines
```

---

# 163. Mutation Testing

V1：

```text
optional/manual/nightly
```

不是 mandatory gate。

---

# 164. Static Analysis

质量门禁至少：

```text
Java compile warnings policy
SpotBugs/PMD/Checkstyle if project adopts
ESLint
TypeScript typecheck
dependency/security scans from 12B
```

---

# 165. No Tool Sprawl Requirement

如果当前 repo未引入：

```text
SpotBugs/PMD/Checkstyle
```

12K不强制一次引入全部。

至少保持：

```text
compiler
ESLint
TypeScript
tests
architecture
security/dependency checks
```

---

# 166. Backend Test Tags

建议 JUnit Tags：

```text
unit
property
architecture
repository
integration
contract
fault
performance
dr
external
```

---

# 167. Maven Profiles

建议：

```text
default / pr
integration
performance
external
dr
```

---

# 168. Default `mvn test`

必须至少跑：

```text
unit
property
architecture
fast module tests
```

---

# 169. `mvn verify`

必须至少跑：

```text
all default
repository/Testcontainers
integration
contract
security boundary
critical concurrency
determinism
```

---

# 170. Performance Suite

可：

```text
profile/nightly
```

但 critical query plan/index test应进入 verify。

---

# 171. DR Suite

昂贵完整 restore/drill：

```text
nightly/release candidate
```

但 restore integration最小版进入 verify。

---

# 172. External Testnet Suite

```text
manual/nightly
```

非普通 PR强依赖。

---

# 173. Frontend Commands

至少：

```text
npm run lint
npm run typecheck
npm run test
npm run test:e2e
npm run build
```

实际 scripts与 repo一致。

---

# 174. Backend Commands

至少：

```text
mvn test
mvn verify
```

---

# 175. Quality Gate Policy

```text
QualityGatePolicy
├── policyId
├── name
├── environment
├── currentVersionId
└── policyHash
```

---

# 176. Quality Gate Policy Version

```text
QualityGatePolicyVersion
├── versionId
├── policyId
├── version
├── status
├── gateDefinitions
├── coverageRules
├── quarantineRules
├── waiverRules
├── evidenceFreshness
├── createdByActorSnapshotId
├── approvedByActorSnapshotId
└── versionHash
```

---

# 177. Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 178. Gate Result

```text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

---

# 179. Missing Evidence

Required gate：

```text
INDETERMINATE
```

不是 PASS。

---

# 180. Quality Gate Definition

```text
QualityGateDefinition
├── gateId
├── name
├── stage
├── requiredSuites
├── requiredChecks
├── riskClasses
├── allowedWaiverPolicy
├── evidenceMaxAge nullable
└── gateHash
```

---

# 181. Gate Stage

正式：

```text
COMMIT
PULL_REQUEST
MAIN_BRANCH
RELEASE_CANDIDATE
PRODUCTION_ACCEPTANCE
```

---

# 182. COMMIT Gate

本地/快速：

```text
compile
unit
architecture subset
frontend typecheck/lint
```

---

# 183. PULL_REQUEST Gate

至少：

```text
backend test
frontend unit
architecture
contract diff
repository subset
secret scan
dependency scan
```

---

# 184. MAIN_BRANCH Gate

至少：

```text
mvn verify
frontend build
Playwright critical E2E
critical Testcontainers
determinism
concurrency
```

---

# 185. RELEASE_CANDIDATE Gate

至少：

```text
all MAIN
migration upgrade
fault injection critical suite
restore integration
performance critical suite
security permission matrix
external/testnet optional-by-policy
```

---

# 186. PRODUCTION_ACCEPTANCE Gate

这里不是重复跑所有 CI。

而是向 10F提供：

```text
exact artifact-linked quality evidence
```

并执行环境相关验证。

---

# 187. Quality Evidence

```text
QualityEvidence
├── evidenceId
├── gateId
├── sourceRevision
├── buildIdentityHash
├── artifactDigests
├── suiteId
├── testCount
├── passCount
├── failCount
├── skippedCount
├── quarantinedCount
├── startedAt
├── completedAt
├── reportRef
├── reportHash
└── evidenceHash
```

---

# 188. Evidence Must Bind Artifact

不能：

```text
tests ran on commit A
deploy artifact from commit B
```

---

# 189. Rebuild Invalidates Evidence

如果 artifact digest变了：

```text
quality evidence stale
```

---

# 190. Test Report Storage

CI artifact store保存：

```text
JUnit XML
coverage
Playwright report
contract diff
security scan
performance summary
```

QSP DB只存：

```text
refs/hashes/governance metadata
```

如需。

---

# 191. Quality Evidence Persistence

建议：

```text
quality_gate_policy
quality_gate_policy_version
quality_gate_run
quality_evidence_ref
test_quarantine_record
quality_gate_waiver
quality_audit
```

---

# 192. Quality Gate Run

```text
QualityGateRun
├── qualityGateRunId
├── gateId
├── policyVersionId
├── sourceRevision
├── buildIdentityHash
├── status
├── evidenceRefs
├── waiverRefs
├── startedAt
├── completedAt
└── runHash
```

---

# 193. Gate Status

```text
RUNNING
PASS
FAIL
INDETERMINATE
CANCELLED
```

---

# 194. No Winner/Score

不生成：

```text
quality score = 87/100
```

以免虚假聚合。

---

# 195. Required Checks Are Boolean/Typed

例如：

```text
Architecture PASS
Determinism PASS
Contract PASS
No Q0 Failure
```

---

# 196. Test Failure Classification

```text
PRODUCT_DEFECT
TEST_DEFECT
INFRASTRUCTURE_FAILURE
EXTERNAL_DEPENDENCY_FAILURE
INDETERMINATE
```

---

# 197. PRODUCT_DEFECT

真正代码/行为错误。

---

# 198. TEST_DEFECT

fixture/assertion/test bug。

修 test后：

```text
new evidence
```

不能把旧 failure改成 PASS。

---

# 199. INFRASTRUCTURE_FAILURE

例如：

```text
CI runner died
Docker unavailable
```

允许：

```text
rerun suite
```

---

# 200. EXTERNAL_DEPENDENCY_FAILURE

只适用于：

```text
testnet/external suite
```

不能拿来解释本地 deterministic test失败。

---

# 201. Rerun Policy

只有：

```text
INFRASTRUCTURE_FAILURE
EXTERNAL_DEPENDENCY_FAILURE
```

可自动 rerun。

---

# 202. Product Failure

不能：

```text
rerun until green
```

---

# 203. Seeded Property Failure

报告必须包含：

```text
seed
shrunk counterexample
```

---

# 204. Repro Command

每失败 suite尽量输出：

```text
exact test class/method
seed/profile
```

---

# 205. Test Environment

定义：

```text
TestEnvironmentFingerprint
├── javaVersion
├── nodeVersion
├── postgresImageDigest
├── redisImageDigest
├── OS/runner
├── timezone
├── locale
└── fingerprintHash
```

---

# 206. Timezone

CI强制：

```text
UTC
```

---

# 207. Locale

固定：

```text
en_US / ROOT
```

或项目统一 locale，

避免 number/date测试漂移。

---

# 208. Parallel Test Execution

只有标记 thread-safe suites允许。

---

# 209. Shared Global State

测试必须避免：

```text
static mutable singleton contamination
```

---

# 210. Spring Context Cache

可用，

但不能让 test order影响 state。

---

# 211. Testcontainers Lifecycle

可：

```text
suite-level shared container
```

但数据库数据必须：

```text
clean/isolate per test
```

---

# 212. Isolation Methods

可选：

```text
transaction rollback
TRUNCATE known tables
schema per suite
database per suite
```

根据测试成本。

---

# 213. No Random Truncate Order

FK-aware cleanup。

---

# 214. Test DB Seed

通过：

```text
builders/factories
```

不是复制 production SQL dump。

---

# 215. Fixture Builders

建议：

```text
MarketKlineFixture
StrategyVersionFixture
OrderFixture
FillFixture
PositionFixture
PortfolioFixture
AccountSnapshotFixture
```

---

# 216. Builders Defaults

默认：

```text
valid minimal state
```

测试只覆盖需要变的字段。

---

# 217. Invalid Fixture

必须显式 builder方法：

```text
withInvalid...
```

避免无意构造非法测试状态。

---

# 218. Fixture Domain Bypass

少数 repository corruption test可直接插入非法 DB状态，

但必须：

```text
clearly named
```

---

# 219. Test Data Factories

固定：

```text
BigDecimal strings
Instant
UUIDs
```

---

# 220. Snapshot Tests

适合：

```text
OpenAPI
SSE schema
canonical JSON
frontend stable rendering fragments
```

---

# 221. Snapshot Tests Not For

不适合：

```text
large arbitrary UI pages
timestamps
random IDs
```

造成大量无意义 diff。

---

# 222. Golden Market Decision Test

推荐维护少量：

```text
hand-audited historical/synthetic scenario
```

验证完整：

```text
Kline
→ Indicator
→ Signal
→ Edge
→ Decision
→ Intent
→ Simulated Fill
→ Position/PnL
```

---

# 223. Golden Scenario Must Be Explainable

每个 scenario文档：

```text
why expected result
```

不能是：

```text
whatever current code emitted
```

---

# 224. Golden Change

若策略 formal semantics变化：

```text
new StrategyVersion / test expectation
```

并人工 review。

---

# 225. Metamorphic Tests

推荐用于：

```text
Backtest
Indicator
PnL
```

---

# 226. Examples

```text
adding irrelevant future bars
must not change earlier decisions

duplicating already-idempotent exchange event
must not change final economic state

reordering duplicate/out-of-order private events
must converge to same authoritative state where supported

restarting process
must not change final deterministic business state
```

---

# 227. Fuzz Tests

V1可针对：

```text
JSON parsers
API request boundaries
Binance DTO parsers
```

做 bounded fuzz/property input。

---

# 228. No Production Endpoint Fuzz From CI

---

# 229. Performance Test Classes

正式：

```text
MICRO
QUERY
COMPONENT
END_TO_END
SOAK
```

---

# 230. MICRO

例如：

```text
Indicator calculation
Signal aggregation
canonical hash
```

V1可选 JMH。

---

# 231. QUERY

12J critical DB operations。

---

# 232. COMPONENT

例如：

```text
Strategy evaluation throughput
Order recovery processing
```

---

# 233. END_TO_END

例如：

```text
closed Kline → decision persistence
```

---

# 234. SOAK

V1：

```text
nightly/manual
```

不作为每 PR gate。

---

# 235. Performance Gate

不要对共享 CI runner设置过窄毫秒阈值。

使用：

```text
broad ceiling
regression trend
query plan evidence
resource counts
```

---

# 236. Memory Tests

至少对：

```text
large replay
archive streaming
API pagination
SSE slow clients
```

验证无明显 unbounded accumulation。

---

# 237. Resource Leak Tests

关注：

```text
DB connection
ResultSet/stream
HTTP response
WebSocket
file stream
executor
```

---

# 238. Thread Leak

测试 suite结束检查：

```text
non-daemon unexpected threads
```

可选。

---

# 239. Security Negative Tests

所有敏感接口必须有：

```text
unauthenticated
wrong role
AI actor
SYSTEM wrong capability
stale revision
missing idempotency
```

---

# 240. No Hidden Backdoor Test

扫描 routes/commands：

```text
force
bypass
unsafe
adminExecute
```

若出现需人工审查。

---

# 241. Production Side Effect Guard Test

任何 test profile：

```text
real Binance production endpoint + production side effect
```

必须技术上不可能。

---

# 242. Test Environment Exchange Guard

强制：

```text
production execution adapter disabled
```

---

# 243. Network Egress Guard

CI可选：

```text
deny production exchange hosts
```

---

# 244. Fake Exchange

提供：

```text
DeterministicExchangeStub
```

支持：

```text
accept
reject
timeout-before-send
timeout-after-send
partial fill
duplicate event
out-of-order event
disconnect
cancel race
```

---

# 245. Fake Exchange Must Be Stateful

仅返回固定 response不足以测试：

```text
ambiguity/recovery
```

---

# 246. Exchange Scenario Script

typed：

```text
ExchangeScenario
```

不是任意脚本。

---

# 247. Scenario Determinism

同 scenario：

```text
same observable sequence
```

---

# 248. Fake Market Gateway

支持：

```text
normal closed Kline
duplicate
gap
out-of-order
reconnect
REST recovery
```

---

# 249. Test Event Bus

可同步/record：

```text
published events
```

用于断言 after-commit等。

---

# 250. After-Commit Test

必须证明：

```text
transaction rollback
→ event not delivered as committed business event
```

---

# 251. Outbox Tests

若实现 transactional outbox：

必须：

```text
insert atomic
duplicate publish idempotent
restart recovery
```

---

# 252. Observability Tests

测试 metrics时：

```text
verify metric exists
bounded labels
expected increments
```

不要过度断言内部 timer实现。

---

# 253. Log Tests

只针对：

```text
secret absence
stable eventCode
reasonCode
```

不对完整字符串做脆弱 snapshot。

---

# 254. Alert Tests

使用：

```text
FixedQspClock
synthetic measurements
```

测试：

```text
minimum duration
dedup
recovery
silence
```

---

# 255. Production Acceptance Test Evidence

10F消费：

```text
QualityGateRun
QualityEvidence
```

至少确认：

```text
artifact hash matches
required gates PASS
evidence fresh
no forbidden waiver
```

---

# 256. Quality Gate Cannot Enable Live

永久：

```text
QualityGate PASS
≠ Live Enable
```

---

# 257. Quality Gate Cannot Promote Strategy

---

# 258. Quality Gate Cannot Approve Risk Policy

---

# 259. Quality Gate Cannot Deploy

CI可：

```text
publish ReleaseCandidate artifact
```

生产 deployment仍走 12E Human governance。

---

# 260. Quality Gate Waiver RBAC

向 12A 增加：

```text
QUALITY_READ
QUALITY_POLICY_MANAGE
QUALITY_WAIVER_APPROVE
TEST_QUARANTINE_MANAGE
```

---

# 261. Human-Only

生产至少：

```text
QUALITY_POLICY_MANAGE
QUALITY_WAIVER_APPROVE
TEST_QUARANTINE_MANAGE for Q0/Q1
```

---

# 262. AI Boundary

AI可：

```text
summarize failures
suggest missing tests
draft test cases
analyze flaky patterns
```

不能：

```text
mark failed test PASS
approve waiver
quarantine Q0
change golden automatically
disable gate
```

---

# 263. SYSTEM CI Actor

可：

```text
run tests
collect evidence
evaluate gate
```

不能：

```text
approve waiver
```

---

# 264. Quality Audit

至少：

```text
QUALITY_POLICY_ACTIVATED
QUALITY_GATE_RUN_COMPLETED
TEST_QUARANTINED
TEST_QUARANTINE_EXPIRED
QUALITY_WAIVER_APPROVED
QUALITY_WAIVER_EXPIRED
GOLDEN_BASELINE_CHANGED
BREAKING_CONTRACT_APPROVED
```

---

# 265. Test Quarantine Expiry

到期：

```text
gate FAIL
```

不能自动延长。

---

# 266. Waiver Expiry

同样。

---

# 267. Quarantine Dashboard

展示：

```text
test
risk class
owner
reason
age
expiry
linked issue
gate impact
```

---

# 268. No Flaky Leaderboard

不做：

```text
developer blame ranking
```

---

# 269. Test Health Metrics

建议：

```text
qsp_quality_gate_runs_total{gate,result}
qsp_quality_tests_total{suite,result}
qsp_quality_test_duration_seconds{suite}
qsp_quality_flaky_detected_total{suite}
qsp_quality_quarantined_tests{risk_class}
qsp_quality_waivers_active{gate}
qsp_quality_contract_breaking_total{type}
qsp_quality_determinism_failures_total{suite}
```

---

# 270. No Test Name Metric Label

避免高基数。

---

# 271. CI Duration

可以监控：

```text
PR gate duration
verify duration
E2E duration
```

用于优化反馈速度。

---

# 272. Fast Feedback

目标：

```text
fast failures early
```

顺序建议：

```text
compile/lint
→ unit/architecture
→ contract
→ repository/integration
→ frontend E2E
→ expensive suites
```

---

# 273. Fail Fast vs Collect All

PR：

```text
early fail allowed
```

Release Candidate：

推荐：

```text
collect independent suite results
```

生成完整 evidence。

---

# 274. Test Parallelization

仅在：

```text
isolation proven
```

后启用。

---

# 275. Shared External Suite

Testnet：

```text
serialized/keyed
```

避免互相污染。

---

# 276. Test Reports

必须保留：

```text
failed assertion
safe fixture refs
seed
correlation
environment fingerprint
```

---

# 277. No Secret In Reports

---

# 278. Screenshot / Video

Playwright失败可保留：

```text
screenshot/video/trace
```

但需：

```text
secret/PII safe test data
```

---

# 279. E2E Trace

不使用生产 secrets。

---

# 280. Test Naming

推荐：

```text
given_when_then
```

或：

```text
should...
```

但项目统一即可。

---

# 281. Reason-Code Tests

每个重要 domain ReasonCode：

至少有：

```text
one direct test
```

---

# 282. Enum Exhaustiveness

重要状态 enum新增值时：

```text
state-machine tests
frontend fallback tests
serialization tests
```

必须提醒。

---

# 283. Schema Evolution Test

DTO/entity schema变化：

```text
migration
contract
fixture version
```

一起验证。

---

# 284. Backward-Compatible Read Test

如果保留旧 archived JSON/snapshot：

新代码需能读取支持范围内旧 schema。

---

# 285. Unsupported Old Schema

必须：

```text
typed failure
```

不 silent misread。

---

# 286. Audit Tests

所有 Human-sensitive action：

```text
actor snapshot
permission
before/after refs
reason
timestamp
```

---

# 287. Audit Append-Only

数据库测试证明：

```text
no update/delete normal path
```

---

# 288. PII / Privacy Tests

12F至少：

```text
de-identification overlay
privacy export
tombstone
restore replay
```

---

# 289. Retention Tests

时间：

```text
FixedQspClock
```

边界：

```text
anchor < cutoff
```

精确验证。

---

# 290. Scheduler Tests

12H至少：

```text
misfire
lease
fencing
deadline
cancel
dead letter
restart
```

---

# 291. Database Capacity Tests

12J：

```text
steady growth
volatile
low sample
unknown disk
pressure level
```

---

# 292. Configuration Tests

12G：

```text
source precedence
must-be-explicit
SafetyCeiling
module convergence
rollback new revision
```

---

# 293. Release Tests

12E：

```text
same artifact digest
no latest
dirty build reject
post-deploy Live disabled
```

---

# 294. Test Environment Profiles

建议：

```text
test-unit
test-integration
test-fault
test-performance
test-external
```

---

# 295. Production Profile

测试代码必须断言：

```text
production profile cannot enable failpoints/fake exchange
```

---

# 296. Test-Only Beans

使用：

```text
@Profile("test-*")
```

或等价隔离。

---

# 297. No Test Bean Leakage

生产 context启动测试：

```text
assert no test-only bean loaded
```

---

# 298. Build Artifact Test

Release artifact：

```text
must not package test fixtures with secrets
```

允许必要：

```text
test classes not in runtime artifact
```

---

# 299. Dependency Scope

test dependencies：

```text
test scope/dev dependency
```

不能进入生产 runtime不必要 classpath。

---

# 300. Frontend Mocking

组件测试可 mock API。

Playwright critical：

优先：

```text
real backend + fake external adapters
```

---

# 301. Full-Stack Test Environment

建议 Compose：

```text
unx
unm
PostgreSQL
Redis
FakeExchange
```

---

# 302. Full-Stack Seed API

不开放生产。

可通过：

```text
test-only fixture loader
```

---

# 303. Test Fixture Loader

生产 artifact/profile：

```text
disabled/unavailable
```

---

# 304. No Hidden `/test/reset`

production route不存在。

---

# 305. Resilience Test Matrix

至少维护：

```text
dependency
fault
expected state
expected restriction
expected recovery
duplicate-effect check
```

---

# 306. Required Matrix Rows

```text
Market WS disconnected
Market REST unavailable
Private WS disconnected
Exchange submit timeout-before-send
Exchange submit timeout-after-send
Exchange reject
Exchange duplicate event
Exchange out-of-order event
DB unavailable
DB deadlock
Redis unavailable
AI unavailable
Notification unavailable
Archive repository unavailable
Backup repository unavailable
```

---

# 307. Recovery Evidence

每个关键 fault scenario断言：

```text
observable alert/reason
durable state
recovery path
no auto permission restoration
```

---

# 308. No “Exception Was Thrown” Only

Fault test必须验证：

```text
final domain/operational state
```

---

# 309. Performance Regression Baseline

对 critical operations可保存：

```text
broad historical trend
```

不保存：

```text
single exact ms golden
```

---

# 310. SQL Plan Baseline

12J：

```text
plan characteristics
```

比 wall-clock更稳定。

---

# 311. Frontend Performance

V1只要求：

```text
critical pages not obviously pathological
bounded table rendering
SSE updates not leak memory
```

不设复杂 Lighthouse gate。

---

# 312. Accessibility

建议基本自动测试：

```text
form labels
keyboard critical actions
aria for status
```

V1可用 Playwright + axe若项目批准依赖。

不是本规格核心 gate。

---

# 313. Browser Support

V1至少：

```text
current Chromium
```

Playwright primary。

可选：

```text
Firefox/WebKit
```

不强制所有 PR。

---

# 314. Test Traceability

每个正式 spec Acceptance Criteria应能映射：

```text
test class
test method
quality evidence
```

---

# 315. Requirement ID

建议 Codex实现时为关键 invariant分配：

```text
QSP-12K-REQ-...
```

或复用文档 section/criterion。

---

# 316. Traceability Record

```text
RequirementTestTrace
├── requirementRef
├── riskClass
├── testRefs
├── gateRefs
└── traceHash
```

---

# 317. No Need To Map Every Line

重点：

```text
Q0/Q1 invariants
```

必须映射。

---

# 318. Missing Q0 Trace

Release Gate：

```text
FAIL
```

---

# 319. Quality Gate Evidence API

可提供只读：

```text
GetQualityGateStatusQuery
GetQualityEvidenceQuery
ListTestQuarantinesQuery
ListQualityWaiversQuery
```

---

# 320. No “Mark Passed” API

永久禁止。

---

# 321. Frontend

新增：

```text
System / Quality
System / Test Evidence
System / Quarantines
System / Quality Waivers
```

---

# 322. Quality Page

展示：

```text
gate
source revision
artifact hash
status
required suites
failed checks
evidence age
waivers
```

---

# 323. No Aggregate Quality Score

不显示：

```text
92/100
```

---

# 324. Quarantine Warning

Q0/Q1明显显示。

---

# 325. Waiver Warning

显示：

```text
temporary exception
reason
expiry
approver
compensating evidence
```

---

# 326. Release Page Integration

12E ReleaseCandidate显示：

```text
Quality Gate status
```

---

# 327. Production Acceptance Integration

10F显示：

```text
exact build QualityEvidence
```

---

# 328. SSE

可推送低频：

```text
QualityGateUpdated
TestQuarantineUpdated
QualityWaiverUpdated
```

---

# 329. Public API

建议：

```text
GetActiveQualityGatePolicyQuery
GetQualityGateRunQuery
ListQualityGateRunsQuery
GetQualityEvidenceQuery
ListTestQuarantinesQuery
ListQualityWaiversQuery
CreateTestQuarantineCommand
ExpireTestQuarantineCommand
ApproveQualityWaiverCommand
```

---

# 330. No CI Execution From Production UI

V1 UI只看：

```text
evidence/governance
```

不提供：

```text
Run Tests On Production
```

---

# 331. CI Integration

项目 CI至少分：

```text
backend-fast
backend-verify
frontend
contract
e2e
security
release-candidate
```

实际 workflow可合并 job，但证据要区分。

---

# 332. Backend Fast

```text
compile
unit
property
architecture
```

---

# 333. Backend Verify

```text
repository
Testcontainers
integration
determinism
concurrency
critical fault
```

---

# 334. Frontend

```text
lint
typecheck
Vitest
build
```

---

# 335. Contract

```text
OpenAPI generation
OpenAPI diff
SSE schema
frontend type compatibility
```

---

# 336. E2E

```text
Playwright critical journeys
```

---

# 337. Security

```text
dependency scan
secret scan
permission matrix
security tests
```

---

# 338. Release Candidate

汇总：

```text
exact artifact
all required gates
migration
restore
performance
fault/recovery
```

---

# 339. No CI Secret Overexposure

CI logs：

```text
mask secrets
```

---

# 340. Testcontainers Pull

推荐固定：

```text
image version/digest
```

避免 latest漂移。

---

# 341. Dependency Lock

Node：

```text
lockfile
```

Maven：

```text
resolved dependency evidence
```

与 12E build provenance一致。

---

# 342. Reproducibility

CI环境版本进入：

```text
QualityEvidence
TestEnvironmentFingerprint
```

---

# 343. Flaky Detection

可通过：

```text
historical pass/fail
same revision repeated suite
```

检测。

---

# 344. Flaky Detector Does Not Auto Quarantine

只：

```text
flag
```

Human决定。

---

# 345. Test Runtime Budget

CI需要：

```text
fast PR feedback
```

所以 expensive suite分层。

---

# 346. No Removing Critical Test For Speed

Q0 critical suite必须留在：

```text
verify / release
```

---

# 347. Test Parallel Shards

E2E/performance可分 shard，

但结果合并必须：

```text
complete
```

缺 shard：

```text
INDETERMINATE
```

---

# 348. Coverage Evidence

Coverage report绑定：

```text
source revision
```

---

# 349. Coverage Exclusion Review

新增 exclude pattern：

```text
review
```

不能隐藏业务代码。

---

# 350. Test Failure Artifact Retention

按 12F：

```text
SHORT/STANDARD
```

Q0 incident-related evidence可提升 retention。

---

# 351. Playwright Media Retention

短期，

除非关联：

```text
release failure/incident
```

---

# 352. Quality Incident

以下可触发 12D Incident：

```text
production artifact missing required evidence
test gate bypass detected
Q0 flaky regression
contract drift after deployment
production behavior contradicts accepted invariant
```

---

# 353. Test Gate Bypass

定义：

```text
release/deploy exact artifact
without required quality evidence
```

必须：

```text
HIGH/CRITICAL governance incident
```

---

# 354. No Auto Live Kill From Test Pipeline Failure

生产已运行系统：

```text
new CI failure
```

不自动停 Live。

如果证明当前 production安全受影响：

通过：

```text
Incident → 10D restriction
```

---

# 355. Quality Evidence Freshness

Release Candidate：

```text
artifact immutable
```

所以 evidence只要：

```text
bind exact artifact
```

通常不因时间自然失效。

---

# 356. Environment-Sensitive Evidence

例如：

```text
external testnet
security scan
dependency vulnerability DB
```

可有 freshness。

---

# 357. Static Evidence

例如：

```text
unit tests
architecture tests
artifact-bound contract tests
```

无需按天过期。

---

# 358. Vulnerability Data Freshness

由 12B policy。

---

# 359. Quality Policy Change

ACTIVE immutable。

新版本：

```text
DRAFT → ACTIVE
old ACTIVE → RETIRED
```

---

# 360. Policy Tightening

新 release使用新 policy。

不 retroactively把旧 historical gate改写。

---

# 361. Policy Loosening

生产：

```text
Human approval
reason
audit
```

---

# 362. AI Cannot Loosen Gate

---

# 363. Test Quarantine Persistence

建议：

```text
test_quarantine_record
```

可放 common governance DB。

---

# 364. Gate Waiver Persistence

必须 immutable history。

---

# 365. Test Evidence Storage

原始报告：

```text
artifact repository / CI artifact
```

QSP DB不存大 blob。

---

# 366. Hash

报告使用：

```text
SHA-256
```

---

# 367. Report Ref Missing

Gate required evidence：

```text
INDETERMINATE
```

---

# 368. Report Tamper

hash mismatch：

```text
FAIL
```

---

# 369. Test Ordering In CI

推荐：

```text
1. compile / static
2. unit / property
3. architecture
4. contract
5. repository / integration
6. concurrency / determinism
7. frontend
8. E2E
9. fault / migration / restore
10. performance / external as policy
```

---

# 370. Unit Test Duration

目标：

```text
fast enough for local frequent run
```

具体秒数不硬编码。

---

# 371. Slow Test Tagging

超过约定阈值：

```text
tag integration/performance
```

不要假装 unit。

---

# 372. Test Style

推荐：

```text
Arrange
Act
Assert
```

避免过度抽象导致测试无法理解。

---

# 373. One Test One Behavior

尽量。

但 state-machine table-driven tests可一次覆盖多个合法转换。

---

# 374. Assertion Quality

必须断言：

```text
state
reason
economic values
events
side-effect count
```

而不是只：

```text
assertNotNull
```

---

# 375. Negative Assertions

Q0测试大量需要：

```text
verify no second order
verify no SELL
verify no Live enable
verify no duplicate Fill
verify no secret leak
```

---

# 376. Exactly-Once Claim Test

禁止测试命名：

```text
exactlyOnce...
```

如果系统实际是：

```text
at-least-once + idempotency
```

应正确命名。

---

# 377. Convergence Tests

对于 duplicate/out-of-order facts：

测试最终：

```text
converges to same authoritative state
```

---

# 378. Event Ordering Tests

测试：

```text
duplicate
out-of-order
delayed
```

不能只 happy path。

---

# 379. Fail Closed Tests

必须覆盖：

```text
missing config
missing exchange rules
stale risk snapshot
unknown readiness
missing quality evidence
corrupt archive
incomplete lifecycle journal
```

---

# 380. UNKNOWN State Tests

QSP很多核心领域有 UNKNOWN/INDETERMINATE。

每个必须确保：

```text
not treated as PASS/READY
```

---

# 381. No False Green

UI tests也要：

```text
UNKNOWN
INDETERMINATE
STALE
```

不显示为 green success。

---

# 382. Human Approval Tests

所有 Human-only流程：

```text
AI/SYSTEM attempts rejected
```

---

# 383. Audit Coupling Tests

敏感状态改变必须：

```text
state + audit
```

同事务/一致。

---

# 384. Event After Commit Tests

敏感事件：

```text
after commit
```

不是 transaction中提前广播。

---

# 385. Persistence Failure Tests

模拟：

```text
audit write fails
```

按 12A规则：

```text
fail closed where required
```

---

# 386. Observability Failure Tests

metrics/log backend失败：

```text
core continues
```

Audit persistence例外按安全规则。

---

# 387. Test Review Checklist

Code review时至少：

```text
Does behavior change have tests?
Does state transition have negative tests?
Does external side effect have duplicate/failure tests?
Does time logic use QspClock?
Does DB logic use Testcontainers if PostgreSQL-specific?
Does new public API update OpenAPI contract?
Does new enum have frontend fallback?
Does new config have validation?
Does new permission have deny tests?
Does new job have retry/idempotency tests?
Does new migration have upgrade test?
```

---

# 388. Definition Of Done

功能不能标记 Done，除非：

```text
implementation
tests
observability where required
migration where required
docs/runbook where required
quality gates PASS
```

---

# 389. Critical Defect Escape

若生产出现本应被测试捕获的问题：

必须：

```text
add regression test before/with fix
```

---

# 390. Regression Test

必须先证明：

```text
old behavior fails
```

再 fix后：

```text
passes
```

如果技术上可行。

---

# 391. Bug Fix Without Regression Test

Q0/Q1默认：

```text
not acceptable
```

---

# 392. Incident Postmortem Integration

Postmortem Follow-up可要求：

```text
new test
new fault scenario
new gate
```

---

# 393. Quality Debt

可记录：

```text
missing test
quarantined test
manual-only check
```

但不做模糊 score。

---

# 394. Quality Debt Record

```text
QualityDebtItem
├── itemId
├── riskClass
├── description
├── reason
├── owner
├── linkedRequirement
├── dueAt nullable
├── status
└── itemHash
```

---

# 395. Status

```text
OPEN
PLANNED
RESOLVED
ACCEPTED_TEMPORARILY
```

---

# 396. ACCEPTED_TEMPORARILY

必须有：

```text
expiry
waiver
```

---

# 397. No Permanent “Won't Test”

Q0/Q1默认禁止。

---

# 398. Manual Test Evidence

V1允许少量：

```text
external testnet
operator drill
DR exercise
```

---

# 399. Manual Evidence

必须：

```text
actor
time
exact release/artifact
steps
result
attachments/hash
```

---

# 400. Manual ≠ Unstructured Note

---

# 401. Production Acceptance Manual Drill

10F已有：

```text
kill switch
restore
UNKNOWN
```

12K要求：

```text
evidence format standardized
```

---

# 402. Quality Evidence Source Type

```text
AUTOMATED
MANUAL_DRILL
EXTERNAL_VALIDATION
```

---

# 403. Required Automation

Q0 correctness不得仅：

```text
manual drill
```

至少一层自动化。

---

# 404. Test Reliability Target

Required automated suite本身必须：

```text
deterministic enough to gate release
```

---

# 405. External Suite

若不稳定：

不得成为唯一证据。

---

# 406. Test Sandbox Safety

测试环境必须：

```text
different DB
different Redis
different exchange endpoint
different credentials
clear environment marker
```

---

# 407. Production DB Protection

测试程序若连接 production DB：

```text
hard fail
```

通过 environment identity guard。

---

# 408. Production Exchange Protection

同样：

```text
hard fail
```

---

# 409. Test Account Prefix

可要求：

```text
test installation/account marker
```

---

# 410. Cleanup

外部 testnet对象：

```text
best-effort cleanup
```

但不影响 test结果 authority。

---

# 411. No Production Data Mutation

CI永久禁止。

---

# 412. Build Reproducibility Test

ReleaseCandidate至少验证：

```text
artifact digest
source revision
dependency locks
```

与 12E一致。

---

# 413. Source Dirty Test

生产 build：

```text
dirty=false
```

---

# 414. Frontend-Backend Contract Build

unm必须基于当前：

```text
OpenAPI/types
```

成功编译。

---

# 415. API Major Compatibility E2E

启动：

```text
supported pair
```

验证正常。

不兼容 pair：

```text
blocking screen
```

---

# 416. Upgrade Compatibility Test

部署前至少：

```text
old DB schema/data
→ migration
→ new backend
→ new frontend
```

---

# 417. Rollback Compatibility Test

如果 release声明 application rollback compatible：

必须实际：

```text
new schema
→ old app startup/critical reads
```

验证。

---

# 418. No False Rollback Claim

未测试：

```text
cannot mark compatible
```

---

# 419. Data Retention Upgrade Test

migration后：

```text
retention anchors/holds/tombstones
```

保持。

---

# 420. Job Upgrade Test

旧 queued job payload：

新版本必须：

```text
support or typed reject/reconcile
```

不能反序列化崩溃。

---

# 421. API Idempotency Upgrade Test

旧 IN_PROGRESS/COMPLETED records：

新版本可继续安全解释。

---

# 422. Event Version Upgrade Test

SSE旧 client策略：

```text
compatible optional field
or explicit unsupported version behavior
```

---

# 423. Config Upgrade Test

旧 ConfigSnapshot：

通过：

```text
ConfigSchemaMigration
```

正确迁移。

---

# 424. AI Structured Schema Upgrade Test

旧 ResearchArtifact：

支持范围内可读取。

---

# 425. Archive Schema Rehydration Test

旧 archive schema：

```text
compatible adapter
or typed unsupported
```

---

# 426. Time Boundary Tests

至少：

```text
UTC midnight
month boundary
year boundary
leap day where applicable
DST irrelevant/UTC proof
```

---

# 427. Daily Risk Rollover

特别测试：

```text
pending reservation crosses 00:00Z
```

---

# 428. Numeric Boundary Tests

至少：

```text
zero
very small quantity
minNotional boundary
step size boundary
profit target equality
risk limit equality
near max NUMERIC supported range
```

---

# 429. Equality Semantics

每个 formal rule明确：

```text
>=
>
<=
<
```

必须有边界 test。

---

# 430. Exchange Precision Tests

Symbol rules：

```text
floor quantity
step size
minNotional after normalization
dust
```

---

# 431. Fee Asset Tests

至少：

```text
quote fee
base fee
other fee asset with quote valuation if supported
```

---

# 432. Missing Fee Valuation

应：

```text
typed incomplete/reconciliation
```

不能静默 0。

---

# 433. Failure Message Test

用户/运营可理解，

但 client逻辑仍用：

```text
code
```

---

# 434. Error Code Backward Compatibility

已发布 API v1 code：

```text
rename/removal = breaking
```

---

# 435. Reason Code Backward Compatibility

同理对前端依赖的稳定 domain reason code。

---

# 436. Quality Runbooks

Codex 必须生成：

```text
docs/runbooks/TEST-FAILURE-TRIAGE.md
docs/runbooks/FLAKY-TEST.md
docs/runbooks/QUALITY-GATE-WAIVER.md
docs/runbooks/RELEASE-CANDIDATE-QUALITY-VALIDATION.md
docs/runbooks/FAULT-INJECTION-TESTING.md
```

---

# 437. TEST-FAILURE-TRIAGE

至少：

```text
identify suite
classify PRODUCT/TEST/INFRA/EXTERNAL
reproduce exact revision
use environment fingerprint
capture seed
no rerun-until-green
link defect
verify regression test
```

---

# 438. FLAKY-TEST

至少：

```text
confirm reproducibility pattern
identify time/random/concurrency/shared-state cause
quarantine only when necessary
owner/expiry/issue
Q0 quarantine default forbidden
remove quarantine only after repeated stable evidence
```

---

# 439. QUALITY-GATE-WAIVER

至少：

```text
failed gate
risk class
why cannot fix before release
compensating evidence
expiry
Human approver
which waivers are forbidden
```

---

# 440. RELEASE-CANDIDATE-QUALITY-VALIDATION

至少：

```text
exact source revision
exact build artifact
mvn verify
frontend build/typecheck/tests
contract diff
migration
determinism
concurrency
fault suite
restore
performance critical
security permission matrix
waiver/quarantine review
```

---

# 441. FAULT-INJECTION-TESTING

至少：

```text
allowed environments
test-only failpoints
Exchange ambiguity
DB/Redis failure
restart points
expected state
no real production side effect
cleanup
evidence
```

---

# 442. Implementation Tasks

## Task 1 — Test Classification

实现：

```text
risk classes
JUnit tags
suite taxonomy
```

## Task 2 — Common Test Kit

创建：

```text
FixedQspClock helpers
deterministic UUID/test IDs
BigDecimal assertions
event recorder
fixture builders
```

## Task 3 — Property Test Kit

覆盖 financial/state invariants。

## Task 4 — Architecture Tests

使用 Spring Modulith/ArchUnit验证所有正式边界。

## Task 5 — PostgreSQL Testcontainers

统一 test base / lifecycle / Flyway。

## Task 6 — Redis Testcontainers

统一 Redis integration test infra。

## Task 7 — Fake Exchange

实现 stateful deterministic：

```text
accept/reject
timeout before/after send
partial fill
duplicate/out-of-order
disconnect
cancel race
```

## Task 8 — Fake Market Gateway

实现 gap/reconnect/backfill fixture。

## Task 9 — Crash Failpoints

仅 test profile。

## Task 10 — Determinism Suite

Strategy / Backtest / Experiment candidate generation。

## Task 11 — Concurrency Suite

Capital/Position/Order/Idempotency/Job/Promotion/Risk/Config。

## Task 12 — Contract Suite

OpenAPI / Error / SSE / frontend types。

## Task 13 — Frontend Test Kit

Vitest + Playwright，统一 API fake/full-stack环境。

## Task 14 — Security Suite

RBAC / Human-only / Secret sentinel / CORS/CSRF。

## Task 15 — Recovery Suite

Market/Account/Order/DB/Redis/restart。

## Task 16 — Backup/DR Suite

restore + privacy lifecycle replay。

## Task 17 — Migration Suite

fresh + upgrade + representative data。

## Task 18 — Performance Suite

critical DB/query/component tests。

## Task 19 — Quality Gate Domain

实现：

```text
QualityGatePolicy
QualityGateRun
QualityEvidence
TestQuarantineRecord
QualityGateWaiver
```

## Task 20 — CI Pipeline

分层执行并发布证据。

## Task 21 — Release Integration

12E ReleaseCandidate消费 exact QualityEvidence。

## Task 22 — Production Acceptance Integration

10F验证 required gates。

## Task 23 — Frontend Quality UI

实现 gate/evidence/quarantine/waiver views。

## Task 24 — Observability

quality pipeline metrics。

## Task 25 — Runbooks

生成第 436 节文件。

## Task 26 — Tests For Testing Infrastructure

验证 gate/quarantine/waiver本身。

---

# 443. Required Test Infrastructure Packages

建议：

```text
unx/src/test/java/com/qsp/testkit/
├── clock/
├── ids/
├── fixtures/
├── exchange/
├── market/
├── events/
├── database/
├── redis/
├── concurrency/
├── failpoint/
└── assertions/
```

---

# 444. No Production Dependency On Test Kit

Architecture test确保：

```text
main source
does not depend on testkit
```

---

# 445. Required Backend Gate Commands

Codex 应确保以下命令存在并成功：

```text
mvn test
mvn verify
```

---

# 446. Required Frontend Gate Commands

Codex 应确保 package scripts至少能完成：

```text
lint
typecheck
test
build
test:e2e
```

具体命令以 `package.json` 为准。

---

# 447. Release Candidate Required Evidence

至少：

```text
backend unit/property/architecture PASS
backend repository/integration PASS
PostgreSQL Testcontainers PASS
Redis Testcontainers PASS
determinism PASS
critical concurrency PASS
critical fault injection PASS
OpenAPI contract PASS
SSE contract PASS
frontend lint/typecheck/unit PASS
frontend build PASS
critical Playwright E2E PASS
migration upgrade PASS
restore integration PASS
security permission matrix PASS
secret sentinel scan PASS
critical query/index tests PASS
no active forbidden Q0 quarantine
no expired waiver/quarantine
```

---

# 448. Optional / Policy-Driven Evidence

可：

```text
Binance Testnet integration
large performance profile
soak test
manual DR drill
manual operator drill
accessibility extended suite
```

---

# 449. Required Quality Gate Failure Semantics

任何 required suite：

```text
FAIL
→ gate FAIL
```

Missing/invalid report：

```text
INDETERMINATE
```

不是 PASS。

---

# 450. Required Waiver Semantics

若 gate允许 waiver：

```text
original result remains FAIL/INDETERMINATE
```

最终 governance可显示：

```text
WAIVED_FOR_RELEASE
```

但不能把原 result改成 PASS。

---

# 451. Recommended Final Gate View

例如：

```text
Contract: PASS
Architecture: PASS
Determinism: PASS
Concurrency: PASS
Restore: PASS
Performance: PASS
Security: FAIL (WAIVER W-12 active until ...)
```

不伪造全绿。

---

# 452. Production Acceptance Rule

对本规格标为：

```text
non-waivable Q0
```

的 gate：

```text
10F must reject acceptance
```

---

# 453. Non-Waivable Minimum

至少：

```text
duplicate economic effect protection
Order/Fill idempotency
Capital/PnL invariants
Live Control / Kill Switch boundary
RBAC Human-only production commands
Secret leakage
API idempotency for production commands
Job external-mutation retry prohibition
Database no-external-call transaction boundary
Restore critical integrity
```

---

# 454. Acceptance Criteria

完成后必须满足：

1. Test ≠ Production Proof。
2. Coverage ≠ Correctness。
3. Coverage %不作为质量评分。
4. Unit ≠ Integration。
5. Integration ≠ E2E。
6. E2E ≠ Production Acceptance。
7. CI PASS ≠ Production Acceptance。
8. Production Acceptance PASS ≠ Profitability。
9. Backtest PASS ≠ Promotion。
10. Determinism ≠ Quality。
11. Performance ≠ Capacity Forecast。
12. Security test ≠ guarantee。
13. Mock ≠ exchange reality。
14. Fault injection ≠ random chaos。
15. Flaky test不是正常状态。
16. retry test不等于修flaky。
17. test data≠production data。
18. golden update需review。
19. quality gate≠Human approval。
20.每个Q0 safety invariant有自动化test。
21.金融公式有unit/property。
22. external ambiguity有fault/crash test。
23. idempotency有duplicate/concurrency tests。
24. recovery有restart/reconciliation tests。
25. architecture boundary自动测试。
26. PostgreSQL constraint用真实Postgres。
27. Redis相关用真实Redis。
28. API contract自动测试。
29. frontend关键流程有Playwright。
30. Backtest deterministic repeat。
31. time logic用QspClock。
32. tests不调用production Exchange。
33. CI不下production订单。
34. test credential非production。
35. test failure阻断gate。
36. deterministic test不rerun-until-green。
37. quarantine显式/有expiry。
38. golden不blind update。
39. coverage不诱导无意义测试。
40. production-sensitive behavior不能以“难测”豁免。
41. deterministic input输出一致。
42. property seed保留。
43. parallel tests不依赖顺序。
44. fixtures隔离。
45. test data无真实secret/不必要PII。
46. QualityEvidence绑定exact artifact。
47. risk classes完成。
48. test taxonomy完成。
49. unit requirements完成。
50. property tests完成。
51. financial properties完成。
52. signal properties完成。
53. indicator properties完成。
54. state-machine tests完成。
55. Architecture Tests完成。
56. architecture violation CI FAIL。
57. module tests完成。
58. repository真实Postgres。
59. no H2 persistence proof。
60. PG18 Testcontainers完成。
61. Redis8 Testcontainers完成。
62. CI container isolation完成。
63. real Flyway in tests。
64. fresh-install migration test。
65. upgrade migration test。
66. data-preservation migration test。
67. migration failure/no-repair test。
68. REST/OpenAPI contract test。
69. SSE contract test。
70. frontend type contract完成。
71. golden review治理完成。
72. Vitest coverage完成。
73. Playwright critical journeys完成。
74. no production Exchange in E2E。
75. fake/sim exchange adapter完成。
76. testnet optional suite完成。
77. production credential test禁止。
78. StrategyRuntime determinism完成。
79. Backtest determinism完成。
80. semantic fingerprint完成。
81. double-run test完成。
82. replay isolation完成。
83. no-look-ahead test完成。
84. warm-up test完成。
85. NEXT_BAR_OPEN test完成。
86. end-of-data test完成。
87. recovery baseline test完成。
88. Q0 DB concurrency tests完成。
89. deterministic race coordination完成。
90. crash-point tests完成。
91. failpoint test-only完成。
92. targeted fault injection完成。
93. Exchange ambiguity test完成。
94. private stream gap test完成。
95. market gap test完成。
96. Redis loss test完成。
97. AI outage test完成。
98. notification outage test完成。
99. authentication/authz tests完成。
100. permission matrix完成。
101. Human-only negative tests完成。
102. AI negative tests完成。
103. Automation negative tests完成。
104. secret sentinel tests完成。
105. no real Secret fixture。
106. synthetic PII完成。
107. production DB copy默认禁止。
108. API idempotency matrix完成。
109. Job idempotency matrix完成。
110. DB safety matrix完成。
111. migration tests完整。
112. backup restore test完成。
113. DR test完成。
114. incident lifecycle test完成。
115. kill switch tests完成。
116. risk tests完成。
117. PnL tests完成。
118. Position tests完成。
119. eligibility reason-code tests完成。
120. Signal tests完成。
121. Indicator tests完成。
122. Market tests完成。
123. Paper tests完成。
124. Backtest tests完成。
125. Experiment tests完成。
126. Walk-Forward tests完成。
127. Shadow tests完成。
128. Promotion tests完成。
129. AI Research tests完成。
130. Mutation Engine tests完成。
131. Evolution tests完成。
132. Counterfactual tests若实现则完成。
133. Research Orchestrator tests完成。
134. Identity/RBAC tests完成。
135. Secrets tests完成。
136. Observability tests完成。
137. Release/Deployment tests完成。
138. Retention/Privacy tests完成。
139. Config/Feature tests完成。
140. API tests完成。
141. Database performance tests完成。
142. TestDataCategory完成。
143. FixtureManifest完成。
144. fixture immutable/versioned。
145. historical fixture provenance完整。
146. DatasetRevision test semantics完成。
147. fixture size profiles完成。
148. tests隔离。
149. no order-dependent tests。
150. fixed IDs/time完成。
151. async tests无裸sleep。
152. flaky定义完成。
153. deterministic tests不auto retry。
154. quarantine model完成。
155. quarantine owner/reason/expiry/issue完整。
156. Q0 quarantine默认禁止。
157. QualityGateWaiver完成。
158. waiver Human-only。
159. AI不能waive。
160. waiver必须expiry。
161. non-waivable Q0定义完成。
162. coverage policy完成。
163. generated code合理排除。
164. no coverage gaming。
165. mutation testing optional。
166. static analysis baseline完成。
167. JUnit tags完成。
168. Maven profiles完成。
169. mvn test内容完成。
170. mvn verify内容完成。
171. performance suite分层。
172. DR suite分层。
173. external testnet不绑PR。
174. frontend scripts完成。
175. QualityGatePolicy完成。
176. policy version immutable。
177. gate results完整。
178. missing evidence INDETERMINATE。
179. gate stages完整。
180. COMMIT gate完成。
181. PR gate完成。
182. MAIN gate完成。
183. RC gate完成。
184. Production Acceptance evidence integration完成。
185. QualityEvidence完成。
186. evidence绑定artifact。
187. rebuild使旧evidence stale。
188. raw reports不存大DB blob。
189. gate run完成。
190.无quality score。
191. failure classification完成。
192. product failure不rerun-until-green。
193. infra/external允许rerun。
194. property failure保seed。
195. repro command完成。
196. environment fingerprint完成。
197. CI timezone固定UTC。
198. locale固定。
199. parallelization只在隔离后。
200. Testcontainers数据隔离完成。
201. FK-aware cleanup完成。
202. fixture builders完成。
203. invalid fixture显式。
204. snapshot test适用边界完成。
205. golden scenario explainable。
206. metamorphic tests完成。
207. bounded fuzz可选完成。
208. performance classes完成。
209. performance gate不过度脆弱。
210. memory/resource leak tests完成。
211. sensitive negative tests完成。
212. no hidden backdoor scan/review。
213. production side-effect test技术阻断。
214. test exchange guard完成。
215. FakeExchange stateful完成。
216. FakeMarket完成。
217. after-commit tests完成。
218. outbox tests若实现则完成。
219. observability metric/log tests完成。
220. 10F quality evidence integration完成。
221. QualityGate不enable Live。
222. QualityGate不Promote Strategy。
223. QualityGate不activate Risk。
224. CI不deploy production。
225. quality RBAC完成。
226. Human-only quality governance完成。
227. AI boundary完成。
228. SYSTEM CI actor boundary完成。
229. audit actions完成。
230. quarantine expiry fail。
231. waiver expiry fail。
232. Quality UI完成。
233. no quality score UI。
234. release page integration完成。
235. SSE quality updates完成。
236. Quality API只读/治理完成。
237. no Mark Passed API。
238. CI pipeline分层完成。
239. Backend fast完成。
240. Backend verify完成。
241. frontend gate完成。
242. contract gate完成。
243. E2E gate完成。
244. security gate完成。
245. RC evidence汇总完成。
246. CI logs secret-safe。
247. Testcontainers image pinning完成。
248. dependency lock evidence完成。
249. flaky detector不auto quarantine。
250. expensive suites分层完成。
251. Q0 critical tests不因速度删除。
252. shard缺失→INDETERMINATE。
253. coverage evidence绑定revision。
254. coverage exclude review。
255. test artifact retention完成。
256. quality incident integration完成。
257. gate bypass incident完成。
258. CI failure不auto kill Live。
259. evidence freshness分类完成。
260. QualityPolicy lifecycle完成。
261. policy loosening Human-only。
262. AI不能loosen gate。
263. quarantine/waiver persistence完成。
264. report refs/hashes完成。
265. tamper→FAIL。
266. CI ordering完成。
267. slow test tagging完成。
268. assertions质量完成。
269. negative assertions完成。
270. no false exactly-once naming。
271. convergence tests完成。
272. event ordering tests完成。
273. fail-closed tests完成。
274. UNKNOWN/INDETERMINATE不显示PASS。
275. UI no false green tests完成。
276. audit coupling tests完成。
277. after-commit tests完成。
278. audit persistence failure semantics完成。
279. observability backend failure semantics完成。
280. review checklist完成。
281. Definition of Done完成。
282. Q0/Q1 bug regression test policy完成。
283. Postmortem test follow-up integration完成。
284. QualityDebt完成。
285. no permanent won't-test Q0/Q1。
286. manual evidence结构化。
287. Q0 correctness至少自动化。
288. test sandbox isolation完成。
289. production DB guard完成。
290. production Exchange guard完成。
291. no production mutation CI。
292. build identity tests完成。
293. dirty build test完成。
294. frontend/backend contract build完成。
295. API compatibility E2E完成。
296. upgrade compatibility test完成。
297. rollback compatibility test完成。
298. no false rollback claim。
299. retention upgrade test完成。
300. queued job upgrade test完成。
301. API idempotency upgrade test完成。
302. SSE upgrade test完成。
303. config upgrade test完成。
304. AI schema upgrade test完成。
305. archive rehydration schema test完成。
306. UTC boundary tests完成。
307. daily risk rollover boundary完成。
308. numeric boundary tests完成。
309. equality semantics tests完成。
310. exchange precision tests完成。
311. fee asset tests完成。
312. missing fee valuation test完成。
313. error-code compatibility tests完成。
314. runbooks全部生成。
315. common testkit完成。
316. production代码不依赖testkit。
317. `mvn test`通过。
318. `mvn verify`通过。
319. frontend lint通过。
320. frontend typecheck通过。
321. frontend unit tests通过。
322. frontend build通过。
323. Playwright critical E2E通过。
324. RC required evidence完整。
325. non-waivable Q0 gates全部PASS。

---

# 455. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Test Taxonomy:
- risk classes:
- layers:
- JUnit tags:
- Maven profiles:

Test Kit:
- clocks:
- IDs:
- fixtures:
- BigDecimal assertions:
- event recorder:
- concurrency helpers:

Unit / Property:
- financial invariants:
- signal invariants:
- state machines:
- seeded properties:

Architecture:
- Spring Modulith:
- ArchUnit:
- forbidden dependencies:
- production-boundary tests:

Persistence:
- PostgreSQL Testcontainers:
- Redis Testcontainers:
- Flyway fresh install:
- upgrade migrations:
- locking/concurrency:

External Adapters:
- FakeExchange:
- FakeMarket:
- recorded fixtures:
- testnet suite:

Determinism:
- StrategyRuntime:
- Backtest:
- semantic fingerprints:
- no-look-ahead:
- replay isolation:

Concurrency:
- capital:
- position:
- fill:
- API idempotency:
- jobs:
- promotion:
- risk:
- config:

Fault / Crash:
- failpoints:
- Exchange ambiguity:
- private stream:
- Market gap:
- DB:
- Redis:
- provider outages:

Security:
- role matrix:
- Human-only:
- AI/System negative tests:
- Secret sentinel:
- CSRF/CORS:

Contracts:
- OpenAPI:
- error catalog:
- SSE:
- frontend types:
- golden diff:

Frontend:
- Vitest:
- Playwright:
- critical journeys:
- unknown-state UX:
- no false green:

Backup / DR:
- restore:
- lifecycle replay:
- privacy resurrection prevention:
- Live disabled:

Performance:
- query plans:
- critical DB queries:
- memory/resource leaks:
- capacity tests:

Quality Gates:
- policy:
- stages:
- evidence:
- artifact binding:
- quarantine:
- waiver:
- non-waivable Q0:

CI:
- backend-fast:
- backend-verify:
- frontend:
- contract:
- e2e:
- security:
- release-candidate:

Persistence:
- quality metadata:

Frontend Quality UI:
- gate:
- evidence:
- quarantine:
- waiver:

Runbooks:
- TEST-FAILURE-TRIAGE.md
- FLAKY-TEST.md
- QUALITY-GATE-WAIVER.md
- RELEASE-CANDIDATE-QUALITY-VALIDATION.md
- FAULT-INJECTION-TESTING.md

Verification:
- mvn test
- mvn verify
- npm lint
- npm typecheck
- npm test
- npm build
- Playwright
- OpenAPI diff

Changed files:
- ...

Deferred:
- full formal verification
- mandatory mutation testing
- large cloud load-test platform
- continuous production chaos engineering
- full browser matrix
- large soak suite on every PR
- production real-money acceptance testing
- commercial test management integration

TODO:
- ...

Blockers:
- ...
```

---

# 456. Final Constraint

QSP Quality Engineering 必须始终遵循：

```text
Formal Requirement / Invariant
→ Risk Classification
→ Deterministic Test
→ Reproducible Environment
→ Test Evidence
→ Quality Gate
→ exact Build Artifact
→ Release Candidate
→ Production Acceptance
```

Q0 external-side-effect路径必须遵循：

```text
normal test
+
duplicate test
+
concurrency test
+
crash/fault test
+
restart/recovery test
```

幂等必须分别验证：

```text
HTTP
Application Command
Background Job
Exchange Order
Fill
```

绝不：

```text
coverage high
→ assume correct
```

绝不：

```text
flaky test
→ retry until green
```

绝不：

```text
failing golden
→ regenerate baseline
```

绝不：

```text
mock passed
→ assume Exchange integration correct
```

绝不：

```text
backup success
→ assume restore works
```

绝不：

```text
deterministic Backtest
→ assume strategy profitable
```

绝不：

```text
QualityGate PASS
→ Enable Live
```

绝不：

```text
QualityGate PASS
→ Promote Champion
```

绝不：

```text
AI
→ waive Q0 safety gate
```

绝不：

```text
Test
→ use production credentials / production DB / real-money Exchange
```

绝不：

```text
Thread.sleep
→ prove concurrency correctness
```

绝不：

```text
missing evidence
→ PASS
```

绝不：

```text
quarantine expired
→ silently extend
```

绝不：

```text
test failure
→ change expected output until green
```

必须始终成立：

```text
Unit Test
= deterministic local rule evidence

Property Test
= invariant evidence over generated inputs

Architecture Test
= automated dependency/boundary enforcement

Integration Test
= real component interaction evidence

Testcontainers Test
= real PostgreSQL/Redis semantics evidence

Contract Test
= stable transport/schema evidence

Determinism Test
= same frozen input → same business result

Concurrency Test
= race safety and no duplicate economic effect

Fault Test
= controlled failure-state behavior evidence

Recovery Test
= restart/reconciliation convergence evidence

E2E Test
= user-visible system workflow evidence

QualityEvidence
= immutable test result bound to exact artifact

QualityGate
= policy evaluation over required evidence

ProductionAcceptance
= separate environment-specific production gate
```

只有当 QSP 能明确回答：

```text
这个关键不变量由哪一个自动化测试证明？
它属于 Q0、Q1、Q2 还是 Q3？
同一个 Backtest跑两次是否真的相同？
未来 Kline变化会不会改变过去 Decision？
两个 BUY同时争最后一份资金会发生什么？
Fill重复两次最终经济结果是否仍然只记一次？
Order submit在“已发送但响应丢失”时测试过吗？
Worker失去Lease后还能不能提交成功结果？
数据库deadlock是否可能导致第二次Exchange调用？
Redis全丢后是否仍能恢复正确事实？
Backup是否真的Restore并核对过Position/Order/Fill？
DR恢复旧备份后隐私删除数据是否会复活？
AI actor是否被所有Human-only production命令拒绝？
OpenAPI breaking change是否会被CI自动阻断？
一个flaky test是谁负责、何时到期、为什么被quarantine？
这个Release Candidate的测试证据是否绑定它自己的artifact digest？
有没有Q0 safety gate被waive？
为什么所有Required Evidence缺失时不是“默认通过”？
```

QSP 才具备生产量化平台所需要的系统化质量工程基础，而不是“代码能编译、页面能打开、测试大部分是绿的”。
