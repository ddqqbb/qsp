# QSP-15K M8 Shadow Evaluation Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M8 — Shadow Evaluation`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Primary Modules**: `shadow`, `market`, `strategy`, `trading`, `portfolio`, `experiment`  
> **Java Root Package**: `com.qsp`  
> **Primary Goal**: 在真实前向 Closed Market Data 上运行冻结 Candidate / Comparator，复用同一 Strategy Runtime、Trading Core、Portfolio Core 与 ExecutionGateway abstraction，形成完全不触发真实 Exchange side effect 的 Shadow Execution、Metrics、Comparator Evidence 与 PromotionEvidenceSnapshot  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md`
> - `QSP-09A-Shadow领域模型与Execution-v1.0.md`
> - `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md`
> **Entry Condition**: M7 已 `ACCEPTED`；Candidate、Walk-Forward OOS、Robustness Evidence 可冻结并追溯；Market/Strategy/Trading/PnL 核心均已稳定  
> **Hard Safety Condition**: M8 任何实现不得调用 Binance private trading API、不得加载 Live trading credential、不得读真实账户资金、不得向 Exchange submit/cancel order、不得消费 private Fill stream。  
> **Important**: Shadow 是 forward-only research execution。它不是 Backtest、不是 Paper Session、不是 Live Trading、不是 historical replay，也不是 Promotion。M8 只生成不可变前向证据；M9 才决定 Promotion Governance。

---

# 1. Objective

M8 第一次把已经通过历史研究阶段的冻结 Candidate 放入：

```text
真实时间向前流动
+
真实到达 Closed Kline
+
无真实订单副作用
```

的环境中执行。

正式链：

```text
Research Candidate
→ Shadow Admission
→ Frozen ShadowCampaign
→ Shared Warm-Up
→ Effective Start
→ Real-time Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ same StrategyRuntime
→ same TradingIntent
→ same TradeEligibility
→ ShadowExecutionGateway
→ standard simulated Order / Fill
→ virtual Position / Portfolio / PnL
→ immutable Shadow Facts
→ Shadow Metrics
→ Evidence Sufficiency
→ Shadow Evaluation
→ PromotionEvidenceSnapshot
```

M8 必须回答四个不同问题：

```text
策略在前向真实市场里发生了什么？
证据是否足够？
显式规则是否通过？
有哪些冻结证据可交给 Promotion Gate？
```

但 M8 不回答：

```text
是否应该升级为 Champion？
是否应该启用 Live？
```

---

# 2. Core Principle

必须始终：

```text
Shadow Facts
≠ Metrics
≠ Evaluation
≠ Promotion Evidence
≠ Promotion Decision
```

并且：

```text
Shadow PASS
≠ Champion

Shadow PASS
≠ Live Ready

Shadow positive return
≠ sufficient evidence

Insufficient evidence
≠ Strategy FAIL

Comparator delta
≠ Winner ranking

Current Champion
≠ frozen Comparator

Recovery observation
≠ Realtime observation

ShadowExecutionGateway
≠ LiveExecutionGateway

Shadow Portfolio
≠ Live Portfolio

Shadow Run
≠ Paper Session

Shadow Campaign
≠ Backtest Run

Historical backfill before Campaign start
≠ formal Shadow evidence
```

---

# 3. M8 Scope

实现：

```text
ShadowCampaign
ShadowRun
ShadowAdmission
Campaign member freeze
Comparator freeze
InitialPortfolioDefinition binding
ShadowExecutionModelSnapshot
SymbolTradingRulesRevision binding

Shadow warm-up
effectiveStartAt
forward-only evidence boundary
Market closed-Kline fan-out
campaignSequence
ObservationSource
ObservationQuality
REALTIME / RECOVERY_BACKFILL provenance
market gap handling
event idempotency
correction conflict handling

run-local Signal State
run-local virtual Portfolio
run-local Position / Order / Fill
ShadowExecutionGateway
simulated fee/slippage
standard Order/Fill integration
standard Position/Portfolio/PnL integration

campaign termination
STOPPING
no-force-liquidation
final valuation
RunExecutionHash
CampaignExecutionHash
ObservationSetHash

ShadowEquityPoint
ShadowMetricSet
Coverage / Return / Risk / Trade / Behavior / FinalState
ComparatorDeltaMetrics
Evidence Sufficiency
ShadowEvaluationDefinition
ShadowEvaluation
PromotionEvidenceSnapshot

persistence
public APIs
SSE projections
observability
recovery
tests
```

---

# 4. Non-Goals

M8 明确不实现：

```text
Champion promotion
Promotion approval workflow
Champion replacement transaction
Live enablement
LiveExecutionGateway
Binance private REST
exchange signing
private user-data stream
real account reconciliation
real Order submit
real cancel
real Fill reconciliation
Kill Switch
production risk guard
AI mutation
AI promotion
adaptive Candidate tuning during Campaign
late Candidate insertion
historical Shadow reconstruction
multi-symbol Shadow portfolio
order-book simulation
partial-fill simulation
market impact model
latency distribution model
```

---

# 5. M8 Work Units

正式拆成：

```text
M8-W01 Shadow Domain / Campaign / Admission
M8-W02 Warm-Up / Effective Start / Observation Pipeline
M8-W03 Shadow Execution Model / Gateway
M8-W04 Standard Trading / Portfolio Integration
M8-W05 Campaign Barrier / Recovery / Finalization
M8-W06 Shadow Equity / Metrics
M8-W07 Comparator / Evidence Sufficiency
M8-W08 Shadow Evaluation
M8-W09 PromotionEvidenceSnapshot
M8-W10 Query / SSE / Observability / Acceptance
M8-EXIT-B01 Milestone Exit Review
```

---

# 6. Recommended Batch Plan

```text
M8-W01-B01 ShadowCampaign / ShadowRun
M8-W01-B02 Admission / Member Freeze / Comparator
M8-W01-B03 Definition Hash / Persistence

M8-W02-B01 Warm-Up
M8-W02-B02 EffectiveStart / CampaignSequence
M8-W02-B03 REALTIME / RECOVERY_BACKFILL / Gap Handling

M8-W03-B01 ShadowExecutionModelSnapshot
M8-W03-B02 ShadowExecutionGateway
M8-W03-B03 Fill Identity / Fee / Slippage / Rules

M8-W04-B01 TradingIntent / Eligibility integration
M8-W04-B02 Standard Order / Fill / Position / PnL integration
M8-W04-B03 Virtual Portfolio isolation

M8-W05-B01 One-Event Campaign Barrier
M8-W05-B02 Duplicate / Restart Recovery
M8-W05-B03 STOPPING / Termination / Finalization / Hashes

M8-W06-B01 EquityPoint
M8-W06-B02 Coverage / Return / Risk
M8-W06-B03 Trade / Behavior / FinalState Metrics

M8-W07-B01 Comparator Delta
M8-W07-B02 Evidence Sufficiency

M8-W08-B01 Evaluation Definition
M8-W08-B02 PASS / FAIL / INDETERMINATE / Hash

M8-W09-B01 Research Lineage
M8-W09-B02 PromotionEvidenceSnapshot

M8-W10-B01 Query / SSE
M8-W10-B02 Observability
M8-W10-B03 Full Acceptance Scenarios

M8-EXIT-B01
```

---

# 7. Risk Classification

```text
W01 = R3
W02 = R3
W03 = R3
W04 = R3
W05 = R3
W06 = R3
W07 = R3
W08 = R3
W09 = R3
W10 = R3
EXIT = R2
```

关键风险：

```text
historical replay mislabeled as Shadow
Campaign members see different market events
recovery backfill hidden as realtime
accepted event correction rewrites evidence
cross-run signal/portfolio leakage
Shadow accidentally calls Live private adapter
comparator identity drifts with current Champion
campaign ends with unresolved execution state
open positions force-liquidated
metrics calculated using post-campaign market price
insufficient evidence treated as FAIL
undefined metric coerced to zero
Shadow PASS auto-promotes
evidence snapshot mutable
```

---

# 8. Package Shape

建议：

```text
com.qsp.shadow/
├── api/
│   ├── ShadowCampaignCommandService.java
│   ├── ShadowCampaignQueryService.java
│   ├── ShadowMetricQueryService.java
│   └── ShadowEvidenceQueryService.java
├── application/
│   ├── ShadowAdmissionService.java
│   ├── ShadowCampaignRunner.java
│   ├── ShadowObservationProcessor.java
│   ├── ShadowFinalizer.java
│   ├── ShadowMetricCalculator.java
│   ├── ShadowEvaluator.java
│   └── PromotionEvidenceBuilder.java
├── domain/
│   ├── campaign/
│   ├── observation/
│   ├── execution/
│   ├── metric/
│   ├── evaluation/
│   └── evidence/
└── internal/
    ├── persistence/
    └── web/
