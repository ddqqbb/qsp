# QSP-14F Strategy Management 与 Signal / Decision Workbench v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Strategy Management / StrategyVersion Governance / Champion Visibility / Signal & Decision Workbench  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/strategies`
> - `/strategies/:strategyId`
> - `/strategies/versions`
> - `/strategies/:strategyId/versions/:strategyVersionId`
> - `/strategies/champion`
> - `/strategies/signals`
> - `/strategies/decisions`
> - `/strategies/decisions/:decisionId`
> - `/strategies/promotion`
> - `/strategies/promotion/:promotionRequestId`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-06A` ～ `QSP-06D`
> - `QSP-07A` ～ `QSP-07B`
> - `QSP-08A` ～ `QSP-08C`
> - `QSP-09A` ～ `QSP-09B`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-11A` ～ `QSP-11E`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md`
> - `QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`

---

# 1. Objective

Strategy 区域是 QSP 连接：

```text
research
strategy runtime
signals
decisions
promotion
live trading lineage
```

的核心工作台。

它必须同时解决几个经常被误解的问题：

```text
当前Champion是谁？
Champion是不是“最新版本”？
某个旧Position为什么还绑定旧StrategyVersion？
这个Signal到底READY还是只是最后一次颜色仍为GREEN？
GREEN是不是就代表BUY_TRIGGER？
BUY_TRIGGER是不是就代表Order已经发出？
这个Decision到底由哪个StrategyVersion、哪个Kline、哪些Indicator产生？
为什么Recovery Replay中的GREEN边沿不能当作Live BUY_TRIGGER？
某个StrategyVersion是DRAFT、CANDIDATE还是CHAMPION？
某个版本是否已经冻结？
冻结后能不能直接改config？
Promotion PASS是不是就等于自动切Champion？
Champion切换以后老Position会不会改变退出规则？
AI提出的proposal是不是正式StrategyVersion？
Experiment winner是不是自动Champion？
```

如果 UI 只提供一个：

```text
Strategy Name + Status + Edit
```

会把版本治理、策略运行时、信号语义、Promotion、安全边界全部混在一起。

因此 14F 正式建立：

```text
Strategy
→ StrategyVersion
→ StrategyConfigSnapshot
→ Runtime Revision
→ Indicator Result
→ Signal
→ Signal Edge
→ StrategyDecision
→ Trading Lineage

Research Candidate
→ Validation Evidence
→ Promotion Request
→ Promotion Gate
→ Human Approval
→ Champion Switch
→ New Champion

Historical Position
→ Originating StrategyVersion
→ remains immutable
```

核心原则：

> **Strategy Console 必须围绕“版本不可变、运行时可重放、信号与决策分层、Promotion 与 Champion 分离”组织；它可以管理和审查策略版本，但绝不能把页面编辑器变成绕过验证链的生产策略热改入口。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Strategy
≠ StrategyVersion

StrategyVersion
≠ StrategyConfigSnapshot

StrategyVersion
≠ Runtime Revision

DRAFT
≠ CANDIDATE

CANDIDATE
≠ Champion

Champion
≠ Latest Version

Champion
≠ Current Position StrategyVersion

Champion Switch
≠ Existing Position Migration

Strategy Config
≠ System Config

Strategy Config
≠ RiskPolicy

Strategy Config
≠ Feature Flag

Indicator
≠ Signal

Signal
≠ Signal Readiness

Signal
≠ Signal Edge

Signal Edge
≠ StrategyDecision

StrategyDecision
≠ TradingIntent

TradingIntent
≠ Order

Order
≠ Fill

GREEN
≠ BUY_TRIGGER

RED
≠ SELL_ORDER

SELL_CANDIDATE
≠ Sell Execution

Signal Score
≠ Probability

Indicator READY
≠ Strategy Ready

Market READY
≠ Strategy Ready

Strategy Ready
≠ Live Ready

Recovery Replay
≠ Fresh Live Evaluation

Backtest Decision
≠ Live Decision

Shadow Decision
≠ Live Decision

AI Proposal
≠ StrategyVersion

MutationPlan
≠ Activated Strategy

Experiment Result
≠ Promotion Approval

Validation PASS
≠ Promotion Approved

Promotion Approved
≠ Champion Switched

Champion Switched
≠ Live Enabled

Strategy Editor Save
≠ Production Mutation

Version Clone
≠ Version Edit

Version Compare
≠ Runtime Migration

Historical Decision
≠ Current Decision

Last GREEN
≠ Current READY GREEN

No Decision
≠ Runtime Failure

NEUTRAL
≠ Not Ready

NOT_READY
≠ NEUTRAL

FAILED
≠ NEUTRAL

Reason Code
≠ Free-Text Explanation Authority
```

---

# 3. Core Invariants

必须永久成立：

```text
published/frozen StrategyVersion
must be immutable

CANDIDATE StrategyVersion
must be immutable

Champion StrategyVersion
must be immutable

editing a Strategy
must create a new version when semantics change

StrategyConfigSnapshot
must be immutable and hashable

StrategyVersion
must bind exact StrategyConfigSnapshot

StrategyDecision
must bind exact StrategyVersion

StrategyDecision
must bind exact runtime revision

StrategyDecision
must bind exact source Kline/reference inputs

Signal
must carry readiness separately from color/state

Signal Edge
must come from backend authoritative signal-state transition logic

frontend
must not derive Signal Edge from GREEN/RED history

frontend
must not recompute authoritative indicators

frontend
must not recompute authoritative Signal Score

frontend
must not recompute StrategyDecision

frontend
must not infer TradingIntent from StrategyDecision

frontend
must not infer Order/Fill from Decision

frontend
must not mutate frozen StrategyVersion

frontend
must not change Champion without Promotion governance

frontend
must not bypass Backtest → Walk-Forward → Shadow → Promotion Gate

frontend
must not mark validation PASS

frontend
must not auto-select a “winner” as Champion

frontend
must not activate AI-generated candidate directly

frontend
must not rewrite historical Decision lineage after Champion switch

frontend
must not rewrite Position originating StrategyVersion

recovery replay edge
must be visibly non-live

first observed Signal
must not create an Edge

GREEN → GREEN
must not create BUY_TRIGGER

current Signal display
must disclose readiness

NOT_READY / FAILED
must never be rendered as an actionable current GREEN/RED signal

all Strategy/Decision timestamps
must preserve exact UTC Instant

all Decimal values
must preserve DecimalString precision

page load
must be read-only

version comparison
must be read-only

promotion review
must not itself switch Champion unless exact formal command is explicitly executed

Champion switch
must not enable Live
```

---

# 4. Scope

本规格定义：

```text
Strategy Catalog
Strategy Detail
StrategyVersion List
StrategyVersion Detail
StrategyVersion Create / Clone Boundary
StrategyConfigSnapshot View
StrategyVersion Compare
Champion Page
Champion History
Signal Workbench
Signal Readiness
Signal Edge Timeline
StrategyDecision Explorer
Decision Detail
Indicator Evidence View
Reason Code View
Runtime Provenance
Promotion Request List / Detail
Promotion Evidence Summary
Promotion Gate UX
Human Approval Boundary
Champion Switch UX Boundary
Cross-Links to Backtest / Walk-Forward / Shadow / Positions / Orders / Market
Permissions
API Contracts
SSE
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
free-form strategy code editor in browser
arbitrary Java code upload
runtime hot patching
production classpath mutation
generic JSON patch editor
AI direct production mutation
automatic candidate promotion
automatic Champion switch
automatic Live enable
browser-side indicator engine
browser-side StrategyRuntime
browser-side backtest
strategy marketplace
visual node-based strategy builder
Pine Script compatibility
manual Position migration to new StrategyVersion
```

---

# 6. Primary Routes

正式：

```text
/strategies
/strategies/:strategyId
/strategies/versions
/strategies/:strategyId/versions/:strategyVersionId
/strategies/champion
/strategies/signals
/strategies/decisions
/strategies/decisions/:decisionId
/strategies/promotion
/strategies/promotion/:promotionRequestId
```

---

# 7. Route Names

建议：

```text
strategies.list
strategies.detail
strategies.versions
strategies.versionDetail
strategies.champion
strategies.signals
strategies.decisions
strategies.decisionDetail
strategies.promotion
strategies.promotionDetail
```

---

# 8. Read Permissions

按 canonical catalog 复用/扩展：

```text
STRATEGY_READ
STRATEGY_VERSION_READ
SIGNAL_READ
STRATEGY_DECISION_READ
PROMOTION_READ
```

---

# 9. Mutation Permissions

仅 formal capabilities：

```text
STRATEGY_VERSION_CREATE
STRATEGY_VERSION_FREEZE
PROMOTION_REQUEST_CREATE
PROMOTION_APPROVE
PROMOTION_EXECUTE
```

实际名称以 12A / 10A 为准。

---

# 10. No Generic Strategy Admin Wildcard

---

# 11. `/strategies`

职责：

```text
strategy catalog
```

---

# 12. Strategy Concept

`Strategy` 是：

```text
stable conceptual identity
```

例如：

```text
Momentum Breakout Strategy
```

而：

```text
StrategyVersion
```

是：

```text
immutable implementation/config snapshot
```

---

# 13. Strategy Catalog Columns

至少：

```text
Strategy ID
Name
Description
Status
Latest Version
Champion Version nullable
Candidate Version Count
Open Position Count
Last Decision At nullable
Updated At
```

---

# 14. Strategy Name Is Not Identity

必须显示/copy：

```text
Strategy ID
```

---

# 15. Strategy Status

可：

```text
ACTIVE
RETIRED
```

或正式等价。

不要与 Version lifecycle混淆。

---

# 16. Latest Version

仅表示：

```text
highest/newest version
```

不代表：

```text
Champion
```

---

# 17. Champion Column

独立显示。

---

# 18. Open Position Count

按：

```text
originating StrategyVersion
```

聚合。

---

# 19. Strategy Detail

Route：

```text
/strategies/:strategyId
```

---

# 20. Strategy Detail Sections

至少：

```text
Identity
Champion
Versions
Current Runtime Summary
Open Positions By Version
Recent Signals
Recent Decisions
Validation / Promotion
Audit / History
```

---

# 21. Strategy Identity

```text
strategyId
name
description
status
createdAt
createdBy
```

---

# 22. Strategy Metadata Mutable?

非语义 metadata：

```text
display name
description
tags
```

可按治理修改。

---

# 23. Semantic Change

任何影响：

```text
indicator
signal
edge
decision
exit policy
parameter
```

