# QSP-05D Order、Fill 与手续费模型 v1.1

> **Project**: Quant Strategy Platform（QSP）
> **Module**: `trading`
> **Capability**: Order / Fill / Fee / Execution Reconciliation
> **Backend**: `unx`
> **Java Package**: `com.qsp.trading`
> **Document Version**: v1.1
> **Revision scope**: SPEC-M4-FIN-01 / Issue #36；仅修订 SELL 基础资产手续费的应用边界与不可变 Fill 的后续手续费估值证据。v1.0 保留为历史版本；未列明的条款和身份语义不变。
> **Document Type**: Codex Development Specification
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的正式执行事实模型：

```text
ExecutionRequest
→ Order
→ Fill(s)
→ Fee(s)
→ Position / Portfolio accounting
```

核心原则：

> **Order 是执行请求及交易所订单状态；Fill 才是实际成交事实。**

因此任何权威的：

```text
quantity
cost
proceeds
fee
PnL
Position quantity
```

最终必须基于 Fill，而不是 Order Request。

---

# 2. Fundamental Separation

必须保持：

```text
TradingIntent
≠
ExecutionRequest
≠
Order
≠
Fill
≠
Position
```

示例：

```text
requested BUY = 2000 USDT
actual fills = 1987.43 USDT
fee = 1.98743 USDT
```

Position 成本必须使用实际 Fill/Fee。

---

# 3. Scope

本规格包含：

```text
Order identity
clientOrderId
exchangeOrderId
Order lifecycle
Fill identity
multiple fills
partial fills
fee asset
fee quote conversion
execution timestamps
idempotency
exchange update ordering
reconciliation
persistence
events
queries
tests
```

---

# 4. Non-Goals

本规格不定义：

```text
Binance private REST/WebSocket implementation details
Paper fill pricing model
Backtest slippage model
final profit-exit formulas
```

分别进入：

```text
05E
05F
06B
Live execution specs
```

---

# 5. Order Model

建议：

```text
Order
├── orderId
├── tradingIntentId
├── executionRequestId
├── positionId
├── portfolioId
├── strategyVersionId
├── symbol
├── side
├── orderType
├── requestedQuantity
├── requestedQuoteAmount
├── normalizedQuantity
├── normalizedPrice nullable
├── clientOrderId
├── exchangeOrderId nullable
├── status
├── executedQuantity
├── cumulativeQuoteAmount
├── createdAt
├── submittedAt
├── lastExchangeUpdateAt
├── completedAt
└── rowVersion
```

---

# 6. QSP Order ID

使用：

```text
UUID orderId
```

它是 QSP 内部身份。

不要使用 Binance `orderId` 作为数据库主键。

---

# 7. Client Order ID

必须生成稳定：

```text
clientOrderId
```

用于：

```text
submission idempotency
recovery
exchange reconciliation
```

---

# 8. Client Order ID Stability

同一个：

```text
ExecutionRequest
```

发生网络超时后 retry：

必须继续使用同一逻辑：

```text
clientOrderId
```

不能每次重试生成新 ID，否则可能重复下单。

---

# 9. Client Order ID Format

格式必须：

```text
deterministic enough
exchange-length-safe
character-set-safe
```

建议由：

```text
ExecutionRequest ID / stable business key
```

派生并编码。

具体 Binance 长度限制在 Binance Adapter 中校验。

Domain 不硬编码 Binance 前缀。

---

# 10. Exchange Order ID

`exchangeOrderId`：

```text
nullable before exchange acknowledgement
```

收到交易所确认后保存。

它不是 QSP 业务幂等键。

---

# 11. Side

V1：

```text
BUY
SELL
```

来源：

```text
OPEN_POSITION → BUY
CLOSE_POSITION → SELL
```

---

# 12. Order Type

至少建模：

```text
MARKET
LIMIT
```

V1 实际策略可先主要使用 MARKET。

不要把 Domain 写死成 Binance Market Order DTO。

---

# 13. Requested vs Normalized

必须区分：

```text
requestedQuantity
requestedQuoteAmount
```

和：

```text
normalizedQuantity
normalizedPrice
```

因为 Exchange Rules 可能改变最终提交参数。

---

# 14. Order Status

QSP Canonical Status 建议：

```text
CREATED
SUBMITTING
SUBMITTED
PARTIALLY_FILLED
FILLED
CANCEL_PENDING
CANCELLED
REJECTED
EXPIRED
FAILED
UNKNOWN
```

---

# 15. UNKNOWN

`UNKNOWN` 用于：

> 本地无法确定交易所是否已接受订单。

典型：

```text
request timeout
connection lost after submission
```

此时绝不能直接 retry 新 clientOrderId。

必须先 reconciliation/query by clientOrderId。

---

# 16. FAILED vs REJECTED

```text
REJECTED
```

表示交易所明确拒绝。

```text
FAILED
```

表示本地执行流程发生不可恢复失败，但不能用于掩盖未知 Exchange 状态。

