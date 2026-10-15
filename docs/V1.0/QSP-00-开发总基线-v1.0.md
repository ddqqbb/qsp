# QSP-00 开发总基线 v1.0

> Project: Quant Strategy Platform（QSP）  
> Repository: `qsp`  
> Frontend: `unm`  
> Backend: `unx`  
> Java Root Package: `com.qsp`  
> Architecture: Monorepo + Modular Monolith  
> Document Type: Codex Development Specification  
> Status: Baseline

---

# 1. Objective

本文件定义 QSP 项目的统一开发基线。

后续所有 QSP 开发文档、Codex 实现任务、代码提交、测试和验收，都必须以本文件作为上位约束。

本文件不描述某一个业务模块的全部实现细节，而是统一规定：

- 项目目录结构；
- 技术栈；
- 模块边界；
- 编码原则；
- 时间与金融精度规则；
- 数据持久化原则；
- 事件与幂等原则；
- Strategy Runtime 核心约束；
- Replayability 要求；
- 测试要求；
- Live Trading 安全基线；
- Codex 执行规则。

如后续模块规格与本文件冲突，除非模块规格明确声明覆盖，否则以本文件为准。

---

# 2. Project Scope

QSP 是一个量化策略研发、验证、模拟、回测、影子运行和实盘执行平台。

第一阶段业务范围：

```text
Exchange: Binance
Market: Spot
Symbol: BTCUSDT
Interval: 15m
Primary Execution Mode: PAPER
```

V1 核心闭环：

```text
Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ Strategy Runtime
→ Strategy Decision
→ Trade Eligibility
→ Paper Execution
→ Order / Fill
→ Position
→ Portfolio / PnL
→ Replay / Backtest
```

当前阶段的目标不是确定最终交易策略，而是建立可以长期承载不同策略的稳定平台能力。

---

# 3. Non-Goals

V1 默认不实现：

```text
Microservices
Spring Cloud
Kafka
Kubernetes
Multi Exchange
Futures
Options
High Frequency Trading
Order Book Strategy
Multi Tenant
Complex RBAC
Distributed Backtest Cluster
Dedicated Python Quant Service
Machine Learning Training Platform
AI Direct Live Trading
AI Automatic Champion Promotion
AI Direct Production Code Mutation
```

Codex 不得因为“未来可能需要”而提前引入以上能力。

除非后续专门规格明确要求，否则保持 Modular Monolith。

---

# 4. Repository Structure

统一仓库：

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

要求：

- `unm`：Vue 前端；
- `unx`：Spring Boot 后端；
- `docker`：Docker Compose 及本地基础设施；
- `docs`：QSP Markdown 开发规范；
- `scripts`：开发、构建、辅助脚本；
- 不建立多个 Git Repository；
- 不把前后端拆成独立仓库。

---

# 5. Backend Technology Baseline

后端统一：

```text
Java 25 LTS
Spring Boot 4.1.1
Spring Modulith 2.1.1
Spring AI 2.0.1
Maven
jOOQ
Flyway
PostgreSQL 18.x
Redis 8.x
JUnit 5
Testcontainers
Spring Boot Actuator
Micrometer
```

Java Root Package：

```text
com.qsp
```

主启动类：

```text
com.qsp.QspApplication
```

不得使用：

```text
com.ai.qsp
```

或其他根包名。

---

# 6. Frontend Technology Baseline

前端统一：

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

- TypeScript strict mode；
- 页面不得直接访问数据库或 Redis；
- 前端只通过 Backend API / SSE 与后端通信；
- 市场图表统一优先使用 Apache ECharts；
- 状态管理优先 Pinia；
- 实时状态推送 V1 优先 SSE。

---

# 7. Backend Module Baseline

