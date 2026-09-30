# QSP-12J Database Performance 与 Capacity Planning v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: PostgreSQL Performance / Query Governance / Connection & Transaction Protection / Capacity Planning / Redis Capacity  
> **Primary Areas**: `infrastructure.database`, `common.database`, cross-module repository/query contracts  
> **Backend**: `unx`  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x  
> **Persistence**: jOOQ + Flyway  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`

---

# 1. Objective

QSP 的数据库同时承载：

```text
Market Kline ingestion
Strategy / Signal / Decision persistence
TradingIntent / Order / Fill
Position / Portfolio / PnL
Account Reconciliation
Risk snapshots / breaches
Backtest / Experiment / Walk-Forward / Shadow
AI Research / Evolution
Incident / Audit
Job Queue / Idempotency
Release / Config / Retention governance
```

如果没有统一的数据库性能与容量治理，长期运行后会出现：

```text
Market 写入和 Research 大查询互相争连接
一个慢 Backtest query 把 HikariCP 占满
长事务阻塞 autovacuum
Dead tuple / bloat 不断增长
缺失索引导致 Market/Order/Job 查询突然全表扫描
分页接口每次 COUNT(*) 巨表
Cursor 条件没索引
JSONB 滥用后只能扫全表
外部 Exchange 网络调用被包在 DB transaction 中
Lock 顺序不一致导致 deadlock
generic retry 把有外部副作用的 transaction 重跑
磁盘快满才发现 WAL/Index/Backup 一起增长
Retention purge 造成 WAL 暴涨
Migration 创建大索引把生产锁住
Redis 被误当作关键事实存储
Redis eviction 后业务无法恢复
性能“优化”偷偷改变 PnL / Ordering / Idempotency 语义
```

12J 正式建立：

```text
Database Workload Catalog
→ Query / Transaction Classification
→ Workload Admission
→ Connection / Transaction Budgets
→ Stable Query Identity
→ Index / Plan Governance
→ Lock / Deadlock Governance
→ Autovacuum / Bloat / WAL Observability
→ Capacity Snapshot
→ Growth Measurement
→ Capacity Forecast
→ Capacity Threshold
→ Staged Resource Protection
→ Incident / Change / Expansion Plan
```

核心原则：

> **数据库优化只能改善“如何更快、更稳定地得到同一个正确结果”，不能改变领域事实、排序语义、幂等语义、Risk/Trading/Strategy 判定或审计链。容量不足时优先限制 Research / Maintenance，真正影响 Live 权限时必须走既有 12D → 10D reduce-only 安全链。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Performance
≠ Correctness

Fast Query
≠ Correct Query

Index
≠ Business State

Query Plan
≠ Business Contract

Database Health
≠ Live Readiness

Connection Pool
≠ Transaction Boundary

Statement Timeout
≠ Safe Retry

Deadlock Retry
≠ External Side-Effect Retry

Database Retry
≠ Order Retry

Transaction Retry
≠ HTTP Retry

Capacity Forecast
≠ Guaranteed Prediction

Disk Free
≠ Usable Database Headroom

Table Size
≠ Total Storage Requirement

Archive
≠ Backup

WAL
≠ Backup

Redis
≠ PostgreSQL

Redis Cache
≠ Source of Truth

Cache Hit
≠ Correctness

Read Model
≠ Financial Authority

EXPLAIN
≠ Production Proof

EXPLAIN ANALYZE
≠ Harmless Operation

Vacuum
≠ VACUUM FULL

Bloat
≠ Data Loss

Partitioning
≠ Retention Policy

Database Optimization
≠ Permission To Change Domain Semantics
```

---

# 3. Core Invariants

必须永久成立：

```text
PostgreSQL
must remain authoritative business source of truth

Redis
must remain rebuildable cache/runtime optimization only

database performance optimization
must not rewrite Order/Fill/Position/PnL facts

database performance optimization
must not alter StrategyDecision semantics

database performance optimization
must not alter Risk decision semantics

database performance optimization
must not alter API idempotency semantics

database performance optimization
must not alter job idempotency semantics

business ordering
must be explicit in SQL, never depend on physical row order

financial arithmetic
must remain BigDecimal / NUMERIC

time facts
must remain Instant / TIMESTAMPTZ-compatible UTC semantics

network calls
must never be held inside long database transactions

Exchange mutation
must never be retried by generic database transaction retry

database transaction retry
must be bounded and limited to safe internal mutations

research database work
must not starve Live / Recovery workloads

maintenance database work
must not starve Live / Recovery workloads

connection pools
must be bounded

query concurrency
must be bounded

statement timeouts
must be workload-class aware

lock waits
must be bounded

idle-in-transaction
must be detected and bounded

critical queue / reconciliation queries
must have supporting indexes

cursor pagination
must have deterministic ordering + supporting indexes

query plans
must be observable by stable operation identifier

raw SQL text / literal values
must not be high-cardinality metric labels

capacity thresholds
must be configurable/versioned

capacity protection
must be reduce-only

capacity recovery
must not auto re-enable Live

database maintenance
must not silently run destructive or blocking operations

VACUUM FULL / REINDEX / large index build
must require explicit operational plan

Flyway migration
must remain schema authority

automatic index creation based on AI/telemetry
is forbidden in V1

PostgreSQL server tuning
must not be silently changed by application runtime
```

---

# 4. Scope

本规格定义：

```text
DatabaseWorkloadClass
DatabaseOperationDescriptor
DatabaseOperationRegistry
DatabaseWorkloadAdmission
QueryBudget
TransactionBudget
ConnectionPoolPolicy
ConnectionPoolHealth
StatementTimeoutPolicy
LockTimeoutPolicy
IdleTransactionPolicy
DatabaseRetryPolicy
StableQueryId
QueryExecutionMetric
SlowQueryEvidence
IndexRequirement
IndexCatalog
QueryPlanEvidence
QueryPlanRegression
LockOrderPolicy
DeadlockHandling
AutovacuumObservability
BloatObservability
WALObservability
TableGrowthSnapshot
DatabaseCapacitySnapshot
DatabaseCapacityPolicy
CapacityThreshold
CapacityForecast
CapacityPressureLevel
CapacityProtectionRecommendation
StorageHeadroom
Research/Maintenance DB isolation
Migration performance rules
Retention/Purge performance rules
Backup/Restore capacity interaction
RedisCapacityPolicy
RedisCacheHealth
RBAC
Persistence
Frontend
Observability
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
database sharding
multi-primary PostgreSQL
read replicas
logical replication topology
automatic vertical scaling
automatic cloud volume resize
automatic index advisor execution
automatic query rewrite
AI-driven production SQL changes
TimescaleDB
Citus
pg_partman dependency
custom PostgreSQL extension
custom SQL proxy
database service mesh
cross-region database
automatic failover cluster
online schema-change framework
full cost-based capacity optimizer
```

---

# 6. Technology Baseline

固定：

```text
PostgreSQL 18.x
jOOQ
Flyway
HikariCP
Testcontainers
Micrometer
```

Redis：

```text
Redis 8.x
```

---

# 7. Architecture Position

12J 不新增：

```text
database service
performance microservice
```

实现位置建议：

```text
common.database
├── workload contracts
├── operation ids
├── retry/timeout primitives
└── capacity value objects

infrastructure.database
├── Hikari policy
├── jOOQ execute listeners
├── admission control
├── plan inspection
├── capacity collectors
├── PostgreSQL health collectors
├── Redis capacity collectors
└── persistence adapters
```

---

# 8. Database Workload Class

正式：

```text
LIVE_CRITICAL
RECOVERY
OPERATIONAL
RESEARCH
MAINTENANCE
MIGRATION
```

与 12H Queue Class 语义相近，但不是同一个概念。

---

# 9. LIVE_CRITICAL

例如：

```text
Order / Fill persistence
Position update
CapitalReservation
TradeEligibility admission transaction
LiveRisk reservation
API idempotency for production command
```

---

# 10. RECOVERY

例如：

```text
Order Recovery
Account Reconciliation
Private Stream gap recovery
Market gap recovery metadata
```

---

# 11. OPERATIONAL

例如：

```text
Dashboard query
Incident
Config
Job queue
Audit lookup
```

---

# 12. RESEARCH

例如：

```text
HistoricalDataset scan
Backtest result aggregation
Experiment evaluation
AI research evidence query
```

---

# 13. MAINTENANCE

例如：

```text
Archive selection
Purge
Lifecycle scan
Backup validation query
Bloat inspection
```

---

# 14. MIGRATION

只用于：

```text
Flyway / explicit schema maintenance
```

---

# 15. Workload Priority

正式资源保护顺序：

```text
LIVE_CRITICAL
> RECOVERY
> OPERATIONAL
> RESEARCH
> MAINTENANCE
```

`MIGRATION` 只在：

```text
approved maintenance/deployment context
```

运行。

---

# 16. Priority Is Admission, Not SQL Priority

PostgreSQL V1不实现 query priority scheduler。

QSP通过：

```text
application concurrency admission
timeouts
separate worker limits
maintenance windows
```

保护关键工作。

---

# 17. Database Operation Descriptor

```text
DatabaseOperationDescriptor
├── operationId
├── ownerModule
├── workloadClass
├── operationType
├── transactionMode
├── readWriteMode
├── expectedCardinality
├── expectedAccessPattern
├── timeoutPolicyRef
├── retryPolicyRef
├── requiredIndexRefs
├── queryPlanPolicy nullable
├── highFrequency
└── descriptorHash
```

---

# 18. Operation Type

```text
POINT_READ
RANGE_READ
CURSOR_PAGE
AGGREGATION
INSERT
UPSERT
UPDATE
DELETE_BATCH
LOCKING_READ
TRANSACTIONAL_COMMAND
MAINTENANCE
```

---

# 19. Code-First Registry

```text
DatabaseOperationRegistry
```

关键数据库操作必须注册。

---

# 20. No Dynamic SQL Operation IDs

`operationId`：

```text
stable bounded catalog
```

例如：

```text
market.kline.insertClosed
market.kline.listRange
trading.order.findRecoverable
trading.fill.insertIdempotent
portfolio.position.lockForExit
jobs.claimEligible
api.idempotency.reserve
```

---

# 21. Stable Query ID

每次 jOOQ execute映射：