若状态不确定：

```text
UNKNOWN
```

---

# 17. Terminal Status

通常：

```text
FILLED
CANCELLED
REJECTED
EXPIRED
FAILED
```

是终态。

但 `FAILED` 仅在确定没有潜在活动 Exchange Order 时使用。

---

# 18. State Transition

典型：

```text
CREATED
→ SUBMITTING
→ SUBMITTED
→ PARTIALLY_FILLED
→ FILLED
```

取消：

```text
SUBMITTED/PARTIALLY_FILLED
→ CANCEL_PENDING
→ CANCELLED
```

拒绝：

```text
SUBMITTING
→ REJECTED
```

不确定：

```text
SUBMITTING
→ UNKNOWN
→ reconciliation
→ SUBMITTED / FILLED / REJECTED / CANCELLED
```

---

# 19. No Blind Retry

如果：

```text
HTTP timeout
```

不能推断：

```text
order not created
```

必须：

```text
query/reconcile using clientOrderId
```

避免重复真实订单。

---

# 20. Fill Model

建议：

```text
Fill
├── fillId
├── orderId
├── exchangeTradeId nullable
├── symbol
├── side
├── quantity
├── price
├── quoteAmount
├── feeAmount
├── feeAsset
├── feeQuoteValue
├── feeConversion
├── executedAt
├── receivedAt
└── source
```

---

# 21. Fill Is Immutable Fact

Fill 一旦接受：

```text
quantity
price
feeAmount
feeAsset
executedAt
```

不可修改。

如果 Exchange 后续提供更完整的 fee quote conversion，可通过明确 enrichment/revision 机制，不得静默改成交事实。

---

# 22. Fill Identity

Live 优先使用：

```text
exchange trade ID
```

结合：

```text
exchange + symbol/order
```

形成稳定唯一键。

Paper/Backtest 使用模拟执行器产生稳定：

```text
fillId
```

---

# 23. Fill Idempotency

同一 Exchange Fill 重复到达：

```text
one persisted Fill
one Position mutation
one Portfolio mutation
```

数据库唯一约束必须是最终防线。

---

# 24. Multiple Fills

一个 Order：

```text
0..N Fills
```

例如：

```text
Order BUY 0.02 BTC

Fill 1 0.005
Fill 2 0.010
Fill 3 0.005
```

Order 状态由累计成交事实推进。

---

# 25. Executed Quantity

权威：

```text
executedQuantity = Σ accepted Fill.quantity
```

Exchange Order Update 中的 cumulative quantity 可用于 reconciliation。

不要让两个独立来源无规则地覆盖。

---

# 26. Cumulative Quote Amount

概念：

```text
Σ Fill.quoteAmount
```

其中：

```text
quoteAmount = quantity × price
```

若 Exchange 提供 authoritative quote amount，应保存/校验其一致性。

---

# 27. Fee Model

手续费必须保留三个层次：

```text
feeAmount
feeAsset
feeQuoteValue
```

---

# 28. Why Fee Asset Matters

Binance Spot fee 可能是：

```text
USDT
BTC
BNB
```

因此不能只保存：

```text
fee = 1.2
```

必须知道资产。

---

# 29. Fee Quote Value

QSP PnL 使用统一 quote/accounting currency 时，需要：

```text
feeQuoteValue
```

例如：

```text
0.00001 BTC fee
```

需要转换成对应时点的 USDT value。

---

# 30. Fee Conversion

建议：

```text
FeeConversion
├── originalAsset
├── originalAmount
├── quoteAsset
├── conversionRate
├── quoteValue
├── conversionTime
├── source
└── status
```

---

# 31. Fee Conversion Status

建议：

```text
DIRECT
CONVERTED
PENDING
UNAVAILABLE
```

如果 feeAsset 本身就是 quote asset：

```text
DIRECT
```

---

# 32. Fee Conversion Timing

应尽量使用接近：

```text
Fill.executedAt
```

的可审计转换价格。

不要用“今天当前价格”重算昨天手续费并覆盖历史结果。

---

# 33. Fee Conversion Pending

如果 Fill 已到但 feeQuoteValue 暂时无法可靠计算：

必须保留：

```text
feeAmount
feeAsset
status=PENDING
```

并阻止依赖最终净 PnL 的结算成为“权威完成”，直到依照本节的权威估值证据完成 valuation。`UNAVAILABLE` 同样不得被解释为零手续费或最终结算。不得使用未经正式批准的 fallback policy。

## 33.1 Append-only FeeValuationEvidence（SPEC-M4-FIN-01 G3）

已接收的 V015 `fill_record` 永久不可变，包括原始 `feeAmount`、`feeAsset`、`feeQuoteValue`、`feeConversionStatus`、`executedAt`、`receivedAt` 和来源身份。后续估值必须写入独立、只追加的 `FeeValuationEvidence`；不得 `UPDATE` / `DELETE` Fill 或已接收证据。