的变更：

必须：

```text
new StrategyVersion
```

---

# 24. No In-Place Semantic Edit

---

# 25. StrategyVersion Lifecycle

至少正确表达：

```text
DRAFT
CANDIDATE
CHAMPION
RETIRED
```

实际状态以 04D/10A 正式模型为准。

---

# 26. DRAFT

允许：

```text
authoring / mutation before freeze
```

---

# 27. CANDIDATE

表示：

```text
frozen for validation
```

---

# 28. CHAMPION

表示：

```text
selected current production strategy version
```

---

# 29. RETIRED

不再作为新 Champion，

但历史 lineage仍保留。

---

# 30. Version Immutability Matrix

必须清楚：

```text
DRAFT
→ mutable only through typed allowed strategy authoring semantics

CANDIDATE
→ immutable

CHAMPION
→ immutable

RETIRED
→ immutable
```

---

# 31. DRAFT Mutation

也不能：

```text
arbitrary JSON Patch
```

应通过 typed config editor/commands。

---

# 32. `/strategies/versions`

职责：

```text
cross-strategy version inventory
```

---

# 33. Version List Columns

至少：

```text
StrategyVersion ID
Strategy
Version
Lifecycle State
Config Hash
Runtime Revision
Created At
Frozen At nullable
Candidate At nullable
Champion At nullable
Origin
Open Position Count
Validation State
```

---

# 34. Version Origin

至少：

```text
HUMAN_AUTHORED
CLONED
EXPERIMENT
AI_MUTATION
EVOLUTION
```

按正式模型。

---

# 35. AI Origin

只表示：

```text
candidate origin
```

不代表：

```text
AI authority
```

---

# 36. Version Detail

Route：

```text
/strategies/:strategyId/versions/:strategyVersionId
```

---

# 37. Version Detail Sections

至少：

```text
Identity
Lifecycle
StrategyConfigSnapshot
Indicator Configuration
Signal Configuration
Decision / Exit Configuration
Runtime Provenance
Validation Evidence
Promotion State
Open Positions
Recent Signals
Recent Decisions
Origin / Mutation Lineage
Audit
```

---

# 38. Version Identity

```text
strategyVersionId
strategyId
version
state
configSnapshotId
configHash
runtimeRevision
createdAt
createdBy
frozenAt nullable
```

---

# 39. Config Snapshot

```text
StrategyConfigSnapshotView
├── configSnapshotId
├── schemaVersion
├── parameters
├── indicatorConfigs
├── signalConfig
├── decisionConfig
├── exitConfig
├── timeframe
├── symbolScope
├── configHash
└── createdAt
```

---

# 40. Config Snapshot Must Be Canonical

UI显示：

```text
configHash
```

---

# 41. Raw JSON View

可以提供：

```text
canonical JSON read-only
```

---

# 42. No Raw JSON Edit For Frozen Versions

---

# 43. Typed Config View

优先使用：

```text
structured sections
```

---

# 44. Version Create

允许从：

```text
existing version clone
```

创建新 DRAFT。

---

# 45. Clone Semantics

```text
source version
→ copy semantic config
→ new DRAFT identity
```

---

# 46. Clone ≠ Edit Source

---

# 47. Clone Provenance

记录：

```text
sourceStrategyVersionId
```

---

# 48. Clone Permission

独立。

---

# 49. Create DRAFT

可通过：

```text
typed create command
```

---

# 50. No Production Side Effect

---

# 51. Freeze Candidate

如果正式流程：

```text
DRAFT → CANDIDATE
```

需要：

```text
typed command
config validation
hash freeze
Human/authorized actor
audit
```

---

# 52. Freeze Is Irreversible In Place

若 candidate需修改：

```text
clone/create new DRAFT
```

---

# 53. No “Unfreeze”

V1默认不提供。

---

# 54. Config Validation

展示：

```text
PASS
FAIL
INDETERMINATE
```

---

# 55. Validation Fail

不能 freeze。

---

# 56. StrategyVersion Compare

支持：

```text
Version A vs Version B
```

---

# 57. Compare Is Read-Only

---

# 58. Compare Dimensions

至少：

```text
config hash
timeframe
indicator configs
signal config
decision config
exit config
runtime revision
origin
validation status
promotion status
```

---

# 59. Semantic Diff

按 typed fields。

---

# 60. No Giant Raw JSON Diff As Only View

---

# 61. Diff Category

```text
ADDED
REMOVED
CHANGED
UNCHANGED
```

---

# 62. Financial Decimal Diff

精确 DecimalString。

---

# 63. Compare Does Not Rank

V1不输出：

```text
better version
winner
```

除非直接展示已有 evaluator result。

---

# 64. Evaluator Result

如显示：

必须标：

```text
Backtest Evaluator
Walk-Forward Robustness
Shadow Evidence
```

来源。

---

# 65. `/strategies/champion`

职责：

```text
current Champion state + history
```

---

# 66. Champion View

```text
ChampionView
├── strategyId
├── strategyVersionId
├── version
├── configHash
├── runtimeRevision
├── effectiveAt
├── promotionRequestId
├── promotionGateRef
├── approvedBy
├── switchedBy
├── openPositionsFromChampion
├── openPositionsFromOlderVersions
└── championHash
```

---

# 67. Champion Is Exact Version

不能仅显示：

```text
Strategy name
```

---

# 68. Champion History

至少：

```text
fromVersion
toVersion
promotionRequest
effectiveAt
actor
reason
```

---

# 69. Historical Champion

不重写历史。

---

# 70. Open Positions From Older Versions

Champion页必须显著显示：

```text
legacy/open positions still bound to older versions
```

---

# 71. No Position Migration

Champion switch后：

```text
existing Position stays with origin version
```

---

# 72. Champion Switch

只通过：

```text
Promotion governance
```

---

# 73. No “Set Champion” Generic Button

---

# 74. `/strategies/signals`

职责：

```text
signal observation workbench
```

---

# 75. Signal Workbench Filters

至少：

```text
Strategy
StrategyVersion
Symbol
Interval
Readiness
Signal State
Edge
Execution Context
Time Range
```

---

# 76. Signal Model

```text
SignalObservationView
├── signalId/ref
├── strategyVersionId
├── symbol
├── interval
├── sourceKlineRef
├── state
├── readiness
├── score
├── reasonCodes
├── observedAt
├── runtimeRevision
├── context
└── provenance
```

---

# 77. Signal State

正式：

```text
GREEN
RED
NEUTRAL
```

---

# 78. Readiness

正式分离：

```text
READY
NOT_READY
FAILED
```

以及需要时：

```text
INDETERMINATE
```

---

# 79. Signal Display

必须同时显示：

```text
state + readiness
```

---

# 80. Example

```text
GREEN + READY
```

可称：

```text
Ready GREEN
```

---

# 81. Another Example

```text
GREEN + NOT_READY
```

必须：

```text
not actionable / historical-last-state
```

---

# 82. NOT_READY ≠ NEUTRAL

---

# 83. FAILED ≠ RED

---

# 84. Score

```text
[-1, 1]
```

---

# 85. Score Is Not Probability

---

# 86. Signal Reason Codes

显示 stable codes + human labels。

---

# 87. No Human Message Parsing

---

# 88. Signal Timeline

按：

```text
source Kline time / evaluation time
```

显示。

---

# 89. Signal Edge

```text
SignalEdgeObservation
├── edgeType
├── fromState
├── toState
├── strategyVersionId
├── sourceKlineRef
├── provenance
├── createdAt
└── edgeHash
```

---

# 90. Edge Types

正式：

```text
BUY_TRIGGER
SELL_CANDIDATE
```

---

# 91. No Edge

可以：

```text
NONE
```

或无记录。

---

# 92. First Observation

必须：

```text
baseline / no edge
```

---

# 93. Transition Semantics

必须准确体现：

```text
RED → GREEN = BUY_TRIGGER
NEUTRAL → GREEN = BUY_TRIGGER
GREEN → RED = SELL_CANDIDATE
GREEN → GREEN = no edge
```

---

# 94. Frontend Does Not Recalculate Edge

---

# 95. Edge Provenance

至少：

```text
LIVE
RECOVERY_REPLAY
BACKTEST_REPLAY
SHADOW
```

或正式等价。

---

# 96. Recovery Replay

必须醒目标：

```text
REPLAY
NOT FRESH LIVE TRIGGER
```

---

# 97. Backtest Edge

标：

```text
BACKTEST
```

---

# 98. Shadow Edge

标：

```text
SHADOW
```

---

# 99. Live Edge

只有 backend正式标记：

```text
LIVE/FRESH
```

时可展示为 Live trigger。

---

# 100. Signal Workbench Layout

建议：

```text
FilterBar
CurrentSignalSummary
SignalTimeline
SignalStateTable
SignalEdgeTable
IndicatorEvidenceDrawer
MarketContextLink
DecisionRelations
```

---

# 101. CurrentSignalSummary

只针对：

```text
selected StrategyVersion + symbol + interval + context
```

---

# 102. Current Means Latest Authoritative Observation

不是：

```text
latest row client has cached
```

---

# 103. Current Signal Freshness

显示：

```text
asOf
source Kline
readiness
runtime revision
```

---

# 104. Stale Current Signal

不得显示：

```text
active GREEN
```

无 stale提示。

---

# 105. Indicator Evidence

Signal detail可查看：

```text
indicator values
readiness
params
```

---

# 106. Indicator Value

来自 runtime output。

---

# 107. No Browser Recompute

---

# 108. Kline Link

跳：

```text
/market/klines
```

带 sourceKline focus。

---

# 109. Decision Link

若 Signal产生 Decision：

可 deep-link。

---

# 110. No Decision

正常情况。

---

# 111. `/strategies/decisions`

职责：

```text
StrategyDecision explorer
```

---

# 112. Decision List Filters

至少：

```text
Strategy
StrategyVersion
Symbol
DecisionType
ReasonCode
ExecutionContext
Time Range
HasTradingIntent
```

---

# 113. Decision List Columns

至少：

```text
Decision ID
Strategy
Version
Symbol
Decision Type
Signal State
Signal Score
Source Kline
Decision Time
Reason Codes
Trading Intent Ref nullable
Execution Context
```

---

# 114. Decision Type

按 04E正式 model。

可能：

```text
OPEN_POSITION
CLOSE_POSITION
HOLD
NO_ACTION
```

---

# 115. Decision Is Not Trade

列表文案必须：

```text
Decision
```

---

# 116. Has Intent

