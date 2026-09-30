# QSP-02 前端架构 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Repository**: `qsp`  
> **Frontend**: `unm`  
> **Backend**: `unx`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`

---

# 1. Objective

本文件定义 QSP 前端 `unm` 的整体工程架构、目录边界、页面规划、API 接入方式、实时数据机制、状态管理原则、图表职责、错误处理、测试要求和 Codex 实现规范。

QSP 前端不是交易规则执行器。

前端的核心职责是：

```text
Observe
Configure
Operate
Research
Explain
```

即：

- 查看市场状态；
- 查看策略状态；
- 查看 Signal；
- 查看 Strategy Decision；
- 查看 Position / Order / Fill / Trade；
- 查看 Portfolio / PnL；
- 发起明确的用户 Command；
- 编辑策略配置；
- 启动 Backtest / Experiment；
- 展示研究结果；
- 展示系统 Readiness；
- 帮助用户理解“系统为什么这样决策”。

前端不得成为核心交易逻辑的第二实现。

---

# 2. Scope

本规格覆盖：

```text
Vue project structure
TypeScript rules
Routing
Layout
Pinia usage
HTTP API layer
SSE realtime layer
Error handling
Loading state
Dashboard architecture
Market visualization
Signal visualization
Decision visualization
Position / PnL visualization
Strategy configuration UI architecture
Backtest / Experiment UI architecture
System status UI
Testing
Frontend security baseline
Codex implementation requirements
```

---

# 3. Non-Goals

本规格不实现具体业务页面的全部细节。

本阶段不要求完整实现：

```text
Binance trading UI
Strategy editor
Backtest result analytics
Experiment matrix
AI chat
AI research workspace
Advanced chart drawing tools
Mobile native application
Multi-language system
Complex RBAC
Micro frontend
SSR
```

这些能力后续按对应业务规格逐步实现。

本规格首先建立稳定的前端工程地基。

---

# 4. Technology Baseline

统一使用：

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

要求：

```text
Vue Composition API
<script setup lang="ts">
TypeScript strict mode
```

除非已有项目结构有明确原因，否则不使用 Options API 作为主要开发方式。

---

# 5. Frontend Root

目录：

```text
qsp/unm/
```

建议基础结构：

```text
unm/
├── src/
├── public/
├── tests/
├── package.json
├── tsconfig.json
├── vite.config.ts
├── eslint.config.*
└── ...
```

不得把前端代码放进：

```text
unx/src/main/resources/static
```

QSP 保持前后端源码独立，但位于同一 Monorepo。

---

# 6. Source Structure

推荐：

```text
src/
├── api/
├── assets/
├── components/
├── composables/
├── config/
├── layouts/
├── router/
├── stores/
├── types/
├── utils/
├── views/
├── App.vue
└── main.ts
```

随着业务增加，允许按 Feature 继续拆分。

不要在项目一开始创建几十层抽象目录。

---

# 7. Views

页面级组件统一放：

```text
src/views/
```

V1 规划：

```text
DashboardView.vue
MarketView.vue
SignalsView.vue
DecisionLogsView.vue
PositionsView.vue
OrdersView.vue
TradesView.vue
StrategiesView.vue
BacktestsView.vue
ExperimentsView.vue
SystemStatusView.vue
```

后续 AI / Research 阶段再增加：

```text
ResearchView.vue
AIResearchView.vue
ShadowView.vue
```

不提前实现空页面。

---

# 8. Components

可复用展示组件：

```text
src/components/
```

示例：

```text
MetricCard
StatusBadge
KlineChart
SignalBadge
DecisionBadge
ReasonCodeView
PositionTable
PnLSummary
EmptyState
ErrorState
LoadingState
```

原则：

> Component 负责展示和交互，不拥有后端业务规则。

例如：

```text
ProfitEligibilityBadge
```

可以展示：

```text
eligible = true
```

但不能自己重新计算 Profit Eligibility。

---

# 9. Feature Organization

当某个业务页面复杂后，可以采用：

```text
src/features/market/
src/features/strategy/
src/features/trading/
src/features/backtest/
```

但不要一开始同时维护：

```text
views/market
components/market
features/market
modules/market
domains/market
```

造成重复分类。

V1 原则：

```text
Page → views
Reusable UI → components
Business API → api
Reusable stateful logic → composables
Global/shared runtime state → stores
```

---

# 10. Router

使用：

```text
Vue Router
```

建议路由：

```text
/
→ /dashboard

