# QSP-10C Binance Live Execution 与 Order Recovery v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Capability**: Binance Spot Live Execution / Private User Data /
> Order Recovery\
> **Primary Modules**: `trading`, `account`, `infrastructure`\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-03E-Market数据恢复与Readiness-v1.0.md` -
> `QSP-05A-Portfolio与资金模型-v1.0.md` -
> `QSP-05B-独立Position生命周期-v1.0.md` -
> `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md` -
> `QSP-05D-Order-Fill与手续费模型-v1.0.md` -
> `QSP-05F-PnL与Profit-Exit-v1.0.md` -
> `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md` -
> `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

10B 已经回答：

``` text
当前账户、市场、Champion、规则、对账和运行控制
是否足够可信，使真实交易具备进入执行层的资格？
```

10C 正式回答：

``` text
当一个 Live ExecutionRequest 已经通过 TradeEligibility，
QSP 如何安全地把它提交到 Binance Spot，
如何接收真实 Order/Fill 事实，
如何处理 timeout / disconnect / duplicate / out-of-order，
以及如何在“请求是否到达交易所”不确定时恢复，
而不重复买入、重复卖出或伪造成交？
```

正式链：

``` text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Admission / Capital Reservation
→ ExecutionRequest
→ local Order persisted
→ Binance submit side effect
→ SubmitOutcome
→ private User Data observations
→ Order / Fill facts
→ Position / Portfolio
→ reconciliation / recovery when ambiguous
```

核心原则：

> **真实交易中最危险的失败不是"明确失败"，而是"客户端不知道交易所到底有没有接受"。任何
> ambiguous submit 都必须进入 UNKNOWN/recovery，而不是换一个
> clientOrderId 再下一次。**

------------------------------------------------------------------------

# 2. Core Invariants

必须永久成立：

``` text
ExecutionRequest
≠ Binance request DTO

Order persisted
before
external submit side effect

HTTP/WSS success
≠ Fill

submit ACK
≠ final Order state

network timeout
≠ order rejected

network timeout
≠ safe to retry with new clientOrderId

UNKNOWN
≠ FAILED

cancel requested
≠ cancelled

User Data Stream event
≠ sole source of truth

REST/WebSocket query
≠ sole source of truth

exchange Fill
= authoritative execution fact

actual exchange fee
= authoritative fee fact

local Order state
must never regress

duplicate private event
must be idempotent

out-of-order private event
must not corrupt state

disconnect
→ block new entry
→ recover/reconcile
→ then restore readiness

LiveExecutionGateway
must not decide strategy

LiveExecutionGateway
must not decide TradeEligibility

LiveExecutionGateway
must not mutate Position directly

Binance DTO
must not leak into domain/application
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
Binance Spot LiveExecutionGateway
Binance transport abstraction
signed private request boundary
stable clientOrderId
live order request mapping
MARKET BUY / SELL V1
quoteOrderQty BUY policy
quantity SELL policy
fee reserve safety
submit outcome taxonomy
definite reject vs ambiguous outcome
UNKNOWN order lifecycle
order query recovery
cancel request / cancel recovery
private User Data Stream
executionReport mapping
account/balance private events
event deduplication
out-of-order handling
Fill extraction
actual fee persistence
partial fill handling
terminal order handling
disconnect/reconnect
startup recovery
reconciliation integration
rate-limit handling
time synchronization
recvWindow
credential isolation
audit
persistence additions
public APIs
frontend operational views
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

V1 不实现：

``` text
Limit strategy execution
maker optimization
iceberg orders
OCO
OTO
OTOCO
SOR
pegged orders
stop orders at exchange
exchange-native trailing stop
margin
futures
short selling
leverage
smart order routing
multi-exchange routing
TWAP
VWAP
order slicing
liquidity prediction
order book execution optimizer
automatic fee-token purchase
automatic withdrawal
asset transfer
manual external-order adoption
shared-account attribution
automatic replacement of ambiguous orders
```

V1 Live strategy exits仍由 QSP Runtime 决定，不把 Profit Exit 迁移成
Binance native stop order。

------------------------------------------------------------------------

# 5. Binance API Version Boundary

截至本规格编写时，Binance Spot 提供：

``` text
signed Spot trading API
order placement
order query
order cancellation
private User Data Stream
order execution reports
account/balance updates
```

具体 transport endpoint、认证方式、字段扩展可能变化。

正式要求：

``` text
Domain/Application
must depend on exchange-neutral ports

Binance adapter
owns current API contract
```

上线前必须用 Binance 官方 Spot API 文档重新执行 compatibility test。

------------------------------------------------------------------------

# 6. Transport Choice

V1 推荐：

``` text
Order command transport:
    Binance Spot WebSocket API

Private events:
    Binance Spot User Data Stream over WebSocket API

Recovery/query:
    Binance signed query API
```

但业务语义不得依赖 transport。

------------------------------------------------------------------------

# 7. Why Query Path Remains Mandatory

即使 submit 与 private event 都使用 WebSocket：

``` text
timeout
connection close
lost event
process crash
subscription gap
```

仍要求独立 query/reconciliation path。

------------------------------------------------------------------------

# 8. ExecutionGateway

沿用：

``` java
public interface ExecutionGateway {
    ExecutionResult execute(ExecutionRequest request);
}
```

Live 实现：

``` text
BinanceExecutionGateway
```

------------------------------------------------------------------------

# 9. Gateway Result Semantics

`ExecutionResult` 表示：

``` text
本次外部调用的已知结果
```

不是：

``` text
最终成交结果
```

------------------------------------------------------------------------

# 10. ExecutionResult Status

建议：

``` text
ACCEPTED
REJECTED
AMBIGUOUS
```

------------------------------------------------------------------------

# 11. ACCEPTED

表示：

``` text
Binance 明确返回订单已被接受/存在
```

可能状态：

``` text
NEW
PARTIALLY_FILLED
FILLED
```

------------------------------------------------------------------------

# 12. REJECTED

仅在能够证明：

``` text
交易所没有创建该订单
```

时使用。

------------------------------------------------------------------------

# 13. AMBIGUOUS

表示：

``` text
QSP 无法证明订单被接受
也无法证明订单未被接受
```

典型：

``` text
request write 后 timeout
connection closed before response
response parse impossible after possible acceptance
transport lost after send
```

------------------------------------------------------------------------

# 14. AMBIGUOUS Maps to UNKNOWN

正式：

``` text
ExecutionResult.AMBIGUOUS
→ Order.status = UNKNOWN
→ trigger ORDER_AMBIGUITY reconciliation
```

------------------------------------------------------------------------

# 15. No Blind Retry

UNKNOWN 时禁止：

``` text
new clientOrderId
→ submit same economic intent again
```

------------------------------------------------------------------------

# 16. Same clientOrderId Query First

恢复顺序：

``` text
query exact stable clientOrderId
→ determine exchange truth
→ import order/fills
→ only then decide next action
```

------------------------------------------------------------------------

# 17. Stable clientOrderId

每个 Live Order 在本地创建时生成：

``` text
clientOrderId
```

并在任何 side effect 前持久化。

------------------------------------------------------------------------

# 18. clientOrderId Requirements

必须：

``` text
deterministic from stable local Order identity or stable generated value
unique in QSP namespace
persisted
immutable for order placement identity
safe for exchange length/charset constraints
non-secret
```

------------------------------------------------------------------------

# 19. Suggested Format

不要把完整 UUID 直接拼成超长字符串。

建议：

``` text
QSP-{env}-{side}-{stableToken}-{check}
```

例如：

``` text
QSP-P-B-7K2M8N4P1D-A3
```

实际 encoder 必须遵守 Binance 当前约束。

------------------------------------------------------------------------

# 20. clientOrderId Codec

实现：

``` text
BinanceClientOrderIdCodec
```

职责：

``` text
encode
validate
namespace check
stable reverse correlation metadata if needed
```

------------------------------------------------------------------------

# 21. Do Not Encode Secrets

clientOrderId 不包含：

``` text
account id
API key
credential ref
user email
strategy secret
```

------------------------------------------------------------------------

# 22. Order Persistence Before Side Effect

正式事务：

``` text
BEGIN
create Order(CREATED)
assign stable clientOrderId
link ExecutionRequest
persist
COMMIT