每条证据必须携带：规范 `fillId`；唯一 `evidenceId` 和由可信签发方限定的稳定来源证据键；签发方身份与 authority type；原始 `feeAmount` / `feeAsset`；Position/Portfolio 使用的 accounting currency；`DIRECT` 或 `CONVERTED`；转换率、`feeQuoteValue`、转换来源和 `conversionAsOf`；证据来源事实时间、`recordedAt`；以及与原 Fill 和前置证据的审计关联。原始手续费、币种和 Fill 身份必须与不可变 Fill 精确一致。`DIRECT` 必须满足手续费币种等于 accounting currency、`feeQuoteValue = feeAmount` 且不需转换率；`CONVERTED` 必须满足币种不同、正转换率与 `feeQuoteValue = feeAmount × conversionRate`。转换时间必须来自可审计的执行上下文，不能用当前市场价重算旧 Fill。

信任边界由受控适配器明确授权：M4 只允许显式注入且可审计的 Paper/Backtest/Shadow/Experiment fixture authority；未来 LIVE issuer 必须另行审批并具备真实来源证明。调用者自称权威或仅提供非空价格，不构成授权。相同 `evidenceId` / 来源证据键且全部规范内容相同的重复投递返回原证据，不产生第二次应用；同键异内容、无权威来源、与原 Fill 不符或对同一 Fill 给出矛盾有效估值，都必须 fail closed，原记录保持不变。

一个 Fill 在首次经济应用前最多有一个被验证的有效估值；有效选择为首个经授权且完整验证、持久化成功的证据，不以最新 `recordedAt` 覆盖。应用标记必须记录使用的 `evidenceId`。经济应用后到达的不同估值不得替换已用估值或静默重算 Position/Portfolio；更正需另行批准的调整/事故账务流程。无有效证据时保持 `PENDING_FEE_VALUATION` / `UNAVAILABLE`、未应用和非 READY；Order `FILLED` 或 reconciliation `MATCHED` 不证明手续费经济结算完整。本节只定义未来前向迁移的契约，不授权本规格 PR 创建表、价格查询或真实转换服务。

---

# 34. BUY Fee in Base Asset

若 BUY：

```text
gross acquired = 0.020 BTC
fee = 0.00002 BTC
```

实际可归属 Position 的 base quantity 可能：

```text
0.01998 BTC
```

05F/Position integration 必须采用明确规则。

不能同时：

```text
quantity = gross
```

又忽略 base-asset fee。

---

# 35. SELL Fee in Quote Asset

例如：

```text
sell proceeds = 2100 USDT
fee = 2.1 USDT
```

净收入：

```text
2097.9 USDT
```

最终公式由 05F 固化。

---

# 36. SELL Fee in Base Asset

如果 Exchange 支持/返回 base asset fee，必须保留原始事实，并正确反映实际资产减少量。

不能假设所有 SELL fee 都是 USDT。

`Fill.quantity` 是可信来源报告的实际交易基础资产数量，不是扣手续费后的净资产减少量。若可信来源另行证明 `feeAmount` 从被交易的基础资产额外扣除，该扣减是独立资产事实，不能伪装为第二笔交易 Fill，也不能加到 Order 的已交易 `executedQuantity`。`feeQuoteValue` 是经济估值，不自动证明资产扣费归属。

SPEC-M4-FIN-01 G2 的 M4-W06-B02 临时规则：任何 SELL Fill 的手续费币种等于被交易基础资产时，原始 Fill 可持久化，但金融应用必须返回 `FINANCIAL_APPLICATION_BLOCKED / PENDING_AUTHORITY`。不得改变 Position/Portfolio、释放成本、结算资金、计入已实现 PnL、标记 APPLIED/READY 或伪造 CLOSED。重复应用仍保持阻断且无经济效果；即使 `feeQuoteValue` 已有权威值，也不解除阻断。不得猜测 fee 已包含在 `Fill.quantity` 中还是额外扣除。

未来独立审查的规则必须证明扣费范围，才可定义 `tradeQty + additionalBaseFeeQty` 的真实资产处置、对应成本释放、真实 quote 收入与手续费估值和资本/PnL 转移。此处不批准该算法。BUY 基础资产手续费仍按 §34 的净获得数量与独立经济估值处理，不受 SELL 阻断扩张影响。

---

# 37. BNB Fee

若：

```text
feeAsset = BNB
```

必须保存：

```text
BNB amount
BNB→USDT quote value
conversion source/time
```

这样真实 PnL 才可审计。

---

# 38. Financial Precision

全部：

```text
quantity
price
quoteAmount
feeAmount
feeQuoteValue
```

使用：

```text
BigDecimal
NUMERIC
```

禁止 double/float。

---

# 39. Fill Time

`executedAt`：

```text
Exchange fact time
```

`receivedAt`：

```text
QSP processing time
```

必须分离。

---

# 40. Order Time

区分：

```text
createdAt
submittedAt
lastExchangeUpdateAt
completedAt
```

