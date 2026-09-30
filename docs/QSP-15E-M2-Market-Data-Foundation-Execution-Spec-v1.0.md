# QSP-15E M2 Market Data Foundation Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M2 — Market Data Foundation`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Module**: `market` / `com.qsp.market`  
> **Primary Goal**: 建立可信、可恢复、可持久化、可回放语义一致的 Closed Kline 输入层，为 M3 Strategy Runtime 提供唯一正式市场事实入口。  
> **Prerequisites**: QSP-00、QSP-01、QSP-03A～03E、QSP-12I、QSP-12K、QSP-12M、QSP-15A、QSP-15B、QSP-15D。  
> **Entry Condition**: M1 已 `ACCEPTED`；Spring Modulith、QspClock、Decimal、Flyway/jOOQ、PostgreSQL Testcontainers 基线可用。  
> **Important**: M2 不实现 Indicator、Signal、StrategyDecision、Portfolio、Trading、Order、Fill、Paper、Backtest、AI 或 Live Trading。

---

# 1. Objective

M2 的目标不是“能连 Binance”，而是建立完整的可信市场事实链：

```text
Binance Public Market Data
→ Transport DTO
→ Normalize / Validate
→ QSP MarketKline
→ Atomic PostgreSQL Upsert
→ OPEN / CLOSED State Transition
→ First Durable CLOSED Fact
→ Transactional KlineClosedEvent
→ Gap / Freshness Evaluation
→ REST Recovery
→ Reconciliation
→ MarketReadiness
```

M2 完成后，后续 Strategy Runtime 不需要知道 Binance JSON、WebSocket reconnect、REST pagination 或数据库 Upsert，只依赖：

```text
Market Public API
+ KlineClosedEvent
+ MarketReadiness
```

---

# 2. Fundamental Separation

必须始终成立：

```text
Exchange Payload ≠ QSP Domain
WebSocket DTO ≠ REST DTO
MarketDataSource ≠ MarketDataChannel
MarketDataChannel ≠ KlineProcessingPolicy
OPEN ≠ CLOSED
OPEN ≠ Formal Strategy Input
CLOSED ≠ Automatically Fresh Live Trigger
First Durable CLOSED ≠ Every Duplicate CLOSED Observation
WebSocket CONNECTED ≠ MarketReadiness READY
No Gap ≠ Fresh
Fresh ≠ Consistent
Recovery Complete ≠ Indicator Ready
Market READY ≠ Trade Eligible
REST Recovery CLOSED ≠ Fresh Live Trigger
Market Time ≠ Processing Time
closeTime ≠ closedAt
PostgreSQL History ≠ Redis Cache
MarketKline UUID ≠ Kline Natural Identity
At-Least-Once Event Delivery ≠ Duplicate Strategy Effect
Application Started ≠ Market READY
```

后端 canonical KlineState 必须服从 QSP-03A：

```text
OPEN → CLOSED
```

如 UI 文档使用 `IN_PROGRESS`，只作为 presentation wording，不得再创建第二套 backend enum。

---

# 3. Scope

M2 实现：

```text
MarketSymbol
MarketInterval
KlineKey
MarketKline
KlineState
MarketDataSource / MarketDataChannel
KlineProcessingPolicy
MarketConnectionState
MarketDataQuality
MarketReadiness
Market public query/status contracts
MarketStreamGateway / MarketHistoryGateway
Binance Spot public REST + WebSocket adapter
market_kline PostgreSQL schema
atomic OPEN/CLOSED persistence
ProcessMarketKlineUseCase
KlineClosedEvent
transactional event publication
gap detection
freshness detection
startup/reconnect recovery
REST backfill
reconciliation
live boundary
MarketReadinessEvaluator
read-only /api/v1 market endpoints
observability and tests
```

M2 不实现：

```text
Indicators / Signals / Signal Edge
Strategy Runtime / StrategyDecision
TradingIntent / TradeEligibility
Portfolio / Position / Order / Fill / PnL
Paper / Backtest / Shadow / Promotion
Binance account/private/order APIs
API trading secrets
AI
```

V1 实际配置为：

```text
Exchange: Binance
Product: Spot
Symbol: BTCUSDT
Interval: 15m
```

但不得硬编码为唯一支持对象。

---

# 4. Work Units / Batch Plan

正式 Work Units：

```text
M2-W01 Market Domain Model & Public Contracts
M2-W02 Market Persistence & Atomic Kline State
M2-W03 Binance REST History Gateway
M2-W04 Binance WebSocket Realtime Gateway
M2-W05 Kline Processing & Closed Event
M2-W06 Gap / Freshness Detection
M2-W07 Recovery / Reconciliation / Live Boundary
M2-W08 Market Readiness / Status / Read API
M2-EXIT-B01 Milestone Exit Review
```

推荐 Batch：

```text
M2-W01-B01 Domain Value Objects & Kline
M2-W01-B02 Public Contracts & Status Types
M2-W02-B01 market_kline Migration / jOOQ
M2-W02-B02 Atomic Repository / Query / Concurrency
M2-W03-B01 Binance Config / DTO / Mapper
M2-W03-B02 REST History Client
M2-W04-B01 WebSocket Connection / Subscription
M2-W04-B02 Reconnect / Resubscribe
M2-W05-B01 ProcessMarketKlineUseCase
M2-W05-B02 Transactional KlineClosedEvent
M2-W06-B01 Gap Detector
M2-W06-B02 Freshness / Expected Boundary
M2-W07-B01 Startup / Gap-Fill Recovery
M2-W07-B02 Reconciliation / Race Window / Live Boundary
M2-W08-B01 MarketReadinessEvaluator
M2-W08-B02 Status / Read API
M2-EXIT-B01 Exit Review
```

依赖顺序：

```text
W01 → W02 → (W03 || W04) → W05 → W06 → W07 → W08 → EXIT
```

---

# 5. Package Shape

建议：

