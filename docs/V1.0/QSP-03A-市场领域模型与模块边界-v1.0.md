# QSP-03A 市场领域模型与模块边界 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `market`  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.market`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`

---

# 1. Objective

本文件定义 QSP `market` 模块的领域边界、核心模型、公开 API、行情状态语义以及后续 Binance Gateway、Kline Processing、Persistence、Recovery 能力必须遵守的基础规则。

本规格重点回答：

```text
什么是 QSP 的 MarketKline？
什么是 MarketSnapshot？
什么是 Closed Kline？
Market 模块拥有哪些事实？
Market 模块不应该负责什么？
其他模块如何读取 Market 数据？
什么时候允许发布 KlineClosedEvent？
如何避免 Binance 数据结构污染 QSP Domain？
```

本文件不实现完整 Binance 接入。

目标是先固定稳定的 Market Domain，使未来行情来源从：

```text
Binance
```

扩展到其他 Exchange、Replay Dataset 或 Test Fixture 时，Strategy 不需要重写。

---

# 2. Scope

本规格包含：

```text
Market module ownership
Market domain terminology
MarketSymbol
MarketInterval
MarketKline
KlineState
MarketSnapshot
MarketConnectionState
MarketDataQuality
MarketReadiness
Market public query boundary
KlineClosedEvent contract baseline
Domain invariants
Time semantics
Decimal semantics
Idempotency identity
Testing requirements
```

---

# 3. Non-Goals

本规格不实现：

```text
Binance WebSocket client
Binance REST client
WebSocket reconnect
REST gap fill
Historical bulk import
jOOQ MarketKline repository implementation
Redis latest market cache
SSE frontend push
Indicator calculation
Signal calculation
Strategy evaluation
Order placement
```

这些分别由后续规格实现。

尤其禁止在本规格中把：

```text
MarketKline
```

直接设计成 Binance JSON DTO。

---

# 4. Market Module Responsibility

`market` 模块负责：

```text
Market instrument identity
Market interval identity
Kline domain model
Market snapshots
Market connection status
Market data quality
Market readiness
Market history/query capability
Closed Kline business fact
Market data normalization
```

`market` 模块不负责：

```text
Indicator
Signal
Strategy Decision
Position
Order
Fill
Portfolio
PnL
```

---

# 5. Package Structure

随着实现逐步形成：

```text
com.qsp.market/
├── api/
├── application/
├── domain/
└── internal/
```

本规格建议领域结构：

```text
domain/
├── MarketSymbol.java
├── MarketInterval.java
├── MarketKline.java
├── KlineState.java
├── MarketSnapshot.java
├── MarketConnectionState.java
├── MarketDataQuality.java
└── MarketReadiness.java
```

具体是否拆子包，以现有代码可读性为准。

不要创建：

```text
MarketService
MarketManager
MarketUtils
```

这种职责模糊的巨型类。

---

# 6. Exchange Independence

Market Domain 必须使用 QSP 自己的业务模型。

禁止 Domain 出现：

```text
BinanceKlineResponse
BinanceWebSocketEvent
BinanceSymbolInfo
```

正确边界：

```text
Binance Payload
    ↓
market.internal.binance mapper
    ↓
QSP Market Domain
```

未来：

```text
Replay Dataset
Test Fixture
Other Exchange
```

也应映射到相同 Domain。

---

# 7. MarketSymbol

建立明确 Value Object：

```text
MarketSymbol
```

V1 实际使用：

```text
BTCUSDT
```

但业务代码不得假设系统永远只有 BTCUSDT。

建议语义：

```java
public record MarketSymbol(String value) {
}
```

必须验证：

- 非 null；
- 非 blank；
- 标准化格式；
- 不接受包含空白的非法 symbol。

是否强制 uppercase 应统一决定。

V1 建议 QSP canonical symbol：

```text
uppercase
```

例如：

```text
btcusdt
→ BTCUSDT
```

---

# 8. Symbol vs Exchange Symbol

V1 Binance：

```text
QSP Symbol      = BTCUSDT
Exchange Symbol = BTCUSDT
```

虽然当前相同，也不要把二者概念永久绑定。

未来不同 Exchange 可能有：

```text
BTC-USDT
BTC/USDT
XBTUSDT
```

Exchange Adapter 负责映射。

Domain 只认识 QSP canonical symbol。

---

# 9. MarketInterval

建立：

```text
MarketInterval
```