```

`ShadowExecutionGateway` 可位于：

```text
trading.internal.shadow
```

如果 ExecutionGateway adapters 统一归 Trading module。

---

# 9. Architecture Boundary

Shadow domain只通过：

```text
market.api
strategy.api
trading.api
portfolio.api
```

交互。

禁止：

```text
shadow → market.internal
shadow → strategy.internal
shadow → trading.internal repository
shadow → portfolio.internal repository
shadow → binance.private
shadow → secrets
```

---

# 10. M8-W01 — ShadowCampaign

`ShadowCampaign` 是：

```text
同一前向市场观察条件下
多个冻结 StrategyVersion 的公平比较容器
```

至少：

```text
shadowCampaignId
name
description
symbol
interval
requestedStartAt
effectiveStartAt nullable
terminationDefinition
initialPortfolioDefinitionId
executionModelSnapshotId
symbolTradingRulesRevision
comparatorDefinition nullable
admissionDefinition
observationPolicy
status
campaignDefinitionHash
campaignExecutionHash nullable
createdAt
startedAt nullable
completedAt nullable
rowVersion
```

---

# 11. Campaign Why

如果 Candidate A/B 分别不同日期开始：

```text
A sees Monday-Friday
B sees Wednesday-Sunday
```

结果不能称为公平 forward comparison。

Campaign 必须保证：

```text
same accepted market observation sequence
```

---

# 12. Campaign Lifecycle

V1：

```text
CREATED
VALIDATING
READY
RUNNING
STOPPING
COMPLETED
FAILED
CANCELLED
```

---

# 13. CREATED

可以编辑：

```text
members
comparator
termination
execution model
initial portfolio
requested start
```

---

# 14. VALIDATING

执行：

```text
Admission validation
warm-up capacity validation
market/symbol validation
rules validation
hash validation
private-adapter safety validation
```

---

# 15. READY

意味着：

```text
definition frozen
members frozen
admission passed
waiting activation
```

不是：

```text
evidence already exists
```

---

# 16. RUNNING

表示：

```text
effectiveStartAt established
formal observations accepted
```

---

# 17. STOPPING

停止接受新的 formal observation。

但允许：

```text
already-admitted event barrier
already-created local simulated execution
```

收敛。

---

# 18. COMPLETED

只有：

```text
termination reached
all accepted event barriers completed
no unresolved execution
final state captured
hashes frozen
```

才可进入。

---

# 19. FAILED

表示：

```text
formal evidence integrity cannot be maintained
```

例如：

```text
unrecoverable market gap
member unrecoverable system failure
event sequence corruption
final state unresolved
```

---

# 20. CANCELLED

主动取消。

保留已产生facts，但不能形成正式 promotion-eligible Shadow evidence。

---

# 21. ShadowRun

每个Campaign member一个：

```text
ShadowRun
├── shadowRunId
├── shadowCampaignId
├── memberOrdinal
├── memberRole
├── strategyVersionId
├── configSnapshotId
├── runScopeId
├── virtualPortfolioId
├── status
├── effectiveStartAt
├── effectiveEndAt nullable
├── runExecutionHash nullable
├── createdAt
└── rowVersion
```

---

# 22. Execution Mode

固定：

```text
ExecutionMode.SHADOW
```

---

# 23. Run Scope

固定：

```text
runScopeId = shadowRunId
```

---

# 24. Run Isolation

每Run独立：

```text
Signal State
Strategy Evaluation state
TradingIntent
TradeEligibility
Portfolio
Capital
Position
Order
Fill
PnL
```

---

# 25. No Shared Capital

即使A/B同Strategy：

```text
Run A BUY
→ Run B capital unchanged
```

---

# 26. Initial Portfolio

所有members必须使用同一：

```text
InitialPortfolioDefinition
```

---

# 27. No Existing Position Import

禁止导入：

```text
Live open positions
Paper positions
Backtest ending positions
other Shadow positions
```

---

# 28. Member Roles

至少：

```text
CANDIDATE
COMPARATOR
```

可以有：

```text
REFERENCE
```

若09A已有formal role，服从原定义。

---

# 29. Comparator

必须在Campaign开始前显式冻结。

---

# 30. Current Champion Is Not Dynamic Comparator

如果Comparator创建时指向Champion V12：

之后Champion切换V13：

该Campaign仍比较：

```text
Comparator = V12
```

---

# 31. No Invented Comparator

无Comparator时：

```text
none
```

不能自动用：

```text
cash
buy-and-hold
current Champion
last Champion
```

替代。

---

# 32. Campaign Member Freeze

READY后：

```text
cannot add/remove/replace member
```

---

# 33. Late Candidate

必须：

```text
new Campaign
```

---

# 34. Member Ordering

确定性。

推荐：

```text
memberRole
→ candidateDefinitionHash / strategyDefinitionHash
→ strategyVersionId
```

然后持久化：

```text
memberOrdinal
```

---

# 35. ShadowAdmission

至少：

```text
shadowAdmissionId
shadowCampaignId
status
checks
admittedAt nullable
admissionHash
immutable
```

---

# 36. Admission Purpose

只回答：

```text
Campaign 是否具备开始 forward Shadow 的工程前提？
```

不回答：

```text
Candidate是否优秀？
```

---

# 37. Admission Checks

至少：

```text
Campaign definition valid
members non-empty
member identities unique
StrategyVersions immutable
ConfigSnapshots immutable
candidate statuses Shadow-eligible
Comparator eligible
symbol/interval supported
IndicatorRequirements resolvable
warm-up requirements resolvable
Market configuration exists
InitialPortfolioDefinition valid
ShadowExecutionModelSnapshot valid
SymbolTradingRulesRevision valid
termination definition valid
observation policy valid
CampaignDefinitionHash valid
private Live trading adapter unreachable from Shadow
```

---

# 38. Research Evidence Reference

member可保存：

```text
sourceResearchEvidenceId
```

例如：

```text
WalkForwardOosAggregateSnapshot
WalkForwardRobustnessEvaluation
```

---

# 39. Admission Does Not Require M7 PASS By Default

09A/M8不自行发明：

```text
Robustness PASS required
```

是否强制由M9 Promotion/Research policy定义。

---

# 40. No AI Admission Override

---

# 41. Campaign Definition Hash

至少覆盖：

```text
symbol
interval
requestedStart policy
terminationDefinition
InitialPortfolioDefinition hash
ShadowExecutionModelSnapshot hash
SymbolTradingRulesRevision
ordered members
comparator identity
warmup policy
observation policy
schemaVersion
```

---

# 42. Definition Hash Excludes

```text
UUID
createdAt
worker
machine
thread
```

---

# 43. M8-W02 — Shadow Is Forward-Only

正式 Shadow evidence 必须满足：

```text
StrategyVersion frozen before observation
ConfigSnapshot frozen before observation
ExecutionModel frozen before observation
Campaign members frozen before observation
market event arrives after admission
```

---

# 44. Historical Replay Ban

禁止：

```text
start Campaign today
→ load last month
→ call it Shadow
```

历史部分只能：

```text
warm-up
```

且不属于formal evidence。

---

# 45. requestedStartAt

研究者希望开始时间。

---

# 46. effectiveStartAt

正式前向Evidence真正统一开始的：

```text
closed market event boundary
```

---

# 47. No Retroactive effectiveStartAt

effectiveStartAt不能早于：

```text
admission/freeze完成后的正式可接受closed event
```

---

# 48. Activation

Campaign READY后：

等待：

```text
Market READY
warm-up ready
next eligible closed Kline
```

该Kline建立共享：

```text
effectiveStartAt
```

---

# 49. All Members Same Effective Start

硬性：

```text
member A effectiveStartAt
=
member B effectiveStartAt
=
Campaign effectiveStartAt
```

---

# 50. Warm-Up

V1必须。

---

# 51. Warm-Up Input

使用：

```text
historical CLOSED Klines
```

直到正式开始前。

---

# 52. Warm-Up Purpose

只：

```text
Indicator state
Signal baseline
```

---

# 53. Warm-Up Must Not

```text
TradingIntent
Order
Fill
Position
Portfolio PnL
Shadow metric observation
```

---

# 54. Warm-Up Requirements

由所有members：

```text
IndicatorRequirements
```

求最大需求。

---

# 55. Insufficient Warm-Up

Campaign不能进入RUNNING。

---

# 56. First Formal Edge

使用warm-up末尾Signal baseline。

---

# 57. Market Source

Shadow只消费：

```text
market module
```

正式事实。

---

# 58. No Direct Binance WS Subscription

Shadow不能自己开第二条market websocket。

---

# 59. Closed Kline Only

正式策略：

```text
open candle → ignored for execution
closed candle → eligible observation
```

---

# 60. CampaignSequence

每个accepted formal observation分配：

```text
1..N
```

严格递增。

---

# 61. CampaignSequence Is Shared

所有members对同一event：

```text
same campaignSequence
same MarketReference
same Kline identity/revision
```

---

# 62. Observation Record

至少：

```text
shadowCampaignId
campaignSequence
symbol
interval
klineId
klineRevision
openTime
closeTime
observationSource
observationQuality
receivedAt
acceptedAt
referenceHash
```

---

# 63. ObservationSource

V1：

```text
REALTIME
RECOVERY_BACKFILL
```

---

# 64. REALTIME

正常：

```text
arrived through live public market stream
```

---

# 65. RECOVERY_BACKFILL

Market gap/reconnect后，通过正式Recovery补回。

---

# 66. Recovery Backfill Is Formal Observation

如果它属于Campaign formal time range且用于恢复连续性：

可以被接受。

但必须：

```text
source=RECOVERY_BACKFILL
```

不可伪装REALTIME。

---

# 67. Recovery Processing

必须：

```text
event-time order
```

---

# 68. ObservationQuality

至少支持：

```text
ON_TIME
DELAYED
RECOVERED
```

如09A已有canonical enum，服从原规格。

---

# 69. Delay Threshold

来自冻结：

```text
observationPolicy
```

---

# 70. Duplicate Kline

同identity/revision重复：

```text
idempotent
```

不重复：

```text
StrategyEvaluation
Order
Fill
EquityPoint
```

---

# 71. Accepted Revision Conflict

如果同natural key出现不同revision/content：

不得静默改写已接受历史。

---

# 72. Correction Policy

V1：

```text
accepted formal observation immutable
conflicting correction → integrity incident / Campaign failure
```

除非Market正式revision policy明确可无损替换且所有Run尚未处理；默认不要。

---

# 73. Stale Out-of-Order

不能回滚：

```text
Signal State
Portfolio
campaignSequence
```

---

# 74. Gap

发现gap：

```text
pause new later observations
→ invoke/await Market recovery
→ fill missing event sequence
```

---

# 75. No Skip Across Gap

禁止：

```text
missing N
→ process N+1
```

然后继续。

---

# 76. Unrecoverable Gap

Campaign不能正式COMPLETED。

---

# 77. One Observation Shared Across Members

Campaign processor构建一次：

```text
Frozen MarketObservation
```

然后fan-out。

---

# 78. No Per-Member Latest Price Query

绝对禁止：

```text
member A queries price at t1
member B queries price at t2
```

造成比较不公平。

---

# 79. M8-W03 — ShadowExecutionModelSnapshot

至少：

```text
shadowExecutionModelSnapshotId
executionModelVersion
timingPolicy
pricePolicy
orderTypePolicy
fillPolicy
partialFillPolicy
feeRate
feeModelVersion
slippageRate
slippageModelVersion
rulesRevision
randomSeed nullable
configHash
createdAt
immutable
```

---

# 80. V1 Canonical Model

```text
executionModelVersion = SHADOW_EXECUTION_V1
orderTypePolicy = MARKET_ONLY_V1
timingPolicy = CURRENT_CLOSED_BAR_CLOSE
pricePolicy = ACCEPTED_CLOSED_KLINE_CLOSE
partialFillPolicy = FULL_FILL_V1
feeModel = FIXED_QUOTE_RATE
slippageModel = FIXED_RATE
randomness = NONE
```

---

# 81. Model Is Assumption

不是Exchange事实。

---

# 82. LIMIT

V1明确拒绝。

---

# 83. MarketReference

必须绑定：

```text
campaignSequence
Kline identity
Kline revision
referenceTime
referencePrice
referenceHash
```

---

# 84. Reference Price

V1：

```text
accepted closed Kline close
```

---

# 85. No Latest Ticker

Gateway不得：

```text
query current ticker
```

---

# 86. Same Sequence Same Reference

所有Campaign members：

```text
same reference
```

---

# 87. Slippage

BUY：

```text
fillPrice = reference × (1 + slippageRate)
```

SELL：

```text
fillPrice = reference × (1 - slippageRate)
```

---

# 88. Slippage Validation

```text
slippageRate >= 0
fillPrice > 0
```

---

# 89. Conservative Rounding

BUY：

```text
price round adverse/up
```

SELL：

```text
price round adverse/down
```

按统一Financial/Trading rules。

---

# 90. Fee

V1：

```text
feeQuoteValue
=
grossQuote × feeRate
```

---

# 91. Fee Asset

```text
quote asset
```

---

# 92. Fee Is Simulated

不得覆盖/伪装：

```text
Live exchange actual fee
```

---

# 93. BUY Budget

沿M5/M6：

```text
requestedQuoteAmount
=
total quote budget including fee
```

---

# 94. BUY Quantity

```text
tradeBudget = totalBudget / (1 + feeRate)
rawQty = tradeBudget / fillPrice
normalizedQty = floorToStep(rawQty)
```

---

# 95. Reservation Invariant

必须：

```text
grossQuote + feeQuoteValue
<= reservation
```

---

# 96. Unused Reservation

释放。

---

# 97. SELL Quantity

使用：

```text
authoritative remainingQuantity
```

---

# 98. SELL Normalization

floorToStep。

---

# 99. Dust

如果剩余dust不可执行：

```text
do not fake Fill
do not fake CLOSED
```

保留明确状态/原因。

---

# 100. Execution-Time Rules

即使Eligibility已检查，执行时仍进行：

```text
structural / normalized rule recheck
```

但不复制整个Eligibility逻辑。

---

# 101. Rules Revision

Campaign冻结。

不能在运行中自动切换到新Exchange rules。

---

# 102. ShadowExecutionGateway

实现：

```text
ExecutionGateway
```

只接受：

```text
ExecutionMode.SHADOW
```

---

# 103. Wrong Mode

拒绝。

---

# 104. No Live Fallback

---

# 105. No Private Exchange Side Effect

必须证明：

```text
zero Binance private endpoint
zero API signing
zero account query
zero private stream
```

---

# 106. Standard Order

Shadow使用：

```text
standard Order entity
executionMode=SHADOW
runScopeId=shadowRunId
exchangeOrderId=null
```

---

# 107. Standard Fill

```text
source=SHADOW
exchangeTradeId=null
executedAt=MarketReference.referenceTime
```

---

# 108. No ShadowOrder Clone

---

# 109. No ShadowFill Clone

---

# 110. Normal V1 Success

```text
one logical Order
→ one FULL_FILL Fill
```

---

# 111. Idempotent Fill Identity

至少：

```text
shadowRunId
executionRequest identity
campaignSequence
fillSequence=1
```

---

# 112. Duplicate Execute

```text
one economic effect
```

---

# 113. M8-W04 — Strategy Runtime Reuse

每Run：

```text
StrategyContext.executionMode = SHADOW
runScope = shadowRunId
```

---

# 114. Same Runtime

严禁：

```text
ShadowStrategyRuntime
```

复制核心逻辑。

---

# 115. Signal Scope

必须：

```text
SHADOW + shadowRunId
```

---

# 116. Evaluation Key

必须包含：

```text
shadowRunId
campaignSequence / market identity
strategyVersion
```

---

# 117. Decision Semantics

复用M3：

```text
BUY
SELL
HOLD
SKIP
NO_ACTION
```

---

# 118. Intent Mapping

```text
BUY → OPEN_POSITION
SELL → CLOSE_POSITION(targetPositionId)
```

---

# 119. HOLD/SKIP/NO_ACTION

不创建TradingIntent。

---

# 120. TradeEligibility

复用标准service。

---

# 121. Eligibility Uses Virtual Portfolio

绝不能读取：

```text
Live Account
Live Portfolio
```

---

# 122. LIVE_TRADING_ENABLED

Shadow运行：

```text
不依赖其开启
```

所以：

```text
LIVE_TRADING_ENABLED=false
```

仍必须可以完整Shadow。

---

# 123. Private Account Unavailable

Shadow仍可运行。

---

# 124. Market Integrity Still Required

不能因为是Shadow降低market correctness。

---

# 125. Virtual Capital Exhausted

只阻止新BUY。

---

# 126. Existing Position Management

继续：

```text
SELL / Exit
```

---

# 127. Fill Application

Shadow Fill必须走：

```text
standard Fill Application
→ Position
→ Portfolio
→ PnL
```

---

# 128. No Direct Portfolio Mutation

Shadow gateway不得直接：

```text
portfolio.available -= ...
position.quantity += ...
```

---

# 129. Profit Exit

复用：

```text
origin StrategyVersion ExitPolicy
```

---

# 130. Existing Position Version Ownership

不因当前Champion/Candidate改变。

---

# 131. M8-W05 — Campaign Event Barrier

## Goal

每个accepted observation必须让所有members看见同一事实并收敛后，才推进下一Sequence。

---

# 132. Formal Barrier

```text
accept Observation N
→ persist campaignSequence N
→ fan-out to every active member
→ each member processes N
→ all member N results terminal
→ campaign barrier N complete
→ accept/process N+1
```

---

# 133. Why Barrier

避免：

```text
Candidate A at N+2
Comparator still at N
```

后续比较失去时间一致性。

---

# 134. Member Processing Result

至少：

```text
shadowRunId
campaignSequence
evaluationResultRef
intentCount
orderCount
fillCount
portfolioSnapshotRef
equityPointRef
processingStatus
resultHash
```

---

# 135. Business Rejection

例如：

```text
NO_CAPITAL
POSITION_LIMIT
PROFIT_NOT_ELIGIBLE
```

不是Run failure。

---

# 136. Member System Failure

如果member对某Sequence无法恢复：

Campaign正式完整性破坏。

V1：

```text
Campaign FAILED
```

不能让其他members继续生成“可比较”正式证据。

---

# 137. Duplicate Event Delivery

必须：

```text
same campaignSequence logical result
```

---

# 138. Restart Before Member Completion

重启后：

```text
reconcile barrier
identify completed member results
process only missing members
```

---

# 139. Restart After Fill

不能重复：

```text
Order
Fill
Position quantity
PnL
```

---

# 140. ObservationSetHash

对ordered accepted observations：

```text
campaignSequence
market identity/revision
source
quality
referenceHash
```

canonical incremental hash。

---

# 141. RunExecutionHash

覆盖：

```text
run identity facts
ordered observation result hashes
ordered execution facts
final state hash
```

排除：

```text
processing timestamps
DB UUIDs
thread
```

---

# 142. CampaignExecutionHash

覆盖：

```text
campaignDefinitionHash
observationSetHash
ordered runExecutionHashes by memberOrdinal
termination facts
```

---

# 143. TerminationDefinition

V1至少：

```text
MANUAL
END_TIME
CLOSED_OBSERVATION_COUNT
```

---

# 144. END_TIME

```text
end-exclusive
```

---

# 145. Observation Count

达到指定accepted formal closed observations后停止。

---

# 146. STOPPING

一旦termination reached：

```text
do not accept next sequence
finish current barrier
```

---

# 147. No Forced Liquidation

结束时：

```text
OPEN
DEEP_HOLD
```

可以保留。

---

# 148. No Auto SELL

---

# 149. Final Open Position Valuation

使用：

```text
last accepted closed Kline close
```

---

# 150. No Post-Campaign Ticker

---

# 151. Completed Run Cannot Have

```text
PENDING_ENTRY
PENDING_EXIT
frozenCapital > 0
unresolved Order/Fill
```

---

# 152. Open Position Is Valid

不是incomplete。

---

# 153. Finalization

每Run：

```text
final portfolio snapshot
final market reference
final open positions
runExecutionHash
```

Campaign：

```text
observationSetHash
ordered run hashes
campaignExecutionHash
status COMPLETED
```

原子/一致化落库。

---

# 154. M8-W06 — Shadow EquityPoint

每个accepted observation后：

```text
after all decisions/executions/portfolio updates
```

记录：

```text
ShadowEquityPoint
├── shadowRunId
├── campaignSequence
├── eventTime
├── equity
├── realizedPnL
├── unrealizedPnL
├── availableCapital
├── frozenCapital
├── positionCapital
├── activePositionCount
├── pointHash
└── createdAt
```

---

# 155. Initial Anchor

在effectiveStartAt正式第一observation前：

```text
equity = initialCapital
```

建立initial anchor。

---

# 156. No Intrabar Reconstruction

V1不使用：

```text
Kline high/low
```

推断中间equity。

曲线点只在：

```text
accepted closed-Kline event
```

---

# 157. Formal Metrics Eligibility

最终正式 ShadowMetricSet 只对：

```text
Campaign COMPLETED
Run complete
```

生成。

---

# 158. FAILED Campaign

可生成diagnostic summary。

不能生成：

```text
promotion-eligible final evidence
```

---

# 159. Metric Schema

V1：

```text
SHADOW_METRICS_V1
```

---

# 160. ShadowMetricSet

至少：

```text
shadowMetricSetId
shadowCampaignId
shadowRunId
memberRole
strategyVersionId
metricSchemaVersion
effectiveStartAt
effectiveEndAt
durationSeconds
coverage
returns
risk
trades
behavior
finalState
sourceRunExecutionHash
finalMarketReferenceHash
metricHash
calculatedAt
immutable
```

---

# 161. Metric Determinism

同：

```text
immutable Shadow facts
+ metricSchemaVersion
```

得到相同metricHash。

---

# 162. No Current Mutable Inputs

Metrics不得依赖：

```text
current time
current Champion
current market price
current exchange balance
current mutable config
```

---

# 163. Coverage Metrics

```text
acceptedObservationCount
realtimeObservationCount
recoveryObservationCount
delayedObservationCount
realtimeCoverageRate
recoveryCoverageRate
delayedObservationRate
firstObservationAt
lastObservationAt
observationDurationSeconds
```

---

# 164. Coverage Conservation

必须：

```text
accepted
=
realtime
+
recovery
```

否则：

```text
SHADOW_METRIC_SOURCE_COUNT_INCONSISTENT
```

---

# 165. Zero Accepted Observations

rates：

```text
UNDEFINED
```

不是0。

---

# 166. Coverage Is Infrastructure Evidence

Recovery高：

不直接说明Strategy差。

---

# 167. Return Metrics

至少：

```text
initialCapital
endingCostBasisCapital
endingEquity
realizedPnL
unrealizedPnL
totalPnL
totalReturnRate
realizedReturnRate
unrealizedReturnRate
```

---

# 168. Total PnL

```text
realizedPnL + unrealizedPnL
```

---

# 169. Total Return

```text
totalPnL / initialCapital
```

---

# 170. Equity Formula

复用05F：

```text
CostBasisCapital
=
availableCapital + frozenCapital + positionCapital