```text
com.qsp.market/
├── api/
│   ├── MarketQueryService.java
│   ├── MarketStatusQueryService.java
│   ├── MarketKlineView.java
│   ├── MarketStatusView.java
│   └── KlineClosedEvent.java
├── application/
│   ├── ProcessMarketKlineUseCase.java
│   ├── MarketRecoveryCoordinator.java
│   ├── MarketGapDetector.java
│   └── MarketReadinessEvaluator.java
├── domain/
│   ├── MarketSymbol.java
│   ├── MarketInterval.java
│   ├── KlineKey.java
│   ├── MarketKline.java
│   ├── KlineState.java
│   ├── MarketConnectionState.java
│   ├── MarketDataQuality.java
│   └── MarketReadiness.java
└── internal/
    ├── persistence/
    ├── binance/
    │   ├── config/
    │   ├── dto/
    │   ├── mapper/
    │   ├── rest/
    │   ├── websocket/
    │   └── error/
    └── web/
```

不得让 Binance 类型泄漏到 `market.api` / `market.domain`。

---

# 6. M2-W01 — Market Domain

## 6.1 MarketSymbol

建立 Value Object `MarketSymbol`。V1 canonical 使用 uppercase：

```text
btcusdt → BTCUSDT
```

至少验证：非 null、非 blank、无空白、长度有界、字符合法。Domain 不得保存 WebSocket topic。

当前：

```text
QSP Symbol BTCUSDT ↔ Binance Symbol BTCUSDT
```

概念仍必须通过 centralized translator 映射，不能因为字符串相同而永久绑定。

## 6.2 MarketInterval

至少支持：

```text
1m / 5m / 15m / 30m / 1h / 4h / 1d
```

提供稳定 external value 与 `Duration`。V1实际启用15m，但不能散布字符串 `"15m"`。

Gap sequence必须通过 interval helper计算 next open time，避免不同类各自硬编码 duration。

## 6.3 KlineKey

正式自然身份：

```text
KlineKey(symbol, interval, openTime)
```

UUID可以作为DB/entity ID，但不参与业务去重。

## 6.4 KlineState

只允许：

```text
OPEN
CLOSED
```

`CLOSED` terminal；普通 ingestion 永不允许 `CLOSED → OPEN`。

## 6.5 MarketKline

至少：

```text
id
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
sourceEventTime nullable
```

价格/数量使用 `BigDecimal`；时间使用 `Instant`。

Market Time：

```text
openTime / closeTime / sourceEventTime
```

Processing Time：

```text
receivedAt / closedAt / persistedAt
```

不得混淆。

## 6.6 Invariants

至少：

```text
openTime < closeTime
open/high/low/close > 0
high >= open/close/low
low <= open/close
baseVolume >= 0
quoteVolume >= 0
tradeCount >= 0
takerBuyBaseVolume >= 0
takerBuyQuoteVolume >= 0
takerBuyBaseVolume <= baseVolume
```

非法外部payload不得被“修”成半有效 Domain。

## 6.7 Processing Types

正式区分：

```text
MarketDataSource: BINANCE
MarketDataChannel: WEBSOCKET / REST
KlineProcessingPolicy: LIVE / RECOVERY / IMPORT / REPLAY
```

禁止在 `MarketKline` 增加 `isLive` / `isRecovery` / `isForTrading`。

## 6.8 Runtime States

Transport：

```text
DISCONNECTED
CONNECTING
CONNECTED
RECONNECTING
FAILED
```

Data Quality：

```text
UNKNOWN
HEALTHY
STALE
GAP_DETECTED
RECOVERING
INCONSISTENT
```

Readiness：

```text
NOT_READY
READY
DEGRADED
```

## 6.9 Public Contracts

至少：

```text
MarketQueryService
MarketStatusQueryService
MarketKlineView
MarketStatusView
KlineClosedEvent
```

Public API 不得暴露 jOOQ Record、Binance DTO、Redis object。

历史查询语义：

```text
[fromInclusive, toExclusive)
openTime ASC
bounded limit/cursor
```

永远禁止无界 `findAllKlines()`。

---

# 7. M2-W02 — Persistence & Atomic State

## 7.1 Authority

正式 Market历史：

```text
PostgreSQL
```

Redis若以后保存 latest projection，丢失后必须可从 PostgreSQL/runtime重建。

## 7.2 Table

使用：

```text
market_kline
```

不得命名为 `binance_kline`、`btc_kline`。

建议字段：

