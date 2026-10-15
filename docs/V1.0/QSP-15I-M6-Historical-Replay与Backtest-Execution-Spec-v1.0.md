# QSP-15I M6 Historical Replay 与 Backtest Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M6 — Historical Replay / Backtest`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Primary Modules**: `backtest`, `market`, `strategy`, `trading`, `portfolio`  
> **Java Root Package**: `com.qsp`  
> **Primary Goal**: 建立不可变历史数据集、Replay Clock、Backtest Execution Simulator、Backtest Runner、Result Fingerprint、Metrics 与 Evaluator，使同一 Strategy Runtime / Trading Core / Portfolio Core 可以在历史时间中确定性重放并形成可审计研究事实  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05E-Paper-Execution-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-06B-Backtest-Execution-Simulator-v1.0.md`
> - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
> - `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md`
> - `QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md`
> - `QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md`
> **Entry Condition**: M5 已 `ACCEPTED`；同一 Strategy Runtime、ExecutionGateway abstraction、Portfolio/Position/PnL Core 与 Paper E2E 已可验证  
> **Important**: M6 只建立 Historical Replay / Backtest。不得在本 Milestone 中实现 Experiment parameter search、Walk-Forward、Shadow、Promotion、AI mutation 或 Live Exchange execution。  
> **Hard Safety Condition**: Backtest 永远不能调用 Binance private trading API、不能读 Live Account、不能修改 Live Portfolio/Position/Signal State、不能产生真实 Order side effect。

---

# 1. Objective

M6 的目标不是：

```text
SELECT historical_kline
→ for-loop
→ if strategy says buy
→ calculate final profit
```

而是建立正式研究链：

```text
HistoricalDatasetRevision
→ Frozen BacktestRunDefinition
→ ReplayQspClock
→ Warm-Up
→ Sequential Closed-Kline Replay
→ same Indicator Engine
→ same Signal Engine
→ same StrategyRuntime
→ same TradingIntent / TradeEligibility
→ same ExecutionGateway abstraction
→ BacktestExecutionGateway
→ standard Order / Fill
→ same Position / Portfolio / PnL
→ Equity Curve
→ ResultFingerprint
→ MetricSnapshot
→ Evaluator
```

一个可信 Backtest 必须能够回答：

```text
到底用了哪一份历史数据？
数据有没有 Gap/duplicate？
历史数据后来修正了吗？
使用哪个 StrategyVersion？
使用哪个 ConfigSnapshot？
使用哪个 RuntimeRevision？
Warm-up 从哪里开始？
正式 evaluation 从哪里开始？
每个事件当时策略能看到什么？
Replay 时间怎么推进？
Fill 用哪种模拟规则？
Fee/Slippage 用什么版本？
SymbolTradingRules 是哪一版？
初始资金是多少？
同一 Kline 内多个 SELL/BUY 的顺序是什么？
Run 是否完整？
Run 结束还有没有 Open Position？
相同输入重跑是否得到相同 business trace？
Metrics 用哪个 definition version？
Evaluator 的 PASS 到底表示什么？
```

---

# 2. Fundamental Separation

必须永久成立：

```text
HistoricalDataset
≠ DatasetRevision

DatasetRevision
≠ Live Market Table Query

Dataset READY
≠ Strategy Ready

Warm-Up
≠ Evaluation

Warm-Up Signal Edge
≠ Trading Trigger

ReplayClock
≠ Wall Clock

Event Time
≠ Processing Wall Clock

Backtest Market Feed
≠ Live Market Feed

BacktestExecutionGateway
≠ BacktestStrategy

BacktestExecutionGateway
≠ PnL Calculator

Backtest Run
≠ Paper Session

Backtest Run
≠ Experiment

Backtest Run
≠ Walk-Forward Window

BacktestRunDefinition
≠ BacktestRun Lifecycle

DefinitionHash
≠ ResultFingerprint

ResultFingerprint
≠ MetricHash

MetricSnapshot
≠ EvaluationResult

Metric PASS
≠ Promotion Approval

Evaluation PASS
≠ Champion

Same Final Equity
≠ Same Trading Path

Same StrategyVersion
≠ Same Run

Same Dataset Logical ID
≠ Same Dataset Revision

Same Dataset Revision
+ Different RuntimeRevision
≠ Exact Reproduction

Backtest Determinism
≠ UUID Equality

FAILED Run
≠ Partial Success

CANCELLED Run
≠ Completed Research Result

COMPLETED Run
≠ Metrics Completed

Open Position At End
≠ Force Liquidation

NO_CAPITAL
≠ Run Failure

Trade Count
≠ Fill Count

Undefined Metric
≠ Zero

Comparison
≠ Ranking

Backtest
≠ Proof Of Future Profitability
```

---

# 3. Replayability Contract

一个正式可复现 Backtest 至少由：

```text
StrategyVersion
StrategyConfigSnapshot
RuntimeCodeRevision
HistoricalDatasetRevision
Evaluation Range
Warm-Up Range
InitialPortfolioDefinition
BacktestExecutionModelSnapshot
SymbolTradingRulesRevision
ClockModel
SignalInitializationPolicy
RandomSeed
RunnerSemanticsVersion
```

共同确定。

固定：

```text
same frozen definition
+ same runtime revision
+ same simulator semantics
→ same normalized business trace
→ same resultFingerprint
```

并且：

```text
same completed run facts
+ same metricDefinitionVersion
→ same metric values
→ same metricHash
```

以及：

```text
same MetricSnapshot
+ same EvaluatorDefinition
→ same EvaluationResult
→ same evaluationHash
```

---

# 4. M6 Scope

M6 实现：

```text
HistoricalDataset
DatasetRevision
dataset manifest
dataset content snapshot/reference
dataset build
dataset validation
gap/duplicate detection
data/manifest hash
dataset immutable freeze
dataset reader

ReplayQspClock
replay event-time semantics
warm-up range
evaluation range
signal baseline policy
no-look-ahead boundary

BacktestExecutionModelSnapshot
BacktestExecutionGateway
SAME_EVENT_CLOSE timing
CURRENT_CLOSED_KLINE_CLOSE price
FULL_FILL V1
fixed fee
fixed slippage
SymbolTradingRulesSnapshot/revision
deterministic fill identity
standard Order/Fill integration

BacktestRunDefinition
BacktestRun lifecycle
preflight
run-local isolation
sequential runner
stable decision/action ordering
SELL-before-BUY V1 semantics
progress
cancellation
failure
finalization
rerun
normalized trace
ResultFingerprint
comparison diagnostics

EquityPoint
BacktestMetricSnapshot
MetricDefinitionVersion
BacktestMetricCalculator
drawdown
trade statistics
capital/no-capital metrics
fee metrics
EvaluatorDefinition
BacktestEvaluator
PASS/FAIL/INDETERMINATE
ComparisonCompatibility
report/read APIs

persistence
events
observability
tests
```

---

# 5. M6 Non-Goals

明确不实现：

```text
ParameterSpace
Experiment
Candidate search
automatic parameter tuning
candidate ranking workflow
Walk-Forward
IS/OOS orchestration
Shadow
Promotion Gate
Champion selection
AI research
statistical significance
Monte Carlo
mandatory Sharpe
mandatory Sortino
benchmark alpha/beta
order book reconstruction
market impact
latency distribution
probabilistic execution
real Exchange API
```

---

# 6. M6 Work Units

正式：

```text
M6-W01 Historical Dataset Domain
M6-W02 Dataset Build / Validation / Freeze
M6-W03 Replay Clock / Warm-Up / No-Look-Ahead
M6-W04 Backtest Execution Model
M6-W05 BacktestExecutionGateway
M6-W06 BacktestRun Definition / Lifecycle / Preflight
M6-W07 Sequential Runner / Stable Event Semantics
M6-W08 Finalization / Trace / Result Fingerprint
M6-W09 Equity Curve / Backtest Metrics
M6-W10 Evaluator / Comparison / Report
M6-W11 Determinism / Isolation / Failure Verification
M6-EXIT-B01 Milestone Exit Review
```

---

# 7. Recommended Batch Plan

```text
M6-W01-B01 HistoricalDataset / DatasetRevision
M6-W01-B02 Manifest / Identity / Read Contracts

M6-W02-B01 Dataset Builder / Canonicalization
M6-W02-B02 Quality / Gap / Duplicate / Hash / Freeze
M6-W02-B03 Dataset Persistence / Stable Reader

M6-W03-B01 ReplayQspClock
M6-W03-B02 Warm-Up / Signal Baseline
M6-W03-B03 No-Look-Ahead Guards

M6-W04-B01 Backtest Execution Model Snapshot
M6-W04-B02 Rules Snapshot / Fee / Slippage / Fill Policy

M6-W05-B01 BacktestExecutionGateway
M6-W05-B02 Idempotent Order / Fill Integration

M6-W06-B01 RunDefinition / Hash / Persistence
M6-W06-B02 Lifecycle / Preflight / Run Scope

M6-W07-B01 Warm-Up Runner
M6-W07-B02 Evaluation Pipeline
M6-W07-B03 Stable SELL→BUY Ordering / Progress / Cancel

M6-W08-B01 Completion / Open Position Final Valuation
M6-W08-B02 Normalized Trace / ResultFingerprint / Rerun Compare

M6-W09-B01 EquityPoint Capture
M6-W09-B02 Metrics Core
M6-W09-B03 Drawdown / Capital / No-Capital / Trade Stats

M6-W10-B01 EvaluatorDefinition / Evaluator
M6-W10-B02 ComparisonCompatibility / Report Queries

M6-W11-B01 Golden Determinism
M6-W11-B02 Parallel Run Isolation / Failure Matrix

M6-EXIT-B01
```

---

# 8. Risk Classification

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
W11 = R3
EXIT = R2
```

原因：

```text
Backtest correctness errors
不会立刻造成 Exchange money loss
但会系统性污染 Research / Experiment / Walk-Forward / Promotion Evidence
```

---

# 9. Package Shape

建议：

```text
com.qsp.backtest/
├── api/
│   ├── HistoricalDatasetQueryService.java
│   ├── BacktestRunQueryService.java
│   ├── BacktestMetricQueryService.java
│   └── ...
├── application/
│   ├── HistoricalDatasetBuilder.java
│   ├── BacktestRunService.java
│   ├── BacktestRunner.java
│   ├── BacktestFinalizer.java
│   ├── BacktestMetricCalculator.java
│   ├── BacktestEvaluator.java
│   └── ...
├── domain/
│   ├── dataset/
│   ├── replay/
│   ├── execution/
│   ├── run/
│   ├── trace/
│   ├── metric/
│   └── evaluation/
└── internal/
    ├── persistence/
    └── web/
```

BacktestExecutionGateway可以放：

```text
trading.internal.backtest
```

如果统一Gateway adapter都归Trading internal。

关键不是目录名称，而是：

```text
Backtest不能复制Strategy/Portfolio/Trading domain
```

---

# 10. M6-W01-B01 — HistoricalDataset / DatasetRevision

## Goal

建立不可变、可引用、可复现的历史市场输入。

---

# 11. HistoricalDataset

表示：

```text
逻辑历史数据集合
```

至少：

```text
datasetId
name
description
source
symbol
interval
startTime
endTime
status
currentRevisionId
createdAt
createdBy
```

---

# 12. DatasetRevision

实际可执行输入：

```text
datasetRevisionId
datasetId
revision
symbol
interval
startTime
endTime
warmupStartTime
recordCount
firstOpenTime
lastOpenTime
dataHash
manifestHash
qualityStatus
sourceRevision
createdAt
immutable
```

---

# 13. Backtest Must Reference Revision

正式：

```text
BacktestRunDefinition.datasetRevisionId
```

而不是只保存：

```text
datasetId
```

---

# 14. Dataset Status

canonical：

```text
DRAFT
VALIDATING
READY
INVALID
ARCHIVED
```

只有：

```text
READY
```

的 revision 可正式Backtest。

---