```text
StableQueryId = operationId
```

不是：

```text
raw SQL
SQL hash with literal values
```

---

# 22. Why

避免 metrics：

```text
high cardinality
secret leakage
```

并支持 query regression追踪。

---

# 23. Database Workload Admission

```text
DatabaseWorkloadAdmission
├── workloadClass
├── maxConcurrentOperations
├── queueWaitTimeout
├── admissionMode
└── policyHash
```

---

# 24. Admission Mode

```text
REJECT
WAIT_BOUNDED
DEFER_TO_JOB
```

---

# 25. LIVE_CRITICAL Admission

默认：

```text
WAIT_BOUNDED
```

若无法获得资源：

```text
critical incident / operational restriction
```

不能静默丢弃。

---

# 26. RESEARCH Admission

队列/并发满：

```text
DEFER / REJECT
```

不能抢关键容量。

---

# 27. MAINTENANCE Admission

压力高：

```text
pause/defer
```

---

# 28. V1 Connection Isolation

默认：

```text
one primary HikariCP
+
application-level workload admission
```

不强制多个 DataSource。

---

# 29. Why Not Multiple Pools V1

多 Pool 会带来：

```text
multiple DSLContext
transaction routing
connection budget fragmentation
schema migration complexity
```

V1先通过统一 Pool + class limiter实现。

---

# 30. Future Option

如证明单 Pool无法满足隔离：

可未来引入：

```text
criticalDataSource
bulkDataSource
```

但需新 spec/revision。

---

# 31. Connection Pool Policy

```text
ConnectionPoolPolicy
├── maximumPoolSize
├── minimumIdle
├── connectionTimeout
├── validationTimeout
├── idleTimeout
├── maxLifetime
├── leakDetectionThreshold nullable
├── reservedOperationalHeadroom
└── policyHash
```

---

# 32. No Unlimited Connections

`maximumPoolSize`：

```text
bounded
```

---

# 33. Database Max Connections

必须满足：

```text
QSP pool max
+
migration/admin headroom
+
monitoring headroom
+
emergency operator headroom
<
PostgreSQL max_connections
```

---

# 34. Reserved Headroom

不能把 `max_connections` 全部给应用。

---

# 35. Pool Size Is Not CPU Count Formula

不采用：

```text
pool = cores * magic number
```

作为固定真理。

必须基于：

```text
measured concurrency
DB latency
transaction duration
PostgreSQL capacity
```

调优。

---

# 36. Connection Acquire Timeout

超时：

```text
DATABASE_POOL_EXHAUSTED
```

不是自动扩大 pool。

---

# 37. Pool Saturation

定义：

```text
active / maximum
pending waiters
acquire latency
```

---

# 38. Query Budget

```text
QueryBudget
├── workloadClass
├── operationId
├── softDuration
├── hardStatementTimeout
├── expectedRowsMax nullable
├── expectedResultBytesMax nullable
└── budgetHash
```

---

# 39. Soft Duration

用于：

```text
slow query warning
```

---

# 40. Hard Statement Timeout

用于：

```text
cancel runaway statement
```

---

# 41. Per-Workload Timeout

例如：

```text
LIVE_CRITICAL
→ short and strict

RESEARCH
→ longer but bounded

MAINTENANCE
→ explicit larger bound
```

具体时间不硬编码在文档。

---

# 42. PostgreSQL `statement_timeout`

应用 transaction可：

```text
SET LOCAL statement_timeout
```

按 operation/workload设置。

---

# 43. `lock_timeout`

对关键 transaction必须：

```text
bounded
```

避免无限等锁。

---

# 44. `idle_in_transaction_session_timeout`

生产数据库应配置/验证：

```text
bounded
```

具体值由 deployment DBA config。

---

# 45. `transaction_timeout`

若 PostgreSQL版本/部署支持并决定使用：

可配置，

但 QSP 不依赖它替代应用 timeout。

---

# 46. Transaction Budget

```text
TransactionBudget
├── operationId
├── workloadClass
├── maxExpectedDuration
├── lockWaitBudget
├── externalCallAllowed
└── budgetHash
```

---

# 47. External Call Allowed

生产业务 transaction：

```text
false
```

---

# 48. No Network In DB Transaction

永久：

```text
BEGIN
→ Binance HTTP
→ COMMIT
```

禁止。

---

# 49. Correct External Pattern

```text
transaction 1
→ persist intent/order/submitting state
→ COMMIT

network side effect

transaction 2
→ persist observed result
→ COMMIT
```

---

# 50. Long Transaction Definition

`LongTransactionPolicy`：

按 workload配置：

```text
warning age
critical age
```

---

# 51. Long Transaction Sources

重点检测：

```text
idle in transaction
large research read
large purge transaction
migration
unexpected lock wait
```

---

# 52. Long Read Transaction

也会影响：

```text
vacuum xmin horizon
```

不能忽视。

---

# 53. Research Streaming

历史大数据读取应：

```text
cursor/fetch-size streaming
bounded transaction
```

而不是：

```text
load millions of rows into memory
```

---

# 54. PostgreSQL Cursor / jOOQ Fetch

Codex应使用：

```text
fetchLazy / stream
```

或等价安全方式，

并确保：

```text
resource closed
```

---

# 55. Database Retry Policy

```text
DatabaseRetryPolicy
├── mode
├── maxAttempts
├── retryableSqlStates
├── baseDelay
├── operationSafetyClass
└── policyHash
```

---

# 56. Operation Safety Class

```text
READ_ONLY
INTERNAL_IDEMPOTENT
EXTERNAL_SIDE_EFFECT_BOUNDARY
NON_RETRYABLE
```

---

# 57. Retryable SQLSTATE

V1 可 allowlist：

```text
40001  # serialization_failure
40P01  # deadlock_detected
```

但只有：

```text
READ_ONLY
INTERNAL_IDEMPOTENT
```

允许 bounded retry。

---

# 58. External Side Effect Boundary

```text
retryMode = NEVER
```

---

# 59. Deadlock On Pre-Side-Effect Transaction

如果 transaction仅：

```text
reserve capital
create local Order
```

且有完整幂等 key，

可由领域明确决定是否 retry。

不能由 global interceptor盲重跑。

---

# 60. No Retry Annotation Everywhere

禁止：

```text
@Retryable
```

全局套 repository/service。

---

# 61. Retry Must Know Operation ID

---

# 62. Retry Backoff

短、bounded、configurable。

不持有 DB connection sleep。

---

# 63. Lock Order Policy

对多表更新建立：

```text
LockOrderPolicy
```

---

# 64. Recommended Logical Lock Order

交易资金相关建议固定：

```text
Portfolio
→ CapitalReservation / Risk counters
→ Position
→ Order
→ Fill-derived update
```

具体 aggregate transaction应保持一致。

---

# 65. Account / Reconciliation

需要锁时：

```text
Account/Reconciliation control row
→ Order
→ Position
→ Portfolio
```

不得形成反向交叉。

---

# 66. Job Queue

claim仅锁：

```text
selected job rows
```

不与 domain transaction混锁。

---

# 67. Deadlock Evidence

发生 deadlock必须记录：

```text
operation IDs
workload classes
safe SQL fingerprints
transaction correlation IDs
```

不记录敏感 literal。

---

# 68. Deadlock Is Not Normal Flow

即使可 retry：

```text
metric + alert threshold
```

---

# 69. Query Correctness Ordering

所有依赖顺序的查询必须显式：

```text
ORDER BY
```

---

# 70. No Physical Row Order

禁止依赖：

```text
heap order
index incidental order
```

---

# 71. Tie Breaker

Cursor分页必须：

```text
primary sort
+ unique stable tie breaker
```

例如：

```text
executed_at DESC, fill_id DESC
```

---

# 72. Cursor Index

应匹配：

```text
filter prefix
sort columns
tie breaker
```

---

# 73. Large OFFSET

大历史表禁止：

```text
OFFSET 500000
```

作为主要分页。

---

# 74. COUNT(*)

巨表接口默认：

```text
no total count
```

除非：

```text
explicitly required + measured acceptable
```

---

# 75. Query Shape

避免：

```text
SELECT *
```

关键列表查询只取：

```text
required columns
```

---

# 76. N+1

jOOQ repository/query层必须避免：

```text
per-row secondary query
```

---

# 77. Batched Lookup

优先：

```text
JOIN
IN bounded batch
multi-set
```

按实际语义。

---

# 78. JSONB

只用于：

```text
evidence
snapshots
flexible bounded structured payload
```

---

# 79. JSONB Is Not Default Schema Escape Hatch

频繁 filter/sort/join字段：

```text
must be typed columns
```

---

# 80. JSONB Index

只有：

```text
proven query need
```

才创建 GIN/expression index。

---

# 81. Index Governance

```text
IndexRequirement
├── indexId
├── table
├── columns/expressions
├── uniqueness
├── predicate nullable
├── supportedOperationIds
├── rationale
├── lifecycle
└── requirementHash
```

---

# 82. Index Lifecycle

```text
REQUIRED
OPTIONAL
CANDIDATE
DEPRECATED
```

---

# 83. Required Index Catalog

至少覆盖：

```text
market_kline(symbol, interval, open_time) UNIQUE
market closed-range query support

order/clientOrderId uniqueness and recovery lookups
fill exchange identity/idempotency
position active-state / portfolio lookups

background_job claim index
background_job(job_type, idempotency_key) uniqueness
job lease expiry

api_idempotency unique scope/key index

signal/evaluation uniqueness keys
strategy version identity/hash lookups

reconciliation latest/status lookups
risk latest/status lookups
incident active/severity lookups

historical dataset materialization scans
archive/purge retention anchor scans
```

实际名字由 schema统一命名。

---

# 84. Index Naming

统一：

```text
idx_<table>_<purpose>
uq_<table>_<purpose>
```

避免随机生成名。

---

# 85. Duplicate Index

Migration/CI应检测明显：

```text
same leading columns / same predicate
```

的重复索引候选。

---

# 86. Over-Indexing

每个 index会增加：

```text
write cost
WAL
storage
vacuum effort
```

不能“所有字段都建索引”。

---

# 87. Foreign Key Index

高频 parent delete/update或 join所需 FK：

根据访问模式明确建立。

PostgreSQL不会自动给所有 FK列建 index。

---