单独：

```text
Yes / No
```

---

# 117. No Intent

不等于 Decision failure。

---

# 118. Decision Detail

Route：

```text
/strategies/decisions/:decisionId
```

---

# 119. Decision Detail Sections

至少：

```text
Identity
StrategyVersion
Runtime Revision
Market Input
Indicator Evidence
Signal
Signal Edge
Decision
Reason Codes
Decision Context
TradingIntent
TradeEligibility
RiskAdmission
ExecutionRequest
Order / Fill / Position Relations
Market Workbench Link
Audit / Timeline
```

---

# 120. Decision Identity

```text
decisionId
strategyId
strategyVersionId
runtimeRevision
symbol
interval
decisionType
decisionTime
executionContext
revision/hash
```

---

# 121. Source Kline

必须：

```text
exact Kline ref
openTime
closeTime
closed=true
```

---

# 122. Live Formal Decision

必须来自：

```text
Closed Kline
```

---

# 123. Historical Context

Backtest/Shadow可显示：

```text
dataset/run provenance
```

---

# 124. Indicator Evidence

至少：

```text
indicator name
params
value
readiness
```

---

# 125. Signal Evidence

```text
state
readiness
score
```

---

# 126. Edge Evidence

```text
edgeType
from
to
provenance
```

---

# 127. Decision Reasons

```text
reasonCodes
```

必须优先 machine-readable。

---

# 128. Optional Explanation

可有人类说明，

但 authority是：

```text
reason code + structured evidence
```

---

# 129. Trading Chain

如果存在：

```text
TradingIntent
```

detail显示完整后续。

---

# 130. No Intent

显示：

```text
No TradingIntent created
```

---

# 131. Intent Denied

显示：

```text
Eligibility/Risk outcome
```

---

# 132. Order Absent

正常，如果 upstream不通过。

---

# 133. Decision Timeline

按：

```text
source Kline closed
→ runtime evaluated
→ decision persisted
→ intent created
→ ...
```

真实 events。

---

# 134. No Fabricated Latency

若 timestamp不存在：

显示：

```text
not available
```

---

# 135. Runtime Provenance

必须显示：

```text
runtimeRevision
strategyVersionId
configHash
indicator framework version if available
```

---

# 136. Replayability

如果 backend提供：

```text
decisionHash
```

显示/copy。

---

# 137. Same Inputs Determinism

UI可链接：

```text
Replay / Backtest evidence
```

但 14F不执行 runtime重算。

---

# 138. No “Recalculate Decision” Button

---

# 139. `/strategies/promotion`

职责：

```text
Promotion Request / Gate governance view
```

---

# 140. Promotion Is Not Version Editing

---

# 141. Promotion Request Model

```text
PromotionRequestView
├── promotionRequestId
├── strategyId
├── candidateStrategyVersionId
├── currentChampionVersionId nullable
├── state
├── createdAt
├── createdBy
├── evidenceRefs
├── gateResult
├── gateHash
├── approvalState
├── executionState
└── requestHash
```

---

# 142. Promotion State

按 10A正式模型。

至少能表达：

```text
DRAFT
EVALUATING
READY_FOR_REVIEW
APPROVED
REJECTED
EXECUTED
STALE
```

或正式等价。

---

# 143. Gate Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 144. PASS ≠ Approved

---

# 145. Approved ≠ Executed

---

# 146. Executed ≠ Live Enabled

---

# 147. Promotion Evidence

至少：

```text
Backtest
Walk-Forward
Shadow
Candidate Validation
Robustness
Promotion Gate
```

---

# 148. Evidence Must Bind Exact Candidate

---

# 149. Candidate Config Hash

显示。

---

# 150. Current Champion Hash

显示。

---

# 151. Staleness

如果 current Champion在 review期间变化：

Promotion request可能：

```text
STALE
```

按 10A规则。

---

# 152. No Approval On Stale Context

---

# 153. Promotion Detail

Route：

```text
/strategies/promotion/:promotionRequestId
```

---

# 154. Promotion Detail Sections

至少：

```text
Candidate Identity
Current Champion
Validation Chain
Backtest Evidence
Walk-Forward Evidence
Shadow Evidence
Promotion Gate
Known Limitations
Approval
Execution
Champion Switch Result
Audit
```

---

# 155. No Aggregate “Score” As Sole Promotion Authority

---

# 156. Backtest Metrics

可展示：

```text
returns
drawdown
profit factor
trade count
```

但不能把盈利单一作为 Production approval。

---

# 157. Walk-Forward

显示：

```text
OOS aggregate
robustness
window evidence
```

---

# 158. Shadow

显示：

```text
shadow metrics
duration/sample
execution discrepancy
```

---

# 159. Promotion Gate

显示：

```text
criterion-by-criterion
```

---

# 160. PASS / FAIL / INDETERMINATE

统一状态语义。

---

# 161. Missing Evidence

```text
INDETERMINATE / BLOCKED
```

不是 PASS。

---

# 162. Approval

Human-only。

---

# 163. AI Cannot Approve Promotion

---

# 164. SYSTEM Cannot Approve Promotion

除非 10A明确非生产自动流程；V1 production promotion：

```text
Human
```

---

# 165. Approval Exact Binding

至少：

```text
promotionRequestId
candidateStrategyVersionId
candidateConfigHash
promotionGateHash
currentChampionVersionId
```

---

# 166. Champion Switch Execution

必须与 approval分离。

---

# 167. No One-Click Approve-And-Switch

V1建议：

```text
Approve
→ separate Execute Promotion
```

---

# 168. Execution

仍需要：

```text
permission
current context
expected revision/hash
```

---

# 169. Promotion Execute

只改变：

```text
Champion selection
```

---

# 170. It Does Not

```text
enable Live
arm Guard
activate RiskPolicy
migrate Positions
```

---

# 171. Existing Position Count

Promotion执行前显示：

```text
open positions on current Champion
open positions on older versions
```

---

# 172. After Switch

旧 Position：

```text
unchanged
```

---

# 173. Signal State After Champion Switch

新 Champion需要：

```text
runtime warm-up/readiness
```

不能假定：

```text
previous Champion signal transfers
```

---

# 174. First Signal Baseline

新 Champion首次观察：

```text
no edge
```

---

# 175. No Buy Trigger Just Because New Champion Starts GREEN

---

# 176. Promotion Timeline

至少：

```text
candidate frozen
validation started
backtest pass/fail
walk-forward
shadow
gate
approval
execution
Champion changed
```

---

# 177. Research Origins

Promotion detail可显示：

```text
Experiment
AI Proposal
MutationPlan
Evolution Program
```

---

# 178. AI Proposal Boundary

必须明确：

```text
AI Proposal
→ typed MutationPlan
→ DRAFT StrategyVersion
```

---

# 179. No AI Proposal Direct To Champion

---

# 180. Strategy Authoring

14F允许定义：

```text
DRAFT config editor
```

但必须 typed。

---

# 181. DRAFT Editor Fields

由正式 StrategyConfig schema生成/绑定。

至少可能：

```text
symbol scope
timeframe
indicator configs
signal thresholds
decision rules
exit mode
profit threshold
trailing settings
```

---

# 182. No Free-Form Arbitrary JSON Patch

---

# 183. Indicator Config Editor

每 indicator：

```text
type
parameters
enabled
```

参数来自：

```text
IndicatorDefinition
```

---

# 184. Validation

前端仅做：

```text
syntactic / usability validation
```

Backend做 authoritative validation。

---

# 185. Strategy Config Semantic Validation

例如：

```text
period > 0
threshold range
indicator dependencies
exit mode requirements
```

authority在 backend。

---

# 186. Financial Decimal

使用：

```text
DecimalString
```

---

# 187. No JS Float Validation For Exact Finance

---

# 188. DRAFT Save

使用：

```text
typed command
expectedRevision
Idempotency-Key
```

---

# 189. DRAFT Concurrency

409：

```text
refresh / compare
```

---

# 190. No Last-Write-Wins

---

# 191. DRAFT Save ≠ Freeze

---

# 192. Freeze Action

单独：

```text
Freeze as Candidate
```

---

# 193. Freeze Confirmation

显示：

```text
StrategyVersion
configHash
validation result
mutation consequences
```

---

# 194. Freeze Consequence

明确：

```text
this version becomes immutable
```

---

# 195. No Edit Button On Candidate/Champion

---

# 196. Clone Button

允许：

```text
Clone to New Draft
```

---

# 197. Clone Default Source

当前 version。

---

# 198. Clone Does Not Copy Runtime History

只复制：

```text
strategy semantic config
```

---

# 199. Clone Does Not Copy Validation PASS

新 DRAFT：

```text
no inherited validation evidence
```

---

# 200. Compare After Clone

支持：

```text
source vs new draft
```

---

# 201. Signal Current State API

建议：

```http
GET /api/v1/strategies/signals/current
```

Query：

```text
strategyVersionId
symbol
interval
context
```

---

# 202. Signal History API

```http
GET /api/v1/strategies/signals
```

支持：

```text
cursor
time range
state
readiness
edge
```

---

# 203. Decision API

```http
GET /api/v1/strategies/decisions
GET /api/v1/strategies/decisions/{decisionId}
```

---

# 204. Strategy API

建议：

```http
GET /api/v1/strategies
GET /api/v1/strategies/{strategyId}
GET /api/v1/strategies/{strategyId}/versions
GET /api/v1/strategies/{strategyId}/versions/{strategyVersionId}
```

---

# 205. DRAFT Create/Clone

仅 formal authoring支持时：

```http
POST /api/v1/strategies/{strategyId}/versions
POST /api/v1/strategies/{strategyId}/versions/{strategyVersionId}/clone
```

---

# 206. DRAFT Update

建议 typed：

```http
PUT /api/v1/strategies/{strategyId}/versions/{strategyVersionId}/draft-config
```

或 typed command endpoint。

---

# 207. No Generic PATCH

禁止：

```http
PATCH /api/v1/strategies/versions/{id}
{
  "state": "CHAMPION"
}
```

---

# 208. Freeze Endpoint

如果 formal capability：

```http
POST /api/v1/strategies/{strategyId}/versions/{strategyVersionId}/candidate-freeze
```

---

# 209. Champion API

```http
GET /api/v1/strategies/champion
GET /api/v1/strategies/champion/history
```

---

# 210. No Direct Champion Set API

Champion mutation仅通过：

```text
Promotion execution
```

---

# 211. Promotion APIs