Equity
=
CostBasisCapital + unrealizedPnL
```

---

# 171. Risk Metrics

至少：

```text
maxDrawdownRate
maxDrawdownAmount
peakEquity
troughEquity
peakEventTime
troughEventTime
maxCapitalUtilization
averageCapitalUtilization
maxActivePositionCount
longestUnderwaterDurationSeconds
```

---

# 172. Drawdown Sign

09B正式：

```text
drawdownAmount = equity - runningPeak
drawdownRate = drawdownAmount / runningPeak
```

因此：

```text
<= 0
```

---

# 173. Max Drawdown

最差点：

```text
minimum(drawdownRate)
minimum(drawdownAmount)
```

保存负值。

---

# 174. Evaluation Drawdown Threshold

为避免负号误判，Evaluation Definition使用：

```text
maximumDrawdownMagnitude >= 0
```

比较：

```text
abs(maxDrawdownRate)
<= threshold
```

---

# 175. Underwater

从：

```text
equity < running peak
```

开始，到恢复peak结束。

Campaign结束仍underwater：

```text
end = effectiveEndAt
```

---

# 176. Capital Utilization

必须复用：

```text
(frozen + positionCapital)
/ (available + frozen + positionCapital)
```

---

# 177. Trade Metrics

至少：

```text
openedPositionCount
closedPositionCount
winningClosedPositionCount
losingClosedPositionCount
breakEvenClosedPositionCount
winRate
grossProfit
grossLoss
profitFactor
averageClosedPositionNetProfit
averageWinningPositionNetProfit
averageLosingPositionNetProfit
averageHoldingDurationSeconds
medianHoldingDurationSeconds
maxHoldingDurationSeconds
buyIntentCount
sellIntentCount
rejectedBuyIntentCount
rejectedSellIntentCount
noCapitalRejectionCount
```

---

# 178. Trade Unit

统计单位：

```text
logical Position
```

不是Fill。

---

# 179. Win

```text
closed position cumulativeRealizedNetProfit > 0
```

---

# 180. Loss

```text
< 0
```

---

# 181. Break Even

```text
compareTo(0) == 0
```

---

# 182. Win Rate

```text
wins / closedPositions
```

closed=0：

```text
UNDEFINED
```

---

# 183. Gross Profit

正 realized net profit总和。

---

# 184. Gross Loss

负profit绝对值总和。

---

# 185. Profit Factor

```text
grossProfit / grossLoss
```

---

# 186. MetricRatio

必须typed：

```text
FINITE
POSITIVE_INFINITY
UNDEFINED
```

---

# 187. No DB Infinity

PostgreSQL NUMERIC不写：

```text
Infinity
NaN
```

---

# 188. Holding Duration

closed Position：

```text
closedAt - openedAt
```

---

# 189. Open Position

不进入closed holding stats。

---

# 190. Behavior Metrics

至少：

```text
buyDecisionCount
sellDecisionCount
holdDecisionCount
skipDecisionCount
noActionDecisionCount
buyTriggerCount
sellCandidateCount
noCapitalCount
profitNotEligibleCount
positionLimitReachedCount
deepHoldEntryCount
trailingExitCount
fixedProfitExitCount
signalAndProfitExitCount
finalOpenPositionCount
finalDeepHoldPositionCount
oldestOpenPositionAgeSeconds nullable
capitalExhaustedObservationCount
```

---

# 191. Behavior Is Not Score

这些只是facts。

---

# 192. Counts Source

Decision counts来自：

```text
StrategyDecision
```

不是log parsing。

---

# 193. Eligibility Counts Source

来自：

```text
TradeEligibilityResult.reasonCodes
```

---

# 194. Final State

至少：

```text
finalAvailableCapital
finalFrozenCapital
finalPositionCapital
finalRealizedPnL
finalUnrealizedPnL
finalEquity
finalActivePositionCount
finalOpenPositionCount
finalDeepHoldPositionCount
finalPendingEntryCount
finalPendingExitCount
finalStateComplete
```

---

# 195. Completed Final State

要求：

```text
finalPendingEntryCount=0
finalPendingExitCount=0
finalFrozenCapital=0
```

---

# 196. Open/DeepHold Valid

不使finalStateComplete=false。

---

# 197. Metric Hash Canonicalization

固定：

```text
field order
decimal canonical
duration seconds
enum text
typed null/undefined
typed infinity
UTF-8
schema version
```

---

# 198. Decimal Canonical

```text
0.1
0.10
0.100
```

经济值相同→hash相同。

---

# 199. Undefined Serialization

显式：

```json
{"state":"UNDEFINED","value":null}
```

---

# 200. Infinity Serialization

显式：

```json
{"state":"POSITIVE_INFINITY","value":null}
```

---

# 201. M8-W07 — Comparator Delta

当Campaign有Comparator：

Candidate对 frozen Comparator 独立比较。

---

# 202. Comparator Identity

必须绑定：

```text
comparatorShadowRunId
comparatorStrategyVersionId
comparatorRunExecutionHash
comparatorMetricHash
```

---

# 203. No Dynamic Champion Lookup

---

# 204. Comparator Compatibility

必须：

```text
same Campaign
same effectiveStartAt
same effectiveEndAt
same acceptedObservationCount
same observationSetHash
same metricSchemaVersion
same ExecutionModelSnapshot
same SymbolTradingRulesRevision
same InitialPortfolioDefinition
```

---

# 205. Observation Mismatch

```text
INDETERMINATE
```

不是Candidate FAIL。

---

# 206. Return Delta

```text
candidate.totalReturnRate
-
comparator.totalReturnRate
```

---

# 207. PnL Delta

```text
candidate.totalPnL
-
comparator.totalPnL
```

---

# 208. Drawdown Delta

09B定义drawdown为负值：

```text
candidate.maxDrawdownRate
-
comparator.maxDrawdownRate
```

例如：

```text
-0.05 - (-0.10) = +0.05
```

是事实差值。

不要命名为：

```text
riskImprovement
```

---

# 209. Win Rate Delta

双方defined才计算。

---

# 210. Profit Factor Delta

只在：

```text
FINITE vs FINITE
```

时计算数值。

其他保存typed comparison state。

---

# 211. No Comparator

```text
ComparatorDeltaMetrics = NOT_APPLICABLE
```

绝不是0。

---

# 212. Candidate-to-Candidate

可供UI并列查看。

M8不排名：

```text
#1 #2 #3
```

---

# 213. M8-W07 — Evidence Sufficiency

在表现规则前先判断：

```text
证据够不够？
```

---

# 214. ShadowEvidenceSufficiency

至少：

```text
status
checks
primaryReason
reasonCodes
sufficiencyHash
```

---

# 215. Status

```text
SUFFICIENT
INSUFFICIENT
INDETERMINATE
```

---

# 216. Why Separate

```text
+5% return over 2 bars
```

不能因为正收益就叫强证据。

---

# 217. M8-W08 — ShadowEvaluationDefinition

至少：

```text
evaluationDefinitionId
version
metricSchemaVersion
minimumAcceptedObservations
minimumObservationDuration
minimumClosedPositions
minimumRealtimeCoverageRate
maximumRecoveryCoverageRate
maximumDelayedObservationRate nullable
requireComparator
minimumTotalReturnRate nullable
maximumDrawdownMagnitude nullable
minimumProfitFactor nullable
maximumNoCapitalRate nullable
comparatorRules
undefinedMetricPolicy
schemaVersion
definitionHash
createdAt
immutable
```

---

# 218. Thresholds Are Configuration

不得硬编码：

```text
30 days
100 trades
90% realtime
10% return
```

---

# 219. Minimum Observations

```text
accepted >= threshold
```

---

# 220. Minimum Duration

使用：

```text
event time
```

不是processing wall clock。

---

# 221. Minimum Closed Positions

必须使用：

```text
closedPositionCount
```

不是opened count。

---

# 222. Realtime Coverage

```text
realtimeCoverageRate >= threshold
```

---

# 223. Recovery Coverage

```text
recoveryCoverageRate <= threshold
```

---

# 224. Delayed Rate

```text
delayedObservationRate <= threshold
```

如果配置。

---

# 225. Comparator Required

缺失：

```text
Evidence Sufficiency = INSUFFICIENT
Evaluation = INDETERMINATE
```

不是FAIL。

---

# 226. Undefined Metric Policy

必须显式。

默认推荐：

```text
required metric undefined
→ INDETERMINATE
```

---

# 227. No Null→Zero

---

# 228. No Infinity→Big Number

---

# 229. Drawdown Rule

使用：

```text
abs(maxDrawdownRate)
<= maximumDrawdownMagnitude
```

---

# 230. No Capital Rate

如09B canonical定义：

```text
capitalExhaustedObservationCount
/
acceptedObservationCount
```

0 accepted：

```text
UNDEFINED
```

---

# 231. Comparator Rules

可配置：

```text
minimumReturnDelta
maximumDrawdownMagnitudeDelta
...
```

但必须typed。

---

# 232. No Composite Score

M8不建立：

```text
0.4 return + 0.3 win rate ...
```

---

# 233. ShadowEvaluation Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 234. PASS

只表示：

```text
Candidate completed Shadow evidence
satisfies exact EvaluationDefinition
```

---

# 235. FAIL

至少一项明确required performance/rule失败。

---

# 236. INDETERMINATE

包括：

```text
insufficient evidence
input integrity incomplete
metric undefined
final state incomplete
comparator mismatch
hash mismatch
metric calculation unavailable
```

---

# 237. Insufficient Evidence

必须：

```text
INDETERMINATE
```

不是FAIL。

---

# 238. EvaluationCheck

至少：

```text
checkCode
category
status
actualValue
threshold
comparatorValue nullable
evidenceRefs
messageCode
```

---

# 239. Check Status

```text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