# 88. Unique Constraint

业务幂等尽量使用：

```text
UNIQUE constraint/index
```

作为最终防线。

---

# 89. Query Plan Evidence

```text
QueryPlanEvidence
├── operationId
├── schemaVersion
├── databaseVersion
├── datasetProfile
├── explainFormat
├── planSummary
├── capturedAt
└── evidenceHash
```

---

# 90. Plan Capture

Test/Staging：

```text
EXPLAIN (FORMAT JSON)
```

必要时：

```text
EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)
```

---

# 91. Production EXPLAIN ANALYZE

默认：

```text
disabled
```

尤其 mutation query。

---

# 92. Production Plan Inspection

优先：

```text
EXPLAIN without ANALYZE
pg_stat_statements
safe telemetry
```

---

# 93. `pg_stat_statements`

如果部署启用：

推荐消费。

但 QSP 不强制安装扩展作为 V1 correctness依赖。

---

# 94. Plan Regression

```text
QueryPlanRegression
├── operationId
├── baselineEvidenceRef
├── candidateEvidenceRef
├── classification
├── reasons
└── regressionHash
```

---

# 95. Regression Classification

```text
PASS
WARNING
FAIL
INDETERMINATE
```

---

# 96. Do Not Compare Raw Planner Cost As Absolute Truth

重点检查：

```text
unexpected full table scan
missing expected index
cardinality explosion
nested loop over huge unbounded side
sort spilling risk
```

---

# 97. Planner Variance

CI不应对所有 query硬断言：

```text
must use exact node type
```

---

# 98. Critical Query Plan Tests

对足够大 synthetic dataset，可明确断言：

```text
point lookup/range scan/job claim
does not devolve to unbounded full scan
```

---

# 99. Statistics

大批量 load/migration后：

```text
ANALYZE
```

可作为显式 post-step。

---

# 100. Application Must Not Auto ANALYZE Every Startup

---

# 101. Autovacuum

PostgreSQL autovacuum：

```text
must remain enabled in production
```

除非 DBA有明确替代方案。

---

# 102. Application Must Not Disable Autovacuum

---

# 103. Autovacuum Observability

至少：

```text
last_autovacuum
last_autoanalyze
dead tuples
live tuples
vacuum count
analyze count
```

---

# 104. High-Churn Tables

重点：

```text
background_job
api_idempotency_record
runtime snapshots
audit/event inbox tables
```

需要实际测量 autovacuum效果。

---

# 105. Table-Specific Autovacuum Tuning

允许通过：

```text
explicit Flyway/DBA change
```

不是应用 runtime自动调。

---

# 106. Bloat

```text
BloatObservation
├── objectType
├── objectName
├── estimatedBloatBytes
├── estimatedBloatRate
├── observedAt
└── confidence
```

---

# 107. Bloat Estimate

是：

```text
estimate
```

不能当精确 accounting。

---

# 108. `VACUUM FULL`

永久：

```text
manual/approved maintenance only
```

因为：

```text
exclusive locks / rewrite
```

---

# 109. `REINDEX`

大型生产对象：

```text
explicit change/maintenance plan
```

---

# 110. `REINDEX CONCURRENTLY`

如使用：

仍需：

```text
capacity/WAL/headroom check
```

---

# 111. Index Build

大型 index：

优先评估：

```text
CREATE INDEX CONCURRENTLY
```

但 Flyway中需正确处理：

```text
cannot run inside transaction block
```

---

# 112. No Blind Concurrent Index

小表/maintenance window下普通 index可能更简单。

由 migration plan决定。

---

# 113. Failed Concurrent Index

必须检测：

```text
invalid index
```

并治理清理。

---

# 114. WAL Observability

至少：

```text
WAL bytes generated
archive lag
archive failures
checkpoint pressure
```

---

# 115. WAL Growth Sources

重点：

```text
bulk insert
large update/delete
index build
vacuum full
backfill
retention purge
```

---

# 116. Retention Purge

12F bounded purge必须同时考虑：

```text
WAL budget
replication/archive budget if present
disk headroom
```

---

# 117. No Massive Purge Just Because Retention Expired

---

# 118. Capacity Snapshot

```text
DatabaseCapacitySnapshot
├── snapshotId
├── observedAt
├── databaseSizeBytes
├── tableSizeBytes
├── indexSizeBytes
├── walRateBytesPerHour nullable
├── dataGrowthRateBytesPerDay nullable
├── freeDiskBytes nullable
├── filesystemTotalBytes nullable
├── connectionUsage
├── poolUsage
├── largestTables
├── largestIndexes
├── bloatSummary
├── backupSizeEstimate nullable
├── archiveBacklog nullable
├── retentionBacklog nullable
├── status
└── snapshotHash
```

---

# 119. Capacity Snapshot Status

```text
READY
PARTIAL
INDETERMINATE
```

---

# 120. Missing OS Disk Metrics

不能：

```text
assume infinite disk
```

状态：

```text
PARTIAL / INDETERMINATE
```

并告警。

---

# 121. Database Capacity Policy

```text
DatabaseCapacityPolicy
├── warningThresholds
├── highThresholds
├── criticalThresholds
├── minFreeBytes
├── minFreeRate
├── maxPoolSaturation
├── maxConnectionUsage
├── maxWalArchiveLag
├── forecastHorizon
├── minimumSamples
├── protectionPolicy
└── policyHash
```

---

# 122. No Hardcoded Thresholds

例如：

```text
80%
90%
95%
```

不能写死在 Java。

---

# 123. Threshold Combination

支持：

```text
absolute bytes
percentage
```

必须同时评估。

---

# 124. Why

小磁盘：

```text
10% free可能太少
```

大磁盘：

```text
10% free可能很多
```

所以需要 absolute + rate。

---

# 125. Capacity Pressure Level

```text
NORMAL
WARNING
HIGH
CRITICAL
UNKNOWN
```

---

# 126. UNKNOWN

如果关键数据缺失：

```text
not NORMAL
```

---

# 127. Growth Measurement

用历史 CapacitySnapshot计算：

```text
observed growth
```

---

# 128. Capacity Forecast

```text
CapacityForecast
├── generatedAt
├── sourceWindow
├── sampleCount
├── method
├── currentUsedBytes
├── currentFreeBytes
├── estimatedDailyGrowth
├── estimatedDaysToWarning nullable
├── estimatedDaysToHigh nullable
├── estimatedDaysToCritical nullable
├── confidenceClass
├── limitations
└── forecastHash
```

---

# 129. Forecast Method V1

简单、可解释：

```text
ROBUST_LINEAR_TREND
or
RECENT_RATE
```

选择一种实现并版本化。

不需要 ML。

---

# 130. Forecast Confidence

```text
SUFFICIENT
LOW_SAMPLE
VOLATILE
INDETERMINATE
```

---

# 131. Forecast ≠ Guarantee

UI必须标：

```text
capacity estimate
```

不能显示：

```text
disk will be full exactly in 17 days
```

---

# 132. Burst Awareness

Index build/backfill/purge造成：

```text
step growth
```

应在 limitations中体现。

---

# 133. Storage Headroom

`usable headroom`应考虑：

```text
free disk
expected WAL burst
index/migration temporary space
backup staging if local
autovacuum/work files
```

---

# 134. `work_mem`

QSP不在每个请求随意设置超大：

```text
work_mem
```

---

# 135. Sort/Hash Memory

Research大 query：

必须避免：

```text
many concurrent queries × large work_mem
```

导致内存爆炸。

---

# 136. Temp File Observability

至少：

```text
temp files
temp bytes
```

---

# 137. Temp File Spike

可能表示：

```text
sort/hash spill
```

需要 query investigation。

---

# 138. Database Pressure Protection

正式分阶段：

```text
WARNING
→ alert / capacity review

HIGH
→ throttle/pause RESEARCH
→ throttle/pause MAINTENANCE
→ block new heavy experiments/backtests

CRITICAL
→ continue reducing non-critical load
→ request 10D ENTRY_BLOCK if DB persistence safety is threatened
→ possibly EXECUTION_HALT only if safe persistence/execution correctness cannot be guaranteed
→ Incident
```

---

# 139. No Direct Live Mutation From 12J

12J只能：

```text
emit capacity facts / recommendations / safety signal
```

10D负责 restriction authority。

---

# 140. Existing Positions

Capacity pressure：

```text
does not force liquidation
```

---

# 141. Recovery Work

尽量保持：

```text
Order Recovery
Account Reconciliation
```

继续运行。

如果 DB本身无法安全持久化：

进入更强 operational safety状态。

---

# 142. No Auto Re-Arm

容量恢复：

```text
alert RECOVERED
```

不自动：

```text
Live ENABLED
```

---

# 143. Research Isolation

12H Research worker获得 job后，数据库前仍要：

```text
DatabaseWorkloadAdmission(RESEARCH)
```

双层保护。

---

# 144. Maintenance Isolation

同理：

```text
DatabaseWorkloadAdmission(MAINTENANCE)
```

---

# 145. Query Cancellation

若 Research query timeout：

```text
cancel statement
```

domain research run可：

```text
FAILED/INDETERMINATE
```

不影响 Live。

---

# 146. Live Query Timeout

如果关键 transaction超时：

```text
fail closed
```

并由上层：

```text
Order Recovery / reconciliation / incident
```

处理。

---

# 147. Transaction Isolation

V1默认：

```text
READ COMMITTED
```

除非具体 use case明确更强需求。

---

# 148. Do Not Globally Use SERIALIZABLE

会增加：

```text
serialization failures
complexity
```

---

# 149. Per-Use-Case Isolation

如需要：

```text
explicit transaction configuration
```

并测试。

---

# 150. `SELECT ... FOR UPDATE`

只在：

```text
需要悲观串行化的短事务
```

使用。

---

# 151. Do Not Lock Rows During Network Call

再次固定。

---

# 152. Portfolio Admission

资金/Position slot reservation必须：

```text
short transactional lock
```

---

# 153. Risk Counter Admission

与资本 reservation：

```text
consistent lock order
```

---

# 154. Unique Constraints

并发幂等最终防线：

```text
database unique constraints
```

---

# 155. Upsert

只有语义明确时使用：

```text
INSERT ... ON CONFLICT ...
```

---

# 156. No Blind Upsert For Immutable Facts