/market
/signals
/decisions
/positions
/orders
/trades
/strategies
/backtests
/experiments
/system
```

未来：

```text
/research
/shadow
/ai
```

路由名称使用稳定英文标识。

页面标题可使用中文。

---

# 11. Main Layout

推荐统一：

```text
AppLayout
├── Sidebar
├── Header
├── SystemStatusStrip
└── RouterView
```

Sidebar：

```text
Dashboard
Market
Signals
Decisions
Positions
Orders
Trades
Strategies
Backtests
Experiments
System
```

系统状态区域应持续可见关键状态，例如：

```text
Execution Mode
Market Readiness
Trading Readiness
Live Trading State
```

目的：

避免用户在不知当前运行模式的情况下误操作。

---

# 12. Execution Mode Visibility

前端必须明确展示当前：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

特别是：

```text
LIVE
```

不得只通过颜色暗示。

必须直接显示文本。

例如：

```text
Execution Mode: PAPER
```

如果未来进入 LIVE，应有更明显但不夸张的视觉区别。

前端显示不替代后端 Safety Gate。

---

# 13. Frontend Does Not Own Trading Rules

禁止前端实现并作为真实依据：

```text
NetProfitRate calculation
Profit Eligibility
Signal Edge
Position State Transition
Trade Eligibility
Exchange Quantity Normalization
Trailing Stop Trigger
NO_CAPITAL determination
```

这些全部由 Backend 返回。

前端可以为了展示计算：

```text
chart percentage
UI-only formatting
visual derived value
```

但不得将其作为真实交易决策来源。

---

# 14. API Layer

所有 HTTP 请求统一经过：

```text
src/api/
```

建议：

```text
api/
├── client.ts
├── market.ts
├── strategy.ts
├── trading.ts
├── portfolio.ts
├── backtest.ts
├── experiment.ts
└── system.ts
```

页面不得散布：

```ts
fetch(...)
```

或：

```ts
axios(...)
```

请求。

如果项目选择原生 `fetch`，统一封装。

如果选择 Axios，则也必须统一 client。

不要同时混用多种 HTTP Client。

---

# 15. API Client Responsibilities

统一 API Client 负责：

```text
Base URL
JSON serialization
Common headers
Correlation ID propagation if applicable
Timeout
Error normalization
Authentication hook when future required
```

API Client 不负责：

```text
Trading Rules
Signal Calculation
PnL Calculation
```

---

# 16. API Type Safety

Request / Response 必须定义 TypeScript 类型。

例如：

```ts
export interface MarketKlineDto {
  symbol: string
  interval: string
  openTime: string
  closeTime: string
  openPrice: string
  highPrice: string
  lowPrice: string
  closePrice: string
  baseVolume: string
  closed: boolean
}
```

金融值从 Backend 返回时优先使用：

```text
string
```

而不是 JavaScript `number` 作为精确金融事实传输。

原因：

JavaScript `number` 是 IEEE-754 floating point，不能作为高精度金融值的唯一表达。

---

# 17. Decimal Display

后端金额例如：

```json
{
  "netProfit": "12.34870000"
}
```

前端接收为：

```ts
string
```

展示层可以使用 Decimal library 或受控 formatter 进行：

```text
format
percentage display
chart conversion
```

但不得改变 Backend Source of Truth。

如果 V1 暂不引入 Decimal library，至少：

- 保留原始 string；
- 仅在图表显示时转换 number；
- 不用转换后的 number 发起交易金额计算。

---

# 18. Date / Time

Backend 时间统一按 ISO-8601 UTC 传输，例如：

```text
2026-09-28T12:00:00Z
```

前端：

- 保留原始时间；
- UI 可以转换用户本地时间；
- 图表可以按浏览器时区展示；
- 不改变 Kline 原始时间边界。

前端不得根据本地时区重新定义 15m Kline。

---

# 19. Pinia Usage

Pinia 用于真正跨页面、跨组件共享的状态。

推荐首期 Store：

```text
systemStore
portfolioStore
marketRuntimeStore
```

但不要把所有 API Response 都放进 Pinia。

页面一次性查询数据可以使用：

```text
local reactive state
composable
```

原则：

> Global Store 只保存真正具有应用级生命周期的状态。

---

# 20. System Store

建议：

```text
SystemState
├── backendConnected
├── executionMode
├── marketReadiness
├── accountReadiness
├── tradingReadiness
├── liveTradingEnabled
└── lastUpdatedAt
```

这些值来自 Backend。

前端不能自己推断：

```text
Market WebSocket seems active
→ Trading Ready
```

必须以后端状态为准。

---

# 21. Market Runtime Store

只保存当前实时视图需要的轻量状态，例如：

```text
latestKline
latestClosedKline
latestSignal
latestDecision
connectionState
```

完整历史 Kline 不建议无限堆积在全局 Store。

图表需要历史数据时：

```text
REST initial load
+
SSE incremental update
```

---

# 22. Portfolio Store

可保存：

```text
availableCapital
frozenCapital
positionCapital
realizedPnL
unrealizedPnL
equity
capitalUtilization
activePositionCount
lastUpdatedAt
```

全部以后端 Portfolio Snapshot 为准。

不要从 Position Table 在浏览器重新聚合出“权威 Portfolio”。

---

# 23. SSE Baseline

V1 浏览器实时推送优先：

```text
Server-Sent Events
```

原因：

QSP UI 当前主要需要：

```text
Backend → Browser
```

单向实时更新。

不需要因为 Binance Market 使用 WebSocket，就强制 Browser 也使用 WebSocket。

---

# 24. SSE Event Types

未来后端可以推送：

```text
MarketUpdated
SignalUpdated
DecisionCreated
PositionUpdated
PortfolioUpdated
SystemStateChanged
```

前端建立统一：

```text
RealtimeEventClient
```

不要每个页面单独创建 EventSource。

---

# 25. SSE Lifecycle

统一管理：

```text
connect
disconnect
reconnect
event dispatch
error handling
last event tracking
```

页面不应该：

```text
onMounted → new EventSource
```

然后各自永久维护连接。

推荐由：

```text
composable / runtime service
```

集中管理。

---

# 26. SSE Is Not Source of Truth

SSE 可能：

- 断线；
- 丢失浏览器会话；
- 页面刷新；
- 重连。

因此：

```text
REST = state recovery
SSE  = realtime notification/update
```

页面首次进入：

```text
REST Query
→ render current state
→ SSE incremental update
```

重连后必要时重新 REST refresh。

不要假设 SSE 是永久可靠事件存储。

---

# 27. Dashboard

Dashboard 目标是快速回答：

```text
系统现在正常吗？
当前策略在做什么？
资金现在是什么状态？
有没有持仓？
最近为什么买/卖/不操作？
```

首期建议展示：

```text
Execution Mode
Market Readiness
Latest Closed Kline
Current Signal
Latest Strategy Decision

