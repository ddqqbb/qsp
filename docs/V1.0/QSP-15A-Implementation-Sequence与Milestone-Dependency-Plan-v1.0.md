# QSP-15A Implementation Sequence 与 Milestone Dependency Plan v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Implementation Planning Specification  
> **Version**: v1.0  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Purpose**: 将 QSP-00 ～ QSP-14Q 的正式设计规格重组为可执行、可验收、不可越级的实施里程碑。  
> **Important**: 本文只定义实施顺序、依赖、阶段出口与 Codex 执行边界，不替代任何领域规格。

---

# 1. Objective

QSP 已完成从项目基线、Market、Strategy Runtime、Portfolio/Trading、Backtest、Experiment、Walk-Forward、Shadow、Promotion、Live、AI Research、Production Governance、System Acceptance、Operator Console 到 Frontend Governance 的完整设计展开。

进入编码阶段后，最大风险不再是“缺少设计”，而是：

```text
实现顺序错误
依赖倒置
临时捷径进入正式代码
后期模块提前依赖尚未建立的 authority
Live 能力过早出现
UI 先于后端 authority
AI 先于 deterministic data
Backtest 独立于 Strategy Runtime
Paper 与 Live 各写一套逻辑
Acceptance 最后补
Security / Migration 最后补
```

本规格将正式实施主线固定为：

```text
M0 Repository & Build Baseline
→ M1 Architecture & Persistence Foundation
→ M2 Market Data Foundation
→ M3 Deterministic Strategy Runtime
→ M4 Portfolio / Trading Core
→ M5 Paper Trading End-to-End
→ M6 Historical Replay / Backtest
→ M7 Experiment / Walk-Forward
→ M8 Shadow Evaluation
→ M9 Promotion Governance
→ M10 Live Safety Foundation
→ M11 Controlled Live Execution
→ M12 AI Research / Evolution
→ M13 Production Governance Foundation
→ M14 Operator Console Core
→ M15 System Acceptance / Release Evidence
→ M16 Production Readiness & Go-Live Drill
```

每个 Milestone 必须遵循：

```text
Entry Conditions
→ Implementation Scope
→ Mandatory Tests
→ Mandatory Evidence
→ Exit Gate
```

只有 Exit Gate 满足后，后续 Milestone 才可以把它当成稳定依赖。

---

# 2. Fundamental Separation

必须永久成立：

```text
Document Order
≠ Implementation Order

Specification Exists
≠ Implementation Exists

Implementation Exists
≠ Test Coverage Exists

Tests Pass
≠ Milestone Complete

Milestone Complete
≠ Production Ready

Production Ready
≠ Live Enabled

Frontend Exists
≠ Backend Authority Exists

API Exists
≠ Domain Model Complete

Database Table Exists
≠ Domain Invariant Enforced

Paper Works
≠ Live Safe

Backtest Works
≠ Replay Deterministic

Backtest PASS
≠ Strategy Robust

Experiment Best Return
≠ Champion

Shadow PASS
≠ Promotion Approved

Promotion Approved
≠ Live Enabled

Live Code Exists
≠ Live Feature Enabled

AI Proposal Exists
≠ Candidate Validated

Candidate Validated
≠ Promotion Approved

Operator Console Exists
≠ Governance Complete

Acceptance Tests Exist
≠ Coverage Complete

Coverage Complete
≠ Release Validation PASS

Release Validation PASS
≠ Release Approval

Release Approval
≠ Deployment

Deployment
≠ Production Acceptance

Production Acceptance
≠ Production Readiness

Production Readiness
≠ Go-Live Approval

Go-Live Approval
≠ Live Enabled
```

---

# 3. Implementation Principles

实施阶段统一遵循：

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

严禁“先能跑、以后再补 correctness”的实现方式进入正式主线。

---

# 4. Dependency Model

## 4.1 Hard Dependency

定义：

```text
没有该上游能力时，
下游实现必然复制、绕过或破坏其 authority。
```

例如：

```text
Live Execution
hard-depends on Order / Fill / Position / Capital / Recovery
```

## 4.2 Soft Dependency

定义：

```text
下游可先实现 interface / shell / read-only projection，
但不能假装上游 business authority 已存在。
```

例如：

```text
Operator Console route shell
soft-depends on later backend resources
```

## 4.3 No Temporary Authority

禁止以下“临时方案”：

```text
temporary balance calculation in frontend
temporary strategy logic in controller
temporary fake Fill creator
temporary localStorage workflow authority
temporary hardcoded exchange precision
temporary direct wall-clock access in business code
temporary Redis source-of-truth
```

---

# 5. Milestone State

统一：

```text
NOT_STARTED
IN_PROGRESS
BLOCKED
READY_FOR_REVIEW
ACCEPTED
SUPERSEDED
```

`ACCEPTED` 仅表示该 Milestone 的 Exit Criteria 满足，不表示生产 Ready。

每个 Milestone 的 Completion Evidence 至少必须包含：

```text
source revision
implemented specifications
implemented requirements
test results
architecture checks
migration state
known limitations
deferred work
blockers
```

Codex 自己只能把 Milestone 标成：

```text
READY_FOR_REVIEW
```

最终 `ACCEPTED` 由正式 review/process 决定。

---

# 6. M0 — Repository & Build Baseline

## Goal

建立全部后续工作的可重复工程基础。

## Source Specs

重点：

```text
QSP-00
QSP-12N
QSP-14Q
```

## Scope

建立：

```text
qsp/
├── unm/
├── unx/
├── docker/
├── docs/
├── scripts/
├── AGENTS.md
├── PROJECT_STATUS.md
├── README.md
└── .gitignore
```

Backend baseline：

```text
Java 25 LTS
Spring Boot 4.1.1
Spring Modulith 2.1.1
Maven
jOOQ
Flyway
PostgreSQL 18.x
Redis 8.x
JUnit 5
Testcontainers
Actuator
Micrometer
```

Frontend baseline：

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

必须固定最小 CI：

```text
mvn test
mvn verify
frontend lint
frontend typecheck
frontend unit tests
frontend production build
```

## Non-Goals

M0 不实现：

```text
Market gateway
Strategy
Trading
Backtest
AI
Live exchange side effect
```

## Exit Criteria

必须满足：

```text
clean checkout
→ deterministic build
→ PostgreSQL/Redis test environment available
→ backend starts
→ frontend starts
→ CI baseline green
```

---

# 7. M1 — Architecture & Persistence Foundation

## Goal

建立所有业务模块共享、但不拥有业务语义的底层结构。

## Source Specs

```text
QSP-01
QSP-12I
QSP-12M
QSP-12N
```

## Scope