例如 Fill：

重复可：

```text
detect same identity + same content
```

如果 content冲突：

```text
incident/reconciliation
```

不能覆盖旧 Fill。

---

# 157. Market Kline Upsert

遵 03D：

```text
idempotent revision/source rules
```

不能为了性能：

```text
last-write-wins arbitrary
```

---

# 158. Batch Insert

Research/materialization可：

```text
bounded batch
```

---

# 159. JDBC Batch Size

配置化并测量，

不硬编码超大值。

---

# 160. Copy

PostgreSQL `COPY` 可未来用于大离线导入。

V1不要求。

如果实现：

```text
research/maintenance only
```

不能绕 validation/transaction lineage。

---

# 161. Table Growth Snapshot

```text
TableGrowthSnapshot
├── tableName
├── observedAt
├── rowEstimate
├── totalBytes
├── tableBytes
├── indexBytes
├── toastBytes
├── deadTupleEstimate
└── snapshotHash
```

---

# 162. Largest Object Catalog

Capacity UI至少展示：

```text
Top N tables
Top N indexes
```

---

# 163. No Unbounded `pg_*` Admin Query

collector query本身要：

```text
bounded
```

---

# 164. Database Statistics Collector

定时：

```text
OPERATIONAL workload
```

低频执行。

---

# 165. Stats Collector Failure

不影响 core trading。

但：

```text
CapacitySnapshot INDETERMINATE
```

并告警。

---

# 166. Slow Query Evidence

```text
SlowQueryEvidence
├── operationId
├── workloadClass
├── duration
├── rows
├── timeout
├── lockWait nullable
├── observedAt
├── correlationId nullable
└── evidenceHash
```

---

# 167. No Raw Literal SQL In Evidence

可以保留：

```text
normalized SQL template
```

仅 operator权限可见。

---

# 168. Slow Query Log Threshold

按 workload配置。

---

# 169. Database Metrics

至少：

```text
qsp_db_operations_total{workload,operation_group,result}
qsp_db_operation_duration_seconds{workload,operation_group}
qsp_db_admission_wait_seconds{workload}
qsp_db_admission_rejected_total{workload}
qsp_db_pool_active
qsp_db_pool_idle
qsp_db_pool_pending
qsp_db_pool_acquire_seconds
qsp_db_transaction_duration_seconds{workload}
qsp_db_statement_timeout_total{workload}
qsp_db_lock_timeout_total{workload}
qsp_db_deadlock_total{operation_group}
qsp_db_serialization_failure_total{operation_group}
qsp_db_retry_total{operation_group,result}
qsp_db_long_transactions
qsp_db_idle_in_transaction
qsp_db_database_size_bytes
qsp_db_table_size_bytes{table_group}
qsp_db_index_size_bytes{table_group}
qsp_db_dead_tuples{table_group}
qsp_db_temp_bytes_total
qsp_db_wal_bytes_rate
qsp_db_wal_archive_lag_seconds
qsp_db_capacity_pressure{level}
```

---

# 170. Metric Cardinality

禁止：

```text
raw SQL
query hash per literal
table arbitrary user input
transaction id
order id
strategy version id
```

---

# 171. Table Group

使用 bounded：

```text
MARKET
TRADING
RESEARCH
AUDIT
JOBS
OTHER
```

如果确需 table级：

仅固定 catalog。

---

# 172. Database Alerts

至少：

```text
DATABASE_UNAVAILABLE
DATABASE_POOL_SATURATED
DATABASE_CONNECTION_HEADROOM_LOW
DATABASE_QUERY_TIMEOUT_HIGH
DATABASE_LOCK_TIMEOUT_HIGH
DATABASE_DEADLOCK_SPIKE
DATABASE_LONG_TRANSACTION
DATABASE_IDLE_IN_TRANSACTION
DATABASE_DISK_LOW
DATABASE_CAPACITY_FORECAST_LOW
DATABASE_WAL_RATE_HIGH
DATABASE_WAL_ARCHIVE_LAG
DATABASE_TEMP_FILE_SPIKE
DATABASE_BLOAT_HIGH
DATABASE_AUTOVACUUM_STALE
DATABASE_CRITICAL_QUERY_PLAN_REGRESSION
DATABASE_RESEARCH_PRESSURE_HIGH
REDIS_MEMORY_PRESSURE
REDIS_EVICTION_SPIKE
```

---

# 173. Slow Query Alert

单次慢 query不一定 incident。

基于：

```text
frequency
criticality
age
```

分级。

---

# 174. Critical Query Timeout

LIVE_CRITICAL重复 timeout：

```text
SEV1/SEV2 candidate
```

由 12D policy。

---

# 175. Capacity Incident

若：

```text
CRITICAL disk/headroom
```

创建：

```text
CAPACITY Incident
```

---

# 176. Database Health

12D `DATABASE` health扩展：

```text
connectivity
pool
capacity
locks
WAL
autovacuum
critical-query health
```

---

# 177. Database Health ≠ Live Ready

但：

```text
UNHEALTHY persistence safety
```

可影响 LiveReadiness。

---

# 178. Capacity Planning

至少周期生成：

```text
DatabaseCapacitySnapshot
CapacityForecast
```

---

# 179. Capacity Review

生产运营至少可以看到：

```text
current DB size
daily/weekly growth
free disk
largest tables/indexes
WAL rate
archive backlog
purge backlog
backup size/time
forecast horizon
```

---

# 180. Capacity Expansion Plan

不是 12J自动执行。

由：

```text
ChangeRequest / infrastructure operation
```

完成。

---

# 181. Capacity Change Examples

```text
increase disk
increase memory
tune PostgreSQL
increase pool safely
archive historical data
partition selected table
add/drop index
```

都需要：

```text
evidence + change governance
```

---

# 182. No Auto Scale

V1不自动：

```text
resize disk
change max_connections
change shared_buffers
```

---

# 183. PostgreSQL Server Configuration

12J可验证/记录关键参数：

```text
max_connections
shared_buffers
work_mem
maintenance_work_mem
effective_cache_size
wal settings
autovacuum
statement/idle transaction timeout
```

但不把通用“最佳值”写死。

---

# 184. Server Config Snapshot

```text
PostgresRuntimeConfigSnapshot
```

只存：

```text
safe non-secret settings
```

用于 incident/deployment evidence。

---

# 185. No `ALTER SYSTEM` From App

永久禁止。

---

# 186. DBA Change

走：

```text
12E Change Management
```

---

# 187. Migration Capacity Preflight

12E migration前必须检查：

```text
free disk/headroom
WAL burst allowance
table size
index size estimate
lock risk
expected rewrite
connection capacity
backup freshness
```

---

# 188. Rewrite Migration

如果 migration会 rewrite大表：

```text
HIGH/CRITICAL change
```

---

# 189. Add Column

PostgreSQL现代版本某些 default可避免 rewrite，

但不能假设所有 migration都无成本。

---

# 190. Index Build Space

计划必须考虑：

```text
index target size
temporary space
WAL
```

---

# 191. Migration Timeout

DDL timeout需要：

```text
explicit lock timeout
```

避免等待无限锁。

---

# 192. Migration Lock Wait

失败：

```text
abort migration step
```

而不是长时间阻塞 Live。

---

# 193. Retention / Purge Capacity

12F purge之前检查：

```text
DB pressure
WAL pressure
maintenance admission
```

---

# 194. Purge Batching

继续：

```text
bounded rows/transaction
```

并观察：

```text
WAL / dead tuples / vacuum
```

---

# 195. Archive Selection

大范围读取：

```text
stream
ordered by retention anchor/key
```

---

# 196. Backup Interaction

12C backup时间、大小必须进入容量评估。

---

# 197. Local Backup Staging

如果 backup先写本地磁盘：

必须计入：

```text
temporary storage headroom
```

---

# 198. PITR WAL

WAL archive积压可同时占：

```text
local pg_wal
```

因此 capacity alert必须考虑。

---

# 199. Restore Capacity

恢复目标需要：

```text
database bytes
index growth
WAL replay
temp headroom
```

---

# 200. DR Capacity

12C Drill应验证：

```text
target environment has enough capacity
```

---

# 201. Redis Role

Redis只用于：

```text
rebuildable cache
runtime optimization
ephemeral projection
```

---

# 202. Redis Forbidden Authority

不能成为：

```text
Order source
Fill source
Position source
CapitalReservation source
RiskPolicy source
Job durable queue source
API idempotency source
Config source
Audit source
```

---

# 203. Redis Capacity Policy

```text
RedisCapacityPolicy
├── maxMemoryExpected
├── warningMemoryRate
├── criticalMemoryRate
├── evictionPolicyExpected
├── maxEvictionRate
├── maxConnectionUsage
├── keyspacePolicy
└── policyHash
```

---

# 204. Redis Eviction

因为数据可重建：

```text
eviction is correctness-safe
```

但可能：

```text
performance degradation
```

---

# 205. Redis Eviction Policy

部署必须显式配置并验证。

不由应用自动：

```text
CONFIG SET
```

---

# 206. Redis Memory Pressure

优先：

```text
degrade cache hit
rebuild
alert
```

不能：

```text
change authoritative business facts
```

---

# 207. Redis Loss

12C/10F已要求：

```text
Redis loss drill
```

12J补充：

```text
cache rebuild must be bounded and not stampede PostgreSQL
```

---

# 208. Cache Stampede Protection

可采用：

```text
single-flight
bounded rebuild
short jittered TTL where appropriate
```

但不能造成业务正确性依赖。

---

# 209. Cache Aside

推荐：

```text
read PostgreSQL
→ fill Redis
```

---

# 210. Cache Invalidation

业务 commit后：

```text
invalidate/update cache
```

失败：

```text
eventual rebuild
```

不得回滚 authoritative transaction。

---

# 211. No Write-Behind For Financial Facts

禁止：

```text
Redis first
→ later PostgreSQL
```

用于 Order/Fill/Portfolio等。

---

# 212. Redis TTL

所有非永久 cache：

```text
explicit TTL
```

或明确 lifecycle。

---

# 213. Unbounded Key Growth

禁止。

---

# 214. Redis Key Namespace

统一：

```text
qsp:<area>:<purpose>:...
```

---

# 215. High-Cardinality Runtime Keys

必须：

