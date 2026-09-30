# QSP-03C Kline 处理与 Closed 事件 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `market`  
> **Capability**: Kline Processing / Closed Event  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.market`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03B-Binance行情网关-v1.0.md`

---

# 1. Objective

本文件定义 Binance Gateway 输出 `MarketKline` 之后，QSP Market Application 如何处理 Kline 的完整业务流程。

核心目标：

```text
Gateway Message
→ Validate
→ Identify Kline
→ Detect State Transition
→ Persist
→ Commit
→ Publish KlineClosedEvent
```

本规格重点解决：

- OPEN Kline 可以重复更新；
- CLOSED Kline 只能形成一次正式关闭事实；
- 重复消息不能重复触发 Strategy；
- CLOSED 不能被后续 OPEN 消息覆盖；
- 事件必须在持久化成功后才对下游可见；
- WebSocket 与 REST Recovery 使用同一个 Kline 处理核心，但可以采用不同运行策略；
- Market Time 与 Processing Time 必须保持分离；
- 后续 Replay / Backtest 能够复用相同市场事实语义。

---

# 2. Scope

本规格包含：

```text
Kline ingestion use case
MarketKlineEnvelope handling
Kline identity
OPEN update semantics
CLOSED transition semantics
Idempotency
Persistence port contract
Kline processing result
Closed event creation
Transactional publication
Duplicate suppression
Out-of-order handling
Processing reason codes
Structured logging
Metrics
Unit tests
Integration test requirements
```

---

# 3. Non-Goals

本规格不完整实现：

```text
Flyway market_kline DDL
jOOQ repository details
Redis latest-kline cache
Gap detection
REST recovery orchestration
Strategy indicator calculation
Signal generation
StrategyDecision
Paper/Live order
```

数据库实现细节由 `QSP-03D` 定义。

断线补数与恢复由 `QSP-03E` 定义。

---

# 4. Processing Boundary

推荐 Application Use Case：

```text
ProcessMarketKlineUseCase
```

概念输入：

```text
MarketKlineEnvelope
├── MarketKline kline
├── MarketDataSource source
├── MarketDataChannel channel
├── Instant receivedAt
└── correlationId
```

输出：

```text
KlineProcessingResult
```

该 Use Case 是：

```text
Gateway
```

与：

```text
Persistence / Event
```

之间的业务边界。

---

# 5. No Strategy Call

Kline Processor 禁止直接：

```java
strategyService.evaluate(...)
```

正确链路：

```text
Kline Processor
→ KlineClosedEvent
→ Strategy consumer
```

Market 不知道 Strategy 是否：

```text
enabled
paper
live
shadow
backtest
```

---

# 6. Stable Business Key

每根 Kline 的自然业务键：

```text
KlineKey
├── MarketSymbol symbol
├── MarketInterval interval
└── Instant openTime
```

建议建立明确 Value Object：

```java
public record KlineKey(
    MarketSymbol symbol,
    MarketInterval interval,
    Instant openTime
) {}
```

所有：

```text
upsert
deduplication
transition detection
event idempotency
```

都围绕该 Key。

---

# 7. Processing Result

不要让 Processor 只返回：

```text
void
```

建议返回结构化结果：

```text
KlineProcessingResult
├── key
├── action
├── previousState
├── currentState
├── persisted
├── closedEventCreated
└── reasonCode
```

Action 可表达：

```text
INSERTED
UPDATED
CLOSED
IGNORED
REJECTED
```

---

# 8. Processing Reason Codes

从第一天保留机器可分析原因。

建议至少：

```text
NEW_OPEN_KLINE
OPEN_KLINE_UPDATED
NEW_CLOSED_KLINE
OPEN_TO_CLOSED
DUPLICATE_OPEN
DUPLICATE_CLOSED
STALE_OPEN_AFTER_CLOSED
OUTDATED_OPEN_UPDATE
INVALID_KLINE
PERSISTENCE_FAILED
```

Reason Code 不替代 Exception。

它用于描述正常业务处理结果。

---

# 9. New OPEN Kline

不存在相同 `KlineKey` 时收到：

```text
OPEN
```

处理：

```text
validate
→ persist OPEN
→ result = INSERTED / NEW_OPEN_KLINE
```

不得发布：

```text
KlineClosedEvent
```

---