不要只保存一个 timestamp。

---

# 41. Execution Gateway Boundary

统一接口：

```java
public interface ExecutionGateway {
    ExecutionResult execute(ExecutionRequest request);
}
```

实现：

```text
BinanceExecutionGateway
PaperExecutionGateway
BacktestExecutionGateway
ShadowExecutionGateway
```

---

# 42. ExecutionResult

它只表示一次执行调用结果，例如：

```text
ACKNOWLEDGED
REJECTED
UNKNOWN
```

不要要求同步调用直接返回最终 Fill。

真实 Exchange Order 可能异步成交。

---

# 43. Async Updates

Live 模式需要支持：

```text
submit response
order update
fill/trade update
REST reconciliation
```

这些可能：

```text
duplicate
out of order
delayed
```

Domain/Application 必须容忍。

---

# 44. Canonicalization

Binance：

```text
NEW
PARTIALLY_FILLED
FILLED
CANCELED
REJECTED
EXPIRED
```

等状态必须在 Adapter 中转换为 QSP Canonical OrderStatus。

Binance DTO 不得进入 Domain。

---

# 45. Order Update Identity

每个 Exchange update 应带：

```text
exchange event/update time
```

如果可获得，还应保存：

```text
sequence/update identifier
```

用于识别 stale update。

---

# 46. Out-of-Order Update

例如先收到：

```text
FILLED
```

后收到旧：

```text
PARTIALLY_FILLED
```

不得把 Order 从 FILLED 回退。

Order state 必须具有单调/合法 Transition 保护。

---

# 47. Fill Before Order Ack

系统必须容忍：

```text
Fill arrives
before local SUBMITTED state persisted
```

通过：

```text
clientOrderId
exchangeOrderId
```

关联并恢复。

不能丢 Fill。

---

# 48. Order Ack Without Fill

Order：

```text
SUBMITTED
```

不代表成交。

Position 数量不能因此增加。

---

# 49. FILLED Status Without Local Fill Detail

如果 Exchange Order Query 显示：

```text
FILLED
```

但本地缺少 Fill records：

不能直接凭 Order cumulative totals伪造完整 fee details。

进入：

```text
reconciliation
```

补取 Trade/Fill facts。

---

# 50. Reconciliation Principle

必须能够从 Exchange 查询：

```text
order by clientOrderId/exchangeOrderId
trade/fill history
```

并恢复本地：

```text
Order
Fill
```

事实。

---

# 51. Reconciliation Is Idempotent

重复执行：

```text
same exchange order/trades
```

最终本地状态相同。

不能重复记 Fill/fee/Position quantity。

---

# 52. Submission Crash Scenario

关键场景：

```text
1. QSP sends order
2. Exchange accepts
3. QSP crashes before saving response
```

重启后必须通过：

```text
stable clientOrderId
```

查到订单。

禁止重新生成新 clientOrderId 再提交。

---

# 53. Local Persist Before Submit

推荐：

```text
persist Order CREATED
persist stable clientOrderId
commit
→ submit to Exchange
```

这样 crash 后有恢复锚点。

---

# 54. SUBMITTING

提交前：

```text
CREATED → SUBMITTING
```

持久化。

然后调用外部 Exchange。

外部调用不得包在长时间数据库事务里锁住关键资源。

---

# 55. External Call Transaction Boundary

禁止：

```text
open DB transaction
→ lock portfolio
→ call Binance over network
→ wait
→ commit
```

应拆成可恢复状态机。

---

# 56. Submission Flow

推荐：

```text
ExecutionRequest
→ create durable Order(CREATED)
→ mark SUBMITTING
→ call gateway
→ persist ACK/REJECT/UNKNOWN
→ async reconcile fills
```

---

# 57. Order Rejection

Exchange 明确 REJECTED：

```text
Order = REJECTED
```

BUY：

```text
release unused capital reservation
cancel PENDING_ENTRY Position if no Fill
```

SELL：

```text
restore Position from PENDING_EXIT
```

具体 orchestration 必须幂等。

---

# 58. Order Cancellation

Cancel request 与 Cancel confirmation 分离：

```text
CANCEL_PENDING
→ CANCELLED
```

不能发出 cancel 请求就立即假设已取消。

---

# 59. Partial Fill + Cancel

BUY：

```text
some Fill
remainder CANCELLED
```

结果：

```text
Position remains OPEN with filled quantity
unused reservation released
```

SELL：

```text
some Fill
remainder CANCELLED
```

结果：

```text
Position remains with remainingQuantity > 0
returns to manageable state
```

---

# 60. Fill Application Ordering

每个 accepted Fill 触发：

```text
persist Fill
→ update Order aggregates
→ update Position
→ update Portfolio reservation/accounting
```

必须保证可恢复和幂等。

---

# 61. Atomicity Across Modules

QSP 是 Modular Monolith。

可以通过公开 Application Facade 进行同数据库事务编排，但禁止跨模块访问 private repository。

如果采用事件式更新，则必须：

