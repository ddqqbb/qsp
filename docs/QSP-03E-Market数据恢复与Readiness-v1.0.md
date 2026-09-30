# QSP-03E Market 数据恢复与 Readiness v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `market`  
> **Capability**: Recovery / Gap Fill / Reconciliation / Readiness  
> **Backend**: `unx`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03B-Binance行情网关-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`

---

# 1. Objective

本文件定义 QSP Market 模块在：

```text
Application Startup
WebSocket Disconnect
WebSocket Reconnect
Missing Kline
Stale Market Data
REST Recovery
Closed Kline Conflict
```

情况下如何恢复到可信状态。

核心目标不是：

```text
WebSocket connected
```

而是：

> QSP 能够证明当前用于正式策略的 Closed Kline 序列足够连续、足够新，并且已经完成必要的数据补偿与 reconciliation。

只有达到该条件，Market 才可以：

```text
MarketReadiness = READY
```

并允许新的 Live Closed Kline 继续进入正式策略链。

---

# 2. Scope

本规格包含：

```text
Market recovery state machine
Startup initialization
Gap detection
Freshness detection
REST gap fill
Reconciliation
Live boundary
Recovery processing policy
MarketDataQuality transitions
MarketReadiness transitions
Reconnect handling
No-live-buy safety during recovery
Recovery idempotency
Failure/retry
Observability
Tests
```

---

# 3. Non-Goals

本规格不负责：

```text
Indicator calculation
Signal generation
Strategy Runtime implementation
TradeEligibility full implementation
Account reconciliation
Order reconciliation
Paper execution
Backtest replay
```

本规格只建立 Market 的可信度和恢复边界。

---

# 4. Fundamental Rule

必须始终保持：

```text
CONNECTED != READY
```

WebSocket 连接成功只能说明：

```text
transport is connected
```

不能证明：

```text
historical Kline is continuous
latest closed candle is current
recovery is complete
data is consistent
```

---

# 5. Recovery State Machine

Market runtime 至少表达：

```text
STARTING
CONNECTING
INITIALIZING
READY
DISCONNECTED
RECONNECTING
BACKFILLING
RECONCILING
DEGRADED
FAILED
```

推荐正常启动链：

```text
STARTING
→ CONNECTING
→ INITIALIZING
→ BACKFILLING if needed
→ RECONCILING
→ READY
```

断线：

```text
READY
→ DISCONNECTED
→ RECONNECTING
→ BACKFILLING
→ RECONCILING
→ READY
```

---

# 6. State Ownership

Recovery State 属于：

```text
market.application/runtime
```

不是：

```text
MarketKline
```

不要在每根 Candle 上保存：

```text
systemRecoveryState
```

---

# 7. MarketDataQuality

统一使用 03A 定义的质量状态。

至少：

```text
UNKNOWN
HEALTHY
STALE
GAP_DETECTED
RECOVERING
INCONSISTENT
```

典型对应：

```text
STARTING      → UNKNOWN
BACKFILLING   → RECOVERING
GAP detected  → GAP_DETECTED
conflict      → INCONSISTENT
READY         → HEALTHY
```

---

# 8. MarketReadiness

建议：

```text
NOT_READY
READY
DEGRADED
```

V1 Live 新交易安全原则：

```text
only READY permits new live strategy progression
```

`DEGRADED` 默认不允许新的 Live BUY。

后续是否允许在 DEGRADED 下管理已有仓位，由 Trading Safety 规格决定。

---

# 9. Readiness Is Derived

Readiness 不应被任意代码：

```java
setReady(true);
```

建议通过明确评估器：

```text
MarketReadinessEvaluator
```

根据：

```text
connection
data quality
recovery state
latest closed kline
freshness
gap status
conflict status
```

计算。

---

# 10. Startup Safety

应用刚启动：

```text
MarketReadiness = NOT_READY
MarketDataQuality = UNKNOWN
```

禁止：

```text
application started
→ READY
```

必须先完成初始化检查。

---

# 11. Startup Initialization

V1 对每个配置的：

```text
symbol + interval
```

至少执行：

```text
1. establish/prepare WebSocket connection
2. query persisted latest CLOSED Kline
3. determine expected recent closed boundary
4. REST query recent closed Klines as needed
5. detect missing interval(s)
6. persist recovery Klines with RECOVERY policy
7. reconcile overlap
8. establish live boundary
9. enter READY
```

具体先连 WebSocket 还是先 REST 可以根据避免窗口丢失的实现策略调整，但必须证明没有恢复盲区。

---

# 12. Recovery Race Window

经典风险：

```text
REST sync completes
        ↓
