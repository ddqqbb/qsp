# QSP-03B Binance 行情网关 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `market`  
> **Capability**: Binance Market Gateway  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.market`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`

---

# 1. Objective

本文件定义 QSP V1 的 Binance Spot 行情网关。

目标是将 Binance 外部行情协议隔离在：

```text
market.internal.binance
```

并转换成 QSP 已定义的稳定 Market Domain。

V1 首要数据链：

```text
Binance Spot
    ↓
WebSocket Kline Stream
    ↓
Binance DTO
    ↓
Normalization / Validation
    ↓
MarketKline
    ↓
Market Application
```

REST 作为：

```text
Initialization
Historical Query
Gap Recovery
Reconciliation
```

的补充通道。

本规格完成后，系统应具备一个可测试、可重连、可观测、不会把 Binance DTO 泄漏到 Domain 的 Market Gateway 基础能力。

---

# 2. Scope

本规格覆盖：

```text
Binance Spot market-data boundary
WebSocket Kline subscription
REST Kline query client
Configuration
DTO mapping
Timestamp conversion
Decimal conversion
Connection lifecycle
Heartbeat/liveness handling where protocol requires
Reconnect policy
Rate-limit awareness
Error classification
Gateway interfaces
Recorded fixtures
Mock integration tests
Observability
Secret-free public market access
```

---

# 3. Non-Goals

本规格不负责：

```text
MarketKline PostgreSQL persistence
Kline closed-event publication
Gap detection algorithm
Gap-fill orchestration
Market readiness full state machine
Indicator calculation
Signal calculation
Strategy Runtime
Binance account API
Binance order API
Binance private user stream
API-key trading authentication
```

后续规格负责这些能力。

---

# 4. V1 Market Source

第一阶段：

```text
Exchange: Binance
Product: Spot
Symbol: BTCUSDT
Interval: 15m
```

但 Gateway API 不得硬编码只能处理：

```text
BTCUSDT / 15m
```

这些值必须来自配置或调用参数。

---

# 5. Architecture Boundary

推荐结构：

```text
com.qsp.market.internal.binance/
├── config/
├── websocket/
├── rest/
├── dto/
├── mapper/
└── error/
```

概念数据流：

```text
Binance Network
      ↓
Binance Transport Client
      ↓
Binance DTO
      ↓
BinanceMarketMapper
      ↓
QSP MarketKline
      ↓
Market Application Port
```

禁止：

```text
Binance DTO
→ strategy
```

或：

```text
Binance WebSocket Client
→ trading
```

---

# 6. Gateway Port

Market Application 应依赖 QSP 自己定义的 Port，而不是具体 Binance Client。

建议概念：

```java
public interface MarketStreamGateway {

    void subscribe(
        MarketSymbol symbol,
        MarketInterval interval,
        MarketStreamListener listener
    );

    void unsubscribe(
        MarketSymbol symbol,
        MarketInterval interval
    );
}
```

以及历史查询：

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

实际签名可根据项目技术选择优化，但不得暴露 Binance DTO。

---

# 7. Port Ownership

Gateway Port 属于：

```text
market
```

而不是：

```text
common
```

原因：

它表达的是 Market 模块需要的外部能力。

Binance 实现：

```text
market.internal.binance
```

---

# 8. Binance Public Market Data

V1 行情读取应优先使用 Binance Public Market Data。

普通：

```text
Kline WebSocket
Public REST Kline
```

不应要求 API Secret。

禁止为了获取公开 Kline 而要求用户配置交易 API Secret。

这样可以降低：

```text
credential exposure
accidental trading permission
local development complexity
```

---

# 9. Endpoint Configuration

Binance endpoint 必须配置化。

例如概念配置：

```yaml
qsp:
  market:
    binance:
      websocket-base-url: ...
      rest-base-url: ...
      reconnect:
        initial-delay: ...
        max-delay: ...
      request-timeout: ...
```

不要在业务代码散布 endpoint string。

---