```http
GET /api/v1/strategies/promotions
GET /api/v1/strategies/promotions/{promotionRequestId}
POST /api/v1/strategies/promotions
POST /api/v1/strategies/promotions/{id}/approvals
POST /api/v1/strategies/promotions/{id}/execution-requests
```

具体复用 10A contracts。

---

# 212. Approval Idempotency

12I。

---

# 213. Expected Revision / Hash

Promotion approve/execute必须：

```text
exact current state
```

---

# 214. No Automatic Approval Retry With New Intent

---

# 215. Signal/Decision Read Is Read-Only

GET不能：

```text
trigger StrategyRuntime.evaluate()
```

---

# 216. No On-Demand Recompute From UI

---

# 217. Historical Decision Source

从：

```text
persisted authoritative output
```

读取。

---

# 218. Backtest Decision Source

从：

```text
BacktestRun artifact/read model
```

读取。

---

# 219. No Live/Backtest Mix

---

# 220. Execution Context

所有 Signal/Decision rows：

```text
LIVE
PAPER
BACKTEST
SHADOW
```

明确。

---

# 221. Paper Signal

如果 Paper runtime产生：

标：

```text
PAPER
```

---

# 222. Live Signal

标：

```text
LIVE
```

但不等于 LiveTradingControl enabled。

---

# 223. Strategy Runtime Summary

Champion页显示：

```text
runtime state
last evaluation
current signal readiness
last decision
```

---

# 224. Runtime State

至少：

```text
READY
WARMING_UP
NOT_READY
FAILED
UNKNOWN
```

按实际 backend。

---

# 225. WARMING_UP

不能显示：

```text
NEUTRAL
```

替代。

---

# 226. Runtime Failure

显示 reason。

---

# 227. Runtime Revision

精确显示。

---

# 228. Current Champion Runtime

与：

```text
Champion identity
```

分开。

---

# 229. Champion Exists But Runtime Not Ready

允许。

---

# 230. Champion Page Must Show This Explicitly

---

# 231. Strategy Version Validation

版本 detail可汇总：

```text
Backtest state
Walk-Forward state
Shadow state
Promotion readiness
```

---

# 232. No Overall “Good Strategy” Label

---

# 233. Backtest Metrics

事实展示。

---

# 234. Profitability

不作为：

```text
software correctness
```

---

# 235. Robustness

展示 evaluator结果和 evidence。

---

# 236. Signal Workbench Table

建议列：

```text
Time
StrategyVersion
Symbol
Interval
Readiness
Signal
Score
Edge
Context
Source Kline
Reason Codes
```

---

# 237. Edge Column

不能通过前端 previous row计算。

---

# 238. Decision Table

建议列：

```text
Decision Time
Decision Type
StrategyVersion
Symbol
Signal
Score
Reason Codes
Intent?
Context
```

---

# 239. Current Signal Card

显示：

```text
latest observation time
Kline close time
readiness
state
score
edge if current event has one
```

---

# 240. If Last Observation Not Ready

卡片：

```text
Current Signal State: NOT_READY
Last observed color: GREEN
```

可以这样分开。

---

# 241. No “Current GREEN” Shortcut

---

# 242. Signal Score Precision

DecimalString。

---

# 243. Indicator Values

DecimalString。

---

# 244. Price Values

DecimalString。

---

# 245. Time

Instant UTC。

---

# 246. Reason Codes

UPPER_SNAKE_CASE。

---

# 247. Version Hash

可 copy。

---

# 248. Config Hash

可 copy。

---

# 249. Runtime Revision

可 copy。

---

# 250. Decision Hash

可 copy。

---

# 251. Cross-Links — Market

Signal/Decision：

```text
View source Kline
```

---

# 252. Cross-Links — Trading

Decision：

```text
TradingIntent
ExecutionRequest
Order
Fill
Position
```

---

# 253. Cross-Links — Research

Version：

```text
Backtest
Experiment
Walk-Forward
Shadow
AI Origin
Evolution
```

---

# 254. Cross-Links — Promotion

Candidate：

```text
Promotion Request
```

---

# 255. Cross-Links — Open Positions

Version detail显示：

```text
open positions originating from version
```

---

# 256. Open Positions Block Retirement?

如果正式 business rule如此：

UI显示 blocker。

不自行决定。

---

# 257. Retired Version With Open Positions

仍必须可查看。

---

# 258. No Delete StrategyVersion

V1不提供。

---

# 259. No Delete Strategy With History

---

# 260. Archive/Retire

只在 formal lifecycle command存在时。

---

# 261. Audit

所有 version mutation / freeze / promotion必须 backend audit。

---

# 262. UI Audit Links

有 permission时：

```text
View Audit
```

---

# 263. Actor

显示：

```text
createdBy
frozenBy
approvedBy
executedBy
```

---

# 264. AI Origin

显示：

```text
AI_SESSION proposal
```

但 freeze/approve/execution actor必须区分。

---

# 265. Initiator vs Effective Actor

遵 12A。

---

# 266. No AI Attribution As Human

---

# 267. Strategy Origin Lineage

建议：

```text
StrategyVersionLineage
├── originType
├── sourceVersionId nullable
├── experimentRunId nullable
├── aiProposalId nullable
├── mutationPlanId nullable
├── evolutionRunId nullable
└── lineageHash
```

---

# 268. Origin Lineage Is Immutable

---

# 269. AI Proposal Link

跳：

```text
/research/ai
```

具体 detail route后续 14G 定义。

---

# 270. Version Compare Route

可通过：

```text
/strategies/versions?compare=a,b
```

或专用：

```text
/strategies/compare?a=...&b=...
```

---

# 271. Recommendation

V1使用：

```text
query-driven compare drawer/page
```

避免新增过多 route。

---

# 272. Compare URL

可复制。

---

# 273. No Secret Config

Strategy config不应包含 SecretMaterial。

若发现：

```text
block publication/render with safe redaction
```

---

# 274. System Config Boundary

Strategy Version detail不显示/修改：

```text
generic system config
```

---

# 275. Feature Flag Boundary

不把 feature flags塞入 StrategyVersion。

---

# 276. Risk Boundary

RiskPolicy不属于 Strategy config。

---

# 277. Profit Exit Config

属于：

```text
Strategy/Position exit semantics
```

不是 RiskPolicy。

---

# 278. Strategy Runtime Determinism

UI显示：

```text
runtimeRevision
configHash
dataset/source refs
```

帮助解释。

---

# 279. No “Latest Runtime” Rewrite Historical Decision

历史 Decision保留其 runtimeRevision。

---

# 280. Replay Comparison

V1可显示：

```text
same decisionHash across replay evidence
```

若已有。

---

# 281. No Browser Replay Engine

---

# 282. SSE Integration

相关事件：

```text
StrategyVersionCreated
StrategyVersionFrozen
ChampionChanged
SignalObserved
SignalEdgeObserved
StrategyDecisionCreated
PromotionRequestChanged
PromotionGateChanged
PromotionApproved
PromotionExecuted
```

复用现有正式 event。

---

# 283. No Duplicate Event Invention

---

# 284. SSE Strategy Page

Version list：

```text
invalidate/refetch
```

---

# 285. Champion Change

立即刷新：

```text
Champion page
strategy detail
global strategy summary
```

---

# 286. Signal Events

Signal Workbench可：

```text
append/refresh
```

但 revision-aware。

---

# 287. Decision Events

Decision list/detail：

```text
invalidate/refetch
```

---

# 288. Promotion Events

Promotion page：

```text
refresh exact request
```

---

# 289. Duplicate SSE

不重复 row。

---

# 290. Out-Of-Order SSE

不回退 newer lifecycle state。

---

# 291. RESYNC_REQUIRED

REST reload。

---

# 292. SSE Disconnected

Signal page显示：

```text
Realtime updates unavailable
```

---

# 293. No Signal Recalculation During Disconnect

---

# 294. Offline

version read可继续显示 stale cache，

mutations：

```text
disabled
```

---

# 295. Draft Editor Offline

不提交。

---

# 296. No Local Offline Save As Authority

可选 local unsaved form state，

但不是 StrategyVersion。

---

# 297. Frontend File Structure

建议：

```text
unm/src/pages/strategies/
├── StrategiesPage.vue
├── StrategyDetailPage.vue
├── StrategyVersionsPage.vue
├── StrategyVersionDetailPage.vue
├── ChampionPage.vue
├── SignalsPage.vue
├── DecisionsPage.vue
├── DecisionDetailPage.vue
├── PromotionsPage.vue
├── PromotionDetailPage.vue
├── components/
│   ├── StrategyIdentityPanel.vue
│   ├── StrategyVersionTable.vue
│   ├── StrategyVersionStateBadge.vue
│   ├── StrategyConfigSnapshotPanel.vue
│   ├── StrategyVersionDiff.vue
│   ├── StrategyVersionLineage.vue
│   ├── ChampionSummary.vue
│   ├── ChampionHistory.vue
│   ├── SignalStateBadge.vue
│   ├── SignalReadinessBadge.vue
│   ├── SignalEdgeBadge.vue
│   ├── CurrentSignalSummary.vue
│   ├── SignalTimeline.vue
│   ├── IndicatorEvidenceTable.vue
│   ├── StrategyDecisionTable.vue
│   ├── DecisionEvidencePanel.vue
│   ├── PromotionGatePanel.vue
│   ├── PromotionEvidencePanel.vue
│   ├── PromotionApprovalPanel.vue
│   └── StrategyRelations.vue
├── strategy.api.ts
├── strategy.types.ts
├── strategy.adapters.ts
├── strategy.events.ts
└── strategy.spec.ts
```

---

# 298. Optional Draft Editor

若实现：

```text
components/StrategyDraftEditor.vue
```

只对：

```text
DRAFT
```

---

# 299. No Editor On Candidate/Champion

---

# 300. Reuse 14A Components

```text
QspStatusBadge
QspEntityLink
QspUtcTime
QspCopyId
QspStaleBanner
QspUnknownBanner
```

---

# 301. Signal-Specific Badges

独立：

```text
QspSignalStateBadge
QspSignalReadinessBadge
QspSignalEdgeBadge
```

---

# 302. Why Separate

因为：

```text
GREEN
```

不是：

```text
healthy/success
```

---

# 303. Accessibility

Signal必须：

```text
text + icon/shape + color
```

---

# 304. Current Champion Badge

独立：

```text
CHAMPION
```

---

# 305. Candidate Badge

独立：

```text
CANDIDATE
```

---

# 306. No “Best” Badge

---

# 307. Draft Editor Architecture