建立模块：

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
infrastructure
common
```

每模块：

```text
api/
application/
domain/
internal/
```

必须建立 architecture tests，阻止：

```text
cross-module internal access
circular dependencies
controller business logic
domain → infrastructure/framework leakage
```

同时建立：

```text
QspClock
ProductionClock
TestClock
BigDecimal / NUMERIC policy
decimal JSON string policy
Flyway
jOOQ generation
repository boundaries
transaction conventions
requestId / correlationId
canonical API errors
cursor pagination primitives
Idempotency infrastructure baseline
```

必须固定：

```text
PostgreSQL = source of truth
Redis = rebuildable only
```

并禁止：

```text
network call inside DB transaction
```

## Exit Criteria

```text
Modulith boundary tests PASS
Flyway baseline PASS
PostgreSQL Testcontainers PASS
QspClock tests PASS
decimal serialization PASS
API error/request context PASS
```

---

# 8. M2 — Market Data Foundation

## Goal

建立可信的 Closed Kline 输入层。

## Source Specs

```text
QSP-03A
QSP-03B
QSP-03C
QSP-03D
QSP-03E
```

## Scope

实现：

```text
MarketInstrument
Timeframe
Kline
KlineState
MarketGateway
Binance Spot REST history
Binance Spot WebSocket realtime
Kline persistence
Closed Kline event
gap detection
recovery
Market Readiness
```

V1 首个配置：

```text
BTCUSDT
15m
```

但 domain model 不得绑定 BTC。

核心不变量：

```text
IN_PROGRESS → CLOSED
```

单向。

Kline identity：

```text
(symbol, interval, openTime)
```

必须幂等。

Recovery 必须覆盖：

```text
disconnect
duplicate
out-of-order
REST + WS overlap
gap
reconnect
late event
```

Recovery replay 必须带 provenance，使后续可以区分：

```text
Recovery Replay Edge
≠ Fresh Live Trigger
```

## Mandatory Tests

至少：

```text
duplicate WS Kline
REST/WS overlap
out-of-order
gap recovery
reconnect
closed event exactly once
PostgreSQL restart
Redis loss
```

## Exit Criteria

必须可重复证明：

```text
historical load
→ live closed Kline
→ gap recovery
→ durable idempotent history
→ authoritative readiness
```

---

# 9. M3 — Deterministic Strategy Runtime

## Goal

建立同一套 runtime 供：

```text
Live
Paper
Backtest
Shadow
Experiment
```

复用。

## Source Specs

```text
QSP-04A
QSP-04B
QSP-04C
QSP-04D
QSP-04E
```

## Core Chain

```text
Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ Strategy Runtime
→ StrategyDecision
```

## Runtime Requirements

必须：

```text
deterministic
I/O-free
clock-injected
ConfigSnapshot-bound
StrategyVersion-bound
RuntimeRevision-bound
```

V1 indicators：

```text
EMA
SMA
RSI
MACD
Volume MA
Volume Ratio
Taker Buy Ratio
ATR
Recent High/Low
Price Change
```

Indicator 状态：

```text
READY
NOT_READY
FAILED
```

Signal：

```text
GREEN
RED
NEUTRAL
score [-1,1]
```

Signal Edge：

```text
RED → GREEN = BUY_TRIGGER
NEUTRAL → GREEN = BUY_TRIGGER
GREEN → RED = SELL_CANDIDATE
GREEN → GREEN = no edge
first observation = no edge
```

StrategyDecision 必须保留：

```text
source Kline
StrategyVersion
ConfigHash
RuntimeRevision
Indicator snapshot
Signal
Edge
ReasonCodes
decisionAt
```

## Mandatory Tests

```text
same input / same config / same runtime → same decision
indicator warmup
indicator failure
first observation
all edge transitions
recovery replay
no I/O dependency
```

## Exit Criteria

给定 frozen historical input：

```text
run N times
→ logically equivalent decisions
```

必须成立。

---

# 10. M4 — Portfolio / Trading Core

## Goal

建立不依赖真实 Exchange side effect 的金融 authority。

## Source Specs

```text
QSP-05A
QSP-05B
QSP-05C
QSP-05D
QSP-05F
```

## Scope

实现：

```text
Portfolio
Capital
Position
TradingIntent
TradeEligibility
Capital Reservation
ExecutionRequest
Order
Fill
Fee
PnL
Profit Exit
```

Position 至少：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
CLOSED
CANCELLED
FAILED
```

Order 必须支持：

```text
partial fill
cancel after partial
UNKNOWN
recovery metadata
```

Fill 必须：

```text
immutable
idempotent
actual fee authoritative
```

PnL：

```text
AcquisitionCost = BuyQuoteAmount + BuyFeeQuoteValue

NetSellIncome = SellQuoteAmount - SellFeeQuoteValue

NetProfit = NetSellIncome - ReleasedAcquisitionCost

NetProfitRate = NetProfit / AcquisitionCost
```

Capital：

```text
CostBasisCapital
= available + frozen + positionCapital

CostBasisCapital
= initialCapital + realizedPnL

Equity
= CostBasisCapital + unrealizedPnL
```

Capital Reservation 必须原子。

必须始终保持：

```text
BUY_TRIGGER ≠ Order
SELL_CANDIDATE ≠ Sell
```

Exit modes：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

## Mandatory Tests

```text
capital reservation concurrency
10 independent positions
partial fill
cancel after partial
multi-fee
position cost basis
realized PnL
unrealized PnL
dust handling
NO_CAPITAL
profit conditions
signal + profit
trailing exit
```

## Exit Criteria

仅通过 domain/application tests 即可证明：

```text
Decision
→ Intent
→ Eligibility
→ Reservation
→ Order / Fill accounting
→ Position
→ PnL
```

正确。

---

# 11. M5 — Paper Trading End-to-End

## Goal

第一次打通完整交易链，但不产生真实 Exchange side effect。

## Source Specs

```text
QSP-05E
```

硬依赖：

```text
M2
M3
M4
```

实现：

```text
ExecutionGateway
PaperExecutionGateway
```

正式链：

```text
Closed Kline
→ Indicators
→ Signal
→ Edge
→ Decision
→ TradingIntent
→ Eligibility
→ Reservation
→ Paper Order
→ Paper Fill
→ Position
→ PnL
```

禁止：

```text
paper-specific direct portfolio mutation
```

Paper fee 可使用配置：

```text
feeRate
```

模拟。

必须保持：

```text
LIVE_TRADING_ENABLED=false
```

## Exit Criteria

完成第一条：

```text
deterministic Paper E2E demo
```

并覆盖：

```text
BUY_TRIGGER
open Position
NO_CAPITAL
profit exit
signal + profit
trailing exit
independent positions
```

---

# 12. M6 — Historical Replay / Backtest

## Goal

证明同一 Strategy Runtime 可在历史时间执行。