# 15. Logical Dataset vs Revision

历史数据被：

```text
gap repaired
corrected
reimported
source changed
```

时：

```text
Revision 1 remains immutable
Revision 2 is new revision
```

旧Run永远继续指向Revision 1。

---

# 16. Dataset Source

V1可支持：

```text
QSP_MARKET_STORE
BINANCE_REST
IMPORTED
```

但 freeze前全部转换为：

```text
QSP HistoricalKline / MarketKline semantics
```

---

# 17. No Binance DTO

Backtest不得依赖：

```text
BinanceKlineDto
```

---

# 18. HistoricalKline

至少：

```text
symbol
interval
openTime
closeTime
openPrice
highPrice
lowPrice
closePrice
baseVolume
quoteVolume
tradeCount
takerBuyBaseVolume
takerBuyQuoteVolume
source
sourceRevision/reference
```

并且：

```text
CLOSED only
```

---

# 19. Dataset Identity

逻辑Dataset identity不能只靠：

```text
name
```

Revision identity：

```text
UUID + dataHash + manifestHash
```

---

# 20. Range

明确：

```text
warmupStartTime
evaluationStartTime
evaluationEndTime
```

Dataset可以覆盖更广。

RunDefinition指定正式使用范围。

---

# 21. Evaluation Range

V1沿06A/06C：

```text
evaluationStartTime inclusive
evaluationEndTime inclusive
```

Internal reader API可以使用更安全：

```text
[fromInclusive, toExclusive)
```

但必须集中转换，不允许边界语义散乱。

---

# 22. Closed Data Only

正式Run：

```text
historical OPEN candle
→ invalid
```

---

# 23. M6-W01-B02 — Manifest

`HistoricalDatasetManifest` 至少：

```text
datasetRevisionId
symbol
interval
warmupStartTime
evaluationCoverageStart
coverageEnd
recordCount
firstOpenTime
lastOpenTime
dataHash
manifestHash
qualityStatus
source
sourceRevision
schemaVersion
createdAt
```

---

# 24. Manifest Is Immutable

---

# 25. Dataset Reader

Public contract例如：

```java
HistoricalDatasetManifest manifest(UUID datasetRevisionId);

HistoricalKlinePage read(
    UUID datasetRevisionId,
    Instant fromInclusive,
    Instant toExclusive,
    DatasetCursor cursor,
    int limit
);
```

避免把：

```text
Java Stream tied to transaction
```

泄漏出去。

---

# 26. Stable Order

唯一：

```text
openTime ASC
```

单symbol/interval V1。

---

# 27. Bounded Read

禁止：

```text
load entire multi-year dataset into List
```

---

# 28. Stable Re-read

同 revision：

```text
same query
→ same business sequence
```

---

# 29. M6-W02-B01 — Dataset Builder

## Goal

把来源数据转为可冻结研究输入。

---

# 30. Builder Flow

```text
source selection
→ load CLOSED records
→ normalize
→ canonical sort
→ validate
→ duplicate detect
→ gap detect
→ range verify
→ calculate dataHash
→ build manifest
→ calculate manifestHash
→ persist immutable revision
→ READY
```

---

# 31. No Dynamic Query Dataset

正式Run不能保存：

```text
SELECT * FROM market_kline WHERE ...
```

作为Dataset identity。

必须：

```text
freeze exact revision contents/reference
```

---

# 32. Snapshot Strategy

可用两种实现之一：

```text
A. copy canonical historical rows into dataset_revision_kline
B. immutable membership mapping referencing immutable CLOSED market facts
```

但必须证明：

```text
future market repair/new data
→ old DatasetRevision sequence unchanged
```

---

# 33. Preferred V1

如果Market CLOSED row未来存在repair治理可能：

推荐：

```text
dataset_revision_kline
```

保存：

```text
canonical frozen fact fields
```

或：

```text
content hash + immutable fact version ref
```

不能只引用可变row无version。

---

# 34. Dataset Build Is Not Trading Recovery

Dataset Builder可以从Market store选择历史。

不得：

```text
trigger production Market recovery
```

作为普通Build副作用。

如果source数据不足：

```text
build fails / invalid
```

---

# 35. Source REST Import

如果显式选择：

```text
BINANCE_REST
```

可以执行受控historical data import。

但必须：

```text
bounded
auditable
normalized
```

不污染Live market event chain。

---

# 36. M6-W02-B02 — Quality Validation

至少验证：

```text
closed only
symbol consistent
interval consistent
openTime ascending
natural key unique
time aligned
openTime < closeTime
OHLC valid
volume valid
no gap
no duplicate
range coverage
warmup coverage
```

---

# 37. Dataset Quality

至少：

```text
UNKNOWN
VALIDATING
HEALTHY
GAP_DETECTED
DUPLICATE_DETECTED
INVALID_PRICE
INVALID_TIME
INCONSISTENT
```

---

# 38. Gap Policy

正式 V1：

```text
FAIL_ON_GAP
```

发现gap：

```text
Revision not READY
```

---

# 39. No Synthetic Gap Fill

禁止：

```text
forward-fill candle
zero-volume candle
interpolation
```

---

# 40. Duplicate Policy

同：

```text
symbol + interval + openTime
```

两条：

```text
Revision INVALID
```

除非Build前按正式source reconciliation得到唯一canonical record。

---

# 41. Warm-Up Coverage

Run需要：

```text
effectiveWarmupStartTime
```

Dataset必须覆盖。

---

# 42. Indicator Requirement

Preflight最终还要验证：

```text
warm-up sufficient for Strategy indicator requirements
```

不是只看时间范围。

---

# 43. Data Hash

对 ordered canonical data：

```text
SHA-256
```

---

# 44. Canonical Data Record

Hash必须排除：

```text
DB row UUID
createdAt
processing timestamps
```

并包含真正market facts：

```text
symbol
interval
openTime
closeTime
OHLC
volumes
tradeCount
taker buy data
source revision semantics
```

---

# 45. BigDecimal Canonicalization

例如：

```text
1.0
1.00
```

相同数值语义是否同hash必须固定。

推荐 canonical plain numeric form。

---

# 46. Manifest Hash

覆盖：

```text
schemaVersion
dataset identity
range
recordCount
dataHash
quality result
sourceRevision
```

---

# 47. Hash Change

任何实际数据内容变化：

```text
dataHash changes
```

---

# 48. Metadata Change

影响运行解释的manifest字段：

```text
manifestHash changes
```

---

# 49. READY Freeze

进入 READY 后：

```text
revision immutable
```

---

# 50. No Edit READY Revision

任何修改：

```text
new revision
```

---

# 51. M6-W02-B03 — Persistence

建议：

```text
historical_dataset
historical_dataset_revision
historical_dataset_kline
```

若采用membership/reference设计：

字段按正式设计调整。

---

# 52. Natural Constraint

dataset kline：

```text
UNIQUE(dataset_revision_id, open_time)
```

单symbol/interval V1。

---

# 53. Index

至少：

```text
(dataset_revision_id, open_time)
(dataset_id, revision)
```

---

# 54. Time

```text
TIMESTAMPTZ
```

---

# 55. Financial

```text
NUMERIC
```

---

# 56. Stable Pagination

cursor至少：

```text
openTime
+ stable tie breaker
```

---

# 57. Dataset Tests

至少：

```text
valid revision
gap
duplicate
invalid OHLC
invalid volume
wrong symbol
wrong interval
range missing
warmup missing
hash deterministic
BigDecimal canonical hash
future repair does not mutate old revision
stable page read
```

---

# 58. M6-W03-B01 — ReplayQspClock

## Goal

Backtest业务时间完全脱离机器wall clock。

---

# 59. Contract

已有：

```text
QspClock
```

实现：

```text
ReplayQspClock
```

---

# 60. API

概念：

```java
Instant now();
void advanceTo(Instant eventTime);
```

`advanceTo`只允许Runner调用。

---

# 61. Event Time

每个Closed Kline：

```text
ReplayClock.currentTime = kline.closeTime
```

然后处理该Kline。

---

# 62. Correct Order

```text
advance to N.closeTime
→ process N
```

绝不能：

```text
advance to N+1.closeTime
→ process N
```

---

# 63. Monotonic

```text
newTime >= currentTime
```

严格不能backward。

---

# 64. Same Time

如果未来多个事件同time：

需要 stable event sequence。

V1单Kline序列无歧义。

---

# 65. No Wall Clock

Backtest业务路径不得使用：

```java
Instant.now()
System.currentTimeMillis()
LocalDateTime.now()
```

影响：

```text
Indicator
Signal
Runtime
Exit
Eligibility
Execution
PnL
Metrics event time
```

---

# 66. Processing Metadata

DB：

```text
createdAt/calculatedAt
```

可以使用system QspClock或正常processing clock。

但不得进入：

```text
business result
definition hash
result fingerprint
metric hash
```

---

# 67. One Clock Per Run

---

# 68. Runs Can Parallel

不同Run各自：

```text
ReplayQspClock
```

互不干扰。

---

# 69. Single Run Sequential

V1：

```text
one logical replay thread
```

不在单run内并行Kline。

---

# 70. M6-W03-B02 — Warm-Up

## Goal

为Indicators和Signal baseline提供历史，但不隐藏交易。

---

# 71. Warm-Up Range

```text
effectiveWarmupStartTime
→ evaluationStartTime exclusive
```

---

# 72. Warm-Up Pipeline

每条：

```text
ReplayClock.advanceTo(closeTime)
→ MarketSnapshot
→ IndicatorEngine
→ SignalEngine
→ update run-scoped Signal State
```

---

# 73. Warm-Up Must Not

禁止：

```text
TradingIntent
Order
Fill
Position
Trade
performance metric
```

---

# 74. Strategy Runtime During Warm-Up

V1：

```text
do not invoke trading-producing StrategyRuntime
```

可以做readiness diagnostics，但不产生Decision audit污染。

---

# 75. Baseline Policy

V1默认：

```text
WARMUP_ESTABLISHES_BASELINE
```

---

# 76. First Evaluation Signal

使用Warm-Up末尾：

```text
previous Signal state
```

判断Edge。

---

# 77. Why

避免：

```text
evaluation first bar GREEN
→ false BUY_TRIGGER
```

---

# 78. Alternative

未来可支持：

```text
RESET_AT_EVALUATION_START
```

但必须成为：

```text
RunDefinition field
```

不能临时开关。

---

# 79. M6-W03-B03 — No Look-Ahead

必须通过架构和测试证明。

---

# 80. Strategy Visible Market

处理Kline N时：

只允许：

```text
Klines <= N
```

---

# 81. Indicator History

最高：

```text
N
```

---

# 82. Execution Reference

V1 same-event model：

```text
N close
```

---

# 83. Future Data Ban

禁止使用：

```text
N+1 open
N+1 high
N+1 low
N+1 close
```

影响N决策或N执行。

---

# 84. Reader Guard

Backtest context builder应以：

```text
asOf
```

限制数据。

不能给Runtime整个Dataset reader。

---

# 85. No Future Portfolio Facts

同理：

```text
future Fill / Position outcome
```

不能提前可见。

---

# 86. No Future Metric Feedback

Metrics永远post-run。

不能：

```text
current max drawdown
→ Strategy decision
```

除非未来Strategy显式有同一时点风险input；V1不做。

---

# 87. No-Look-Ahead Test

改变全部N+1之后数据：

```text
N Decision
N Fill
N Position state
```

必须不变。

---

# 88. M6-W04-B01 — Backtest Execution Model

## Goal

显式冻结模拟execution assumptions。

---

# 89. Snapshot

至少：

```text
backtestExecutionModelSnapshotId
modelVersion
marketOrderTimingPolicy
marketOrderPricePolicy
fillPolicy
feeRate
feeModelVersion
slippageRate
slippageModelVersion
exchangeRulePolicy
symbolTradingRulesRevision
randomSeed nullable
configHash
createdAt
```

---

# 90. V1 Canonical Model

