# QSP-12L Performance Benchmark 与 Load Testing v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Performance Benchmark / Load Testing / Saturation / Soak / Regression Baselines  
> **Primary Areas**: `unx`, `unm`, `scripts/perf/`, CI performance profiles, test infrastructure  
> **Backend**: Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **Frontend**: Vue 3 / TypeScript / Vite 8  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x  
> **Persistence**: jOOQ + Flyway  
> **Testing**: JUnit 5 / Testcontainers / Playwright / performance harness  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A` ～ `QSP-12K` 全部正式规格
> - 特别依赖：
>   - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
>   - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
>   - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
>   - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
>   - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
>   - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
>   - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
>   - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
>   - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
>   - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
>   - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
>   - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
>   - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`

---

# 1. Objective

QSP 需要证明的不只是：

```text
功能正确
```

还包括：

```text
在预期负载下仍然正确
在并发上升时不会失控
在 Research 很重时 Live / Recovery 仍有资源
SSE 慢客户端不会拖垮服务
历史回测不会把数据库吃死
Job backlog 会产生受控 backpressure
Redis 丢失后 fallback 不会形成 PostgreSQL stampede
API 幂等在高并发重复提交下仍成立
订单/Fill 路径在高事件速率下仍不产生重复经济效果
```

如果“性能测试”只是：

```text
跑一次 curl
看平均响应时间
看 CPU 没到 100%
```

会产生大量错误结论：

```text
average latency 看起来很好但 p99 已经不可用
closed-loop 压测把真正 queueing delay 隐藏掉
JIT/缓存 warm-up 混入正式结果
测试数据太小导致数据库永远走 cache
所有请求都是 GET，完全没测 write contention
压测客户端自己成为瓶颈却怪后端
系统已经丢请求但吞吐数字反而更高
Redis 命中率高掩盖 PostgreSQL fallback 风险
单线程 benchmark 不能代表并发锁竞争
本地笔记本快不代表生产 capacity
性能优化改了语义但 benchmark 只看速度
```

12L 正式建立：

```text
Performance Requirement
→ Workload Model
→ Environment Fingerprint
→ Dataset / Fixture Profile
→ Warm-up
→ Controlled Load Phase
→ Measurement Window
→ Latency / Throughput / Error / Resource Evidence
→ Saturation Point
→ Regression Evaluation
→ Performance Evidence
→ Quality Gate / Capacity Review / Release Evidence
```

核心原则：

> **性能基准必须可重复、可解释、可比较；负载测试必须同时验证正确性与资源行为；性能提升不能以破坏幂等、排序、财务计算、Recovery、Risk、Live Safety 或数据完整性为代价。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Benchmark
≠ Load Test

Load Test
≠ Stress Test

Stress Test
≠ Soak Test

Soak Test
≠ Capacity Forecast

Performance Test
≠ Production Capacity Proof

Latency
≠ Throughput

Throughput
≠ Goodput

Average Latency
≠ Tail Latency

Client Throughput
≠ Server Completed Throughput

Accepted Request
≠ Successful Business Outcome

HTTP 202
≠ Completed Work

CPU < 100%
≠ Healthy System

Connection Pool Not Full
≠ No Bottleneck

Cache Hit Rate
≠ Correctness

Warm Cache Benchmark
≠ Cold Cache Behavior

Closed-Loop Load
≠ Open-Loop Arrival Rate

Synthetic Market Load
≠ Historical Market Evidence

Fake Exchange
≠ Real Exchange Performance

Testnet
≠ Production Exchange Latency

Regression Baseline
≠ Universal Performance Target

Performance Budget
≠ SLO

Performance PASS
≠ Production Acceptance

Performance PASS
≠ Live Enable

Faster
≠ Correct

Saturation
≠ Failure

Overload Protection
≠ Dropping Critical Work

Load Shedding
≠ Business Data Loss
```

---

# 3. Core Invariants

必须永久成立：

```text
performance tests
must never use production trading credentials

performance tests
must never place real production orders

performance tests
must never connect to production database for load generation

performance tests
must never mutate production data

benchmark result
must bind exact source revision/build artifact

benchmark result
must bind environment fingerprint

benchmark result
must bind workload definition/version

benchmark result
must bind dataset/fixture profile

benchmark result
must include warm-up and measurement windows

latency evidence
must include tail percentiles

throughput evidence
must distinguish attempted/accepted/completed/failed work

business correctness
must be checked during/after load

error rate
must not be hidden from throughput

dropped/rejected work
must be reported explicitly

coordinated omission
must be avoided or documented

load generator saturation
must be detectable

critical Live/Recovery capacity
must remain isolated from Research/Maintenance load

performance harness
must not bypass normal application APIs unless benchmark explicitly targets internal component

external side-effect benchmark
must use deterministic fake/test adapter by default

performance optimization
must not change economic semantics

performance optimization
must not change idempotency semantics

performance optimization
must not change event ordering semantics

performance optimization
must not change Risk/Live gating semantics

benchmark baselines
must be immutable once accepted

regression comparison
must compare compatible environments/workloads

incompatible benchmark evidence
must be marked INDETERMINATE, not PASS

resource limits
must be explicit

test duration
must be bounded

soak tests
must have explicit stop conditions

stress tests
must not continue indefinitely after safety cutoff

performance tests
must emit safe observability without secrets

