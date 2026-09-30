# QSP-12M Time Synchronization 与 Clock Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Time Synchronization / Clock Abstraction / Event Time / Processing Time / Time Drift Governance  
> **Primary Areas**: `common.time`, `infrastructure.time`, cross-module temporal contracts  
> **Backend**: Java 25 / Spring Boot 4.1.1  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A` ～ `QSP-12L` 全部正式规格
> - 特别依赖：
>   - `QSP-03B-Binance行情网关-v1.0.md`
>   - `QSP-03C-Kline处理与Closed事件-v1.0.md`
>   - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
>   - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
>   - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
>   - `QSP-05F-PnL与Profit-Exit-v1.0.md`
>   - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
>   - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
>   - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
>   - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
>   - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
>   - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
>   - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
>   - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
>   - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`

---

# 1. Objective

QSP 中的“时间”不是一个单一概念。

平台同时存在：

```text
Exchange Event Time
Market Kline Open Time
Market Kline Close Time
Fill executedAt
Order update event time
Private stream event time
QSP receivedAt
QSP processing time
Database committedAt
Scheduler scheduledFor
Job notBefore / deadlineAt
Risk UTC day
Backtest Replay Clock
Incident occurredAt
Audit recordedAt
Config activatedAt
Release deployedAt
```

如果这些时间没有正式治理，很容易出现：

```text
直接调用 Instant.now() 导致 Backtest 不可重放
Exchange 时间和本机时间混用
收到晚到 Fill 后按 receivedAt 记入错误交易日
系统时间向后跳导致 revision/timeout/lease异常
NTP 偏差导致 Binance timestamp 校验失败
Kline Close Time 和 processing time 混用导致 look-ahead
不同模块各自定义“现在”
UTC day rollover前后 Risk 计数错误
Scheduler因为 wall clock跳变重复触发 occurrence
超时使用 wall clock而不是 monotonic time
性能计时用 Instant 导致结果错误
数据库时间和 JVM 时间差异未监控
重启后把旧时间状态当成新时间事实
```

12M 正式建立：

```text
TimeSource Catalog
→ QspClock
→ SystemQspClock / ReplayQspClock / FixedQspClock
→ Event Time / Processing Time separation
→ Exchange Time Observation
→ Host Clock Observation
→ Clock Drift Evaluation
→ Time Health
→ Readiness / Safety Integration
→ Audit / Metrics / Incident
```

核心原则：

> **业务事实使用事实发生时间；处理行为使用处理时间；超时/耗时使用单调时间；回放使用 ReplayClock；生产 Live 行为必须基于受监控且足够可信的系统时间。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Event Time
≠ Processing Time

Processing Time
≠ Commit Time

Exchange Time
≠ Host Wall Clock

Wall Clock
≠ Monotonic Clock

Monotonic Duration
≠ Business Timestamp

Kline closeTime
≠ QSP receivedAt

Fill executedAt
≠ Fill receivedAt

Scheduler scheduledFor
≠ Job startedAt

Risk Day
≠ Local Calendar Day

UTC Day
≠ Operator Local Timezone Day

Replay Clock
≠ System Clock

Fixed Clock
≠ Production Clock

Clock Drift
≠ Network Latency

Clock Drift
≠ Exchange API Latency

Clock Healthy
≠ Market Ready

Clock Healthy
≠ Account Ready

NTP Synchronized
≠ Exact Zero Offset

Timestamp Order
≠ Processing Order

Late Event
≠ Invalid Event

Future-Dated Event
≠ Automatically Valid

Clock Jump
≠ Business Event

Timeout
≠ Wall-Clock Difference

Duration Measurement
≠ Instant subtraction under mutable wall clock
```

---

# 3. Core Invariants

必须永久成立：

```text
business code
must not call Instant.now() directly

business code
must not call System.currentTimeMillis() directly

business code
must not call System.nanoTime() directly except through approved monotonic abstraction

all business current-time access
must use QspClock

all deterministic replay
must use ReplayQspClock

all deterministic tests
must use FixedQspClock / ReplayQspClock

Exchange factual timestamps
must remain authoritative for Exchange facts

Fill accounting day
must use Fill.executedAt

Risk daily attribution
must use UTC

Kline strategy evaluation
must use accepted closed Kline event time

late event
must preserve original event time

receivedAt
must record QSP observation time

processing time
must not overwrite event time

timeouts
must use monotonic elapsed-time measurement where possible

performance timing
must use monotonic clock

lease/lock expiration
must use one explicitly defined shared time authority

scheduler occurrences
must be uniquely keyed by scheduledFor

clock drift
must be observable

large clock drift
must block new Live entry

severe clock uncertainty
must fail closed

clock recovery
must not auto re-arm a latched Live safety restriction

clock health
must not be inferred from one successful API call

time synchronization
must not depend on application-specific hardcoded local timezone

production default timezone
must be UTC

timestamps persisted in PostgreSQL
must preserve UTC instant semantics

frontends
must display user-local time only as presentation

frontend local timezone
must never change backend business date semantics

time arithmetic
must be explicit about inclusive/exclusive boundaries

day-boundary logic
must have boundary tests