---

# 240. Reason Codes

至少：

```text
SHADOW_EVIDENCE_SUFFICIENT
SHADOW_OBSERVATION_COUNT_INSUFFICIENT
SHADOW_DURATION_INSUFFICIENT
SHADOW_CLOSED_POSITION_COUNT_INSUFFICIENT
SHADOW_REALTIME_COVERAGE_INSUFFICIENT
SHADOW_RECOVERY_COVERAGE_EXCEEDED
SHADOW_DELAYED_OBSERVATION_RATE_EXCEEDED
SHADOW_COMPARATOR_REQUIRED
SHADOW_COMPARATOR_OBSERVATION_MISMATCH
SHADOW_COMPARATOR_METRIC_SCHEMA_MISMATCH
SHADOW_FINAL_STATE_INCOMPLETE
SHADOW_REQUIRED_METRIC_UNDEFINED
SHADOW_TOTAL_RETURN_RULE_FAILED
SHADOW_DRAWDOWN_RULE_FAILED
SHADOW_PROFIT_FACTOR_RULE_FAILED
SHADOW_NO_CAPITAL_RULE_FAILED
```

---

# 241. Evaluation Identity

必须绑定：

```text
shadowCampaignId
campaignDefinitionHash
campaignExecutionHash
observationSetHash
candidate runExecutionHash
candidate metricHash
comparator metricHash nullable
evaluationDefinitionHash
```

---

# 242. EvaluationHash

canonical SHA-256。

不包含：

```text
evaluatedAt
UUID
```

---

# 243. Metric Recalculation

同：

```text
sourceRunExecutionHash
metricSchemaVersion
```

重复计算：

```text
same metricHash
```

---

# 244. New Metric Version

新算法：

```text
SHADOW_METRICS_V2
```

产生新MetricSet。

旧Evidence仍引用V1。

---

# 245. New Evaluation Definition

可对同MetricSet重评。

不覆盖旧Evaluation。

---

# 246. M8-W09 — PromotionEvidenceSnapshot

## Goal

形成给M9的只读证据包。

---

# 247. Purpose

只回答：

```text
这个 StrategyVersion 到目前为止有哪些冻结证据？
```

不回答：

```text
是否批准 Champion？
```

---

# 248. Evidence Sources

V1推荐：

```text
StrategyVersion identity/hash
ConfigSnapshot identity/hash
RuntimeCodeRevision

Backtest evidence ref nullable
WalkForward evidence ref nullable
WalkForward Robustness ref nullable

ShadowCampaign identity/hash
ShadowRun identity/hash
ShadowMetricSet identity/hash
ShadowEvaluation identity/hash
Comparator evidence nullable
```

---

# 249. PromotionEvidenceSnapshot

至少：

```text
promotionEvidenceSnapshotId
strategyId
strategyVersionId
strategyDefinitionHash
configSnapshotId
configHash
runtimeCodeRevision

backtestEvidenceRef nullable
walkForwardEvidenceRef nullable
robustnessEvidenceRef nullable

shadowCampaignId
shadowCampaignDefinitionHash
shadowCampaignExecutionHash
shadowRunId
shadowRunExecutionHash
shadowMetricSetId
shadowMetricHash
shadowEvaluationId
shadowEvaluationHash

comparatorEvidence nullable

evidenceSchemaVersion
evidenceHash
createdAt
immutable
```

---

# 250. Evidence Schema Version

V1：

```text
PROMOTION_EVIDENCE_V1
```

---

# 251. Comparator Evidence

至少：

```text
strategyVersionId
strategyDefinitionHash
shadowRunId
runExecutionHash
metricSetId
metricHash
role
```

---

# 252. Missing Earlier Evidence

显式记录：

```text
BACKTEST_EVIDENCE_MISSING
WALK_FORWARD_EVIDENCE_MISSING
ROBUSTNESS_EVIDENCE_MISSING
```

---

# 253. No Fake Empty Hash

---

# 254. Whether Missing Evidence Blocks Promotion

M8不决定。

M9 policy决定。

---

# 255. Evidence Hash

覆盖所有：

```text
source identities
source hashes
schema version
missing-evidence typed states
```

---

# 256. Evidence Hash Excludes

```text
createdAt
snapshot UUID
```

---

# 257. Append-Only

新Shadow Campaign或新Research evidence：

