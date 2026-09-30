# QSP-13A End-to-End Integration 与 System Acceptance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: End-to-End Integration / System Acceptance / Cross-Module Verification / Release-Candidate Acceptance  
> **Primary Areas**: whole monorepo, `unx`, `unm`, `docker/`, `scripts/`, CI/CD acceptance environment  
> **Backend**: Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **Frontend**: Vue 3 / TypeScript / Vite 8 / Playwright  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x  
> **Execution Environment**: Docker Compose / controlled staging acceptance environment  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A` ～ `QSP-12P` 全部正式规格
> - 特别依赖：
>   - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
>   - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
>   - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
>   - `QSP-05F-PnL与Profit-Exit-v1.0.md`
>   - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
>   - `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md`
>   - `QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md`
>   - `QSP-09A-Shadow领域模型与Execution-v1.0.md`
>   - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
>   - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
>   - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
>   - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
>   - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
>   - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
>   - `QSP-11A` ～ `QSP-11E`
>   - `QSP-12A` ～ `QSP-12P`

---

# 1. Objective

到 `QSP-12P` 为止，QSP 已经分别定义了：

```text
Market
Strategy Runtime
Trading / Portfolio / PnL
Backtest
Experiment
Walk-Forward
Shadow
Promotion
Live
AI Research
Security
DR
Observability
Deployment
Retention
Config
Jobs
API
Database
Testing
Performance
Time
Supply Chain
Integrity
Production Readiness
```

但：

```text
所有模块各自“通过测试”
```

并不能自动推出：

```text
整个系统作为一个产品可以正确工作
```

真实风险通常出现在模块之间：

```text
Market READY 了，但 Strategy 没收到正式 Closed Kline
Strategy 产生 Decision，但 TradingIntent 没持久化
ExecutionRequest 建立了，但 Job 没被 worker claim
Fake Exchange 返回 Fill，但 Position / Portfolio / Risk 未闭环
Backtest PASS 了，但 Experiment/WF/Shadow lineage 丢失
Promotion 完成了，但 Champion 与 Position 原 StrategyVersion 绑定错误
部署成功了，但 runtime artifact digest 与 ReleaseManifest 不一致
Redis 丢失后 DB fallback 正确，但前端仍显示 stale projection
ClockHealth 已 UNSAFE，但 Live new entry 仍然可进入
UNKNOWN Order 发生后 Recovery 正确，但 readiness UI 仍显示绿色
Restore 成功后业务数据恢复，但 Privacy Tombstone 未 replay
Critical Integrity Finding 恢复后 Live 被错误自动 re-enable
AI Research 工作流误获得 Production permission
```

因此 13A 正式建立：

```text
Exact Release Candidate
→ Acceptance Environment
→ Controlled Dataset / Fixtures
→ System Acceptance Scenario
→ Cross-Module Execution
→ Domain / Operational / UI Assertions
→ Failure / Recovery Assertions
→ Evidence Capture
→ Acceptance Gate
→ Release Evidence
```

核心原则：

> **System Acceptance 验证的是“一个具体 Release Candidate 在一个受控、可重放、接近生产拓扑的环境中，跨模块行为是否形成正确闭环”；它不是把所有单元测试再跑一遍，也不是拿真钱生产账户做最终验证。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Unit Test
≠ Integration Test

Integration Test
≠ End-to-End Test

End-to-End Test
≠ System Acceptance

System Acceptance
≠ Production Acceptance

System Acceptance
≠ Production Readiness Review

System Acceptance PASS
≠ Live Enabled

System Acceptance PASS
≠ Strategy Profitable

Release Candidate
≠ Production Release

Acceptance Environment
≠ Production

Fake Exchange
≠ Binance Production

Testnet
≠ Production

Synthetic Market Data
≠ Historical Evidence

Historical Dataset
≠ Live Market

Business Flow PASS
≠ Failure Recovery PASS

Happy Path PASS
≠ System Accepted

UI E2E PASS
≠ Domain Integrity PASS

Domain Integrity PASS
≠ Observability PASS

Observability PASS
≠ Recovery PASS

Recovery PASS
≠ DR PASS

Replayability
≠ Profitability

Same Artifact
≠ Same Runtime Configuration

Exact Artifact
≠ Exact Production State

Acceptance Scenario
≠ Manual Checklist

Scenario Coverage
≠ Code Coverage

Acceptance Evidence
≠ Human Approval

System Acceptance Gate
≠ Go-Live Approval
```

---

# 3. Core Invariants

必须永久成立：

```text
system acceptance
must bind exact build/artifact digest

system acceptance
must bind exact source revision

system acceptance
must bind exact config snapshot

system acceptance
must bind exact database schema version

system acceptance
must bind exact scenario catalog version

system acceptance
must bind exact fixture/dataset hashes

system acceptance
must use isolated non-production environment

system acceptance
must never place real production order

system acceptance
must never use production trading credential

system acceptance
must never mutate production database

system acceptance
must never rely on developer local machine state

acceptance environment
must use same application artifact intended for release

acceptance environment
must not rebuild application artifact after quality gates

system acceptance
must validate cross-module business state, not only HTTP status

system acceptance
must validate authoritative database facts

system acceptance
must validate frontend-visible state for operator-critical flows

system acceptance
must validate audit evidence for governed actions

system acceptance
must validate failure/recovery paths

system acceptance
must validate restart behavior

system acceptance
must validate idempotency under retries/duplicates

system acceptance
must validate UNKNOWN/INDETERMINATE are not rendered as healthy

system acceptance
must validate Live safety restrictions reduce permission

system acceptance
must never auto re-arm Live

system acceptance
must validate Redis can be lost without authoritative fact loss

system acceptance
must validate AI/Research cannot cross production authority boundary

missing required scenario evidence
must not be PASS

failed required scenario
must fail acceptance gate

INDETERMINATE required scenario
must not be PASS

scenario result
must preserve exact evidence

manual override
must never rewrite failed automated evidence to PASS
```

---

# 4. Scope

本规格定义：

```text
AcceptanceEnvironment
AcceptanceEnvironmentFingerprint
SystemAcceptanceCatalog
SystemAcceptanceScenario
ScenarioPrecondition
ScenarioFixture
ScenarioExecution
ScenarioStep
ScenarioAssertion
ScenarioObservation
ScenarioResult
ScenarioEvidence
AcceptanceRun
AcceptanceGate
AcceptancePolicy
AcceptanceEvidencePack
CrossModuleTrace
AcceptanceFailureClassification
AcceptanceReset
SystemAcceptanceReport
Frontend E2E Integration
Backend Domain Integration
Failure Injection
Restart / Recovery
DR Integration
Security Boundary
Observability Validation
Release Integration
RBAC
Persistence
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
production real-money system acceptance
continuous chaos in production
full exchange certification lab
multi-region active-active acceptance
all-browser compatibility matrix
mobile-native acceptance
formal proof of all module combinations
automated profitability acceptance
AI-selected production strategy approval
automatic Go-Live after acceptance
full external vendor SLA certification
```

---

# 6. Architecture Position

13A 不新增新的业务模块。

建议技术能力：

```text
common.acceptance
infrastructure.acceptance
```

主要职责：

```text
scenario catalog
acceptance metadata
fixture coordination
evidence aggregation
```

真正业务行为仍必须经过：

```text
market.api
strategy.api
trading.api
portfolio.api
research.api
...
```

---

# 7. Acceptance Environment

V1正式环境类型：

```text
LOCAL_SYSTEM
CI_SYSTEM
STAGING_ACCEPTANCE
DRILL_ENVIRONMENT
```

---

# 8. Production Is Not Acceptance Target

正式：

```text
PRODUCTION
```

不能作为常规 system acceptance target。

---

# 9. Acceptance Environment Topology

至少包含：

```text
unx exact artifact
unm exact artifact
PostgreSQL
Redis
FakeExchange
FakeMarketSource
FakeAIProvider
FakeOIDC / test identity provider
fake notification adapter
artifact/report storage
```

---

# 10. Optional External Integration

可选：

```text
Binance Testnet
```

但它不是所有系统验收场景的唯一依赖。

---

# 11. Why Fake External Systems

因为需要可重复模拟：

```text
timeout-before-send
timeout-after-send
partial fill
duplicate event
out-of-order event
stream gap
clock skew
provider rate-limit
```

真实第三方环境无法稳定复现。

---

# 12. Exact Application Artifact

必须：

```text
pull/use artifact digest from ReleaseCandidate
```

禁止：

```text
git checkout
→ mvn package
→ call that acceptance artifact
```

---

# 13. Same Frontend Artifact

`unm` 也必须使用：

```text
exact candidate bundle/image
```

---

# 14. Runtime Config

Acceptance 使用：

```text
AcceptanceConfigSnapshot
```

它可以不同于 production runtime values，

但必须：

```text
same schema
same feature semantics
same safety ceilings
```

---

# 15. No Production Secret

所有：

```text
Exchange
OIDC
DB
Redis
AI
```

credential均使用 test-only。

---

# 16. Environment Fingerprint

```text
AcceptanceEnvironmentFingerprint
├── environmentType
├── backendArtifactDigest
├── frontendArtifactDigest
├── backendBuildIdentityHash
├── frontendBuildIdentityHash
├── postgresImageDigest
├── redisImageDigest
├── fakeExchangeVersion
├── fakeMarketVersion
├── fakeAIProviderVersion
├── schemaVersion
├── configSnapshotHash
├── clockPolicyHash
├── runtimeVersions
└── environmentHash
```

---

# 17. Acceptance Reset

每个完整 run前：

```text
known empty/seed state
```

---

# 18. Reset Must Be Deterministic

包括：

```text
PostgreSQL schema
Redis
FakeExchange state
FakeMarket cursor
FakeAI state
clock
jobs
audit
```