V1 正式策略主周期：

```text
15m
```

建议不要在整个代码库散布：

```java
"15m"
```

可以使用 Value Object 或受控 Enum。

需要至少表达：

```text
1m
5m
15m
30m
1h
4h
1d
```

但不要求 V1 全部实际接入。

如果使用 Enum，必须能够：

```text
toDuration()
exchange mapping
external value
```

例如：

```text
FIFTEEN_MINUTES
externalValue = "15m"
duration = PT15M
```

---

# 10. Interval Extensibility

15m 是第一阶段策略周期，不是架构限制。

未来：

```text
5m strategy
1h strategy
multi-timeframe strategy
```

不得要求重构 MarketKline 主键语义。

因此 Kline Identity 必须包含：

```text
symbol
interval
openTime
```

---

# 11. KlineState

定义：

```text
OPEN
CLOSED
```

意义：

## OPEN

当前 Candle 尚未结束。

其：

```text
high
low
close
volume
```

仍可能变化。

## CLOSED

交易所确认 Candle 已结束。

其 OHLCV 被视为正式历史事实。

---

# 12. Closed Kline Rule

QSP V1 正式策略只能消费：

```text
CLOSED
```

Kline。

OPEN Kline 可以：

- UI 展示；
- runtime cache；
- market monitoring。

但禁止直接：

```text
OPEN Kline
→ formal StrategyDecision
→ trading
```

这是硬性规则。

---

# 13. MarketKline

`MarketKline` 是标准化 Kline 领域模型。

至少包含：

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

state
```

根据 Binance 实际 payload 可以保留必要市场事实。

不应把所有 Binance 字段机械复制进 Domain。

---

# 14. MarketKline Financial Types

所有价格和数量：

```text
BigDecimal
```

例如：

```java
BigDecimal openPrice;
BigDecimal highPrice;
BigDecimal lowPrice;
BigDecimal closePrice;
BigDecimal baseVolume;
BigDecimal quoteVolume;
BigDecimal takerBuyBaseVolume;
BigDecimal takerBuyQuoteVolume;
```

禁止：

```text
double
float
```

---

# 15. MarketKline Time Types

统一：

```text
Instant
```

至少：

```text
openTime
closeTime
```

这些时间是：

```text
Exchange Event Time / Market Time
```

不是 QSP 服务器收到消息的时间。

如后续需要：

```text
receivedAt
persistedAt
```

必须作为单独 Processing Time 字段，不得覆盖 Market Time。

---

# 16. Kline Identity

同一根 Kline 的稳定业务身份：

```text
(symbol, interval, openTime)
```

例如：

```text
BTCUSDT
15m
2026-09-28T12:00:00Z
```

唯一标识一根 15m Candle。

后续数据库必须建立对应 Unique Constraint。

---

# 17. MarketKline Invariants

创建 MarketKline 时至少验证：

```text
symbol != null
interval != null
openTime != null
closeTime != null
openTime < closeTime

openPrice > 0
highPrice > 0
lowPrice > 0
closePrice > 0

highPrice >= openPrice
highPrice >= closePrice
highPrice >= lowPrice

lowPrice <= openPrice
lowPrice <= closePrice

baseVolume >= 0
quoteVolume >= 0
tradeCount >= 0

