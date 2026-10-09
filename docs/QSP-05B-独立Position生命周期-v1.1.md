# QSP-05B 独立 Position 生命周期 v1.1

> **Project**: Quant Strategy Platform（QSP）
> **Module**: `portfolio` / `trading` integration boundary
> **Capability**: Independent Position / Position Lifecycle
> **Backend**: `unx`
> **Java Root Package**: `com.qsp`
> **Document Version**: v1.1
> **Document Type**: Codex Development Specification
> **Revision Scope**: SPEC-M4-AVG-01 / Issue #38；只明确 §24 的实际 BUY Fill 加权平均入场价计算、表示及权威边界。其余生命周期条款保留；v1.0 为历史版本。本修订在 Human Review、人工合并及新 main 双门 CI 后方可成为现行 Canonical。
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的独立 Position 模型及其生命周期。

核心原则：

> **Exchange Balance != QSP Position**

Binance Spot 可能只提供：

```text
BTC Balance = 0.153 BTC
```

QSP 必须能够把它解释为多个逻辑独立 Position：

```text
Position A
- entry 100000
- quantity 0.020
- strategyVersion V1

Position B
- entry 102000
- quantity 0.019
- strategyVersion V1

Position C
- entry 98000
- quantity 0.021
- strategyVersion V2
```

每个 Position 必须独立：

```text
计算成本
记录手续费
跟踪数量
计算盈亏
跟踪最高收益
执行退出规则
记录持有时间
SELL/HOLD
审计
```

---

# 2. Scope

本规格包含：

```text
Position identity
Position aggregate
Position state
lifecycle transitions
entry attribution
partial fill handling
remaining quantity
independent exit management
strategy version ownership
exit mode ownership
highest price/profit tracking
deep hold semantics
position closure
settlement boundary
concurrency
idempotency
persistence
queries
tests
```

---

# 3. Non-Goals

本规格不完整定义：

```text
TradeEligibility
Order execution
Binance API
exact fee conversion
exact PnL formulas
trailing profit formula
Backtest execution simulator
```

分别由后续：

```text
05C
05D
05E
05F
06B
```

定义。

---

# 4. Aggregate Ownership

V1 推荐：

```text
Position
```

属于：

```text
portfolio
```

模块，因为它是 QSP Portfolio 中的逻辑资产持仓。

Trading 模块通过 Public API/Events 驱动 Position 生命周期。

禁止 Trading 直接操作：

```text
portfolio.internal.PositionRepository
```

---

# 5. Position Model

建议：

```text
Position
├── positionId
├── portfolioId
├── strategyVersionId
├── symbol
├── entryOrderId
├── acquiredQuantity
├── remainingQuantity
├── acquisitionCost
├── entryFeeQuoteValue
├── averageEntryPrice
├── openedAt
├── highestPrice
├── highestProfitRate
├── state
├── exitMode
├── closedAt
├── rowVersion
├── createdAt
└── updatedAt
```

---

# 6. Position ID

使用：

```text
UUID positionId
```

它是 QSP 逻辑仓位身份。

不要使用：

```text
Binance orderId
BTC asset
entry timestamp
```

代替 Position ID。

---

# 7. Symbol

Position 必须保存：

```text
symbol
```

例如：

```text
BTCUSDT
```

但模型必须支持未来：

```text
ETHUSDT
SOLUSDT
...
```

---

# 8. StrategyVersion Ownership

每个 Position 在创建时绑定：

```text
strategyVersionId
```

且在 Position 生命周期中不可变。

---

# 9. Why StrategyVersion Must Be Frozen

如果：

```text
Position A
```

由 V1 创建，而随后 Champion 变成 V2：

```text
Position A.strategyVersionId
```

仍然是 V1。

V2 不能悄悄接管其退出规则。

---

# 10. Exit Definition Ownership

V1 默认：

```text
Position uses originating StrategyVersion ExitDefinition
```

直到关闭。

未来若需要：

```text
Position Strategy Migration
```

必须设计显式迁移流程。

---

# 11. Exit Mode

Position 应记录或可稳定解析：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

推荐保存：

```text
exitDefinitionSnapshotId / immutable definition reference
```

或确保 originating StrategyVersion 永久可解析。

不要读取“当前 Champion”的 Exit Config。

---

# 12. Position State

