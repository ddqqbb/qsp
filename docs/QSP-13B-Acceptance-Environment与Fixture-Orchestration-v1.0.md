# QSP-13B Acceptance Environment 与 Fixture Orchestration v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Acceptance Environment / Fixture Orchestration / Deterministic Test Topology / Fake External Systems  
> **Primary Areas**: `docker/`, `scripts/acceptance/`, `unx` acceptance support, `unm` system E2E support, CI acceptance jobs  
> **Backend**: Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **Frontend**: Vue 3 / TypeScript / Vite 8 / Playwright  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x  
> **Container Runtime**: Docker Compose / OCI-compatible images  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A` ～ `QSP-12P` 全部正式规格
> - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
> - 特别依赖：
>   - `QSP-03B-Binance行情网关-v1.0.md`
>   - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
>   - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
>   - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
>   - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
>   - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
>   - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
>   - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
>   - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
>   - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
>   - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
>   - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
>   - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`

---

# 1. Objective

`QSP-13A` 已经定义：

```text
Exact Release Candidate
→ Acceptance Environment
→ Deterministic Fixtures
→ System Acceptance Scenarios
→ Evidence
→ SystemAcceptanceGate
```

但如果 Acceptance Environment 本身不可控：

```text
scenario code正确
```

也可能得到错误结论。

典型问题包括：

```text
Acceptance环境偷偷使用本地 Maven build，而不是ReleaseCandidate artifact
FakeExchange状态没有清干净，上一场景Order影响下一场景
PostgreSQL reset后 Redis 仍有旧projection
Fixture seed顺序变化导致ID不同
FakeMarket的Kline时间依赖真实当前时间
测试环境误连 Binance production
测试环境误用 production credential
多个CI job共用同一个 Compose project
Failpoint在一个场景结束后没有关闭
Clock已经advance但Job scheduler仍用真实wall clock
Acceptance API直接insert一个Fill，导致真正Fill处理链没有被验收
为了造OPEN Position直接改Position表，掩盖Trading链问题
Environment reset失败但runner仍开始下一场景
Docker image tag相同但digest已经变化
PostgreSQL schema与ReleaseCandidate不匹配
Fake external service版本变化但AcceptanceEvidence未记录
```

因此 13B 正式建立：

```text
AcceptanceEnvironmentDefinition
→ Exact Artifact Resolution
→ Environment Guard
→ Isolated Namespace
→ Infrastructure Bootstrap
→ Schema Initialization
→ Acceptance Support Services
→ Fixture Catalog
→ Deterministic Seed
→ Environment Self-Check
→ Scenario Execution
→ Reset / Recreate
→ Evidence Fingerprint
→ Teardown
```

核心原则：

> **Acceptance Environment 是 System Acceptance 的测试仪器本身。测试仪器必须被版本化、隔离、可重建、可验证，并且只能帮助构造前置状态和可控外部世界，不能绕过被验收的业务链路。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Acceptance Fixture
≠ Production Seed

Fixture Setup
≠ Business Execution

Fixture State
≠ Acceptance Assertion

Fake Exchange
≠ Exchange Adapter Mock

Fake Exchange
≠ Production Exchange

Fake Market
≠ Historical Dataset

Fake AI Provider
≠ AI Business Authority

Acceptance Clock
≠ ReplayClock

Environment Reset
≠ Database Migration

Environment Reset
≠ Production Restore

Container Restart
≠ Process-Level Bean Recreate

Acceptance Environment
≠ Developer Environment

Acceptance Config
≠ Production Config

Acceptance Secret
≠ Production Secret

Test-Only Endpoint
≠ Public API

Failpoint
≠ Feature Flag

Fault Injection
≠ Production Kill Switch

Fixture Hash
≠ Scenario Hash

Scenario Fixture
≠ Scenario Logic

Direct Fixture Insert
≠ Verified Domain Flow

Precondition Construction
≠ Behavior Under Test

Environment Ready
≠ Scenario PASS

Compose Healthy
≠ Business Ready
```

---

# 3. Core Invariants

必须永久成立：

```text
acceptance environment
must be isolated from production

acceptance environment
must never contain production trading credentials

acceptance environment
must never point to production trading mutation endpoints

acceptance environment
must never point to production database

acceptance environment
must never reuse production Redis

acceptance environment
must use exact ReleaseCandidate application artifacts

acceptance environment
must record exact artifact digests

acceptance environment
must record exact external fake versions

acceptance environment
must record exact PostgreSQL/Redis image digests

acceptance environment
must record exact schema version

each acceptance run
must have unique environment identity

parallel acceptance runs
must not share mutable infrastructure state

fixture catalog
must be versioned

fixture
must be immutable once referenced by a release acceptance run

fixture generation
must be deterministic

fixture generation
must have explicit seed where randomness exists

fixture setup
must be bounded

fixture setup
must verify expected initial state

fixture reset
must clear PostgreSQL/Redis/fake external state consistently

reset failure
must fail the run

fixture loader
must not exist in production profile

failpoint registry
must not exist in production profile

test corruption injector
must not exist in production profile

fake exchange mutation
must never escape acceptance network boundary

test-only clock
must not load in production

test-only identities
must not exist in production principal store

acceptance support endpoints
must be disabled outside acceptance profile

fixture setup
must not bypass the exact behavior being asserted by the scenario

fixture setup
may construct state that is explicitly outside the scenario’s system-under-test boundary

all such bypasses
must be declared in fixture metadata

environment self-check
must run before scenarios

environment fingerprint mismatch
must block acceptance execution

scenario completion
must not imply environment can be reused without reset
```

---

# 4. Scope

本规格定义：

```text
AcceptanceEnvironmentDefinition
AcceptanceEnvironmentInstance
AcceptanceEnvironmentIdentity
AcceptanceEnvironmentFingerprint
AcceptanceArtifactBinding
AcceptanceNetworkPolicy
AcceptanceEnvironmentGuard
AcceptanceBootstrap
AcceptanceSelfCheck
AcceptanceResetPlan
FixtureCatalog
FixtureDefinition
FixtureSeed
FixtureMaterialization
FixtureLoader
FixtureStateHash
FixtureDependency
FixtureComposition
FixtureScope
FixtureSetupMode
FakeExchange
FakeMarketSource
FakeAIProvider
FakeOIDC
FakeNotificationSink
AcceptanceClock
AcceptanceFailpointRegistry
TestCorruptionInjector
AcceptanceIdentityCatalog
ParallelIsolation
EnvironmentSnapshot
Teardown
CI Orchestration
RBAC
Observability
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
production data cloning
production traffic mirroring
production secret copy
full service virtualization platform
generic chaos engineering platform
arbitrary packet fault simulator
Kubernetes acceptance cluster
ephemeral cloud account provisioning
multi-region acceptance topology
full network namespace emulator
arbitrary SQL fixture language
production fixture endpoint
test framework embedded in runtime domain modules
```

---

# 6. Repository Layout

建议新增：

```text
qsp/
├── acceptance/
│   ├── README.md
│   ├── pom.xml                    # optional dedicated acceptance module
│   ├── src/test/java/
│   ├── scenarios/
│   └── fixtures/
├── docker/
│   ├── compose.acceptance.yml
│   └── acceptance/
├── scripts/
│   └── acceptance/
│       ├── bootstrap.sh
│       ├── self-check.sh
│       ├── reset.sh
│       ├── run.sh
│       ├── teardown.sh
│       └── collect-evidence.sh
└── docs/
    └── acceptance/
```

---

# 7. No Production Runtime Dependency

`acceptance/`：

```text
must not be a production dependency of unx
```

---

# 8. Optional Dedicated Maven Module

可以：

```text
qsp-acceptance-tests
```

但必须：

```text
test/verification only
```

不是 deployable service。

---

# 9. Acceptance Environment Definition

```text
AcceptanceEnvironmentDefinition
├── definitionId
├── version
├── topology
├── requiredServices
├── networkPolicy
├── artifactPolicy
├── configProfile
├── clockMode
├── resetPolicy
├── selfCheckPolicy
└── definitionHash
```

---

# 10. Environment Types

继续 13A：

```text
LOCAL_SYSTEM
CI_SYSTEM
STAGING_ACCEPTANCE
DRILL_ENVIRONMENT
```

---

# 11. Environment Identity

```text
AcceptanceEnvironmentIdentity
├── environmentId
├── environmentType
├── runId
├── namespace
├── createdAt
└── identityHash
```

---

# 12. Namespace

至少：

```text
compose project name
database name
Redis namespace/database
fake external tenant
artifact output directory
```

唯一。

---

# 13. Parallel Isolation

两个 run：

```text
must not share
```

以下可变资源：

```text
database
Redis
FakeExchange state
FakeMarket state
FakeAI state
fake notifications
failpoints
clock state
```

---

# 14. Shared Immutable Resources

可以共享：

```text
container image blobs
readonly fixture artifacts
Maven/npm cache
```

---

# 15. Compose Project

推荐：

```text
qsp-acceptance-${runId}
```

---

# 16. Ports

CI并行时避免固定 host port冲突。

优先：

```text
dynamic host port
or internal Docker network
```

---

# 17. Acceptance Network

建议独立：

```text
qsp_acceptance_network
```

每 run namespace化。

---

# 18. Required Services

至少：

```text
qsp-unx
qsp-unm
postgres
redis
fake-exchange
fake-market
fake-ai
fake-oidc
fake-notification
```

---

# 19. Optional Services

```text
artifact-store
mail-capture
metrics stack
```

可按场景启动。

---

# 20. Exact Artifact Binding

```text
AcceptanceArtifactBinding
├── releaseCandidateId
├── backendArtifactDigest
├── frontendArtifactDigest
├── backendImageRef
├── frontendImageRef
├── buildIdentityHash
└── bindingHash
```

---

# 21. No `build:` In Release Acceptance Compose

正式 STAGING_ACCEPTANCE：

```text
must use image:
```

并按 digest。

禁止：

```yaml
build:
  context: ../unx
