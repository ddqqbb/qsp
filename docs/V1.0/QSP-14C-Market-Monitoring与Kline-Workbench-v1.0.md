# QSP-14C Market Monitoring 与 Kline Workbench v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Market Monitoring / Kline Workbench / Market Readiness / Data Quality / Indicator & Trading Overlay  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/market`
> - `/market/klines`
> - `/market/health`
> - `/market/recovery`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03B-Binance行情网关-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`

---

# 1. Objective

Market 页面是 QSP 最基础、也是最容易产生“看起来对、实际上语义错”的 UI 区域之一。

如果设计不严格，很容易出现：

```text
正在形成中的15m Kline
→ 被当成正式closed Kline显示
→ Operator误以为策略已确认信号

WS收到最新价格
→ 图表更新
→ 前端自己重新计算EMA/RSI
→ 与StrategyRuntime的Indicator不一致

REST补回历史Kline
→ Signal Edge重新出现
→ UI把它画成“刚刚触发BUY”

Market恢复完成
→ 但中间存在gap
→ 图表看起来连续，没有任何提示

Kline receivedAt很新
→ closeTime其实很旧
→ UI误显示Market fresh

Open Kline价格波动
→ 被画成与closed candle同样的实体
→ 用户看不出策略不会用它做正式决策

Order/Fill marker画在图上
→ marker时间取createdAt而不是实际event/fill time
→ 视觉因果关系错误

Historical Backtest视图
→ 与Live Market视图混在同一个时间轴
→ 用户误认为历史Decision是实时Decision

不同StrategyVersion的Signal/Decision
→ overlay混在一起
→ 无法判断哪个版本产生了哪个交易

当前Champion已更新
→ 旧Position entry marker被错误归到新Champion
```

因此 14C 正式建立：

```text
Market Authority
→ Market Read Model
→ Market Scope
→ Kline Series
→ Closed / In-Progress Separation
→ Data Quality / Gap / Recovery
→ Market Readiness
→ Indicator Overlay
→ Signal / Edge / Decision Overlay
→ Order / Fill / Position Overlay
→ Provenance
→ Time Axis
→ Live Incremental Update
→ Historical Range Load
→ Deep Links
```

核心原则：

> **Kline Workbench 是“市场事实 + 策略解释 + 交易结果”的观察工作台，不是前端指标引擎、策略运行时或交易执行器。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Market Price
≠ Closed Kline

In-Progress Kline
≠ Closed Kline

Closed Kline
≠ Strategy Signal

Indicator
≠ Signal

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

Fill
≠ Position

Market Readiness
≠ Strategy Readiness

Market Readiness
≠ Live Readiness

Market WS Connected
≠ Market Data Complete

Latest Price Fresh
≠ Closed Kline Fresh

Kline ReceivedAt
≠ Kline Event Time

Kline OpenTime
≠ Kline CloseTime

Exchange Event Time
≠ QSP Received Time

Historical Replay
≠ Live Market

Recovery Replay
≠ Fresh Live Trigger

Backfilled Kline
≠ Newly Closed Live Kline

Chart Marker
≠ Business Authority

Frontend Indicator
≠ Runtime Indicator

Chart Zoom
≠ Query Authorization

Visible Data
≠ Complete Data

No Gap Marker
≠ Data Complete

Current Champion
≠ Originating StrategyVersion Of Historical Trade

Last Signal GREEN
≠ Signal Ready

Price Up
≠ BUY Signal

Price Down
≠ SELL Signal

Taker Buy Ratio
≠ Guaranteed Buy Pressure Truth

Volume Spike
≠ Trade Trigger

Chart Refresh
≠ Market Recovery

Page Load
≠ REST Backfill Command

UI Retry
≠ Domain Recovery Command
```

---

# 3. Core Invariants

必须永久成立：

```text
formal strategy overlays
must use persisted/runtime-authoritative Indicator/Signal/Decision results

frontend
must not recompute authoritative indicators

frontend
must not recompute authoritative signal state

frontend
must not derive Signal Edge from color transitions locally

frontend
must not derive StrategyDecision from Signal

frontend
must not infer Order from Decision

frontend
must not infer Fill from Order status

formal closed Kline
must be visually distinct from in-progress Kline

recovery/backfill Klines
must preserve provenance

recovery replay Signal Edge
must never be rendered as fresh Live trigger

Market gap
must be visible when known

Market readiness
must come from backend

data freshness
must be explicit

timestamp provenance
must be explicit where operationally relevant

all monetary/quantity values
must preserve DecimalString precision

symbol
must not be hardcoded to BTCUSDT

interval
must not be hardcoded to 15m

exchange
must not be hardcoded into route naming

Kline query
must be bounded

historical range query
must use deterministic ordering

SSE update
must not create duplicate Kline

same (symbol, interval, openTime)
must render as one logical Kline

out-of-order updates
must not regress a newer closed state

closed Kline
must not become open again

chart
must remain read-only

page load
must not trigger formal recovery

page load
must not trigger strategy evaluation

page load
must not trigger order execution

manual chart interaction
must not mutate business state

all trading markers
must deep-link to authoritative entities

all Strategy overlays
must identify StrategyVersion

all historical Position/Order overlays
must preserve originating StrategyVersion where relevant

UNKNOWN / STALE / GAP / RECOVERING
must never appear as healthy normal state
```

---

# 4. Scope

本规格定义：

```text
Market Overview
Kline Workbench
Market Scope Selector
Symbol Selector
Interval Selector
Live vs Historical Mode
Kline Series
Closed Candle
In-Progress Candle
Kline Provenance
Market Readiness
Data Freshness
Data Quality
Gap Visualization
Recovery Visualization
Indicator Overlay
Signal Overlay
Signal Edge Overlay
StrategyDecision Overlay
Order Overlay
Fill Overlay
Position Overlay
Volume Panel
Taker Buy Ratio Panel
Indicator Panel
Crosshair
Time Axis
Price Axis
Zoom / Pan
Range Loading
SSE Updates
REST Snapshot / Pagination
Deep Links
Export Snapshot Metadata
Permissions
API Contracts
Frontend Architecture
Performance
Testing
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
manual trading terminal
click-chart-to-order
drag stop-loss/order line
TradingView full clone
custom Pine Script
frontend indicator authoring
frontend strategy execution
frontend signal generation
chart-based strategy mutation
level-2 order book heatmap
full tick-by-tick market replay UI
multi-exchange arbitrage UI
mobile-first trading chart
drawing-tool suite
social annotations
public chart sharing
```

---

# 6. Primary Routes

正式：

```text
/market
/market/klines
/market/health
/market/recovery
```

---

# 7. Route Purpose

`/market`：

```text
market operational overview
```

`/market/klines`：

```text
Kline Workbench
```

`/market/health`：

```text
readiness / freshness / stream / source health
```

`/market/recovery`：

```text
known gaps / recovery runs / replay provenance
```

---

# 8. Route Names

建议：

```text
market.overview
market.klines
market.health
market.recovery
```

---

# 9. Permissions

至少需要：

```text
MARKET_READ
```

若 12A尚无，扩展 canonical permission catalog。

---

# 10. Optional Overlay Permissions

交易 overlay：

```text
ORDER_READ
FILL_READ
POSITION_READ
```

策略 overlay：

```text
STRATEGY_READ
STRATEGY_DECISION_READ
```

按 canonical permission实际命名复用。

---

# 11. Server-Side Permission Filtering

没有 Order read：

Backend不得把：

```text
Order / Fill details
```

塞进 response再让前端隐藏。

---

# 12. Market Scope

```text
MarketWorkbenchScope
├── exchange
├── marketType
├── symbol
├── interval
├── executionContext
├── strategyVersionRef nullable
└── scopeHash
```

---

# 13. Exchange

V1：

```text
BINANCE
```

但 UI 类型：

```text
ExchangeCode
```

---

# 14. Market Type

V1：

```text
SPOT
```

---

# 15. Symbol

V1 default：

```text
BTCUSDT
```

但来源：

```text
backend active market catalog
```

---

# 16. Interval

V1 default：

```text
15m
```

但 selector必须来自：

```text
supported intervals
```

---

# 17. Execution Context

正式：

```text
LIVE_MARKET
HISTORICAL_DATASET
BACKTEST_RUN
SHADOW_RUN
```

---

# 18. Default

`/market/klines`：

```text
LIVE_MARKET
```

---

# 19. Historical Context

如果从 Backtest detail跳入：

```text
BACKTEST_RUN
```

必须显著显示：

```text
Historical Replay
```

---

# 20. Shadow Context

显著显示：

```text
Shadow / No Production Orders
```

---

# 21. Live Context

显著显示：

```text
Live Market Observation
```

但：

```text
Live Market
≠ Live Trading Enabled
```

---

# 22. Scope URL State

建议：

```text
/market/klines?symbol=BTCUSDT&interval=15m
```

---

# 23. Historical Context URL

例如：

```text
/market/klines?context=BACKTEST_RUN&runId=...
```

---

# 24. No Secret Query Params

---

# 25. Workbench Header

至少展示：

```text
Exchange
Market Type
Symbol
Interval
Execution Context
Market Readiness
Last Closed Kline
Data Freshness
WS State
Gap State
```

---

# 26. Production Context

沿用 14A GlobalContextBar。

---

# 27. Kline Authority Model

正式 Kline：

```text
Kline
├── symbol
├── interval
├── openTime
├── closeTime
├── open
├── high
├── low
├── close
├── volume
├── quoteVolume
├── takerBuyBaseVolume
├── takerBuyQuoteVolume
├── closed
├── source
├── receivedAt
├── recoveryProvenance nullable
└── revision
```

字段以 03A~03D正式模型为准。

---

# 28. Financial / Quantity Precision

所有：

```text
OHLCV
quoteVolume
taker volume
```

API：

```text
DecimalString
```

---

# 29. Chart Number Conversion

ECharts绘制时可转为 JS number，

但：

```text
raw DecimalString must remain available
```

tooltip/detail展示使用原始精度。

---

# 30. In-Progress Kline

如果市场网关提供：

```text
open candle
```

只能作为：

```text
display-only transient market observation
```

---

# 31. In-Progress Visual

必须明显区别：

```text
dashed/outlined/transparent-like semantic style
```