V1 建议：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
CLOSED
CANCELLED
FAILED
```

订单级别的：

```text
PARTIALLY_FILLED
```

不必直接复制为 Position State；Position 数量由 Fill 驱动。

---

# 13. Why Simplify State

早期草案可能包含：

```text
BUY_SIGNAL
BUY_SUBMITTED
BUY_PARTIALLY_FILLED
BUY_FILLED
HOLDING
PROFIT_ELIGIBLE
SELLING
SELL_PARTIALLY_FILLED
SELL_FILLED
SETTLED
```

其中很多实际上属于：

```text
StrategyDecision
TradingIntent
Order
Fill
```

而不是 Position 本身。

正式模型应避免把整个交易系统状态塞进 Position Enum。

---

# 14. PENDING_ENTRY

表示：

> QSP 已建立逻辑 Position identity，但尚未形成可持有的成交数量，或正在等待首个有效 Entry Fill。

如果实现选择“首个 Fill 才创建 Position”，则可不需要长期存在 PENDING_ENTRY。

V1 推荐：

```text
TradingIntent accepted
→ allocate positionId
→ PENDING_ENTRY
```

便于 Order/Fill 全链路关联。

---

# 15. OPEN

表示：

```text
remainingQuantity > 0
```

且当前 Position 正常参与：

```text
valuation
exit evaluation
```

---

# 16. DEEP_HOLD

表示：

> Position 当前被退出策略明确置于长期/深度持有状态。

它仍然：

```text
remainingQuantity > 0
belongs to Portfolio
participates in valuation
may become sell eligible later
```

---

# 17. PENDING_EXIT

表示：

> 已接受关闭该 Position 的 TradingIntent/Order 流程，但仍有 remainingQuantity 未完成退出。

它防止重复创建多个冲突 SELL 流程。

---

# 18. CLOSED

表示：

```text
remainingQuantity = 0
```

且 Position 已完成退出及必要结算。

CLOSED 是正常终态。

---

# 19. CANCELLED

适用于：

```text
PENDING_ENTRY
```

在没有任何有效 Entry Fill 的情况下取消。

一旦 Position 已获得成交数量，不应把整个 Position 简单标记 CANCELLED。

---

# 20. FAILED

表示：

> Position 建立流程发生不可恢复业务/系统失败，且没有形成正常可持有 Position。

不要把 Exchange Order FAILED 自动等价为 Position FAILED；若已有 Partial Fill，则 Position 可能仍然 OPEN。

---

# 21. Core Lifecycle

推荐：

```text
PENDING_ENTRY
    ↓ first entry fill
OPEN
    ↔ DEEP_HOLD
    ↓ accepted exit flow
PENDING_EXIT
    ↓ all remaining quantity sold