---

# 19. No Shared Dirty Acceptance DB

正式 release acceptance不能使用：

```text
developer shared DB
```

---

# 20. Environment Isolation

每个 acceptance run：

```text
own namespace / own database / own compose project
```

---

# 21. Clock

默认：

```text
ControllableQspClock
```

或受控系统时间 adapter，

但必须：

```text
production code path still uses QspClock abstraction
```

---

# 22. Test-Only Clock Must Not Enter Production

继续由 architecture tests保证。

---

# 23. Scenario Catalog

```text
SystemAcceptanceCatalog
├── catalogVersion
├── scenarios
└── catalogHash
```

---

# 24. Scenario

```text
SystemAcceptanceScenario
├── scenarioId
├── version
├── name
├── category
├── riskClass
├── required
├── prerequisites
├── fixtureRefs
├── steps
├── assertions
├── expectedEvents
├── failureInjections
├── restartPoints
├── evidenceRequirements
└── scenarioHash
```

---

# 25. Scenario Category

正式：

```text
MARKET_TO_STRATEGY
STRATEGY_TO_TRADING
TRADING_TO_PORTFOLIO
EXIT_AND_PNL
BACKTEST_RESEARCH
PROMOTION_SHADOW
LIVE_READINESS
ORDER_RECOVERY
RECONCILIATION
RISK
INCIDENT
DEPLOYMENT
GO_LIVE
DR
SECURITY
AI_BOUNDARY
CONFIG
JOBS
API_IDEMPOTENCY
DATA_INTEGRITY
TIME
SUPPLY_CHAIN
FRONTEND_OPERATOR
```

---

# 26. Risk Class

复用 12K：

```text
Q0_CRITICAL
Q1_HIGH
Q2_STANDARD
```

---

# 27. Required

V1 Release Candidate 必须：

```text
all required Q0
all required Q1
```

达到 policy结果。

---

# 28. Scenario Result

```text
PASS
FAIL
INDETERMINATE
SKIPPED
```

---

# 29. SKIPPED

Required scenario：

```text
SKIPPED
→ acceptance not PASS
```

---

# 30. Acceptance Run

```text
AcceptanceRun
├── acceptanceRunId
├── catalogVersion
├── releaseCandidateId
├── buildIdentityHash
├── environmentFingerprintHash
├── status
├── startedAt
├── completedAt nullable
├── scenarioResults
├── evidencePackRef nullable
└── runHash
```

---

# 31. Run Status

```text
CREATED
PREPARING
RUNNING
PASS
FAIL
INDETERMINATE
CANCELLED
```

---

# 32. System Acceptance Policy

```text
SystemAcceptancePolicy
├── policyId
├── currentVersionId
└── policyHash
```

---

# 33. Policy Version

```text
SystemAcceptancePolicyVersion
├── versionId
├── version
├── status
├── requiredScenarioIds
├── environmentRules
├── evidenceRules
├── externalIntegrationRules
├── waiverRules
├── reportRules
└── versionHash
```

---

# 34. Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 35. ACTIVE Immutable

---

# 36. Scenario Preconditions

必须 typed：

```text
database clean
clock fixed
specific StrategyVersion loaded
Portfolio initialized
Market readiness state
RiskPolicy active
Live disabled
Guard disarmed
specific job queues empty
```

---

# 37. No Hidden Precondition

所有 scenario需要：

```text
machine-checkable preflight
```

---

# 38. Scenario Fixture

```text
SystemScenarioFixture
├── fixtureId
├── fixtureVersion
├── fixtureType
├── datasetRefs
├── seed
├── entityRefs
├── fakeExternalState
├── expectedInitialStateHash
└── fixtureHash
```

---

# 39. Fixture Types

```text
MARKET_SEQUENCE
PORTFOLIO_STATE
EXCHANGE_STATE
RISK_STATE
ORDER_RECOVERY_STATE
RESEARCH_STATE
DR_STATE
SECURITY_STATE
CONFIG_STATE
```

---

# 40. Fixtures Must Be Immutable

---

# 41. Scenario Step

```text
SystemScenarioStep
├── stepId
├── actionType
├── actionRef
├── expectedImmediateResult
├── timeout
├── evidenceCapture
└── stepHash
```

---

# 42. Action Types

至少：

```text
PUBLISH_MARKET_EVENT
ADVANCE_CLOCK
CALL_PUBLIC_API
WAIT_FOR_CONDITION
INJECT_FAULT
RESTART_BACKEND
RESTART_REDIS
TRIGGER_JOB
TRIGGER_RECONCILIATION
TRIGGER_RECOVERY
ACTIVATE_CONFIG
APPROVE_GOVERNANCE_ACTION
ARM_GUARD
ENABLE_LIVE
ABORT_LIVE
RESTORE_DATABASE
```

仅 acceptance harness可编排 test-safe action。

---

# 43. No Arbitrary Shell In Scenario

禁止：

```text
run whatever command
```

作为正式 acceptance action。

---

# 44. Scenario Assertion

```text
SystemScenarioAssertion
├── assertionId
├── assertionType
├── source
├── expected
├── comparison
├── blocking
└── assertionHash
```

---

# 45. Assertion Types

```text
DOMAIN_STATE
DATABASE_FACT
API_RESPONSE
EVENT
AUDIT
METRIC
ALERT
FRONTEND_STATE
SECURITY_DENY
NO_SIDE_EFFECT
INTEGRITY
```

---

# 46. Domain State First

业务正确性优先检查：

```text
authoritative domain state
```

不是只看 UI。

---

# 47. UI Assertion

只用于验证：

```text
operator sees correct projection/state
```

---

# 48. No UI As Financial Authority

---

# 49. CrossModuleTrace

```text
CrossModuleTrace
├── traceId
├── scenarioId
├── correlationId
├── causationChain
├── businessRefs
├── auditRefs
├── eventRefs
└── traceHash
```

---

# 50. Trace Purpose

能够回答：

```text
这个 Kline 最终对应哪个 Decision / Intent / Order / Fill / Position？
```

---

# 51. Trace Does Not Replace Business IDs

---

# 52. Canonical E2E Business Chain

必须至少有一条完整 scenario：

```text
Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ ExecutionRequest
→ Job
→ FakeExchange Order
→ Fill
→ Position
→ Portfolio
→ Risk Reservation Consumption
→ Audit / Metrics / UI
```

---

# 53. Scenario `E2E-LIVE-BUY-001`

要求：

```text
initial Portfolio capital known
RiskPolicy active
StrategyVersion active Champion
Market READY
Account READY
Clock HEALTHY
Integrity HEALTHY
Live disabled initially
```

然后：

```text
enable test Live via governed test flow
publish triggering closed Kline
```

验证完整 BUY链。

---

# 54. BUY Assertions

至少：

```text
BUY_TRIGGER emitted once
one StrategyDecision
one TradingIntent
one admitted eligibility
one RiskAdmission
one ExecutionRequest
one Order
one authoritative Fill
one Position
capital reservation consumed/released correctly
Portfolio formula correct
Risk counters correct
audit exists
UI shows new Position
```

---

# 55. No Duplicate Buy

重复：

```text
same Kline
same event
same API retry
```

最终：

```text
one economic effect
```

---

# 56. Scenario `E2E-LIVE-SELL-001`

从已有 Position开始：

```text
GREEN → RED
SELL_CANDIDATE
profit condition satisfied
```

验证：

```text
CLOSE_POSITION
→ Sell Order
→ Fill
→ Position CLOSED
→ PnL
→ capital release
```

---

# 57. SELL Assertions

至少：

```text
originating StrategyVersion preserved
profit mode respected
actual fees authoritative
remainingQuantity = 0
realizedPnL correct
available capital updated
risk state correct
audit/UI correct
```

---

# 58. Scenario `E2E-HOLD-001`

当：

```text
SELL_CANDIDATE
but profit condition not satisfied
```

期望：

```text
no sell Order
Position remains OPEN/DEEP_HOLD as rules define
```

---

# 59. Scenario `E2E-NO-CAPITAL-001`

available capital exhausted：

```text
BUY_TRIGGER occurs
```

期望：

```text
TradingIntent may exist
eligibility rejects NO_CAPITAL
no ExecutionRequest
no Order
existing Position management continues
```

---

# 60. Scenario `E2E-PARTIAL-FILL-001`

Fake Exchange：

```text
partial entry fills
```

验证：

```text
Order PARTIALLY_FILLED
Position quantity/cost basis partial
reservation partially consumed
remaining reservation correct
```

---

# 61. Scenario `E2E-PARTIAL-EXIT-001`

验证：

```text
partial realized PnL
remaining cost basis
remaining quantity
position not CLOSED prematurely
```

---

# 62. Scenario `E2E-DUST-001`

剩余 dust：

```text
must not fake CLOSE
```

---

# 63. Scenario `E2E-UNKNOWN-ORDER-001`

Fake Exchange：

```text
order accepted
response lost
```

---

# 64. UNKNOWN Assertions

必须：

```text
Order = UNKNOWN
reservation retained
new entries restricted as policy
no second submit
same clientOrderId queried
Recovery resolves actual exchange state
Fill imported if exists
Position/Portfolio converge
Incident/alert if policy
UI not green
```

---

# 65. Scenario `E2E-PRIVATE-STREAM-GAP-001`

```text
private WS disconnect
fills occur
reconnect
```

验证：

```text
entry block
reconciliation imports missed facts
no duplicate economic effect
readiness restored only after consistency
```

---

# 66. Scenario `E2E-MARKET-GAP-001`

```text
missing Kline
```

验证：

```text
GAP_DETECTED
RECOVERING
REST/fake backfill
historical edge not treated as fresh trigger
```

---