no-look-ahead
must be enforced using event/replay time, not processing time
```

---

# 4. Scope

本规格定义：

```text
QspClock
SystemQspClock
ReplayQspClock
FixedQspClock
MonotonicTimeSource
TimePoint
DurationMeasurement
TimeSourceType
TimeAuthority
ExchangeTimeObservation
HostClockObservation
DatabaseClockObservation
ClockDriftSample
ClockDriftStatus
ClockHealth
ClockHealthPolicy
ClockJumpDetection
FutureTimestampPolicy
LateEventPolicy
UTC Day Boundary
Risk Day Calculation
Scheduler Time Semantics
Job Lease Time Semantics
Timeout Semantics
API Time Semantics
Database Time Semantics
Frontend Display Time
Time Audit
Metrics
Alerts
Readiness/Safety Integration
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
PTP hardware timestamping
GPS clock source
sub-millisecond market microstructure synchronization
exchange co-location
cross-region atomic clock service
custom NTP daemon
time-series database
distributed Lamport clock
vector clock
global event ordering service
nanosecond financial timestamp guarantee
automatic OS clock correction
automatic chrony/systemd-timesyncd reconfiguration
```

---

# 6. Time Domain Model

正式定义四类时间：

```text
EVENT_TIME
PROCESSING_TIME
WALL_CLOCK_TIME
MONOTONIC_TIME
```

---

# 7. EVENT_TIME

表示：

```text
事实实际发生的时间
```

例如：

```text
Kline.openTime
Kline.closeTime
Fill.executedAt
Exchange order update event time
```

---

# 8. PROCESSING_TIME

表示：

```text
QSP 接收/处理事实的时间
```

例如：

```text
receivedAt
processedAt
persistedAt
```

---

# 9. WALL_CLOCK_TIME

表示：

```text
当前 UTC 时间点
```

通过：

```text
QspClock
```

访问。

---

# 10. MONOTONIC_TIME

仅用于：

```text
elapsed duration
timeout
benchmark
heartbeat interval
```

不能持久化为业务时间戳。

---

# 11. QspClock

正式接口：

```java
public interface QspClock {
    Instant now();
}
```

---

# 12. SystemQspClock

生产实现：

```text
Clock.systemUTC()
```

封装。

---

# 13. ReplayQspClock

06A 已正式定义。

必须：

```text
monotonic
explicitly advanced by replay engine
one instance per run
```

---

# 14. FixedQspClock

测试实现：

```text
constant Instant
```

可支持显式 advance。

---

# 15. No Direct `Clock.systemDefaultZone()`

生产业务逻辑禁止。

---

# 16. Timezone

后端默认：

```text
UTC
```

---

# 17. JVM Timezone

生产启动建议：

```text
-Duser.timezone=UTC
```

并在 startup validation中检查。

---

# 18. OS Timezone

可不是 UTC，

但 QSP业务逻辑仍：

```text
UTC only
```

生产推荐 host也使用 UTC，降低运营歧义。

---

# 19. Frontend Timezone

只负责：

```text
display
```

例如：

```text
UTC → browser local timezone
```

---

# 20. API Time

12I：

```text
ISO-8601 UTC
```

例如：

```text
2026-09-29T12:15:30.123Z
```

---

# 21. Database Time

Java：

```text
Instant
```

PostgreSQL：

```text
TIMESTAMPTZ
```

语义：

```text
absolute instant
```

---

# 22. No `TIMESTAMP WITHOUT TIME ZONE` For Instant Facts

除非字段本身明确：

```text
local calendar semantics
```

V1极少需要。

---

# 23. LocalDate

只用于：

```text
UTC risk day
calendar-only semantics
```

不表示时刻。

---

# 24. Event Time Source Catalog

建议：

```text
MARKET_EXCHANGE
ORDER_EXCHANGE
FILL_EXCHANGE
QSP_SYSTEM
REPLAY
SCHEDULER
DATABASE
```

---

# 25. Time Authority

每类业务事实必须声明：

```text
authoritativeTimeSource
```

---

# 26. MarketKline

权威：

```text
Exchange Kline openTime / closeTime
```

---

# 27. Fill

权威：

```text
Exchange Fill executedAt
```

---

# 28. Order Lifecycle

对：

```text
exchange event time
```

保留原事实。

QSP内部状态变化另有：

```text
updatedAt
```

---

# 29. Position openedAt

继续：

```text
first entry Fill.executedAt
```

---

# 30. Position closedAt

继续：

```text
final exit Fill.executedAt
```

---

# 31. Risk Day

正式：

```text
UTC calendar day
```

---

# 32. Risk Day Function

```java
public interface RiskDayResolver {
    LocalDate riskDay(Instant eventTime);
}
```

V1：

```text
ZoneOffset.UTC
```

---

# 33. Daily Open Notional

使用：

```text
Buy Fill.executedAt
```

归属 risk day。

---

# 34. Daily Realized PnL

涉及退出 Fill：

使用：

```text
Sell Fill.executedAt
```

和正式 accounting semantics。

---

# 35. Late Fill

例如：

```text
executedAt = previous UTC day
receivedAt = current UTC day
```

必须：

```text
attribute to executedAt day
```

不能使用 receivedAt。

---

# 36. Late Fill Consequence

可能：

```text
correct historical daily counter
update current risk state
```

但不能：

```text
pretend historical control already executed
```

继续遵 10E。

---

# 37. Event Time / Received Time

所有外部事实模型至少：

```text
event/executed time
receivedAt
```

二者都保留。

---

# 38. Processing Lag

定义：

```text
processingLag =
receivedAt - eventTime
```

仅在语义适用时。

---

# 39. Negative Lag

如果：

```text
eventTime > receivedAt
```

可能是：

```text
clock offset
exchange future timestamp
timestamp precision issue
```

不能静默改成 0。

---

# 40. Future Timestamp Policy

```text
FutureTimestampPolicy
├── warningTolerance
├── rejectTolerance
├── incidentTolerance
└── policyHash
```

---

# 41. Slight Future Timestamp

在小容差内：

```text
accept + observe
```

---

# 42. Excessive Future Timestamp

根据事实类型：

```text
reject
quarantine
reconcile
```

不能直接改写 timestamp。

---

# 43. No Timestamp Clamping

禁止：

```text
eventTime = min(exchangeTime, now)
```

这种静默修正。

---

# 44. Exchange Time Observation

```text
ExchangeTimeObservation
├── observationId
├── exchange
├── requestStartedMonotonic
├── requestEndedMonotonic
├── localWallBefore
├── localWallAfter
├── exchangeServerTime
├── estimatedRoundTrip
├── estimatedOffset
├── uncertainty
├── observedAt
└── observationHash
```

---

# 45. Offset Estimate

推荐算法：

```text
localMidpoint
= localWallBefore + roundTrip / 2

estimatedOffset
= exchangeServerTime - localMidpoint
```

---

# 46. Network Uncertainty

至少：

```text
uncertainty >= roundTrip / 2
```

作为粗略上界。

---

# 47. Offset Is Estimate

不是精确真值。

---

# 48. Multiple Samples

ClockHealth不应基于：

```text
single sample
```

---

# 49. Clock Sample Window

```text
recent bounded samples
```

计算：

```text
median offset
max absolute offset
round-trip distribution
sample freshness
```

---

# 50. Host Clock Observation

```text
HostClockObservation
├── observedAt
├── source
├── synchronized nullable
├── estimatedOffset nullable
├── stratum nullable
├── lastSyncAt nullable
├── sourceServer nullable
└── observationHash
```

---

# 51. Source

可通过平台环境读取：

```text
chrony
systemd-timesyncd
container/host metadata
```

V1实现可按部署环境选择。

---

# 52. Application Must Not Reconfigure NTP

只：

```text
observe
```

---

# 53. Database Clock Observation

```text
DatabaseClockObservation
├── qspObservedAtBefore
├── databaseNow
├── qspObservedAtAfter
├── estimatedOffset
├── roundTrip
└── observationHash
```

---

# 54. Why Database Clock

帮助识别：

```text
host/JVM vs PostgreSQL host
```

时间不一致。

---

# 55. Database Time Is Not Business Event Authority

数据库 `now()`：

```text
not used to replace Exchange executedAt
```

---

# 56. Clock Drift Sample

```text
ClockDriftSample
├── sampleId
├── sourceType
├── sourceName
├── estimatedOffset
├── uncertainty
├── roundTrip
├── observedAt
├── freshness
└── sampleHash
```

---

# 57. Clock Drift Status

```text
UNKNOWN
HEALTHY
WARNING
UNSAFE
STALE
```

---

# 58. Clock Health

```text
ClockHealth
├── status
├── systemTimeObservedAt
├── exchangeStatus
├── databaseStatus
├── maxAbsoluteOffset
├── sampleAge
├── recentJumpDetected
├── reasons
├── evaluatedAt
└── healthHash
```

---

# 59. Clock Health Policy

```text
ClockHealthPolicy
├── maxHealthyOffset
├── maxWarningOffset
├── maxUnsafeOffset
├── maxSampleAge
├── maxAcceptableRoundTrip
├── jumpWarningThreshold
├── jumpUnsafeThreshold
├── recoveryStableDuration
└── policyHash
```

---

# 60. No Hardcoded Drift Threshold

具体毫秒值：

```text
config/policy
```

不写死 Java。

---

# 61. Exchange-Specific Bounds

如果 Binance 对 timestamp 有额外要求：

由：

```text
Binance adapter/execution policy
```

表达。

12M只提供通用 clock health。

---

# 62. Clock Health Evaluation

建议：

```text
offset within healthy
+ sample fresh
+ no recent severe jump
→ HEALTHY
```

---

# 63. Stale Sample

即使上次 offset很好：

```text
sample too old
→ STALE
```

---

# 64. UNKNOWN

没有足够证据：

```text
UNKNOWN
```

不是 HEALTHY。

---

# 65. Clock Jump Detection

比较：

```text
wall-clock delta
vs
monotonic elapsed delta
```

---

# 66. Clock Jump Formula

```text
expectedWallAdvance = monotonicElapsed
actualWallAdvance = wallNow - wallBefore

