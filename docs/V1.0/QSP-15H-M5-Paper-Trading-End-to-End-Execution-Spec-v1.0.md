# QSP-15H M5 Paper Trading End-to-End Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M5 — Paper Trading End-to-End`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Primary Modules**: `trading`, `portfolio`, `strategy`, `market`  
> **Java Root Package**: `com.qsp`  
> **Primary Goal**: 第一次打通完整、可重复、可审计的 Paper Trading 端到端交易链，在不产生任何真实 Exchange side effect 的前提下复用 M2/M3/M4 正式 Market、Strategy、Trading、Order、Fill、Position、Portfolio 与 PnL 核心  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05E-Paper-Execution-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md`
> - `QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md`
> - `QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md`
> **Entry Condition**: M4 已 `ACCEPTED`；M2 Closed Kline、M3 deterministic Strategy、M4 Portfolio/Trading Core 均可独立工作  
> **Hard Safety Condition**: `LIVE_TRADING_ENABLED=false` 必须保持。M5 任何实现不得调用 Binance private trading API、不得加载 Live trading credential、不得创建真实 Exchange Order。  
> **Important**: M5 的主要任务不是“写一个 Paper 版交易系统”，而是建立 `ExecutionGateway` abstraction 并用 `PaperExecutionGateway` 把现有正式链打通。Paper 只替换执行环境，不复制 Strategy / Trading / Portfolio 业务规则。

---

# 1. Objective

M5 第一次完成：

```text
Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Capital Reservation
→ Position PENDING_ENTRY/PENDING_EXIT
→ ExecutionRequest
→ Order
→ PaperExecutionGateway
→ simulated Fill
→ Position
→ Portfolio
→ PnL
→ TradeRecord
```

但必须保持：

```text
no real exchange side effect
```

M5 结束时，系统要能运行一个实时或确定性驱动的 Paper Session，并证明：

```text
真实公开行情
+
正式 Strategy Runtime
+
虚拟执行
+
正式金融核心
=
完整可审计 Paper 交易链
```

---

# 2. Fundamental Principle

必须成立：

```text
Paper Strategy Logic
=
Live Strategy Logic
```

并且：

```text
Paper TradingIntent
=
Live TradingIntent domain
```

```text
Paper TradeEligibility
=
Live TradeEligibility core contract
```

```text
Paper Order / Fill Domain
=
Live Order / Fill Domain
```

```text
Paper Position / Portfolio / PnL
=
Live Position / Portfolio / PnL semantics
```

Paper 与未来 Live 的差异应该集中在：

```text
ExecutionGateway implementation
execution model
fee simulation
slippage simulation
fill policy
account backing / session isolation
```

而不是：

```text
PaperStrategyService
PaperPortfolioModel
PaperPnLCalculator
PaperOrderEntity
```

---

# 3. Critical Separations

必须永久成立：

```text
PaperExecutionGateway
≠ PaperStrategyRuntime

PaperExecutionModel
≠ StrategyConfigSnapshot

PaperSession
≠ BacktestRun

Paper Portfolio
≠ Live Portfolio

Paper Position
≠ Live Position

Paper Signal State
≠ Live Signal State

Paper Order
= standard Order with PAPER execution provenance

Paper Fill
= standard Fill with PAPER_SIMULATOR source

Simulated Fee
≠ Exchange Actual Fee

Reference Price
≠ Whatever Price Exists When Async Code Runs

Execution Time
≠ Processing Wall Clock Automatically

FULL_FILL
≠ Domain Does Not Support Partial Fill

Session STOPPED
≠ Force Close

Session STOPPED
≠ Delete Portfolio

Paper Determinism
≠ Unrealistic Claim of Market Accuracy

No Look-Ahead
≠ “Use Latest Available Price Later”

Eligibility Rejection
≠ Gateway Rejection

Exchange Rule Normalization
≠ Paper Gateway Custom Precision Logic

Paper Execution Success
≠ Future Profitability

Paper Session Result
≠ Backtest Result

M5 ACCEPTED
≠ Live Trading Ready
```

---

# 4. Scope

M5 实现：

```text
ExecutionGateway
ExecutionResult
ExecutionObservation / normalized execution feedback contracts if needed

PaperExecutionGateway
PaperExecutionModel
PaperExecutionModelSnapshot
PaperExecutionModelValidator
PaperMarketReference
Paper reference price policy
Paper fee model
Paper slippage model
Paper fill policy
Paper quantity/budget policy

PaperSession
PaperSession lifecycle
Paper Session StrategyVersion binding
Paper Session ConfigSnapshot binding
Paper Session Portfolio binding
Paper Session ExecutionModelSnapshot binding
Paper runScope integration with Signal state

Paper E2E orchestration
Order CREATED → Paper execute
simulated order lifecycle
simulated Fill generation
standard Fill application
standard Position/Portfolio/PnL settlement

Paper isolation
Paper/Live isolation
Session-to-session isolation

Paper restart/idempotency
Paper recovery of CREATED/SUBMITTING local orders
Paper observability
read/query APIs
integration tests
end-to-end scenario fixtures
```

---

# 5. Non-Goals

M5 明确不实现：

```text
Binance private REST
Binance order submit
Binance cancel
Binance user data stream
API signing
real Exchange Account
real Exchange Balance
real Symbol metadata fetch if not already available
real UNKNOWN network recovery
real Order reconciliation
Kill Switch
LiveTradingControl activation
Live Risk Policy
advanced partial fill simulator
order book simulator
latency model
market impact model
queue position
spread model
probabilistic fill
historical Backtest runner
Walk-Forward
Shadow runtime
AI
```

---

# 6. M5 Exit Boundary

M5 结束必须能够：

```text
deterministic Paper E2E demo
```

但必须明确：

```text
Paper E2E PASS
≠ Live Exchange readiness
```

下一阶段 M6 才进入：

```text
Historical Replay / Backtest
```

---

# 7. M5 Work Units

正式拆成：

```text
M5-W01 ExecutionGateway Abstraction
M5-W02 Paper Execution Model & Immutable Snapshot
M5-W03 Paper Session & Isolation
M5-W04 Paper Price / Fee / Slippage / Quantity Model
M5-W05 PaperExecutionGateway
M5-W06 Paper Order / Fill Application Integration
M5-W07 End-to-End Paper Orchestration
M5-W08 Recovery / Restart / Idempotency
M5-W09 Observability / Query / Demo Harness
M5-W10 Full Paper E2E Acceptance Scenarios
M5-EXIT-B01 Milestone Exit Review
```

---

# 8. Recommended Batch Plan

```text
M5-W01-B01 ExecutionGateway / ExecutionResult
M5-W01-B02 Gateway Routing / Mode Guard

M5-W02-B01 PaperExecutionModel
M5-W02-B02 Immutable ExecutionModelSnapshot / Hash / Persistence

M5-W03-B01 PaperSession Domain
M5-W03-B02 Session Persistence / runScope / Isolation

M5-W04-B01 MarketReference / Price Policy / Slippage
M5-W04-B02 Fee / Budget / Quantity / Exchange Rules

M5-W05-B01 PaperExecutionGateway Core
M5-W05-B02 Deterministic Fill Identity / Result

M5-W06-B01 Order Lifecycle Integration
M5-W06-B02 Standard Fill Application / Settlement

M5-W07-B01 Closed Kline → Paper Order E2E
M5-W07-B02 Profit Exit / Multi-Position E2E

M5-W08-B01 Restart Recovery
M5-W08-B02 Idempotent Re-execute / Crash Points

M5-W09-B01 Query / Metrics / Logs
M5-W09-B02 Deterministic Demo Fixture

M5-W10-B01 Safety / Isolation Acceptance
M5-W10-B02 Economic / Exit Acceptance

M5-EXIT-B01
```

---

# 9. Risk Classification

```text
W01 = R2
W02 = R3
W03 = R3
W04 = R3
W05 = R3
W06 = R3
W07 = R3
W08 = R3
W09 = R2
W10 = R3
EXIT = R2
```

最关键风险：

```text
Paper accidentally mutates Live state
Paper price look-ahead
Paper config drift mid-session
BUY budget + fee overspend
duplicate execute creates duplicate Fill
session state leaks into another runScope
restart creates second economic effect
Paper gateway duplicates Trading/Portfolio logic
```

---

# 10. ExecutionGateway Ownership

`ExecutionGateway` 放在：

```text
trading.api
```

或：

```text
trading.application port
```

取决于现有 module boundary。

关键是：

```text
Paper / Backtest / Shadow / Live
```

未来都实现同一 contract。

---

# 11. Recommended Interface

概念：

```java
public interface ExecutionGateway {