## Source Specs

```text
QSP-06A
QSP-06B
QSP-06C
QSP-06D
```

实现：

```text
HistoricalDataset
ReplayClock
BacktestExecutionSimulator
BacktestRunner
BacktestMetrics
BacktestEvaluator
```

HistoricalDataset 必须拥有 immutable identity：

```text
instrument
interval
time range
provenance
hash
```

ReplayClock 必须独立于 wall clock。

Backtest 必须走：

```text
same Strategy Runtime
same ExecutionGateway abstraction
```

严禁：

```text
backtestStrategy.evaluate()
```

复制 production runtime。

相同：

```text
Dataset
StrategyVersion
ConfigSnapshot
RuntimeRevision
SimulatorRevision
```

必须得到相同 economic result。

必须测试：

```text
no future Kline access
```

## Exit Criteria

```text
Paper / Replay share runtime
Backtest deterministic
Metrics backend-authoritative
```

全部成立。

---

# 13. M7 — Experiment / Walk-Forward

## Goal

建立候选研究与 OOS 稳健性验证。

## Source Specs

```text
QSP-07A
QSP-07B
QSP-08A
QSP-08B
QSP-08C
```

实现：

```text
ParameterSpace
Experiment
ExperimentRun
CandidateEvaluation
WalkForwardPlan
WalkForwardRunner
OOS aggregation
RobustnessEvaluator
```

ParameterSpace 必须 typed。

禁止：

```text
arbitrary JSON mutation
```

Candidate 只是：

```text
research candidate
```

不是 Champion。

Walk-Forward 必须保持：

```text
IS ≠ OOS
```

所有 OOS window 都必须保留，包括失败/负结果。

## Exit Criteria

必须可以证明：

```text
ParameterSpace
→ Experiment
→ Candidate
→ Walk-Forward OOS
→ Robustness Evidence
```

---

# 14. M8 — Shadow Evaluation

## Goal

在实时行情中验证 Candidate，但不产生 production order。

## Source Specs

```text
QSP-09A
QSP-09B
```

Shadow 必须使用：

```text
real-time closed market data
same Strategy Runtime
ShadowExecutionGateway
```

必须证明：

```text
Shadow
→ no Binance live order endpoint
```

记录：

```text
candidate
market context
simulated execution
metrics
evidence
```

允许比较：

```text
Champion vs Candidate
```

但不得自动选 winner。

## Exit Criteria

形成完整：

```text
Backtest
→ Walk-Forward
→ Shadow Evidence
```

---

# 15. M9 — Promotion Governance

## Goal

建立 Candidate 到 Champion 的正式治理。

## Source Specs

```text
QSP-10A
```

Promotion Gate 至少绑定：

```text
Backtest
Walk-Forward
Shadow
StrategyVersion
ConfigHash
RuntimeRevision
Evidence compatibility
```

Production Champion 变更：

```text
Human-only
```

必须区分：

```text
Validation PASS
Promotion Approved
Promotion Executed
Champion
```

Existing Position 继续绑定：

```text
originating StrategyVersion
```

不能改绑当前 Champion。

## Exit Criteria

必须证明：

```text
Candidate
→ Validation
→ Promotion Gate
→ Human Approval
→ Champion Switch
```

且没有 Live enable。

---

# 16. M10 — Live Safety Foundation

## Goal

在任何真实 order submit 能力出现前，先完成生产安全底座。

## Source Specs

重点：

```text
QSP-10B
QSP-10D
QSP-10E
QSP-12A
QSP-12B
QSP-12D
QSP-12M
QSP-12O
```

硬规则：

```text
M10 ACCEPTED
before
M11 live submit path
```

必须建立：

```text
OIDC production path
ActorContext
RBAC
AuditActorSnapshot
SecretRef
CredentialProfile
TESTNET/LIVE separation
SecretLease
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
Kill Switch
Market readiness
Clock health
Account reconciliation
Risk limits
Integrity critical scans
UNKNOWN order awareness
DB/Observability readiness
```

默认必须保持：

```text
LIVE_TRADING_ENABLED=false
Guard DISARMED
```

## Exit Criteria

在没有真实 submit order 的情况下，必须完成：

```text
identity
secrets
readiness
reconciliation reads
risk limits
restrictions
kill switch
audit
clock safety
integrity
```

---

# 17. M11 — Controlled Live Execution

## Goal

实现真实 Binance Spot Order/Fill Gateway，但保持默认 disabled。

## Source Specs

```text
QSP-10C
QSP-10F
```

硬依赖：

```text
M10
```

实现：

```text
BinanceLiveExecutionGateway
```

仍使用统一：

```text
ExecutionGateway
```

必须：

```text
persist Order identity
persist clientOrderId
persist ExecutionRequest
persist reservation
before external side effect
```

禁止：

```text
DB transaction spans network call
```

UNKNOWN 正式语义：

```text
may-have-sent
→ UNKNOWN
→ same Order
→ same clientOrderId
→ query / reconcile
```

永远禁止：

```text
UNKNOWN
→ FAILED
→ new clientOrderId
→ retry submit
```

必须支持：

```text
exchange rule normalization
partial fill
cancel race
private stream duplicates
private stream out-of-order
REST reconciliation
actual Fill fee
```

第一阶段应先通过：

```text
FakeExchange / testnet / controlled environment
```

## Exit Criteria

必须证明：

```text
submit
partial fill
cancel
UNKNOWN recovery
duplicate Fill protection
reconciliation
capital accounting
Kill Switch
```

---

# 18. M12 — AI Research / Evolution

## Goal

在 deterministic evidence 链已建立后接入 AI Research。

## Source Specs

```text
QSP-11A
QSP-11B
QSP-11C
QSP-11D
QSP-11E
```

AI 不得成为以下能力的前置：

```text
Decision
Execution
Outcome
Backtest
Walk-Forward
Shadow
Promotion
```

Research Context 必须结构化。

AI 永久禁止：

```text
PlaceLiveOrder
CancelLiveOrder
EnableLiveTrading
ArmProductionSideEffectGuard
ApprovePromotion
ExecutePromotion
SwitchChampion
ActivateRiskPolicy
ReleaseOperationalRestriction
ReadSecret
ArbitrarySQL
Shell
```

Tool Call 必须经过：

```text
schema
scope
permission
budget
production-boundary
```

AI proposal：

```text
AI Proposal
→ typed MutationPlan
→ deterministic validation
→ DRAFT StrategyVersion
```

Research mode：

```text
MANUAL
ASSISTED
BOUNDED_AUTONOMOUS
```

均仅限研究。

必须完成：

```text
FakeModel
```

确定性验收。

AI provider outage 不得成为 deterministic production trading dependency。

## Exit Criteria

必须证明：