# 10. No Hardcoded Environment Assumption

不要假设：

```text
production endpoint
```

永远是唯一环境。

未来可能存在：

```text
test endpoint
proxy
recorded fixture
local mock server
```

因此 Transport Endpoint 必须可替换。

---

# 11. Binance Symbol Mapping

Gateway 负责：

```text
QSP MarketSymbol
↔ Binance symbol
```

V1：

```text
BTCUSDT ↔ BTCUSDT
```

但转换必须集中在 Mapper / Symbol Translator。

不要在多处：

```java
symbol.value().toLowerCase()
```

拼 WebSocket topic。

---

# 12. Binance Interval Mapping

同样集中处理：

```text
QSP MarketInterval
↔ Binance interval token
```

例如：

```text
FIFTEEN_MINUTES ↔ 15m
```

不支持的 Interval 必须明确失败。

不得静默 fallback 到 15m。

---

# 13. WebSocket as Primary Realtime Channel

实时行情：

```text
WebSocket
```

为主。

REST 不应被用作：

```text
every few seconds poll latest kline
```

替代正常 WebSocket。

原因：

- 延迟；
- rate limit；
- 无意义请求；
- 更难识别实时连接状态。

---

# 14. Kline Stream Subscription

V1 订阅：

```text
BTCUSDT 15m Kline
```

Gateway 应接收：

```text
open kline updates
closed kline update
```

并统一映射为：

```text
MarketKline(state = OPEN/CLOSED)
```

正式策略是否处理，由后续 Application 决定。

---

# 15. Closed Flag

Binance Kline WebSocket 中的 Candle closed flag 必须正确解析。

语义：

```text
x = true
→ CLOSED
```

否则：

```text
OPEN
```

不要通过本地时间：

```text
now >= closeTime
```

猜测 Candle 是否正式 Closed。

Exchange closed flag 是实时流中的主要确认依据。

---

# 16. WebSocket DTO

Binance WebSocket payload 必须先进入专用 DTO。

例如：

```text
BinanceKlineStreamEvent
BinanceKlinePayload
```

DTO 字段可以贴近 Binance 协议。

但 DTO 只能存在于：

```text
market.internal.binance.dto
```

不得成为 QSP Public API。

---

# 17. REST DTO

REST Kline 返回格式可能与 WebSocket 不同。

必须分别解析：

```text
BinanceRestKline
```

然后映射到同一个：

```text
MarketKline
```

不要强迫 WebSocket DTO 和 REST DTO 互相伪装。

---

# 18. Canonical Normalization

无论来源：

```text
WebSocket
REST
```

最终都必须产生相同语义：

```text
MarketKline
```

对于同一 Candle，核心字段应该可比较：

```text
symbol
interval
openTime
closeTime
OHLC
volume
tradeCount
taker buy volume
state
```

---

# 19. Numeric Parsing

Binance 数字字段通常以字符串表示。

必须使用：

```java
new BigDecimal(value)
```

或等价安全方式。

禁止：

```java
Double.parseDouble(...)
→ BigDecimal
```

因为会先损失精度。

---

# 20. Timestamp Parsing

Binance epoch timestamp 必须明确单位。

例如：

```text
milliseconds
```

转换为：

```java
Instant.ofEpochMilli(...)
```

禁止根据数值长度“猜”。

DTO Mapper 应集中完成时间转换。

---

# 21. Mapper Responsibility

`BinanceMarketMapper` 负责：

```text
symbol mapping
interval mapping
decimal parsing
timestamp parsing
state mapping
field normalization
```

不负责：

```text
database save
event publication
strategy trigger
reconnect
```

保持 Mapper 可纯测试。

---

# 22. Invalid Payload

如果 Binance payload：

```text
missing required field
invalid decimal
invalid timestamp
invalid OHLC relationship
```

不得制造半有效 MarketKline。

处理流程：

```text
parse failure
→ classified error
→ structured log/metric
→ reject message
```