# 10. Repeated OPEN Update

已存在：

```text
OPEN
```

又收到同 Key：

```text
OPEN
```

这是正常 Candle 更新。

如果新消息包含更新后的：

```text
high
low
close
volume
tradeCount
```

则更新当前 OPEN 记录。

不发布 Closed Event。

---

# 11. Duplicate OPEN

如果同 Key OPEN 消息的业务字段与当前状态完全相同，可：

```text
IGNORED
DUPLICATE_OPEN
```

是否执行一次无害 Upsert 可由 Persistence 实现决定。

但不能产生额外业务 Event。

---

# 12. OPEN → CLOSED

最关键状态转换：

```text
OPEN
→ CLOSED
```

处理必须：

```text
validate CLOSED data
→ persist final CLOSED state
→ record transition
→ commit
→ publish KlineClosedEvent
```

这一次 transition 是正式策略链的市场触发事实。

---

# 13. New CLOSED Without Prior OPEN

系统可能：

- 刚启动；
- WebSocket 中途连接；
- REST Recovery；
- 丢失 OPEN updates。

因此不存在同 Key 时直接收到：

```text
CLOSED
```

是合法情况。

处理：

```text
insert CLOSED
→ mark first accepted close
```

是否对 Live Strategy 发布正式事件，必须结合 Processing Policy。

---

# 14. Processing Policy

为了避免 Recovery 历史数据意外触发实时交易，输入必须有明确处理上下文。

建议：

```text
KlineProcessingPolicy
```

至少区分：

```text
LIVE
RECOVERY
IMPORT
REPLAY
```

不要在 `MarketKline` 上增加：

```text
isLive
isForTrading
```

这些不是市场事实。

---

# 15. LIVE Policy

LIVE 模式下，第一次接受最新正常 Closed Kline：

```text
mayPublishClosedEvent = true
```

前提：

- Market Application 当前允许实时正式事件；
- 数据没有处于未完成恢复状态；
- 该 Kline 符合实时推进规则。

完整 Readiness Gate 在 03E 固化。

---

# 16. RECOVERY Policy

RECOVERY 用于补齐历史缺口。

补回：

```text
12:15
12:30
12:45
```

时必须持久化事实。

但默认：

```text
do not emit them as fresh live trading opportunities
```

否则重连后可能连续触发历史 BUY/SELL。

Recovery 完成后由明确的恢复流程决定从哪根新 Candle 重新开始 Live Evaluation。

---

# 17. REPLAY Policy

REPLAY / Backtest 未来需要按历史顺序重新产生市场推进。

它可以允许：

```text
Closed Kline
→ replay event
```

但不能与生产 Live Event Bus 混为一谈。

本规格只预留 Policy，不实现 Backtest Runtime。

---

# 18. CLOSED → duplicate CLOSED

已经持久化：

```text
CLOSED
```

再次收到相同 Closed Kline：

```text
IGNORED
DUPLICATE_CLOSED
```

不能再次形成新的正式 `KlineClosedEvent`。

这是 Market 层第一道幂等保障。

---

# 19. CLOSED → OPEN

已经：

```text
CLOSED
```

随后收到同 Key：

```text
OPEN
```

必须拒绝状态降级：

```text
IGNORED
STALE_OPEN_AFTER_CLOSED
```

不得把数据库改回 OPEN。

---

# 20. CLOSED → Different CLOSED

如果同 Key 已 CLOSED，但新 CLOSED 的 OHLCV 与已保存数据不同：

不能简单当普通 duplicate。

应识别：

```text
CLOSED_DATA_CONFLICT
```

处理：

```text
do not silently overwrite
→ structured warning/error
→ mark reconciliation required
```

是否允许修订由后续 Reconciliation 规格决定。

---

# 21. Out-of-Order OPEN Updates

同一 OPEN Candle 的 WebSocket 消息可能延迟或乱序。

如果 Gateway/Envelope 能提供 Exchange Event Time 或 Update Time，应使用它判断新旧。

建议保留：

```text
sourceEventTime
```

如果当前 Binance Kline payload 提供可用 event time。

旧消息不得覆盖更新状态。

---

# 22. Monotonic OPEN Semantics

即使没有可靠 sequence，也可以对明显不合理倒退进行保护。

例如新 OPEN update：

```text
tradeCount < current.tradeCount
baseVolume < current.baseVolume
```

