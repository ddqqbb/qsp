# QSP-06A Historical Dataset 与 Replay Clock v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `backtest` / `market` integration  
> **Capability**: Historical Dataset / Dataset Revision / Replay Clock  
> **Backend**: `unx`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`

---

# 1. Objective

本文件定义 QSP Backtest 的两个基础设施：

```text
Historical Dataset
Replay Clock
```

目标是保证历史回放具备：

```text
immutable input identity
chronological replay
no look-ahead
deterministic time
reproducibility
auditable dataset revision
```

核心原则：

> Backtest 不是“查询一段历史 Kline 然后 for-loop”。

正式 Backtest 必须能够回答：

```text
到底用了哪份数据？
数据是否后来被修正？
数据范围是什么？
有没有 Gap？
按什么顺序回放？
策略当时能看到什么？
时间从哪里来？
同样输入能否重现？
```

---

# 2. Replayability Contract

一个可复现运行至少由以下事实确定：

```text
StrategyVersion
StrategyConfigSnapshot
RuntimeCodeRevision
HistoricalDatasetRevision
MarketDataRange
InitialPortfolio
ExecutionModel
FeeModel
SlippageModel
ClockModel
RandomSeed
```

本规格负责：

```text
HistoricalDatasetRevision
MarketDataRange
ClockModel
```

---

# 3. Scope

本规格包含：

```text
HistoricalDataset
DatasetRevision
dataset manifest
data range
data checksum
Kline ordering
data quality validation
gap detection
dataset freeze
dataset build
dataset query
ReplayQspClock
event time
processing time
chronological replay
warm-up range
evaluation range
no-look-ahead boundary
run isolation
tests
```

---

# 4. Non-Goals

本规格不完整定义：

```text
Backtest Fill Simulator
Slippage
Fee simulation
Backtest Runner orchestration
Backtest metrics
Walk-Forward
```

分别由：

```text
QSP-06B
QSP-06C
QSP-06D
later Walk-Forward specs
```

定义。

---

# 5. Historical Dataset

Historical Dataset 表示：

> 一份被明确选定、验证并可重复引用的历史市场数据输入。

它不是一个随时间变化的 SQL Query。

---

# 6. Dataset Identity

建议：

```text
HistoricalDataset
├── datasetId
├── name
├── description
├── source
├── symbol
├── interval
├── startTime
├── endTime
├── status
├── currentRevisionId
├── createdAt
└── createdBy
```

---

# 7. Dataset Revision

每次数据内容变化必须创建：

```text
DatasetRevision
```

建议：

```text
DatasetRevision
├── datasetRevisionId
├── datasetId
├── revision
├── symbol
├── interval
├── startTime
├── endTime
├── warmupStartTime
├── recordCount
├── firstOpenTime
├── lastOpenTime
├── dataHash
├── manifestHash
├── qualityStatus
├── sourceRevision
├── createdAt
└── immutable
```

---

# 8. Why Revision Is Mandatory

如果历史数据后来：

```text
补 Gap
纠错
重新导入
修改 source
```

旧 Backtest 不能悄悄指向新数据。

必须：

```text
Revision 1 → immutable
Revision 2 → new immutable revision
```

---

# 9. Dataset Status

建议：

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

Revision 可进入正式 Backtest。

---

# 10. Dataset vs Revision

`HistoricalDataset` 是逻辑集合。

`DatasetRevision` 是实际可执行输入。

BacktestRun 必须引用：

```text
datasetRevisionId
```

而不是只引用 datasetId。

---

# 11. Data Source

V1 可支持：

```text
BINANCE_REST
QSP_MARKET_STORE
IMPORTED
```

但最终统一转换为 QSP：

```text
MarketKline
```

语义。

---

# 12. No Binance DTO in Backtest

Backtest 不消费：

```text
BinanceKlineDto
```

而消费标准：

```text
HistoricalKline / MarketKline projection
```

---

# 13. Required Kline Fields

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
closed
source
revision
```

与 Market Domain 对齐。

---

# 14. Closed Data Only

正式 Historical Dataset 中用于策略回放的 Kline 必须：

```text
closed = true
```

不接受历史“正在形成”的 candle。

---

# 15. Dataset Range

明确：

```text
startTime
endTime
```

语义推荐：

```text
evaluation start inclusive
evaluation end inclusive
```

但数据文件还可能包含：

```text
warm-up prefix
```

---

# 16. Warm-Up Range

Indicator 需要历史窗口。

例如：

```text
EMA 200
```

如果正式评价从：

