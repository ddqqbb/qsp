# QSP-15N M11 Controlled Live Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M11 — Controlled Live Execution`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Primary Modules / Areas**: `trading`, `account`, `portfolio`, `market`, `strategy`, `infrastructure.security`, `infrastructure.time`, `infrastructure.observability`  
> **Java Root Package**: `com.qsp`  
> **Primary Goal**: 在 M10 Live Safety Foundation 已通过的前提下，实现 Binance Spot V1 的真实 `LiveExecutionGateway`、persist-before-submit、stable `clientOrderId`、MARKET BUY/SELL、私有订单/成交事件、actual fee、UNKNOWN/recovery、cancel race、startup recovery 与 Testnet 受控验收；同时确保任何生产真钱执行仍必须被后续 Production Readiness / Go-Live governance 显式授权，M11 本身绝不等价于 Production Live Enabled。  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md`
> **Entry Condition**: M10 已 `ACCEPTED`；Identity/RBAC、Secrets/Credential、Account Reconciliation、Live Controls、Operational Restrictions、ProductionSideEffectGuard、ClockHealth、LiveRisk、OperationalIntegrity、LiveReadiness 都已存在并通过 M10 Exit。  
> **Milestone Safety Default**:
> ```text
> Production:
>   qsp.live-trading.enabled=false
>   qsp.live.execution.enabled=false
>   LiveTradingControl=DISABLED
>   ProductionSideEffectGuard=BLOCKED
>
> Controlled Testnet Acceptance:
>   environment=TESTNET
>   explicit Testnet account binding
>   TESTNET credential only
>   qsp.live-trading.enabled=true only in dedicated testnet profile
>   qsp.live.execution.enabled=true only in dedicated testnet profile
>   non-production guard authorization only
> ```
> **Production Boundary**: M11 实现“真实 mutation 能力的代码”，但 **不得** 因此把 production Guard ARM、Live ENABLE、Go-Live Approval、Production Readiness Review 或 Production Activation 一并实现/绕过。  
> **V1 Execution Type**: Binance Spot `MARKET` only.  
> **V1 BUY Mode**: `quoteOrderQty`.  
> **V1 SELL Mode**: normalized sellable base `quantity`.  
> **Hard Invariant**: 一次 logical `ExecutionRequest` 最多对应一个 logical Live `Order`；V1 自动 placement side effect 最多一次。任何 ambiguous submit 必须 `UNKNOWN → recovery`，绝不换 `clientOrderId` 再下一次。

---

# 1. Objective

M11 将 M10 中的：

```text
“所有安全门已经存在，但真实 Exchange mutation 永远被挡住”
```

推进到：

```text
ExecutionRequest
→ local Order persisted
→ stable clientOrderId persisted
→ SUBMITTING persisted
→ final Live permission / risk / guard / readiness recheck
→ real TESTNET / future production Binance side effect
→ conservative SubmitOutcome classification
→ private/order query observations
→ immutable Fill
→ Position / Portfolio / PnL
→ recovery / reconciliation when ambiguous
```

M11 最重要的目标不是“能下单”，而是：

```text
真实网络 side effect 已经发生以后，
系统仍然能在 timeout、crash、duplicate、out-of-order、stream gap、
partial fill、cancel race、UNKNOWN、rate limit、clock/auth failure 下
保持经济事实唯一、状态不回退、资金不重复使用、订单不重复提交。
```

---

# 2. Core Execution Principle

正式链：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ LiveRiskGuard
→ RiskAdmissionReservation
→ CapitalReservation
→ Position PENDING_ENTRY / PENDING_EXIT
→ ExecutionRequest
→ one local Order
→ stable clientOrderId
→ SUBMITTING
→ final execution-time preflight
→ ProductionSideEffectGuard
→ Binance mutation
→ SubmitOutcome
→ Order Observation / Fill Observation
→ Position / Portfolio / PnL
→ Reconciliation / Recovery
```

---

# 3. The Dangerous Failure

最危险情况不是：

```text
Binance explicitly rejected order
```

而是：

```text
request may have reached Binance
but QSP does not know whether Binance accepted it
```

正式：

```text
possible send
+ no definitive authoritative response
→ AMBIGUOUS
→ Order UNKNOWN
→ preserve reservation / pending state
→ query exact clientOrderId
→ reconcile
→ resolve
```

---

# 4. Fundamental Separations

必须永久成立：

```text
StrategyDecision
≠ TradingIntent

TradingIntent
≠ ExecutionRequest

ExecutionRequest
≠ Order

Order
≠ Fill

Order ACK
≠ Fill

Order FILLED status
≠ permission to synthesize missing Fill detail

HTTP/WSS success
≠ economic execution

Network timeout
≠ Exchange reject

Network timeout
≠ safe retry

UNKNOWN
≠ FAILED

UNKNOWN
≠ no order exists

Cancel requested
≠ Cancelled

Cancel accepted
≠ final cancellation

Private stream READY
≠ Account reconciled

Private event
≠ sole source of truth

REST query
≠ sole source of truth

Balance delta
≠ Fill

Exchange balance
≠ Portfolio

Actual Fill
= execution truth

Actual exchange commission
= fee truth

LiveExecutionGateway
≠ strategy engine

LiveExecutionGateway
≠ eligibility engine

Binance DTO
≠ domain model

Rate-limit backoff
≠ placement retry

Recovery retry
≠ placement retry

Query retry
≠ placement retry

Testnet acceptance
≠ Production acceptance

M11 ACCEPTED
≠ Production Live Enabled
```

---

# 5. M11 Scope

M11 实现：

```text
Binance Spot trading transport boundary
Binance signed private mutation/query client
Binance error taxonomy
BinanceClientOrderIdCodec
stable clientOrderId
LiveOrderRequest
LiveOrderRequestFactory
MARKET BUY quoteOrderQty
MARKET SELL base quantity
SymbolTradingRules execution normalization
LiveFeeSafetyPolicy
maxDecisionToSubmitAge
Execution-Time Preflight
Order persist-before-submit
SUBMITTING persist-before-network
single placement attempt V1
OrderSubmitAttempt
SubmitOutcome classifier
LiveExecutionGateway
LiveExecutionWorker
Production mutation final guard integration

OrderExecutionEvent
Private stream supervisor
private event inbox
persist-before-process
private event dedup
out-of-order event handling
connection generation
poison event handling
reconnect + reconciliation

Fill extraction
exchangeTradeId idempotency
actual quantity
actual price
actual fee
partial BUY
partial SELL
full Fill
Position/Portfolio accounting integration
cumulative quantity reconciliation

UNKNOWN order lifecycle
SUBMITTING recovery
UNKNOWN recovery
SUBMITTED recovery
PARTIALLY_FILLED recovery
CANCEL_PENDING recovery
confirmed-not-found policy
recovery records
watchdog
startup recovery

CancelExecutionRequest
CANCEL_PENDING
cancel outcome classification
fill-vs-cancel race
ambiguous cancel recovery

ExecutionChannelReadiness
rate-limit tracking
priority budget
auth/permission/time/filter errors
bounded query retry/backoff
circuit health

Testnet controlled execution
fault injection
restart recovery
adapter compatibility evidence
frontend operational views
metrics / alerts / audit
```

---

# 6. Explicit Non-Goals

M11 不实现：

```text
production Go-Live approval
ProductionReadinessReview
production Guard ARM authorization
automatic production Live enable
manual generic place-order API
manual arbitrary BUY/SELL button
manual mark-filled
manual mark-cancelled
manual mark-failed to escape UNKNOWN
automatic replacement of ambiguous order
automatic placement attempt 2
time-based auto-cancel of MARKET order
LIMIT strategy execution
LIMIT_MAKER
STOP
STOP_LOSS
OCO
OTO
OTOCO
iceberg
SOR
maker optimization
order slicing
TWAP
VWAP
order-book execution optimizer
exchange-native profit exit
margin
futures
leverage
short selling
withdrawal
asset transfer
multi-exchange routing
shared-account attribution
automatic external-order adoption
automatic fee-token purchase
AI order placement
AI cancel
AI execution override
```

---

# 7. M11 Work Units

沿 QSP-15A canonical work units：

```text
M11-W01 Binance Order Rules
M11-W02 Live Execution Gateway
M11-W03 Persist-Before-Submit
M11-W04 UNKNOWN Recovery
M11-W05 Private Stream
M11-W06 Fill Reconciliation
M11-W07 Cancel Race
M11-W08 Testnet / Controlled Acceptance
M11-EXIT-B01 Milestone Exit Review
```

---

# 8. Recommended Batch Plan

```text
M11-W01-B01 Binance Symbol Trading Rules / Trading Status
M11-W01-B02 LiveOrderRequestFactory / BUY quoteOrderQty / SELL quantity
M11-W01-B03 Fee Safety / Decision Age / Normalization Evidence

M11-W02-B01 Binance Signed Trading Client / Signer / Error Taxonomy
M11-W02-B02 SubmitOutcome Classifier / Conservative Send Certainty
M11-W02-B03 BinanceExecutionGateway
M11-W02-B04 Execution Channel Health / Rate Limit / Priority

M11-W03-B01 Stable clientOrderId Codec / DB Constraints
M11-W03-B02 Order Claim / CREATED / SUBMITTING / SubmitAttempt
M11-W03-B03 Final Preflight / M10 Guard / Single Placement Attempt
M11-W03-B04 Crash / Duplicate ExecutionRequest / Kill-Switch Race Tests

M11-W04-B01 OrderRecovery Model / Exact Identity Query
M11-W04-B02 SUBMITTING / UNKNOWN Recovery
M11-W04-B03 Confirmed-Not-Found / Compensation
M11-W04-B04 Startup Recovery / Watchdog / Manual Recovery

M11-W05-B01 BinancePrivateStreamSupervisor
M11-W05-B02 Private Event Inbox / Persist-Before-Process
M11-W05-B03 Event Mapping / Dedup / Out-of-Order
M11-W05-B04 Disconnect / Reconnect / Reconciliation

M11-W06-B01 Fill Mapper / Actual Fee
M11-W06-B02 Partial BUY Accounting
M11-W06-B03 Partial SELL / PnL
M11-W06-B04 Cumulative Quantity / Missing Fill Reconciliation

M11-W07-B01 Cancel Request / Managed Scope / Persist CANCEL_PENDING
M11-W07-B02 Cancel Outcome Classifier
M11-W07-B03 Fill-Cancel Race
M11-W07-B04 Cancel Ambiguity Recovery

M11-W08-B01 Fault-Injection Harness
M11-W08-B02 Dedicated Binance Testnet Profile / Environment Guard
M11-W08-B03 Controlled Testnet BUY
M11-W08-B04 Controlled Testnet SELL / Round Trip
M11-W08-B05 Reconnect / Recovery / Restart Acceptance
M11-W08-B06 Testnet Evidence Pack / Production-Safety Proof

M11-EXIT-B01
```

---

# 9. Risk Classification

全部：

```text
R3 CRITICAL
```

原因：

```text
M11 touches real external financial side effects.
```

Codex必须严格按 `QSP-15B` 的 R3 原则：

```text
one invariant/workflow per batch
negative tests
fault tests
no opportunistic refactor
no hidden retry
```

---

# 10. Package Ownership

推荐：

```text
com.qsp.trading.api
com.qsp.trading.application
com.qsp.trading.domain
com.qsp.trading.internal.binance

com.qsp.account.api
com.qsp.account.application
com.qsp.account.domain
com.qsp.account.internal.binance

com.qsp.infrastructure.security
com.qsp.infrastructure.time
```

Binance transport / DTO / signer：

```text
internal
```

不得出现在：

```text
strategy
portfolio domain
common public model
frontend DTO contract directly
```

---

# 11. ExecutionGateway

沿用统一：

```java
public interface ExecutionGateway {
    ExecutionResult execute(ExecutionRequest request);
}
```

M11增加：

```text
BinanceLiveExecutionGateway
```

但不要修改 Paper/Backtest/Shadow gateway 语义以迎合 Binance。

---

# 12. LiveExecutionGateway Responsibility

负责：

```text
map approved ExecutionRequest
→ immutable LiveOrderRequest
→ external execution side effect
→ classify immediate known result
```

不负责：

```text
choose strategy
generate TradingIntent
decide TradeEligibility
decide risk
modify Position repository directly
calculate final PnL directly
```

---

# 13. ExecutionResult

canonical：

```text
ACCEPTED
REJECTED
AMBIGUOUS
```

---

# 14. ACCEPTED

只表示：

```text
exchange explicitly acknowledged order exists / accepted
```

可立即观察：

```text
NEW
PARTIALLY_FILLED
FILLED
```

但：

```text
ACCEPTED ≠ FILLED
```

---

# 15. REJECTED

仅当系统可以证明：

```text
the exchange did not create this order
```

才使用。

例如：

```text
local preflight failed before send
definite local serialization failure before send
definite auth/filter/permission reject response
```

---

# 16. AMBIGUOUS

表示：

```text
cannot prove accepted
AND
cannot prove not accepted
```

例如：

```text
timeout after request may have been written
connection reset during write with uncertain send
malformed response after possible acceptance
transport closed after request dispatch
```

---

# 17. AMBIGUOUS Mapping

```text
ExecutionResult.AMBIGUOUS
→ Order.UNKNOWN
→ trigger ORDER_AMBIGUITY recovery
```

---

# 18. Conservative Classifier

分类器输入至少：

```text
transport phase
send certainty
response presence
response parse result
exchange error
connection termination
request correlation evidence
```

无法证明 definite reject：

```text
AMBIGUOUS
```

---

# 19. Optional Internal SendCertainty

可内部建模：