```text
new PromotionEvidenceSnapshot
```

不能改旧snapshot。

---

# 258. PASS Is Not Promotion Eligibility

Evidence不能写：

```text
approvedForChampion=true
```

---

# 259. AI Restriction

AI未来可：

```text
read
explain
propose next experiment
```

不得：

```text
alter metric
alter evaluation
alter evidence hash
promote
```

---

# 260. M8 Persistence

建议至少：

```text
shadow_campaign
shadow_campaign_member
shadow_admission
shadow_run
shadow_observation
shadow_run_observation_result
shadow_execution_model_snapshot
shadow_equity_point
shadow_run_execution_snapshot
shadow_campaign_execution_snapshot

shadow_metric_set
shadow_evaluation_definition
shadow_evaluation
promotion_evidence_snapshot
```

---

# 261. Standard Trading Tables

仍复用：

```text
portfolio
position
trading_intent
execution_request
order
fill
trade_record
```

通过：

```text
executionMode=SHADOW
runScopeId=shadowRunId
```

隔离。

---

# 262. No Shadow-Specific Order Table

---

# 263. M8 Public APIs — Campaign

建议：

```http
GET  /api/v1/shadow/campaigns
GET  /api/v1/shadow/campaigns/{campaignId}
GET  /api/v1/shadow/campaigns/{campaignId}/members
GET  /api/v1/shadow/campaigns/{campaignId}/observations
GET  /api/v1/shadow/campaigns/{campaignId}/runs
GET  /api/v1/shadow/campaigns/{campaignId}/execution-summary
```

Commands：

```http
POST /api/v1/shadow/campaigns
POST /api/v1/shadow/campaigns/{id}/validation-requests
POST /api/v1/shadow/campaigns/{id}/start-requests
POST /api/v1/shadow/campaigns/{id}/stop-requests
POST /api/v1/shadow/campaigns/{id}/cancel-requests
```

---

# 264. Public APIs — Metrics / Evidence

```http
GET  /api/v1/shadow/runs/{runId}/equity
GET  /api/v1/shadow/runs/{runId}/metrics
GET  /api/v1/shadow/campaigns/{campaignId}/comparisons
GET  /api/v1/shadow/campaigns/{campaignId}/evaluations
GET  /api/v1/shadow/campaigns/{campaignId}/promotion-evidence
```

Mutations：

```http
POST /api/v1/shadow/campaigns/{campaignId}/metric-calculation-requests
POST /api/v1/shadow/campaigns/{campaignId}/evaluation-requests
POST /api/v1/shadow/campaigns/{campaignId}/promotion-evidence-requests
```

若14H/12I已有正式路径，服从正式contract。

---

# 265. GET Side-Effect Free

不得：

```text
start Campaign
advance state
execute shadow order
calculate missing metrics implicitly
evaluate
build evidence
```

---

# 266. SSE

至少：

```text
ShadowCampaignChanged
ShadowObservationAccepted
ShadowRunChanged
ShadowRunBarrierCompleted
ShadowCampaignCompleted
ShadowMetricsCalculated
ShadowEvaluationCompleted
PromotionEvidenceCreated
```

---

# 267. SSE Rules

```text
at-least-once
revision-aware
resync supported
```

---

# 268. Frontend Projection

Campaign页面至少显示：

```text
member role
StrategyVersion
effective start/end
observation count
REALTIME/recovery/delayed coverage
Total Return
Realized/Unrealized PnL
Ending Equity
Max Drawdown
Profit Factor
Win Rate
Closed/Open Positions
Capital Utilization
No-Capital
Comparator delta if present
Sufficiency
Evaluation checks
Evidence hash
```

---

# 269. Undefined UI

显示：

```text
N/A
∞
```

不能：

```text
0
999999
NaN
```

---

# 270. Comparator UI

展示：

```text
Candidate
Comparator
Delta
```

但不能默认：

```text
green=better
red=worse
```

所有“通过/失败”来自明确EvaluationCheck。

---

# 271. PASS Warning

必须明确：

```text
Shadow PASS is evidence only.
It does not promote Champion or enable Live trading.
```

---

# 272. M8 Observability

至少：

```text
qsp_shadow_campaign_total
qsp_shadow_campaign_running
qsp_shadow_observation_total{source,quality}
qsp_shadow_gap_total
qsp_shadow_recovery_total
qsp_shadow_execution_total
qsp_shadow_member_failure_total
qsp_shadow_metrics_calculated_total
qsp_shadow_metrics_failed_total{reason}
qsp_shadow_evaluations_total{status}
qsp_shadow_evidence_sufficiency_total{status}
qsp_promotion_evidence_built_total
qsp_promotion_evidence_build_failed_total{reason}
```

---

# 273. Low Cardinality

禁止tags：

```text
shadowRunId
campaignId
strategyVersionId
evidenceHash
```

---

# 274. Structured Logs

至少：

```text
shadowCampaignId
shadowRunId
memberRole
strategyVersionId
campaignSequence
observationSource
observationQuality
orderId
fillId
metricSchemaVersion
metricHash
evaluationDefinitionHash
evaluationHash
evidenceHash
reasonCode
correlationId
```

---

# 275. M8 Test Layers

至少：

```text
Pure domain
Execution model pure calculators
Market observation integration
Strategy runtime integration
Trading/Portfolio integration
PostgreSQL Testcontainers
Recovery
Metrics
Comparator
Evaluation
Evidence
Architecture
Full Shadow E2E
```

---

# 276. Mandatory Tests — Domain

```text
ShadowCampaignTest
ShadowCampaignLifecycleTest
ShadowCampaignDefinitionHashTest
ShadowMemberFreezeTest
ShadowComparatorFreezeTest
ShadowAdmissionTest
ShadowAdmissionRepositoryIT
ShadowRunIsolationIT
```

---

# 277. Mandatory Tests — Observation

```text
ShadowWarmupTest
ShadowEffectiveStartTest
ShadowNoRetroactiveStartTest
ShadowRealtimeObservationTest
ShadowRecoveryBackfillTest
ShadowRecoveryProvenanceTest
ShadowObservationSequenceTest
ShadowDuplicateObservationIT
ShadowOutOfOrderObservationTest
ShadowGapPauseTest
ShadowUnrecoverableGapTest
ShadowCorrectionConflictTest
ShadowCampaignFanoutIT
ShadowOneEventBarrierIT
```

---

# 278. Mandatory Tests — Execution

```text
ShadowExecutionModelTest
ShadowExecutionModelHashTest
ShadowExecutionGatewayModeTest
ShadowFillPriceCalculatorTest
ShadowFeeCalculatorTest
ShadowBudgetTest
ShadowRuleRevisionTest
ShadowExecutionIdempotencyIT
ShadowOrderFillIntegrationIT
ShadowNoPrivateExchangeCallTest
ShadowVirtualPortfolioIsolationIT
ShadowNoLiveMutationIT
```

---

# 279. Mandatory Tests — Finalization

```text
ShadowManualTerminationIT
ShadowEndTimeTerminationIT
ShadowObservationCountTerminationIT
ShadowNoForceLiquidationIT
ShadowOpenPositionFinalValuationIT
ShadowPendingStatePreventsCompletionIT
ShadowRestartBarrierRecoveryIT
ShadowRunExecutionHashTest
ShadowCampaignExecutionHashTest
```

---

# 280. Mandatory Tests — Metrics

```text
ShadowEquityPointTest
ShadowCoverageMetricsTest
ShadowCoverageConservationTest
ShadowReturnMetricsTest
ShadowRiskMetricsTest
ShadowDrawdownSignTest
ShadowUnderwaterDurationTest
ShadowTradeMetricsTest
ShadowProfitFactorTypedTest
ShadowBehaviorMetricsTest
ShadowFinalStateMetricsTest
ShadowMetricHashTest
ShadowMetricRecalculationIT
```

---

# 281. Mandatory Tests — Comparator / Evaluation

```text
ShadowComparatorDeltaTest
ShadowComparatorObservationMismatchTest
ShadowNoComparatorTest
ShadowEvidenceSufficiencyTest
ShadowEvaluationDefinitionValidationTest
ShadowEvaluationPassTest
ShadowEvaluationFailTest
ShadowEvaluationIndeterminateTest
ShadowEvaluationHashTest
```

---

# 282. Mandatory Tests — Evidence

```text
PromotionEvidenceSnapshotTest
PromotionEvidenceHashTest
PromotionEvidenceMissingResearchTest
PromotionEvidenceAppendOnlyIT
ShadowPassDoesNotPromoteTest
ShadowAiCannotMutateEvidenceTest
```

---

# 283. Full E2E Scenario

至少：

```text
Candidate + frozen Comparator
→ Admission
→ Warm-Up
→ Effective Start
→ N real-time closed observations
→ at least one simulated BUY
→ Position OPEN
→ at least one simulated SELL or open final valuation
→ Campaign termination
→ Metrics
→ Comparator Delta
→ Evidence Sufficiency
→ Evaluation
→ PromotionEvidenceSnapshot
```

---

# 284. Warm-Up Test

必须证明：

```text
warm-up changes Indicator/Signal baseline
but
no TradingIntent / Order / Fill
```

---

# 285. Retroactive Test

Campaign在T启动。

向其注入T-1历史Closed Kline作为formal observation：

```text
reject
```

---

# 286. Shared Start Test

所有members：

```text
same effectiveStartAt
```

---

# 287. Shared Observation Test

同campaignSequence：

所有members：

```text
same market reference hash
```

---

# 288. Recovery Provenance Test

recovery backfill：

```text
source=RECOVERY_BACKFILL
```

metrics：

```text
recoveryObservationCount +1
```

---

# 289. Gap Test

缺一根：

后续bar不能跨过去处理。

---

# 290. Duplicate Test

同bar重复：

```text
one evaluation
one order set
one equity point
```

---

# 291. Correction Test

已accepted同bar不同content：

不得改写。

---

# 292. Wrong Mode

LIVE/PAPER/BACKTEST request传ShadowGateway：

```text
reject
```

---

# 293. Private Call Test

使用 spy/fake private Exchange adapter：

```text
zero invocations
```

---

# 294. Live Isolation Test

Shadow交易后：

```text
Live Portfolio unchanged
Live Positions unchanged
Live Orders unchanged
```

---

# 295. Budget Test

BUY：

```text
gross + fee <= reservation
```

---

# 296. Comparator Freeze Test

Campaign运行期间系统Champion发生变化：

Comparator不变。

---

# 297. One-Event Barrier Test

人为让Candidate处理慢。

Comparator不能提前处理下一Sequence。

---

# 298. Restart Barrier Test

一member完成、一member未完成时crash：

恢复后：

```text
completed member not rerun economically
missing member completes
barrier closes once
```

---

# 299. Stop Test

STOPPING时：

```text
no new observation
current barrier converges
```

---

# 300. No Force Liquidation Test

结束有OPEN Position：

仍OPEN。

---

# 301. Final Valuation Test

结束后市场又上涨：

已完成MetricSet不变。

---

# 302. Coverage Zero Test

0 accepted observations：

rates undefined。

---

# 303. Coverage Conservation Test

accepted != realtime + recovery：

metric calculation fail/integrity error。

---

# 304. Drawdown Test

equity：

```text
100
120
90
110
80
```

09B负值语义：

peak 120 → trough 80：

```text
maxDrawdownAmount = -40
maxDrawdownRate = -1/3
```

---

# 305. Open Position Drawdown

必须进入equity curve。

---

# 306. Profit Factor Zero Loss