通常意味着旧消息。

不要盲目覆盖。

但不要基于猜测修改 Exchange 数据。

应：

```text
detect
ignore or flag
```

具体比较字段必须与 Binance Kline 语义一致。

---

# 23. High/Low Evolution

OPEN Candle 正常更新应满足：

```text
newHigh >= previousHigh
newLow <= previousLow
```

累计 volume / trade count 正常应非递减。

如果收到反向变化：

```text
possible out-of-order/inconsistent update
```

不要无条件覆盖。

---

# 24. Final CLOSED Authority

从实时 WebSocket 收到：

```text
x=true
```

的最终 Candle 是正式关闭候选。

但仍必须经过：

```text
Domain validation
Persistence
Idempotency
```

之后才能形成 QSP Closed Fact。

---

# 25. Persistence Port

本规格定义最小 Persistence Contract。

例如：

```java
interface MarketKlineRepository {

    Optional<MarketKlineRecord> findByKey(KlineKey key);

    KlineWriteResult saveOrUpdate(
        MarketKlineEnvelope envelope
    );
}
```

实际接口可优化。

重点是 Persistence 必须能够原子判断：

```text
previous state
new state
whether first close transition occurred
```

---

# 26. Atomicity

以下判断不能只依赖：

```text
read current
→ Java if
→ write
```

而完全没有数据库并发保护。

因为未来可能出现：

```text
WebSocket close
REST recovery
reconnect duplicate
```

同时处理同 Key。

数据库层必须最终保证：

```text
UNIQUE(symbol, interval, open_time)
```

并以事务/锁/条件更新/Upsert 实现原子性。

03D 给出具体 SQL/jOOQ 方案。

---

# 27. First Close Must Be Durable

`firstCloseTransition = true`

只有在数据库成功确认：

```text
OPEN → CLOSED
```

或：

```text
ABSENT → CLOSED
```

后才能成立。

不能先在内存中设置：

```text
closedSeen = true
```

再异步赌数据库一定成功。

---

# 28. Event Creation

当：

```text
first accepted CLOSED
AND policy allows event
```

创建：

```text
KlineClosedEvent
```

至少包含：

```text
eventId
symbol
interval
openTime
closeTime
occurredAt
correlationId
```

Event 不携带 Binance DTO。

---

# 29. Event ID

`eventId` 使用：

```text
UUID
```

或项目统一 ID。

但业务幂等不能只依赖随机 eventId。

Consumer 仍应能够使用：

```text
symbol + interval + openTime
```

识别同一 Closed Kline 事实。

---

# 30. Transactional Event Publication

关键原则：

```text
No durable Kline
→ No formal Closed Event
```

应使用 Spring transaction + Spring Modulith event publication / transactional event mechanism，使下游不会观察到未提交的 Kline。

目标语义：

```text
DB commit succeeds
→ event becomes deliverable
```

---

# 31. Event Failure

如果 Kline 已成功提交，但下游 Strategy Event Consumer 临时失败：

不得回滚已经成立的 Market Closed Fact。

应由可靠事件机制：

```text
retry / incomplete publication tracking
```

处理。

不要通过：

```text
delete kline
```

补偿。

---

# 32. Event Consumer Idempotency

虽然 Market 保证尽量只创建一次正式 Closed Event，但下游仍必须假设：

```text
at-least-once delivery
```

因此 Strategy 后续必须用稳定 evaluation key 幂等。

本规格不允许把“绝不会重复”作为跨模块 Contract。

---

# 33. Correlation ID

从 Gateway 到 Kline Processing 应传播：

```text
correlationId
```

如果没有上游 correlation ID，则 Market Application 创建。

同一 Kline 链路：

```text
receive
persist
closed event
strategy evaluation
```

应尽量可追踪。

---

# 34. Market Time vs Processing Time

必须明确保存/传播：

```text
openTime / closeTime
= Market Time

receivedAt / persistedAt / occurredAt
= Processing Time
```

禁止混用。

这为以后计算：

```text
market ingestion latency
decision latency
execution latency
```

提供基础。

---

# 35. Processing Latency

可以记录：

```text
receivedAt - closeTime
```

但它不是所有 OPEN message 的有效指标。

对正式 CLOSED Kline，可用于监控：

```text
closed kline ingestion delay
```