jump = actualWallAdvance - expectedWallAdvance
```

---

# 67. Positive Jump

系统时间突然向前。

---

# 68. Negative Jump

系统时间向后。

---

# 69. Negative Jump Is Especially Dangerous

可能影响：

```text
scheduler
timeouts if misimplemented
audit ordering
lease expiry if local clock authority
```

---

# 70. Monotonic Time Source

建议接口：

```java
public interface MonotonicTimeSource {
    long nowNanos();
}
```

生产：

```text
System.nanoTime()
```

只能在 infrastructure/common time实现中封装。

---

# 71. Monotonic Value

永远不能：

```text
persist
serialize
compare across process restart
```

---

# 72. Duration Measurement

统一：

```java
public interface ElapsedTimer {
    Duration elapsed();
}
```

或等价封装。

---

# 73. Timeout Semantics

应用内 timeout：

```text
monotonic elapsed
```

优先。

---

# 74. HTTP Client Timeout

由 HTTP client自身 monotonic timeout机制。

不要自己：

```text
Instant.now() - startedAt
```

判断。

---

# 75. DB Statement Timeout

由 PostgreSQL：

```text
statement_timeout
```

---

# 76. Scheduler

12H schedule计算使用：

```text
QspClock
```

---

# 77. Scheduler Occurrence Identity

唯一：

```text
(scheduleVersionId, scheduledFor)
```

所以 wall clock重复经过相同时间：

不能重复生成相同 occurrence。

---

# 78. Scheduler Clock Jump Forward

可能产生：

```text
missed occurrences
```

按：

```text
MisfirePolicy
```

处理。

---

# 79. Scheduler Clock Jump Backward

不能：

```text
重复生成已存在 occurrence
```

unique key防重。

---

# 80. One-Shot Schedule

若系统 clock jump导致越过 scheduledFor：

按：

```text
misfire
```

处理。

---

# 81. Job `notBefore`

使用：

```text
wall-clock Instant
```

因为需跨重启持久化。

---

# 82. Job Deadline

同样：

```text
Instant
```

用于业务期限。

---

# 83. Job Attempt Timeout

使用：

```text
monotonic duration
```

---

# 84. Lease Time Authority

12H已指出：

未来/多实例推荐：

```text
PostgreSQL CURRENT_TIMESTAMP
```

作为共享 lease authority。

12M正式固定：

```text
durable multi-worker lease expiry
→ database time authority
```

---

# 85. Why Not JVM Wall Clock For Lease

不同实例：

```text
clock offset
```

可能导致双 ownership判断。

---

# 86. Lease Monotonicity

单个 worker heartbeat interval仍：

```text
monotonic
```

触发。

但持久化：

```text
leaseExpiresAt
```

使用 shared DB time。

---

# 87. API Idempotency Expiry

12I：

```text
expiresAt
```

使用：

```text
QspClock
```

创建，

判定可使用：

```text
database/shared authority
```

如果多实例需要一致性。

---

# 88. Config/Feature Expiry

12G：

```text
expiresAt
```

判定使用：

```text
QspClock / shared authority
```

实现必须明确。

---

# 89. Incident Time

`occurredAt`：

```text
source event time where known
```

`createdAt`：

```text
QSP processing time
```

---

# 90. Audit Time

`recordedAt`：

```text
QspClock
```

---

# 91. Human Input Time

如果用户输入：

```text
maintenance window
schedule
```

必须带：

```text
timezone or explicitly UTC
```

---

# 92. Production Default Schedule Zone

```text
UTC
```

---

# 93. DST

生产内部 schedule：

推荐：

```text
UTC
```

因此不受 DST。

---

# 94. Local Operator Time

UI可以显示：

```text
local timezone
```

但保存：

```text
UTC Instant
```

---

# 95. DST Ambiguous Local Input

若未来允许 local timezone schedule：

必须处理：

```text
ambiguous/non-existent local times
```

V1默认不支持 production local-time schedule，避免复杂性。

---

# 96. Market Kline Semantics

正式策略：

```text
only closed Kline
```

---

# 97. Kline `closeTime`

是：

```text
event-time boundary
```

---

# 98. receivedAt

只能表达：

```text
QSP收到了它
```

不能代替：

```text
closeTime
```

---

# 99. Strategy Evaluation Time

Live：

```text
context time based on accepted Kline closeTime
```

同时记录：

```text
processing now
```

如需。

---

# 100. No Live Look-Ahead

即使系统时间已经晚很多：

策略输入仍只能包含：

```text
accepted event-time <= current Kline
```

---

# 101. Replay Clock

06A继续：

```text
advance to Kline.closeTime before processing
```

---

# 102. Replay No Wall Clock

Backtest path禁止：

```text
SystemQspClock
```

---

# 103. Replay Delays

如果模拟 latency：

必须来自：

```text
ExecutionModel
```

不是实际 sleep。

---

# 104. Backtest Duration

性能 measurement另用：

```text
monotonic real elapsed time
```

与 replay clock分离。

---

# 105. Paper Mode

策略时间仍来自：

```text
market event time
```

业务 processing时间来自：

```text
QspClock
```

---

# 106. Shadow

forward-only：

市场 event time真实，

执行模拟可使用：

```text
current closed-bar close
```

按 09A正式语义。

---

# 107. Event Ordering

同一 source如果有：

```text
sequence/update id
```

优先用于顺序。

时间戳不是唯一顺序依据。

---

# 108. Same Timestamp

多个 Fill/Event可能：

```text
same millisecond
```

必须使用：

```text
exchange identity / sequence / stable tie breaker
```

---

# 109. Time Alone Is Not Idempotency Key

永久禁止：

```text
eventTime
```

作为唯一 idempotency identity。

---

# 110. Time Precision

每外部 source保留其原始支持精度。

---

# 111. Do Not Invent Precision

如果 Exchange只有毫秒：

不能存成纳秒后声称纳秒准确。

---

# 112. PostgreSQL Precision

TIMESTAMPTZ支持微秒级存储，

但语义 precision由 source决定。

---

# 113. Source Precision Metadata

如必要：

```text
MILLIS
MICROS
NANOS
```

可作为 adapter metadata。

V1非强制全表存字段。

---

# 114. Timestamp Truncation

任何 truncation：

必须显式。

不能为了索引/比较：

```text
silent truncate
```

业务事实。

---

# 115. Time Range Semantics

每 API/Domain范围必须声明：

```text
[start, end)
[start, end]
```

---

# 116. Recommended Default

时间查询：

```text
[startInclusive, endExclusive)
```

---

# 117. Existing Exception

06A Historical Dataset formal：

```text
evaluationStartTime / evaluationEndTime inclusive
```

保持原 spec，不由 12M静默改写。

---

# 118. Cross-Spec Rule

若某正式旧 spec已明确边界：

```text
follow that spec
```

12M不覆盖。

---

# 119. Daily Range

UTC day：

```text
[00:00Z, next 00:00Z)
```

---

# 120. Month Range

如未来：

```text
[first day 00:00Z, next month first day 00:00Z)
```

---

# 121. Clock Health To Live Safety

正式：

```text
ClockHealth
→ LiveReadiness input
```

---

# 122. HEALTHY

允许继续评估其他 Live条件。

---

# 123. WARNING

默认：

```text
allow existing safe operations
new entry may remain allowed or restricted by policy
```

V1推荐：

```text
warning does not automatically block unless exchange tolerance risk exists
```

---

# 124. UNSAFE

默认：

```text
allowNewEntry = false
```

---

# 125. Severe Clock Unsafe

若可能影响：

```text
signed request timestamp
event attribution
order safety
```

通过 10D：

```text
ENTRY_BLOCK
```

或更高 restriction。

---

# 126. Close Position

Clock UNSAFE时：

不能笼统禁止所有 risk-reducing exit。

如果 Exchange请求仍可安全构造：

```text
CLOSE may remain allowed
```

否则：

```text
execution halt
```

由 10D/10C preflight决定。

---

# 127. No Forced Sell

Clock问题：

```text
never creates SELL signal
```

---

# 128. Re-Arm

Clock恢复并稳定：

```text
ClockHealth HEALTHY
```

只表示：

```text
condition recovered
```

10D latch仍需正式 re-arm。

---

# 129. Startup

生产启动：

```text
SystemQspClock initialized
→ local/JVM timezone validation
→ exchange time sample
→ DB time sample
→ ClockHealth
→ startup readiness
```

---

# 130. Startup No Exchange Sample

如果 Live Exchange配置启用但无法采到有效时间样本：

```text
ClockHealth UNKNOWN/STALE
```

不能假装 HEALTHY。

---

# 131. Startup Live

仍默认：

```text
Live disabled
```

---

# 132. Periodic Sampling

通过 12H：

```text
OPERATIONAL job
```

定期采集。

---

# 133. Sampling Job

建议：

```text
CLOCK_HEALTH_SAMPLE
```

---

# 134. Job Definition

```text
queue = OPERATIONAL
sideEffect = READ_ONLY
retry = bounded
schedule = allowed
manual trigger = operator allowed
```

---

# 135. Sampling Failure

不能：

```text
keep last HEALTHY forever
```

sample过期：

```text
STALE
```

---

# 136. Exchange Time API

通过 adapter：

```text
ExchangeTimeGateway
```

---

# 137. Interface

```java
public interface ExchangeTimeGateway {
    ExchangeTimeObservation observe();
}
```

---

# 138. Binance Adapter

Binance-specific API封装在：

```text
infrastructure / market/trading adapter
```

不泄露 DTO。

---

# 139. Multiple Exchange Future

Clock subsystem支持：

```text
exchange key
```

不绑定 Binance。

---

# 140. Clock Health Aggregation

若未来多 exchange：

每个：

```text
separate status
```

不能平均后掩盖一个严重偏差。

---

# 141. Database Time Source

接口建议：

```java
public interface DatabaseTimeObserver {
    DatabaseClockObservation observe();
}
```

---

# 142. Host Sync Observer

接口：

```java
public interface HostTimeSyncObserver {
    HostClockObservation observe();
}
```

实现可选。

---

# 143. Host Observer Unavailable

不应阻止核心启动，

但：

```text
ClockHealth evidence weaker
```

---

# 144. Exchange Sample More Relevant To Trading

对 Live签名/timestamp兼容性：

```text
exchange offset sample
```

权重更高。

---

# 145. Clock Jump Detector

进程内持续：

```text
wall + monotonic comparison
```

---

# 146. Jump Sampling

低成本 periodic。

---

# 147. Jump Detected

记录：

```text
previous wall
current wall
monotonic elapsed
estimated jump
direction
```

---

# 148. Large Jump

立即：

```text
ClockHealth WARNING/UNSAFE
```

而不是等待下次 Exchange sample。

---

# 149. Suspend/Resume

Laptop/VM pause可能造成：

```text
large monotonic/wall gap
```

生产 server也可能 pause。

恢复后：

```text
force fresh exchange/db clock sampling
```

---

# 150. JVM GC Pause

长 GC：

```text
monotonic elapsed large
wall advance similar
```

不一定是 clock jump。

---

# 151. Clock Jump Algorithm

必须避免把：

```text
normal process pause
```

误认为 offset jump。

比较：

```text
wall advance - monotonic advance
```

而不是单看 sampling gap。

---

# 152. NTP Step

如果 OS时间被 step：

检测为 jump。

---

# 153. NTP Slew

偏差逐渐修正：

由：

```text
offset samples
```

体现。

---

# 154. Time Drift Alert

至少：

```text
CLOCK_OFFSET_WARNING
CLOCK_OFFSET_UNSAFE
CLOCK_SAMPLE_STALE
CLOCK_JUMP_DETECTED
CLOCK_EXCHANGE_TIME_UNAVAILABLE
CLOCK_DATABASE_TIME_DRIFT
CLOCK_HOST_SYNC_UNKNOWN
```

---

# 155. Metrics

至少：

```text
qsp_clock_offset_seconds{source_group}
qsp_clock_uncertainty_seconds{source_group}
qsp_clock_round_trip_seconds{source_group}
qsp_clock_sample_age_seconds{source_group}
qsp_clock_health{status}
qsp_clock_jump_total{direction,severity}
qsp_clock_sampling_failures_total{source_group}
```

---

# 156. Metric Cardinality

禁止：

```text
raw server hostname
sampleId
exchange account ID
```

---

# 157. Source Group

例如：

```text
EXCHANGE
DATABASE
HOST
```

---

# 158. Logs

safe structured：

```text
source
offset
uncertainty
roundTrip
status
reason
```

---

# 159. No Secret

Exchange time query不应包含 secret。

即使 adapter auth实现使用 credential：

日志仍不能输出。

---

# 160. Incident Integration

严重：

```text
ClockHealth UNSAFE
```

可创建：

```text
CLOCK / EXTERNAL_DEPENDENCY
```

Incident。

---

# 161. Incident Type

如 12D没有 `CLOCK`：

建议扩展：

```text
TIME_SYNCHRONIZATION
```

---

# 162. 10D Restriction Cause

```text
sourceType = TIME_SYNCHRONIZATION
```

requested overlay：

```text
ENTRY_BLOCK
```

默认。

---

# 163. Escalation

若签名请求本身不可信：

```text
EXECUTION_HALT
```

由 policy决定。

---

# 164. Automatic Restriction

可以自动：

```text
reduce permissions
```

---

# 165. Automatic Re-enable

禁止。

---

# 166. Clock Health API

建议：

```text
GetClockHealthQuery
ListClockDriftSamplesQuery
GetExchangeTimeObservationQuery
GetDatabaseClockObservationQuery
GetHostClockObservationQuery
```

---

# 167. Manual Resample

命令：

```text
TriggerClockHealthSampleCommand
```

Operator可触发。

---

# 168. Manual Clock Set

永久禁止 API：

```text
SetSystemTime
AdjustClock
SyncNow
```

QSP不修改 OS clock。

---

# 169. Frontend

新增/扩展：

```text
System Status / Time Synchronization
```

不一定需要单独页面。

---

# 170. UI 展示

至少：

```text
Clock Health
Exchange Offset
Database Offset
Sample Age
Round Trip
Last Jump
Last Successful Sync Observation
UTC Current Time
```

---

# 171. UI Warning

明显说明：

```text
Clock health affects Live safety.
```

---

# 172. Local Time Display

可同时显示：

```text
UTC
Local
```

但业务状态使用 UTC。

---

# 173. No Manual Offset Override

UI不提供：

```text
ignore 5s drift
```

临时 bypass。

---

# 174. Policy Changes

阈值：

```text
12G ConfigChangeSet / typed policy
```

---

# 175. Safety Ceiling

不能通过 Config把：

```text
unsafe threshold = hours
```

无限放宽。

应定义：

```text
ClockSafetyCeiling
```

---

# 176. ClockSafetyCeiling

属于：

```text
non-configurable architectural upper bound
```

配置只能更严格。

---

# 177. AI Boundary

AI可：

```text
summarize clock incidents
suggest investigation
```

不能：

```text
change system time
change threshold
re-arm Live
dismiss clock incident
```

---

# 178. SYSTEM Actor

建议：

```text
SYSTEM_CLOCK_MONITOR
```

只可：

```text
sample
evaluate
emit restriction request
```

---

# 179. Persistence

建议：

```text
clock_health_snapshot
clock_drift_sample
clock_jump_event
clock_policy_metadata
clock_audit
```

---

# 180. High-Frequency Samples

不必永久保存每个 raw sample。

可：

```text
metrics backend
+
sampled durable evidence
```

---

# 181. Durable Evidence

保存：

```text
status transitions
unsafe samples
jump events
incident-linked samples
production acceptance samples
```

---

# 182. Retention

12F：

```text
operational/governance
```

---

# 183. Production Acceptance Integration

10F增加：

```text
JVM timezone UTC
ClockHealth HEALTHY
fresh exchange time sample
fresh database time sample
no recent unsafe jump
time policy hash expected
clock metrics/alerts working
```

---

# 184. Deployment Integration

12E post-deploy：

```text
fresh ClockHealth
```

必须重新验证。

---

# 185. Restart

进程重启：

```text
old ClockHealth snapshot
```

不能直接作为当前 HEALTHY。

必须：

```text
fresh sample
```

---

# 186. DR Restore

恢复数据库后：

```text
clock snapshots are historical evidence
```

不能代表恢复环境当前健康。

---

# 187. DR Cutover

必须：

```text
fresh host/exchange/database time validation
```

---

# 188. Test Environment

12K test profile：

```text
FixedQspClock
```

默认。

---

# 189. No Real NTP Dependency In Unit Tests

---

# 190. Integration Clock Stub

提供：

```text
FakeExchangeTimeGateway
FakeHostTimeSyncObserver
FakeDatabaseTimeObserver
```

---

# 191. Clock Jump Test Source

提供：

```text
ControllableWallClock
ControllableMonotonicTimeSource
```

仅 test。

---

# 192. Production Bean Leakage

测试：

```text
controllable clock
```

不能加载 production profile。

---

# 193. Boundary Tests

至少：

```text
UTC midnight
day before/after
month end
year end
leap day
```

---

# 194. Risk Day Midnight

正式测试：

```text
23:59:59.999Z
00:00:00Z
```

---

# 195. Pending Reservation Across Midnight

继续测试 10E：

```text
reservation migration
```

与 clock语义一致。

---

# 196. Late Fill Across Midnight

测试：

```text
executedAt previous day
receivedAt next day
```

归属正确。

---

# 197. Future Fill

测试：

```text
executedAt > now beyond tolerance
```

进入：

```text
quarantine/reconciliation
```

不能 clamping。

---

# 198. Same Timestamp Fill

必须按：

```text
exchange identity/sequence
```

稳定处理。

---

# 199. Kline Boundary

`closeTime`等于下一根开盘边界时：

不能：

```text
double-count
```

---

# 200. Historical Dataset Boundary

遵 06A：

```text
inclusive evaluation end
```

测试不得因 12M默认 half-open而改写。

---

# 201. Scheduler Forward Jump Test

例如：

```text
clock +30m
```

按 misfire policy。

---

# 202. Scheduler Backward Jump Test

不得 duplicate occurrence。

---

# 203. Job Deadline Test

wall-clock deadline过期：

```text
EXPIRED
```

---

# 204. Job Attempt Timeout Test

wall clock jump：

不能影响：

```text
monotonic execution timeout
```

---

# 205. Lease Test

多 worker JVM clock offset不同：

使用 DB time仍正确。

---

# 206. API Expiry Test

Idempotency/FeatureFlag/Authorization expiry：

跨实例一致。

---

# 207. Audit Ordering

两个事件 processing order不同：

不能仅按 timestamp假设 causal order。

---

# 208. Ordered Query

需要 stable order：

```text
timestamp + unique tie breaker
```

---

# 209. No Timestamp As Revision

禁止：

```text
updatedAt
```

充当：

```text
rowVersion
```

---

# 210. Revision Separate

继续：

```text
rowVersion / revision
```

---

# 211. No Time-Based Idempotency

禁止：

```text
same second = same request
```

---

# 212. Clock Health Sampling Budget

采样不能太频繁打 Exchange。

---

# 213. Bounded Frequency

通过：

```text
ClockHealthPolicy
```

配置。

---

# 214. Sampling Backoff

如果 Exchange time endpoint失败：

```text
bounded retry/backoff
```

但 status随 sample age变：

```text
STALE
```

---

# 215. No Infinite Retry

---

# 216. Time Sync Provider Failure

不阻塞 core thread。

通过：

```text
12H job
```

执行。

---

# 217. Exchange Time Endpoint Rate Limits

遵 provider限制。

---

# 218. Multiple Clock Signals

聚合时：

```text
exchange
database
host
jump detector
```

彼此独立。

---

# 219. Conflict

例如：

```text
host says synced
exchange offset unsafe
```

ClockHealth：

```text
UNSAFE
```

不能投票平均成 healthy。

---

# 220. Fail Closed Aggregation

关键 source unsafe：

```text
overall unsafe
```

---

# 221. Missing Non-Critical Source

例如 host sync observer不可用：

可以：

```text
DEGRADED evidence
```

但如果 exchange+db健康，具体 policy可允许。

---

# 222. Source Criticality

```text
ClockSourcePolicy
├── sourceType
├── requiredForLive
├── stalePolicy
├── unsafePolicy
└── policyHash
```

---

# 223. Exchange Source

Live Exchange环境：

```text
requiredForLive = true
```

---

# 224. Database Source

推荐：

```text
requiredForLive = true
```

用于多组件一致性。

---

# 225. Host Source

可：

```text
requiredForLive = false
```

如果部署环境无法观测 NTP daemon，

但 jump detector + exchange/db仍必须。

---

# 226. No Silent Source Removal

policy change需审计。

---

# 227. Clock Policy Version

建议：

```text
ClockHealthPolicyVersion
```

状态：

```text
DRAFT
ACTIVE
RETIRED
```

---

# 228. ACTIVE Immutable

变更新版本。

---

# 229. Tightening/Loosening

与安全 policy类似：

```text
TIGHTENING
LOOSENING
MIXED
SAME
```

---

# 230. Loosening

生产：

```text
Human approval + reason
```

---

# 231. AI Cannot Loosen

---

# 232. Clock Policy Activation

不自动清除：

```text
existing 10D restriction
```

---

# 233. Clock Health Snapshot

```text
ClockHealthSnapshot
├── snapshotId
├── policyVersionId
├── exchangeSampleRef nullable
├── databaseSampleRef nullable
├── hostSampleRef nullable
├── jumpEventRef nullable
├── status
├── reasons
├── observedAt
├── validUntil
└── snapshotHash
```

---

# 234. Snapshot Freshness

`validUntil`后：

```text
STALE
```

---

# 235. No Snapshot Reuse Across Restart

新的 process generation必须重新采样。

---

# 236. Process Generation

可记录：

```text
applicationInstanceGeneration
```

仅 operational metadata。

---

# 237. Metrics Time Source

Micrometer timer：

使用其 monotonic timer机制。

---

# 238. Performance 12L

严格使用：

```text
monotonic duration
```

测 latency。

---

# 239. No Wall Clock Perf Timing

---

# 240. Logging Time

logging framework timestamp：

可以 wall clock。

不作为业务事实。

---

# 241. Trace Time

distributed trace timestamp用于观测。

不替代业务 event time。

---

# 242. Alert Duration

12D alert minimum duration：

应基于：

```text
monotonic/evaluation sequence
```

或可靠 wall time。

实现需避免 backward jump导致 negative duration。

---

# 243. SLO Window

production monitoring系统时间为观测依据。

QSP业务时间不直接作为 SLO window。

---

# 244. Backup Time

Backup createdAt：

```text
processing wall clock
```

Backup content point-in-time另有：

```text
database backup/WAL position
```

不能混为一个 timestamp。

---

# 245. Restore Point

PITR：

应使用：

```text
PostgreSQL/WAL semantics
```

不只是 QSP wall clock timestamp。

---

# 246. Lifecycle Tombstone

12F action time：

```text
recordedAt
```

加 sequence/journal identity，

恢复 replay不能仅靠 timestamp排序。

---

# 247. Sequence Over Time

对于关键 replay：

优先：

```text
journal sequence
LSN
revision
event identity
```

时间只辅助。

---

# 248. Time-Based Security

Token expiry：

由 auth library + UTC wall clock。

ClockHealth UNSAFE时：

可能：

```text
auth behavior also unstable
```

需 Incident观察。

---

# 249. Certificate Validity

同理依赖 wall clock。

严重 drift会导致：

```text
TLS failure
```

这也是 clock incident信号。

---

# 250. Clock Health and TLS

若 TLS突然大量：

```text
certificate not yet valid / expired
```

可联动调查 ClockHealth。

---

# 251. Exchange Signed Timestamp

Binance private API签名需要：

```text
current request timestamp
```

来源：

```text
SystemQspClock + adapter policy
```

---

# 252. No Manual Offset Hack

禁止：

```text
always add +3000ms
```

硬编码。

---

# 253. Adapter Offset Compensation

如果未来 adapter支持：

```text
measured exchange offset compensation
```

必须：

```text
bounded
explicit
audited
```

V1建议：

```text
host time保持正确
```

而不是应用长期补偿。

---

# 254. Retry On Timestamp Error

Binance返回 timestamp/recvWindow错误：

```text
do not blindly resubmit mutation
```

---

# 255. For Order Submit

若可能已发送：

遵 10C：

```text
UNKNOWN / Recovery
```

---

# 256. For Definite Pre-Send Rejection

也不自动产生第二 placement attempt，继续遵 10C V1。

---

# 257. Clock Error Is Safety Signal

同时触发：

```text
fresh time observation
ClockHealth reassessment
```

---

# 258. Read-Only Time Query Retry

可 bounded retry。

---

# 259. Clock Monitor Job

失败不会：

```text
restart app automatically
```

---

# 260. Application Startup Guard

如果 system clock明显异常：

生产可：

```text
start application
but NOT_READY for Live
```

而不是必须整个进程退出。

---

# 261. Impossible Timestamp Sanity

例如：

```text
year far outside configured plausible range
```

startup：

```text
UNSAFE
```

---

# 262. Build Time Comparison

可检查：

```text
current time >= build timestamp - tolerance
```

作为 gross sanity signal。

不能作为唯一 clock proof。

---

# 263. Clock Health UI

不得只显示：

```text
NTP: OK
```

至少：

```text
source
offset
sample age
status
```

---

# 264. Operator Runbook

Codex必须生成：

```text
docs/runbooks/TIME-SYNCHRONIZATION.md
docs/runbooks/CLOCK-DRIFT-LIVE-SAFETY.md
docs/runbooks/CLOCK-JUMP.md
docs/runbooks/TIME-BOUNDARY-INVESTIGATION.md
```

---

# 265. TIME-SYNCHRONIZATION

至少：

```text
check UTC/JVM timezone
check exchange time offset
check DB time offset
check host NTP source if available
check round trip/uncertainty
check sample freshness
do not manually hack app offset
coordinate host time correction externally
revalidate ClockHealth
re-arm separately
```

---

# 266. CLOCK-DRIFT-LIVE-SAFETY

至少：

```text
UNSAFE status
block new entry
inspect existing orders
continue safe reconciliation
do not force sell
do not blind retry timestamp failures
fresh samples
incident
re-arm policy
```

---

# 267. CLOCK-JUMP

至少：

```text
identify positive/negative jump
compare wall vs monotonic
check VM suspend/NTP step
invalidate old healthy snapshot
inspect scheduler misfires
inspect leases/deadlines
fresh exchange/db sample
```

---

# 268. TIME-BOUNDARY-INVESTIGATION

至少：

```text
UTC midnight
risk-day attribution
late Fill
reservation rollover
scheduler occurrence
inclusive/exclusive range
source event time vs processing time
```

---

# 269. Implementation Tasks

## Task 1 — Time Abstractions

实现：

```text
QspClock
SystemQspClock
FixedQspClock
ReplayQspClock integration
MonotonicTimeSource
```

## Task 2 — Static Usage Guard

Architecture test禁止业务代码：

```text
Instant.now()
System.currentTimeMillis()
System.nanoTime()
Clock.systemDefaultZone()
```

直接使用。

允许位置：

```text
common.time / infrastructure.time
```

## Task 3 — Risk Day Resolver

实现 UTC day。

## Task 4 — Time Range Utilities

实现明确：

```text
inclusive/exclusive
```

value objects/helper。

## Task 5 — Exchange Time Gateway

provider-neutral interface + Binance adapter。

## Task 6 — DB Time Observer

实现 PostgreSQL midpoint offset observation。

## Task 7 — Host Time Observer

按部署环境可用能力实现。

## Task 8 — Clock Jump Detector

wall + monotonic。

## Task 9 — Clock Policy

实现：

```text
ClockHealthPolicyVersion
ClockSourcePolicy
ClockSafetyCeiling
```

## Task 10 — Clock Health

实现 aggregation/status/freshness。

## Task 11 — Scheduler Integration

12H：

```text
CLOCK_HEALTH_SAMPLE
```

Job/Schedule。

## Task 12 — Live Safety Integration

ClockHealth → LiveReadiness/10D restriction cause。

## Task 13 — Exchange Timestamp Error

10C adapter将：

```text
timestamp/recvWindow
```

错误分类为 clock-related evidence，

不自动 resubmit。

## Task 14 — Persistence

Flyway + jOOQ：

```text
clock_health_snapshot
clock_drift_sample
clock_jump_event
clock_policy_metadata
clock_audit
```

## Task 15 — Frontend

System Status 增加 Time Synchronization。

## Task 16 — Observability

metrics/alerts/logs。

## Task 17 — Production Acceptance

10F增加 clock checks。

## Task 18 — DR/Deployment

12C/12E fresh time revalidation。

## Task 19 — Tests

完成全部边界/跳变/late event/replay tests。

## Task 20 — Runbooks

生成第 264 节文件。

---

# 270. Required Tests

至少：

```text
QspClock unit tests
SystemQspClock UTC
FixedQspClock
ReplayQspClock monotonic
business direct Instant.now architecture rule
business direct System.currentTimeMillis architecture rule
business direct System.nanoTime architecture rule