```text
at-least-once
idempotent
recoverable
```

并确保不会长期出现资金/数量双记。

---

# 62. Fill Applied Marker

建议建立明确消费记录或通过 Fill 唯一性确保：

```text
one Fill
→ Position applied once
→ Portfolio applied once
```

不要仅靠日志判断。

---

# 63. Order Aggregate vs Fill Repository

Order 可以保存：

```text
executedQuantity
cumulativeQuoteAmount
```

作为快速查询聚合。

权威成交明细仍是：

```text
Fill rows
```

两者必须可 reconciliation。

---

# 64. Persistence Tables

建议：

```text
order_record
fill_record
```

可选：

```text
fee_conversion
```

若 FeeConversion 内嵌 Fill JSON/columns 足够，V1 不必单独建表。

此可选 `fee_conversion` 指原始 Fill 接收时已具备的转换字段；**不**替代 §33.1 对原始 `PENDING` / `UNAVAILABLE` 后续估值所要求的独立、只追加 `FeeValuationEvidence`。后者只可由后续受控前向迁移实现，V015 原始 Fill 不得更改。

---

# 65. order_record Table

建议字段：

```text
id UUID PK
trading_intent_id UUID NOT NULL
execution_request_id UUID NOT NULL
position_id UUID NOT NULL
portfolio_id UUID NOT NULL
strategy_version_id UUID NOT NULL
symbol VARCHAR NOT NULL
side VARCHAR NOT NULL
order_type VARCHAR NOT NULL
requested_quantity NUMERIC NULL
requested_quote_amount NUMERIC NULL
normalized_quantity NUMERIC NULL
normalized_price NUMERIC NULL
client_order_id VARCHAR NOT NULL
exchange_order_id VARCHAR NULL
status VARCHAR NOT NULL
executed_quantity NUMERIC NOT NULL
cumulative_quote_amount NUMERIC NOT NULL
submitted_at TIMESTAMPTZ NULL
last_exchange_update_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

---

# 66. Order Constraints

至少：

```text
UNIQUE(execution_request_id)
UNIQUE(client_order_id)
```

Exchange order ID 唯一性应考虑：

```text
exchange/account/symbol scope
```

不要错误假设全世界全局唯一。

---

# 67. fill_record Table

建议：

```text
id UUID PK
order_id UUID NOT NULL
exchange_trade_id VARCHAR NULL
symbol VARCHAR NOT NULL
side VARCHAR NOT NULL
quantity NUMERIC NOT NULL
price NUMERIC NOT NULL
quote_amount NUMERIC NOT NULL
fee_amount NUMERIC NOT NULL
fee_asset VARCHAR NOT NULL
fee_quote_value NUMERIC NULL
fee_conversion_status VARCHAR NOT NULL
fee_conversion_rate NUMERIC NULL
fee_conversion_source VARCHAR NULL
fee_conversion_time TIMESTAMPTZ NULL
executed_at TIMESTAMPTZ NOT NULL
received_at TIMESTAMPTZ NOT NULL
source VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 68. Fill Unique Constraint

Live 推荐基于：

```text
exchange identity
+ exchange trade ID
```

唯一。

Paper/Backtest 可用稳定 simulator Fill ID。

必须避免 nullable unique 语义造成重复。

---

# 69. No Fill Update Delete

正常情况下：

```text
Fill immutable
no delete
```

数据纠错必须通过明确 migration/reconciliation procedure。

---

# 70. Order Repository

建议：

```text
trading.internal.persistence.JooqOrderRepository
trading.internal.persistence.JooqFillRepository
```

不向其他模块暴露 jOOQ types。

---

# 71. Public Views

其他模块通过：

```text
OrderView
FillView
```

或 Events 获取事实。

不返回 internal record。

---

# 72. Events

建议：

```text
OrderCreatedEvent
OrderSubmittedEvent
OrderRejectedEvent
OrderStatusChangedEvent
FillRecordedEvent
OrderCompletedEvent
```

---

# 73. FillRecordedEvent

最关键的事实事件之一。

建议 payload：

```text
eventId
fillId
orderId
positionId
portfolioId
symbol
side
executedAt
occurredAt
correlationId
```

金额详情可通过 Trading API 查询。

---

# 74. Event Commit Rule

必须：

```text
Fill durable
→ FillRecordedEvent consumable
```

不能先发事件再写 DB。

---

# 75. Event Duplication

Consumer 必须假设：

```text
FillRecordedEvent
```

可能重复。

使用：

```text
fillId
```

幂等。

---

# 76. Correlation

应贯穿：

```text
StrategyDecision
→ TradingIntent
→ ExecutionRequest
→ Order
→ Fill
→ Position
```

保留：

```text
correlationId
```

用于日志追踪。

---

# 77. Query API

至少：

```text
get Order
get Order by clientOrderId
list Orders
list Orders by Position
list Orders by Intent
get Fill
list Fills by Order
list Fills by Position
```