```text
NOT_SENT
MAY_HAVE_SENT
SENT_REQUEST
```

注意：

```text
SENT_REQUEST
≠ exchange accepted
```

不得暴露为业务Order status。

---

# 20. Exchange Error Taxonomy

统一：

```text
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

---

# 21. No Numeric Error Codes In Application

application 不得散落：

```java
if (code == ...)
```

numeric/provider-specific mapping只在：

```text
BinanceErrorMapper
```

---

# 22. Error Category ≠ Order Outcome

例如：

```text
NETWORK
```

可能：

```text
REJECTED if provably before send
or
AMBIGUOUS if may-have-sent
```

---

# 23. Duplicate clientOrderId Response

不得：

```text
generate new clientOrderId
submit again
```

必须：

```text
query exact existing clientOrderId
→ recover
```

---

# 24. M11-W01 — V1 Order Type

正式：

```text
MARKET
```

BUY/SELL 均如此。

---

# 25. Future Order Types

任何：

```text
LIMIT
LIMIT_MAKER
STOP
OCO
```

未来单独规格，不在M11偷渡。

---

# 26. BUY Parameter Policy

V1：

```text
MARKET BUY
→ quoteOrderQty
```

原因：

```text
admission/risk/capital budget is quote-denominated
```

---

# 27. SELL Parameter Policy

V1：

```text
MARKET SELL
→ normalized base quantity
```

不得用quoteOrderQty表达close。

---

# 28. BUY Reserved Budget

请求：

```text
quoteOrderQty
<= reservedQuoteBudget
```

---

# 29. LiveFeeSafetyPolicy

至少：

```text
maxFeeRate
quoteFeeReserveEnabled
policyVersion
policyHash
```

用于：

```text
execution safety only
```

不是最终fee事实。

---

# 30. BUY Spend Budget

若quote fee reserve开启：

```text
maxTradeQuote
=
reservedQuoteBudget / (1 + maxFeeRate)
```

然后按交易所规则向下规范化。

---

# 31. Actual Fee Authority

最终：

```text
actual Binance Fill commission
```

覆盖安全估算。

---

# 32. Fee In Base Asset

BUY：

```text
netAcquiredBase
=
grossFilledBase - baseFeeQuantity
```

---

# 33. Fee In Quote Asset

BUY：

```text
AcquisitionCost
=
grossQuoteSpent + quoteFee
```

---

# 34. Fee In Third Asset

必须保留：

```text
feeAsset
feeQuantity
```

并沿05D valuation policy得到：

```text
feeQuoteValue
```

不能当0。

---

# 35. SELL Fee

```text
NetSellIncome
=
grossQuoteProceeds - sellFeeQuoteValue
```

---

# 36. SymbolTradingRules

submit前必须有fresh：

```text
symbol status
quantity step
min/max quantity
min/max notional where applicable
quote/base precision constraints
exchange MARKET-order compatible filters
rules revision
```

具体字段由adapter根据当前官方合同映射。

---

# 37. No Hardcoded Precision

禁止：

```java
setScale(8)
```

作为通用规则。

---

# 38. BUY Normalization

`quoteOrderQty`：

```text
reserved budget
→ fee safety
→ current SymbolTradingRules
→ normalized quote amount
```

---

# 39. SELL Normalization

```text
requested = Position.remainingSellableQuantity
normalized = floorToStep(requested)
```

---

# 40. SELL Dust

如果：

```text
normalized quantity below exchange minimum
```

则：

```text
no submit
reason = POSITION_DUST_UNSELLABLE / exchange-filter reason
Position remains economically open for residual quantity
```

绝不能fake-close。

---

# 41. Symbol Trading Status

submit前：

```text
symbol must be currently tradable
```

---

# 42. Filter Revision Race

若admission后：

```text
rulesRevision changes
```

必须在SUBMITTING之前：

```text
re-normalize
re-validate
```

---

# 43. No Silent Economic Rewrite

如果新规则导致：

```text
normalized amount materially departs from approved intent/admission
```

则：

```text
reject before send
```

不能偷偷把：

```text
2000 quote budget
→ 1500
```

除非正式 normalization policy 显式允许。

---

# 44. Normalization Evidence

Order/Execution evidence记录：

```text
requested amount
reserved budget
normalized amount
rules revision
fee safety reserve
normalization reason
decision/request age
```

---

# 45. Decision-To-Submit Age

可配置：

```text
maxDecisionToSubmitAge
```

过旧：

```text
reject before send
```

---

# 46. No Simulated Slippage In Live

禁止：

```text
paper slippage model
backtest slippageRate
predicted fake execution price
```

覆盖Live。

---

# 47. MARKET Price Risk

最终价格：

```text
actual fills
```

权威。

UI明确：

```text
MARKET order final price is not guaranteed
```

---

# 48. LiveOrderRequest

exchange-neutral：

```text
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
├── executionPolicyVersion
├── createdAt
└── requestFingerprint
```

---

# 49. Exactly One Quantity Mode

```text
BUY:
  quoteOrderQuantity != null
  baseQuantity == null

SELL:
  baseQuantity != null
  quoteOrderQuantity == null
```

---

# 50. Request Immutability

一旦：

```text
Order.SUBMITTING
```

对应的：

```text
symbol
side
orderType
baseQuantity
quoteOrderQuantity
clientOrderId
rulesRevision
economic fingerprint
```

不可修改。

---

# 51. Re-Normalization Cutoff

只允许在：

```text
SUBMITTING before
```

更新request。

SUBMITTING后rules变化：

```text
do not mutate request
recovery/observation determines truth
```

---

# 52. Request Fingerprint

canonical至少：

```text
account binding identity
environment
symbol
side
order type
base quantity or quoteOrderQty
clientOrderId
rulesRevision
recvWindow policy revision
execution policy revision
```

排除：

```text
signature
API key
secret
random request UUID
wall-clock signing timestamp
```

---

# 53. M11-W02 — Binance Transport Boundary

推荐：

```text
Order command transport:
  current supported Binance Spot trading command transport
  default implementation may use WebSocket API per 10C

Private events:
  Binance Spot User Data Stream

Recovery/query:
  signed order/trade/account query path
```

业务语义不得依赖transport具体选择。

---

# 54. Official Contract Compatibility

由于Exchange API可能演进，Codex实现时必须：

```text
validate current Binance Spot official API contract
```

至少验证：

```text
authentication/signing
order placement request/response
query by clientOrderId
cancel
symbol rules
private stream subscription/auth
execution event fields
trade identity
commission fields
error codes/categories
rate-limit metadata
```

若当前官方合同与10C字段发生冲突：

```text
STOP
record SPEC_CONFLICT / API_CONTRACT_CHANGE
do not silently guess
```

---

# 55. BinanceSpotTradingClient

只在internal：

```java
interface BinanceSpotTradingClient {
    SubmitTransportResult submitMarketOrder(...);
    OrderQueryTransportResult queryOrder(...);
    TradeQueryTransportResult queryTrades(...);
    CancelTransportResult cancelOrder(...);
}
```

---

# 56. No DTO Leak

Binance transport DTO只在：

```text
trading.internal.binance
or approved infrastructure.binance
```

---

# 57. Mappers

至少：

```text
BinanceOrderMapper
BinanceOrderStatusMapper
BinanceExecutionReportMapper
BinanceFillMapper
BinanceErrorMapper
```

---

# 58. Signing

使用M10：

```text
CredentialProfile
SecretRef
bounded SecretLease
```

通过：

```text
BinanceRequestSigner
```

---

# 59. Credential Material Scope

secret只存在：

```text
adapter signing boundary
```

不得进入：

```text
domain
application DTO
Order
attempt persistence
event
metric
log
trace
frontend
```

---

# 60. Timestamp Source

业务时间：

```text
QspClock
```

签名协议时间：

```text
12M ClockHealth + approved Exchange signing timestamp provider
```

不得创造第二套业务时钟。

---

# 61. No Hardcoded Clock Compensation

禁止：

```text
timestamp = now + 3000ms
```

之类永久hack。

如果adapter需要 measured offset compensation：

```text
bounded
explicit
policy-governed
observable
```

---

# 62. recvWindow

配置：

```text
bounded
explicit
reviewed
```

不得因为失败不断扩大。

---

# 63. Timestamp Error

若交易所明确证明：

```text
no order created
```

则definite reject。

同时：

```text
ClockHealth refresh
ExecutionChannel readiness re-evaluate
```

V1仍：

```text
no automatic placement attempt 2
```

---

# 64. Timestamp Error May-Have-Sent

若transport无法证明请求未发送：

```text
AMBIGUOUS
→ UNKNOWN
```

绝不因“timestamp-looking error”盲目重提。

---

# 65. Auth Reject

如果definite：

```text
Order REJECTED
ExecutionChannelReadiness AUTH_FAILED
LiveReadiness NOT_READY
restriction per M10 policy
```

---

# 66. Permission Reject

同样：

```text
new mutation blocked
```

并触发credential/account safety evidence。

---

# 67. RateLimit Tracker

实现：

```text
BinanceRateLimitTracker
```

至少区分：

```text
request weight
order count
connection/subscription limits
```

---

# 68. Rate-Limit Priority

建议：

```text
P0 recovery / reconciliation
P1 risk-reducing SELL
P2 new BUY
P3 non-critical refresh
```

---

# 69. Preserve Recovery Capacity

接近limit时：

```text
degrade/throttle new entry first
```

不要耗尽恢复query预算。

---

# 70. No Retry Storm

read-only query可：

```text
bounded exponential backoff
```

operational jitter仅影响调度时刻。

不得影响：

```text
order identity
quantity
price
clientOrderId
decision
```

---

# 71. Placement Retry Rule

V1：

```text
automatic placement attempt count = 1
```

即使：

```text
definite pre-send failure
```

也不自动创建第二次placement。

未来SafePreSendRetryPolicy另行规格。

---

# 72. Cancel Retry Rule

generic background retry：

```text
NEVER blindly resend cancel mutation
```

cancel ambiguous：

```text
query first
```

若order仍open，只能由显式managed cancel recovery workflow再次决定。

---

# 73. Circuit Health

可：

```text
CLOSED
OPEN
HALF_OPEN
```

用于private execution channel health。

但：

```text
circuit breaker
≠ exchange truth
```

---

# 74. Circuit OPEN

```text
new BUY blocked
```

safe close是否允许：

```text
depends on actual channel capability + live permission
```

---

# 75. ExecutionChannelReadiness

canonical兼容10B：

```text
NOT_CONFIGURED
READY
DEGRADED
UNAVAILABLE
AUTH_FAILED
```

---

# 76. Channel READY

至少要求：

```text
credentials usable
signed private calls healthy
private stream healthy/subscribed
no unresolved mandatory reconciliation gap
rate limit not critically exhausted
clock safe enough
```

---

# 77. M11-W03 — Stable clientOrderId

每个logical Order：

```text
one stable clientOrderId
```

---

# 78. clientOrderId Requirements

必须：

```text
stable
unique in QSP namespace
persisted before network
immutable
exchange charset/length compliant
non-secret
collision-resistant across restart/restore
```

---

# 79. Codec

```text
BinanceClientOrderIdCodec
```

职责：

```text
encode
validate
namespace validation
environment marker
side marker optional
checksum/collision detection optional
```

具体长度/charset必须按当前官方合同验证。

---

# 80. clientOrderId Must Not Contain

```text
API key
secret
credential id
email
human id
raw account id
strategy confidential data
```

---

# 81. Identity Input

推荐以：

```text
stable QSP Order identity
+ environment namespace
```

派生安全token。

不得依赖：

```text
current timestamp only
thread id
random per retry
```

---

# 82. DB Uniqueness

至少：

```text
UNIQUE(account_binding_id, client_order_id)
```

---

# 83. ExecutionRequest Uniqueness

Live executable Order：

```text
UNIQUE(execution_request_id)
```

---

# 84. One ExecutionRequest → One Logical Order

重复：

```text
execute(same ExecutionRequest)
```

必须：

```text
return/query existing Order
```

不得新建第二Order。

---

# 85. Concurrent execute()

两个worker同时claim：

最终：

```text
one Order
one clientOrderId
one placement side effect
```

依赖DB约束/locking，不只`synchronized`。

---

# 86. Persist-Before-Submit Transaction A

```text
BEGIN
validate ExecutionRequest identity
claim/create Order(CREATED)
assign clientOrderId
persist immutable request identity
COMMIT
```

---

# 87. Normalize Before SUBMITTING

执行：

```text
fresh rules
fresh preflight inputs
normalize request
persist normalization evidence
```

---

# 88. Persist-Before-Submit Transaction B

side effect前：

```text
BEGIN
Order CREATED → SUBMITTING
persist exact requestFingerprint
create OrderSubmitAttempt(attemptNo=1)
COMMIT
```

---

# 89. Network Call

必须在：

```text
no long DB transaction
```

下执行。

---

# 90. Final Execution-Time Preflight

在最靠近network side effect边界处重新检查：

```text
qsp.live-trading.enabled
qsp.live.execution.enabled
account environment match
credential environment match
LiveTradingControl
OperationalSafetyOverlay
ProductionSideEffectGuard
LiveReadiness
TradeEligibility still applicable
LiveRisk current
risk reservation current
capital reservation current
ExecutionRequest active
Order SUBMITTING and not already externally resolved
Position sellability for SELL
symbol trading status
symbol rules revision/current compatibility
ClockHealth / signing safety
ExecutionChannelReadiness
decision-to-submit age
```

---

# 91. M10 Guard Is Mandatory

真实mutation前：

```text
ProductionSideEffectGuard = ARMED
```

否则：

```text
no network mutation
```

---

# 92. Production Boundary Still Holds

M11 production profile仍不提供：

```text
valid Go-Live authorization to ARM Guard
```

因此M11 acceptance不等于真钱上线。

---

# 93. Testnet Guard

dedicated TESTNET profile可使用M10显式：

```text
non-production TestLaunchAuthorizationProvider
```

仅用于受控Testnet。

production加载该provider：

```text
startup FAIL
```

---

# 94. Final Check Race

即使final check刚通过：

```text
operator may trigger Kill Switch microseconds later
```

网络与DB无法形成单一原子事务。

因此：

```text
if restriction commits before final side-effect boundary check
→ block send