AI
must not approve performance gate or change production thresholds automatically
```

---

# 4. Scope

本规格定义：

```text
PerformanceTestType
PerformanceRiskClass
PerformanceScenario
WorkloadModel
ArrivalModel
ConcurrencyModel
PerformanceDatasetProfile
PerformanceEnvironmentFingerprint
WarmupPolicy
MeasurementPolicy
PerformanceMetricSet
LatencyHistogram
ThroughputMetric
GoodputMetric
ErrorMetric
CorrectnessAssertion
ResourceMetric
LoadGeneratorHealth
SaturationDefinition
StressRampPlan
SoakPlan
BackpressureValidation
LoadSheddingValidation
PerformanceBudgetPolicy
PerformanceBaseline
RegressionComparison
PerformanceEvidence
PerformanceGate
PerformanceRun
Benchmark Harness
API Load
SSE Load
Market Ingestion Load
Strategy Runtime Benchmark
Trading/Order/Fill Load
Job Queue Load
Backtest/Research Load
Database Load
Redis Loss/Recovery Load
Frontend Performance
CI/Release integration
Observability
RBAC
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
global internet-scale load platform
multi-region traffic generator
real-money production exchange load testing
production destructive stress testing
automatic cloud autoscaling
automatic benchmark-driven infrastructure resizing
continuous synthetic production order generation
browser load from thousands of real browsers
full mobile performance lab
full network emulator platform
full chaos engineering platform
ML-based capacity prediction
automatic performance tuning
automatic index creation
automatic JVM flag tuning
```

---

# 6. Performance Test Types

正式：

```text
MICRO_BENCHMARK
COMPONENT_BENCHMARK
QUERY_BENCHMARK
LOAD_TEST
STRESS_TEST
SOAK_TEST
RECOVERY_PERFORMANCE_TEST
FRONTEND_PERFORMANCE_TEST
```

---

# 7. MICRO_BENCHMARK

目标：

```text
pure CPU/memory hot function
```

例如：

```text
Indicator calculation
Signal aggregation
StrategyRuntime pure evaluation
canonical hash
JSON serialization
```

---

# 8. JMH

Java microbenchmark推荐：

```text
JMH
```

如果项目决定引入：

必须：

```text
separate perf source set/profile
forked JVM
warm-up iterations
measurement iterations
blackhole/result consumption
```

---

# 9. No JUnit Timing As Microbenchmark

禁止：

```text
long start = nanoTime()
call method
assert < 1ms
```

作为可靠 microbenchmark。

---

# 10. COMPONENT_BENCHMARK

测试一个真实组件链：

```text
MarketKline
→ Indicator
→ Signal
→ StrategyEvaluation
```

或：

```text
Order event
→ Fill persistence
→ Position/Portfolio update
```

但可使用：

```text
fake external adapters
```

---

# 11. QUERY_BENCHMARK

来自 12J registered operation。

必须：

```text
real PostgreSQL
representative dataset size
known indexes
stable query identity
```

---

# 12. LOAD_TEST

目标：

```text
expected operating range
```

持续稳定 arrival/concurrency，

验证：

```text
latency
throughput
error
correctness
resource use
```

---

# 13. STRESS_TEST

目标：

```text
find saturation / overload behavior
```

不是为了证明：

```text
infinite capacity
```

---

# 14. SOAK_TEST

目标：

```text
long-duration leak / degradation
```

关注：

```text
memory
threads
DB connections
queue growth
Redis keys
file descriptors
GC
bloat
latency drift
```

---

# 15. RECOVERY_PERFORMANCE_TEST

测试：

```text
restart/reconnect/reconciliation
```

在积压条件下：

```text
how long to converge
```

同时验证：

```text
no duplicate economic effect
```

---

# 16. FRONTEND_PERFORMANCE_TEST

关注：

```text
critical page render
large table behavior
SSE update stability
memory growth
```

不是主要系统吞吐 load test。

---

# 17. Performance Risk Class

正式：

```text
P0_CRITICAL
P1_HIGH
P2_STANDARD
```

---

# 18. P0_CRITICAL

至少：

```text
Market closed-Kline ingestion
Strategy evaluation critical path
Order/Fill processing
Portfolio/Capital update
Account Reconciliation
Order Recovery
API idempotency production commands
Job LIVE_CRITICAL / RECOVERY queues
PostgreSQL critical query paths
```

---

# 19. P1_HIGH

至少：

```text
SSE fan-out
Dashboard reads
Backtest runner
HistoricalDataset streaming
Research queue
Archive/Purge batches
Config/Incident/Operational commands
Redis fallback/rebuild
```

---

# 20. P2_STANDARD

例如：

```text
non-critical admin list pages
static catalog pages
research report rendering
```

---

# 21. Workload Model

```text
PerformanceWorkloadModel
├── workloadModelId
├── version
├── name
├── target
├── arrivalModel
├── concurrencyModel
├── operationMix
├── dataDistribution
├── thinkTimePolicy
├── warmupPolicy
├── measurementPolicy
├── rampPolicy
├── correctnessPolicy
├── resourcePolicy
└── workloadHash
```

---

# 22. Workload Target

至少：

```text
API
SSE
MARKET
STRATEGY
TRADING
JOBS
BACKTEST
DATABASE
REDIS
FRONTEND
RECOVERY
```

---

# 23. Arrival Model

正式：

```text
OPEN_LOOP
CLOSED_LOOP
EVENT_DRIVEN_REPLAY
```

---

# 24. OPEN_LOOP

按目标：

```text
requests/events per second
```

发送，

不因 server变慢自动降低 arrival rate。

---

# 25. Why Open Loop

可暴露：

```text
queueing collapse
tail latency
```

避免 coordinated omission。

---

# 26. CLOSED_LOOP

固定：

```text
virtual users/concurrency
```

一个请求完成后再发下一个。

适合：

```text
operator UI
limited concurrent jobs
```

---

# 27. EVENT_DRIVEN_REPLAY

适合：

```text
Kline
private order events
market recovery sequence
```

按：

```text
event-time pattern / scaled replay
```

驱动。

---

# 28. Coordinated Omission

如果 load generator只在 response回来后才继续发，

系统慢时实际 arrival rate下降，

会：

```text
低估尾延迟
```

因此 P0 load test优先：

```text
OPEN_LOOP
```

或明确校正。

---

# 29. Concurrency Model

```text
fixedConcurrency
rampConcurrency
maxInFlight
perOperationConcurrency
```

---

# 30. Operation Mix

例如 API：

```text
70% reads
10% reconciliation status
10% incident reads
5% config reads
5% governed commands
```

具体比例：

```text
versioned workload
```

不硬编码为通用真理。

---

# 31. Data Distribution

必须定义：

```text
symbol distribution
portfolio states
order states
position states
time-range distribution
cache-hit/cold distribution
```

---

# 32. Uniform Is Often Unrealistic

不能默认所有 key：

```text
uniform random
```

热点访问要有：

```text
hot/cold distribution
```

---

# 33. Dataset Profile

```text
PerformanceDatasetProfile
├── profileId
├── version
├── marketKlineCount
├── orderCount
├── fillCount
├── positionCount
├── strategyCount
├── backtestRunCount
├── jobCount
├── auditCount
├── activeStateRatios
├── timeRange
├── cacheStatePolicy
├── fixtureManifestRefs
└── profileHash
```

---

# 34. Dataset Size Classes

建议：

```text
PERF_SMALL
PERF_MEDIUM
PERF_LARGE
PERF_SOAK
```

---

# 35. PR/CI

可用：

```text
PERF_SMALL
```

---

# 36. Release Candidate

至少：

```text
PERF_MEDIUM
```

P0 critical scenarios。

---

# 37. Local/Nightly

可：

```text
PERF_LARGE
PERF_SOAK
```

---

# 38. No Tiny Dataset False Proof

Critical DB/API benchmark不能只：

```text
10 rows
```

---

# 39. Dataset Reproducibility

生成数据使用：

```text
explicit seed
```

并输出：

```text
fixture manifest hash
```

---

# 40. Production Data

V1默认：

```text
not used
```

---

# 41. Public Historical Market Data

可用于：

```text
market/replay performance
```

但必须固定：

```text
DatasetRevision/hash
```

---

# 42. Environment Fingerprint

```text
PerformanceEnvironmentFingerprint
├── environmentType
├── hostCpuModel
├── allocatedCpu
├── allocatedMemory
├── OS
├── javaVersion
├── JVMVendor
├── JVMArgsHash
├── nodeVersion nullable
├── postgresVersion
├── postgresConfigHash
├── redisVersion
├── containerRuntime
├── databaseStorageClass
├── filesystemType nullable
├── networkProfile
├── buildIdentityHash
└── environmentHash
```

---

# 43. Environment Type

```text
LOCAL
CI_SHARED
CI_DEDICATED
STAGING
PERFORMANCE_LAB
```

---

# 44. Compatible Baseline

只有兼容 environment才可：

```text
hard regression comparison
```

---

# 45. Shared CI Noise

`CI_SHARED`：

```text
允许 broad regression ceiling
```

不做过窄 p99比较。

---

# 46. Dedicated Performance Environment

用于：

```text
stable baseline
stress
soak
```

---

# 47. No Laptop vs Production Direct Claim

本地 benchmark只能：

```text
developer comparison
```

不能说：

```text
production can handle X
```

---

# 48. Warm-Up Policy

```text
WarmupPolicy
├── duration
├── minimumOperations
├── JITWarmupRequired
├── cacheWarmupMode
└── policyHash
```

---

# 49. Warm-Up Excluded

正式 measurement不包含：

```text
JVM startup
Flyway
Spring context startup
JIT cold compile
initial lazy class load
```

除非测试目标就是：

```text
startup performance
```

---

# 50. Cache Warm-Up Mode

```text
COLD
WARM
MIXED
```

---

# 51. COLD

开始前：

```text
clear only allowed rebuildable cache
```

不能清 authoritative facts。

---

# 52. WARM

执行固定 prelude后测量。

---

# 53. MIXED

工作负载包含：

```text
hits + misses
```

---

# 54. Measurement Policy

```text
MeasurementPolicy
├── measurementDuration
├── minimumOperations
├── sampleInterval
├── percentileSet
├── histogramPolicy
├── errorAccounting
└── measurementHash
```

---

# 55. Percentiles

至少：

```text
p50
p95
p99
```

P0可增加：

```text
p99.9
```

若样本量足够。

---

# 56. Percentile Sample Sufficiency

样本太少：

```text
p99.9 = INDETERMINATE
```

不能装精确。

---

# 57. Average

可以记录，

但不能只记录 average。

---

# 58. Histogram

优先：

```text
HdrHistogram
```

或等价高动态范围直方图。

---

# 59. Throughput Metrics

必须区分：

```text
attemptedRate
acceptedRate
completedRate
successfulRate
rejectedRate
failedRate
```

---

# 60. Goodput

定义：

```text
successful work
that satisfies correctness + latency requirement
per unit time
```

---

# 61. Why Goodput

系统可能：

```text
高吞吐
但大量超时/错误
```

这不是有效性能。

---

# 62. Async Work

对于：

```text
HTTP 202
```

不能把：

```text
acceptance latency
```

当：

```text
business completion latency
```

必须记录：

```text
submitLatency
queueDelay
executionLatency
endToEndCompletionLatency
```

---

# 63. Job Latency

至少：

```text
enqueue→claim
claim→start
start→finish
enqueue→finish
```

---

# 64. Market Pipeline Latency

至少：

```text
Kline received
→ persisted
→ KlineClosedEvent
→ Indicator
→ Signal
→ Decision persisted
```

---

# 65. Live Execution Latency

性能测试使用 FakeExchange。

记录：

```text
ExecutionRequest ready
→ Job claimed
→ local Order SUBMITTING
→ fake external response
→ Order/Fill persisted
→ Position/Portfolio updated
```

---

# 66. Fake Exchange Latency

必须固定：

```text
configured deterministic distribution
```

并单独报告，

避免把 fake network delay当 QSP内部性能。

---

# 67. Correctness Under Load

每个 P0 scenario必须包含：

```text
CorrectnessAssertionSet
```

---

# 68. Correctness Assertions

例如：

```text
no duplicate Order
no duplicate Fill
no negative remaining quantity
capital conservation
Position count correct
idempotency conflicts correct
job count consistent
no lost Kline
no stale revision overwrite
```

---

# 69. Load Test Cannot Only Check HTTP 2xx

---

# 70. Business Error Classification

区分：

```text
expected rejection
unexpected business rejection
transport failure
system failure
```

---

# 71. Expected Rejection

例如 load intentionally hits：

```text
position limit
```

应计为：

```text
expected business outcome
```

不等于 system error。

---

# 72. Unexpected Rejection

例如：

```text
DATABASE_POOL_EXHAUSTED
```

在 expected load下可能是 failure。

---

# 73. Resource Metric Set

至少：

```text
CPU
process RSS/heap
GC pause
GC allocation if available
threads
file descriptors if available
Hikari active/idle/pending
DB operation latency
DB locks/deadlocks
DB connections
PostgreSQL CPU if observable
PostgreSQL cache/temp/WAL
Redis memory/evictions/latency
Job queue depth
SSE connection count/buffer drops
```

---

# 74. Resource Saturation

至少识别：

```text
CPU-bound
DB-connection-bound
DB-lock-bound
DB-IO-bound
heap/GC-bound
thread-pool-bound
queue-bound
Redis-bound
client-generator-bound
```

---

# 75. Load Generator Health

```text
LoadGeneratorHealth
├── attemptedRate
├── achievedRate
├── generatorCpu
├── generatorMemory
├── generatorEventLoopLag nullable
├── droppedSamples
├── localErrors
├── status
└── healthHash
```

---

# 76. Generator Status

```text
HEALTHY
SATURATED
DEGRADED
UNKNOWN
```

---

# 77. Generator Saturation

若 load client自己到极限：

```text
server result INDETERMINATE
```

不能宣称后端 saturation。

---

# 78. Network

Dedicated perf env需记录：

```text
client ↔ server RTT
```

---

# 79. Co-Located Load Generator

适合：

```text
component/internal throughput
```

但会掩盖真实 network。

必须标明。

---

# 80. Remote Load Generator

适合：

```text
API network-inclusive latency
```

---

# 81. Benchmark Harness

V1建议：

```text
Java/JMH for MICRO
Java integration harness for component/recovery
Gatling Java DSL or approved equivalent for HTTP/SSE load
Playwright for frontend behavior/perf smoke
```

---

# 82. Tool Choice Governance

如果项目尚未引入 Gatling：

Codex可：

```text
introduce one approved load-test tool only
```

禁止同时引入：

```text
Gatling + k6 + JMeter
```

造成工具泛滥。

---

# 83. Recommended V1 Load Tool

优先：

```text
Gatling Java DSL
```

原因：

```text
Java ecosystem
Maven integration
HTTP
SSE support
versioned scenario code
```

实现时必须选择与 Java 25 / Maven当前兼容版本。

---

# 84. Load Tool Is Test Dependency

不得进入：

```text
production runtime classpath
```

---

# 85. Performance Source Layout

建议：

```text
unx/src/perf/java/com/qsp/perf/
├── micro/
├── api/
├── sse/
├── market/
├── trading/
├── jobs/
├── backtest/
├── database/
├── recovery/
└── support/
```

如 Maven source-set实现不方便，也可独立：

```text
performance/
```

module，

但不创建生产 microservice。

---

# 86. Scripts

建议：

```text
scripts/perf/run-pr-smoke.sh
scripts/perf/run-release.sh
scripts/perf/run-soak.sh
scripts/perf/generate-dataset.sh
scripts/perf/compare-baseline.sh
```

---

# 87. API Load Scenarios

至少：

```text
READ_HEAVY_OPERATOR
MIXED_OPERATOR
IDEMPOTENT_COMMAND_BURST
CURSOR_HISTORY_READ
```

---

# 88. READ_HEAVY_OPERATOR

模拟：

```text
Dashboard
Positions
Orders
Signals
System Status
```

主要 GET。

---

# 89. MIXED_OPERATOR

包含少量安全 governance command：

```text
ack incident
manual reconciliation request
```

使用：

```text
non-production fake environment
```

---

# 90. IDEMPOTENT_COMMAND_BURST

大量：

```text
same/different Idempotency-Key
```

验证：

```text
one logical execution per key
409 conflict semantics
DB uniqueness
```

---

# 91. No Live Order API Load Scenario

因为 QSP不存在 direct：

```text
POST /orders
```

---

# 92. Cursor History Load

测试：

```text
Orders
Fills
Decisions
Incidents
```

大历史表 cursor pagination。

---

# 93. API Load Assertions

至少：

```text
no 5xx above budget
no unexpected 409/412
bounded p95/p99
DB pool headroom
no idempotency duplicate command
```

---

# 94. SSE Load Scenarios

至少：

```text
MANY_IDLE_CONNECTIONS
ACTIVE_MARKET_UPDATES
SLOW_CLIENTS
RECONNECT_STORM
RESYNC_REQUIRED
```

---

# 95. MANY_IDLE_CONNECTIONS

测试：

```text
connection overhead
heartbeat
memory
threads
```

---

# 96. ACTIVE_MARKET_UPDATES

大量事件：

```text
MarketUpdated
SignalUpdated
PositionUpdated
SystemStateChanged
```

---

# 97. SLOW_CLIENTS

验证：

```text
bounded buffer
disconnect/resync
```

不无限积压。

---

# 98. RECONNECT_STORM

模拟部署/网络抖动后客户端同时重连。

---

# 99. SSE Correctness

验证：

```text
event envelope valid
no Secret
revision monotonic per subject
old events do not overwrite new projection
```

---

# 100. Market Ingestion Load

至少：

```text
NORMAL_REALTIME
DUPLICATE_BURST
OUT_OF_ORDER_BURST
GAP_RECOVERY
RECONNECT_BACKFILL
```

---

# 101. Market Source

使用：

```text
FakeMarketGateway
```

和固定 dataset/event schedule。

---

# 102. Kline Rate

虽然 BTC 15m很低，

平台设计仍应支持：

```text
multiple symbols / intervals future growth
```

load scenario可扩大：

```text
symbol count
event rate
```

但不能声称这是当前 production demand。

---

# 103. Market Correctness Under Load

必须：

```text
unique Kline identity preserved
closed-only formal processing
no duplicate decision
gap readiness correct
recovery does not create historical fresh trigger
```

---

# 104. Strategy Runtime Benchmark

分：

```text
PURE_EVALUATION
PIPELINE_EVALUATION
MULTI_POSITION_EXIT
```

---

# 105. PURE_EVALUATION

不含：

```text
DB
network
```

测：

```text
StrategyContext → StrategyEvaluationResult
```

---

# 106. PIPELINE_EVALUATION

含：

```text
Indicator
Signal
Edge
Runtime
Decision persistence
```

---

# 107. MULTI_POSITION_EXIT

验证：

```text
many independent positions
```

时 SELL/HOLD evaluation复杂度。

---

# 108. Strategy Correctness

性能测试同时验证：

```text
same result fingerprint
```

避免“快版”改变 Decision。

---

# 109. Trading Load Scenarios

使用 FakeExchange。

至少：

```text
ENTRY_FILL_STREAM
PARTIAL_FILL_STREAM
DUPLICATE_PRIVATE_EVENTS
OUT_OF_ORDER_PRIVATE_EVENTS
UNKNOWN_RECOVERY
CANCEL_FILL_RACE
```

---

# 110. ENTRY_FILL_STREAM

大量已授权 ExecutionRequests：

```text
→ Order
→ Fill
→ Position
```

---

# 111. Important

这些 ExecutionRequests必须：

```text
由 test fixture合法构造
```

不能通过绕过业务链的 production API。

---

# 112. Performance Harness Privileged Fixture

可以在 test profile：

```text
seed exact pre-admitted state
```

用于 benchmark某组件。

必须显式说明：

```text
component benchmark only
```

不代表 end-to-end authorization chain。

---

# 113. End-to-End Trading Perf

另有 scenario必须经过：

```text
Decision
→ Intent
→ Eligibility
→ Risk
→ ExecutionRequest
→ Job
→ FakeExchange
→ Fill
```

---

# 114. Trading Correctness Under Load

至少：

```text
one Order per ExecutionRequest
Fill idempotency
capital conservation
remainingQuantity valid
no duplicate Position
UNKNOWN no resubmit
```

---

# 115. Recovery Performance

至少：

```text
N UNKNOWN Orders
M missed private events
account snapshot drift
```

测：

```text
time to consistency
query rate
DB load
```

---

# 116. Recovery Correctness

最终：

```text
CONSISTENT
or explicit INCONSISTENT
```

不能为了更快：

```text
fake Fill
```

---

# 117. Job Queue Load

至少：

```text
RESEARCH_SATURATION
MAINTENANCE_SATURATION
RECOVERY_PRIORITY
LIVE_CRITICAL_PRIORITY
LEASE_RECLAIM
```

---

# 118. Job Assertions

必须：

```text
critical queue latency bounded
Research cannot consume critical pool
lease fencing intact
no duplicate external mutation
backpressure works
```

---

# 119. Research Saturation

生成大量：

```text
Backtest/Research jobs
```

验证：

```text
queue depth bounded/admission throttled
Live/Recovery unaffected
```

---

# 120. Backtest Performance

至少：

```text
SHORT_DATASET
LONG_DATASET_STREAM
MULTI_RUN_CONCURRENT
```

---

# 121. Backtest Metrics

记录：

```text
bars/sec
decisions/sec
fills/sec
wall time
CPU
heap
GC
DB reads
```

---

# 122. Determinism Remains Required

性能优化后：

```text
semantic fingerprint identical
```

---

# 123. Concurrent Backtests

验证：

```text
run isolation
resource admission
DB pool protection
```

---

# 124. Research Performance

不要以：

```text
maximize research throughput
```

牺牲 Live。

Research throughput是：

```text
secondary metric
```

---

# 125. Database Load

直接复用 12J registered query benchmark。

至少：

```text
point lookup
range scan
cursor page
job claim
idempotency reserve
active position lookup
recoverable order lookup
historical Kline stream
```

---

# 126. Database Saturation

逐步增加：

```text
concurrent operations
```

观察：

```text
pool wait
DB CPU
lock wait
latency
goodput
```

---

# 127. Do Not Bypass Workload Admission

如果目标测试：

```text
production behavior
```

必须走：

```text
DatabaseWorkloadAdmission
```

---

# 128. Raw DB Benchmark

只有：

```text
QUERY_BENCHMARK
```

可以直接测 repository/query，

且必须明确：

```text
not end-to-end
```

---

# 129. Redis Load

至少：

```text
WARM_CACHE
COLD_CACHE
REDIS_DOWN
REBUILD_STAMPEDE
EVICTION_PRESSURE
```

---

# 130. Redis Down

验证：

```text
correctness unchanged
PostgreSQL fallback bounded
Research/Maintenance throttled if needed
```

---

# 131. Rebuild Stampede

同时大量 miss：

```text
single-flight/bounded rebuild
```

---

# 132. Frontend Performance

至少：

```text
Dashboard initial load
Orders large page
Positions page
SSE sustained updates
System Status sustained updates
```

---

# 133. Browser Metrics

可采集：

```text
navigation timing
render-to-ready
long tasks
JS heap trend where available
DOM node growth
```

---

# 134. Frontend Budget

不硬编码 universal ms。

由：

```text
PerformanceBudgetPolicy
```

配置。

---

# 135. Large Table

必须使用：

```text
pagination/virtualization where needed
```

不能一次 render无限 rows。

---

# 136. SSE UI Memory

Soak时验证：

```text
event history not retained unbounded in Pinia/component
```

---

# 137. Performance Budget Policy

```text
PerformanceBudgetPolicy
├── policyId
├── name
├── environmentClass
├── currentVersionId
└── policyHash
```

---

# 138. Policy Version

```text
PerformanceBudgetPolicyVersion
├── versionId
├── version
├── status
├── scenarioBudgets
├── regressionPolicies
├── saturationPolicies
├── soakPolicies
├── evidenceRequirements
├── createdByActorSnapshotId
├── approvedByActorSnapshotId
└── versionHash
```

---

# 139. Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 140. Scenario Budget

```text
PerformanceScenarioBudget
├── scenarioId
├── compatibleEnvironmentClass
├── latencyBudgets
├── throughputFloor nullable
├── goodputFloor nullable
├── errorRateCeiling
├── resourceCeilings
├── queueDelayCeiling nullable
├── correctnessRequired
└── budgetHash
```

---

# 141. Latency Budget

可定义：

```text
p50
p95
p99
p99.9 nullable
```

---

# 142. No Magic Hardcode

预算：

```text
policy data
```

不写死 Java。

---

# 143. Budget Equality

明确：

```text
metric <= ceiling
metric >= floor
```

边界测试。

---

# 144. SLO Relation

Performance Budget：

```text
engineering test threshold
```

SLO：

```text
production service objective
```

二者可参考但不等同。

---

# 145. Baseline

```text
PerformanceBaseline
├── baselineId
├── scenarioId
├── workloadHash
├── datasetProfileHash
├── environmentFingerprintHash
├── buildIdentityHash
├── resultSummary
├── acceptedAt
├── acceptedByActorSnapshotId
└── baselineHash
```

---

# 146. Baseline Immutable

接受后：

```text
immutable
```

---

# 147. New Baseline

性能变化合理时：

```text
create new baseline
```

并记录：

```text
reason
```

---

# 148. No Baseline Rewrite To Hide Regression

---

# 149. Regression Comparison

```text
PerformanceRegressionComparison
├── baselineRef
├── candidateRunRef
├── compatibilityStatus
├── metricComparisons
├── classification
├── reasons
└── comparisonHash
```

---

# 150. Compatibility Status

```text
COMPATIBLE
PARTIALLY_COMPATIBLE
INCOMPATIBLE
```

---

# 151. Classification

```text
PASS
WARNING
FAIL
INDETERMINATE
```

---

# 152. Environment Incompatible

```text
INDETERMINATE
```

不直接 FAIL，也不 PASS。

---

# 153. Regression Metric

不要只看：

```text
% difference
```

还要考虑：

```text
absolute budget
statistical/noise band
sample count
environment stability
```

---

# 154. Shared CI

适合：

```text
broad threshold
```

不做 2% regression gate。

---

# 155. Dedicated Env

可做更严格：

```text
baseline comparison
```

---

# 156. Saturation Definition

```text
PerformanceSaturationDefinition
├── requiredGoodput
├── maxErrorRate
├── maxTailLatency
├── maxQueueGrowth
├── resourceLimitRules
└── definitionHash
```

---

# 157. Saturation Point

首次满足任一：

```text
goodput no longer rises materially
tail latency exceeds ceiling
error/rejection exceeds ceiling
queue grows without convergence
critical resource hits configured ceiling
```

---

# 158. Saturation Is Evidence

不是 bug本身。

关键是：

```text
system behavior near/beyond saturation
```

是否安全。

---

# 159. Stress Ramp Plan

```text
StressRampPlan
├── startingLoad
├── stepSize
├── stepDuration
├── maxLoad
├── safetyCutoffs
└── planHash
```

---

# 160. Safety Cutoffs

至少：

```text
error rate
DB pool starvation
disk/WAL pressure
heap pressure
unbounded queue growth
correctness violation
```

---

# 161. Correctness Violation

立即：

```text
abort run
→ FAIL
```

不能为了找更高 throughput继续。

---

# 162. Stress Beyond Saturation

只做：

```text
bounded steps
```

验证 overload protection，

不无限加压。

---

# 163. Soak Plan

```text
SoakPlan
├── scenarioId
├── duration
├── sustainedLoad
├── sampleInterval
├── leakIndicators
├── stopConditions
└── planHash
```

---

# 164. Soak Indicators

至少：

```text
heap after GC trend
thread count trend
DB connection trend
Redis key count trend
SSE buffer trend
job backlog trend
file descriptor trend
latency drift
GC pause drift
```

---

# 165. Soak Stop Conditions

例如：

```text
correctness violation
OOM risk
disk critical
DB critical pressure
unbounded queue
```

---

# 166. Soak Pass

要求：

```text
no material unbounded growth
no correctness violation
budgets satisfied or explicitly classified
```

---

# 167. Leak Detection

趋势：

```text
not one sample
```

---

# 168. Recovery Performance Scenario

定义：

```text
RecoveryPerformanceScenario
├── degradedStateFixture
├── backlogSize
├── recoveryTrigger
├── completionCondition
├── maxAllowedRecoveryLoad
└── scenarioHash
```

---

# 169. Recovery Metrics

至少：

```text
timeToFirstProgress
timeToConsistent
recoveredFactsPerSecond
DB load
Exchange query count
duplicateFacts
```

---

# 170. Recovery Must Be Correct Before Fast

---

# 171. Market Recovery Performance

模拟：

```text
hours/days of missing Klines
```

但符合：

```text
reasonable V1 recovery bounds
```

---

# 172. Order Recovery Performance

N个：

```text
SUBMITTING
UNKNOWN
PARTIALLY_FILLED
CANCEL_PENDING
```

混合。

---

# 173. Account Reconciliation Performance

固定：

```text
balances
open orders
fills
positions
```

规模。

---

# 174. No Fake Reconciliation Shortcut

不能为了 benchmark：

```text
skip consistency checks
```

---

# 175. Backpressure Validation

正式：

```text
BackpressureAssertion
```

---

# 176. Required Backpressure Tests

至少：

```text
API expensive research requests
Research Job queue
Maintenance Job queue
Database RESEARCH admission
Database MAINTENANCE admission
SSE slow clients
Redis rebuild
```

---

# 177. Backpressure Expected

```text
defer/reject/throttle non-critical
```

而不是：

```text
starve critical
```

---

# 178. Load Shedding

允许：

```text
non-critical optional work
```

---

# 179. Forbidden Shedding

不能丢：

```text
Order/Fill facts
Position updates
critical recovery work
audit-required production action
```

---

# 180. HTTP Load Shedding

昂贵 research command可：

```text
429 / 503
```

前提：

```text
request not accepted
```

语义清楚。

---

# 181. Async Admission

若已返回：

```text
202
```

就不能之后因为 overload：

```text
silently drop job
```

必须 durable state。

---

# 182. Performance Run

```text
PerformanceRun
├── performanceRunId
├── scenarioId
├── scenarioVersion
├── workloadHash
├── datasetProfileHash
├── environmentFingerprintHash
├── buildIdentityHash
├── budgetPolicyVersionId
├── status
├── startedAt
├── completedAt nullable
├── resultRef nullable
├── failureReason nullable
└── runHash
```

---

# 183. Run Status

```text
CREATED
PREPARING
WARMING_UP
RUNNING
COOLING_DOWN
ANALYZING
PASS
WARNING
FAIL
INDETERMINATE
CANCELLED
```

---

# 184. Cooling Down

stress/soak后允许：

```text
system recovery observation
```

不能立刻结束不看 queue是否收敛。

---

# 185. Performance Evidence

```text
PerformanceEvidence
├── runId
├── scenarioHash
├── workloadHash
├── datasetHash
├── environmentHash
├── buildHash
├── metricSummary
├── latencyHistogramRef
├── resourceSummary
├── correctnessSummary
├── loadGeneratorHealth
├── baselineComparisonRef nullable
├── rawReportRefs
├── reportHashes
└── evidenceHash
```

---

# 186. Raw Reports

存：

```text
CI/performance artifact repository
```

QSP DB只保存：

```text
refs/hashes/summary
```

---

# 187. Performance Gate

```text
PerformanceGateResult
├── scenarioId
├── runRef
├── budgetVersion
├── budgetChecks
├── correctnessChecks
├── compatibilityChecks
├── result
└── gateHash
```

---

# 188. Gate Result

```text
PASS
WARNING
FAIL
INDETERMINATE
```

---

# 189. Missing Metric

Required metric缺失：

```text
INDETERMINATE
```

---

# 190. Correctness Failure

永远：

```text
FAIL
```

不可被“性能数字很好”覆盖。

---

# 191. Release Performance Gate

P0 scenario：

```text
FAIL
```

阻断 Release Candidate。

---

# 192. P0 INDETERMINATE

默认也阻断 Release Candidate。

---

# 193. Performance Waiver

如果 12K通用 Quality Waiver允许：

仍不允许 waiver：

```text
correctness under load
duplicate economic effect
secret leakage
external mutation safety
```

---

# 194. Latency-only Waiver

可按质量政策少量允许，

必须：

```text
Human
reason
expiry
capacity/risk assessment
```

---

# 195. No AI Waiver

---

# 196. CI Performance Layers

建议：

```text
PERF_SMOKE
PERF_CRITICAL
PERF_RELEASE
PERF_SOAK
```

---

# 197. PERF_SMOKE

PR/verify中：

```text
small
short
broad ceilings
critical query plan
micro regressions only where stable
```

---

# 198. PERF_CRITICAL

Main branch/nightly：

```text
P0 component/load
medium dataset
```

---

# 199. PERF_RELEASE

Release Candidate：

```text
dedicated/stable environment preferred
P0 + selected P1
```

---

# 200. PERF_SOAK

Nightly/manual：

```text
hours-scale bounded
```

具体时长 policy配置。

---

# 201. Performance Commands

建议：

```text
mvn -Pperf-smoke verify
mvn -Pperf-critical verify
mvn -Pperf-release verify
mvn -Pperf-soak verify
```

实际 Maven profile按 repo实现。

---

# 202. JMH Command

建议：

```text
mvn -Pjmh package
```

或独立 module。

---

# 203. Gatling Command

建议：

```text
mvn -Pperf-load gatling:test
```

具体 plugin/version按兼容实现。

---

# 204. No Perf Test In Default Unit Loop

昂贵 load/soak不进入每次：

```text
mvn test
```

但：

```text
critical performance smoke
```

可进入 `mvn verify` 的受控 subset。

---

# 205. Release Candidate Evidence

至少：

```text
P0 PerformanceGate
critical query benchmark
critical load scenario
recovery performance scenario
Research/Live isolation scenario
SSE bounded-buffer scenario
Redis-loss fallback scenario
```

---

# 206. Production Acceptance Integration

10F只消费：

```text
artifact-bound performance evidence
```

加上生产环境自己的：

```text
capacity/readiness checks
```

---

# 207. Performance PASS ≠ Production Capacity

必须在 UI/文档明确：

```text
tested environment only
```

---

# 208. Capacity Planning Integration

12J可以消费：

```text
saturation evidence
resource curves
growth/perf trends
```

作为：

```text
capacity review evidence
```

不能把 perf result自动转为 forecast truth。

---

# 209. SLO Integration

12D生产 SLO可参考：

```text
measured baseline
```

但 SLO是：

```text
product/operator objective
```

不是 benchmark自动生成。

---

# 210. Deployment Integration

12E post-deploy可执行：

```text
light performance smoke
```

---

# 211. No Heavy Production Stress

生产部署后禁止自动：

```text
stress/soak
```

除非未来单独生产实验政策。

---

# 212. Production Smoke

只能：

```text
read-only
non-destructive
low-rate
```

---

# 213. No Synthetic Production Order

---

# 214. Performance Baseline Governance

接受新 baseline：

```text
Human engineer/operator review
```

---

# 215. Baseline Change Reasons

至少：

```text
intentional optimization
environment upgrade
JVM upgrade
PostgreSQL upgrade
schema/index change
workload change
dataset scale change
```

---

# 216. Baseline Change Audit

记录：

```text
old baseline
new baseline
reason
reviewer
```

---

# 217. No Auto Baseline

CI不能：

```text
candidate slower
→ update baseline
```

---

# 218. Performance Regression Evidence

如果 release变慢：

必须能回答：

```text
which scenario
which percentile
which resource
which operation
which environment
```

---

# 219. Profiling

对 regression调查可使用：

```text
JFR
async-profiler
PostgreSQL plan/statistics
browser trace
```

---

# 220. Profiling Is Diagnostic

不作为日常 mandatory benchmark输出。

---

# 221. JFR

推荐 test/perf环境开启：

```text
bounded recording
```

生产另由 observability policy。

---

# 222. Profiler Overhead

报告必须标：

```text
profiling enabled
```

不可与 baseline直接比较，除非 baseline同样配置。

---

# 223. JVM

环境 fingerprint记录：

```text
heap
GC
JVM args hash
```

---

# 224. GC

至少记录：

```text
pause count/time
heap after GC
allocation pressure if available
```

---

# 225. Allocation Benchmark

纯 Strategy/Indicator可关注：

```text
allocations/op
```

如 JMH可测。

---

# 226. No Premature Zero-Allocation Goal

正确性/可维护性优先。

---

# 227. Database Cache State

Query benchmark必须标：

```text
warm/cold/mixed
```

---

# 228. OS Cache

真正 cold OS cache在 CI难稳定控制。

若无法控制：

```text
document limitation
```

不能假装 cold。

---

# 229. PostgreSQL Cache

可通过：

```text
working set > memory
```

模拟更真实压力，

但属于 PERF_LARGE。

---

# 230. Query Plan

12J计划证据与 load结果同时保存。

---

# 231. Lock Contention Scenarios

至少：

```text
capital admission contention
same Position exit contention
job claim contention
API idempotency contention
```

---

# 232. Contention Metric

记录：

```text
lock wait
deadlock
retry
latency
goodput
```

---

# 233. Deadlock

性能 test中出现 deadlock：

默认：

```text
FAIL
```

除非 scenario专门测试 deadlock/recovery。

---

# 234. Expected Deadlock Scenario

若专门 fault test：

重点是：

```text
bounded recovery
no external duplicate
```

---

# 235. Pool Saturation

测试：

```text
Hikari pending
acquire latency
```

---

# 236. Pool Saturation Is Not Success

即使 throughput维持，

如果关键 headroom被吃光：

```text
budget fail/warning
```

---

# 237. Research Isolation Scenario

正式：

```text
steady Live/Recovery synthetic flow
+
ramp Research
```

断言：

```text
Live p95/p99 within budget
Recovery queue age within budget
Research gets throttled first
```

---

# 238. Maintenance Isolation Scenario

同样：

```text
archive/purge load
```

不得拖垮 Live。

---

# 239. Redis Loss Scenario

```text
steady Live/read load
→ Redis shutdown
→ observe fallback
→ cache rebuild
```

断言：

```text
correctness unchanged
DB fallback bounded
no stampede
```

---

# 240. Database Pressure Scenario

在 perf env：

```text
simulate/induce heavy Research
```

不能：

```text
fill disk destructively without bounded guard
```

---

# 241. Capacity Pressure Simulation

可通过：

```text
lower test thresholds
```

触发 12J pressure logic，

而不是实际把磁盘打满。

---

# 242. Safety Integration Assertion

验证：

```text
HIGH
→ Research/Maintenance throttled