then external submit
```

------------------------------------------------------------------------

# 23. SUBMITTING

side effect 前：

``` text
CREATED → SUBMITTING
```

必须在独立短事务持久化。

------------------------------------------------------------------------

# 24. Why Persist SUBMITTING

进程在：

``` text
mark SUBMITTING
→ before/after network send
```

崩溃时，startup recovery 能找到：

``` text
可能已产生 side effect 的 Order
```

------------------------------------------------------------------------

# 25. SUBMITTING Is Potentially Ambiguous After Crash

startup 发现 stale：

``` text
SUBMITTING
```

不能直接：

``` text
FAILED
```

必须：

``` text
query clientOrderId
```

------------------------------------------------------------------------

# 26. V1 Order Type

正式 V1 Live：

``` text
MARKET
```

BUY 与 SELL 都使用 MARKET。

------------------------------------------------------------------------

# 27. Why Market V1

V1 目标是先验证：

``` text
decision → execution → Fill → Position → PnL
```

而不是优化 maker execution。

------------------------------------------------------------------------

# 28. Future Order Types

未来：

``` text
LIMIT
LIMIT_MAKER
STOP
OCO
```

必须新增独立 spec，不在 V1 偷渡。

------------------------------------------------------------------------

# 29. BUY Parameter Policy

V1 MARKET BUY 推荐：

``` text
quoteOrderQty
```

理由：

``` text
TradingIntent/Admission 以 quote capital budget 为核心
```

------------------------------------------------------------------------

# 30. SELL Parameter Policy

V1 MARKET SELL：

``` text
quantity = normalized sellable base quantity
```

不得使用：

``` text
quoteOrderQty
```

表达 Position close。

------------------------------------------------------------------------

# 31. BUY Reserved Quote Budget

05C admission 已产生：

``` text
reservedQuoteBudget
```

Live BUY 不得请求超过它。

------------------------------------------------------------------------

# 32. Fee Safety Reserve

实际 commission asset 由 Binance 成交事实决定。

为了避免 quote fee 导致：

``` text
actual debit > reserved capital
```

定义：

``` text
LiveFeeSafetyPolicy
├── maxFeeRate
├── quoteFeeReserveEnabled
└── policyVersion
```

------------------------------------------------------------------------

# 33. BUY Spend Budget

当启用 quote fee reserve：

``` text
maxTradeQuote
=
reservedQuoteBudget / (1 + maxFeeRate)
```

然后按 quote precision/filters 向下规范化。

------------------------------------------------------------------------

# 34. Actual Fee Still Authoritative

`maxFeeRate` 只用于：

``` text
admission/execution safety
```

不得用于最终 PnL。

最终：

``` text
actual Binance Fill commission
```

authoritative。

------------------------------------------------------------------------

# 35. Fee Paid in Base Asset

BUY Fill 若 commissionAsset = base：

``` text
acquiredQuantity
=
grossFilledBaseQuantity - baseFeeQuantity
```

沿用 05D。

------------------------------------------------------------------------

# 36. Fee Paid in Quote Asset

BUY Fill 若 commissionAsset = quote：

``` text
AcquisitionCost
=
grossQuoteSpent + quoteFee
```

不得 double count。

------------------------------------------------------------------------

# 37. Fee Paid in Third Asset

例如 commissionAsset 非 base/quote：

``` text
preserve original commission asset/quantity
derive feeQuoteValue under 05D valuation policy
```

不得把 third-asset fee 当 0。

------------------------------------------------------------------------

# 38. SELL Fee

SELL Fill：

``` text
NetSellIncome
=
grossQuoteProceeds - sellFeeQuoteValue
```

沿用 05F。

------------------------------------------------------------------------

# 39. BUY quoteOrderQty Normalization

必须通过：

``` text
SymbolTradingRules
```

和当前 Binance rules adapter 验证：

``` text
quote precision
LOT_SIZE implications
MIN_NOTIONAL / NOTIONAL
market-specific filters
```

------------------------------------------------------------------------

# 40. No Hardcoded Binance Precision

禁止：

``` java
setScale(8)
```

作为通用规则。

------------------------------------------------------------------------

# 41. SELL Quantity Normalization

正式：

``` text
requested = Position.remainingQuantity
normalized = floorToStep(requested)
```

------------------------------------------------------------------------

# 42. SELL Dust

若 normalized quantity 无法满足 exchange minimum：

``` text
do not fake close
```

返回明确：

``` text
EXCHANGE_FILTER_REJECTED / POSITION_DUST_UNSELLABLE
```

并保留 remaining Position。

------------------------------------------------------------------------

# 43. Execution-Time Revalidation

即使 05C 已通过，submit 前必须重新检查：

``` text
LiveTradingControl
LiveReadiness
account permission
symbol trading status
symbol filters revision
free quote/base balance
ExecutionRequest still active
Order not already submitted
Position still sellable for SELL
reservation still valid for BUY
```

------------------------------------------------------------------------

# 44. Revalidation Failure Before Send

如果尚未发生 network side effect：

``` text
Order → REJECTED or FAILED_PRECONDITION semantic
```

正式 Order status 仍使用 05D：

``` text
REJECTED
```

并记录 structured reject reason。

------------------------------------------------------------------------

# 45. Revalidation Failure Is Definite

因为：

``` text
no external send occurred
```

所以不是 UNKNOWN。

------------------------------------------------------------------------

# 46. ExecutionRequest Idempotency

同一：

``` text
ExecutionRequest
```

只能对应一个 logical Live Order。

------------------------------------------------------------------------

# 47. Unique Constraint

DB：

``` text
UNIQUE(execution_request_id)
```

对于 Live executable Order。

------------------------------------------------------------------------

# 48. Duplicate execute()

重复调用：

``` text
execute(same ExecutionRequest)
```

必须返回/查询已有 Order execution state。

不得新建第二 Order。

------------------------------------------------------------------------

# 49. Submit Attempt

建议 append-only：

``` text
OrderSubmitAttempt
├── attemptId
├── orderId
├── attemptNo
├── transport
├── requestFingerprint
├── startedAt
├── completedAt nullable
├── outcome
├── exchangeHttpOrWsStatus nullable
├── exchangeErrorCode nullable
├── exchangeErrorCategory nullable
├── responseFingerprint nullable
├── ambiguityReason nullable
└── createdAt
```

------------------------------------------------------------------------

# 50. Attempt Does Not Mean New Order

同一个 logical Order 可以有：

``` text
query/recovery attempts
```

但 placement side effect 默认只允许一次，除非未来有明确
same-clientOrderId safe replay policy。

V1 不做 automatic placement replay。

------------------------------------------------------------------------

# 51. Request Fingerprint

canonical cover：

``` text
accountRef
symbol
side
orderType
quantity/quoteOrderQty
clientOrderId
recvWindow policy
relevant execution policy version
```

不含：

``` text
signature
API key
request id UUID
wall-clock send timestamp
```

------------------------------------------------------------------------

# 52. Signed Request Time

Binance signed private requests 需要 exchange-compatible timestamp。

实现：

``` text
ExchangeTimeService
```

------------------------------------------------------------------------

# 53. ExchangeTimeService

职责：

``` text
maintain local-to-exchange time offset
refresh from exchange time endpoint
provide signed-request timestamp
detect excessive skew
```

------------------------------------------------------------------------

# 54. QspClock vs Exchange Time

业务时间：

``` text
QspClock
```

签名协议时间：

``` text
ExchangeTimeService
```

两者不要混成一个。

------------------------------------------------------------------------

# 55. Time Skew

若：

``` text
abs(skew) > configured safe threshold
```

则：

``` text
ExecutionChannelReadiness = DEGRADED/UNAVAILABLE
new submit blocked
```

------------------------------------------------------------------------

# 56. recvWindow

配置：

``` text
qsp.binance.recv-window
```

必须：

``` text
bounded
explicit
not maxed out without reason
```

------------------------------------------------------------------------

# 57. No Retry by Enlarging recvWindow Indefinitely

timestamp failure 应：

``` text
refresh exchange time
re-evaluate
```

不是不断扩大 recvWindow。

------------------------------------------------------------------------

# 58. Credential Provider

Binance adapter 通过：

``` text
BinanceCredentialProvider
```

获得短生命周期 credential material/reference。

------------------------------------------------------------------------

# 59. Credential Isolation

credential 只存在于：

``` text
infrastructure Binance adapter
```

不得进入：

``` text
domain
application event
DB
frontend
logs
metrics
```

------------------------------------------------------------------------

# 60. Signing Abstraction

建议：

``` text
BinanceRequestSigner
```

实现必须与当前 Binance Spot 官方签名规则一致。

------------------------------------------------------------------------

# 61. Signing Compatibility Test

生产前必须有 integration/contract test：

``` text
canonical parameter encoding
signature generation
timestamp
recvWindow
API key placement
```

------------------------------------------------------------------------

# 62. Binance Transport Port

建议 infrastructure 内部：

``` java
interface BinanceSpotTradingClient {
    BinanceOrderSubmitResponse submitMarketOrder(...);
    BinanceOrderQueryResponse queryOrder(...);
    BinanceCancelResponse cancelOrder(...);
}
```

该接口不暴露到 domain。

------------------------------------------------------------------------

# 63. Transport Response DTO

只允许存在：

``` text
trading.internal.binance
or infrastructure.binance
```

------------------------------------------------------------------------

# 64. Mapper

实现：

``` text
BinanceOrderMapper
BinanceExecutionReportMapper
BinanceFillMapper
BinanceErrorMapper
```

------------------------------------------------------------------------

# 65. Exchange Error Taxonomy

禁止在 application 到处判断：

``` text
if code == -xxxx
```

统一：

``` text
ExchangeErrorCategory
```

------------------------------------------------------------------------

# 66. Error Categories

建议：

``` text
AUTHENTICATION
PERMISSION
TIMESTAMP
RATE_LIMIT
FILTER_REJECT
INSUFFICIENT_BALANCE
SYMBOL_NOT_TRADING
ORDER_NOT_FOUND
DUPLICATE_CLIENT_ORDER_ID
INVALID_REQUEST
TEMPORARY_UNAVAILABLE
NETWORK
PROTOCOL
UNKNOWN_EXCHANGE_ERROR
```

------------------------------------------------------------------------

# 67. Error Category vs Order Outcome

不是所有 error category 都等于：

``` text
REJECTED
```

必须考虑：

``` text
request 是否可能已经到达 matching engine
```

------------------------------------------------------------------------

# 68. Definite Pre-Send Error

例如：

``` text
local serialization failure
credential missing before send
local validation failure
```

→ definite failure/reject。

------------------------------------------------------------------------

# 69. Definite Exchange Reject

交易所明确响应：

``` text
filter rejected
insufficient balance
invalid symbol
permission rejected
```

且语义明确订单未创建：

``` text
Order → REJECTED
```

------------------------------------------------------------------------

# 70. Ambiguous Transport Failure

例如：

``` text
socket write may have completed
then connection reset
```

→ UNKNOWN。

------------------------------------------------------------------------

# 71. Rate Limit Before Acceptance

若明确：

``` text
request rejected by API layer before order creation
```

可 REJECTED/FAILED category。

------------------------------------------------------------------------

# 72. Rate Limit Ambiguity

如果无法证明是否已到 matching engine：

``` text
UNKNOWN
```

保守处理。

------------------------------------------------------------------------

# 73. Duplicate clientOrderId Response

若 submit 返回 duplicate clientOrderId：

``` text
do not create second Order
query exact clientOrderId
```

------------------------------------------------------------------------

# 74. Duplicate May Be Recovery Signal

duplicate response 可能说明：

``` text
previous ambiguous submit actually succeeded
```

因此：

``` text
query → import truth
```

------------------------------------------------------------------------

# 75. Order Submit Response

即使 Binance submit response 包含：

``` text
status
executedQty
cumulativeQuoteQty
fills
```

仍映射成：

``` text
ExchangeOrderObservation
ExchangeFillObservation(s)
```

通过标准 application path 应用。

------------------------------------------------------------------------

# 76. No Direct Position Mutation From Submit Response

禁止：

``` text
BinanceExecutionGateway
→ PositionRepository.update()
```

------------------------------------------------------------------------

# 77. Response and User Event Race

可能：

``` text
executionReport arrives before submit response
```

系统必须正确。

------------------------------------------------------------------------

# 78. Event Before SUBMITTED

如果 private event 证明 Order：

``` text
NEW/PARTIALLY_FILLED/FILLED
```

即使 local 仍：

``` text
SUBMITTING
```

也通过 normal monotonic transition 更新。

------------------------------------------------------------------------

# 79. Submit Response After FILLED Event

之后迟到的 submit ACK 不得把：

``` text
FILLED → SUBMITTED
```

------------------------------------------------------------------------

# 80. Order State Monotonicity

沿用 05D。

示例允许：

``` text
CREATED
→ SUBMITTING
→ SUBMITTED
→ PARTIALLY_FILLED
→ FILLED
```

也允许事件跳跃：

``` text
SUBMITTING → FILLED
UNKNOWN → FILLED
SUBMITTED → CANCELLED
PARTIALLY_FILLED → CANCELLED
```

------------------------------------------------------------------------

# 81. Terminal States

沿用：

``` text
FILLED
CANCELLED
REJECTED
EXPIRED
FAILED
```

`UNKNOWN` 非 terminal。

------------------------------------------------------------------------

# 82. FAILED Usage

Live Order `FAILED` 只用于：

``` text
QSP internal execution lifecycle failure
```

且必须确保：

``` text
不存在未解析 exchange side effect
```

若可能存在 side effect：

``` text
UNKNOWN
```

------------------------------------------------------------------------

# 83. Private User Data Stream

10C 实现：

``` text
BinanceUserDataStreamGateway
```

------------------------------------------------------------------------

# 84. Current Transport Encapsulation

当前 Spot API 的 user-data subscription 细节只在 adapter。

Domain 只看到：

``` text
PrivateAccountEvent
```

------------------------------------------------------------------------

# 85. Private Event Types

至少：

``` text
OrderExecutionEvent
AccountBalanceEvent
BalanceDeltaEvent
PrivateStreamControlEvent
UnknownPrivateEvent
```

------------------------------------------------------------------------

# 86. executionReport

Binance order update 映射为：

``` text
OrderExecutionEvent
```

------------------------------------------------------------------------

# 87. OrderExecutionEvent

建议：

``` text
exchange
accountRef
symbol
exchangeOrderId
clientOrderId
side
orderType
executionType
orderStatus
originalQuantity
cumulativeFilledQuantity
lastFilledQuantity
lastFillPrice
cumulativeQuoteQuantity
lastQuoteQuantity
commissionAmount nullable
commissionAsset nullable
exchangeTradeId nullable
orderCreatedAt
transactionTime
eventTime
rawEventFingerprint
```

------------------------------------------------------------------------

# 88. Preserve Exchange IDs

必须保存：

``` text
exchangeOrderId
exchangeTradeId
clientOrderId
```

------------------------------------------------------------------------

# 89. Event Time Semantics

区分：

``` text
transactionTime
eventTime
receivedAt
```

------------------------------------------------------------------------

# 90. executedAt

Fill：

``` text
executedAt = authoritative exchange trade/transaction time
```

不是 receivedAt。

------------------------------------------------------------------------

# 91. Raw Event Storage

推荐保存：

``` text
sanitized raw payload
or canonical raw event JSON
```

用于审计。

不得包含 secret。

------------------------------------------------------------------------

# 92. Raw Event Retention

raw private event 可设置 retention。

但：

``` text
形成 Order/Fill authoritative facts 的关键 event fingerprint/ref
```

必须可追溯。

------------------------------------------------------------------------

# 93. Private Event Inbox

建议：

``` text
exchange_private_event_inbox
```

append-only。

------------------------------------------------------------------------

# 94. Inbox Fields

``` text
eventInboxId
accountBindingId
eventType
exchangeEventKey nullable
eventTime
transactionTime nullable
receivedAt
payloadJson
payloadHash
processingStatus
processedAt nullable
failureCode nullable
```

------------------------------------------------------------------------

# 95. Inbox Before Business Apply

收到 private event：

``` text
persist inbox
→ commit
→ process idempotently
```

------------------------------------------------------------------------

# 96. Why Inbox

避免：

``` text
WebSocket event received
→ process crash
→ event lost
```

------------------------------------------------------------------------

# 97. Inbox Dedup

优先使用稳定 exchange identity。

如无唯一 event id：

``` text
canonical payload hash
+ semantic exchange keys
```

构造 dedup key。

------------------------------------------------------------------------

# 98. Fill Dedup Is Stronger

无论 event inbox 是否重复：

``` text
Fill unique exchangeTradeId
```

最终防止重复 Fill。

------------------------------------------------------------------------

# 99. Order Observation Dedup

同：

``` text
exchangeOrderId/clientOrderId
+ order status/update semantic revision
```

重复 observation 不重复 side effects。

------------------------------------------------------------------------

# 100. Out-of-Order Event

如果 eventTime 较旧：

``` text
不能仅因“旧”就丢弃
```

因为它可能携带：

``` text
尚未见过的 Fill
```

------------------------------------------------------------------------

# 101. Apply Fill Before Status Decision

处理 execution event 时：

``` text
extract unique Fill if present
→ persist/apply Fill
→ reconcile cumulative quantities
→ apply monotonic Order status
```

------------------------------------------------------------------------

# 102. Cumulative Quantity Invariant

Order：

``` text
local cumulativeFilledQuantity
```

必须等于：

``` text
Σ unique authoritative Fill quantities
```

如果 exchange cumulative 值更大但缺 Fill：

``` text
trigger reconciliation
```

------------------------------------------------------------------------

# 103. No Synthetic Difference Fill

禁止：

``` text
exchange cumulative = 1.0
local fills = 0.8
→ invent fill 0.2
```

必须查询真实 trades。

------------------------------------------------------------------------

# 104. Commission on Trade Event

只有实际 trade Fill 的 commission：

``` text
commissionAmount
commissionAsset
```

映射到 Fill。

------------------------------------------------------------------------

# 105. No Fee From Order Estimate

Order submit response 的估算/commission rate：

``` text
不得替代 actual Fill commission
```

------------------------------------------------------------------------

# 106. Partial Fill

每个 unique trade：

``` text
one Fill
```

Order：

``` text
PARTIALLY_FILLED
```

Position/Portfolio 按 05D incremental update。

------------------------------------------------------------------------

# 107. Partial BUY

每个 Fill：

``` text
consume reservation proportionally/according to accounting rule
increase acquired quantity
update acquisition cost
```

最终 order terminal 后：

``` text
release unused reservation
```

------------------------------------------------------------------------

# 108. Partial SELL

每个 Fill：

``` text
reduce Position.remainingQuantity
release cost basis proportionally
realize PnL
```

------------------------------------------------------------------------

# 109. Full Fill

最终：

``` text
Order FILLED
```

Position lifecycle 按 05B。

------------------------------------------------------------------------

# 110. Cancel Request

定义：

``` text
CancelExecutionRequest
```

但 cancel 不是 StrategyDecision。

它是：

``` text
Order lifecycle operation
```

------------------------------------------------------------------------

# 111. Cancel Preconditions

V1 只允许 cancel：

``` text
SUBMITTED
PARTIALLY_FILLED
```

以及明确 exchange order exists 的 recoverable state。

------------------------------------------------------------------------

# 112. UNKNOWN Cancel

如果 Order UNKNOWN：

``` text
先 query
```

不要直接 blind cancel unless exact clientOrderId/exchangeOrderId and
policy explicitly confirms safe cancel operation.

------------------------------------------------------------------------

# 113. CANCEL_PENDING

发 cancel side effect 前：

``` text
Order → CANCEL_PENDING
```

短事务持久化。

------------------------------------------------------------------------

# 114. Cancel Outcome

建议：

``` text
CANCEL_ACCEPTED
CANCEL_REJECTED
CANCEL_AMBIGUOUS
```

------------------------------------------------------------------------

# 115. Cancel Accepted Is Not Final

即使 cancel API 返回成功：

``` text
最终仍以 authoritative order state/fills 为准
```

因为 cancel 与 fill 可竞争。

------------------------------------------------------------------------

# 116. Fill Wins Race

如果 cancel 同时发生 Fill：

``` text
import Fill
```

不得因为 cancel request 而丢弃成交。

------------------------------------------------------------------------

# 117. Cancel Ambiguous

``` text
CANCEL_PENDING
+ ambiguous response
→ query order
→ reconciliation if needed
```

不得假定 CANCELLED。

------------------------------------------------------------------------

# 118. Cancel Rejected Because Already Filled

如果 query 证明：

``` text
FILLED
```

则：

``` text
apply FILLED
```

不是 FAILED。

------------------------------------------------------------------------

# 119. Cancel Rejected Because Not Found

如果 order identity 曾 ambiguous：

``` text
trigger recovery
```

不能直接认为不存在。

------------------------------------------------------------------------

# 120. V1 Automatic Cancel

MARKET order 通常快速 terminal。

V1 不实现：

``` text
time-based automatic cancel for market order
```

Cancel capability主要用于：

``` text
future-proofing
manual recovery
unexpected open MARKET state if exchange supports
```

------------------------------------------------------------------------

# 121. Private Stream Lifecycle

建议：

``` text
STOPPED
CONNECTING
AUTHENTICATING
SUBSCRIBING
READY
DEGRADED
RECONNECTING
FAILED
```

------------------------------------------------------------------------

# 122. READY Meaning

表示：

``` text
authenticated private stream subscription active
and event processing healthy
```

------------------------------------------------------------------------

# 123. READY Is Not Reconciliation

private stream READY：

``` text
≠ account reconciled
```

------------------------------------------------------------------------

# 124. Stream Disconnect

一旦：

``` text
READY → disconnected
```

立即：

``` text
ExecutionChannelReadiness DEGRADED
LiveReadiness allowNewEntry=false
```

------------------------------------------------------------------------

# 125. Existing Exchange Orders During Disconnect

它们可能继续成交。

因此：

``` text
do not cancel local truth
do not assume no fills
```

------------------------------------------------------------------------

# 126. Reconnect Sequence

正式：

``` text
detect disconnect
→ block new entries
→ reconnect/auth/subscribe
→ run ACCOUNT/PRIVATE_STREAM_RECONNECT reconciliation
→ import missed order/fill facts
→ verify account
→ restore channel/readiness
```

------------------------------------------------------------------------

# 127. No READY Immediately on Socket Reconnect

仅 socket connected：

``` text
not enough
```

必须：

``` text
subscription active
+ reconciliation completed
```

后才恢复 new entry capability。

------------------------------------------------------------------------

# 128. Subscription Rotation

如果 Binance 当前 subscription/session 机制要求：

``` text
re-auth
re-subscribe
session renewal
```

adapter 必须处理。

业务层只看：

``` text
stream lifecycle
```

------------------------------------------------------------------------

# 129. Multiple Subscriptions

V1 一个 active account binding：

``` text
one logical private stream supervisor
```

防止重复 event source uncontrolled。

------------------------------------------------------------------------

# 130. Duplicate Connections During Handover

若 transport rotation 短暂存在双连接：

``` text
inbox + Fill idempotency
```

必须保证业务只应用一次。

------------------------------------------------------------------------

# 131. Unknown Private Event

Binance 增加新 event type 时：

``` text
do not crash stream
```

保存：

``` text
UnknownPrivateEvent
```

记录 metric/log。

------------------------------------------------------------------------

# 132. Unknown Critical Event Policy

如果未知 event 可能影响：

``` text
orders
trades
balances
```

无法分类：

``` text
degrade execution channel
trigger reconciliation
```

------------------------------------------------------------------------

# 133. Account Balance Events

private balance event 用于：

``` text
fresh projection
drift detection
reconciliation trigger
```

不是直接：

``` text
Portfolio capital mutation
```

------------------------------------------------------------------------

# 134. Balance Event and Fill Race

balance update 可能先于/后于 executionReport。

不得从 balance delta 推断 Fill。

------------------------------------------------------------------------

# 135. External Balance Delta

无法关联 QSP Fill 的 balance movement：

``` text
account projection update
→ external activity/drift evaluation
```

------------------------------------------------------------------------

# 136. Startup Recovery

应用启动时，Live execution worker 不得立即消费新 ExecutionRequest。

先扫描：

``` text
SUBMITTING
UNKNOWN
CANCEL_PENDING
SUBMITTED
PARTIALLY_FILLED
```

------------------------------------------------------------------------

# 137. Recovery Priority

建议：

``` text
UNKNOWN
SUBMITTING
CANCEL_PENDING
PARTIALLY_FILLED
SUBMITTED
```

------------------------------------------------------------------------

# 138. Startup Recovery Flow

``` text
global new-entry block
→ private channel connect
→ query unresolved orders
→ import order/fill facts
→ account reconciliation
→ resolve local reservations/positions
→ Live Readiness evaluation
→ enable normal execution consumption
```

------------------------------------------------------------------------

# 139. SUBMITTING Recovery

query exact clientOrderId。

若 found：

``` text
apply truth
```

若 not found：

``` text
do not automatically resubmit
```

进入：

``` text
UNKNOWN
```

并使用 10B confirmation policy。

------------------------------------------------------------------------

# 140. UNKNOWN Recovery

完全沿用 10B：

``` text
bounded query confirmation
no new clientOrderId
no automatic replacement
```

------------------------------------------------------------------------

# 141. SUBMITTED Recovery

query：

``` text
current order
+ trades since cursor/order scope
```

补齐 Fill。

------------------------------------------------------------------------

# 142. PARTIALLY_FILLED Recovery

同样补齐：

``` text
remaining order status
missing Fill
fee
```

------------------------------------------------------------------------

# 143. CANCEL_PENDING Recovery

query：

``` text
if FILLED → FILLED
if CANCELLED → CANCELLED
if still open → explicit cancel recovery policy/manual retry
if ambiguous → reconciliation
```

------------------------------------------------------------------------

# 144. Recovery Is Idempotent

同一个 unresolved Order recovery 重跑 N 次：

``` text
one Order
same unique Fills
same Position economics
```

------------------------------------------------------------------------

# 145. Order Recovery Record

建议：

``` text
OrderRecoveryAttempt
├── recoveryAttemptId
├── orderId
├── trigger
├── startedAt
├── completedAt nullable
├── queryCount
├── outcome
├── resolvedStatus nullable
├── reconciliationRunId nullable
├── failureCode nullable
└── evidenceHash
```

------------------------------------------------------------------------

# 146. Recovery Trigger

建议：

``` text
STARTUP
SUBMIT_AMBIGUITY
CANCEL_AMBIGUITY
PRIVATE_STREAM_GAP
RECONCILIATION
MANUAL
STALE_NON_TERMINAL_ORDER
```

------------------------------------------------------------------------

# 147. Stale Non-Terminal Watchdog

配置：

``` text
qsp.live.order-stale-threshold
```

若 MARKET Order 长时间：

``` text
SUBMITTED/PARTIALLY_FILLED
```

无更新：

``` text
query order
```

------------------------------------------------------------------------

# 148. Watchdog Does Not Resubmit

只：

``` text
query/recover/reconcile
```

------------------------------------------------------------------------

# 149. Stale UNKNOWN Alert

UNKNOWN 超过：

``` text
qsp.live.unknown-order-alert-threshold
```

产生高优先级 operational alert。

------------------------------------------------------------------------

# 150. Manual Recovery

提供 operator command：

``` text
RecoverLiveOrderCommand(orderId)
```

------------------------------------------------------------------------

# 151. Manual Recovery Does Not Override Truth

operator 不能输入：

``` text
“mark FILLED”
“mark CANCELLED”
```

来绕过 exchange facts。

------------------------------------------------------------------------

# 152. Exceptional Manual Resolution

如果未来确需 manual resolution：

``` text
单独 audited break-glass spec
```

V1 不提供。

------------------------------------------------------------------------

# 153. Execution Worker

建议：

``` text
LiveExecutionWorker
```

职责：

``` text
claim admitted ExecutionRequest
load current readiness
create/get Order
perform execution-time validation
mark SUBMITTING
call BinanceExecutionGateway
apply outcome
```

------------------------------------------------------------------------

# 154. Worker Does Not Poll Strategy

Worker 不：

``` text
calculate indicator
calculate signal
evaluate strategy
select Champion
```

------------------------------------------------------------------------

# 155. Claiming

多个 worker 时：

``` text
one ExecutionRequest
→ one active executor
```

用：

``` text
DB claim / SKIP LOCKED / optimistic state
```

------------------------------------------------------------------------

# 156. No Java-Only Lock

禁止只依赖：

``` java
synchronized
```

------------------------------------------------------------------------

# 157. ExecutionRequest Status

如果现有模型未定义，建议：

``` text
CREATED
ADMITTED
EXECUTING
ORDER_CREATED
COMPLETED
REJECTED
RECOVERY_REQUIRED
CANCELLED
```

但不要复制 Order status。

------------------------------------------------------------------------

# 158. ExecutionRequest COMPLETED Meaning

表示：

``` text
ExecutionRequest 已成功转换为 exchange Order lifecycle
```

不一定表示：

``` text
Order FILLED
```

------------------------------------------------------------------------

# 159. Order Lifecycle Owns Final Execution

最终成交：

``` text
Order/Fill
```

authoritative。

------------------------------------------------------------------------

# 160. BUY Failure Before Submit

释放：

``` text
capital reservation
PENDING_ENTRY slot/Position
```

必须通过正常 compensation path。

------------------------------------------------------------------------

# 161. BUY Definite Reject

如果 exchange 明确未创建 Order：

``` text
Order REJECTED
→ release reservation
→ PENDING_ENTRY → FAILED/CANCELLED per 05B rule
```

------------------------------------------------------------------------

# 162. BUY UNKNOWN

不得释放 reservation。

因为：

``` text
order may exist and fill later
```

------------------------------------------------------------------------

# 163. BUY UNKNOWN Capital

保持：

``` text
frozenCapital
active position slot
PENDING_ENTRY
```

直到 resolved。

------------------------------------------------------------------------

# 164. SELL Definite Reject

Position：

``` text
PENDING_EXIT
```

需要按正式 compensation 回：

``` text
OPEN / DEEP_HOLD
```

前提是无 Fill。

------------------------------------------------------------------------

# 165. SELL UNKNOWN

Position 保持：

``` text
PENDING_EXIT
```

不得回 OPEN 后重新卖。

------------------------------------------------------------------------

# 166. SELL Partial Fill + Ambiguity

Position：

``` text
remainingQuantity reduced by known Fills
PENDING_EXIT remains
```

直到 exchange terminal truth resolved。

------------------------------------------------------------------------

# 167. NO_CAPITAL During Existing Order

Portfolio 后续变成：

``` text
NO_CAPITAL
```

不影响已提交 Order recovery。

------------------------------------------------------------------------

# 168. Champion Change During Existing Order

Champion promotion/rollback：

``` text
does not cancel or reassign existing Order
```

------------------------------------------------------------------------

# 169. StrategyVersion Lineage

Order/ExecutionRequest/Position 保留 originating：

``` text
strategyVersionId
```

------------------------------------------------------------------------

# 170. Live Control Changes Mid-Flight

`ENABLED → EXIT_ONLY/DISABLED`：

``` text
blocks new submissions
```

但不删除已提交 exchange Orders。

------------------------------------------------------------------------

# 171. DISABLED and Open Orders

V1 不自动 cancel 所有 open Orders。

原因：

``` text
cancel-all itself is side effect
and may race with fills
```

需要显式 operator cancel/recovery workflow。

------------------------------------------------------------------------

# 172. Emergency Stop Semantics

`DISABLED`：

``` text
stop new automatic external side effects
```

不是：

``` text
pretend existing exchange orders disappeared
```

------------------------------------------------------------------------

# 173. Rate Limit Budget

实现：

``` text
BinanceRateLimitTracker
```

读取可用 response metadata/header where available。

------------------------------------------------------------------------

# 174. Rate Limit Categories

至少区分：

``` text
request weight
order count
connection/subscription limits
```

------------------------------------------------------------------------

# 175. Rate Limit Readiness

接近 hard limit：

``` text
degrade/throttle new entry
```

但必须为：

``` text
recovery query
risk-reducing exit
```

保留预算。

------------------------------------------------------------------------

# 176. Priority

建议：

``` text
P0 recovery/reconciliation
P1 risk-reducing SELL
P2 new BUY
P3 non-critical refresh
```

------------------------------------------------------------------------

# 177. No Retry Storm

rate limit / outage 时：

``` text
bounded exponential backoff
jitter if operational only
```

注意：

``` text
jitter may affect scheduling
but not business identity/economics
```

------------------------------------------------------------------------

# 178. Randomness

如果 backoff jitter 使用随机数：

``` text
仅 operational timing
```

不得进入：

``` text
order quantity
price
clientOrderId
decision
```

------------------------------------------------------------------------

# 179. Circuit Breaker

可实现轻量：

``` text
CLOSED
OPEN
HALF_OPEN
```

针对 private execution channel。

------------------------------------------------------------------------

# 180. Circuit Breaker OPEN

``` text
new BUY blocked
```

risk-reducing exit 是否尝试取决于：

``` text
channel actually callable
```

不得用 circuit breaker 伪装 exchange truth。

------------------------------------------------------------------------

# 181. Auth Failure

立即：

``` text
ExecutionChannelReadiness = AUTH_FAILED
LiveReadiness NOT_READY
```

------------------------------------------------------------------------

# 182. Permission Failure

同样阻止新 side effects。

------------------------------------------------------------------------

# 183. Symbol Trading Status

submit 前必须确认：

``` text
symbol supports trading
```

------------------------------------------------------------------------

# 184. Filter Revision Race

若 admission 后 SymbolTradingRules revision 改变：

``` text
re-normalize/revalidate before send
```

------------------------------------------------------------------------

# 185. Do Not Mutate Intent Economics Silently

若新 filters 导致 quantity/quote amount 变化超出允许 normalization：

``` text
reject
```

不要悄悄把 2000 USDT 订单改成 1500 USDT，除非 policy 明确定义允许范围。

------------------------------------------------------------------------

# 186. Execution Normalization Evidence

Order evidence 保存：

``` text
requested amount
normalized amount
rules revision
normalization reason
fee safety reserve
```

------------------------------------------------------------------------

# 187. Slippage

Live 不使用模拟 slippage model。

实际：

``` text
Fill prices
```

authoritative。

------------------------------------------------------------------------

# 188. Price Guard V1

可选 execution safety：

``` text
maxDecisionToSubmitAge
```

如果信号/ExecutionRequest 太旧：

``` text
reject before send
```

------------------------------------------------------------------------

# 189. No Synthetic Slippage Reject

V1 不基于：

``` text
predicted market slippage
```

做复杂 order-book gate。

------------------------------------------------------------------------

# 190. Market Order Risk

UI/日志明确：

``` text
MARKET order final price not guaranteed
```

但不在业务中伪造 execution price。

------------------------------------------------------------------------

# 191. Fill Model

沿用 05D：

``` text
Fill
├── fillId
├── orderId
├── exchange
├── exchangeTradeId
├── quantity
├── price
├── quoteQuantity
├── feeAsset
├── feeQuantity
├── feeQuoteValue
├── executedAt
├── receivedAt
└── source
```

------------------------------------------------------------------------

# 192. Live Fill Source

``` text
source = BINANCE_LIVE
```

------------------------------------------------------------------------

# 193. exchangeTradeId Unique

建议 DB：

``` text
UNIQUE(exchange, symbol, exchange_trade_id)
```

如 Binance trade ID scope 按 symbol，则必须包含 symbol。

------------------------------------------------------------------------

# 194. Exchange Order ID Scope

同样不要假定全局唯一。

建议：

``` text
UNIQUE(account_binding_id, symbol, exchange_order_id)
```

------------------------------------------------------------------------

# 195. clientOrderId Unique

QSP namespace 内：

``` text
UNIQUE(account_binding_id, client_order_id)
```

------------------------------------------------------------------------

# 196. Fill Quote Quantity

优先使用 authoritative exchange field。

如必须计算：

``` text
price * quantity
```

要保留：

``` text
calculation source
```

------------------------------------------------------------------------

# 197. Cumulative Quote Quantity

Order observation 中可保存。

但最终 PnL：

``` text
Σ Fill quote quantities
```

为主。

------------------------------------------------------------------------

# 198. Fill Ordering

同 Order 多 Fill：

``` text
executedAt
then stable exchangeTradeId
```

用于 deterministic projection。

------------------------------------------------------------------------

# 199. Same Timestamp

不得假定 executedAt 唯一。

------------------------------------------------------------------------

# 200. Event Processing Transaction

单 private event：

``` text
load inbox
→ map observations
→ apply Fill idempotently
→ apply Order monotonic state
→ publish after-commit events
→ mark inbox processed
```

事务应 bounded。

------------------------------------------------------------------------

# 201. Poison Event

持续解析/处理失败：

``` text
processingStatus = FAILED
ExecutionChannelReadiness DEGRADED
trigger reconciliation
alert
```

不得无限重试堵死 stream。

------------------------------------------------------------------------

# 202. Dead-Letter Semantics

可使用：

``` text
FAILED inbox rows
```

作为 operational dead letter。

V1 不需要 Kafka DLQ。

------------------------------------------------------------------------

# 203. Fill Event

成功新增 Fill 后发布：

``` text
OrderFilledEvent
```

沿用现有 contract。

------------------------------------------------------------------------

# 204. Order State Event

可发布：

``` text
OrderStateChangedEvent
```

用于 projection/UI/recovery。

------------------------------------------------------------------------

# 205. Event Ordering

Domain event bus 不保证跨事务 global total order。

消费者必须：

``` text
idempotent
revision-aware
```

------------------------------------------------------------------------

# 206. Redis

Redis 可缓存：

``` text
execution channel state
latest stream heartbeat
rate-limit projection
```

但不是：

``` text
Order/Fill source of truth
```

------------------------------------------------------------------------

# 207. PostgreSQL Source of Truth

必须持久化：

``` text
Order
Fill
submit attempts
recovery attempts
private event inbox
relevant channel/recovery audit
```

------------------------------------------------------------------------

# 208. Persistence Additions

建议：

``` text
order_submit_attempt
order_recovery_attempt
exchange_private_event_inbox
live_execution_channel_state_history
```

Order/Fill 主表沿用 05D。

------------------------------------------------------------------------

# 209. order_submit_attempt

建议：

``` text
id UUID PRIMARY KEY
order_id UUID NOT NULL
attempt_no INTEGER NOT NULL
transport VARCHAR NOT NULL
request_fingerprint VARCHAR NOT NULL
started_at TIMESTAMPTZ NOT NULL
completed_at TIMESTAMPTZ NULL
outcome VARCHAR NULL
exchange_status VARCHAR NULL
exchange_error_code VARCHAR NULL
exchange_error_category VARCHAR NULL
response_fingerprint VARCHAR NULL
ambiguity_reason VARCHAR NULL
UNIQUE(order_id, attempt_no)
```

------------------------------------------------------------------------

# 210. V1 Placement Attempt Count

自动 placement：

``` text
attempt_no = 1
```

不得自动创建 attempt 2 来"试试看"。

------------------------------------------------------------------------

# 211. Query Attempts Separate

query/recovery 放：

``` text
order_recovery_attempt
```

不是第二 submit attempt。

------------------------------------------------------------------------

# 212. exchange_private_event_inbox

按 94 节。

建议索引：

``` text
(account_binding_id, processing_status, received_at)
(payload_hash)
(exchange_event_key)
```

------------------------------------------------------------------------

# 213. Payload Encryption/Protection

private event payload 可能包含账户事实。

按生产数据安全要求：

``` text
restricted access
retention
redaction
```

------------------------------------------------------------------------

# 214. No Credential in Raw Payload

adapter 在落 inbox 前必须去除任何不应保存的认证材料。

------------------------------------------------------------------------

# 215. Execution Channel State

建议：

``` text
LiveExecutionChannelState
├── accountBindingId
├── state
├── connectionGeneration
├── subscriptionRef nullable
├── connectedAt nullable
├── lastEventAt nullable
├── lastSuccessfulPrivateCallAt nullable
├── lastFailureAt nullable
├── lastFailureCategory nullable
├── reconciliationRequired
├── stateRevision
└── observedAt
```

------------------------------------------------------------------------

# 216. connectionGeneration

每次完整 reconnect：

``` text
+1
```

便于审计 stale callback/event source。

------------------------------------------------------------------------

# 217. Stale Connection Event

旧 generation 迟到 callback：

``` text
可落 inbox
但必须带 generation
```

处理时仍以 exchange identity/idempotency 为准。

------------------------------------------------------------------------

# 218. Heartbeat

transport heartbeat 仅说明：

``` text
connection liveness
```

不说明：

``` text
account consistency
```

------------------------------------------------------------------------

# 219. Channel Health

至少考虑：

``` text
connection
authentication
subscription
last event/response
private call success
reconciliationRequired
```

------------------------------------------------------------------------

# 220. Public API

建议 `trading.api`：

``` text
ExecuteLiveOrderCommand
CancelLiveOrderCommand
RecoverLiveOrderCommand
GetLiveOrderExecutionQuery
ListUnresolvedLiveOrdersQuery
GetExecutionChannelStateQuery
```

------------------------------------------------------------------------

# 221. Internal Services

建议：

``` text
LiveExecutionService
LiveExecutionWorker
BinanceExecutionGateway
LiveOrderRequestFactory
LiveExecutionPreflightService
OrderSubmitOutcomeClassifier
LiveOrderObservationService
LiveFillObservationService
OrderRecoveryService
OrderRecoveryWatchdog
LiveOrderCancellationService
PrivateEventInboxService
PrivateEventProcessor
BinancePrivateStreamSupervisor
ExchangeTimeService
BinanceRateLimitTracker
```

------------------------------------------------------------------------

# 222. Account Integration

10C 使用 10B：

``` text
GetCurrentLiveReadinessQuery
GetLatestAccountSnapshotQuery
StartAccountReconciliationCommand
GetLiveTradingControlQuery
```

------------------------------------------------------------------------

# 223. Market Integration

submit preflight 可读取：

``` text
MarketReadiness
latest accepted market timestamp
```

不得读取 future/open candle 作为 strategy decision replacement。

------------------------------------------------------------------------

# 224. Strategy Integration

10C 不调用：

``` text
StrategyRuntime.evaluate()
```

------------------------------------------------------------------------

# 225. Position Integration

只通过 trading/portfolio 正常 application flow。

Binance adapter 不知道 Position aggregate repository。

------------------------------------------------------------------------

# 226. Live Order Request

exchange-neutral：

``` text
LiveOrderRequest
├── orderId
├── executionRequestId
├── accountRef
├── symbol
├── side
├── orderType
├── baseQuantity nullable
├── quoteOrderQuantity nullable
├── clientOrderId
├── rulesRevision
├── createdAt
└── requestFingerprint
```

------------------------------------------------------------------------

# 227. Exactly One Quantity Mode

MARKET：

``` text
BUY:
    quoteOrderQuantity != null
    baseQuantity == null