```text
AI can research
AI can propose
AI can call allowed tools
AI cannot cross production boundary
```

---

# 19. M13 — Production Governance Foundation

## Goal

补齐完整生产生命周期治理。

## Source Specs

重点：

```text
QSP-12C
QSP-12E
QSP-12F
QSP-12G
QSP-12H
QSP-12I
QSP-12J
QSP-12K
QSP-12L
QSP-12N
QSP-12P
```

并深化：

```text
12A / 12B / 12D / 12M / 12O
```

必须完成：

```text
Backup / Restore / DR
Release / Deployment
Retention / Archive / Privacy
System Config / Feature Flags
Scheduler / Durable Jobs
API Contract Governance
DB Performance / Capacity
Testing Governance
Performance Benchmark
Supply Chain
Production Readiness Review
```

Durable Job 必须保持：

```text
Schedule ≠ Job ≠ Attempt
```

Retry class：

```text
SAFE
CONDITIONAL
NEVER
```

Exchange submit/cancel：

```text
generic retry = NEVER
```

DR 必须保持：

```text
Database Restore
≠ Trading Reality Restored
```

Lifecycle 必须保持：

```text
Backup
≠ Archive
≠ Purge
```

Production readiness 必须保持：

```text
Deployment
≠ Production Acceptance
≠ Readiness
≠ Go-Live
```

## Exit Criteria

生产治理必须形成闭环：

```text
identity/security
backup/DR
observability
release
retention
config
jobs
API
DB capacity
testing
performance
time
supply chain
integrity
readiness
```

---

# 20. M14 — Operator Console Core

## Goal

在 backend authority 稳定之后实现完整 Operator Console。

## Source Specs

```text
QSP-14A ～ QSP-14Q
```

内部实施顺序建议：

```text
14A App Shell / IA
→ 14O Interaction Governance
→ 14P Design System
→ 14Q Performance / Compatibility
→ Domain Workspaces
```

App Shell 先完成：

```text
Navigation
Environment Identity
Session
Permissions
Global Safety Header
```

再完成共享交互：

```text
AsyncViewState
Command Lifecycle
Idempotency
Conflict
SSE Resync
Dirty Form
```

再完成 Design System：

```text
tokens
formatters
badges
tables
charts
accessibility
```

Domain Workspace 推荐顺序：

```text
Overview
Market
Trading
Risk / Live Safety
Strategy
Research
AI Research
Operations
Release / Config
Identity / Audit
Data Integrity / DR / Lifecycle
Acceptance / Evidence
Platform Diagnostics
```

复杂页面允许：

```text
Phase 1 read-only
Phase 2 governed commands
```

但绝不能 fake command success。

所有生产 command 统一：

```text
permission
capability DTO
expectedRevision
Idempotency-Key
reason
audit
```

页面 GET 不得触发：

```text
Recovery
Repair
Job execution
Exchange side effect
AI invocation
Deployment
Promotion
```

## Exit Criteria

Operator Console 必须：

```text
all Q0 workspaces routable
backend-authoritative
accessible
version-compatible
realtime-resilient
long-session stable
```

---

# 21. M15 — System Acceptance / Release Evidence

## Goal

把“代码通过测试”提升为“系统满足正式要求的证据”。

## Source Specs

```text
QSP-13A
QSP-13B
QSP-13C
QSP-13D
QSP-13E
QSP-14M
```

Acceptance harness skeleton 必须早于 M15 开始，但完整 Gate 在 M15 完成。

必须建立：

```text
Derived Requirement Registry
Acceptance Obligations
Scenario Catalog
Acceptance Environment
FakeExchange
FakeMarket
FakeAI
FakeOIDC
AcceptanceClock
Coverage Engine
SystemAcceptanceGate
ReleaseCoverageGate
RC Validation Pipeline
Evidence Compatibility
Evidence Pack
Production Handoff Evidence
```

所有 Q0：

```text
must have system acceptance obligation
```

RC Pipeline：

```text
RC-IDENTITY
→ RC-PROVENANCE
→ RC-BACKEND-QUALITY
→ RC-FRONTEND-QUALITY
→ RC-ARCHITECTURE
→ RC-API-CONTRACT
→ RC-MIGRATION
→ RC-SECRET-SCAN
→ RC-SUPPLY-CHAIN
→ RC-PERFORMANCE
→ RC-SYSTEM-ACCEPTANCE
→ RC-TRACEABILITY
→ RC-EVIDENCE-COMPATIBILITY
→ RC-EVIDENCE-PACK
```

必须保留：

```text
historical FAIL
invalidated attempts
latest applicable valid result
```

## Exit Criteria

必须得到：

```text
SystemAcceptanceGate PASS
ReleaseCoverageGate PASS
RC ValidationGate PASS
EvidencePack VALID
```

但仍不等于 Go-Live。

---

# 22. M16 — Production Readiness & Go-Live Drill

## Goal

在生产环境完成受控 Production Acceptance 与 Go-Live 演练。

## Source Specs

重点：

```text
QSP-10F
QSP-12P
QSP-13E
QSP-14E
QSP-14J
QSP-14L
QSP-14M
QSP-14N
```

正式链：

```text
Validated RC
→ Production Handoff
→ Deployment
→ Production Acceptance
→ Production Readiness Review
→ Human Go-Live Approval
→ Fresh Preflight
→ Guard ARM
→ Verify
→ Live ENABLE
→ Observation Window
```

最终 `Live ENABLE` 前必须始终：

```text
LIVE_TRADING_ENABLED=false
```

第一次 Live 必须：

```text
minimal exposure
```

不能因为项目资金约 20,000 USDT 就默认首次使用全部资本。

首次 exposure 由：

```text
RiskPolicy
Go-Live Approval
```

决定。

Observation 至少监控：

```text
Market
Clock
Order
Fill
Position
Portfolio
Reconciliation
Integrity
Database
Incident
```

Abort：

```text
≠ cancel all
≠ force sell
```

## Exit Criteria

只有完成：

```text
controlled production observation
+ required evidence
+ no unresolved critical issue
```

才能把平台视为：

```text
initial production operational
```

---

# 23. Hard Dependency Matrix

正式 hard dependency：

```text
M0 → M1

M1 → M2
M1 → M3
M1 → M4

M2 → M3
M3 → M4

M2 + M3 + M4 → M5

M5 → M6
M6 → M7
M7 → M8
M8 → M9

M4 + M5 + M9 → M10
M10 → M11

M6 + M7 + M8 + M9 → M12

M10 + M11 → M13
M13 → M14
M13 + M14 → M15
M15 → M16
```

M12 AI 不属于首次 Controlled Live 的硬关键路径，但如果 QSP V1 定义包含 AI Research，则最终 V1 完整完成仍需 M12 `ACCEPTED`。