CRITICAL
→ 10D restriction request
```

但 test env不真正 Live。

---

# 243. No Auto Re-Arm

pressure恢复：

```text
restriction remains latched
```

直到正式 re-arm。

---

# 244. Market Burst Scenario

即使真实15m candle低频，

可以模拟：

```text
many symbols close same second
```

测试批量闭线边界。

---

# 245. Kline Close Fan-In

关注：

```text
event queue
DB insert
indicator CPU
strategy eval
decision persistence
```

---

# 246. Position Fan-Out

同一个 StrategyVersion管理多 Position：

测：

```text
exit evaluation O(N)
```

---

# 247. V1 Max Positions

初始业务可能：

```text
~10
```

但 benchmark可：

```text
10 / 100 / 1000 synthetic
```

只作为算法 scaling研究。

不把 1000解释成 production requirement。

---

# 248. Complexity Evidence

对关键 algorithm可报告：

```text
scaling trend
```

---

# 249. No Hidden Quadratic Growth

大量 Position/Indicator scenario应检查：

```text
unexpected superlinear behavior
```

---

# 250. Backtest Streaming

长 Dataset应：

```text
memory bounded
```

---

# 251. Backtest No Whole Dataset Load

若正式实现要求 streaming：

perf test断言：

```text
heap does not scale linearly with entire dataset size beyond expected buffers
```

---

# 252. Experiment Concurrency

测试：

```text
candidate run count
```

受：

```text
Research admission
```

限制。

---

# 253. AI Provider Load

V1不压测第三方 AI provider作为核心 gate。

只测试：

```text
QSP client concurrency/budget/backpressure
```

通过 fake provider。

---

# 254. AI Fake Provider

支持：

```text
fixed latency
rate limit
timeout
invalid structured response
```

---

# 255. AI Core Independence

AI fake provider严重变慢：

```text
Live core unaffected
```

是 performance isolation test。

---

# 256. Notification Provider

同理：

```text
fake provider
```

验证 failure/backlog不会拖 Live。

---

# 257. Archive Load

测试：

```text
streaming
compression
checksum
repository write
```

使用 fake/local archive repository。

---

# 258. Purge Load

使用：

```text
bounded approved synthetic PurgePlan
```

验证：

```text
batch
WAL
DB headroom
```

---

# 259. Backup Performance

12C backup duration可记录：

```text
artifact size
throughput
```

但不把备份性能测试和业务 API load混成一项。

---

# 260. Restore Performance

记录：

```text
restore time
verification time
```

反馈给：

```text
RTO evidence
```

---

# 261. RTO

Restore perf可支持：

```text
RTO planning
```

但不自动承诺生产 RTO。

---

# 262. Storage Performance

如果环境 storage class不同：

baseline不兼容。

---

# 263. Disk IO

如可采集：

```text
read/write throughput
IOPS
latency
```

否则标：

```text
not available
```

---

# 264. Container CPU Quota

必须记录。

---

# 265. CPU Throttling

容器环境采集：

```text
throttled time
```

如可用。

---

# 266. No Host Oversubscription Blindness

CI shared env必须标：

```text
noise-prone
```

---

# 267. Metrics Synchronization

Performance run开始前：

```text
mark runId/time window
```

结束后：

```text
collect matching telemetry window
```

---

# 268. Run ID Metrics

不要把 performanceRunId作为长期 metrics label。

可用于：

```text
logs/report correlation
```

---

# 269. Trace Sampling

load test期间：

```text
full tracing
```

可能显著增加 overhead。

因此 profile必须明确：

```text
tracing mode
```

---

# 270. Baseline Tracing

baseline与candidate：

```text
same tracing policy
```

---

# 271. Logging

load test不要开启：

```text
DEBUG per request
```

除非 benchmark目标就是 logging overhead。

---

# 272. Log Volume

记录：

```text
log bytes/rate
```

可作为 overload signal。

---

# 273. Error Storm

错误场景测试：

```text
log amplification
```

不能导致磁盘爆炸。

---

# 274. SSE Event Rate

测试中记录：

```text
published
delivered
dropped due slow client
resync requested
```

---

# 275. No Silent Event Loss

如果 bounded slow-client policy丢 projection buffer：

必须：

```text
disconnect/resync
```

而不是静默缺事件。

---

# 276. API Connection Pool

HTTP server thread/eventloop要：

```text
bounded
```

具体由 Spring server配置。

---

# 277. Blocking Calls

如使用 servlet模型，

DB/network阻塞受：

```text
thread pool
```

保护。

V1不要求 reactive rewrite。

---

# 278. No Performance-Driven Reactive Rewrite

除非 evidence证明需要。

---

# 279. Serialization Cost

大 DTO/page：

测试：

```text
JSON serialization
response bytes
```

---

# 280. Response Size Budget

关键 list endpoint可定义：

```text
max expected response bytes
```

---

# 281. Compression

如果启用 HTTP compression：

baseline必须固定相同 policy。

---

# 282. TLS

Dedicated environment若包含 TLS，

记录：

```text
TLS enabled
```

否则不能直接比较网络 latency。

---

# 283. Authentication Overhead

Operator API load应包含：

```text
normal auth path
```

但不压测真实外部 IdP每请求。

---

# 284. Auth Token

使用：

```text
test issuer/token
```

不生产 secret。

---

# 285. Login Load

单独 scenario可测 auth integration，

但不是 trading throughput核心。

---

# 286. Rate Limiter

API load必须验证：

```text
rate-limited work returns 429
```

且未接受的 command：

```text
does not execute
```

---

# 287. Idempotency + Rate Limit

测试顺序语义：

```text
same logical request
```

不能因为 rate limiter而产生两个 command。

---

# 288. DB Idempotency Table Hotspot

高并发 same/different key scenario观察：

```text
unique-index contention
latency
deadlocks
```

---

# 289. Job Claim Hotspot

大量 worker/queue：

```text
SKIP LOCKED
```

测：

```text
claim throughput
contention
fairness
```

---

# 290. Queue Fairness

不能要求严格公平，

但不能：

```text
low priority forever starvation
```

若 policy不允许。

---

# 291. Priority Starvation

测试持续高 priority时：

```text
normal/low queue behavior
```

并文档。

---

# 292. Live Critical Dominance

允许：

```text
critical priority dominates
```

但系统需：

```text
bounded backlog observability
```

---

# 293. Soak Data Cleanup

soak生成大量 test data，

结束后：

```text
isolated environment teardown
```

不要靠生产 retention。

---

# 294. Performance DB

使用：

```text
dedicated database/schema
```

---

# 295. No Shared Developer DB

正式 baseline不要跑在多人共享开发 DB。

---

# 296. Environment Reset

Baseline run前：

```text
known schema
known dataset
known config
known cache state
```

---

# 297. Database Statistics

如果 query plan依赖：

```text
ANALYZE
```

setup必须执行固定流程。

---

# 298. Vacuum State

baseline若受 bloat影响：

需要：

```text
documented DB state
```

---

# 299. Benchmark Repetition

Dedicated env建议：

```text
multiple independent repetitions
```

---

# 300. Result Aggregation

不只取：

```text
best run
```

---

# 301. No Cherry-Pick

正式 baseline禁止：

```text
run 10 times, publish fastest
```

---

# 302. Representative Result

使用：

```text
all required repetitions
```

汇总：

```text
median/variation
```

或 policy规定。

---

# 303. Outlier Run

只有明确：

```text
environment/infrastructure failure evidence
```

才可排除。

---

# 304. Excluded Run Audit

记录：

```text
why excluded
```

---

# 305. Warmup Failure

如果系统未达到稳定 warmup条件：

```text
run INDETERMINATE
```

---

# 306. Steady-State Check

可定义：

```text
throughput/latency/resource variation within broad band
```

作为 measurement开始条件。

---

# 307. Cooldown Check

确保：

```text
queues converge
connections return
heap stabilizes
```

---

# 308. Cooldown Failure

即使 measurement看似 PASS，

若：

```text
backlog never drains
```

结果：

```text
FAIL/WARNING
```

按 scenario。

---

# 309. Error Budget In Perf Test

`errorRateCeiling`：

不等于生产 SLO error budget。

只是：

```text
scenario test threshold
```

---

# 310. Expected Reject Budget

应从 error rate中：

```text
separate
```

---

# 311. Performance Correctness Hash

可计算：

```text
PerformanceCorrectnessFingerprint
```

覆盖：

```text
expected counts
economic state summary
duplicate count
invariant results
```

---

# 312. Economic Summary

例如：

```text
ordersCreated
fillsApplied
positionsOpened/Closed
capital totals
PnL totals
```

只用于 synthetic scenario validation。

---

# 313. No Production Profit Benchmark

不把：

```text
PnL higher
```

作为性能 PASS。

---

# 314. Benchmark Side Effects

所有 performance side effects：

```text
test environment only
```

---

# 315. Performance RBAC

向 12A 可增加：

```text
PERFORMANCE_READ
PERFORMANCE_RUN_MANAGE
PERFORMANCE_BASELINE_MANAGE
PERFORMANCE_POLICY_MANAGE
```

---

# 316. Human-Only

生产治理至少：

```text
PERFORMANCE_BASELINE_MANAGE
PERFORMANCE_POLICY_MANAGE
```

Human-only。

---

# 317. SYSTEM CI Actor

可：

```text
run performance scenarios
collect evidence
evaluate budgets
```

不能：

```text
accept new baseline
change budget
waive gate
```

---

# 318. AI Boundary

AI可：

```text
summarize regression
suggest hotspot investigation
suggest scenario additions
```

不能：

```text
change production perf budget
accept baseline
approve waiver
execute production stress
```

---

# 319. Performance Audit

至少：

```text
PERFORMANCE_POLICY_ACTIVATED
PERFORMANCE_BASELINE_ACCEPTED
PERFORMANCE_BASELINE_RETIRED
PERFORMANCE_RUN_COMPLETED
PERFORMANCE_GATE_FAILED
PERFORMANCE_WAIVER_APPROVED
```

---

# 320. Persistence

建议：

```text
performance_budget_policy
performance_budget_policy_version
performance_baseline
performance_run
performance_evidence_ref
performance_regression_comparison
performance_audit
```

---

# 321. Raw Histograms

不存 PostgreSQL大 blob。

保存：

```text
artifact ref/hash
```

---

# 322. Frontend

新增：

```text
System / Performance
System / Performance Baselines
System / Load Tests
System / Soak Tests
```

---

# 323. Performance Overview

展示：

```text
scenario
last run
gate result
environment
dataset
p50/p95/p99
throughput
goodput
error rate
resource summary
baseline diff
```

---

# 324. No Single Performance Score

禁止：

```text
Performance Score 92/100
```

---

# 325. Baseline Page

展示：

```text
environment fingerprint
workload hash
dataset hash
artifact hash
accepted by
accepted at
```

---

# 326. Incompatible Comparison

UI明显：

```text
Not directly comparable
```

---

# 327. Saturation Page

展示：

```text
load step
goodput
p99
errors
queue
CPU
DB pool
```

---

# 328. Soak Page

展示趋势：

```text
heap after GC
threads
connections
Redis keys
queue depth
latency
```

---

# 329. No Production “Run Stress Test” Button

V1生产 UI：

```text
read evidence only
```

---

# 330. Performance Lab Trigger

如果有专用环境：

可以未来/现在 operator UI触发，

但：

```text
environment guard
```

必须证明：

```text
non-production
```

---

# 331. API

建议：

```text
GetActivePerformancePolicyQuery
ListPerformanceRunsQuery
GetPerformanceRunQuery
GetPerformanceEvidenceQuery
ListPerformanceBaselinesQuery
GetPerformanceBaselineQuery
ListRegressionComparisonsQuery
AcceptPerformanceBaselineCommand
RetirePerformanceBaselineCommand
```

---

# 332. Run Trigger API

V1可以不暴露通用 production API。

CI/scripts直接运行 harness。

---

# 333. No Arbitrary Target URL

Performance harness配置 target：

```text
approved environment profile
```

不能用户输入任意 URL造成 SSRF/load abuse。

---

# 334. Environment Guard

正式 run前：

```text
environment identity check
```

如果检测：

```text
PRODUCTION
```

则：

```text
hard fail
```

除非 scenario明确：

```text
safe production smoke
```

且通过专用 read-only policy。

---

# 335. Production Smoke Policy

```text
PerformanceProductionSmokePolicy
├── allowed
├── allowedScenarios
├── maxRate
├── maxDuration
├── readOnlyOnly
└── policyHash
```

V1默认：

```text
allowed = false
```

---

# 336. Real Exchange Guard

performance profile下：

```text
BinanceExecutionGateway production mutation
```

必须硬禁。

---

# 337. Fake/Testnet Only

外部执行性能：

```text
FakeExchange
or
dedicated testnet optional
```

---

# 338. Testnet Load Limit

即使 Testnet：

```text
respect provider limits
```

不做 abusive load。

---

# 339. Testnet Evidence

不能和 FakeExchange benchmark直接比较。

---

# 340. Public Market Data Load

可以读取：

```text
recorded public market fixture
```

不持续打生产 Binance高频 REST。

---

# 341. External API Courtesy

不把第三方当 load target。

---

# 342. Performance Test Secrets

使用：

```text
test-only credentials
```

由 12B管理。

---

# 343. Reports Secret Scan

12K secret sentinel继续适用。

---

# 344. Performance Report

至少：

```text
summary.md/json
latency histogram
throughput timeline
resource timeline
errors
correctness assertions
environment fingerprint
workload manifest
dataset manifest
```

---

# 345. Report Reproducibility

报告必须含：

```text
run command
profile
seed
artifact digest
```

---

# 346. Report Hash

SHA-256。

---

# 347. Performance Manifest

```text
PerformanceRunManifest
├── runId
├── scenarioVersion
├── workloadHash
├── datasetHash
├── environmentHash
├── buildHash
├── configSnapshotHash
├── tracingPolicy
├── logPolicy
├── warmupPolicyHash
├── measurementPolicyHash
└── manifestHash
```

---

# 348. Config Snapshot

性能结果绑定：

```text
QSP 12G ConfigSnapshot hash
```

---

# 349. Feature Flags

绑定：

```text
FeatureFlagSnapshot hash
```

如影响行为。

---

# 350. Risk/Strategy

涉及 trading pipeline scenario时绑定：

```text
StrategyVersion hash
RiskPolicy hash
```

或 synthetic test policy ref。

---

# 351. No Hidden Config Drift

Run开始/结束：

```text
compare config revision/hash
```

如果中途变化：

```text
INDETERMINATE
```

除非 scenario专门测试 dynamic change。

---

# 352. No Deployment During Baseline

baseline run期间：

```text
deployment/change freeze
```

---

# 353. Dynamic Config Scenario

如专门测试：

```text
config convergence under load
```

则另建 scenario，

不能混进普通 baseline。

---

# 354. GC Warmup

JMH自动处理。

服务 load test：

```text
warmup until stable-ish
```

---

# 355. JVM Startup Benchmark

若要测：

```text
application startup
```

必须独立 scenario。

---

# 356. Startup Metrics

可记录：

```text
process start
Spring ready
DB ready
LiveReadiness eligibility after reconciliation
```

但最后一个取决于 fixture。

---

# 357. Startup ≠ Live Ready

继续保持。

---

# 358. Restart Recovery Perf

scenario：

```text
run load
crash app
restart
recover
```

记录：

```text
time to application ready
time to recovered domain consistency
```

---

# 359. Crash Under Load

仅 performance/test env。

---

# 360. Correctness After Crash

比恢复速度更重要。

---

# 361. Thread Pool Saturation

观察：

```text
active
queue
rejection
```

---

# 362. No Unbounded Executors

12H invariant也由 perf test验证。

---

# 363. HTTP Client Pool

load generator自己的：

```text
connection pool
```

要足够且可观察，

否则误判 server。

---

# 364. DNS

perf env最好固定：

```text
resolved endpoint
```

避免 DNS噪音。

---

# 365. Clock Sync

多机 perf：

```text
NTP/time sync
```

至少记录 offset。

---

# 366. Client-Side Latency

以：

```text
monotonic clock
```

测量。

---

# 367. Server-Side Latency

Micrometer作为辅助。

---

# 368. Network Latency Separation

若需要：

```text
client observed
server internal
```

同时报告。

---

# 369. Do Not Subtract Unreliable Numbers

不要简单：

```text
client latency - server latency = network
```

若 clocks/definitions不同。

---

# 370. Error Sampling

高错误量时：

```text
aggregate by stable error code
```

避免保存每个 body。

---

# 371. Error Cardinality

按：

```text
error group/code
```

bounded。

---

# 372. Performance Observability Metrics

建议：

```text
qsp_perf_runs_total{scenario_group,result}
qsp_perf_gate_total{scenario_group,result}
qsp_perf_regressions_total{scenario_group,class}
qsp_perf_saturation_load{scenario_group}
qsp_perf_goodput{scenario_group}
qsp_perf_error_rate{scenario_group}
qsp_perf_generator_health{scenario_group,status}
```

---

# 373. Runtime App Metrics

继续复用 12D/12J，

不为 perf复制第二套业务 metrics。

---

# 374. No Run ID Metric Label

---

# 375. Alerts

性能测试环境可有：

```text
PERF_CORRECTNESS_VIOLATION
PERF_LOAD_GENERATOR_SATURATED
PERF_DB_POOL_EXHAUSTED
PERF_UNBOUNDED_QUEUE
PERF_MEMORY_GROWTH
PERF_REGRESSION_DETECTED
```

---

# 376. Production Alert Separation

perf env alerts不能污染生产 on-call。

---

# 377. Runbook

Codex 必须生成：

```text
docs/runbooks/PERFORMANCE-TESTING.md
docs/runbooks/PERFORMANCE-REGRESSION.md
docs/runbooks/LOAD-SATURATION.md
docs/runbooks/SOAK-TEST.md
docs/runbooks/PERFORMANCE-ENVIRONMENT.md
```

---

# 378. PERFORMANCE-TESTING

至少：

```text
select scenario
verify non-production environment
verify workload/dataset/config
warmup
run
collect resources
validate correctness
compare baseline
publish evidence
```

---

# 379. PERFORMANCE-REGRESSION

至少：

```text
verify environment compatibility
verify dataset/workload hash
identify percentile/resource regression
check load generator
check DB plans
check GC
check deployment/config drift
profile if needed
never auto update baseline
```

---

# 380. LOAD-SATURATION

至少：

```text
ramp plan
safety cutoffs
goodput
tail latency
queue growth
resource bottleneck
overload behavior
cooldown
```

---

# 381. SOAK-TEST

至少：

```text
known steady load
duration
heap-after-GC
threads
connections
Redis keys
queues
latency drift
stop conditions
evidence
```

---

# 382. PERFORMANCE-ENVIRONMENT

至少：

```text
hardware/CPU quota
memory
JVM
PostgreSQL
Redis
storage
network
test credentials
production guards
reset procedure
dataset seed
```

---

# 383. Implementation Tasks

## Task 1 — Performance Domain Metadata

实现：

```text
PerformanceScenario
PerformanceWorkloadModel
PerformanceDatasetProfile
PerformanceEnvironmentFingerprint
PerformanceRun
PerformanceEvidence
PerformanceBaseline
PerformanceRegressionComparison
PerformanceBudgetPolicy
```

## Task 2 — Performance Harness

建立统一：

```text
scenario runner
manifest
result collector
correctness assertions
artifact reporter
```

## Task 3 — JMH

为：

```text
Indicator
Signal
StrategyRuntime
hash/canonicalization
```

建立 microbenchmarks。

## Task 4 — Load Tool

引入一个 approved tool，优先：

```text
Gatling Java DSL
```

覆盖 API/SSE。

## Task 5 — Dataset Generator

seeded生成：

```text
Market
Orders/Fills
Positions
Jobs
Audit/Research
```

profile。

## Task 6 — Fake External Systems

复用/扩展 12K：

```text
FakeExchange
FakeMarket
FakeAIProvider
FakeNotificationProvider
```

支持 deterministic latency/fault。

## Task 7 — API Scenarios

实现第 87～93 节。

## Task 8 — SSE Scenarios

实现第 94～99 节。

## Task 9 — Market Scenarios

实现第 100～103 节。

## Task 10 — Strategy Benchmarks

实现 PURE/PIPELINE/MULTI_POSITION。

## Task 11 — Trading Scenarios

实现第 109～116 节。

## Task 12 — Job Scenarios

实现第 117～119 节。

## Task 13 — Backtest / Research Scenarios

实现第 120～124 节。

## Task 14 — Database Scenarios

复用 12J registered operations。

## Task 15 — Redis Scenarios

实现第 129～131 节。

## Task 16 — Frontend Perf Smoke

Playwright采集关键页面 timing/memory趋势。

## Task 17 — Saturation Harness

实现 ramp + cutoffs。

## Task 18 — Soak Harness

实现 sustained load + leak trends。

## Task 19 — Recovery Perf

实现 Market/Order/Account/Restart recovery场景。

## Task 20 — Baseline / Regression

实现 compatibility + immutable baseline。

## Task 21 — Budget Gate

实现 scenario budget evaluation。

## Task 22 — CI Profiles

实现：

```text
perf-smoke
perf-critical
perf-release
perf-soak
```

## Task 23 — Release Integration

12K/12E/10F消费 PerformanceEvidence。

## Task 24 — RBAC

扩展 12A。

## Task 25 — Frontend

实现 Performance/Baseline/Load/Soak read views。

## Task 26 — Persistence

Flyway + jOOQ实现 metadata tables。

## Task 27 — Observability

集成现有 metrics并输出 perf报告。

## Task 28 — Runbooks

生成第 377 节文件。

## Task 29 — Tests

测试 performance harness自身。

---

# 384. Required P0 Scenario Catalog

至少：

```text
P0-MARKET-CLOSED-KLINE-PIPELINE
P0-STRATEGY-EVALUATION
P0-TRADING-END-TO-END-FAKE-EXCHANGE
P0-ORDER-FILL-EVENT-BURST
P0-UNKNOWN-ORDER-RECOVERY
P0-ACCOUNT-RECONCILIATION
P0-API-IDEMPOTENCY-CONCURRENCY
P0-JOB-CRITICAL-QUEUE-ISOLATION
P0-DATABASE-CRITICAL-OPERATIONS
P0-RESEARCH-VS-LIVE-ISOLATION
```

---

# 385. Required P1 Scenario Catalog

至少：

```text
P1-SSE-MANY-CONNECTIONS
P1-SSE-SLOW-CLIENTS
P1-API-READ-HEAVY
P1-CURSOR-HISTORY
P1-BACKTEST-LONG-DATASET
P1-BACKTEST-CONCURRENT-RUNS
P1-REDIS-DOWN-FALLBACK
P1-REDIS-REBUILD-STAMPEDE
P1-ARCHIVE-STREAMING
P1-PURGE-BOUNDED-BATCH
P1-RESTART-RECOVERY
```

---

# 386. Required Correctness Checks By Scenario

## P0-MARKET-CLOSED-KLINE-PIPELINE

```text
unique Kline
closed-only
one evaluation per key
no historical fresh edge
```

## P0-STRATEGY-EVALUATION

```text
semantic fingerprint fixed
no future data
```

## P0-TRADING-END-TO-END-FAKE-EXCHANGE

```text
one Order per ExecutionRequest
no duplicate Fill
capital conservation
Position valid
```

## P0-UNKNOWN-ORDER-RECOVERY

```text
zero second submit
same clientOrderId query
final reconciled state
```

## P0-API-IDEMPOTENCY-CONCURRENCY

```text
one command per logical key
different payload conflict
```

## P0-JOB-CRITICAL-QUEUE-ISOLATION

```text
Research cannot starve critical/recovery
fencing valid
```

## P0-DATABASE-CRITICAL-OPERATIONS

```text
correct query result
required index
bounded admission
no unsafe retry
```

---

# 387. Stress Test Safety Matrix

必须定义：

```text
scenario
max load
max duration
DB safety cutoff
heap cutoff
queue cutoff
correctness cutoff
operator abort mechanism
```

---

# 388. Abort

Performance harness必须支持：

```text
graceful abort
```

---

# 389. Hard Abort

如 correctness violation：

```text
stop new load immediately
```

等待：

```text
in-flight bounded completion/cancellation
```

---

# 390. No Process `kill -9` As Normal Stop

除非 crash scenario。

---

# 391. Cleanup

run结束：

```text
stop load
cooldown
collect evidence
verify correctness
teardown isolated environment
```

---

# 392. Test Failure Semantics

分类：

```text
PERFORMANCE_REGRESSION
CORRECTNESS_FAILURE
LOAD_GENERATOR_FAILURE
ENVIRONMENT_FAILURE
TOOLING_FAILURE
INDETERMINATE
```

---

# 393. Correctness Failure

最高优先：

```text
FAIL
```

---

# 394. Load Generator Failure

```text
INDETERMINATE
```

不是 server PASS。

---

# 395. Environment Failure

例如：

```text
noisy shared runner
disk throttled unexpectedly
```

可 rerun，

但必须保留旧 evidence。

---

# 396. Performance Regression

如果 correctness仍正确但预算失败：

```text
FAIL/WARNING
```

按 policy。

---

# 397. Tooling Failure

比如 Gatling report parse失败：

```text
INDETERMINATE
```

---

# 398. Baseline Acceptance Test

必须验证：

```text
only compatible accepted run
Human permission
immutable
audit
```

---

# 399. Baseline Retirement

新 baseline激活后旧 baseline：

```text
RETIRED
```

历史 comparison仍保留。

---

# 400. Multiple Baselines

可按：

```text
environment class
scenario
```

分别存在。

---

# 401. No Cross-Environment Baseline Mix

---

# 402. Performance Policy Test

所有 budget typed：

```text
BigDecimal/Duration/Long
```

不使用 double。

---

# 403. Percentile Parsing

报告 parser必须保留：

```text
decimal precision
```

---

# 404. Histogram Merge

若分布式 generator未来存在：

需正确：

```text
merge histograms
```

不能平均 p99。

V1单/少量 generator可先不实现 distributed merge。

---

# 405. Important Statistical Rule

绝不：

```text
average(p99 of shards)
```

作为整体 p99。

---

# 406. CI Shards

如果 load分 shard：

原始 histogram需合并，

或：

```text
each shard separately classified
```

---

# 407. Throughput Aggregation

可求和：

```text
completed counts
```

但时窗必须一致。

---

# 408. Error Rate

```text
failed / attempted
```

同时单列：

```text
expected rejections
```

---

# 409. Goodput Formula

建议：

```text
Goodput =
count(successful operations
      AND latency <= scenario latency criterion
      AND correctness valid)