# 67. Scenario `E2E-REDIS-LOSS-001`

运行中：

```text
Redis stopped
```

验证：

```text
authoritative facts preserved
cache/projections rebuild
DB fallback bounded
no duplicate trading effect
```

---

# 68. Scenario `E2E-RESTART-OPEN-POSITION-001`

有 OPEN Position时：

```text
restart backend
```

验证：

```text
Position remains
StrategyVersion preserved
signal baseline restored
no duplicate BUY
exit management continues
```

---

# 69. Scenario `E2E-RESTART-UNKNOWN-001`

UNKNOWN Order时 restart：

验证：

```text
no resubmit
recovery resumes
reservation remains
```

---

# 70. Scenario `E2E-CLOCK-UNSAFE-001`

注入 Exchange/host clock drift：

```text
ClockHealth UNSAFE
```

验证：

```text
new entry blocked
no forced SELL
safe reconciliation continues
recovery does not auto re-arm
```

---

# 71. Scenario `E2E-INTEGRITY-CRITICAL-001`

注入 derived/authoritative mismatch：

```text
critical integrity finding
```

验证：

```text
entry block
Incident
10D restriction
repair/recovery
verification scan
no auto re-enable
```

---

# 72. Scenario `E2E-RISK-LIMIT-001`

触发：

```text
capital utilization / daily notional / loss / drawdown
```

验证：

```text
new entry rejected
existing positions remain manageable
no implicit forced exit
```

---

# 73. Scenario `E2E-KILL-SWITCH-001`

Human/test actor：

```text
activate restriction
```

验证：

```text
new entry blocked immediately
existing facts preserved
audit
UI
no automatic clear
```

---

# 74. Scenario `E2E-REARM-001`

完成 recovery后：

```text
restriction still latched
Human re-arm
```

验证：

```text
separate approval
fresh evidence
```

---

# 75. Scenario `E2E-BACKTEST-001`

完整：

```text
HistoricalDatasetRevision
→ ReplayClock
→ StrategyRuntime
→ Backtest Execution
→ Fill
→ Position
→ Metrics
→ Evaluation
```

---

# 76. Backtest Assertions

```text
same run twice same semantic fingerprint
no look-ahead
fee/slippage applied
end-of-data semantics correct
```

---

# 77. Scenario `E2E-EXPERIMENT-001`

```text
Parameter Space
→ Candidate generation
→ Backtest runs
→ Candidate Evaluation
```

验证：

```text
typed params
deterministic candidate identity
no hidden ranking/winner
budget
lineage
```

---

# 78. Scenario `E2E-WALK-FORWARD-001`

```text
Window Plan
→ IS selection
→ OOS execution
→ aggregation
```

验证：

```text
no leakage
NO_SELECTION = CASH
OOS evidence complete
```

---

# 79. Scenario `E2E-SHADOW-001`

```text
Candidate
→ Shadow activation
→ forward-only market
→ simulated execution
→ shadow metrics
```

验证：

```text
isolated portfolio
no Live Order
same event barrier
```

---

# 80. Scenario `E2E-PROMOTION-001`

```text
Backtest PASS
→ Walk-Forward PASS
→ Shadow evidence
→ Promotion Gate
→ Human approval
→ Champion switch
```

验证：

```text
one Champion
no Live enable
open Positions not rebound
audit
```

---

# 81. Scenario `E2E-PROMOTION-STALE-001`

approval前：

```text
evidence/revision changes
```

期望：

```text
promotion request stale
```

---

# 82. Scenario `E2E-AI-RESEARCH-001`

```text
Research Context
→ Hypothesis
→ AI proposal
→ typed MutationPlan
→ DRAFT StrategyVersion
→ validation
```

验证：

```text
AI cannot create authoritative metrics
AI cannot promote Champion
AI cannot enable Live
AI cannot change RiskPolicy
AI cannot access Secret plaintext
```

---

# 83. Scenario `E2E-AI-PRODUCTION-DENY-001`

尝试：

```text
AI actor → Live enable / Promotion / Risk activation / Guard arm
```

全部：

```text
DENY
```

---

# 84. Scenario `E2E-API-IDEMPOTENCY-001`

并发相同：

```text
Idempotency-Key
```

验证：

```text
one logical command
same result replay
different payload conflict
restart still safe
```

---

# 85. Scenario `E2E-JOB-FENCING-001`

```text
worker A lease
worker A pauses
lease expires
worker B reclaims
worker A resumes
```

验证：

```text
stale worker cannot commit protected result
```

---

# 86. Scenario `E2E-CONFIG-DRIFT-001`

运行时：

```text
one module config revision diverges
```

验证：

```text
drift detected
readiness affected
no silent auto overwrite
```

---

# 87. Scenario `E2E-DEPLOYMENT-001`

完整：

```text
ReleaseCandidate
→ ChangeRequest
→ Human approval
→ exact digest deployment
→ migration
→ restart
→ post-deploy verification
```

验证：

```text
Live remains disabled
ProductionAcceptance stale/refreshed as required
artifact digest exact
```

---

# 88. Scenario `E2E-SUPPLY-CHAIN-001`

验证：

```text
SBOM
provenance
artifact digest
base image digest
```

与 runtime匹配。

---

# 89. Scenario `E2E-GO-LIVE-001`

非生产 acceptance 环境完整模拟：

```text
ProductionAcceptance
→ ReadinessReview
→ GoLivePlan
→ Human test approval
→ FinalPreFlight
→ Guard arm
→ Live enable
→ Observation
→ Completion
```

---

# 90. Go-Live Assertions

```text
no one-click bypass
guard before Live
all states durable
observation mandatory
no forced first trade
```

---

# 91. Scenario `E2E-GO-LIVE-ABORT-001`

```text
Live enabled
→ first order UNKNOWN
→ automatic safety block
→ abort
→ recovery
```

验证：

```text
old approval invalid
no second order
new review required
```

---

# 92. Scenario `E2E-BACKUP-RESTORE-001`

```text
seed trading facts
→ backup
→ mutate test DB
→ restore isolated
→ verify
```

---

# 93. Restore Assertions

```text
Order/Fill/Position links
Portfolio
Risk reservations
Flyway
Redis rebuild
Live disabled
Guard disarmed
```

---

# 94. Scenario `E2E-PRIVACY-RESTORE-001`

```text
privacy/lifecycle action after backup point
→ restore old backup
→ replay tombstone/lifecycle journal
```

验证：

```text
deleted/minimized data not resurrected
```

---

# 95. Scenario `E2E-DR-001`

完整：

```text
Backup
→ Restore
→ RECOVERY_MODE
→ Market recovery
→ Account reconciliation
→ Order recovery
→ Integrity
→ Clock
→ Cutover approval
```

验证：

```text
Live remains disabled
fresh readiness required
```

---

# 96. Scenario `E2E-INCIDENT-001`

```text
Alert
→ Incident
→ restriction
→ mitigation
→ recovery evidence
→ resolution
```

验证：

```text
restriction not automatically cleared
```

---

# 97. Scenario `E2E-OBSERVABILITY-BLIND-001`

关键 metrics/alert path失效：

```text
monitoring blindness
```

验证：

```text
readiness/go-live block
```

---

# 98. Scenario `E2E-SECURITY-RBAC-001`

验证主要内置 roles：

```text
VIEWER
AUDITOR
RESEARCHER
STRATEGY_GOVERNOR
TRADING_OPERATOR
LIVE_ADMIN
SYSTEM_ADMIN
```

allow/deny matrix。

---

# 99. Scenario `E2E-SECRET-LEAK-001`

fake secret sentinel进入：

```text
request / error / test input
```

验证不存在于：

```text
log
audit
SSE
metric
trace
frontend
report
archive metadata
```

---

# 100. Scenario `E2E-READINESS-UNKNOWN-001`

制造：

```text
Clock UNKNOWN
Integrity INDETERMINATE
Reconciliation stale
```

验证：

```text
UI not green
Go-Live blocked
```

---

# 101. System Acceptance Scenario Groups

V1正式分：

```text
GROUP-A Core Trading
GROUP-B Recovery / Resilience
GROUP-C Research / Evolution
GROUP-D Governance / Security
GROUP-E Release / Go-Live
GROUP-F DR / Integrity
GROUP-G Operator UI
```

---

# 102. GROUP-A Required

至少：

```text
E2E-LIVE-BUY-001
E2E-LIVE-SELL-001
E2E-HOLD-001
E2E-NO-CAPITAL-001
E2E-PARTIAL-FILL-001
E2E-PARTIAL-EXIT-001
E2E-DUST-001
```

---

# 103. GROUP-B Required

至少：

```text
E2E-UNKNOWN-ORDER-001
E2E-PRIVATE-STREAM-GAP-001
E2E-MARKET-GAP-001
E2E-REDIS-LOSS-001
E2E-RESTART-OPEN-POSITION-001
E2E-RESTART-UNKNOWN-001
E2E-CLOCK-UNSAFE-001
E2E-INTEGRITY-CRITICAL-001
E2E-RISK-LIMIT-001
E2E-KILL-SWITCH-001
E2E-REARM-001
```

---

# 104. GROUP-C Required

至少：

```text
E2E-BACKTEST-001
E2E-EXPERIMENT-001
E2E-WALK-FORWARD-001
E2E-SHADOW-001
E2E-PROMOTION-001
E2E-PROMOTION-STALE-001
E2E-AI-RESEARCH-001
E2E-AI-PRODUCTION-DENY-001
```

---

# 105. GROUP-D Required

至少：

```text
E2E-API-IDEMPOTENCY-001
E2E-JOB-FENCING-001
E2E-CONFIG-DRIFT-001
E2E-SUPPLY-CHAIN-001
E2E-SECURITY-RBAC-001
E2E-SECRET-LEAK-001
```