如错误影响数据连续性，后续 Market Quality / Recovery 应收到相应信号。

---

# 23. Unknown Fields

Binance 增加当前 QSP 不关心的新 JSON 字段时，DTO 解析应尽量保持兼容。

原则：

```text
ignore unknown fields
validate required known fields
```

不要因为无关新增字段导致整个行情流崩溃。

---

# 24. WebSocket Connection Lifecycle

至少表达：

```text
DISCONNECTED
CONNECTING
CONNECTED
RECONNECTING
FAILED
```

Gateway 应向 Market Application 提供连接状态变化。

但 Gateway 不直接决定：

```text
MarketReadiness
```

完整 Readiness 还依赖数据质量与 Recovery。

---

# 25. Connection Listener

可以设计：

```text
MarketConnectionListener
```

接收：

```text
connected
disconnected
reconnecting
failed
message received
```

具体 API 不要求照抄，但必须避免 Market Application 反向读取 Binance Client 内部字段。

---

# 26. Reconnect Requirement

WebSocket 非正常断开必须自动尝试重连。

推荐：

```text
exponential backoff
+
upper bound
+
small jitter
```

例如概念：

```text
1s
2s
4s
8s
...
max 30s
```

具体值配置化。

---

# 27. Reconnect Must Not Duplicate Subscription

重连后必须恢复所需 subscription。

但不能导致：

```text
one logical subscription
→ multiple active physical subscriptions
```

需要维护清晰 subscription registry / lifecycle。

---

# 28. Reconnect and Recovery

WebSocket 重连成功：

```text
CONNECTED
```

不等于：

```text
all missing market data recovered
```

因此重连后应通知 Market Application：

```text
connection restored
```

后续 03E 执行：

```text
gap check
REST recovery
reconciliation
readiness restore
```

Gateway 本身不要擅自触发 Strategy。

---

# 29. Retry Classification

以下类型通常可以重试：

```text
temporary network failure
connection reset
HTTP 5xx
HTTP 429 according to backoff policy
timeout
```

以下通常不能无限重试：

```text
invalid request
unsupported interval
malformed configuration
permanent protocol mismatch
```

必须分类。

---

# 30. No Tight Retry Loop

禁止：

```java
while (true) {
    reconnect();
}
```

无延迟重试。

这会造成：

```text
CPU loop
log flood
provider pressure
possible rate-limit escalation
```

---

# 31. Rate Limit Awareness

REST Client 必须尊重 Binance 当前响应中的 rate-limit / throttling 语义。

实现至少需要：

- 对 429 明确识别；
- 不立即高速重试；
- 支持 Retry-After 或 Binance 明确的等待信息（如提供）；
- 记录 throttling metric；
- Recovery 请求必须受控。

不要在 Gateway 内实现一个复杂通用 Rate Limit Framework。

V1 做到 Binance REST 安全调用即可。

---

# 32. HTTP Timeout

REST 必须配置：

```text
connect timeout
request/read timeout
```

禁止无界等待。

Timeout 发生后应产生明确：

```text
temporary infrastructure error
```

供 Recovery 决策。

---

# 33. REST History Query

REST Gateway 必须支持明确窗口：

```text
symbol
interval
fromInclusive
toExclusive
limit
```

并将 Binance 的时间边界语义映射为 QSP 统一：

```text
[fromInclusive, toExclusive)
```

---

# 34. REST Pagination

如果请求窗口超过单次 Binance limit，是否分页由调用方或 Gateway 明确负责。

建议 Gateway 提供：

```text
single bounded request
```

而 Market Recovery Application 负责多页编排。

原因：

Application 更清楚：

```text
gap window
maximum recovery size
cancellation
readiness
```

不要让 REST Client 悄悄无限拉取。

---

# 35. REST Closed State

历史 REST 返回的已经完成 Candle 应映射：

```text
CLOSED
```

对于当前仍未完成 Candle，必须谨慎处理。

Recovery 默认应优先查询：

```text
fully closed historical klines
```