/
measurement duration
```

---

# 410. Goodput Is Scenario-Specific

---

# 411. Queue Growth

记录：

```text
initial depth
max depth
final depth
slope
```

---

# 412. Queue Convergence

cooldown后：

```text
depth returns to expected steady level
```

---

# 413. Backlog That Never Drains

即使 response latency看似可以：

```text
FAIL
```

对需要稳定处理的 scenario。

---

# 414. Memory Growth

Soak：

```text
heap-after-GC slope
```

而不是：

```text
raw heap used at arbitrary instant
```

---

# 415. Thread Growth

线程 count持续增长：

```text
potential leak
```

---

# 416. Connection Growth

DB/HTTP连接不应：

```text
monotonically leak
```

---

# 417. Redis Key Growth

有 TTL的 runtime key应：

```text
reach bounded steady state
```

---

# 418. SSE Client Churn

连接/断开循环：

验证：

```text
no listener/subscription leak
```

---

# 419. File Descriptor Churn

如可观察：

测试：

```text
SSE/network/file workloads
```

无泄漏。

---

# 420. Archive File Handles

streaming归档必须关闭。

---

# 421. Compression CPU

Archive perf报告：

```text
throughput vs CPU
```

不自动选最高压缩级。

---

# 422. Performance Optimization Process

正式：

```text
Evidence
→ Hypothesis
→ Change
→ Correctness Tests
→ Benchmark
→ Regression Comparison
→ Review
```

---

# 423. No Optimize By Guess

---

# 424. Optimization Must Preserve Fingerprint

对 deterministic pipeline：

```text
before/after semantic fingerprint same
```

---

# 425. Query Optimization

必须：

```text
same result set/order
```

---

# 426. Parallelization Optimization

必须：

```text
same final economic state
```

并测试：

```text
event ordering / race
```

---

# 427. Cache Optimization

必须：

```text
cache miss path identical authoritative result
```

---

# 428. Batch Optimization

必须：

```text
same idempotency / transaction semantics
```

---

# 429. Async Optimization

不得把：

```text
durable synchronous requirement
```

偷偷改成：

```text
fire-and-forget
```

---

# 430. Database Batch Size

性能测量后调整，

但：

```text
bounded
```

---

# 431. Job Claim Batch

同样：

```text
measured + bounded
```

---

# 432. SSE Batch/Coalescing

如果未来做：

```text
projection coalescing
```

必须：

```text
not lose authoritative state
subject revision preserved
```

---

# 433. Frontend Coalescing

UI可以丢中间 projection updates，

前提最终：

```text
latest revision correct
```

---

# 434. Market Data Cannot Coalesce Closed Klines

生产 Strategy路径：

```text
every accepted closed Kline
```

必须处理。

---

# 435. Performance Test Review Checklist

每个 scenario review：

```text
What is target?
What is arrival model?
What is dataset size?
What is cache state?
What is environment?
What is warm-up?
What is measurement?
What percentiles?
What goodput?
What expected rejects?
What correctness assertions?
What resource metrics?
What stop conditions?
What baseline?
What limitations?
```

---

# 436. Definition Of Done

性能相关优化不能 Done，除非：

```text
functional tests PASS
determinism/correctness preserved
relevant perf scenario run
evidence attached
no new safety regression
```

---

# 437. Regression Fix

如果修性能回归：

必须保留：

```text
before evidence
after evidence
```

---

# 438. Performance Incident Integration

生产出现性能事故：

Postmortem可要求：

```text
new scenario
new budget
new saturation test
new soak assertion
```

---

# 439. No Production Benchmark Auto-Replay

事故后不自动：

```text
stress production
```

---

# 440. Quality Gate Integration

12K增加：

```text
PerformanceEvidence
```

作为 required suite input。

---

# 441. Quality Evidence Link

```text
QualityEvidence
→ PerformanceEvidenceRef
```

---

# 442. Non-Waivable Performance Correctness

至少：

```text
duplicate economic effect
capital/PnL invariant
idempotency
Recovery correctness
critical queue isolation
```

---

# 443. Runbooks Must Be Versioned

跟 code一起。

---

# 444. Test Of Performance Harness

必须测试：

```text
manifest generation
hashes
budget evaluation
baseline compatibility
wrong environment guard
production target rejection
report parsing
missing metric handling
```

---

# 445. Test — Environment Guard

target production：

```text
hard fail
```

---

# 446. Test — Production Exchange Guard

performance profile：

```text
real mutation unavailable
```

---

# 447. Test — Same Scenario Deterministic Fixture

dataset hash相同。

---

# 448. Test — Config Drift During Run

run INDETERMINATE。

---

# 449. Test — Warmup Excluded

metrics不包含warmup。

---

# 450. Test — Missing Warmup Stability

INDETERMINATE。

---

# 451. Test — p99 Sample Insufficient

typed INDETERMINATE metric。

---

# 452. Test — Error Count Included

吞吐不隐藏 failures。

---

# 453. Test — Expected Reject Separate

pass。

---

# 454. Test — Generator Saturated

server result INDETERMINATE。

---

# 455. Test — Same Key Idempotency Burst

one logical command。

---

# 456. Test — Trading Duplicate Event Burst

one economic effect。

---

# 457. Test — UNKNOWN Recovery Burst

zero resubmit。

---

# 458. Test — Research Saturation

critical/recovery budget maintained。

---

# 459. Test — Maintenance Saturation

same。

---

# 460. Test — Redis Down

correctness unchanged。

---

# 461. Test — Redis Stampede

bounded fallback。

---

# 462. Test — SSE Slow Client

bounded memory + resync。

---

# 463. Test — SSE Reconnect Storm

no unbounded resource growth。

---

# 464. Test — Backtest Long Dataset

bounded memory。

---

# 465. Test — Backtest Concurrent

resource admission + isolation。

---

# 466. Test — Stress Correctness Violation

run aborts immediately。

---

# 467. Test — Stress Safety Cutoff

works。

---

# 468. Test — Cooldown Queue Convergence

required。

---

# 469. Test — Soak Memory Trend

detect synthetic leak。

---

# 470. Test — Soak Thread Leak

detect。

---

# 471. Test — Soak Redis Key Leak

detect。

---

# 472. Test — Baseline Compatibility

environment mismatch → INDETERMINATE。

---

# 473. Test — Baseline Immutable

cannot edit。

---

# 474. Test — No Auto Baseline Update

pass。

---

# 475. Test — Budget Version Immutable

ACTIVE不可编辑。

---

# 476. Test — P0 Budget Failure

release gate fail。

---

# 477. Test — P0 Missing Evidence

release gate indeterminate/fail。

---

# 478. Test — Correctness Failure Cannot Waive

pass。

---

# 479. Test — Raw Histogram Not In DB

only ref/hash。

---

# 480. Test — No Run ID Metric Tag

pass。

---

# 481. Test — No Production Stress UI

route/button absent。

---

# 482. Test — No Arbitrary Target URL

pass。

---

# 483. Test — Secret Sentinel

perf reports clean。

---

# 484. Test — JMH Uses Fork/Warmup

configuration test。

---

# 485. Test — No JUnit Microbenchmark Threshold Abuse

architecture/review rule。

---

# 486. Test — Gatling/Test Tool Test Scope

not runtime dependency。

---

# 487. Test — Performance Config Binding

exact ConfigSnapshot hash。

---

# 488. Test — Feature Flag Binding

when relevant。

---

# 489. Test — Deployment During Baseline

run fails/invalidates evidence。

---

# 490. Test — Profiling Mismatch

baseline comparison incompatible。

---

# 491. Test — No Cherry-Pick

required repetitions all represented。

---

# 492. Test — Excluded Run Audit

pass。

---

# 493. Test — Queue Depth Never Drains

scenario fails。

---

# 494. Test — Goodput

excludes slow/failing operations per policy。

---

# 495. Test — Shard Percentile

cannot average p99。

---

# 496. Test — Throughput Aggregation

window aligned。

---

# 497. Test — Memory After GC

uses stable metric。

---

# 498. Test — External Testnet Separate

not baseline-compatible with fake adapter。

---

# 499. Test — Public Market Courtesy

no high-rate Binance REST target。

---

# 500. Test — Load Tool Failure

INDETERMINATE not PASS。

---

# 501. Architecture Tests

必须断言：

```text
performance code is not on production runtime dependency path
performance harness cannot access production SecretRef namespace
performance harness cannot enable LiveTradingControl
performance harness cannot arm ProductionSideEffectGuard
performance harness cannot call production Binance mutation adapter
performance code cannot change RiskPolicy/Champion
performance baseline acceptance requires Human actor
AI cannot accept baseline or performance waiver
production controllers expose no arbitrary stress-test endpoint
```

---

# 502. PostgreSQL Testcontainers

performance harness integration至少覆盖：

```text
dataset generator
query benchmark
critical indexes
idempotency contention
job contention
streaming reads
bounded purge
capacity metrics
```

---

# 503. Redis Testcontainers

至少：

```text
warm/cold
loss
restart
eviction
rebuild
stampede
```

---

# 504. Fake Exchange Load Test

必须支持：

```text
fixed latency
latency distribution
timeout-before-send
timeout-after-send
partial fills
duplicate events
out-of-order events
cancel race
```

---

# 505. No Random Unseeded Latency

Fake latency distribution：

```text
seeded
```

---

# 506. Performance Tool Version

进入：

```text
PerformanceEnvironmentFingerprint
```

---

# 507. Report Parser Version

也记录，

避免格式解析变化影响历史比较。

---

# 508. Retention

12F：

```text
PerformanceRun metadata
baseline
policy
```

属于：

```text
GOVERNANCE / OPERATIONAL
```

Raw reports按：

```text
STANDARD / EXTENDED
```

policy。

---

# 509. Privacy

perf fixtures：

```text
synthetic
```

不得包含真实个人数据。

---

# 510. Database Capacity Feedback

12J可从 performance evidence提取：

```text
connection saturation curve
WAL rate under purge
DB goodput
critical query scaling
```

仅作为 evidence。

---

# 511. Job Capacity Feedback

12H可从 performance evidence看到：

```text
queue throughput
claim latency
lease behavior
```

不自动修改 pool config。

---

# 512. Config Tuning

任何 pool/concurrency/timeout调整：

```text
12G ConfigChangeSet
```

不是 perf harness直接写生产。

---

# 513. Server Tuning

PostgreSQL/JVM/OS调整：

```text
12E ChangeRequest
```

---

# 514. Optimization Acceptance

若新配置只在 benchmark中快：

还必须：

```text
quality tests PASS
correctness PASS
production safety unchanged
```

---

# 515. Performance Documentation

建议：

```text
docs/performance/PERFORMANCE-TEST-MODEL.md
docs/performance/SCENARIO-CATALOG.md
docs/performance/BASELINE-POLICY.md
```

---

# 516. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Performance Model:
- test types:
- risk classes:
- workload model:
- arrival models:
- dataset profiles:
- environment fingerprint:

Measurement:
- warm-up:
- measurement windows:
- percentiles:
- histogram:
- throughput:
- goodput:
- error accounting:
- correctness:

Harness:
- JMH:
- load tool:
- scripts:
- reports:
- manifests:

API:
- read-heavy:
- mixed:
- idempotency burst:
- cursor history:

SSE:
- idle connections:
- active updates:
- slow clients:
- reconnect storm:
- resync:

Market:
- realtime:
- duplicate:
- out-of-order:
- gap/recovery:

Strategy:
- pure:
- pipeline:
- multi-position:
- semantic fingerprint:

Trading:
- end-to-end fake exchange:
- partial fills:
- duplicate/out-of-order events:
- UNKNOWN recovery:
- cancel race:

Jobs:
- critical/recovery isolation:
- Research saturation:
- Maintenance saturation:
- lease reclaim:

Backtest / Research:
- long dataset:
- concurrent runs:
- memory bounds:
- admission:

Database:
- critical queries:
- contention:
- pool:
- indexes/plans:

Redis:
- warm/cold:
- down:
- rebuild:
- stampede:
- eviction:

Stress:
- ramp:
- saturation:
- safety cutoffs:
- cooldown:

Soak:
- duration:
- leak indicators:
- stop conditions:

Recovery:
- Market:
- Order:
- Account:
- Restart:

Budgets:
- policy:
- scenario budgets:
- baselines:
- regression comparison:
- environment compatibility:

Quality / Release:
- perf-smoke:
- perf-critical:
- perf-release:
- perf-soak:
- 12K integration:
- 12E integration:
- 10F integration:

RBAC:
- permissions:
- Human-only:
- AI/System boundaries:

Persistence:
- ...

Frontend:
- ...

Observability:
- ...

Runbooks:
- PERFORMANCE-TESTING.md
- PERFORMANCE-REGRESSION.md
- LOAD-SATURATION.md
- SOAK-TEST.md
- PERFORMANCE-ENVIRONMENT.md

Verification:
- mvn test
- mvn verify
- perf smoke
- critical load
- report validation

Changed files:
- ...

Deferred:
- multi-region load generation
- production destructive stress tests
- real-money benchmark
- automated scaling
- automatic JVM/DB tuning
- mandatory large soak on every PR
- full browser load farm
- ML-based capacity optimization
- distributed histogram aggregation infrastructure

TODO:
- ...

Blockers:
- ...
```