具体颜色不在本规格固定。

---

# 32. In-Progress Label

至少：

```text
IN_PROGRESS
```

---

# 33. Closed Label

无需每根标文字，

但 tooltip必须：

```text
CLOSED
```

---

# 34. No Strategy Overlay On In-Progress Candle Unless Explicitly Observational

正式 StrategyDecision overlay：

```text
closed Kline only
```

---

# 35. In-Progress Updates

同一：

```text
(symbol, interval, openTime)
```

只更新最后一根逻辑 candle。

---

# 36. Closed Transition

```text
IN_PROGRESS
→ CLOSED
```

单向。

---

# 37. No Reverse Transition

```text
CLOSED
→ IN_PROGRESS
```

禁止。

---

# 38. Closed Kline Deduplication

唯一键：

```text
(symbol, interval, openTime)
```

---

# 39. Ordering

图表：

```text
openTime ASC
```

---

# 40. No Client Reorder By receivedAt

---

# 41. Timestamp Semantics

Tooltip至少可显示：

```text
Open Time
Close Time
Received At
Source
```

---

# 42. Default Visible Time

主轴使用：

```text
Kline openTime
```

---

# 43. ReceivedAt

用于：

```text
latency / late delivery inspection
```

不是 candle position。

---

# 44. Event Time vs Receive Time

Market Health页必须解释。

---

# 45. Market Readiness

来自 03E。

至少：

```text
READY
NOT_READY
RECOVERING
FAILED
INDETERMINATE
```

具体 enum以正式实现为准。

---

# 46. No Frontend Readiness Calculation

---

# 47. Readiness Reasons

至少显示：

```text
reasonCodes
```

---

# 48. Readiness As-Of

必须显示。

---

# 49. Last Closed Kline

Market header显示：

```text
openTime
closeTime
receivedAt
age
```

---

# 50. Freshness

来源：

```text
backend market health/read model
```

---

# 51. Gap State

至少：

```text
NONE
DETECTED
RECOVERING
RECOVERED
UNKNOWN
```

按 03E正式模型适配。

---

# 52. Gap Is Data Quality Fact

不是 chart visual artifact。

---

# 53. Gap Visualization

图表上：

```text
gap band / marker / discontinuity indicator
```

---

# 54. Missing Kline

不能：

```text
linearly synthesize candle
```

---

# 55. No Fake Candle

---

# 56. Gap Tooltip

至少：

```text
expected interval
missing openTime range
detectedAt
recovery state
```

---

# 57. Recovery Provenance

Recovery补回 Kline：

必须能标：

```text
source = REST_RECOVERY / equivalent
```

---

# 58. Recovery Visual

可在 tooltip显示：

```text
Recovered
```

不要求永久特殊颜色覆盖整个图。

---

# 59. Recovery Replay Edge

如果后端保存：

```text
Signal Edge during recovery replay
```

必须显示：

```text
REPLAY / NOT LIVE TRIGGER
```

---

# 60. No Fresh Trigger Semantics

---

# 61. Market Overview Page

`/market` 至少展示：

```text
Active symbols
Intervals
Market readiness
WS state
REST recovery state
last closed Kline
known gaps
freshness
latest display price
```

---

# 62. Overview Is Read-Only

---

# 63. Market Health Page

`/market/health` 至少展示：

```text
gateway connection
websocket state
REST health
last event time
last received time
freshness
gap detector
recovery state
clock relationship
rate limit state if available
```

---

# 64. Connection State

至少：

```text
CONNECTED
RECONNECTING
DISCONNECTED
UNKNOWN
```

---

# 65. Connected ≠ Ready

必须同时展示 Readiness。

---

# 66. REST Healthy ≠ WS Healthy

分开。

---

# 67. Latest Price Fresh ≠ Closed Candle Fresh

分开。

---

# 68. Market Recovery Page

`/market/recovery` 至少展示：

```text
active gaps
recovery runs
recovery range
source
bars requested
bars recovered
bars rejected
duplicate count
startedAt
completedAt
result
```

---

# 69. Recovery Result

至少：

```text
RUNNING
PASS
FAIL
INDETERMINATE
```

或复用正式 enum。

---

# 70. Recovery Page Does Not Auto-Run Recovery

---

# 71. Manual Recovery Action

如果未来提供：

必须在：

```text
dedicated governed action
```

另文档设计。

14C V1默认只读。

---

# 72. Kline Workbench Layout

建议：

```text
WorkbenchHeader
├── ScopeSelector
├── MarketStateSummary
└── OverlayToolbar

MainChart
├── Price/Kline Panel
├── Indicator Overlays
├── Trading Markers
└── Crosshair

SubPanels
├── Volume
├── Taker Buy Ratio
├── Indicator Panels
└── Optional Signal Score

Timeline/Event Rail
├── Signal Edges
├── Decisions
├── Orders
├── Fills
├── Gaps
└── Recovery Events

DetailsDrawer
```

---

# 73. No Mandatory Details Drawer

可以实现为：

```text
side panel
```

用于点击 marker后快速查看。

---

# 74. Deep Detail

关键实体仍跳：

```text
dedicated detail route
```

---

# 75. Scope Selector

至少：

```text
Symbol
Interval
Context
StrategyVersion where relevant
```

---

# 76. Selector Change

只触发：

```text
read query
```

---

# 77. No Strategy Mutation

---

# 78. Supported Symbols API

建议：

```text
GET /api/v1/market/catalog
```

---

# 79. Market Catalog DTO

```text
exchange
marketType
symbols
supportedIntervals
defaultSymbol
defaultInterval
```

---

# 80. Catalog Is Not Config Editor

---

# 81. Kline Query API

建议：

```http
GET /api/v1/market/klines
```

Query：

```text
symbol
interval
from
to
limit
cursor
includeInProgress
```

---

# 82. Cursor

opaque。

---

# 83. Default Limit

bounded。

---

# 84. Max Limit

server-defined。

---

# 85. Deterministic Ordering

```text
openTime ASC
```

或 cursor契约固定。

---

# 86. Query Range

必须校验：

```text
from < to
bounded max range where needed
```

---

# 87. Historical Large Range

使用：

```text
cursor pagination / window loading
```

---

# 88. No Entire Multi-Year Dataset On First Load

---

# 89. Initial Live Range

建议：

```text
latest N bars
```

---

# 90. N

配置/前端常量合理 bounded，

不作为 business semantics。

---

# 91. Pan Left

触发：

```text
load older range
```

---

# 92. Pan Right

Live context：

加载至最新。

---

# 93. No Duplicate Merge

按 Kline key merge。

---

# 94. Range Cache

前端可：

```text
cache loaded windows
```

但：

```text
not authority
```

---

# 95. Cache Key

```text
context + symbol + interval + range
```

---

# 96. Strategy Overlay API

建议：

```http
GET /api/v1/market/overlays/strategy
```

Query：

```text
symbol
interval
from
to
strategyVersionId
context
runId nullable
```

---

# 97. Overlay Response

至少：

```text
indicatorSeries
signalSeries
signalEdges
decisions
readiness
provenance
```

---

# 98. Runtime Authority

Live context：

来源：

```text
persisted authoritative StrategyRuntime outputs
```

---

# 99. Backtest Authority

Backtest context：

来源：

```text
Backtest run outputs
```

---

# 100. No Cross-Context Mixing

---

# 101. StrategyVersion Mandatory

如果 overlay属于 Strategy：

必须知道：

```text
strategyVersionId
```

---

# 102. Default Strategy Version In Live

可选择：

```text
Champion
```

但 UI必须显示：

```text
Champion version
```

---

# 103. Position Historical Overlay

如果某 Position来自旧 StrategyVersion：

marker detail显示：

```text
originatingStrategyVersion
```

---

# 104. Indicator Overlay

V1支持 formal indicators：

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

---

# 105. Indicator Availability

由 backend response描述：

```text
available series
```

Frontend不要假定每 Strategy都启用全部。

---

# 106. Indicator Metadata

```text
indicatorId
indicatorType
displayName
parameters
panelType
unit
precision
readiness
```

---

# 107. Panel Type

```text
PRICE_OVERLAY
SUB_PANEL
VOLUME_PANEL
```

---

# 108. No Frontend Indicator Calculation

---

# 109. EMA/SMA

画在：

```text
price panel
```

---

# 110. Recent High/Low

可画：

```text
price overlay
```

---

# 111. RSI

sub-panel。

---

# 112. MACD

sub-panel。

---

# 113. ATR

sub-panel或数值。

---

# 114. Volume

volume panel。

---

# 115. Volume Ratio

sub-panel。

---

# 116. Taker Buy Ratio

sub-panel。

---

# 117. Price Change

可作为：

```text
tooltip / sub-panel
```

---

# 118. Indicator Readiness

如果某点：

```text
NOT_READY
```

图表不得补：

```text
0
```

---

# 119. Missing Indicator Value

应为：

```text
null / gap
```

---

# 120. No Zero Fill

---

# 121. Indicator Failed

可在 panel header显示：

```text
FAILED
```

---

# 122. Indicator Params

例如：

```text
EMA(20)
RSI(14)
```

从 backend metadata。

---

# 123. No Hardcoded Period Labels

---

# 124. Signal Overlay

```text
GREEN
RED
NEUTRAL
```

---

# 125. Signal Series

建议显示：

```text
state strip
or point markers
```

---

# 126. Signal Readiness

与 signal color并列。

---

# 127. Signal Score

可显示：

```text
line / tooltip
```

范围：

```text
[-1, 1]
```

---

# 128. Score Not Probability

tooltip/help明确。

---

# 129. Signal Edge Overlay

正式：

```text
BUY_TRIGGER
SELL_CANDIDATE
```

以及：

```text
NONE
```

---

# 130. Edge Provenance

至少：

```text
LIVE
RECOVERY_REPLAY
BACKTEST_REPLAY
SHADOW
```

或正式等价。

---

# 131. Live Fresh Edge

只有：

```text
LIVE
```

且 backend标记可执行语义时，

才显示：

```text
Live trigger
```

---

# 132. Recovery Edge

必须：

```text
Replay only
```

---

# 133. First Observation

Baseline：

```text
no edge
```

---

# 134. GREEN→GREEN

不得画：

```text
BUY_TRIGGER
```