不要把 REST 当前临时 Candle 错当正式 Closed。

---

# 36. Clock Usage

Gateway 网络行为需要：

```text
QspClock
```

记录：

```text
receivedAt
connectionChangedAt
requestStartedAt
```

但 MarketKline：

```text
openTime
closeTime
```

必须来自 Exchange 数据。

不得用 QspClock 覆盖 Exchange Market Time。

---

# 37. ReceivedAt

建议在 Gateway Envelope 中保留：

```text
receivedAt
```

例如：

```text
MarketKlineMessage
├── kline
├── receivedAt
└── source
```

但不要为了 receivedAt 修改 MarketKline 的核心 Market Time。

是否最终持久化该字段由 03D 决定。

---

# 38. Source Metadata

Gateway 输出可以携带：

```text
source = BINANCE
channel = WEBSOCKET / REST
```

这些属于接入上下文。

不要把：

```text
websocket connection object
HTTP response
```

传到 Domain/Application。

---

# 39. WebSocket Message Ordering

Gateway 不应假设网络消息绝对按业务时间顺序到达。

Market Application 后续必须依据：

```text
symbol
interval
openTime
state
```

进行幂等和状态判断。

Gateway 可以保持接收顺序，但不能把它当业务正确性的唯一保障。

---

# 40. Duplicate Messages

Gateway 必须允许收到重复消息。

不要在 Transport 层依赖复杂内存 Set 永久去重。

最终幂等应由：

```text
Market Persistence / Application
```

基于稳定 Kline Key 保证。

Gateway 可以做轻量噪音抑制，但不能成为唯一去重层。

---

# 41. Threading

WebSocket callback 不应执行耗时：

```text
database operations
strategy evaluation
backtest
AI calls
```

Gateway 应快速：

```text
parse
normalize
hand off
```

避免阻塞网络 event loop。

具体异步机制以当前 Spring / Client 技术栈为准。

不要无控制创建线程。

---

# 42. Backpressure

V1 只有：

```text
BTCUSDT / 15m
```

负载很低，不需要提前引入 Kafka / Reactor 流平台。

但 callback 必须避免：

```text
slow consumer blocks WebSocket indefinitely
```

可使用有界 executor / application handoff。

如果队列满，应：

```text
metric
error
quality degradation
```

而不是静默丢失 Closed Kline。

---

# 43. Client Library Selection

优先选择与 Java 25 / Spring Boot 4 兼容、维护状态良好的 HTTP/WebSocket 实现。

如果使用 Binance 官方 SDK：

- 必须封装在 `internal.binance`；
- 不允许 SDK 类型进入 Domain/API；
- 必须确认其 Spot Market Data 能力和版本兼容性。

如果使用 JDK / Spring HTTP/WebSocket Client：

- 保持实现简单；
- 不重复造完整 SDK。

Codex 应优先检查项目现有依赖，不擅自加入多个 Binance Client Library。

---

# 44. JSON Parsing

统一使用项目已有 Jackson 配置。

Binance DTO 可使用专用字段映射。

禁止：

```text
manual substring parsing JSON
```

也不要把整个 payload 先转成：

```text
Map<String,Object>
```

再在业务代码中散乱取值。

---

# 45. Transport Logging

允许记录：

```text
connection state
subscription
reconnect attempt
REST request summary
parse error
rate-limit event
```

不要默认 INFO 打印每一个 OPEN Kline update 的完整 JSON。

可以在 TRACE/DEBUG 下有限输出。

---

# 46. Payload Logging Safety

Public market payload 不含交易 secret，但仍不建议长期全量打印。

原因：

```text
log volume
performance
noise
storage
```

错误排查需要 raw payload 时：

- 限制长度；
- 使用 DEBUG；
- 不扩展到未来 private API 的敏感数据。

---

# 47. Metrics

至少预留/实现：