```

---

# 22. Local Developer Exception

`LOCAL_SYSTEM`可以：

```text
build local
```

但结果：

```text
not production release evidence
```

---

# 23. CI_SYSTEM

CI可：

```text
build candidate once
→ run tests against exact produced image digest
```

---

# 24. STAGING_ACCEPTANCE

必须：

```text
pull immutable ReleaseCandidate digest
```

---

# 25. Artifact Verification

Container启动后：

```text
runtime build metadata
```

必须与：

```text
AcceptanceArtifactBinding
```

一致。

---

# 26. Frontend Verification

前端 bundle/image也必须：

```text
digest-bound
```

不能只验证 backend。

---

# 27. Infrastructure Images

PostgreSQL / Redis / fake services：

```text
version/digest pinned
```

---

# 28. No `latest`

Acceptance Compose：

```text
production-like required services
```

禁止 `:latest`。

---

# 29. Environment Fingerprint

```text
AcceptanceEnvironmentFingerprint
├── environmentIdentityHash
├── environmentDefinitionHash
├── artifactBindingHash
├── backendRuntimeMetadataHash
├── frontendRuntimeMetadataHash
├── postgresImageDigest
├── redisImageDigest
├── fakeExchangeImageDigest
├── fakeMarketImageDigest
├── fakeAiImageDigest
├── fakeOidcImageDigest
├── schemaVersion
├── configSnapshotHash
├── featureFlagSnapshotHash
├── clockMode
├── timezone
├── networkPolicyHash
└── fingerprintHash
```

---

# 30. Environment Guard

```text
AcceptanceEnvironmentGuard
```

在启动早期执行。

---

# 31. Guard Checks

至少：

```text
environmentType != PRODUCTION
DB host not production allowlist
Redis host not production allowlist
Exchange mutation endpoint is fake/testnet-approved
credential profiles are acceptance-only
Live account ID not production account
OIDC issuer acceptance/test only
artifact identity expected
acceptance support explicitly enabled
```

---

# 32. Production Endpoint Registry

必须维护：

```text
known production endpoints / host patterns
```

Guard使用：

```text
deny
```

---

# 33. Fail Closed

无法判断 endpoint：

```text
UNKNOWN
→ startup fail
```

而不是放行。

---

# 34. Credential Environment Marker

Acceptance credential profile：

```text
environment = ACCEPTANCE
```

或 `TESTNET`。

---

# 35. SecretRef Namespace

例如：

```text
secret://acceptance/...
```

禁止：

```text
secret://production/...
```

---

# 36. Environment Guard Cannot Depend Only On Name

不能只检查：

```text
SPRING_PROFILES_ACTIVE=acceptance
```

还要检查：

```text
actual endpoints / credential profile / DB identity
```

---

# 37. DB Identity Guard

建议验证：

```text
database name
server metadata
configured environment marker table
```

---

# 38. Acceptance Environment Marker

可有：

```text
qsp_environment_marker
```

表：

```text
environment_type = ACCEPTANCE
environment_id
created_at
```

---

# 39. Marker Is Additional Guard

不是唯一 guard。

---

# 40. Redis Guard

可设置：

```text
qsp:environment:marker
```

用于 self-check。

---

# 41. Fake Exchange Guard

Fake Exchange返回：

```text
X-QSP-Fake-Exchange: true
```

或 typed health metadata。

---

# 42. Testnet

如果使用第三方 Testnet：

必须配置：

```text
explicit TESTNET mode
```

不能通过 hostname猜测。

---

# 43. Acceptance Bootstrap

顺序：

```text
1. resolve exact artifacts
2. create unique namespace
3. start PostgreSQL
4. start Redis
5. start fake external services
6. run schema migration
7. initialize acceptance marker
8. start backend
9. start frontend
10. run environment self-check
11. materialize base fixture
12. verify initial-state hash
13. mark environment READY
```

---

# 44. Migration

Acceptance使用：

```text
same Flyway migrations
```

不得维护：

```text
acceptance-only schema branch
```

---

# 45. Acceptance Support Tables

如果需要：

```text
must be in acceptance-only auxiliary database/schema
```

或只存在 test harness侧。

优先：

```text
not in production schema
```

---

# 46. Test Fixture Loading

若业务 fixture需写生产 schema：

必须由：

```text
acceptance support component
```

在 acceptance profile启动。

---

# 47. Support Component Production Absence

production build/startup：

```text
fixture loader bean absent
```

---

# 48. Acceptance Self-Check

```text
AcceptanceEnvironmentSelfCheck
├── environmentGuard
├── artifactCheck
├── schemaCheck
├── configCheck
├── fakeServicesCheck
├── clockCheck
├── isolationCheck
├── cleanStateCheck
└── result
```

---

# 49. Self-Check Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 50. Environment READY

只有：

```text
self-check PASS
```

---

# 51. Compose Health Is Insufficient

所有 container `healthy`：

```text
does not imply AcceptanceEnvironment READY
```

---

# 52. Self-Check Must Verify No Existing Business State

Base clean environment应：

```text
no Order
no Fill
no Position
no Job backlog
no stale idempotency records
no active failpoints
```

除非 base fixture明确包含。

---

# 53. Fixture Catalog

```text
FixtureCatalog
├── catalogVersion
├── fixtures
└── catalogHash
```

---

# 54. Fixture Definition

```text
FixtureDefinition
├── fixtureId
├── version
├── fixtureType
├── purpose
├── setupMode
├── dependencies
├── parametersSchema
├── seedPolicy
├── expectedStateDescriptor
├── expectedStateHash
├── forbiddenUses
└── fixtureHash
```

---

# 55. Fixture ID

稳定，例如：

```text
FIXTURE-PORTFOLIO-EMPTY-001
FIXTURE-PORTFOLIO-OPEN-POSITION-001
FIXTURE-ORDER-UNKNOWN-001
FIXTURE-MARKET-GAP-001
FIXTURE-RISK-DAILY-LIMIT-001
FIXTURE-RESEARCH-CANDIDATE-001
FIXTURE-DR-BACKUP-001
```

---

# 56. Fixture Version

内容改变：

```text
new version
```

---

# 57. Fixture Immutability

被正式 acceptance run引用后：

```text
immutable
```

---

# 58. Setup Mode

```text
DIRECT_AUTHORITY_SEED
DOMAIN_API_SEED
EXTERNAL_FAKE_SEED
COMPOSED
```

---

# 59. DIRECT_AUTHORITY_SEED

只允许用于：

```text
construct precondition outside scenario-under-test
```

---

# 60. Example Allowed

如果场景要测试：

```text
SELL path
```

可直接构造一个合法：

```text
OPEN Position
```

前提：

```text
fixture明确声明 BUY chain out-of-scope
```

---

# 61. Example Forbidden

如果场景要测试：

```text
BUY → Fill → Position
```

不能：

```text
直接insert Position
```

然后声称 BUY链 PASS。

---

# 62. DOMAIN_API_SEED

通过：

```text
正式应用用例
```

构造前置状态。

更慢但更接近真实。

---

# 63. EXTERNAL_FAKE_SEED

设置：

```text
FakeExchange balances/orders/fills
FakeMarket sequence
FakeAI responses
```

---

# 64. COMPOSED

组合多个 fixture。

---

# 65. Fixture Dependency

```text
FixtureDependency
├── fixtureId
├── minimumVersion
└── dependencyHash
```

---

# 66. No Circular Fixture Dependency

---

# 67. Fixture Composition

固定顺序：

```text
topological sort
```

---

# 68. Fixture Parameter Schema

参数必须 typed：

```text
BigDecimal
symbol
Instant
enum
count
```

禁止 free-form raw SQL。

---

# 69. Fixture Seed

```text
FixtureSeed
├── seedValue
├── seedAlgorithm
└── seedHash
```

---

# 70. Randomness

所有随机：

```text
must derive from explicit seed
```

---

# 71. No `Math.random()` In Fixture Generation

---

# 72. Time In Fixture

所有时间：

```text
explicit Instant
or derived from AcceptanceClock
```

---

# 73. No `Instant.now()` In Fixture

---

# 74. Stable IDs

Fixture生成 domain IDs：

优先：

```text
deterministic UUID from fixture namespace
```

或 stable sequence reset。

---

# 75. UUID Strategy

建议：

```text
UUID.nameUUIDFromBytes(fixtureId + version + logicalKey)
```

或正式 deterministic UUID utility。

---

# 76. Avoid DB Sequence Dependency

否则并行/重试可能导致 hash漂移。

---

# 77. Fixture State Descriptor

```text
FixtureExpectedStateDescriptor
├── expectedOrders
├── expectedFills
├── expectedPositions
├── expectedPortfolio
├── expectedReservations
├── expectedRiskState
├── expectedJobs
├── expectedExternalState
└── descriptorHash
```

---

# 78. Initial State Hash

materialize完成后：

```text
canonical authoritative-state projection
→ SHA-256
```

---

# 79. Hash Input

只包含：

```text
fixture-governed deterministic facts
```

不包含：

```text
generatedAt
DB physical IDs if nondeterministic
container start time
```

---

# 80. Hash Mismatch

```text
fixture setup FAIL
```

Scenario不启动。

---

# 81. Fixture Loader

建议：

```java
public interface AcceptanceFixtureLoader {
    FixtureMaterializationResult materialize(
        FixtureDefinition fixture,
        AcceptanceFixtureContext context
    );
}
```

---

# 82. Fixture Context

```text
environmentId
clock
seed
test data access
fake external clients
scenario boundary metadata
```

---

# 83. Loader Must Be Test-Only

---

# 84. No Generic SQL Fixture Loader

禁止：

```text
fixture.sql arbitrary execution
```

作为长期主机制。

---

# 85. Controlled SQL

少量 schema-level seed可使用：

```text
versioned fixed SQL resource
```

但必须：

```text
code-reviewed
hash-bound
not parameterized raw SQL
```

---

# 86. Preferred Fixture API

对 business facts：

```text
typed fixture builders
```

优于 raw SQL。

---

# 87. Fixture Builders

例如：

```text
OrderFixtureBuilder
FillFixtureBuilder
PositionFixtureBuilder
PortfolioFixtureBuilder
RiskFixtureBuilder
```

---

# 88. Builders Must Enforce Domain Validity

默认不能创建：

```text
impossible state
```

---

# 89. Corruption Fixture

故意非法状态：

必须使用独立：

```text
TestCorruptionInjector
```

---

# 90. Why Separate

避免正常 fixture builder：

```text
accidentally produce invalid business state
```

---

# 91. TestCorruptionInjector

正式只支持：

```text
named corruption cases
```

例如：

```text
POSITION_REMAINING_QTY_MISMATCH
MISSING_AUDIT_RECORD
CONFIG_REVISION_DRIFT
REDIS_PROJECTION_STALE
```

---

# 92. No Arbitrary Corruption SQL

---

# 93. Corruption Injection Audit

Acceptance run记录：

```text
what corruption
when
scope
```

---

# 94. Fake Exchange

FakeExchange必须表现为：

```text
stateful external authority
```

不是简单 mock method。

---

# 95. Fake Exchange State Model

至少：

```text
accounts
balances
lockedBalances
orders
fills
openOrders
clientOrderId index
exchangeOrderId index
privateEventLog
serverTime
rateLimits
```

---

# 96. Exchange Order States

至少支持：

```text
NEW
PARTIALLY_FILLED
FILLED
CANCELED
REJECTED
EXPIRED
```

映射到真实 adapter语义。

---

# 97. Fake Exchange Submit

必须支持：

```text
deterministic accept/reject
exchangeOrderId generation
clientOrderId uniqueness
partial fills
immediate fills
delayed fills
```

---

# 98. Fake Exchange Timeout Modes

正式：

```text
TIMEOUT_BEFORE_ACCEPT
TIMEOUT_AFTER_ACCEPT
TIMEOUT_AFTER_FILL
```

---

# 99. TIMEOUT_BEFORE_ACCEPT

Exchange authoritative state：

```text
no order
```

---

# 100. TIMEOUT_AFTER_ACCEPT

Exchange authoritative state：

```text
order exists
```

QSP response：

```text
ambiguous
```

用于 UNKNOWN。

---

# 101. TIMEOUT_AFTER_FILL

order/fill已存在，

QSP未获 response。

---

# 102. Fake Exchange Duplicate Events

支持：

```text
same private event repeated
```

---

# 103. Out-Of-Order Events

支持：

```text
fill event before order update
older order update after newer update
```

---

# 104. Event Identity

必须 stable。

---

# 105. Fake Exchange Query

至少：

```text
query by clientOrderId
query by exchangeOrderId
list open orders
list fills
account balances
server time
```

---

# 106. Cancel Semantics

支持：

```text
cancel before fill
cancel after partial fill
cancel-fill race
already terminal
timeout before/after cancel accept
```

---

# 107. Exchange Rule Metadata

FakeExchange支持：

```text
tickSize
stepSize
minQty
minNotional
```

用于 execution normalization。

---

# 108. Fake Fee Model

支持：

```text
fee asset
fee rate
exact fee
```

Live-like场景应由 FakeExchange返回：

```text
actual Fill fee
```

---

# 109. Fake Balance Model

必须区分：

```text
free
locked
```

---

# 110. External Manual Activity

FakeExchange支持注入：

```text
manual order
manual fill
deposit
withdraw-like balance mutation only if scenario needs
```

但 acceptance默认禁止 withdrawal behavior。

---

# 111. FakeExchange Control API

只在 acceptance network：

```text
/reset
/seed
/faults
/events
/state
```

---

# 112. Control API Auth

使用：

```text
acceptance harness token
```

并仅内部网络可达。

---

# 113. Fake Exchange Is Not Public QSP API

---

# 114. Fake Market

FakeMarketSource必须支持：

```text
WebSocket-like realtime stream
REST history
gap detection support
duplicate bars
out-of-order bars
reconnect
delayed close
open/in-progress candle
closed candle
```

---

# 115. Market Fixture

```text
MarketSequenceFixture
├── symbol
├── interval
├── bars
├── deliverySchedule
├── restHistory
├── websocketEvents
├── gapPlan
└── fixtureHash
```

---

# 116. Closed Kline Truth

每 bar：

```text
openTime
closeTime
OHLCV
taker buy volume if applicable
closed flag
```

固定。

---

# 117. Delivery Time

与 event time分离：

```text
deliverAt acceptance clock
```

---

# 118. Late Delivery

可模拟：

```text
closeTime = T0
deliverAt = T0 + 20s
```

---

# 119. Future Event

可模拟 clock/future timestamp错误。

---

# 120. Market Reset

必须清：

```text
WS cursor
REST cursor
pending events
connection state
faults
```

---

# 121. Market Reconnect

支持：

```text
disconnect
buffer/drop according scenario
reconnect
```

---

# 122. Fake AI Provider

状态模型：

```text
request log
response script
latency
rate limit
schema-invalid response
timeout
```

---

# 123. AI Response Fixture

```text
AIResponseFixture
├── providerModel
├── matchCriteria
├── responseType
├── structuredPayload
├── latency
├── failures
└── fixtureHash
```

---

# 124. No Random LLM In Acceptance

System acceptance：

```text
must not depend on nondeterministic external LLM response
```

---

# 125. Optional Real AI Contract Test

可单独：

```text
external non-blocking integration
```

但不用于 deterministic core acceptance。

---

# 126. Fake AI Secret Boundary

仍验证：

```text
no SecretMaterial in prompt
```

---

# 127. Fake OIDC

支持：

```text
issuer
subject
roles/claims
active/disabled users
token expiry
```

---

# 128. Test Principals

至少：

```text
ACCEPTANCE_VIEWER
ACCEPTANCE_RESEARCHER
ACCEPTANCE_TRADING_OPERATOR
ACCEPTANCE_LIVE_ADMIN
ACCEPTANCE_AUDITOR
ACCEPTANCE_SYSTEM
ACCEPTANCE_AUTOMATION
ACCEPTANCE_AI_SESSION
ACCEPTANCE_DISABLED
```

---

# 129. Stable Subject

issuer + subject固定。

---

# 130. No Production Email/Identity

使用 synthetic identity。

---

# 131. Token Generation

test-only issuer签发。

---

# 132. Fake Notification Sink

记录：

```text
alert
incident notification
launch notification
```

---

# 133. Notification Assertions

可查询：

```text
received messages
```

---

# 134. No Real Email/SMS/Slack By Default

---

# 135. Acceptance Clock

需同时支持：

```text
QspClock wall time
Monotonic test timing separate
```

---

# 136. Clock Modes

```text
FIXED
CONTROLLABLE
SYSTEM_UTC
```

---

# 137. Default

System scenarios优先：

```text
CONTROLLABLE
```

---

# 138. Controllable Clock

```text
advance(Duration)
set(Instant) # only fixture/harness
```

---

# 139. Business API Cannot Set Clock

Control只存在：

```text
acceptance support channel
```

---

# 140. Scheduler Integration

AcceptanceClock advance后：

需要能触发：

```text
due scheduler/job evaluation
```

---

# 141. No Real Sleep For Business Time

---

# 142. Real Wait Still Needed For Async Processing

但：

```text
short bounded wait
```

使用 monotonic test timer。

---

# 143. ReplayClock Remains Separate

Backtest：

```text
ReplayClock
```

System acceptance wall clock：

```text
AcceptanceClock
```

不能混为一个。

---

# 144. Failpoint Registry

```text
AcceptanceFailpointRegistry
├── failpointId
├── enabled
├── triggerMode
├── maxTriggers
├── parameters
└── stateHash
```

---

# 145. Trigger Mode

```text
ONCE
N_TIMES
ALWAYS_UNTIL_DISABLED
```

---

# 146. Default

所有 failpoint：

```text
disabled
```

---

# 147. Required Failpoints

复用 13A，至少：

```text
AFTER_ORDER_PERSIST
AFTER_SUBMITTING_COMMIT
AFTER_FAKE_EXCHANGE_ACCEPT_BEFORE_RESULT_PERSIST
AFTER_FILL_PERSIST
AFTER_POSITION_UPDATE
AFTER_GUARD_ARM
AFTER_LIVE_ENABLE_BEFORE_RESPONSE
```

---

# 148. Failpoint Placement

必须放在：

```text
真实 transaction / side-effect boundary
```

而不是无意义方法入口。

---

# 149. Failpoint Activation

通过：

```text
acceptance harness control plane
```

---

# 150. No Dynamic Production Bean

production profile：

```text
no registry
no failpoint endpoints
```

---

# 151. Failpoint State Reset

每 scenario后：

```text
all disabled
```

---

# 152. Failpoint Leakage

Reset检查发现仍 enabled：

```text
FAIL
```

---

# 153. Fixture Lifecycle

正式：

```text
DEFINED
MATERIALIZING
READY
IN_USE
DIRTY
RESETTING
CLEARED
FAILED
```

---

# 154. DIRTY

scenario开始后：

环境：

```text
DIRTY
```

不能直接开始下一独立 scenario。

---

# 155. Scenario End

默认：

```text
reset
```

---

# 156. Fast Reset

可：

```text
truncate/reseed
```

前提：

```text
proven equivalent to full recreate
```

---

# 157. Full Recreate

正式 Release Acceptance推荐：

```text
recreate database + Redis + fake state
```

至少 scenario group之间。

---

# 158. Reset Plan

```text
AcceptanceResetPlan
├── resetMode
├── postgresActions
├── redisActions
├── fakeServiceActions
├── clockReset
├── failpointReset
├── identityReset
├── verification
└── resetHash
```

---

# 159. Reset Modes

```text
FAST_RESET
FULL_RECREATE
```

---

# 160. FAST_RESET

适合：

```text
developer/CI subset
```

---

# 161. FULL_RECREATE

适合：

```text
staging full catalog
critical DR/failure groups
```

---

# 162. Reset Verification

必须：

```text
self-check clean state
```

---

# 163. PostgreSQL Reset

可选：

```text
drop/recreate DB
or controlled truncate in FK-safe order
```

---

# 164. Preferred Formal Acceptance

```text
drop/recreate isolated DB
→ Flyway migrate
```

最可靠。

---

# 165. Redis Reset

```text
flush isolated namespace/database
```

---

# 166. Fake Services Reset

每个必须提供：

```text
resetAndVerify()
```

---

# 167. Clock Reset

恢复：

```text
fixture base Instant
```

---

# 168. Identity Reset

FakeOIDC回默认 claims。

---

# 169. Job Reset

确认：

```text
no RUNNING lease
no pending work
```

除 fixture明确要求。

---

# 170. Audit Reset

全新 DB自然清除。

Fast reset时：

```text
must reset test audit state
```

---

# 171. Idempotency Reset

必须清 acceptance scenario previous keys。

---

# 172. Environment Snapshot

调试失败时可生成：

```text
AcceptanceEnvironmentSnapshot
├── runId
├── scenarioId
├── DB dump ref nullable
├── Redis dump ref nullable
├── fakeExchangeStateRef
├── fakeMarketStateRef
├── logsRef
├── configRef
├── clockState
└── snapshotHash
```

---

# 173. Snapshot Is Debug Evidence

不是下个 scenario fixture。

---

# 174. No Snapshot Reuse As Formal Fixture

除非：

```text
converted into versioned FixtureDefinition
```

---

# 175. Snapshot Secret Safety

必须先：

```text
redact/scan
```

---

# 176. Fixture Provenance

```text
FixtureMaterializationResult
├── fixtureId
├── fixtureVersion
├── fixtureHash
├── seedHash
├── environmentId
├── setupMode
├── materializedEntities
├── initialStateHash
├── startedAt
├── completedAt
└── resultHash
```

---

# 177. Fixture Setup Audit

Acceptance evidence记录。

---

# 178. Direct Seed Declaration

如果：

```text
DIRECT_AUTHORITY_SEED
```

必须列：

```text
tables/entities seeded
behavior intentionally bypassed
reason
```

---

# 179. Scenario Boundary Metadata

例如：

```text
Scenario tests SELL path.
BUY/entry path is intentionally out-of-scope and seeded.
```

---

# 180. Reviewer Must See Bypass

报告不能隐藏。

---

# 181. Fixture Safety Levels

建议：

```text
SAFE_DOMAIN
SAFE_EXTERNAL
LOW_LEVEL_AUTHORITY
CORRUPTION_ONLY
```

---

# 182. LOW_LEVEL_AUTHORITY

只能：

```text
acceptance harness
```

---

# 183. CORRUPTION_ONLY

只在：

```text
integrity/failure scenarios
```

---

# 184. Production Artifact Check

CI必须扫描：

```text
AcceptanceFixtureLoader
AcceptanceFailpointRegistry
TestCorruptionInjector
FakeExchangeControlClient
```

不进入 production image/runtime classpath。

---

# 185. Compile Boundary

推荐：

```text
acceptance module depends on unx public/test support
unx production does not depend on acceptance module
```

---

# 186. Test Support Jar

如需要共享 DTO：

可建立：

```text
unx-test-support
```

但不得包含 production authority bypass。

---

# 187. Better Option

优先：

```text
acceptance harness external API
+
testcontainers/docker
```

减少生产代码污染。

---

# 188. Acceptance Control Plane

如果需要 backend内部 failpoint/clock control：

只绑定：

```text
loopback/internal acceptance network
```

---

# 189. Control Plane Authentication

专用：

```text
AcceptanceHarnessCredential
```

---

# 190. Not Browser Accessible

---

# 191. No CORS

Acceptance control plane：

```text
no browser CORS exposure
```

---

# 192. No Public Route Prefix

不要混在：

```text
/api/v1
```

正式 API。

可：

```text
/internal/acceptance
```

且仅 acceptance profile。

---

# 193. Internal Acceptance API Examples

```text
POST /internal/acceptance/clock/advance
POST /internal/acceptance/failpoints/{id}/enable
POST /internal/acceptance/failpoints/reset
GET  /internal/acceptance/runtime
```

---

# 194. Fixture Seeding Via Internal Endpoint

谨慎。

大量 DB fixture：

优先 harness直接控制 isolated DB/test support，

避免 production app暴露万能seed endpoint。

---

# 195. Acceptance Runtime Metadata

`GET /internal/acceptance/runtime`至少：

```text
environmentId
buildIdentityHash
artifactDigest
profile
configHash
schemaVersion
clockMode
fake adapter flags
```

---

# 196. Self-Check Reads Runtime Metadata

---

# 197. Fake Exchange Control Isolation

QSP backend只访问：

```text
normal exchange-like API
```

Acceptance harness访问：

```text
control API
```

---

# 198. Critical Separation

QSP production adapter代码：

```text
must not know fake control endpoints
```

---

# 199. FakeMarket Separation

同理：

QSP只看到：

```text
market WS/REST-like interface
```

Harness控制：

```text
delivery/faults
```

---

# 200. CI Orchestration

推荐：

```text
resolve candidate
→ create runId
→ render compose env
→ start infra/fakes
→ migrate
→ start app
→ self-check
→ run scenario group
→ collect evidence
→ reset/recreate
→ next group
→ gate
→ teardown
```

---

# 201. Rendered Compose

必须归档：

```text
effective compose manifest
```

去 secret后 hash。

---

# 202. Environment Variable Manifest

记录：

```text
safe non-secret variables
```

和：

```text
secret refs only
```

---

# 203. No Secret Value In CI Artifact

---

# 204. CI Cleanup

无论 PASS/FAIL：

```text
finally teardown
```

---

# 205. Cleanup Failure

标：

```text
environment cleanup warning/failure
```

并确保不会污染下个 run。

---

# 206. Orphan Environment Reaper

CI可有：

```text
bounded cleanup job
```

按：

```text
environment marker + TTL
```

删除旧 acceptance resources。

---

# 207. Reaper Must Be Scoped

不能删：

```text
production resources
developer resources outside acceptance namespace
```

---

# 208. Reaper Guard

只操作：

```text
environment_type = ACCEPTANCE
```

且 name前缀/metadata匹配。

---

# 209. Acceptance Resource TTL

可配置。

---

# 210. Long DR Drill

单独 TTL。

---

# 211. Parallel Scenario Execution

只有以下同时满足才可并行：

```text
different environment namespace
no shared fake state
no shared DB
no shared Redis
isolated ports/network
```

---

# 212. Scenario-Level Parallelism In One Environment

V1默认：

```text
disabled
```

---

# 213. Why

防止：

```text
timing/fault/fixture interference
```

---

# 214. Group-Level Parallelism

通过：

```text
multiple isolated environments
```

实现。

---

# 215. Resource Limits

每 environment必须：

```text
CPU limit
memory limit
DB connections
worker concurrency
```

明确。

---

# 216. Acceptance Env Performance

不用于 precise performance baseline，

但资源不能低到：

```text
制造虚假功能失败
```

---

# 217. Resource Fingerprint

纳入：

```text
environment metadata
```

---

# 218. Docker Network Faults

V1不要求通用网络模拟器。

Fake services自己支持：

```text
disconnect
timeout
latency
```

---

# 219. Backend Crash

由 harness：

```text
docker stop/kill
```

---

# 220. DB Outage

可：

```text
pause/stop isolated PostgreSQL
```

---

# 221. Redis Outage

stop isolated Redis。

---

# 222. No Production-Like Host Kill API

---

# 223. Fixture Example — Empty Portfolio

```text
FIXTURE-PORTFOLIO-EMPTY-001
```

预置：

```text
initialCapital = configured amount
available = initialCapital
frozen = 0
positionCapital = 0
realizedPnL = 0
no Position
```

---

# 224. Fixture Example — Open Position

```text
FIXTURE-PORTFOLIO-OPEN-POSITION-001
```

必须包含：

```text
originating StrategyVersion
entry Order
entry Fill
Position
Portfolio cost basis
fee
risk counter
```

而不是只有 Position row。

---

# 225. Why Complete Lineage

否则 SELL path可能在真实系统中：

```text
因为缺entry lineage而失败
```

fixture却掩盖问题。

---

# 226. Fixture Example — UNKNOWN Order

必须包含：

```text
TradingIntent
RiskAdmission
ExecutionRequest
local Order UNKNOWN
clientOrderId
capital reservation
risk reservation
FakeExchange authoritative state
```

---

# 227. UNKNOWN Variants

至少：

```text
ACCEPTED_NO_FILL
ACCEPTED_FILLED
NOT_ACCEPTED
```

---

# 228. Fixture Example — Partial Fill

包含：

```text
Order PARTIALLY_FILLED
Fill list
remaining quantity
reservation partial consumption
Portfolio
```

---

# 229. Fixture Example — Deep Hold

包含：

```text
OPEN/DEEP_HOLD Position
entry basis
current market lower price
no forced exit state
```

---

# 230. Fixture Example — Promotion Candidate

包含：

```text
Strategy
DRAFT/CANDIDATE StrategyVersion
Backtest evidence
WalkForward evidence
Shadow evidence
PromotionRequest
```

按 scenario boundary选择。

---

# 231. Fixture Example — DR Backup State

包含：

```text
closed and open positions
orders/fills
audit
retention tombstone
config/release refs
```

---

# 232. Fixture Validation

每 fixture必须有：

```text
FixtureValidator
```

---

# 233. Validator

验证：

```text
domain references
economic invariants
expected state hash
fake external alignment
```

---

# 234. Corruption Fixture Exception

故意坏状态：

validator确认：

```text
expected specific invariant broken
and no unrelated corruption
```

---

# 235. Fixture Catalog Tests

至少：

```text
all dependencies resolvable
no cycles
all hashes valid
no duplicate IDs/version
all required params typed
all low-level fixtures declare bypass
corruption fixtures declare expected broken rule
```

---

# 236. Acceptance Identity Catalog

```text
AcceptanceIdentityCatalog
├── principals
├── roleMappings
└── catalogHash
```

---

# 237. Identity Reset

每 scenario：

```text
roles back to default
disabled state reset
```

---

# 238. Role Mutation Scenario

场景结束后不得泄漏。

---

# 239. Config Fixture

配置变化通过：

```text
12G governed test flow
```

如果 scenario测试 Config Governance。

---

# 240. Direct Config Seed

仅可用于：

```text
precondition outside tested config flow
```

并记录 bypass。

---

# 241. Risk Policy Fixture

类似：

如果 scenario测试 RiskPolicy activation：

```text
must go through domain governance
```

否则可 seed active approved policy作为 precondition。

---

# 242. Champion Fixture

如果 scenario测试 Promotion：

不能直接：

```text
set Champion
```

如果测试 trading chain：

可以 seed已批准 Champion。

---

# 243. Live Control Fixture

如果 scenario测试 Go-Live：

不能直接 seed：

```text
Live ENABLED
```

必须走 12P/10D flow。

其他 recovery scenario如需以 Live enabled开始：

可使用专门 fixture，但必须说明：

```text
Go-Live flow out-of-scope
```

---

# 244. Guard Fixture

同理。

---

# 245. Scheduler Fixture

可 seed：

```text
job definitions
```

但：

```text
JobRun
```

若是测试 scheduler行为，必须由实际 trigger生成。

---

# 246. API Idempotency Fixture

如测试 replay/restart：

可先通过正式 API创建记录，

而不是直接insert，

除非 scenario boundary明确。

---

# 247. Evidence From Fixture Setup

Acceptance report应清楚分：

```text
Fixture-created facts
Scenario-created facts
Recovered/imported facts
```

---

# 248. Provenance Tag

测试数据可有：

```text
acceptanceRunId / fixtureRef
```

仅 acceptance环境。

---

# 249. No Production Column Pollution

如果不想在业务表加 acceptance字段：

通过：

```text
external fixture manifest
```

维护对应 IDs。

---

# 250. Preferred

不修改生产 schema仅为 acceptance provenance。

---

# 251. Snapshot/Restore For Speed

可以对：

```text
known clean migrated base DB
```

做 acceptance-only template snapshot，

用于快速环境创建。

---

# 252. Template Snapshot Rules

必须绑定：

```text
schema version
artifact-compatible migration set
base fixture hash
```

---

# 253. Template Snapshot Invalidated By Migration

任何 schema change：

```text
rebuild template
```

---

# 254. Never Use Production Backup As Acceptance Template

---

# 255. Postgres Template Database

可用于本地/CI优化，

但 staging full acceptance推荐完整 migration以验证：

```text
Flyway from empty
```

至少一组场景必须。

---

# 256. Migration Acceptance

必须有环境启动模式：

```text
EMPTY_DB_MIGRATE
```

---

# 257. Existing Schema Upgrade

13A deployment scenario另测：

```text
upgrade from supported previous schema
```

---

# 258. Environment Self-Check Detail

至少：

```text
artifact digest exact
schema version exact
Flyway validate PASS
config snapshot expected
feature flags expected
DB marker acceptance
Redis marker acceptance
FakeExchange control reachable
FakeExchange normal API reachable
FakeMarket reachable
FakeAI reachable
FakeOIDC reachable
test notification sink reachable
QspClock mode expected
no failpoints
no business rows unless base fixture
no pending jobs
no active incidents
Live disabled by default
Guard disarmed by default
```

---

# 259. Default Acceptance Initial State

正式：

```text
Live DISABLED
Guard DISARMED
no restrictions
no open orders
no positions
```

除 fixture另有声明。

---

# 260. Self-Check Artifact Drift

FAIL。

---

# 261. Self-Check External Fake Version Drift

如果 catalog要求 exact：

```text
FAIL
```

---

# 262. Fake API Contract Version

每 fake service提供：

```text
contractVersion
```

---

# 263. QSP Adapter Contract Compatibility

Acceptance环境 self-check验证：

```text
supported fake contract version
```

---

# 264. Fake Exchange Should Mimic Protocol, Not Internal DTO

尽量走：

```text
HTTP/WebSocket contract similar to actual exchange adapter boundary
```

而不是直接Java method注入。

---

# 265. Adapter Must Still Be Tested

否则：

```text
FakeExchange acceptance
```

无法验证真实 adapter serialization/state mapping。

---

# 266. Provider-Neutral Alternative

如果 FakeExchange实现统一 gateway协议而不是 Binance HTTP：

那只能证明：

```text
ExecutionGateway integration
```

不能替代 Binance adapter contract test。

因此建议：

```text
core FakeExchange
+
optional Binance-protocol fake facade
```

---

# 267. V1 Minimum

至少：

```text
Fake Binance-compatible REST/WS endpoints
```

覆盖 03B/10C所需接口子集。

---

# 268. Fake Market Binance Compatibility

同理。

---

# 269. Fake Server Time

支持：

```text
offset
jump
latency
```

---

# 270. Signed Request Validation

Fake Binance private API可验证：

```text
timestamp
recvWindow
signature structure where test secret configured
```

---

# 271. Test Secret

synthetic fixed secret。

---

# 272. Signature Does Not Use Production Secret

---

# 273. Fake Rate Limits

支持：

```text
request weight
429
retry-after
```

---

# 274. Rate Limit Reset

由 AcceptanceClock或explicit control。

---

# 275. Environment Reset Must Reset Rate Limit Counters

---

# 276. Fake Network Latency

接受：

```text
fixed/seeded distribution
```

---

# 277. No Unseeded Random Latency

---

# 278. Fake Dependency Failure

支持：

```text
503
connection reset
timeout
malformed payload
```

---

# 279. Malformed Payload

用于：

```text
adapter robustness
```

但场景需明确。

---

# 280. Fake OIDC Clock

token expiry基于：

```text
AcceptanceClock-compatible test issuer
```

---

# 281. Cross-Service Clock Alignment

所有 fake服务如使用业务时间：

优先共享：

```text
AcceptanceClock control
```

或独立但由 harness显式同步。

---

# 282. No Implicit Host Clock Dependency

---

# 283. Acceptance Clock Control Fan-Out

```text
Harness
→ QSP clock
→ FakeExchange server clock
→ FakeOIDC clock
```

根据 scenario同步。

---

# 284. Intentional Clock Skew

场景可让：

```text
FakeExchange clock != QSP clock
```

显式配置。

---

# 285. Acceptance Logging

所有服务日志带：

```text
environmentId
runId
```

---

# 286. Scenario Correlation

QSP业务 request/event带：

```text
correlationId
```

Fake services日志也记录。

---

# 287. Log Retention

PASS run可短，

FAIL run可延长。

---

# 288. Evidence Collection

每 scenario结束收集：

```text
runtime metadata
fixture materialization
business snapshots
fake state
selected logs
alerts
screenshots if relevant
```

---

# 289. No Full Secretful Environment Dump

---

# 290. Environment Manifest

```text
AcceptanceEnvironmentManifest
├── identity
├── definitionHash
├── artifactBinding
├── infrastructureDigests
├── fakeVersions
├── configHash
├── schemaVersion
├── clockMode
├── resourceLimits
├── networkPolicyHash
├── createdAt
└── manifestHash
```

---

# 291. Manifest Must Be In EvidencePack

---

# 292. Resource Limits

至少：

```text
backend CPU/memory
frontend resources if containerized
Postgres CPU/memory
Redis memory
fake service limits
```

---

# 293. DB Connection Limits

明确。

---

# 294. Acceptance Environment Capacity

足以支持 scenario，

但不作为 12L performance baseline。

---

# 295. Fixture Orchestration Service

不建议新 deployable service。

优先：

```text
acceptance harness library
```

---

# 296. Why

避免测试基础设施变成额外生产系统。

---

# 297. Fixture APIs

仅 harness侧：

```text
materialize
validate
reset
describe
```

---

# 298. Environment APIs

仅 harness侧：

```text
bootstrap
selfCheck
snapshot
reset
teardown
```

---

# 299. Internal Acceptance Control

仅用于：

```text
clock/failpoint/runtime metadata
```

---

# 300. RBAC

生产 RBAC一般不直接治理 acceptance harness。

但治理页面/结果可增加：

```text
ACCEPTANCE_ENVIRONMENT_READ
ACCEPTANCE_ENVIRONMENT_MANAGE
FIXTURE_CATALOG_READ
```

---

# 301. Human-Only

STAGING_ACCEPTANCE环境的：

```text
manual destructive reset
```

可要求 Human/CI service account明确权限。

---

# 302. SYSTEM_ACCEPTANCE_RUNNER

允许：

```text
bootstrap
reset
fixture materialize
fault inject
teardown
```

仅 acceptance environment。

---

# 303. Hard Actor Ceiling

该 actor在 production environment：

```text
zero permission
```

---

# 304. AI Boundary

AI可：

```text
suggest fixture
suggest fault scenario
summarize environment failure
```

不能：

```text
create production fixture endpoint
use production secret
change environment guard
disable production detection
```

---

# 305. Observability Metrics

建议：

```text
qsp_acceptance_environment_total{type,status}
qsp_acceptance_environment_bootstrap_seconds{type}
qsp_acceptance_reset_total{mode,result}
qsp_acceptance_fixture_materialization_total{type,result}
qsp_acceptance_fixture_hash_mismatch_total{type}
qsp_acceptance_failpoint_trigger_total{group}
qsp_acceptance_environment_guard_total{result}
```

---

# 306. No RunId Metric Label

---

# 307. Alerts

Acceptance CI：

```text
ACCEPTANCE_ENVIRONMENT_GUARD_FAILED
ACCEPTANCE_PRODUCTION_ENDPOINT_DETECTED
ACCEPTANCE_FIXTURE_HASH_MISMATCH
ACCEPTANCE_RESET_FAILED
ACCEPTANCE_FAKE_SERVICE_DRIFT
ACCEPTANCE_ARTIFACT_BINDING_MISMATCH
ACCEPTANCE_ORPHAN_ENVIRONMENT
```

---

# 308. Production On-Call Separation

这些通常发：

```text
release/CI channel
```

---

# 309. Persistence

QSP production DB不需要保存 fixture明细。

13A metadata可引用：

```text
environmentManifestHash
fixtureHash
```

---

# 310. Optional Acceptance Metadata Store

可放：

```text
CI artifacts
```

---

# 311. No Acceptance State In Production Database

---

# 312. Environment Teardown

正式：

```text
stop containers
remove isolated volumes
remove isolated networks
delete temp secrets
delete harness tokens
archive selected evidence
```

---

# 313. Teardown Must Verify

```text
no remaining container/volume/network
```

在 CI namespace。

---

# 314. Failure To Teardown

不改变 scenario product result，

但：

```text
environment hygiene FAIL/WARNING
```

---

# 315. Orphan Reaper

独立安全清理。

---

# 316. Evidence Before Teardown

必须先：

```text
collect failure evidence
```

---

# 317. Teardown Should Not Delete Evidence

---

# 318. Local Developer Workflow

建议：

```text
./scripts/acceptance/bootstrap.sh
./scripts/acceptance/run.sh E2E-LIVE-BUY-001
./scripts/acceptance/reset.sh
./scripts/acceptance/teardown.sh
```

---

# 319. Local Workflow Warning

local result：

```text
not formal release evidence
```

---

# 320. CI Workflow

```text
candidate artifact
→ ephemeral acceptance env
→ selected/full catalog
→ evidence upload
→ teardown
```

---

# 321. Full Staging Workflow

```text
exact released candidate
→ full catalog
→ full recreate between critical groups
→ SystemAcceptanceGate
```

---

# 322. Environment Caching

可缓存：

```text
images
dependencies
fixture artifacts
```

不能缓存：

```text
mutable business state
```

跨正式 runs。

---

# 323. DB Template Cache

仅在：

```text
schemaHash + fixtureHash exact
```

一致。

---

# 324. Redis State Never Cached Across Runs

---

# 325. Fake Service State Never Cached Across Runs

---

# 326. Fixture Artifact Storage

大 Market sequences可存：

```text
immutable fixture artifact
```

带：

```text
SHA-256
```

---

# 327. Fixture Artifact Types

例如：

```text
JSONL
CSV
binary compressed fixture
```

优先：

```text
canonical JSON/JSONL
```

---

# 328. Market Fixture Precision

Decimal/time不得通过：

```text
floating-point parse drift
```

---

# 329. Financial Values

fixture格式：

```text
decimal string
```

---

# 330. Time Values

ISO-8601 UTC。

---

# 331. Fixture Canonicalization

定义：

```text
field ordering
decimal normalization
UTC timestamps
stable collections
```

用于 hash。

---

# 332. No Locale-Dependent Serialization

---

# 333. Fixture Validation In CI

每次 fixture PR：

```text
catalog validation
materialization test
hash check
domain invariant test
```

---

# 334. Fixture Review

LOW_LEVEL_AUTHORITY / CORRUPTION_ONLY：

需要：

```text
code review
```

并明确 scenario use。

---

# 335. Fixture Change Impact

被多个 scenario引用时：

变更版本后：

```text
all dependent scenarios rerun
```

---

# 336. Dependency Graph

可计算：

```text
fixture → scenarios
```

---

# 337. Fake Service Change Impact

FakeExchange contract变化：

需要重跑：

```text
all Exchange-dependent acceptance scenarios
```

---

# 338. Environment Definition Change

同理：

```text
full affected catalog
```

---

# 339. Acceptance Self-Test

环境 harness本身必须有：

```text
environment self-tests
```

---

# 340. Self-Test — Wrong Production DB

配置 production-like marker：

```text
startup fail
```

---

# 341. Self-Test — Wrong Exchange

配置 production endpoint：

```text
startup fail
```

---

# 342. Self-Test — Production SecretRef

```text
startup fail
```

---

# 343. Self-Test — Artifact Digest Mismatch

```text
self-check fail
```

---

# 344. Self-Test — Schema Mismatch

```text
self-check fail
```

---

# 345. Self-Test — Redis Dirty

残留 key：

```text
clean-state check fail
```

---

# 346. Self-Test — FakeExchange Dirty

残留 order：

```text
fail
```

---

# 347. Self-Test — Failpoint Leakage

enabled：

```text
fail
```

---

# 348. Self-Test — Clock Wrong Mode

scenario要求 CONTROLLABLE，

实际 SYSTEM：

```text
fail
```

---

# 349. Self-Test — Fixture Hash Stable

same seed：

```text
same hash
```

---

# 350. Self-Test — Different Seed

如 fixture允许随机：

```text
different seed
→ different declared seed hash
```

且结果可重复。

---

# 351. Self-Test — Parallel Environments

两个 run：

```text
zero state leakage
```

---

# 352. Self-Test — Teardown Scope

reaper不能删除：

```text
non-acceptance named container
```

---

# 353. Self-Test — Fixture Boundary

BUY scenario fixture：

不能预创建：

```text
Order/Fill/Position
```

---

# 354. Self-Test — SELL Fixture Lineage

open Position fixture：

必须有完整 entry lineage。

---

# 355. Self-Test — UNKNOWN Fixture

必须有：

```text
reservation + fake Exchange truth
```

---

# 356. Self-Test — Corruption Injector

只能创建：

```text
declared corruption
```

---

# 357. Architecture Tests

必须断言：

```text
acceptance module not production dependency
fixture loader absent from production profile
failpoint registry absent from production profile
corruption injector absent from production profile
acceptance clock controls absent from production profile
acceptance internal routes absent from production profile
fake control clients absent from production runtime
SYSTEM_ACCEPTANCE_RUNNER has zero production permissions
production application cannot call fake control endpoints
```

---

# 358. Container Image Inspection

Production image必须确认不包含：

```text
acceptance harness scripts
fixture catalogs if sensitive
failpoint runtime classes
corruption injector
```

可允许：

```text
harmless test metadata
```

但默认不打包。

---

# 359. PostgreSQL Testcontainers

测试：

```text
empty migration
fixture materialization
reset
hash validation
lineage fixtures
corruption fixture isolation
```

---

# 360. Redis Testcontainers

测试：

```text
namespace isolation
reset
dirty detection
rebuild
parallel environments
```

---

# 361. FakeExchange Contract Tests

至少：

```text
submit accepted
submit rejected
timeout before accept
timeout after accept
timeout after fill
partial fill
duplicate event
out-of-order event
cancel race
query by clientOrderId
balances
rate limit
server time skew
signature validation
```

---

# 362. FakeMarket Contract Tests

至少：

```text
closed Kline
open Kline
duplicate
gap
out-of-order
REST backfill
disconnect/reconnect
late delivery
future event
```

---

# 363. FakeAI Contract Tests

至少：

```text
valid structured
invalid schema
timeout
rate limit
latency
request capture
```

---

# 364. FakeOIDC Contract Tests

至少：

```text
role claims
disabled principal
expiry
AI_SESSION
SYSTEM
AUTOMATION
```

---

# 365. Clock Tests

至少：

```text
advance
reset
cross-service sync
intentional exchange skew
scheduler due work
no production bean leak
```

---

# 366. Reset Tests

至少：

```text
FAST_RESET
FULL_RECREATE
failure mid-reset
dirty verification
idempotent teardown
```

---

# 367. Bootstrap Crash

如果 bootstrap中间失败：

```text
cleanup partial resources
```

---

# 368. Teardown Idempotency

重复：

```text
safe
```

---

# 369. Environment Reuse

正式 full staging run：

默认：

```text
no reuse across independent acceptance runs
```

---

# 370. Debug Reuse

开发者可保留：

```text
--keep-on-failure
```

但：

```text
not CI formal evidence
```

---

# 371. Keep-On-Failure Security

仍需：

```text
TTL cleanup
test secrets only
```

---

# 372. Acceptance Manifest Output

每 run必须生成：

```text
acceptance-environment-manifest.json
fixture-manifest.json
effective-compose.yaml
runtime-metadata.json
self-check.json
```

---

# 373. Hashes

每个 artifact：

```text
SHA-256
```

---

# 374. Evidence Pack Reference

13A必须包含这些 hash。

---

# 375. Runbook Requirements

Codex必须生成：

```text
docs/runbooks/ACCEPTANCE-ENVIRONMENT.md
docs/runbooks/ACCEPTANCE-FIXTURES.md
docs/runbooks/ACCEPTANCE-FAKE-EXCHANGE.md
docs/runbooks/ACCEPTANCE-RESET-FAILURE.md
docs/runbooks/ACCEPTANCE-PRODUCTION-GUARD.md
```

---

# 376. ACCEPTANCE-ENVIRONMENT

至少：

```text
artifact binding
namespace
bootstrap
self-check
run
evidence
teardown
parallel isolation
```

---

# 377. ACCEPTANCE-FIXTURES

至少：

```text
fixture types
seed
hash
setup modes
lineage
bypass declaration
corruption fixtures
versioning
```

---

# 378. ACCEPTANCE-FAKE-EXCHANGE

至少：

```text
state model
submit
query
fill
cancel
timeout modes
events
server time
reset
```

---

# 379. ACCEPTANCE-RESET-FAILURE

至少：

```text
stop scenario
capture evidence
do not start next scenario
full recreate
verify clean state
```

---

# 380. ACCEPTANCE-PRODUCTION-GUARD

至少：

```text
DB identity
Redis identity
Exchange endpoint
SecretRef
account
OIDC
artifact
what to do if UNKNOWN
```

---

# 381. Implementation Tasks

## Task 1 — Acceptance Environment Definition

实现 typed environment definition/fingerprint。

## Task 2 — Docker Compose

实现：

```text
compose.acceptance.yml
```

支持 exact image digest与 isolated namespace。

## Task 3 — Environment Guard

实现 production endpoint/credential/DB/Redis checks。

## Task 4 — Self-Check

实现完整 READY判定。

## Task 5 — Fixture Catalog

实现 immutable/versioned fixture registry。

## Task 6 — Fixture Builders

实现 typed builders。

## Task 7 — Fixture Hashing

canonical state/hash。

## Task 8 — Fixture Validator

domain lineage/invariant validation。

## Task 9 — FakeExchange

实现 stateful REST/WS-like simulator。

## Task 10 — FakeMarket

实现 WS/REST sequence/fault simulator。

## Task 11 — FakeAI

deterministic scripted provider。

## Task 12 — FakeOIDC

synthetic principals/claims。

## Task 13 — Fake Notification

capture sink。

## Task 14 — AcceptanceClock

实现 controllable clock + production isolation。

## Task 15 — Failpoint Registry

实现 13A required failpoints。

## Task 16 — Corruption Injector

named corruption only。

## Task 17 — Reset

FAST_RESET + FULL_RECREATE。

## Task 18 — Parallel Isolation

namespace/ports/state isolation。

## Task 19 — Runtime Metadata

exact artifact/config/schema/fake versions。

## Task 20 — Evidence Manifests

environment/fixture/self-check artifacts。

## Task 21 — CI Scripts

bootstrap/self-check/reset/run/teardown。

## Task 22 — Architecture Guards

production build excludes acceptance support。

## Task 23 — Tests

完成 self-tests + fake contract tests。

## Task 24 — Runbooks

生成第 375 节文件。

---

# 382. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Acceptance Environment:
- environment types:
- identity:
- namespace:
- topology:
- parallel isolation:
- resource limits:

Artifact Binding:
- backend digest:
- frontend digest:
- runtime verification:
- no-build staging compose:

Environment Guard:
- production DB:
- production Redis:
- production Exchange:
- SecretRef namespace:
- account:
- OIDC:
- fail-closed unknowns:

Bootstrap:
- infra:
- migrations:
- app:
- self-check:
- base fixture:

Self-Check:
- artifact:
- schema:
- config:
- fakes:
- clock:
- clean state:
- Live/Guard defaults:

Fixtures:
- catalog:
- immutable versions:
- setup modes:
- seeds:
- deterministic IDs:
- state hash:
- validators:
- bypass declaration:

Fixture Builders:
- Order:
- Fill:
- Position:
- Portfolio:
- Risk:
- Research:
- DR:

FakeExchange:
- submit:
- query:
- cancel:
- balances:
- fills:
- private events:
- timeout modes:
- partial fills:
- duplicate/out-of-order:
- rate limits:
- server time:
- signature:
- reset:

FakeMarket:
- realtime:
- REST:
- gaps:
- duplicates:
- out-of-order:
- reconnect:
- late/future events:
- reset:

FakeAI:
- scripted responses:
- timeout:
- rate limit:
- invalid schema:

FakeOIDC:
- principals:
- roles:
- disabled:
- token expiry:
- actor types:

Acceptance Clock:
- controllable:
- reset:
- scheduler:
- fake service sync:
- skew:

Failpoints:
- registry:
- required points:
- reset:
- production absence:

Corruption Injector:
- named cases:
- production absence:

Reset:
- FAST_RESET:
- FULL_RECREATE:
- verification:
- failure semantics:

Evidence:
- environment manifest:
- fixture manifest:
- runtime metadata:
- self-check:
- hashes:

CI:
- bootstrap:
- run:
- reset:
- teardown:
- orphan reaper:

Architecture:
- acceptance dependency isolation:
- internal routes:
- production image inspection:

Runbooks:
- ACCEPTANCE-ENVIRONMENT.md
- ACCEPTANCE-FIXTURES.md
- ACCEPTANCE-FAKE-EXCHANGE.md
- ACCEPTANCE-RESET-FAILURE.md
- ACCEPTANCE-PRODUCTION-GUARD.md

Tests:
- ...

Verification:
- mvn test
- mvn verify
- fake contract tests
- parallel isolation
- production guard tests
- reset/recreate tests

Changed files:
- ...

Deferred:
- Kubernetes acceptance cluster
- production data cloning
- full network emulator
- multi-region acceptance
- production traffic mirroring
- generic chaos platform
- arbitrary fixture SQL DSL

TODO:
- ...

Blockers:
- ...
```