SELL:
    baseQuantity != null
    quoteOrderQuantity == null
```

V1。

------------------------------------------------------------------------

# 228. Request Immutability

一旦：

``` text
SUBMITTING
```

LiveOrderRequest economic fields immutable。

------------------------------------------------------------------------

# 229. Re-normalization Timing

re-normalization 必须发生在：

``` text
mark SUBMITTING
```

之前。

之后规则变化不允许修改已可能发送的 request。

------------------------------------------------------------------------

# 230. Submit Outcome Classifier

输入：

``` text
transport phase
whether bytes/request may have been sent
response status
exchange error
parse status
connection state
```

输出：

``` text
ACCEPTED / REJECTED / AMBIGUOUS
```

------------------------------------------------------------------------

# 231. Classifier Must Be Conservative

无法证明 definite reject：

``` text
AMBIGUOUS
```

------------------------------------------------------------------------

# 232. Classifier Unit Tests

必须覆盖：

``` text
failure before send
failure during write
timeout after write
valid exchange reject
valid accept
malformed response after send
connection close after request id assigned
duplicate clientOrderId
```

------------------------------------------------------------------------

# 233. Private Event Mapping Compatibility

Binance 新增 optional fields：

``` text
mapper must ignore/store unknown optional fields
```

不得因未知字段失败。

------------------------------------------------------------------------

# 234. Missing Required Field

若影响：

``` text
order identity
fill identity
quantity
price
fee
```

则：

``` text
poison event
reconciliation
```

------------------------------------------------------------------------

# 235. Exchange Status Mapping

必须集中：

``` text
BinanceOrderStatusMapper
```

映射到 QSP 05D status。

------------------------------------------------------------------------

# 236. Unknown Exchange Status

不得默认：

``` text
FAILED
```

记录：

``` text
UNKNOWN_EXCHANGE_ORDER_STATUS
```

并触发 reconciliation。

------------------------------------------------------------------------

# 237. STP / Expiry

若 Binance 因 self-trade prevention 等导致：

``` text
EXPIRED / prevented quantity
```

保留 exchange evidence。

V1 不自行推断成交。

------------------------------------------------------------------------

# 238. Prevented Match

如果没有 Fill：

``` text
不创建 Fill
```

Order 按 authoritative terminal status。

------------------------------------------------------------------------

# 239. Self-Trade Prevention Policy

V1 不主动构建多订单策略。

仍必须从 Symbol/account capabilities 获取合法：

``` text
selfTradePreventionMode
```

或使用 exchange-supported default。

不得 hardcode 一个不支持的 mode。

------------------------------------------------------------------------

# 240. Open Order Count

submit 前/响应后可记录 Binance order-count/rate-limit metadata。

不得用它替代本地 Position limit。

------------------------------------------------------------------------

# 241. Binance Order Limits

exchange max order/filter reject：

``` text
ExchangeErrorCategory.FILTER_REJECT
```

并保留原 code/message sanitized。

------------------------------------------------------------------------

# 242. Insufficient Balance

若 execution-time exchange 返回：

``` text
insufficient balance
```

这是强信号：

``` text
account facts changed
```

流程：

``` text
Order REJECTED if definite
→ trigger BALANCE_DRIFT reconciliation
→ degrade new entry readiness
```

------------------------------------------------------------------------

# 243. Filter Reject After Local Validation

流程：

``` text
Order REJECTED
→ mark SymbolTradingRules potentially stale
→ refresh exchange info
→ no automatic resubmit
```

------------------------------------------------------------------------

# 244. Timestamp Reject

若明确未创建 Order：

``` text
Order REJECTED
→ refresh ExchangeTimeService
```

不自动 resubmit同 economic intent in V1。

------------------------------------------------------------------------

# 245. Auth Reject

``` text
Order REJECTED if definite
ExecutionChannel AUTH_FAILED
LiveReadiness NOT_READY
```

------------------------------------------------------------------------

# 246. Temporary Exchange Error

如果明确 request 未进入 order creation：

``` text
definite reject
```

否则：

``` text
UNKNOWN
```

------------------------------------------------------------------------

# 247. Network Timeout

默认：

``` text
UNKNOWN
```

除非 transport 能证明 request bytes 从未发送。

------------------------------------------------------------------------

# 248. DNS/Connect Failure Before Send

可证明无 send：

``` text
REJECTED/FAILED_PRECONDITION
```

并可安全释放 reservation。

V1 仍不自动重新创建新 Order。

------------------------------------------------------------------------

# 249. Why No Auto Retry Even on Pre-Send Failure

保持 V1 行为简单、可审计。

未来可增加：

``` text
SafePreSendRetryPolicy
```

但不在 10C v1.0。

------------------------------------------------------------------------

# 250. Reconciliation Trigger Matrix

``` text
submit AMBIGUOUS
→ ORDER_AMBIGUITY