```text
MarketOrderTimingPolicy = SAME_EVENT_CLOSE
MarketOrderPricePolicy = CURRENT_CLOSED_KLINE_CLOSE
FillPolicy = FULL_FILL
FeeModel = FIXED_RATE
SlippageModel = FIXED_RATE
Randomness = NONE
```

---

# 91. SAME_EVENT_CLOSE

Decision on Kline N：

```text
referencePrice = N.close
Fill executed in same replay event
```

---

# 92. This Is Assumption

必须文档说明它忽略：

```text
latency
spread
market impact
next-tick movement
queue position
```

---

# 93. Different Model

未来：

```text
NEXT_BAR_OPEN
ORDER_BOOK
```

必须新：

```text
modelVersion / snapshot
```

---

# 94. Full Fill

V1 accepted Market Order：

```text
one Fill
```

---

# 95. Unsupported Limit

如果LIMIT完整模拟未实现：

```text
reject explicitly
```

不能用Market逻辑假装。

---

# 96. Fee

与Paper同样可使用：

```text
FixedRate
```

但Backtest snapshot独立。

---

# 97. Slippage

BUY：

```text
reference × (1 + slippageRate)
```

SELL：

```text
reference × (1 - slippageRate)
```

---

# 98. BUY Budget

沿M5/M4：

```text
requestedQuoteAmount
=
total quote budget including fee
```

---

# 99. Rules Snapshot

必须固定：

```text
SymbolTradingRulesRevision
```

Run不能重跑时偷偷读“当前Live rules”。

---

# 100. Rule Drift

旧Run解释使用：

```text
frozen rules
```

---

# 101. Random Seed

字段存在。

V1可：

```text
null
```

因为无random。

---

# 102. Config Hash

canonical SHA-256。

---

# 103. M6-W04-B02 — Simulator Calculators

纯：

```text
BacktestFillPriceCalculator
BacktestFeeCalculator
BacktestQuantityCalculator
```

---

# 104. No I/O

---

# 105. No Wall Clock

---

# 106. No Random V1

---

# 107. BigDecimal

---

# 108. M6-W05-B01 — BacktestExecutionGateway

实现：

```text
ExecutionGateway
```

仅：

```text
ExecutionMode.BACKTEST
```

---

# 109. No Strategy Duplication

禁止：

```text
BacktestStrategy
BacktestSignal
BacktestProfitCalculator
```

---

# 110. No Portfolio Mutation Directly

Gateway产生：

```text
execution observation / standard Fill facts
```

然后走M4 standard path。

---

# 111. Fill Source

```text
BACKTEST_SIMULATOR
```

---

# 112. Fill ExecutedAt

```text
ReplayQspClock.now()
```

在V1就是：

```text
current Kline closeTime
```

---

# 113. Fill Identity

逻辑key：

```text
backtestRunId
+ order business key
+ fillSequence
```

V1：

```text
fillSequence = 1
```

---

# 114. Stable Result

固定：

```text
ExecutionRequest
MarketReference
ExecutionModelSnapshot
RulesSnapshot
```

得到固定：

```text
price
quantity
quote
fee
executedAt
```

---

# 115. IDs

random UUID可作为DB ID。

不进入economic determinism compare。

---

# 116. No UNKNOWN Normally

Backtest无external may-have-sent。

默认不产生：

```text
UNKNOWN
```

但M4 order model保留。

---

# 117. Crash Retry

通过：

```text
stable business keys
```

不重复Fill。

---

# 118. M6-W05-B02 — Standard Core Integration

正式：

```text
Backtest Gateway
→ standard Order/Fill
→ standard Position
→ standard Portfolio
→ standard PnL
```

---

# 119. No Backtest PnL

---

# 120. No Backtest Position

---

# 121. No Backtest Capital Logic

---

# 122. Run Isolation

所有financial records必须可追踪：

```text
backtestRunId / runScope
```

---

# 123. Virtual Portfolio

每Run唯一：

```text
ExecutionMode.BACKTEST
runScope=backtestRunId
```

---

# 124. Initial Capital

配置化。

V1 flat：

```text
available = initialCapital
frozen = 0
positionCapital = 0
realizedPnL = 0
```

---

# 125. M6-W06-B01 — BacktestRunDefinition

## Goal

冻结所有影响结果的输入。

---

# 126. Definition

至少：

```text
definitionId
strategyVersionId
strategyConfigSnapshotId
runtimeCodeRevision
datasetRevisionId
symbol
interval
evaluationStartTime
evaluationEndTime
effectiveWarmupStartTime
initialPortfolioDefinition
executionModelSnapshotId
symbolTradingRulesRevision
clockModel
signalInitializationPolicy
randomSeed
runnerSemanticsVersion
definitionHash
schemaVersion
createdAt
```

---

# 127. Immutable

创建后不可修改。

---

# 128. Any Input Change

```text
new definition
→ new run
```

---

# 129. Runtime Revision

必须精确：

```text
source/build revision
```

不能只：

```text
applicationVersion=1.0
```

---

# 130. Definition Hash

覆盖至少：

```text
StrategyVersion
ConfigSnapshot hash
RuntimeCodeRevision
DatasetRevision data/manifest hash
evaluation range
warmup
initial portfolio
execution model hash
rules revision
clock model
signal initialization
random seed
runner semantics version
```

---

# 131. Same Definition

Exact rerun：

```text
same definitionHash
```

---

# 132. M6-W06-B02 — BacktestRun Lifecycle

`BacktestRun`至少：

```text
backtestRunId
definitionId
status
progress
startedAt
completedAt
failedAt
cancelledAt
failureCode
failureMessage
failureStage
failureEventTime
resultFingerprint
fingerprintSchemaVersion
rowVersion
createdAt
updatedAt
```

---

# 133. Status

正式：

```text
CREATED
VALIDATING
READY
RUNNING
COMPLETED
FAILED
CANCELLED
```

---

# 134. State Graph

```text
CREATED
→ VALIDATING
   ├→ FAILED
   ↓
READY
→ RUNNING
   ├→ FAILED
   ├→ CANCELLED
   ↓
COMPLETED
```

---

# 135. Terminal

```text
COMPLETED
FAILED
CANCELLED
```

不能回RUNNING。

---

# 136. No Resume Terminal Run

重跑：

```text
new BacktestRun
```

---

# 137. M6 Preflight

在第一个Replay event之前验证：

```text
definition hash
StrategyVersion exists/frozen
ConfigSnapshot matches
RuntimeRevision known
DatasetRevision READY
dataset hash/manifest hash match
symbol/interval match
evaluation range within dataset
warm-up sufficient
Indicator requirements satisfiable
ExecutionModel valid
RulesRevision resolvable
initial capital > 0
mode BACKTEST
runScope unique
no Live resources
```

---

# 138. DRAFT Strategy

默认：

```text
formal Backtest requires frozen version
```

可支持CANDIDATE/SHADOW/CHAMPION/RETIRED history研究，只要definition可解析。

---

# 139. Run Isolation

每Run独立：

```text
ReplayClock
Signal State
Portfolio
Positions
Orders
Fills
Intents
ExecutionRequests
Equity curve
```

---

# 140. Safe Shared

可共享immutable：

```text
StrategyVersion
ConfigSnapshot
DatasetRevision
ExecutionModelSnapshot
RulesSnapshot
```

---

# 141. Single Runner

一个runId：

```text
at most one active Runner
```

通过：

```text
claim/lease/DB state
```

在单实例V1简单实现。

不要Redis lock。

---

# 142. M6-W07-B01 — Initialization

顺序：

```text
load frozen definition
→ validate hashes
→ create ReplayClock
→ create BACKTEST Portfolio
→ initialize run-scoped Signal State
→ bind Execution Gateway
→ transition RUNNING
→ warm-up
```

---

# 143. Warm-Up Completion

完成后：

```text
no TradingIntent
no Order
no Fill
no Position
```

V1 flat portfolio仍应保持。

---

# 144. M6-W07-B02 — Canonical Evaluation Pipeline

每根 evaluation Closed Kline：

```text
1. read next HistoricalKline
2. verify chronological order
3. ReplayClock.advanceTo(kline.closeTime)
4. update run-local MarketSnapshot
5. calculate Indicators
6. calculate SignalSnapshot
7. detect SignalEdge
8. build immutable StrategyContext
9. StrategyRuntime.evaluate
10. validate immutable result
11. persist StrategyEvaluation + Decisions
12. collect executable SELL Decisions
13. collect optional BUY Decision
14. process SELLs in stable order
15. per action: TradingIntent
16. TradeEligibility authoritative recheck
17. admission / Position transition
18. ExecutionRequest
19. BacktestExecutionGateway
20. Order / Fill persistence
21. Position / Portfolio / PnL settlement
22. process BUY after SELLs
23. end-of-event valuation
24. persist EquityPoint
25. persist progress
26. next Kline
```

---

# 145. Critical Semantics

```text
Runtime evaluates all positions once
→ immutable result
→ execution afterwards
```

不能：

```text
SELL A
→ mutate portfolio
→ rerun Runtime for B
```

同一Kline内Runtime不二次评估。

---

# 146. Kline N Completion

必须：

```text
all N actions + settlements complete
```

然后才：

```text
N+1 evaluation
```

---

# 147. No Deferred Old Intent

禁止：

```text
N Decision
→ execute during N+1 after N+1 Strategy evaluated
```

V1 SAME_EVENT_CLOSE不允许。

---

# 148. M6-W07-B03 — Decision Ordering

V1：

```text
SELL
→ BUY
→ non-execution decision audit
```

---

# 149. Multi SELL

稳定排序：

```text
positionId / deterministic business key ASC
```

不依赖：

```text
HashMap
createdAt
UUID generation order if UUID random and semantically arbitrary
```

若positionId随机UUID会影响经济capital availability顺序，最好使用：

```text
stable position logical key / opened event sequence
```

作为排序key。

必须正式固定。

---

# 150. Recommended Position Action Key

例如：

```text
positionEntrySequence
```

或：

```text
origin evaluation sequence + position ordinal
```

如果M4已有稳定logical key则复用。

---

# 151. Why Stable SELL Order

多个SELL经济结果可能因：

```text
rounding / capital / state
```

产生后续影响。

必须可重复。

---

# 152. Same-Bar Released Capital

正式：

```text
SELL settlement releases capital
→ subsequent BUY eligibility may use it
```

---

# 153. BUY Limit

V1：

```text
max one BUY candidate per evaluation
```

Runner验证。

---

# 154. Business Block