    ExecutionResult execute(
        ExecutionRequest request,
        ExecutionContext context
    );
}
```

若 05E 已确定单参数签名：

```java
ExecutionResult execute(ExecutionRequest request);
```

也可。

但 Paper 需要的：

```text
ExecutionModelSnapshot
MarketReference
PaperSession
```

必须通过：

```text
ExecutionRequest immutable snapshot
or explicit ExecutionContext
```

传入。

不得让Gateway运行时全局读取：

```text
latest mutable config
latest market price
current strategy
```

---

# 12. ExecutionGateway Must Not Own

禁止：

```text
Strategy evaluation
Signal calculation
profit decision
capital reservation
Position lifecycle policy
PnL formula
```

它只负责：

```text
execute already-admitted ExecutionRequest
→ normalized execution result/facts
```

---

# 13. ExecutionResult

至少能表示：

```text
ACCEPTED
REJECTED
UNKNOWN
FAILED
```

Paper V1正常主要：

```text
ACCEPTED/FILLED
```

但 contract必须为未来Live保留。

---

# 14. ExecutionResult Is Not Order Aggregate

Gateway返回的是：

```text
external/simulator execution observation
```

Order lifecycle仍由 Trading application管理。

---

# 15. Mode Routing

需要：

```text
ExecutionGatewayRouter
```

或等价。

映射：

```text
PAPER → PaperExecutionGateway
```

未来：

```text
BACKTEST → BacktestExecutionSimulator
SHADOW → ShadowExecutionGateway
LIVE → BinanceLiveExecutionGateway
```

M5只注册：

```text
PAPER
```

---

# 16. No LIVE Gateway Fallback

如果：

```text
ExecutionMode.LIVE
```

而Live gateway不存在：

必须：

```text
reject / unsupported
```

绝不能：

```text
fallback to Paper
```

---

# 17. Paper Gateway Mode Guard

PaperExecutionGateway只接受：

```text
ExecutionMode.PAPER
```

其他：

```text
LIVE
BACKTEST
SHADOW
EXPERIMENT
```

必须失败。

---

# 18. Hard Live Safety

M5必须确保：

```text
LIVE_TRADING_ENABLED=false
```

而且：

```text
no Bean
no profile
no fallback
```

能偷偷创建真实order。

---

# 19. Private Binance Dependency Ban

M5 Paper packages不得依赖：

```text
Binance trading REST client
request signer
API key provider
user-data stream
live credential
```

---

# 20. Architecture Test

至少禁止：

```text
paper..
→ trading.internal.binance.live..
paper..
→ account.internal.binance..
paper..
→ secrets..
```

如实际package不同，按项目结构adapt。

---

# 21. M5-W02-B01 — PaperExecutionModel

## Goal

把模拟假设显式版本化。

---

# 22. Model

至少：

```text
PaperExecutionModel
├── modelVersion
├── marketOrderFillPolicy
├── feeModel
├── slippageModel
├── partialFillPolicy
├── quantityPolicy
├── referencePricePolicy
├── enforceExchangeRules
└── deterministicSeed nullable
```

---

# 23. Model Version

V1推荐：

```text
paper-v1
```

必须作为：

```text
semantic model version
```

不是build revision。

---

# 24. V1 Fill Policy

正式：

```text
FULL_FILL
```

含义：

```text
admitted normal Paper MARKET order
→ one simulated Fill
→ full normalized executable quantity
```

---

# 25. FULL_FILL Does Not Rewrite Core Domain

标准Order仍支持：

```text
PARTIALLY_FILLED
```

M4模型不删。

只是Paper V1 simulator配置：

```text
FULL_FILL
```

---

# 26. Future Fill Policies

未来：

```text
FIXED_RATIO
VOLUME_CONSTRAINED
PROBABILISTIC
ORDER_BOOK_SIMULATED
```

必须：

```text
new modelVersion/config snapshot
```

不得改变历史 `paper-v1`。

---

# 27. Fee Model

V1至少：

```text
FixedQuoteFeeRateModel
```

参数：

```text
feeRate
```

---

# 28. Fee Rate

示例：

```text
0.001 = 0.1%
```

完全配置化。

不得硬编码。

---

# 29. Slippage Model

V1：

```text
FixedRateSlippageModel
```

参数：

```text
slippageRate >= 0
```

---

# 30. Reference Price Policy

V1固定：

```text
CLOSED_KLINE_CLOSE
```

---

# 31. Quantity Policy

必须明确：

```text
BUY_TOTAL_QUOTE_BUDGET
SELL_REMAINING_POSITION_QUANTITY
```

或等价 typed policy。

---

# 32. Randomness

V1：

```text
no uncontrolled randomness
```

`deterministicSeed`：

```text
nullable
```

且V1 FULL_FILL固定模型不需要随机。

---

# 33. Future Randomness

未来有概率模型：

必须：

```text
explicit seed
+ snapshot
```

同seed+input可重现。

---

# 34. M5-W02-B02 — ExecutionModelSnapshot

## Goal

运行中的 PaperSession 不受配置热改影响。

---

# 35. Immutable Snapshot

至少：

```text
executionModelSnapshotId
modelVersion
feeRate
feeAssetPolicy
slippageRate
fillPolicy
referencePricePolicy
quantityPolicy
enforceExchangeRules
rulesRevision nullable
randomSeed nullable
configHash
createdAt
```

---

# 36. Config Hash

对完全 resolved config：

```text
canonical serialization
→ SHA-256 configHash
```

---

# 37. Snapshot Immutability

Session开始后：

```text
feeRate
slippageRate
fillPolicy
reference policy
```

不得修改。

---

# 38. Config Change

新配置：

```text
→ new ExecutionModelSnapshot
→ new PaperSession
```

V1不支持session中途热切换。

---

# 39. Persistence

建议表：

```text
paper_execution_model_snapshot
```

至少：

```text
id UUID PK
model_version VARCHAR NOT NULL
fee_rate NUMERIC NOT NULL
fee_asset_policy VARCHAR NOT NULL
slippage_rate NUMERIC NOT NULL
fill_policy VARCHAR NOT NULL
reference_price_policy VARCHAR NOT NULL
quantity_policy VARCHAR NOT NULL
enforce_exchange_rules BOOLEAN NOT NULL
rules_revision VARCHAR NULL
random_seed BIGINT NULL
config_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

字段精度按Financial Math基线。

---

# 40. Snapshot Validation

至少：

```text
modelVersion not blank
feeRate >= 0
feeRate < configured safety max
slippageRate >= 0
slippageRate < configured safety max
FULL_FILL known
CLOSED_KLINE_CLOSE known
quantity policy known
random seed constraints
```

---

# 41. Invalid Config

创建Snapshot时失败。

不得运行时自动：

```text
negative rate → clamp to 0
```

---

# 42. M5-W03-B01 — PaperSession

## Goal

建立 realtime virtual trading run boundary。

---

# 43. PaperSession ≠ BacktestRun

PaperSession：

```text
realtime / current market virtual trading
```

BacktestRun：

```text
historical replay
```

---

# 44. PaperSession Model

至少：

```text
paperSessionId
portfolioId
strategyId
strategyVersionId
strategyConfigSnapshotId
executionModelSnapshotId
status
createdAt
startedAt
stoppedAt nullable
failedAt nullable
failureReasonCode nullable
revision
```

---

# 45. Session Status

V1：

```text
CREATED
RUNNING
STOPPED
FAILED
```

---

# 46. CREATED

配置/资源已绑定，但不处理fresh trading。

---

# 47. RUNNING

可：

```text
consume eligible Closed Kline
→ PAPER Strategy evaluation
→ Paper execution
```

---

# 48. STOPPED

禁止：

```text
new Paper entry
```

已有Open Position：

```text
preserved
```

---

# 49. Stop Does Not Force Close

绝对禁止：

```text
STOPPED
→ auto SELL every open position
```

---

# 50. Resume

V1不支持。

重新开始：

```text
new PaperSession
```

---

# 51. FAILED

表示session运行不可继续。

已有facts：

```text
preserved
```

不得删除。

---

# 52. Session Start Validation

至少：

```text
StrategyVersion resolvable
StrategyVersion frozen/executable for Paper
ConfigSnapshot resolvable
Indicator calculators available
Signal definition valid
Portfolio exists
Portfolio executionMode=PAPER / session-owned
ExecutionModelSnapshot valid
Market symbol/interval configured
runScope available
```

---

# 53. Session Start Does Not Create BUY

RUNNING：

```text
no automatic evaluation of “current GREEN”
```

Fresh Closed Kline才推进。

First signal observation仍：

```text
edge NONE
```

---

# 54. M5-W03-B02 — Isolation

每个 PaperSession 必须隔离：

```text
Portfolio
Capital
Position
TradingIntent
Order
Fill
PnL
Signal state
runScope
ExecutionModelSnapshot
```

---

# 55. runScope

M3 scope正式使用：

```text
executionMode = PAPER
runScope = paperSessionId
```

---

# 56. Signal State Isolation

Session A：

```text
previous = GREEN
```

Session B首次 GREEN：

```text
baseline
edge NONE
```

不得继承A。

---

# 57. Portfolio Isolation

A：

```text
20,000
```

B：

```text
20,000
```

A买入：

```text
B unchanged
```

---

# 58. Position Isolation

Position必须可追溯：

```text
paperSessionId
```

直接字段或通过portfolio/run lineage。

---

# 59. Order/Fill Isolation

同样必须能定位session。

---

# 60. Live Isolation

Paper任何行为不得：

```text
mutate LIVE portfolio
mutate LIVE position
mutate LIVE signal state
mutate LIVE order
```

---

# 61. Live Portfolio Detection

如果 ExecutionRequest 属于非Paper portfolio/session：

Paper gateway必须拒绝。

---

# 62. Session Persistence

建议：

```text
paper_session
```

unique/invariant：

```text
paperSessionId → exact portfolio/version/config/executionModel
```

---

# 63. Session Binding Immutable

RUNNING后不能：

```text
switch StrategyVersion
switch ConfigSnapshot
switch Portfolio
switch ExecutionModelSnapshot
```

---

# 64. M5-W04-B01 — Market Reference

## Goal

Paper Fill使用确定、可审计、无未来数据的价格。

---

# 65. MarketReference

至少：

```text
symbol
referencePrice
referenceTime
referenceType
marketDataRevision
sourceKlineOpenTime
sourceKlineCloseTime
```

---

# 66. Reference Type

V1：

```text
CLOSED_KLINE_CLOSE
```

---

# 67. Reference Source

必须来自：

```text
the exact triggering CLOSED Kline / evaluation source Kline
```

而不是执行线程当下：

```text
latest closed
```

---

# 68. Why

如果Decision由Kline N产生：

不能因为queue延迟后已经有Kline N+1，就用N+1价格成交。

否则：

```text
same Decision
→ different fill
```

破坏确定性。

---

# 69. No Look-Ahead

如果：

```text
12:45 Kline closed
```

触发Order：

绝不能使用：

```text
13:00 candle
```

的：

```text
open/high/low/close
```

---

# 70. Reference Snapshot Binding

最佳：

```text
ExecutionRequest
```

在Admission时保存/绑定：

```text
MarketReference
```

或稳定referenceId。

Gateway不再查：

```text
latest price
```

---

# 71. Invalid Reference

拒绝：

```text
missing
symbol mismatch
price <= 0
reference after evaluation asOf
reference type unsupported
```

---

# 72. Paper ExecutedAt

V1必须固定policy。

推荐：

```text
executedAt = MarketReference.referenceTime
```

或：

```text
executionContext simulated time
```

但不得：

```text
Instant.now()
```

作为业务成交时间。

若05E现有实现选择QspClock processing time，必须在docs明确区分。

M6 replay compatibility优先推荐：

```text
market/event time
```

---

# 73. Processing Time

Order/Fill：

```text
createdAt/receivedAt
```

来自：

```text
QspClock
```

---

# 74. M5-W04-B01 — Slippage

BUY：

```text
fillPrice
=
referencePrice × (1 + slippageRate)
```

SELL：

```text
fillPrice
=
referencePrice × (1 - slippageRate)
```

---

# 75. Zero Slippage

合法。

---

# 76. Negative Slippage

V1：

```text
invalid config
```

不用于“price improvement”。

未来另加模型。

---

# 77. Fill Price Validation

必须：

```text
fillPrice > 0
```

---

# 78. Precision

slippage计算：

```text
BigDecimal
```

---

# 79. Tick Size

Paper Gateway不重新实现tickSize逻辑。

应使用：

```text
Trading normalization / SymbolTradingRules
```

---

# 80. Reference Price vs Normalized Limit Price

Market order主要用Reference。

Limit future semantics不在V1完整实现。

---

# 81. M5-W04-B02 — Fee Model

V1：

```text
feeQuoteValue
=
fillQuoteAmount × feeRate
```

---

# 82. Fee Asset

默认：

```text
portfolio accounting/quote currency
```

---

# 83. Fill Fee Fields

标准Fill：

```text
feeAmount = feeQuoteValue
feeAsset = quote currency
feeQuoteValue = same
fee source = PAPER_SIMULATOR
fee valuation = DIRECT
```

---

# 84. Simulated Evidence