---

# 383. Acceptance Criteria

完成后必须满足：

1. Acceptance Fixture ≠ Production Seed。
2. Fixture Setup ≠ Business Execution。
3. Fixture State ≠ Acceptance Assertion。
4. Fake Exchange ≠ Production Exchange。
5. Fake Market ≠ Historical Dataset。
6. Fake AI ≠ authority。
7. AcceptanceClock ≠ ReplayClock。
8. reset ≠ migration。
9. reset ≠ restore。
10. restart ≠ bean recreate。
11. acceptance env ≠ developer env。
12. acceptance config ≠ production config。
13. acceptance secret ≠ production secret。
14. test endpoint ≠ public API。
15. failpoint ≠ feature flag。
16. fixture hash ≠ scenario hash。
17. direct insert ≠ verified domain flow。
18. precondition ≠ behavior under test。
19. isolated from production。
20. no production trading credential。
21. no production mutation endpoint。
22. no production DB。
23. no production Redis。
24. exact RC artifact。
25. artifact digests recorded。
26. fake versions recorded。
27. infra image digests recorded。
28. schema version recorded。
29. unique environment per run。
30. parallel mutable state isolated。
31. fixture catalog versioned。
32. fixture immutable after use。
33. deterministic generation。
34. explicit random seed。
35. bounded setup。
36. initial state verified。
37. reset all state consistently。
38. reset failure blocks。
39. fixture loader absent prod。
40. failpoint absent prod。
41. corruption injector absent prod。
42. fake Exchange contained。
43. test clock absent prod。
44. test identities absent prod。
45. acceptance internal APIs absent prod。
46. setup does not bypass asserted behavior。
47. bypasses declared。
48. self-check before scenario。
49. fingerprint mismatch blocks。
50. scenario completion requires reset before reuse。
51. repository layout完成。
52. no production dependency完成。
53. environment definition完成。
54. environment identity完成。
55. namespace isolation完成。
56. dynamic port/network完成。
57. required services完成。
58. exact artifact binding完成。
59. no build in staging acceptance compose。
60. local-build not formal evidence。
61. runtime backend/frontend verification完成。
62. no latest完成。
63. fingerprint完成。
64. environment guard完成。
65. endpoint registry完成。
66. unknown endpoint fail closed。
67. SecretRef namespace guard完成。
68. guard not profile-name-only。
69. DB marker完成。
70. Redis marker完成。
71. FakeExchange marker完成。
72. bootstrap顺序完成。
73. same Flyway migrations完成。
74. no acceptance schema fork。
75. support component prod absent。
76. self-check完成。
77. compose health not readiness语义完成。
78. clean-state check完成。
79. FixtureCatalog完成。
80. FixtureDefinition完成。
81. stable IDs/versioning完成。
82. setup modes完成。
83. direct seed boundaries完成。
84. domain API seed完成。
85. external fake seed完成。
86. fixture dependency无cycle。
87. typed params完成。
88. deterministic seed完成。
89. no Math.random。
90. no Instant.now fixture。
91. deterministic IDs完成。
92. expected state descriptor完成。
93. state hash完成。
94. hash mismatch fail。
95. fixture loader完成。
96. no generic SQL loader。
97. typed builders完成。
98. builders default valid state。
99. corruption injector分离。
100. named corruption only。
101. corruption evidence完成。
102. FakeExchange stateful authority完成。
103. order states完成。
104. submit semantics完成。
105. timeout modes完成。
106. duplicate/out-of-order events完成。
107. query完成。
108. cancel race完成。
109. exchange rule metadata完成。
110. actual fake fee完成。
111. balances free/locked完成。
112. manual external activity注入完成。
113. control API internal-only。
114. FakeMarket完成。
115. closed/open bar完成。
116. delivery time/event time separation完成。
117. reconnect/reset完成。
118. FakeAI完成。
119. no nondeterministic external LLM core acceptance。
120. FakeOIDC完成。
121. synthetic identities完成。
122. FakeNotification完成。
123. AcceptanceClock完成。
124. controllable default完成。
125. no business API clock set。
126. scheduler integration完成。
127. no real sleep for business time。
128. ReplayClock separation完成。
129. FailpointRegistry完成。
130. required failpoints完成。
131. placement at real boundaries完成。
132. reset failpoints完成。
133. fixture lifecycle完成。
134. dirty state semantics完成。
135. FAST_RESET完成。
136. FULL_RECREATE完成。
137. reset verification完成。
138. Postgres/Redis/fake/clock/identity/job/idempotency reset完成。
139. debug snapshot完成。
140. snapshot not fixture authority。
141. fixture provenance完成。
142. bypass declaration完成。
143. fixture safety levels完成。
144. production artifact excludes acceptance classes。
145. compile dependency direction正确。
146. internal control plane隔离完成。
147. no CORS/public route完成。
148. runtime metadata完成。
149. fake control vs normal API separation完成。
150. CI orchestration完成。
151. effective compose manifest归档。
152. no secret in CI artifacts。
153. finally teardown完成。
154. orphan reaper scoped完成。
155. parallel environments完成。
156. no same-env scenario parallel by default。
157. resource limits完成。
158. no perf baseline claim完成。
159. outage injection完成。
160. fixture examples完整。
161. open Position fixture complete lineage。
162. UNKNOWN fixture complete lineage。
163. partial fill fixture完成。
164. DR fixture完成。
165. FixtureValidator完成。
166. corruption validator完成。
167. catalog tests完成。
168. identity catalog完成。
169. config/risk/champion/live fixture boundary完成。
170. evidence separates fixture/scenario facts。
171. no production schema pollution for fixture provenance。
172. optional DB template rules完成。
173. no production backup template。
174. empty DB migrate mode完成。
175. self-check full list完成。
176. default Live disabled/Guard disarmed完成。
177. fake contract versions完成。
178. protocol-like fake boundary完成。
179. Binance-compatible fake subset完成。
180. signed request test完成。
181. rate limits完成。
182. deterministic latency完成。
183. dependency failures/malformed payload完成。
184. cross-service clock control完成。
185. intentional skew完成。
186. logs run/environment IDs完成。
187. scenario correlation完成。
188. evidence collection完成。
189. environment manifest完成。
190. resource fingerprint完成。
191. harness not service完成。
192. RBAC/runner ceiling完成。
193. AI boundary完成。
194. metrics完成。
195. alerts完成。
196. no acceptance state prod DB完成。
197. teardown完成。
198. teardown idempotent/scope-safe。
199. local workflow完成。
200. CI/staging workflow完成。
201. mutable state not cached。
202. fixture artifacts hashed。
203. decimal/time canonical format完成。
204. fixture canonicalization完成。
205. fixture CI validation完成。
206. low-level fixture review完成。
207. change impact mapping完成。
208. harness self-tests完成。
209. wrong production DB guard test完成。
210. production Exchange guard test完成。
211. production SecretRef guard test完成。
212. artifact/schema drift tests完成。
213. dirty Redis/FakeExchange tests完成。
214. failpoint leak test完成。
215. clock mode test完成。
216. fixture deterministic tests完成。
217. parallel isolation test完成。
218. teardown scope test完成。
219. scenario-boundary fixture test完成。
220. UNKNOWN fixture validation test完成。
221. Architecture Tests完成。
222. production image inspection完成。
223. PostgreSQL Testcontainers完成。
224. Redis Testcontainers完成。
225. FakeExchange contract tests完成。
226. FakeMarket contract tests完成。
227. FakeAI contract tests完成。
228. FakeOIDC contract tests完成。
229. clock tests完成。
230. reset tests完成。
231. bootstrap crash cleanup完成。
232. keep-on-failure TTL safety完成。
233. manifest outputs完成。
234. hashes完成。
235. runbooks完成。
236. `mvn test`通过。
237. `mvn verify`通过。
238. fake contract suite通过。
239. production guard suite通过。
240. reset/recreate suite通过。