如果异常高，可能影响 Live Strategy。

---

# 36. Latest Kline Runtime State

Processor 成功处理后，可以通知后续 Cache/Projection 更新：

```text
latestOpenKline
latestClosedKline
```

但 Redis 不是本规格的 Source of Truth。

即使 Cache 更新失败：

```text
PostgreSQL Closed Fact
```

仍然成立。

Cache 修复策略后续实现。

---

# 37. No Indicator Calculation Here

Processor 禁止：

```text
calculate EMA
calculate RSI
calculate MACD
```

Closed Event 下游的 Indicator/Strategy Pipeline 再计算。

这样：

```text
Market processing
```

不会随着交易策略变化而变化。

---

# 38. No Signal Here

同理禁止：

```text
if candle green → GREEN signal
```

Candlestick 颜色与 QSP `GREEN/RED/NEUTRAL` Signal 不是同一概念。

---

# 39. Kline Color

MarketKline 可以自然推导：

```text
closePrice > openPrice
```

但不应把：

```text
GREEN Signal
```

存入 Market Domain。

如 UI 需要 Kline 涨跌颜色，可以展示层计算。

---

# 40. Event Trigger Granularity

V1 正式策略主周期：

```text
BTCUSDT / 15m
```

但 `KlineClosedEvent` 本身不应写死只允许 15m。

未来其他 interval 也可产生 Closed Event。

由 Strategy Subscription/Runtime 决定自己关心哪些：

```text
symbol + interval
```

---

# 41. Multiple Strategies

Market Closed Event 是市场事实。

未来：

```text
Strategy A
Strategy B
Shadow Challenger
```

都可能消费同一根 Kline。

Market 不为每个 Strategy 重复保存 Kline。

---

# 42. Processing Concurrency

同一个：

```text
KlineKey
```

必须串行化其最终状态效果，或者通过数据库原子写实现等价结果。

不同 KlineKey 可以并行。

不要使用一个全局 synchronized 锁阻塞所有 Market 数据。

---

# 43. Lock Scope

如果使用应用锁：

```text
lock by KlineKey
```

而不是：

```text
lock entire market module
```

但最终正确性必须由数据库约束兜底。

单 JVM Lock 不能作为未来多实例时唯一保障。

---

# 44. Failure Before Persistence

如果：

```text
mapping succeeds
domain valid
persistence fails
```

则：

```text
no KlineClosedEvent
```

返回/抛出明确 Persistence Failure。

上游可重试。

---

# 45. Failure After Persistence

如果数据库 commit 成功，但普通非可靠：

```text
cache update
metric
UI push
```

失败，不能把 Market Fact 判定为不存在。

关键业务事件必须走可靠发布机制。

辅助投影可以恢复。

---

# 46. Invalid Kline Handling

Domain Validation 失败：

```text
REJECTED
INVALID_KLINE
```

同时：

```text
structured log
invalid metric
data quality signal
```

不要存进正式 `market_kline` 表后再让 Strategy 自己判断。

如未来需要原始异常审计，可独立 quarantine。

---

# 47. Structured Log

至少包含：

```text
symbol
interval
openTime
state
source
channel
processingAction
reasonCode
correlationId
```

不要把整个 Kline JSON 每次 INFO 输出。

---

# 48. Metrics

建议：

```text
qsp.market.kline.processed
qsp.market.kline.open_updates
qsp.market.kline.closed
qsp.market.kline.duplicates
qsp.market.kline.rejected
qsp.market.kline.conflicts
qsp.market.kline.processing_duration
qsp.market.kline.closed_ingestion_delay
```

Tags 保持低基数：

```text
symbol
interval
source
result
```

不要使用：

```text
openTime
eventId
correlationId
```

作为 Metric Tag。

---

# 49. Processing Audit

后续若需要完整审计，不建议为每个 OPEN tick 永久保存处理日志。

正式重点：

```text
final CLOSED Kline
closed transition
conflict
recovery
```

OPEN 更新的高频审计可通过 Debug/Metric。

V1 BTC 15m 负载虽低，也应保持正确数据设计。

---

# 50. State Transition Table

核心状态表：