例如：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
PROFIT_NOT_ELIGIBLE
```

不是Run failure。

---

# 155. Continue

业务拒绝后：

```text
persist outcome
→ next action/event
```

---

# 156. Failure

以下：

```text
dataset hash mismatch
out-of-order event
clock backward
broken invariant
conflicting duplicate Fill
cross-run contamination
unsupported frozen model
unexpected exception
```

→ `FAILED`

---

# 157. Progress

至少：

```text
warmupProcessed
warmupTotal
evaluationProcessed
evaluationTotal
currentOpenTime
currentReplayTime
percentage
updatedAt
```

---

# 158. Progress Is Operational

不进入：

```text
DefinitionHash
ResultFingerprint
Strategy input
```

---

# 159. Cancellation

在安全边界：

```text
between Kline events
```

检查。

---

# 160. No Mid-Execution Cancel

不能停在：

```text
Order persisted
but Fill not applied
```

---

# 161. CANCELLED

可保留partial audit。

不得生成正式：

```text
MetricSnapshot
EvaluationResult
```

---

# 162. M6-W08-B01 — Finalization

## Goal

确保COMPLETED真的是完整结果。

---

# 163. Completion Preconditions

必须：

```text
all evaluation Klines processed
no unresolved intent
no unresolved execution unit
no unresolved Fill application
no dangling reservation
Portfolio invariants pass
final valuation exists
normalized trace closed
result fingerprint generated
```

---

# 164. Open Positions At End

V1：

```text
do not force close
```

---

# 165. End Valuation

使用：

```text
last evaluation Closed Kline close
```

和M4 authoritative valuation。

---

# 166. Open Position Trade Count

未closed：

```text
not completed Trade
```

但：

```text
unrealized PnL
openPositionCount
```

进入结果。

---

# 167. No Pending Order

V1 FULL_FILL/SAME_EVENT_CLOSE：

正常COMPLETED不应有：

```text
SUBMITTED
PARTIALLY_FILLED
UNKNOWN
```

---

# 168. Completion Summary

至少：

```text
eventsProcessed
warmupBars
evaluationBars
orders
fills
closedTrades
openPositions
endingAvailable
endingPositionCapital
endingRealizedPnL
endingUnrealizedPnL
endingEquity
```

summary是derived。

---

# 169. Atomic Completion

```text
completion summary
+ resultFingerprint
+ status COMPLETED
```

短事务原子落库。

---

# 170. M6-W08-B02 — Normalized Trace

## Goal

比较业务路径，而不是随机数据库ID。

---

# 171. Trace Includes

ordered records，例如：

```text
EVENT_START
SIGNAL
DECISION
INTENT_OUTCOME
ORDER
FILL
POSITION_TRANSITION
TRADE_SETTLEMENT
PORTFOLIO_SNAPSHOT
EVENT_END
```

不必全部单独持久表，可从audit facts normalize。

---

# 172. Trace Excludes

```text
random UUID
processing createdAt
DB surrogate sequence
thread name
localized message
```

---

# 173. Trace Includes Event Time

```text
kline openTime
kline closeTime
replayTime
```

---

# 174. Trace Uses ReasonCode

不使用本地化message。

---

# 175. Decimal Canonicalization

所有BigDecimal canonical。

---

# 176. Collection Ordering

显式排序。

---

# 177. ResultFingerprint

```text
canonical normalized ordered trace
→ SHA-256
```

---

# 178. Fingerprint Not Final Equity Only

---

# 179. Fingerprint Version

保存：

```text
fingerprintSchemaVersion
```

---

# 180. Incremental Hash

可逐record更新：

```text
MessageDigest
```

避免巨型字符串。

---

# 181. Exact Rerun

同Definition：

```text
new runId
same definitionHash
```

---

# 182. Exact Reproduction Guard

如果当前：

```text
runtimeCodeRevision
```

与definition要求不同：

不得称：

```text
exact rerun
```

除非能运行保留的相同artifact/runtime。

---

# 183. Run Comparison

至少：

```text
definitionHash equal?
datasetRevision equal?
runtimeRevision equal?
resultFingerprint equal?
first divergence?
```

---

# 184. First Divergence

dev/test可展示第一个不同 normalized record。

---

# 185. M6-W09-B01 — EquityPoint

## Goal

用每个Evaluation event后的完整Equity捕获浮盈浮亏路径。

---

# 186. Initial Point

evaluation开始前：

```text
eventSequence=0
equity=StartingEquity
```

---

# 187. Event Point

每个evaluation Kline完成：

```text
all decisions
all executions
all settlements
final current valuation
```

后记录。

---

# 188. EquityPoint

至少：

```text
backtestRunId
eventSequence
asOf
availableCapital
frozenCapital
positionCapital
realizedPnL
unrealizedPnL
equity
capitalUtilization
noCapital
createdAt
```

---

# 189. No Trade-Only Curve

必须：

```text
per evaluation Kline
```

否则隐藏open-position drawdown。

---

# 190. Equity Authority

复用：

```text
Portfolio Snapshot
```

不另算。

---

# 191. No-Capital

正式不是：

```text
available == 0
```

而是：

```text
availableCapital
<
frozen Run config required minimum next-entry amount
```

---

# 192. Minimum Entry Requirement

来自：

```text
frozen trading/eligibility config
```

---

# 193. Equity Point Persistence

建议：

```text
backtest_equity_point
```

unique：

```text
(backtest_run_id, event_sequence)
```

---

# 194. M6-W09-B02 — Metric Snapshot

只有：

```text
BacktestRun COMPLETED
```

才能正式计算。

---

# 195. FAILED/CANCELLED

不能有正式可比较Metric Snapshot。

---

# 196. Metric Definition Version

V1：

```text
BACKTEST_METRICS_V1
```

---

# 197. Metric Snapshot

至少：

```text
metricSnapshotId
backtestRunId
resultFingerprint
metricDefinitionVersion
metricValues
metricHash
calculatedAt
immutable
```

---

# 198. Required V1 Metrics

必须：

```text
Starting Equity
Ending Equity
Net PnL
Return
Realized PnL
Unrealized PnL
Max Drawdown Amount
Max Drawdown Rate
Trade Count
Winning Trade Count
Losing Trade Count
Breakeven Trade Count
Win Rate
Loss Rate
Average Profit
Average Loss
Profit Factor + Status
Average Holding Time
Maximum Holding Time
Maximum Capital Utilization
Longest No-Capital Duration
Longest No-Capital Bars
Fee Total
Open Position Count
```

---

# 199. Net PnL

```text
NetPnL
=
EndingEquity - StartingEquity
```

---

# 200. Reconciliation

必须：

```text
NetPnL
=
RealizedPnL + UnrealizedPnL
```

正常V1。

不一致：

```text
metric calculation fails
```

不能silent fix。

---

# 201. Return

```text
Return
=
NetPnL / StartingEquity
```

前提：

```text
StartingEquity > 0
```

---

# 202. Internal Rate

保存：

```text
decimal
```

例如：

```text
0.125
```

不是：

```text
12.5
```

---

# 203. Trade Count

一个：

```text
completed Position lifecycle / TradeRecord
```

计一个Trade。

不是Fill count。

---

# 204. Partial Exit

一个Position多次exit Fill：

最终closed后：

```text
one Trade
```

如果TradeRecord当前M4按allocation生成多条，Metric层必须按Position completed lifecycle聚合成一个Trade统计口径，具体服从06D。

---

# 205. Gross Profit

```text
Σ max(tradeNetPnL, 0)
```

---

# 206. Gross Loss

保存正绝对值：

```text
Σ abs(min(tradeNetPnL, 0))
```

---

# 207. Win

```text
tradeNetPnL > 0
```

---

# 208. Loss

```text
tradeNetPnL < 0
```

---

# 209. Breakeven

```text
tradeNetPnL = 0
```

---

# 210. Win Rate

```text
WinningTradeCount / TradeCount
```

Breakeven在denominator。

---

# 211. Loss Rate

```text
LosingTradeCount / TradeCount
```

---

# 212. Zero Trade

```text
WinRate = null
LossRate = null
AverageProfit = null
AverageLoss = null
ProfitFactor = null
AverageHoldingTime = null
MaximumHoldingTime = null
```

不能伪造0。

---

# 213. Average Profit

```text
GrossProfit / WinningTradeCount
```

无winning：

```text
null
```

---

# 214. Average Loss

```text
GrossLoss / LosingTradeCount
```

无losing：

```text
null
```

---

# 215. Profit Factor

```text
GrossProfit / GrossLoss
```

---

# 216. Profit Factor Edge Status

若：

```text
GrossLoss=0
GrossProfit>0
```

则：

```text
profitFactor=null
status=POSITIVE_WITH_NO_LOSS
```

若：

```text
GrossLoss=0
GrossProfit=0
```

：

```text
null
NO_PROFIT_NO_LOSS
```

不使用Infinity BigDecimal。

---

# 217. Holding Time

```text
closedAt - openedAt
```

使用Event Time。

---

# 218. Open Position

不进入completed holding stats。

---

# 219. Fee Total

```text
Σ all Fill feeQuoteValue
```

包括：

```text
entry + exit
```

---

# 220. Pending Fee

Backtest V1不应出现。

若出现：

```text
metric calculation fails
```

---

# 221. M6-W09-B03 — Drawdown

Running peak：

```text
PeakEquity_t
=
max(Equity_0...Equity_t)
```

Drawdown amount：

```text
PeakEquity_t - Equity_t
```

Rate：

```text
DrawdownAmount_t / PeakEquity_t
```

---

# 222. Max Drawdown

保存：

```text
amount
rate
peakTime
troughTime
```

---

# 223. Floating Loss

openPosition下跌必须体现。

---

# 224. UI Downsample

不影响Metrics。

Metric基于完整curve。

---

# 225. Capital Utilization

直接使用：

```text
PortfolioSnapshot.capitalUtilization
```

然后：

```text
max across EquityPoints
```

---

# 226. No New Formula

Metrics不能另创utilization。

---

# 227. Longest No-Capital

输出：

```text
duration
bars
```

---

# 228. Event Time Duration

使用Replay event time，不用processing time。

---

# 229. Metric Hash

对：

```text
resultFingerprint
metricDefinitionVersion
canonical metric values
```

SHA-256。

---

# 230. calculatedAt

不进入hash。

---

# 231. Snapshot Versioning

算法语义变化：

```text
new metricDefinitionVersion
```

旧snapshot不覆盖。

---

# 232. Persistence

建议：

```text
backtest_metric
```

unique：

```text
(backtest_run_id, metric_definition_version)
```

---

# 233. Typed Core Columns

核心metrics用typed columns。

扩展可：

```text
metrics_json JSONB
```

---

# 234. Rebuildability

从Run audit facts可重算。

但已被研究引用的正式Snapshot不建议删除/覆盖。

---

# 235. Run Completion vs Metric Completion

必须区分：

```text
Run COMPLETED
≠ Metrics COMPLETED
```

---

# 236. Metric Failure

Metric post-process失败：

```text
do not mutate BacktestRun from COMPLETED to FAILED
```

---

# 237. Metric Error Codes

至少：

```text
PNL_RECONCILIATION_FAILED
EQUITY_CURVE_MISSING
FEE_VALUATION_INCOMPLETE
TRADE_FACT_INCONSISTENT
METRIC_INPUT_INCOMPLETE
```

---

# 238. M6-W10-B01 — EvaluatorDefinition

## Goal

对Metric应用版本化明确约束，不构建魔法评分。

---

# 239. EvaluatorDefinition

至少：

```text
evaluatorDefinitionId
name
version
hardConstraints
objectiveDefinitions
comparisonPolicy
definitionHash
createdAt
immutable
```

---

# 240. Hard Constraint

typed：

```text
MetricKey
Operator
ExpectedValue
```

---

# 241. Operators

V1：

```text
GT
GTE
LT
LTE
EQ
```

---

# 242. No DSL

禁止：

```text
arbitrary SpEL
SQL
JSONPath
script
```

---

# 243. MetricKey

typed registry。

---

# 244. Objectives

可记录：

```text
MAXIMIZE_RETURN
MINIMIZE_MAX_DRAWDOWN
MAXIMIZE_PROFIT_FACTOR
```

但Evaluator不自动多candidate排名。

---

# 245. No Universal Score

V1不压成：

```text
one magic score
```

---

# 246. BacktestEvaluationResult

至少：

```text
evaluationResultId
backtestRunId
metricSnapshotId
evaluatorDefinitionId
status
constraintResults
objectiveValues
evaluationHash
evaluatedAt
immutable
```

---

# 247. Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 248. PASS

所有hard constraints明确满足。

---

# 249. FAIL

至少一个明确失败。

---

# 250. INDETERMINATE

任何必要constraint依赖：

```text
null / undefined / missing metric
```

且无法判断。

---

# 251. Null Is Not Zero

例如：

```text
TradeCount=0
ProfitFactor=null
constraint ProfitFactor >= 1.2
```

结果：

```text
INDETERMINATE
```

---

# 252. ConstraintResult

至少：

```text
metricKey
operator
expectedValue
actualValue
status
reasonCode
```

---

# 253. Evaluation Hash

同：

```text
MetricSnapshot
EvaluatorDefinition
```

得到同hash。

---

# 254. PASS Boundary

硬性：

```text
PASS
≠ Champion
≠ Promotion
≠ Live
```

---

# 255. M6-W10-B02 — ComparisonCompatibility

如果比较两个Run：

至少检查：

```text
DatasetRevision
evaluation range
initial portfolio
ExecutionModelSnapshot/hash
SymbolTradingRulesRevision
metricDefinitionVersion
clock/runner semantics
```

---

# 256. Strategy Can Differ

这正是比较目标。

---

# 257. Compatibility

可：

```text
COMPATIBLE
PARTIALLY_COMPATIBLE
INCOMPATIBLE
```

---

# 258. No Hidden Strict Comparison

Dataset不同：

不能默认为严格A/B。

---

# 259. Report

`BacktestReport` projection至少：

```text
run metadata
definition hash
dataset metadata
strategy metadata
runtime revision
execution assumptions
result fingerprint
metric snapshot
evaluation result optional
equity curve
drawdown curve
trade summary
open positions
audit refs
```

---

# 260. Report Is Projection

不是source of truth。

---

# 261. Undefined Display

API：

```text
null + status
```

Frontend以后显示：

```text
N/A
```

---

# 262. APIs

建议：

```http
GET  /api/v1/backtests/datasets
GET  /api/v1/backtests/datasets/{datasetId}
GET  /api/v1/backtests/dataset-revisions/{revisionId}