Account Equity
Available Capital
Position Capital
Realized PnL
Unrealized PnL
Capital Utilization

Active Positions
Recent Decisions
Recent Trades
```

不要在 Dashboard 堆满所有研究图表。

---

# 28. Market Page

Market 页面至少支持：

```text
Symbol
Interval
Kline Chart
Volume
Current Price
Latest Closed Kline Time
Market Connection State
Market Data Quality
```

V1：

```text
BTCUSDT
15m
```

但组件/API 不应写死只支持 BTCUSDT。

---

# 29. Kline Chart

使用：

```text
Apache ECharts
```

Kline Chart 负责：

```text
Candlestick
Volume
Optional indicator overlays
Signal markers
Decision markers
```

指标是否展示由 UI 配置决定。

不要把图表上画出的 Indicator 当成 Backend Strategy 实际使用指标。

必须区分：

```text
Displayed Indicator
Strategy Required Indicator
```

如果展示 Strategy 实际指标，应使用 Backend 返回的对应 Snapshot / Definition。

---

# 30. Open vs Closed Kline

UI 必须能够区分：

```text
OPEN KLINE
CLOSED KLINE
```

因为正式策略只消费 Closed Kline。

如果显示当前未收盘 Candle，应明确其状态。

禁止 UI 给用户造成：

> 当前未收盘 Candle 已经触发正式策略

的错误印象。

---

# 31. Signal View

Signal 页面/组件至少展示：

```text
Current Signal
Previous Signal
Signal Score
Signal Edge
Generated At
Strategy Version
Component Scores
Evidence
```

Signal 状态：

```text
GREEN
RED
NEUTRAL
```

颜色可以辅助，但必须同时显示文本。

不能只靠：

```text
绿色 / 红色
```

表达语义。

---

# 32. Decision View

Decision 是 QSP 最重要的可解释性 UI 之一。

至少展示：

```text
Decision
Reason Code
Evidence
Strategy Version
Config Snapshot
Signal
Target Position
Execution Mode
Decision Time
```

Decision：

```text
BUY
SELL
HOLD
SKIP
NO_ACTION
```

例如：

```text
Decision: HOLD
Reason: PROFIT_NOT_ELIGIBLE
Current Net Profit Rate: 0.41%
Required Profit Rate: 1.00%
```

这些数值来自 Backend Evidence。

---

# 33. Reason Code Presentation

Reason Code 是机器可分析字段。

UI 可以映射为中文说明。

例如：

```text
PROFIT_NOT_ELIGIBLE
→ 当前仓位尚未达到最低盈利退出条件
```

但必须保留原始 Reason Code 可查看。

推荐：

```text
Human Message
Technical Reason Code
Evidence
```

三层同时存在。

---

# 34. Positions Page

Position Table 建议：

```text
Position ID
Symbol
State
Entry Price
Quantity
Acquisition Cost
Current Price
Unrealized PnL
Net Profit Rate
Highest Profit Rate
Opened At
Holding Duration
Strategy Version
```

后续可展开：

```text
Entry Order
Fills
Fees
Decision History
Exit Rule
```

---

# 35. Independent Position UI

必须按 QSP 独立 Position 展示。

例如：

```text
BTCUSDT Position A
BTCUSDT Position B
BTCUSDT Position C
```

不能因为交易所只有一个 BTC Balance 就把它们合并成一个 Position。

Portfolio 可以聚合。

Position 页面必须保留独立交易生命周期。

---

# 36. Orders Page

至少：

```text
QSP Order ID
Exchange Order ID
Position ID
Symbol
Side
Type
Requested Quantity
Requested Quote Amount
Status
Created At
```

订单详情：

```text
Fills
Fee
Exchange Status
Related Decision
```

---

# 37. Trades Page

Trade 表示完成或可分析的交易生命周期。

建议展示：

```text
Trade ID
Position ID
Entry Time
Exit Time
Acquisition Cost
Net Sell Income
Net Profit
Net Profit Rate
Holding Duration
Strategy Version
Exit Reason
```

不要仅展示 Exchange Order。

---

# 38. Strategies Page

未来 Strategy 页面至少区分：

```text
Strategy
Strategy Version
Champion
Candidate
Status
```

可以查看：

```text
Indicator Requirements
Signal Definition
Exit Definition
Config Snapshot
Version History
```

V1 不要求实现复杂可视化策略编排器。

初期配置编辑可以采用：

```text
Form
Structured JSON Preview
```

但保存前必须由 Backend 验证。

---

# 39. Indicator Configuration UI

未来编辑 Indicator 时，不得写死：

```text
只有 EMA / RSI / MACD
```

前端应由 Backend Metadata / Definition 驱动。

例如：

```text
Indicator Type
Parameter Schema
Current Parameters
Enabled
```

这样新增：

```text
VWAP
ADX
Custom Indicator
```

时不需要大改整个页面。

具体 Metadata API 在 Strategy 规格中定义。

---

# 40. Backtests Page

至少规划：

```text
Backtest List
Backtest Create
Backtest Status
Backtest Metrics
Backtest Trade List
Decision Timeline
```

创建时未来需要：

```text
Strategy Version
Config Snapshot / Candidate Config
Dataset
Initial Capital
Execution Model
Fee Model
Slippage Model
```

UI 不自己运行 Backtest。

---

# 41. Experiments Page

后续展示：

```text
Experiment Definition
Baseline
Parameter Space
Candidates
Progress
Metrics
Comparison
```

禁止只突出：

```text
Highest Return
```

应该同时展示：

```text
Return
Max Drawdown
Trade Count
Win Rate
Holding Time
Capital Utilization
```

具体 Evaluator 以后端结果为准。

---

# 42. System Status Page

System 页面用于排查：

```text
Backend Status
Database Status
Redis Status
Market Connection
Market Data Quality
Last Closed Kline
Account Reconciliation
Trading Readiness
Execution Mode
Live Trading Enabled
```

不要暴露：

```text
API Secret
Database Password
Private Token
```

---

# 43. User Commands

用户操作必须区分：

```text
Query
Command
```

危险 Command 例如未来：

```text
Enable Strategy
Start Paper Runtime
Stop Runtime
Request Promotion
Enable Live Trading
```

应使用明确按钮和确认流程。

但真正的权限和 Safety Check 必须在 Backend。

前端 Confirm Dialog 不是安全边界。

---

# 44. Live Trading UI Safety

Live Trading 默认：

```text
DISABLED
```

如果未来提供启用入口：

1. 明确显示 LIVE。
2. 不与 PAPER 按钮混淆。
3. 显示 Backend 当前 Safety State。
4. 必须二次确认。
5. Backend 必须再次验证。

即使用户修改浏览器 JavaScript，也不能绕过 Backend Safety Gate。

---

# 45. Loading State

所有主要数据区域必须考虑：

```text
initial loading
refreshing
empty
error
ready
```

禁止：

```text
request pending
→ blank screen
```

也禁止把：

```text
0
```

当作“数据还没加载”。

---

# 46. Empty State

例如：

```text
No Position
No Trade
No Backtest
```

必须与：

```text
API Error
Loading
```

区分。

尤其：

```text
没有交易
```

不能被误显示成：

```text
交易数据加载失败
```

---

# 47. Error Handling

API Error 统一标准化。

前端至少区分：

```text
Validation Error
Unauthorized / Forbidden
Not Found
Conflict
Backend Failure
Network Failure
Timeout
```

用户消息应简洁。

开发信息可以进入：

```text
console in development
technical details panel where appropriate
```

禁止直接把完整 Backend Stack Trace 显示给用户。

---

# 48. Toast vs Persistent Error

短暂操作反馈：

```text
Toast / Message
```

页面核心数据加载失败：

```text
Persistent Error State
+ Retry
```

例如 Market 数据加载失败不能只闪一个 3 秒 Toast 然后留下空页面。

---

# 49. Query Refresh

实时页面应支持：

```text
manual refresh
```

SSE 断线时可以：

```text
show disconnected state
retry connection
REST refresh
```

不要静默显示过期数据。

---

# 50. Stale Data

重要实时 Snapshot 建议包含：

```text
lastUpdatedAt
```

UI 可以显示：

```text
Last updated
```

未来 Backend 如果返回：

```text
STALE
```

必须明确展示。

特别是：

```text
Market Data
Portfolio
System Readiness
```

---

# 51. Number Formatting

统一 formatter：

```text
formatPrice
formatQuantity
formatMoney
formatPercentage
formatDuration
```

不要每个页面自行：

```ts
value.toFixed(2)
```

精度规则由数据语义决定。

例如 BTC Quantity 与 USDT Amount 的显示精度可能不同。

---

# 52. Percentage Semantics

Backend 返回比例时必须明确约定。

推荐：

```text
0.01 = 1%
```

前端 formatter：

```text
0.01
→ 1.00%
```

不要有的 API 返回：

```text
0.01
```

有的返回：

```text
1
```

表示同一个 1%。

具体 API Contract 后续统一。

---

# 53. Color Semantics

可使用颜色辅助：

```text
GREEN
RED
NEUTRAL
Profit
Loss
Ready
Not Ready
```

但不得仅靠颜色传递信息。

必须配合：

```text
Text
Icon
Label
```

方便可访问性和避免语义误解。

---

# 54. Responsive Baseline

QSP 首期优先 Desktop。

最低目标：

```text
Laptop / Desktop usable
```

不要求 V1 完整移动端适配。

但布局不得硬编码成只能在单一屏幕宽度运行。

表格在较小宽度可：

```text
horizontal scroll
column priority
```

---

# 55. Theme

V1 可以使用 Element Plus 默认主题基础。

不需要提前建设复杂 Design System。

如果需要 Dark Mode，应作为 UI Enhancement，不阻挡核心业务开发。

避免在业务组件中散布大量硬编码 CSS Color。

---

# 56. Accessibility

基础要求：

- Button 有明确文本/aria-label；
- Form Label 正确；
- 状态不只靠颜色；
- Keyboard 基础操作可用；
- Dialog Focus 合理；
- Chart 关键数据有文本替代区域。

不要求 V1 完成高级 WCAG 审计，但不能完全忽略。

---

# 57. Frontend Security

前端不得保存：

```text
Binance API Secret
AI Provider Secret
Database Credential
```

不要把 Secret 放：

```text
VITE_*
```

因为 Vite Client Environment 会进入浏览器 Bundle。

只有真正可以公开给浏览器的配置才允许使用：

```text
VITE_*
```

---

# 58. API Base URL

使用环境配置：

```text
VITE_API_BASE_URL
```

但不要在代码里硬编码：

```text
http://localhost:8080
```

开发环境可由 Vite Proxy 简化跨域。

Production URL 由部署环境决定。

---

# 59. CORS

CORS 是 Backend / deployment concern。

不要通过：

```text
disable browser security
```

解决开发问题。

本地开发可以使用：

```text
Vite dev proxy
```

---

# 60. Type Organization

通用 API 类型可放：

```text
src/types/
```

但不要建立一个巨型：

```text
types/index.ts
```

包含整个系统所有模型。

建议按领域：

```text
types/market.ts
types/strategy.ts
types/trading.ts
types/portfolio.ts
```

如果类型只属于某 API，也可以与 API 模块放近。

---

# 61. Domain DTO vs UI Model

Backend DTO 不一定直接等于 UI View Model。

允许：

```text
API DTO
→ View Model Mapper
→ Component
```

例如：

```text
raw ISO time
→ formatted local time
```

但 Mapper 不得重新实现交易规则。

---

# 62. Composables

适合放：

```text
useRealtimeEvents
useAsyncState
usePagination
useMarketChart
```

不适合：

```text
useCalculateRealProfit
useDecideWhetherToSell
```

因为后者属于 Backend Domain。

---

# 63. Utilities

`utils` 必须保持小。

允许：

```text
date formatting
number formatting
safe display conversion
```

禁止：

```text
strategyUtils.ts
```

变成隐藏的第二套 Strategy Engine。

---

# 64. Testing Baseline

前端测试分：

```text
Unit / Component Test
Integration-style UI Test
E2E Test
```

工具：

```text
Vitest
Playwright
```

不要求每个简单展示组件都有大量测试。

重点测试业务交互和高风险状态。

---

# 65. Vitest

至少覆盖：

```text
formatter
API error normalization
Pinia store transitions
SSE event dispatch
critical view logic
```

涉及：

```text
Signal / Decision display
Execution Mode display
```

应验证状态映射正确。

---

# 66. Playwright

后续核心 E2E 至少覆盖：

```text
Open Dashboard
View system mode
View market data
Open positions
Open decision detail
Start a paper/backtest command when implemented
```

Live Trading E2E 不允许真实提交 Binance Order。

Live 场景必须 Mock / Stub / Dedicated Safe Environment。

---

# 67. API Mocking

前端独立开发允许使用 Mock。

Mock DTO 必须与真实 Backend Contract 保持一致。

不要长期维护一套与 Backend 完全不同的数据结构。

后续可根据 OpenAPI / shared contract 自动辅助，但 V1 不强制引入代码生成。

---

# 68. No Shared Java/TypeScript Model Package

不要为了复用 DTO 建立复杂跨语言共享源码。

Java 与 TypeScript 分别维护自己的边界类型。

如果后续 API 数量显著增加，再考虑：

```text
OpenAPI Type Generation
```

V1 不需要因此增加构建复杂度。

---

# 69. Performance Baseline

市场图表可能包含大量 Kline。

避免：

```text
every SSE event
→ reload entire historical dataset
```

推荐：

```text
initial REST window
+
incremental realtime update
```

长历史数据使用：

```text
pagination
time range query
lazy loading
```

不要一次请求多年 15m Kline 到浏览器。

---

# 70. Table Baseline

Positions / Orders / Trades / Decisions 使用服务端可扩展分页模型。

V1 数据少时可以简单实现，但 API/UI 结构应预留：

```text
page
size
sort
filter
```

不要默认一次返回全部历史交易。

---

# 71. Decision Explainability UX

Decision Detail 应最终能形成链路：

```text
Market Snapshot
        ↓