---

# 24. Parallelization Rules

允许并行：

```text
frontend shell
test harness
documentation
read-only projections
architecture tests
design system primitives
```

前提：

```text
no new business authority
```

禁止两个并行 Work Unit 同时拥有：

```text
same aggregate
same schema ownership
same API authority
same financial calculation
same Live control
```

Frontend 可以提前做：

```text
App Shell
Async state primitives
Design Tokens
```

但不能模拟尚不存在的 backend success。

Acceptance 可以提前建设：

```text
fixtures
scenario naming
requirement IDs
harness skeleton
```

但不能 fake PASS。

---

# 25. Migration Governance

每个 Milestone 新增持久化时必须同步：

```text
Flyway migration
jOOQ regeneration
migration test
rollback / forward-fix analysis
```

禁止：

```text
drop all
recreate schema
```

代替正式 migration。

Migration naming 使用统一：

```text
Vxxx__description.sql
```

Production 不得依赖 test fixture seed。

DEV seed 必须 profile-bound。

---

# 26. Feature Flag Governance During Implementation

允许 Feature Flag 隔离未完成能力，但：

```text
Feature Flag
≠ Authorization
≠ Kill Switch
≠ LiveTradingControl
```

Production build 若包含未完成功能：

```text
disabled
not routable
or clearly unavailable
```

不得在未完成状态下假装可用。

---

# 27. Live-Code Introduction Rule

真实 Live gateway executable implementation 只能在 M11 进入主线。

此前可以有：

```text
interface
fake
test stub
```

但不能有：

```text
production credential
+ real submit
+ routable execution path
```

所有 Milestone 都不得改变正式默认：

```text
LIVE_TRADING_ENABLED=false
```

---

# 28. Security Shift-Left

虽然完整 governance 在 M13，但从 M0 开始必须启用：

```text
dependency hygiene
secret scan
no committed credentials
safe logging
```

Production-sensitive mutation 一出现：

```text
Audit
```

必须同时出现。

---

# 29. Observability Shift-Left

每个 Milestone 按能力提供：

```text
structured logs
metrics
health/readiness where relevant
request/correlation IDs
```

从第一天开始禁止：

```text
raw secrets in logs
```

---

# 30. Testing Rules

核心测试层：

```text
Domain Unit
→ Application Integration
→ PostgreSQL Testcontainers
→ Gateway/Fake Integration
→ System Acceptance
→ Playwright
```

不要求固定百分比，但要求适用层级都有覆盖。

必须：

```text
No H2 as sole SQL proof
No sleep-based time tests
No automatic retry hiding test failure
```

时间测试统一：

```text
QspClock / controlled clock
```

---

# 31. Determinism Gates

以下必须有 determinism tests：

```text
M3
M6
M7
M8
```

---

# 32. Idempotency Gates

以下必须有 idempotency evidence：

```text
M2 Kline
M4 Fill
M5 Paper effects
M11 Order / Fill recovery
M13 Jobs / API
M14 Frontend commands
```

---

# 33. Concurrency Gates

至少覆盖：

```text
capital reservation
promotion
Live controls
config activation
job leasing
frontend expectedRevision
```

---

# 34. Failure Injection

从 M5 开始逐步加入：

```text
database failure
Redis loss
network timeout
duplicate event
out-of-order event
process restart
```

M11 额外必须覆盖：

```text
timeout before accept
timeout after accept
partial fill
cancel race
private stream loss
REST reconciliation
```

---

# 35. Recovery-First Rule

任何 external side effect capability 在被视为完成前，必须同时拥有：

```text
unknown outcome
recovery
reconciliation
```

测试。

不能：

```text
happy path first
production later
recovery someday
```

---

# 36. Codex Work Unit Model

每个 Codex task 应尽量只覆盖一个 bounded capability。

推荐粒度：

```text
1 domain concept
or
1 application use case
or
1 persistence slice
or
1 API slice
or
1 frontend workspace slice
```

禁止：

```text
Implement entire market/trading/backtest system
```

---

# 37. Work Unit Header

后续每个实施任务建议使用：

```text
Milestone:
Work Unit:
Relevant Specs:
Hard Dependencies:
Goal:
Non-Goals:
Required Tests:
Acceptance:
Forbidden Shortcuts:
```

Work Unit ID：

```text
M0-W01
M1-W03
M4-W07
...
```

Work Unit ID 不能替代正式 Requirement ID。

---

# 38. Work Unit Completion Rule

每个核心 Work Unit 必须包含：

```text
implementation
tests
migration if needed
documentation
verification commands
```

禁止：

```text
implement now
tests later
```

核心 domain 优先使用 vertical slice：

```text
Domain
→ Application
→ Persistence
→ API
→ Test
```

---

# 39. Codex Context Rule

给 Codex 的每个任务必须明确：

```text
current Milestone
relevant formal specs
upstream accepted contracts
forbidden shortcuts
acceptance criteria
```

不需要每次塞入全部文档。

例如只实现 Kline persistence：

```text
QSP-03D
+ QSP-00 relevant baseline
+ current M2 context
```

即可。

---

# 40. Spec Conflict Rule

如果两个正式规格冲突：

Codex 必须：

```text
stop affected work
record conflict
request formal clarification/revision
```

不能自行选择。

如果存在新版：

```text
v1.1
```

则在修订范围内：

```text
v1.1 supersedes v1.0
```

非正式讨论不能覆盖正式 spec。

---

# 41. PROJECT_STATUS.md

从 M0 开始维护：

```text
Current Milestone
Current Source Revision

Accepted Milestones
In Progress Work Units
Blocked Work Units

Latest Verification
Known Limitations
Next Work Unit
```

`PROJECT_STATUS.md` 只是 progress projection，不是业务 source of truth。

---

# 42. AGENTS.md

至少固定：

```text
module boundary rules
test commands
LIVE_TRADING_ENABLED=false
no secret
no H2-only proof
no direct wall clock in business code
no frontend business authority
no Redis source-of-truth
```

---

# 43. Definition of Done — Domain Capability

至少：

```text
domain model implemented
invariants tested
persistence correct
application transaction boundaries correct
events correct
API if required
observability if required
docs updated
```

---

# 44. Definition of Done — Financial Capability

额外：

```text
BigDecimal
capital conservation
idempotency
partial-state tests
concurrency tests
```

---

# 45. Definition of Done — External Side Effect

额外：

```text
persist-before-side-effect
unknown outcome
same identity recovery
timeouts
duplicates
reconciliation
audit
```

---

# 46. Definition of Done — Frontend Critical Command

额外：

```text
permission
capability
expectedRevision
Idempotency-Key
unknown outcome
durable result
conflict
SSE resync
```

---

# 47. Definition of Done — AI Capability

