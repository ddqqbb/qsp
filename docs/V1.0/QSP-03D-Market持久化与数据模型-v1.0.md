# QSP-03D Market 持久化与数据模型 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `market`  
> **Capability**: Market Persistence / Data Model  
> **Backend**: `unx`  
> **Database**: PostgreSQL 18.x  
> **Persistence**: jOOQ + Flyway  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03B-Binance行情网关-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`

---

# 1. Objective

本文件定义 QSP Market 模块的 PostgreSQL 数据模型、Flyway Migration、jOOQ Persistence Adapter、Kline 原子 Upsert、Closed 状态不可逆、并发幂等以及 Market Query 的实现要求。

核心目标：

```text
MarketKline Domain
      ↓
MarketKlineRepository Port
      ↓
jOOQ Persistence Adapter
      ↓
PostgreSQL
```

数据库必须成为 Market 历史事实的 Source of Truth。

本规格特别保证：

```text
(symbol, interval, open_time)
```

唯一标识一根 Kline，并且即使出现：

```text
duplicate WebSocket messages
REST recovery
reconnect replay
concurrent processing
```

也不会产生重复 Kline 或重复的首次 Closed 状态转换。

---

# 2. Scope

本规格包含：

```text
market_kline schema
Flyway migration
UUID primary key
natural unique key
NUMERIC precision
TIMESTAMPTZ
OPEN/CLOSED persistence
source metadata
processing timestamps
jOOQ mapping
atomic upsert
first-close transition detection
closed conflict handling
query indexes
bounded historical queries
integration tests
concurrency tests
```

---

# 3. Non-Goals

本规格不实现：

```text
Binance transport
Gap detection
Recovery orchestration
Indicator tables
Signal tables
Strategy tables
Order/Fill tables
Redis cache implementation
Long-term data warehouse
Kline compression/archive
TimescaleDB
ClickHouse
```

V1 使用普通 PostgreSQL。

不要因为未来行情数据可能增长，就提前增加专用时序数据库。

---

# 4. Source of Truth

正式 Market 历史：

```text
PostgreSQL
```

Redis 可以在后续保存：

```text
latest open kline
latest closed kline
market runtime status
```

但 Redis 丢失后必须可以恢复。

因此：

```text
Redis != historical source of truth
```

---

# 5. Table Ownership

Market 模块拥有：

```text
market_kline
```

其他模块不得直接：

```text
UPDATE market_kline
DELETE market_kline
```

Strategy / Backtest / Research 读取行情时，应通过：

```text
Market Public API
```

或后续显式设计的研究读取接口。

---

# 6. Table Name

V1 使用：

```text
market_kline
```

不要命名：

```text
binance_kline
btc_kline
strategy_kline
```

因为数据库模型表达的是 QSP 标准化 Market Fact，而不是 Binance DTO。

---

# 7. Recommended Schema

建议字段：

```text
id
symbol
interval
open_time
close_time

open_price
high_price
low_price
close_price

base_volume
quote_volume
trade_count
taker_buy_base_volume
taker_buy_quote_volume

state
source