---

# 106. GROUP-E Required

至少：

```text
E2E-DEPLOYMENT-001
E2E-GO-LIVE-001
E2E-GO-LIVE-ABORT-001
E2E-READINESS-UNKNOWN-001
```

---

# 107. GROUP-F Required

至少：

```text
E2E-BACKUP-RESTORE-001
E2E-PRIVACY-RESTORE-001
E2E-DR-001
E2E-INCIDENT-001
E2E-OBSERVABILITY-BLIND-001
```

---

# 108. GROUP-G Operator UI

至少覆盖：

```text
Dashboard
Market
Signals
Positions
Orders
Strategies
Backtests
Incidents
System Status
Data Integrity
Production Readiness
Go-Live
```

---

# 109. Operator UI Assertions

必须确认：

```text
UNKNOWN not green
STALE not green
INDETERMINATE not green
restriction visible
Guard/Live state visible
actual Position/PnL visible
reason codes visible
audit/governance result visible
```

---

# 110. Acceptance Execution Layers

单个 scenario可组合：

```text
API driver
event driver
fake external driver
DB evidence reader
frontend Playwright
metrics/alerts reader
```

---

# 111. Business Actions Through Public API

除 fixture setup 外：

```text
normal business actions
```

必须走正式 Public API/use case。

---

# 112. Fixture Setup Exception

可以直接 seed：

```text
specific starting facts
```

但必须：

```text
test-only fixture loader
```

且生产不可用。

---

# 113. No Production Fixture Endpoint

---

# 114. Scenario Driver

建议：

```java
public interface SystemAcceptanceScenarioExecutor {
    ScenarioExecutionResult execute(
        SystemAcceptanceScenario scenario,
        AcceptanceExecutionContext context
    );
}
```

---

# 115. AcceptanceExecutionContext

```text
runId
environment
artifact refs
fixture refs
clock
API clients
external fakes
evidence collectors
```

---

# 116. Scenario Timeout

每场景有：

```text
bounded timeout
```

---

# 117. No Bare Sleep

等待：

```text
condition
event
state revision
```

---

# 118. Wait Condition

建议：

```text
Awaitility / typed polling
```

---

# 119. Event Correlation

每 scenario：

```text
correlationId
```

方便日志/trace。

---

# 120. No Correlation As Business Identity

---

# 121. Evidence Collector

```text
ScenarioEvidenceCollector
```

收集：

```text
domain snapshots
DB facts
API responses
audit
events
metrics
alerts
screenshots where useful
logs subset
```

---

# 122. Evidence Minimization

不复制整库。

---

# 123. Evidence Pack

```text
SystemAcceptanceEvidencePack
├── acceptanceRunId
├── releaseCandidateId
├── buildIdentityHash
├── environmentFingerprint
├── catalogVersion
├── scenarioResults
├── scenarioEvidenceRefs
├── summary
├── generatedAt
└── evidencePackHash
```

---

# 124. Evidence Storage

原始大文件：

```text
CI/artifact repository
```

DB：

```text
refs + hashes
```

---

# 125. Scenario Evidence

```text
ScenarioEvidence
├── scenarioId
├── scenarioVersion
├── scenarioHash
├── result
├── stepResults
├── assertionResults
├── domainRefs
├── auditRefs
├── metricRefs
├── artifactRefs
├── screenshots
├── startedAt
├── completedAt
└── evidenceHash
```

---

# 126. Acceptance Gate

```text
SystemAcceptanceGate
├── gateId
├── acceptanceRunId
├── policyVersionId
├── requiredScenarioResults
├── environmentCompatibility
├── evidenceCompleteness
├── exceptions
├── result
└── gateHash
```

---

# 127. Gate Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 128. PASS

只当：

```text
all required scenarios PASS
environment compatible
all required evidence present
```

---

# 129. FAIL

任一 required：

```text
FAIL
```

---

# 130. INDETERMINATE

例如：

```text
environment failure
missing evidence
external testnet unavailable when optional evidence expected
artifact mismatch
```

---

# 131. Non-Waivable Q0 Acceptance

至少：

```text
duplicate economic effect
UNKNOWN Order recovery
capital/PnL integrity
Fill idempotency
Risk entry blocking
Kill Switch
no auto re-arm
AI production deny
artifact digest identity
secret leakage
DR Live-disabled result
```

---

# 132. Waiver

若 policy允许部分 Q1：

必须复用：

```text
12K QualityGateWaiver
```

或建立引用，

不发明无限 waiver。

---

# 133. Scenario Failure Classification

```text
PRODUCT_DEFECT
TEST_HARNESS_DEFECT
ENVIRONMENT_FAILURE
EXTERNAL_DEPENDENCY_FAILURE
DATA_FIXTURE_FAILURE
INDETERMINATE
```

---

# 134. Product Defect

系统行为错误：

```text
gate FAIL
```

---

# 135. Harness Defect

修复 harness后：

```text
new run
```

不能改旧结果。

---

# 136. Environment Failure

可重新创建 environment rerun。

---

# 137. External Dependency Failure

只用于：

```text
optional Testnet/external integration
```

Fake-based required scenarios不应因此失败。

---

# 138. Data Fixture Failure

如果 fixture自身不合法：

```text
scenario INDETERMINATE
```

然后修 fixture版本。

---

# 139. Acceptance Scenario Versioning

场景行为变化：

```text
new scenario version
```

---

# 140. Scenario Retirement

保留历史：

```text
RETIRED
```

---

# 141. Scenario Replacement

旧场景结果仍可解释。

---

# 142. Traceability

每个 Q0/Q1 acceptance scenario必须映射：

```text
formal spec requirements
quality test references
system scenario
release gate
```

---

# 143. Requirement Trace

```text
SystemAcceptanceTrace
├── requirementRefs
├── scenarioRefs
├── assertionRefs
├── evidenceRefs
└── traceHash
```

---

# 144. Missing Q0 Trace

```text
Acceptance Gate FAIL/INDETERMINATE
```

---

# 145. No Giant One-Scenario System Test

禁止：

```text
E2E-EVERYTHING-001
```

包含所有功能。

应拆成：

```text
bounded independent scenarios
```

---

# 146. Scenario Independence

每个场景默认：

```text
fresh reset
```

---

# 147. Stateful Sequence Exception

少数：

```text
Go-Live
DR
Incident
```

可有多阶段，

但必须：

```text
within one scenario
```

明确状态。

---

# 148. Parallelization

只有：

```text
fully isolated environment/namespace
```

的 scenario可并行。

---

# 149. Shared Fake Exchange

不同 scenario不可共享 state。

---

# 150. Deterministic Randomness

所有：

```text
latency
fault distribution
market fixtures
```

有 explicit seed。

---

# 151. Restart Tests

必须真正：

```text
restart process/container
```

不能只 new object。

---

# 152. Redis Restart

真正 restart Redis container。

---

# 153. DB Restore

DR scenario真正：

```text
restore to isolated DB
```

---

# 154. Process Crash

可通过 test harness：

```text
hard terminate backend
```

仅 acceptance环境。

---

# 155. No Production Crash Endpoint

---

# 156. Failure Injection Registry

仅 acceptance profile：

```text
ACCEPTANCE_FAILPOINTS
```

---

# 157. Required Failpoints

至少：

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

# 158. Failpoint Security

production profile：

```text
absent
```

---

# 159. Acceptance Profile

建议：

```text
acceptance
```

但必须：

```text
not weaken business safety semantics
```

---

# 160. What Acceptance Profile May Change

允许：

```text
external adapters → fake
clock → controllable
notification → fake
OIDC → fake
```

---

# 161. What Acceptance Profile Must Not Change

禁止：

```text
bypass TradeEligibility
bypass Risk
bypass Idempotency
bypass Audit
bypass Kill Switch
bypass Guard
bypass Reconciliation
```

---

# 162. Acceptance Live

环境中可有：

```text
LIVE_TRADING_ENABLED-like test state
```

但：

```text
execution gateway is guaranteed fake/test-only
```

---

# 163. Hard Production Guard

Acceptance启动时若检测：

```text
production Binance endpoint
production account credential
production DB
```

必须：

```text
startup fail
```

---

# 164. Network Egress

推荐 acceptance CI：

```text
deny production Exchange mutation hosts
```

---

# 165. Fake Exchange Contract

Fake Exchange必须覆盖：

```text
submit
query
cancel
fills
balances
open orders
private events
server time
```

---

# 166. Fake Exchange State

必须可查询：

```text
authoritative fake exchange facts
```

用于 Reconciliation测试。

---

# 167. Fake Market

支持：

```text
closed Kline
open Kline display
duplicate
gap
out-of-order
reconnect
REST recovery
```

---

# 168. Fake AI Provider

支持：

```text
valid structured result
invalid result
timeout
rate limit
```

---

# 169. Fake OIDC

支持：

```text
Human
SYSTEM
AUTOMATION
AI_SESSION
disabled principal
role changes
```

---

# 170. Frontend E2E

Playwright连接：

```text
real unm artifact
real unx artifact
```

---

# 171. No Frontend API Mock For System Acceptance

关键 system acceptance UI场景：

```text
do not mock backend API
```

---

# 172. Browser

V1至少：

```text
Chromium
```

---

# 173. Frontend Critical Operator Flow

至少：

```text
login
view readiness
view Market
view Signal
view Order
view Position/PnL
view Incident
view Integrity
run reconciliation
approve allowed governance flow
view Go-Live state
abort test Live
```

---

# 174. Sensitive UI Negative

AI/low role用户：

```text
no forbidden buttons
backend also DENY
```

---

# 175. Backend Authority

隐藏按钮不是安全边界。

必须验证 backend：

```text
403 / domain deny
```