takerBuyBaseVolume >= 0
takerBuyQuoteVolume >= 0
```

并合理验证：

```text
takerBuyBaseVolume <= baseVolume
```

若交易所语义或精度存在边界异常，应在 Adapter/Normalization 层明确处理，而不是静默制造非法 Domain。

---

# 18. Close Time Semantics

不要通过：

```text
openTime + 15 minutes - 1 ms
```

在整个系统到处推算 closeTime。

MarketKline 保存标准化后的真实 Candle 时间边界。

Interval 可以用于校验，但 Exchange Adapter 应正确解析来源时间。

---

# 19. Open Kline Updates

同一业务键：

```text
symbol + interval + openTime
```

的 OPEN Kline 可能收到多次更新。

例如：

```text
OPEN v1
OPEN v2
OPEN v3
CLOSED
```

这些不是四根 Kline。

它们是：

> 同一根 Candle 的状态演进。

后续 Persistence 必须使用 Upsert / Version-aware Update 语义。

---

# 20. CLOSED Is Terminal

一旦 Kline 已被确认：

```text
CLOSED
```

正常实时行情处理不得把它重新降级成：

```text
OPEN
```

即：

```text
CLOSED → OPEN
```

禁止。

如果后续发现 Exchange 历史数据修订，应通过明确的数据修复 / reconciliation 流程处理，而不是普通 WebSocket update 覆盖。

---

# 21. Duplicate Closed Event

Binance 或网络重试可能让系统重复观察同一 Closed Kline。

Market Domain / Application 必须支持：

```text
same closed kline received multiple times
```

而不产生：

```text
multiple formal KlineClosedEvent effects
multiple strategy evaluations
multiple orders
```

Market 规格只负责第一层去重。

Strategy / Trading 后续仍必须拥有自己的幂等保护。

---

# 22. MarketSnapshot

Strategy 不应依赖可变 Market Repository。

因此定义：

```text
MarketSnapshot
```

表示某个明确时间点、明确 Symbol / Interval 的不可变市场上下文。

至少考虑：

```text
symbol
interval
asOf
latestClosedKline
```

后续可以扩展：

```text
recentKlines reference/window
marketDataQuality
```

但不要把整个数据库历史塞入 Snapshot。

---

# 23. Snapshot Immutability

`MarketSnapshot` 一旦创建不得原地变化。

例如：

```text
Strategy evaluation at Kline T
```

必须永远对应当时的 Market Snapshot。

后续新 Kline 到来应该产生：

```text
new snapshot
```

而不是修改旧 Snapshot。

这是 Replay / Audit 的重要基础。

---

# 24. Snapshot Time

`MarketSnapshot.asOf` 必须有明确语义。

对于 Closed Kline 驱动的正式策略：

```text
asOf = evaluation market time
```

通常与最新 Closed Kline 的结束边界相关。

不要默认使用：

```text
QspClock.now()
```

替代 Market Time。

---

# 25. No Future Data

当构建时间 T 的 MarketSnapshot：

```text
snapshot(T)
```

时，禁止包含：

```text
openTime / market facts > T
```

的数据。

这是防止：

```text
Look-Ahead Bias
```

的第一层架构约束。

Live 和 Backtest 必须遵守同一语义。

---

# 26. MarketConnectionState

Market Connection 与 Market Data Quality 必须分开。

连接状态建议至少：

```text
DISCONNECTED
CONNECTING
CONNECTED
RECONNECTING
FAILED
```

这是技术连接状态。

它不能直接等价于：

```text
market ready for trading
```

---

# 27. MarketDataQuality

定义独立的数据质量概念。

建议至少：

```text
UNKNOWN
HEALTHY
STALE
GAP_DETECTED
RECOVERING
INCONSISTENT
```

解释：

## UNKNOWN

尚未完成足够检查。

## HEALTHY

数据连续且满足当前运行要求。

## STALE

最新行情超过允许时间未更新。

## GAP_DETECTED

检测到 Candle 缺口。

## RECOVERING

正在通过 REST 等方式补齐。

## INCONSISTENT

发现无法自动接受的数据冲突。

---

# 28. MarketReadiness

Market Readiness 是业务层面是否允许正式策略继续使用行情。

建议：

```text
NOT_READY
READY
DEGRADED
```

或使用带原因的 Value Object。

核心要求：

```text
CONNECTED != READY
```

例如：

```text
WebSocket CONNECTED
but historical gap exists
→ NOT_READY
```

---

# 29. Trading Safety Relationship

Market 模块不决定是否最终允许下单。

它只提供：

```text
MarketReadiness
```

Trading 后续 `TradeEligibility` 会综合：

```text
Market Ready
Account Ready
Capital
Position Limit
Execution Mode
Safety Config
```

因此 Market 不得调用 Trading：

```text
disableTrading()
```

而应发布/暴露自己的真实状态。

---

# 30. Market Public API

其他模块需要 Market 数据时，只通过：

```text
market.api
```

建议后续公开能力：

```text
MarketQuery
MarketSnapshotQuery
MarketStatusQuery
```

例如概念接口：

```java
public interface MarketQueryService {

    Optional<MarketKlineView> latestClosedKline(
        MarketSymbol symbol,
        MarketInterval interval
    );