if request may have already crossed external boundary
→ do not pretend blocked
→ treat according to submit outcome / UNKNOWN / recovery
```

---

# 95. Kill Switch vs Submit Test

必须覆盖：

```text
worker claimed
→ final preflight
→ Kill Switch commit timing variations
→ send/no-send ambiguity
```

永不伪造：

```text
local blocked = exchange not created
```

---

# 96. OrderSubmitAttempt

append-only：

```text
attemptId
orderId
attemptNo
transport
requestFingerprint
startedAt
completedAt nullable
outcome nullable
exchangeStatus nullable
exchangeErrorCode nullable
exchangeErrorCategory nullable
responseFingerprint nullable
ambiguityReason nullable
```

---

# 97. V1 Attempt Count

自动placement：

```text
attemptNo = 1
```

---

# 98. Query Attempt Is Not Submit Attempt

所有：

```text
recovery query
reconciliation query
status query
trade query
```

进入：

```text
OrderRecoveryAttempt / reconciliation evidence
```

不创建：

```text
submit attempt 2
```

---

# 99. CREATED

表示：

```text
local Order exists
no submit boundary entered yet
```

---

# 100. SUBMITTING

表示：

```text
exact request has been frozen
external side effect may occur / may have occurred if crash
```

startup stale SUBMITTING必须recovery。

---

# 101. Canonical Order Status

沿05D：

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

# 102. FAILED Usage

只在：

```text
no unresolved possibility of active exchange order
```

时使用。

绝不能：

```text
UNKNOWN → FAILED
because timeout is old
```

---

# 103. Immediate ACCEPTED Mapping

exchange明确：

```text
NEW → SUBMITTED
PARTIALLY_FILLED → PARTIALLY_FILLED
FILLED → observation/fill application path → FILLED
```

---

# 104. Immediate REJECTED Mapping

definite no-order：

```text
SUBMITTING → REJECTED
```

structured reason保留。

---

# 105. Immediate AMBIGUOUS Mapping

```text
SUBMITTING → UNKNOWN
```

---

# 106. SUBMITTING Crash

restart：

```text
query exact clientOrderId
```

不能：

```text
mark FAILED
submit again
```

---

# 107. ExecutionRequest Status

不得复制Order status作为第二权威state machine。

例如：

```text
ExecutionRequest COMPLETED
```

不能解释成：

```text
Order FILLED
```

---

# 108. BUY Pre-Send Reject

如果definite：

```text
no exchange side effect
```

可按application规则：

```text
release risk reservation
release capital reservation
resolve PENDING_ENTRY
```

---

# 109. BUY UNKNOWN

必须保留：

```text
risk reservation
capital reservation
PENDING_ENTRY
```

直到ambiguity resolved。

---

# 110. SELL Pre-Send Reject

如果definite无send：

```text
restore/compensate PENDING_EXIT safely
```

按05B正式命令。

---

# 111. SELL UNKNOWN

保持：

```text
PENDING_EXIT
```

不能回OPEN然后重卖。

---

# 112. Champion Change Mid-Flight

existing：

```text
Order.strategyVersionId
Position.strategyVersionId
```

不变。

---

# 113. Control Change Mid-Flight

例如：

```text
ENABLED → EXIT_ONLY / DISABLED
```

不得删除已有Exchange Order。

继续：

```text
observation
Fill
recovery
reconciliation
```

---

# 114. M11-W04 — Recovery Model

建议：

```text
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

---

# 115. Recovery Triggers

```text
STARTUP
SUBMIT_AMBIGUITY
CANCEL_AMBIGUITY
PRIVATE_STREAM_GAP
RECONCILIATION
MANUAL
STALE_NON_TERMINAL_ORDER
CUMULATIVE_FILL_GAP
DUPLICATE_CLIENT_ORDER_ID_RESPONSE
```

---

# 116. Recovery Outcome

```text
RESOLVED_FOUND
RESOLVED_NOT_FOUND
STILL_AMBIGUOUS
INCONSISTENT
FAILED
```

---

# 117. Exact Identity First

UNKNOWN recovery第一步：

```text
query exact stable clientOrderId
```

不是：

```text
search latest symbol order and guess
```

---

# 118. If Found

import：

```text
exchangeOrderId
status
fills
fees
timestamps
```

通过标准observation path。

---

# 119. If Not Found Once

不能立即：

```text
RESOLVED_NOT_FOUND
```

---

# 120. UnknownOrderConfirmationPolicy

V1必须versioned/configured：

```text
maxQueryAttempts
minimumObservationSpan
queryInterval
requireTradeHistoryCrossCheck
requireAccountReconciliation
notFoundFreshness
policyVersion
policyHash
```

具体值不硬编码在domain。

---

# 121. Confirmed Not Found

只有policy所需证据都满足：

```text
exact clientOrderId not found
required trade queries show no Fill
reconciliation consistent
observation stable
```

才可：

```text
RESOLVED_NOT_FOUND
```

---

# 122. Confirmed Not Found Does Not Resubmit

即使最终证明没创建：

```text
no automatic replacement order
```

---

# 123. BUY Confirmed Not Found

可：

```text
resolve Order to definite non-executed outcome
release reservations
resolve PENDING_ENTRY
```

保留完整recovery evidence。

---

# 124. SELL Confirmed Not Found

仅在：

```text
no exchange order
no Fill
```

证明后：

```text
remaining Position may be restored from PENDING_EXIT
```

---

# 125. Partial SELL + Cancel/Not-Found

已知Fill：

```text
never undone
```

只对remaining quantity做合法状态恢复。

---

# 126. UNKNOWN Aging

时间老：

```text
does not resolve ambiguity
```

只是：

```text
raise alert / incident / restriction severity
```

---

# 127. UNKNOWN And Risk

UNKNOWN BUY继续占用：

```text
risk reservation
capital reservation
position slot
```

---

# 128. UNKNOWN And Live Readiness

存在unresolved UNKNOWN：

```text
new entry blocked
```

按M10 direct safety detector创建/维持restriction。

---

# 129. Recovery Is Idempotent

同一Order重复N次：

```text
one local Order
same unique Fills
same economic result
same Position economics
```

---

# 130. Recovery Uses Query Retry Only

允许：

```text
bounded read-only query retry
```

禁止：

```text
placement retry
blind cancel retry
```

---

# 131. Startup Recovery Scan

worker不先消费新ExecutionRequest。

先扫描：

```text
UNKNOWN
SUBMITTING
CANCEL_PENDING
PARTIALLY_FILLED
SUBMITTED
```

---

# 132. Recovery Priority

建议：

```text
P0 UNKNOWN
P0 SUBMITTING
P0 CANCEL_PENDING
P1 PARTIALLY_FILLED
P1 SUBMITTED
```

---

# 133. Startup Flow

```text
new-entry block
→ load unresolved local Orders
→ connect/auth private channel
→ query unresolved orders
→ import missing Fills
→ account reconciliation
→ reservation/Position reconciliation
→ LiveRisk refresh
→ Integrity scan
→ LiveReadiness evaluation
→ only then normal new-entry consumption
```

---

# 134. SUBMITTING Recovery

```text
query clientOrderId
```

found：

```text
apply truth
```

not found：

```text
UNKNOWN
→ bounded confirmation
```

不自动resubmit。

---

# 135. UNKNOWN Recovery

```text
same clientOrderId
bounded queries
trade cross-check
account reconciliation
```

---

# 136. SUBMITTED Recovery

```text
query current order
+ query trades
```

补齐missing Fill。

---

# 137. PARTIALLY_FILLED Recovery

补齐：

```text
remaining order state
missing trades
fees
```

---

# 138. CANCEL_PENDING Recovery

```text
if FILLED → FILLED
if CANCELLED → CANCELLED
if PARTIALLY_FILLED/open → preserve fills + explicit cancel recovery decision
if ambiguous → continue reconciliation
```

---

# 139. Stale Non-Terminal Watchdog

配置：

```text
qsp.live.order-stale-threshold
```

对：

```text
SUBMITTED
PARTIALLY_FILLED
UNKNOWN
CANCEL_PENDING
```

触发：

```text
query/recovery
```

绝不：

```text
resubmit
```

---

# 140. Manual Recovery

允许typed operator command：

```text
RecoverLiveOrderCommand(orderId)
```

只：

```text
query
reconcile
apply authoritative observations
```

---

# 141. Manual Recovery Forbidden

operator不能：

```text
mark FILLED
mark CANCELLED
mark REJECTED
mark FAILED
release UNKNOWN reservation
```

---

# 142. M11-W05 — Private Stream Lifecycle

状态：

```text
STOPPED
CONNECTING
AUTHENTICATING
SUBSCRIBING
READY
DEGRADED
RECONNECTING
FAILED
```

---

# 143. Private Stream READY

只表示：

```text
authenticated subscription active
event intake/processing healthy
```

不表示：

```text
account reconciled
```

---

# 144. One Logical Supervisor Per Account Binding

V1：

```text
one logical private stream supervisor
```

transport rotation可暂时双连接，但business apply仍idempotent。

---

# 145. connectionGeneration

每次完整reconnect：

```text
+1
```

---

# 146. Stale Generation Event

可落inbox，带：

```text
generation
```

是否重复由：

```text
exchange identity / payload identity / Fill idempotency
```

决定。

---

# 147. Event Types

至少：

```text
OrderExecutionEvent
AccountBalanceEvent
BalanceDeltaEvent
PrivateStreamControlEvent
UnknownPrivateEvent
```

---

# 148. OrderExecutionEvent

exchange-neutral至少：

```text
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
receivedAt
rawEventFingerprint
connectionGeneration
```

---

# 149. Event Times

严格区分：

```text
transactionTime
eventTime
receivedAt
```

Fill.executedAt使用authoritative exchange trade/transaction time。

---

# 150. Raw Event

保存：

```text
sanitized raw payload
or canonical raw event JSON
```

用于审计/恢复。

绝不能含credential material。

---

# 151. Private Event Inbox

append-only：

```text
exchange_private_event_inbox
```

---

# 152. Inbox Fields

至少：

```text
eventInboxId
accountBindingId
connectionGeneration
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

---

# 153. Inbox Processing Status

可：

```text
RECEIVED
PROCESSING
PROCESSED
FAILED
```

若repository已有canonical命名则服从现有。

---

# 154. Persist Before Process

```text
receive event
→ sanitize
→ persist inbox
→ COMMIT
→ process business effect
```

---

# 155. Crash After Inbox Commit

restart：

```text
unprocessed row remains
→ process later
```

---

# 156. Crash After Fill Commit Before Inbox Mark Processed

restart重处理：

```text
Fill unique key
→ no duplicate economic effect
```

---

# 157. Inbox Dedup

优先：

```text
stable exchange event identity
```

无唯一event ID：

```text
semantic exchange keys + canonical payload hash
```

---

# 158. Fill Dedup Is Final Defense

即使inbox重复：

```text
same exchangeTradeId
→ one Fill
```

---

# 159. Unknown Optional Field

Binance新增optional field：

```text
do not crash
```

可保存raw evidence。

---

# 160. Missing Critical Field

若缺失影响：

```text
order identity
fill identity
quantity
price
fee
```

则：

```text
poison event
channel DEGRADED
reconciliation required
```

不能猜。

---

# 161. Unknown Critical Event Type

如果无法判断是否影响：

```text
orders
trades
balances
```

则：

```text
degrade channel
trigger reconciliation
```

---

# 162. Poison Event

persistent processing failure：

```text
processingStatus=FAILED
alert
ExecutionChannelReadiness=DEGRADED
reconciliationRequired=true
```

不无限retry堵stream。

---

# 163. Dead-Letter

使用FAILED inbox rows即可。

M11不引Kafka。

---

# 164. Stream Disconnect

立即：

```text
ExecutionChannelReadiness DEGRADED
LiveReadiness.allowNewEntry=false
restriction cause if policy requires
```

---

# 165. Existing Orders During Disconnect

交易所可能继续成交。

所以：

```text
do not mark cancelled
do not release reservation
do not assume no Fill
```

---

# 166. Reconnect Sequence

```text
disconnect
→ block new entry
→ reconnect
→ authenticate
→ subscribe
→ ingest available events
→ run PRIVATE_STREAM_RECONNECT reconciliation
→ query missing orders/trades
→ import missing Fill
→ account verify
→ channel READY
→ LiveReadiness re-evaluate
```

---

# 167. Socket Reconnect Alone

```text
not READY for new entry
```

---

# 168. Balance Event

用于：

```text
account projection
drift detection
reconciliation trigger
```

不得：

```text
mutate Portfolio capital directly
create Fill from delta
```

---

# 169. M11-W06 — Fill Authority

Live Fill：

```text
source = BINANCE_LIVE
```

---

# 170. Fill Identity

至少：

```text
exchange
symbol
exchangeTradeId
```

形成稳定唯一identity。

---

# 171. DB Uniqueness

按交易所identity scope：

```text
UNIQUE(exchange, symbol, exchange_trade_id)
```

若当前官方trade ID scope要求额外account维度，adapter/migration按已验证contract调整。

---

# 172. Exchange Order ID Uniqueness

推荐：

```text
UNIQUE(account_binding_id, symbol, exchange_order_id)
```

不要假设全局唯一。

---

# 173. Fill Model

沿05D：

```text
fillId
orderId
exchange
exchangeTradeId
symbol
side
quantity
price
quoteAmount
feeAmount
feeAsset
feeQuoteValue
feeConversion
executedAt
receivedAt
source
```

---

# 174. Immutable Fill

一旦authoritative accepted：

```text
quantity
price
feeAmount
feeAsset
executedAt
```

不能静默修改。

---

# 175. Fee Enrichment

如果third-asset fee quote conversion晚到：

```text
use formal fee conversion enrichment/revision path
```

不能改掉原始fee事实。

---

# 176. Event Apply Order

处理OrderExecutionEvent：

```text
extract unique Fill if present
→ persist/apply Fill
→ reconcile cumulative quantities
→ apply monotonic Order state
→ publish after-commit events
```

---

# 177. Apply Fill Before Status

即使eventTime旧：

若携带尚未见过的unique Fill：

```text
must apply Fill
```

不能因为：

```text
“older event”
```

直接丢弃。

---

# 178. Order State Monotonic

旧event不能：

```text
FILLED → SUBMITTED
CANCELLED → SUBMITTED
```

---

# 179. Cumulative Filled Quantity

local：

```text
Σ unique authoritative Fill quantities
```

---

# 180. Exchange Cumulative > Local Fill Sum

必须：

```text
trigger FILL_GAP recovery
query trades
```

---

# 181. No Synthetic Difference Fill

禁止：

```text
exchange cumulative 1.0
local fill 0.8
→ fabricate 0.2
```

---

# 182. Fill Quote Amount

优先：

```text
authoritative exchange quote quantity
```

必须计算`price × quantity`时记录：

```text
calculation source
```

---

# 183. Fill Ordering

projection：

```text
executedAt
then stable exchangeTradeId
```

同timestamp不能作为唯一序。

---

# 184. Partial BUY

每个Fill：

```text
consume capital/risk reservation incrementally
increase acquired quantity
increase acquisition cost by actual Fill + applicable actual fee
```

---

# 185. Final BUY

terminal后：

```text
release definitively unused reservation
```

前提：

```text
no UNKNOWN ambiguity
all authoritative fills imported
```

---

# 186. Partial SELL

每个Fill：

```text
reduce remainingQuantity
release cost basis proportionally
realize net PnL
```

---

# 187. SELL Cost Basis

沿05F：

```text
Σ ReleasedCostBasis
+ RemainingCostBasis
= Original AcquisitionCost
```

最终最后一笔清理rounding residual。

---

# 188. SELL Actual Net

```text
NetSellIncome
=
SellQuoteAmount - SellFeeQuoteValue