POST /api/v1/backtests/run-definitions
POST /api/v1/backtests/runs
POST /api/v1/backtests/runs/{runId}/start
POST /api/v1/backtests/runs/{runId}/cancel

GET  /api/v1/backtests/runs
GET  /api/v1/backtests/runs/{runId}
GET  /api/v1/backtests/runs/{runId}/progress
GET  /api/v1/backtests/runs/{runId}/equity
GET  /api/v1/backtests/runs/{runId}/metrics
GET  /api/v1/backtests/runs/{runId}/report
```

Evaluator如需：

```http
POST /api/v1/backtests/runs/{runId}/evaluations
GET  /api/v1/backtests/runs/{runId}/evaluations
```

如12I/14G已有正式路径，服从正式contract。

---

# 263. Typed Commands

mutation：

```text
create dataset build
freeze dataset revision
create run definition
start run
cancel run
calculate metrics
evaluate
```

不得generic PATCH。

---

# 264. Idempotency

HTTP command使用M1 Idempotency-Key。

内部业务：

```text
dataset revision identity
run single-start
execution Fill identity
metric unique key
evaluation unique key
```

各自独立。

---

# 265. Read APIs

不得：

```text
start run
calculate missing metric implicitly
rebuild dataset
```

普通GET只读。

---

# 266. Long Running Run

M6可以同步runner用于tests。

Production API建议：

```text
background job
```

但正式Job治理在M13。

V1可用 bounded application executor。

不要引入Kafka。

---

# 267. Run Concurrency

不同Runs可并行。

---

# 268. Queue Isolation

即使M13尚未实现完整Jobs，Backtest必须：

```text
bounded concurrency
```

不得把Live-critical线程池占满。

---

# 269. Recommended Limit

配置：

```text
maxConcurrentBacktestRuns
```

不硬编码。

---

# 270. Cancellation Flag

durable：

```text
cancelRequested
```

或状态command。

---

# 271. Restart Policy

06C正式：

```text
FAILED/CANCELLED no in-place resume
```

对于process crash留下RUNNING：

必须在startup/recovery标：

```text
FAILED / INTERRUPTED
```

或正式 recovery state。

V1不要尝试从中间Kline无缝resume，除非完整checkpoint语义已实现。

---

# 272. Recommended V1 Crash Policy

```text
RUNNING from previous process instance
→ mark FAILED
reason=PROCESS_INTERRUPTED
→ exact rerun creates new runId
```

这最简单且确定。

---

# 273. Partial Audit Retained

FAILED Run records不删。

---

# 274. Metrics For Failed

无正式Metrics。

---

# 275. M6-W11-B01 — Golden Determinism

建立固定fixture：

```text
DatasetRevision
StrategyVersion
ConfigSnapshot
RuntimeRevision
InitialPortfolio
ExecutionModel
Rules
```

---

# 276. Golden Output

至少：

```text
definitionHash
ordered decisions
ordered fills
ordered trade outcomes
ending Portfolio
resultFingerprint
metrics
metricHash
```

---

# 277. UUID Independent

替换random UUID：

```text
business result/fingerprint unchanged
```

---

# 278. Wall Clock Independent

在不同实际时间执行：

结果一致。

---

# 279. Timezone Independent

---

# 280. Locale Independent

---

# 281. Map Order Independent

---

# 282. Parallel Run Isolation

Run A/B相同definition并行：

```text
same logical result
separate state
```

---

# 283. No Cross-Run Signal

---

# 284. No Cross-Run Portfolio

---

# 285. No Cross-Run Fill

---

# 286. First Divergence Diagnostic

故意改变：

```text
feeRate
```

应：

```text
definitionHash differ
resultFingerprint likely differ
first divergence at execution evidence/fill
```

---

# 287. Change Dataset

```text
definitionHash differ
```

---

# 288. Change RuntimeRevision

```text
definitionHash differ
```

---

# 289. Same Runtime Logical Result

仍不能把不同revision称为exact reproduction。

---

# 290. M6-W11-B02 — Failure Matrix

至少：

```text
dataset not READY
dataset hash mismatch
gap
duplicate
warmup insufficient
out-of-order reader
clock backward
invalid execution model
rules missing
runtime exception
business NO_CAPITAL
duplicate execution request
Fill conflict
DB failure
cancel request
process interruption
metric reconciliation failure
evaluator undefined metric
```

---

# 291. Dataset Not Ready

Run：

```text
FAILED validation
```

不处理Kline。

---

# 292. Gap

Dataset Revision：

```text
INVALID
```

正式Run不能启动。

---

# 293. Clock Backward

Run FAILED。

---

# 294. Business NO_CAPITAL

Run继续。

---

# 295. Runtime Exception

Run FAILED。

---

# 296. Metric Reconciliation Failure

Run仍：

```text
COMPLETED
```

Metric calculation：

```text
FAILED
```

---

# 297. Evaluator Undefined

```text
INDETERMINATE
```

不是异常。

---

# 298. Persistence Tables

建议新增至少：

```text
historical_dataset
historical_dataset_revision
historical_dataset_kline

backtest_execution_model_snapshot

backtest_run_definition
backtest_run
backtest_equity_point

backtest_metric
evaluator_definition
backtest_evaluation_result
```

若normalized trace需持久：

```text
backtest_trace_record
```

可选。

---

# 299. No Duplicate Core Tables

不要创建：

```text
backtest_order
backtest_fill
backtest_position
backtest_portfolio
```

重复M4。

标准core表通过：

```text
executionMode/runScope
```

隔离。

---

# 300. Backtest Run Scope

所有M3/M4 run-local state：

```text
ExecutionMode.BACKTEST
runScope=backtestRunId
```

---

# 301. Run Data Ownership

跨模块可通过：

```text
runScope
portfolioId
```

关联。

---

# 302. No Live Leakage

Backtest绝不能：

```text
read Live current Champion dynamically after definition freeze
read Live Portfolio
read Live SignalState
read Live Order
write Live Position
call Exchange
```

---

# 303. Strategy Version

Definition固定哪个Version，就运行哪个。

不自动换current Champion。

---

# 304. Historical Candidate

CANDIDATE/RETIRED都可研究，只要可执行且immutable。

---

# 305. Config Snapshot

Run开始后不读“当前配置”。

---

# 306. Execution Model

同理。

---

# 307. Rules

同理。

---

# 308. Dataset

同理。

---

# 309. Clock Model

同理。

---

# 310. Runner Semantics Version

必须存在。

建议：

```text
BACKTEST_RUNNER_V1
```

因为：

```text
SELL-before-BUY
same-event fill
warmup policy
```

属于semantic contract。

---

# 311. Runner Semantics Change

未来改变action ordering：

```text
new semantics version
```

---

# 312. Result Comparison

不同runner semantics：

不能 strict compatible。

---

# 313. Observability

至少metrics：

```text
backtest_runs_total
backtest_runs_running
backtest_run_duration
backtest_run_failures_total
backtest_events_processed_total
backtest_dataset_build_total
backtest_dataset_invalid_total
backtest_execution_total
backtest_metric_calculation_total
backtest_evaluation_total
```

---

# 314. Low Cardinality

tags：

```text
status
failureCategory
modelVersion
metricDefinitionVersion
```

不要：

```text
runId
datasetRevisionId
strategyVersionId
```

---

# 315. Structured Logs

至少：

```text
backtestRunId
definitionHash
datasetRevisionId
strategyVersionId
runtimeRevision
eventSequence
klineOpenTime
replayTime
stage
status
failureCode
correlationId
```

---

# 316. No Giant Per-Bar INFO

大量backtest bars不应每根INFO。

可：

```text
DEBUG
progress interval INFO
```

---

# 317. Audit Facts

完整业务facts已在DB。

---

# 318. Performance

M6不要求大型distributed compute。

---

# 319. Sequential First

单Run：

```text
sequential
```

---

# 320. Parallel Across Runs

bounded。

---

# 321. Dataset Streaming

分页/游标。

---

# 322. Equity Points

每evaluation bar持久化可能较多，但15m规模可接受。

后续性能优化基于证据。

---

# 323. No Spark

---

# 324. No Kafka

---

# 325. No Python Service

---

# 326. No TimescaleDB Requirement

---

# 327. No GPU

---

# 328. Documentation

M6完成至少：

```text
docs/backend/HISTORICAL-DATASET.md
docs/backend/REPLAY-CLOCK.md
docs/backend/BACKTEST-EXECUTION.md
docs/backend/BACKTEST-RUNNER.md
docs/backend/BACKTEST-DETERMINISM.md
docs/backend/BACKTEST-METRICS.md
docs/backend/BACKTEST-EVALUATOR.md
```

已有同义则更新。

---

# 329. HISTORICAL-DATASET.md

至少：

```text
Dataset vs Revision
freeze
hash
gap
reader
immutability
```

---

# 330. REPLAY-CLOCK.md

至少：

```text
event time
closeTime
warmup
monotonic
wall-clock prohibition
```

---

# 331. BACKTEST-EXECUTION.md

至少：

```text
ExecutionGateway
same-event close
FULL_FILL
fee
slippage
rules
no look-ahead
```

---

# 332. BACKTEST-RUNNER.md

至少：

```text
lifecycle
preflight
warmup
evaluation pipeline
SELL-before-BUY
cancel/failure
finalize
```

---

# 333. BACKTEST-DETERMINISM.md

至少：

```text
DefinitionHash
NormalizedTrace
ResultFingerprint
exact rerun
first divergence
```

---

# 334. BACKTEST-METRICS.md

公式明确。

---

# 335. BACKTEST-EVALUATOR.md

```text
PASS
FAIL
INDETERMINATE
```

边界明确。

---

# 336. AGENTS Update

至少：

```text
Backtest must use immutable DatasetRevision; never treat a mutable historical SQL query as a formal dataset identity.
Backtest Runtime must reuse the production StrategyRuntime, Signal engine, Trading core, Order/Fill, Position, Portfolio and PnL semantics.
Backtest must never access future Klines.
ReplayQspClock is authoritative business time during a run.
Warm-up may establish indicator/signal baseline but must not create TradingIntent.
A single BacktestRun is sequential in V1.
Kline N execution/settlement must finish before Kline N+1 evaluation.
Same-event action order is deterministic: SELLs first in stable order, then BUY.
Run-local state is isolated by BACKTEST + backtestRunId.
Backtest must not call Live exchange APIs or mutate Live state.
ResultFingerprint compares normalized business trace, not UUIDs or processing timestamps.
FAILED/CANCELLED runs do not produce formal research metrics.
Metrics never participate in the same run's trading decisions.
Undefined metrics remain null.
Evaluator PASS does not promote a Strategy.
```

---

# 337. PROJECT_STATUS

```text
Current Milestone: M6
```

---

# 338. WORK-QUEUE

登记W01–W11。

---

# 339. Risk Register

至少：

```text
dataset mutable-reference drift
data hash instability
gap leakage
warmup false trigger
future-data access
ReplayClock leakage to wall clock
unstable SELL order
cross-run state leakage
execution rule drift
result fingerprint nondeterminism
equity curve omission
metric null-as-zero
metric post-process mutating run status
evaluator PASS misused as promotion
```

---

# 340. QSP-15I Requirements

至少登记：

```text
QSP-15I-REQ-001 Formal Backtest must consume an immutable DatasetRevision rather than a mutable historical database query or logical dataset ID alone