除非 backend真实输出。

---

# 135. No Client Edge Derivation

---

# 136. Decision Overlay

正式：

```text
StrategyDecision
```

---

# 137. Decision Fields

至少：

```text
decisionId
decisionType
decisionTime
strategyVersionId
reasonCodes
signalState
signalScore
sourceKlineRef
executionContext
```

---

# 138. Decision Marker

显示在：

```text
corresponding source Kline time
```

---

# 139. Decision Time

tooltip同时显示：

```text
sourceKline closeTime
decisionTime
```

如有差异。

---

# 140. Decision ≠ Execution

marker文本：

```text
Decision
```

不能叫：

```text
Trade
```

---

# 141. Trading Overlay API

建议：

```http
GET /api/v1/market/overlays/trading
```

Query：

```text
symbol
from
to
positionId nullable
strategyVersionId nullable
```

---

# 142. Trading Overlay Contains

按 permission：

```text
Orders
Fills
Positions
```

---

# 143. Order Marker

至少：

```text
orderId
side
status
submittedAt
price
quantity
clientOrderId safe ref
strategyVersionId/decisionRef where available
```

---

# 144. UNKNOWN Order

特殊显示：

```text
UNKNOWN
```

绝不与：

```text
FILLED
```

同样语义。

---

# 145. Order Timestamp

图表位置优先：

```text
exchange/order event timestamp
```

按正式 Order 模型。

---

# 146. Fill Marker

至少：

```text
fillId
side
fillTime
price
quantity
fee
feeAsset
orderId
```

---

# 147. Fill Is Execution Authority

实际成交 marker基于：

```text
Fill
```

---

# 148. Fee

tooltip显示：

```text
actual fee
```

---

# 149. Partial Fills

每个 Fill独立 marker，

可聚合同 Order视觉。

---

# 150. No Fake Average Fill Unless Backend Provides

---

# 151. Position Overlay

可显示：

```text
entry region
open duration
exit
```

---

# 152. Position Fields

至少：

```text
positionId
state
originatingStrategyVersion
openedAt
closedAt nullable
quantity
cost basis
realizedPnL nullable
```

---

# 153. OPEN Position

图表尾部：

```text
open-ended band / marker
```

---

# 154. DEEP_HOLD

明确：

```text
DEEP_HOLD
```

不是：

```text
failed trade
```

---

# 155. PENDING_ENTRY / PENDING_EXIT

可标：

```text
pending
```

---

# 156. Position Exit Marker

以：

```text
actual Fill
```

为成交事实。

---

# 157. Position Lifecycle Overlay

不能只根据：

```text
Order statuses
```

推测。

---

# 158. Position PnL

如显示：

来自 backend：

```text
authoritative PnL read model
```

---

# 159. No Chart-Side PnL Calculation

---

# 160. Marker Layering

推荐优先级：

```text
Gap / Recovery
Signal Edge
Decision
Order
Fill
Position
```

但视觉不能让 marker互相完全遮挡。

---

# 161. Marker Density

高密度时：

```text
cluster / compact
```

但点击后可展开。

---

# 162. No Data Loss In Clustering

---

# 163. Crosshair

tooltip同步：

```text
Kline
Indicator
Signal
Decision
Trading marker
```

---

# 164. Tooltip Sectioning

建议：

```text
Market
Indicators
Strategy
Trading
Provenance
```

---

# 165. Tooltip Must Not Become Giant JSON Dump

---

# 166. Details Drawer

点击 marker后：

```text
summary
reason codes
IDs
times
deep links
```

---

# 167. Full Detail

跳 dedicated page。

---

# 168. Volume Panel

显示：

```text
base volume
optional quote volume
```

---

# 169. Buy Pressure Panel

如果数据可用：

```text
takerBuyRatio
```

---

# 170. Ratio Definition

来自 backend formal definition。

---

# 171. No Client Recompute From Raw Volume Unless Display-Only Explicit

推荐直接后端返回。

---

# 172. Tooltip

显示：

```text
ratio
taker buy base volume
total base volume
```

若 permission/data available。

---

# 173. Data Quality Overlay

至少可以标：

```text
GAP
RECOVERED
LATE
DUPLICATE_IGNORED
OUT_OF_ORDER_IGNORED
```

是否全部可见按 backend metadata。

---

# 174. Duplicate Ignored

通常不用在每根 Kline画 marker，

可在 Health/Recovery detail显示计数。

---

# 175. Out-Of-Order

同上。

---

# 176. Late Kline

如果对策略影响显著：

可标。

---

# 177. Data Quality Summary

Workbench header：

```text
Normal / Gap / Recovering / Degraded / Unknown
```

---

# 178. Market Health DTO

建议：

```text
MarketHealthSnapshot
├── exchange
├── symbol
├── interval
├── readiness
├── websocketState
├── restState
├── lastClosedKline
├── lastReceivedAt
├── freshness
├── gapState
├── recoveryState
├── clockState
├── rateLimitState
├── reasonCodes
└── asOf
```

---

# 179. WS State

连接状态来自 market gateway。

---

# 180. REST State

例如：

```text
AVAILABLE
RATE_LIMITED
FAILED
UNKNOWN
```

---

# 181. Rate Limit State

只显示：

```text
health/availability
```

不泄露 credential。

---

# 182. Market Health Is Not Live Readiness

页面文案明确。

---

# 183. Kline Provenance

```text
KlineProvenance
├── sourceType
├── sourceRequestRef nullable
├── recovered
├── recoveryRunId nullable
├── receivedAt
├── persistenceRevision
└── provenanceHash
```

---

# 184. Source Type

例如：

```text
WEBSOCKET
REST_HISTORY
REST_RECOVERY
HISTORICAL_DATASET
BACKTEST_REPLAY
```

按正式模型。

---

# 185. Historical Dataset Provenance

Backtest Context显示：

```text
datasetId
datasetRevision
datasetHash
```

---

# 186. Backtest Overlay Provenance

至少：

```text
backtestRunId
strategyVersionId
runtimeRevision
datasetRevision
```

---

# 187. Live Overlay Provenance

至少：

```text
strategyVersionId
runtimeRevision
market source
```

---

# 188. Shadow Overlay Provenance

至少：

```text
shadowRunId
candidateStrategyVersionId
```

---

# 189. No Mixing Different Runtime Revisions Without Disclosure

---

# 190. Compare Strategy Overlay

V1可以支持：

```text
one primary StrategyVersion
```

可选：

```text
one comparison StrategyVersion
```

---

# 191. Avoid Multi-Strategy Visual Chaos

V1上限建议：

```text
2 strategy overlays
```

---

# 192. Compare Is Read-Only

---

# 193. Comparison Context

如果两个版本：

必须分别：

```text
legend
version
```

---

# 194. Trading Markers

只对应：

```text
actual relevant StrategyVersion / Position
```

不复制到 compare strategy。

---

# 195. Indicator Toggle

用户可：

```text
show/hide
```

---

# 196. Toggle Is UI Preference

不改变 strategy config。

---

# 197. Persistence

可 localStorage保存：

```text
visible indicators
```

按：

```text
strategyVersion + symbol + interval
```

---

# 198. No Business Config Mutation

---

# 199. Default Indicator Visibility

来自：

```text
strategy metadata or frontend reasonable defaults
```

---

# 200. Indicator Legend

显示：

```text
name
params
readiness
```

---

# 201. Color

可由 frontend palette，

但不要用：

```text
green/red
```

与 Signal语义冲突过度。

---

# 202. Signal Color

GREEN/RED/NEUTRAL是业务语义。

---

# 203. Accessibility

不能只靠 color判断 Signal。

必须：

```text
label/icon/tooltip
```

---

# 204. Price Axis

支持：

```text
auto scale
```

---

# 205. Log Scale

V1可不实现。

---

# 206. Time Axis

UTC authority。

---

# 207. Display Timezone

复用 14A operator timezone preference。

---

# 208. Tooltip UTC

必须可看 exact UTC。

---

# 209. DST

因为 authority是 Instant/UTC，

不得因 local DST产生重复/错位。

---

# 210. Zoom

至少：

```text
wheel/pinch
drag range
zoom controls
```

按 ECharts能力。

---

# 211. Pan

加载历史 window。

---

# 212. Reset View

回到：

```text
latest live range
```

---

# 213. Go To Time

可提供：

```text
Instant/date-time
```

---

# 214. Go To Time Is Read Query

---

# 215. Go To Entity

从：

```text
Order / Position / Decision
```

Deep Link带：

```text
focusTime / markerId
```

---

# 216. Focus Query

例如：

```text
/market/klines?symbol=BTCUSDT&interval=15m&focus=ORDER:<id>
```

---

# 217. Focus Resolver

后端/前端先：

```text
resolve entity event time
```

再加载 window。

---

# 218. No Entity Secret In URL

Opaque ID okay。

---

# 219. Market Snapshot Export

V1允许：

```text
Export Visible Metadata
```

可导出：

```text
scope
range
strategyVersion
dataset/revision refs
```

---

# 220. No Raw Massive Kline Export In 14C

数据导出另治理。

---

# 221. Screenshot

浏览器可自行截图，

QSP不需专门实现 production-grade screenshot authority。

---

# 222. Copy Link

支持：

```text
current scope/range/context
```

---

# 223. URL Range

可以：

```text
from/to
```

但保持 bounded。

---

# 224. Latest Mode

Live默认：

```text
followLatest=true
```

---

# 225. User Pans Back

自动：

```text
followLatest=false
```

---

# 226. Return To Live

按钮：

```text
Return to Latest
```

---

# 227. “Live” Here Means Chart Following Live Market

文案避免与：

```text
Live Trading Enabled
```

混淆。

建议按钮：

```text
Follow Latest Market
```

而不是：

```text
Go Live
```

---

# 228. No “Go Live” Button In Market Workbench

避免与 Production Go-Live混淆。

---

# 229. SSE Kline Update

Client处理：

```text
in-progress update
closed candle
market readiness update
gap/recovery event
```

---

# 230. SSE Event Contract

遵 12I versioned envelope。

---

# 231. Closed Kline Event

收到：

```text
KlineClosed projection event
```

后：

```text
merge by key
mark CLOSED
```

---

# 232. Duplicate Closed Event

幂等。

---