NetProfit
=
NetSellIncome - ReleasedAcquisitionCost
```

---

# 189. Actual Fee

必须来自Fill commission。

不得用：

```text
simulation feeRate
LiveFeeSafetyPolicy.maxFeeRate
estimated commission
```

替代。

---

# 190. Partial Fill + UNKNOWN

已知Fill：

```text
authoritative and permanent
```

未确定remaining exchange state：

```text
reservation/position pending semantics preserved
```

---

# 191. Order State Event

可after-commit：

```text
OrderStateChangedEvent
```

---

# 192. Fill Event

新增Fill后：

```text
OrderFilledEvent
```

---

# 193. Event Consumers

必须：

```text
idempotent
revision-aware
```

不依赖global total order。

---

# 194. Position Update Boundary

Binance adapter不访问：

```text
PositionRepository
PortfolioRepository
```

只通过：

```text
trading/application observation
→ standard Fill application
→ portfolio public/application flow
```

---

# 195. M11-W07 — CancelExecutionRequest

Cancel不是StrategyDecision。

是：

```text
managed Order lifecycle operation
```

---

# 196. Cancel Scope

只允许：

```text
QSP-managed order
```

V1不提供：

```text
exchange-wide cancel-all
arbitrary external order cancel
```

---

# 197. Cancel Preconditions

V1：

```text
SUBMITTED
PARTIALLY_FILLED
```

或 recovery已明确证明exchange order exists的可取消状态。

---

# 198. UNKNOWN Order Cancel

默认：

```text
query first
```

只有正式policy确认identity和安全性后才可受控cancel。

不能blind cancel。

---

# 199. CANCEL_PENDING Persist-Before-Cancel

cancel side effect前：

```text
short transaction
→ Order CANCEL_PENDING
→ persist cancel intent/evidence
→ commit
```

---

# 200. Cancel Final Guard

cancel也是Exchange mutation。

必须：

```text
environment match
credential
ClockHealth
action-specific LivePermission(CANCEL_MANAGED_ORDER)
ProductionSideEffectGuard
order identity
latest exchange/recovery evidence
```

---

# 201. Cancel Outcome

```text
CANCEL_ACCEPTED
CANCEL_REJECTED
CANCEL_AMBIGUOUS
```

---

# 202. Cancel Accepted

不等于：

```text
CANCELLED final
```

最终以authoritative order/fill truth。

---

# 203. Cancel-Fill Race

若cancel同时有Fill：

```text
Fill wins as economic truth
```

不得丢Fill。

---

# 204. Cancel Accepted Then FILLED

最终：

```text
FILLED
```

如果exchange authoritative如此。

---

# 205. Cancel Partial Then Cancelled

已发生partial Fill永久保留。

remaining：

```text
terminal cancel confirmation后才恢复sellable/unreserved semantics
```

---

# 206. Cancel Ambiguous

```text
CANCEL_PENDING
→ query exact order
→ reconcile
```

不得：

```text
mark CANCELLED
```

---

# 207. Cancel Rejected Because Already Filled

query证实：

```text
FILLED
```

则应用FILLED，不是FAILED。

---

# 208. Cancel Not Found

若order identity历史ambiguous：

```text
recovery required
```

不能一次not-found就认定不存在。

---

# 209. No Time-Based MARKET Auto-Cancel

V1 MARKET通常快速terminal。

M11不引入timer自动cancel。

---

# 210. Managed Cancel Re-Issue

如果ambiguous后query证实：

```text
order still OPEN
```

系统不得generic retry。

可允许Human/explicit recovery workflow重新请求：

```text
same managed order
```

每次mutation仍需新的final guard和audit。

---

# 211. M11 Persistence

沿05D主表并新增/扩展：

```text
orders
fills

order_submit_attempt
order_recovery_attempt
exchange_private_event_inbox
live_execution_channel_state_history
```

如需要cancel audit可新增：

```text
order_cancel_attempt
```

前提：

```text
typed migration
append-only
not duplicate Order authority
```

---

# 212. Order Required Fields

至少确保：

```text
order_id
execution_request_id
trading_intent_id
position_id
portfolio_id
strategy_version_id
account_binding_id
symbol
side
order_type

requested_quantity nullable
requested_quote_amount nullable
normalized_quantity nullable
normalized_quote_amount nullable

client_order_id
exchange_order_id nullable

status
executed_quantity
cumulative_quote_amount
rules_revision
request_fingerprint
submit_attempt_count

created_at
submitted_at nullable
last_exchange_update_at nullable
completed_at nullable
row_version
```

---

# 213. Order Constraints

至少：

```text
UNIQUE(execution_request_id)
UNIQUE(account_binding_id, client_order_id)
```

exchangeOrderId按正确scope唯一。

---

# 214. Fill Constraints

至少：

```text
order_id FK
quantity > 0
price > 0
unique exchange trade identity
```

---

# 215. order_submit_attempt

至少：

```text
id
order_id
attempt_no
transport
request_fingerprint
started_at
completed_at
outcome
exchange_status
exchange_error_code
exchange_error_category
response_fingerprint
ambiguity_reason

UNIQUE(order_id, attempt_no)
```

V1：

```text
attempt_no only 1 for automatic placement
```

---

# 216. order_recovery_attempt

至少：

```text
id
order_id
trigger
started_at
completed_at
query_count
outcome
resolved_status
reconciliation_run_id
failure_code
evidence_hash
```

---

# 217. private_event_inbox Indexes

至少：

```text
(account_binding_id, processing_status, received_at)
(exchange_event_key)
(payload_hash)
```

---

# 218. Private Payload Protection

必须：

```text
sanitized
restricted access
retention policy
no secret/auth material
```

---

# 219. LiveExecutionChannelState

至少：

```text
accountBindingId
state
connectionGeneration
subscriptionRef nullable
connectedAt nullable
lastEventAt nullable
lastSuccessfulPrivateCallAt nullable
lastFailureAt nullable
lastFailureCategory nullable
reconciliationRequired
stateRevision
observedAt
```

---

# 220. Redis

可缓存：

```text
latest channel state
heartbeat
rate-limit projection
```

不是：

```text
Order authority
Fill authority
UNKNOWN authority
```

---

# 221. PostgreSQL Authority

必须保存：

```text
Order
Fill
submit attempts
recovery attempts
private event inbox
channel history/evidence
```

---

# 222. Public API — No Place Order Endpoint

禁止：

```http
POST /api/v1/orders
POST /api/v1/live/buy
POST /api/v1/live/sell
```

Production operator不能绕过Strategy/Intent/Eligibility/Admission。

---

# 223. Execution Origin

真实执行只能来自：

```text
existing approved ExecutionRequest
```

application内部worker消费。

---

# 224. Public API — Orders

允许查询：

```http
GET /api/v1/trading/orders
GET /api/v1/trading/orders/{orderId}
GET /api/v1/trading/orders/{orderId}/fills
GET /api/v1/trading/orders/{orderId}/recovery
```

---

# 225. Public API — Recovery

typed：

```http
POST /api/v1/trading/orders/{orderId}/recovery-requests
```

仅：

```text
query/reconcile
```

不接受目标status参数。

---

# 226. Public API — Managed Cancel

如暴露：

```http
POST /api/v1/trading/orders/{orderId}/cancel-requests
```

必须：

```text
QSP-managed
permission
Human actor where required by policy
Idempotency-Key
expectedRevision
final Live action permission
guard
```

---

# 227. No Manual Truth Override

绝不提供：

```http
POST .../mark-filled
POST .../mark-cancelled
POST .../mark-failed
POST .../release-reservation
```

用于绕过Exchange facts。

---

# 228. Public API — Channel

```http
GET /api/v1/trading/live-execution/channel
GET /api/v1/trading/live-execution/private-stream
GET /api/v1/trading/live-execution/rate-limit
```

metadata only。

---

# 229. Frontend — Order Workbench

每个Live Order显示：

```text
ExecutionRequest
Position
StrategyVersion lineage
clientOrderId
exchangeOrderId
status
requested amount
normalized amount
rules revision
request fingerprint short id
submit attempt
submit outcome
fills
actual fees
recovery status
reconciliation links
event timestamps
```

---

# 230. UNKNOWN UI

高可见：

```text
UNKNOWN
Outcome not known.
Do not retry as a new order.
Recovery/reconciliation required.
```

---

# 231. No Retry-New-Order Button

UNKNOWN绝无：

```text
Retry as new order
```

---

# 232. Recovery UI

显示：

```text
recovery attempts
exact clientOrderId query evidence
trade query evidence
latest observation
reconciliation run
resolution
age
```

---

# 233. Cancel UI

必须提示：

```text
Cancel request does not guarantee cancellation.
Fill may race with cancel.
```

---

# 234. Private Channel UI

显示：

```text
connection state
subscription state
connection generation
last event at
processing lag
last private call
reconciliation required
rate limit health
clock health
```

---

# 235. No Secret Frontend

只显示：

```text
credential configured yes/no
masked alias
health
environment
```

---

# 236. Operational Metrics

至少：

```text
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

---

# 237. No High-Cardinality Metric Labels

禁止：

```text
orderId
clientOrderId
exchangeOrderId
exchangeTradeId
positionId
strategyVersionId
credentialId
```

---

# 238. Required Alerts

至少：

```text
UNKNOWN_ORDER_PRESENT
UNKNOWN_ORDER_AGED
PRIVATE_STREAM_UNHEALTHY
PRIVATE_STREAM_RECONNECT_LOOP
PRIVATE_EVENT_POISON
LIVE_EXECUTION_AUTH_FAILED
LIVE_EXECUTION_PERMISSION_FAILED
FILL_GAP
MANAGED_ASSET_SHORTFALL
ORPHAN_QSP_ORDER
TIME_SKEW_HIGH
RATE_LIMIT_EXHAUSTION
STALE_NON_TERMINAL_ORDER
RECONCILIATION_FAILED_AFTER_STREAM_GAP
```

---

# 239. Structured Logs

可包含：