必须可追踪：

```text
simulated = true
feeRate
modelVersion
executionModelSnapshotId
```

---

# 85. Actual vs Simulated

UI/API必须可知道：

```text
PAPER simulated fee
```

绝不能显示成：

```text
Exchange actual fee
```

---

# 86. BUY Budget Policy

正式采用05E推荐：

```text
requestedQuoteAmount
=
total quote budget including simulated fee
```

---

# 87. Trade Quote Budget

因此：

```text
tradeQuoteBudget
=
totalBudget / (1 + feeRate)
```

---

# 88. BUY Quantity

先：

```text
rawQuantity
=
tradeQuoteBudget / fillPrice
```

然后：

```text
normalize with SymbolTradingRules
```

---

# 89. Post-Normalization Budget Check

必须再次验证：

```text
fillQuoteAmount + feeQuoteValue
<= reservation
```

---

# 90. No Overspend

任何rounding都不能让：

```text
actual simulated acquisition cost
>
CapitalReservation
```

---

# 91. Unused Reservation

正常：

```text
reservation - actual acquisition cost
```

释放回：

```text
availableCapital
```

---

# 92. If Normalized Quantity Becomes Zero

返回：

```text
INSUFFICIENT_ORDER_AMOUNT / PAPER fill failure
```

具体应尽量在Eligibility提前拒绝。

Gateway不应造0 quantity Fill。

---

# 93. SELL Quantity

默认：

```text
normalizedQuantity
=
target Position sellable remaining quantity
```

---

# 94. SELL Fee

从proceeds扣：

```text
NetSellIncome
=
fillQuoteAmount - simulated fee
```

M4 PnL calculator负责。

---

# 95. Exchange Rules

Paper尽量复用：

```text
SymbolTradingRules
```

包括：

```text
stepSize
minQty
minNotional
```

---

# 96. enforceExchangeRules

Snapshot字段：

```text
true/false
```

V1生产式Paper推荐：

```text
true
```

Tests可有false fixture。

---

# 97. Missing Rules

若：

```text
enforceExchangeRules=true
```

但规则不可用：

```text
PAPER_EXCHANGE_RULE_NOT_READY
```

不能猜。

---

# 98. Rule Revision

ExecutionModelSnapshot记录：

```text
rulesRevision
```

或ExecutionRequest保存exact rules snapshot/reference。

---

# 99. Gateway Must Not Duplicate Eligibility

minNotional等基础可在：

```text
TradeEligibility / normalization
```

完成。

Paper Gateway只验证：

```text
normalized request still structurally valid
```

---

# 100. M5-W05-B01 — PaperExecutionGateway

## Goal

把已经admitted的Paper ExecutionRequest转换成标准执行事实。

---

# 101. Input Preconditions

至少：

```text
request.executionMode = PAPER
PaperSession RUNNING or allowed exit-processing state
ExecutionModelSnapshot exists
MarketReference exists
Order exists/durable
request structurally valid
```

---

# 102. Existing Order

M4已建立：

```text
ExecutionRequest
→ Order CREATED
```

PaperGateway不得创建第二个逻辑Order。

---

# 103. Normal Happy Path

```text
Order CREATED
→ SUBMITTING
→ SUBMITTED
→ simulated Fill
→ FILLED
```

可以在一个短Application流程快速完成。

但每个状态仍遵M4 State Machine。

---

# 104. No Network

PaperGateway：

```text
zero external network side effect
```

---

# 105. No Strategy Logic

禁止：

```text
calculate indicator
calculate signal
check profit target
decide whether BUY/SELL
```

---

# 106. No Eligibility Duplication

禁止重写：

```text
NO_CAPITAL
POSITION_LIMIT
MarketReadiness
```

完整规则。

---

# 107. No PnL Logic

Gateway只生成：

```text
Fill + Fee facts
```

不直接计算Portfolio PnL。

---

# 108. Fill Generation

FULL_FILL：

```text
one standard Fill
```

---

# 109. Fill Source

固定：

```text
PAPER_SIMULATOR
```

---

# 110. Exchange Order ID

Paper不得伪造真实Exchange ID。

优先：

```text
exchangeOrderId = null
paperExecutionReference = ...
```

若现有schema必须非空：

必须有明确 namespace：

```text
PAPER-...
```

并且类型/显示明确非Exchange。

---

# 111. Exchange Trade ID

同理可null。

---

# 112. QSP Order/Fill IDs

可UUID。

逻辑幂等不能靠随机UUID。

---

# 113. Simulated Fill Key

建议：

```text
ExecutionRequest logical key
+ Order logical identity
+ fillSequence
+ modelVersion
```

V1：

```text
fillSequence = 1
```

---

# 114. Stable Business Identity

同一个Request重复execute：

```text
same logical Fill key
```

---

# 115. Result Determinism

给定：

```text
ExecutionRequest
MarketReference
ExecutionModelSnapshot
SymbolTradingRules
```

应得到相同：

```text
fillPrice
fillQuantity
quoteAmount
feeQuoteValue
fill business key
```

---

# 116. QspClock

只用于：

```text
processing timestamps
```

不影响模拟经济结果。

---

# 117. M5-W05-B02 — Execution Failure Model

V1可以支持测试用故障：

```text
PAPER_REJECT
PAPER_FAIL_BEFORE_FILL
```

但这些只能：

```text
test fixture / explicit test policy
```

不能成为生产随机默认。

---

# 118. No Random Failure

---

# 119. Rejection

明确拒绝：

```text
Order REJECTED
```

并走M4 reservation compensation。

---

# 120. Failure Before Side Effect

Paper无真实外部side effect，因此本地明确failure可：

```text
FAILED
```

但仍需按Order语义。

---

# 121. UNKNOWN In Paper

正常V1 Paper理论上不需要UNKNOWN，因为无网络不确定性。

但M4 UNKNOWN能力不删除。

故障测试可验证核心语义，但PaperGateway默认不制造UNKNOWN。

---

# 122. M5-W06-B01 — Order Lifecycle Integration

Execution orchestrator负责：

```text
load Order
→ mark SUBMITTING
→ invoke PaperGateway
→ apply normalized result
→ persist status
```

---

# 123. Transaction Boundary

禁止：

```text
DB transaction
→ hold while arbitrary external gateway
```

Paper无network，但架构要和Live一致。

推荐：

```text
Tx 1: mark durable SUBMITTING
commit

gateway.execute()

Tx 2: apply result/fill
commit
```

---

# 124. Why Keep This Pattern

这样未来Live只替换Gateway，不需要重写orchestration。

---

# 125. Paper Crash Window

会产生：

```text
Order SUBMITTING
```

但Gateway结果未apply。

M5必须可恢复。

---

# 126. M5-W06-B02 — Standard Fill Application

Paper Fill必须进入M4：

```text
standard Fill application path
```

绝不能：

```text
PaperExecutionGateway
→ Position.add(...)
→ Portfolio.adjust(...)
```

---

# 127. Correct Chain

```text
PaperGateway
→ FillObservation
→ Trading Fill persistence
→ portfolio.api fill application
→ Position
→ Portfolio
→ PnL
```

---

# 128. Entry Fill

走标准：

```text
reservation consume
Position OPEN
acquisitionCost
```

---

# 129. Exit Fill

走标准：

```text
remaining quantity
cost release
available credit
realized PnL
TradeRecord
```

---

# 130. Fee

标准M4 fee model处理。

---

# 131. No Paper PnL Calculator

绝对禁止。

---

# 132. No Paper Position Class

---

# 133. No Paper Order Table

标准：

```text
order_record
fill_record
```

用executionMode/source区分。

---

# 134. M5-W07-B01 — Full E2E Entry Chain

## Goal

从Closed Kline真正打到Open Paper Position。

---

# 135. Entry Chain

```text
Market KlineClosedEvent
→ StrategyEvaluation
→ Indicator
→ Signal
→ BUY_TRIGGER
→ StrategyDecision.BUY
→ TradingIntent.OPEN_POSITION
→ TradeEligibility
→ Capital Reservation
→ PENDING_ENTRY Position
→ ExecutionRequest
→ Order CREATED
→ PaperExecutionGateway
→ Order SUBMITTED
→ Paper Fill
→ Fill Application
→ Position OPEN
→ Portfolio updated
```

---

# 136. Formal First Observation

必须测试：

```text
first GREEN
→ no edge
→ no BUY
```

---

# 137. Trigger

下一次符合：

```text
RED/NEUTRAL → GREEN
```

才有BUY_TRIGGER。

---

# 138. NO_CAPITAL

当Portfolio无可用资金：

```text
StrategyDecision can still be BUY
→ TradingIntent
→ Eligibility REJECTED NO_AVAILABLE_CAPITAL
→ no Order
```

Paper Strategy仍继续运行。

---

# 139. Position Limit

同理。

---

# 140. Multiple Independent Positions

如果多个独立BUY Trigger在不同时点通过：

每个：

```text
new PositionId
```

不能合并。

---

# 141. M5-W07-B02 — Exit / Profit E2E

必须覆盖：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

---

# 142. FIXED_PROFIT E2E

```text
Position valuation
→ profit threshold reached
→ StrategyDecision SELL
→ CLOSE_POSITION
→ Paper SELL
→ Fill
→ Position CLOSED
→ realized PnL
```

---

# 143. SIGNAL_AND_PROFIT E2E

必须严格：

```text
SELL_CANDIDATE
AND
profit eligible
```

才卖。

---

# 144. Profit But No Sell Edge

```text
HOLD
```

---

# 145. Sell Edge But Not Profitable

```text
HOLD / DEEP_HOLD
```

按Strategy定义。

---

# 146. Trailing E2E

测试：

```text
activation
peak update
drawdown
SELL
settlement
```

---

# 147. Independent Exit E2E

同一个SELL edge：

```text
Position A eligible → close
Position B not eligible → hold
Position C deep hold → preserve
```

---

# 148. No Sell All

必须架构/测试证明：

```text
one SELL Decision
→ one targetPositionId
```

---

# 149. M5-W08-B01 — Restart Recovery

## Goal

应用崩溃后不产生重复Paper经济事实。

---

# 150. Crash Point A

```text
Reservation committed
Position PENDING_ENTRY
Order CREATED
crash
```

重启：

```text
same ExecutionRequest
same Order
execute once
```

---

# 151. Crash Point B

```text
Order SUBMITTING committed
crash before gateway
```

Paper可以安全通过：

```text
same request
same order
```

重新执行，因为Paper idempotency是本地确定性的。

---

# 152. Crash Point C

```text
Gateway result computed
crash before Fill persistence
```

重启：

```text
recompute same deterministic Fill key
persist once
```

---

# 153. Crash Point D

```text
Fill persisted/applied
crash before caller response
```

重启/retry：

```text
duplicate Fill key
→ no second economic effect
```

---

# 154. Paper Idempotent Execute

同ExecutionRequest：