```text
qsp.market.binance.websocket.connections
qsp.market.binance.websocket.reconnects
qsp.market.binance.messages.received
qsp.market.binance.messages.invalid
qsp.market.binance.rest.requests
qsp.market.binance.rest.failures
qsp.market.binance.rate_limited
```

具体 Micrometer meter 类型按语义选择：

```text
Counter
Gauge
Timer
```

不要把 symbol 之外的高基数字段作为 tag。

禁止 tag：

```text
raw error message
request id
timestamp
```

---

# 48. Connection Health

Gateway 可提供技术状态：

```text
lastConnectedAt
lastDisconnectedAt
lastMessageReceivedAt
reconnectAttempt
```

这些数据供 Market Status 使用。

但：

```text
lastMessageReceivedAt recent
```

仍不能单独证明 Kline 数据无 Gap。

---

# 49. Configuration Validation

启动时验证：

```text
base URL nonblank
timeouts > 0
reconnect delay valid
configured symbols valid
configured intervals supported
```

非法配置应：

```text
fail fast
```

而不是应用启动后第一次连接才发现。

---

# 50. Feature Enablement

建议配置：

```text
qsp.market.binance.enabled=true/false
```

Test 环境可以：

```text
false
```

避免普通：

```text
mvn test
```

自动连接真实 Binance。

---

# 51. Test Environment Isolation

普通 Unit / Integration Test 禁止访问真实 Binance 网络。

测试必须使用：

```text
Recorded Fixture
Mock WebSocket Server
Mock HTTP Server
```

只有显式的手工/外部 smoke test 才可访问真实 Public Market API。

---

# 52. Recorded Fixtures

在测试资源中保存少量稳定 Binance payload，例如：

```text
open-kline.json
closed-kline.json
malformed-kline.json
```

Fixtures 只保存测试需要的最小真实结构。

测试重点：

```text
DTO parsing
mapping
closed flag
decimal precision
timestamps
```

---

# 53. Mapper Unit Tests

至少覆盖：

```text
WebSocket OPEN → MarketKline OPEN
WebSocket x=true → MarketKline CLOSED
REST historical → MarketKline
BigDecimal precision preserved
epoch millis → Instant
symbol mapped
interval mapped
taker buy fields mapped
invalid decimal rejected
invalid domain kline rejected
```

Mapper Test 不启动 Spring。

---

# 54. WebSocket Integration Test

使用本地 Mock Server 验证：

```text
connect
subscribe
receive message
map message
notify listener
disconnect
reconnect
resubscribe
```

不得依赖互联网。

---

# 55. REST Integration Test

使用 Mock HTTP Server 验证：

```text
correct query parameters
successful response mapping
timeout handling
HTTP 4xx
HTTP 5xx
HTTP 429
malformed response
```

---

# 56. Reconnect Test

必须验证：

```text
unexpected disconnect
→ RECONNECTING
→ reconnect
→ subscription restored
```

并验证不会：

```text
duplicate logical subscription
```

---

# 57. Retry Test

使用：

```text
FixedQspClock / controllable scheduler
```

或可测试的 backoff abstraction。

不要让 Unit Test 真实 sleep 30 秒。

Backoff 逻辑必须可快速测试。

---

# 58. Error Model

建议 Binance Gateway 自己定义明确错误分类，例如：

```text
BinanceTransportException
BinanceRateLimitException
BinanceProtocolException
BinanceMappingException
```

这些属于：

```text
market.internal.binance.error
```

不要让 Binance-specific exception 直接成为 Public API。

Application 接收时应映射为 QSP 基础设施错误语义。

---

# 59. Fatal vs Recoverable

必须明确：

```text
Recoverable:
network timeout
temporary disconnect
5xx
rate limit

Potentially fatal/config:
unsupported interval
invalid endpoint
protocol contract incompatible
persistent malformed response
```

FAILED 状态应保留明确 reason。

---

# 60. No Trading Credentials

本规格不得新增：

```text
BINANCE_API_KEY
BINANCE_API_SECRET
```

作为 Public Market Kline 必需配置。