cancel AMBIGUOUS
→ ORDER_AMBIGUITY

private stream disconnect
→ PRIVATE_STREAM_RECONNECT

missing Fill
→ FILL_GAP

insufficient balance mismatch
→ BALANCE_DRIFT

orphan exchange order
→ existing 10B inconsistency
```

------------------------------------------------------------------------

# 251. Recovery Completion

一个 Order 只有在以下之一成立才算 ambiguity resolved：

``` text
exchange order found and authoritative state imported

or

10B bounded confirmation proves not found
with explicit confirmed outcome
```

------------------------------------------------------------------------

# 252. Confirmed Not Found

即使 confirmed not found：

``` text
不自动 replacement submit
```

释放/compensate 需要显式 application rule，并保留 recovery evidence。

------------------------------------------------------------------------

# 253. BUY Confirmed Not Found

可：

``` text
Order FAILED/REJECTED according to recovery outcome
release reservation
resolve PENDING_ENTRY
```

必须确保 confirmation policy 已满足。

------------------------------------------------------------------------

# 254. SELL Confirmed Not Found

可：

``` text
restore Position from PENDING_EXIT
```

前提：

``` text
no Fill
no exchange order
```

------------------------------------------------------------------------

# 255. Recovery Result

建议：

``` text
RESOLVED_FOUND
RESOLVED_NOT_FOUND
STILL_AMBIGUOUS
INCONSISTENT
FAILED
```

------------------------------------------------------------------------

# 256. No Position Reopen After Known Fill

SELL 即使后续 Order cancelled：

``` text
已发生的 partial Fill 永久有效
```

只把 remaining quantity 恢复为 sellable。

------------------------------------------------------------------------

# 257. PnL

Live PnL 只从：

``` text
actual Fill + actual fee
```

计算。

------------------------------------------------------------------------

# 258. No Live Simulation Model

禁止 Live 使用：

``` text
paper feeRate
backtest slippageRate
simulated fill price
```

覆盖真实事实。

------------------------------------------------------------------------

# 259. Frontend --- Orders

Live Order 详情展示：

``` text
ExecutionRequest
clientOrderId
exchangeOrderId
status
requested quantity/budget
normalized quantity/budget
submit attempt
exchange response summary
fills
fees
recovery state
reconciliation link
timestamps
```

------------------------------------------------------------------------

# 260. Frontend --- UNKNOWN

UNKNOWN 必须高可见：

``` text
Do not retry manually as a new order.
Recovery/reconciliation required.
```

------------------------------------------------------------------------

# 261. Frontend --- Recovery

展示：

``` text
recovery attempts
query evidence
latest exchange observation
reconciliation run
resolution
```

------------------------------------------------------------------------

# 262. Frontend --- Private Channel

System Status 展示：

``` text
connection state
subscription state
connection generation
last event time
last private-call success
reconciliation required
rate-limit health
time skew
```

------------------------------------------------------------------------

# 263. Frontend --- Cancel

Cancel action 必须显示：

``` text
requesting cancel does not guarantee cancellation
fills may race with cancel
```

------------------------------------------------------------------------

# 264. Frontend --- No Resubmit UNKNOWN

UI 不提供：

``` text
Retry as new order
```

按钮给 UNKNOWN。

------------------------------------------------------------------------

# 265. Observability Metrics

建议：

``` text
qsp_live_order_submit_total{outcome,side}
qsp_live_order_submit_duration_seconds{outcome}
qsp_live_order_unknown_total{side}
qsp_live_order_recovery_total{outcome,trigger}
qsp_live_order_recovery_duration_seconds{outcome}
qsp_live_cancel_total{outcome}
qsp_private_stream_state
qsp_private_stream_reconnect_total{reason}
qsp_private_event_inbox_total{type,result}
qsp_private_event_processing_lag_seconds
qsp_live_fill_total{side}
qsp_live_fill_processing_lag_seconds
qsp_exchange_error_total{category}
qsp_binance_time_skew_milliseconds
qsp_binance_rate_limit_utilization{type}
qsp_stale_live_orders
```

------------------------------------------------------------------------

# 266. No High Cardinality Tags

禁止：

``` text
orderId
clientOrderId
exchangeOrderId
tradeId
positionId
accountKey
strategyVersionId
```

作为 metric tag。

------------------------------------------------------------------------

# 267. Alerts

至少：

``` text
UNKNOWN order exists
UNKNOWN age threshold exceeded
private stream disconnected
reconnect loop
AUTH_FAILED
reconciliation failed after stream gap
poison private event
managed balance shortfall
orphan QSP order
time skew unsafe
rate-limit exhaustion
stale non-terminal MARKET order
```

------------------------------------------------------------------------

# 268. Structured Logs

建议字段：

``` text
orderId
executionRequestId
clientOrderId
exchangeOrderId
symbol
side
orderStatus
submitOutcome
errorCategory
recoveryTrigger
recoveryOutcome
exchangeTradeId
eventType
connectionGeneration
reconciliationRunId
```

------------------------------------------------------------------------

# 269. Log Redaction

不得记录：

``` text
API key
signature
secret
authorization payload
full credential
```

------------------------------------------------------------------------

# 270. Testing Strategy

测试层：

``` text
unit
domain/application
adapter contract
mock transport
PostgreSQL Testcontainers
WebSocket simulation
fault injection
recovery restart tests
architecture tests
optional Binance Spot Testnet smoke tests
```

------------------------------------------------------------------------

# 271. No Production Credential in CI

CI 不要求真实 production key。

------------------------------------------------------------------------

# 272. Testnet

可提供 profile：

``` text
binance-testnet
```

用于人工/受控 smoke。

Testnet 行为不能替代 fault injection。

------------------------------------------------------------------------

# 273. Fault Injection

必须能模拟：

``` text
timeout before send
timeout after send
connection reset
malformed response
duplicate response
event before response
event after response
duplicate event
out-of-order event
missing event
stream disconnect
process crash
DB failure after inbox
DB failure before outcome persist
rate limit
timestamp reject
auth reject
filter reject
insufficient balance
```

------------------------------------------------------------------------

# 274. Test --- Persist Before Submit

捕获 outbound call。

断言：

``` text
Order + clientOrderId + SUBMITTING
already committed
```

------------------------------------------------------------------------

# 275. Test --- No DB Transaction Over Network

adapter call 时无长业务 transaction。

------------------------------------------------------------------------

# 276. Test --- Duplicate ExecutionRequest

并发 execute same request。

只有一个 Order、一次 placement side effect。

------------------------------------------------------------------------

# 277. Test --- MARKET BUY Uses quoteOrderQty

断言：

``` text
BUY has quoteOrderQty
BUY has no base quantity
```

------------------------------------------------------------------------

# 278. Test --- MARKET SELL Uses quantity

断言：

``` text
SELL has base quantity
SELL has no quoteOrderQty
```

------------------------------------------------------------------------

# 279. Test --- BUY Fee Safety

reserved 2000，maxFeeRate 配置。

请求 spend 不超过安全预算。

------------------------------------------------------------------------

# 280. Test --- Actual Fee Overrides Safety Estimate

最终 PnL 使用 Fill actual commission。

------------------------------------------------------------------------

# 281. Test --- Base Fee BUY

acquired quantity 正确扣 base fee。

------------------------------------------------------------------------

# 282. Test --- Quote Fee BUY

AcquisitionCost 正确加 quote fee。

------------------------------------------------------------------------

# 283. Test --- Third Asset Fee

原 fee 保存，quote valuation 正确。

------------------------------------------------------------------------

# 284. Test --- SELL Fee

NetSellIncome 使用 actual fee。

------------------------------------------------------------------------

# 285. Test --- Precision

不 hardcode 8 decimals。

------------------------------------------------------------------------

# 286. Test --- SELL Dust

无法满足 filter 时不 submit、不 fake-close。

------------------------------------------------------------------------

# 287. Test --- Execution-Time Readiness Drop

05C 已 admission，但 submit 前 readiness 下降。

无 external send。

------------------------------------------------------------------------

# 288. Test --- Position Changed Before SELL Send

remainingQuantity 变化。

重新验证并阻止 stale request。

------------------------------------------------------------------------

# 289. Test --- Reservation Lost Before BUY Send

不 submit。

------------------------------------------------------------------------

# 290. Test --- Definite Local Failure

before send failure → no UNKNOWN。

------------------------------------------------------------------------

# 291. Test --- Definite Exchange Reject

filter reject → REJECTED。

------------------------------------------------------------------------

# 292. Test --- Timeout After Send

→ UNKNOWN。

------------------------------------------------------------------------

# 293. Test --- Connection Reset During Write

无法证明 no send → UNKNOWN。

------------------------------------------------------------------------

# 294. Test --- DNS Failure Before Send

可证明 no send → definite failure。

------------------------------------------------------------------------

# 295. Test --- Malformed Response After Send

→ UNKNOWN。

------------------------------------------------------------------------

# 296. Test --- Duplicate clientOrderId

query existing order，不新建 order。

------------------------------------------------------------------------

# 297. Test --- No Automatic Placement Attempt 2

任何 V1 failure/UNKNOWN 都不自动产生 second placement attempt。

------------------------------------------------------------------------

# 298. Test --- UNKNOWN Keeps BUY Reservation

frozenCapital 保留。

------------------------------------------------------------------------

# 299. Test --- UNKNOWN Keeps PENDING_ENTRY

slot 不释放。

------------------------------------------------------------------------

# 300. Test --- SELL UNKNOWN Keeps PENDING_EXIT

不回 OPEN 后重卖。

------------------------------------------------------------------------

# 301. Test --- Response ACCEPTED NEW

Order → SUBMITTED。

------------------------------------------------------------------------

# 302. Test --- Response FILLED

通过 observation path 创建 Fill 并 FILLED。

------------------------------------------------------------------------

# 303. Test --- Event Before Response

executionReport FILLED 先到。

后续 ACK 不回退。

------------------------------------------------------------------------

# 304. Test --- Duplicate executionReport

一条 Fill。

------------------------------------------------------------------------

# 305. Test --- Out-of-Order Status

FILLED 后 NEW event。

状态不回退。

------------------------------------------------------------------------

# 306. Test --- Old Event Contains Missing Fill

即使 eventTime 旧，missing unique Fill 仍导入。

------------------------------------------------------------------------

# 307. Test --- Cumulative Quantity Mismatch

exchange cumulative \> local Fill sum。

不 synthetic Fill，触发 reconciliation。

------------------------------------------------------------------------

# 308. Test --- Actual Commission

Fill commission exact persistence。

------------------------------------------------------------------------

# 309. Test --- Partial BUY

多 Fill incremental Position 正确。

------------------------------------------------------------------------

# 310. Test --- Partial SELL

remaining quantity/cost basis/PnL 正确。

------------------------------------------------------------------------

# 311. Test --- Final BUY Fill

unused reservation release。

------------------------------------------------------------------------

# 312. Test --- Cancel Pending

cancel send 前持久化 CANCEL_PENDING。

------------------------------------------------------------------------

# 313. Test --- Cancel Accepted Then Fill

Fill 仍应用。

最终按 exchange truth。

------------------------------------------------------------------------

# 314. Test --- Cancel Ambiguous

不标 CANCELLED。

query/recovery。

------------------------------------------------------------------------

# 315. Test --- Cancel Already Filled

最终 FILLED。

------------------------------------------------------------------------

# 316. Test --- Cancel Partial

partial Fill 保留，remaining 恢复 sellable when terminal cancel
confirmed。

------------------------------------------------------------------------

# 317. Test --- Inbox Before Processing

event 已 commit inbox 后才业务 apply。

------------------------------------------------------------------------

# 318. Test --- Crash After Inbox Commit

restart 后 event 可继续处理。

------------------------------------------------------------------------

# 319. Test --- Crash After Fill Commit Before Inbox Processed

restart 重处理不重复 Fill。

------------------------------------------------------------------------

# 320. Test --- Unknown Private Event

stream 不 crash。

------------------------------------------------------------------------

# 321. Test --- Unknown Critical Event

channel degrade + reconciliation。

------------------------------------------------------------------------

# 322. Test --- Balance Event Does Not Mutate Portfolio Capital

exchange balance event 只更新 account projection。

------------------------------------------------------------------------

# 323. Test --- Balance Event Does Not Create Fill

不从 delta 推断成交。

------------------------------------------------------------------------

# 324. Test --- Stream Disconnect

allowNewEntry false。

------------------------------------------------------------------------

# 325. Test --- Socket Reconnect Alone Not READY

未 reconciliation 时仍 blocked。

------------------------------------------------------------------------

# 326. Test --- Reconnect + Reconciliation

补齐 missing Fill 后恢复 readiness。

------------------------------------------------------------------------

# 327. Test --- Duplicate Connections

同 Fill 从两个 connection generation 到达。

只一条 Fill。

------------------------------------------------------------------------

# 328. Test --- Startup SUBMITTING Found

query，不 blind fail。

------------------------------------------------------------------------

# 329. Test --- Startup UNKNOWN

按 10B recovery。

------------------------------------------------------------------------

# 330. Test --- Startup SUBMITTED

query + missing trades。

------------------------------------------------------------------------

# 331. Test --- Startup PARTIALLY_FILLED

补齐 Fill/terminal status。

------------------------------------------------------------------------

# 332. Test --- Startup CANCEL_PENDING

query truth。

------------------------------------------------------------------------

# 333. Test --- Recovery Idempotent

重复 N 次经济结果不变。

------------------------------------------------------------------------

# 334. Test --- Recovery Found

RESOLVED_FOUND。

------------------------------------------------------------------------

# 335. Test --- Recovery Confirmed Not Found BUY

释放 reservation only after confirmation。

------------------------------------------------------------------------

# 336. Test --- Recovery Confirmed Not Found SELL

无 Fill 后才恢复 Position。

------------------------------------------------------------------------

# 337. Test --- Still Ambiguous

保持 frozen/PENDING state。

------------------------------------------------------------------------

# 338. Test --- Stale Order Watchdog

stale MARKET 触发 query，不 resubmit。

------------------------------------------------------------------------

# 339. Test --- UNKNOWN Alert

超过 threshold 发 alert。

------------------------------------------------------------------------

# 340. Test --- Manual Recovery

只 query/reconcile，不手工改 status。

------------------------------------------------------------------------

# 341. Test --- Champion Change Mid-Flight

existing Order lineage 不变。

------------------------------------------------------------------------

# 342. Test --- Control EXIT_ONLY Mid-Flight

已有 BUY Order 不被伪删除；新 BUY blocked。

------------------------------------------------------------------------

# 343. Test --- DISABLED Does Not Pretend Cancel

已有 Order 继续 recovery。

------------------------------------------------------------------------

# 344. Test --- Rate Limit Priority

recovery/SELL 优先于 new BUY。

------------------------------------------------------------------------

# 345. Test --- Auth Failure

channel AUTH_FAILED，readiness NOT_READY。

------------------------------------------------------------------------

# 346. Test --- Time Skew

超过 threshold 不 submit。

------------------------------------------------------------------------

# 347. Test --- Timestamp Reject

refresh time；V1 不 auto resubmit。

------------------------------------------------------------------------

# 348. Test --- Filter Revision Changed

submit 前 revalidate。

------------------------------------------------------------------------

# 349. Test --- Filter Reject Triggers Rule Refresh

不 auto resubmit。

------------------------------------------------------------------------

# 350. Test --- Insufficient Balance Triggers Reconciliation

definite reject + BALANCE_DRIFT。

------------------------------------------------------------------------

# 351. Test --- Live Has No Simulated Slippage

Fill price = exchange fact。

------------------------------------------------------------------------

# 352. Test --- Live Has No Simulated Fee Override

fee = exchange fact。

------------------------------------------------------------------------

# 353. Test --- Fill ID Scope

same trade id on different symbol 不冲突；same symbol/account duplicate
被拒绝。

------------------------------------------------------------------------

# 354. Test --- Exchange Order ID Scope

正确 account+symbol uniqueness。

------------------------------------------------------------------------

# 355. Test --- clientOrderId Uniqueness

same account duplicate local id 不允许。

------------------------------------------------------------------------

# 356. Test --- Same Timestamp Fills

稳定 trade ID ordering。

------------------------------------------------------------------------

# 357. Test --- Poison Event

不会无限阻塞 inbox。

------------------------------------------------------------------------

# 358. Test --- Events After Commit

OrderFilledEvent 只在 Fill commit 后发布。

------------------------------------------------------------------------

# 359. Test --- Redis Loss

不丢 Order/Fill/recovery truth。

------------------------------------------------------------------------

# 360. Test --- PostgreSQL Restart

可恢复 unresolved orders。

------------------------------------------------------------------------

# 361. Architecture Tests

至少：

``` text
strategy does not depend on Binance adapter
portfolio does not depend on Binance DTO
account domain does not depend on Binance DTO
trading domain does not depend on Binance DTO
Binance adapter does not access PositionRepository directly
Binance adapter does not access PortfolioRepository directly
ExecutionGateway does not evaluate strategy
LiveExecutionWorker does not call StrategyRuntime
private event mapper stays internal
credential provider stays infrastructure
```

------------------------------------------------------------------------

# 362. PostgreSQL Testcontainers

覆盖：

``` text
ExecutionRequest → one Order uniqueness
clientOrderId uniqueness
exchangeOrderId scope uniqueness
exchangeTradeId scope uniqueness
submit attempt uniqueness
private inbox dedup
Fill idempotency
out-of-order state monotonicity
UNKNOWN persistence
reservation retention
recovery attempt persistence
crash recovery
concurrent worker claim
```

------------------------------------------------------------------------

# 363. WebSocket Simulation

测试 server 必须能控制：

``` text
response delay
response loss
disconnect point
event order
duplicate events
subscription failure
auth failure
reconnect
```

------------------------------------------------------------------------

# 364. Performance

V1 不是 HFT，但必须避免明显阻塞。

目标：

``` text
private event inbox append:
    bounded low latency