| Existing | Incoming | Result | Closed Event |
|---|---|---|---|
| NONE | OPEN | INSERT OPEN | No |
| NONE | CLOSED | INSERT CLOSED | Policy dependent |
| OPEN | OPEN newer | UPDATE OPEN | No |
| OPEN | OPEN duplicate | IGNORE | No |
| OPEN | CLOSED | UPDATE CLOSED | Policy dependent |
| CLOSED | OPEN | IGNORE | No |
| CLOSED | CLOSED same | IGNORE | No |
| CLOSED | CLOSED conflict | FLAG CONFLICT | No |

该表必须通过测试覆盖。

---

# 51. LIVE Event Eligibility

对于 `LIVE` Policy，正式 Event 还必须支持一个显式 Gate，例如：

```text
LiveClosedEventGate
```

它不负责 Trading，只判断：

```text
当前这根 Closed Kline 是否可以作为 Live Market progression 发布
```

03E 会把：

```text
MarketReadiness
Recovery State
```

接入这个 Gate。

---

# 52. Startup Safety

应用启动后从 REST 加载最近历史 Candle：

```text
persist
```

不意味着应该把所有历史 Candle 重新发布为 LIVE `KlineClosedEvent`。

Startup historical sync 应使用：

```text
RECOVERY / INITIALIZATION policy
```

---

# 53. First Live Boundary

Recovery 完成后必须建立明确：

```text
live boundary
```

例如：

```text
last reconciled closed kline = T
```

之后新到：

```text
T+15m
```

才作为新的 Live progression。

不要仅根据“消息是 WebSocket 来的”判断一定新鲜。

---

# 54. Source Does Not Equal Policy

必须区分：

```text
source/channel
```

与：

```text
processing policy
```

例如：

```text
REST + RECOVERY
WebSocket + LIVE
WebSocket + INITIALIZATION
Recorded Dataset + REPLAY
```

所以不要写：

```text
if source == REST then no event
```

而应使用明确 Policy。

---

# 55. Deterministic Processing

给定：

```text
existing persisted state
incoming MarketKlineEnvelope
processing policy
```

Kline Processor 的业务判断应尽量确定。

不要让核心 transition 随机依赖：

```text
wall clock
thread timing
network callback order
```

这有利于 Replay 和测试。

---

# 56. QspClock Usage

只有生成：

```text
processedAt
occurredAt
```

等 Processing Time 时使用 `QspClock`。

判断：

```text
same Kline
open/closed
market ordering
```

主要使用 Market/Source Time。

---

# 57. Repository Result Contract

建议 Repository Write 返回：

```text
KlineWriteResult
├── key
├── previousState
├── currentState
├── inserted
├── changed
├── firstCloseTransition
└── conflict
```

这样 Application 不需要猜数据库最终发生了什么。

---

# 58. No Repository Leakage

Repository 不能返回：

```text
MarketKlineRecord generated by jOOQ
```

给 Application。

使用 QSP 自己的：

```text
Domain / Persistence Result
```

jOOQ 类型留在 `internal.persistence`。

---

# 59. Event Payload Retrieval

Closed Event 不需要携带全部 Kline。

Strategy 收到 Event 后，可以：

```text
Market Public API
→ build MarketSnapshot
```

这样事件保持小且稳定。

如果性能证明需要携带 Snapshot ID，再后续优化。

V1 不做提前优化。

---

# 60. Test Strategy

本规格的核心价值在于状态转换，因此测试必须以：

```text
Given existing state
When incoming kline
Then persistence result/event
```

为中心。

不要只测试 Getter。

---

# 61. Unit Test Cases

至少覆盖：

```text
NONE + OPEN
NONE + CLOSED
OPEN + newer OPEN
OPEN + duplicate OPEN
OPEN + CLOSED
CLOSED + OPEN
CLOSED + same CLOSED
CLOSED + conflicting CLOSED
invalid kline
persistence failure
LIVE policy event
RECOVERY policy no live event
```

---

# 62. Event Publication Integration Test

使用：

```text
Spring + PostgreSQL Testcontainer
```

验证：

```text
transaction rollback
→ no committed closed event effect
```

以及：

```text
commit succeeds
→ event publication registered/delivered
```

具体 Spring Modulith API 以项目版本为准。

---

# 63. Concurrency Integration Test

至少设计一个测试：

```text
two concurrent CLOSED messages
same KlineKey
```

最终：

```text
one persisted Kline
one firstCloseTransition
no duplicate formal close effect
```