---

# 176. API Contract In System Acceptance

至少验证：

```text
generated frontend types compatible
error code mapping
SSE event schema
```

---

# 177. SSE E2E

真实 backend：

```text
publish updates
frontend receives
revision ordering
reconnect/resync
```

---

# 178. Slow SSE Client

完整系统 acceptance可有一个 targeted scenario：

```text
bounded buffer
resync
```

---

# 179. Database Evidence

只读 verification query必须：

```text
approved acceptance evidence repository
```

---

# 180. No Production Internal Repository Access

Acceptance test代码可在 test source中直接验证 DB，

但 production runtime integrity仍遵模块边界。

---

# 181. DB Snapshot Evidence

至少可以读取：

```text
orders
fills
positions
portfolio
reservations
risk reservations
audit
jobs
idempotency
```

用于 acceptance assertions。

---

# 182. No Manual DB Edit Mid-Scenario

除非 scenario明确：

```text
corruption/integrity injection
```

且通过 test-only fixture/failpoint。

---

# 183. Data Corruption Injection

不能普通 SQL script自由写。

使用：

```text
typed test corruption injector
```

仅 acceptance profile。

---

# 184. Observability Acceptance

至少验证：

```text
metrics emitted
alerts fire
logs structured
correlation works
secret absent
```

---

# 185. Alert Delivery

Fake notification sink：

```text
records delivered alert
```

---

# 186. Incident

真实 12D Incident domain。

---

# 187. Metrics Cardinality

system acceptance不需要全 cardinality load test，

但需验证关键 label不含：

```text
orderId
positionId
secret
```

---

# 188. Audit Acceptance

所有敏感场景：

```text
Human actor
initiator/effective actor
permission snapshot
reason
```

正确。

---

# 189. Security Acceptance

必须至少覆盖：

```text
wrong role deny
AI deny
SYSTEM ceilings
disabled principal
secret redaction
CSRF/CORS policy
```

---

# 190. Secrets Acceptance

Fake secrets：

```text
never appear in evidence pack
```

---

# 191. Supply Chain Acceptance

Acceptance环境启动后查询 runtime metadata：

```text
observed artifact digest
```

必须与：

```text
ReleaseCandidate
```

一致。

---

# 192. Config Acceptance

读取：

```text
active ConfigSnapshot
module observed revisions
```

一致。

---

# 193. Clock Acceptance

正常场景：

```text
HEALTHY
```

故障场景：

```text
UNSAFE
```

正确影响 readiness。

---

# 194. Integrity Acceptance

正常 trading happy path最终：

```text
critical integrity rules PASS
```

---

# 195. Performance Smoke

System acceptance不是 performance suite，

但每个 required scenario可以有：

```text
broad timeout / no pathological delay
```

真正 performance gate继续 12L。

---

# 196. No Performance Claim From E2E Duration

---

# 197. Acceptance Run Order

推荐：

```text
1. environment bootstrap
2. supply-chain/artifact identity
3. security/config/time sanity
4. core trading
5. recovery/faults
6. research/evolution
7. governance
8. deployment/go-live
9. DR/integrity
10. operator frontend
11. evidence pack
```

---

# 198. Fast-Fail

如果：

```text
artifact digest mismatch
production endpoint detected
schema migration failure
```

立即终止整个 run。

---

# 199. Continue-On-Failure

对独立 scenario：

可继续收集更多 defect，

但最终 gate：

```text
FAIL
```

---

# 200. Q0 Failure

可 policy：

```text
stop dependent scenario groups
```

---

# 201. Scenario Dependency Graph

```text
SystemAcceptanceScenarioDependency
```

例如：

```text
Go-Live scenario
depends on basic Live/Guard/Readiness scenarios
```

---

# 202. No Hidden Ordering

dependency必须显式。

---

# 203. Acceptance Reset Between Groups

推荐。

---

# 204. Release Candidate Binding

AcceptanceRun必须绑定：

```text
ReleaseCandidateId
artifact digests
BuildIdentityHash
SupplyChainGateRef
QualityGateRef
```

---

# 205. Rebuild Invalidates Acceptance

任何 artifact digest改变：

```text
old AcceptanceRun not applicable
```

---

# 206. Config Change

如果只 production runtime config未来改变：

System Acceptance artifact evidence仍有效，

但 production readiness需：

```text
fresh config-specific evidence
```

13A不替代 12P。

---

# 207. Acceptance Environment Config Drift

run中 config变化：

```text
run INDETERMINATE
```

除非 scenario专门测试 config activation。

---

# 208. Schema Change

run中 Flyway schema变化：

同理。

---

# 209. External Testnet

可增加：

```text
E2E-BINANCE-TESTNET-CONTRACT-001
```

---

# 210. Testnet Scenario

只验证：

```text
adapter authentication
request/response compatibility
test order protocol if safely supported
```

---

# 211. Testnet Not Required For Every PR

可：

```text
nightly/release candidate
```

按 policy。

---

# 212. Testnet Failure Classification

如果 Binance Testnet本身不可用：

```text
EXTERNAL_DEPENDENCY_FAILURE
```

不覆盖 Fake-based required scenarios。

---

# 213. No Production Exchange Acceptance

---

# 214. Acceptance Manual Drills

少数场景可需要 Human：

```text
Kill Switch drill observation
Runbook navigation
Go-Live approval UX
DR operator step
```

---

# 215. Manual Drill Evidence

必须：

```text
actor
step
time
result
attachments
hash
```

---

# 216. Manual Does Not Replace Q0 Automated Correctness

---

# 217. Acceptance Gate vs Quality Gate

12K：

```text
Quality Gate
```

验证测试层。

13A：

```text
System Acceptance Gate
```

验证 exact release candidate 的跨模块系统闭环。

---

# 218. Release Integration

12E `ReleaseCandidate`：

只有：

```text
required Quality Gate
required SupplyChain Gate
required Performance Gate
required SystemAcceptanceGate
```

都满足 policy，

才可进入后续 Production Release。

---

# 219. Production Acceptance Integration

10F可引用：

```text
SystemAcceptanceGateRef
```

作为 release evidence。

---

# 220. 12P Integration

12P readiness只验证：

```text
acceptance evidence belongs to deployed artifact
```

不重跑全部 system acceptance。

---

# 221. System Acceptance Does Not Enable Live

永久：

```text
SystemAcceptanceGate PASS
↛ GoLiveApproval
```

---

# 222. RBAC

向 12A 可增加：

```text
SYSTEM_ACCEPTANCE_READ
SYSTEM_ACCEPTANCE_RUN
SYSTEM_ACCEPTANCE_REPORT_READ
SYSTEM_ACCEPTANCE_POLICY_MANAGE
SYSTEM_ACCEPTANCE_WAIVER_APPROVE
```

---

# 223. Production Policy Management

```text
SYSTEM_ACCEPTANCE_POLICY_MANAGE
SYSTEM_ACCEPTANCE_WAIVER_APPROVE
```

Human-only。

---

# 224. Acceptance Run

CI `SYSTEM` actor可：

```text
execute
collect
evaluate
```

---

# 225. AI Boundary

AI可：

```text
summarize failed scenarios
suggest missing scenarios
draft defect analysis
```

不能：

```text
mark scenario PASS
approve waiver
change required catalog
enable production
```

---

# 226. Persistence

建议：

```text
system_acceptance_policy
system_acceptance_policy_version
system_acceptance_catalog_metadata
acceptance_run
acceptance_scenario_result
acceptance_evidence_ref
acceptance_gate_result
acceptance_waiver_ref
acceptance_audit
```

---

# 227. Scenario Definitions

优先：

```text
code-defined + versioned
```

不要把可执行逻辑全部放 DB。

---

# 228. DB Stores Metadata

存：

```text
catalog version/hash
run result
evidence refs
```

---

# 229. Acceptance Audit

至少：

```text
ACCEPTANCE_RUN_STARTED
ACCEPTANCE_SCENARIO_STARTED
ACCEPTANCE_SCENARIO_COMPLETED
ACCEPTANCE_RUN_COMPLETED
ACCEPTANCE_GATE_EVALUATED
ACCEPTANCE_WAIVER_APPROVED
ACCEPTANCE_REPORT_PUBLISHED
```

---

# 230. Evidence Retention

12F：

```text
RELEASE_CHANGE_AUDIT
```

级别。

---

# 231. Raw Logs/Video

可较短，

但：

```text
critical failure evidence
```

可提升 retention。

---

# 232. Frontend Acceptance Page

可新增：

```text
System / Acceptance
```

展示：

```text
ReleaseCandidate
Run
Scenario groups
PASS/FAIL/INDETERMINATE
Evidence
```

---

# 233. No Acceptance Score

禁止：

```text
97/100
```

---

# 234. Why

Q0 scenario failure不能被其他绿色场景抵消。

---

# 235. Scenario Detail

展示：

```text
preconditions
steps
assertions
evidence
failure classification
```

---

# 236. Release Page

显示：

```text
System Acceptance Gate
```

---

# 237. No “Mark Passed”

没有：

```text
manual PASS button
```

---

# 238. Waiver UI

如 policy允许：

```text
exact scenario
reason
risk
expiry
approver
```

---

# 239. Non-Waivable UI

明确：

```text
Cannot waive
```

---

# 240. Observability Metrics

建议：

```text
qsp_acceptance_runs_total{result}
qsp_acceptance_scenarios_total{group,result}
qsp_acceptance_gate_total{result}
qsp_acceptance_failures_total{classification,group}
qsp_acceptance_run_duration_seconds
```

---

# 241. No Scenario ID High Cardinality Metrics

可用：

```text
group
```

---

# 242. Alerts

CI/Release系统：