```text
2026-01-01
```

开始，Dataset 必须能提供更早数据用于 warm-up。

因此区分：

```text
warmupStartTime
evaluationStartTime
evaluationEndTime
```

---

# 17. Warm-Up Is Not Evaluation

Warm-up Kline：

```text
updates indicators/signal baseline as required
```

但默认：

```text
no performance metrics
no new trading before evaluationStart
```

---

# 18. Warm-Up Trading

V1 禁止：

```text
open Position during warm-up
```

避免起始资本状态依赖隐藏交易。

---

# 19. Signal Baseline During Warm-Up

为了避免 evaluationStart 第一个 GREEN 被错误解释为新 Edge，推荐：

```text
warm-up can establish SignalState baseline
```

但：

```text
warm-up edges do not create TradingIntent
```

---

# 20. First Evaluation Bar

进入：

```text
evaluationStartTime
```

后，Signal Edge 使用 warm-up 已建立的 previous state。

这比“每次 Backtest 从 UNKNOWN 开始”更符合连续市场语义。

---

# 21. Explicit Alternative

若实验希望：

```text
evaluation start resets signal baseline
```

必须成为 Backtest/Signal initialization policy 的显式配置。

V1 默认：

```text
WARMUP_ESTABLISHES_BASELINE
```

---

# 22. Dataset Ordering

唯一正式顺序：

```text
symbol
interval
openTime ASC
```

单 Symbol/Interval V1 下即：

```text
openTime ASC
```

---

# 23. Duplicate Kline

同一：

```text
symbol + interval + openTime
```

不能在 DatasetRevision 中出现两条有效记录。

发现重复：

```text
INVALID
```

或在 Dataset build 阶段按明确规则 resolve 后再 freeze。

---

# 24. Gap Detection

对于固定 interval：

```text
next.openTime
=
current.openTime + interval
```

否则：

```text
GAP_DETECTED
```

---

# 25. Gap Policy

正式 Backtest 默认：

```text
FAIL_ON_GAP
```

即 DatasetRevision 不进入 READY。

原因：

```text
silent gaps distort indicators/signals
```

---

# 26. Optional Gap Policy

未来研究可支持：

```text
ALLOW_GAP_WITH_MARKER
```

但不能自动生成假 Kline。

V1 不做：

```text
forward-fill OHLC
zero-volume synthetic candle
```

---

# 27. Data Quality

建议 Dataset Quality：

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

# 28. OHLC Validation

至少：

```text
high >= open
high >= close
low <= open
low <= close
high >= low
```

价格：

```text
> 0
```

---

# 29. Volume Validation

V1：

```text
baseVolume >= 0
quoteVolume >= 0
tradeCount >= 0
takerBuyBaseVolume >= 0
takerBuyQuoteVolume >= 0
```

并检查明显不可能：

```text
takerBuyBaseVolume > baseVolume
```

时标记 inconsistent。

---

# 30. Time Validation

至少：

```text
openTime < closeTime
```

且符合 Interval 边界。

禁止：

```text
duplicate
reverse chronology
overlap
```

---

# 31. UTC

所有 Dataset 时间使用：

```text
Instant / UTC
```

不要把系统本地时区写入数据语义。

---

# 32. Dataset Freeze

Revision 从：

```text
DRAFT
```

进入：

```text
READY
```

前必须：

```text
validate
canonicalize
hash
freeze
```

READY 后内容不可修改。

---

# 33. Canonicalization

Hash 前必须确定：

```text
field order
decimal representation
timestamp representation
record order
null representation
encoding
```

否则同一数据可能产生不同 Hash。

---

# 34. Decimal Canonicalization

例如：

```text
100.0
100.00
```

经济值相同。

Canonical format 必须规定如何表示 BigDecimal，避免无意义 Hash 差异。

---

# 35. Data Hash

推荐：

```text
SHA-256
```

覆盖：

```text
canonical ordered Kline records
```

---

# 36. Manifest Hash

Manifest 包含：

```text
dataset identity
revision
symbol
interval
range
record count
quality policy
source metadata
data hash
schema version
```

再生成：

```text
manifestHash
```

---

# 37. Hash Purpose

Hash 用于：

```text
reproducibility
corruption detection
run audit
```

不是安全签名。

---

# 38. Source Revision

若 Dataset 从：

```text
market_kline
```

构建，应记录足够来源：

```text
sourceType
sourceRevision / extraction marker
build query version
```

---

# 39. Dataset Storage Strategy