CLOSED
```

Entry 无 Fill：

```text
PENDING_ENTRY
→ CANCELLED / FAILED
```

---

# 22. Partial Entry Fill

例如：

```text
requested quote = 2000 USDT
filled = 1200 USDT
remaining order cancelled
```

如果已有有效 Fill：

```text
Position becomes OPEN
```

其：

```text
acquiredQuantity
acquisitionCost
averageEntryPrice
```

基于实际 Fill。

不能因为订单未 100% Fill 就丢弃 Position。

---

# 23. Multiple Entry Fills

一个 Entry Order 可有：

```text
Fill 1
Fill 2
Fill 3
```

Position 聚合：

```text
acquiredQuantity = Σ net acquired quantity
acquisitionCost = Σ quote cost + applicable entry fee quote value
```

准确手续费模型由 05D/05F 定义。

---

# 24. Average Entry Price

必须基于同一 Position 已接受且已原子应用的规范 BUY Entry Fill。未完成金融应用的 Fill 不计入；重试同一 Fill 不重复计入。

定义两个分开可审计的精确累计量：

```text
GrossBuyQuoteAmount = Σ(canonical applied BUY Fill.price × Fill.quantity)
GrossTradedBuyBaseQuantity = Σ(canonical applied BUY Fill.quantity)
grossAverageEntryPrice = GrossBuyQuoteAmount / GrossTradedBuyBaseQuantity
```

每笔 Fill 的规范 `quoteAmount` 必须与精确的 `price × quantity` 一致。分子也可由已核验的原始 Fill `quoteAmount` 精确累计。`GrossTradedBuyBaseQuantity` 使用**交易的 gross 基础资产数量**，不能使用扣除 BUY Base Asset Fee 后的 `acquiredQuantity` 或 `remainingQuantity`。基础资产手续费只按 QSP-05D v1.1 §34 / QSP-05F v1.1 §11 改变实际净获得数量，并按已批准的权威 `feeQuoteValue` 进入经济成本；不改变本价格分母，也不在本价格分子重复计费。

## 24.1 Derived Price Division And Representation

上述两个累计量必须先精确加总，然后仅对所得**派生价格**执行除法。分母必须大于零，分子和每笔已应用 BUY `price`、`quantity` 必须大于零；非法输入阻断金融应用，不产生 OPEN Position 上空值或非正的平均价。

- 商为有限十进制时，保留**精确商**，不得强制补齐 scale。
- 商为无限十进制时，以 `MathContext(34, RoundingMode.HALF_EVEN)` 的**最终结果**为权威，即 **34 位有效十进制数字**，而不是 34 位小数。对正的精确商，令 `e = floor(log10(商))`；`33 - e` 仅为舍入前的候选小数 scale。求 `e` 必须用精确十进制/整数比较，不能用 `float` / `double` 或近似对数。若 `HALF_EVEN` 舍入进位跨越十进制数量级，最终表示须按 `MathContext(34, HALF_EVEN)` 调整 scale（例如由候选 33 调整为 32），不得无条件使用 `33 - e` 作为最终 scale。`e` 可为负，scale 也可为负。
- PostgreSQL `NUMERIC` 存储该策略的**数值**时不得再做第二次隐式舍入；数据库重读后不要求保留无经济意义的尾零文本形式，须可由精确累计事实确定性重算策略结果。不要把 QSP-05F v1.1 §16.1 的部分 SELL 成本分摊 scale 24 传播到本价格、Fill 数量、报价、手续费或资本账本。
- 每次多笔 Entry Fill 后，都从**精确累计分子及 gross 分母**重新计算，不得用旧的已舍入 `averageEntryPrice` 乘数量后再更新。重启或重复投递必须得到同一结果。

`averageEntryPrice` 是 Position 的**派生价格投影**，不是 Fill 原值、报价累计、手续费、Reservation、acquisitionCost、remainingCostBasis、realizedPnL 或任何 Portfolio 资本桶的计算权威。严禁从 `rounded averageEntryPrice × quantity` 反推上述经济量。开仓后 Position 的非空且正数平均价不变量继续成立。对外 `portfolio.api` / Position 查询或上下文须标明其派生性质；需要经济核算时使用独立的精确事实，不得以该投影代替。

精确的 `GrossBuyQuoteAmount` 与 `GrossTradedBuyBaseQuantity` 由 Portfolio 模块拥有并持久化或从可审计的规范已应用 Fill 集合确定性重建；若当前 Position 行缺少 gross 数量，可使用有界的 Portfolio-owned 累计记录，保持与 Fill 应用相同的原子事务、唯一身份和重启审计。Trading 只能经 `portfolio.api` 提供已持久化规范 Fill 事实及领取应用结果，不得直接操作 `portfolio.internal` 或自行维护第二个平均价权威。本修订不预设具体表结构，W06-B02 的最小实现须遵守这些边界。

## 24.2 Normative Vectors

| 精确 GrossBuyQuoteAmount | 精确 GrossTradedBuyBaseQuantity | 预期 averageEntryPrice | 必须验证 |
|---|---:|---:|---|
| `5` | `3` | `1.666666666666666666666666666666667` | 无限商，34 位有效数字，HALF_EVEN |
| `2` | `4` | `0.5` | 有限商精确表示，不强制补足 34 位 |
| `5E+40` | `3` | `1.666666666666666666666666666666667E+40` | 大数量级，有效位不是固定小数位；scale = -7 |
| `5E-40` | `3` | `1.666666666666666666666666666666667E-40` | 小数量级，不因固定小数位下溢；scale = 73 |
| `2000 USDT` | `0.020 BTC` gross，净获得 `0.01998 BTC` | `100000 USDT/BTC` | BUY Base Asset Fee 不把净获得量用作分母；经济成本另依权威费值 |

跨数量级进位的两笔零手续费 BUY Fill 规范向量：

```text
Fill A: price = 9.9999999999999999999999999999999999, quantity = 1
Fill B: price = 10, quantity = 2
GrossBuyQuoteAmount = 29.9999999999999999999999999999999999
GrossTradedBuyBaseQuantity = 3
exact ratio = 10 - 1 / (3 × 10^34)   // 无限十进制，舍入前 e = 0
averageEntryPrice = 10.00000000000000000000000000000000
BigDecimal.precision() = 34; BigDecimal.scale() = 32
```

该内存表示的数值为 `10`，候选 scale `33 - e = 33` 不能作为最终 scale；`MathContext(34, HALF_EVEN)` 进位后的 34 位有效数字表示使用 scale `32`。PostgreSQL 重读时可不保留这些尾零，但不得二次改变数值；从精确累计量重算必须得到相同的策略结果。

多笔及恢复向量：先应用 `(price=1, quantity=1)`、再应用 `(price=2, quantity=2)`，精确累计为 `5/3`；同一 Fill 再投递 100 次、重启后再投递，分子、分母、价格及经济效果均不变。再应用 `(price=1, quantity=1)` 时，精确累计为 `6/4 = 1.5`，不能把已舍入的 `5/3` 投影作为第三笔的计算输入。所有向量同时检查分子精确守恒，平均价舍入不得改变 `GrossBuyQuoteAmount`。

不要使用：

```text
requested order price
```

作为实际成交平均价。也不得将本派生平均价充当实际成本价格。

---

# 25. Fee-Aware Cost

Position 必须保留：

```text
entryFeeQuoteValue
acquisitionCost
```

因为：

```text
actual PnL
```

需要手续费。

如果 feeAsset 不是 quote currency，05D 负责保留原始 Fee 并提供 quote value。

---

# 26. Acquired vs Remaining Quantity

必须同时保存：

```text
acquiredQuantity
remainingQuantity
```

例如：

```text
acquired = 0.020 BTC
sold = 0.008 BTC
remaining = 0.012 BTC
```

不能只存一个：

```text
quantity
```

而无法审计原始规模。

---

# 27. Quantity Invariant

始终：

```text
0 <= remainingQuantity <= acquiredQuantity
```

正常 CLOSED：

```text
remainingQuantity = 0
```

---

# 28. Partial Exit Fill

例如 Position：

```text
remaining = 0.020 BTC
```

SELL Order 只成交：

```text
0.012 BTC
```

则：

```text
remaining = 0.008 BTC
state = PENDING_EXIT
```

或在退出 Order 已结束但仍有剩余时，根据 Trading orchestration 回到：

```text
OPEN / DEEP_HOLD
```

不得直接 CLOSED。

---

# 29. Exit Order Cancelled After Partial Fill

如果：

```text
SELL partially filled
→ remainder cancelled
```

且：

```text
remainingQuantity > 0
```

Position 必须恢复到可管理状态：

```text
OPEN
```

或：

```text
DEEP_HOLD
```

取决于之前的持有状态/策略。

---

# 30. Pre-Exit State

为正确恢复，可记录：

```text
preExitState
```

或由明确 Transition Context 决定。

不要取消 SELL 后一律回 OPEN，从而丢失 DEEP_HOLD 语义。

---

# 31. Independent Exit

`SELL_CANDIDATE` 到来后：

```text
for each open Position
→ resolve its StrategyVersion / ExitDefinition
→ calculate eligibility
→ SELL or HOLD independently
```

---

# 32. No Sell-All

禁止：

```text
if signal RED:
    sell exchange BTC balance