before WebSocket active
        ↓
new candle closes
```

可能丢失。

因此启动/重连设计必须处理：

```text
REST ↔ WebSocket overlap
```

推荐：

```text
connect stream
→ buffer/accept messages without live strategy progression
→ REST reconcile
→ process buffered/current facts
→ establish live boundary
→ READY
```

也可以采用其他可证明无 Gap 的方案。

---

# 13. No Strategy During Initialization

INITIALIZING / BACKFILLING / RECONCILING 时：

```text
Market data may be persisted
```

但默认不得把历史补数当成新的 Live Trading opportunity。

使用：

```text
KlineProcessingPolicy.RECOVERY
```

---

# 14. Expected Kline Sequence

对固定 Interval：

```text
previous.openTime + interval.duration
= next expected openTime
```

例如 15m：

```text
12:00
12:15
12:30
12:45
```

Gap Detector 使用 UTC Market Time。

禁止使用浏览器时区或服务器本地时区。

---

# 15. Gap Definition

对于已确认 CLOSED 序列，如果：

```text
next.openTime > previous.openTime + interval
```

则存在 Gap。

例如：

```text
12:00 CLOSED
12:30 CLOSED
```

15m interval：

```text
missing 12:15
```

---

# 16. Duplicate Is Not Gap

序列：

```text
12:00
12:00 duplicate
12:15
```

不构成 Gap。

先按自然键去重/读取持久化事实，再检测连续性。

---

# 17. OPEN Does Not Fill Closed Gap

如果数据库：

```text
12:00 CLOSED
12:15 OPEN
12:30 CLOSED
```

不能把 12:15 OPEN 视为已完成的 Closed 历史连续性。

正式历史完整性检查以：

```text
CLOSED
```

为准。

---

# 18. Freshness

即使没有内部 Gap，也可能：

```text
latest CLOSED = 2 hours ago
```

因此还需要 Freshness。

概念：

```text
latest expected closed boundary
-
latest persisted closed boundary
```

超过允许 tolerance：

```text
STALE
```

---

# 19. Freshness Tolerance

必须配置化或按 Interval 统一计算。

不要在多个类硬编码：

```text
16 minutes
```

建议配置：

```text
allowedCloseDelay
```

或：

```text
interval-based grace period
```

V1 默认值由部署配置决定。

---

# 20. Expected Closed Boundary

计算“当前应该已经 Closed 到哪一根”时：

- 使用 `QspClock` 获取当前 Processing Time；
- 按 UTC interval boundary 计算；
- 留出 configured exchange close grace；
- 不把尚处于允许延迟窗口的 Candle 判定为缺失。

---

# 21. QspClock

所有：

```text
now
freshness
recovery timeout
retry schedule
```

必须使用：

```text
QspClock
```

这样可以测试。

不要在 Recovery 核心逻辑直接：

```java
Instant.now()
```

---

# 22. Gap Detector

建议：

```text
MarketGapDetector
```

输入：

```text
symbol
interval
closed Kline range
expected boundary
```

输出：

```text
MarketGapReport
```

例如：

```text
missingRanges
latestClosed
expectedLatestClosed
stale
```

---

# 23. Missing Range

不要为每根缺失 Candle 都立即单独发 REST。

应将连续缺口合并：

```text
12:15
12:30
12:45
```

成为：

```text
[12:15, 13:00)
```

然后按 Binance REST limit 分页。

---

# 24. REST Recovery

Gap Fill 使用 03B：

```text
MarketHistoryGateway
```

流程：

```text
Gap Report
→ bounded REST query
→ normalize MarketKline
→ ProcessMarketKlineUseCase(RECOVERY)
→ re-run continuity check
```

禁止 Recovery 直接 SQL insert 绕过 03C/03D 的 invariant。

---

# 25. Recovery Must Be Idempotent

同一个缺口重复执行 Recovery：

```text
first run
second run
restart after partial completion
```

最终结果必须一致。

依赖：

```text
natural unique key
atomic upsert
duplicate CLOSED handling
```

---

# 26. Recovery Pagination

如果 Gap 超过单次 REST limit：

```text
page 1
persist
page 2
persist
...
```

每页必须有明确推进 cursor。

禁止：

```text
while response not empty
```

但 cursor 没变化造成死循环。

---

# 27. Recovery Bounds

Recovery 必须有安全边界，例如：

```text
max pages per run
max lookback duration
request timeout
overall recovery timeout
```

如果启动时数据库为空，可以使用配置化：

```text
initial history lookback
```

而不是拉取 Binance 全部历史。

---

# 28. Initial History Lookback

V1 为 Indicator Warm-Up 和近期策略运行，需要一定历史 Kline。

具体最小数量最终由：

```text
Strategy IndicatorRequirements
```

决定。

Market 层应支持配置：

```text
minimum bootstrap bars
```

或明确时间窗口。

不要把：

```text
EMA 21
RSI 14
```

硬编码进 Recovery。

---

# 29. Warm-Up Separation

Market Recovery 负责：

```text
data continuity
```

Indicator Engine 负责：

```text
indicator warm-up sufficiency
```

因此即使 Market READY：

```text
Indicator may still be NOT_READY
```

Strategy Runtime 后续返回：

```text
SKIP / INDICATOR_NOT_READY
```

不要把两个 Ready 概念混在一起。

---

# 30. Reconciliation

Recovery 不只是“补不存在的 Kline”。

还必须比较 overlap 区域。

例如：

```text
local latest closed
REST latest closed
WebSocket closed
```

对于相同 KlineKey：

```text
same facts → consistent
different facts → conflict
```

---

# 31. Reconciliation Window

建议每次 startup/reconnect 对最近少量 Closed Kline 做 overlap reconciliation。

例如配置：

```text
reconciliation-bars
```

不要只检查最后一根。

这样可以发现断线边界附近的数据异常。

---

# 32. Conflict

如果 REST 与已持久化 CLOSED 数据冲突：

```text
MarketDataQuality = INCONSISTENT
MarketReadiness = NOT_READY / DEGRADED
```

V1 不自动覆盖正式 CLOSED 数据。

必须：

```text
log
metric
record conflict context
```

后续可设计人工/自动修复。

---

# 33. No Silent Repair

禁止：

```text
REST says different
→ overwrite DB
→ continue READY
```

因为这会让历史 Strategy Decision 的输入发生静默变化。

如果未来允许修订，需要：

```text
revision
audit
affected-run analysis
```

单独设计。

---

# 34. WebSocket Disconnect

连接断开时：

```text
connection = DISCONNECTED
recovery state = DISCONNECTED
readiness = NOT_READY
```

或按统一 evaluator 得出不可进行新 Live progression 的状态。

不要继续假装：

```text
READY
```

---

# 35. Existing Position Safety

Market NOT_READY 主要意味着：

```text
do not create new live decisions from untrusted market progression
```

已有仓位不能因此从系统消失。

Trading 模块后续必须继续保留 Position。

是否允许某些紧急退出动作属于 Trading Safety，不在 Market 中实现。

---

# 36. Reconnect

断线后：

```text
RECONNECTING
```

03B Gateway 自动重连。

连接成功后：

```text
BACKFILLING
```

而不是立即：

```text
READY
```

---

# 37. Reconnect Recovery

步骤：

```text
WebSocket connected
→ determine last trusted CLOSED
→ determine current expected CLOSED
→ REST overlap/gap query
→ persist RECOVERY
→ reconcile
→ process buffered stream facts
→ continuity check
→ freshness check
→ establish live boundary
→ READY
```

---

# 38. Live Boundary

Recovery 完成后保存 Runtime：

```text
lastTrustedClosedKlineKey
```

例如：

```text
BTCUSDT / 15m / 12:45
```

下一根：

```text
13:00
```

首次正常 CLOSED 才作为新的 Live progression。

---

# 39. Boundary Persistence

V1 `lastTrustedClosedKlineKey` 可以是可重建 runtime state。

不一定需要独立永久表。

因为可从：

```text
market_kline
+
current reconciliation
```

重建。

如果后续需要更强审计，再增加 recovery run table。

---

# 40. Buffered WebSocket Messages

在 BACKFILLING / RECONCILING 时收到 WebSocket Kline：

可以：

```text
buffer bounded
```

或立即：

```text
persist with non-live policy
```

推荐后者尽量减少内存状态：

```text
process as RECOVERY/INITIALIZATION
```

然后最终 reconcile。

但必须防止它直接产生 Live Strategy Event。

---

# 41. Buffer Safety

如果实现内存 Buffer：

- 必须有界；
- overflow 必须显式失败/降级；
- 不能静默 drop CLOSED；
- shutdown/restart 后仍依赖 REST 恢复。

因此 V1 不建议构建复杂大 Buffer。

---

# 42. Ready Transition

只有全部满足时才能 READY：

```text
WebSocket connection acceptable
no unresolved gap
latest CLOSED fresh enough
no unresolved closed conflict
recovery complete
reconciliation complete
live boundary established
```

---

# 43. Ready Evaluation Result

建议返回：

```text
MarketReadinessAssessment
├── readiness
├── quality
├── reasons
├── latestClosedKline
├── expectedClosedBoundary
└── assessedAt
```

Reasons 使用结构化代码。

---

# 44. Readiness Reason Codes

建议至少：

```text
MARKET_STARTING
MARKET_CONNECTING
MARKET_DISCONNECTED
MARKET_RECONNECTING
MARKET_INITIALIZING
MARKET_GAP_DETECTED
MARKET_BACKFILLING
MARKET_RECONCILING
MARKET_DATA_STALE
MARKET_DATA_INCONSISTENT
MARKET_NO_CLOSED_KLINE
MARKET_READY
RECOVERY_TIMEOUT
RECOVERY_FAILED
```

---

# 45. Market Status Query

03A Public Status API 应可以返回：

```text
symbol
interval
connectionState
recoveryState
dataQuality
readiness
reasonCodes
latestClosedKlineOpenTime
latestClosedKlineCloseTime
expectedClosedBoundary
lastMessageReceivedAt
lastRecoveryStartedAt
lastRecoveryCompletedAt
assessedAt
```

供：

```text
System Status UI
Dashboard
Trading Eligibility
```

使用。

---

# 46. No Direct Trading Dependency

Market Status API 可以被 Trading 查询。

但 Market 不调用：

```text
TradingService
```

来阻止下单。

TradeEligibility 后续检查：

```text
marketReadiness == READY
```

---

# 47. No Live Buy During Recovery

这是 V1 强制安全规则：

```text
INITIALIZING
BACKFILLING
RECONCILING
DISCONNECTED
RECONNECTING
```

期间不得因为补回历史 Kline 产生新的 Live BUY。

后续 Trading 还会再次检查 Readiness。

因此形成双层保护：

```text
Market event gate
+
TradeEligibility
```

---

# 48. No Historical Event Burst

恢复：

```text
10 missing candles
```

后，不得把 10 个历史 Closed Kline 当作 10 个“刚刚发生”的 Live Event 连续灌给生产 Strategy。

Backtest/Replay 有自己的时间推进机制。

---

# 49. Recovery Retry

REST 临时失败：

```text
timeout
5xx
429
```

允许重试。

使用受控：

```text
backoff
max attempts / timeout
```

不要永久卡住启动线程。

---

# 50. Recovery Failure

超过恢复策略：

```text
recoveryState = FAILED
quality != HEALTHY
readiness = NOT_READY
```

系统其他模块仍可启动。

不要因为 Binance 临时不可用就让整个 Spring Boot 进程无限启动失败，除非配置明确要求 fail-fast。

---

# 51. Manual Retry

后续 System API 可以提供：

```text
request market recovery
```

但 V1 可以先由自动重试驱动。

如果实现 Manual Command：

- 必须幂等；
- 不允许并发启动多个相同 Recovery Run。

---

# 52. Single Recovery Per Subscription

同一：

```text
symbol + interval
```

同一时刻最多一个 active recovery orchestration。

可以使用：

```text
per-subscription lock/state machine
```

避免：

```text
disconnect event
stale scheduler
manual retry
```

同时发起三套 REST backfill。

---

# 53. Different Subscriptions

未来不同：

```text
symbol + interval
```

可以独立恢复。

不要用一个全局锁让：

```text
ETHUSDT recovery
```

阻塞：

```text
BTCUSDT
```

---

# 54. Scheduler

需要周期性检查：

```text
freshness
connection liveness
```

时使用 Spring scheduling 或项目统一 scheduler。

不要高频 busy-loop。

V1 15m Kline 无需每毫秒检查。

检查频率配置化且合理。

---

# 55. Stale Detection While Connected

即使：

```text
WebSocket CONNECTED
```

如果长期没有应该到达的 Closed Kline：

```text
quality = STALE
readiness != READY
```

然后触发 Recovery / Reconciliation。

这是 `CONNECTED != READY` 的典型场景。

---

# 56. Liveness vs Candle Cadence

不要要求 15m Kline 必须每秒产生 Closed 消息。

Transport liveness 可看：

```text
any message / ping-pong
```

Market freshness 看：

```text
expected Closed Candle
```

两者不同。

---

# 57. Event After Ready

恢复完成进入 READY 后：

```text
new CLOSED beyond live boundary
```

使用：

```text
LIVE policy
```

经过 03C：

```text
persist
→ first close transition
→ KlineClosedEvent
```

正式推进 Strategy。

---

# 58. Race at Ready Transition

READY 切换与新 Closed Kline 同时发生时，必须确保：

```text
no lost candle
no double live event
```

依靠：

```text
KlineKey
atomic persistence
live boundary
single recovery state transition
```

而不是 callback timing。

---

# 59. Recovery Determinism

给定：

```text
persisted Klines
current expected boundary
REST result
configuration
```

Gap/Readiness 判断应确定。

不要让测试依赖真实等待。

---

# 60. Observability

建议 Metrics：

```text
qsp.market.recovery.started
qsp.market.recovery.completed
qsp.market.recovery.failed
qsp.market.recovery.duration
qsp.market.gaps.detected
qsp.market.gaps.filled
qsp.market.reconciliation.conflicts
qsp.market.readiness
qsp.market.data.stale
```

---

# 61. Metric Tags

低基数：

```text
symbol
interval
result
```

禁止：

```text
gap start timestamp
exception message
correlationId
```

作为 tag。

---

# 62. Structured Logging

Recovery lifecycle 至少记录：

```text
symbol
interval
recoveryState
gapCount
gapRange
latestClosed
expectedClosed
readiness
quality
reasonCode
correlationId / recoveryRunId
```

大范围 Gap 不要逐 Candle INFO 打印。

---

# 63. Recovery Run ID

建议每次恢复生成：

```text
recoveryRunId
```

用于日志关联。

V1 不要求永久表。

它不是 Kline identity。

---

# 64. Health Indicator

Actuator 可暴露：

```text
Market health
```

但不要简单：

```text
Binance connected → UP
```

可以区分：

```text
application process health
market readiness
```

避免 Market 暂时 NOT_READY 导致容器被无意义反复重启。

Readiness/Liveness probe 语义应谨慎。

---

# 65. Unit Tests

至少：

```text
MarketGapDetectorTest
MarketFreshnessEvaluatorTest
MarketReadinessEvaluatorTest
MarketRecoveryStateMachineTest
```

全部使用：

```text
FixedQspClock
```

不真实等待。

---

# 66. Gap Tests

覆盖：

```text
continuous sequence
single missing candle
multiple contiguous missing
multiple separate gaps
duplicate input
OPEN does not satisfy CLOSED gap
```

---

# 67. Freshness Tests

覆盖：

```text
latest closed within grace → fresh
latest closed beyond grace → stale
current candle not expected closed yet → not stale
boundary exactly at grace
```

---

# 68. Startup Recovery Integration Test

PostgreSQL Testcontainer + Mock Binance REST/WebSocket：

```text
DB has older Kline
REST has missing Klines
startup
→ backfill
→ reconcile
→ READY
```

同时验证：

```text
no historical LIVE event burst
```

---

# 69. Reconnect Integration Test

模拟：

```text
READY
→ disconnect
→ one or more candles pass
→ reconnect
→ REST gap fill
→ READY
```

断言：

```text
all missing closed candles persisted
new live strategy event only resumes after boundary
```

---

# 70. Conflict Integration Test

模拟：

```text
DB CLOSED A
REST CLOSED B same key different OHLC
```

断言：

```text
quality = INCONSISTENT
readiness != READY
DB fact not silently overwritten
```

---

# 71. REST Failure Test

模拟：

```text
timeout
5xx
429
```

验证：

```text
controlled retry
no tight loop
eventual FAILED/NOT_READY if exhausted
```

---

# 72. Stale While Connected Test

模拟：

```text
connection CONNECTED
clock advances
expected candle missing
```

断言：

```text
STALE
NOT_READY
recovery requested
```

---

# 73. No-Capital Is Unrelated

Market Readiness 与：

```text
NO_CAPITAL
```

无关。

即使没有资金：

```text
Market remains READY
Market continues ingesting
Strategy may continue evaluating
Positions continue managed
```

资金状态属于 Portfolio/Trading。

不要把它加入 MarketReadinessEvaluator。

---

# 74. Account Readiness Is Unrelated

同样：

```text
Account reconciliation
```

不属于 Market Readiness。

最终 Live Trading Eligibility 会组合：

```text
Market Ready
Account Ready
Trading Enabled
Capital
...
```

保持模块边界。

---

# 75. Indicator Readiness Is Unrelated

Market READY 不意味着：

```text
RSI ready
EMA ready
```

Indicator Warm-Up 独立判断。

这允许不同 StrategyVersion 要求不同历史长度。

---

# 76. Implementation Tasks

## Task 1 — Define Recovery State

建立：

```text
MarketRecoveryState
```

及合法状态转换。

## Task 2 — Implement Gap Detector

基于：

```text
MarketInterval
Closed Kline sequence
```

检测缺口。

## Task 3 — Implement Freshness Evaluator

使用：

```text
QspClock
interval
grace configuration
```

## Task 4 — Implement Readiness Evaluator

根据：

```text
connection
quality
recovery
freshness
conflict
```

生成结构化 Assessment。

## Task 5 — Implement Recovery Coordinator

编排：

```text
REST query
RECOVERY processing
reconciliation
readiness
live boundary
```

## Task 6 — Integrate Gateway Lifecycle

响应：

```text
startup
disconnect
reconnect
```

## Task 7 — Add Periodic Freshness Check

使用受控 scheduler。

## Task 8 — Add Status Query

供后续 UI/Trading 读取。

## Task 9 — Add Observability

Metric + structured logs。

## Task 10 — Add Unit/Integration Tests

重点验证：

```text
no live event during recovery
```

---

# 77. Acceptance Criteria

完成本规格后必须满足：

1. Market Recovery 有明确状态机。
2. Startup 默认 NOT_READY。
3. CONNECTED 不自动等于 READY。
4. 可以检测单个和连续 Kline Gap。
5. Gap Detection 基于 CLOSED Kline。
6. OPEN 不会错误填补 CLOSED Gap。
7. 可以检测 stale market data。
8. Freshness 使用 QspClock。
9. Freshness grace 可配置。
10. REST Gap Fill 使用 03B History Gateway。
11. Recovery Kline 使用 03C RECOVERY policy。
12. Recovery 不绕过 Repository invariant。
13. Recovery 是幂等的。
14. REST 大 Gap 有分页边界。
15. Recovery 有最大安全边界/timeout。
16. 初始历史窗口可配置。
17. Market Recovery 不硬编码 EMA/RSI warm-up。
18. Reconciliation 检查 overlap。
19. CLOSED conflict 不被静默覆盖。
20. Conflict 导致 Market 不进入 READY。
21. Disconnect 会使新的 Live progression 停止。
22. Reconnect 后先恢复再 READY。
23. Recovery 历史 Kline 不产生 Live Event Burst。
24. 建立明确 live boundary。
25. READY 后的新 Closed Kline 才恢复 Live progression。
26. 同 subscription 不并发运行多个 Recovery。
27. 不使用全局锁阻塞未来其他 symbol。
28. Connected-but-stale 可以被识别。
29. Market Status API 能暴露 Readiness/Quality/Recovery State。
30. Market 不依赖 Trading。
31. Market 不依赖 Account。
32. Market 不依赖 Indicator。
33. Unit Tests 使用 FixedQspClock。
34. Startup Recovery Integration Test 通过。
35. Reconnect Gap Fill Integration Test 通过。
36. Conflict Integration Test 通过。
37. REST Retry/Failure Test 通过。
38. No-live-event-during-recovery Test 通过。
39. Spring Modulith Architecture Test 继续通过。
40. `mvn test` / `mvn verify` 通过。

---

# 78. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Recovery state machine:
- ...

Gap detection:
- ...

Freshness:
- ...

Reconciliation:
- ...

Readiness:
- ...

Live boundary:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

TODO:
- ...

Blockers:
- ...
```

---

# 79. Final Constraint

Market 的恢复目标不是：

```text
“WebSocket 又连上了”
```

而是：

```text
“QSP 已重新建立可信、连续、足够新且无未解决冲突的 Closed Kline 序列”
```

因此正确恢复链必须是：

```text
Disconnect
→ NOT_READY
→ Reconnect
→ Backfill
→ Reconcile
→ Verify Continuity
→ Verify Freshness
→ Establish Live Boundary
→ READY
→ Resume New Live Closed Events
```

在这条链完成之前：

> 历史补回的 Candle 可以被保存，但不能被伪装成刚刚发生的实时交易机会。

这条规则是 QSP 后续 Live Trading 安全性的基础之一。