event processing:
    no unbounded queue

recovery:
    paged/bounded

worker:
    bounded concurrency

WebSocket callback:
    no long DB/network workflow inline
```

------------------------------------------------------------------------

# 365. Callback Rule

WebSocket callback：

``` text
parse envelope
sanitize
persist/enqueue inbox
return
```

不要直接在 callback 内：

``` text
reconcile entire account
run strategy
wait for long transaction
```

------------------------------------------------------------------------

# 366. Backpressure

private event processing backlog 超过阈值：

``` text
ExecutionChannelReadiness DEGRADED
new entry blocked
```

------------------------------------------------------------------------

# 367. Processing Lag

配置：

``` text
qsp.live.private-event-max-processing-lag
```

超过则 degrade。

------------------------------------------------------------------------

# 368. Execution Configuration

建议：

``` text
qsp.live.execution.enabled
qsp.live.order-stale-threshold
qsp.live.unknown-order-alert-threshold
qsp.live.private-event-max-processing-lag
qsp.binance.recv-window
qsp.binance.max-safe-time-skew
qsp.binance.private-query-timeout
qsp.binance.order-submit-timeout
qsp.binance.cancel-timeout
qsp.binance.recovery-query-limit
qsp.binance.max-fee-safety-rate
```

------------------------------------------------------------------------

# 369. Safe Defaults

默认：

``` text
qsp.live.execution.enabled=false
```

即使：

``` text
qsp.live-trading.enabled=true
```

若 execution adapter 未显式开启，也不能真实下单。

------------------------------------------------------------------------

# 370. Double Live Guard

真实 side effect 要求：

``` text
qsp.live-trading.enabled=true
AND
qsp.live.execution.enabled=true
AND
LiveTradingControl permits action
AND
LiveReadiness permits action
AND
TradeEligibility passed
AND
execution-time preflight passed
```

------------------------------------------------------------------------

# 371. Test Environment Guard

生产 account binding 必须：

``` text
environment=PRODUCTION
```

测试 adapter/account 不得被误认为 production。

------------------------------------------------------------------------

# 372. Production Guard

可增加：

``` text
qsp.binance.environment=PRODUCTION|TESTNET
```

binding 与 runtime environment 不一致：

``` text
hard block
```

------------------------------------------------------------------------

# 373. Credential Environment Match

production credentialRef 不可在 testnet binding 使用，反之亦然。

------------------------------------------------------------------------

# 374. No Secret Frontend

frontend 只能看到：

``` text
credential configured: yes/no
credential ref masked alias
permission/readiness
```

------------------------------------------------------------------------

# 375. Implementation Tasks

## Task 1 --- Live Execution Domain/Application Contracts

实现：

``` text
ExecutionResult ACCEPTED/REJECTED/AMBIGUOUS
LiveOrderRequest
SubmitOutcome
CancelOutcome
RecoveryResult
ExchangeErrorCategory
```

## Task 2 --- Stable clientOrderId

实现：

``` text
BinanceClientOrderIdCodec
DB uniqueness
namespace validation
```

## Task 3 --- Live Order Request Factory

实现：

``` text
MARKET BUY quoteOrderQty
MARKET SELL quantity
filter normalization
fee safety
evidence
```

## Task 4 --- Execution-Time Preflight

实现 43 节全部 checks。

## Task 5 --- Order Persistence/Claim

实现：

``` text
ExecutionRequest uniqueness
Order CREATED
SUBMITTING transaction
worker claim
```

## Task 6 --- Binance Signed Client

实现：

``` text
submit
query
cancel
time
error mapping
```

transport details仅 internal。

## Task 7 --- Credential/Signer

实现：

``` text
BinanceCredentialProvider
BinanceRequestSigner
secret redaction
```

## Task 8 --- Exchange Time

实现：

``` text
offset refresh
skew health
signed timestamp
recvWindow
```

## Task 9 --- Submit Outcome Classifier

保守分类：

``` text
ACCEPTED
REJECTED
AMBIGUOUS
```

## Task 10 --- BinanceExecutionGateway

实现真实 `ExecutionGateway` adapter。

## Task 11 --- Submit Attempts

append-only audit。

## Task 12 --- User Data Stream

实现：

``` text
BinancePrivateStreamSupervisor
authentication/subscription
lifecycle
reconnect
generation
```

## Task 13 --- Private Event Inbox

实现：

``` text
persist-before-process
dedup
backpressure
poison handling
```

## Task 14 --- executionReport Mapping

实现 Order/Fill observations。

## Task 15 --- Fill Application

复用 05D：

``` text
actual price
actual quantity
actual fee
idempotency
```

## Task 16 --- Order Observation

monotonic state application。

## Task 17 --- Cancel

实现：

``` text
CANCEL_PENDING
cancel outcome
race-safe Fill handling
ambiguous recovery
```

## Task 18 --- Recovery

实现：

``` text
startup recovery
UNKNOWN recovery
SUBMITTING recovery
SUBMITTED recovery
PARTIALLY_FILLED recovery
CANCEL_PENDING recovery
```

## Task 19 --- Watchdog

实现 stale non-terminal query。

## Task 20 --- Reconciliation Integration

实现 250 节 trigger matrix。

## Task 21 --- Rate Limit / Circuit Health

实现：

``` text
rate limit tracker
priority
bounded backoff
channel degradation
```

## Task 22 --- Live Safety Guards

实现：

``` text
live trading flag
live execution flag
environment match
control
readiness
eligibility
preflight
```

## Task 23 --- Persistence

Flyway/jOOQ：

``` text
order_submit_attempt
order_recovery_attempt
exchange_private_event_inbox
live_execution_channel_state_history
```

及 Order/Fill 必需字段/约束。

## Task 24 --- Public API

实现 220 节。

## Task 25 --- Frontend

实现 259\~264 节。

## Task 26 --- Observability

实现 265\~269 节。

## Task 27 --- Fault Injection Tests

实现 270\~360 节关键路径。

## Task 28 --- Architecture/Testcontainers

实现 361\~364 节。

------------------------------------------------------------------------

# 376. Acceptance Criteria

完成后必须满足：

1.  Live Execution 与 Strategy Runtime 分离。
2.  Live Execution 与 TradeEligibility 分离。
3.  ExecutionRequest 与 Binance DTO 分离。
4.  Order 在 external side effect 前持久化。
5.  stable clientOrderId 在 side effect 前持久化。
6.  SUBMITTING 在 side effect 前持久化。
7.  network call 不跨长 DB transaction。
8.  ExecutionResult 只描述调用已知结果。
9.  ACCEPTED 不等于 FILLED。
10. REJECTED 只用于 definite no-order outcome。
11. AMBIGUOUS 用于无法证明 accepted/rejected。
12. AMBIGUOUS 映射 UNKNOWN。
13. UNKNOWN 非 terminal。
14. UNKNOWN 不 blind retry。
15. UNKNOWN 不换 clientOrderId。
16. UNKNOWN 先 query exact clientOrderId。
17. startup stale SUBMITTING 不直接 FAILED。
18. V1 Live order type 为 MARKET。
19. V1 BUY 使用 quoteOrderQty。
20. V1 SELL 使用 base quantity。
21. BUY 不超过 reserved quote budget。
22. fee safety policy 显式。
23. fee safety estimate 不替代 actual fee。
24. BUY base fee 正确减少 acquired quantity。
25. BUY quote fee 正确进入 AcquisitionCost。
26. third-asset fee 原样保存。
27. third-asset fee 可得到 quote valuation。
28. SELL fee 进入 NetSellIncome。
29. precision 不 hardcode。
30. SELL quantity floorToStep。
31. dust 不 fake close。
32. submit 前重新检查 readiness。
33. submit 前重新检查 control。
34. submit 前重新检查 account permission。
35. submit 前重新检查 symbol rules。
36. submit 前重新检查 free balance。
37. submit 前重新检查 ExecutionRequest active。
38. SELL 前重新检查 Position。
39. BUY 前重新检查 reservation。
40. pre-send failure 不标 UNKNOWN。
41. one ExecutionRequest 对应 one logical Order。
42. DB unique constraint 防重复 Order。
43. duplicate execute 不产生第二 side effect。
44. SubmitAttempt append-only。
45. V1 自动 placement attempt 只有一次。
46. request fingerprint canonical。
47. signature 不进入 request fingerprint。
48. API key 不进入 request fingerprint。
49. ExchangeTimeService 独立于 QspClock。
50. time skew 可阻止 submit。
51. recvWindow 显式 bounded。
52. timestamp failure 不靠无限放大 recvWindow。
53. credential 只在 infrastructure。
54. secret 不进入 domain。
55. secret 不进入 event。
56. secret 不进入 DB。
57. secret 不进入 frontend。
58. secret 不进入 logs。
59. signer 封装。
60. Binance transport DTO 不泄露。
61. Binance mapper 集中。
62. exchange error taxonomy 集中。
63. application 不散落 Binance numeric error code。
64. error category 不直接等于 Order outcome。
65. definite local pre-send error 可安全分类。
66. definite exchange reject → REJECTED。
67. ambiguous transport → UNKNOWN。
68. duplicate clientOrderId 触发 query。
69. duplicate clientOrderId 不创建第二 Order。
70. submit response 通过 observation path 应用。
71. submit response 不直接 mutate Position。
72. private event 可早于 submit response。
73. late ACK 不回退 FILLED。
74. Order state monotonic。
75. SUBMITTING 可跳到 FILLED。
76. UNKNOWN 可恢复到 FILLED。
77. PARTIALLY_FILLED 可到 CANCELLED。
78. FAILED 不用于 unresolved external side effect。
79. User Data Stream gateway 完成。
80. private transport 细节封装。
81. executionReport 映射 exchange-neutral event。
82. exchangeOrderId 保存。
83. exchangeTradeId 保存。
84. clientOrderId 保存。
85. transactionTime/eventTime/receivedAt 分离。
86. Fill executedAt 使用 exchange fact。
87. private raw event 可审计。
88. raw event 不含 secret。
89. private event inbox append-only。
90. inbox 在 business apply 前持久化。
91. inbox 支持 dedup。
92. Fill idempotency 是最终防线。
93. duplicate order observation 无重复 side effect。
94. out-of-order event 不仅按时间丢弃。
95. old event 中 missing Fill 仍可应用。
96. Fill 先按 unique identity 应用。
97. cumulative filled quantity 可验证。
98. cumulative mismatch 不 synthetic Fill。
99. cumulative mismatch 触发 reconciliation。
100. actual commission 进入 Fill。
101. estimate 不替代 commission。
102. one exchange trade → one Fill。
103. partial BUY incremental accounting。
104. partial SELL incremental accounting。
105. full fill 正确 terminal。
106. cancel 是 Order lifecycle operation。
107. CANCEL_PENDING side effect 前持久化。
108. cancel accepted 不等于 final cancelled。
109. cancel/fill race 保留 Fill。
110. cancel ambiguous 不假定 cancelled。
111. cancel already-filled 恢复 FILLED。
112. V1 不实现 time-based MARKET auto-cancel。
113. private stream lifecycle typed。
114. socket READY 不等于 reconciliation。
115. disconnect 立即 block new entry。
116. disconnect 不假定 exchange orders 停止。
117. reconnect 后必须 reconciliation。
118. socket reconnect alone 不恢复 entry。
119. subscription/session rotation 由 adapter 处理。
120. one logical private stream supervisor/account。
121. duplicate connection handover 仍幂等。
122. unknown optional event field 不 crash。
123. unknown critical event degrade + reconcile。
124. balance event 不 mutate Portfolio capital。
125. balance event 不推断 Fill。
126. startup 先 recovery 再新 execution。
127. startup 扫描 SUBMITTING。
128. startup 扫描 UNKNOWN。
129. startup 扫描 CANCEL_PENDING。
130. startup 扫描 SUBMITTED。
131. startup 扫描 PARTIALLY_FILLED。
132. recovery priority 明确。
133. SUBMITTING recovery 先 query。
134. not-found SUBMITTING 不 auto resubmit。
135. UNKNOWN recovery 复用 10B policy。
136. SUBMITTED recovery 补 Fill。
137. PARTIALLY_FILLED recovery 补 Fill。
138. CANCEL_PENDING recovery 查询 truth。
139. recovery idempotent。
140. recovery attempt 可审计。
141. recovery trigger typed。
142. stale non-terminal watchdog 完成。
143. watchdog 只 query/recover。
144. UNKNOWN age alert 完成。
145. manual recovery 不允许手改 exchange truth。
146. worker 不 poll strategy。
147. worker 不调用 StrategyRuntime。
148. worker claim DB-safe。
149. 不只依赖 synchronized。
150. ExecutionRequest status 不复制 Order status。
151. ExecutionRequest COMPLETED 不代表 FILLED。
152. BUY definite pre-submit failure 可释放 reservation。
153. BUY definite reject 可释放 reservation。
154. BUY UNKNOWN 不释放 reservation。
155. BUY UNKNOWN 保留 PENDING_ENTRY。
156. SELL definite reject 可 compensation。
157. SELL UNKNOWN 保留 PENDING_EXIT。
158. partial SELL ambiguity 保留已知 Fill。
159. NO_CAPITAL 不阻止已有 Order recovery。
160. Champion change 不重写已有 Order。
161. StrategyVersion lineage 保留。
162. Live control change 不删除 exchange Order。
163. DISABLED 不自动 pretend cancel。
164. rate-limit tracker 完成。
165. recovery query 优先级高于 new BUY。
166. risk-reducing SELL 优先于 new BUY。
167. no retry storm。
168. operational jitter 不影响 business identity。
169. circuit health 可降级 readiness。
170. auth failure 进入 AUTH_FAILED。
171. permission failure 阻止 side effect。
172. symbol trading status submit 前验证。
173. rules revision 变化时 revalidate。
174. 不静默大幅改变 Intent economics。
175. normalization evidence 可审计。
176. Live 不使用 simulated slippage。
177. Live Fill price authoritative。
178. optional decision-to-submit age 可阻止 stale request。
179. V1 不构建 order-book slippage optimizer。
180. Fill schema 沿用 05D。
181. Live Fill source 明确。
182. exchangeTradeId scope uniqueness 正确。
183. exchangeOrderId scope uniqueness 正确。
184. clientOrderId account scope unique。
185. quote quantity source 可追溯。
186. final PnL 基于 Fill sum。
187. Fill ordering deterministic。
188. same timestamp 不作为唯一键。
189. private event processing transaction bounded。
190. poison event 不无限 retry。
191. failed inbox 可审计。
192. OrderFilledEvent after commit。
193. consumers idempotent/revision-aware。
194. Redis 不是 Order source of truth。
195. PostgreSQL 是 Order/Fill source of truth。
196. persistence additions 完成。
197. submit attempt table 完成。
198. recovery attempt table 完成。
199. private inbox table 完成。
200. execution channel history 完成。
201. payload 访问受控。
202. connectionGeneration 完成。
203. stale generation 不破坏 idempotency。
204. heartbeat 不等于 account consistency。
205. Public API 完成。
206. internal services boundary 完成。
207. account integration 只走 Public API。
208. market integration 不替代 Strategy。
209. strategy module 不依赖 Binance。
210. Position 只由标准 Fill path 更新。
211. LiveOrderRequest exchange-neutral。
212. BUY/SELL quantity mode exactly one。
213. SUBMITTING 后 request economics immutable。
214. normalization 在 SUBMITTING 前完成。
215. outcome classifier 保守。
216. classifier 覆盖 transport phase。
217. optional Binance fields forward-compatible。
218. missing critical event fields 触发 reconciliation。
219. exchange status mapping 集中。
220. unknown exchange status 不默认 FAILED。
221. STP/expiry evidence 保留。
222. prevented match 不伪造 Fill。
223. STP mode 不 hardcode unsupported value。
224. exchange order limits 与 QSP Position limit 分离。
225. insufficient balance 触发 balance reconciliation。
226. filter reject 触发 rules refresh。
227. filter reject 不 auto resubmit。
228. timestamp reject 不 auto resubmit。
229. auth reject 降低 readiness。
230. network timeout 默认 UNKNOWN。
231. connect failure before send 可 definite。
232. V1 即使 safe pre-send failure 也不 auto second placement。
233. recovery trigger matrix 完成。
234. ambiguity resolution 需要 found truth 或 confirmed not-found。
235. confirmed not-found 不自动 replacement。
236. BUY confirmed not-found 才能释放 reservation。
237. SELL confirmed not-found 且无 Fill 才能 restore Position。
238. recovery result typed。
239. partial Fill 永久保留。
240. Live PnL 只用 actual Fill/fee。
241. Paper fee/slippage 不覆盖 Live。
242. Orders UI 展示 submit/recovery lineage。
243. UNKNOWN UI 高可见。
244. UNKNOWN UI 无 Retry-as-new-order。
245. Recovery UI 可查看 evidence。
246. System Status 展示 private channel。
247. Cancel UI 说明 race。
248. metrics 完成。
249. metrics 无高基数 identity。
250. alerts 完成。
251. structured logs 完成。
252. log redaction 完成。
253. CI 不需要 production credential。
254. Testnet profile 可选。
255. fault injection 支持 before-send timeout。
256. fault injection 支持 after-send timeout。
257. fault injection 支持 disconnect。
258. fault injection 支持 duplicate/out-of-order event。
259. fault injection 支持 missing event。
260. fault injection 支持 DB crash points。
261. Persist Before Submit Test 通过。
262. No DB Transaction Over Network Test 通过。
263. Duplicate ExecutionRequest Test 通过。
264. MARKET BUY quoteOrderQty Test 通过。
265. MARKET SELL quantity Test 通过。
266. BUY Fee Safety Test 通过。
267. Actual Fee Overrides Estimate Test 通过。
268. Base Fee BUY Test 通过。
269. Quote Fee BUY Test 通过。
270. Third Asset Fee Test 通过。
271. SELL Fee Test 通过。
272. Precision Test 通过。
273. SELL Dust Test 通过。
274. Execution-Time Readiness Drop Test 通过。
275. Position Changed Before SELL Test 通过。
276. Reservation Lost Before BUY Test 通过。
277. Definite Local Failure Test 通过。
278. Definite Exchange Reject Test 通过。
279. Timeout After Send Test 通过。
280. Connection Reset During Write Test 通过。
281. DNS Failure Before Send Test 通过。
282. Malformed Response After Send Test 通过。
283. Duplicate clientOrderId Test 通过。
284. No Automatic Placement Attempt 2 Test 通过。
285. UNKNOWN Keeps BUY Reservation Test 通过。
286. UNKNOWN Keeps PENDING_ENTRY Test 通过。
287. SELL UNKNOWN Keeps PENDING_EXIT Test 通过。
288. Response ACCEPTED NEW Test 通过。
289. Response FILLED Test 通过。
290. Event Before Response Test 通过。
291. Duplicate executionReport Test 通过。
292. Out-of-Order Status Test 通过。
293. Old Event Contains Missing Fill Test 通过。
294. Cumulative Quantity Mismatch Test 通过。
295. Actual Commission Test 通过。
296. Partial BUY Test 通过。
297. Partial SELL Test 通过。
298. Final BUY Fill Test 通过。
299. Cancel Pending Test 通过。
300. Cancel Accepted Then Fill Test 通过。
301. Cancel Ambiguous Test 通过。
302. Cancel Already Filled Test 通过。
303. Cancel Partial Test 通过。
304. Inbox Before Processing Test 通过。
305. Crash After Inbox Commit Test 通过。
306. Crash After Fill Commit Test 通过。
307. Unknown Private Event Test 通过。
308. Unknown Critical Event Test 通过。
309. Balance Event Does Not Mutate Portfolio Test 通过。
310. Balance Event Does Not Create Fill Test 通过。
311. Stream Disconnect Test 通过。
312. Socket Reconnect Alone Not READY Test 通过。
313. Reconnect + Reconciliation Test 通过。
314. Duplicate Connections Test 通过。
315. Startup SUBMITTING Test 通过。
316. Startup UNKNOWN Test 通过。
317. Startup SUBMITTED Test 通过。
318. Startup PARTIALLY_FILLED Test 通过。
319. Startup CANCEL_PENDING Test 通过。
320. Recovery Idempotent Test 通过。
321. Recovery Found Test 通过。
322. Recovery Confirmed Not Found BUY Test 通过。
323. Recovery Confirmed Not Found SELL Test 通过。
324. Still Ambiguous Test 通过。
325. Stale Order Watchdog Test 通过。
326. UNKNOWN Alert Test 通过。
327. Manual Recovery Test 通过。
328. Champion Change Mid-Flight Test 通过。
329. Control EXIT_ONLY Mid-Flight Test 通过。
330. DISABLED Does Not Pretend Cancel Test 通过。
331. Rate Limit Priority Test 通过。
332. Auth Failure Test 通过。
333. Time Skew Test 通过。
334. Timestamp Reject Test 通过。
335. Filter Revision Changed Test 通过。
336. Filter Reject Triggers Rule Refresh Test 通过。
337. Insufficient Balance Triggers Reconciliation Test 通过。
338. Live Has No Simulated Slippage Test 通过。
339. Live Has No Simulated Fee Override Test 通过。
340. Fill ID Scope Test 通过。
341. Exchange Order ID Scope Test 通过。
342. clientOrderId Uniqueness Test 通过。
343. Same Timestamp Fills Test 通过。
344. Poison Event Test 通过。
345. Events After Commit Test 通过。
346. Redis Loss Test 通过。
347. PostgreSQL Restart Test 通过。
348. ArchUnit/Spring Modulith boundary tests 通过。
349. PostgreSQL Testcontainers tests 通过。
350. WebSocket fault simulation tests 通过。
351. bounded resource tests 通过。
352. qsp.live.execution.enabled 默认 false。
353. 双 Live guard 生效。
354. production/testnet environment mismatch hard block。
355. credential environment mismatch hard block。
356. frontend 不暴露 secret。
357. `mvn test` 通过。
358. `mvn verify` 通过。

------------------------------------------------------------------------

# 377. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Live Execution:
- ExecutionGateway implementation:
- worker:
- ExecutionRequest idempotency:
- Order pre-persistence:
- SUBMITTING:
- MARKET BUY:
- MARKET SELL:
- fee safety:
- execution-time preflight:

Binance Adapter:
- transport:
- signer:
- credential provider:
- exchange time:
- recvWindow:
- error taxonomy:
- status mapper:
- clientOrderId codec:

Submit Outcomes:
- ACCEPTED:
- REJECTED:
- AMBIGUOUS:
- UNKNOWN transition:
- no-blind-retry enforcement:

Private User Data:
- connection lifecycle:
- subscription:
- generation:
- inbox:
- dedup:
- executionReport mapping:
- balance events:
- poison event:
- reconnect:

Order / Fill:
- exchange order identity:
- trade identity:
- actual fee:
- partial fill:
- terminal state:
- monotonicity:
- cumulative verification:

Cancellation:
- preconditions:
- CANCEL_PENDING:
- outcome:
- fill race:
- ambiguity:

Recovery:
- startup:
- SUBMITTING:
- UNKNOWN:
- SUBMITTED:
- PARTIALLY_FILLED:
- CANCEL_PENDING:
- watchdog:
- reconciliation integration:
- confirmed not-found:

Safety:
- live-trading flag:
- live-execution flag:
- control:
- readiness:
- eligibility:
- environment guard:
- time skew:
- rate limit:

Persistence:
- ...

Public API:
- ...

Frontend:
- ...

Observability:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- LIMIT / maker execution
- exchange-native stops
- OCO/OTO/OTOCO
- SOR
- execution optimization
- multi-exchange execution
- shared-account attribution
- automatic safe retry policy
- break-glass manual exchange-truth override

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 378. Final Constraint

真实交易链必须始终保持：

``` text
Decision
→ Intent
→ Eligibility
→ Admission
→ ExecutionRequest
→ local Order persisted
→ stable clientOrderId persisted
→ SUBMITTING persisted
→ external side effect
→ authoritative exchange observations
→ Fill
→ Position / Portfolio
```

任何不确定提交：

``` text
possible send
+ no definitive response
→ UNKNOWN
→ freeze economic ownership state
→ query exact clientOrderId
→ reconcile
→ resolve
```

绝不：

``` text
timeout
→ assume failure
→ release capital
→ create new clientOrderId
→ buy again
```

绝不：

``` text
SELL timeout
→ set Position OPEN
→ submit another SELL
```

绝不：

``` text
cancel request sent
→ assume CANCELLED
```

绝不：

``` text
balance changed
→ invent Fill
```

绝不：

``` text
submit ACK
→ invent final PnL
```

必须始终成立：

``` text
clientOrderId
= external idempotency/correlation identity