```text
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

但无secret。

---

# 240. Audit

至少：

```text
LIVE_ORDER_CREATED
LIVE_ORDER_SUBMITTING
LIVE_ORDER_SUBMIT_ACCEPTED
LIVE_ORDER_SUBMIT_REJECTED
LIVE_ORDER_SUBMIT_AMBIGUOUS
LIVE_ORDER_UNKNOWN
LIVE_ORDER_RECOVERY_STARTED
LIVE_ORDER_RECOVERY_RESOLVED
LIVE_ORDER_CANCEL_REQUESTED
LIVE_ORDER_CANCEL_AMBIGUOUS
PRIVATE_STREAM_DISCONNECTED
PRIVATE_STREAM_RECONCILED
TESTNET_EXECUTION_ACCEPTANCE_STARTED
TESTNET_EXECUTION_ACCEPTANCE_COMPLETED
```

---

# 241. M11-W08 — Fault-Injection Harness

必须在不依赖真实Testnet的情况下模拟：

```text
failure before send
timeout after send
connection reset during write
malformed response after send
duplicate response
event before response
event after response
duplicate event
out-of-order event
missing event
stream disconnect
duplicate stream generation
process crash
DB failure before outcome persistence
DB failure after inbox persistence
rate limit
timestamp reject
auth reject
permission reject
filter reject
insufficient balance
order not found
duplicate clientOrderId
partial fill
cancel-fill race
```

---

# 242. Deterministic Fake Exchange

建议实现：

```text
FakeBinanceTradingTransport
FakeBinancePrivateStream
FaultPlan
```

仅test/acceptance profile。

production不可加载。

---

# 243. Fault Plan

可显式配置：

```text
BEFORE_SEND_FAIL
AFTER_SEND_TIMEOUT_ORDER_CREATED
AFTER_SEND_TIMEOUT_ORDER_NOT_CREATED
RESPONSE_ACCEPTED
RESPONSE_REJECTED
EVENT_BEFORE_RESPONSE
DUPLICATE_EVENT
OUT_OF_ORDER_EVENT
STREAM_GAP
CANCEL_FILL_RACE
```

---

# 244. Fault Harness Does Not Change Business Code

真实adapter与fake adapter共享：

```text
LiveExecutionService
Order lifecycle
Fill application
Recovery
```

---

# 245. Controlled Testnet Profile

命名可：

```text
binance-testnet
```

必须：

```text
environment=TESTNET
TESTNET account binding
TESTNET credential
explicit opt-in
no production credential
separate local config
```

---

# 246. Testnet Environment Guard

如果：

```text
runtime TESTNET
credential LIVE
```

hard block。

如果：

```text
runtime PRODUCTION
credential TESTNET
```

hard block。

---

# 247. Testnet Live Flags

只有dedicated profile：

```text
qsp.live-trading.enabled=true
qsp.live.execution.enabled=true
```

普通dev/test默认仍false。

---

# 248. Testnet Guard Authorization

必须是：

```text
non-production-only test authorization
```

不是production Go-Live approval。

---

# 249. No Production Credential In CI

CI必须全部使用：

```text
fake/mocked credentials
```

真实Testnet smoke可人工/受控pipeline执行。

---

# 250. Testnet Acceptance Does Not Replace Fault Testing

因为Testnet无法可靠制造：

```text
after-send timeout
crash boundary
duplicate/out-of-order event
ambiguous cancel
```

---

# 251. Testnet Acceptance Plan

必须生成：

```text
TestnetExecutionAcceptancePlan
```

至少绑定：

```text
source revision
artifact digest
runtime config hash
TESTNET account binding
credential profile metadata ref
symbol
small configured quote budget
risk policy
Champion/strategy lineage or acceptance fixture identity
Guard test authorization
start time
max duration
abort criteria
plan hash
```

---

# 252. Testnet Budget

不要在代码写死具体金额。

配置：

```text
testnetMaxQuoteAmount
```

必须：

```text
small
bounded
explicit
plan-bound
```

---

# 253. Testnet BUY Acceptance

通过正常M11 execution链：

```text
admitted ExecutionRequest
→ Order CREATED
→ clientOrderId
→ SUBMITTING
→ guard/preflight
→ real TESTNET submit
→ private/query observation
→ actual Fill
→ Position/Portfolio update
```

---

# 254. Testnet BUY Evidence

至少：

```text
ExecutionRequest id
Order id
clientOrderId
exchangeOrderId
submit attempt
request fingerprint
actual fills
actual commissions
Position acquisition result
reservation consume/release
reconciliation result
channel state
```

---

# 255. Testnet SELL Acceptance

必须针对同一受控Testnet BUY形成的QSP Position：

```text
CLOSE ExecutionRequest
→ MARKET SELL quantity
→ actual Fill
→ remaining quantity
→ released cost basis
→ realized PnL
```

---

# 256. Do Not Fake Testnet Position

不能：

```text
manually create fake exchange BTC
then pretend it is QSP Position
```

如果使用fixture加速局部adapter测试，只能作为M11 precondition test，不计为round-trip system acceptance。

---

# 257. Testnet Round Trip

完整Testnet smoke应：

```text
BUY
→ actual Fill
→ QSP Position
→ SELL
→ actual Fill
→ Position terminal / dust-aware outcome
→ realized PnL
```

---

# 258. Profit Not Required For Acceptance

Testnet验收目标是：

```text
execution correctness
```

不是：

```text
trade profitability
```

不能为了“赚钱”更改strategy/risk语义。

---

# 259. Dust In Testnet

如果SELL后存在Exchange rule dust：

```text
do not fake Position CLOSED
```

验收应报告：

```text
residual quantity
dust reason
```

若选择的测试参数可避免dust，则plan中说明。

---

# 260. Testnet Reconciliation

BUY/SELL后都必须：

```text
Account Reconciliation
```

并验证：

```text
Order
Fill
Position
Portfolio
balance coverage
```

---

# 261. Testnet Private Stream

必须证明：

```text
real event intake works
```

但query/reconciliation也必须独立验证。

---

# 262. Testnet Restart Acceptance

至少执行一次：

```text
non-terminal or recently terminal state
→ controlled app restart
→ startup recovery
→ reconciliation
→ no duplicate order
→ no duplicate Fill
```

若Testnet无法稳定保持non-terminal MARKET状态，则使用fault harness完成严格crash边界，并在Testnet验证terminal restart reconciliation。

---

# 263. Testnet Stream Reconnect

受控断开private stream：

```text
new entry blocked
→ reconnect
→ reconciliation
→ readiness restored
```

---

# 264. Testnet Abort Conditions

至少：

```text
UNKNOWN unresolved
unexpected production environment
credential environment mismatch
account reconciliation inconsistent
private stream unrecoverable
ClockHealth unsafe
risk hard breach
integrity critical
unexpected external activity
order/fill mismatch
```

---

# 265. Abort Is Restrictive

发生abort：

```text
ENTRY_BLOCK / EXECUTION_HALT / QUARANTINE as appropriate
```

绝不能：

```text
blind cancel all
force sell all
mark facts terminal
```

---

# 266. M11 Controlled Production Safety

M11结束时：

```text
production adapter code exists
```

但默认production：

```text
qsp.live-trading.enabled=false
qsp.live.execution.enabled=false
LiveTradingControl=DISABLED
ProductionSideEffectGuard=BLOCKED
```

---

# 267. M11 Does Not Arm Production Guard

Production ARM仍属于后续：

```text
Production Acceptance
Production Readiness
Go-Live Governance
```

---

# 268. M11 Does Not Enable Production Live

---

# 269. M11 Does Not Declare Go-Live Ready

M11 only proves：

```text
controlled execution mechanics are technically safe enough
to proceed to production-governance milestones
```

---

# 270. Mandatory Unit Tests — Request Rules

```text
MarketBuyUsesQuoteOrderQtyTest
MarketSellUsesBaseQuantityTest
BuyNoBaseQuantityTest
SellNoQuoteOrderQtyTest
BuyBudgetNeverExceedsReservationTest
FeeSafetyBudgetTest
ActualFeeOverridesSafetyEstimateTest
BaseFeeBuyAccountingTest
QuoteFeeBuyAccountingTest
ThirdAssetFeePreservedTest
SellFeeNetIncomeTest
NoHardcodedPrecisionArchitectureTest
SellNormalizationTest
SellDustDoesNotFakeCloseTest
RulesRevisionRevalidationTest
NormalizationEvidenceTest
DecisionToSubmitAgeTest
NoSimulatedSlippageLiveTest
```

---

# 271. Mandatory Tests — clientOrderId

```text
ClientOrderIdStableTest
ClientOrderIdCharsetCompatibilityTest
ClientOrderIdLengthCompatibilityTest
ClientOrderIdNoSecretTest
ClientOrderIdUniquePerAccountIT
ClientOrderIdRestartStableTest
DuplicateExecutionRequestReturnsExistingOrderIT
ConcurrentDuplicateExecutionRequestIT
DuplicateClientOrderIdExchangeResponseRecoveryTest
```

---

# 272. Mandatory Tests — Persist Before Submit

```text
OrderPersistedBeforeSubmitTest
ClientOrderIdPersistedBeforeSubmitTest
SubmittingPersistedBeforeSubmitTest
SubmitAttemptPersistedBeforeNetworkTest
NoLongTransactionAcrossNetworkTest
CrashAfterSubmittingBeforeSendTest
CrashAfterSendBeforeOutcomePersistTest
OnlyOneAutomaticPlacementAttemptTest
```

---

# 273. Mandatory Tests — Outcome Classification

```text
DefiniteLocalPreSendFailureRejectedTest
DefiniteExchangeRejectTest
TimeoutAfterSendAmbiguousTest
ConnectionResetDuringWriteAmbiguousTest
DnsConnectFailureBeforeSendDefiniteTest
MalformedResponseAfterSendAmbiguousTest
AcceptedNewTest
AcceptedFilledViaObservationPathTest
AuthRejectTest
TimestampDefiniteRejectTest
TimestampAmbiguousTest
UnknownExchangeErrorConservativeTest
```

---

# 274. Mandatory Tests — Final Guard

```text
LiveTradingDisabledBlocksSubmitTest
LiveExecutionDisabledBlocksSubmitTest
ControlDisabledBlocksSubmitTest
EntryBlockBlocksBuyTest
ExecutionHaltBlocksSubmitTest
AccountQuarantineBlocksSubmitTest
GuardBlockedBlocksSubmitTest
ReadinessDropBeforeSubmitTest
RiskPolicyChangedBeforeSubmitTest
RiskReservationMissingBeforeSubmitTest
CapitalReservationMissingBeforeSubmitTest
PositionChangedBeforeSellSubmitTest
SymbolStoppedTradingBeforeSubmitTest
ClockUnsafeBeforeSubmitTest
CredentialEnvironmentMismatchTest
KillSwitchVsSubmitRaceTest
```

---

# 275. Mandatory Tests — UNKNOWN

```text
UnknownStatusIsNonTerminalTest
UnknownKeepsBuyCapitalReservationTest
UnknownKeepsRiskReservationTest
UnknownKeepsPendingEntryTest
UnknownSellKeepsPendingExitTest
UnknownDoesNotGenerateClientOrderId2Test
UnknownDoesNotPlacementRetryTest
UnknownExactClientOrderIdQueryFirstTest
UnknownSingleNotFoundNotResolvedTest
UnknownConfirmedNotFoundPolicyTest
UnknownAgedStillUnknownTest
UnknownBlocksNewEntryTest
UnknownRecoveryIdempotentTest
```

---

# 276. Mandatory Tests — Startup Recovery

```text
StartupScansUnknownTest
StartupScansSubmittingTest
StartupScansCancelPendingTest
StartupScansPartialTest
StartupScansSubmittedTest
StartupDoesNotConsumeNewEntryFirstTest
SubmittingFoundRecoveryTest
SubmittingNotFoundBecomesUnknownTest
SubmittedTradeGapRecoveryTest
PartialFillRecoveryTest
CancelPendingRecoveryTest
RestartNoDuplicateOrderTest
RestartNoDuplicateFillTest
```

---

# 277. Mandatory Tests — Private Stream

```text
PrivateStreamLifecycleTest
PrivateStreamReadyNotReconciledTest
InboxBeforeProcessingTest
InboxCrashRecoveryTest
DuplicateInboxTest
DuplicateConnectionGenerationTest
ExecutionEventMappingTest
UnknownOptionalFieldTest
MissingCriticalFieldPoisonTest
UnknownCriticalEventDegradesTest
PoisonEventDoesNotInfiniteRetryTest
StreamDisconnectBlocksEntryTest
SocketReconnectAloneNotReadyTest
ReconnectReconciliationRestoresReadinessTest
BalanceEventDoesNotMutatePortfolioTest
BalanceEventDoesNotCreateFillTest
```

---

# 278. Mandatory Tests — Fill

```text
ExchangeTradeIdIdempotencyIT
EventBeforeResponseTest
ResponseBeforeEventTest
DuplicateExecutionReportTest
OutOfOrderOrderStatusTest
OldEventMissingFillStillAppliedTest
CumulativeQuantityMatchTest
CumulativeQuantityGapNoSyntheticFillTest
ActualCommissionPersistenceTest
PartialBuyAccountingTest
PartialSellAccountingTest
FinalBuyUnusedReservationReleaseTest
FinalSellPnlTest
SameTimestampFillStableOrderTest
FillImmutableTest
```

---

# 279. Mandatory Tests — Cancel

```text
ManagedOrderCancelOnlyTest
ExternalOrderCancelRejectedTest
UnknownOrderQueryBeforeCancelTest
CancelPendingPersistedBeforeNetworkTest
CancelAcceptedNotImmediatelyCancelledTest
CancelAmbiguousNotCancelledTest
CancelAcceptedThenFillTest
CancelRejectedAlreadyFilledTest
CancelNotFoundAmbiguousRecoveryTest
PartialFillThenCancelTest
NoTimedMarketAutoCancelTest
NoGenericCancelRetryTest
```

---

# 280. Mandatory Tests — Rate Limit / Channel

```text
RateLimitCategoriesTest
RecoveryPriorityOverBuyTest
RiskReducingSellPriorityOverBuyTest
RateLimitDegradesNewEntryTest
QueryBackoffBoundedTest
NoPlacementRetryOnRateLimitTest
OperationalJitterDoesNotChangeIdentityTest
CircuitOpenBlocksBuyTest
AuthFailureChannelStateTest
PermissionFailureChannelStateTest
ChannelHeartbeatNotReconciliationTest
```

---

# 281. Mandatory Tests — Security

```text
BinanceCredentialLeaseScopeTest
NoApiKeyPersistenceTest
NoSignaturePersistenceTest
NoSecretInAttemptTest
NoSecretInRawEventTest
NoSecretInLogTest
NoSecretInMetricTest
NoSecretInTraceTest
TestnetLiveCredentialMismatchTest
ProductionTestnetCredentialMismatchTest
```

---

# 282. Mandatory Tests — Testnet Harness

Automated/fake：

```text
FakeTransportBuyHappyPath
FakeTransportSellHappyPath
FakeTransportTimeoutAfterSend
FakeTransportUnknownRecoveryFound
FakeTransportUnknownRecoveryConfirmedNotFound
FakePrivateStreamGap
FakePrivateStreamDuplicate
FakeCancelFillRace
FakeRestartRecovery
```

Controlled actual Testnet：

```text
TestnetCredentialHealthSmoke
TestnetSignedPrivateQuerySmoke
TestnetMarketBuySmoke
TestnetPrivateFillObservationSmoke
TestnetReconciliationAfterBuySmoke
TestnetMarketSellSmoke
TestnetReconciliationAfterSellSmoke
TestnetStreamReconnectSmoke
```

若actual Testnet在当前环境不可运行：

```text
NOT RUN
```

不得伪PASS。

M11 Exit是否允许Testnet NOT RUN必须由项目验收者决定；Codex不能自行waive。

---

# 283. Fault Injection — Before Send

构造：

```text
serialization fail
credential unavailable
guard block
DNS connect failure with proven no bytes sent
```

结果：

```text
definite non-send
no UNKNOWN
no second placement
```

---

# 284. Fault Injection — After Send

构造：

```text
server creates order
client loses response
```

结果：

```text
UNKNOWN
same clientOrderId query
found
Fill imported
no duplicate order
```

---

# 285. Fault Injection — After Send But No Order

transport may-have-sent但fake exchange不创建：

```text
UNKNOWN
→ bounded confirmation
→ RESOLVED_NOT_FOUND
→ no auto replacement
```

---

# 286. Fault Injection — Event Before Response

```text
FILLED event
→ Fill applied
→ Order FILLED
→ later submit ACK NEW
```

最终：

```text
FILLED
```

不回退。

---

# 287. Fault Injection — Old Event With Missing Fill

即使：

```text
eventTime < lastOrderUpdate
```

若新exchangeTradeId：

```text
Fill applied
```

---

# 288. Fault Injection — Missing Fill

exchange cumulative > local fill sum：

```text
reconciliation
```

不synthetic。

---

# 289. Fault Injection — Crash Boundaries

至少：

```text
after Order CREATED commit
after SUBMITTING commit before send
after bytes sent before response
after response before local outcome commit
after inbox commit before processing
after Fill commit before inbox processed
after partial Fill before order status update
after cancel send before response
```

---

# 290. Crash Recovery Requirement

每个边界必须满足：

```text
no duplicate economic effect
no lost authoritative Fill
no unsafe reservation release
no blind placement retry
```

---

# 291. Architecture Tests

必须断言：

```text
strategy module has no Binance dependency
portfolio domain has no Binance DTO
trading api has no Binance DTO
Binance adapter cannot access PositionRepository directly
Binance adapter cannot access PortfolioRepository directly
private stream event mapping goes through application observation path
recovery does not call placement submit
watchdog does not call placement submit
generic job retry cannot invoke order placement retry
AI module cannot call LiveExecutionGateway
frontend cannot create ExecutionRequest directly through generic order API
```

---

# 292. PostgreSQL Testcontainers

必须覆盖：

```text
one Order per ExecutionRequest
clientOrderId uniqueness
exchangeTradeId uniqueness
submit attempt uniqueness
concurrent worker claim
unknown reservation persistence
private inbox crash recovery
fill dedup
recovery idempotency
cancel race state
startup recovery
```

---

# 293. No H2 Sole Proof

---

# 294. WebSocket Simulation

必须可测试：

```text
duplicate connection
connection rotation
event before response
out-of-order events
disconnect/reconnect
malformed event
backpressure
poison row
```

---

# 295. Backpressure

private event processing backlog超过阈值：

```text
ExecutionChannelReadiness DEGRADED
new entry blocked
```

---

# 296. Processing Lag

配置：

```text
qsp.live.private-event-max-processing-lag
```

过大：

```text
degrade
```

---

# 297. Execution Configuration

至少：

```text
qsp.live.execution.enabled
qsp.live.order-stale-threshold
qsp.live.unknown-order-alert-threshold
qsp.live.private-event-max-processing-lag
qsp.binance.recv-window
qsp.binance.private-query-timeout
qsp.binance.order-submit-timeout
qsp.binance.cancel-timeout
qsp.binance.recovery-query-limit
qsp.binance.max-fee-safety-rate
qsp.binance.environment
```

12M已有clock threshold则：

```text
do not create competing qsp.binance.max-safe-time-skew authority
```

Binance-specific protocol bound只能作为adapter compatibility constraint，最终ClockHealth authority服从12M。

---

# 298. Safe Defaults

```text
qsp.live.execution.enabled=false
```

---

# 299. Double Capability Gate

真实mutation至少：

```text
qsp.live-trading.enabled=true
AND
qsp.live.execution.enabled=true
```

---

# 300. Full Mutation Gate

真实side effect：

```text
global flags
AND account/environment/credential match
AND LiveTradingControl action allowed
AND OperationalSafetyOverlay permits
AND LiveReadiness permits
AND TradeEligibility still valid
AND LiveRisk permits
AND ProductionSideEffectGuard ARMED
AND execution-time preflight PASS
AND current Order/Position/reservation state valid
AND current symbol rules valid
AND current channel safe
```

---

# 301. Testnet Is Explicit

不允许：

```text
application starts with testnet enabled because env var missing
```

必须显式：

```text
profile + binding + credential + flags + guard test authorization
```

---

# 302. Production Is Fail-Closed

任何：

```text
missing env
missing credential
unknown account binding
unknown guard state
unknown readiness
unknown clock
unknown risk
```

→ no mutation。

---

# 303. M11 Requirement Catalog

至少：

```text
QSP-15N-REQ-001 M11 real Exchange mutation capability may only be introduced after M10 acceptance