---

# 517. Acceptance Criteria

完成后必须满足：

1. Benchmark ≠ Load Test。
2. Load Test ≠ Stress。
3. Stress ≠ Soak。
4. Soak ≠ Capacity Forecast。
5. Performance Test ≠ Production Capacity Proof。
6. Latency ≠ Throughput。
7. Throughput ≠ Goodput。
8. Average ≠ Tail Latency。
9. Client throughput ≠ server completed throughput。
10. HTTP 202 ≠ work completed。
11. CPU<100% ≠ healthy。
12. cache hit ≠ correctness。
13. warm cache ≠ cold cache。
14. closed-loop ≠ open-loop。
15. synthetic market ≠ historical evidence。
16. Fake Exchange ≠ real exchange。
17. Testnet ≠ production exchange latency。
18. baseline ≠ universal target。
19. budget ≠ SLO。
20. perf PASS ≠ Production Acceptance。
21. perf PASS ≠ Live Enable。
22. faster ≠ correct。
23. overload protection ≠ critical data drop。
24. no production trading credentials。
25. no real production orders。
26. no production DB load generation。
27. no production mutation。
28. result binds source/build。
29. result binds environment。
30. result binds workload。
31. result binds dataset。
32. result includes warm-up/measurement。
33. tail percentiles included。
34. attempted/accepted/completed/failed separated。
35. correctness checked under load。
36. errors not hidden。
37. drops/rejects explicit。
38. coordinated omission addressed。
39. load generator health checked。
40. critical/recovery isolation preserved。
41. harness uses normal APIs for E2E。
42. external mutation uses fake/test adapter。
43. optimization preserves economic semantics。
44. preserves idempotency。
45. preserves ordering。
46. preserves Risk/Live gates。
47. accepted baseline immutable。
48. compatible comparison only。
49. incompatible evidence INDETERMINATE。
50. resources explicit。
51. duration bounded。
52. soak stop conditions explicit。
53. stress safety cutoffs explicit。
54. reports secret-safe。
55. AI cannot approve gate/baseline。
56. test types完整。
57. risk classes完整。
58. WorkloadModel完成。
59. OPEN_LOOP完成。
60. CLOSED_LOOP完成。
61. EVENT_DRIVEN_REPLAY完成。
62. coordinated omission policy完成。
63. concurrency model完成。
64. operation mix versioned。
65. data distribution明确。
66. dataset profile完成。
67. seed/hash完成。
68. no tiny dataset false proof。
69. environment fingerprint完成。
70. shared CI noise标识。
71. dedicated env支持。
72. no laptop→production claim。
73. WarmupPolicy完成。
74. warmup排除startup/JIT。
75. cache warm/cold/mixed完成。
76. MeasurementPolicy完成。
77. p50/p95/p99完成。
78. p99.9 sample sufficiency完成。
79. histogram完成。
80. throughput分类完成。
81. Goodput完成。
82. async latency分解完成。
83. job latency分解完成。
84. market pipeline latency完成。
85. fake exchange latency独立完成。
86. P0 correctness assertions完成。
87. load不只检查2xx。
88. expected reject分离。
89. resource metrics完成。
90. saturation bottleneck分类完成。
91. load generator health完成。
92. generator saturation→INDETERMINATE。
93. network profile记录。
94. one approved load tool policy完成。
95. JMH正确配置。
96. no JUnit microbench abuse。
97. load tool test-only依赖。
98. perf source/scripts完成。
99. API scenarios完成。
100. idempotency burst完成。
101.无direct order load endpoint。
102. cursor load完成。
103. SSE scenarios完成。
104. slow clients bounded。
105. reconnect storm完成。
106. SSE correctness完成。
107. Market scenarios完成。
108. market correctness under load完成。
109. Strategy pure/pipeline/multi-position完成。
110. semantic fingerprint保持。
111. Trading scenarios完成。
112. component fixture bypass标注。
113. E2E trading chain完成。
114. trading correctness完成。
115. Recovery performance完成。
116. Recovery不能fake Fill。
117. Job scenarios完成。
118. Research saturation完成。
119. Backtest scenarios完成。
120. bars/sec等metrics完成。
121. Backtest determinism保持。
122. concurrent run isolation完成。
123. Database load复用registered ops。
124. DB saturation完成。
125. production behavior不绕admission。
126. raw query benchmark标注。
127. Redis scenarios完成。
128. Redis loss correctness保持。
129. stampede bounded。
130. Frontend perf smoke完成。
131. UI memory bound完成。
132. PerformanceBudgetPolicy完成。
133. ScenarioBudget完成。
134. no hardcoded budget。
135. SLO分离。
136. Baseline完成。
137. baseline immutable。
138. baseline change reason/audit。
139. no auto baseline rewrite。
140. regression comparison完成。
141. compatibility status完成。
142. regression PASS/WARNING/FAIL/INDETERMINATE完成。
143. shared CI broad threshold。
144. dedicated env stricter comparison。
145. SaturationDefinition完成。
146. saturation point定义完成。
147. StressRampPlan完成。
148. safety cutoffs完成。
149. correctness violation立即abort。
150. bounded beyond-saturation完成。
151. SoakPlan完成。
152. leak indicators完成。
153. soak stop conditions完成。
154. soak trend semantics完成。
155. RecoveryPerformanceScenario完成。
156. recovery metrics完成。
157. backpressure assertions完成。
158. non-critical load shedding完成。
159. critical work不可shed。
160. accepted async job不可silent drop。
161. PerformanceRun完成。
162. statuses完整。
163. cooldown完成。
164. evidence完成。
165. raw report ref/hash完成。
166. gate result完成。
167. missing metric→INDETERMINATE。
168. correctness failure→FAIL。
169. P0 gate blocks release。
170. P0 INDETERMINATE blocks release。
171. correctness cannot waiver。
172. CI perf layers完成。
173. perf-smoke完成。
174. perf-critical完成。
175. perf-release完成。
176. perf-soak完成。
177. Maven profiles/scripts完成。
178. expensive tests不进mvn test。
179. release evidence完整。
180. 10F integration完成。
181. perf PASS不冒充prod capacity。
182. 12J capacity integration完成。
183. 12D SLO分离完成。
184. 12E post-deploy only light smoke。
185. no production heavy stress。
186. no synthetic prod order。
187. baseline Human governance完成。
188. no auto baseline。
189. regression诊断信息完整。
190. profiling diagnostics完成。
191. profiling overhead标识。
192. JVM/GC fingerprint完成。
193. no zero-allocation dogma。
194. DB cache state标识。
195. cold OS cache limitation明确。
196. lock contention scenarios完成。
197. deadlock semantics完成。
198. pool saturation budget完成。
199. Research isolation scenario完成。
200. Maintenance isolation scenario完成。
201. Redis-loss isolation完成。
202. capacity pressure simulation不真打满磁盘。
203. 10D reduce-only integration完成。
204. no auto re-arm。
205. market fan-in scenario完成。
206. position scaling scenario完成。
207. scaling evidence不变production requirement。
208. no hidden quadratic check。
209. Backtest streaming memory bounded。
210. experiment concurrency admission完成。
211. AI fake-provider isolation完成。
212. notification fake-provider isolation完成。
213. archive load完成。
214. purge load完成。
215. backup/restore performance linkage完成。
216. storage profile绑定。
217. CPU quota记录。
218. telemetry time window绑定。
219. no runId metric label。
220. tracing/logging policy绑定。
221. error storm log amplification检查。
222. SSE event accounting完成。
223. no silent projection event loss。
224. no reactive rewrite requirement。
225. serialization/response size metrics完成。
226. TLS/auth policy记录。
227. rate limiter semantics完成。
228. idempotency + rate limit test完成。
229. idempotency DB hotspot完成。
230. job claim hotspot完成。
231. priority starvation观测完成。
232. soak teardown完成。
233. dedicated perf DB完成。
234. environment reset完成。
235. ANALYZE/setup固定。
236. benchmark repetitions完成。
237. no cherry-pick。
238. excluded run audited。
239. warmup failure→INDETERMINATE。
240. cooldown queue convergence完成。
241. perf error budget与SLO分离。
242. correctness fingerprint完成。
243. no profit benchmark。
244. test-only side effects完成。
245. RBAC完成。
246. baseline/policy Human-only。
247. SYSTEM CI不能accept baseline。
248. AI不能accept/waive。
249. performance audit完成。
250. metadata persistence完成。
251. raw histograms不存DB blob。
252. frontend pages完成。
253. no performance score。
254. incompatible comparison UI完成。
255. no production stress button。
256. target environment guard完成。
257. production smoke default disabled。
258. production Binance mutation guard完成。
259. testnet rate/courtesy完成。
260. performance report完整。
261. run command/seed/hash完成。
262. manifest完成。
263. config/flag hashes绑定。
264. strategy/risk refs绑定。
265. config drift during run→INDETERMINATE。
266. no deployment during baseline。
267. startup benchmark独立。
268. restart recovery perf完成。
269. crash under load test-only。
270. thread-pool saturation metrics完成。
271. load-generator HTTP pool observability完成。
272. clock/network profile完成。
273. client/server latency区分。
274. error aggregation bounded。
275. perf metrics完成。
276. perf alerts环境隔离。
277. runbooks完成。
278. harness metadata tests完成。
279. production guard tests完成。
280. dataset determinism test完成。
281. warmup tests完成。
282. p99 sample test完成。
283. error/goodput tests完成。
284. generator saturation test完成。
285. idempotency burst test完成。
286. trading duplicate burst test完成。
287. UNKNOWN recovery burst test完成。
288. Research/Maintenance saturation tests完成。
289. Redis loss/stampede tests完成。
290. SSE slow/reconnect tests完成。
291. Backtest memory/concurrency tests完成。
292. stress cutoff tests完成。
293. soak leak tests完成。
294. baseline compatibility tests完成。
295. no-auto-baseline test完成。
296. P0 gate tests完成。
297. raw report persistence tests完成。
298. no arbitrary target test完成。
299. secret sentinel test完成。
300. JMH config test完成。
301. load tool scope test完成。
302. config/flag binding tests完成。
303. profiling mismatch test完成。
304. no cherry-pick test完成。
305. queue convergence test完成。
306. goodput test完成。
307. percentile aggregation correctness完成。
308. external testnet separation完成。
309. load tooling failure→INDETERMINATE。
310. architecture tests完成。
311. PostgreSQL Testcontainers完成。
312. Redis Testcontainers完成。
313. FakeExchange deterministic latency完成。
314. tool/parser versions记录。
315. 12F retention integration完成。
316. synthetic privacy-safe fixtures完成。
317. 12J feedback完成。
318. 12H feedback完成。
319. 12G/12E tuning governance完成。
320. optimization correctness preservation完成。
321. docs/performance文件生成。
322. `mvn test`通过。
323. `mvn verify`通过。
324. perf-smoke通过。
325. P0 release scenarios满足policy。