```text
TTL / bounded lifecycle
```

---

# 216. Redis Health

至少：

```text
memory
connections
evictions
expired keys
hit/miss
latency
key count
```

---

# 217. Cache Hit Rate

是：

```text
performance metric
```

不是 correctness metric。

---

# 218. Redis Outage

核心 QSP：

```text
must continue from PostgreSQL where feasible
```

可能：

```text
DEGRADED
```

---

# 219. Redis Outage Protection

如果 fallback导致 PostgreSQL load升高：

```text
Research/Maintenance throttle
```

保护 Live。

---

# 220. Frontend

新增/扩展：

```text
System / Database
System / Capacity
System / Query Performance
System / Cache
```

---

# 221. Database Overview

展示：

```text
PostgreSQL health
pool active/max/pending
DB size
free disk
capacity pressure
WAL rate/archive lag
long transaction count
deadlock rate
autovacuum status
largest tables/indexes
```

---

# 222. Query Performance Page

展示 bounded operation catalog：

```text
operationId
workloadClass
p50/p95/p99 if available
timeout count
rows
slow count
last slow evidence
plan status
```

---

# 223. No Raw SQL Default

operator可在高权限 detail查看：

```text
normalized SQL template
```

不含 literal。

---

# 224. Capacity Page

展示：

```text
snapshot history
growth
forecast
warning/high/critical thresholds
days-to-threshold estimate
confidence
limitations
```

---

# 225. Forecast UI

必须写：

```text
Estimate, not guarantee
```

---

# 226. Maintenance Recommendations

可显示：

```text
archive backlog
purge backlog
bloat warning
index candidate evidence
```

---

# 227. No “Optimize Automatically” Button

---

# 228. No “Create Index” From AI Suggestion

索引变更走：

```text
12E Change + Flyway
```

---

# 229. Redis Page

展示：

```text
memory
evictions
connections
latency
hit/miss
key count
rebuild pressure
```

---

# 230. SSE

可推送：

```text
DatabaseHealthUpdated
DatabaseCapacityUpdated
DatabasePressureChanged
RedisHealthUpdated
```

低频 projection。

---

# 231. Public API

建议：

```text
GetDatabaseHealthQuery
GetConnectionPoolHealthQuery
ListDatabaseOperationsQuery
GetDatabaseOperationStatsQuery
GetSlowQueryEvidenceQuery
GetIndexCatalogQuery
GetQueryPlanEvidenceQuery
GetDatabaseCapacitySnapshotQuery
ListDatabaseCapacityHistoryQuery
GetDatabaseCapacityForecastQuery
GetRedisHealthQuery
```

---

# 232. No Raw SQL API

永久禁止：

```text
POST /api/db/query
```

---

# 233. No EXPLAIN Arbitrary SQL API

---

# 234. Plan Capture

仅：

```text
registered operationId
```

---

# 235. RBAC

向 12A 增加：

```text
DATABASE_PERFORMANCE_READ
DATABASE_CAPACITY_READ
DATABASE_PLAN_READ
DATABASE_MAINTENANCE_MANAGE
DATABASE_CAPACITY_POLICY_MANAGE
REDIS_HEALTH_READ
```

---

# 236. Human-Only

至少：

```text
DATABASE_MAINTENANCE_MANAGE
DATABASE_CAPACITY_POLICY_MANAGE
```

生产必须 HUMAN。

---

# 237. AI Boundary

AI可以：

```text
summarize slow-query evidence
suggest index candidate
suggest retention/capacity investigation
```

不能：

```text
execute SQL
create/drop index
VACUUM FULL
REINDEX
ALTER SYSTEM
change pool size production
change PostgreSQL config
```

---

# 238. SYSTEM Collector

可：

```text
collect stats
generate capacity snapshot
generate forecast
detect pressure
```

不能：

```text
alter DB settings
```

---

# 239. Capacity Policy Change

走：

```text
12G ConfigChangeSet
```

如只是 threshold。

涉及 PostgreSQL server config：

```text
12E ChangeRequest
```

---

# 240. Database Maintenance

正式：

```text
DatabaseMaintenancePlan
├── planId
├── operationType
├── targetObjects
├── reason
├── expectedLockImpact
├── expectedWalImpact
├── expectedStorageImpact
├── prerequisites
├── rollbackOrRecoveryPlan
├── changeRequestRef
└── planHash
```

---

# 241. Maintenance Operation Type

```text
ANALYZE
VACUUM
VACUUM_FULL
REINDEX
REINDEX_CONCURRENTLY
INDEX_CREATE
INDEX_DROP
TABLE_REWRITE
OTHER_GOVERNED
```

---

# 242. Routine VACUUM

通常：

```text
autovacuum authority
```

手工 VACUUM仅：

```text
evidence-based
```

---

# 243. VACUUM FULL

```text
HIGH/CRITICAL maintenance
```

不能自动。

---

# 244. Index Drop

必须证明：

```text
no required operation depends on it
```

---

# 245. Index Candidate

自动 telemetry/AI最多创建：

```text
IndexCandidateEvidence
```

---

# 246. Index Candidate Evidence

```text
operationIds
observedSlowEvidence
candidateDefinition
expectedBenefit
writeCostConsideration
storageEstimate
status
```

状态：

```text
PROPOSED
REVIEWED
REJECTED
MATERIALIZED_AS_MIGRATION
```

---

# 247. No Auto Materialization

Human/engineer review后：

```text
Flyway migration
```

---

# 248. Capacity Persistence

建议：

```text
db_capacity_snapshot
db_capacity_forecast
db_query_slow_evidence
db_query_plan_evidence
db_index_candidate
db_maintenance_plan
db_capacity_audit
```

---

# 249. High-Frequency Metrics

不写业务 PostgreSQL。

由 metrics backend保存。

---

# 250. Snapshot Frequency

CapacitySnapshot低频：

```text
hourly/daily configurable
```

---

# 251. No Minute-Level Full Catalog Scan

---

# 252. Retention

12F：

```text
capacity snapshots
plan evidence
maintenance records
```

按 operational/governance政策。

---

# 253. Production Acceptance Integration

10F新增：

```text
DB connectivity healthy
Hikari pool policy valid
connection headroom valid
no critical long transaction
no blocking migration
critical indexes present
critical query-plan checks PASS
autovacuum enabled
capacity pressure not CRITICAL
free disk/headroom sufficient
WAL archive healthy
Redis loss/rebuild drill valid
Redis not authoritative
```

---

# 254. Deployment Integration

12E pre-deployment：

```text
capacity snapshot fresh
migration headroom sufficient
pool/connection headroom
lock risk acceptable
WAL/disk headroom
```

---

# 255. Post-Deployment

验证：

```text
critical operation latency
pool
deadlocks
query plan
schema/index presence
capacity pressure
```

---

# 256. Release Regression

若新 release导致：

```text
critical query latency regression
```

可以：

```text
Incident / rollback recommendation
```

但不自动 rollback。

---

# 257. Database Change Drift

如果生产 index/schema与 Flyway预期不一致：

```text
schema drift
```

必须告警。

---

# 258. No Manual Production DDL

默认禁止：

```text
psql CREATE INDEX ...
```

绕过 Flyway/Change。

---

# 259. Emergency DDL

如必须：

```text
Human
Incident
Change record
post-hoc Flyway reconciliation
```

仍不可静默。

---

# 260. Backup / Restore Query Performance

恢复验证 query：

```text
bounded
indexed
```

避免恢复后立刻跑全库昂贵统计。

---

# 261. Disaster Recovery

新环境恢复后先建立：

```text
CapacitySnapshot
```

再评估 cutover。

---

# 262. RTO Relation

数据库大小增长会影响：

```text
backup duration
restore duration
reconciliation duration
```

Capacity Planning必须把这些趋势反馈给 12C。

---

# 263. RPO Relation

WAL archive lag会影响：

```text
PITR RPO
```

需要 12D alert。

---

# 264. Capacity Review Evidence

可输出：

```text
DatabaseCapacityReview
├── reviewAt
├── snapshotRef
├── forecastRef
├── backupTrendRef
├── restoreTrendRef
├── retentionBacklogRef
├── recommendations
└── reviewHash
```

---

# 265. Recommendation

只：

```text
human-reviewable
```

不自动执行。

---

# 266. Runbooks

Codex 必须生成：

```text
docs/runbooks/DATABASE-PERFORMANCE.md
docs/runbooks/DATABASE-CAPACITY-PRESSURE.md
docs/runbooks/DATABASE-LOCK-DEADLOCK.md
docs/runbooks/QUERY-PLAN-REGRESSION.md
docs/runbooks/POSTGRES-MAINTENANCE.md
docs/runbooks/REDIS-CAPACITY-AND-RECOVERY.md
```

---

# 267. DATABASE-PERFORMANCE Runbook

至少：

```text
check workload class
pool saturation
slow operation IDs
statement timeout
lock wait
deadlocks
long transactions
temp files
autovacuum
index requirements
query plan evidence
```

---

# 268. DATABASE-CAPACITY-PRESSURE

至少：

```text
current DB size
free disk/headroom
WAL/archive lag
largest objects
growth rate
forecast confidence
archive/purge backlog
pause Research/Maintenance
when to request ENTRY_BLOCK
why recovery does not auto re-arm Live
```

---

# 269. DATABASE-LOCK-DEADLOCK

至少：

```text
identify blockers/waiters
operation IDs
transaction age
lock order
safe cancellation
deadlock evidence
bounded retry rules
never retry external side effect
```

---

# 270. QUERY-PLAN-REGRESSION

至少：

```text
operationId
schema version
dataset profile
baseline plan
candidate plan
statistics freshness
index presence
EXPLAIN safety
migration/index change process
```

---

# 271. POSTGRES-MAINTENANCE

至少：

```text
ANALYZE
VACUUM
VACUUM FULL
REINDEX
index build/drop
WAL/storage checks
maintenance window
ChangeRequest
```

---

# 272. REDIS-CAPACITY-AND-RECOVERY

至少：

```text
memory pressure
evictions
connections
latency
cache rebuild
PostgreSQL fallback pressure
Redis loss
no authoritative data
```

---

# 273. Implementation Tasks

## Task 1 — Workload Model

实现：

```text
DatabaseWorkloadClass
DatabaseOperationDescriptor
DatabaseOperationRegistry
```