UTC risk-day boundary
leap day
year boundary
late Fill previous-day attribution
future Fill tolerance
no timestamp clamping

exchange midpoint offset calculation
uncertainty calculation
round-trip high
multiple samples
stale sample
missing sample
unsafe sample
conflicting host/exchange sample
database offset

positive clock jump
negative clock jump
GC/process pause not misclassified as jump
jump invalidates health
fresh sampling after jump

scheduler forward jump
scheduler backward jump
no duplicate occurrence
misfire policy

job notBefore
job deadline
attempt timeout unaffected by wall-clock jump
DB-time lease with skewed JVM clocks
stale worker fencing unaffected by local clock

API idempotency expiry
feature flag expiry
clock skew multi-instance expiry consistency

Kline closeTime vs receivedAt
Strategy evaluation uses event time
Replay does not use wall clock
future bar changes do not alter past decision
Paper/Shadow event time semantics

same timestamp multiple events stable tie breaker
timestamp not idempotency identity
updatedAt not rowVersion

ClockHealth startup UNKNOWN
ClockHealth HEALTHY
ClockHealth WARNING
ClockHealth UNSAFE
ClockHealth STALE
unsafe blocks new entry
unsafe does not create SELL
recovery does not auto re-arm

timestamp Exchange error does not auto resubmit order
UNKNOWN recovery remains correct
read-only time query bounded retry