    List<MarketKlineView> closedKlines(
        MarketSymbol symbol,
        MarketInterval interval,
        Instant fromInclusive,
        Instant toExclusive
    );
}
```

实际命名可以根据现有代码调整，但语义必须清晰。

---

# 31. Public DTO Boundary

Public API 不应直接暴露：

```text
jOOQ Record
Binance DTO
Redis Value
```

可以暴露：

```text
MarketKlineView
MarketSnapshotView
MarketStatusView
```

或者稳定 Domain Value。

对于复杂 Aggregate，优先 DTO/View。

---

# 32. Query Time Range

历史 Kline 查询必须使用明确时间范围：

```text
fromInclusive
toExclusive
```

推荐：

```text
[fromInclusive, toExclusive)
```

避免边界重复。

例如：

```text
2026-09-01T00:00Z
≤ openTime
<
2026-09-02T00:00Z
```

后续 Backtest Dataset 也沿用相同时间区间语义。

---

# 33. Query Ordering

历史 Kline 默认按：

```text
openTime ASC
```

返回。

如果 API 支持其他排序必须显式指定。

Strategy / Indicator 不能依赖数据库“碰巧返回”的顺序。

---

# 34. Query Size Safety

Market 历史查询必须避免：

```text
SELECT all BTC 15m history
```

无界加载。

后续 API 应支持：

```text
time range
limit
pagination/window
```

Indicator Warm-Up 可以请求明确窗口。

---

# 35. KlineClosedEvent

正式 Closed Kline 成功成为 QSP 持久化事实后，Market 发布：

```text
KlineClosedEvent
```

该 Event 属于：

```text
market.api
```

因为 Strategy 等模块需要消费。

---

# 36. KlineClosedEvent Semantics

Event 的含义必须是：

> 一根 Kline 已经确认 Closed，并且 QSP 已经成功接受和持久化这项事实。

不是：

```text
WebSocket message received
```

也不是：

```text
Binance said x=true before DB commit
```

---

# 37. KlineClosedEvent Payload

建议最小字段：

```text
eventId
symbol
interval
openTime
closeTime
occurredAt
correlationId
```

其中：

```text
openTime
```

足以与：

```text
symbol + interval
```

定位 Kline。

不建议把全部 OHLCV 复制到 Event。

下游如需完整数据，可以通过 Market Public API / Snapshot Builder 获取。

---

# 38. Event Time Semantics

Event 中区分：

```text
closeTime  = Market Time
occurredAt = QSP Event Creation / Processing Time
```

不能混为一个字段。

这对：

```text
latency analysis
replay
incident review
```

有价值。

---

# 39. Event Publication Rule

严格顺序：

```text
Receive / Recover Closed Kline
        ↓
Normalize
        ↓
Validate
        ↓
Persist / Upsert successfully
        ↓
Determine first accepted close transition
        ↓
Commit
        ↓