```text
N calls
→ one logical Order
→ one logical Fill set
```

---

# 155. No Double Reservation

Restart不得重新：

```text
reserve capital
```

---

# 156. No Double Position

---

# 157. No Double Settlement

---

# 158. Recovery Candidate Query

Paper recovery可扫描：

```text
Order CREATED
Order SUBMITTING
```

且：

```text
executionMode=PAPER
paperSession RUNNING/appropriate recovery state
```

---

# 159. STOPPED Session Recovery

若session被STOPPED但已有：

```text
in-flight Paper Order
```

需要明确策略。

V1推荐：

```text
complete/reconcile already-admitted in-flight local Paper execution
```

但：

```text
no new OPEN Intent
```

这样避免reservation永久悬挂。

---

# 160. Stop Is Not Cancel-All

---

# 161. M5-W08-B02 — Idempotency Keys

必须明确：

```text
Decision Idempotency
≠ TradingIntent Idempotency
≠ ExecutionRequest Idempotency
≠ Order Idempotency
≠ Fill Idempotency
```

PaperGateway不建立“万能idempotency service”。

---

# 162. Fill Business Key

稳定且可唯一约束。

---

# 163. Session Restart

Session `RUNNING`状态可在应用restart后恢复。

但必须重新确认：

```text
Market readiness
runtime subscriptions
```

再接受fresh Closed Kline。

---

# 164. No Historical Retrigger

restart后历史Kline：

不得重新创建fresh Paper BUY。

依赖M2/M3 recovery semantics。

---

# 165. M5-W09-B01 — Query API

至少：

```text
get/list PaperSession
get PaperSession status
get ExecutionModelSnapshot
get Paper portfolio
list Paper positions
list Paper orders
list Paper fills
list Paper trades
```

尽量复用标准 Portfolio/Trading read APIs，并以：

```text
executionMode=PAPER
paperSessionId
```

过滤。

---

# 166. No Duplicate Paper API Models

不要创建：

```text
PaperOrderDto with different economics
```

标准OrderView即可增加provenance。

---

# 167. Suggested Routes

如14D/API规范未冲突：

```http
GET /api/v1/paper/sessions
GET /api/v1/paper/sessions/{sessionId}
GET /api/v1/paper/sessions/{sessionId}/execution-model
GET /api/v1/paper/sessions/{sessionId}/portfolio
GET /api/v1/paper/sessions/{sessionId}/positions
GET /api/v1/paper/sessions/{sessionId}/orders
GET /api/v1/paper/sessions/{sessionId}/fills
GET /api/v1/paper/sessions/{sessionId}/trades
```

若现有正式API采用 `/trading?...executionMode=PAPER`，服从正式contract。

---

# 168. Session Mutations

如果M5提供：

```text
create/start/stop PaperSession
```

必须 typed command。

---

# 169. Create Session

至少指定：

```text
StrategyVersion
StrategyConfigSnapshot
initial Paper capital
ExecutionModelSnapshot/config
symbol/interval scope
```

---

# 170. Start

进行Start Validation。

---

# 171. Stop

typed：

```text
stopSession
```

不等于delete。

---

# 172. No Resume

---

# 173. Read Side Effects

GET不得：

```text
execute order
start session
recompute trade
fill order
```

---

# 174. M5-W09-B01 — Metrics

至少：

```text
qsp.paper.sessions.running
qsp.paper.orders.executed
qsp.paper.fills.generated
qsp.paper.execution.failures
qsp.paper.execution.recovery
qsp.paper.fill.slippage
qsp.paper.fees
```

---

# 175. Metric Labels

低基数：

```text
side
result
modelVersion
fillPolicy
```

不要：

```text
sessionId
orderId
positionId
```

---

# 176. Structured Logs

至少：

```text
paperSessionId
strategyVersionId
executionModelSnapshotId
executionRequestId
orderId
positionId
symbol
side
referencePrice
fillPrice
slippageRate
feeRate
fillQuantity
feeQuoteValue
modelVersion
correlationId
```

---

# 177. No Secret

Paper logs无credential。

---

# 178. Audit

PaperSession start/stop、execution model creation：

需可审计。

M10正式Actor/RBAC后增强。

---

# 179. M5-W09-B02 — Deterministic Demo Harness

## Goal

提供一个可重复的M5 milestone demo，不依赖人工碰巧等市场信号。

---

# 180. Demo Fixture

使用：

```text
acceptance/test profile
```

固定：

```text
Closed Kline sequence
StrategyVersion fixture
ConfigSnapshot fixture
Paper initial capital
ExecutionModelSnapshot
SymbolTradingRules fixture
QspClock
```

---

# 181. Demo Is Not Production Injection

不得开放生产：

```http
POST /market/kline-fixture
```

---

# 182. Demo Scenario

至少包含：

```text
first GREEN baseline
NEUTRAL/RED → GREEN BUY_TRIGGER
Paper BUY
Position OPEN
price progression
profit / sell edge
Paper SELL
Position CLOSED
realized PnL
```

---

# 183. Demo Repeatability

相同fixture：

```text
same logical Decisions
same Paper fill price
same fill quantity
same fee
same Position economics
same realized PnL
```

可以忽略：

```text
random persistence UUIDs
processing timestamps
```

---

# 184. Economic Hash

可生成：

```text
PaperEconomicResultHash
```

用于比较。

内容：

```text
decisions
fills
fees
trades
ending portfolio
```

canonical serialization。

不是强制持久化。

---

# 185. M5-W10-B01 — Safety / Isolation Acceptance

必须覆盖：

```text
Paper vs Live
Session A vs Session B
Signal scope
Portfolio scope
Order scope
Fill scope
Execution model scope
```

---

# 186. Live Isolation Test

Paper BUY 后：

```text
Live Portfolio unchanged
Live Position unchanged
Live Order unchanged
no private Binance call
```

---

# 187. Session Isolation Test

A买入：

```text
B capital unchanged
B positions unchanged
B signal state unchanged
```

---

# 188. Wrong Mode Test

`LIVE ExecutionRequest`传PaperGateway：

```text
rejected
```

---

# 189. Wrong Session Test

Order属于Session A：

传Session B context：

```text
rejected
```

---

# 190. Stopped Session Test

STOPPED后：

```text
new OPEN admission blocked
```

已有position：

```text
preserved
```

---

# 191. No Force Sell Test

---

# 192. No-Look-Ahead Test

Kline N触发。

给N+1极端价格。

Paper Fill完全不变。

---

# 193. Config Drift Test

Session使用Snapshot A。

全局new config B创建后：

Session A的：

```text
fee/slippage
```

仍不变。

---

# 194. Rule Drift

如果Session绑定rules revision：

改变current rules不能静默改旧request。

具体执行使用：

```text
snapshot/reference captured by request
```

---

# 195. M5-W10-B02 — Economic Acceptance

必须覆盖：

```text
BUY budget
SELL
NO_CAPITAL
independent positions
profit exit
signal+profit
trailing
idempotency
restart
```

---

# 196. BUY Budget Test

示例：

```text
total budget = 2000
feeRate = 0.001
slippage = 0
reference price = 100000
```

必须：

```text
fillQuoteAmount + feeQuoteValue <= 2000
```

并：

```text
unused reservation released
```

---

# 197. BUY Positive Slippage Test

证明：

```text
higher fill price
→ lower normalized quantity if total budget fixed
```

并仍：

```text
cost <= reservation
```

---

# 198. SELL Test

Position：

```text
remainingQuantity = 0.02
```

FULL_FILL：

```text
one SELL Fill
remaining = 0
Position CLOSED
net proceeds credited
```

---

# 199. SELL Slippage Test

positive slippage：

```text
fillPrice < referencePrice
```

---

# 200. Zero Fee Test

合法。

---

# 201. Zero Slippage Test

合法。

---

# 202. NO_CAPITAL E2E

占满资本：

下一BUY：

```text
StrategyDecision BUY remains
Intent REJECTED
Reason NO_AVAILABLE_CAPITAL
no Order
```

已有positions仍处理exit。

---

# 203. 10 Independent Positions

早期fixture可验证：

```text
10 positions
~2000 total budgets
```

但值配置化。

---

# 204. Position Limit

第11个：

```text
POSITION_LIMIT_REACHED
```

若基本M4 config max=10。

---

# 205. Profit Exit

配置：

```text
FIXED_PROFIT
```

达到threshold：

关闭单个targetPosition。

---

# 206. Signal + Profit

三个case：

```text
sell edge + profit → sell
sell edge + no profit → hold
no sell edge + profit → hold
```

---

# 207. Trailing

完整：

```text
open
→ activation
→ peak
→ drawdown
→ sell
```

---

# 208. Deep Hold

亏损：

```text
not forced sold
```

继续估值。

---

# 209. Idempotency

同ExecutionRequest 10次：

```text
one Fill
```

---

# 210. Restart

每个关键crash point都不能：

```text
double fill
double fee
double position quantity
double settlement
```

---

# 211. Execution Model Determinism

固定：

```text
MarketReference
Side
Total Budget / Quantity
FeeRate
SlippageRate
Rules
```

结果一致。

---

# 212. Session Determinism

固定：

```text
Market sequence
StrategyVersion
ConfigSnapshot
RuntimeRevision
PaperExecutionModelSnapshot
Portfolio initial state
```

得到同逻辑/economic result。

---

# 213. Paper Does Not Claim Realism

文档必须明确：

```text
FULL_FILL + fixed slippage + fixed fee
```

只是V1 execution assumption。

---

# 214. No Advanced Simulator

不提前做：

```text
order book
latency
volume capacity
market impact
```

---

# 215. Architecture Shape

建议：

```text
com.qsp.trading/
├── api/
│   └── ExecutionGateway.java
├── application/
│   ├── ExecutionOrchestrator.java
│   └── ...
├── domain/
│   └── execution/
└── internal/
    └── paper/
        ├── PaperExecutionGateway.java
        ├── PaperExecutionModel.java
        ├── PaperFillPriceCalculator.java
        ├── PaperFeeCalculator.java
        ├── PaperQuantityCalculator.java
        ├── PaperExecutionModelSnapshotRepository.java
        └── ...
```

PaperSession如果单独子domain：

```text
trading.domain.paper
```

即可。

不新建微服务。

---

# 216. Paper Is Adapter, Not Module Fork

不创建：

```text
paper/
├── strategy/
├── portfolio/
├── position/
├── order/
└── pnl/
```

复制现有领域。

---

# 217. Market Dependency

Paper Gateway应该消费：

```text
MarketReference
```

不主动访问：

```text
market.internal
```

---

# 218. Strategy Dependency

Paper Gateway不访问：

```text
strategy.internal
```

---

# 219. Portfolio Dependency

通过：

```text
portfolio.api
```

或由Trading Orchestrator调用。

PaperGateway本身最好不直接mutate Portfolio。

---

# 220. Execution Model Pure Calculators

以下可做pure services：