具体数据库原子实现将在 03D 完成后落地。

如果本规格阶段 Repository 仍是 Port，可在 03D 补齐该 Integration Test。

---

# 64. Recovery Policy Test

验证：

```text
historical CLOSED Kline
+ RECOVERY
→ persisted
→ no LIVE KlineClosedEvent
```

这是避免重连后误交易的重要测试。

---

# 65. Reason Code Test

每个主要状态分支必须返回稳定 Reason Code。

后续 AI/Research 可以统计：

```text
duplicate rate
conflict rate
recovery behavior
```

不要让调用方解析日志字符串。

---

# 66. Implementation Tasks

## Task 1 — Reuse Existing Domain

读取 03A/03B，禁止重复定义：

```text
MarketKline
MarketSymbol
MarketInterval
```

## Task 2 — Define KlineKey

建立稳定自然业务键。

## Task 3 — Define Processing Envelope/Policy

复用已有 Envelope；没有则建立最小模型。

建立：

```text
LIVE
RECOVERY
IMPORT
REPLAY
```

语义。

## Task 4 — Define Processing Result

建立：

```text
Action
ReasonCode
KlineProcessingResult
```

## Task 5 — Define Persistence Port

满足：

```text
lookup/write/transition result
```

但不在此文件强行确定 jOOQ SQL。

## Task 6 — Implement Processor

完成状态转换表。

## Task 7 — Implement Closed Event Creation

只在：

```text
durable first close + policy allows
```

时创建。

## Task 8 — Integrate Transactional Publication

使用 Spring / Spring Modulith 支持可靠事务事件。

## Task 9 — Add Observability

加入必要 Metric / Structured Log。

## Task 10 — Add Tests

覆盖全部状态表和 Recovery Safety。

---

# 67. Acceptance Criteria

完成后必须满足：

1. Kline Processing 有独立 Application Use Case。
2. 使用 `(symbol, interval, openTime)` 作为自然业务键。
3. NONE + OPEN 可以插入。
4. OPEN + OPEN 可以更新。
5. 重复 OPEN 不产生 Event。
6. OPEN + CLOSED 正确推进状态。
7. NONE + CLOSED 是合法输入。
8. CLOSED + OPEN 不允许降级。
9. 重复 CLOSED 不重复形成正式关闭事实。
10. 冲突 CLOSED 不被静默覆盖。
11. Processor 不直接调用 Strategy。
12. Processor 不计算 Indicator。
13. Processor 不计算 Signal。
14. Persistence 成功前不发布正式 Closed Event。
15. Transaction rollback 不留下正式 Event 效果。
16. `KlineClosedEvent` 不包含 Binance DTO。
17. LIVE / RECOVERY 处理上下文明确分离。
18. Recovery 历史 Candle 默认不作为新 Live 交易机会发布。
19. Source 与 Processing Policy 不混淆。
20. Market Time 与 Processing Time 分离。
21. QspClock 只用于 Processing Time。
22. Processing Result 有结构化 Reason Code。
23. Duplicate / Conflict 有 Metric。
24. Repository Contract 不泄漏 jOOQ 类型。
25. 关键状态转换均有 Unit Test。
26. Recovery Safety 有 Test。
27. Event Publication 有 Integration Test 或明确由 03D 补齐的测试挂钩。
28. Spring Modulith Architecture Test 继续通过。
29. `mvn test` / `mvn verify` 通过。

---

# 68. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Kline processing:
- ...

Policies:
- ...

Reason codes:
- ...

Events:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-03D:
- concrete jOOQ atomic upsert
- DB concurrency verification if not yet possible

Deferred to QSP-03E:
- gap detection
- recovery orchestration
- live readiness restoration

TODO:
- ...

Blockers:
- ...
```

---

# 69. Final Constraint

QSP 必须把：

```text
“收到一条 Binance 消息”
```

与：

```text
“QSP 已经确认一根新的正式 Closed Kline”
```

视为完全不同的事情。

只有经过：

```text
Normalize
→ Validate
→ Idempotency
→ Durable Persistence
→ First Close Transition
→ Policy Gate
```

之后，才能产生：

```text
KlineClosedEvent
```

这条规则是后续 Strategy、Paper Trading、Live Trading、Replay 和 Backtest 能保持一致性的基础。