exchangeTradeId
= Fill idempotency identity

actual exchange Fill
= execution truth

actual exchange commission
= fee truth

PostgreSQL
= local durable truth

private stream
= low-latency fact delivery

query/reconciliation
= ambiguity and gap recovery

LiveReadiness
= environment safety

TradeEligibility
= per-intent safety

LiveExecutionGateway
= external side-effect boundary
```

只有当 QSP 能在进程崩溃、网络超时、WebSocket
断线、事件重复、事件乱序、成交与撤单竞争的情况下，仍能回答：

``` text
这个 ExecutionRequest 是否已经创建过 Order？
这个 Order 的 stable clientOrderId 是什么？
请求有没有可能已经到 Binance？
如果不知道，为什么是 UNKNOWN？
Binance 当前是否真的存在这个 Order？
有哪些真实 Fill？
每个 Fill 的真实价格、数量和手续费是什么？
Position 当前还剩多少？
BUY reservation 为什么还冻结或为什么已释放？
SELL Position 为什么仍 PENDING_EXIT 或为什么已恢复？
是否丢过 private events？
最后一次 reconciliation 是否已经补齐？
是否存在重复下单风险？
当前是否安全允许下一笔真实交易？
```

QSP 才具备可用于真实资金的最小 Live Execution 安全闭环。