```text
PaperFillPriceCalculator
PaperFeeCalculator
PaperQuantityCalculator
```

输入固定facts，输出确定值。

---

# 221. No Clock in Pure Calculator

---

# 222. No Random in V1 Calculator

---

# 223. Price Calculator

输入：

```text
referencePrice
side
slippageRate
```

---

# 224. Fee Calculator

输入：

```text
fillQuoteAmount
feeRate
quoteAsset
```

---

# 225. Quantity Calculator

BUY：

```text
total budget
feeRate
fillPrice
rules
```

SELL：

```text
normalized remaining quantity
```

---

# 226. Rounding Policy

必须复用：

```text
M1 Financial Math
M4 SymbolTradingRules normalization
```

---

# 227. No Gateway-Specific Rounding Rules

---

# 228. BigDecimal

全部。

---

# 229. Persistence

新增最少：

```text
paper_execution_model_snapshot
paper_session
```

Order/Fill/Position/Portfolio：

复用M4 tables。

---

# 230. Paper Session Lineage

M4 records若无paperSessionId直接字段，必须通过：

```text
portfolioId
runScope
executionRequest metadata
```

可稳定关联。

建议关键ExecutionRequest保存：

```text
paperSessionId nullable
```

但不要污染Live语义；更通用可用：

```text
executionRunId
```

若架构允许。

---

# 231. Prefer Generic Run Scope

如果M3已有：

```text
runScope
```

Trading也可使用：

```text
runScope
```

值：

```text
paperSessionId
```

这样未来：

```text
BacktestRun
ShadowRun
```

也可复用。

---

# 232. Do Not Over-Generalize Prematurely

如果M4当前无run scope字段：

只在确实需要隔离的位置增加。

不要为未来造复杂ExecutionRun framework。

---

# 233. Paper Portfolio Creation

Session创建时：

```text
create dedicated Portfolio
```

初始资本来自session config。

---

# 234. Portfolio Ownership

Paper Portfolio必须标：

```text
executionMode=PAPER
runScope=paperSessionId
```

或等价ownership。

---

# 235. Live Portfolio Cannot Be Selected

Start validation拒绝。

---

# 236. Strategy Version Binding

Session固定：

```text
strategyVersionId
strategyConfigSnapshotId
```

---

# 237. Candidate vs Champion

Paper可以运行：

```text
CANDIDATE
SHADOW-like research version
CHAMPION
```

前提策略状态允许Paper。

不要要求必须Champion。

---

# 238. DRAFT

默认不允许正式Paper run，除非明确dev/test。

避免未冻结配置中途变化。

---

# 239. Frozen Requirement

PaperSession必须绑定：

```text
immutable/frozen StrategyVersion
```

以保证比较性。

---

# 240. Runtime Revision

Paper StrategyEvaluation沿M3保存：

```text
runtimeRevision
```

---

# 241. Simulator Revision

Paper运行还必须保存：

```text
executionModelSnapshotId
modelVersion
configHash
```

---

# 242. Full Provenance

最终一笔Paper Trade至少可追踪：

```text
Market Kline
StrategyVersion
Strategy ConfigHash
RuntimeRevision
Signal/Edge
StrategyDecision
TradingIntent
Eligibility
ExecutionRequest
PaperSession
ExecutionModelSnapshot
Reference Price
Slippage
Fee
Order
Fill
Position
TradeRecord
```

---

# 243. No Lost Provenance

---

# 244. Paper Reference Hash

可以保存：

```text
marketReferenceHash
```

非必需。

---

# 245. Session Query Provenance

detail必须返回：

```text
strategyVersionId
configSnapshotId
configHash
runtimeRevision source
executionModelSnapshotId
executionModelHash
portfolioId
runScope
status
```

---

# 246. Session Start Command

必须有：

```text
expectedRevision / idempotency
```

如果HTTP暴露。

---

# 247. Duplicate Start

同Session重复：

```text
idempotent
```

不能创建新Portfolio。

---

# 248. Duplicate Stop

idempotent。

---

# 249. Session Creation Idempotency

如果对外HTTP：

使用M1 HTTP idempotency。

与ExecutionRequest idempotency分开。

---

# 250. Paper Failure Codes

至少：

```text
PAPER_EXECUTION_MODE_MISMATCH
PAPER_SESSION_NOT_RUNNING
PAPER_SESSION_PORTFOLIO_MISMATCH
PAPER_EXECUTION_MODEL_NOT_FOUND
PAPER_EXECUTION_MODEL_INVALID
PAPER_MARKET_REFERENCE_NOT_FOUND
PAPER_INVALID_REFERENCE_PRICE
PAPER_INVALID_FEE_RATE
PAPER_INVALID_SLIPPAGE_RATE
PAPER_EXCHANGE_RULE_NOT_READY
PAPER_ORDER_ALREADY_EXECUTED
PAPER_FILL_GENERATION_FAILED
PAPER_BUDGET_EXCEEDED
PAPER_QUANTITY_NOT_EXECUTABLE
PAPER_RECOVERY_REQUIRED
```

---

# 251. Normal Business vs System Failure

例如：

```text
quantity below min
```

应在Eligibility通常被reject。

如果Gateway发现structural mismatch：

```text
Paper execution business failure
```

DB unavailable：

```text
system exception
```

---

# 252. Observability — Session State

显示：

```text
CREATED
RUNNING
STOPPED
FAILED
```

---

# 253. Observability — Model

显示：

```text
modelVersion
feeRate
slippageRate
fillPolicy
referencePolicy
configHash
```

---

# 254. Observability — Execution

每笔：

```text
referencePrice
fillPrice
fillQuantity
fee
slippage delta
```

---

# 255. Slippage Evidence

可：

```text
absolute slippage
slippageRate
```

---

# 256. Simulated Source

UI未来必须显式：

```text
PAPER
SIMULATED
```

---

# 257. No UI Confusion

Paper Order不能看成Live Exchange Order。

---

# 258. No Fake Exchange ID

---

# 259. Session Stop Semantics

Stop后：

```text
fresh BUY Decision
```

可以仍由Strategy产生吗？

推荐 Paper Session的Strategy evaluation在stop后：

```text
no new session evaluation
```

如果共享M3事件consumer，则Session selector只选RUNNING session。

---

# 260. Existing Position After Stop

V1保留，不继续自动管理。

因为session已停止。

如果用户未来要“停止新entry但继续exit”：

需要独立状态：

```text
DRAINING
```

M5不提前引入。

---

# 261. Important Stop Semantics

因此：

```text
STOPPED
= freeze Paper session progression
```

而非：

```text
keep exit logic running
```

如果05E原规格仅说“no new entry”，已有Open preserved，且对已有处理需显式。

M5 V1正式选择：

```text
STOPPED → no new strategy evaluation/execution at all
```

已有Position保留用于审计。

未来可以新增：

```text
ENTRY_DISABLED / DRAINING
```

如果需要。

---

# 262. In-Flight At Stop

已经admitted的：

```text
Order CREATED/SUBMITTING
```

仍应完成本地Paper recovery，使账本收敛。

---

# 263. STOPPED Does Not Abandon Reservation

---

# 264. FAILED Session

同理要处理：

```text
in-flight local execution consistency
```

但不接受fresh decisions。

---

# 265. Session Deletion

M5不提供删除。

---

# 266. Historical Paper Facts

保留。

---

# 267. Paper Reset

新session。

不要清旧Portfolio复用。

---

# 268. Deterministic Execution Timing

必须固定：

```text
simulated execution at market reference/event time
```

与：

```text
processing receivedAt
```

区分。

---

# 269. Async Scheduling

不同线程延迟不得改变：

```text
fillPrice
fillQuantity
fee
```

---

# 270. No Latest Mutable Fee Config

Gateway加载：

```text
ExecutionModelSnapshot
```

---

# 271. No Latest Mutable Rules Without Revision

如果rules必须动态：

request必须绑定：

```text
rules snapshot/revision
```

---

# 272. Rule Compatibility

如果现在最新rules与captured rules不同：

Paper执行仍按request admissible semantics，或标记stale/reject，具体应固定。

V1推荐：

```text
ExecutionRequest uses exact normalized quantity already computed
Gateway does not renormalize with newer rules
```

---

# 273. Why

否则Admission与Execution之间：

```text
same request
→ different quantity
```

---

# 274. Paper Gateway Structural Check

只验证：

```text
normalized values positive
model/ref match
budget not exceeded
```

---

# 275. Quantity Determinism

BUY以total budget策略时，ExecutionRequest最好保存：

```text
reservedTotalQuoteBudget
```

Gateway用snapshot fee/slippage推导。

---

# 276. Admission Fee Estimate

TradeEligibility/Reservation需要知道Paper fee model。

因此 Paper Session execution model必须在Admission前可查询。

---

# 277. Execution Assumption Provider

建议：

```text
ExecutionCostEstimateProvider
```

Paper实现返回：

```text
fee estimate
slippage model
```

供TradeEligibility/Reservation。

---

# 278. Avoid Circular Dependency

不要：

```text
TradeEligibility
→ PaperExecutionGateway concrete class
```

依赖。

使用public port：

```text
ExecutionCostEstimate
ExecutionEnvironmentRules
```

---

# 279. BUY Reservation

按：

```text
total budget including fee
```

因此target quote budget本身就是reservation。

---

# 280. Slippage Impact

因为quantity按fillPrice推导，slippage不会额外突破budget。

---

# 281. SELL Eligibility

不需要capital reserve。

---

# 282. SELL Fee

影响：

```text
net proceeds
```

不影响可卖quantity（V1 quote-fee）。

---

# 283. Paper Base Fee Future

未来如果base-asset fee：

quantity semantics更复杂。

M5不做。

---

# 284. Paper Order Lifecycle Events

复用标准：

```text
OrderCreatedEvent
OrderStatusChangedEvent
FillRecordedEvent
TradeSettledEvent
```

无需：

```text
PaperOrderFilledEvent
```

重复。

---

# 285. PaperSession Events

可新增：

```text
PaperSessionStartedEvent
PaperSessionStoppedEvent
PaperSessionFailedEvent
```

---

# 286. Event At-Least-Once

---

# 287. M5 Query Integrity

Paper Session detail不能动态用“当前feeRate”解释历史Fill。

必须使用：

```text
bound snapshot
```

---

# 288. Historical Execution Explanation

每个Fill至少可显示：

```text
reference price
fill price
slippage
fee rate
fee
model version
```

---

# 289. Research Value

Paper数据以后可进入Research Memory/Shadow analysis。

但M5不把Paper结果自动Promotion。

---

# 290. Paper Result ≠ Validation Pass

---

# 291. Paper Profit ≠ Future Profit

docs明确。

---

# 292. M5 Test Layers

至少：

```text
Pure Execution Model Unit
PaperGateway Unit
PostgreSQL Integration
Session Isolation
Strategy→Trading Integration
Order/Fill Integration
PnL Integration
Restart/Recovery
Full E2E Acceptance
Architecture
```