```text
POSITIVE_INFINITY
```

typed。

---

# 307. Zero Closed Trade

```text
winRate=UNDEFINED
profitFactor=UNDEFINED or according to gross profit state
holding stats undefined
```

---

# 308. Behavior Source Test

不能通过log文本统计。

---

# 309. Comparator Mismatch Test

不同observationSet：

```text
INDETERMINATE
```

---

# 310. No Comparator Test

delta：

```text
NOT_APPLICABLE
```

---

# 311. Sufficiency Test

高收益但：

```text
observations below minimum
```

→

```text
INSUFFICIENT
Evaluation INDETERMINATE
```

---

# 312. Evaluation FAIL Test

证据足够，但明确Return规则未满足：

```text
FAIL
```

---

# 313. Evaluation PASS Test

全部required checks满足：

```text
PASS
```

同时：

```text
StrategyVersion status unchanged
```

---

# 314. Evidence Test

Snapshot建立后：

修改/新增后续research事实：

旧snapshot hash不变。

---

# 315. Hash Determinism

不同：

```text
UUID
createdAt
worker
processing speed
```

不得改变：

```text
runExecutionHash
campaignExecutionHash
metricHash
evaluationHash
evidenceHash
```

---

# 316. PostgreSQL Testcontainers

必须覆盖所有核心持久化。

---

# 317. No H2 Sole Proof

---

# 318. Architecture Test

至少：

```text
shadow !→ market.internal
shadow !→ strategy.internal
shadow !→ portfolio.internal
shadow !→ Binance private trading adapter
ShadowExecutionGateway !→ secrets
```

---

# 319. M8 Requirements

至少登记：

```text
QSP-15K-REQ-001 Shadow must be forward-only evidence over market events arriving after Campaign admission/freeze and historical replay must not be relabeled as Shadow

QSP-15K-REQ-002 ShadowCampaign must freeze member StrategyVersions, ConfigSnapshots, InitialPortfolioDefinition, ShadowExecutionModel, SymbolTradingRulesRevision, Comparator identity and observation/termination policies before RUNNING

QSP-15K-REQ-003 Campaign members must be immutable after READY and late Candidates must require a new Campaign

QSP-15K-REQ-004 every Campaign member must execute in an isolated ShadowRun with ExecutionMode.SHADOW and runScope=shadowRunId

QSP-15K-REQ-005 Shadow Runs must isolate Signal State, StrategyEvaluation, Portfolio, Position, TradingIntent, Order, Fill and PnL from other Runs and from Live/Paper/Backtest state

QSP-15K-REQ-006 Shadow virtual Portfolio must begin from the frozen InitialPortfolioDefinition and must not import existing Live/Paper/Backtest Positions

QSP-15K-REQ-007 Comparator identity must be explicitly frozen before the Campaign starts and must not follow later current-Champion changes

QSP-15K-REQ-008 ShadowAdmission must validate immutable members/config, warm-up capacity, Market configuration, ExecutionModel, rules revision, termination policy and absence of reachable private Live side effects

QSP-15K-REQ-009 Shadow warm-up must use only CLOSED historical Klines before effectiveStartAt, may establish Indicator/Signal state, and must not create TradingIntent, Order, Fill, Position or formal Shadow evidence

QSP-15K-REQ-010 effectiveStartAt must be a shared forward closed-market event boundary established after Campaign admission and must never be retroactively set before formal admission

QSP-15K-REQ-011 all Campaign members must consume the same accepted ordered market observation set and the same campaignSequence/MarketReference for each formal event

QSP-15K-REQ-012 Shadow must consume Market facts through market.api and must not create a second direct Binance market WebSocket subscription path

QSP-15K-REQ-013 formal Strategy evaluation in Shadow must consume CLOSED Klines only

QSP-15K-REQ-014 ObservationSource must distinguish REALTIME from RECOVERY_BACKFILL and recovery observations must never be silently reported as realtime

QSP-15K-REQ-015 recovery backfill must be processed in event-time order and later market events must not be processed across an unresolved gap

QSP-15K-REQ-016 duplicate accepted Kline delivery must be idempotent and must not duplicate StrategyEvaluation, Order, Fill or EquityPoint

QSP-15K-REQ-017 conflicting correction/revision for an already-consumed formal observation must not silently rewrite Shadow history

QSP-15K-REQ-018 ShadowExecutionGateway must implement the common ExecutionGateway contract, accept only SHADOW mode and have zero private Exchange account/order side effects

QSP-15K-REQ-019 LIVE_TRADING_ENABLED=false and unavailable Live/private account services must not prevent valid Shadow execution

QSP-15K-REQ-020 V1 ShadowExecutionModel must explicitly version CURRENT_CLOSED_BAR_CLOSE, ACCEPTED_CLOSED_KLINE_CLOSE, MARKET_ONLY_V1, FULL_FILL_V1, deterministic fee/slippage and no-randomness semantics

QSP-15K-REQ-021 Shadow execution reference price must be bound to the shared accepted campaign observation and Gateway must not query an arbitrary later/latest ticker

QSP-15K-REQ-022 BUY/SELL slippage, fee, quantity, budget and exchange-rule normalization must use BigDecimal/shared trading rules and BUY debit must not exceed its reservation

QSP-15K-REQ-023 Campaign rules revision must remain frozen during a Campaign and must not silently switch to current Exchange rules

QSP-15K-REQ-024 V1 unsupported LIMIT semantics must fail explicitly rather than being simulated as MARKET

QSP-15K-REQ-025 Shadow must reuse standard Order and Fill domain entities with SHADOW provenance and must not create parallel ShadowOrder/ShadowFill domains

QSP-15K-REQ-026 Shadow Order/Fill must not fabricate Exchange order/trade IDs and standard Fill application must drive Position/Portfolio/PnL updates

QSP-15K-REQ-027 ShadowExecutionGateway must not directly mutate Portfolio or Position state

QSP-15K-REQ-028 Shadow TradeEligibility must use the Run's virtual Portfolio and must not read Live Account availability/readiness

QSP-15K-REQ-029 virtual capital exhaustion must block only new BUY admission and must not prevent management/exits of existing virtual Positions

QSP-15K-REQ-030 each accepted Campaign observation must pass a one-event barrier across all members before the next campaignSequence is processed

QSP-15K-REQ-031 a member unrecoverable processing/system failure must prevent the Campaign from producing formally comparable COMPLETED evidence

QSP-15K-REQ-032 crash/restart during a Campaign barrier must reconcile durable member results and must not duplicate execution/economic effects

QSP-15K-REQ-033 Campaign termination must stop new observations, allow the current admitted barrier to converge and must not force-liquidate open Positions

QSP-15K-REQ-034 formal Campaign completion must have no unresolved PENDING_ENTRY/PENDING_EXIT/frozen capital/execution state while OPEN/DEEP_HOLD Positions remain valid

QSP-15K-REQ-035 end-of-Campaign open Position valuation must use the last accepted closed Kline reference and must not use any later ticker/future market event

QSP-15K-REQ-036 RunExecutionHash, ObservationSetHash and CampaignExecutionHash must use canonical business facts and must not depend on UUIDs, processing timestamps or worker timing

QSP-15K-REQ-037 final formal Shadow metrics must be generated only from COMPLETED Campaign/Run immutable facts; failed Campaign data may only be diagnostic

QSP-15K-REQ-038 SHADOW_METRICS_V1 must compute immutable Coverage, Return, Risk, Trade, Behavior and FinalState metrics from authoritative Shadow facts

QSP-15K-REQ-039 coverage metrics must preserve REALTIME/RECOVERY provenance, enforce accepted=realtime+recovery conservation and leave zero-denominator rates undefined

QSP-15K-REQ-040 Shadow final return/equity must reuse the canonical Portfolio/PnL formulas and open positions must remain valued rather than force-closed

QSP-15K-REQ-041 Shadow drawdown must use the per-accepted-observation equity curve and preserve the 09B negative drawdown sign convention

QSP-15K-REQ-042 Shadow capital-utilization metrics must reuse the canonical Portfolio formula rather than defining a Shadow-specific denominator

QSP-15K-REQ-043 Shadow trade statistics must use completed logical Positions rather than Fill count and zero closed-trade ratios must remain typed undefined

QSP-15K-REQ-044 ProfitFactor must use FINITE/POSITIVE_INFINITY/UNDEFINED typed semantics and must not persist NaN/Infinity into NUMERIC columns

QSP-15K-REQ-045 Behavior metrics must be derived from structured StrategyDecision/TradeEligibility facts rather than parsing logs

QSP-15K-REQ-046 Candidate-vs-Comparator metrics must bind frozen Comparator identity/hash and verify same Campaign observation/execution/metric compatibility before calculating deltas

QSP-15K-REQ-047 Comparator observation/schema/integrity mismatch must produce INDETERMINATE comparison/evaluation rather than Candidate FAIL

QSP-15K-REQ-048 absence of Comparator must remain NOT_APPLICABLE and must never be represented as zero delta or an implicit baseline

QSP-15K-REQ-049 evidence sufficiency must be evaluated separately from strategy performance and insufficient observations/duration/trades/coverage must produce INSUFFICIENT and ShadowEvaluation INDETERMINATE

QSP-15K-REQ-050 ShadowEvaluationDefinition thresholds and comparator rules must be immutable/versioned configuration rather than hardcoded business constants

QSP-15K-REQ-051 undefined required metrics and insufficient evidence must never be coerced to FAIL or zero without an explicit compatible policy

QSP-15K-REQ-052 ShadowEvaluation must return PASS only when sufficient/integrity-complete evidence explicitly satisfies all required checks, FAIL only for explicit rule violations, and INDETERMINATE for evidence/integrity/undefined conditions

QSP-15K-REQ-053 metric/evaluation calculations must be deterministic, canonical and versioned; recalculation with the same source hashes/schema must be idempotent

QSP-15K-REQ-054 PromotionEvidenceSnapshot must be an immutable append-only package of Strategy, Backtest/WalkForward references, Shadow Campaign/Run/Metrics/Evaluation and Comparator evidence identities/hashes

QSP-15K-REQ-055 missing Backtest/WalkForward/Robustness lineage must be represented explicitly and must not be repaired by fabricated hashes

QSP-15K-REQ-056 M8 must not decide whether missing earlier evidence is acceptable for Promotion; that authority belongs to M9 Promotion policy

QSP-15K-REQ-057 ShadowEvaluation PASS and PromotionEvidenceSnapshot creation must not mutate StrategyVersion status, current Champion or Live enablement

QSP-15K-REQ-058 read APIs must remain side-effect free and must not implicitly start Campaigns, process observations, calculate metrics, evaluate or build evidence

QSP-15K-REQ-059 automated verification must include no-retroactive-Shadow, shared observation fairness, recovery provenance, one-event barrier, Live isolation, restart idempotency, open-position finalization, metric determinism and PASS-does-not-promote tests

QSP-15K-REQ-060 M0–M7 regression and Spring Modulith architecture verification must remain green

QSP-15K-REQ-061 Codex may mark M8 READY_FOR_REVIEW but must not self-declare M8 ACCEPTED
```

建议全部 Q0。

---

# 320. M8 Rejection Conditions — Safety

任一即不能进入M9：

```text
Shadow imports Live account balance
Shadow calls private exchange API
Shadow submits/cancels real order
Shadow loads trading credential
Shadow consumes private Fill stream
Shadow mutates Live Portfolio/Position
```

---

# 321. Rejection Conditions — Forward Evidence