QSP-15N-REQ-002 M11 acceptance must not itself arm production ProductionSideEffectGuard, enable production LiveTradingControl or perform production Go-Live

QSP-15N-REQ-003 LiveExecutionGateway must remain exchange-neutral at application/domain boundaries and Binance DTOs must remain internal

QSP-15N-REQ-004 V1 live execution must support MARKET orders only

QSP-15N-REQ-005 V1 MARKET BUY must use quoteOrderQty and V1 MARKET SELL must use normalized base quantity

QSP-15N-REQ-006 BUY quoteOrderQty must never exceed its approved/reserved quote budget and must apply explicit fee-safety policy when configured

QSP-15N-REQ-007 actual exchange Fill commission must remain authoritative for financial accounting and safety fee estimates must never replace actual fees

QSP-15N-REQ-008 SymbolTradingRules and trading status must be revalidated before send without hardcoded precision

QSP-15N-REQ-009 unsellable dust must never be converted into a fake Position close

QSP-15N-REQ-010 materially changed filter normalization must reject or follow explicit policy rather than silently change approved Intent economics

QSP-15N-REQ-011 one ExecutionRequest must map to at most one logical Live Order

QSP-15N-REQ-012 stable clientOrderId must be generated and durably persisted before any external placement side effect

QSP-15N-REQ-013 clientOrderId must remain immutable for the logical Order and must never contain secrets or sensitive identity

QSP-15N-REQ-014 local Order must be durably persisted before external placement

QSP-15N-REQ-015 Order SUBMITTING and exact request fingerprint must be durably persisted before external placement

QSP-15N-REQ-016 no external network call may occur inside a long business DB transaction

QSP-15N-REQ-017 V1 automatic placement side effect count must be at most one per logical Order

QSP-15N-REQ-018 duplicate execute calls for the same ExecutionRequest must return/recover the same Order rather than create a second Order

QSP-15N-REQ-019 immediate execution outcomes must be classified as ACCEPTED, REJECTED or AMBIGUOUS using conservative transport/send certainty

QSP-15N-REQ-020 REJECTED may only represent a definite no-order outcome

QSP-15N-REQ-021 any may-have-sent outcome that cannot prove acceptance or rejection must become AMBIGUOUS and Order UNKNOWN

QSP-15N-REQ-022 UNKNOWN must remain non-terminal and must never be converted to FAILED solely because of age or timeout

QSP-15N-REQ-023 UNKNOWN must never trigger a new clientOrderId or automatic replacement placement

QSP-15N-REQ-024 UNKNOWN BUY must retain risk reservation, capital reservation and PENDING_ENTRY ownership until ambiguity is resolved

QSP-15N-REQ-025 UNKNOWN SELL must retain PENDING_EXIT semantics and must not restore sellability in a way that permits duplicate SELL before authoritative resolution

QSP-15N-REQ-026 UNKNOWN recovery must query the exact stable clientOrderId before any other compensating action

QSP-15N-REQ-027 one not-found observation must not be sufficient to resolve a may-have-sent order as absent

QSP-15N-REQ-028 confirmed-not-found must be governed by a bounded versioned evidence policy including required queries/reconciliation

QSP-15N-REQ-029 even confirmed-not-found must not automatically replacement-submit the original economic intent

QSP-15N-REQ-030 startup must recover SUBMITTING/UNKNOWN/CANCEL_PENDING/SUBMITTED/PARTIALLY_FILLED orders before normal new-entry execution resumes

QSP-15N-REQ-031 recovery retries may retry read-only queries but must never act as implicit placement retry

QSP-15N-REQ-032 stale non-terminal watchdog must query/reconcile only and must never placement-retry

QSP-15N-REQ-033 manual recovery must not allow an operator to type or select a fabricated final Order status

QSP-15N-REQ-034 the final Exchange mutation boundary must re-evaluate M10 global flags, control, operational restrictions, guard, readiness, risk, eligibility, current Order/Position/reservation state, symbol rules, clock and channel health

QSP-15N-REQ-035 ProductionSideEffectGuard ARMED must remain mandatory for every real placement/cancel mutation

QSP-15N-REQ-036 M11 production must remain blocked from Guard ARM until formal later Go-Live authorization exists

QSP-15N-REQ-037 Testnet guard authorization must be explicitly non-production and must fail production startup if accidentally configured

QSP-15N-REQ-038 Kill Switch racing with submit must never cause QSP to pretend a request was not sent when it may already have crossed the network boundary

QSP-15N-REQ-039 private account/order event intake must persist a sanitized inbox record before business application

QSP-15N-REQ-040 private event processing must be idempotent across crash after inbox commit and crash after Fill commit

QSP-15N-REQ-041 duplicate and out-of-order private events must not duplicate Fill or regress Order state

QSP-15N-REQ-042 an old event carrying a previously unseen authoritative Fill must still apply that Fill

QSP-15N-REQ-043 missing critical private event fields must degrade channel and trigger reconciliation rather than guessing values

QSP-15N-REQ-044 stream reconnect alone must not restore new-entry readiness; reconciliation must complete first

QSP-15N-REQ-045 account balance events must never directly mutate QSP Portfolio capital or be used to invent Fill

QSP-15N-REQ-046 exchange Fill and exchange commission must be immutable authoritative execution/accounting facts

QSP-15N-REQ-047 Fill idempotency must use stable exchange trade identity with correct Exchange scope

QSP-15N-REQ-048 exchange cumulative quantity greater than local unique Fill sum must trigger trade-gap recovery and must not synthesize a difference Fill

QSP-15N-REQ-049 partial BUY/SELL Fill application must update Position/Portfolio incrementally through the canonical application path

QSP-15N-REQ-050 LiveExecutionGateway and Binance adapter must not directly mutate Position or Portfolio repositories

QSP-15N-REQ-051 cancel must be a managed Order lifecycle operation rather than StrategyDecision or arbitrary external order command

QSP-15N-REQ-052 CANCEL_PENDING must be persisted before cancel mutation

QSP-15N-REQ-053 cancel ACCEPTED must not be treated as final CANCELLED until authoritative Order/Fill state confirms it

QSP-15N-REQ-054 cancel/fill race must preserve every authoritative Fill even if cancel was requested first

QSP-15N-REQ-055 cancel ambiguity must query/reconcile and must not fabricate cancellation

QSP-15N-REQ-056 M11 must not implement time-based automatic cancel of MARKET orders

QSP-15N-REQ-057 generic worker/job retry must never blindly retry placement or cancel mutation

QSP-15N-REQ-058 rate-limit policy must preserve recovery/reconciliation capacity ahead of new BUY activity

QSP-15N-REQ-059 private execution channel health must degrade on auth/permission/stream/backlog conditions and must feed LiveReadiness

QSP-15N-REQ-060 Binance credentials must remain materialized only inside the bounded infrastructure signing boundary and must never appear in DB/log/audit/event/metric/trace/frontend

QSP-15N-REQ-061 TESTNET and LIVE runtime/account/credential environments must be hard-separated

QSP-15N-REQ-062 M11 CI must not require or embed production credentials

QSP-15N-REQ-063 controlled actual Testnet acceptance must use a bounded explicit plan and must not be mistaken for Production Acceptance

QSP-15N-REQ-064 controlled Testnet BUY evidence must prove persisted Order/clientOrderId before side effect and actual Fill/fee afterward

QSP-15N-REQ-065 controlled Testnet SELL evidence must prove quantity normalization, actual Fill/fee, Position quantity change and actual realized accounting