## Task 2 — Admission

实现：

```text
DatabaseWorkloadAdmission
bounded permits
queue wait
Research/Maintenance throttling
```

## Task 3 — Hikari Policy

实现：

```text
bounded pool
health
headroom validation
Micrometer
```

## Task 4 — jOOQ Listener

实现：

```text
operationId
duration
rows
timeout
safe normalized metadata
```

## Task 5 — Query/Transaction Budgets

实现：

```text
statement timeout
lock timeout
transaction duration
```

## Task 6 — Safe DB Retry

实现 allowlisted SQLSTATE + operation safety class。

## Task 7 — Lock Order

为 Trading/Portfolio/Risk关键 transaction文档化并测试。

## Task 8 — Index Catalog

实现 critical index registry/verification。

## Task 9 — Query Plan Evidence

实现 registered operation plan capture。

## Task 10 — Plan Regression

为 critical queries实现 CI comparison。

## Task 11 — Autovacuum/Bloat/WAL

实现 collector + metrics。

## Task 12 — Capacity Snapshot

实现：

```text
DB/table/index size
free disk
pool
WAL
bloat
backlog
```

## Task 13 — Capacity Forecast

实现简单可解释版本。

## Task 14 — Pressure Classification

实现：

```text
NORMAL/WARNING/HIGH/CRITICAL/UNKNOWN
```

## Task 15 — Safety Integration

HIGH/CRITICAL先 throttle Research/Maintenance，

必要时通过 12D/10D请求 reduce-only restriction。

## Task 16 — Migration Integration

为 12E提供：

```text
headroom
lock
WAL
table/index size evidence
```

## Task 17 — Retention Integration

为 12F提供 Maintenance DB admission/WAL budget。

## Task 18 — Backup/DR Integration

为 12C提供：

```text
DB size
WAL lag
restore capacity evidence
```

## Task 19 — Redis Capacity

实现：

```text
RedisCapacityPolicy
health
eviction monitoring
bounded rebuild
```

## Task 20 — Frontend

实现 Database/Capacity/Query/Cache页面。

## Task 21 — RBAC

扩展 12A。

## Task 22 — Observability

实现 metrics/alerts/health。

## Task 23 — Persistence

Flyway + jOOQ实现低频 governance/evidence tables。

## Task 24 — Runbooks

生成第 266 节全部文件。

## Task 25 — Tests

完成全部 test matrix。

---

# 274. Required Critical Query Catalog

至少纳入 CI/performance验证：

```text
market.kline.findByIdentity
market.kline.listClosedRange
market.kline.findLatestClosed

trading.order.findByClientOrderId
trading.order.findRecoverable
trading.fill.findByExchangeIdentity
trading.fill.listByOrder

portfolio.position.findActiveByPortfolio
portfolio.position.lockById
portfolio.position.listSellable

account.reconciliation.findLatest
risk.snapshot.findLatestReady

jobs.claimEligible
jobs.findExpiredLease

api.idempotency.reserve/find
api.cursor history queries for Orders/Fills/Decisions/Incidents

strategy.evaluation.findByEvaluationKey

historical.dataset.streamKlines

retention.findArchiveCandidates
```

---

# 275. Query Performance Test Dataset

必须包含足够规模 synthetic data：

```text
MarketKline
Orders/Fills
Positions
Jobs
Audit
Research results
```

避免在：

```text
10 rows
```

上证明“索引有效”。

---

# 276. Exact Scale

测试数据量：

```text
configurable profile
```

例如：

```text
SMALL_CI
PERFORMANCE_CI
LOCAL_LARGE
```

不要在 unit CI硬塞生产级亿行。

---

# 277. Performance CI

至少 critical query：

```text
correct result
bounded latency budget appropriate to CI environment
expected index availability
no unbounded scan for known large-table query
```

---

# 278. Latency Assertion

避免过度严格 wall-clock。

使用：

```text
generous threshold + plan evidence
```

---

# 279. Integration Tests

必须覆盖：

```text
pool saturation
admission isolation
statement timeout
lock timeout
deadlock
safe DB retry
external mutation non-retry
cursor pagination indexes
critical unique constraints
query plan capture
capacity snapshot
forecast insufficient sample
pressure classification
Redis loss/rebuild
```

---

# 280. Test — Research Saturation

大量 RESEARCH DB work：

```text
LIVE_CRITICAL permit remains available
```

---

# 281. Test — Maintenance Saturation

同理。

---

# 282. Test — Pool Exhaustion

返回 typed failure/alert，

不自动扩大 pool。

---

# 283. Test — External Network In Transaction

architecture test。

---

# 284. Test — Deadlock Internal Idempotent

bounded retry。

---

# 285. Test — Deadlock External Side Effect

no generic retry。

---

# 286. Test — Serialization Failure

仅 safe operation retry。

---

# 287. Test — Lock Timeout

bounded failure。

---

# 288. Test — Long Transaction

metric/alert。

---

# 289. Test — Idle Transaction

detected。

---

# 290. Test — Physical Order

query without ORDER BY不允许作为 ordered contract。

---

# 291. Test — Cursor Tie Breaker

stable no duplicates。

---

# 292. Test — Large Offset

critical history endpoint不使用。

---

# 293. Test — No Giant Count

history cursor endpoint不做 total count。

---

# 294. Test — N+1

query count bounded。

---

# 295. Test — JSONB Critical Filter

frequent filter字段有 typed/indexed path。

---

# 296. Test — Fill Immutable Conflict

duplicate identity different content：

```text
reject/inconsistency
```

不 overwrite。

---

# 297. Test — Critical Index Presence

Flyway schema验证。

---

# 298. Test — Duplicate Index Candidate

detected/warned。

---

# 299. Test — Plan Regression

synthetic large dataset捕获 unexpected seq scan。

---

# 300. Test — Production EXPLAIN ANALYZE

API/automation无任意执行入口。

---

# 301. Test — Autovacuum Enabled

production acceptance validator。

---

# 302. Test — VACUUM FULL

无automatic path。

---

# 303. Test — ALTER SYSTEM

application path不存在。

---

# 304. Test — Capacity Missing Disk Metric

status not READY/NORMAL。

---

# 305. Test — Forecast Low Sample

INDETERMINATE。

---

# 306. Test — Forecast Volatile

confidence VOLATILE。

---

# 307. Test — Threshold Config

无硬编码 production percentage。

---

# 308. Test — HIGH Pressure

Research/Maintenance throttled first。

---

# 309. Test — CRITICAL Pressure

10D restriction requested through public contract。

---

# 310. Test — Capacity Recovery

does not auto re-arm Live。

---

# 311. Test — No Forced Liquidation

capacity pressure不创建 SELL。

---

# 312. Test — WAL Spike On Purge

maintenance throttle可触发。

---

# 313. Test — Migration Headroom

insufficient → preflight fail。

---

# 314. Test — Redis As Authority

architecture tests fail if financial repository depends on Redis only。

---

# 315. Test — Redis Loss

core facts remain correct。

---

# 316. Test — Cache Stampede

bounded PostgreSQL rebuild concurrency。

---

# 317. Test — Write Behind Financial

architecture path absent。

---

# 318. Test — Redis Key TTL

ephemeral high-cardinality keys bounded。

---

# 319. Test — Redis Pressure

performance degraded, correctness intact。

---

# 320. Test — Metrics Cardinality

no raw SQL/id tags。

---

# 321. Test — Runbook Validation

required files/sections存在。

---

# 322. Architecture Tests

必须断言：

```text
domain modules do not use Redis as authoritative financial repository
Trading external gateway calls are not made inside DB transaction
database retry infrastructure cannot retry Exchange side-effect operation
StrategyRuntime semantics do not depend on query plan/index choice
controllers do not expose arbitrary SQL/EXPLAIN endpoints
application does not execute ALTER SYSTEM
application does not auto execute VACUUM FULL
AI module has no direct DDL execution capability
Research database workloads pass through workload admission
Maintenance workloads pass through workload admission
Redis is not Job/API-idempotency/Config/Audit authority
```

---

# 323. PostgreSQL Testcontainers

必须使用 PostgreSQL 18-compatible Testcontainers 覆盖：

```text
critical indexes
constraints
SKIP LOCKED
lock timeout
deadlock
serialization failure
statement timeout
streaming range read
cursor pagination
capacity catalog queries
autovacuum/stat views where available
query plans
migration index behavior
```

---

# 324. Lock/Deadlock Integration Test

两个 transaction按反序锁资源，

确认：

```text
deadlock detected
typed SQLSTATE
safe retry policy
```

然后确认正式业务 lock order不会复现。

---

# 325. External-Side-Effect Retry Simulation

模拟：

```text
DB local state commit
→ external side effect
→ later DB deadlock/failure
```

必须证明 generic transaction wrapper不会：

```text
repeat external call
```

---

# 326. Capacity Integration Test

创建 synthetic growth snapshots：

```text
steady
low sample
volatile
step change
```

验证 forecast semantics。

---

# 327. Redis Integration Test

使用 Redis 8-compatible container覆盖：

```text
cache read/write
TTL
eviction-aware behavior
loss/restart
rebuild
stampede limiter
```

---

# 328. Performance Requirements

12J 自身 collector不能成为性能问题。

要求：

```text
bounded catalog queries
low-frequency capacity collection
no per-request pg_catalog scan
no per-query EXPLAIN
no raw SQL metrics labels
no full-table size scan through business rows
```

---

# 329. jOOQ ExecuteListener Overhead

只记录：

```text
start/end
operationId
row count when cheap
failure class
```

不默认：

```text
format full SQL with bind values
```

---

# 330. Bind Values

生产日志默认：

```text
not logged
```

---

# 331. Slow Query Detail

高权限诊断可：

```text
normalized SQL
```

不含 bind literal。

---

# 332. Query Sampling

若 telemetry量太大：

```text
slow queries always
normal queries sampled/aggregated
```

但 metrics counters保持正确。

---

# 333. Capacity Collector Schedule

走 12H：

```text
OPERATIONAL
```

Job/Schedule。

---

# 334. Capacity Forecast Job

同样：

```text
OPERATIONAL
```

且可在压力时延后。

---

# 335. Maintenance Job Priority

Bloat inspection/index candidate scan：