一级业务模块：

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
```

技术支持：

```text
infrastructure
common
```

目录示例：

```text
unx/src/main/java/com/qsp/
├── market/
├── account/
├── portfolio/
├── strategy/
├── trading/
├── research/
├── backtest/
├── experiment/
├── shadow/
├── ai/
├── evolution/
├── infrastructure/
└── common/
```

---

# 8. Module Internal Structure

每个业务模块使用：

```text
module/
├── api/
├── application/
├── domain/
└── internal/
```

职责：

## api

只放跨模块公开能力：

```text
Command
Query
DTO
Facade
Public Interface
Published Event
```

## application

负责：

```text
Use Case
Transaction Boundary
Application Orchestration
Precondition Check
```

## domain

负责：

```text
Aggregate
Entity
Value Object
Domain Service
Business Rule
Domain Event
State Transition
```

## internal

负责：

```text
Repository Implementation
Persistence Adapter
Exchange Adapter
Framework Integration
Private Mapper
Private Helper
```

强制规则：

1. 其他模块不得访问另一个模块的 `internal`。
2. 不得跨模块直接访问私有 Repository。
3. 禁止形成循环模块依赖。
4. Domain 层不得依赖 Spring Framework、数据库、Redis 或 Binance SDK。
5. 跨模块优先通过公开 API 或 Application Event。

---

# 9. Core Architectural Rules

所有后续代码必须遵守以下原则。

```text
Indicator != Signal
Signal != Decision
Decision != Execution
Exchange Balance != QSP Position
PostgreSQL = Source of Truth
Redis = Rebuildable Runtime Cache
```

Strategy Runtime 必须是系统核心，而不是 Exchange Adapter。

Live / Paper / Backtest / Shadow / Experiment 必须尽可能复用相同的：

```text
Indicator Engine
Signal Engine
Signal Edge
Strategy Runtime
Trade Eligibility
Position
Portfolio
PnL
Exit Rules
```

禁止为 Backtest 单独复制一套策略逻辑。

---

# 10. Strategy Runtime Baseline

统一输入：

```text
StrategyContext
├── MarketSnapshot
├── IndicatorSnapshot
├── SignalSnapshot
├── PositionContexts
├── PortfolioContext
├── StrategyConfig
├── OptionalAISnapshot
├── TimeContext
└── ExecutionMode
```

统一输出：

```text
StrategyDecision
├── BUY
├── SELL
├── HOLD
├── SKIP
└── NO_ACTION
```

Strategy Runtime 禁止：

- 直接访问 Binance；
- 直接访问数据库；
- 直接访问 Redis；
- 直接调用 AI Provider；
- 直接提交订单；
- 直接读取 `Instant.now()`；
- 依赖 Controller、UI 或 Web Session；
- 在相同输入下产生无控制随机结果。

Strategy Runtime 应尽量保持 deterministic。

---

# 11. Indicator Baseline

具体指标不能成为 Strategy Runtime 的硬编码依赖。

V1 可以提供：

```text
EMA
SMA
RSI
MACD
Volume MA
Volume Ratio
Taker Buy Ratio
ATR
Recent High
Recent Low
Price Change
```

但这些只是默认 Indicator Calculator。

未来新增：

```text
VWAP
ADX
CCI
OBV
Bollinger Bands
Market Structure
Custom Buy Pressure
```

时不得要求重写 Strategy Runtime。

每个 StrategyVersion 必须声明：

```text
IndicatorRequirements
```

Indicator 参数必须配置化、版本化。

---

# 12. Financial Precision

所有金融值统一：

```text
Java: BigDecimal
Database: NUMERIC
```

禁止使用：

```text
double
float
```

进行最终：

- Price；
- Quantity；
- Fee；
- Cost；
- PnL；
- Profit Rate；
- Capital；
- Equity。

涉及除法时必须显式指定：

```text
Scale
RoundingMode
```

不得依赖 JVM 默认行为。

---

# 13. Time Baseline

业务时间统一优先：

```text
Instant
```

数据库使用带时区时间类型。

核心业务代码禁止到处直接调用：

```java
Instant.now()
```

统一通过：

```text
QspClock
```

至少支持：

```text
SystemQspClock
ReplayQspClock
FixedQspClock
```

目标：

- Unit Test 可控；
- Backtest 可重放；
- Replay 可复现。

---

# 14. Database Baseline

PostgreSQL 是系统唯一事实来源。

以下关键事实必须持久化：

```text
MarketKline
Strategy
StrategyVersion
ConfigSnapshot
IndicatorSnapshot
SignalSnapshot
StrategyDecision
Order
Fill
Position
Trade
PortfolioSnapshot
BacktestRun
Experiment
ShadowRun
ResearchRecord
```

Redis 不得作为以上数据的唯一存储。

数据库 Schema 变化统一通过：

```text
Flyway
```

禁止应用启动时自动修改生产 Schema。

jOOQ 代码生成应基于数据库 Schema。

---

# 15. Redis Baseline

Redis 仅用于：

```text
Latest Market Data
Latest Signal
Runtime Cache
Short-Lived Lock
Realtime UI Cache
Temporary State
```

要求：

> Redis 全部数据删除后，关键业务事实仍然可以从 PostgreSQL 恢复。

禁止仅在 Redis 保存：

```text
Position
Order
Fill
StrategyVersion
Decision
Trade
```

---

# 16. Event Baseline

主要事件示例：

```text
KlineClosedEvent
StrategyDecisionCreatedEvent
OrderFilledEvent
PositionSettledEvent
TradeCompletedEvent
```

规则：

1. Event Consumer 必须幂等。
2. Event 重试不得产生重复订单。
3. 关键业务事实应先成功持久化，再触发下游。
4. V1 使用 Spring Modulith / Spring Application Event 即可。
5. 不因为“以后可能分布式”提前引入 Kafka。

---

# 17. Idempotency Baseline

以下能力必须设计稳定幂等键。

## Market Kline

```text
symbol + interval + openTime
```

## Strategy Evaluation

```text
strategyVersionId
+ symbol
+ interval
+ klineOpenTime
+ executionMode
```

## Trading Intent

```text
strategyDecisionId
+ targetPositionId
+ action
```

## Exchange Order

必须生成稳定：

```text
clientOrderId
```

网络重试、事件重放或应用重启不得导致重复真实订单。

---

# 18. Independent Position Baseline

QSP 内部 Position 与交易所资产余额必须区分。

例如 Binance：

```text
BTC Balance = 0.15 BTC
```

QSP 内部可以是：

```text
Position A
Position B
Position C
```

每个 Position 必须独立保存：

```text
Entry Cost
Entry Fee
Quantity
OpenedAt
HighestProfitRate
Exit State
StrategyVersion
```

卖出信号必须允许按 Position 独立评估。

禁止默认：

```text
RED Signal → Sell All BTC
```

---

# 19. Order / Fill Baseline

Order 表示交易请求。

Fill 表示实际成交事实。

最终：

```text
Position
PnL
Fee
```

必须基于 Fill，而不是 Order Request。

一个 Order 必须允许对应多个 Fill。

手续费必须至少保存：

```text
feeAmount
feeAsset
feeQuoteValue
```

因为交易所手续费可能使用：

```text
USDT
BTC
BNB
```

---

# 20. Profit Calculation Baseline

买入总成本：

```text
AcquisitionCost
=
BuyQuoteAmount
+
BuyFeeQuoteValue
```

卖出净收入：

```text
NetSellIncome
=
SellQuoteAmount
-
SellFeeQuoteValue
```

净利润：

```text
NetProfit
=
NetSellIncome
-
AcquisitionCost
```

净利润率：

```text
NetProfitRate
=
NetProfit / AcquisitionCost
```

所有最终值以真实 Fill 为准。

---

# 21. Configuration Baseline

配置必须区分：

## Platform Config

```text
Database
Redis
Endpoint
Logging
```

## Runtime Config

```text
liveTradingEnabled
symbolEnabled
maxPositionCount
defaultOrderAmount
```

## Strategy Config

```text
Indicator Parameters
Signal Weight
Signal Threshold
minProfitRate
Trailing Parameters
```

Strategy Config 在运行时必须形成不可变：

```text
StrategyConfigSnapshot
```

历史交易不得依赖“当前配置值”。

---

# 22. Versioning Baseline

以下对象必须支持版本追踪：

```text
StrategyVersion
StrategyConfigSnapshot
Runtime Code Revision
Market Dataset Revision
Execution Model
Fee Model
AI Snapshot
```

StrategyVersion 不允许原地修改。

修改策略应：

```text
v1
→ clone
→ v2
```

历史记录必须永久引用实际执行时的版本。

---

# 23. Replayability Baseline

所有核心设计必须考虑 Replay。

一次可重放运行至少应能够确定：

```text
StrategyVersion
StrategyConfigSnapshot
Runtime Code Revision
Market Dataset Revision
Market Data Range
Initial Portfolio
Execution Model
Fee Model
Slippage Model
Clock Model
Random Seed
```

目标：

```text
same input
+
same runtime revision
=
same decision sequence
+
same simulated result
```

无法重放的实现必须被视为架构风险。

---

# 24. Backtest Baseline

Backtest 必须复用生产核心。

只允许替换：

```text
Market Data Provider
Clock
Execution Gateway
Portfolio Runtime
```

禁止复制：

```text
Signal Rule
Strategy Rule
Exit Rule
Profit Rule
```

Backtest 必须防止：

```text
Look-Ahead Bias
```

时间 T 的策略只能读取：

```text
<= T
```

的数据。

---

# 25. Live Trading Safety

默认：

```text
LIVE_TRADING_ENABLED=false
```

任何开发、测试和本地环境都不得默认开启 Live Trading。

Live Order 至少要求：

```text
live trading enabled
strategy enabled
symbol enabled
market ready
account ready
reconciliation ready
trade eligible
```

Codex 不得创建绕过 Safety Gate 的真实交易调用。

---

# 26. AI Safety Baseline

AI 可以用于：

```text
Trade Review
Pattern Discovery
Hypothesis
Counterfactual Analysis
Experiment Planning
Candidate Strategy
Strategy Mutation
Research Memory
```

V1 AI 禁止：

```text
Direct Live Order
Direct Champion Activation
Direct Production DB Mutation
Direct Production Code Mutation
```

如果未来 AI 输出参与 Strategy Runtime，必须先形成不可变：

```text
AISnapshot
```

Runtime 读取 Snapshot，而不是实时调用 LLM。

---

# 27. Testing Baseline

所有模块开发至少考虑四类测试。

## Unit Test

验证纯业务规则。

## Integration Test

使用：

```text
Testcontainers PostgreSQL
Testcontainers Redis
```

## Architecture Test

验证模块依赖和包边界。

## Replay / Determinism Test

固定输入运行两次，结果必须一致。

涉及 Binance Adapter 时，优先使用：

```text
Recorded Fixture
Mock Server
```

不得让普通测试依赖实时 Binance 服务。

---

# 28. Logging Baseline

禁止依赖日志作为唯一业务事实。

日志用于运维和问题定位。

建议所有关键链路携带：

```text
correlationId
strategyVersionId
evaluationKey
decisionId
positionId
orderId
```

禁止日志输出：

```text
API Secret
Private Key
Full Credential
Sensitive Token
```

---

# 29. Observability Baseline

后端必须接入：

```text
Spring Boot Actuator
Micrometer
```

各模块后续规格会定义详细指标。

至少保留：

```text
health
readiness
liveness
```

的实现空间。

---

# 30. Error Handling Baseline

错误必须区分：

```text
Domain Error
Validation Error
Infrastructure Error
Exchange Error
Temporary Error
Permanent Error
```

禁止：

```text
catch Exception
→ ignore
```

禁止因为单条行情或单笔订单异常导致整个 Runtime 静默失效。

需要重试的错误与不能重试的错误必须明确区分。

---

# 31. API Baseline

Backend API 使用 REST。

语义上区分：

```text
Command
Query
```

但 V1 不引入复杂 CQRS 基础设施。

禁止 Controller 直接：

- 写 Repository；
- 编写核心业务规则；
- 直接操作 Binance Adapter。

Controller 只能调用 Application Service / Public Facade。

---

# 32. Frontend Baseline

前端不得重复实现核心交易规则。

例如以下规则只能由后端决定：

```text
Profit Eligible
Trade Eligible
Signal Edge
PnL
Position State
```

前端仅负责：

```text
Display
User Command
Configuration Editing
Research Visualization
```

不能依赖前端校验保障交易安全。

---

# 33. Coding Rules

Codex 实现时必须：

1. 优先可读性，不追求炫技。
2. 不提前设计未要求的通用框架。
3. 不创建无意义的 Wrapper / Manager / Utils。
4. Domain 类型优先使用明确 Value Object。
5. 不把所有字段都塞进 `Map<String, Object>`。
6. 对真正可扩展的数据，如 Indicator Parameters / Evidence，可使用结构化 JSON。
7. Public API 必须稳定、最小化。
8. Internal Implementation 可以迭代。
9. 命名使用清晰英文。
10. 注释解释“为什么”，而不是重复代码“做了什么”。

---

# 34. Codex Implementation Rules

Codex 读取后续规格文件后，应严格按以下顺序工作：

```text
1. Read current specification
2. Read referenced prerequisite specifications
3. Inspect existing project structure
4. Reuse existing abstractions
5. Implement only in-scope capability
6. Add/update migration if required
7. Add unit tests
8. Add integration tests when persistence/infrastructure involved
9. Run build and tests
10. Report changed files and unresolved issues
```

不得：

- 因个人偏好重构无关模块；
- 删除已有正确能力；
- 修改项目核心命名；
- 擅自升级依赖版本；
- 擅自更换技术栈；
- 实现文档明确列入 Non-Goals 的功能。

---

# 35. Definition of Done

一个开发规格只有同时满足以下条件才算完成：

```text
Code compiles
Relevant tests pass
Database migration works
No known module boundary violation
No duplicate business logic
No financial double/float misuse
No uncontrolled system clock usage
No secret committed
Acceptance criteria satisfied
```

如果部分要求暂时无法完成，Codex 必须明确指出：

```text
TODO
Blocker
Reason
Affected Acceptance Criteria
```

不得假装已完成。

---

# 36. Project-Level Acceptance Criteria

开发总基线验收条件：

- Repository 结构符合本文件。
- Backend 根包为 `com.qsp`。
- 使用 Modular Monolith，不提前拆微服务。
- PostgreSQL 是 Source of Truth。
- Redis 仅存可重建数据。
- 金融计算使用 BigDecimal。
- 业务时间可通过 QspClock 控制。
- Strategy Runtime 不直接访问外部基础设施。
- Indicator、Signal、Decision、Execution 明确分层。
- StrategyVersion 和 StrategyConfig 支持历史还原。
- 关键事件和执行链路具备幂等设计。
- Position 与 Exchange Balance 明确区分。
- Backtest 复用相同核心策略逻辑。
- Live Trading 默认关闭。
- AI 不拥有直接实盘交易权限。
- 每个后续开发任务都可以通过测试和 Acceptance Criteria 验收。

---

# 37. Final Constraint

后续所有 QSP 开发应优先回答一个问题：

> 这个实现是否让 QSP 更容易在未来更换策略，同时保持交易事实可审计、历史运行可重放、Paper/Backtest/Live 行为一致？

如果答案是否定的，就不应该为了短期方便破坏当前边界。

QSP 当前阶段最重要的目标不是尽快写出某个具体 BTC 策略，而是先建立一个能长期承载策略研究、实验、验证和安全执行的平台核心。