# 233. Out-Of-Order Event

比较：

```text
revision / authoritative state
```

避免回退。

---

# 234. In-Progress Event After Closed

忽略。

---

# 235. Missing Event

SSE断线恢复：

```text
RESYNC_REQUIRED
→ REST reload latest window
```

---

# 236. No Exactly-Once Assumption

---

# 237. Historical Mode No SSE Requirement

Backtest/Historical context：

默认：

```text
static
```

---

# 238. Shadow Mode

如果 run active：

可 SSE刷新，

但必须显示：

```text
SHADOW
```

---

# 239. Backtest Mode

不随着 Live market moving。

---

# 240. Live Mode Historical Overlay

如果用户看过去时间段：

仍属于：

```text
historical slice of Live persisted data
```

但不是：

```text
Backtest
```

---

# 241. Market Read API

建议拆分：

```text
GET /api/v1/market/catalog
GET /api/v1/market/health
GET /api/v1/market/klines
GET /api/v1/market/gaps
GET /api/v1/market/recovery-runs
GET /api/v1/market/overlays/strategy
GET /api/v1/market/overlays/trading
```

---

# 242. API Consistency

都使用：

```text
same symbol/interval enums
same Instant format
same DecimalString contract
```

---

# 243. API Query Boundedness

每 endpoint：

```text
max range
max records
cursor
```

---

# 244. No `all=true`

---

# 245. Kline Detail

V1不需要独立 route，

tooltip/drawer足够。

---

# 246. Gap Detail

可以：

```text
/market/recovery?gapId=...
```

---

# 247. Recovery Run Detail

未来可：

```text
/market/recovery/:recoveryRunId
```

如果 14A route catalog扩展。

---

# 248. Market Overview Read Model

```text
MarketOverviewSnapshot
├── exchange
├── marketType
├── symbols
├── overallConnectionState
├── symbolStates
├── activeGapCount
├── activeRecoveryCount
├── asOf
└── snapshotHash
```

---

# 249. No Overall “Market Healthy” Without Detail

可有 summary：

```text
NORMAL / DEGRADED / BLOCKED / UNKNOWN
```

但必须下钻 symbol/interval。

---

# 250. Symbol State

```text
MarketSymbolState
├── symbol
├── intervals
├── latestDisplayPrice
├── latestPriceAt
└── status
```

---

# 251. Interval State

```text
MarketIntervalState
├── interval
├── readiness
├── lastClosedKlineAt
├── freshness
├── gapState
├── recoveryState
└── reasonCodes
```

---

# 252. Market Health Attention

与 14B Attention保持：

```text
same source read model
```

---

# 253. No Divergent Market Status Calculation

---

# 254. Readiness Reason Codes

示例：

```text
INSUFFICIENT_HISTORY
GAP_PRESENT
RECOVERY_IN_PROGRESS
WS_DISCONNECTED
STALE_CLOSED_KLINE
CLOCK_UNSAFE
SOURCE_ERROR
```

以正式 backend为准。

---

# 255. Strategy Readiness Reasons

不混到 Market readiness。

---

# 256. Kline Annotation

可显示：

```text
late
recovered
```

---

# 257. Annotation Density

只对：

```text
meaningful events
```

显示。

---

# 258. No Every-Candle Metadata Noise

---

# 259. Chart Legend Groups

建议：

```text
Market
Indicators
Strategy
Trading
Quality
```

---

# 260. Toggle Group

用户可：

```text
hide/show
```

---

# 261. Safety-Critical Marker

UNKNOWN Order / Gap：

默认：

```text
visible
```

不能因用户隐藏 indicator group一起消失。

---

# 262. User Can Hide Trading Group?

允许一般 marker toggle，

但如果：

```text
UNKNOWN Order
```

应仍有：

```text
prominent banner/status outside chart
```

---

# 263. Workbench Alert Strip

Header下：

```text
Market/Trading context warnings
```

例如：

```text
GAP DETECTED
MARKET RECOVERING
SSE DISCONNECTED
UNKNOWN ORDER EXISTS
```

---

# 264. Not Duplicate Global Attention Excessively

可引用 14B/global context。

---

# 265. Workbench Local Warning

仅显示与当前：

```text
symbol / interval / context
```

相关。

---

# 266. Market Status Badge

使用 14A `QspStatusBadge`。

---

# 267. Signal Badge

独立：

```text
QspSignalBadge
```

---

# 268. No Reuse Generic Positive Color Meaning

因为 GREEN Signal：

```text
does not mean system healthy
```

---

# 269. Signal Badge Semantics

`GREEN`：

```text
business signal state
```

不是：

```text
success
```

---

# 270. Frontend Types

建议：

```ts
type KlineState = 'IN_PROGRESS' | 'CLOSED';

interface KlinePointDto {
  symbol: string;
  interval: string;
  openTime: string;
  closeTime: string;
  open: DecimalString;
  high: DecimalString;
  low: DecimalString;
  close: DecimalString;
  volume: DecimalString;
  quoteVolume?: DecimalString;
  takerBuyBaseVolume?: DecimalString;
  takerBuyQuoteVolume?: DecimalString;
  state: KlineState;
  source: string;
  receivedAt: string;
  revision: number;
  provenance?: KlineProvenanceDto;
}
```

---

# 271. Strategy Overlay Types

```ts
interface StrategyOverlayDto {
  strategyVersionId: string;
  runtimeRevision: string;
  indicatorSeries: IndicatorSeriesDto[];
  signals: SignalPointDto[];
  signalEdges: SignalEdgePointDto[];
  decisions: StrategyDecisionMarkerDto[];
}
```

---

# 272. Trading Overlay Types

```ts
interface TradingOverlayDto {
  orders: OrderMarkerDto[];
  fills: FillMarkerDto[];
  positions: PositionMarkerDto[];
}
```

---

# 273. No `any`

Strict TS。

---

# 274. ECharts Adapter

建立：

```text
market-chart.adapter.ts
```

负责：

```text
DTO → chart series
```

---

# 275. Adapter Is Presentation Only

---

# 276. No Strategy Logic

---

# 277. Raw DTO Preservation

建议保持：

```text
rawByKey
```

用于 tooltip精度。

---

# 278. Chart Series Numeric Conversion

只对：

```text
rendering values
```

转换。

---

# 279. Large Decimal

如果超 JS safe chart range：

必须：

```text
safe conversion strategy / backend normalized value
```

不能 silently overflow。

---

# 280. Typical Crypto Price

一般可表示，

但仍应测试。

---

# 281. Volume Scale

支持较大值。

---

# 282. Chart Downsampling

大量点时：

可：

```text
ECharts sampling
```

但 Kline candle不应任意丢失 formal event marker。

---

# 283. Historical Window Limit

优先：

```text
load bounded bars
```

而不是 downsample millions。

---

# 284. Marker Loading

只加载：

```text
visible/buffered time range
```

---

# 285. Overlay Alignment

按：

```text
source Kline openTime / eventTime
```

对齐。

---

# 286. Missing Kline For Marker

如果 Decision引用的 Kline不在当前 window：

marker不显示，

但 event rail可提示：

```text
outside current range
```

---

# 287. Focus Entity

自动加载包含其时间的 window。

---

# 288. Time Resolution

15m candle初期，

但组件不能假设：

```text
900000 ms
```

---

# 289. Interval Metadata

后端 catalog返回：

```text
duration
```

或 parser utility。

---

# 290. Calendar Interval

未来若有，

不要提前复杂化。

---

# 291. Initial V1 Intervals

按实际 gateway支持。

至少：

```text
15m
```

---

# 292. Default History

为指标 warm-up，

图表可请求多于可见 bars。

---

# 293. Hidden Warmup Bars

Strategy overlay如果需要 warmup：

后端负责 indicator结果。

Frontend不计算 warmup。

---

# 294. No “Indicator Not Ready Because Chart Has Too Few Bars” Guess

---

# 295. Loading Strategy

页面：

```text
load market catalog
→ resolve scope
→ load health + Klines
→ load permitted overlays
→ render
→ connect/reuse SSE
```

---

# 296. Partial Overlay Failure

Kline成功、strategy overlay失败：

```text
chart仍显示 Market
strategy layer unavailable
```

---

# 297. Trading Overlay Failure

同理。

---

# 298. Market Kline Failure

主 chart：

```text
unavailable
```

不能只画 overlays。

---

# 299. Health Failure

显示：

```text
Readiness UNKNOWN
```

---

# 300. Permission Omitted Overlay

不显示 error。

---

# 301. Overlay Loading

每组独立 loading。

---

# 302. Chart Empty State

合法无数据：

```text
No Klines for selected range
```

---

# 303. Error State

```text
Market data unavailable
```

不同。

---

# 304. Gap State

即使有部分 Klines：

不能当 empty/error。

---

# 305. URL Range Sync

用户 zoom不必每像素更新 URL。

可以在：

```text
debounced end-of-interaction
```

更新。

---

# 306. Browser History

不要每次微缩放：

```text
push history entry
```

使用：

```text
replace
```

---

# 307. Explicit Scope Change

Symbol/interval：

可：

```text
push
```

---

# 308. Browser Back

恢复上一个 scope。

---

# 309. Crosshair State

不写 URL。

---

# 310. Indicator Toggle

可 local preference。

---

# 311. Workbench Store

建议：

```ts
useMarketWorkbenchStore()
```

只保存：

```text
scope
visible range
overlay visibility
follow-latest
selected marker
```

---

# 312. Kline Data

可由 composable/query cache管理，

不一定塞 Pinia。

---

# 313. No Giant Market Store

---

# 314. Composable

建议：

```ts
useMarketWorkbench()
```

---

# 315. Responsibilities

```text
scope resolution
REST window loading
merge/dedupe
overlay loading
SSE updates
range extension
revision guard
```

---

# 316. No Business Logic

---

# 317. Market Event Stream

可以复用全局 `SseClient`。

---

# 318. Page Subscription

只订阅当前：

```text
symbol / interval / relevant entity events
```

若 backend SSE不支持 filter，

客户端只过滤 display，仍需 bounded。

---

# 319. SSE High Frequency

In-progress price events可较高。

---

# 320. Throttle Render

可：

```text
requestAnimationFrame / bounded throttle
```

---

# 321. Closed Event Immediate