---

# 384. Final Constraint

QSP Acceptance Environment 必须始终遵循：

```text
Exact Candidate Artifacts
→ Unique Acceptance Namespace
→ Pinned Infrastructure
→ Production Guard
→ Schema Migration
→ Fake External Services
→ Controlled Clock
→ Environment Self-Check
→ Versioned Fixture Materialization
→ Initial-State Verification
→ Scenario Execution
→ Evidence Capture
→ Reset / Recreate
→ Teardown
```

Fixture 必须始终遵循：

```text
Versioned FixtureDefinition
→ explicit SetupMode
→ explicit Seed
→ typed builders
→ deterministic IDs
→ complete required lineage
→ expected state descriptor
→ state hash verification
→ declared scenario boundary
```

Fault injection 必须：

```text
test-only
→ explicit named failpoint
→ real transaction/side-effect boundary
→ bounded trigger
→ reset after scenario
```

绝不：

```text
Acceptance profile
→ connect production Binance account
```

绝不：

```text
staging acceptance
→ rebuild source locally
```

绝不：

```text
Fixture setup
→ bypass the behavior currently being accepted
```

绝不：

```text
BUY acceptance scenario
→ pre-seed Order/Fill/Position
```

绝不：

```text
UNKNOWN fixture
→ omit reservation or Exchange authoritative truth
```