source_event_time
first_received_at
last_received_at
closed_at
created_at
updated_at
```

如果 03A/03C 实际实现已经有更明确字段命名，应保持一致，不要制造重复语义。

---

# 8. Primary Key

使用：

```text
id UUID PRIMARY KEY
```

ID 是 QSP 内部实体标识。

但它不是 Kline 去重依据。

真正自然唯一键：

```text
(symbol, interval, open_time)
```

---

# 9. Natural Unique Constraint

必须建立：

```sql
UNIQUE (symbol, interval, open_time)
```

这是硬性约束。

即使 Application 幂等逻辑出错，数据库也不能允许同一根 Candle 插入两行。

---

# 10. Symbol Column

建议：

```text
symbol VARCHAR(...)
NOT NULL
```

保存 QSP canonical symbol：

```text
BTCUSDT
```

不要保存 WebSocket topic：

```text
btcusdt@kline_15m
```

---

# 11. Interval Column

保存 QSP canonical external interval：

```text
15m
```

或项目最终确定的稳定数据库 token。

必须与 `MarketInterval` 有集中 Mapper。

禁止 Persistence Adapter 自己散乱判断：

```text
if "15m" ...
```

---

# 12. Time Columns

Market Time：

```text
open_time
close_time
source_event_time
```

Processing Time：

```text
first_received_at
last_received_at
closed_at
created_at
updated_at
```

PostgreSQL 使用：

```text
TIMESTAMPTZ
```

Java 使用：

```text
Instant
```

---

# 13. open_time Semantics

`open_time` 是自然键的一部分。

它必须来自：

```text
Exchange / normalized market time
```

不能使用：

```text
database current_timestamp
```

生成。

---

# 14. close_time Semantics

保存该 Candle 标准 Market close boundary。

不能把：

```text
closed_at
```

当作 `close_time`。

两者区别：

```text
close_time = 市场 Candle 时间
closed_at  = QSP 首次持久确认 CLOSED 的处理时间
```

---

# 15. Numeric Columns

价格/数量使用：

```text
NUMERIC
```

建议选择足够精度，例如：

```text
NUMERIC(38, 18)
```

或项目统一金融精度策略。

重点：

- 不使用 REAL；
- 不使用 FLOAT；
- 不使用 DOUBLE PRECISION 存正式金融事实。

最终 precision/scale 应足够覆盖未来 Symbol，而不仅 BTCUSDT。

---

# 16. trade_count

使用适合 Binance trade count 范围的整数类型，例如：

```text
BIGINT
```

Java 对应：

```text
long
```

并验证：

```text
>= 0
```

---

# 17. State Column

保存：

```text
OPEN
CLOSED
```

可以：

```text
VARCHAR
```

配合 Check Constraint。

V1 不要求 PostgreSQL ENUM，避免未来 migration 复杂度。

建议：

```sql
CHECK (state IN ('OPEN', 'CLOSED'))
```

---

# 18. Source Column

保存：

```text
BINANCE
```

Source 表示市场数据来源。

Channel：

```text
WEBSOCKET
REST
```

是否永久保存取决于审计价值。

建议至少保留：

```text
source
```

如果保存 `last_channel`，必须明确它只是最后一次写入来源，不是 Market Fact 身份的一部分。

---

# 19. Processing Policy Is Not Kline State

不要在 `market_kline` 中保存：

```text
LIVE
RECOVERY
REPLAY
```

作为 Candle 本身的固有状态。

这些是处理上下文。

如果未来需要审计 Recovery，可以独立记录 Recovery Run。

不要污染 MarketKline 事实。

---

# 20. created_at / updated_at

由 QSP Application/Persistence 统一生成。

推荐使用：

```text
QspClock
```

或明确数据库时间策略。

一个项目内保持一致。

为了 Replay/Test 可控，业务可观察 Processing Time 优先通过 QspClock 传入。

---

# 21. first_received_at

表示 QSP 第一次看到该 Kline 的时间。

后续 OPEN update 不覆盖。

---

# 22. last_received_at

每次接受更有效的新版本时更新。

重复完全相同消息是否更新 `last_received_at`，必须统一。

建议：

```text
收到合法重复消息也可更新 transport observation
```

但这不应改变：

```text
updated_at
```

的业务语义。

如果实现复杂，V1 可以只在实际数据变化时更新。

---

# 23. closed_at

第一次成功推进到：

```text
CLOSED
```

时写入。

之后重复 CLOSED：

```text
不得修改 closed_at
```

这样可以审计：

```text
QSP first accepted close time
```

---

# 24. Database Constraints

至少：

```text
PRIMARY KEY(id)
UNIQUE(symbol, interval, open_time)
CHECK(state IN (...))
CHECK(open_price > 0)
CHECK(high_price > 0)
CHECK(low_price > 0)
CHECK(close_price > 0)
CHECK(base_volume >= 0)
CHECK(quote_volume >= 0)
CHECK(trade_count >= 0)
CHECK(taker_buy_base_volume >= 0)
CHECK(taker_buy_quote_volume >= 0)
CHECK(open_time < close_time)
```

可以增加：

```text
high_price >= low_price
```

以及合理 OHLC 约束。

Domain Validation 与 DB Constraint 双层保护。

---

# 25. OHLC Constraints

数据库至少保证：

```text
high_price >= low_price
high_price >= open_price
high_price >= close_price
low_price <= open_price
low_price <= close_price
```

这样即使 Persistence Adapter 出现 Bug，也不能轻易写入非法正式行情。

---

# 26. Taker Buy Constraint

如果 Binance 语义确认适用，可以：

```text
taker_buy_base_volume <= base_volume
```

但如果未来其他 Market Source 存在不同语义，不要建立错误的全局数据库约束。

V1 若表明确实存标准相同语义，则可加入。

---

# 27. Migration

新增 Flyway 文件。

例如如果当前最新为 `V001`：

```text
V002__create_market_kline.sql
```

Codex 必须先检查现有 migration 序号。

禁止假设一定是 V002。

禁止修改已经执行过的旧 migration。

---

# 28. Migration Must Be Standalone

从空数据库：

```text
V001
→ ...
→ market migration
```

必须可以成功执行。

不要依赖开发者本地手工：

```text
CREATE TABLE
ALTER TABLE
```

---

# 29. jOOQ Generation

如果项目使用 build-time jOOQ code generation，应确保 migration schema 能生成：

```text
MARKET_KLINE
MarketKlineRecord
```

Generated classes 只能存在于 Persistence 层。

如果项目使用 runtime/meta alternative，应遵循当前基线。

不要同时维护手写 SQL Model 和重复 Generated Entity。

---

# 30. Persistence Adapter

建议：

```text
market.internal.persistence.JooqMarketKlineRepository
```

它实现 03C 定义的 Repository Port。

职责：

```text
findByKey
atomic write
map record → domain
map domain → columns
historical query
latest closed query
```

---

# 31. Mapper

Persistence Mapping 与 Binance Mapping 分离。

例如：

```text
BinanceMarketMapper
```

负责：

```text
Binance → Domain
```

而：

```text
MarketKlineRecordMapper
```

负责：

```text
DB Record ↔ Domain
```

不要一个 Mapper 同时处理 Exchange JSON 和 SQL Record。

---

# 32. Atomic Upsert Requirement

Kline 写入不能只：

```text
SELECT
if absent INSERT
else UPDATE
```

而没有数据库并发保护。

推荐使用 PostgreSQL：

```text
INSERT ... ON CONFLICT (...)
DO UPDATE ...
```

结合：

```text
state-aware conditions
RETURNING
```

或事务内行锁实现。

目标不是强制某段 SQL，而是保证并发正确性。

---

# 33. OPEN Insert

不存在时：

```text
INSERT OPEN
```

结果：

```text
inserted = true
firstCloseTransition = false
```

---

# 34. CLOSED Insert

不存在时：

```text
INSERT CLOSED
```

结果：

```text
inserted = true
firstCloseTransition = true
```

并设置：

```text
closed_at
```

---

# 35. OPEN Update

已有 OPEN，收到更新后的 OPEN：

```text
UPDATE OHLCV
```

但只接受：

```text
newer / valid
```

版本。

必须避免旧 OPEN 覆盖新 OPEN。

---

# 36. OPEN → CLOSED

已有 OPEN，收到 CLOSED：

```text
UPDATE state = CLOSED
```

同时更新最终：

```text
OHLCV
close_time
source_event_time
closed_at
```

返回：

```text
firstCloseTransition = true
```

---

# 37. CLOSED → OPEN

SQL 层也必须保护：

```text
CLOSED
```

不被更新为：

```text
OPEN
```

不能只依赖 Java `if`。

这保证并发情况下仍安全。

---

# 38. Duplicate CLOSED

已有 CLOSED，收到相同 CLOSED：

```text
no business state change
firstCloseTransition = false
```

不得修改：

```text
closed_at
```

不得导致新的正式 Closed Event。

---

# 39. Conflicting CLOSED

已有 CLOSED，新 CLOSED 同 Key 但核心市场字段不同：

```text
conflict = true
```

默认：

```text
do not overwrite
```

返回现有/冲突信息给 Application。

03E Reconciliation 再决定如何处理。

---

# 40. Core Equality for CLOSED

判断 duplicate/conflict 至少比较：

```text
close_time
open_price
high_price
low_price
close_price
base_volume
quote_volume
trade_count
taker_buy_base_volume
taker_buy_quote_volume
```

不要比较：

```text
receivedAt
updatedAt
channel
```

这些 Processing Metadata 不决定 Candle 市场事实是否相同。

---

# 41. OPEN Version Protection

如果使用 `source_event_time`：

```text
incoming source_event_time < stored source_event_time
```

则普通 OPEN update 不应覆盖。

如果时间相同，可进一步比较累计字段。

如果 Binance 实际协议有更可靠 update identifier，应优先使用可靠字段。

---

# 42. Concurrency

必须支持至少：

```text
Thread A: WebSocket CLOSED
Thread B: REST CLOSED
```

同时写同一个 KlineKey。

最终：

```text
one row
state = CLOSED
one firstCloseTransition winner
```

另一个：

```text
duplicate
```

或：

```text
conflict
```

---

# 43. Transaction Isolation

不要全局把数据库提高到：

```text
SERIALIZABLE
```

来解决单个 Kline 并发问题。

优先使用：

```text
unique constraint
conditional upsert
row-level locking where needed
```

保持范围局部。

---

# 44. Repository Write Result

Persistence Adapter 必须返回 03C 需要的明确结果，例如：

```text
KlineWriteResult
├── key
├── previousState
├── currentState
├── inserted
├── changed
├── firstCloseTransition
├── duplicate
└── conflict
```

Application 不应再次通过第二次查询猜测 transition。

---

# 45. Transaction Boundary

推荐：

```text
ProcessMarketKlineUseCase
@Transactional
    ↓