额外：

```text
typed input
typed output
tool schema
budget
permission
production hard ceiling
FakeModel
```

---

# 48. Definition of Done — Release Gate

额外：

```text
exact candidate binding
evidence applicability
freshness
immutable evidence
historical failure preservation
```

---

# 49. Recommended Work Units — M0

```text
M0-W01 Repository skeleton
M0-W02 Backend build baseline
M0-W03 Frontend build baseline
M0-W04 Docker PostgreSQL/Redis
M0-W05 CI verification commands
M0-W06 Build identity / lock verification
```

---

# 50. Recommended Work Units — M1

```text
M1-W01 Module skeleton
M1-W02 Modulith boundary tests
M1-W03 QspClock
M1-W04 Decimal / JSON policy
M1-W05 Flyway / jOOQ baseline
M1-W06 API error / request context
M1-W07 Idempotency infrastructure base
```

---

# 51. Recommended Work Units — M2

```text
M2-W01 Market domain model
M2-W02 Market persistence
M2-W03 Binance REST history
M2-W04 Binance WS realtime
M2-W05 Closed Kline processor
M2-W06 Gap detection
M2-W07 Recovery
M2-W08 Market readiness
```

---

# 52. Recommended Work Units — M3

```text
M3-W01 Runtime contracts
M3-W02 Indicator framework
M3-W03 Indicator implementations
M3-W04 Signal model
M3-W05 Signal edge state
M3-W06 StrategyVersion / ConfigSnapshot
M3-W07 StrategyDecision / ReasonCode
M3-W08 Determinism harness
```

---

# 53. Recommended Work Units — M4

```text
M4-W01 Portfolio model
M4-W02 Capital reservation
M4-W03 Position lifecycle
M4-W04 TradingIntent / TradeEligibility
M4-W05 Order model
M4-W06 Fill / Fee model
M4-W07 PnL
M4-W08 Profit exits
```

---

# 54. Recommended Work Units — M5

```text
M5-W01 ExecutionGateway abstraction
M5-W02 Paper gateway
M5-W03 Paper partial fills / fees
M5-W04 Full Paper E2E
```

---

# 55. Recommended Work Units — M6

```text
M6-W01 HistoricalDataset
M6-W02 ReplayClock
M6-W03 Backtest simulator
M6-W04 Backtest runner
M6-W05 Determinism
M6-W06 Metrics evaluator
```

---

# 56. Recommended Work Units — M7

```text
M7-W01 Experiment model
M7-W02 ParameterSpace
M7-W03 Experiment runner
M7-W04 Candidate evaluator
M7-W05 Walk-Forward plan
M7-W06 Walk-Forward runner
M7-W07 OOS aggregation
M7-W08 Robustness evaluator
```

---

# 57. Recommended Work Units — M8

```text
M8-W01 Shadow model
M8-W02 Shadow execution
M8-W03 Shadow metrics
M8-W04 Promotion evidence
```

---

# 58. Recommended Work Units — M9

```text
M9-W01 Promotion gate
M9-W02 Promotion approval
M9-W03 Champion switch
M9-W04 Position-origin compatibility
```

---

# 59. Recommended Work Units — M10

```text
M10-W01 Identity / OIDC
M10-W02 RBAC
M10-W03 Audit actor
M10-W04 Secrets / Credentials
M10-W05 Live controls
M10-W06 Operational restrictions
M10-W07 Account reconciliation
M10-W08 Risk limits
M10-W09 Clock health
M10-W10 Integrity critical scans
M10-W11 Readiness aggregation
```

---

# 60. Recommended Work Units — M11

```text
M11-W01 Binance order rules
M11-W02 Live execution gateway
M11-W03 Persist-before-submit
M11-W04 UNKNOWN recovery
M11-W05 Private stream
M11-W06 Fill reconciliation
M11-W07 Cancel race
M11-W08 Testnet / controlled acceptance
```

---

# 61. Recommended Work Units — M12

```text
M12-W01 Research context
M12-W02 Research memory
M12-W03 Tool policy
M12-W04 AI proposal
M12-W05 Mutation plan
M12-W06 Candidate validation bridge
M12-W07 Hypothesis / counterfactual
M12-W08 Research orchestrator
M12-W09 Evolution loop
M12-W10 FakeModel acceptance
```

---

# 62. M13–M16 Work Unit Rule

M13、M14、M15、M16 不允许一个 Work Unit 覆盖整 Milestone。

必须按正式规格继续拆成：

```text
one capability
one governed workflow
one workspace
one gate
one acceptance family
```

的任务。

---

# 63. First Major Checkpoint — Paper Demo

M5 后必须能展示：

```text
Closed Kline
→ Indicators
→ Signal
→ Edge
→ Decision
→ Eligibility
→ Paper Order
→ Fill
→ Position
→ PnL
```

---

# 64. Second Major Checkpoint — Research Validation Demo

M8 后展示：

```text
Dataset
→ Backtest
→ Experiment
→ Walk-Forward
→ Shadow
→ Promotion Evidence
```

---

# 65. Third Major Checkpoint — Controlled Exchange Demo

M11 后展示：

```text
ExecutionRequest
→ Order identity
→ clientOrderId
→ partial Fill
→ UNKNOWN recovery
→ reconciliation
```

---

# 66. Fourth Major Checkpoint — RC Acceptance Demo

M15 后展示：

```text
Exact Candidate
→ Q0 Coverage
→ System Acceptance
→ Validation Stages
→ Evidence Pack
```

---

# 67. Fifth Major Checkpoint — Production Go-Live Drill

M16 展示：

```text
Readiness
→ Reconciliation
→ Guard
→ Live Control
→ Minimal Exposure
→ Observation
→ Restriction Path
```

---

# 68. Implementation Priority

统一：

```text
P0 correctness / safety foundation
P1 core functionality
P2 research productivity
P3 UX optimization
```

P0 至少：

```text
market correctness
runtime determinism
financial accounting
idempotency
recovery
Live safety
security
integrity
```

P1 至少：

```text
Paper
Backtest
Experiment
Shadow
Promotion
Live gateway
```

P2：

```text
AI research
research productivity
advanced workbench
```

P3：

```text
visual refinement
optional dashboards
non-critical UX polish
```

Priority 不得覆盖 dependency。

---

# 69. Critical Path

V1 Production Critical Path：

```text
M0
→ M1
→ M2
→ M3
→ M4
→ M5
→ M6
→ M7
→ M8
→ M9
→ M10
→ M11
→ M13
→ M14 Q0 operational subset
→ M15
→ M16
```

M12 AI Research 不属于 Controlled Live 的硬关键路径。

因此：

```text
QSP can operate deterministically
without AI provider availability
```

必须始终成立。

---

# 70. Minimum Initial Operator Console Before First Live