JVM timezone validation
frontend local display does not alter backend UTC
API Instant format UTC
TIMESTAMPTZ mapping

ProductionAcceptance clock evidence
restart requires fresh sample
DR restore requires fresh sample

metrics cardinality
secret-safe logs
runbooks present
```

---

# 271. Test — Event Time vs Processing Time

构造：

```text
eventTime = T0
receivedAt = T0 + 20s
```

断言：

```text
accounting/strategy uses T0
lag uses 20s
```

---

# 272. Test — Negative Processing Lag

构造：

```text
eventTime > receivedAt
```

断言：

```text
clock/future timestamp evidence
no silent zero clamp
```

---

# 273. Test — UTC Midnight

```text
2026-09-29T23:59:59.999Z
→ riskDay 2026-09-29

2026-09-30T00:00:00Z
→ riskDay 2026-09-30
```

---

# 274. Test — Late Fill

```text
executedAt = 2026-09-29T23:59:59Z
receivedAt = 2026-09-30T00:00:05Z
```

归属：

```text
2026-09-29
```

---

# 275. Test — Replay

把系统真实 wall clock从：

```text
2026
```

改到测试另一天，

Backtest结果：

```text
unchanged
```

---

# 276. Test — Monotonic Timeout

模拟：

```text
wall clock -60s jump
```

attempt timeout仍按：

```text
monotonic elapsed
```

正常触发。

---

# 277. Test — Lease With JVM Skew

Worker A：

```text
local +5s
```

Worker B：

```text
local -5s
```

lease通过 DB time：

```text
consistent
```

---

# 278. Test — Scheduler Backward Jump

时间：

```text
10:10
→ 10:05
→ 10:10
```

同 scheduledFor：

```text
one occurrence only
```

---

# 279. Test — Exchange Offset Unsafe

大 offset：

```text
ClockHealth UNSAFE
→ allowNewEntry false
```

---

# 280. Test — Existing Exit

Clock UNSAFE但 execution context仍安全：

```text
risk-reducing close may remain eligible
```

由具体 10D policy测试。

---

# 281. Test — No Forced Liquidation

Clock incident：

```text
0 SELL generated
```

---

# 282. Test — Recovery

Clock重新 HEALTHY：

```text
restriction cause RECOVERED
```

但：

```text
Live not automatically ENABLED
```

---

# 283. Architecture Tests

必须断言：

```text
domain/application business code does not call Instant.now directly
domain/application business code does not call System.currentTimeMillis directly
domain/application business code does not call System.nanoTime directly
business code does not use system default timezone
Replay path has no SystemQspClock dependency
Clock module cannot place/cancel order
Clock module cannot mutate RiskPolicy
Clock module cannot enable Live
Clock module cannot change OS/NTP settings
AI module cannot change clock policy/threshold in production
```

---

# 284. PostgreSQL Testcontainers

必须覆盖：

```text
TIMESTAMPTZ round-trip
DB now observation
DB offset calculation
UTC session behavior
lease DB-time behavior
risk-day persistence/query boundary
```

---

# 285. Multi-Instance Test

至少两个 app/worker clock stub：

```text
different wall offsets
```

共享 PostgreSQL，

验证：

```text
lease/expiry authority
```

---

# 286. Binance Adapter Test

mock：

```text
server time
latency
timestamp error
recvWindow error
```

断言：

```text
classified
no blind order resubmit
```

---

# 287. Performance Integration

12L性能 harness：

所有 latency measurement：

```text
monotonic
```

测试其不受 wall jump影响。

---

# 288. Frontend Tests

至少：

```text
UTC displayed
local display optional
offset sign correct
STALE/UNKNOWN not green
UNSAFE visible
no manual override button
```

---

# 289. Production Guard Test

生产 profile：

```text
FixedQspClock / controllable test clock
```

不可加载。

---

# 290. Persistence Retention

Clock raw samples可按 12F清理。

但：

```text
incident-linked unsafe evidence
```

长期保留按 Incident retention。

---

# 291. Clock Audit

至少：

```text
CLOCK_POLICY_ACTIVATED
CLOCK_POLICY_LOOSENING_APPROVED
CLOCK_UNSAFE_DETECTED
CLOCK_HEALTH_RECOVERED
CLOCK_JUMP_DETECTED
CLOCK_MANUAL_SAMPLE_TRIGGERED
```

---

# 292. RBAC

向 12A 可增加：

```text
CLOCK_HEALTH_READ
CLOCK_POLICY_MANAGE
CLOCK_SAMPLE_TRIGGER
```

---

# 293. Human-Only

生产：

```text
CLOCK_POLICY_MANAGE
```

必须 HUMAN。

---

# 294. SYSTEM Actor

```text
SYSTEM_CLOCK_MONITOR
```

可以 sample/evaluate。

---

# 295. No Permission To Set Time

不存在：

```text
CLOCK_SET_SYSTEM_TIME
```

权限。

---

# 296. Config Keys

12G建议：

```text
qsp.time.health.enabled
qsp.time.health.sample-interval
qsp.time.health.max-sample-age
qsp.time.exchange.enabled
qsp.time.database.enabled
qsp.time.host-sync-observation.enabled
```

阈值优先属于：

```text
ClockHealthPolicyVersion
```

而不是散落 generic config。

---

# 297. Safety Ceiling

Generic config不能关闭：

```text
required production clock checks
```

而继续 Live。

---

# 298. If Monitoring Disabled

生产 Live：

```text
ClockHealth UNKNOWN
```

从而 fail closed。

---

# 299. Runbook Validation

每份 runbook必须回答：

```text
Which timestamp is authoritative?
Is this event time or processing time?
How large is the offset?
How fresh is the sample?
Was there a clock jump?
Is Live entry blocked?
Can safe exits/recovery continue?
Was an Exchange timestamp error potentially ambiguous?
What evidence is needed before re-arm?
```

---

# 300. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Clock Abstractions:
- QspClock:
- SystemQspClock:
- FixedQspClock:
- ReplayQspClock:
- MonotonicTimeSource:

Time Semantics:
- event time:
- processing time:
- wall clock:
- monotonic:
- UTC:
- ranges:

Risk Day:
- resolver:
- midnight:
- late fills:
- rollover:

Exchange Time:
- gateway:
- midpoint offset:
- uncertainty:
- Binance adapter:
- timestamp errors:

Database / Host:
- DB observer:
- host observer:
- time authority:

Clock Jump:
- detector:
- positive/negative:
- process pause handling:

Clock Health:
- policy:
- source policies:
- safety ceiling:
- statuses:
- freshness:
- snapshots:

Scheduler / Jobs:
- scheduledFor:
- misfire:
- deadlines:
- monotonic timeout:
- DB-time lease:

Live Safety:
- LiveReadiness:
- 10D restriction:
- safe exits:
- no forced sell:
- no auto re-arm:

Persistence:
- ...

Frontend:
- ...

Observability:
- metrics:
- alerts:
- incident:

Deployment / DR:
- startup:
- restart:
- production acceptance:
- DR cutover:

RBAC:
- permissions:
- Human-only:
- SYSTEM/AI boundaries:

Runbooks:
- TIME-SYNCHRONIZATION.md
- CLOCK-DRIFT-LIVE-SAFETY.md
- CLOCK-JUMP.md
- TIME-BOUNDARY-INVESTIGATION.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- PTP
- GPS clock
- hardware timestamps
- exchange co-location
- distributed vector/Lamport clocks
- sub-millisecond synchronization guarantees
- app-managed NTP configuration
- multi-region time authority

TODO:
- ...

Blockers:
- ...
```