```

正确：

```text
Position A → SELL
Position B → HOLD
Position C → HOLD
```

---

# 33. Position Context

Strategy Runtime 使用：

```text
PositionContext
```

而不是可变 Position Aggregate。

建议：

```text
positionId
strategyVersionId
symbol
remainingQuantity
acquisitionCost
entryFeeQuoteValue
averageEntryPrice
openedAt
highestPrice
highestProfitRate
state
exitMode
```

---

# 34. Context Filtering

只把当前 Strategy Evaluation 有权管理的 Position 放入 Context。

例如默认 originating-version ownership 下：

```text
Strategy V2 evaluation
```

不应自动拿 V1 Position 按 V2 ExitDefinition 判断。

---

# 35. Cross-Version Signal Consideration

如果旧 Position 仍按 V1 管理，系统必须继续为 V1 提供其退出所需：

```text
Indicators
Signal
Exit evaluation
```

即使 V1 已不再接受新 Entry。

---

# 36. Entry Enabled vs Exit Management

这是重要区分。

一个 Retired/previous Champion Version 可以：

```text
entryEnabled = false
exitManagementRequired = true
```

只要仍有它创建的 Open Position。

不能 Retirement 后停止管理旧仓位。

---

# 37. Strategy Scheduling Implication

Strategy scheduler 必须考虑：

```text
current entry-active versions
+
versions owning open positions
```

而不是只运行当前 Champion。

具体 orchestration 可在 Strategy/Trading 集成阶段实现。

---

# 38. DEEP_HOLD Semantics

DEEP_HOLD 不是：

```text
ignore forever
```

而是：

```text
explicit Position state
```

每个新 Closed Kline 仍可以重新评估退出条件。

---

# 39. No Forced Stop Loss

V1 不要求：

```text
loss <= -X%
→ force close
```

未来通过新：

```text
ExitPolicy
```

扩展。

Position State Machine 不需要重构。

---

# 40. Highest Price

为了 Trailing Profit：

```text
highestPrice
```

需要跟踪 Position 打开后的最高可用估值价格。

V1 正式策略基于：

```text
accepted CLOSED Kline
```

更新。

---

# 41. Highest Profit Rate

可以保存：

```text
highestProfitRate
```

作为 Trailing Policy 所需状态。

必须使用统一 PnL/fee model。

05F 固化计算。

---

# 42. Monotonic Peak

正常：

```text
highestPrice
```

只能：

```text
stay same
or increase
```

`highestProfitRate` 同理。

不要因当前价格下降而降低历史 peak。

---

# 43. Peak Update Time

建议记录：

```text
highestPriceAt
highestProfitRateAt
```

便于审计 Trailing Exit。

---

# 44. OPENED Time

`openedAt` 推荐定义为：

```text
first successful entry Fill executedAt
```

而不是：

```text
BUY Decision time
Order submitted time
```

这样持有时间基于真实持仓开始。

---

# 45. CLOSED Time

`closedAt`：

```text
final exit Fill executedAt
```

或结算完成的明确业务时间。

V1 推荐：

```text
final exit Fill executedAt
```

`settledAt` 若未来需要可单独保存。

---

# 46. Holding Duration

概念：

```text
closedAt - openedAt
```

Open Position：

```text
valuationTime - openedAt
```

Runtime 不读取系统当前时间，使用 TimeContext。

---

# 47. Position and Capital

Entry Fill：

```text
CapitalReservation
→ consumed
→ Position acquisition cost
→ Portfolio positionCapital
```

Exit Fill：

```text
Position quantity decreases
```

最终关闭后资金：

```text
net sell proceeds
→ Portfolio availableCapital
```

并结算 Realized PnL。

05D/05F 负责精确公式。

---

# 48. Position Does Not Own Exchange Balance

Position 不直接：

```text
query Binance BTC balance
```

Account/Reconciliation 负责比较 Exchange facts。

---

# 49. Position Quantity vs Exchange Quantity

多个 Position：

```text
Σ remainingQuantity
```

应与 QSP 预期持仓一致。

Live Reconciliation 再与 Exchange Account 事实比较。

因为：

```text
fee asset
manual trades
rounding
dust
```

可能存在差异。

---

# 50. Dust

Exchange precision 可能导致：

```text
tiny unsellable remaining quantity
```

不能擅自：

```text
remainingQuantity = 0
```

05C/05D 应识别：

```text
POSITION_NOT_SELLABLE
INSUFFICIENT_ORDER_AMOUNT
```

后续可设计：

```text
DUST / residual handling
```

V1 Position 必须保留真实剩余数量。

---

# 51. Position State and Dust

V1 不增加复杂 `DUST` State。

如果存在不可卖余量：

```text
remainingQuantity > 0
```

Position 仍保持可审计的非 CLOSED 状态，并由 Eligibility/Operations 暴露原因。

后续真实需求出现再扩展。

---

# 52. Position Creation

推荐流程：

```text
BUY StrategyDecision
→ TradingIntent accepted
→ Capital reserved
→ allocate PositionId
→ PENDING_ENTRY
→ submit Order
```

Order 必须携带：

```text
positionId
```

---

# 53. Why Allocate Before Fill

这样：

```text
Order
Fill
CapitalReservation
StrategyDecision
```

从一开始都能关联到同一 Position identity。

如果 Order 永远无 Fill：

```text
Position → CANCELLED/FAILED
```

仍保留完整审计链。

---

# 54. Entry Idempotency

同一：

```text
TradingIntent
```

不能创建两个 Position。

建议唯一关联：

```text
entryTradingIntentId
```

或：

```text
entryOrder logical key
```

---

# 55. Exit Idempotency

同一个 Position 在：

```text
PENDING_EXIT
```

时，重复 SELL Decision/Event 不应再创建冲突退出流程。

05C TradeEligibility 必须检查：

```text
POSITION_NOT_SELLABLE / already exiting
```

---

# 56. Fill Idempotency

同一：

```text
fillId
```

重复消费：

不得重复增加：

```text
acquiredQuantity
```

也不得重复减少：

```text
remainingQuantity
```

---

# 57. Position Mutation Source

Position 只能通过明确业务操作变化，例如：

```text
applyEntryFill
markEntryCancelled
enterDeepHold
beginExit
applyExitFill
cancelExit
close
updatePeak
```

禁止 Public：

```text
setRemainingQuantity
setState
```

---

# 58. Domain Invariants

至少：

```text
acquiredQuantity >= 0
remainingQuantity >= 0
remainingQuantity <= acquiredQuantity
acquisitionCost >= 0
entryFeeQuoteValue >= 0
highestProfitRate does not decrease
CLOSED => remainingQuantity = 0
PENDING_ENTRY => no impossible exit
SELL target must match Position
symbol immutable
strategyVersionId immutable
portfolioId immutable
```

---

# 59. Invalid Transition

非法：

```text
CLOSED → OPEN
CANCELLED → OPEN
FAILED → OPEN
PENDING_ENTRY → PENDING_EXIT
```

除非明确业务事件支持。

Domain 必须拒绝。

---

# 60. State Transition Service

优先让：

```text
Position Aggregate
```

自身保护状态转换。

不要建立一个知道所有内部字段的万能：

```text
PositionStateService
```

---

# 61. Persistence Table

建议：

```text
position
```

字段：

```text
id UUID PK
portfolio_id UUID NOT NULL
strategy_version_id UUID NOT NULL
symbol VARCHAR NOT NULL
entry_trading_intent_id UUID NOT NULL
entry_order_id UUID NULL
acquired_quantity NUMERIC NOT NULL
remaining_quantity NUMERIC NOT NULL
acquisition_cost NUMERIC NOT NULL
entry_fee_quote_value NUMERIC NOT NULL
average_entry_price NUMERIC NULL
state VARCHAR NOT NULL
exit_mode VARCHAR NOT NULL
highest_price NUMERIC NULL
highest_price_at TIMESTAMPTZ NULL
highest_profit_rate NUMERIC NULL
highest_profit_rate_at TIMESTAMPTZ NULL
opened_at TIMESTAMPTZ NULL
closed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