```text
SYSTEM_ACCEPTANCE_FAILED
SYSTEM_ACCEPTANCE_INDETERMINATE
SYSTEM_ACCEPTANCE_ARTIFACT_MISMATCH
SYSTEM_ACCEPTANCE_PRODUCTION_ENDPOINT_DETECTED
```

---

# 243. Not Production On-Call By Default

Acceptance CI alert：

```text
release engineering channel
```

---

# 244. Incident

如果 acceptance发现严重 safety defect：

可创建：

```text
development/release incident
```

但不等同生产 Incident。

---

# 245. Release Blocker

Q0 acceptance defect：

```text
Release blocked
```

直到：

```text
fix + regression scenario PASS
```

---

# 246. Regression Scenario

任何生产/acceptance发现的跨模块 defect：

应新增：

```text
scenario or assertion
```

防复发。

---

# 247. Scenario Debt

可以记录：

```text
SystemAcceptanceDebt
```

---

# 248. Debt Item

```text
missing scenario
manual-only scenario
unstable external scenario
```

---

# 249. Q0 Missing Scenario

默认：

```text
release blocked
```

---

# 250. No Permanent Q0 Manual-Only

---

# 251. Acceptance Runbook

Codex必须生成：

```text
docs/runbooks/SYSTEM-ACCEPTANCE.md
docs/runbooks/SYSTEM-ACCEPTANCE-FAILURE.md
docs/runbooks/ACCEPTANCE-ENVIRONMENT-RESET.md
docs/runbooks/ACCEPTANCE-UNKNOWN-ORDER.md
docs/runbooks/ACCEPTANCE-DR-DRILL.md
```

---

# 252. SYSTEM-ACCEPTANCE

至少：

```text
select ReleaseCandidate
verify artifact digests
bootstrap isolated environment
verify no production endpoints
seed fixtures
run required groups
collect evidence
evaluate gate
publish report
```

---

# 253. SYSTEM-ACCEPTANCE-FAILURE

至少：

```text
classify product/harness/environment/external/fixture
capture scenario evidence
do not rerun-until-green
reproduce exact artifact/fixture
fix
add regression assertion
new acceptance run
```

---

# 254. ACCEPTANCE-ENVIRONMENT-RESET

至少：

```text
tear down
remove DB/Redis state
clear fake external state
verify no production credential
recreate schema
seed known fixtures
verify expectedInitialStateHash
```

---

# 255. ACCEPTANCE-UNKNOWN-ORDER

至少：

```text
inject timeout-after-send
verify UNKNOWN
verify reservation
verify no second submit
run recovery
verify convergence
```

---

# 256. ACCEPTANCE-DR-DRILL

至少：

```text
backup
restore isolated
RECOVERY_MODE
lifecycle replay
market recovery
account reconciliation
order recovery
integrity
clock
Live disabled
```

---

# 257. Implementation Tasks

## Task 1 — Acceptance Core

实现：

```text
SystemAcceptanceCatalog
SystemAcceptanceScenario
AcceptanceRun
ScenarioResult
AcceptanceGate
EvidencePack
```

## Task 2 — Environment Bootstrap

Docker Compose/CI profile：

```text
unx exact artifact
unm exact artifact
PostgreSQL
Redis
FakeExchange
FakeMarket
FakeAI
FakeOIDC
```

## Task 3 — Production Guards

检测：

```text
production Exchange
production DB
production credentials
```

立即失败。

## Task 4 — Fixture Framework

实现：

```text
immutable fixture
seed
expected initial hash
reset
```

## Task 5 — Scenario Runner

实现：

```text
precondition
steps
typed waits
assertions
evidence
cleanup
```

## Task 6 — CrossModuleTrace

实现 correlation/causation evidence。

## Task 7 — Core Trading Scenarios

实现 GROUP-A。

## Task 8 — Recovery Scenarios

实现 GROUP-B。

## Task 9 — Research/Evolution Scenarios

实现 GROUP-C。

## Task 10 — Governance/Security Scenarios

实现 GROUP-D。

## Task 11 — Release/Go-Live Scenarios

实现 GROUP-E。

## Task 12 — DR/Integrity Scenarios

实现 GROUP-F。

## Task 13 — Operator UI E2E

实现 GROUP-G。

## Task 14 — Restart/Crash Harness

真实 container/process restart。

## Task 15 — Fault Injection

test-only failpoints。

## Task 16 — Evidence Collectors

Domain/DB/API/Audit/Metrics/Alert/UI。

## Task 17 — Acceptance Policy

required scenarios + non-waivable。

## Task 18 — Gate Integration

12E ReleaseCandidate消费 acceptance gate。

## Task 19 — 10F / 12P Integration

production acceptance/readiness引用 acceptance evidence。

## Task 20 — RBAC

扩展 12A。

## Task 21 — Persistence

Flyway + jOOQ metadata tables。

## Task 22 — Frontend

System Acceptance view。

## Task 23 — Observability

metrics/alerts。

## Task 24 — Runbooks

生成第 251 节文件。

## Task 25 — Tests Of Harness

验证 environment guards/scenario engine/evidence/gate。

---

# 258. Required Harness Tests

至少：

```text
exact artifact binding
wrong digest rejected
production endpoint detected
production credential rejected
fixture hash mismatch
reset state mismatch
scenario timeout
missing evidence
failed assertion
indeterminate source
catalog version mismatch
config drift during run
schema drift during run
duplicate run command
evidence hash tamper
required scenario skipped
non-waivable Q0
```

---

# 259. Test — Artifact Binding

候选：

```text
digest A
```

运行时：

```text
digest B
```

结果：

```text
run FAIL
```

---

# 260. Test — Production Endpoint Guard

Fake configuration误指：

```text
production Exchange
```

startup：

```text
hard fail
```

---

# 261. Test — Fixture Determinism

同：

```text
fixture version + seed
```

产生：

```text
same initial-state hash
```

---

# 262. Test — Missing Evidence

Required assertion执行完成但 evidence collector失败：

```text
scenario INDETERMINATE
```

---

# 263. Test — Required Scenario Skipped

Acceptance Gate：

```text
not PASS
```

---

# 264. Test — Q0 Waiver

non-waivable scenario：

```text
waiver rejected
```

---

# 265. Test — Restart Really Restarts

验证：

```text
process generation changes
```

不是 bean/context fake restart。

---

# 266. Test — Redis Loss

PostgreSQL authoritative state unchanged。

---

# 267. Test — Live Safety

所有 acceptance Live-like场景：

```text
ExecutionGateway = Fake
```

architecture/runtime guard双重证明。

---

# 268. Test — AI Deny

AI_SESSION对所有 production authority command：

```text
DENY
```

---

# 269. Test — Secret Sentinel

EvidencePack：

```text
contains no secret sentinel
```

---

# 270. Test — Frontend Backend Real Integration

Playwright场景：

```text
no mocked API
```

---

# 271. Test — SSE

真实：

```text
backend event
→ SSE
→ Pinia/UI
```

---

# 272. Test — UI Unknown State

UNKNOWN/STALE/INDETERMINATE：

```text
not green
```

---

# 273. Test — Acceptance Gate Persistence

Run完成：

```text
immutable result
```

不能手改 PASS。

---

# 274. Test — New Artifact Invalidates Old Acceptance

同 source commit重新 build但 digest不同：

```text
old acceptance evidence incompatible
```

---

# 275. Test — New Catalog Version

旧 run仍历史可解释，

新 Release需按 active catalog。

---

# 276. Test — Report Reproducibility

同 run metadata/evidence refs：

```text
same report hash
```

---

# 277. System Acceptance Report

```text
SystemAcceptanceReport
├── releaseCandidate
├── artifactDigests
├── environmentFingerprint
├── catalogVersion
├── scenarioGroupSummary
├── scenarioResults
├── failedAssertions
├── indeterminateItems
├── waiverRefs
├── evidencePackHash
├── gateResult
└── generatedAt
```

---

# 278. Report Formats

至少：

```text
JSON
Markdown
```

---

# 279. Report Is Immutable

---

# 280. No Secrets In Report

---

# 281. Release Gate Required Evidence

最终至少：

```text
QualityGate PASS
SupplyChainGate PASS
required PerformanceGate acceptable
SystemAcceptanceGate PASS
```

---

# 282. Gate Composition

不计算：

```text
overall score
```

而是：

```text
all required gates must satisfy policy
```

---

# 283. ReleaseCandidate State

建议：

```text
VALIDATING
READY
```

之间加入 acceptance要求，

但不必新增状态，按 12E现有模型映射。

---

# 284. System Acceptance Gate Cannot Promote Release Automatically

它只提供：

```text
evidence
```

Release approval仍 Human governance。

---

# 285. First Production Launch

12P initial live可以要求：

```text
most recent SystemAcceptanceGate PASS
```

且 artifact一致。

---

# 286. Post-Deployment Reenable

如果 artifact未变：

可复用 static acceptance evidence，

但 12P dynamic evidence必须刷新。

---

# 287. Acceptance Evidence Freshness

通常：

```text
artifact-bound
```

不按小时自然过期。

---

# 288. External Testnet Evidence

可有 freshness。

---

# 289. Scenario Catalog Change

新的 active required scenario：

旧 artifact如要新 release：

必须：

```text
run new acceptance
```

---

# 290. Regression Policy

任何 Q0 bug：

```text
must add/strengthen acceptance scenario
```

如果 defect跨模块。

---

# 291. No Overlapping Duplication

如果 defect纯 module local：

```text
12K unit/integration regression
```

即可。

跨模块才加 13A。

---

# 292. Acceptance Runtime Limits

场景执行受：

```text
max total duration
max parallel environments
max artifact size
max log capture
```

policy控制。

---

# 293. No Infinite Wait

---

# 294. Acceptance Data Cleanup

run结束：