---

# 301. Acceptance Criteria

完成后必须满足：

1. Event Time ≠ Processing Time。
2. Processing Time ≠ Commit Time。
3. Exchange Time ≠ Host Wall Clock。
4. Wall Clock ≠ Monotonic Clock。
5. monotonic duration ≠ business timestamp。
6. Kline closeTime ≠ receivedAt。
7. Fill executedAt ≠ receivedAt。
8. Scheduler scheduledFor ≠ job startedAt。
9. Risk Day ≠ local day。
10. UTC day ≠ operator timezone day。
11. ReplayClock ≠ SystemClock。
12. FixedClock ≠ ProductionClock。
13. Clock Drift ≠ Network Latency。
14. Clock Healthy ≠ Market Ready。
15. NTP synchronized ≠ zero offset。
16. timestamp order ≠ processing order。
17. late event ≠ invalid。
18. timeout ≠ wall-clock subtraction。
19. business code不直接 Instant.now。
20.不直接 System.currentTimeMillis。
21.不直接 System.nanoTime。
22. business current time统一 QspClock。
23. deterministic replay统一 ReplayQspClock。
24. tests用 Fixed/ReplayClock。
25. Exchange facts使用Exchange timestamp。
26. Fill risk/accounting day用executedAt。
27. Risk day UTC。
28. Kline strategy用closed event time。
29. late event保留原event time。
30. receivedAt保留处理观察时间。
31. processing time不覆盖event time。
32. timeout使用monotonic。
33. performance timing monotonic。
34. lease shared authority明确。
35. scheduler occurrence unique by scheduledFor。
36. drift可观测。
37. large drift阻止new Live entry。
38. severe uncertainty fail closed。
39. recovery不auto re-arm。
40. health不靠单sample。
41. timezone不硬编码local。
42. production default UTC。
43. DB保留Instant语义。
44. frontend timezone只presentation。
45. frontend不改变backend day semantics。
46. boundary inclusive/exclusive明确。
47. day boundary有测试。
48. no-look-ahead基于event/replay time。
49.四类时间模型完成。
50. QspClock完成。
51. SystemQspClock UTC。
52. ReplayQspClock monotonic。
53. FixedQspClock完成。
54. no systemDefaultZone。
55. JVM timezone validation。
56. TIMESTAMPTZ语义完成。
57. no timestamp-without-zone for instant facts。
58. LocalDate仅calendar semantics。
59. TimeSource catalog完成。
60. authority mapping完成。
61. Market Kline authority正确。
62. Fill authority正确。
63. Position open/close times正确。
64. RiskDayResolver完成。
65. daily open notional按executedAt。
66. daily realized PnL边界正确。
67. late Fill归属正确。
68. event+received双时间保留。
69. processing lag完成。
70. negative lag不clamp。
71. FutureTimestampPolicy完成。
72. excessive future timestamp治理完成。
73. no timestamp clamping。
74. ExchangeTimeObservation完成。
75. midpoint offset完成。
76. uncertainty完成。
77. multiple samples完成。
78. HostClockObservation完成。
79. app不改NTP。
80. DatabaseClockObservation完成。
81. DB time不替代business event time。
82. ClockDriftSample完成。
83. ClockDriftStatus完整。
84. ClockHealth完成。
85. ClockHealthPolicy完成。
86. threshold配置化。
87. stale sample状态完成。
88. UNKNOWN非HEALTHY。
89. ClockJumpDetection完成。
90. wall-vs-monotonic算法完成。
91. negative jump安全处理。
92. MonotonicTimeSource完成。
93. monotonic value不持久化。
94. duration measurement封装。
95. HTTP timeout不手写wall subtraction。
96. DB timeout保持12J语义。
97. scheduler使用QspClock。
98. forward jump misfire正确。
99. backward jump无重复 occurrence。
100. Job notBefore/deadline wall instant。
101. attempt timeout monotonic。
102. lease DB time authority。
103. multi-instance skew lease正确。
104. API/config expiry shared semantics正确。
105. incident occurredAt/createdAt分离。
106. audit recordedAt正确。
107. human schedule输入 timezone明确。
108. UTC schedule默认。
109. DST内部规避。
110. Kline closeTime语义正确。
111. strategy context event time正确。
112. no look-ahead。
113. Replay advance语义保持06A。
114. Replay无wall clock。
115. replay latency不sleep。
116. Paper/Shadow时间语义保持。
117. sequence优于timestamp排序。
118. same timestamp有tie breaker。
119. time不是idempotency key。
120. source precision不伪造。
121. truncation显式。
122. time-range语义明确。
123. 06A inclusive exception保留。
124. UTC day half-open完成。
125. ClockHealth进入LiveReadiness。
126. UNSAFE block entry。
127. safe risk-reducing exit policy保留。
128. no forced SELL。
129. recovered不auto re-arm。
130. startup clock validation完成。
131. no sample不假装healthy。
132. periodic sampling走12H。
133. CLOCK_HEALTH_SAMPLE job完成。
134. stale sample自动状态变化。
135. ExchangeTimeGateway provider-neutral。
136. Binance DTO不泄露。
137. multi-exchange ready。
138. DB/Host observer接口完成。
139. jump detector完成。
140. suspend/resume fresh sample。
141. GC pause不误判jump。
142. NTP step/slew语义完成。
143. alerts完成。
144. metrics完成。
145. low-cardinality完成。
146. incident integration完成。
147. TIME_SYNCHRONIZATION cause完成。
148. reduce-only restriction完成。
149. no auto enable。
150. API完成。
151. manual sample完成。
152. no set-system-time API。
153. frontend status完成。
154. UTC/local双显示可用。
155. no manual offset override。
156. ClockSafetyCeiling完成。
157. AI边界完成。
158. SYSTEM actor完成。
159. persistence完成。
160. raw sample retention合理。
161. unsafe durable evidence保留。
162. 10F integration完成。
163. 12E integration完成。
164. restart fresh sample完成。
165. DR restore fresh sample完成。
166. test fake observers完成。
167. test controllable clocks隔离。
168. production无test clock。
169. UTC midnight tests完成。
170. leap/year boundary tests完成。
171. reservation midnight rollover完成。
172. late Fill跨日完成。
173. future Fill治理测试完成。
174. same timestamp stable order完成。
175. Kline boundary完成。
176. 06A range boundary不被破坏。
177. scheduler jump tests完成。
178. job timeout wall jump test完成。
179. lease skew test完成。
180. expiry multi-instance test完成。
181. timestamp不当revision。
182. no time-based idempotency。
183. sampling bounded。
184. retry bounded。
185. no infinite retry。
186. provider failure不阻塞core。
187. conflict source fail-closed aggregation。
188. ClockSourcePolicy完成。
189. Exchange source required for Live。
190. DB source required/recommended policy完成。
191. source removal审计。
192. policy versioning完成。
193. policy loosening Human-only。
194. AI不能loosen。
195. policy activation不清restriction。
196. ClockHealthSnapshot完成。
197. snapshot freshness完成。
198. no reuse across restart。
199. Micrometer monotonic计时。
200. 12L perf计时monotonic。
201. logs/traces不替代business time。
202. alert duration不受clock backward jump破坏。
203. backup point-in-time语义分离。
204. lifecycle replay sequence不只靠timestamp。
205. token/cert clock关联观测完成。
206. no manual Binance offset hack。
207. timestamp error no blind resubmit。
208. clock error触发fresh sample。
209. impossible-time startup safety完成。
210. runbooks全部生成。
211. architecture tests完成。
212. PostgreSQL Testcontainers完成。
213. multi-instance skew test完成。
214. Binance timestamp adapter test完成。
215. frontend tests完成。
216. production guard tests完成。
217. RBAC完成。
218. no set-time permission。
219. 12G config integration完成。
220. monitor-disabled→UNKNOWN/fail-closed。
221. audit events完成。
222. `mvn test`通过。
223. `mvn verify`通过。