```text
MAINTENANCE
```

---

# 336. No Heavy Collector During Incident

SEV1 DB incident时：

```text
pause optional heavy diagnostics
```

保留轻量 health。

---

# 337. API Idempotency Table

12I表高写入时要观察：

```text
expiry
index size
bloat
```

12F负责 retention。

---

# 338. Job Table

12H同理：

```text
terminal job retention
partial indexes
bloat
```

---

# 339. Partial Index

对 Job queue等可以考虑：

```text
WHERE status IN (...)
```

的 partial index。

必须有：

```text
measured plan evidence
```

---

# 340. Active Position Index

可按状态：

```text
partial index
```

如果查询模式证明有价值。

---

# 341. Kline Partitioning

V1：

```text
not mandatory
```

---

# 342. When To Consider Partitioning

当：

```text
table size
retention
vacuum
archive
query planning
```

证据显示单表成为瓶颈。

---

# 343. Partitioning Is Schema Change

必须：

```text
new formal migration/change plan
```

---

# 344. No Premature Partition Explosion

不要：

```text
per day × symbol
```

产生大量 partitions。

---

# 345. Candidate Partition Strategy

未来 Market Kline可评估：

```text
time range monthly
```

但本规格不要求实施。

---

# 346. Research Materialization

HistoricalDataset materialized表应：

```text
ordered key/index
stream-friendly
```

---

# 347. Research Result Tables

不要为所有 metric字段建 index。

只对：

```text
actual query/filter
```

建立。

---

# 348. Audit Table

append-heavy。

查询：

```text
occurredAt + actor/action
```

按实际页面设计 index。

---

# 349. Incident Table

active incident查询可用：

```text
status/severity
```

支持 index。

---

# 350. Data Lifecycle Tables

archive/purge candidate anchor：

必须有：

```text
retention anchor index
```

---

# 351. Capacity Audit

至少记录：

```text
CAPACITY_POLICY_CHANGED
DATABASE_MAINTENANCE_PLAN_CREATED
DATABASE_MAINTENANCE_EXECUTED
INDEX_CANDIDATE_REVIEWED
CAPACITY_PROTECTION_REQUESTED
```

---

# 352. Maintenance Audit Actor

复用：

```text
AuditActorSnapshot
```

---

# 353. System Actors

建议：

```text
SYSTEM_DB_CAPACITY_COLLECTOR
SYSTEM_DB_PERFORMANCE_COLLECTOR
SYSTEM_DB_PRESSURE_DETECTOR
SYSTEM_REDIS_HEALTH_COLLECTOR
```

---

# 354. No DDL Capability

这些 SYSTEM actor：

```text
read-only stats / emit facts
```

---

# 355. Frontend Safety

数据库页面永久没有：

```text
Run SQL
ALTER SYSTEM
VACUUM FULL Now
Drop Index
Kill Connection
```

通用按钮。

---

# 356. Operator Action

需要 maintenance时：

```text
Create Change / Open Runbook
```

而不是直接执行。

---

# 357. Connection Termination

如果未来需要 kill backend：

属于：

```text
dedicated emergency DBA operation
```

V1不提供 Web UI。

---

# 358. Query Cancellation

应用可取消自己超时 statement。

不提供：

```text
arbitrary pg_cancel_backend(pid)
```

API。

---

# 359. Production Security

pg_stat views访问账号权限遵循：

```text
least privilege
```

---

# 360. Database Credential

由 12B SecretProvider管理。

不进：

```text
capacity snapshots
logs
query evidence
```

---

# 361. DB URL

safe metadata可显示：

```text
host alias / database identity
```

但不显示 credential。

---

# 362. Environment Guard

12E database environment identity仍必须匹配。

---

# 363. Capacity Snapshot Hash

canonical，

不含：

```text
volatile collector request id
```

---

# 364. Forecast Version

必须记录：

```text
forecastMethodVersion
```

---

# 365. Future Method Change

新方法：

```text
new version
```

不重写历史 Forecast。

---

# 366. Capacity Policy Version

ACTIVE policy immutable。

变更：

```text
new version / 12G governed config
```

---

# 367. Suggested Persistence Semantics

Capacity snapshot：

```text
append-only
```

Forecast：

```text
append-only
```

MaintenancePlan：

```text
approved后 immutable
```

---

# 368. No Financial Data Duplication

Capacity tables不复制：

```text
Order/Fill/PnL payload
```

---

# 369. Query Evidence Retention

Slow evidence只保留：

```text
safe operational metadata
```

由 12F管理。

---

# 370. Production Runbook Acceptance

每个 Runbook必须回答：

```text
What is authoritative?
What can be safely throttled first?
Which workload must remain available?
When is retry safe?
When is retry forbidden?
Which maintenance operation can block?
Which action needs ChangeRequest?
How does capacity pressure affect Live?
Why does recovery not re-arm automatically?
```

---

# 371. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Workload Governance:
- classes:
- operation registry:
- admission:
- priorities:
- Research/Maintenance isolation:

Connection Pool:
- Hikari policy:
- headroom:
- acquire timeout:
- saturation health:

Query / Transaction Budgets:
- statement timeout:
- lock timeout:
- long transaction:
- idle-in-transaction:
- streaming:

Database Retry:
- SQLSTATE allowlist:
- safety classes:
- bounded retry:
- external-side-effect prohibition:

Locking:
- lock order:
- deadlock evidence:
- transaction boundaries:

Queries:
- stable operation IDs:
- cursor pagination:
- N+1 prevention:
- JSONB rules:
- batch rules:

Indexes:
- catalog:
- critical indexes:
- duplicate/over-index checks:
- migration governance:

Query Plans:
- evidence:
- CI regression:
- production safety:
- pg_stat_statements integration:

Vacuum / Bloat / WAL:
- autovacuum:
- bloat:
- temp files:
- WAL:
- maintenance boundaries:

Capacity:
- snapshots:
- thresholds:
- forecast:
- confidence:
- storage headroom:
- pressure levels:

Safety:
- Research throttling:
- Maintenance throttling:
- 12D/10D integration:
- no auto re-arm:
- no forced liquidation:

Migration / Retention / DR:
- migration preflight:
- purge WAL budget:
- backup/restore capacity:
- RPO/RTO feedback:

Redis:
- capacity policy:
- memory/eviction:
- TTL:
- rebuild:
- stampede protection:
- no authority:

RBAC:
- permissions:
- Human-only:
- AI/SYSTEM boundaries:

Persistence:
- ...

Frontend:
- ...

Observability:
- metrics:
- alerts:
- health:

Runbooks:
- DATABASE-PERFORMANCE.md
- DATABASE-CAPACITY-PRESSURE.md
- DATABASE-LOCK-DEADLOCK.md
- QUERY-PLAN-REGRESSION.md
- POSTGRES-MAINTENANCE.md
- REDIS-CAPACITY-AND-RECOVERY.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- read replicas
- sharding
- multi-primary
- automatic scaling
- AI auto-indexing
- automatic PostgreSQL tuning
- TimescaleDB/Citus
- automatic partition management
- custom SQL proxy
- database failover cluster
- multiple physical application pools

TODO:
- ...