至少必须可用：

```text
Overview
Market
Trading
Risk / Reconciliation
Live Safety
Incidents
Audit
Release / Readiness
Runtime / Clock
```

Q0 operational UI 至少显示：

```text
Live state
Guard
Restriction
Readiness
Market readiness
Clock
UNKNOWN Orders
Positions
Portfolio
Reconciliation
Incidents
Kill Switch
Audit link
```

Research / AI 页面可以不是首次 Live 的硬前置，但不能影响 deterministic production path。

---

# 71. API / CLI Fallback

非关键 UI 尚未完成时，可临时通过：

```text
typed API
controlled ops procedure
```

操作。

但禁止：

```text
direct DB mutation
```

作为 UI 替代。

也禁止：

```text
curl command containing production secret
```

进入 shell history。

---

# 72. First-Live Preconditions

首次 Controlled Live 至少要求：

```text
M0–M11 accepted

M13 production-governance critical subset accepted

M14 Q0 operational UI accepted

M15 Q0 acceptance / validation accepted

M16 fresh Production Readiness
```

AI M12 未完成时，如 AI 全部：

```text
absent / disabled
```

且不影响 production runtime，可不阻塞首次 Controlled Live。

---

# 73. Architecture Baseline During Implementation

整个 V1 保持：

```text
Modular Monolith
Spring Modulith events
PostgreSQL source of truth
Redis rebuildable
```

明确不引入：

```text
Microservices
Spring Cloud
Kafka
Kubernetes
Python ML service
```

除非后续有新的正式架构修订。

---

# 74. No Generic Mega Modules

禁止：

```text
Generic Risk Mega-Module
Generic Workflow Engine
Generic Rules Engine
Generic Data Repair Engine
```

TradeEligibility 继续位于：

```text
trading.application
```

Financial risk 主要由：

```text
portfolio + trading
```

承担。

---

# 75. Implementation Stop Conditions

Codex 遇到以下情况必须停下并报告：

```text
formal specs conflict
required upstream contract absent
migration source missing
PostgreSQL test environment cannot be established
secret is unexpectedly required
production-only credential would be required for unit work
Q0 invariant cannot be satisfied
```

不得猜测 Production Secret。

真实 gateway 暂不可用时：

```text
FakeExchange / Testnet
```

代替。

不能伪造：

```text
production evidence
```

---

# 76. Failure Report

Task 无法完成时必须输出：

```text
Failure
Root Cause
Affected Requirement
What Was Changed
What Was Not Changed
Recommended Next Action
```

不得为了“让测试过”而删除 migration、重写历史或降低 Q0 invariant。

---

# 77. Spec Revision Rule

正式 specs 当前从：

```text
v1.0
```

开始。

实施发现设计缺陷时：

```text
create revision proposal
```

正式修改后：

```text
v1.1
```

不能静默改写旧 v1.0。

Code 也不能成为隐藏 spec。

若实现偏离：

```text
document
review
resolve
```

---

# 78. ADR

重大实施细节可记录：

```text
docs/adr/
```

适合：

```text
ID generation
event publication transaction pattern
jOOQ repository convention
frontend API client strategy
SSE transport implementation
```

ADR 不能覆盖正式 requirement，除非同步修订 spec。

---

# 79. Regression Rule

后续 Milestone 发现前置能力 regression：

必须：

```text
reopen affected validation
```

不能因为：

```text
it passed once
```

就忽略。

任何核心变更必须重新评估：

```text
affected milestones
tests
evidence
```

Production Incident 发现验收缺口后：

```text
Requirement
→ Regression Scenario
→ Acceptance Debt
```

进入 QSP-13C / QSP-14M 链。

---

# 80. Completion Metrics

可以统计：

```text
milestones accepted
work units completed
requirements covered
```

但：

```text
90% tasks done
≠ 90% production ready
```

禁止用单一完成百分比代替 Q0 readiness。

---

# 81. Verification Commands

每个 task 按适用范围执行：

```text
mvn test
mvn verify

frontend lint
frontend typecheck
frontend unit tests
frontend build

Playwright
```

开发时可跑 targeted tests，但 Work Unit 结束必须跑正式 scope。

Milestone Exit 必须跑：

```text
full relevant backend suite
full relevant frontend suite
architecture tests
relevant acceptance tests
```

M11+ 还必须：

```text
exchange fake / testnet
recovery suites
```

M13+ 还必须：

```text
DR
security
performance
supply chain
integrity
```

M15 必须：

```text
full RC pipeline
```

M16 必须使用：

```text
exact validated Release Candidate
```

不能重新 build。

Rollback 必须使用：

```text
retained exact bytes
```

不能重新 build old commit。

---

# 82. Production Continuity

Production deployment / restart 后必须验证：

```text
Market Kline continuity
open / UNKNOWN Order recovery
Position continuity
Portfolio consistency
Champion identity
origin StrategyVersion preservation
```

新 RuntimeRevision 不得重写历史：

```text
Decision RuntimeRevision
Position origin StrategyVersion
```

---

# 83. Traceability Requirements

QSP-13C 至少新增：

```text
QSP-15A-REQ-001 implementation milestones must preserve hard dependency order and downstream work must not invent missing upstream authority

QSP-15A-REQ-002 deterministic Strategy Runtime must be accepted before Paper, Backtest and Shadow depend on it

QSP-15A-REQ-003 financial Portfolio/Position/Order/Fill/PnL correctness must be accepted before Live execution is introduced

QSP-15A-REQ-004 Paper end-to-end execution must be accepted before the system is treated as integrated

QSP-15A-REQ-005 Backtest/Experiment/Walk-Forward/Shadow evidence must precede Promotion Governance

QSP-15A-REQ-006 Live Safety Foundation must be accepted before real Live order submission capability is enabled

QSP-15A-REQ-007 Live trading must remain disabled by default until governed Go-Live

QSP-15A-REQ-008 AI Research must remain off the deterministic production-trading critical path

QSP-15A-REQ-009 Production governance must be established before Operator Console is treated as a production control surface

QSP-15A-REQ-010 frontend production commands must not become authority before backend capability/governance contracts exist

QSP-15A-REQ-011 acceptance and release evidence must validate exact release candidates rather than branches or rebuilt substitutes

QSP-15A-REQ-012 milestone completion must require implementation, tests, evidence and explicit known limitations

QSP-15A-REQ-013 Codex work units must stop/report rather than invent semantics when formal specs conflict

QSP-15A-REQ-014 migration history must use Flyway and schema reset must not substitute for production migration design

QSP-15A-REQ-015 financial/external-side-effect tasks must include idempotency, concurrency and recovery testing in the same implementation stage

QSP-15A-REQ-016 Q0 requirements must not be deferred silently or hidden by task-completion percentages

QSP-15A-REQ-017 controlled production Go-Live must use the exact validated release artifact without rebuild

QSP-15A-REQ-018 rollback must use retained exact artifacts and must not rebuild an old source revision

QSP-15A-REQ-019 regressions discovered after milestone acceptance must reopen impacted validation obligations

QSP-15A-REQ-020 project V1 completion must remain distinct from individual feature or milestone completion
```