QSP-15N-REQ-066 Testnet smoke must not be treated as a substitute for ambiguous-submit, crash, duplicate, out-of-order and cancel-race fault injection

QSP-15N-REQ-067 Testnet or fake restart acceptance must prove no duplicate Order/Fill and recovery before new entry

QSP-15N-REQ-068 production defaults must remain qsp.live-trading.enabled=false and qsp.live.execution.enabled=false after M11

QSP-15N-REQ-069 no public generic place-order/buy/sell API may be added in M11

QSP-15N-REQ-070 manual recovery/cancel APIs must be typed, managed-order scoped, backend-authorized, idempotent and revision-aware where applicable

QSP-15N-REQ-071 Redis must not become Order/Fill/UNKNOWN authority

QSP-15N-REQ-072 PostgreSQL must durably own Order, Fill, submit attempt, recovery attempt and private inbox facts

QSP-15N-REQ-073 Live order/fill metrics must avoid high-cardinality identifiers

QSP-15N-REQ-074 UNKNOWN and private-stream/reconciliation failures must create visible operational evidence and safety restrictions per M10 policy

QSP-15N-REQ-075 M11 full verification must include PostgreSQL Testcontainers, private-stream simulation, fault injection, architecture tests and M0–M10 regression

QSP-15N-REQ-076 any current Binance official API incompatibility discovered during implementation must stop the affected batch rather than silently inventing a provider contract

QSP-15N-REQ-077 Codex may mark M11 READY_FOR_REVIEW but must not self-declare M11 ACCEPTED or Production Ready
```

建议全部 Q0。

---

# 304. M11 Rejection Conditions — Placement Identity

任一：

```text
clientOrderId generated after network
new clientOrderId on timeout
two Orders for one ExecutionRequest
attemptNo=2 auto placement
timestamp/random-only clientOrder identity
secret embedded in clientOrderId
```

→ M11拒绝。

---

# 305. Rejection — Persistence Boundary

```text
network send before Order commit
network send before SUBMITTING commit
network call inside long transaction
request economics mutated after SUBMITTING
```

---

# 306. Rejection — Outcome Classification

```text
timeout → REJECTED by default
connection reset → FAILED by default
unknown exchange error → FAILED
old UNKNOWN → FAILED by timeout
```

---

# 307. Rejection — UNKNOWN

```text
UNKNOWN releases BUY reservation
UNKNOWN restores SELL to OPEN
UNKNOWN auto resubmits
UNKNOWN gets new clientOrderId
single not-found resolves absence
operator manually marks status
```

---

# 308. Rejection — Private Stream

```text
process event before inbox persistence
duplicate event duplicates Fill
out-of-order event regresses Order
socket reconnect immediately sets READY
balance delta creates Fill
```

---

# 309. Rejection — Fill

```text
estimated fee replaces actual fee
cumulative mismatch creates synthetic Fill
Fill mutable in-place
Binance adapter updates Position repository
```

---

# 310. Rejection — Cancel

```text
cancel request immediately marks CANCELLED
cancel result discards racing Fill
blind cancel UNKNOWN
automatic cancel retry loop
cancel-all on DISABLED
```

---

# 311. Rejection — Safety

```text
production Guard bypass
production Guard ARM via test authorization
qsp.live.execution.enabled=true default
LIVE credential in testnet
TESTNET credential in production
M11 sets production ENABLED
```

---

# 312. Rejection — Testnet Evidence

```text
production key used in CI
manual screenshot-only PASS
testnet profit treated as correctness proof
fault injection skipped because Testnet smoke worked
```

---

# 313. M11 Exit Criteria — Execution Model

必须：

```text
MARKET BUY quoteOrderQty
MARKET SELL quantity
stable request model
normalization evidence
fee safety
actual fee authority
```

---

# 314. Exit — Persist Before Submit

必须自动证明：

```text
Order committed
clientOrderId committed
SUBMITTING committed
SubmitAttempt committed
before first outbound mutation byte
```

---

# 315. Exit — Single Logical Order

并发duplicate ExecutionRequest：

```text
one Order
one placement side effect
```

---

# 316. Exit — UNKNOWN

至少完整通过：

```text
timeout after send → UNKNOWN
UNKNOWN keeps reservations
query same clientOrderId
found recovery
confirmed-not-found recovery
no replacement placement
```

---

# 317. Exit — Private Stream

必须：

```text
persist-before-process
duplicate-safe
out-of-order-safe
reconnect requires reconciliation
```

---

# 318. Exit — Fill

必须证明：

```text
actual fee
partial buy
partial sell
full fill
Fill idempotency
PnL/accounting integration
```

---

# 319. Exit — Cancel

必须：

```text
CANCEL_PENDING before send
fill race safe
ambiguous cancel not terminal
```

---

# 320. Exit — Startup Recovery

restart后：

```text
no new entry before recovery
no duplicate order
no duplicate fill
```

---

# 321. Exit — Channel Safety

必须：

```text
auth failure
time unsafe
rate limit pressure
stream gap
poison event
```

可正确降级LiveReadiness/restriction。

---

# 322. Exit — Testnet

如果项目验收要求actual Testnet：

至少：

```text
signed private query
MARKET BUY
actual Fill
actual fee
reconciliation
MARKET SELL
actual Fill
actual fee
reconciliation
stream reconnect
```

全部证据绑定exact build/config。

---

# 323. Exit — Production Remains Off

M11完成后仍：

```text
Production:
  qsp.live-trading.enabled=false
  qsp.live.execution.enabled=false
  LiveTradingControl=DISABLED
  Guard=BLOCKED
```

---

# 324. No “Temporary Production Smoke”

禁止Codex为了验收：

```text
briefly enable production with tiny size
```

M11 productionเงินจริง：

```text
0
```

---

# 325. Required Runbooks

至少生成/更新：

```text
docs/runbooks/LIVE-ORDER-UNKNOWN.md
docs/runbooks/LIVE-ORDER-RECOVERY.md
docs/runbooks/PRIVATE-STREAM-DISCONNECT.md
docs/runbooks/FILL-GAP.md
docs/runbooks/LIVE-CANCEL-RACE.md
docs/runbooks/LIVE-EXECUTION-AUTH-FAILURE.md
docs/runbooks/BINANCE-RATE-LIMIT.md
docs/runbooks/BINANCE-TIMESTAMP-ERROR.md
docs/runbooks/TESTNET-LIVE-EXECUTION.md
```

已有同义文档则更新，不重复造。

---

# 326. LIVE-ORDER-UNKNOWN Runbook

至少：

```text
identify Order/clientOrderId
do not create new Order
do not release reservations
query exact clientOrderId
query trades
run reconciliation
capture evidence
resolve only by policy
no manual final status
re-arm separately
```

---

# 327. PRIVATE-STREAM-DISCONNECT

至少：

```text
block new entry
do not assume no Fill
reconnect/auth/subscribe
run reconciliation
import missed trades
check inbox backlog
restore channel only after consistency
```

---

# 328. FILL-GAP

至少：

```text
compare exchange cumulative vs local unique Fill sum
query authoritative trades
never synthesize delta Fill
verify actual fees
recompute Order/Position/PnL
integrity scan
```

---

# 329. CANCEL-RACE

至少：

```text
preserve known Fill
query current order
do not assume cancel success
do not reopen sold quantity
do not blind cancel again
```

---

# 330. AGENTS Update

至少加入：

```text
Real Exchange mutation is R3.
Order/clientOrderId/SUBMITTING must commit before network placement.
One ExecutionRequest -> one logical Live Order.
V1 automatic placement attempt count is one.
Never blind-retry UNKNOWN with a new clientOrderId.
UNKNOWN retains BUY risk/capital reservation and PENDING_ENTRY.
UNKNOWN SELL retains PENDING_EXIT until authoritative resolution.
Query/recovery retry is not placement retry.
No generic job retry may resend order placement/cancel.
Private events persist to inbox before business apply.
Fill identity is exchange trade identity and Fill is immutable.
Apply unseen Fill even if event is older than current Order state.
Never synthesize a Fill from cumulative quantity or balance delta.
Actual exchange fee is authoritative.
Binance adapter never mutates Position/Portfolio repositories directly.
Cancel request != cancelled; fill may race with cancel.
Socket reconnect != reconciliation complete.
Testnet != Production.
Production Guard cannot be bypassed or armed through test authorization.
No public manual buy/sell/place-order endpoint.
```

---

# 331. PROJECT_STATUS

```text
Current Milestone: M11
```

---

# 332. WORK-QUEUE

登记：

```text
M11-W01 ... M11-W08
M11-EXIT-B01
```

---

# 333. Risk Register

至少：

```text
duplicate placement after timeout
clientOrderId collision
submit-before-persist
crash after send before outcome
unknown order reservation leak/release
sell duplicate / oversell
private event loss
duplicate Fill
out-of-order state regression
synthetic Fill from cumulative quantity
fee asset conversion gap
cancel-fill race
stream reconnect false-ready
rate-limit starvation of recovery
timestamp skew
credential environment cross-use
test authorization leaking into production
testnet mistaken for production evidence
provider API contract drift
```

---

# 334. Known Deviations

任何：

```text
official Binance contract differs
Testnet unavailable
provider behavior cannot reproduce expected event
fee field not available for an endpoint
query by clientOrderId behavior differs
```

必须登记：

```text
docs/implementation/KNOWN-DEVIATIONS.md
```

不能silent workaround。

---

# 335. M11 Completion Report

Codex完成后必须输出：

```text
Milestone: M11
State:
Source Revision:
Build Identity:

Execution Model:
- ExecutionGateway:
- Binance adapter:
- MARKET only:
- BUY quoteOrderQty:
- SELL quantity:
- SymbolTradingRules:
- normalization evidence:
- fee safety:
- decision age:

Provider Contract:
- official contract validation date:
- submit transport:
- query transport:
- cancel transport:
- private stream:
- signing:
- error mapping:
- known provider deviations:

Client Order Identity:
- codec:
- namespace:
- uniqueness:
- DB constraints:
- no-secret proof:
- restart stability:

Persist Before Submit:
- Order CREATED:
- clientOrderId commit:
- SUBMITTING commit:
- request fingerprint:
- SubmitAttempt:
- network transaction boundary:
- concurrent claim:

Outcome Classifier:
- ACCEPTED:
- REJECTED:
- AMBIGUOUS:
- send certainty:
- conservative cases:
- numeric error isolation:

Final Safety Gate:
- live-trading flag:
- live-execution flag:
- environment:
- credential:
- control:
- restrictions:
- Guard:
- readiness:
- eligibility:
- risk:
- clock:
- rules:
- channel:
- position/reservation:
- Kill Switch race:

UNKNOWN:
- mapping:
- no retry:
- same clientOrderId:
- BUY reservation:
- SELL pending exit:
- confirmation policy:
- confirmed found:
- confirmed not found:
- no replacement:

Recovery:
- model:
- triggers:
- startup priority:
- SUBMITTING:
- UNKNOWN:
- SUBMITTED:
- PARTIAL:
- CANCEL_PENDING:
- watchdog:
- manual recovery:
- idempotency:

Private Stream:
- lifecycle:
- generation:
- inbox:
- persist-before-process:
- dedup:
- optional fields:
- critical missing fields:
- poison handling:
- disconnect:
- reconnect:
- reconciliation:

Fill:
- identity:
- DB uniqueness:
- immutable:
- actual price:
- actual qty:
- actual fee:
- base fee:
- quote fee:
- third-asset fee:
- partial BUY:
- partial SELL:
- full Fill:
- cumulative mismatch:
- no synthetic fill:
- Position/Portfolio path:

Cancel:
- managed scope:
- preconditions:
- CANCEL_PENDING:
- outcome:
- ambiguous:
- Fill race:
- partial:
- no generic retry:
- no auto market cancel:

Execution Channel:
- readiness:
- auth failure:
- permission failure:
- rate limits:
- priority:
- circuit:
- backpressure:
- processing lag:

Persistence:
- Order:
- Fill:
- submit attempts:
- recovery attempts:
- private inbox:
- channel history:
- cancel audit:
- migrations:
- jOOQ:

API:
- order read:
- recovery command:
- managed cancel:
- no place-order API:
- channel status:

Frontend:
- orders:
- UNKNOWN:
- recovery:
- private channel:
- cancel:
- no retry-new-order:

Observability:
- metrics:
- alerts:
- structured logs:
- no high-cardinality:
- audit:

Fault Injection:
- pre-send failure:
- after-send timeout:
- connection reset:
- malformed response:
- event before response:
- duplicate event:
- out-of-order:
- missing event:
- crash boundaries:
- cancel-fill race:

Testnet:
- profile:
- account binding:
- credential environment:
- plan hash:
- buy smoke:
- buy Fill:
- buy fee:
- reconciliation:
- sell smoke:
- sell Fill:
- sell fee:
- realized accounting:
- reconnect:
- restart:
- actual Testnet status PASS / FAIL / NOT RUN:

Production Safety:
- live-trading default:
- live-execution default:
- persisted control:
- Guard:
- production mutation count during M11 acceptance:
- production test authorization load prevention:

Tests:
- unit:
- domain/application:
- Testcontainers:
- stream simulation:
- fault injection:
- architecture:
- security:
- regression:

Verification:
- commands:
- results:

QSP-15N Requirements:
- covered:
- missing:
- indeterminate:

Known Deviations:
- ...

Deferred:
- production Go-Live
- Production Readiness Review
- production Guard ARM
- LIMIT/maker execution
- native stop/OCO
- multi-exchange
- margin/futures
- execution optimization

Blockers:
- ...

Recommended Next:
- M12 AI Research / Evolution