Blockers:
- ...
```

---

# 372. Acceptance Criteria

完成后必须满足：

1. Performance ≠ Correctness。
2. Fast Query ≠ Correct Query。
3. Index ≠ Business State。
4. Query Plan ≠ Business Contract。
5. DB Health ≠ Live Readiness。
6. Connection Pool ≠ Transaction Boundary。
7. Statement Timeout ≠ Safe Retry。
8. Deadlock Retry ≠ External Side-Effect Retry。
9. DB Retry ≠ Order Retry。
10. Capacity Forecast ≠ Guarantee。
11. Disk Free ≠ Usable Headroom。
12. Archive ≠ Backup。
13. WAL ≠ Backup。
14. Redis ≠ PostgreSQL。
15. Redis Cache ≠ Source of Truth。
16. EXPLAIN ANALYZE ≠ harmless。
17. Vacuum ≠ VACUUM FULL。
18. Partitioning ≠ Retention Policy。
19. PostgreSQL保持authoritative。
20. Redis可重建。
21.优化不改Order/Fill/Position/PnL。
22.优化不改StrategyDecision。
23.优化不改Risk。
24.优化不改API idempotency。
25.优化不改Job idempotency。
26. SQL业务排序显式。
27.金融BigDecimal/NUMERIC。
28.时间UTC语义。
29.网络调用不在长DB transaction。
30. Exchange side effect不被generic DB retry。
31. DB retry bounded且safe-only。
32. Research不starve Live/Recovery。
33. Maintenance不starve Live/Recovery。
34. pool bounded。
35. query concurrency bounded。
36. timeout workload-aware。
37. lock wait bounded。
38. idle transaction检测。
39. critical queries有index。
40. cursor pagination有index/tie-breaker。
41. stable operation ID完成。
42. raw SQL不进metric labels。
43. capacity threshold配置化。
44. protection reduce-only。
45. recovery不auto re-arm。
46. destructive maintenance不自动。
47. Flyway保持schema authority。
48. AI不自动建索引。
49. app不自动改PG server tuning。
50. workload classes完整。
51. priority正确。
52. DatabaseOperationDescriptor完成。
53. code-first registry完成。
54. StableQueryId完成。
55. admission完成。
56. Live wait bounded。
57. Research defer/reject完成。
58. Maintenance pause完成。
59. V1 one-pool + admission实现。
60. multiple pools deferred。
61. Hikari policy完成。
62. reserved headroom完成。
63. pool size不使用magic公式。
64. acquire timeout typed。
65. QueryBudget完成。
66. soft/hard timeout完成。
67. SET LOCAL statement_timeout支持。
68. lock_timeout支持。
69. idle-in-transaction policy完成。
70. TransactionBudget完成。
71. externalCallAllowed=false完成。
72. no network in transaction。
73. long transaction检测。
74. research streaming完成。
75. DatabaseRetryPolicy完成。
76. SQLSTATE allowlist完成。
77. only safe classes retry。
78. external side effect retry NEVER。
79. no global @Retryable。
80. lock order policy完成。
81. trading lock order一致。
82. job queue锁独立。
83. deadlock evidence安全。
84. deadlock metric/alert完成。
85. ORDER BY显式。
86. no heap-order dependency。
87. cursor tie-breaker完成。
88. large OFFSET避免。
89. no giant COUNT默认。
90. SELECT *避免critical list。
91. N+1防止。
92. JSONB governance完成。
93. IndexRequirement完成。
94. critical index catalog完成。
95. stable index naming。
96. duplicate index detection。
97. over-index cost考虑。
98. FK index按access pattern处理。
99. unique constraints作为幂等防线。
100. QueryPlanEvidence完成。
101. test/staging EXPLAIN完成。
102. production EXPLAIN ANALYZE默认禁用。
103. pg_stat_statements optional integration。
104. plan regression完成。
105.不把raw cost当绝对真理。
106. critical plan tests完成。
107. ANALYZE explicit post-step完成。
108. autovacuum production enabled。
109. app不disable autovacuum。
110. autovacuum metrics完成。
111. high-churn tables观察。
112. table-specific tuning governed。
113. bloat estimate完成。
114. VACUUM FULL manual only。
115. REINDEX governed。
116. concurrent index WAL/headroom check。
117. failed concurrent index检测。
118. WAL metrics完成。
119. purge考虑WAL。
120. no massive purge just retention expiry。
121. CapacitySnapshot完成。
122. READY/PARTIAL/INDETERMINATE完成。
123. missing disk metric不假装normal。
124. CapacityPolicy完成。
125. no hardcoded thresholds。
126. absolute+percentage thresholds。
127. pressure levels完成。
128. UNKNOWN不是NORMAL。
129. growth measurement完成。
130. CapacityForecast完成。
131. simple explainable forecast。
132. confidence classes完成。
133. forecast UI不冒充guarantee。
134. burst limitations完成。
135. usable headroom考虑WAL/index/temp/backup。
136. work_mem不随意放大。
137. temp file observability完成。
138. pressure staged protection完成。
139. 12J不直接变Live state。
140. no forced liquidation。
141. recovery优先保留。
142. no auto re-arm。
143. Research DB admission双层保护。
144. Maintenance admission双层保护。
145. research timeout不影响Live。
146. critical timeout fail closed。
147. default isolation READ COMMITTED。
148. no global SERIALIZABLE。
149. per-use-case isolation显式。
150. FOR UPDATE只短事务。
151. no row lock across network。
152. portfolio/risk lock order一致。
153. unique constraints完成。
154. UPSERT语义正确。
155. immutable Fill conflict不覆盖。
156. Kline upsert遵03D。
157. batch insert bounded。
158. TableGrowthSnapshot完成。
159. largest objects完成。
160. catalog collector bounded。
161. stats collector failure → indeterminate。
162. SlowQueryEvidence完成。
163. no raw literal SQL evidence。
164. slow threshold workload-aware。
165. metrics完成。
166. metrics低基数。
167. alerts完成。
168. critical timeout incident integration。
169. capacity incident完成。
170. Database Health扩展。
171. DB health仍不等于Live ready。
172. periodic capacity review完成。
173. expansion只recommend，不auto scale。
174. server config snapshot完成。
175. no ALTER SYSTEM。
176. DBA change走12E。
177. migration capacity preflight完成。
178. rewrite migration高风险。
179. index build space/WAL评估。
180. DDL lock timeout完成。
181. purge capacity integration完成。
182. purge bounded/WAL observed。
183. archive streaming完成。
184. backup staging headroom完成。
185. PITR WAL lag容量关联完成。
186. restore/DR capacity完成。
187. Redis role正确。
188. Redis authority禁止项全部满足。
189. RedisCapacityPolicy完成。
190. eviction correctness-safe。
191. eviction policy显式配置。
192. app不CONFIG SET生产Redis。
193. Redis pressure不改business facts。
194. Redis loss drill integration。
195. cache rebuild bounded。
196. stampede protection完成。
197. cache-aside完成。
198. cache invalidation failure可重建。
199. no write-behind financial。
200. TTL/key lifecycle完成。
201. Redis health metrics完成。
202. cache hit不作为correctness。
203. Redis outage fallback完成。
204. Redis outage时Research/Maintenance可throttle。
205. frontend pages完成。
206. no raw SQL default。
207. forecast estimate label完成。
208. no auto optimize button。
209. no AI create-index button。
210. public API完成。
211. no raw SQL API。
212. no arbitrary EXPLAIN API。
213. plan capture only registered op。
214. RBAC完成。
215. maintenance/capacity policy Human-only。
216. AI只建议不可执行DDL。
217. SYSTEM collectors read-only。
218. Capacity threshold change走12G。
219. server tuning走12E。
220. DatabaseMaintenancePlan完成。
221. operation types完成。
222. routine VACUUM evidence-based。
223. VACUUM FULL HIGH/CRITICAL。
224. index drop dependency check。
225. IndexCandidateEvidence完成。
226. no auto materialization。
227. low-frequency persistence完成。
228. high-frequency metrics不写业务DB。
229. snapshot low frequency完成。
230. 10F integration完成。
231. 12E integration完成。
232. post-deploy DB verification完成。
233. release regression不auto rollback。
234. schema/index drift alert完成。
235. no manual silent DDL。
236. emergency DDL audited。
237. restore verification query bounded。
238. DR新环境capacity snapshot完成。
239. RTO growth feedback完成。
240. RPO WAL feedback完成。
241. CapacityReview完成。
242. recommendations human-reviewed。
243. runbooks全部生成。
244. workload model tests通过。
245. research saturation test通过。
246. maintenance saturation test通过。
247. pool exhaustion test通过。
248. no network transaction architecture test通过。
249. safe deadlock retry test通过。
250. external deadlock non-retry test通过。
251. serialization retry tests通过。
252. lock timeout test通过。
253. long/idle transaction tests通过。
254. cursor/order tests通过。
255. no giant offset/count tests通过。
256. N+1 tests通过。
257. JSONB access tests通过。
258. immutable Fill conflict test通过。
259. critical index tests通过。
260. plan regression test通过。
261. autovacuum acceptance test通过。
262. no VACUUM FULL automation test通过。
263. no ALTER SYSTEM test通过。
264. capacity missing-data test通过。
265. forecast tests通过。
266. configurable threshold test通过。
267. staged pressure tests通过。
268. no auto re-arm test通过。
269. no forced liquidation test通过。
270. WAL/purge integration test通过。
271. migration headroom test通过。
272. Redis authority architecture tests通过。
273. Redis loss/rebuild tests通过。
274. cache stampede test通过。
275. no write-behind financial test通过。
276. metrics cardinality tests通过。
277. Architecture Tests通过。
278. PostgreSQL 18 Testcontainers通过。
279. lock/deadlock integration test通过。
280. external-side-effect retry simulation通过。
281. capacity integration test通过。
282. Redis 8 integration test通过。
283. performance/index tests通过。
284. `mvn test`通过。
285. `mvn verify`通过。

---

# 373. Final Constraint

QSP Database Work 必须始终遵循：

```text
registered DatabaseOperationDescriptor
→ workload admission
→ bounded connection acquisition
→ explicit transaction
→ workload-specific timeout
→ indexed/validated query
→ short deterministic transaction
→ commit
→ metrics / plan / capacity evidence
```

需要外部副作用时：

```text
DB transaction
→ persist intent/state
→ COMMIT
→ external Exchange call
→ authoritative observation
→ new DB transaction
```

绝不：

```text
BEGIN
→ Binance Place Order
→ COMMIT
```

数据库 retry必须：

```text
safe SQLSTATE
+
safe OperationSafetyClass
+
bounded attempts
```

绝不：

```text
deadlock
→ retry external order submission
```

容量压力必须：

```text
measure
→ classify
→ throttle RESEARCH
→ throttle MAINTENANCE
→ protect LIVE_CRITICAL / RECOVERY
→ if persistence safety threatened, request 10D restriction
→ Incident
```

绝不：

```text
disk warning
→ forced SELL
```

绝不：

```text
capacity recovered
→ auto Enable Live
```

绝不：

```text
slow query
→ AI creates production index automatically
```

绝不：

```text
app startup
→ ALTER SYSTEM
```

绝不：

```text
bloat warning
→ VACUUM FULL automatically
```

绝不：

```text
Redis
→ authoritative Order / Fill / Position / Capital / Risk / Job / Idempotency / Config
```

必须始终成立：

```text
DatabaseOperationDescriptor
= stable database-work identity

DatabaseWorkloadClass
= resource-isolation classification

DatabaseWorkloadAdmission
= bounded concurrency protection

QueryBudget
= expected operation performance envelope

TransactionBudget
= bounded DB transaction envelope

DatabaseRetryPolicy
= safe internal retry contract

IndexRequirement
= explicit query-support evidence

QueryPlanEvidence
= measured planner behavior for registered operation

DatabaseCapacitySnapshot
= current measured capacity facts

CapacityForecast
= bounded estimate, not guarantee

CapacityPressureLevel
= operational pressure classification

DatabaseMaintenancePlan
= governed blocking/heavy maintenance contract

PostgreSQL
= authoritative durable business source of truth

Redis
= rebuildable acceleration layer only
```

只有当 QSP 能明确回答：

```text
这个 SQL 属于哪个 operationId？
它是什么 workload class？
当前允许多少并发？
Statement Timeout是多少？
Lock Timeout是多少？
它能否安全 retry？
为什么 Deadlock可以重试这个内部 transaction，却绝不能重试 Exchange submit？
这个 Cursor query依赖哪个 index？
这个关键索引是否还存在？
这个 query plan为什么突然从 Index Scan变成大范围 Seq Scan？
当前最老 transaction多久？
有没有 idle in transaction？
Autovacuum是否跟得上？
哪些表/index增长最快？
当前数据库、index、WAL分别占多少？
磁盘真正可用 headroom是多少？
Retention purge会产生多少 WAL压力？
Migration创建新索引是否有足够空间？
Capacity Forecast有多少样本、可信度是什么？
为什么 HIGH pressure先停Research/Maintenance？
为什么 CRITICAL pressure也不能自己强卖Position？
Redis eviction后为什么业务事实仍然正确？
Redis全部丢失后如何有界地从PostgreSQL恢复而不形成cache stampede？
```

QSP 才具备长期生产运行所需要的数据库性能、资源隔离与容量规划能力，而不是等到“数据库慢了”或“磁盘满了”才临时处理。