QSP-15I-REQ-002 any change to historical data content, source provenance or repaired gaps must create a new immutable DatasetRevision and must not mutate prior run inputs

QSP-15I-REQ-003 a DatasetRevision used by Backtest must contain only canonical CLOSED Klines and must reject gaps, duplicates, invalid OHLC/time or inconsistent symbol/interval facts under V1 FAIL_ON_GAP policy

QSP-15I-REQ-004 Dataset dataHash and manifestHash must use stable canonical serialization and must not depend on database UUIDs, processing timestamps or JSON property order

QSP-15I-REQ-005 HistoricalDatasetReader must provide bounded, stable, chronological access and must not require loading the full dataset into memory

QSP-15I-REQ-006 each BacktestRun must use its own ReplayQspClock and the business clock must advance monotonically to each replayed Kline closeTime before that Kline is evaluated

QSP-15I-REQ-007 Backtest business semantics must not depend on wall-clock time, host timezone, locale or asynchronous scheduling delay

QSP-15I-REQ-008 Warm-Up Klines may update Indicators and Signal baseline but must not create TradingIntent, Order, Fill, Position or performance metrics

QSP-15I-REQ-009 V1 signal initialization policy must use WARMUP_ESTABLISHES_BASELINE unless another policy is explicitly frozen in BacktestRunDefinition

QSP-15I-REQ-010 no Backtest component may access Kline N+1 or later market facts while deciding or executing an action triggered by Kline N

QSP-15I-REQ-011 Backtest must reuse the same StrategyRuntime, Indicator engine, Signal engine, TradingIntent, TradeEligibility, Order/Fill, Position, Portfolio and PnL core as Paper/production-oriented flows

QSP-15I-REQ-012 Backtest-specific differences must be confined to frozen historical market input, ReplayClock and BacktestExecutionGateway/execution-model assumptions

QSP-15I-REQ-013 BacktestExecutionGateway must implement the shared ExecutionGateway contract and accept only ExecutionMode.BACKTEST

QSP-15I-REQ-014 V1 Backtest execution model must explicitly version SAME_EVENT_CLOSE timing, CURRENT_CLOSED_KLINE_CLOSE price, FULL_FILL, fixed fee, fixed slippage and no randomness semantics

QSP-15I-REQ-015 BacktestExecutionModelSnapshot and SymbolTradingRulesRevision must be immutable run inputs and reruns must not silently read current Live rules/config

QSP-15I-REQ-016 simulated Fill facts must use source BACKTEST_SIMULATOR and must flow through the same standard M4 Fill application, Position, Portfolio and PnL paths

QSP-15I-REQ-017 same Backtest ExecutionRequest retried after crash must produce one logical Order/Fill economic effect using stable run-scoped business identities

QSP-15I-REQ-018 every BacktestRunDefinition must freeze StrategyVersion, ConfigSnapshot, RuntimeCodeRevision, DatasetRevision, ranges, initial Portfolio, ExecutionModelSnapshot, rules revision, clock model, signal initialization, random seed and runner semantics

QSP-15I-REQ-019 BacktestRunDefinition must be immutable and any result-affecting input change must create a new definition/run

QSP-15I-REQ-020 definitionHash must cover all resolved result-affecting run inputs using canonical SHA-256 semantics

QSP-15I-REQ-021 BacktestRun lifecycle must use CREATED, VALIDATING, READY, RUNNING, COMPLETED, FAILED and CANCELLED with terminal states never resumed in place

QSP-15I-REQ-022 formal run preflight must reject non-READY datasets, insufficient warm-up, hash mismatch, invalid execution models, unavailable rules or incompatible frozen inputs before processing evaluation Klines

QSP-15I-REQ-023 every run must have isolated ReplayClock, Signal State, Portfolio, Positions, Intents, Orders, Fills and execution state under BACKTEST + backtestRunId scope

QSP-15I-REQ-024 one V1 BacktestRun must process Klines sequentially even when multiple independent runs execute concurrently

QSP-15I-REQ-025 Kline N strategy evaluation and all its resulting execution/settlement effects must complete before Kline N+1 strategy evaluation begins

QSP-15I-REQ-026 StrategyRuntime must produce one immutable evaluation result per Kline before the Runner mutates Portfolio/Position state for any action in that result

QSP-15I-REQ-027 V1 same-event action ordering must process SELL decisions first in deterministic order, then the optional BUY decision, so released capital may be used by the later BUY

QSP-15I-REQ-028 multiple SELL decisions in one evaluation must use a stable business ordering independent of HashMap iteration, database createdAt or random identity ordering

QSP-15I-REQ-029 expected business rejections such as NO_AVAILABLE_CAPITAL or POSITION_LIMIT_REACHED must be persisted and must not fail the BacktestRun

QSP-15I-REQ-030 dataset integrity violations, backward replay time, broken financial invariants, conflicting Fill facts or cross-run state contamination must fail the Run rather than produce a partial COMPLETED result

QSP-15I-REQ-031 cancellation must occur only at a safe event boundary and must not leave an Order/Fill/Portfolio logical execution unit half-applied

QSP-15I-REQ-032 FAILED/CANCELLED runs may retain diagnostics/audit facts but must not generate formal comparable MetricSnapshots or EvaluationResults

QSP-15I-REQ-033 a COMPLETED run must process the full evaluation range, have no unresolved execution/reservation state, pass Portfolio invariants and persist completion summary plus resultFingerprint atomically

QSP-15I-REQ-034 V1 end-of-run finalization must not force-liquidate open Positions and must include their final unrealized valuation in Ending Equity

QSP-15I-REQ-035 NormalizedBacktestTrace must exclude random UUIDs and wall-clock processing metadata while preserving ordered business facts, Event Time and stable ReasonCodes

QSP-15I-REQ-036 resultFingerprint must hash the canonical normalized business trace rather than final equity alone and must include a fingerprint schema version

QSP-15I-REQ-037 exact rerun must create a new runId while retaining the same definitionHash and, under the same required Runtime/Simulator revisions, must reproduce the same normalized trace/resultFingerprint

QSP-15I-REQ-038 Backtest determinism comparisons must not require persistence UUID equality

QSP-15I-REQ-039 an EquityPoint must be recorded at evaluation start and after every evaluation event after all actions/settlements and current valuation are complete

QSP-15I-REQ-040 Max Drawdown must use the full per-evaluation Equity Curve so unrealized drawdown of open Positions cannot be hidden

QSP-15I-REQ-041 NetPnL must equal EndingEquity - StartingEquity and must reconcile with RealizedPnL + UnrealizedPnL before a formal MetricSnapshot is accepted

QSP-15I-REQ-042 TradeCount must represent completed Position/Trade lifecycles rather than Order/Fill counts and open Positions must remain excluded from completed trade statistics

QSP-15I-REQ-043 undefined metrics such as WinRate or ProfitFactor with zero trades/no denominator must remain null/typed-undefined rather than being coerced to zero or infinity

QSP-15I-REQ-044 FeeTotal must include each standard Fill feeQuoteValue exactly once and unresolved fee valuation must block formal metric calculation

QSP-15I-REQ-045 Backtest capital utilization metrics must reuse Portfolio-domain capitalUtilization rather than defining a second formula

QSP-15I-REQ-046 NO_CAPITAL metrics must use the frozen minimum entry requirement rather than testing only availableCapital == 0

QSP-15I-REQ-047 MetricSnapshot must be immutable, bound to resultFingerprint and metricDefinitionVersion, and deterministically hashed

QSP-15I-REQ-048 failure of Metric post-processing must not rewrite a successfully COMPLETED BacktestRun as FAILED

QSP-15I-REQ-049 EvaluatorDefinition must be immutable, typed and limited to explicit MetricKey comparisons/objectives rather than arbitrary expression/script execution

QSP-15I-REQ-050 BacktestEvaluator must return PASS only when all hard constraints are known and satisfied, FAIL when one is known false, and INDETERMINATE when a required metric is undefined

QSP-15I-REQ-051 Backtest evaluator PASS must not automatically rank, promote, activate or live-enable a StrategyVersion

QSP-15I-REQ-052 strict run comparison must detect incompatibility in DatasetRevision, range, initial Portfolio, ExecutionModel, rules revision, metric version or runner semantics instead of presenting mismatched runs as apples-to-apples

QSP-15I-REQ-053 report/read APIs must remain projections/read-only and must not start runs, mutate datasets, execute trades or silently recalculate missing results

QSP-15I-REQ-054 Backtest must not call Binance private APIs, read Live account state, consume Live signal state or mutate Live Portfolio/Position/Order records

QSP-15I-REQ-055 automated verification must include no-look-ahead, SELL-before-BUY ordering, parallel run isolation, crash/failure, golden determinism, open-position finalization and metric/evaluator determinism tests

QSP-15I-REQ-056 M6 must not implement Experiment, Walk-Forward, Shadow, Promotion or AI candidate evolution

QSP-15I-REQ-057 M0–M5 regression and Spring Modulith architecture verification must remain green

QSP-15I-REQ-058 Codex may mark M6 READY_FOR_REVIEW but must not self-declare M6 ACCEPTED
```

建议全部 Q0。

---

# 341. Mandatory Test Inventory

至少：

```text
HistoricalDatasetTest
HistoricalDatasetRevisionTest
HistoricalDatasetBuilderTest
HistoricalDatasetQualityTest
HistoricalDatasetHashTest
HistoricalDatasetRepositoryIT
HistoricalDatasetReaderIT

ReplayQspClockTest
ReplayWarmupTest
ReplayNoLookAheadTest
ReplayTimezoneIndependenceTest

BacktestExecutionModelTest
BacktestExecutionModelHashTest
BacktestFillPriceCalculatorTest
BacktestFeeCalculatorTest
BacktestQuantityCalculatorTest
BacktestExecutionGatewayTest
BacktestExecutionIdempotencyIT

BacktestRunDefinitionTest
BacktestDefinitionHashTest
BacktestRunLifecycleTest
BacktestPreflightTest
BacktestRunIsolationIT

BacktestWarmupRunnerIT
BacktestEvaluationPipelineIT
BacktestSellBeforeBuyIT
BacktestStableMultiSellIT
BacktestBusinessBlockContinuationIT
BacktestCancellationIT
BacktestFailureIT
BacktestOpenPositionFinalizationIT
BacktestCompletionAtomicityIT

BacktestNormalizedTraceTest
BacktestResultFingerprintTest
BacktestExactRerunIT
BacktestFirstDivergenceTest
BacktestParallelRunIsolationIT
BacktestGoldenDeterminismIT

BacktestEquityPointIT
BacktestMetricCalculatorTest
BacktestDrawdownTest
BacktestTradeStatisticsTest
BacktestCapitalMetricsTest
BacktestMetricDeterminismTest
BacktestMetricPersistenceIT

BacktestEvaluatorTest
BacktestEvaluatorDeterminismTest
BacktestComparisonCompatibilityTest
BacktestReportQueryTest