typed form schema：

```text
StrategyConfigFormModel
```

---

# 308. DTO Adapter

```text
API StrategyConfigSnapshot
→ form model
```

仅 DRAFT。

---

# 309. Save Adapter

```text
form model
→ typed update command
```

---

# 310. Backend Validation

authoritative。

---

# 311. Validation Errors

stable field codes。

---

# 312. No Free-Text Parsing

---

# 313. Draft Dirty State

页面离开提示。

---

# 314. No Autosave To Backend V1

避免 accidental semantic mutation。

---

# 315. Explicit Save

---

# 316. Save Success

显示：

```text
new revision
new configHash
```

---

# 317. Freeze Button

只有：

```text
DRAFT
+ permission
+ backend capability true
```

---

# 318. Version Capabilities

建议：

```text
StrategyVersionCapabilities
├── canEditDraft
├── canClone
├── canFreezeCandidate
├── canCreatePromotionRequest
├── blockers
├── revision
└── capabilityHash
```

---

# 319. Capability Backend Authority

---

# 320. Promotion Capabilities

```text
PromotionCapabilities
├── canApprove
├── canExecute
├── blockers
├── expectedChampionVersion
├── requestRevision
├── gateHash
└── capabilityHash
```

---

# 321. Frontend Does Not Infer Approval Eligibility

---

# 322. Promotion Approval Confirmation

至少：

```text
Candidate StrategyVersion
Candidate Config Hash
Current Champion
Promotion Gate Result
Promotion Gate Hash
Backtest/WF/Shadow evidence refs
Known limitations
```

---

# 323. Execution Confirmation

至少：

```text
Approved request
Candidate version
Current Champion expected
Open positions on old versions
Expected new Champion
```

---

# 324. No Live Enable In Confirmation

---

# 325. Champion Switch Result

显示：

```text
old Champion
new Champion
effectiveAt
actor
```

---

# 326. Runtime Warm-Up

switch后显示：

```text
WARMING_UP / NOT_READY
```

直到 backend READY。

---

# 327. No Carryover Signal Edge

---

# 328. Signal Workbench Real-Time UX

顶部：

```text
StrategyVersion
Symbol
Interval
Context
Realtime connection
Current readiness
Current state
Score
Last edge
Last decision
```

---

# 329. Live Signal Freshness

必须显示：

```text
last source Kline closeTime
evaluationAt
```

---

# 330. No Browser Age Threshold Authority

---

# 331. Signal History Pagination

cursor-based。

---

# 332. Decision History Pagination

cursor-based。

---

# 333. Promotion History Pagination

cursor-based。

---

# 334. Version List Pagination

如数量小可普通分页，

仍 server-side。

---

# 335. Sort Allowlist

backend控制。

---

# 336. Filter URL State

Signal：

```text
/strategies/signals?strategyVersionId=...&symbol=...
```

---

# 337. Decision：

```text
/strategies/decisions?strategyVersionId=...&decisionType=...
```

---

# 338. Promotion：

```text
/strategies/promotion?state=READY_FOR_REVIEW
```

---

# 339. No Secrets In URL

---

# 340. Deep Link

所有 detail可 refresh。

---

# 341. StrategyVersion Deep Link From Trading

14D链接到：

```text
/strategies/:strategyId/versions/:strategyVersionId
```

---

# 342. Decision Deep Link From Trading

到：

```text
/strategies/decisions/:decisionId
```

---

# 343. Market Workbench Focus

Decision：

```text
View on Market
```

带：

```text
sourceKline
strategyVersion
```

---

# 344. Backtest Deep Link

Version detail：

```text
/research/backtests?strategyVersionId=...
```

---

# 345. Walk-Forward Deep Link

同理。

---

# 346. Shadow Deep Link

同理。

---

# 347. Open Positions Deep Link

```text
/trading/positions?strategyVersionId=...
```

---

# 348. Promotion Evidence Navigation

从 Promotion detail进入 exact：

```text
BacktestRun
WalkForwardRun
ShadowRun
```

---

# 349. No “Latest run” Shortcut As Evidence

必须：

```text
exact evidence refs
```

---

# 350. Strategy Metrics

Version detail可展示：

```text
validation metrics
```

但必须标来源 run。

---

# 351. No Cross-Run Metric Mix

---

# 352. Research Evidence Freshness

如果 Promotion context要求，

显示：

```text
applicable / stale
```

---

# 353. No Stale Evidence PASS

---

# 354. Champion History Audit

必须可追溯：

```text
promotion request
approval actor
execution actor
gate hash
```

---

# 355. System Config Change

不能改变历史 Strategy semantic output。

---

# 356. Strategy Config Hash

不包含 Secret。

---

# 357. Feature Flag

不能改变 Strategy BUY/SELL semantics。

---

# 358. If Semantics Change

必须：

```text
new StrategyVersion
```

---

# 359. Strategy Runtime No I/O

UI帮助可说明：

```text
deterministic runtime
```

---

# 360. No Runtime “Test” Button That Calls Live Adapters

---

# 361. Preview

如果未来做 preview：

必须用：

```text
historical/replay safe context
```

不在14F V1。

---

# 362. API Security

所有：

```text
authenticated
authorized
validated
bounded
```

---

# 363. No Raw Class Name / Script Upload

---

# 364. No Arbitrary File Path

---

# 365. No Arbitrary Expression Eval

---

# 366. No AI Prompt In Strategy Config

AI proposal separate。

---

# 367. No Credential Ref In Strategy Config Unless Explicit Safe Metadata

默认：

```text
none
```

---

# 368. Strategy Draft Validation

拒绝：

```text
unknown indicator type
unsupported interval
invalid decimal
unknown exit mode
out-of-range score threshold
```

---

# 369. Indicator Registry

UI从 backend读取：

```text
IndicatorDefinitionCatalog
```

---

# 370. No Hardcoded Indicator Parameter Rules In UI As Authority

可做 convenience。

---

# 371. Indicator Catalog API

建议：

```http
GET /api/v1/strategies/indicator-definitions
```

---

# 372. Signal Config Schema

同理可由 backend typed metadata支持。

---

# 373. Avoid Generic Dynamic Form Explosion

V1可以针对已知 Indicator类型实现 typed components。

---

# 374. Static Type Safety Preferred

---

# 375. Runtime Revision Catalog

不需要用户选择任意 runtime revision。

StrategyVersion由系统绑定。

---

# 376. No “Run With Latest Runtime” For Historical Version

---

# 377. Migration Of Old Version To New Runtime

若未来需要：

应创建：

```text
new StrategyVersion / explicit compatibility process
```

不在 UI静默替换。

---

# 378. API Financial Precision

全部 DecimalString。

---

# 379. No `double` In Backend DTO For Strategy Decimal

---

# 380. Frontend No Number Business Logic

---

# 381. Time Ordering

Signals/Decisions：

```text
source Kline openTime/closeTime + evaluation sequence
```

按 backend确定。

---

# 382. Same Timestamp

稳定 tie-break：

```text
revision/id
```

---

# 383. No Browser Arrival Order

---

# 384. Signal Table Current Row

不能因为 SSE晚到旧事件：

覆盖 newer state。

---

# 385. Revision-Aware

---

# 386. Strategy Runtime Error

Signal/Decision page显示：

```text
runtime FAILED
reason
last successful evaluation
```

---

# 387. No Last Successful Signal As Current Without Warning

---

# 388. Warming-Up

显示：

```text
NOT_READY / WARMING_UP
```

---

# 389. Indicator Insufficient History

显示原因。

---

# 390. Market Gap

Signal not ready可能来自：

```text
market gap
```

可以 deep-link Market Health。

---

# 391. Risk Does Not Affect Signal Color

Signal与 Trade Admission分层。

---

# 392. Example

```text
Signal GREEN READY
→ BUY_TRIGGER
→ Decision OPEN_POSITION
→ Intent
→ Risk DENY
```

Signal页仍显示：

```text
GREEN / BUY_TRIGGER
```

Trading chain显示：

```text
Risk denied
```

不能把 Signal改成 RED。

---

# 393. Likewise NO_CAPITAL

不改变 Signal。

---

# 394. Exit Decision

可能：

```text
SELL_CANDIDATE
+ profit condition
→ CLOSE_POSITION
```

Signal/Decision页面分别显示 evidence。

---

# 395. No Browser Profit Condition Evaluation

---

# 396. Decision Reason Codes

可以包括：

```text
SELL_SIGNAL_PRESENT
PROFIT_THRESHOLD_MET
TRAILING_TRIGGERED
NO_CAPITAL
...
```

以正式 backend codes。

---

# 397. No Free-Text “AI explanation” As Decision Authority

AI可解释，

但事实来自 structured decision evidence。

---

# 398. AI Explanation Section

V1可选。

若存在：

必须标：

```text
AI-generated explanation
non-authoritative
```

---

# 399. No AI Rewrite Reason Codes

---

# 400. Version Origin — AI

显示：

```text
AI proposal ID
mutation plan ID
human/materialization actor
```

---

# 401. AI Boundary Notice

AI-origin version detail：

```text
AI proposed; QSP deterministic validation and Human governance applied.
```

---

# 402. Promotion Approval UI

AI-origin与Human-origin遵同一 gate。

---

# 403. No Easier AI Path

---

# 404. Backend Read Facades

建议：

```text
strategy.api.StrategyCatalogQuery
strategy.api.StrategyVersionQuery
strategy.api.SignalObservationQuery
strategy.api.StrategyDecisionQuery
strategy.api.ChampionQuery
evolution/research promotion public query
```

按现有 module contracts。

---

# 405. No Internal Repository Access

---

# 406. Promotion Cross-Module

10A governance可能位于：

```text
evolution / strategy / research
```

14F只能调用 public API。

---

# 407. No New Promotion Authority In Web Layer

---

# 408. Query Operation IDs

12J建议：

```text
strategy.catalog
strategy.detail
strategy.versions.list
strategy.version.detail
strategy.champion.current
strategy.champion.history
strategy.signals.current
strategy.signals.list
strategy.decisions.list
strategy.decisions.detail
strategy.promotions.list
strategy.promotions.detail
```

---

# 409. Workload Class

```text
OPERATIONAL
```

---

# 410. Historical Signal/Decision Query

bounded/cursor。

---

# 411. No Full Strategy History Scan

---

# 412. Index Expectations

至少：