---

# 293. Pure Tests

Price/Fee/Quantity：

无Spring。

---

# 294. Gateway Unit

可使用：

```text
frozen ExecutionRequest
frozen snapshot
frozen market reference
fake QspClock
```

---

# 295. PostgreSQL

Testcontainers。

---

# 296. No Real Binance Private API

---

# 297. Public Market Network

自动test也不依赖真实public network。

使用M2 fixture/event。

---

# 298. M5 Mandatory Tests

至少：

```text
ExecutionGatewayRouterTest
PaperExecutionGatewayModeTest
PaperExecutionModelTest
PaperExecutionModelSnapshotHashTest
PaperExecutionModelRepositoryIT

PaperSessionTest
PaperSessionRepositoryIT
PaperSessionIsolationIT
PaperSignalScopeIsolationIT

PaperMarketReferenceTest
PaperSlippageCalculatorTest
PaperFeeCalculatorTest
PaperQuantityCalculatorTest
PaperBudgetTest
PaperExchangeRuleCompatibilityTest

PaperExecutionGatewayTest
PaperExecutionIdempotencyIT
PaperOrderLifecycleIT
PaperFillApplicationIT
PaperRestartRecoveryIT

PaperEntryEndToEndIT
PaperNoCapitalEndToEndIT
PaperFixedProfitExitEndToEndIT
PaperSignalAndProfitExitEndToEndIT
PaperTrailingExitEndToEndIT
PaperIndependentPositionsEndToEndIT
PaperLiveIsolationIT
PaperNoLookAheadIT
PaperDeterminismIT
PaperArchitectureTest
```

---

# 299. Test — Price

至少：

```text
BUY zero slippage
SELL zero slippage
BUY positive slippage
SELL positive slippage
BigDecimal precision
negative slippage rejected
```

---

# 300. Test — Fee

```text
zero fee
configured fee
quote asset
BUY total budget includes fee
SELL proceeds deduct fee
```

---

# 301. Test — Budget

```text
total=2000
fee=0.001
reference=100000
slippage=0
```

断言：

```text
acquisition cost <= 2000
```

---

# 302. Test — Positive Slippage Budget

same total budget，higher price：

```text
quantity decreases
```

总成本仍<=budget。

---

# 303. Test — Determinism

固定：

```text
StrategyVersion
ConfigSnapshot
MarketReference
ExecutionModelSnapshot
Portfolio state
```

重复：

```text
same fill economics
```

---

# 304. Test — No Look-Ahead

N+1变化：

```text
N-triggered Fill unchanged
```

---

# 305. Test — Isolation

Session A fill：

B不变。

---

# 306. Test — Live Isolation

Paper run：

```text
zero live table/entity changes where modes are partitioned
zero private adapter calls
```

---

# 307. Test — Restart

`Order CREATED`后重启：

```text
same Order
same Fill business key
no extra reservation
```

---

# 308. Test — Double Execute

同Request并发多次：

```text
one economic effect
```

---

# 309. Test — STOPPED

new evaluation blocked。

existing Position preserved。

in-flight execution converges。

---

# 310. Test — Config Snapshot Drift

Global new fee config不改变旧session。

---

# 311. Test — Rule Enforcement

设置：

```text
stepSize
minQty
minNotional
```

Paper使用Trading normalized result。

---

# 312. Test — Missing Rule

enforce=true：

```text
fail closed
```

---

# 313. Test — Full Entry E2E

必须从：

```text
KlineClosedEvent
```

开始。

不是手工直接调用PaperGateway作为唯一E2E。

---

# 314. Test — Signal Edge

确保：

```text
first GREEN no entry
```

---

# 315. Test — NO_CAPITAL

策略层仍保留BUY事实。

---

# 316. Test — Independent Position

至少两个同symbol独立Position。

---

# 317. Test — Exit Version Ownership

Position由V1创建。

Session/current strategy context更新到V2的测试不得让旧Position自动读取V2退出配置。

正常同Session固定version，因此可以用跨session/query fixture验证M4不变式仍成立。

---

# 318. Test — PnL Parity

Paper Fill facts手工输入M4 calculator，与E2E得到：

```text
same PnL
```

---

# 319. M5 E2E Demo Scenario A — Buy/Open

输入：

```text
Session RUNNING
capital available
valid rules
Signal baseline established
next edge BUY_TRIGGER
```

预期：

```text
BUY Decision
OPEN Intent
ELIGIBLE
Reservation
Order
Fill
Position OPEN
```

---

# 320. Scenario B — No Capital

输入：

```text
capital exhausted
new BUY_TRIGGER
```

预期：

```text
BUY Decision retained
Intent REJECTED
NO_AVAILABLE_CAPITAL
no Order
```

---

# 321. Scenario C — Fixed Profit

输入：

```text
OPEN Position
valuation reaches target
```

预期：

```text
SELL Decision
Paper SELL
Position CLOSED
TradeRecord
```

---

# 322. Scenario D — Signal + Profit

必须三分支。

---

# 323. Scenario E — Trailing

必须含：

```text
activation
new peak
drawdown
exit
```

---

# 324. Scenario F — Independent Positions

同symbol：

```text
A closes
B stays
```

---

# 325. Scenario G — Restart

在：

```text
Order SUBMITTING
```

模拟restart。

---

# 326. Scenario H — Isolation

两个sessions同市场事实并行。

---

# 327. Scenario I — No Look-Ahead

加入future spike。

结果不变。

---

# 328. M5 Requirements

至少登记：

```text
QSP-15H-REQ-001 Paper execution must reuse the same Strategy Runtime, TradingIntent, TradeEligibility, Order, Fill, Position, Portfolio and PnL semantics as production-oriented execution modes

QSP-15H-REQ-002 Paper-specific behavior must be confined to ExecutionGateway/execution-model concerns and must not introduce duplicated Paper strategy, portfolio, position, order or PnL domains

QSP-15H-REQ-003 PaperExecutionGateway must implement the common ExecutionGateway contract and must accept only ExecutionMode.PAPER requests

QSP-15H-REQ-004 M5 must preserve LIVE_TRADING_ENABLED=false and Paper execution must not call Binance private trading APIs, request signing or Live credentials

QSP-15H-REQ-005 Paper execution must create and update the standard M4 Order/Fill facts rather than mutating Position/Portfolio directly

QSP-15H-REQ-006 Paper V1 execution must use an immutable versioned PaperExecutionModelSnapshot bound to each PaperSession

QSP-15H-REQ-007 PaperExecutionModelSnapshot changes must create a new snapshot/session boundary and must not silently alter fee/slippage/fill semantics of an already-running session

QSP-15H-REQ-008 V1 Paper reference-price policy must use the exact triggering CLOSED_KLINE_CLOSE or an equivalent frozen source-kline reference rather than a later mutable latest price

QSP-15H-REQ-009 Paper execution must not use future Klines or Kline N+1 data to determine the Fill economics of an order triggered by Kline N

QSP-15H-REQ-010 BUY slippage must move simulated price adversely upward and SELL slippage must move simulated price adversely downward using BigDecimal semantics

QSP-15H-REQ-011 Paper feeRate and slippageRate must be configurable, versioned in the execution model snapshot and must not be hardcoded

QSP-15H-REQ-012 V1 Paper fee facts must be explicitly marked simulated/PAPER_SIMULATOR and must not be represented as Exchange actual fees

QSP-15H-REQ-013 BUY requestedQuoteAmount in Paper V1 must represent total quote budget including simulated fee and simulated acquisition cost must never exceed the committed reservation

QSP-15H-REQ-014 Paper BUY quantity derivation must account for fill price, fee budget and shared SymbolTradingRules normalization without reimplementing separate precision/filter logic inside PaperExecutionGateway

QSP-15H-REQ-015 when enforceExchangeRules=true and required rules are unavailable, Paper execution must fail closed rather than guessing exchange constraints

QSP-15H-REQ-016 V1 Paper fill policy must use FULL_FILL while preserving the standard Order/Fill domain's ability to represent partial fills for other execution environments

QSP-15H-REQ-017 Paper Fill logical identity must be deterministic/idempotent per ExecutionRequest and duplicate/restarted execution must not create multiple economic effects

QSP-15H-REQ-018 PaperExecutionGateway must use no uncontrolled randomness; any future stochastic model must carry an explicit deterministic seed in the immutable execution-model snapshot

QSP-15H-REQ-019 Paper economic results must be independent from asynchronous scheduling delay and processing wall-clock timing

QSP-15H-REQ-020 Paper Fill executedAt/business-time semantics must remain distinct from processing createdAt/receivedAt semantics

QSP-15H-REQ-021 every PaperSession must bind one exact Paper Portfolio, StrategyVersion, StrategyConfigSnapshot and PaperExecutionModelSnapshot for its lifetime

QSP-15H-REQ-022 a PaperSession must use ExecutionMode.PAPER plus a session-specific runScope so signal state cannot leak between sessions

QSP-15H-REQ-023 PaperSession portfolios, positions, signal states, orders, fills and PnL must remain isolated from other PaperSessions

QSP-15H-REQ-024 Paper execution must remain completely isolated from Live Portfolio, Live Position, Live Signal state and Live Order records

QSP-15H-REQ-025 a stopped PaperSession must not accept new strategy progression or new entries and must not automatically force-close existing positions

QSP-15H-REQ-026 stopping/failing a PaperSession must not abandon already-admitted in-flight local execution state or leave capital reservations permanently inconsistent

QSP-15H-REQ-027 PaperSession start must validate frozen StrategyVersion/config, execution model, Portfolio ownership, Market scope and required calculators before entering RUNNING

QSP-15H-REQ-028 first GREEN signal observation in a PaperSession must remain a baseline with no BUY_TRIGGER, identical to formal M3 Signal semantics

QSP-15H-REQ-029 Paper BUY must enter through StrategyDecision→TradingIntent→TradeEligibility→Reservation rather than bypassing M4 admission logic

QSP-15H-REQ-030 NO_AVAILABLE_CAPITAL must reject the Paper execution path without rewriting the originating BUY StrategyDecision and without stopping management of other active sessions/positions

QSP-15H-REQ-031 Paper execution must support multiple independent Positions of the same symbol without merging them or using sell-all semantics

QSP-15H-REQ-032 Paper exit execution must preserve originating StrategyVersion/ExitDefinition ownership of each Position

QSP-15H-REQ-033 FIXED_PROFIT Paper E2E must use the canonical M4/05F profit calculation and must not use a Paper-specific profit formula

QSP-15H-REQ-034 SIGNAL_AND_PROFIT Paper E2E must require SELL_CANDIDATE plus profit eligibility and must not sell merely because SignalState remains RED

QSP-15H-REQ-035 TRAILING_PROFIT Paper E2E must preserve canonical activation/peak/drawdown/minimum-exit semantics and restartable peak state

QSP-15H-REQ-036 PaperExecutionGateway must generate standard Fill/Fee facts and final Position/Portfolio/PnL updates must pass through the same M4 Fill application and settlement path as future Live fills

QSP-15H-REQ-037 same ExecutionRequest retried or processed concurrently must produce one logical Paper Order, one logical Fill set and one economic effect

QSP-15H-REQ-038 crash/restart at any point between Order CREATED, SUBMITTING, simulated result generation and Fill application must converge without duplicate reservation, Position quantity or settlement

QSP-15H-REQ-039 Paper recovery must reuse the same durable ExecutionRequest/Order/clientOrderId identity rather than creating replacement orders

QSP-15H-REQ-040 PaperSession read/query endpoints must remain side-effect free and must not start sessions, execute Orders, generate Fills or change Portfolio state

QSP-15H-REQ-041 Paper historical audit must retain exact Market reference, StrategyVersion/config, RuntimeRevision, ExecutionModelSnapshot/hash, slippage, fee, Order, Fill, Position and Trade lineage

QSP-15H-REQ-042 M5 automated tests must not depend on live/public Binance network timing and all Paper E2E fixtures must be deterministic

QSP-15H-REQ-043 M5 must include an automated no-look-ahead test proving future Kline changes cannot alter already-triggered Paper Fill economics

QSP-15H-REQ-044 M5 must include automated Paper-vs-Live and Paper-session-vs-session isolation tests

QSP-15H-REQ-045 M5 must complete at least one deterministic Closed-Kline-to-TradeRecord Paper E2E scenario with exact repeatable economic results

QSP-15H-REQ-046 Paper success must not be represented as Live readiness, validation approval, promotion evidence or proof of future profitability

QSP-15H-REQ-047 M5 must not implement historical Backtest replay, advanced order-book simulation or real Exchange side effects

QSP-15H-REQ-048 all Paper financial calculations must use BigDecimal/NUMERIC and must reuse M1/M4 financial precision and normalization policies

QSP-15H-REQ-049 M0–M4 regression and Spring Modulith architecture verification must remain green after Paper integration

QSP-15H-REQ-050 Codex may mark M5 READY_FOR_REVIEW but must not self-declare M5 ACCEPTED
```