repository.write
    ↓
create event if first close
```

事件可靠发布与 DB transaction 绑定。

不要在 Repository 内直接调用 Strategy Event Consumer。

---

# 46. Query Latest Closed

Repository / Public Query 支持：

```text
latestClosedKline(symbol, interval)
```

SQL 必须：

```text
WHERE state = 'CLOSED'
ORDER BY open_time DESC
LIMIT 1
```

需要合适索引。

---

# 47. Historical Range Query

语义：

```text
symbol = ?
interval = ?
open_time >= fromInclusive
open_time < toExclusive
state = CLOSED
ORDER BY open_time ASC
LIMIT ?
```

正式 Indicator / Backtest 默认读取 CLOSED。

如果 UI 明确需要当前 OPEN Candle，使用单独 Query。

---

# 48. No Unbounded Query

Persistence API 不允许：

```text
findAllKlines()
```

无参数返回全部历史。

所有历史查询必须：

```text
bounded time range
or bounded limit
```

---

# 49. Indexes

自然 Unique Index：

```text
(symbol, interval, open_time)
```

已经支持很多时间序列查询。

根据实际 SQL，可增加：

```text
(symbol, interval, state, open_time DESC)
```

用于 latest closed。

不要在 V1 给每个字段创建索引。

通过 Query Pattern 驱动。

---

# 50. Index Validation

Integration Test / EXPLAIN 不必过度优化早期小数据量。

但 Schema Review 应确认：

```text
latest closed
historical window
natural-key lookup
```

都有合理索引路径。

---

# 51. Delete Policy

正常业务不应删除正式 CLOSED Kline。

禁止：

```text
cleanup old market_kline every week
```

V1 数据量可控。

未来归档必须独立设计。

---

# 52. Update Policy for CLOSED

普通 Market ingestion 不修改已确认 CLOSED Market Fact。

只有未来明确：

```text
Reconciliation / Data Repair
```

流程才可能修订。

修订必须可审计。

---

# 53. No Cascade to Strategy

数据库 FK 不要设计成：

```text
market_kline
→ strategy_decision
→ order
```

形成跨模块强耦合 cascade。

跨模块通过稳定 ID / Snapshot / Event 建立业务关联。

不要使用：

```text
ON DELETE CASCADE
```

让删除 Kline 连锁删除交易历史。

---

# 54. Data Retention

V1：

```text
retain closed 15m kline
```

不做自动删除。

OPEN Candle 最终会被同 Key CLOSED 更新。

不会因为每次 OPEN update 创建新 row。

---

# 55. PostgreSQL UTC

`TIMESTAMPTZ` 存绝对时间。

应用 Session / JDBC 不应依赖本地机器时区解释业务边界。

测试至少验证：

```text
Instant round-trip
```

不发生偏移。

---

# 56. BigDecimal Round Trip

Integration Test 必须验证高精度：

```text
BigDecimal
→ PostgreSQL NUMERIC
→ jOOQ
→ BigDecimal
```

保持数值一致。

不要在 Mapper 中：

```text
doubleValue()
```

---

# 57. Query DTO

Public Query 返回：

```text
MarketKlineView
```

或 Domain-safe read model。

不得把：

```text
MarketKlineRecord
```

返回给 Controller / Strategy。

---

# 58. Persistence Exception

SQL/JDBC/jOOQ 异常应在 Adapter/Application 边界转换为 QSP 可理解的 Infrastructure/Persistence Exception。

不要让：

```text
DataAccessException
```

扩散到 Domain。

同时保留原始 cause 供日志排查。

---

# 59. Constraint Violation

Unique Constraint 冲突在正常并发场景可能是幂等的一部分。

不要所有 duplicate key 都记录 ERROR。

应根据：

```text
same KlineKey
```

重新解析为：

```text
duplicate / concurrent update
```

但真正异常 Constraint Violation 仍需失败。

---

# 60. Observability

建议指标：

```text
qsp.market.persistence.writes
qsp.market.persistence.inserts
qsp.market.persistence.updates
qsp.market.persistence.duplicates
qsp.market.persistence.conflicts
qsp.market.persistence.failures
qsp.market.persistence.query_duration
qsp.market.persistence.write_duration
```

避免高基数 tag。

---

# 61. Slow Query Logging

V1 不需要自建复杂 SQL profiler。

可以使用：

```text
Micrometer timing
PostgreSQL tooling
development SQL logging
```

SQL 日志在 Production 不应默认输出全部 bind-sensitive 内容。

---

# 62. Testcontainers

所有 Persistence Integration Test 使用：

```text
PostgreSQL Testcontainer
```

并实际运行：

```text
Flyway
jOOQ
```

禁止用 H2 替代本规格核心测试。

---

# 63. Migration Test

必须验证：

```text
empty PostgreSQL
→ Flyway migrate
→ market_kline exists
→ constraints/indexes exist enough for repository tests
```

不要求写脆弱的“索引数量等于 N”测试。

通过真实 Repository 行为验证更重要。

---

# 64. Repository Integration Tests

至少覆盖：

```text
insert OPEN
update OPEN
insert CLOSED directly
OPEN → CLOSED
CLOSED → OPEN rejected
duplicate CLOSED
conflicting CLOSED
find by key
latest closed
historical range
time ordering
```

---

# 65. Unique Constraint Test

并发/直接 SQL 测试必须证明：

```text
same symbol + interval + open_time
```

不能形成两行。

---

# 66. First Close Concurrency Test

至少：

```text
two concurrent transactions
same KlineKey
both incoming CLOSED
```

最终断言：

```text
row count = 1
state = CLOSED
exactly one result reports firstCloseTransition
```

这是本规格最重要的 Integration Test 之一。

---

# 67. OPEN/CLOSED Race Test

测试：

```text
Thread A → OPEN update
Thread B → CLOSED
```

最终不得出现：

```text
state = OPEN
```

CLOSED 必须胜出。

---

# 68. Conflict Test

先保存 CLOSED A。

再保存同 Key CLOSED B，且：

```text
closePrice different
```

结果：

```text
conflict = true
stored closed fact unchanged
```

---

# 69. Historical Query Boundary Test

插入：

```text
12:00
12:15
12:30
```

查询：

```text
from = 12:00
to = 12:30
```

结果：

```text
12:00
12:15
```

验证：

```text
[fromInclusive, toExclusive)
```

---

# 70. Latest Closed Test

同时存在：

```text
12:00 CLOSED
12:15 CLOSED
12:30 OPEN
```

latest closed 必须返回：

```text
12:15 CLOSED
```

不能返回当前 OPEN。

---

# 71. Test Data Builders

建议测试建立：

```text
MarketKlineTestBuilder
```

仅用于 Test Source。

避免每个测试复制几十行 BigDecimal。

但 Builder 必须允许显式覆盖关键字段。

不要把 Test Builder 放入 production code。

---

# 72. jOOQ Query Readability

复杂 Upsert 可以封装成私有 Persistence Method。

不要把所有 SQL DSL 塞进：

```text
ProcessMarketKlineUseCase
```

Application 不应知道：

```text
ON CONFLICT
FOR UPDATE
RETURNING
```

细节。

---

# 73. No Generic Base Repository

不要建立：

```text
BaseRepository<T, ID>
GenericJooqRepository
```

只为了“架构统一”。

MarketKline 的：

```text
natural key
state transition
conditional update
```

非常领域化。

使用明确：

```text
MarketKlineRepository
```

更安全。

---

# 74. Optional Raw Message Storage

V1 默认不建立：

```text
binance_raw_message
```

表。

如果调试证明需要，可后续增加有 TTL/容量策略的独立技术审计存储。

不要把每次 OPEN WebSocket payload 永久保存，造成无必要数据膨胀。

---

# 75. Future Multi-Exchange

如果未来多个 Exchange 同时提供同一 QSP Symbol 行情，当前自然键：

```text
symbol + interval + openTime
```

可能需要加入：

```text
market venue/source
```

但 V1 的 Market Domain 当前定义 Binance 为唯一正式 source。

不要提前复杂化。

在真正引入第二 Exchange 前，必须重新评估：

```text
Market identity
source semantics
canonical price
```

---

# 76. Future Partitioning

V1 不使用 PostgreSQL Partitioning。

15m BTCUSDT 数据量非常小。

未来多 Symbol / 高频数据增长后，再根据真实：

```text
row count
query latency
retention
```

决定是否按时间 partition。

---

# 77. Implementation Tasks

## Task 1 — Inspect Existing Migrations

确定当前 Flyway version。

## Task 2 — Create Market Migration

创建 `market_kline` 及：

```text
constraints
unique key
required indexes
```

## Task 3 — Align jOOQ

确保 generated schema / build 配置识别新表。

## Task 4 — Implement Persistence Mapper

完成：

```text
Record ↔ Domain
```

转换。

## Task 5 — Implement Repository Adapter

实现：

```text
findByKey
write/upsert
latestClosed
historicalRange
```

## Task 6 — Implement Atomic State Protection

数据库层确保：

```text
CLOSED never downgraded
one first close transition
```

## Task 7 — Implement Conflict Detection

重复 CLOSED 相同：

```text
duplicate
```

不同：

```text
conflict
```

## Task 8 — Connect 03C Processor

让 `ProcessMarketKlineUseCase` 使用真实 Repository。

## Task 9 — Verify Transactional Event

完成：

```text
persist/commit/event
```

集成验证。

## Task 10 — Add Testcontainers Tests

覆盖 schema、precision、time、query、concurrency。

---

# 78. Acceptance Criteria

完成本规格后必须满足：

1. `market_kline` 由 Flyway 创建。
2. Migration 可在空 PostgreSQL 18 环境执行。
3. 主键使用 QSP ID。
4. `(symbol, interval, open_time)` 有唯一约束。
5. 价格和数量使用 NUMERIC。
6. Java 映射保持 BigDecimal。
7. Market/Processing 时间使用 TIMESTAMPTZ。
8. Instant round-trip 正确。
9. OPEN 可以插入和更新。
10. OPEN update 不产生额外 row。
11. OPEN 可以原子推进 CLOSED。
12. CLOSED 不能被普通 OPEN 覆盖。
13. 直接首次收到 CLOSED 可以插入。
14. 重复 CLOSED 不产生新的 first-close transition。
15. conflicting CLOSED 不被静默覆盖。
16. `closed_at` 只在首次关闭时确定。
17. Repository 不泄漏 jOOQ Record。
18. Binance DTO 不进入 Persistence Contract。
19. latestClosed query 只返回 CLOSED。
20. historical query 使用 `[fromInclusive, toExclusive)`。
21. historical query 默认按 openTime ASC。
22. 不存在无界 `findAllKlines()`。
23. latest/history 查询有合理索引。
24. 正常业务不删除 CLOSED Kline。
25. Persistence 异常有明确转换。
26. Testcontainers 使用真实 PostgreSQL。
27. BigDecimal precision Integration Test 通过。
28. Unique Constraint Test 通过。
29. Concurrent CLOSED Test 证明只有一个 first-close winner。
30. OPEN/CLOSED Race 最终状态为 CLOSED。
31. Transaction rollback 不产生正式 Closed Event 效果。
32. Commit 后 Closed Event 可可靠发布。
33. Spring Modulith Architecture Test 继续通过。
34. `mvn test` / `mvn verify` 通过。

---

# 79. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Migration:
- ...

Table:
- market_kline

Constraints / indexes:
- ...

Repository:
- ...

Atomic transition strategy:
- ...

Tests:
- ...

Concurrency verification:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-03E:
- gap detection
- recovery orchestration
- reconciliation workflow
- readiness restoration

TODO:
- ...

Blockers:
- ...
```

---

# 80. Final Constraint

Market Persistence 的核心任务不是“把 Kline 存进数据库”，而是保证：

```text
同一根 Candle 只有一个稳定身份；
OPEN 可以演进；
CLOSED 一旦成立就不可被普通实时消息逆转；
并发情况下只有一个首次 Closed transition；
正式事件只建立在已经持久化的市场事实之上。
```

因此最终正确性必须由：

```text
Domain Validation
+
Application Policy
+
Database Constraint
+
Atomic Persistence
+
Transactional Event Publication
```

共同保证。

不能把正确性寄托在：

```text
“Binance 应该不会重复发”
```

或：

```text
“目前只有一个线程”
```

这种假设上。