V1 推荐复用 PostgreSQL `market_kline` 数据，同时建立：

```text
dataset revision membership / manifest
```

而不是复制所有 Kline。

但前提是历史 `market_kline` 行不会被静默覆盖破坏旧 Revision。

---

# 40. Immutable Data Problem

如果 `market_kline` 会因纠错 Upsert：

```text
same key, changed OHLC
```

仅保存查询范围不足以复现旧 Backtest。

---

# 41. V1 Safe Recommendation

正式 DatasetRevision 应保存不可变成员事实。

可选实现：

```text
historical_dataset_revision
historical_dataset_kline
```

其中 Dataset Kline 是 freeze 时复制的不可变 projection。

---

# 42. Why Copy Is Acceptable

V1 BTCUSDT 15m 数据规模可控。

相比节省少量存储，更重要的是：

```text
reproducibility
immutability
auditability
```

---

# 43. Future Optimization

未来可使用：

```text
content-addressed chunks
Parquet/object storage
partitioned historical store
```

但不应改变 DatasetRevision 语义。

---

# 44. Persistence Tables

建议：

```text
historical_dataset
historical_dataset_revision
historical_dataset_kline
```

---

# 45. historical_dataset

建议：

```text
id UUID PK
name VARCHAR NOT NULL
description TEXT NULL
source_type VARCHAR NOT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
status VARCHAR NOT NULL
current_revision_id UUID NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

---

# 46. historical_dataset_revision

建议：

```text
id UUID PK
dataset_id UUID NOT NULL
revision INTEGER NOT NULL
schema_version INTEGER NOT NULL
warmup_start_time TIMESTAMPTZ NOT NULL
evaluation_start_time TIMESTAMPTZ NOT NULL
evaluation_end_time TIMESTAMPTZ NOT NULL
record_count BIGINT NOT NULL
first_open_time TIMESTAMPTZ NOT NULL
last_open_time TIMESTAMPTZ NOT NULL
data_hash VARCHAR NOT NULL
manifest_hash VARCHAR NOT NULL
quality_status VARCHAR NOT NULL
quality_report_json JSONB NOT NULL
source_revision VARCHAR NULL
created_at TIMESTAMPTZ NOT NULL
```

Unique：

```text
(dataset_id, revision)
```

---

# 47. historical_dataset_kline

建议：

```text
dataset_revision_id UUID NOT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
open_time TIMESTAMPTZ NOT NULL
close_time TIMESTAMPTZ NOT NULL
open_price NUMERIC NOT NULL
high_price NUMERIC NOT NULL
low_price NUMERIC NOT NULL
close_price NUMERIC NOT NULL
base_volume NUMERIC NOT NULL
quote_volume NUMERIC NOT NULL
trade_count BIGINT NOT NULL
taker_buy_base_volume NUMERIC NOT NULL
taker_buy_quote_volume NUMERIC NOT NULL
source VARCHAR NOT NULL
source_revision VARCHAR NULL
PRIMARY KEY(dataset_revision_id, symbol, interval, open_time)
```

---

# 48. Indexes

至少：

```text
(dataset_revision_id, open_time)
(dataset_id, revision)
```

V1 单 Symbol Dataset 不需要过度索引。

---

# 49. Dataset Build Service

建议：

```text
HistoricalDatasetBuilder
```

职责：

```text
load source records
canonicalize
validate
detect gap/duplicate
freeze revision
calculate hashes
persist immutable dataset
```

---

# 50. Dataset Reader

建议 Public API：

```java
public interface HistoricalDatasetReader {
    HistoricalDatasetManifest manifest(UUID datasetRevisionId);