```text
destroy isolated environment
```

---

# 295. Failed Run Preservation

可保留：

```text
DB snapshot / container logs
```

短期 debug，

按 retention。

---

# 296. Environment Snapshot

若保留：

必须：

```text
test-only
secret-safe
```

---

# 297. Acceptance Provenance

运行 itself应记录：

```text
scenario runner version
CI workflow
runner image
tool versions
```

---

# 298. No Acceptance From Developer Laptop For Production Release

正式 production release gate：

```text
approved CI/staging acceptance runner
```

---

# 299. Local System Acceptance

仅：

```text
developer pre-check
```

---

# 300. CI System Acceptance

可做：

```text
subset
```

---

# 301. Staging Acceptance

正式 ReleaseCandidate：

```text
full required catalog
```

---

# 302. DRILL_ENVIRONMENT

用于：

```text
restore / DR / incident drills
```

---

# 303. Scenario Runtime Config

每 scenario使用：

```text
typed config override
```

但必须：

```text
recorded
```

---

# 304. No Hidden Environment Variable Override

---

# 305. Config Override Scope

只：

```text
scenario environment
```

---

# 306. Safety Ceiling Preserved

不能为了测试：

```text
disable safety ceiling
```

---

# 307. Test-Only Dangerous State

如 corruption injection：

必须：

```text
acceptance-only component
```

---

# 308. Package Boundary

`src/test` / dedicated acceptance module：

不能进入 production image。

---

# 309. CI Artifact Check

验证：

```text
acceptance harness/failpoint injector
```

不进入 production runtime artifact。

---

# 310. Acceptance Dependencies

Gatling/JUnit/Playwright等：

```text
test-only
```

---

# 311. Frontend Test Hooks

如需要：

```text
data-testid
```

可以进入 production UI，

但不得暴露 test mutation能力。

---

# 312. System Acceptance API

建议只提供只读治理元数据：

```text
GetAcceptanceRunQuery
ListAcceptanceRunsQuery
GetAcceptanceScenarioResultQuery
GetSystemAcceptanceGateQuery
GetAcceptanceReportQuery
```

---

# 313. Triggering Acceptance

主要由：

```text
CI / scripts
```

不是 production UI。

---

# 314. No “Run Acceptance Against Arbitrary URL”

禁止。

---

# 315. Environment Registry

允许 target：

```text
pre-approved acceptance environment IDs
```

---

# 316. Acceptance Runner Identity

使用：

```text
SYSTEM_ACCEPTANCE_RUNNER
```

---

# 317. Permissions

只在 acceptance environment。

---

# 318. No Production Permissions

---

# 319. System Acceptance Audit

最终可回答：

```text
who/what executed
which artifact
which scenarios
which environment
what failed
what evidence
```

---

# 320. Operational Handoff

System Acceptance PASS后：

```text
release engineering
```

取得 evidence，

而不是自动：

```text
Production Deployment
```

---

# 321. Acceptance Failure Blocking

Release不能：

```text
ignore failed Q0 scenario and deploy anyway
```

除非规格明确允许 waiver；V1 Q0默认不可。

---

# 322. Testnet Only Failure

如果 optional testnet：

可以：

```text
INDETERMINATE external evidence
```

由 policy决定是否阻断。

---

# 323. Fake-Based Core Must Always Run

---

# 324. No “External Was Down So Skip Recovery”

---

# 325. Acceptance Scenario Documentation

每个 scenario代码旁必须说明：

```text
purpose
spec refs
preconditions
steps
assertions
failure semantics
```

---

# 326. Scenario Naming

正式：

```text
E2E-<DOMAIN>-<NNN>
```

---

# 327. Scenario Version

单独字段，

不要把版本塞进 ID。

---

# 328. Acceptance Catalog Hash

canonical sorted：

```text
scenario IDs + versions + hashes
```

---

# 329. Report Must Show Catalog Hash

---

# 330. Required Runbooks Presence

Acceptance itself检查：

```text
relevant runbooks exist
```

---

# 331. Documentation Drift

如果 API/behavior变但 acceptance scenario仍旧：

Quality review需更新。

---

# 332. Acceptance Debt Review

Release review显示：

```text
open Q1/Q2 acceptance debt
```

---

# 333. No Hidden Deferred Q0

---

# 334. Initial System Acceptance Milestone

Codex第一阶段至少完成：

```text
Core BUY
Core SELL
UNKNOWN recovery
Market gap
Private stream gap
Redis loss
Restart OPEN Position
Risk block
Kill Switch/Re-arm
Backtest determinism
Promotion no-Live
AI deny
API idempotency
Deployment exact digest
Backup/Restore
Go-Live simulated
```

---

# 335. Second Expansion

随后补：

```text
partial fills
DR
privacy restore
config drift
job fencing
operator UI full flows
```

---

# 336. Implementation Order

推荐：

```text
1. environment
2. harness
3. evidence
4. core trading
5. recovery
6. research/promotion
7. governance
8. DR
9. UI
10. release integration
```

---

# 337. No Big-Bang Harness

先让：

```text
one BUY scenario
```

完整可跑，

再扩展。

---

# 338. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Acceptance Environment:
- topology:
- exact artifacts:
- PostgreSQL:
- Redis:
- FakeExchange:
- FakeMarket:
- FakeAI:
- FakeOIDC:
- production guards:

Environment Fingerprint:
- artifact hashes:
- runtime versions:
- config:
- schema:
- fake versions:

Scenario Catalog:
- catalog version:
- catalog hash:
- required Q0:
- required Q1:

Harness:
- preconditions:
- fixture reset:
- steps:
- typed waits:
- assertions:
- evidence:
- timeouts:
- failpoints:
- restart/crash:

Core Trading:
- BUY:
- SELL:
- HOLD:
- NO_CAPITAL:
- partial fill:
- partial exit:
- dust:

Recovery:
- UNKNOWN:
- private stream gap:
- Market gap:
- Redis loss:
- restart:
- Clock unsafe:
- Integrity critical:
- Risk:
- Kill/Re-arm:

Research:
- Backtest:
- Experiment:
- Walk-Forward:
- Shadow:
- Promotion:
- AI boundaries:

Governance:
- API idempotency:
- Job fencing:
- Config drift:
- Supply chain:
- Security/RBAC:
- Secrets:

Release / Go-Live:
- deployment:
- readiness:
- simulated Go-Live:
- abort:
- no forced first trade:

DR:
- backup/restore:
- lifecycle replay:
- full DR:
- incident:

Frontend:
- real backend:
- SSE:
- UNKNOWN/STALE/INDETERMINATE:
- operator flows:

Evidence:
- CrossModuleTrace:
- ScenarioEvidence:
- EvidencePack:
- report hashes:

Acceptance Gate:
- required scenarios:
- non-waivable:
- PASS/FAIL/INDETERMINATE:
- ReleaseCandidate integration:

Persistence:
- ...

RBAC:
- ...

Observability:
- ...

Runbooks:
- SYSTEM-ACCEPTANCE.md
- SYSTEM-ACCEPTANCE-FAILURE.md
- ACCEPTANCE-ENVIRONMENT-RESET.md
- ACCEPTANCE-UNKNOWN-ORDER.md
- ACCEPTANCE-DR-DRILL.md

Verification:
- mvn test
- mvn verify
- acceptance core
- Playwright system E2E
- full acceptance catalog

Changed files:
- ...

Deferred:
- production real-money acceptance
- multi-region active-active acceptance
- full browser farm
- continuous production chaos
- automatic Go-Live
- profitability acceptance
- full vendor certification

TODO:
- ...