列表分页。

---

# 78. Filters

Order：

```text
symbol
side
status
executionMode
strategyVersionId
positionId
from/to
```

Fill：

```text
symbol
side
feeAsset
positionId
from/to
```

---

# 79. Frontend Order View

至少显示：

```text
QSP Order ID
Client Order ID
Exchange Order ID
Position ID
Side
Type
Requested
Normalized
Status
Executed Quantity
Cumulative Quote
Submitted At
Completed At
```

---

# 80. Frontend Fill View

至少：

```text
Fill ID
Order ID
Position ID
Quantity
Price
Quote Amount
Fee Amount
Fee Asset
Fee Quote Value
Executed At
```

---

# 81. Fee Transparency

UI 不应只显示：

```text
Fee = 2.3 USDT
```

如果原始 fee 是 BNB，应显示：

```text
0.00xxx BNB
≈ x.xx USDT
```

并可查看转换来源。

---

# 82. Order Status Projection

UI 可以实时更新 Order Status。

但 REST 是恢复 Source，SSE 只是增量通知。

---

# 83. Execution Mode

Order/Fill 必须能区分：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

可以通过 Order/Intent 关联，也可冗余保存必要 mode 以便查询。

---

# 84. Live vs Simulated Fill

建议 Fill `source`：

```text
EXCHANGE
PAPER_SIMULATOR
BACKTEST_SIMULATOR
SHADOW_SIMULATOR
```

不要把模拟 Fill 冒充 Exchange Fill。

---

# 85. Paper Compatibility

PaperExecutionGateway 必须产出与 Live 同形：

```text
Order
Fill
Fee
```

这样 Portfolio/Position/PnL 不需要 Paper 专用业务逻辑。

---

# 86. Backtest Compatibility

Backtest 同样使用标准：

```text
Order
Fill
```

只是 Execution Gateway 和 Clock/Market Feed 不同。

---

# 87. Fee Model Compatibility

Paper/Backtest 可使用配置：

```text
feeRate
```

生成模拟 Fee。

Live：

```text
actual Exchange Fill fee authoritative
```

---

# 88. No Simulated Fee Override in Live

Live 不得因为配置：

```text
feeRate = 0.1%
```

覆盖 Exchange 返回的实际 fee。

模拟 feeRate 仅用于：

```text
Paper
Backtest
Experiment
Shadow
```

---

# 89. Reconciliation Status

Order 可附加或通过独立 projection 表示：

```text
reconciliationStatus
```

例如：

```text
NOT_REQUIRED
PENDING
MATCHED
MISMATCH
```

不要污染 OrderStatus。

---

# 90. Order Status vs Reconciliation

例如：

```text
OrderStatus = FILLED
ReconciliationStatus = PENDING
```

是合法组合。

因为“交易所说订单已 Fill”和“本地 Fill 明细已完全恢复”是不同问题。

---

# 91. Fill Completeness

只有：

```text
Σ local fills
```

与 Exchange authoritative executed quantity/quote 一致，且必要 fee 已获得后，才能认为本地执行事实完整。

外部 Order 累计量与本地已应用 Fill 累计量分别对账；`FILLED` 和执行事实 `MATCHED` 均不能替代 FeeValuationEvidence、金融应用 `APPLIED` 或已实现 PnL `READY` 的独立证明。

---

# 92. Missing Fill Detection

如果：

```text
exchange executedQuantity > local fill sum
```

标记：

```text
MISMATCH/PENDING
```

并补取 trade history。

---

# 93. Extra Fill Detection

如果本地存在 Exchange 不承认的 Fill：

属于严重数据一致性问题。

不能自动删除。

进入：

```text
reconciliation incident
```

---

# 94. Metrics

建议：

```text
qsp.trading.orders.created
qsp.trading.orders.submitted
qsp.trading.orders.rejected
qsp.trading.orders.unknown
qsp.trading.fills.recorded
qsp.trading.order.reconciliation.mismatch
qsp.trading.fee.conversion.pending
qsp.trading.execution.duration
```

---

# 95. Metric Cardinality

可使用：

```text
side
orderType
status
executionMode
result
```

不要使用：

```text
orderId
clientOrderId
positionId
```

作为 metric tags。

---

# 96. Structured Logs

关键字段：

```text
orderId
clientOrderId
exchangeOrderId
tradingIntentId
positionId
symbol
side
status
fillId
exchangeTradeId
correlationId
```

不要记录 API secret/signature。

---

# 97. Error Codes

建议：

```text
ORDER_NOT_FOUND
ORDER_ALREADY_EXISTS
ORDER_INVALID_TRANSITION
ORDER_SUBMISSION_REJECTED
ORDER_SUBMISSION_UNKNOWN
ORDER_RECONCILIATION_REQUIRED
ORDER_RECONCILIATION_MISMATCH
FILL_ALREADY_RECORDED
FILL_INVALID_QUANTITY
FILL_INVALID_PRICE
FILL_ORDER_MISMATCH
FEE_CONVERSION_PENDING
FEE_CONVERSION_UNAVAILABLE
EXECUTION_GATEWAY_FAILURE
```