Publish / deliver KlineClosedEvent
```

不得先触发 Strategy 再保存 Kline。

---

# 40. First Accepted Close Transition

只有第一次将该 Kline 的 QSP 状态可靠推进到：

```text
CLOSED
```

时，才应形成正式 close business event。

重复：

```text
CLOSED
→ same CLOSED
```

不能无限重新触发正式 Strategy Evaluation。

后续可靠事件发布机制可以使用 Spring Modulith Event Publication。

---

# 41. Market Source

建议领域/持久化预留：

```text
source
```

V1：

```text
BINANCE
```

未来：

```text
REPLAY
IMPORT
OTHER_EXCHANGE
```

但不要让 Source 改变 MarketKline 的核心语义。

---

# 42. Raw Payload

是否保存 Binance Raw Payload 不属于 Market Domain 强制字段。

如果后续为了排障需要，可以在 Infrastructure / Audit 层有限保留。

禁止：

```text
MarketKline.rawJson
```

成为核心业务依赖。

QSP 必须依赖标准化字段。

---

# 43. Taker Buy Data

V1 计划研究：

```text
Taker Buy Ratio
```

因此 MarketKline 应保留足够原始市场事实：

```text
baseVolume
quoteVolume
takerBuyBaseVolume
takerBuyQuoteVolume
```

Indicator Engine 后续计算：

```text
Taker Buy Ratio
```

Market 模块本身不负责生成最终策略 Indicator Snapshot。

---

# 44. Taker Buy Ratio Ownership

例如：

```text
takerBuyBaseVolume / baseVolume
```

可以作为 Indicator 计算公式。

不要把：

```text
takerBuyRatio
```

作为 Binance MarketKline 的唯一存储事实而丢失原始 volume。

原则：

> Market 保存标准化市场事实；Indicator 保存可重新计算的特征结果。

---

# 45. Price Change Ownership

同样：

```text
Price Change
Recent High
Recent Low
ATR
EMA
SMA
RSI
MACD
```

都不属于 MarketKline 核心字段。

它们属于：

```text
Indicator Engine
```

Market 提供计算这些指标所需的 Kline 序列。

---

# 46. Volume MA Ownership

`Volume MA` 不进入 Market Domain。

Market 只保存：

```text
baseVolume
quoteVolume
```

Indicator 以后按 Strategy Requirement 决定：

```text
MA period
volume type
calculation method
```

---

# 47. Market Data Precision

Market Domain 不擅自：

```text
round price to 2 decimals
```

应尽可能保留 Exchange 提供的有效精度。

真正下单时：

```text
tickSize
stepSize
minNotional
```

由 Trading / Exchange Instrument Rule 处理。

Market 显示精度与 Trading 下单精度不是同一个问题。

---

# 48. Validation vs Exchange Anomaly

如果收到违反 Domain Invariant 的数据：

```text
high < low
negative volume
invalid timestamp
```

不得静默保存。

应：

```text
reject / quarantine
mark quality issue
log structured error
```

具体异常恢复由 03E 规格设计。

---

# 49. Data Freshness

Market Readiness 后续需要判断行情是否过期。

Freshness threshold 必须配置化。

不能写死：

```text
if older than 16 minutes
```

到多个类。

对于 15m Kline，应根据：

```text
interval
expected close cadence
configured tolerance
```

判断。

具体算法在 Recovery / Readiness 规格定义。

---

# 50. Missing Kline

理论上连续 15m Candle：

```text
12:00
12:15
12:30
12:45
```

如果出现：

```text
12:00
12:30
```

应检测：

```text
GAP_DETECTED
```

但 Market Domain 本文件只定义语义。

Gap Detection / REST Recovery 在后续规格实现。

---

# 51. Startup State

应用刚启动时不要直接：

```text
MarketReadiness = READY
```

建议初始：

```text
connection = DISCONNECTED
dataQuality = UNKNOWN
readiness = NOT_READY
```

只有完成初始化、历史检查和实时连接后才能进入 READY。

---

# 52. Reconnect State

WebSocket 断线时：

```text
connection = RECONNECTING
```

通常 Market Readiness 应谨慎降级。

重新 CONNECTED 后不能立即无条件 READY。

必须先检查：

```text
gap
latest closed candle
recovery
consistency
```

---

# 53. Formal Evaluation Gate

只有满足后续定义的 Market Readiness 条件时，新 Closed Kline 才能进入正式策略评估链。

如果正在：

```text
RECOVERING
```

可以补数据，但不应因为补齐多根历史 Kline 而意外向 Live Runtime 连续提交过期 BUY 机会。

Live Recovery 与 Replay/Backtest 的事件语义必须区分。

具体处理在 03E 与 Strategy Runtime 规格继续定义。

---

# 54. Recovery Kline vs Live Kline

同一 MarketKline Domain 可以来自：

```text
LIVE_STREAM
REST_RECOVERY
HISTORICAL_IMPORT
REPLAY
```

但 Application Context 必须知道当前处理目的。

不要给 Domain 创建：

```text
isForTrading
```

这种污染字段。

是否触发实时正式策略属于 Application Runtime Policy。

---

# 55. Market Read Model

为了 UI 和查询性能，后续可以构建：

```text
latest market state
latest closed kline
connection state
quality state
```

Redis Cache。

但 PostgreSQL 仍保存关键 Kline 历史。

Market Status 的瞬时连接状态可以是 runtime state，不要求所有毫秒级状态都永久存库。

---

# 56. Persistence Preview

后续 `market_kline` 表至少需要支持：

```text
id
symbol
interval
open_time
close_time
open_price
high_price
low_price
close_price
base_volume
quote_volume
trade_count
taker_buy_base_volume
taker_buy_quote_volume
state
source
created_at
updated_at
```

以及：

```text
UNIQUE(symbol, interval, open_time)
```

最终 DDL 由 Market Persistence 规格确定。

本规格不要求现在创建完整 migration。

---

# 57. Domain ID vs Business Key

MarketKline 可以有：

```text
UUID id
```

作为数据库/领域实体 ID。

但去重和自然身份仍然是：

```text
symbol + interval + openTime
```

不能只依赖随机 UUID 判断重复 Kline。

---

# 58. Equality Semantics

Value Object：

```text
MarketSymbol
MarketInterval
```

按值比较。

MarketKline 是否使用 Entity equality 应保持明确。

不要使用包含所有 OHLCV 字段的 Lombok-generated equality 来判断：

```text
same candle identity
```

业务身份由自然键确定。

---

# 59. Mutability

Domain 对外应尽量不可变。

对于 OPEN Kline 更新，可以：

```text
new MarketKline version
```

或者由受控 Aggregate method 产生更新。

禁止大量 public setter：

```java
setOpenPrice(...)
setHighPrice(...)
setState(...)
```

让任意代码制造非法状态。

---

# 60. Lombok

可以遵循项目已有 Lombok 决策。

如果未使用 Lombok，不要仅为少写几行代码强制加入。

无论使用与否：

> Domain invariant 必须通过构造/工厂/方法控制，不能因为 `@Data` 暴露所有 setter。

---

# 61. Domain Factory

可以考虑：

```text
MarketKline.open(...)
MarketKline.closed(...)
```

或：

```text
MarketKlineFactory
```

但不要为了模式本身创建 Factory。

目标是确保：

```text
valid construction
clear state
```

如果 constructor / static factory 已足够，就不需要额外 Factory Class。

---

# 62. Interval Alignment

MarketKline 应能验证或由 Adapter 保证：

```text
openTime
```

符合 Interval 边界。

例如 15m：

```text
12:00
12:15
12:30
12:45
```

而不是：

```text
12:07
```

如果 Exchange 明确提供 canonical openTime，优先信任并验证。

不要通过用户本地时区计算边界。

---

# 63. UTC

内部 Market Time 使用：

```text
Instant / UTC
```

不要在 Domain 保存：

```text
Dubai local time
Asia/Shanghai local time
browser local time
```

显示时区属于 Frontend。

---

# 64. Market Query Security

Market Query 是只读能力。

不得因为提供：

```text
historical kline query
```

就暴露任意 SQL 条件。

API 参数必须受控：

```text
symbol
interval
time range
limit
```

---

# 65. Pagination / Window

对于 Candle 数据，优先：

```text
time window
+
limit
```

而不是大 offset pagination。

因为 Kline 天然按时间序列查询。

具体 REST API 后续可定义：

```text
before
after
limit
```

或明确时间区间。

---

# 66. Market Status API

后续 UI 至少需要：

```text
symbol
interval
connectionState
dataQuality
readiness
latestClosedKlineOpenTime
latestClosedKlineCloseTime
lastMessageReceivedAt
lastCheckedAt
```

注意：

```text
lastMessageReceivedAt
```

属于 Processing Time。

```text
latestClosedKlineCloseTime
```

属于 Market Time。

两者必须区分。

---

# 67. No Strategy Dependency

`market` 模块不能 import：

```text
com.qsp.strategy.*
```

Market 不需要知道：

```text
GREEN
RED
BUY
SELL
```

它只负责市场事实。

---

# 68. No Trading Dependency

`market` 不能 import：

```text
com.qsp.trading.*
```

即使市场断线，也不要：

```java
tradingService.stopTrading();
```

而是改变：

```text
MarketReadiness
```

Trading Safety Gate 自己读取/消费该状态。

---

# 69. No Indicator Dependency

`market` 不依赖：

```text
IndicatorCalculator
RSI
EMA
MACD
```

Market 只提供输入数据。

这保证未来指标体系可以自由变化。

---

# 70. Market API Stability

未来即使 Binance Payload 改变，以下概念应尽量稳定：

```text
MarketSymbol
MarketInterval
MarketKline
MarketSnapshot
KlineClosedEvent
MarketReadiness
```

Adapter 负责吸收 Exchange 差异。

---

# 71. Unit Test Requirements

本规格至少需要纯 Unit Test：

## MarketSymbolTest

验证：

```text
normalization
blank rejection
equality
```

## MarketIntervalTest

验证：

```text
external value
duration
supported mapping
```

## MarketKlineTest

验证：

```text
valid kline
invalid price
invalid high/low
negative volume
invalid time
closed terminal semantics
```

## MarketSnapshotTest

验证：

```text
immutability
asOf semantics
```

## MarketStatusTest

验证：

```text
connection != readiness
quality transitions where domain-owned
```

---

# 72. Architecture Test Requirements

Spring Modulith 测试必须继续通过。

至少确保：

```text
market
```

不依赖：

```text
strategy.internal
trading.internal
portfolio.internal
```

以及其他模块不能访问：

```text
market.internal
```

---

# 73. No Infrastructure Test Yet

本规格不要求真实 Binance Test。

如果当前只实现 Domain，不要为了测试 Domain 启动：

```text
SpringBootTest
PostgreSQL
Redis
```

Domain Unit Test 应保持纯 Java。

后续 03B/03D 再加入 Infrastructure Integration Test。

---

# 74. Implementation Tasks

Codex 按以下顺序执行。

## Task 1 — Read Baseline

读取：

```text
QSP-00
QSP-01
```

并检查现有 `market` package。

## Task 2 — Create Market Domain Types

实现：

```text
MarketSymbol
MarketInterval
KlineState
MarketKline
MarketSnapshot
MarketConnectionState
MarketDataQuality
MarketReadiness
```

只创建当前需要的类型。

## Task 3 — Define Invariants

确保构造非法 Kline 时立即失败。

使用清晰 Domain Exception / IllegalArgumentException 策略，并与项目错误规范一致。

## Task 4 — Define Public Market Views/API Contracts

建立后续其他模块可以依赖的最小只读 Contract。

如果 Persistence 尚未实现，可以只定义接口，不伪造数据。

## Task 5 — Define KlineClosedEvent

放入：

```text
market.api
```

并保持 payload 最小稳定。

## Task 6 — Add Unit Tests

覆盖核心 invariant 和状态语义。

## Task 7 — Verify Modulith

运行 architecture test，确保没有错误依赖。

---

# 75. Acceptance Criteria

完成本规格后必须满足：

1. `market` 成为独立 Spring Modulith 业务模块。
2. `MarketSymbol` 不绑定 Binance 特定命名格式。
3. V1 可以表达 `BTCUSDT`。
4. `MarketInterval` 可以表达 `15m`。
5. Interval 设计不阻止未来新增其他周期。
6. `MarketKline` 使用 `BigDecimal`。
7. Market 时间使用 `Instant`。
8. Kline 自然身份明确为 `(symbol, interval, openTime)`。
9. `OPEN` 与 `CLOSED` 语义明确。
10. 正式策略只能消费 CLOSED 的架构规则已经在 Contract 中体现。
11. CLOSED 不允许被普通实时更新降级为 OPEN。
12. MarketKline 有明确 OHLC invariant。
13. Volume 不允许负值。
14. Taker Buy 原始 volume 可以被保存。
15. EMA / RSI / MACD 等没有进入 Market Domain。
16. `MarketSnapshot` 是不可变语义。
17. Snapshot 设计支持防止 Future Data。
18. `MarketConnectionState` 与 `MarketReadiness` 分离。
19. `MarketDataQuality` 可以表达 GAP / STALE / RECOVERING。
20. CONNECTED 不自动等于 READY。
21. `KlineClosedEvent` 已定义。
22. Event 表达“Closed Kline 已被 QSP 接受”的事实，而不是“收到 WebSocket 消息”。
23. Event 中 Market Time 与 Processing Time 可区分。
24. Market 不依赖 Strategy。
25. Market 不依赖 Trading。
26. Market 不依赖 Indicator 实现。
27. Binance DTO 不进入 Domain。
28. Public API 不暴露 jOOQ Record。
29. Unit Tests 通过。
30. Spring Modulith Architecture Test 继续通过。

---

# 76. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Domain types:
- ...

Public contracts:
- ...

Events:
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

如果 Binance Gateway / Persistence 尚未实现，应明确：

```text
Deferred to QSP-03B / QSP-03D
```

而不是加入临时假实现。

---

# 77. Final Constraint

Market 模块最重要的职责不是“连上 Binance”，而是：

> 把外部交易所不断变化的行情数据，转换成 QSP 内部稳定、可验证、可重放、可审计的市场事实。

后续链路必须建立在：

```text
Exchange Data
→ Normalized Market Domain
→ Persisted Closed Kline
→ KlineClosedEvent
→ Strategy
```

之上。

而不是：

```text
Binance WebSocket JSON
→ Strategy directly
```

只要这个边界保持稳定，未来无论增加其他 Exchange、历史 Replay、Backtest Dataset，还是更换具体交易策略，QSP 的核心架构都不需要推倒重来。