Indicators
        ↓
Signal
        ↓
Signal Edge
        ↓
Strategy Decision
        ↓
Reason Code
        ↓
Trade Eligibility
        ↓
Execution
```

这比只显示：

```text
BUY at 100000
```

更重要。

QSP UI 的核心产品价值之一就是：

> 能解释策略为什么行动，以及为什么没有行动。

---

# 72. Audit Navigation

未来应允许从：

```text
Trade
```

跳到：

```text
Position
Decision
Strategy Version
Config Snapshot
Orders
Fills
```

也允许从：

```text
Decision
```

查看：

```text
Signal
Indicator Snapshot
Market Snapshot
```

V1 不要求一次实现全部跳转，但 ID 和路由设计应支持未来关联。

---

# 73. Strategy Version Display

所有关键交易/研究页面如果涉及策略结果，应显示：

```text
Strategy Name
Strategy Version
```

不能只显示：

```text
Current Strategy
```

因为历史 Trade 可能来自旧版本。

---

# 74. Config Snapshot Display

历史 Decision / Backtest 应显示：

```text
Config Snapshot ID
```

必要时允许展开配置。

不能直接读取当前 Strategy Config 来解释历史 Decision。

---

# 75. Realtime Event Ordering

SSE 事件可能因网络情况产生延迟。

前端更新 Snapshot 时应使用：

```text
occurredAt / version / sequence
```

等后端提供的排序信息（具体 Contract 后续定义）。

不要盲目认为：

> 浏览器收到顺序 = 业务发生顺序。

在后端尚未提供 sequence 前，至少避免明显用旧 `updatedAt` 覆盖新状态。

---

# 76. Optimistic UI

交易和策略关键 Command 默认不要使用激进 Optimistic Update。

例如：

```text
Enable Strategy
Start Runtime
Promotion Request
```

应：

```text
send command
→ backend confirms
→ refresh authoritative state
```

普通无风险 UI 偏好设置可以 optimistic。

---

# 77. Confirmation Rules

高影响操作未来至少包括：

```text
Stop Runtime
Enable Live Trading
Disable Strategy
Request Champion Promotion
```

UI 应确认。

但不要给普通：

```text
Filter
Refresh
Open Detail
```

增加无意义确认。

---

# 78. Frontend Logging

生产前端避免：

```text
console.log(full API response)
```

尤其可能包含账户信息时。

开发环境日志应受控。

未来如接前端错误监控，再单独设计。

---

# 79. Initial Implementation Tasks

Codex 按以下顺序实现本规格的前端地基。

## Task 1 — Inspect Existing `unm`

检查：

```text
package.json
existing Vue project
Vite config
router
Pinia
lint
tests
```

已有正确实现必须复用。

## Task 2 — Align Toolchain

确保：

```text
Vue 3
TypeScript
Vite 8
Node 24 baseline
```

及必要依赖。

## Task 3 — Establish Source Structure

创建实际需要的：

```text
api
components
composables
layouts
router
stores
types
views
```

不要创建大量空文件。

## Task 4 — Establish App Layout

实现：

```text
Sidebar
Header
System Status area
RouterView
```

## Task 5 — Establish Routes

建立首期页面路由。

尚未实现业务内容的页面可以暂时使用明确 Placeholder，但不要伪造业务数据。

## Task 6 — Establish API Client

统一：

```text
base URL
JSON
timeout
error normalization
```

## Task 7 — Establish System Store

支持 Backend 状态接入的结构。

## Task 8 — Establish Realtime Client

建立 SSE 基础 abstraction。

如果 Backend SSE endpoint 尚未实现，前端实现应允许未连接状态，不伪造“Connected”。

## Task 9 — Establish Formatting Utilities

实现：

```text
price
quantity
money
percentage
datetime
duration
```

基础 formatter。

## Task 10 — Establish Shared State Components

例如：

```text
LoadingState
EmptyState
ErrorState
StatusBadge
```

## Task 11 — Establish Tests

加入：

```text
Vitest baseline
Playwright baseline
```

并至少验证应用可启动和关键导航。

---

# 80. Initial Page Scope

在业务 API 尚未开发前，本规格只要求建立页面骨架。

可以显示：

```text
Not available yet
Waiting for backend capability
```

禁止硬编码假数据让页面看起来“已经完成”。

开发 Mock 必须：

- 明确只在 dev/test 使用；
- 不进入 production 默认行为。

---

# 81. Test Requirements

至少需要：

## 81.1 Application Mount Test

Vue Application 能正常 mount。

## 81.2 Router Test

关键 route 可解析。

## 81.3 API Error Normalization Test

不同 HTTP / network error 能转换为统一前端错误模型。

## 81.4 Formatter Test

验证：

```text
percentage
money
time
```

等关键格式化。

## 81.5 System Store Test

验证 Backend state 更新逻辑。

## 81.6 Realtime Dispatch Test

验证 SSE Event 能路由到正确 handler/store。

## 81.7 Playwright Smoke Test

至少：

```text
load application
navigate dashboard
navigate market
navigate system
```

不得依赖真实 Binance。

---

# 82. Acceptance Criteria

完成本规格后：

1. `unm` 使用 Vue 3 + TypeScript。
2. Vite 8 配置正常。
3. TypeScript strict mode 开启。
4. Pinia 正常工作。
5. Vue Router 正常工作。
6. Element Plus 正常接入。
7. ECharts 依赖可供后续 Market 页面使用。
8. API Client 统一存在。
9. 页面不直接散布 HTTP Client。
10. SSE 有统一连接抽象。
11. REST 与 SSE 职责明确。
12. System Store 可以表达 Execution Mode / Readiness。
13. 前端不计算权威 PnL。
14. 前端不计算 Trade Eligibility。
15. 前端不实现 Signal Edge。
16. 前端不控制 Position State Transition。
17. 金融 API 字段支持 string precision。
18. Kline 时间不会被本地时区重新定义。
19. Layout 和基础导航可用。
20. Dashboard / Market / Signals / Decisions / Positions / Orders / Trades / Strategies / Backtests / Experiments / System 有明确路由规划。
21. Live Trading 状态有明确展示位置。
22. Live Trading 默认没有可绕过后端的启用逻辑。
23. Loading / Empty / Error 状态有统一基础组件或模式。
24. Vitest 基础测试通过。
25. Playwright smoke test 可运行。
26. 没有真实 API Secret 进入浏览器代码。
27. 没有为了未来需求引入 Micro Frontend / SSR 等额外复杂度。
28. `npm` 项目 build 成功。
29. lint/test/build 均通过项目当前脚本。
30. 没有伪造 Production 业务数据来掩盖 Backend 尚未完成。

---

# 83. Codex Verification

完成后至少执行项目实际可用的：

```text
npm install
npm run lint
npm run test
npm run build
```

以及：

```text
Playwright smoke test
```

如果项目使用：

```text
pnpm
```

或其他已确定 Package Manager，应延续现有项目选择，不得同时生成多个 lockfile。

一个 Repository 只能保留当前确定的前端 Package Manager lockfile。

---

# 84. Codex Completion Report

Codex 完成后报告：

```text
Implemented:
- ...

Routes:
- ...

Stores:
- ...

API / Realtime:
- ...

Tests:
- ...

Verification:
- lint:
- test:
- build:
- e2e:

Changed files:
- ...

TODO:
- ...

Blockers:
- ...
```

Backend 尚未提供 API 不属于前端失败。

应明确标记：

```text
Waiting for backend contract
```

而不是自行创造 Production Contract。

---

# 85. Final Constraint

QSP 前端的判断标准不是页面数量，而是：

> 用户是否能够清楚看到系统当前状态、策略为什么做出决策、资金和仓位发生了什么，以及当前看到的是哪一个 Strategy Version / Execution Mode。

前端必须始终保持：

```text
Backend owns truth.
Frontend owns presentation and interaction.
```

当未来策略从 EMA / RSI 转向完全不同的指标、价格结构、统计模型甚至 AI Snapshot 时，前端架构不应该被推翻。

它应该通过稳定的：

```text
API
Snapshot
Metadata
Reason Code
Strategy Version
```

继续展示新的策略能力。