    Stream<HistoricalKline> stream(
        UUID datasetRevisionId,
        Instant fromInclusive,
        Instant toInclusive
    );
}
```

实际接口可避免 Java Stream 跨事务问题，使用 Iterator/Page/Cursor。

---

# 51. Streaming Requirement

Backtest 不应：

```text
load years of Klines into one giant List
```

V1 数据量虽小，也应支持：

```text
ordered cursor/page streaming
```

---

# 52. Stable Read

Dataset READY 后读取必须：

```text
stable
ordered
immutable
```

同 revision 重读得到同一业务数据序列。

---

# 53. Replay Clock

统一 QSP 时间接口：

```java
public interface QspClock {
    Instant now();
}
```

已有：

```text
SystemQspClock
FixedQspClock
ReplayQspClock
```

---

# 54. ReplayQspClock Purpose

Backtest 中：

```text
QspClock.now()
```

必须返回：

```text
replay time
```

而不是机器真实时间。

---

# 55. Replay Time Source

对于 Closed-Kline replay，推荐：

```text
ReplayQspClock.currentTime = kline.closeTime
```

当该 Kline 被正式发布为 Closed event 时。

---

# 56. Why closeTime

策略在：

```text
Kline closed
```

后才知道完整 OHLCV。

因此正式可见时点是：

```text
closeTime
```

而不是 openTime。

---

# 57. Event Time

Kline 自带：

```text
openTime
closeTime
```

这是：

```text
Event Time
```

---

# 58. Processing Time

Backtest 的 Processing Time 是模拟的：

```text
ReplayQspClock
```

而不是 wall clock。

---

# 59. Event-Time Discipline

每处理 Kline N：

```text
advance ReplayClock to N.closeTime
→ publish/process N
```

不能先把 Clock 跳到未来 N+1 再处理 N。

---

# 60. Monotonic Clock

ReplayQspClock：

```text
never moves backward
```

如果尝试：

```text
advanceTo(time < current)
```

必须拒绝。

---

# 61. Clock Initialization

Run 开始：

```text
ReplayClock
```

可初始化到：

```text
warmup first Kline closeTime
```

或明确 run start。

V1 推荐第一条实际 replay record 的 closeTime。

---

# 62. Clock API

建议：

```java
public final class ReplayQspClock implements QspClock {
    Instant now();
    void advanceTo(Instant eventTime);
}
```

`advanceTo` 只由 Backtest orchestration 控制。

Strategy Runtime 不能调用。

---

# 63. Thread Safety

一个 Backtest Run：

```text
one logical ReplayClock
```

不要多个并发策略线程任意推进同一个 Clock。

V1 推荐单线程确定性 replay pipeline。

---

# 64. V1 Replay Concurrency

正式 V1：

```text
one BacktestRun
→ sequential Kline processing
```

多个独立 BacktestRun 可以并行。

---

# 65. Why Sequential First

15m 策略无需为单 Run 做复杂并行。

Sequential 更容易保证：

```text
determinism
Signal state ordering
Position state ordering
capital ordering
```

---

# 66. No Wall Clock in Replay Path

以下组件禁止直接：

```java
Instant.now()
System.currentTimeMillis()
```

用于业务决策：

```text
Indicator
Signal
Strategy Runtime
ExitPolicy
Eligibility
Paper/Backtest Execution
PnL
Portfolio
```

全部通过：

```text
QspClock / Event Time
```

---

# 67. UUID and Determinism

随机 UUID 可以作为数据库 identity。

但 Replay equality 不应依赖：

```text
UUID values identical
```

比较应基于：

```text
business sequence
decision content
order/fill economics
```

若未来要求 byte-identical event logs，可增加 deterministic IDs。

---

# 68. Randomness

06A 不引入随机。

未来 Execution Simulator 若需要随机：

```text
randomSeed
```

必须进入 BacktestRun definition。

---

# 69. No Look-Ahead Boundary

处理 Kline N 时，系统最多可访问：

```text
Kline <= N
```

禁止访问：

```text
N+1 onward
```

---

# 70. Dataset Reader Guard

不要把整个未来 Dataset List 直接交给：

```text
StrategyContext
IndicatorCalculator
ExitPolicy
```

Backtest Runner 逐条/窗口推进。

---

# 71. Indicator Window

Indicator Engine 可以持有：

```text
historical bars up to current asOf
```

但不能包含未来 bar。

---

# 72. Warm-Up Window

Warm-up 期间 Indicator 可以逐步建立状态。

不要在 evaluationStart 时一次性查询：

```text
future-inclusive window
```

---

# 73. Signal State

Signal State 必须按 Replay 顺序推进：

```text
warm-up state
→ evaluation state
```

不能从未来预计算整个 Signal Series 后再把结果喂给 Runtime，除非严格证明同等 no-look-ahead；V1 不这么做。

---

# 74. Market Event

Backtest 可复用：

```text
KlineClosedEvent
```

或定义语义等价 Replay Market Event。

优先复用正式 Market Domain Contract。

---

# 75. Event Source Metadata

Replay event 应标明：

```text
source = HISTORICAL_REPLAY
datasetRevisionId
backtestRunId
```

防止与 Live event 混淆。

---

# 76. No Live Event Leakage

Backtest Run 不能订阅：

```text
live market WebSocket events
```

它只消费绑定 DatasetRevision。

---

# 77. Run Isolation

每个 Backtest Run 必须隔离：

```text
ReplayClock
Signal State
Portfolio
Positions
Orders
Fills
Execution Simulator state
Metrics
```

---

# 78. Redis

Backtest correctness 不应依赖共享 Redis mutable state。

V1 推荐：

```text
run-local memory
+
PostgreSQL durable result
```

或明确 run-keyed cache。

---

# 79. Signal Scope

根据 04C：

```text
executionMode=BACKTEST
runId=backtestRunId
```

进入 Signal State scope。

---

# 80. Evaluation Key

Backtest Strategy Evaluation Key：

```text
strategyVersionId
+ symbol
+ interval
+ klineOpenTime
+ BACKTEST
+ backtestRunId
```

---

# 81. Dataset Validation Before Run

Backtest 不应边跑边发现：

```text
middle has duplicate/gap
```

正式 run 前：

```text
DatasetRevision must be READY
```

---

# 82. Run Range Subset

Backtest 可以只使用 DatasetRevision 的一个子范围。

但：

```text
requested evaluation range
```

必须位于 revision 可用范围内，且仍有足够 warm-up。

---

# 83. Effective Dataset Identity

BacktestRun 应保存：

```text
datasetRevisionId
requestedEvaluationStart
requestedEvaluationEnd
effectiveWarmupStart
```

不能只保存：

```text
BTC 2025
```

---

# 84. Warm-Up Sufficiency

根据 StrategyVersion：

```text
IndicatorRequirements
```

计算：

```text
requiredWarmupBars
```

Dataset 必须至少提供这些 bar。

---

# 85. Warm-Up Calculation

不同 Indicator 需求可取：

```text
max required history
```

并允许 calculator 声明：

```text
minimumBarsRequired(definition)
```

不要在 Backtest 硬编码：

```text
200 bars
```

---

# 86. Insufficient Warm-Up

如果不足：

正式 run 推荐：

```text
fail validation
```

而不是前几十根不断：

```text
INDICATOR_NOT_READY
```

除非用户显式研究“cold start”。

---

# 87. Cold Start Mode

未来可支持：

```text
ALLOW_INDICATOR_WARMUP_DURING_EVALUATION
```

但 V1 默认：

```text
REQUIRE_WARMUP_BEFORE_EVALUATION
```

---

# 88. Dataset Quality Report

建议：

```text
recordCount
expectedRecordCount
gapCount
duplicateCount
invalidOhlcCount
invalidVolumeCount
firstOpenTime
lastOpenTime
hash
```

---

# 89. Quality Evidence

如果 INVALID：

保存：

```text
first N issues
issue counts
```

不要把百万错误全部塞 JSON。

---

# 90. Build Failure

Dataset Build 失败时：

```text
DRAFT/INVALID
```

不能留下看起来 READY 的半份 revision。

---

# 91. Transaction Strategy

大型 Dataset 不需要一个超长事务。

可以：

```text
create DRAFT revision
batch insert
validate
hash
atomic status transition → READY
```

Backtest 只读取 READY。

---

# 92. READY Transition

READY 前最后验证：

```text
record count
range
quality
hash
immutability
```

然后一次事务更新状态。

---

# 93. READY Immutability

应用层必须拒绝：

```text
update Kline
delete Kline
append Kline
```

到 READY revision。

数据库权限/触发器是否加强可后续决定。

---

# 94. Archive

ARCHIVED 不表示删除。

已有 BacktestRun 仍必须能够读取其 revision。

---

# 95. Hard Delete

被正式 BacktestRun 引用的 DatasetRevision：

```text
must not hard delete
```

---

# 96. Dataset API

建议：

```text
CreateDatasetCommand
BuildDatasetRevisionCommand
ValidateDatasetRevisionCommand
FreezeDatasetRevisionCommand
GetDatasetManifestQuery
ListDatasetRevisionsQuery
StreamDatasetKlinesQuery
```

---

# 97. Backtest API Boundary

`backtest` 模块通过 `market`/dataset Public API 获取历史数据。

不要访问：

```text
market.internal repository
```

---

# 98. Module Placement

可选择：

```text
market.api historical dataset contracts
market.application dataset build
```

或：

```text
backtest dataset subdomain
```

V1 推荐：

```text
backtest
```

拥有 Dataset Revision，因为“冻结供实验使用的数据集”是研究/回测概念；

原始 `market_kline` 仍归 `market`。

---

# 99. Dependency Direction

推荐：

```text
backtest
→ market.api
```

用于提取原始历史 Market facts。

`market` 不依赖 `backtest`。

---

# 100. ReplayQspClock Placement

建议放在：

```text
common.time
```

接口：

```text
QspClock
```

实现：

```text
SystemQspClock
FixedQspClock
ReplayQspClock
```

`ReplayQspClock` 可由 backtest infrastructure 构造。

---

# 101. System Clock Guard Test

可通过 ArchUnit/代码扫描约束关键 Domain：

```text
no Instant.now()
no System.currentTimeMillis()
```

避免未来引入不可复现时间。

---

# 102. Dataset Query Performance

V1 15m：

```text
~35,040 bars/year/symbol
```

规模很小。

优先正确性。

但仍使用：

```text
ordered indexed reads
batch/cursor
```

避免未来扩展时重写接口。

---

# 103. Multi-Symbol Future

V1 Backtest 可先：

```text
one symbol
one interval
```

Dataset schema 不应把 BTC 写死。

未来多 Symbol replay 需要：

```text
global event-time ordering
```

另行扩展。

---

# 104. Multi-Timeframe Future

同理，V1：

```text
one primary interval
```

未来多 timeframe 必须定义：

```text
event visibility/order
```

本规格不提前复杂化。

---

# 105. Replay Event Ordering

同一 timestamp 如果未来存在多事件类型，必须有 stable tie-breaker。

V1 单 15m Kline：

```text
closeTime
then openTime
```

足够。

---

# 106. Processing Pipeline

推荐：

```text
load next HistoricalKline
→ validate belongs to run
→ ReplayClock.advanceTo(closeTime)
→ publish KlineClosedEvent
→ Indicator
→ Signal
→ Runtime
→ Trading
→ Execution Simulator
→ Portfolio
→ persist run outputs
→ next Kline
```

---

# 107. Synchronous V1 Replay

为确定性，V1 Backtest Run 推荐同一逻辑 pipeline：

```text
synchronous/sequential
```

不要让 Spring async event consumer 在同一 Run 内产生不可控竞态。

---

# 108. Production Event Compatibility

可以复用事件 contracts，但 Backtest Runner 可采用显式同步 Application orchestration。

不要为了“和 Live 一模一样”牺牲 deterministic ordering。

共享的是：

```text
business components
```

不是必须共享所有线程模型。

---

# 109. Dataset Provenance

Manifest 至少记录：

```text
sourceType
sourceSymbol
sourceInterval
sourceRange
buildTime
builderVersion
schemaVersion
dataHash
```

---

# 110. Builder Version

建议：

```text
builderVersion
```

因为 canonicalization/validation 代码未来可能变化。

---

# 111. Runtime Code Revision

06A 不负责生成，但 BacktestRun 后续必须记录：

```text
git commit / build revision
```

与 DatasetRevision 分开。

---

# 112. Observability

建议 metrics：

```text
qsp.backtest.dataset.build.count
qsp.backtest.dataset.validation.failures
qsp.backtest.dataset.records
qsp.backtest.replay.events
qsp.backtest.replay.clock.violations
```

---

# 113. Metric Cardinality

不要用：

```text
datasetRevisionId
backtestRunId
```

作为高基数普通 metric tag。

日志可记录。

---

# 114. Structured Logs

关键字段：

```text
datasetId
datasetRevisionId
revision
symbol
interval
dataHash
backtestRunId
eventOpenTime
eventCloseTime
replayTime
```

---

# 115. Error Codes

建议：

```text
DATASET_NOT_FOUND
DATASET_REVISION_NOT_FOUND
DATASET_REVISION_NOT_READY
DATASET_RANGE_INVALID
DATASET_WARMUP_INSUFFICIENT
DATASET_GAP_DETECTED
DATASET_DUPLICATE_KLINE
DATASET_INVALID_OHLC
DATASET_INVALID_VOLUME
DATASET_HASH_MISMATCH
DATASET_IMMUTABLE
REPLAY_CLOCK_BACKWARD_MOVE
REPLAY_EVENT_OUT_OF_ORDER
REPLAY_FUTURE_DATA_ACCESS
```

---

# 116. Unit Tests — Dataset

至少：

```text
valid dataset
duplicate openTime
gap
invalid OHLC
negative volume
invalid taker buy volume
range
canonical hash
immutable READY revision
```

---

# 117. Hash Determinism Test

同一业务数据：

```text
same order
same canonical decimal semantics
```

重复 build/hash：

```text
same dataHash
```

---

# 118. Revision Test

Revision 1 READY。

修改一条历史 Kline 后构建：

```text
Revision 2
```

断言：

```text
Revision 1 unchanged
Revision 2 different hash
```

---

# 119. Gap Test

15m：

```text
10:00
10:15
10:45
```

必须检测缺：

```text
10:30
```

正式 V1 Revision：

```text
not READY
```

---

# 120. Warm-Up Test

Strategy 最大需求：

```text
200 bars
```

evaluationStart 前只有：

```text
199
```

run validation：

```text
DATASET_WARMUP_INSUFFICIENT
```

---

# 121. Warm-Up Baseline Test

Warm-up 最后 Signal：

```text
RED
```

Evaluation first bar：

```text
GREEN
```

应产生：

```text
BUY_TRIGGER
```

而不是当成 first observation baseline。

---

# 122. Warm-Up No Trade Test

Warm-up 中即使出现：

```text
RED → GREEN
```

也不得创建：

```text
TradingIntent
```

---

# 123. Replay Clock Test

Kline close：

```text
10:15
10:30
10:45
```

每次 Strategy evaluation：

```text
QspClock.now()
```

必须分别等于对应 replay time。

---

# 124. Backward Clock Test

当前：

```text
10:30
```

尝试：

```text
advanceTo(10:15)
```

必须失败：

```text
REPLAY_CLOCK_BACKWARD_MOVE
```

---

# 125. No Wall Clock Test

Backtest 使用真实机器在：

```text
2026
2030
```

执行同一 Dataset，不应因 wall-clock 时间产生不同业务结果。

---

# 126. No Look-Ahead Test

处理 Kline N 时，故意把 N+1 设成极端价格。

断言：

```text
N decision unchanged
```

---

# 127. Run Isolation Test

Run A/B 同 Dataset。

A 的：

```text
Signal state
Portfolio
ReplayClock
```

变化不影响 B。

---

# 128. Streaming Test

Dataset Reader 按：

```text
openTime ASC
```

稳定返回。

分页边界不能：

```text
duplicate
skip
reorder
```

---

# 129. Restart Consideration

06C 将定义 Backtest Run 是否支持 checkpoint/resume。

06A 要保证：

```text
dataset immutable
```

使重头 replay 永远可行。

---

# 130. Persistence Integration Tests

PostgreSQL Testcontainers：

```text
dataset/revision
unique revision
immutable read
ordered kline
NUMERIC precision
hash metadata
range query
```

---

# 131. Architecture Test

必须保证：

```text
backtest
```

不访问：

```text
market.internal
strategy.internal
trading.internal
portfolio.internal
```

只通过 Public API/Runtime contracts。

---

# 132. Implementation Tasks

## Task 1 — Define HistoricalDataset

实现：

```text
HistoricalDataset
DatasetStatus
```

## Task 2 — Define DatasetRevision

实现 immutable revision / manifest / quality report。

## Task 3 — Implement Dataset Builder

从 Market Public API 提取并冻结历史数据。

## Task 4 — Implement Dataset Validation

包括：

```text
ordering
duplicate
gap
OHLC
volume
time
```

## Task 5 — Implement Canonical Hash

SHA-256 + deterministic serialization。

## Task 6 — Implement Dataset Persistence

Flyway + jOOQ：

```text
historical_dataset
historical_dataset_revision
historical_dataset_kline
```

## Task 7 — Implement Dataset Reader

支持 ordered streaming/cursor。

## Task 8 — Implement ReplayQspClock

支持：

```text
now
advanceTo
monotonic guard
```

## Task 9 — Implement Warm-Up Validation

基于 IndicatorRequirements 计算 required bars。

## Task 10 — Add Tests

覆盖：

```text
revision
hash
quality
warm-up
baseline
clock
look-ahead
isolation
streaming
architecture
```

---

# 133. Acceptance Criteria

完成本规格后必须满足：

1. Historical Dataset 是显式领域概念。
2. Dataset 与 DatasetRevision 分离。
3. Backtest 引用 datasetRevisionId。
4. READY Revision immutable。
5. 数据变化创建新 Revision。
6. Revision 有 dataHash。
7. Revision 有 manifestHash。
8. 使用 deterministic canonical serialization。
9. Decimal canonicalization 明确。
10. Dataset 使用标准 MarketKline 语义。
11. Binance DTO 不进入 Backtest Domain。
12. 正式 Dataset 只包含 closed Kline。
13. evaluation range 明确。
14. warm-up range 与 evaluation range 分离。
15. Warm-up 默认不交易。
16. Warm-up 可建立 Signal baseline。
17. Evaluation first bar 可基于 warm-up state 产生 Edge。
18. Dataset Kline 按 openTime ASC。
19. Duplicate Kline 被检测。
20. Gap 被检测。
21. V1 默认 FAIL_ON_GAP。
22. V1 不自动生成假 Kline。
23. OHLC 被验证。
24. Volume 被验证。
25. Taker Buy volume 有一致性验证。
26. Time 使用 UTC/Instant。
27. READY 前执行完整 validation。
28. READY 后禁止修改 Kline。
29. 被 Run 引用的 Revision 不 hard delete。
30. V1 正式 Revision 保存不可变 Kline projection。
31. Dataset Reader 支持有序流式读取。
32. Reader 不要求整段数据加载内存。
33. ReplayQspClock 实现 QspClock。
34. Replay Clock 不读取真实 wall clock。
35. Closed Kline replay 时 clock 推进到 closeTime。
36. Replay Clock 单调不后退。
37. Strategy Runtime 无权推进 Replay Clock。
38. V1 单 Run sequential replay。
39. 多 Run 可以并行且彼此隔离。
40. Backtest 业务路径禁止直接 Instant.now()。
41. Kline N 处理时不可访问 N+1。
42. Indicator Window 不包含未来数据。
43. Signal State 按 replay 顺序推进。
44. Backtest 不订阅 Live WebSocket 事件。
45. Replay event 带 datasetRevisionId/runId。
46. Signal state scope 包含 BACKTEST + runId。
47. Evaluation key 包含 BACKTEST + runId。
48. 正式 Run 只使用 READY Revision。
49. Run 子范围必须位于 Revision 范围。
50. Warm-Up bars 从 IndicatorRequirements 推导。
51. Warm-Up 不硬编码固定 200。
52. V1 默认 evaluation 前 warm-up 足够。
53. Insufficient warm-up 阻止正式 Run。
54. Dataset Quality Report 可审计。
55. Build 失败不会留下 READY 半成品。
56. Dataset provenance 可追踪。
57. Dataset builderVersion 被记录。
58. Hash Determinism Test 通过。
59. Revision Immutability Test 通过。
60. Gap Test 通过。
61. Warm-Up Sufficiency Test 通过。
62. Warm-Up Baseline Test 通过。
63. Warm-Up No Trade Test 通过。
64. Replay Clock Test 通过。
65. Backward Clock Test 通过。
66. No Wall Clock Test 通过。
67. No Look-Ahead Test 通过。
68. Run Isolation Test 通过。
69. Streaming Test 通过。
70. PostgreSQL Testcontainers 测试通过。
71. Spring Modulith Architecture Test 通过。
72. `mvn test` / `mvn verify` 通过。

---

# 134. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

HistoricalDataset:
- ...

DatasetRevision:
- ...

Dataset validation:
- ...

Canonical hashing:
- ...

Dataset persistence:
- ...

Dataset reader:
- ...

Warm-up:
- ...

ReplayQspClock:
- ...

No-look-ahead safeguards:
- ...

Run isolation contracts:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-06B:
- Backtest Execution Simulator
- fee/slippage/fill assumptions

Deferred to QSP-06C:
- BacktestRun orchestration
- deterministic run identity
- run lifecycle
- checkpoint/restart policy

Deferred to QSP-06D:
- metrics
- evaluator
- performance reports

TODO:
- ...

Blockers:
- ...
```

---

# 135. Final Constraint

任何正式 Backtest 都必须能够唯一回答：

```text
Which StrategyVersion?
Which StrategyConfigSnapshot?
Which Runtime Code Revision?
Which DatasetRevision?
Which exact data range?
Which warm-up range?
Which Replay Clock semantics?
```

历史数据不能被视为：

```text
“数据库里现在查到的 BTC Kline”
```

而必须是：

```text
immutable HistoricalDatasetRevision
```

回放时间也不能是：

```text
machine wall clock
```

而必须由：

```text
ReplayQspClock
```

严格推进。

正式回放顺序：

```text
Historical Kline N
→ advance clock to N.closeTime
→ expose only data <= N
→ Indicator
→ Signal
→ Strategy Runtime
→ Trading
→ Execution
→ Portfolio
→ next Kline
```

任何组件在 Kline N 的决策中看到 N+1，都构成 Look-Ahead Bias，该 Backtest 结果无效。

因此，**不可变 Dataset + Replay Clock + No-Look-Ahead** 是 QSP 后续所有 Backtest、Experiment、Walk-Forward 与 AI Strategy Evolution 可信度的基础。