绝不：

```text
raw SQL
→ generic fixture/corruption language
```

绝不：

```text
failed reset
→ continue next scenario
```

绝不：

```text
failpoint
→ remain enabled into next scenario
```

绝不：

```text
FakeExchange control API
→ accessible from production QSP runtime
```

绝不：

```text
test clock / fixture loader / corruption injector
→ production profile
```

绝不：

```text
same Docker tag
→ assume same artifact
```

必须始终成立：

```text
AcceptanceEnvironmentDefinition
= versioned test-topology contract

AcceptanceEnvironmentIdentity
= one isolated environment instance

AcceptanceArtifactBinding
= exact ReleaseCandidate byte identity

AcceptanceEnvironmentGuard
= hard production-boundary protection

AcceptanceEnvironmentFingerprint
= exact environment evidence

FixtureCatalog
= versioned deterministic precondition catalog

FixtureDefinition
= immutable typed fixture contract

FixtureMaterialization
= deterministic environment-state construction

FixtureStateHash
= proof of expected initial state

FakeExchange
= deterministic external trading authority for acceptance

FakeMarket
= deterministic market REST/WS source for acceptance

AcceptanceClock
= controllable system-test wall clock

FailpointRegistry
= acceptance-only fault boundary injector

TestCorruptionInjector
= named acceptance-only invalid-state constructor

AcceptanceResetPlan
= deterministic cleanup/recreate contract

EnvironmentSelfCheck
= proof the test instrument itself is valid
```

只有当 QSP 能明确回答：

```text
这个Acceptance Run实际启动的是哪个backend/frontend digest？
这个环境有没有任何可能指向production的DB、Redis、Exchange或SecretRef？
上一场景的Order/Redis/failpoint是否真的全部清空？
同一个Fixture为什么每次能生成同一个initial-state hash？
这个OPEN Position fixture是否真的包含entry Order/Fill/fee/Portfolio/Risk lineage？
UNKNOWN Order fixture里的FakeExchange到底认为Order存在还是不存在？
FakeExchange如何稳定复现“Exchange已接受，但response丢失”？
Market gap/reconnect/late Kline怎样可重复重放？
Clock advance以后scheduler与FakeExchange server time是否按scenario一致？
为什么Acceptance可以直接构造某些前置事实，却不能绕过当前正在验收的行为？
如果environment self-check失败，为什么任何scenario都不能继续？
多个CI Acceptance Runs为什么不会互相看到对方的Redis、DB或FakeExchange状态？
```

QSP 才拥有一个可信的 System Acceptance 测试仪器，而不是一组容易受环境污染、无法复现、甚至可能误连生产的端到端脚本。