---

# 62. Position Event History

V1 不要求完整 Event Sourcing。

但关键生命周期事实已经存在于：

```text
StrategyDecision
TradingIntent
Order
Fill
Position
```

如果需要额外状态审计，可以增加：

```text
position_state_history
```

但不要为“看起来完整”提前引入复杂 Event Store。

---

# 63. Unique Constraints

至少考虑：

```text
UNIQUE(entry_trading_intent_id)
```

确保一个 Entry Intent 一个 Position。

---

# 64. Optimistic Locking

使用：

```text
row_version
```

防止两个并发 Fill/Exit 更新互相覆盖。

但 Fill 幂等仍需独立唯一约束/处理。

---

# 65. Concurrency

可能并发：

```text
new Closed Kline peak update
exit Fill
duplicate Fill
exit cancellation
```

Position 更新必须事务化。

不要使用 last-write-wins 覆盖数量。

---

# 66. Repository Ownership

建议：

```text
portfolio.internal.persistence.JooqPositionRepository
```

只在 Portfolio 模块内部。

Trading 通过：

```text
portfolio.api
```

调用。

---

# 67. Public Commands

概念：

```text
CreatePendingPositionCommand
ApplyEntryFillCommand
CancelEntryCommand
EnterDeepHoldCommand
BeginPositionExitCommand
ApplyExitFillCommand
CancelPositionExitCommand
UpdatePositionPeakCommand
```

可以按实际代码风格优化。