正式 closed candle：

优先立即 merge。

---

# 322. No Dropping Closed Events

---

# 323. In-Progress Event Coalescing

允许只保留最新。

---

# 324. Price Display

`Latest Price`可用 in-progress/latest trade projection。

---

# 325. Strategy Formality

旁边明确：

```text
Formal strategy uses CLOSED Klines
```

---

# 326. Market Latency

Health页可显示：

```text
event-to-receive latency
```

若 backend提供。

---

# 327. No Frontend Latency Calculation From Local Browser Clock

避免 browser clock误差。

---

# 328. Clock Health Integration

显示：

```text
ClockHealth
```

但不由 market page算。

---

# 329. Rate Limit

如果 REST recovery受 rate limit：

Recovery页显示：

```text
RATE_LIMITED
```

---

# 330. No “Retry Now” Unless Governed

---

# 331. Recovery Run Detail

至少：

```text
requested range
actual returned range
missing after recovery
duplicates
result
reason
```

---

# 332. Recovery Determinism

Recovery UI展示 facts，

不修改 recovery algorithm。

---

# 333. Kline Compare

V1不实现：

```text
multiple symbols synchronized
```

---

# 334. One Primary Symbol Per Workbench

---

# 335. Multi-Symbol Overview

放 `/market`。

---

# 336. Market Overview Table

列建议：

```text
Symbol
Interval
Readiness
Last Closed
Freshness
WS
Gap
Recovery
Latest Price
```

---

# 337. Row Click

进入：

```text
/market/klines
```

带 scope。

---

# 338. Health Detail Table

列：

```text
Source
State
Last Event
Last Receive
Age
Reason
```

---

# 339. Recovery Table

列：

```text
Run
Symbol
Interval
Range
State
Recovered Bars
Remaining Missing
Started
Completed
```

---

# 340. No Huge Counts Without Context

---

# 341. Market Overview Status

使用：

```text
QspStatusBadge
```

---

# 342. Chart Action Bar

允许：

```text
Symbol
Interval
Range
Indicators
Signals
Decisions
Orders
Fills
Positions
Return to Latest
Copy Link
```

---

# 343. Forbidden Action Bar Controls

```text
Buy
Sell
Cancel
Promote
Enable Live
Repair
Recover Now
```

---

# 344. Trade Marker Permission

如果只有 Position read：

可以显示 Position，

不能泄露 Order/Fill detail if lacking permission。

---

# 345. Aggregate Marker

若后端允许安全 projection：

可只显示：

```text
Position open/close
```

---

# 346. Permission Change While Page Open

Frontend：

```text
refresh overlays
remove unauthorized cached layer
```

---

# 347. Logout

清：

```text
loaded overlays
selected marker
scope-sensitive cache
SSE subscriptions
```

---

# 348. Market Data Privacy

一般不是敏感个人数据，

但 trading overlays是账户业务数据，

需 RBAC。

---

# 349. Audit

普通 market view不写 audit。

---

# 350. Governance Action

V1无。

---

# 351. Frontend Telemetry

可记录：

```text
chart load failure
overlay load failure
SSE reconnect
```

不含：

```text
full trading payload
secret
```

---

# 352. Backend Metrics

建议：

```text
qsp_market_workbench_requests_total{operation,result}
qsp_market_workbench_duration_seconds{operation}
qsp_market_workbench_points_returned{operation}
qsp_market_workbench_partial_total{layer}
```

---

# 353. Metric Labels

固定 allowlist。

---

# 354. No Symbol Label If Cardinality Concern

初期可低基数，

但规格默认保守：

```text
do not depend on symbol labels
```

---

# 355. Query Operation IDs

12J建议：

```text
market.catalog
market.health
market.klines.window
market.gaps.active
market.recovery.list
market.strategy-overlay
market.trading-overlay
```

---

# 356. Workload Class

```text
OPERATIONAL
```

---

# 357. Query Index Expectations

至少依赖：

```text
Kline(symbol, interval, openTime)
Signal/Decision by symbol/time/version
Order/Fill by symbol/time
Position by symbol/open/close time
Gap/Recovery by symbol/interval/state
```

以正式 DB设计为准。

---

# 358. No Cross-Domain Giant Query

Overlay可分别加载。

---

# 359. Performance

正式 benchmark归 12L。

14C必须确保：

```text
bounded window
lazy historical load
bounded markers
render throttling
```

---

# 360. Kline Point Budget

前端定义：

```text
soft render budget
```

例如数千点量级，

不是 business rule。

---

# 361. Exceed Budget

提示：

```text
zoom/range narrower
```

或自动按 bounded window加载。

---

# 362. No Silent Drop Of Trading Markers

---

# 363. Rendering Virtualization

表格可 virtualize，

chart按 ECharts能力。

---

# 364. Benchmark Scenario

建议：

```text
PERF-MARKET-WORKBENCH-001
```

---

# 365. Benchmark Includes

```text
N Klines
indicator overlays
signal/decision markers
order/fill markers
SSE closed update
in-progress coalescing
```

---

# 366. Backend Query Benchmark

覆盖：

```text
recent window
older pagination
strategy overlay
trading overlay
```

---

# 367. Frontend Render Benchmark

可轻量：

```text
load-to-interactive
pan/zoom
SSE merge
```

---

# 368. No Performance Optimization By Removing Provenance

---

# 369. No Performance Optimization By Client Recomputing Indicators

---

# 370. API Error Semantics

遵 12I。

---

# 371. Invalid Symbol

```text
400 / validation error
```

---

# 372. Unsupported Interval

同上。

---

# 373. Forbidden Overlay

```text
403
```

或 server-side omit按 endpoint contract。

---

# 374. Cursor Invalid

```text
400
```

---

# 375. Historical Dataset Not Found

```text
404
```

---

# 376. Stale Context

例如 Backtest run被删除/不可用：

```text
404/410-like domain error
```

按 API contract。

---

# 377. Partial Overlay Failure

如果分 endpoint，

各自独立。

---

# 378. No Generic Silent Catch

---

# 379. ETag

历史静态 Backtest overlay可考虑，

V1非必须。

---

# 380. Cache-Control

Live market：

短/不缓存。

Historical：

可安全缓存，

但仍绑定 run/dataset version。

---

# 381. Accessibility

必须：

```text
chart has text summary
crosshair accessible alternatives where practical
Signal uses label+shape/color
Gap has textual marker
tables keyboard accessible
toolbar labelled
```

---

# 382. Chart Text Summary

至少提供：

```text
Selected range
Open/High/Low/Close of selected candle
Readiness
Current Signal
Gap status
```

---

# 383. Screen Reader

不要求读取每根 candle，

但关键状态必须可访问。

---

# 384. Keyboard

至少：

```text
toolbar controls
range controls
marker list/event rail
details drawer
```

---

# 385. Event Rail Accessibility

比纯 chart marker更适合 keyboard。

---

# 386. Event Rail

建议：

```text
time-sorted operational events
```

---

# 387. Event Types

```text
GAP
RECOVERY
SIGNAL_EDGE
DECISION
ORDER
FILL
POSITION_OPEN
POSITION_CLOSE
```

---

# 388. Event Rail Is Projection

---

# 389. Event Click

focus chart + details。

---

# 390. Event Deep Link

进入 authoritative detail。

---

# 391. Mobile/Narrow

图表可横向/全宽，

sub-panels折叠。

---

# 392. Critical Market Status Remains Top

---

# 393. No Mobile Trading Actions

本页本来无 trading mutations。

---

# 394. Loading States

独立：

```text
catalog loading
Kline loading
health loading
strategy overlay loading
trading overlay loading
older range loading
```

---

# 395. Initial Skeleton

先渲染：

```text
header + chart frame
```

---

# 396. Older Range Loading

不遮住当前 chart。

---

# 397. Overlay Refresh

保留现有 layer，

显示：

```text
refreshing
```

---

# 398. Overlay Error

保留上次数据但标：

```text
STALE
```

如果 contract允许。

否则清 layer并标 unavailable。

---

# 399. Never Silently Keep Old Overlay As Fresh

---

# 400. Browser Tab Hidden

Live page恢复：

```text
REST resync latest window
```

按时长/connection state。

---

# 401. Network Offline

图表旧数据：

```text
STALE / offline
```

---

# 402. Offline In-Progress Candle

不能继续动画。

---

# 403. Reconnect

重新：

```text
health + latest Kline window
```

---

# 404. Compare Browser Clock

不用于 market readiness。

---

# 405. Time Range Presets

可：

```text
6h
24h
3d
7d
```

等 UI preset。

---

# 406. Preset Is View Convenience

不影响 strategy。

---

# 407. Range By Bars

也可：

```text
100 / 200 / 500 bars
```

---

# 408. No Unlimited

---

# 409. Kline Tooltip

至少：

```text
Open Time
Close Time
State
Open
High
Low
Close
Volume
Quote Volume
Taker Buy Ratio if available
Source
Received At
Recovered?
```

---

# 410. Indicator Tooltip

```text
Indicator
Params
Value
Readiness
```

---

# 411. Signal Tooltip

```text
State
Score
Readiness
Reason refs if available
```

---

# 412. Edge Tooltip

```text
BUY_TRIGGER / SELL_CANDIDATE
provenance
fresh/live?
```

---

# 413. Decision Tooltip

```text
Decision
Reason Codes
StrategyVersion
Decision Time
```

---

# 414. Order Tooltip

```text
Side
Status
Qty
Price
Time
Order ID
```

---

# 415. Fill Tooltip

```text
Qty
Price
Fee
Fee Asset
Fill Time
Order ID
```

---

# 416. Position Tooltip

```text
State
Qty
Entry basis
Opened
Closed
Origin StrategyVersion
PnL if authoritative
```

---

# 417. No Secret / Raw Exchange Signature

---

# 418. Reason Codes

显示 human label，

保留 code copy。

---

# 419. Workbench Help

提供：

```text
Closed vs In-Progress
Recovery Replay
Signal vs Edge vs Decision vs Fill
```

说明。

---

# 420. No Trading Advice Copy

例如不要：

```text
“Strong buy”
```

除非正式 Signal semantics明确。

V1使用：

```text
GREEN / RED / NEUTRAL
```

与 Score。

---

# 421. Score Label