---

# 518. Final Constraint

QSP Performance Engineering 必须始终遵循：

```text
Versioned PerformanceScenario
→ Versioned WorkloadModel
→ Reproducible DatasetProfile
→ Known EnvironmentFingerprint
→ Warm-up
→ Controlled Load
→ Measurement Window
→ Latency Histogram
→ Throughput / Goodput / Error
→ Resource Evidence
→ Correctness Assertions
→ Cooldown / Convergence
→ Baseline Comparison
→ PerformanceEvidence
→ Quality / Release Gate
```

P0 场景必须同时证明：

```text
performance
+
correctness
+
idempotency
+
resource isolation
```

Stress 必须：

```text
ramp
→ observe
→ hit bounded saturation
→ validate overload behavior
→ stop at safety cutoff
→ cooldown
```

Soak 必须：

```text
steady load
→ monitor memory/threads/connections/keys/queues
→ verify no unbounded growth
```

绝不：

```text
average latency looks good
→ PASS
```

绝不：

```text
load generator maxed out
→ declare server capacity
```

绝不：

```text
HTTP 202 fast
→ claim business completion fast
```

绝不：

```text
high throughput
→ ignore errors/rejections
```

绝不：

```text
warm cache
→ claim cold-cache performance
```

绝不：

```text
local laptop result
→ claim production capacity
```