---

# 68. Public Queries

至少：

```text
get Position
list Open Positions
list Positions by StrategyVersion
list Positions by Portfolio
list Positions by Symbol
list Positions by State
```

历史列表分页。

---

# 69. PositionContext Query

Strategy 模块需要一个明确 Public Query：

```text
get manageable PositionContexts
```

不要把 Position Entity 直接跨模块返回。

---

# 70. Manageable Positions

通常：

```text
OPEN
DEEP_HOLD
```

进入正常 Exit Evaluation。

```text
PENDING_EXIT
```

通常不再次产生 SELL。

```text
PENDING_ENTRY
```

不参与退出策略。

---

# 71. Retired Version Positions

查询必须能找到：

```text
Retired StrategyVersion
```

仍拥有的：

```text
OPEN / DEEP_HOLD
```

Position。

否则旧仓位会失去管理。

---

# 72. Position Valuation

Position 可以生成只读：

```text
PositionValuation
```

包括：

```text
marketPrice
marketValue
unrealizedPnL
unrealizedPnLRate
asOf
```

具体 PnL 公式由 05F。

不要把实时 valuation 反复覆盖 entry cost。

---

# 73. Position Snapshot

如需要 Research/UI，可以保存：

```text
PositionSnapshot
```

但 V1 不必每根 Kline为每个 Position 建大表，除非 Backtest/Research 确有需求。

优先：

```text
current Position
+ Portfolio Snapshot
+ Decision Evidence
```

---

# 74. Reconciliation

Live Reconciliation 至少需要：

```text
sum expected remaining quantities by asset/symbol
```

与 Exchange Account facts 对比。

但 Reconciliation 不允许直接重写 Position：

```text
to match Binance
```

---

# 75. Reconciliation Mismatch

出现差异：

```text
mark reconciliation not ready
block new Live BUY
surface discrepancy
```

需要人工/明确恢复策略。

禁止：

```text
exchange says less BTC
→ randomly reduce Position A
```

---

# 76. Manual Exchange Activity

如果用户在 Binance 外部手动卖掉 BTC：

QSP 不能知道应减少哪个 Position。

因此必须：

```text
detect discrepancy
stop unsafe new actions
require reconciliation policy
```

而不是猜测。

---

# 77. Position Close

只有当：

```text
remainingQuantity == 0
```

且退出 Fill 已被接受处理后：

```text
state = CLOSED
closedAt = final exit fill time
```

---

# 78. Settlement

Position CLOSED 后，05F/Portfolio 完成：

```text
realized PnL
capital release/recovery
```

如果实现需要区分：

```text
CLOSED
SETTLED
```

可以在后续增加。

V1 优先避免重复状态；结算必须在事务/幂等流程中保证。

---

# 79. Partial Close PnL

部分卖出时：

```text
realized PnL
```

如何确认成本分配由 05F 定义。

Position 模型必须保留足够：

```text
acquiredQuantity
remainingQuantity
cost basis
fills
```

支持正确计算。

---

# 80. PositionLot

V1 不建立复杂：

```text
PositionLot
```

因为当前一个 Position 对应一个 Entry Intent，可由多个 Entry Fills 聚合。

未来如果支持：

```text
scale-in
merge
transfer
```

再引入 PositionLot。

---

# 81. No Position Merge

V1 不自动把：

```text
Position A
Position B
```

合并，即使：

```text
same symbol
same StrategyVersion
```

独立 Position 是用户明确要求的核心语义。

---

# 82. No Position Split

V1 不提供人为拆仓功能。

Partial Exit 只是：

```text
same Position remaining quantity reduced
```

不是自动生成新 Position。

---

# 83. Max Active Positions

Position 模块提供：

```text
activePositionCount
```

供 Portfolio/Eligibility 使用。

最终：

```text
maxActivePositions
```

检查由 05C。

---

# 84. What Counts Active