---

# 98. Normal Business Result vs Exception

Exchange 明确：

```text
order rejected
```

是业务执行结果。

数据库不可用：

```text
system exception
```

网络 timeout 后订单状态未知：

```text
UNKNOWN
```

不能简单归类 FAILED。

---

# 99. Unit Tests: Order Lifecycle

至少：

```text
CREATED → SUBMITTING
SUBMITTING → SUBMITTED
SUBMITTED → PARTIALLY_FILLED
PARTIALLY_FILLED → FILLED
SUBMITTED → CANCEL_PENDING → CANCELLED
SUBMITTING → REJECTED
SUBMITTING → UNKNOWN
FILLED cannot regress
```

---

# 100. Unit Tests: Fill Aggregation

覆盖：

```text
one fill
multiple fills
partial fills
executedQuantity sum
cumulativeQuote sum
duplicate fill
```

---

# 101. Unit Tests: Fee

覆盖：

```text
quote-asset fee
base-asset fee
third-asset fee
DIRECT conversion
CONVERTED fee
PENDING conversion
BigDecimal precision
```

---

# 102. Timeout Recovery Test

模拟：

```text
submit accepted by exchange
client receives timeout
```

结果：

```text
Order UNKNOWN
same clientOrderId queried
existing exchange order recovered
no duplicate order
```

---

# 103. Crash Recovery Test

模拟：

```text
Order SUBMITTING persisted
exchange accepted
application crashes
```

重启：

```text
reconcile by clientOrderId
recover exchangeOrderId/status/fills
```

---

# 104. Fill Before Ack Test

模拟：

```text
Fill event arrives first
Ack arrives later
```

最终：

```text
one Order
one Fill
correct FILLED/PARTIALLY_FILLED state
```

---

# 105. Out-of-Order Status Test

输入：

```text
FILLED
then stale PARTIALLY_FILLED
```

最终仍：

```text
FILLED
```

---

# 106. Partial BUY Cancel Test

```text
reserve 2000
partial fills consume 1200
cancel remainder
```

断言：

```text
Position OPEN
filled quantity preserved
unused reservation released
```

---

# 107. Partial SELL Cancel Test

```text
Position remaining 0.020
Fill 0.012
cancel remainder
```

断言：

```text
remaining 0.008
Position not CLOSED
returns manageable
```

---

# 108. Duplicate Fill Integration Test

同一 Exchange trade 两次：

```text
one fill_record
one Position application
one Portfolio application
```

---

# 109. Reconciliation Test

Exchange：

```text
FILLED
executed = 0.02
```

本地：

```text
fills = 0.01
```

系统必须：

```text
detect mismatch
fetch missing fills
recover to 0.02
```

---

# 110. Persistence Tests

PostgreSQL Testcontainers：

```text
unique clientOrderId
unique executionRequest
fill unique identity
NUMERIC precision
optimistic locking
query pagination
restart recovery
```

---

# 111. Architecture Test

必须保证：

```text
Binance DTO
```

只存在 Adapter/Internal 边界。

Domain/Application 只依赖：

```text
ExecutionGateway
Order
Fill
ExecutionResult
SymbolTradingRules
```

---

# 112. Implementation Tasks

## Task 1 — Implement Order Aggregate

包括：

```text
Order
OrderId
OrderSide
OrderType
OrderStatus
```

## Task 2 — Implement Stable Client Order ID

保证 retry/recovery 使用相同业务 identity。

## Task 3 — Implement Fill Model

包括：

```text
Fill
FillId
ExchangeTradeId
```

## Task 4 — Implement Fee Model

支持：

```text
feeAmount
feeAsset
feeQuoteValue
FeeConversion
```

## Task 5 — Implement Order/Fill Persistence

Flyway + jOOQ：

```text
order_record
fill_record
```

## Task 6 — Implement Execution Orchestration

```text
durable Order
→ external submit
→ result persistence
→ async update
```

禁止长事务包住网络调用。

## Task 7 — Implement Fill Application

幂等更新：

```text
Order
Position
Portfolio
```

## Task 8 — Implement Reconciliation

支持：

```text
clientOrderId lookup
order recovery
missing fill recovery
mismatch detection
```

## Task 9 — Implement Events / Query API

供：

```text
Portfolio
UI
Research
```

使用。

## Task 10 — Add Tests

覆盖：

```text
lifecycle
timeout
crash
out-of-order
duplicate fills
partial fills
fees
reconciliation
persistence
architecture
```

---

# 113. Acceptance Criteria

完成本规格后必须满足：