---

# 302. Final Constraint

QSP Time Governance 必须始终遵循：

```text
External Fact
→ preserve Event Time
→ record receivedAt
→ process with QspClock
→ use monotonic duration for timeout
→ persist UTC instant
→ evaluate drift/health
→ feed readiness/safety
```

Live 时间安全链：

```text
Host / Database / Exchange observations
→ ClockDriftSamples
→ ClockHealth
→ LiveReadiness
→ optional 10D restriction
```

回放链：

```text
Historical Event Time
→ ReplayQspClock
→ deterministic processing
→ no wall clock dependency
```

定时链：

```text
QspClock
→ scheduledFor
→ unique occurrence
→ MisfirePolicy
→ durable Job
```

绝不：

```text
Instant.now()
→ scattered business logic
```

绝不：

```text
System.currentTimeMillis()
→ financial/day boundary logic
```

绝不：

```text
wall clock jump
→ break timeout calculation
```

绝不：

```text
Fill.receivedAt
→ daily realized PnL attribution
```

绝不：

```text
Kline.receivedAt
→ strategy event time
```

绝不：

```text
timestamp
→ idempotency identity
```

绝不：

```text
updatedAt
→ rowVersion
```

绝不：

```text
future timestamp
→ silently clamp to now
```

绝不：