建议：

```text
Signal Score
```

不是：

```text
Confidence to Buy
```

---

# 422. Buy Pressure Label

建议：

```text
Taker Buy Ratio
```

不是：

```text
Buy probability
```

---

# 423. Frontend File Structure

建议：

```text
unm/src/pages/market/
├── MarketOverviewPage.vue
├── MarketKlineWorkbenchPage.vue
├── MarketHealthPage.vue
├── MarketRecoveryPage.vue
├── components/
│   ├── MarketScopeSelector.vue
│   ├── MarketStateSummary.vue
│   ├── KlineChart.vue
│   ├── WorkbenchToolbar.vue
│   ├── IndicatorLegend.vue
│   ├── SignalLegend.vue
│   ├── EventRail.vue
│   ├── MarketGapOverlay.vue
│   ├── TradingMarkerLayer.vue
│   ├── StrategyOverlayLayer.vue
│   ├── MarketDetailsDrawer.vue
│   └── MarketFreshnessBanner.vue
├── market-workbench.api.ts
├── market-workbench.types.ts
├── market-workbench.adapters.ts
├── market-workbench.events.ts
├── market-workbench.store.ts
└── market-workbench.spec.ts
```

---

# 424. API Client

放：

```text
unm/src/api/market.api.ts
```

如果 14A已定义 centralized structure。

---

# 425. No Duplicate API Clients

---

# 426. Store Scope

`market-workbench.store.ts`：

不保存：

```text
auth
environment
Live state
```

复用全局 stores。

---

# 427. Component Boundaries

`KlineChart.vue`：

只负责 chart rendering / interaction。

---

# 428. `StrategyOverlayLayer`

只负责 presentation。

---

# 429. `TradingMarkerLayer`

只负责 presentation。

---

# 430. `MarketScopeSelector`

只改 query scope。

---

# 431. `EventRail`

只展示已加载 events。

---

# 432. No Component Calls Trading Mutation API

---

# 433. Backend Read Facades

可建立：

```text
market.api.MarketReadApi
strategy.api.StrategyObservationApi
trading.api.TradingObservationApi
portfolio.api.PositionObservationApi
```

按现有模块 public API命名风格实现。

---

# 434. Cross-Module Composition

如果 backend需要一个 workbench composition endpoint：

可以放：

```text
infrastructure.web.marketworkbench
```

---

# 435. No New Business Domain

---

# 436. Aggregated Workbench Endpoint

V1可选：

```text
GET /api/v1/market/workbench
```

一次返回：

```text
health
Klines
strategy overlay
trading overlay
```

---

# 437. Recommendation

V1优先：

```text
separate endpoints
```

因为：

```text
different permissions
different caching
different refresh rates
partial failures
```

---

# 438. Shared Scope Contract

必须统一：

```text
symbol
interval
range
context
```

---

# 439. Historical Dataset API

如果 context：

```text
HISTORICAL_DATASET
```

应查询：

```text
dataset frozen source
```

不是 live market table随意替代。

---

# 440. Backtest Context

必须绑定：

```text
BacktestRun
```

并从其 lineage解析：

```text
dataset
strategy version
runtime revision
```

---

# 441. No User-Supplied Arbitrary StrategyVersion Against Backtest If Incompatible

可允许 compare，

但 primary overlay必须来自 run lineage。

---

# 442. Shadow Context

同理。

---

# 443. Context Validation

Backend：

```text
runId belongs to requested context?
symbol/interval compatible?
```

---

# 444. No Cross-Run Data Mix

---

# 445. Signal/Decision Range Query

按：

```text
sourceKline openTime / event time
```

bounded。

---

# 446. Order/Fill Range Query

按：

```text
event/fill time
```

bounded。

---

# 447. Position Range Query

如果 Position跨 range：

只要：

```text
overlaps range
```

可返回。

---

# 448. Interval Boundary

Kline openTime严格按 exchange/market interval。

---

# 449. No Browser-Side Candle Aggregation

例如从 1m聚合 15m：

```text
V1禁止
```

正式 15m来自 backend market domain。

---

# 450. Why

避免：

```text
timezone
partial bar
gap
volume
precision
```

差异。

---

# 451. Market Catalog Source

来自 backend：

```text
configured/active instruments
```

---

# 452. Disabled Symbol

可显示：

```text
inactive
```

或不列。

---

# 453. Historical Symbol

Backtest context可显示：

```text
not currently active
```

---

# 454. Market Health History

V1不要求完整历史图。

只需：

```text
current + recent incidents/recovery
```

---

# 455. Recovery History

支持 cursor分页。

---

# 456. Data Quality Counters

可显示：

```text
gaps detected
recovered
duplicates ignored
out-of-order ignored
```

最近 bounded window。

---

# 457. Counters Do Not Replace Specific Gap Records

---

# 458. Source Latency

可显示：

```text
p50/p95
```

如果 12D metrics read model已有。

---

# 459. No Browser Metrics Aggregation

---

# 460. Workbench Snapshot

如果用于 bug报告：

可复制：

```text
scope
range
market readiness
runtime version
strategy version
visible overlays
```

---

# 461. No Automatic Bug Submission V1

---

# 462. Security

所有 query：

```text
authenticated
authorized
bounded
validated
```

---

# 463. Injection Safety

sort/filter：

```text
allowlist
```

---

# 464. Symbol Validation

来自 catalog。

---

# 465. Interval Validation

来自 catalog。

---

# 466. Run ID Validation

opaque ID。

---

# 467. No SSRF

任何 source URL：

```text
not user-provided
```

---

# 468. No Arbitrary Dataset File Path

---

# 469. Audit Read

Marker detail若链接 Audit：

需要 `AUDIT_READ`。

---

# 470. Deep Link Fallback

无权限：

```text
do not show link
```

或点击 403，按 14A policy。

优先：

```text
hide unavailable relation
```

---

# 471. Page Refresh

Deep link：

```text
route params/query
→ reconstruct scope
```

---

# 472. Legacy Route

如果未来 route变更：

保留 alias一个 release周期。

---

# 473. Frontend Unit Tests — Scope

至少：

```text
default symbol/interval
URL restore
symbol change
interval change
context change
invalid query safe fallback
browser back
copy link
```

---

# 474. Frontend Unit Tests — Kline Merge

至少：

```text
initial load
in-progress update
in-progress → closed
duplicate closed
closed → in-progress ignored
older revision ignored
older range prepend
no duplicate key
```

---

# 475. Frontend Unit Tests — Gap

```text
gap marker
recovery marker
recovered state
unknown
```

---

# 476. Frontend Unit Tests — Indicators

```text
series present
series missing
NOT_READY null
FAILED
params label
toggle
```

---

# 477. Frontend Unit Tests — Signals

```text
GREEN
RED
NEUTRAL
READY
NOT_READY
FAILED
score
```

---

# 478. Edge Tests

```text
BUY_TRIGGER LIVE
SELL_CANDIDATE LIVE
BUY_TRIGGER RECOVERY_REPLAY
no edge baseline
```

Recovery必须带：

```text
Replay
```

---

# 479. Decision Tests

```text
Decision marker
reason codes
source Kline
strategy version
```

---

# 480. Trading Marker Tests

```text
Order NEW
Order UNKNOWN
partial fill
multiple fills
Position OPEN
DEEP_HOLD
CLOSED
```

---

# 481. Precision Tests

DecimalString：

```text
very small
large
many decimal places
```

tooltip不丢原始值。

---

# 482. Time Tests

```text
UTC
operator timezone
DST boundary
receivedAt vs event time
```

---

# 483. Permission Tests

```text
market only
strategy overlay denied
trading overlay denied
mixed
permission revoked while open
```

---

# 484. Partial Failure Tests

```text
Kline works / strategy fails
Kline works / trading fails
health fails
```

---

# 485. SSE Tests

```text
duplicate
out-of-order
in-progress coalesce
closed immediate
disconnect
RESYNC_REQUIRED
```

---

# 486. Performance Tests

前端：

```text
bounded Kline set
multiple indicator series
marker density
```

---

# 487. Accessibility Tests

```text
signal not color-only
gap text
toolbar keyboard
event rail keyboard
chart summary
```

---

# 488. Backend Tests — Kline Query

至少：

```text
bounded range
cursor
ordering
dedupe
includeInProgress false
includeInProgress true
invalid symbol
invalid interval
```

---

# 489. Backend Tests — Market Health

```text
WS connected but not ready
REST healthy but WS down
gap detected
recovery
stale closed Kline
clock unsafe
unknown
```

---

# 490. Backend Tests — Strategy Overlay

```text
exact StrategyVersion
indicator points
signal readiness
signal edge provenance
decision lineage
recovery replay edge
```

---

# 491. Backend Tests — Trading Overlay

```text
permission filtering
order markers
UNKNOWN
fills
partial fills
position overlap
originating StrategyVersion
```

---

# 492. Backend Tests — Historical Context

```text
dataset revision
backtest run lineage
shadow run lineage
no live data mixing
```

---

# 493. Backend Tests — No Recompute

Workbench query：

```text
must not invoke StrategyRuntime.evaluate()
```

---

# 494. Backend Tests — No Recovery Side Effect

Workbench query：

```text
must not enqueue Market recovery
```

---

# 495. Backend Tests — No Exchange Call

Workbench query：

```text
must not call Binance REST/WS adapter
```

直接读取：

```text
persisted/local read model
```

---

# 496. Backend Tests — No Trading Side Effect

```text
no TradingIntent
no ExecutionRequest
no Order
```

由 workbench query产生。

---

# 497. PostgreSQL Testcontainers

必须覆盖：

```text
Kline range query
unique key
time ordering
gap query
overlay range query
```

---

# 498. No H2

---

# 499. Query Plan Tests

12J：

critical range queries不得：

```text
unbounded full scan
```

---

# 500. Playwright Scenario Set

建议新增：

```text
E2E-UI-MARKET-WORKBENCH-001
E2E-UI-MARKET-INPROGRESS-CLOSED-001
E2E-UI-MARKET-GAP-RECOVERY-001
E2E-UI-MARKET-SIGNAL-EDGE-001
E2E-UI-MARKET-TRADING-OVERLAY-001
E2E-UI-MARKET-HISTORICAL-CONTEXT-001
E2E-UI-MARKET-PERMISSION-001
E2E-UI-MARKET-SSE-RESYNC-001
```