建议全部 Q0。

---

# 329. Documentation

至少生成/更新：

```text
docs/backend/EXECUTION-GATEWAY.md
docs/backend/PAPER-EXECUTION.md
docs/backend/PAPER-EXECUTION-MODEL.md
docs/backend/PAPER-SESSION.md
docs/backend/PAPER-E2E.md
```

---

# 330. EXECUTION-GATEWAY.md

至少：

```text
common port
mode routing
gateway responsibilities
non-responsibilities
future implementations
```

---

# 331. PAPER-EXECUTION.md

至少：

```text
reference price
slippage
fee
fill
no network
standard Order/Fill integration
```

---

# 332. PAPER-EXECUTION-MODEL.md

至少：

```text
snapshot
modelVersion
configHash
FULL_FILL
feeRate
slippageRate
budget policy
```

---

# 333. PAPER-SESSION.md

至少：

```text
lifecycle
binding
runScope
isolation
stop semantics
restart
```

---

# 334. PAPER-E2E.md

至少：

```text
Closed Kline
→ TradeRecord
```

以及demo运行步骤和expected result。

---

# 335. AGENTS Update

至少：

```text
PaperExecutionGateway must implement the same ExecutionGateway abstraction used by future Live/Backtest/Shadow execution.
Do not create Paper-specific Strategy, Portfolio, Position, Order, Fill or PnL domains.
Paper must never call Binance private trading APIs or access Live credentials.
Paper reference prices must be frozen from the triggering closed-market context; never use a later mutable latest price.
Paper fee/slippage/fill assumptions must come from an immutable ExecutionModelSnapshot.
Paper Session state must be isolated by PAPER + paperSessionId runScope.
Paper Fill must enter the standard M4 Fill application path.
Do not mutate Portfolio/Position directly from PaperExecutionGateway.
Do not allow BUY simulated cost to exceed its committed reservation.
Do not use uncontrolled randomness.
Stopping a Paper session must not force-liquidate positions.
```

---

# 336. PROJECT_STATUS

进入：

```text
Current Milestone: M5
```

---

# 337. WORK-QUEUE

登记 W01–W10 / EXIT。

---

# 338. Risk Register

至少：

```text
reference-price look-ahead
fee budget overspend
slippage sign inversion
session config drift
cross-session state leak
Live state contamination
duplicate simulated fill
restart double settlement
stopped-session orphan reservation
model-version ambiguity
```

---

# 339. M5 Exit Entry Conditions

所有W01–W10：

```text
READY_FOR_REVIEW
```

---

# 340. M5-EXIT-B01 — Architecture

必须：

```text
Spring Modulith verify PASS
Paper architecture tests PASS
no private Binance trading dependency
no strategy/internal duplication
no portfolio.internal dependency from Paper adapter
```

---

# 341. Exit — Gateway

必须：

```text
ExecutionGateway exists
Paper implements it
wrong mode rejected
no Live fallback
```

---

# 342. Exit — Model

必须：

```text
immutable snapshot
configHash
modelVersion
fee/slippage/fill/reference policies
```

---

# 343. Exit — Session

必须：

```text
created/running/stopped/failed
frozen bindings
runScope isolation
portfolio isolation
signal isolation
```

---

# 344. Exit — Price

必须：

```text
exact trigger Kline close
no look-ahead
BUY/SELL slippage direction
```

---

# 345. Exit — Budget

必须：

```text
fee included
no reservation overspend
```

---

# 346. Exit — Order / Fill

必须：

```text
standard Order
standard Fill
source PAPER_SIMULATOR
stable logical identity
```

---

# 347. Exit — Financial

必须：

```text
standard M4 Position
standard M4 Portfolio
standard M4 PnL
```

---

# 348. Exit — E2E

必须至少自动通过：

```text
BUY trigger → OPEN Position
NO_CAPITAL
Fixed Profit exit
Signal + Profit exit
Trailing exit
Independent positions
```

---

# 349. Exit — Recovery

必须：

```text
restart without duplicate fill/economic effect
```

---

# 350. Exit — Isolation

必须：

```text
Paper A ≠ Paper B
Paper ≠ Live
```

---

# 351. Exit — Safety

必须验证：

```text
LIVE_TRADING_ENABLED=false
zero private exchange order invocation
zero credential access
```

---

# 352. Exit — Determinism

同fixture：

```text
same logical/economic result
```

---

# 353. M0–M4 Regression

全部仍绿。

---

# 354. Full Backend Verification

运行：

```text
cd unx
./mvnw verify
```

---

# 355. M5 Completion Report

必须输出：

```text
Milestone: M5
State:
Source Revision:

ExecutionGateway:
- interface:
- mode routing:
- Paper registration:
- wrong-mode guard:

Paper Execution Model:
- modelVersion:
- configHash:
- fill policy:
- reference policy:
- fee rate:
- slippage rate:
- quantity policy:
- exchange rule enforcement:
- random seed:

Paper Session:
- statuses:
- StrategyVersion:
- ConfigSnapshot:
- Portfolio:
- ExecutionModelSnapshot:
- runScope:
- start validation:
- stop semantics:
- isolation:

Market Reference:
- source:
- reference type:
- reference time:
- no-look-ahead:
- revision:

Execution:
- BUY price:
- SELL price:
- budget semantics:
- quantity:
- fee:
- source:
- Fill key:
- executedAt:

Order / Fill Integration:
- Order lifecycle:
- standard Fill path:
- Position:
- Portfolio:
- PnL:
- TradeRecord:

E2E:
- entry:
- no-capital:
- fixed-profit:
- signal+profit:
- trailing:
- independent positions:

Recovery:
- CREATED crash:
- SUBMITTING crash:
- result-before-fill crash:
- fill-before-response crash:
- duplicate execute:

Isolation:
- Paper A/B:
- Paper/Live:
- Signal state:
- Portfolio:
- Order/Fill:

Observability:
- metrics:
- logs:
- query API:

Tests:
- unit:
- PostgreSQL:
- no-look-ahead:
- determinism:
- recovery:
- isolation:
- E2E:
- architecture:

Verification:
- commands:
- results:

QSP-15H Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- FULL_FILL
- fixed-rate slippage
- fixed quote fee
- no order-book model
- no real exchange
- ...

Deferred To M6:
- HistoricalDataset
- ReplayClock
- BacktestExecutionSimulator
- BacktestRunner
- Backtest Metrics/Evaluator

Deferred To Live:
- BinanceLiveExecutionGateway
- external UNKNOWN recovery
- account reconciliation
- private user stream
- Kill Switch
- production Live controls

Blockers:
- ...

Recommended Next:
- M6 Historical Replay / Backtest

Ready For Review:
- YES / NO
```

---

# 356. Rejection Conditions — Architecture

任一即不能进入M6：

```text
Paper has separate Strategy logic
Paper has separate Portfolio/PnL logic
Paper mutates portfolio.internal repository directly
Paper imports Binance private trading adapter
Paper has real API credentials
```

---

# 357. Rejection Conditions — Price

任一：

```text
Gateway queries latest price at execution time
N+1 can change N-triggered fill
OPEN Kline used for formal Paper strategy
BUY/SELL slippage direction wrong
```

---

# 358. Rejection Conditions — Config

任一：

```text
fee/slippage mutable during running session
no modelVersion
no configHash
hardcoded fee
hardcoded slippage
```

---

# 359. Rejection Conditions — Budget

任一：

```text
fillQuote + fee > reservation
Paper creates negative available capital
```

---

# 360. Rejection Conditions — Session

任一：

```text
sessions share Portfolio
sessions share signal state
Paper mutates Live
STOP force-sells
StrategyVersion hot-switched mid-session
```

---

# 361. Rejection Conditions — Idempotency

任一：

```text
same ExecutionRequest creates two fills
restart doubles position quantity
restart doubles realized PnL
restart doubles fee
```

---

# 362. Rejection Conditions — Fill

任一：

```text
Paper directly changes Position without standard Fill
Paper invents Exchange actual fee
Paper invents Binance order/trade ID as if real
```

---

# 363. Rejection Conditions — Safety

任一：

```text
LIVE_TRADING_ENABLED=true
private Binance endpoint invoked
credential loaded by Paper execution
```

---

# 364. Final Acceptance Criteria

M5必须全部满足：