V1 推荐：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
```

占用 Position slot。

```text
CLOSED
CANCELLED
FAILED
```

不占用。

这样并发 Entry 不会突破最大仓位数。

---

# 85. Reservation + Slot Race

两个 BUY 同时发生时，除了资金，还必须防止：

```text
activePositionCount = 9
max = 10
```

两个同时创建导致 11。

05C/Position creation 需要事务级 slot protection。

本规格要求 Position 状态提供正确计数语义。

---

# 86. Time Semantics

区分：

```text
createdAt
openedAt
closedAt
highestPriceAt
updatedAt
```

Exchange Fill 的：

```text
executedAt
```

是事实时间。

Application Processing Time 使用：

```text
QspClock
```

---

# 87. Financial Precision

所有：

```text
quantity
price
cost
fee quote value
profit rate
```

使用：

```text
BigDecimal
NUMERIC
```

禁止 double/float。

---

# 88. Quantity Scale

不要把 BTC 固定：

```text
8 decimals
```

Domain 保存足够精度。

最终 Exchange quantity normalization 属于 Execution Gateway/Trading。

---

# 89. Exchange Filters

Position 不负责：

```text
stepSize
minQty
minNotional
tickSize
```

这些由 05C/Execution 处理。

Position 只保存实际 Fill 后的真实数量。

---

# 90. Error Codes

建议：

```text
POSITION_NOT_FOUND
POSITION_ALREADY_EXISTS
POSITION_NOT_OPEN
POSITION_ALREADY_CLOSED
POSITION_ALREADY_EXITING
POSITION_INVALID_TRANSITION
POSITION_QUANTITY_EXCEEDED
POSITION_FILL_ALREADY_APPLIED
POSITION_STRATEGY_VERSION_MISMATCH
POSITION_SYMBOL_MISMATCH
POSITION_INVARIANT_VIOLATION
```

---

# 91. Expected vs System Failure

例如：

```text
SELL while PENDING_EXIT
```

是业务拒绝。

```text
remainingQuantity < 0
```

是 invariant violation。

两者不要混淆。

---

# 92. Events

可发布：

```text
PositionCreatedEvent
PositionOpenedEvent
PositionDeepHoldEnteredEvent
PositionExitStartedEvent
PositionQuantityChangedEvent
PositionClosedEvent
```

事件最小化。

---

# 93. Event Consumer Idempotency

下游：

```text
Research
UI Projection
Portfolio Snapshot
```

按 at-least-once 消费。

不能假设 Position Event exactly-once。

---

# 94. Frontend

Positions 页面至少展示：

```text
Position ID
Strategy Version
Symbol
State
Entry Time
Average Entry Price
Acquired Quantity
Remaining Quantity
Acquisition Cost
Entry Fees
Current Valuation
Unrealized PnL
Highest Profit Rate
Exit Mode
Holding Duration
```

---

# 95. UI Must Not Aggregate Away Identity

可以提供：

```text
BTC total quantity
```

汇总视图。

但必须能展开看到每个独立 Position。

不能只显示：

```text
BTC Position
```

一个合并行。

---

# 96. Decision Navigation

Position 详情应能导航：

```text
Entry StrategyDecision
Entry TradingIntent
Entry Order/Fills
Exit Decisions
Exit Order/Fills
StrategyVersion
```

形成完整审计链。

---

# 97. Unit Tests: Lifecycle

至少：

```text
create PENDING_ENTRY
first Fill → OPEN
multiple entry fills aggregate
entry cancelled no Fill → CANCELLED
OPEN → DEEP_HOLD
DEEP_HOLD → OPEN
OPEN → PENDING_EXIT
partial exit remains quantity
full exit → CLOSED
cancel partial exit → prior manageable state
```

---

# 98. Unit Tests: Invariants

至少：

```text
remaining > acquired rejected
negative quantity rejected
CLOSED with remaining > 0 rejected
closed position cannot reopen
strategyVersion cannot change
symbol cannot change
peak cannot decrease
```

---

# 99. Entry Fill Idempotency Test

同一 Fill 两次：

```text
acquiredQuantity changes once
acquisitionCost changes once
```

---

# 100. Exit Fill Idempotency Test

同一 SELL Fill 两次：

```text
remainingQuantity decreases once
```

---

# 101. Independent Position Test

创建：

```text
Position A
Position B
Position C
```

同 Symbol。

断言：

```text
different entry prices
different cost
different strategy version possible
different state
different exit result
```

互不覆盖。

---

# 102. Multi-Position Exit Test

Signal：

```text
SELL_CANDIDATE
```

结果：

```text
A → SELL
B → HOLD
C → HOLD
```

只有 A 进入：

```text
PENDING_EXIT
```

B/C 保持原状态。

---

# 103. Promotion Test

```text
Position A owned by V1
V2 becomes Champion
```

断言：

```text
A.strategyVersionId == V1
A ExitDefinition remains V1
```

---

# 104. Retired Version Management Test

V1 Retired，但有 OPEN Position。

断言系统仍能：

```text
resolve V1
build its exit evaluation
manage Position
```

但不允许 V1 新 Entry。

---

# 105. Partial Exit Test

```text
remaining 0.020
exit Fill 0.012
```

结果：

```text
remaining 0.008
not CLOSED
```

---

# 106. Concurrent Fill Test

两个不同 Fill 并发到达。

最终：

```text
both applied exactly once
quantity correct
row_version consistent
```

---

# 107. Persistence Integration Tests

使用 PostgreSQL Testcontainers：

```text
Flyway
jOOQ mapping
unique entry intent
BigDecimal precision
optimistic locking
state persistence
queries
```

---

# 108. Restart Test

Position：

```text
PENDING_EXIT
remaining = 0.008
```

应用重启后必须从 PostgreSQL 恢复同一事实。

不能因为内存丢失变回 OPEN/full quantity。

---

# 109. Implementation Tasks

## Task 1 — Define Position Aggregate

实现：

```text
Position
PositionId
PositionState
```

## Task 2 — Define Lifecycle

实现明确 Transition，不提供通用 `setState`。

## Task 3 — Implement Entry Fill Aggregation

支持：

```text
multiple fills
partial fill
average entry
cost accumulation
```

## Task 4 — Implement Exit Quantity Handling

支持：

```text
partial exit
full exit
cancelled remainder
```

## Task 5 — Implement StrategyVersion Ownership

Position 永久绑定 originating version。

## Task 6 — Implement Peak Tracking

支持：

```text
highestPrice
highestProfitRate
```

单调更新。

## Task 7 — Implement Persistence

Flyway + jOOQ `position`。

## Task 8 — Implement Idempotent Fill Application

重复 Fill 不重复修改 Position。

## Task 9 — Implement Public API / Queries

供 Strategy、Trading、Portfolio UI 使用。

## Task 10 — Add Tests

覆盖：

```text
lifecycle
invariants
independent positions
partial fills
promotion
retired-version management
concurrency
restart
```

---

# 110. Acceptance Criteria

完成本规格后必须满足：

1. Exchange Balance 与 QSP Position 明确分离。
2. 同 Symbol 支持多个独立 Position。
3. Position 有稳定 UUID。
4. Position 绑定 Portfolio。
5. Position 绑定 originating StrategyVersion。
6. StrategyVersionId 生命周期中不可变。
7. Champion Promotion 不改变已有 Position Version。
8. Position 默认使用 originating Version ExitDefinition。
9. 支持 PENDING_ENTRY。
10. 支持 OPEN。
11. 支持 DEEP_HOLD。
12. 支持 PENDING_EXIT。
13. 支持 CLOSED。
14. 支持 CANCELLED/FAILED 的 Entry 终态。
15. 不把 Order PARTIALLY_FILLED 机械复制为 Position State。
16. 首个 Entry Fill 可使 Position OPEN。
17. Partial Entry Fill 不丢失 Position。
18. Multiple Entry Fills 可聚合。
19. Average Entry Price 基于 Fill。
20. Acquisition Cost 保留 Fee 影响。
21. acquiredQuantity 与 remainingQuantity 分离。
22. remainingQuantity 不超过 acquiredQuantity。
23. Partial Exit 正确减少 remainingQuantity。
24. Partial Exit 不错误 CLOSED。
25. Full Exit 才 CLOSED。
26. Exit Cancel 后可恢复正确可管理状态。
27. SELL/HOLD 按 Position 独立决策。
28. 禁止 RED Signal 直接卖全部 Exchange BTC。
29. DEEP_HOLD 仍参与估值和后续退出评估。
30. V1 不强制 Stop Loss。
31. highestPrice 单调。
32. highestProfitRate 单调。
33. openedAt 基于首个 Entry Fill。
34. closedAt 基于最终 Exit Fill。
35. Position 不查询 Binance。
36. Position 不负责 Exchange Filters。
37. 不可卖 Dust 不被伪造成 quantity=0。
38. 一个 Entry TradingIntent 最多一个 Position。
39. 重复 Entry Fill 不重复增加数量。
40. 重复 Exit Fill 不重复减少数量。
41. PENDING_EXIT 防止重复退出流程。
42. Position 不提供公共任意 setState/setQuantity。
43. 非法 State Transition 被拒绝。
44. Active Position Count 包含未完成 Entry/Exit。
45. Retired Version 有旧仓位时仍可运行 Exit Management。
46. Retired Version 不接受新 Entry。
47. Position 使用 BigDecimal/NUMERIC。
48. Position Repository 属于 Portfolio internal。
49. Trading 不直接访问 Position Repository。
50. Query API 返回只读 View/Context。
51. Position 列表分页。
52. UI 可区分每个独立 Position。
53. Multi-Position Exit Test 通过。
54. Promotion Ownership Test 通过。
55. Retired Version Management Test 通过。
56. Partial Fill Tests 通过。
57. Fill Idempotency Tests 通过。
58. Concurrent Fill Test 通过。
59. PostgreSQL Restart/Persistence Test 通过。
60. Spring Modulith Architecture Test 继续通过。
61. `mvn test` / `mvn verify` 通过。

---

# 111. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Position aggregate:
- ...

Lifecycle:
- ...

Entry fill handling:
- ...

Exit fill handling:
- ...

StrategyVersion ownership:
- ...

Deep hold:
- ...

Peak tracking:
- ...

Persistence:
- ...

Idempotency / concurrency:
- ...

Public API:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-05C:
- TradingIntent
- TradeEligibility
- position-slot eligibility

Deferred to QSP-05D:
- Order / Fill authoritative model
- fee asset conversion

Deferred to QSP-05E:
- Paper execution behavior

Deferred to QSP-05F:
- exact acquisition cost / PnL
- profit eligibility
- trailing exit formula

TODO:
- ...

Blockers:
- ...
```

---

# 112. Final Constraint

QSP 必须始终把：

```text
Exchange Asset Balance
```

和：

```text
QSP Independent Positions
```

视为两个不同层次。

正确模型：

```text
One Exchange BTC Balance
        ↓ reconciliation
Many QSP Positions
├── Position A → own cost / fee / strategy version / exit
├── Position B → own cost / fee / strategy version / exit
└── Position C → own cost / fee / strategy version / exit
```

因此：

```text
SELL_CANDIDATE
```

必须变成：

```text
evaluate Position A
evaluate Position B
evaluate Position C
```

而不是：

```text
sell all BTC
```

Position 的身份、成本、剩余数量和 originating StrategyVersion 一旦建立，就必须持续可追踪直到真正关闭。

这是后续独立盈亏、Profit Exit、Paper/Backtest 与 Live reconciliation 能保持一致的核心基础。