```text
id UUID PRIMARY KEY
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
open_time TIMESTAMPTZ NOT NULL
close_time TIMESTAMPTZ NOT NULL
open_price NUMERIC(38,18) NOT NULL
high_price NUMERIC(38,18) NOT NULL
low_price NUMERIC(38,18) NOT NULL
close_price NUMERIC(38,18) NOT NULL
base_volume NUMERIC(38,18) NOT NULL
quote_volume NUMERIC(38,18) NOT NULL
trade_count BIGINT NOT NULL
taker_buy_base_volume NUMERIC(38,18) NOT NULL
taker_buy_quote_volume NUMERIC(38,18) NOT NULL
state VARCHAR NOT NULL
source VARCHAR NOT NULL
source_event_time TIMESTAMPTZ NULL
first_received_at TIMESTAMPTZ NOT NULL
last_received_at TIMESTAMPTZ NOT NULL
closed_at TIMESTAMPTZ NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

若 QSP-03D最终字段/precision更具体，以03D为准。

## 7.3 Hard Constraint

必须：

```sql
UNIQUE(symbol, interval, open_time)
```

State至少：

```sql
CHECK (state IN ('OPEN', 'CLOSED'))
```

## 7.4 Time Semantics

`open_time`/`close_time`来自Exchange normalized Market Time。`closed_at`是QSP第一次持久确认CLOSED的processing time，重复 CLOSED不得修改。

## 7.5 Atomic Repository

Repository必须返回typed transition result，至少能表达：

```text
previousState
currentState
changed
firstCloseTransition
conflict
```

状态规则：

```text
ABSENT + OPEN → INSERT OPEN
OPEN + newer OPEN → UPDATE same row
OPEN + duplicate OPEN → no business change
OPEN + CLOSED → one atomic first-close winner
ABSENT + CLOSED → INSERT CLOSED, firstClose=true
CLOSED + same CLOSED → duplicate, no firstClose
CLOSED + OPEN → ignore/reject, remain CLOSED
CLOSED + different CLOSED → conflict, no overwrite
```

## 7.6 Concurrency

禁止仅靠：

```text
SELECT → Java if → UPDATE
```

而无DB保护。可使用 conditional upsert、lock、CAS predicate等，但测试必须证明：

```text
concurrent duplicate CLOSED → only one firstClose winner
OPEN/CLOSED race → final CLOSED
```

## 7.7 Query

至少：

```text
findByKey
latestClosed
closedRange
```

有合适索引支持 `(symbol, interval, open_time)` 历史查询及 latest closed。

正常业务不删除 CLOSED Kline。

## 7.8 Tests

PostgreSQL Testcontainers至少：

```text
Flyway fresh migration
unique constraint
BigDecimal precision
Instant round-trip
OPEN insert/update
OPEN→CLOSED
ABSENT→CLOSED
duplicate CLOSED
CLOSED→OPEN
conflicting CLOSED
concurrent CLOSED
OPEN/CLOSED race
latestClosed
bounded history
transaction rollback
```

---

# 8. M2-W03 — Binance REST History Gateway

## 8.1 Boundary

Binance实现只能位于：

```text
market.internal.binance
```

普通Public Kline读取不得要求任何API Key/API Secret。

## 8.2 Ports

概念：

```java
public interface MarketHistoryGateway {
    List<MarketKline> queryKlines(
        MarketSymbol symbol,
        MarketInterval interval,
        Instant fromInclusive,
        Instant toExclusive,
        int limit
    );
}
```

Gateway Port属于 market，不属于 common。

## 8.3 Configuration

至少配置：

```text
enabled
restBaseUrl
websocketBaseUrl
requestTimeout
connectTimeout
reconnectInitialDelay
reconnectMaxDelay
REST page limit
configured symbols / intervals
```

Test profile默认关闭真实 Binance连接。

## 8.4 DTO / Mapper

REST与WebSocket分别使用协议DTO，最终都映射成同一个 `MarketKline`。

`BinanceMarketMapper`负责：

```text
symbol mapping
interval mapping
BigDecimal parsing
timestamp parsing
state mapping
field normalization
```

不负责 persistence、reconnect、event、strategy。

Decimal必须直接从原始字符串转BigDecimal，禁止先Double解析。

Timestamp单位必须明确，例如毫秒用 `Instant.ofEpochMilli`；不得按位数猜。

## 8.5 REST Role

REST仅用于：

```text
Initialization
Historical Query
Gap Recovery
Reconciliation
```

不得每几秒poll作为正常 realtime替代。

## 8.6 Query Bounds

必须校验：

```text
from < to
limit > 0
limit <= configured/provider bound
lookback bounded
```

Recovery跨页由Coordinator编排，Client不隐藏无限while loop。

## 8.7 Error Classification

至少：

```text
TEMPORARY_TRANSPORT
TIMEOUT
RATE_LIMIT
CLIENT_REQUEST_ERROR
SERVER_ERROR
PROTOCOL_ERROR
MAPPING_ERROR
```

对read-only历史查询允许 bounded retry + backoff，但429不得猛烈重试。

## 8.8 Tests

Mock HTTP Server：

```text
correct params
success
empty
precision
timeout
429
4xx
5xx
malformed response
range/limit validation
```

普通CI不得访问公网。

---

# 9. M2-W04 — Binance WebSocket Realtime Gateway

## 9.1 Primary Realtime

正式 realtime使用WebSocket。

逻辑subscription身份：

```text
(symbol, interval)
```

V1：BTCUSDT/15m。

## 9.2 Closed Flag

Binance Kline stream：

```text
x = true → CLOSED
x = false → OPEN
```

不得通过本地时间猜是否Closed。

## 9.3 Flow

```text
raw frame
→ Binance WS DTO
→ BinanceMarketMapper
→ MarketKlineEnvelope
→ Market Application
```

Envelope至少：

```text
MarketKline
MarketDataSource
MarketDataChannel
receivedAt(QspClock)
correlationId
```

Gateway不得自己save DB，也不得调用Strategy/Trading。

## 9.4 Lifecycle

必须表达：

```text
DISCONNECTED
CONNECTING
CONNECTED
RECONNECTING
FAILED
```

Gateway通知Market Application连接变化，但不决定MarketReadiness。

## 9.5 Reconnect

非正常断开：

```text
exponential backoff
+ upper bound
+ small jitter
```

配置化。

重连后恢复所需subscription，但：

```text
one logical subscription → one active physical subscription
```

不能不断叠加。

## 9.6 CONNECTED ≠ READY

严禁：

```text
onConnected → setReadiness(READY)
```

连接恢复只触发W07的gap/recovery/reconciliation。

## 9.7 Shutdown

Graceful shutdown必须阻止后续 reconnect。

## 9.8 Tests

Mock WebSocket：

```text
connect
subscribe
OPEN frame
CLOSED frame
mapping
listener
disconnect
reconnect
backoff
resubscribe
no duplicate subscription
shutdown stops reconnect
```

所有等待通过 controllable scheduler，不做30秒真实sleep。

---

# 10. M2-W05 — Kline Processing & Closed Event

## 10.1 One Processing Path

所有来源统一：

```text
Gateway / Recovery
→ MarketKlineEnvelope
→ ProcessMarketKlineUseCase
→ Validate
→ Atomic Repository Transition
→ KlineProcessingResult
```

Recovery严禁直接SQL insert绕过核心processor。

## 10.2 Processing Result

至少：

```text
key
action
previousState
currentState
persisted
firstCloseTransition
closedEventCreated
reasonCode
```

Action：

```text
INSERTED
UPDATED
CLOSED
IGNORED
REJECTED
```

ReasonCode至少：

```text
NEW_OPEN_KLINE
OPEN_KLINE_UPDATED
NEW_CLOSED_KLINE
OPEN_TO_CLOSED
DUPLICATE_OPEN
DUPLICATE_CLOSED
STALE_OPEN_AFTER_CLOSED
OUTDATED_OPEN_UPDATE
CLOSED_DATA_CONFLICT
INVALID_KLINE
PERSISTENCE_FAILED
```

## 10.3 Policies

### LIVE

第一次接受的正常最新 CLOSED，在 Market runtime允许正式推进且符合live boundary时，可以创建正式 `KlineClosedEvent`。

### RECOVERY

补齐历史CLOSED，必须持久化，但默认：

```text
do not emit as fresh live opportunities
```

### IMPORT

历史导入，同样不产生production fresh event。

### REPLAY

只预留语义，M6实现；不能把Replay event混入production Live event bus。

## 10.4 Closed Event

至少：

```text
eventId
symbol
interval
openTime
closeTime
occurredAt
correlationId
```

不得含Binance DTO。

关键原则：

```text
No Durable CLOSED Fact
→ No Formal Closed Event
```

使用Spring transaction + Spring Modulith transactional publication，使：

```text
DB commit succeeds
→ event becomes deliverable
```

DB rollback则无正式event effect。

若下游consumer临时失败，不删除Market fact。跨模块delivery必须按 at-least-once 设计，不能承诺transport exactly-once。

逻辑重复仍由：

```text
symbol + interval + openTime
```

识别。

## 10.5 Tests

至少：

```text
OPEN no event
OPEN→CLOSED LIVE one event
ABSENT→CLOSED allowed
DUPLICATE CLOSED no second event
CLOSED→OPEN ignored
conflicting CLOSED no event
rollback no event
RECOVERY CLOSED no fresh live event
correlation propagated
consumer failure does not delete Kline
```

---

# 11. M2-W06 — Gap & Freshness

## 11.1 Gap Sequence

固定interval：

```text
previous.openTime + interval.duration
= next expected openTime
```

如果下一根更晚，则Gap。

Duplicate不算Gap。

OPEN不能填补Closed continuity：

```text
12:00 CLOSED
12:15 OPEN
12:30 CLOSED
→ 12:15 CLOSED still missing
```

## 11.2 Missing Range

连续缺失：

```text
12:15, 12:30, 12:45
```

合并为：

```text
[12:15, 13:00)
```

便于REST分页恢复。

## 11.3 MarketGapReport

至少：

```text
symbol
interval
missingRanges
latestClosed
expectedLatestClosed
stale
generatedAt
```

Gap detector尽量纯函数，输入已排序Closed序列，输出report。

## 11.4 Freshness

即使内部连续，latest Closed过旧仍是STALE。

所有“现在”计算使用QspClock。

Expected Closed Boundary按：

```text
UTC interval boundary
+ configured allowedCloseDelay
```

不得散布硬编码“16分钟”。

仍处在close grace的当前candle不得误判为missing。

空数据库：

```text
UNKNOWN / NOT_READY
```

不得HEALTHY。

## 11.5 Tests

至少：

```text
continuous
single gap
consecutive gaps
separated gaps
duplicate
OPEN ignored
1m/15m/1h
UTC timezone independence
before close
within grace
after grace
empty history
```

---

# 12. M2-W07 — Recovery / Reconciliation / Live Boundary

## 12.1 Recovery State Machine

至少：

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

这是 `market.application/runtime` 状态，不是MarketKline字段。

## 12.2 Startup Safety

应用启动：

```text
MarketReadiness = NOT_READY
MarketDataQuality = UNKNOWN
```

严禁 application started 后直接READY。

## 12.3 Startup Flow

对每个configured `(symbol, interval)`：

```text
1. prepare/establish WebSocket
2. block formal live progression
3. query persisted latest CLOSED
4. compute expected latest closed boundary
5. REST fetch bounded recent history as needed
6. detect gaps
7. ProcessMarketKlineUseCase(RECOVERY)
8. re-check continuity
9. reconcile overlap
10. establish live boundary
11. evaluate readiness
```

## 12.4 REST/WS Race Window

必须覆盖：

```text
REST sync completes
→ before stream active
→ new candle closes
```

推荐：

```text
connect stream
→ buffer/accept observations with live progression disabled
→ REST reconcile
→ process buffered/current facts
→ establish live boundary
→ READY
```

如采用其他方案，必须有自动测试证明没有恢复盲区。

## 12.5 Buffer Bounds

启动/重连buffer必须按 count/time/bytes有界。Overflow不能静默丢弃后仍READY，应进入NOT_READY/DEGRADED并重新reconcile。

## 12.6 Recovery

正式链：

```text
GapReport
→ bounded MarketHistoryGateway query
→ normalize MarketKline
→ ProcessMarketKlineUseCase(RECOVERY)
→ re-run continuity
```

Recovery必须幂等：重复run、partial restart、duplicate REST page最终收敛到相同PostgreSQL facts。

## 12.7 Pagination / Bounds

至少配置：

```text
maxPagesPerRun
maxLookbackDuration
requestTimeout
overallRecoveryTimeout
initialHistoryLookback or bootstrapBars
```

数据库为空时不能默认拉取全部Binance历史。

Pagination必须有显式推进cursor/boundary，禁止 response not empty但cursor不前进的死循环。

`bootstrapBars`不能硬编码EMA/RSI等Indicator需求。

## 12.8 Reconciliation

Recovery不仅补缺失，还要比较overlap：

```text
Persisted CLOSED
REST CLOSED
WebSocket CLOSED
```

同KlineKey：

```text
same market facts → consistent
different CLOSED facts → conflict
```

建议 `reconciliationBars` > 1，不只检查最后一根。

冲突：

```text
MarketDataQuality = INCONSISTENT
Readiness != READY
```

不得silent overwrite。

## 12.9 Live Boundary

Recovery完成后必须明确哪一根之后才可重新作为fresh LIVE progression。

核心：

```text
historical recovered CLOSED
≠ fresh live opportunity
```

不能仅靠 `receivedAt > reconnectAt` 猜，因为REST/WS overlap会交错。

必须通过明确 `liveBoundary` / generation机制保证：

```text
recoveredThrough and earlier → recovery history
first later valid stream CLOSED → eligible fresh LIVE close
```

## 12.10 Reconnect Flow

```text
READY
→ DISCONNECTED
→ RECONNECTING
→ CONNECTED
→ BACKFILLING
→ RECONCILING
→ live boundary
→ READY
```

`CONNECTED`中间状态绝不等于READY。

## 12.11 Single Flight

同一 `(symbol, interval)` 同时只能有一个active recovery orchestration。重复disconnect/gap signal不得启动N个并发恢复。

V1单active application instance，不为此引入Redis distributed lock/Kafka leader election。

## 12.12 Tests

至少：

```text
empty DB bootstrap
recent DB no gap
single gap
large paginated gap
partial page then restart
duplicate recovery
REST timeout/429
max pages reached
overall timeout
WS close during REST recovery
REST/WS overlap same facts
REST/DB conflicting CLOSED
buffer overflow
reconnect multiple missed candles
live boundary suppresses history
first fresh close after boundary emits once
single-flight recovery
```

---

# 13. M2-W08 — Market Readiness / Status / Read API

## 13.1 Readiness Is Derived

禁止：

```java
setReady(true)
```

MarketReadinessEvaluator至少输入：

```text
connectionState
recoveryState
dataQuality
latestClosed
expectedLatestClosed
freshness
gap state
conflict state
live boundary
```

输出：

```text
NOT_READY / READY / DEGRADED
+ reasonCodes
+ asOf
```

## 13.2 READY Conditions

至少全部满足：

```text
connection = CONNECTED
recovery stable = READY
quality = HEALTHY
no unresolved gap
latest CLOSED fresh
no reconciliation conflict
live boundary established
```

典型NOT_READY：

```text
startup
disconnected/reconnecting
backfilling/reconciling
no closed data
gap
stale
conflict
failed
```

Market只暴露Readiness，不调用Trading `disableTrading()`。

## 13.3 Reason Codes

建议至少：

```text
STARTING
STREAM_DISCONNECTED
STREAM_RECONNECTING
NO_CLOSED_DATA
LATEST_CLOSED_STALE
GAP_PRESENT
RECOVERY_IN_PROGRESS
RECONCILIATION_IN_PROGRESS
CLOSED_DATA_CONFLICT
LIVE_BOUNDARY_NOT_ESTABLISHED
HEALTHY
```

不要只返回 `ready=true/false`。

## 13.4 Runtime State Per Stream

状态key必须是：

```text
(symbol, interval)
```

V1虽然只有一个stream，也不要写成单global boolean。

Restart时重新从NOT_READY开始计算，不能从旧Redis/memory直接恢复READY。

## 13.5 Public Read API

建议：

```http
GET /api/v1/market/status
GET /api/v1/market/klines
GET /api/v1/market/klines/latest-closed
```

实际路径若既有正式规范不同，服从正式API contract。

所有GET严格只读：

```text
no WebSocket connect
no Binance REST call
no recovery
no repair
no event publication
```

页面读取DB/runtime projection，不把GET变成修复操作。

## 13.6 DTO Semantics

OHLCV遵M1 Decimal String；时间ISO-8601 Instant；列表bounded cursor。

Status至少展示：

```text
symbol
interval
connectionState
recoveryState
dataQuality
readiness
latestClosed
expectedLatestClosed
hasGap
conflict
lastMessageReceivedAt
asOf
reasonCodes
```

业务 `NOT_READY` 通常仍HTTP 200返回事实，不应错误变成500。

## 13.7 Tests

至少：

```text
READY matrix
CONNECTED + gap
CONNECTED + stale
CONNECTED + conflict
RECONNECTING
BACKFILLING
successful recovery→READY
status API no side effects
history API no side effects
empty history
bounded history
invalid symbol/interval/range
Decimal strings
Instant JSON
```

---

# 14. Observability

至少提供低基数metrics：

```text
market_ws_connection_state
market_ws_reconnect_total
market_kline_received_total
market_kline_processed_total
market_kline_duplicate_total
market_kline_closed_transition_total
market_kline_conflict_total
market_gap_detected_total
market_recovery_run_total
market_recovery_failure_total
market_readiness_state
market_data_age_seconds
```

不得以 `openTime`、eventId、correlationId、KlineKey作为metric label。

Structured logs按场景包含：

```text
symbol
interval
klineOpenTime
processingPolicy
processingResult
reasonCode
correlationId
recoveryState
```

默认不dump每条raw Binance frame。

CLOSED conflict必须保留足够safe evidence，可记录normalized fact hash/diff，但processing timestamps/source channel差异不应被误判为market fact conflict。

---

# 15. Security / Provider Boundary

Market Public adapter不得拥有交易credential。

未来必须保持：

```text
market.internal.binance
account.internal.binance
trading.internal.binance
```

可以共享极少量纯transport能力，但禁止 `BinanceEverythingClient` 同时掌握market/account/orders等权限。

必须使用标准HTTPS/WSS TLS验证；测试不得通过 trust-all/disable-hostname-verification绕过。

配置非法（URL空、timeout非法、interval不支持等）应fail fast；临时network failure不必杀整个进程，但Readiness不得保持READY。

---

# 16. Idempotency Boundaries

必须永久区分：

```text
Kline Natural-Key Idempotency
≠ HTTP Idempotency-Key
≠ Exchange Order Idempotency
≠ Fill Idempotency
≠ Job Idempotency
```

WebSocket/REST Kline幂等依赖：

```text
KlineKey
+ DB unique constraint
+ atomic state transition
```

不要给WebSocket消息生成HTTP `Idempotency-Key`。

Recovery idempotency同样依赖自然键和CLOSED terminal semantics。

---

# 17. Failure Matrix

至少定义并测试：

```text
WS disconnect
WS malformed message
REST timeout
REST 429
REST 5xx
DB unavailable
DB unique race
concurrent close
application restart
buffer overflow
reconciliation conflict
stale latest close
```

每个Fault必须能回答：

```text
Was data persisted?
Was formal event emitted?
What is DataQuality?
What is Readiness?
Will recovery/retry occur?
```

关键结果：

```text
DB commit failure → no formal event
WS disconnect → readiness not READY
REST recovery failure → readiness not READY
CLOSED conflict → INCONSISTENT, no overwrite
mapping failure affecting continuity → recovery/degraded, not silent READY
```

---

# 18. Threading / Backpressure

WebSocket callback不得执行长REST recovery或重查询。

可用bounded executor/queue，但禁止：

```text
new Thread per message
unbounded message queue
unbounded startup buffer
```

若pressure导致可能丢消息：

```text
DataQuality degraded
→ reconciliation/recovery
```

不能silent drop继续READY。

单Kline DB transaction保持短小，绝不包含REST/WebSocket network call或sleep。

---

# 19. Architecture Tests

至少自动验证：

```text
market.domain does not depend on Binance DTO
market.api does not depend on market.internal.binance
market does not depend on strategy
market does not depend on trading
other modules do not depend on market.internal
market.domain does not depend on jOOQ/web
```

Spring Modulith verification必须继续通过。

---

# 20. Testing Strategy

必须包含：

```text
MarketSymbolTest
MarketIntervalTest
MarketKlineTest
KlineKeyTest
MarketKlineRepositoryIT
MarketKlineConcurrencyIT
MarketKlineQueryIT
BinanceMarketMapperTest
BinanceRestMarketClientTest
BinanceWebSocketClientTest
BinanceReconnectTest
ProcessMarketKlineUseCaseTest
KlineClosedEventIntegrationTest
MarketGapDetectorTest
MarketFreshnessEvaluatorTest
MarketRecoveryCoordinatorTest
MarketReconciliationTest
MarketReadinessEvaluatorTest
MarketReadApiTest
MarketArchitectureTest
```

命名可调整，语义覆盖不可减少。

规则：

```text
PostgreSQL critical tests → Testcontainers
Gateway → Mock HTTP/WS
Freshness/timeout → QspClock + controllable scheduler
No real Binance internet in normal CI
No long sleep tests
```

建议额外property test：随机连续时间序列删除若干元素，GapDetector必须恰好报告缺失ranges。

---

# 21. Implementation Documentation

M2实施后至少生成/更新：

```text
docs/backend/MARKET-DOMAIN.md
docs/backend/MARKET-PERSISTENCE.md
docs/backend/BINANCE-MARKET-GATEWAY.md
docs/backend/KLINE-PROCESSING.md
docs/backend/MARKET-RECOVERY.md
docs/backend/MARKET-READINESS.md
```

如已有同义文件，更新而不是制造重复文档。

`AGENTS.md`至少增加：

```text
Market Domain must not depend on Binance DTO.
Use OPEN/CLOSED as canonical backend KlineState.
Only CLOSED can become formal Strategy input.
Recovery Klines must not become fresh Live triggers.
PostgreSQL is authoritative for Kline history.
Do not access market.internal from other modules.
Do not call Strategy/Trading from Market.
Do not infer CLOSED from local wall clock.
Do not silently overwrite conflicting CLOSED facts.
```

PROJECT_STATUS / WORK-QUEUE / WORK-UNIT-LOG / RISK-REGISTER同步更新。

---

# 22. QSP-15E Requirements

QSP-13C至少登记：

```text
QSP-15E-REQ-001 Market domain must remain exchange-independent and Binance DTOs must stay inside market.internal.binance
QSP-15E-REQ-002 Kline identity must be symbol + interval + openTime regardless of UUID
QSP-15E-REQ-003 backend KlineState must use OPEN/CLOSED and CLOSED must be terminal
QSP-15E-REQ-004 formal strategy progression must never consume OPEN Klines
QSP-15E-REQ-005 market decimals must preserve BigDecimal/NUMERIC exactness end-to-end
QSP-15E-REQ-006 Market Time and Processing Time must remain distinct and use Instant/UTC
QSP-15E-REQ-007 PostgreSQL must be authoritative Market history and Redis must remain rebuildable
QSP-15E-REQ-008 market_kline must enforce UNIQUE(symbol, interval, open_time)
QSP-15E-REQ-009 OPEN updates must update one candle identity rather than create duplicate rows
QSP-15E-REQ-010 concurrent close observations must produce only one first-close transition
QSP-15E-REQ-011 CLOSED must not be downgraded by late OPEN messages
QSP-15E-REQ-012 conflicting CLOSED facts must not be silently overwritten
QSP-15E-REQ-013 KlineClosedEvent must become deliverable only after durable CLOSED commit
QSP-15E-REQ-014 consumers must assume at-least-once event delivery
QSP-15E-REQ-015 RECOVERY/IMPORT facts must not masquerade as fresh Live opportunities
QSP-15E-REQ-016 WebSocket CONNECTED must remain distinct from MarketReadiness READY
QSP-15E-REQ-017 Binance public market access must not require trading/account secrets
QSP-15E-REQ-018 WebSocket must remain primary realtime and REST bounded history/recovery support
QSP-15E-REQ-019 Binance symbol/interval mapping must be centralized and unsupported values must fail explicitly
QSP-15E-REQ-020 automated tests must not depend on real Binance internet
QSP-15E-REQ-021 reconnect must restore subscriptions without duplicating one logical stream
QSP-15E-REQ-022 reconnect must trigger recovery/reconciliation rather than directly READY
QSP-15E-REQ-023 gap detection must operate on CLOSED continuity and OPEN must not fill it
QSP-15E-REQ-024 consecutive missing candles must be merged into bounded missing ranges
QSP-15E-REQ-025 freshness must be evaluated independently using QspClock and close-delay tolerance
QSP-15E-REQ-026 startup/reconnect must cover the REST/WebSocket race window
QSP-15E-REQ-027 recovery must be idempotent across retries, duplicate pages and restart
QSP-15E-REQ-028 recovery pagination/lookback/timeouts must be bounded
QSP-15E-REQ-029 recovery must use ProcessMarketKlineUseCase rather than direct SQL
QSP-15E-REQ-030 reconciliation must compare overlap and surface different CLOSED facts as INCONSISTENT
QSP-15E-REQ-031 an explicit live boundary must separate recovered history from later fresh Live close
QSP-15E-REQ-032 MarketReadiness must be derived from connection/recovery/quality/freshness/gap/conflict/boundary
QSP-15E-REQ-033 startup must begin NOT_READY and cannot become READY before initialization succeeds
QSP-15E-REQ-034 MarketReadiness must not directly mutate Trading/Live controls
QSP-15E-REQ-035 Market GET APIs must be read-only and must not trigger Binance/recovery/repair/event side effects
QSP-15E-REQ-036 cross-module Market reads must use market.api rather than market.internal/table access
QSP-15E-REQ-037 buffers/queues/retries must be bounded and failure must degrade readiness rather than silently lose data
QSP-15E-REQ-038 M2 must not introduce Indicator/Signal/StrategyDecision/Trading/Order/Fill/AI authority
QSP-15E-REQ-039 M2 verification must include PostgreSQL concurrency, mock REST/WS, recovery, readiness and event failure paths
QSP-15E-REQ-040 Codex may mark M2 READY_FOR_REVIEW but must not self-declare ACCEPTED
```

建议全部Q0。

---

# 23. Exit Review

M2-EXIT-B01不得新增业务功能，只执行验证。

必须运行：

```text
cd unx
./mvnw verify
```

并确认：

```text
Spring Modulith verify PASS
fresh PostgreSQL migration PASS
Flyway validate PASS
jOOQ generation PASS
Market concurrency tests PASS
Mock REST suite PASS
Mock WebSocket/reconnect suite PASS
Kline transition suite PASS
Event commit/rollback suite PASS
Gap/Freshness suite PASS
Recovery/restart/race suite PASS
Readiness matrix PASS
Read API side-effect tests PASS
M0/M1 regression PASS
```

Exit时必须仍然不存在：

```text
Binance order client
private user stream
trading API secret
Indicator
Signal
Strategy Runtime
Order/Fill
Live execution
AI provider
```

Codex只能把M2标：

```text
READY_FOR_REVIEW
```

不能自行 `ACCEPTED`。

---

# 24. Rejection Conditions

任一即不能进入M3：

```text
Binance DTO leaks into Market domain/public API
Kline identity depends only on UUID
backend introduces second IN_PROGRESS Kline enum
OPEN can trigger formal Strategy input
CLOSED can revert to OPEN
financial Market values use double/float
no natural unique constraint
duplicate candle rows possible
conflicting CLOSED silently overwrites
concurrent CLOSED produces multiple first-close transitions
public Market requires trading API secret
normal tests call real Binance
unsupported interval silently falls back
WS reconnect creates duplicate subscriptions
REST polling replaces normal realtime stream
Recovery bypasses processor/direct SQL
Market directly calls Strategy/Trading
DB rollback still emits formal closed event
Recovery backfill emits fresh Live events
CONNECTED directly sets READY
startup starts READY
Gap/Stale/Conflict still READY
REST/WS race window unresolved
Recovery pagination/buffer unbounded
GET status/history triggers recovery or Binance network
```

---

# 25. M2 Completion Report

必须输出：

```text
Milestone: M2
State: READY_FOR_REVIEW | BLOCKED | REWORK_REQUIRED
Source Revision:

Domain:
- MarketSymbol:
- MarketInterval:
- KlineKey:
- MarketKline:
- KlineState:
- invariants:

Public API:
- query:
- status:
- KlineClosedEvent:

Persistence:
- migration:
- market_kline:
- unique key:
- numeric precision:
- indexes:
- atomic transition:
- first close:
- conflict handling:

Binance REST:
- configuration:
- mapping:
- query bounds:
- retry:
- mock tests:

Binance WebSocket:
- subscription:
- connection states:
- reconnect:
- resubscribe:
- mock tests:

Processing:
- policies:
- actions:
- reason codes:
- duplicate/conflict behavior:

Closed Event:
- transaction boundary:
- delivery semantics:
- correlation:
- recovery suppression:

Gap / Freshness:
- gap detector:
- missing ranges:
- expected boundary:
- close grace:

Recovery:
- startup:
- pagination:
- bounds:
- restart:
- race window:
- buffering:
- reconciliation:
- live boundary:

Readiness:
- recovery states:
- data quality:
- readiness evaluator:
- reason codes:
- status API:

Observability:
- logs:
- metrics:

Tests:
- unit:
- PostgreSQL:
- concurrency:
- REST mock:
- WS mock:
- recovery:
- readiness:
- architecture:

Verification:
- commands:
- results:

QSP-15E Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- ...

Deferred To M3:
- indicators
- signals
- strategy runtime
- StrategyDecision

Deferred To Later:
- retention/archive
- governed market-data repair
- multi-exchange

Blockers:
- ...

Recommended Next:
- M3 Deterministic Strategy Runtime

Ready For Review:
- YES / NO
```

---

# 26. Acceptance Criteria

M2 至少必须满足以下全部硬标准：

1. Market domain 与 Binance DTO完全隔离。  
2. `KlineKey = symbol + interval + openTime`。  
3. backend canonical state只有OPEN/CLOSED。  
4. CLOSED terminal。  
5. OPEN不能成为正式Strategy输入。  
6. BigDecimal/NUMERIC exactness保持。  
7. Market Time与Processing Time分离。  
8. PostgreSQL是Market历史source of truth。  
9. Redis若使用必须可重建。  
10. `market_kline` natural unique constraint存在。  
11. OPEN update不生成新row。  
12. OPEN→CLOSED原子。  
13. ABSENT→CLOSED合法。  
14. duplicate CLOSED不产生second first-close。  
15. CLOSED→OPEN被阻止。  
16. different CLOSED成为conflict而非overwrite。  
17. concurrent close只有一个first-close winner。  
18. Repository不泄漏jOOQ Record。  
19. history bounded `[from,to)` 且ASC。  
20. 无无界findAll。  
21. Public Market数据不需要Secret。  
22. REST/WS mapping centralized。  
23. REST和WS DTO分离。  
24. `x=true`映射CLOSED。  
25. 不以local clock猜CLOSED。  
26. WebSocket是primary realtime。  
27. REST只用于history/init/recovery/reconciliation。  
28. 普通tests无真实Internet。  
29. Reconnect bounded。  
30. Reconnect不重复subscription。  
31. CONNECTED不等于READY。  
32. Processor是统一ingestion入口。  
33. Recovery不得direct SQL。  
34. LIVE/RECOVERY/IMPORT/REPLAY policy分离。  
35. Recovery history不fresh-trigger。  
36. Formal event只在durable close commit后可deliver。  
37. Rollback无formal close event。  
38. Event delivery按at-least-once。  
39. Gap detector只看CLOSED continuity。  
40. OPEN不能填Closed gap。  
41. Missing candles合并range。  
42. Freshness独立于Gap。  
43. Freshness使用QspClock。  
44. Close grace配置化。  
45. Startup从NOT_READY开始。  
46. Recovery分页/lookback/timeout有界。  
47. Recovery可重入/重启收敛。  
48. REST/WS race window有自动测试。  
49. Startup/reconnect buffer有界。  
50. Reconciliation检查overlap。  
51. conflicting CLOSED导致INCONSISTENT。  
52. Live boundary显式。  
53. Recovery candles不能越过live boundary成为fresh事件。  
54. Readiness由Evaluator派生。  
55. READY要求Connected/Healthy/Fresh/NoGap/NoConflict/Boundary。  
56. Market不直接mutate Trading/Live control。  
57. Status提供reason codes。  
58. GET Market API严格只读。  
59. GET不调用Binance。  
60. GET不启动Recovery/Repair/Event。  
61. Other modules只通过market.api读取。  
62. Runtime queue/buffer/retry均有界。  
63. TLS验证不关闭。  
64. Invalid config fail fast。  
65. 无Synthetic Candle。  
66. 无Silent Historical Repair。  
67. 无TimescaleDB/ClickHouse/Kafka提前引入。  
68. 无Indicator/Signal/Strategy Runtime实现。  
69. 无Trading/Order/Fill实现。  
70. 无Binance private/order client。  
71. 无AI。  
72. Spring Modulith architecture verification通过。  
73. PostgreSQL concurrency tests通过。  
74. Mock REST/WS tests通过。  
75. Recovery deterministic/restart tests通过。  
76. Event commit/rollback tests通过。  
77. Readiness matrix通过。  
78. M0/M1 regression通过。  
79. `./mvnw verify`实际执行。  
80. 未执行检查必须标 `NOT RUN`。  
81. QSP-15E requirements已登记。  
82. 文档/AGENTS/PROJECT_STATUS/WORK-QUEUE/WORK-UNIT-LOG已同步。  
83. 无silent Q0 defer。  
84. Codex只标READY_FOR_REVIEW。  
85. 下一Milestone只推荐M3。

---

# 27. Final Constraint

M2 必须始终把外部协议转换成 QSP 自己的市场事实：

```text
External Protocol
→ QSP Market Fact
```

绝不：

```text
Binance DTO
→ Strategy
```

Market identity必须：

```text
MarketSymbol
+ MarketInterval
+ openTime
```

Kline lifecycle必须：

```text
OPEN → CLOSED
```

正式策略入口只允许：

```text
CLOSED
```

但必须始终理解：

```text
CLOSED ≠ Automatically Fresh Live Trigger
```

Persistence必须：

```text
MarketKline
→ Atomic PostgreSQL State
→ First Durable Close Fact
```

Event必须：

```text
Durable CLOSED Fact
→ Commit
→ KlineClosedEvent Deliverable
```

Recovery必须：

```text
Detect Gap / Stale
→ Bounded REST Query
→ ProcessMarketKlineUseCase(RECOVERY)
→ Persist
→ Re-check
→ Reconcile
→ Establish Live Boundary
→ Evaluate Readiness
```

绝不：

```text
REST rows
→ direct SQL
→ READY
```

Readiness必须：

```text
Connection
+ Data Quality
+ Recovery State
+ Freshness
+ Gap State
+ Reconciliation
+ Live Boundary
→ MarketReadinessEvaluator
```

绝不：

```text
WebSocket CONNECTED
→ setReady(true)
```

必须始终成立：

```text
MarketKline
= normalized exchange-independent market fact