BacktestArchitectureTest
```

---

# 342. Dataset Test — Gap

例如：

```text
00:00
00:15
00:45
```

必须：

```text
00:30 gap
→ revision not READY
```

---

# 343. Dataset Test — Duplicate

same openTime twice：

```text
INVALID
```

---

# 344. Hash Test

相同facts不同DB UUID/createdAt：

```text
same dataHash
```

---

# 345. Hash Change Test

改变closePrice一位：

```text
different dataHash
```

---

# 346. Old Revision Test

Build Revision 2后：

Revision 1 reader结果：

```text
unchanged
```

---

# 347. Warm-Up Test

验证：

```text
Indicator ready
Signal baseline established
no Decision/Intent/Order/Fill
```

---

# 348. First Evaluation Test

Warmup末GREEN，第一evaluation仍GREEN：

```text
edge NONE
```

---

# 349. No-Look-Ahead Test

修改Kline N+1：

N：

```text
Indicators using <=N
Signal
Decision
Fill
```

不变。

---

# 350. Clock Test

尝试backward：

```text
reject
```

---

# 351. Wall Clock Test

实际等待/机器时间变化：

结果不变。

---

# 352. Backtest Execution Test

V1：

```text
N close reference
FULL_FILL
fixed fee/slippage
```

精确BigDecimal断言。

---

# 353. BUY Budget Test

同Paper semantics：

```text
total budget includes fee
```

且：

```text
simulated cost <= reservation
```

---

# 354. Rules Test

Run冻结Rules V1。

改变global/current rules：

旧Run结果不变。

---

# 355. Wrong Mode

Paper/Live request传BacktestGateway：

```text
reject
```

---

# 356. Fill Source

```text
BACKTEST_SIMULATOR
```

---

# 357. Definition Hash Test

分别改变：

```text
dataset
fee
slippage
runtime revision
initial capital
warmup
runner semantics
```

hash都变。

---

# 358. Lifecycle Test

完整：

```text
CREATED→VALIDATING→READY→RUNNING→COMPLETED
```

---

# 359. Validation Failure

Dataset not READY：

```text
FAILED
zero evaluation events
```

---

# 360. Stable SELL Before BUY

同一bar：

```text
SELL closes one position
releases capital
BUY succeeds using released capital
```

如果反序会失败，test必须证明V1语义。

---

# 361. Stable Multi-SELL

改变集合插入顺序：

```text
same action order
same resultFingerprint
```

---

# 362. Business Block

NO_CAPITAL：

Run仍COMPLETED。

---

# 363. Cancel

只在event boundary。

---

# 364. Open End Position

Run结束open：

```text
not force closed
EndingEquity contains unrealized
TradeCount excludes open
```

---

# 365. Pending Order End

V1：

```text
finalization fails
```

---

# 366. Exact Rerun

同definition两run：

```text
same resultFingerprint
same metrics
```

---

# 367. UUID Independence

不同UUID：

```text
same fingerprint
```

---

# 368. Golden Determinism

固定expected fingerprint。

若semantic change：

必须：

```text
intentional runner/runtime version update
```

而不是悄悄update golden。

---

# 369. Drawdown Test

Equity：

```text
100
120
90
110
80
130
```

最大：

```text
120→80
amount=40
rate=40/120
```

---

# 370. Unrealized Drawdown Test

没有closed trade也能有drawdown。

---

# 371. Zero Trade Metrics

所有undefined保持null。

---

# 372. Profit Factor

300/100：

```text
3
```

---

# 373. No-Loss Profit Factor

```text
null
POSITIVE_WITH_NO_LOSS
```

---

# 374. PnL Reconciliation Failure

故意破坏：

```text
Ending-Starting
!= Realized+Unrealized
```

Metric calculation失败。

---

# 375. Metric Recompute

同facts：

```text
same metricHash
```

---

# 376. Metric Version Change

新算法：

```text
new metricDefinitionVersion
old snapshot preserved
```

---

# 377. Evaluator PASS

全部constraint satisfied。

---

# 378. Evaluator FAIL

一项明确false。

---

# 379. Evaluator INDETERMINATE

undefined metric。

---

# 380. Comparison Compatibility

Dataset不同：

```text
not COMPATIBLE strict
```

---

# 381. Report Query

不触发重算。

---

# 382. PostgreSQL Testcontainers

必须覆盖：

```text
dataset freeze
run definition
run lifecycle
run isolation
standard Order/Fill integration
equity points
metrics
evaluator
```

---

# 383. No H2 Sole Proof

---

# 384. No Real Network

CI不需要 Binance。

---

# 385. Architecture Tests

至少：

```text
backtest does not depend on market.internal
backtest does not depend on strategy.internal
backtest does not depend on portfolio.internal
BacktestExecutionGateway does not depend on Binance private adapter
metrics do not depend on trading.internal/portfolio.internal/strategy.internal
```

如果同module内部package关系按正式boundary调整。

---

# 386. M6-EXIT-B01 — Dataset

必须证明：

```text
immutable revision
hash
quality
gap rejection
stable read
```

---

# 387. Exit — Clock

```text
Replay time
monotonic
no wall-clock influence
```

---

# 388. Exit — Warm-Up

```text
baseline only
no trading
```

---

# 389. Exit — Execution

```text
same ExecutionGateway abstraction
BACKTEST mode
standard Order/Fill
same financial core
```

---

# 390. Exit — Runner

必须：

```text
frozen definition
preflight
sequential events
stable SELL→BUY
business blocks continue
failure semantics
cancellation
```

---

# 391. Exit — Finalization

```text
no force close
open valuation
no unresolved execution
fingerprint
atomic completion
```

---

# 392. Exit — Determinism

相同Definition：

```text
same normalized trace
same resultFingerprint
```

---

# 393. Exit — Metrics

```text
backend authoritative
deterministic
versioned
immutable
```

---

# 394. Exit — Evaluator

```text
PASS/FAIL/INDETERMINATE
```

正确。

---

# 395. Exit — Safety

```text
zero Live mutation
zero private Exchange call
```

---

# 396. M0–M5 Regression

全部通过。

---

# 397. Full Verification

运行：

```text
cd unx
./mvnw verify
```

---

# 398. M6 Completion Report

必须输出：

```text
Milestone: M6
State:
Source Revision:

Historical Dataset:
- dataset model:
- revision model:
- status:
- source:
- quality:
- gap policy:
- dataHash:
- manifestHash:
- immutability:
- reader:
- persistence:

Replay:
- ReplayQspClock:
- event time:
- monotonic:
- warmup:
- signal initialization:
- no-look-ahead:
- run isolation:

Backtest Execution:
- gateway:
- mode guard:
- execution model version:
- timing policy:
- price policy:
- fill policy:
- fee:
- slippage:
- rules snapshot:
- random seed:
- Fill source:
- idempotency:

Run Definition:
- StrategyVersion:
- ConfigSnapshot:
- RuntimeRevision:
- DatasetRevision:
- ranges:
- initial portfolio:
- execution model:
- rules:
- clock:
- signal policy:
- runner semantics:
- definitionHash:

Run Lifecycle:
- states:
- preflight:
- initialization:
- warmup:
- evaluation:
- SELL-before-BUY:
- progress:
- cancellation:
- failure:
- finalization:
- open positions:
- completion atomicity:

Determinism:
- normalized trace:
- fingerprint version:
- resultFingerprint:
- exact rerun:
- UUID independence:
- first divergence:
- golden test:

Equity Curve:
- initial point:
- per-event point:
- valuation:
- no-capital:
- persistence:

Metrics:
- definition version:
- metricHash:
- net PnL:
- return:
- drawdown:
- trade stats:
- profit factor:
- holding:
- utilization:
- no-capital duration:
- fees:
- open positions:
- null semantics:

Evaluator:
- definition:
- operators:
- metric keys:
- PASS:
- FAIL:
- INDETERMINATE:
- evaluationHash:
- compatibility:

Isolation / Safety:
- Run A/B:
- Backtest/Live:
- no private exchange:

Tests:
- dataset:
- replay:
- no-look-ahead:
- simulator:
- runner:
- ordering:
- restart/failure:
- determinism:
- metrics:
- evaluator:
- PostgreSQL:
- architecture:

Verification:
- commands:
- results:

QSP-15I Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- SAME_EVENT_CLOSE
- FULL_FILL
- fixed fee/slippage
- no order book
- no latency model
- no stochastic fills
- single-run sequential
- ...

Deferred To M7:
- Experiment
- ParameterSpace
- Walk-Forward
- OOS robustness

Deferred Later:
- Shadow
- Promotion
- AI Evolution

Blockers:
- ...

Recommended Next:
- M7 Experiment / Walk-Forward