```text
StrategyVersion(strategyId,state,version)
Signal(strategyVersionId,symbol,time)
Decision(strategyVersionId,symbol,decisionTime)
Promotion(candidateVersionId,state)
Champion history(strategyId,effectiveAt)
Position(strategyVersionId,state)
```

以正式 DB spec为准。

---

# 413. Redis

仅可 cache。

---

# 414. Redis Loss

Strategy authority仍来自 PostgreSQL。

---

# 415. No Champion Authority In Redis

---

# 416. SSE Event Invalidation Map

建议：

```text
StrategyVersionCreated → versions/catalog
StrategyVersionFrozen → version/catalog
ChampionChanged → champion/catalog/version
SignalObserved → signals/current
SignalEdgeObserved → signals
StrategyDecisionCreated → decisions
PromotionChanged → promotions
```

---

# 417. No Browser State Machine Replay

---

# 418. Mutation UX

DRAFT save：

```text
explicit save
```

Freeze：

```text
explicit confirm
```

Promotion approve：

```text
dedicated review
```

Promotion execute：

```text
dedicated confirm
```

---

# 419. Mutation Unknown Outcome

timeout：

```text
Outcome unknown
→ query authoritative version/promotion state
```

---

# 420. No Automatic New Idempotency-Key Retry

---

# 421. Concurrency

all mutable draft/promotion commands：

```text
expectedRevision
```

---

# 422. Freeze Concurrency

config changed since review：

```text
409
```

---

# 423. Promotion Concurrency

Champion changed：

```text
stale / 409
```

---

# 424. No Approval Against Stale Gate Hash

---

# 425. Permission Change

open page mutation controls refresh/remove。

---

# 426. Offline

read stale allowed，

mutations disabled。

---

# 427. Accessibility

必须：

```text
Signal not color-only
Version state not color-only
Promotion status text
diff accessible
timeline keyboard accessible
config form labels
approval dialogs focus-managed
```

---

# 428. Signal Score

提供 numeric/text。

---

# 429. Diff

不只颜色：

```text
ADDED / REMOVED / CHANGED labels
```

---

# 430. Chart

Signal timeline如用 chart：

必须有 table alternative。

---

# 431. Responsive

Desktop优先。

---

# 432. Narrow View

保留：

```text
Version
State
Champion
Signal Readiness
Signal
Decision
```

---

# 433. Mobile

V1 read-only为主。

Promotion approval/execution可要求 desktop。

---

# 434. Security

禁止：

```text
arbitrary code input
raw SQL
shell
secret
credential
production endpoint URLs
```

在 Strategy config。

---

# 435. XSS

Strategy description/reason text：

escaped。

---

# 436. Config Rich Text

V1不用 HTML rich text。

---

# 437. Markdown Description

如支持：

```text
safe renderer
```

但 V1可仅 plain text。

---

# 438. Browser Console

不打印完整 sensitive audit/promotion payload。

---

# 439. Frontend Telemetry

不记录完整 config values if classified sensitive。

一般 strategy config非个人敏感，但仍避免全量 payload telemetry。

---

# 440. Audit

version create/update/freeze：

必须记录。

Promotion approve/execute：

必须记录。

---

# 441. Read Views

普通浏览不写业务审计。

---

# 442. Strategy Retire

如 formal capability：

必须 audit。

---

# 443. No Delete History

---

# 444. Tests — Strategy Version Backend

至少：

```text
create DRAFT
update DRAFT
revision conflict
freeze Candidate
candidate immutable
champion immutable
retired immutable
clone to new DRAFT
clone does not inherit validation PASS
```

---

# 445. Tests — Config Hash

```text
same canonical config → same hash
semantic change → new hash
ordering noise does not change canonical hash
```

---

# 446. Tests — StrategyVersion Lineage

```text
human
clone
experiment
AI mutation
evolution
```

---

# 447. Tests — Champion

```text
current Champion
history
switch
old Position remains old version
new Champion not automatically Live
```

---

# 448. Tests — Signal

至少：

```text
GREEN READY
GREEN NOT_READY
RED READY
NEUTRAL READY
FAILED
score
reason codes
```

---

# 449. Tests — Edge

```text
first observation no edge
RED→GREEN BUY_TRIGGER
NEUTRAL→GREEN BUY_TRIGGER
GREEN→RED SELL_CANDIDATE
GREEN→GREEN none
recovery replay
backtest replay
shadow
```

---

# 450. No Frontend Edge Derivation Test

mock history：

如果 backend edge absent，

UI不得自行生成。

---

# 451. Tests — Decision

```text
source closed Kline
StrategyVersion
runtimeRevision
indicator evidence
signal evidence
edge
reason codes
intent absent
intent present
risk denied
order present
```

---

# 452. No Frontend Recompute Test

打开 Decision detail：

```text
does not call StrategyRuntime.evaluate
```

---

# 453. GET Read-Only Test

Signal/Decision/Champion/Promotion GET：

```text
no mutation
```

---

# 454. No Exchange Call Test

Strategy pages：

```text
no Exchange network call
```

---

# 455. Promotion Tests

至少：

```text
candidate exact identity
gate PASS
gate FAIL
gate INDETERMINATE
PASS not approved
approved not executed
stale current Champion
execute changes Champion
execute does not enable Live
execute does not alter Positions
```

---

# 456. AI Boundary Test

AI actor：

```text
cannot approve
cannot execute
cannot switch Champion
```

---

# 457. SYSTEM Boundary Test

production approval/execution：

deny unless formal permission policy explicitly allows; V1 Human-only。

---

# 458. Permission Tests

```text
viewer
researcher
strategy governor
trading operator
live admin
system admin without promotion permission
```

---

# 459. Data Leak Tests

unauthorized config/evidence not serialized。

---

# 460. PostgreSQL Testcontainers

覆盖：

```text
version queries
signals time range
decisions time range
promotion lookup
champion history
open positions by version
```

---

# 461. No H2

---

# 462. Redis Loss Test

Champion/version/signal/decision correctness不变。

---

# 463. Frontend Unit Tests — Version

```text
DRAFT edit
CANDIDATE no edit
CHAMPION no edit
clone
freeze warning
config hash
```

---

# 464. Frontend Unit Tests — Compare

```text
added
removed
changed
unchanged
decimal exact
```

---

# 465. Frontend Unit Tests — Champion

```text
Champion != latest
legacy positions
runtime warming
history
```

---

# 466. Frontend Unit Tests — Signal

```text
state/readiness separated
not-ready green
failed
score
edge provenance
```

---

# 467. Frontend Unit Tests — Decision

```text
decision not trade
no intent
intent denied
order relation
market link
```

---

# 468. Frontend Unit Tests — Promotion

```text
PASS not approved
approved not executed
stale
exact hashes
AI origin
```

---

# 469. Mutation UX Tests

```text
idempotency
expectedRevision
409
unknown outcome
permission revoked
offline
```

---

# 470. Accessibility Tests

badges/diff/table/dialog。

---

# 471. SSE Tests

```text
SignalObserved
old signal ignored
DecisionCreated
ChampionChanged
PromotionChanged
disconnect/resync
```

---

# 472. No Old Signal Regression

newer READY signal后收到旧 event：

不得覆盖。

---

# 473. Playwright Scenario Set

建议新增：

```text
E2E-UI-STRATEGY-VERSION-LIFECYCLE-001
E2E-UI-STRATEGY-CONFIG-IMMUTABILITY-001
E2E-UI-STRATEGY-SIGNAL-READINESS-001
E2E-UI-STRATEGY-SIGNAL-EDGE-001
E2E-UI-STRATEGY-DECISION-LINEAGE-001
E2E-UI-STRATEGY-CHAMPION-SWITCH-001
E2E-UI-STRATEGY-POSITION-LINEAGE-001
E2E-UI-STRATEGY-PROMOTION-GATE-001
E2E-UI-STRATEGY-AI-BOUNDARY-001
E2E-UI-STRATEGY-PERMISSION-001
E2E-UI-STRATEGY-SSE-RESYNC-001
```

---

# 474. `E2E-UI-STRATEGY-VERSION-LIFECYCLE-001`

```text
create DRAFT
→ edit
→ save
→ config hash changes
→ freeze Candidate
→ edit unavailable
→ clone to new DRAFT
```

---

# 475. `E2E-UI-STRATEGY-CONFIG-IMMUTABILITY-001`

```text
Candidate
→ direct API update attempt
→ denied
→ UI remains immutable
```

---

# 476. `E2E-UI-STRATEGY-SIGNAL-READINESS-001`

```text
last state GREEN
→ runtime NOT_READY
→ UI shows NOT_READY + last GREEN separately
→ no actionable current GREEN
```

---

# 477. `E2E-UI-STRATEGY-SIGNAL-EDGE-001`

```text
first signal GREEN
→ no edge

GREEN→GREEN
→ no edge

RED→GREEN
→ BUY_TRIGGER

recovery replay RED→GREEN
→ BUY_TRIGGER REPLAY
→ not Live trigger
```

---

# 478. `E2E-UI-STRATEGY-DECISION-LINEAGE-001`

```text
Closed Kline
→ Indicator
→ Signal
→ Edge
→ Decision
→ Intent
→ Eligibility
→ Order/Fill if allowed
```

全部 deep-link。

---

# 479. `E2E-UI-STRATEGY-CHAMPION-SWITCH-001`

```text
V1 Champion
→ V2 Candidate validation PASS
→ Human approval
→ Execute promotion
→ V2 Champion
→ Live unchanged
```

---

# 480. `E2E-UI-STRATEGY-POSITION-LINEAGE-001`

```text
Position opened on V1
→ Champion switch V2
→ Position still V1
→ V1 exit config preserved
```

---

# 481. `E2E-UI-STRATEGY-PROMOTION-GATE-001`

```text
Gate PASS
→ not approved
→ Human approves
→ not yet Champion
→ separate execute
→ Champion changes
```

---

# 482. `E2E-UI-STRATEGY-AI-BOUNDARY-001`

```text
AI proposal
→ MutationPlan
→ DRAFT
→ Candidate
→ AI cannot approve
→ AI cannot execute promotion
```

---

# 483. `E2E-UI-STRATEGY-PERMISSION-001`

```text
STRATEGY_READ only
→ read
→ no edit/freeze/promotion approve
→ direct API denied
```

---

# 484. `E2E-UI-STRATEGY-SSE-RESYNC-001`

```text
signal changes during disconnect
→ reconnect
→ resync
→ current authoritative state
→ no duplicate edge
```

---

# 485. Traceability Candidate Requirements

13C至少新增：