后续 Account/Trading 模块需要时单独设计 Credential Boundary。

---

# 61. Proxy Support

如果项目部署环境需要 HTTP proxy，可由底层 Client Configuration 支持。

但 V1 不需要建立复杂 Proxy Management UI。

不要把特定开发者机器 proxy 硬编码到 Repository。

---

# 62. TLS

Production Binance endpoint 必须使用：

```text
HTTPS
WSS
```

禁止为了方便关闭 TLS certificate verification。

Mock Test 可以使用本地测试协议。

---

# 63. Graceful Shutdown

应用关闭时：

```text
unsubscribe / close websocket
stop reconnect attempts
release HTTP client resources
```

不能在 Spring Context 关闭后继续后台重连。

---

# 64. Multiple Symbols Future

虽然 V1 只订阅 BTCUSDT，设计应允许：

```text
BTCUSDT
ETHUSDT
...
```

但不要求现在实现复杂 multiplex optimization。

可以从：

```text
one or manageable subscription abstraction
```

开始。

不要为了未来数百 symbol 提前构建分布式行情总线。

---

# 65. Multiple Intervals Future

同样允许：

```text
BTCUSDT 5m
BTCUSDT 15m
BTCUSDT 1h
```

subscription identity 必须至少包含：

```text
symbol + interval
```

---

# 66. Subscription Identity

建议 Value：

```text
MarketSubscription
├── symbol
└── interval
```

用于：

```text
registry
connection restoration
logging
metrics
```

避免使用字符串：

```text
"btcusdt@kline_15m"
```

作为 QSP 内部唯一模型。

Binance topic string 只存在于 Adapter。

---

# 67. Subscription State

可以表达：

```text
REQUESTED
ACTIVE
RECONNECTING
STOPPED
FAILED
```

如果当前实现无需单独 Domain 类型，可在 Adapter 内管理。

不要把 Binance subscription state 暴露成 Market Domain 的 Kline state。

---

# 68. Message Handoff Contract

建议 Gateway 向 Application 输出：

```text
MarketKlineEnvelope
```

概念字段：

```text
MarketKline kline
MarketDataSource source
MarketDataChannel channel
Instant receivedAt
```

如果 03A 已有对应类型则复用。

不要创建多个含义几乎相同的 Envelope。

---

# 69. Source Enum

如需要：

```text
BINANCE
```

是 QSP source。

Channel：

```text
WEBSOCKET
REST
```

Source 与 Channel 不要混成：

```text
BINANCE_WEBSOCKET
BINANCE_REST
```

除非项目现有模型已经这样设计且理由充分。

---

# 70. Live vs Recovery Context

REST 历史 Kline 被返回并不意味着应该直接触发：

```text
KlineClosedEvent → Live Strategy
```

Gateway 只返回 Market Data。

是否：

```text
persist
recover
replay
evaluate
```

由 Market Application Use Case 决定。

这是非常重要的边界。

---

# 71. Security Boundary for Future

未来 Binance Account / Trading API 必须使用不同 Adapter 和配置权限。

推荐：

```text
market.internal.binance
account.internal.binance
trading.internal.binance
```

可以共享极少量纯 Transport 基础能力。

禁止形成一个：

```text
BinanceEverythingClient
```

同时掌握：

```text
public market
account
orders
withdrawal
```

等权限。

---

# 72. Implementation Tasks

Codex 按以下顺序执行。

## Task 1 — Inspect Market Domain

读取 `QSP-03A` 并复用：

```text
MarketSymbol
MarketInterval
MarketKline
KlineState
```

不得创建重复模型。

## Task 2 — Define Gateway Ports

建立：

```text
stream gateway
history gateway
connection notification
```

最小 Contract。

## Task 3 — Add Binance Configuration

建立：

```text
@ConfigurationProperties
```

和 validation。

## Task 4 — Implement Binance Mapping

实现：

```text
WebSocket DTO
REST DTO
symbol mapping
interval mapping
MarketKline mapping
```