```text
clock drift
→ forced SELL
```

绝不：

```text
clock recovered
→ auto Enable Live
```

绝不：

```text
Binance timestamp error
→ blind order resubmit
```

绝不：

```text
application
→ modify OS/NTP clock
```

绝不：

```text
local timezone
→ production business date
```

必须始终成立：

```text
QspClock
= authoritative application wall-clock abstraction

ReplayQspClock
= deterministic replay time authority

FixedQspClock
= deterministic test time authority

MonotonicTimeSource
= elapsed-duration authority

Event Time
= source fact occurrence time

Processing Time
= QSP observation/handling time

RiskDayResolver
= UTC trading-risk day authority

ClockDriftSample
= measured time-offset evidence

ClockHealth
= current time-synchronization readiness evidence

ClockHealthPolicy
= versioned time safety thresholds

ClockSafetyCeiling
= non-configurable upper safety bound

Exchange Time
= external trading timestamp reference

Database Time
= shared durable coordination reference where required

UTC
= QSP backend business timezone
```

只有当 QSP 能明确回答：

```text
这个 timestamp 是 event time 还是 processing time？
它来自 Exchange、QSP、Database 还是 ReplayClock？
这个 Fill 为什么属于昨天的 risk day？
为什么 receivedAt 不能决定 daily PnL？
系统当前与 Exchange 大概差多少毫秒？
这个 offset估计的不确定性是多少？
最近一次时间样本多旧？
系统是否发生过正向/负向 clock jump？
为什么 Job timeout不受 wall clock向后跳影响？
两个 JVM时间不同为什么 Lease仍然安全？
Scheduler时间回拨后为什么不会重复 occurrence？
Backtest为什么完全不依赖现实 wall clock？
ClockHealth UNSAFE时哪些 Live动作被阻止？
为什么安全 Exit/Recovery不一定一起被禁？
为什么 Clock恢复后不会自动重新打开 Live？
Binance timestamp错误为什么不能自动再发一次 Order？
```

QSP 才具备长期生产量化平台所需要的统一时间语义、时钟漂移治理与可重放时间基础。