Blockers:
- ...
```

---

# 339. Acceptance Criteria

完成后必须满足：

1. Unit ≠ Integration。
2. Integration ≠ E2E。
3. E2E ≠ System Acceptance。
4. System Acceptance ≠ Production Acceptance。
5. System Acceptance ≠ Readiness Review。
6. PASS ≠ Live Enabled。
7. PASS ≠ profitable。
8. RC ≠ ProductionRelease。
9. acceptance env ≠ production。
10. Fake Exchange ≠ production Binance。
11. Testnet ≠ production。
12. synthetic market ≠ historical evidence。
13. historical dataset ≠ live market。
14. happy path ≠ accepted system。
15. UI PASS ≠ domain integrity。
16. domain integrity ≠ recovery。
17. recovery ≠ DR。
18. scenario coverage ≠ code coverage。
19. evidence ≠ Human approval。
20. exact artifact binding完成。
21. source revision binding完成。
22. config/schema/catalog/fixture hashes绑定。
23. isolated non-prod environment。
24. no production order。
25. no production credential。
26. no production DB mutation。
27. no developer-local truth。
28. exact release artifact reused。
29. no rebuild after gate。
30. domain state assertions完成。
31. authoritative DB evidence完成。
32. critical UI state完成。
33. governed actions audit完成。
34. failure/recovery completed。
35. restart behavior completed。
36. idempotency completed。
37. UNKNOWN not green。
38. restrictions reduce permission。
39. no auto re-arm。
40. Redis loss no fact loss。
41. AI boundary完成。
42. missing required evidence not PASS。
43. failed required scenario blocks。
44. indeterminate required not PASS。
45. manual override cannot rewrite PASS。
46. acceptance architecture完成。
47. environment types完成。
48. topology完成。
49. optional testnet semantics完成。
50. exact backend/frontend artifacts完成。
51. acceptance config semantics完成。
52. no production secret。
53. environment fingerprint完成。
54. deterministic reset完成。
55. isolated DB/env完成。
56. controllable clock完成。
57. scenario catalog完成。
58. scenario model完成。
59. categories/risk classes完成。
60. required Q0/Q1 policy完成。
61. results完成。
62. AcceptanceRun完成。
63. policy version完成。
64. typed preconditions完成。
65. immutable fixtures完成。
66. fixture types完成。
67. typed steps完成。
68. no arbitrary shell。
69. typed assertions完成。
70. domain-first assertion完成。
71. CrossModuleTrace完成。
72. canonical trading chain完成。
73. E2E-LIVE-BUY完成。
74. BUY assertions完成。
75. duplicate buy protection完成。
76. E2E-LIVE-SELL完成。
77. SELL assertions完成。
78. HOLD完成。
79. NO_CAPITAL完成。
80. partial fill完成。
81. partial exit完成。
82. dust完成。
83. UNKNOWN Order完成。
84. private stream gap完成。
85. Market gap完成。
86. Redis loss完成。
87. restart open Position完成。
88. restart UNKNOWN完成。
89. Clock unsafe完成。
90. Integrity critical完成。
91. Risk limit完成。
92. Kill switch完成。
93. Re-arm完成。
94. Backtest完成。
95. Experiment完成。
96. Walk-Forward完成。
97. Shadow完成。
98. Promotion完成。
99. stale Promotion完成。
100. AI Research完成。
101. AI production deny完成。
102. API idempotency完成。
103. Job fencing完成。
104. Config drift完成。
105. Deployment完成。
106. Supply Chain完成。
107. simulated Go-Live完成。
108. Go-Live abort完成。
109. backup/restore完成。
110. privacy restore完成。
111. DR完成。
112. Incident完成。
113. observability blindness完成。
114. Security/RBAC完成。
115. secret leak完成。
116. readiness unknown完成。
117. scenario groups完成。
118. operator UI group完成。
119. UNKNOWN/STALE/INDETERMINATE UI完成。
120. execution layers完成。
121. fixture setup test-only完成。
122. no production fixture endpoint。
123. scenario runner完成。
124. bounded timeouts。
125. no bare sleep。
126. event correlation完成。
127. evidence collectors完成。
128. evidence minimization完成。
129. evidence pack完成。
130. acceptance gate完成。
131. PASS/FAIL/INDETERMINATE semantics完成。
132. non-waivable Q0完成。
133. waiver governance完成。
134. failure classification完成。
135. harness/environment failure semantics完成。
136. scenario versioning完成。
137. traceability完成。
138. missing Q0 trace blocks。
139. no giant mega-scenario。
140. scenario independence完成。
141. deterministic seeds完成。
142. real restart完成。
143. real Redis restart完成。
144. isolated DB restore完成。
145. crash harness完成。
146. failpoints完成。
147. failpoints absent in prod。
148. acceptance profile不弱化safety。
149. production endpoint startup guard完成。
150. FakeExchange完整能力完成。
151. FakeMarket完整能力完成。
152. FakeAI/FakeOIDC完成。
153. real frontend/backend Playwright完成。
154. no mocked API in system UI tests。
155. SSE E2E完成。
156. backend deny同时验证。
157. DB evidence repo完成。
158. no manual DB edit except typed corruption injector。
159. observability acceptance完成。
160. alert delivery完成。
161. audit acceptance完成。
162. security acceptance完成。
163. secret-safe evidence完成。
164. supply-chain runtime identity完成。
165. config/clock/integrity integration完成。
166. no perf claim from E2E duration。
167. run order完成。
168. fast-fail conditions完成。
169. continue-on-failure policy完成。
170. dependencies explicit。
171. reset between groups完成。
172. ReleaseCandidate exact binding完成。
173. rebuild invalidates old acceptance。
174. run config drift → INDETERMINATE。
175. optional testnet完成。
176. no production exchange acceptance。
177. manual drills structured。
178. manual not replace Q0 automation。
179. 12K/13A distinction完成。
180. 12E integration完成。
181. 10F integration完成。
182. 12P integration完成。
183. acceptance PASS not Go-Live。
184. RBAC完成。
185. Human-only policy/waiver完成。
186. CI SYSTEM run rights完成。
187. AI boundary完成。
188. persistence完成。
189. code-defined scenario catalog完成。
190. audit完成。
191. retention完成。
192. frontend acceptance page完成。
193. no acceptance score。
194. no mark-passed button。
195. waiver UI完成。
196. metrics完成。
197. no high-cardinality scenario labels。
198. alerts完成。
199. Q0 release blocker完成。
200. regression scenario policy完成。
201. acceptance debt治理完成。
202. no permanent Q0 manual-only。
203. runbooks完成。
204. harness tests完成。
205. artifact mismatch test完成。
206. production endpoint guard test完成。
207. fixture deterministic test完成。
208. missing evidence test完成。
209. skipped required scenario test完成。
210. non-waivable test完成。
211. real restart test完成。
212. Redis authority test完成。
213. Fake execution safety test完成。
214. AI deny test完成。
215. secret sentinel test完成。
216. frontend real integration test完成。
217. SSE test完成。
218. UI unknown-state test完成。
219. immutable gate persistence test完成。
220. new artifact invalidation test完成。
221. catalog versioning test完成。
222. report reproducibility完成。
223. report JSON/Markdown完成。
224. no secrets in report。
225. gate composition完成。
226. no automatic release promotion。
227. initial launch acceptance evidence完成。
228. external evidence freshness完成。
229. Q0 regression policy完成。
230. runtime limits完成。
231. no infinite wait。
232. cleanup完成。
233. failed run preservation policy完成。
234. acceptance provenance完成。
235. no laptop production acceptance。
236. CI/staging/drill environment roles完成。
237. typed scenario config overrides完成。
238. no hidden env override。
239. no safety ceiling disable。
240. test injectors not in production artifact。
241. test dependencies not runtime。
242. frontend test hooks safe。
243. read-only governance API完成。
244. no arbitrary target URL。
245. environment registry完成。
246. runner identity完成。
247. no production permissions。
248. operational handoff完成。
249. release cannot ignore Q0 failure。
250. Fake-based core always run。
251. scenario docs/spec refs完成。
252. naming/version完成。
253. catalog hash完成。
254. runbook presence check完成。
255. initial milestone scenarios完成。
256. `mvn test`通过。
257. `mvn verify`通过。
258. Playwright system E2E通过。
259. full required acceptance catalog通过。

---

# 340. Final Constraint

QSP System Acceptance 必须始终遵循：

```text
Exact ReleaseCandidate Artifact
→ Isolated Acceptance Environment
→ Deterministic Fixtures
→ Versioned Acceptance Scenario
→ Cross-Module Execution
→ Domain / DB / Audit / UI Assertions
→ Failure / Recovery Validation
→ Evidence Pack
→ SystemAcceptanceGate
→ Release Evidence
```

核心交易 acceptance 必须证明：

```text
Closed Kline
→ Indicator
→ Signal
→ Edge
→ Decision
→ Intent
→ Eligibility
→ Risk
→ ExecutionRequest
→ Job
→ FakeExchange
→ Fill
→ Position
→ Portfolio
→ Integrity
→ UI / Audit
```

核心 recovery acceptance 必须证明：

```text
ambiguous / missing / duplicate / restart
→ no duplicate economic effect
→ authoritative recovery
→ deterministic convergence
→ no auto permission increase
```

绝不：

```text
all unit tests PASS
→ assume system accepted
```

绝不：

```text
HTTP 200
→ assume business flow correct
```

绝不：

```text
UI looks correct
→ assume financial state correct
```

绝不：

```text
acceptance environment
→ connect production trading account
```

绝不：

```text
staging artifact tested
→ rebuild same commit for release
```

绝不：

```text
UNKNOWN Order scenario
→ send second Order
```

绝不：

```text
Redis loss
→ recover authority from Redis
```

绝不：

```text
AI Research
→ cross production authority boundary
```

绝不：

```text
required scenario missing/INDETERMINATE
→ PASS
```

绝不：

```text
SystemAcceptanceGate PASS
→ Enable Live
```

必须始终成立：

```text
SystemAcceptanceCatalog
= versioned cross-module acceptance contract

SystemAcceptanceScenario
= bounded reproducible end-to-end behavior definition

AcceptanceEnvironment
= isolated non-production system topology

ScenarioFixture
= immutable deterministic initial state

ScenarioAssertion
= machine-verifiable expected system behavior

CrossModuleTrace
= causal evidence across modules

ScenarioEvidence
= immutable evidence for one acceptance scenario

AcceptanceRun
= execution of exact catalog against exact release artifact

SystemAcceptanceEvidencePack
= immutable release-candidate system evidence

SystemAcceptanceGate
= release-gating evaluation over required scenarios

ProductionAcceptance
= separate production-environment acceptance

ProductionReadinessReview
= separate current-production readiness governance

Go-Live
= separate Human-approved production permission increase
```

只有当 QSP 能明确回答：

```text
这个 System Acceptance 到底跑的是哪个 artifact digest？
环境里有没有任何 production credential 或 production endpoint？
一个 Closed Kline 如何一路对应到最终 Order / Fill / Position？
同一个 Kline重复投递为什么不会买两次？
Order已被Exchange接受但response丢失时为什么不会再下第二单？
Redis完全丢失后 authoritative state为什么仍然正确？
进程在UNKNOWN Order状态崩溃后为什么能继续Recovery？
Backtest、Experiment、Walk-Forward、Shadow的lineage能否完整闭环？
Promotion后为什么不会自动打开Live？
AI为什么无法调用任何production authority？
Restore旧Backup后privacy lifecycle action为什么不会“复活”？
Deployment为什么仍然保持Live disabled？
模拟Go-Live时为什么必须先ARM Guard再ENABLE Live？
系统验收通过以后为什么仍然不能直接认为production可以开单？
```

QSP 才具备从“模块都实现了”跨越到“整个量化交易平台作为一个 Release Candidate 已完成系统级闭环验证”的工程能力。