Ready For Review:
- YES / NO
```

---

# 399. Rejection Conditions — Dataset

任一不能进入M7：

```text
Run points to mutable query
READY revision can be edited
gap silently allowed
duplicate silently allowed
historical OPEN used
hash depends on UUID/createdAt
```

---

# 400. Rejection Conditions — Replay

```text
uses wall clock for business time
clock can move backward
warmup creates trade
future Kline visible
```

---

# 401. Rejection Conditions — Execution

```text
Backtest-specific Strategy
Backtest-specific PnL
direct Position mutation
reads current Live rules
unsupported LIMIT silently treated as MARKET
N+1 price used
```

---

# 402. Rejection Conditions — Runner

```text
Kline processing parallel inside one run
next Kline before prior settlement
SELL/BUY order nondeterministic
terminal run resumed
partial failed run called COMPLETED
```

---

# 403. Rejection Conditions — Determinism

```text
same frozen inputs produce different trace
UUID changes fingerprint
createdAt changes fingerprint
map iteration changes result
wall clock changes result
```

---

# 404. Rejection Conditions — Metrics

```text
metrics on FAILED run
undefined ratio forced to 0
trade count equals fill count
drawdown only on closed trades
new utilization formula
metric recalculation overwrites old version
metric failure changes Run COMPLETED to FAILED
```

---

# 405. Rejection Conditions — Evaluator

```text
arbitrary script evaluator
null treated as 0
PASS auto-promotes Strategy
magic universal score required
incompatible runs shown as strict comparison
```

---

# 406. Final Acceptance Criteria

M6必须全部满足：

1. HistoricalDataset与DatasetRevision分离。
2. Run引用datasetRevisionId。
3. DatasetRevision immutable。
4. revision改变不覆盖旧revision。
5. Dataset status明确。
6.只有READY可formal run。
7. canonical CLOSED Kline only。
8.无OPEN historical strategy data。
9. symbol一致。
10. interval一致。
11. natural key唯一。
12. openTime顺序。
13. OHLC validation。
14. volume validation。
15. gap检测。
16. V1 FAIL_ON_GAP。
17. duplicate检测。
18.无synthetic candle。
19. warmup coverage。
20. evaluation coverage。
21. dataHash。
22. manifestHash。
23. hash deterministic。
24. hash不含UUID。
25. hash不含processing timestamp。
26. BigDecimal canonical。
27. stable reader。
28. bounded reader。
29. future data repair不变旧revision。
30. ReplayQspClock存在。
31.每Run独立clock。
32. clock使用Instant。
33. clock跟Kline closeTime。
34. clock monotonic。
35. backward rejected。
36. strategy path无wall-clock influence。
37. timezone independent。
38. locale independent。
39. single run sequential。
40. different runs parallel allowed。
41. warmup range明确。
42. warmup不trading。
43. warmup无Intent。
44. warmup无Order。
45. warmup无Fill。
46. warmup无Position。
47. warmup建立Signal baseline。
48. first evaluation使用baseline。
49. initialization policy冻结。
50. no future Kline。
51. N+1不影响N Decision。
52. N+1不影响N Fill。
53. ExecutionGateway复用。
54. BacktestGateway只BACKTEST。
55. wrong mode拒绝。
56.无BacktestStrategy。
57.无BacktestSignal clone。
58.无BacktestPnL clone。
59. same Order model。
60. same Fill model。
61. same Position。
62. same Portfolio。
63. same PnL。
64. model snapshot immutable。
65. modelVersion。
66. SAME_EVENT_CLOSE。
67. CURRENT_CLOSED_KLINE_CLOSE。
68. FULL_FILL。
69. fixed fee versioned。
70. fixed slippage versioned。
71. no random V1。
72. randomSeed field exists。
73. BUY adverse slippage。
74. SELL adverse slippage。
75. fee BigDecimal。
76. slippage BigDecimal。
77. total budget includes fee。
78. no reservation overspend。
79. SymbolTradingRules revision frozen。
80. rerun不读current Live rules。
81. unsupported LIMIT reject。
82. Fill source BACKTEST_SIMULATOR。
83. executedAt replay time。
84. stable Fill key。
85. duplicate execute once。
86. Backtest portfolio isolated。
87. Backtest signal isolated。
88. Backtest order isolated。
89. Backtest fill isolated。
90. Live state isolated。
91. no Live account read。
92. no Binance private API。
93. no Live order。
94. RunDefinition first-class。
95. RunDefinition immutable。
96. StrategyVersion frozen ref。
97. ConfigSnapshot frozen ref。
98. RuntimeRevision recorded。
99. DatasetRevision frozen ref。
100. evaluation range recorded。
101. warmup recorded。
102. initial portfolio recorded。
103. ExecutionModel recorded。
104. RulesRevision recorded。
105. ClockModel recorded。
106. Signal init recorded。
107. RandomSeed recorded。
108. RunnerSemanticsVersion recorded。
109. DefinitionHash canonical SHA-256。
110. CREATED。
111. VALIDATING。
112. READY。
113. RUNNING。
114. COMPLETED。
115. FAILED。
116. CANCELLED。
117. terminal no resume。
118. rerun new runId。
119. preflight complete before evaluation。
120. DRAFT default formal run禁止。
121. hash mismatch fail。
122. insufficient warmup fail。
123. missing rules fail。
124. flat initial portfolio V1。
125. run-local scope BACKTEST+runId。
126. one active runner/run。
127. run init sequence固定。
128. warmup先于evaluation。
129. canonical pipeline fixed。
130. ReplayClock advances before processing。
131. Indicator same engine。
132. Signal same engine。
133. Runtime same engine。
134. Decision same domain。
135. TradingIntent same domain。
136. Eligibility same service。
137. Admission same core。
138. standardExecutionRequest。
139. BacktestGateway。
140. standardFill application。
141. Position/Portfolio settlement same core。
142. Kline N settle before N+1。
143. Runtime result immutable before actions。
144. SELL before BUY。
145. multi SELL deterministic order。
146. released capital can fund same-bar BUY。
147. max one BUY invariant。
148. business rejection not Run failure。
149. invariant failure Run fails。
150. no giant transaction。
151. progress operational only。
152. cancel at safe boundary。
153. no half-applied cancel。
154. FAILED partial data retained。
155. CANCELLED partial data retained。
156. failed/cancelled no formal metrics。
157. completion checks all events。
158. no unresolved execution。
159. no dangling reservation。
160. Portfolio invariant checked。
161. no force liquidation。
162. open positions valued。
163. open position remains open。
164. pending order prevents normal completion。
165. completion summary。
166. NormalizedTrace exists。
167. trace ordered。
168. trace excludes UUID。
169. trace excludes processing timestamps。
170. trace includes event time。
171. trace uses ReasonCode。
172. trace Decimal canonical。
173. resultFingerprint SHA-256。
174. fingerprint schema version。
175. fingerprint not just ending equity。
176. exact rerun new runId。
177. same definitionHash。
178. same trace same fingerprint。
179. runtime mismatch not called exact。
180. first divergence diagnostic。
181. initial EquityPoint。
182. per-evaluation EquityPoint。
183. EquityPoint after settlement。
184. EquityPoint includes unrealized。
185. full curve persisted。
186. no-capital flag uses min entry requirement。
187. Metric only completed runs。
188. MetricSnapshot immutable。
189. metricDefinitionVersion。
190. metricHash。
191. StartingEquity。
192. EndingEquity。
193. NetPnL。
194. Return。
195. RealizedPnL。
196. UnrealizedPnL。
197. reconciliation。
198. reconciliation failure blocks metrics。
199. GrossProfit。
200. GrossLoss absolute。
201. trade count completed lifecycle。
202. fill count != trade count。
203. open position excluded trade count。
204. win count。
205. loss count。
206. breakeven count。
207. WinRate denominator all trades。
208. LossRate denominator all trades。
209. zero trade null semantics。
210. AverageProfit null semantics。
211. AverageLoss null semantics。
212. ProfitFactor。
213. no Infinity。
214. ProfitFactor status。
215. HoldingTime event time。
216. open holding excluded completed stats。
217. FeeTotal exact once。
218. pending fee fails metric।
219. full equity drawdown。
220. unrealized drawdown visible。
221. max drawdown amount。
222. max drawdown rate。
223. peak/trough times。
224. UI downsample no metric change。
225. utilization reused from Portfolio。
226. max utilization。
227. longest no-capital duration。
228. longest no-capital bars。
229. metric recalculation deterministic。
230. calculatedAt not in hash。
231. metric new semantics new version。
232. old snapshot preserved。
233. Run completion ≠ metric completion。
234. metric failure leaves run COMPLETED。
235. EvaluatorDefinition immutable。
236. Evaluator definitionHash。
237. typed MetricKey。
238. GT。
239. GTE。
240. LT。
241. LTE。
242. EQ。
243. no script DSL。
244. hard constraints/objectives separated。
245. no mandatory magic score。
246. EvaluationResult immutable。
247. PASS semantics。
248. FAIL semantics。
249. INDETERMINATE semantics。
250. null never coerced zero。
251. evaluationHash。
252. same input same evaluationHash。
253. PASS not promotion。
254. comparison compatibility。
255. Dataset compatibility checked。
256. range checked。
257. initial portfolio checked。
258. execution model checked。
259. rules checked。
260. metric version checked。
261. runner semantics checked。
262. StrategyVersion may differ。
263. Report projection only。
264. GET side-effect free。
265. report query no silent recalculation。
266. bounded run concurrency。
267. no Kafka。
268. no Spark。
269. no Python service。
270. no Live network。
271. no Experiment。
272. no Walk-Forward。
273. no Shadow。
274. no Promotion。
275. no AI evolution。
276. Dataset tests pass。
277. no-look-ahead tests pass。
278. warmup tests pass。
279. clock tests pass。
280. simulator tests pass。
281. lifecycle tests pass。
282. preflight tests pass。
283. SELL-before-BUY test pass。
284. multi-SELL ordering pass。
285. business block continuation pass。
286. cancellation pass。
287. failure pass。
288. open-end Position pass。
289. pending execution end fail test。
290. completion atomicity pass。
291. exact rerun pass。
292. UUID independence pass。
293. wall-clock independence pass。
294. parallel run isolation pass。
295. golden determinism pass。
296. equity curve tests pass。
297. drawdown tests pass。
298. zero-trade metrics pass。
299. PnL reconciliation test pass。
300. profit factor tests pass。
301. no-capital tests pass。
302. metric determinism pass。
303. evaluator PASS/FAIL/INDETERMINATE pass。
304. comparison compatibility pass。
305. PostgreSQL Testcontainers pass。
306. architecture tests pass。
307. Spring Modulith verify pass。
308. M0–M5 regression pass。
309. `./mvnw verify`实际执行。
310. docs完成。
311. AGENTS更新。
312. PROJECT_STATUS更新。
313. WORK-QUEUE更新。
314. WORK-UNIT-LOG更新。
315. Risk Register更新。
316. Known Deviations显式。
317. QSP-15I requirements登记。
318.未运行项NOT RUN。
319.无Q0 silent defer。
320. Completion Report完成。
321. Codex只标READY_FOR_REVIEW。
322.不自行ACCEPTED。
323.不宣称Backtest利润代表未来。
324.不自动Promotion。
325.下一步只推荐M7。
```

---

# 407. Final Constraint

M6 必须证明 QSP 的核心价值：

```text
同一 Strategy Runtime
可以在不同时间环境中执行
而不需要复制策略逻辑
```

正式历史研究链必须：

```text
Immutable DatasetRevision
→ ReplayQspClock
→ same Indicator
→ same Signal
→ same Runtime
→ same Trading Core
→ BacktestExecutionGateway
→ same Order / Fill
→ same Position / Portfolio / PnL
```

而绝不能：

```text
Historical SQL
→ custom backtest strategy
→ simplified profit formula
```

Dataset必须是：

```text
immutable research input fact
```

而不是：

```text
whatever rows exist today
```

因此：

```text
data repaired tomorrow
→ new DatasetRevision
→ old Run remains reproducible
```

Replay必须：

```text
Kline N closeTime
→ Clock=N.closeTime
→ process N
```

绝不能：

```text
Clock=N+1
→ process N
```

Warm-Up必须：

```text
build Indicator / Signal baseline
```

但绝不能：

```text
Warm-Up BUY
```

No-Look-Ahead必须保证：

```text
N+1 cannot influence N
```

Backtest Execution必须只是另一个：

```text
ExecutionGateway
```

而不是另一个Strategy。

V1 simulator必须显式承认：

```text
SAME_EVENT_CLOSE
FULL_FILL
fixed fee
fixed slippage
```

只是模型假设。

Runner必须把执行顺序当成正式语义：

```text
Runtime evaluates all positions once
→ immutable result
→ SELLs in stable order
→ settle
→ BUY
→ settle
→ EquityPoint
→ next Kline
```

并固定：

```text
same-event SELL released capital
may fund same-event BUY
```

Run必须：

```text
frozen definition
+ isolated state
+ sequential event time
+ stable action ordering
```

才能得到：

```text
reproducible trace
```

ResultFingerprint必须：

```text
hash full normalized business path
```

绝不能只：

```text
hash ending equity
```

Metrics必须：

```text
completed run facts
→ deterministic metric snapshot
```

而绝不能：

```text
Metrics influence same run trading
```

Max Drawdown必须基于：

```text
full per-evaluation Equity Curve
```

因此open-position浮亏不能隐藏。

Evaluator必须：

```text
Metrics
+ typed immutable definition
→ PASS / FAIL / INDETERMINATE
```

其中：

```text
undefined metric
→ INDETERMINATE
```

绝不能：

```text
null → 0
```

并且始终：

```text
Evaluator PASS
≠ Strategy Promotion
≠ Champion
≠ Live
```

必须始终成立：

```text
HistoricalDatasetRevision
= immutable historical market input identity

ReplayQspClock
= run-local event-time authority

BacktestExecutionGateway
= deterministic execution-environment adapter

BacktestRunDefinition
= immutable complete result-affecting input set

BacktestRun
= isolated sequential research execution fact

NormalizedBacktestTrace
= stable business path independent from random persistence identity

ResultFingerprint
= deterministic hash of normalized business trace

EquityPoint
= end-of-event portfolio/equity fact

BacktestMetricSnapshot
= versioned deterministic aggregation of completed run facts

BacktestEvaluationResult
= typed PASS/FAIL/INDETERMINATE against one immutable evaluator definition

M6
= reproducible historical research foundation for Experiment and Walk-Forward
```

只有当系统可以自动、重复、明确回答：

```text
为什么旧Backtest不能直接重新查今天的market_kline表？
为什么Dataset修复必须新Revision？
为什么Warm-Up可以建Signal baseline却不能交易？
为什么Kline N+1绝不能影响N的成交？
为什么Backtest必须复用同一个StrategyRuntime？
为什么同一Kline必须SELL先于BUY？
为什么同一bar的SELL释放资金可以给BUY使用？
为什么Run失败70%不能包装成COMPLETED？
为什么Run结束不能自动强平Open Position？
为什么最终相同Equity仍可能是不同ResultFingerprint？
为什么UUID不同不应该破坏determinism？
为什么浮亏必须进入Max Drawdown？
为什么0笔Trade时WinRate不能显示0%？
为什么ProfitFactor不能用Infinity BigDecimal？
为什么Metric post-process失败不能把Run从COMPLETED改成FAILED？
为什么Evaluator PASS不能直接Promotion？
```

M6 才真正达到让 M7 Experiment / Walk-Forward 在可信研究事实之上继续发展的成熟度。