```text
QSP-14F-REQ-001 frozen Candidate/Champion StrategyVersion must be immutable
QSP-14F-REQ-002 Champion and latest StrategyVersion must remain distinct
QSP-14F-REQ-003 Champion switch must not rewrite existing Position StrategyVersion lineage
QSP-14F-REQ-004 Signal state and Signal readiness must remain distinct
QSP-14F-REQ-005 frontend must not derive Signal Edge locally
QSP-14F-REQ-006 first observed Signal must not create an Edge
QSP-14F-REQ-007 GREEN→GREEN must not create BUY_TRIGGER
QSP-14F-REQ-008 Recovery Replay Edge must not appear as fresh Live trigger
QSP-14F-REQ-009 StrategyDecision must bind exact StrategyVersion, RuntimeRevision and source Kline
QSP-14F-REQ-010 StrategyDecision must remain distinct from TradingIntent and Order
QSP-14F-REQ-011 Promotion Gate PASS must not automatically approve or execute Promotion
QSP-14F-REQ-012 Champion switch must not enable Live or arm production side-effect guard
QSP-14F-REQ-013 AI proposal/candidate must not gain promotion approval or execution authority
QSP-14F-REQ-014 DRAFT semantic change must produce a new immutable version before Candidate validation
QSP-14F-REQ-015 page load must not invoke StrategyRuntime evaluation or external trading side effects
QSP-14F-REQ-016 Strategy Config must remain separate from System Config, RiskPolicy and Feature Flags
```

---

# 486. Q0 Candidate Requirements

至少：

```text
QSP-14F-REQ-001
QSP-14F-REQ-002
QSP-14F-REQ-003
QSP-14F-REQ-004
QSP-14F-REQ-005
QSP-14F-REQ-006
QSP-14F-REQ-007
QSP-14F-REQ-008
QSP-14F-REQ-009
QSP-14F-REQ-010
QSP-14F-REQ-011
QSP-14F-REQ-012
QSP-14F-REQ-013
QSP-14F-REQ-015
QSP-14F-REQ-016
```

---

# 487. Q1 Candidate Requirements

至少：

```text
QSP-14F-REQ-014
```

---

# 488. Documentation

Codex必须生成：

```text
docs/frontend/STRATEGY-MANAGEMENT.md
docs/frontend/STRATEGY-VERSION-LIFECYCLE-UX.md
docs/frontend/SIGNAL-DECISION-WORKBENCH.md
docs/frontend/CHAMPION-GOVERNANCE-UX.md
docs/frontend/PROMOTION-GOVERNANCE-UX.md
```

---

# 489. `STRATEGY-MANAGEMENT.md`

至少：

```text
Strategy vs StrategyVersion
catalog
detail
versioning
config snapshot
compare
deep links
```

---

# 490. `STRATEGY-VERSION-LIFECYCLE-UX.md`

至少：

```text
DRAFT
CANDIDATE
CHAMPION
RETIRED
immutability
clone
freeze
```

---

# 491. `SIGNAL-DECISION-WORKBENCH.md`

至少：

```text
Indicator
Signal
Readiness
Edge
Decision
runtime provenance
trading lineage
```

---

# 492. `CHAMPION-GOVERNANCE-UX.md`

至少：

```text
current Champion
history
legacy positions
runtime warm-up
no Position migration
```

---

# 493. `PROMOTION-GOVERNANCE-UX.md`

至少：

```text
candidate
Backtest
Walk-Forward
Shadow
Gate
Approval
Execution
Champion switch
AI boundary
```

---

# 494. Implementation Tasks

## Task 1 — Strategy Catalog Read API

实现 strategy list/detail。

## Task 2 — StrategyVersion Read API

版本 list/detail/config/lineage。

## Task 3 — Draft Authoring

仅 typed DRAFT create/update。

## Task 4 — Candidate Freeze

仅 formal capability。

## Task 5 — Clone Version

immutable source → new DRAFT。

## Task 6 — Version Compare

typed semantic diff。

## Task 7 — Champion Page

current/history/runtime/legacy positions。

## Task 8 — Signal Current API

exact version/symbol/interval/context。

## Task 9 — Signal History

readiness/state/edge/provenance。

## Task 10 — Decision Explorer

list/detail/evidence/lineage。

## Task 11 — Indicator Evidence

runtime output read-only。

## Task 12 — Market Deep Links

source Kline focus。

## Task 13 — Trading Deep Links

Intent/Request/Order/Fill/Position。

## Task 14 — Research Deep Links

Backtest/WF/Shadow/Experiment/AI。

## Task 15 — Promotion List/Detail

10A governance projection。

## Task 16 — Promotion Approval

Human-only exact hash-bound。

## Task 17 — Promotion Execution

separate from approval。

## Task 18 — No Direct Champion Mutation

API/UI absence。

## Task 19 — Capability DTOs

version/promotion backend authority。

## Task 20 — SSE

revision-aware current Signal/Champion/Promotion。

## Task 21 — Permission Filtering

backend + frontend。

## Task 22 — Idempotency / Concurrency

12I-compatible mutations。

## Task 23 — Precision / Time

DecimalString + UTC。

## Task 24 — Accessibility

Signal/diff/tables/dialogs。

## Task 25 — Performance

bounded history/query plans。

## Task 26 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 27 — Traceability

13C requirements/scenarios。

## Task 28 — Documentation

生成第 488 节文件。

---

# 495. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /strategies
- /strategies/:id
- /strategies/versions
- /strategies/:id/versions/:versionId
- /strategies/champion
- /strategies/signals
- /strategies/decisions
- /strategies/decisions/:id
- /strategies/promotion
- /strategies/promotion/:id

Strategy:
- identity:
- metadata:
- latest version:
- Champion:
- open positions:
- recent signals/decisions:

StrategyVersion:
- lifecycle:
- DRAFT:
- CANDIDATE:
- CHAMPION:
- RETIRED:
- config snapshot:
- config hash:
- runtime revision:
- origin lineage:
- clone:
- freeze:
- immutability:

Draft Authoring:
- typed editor:
- backend validation:
- expectedRevision:
- idempotency:
- no generic JSON patch:

Compare:
- typed diff:
- exact decimals:
- config:
- runtime:
- validation:
- promotion:

Champion:
- exact version:
- history:
- legacy positions:
- warm-up:
- no position migration:

Signals:
- state:
- readiness:
- score:
- current:
- history:
- first baseline:
- edge:
- provenance:
- recovery replay:

Decisions:
- exact StrategyVersion:
- runtimeRevision:
- source Kline:
- indicators:
- signal:
- edge:
- reason codes:
- TradingIntent:
- trading lineage:

Promotion:
- candidate:
- Backtest:
- Walk-Forward:
- Shadow:
- Gate:
- PASS != approved:
- approved != executed:
- Human approval:
- execution:
- Champion switch:
- no Live enable:

AI Boundary:
- proposal:
- MutationPlan:
- DRAFT:
- no approval:
- no Champion authority:

Cross Links:
- Market:
- Trading:
- Backtest:
- Experiment:
- Walk-Forward:
- Shadow:
- AI:
- Positions:
- Audit:

SSE:
- events:
- revisions:
- duplicate:
- out-of-order:
- resync:

Permissions:
- read:
- edit draft:
- freeze:
- promotion create:
- approve:
- execute:
- server filtering:

Security:
- no code upload:
- no arbitrary JSON patch:
- no secrets:
- no runtime evaluation on GET:
- no exchange side effect:

Performance:
- operation IDs:
- pagination:
- indexes:

Accessibility:
- signal:
- readiness:
- diff:
- promotion dialogs:

Traceability:
- QSP-14F requirements:
- E2E scenarios:

Documentation:
- STRATEGY-MANAGEMENT.md
- STRATEGY-VERSION-LIFECYCLE-UX.md
- SIGNAL-DECISION-WORKBENCH.md
- CHAMPION-GOVERNANCE-UX.md
- PROMOTION-GOVERNANCE-UX.md

Tests:
- backend:
- PostgreSQL:
- Redis loss:
- frontend:
- component:
- Playwright:

Verification:
- mvn test
- mvn verify
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- traceability validation

Changed files:
- ...

Deferred:
- browser strategy code editor
- arbitrary Java/script upload
- visual strategy builder
- browser StrategyRuntime
- automatic promotion
- automatic Champion switch
- Position migration
- AI production authority

TODO:
- ...