KlineKey
= symbol + interval + openTime

CLOSED
= terminal authoritative candle state

KlineClosedEvent
= notification of a committed eligible close fact, not the fact itself

MarketDataQuality
= continuity/freshness/consistency assessment

MarketReadiness
= derived permission for formal downstream market progression, not Trading approval

Recovery
= convergence of PostgreSQL market history with authoritative public market observations

LiveBoundary
= boundary preventing recovered history from masquerading as fresh Live opportunity

M2
= trusted Closed Kline foundation for the deterministic Strategy Runtime
```

只有当系统能清楚回答：

```text
这一根Kline的自然身份是什么？
为什么重复WS消息不会插两条？
为什么同一根Candle从OPEN更新多次仍然是一根？
为什么CLOSED以后不能被迟到OPEN覆盖？
为什么REST与WS给出不同CLOSED时不能last-write-wins？
为什么DB commit失败时不能发布KlineClosedEvent？
为什么event consumer仍要按at-least-once设计？
为什么WebSocket CONNECTED并不等于Market READY？
为什么无Gap还不够，还需要Freshness？
为什么Recovery补回的历史Candle不能成为新的Live触发？
启动时REST与WebSocket之间的race window怎么处理？
为什么Recovery必须建立live boundary？
Redis全部丢失后Market历史还在吗？
为什么Market不能直接调用Strategy或Trading？
```

M2 才真正达到让 M3 Deterministic Strategy Runtime 安全依赖它的成熟度。