---

# 501. `E2E-UI-MARKET-WORKBENCH-001`

验证：

```text
open /market/klines
scope
health
Klines
volume
indicator
signal
decision
crosshair
deep link
```

---

# 502. `E2E-UI-MARKET-INPROGRESS-CLOSED-001`

流程：

```text
FakeMarket emits in-progress
→ chart shows IN_PROGRESS
→ no formal Decision marker
→ FakeMarket closes candle
→ same logical candle becomes CLOSED
→ strategy output appears after backend processing
```

---

# 503. `E2E-UI-MARKET-GAP-RECOVERY-001`

```text
deliver gap
→ readiness not normal
→ gap marker
→ recovery
→ recovered Klines
→ recovery provenance
→ replay edge marked REPLAY
→ no fresh Live trigger label
```

---

# 504. `E2E-UI-MARKET-SIGNAL-EDGE-001`

验证：

```text
first observation no edge
NEUTRAL→GREEN BUY_TRIGGER
GREEN→GREEN no trigger
GREEN→RED SELL_CANDIDATE
```

前端仅显示 backend事实。

---

# 505. `E2E-UI-MARKET-TRADING-OVERLAY-001`

```text
Decision
→ Order
→ Fill
→ Position
```

markers与 deep links正确。

---

# 506. `E2E-UI-MARKET-HISTORICAL-CONTEXT-001`

```text
Backtest detail
→ open workbench
→ Historical Replay visible
→ dataset/revision/strategy lineage visible
→ no live SSE mutation
```

---

# 507. `E2E-UI-MARKET-PERMISSION-001`

```text
MARKET_READ only
→ Klines visible
→ Strategy/Trading overlay hidden/not serialized
```

---

# 508. `E2E-UI-MARKET-SSE-RESYNC-001`

```text
disconnect
→ stale/realtime disconnected
→ reconnect
→ RESYNC_REQUIRED
→ REST reload
→ no duplicate closed candles
```

---

# 509. Traceability Candidate Requirements

13C至少新增：

```text
QSP-14C-REQ-001 In-progress Kline and Closed Kline must be visibly distinct
QSP-14C-REQ-002 Workbench must not recompute authoritative indicators
QSP-14C-REQ-003 Workbench must not derive Signal Edge locally
QSP-14C-REQ-004 Recovery replay edge must not appear as fresh Live trigger
QSP-14C-REQ-005 Kline gap must be visible when known
QSP-14C-REQ-006 Workbench load must not trigger market recovery or trading side effects
QSP-14C-REQ-007 Strategy overlay must identify exact StrategyVersion
QSP-14C-REQ-008 historical trading overlay must preserve originating StrategyVersion
QSP-14C-REQ-009 same Kline identity must render idempotently
QSP-14C-REQ-010 out-of-order updates must not regress closed Kline state
QSP-14C-REQ-011 Historical/Backtest/Shadow/Live contexts must not silently mix
QSP-14C-REQ-012 trading markers must derive from authoritative Order/Fill/Position facts
```

---

# 510. Q0 Candidate Requirements

至少：

```text
QSP-14C-REQ-001
QSP-14C-REQ-002
QSP-14C-REQ-003
QSP-14C-REQ-004
QSP-14C-REQ-006
QSP-14C-REQ-009
QSP-14C-REQ-010
QSP-14C-REQ-011
QSP-14C-REQ-012
```

---

# 511. Q1 Candidate Requirements

至少：

```text
QSP-14C-REQ-005
QSP-14C-REQ-007
QSP-14C-REQ-008
```

---

# 512. Documentation

Codex必须生成：

```text
docs/frontend/MARKET-WORKBENCH.md
docs/frontend/KLINE-STATE-SEMANTICS.md
docs/frontend/MARKET-OVERLAY-SEMANTICS.md
docs/frontend/MARKET-DATA-QUALITY-UX.md
```

---

# 513. `MARKET-WORKBENCH.md`

至少：

```text
routes
scope
layout
range loading
SSE
permissions
deep links
```

---

# 514. `KLINE-STATE-SEMANTICS.md`

至少：

```text
IN_PROGRESS
CLOSED
openTime
closeTime
receivedAt
dedupe
revision
```

---

# 515. `MARKET-OVERLAY-SEMANTICS.md`

至少：

```text
Indicator
Signal
Signal Edge
Decision
Order
Fill
Position
provenance
```

---

# 516. `MARKET-DATA-QUALITY-UX.md`

至少：

```text
gap
recovery
late
replay
freshness
unknown
```

---

# 517. Implementation Tasks

## Task 1 — Market Catalog

实现：

```text
supported exchange/market/symbol/interval query
```

## Task 2 — Market Overview

实现 `/market`。

## Task 3 — Market Health

实现 `/market/health`。

## Task 4 — Market Recovery

实现 `/market/recovery`。

## Task 5 — Kline Window API

实现 bounded range/cursor query。

## Task 6 — In-Progress Projection

如果现有 market gateway支持，提供 display-only projection。

## Task 7 — Kline Provenance

返回 source/recovery metadata。

## Task 8 — Strategy Overlay API

Indicator/Signal/Edge/Decision authoritative projection。

## Task 9 — Trading Overlay API

Order/Fill/Position projection。

## Task 10 — Historical Context

Dataset/Backtest/Shadow lineage。

## Task 11 — Workbench Page

实现 `MarketKlineWorkbenchPage.vue`。

## Task 12 — ECharts Adapter

Kline/indicator/marker rendering。

## Task 13 — Market Scope Selector

URL-synchronized。

## Task 14 — Range Loader

older range + latest mode。

## Task 15 — SSE Merge

idempotent Kline updates。

## Task 16 — Gap / Recovery Overlay

明确 provenance。

## Task 17 — Indicator Panels

EMA/SMA/RSI/MACD/Volume/Ratio/ATR等。

## Task 18 — Signal / Edge Layer

readiness + provenance。

## Task 19 — Decision Layer

reason codes + StrategyVersion。

## Task 20 — Trading Markers

Order/Fill/Position。

## Task 21 — Event Rail

keyboard-accessible time events。

## Task 22 — Details Drawer

quick inspection + deep links。

## Task 23 — Permission Filtering

server + client。

## Task 24 — Error / Freshness

partial overlays, stale, unavailable。

## Task 25 — Performance

bounded loading/rendering。

## Task 26 — Accessibility

chart summary/event rail。

## Task 27 — Tests

backend/frontend/component/Playwright。

## Task 28 — Traceability

13C registry + scenarios。

## Task 29 — Documentation

生成第 512 节文件。

---

# 518. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /market
- /market/klines
- /market/health
- /market/recovery

Market Catalog:
- exchange:
- market type:
- symbols:
- intervals:
- defaults:

Workbench Scope:
- symbol:
- interval:
- context:
- strategy version:
- URL restore:

Kline:
- window query:
- cursor:
- ordering:
- DecimalString:
- open/close/receive time:
- IN_PROGRESS:
- CLOSED:
- dedupe:
- revision:

Market Health:
- readiness:
- WS:
- REST:
- freshness:
- gap:
- recovery:
- clock:
- rate limit:

Data Quality:
- gaps:
- recovery provenance:
- late:
- replay:
- unknown:

Indicators:
- EMA:
- SMA:
- RSI:
- MACD:
- Volume MA:
- Volume Ratio:
- Taker Buy Ratio:
- ATR:
- Recent High/Low:
- Price Change:
- no frontend recompute:

Signal:
- GREEN/RED/NEUTRAL:
- readiness:
- score:
- first baseline:
- edge:
- recovery replay:

Decisions:
- StrategyVersion:
- source Kline:
- reason codes:
- decision time:

Trading Overlay:
- Orders:
- UNKNOWN:
- Fills:
- fees:
- partial fills:
- Positions:
- DEEP_HOLD:
- originating StrategyVersion:

Historical Context:
- Dataset:
- Backtest:
- Shadow:
- lineage:
- no context mixing:

Frontend:
- MarketKlineWorkbenchPage:
- chart:
- panels:
- event rail:
- details drawer:
- toolbar:
- scope selector:
- follow latest:
- copy link:

SSE:
- in-progress:
- closed:
- duplicate:
- out-of-order:
- reconnect:
- resync:

Permissions:
- MARKET_READ:
- strategy overlay:
- trading overlay:
- server filtering:

Security:
- no mutation:
- no exchange call:
- no recovery trigger:
- no secrets:

Performance:
- bounded windows:
- lazy load:
- render throttle:
- query operation IDs:

Accessibility:
- text summary:
- labels:
- keyboard event rail:

Traceability:
- QSP-14C requirements:
- E2E scenarios:

Documentation:
- MARKET-WORKBENCH.md
- KLINE-STATE-SEMANTICS.md
- MARKET-OVERLAY-SEMANTICS.md
- MARKET-DATA-QUALITY-UX.md

Tests:
- backend:
- PostgreSQL:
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
- manual trading from chart
- level-2 order book
- drawing tools
- Pine Script
- browser indicator engine
- multi-symbol synchronized chart
- tick-by-tick replay
- mobile trading chart

TODO:
- ...