1. Order 与 Fill 明确分离。
2. Order 与 Position 明确分离。
3. QSP Order 使用 UUID。
4. Exchange Order ID 不作为 QSP 主键。
5. 每个 ExecutionRequest 最多一个逻辑 Order。
6. clientOrderId 稳定。
7. retry 不生成新的逻辑 clientOrderId。
8. 支持 CREATED/SUBMITTING/SUBMITTED。
9. 支持 PARTIALLY_FILLED/FILLED。
10. 支持 CANCEL_PENDING/CANCELLED。
11. 支持 REJECTED/EXPIRED。
12. 支持 UNKNOWN。
13. timeout 不被错误解释为“订单不存在”。
14. UNKNOWN 必须先 reconciliation。
15. FILLED 不允许回退为 PARTIALLY_FILLED。
16. 一个 Order 支持多个 Fill。
17. Fill 是不可变成交事实。
18. Fill 有稳定幂等 identity。
19. Duplicate Fill 只处理一次。
20. Position 数量基于 Fill。
21. Portfolio accounting 基于 Fill。
22. Order Ack 不增加 Position quantity。
23. Order FILLED 但缺 Fill 明细时触发 reconciliation。
24. Fill 保存 quantity。
25. Fill 保存 price。
26. Fill 保存 quoteAmount。
27. Fill 保存 feeAmount。
28. Fill 保存 feeAsset。
29. Fill 支持 feeQuoteValue。
30. 支持 quote-asset fee。
31. 支持 base-asset fee。
32. 支持 third-asset/BNB fee。
33. Fee conversion 有时间与来源。
34. Fee conversion pending 可表示。
35. Live 使用 Exchange actual fee。
36. 模拟 feeRate 不覆盖 Live fee。
37. BigDecimal/NUMERIC 用于金额和数量。
38. executedAt 与 receivedAt 分离。
39. Order created/submitted/completed 时间分离。
40. Binance DTO 不泄漏 Domain。
41. External Exchange call 不放在长 DB transaction 中。
42. Order 在 submit 前已有 durable local identity。
43. Crash after Exchange accept 可恢复。
44. Fill before Ack 可恢复。
45. Out-of-order updates 不破坏终态。
46. Partial BUY + cancel 保留已成交 Position。
47. Partial BUY 未用资金被释放。
48. Partial SELL + cancel 不错误关闭 Position。
49. SELL remaining quantity 保持真实值。
50. Order Rejection 可触发正确补偿。
51. Cancel request 与 confirmation 分离。
52. Reconciliation 幂等。
53. Missing Fill 可检测。
54. Extra/local inconsistent Fill 不被静默删除。
55. OrderStatus 与 ReconciliationStatus 概念分离。
56. FillRecordedEvent 在 Fill durable 后发布。
57. Event consumers 按 at-least-once 设计。
58. Query API 支持 Order/Fill 审计。
59. Query 列表分页。
60. UI 可展示原始 Fee Asset 与 Quote Value。
61. LIVE/PAPER/BACKTEST/SHADOW Fill source 可区分。
62. Paper/Backtest 可复用标准 Order/Fill 模型。
63. Timeout Recovery Test 通过。
64. Crash Recovery Test 通过。
65. Fill Before Ack Test 通过。
66. Duplicate Fill Test 通过。
67. Partial BUY/SELL Tests 通过。
68. Fee Model Tests 通过。
69. Reconciliation Test 通过。
70. PostgreSQL Testcontainers Tests 通过。
71. Spring Modulith Architecture Test 继续通过。
72. `mvn test` / `mvn verify` 通过。

---

# 114. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Order model:
- ...

Order lifecycle:
- ...

Client order id / idempotency:
- ...

Fill model:
- ...

Fee model:
- ...

Execution orchestration:
- ...

Partial fills:
- ...

Reconciliation / recovery:
- ...

Persistence:
- ...

Events / queries:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-05E:
- PaperExecutionGateway pricing/fill simulation
- simulated slippage
- simulated latency if needed

Deferred to QSP-05F:
- authoritative acquisition cost
- net sell income
- realized/unrealized PnL
- profit eligibility
- trailing profit exit

Deferred to Live Execution specs:
- Binance authenticated client
- listen key/user data stream specifics
- API signing
- rate-limit details
- production reconciliation scheduler

TODO:
- ...

Blockers:
- ...
```

---

# 115. Final Constraint

QSP 必须始终以：

```text
Fill
```

作为“实际成交”的权威事实。

因此：

```text
Order Request Price
≠
Actual Fill Price

Requested Quantity
≠
Actual Filled Quantity

Configured Fee Rate
≠
Live Actual Fee
```

完整执行事实链必须保持：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ ExecutionRequest
→ Order
→ Fill(s)
→ Fee(s)
→ Position
→ Portfolio
→ PnL
```

任何网络超时、重复消息、Partial Fill、应用崩溃或 Exchange 更新乱序，都不能导致：

```text
duplicate real order
duplicate Fill
duplicate Position quantity
duplicate capital consumption
```

而手续费必须永久保留：

```text
original fee amount
+ original fee asset
+ auditable quote conversion
```

这样后续 QSP-05F 才能基于真实执行事实计算真正的净利润。