绝不：

```text
FakeExchange result
→ claim Binance production latency
```

绝不：

```text
performance optimization
→ change Strategy / Risk / Trading semantics
```

绝不：

```text
stress test
→ production real-money orders
```

绝不：

```text
candidate slower
→ rewrite baseline
```

绝不：

```text
AI
→ accept new baseline or waive critical gate
```

绝不：

```text
Research saturation
→ consume Live/Recovery reserved capacity
```

绝不：

```text
Redis outage
→ lose authoritative business facts
```

绝不：

```text
missing/incompatible evidence
→ PASS
```

必须始终成立：

```text
PerformanceScenario
= versioned tested behavior/load definition

WorkloadModel
= explicit arrival/concurrency/operation model

DatasetProfile
= reproducible scale and state distribution

EnvironmentFingerprint
= exact benchmark execution environment

WarmupPolicy
= exclusion of unstable initialization effects

MeasurementPolicy
= defined evidence collection window

LatencyHistogram
= tail-latency evidence

Throughput
= attempted/accepted/completed work rates

Goodput
= correct work completed within scenario budget

CorrectnessAssertions
= proof performance did not corrupt semantics

SaturationPoint
= measured operating boundary, not failure by itself

SoakEvidence
= long-running leak/degradation evidence

PerformanceBaseline
= immutable compatible comparison reference

PerformanceBudget
= engineering test threshold, not production SLO

PerformanceEvidence
= artifact-bound reproducible result

QualityGate
= release decision input

ProductionAcceptance
= separate production-environment governance
```

只有当 QSP 能明确回答：

```text
这个性能数字来自哪个 build artifact？
在哪个 CPU/Memory/PostgreSQL/Redis 环境跑的？
使用哪个 dataset profile？
arrival model 是 open-loop 还是 closed-loop？
warm-up多久、正式 measurement多久？
p95/p99是多少，而不只是平均值？
attempted、accepted、completed、successful分别是多少？
Goodput是多少？
load generator自己有没有饱和？
DB pool是不是已经没有headroom？
Research压上来时 Live/Recovery延迟有没有被拖坏？
Redis断掉时 PostgreSQL有没有被cache stampede打爆？
SSE慢客户端是否造成内存无限增长？
UNKNOWN Order recovery在积压下是否仍然零重复submit？
Backtest数据变大时内存是否仍然bounded？
Stress到saturation以后queue会不会无限增长？
停止load以后backlog能不能收敛？
Soak几个小时后heap-after-GC、threads、connections是否持续上升？
这个candidate和baseline环境真的兼容吗？
这个性能优化前后业务semantic fingerprint是否一致？
```

QSP 才具备生产量化平台所需要的可解释性能工程、负载验证与回归治理能力，而不是只凭一次平均响应时间或单机吞吐数字判断“性能很好”。