Blockers:
- ...
```

---

# 519. Acceptance Criteria

完成后必须满足：

1. Market Price ≠ Closed Kline。
2. In-Progress ≠ Closed。
3. Closed Kline ≠ Signal。
4. Indicator ≠ Signal。
5. Signal ≠ Edge。
6. Edge ≠ Decision。
7. Decision ≠ Intent。
8. Intent ≠ Order。
9. Order ≠ Fill。
10. Fill ≠ Position。
11. Market Readiness ≠ Strategy Readiness。
12. Market Readiness ≠ Live Readiness。
13. WS connected ≠ data complete。
14. latest price fresh ≠ closed Kline fresh。
15. receivedAt ≠ event time。
16. openTime ≠ closeTime。
17. replay ≠ Live。
18. recovery replay ≠ fresh trigger。
19. backfilled Kline ≠ new Live close。
20. marker ≠ authority。
21. frontend indicator ≠ runtime indicator。
22. zoom ≠ authorization。
23. visible data ≠ complete data。
24. no gap marker ≠ complete data。
25. Champion ≠ historical Position StrategyVersion。
26. last GREEN ≠ ready。
27. price up ≠ buy signal。
28. page refresh ≠ recovery。
29. UI retry ≠ domain recovery。
30. authoritative indicators only。
31. no frontend indicator recompute。
32. no frontend signal recompute。
33. no local edge derivation。
34. no local Decision derivation。
35. no Decision→Order inference。
36. no Order→Fill inference。
37. closed/in-progress visual distinction完成。
38. recovery provenance完成。
39. recovery edge not fresh完成。
40. gap visible完成。
41. Market Readiness backend authority完成。
42. freshness explicit完成。
43. timestamp provenance完成。
44. DecimalString完成。
45. no BTC hardcode。
46. no 15m hardcode。
47. no Binance route hardcode。
48. Kline query bounded。
49. deterministic ordering完成。
50. SSE idempotent merge完成。
51. unique Kline logical identity完成。
52. out-of-order cannot regress closed完成。
53. closed cannot reopen完成。
54. chart read-only。
55. page load no recovery。
56. page load no strategy evaluation。
57. page load no execution。
58. chart interaction no mutation。
59. trading markers deep-link完成。
60. StrategyVersion identity完成。
61. originating StrategyVersion preserved。
62. UNKNOWN/STALE/GAP/RECOVERING not normal完成。
63. routes完成。
64. permissions完成。
65. server-side overlay filtering完成。
66. MarketWorkbenchScope完成。
67. context enum完成。
68. live/historical/shadow labels完成。
69. URL scope完成。
70. Workbench header完成。
71. Kline DTO/model完成。
72. raw decimal preservation完成。
73. in-progress display-only完成。
74. in-progress one logical candle完成。
75. closed transition单向完成。
76. openTime排序完成。
77. timestamp tooltip完成。
78. Market Readiness reasons/asOf完成。
79. Gap states完成。
80. no fake candle。
81. gap tooltip完成。
82. recovery provenance完成。
83. replay edge label完成。
84. Market Overview完成。
85. Market Health完成。
86. Market Recovery完成。
87. no auto-recovery action完成。
88. workbench layout完成。
89. scope selector完成。
90. catalog API完成。
91. Kline API完成。
92. cursor opaque完成。
93. range bounded完成。
94. lazy historical load完成。
95. duplicate merge完成。
96. strategy overlay API完成。
97. live/backtest authority分离完成。
98. no cross-context mix完成。
99. exact StrategyVersion完成。
100. indicator list完成。
101. indicator availability metadata完成。
102. panel types完成。
103. missing indicator null完成。
104. indicator params backend-derived完成。
105. signal overlay完成。
106. readiness vs signal完成。
107. score not probability完成。
108. edge provenance完成。
109. first observation no edge完成。
110. GREEN→GREEN no client trigger完成。
111. decision overlay完成。
112. Decision≠Trade文案完成。
113. trading overlay API完成。
114. Order markers完成。
115. UNKNOWN Order marker完成。
116. Fill markers完成。
117. actual fee显示完成。
118. partial fills完成。
119. Position overlay完成。
120. DEEP_HOLD显示完成。
121. Position PnL backend authority完成。
122. marker layering完成。
123. marker clustering no data loss完成。
124. crosshair完成。
125. tooltip sectioning完成。
126. volume panel完成。
127. taker buy ratio完成。
128. no probability wording完成。
129. data quality overlay完成。
130. chart legends/toggles完成。
131. critical warnings outside toggle完成。
132. status badge语义完成。
133. signal badge独立完成。
134. price/time axis完成。
135. operator timezone完成。
136. zoom/pan/reset完成。
137. focus entity完成。
138. copy link完成。
139. no “Go Live” chart button完成。
140. SSE in-progress/closed完成。
141. duplicate/out-of-order处理完成。
142. resync完成。
143. historical no live SSE完成。
144. market API set完成。
145. no all=true完成。
146. overview read models完成。
147. no divergent market status calc完成。
148. workbench warning strip完成。
149. frontend strict types完成。
150. ECharts adapter完成。
151. no business logic in adapter完成。
152. raw DTO preservation完成。
153. bounded render完成。
154. overlay alignment完成。
155. no browser candle aggregation完成。
156. market catalog authority完成。
157. recovery pagination完成。
158. source latency backend-derived完成。
159. security validation完成。
160. no SSRF/arbitrary path完成。
161. logout clears overlays完成。
162. telemetry safe完成。
163. metrics完成。
164. operation IDs完成。
165. OPERATIONAL workload完成。
166. no cross-domain giant query完成。
167. benchmark scenario登记完成。
168. accessibility完成。
169. chart text summary完成。
170. event rail keyboard完成。
171. loading states完成。
172. stale overlay明确完成。
173. background tab resync完成。
174. offline state完成。
175. time presets bounded完成。
176. tooltip fields完成。
177. no trading-advice wording完成。
178. file structure完成。
179. component boundaries完成。
180. no mutation API from components完成。
181. backend public read facades完成。
182. no new business module完成。
183. separate endpoints优先完成。
184. historical dataset frozen source完成。
185. Backtest lineage完成。
186. Shadow lineage完成。
187. no cross-run mix完成。
188. bounded range queries完成。
189. Position overlap query完成。
190. no browser 1m→15m aggregation完成。
191. unit scope tests完成。
192. Kline merge tests完成。
193. gap tests完成。
194. indicator tests完成。
195. signal/edge tests完成。
196. decision tests完成。
197. trading marker tests完成。
198. precision tests完成。
199. timezone/DST tests完成。
200. permission tests完成。
201. partial failure tests完成。
202. SSE tests完成。
203. accessibility tests完成。
204. backend Kline tests完成。
205. backend health tests完成。
206. backend strategy overlay tests完成。
207. backend trading overlay tests完成。
208. historical context tests完成。
209. no StrategyRuntime evaluate query test完成。
210. no recovery side effect test完成。
211. no Exchange call test完成。
212. no Trading side effect test完成。
213. PostgreSQL Testcontainers完成。
214. no H2完成。
215. query plan tests完成。
216. Playwright workbench完成。
217. in-progress→closed E2E完成。
218. gap/recovery E2E完成。
219. signal-edge E2E完成。
220. trading overlay E2E完成。
221. historical context E2E完成。
222. permission E2E完成。
223. SSE resync E2E完成。
224. 13C requirements登记完成。
225. Q0/Q1 classification完成。
226. frontend docs生成完成。
227. `mvn test`通过。
228. `mvn verify`通过。
229. frontend lint通过。
230. frontend typecheck通过。
231. frontend unit tests通过。
232. frontend build通过。
233. Playwright通过。
234. traceability validation通过。

---

# 520. Final Constraint

QSP Market Workbench 必须始终遵循：

```text
Authoritative Market Facts
→ Kline Read Model
→ Closed / In-Progress Separation
→ Market Readiness / Data Quality
→ Strategy Runtime Outputs
→ Signal / Edge / Decision Overlay
→ Trading Facts
→ Order / Fill / Position Overlay
→ Read-Only Chart
→ Deep Link To Authoritative Detail
```

时间与数据质量必须始终遵循：

```text
Event Time
≠ Received Time

IN_PROGRESS
→ CLOSED
never reverse

Gap
→ visible
→ recovery provenance
→ replay semantics
```

策略解释必须始终遵循：

```text
Indicator
≠ Signal
≠ Signal Edge
≠ StrategyDecision
≠ TradingIntent
≠ Order
≠ Fill
```

绝不：

```text
browser
→ recompute authoritative EMA/RSI/MACD
```

绝不：

```text
GREEN
→ locally infer BUY_TRIGGER
```

绝不：

```text
Decision OPEN_POSITION
→ display executed trade
```

绝不：

```text
Order FILLED-looking status
→ invent Fill marker
```

绝不：

```text
recovered historical edge
→ display as fresh Live BUY_TRIGGER
```

绝不：

```text
missing Kline
→ synthesize candle
```

绝不：

```text
page load
→ trigger REST recovery
```

绝不：

```text
chart action
→ submit/cancel order
```

绝不：

```text
latest price fresh
→ claim closed Kline fresh
```

绝不：

```text
WS connected
→ claim Market READY
```

绝不：

```text
current Champion
→ relabel old Position/Trade history
```

绝不：

```text
Backtest overlay
→ silently combine Live outputs
```

必须始终成立：

```text
MarketWorkbenchScope
= exact exchange/symbol/interval/context identity

KlinePoint
= authoritative market candle projection

IN_PROGRESS
= display-only current candle observation

CLOSED
= formal completed market candle

MarketHealthSnapshot
= backend-authoritative market readiness/data-quality projection

KlineProvenance
= exact market source/recovery lineage

IndicatorOverlay
= StrategyRuntime-produced indicator evidence

SignalOverlay
= authoritative GREEN/RED/NEUTRAL + readiness

SignalEdgeOverlay
= authoritative edge with Live/Replay provenance

StrategyDecisionOverlay
= exact StrategyVersion decision evidence

OrderMarker
= authoritative order fact

FillMarker
= authoritative execution fact

PositionMarker
= authoritative position lifecycle projection

EventRail
= keyboard-accessible cross-domain timeline projection

Kline Workbench
= read-only market observation and explanation surface
```

只有当 QSP 能明确回答：

```text
图上最后一根Kline到底是IN_PROGRESS还是CLOSED？
策略正式使用的是哪一根Closed Kline？
Market READY还是仅仅WS CONNECTED？
中间有没有Gap？
哪些Kline是REST recovery补回来的？
某个BUY_TRIGGER到底是Live产生还是Recovery Replay？
GREEN Signal和BUY_TRIGGER为什么不是同一件事？
这个Decision来自哪个StrategyVersion？
这个Order和Fill分别是什么时间、什么状态？
某个Position为什么仍绑定旧StrategyVersion，而不是当前Champion？
Backtest/Shadow/Live为什么不会在同一个overlay里静默混合？
浏览器断线重连以后为什么不会画出重复closed candle？
为什么打开Market页面不会触发Recovery、StrategyRuntime或真实下单？
```

QSP 才真正拥有一个适合策略研究、交易解释与生产运营共同使用的 Kline Workbench，而不是一个会把实时价格、策略信号与实际成交混在一起的普通行情图。