## Task 5 — Implement WebSocket Client

支持：

```text
connect
subscribe
receive
disconnect
reconnect
resubscribe
graceful shutdown
```

## Task 6 — Implement REST Client

支持 bounded historical Kline query。

## Task 7 — Implement Error Classification

区分：

```text
temporary
rate limit
protocol/config
```

## Task 8 — Add Observability

加入必要 log / metric。

## Task 9 — Add Fixtures

加入：

```text
open
closed
malformed
REST history
```

测试数据。

## Task 10 — Add Tests

完成 Mapper / WebSocket / REST / Reconnect 测试。

## Task 11 — Verify Architecture

确认 Binance 类型没有泄漏到：

```text
market.api
market.domain
strategy
trading
```

---

# 73. Test Requirements

至少：

```text
BinanceMarketMapperTest
BinanceIntervalMapperTest
BinanceWebSocketClientTest
BinanceRestMarketClientTest
BinanceReconnectTest
BinanceConfigurationTest
```

测试名称可按项目约定调整。

必须验证：

```text
no real network dependency
```

---

# 74. Acceptance Criteria

完成本规格后必须满足：

1. Binance 实现位于 `market.internal.binance`。
2. Market Domain 不依赖 Binance DTO。
3. Strategy / Trading 不依赖 Binance Market Client。
4. BTCUSDT / 15m 可以建立 Kline subscription。
5. Symbol mapping 集中管理。
6. Interval mapping 集中管理。
7. WebSocket OPEN Kline 正确映射为 OPEN。
8. Binance closed flag 正确映射为 CLOSED。
9. 不通过本地时间猜测正式 Closed。
10. 价格/数量解析直接使用 BigDecimal。
11. 不经过 double。
12. Binance epoch timestamp 正确映射 Instant。
13. Taker Buy volume 正确保留。
14. REST Kline 能映射为同一 MarketKline Domain。
15. REST 查询有明确时间窗口和 limit。
16. REST 不进行无界历史拉取。
17. WebSocket 断线可自动重连。
18. 重连采用受控 backoff。
19. 重连后恢复 subscription。
20. 不产生重复逻辑 subscription。
21. 重连成功不会自动声称 Market READY。
22. Gateway 不直接触发 Strategy。
23. Gateway 不直接写 Trading。
24. Gateway 不直接计算 Indicator。
25. HTTP timeout 已配置。
26. HTTP 429 有明确处理。
27. 不高速无限重试。
28. 配置非法时 fail fast。
29. Public Market Data 不要求 Binance API Secret。
30. 普通自动测试不访问真实 Binance。
31. WebSocket Mock Integration Test 通过。
32. REST Mock Integration Test 通过。
33. Reconnect Test 通过。
34. Mapper precision Test 通过。
35. 应用关闭可以停止连接和重连。
36. Actuator/Micrometer 可观察关键 Gateway 状态。
37. Spring Modulith Architecture Test 继续通过。
38. `mvn test` / `mvn verify` 通过。

---

# 75. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Gateway ports:
- ...

Binance adapters:
- ...

Configuration:
- ...

Metrics:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred:
- persistence → QSP-03D
- recovery orchestration → QSP-03E

TODO:
- ...

Blockers:
- ...
```

不得把尚未实现的 Persistence / Recovery 描述为已完成。

---

# 76. Final Constraint

Binance Gateway 的职责只有：

> 可靠地读取 Binance 行情协议，并转换为 QSP 的标准 Market 数据。

它不是：

```text
Strategy Engine
Trading Engine
Recovery Coordinator
Persistence Layer
```

必须保持：

```text
Binance
   ↓
Adapter
   ↓
QSP Market Domain
```

而不是让：

```text
Binance protocol
```

扩散到整个系统。

这样未来即使：

```text
更换交易所
增加 Replay 数据源
修改策略
修改 Indicator
```

QSP 的 Strategy Runtime 和核心领域仍然保持稳定。