```text
historical replay labeled Shadow
effectiveStartAt backdated
late member added
different members see different observation set
recovery data hidden as realtime
gap silently skipped
accepted history rewritten
```

---

# 322. Rejection Conditions — Execution

```text
latest ticker queried per member
rules revision drifts
ShadowOrder parallel domain
ShadowFill parallel domain
direct Position mutation
BUY budget overspend
fake exchange IDs
```

---

# 323. Rejection Conditions — Finalization

```text
force close at end
post-campaign ticker used for valuation
pending execution still exists in COMPLETED
unresolved member but Campaign COMPLETED
```

---

# 324. Rejection Conditions — Metrics

```text
metrics from FAILED Campaign considered formal evidence
recovery counted as realtime
zero denominator => 0
drawdown sign inconsistent
trade count = fill count
Infinity stored as NUMERIC
logs parsed for Decision counts
```

---

# 325. Rejection Conditions — Evaluation / Evidence

```text
insufficient evidence => FAIL
no comparator => zero delta
dynamic current Champion comparator
magic composite score
Shadow PASS auto-promotes
PromotionEvidence mutable
missing upstream evidence fabricated
```

---

# 326. Documentation

至少：

```text
docs/backend/SHADOW-CAMPAIGN.md
docs/backend/SHADOW-OBSERVATION.md
docs/backend/SHADOW-EXECUTION.md
docs/backend/SHADOW-RECOVERY.md
docs/backend/SHADOW-METRICS.md
docs/backend/SHADOW-EVALUATION.md
docs/backend/PROMOTION-EVIDENCE.md
```

---

# 327. AGENTS Update

至少：

```text
Shadow is forward-only research; never relabel historical replay as Shadow.
All Campaign members must see the same accepted market observation set and shared campaignSequence.
Shadow must consume Market facts through market.api, not direct Binance market subscriptions.
Recovery backfill must remain explicitly tagged and must never be counted as realtime.
Do not process across unresolved market gaps.
ShadowExecutionGateway must have zero private Exchange side effects and must not load Live credentials.
Shadow must reuse standard Order/Fill/Position/Portfolio/PnL paths.
Do not query latest ticker inside Shadow execution; use the frozen campaign observation reference.
Campaign member/comparator identity is frozen after READY.
Shadow termination must not force-close open positions.
Insufficient evidence means INDETERMINATE, not strategy FAIL.
No comparator means NOT_APPLICABLE, not zero delta.
Shadow PASS never promotes StrategyVersion or enables Live.
PromotionEvidenceSnapshot is immutable and append-only.
```

---

# 328. PROJECT_STATUS

```text
Current Milestone: M8
```

---

# 329. WORK-QUEUE

登记：

```text
M8-W01 ... M8-W10
M8-EXIT-B01
```

---

# 330. Risk Register

至少：

```text
retroactive shadow evidence
campaign member drift
comparator drift
unequal observation fanout
recovery/realtime provenance loss
market gap skip
observation correction rewrite
cross-run state contamination
private API leakage
latest-price unfairness
rules drift
budget overspend
event barrier race
duplicate Fill after restart
force liquidation
post-campaign valuation leak
coverage count corruption
undefined metric coercion
comparator incompatibility
evidence insufficiency misclassified
PASS auto-promotion
evidence mutation
```

---

# 331. M8-EXIT-B01 — Campaign

必须：

```text
immutable Campaign definition
frozen members
frozen comparator
admission
shared initial portfolio
```

---

# 332. Exit — Forward Time

必须证明：

```text
warm-up historical only
formal evidence forward-only
shared effectiveStartAt
no retroactive start
```

---

# 333. Exit — Observation

必须：

```text
REALTIME / RECOVERY_BACKFILL
campaignSequence
same events all members
gap protection
duplicate idempotency
```

---

# 334. Exit — Execution

必须：

```text
ExecutionGateway(SHADOW)
standard Order/Fill
same Trading/Portfolio/PnL
zero private exchange side effect
```

---

# 335. Exit — Isolation

```text
Run A ≠ Run B
Shadow ≠ Live
```

---

# 336. Exit — Barrier

必须：

```text
all members complete N
before N+1
```

---

# 337. Exit — Finalization

```text
no unresolved execution
no force close
final open valuation frozen
run/campaign hashes
```

---

# 338. Exit — Metrics

```text
SHADOW_METRICS_V1
Coverage
Return
Risk
Trade
Behavior
FinalState
metricHash
```

---

# 339. Exit — Comparator

如果存在：

```text
frozen
compatible
same observation set
deltas deterministic
```

---

# 340. Exit — Sufficiency

```text
SUFFICIENT
INSUFFICIENT
INDETERMINATE
```

正确。

---

# 341. Exit — Evaluation

```text
PASS
FAIL
INDETERMINATE
```

正确。

---

# 342. Exit — Promotion Evidence

必须：

```text
immutable
append-only
lineage-linked
hash-bound
no promotion side effect
```

---

# 343. Exit — Research Demo

M8结束必须可展示：

```text
Dataset
→ Backtest
→ Experiment
→ Walk-Forward
→ frozen Candidate
→ Shadow Campaign
→ real forward Closed Klines
→ Shadow Execution
→ Metrics
→ Comparator Evidence
→ Shadow Evaluation
→ PromotionEvidenceSnapshot
```

且：

```text
no real order
```

---

# 344. M0–M7 Regression

全部通过。

---

# 345. Full Verification

实际运行：

```text
cd unx
./mvnw verify
```

---

# 346. M8 Completion Report

必须输出：

```text
Milestone: M8
State:
Source Revision:

Shadow Domain:
- Campaign:
- Run:
- member roles:
- comparator:
- lifecycle:
- definitionHash:

Admission:
- checks:
- admissionHash:
- member freeze:
- comparator freeze:
- private-side-effect check:

Warm-Up:
- required bars:
- baseline:
- no trading:
- history boundary:

Forward Activation:
- requestedStartAt:
- effectiveStartAt:
- market readiness:
- shared start:

Observation:
- campaignSequence:
- REALTIME:
- RECOVERY_BACKFILL:
- quality:
- delay policy:
- duplicate handling:
- gap handling:
- correction handling:
- observationSetHash:

Shadow Execution:
- gateway:
- executionModelVersion:
- price policy:
- fill policy:
- fee:
- slippage:
- rules revision:
- budget:
- Fill source:
- private exchange calls:

Strategy / Trading:
- same Runtime:
- Signal runScope:
- TradeEligibility:
- virtual Portfolio:
- standard Order/Fill:
- Position/PnL:

Campaign Barrier:
- one-event barrier:
- failure behavior:
- duplicate events:
- restart recovery:

Termination:
- modes:
- STOPPING:
- no force liquidation:
- final valuation:
- final state:
- RunExecutionHash:
- CampaignExecutionHash:

Metrics:
- schema version:
- metricHash:
- coverage:
- return:
- risk:
- trade:
- behavior:
- final state:
- ratio typed semantics:

Comparator:
- frozen identity:
- compatibility:
- deltas:
- no-comparator:
- mismatch behavior:

Evidence Sufficiency:
- status:
- observations:
- duration:
- trades:
- realtime coverage:
- recovery coverage:
- delayed rate:

Shadow Evaluation:
- definition version/hash:
- PASS:
- FAIL:
- INDETERMINATE:
- checks:
- evaluationHash:

Promotion Evidence:
- schema:
- Backtest ref:
- WalkForward ref:
- Robustness ref:
- Shadow refs:
- Comparator ref:
- missing evidence semantics:
- evidenceHash:
- immutability:

Safety:
- LIVE_TRADING_ENABLED:
- no private REST:
- no signing:
- no credentials:
- no account read:
- no Live mutation:

Tests:
- domain:
- warmup:
- no-retroactive:
- observations:
- recovery:
- gap:
- barrier:
- execution:
- isolation:
- restart:
- termination:
- metrics:
- comparator:
- sufficiency:
- evaluation:
- evidence:
- PostgreSQL:
- architecture:

Verification:
- commands:
- results:

QSP-15K Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- single symbol/interval
- CLOSED Kline only
- MARKET_ONLY_V1
- FULL_FILL_V1
- fixed fee/slippage
- no order-book model
- no real account
- no Live execution
- ...

Deferred To M9:
- Promotion Gate
- Human Approval
- Champion switch
- evidence applicability policy
- position-origin compatibility

Blockers:
- ...

Recommended Next:
- M9 Promotion Governance

Ready For Review:
- YES / NO
```

---

# 347. Final Acceptance Criteria

M8必须全部满足：