Blockers:
- ...
```

---

# 496. Acceptance Criteria

完成后必须满足：

1. Strategy ≠ StrategyVersion。
2. StrategyVersion ≠ ConfigSnapshot。
3. StrategyVersion ≠ RuntimeRevision。
4. DRAFT ≠ Candidate。
5. Candidate ≠ Champion。
6. Champion ≠ latest version。
7. Champion ≠ Position StrategyVersion。
8. Champion switch ≠ Position migration。
9. Strategy Config ≠ System Config。
10. Strategy Config ≠ RiskPolicy。
11. Strategy Config ≠ Feature Flag。
12. Indicator ≠ Signal。
13. Signal ≠ readiness。
14. Signal ≠ Edge。
15. Edge ≠ Decision。
16. Decision ≠ Intent。
17. Intent ≠ Order。
18. Order ≠ Fill。
19. GREEN ≠ BUY_TRIGGER。
20. RED ≠ sell order。
21. SELL_CANDIDATE ≠ execution。
22. Score ≠ probability。
23. Indicator ready ≠ Strategy ready。
24. Market ready ≠ Strategy ready。
25. Strategy ready ≠ Live ready。
26. replay ≠ live evaluation。
27. Backtest decision ≠ Live decision。
28. Shadow decision ≠ Live decision。
29. AI Proposal ≠ StrategyVersion。
30. MutationPlan ≠ activated Strategy。
31. Experiment result ≠ Promotion approval。
32. Validation PASS ≠ Promotion approved。
33. approved ≠ Champion switched。
34. Champion switched ≠ Live enabled。
35. save ≠ production mutation。
36. clone ≠ source edit。
37. compare ≠ runtime migration。
38. last GREEN ≠ current READY GREEN。
39. no decision ≠ runtime failure。
40. NEUTRAL ≠ NOT_READY。
41. NOT_READY ≠ FAILED。
42. frozen versions immutable。
43. Candidate immutable。
44. Champion immutable。
45. semantic edit creates new version。
46. ConfigSnapshot immutable/hashable。
47. version binds exact snapshot。
48. Decision binds exact version。
49. Decision binds runtime revision。
50. Decision binds source Kline/input。
51. readiness separate from color。
52. edge backend authority。
53. no frontend edge derivation。
54. no frontend indicator recompute。
55. no frontend score recompute。
56. no frontend Decision recompute。
57. no Decision→Intent inference。
58. no Decision→Order inference。
59. no frozen version mutation。
60. no Champion bypass Promotion。
61. no bypass Backtest→WF→Shadow→Gate。
62. frontend cannot mark validation PASS。
63. no auto winner→Champion。
64. no AI direct activation。
65. historical Decision lineage preserved。
66. Position origin preserved。
67. replay edge non-live。
68. first Signal no edge。
69. GREEN→GREEN no trigger。
70. current signal discloses readiness。
71. NOT_READY/FAILED not actionable signal。
72. UTC/DecimalString完成。
73. page load read-only。
74. compare read-only。
75. approval does not auto execute。
76. Champion switch does not enable Live。
77. routes完成。
78. read permissions完成。
79. mutation permissions分离完成。
80. no wildcard Strategy admin。
81. strategy catalog完成。
82. Strategy identity vs version完成。
83. latest vs Champion完成。
84. Strategy detail完成。
85. semantic metadata rules完成。
86. lifecycle完成。
87. DRAFT mutation typed完成。
88. CANDIDATE/CHAMPION immutable UI完成。
89. version list/detail完成。
90. origin lineage完成。
91. config snapshot完成。
92. canonical config hash完成。
93. raw JSON read-only完成。
94. clone完成。
95. clone provenance完成。
96. candidate freeze完成。
97. no unfreeze完成。
98. validation state完成。
99. compare完成。
100. typed semantic diff完成。
101. no ranking winner完成。
102. Champion page完成。
103. Champion history完成。
104. legacy positions完成。
105. no Set Champion generic button。
106. signal workbench完成。
107. signal filters完成。
108. state/readiness分离完成。
109. NOT_READY ≠ NEUTRAL UX完成。
110. score not probability完成。
111. signal timeline完成。
112. edge model完成。
113. edge transitions正确。
114. no client edge derivation完成。
115. provenance完成。
116. recovery replay label完成。
117. current signal freshness完成。
118. stale signal not active-looking完成。
119. indicator evidence完成。
120. decision explorer完成。
121. decision list/detail完成。
122. source Kline closed完成。
123. runtime provenance完成。
124. decision reason codes完成。
125. downstream trading chain完成。
126. no Recalculate Decision button。
127. promotion list/detail完成。
128. gate result完成。
129. PASS ≠ approved完成。
130. approved ≠ executed完成。
131. executed ≠ Live完成。
132. evidence exact refs完成。
133. stale promotion handling完成。
134. Human-only approval完成。
135. approval exact binding完成。
136. separate execute完成。
137. no approve-and-switch shortcut。
138. no Live/Guard/Risk side effects完成。
139. new Champion warm-up完成。
140. no signal carryover完成。
141. AI proposal boundary完成。
142. DRAFT typed editor完成（如实现）。
143. no arbitrary JSON patch。
144. indicator catalog完成。
145. backend authoritative validation完成。
146. no JS finance float validation。
147. expectedRevision完成。
148. no last-write-wins。
149. freeze confirmation完成。
150. no candidate edit button。
151. clone to new Draft完成。
152. clone no validation inheritance完成。
153. signal current/history API完成。
154. decision API完成。
155. strategy/version API完成。
156. no generic PATCH完成。
157. no direct Champion set API。
158. Promotion API完成。
159. idempotency完成。
160. signal/decision GET no evaluate side effect。
161. no on-demand recompute完成。
162. historical source separation完成。
163. execution context完成。
164. runtime summary完成。
165. WARMING_UP != NEUTRAL完成。
166. Champion may exist while runtime not ready完成。
167. validation evidence summary完成。
168. no Good Strategy label。
169. tables完成。
170. current Signal semantics完成。
171. precision完成。
172. deep links完成。
173. exact evidence refs完成。
174. no delete version完成。
175. audit links完成。
176. Actor semantics完成。
177. AI origin lineage完成。
178. compare URL完成。
179. no secret strategy config完成。
180. system/risk/feature boundaries完成。
181. runtime determinism provenance完成。
182. no historical runtime rewrite。
183. SSE完成。
184. duplicate/out-of-order safe完成。
185. offline mutation disabled。
186. frontend structure完成。
187. specialized signal badges完成。
188. accessibility完成。
189. draft editor explicit save完成。
190. no backend autosave完成。
191. capability DTOs完成。
192. promotion confirmation exact hashes完成。
193. no carryover edge完成。
194. bounded history完成。
195. server sort/filter完成。
196. security input restrictions完成。
197. canonical indicator catalog完成。
198. no arbitrary eval完成。
199. no “latest runtime” historical mutation。
200. backend public API完成。
201. no internal repo access。
202. operation IDs完成。
203. OPERATIONAL workload完成。
204. indexes完成。
205. PostgreSQL authority完成。
206. Redis non-authority完成。
207. mutation UX完成。
208. unknown outcome处理完成。
209. concurrency handling完成。
210. Draft lifecycle backend tests完成。
211. config hash tests完成。
212. lineage tests完成。
213. Champion tests完成。
214. Signal tests完成。
215. Edge tests完成。
216. no client edge derivation tests完成。
217. Decision tests完成。
218. no recompute tests完成。
219. GET read-only tests完成。
220. no Exchange-call tests完成。
221. Promotion tests完成。
222. AI/SYSTEM boundary tests完成。
223. permission/data leak tests完成。
224. PostgreSQL Testcontainers完成。
225. no H2完成。
226. Redis loss tests完成。
227. frontend Version tests完成。
228. compare tests完成。
229. Champion tests完成。
230. Signal tests完成。
231. Decision tests完成。
232. Promotion tests完成。
233. mutation tests完成。
234. accessibility tests完成。
235. SSE tests完成。
236. Version lifecycle E2E完成。
237. immutability E2E完成。
238. Signal readiness E2E完成。
239. Signal Edge E2E完成。
240. Decision lineage E2E完成。
241. Champion switch E2E完成。
242. Position lineage E2E完成。
243. Promotion Gate E2E完成。
244. AI boundary E2E完成。
245. permission E2E完成。
246. SSE resync E2E完成。
247. 13C requirements登记完成。
248. Q0/Q1 classification完成。
249. documentation生成完成。
250. `mvn test`通过。
251. `mvn verify`通过。
252. frontend lint通过。
253. frontend typecheck通过。
254. frontend unit tests通过。
255. frontend build通过。
256. Playwright通过。
257. traceability validation通过。

---

# 497. Final Constraint

QSP Strategy Management 必须始终遵循：

```text
Strategy
→ immutable StrategyVersion
→ immutable StrategyConfigSnapshot
→ deterministic Runtime Revision
→ Indicator
→ Signal + Readiness
→ Signal Edge
→ StrategyDecision
→ TradingIntent
```

版本治理必须始终遵循：

```text
DRAFT
→ validate
→ freeze
→ CANDIDATE
→ Backtest
→ Walk-Forward
→ Shadow
→ Promotion Gate
→ Human Approval
→ Promotion Execution
→ Champion
```

而不是：

```text
edit current Champion
→ save
→ production behavior changed
```

Signal 必须始终遵循：

```text
Signal State
+
Signal Readiness
```

绝不：

```text
GREEN
→ assume BUY_TRIGGER
```

绝不：

```text
NOT_READY GREEN
→ show actionable GREEN
```

Edge 必须始终遵循：

```text
first observation
→ no edge

RED / NEUTRAL → GREEN
→ BUY_TRIGGER

GREEN → RED
→ SELL_CANDIDATE

GREEN → GREEN
→ no edge
```

并且：

```text
Recovery Replay Edge
≠ Fresh Live Trigger
```

Decision 必须始终遵循：

```text
exact StrategyVersion
+ exact ConfigHash
+ exact RuntimeRevision
+ exact source Kline
+ Indicator evidence
+ Signal evidence
+ Edge evidence
+ Reason Codes
→ StrategyDecision
```

绝不：

```text
Decision
→ pretend Order exists
```

Promotion 必须始终遵循：

```text
Validation PASS
≠ Promotion Approved

Promotion Approved
≠ Promotion Executed

Promotion Executed
≠ Live Enabled
```

Champion 必须始终遵循：

```text
new Champion
→ future/new runtime context
```

而：

```text
existing Position
→ stays with originating StrategyVersion
```

绝不：

```text
Champion changes
→ rewrite open Position strategy
```

AI 必须始终遵循：

```text
AI Proposal
→ typed MutationPlan
→ DRAFT
→ deterministic validation
→ Candidate
→ formal validation chain
→ Human governance
```

绝不：

```text
AI Proposal
→ Champion
```

必须始终成立：

```text
Strategy
= stable conceptual strategy identity

StrategyVersion
= immutable semantic version

StrategyConfigSnapshot
= exact immutable strategy configuration

Champion
= currently selected production StrategyVersion

Signal
= GREEN / RED / NEUTRAL plus independent readiness

SignalEdge
= backend-authoritative state transition event

StrategyDecision
= deterministic runtime decision bound to exact provenance

PromotionRequest
= candidate-to-Champion governance object

PromotionGate
= validation evidence evaluation, not approval

Human Approval
= production strategy governance authority

Strategy Console
= version/research/decision/governance surface, never a production hot-edit bypass
```

只有当 QSP 能明确回答：

```text
这个Strategy的latest version和Champion分别是谁？
当前Champion为什么可能不是最新版本？
某个Position为什么仍然属于旧StrategyVersion？
这个StrategyVersion的configHash和runtimeRevision是什么？
它现在是DRAFT、CANDIDATE还是CHAMPION？
为什么Candidate冻结后不能直接编辑？
为什么修改Candidate必须Clone成新DRAFT？
这个GREEN Signal到底READY还是NOT_READY？
为什么GREEN→GREEN不会重复产生BUY_TRIGGER？
这个BUY_TRIGGER是Live还是Recovery Replay？
这个Decision由哪根Closed Kline、哪些Indicator和哪个RuntimeRevision产生？
为什么Decision存在但可能完全没有Order？
Promotion Gate PASS以后为什么仍然没有自动成为Champion？
Champion切换以后为什么Live仍然保持原状态？
AI提出的新策略为什么仍然必须经过完整Candidate Validation与Human Promotion？
```

QSP 才真正拥有一个可追溯、可重放、可治理的 Strategy / Signal / Decision 工作台，而不是一个可以直接修改生产策略状态的普通配置后台。