建议以上全部作为 Q0。

---

# 84. Required Implementation Documents

进入编码阶段后逐步维护：

```text
PROJECT_STATUS.md
AGENTS.md

docs/implementation/MILESTONE-PLAN.md
docs/implementation/RISK-REGISTER.md
docs/implementation/WORK-UNIT-LOG.md
docs/implementation/KNOWN-DEVIATIONS.md
```

`MILESTONE-PLAN.md` 只做本文的实施投影，不重新定义领域语义。

`KNOWN-DEVIATIONS.md` 只记录：

```text
implementation deviation
reason
affected specs
resolution plan
```

不允许隐藏偏差。

---

# 85. Codex Work Unit Completion Report

每个 Work Unit 完成时输出：

```text
Milestone:
Work Unit:
Source Revision:

Implemented:
- ...

Relevant Specs:
- ...

Requirements Addressed:
- ...

Architecture:
- module boundaries:
- dependencies:
- transaction boundaries:

Persistence:
- migrations:
- jOOQ:
- indexes:

API:
- endpoints:
- idempotency:
- concurrency:
- error semantics:

Domain:
- invariants:
- edge cases:

External Side Effects:
- none / details
- persist-before-side-effect:
- unknown outcome:
- recovery:

Frontend:
- routes:
- async state:
- capabilities:
- conflicts:
- realtime:
- accessibility:

Security:
- permissions:
- secrets:
- audit:

Observability:
- logs:
- metrics:
- health:

Tests:
- unit:
- integration:
- PostgreSQL:
- gateway/fake:
- frontend:
- Playwright:

Verification:
- commands:
- result:

Changed Files:
- ...

Known Limitations:
- ...

Deferred:
- ...

Blockers:
- ...

Ready For Review:
- YES / NO
```

---

# 86. Milestone Completion Report

Milestone 结束时额外输出：

```text
Milestone:
State:
Source Revision:

Accepted Work Units:
- ...

Formal Specs Covered:
- ...

Q0 Requirements:
- covered:
- missing:
- stale:
- indeterminate:

Migrations:
- ...

Architecture Gate:
- ...

Quality Gate:
- ...

Acceptance Evidence:
- ...

Known Limitations:
- ...

Deferred:
- ...

Blockers:
- ...

Recommended Next Milestone:
- ...
```

---

# 87. Acceptance Criteria

必须满足：

```text
Document Order ≠ Implementation Order

M0 Repository/Build baseline defined
M1 Architecture/Persistence foundation defined
M2 Market foundation defined
M3 deterministic runtime defined
M4 Portfolio/Trading core defined
M5 Paper E2E defined
M6 Replay/Backtest defined
M7 Experiment/Walk-Forward defined
M8 Shadow defined
M9 Promotion defined
M10 Live Safety defined
M11 Controlled Live defined
M12 AI Research defined
M13 Production Governance defined
M14 Operator Console defined
M15 Acceptance/Evidence defined
M16 Production Go-Live Drill defined

Hard dependency matrix defined
Parallelization boundaries defined
Flyway-only migration governance defined
Live default disabled defined
AI off production critical path defined
Acceptance exact-artifact rule defined
Rollback exact-artifact rule defined
Codex bounded work-unit model defined
Spec conflict stop rule defined
Q0 no-silent-defer rule defined
Milestone exit report defined
Work-unit completion report defined
```

并且必须继续满足整个 QSP 的核心安全约束：

```text
PostgreSQL = source of truth
Redis = rebuildable
QspClock = domain time authority
BigDecimal = financial arithmetic
Strategy Runtime = shared deterministic runtime
Fill = immutable/idempotent
UNKNOWN order = recover, never blind retry
AI = research only
Live = disabled by default
Human = production governance authority
```

---

# 88. Final Constraint

QSP 实施必须始终遵循：

```text
Foundation
→ Deterministic Inputs
→ Deterministic Runtime
→ Financial Authority
→ Paper E2E
→ Historical Replay
→ Research Validation
→ Shadow
→ Promotion
→ Live Safety
→ Live Side Effects
→ AI Research
→ Production Governance
→ Operator Console
→ System Acceptance
→ Controlled Go-Live
```

绝不：

```text
UI first
→ invent backend semantics later
```

绝不：

```text
Live gateway first
→ add safety later
```

绝不：

```text
AI first
→ discover data model later
```

绝不：

```text
Backtest Strategy
≠ Production Strategy
```

必须始终：

```text
one Strategy Runtime
```

Paper 必须：

```text
same Trading / Portfolio authority
```

而不是：

```text
paper-only balance mutation
```

Live 必须：

```text
persist identity
→ external side effect
→ observe
→ reconcile
```

绝不：

```text
send
→ timeout
→ create new order
```

AI 必须：

```text
Research
→ Proposal
→ DRAFT
→ Validation
```

绝不：

```text
AI
→ production authority
```

Frontend 必须：

```text
Backend Authority
→ Projection
→ Operator Intent
→ Governed Command
→ Authoritative Result
```

Acceptance 必须：

```text
Formal Requirement
→ Scenario
→ Exact Candidate Run
→ Evidence
→ Gate
```

Go-Live 必须：

```text
Exact Validated Artifact
→ Deployment
→ Production Acceptance
→ Fresh Readiness
→ Human Approval
→ Guard ARM
→ Verify
→ Live ENABLE
→ Observation
```

必须始终成立：

```text
Milestone
= bounded implementation maturity stage

WorkUnit
= reviewable Codex implementation slice

ExitGate
= explicit evidence that upstream capability may be depended on

ImplementationSequence
= dependency-preserving path from repository foundation to controlled production operation

QSP-15A
= execution map for building QSP without violating the architecture, safety and evidence boundaries defined by QSP-00 through QSP-14Q
```

只有当 Codex 能明确回答：

```text
我当前在什么 Milestone？
这个任务依赖哪些已 accepted 的上游能力？
哪些正式规格是这个任务的 source of truth？
这个任务会不会创造尚未存在的 authority？
需要哪些 migration？
需要哪些 idempotency / concurrency / recovery tests？
完成代码以后要跑哪些 verification？
还有哪些正式 requirements 没有实现？
哪些是 Deferred 而不是 Done？
为什么这个 Milestone 现在可以进入下一个？
```

QSP 才真正从“设计完整”进入“实施可控”。