1. ShadowCampaign exists。
2. ShadowRun exists。
3. ShadowAdmission exists。
4. Campaign members frozen。
5. Comparator frozen。
6. InitialPortfolio frozen。
7. ExecutionModel frozen。
8. Rules revision frozen。
9. Observation policy frozen。
10. Termination frozen。
11. CampaignDefinitionHash deterministic。
12. UUID excluded from hash。
13. CREATED。
14. VALIDATING。
15. READY。
16. RUNNING。
17. STOPPING。
18. COMPLETED。
19. FAILED。
20. CANCELLED。
21. RUNNING no member mutation。
22. late Candidate new Campaign。
23. member ordinal stable。
24. CANDIDATE DRAFT rejected。
25. Comparator immutable。
26. current Champion change no comparator drift。
27. run executionMode=SHADOW。
28. runScope=shadowRunId。
29. virtual Portfolio per Run。
30. SignalState per Run。
31. Position per Run。
32. Order/Fill per Run。
33. no Live state sharing。
34. no Live open-position import。
35. no Paper import。
36. no Backtest ending portfolio import。
37. Admission validates members。
38. Admission validates config。
39. Admission validates indicators。
40. Admission validates warmup。
41. Admission validates Market。
42. Admission validates execution model。
43. Admission validates rules。
44. Admission validates termination。
45. Admission validates definition hash。
46. Admission checks no private adapter path。
47. no AI override。
48. Shadow forward-only。
49. warm-up historical allowed。
50. warm-up closed only。
51. warm-up no Intent。
52. warm-up no Order。
53. warm-up no Fill。
54. warm-up no Position。
55. warm-up no formal metrics。
56. warm-up establishes Signal baseline。
57. warmup insufficient blocks run。
58. requestedStartAt persisted。
59. effectiveStartAt persisted。
60. no retroactive effective start。
61. shared effectiveStartAt。
62. Market READY before activation。
63. closed Kline only。
64. Shadow no direct Binance WS。
65. campaignSequence monotonic。
66. observation identity persisted。
67. REALTIME source。
68. RECOVERY_BACKFILL source。
69. recovery not hidden realtime。
70. ObservationQuality。
71. delayed policy frozen。
72. all members same sequence。
73. all members same reference।
74. duplicate Kline idempotent。
75. duplicate no duplicate evaluation。
76. duplicate no duplicate order。
77. duplicate no duplicate fill。
78. accepted revision immutable。
79. conflicting correction not silent。
80. stale event no rollback。
81. unresolved gap blocks later event。
82. recovery event-time ordering。
83. unrecoverable gap no COMPLETED。
84. ExecutionGateway reused。
85. ShadowGateway SHADOW-only。
86. wrong mode reject。
87. no Live fallback。
88. no private REST。
89. no order submit。
90. no cancel。
91. no private stream。
92. no credential。
93. no Live account query。
94. LIVE_TRADING_ENABLED=false compatible。
95. SHADOW_EXECUTION_V1。
96. CURRENT_CLOSED_BAR_CLOSE。
97. accepted close price。
98. MARKET_ONLY_V1。
99. FULL_FILL_V1。
100. no uncontrolled random。
101. MarketReference campaignSequence。
102. MarketReference Kline identity/revision。
103. no latest ticker。
104. BUY adverse slippage。
105. SELL adverse slippage。
106. fee fixed quote rate。
107. fee simulated。
108. total budget includes fee。
109. no budget overspend。
110. unused reservation release。
111. SELL remaining qty authoritative。
112. dust no fake Fill。
113. dust no fake close。
114. rules revision frozen。
115. LIMIT reject。
116. standard Order。
117. standard Fill。
118. no ShadowOrder table/domain。
119. no ShadowFill table/domain。
120. Order mode SHADOW。
121. Order runScope shadowRunId。
122. exchangeOrderId null。
123. Fill source SHADOW。
124. exchangeTradeId null。
125. Fill executedAt market time。
126. Fill fee facts。
127. standard Fill application。
128. Position OPEN via Fill。
129. Position CLOSED via Fill。
130. same StrategyRuntime。
131. no Shadow-specific Strategy logic。
132. StrategyContext mode SHADOW。
133. Signal State scoped。
134. Evaluation scoped。
135. Decision canonical。
136. Intent mapping canonical。
137. TradeEligibility reused。
138. Eligibility virtual Portfolio。
139. no Live readiness requirement。
140. no private account requirement。
141. capital exhausted blocks new BUY。
142. existing exits still managed。
143. ExitPolicy reused。
144. Position origin version preserved。
145. one-event barrier。
146. all members complete N before N+1。
147. business rejection not Campaign failure。
148. member system failure prevents formal completion。
149. duplicate event safe。
150. restart barrier safe。
151. no duplicate Fill after restart。
152. ObservationSetHash。
153. RunExecutionHash。
154. CampaignExecutionHash。
155. hash excludes processing timing。
156. MANUAL termination。
157. END_TIME termination。
158. end-exclusive。
159. observation-count termination。
160. STOPPING no new observation。
161. current barrier converges。
162. no force liquidation。
163. open Position valid at end。
164. final valuation last accepted close。
165. no post-campaign ticker。
166. no pending entry complete。
167. no pending exit complete。
168. frozen capital zero complete。
169. unresolved execution blocks complete。
170. initial Equity anchor。
171. one EquityPoint per accepted observation。
172. point after settlement。
173. no intrabar reconstruction。
174. final metrics only COMPLETED。
175. failed metrics diagnostic only。
176. SHADOW_METRICS_V1。
177. MetricSet immutable。
178. source RunExecutionHash。
179. finalMarketReferenceHash。
180. metricHash deterministic。
181. no current wall clock。
182. no current market price。
183. accepted count。
184. realtime count。
185. recovery count。
186. delayed count。
187. coverage conservation。
188. zero denominator undefined。
189. Return metrics canonical。
190. TotalPnL realized+unrealized。
191. Return denominator initialCapital。
192. Equity uses canonical formula。
193. open positions valued。
194. Risk metrics。
195. drawdown negative convention。
196. drawdown from full equity curve。
197. underwater duration。
198. utilization canonical。
199. Trade metrics。
200. Position-based trade count。
201. win/loss/breakeven。
202. winRate undefined zero trades。
203. GrossProfit。
204. GrossLoss positive magnitude。
205. ProfitFactor typed。
206. no NUMERIC Infinity。
207. holding event time。
208. Behavior metrics。
209. behavior from structured facts。
210. final-state metrics。
211. OPEN not incomplete。
212. DEEP_HOLD not incomplete。
213. metric decimals canonical。
214. durations integer seconds hash。
215. UNDEFINED explicit serialization。
216. POSITIVE_INFINITY explicit serialization。
217. Comparator identity frozen。
218. Comparator same Campaign。
219. Comparator same window。
220. Comparator same observationSet。
221. Comparator same metric schema。
222. Comparator same execution model。
223. Comparator same rules。
224. Comparator same initial portfolio。
225. return delta。
226. pnl delta。
227. drawdown delta fact semantics。
228. winRate delta only defined。
229. profitFactor typed delta。
230. mismatch INDETERMINATE。
231. no comparator NOT_APPLICABLE。
232. no hidden baseline。
233. no candidate ranking。
234. Sufficiency separate。
235. SUFFICIENT。
236. INSUFFICIENT。
237. INDETERMINATE。
238. minimum observations config。
239. minimum duration config。
240. minimum closed positions config。
241. minimum realtime coverage config。
242. maximum recovery coverage config。
243. delayed rate config。
244. require comparator config。
245. return threshold config。
246. drawdown threshold config。
247. profit factor config。
248. no-capital threshold config。
249. no hardcoded thresholds。
250. duration event time。
251. insufficient evidence INDETERMINATE。
252. undefined not zero。
253. infinity not large number。
254. no magic score。
255. EvaluationDefinition immutable。
256. Definition hash。
257. PASS。
258. FAIL。
259. INDETERMINATE。
260. PASS exact rule only。
261. FAIL explicit rule only。
262. INDETERMINATE integrity/insufficient。
263. checks typed。
264. reasonCodes structured。
265. EvaluationHash deterministic。
266. evaluatedAt excluded。
267. metric recalculation idempotent。
268. metric schema change new snapshot。
269. new evaluator no overwrite。
270. PromotionEvidenceSnapshot exists。
271. StrategyVersion/hash included。
272. ConfigSnapshot/hash included。
273. runtime revision included。
274. Backtest ref possible。
275. WalkForward ref possible。
276. Robustness ref possible。
277. Shadow campaign hashes included。
278. Shadow run hash included。
279. Metric hash included。
280. Evaluation hash included。
281. Comparator evidence included when available。
282. missing upstream evidence explicit。
283. no fake hash。
284. PROMOTION_EVIDENCE_V1。
285. evidenceHash canonical。
286. createdAt excluded。
287. snapshot ID excluded。
288. append-only。
289. new evidence new snapshot。
290. PASS not approvedForChampion。
291. no Champion mutation。
292. no Live enable。
293. GET side-effect free。
294. SSE at-least-once。
295. SSE resync。
296. undefined UI correct。
297. comparator UI neutral facts。
298. PASS warning。
299. observability low-cardinality。
300. no-retroactive test passes。
301. warmup test passes。
302. shared-start test passes。
303. shared-observation test passes。
304. recovery provenance test passes。
305. gap test passes。
306. duplicate test passes。
307. correction-conflict test passes。
308. gateway wrong-mode passes。
309. no-private-call passes。
310. live-isolation passes。
311. budget test passes。
312. comparator-freeze test passes。
313. one-event-barrier test passes。
314. restart-barrier test passes。
315. stop test passes。
316. no-force-liquidation passes。
317. final valuation freeze passes。
318. coverage tests pass。
319. drawdown tests pass。
320. profit-factor typed tests pass。
321. behavior source tests pass。
322. comparator mismatch tests pass。
323. sufficiency tests pass。
324. evaluation tests pass。
325. evidence immutability tests pass。
326. PASS-does-not-promote passes。
327. PostgreSQL Testcontainers pass。
328. Spring Modulith verify pass。
329. M0–M7 regression pass。
330. `./mvnw verify`实际执行。
331. docs完成。
332. AGENTS更新。
333. PROJECT_STATUS更新。
334. WORK-QUEUE更新。
335. WORK-UNIT-LOG更新。
336. Risk Register更新。
337. Known Deviations显式。
338. QSP-15K requirements登记。
339. 未运行项NOT RUN。
340. 无Q0 silent defer。
341. Completion Report完成。
342. Codex只标READY_FOR_REVIEW。
343. Codex不自行ACCEPTED。
344. 不宣称Shadow PASS等于Promotion。
345. 不宣称Shadow收益证明未来盈利。
346. 不实现Promotion approval。
347. 不实现Live。
348. 下一步只推荐M9。
```

---

# 348. Final Constraint

M8 的核心不是“多跑一遍模拟交易”，而是建立：

```text
forward-only
fair
same-market
isolated
non-live
auditable
```

的真实时间研究证据。

必须始终：

```text
Frozen members
+ Frozen execution assumptions
+ Shared initial portfolio
+ Shared accepted market event sequence
→ isolated ShadowRuns
```

所有members必须看到：

```text
same campaignSequence
same closed Kline identity
same market reference
same observation provenance
```

因此 Shadow 不允许：

```text
每个Candidate自己去查最新价
```

Recovery必须显式保留：

```text
RECOVERY_BACKFILL
```

不能为了看起来“更实时”而伪装：

```text
REALTIME
```

Warm-Up可以使用历史：

```text
Indicator / Signal baseline only
```

但正式证据必须从：

```text
effectiveStartAt
```

之后开始。

Shadow执行必须仍是：

```text
same StrategyRuntime
→ same TradingIntent
→ same TradeEligibility
→ ExecutionGateway(SHADOW)
→ standard Order / Fill
→ same Position / Portfolio / PnL
```

不能出现：

```text
ShadowStrategy
ShadowOrder
ShadowPosition
ShadowPnL
```

Campaign每个event必须有barrier：

```text
Observation N
→ all members finish N
→ only then N+1
```

否则Champion/Candidate的forward comparison没有共同时间基础。

Campaign结束：

```text
does not force liquidate
```

OPEN/DEEP_HOLD可以保留。

最终估值只能使用：

```text
last accepted closed Kline
```

不能使用Campaign结束后的未来价。

Metrics必须区分：

```text
Coverage quality
Strategy return
Risk
Trade outcomes
Behavior
Final state
```

Recovery coverage不属于收益公式。

Evidence Sufficiency必须在performance judgment前存在：

```text
漂亮收益
+
样本不足
=
INDETERMINATE
```

而不是：

```text
PASS
```

也不是：

```text
FAIL
```

Comparator必须：

```text
frozen at Campaign start
```

绝不能在evaluation时查询：

```text
current Champion
```

因为那可能已经不是当时的比较对象。

PromotionEvidenceSnapshot必须是：

```text
immutable append-only evidence package
```

它把：

```text
Strategy
Backtest
Walk-Forward
Robustness
Shadow
Comparator
Metrics
Evaluation
```

通过identity/hash串起来。

但最后必须始终：

```text
Shadow PASS
≠ Promotion Approved

PromotionEvidence exists
≠ Champion

Champion
≠ Live Enabled
```

只有当系统可以自动、重复、明确回答：

```text
为什么Shadow不能用过去一个月历史数据补跑后冒充前向证据？
为什么所有Campaign members必须看到完全相同的Kline序列？
为什么Recovery Backfill必须和Realtime区分？
为什么unresolved gap不能直接跳过去？
为什么Candidate和Comparator不能各自查询latest ticker？
为什么Shadow必须仍复用标准Order/Fill/Position/PnL？
为什么LIVE_TRADING_ENABLED=false时Shadow反而应该仍能正常运行？
为什么一个member失败会破坏Campaign正式比较完整性？
为什么Campaign结束不能强平？
为什么最终open position不能用结束后的市场价格估值？
为什么+5%收益但只有2根Kline仍应该是INDETERMINATE？
为什么没有Comparator不能写delta=0？
为什么Comparator必须冻结而不能动态跟current Champion？
为什么Infinity不能写进NUMERIC？
为什么Shadow PASS仍然不能把StrategyVersion改成CHAMPION？
为什么PromotionEvidenceSnapshot创建后必须不可修改？
```

M8 才真正形成从：

```text
Backtest
→ Experiment
→ Walk-Forward
→ Shadow
→ Promotion Evidence
```

到下一阶段 M9 Promotion Governance 的可信前向研究证据链。