1. `ExecutionGateway` common abstraction存在。
2. Paper实现统一Gateway。
3. Paper只接受PAPER mode。
4. wrong mode拒绝。
5. no LIVE fallback。
6. `LIVE_TRADING_ENABLED=false`。
7. Paper无private Binance client。
8. Paper无request signing。
9. Paper无Live credential。
10. Paper无real Exchange order。
11. Paper无real Exchange cancel。
12. Paper使用M3 Strategy Runtime。
13. Paper无PaperStrategyService复制逻辑。
14. Paper使用M4 TradingIntent。
15. Paper使用M4 TradeEligibility。
16. Paper使用M4 Capital Reservation。
17. Paper使用M4 ExecutionRequest。
18. Paper使用M4 Order。
19. Paper使用M4 Fill。
20. Paper使用M4 Position。
21. Paper使用M4 Portfolio。
22. Paper使用M4 PnL。
23. Paper无独立PnL formula。
24. Paper无独立Position model。
25. Paper无独立Order table。
26. Paper无独立Fill table。
27. PaperExecutionModel存在。
28. modelVersion存在。
29. fillPolicy存在。
30. fee model存在。
31. slippage model存在。
32. reference policy存在。
33. quantity policy存在。
34. FULL_FILL V1。
35. standard domain仍保留PARTIAL。
36. feeRate配置化。
37. slippageRate配置化。
38. feeRate BigDecimal。
39. slippage BigDecimal。
40. negative fee reject。
41. negative slippage reject。
42. no uncontrolled randomness。
43. future randomness需seed。
44. ExecutionModelSnapshot存在。
45. Snapshot immutable。
46. Snapshot configHash。
47. canonical hash。
48.运行中config不热变。
49. new config需new snapshot。
50. PaperSession存在。
51. Session CREATED。
52. Session RUNNING。
53. Session STOPPED。
54. Session FAILED。
55. Session绑定Portfolio。
56. Session绑定StrategyVersion。
57. Session绑定ConfigSnapshot。
58. Session绑定ExecutionModelSnapshot。
59. Session bindings immutable。
60. RUNNING前validation。
61. DRAFT默认不作为formal Paper session。
62. Session runScope=paperSessionId或等价。
63. Signal state隔离。
64. Portfolio隔离。
65. Position隔离。
66. Order隔离。
67. Fill隔离。
68. PnL隔离。
69. Live隔离。
70. Live Portfolio不变。
71. Live Position不变。
72. Live Signal state不变。
73. Session STOP不强平。
74. STOP不删除。
75. STOP无new progression。
76. in-flight execution可收敛。
77. no resume V1。
78. restart可恢复RUNNING session。
79. restart重新检查market runtime readiness。
80. historical Kline不retrigger。
81. MarketReference存在。
82. referencePrice>0。
83. reference symbol一致。
84. reference来自triggering CLOSED Kline。
85. referenceType=CLOSED_KLINE_CLOSE。
86. future Kline不影响。
87. reference revision/provenance可查。
88. BUY slippage公式正确。
89. SELL slippage公式正确。
90. zero slippage合法。
91. fill price BigDecimal。
92. fill price positive。
93. fee formula正确。
94. fee asset为quote V1。
95. fee source PAPER_SIMULATOR。
96. fee evidence simulated。
97. actual/simulated可区分。
98. BUY total budget包含fee。
99. tradeQuoteBudget公式正确。
100. BUY quantity基于fillPrice。
101. quantity使用shared rules normalization。
102. no duplicate step-size implementation。
103. post-normalization budget recheck。
104. acquisition cost<=reservation。
105. unused reservation释放。
106. zero quantity不造Fill。
107. SELL quantity来自target Position。
108. SELL fee从proceeds扣。
109. enforceExchangeRules可配置。
110. rules unavailable时fail closed。
111. PaperGateway不重复Eligibility。
112. PaperGateway不算Signal。
113. PaperGateway不算profit decision。
114. PaperGateway不算PnL。
115. existing Order reused。
116. no second logical Order。
117. normal lifecycle CREATED→SUBMITTING→SUBMITTED→FILLED。
118. no network in DB transaction。
119. gateway outside write transaction pattern。
120. crash window可恢复。
121. standard Fill生成。
122. one FULL_FILL fill。
123. fill source PAPER_SIMULATOR。
124.不伪造Binance exchangeOrderId。
125. Fill business key stable。
126. same request same logical fill。
127. duplicate execute once。
128. concurrent execute once。
129. Fill进入M4 standard path。
130. Paper不直接mutatePosition。
131. Paper不直接mutatePortfolio。
132. entry Fill消费reservation。
133. entry Fill打开Position。
134. exit Fill关闭/部分关闭Position。
135. M4 fee path复用。
136. M4 PnL path复用。
137. TradeRecord复用。
138. first GREEN不买。
139. BUY_TRIGGER正确。
140. Decision→Intent完整。
141. Eligibility完整。
142. Reservation完整。
143. Order完整。
144. Fill完整。
145. Position完整。
146. Portfolio完整。
147. PnL完整。
148. NO_CAPITAL保持BUY Decision。
149. no capital无Order。
150. no capital不停止其他处理。
151. Position limit可验证。
152. 10 independent positions fixture可验证。
153. no merge。
154. no sell all。
155. FixedProfit E2E。
156. SignalAndProfit E2E。
157. Sell edge + profit才sell。
158. profit no edge不sell。
159. edge no profit不sell。
160. Trailing activation。
161. Trailing peak。
162. Trailing drawdown。
163. minimum exit profit。
164. DeepHold不force sell。
165. old Position origin version保持。
166. crash after reservation recovery。
167. crash after Order CREATED recovery。
168. crash after SUBMITTING recovery。
169. crash after result before Fill recovery。
170. crash after Fill before response recovery。
171. no double reservation。
172. no double Fill。
173. no double Position quantity。
174. no double PnL。
175. no double TradeRecord。
176. same clientOrderId/order identity preserved。
177. Paper normal不制造UNKNOWN。
178. M4 UNKNOWN capability仍保留。
179. read API side-effect free。
180. GET不执行Order。
181. GET不生成Fill。
182. GET不启动Session。
183. Session query provenance完整。
184. Order provenance完整。
185. Fill provenance完整。
186. StrategyVersion可追。
187. ConfigHash可追。
188. RuntimeRevision可追。
189. ExecutionModel hash可追。
190. MarketReference可追。
191. slippage可追。
192. fee可追。
193. metrics存在。
194. metric低基数。
195. logs structured。
196. no secrets in logs。
197. deterministic demo存在。
198. demo不依赖公网。
199. demo不用production injection API。
200. demo repeat economic result。
201. no-look-ahead automated test。
202. config-drift automated test。
203. live-isolation automated test。
204. session-isolation automated test。
205. signal-isolation automated test。
206. budget automated test。
207. sell automated test。
208. no-capital automated test。
209. fixed-profit automated test。
210. signal+profit automated test。
211. trailing automated test。
212. independent-position automated test。
213. restart automated test。
214. idempotency automated test。
215. PostgreSQL Testcontainers。
216. no H2 sole proof。
217. no actual Binance private network。
218. no actual public network dependency in CI。
219. architecture tests。
220. Spring Modulith verify。
221. M0–M4 regression通过。
222. `./mvnw verify`实际执行。
223. docs更新。
224. AGENTS更新。
225. PROJECT_STATUS更新。
226. WORK-QUEUE更新。
227. WORK-UNIT-LOG更新。
228. Risk Register更新。
229. Known Deviations显式。
230. requirements登记。
231.未运行项NOT RUN。
232.无Q0 silent defer。
233. Completion Report完成。
234. Codex只标READY_FOR_REVIEW。
235. Codex不自行ACCEPTED。
236.不宣称Live ready。
237.不宣称Paper profit证明未来profit。
238.不宣称Backtest已实现。
239.不实现advanced order book simulation。
240.下一步只推荐M6。
```

---

# 365. Final Constraint

M5 必须证明：

```text
Paper
```

不是第二套交易系统。

正确结构必须是：

```text
Market
→ same Strategy
→ same Decision
→ same TradingIntent
→ same Eligibility
→ same Reservation
→ same ExecutionRequest
→ ExecutionGateway(PAPER)
→ standard Order
→ standard Fill
→ same Position
→ same Portfolio
→ same PnL
```

而不是：

```text
PaperStrategy
→ PaperOrder
→ PaperPosition
→ PaperPnL
```

Paper 的模拟假设必须被压缩在：

```text
PaperExecutionModelSnapshot
```

中：

```text
reference price policy
fill policy
fee rate
slippage rate
quantity policy
exchange-rule policy
model version
config hash
```

并且在 Session 生命周期内不可静默改变。

Paper成交价格必须来自：

```text
exact triggering CLOSED market fact
```

绝不能：

```text
whatever latest price exists when async execution happens
```

因此：

```text
Kline N triggers
→ Fill economics bound to Kline N reference
```

且：

```text
Kline N+1
→ cannot influence it
```

BUY预算必须：

```text
include simulated fee
```

并保证：

```text
fillQuoteAmount + feeQuoteValue
<= CapitalReservation
```

Paper Fill必须：

```text
source=PAPER_SIMULATOR
```

且必须进入：

```text
standard M4 Fill application
```

绝不能：

```text
PaperGateway
→ Position.quantity += ...
```

Session必须：

```text
PAPER
+ paperSessionId runScope
```

隔离：

```text
Signal
Portfolio
Position
Order
Fill
PnL
```

Paper与Live必须完全隔离。

必须始终：

```text
LIVE_TRADING_ENABLED=false
```

且：

```text
Paper success
≠ Live ready
```

Stop必须：

```text
stop fresh Paper progression
preserve facts/positions
allow already-admitted local execution to converge
```

而绝不是：

```text
STOP
→ sell all
```

Recovery必须：

```text
same ExecutionRequest
same Order
same logical Fill key
```

保证任何restart点：

```text
no duplicate reservation
no duplicate fill
no duplicate quantity
no duplicate settlement
```

必须始终成立：

```text
ExecutionGateway
= execution-environment abstraction

PaperExecutionGateway
= deterministic virtual execution adapter

PaperExecutionModelSnapshot
= immutable simulation assumptions

PaperSession
= realtime virtual trading run boundary

MarketReference
= frozen no-look-ahead execution price fact

Paper Fill
= standard Fill with simulated provenance

Paper Portfolio
= standard Portfolio isolated by Paper run scope

Paper PnL
= canonical M4 PnL applied to simulated Fill facts

M5
= first complete end-to-end QSP trading chain without real exchange side effects
```

只有当系统可以自动、重复、明确回答：

```text
为什么Paper不能有自己的Strategy？
为什么ExecutionGateway才是Live/Paper差异边界？
为什么不能在异步执行时拿“最新价”？
为什么BUY预算必须包含fee？
为什么fixed slippage只是模型假设而不是市场事实？
为什么同一个ExecutionRequest重复执行不能产生第二个Fill？
为什么Paper Fill必须走标准Fill application？
为什么Session A不能继承Session B的Signal Edge baseline？
为什么Paper订单绝不能修改Live Portfolio？
为什么STOPPED不能自动强平？
为什么应用在SUBMITTING时崩溃后仍然只能产生一次经济效果？
为什么Paper盈利不能被解释为Live readiness或未来盈利证明？
```

M5 才真正达到让 M6 Historical Replay / Backtest 安全复用同一 Execution abstraction 与金融核心的成熟度。