Ready For Review:
- YES / NO
```

---

# 336. Full Verification

至少实际执行：

```text
cd unx
./mvnw verify
```

如frontend变更：

```text
cd unm
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

如有Playwright M11 UI smoke：

```text
npm run test:e2e
```

具体命令服从repo已有script，不得编造PASS。

---

# 337. Regression

必须保持：

```text
M0-M10 accepted regression
Spring Modulith boundary tests
financial invariant tests
risk reservation tests
security tests
integrity tests
```

---

# 338. M11 Final Acceptance Criteria

完成后必须全部满足：

1. M10 ACCEPTED 后才有真实mutation path。
2. M11不等于Production Go-Live。
3. production live-trading default false。
4. production live-execution default false。
5. production control DISABLED。
6. production Guard BLOCKED。
7. production test guard authorization不可加载。
8. no production money smoke。
9. `LiveExecutionGateway` exchange-neutral。
10. Binance DTO internal。
11. strategy无Binance依赖。
12. portfolio domain无Binance依赖。
13. MARKET only。
14. BUY quoteOrderQty。
15. SELL base quantity。
16. BUY无base quantity。
17. SELL无quoteOrderQty。
18. BUY不超reserved budget。
19. fee safety policy versioned。
20. actual fee authoritative。
21. base fee accounting。
22. quote fee accounting。
23. third asset fee preserved。
24. SELL net income实际fee。
25. no hardcoded precision。
26. SymbolTradingRules fresh。
27. symbol trading status检查。
28. rules revision检查。
29. material normalization不静默。
30. sell dust不fake-close。
31. decision-to-submit age。
32. no simulated live slippage。
33. one ExecutionRequest one Order。
34. DB unique executionRequest。
35. stable clientOrderId。
36. clientOrderId before send。
37. clientOrderId immutable。
38. clientOrderId non-secret。
39. clientOrderId provider-compatible。
40. clientOrderId unique。
41. duplicate execute returns existing。
42. concurrent execute one side effect。
43. Order CREATED persisted before send。
44. exact request frozen。
45. SUBMITTING persisted before send。
46. submit attempt persisted before send。
47. no long DB transaction over network。
48. auto placement attempt max one。
49. query attempt not placement attempt。
50. ACCEPTED semantics。
51. REJECTED definite only。
52. AMBIGUOUS conservative。
53. timeout after send UNKNOWN。
54. connection reset uncertain UNKNOWN。
55. pre-send definite no UNKNOWN。
56. unknown exchange error conservative。
57. duplicate clientOrderId query existing。
58. UNKNOWN non-terminal。
59. UNKNOWN not FAILED by age。
60. UNKNOWN no retry。
61. UNKNOWN no new clientOrderId。
62. UNKNOWN BUY keeps capital reservation。
63. UNKNOWN BUY keeps risk reservation。
64. UNKNOWN BUY keeps PENDING_ENTRY。
65. UNKNOWN SELL keeps PENDING_EXIT。
66. UNKNOWN blocks new entry。
67. exact clientOrderId queried first。
68. one not-found insufficient。
69. confirmation policy versioned。
70. trade cross-check available。
71. reconciliation required by policy。
72. confirmed not found no replacement。
73. BUY confirmed not found compensation safe。
74. SELL confirmed not found compensation safe。
75. known partial Fill never undone。
76. recovery model。
77. recovery triggers。
78. recovery idempotent。
79. startup UNKNOWN scan。
80. startup SUBMITTING scan。
81. startup CANCEL_PENDING scan。
82. startup PARTIAL scan。
83. startup SUBMITTED scan。
84. new entry waits recovery。
85. watchdog query only。
86. manual recovery no truth override。
87. recovery query bounded retry。
88. generic job no placement retry。
89. private stream supervisor。
90. one logical supervisor/account。
91. connectionGeneration。
92. stale generation safe。
93. private stream lifecycle。
94. private READY != reconciliation。
95. event types。
96. event timestamps separated。
97. inbox append-only。
98. sanitize before persistence。
99. no auth secret raw payload。
100. inbox before business apply。
101. crash after inbox recoverable。
102. crash after Fill commit idempotent。
103. inbox dedup。
104. Fill dedup final defense。
105. optional field forward-compatible。
106. critical missing field poison。
107. unknown critical event degrade。
108. poison no infinite retry。
109. disconnect blocks entry。
110. existing orders not assumed stopped。
111. reconnect requires reconciliation。
112. socket reconnect alone not READY。
113. balance event account only。
114. balance delta no Fill creation。
115. Fill source BINANCE_LIVE。
116. exchangeTradeId preserved。
117. Fill identity unique。
118. exchangeOrderId preserved。
119. clientOrderId preserved。
120. Fill immutable。
121. actual quantity。
122. actual price。
123. actual fee。
124. Fill executedAt exchange time。
125. unseen Fill from old event applied。
126. Order status monotonic。
127. no status regression。
128. cumulative Fill validation。
129. cumulative mismatch recovery。
130. no synthetic difference Fill。
131. quote quantity source tracked。
132. deterministic Fill ordering。
133. partial BUY accounting。
134. partial SELL accounting。
135. final BUY unused reservation release safe。
136. final SELL actual PnL。
137. adapter no Position repository。
138. adapter no Portfolio repository。
139. after-commit Fill event。
140. event consumer idempotent。
141. CancelExecutionRequest typed。
142. managed QSP order only。
143. no external arbitrary cancel。
144. UNKNOWN query before cancel。
145. CANCEL_PENDING before send。
146. cancel final guard。
147. cancel outcome typed。
148. accepted != cancelled。
149. cancel-fill race preserves Fill。
150. already-filled becomes FILLED。
151. partial fill persists after cancel。
152. ambiguous cancel recovery。
153. no blind cancel retry。
154. no timed MARKET auto cancel。
155. rate-limit tracker。
156. request-weight category。
157. order-count category。
158. connection-limit category。
159. recovery priority highest。
160. risk-reducing sell priority above buy。
161. no retry storm。
162. jitter identity-neutral。
163. circuit health。
164. auth failure channel AUTH_FAILED。
165. permission failure blocks。
166. backpressure degrades。
167. processing lag degrades。
168. execution channel feeds readiness。
169. CredentialProfile integration。
170. bounded SecretLease。
171. no API key DB。
172. no signature DB。
173. no secret logs。
174. no secret metrics。
175. no secret trace。
176. TESTNET/LIVE hard separation。
177. provider official contract validated。
178. contract incompatibility stops batch。
179. no provider-specific code in application。
180. signing test。
181. timestamp semantics aligned 12M。
182. no hardcoded +offset。
183. recvWindow bounded。
184. timestamp reject no auto retry。
185. M10 final Guard called。
186. LiveTradingControl called。
187. Overlay called。
188. LiveReadiness called。
189. TradeEligibility current。
190. LiveRisk current。
191. reservation current。
192. Position current。
193. symbol rules current。
194. ClockHealth current。
195. channel current。
196. kill-vs-submit race tested。
197. already-sent possibility never fabricated away。
198. PostgreSQL Order authority。
199. PostgreSQL Fill authority。
200. Redis non-authoritative。
201. submit attempt table。
202. recovery attempt table。
203. private inbox table。
204. channel history。
205. migrations additive。
206. jOOQ regenerated。
207. no generic place-order API。
208. no public buy API。
209. no public sell API。
210. read APIs。
211. recovery typed API。
212. managed cancel typed API。
213. backend auth。
214. idempotency。
215. expectedRevision where relevant。
216. no manual mark-filled。
217. no manual mark-cancelled。
218. no manual mark-failed。
219. UNKNOWN visible UI。
220. no retry-new-order button。
221. recovery evidence UI。
222. channel UI。
223. actual fee UI。
224. no secret UI。
225. metrics。
226. no high-cardinality metric IDs。
227. UNKNOWN alert。
228. private stream alert。
229. auth alert。
230. fill gap alert。
231. rate limit alert。
232. stale order alert。
233. logs redacted。
234. audit events。
235. fault before send。
236. fault after send。
237. malformed response。
238. event before response。
239. duplicate response。
240. duplicate event。
241. out-of-order event。
242. missing event。
243. stream disconnect。
244. process crash boundaries。
245. DB failure boundaries。
246. rate limit fault。
247. timestamp fault。
248. auth fault。
249. filter reject。
250. insufficient balance。
251. cancel-fill race。
252. fake transport production blocked。
253. Testnet profile explicit。
254. TESTNET credential only。
255. bounded Testnet plan。
256. small config budget。
257. Testnet BUY evidence if run。
258. Testnet actual Fill if run。
259. Testnet actual fee if run。
260. Testnet reconciliation if run。
261. Testnet SELL evidence if run。
262. Testnet realized accounting if run。
263. Testnet reconnect evidence if run。
264. Testnet restart evidence if run。
265. Testnet NOT RUN not fake PASS。
266. Testnet does not replace fault injection。
267. production mutation count during M11 acceptance zero。
268. M0-M10 regression green。
269. PostgreSQL Testcontainers。
270. WebSocket simulation。
271. architecture tests。
272. security tests。
273. Spring Modulith verify。
274. backend mvnw verify。
275. frontend verify if changed。
276. runbooks。
277. AGENTS updated。
278. PROJECT_STATUS updated。
279. WORK-QUEUE updated。
280. WORK-UNIT-LOG updated。
281. RISK-REGISTER updated。
282. KNOWN-DEVIATIONS updated。
283. QSP-15N requirements mapped。
284. NOT RUN explicit。
285. no Q0 silent defer。
286. Completion Report。
287. Codex READY_FOR_REVIEW only。
288. Codex not ACCEPTED。
289. Codex not Production Ready。
290. next recommendation M12 only。
```

---

# 339. Final Constraint

M11 的核心安全链必须始终是：

```text
approved ExecutionRequest
→ one local Order
→ one stable clientOrderId
→ persist
→ freeze exact request
→ persist SUBMITTING
→ final current safety checks
→ one placement side effect
→ conservative outcome classification
→ exchange observations
→ immutable Fill
→ economic application
```

如果结果明确：

```text
ACCEPTED
→ observe Order/Fill

REJECTED
→ compensate only because no Exchange Order exists

AMBIGUOUS
→ UNKNOWN
→ preserve economic ownership
→ query exact clientOrderId
→ reconciliation
→ resolve
```

绝不：

```text
timeout
→ assume failed
→ release capital
→ new clientOrderId
→ buy again
```

绝不：

```text
SELL timeout
→ Position OPEN
→ send another SELL
```

绝不：

```text
cancel sent
→ mark CANCELLED
```

绝不：

```text
balance changed
→ synthesize Fill
```

绝不：

```text
exchange cumulative 1.0
local Fill 0.8
→ fabricate Fill 0.2
```

绝不：

```text
submit ACK
→ invent PnL
```

绝不：

```text
private stream reconnect
→ Live READY
```

必须：

```text
reconnect
→ reconciliation
→ readiness
```

Order身份必须：

```text
ExecutionRequest
→ exactly one Order
→ exactly one stable clientOrderId
```

V1 placement policy必须：

```text
automatic placement attempt = 1
```

之后所有不确定性：

```text
recovery
```

而不是：

```text
retry placement
```

Fill必须始终：

```text
exchange trade identity
→ immutable fact
→ actual quantity
→ actual price
→ actual commission
```

所有 Position / Portfolio / PnL：

```text
derive from Fill
```

不是：

```text
request
ack
balance delta
estimated fee
```

Cancel必须：

```text
managed Order
→ persist CANCEL_PENDING
→ mutation
→ observe
```

且：

```text
Fill can race and must never be discarded
```

Private stream必须：

```text
receive
→ sanitize
→ inbox commit
→ process idempotently
```

不是：

```text
receive
→ mutate memory
→ hope process does not crash
```

Production side effect必须永远受M10控制：

```text
LiveTradingControl
+ OperationalRestriction
+ LiveReadiness
+ LiveRisk
+ ProductionSideEffectGuard
+ ClockHealth
+ CredentialHealth
+ current Order/Position/reservation facts
```

M11只是把：

```text
“mutation adapter不存在”
```

升级为：

```text
“mutation adapter存在，但 production 仍被 governance 安全封住；
Testnet 可以在独立非生产授权下验证”
```

M11结束时必须能够明确回答：

```text
这个 ExecutionRequest 有没有已经对应 Order？
clientOrderId 是什么，为什么不会变化？
Order 和 SUBMITTING 是否在网络send前已经commit？
如果进程在send后立即crash，重启为什么不会下一次相同BUY？
timeout为什么是UNKNOWN而不是FAILED？
UNKNOWN为什么不能释放资金？
为什么UNKNOWN SELL不能直接恢复OPEN再卖一次？
为什么一次not-found不能证明Exchange没有Order？
为什么confirmed not found仍然不能自动replacement submit？
private stream事件为什么不会因crash丢失？
重复事件为什么不会重复Fill？
旧事件为什么仍可能必须接受一个未见过的Fill？
Fill手续费为什么以Exchange commission为准？
为什么balance delta永远不能生成Fill？
partial SELL后cancel为什么不能把已卖数量恢复？
Kill Switch和submit并发时为什么不会伪造“绝对没发出去”？
为什么socket重连后还必须Reconciliation？
为什么Rate Limit必须优先保留Recovery预算？
为什么Testnet通过也不等于Production Go-Live？
为什么M11完成后production Guard仍然BLOCKED？
```

只有当这些问题都有：

```text
durable state
DB constraints
typed state machines
conservative classifiers
recovery evidence
fault injection
Testcontainers
private-stream simulation
controlled Testnet evidence
```

支持，QSP 才具备真实资金执行层所需要的最小工程安全闭环。
