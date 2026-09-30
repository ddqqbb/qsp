# QSP-12H Scheduler、Job 与 Background Worker Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Durable Job Scheduling / Background Workers / Retry / Lease / Recovery / Resource Isolation  
> **Primary Areas**: `infrastructure.jobs`, `common.jobs`, module public application contracts  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`

---

# 1. Objective

QSP 中存在大量不适合阻塞当前请求线程、但又不能“丢了就算”的工作：

```text
Account Reconciliation
Order Recovery
Private Stream reconnect follow-up
Market gap recovery
Backup verification
DR verification
Retention / Archive / Purge
Research / Backtest / Experiment
AI research work
Notification delivery
Observability aggregation
Periodic health refresh
Config convergence verification
Release post-check
```

另外，某些 Live 工作虽然最终可能触发真实外部副作用，但其副作用语义已经由专用领域规则负责：

```text
ExecutionRequest submission
Order recovery
Cancel workflow
```

如果后台工作只依赖：

```text
@Async
@Scheduled
Thread
CompletableFuture.commonPool()
in-memory queue
```

会出现：

```text
应用重启后任务丢失
同一个任务执行两次却没有幂等保护
worker 死掉后任务永久卡住
lease 超时后两个 worker 同时认为自己拥有任务
timeout 被错误当成“可以重试”
Exchange 可能已经收到订单却被 generic retry 再发一次
research worker 把线程/DB连接吃满，Live recovery饿死
错过 schedule 后一次性补跑几十个历史任务
重启后补执行已经过时的“交易动作”
取消任务时误以为外部副作用也被取消
Dead Letter 永远没人知道
Scheduler 自己成为隐藏业务规则
```

12H 正式建立：

```text
Registered Job Definition
→ Trigger / Schedule / Domain Event
→ Durable Job Enqueue
→ PostgreSQL Queue
→ Queue Admission
→ Worker Claim
→ Lease + Fencing Token
→ Typed Handler
→ Domain Application API
→ Completion / Retry / Recovery Required
→ Audit / Metrics / Incident
```

定时任务链：

```text
JobScheduleVersion
→ Schedule Evaluator
→ Scheduled Occurrence
→ Misfire Policy
→ durable Job
→ normal worker lifecycle
```

核心原则：

> **QSP Background Job 采用“durable at-least-once dispatch + domain idempotency”，绝不宣称通用 Exactly-Once。Scheduler 只负责“何时产生工作”；Worker 只负责“可靠交付到 typed handler”；真正的业务幂等、交易副作用、订单恢复、Risk、Live 权限仍由各领域正式规则负责。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Schedule
≠ Job

Job
≠ Attempt

Trigger
≠ Execution

Job Enqueued
≠ Job Started

Job Started
≠ Business Side Effect Happened

Job Completed
≠ Business Goal Succeeded Forever

Lease
≠ Exactly-Once

Lease Expired
≠ Old Worker Definitely Stopped

Timeout
≠ Safe Retry

Retry
≠ Replay

Retry
≠ Recovery

Dead Letter
≠ Deleted Job

Cancel Requested
≠ Job Cancelled

Job Cancelled
≠ External Side Effect Cancelled

Scheduler
≠ Business Authority

Worker
≠ Authorization Authority

Worker Priority
≠ Business Priority

Research Queue
≠ Live Queue

Missed Schedule
≠ Must Catch Up Every Occurrence

Restart Recovery
≠ Re-execute Historical Trading Actions

Generic Job Retry
≠ Order Submission Retry

Job Actor
≠ Human Requester
```

---

# 3. Core Invariants

必须永久成立：

```text
durable jobs
must survive application restart

PostgreSQL
must be durable job source of truth

Redis
must not be durable queue authority

worker invocation
must be assumed at-least-once

job handlers
must be idempotent or explicitly non-retryable

generic scheduler
must never claim exactly-once execution

generic retry
must never retry ambiguous trading side effects

ExecutionRequest submit job
must not create a second automatic order placement attempt

Order UNKNOWN
must go to domain recovery, not generic retry

Cancel ambiguity
must go to domain recovery, not generic retry

lease ownership
must use fencing/version validation

stale worker
must not complete a job after losing lease ownership

job payload
must be typed and schema-versioned

job payload
must not contain SecretMaterial

job payload
must not contain arbitrary SQL

job payload
must not contain arbitrary shell commands

job registry
must be code-first

unknown job type
must fail closed

worker pools
must be bounded

research workers
must not starve Live critical/recovery workers

maintenance workers
must not starve Live critical/recovery workers

scheduler misfire
must use explicit per-job policy

missed trading decision
must never be reconstructed by generic schedule catch-up

job cancellation
must be cooperative

generic job cancellation
must not issue Exchange cancel order

job retries
must be bounded

retry wait
must be persisted, not Thread.sleep()

worker crash recovery
must be deterministic from durable state

manual retry/requeue
must preserve lineage

SYSTEM job actor
must have explicit capability ceiling

SYSTEM job actor
must not inherit Human requester permissions

AI_SESSION
must not manage production critical jobs

background worker
must not bypass Live/Risk/Safety gates

job execution
must use QspClock / explicit time source

no business module
may create unmanaged raw threads for durable work
```

---

# 4. Scope

本规格定义：

```text
JobType
JobDefinition
JobRegistry
JobPayload
JobPayloadSchema
JobQueue
JobQueueClass
JobPriority
JobSource
JobSideEffectClass
JobRetryPolicy
JobTimeoutPolicy
JobMisfirePolicy
JobConcurrencyPolicy
BackgroundJob
JobStatus
JobAttempt
JobExecutionResult
JobFailureClass
JobReasonCode
JobLease
FencingToken
WorkerInstance
WorkerPool
WorkerPoolPolicy
WorkerPoolState
JobClaim
JobCancellation
JobDeadline
JobAdmission
JobBackpressure
JobDeadLetter
ManualTrigger
JobSchedule
JobScheduleVersion
ScheduleType
ScheduledOccurrence
OccurrenceStatus
ScheduleMisfire
DurableWorkReconciler
RestartRecovery
GracefulShutdown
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
Kafka
RabbitMQ
Pulsar
Temporal
Airflow
Quartz cluster
Celery
distributed workflow engine
general DAG engine
arbitrary user-defined jobs
arbitrary shell execution
arbitrary SQL jobs
cron SaaS
multi-datacenter scheduler
exactly-once distributed execution
preemptive thread killing
worker auto-scaling
Kubernetes Jobs
generic workflow compensation engine
```

---

# 6. Architecture Position

12H 使用：

```text
PostgreSQL durable queue
+
bounded in-process worker pools
+
typed handlers
+
Spring Modulith public events/application APIs
```

V1 不引入消息中间件。

---

# 7. Why PostgreSQL Queue

QSP 已经以：

```text
PostgreSQL = Source of Truth
```

作为核心架构。

V1 任务规模可由：

```text
indexed queue tables
FOR UPDATE SKIP LOCKED
bounded workers
```

可靠支撑。

---

# 8. Redis Role

Redis 可用于：

```text
non-authoritative wake-up hint
cache
worker dashboard projection
```

但：

```text
Redis loss
must not lose durable job
```

---

# 9. Job Registry

正式：

```text
JobRegistry
├── registryVersion
├── definitions
└── registryHash
```

---

# 10. Job Definition

```text
JobDefinition<P>
├── jobType
├── payloadSchema
├── ownerModule
├── queueClass
├── defaultPriority
├── sideEffectClass
├── retryPolicy
├── timeoutPolicy
├── concurrencyPolicy
├── cancellationPolicy
├── manualTriggerPolicy
├── scheduleAllowed
├── productionSensitivity
├── systemActorId
├── handlerVersion
└── definitionHash
```

---

# 11. Job Type

稳定命名：

```text
MARKET_GAP_RECOVERY
ACCOUNT_RECONCILIATION
ORDER_RECOVERY
EXECUTION_REQUEST_SUBMIT
ORDER_CANCEL_DISPATCH
BACKUP_VERIFY
DR_VERIFY
RESEARCH_RUN
BACKTEST_RUN
ARCHIVE_RUN
PURGE_RUN
NOTIFICATION_DELIVERY
CONFIG_CONVERGENCE_VERIFY
```

---

# 12. No Dynamic Job Types

不能从：

```text
database
UI
AI output
```

注册新的 executable job type。

---

# 13. Job Payload

持久化：

```text
jobType
payloadSchemaVersion
payloadJson
payloadHash
```

---

# 14. Payload Requirements

必须：

```text
typed
bounded
canonical
versioned
validated before enqueue
```

---

# 15. Payload Forbidden Content

禁止：

```text
SecretMaterial
password
token
private key
raw SQL
shell command
Java class name supplied by user
arbitrary URL unless job schema explicitly allows validated URI
unbounded binary
```

---

# 16. Payload Size

必须有：

```text
max payload bytes
```

大对象改存：

```text
domain ref / artifact ref
```

---

# 17. Job Source

```text
SCHEDULE
DOMAIN_EVENT
MANUAL
RECOVERY
SYSTEM
```

---

# 18. Source Ref

例如：

```text
schedule occurrence id
domainEventId
manual request id
recovery incident id
```

---

# 19. Job Queue Class

正式：

```text
LIVE_CRITICAL
RECOVERY
OPERATIONAL
RESEARCH
MAINTENANCE
NOTIFICATION
```

---

# 20. LIVE_CRITICAL

用于极少数需要及时交付的：

```text
already-authorized ExecutionRequest dispatch
critical private-event processing follow-up
```

业务安全仍属于 Trading/Live 域。

---

# 21. RECOVERY

例如：

```text
Order Recovery
Account Reconciliation
Market Recovery
```

---

# 22. OPERATIONAL

例如：

```text
Config convergence
health refresh
release verification
```

---

# 23. RESEARCH

例如：

```text
Backtest
Experiment
Walk-Forward
Shadow support
AI research
Evolution
```

---

# 24. MAINTENANCE

例如：

```text
Archive
Purge
Backup verification
cleanup
```

---

# 25. NOTIFICATION

例如：

```text
Email/Webhook operational notification
```

---

# 26. No Single Shared Unbounded Pool

必须至少隔离：

```text
LIVE_CRITICAL / RECOVERY
RESEARCH
MAINTENANCE
```

---

# 27. Recommended Pool Separation

V1：

```text
liveCriticalExecutor
recoveryExecutor
operationalExecutor
researchExecutor
maintenanceExecutor
notificationExecutor
```

线程数配置化且 bounded。

---

# 28. No `commonPool`

禁止 durable job使用：

```text
ForkJoinPool.commonPool()
CompletableFuture.supplyAsync(...)
```

无显式 executor。

---

# 29. No Raw Thread In Business Modules

Architecture test扫描：

```text
new Thread
Executors.new*
@Async
```

核心业务模块。

---

# 30. `@Scheduled`

只允许：

```text
infrastructure scheduler tick
health/housekeeping trigger
```

不得直接在 annotation method中执行业务 job body。

---

# 31. Correct Pattern

```text
@Scheduled tick
→ discover due schedule
→ create durable job
→ return
```

而不是：

```text
@Scheduled
→ execute reconciliation network calls directly
```

---

# 32. Job Priority

队列内部：

```text
CRITICAL
HIGH
NORMAL
LOW
```

---

# 33. Priority Is Operational

只用于：

```text
worker dispatch order
```

不改变：

```text
Risk
TradeEligibility
Strategy decisions
```

---

# 34. Queue Isolation Beats Global Priority

不能仅靠：

```text
research LOW
live HIGH
```

共享一个线程池。

必须保留：

```text
capacity isolation
```

---

# 35. Job Side Effect Class

正式：

```text
READ_ONLY
INTERNAL_IDEMPOTENT_MUTATION
DOMAIN_GOVERNED_EXTERNAL_MUTATION
EXTERNAL_IDEMPOTENT_NOTIFICATION
MAINTENANCE_MUTATION
```

---

# 36. READ_ONLY

例如：

```text
health query
Exchange order query
validation
```

---

# 37. INTERNAL_IDEMPOTENT_MUTATION

例如：

```text
persist derived projection
recompute cache
materialize research result using run idempotency
```

---

# 38. DOMAIN_GOVERNED_EXTERNAL_MUTATION

例如：

```text
ExecutionRequest submit
Order cancel dispatch
```

12H不拥有其外部副作用语义。

---

# 39. External Mutation Rule

Handler必须：

```text
call existing domain application API
```

不能直接：

```text
call Binance adapter
```

除非它本身就是 Trading module internal handler。

---

# 40. Trading Side Effect Authority

仍然：

```text
QSP-10C
```

---

# 41. Retry Policy

```text
JobRetryPolicy
├── mode
├── maxAttempts
├── initialDelay
├── multiplier
├── maxDelay
├── retryableFailureClasses
└── policyHash
```

---

# 42. Retry Mode

```text
NEVER
BOUNDED_FIXED
BOUNDED_EXPONENTIAL
DOMAIN_CONTROLLED
```

---

# 43. DOMAIN_CONTROLLED

Generic scheduler：

```text
does not decide retry
```

Handler/domain返回：

```text
RECOVERY_REQUIRED
```

或新 explicit domain action。

---

# 44. Execution Request Submit

V1 固定：

```text
retryMode = NEVER
```

因为 10C 正式规定：

```text
one automatic placement attempt
```

---

# 45. Order Cancel Dispatch

同样：

```text
generic retry = NEVER
```

ambiguous cancel：

```text
query / recovery
```

---

# 46. Order Recovery Query

可：

```text
BOUNDED_EXPONENTIAL
```

因为是读取/对账类工作。

---

# 47. Retry Wait

持久化：

```text
nextAttemptAt
```

worker不：

```text
Thread.sleep(backoff)
```

---

# 48. Retry Attempt

每次：

```text
new JobAttempt
```

同一个：

```text
BackgroundJob
```

---

# 49. Job Attempt

```text
JobAttempt
├── attemptId
├── jobId
├── attemptNo
├── workerInstanceId
├── fencingToken
├── startedAt
├── completedAt nullable
├── result
├── failureClass nullable
├── reasonCode nullable
├── safeErrorSummary nullable
└── attemptHash
```

---

# 50. Failure Class

```text
TRANSIENT
PERMANENT
AMBIGUOUS_SIDE_EFFECT
CANCELLED
LEASE_LOST
TIMEOUT
```

---

# 51. Timeout ≠ Retryable

`TIMEOUT` 是否 retry：

```text
depends on JobDefinition
```

对于 external mutation：

```text
timeout
→ AMBIGUOUS_SIDE_EFFECT / RECOVERY_REQUIRED
```

而不是自动 retry。

---

# 52. Job Execution Result

```text
SUCCESS
NO_OP
TRANSIENT_FAILURE
PERMANENT_FAILURE
RECOVERY_REQUIRED
CANCELLED
```

---

# 53. Job Reason Codes

至少：

```text
JOB_COMPLETED
JOB_NO_OP
JOB_PAYLOAD_INVALID
JOB_TYPE_NOT_REGISTERED
JOB_SCHEMA_UNSUPPORTED
JOB_NOT_BEFORE
JOB_DEADLINE_EXCEEDED
JOB_LEASE_LOST
JOB_HANDLER_TIMEOUT
JOB_TRANSIENT_FAILURE
JOB_PERMANENT_FAILURE
JOB_RETRY_EXHAUSTED
JOB_RECOVERY_REQUIRED
JOB_CANCEL_REQUESTED
JOB_CANCELLED
JOB_CANCELLATION_TOO_LATE
JOB_CONCURRENCY_BLOCKED
JOB_QUEUE_BACKPRESSURE
JOB_MISFIRE_SKIPPED
JOB_MISFIRE_FIRE_ONCE
JOB_MISFIRE_CATCH_UP_LIMIT
JOB_WORKER_NOT_READY
JOB_DOMAIN_PRECONDITION_FAILED
JOB_EXTERNAL_SIDE_EFFECT_AMBIGUOUS
```

---

# 54. Background Job

```text
BackgroundJob
├── jobId
├── jobType
├── queueClass
├── priority
├── source
├── sourceRef nullable
├── payloadSchemaVersion
├── payloadJson
├── payloadHash
├── idempotencyKey
├── status
├── notBefore
├── deadlineAt nullable
├── nextAttemptAt
├── attemptCount
├── maxAttempts
├── concurrencyKey nullable
├── requestedByActorSnapshotId nullable
├── executionActorId
├── createdAt
├── completedAt nullable
├── rowVersion
└── jobHash
```

---

# 55. Job Status

```text
QUEUED
CLAIMED
RUNNING
RETRY_WAIT
RECOVERY_REQUIRED
SUCCEEDED
FAILED
DEAD_LETTER
CANCEL_REQUESTED
CANCELLED
EXPIRED
```

---

# 56. Terminal Status

```text
SUCCEEDED
FAILED
DEAD_LETTER
CANCELLED
EXPIRED
```

---

# 57. RECOVERY_REQUIRED

不是 terminal business truth。

表示：

```text
generic worker must stop retrying
domain recovery flow required
```

---

# 58. Example

```text
ExecutionRequestSubmit
→ HTTP timeout after possible send
→ Order UNKNOWN
→ job RECOVERY_REQUIRED
→ Order Recovery / Reconciliation
```

---

# 59. No Generic Requeue

`RECOVERY_REQUIRED` 的 Live external mutation job：

```text
cannot click Retry
```

---

# 60. Job Idempotency Key

每类 JobDefinition必须声明：

```text
idempotency key builder
```

---

# 61. Examples

```text
ExecutionRequest submit
→ executionRequestId

Order Recovery
→ orderId + recoveryGeneration

Scheduled Reconciliation
→ accountId + scheduledOccurrenceTime

Backup Verify
→ backupManifestHash

Research Run
→ researchRunId
```

---

# 62. Idempotency Index

数据库：

```text
unique(jobType, idempotencyKey)
```

或按 JobDefinition scope配置。

---

# 63. Intentional Rerun

如果业务确实需要再次执行：

```text
new generation / new explicit rerun key
```

并保留：

```text
parentJobId
rerunReason
```

---

# 64. No Delete-To-Retry

不能删除旧 job行后重新 enqueue来绕过幂等。

---

# 65. Job Claim

使用 PostgreSQL：

```text
SELECT ... FOR UPDATE SKIP LOCKED
```

---

# 66. Claim Order

同 queue：

```text
priority DESC
nextAttemptAt ASC
createdAt ASC
```

保证稳定。

---

# 67. Claim Transaction

```text
select eligible job
→ verify queue/pool admission
→ set CLAIMED
→ assign worker
→ increment fencingToken
→ set leaseExpiresAt
→ commit
```

---

# 68. Execute Outside Claim Transaction

网络/长任务不得持有 claim DB transaction。

---

# 69. Job Lease

```text
JobLease
├── jobId
├── workerInstanceId
├── fencingToken
├── acquiredAt
├── heartbeatAt
├── expiresAt
└── leaseHash
```

---

# 70. Fencing Token

每次重新 claim：

```text
strictly increases
```

---

# 71. Completion Check

Worker完成时：

```text
WHERE jobId = ?
AND workerInstanceId = ?
AND fencingToken = ?
AND status IN (CLAIMED, RUNNING, CANCEL_REQUESTED)
```

不匹配：

```text
LEASE_LOST
```

---

# 72. Lease Expired Does Not Mean Worker Dead

旧 worker可能：

```text
GC pause
network pause
thread stall
```

所以 fencing必需。

---

# 73. Lease Heartbeat

长任务定期：

```text
extend lease
```

---

# 74. Heartbeat Failure

超过安全窗口：

```text
handler receives cancellation/lease-lost signal
```

并停止后续可停止步骤。

---

# 75. Stale Worker Domain Writes

Job fencing只保护：

```text
job state completion
```

领域写入仍必须：

```text
idempotent / optimistic lock / domain key
```

---

# 76. Exactly-Once Myth

正式：

```text
worker invocation may repeat
```

所以真正目标：

```text
duplicate invocation
→ no duplicate economic effect
```

---

# 77. External Side Effects

对外部系统必须依赖：

```text
stable client id
domain idempotency
reconciliation
```

不能依赖 Job Lease提供 exactly-once。

---

# 78. Worker Instance

```text
WorkerInstance
├── workerInstanceId
├── startupGeneration
├── processIdentity
├── startedAt
├── lastHeartbeatAt
├── state
└── capabilities
```

---

# 79. Worker Instance ID

是：

```text
ephemeral operational identity
```

不是业务身份。

---

# 80. Worker Pool Policy

```text
WorkerPoolPolicy
├── queueClass
├── maxConcurrency
├── maxClaimBatch
├── leaseDuration
├── heartbeatInterval
├── pollInterval
├── maxQueueDepthSoft
├── maxQueueDepthHard nullable
├── maxOldestAge
├── shutdownGracePeriod
└── policyHash
```

---

# 81. Bounded Executors

禁止：

```text
unbounded queue
cached thread pool
```

---

# 82. Queue Backpressure

```text
JobAdmissionPolicy
```

可以：

```text
ALLOW
DEFER
REJECT_NON_CRITICAL
PAUSE_SOURCE
```

---

# 83. Live Critical Admission

不能因为：

```text
Research queue full
```

被拒绝。

---

# 84. Research Backpressure

队列过深时：

```text
stop admitting new autonomous research
```

而不是继续无限堆积。

---

# 85. Maintenance Backpressure

DB压力高时：

```text
pause archive/purge/backup verify
```

---

# 86. Queue Hard Limit

对：

```text
RESEARCH / MAINTENANCE / NOTIFICATION
```

可配置。

---

# 87. Critical Queue Hard Limit

如果达到：

```text
incident
```

不能静默 drop。

---

# 88. Job Concurrency Policy

```text
ALLOW_PARALLEL
SINGLETON_GLOBAL
SINGLETON_SCOPE
KEYED
```

---

# 89. Examples

```text
Account Reconciliation
→ SINGLETON_SCOPE(accountId)

Backup Verify
→ KEYED(manifestHash)

Archive Range
→ KEYED(assetType + range)

Research Run
→ KEYED(runId)
```

---

# 90. Concurrency Key

必须：

```text
typed builder
```

不接受用户表达式。

---

# 91. Concurrency Lock

持久化：

```text
JobConcurrencyLease
```

---

# 92. Concurrency Lock Uses Fencing

与 JobLease同样防 stale owner。

---

# 93. Timeout Policy

```text
JobTimeoutPolicy
├── executionTimeout
├── heartbeatTimeout
├── timeoutOutcome
└── policyHash
```

---

# 94. Timeout Outcome

```text
FAIL_RETRYABLE
FAIL_PERMANENT
RECOVERY_REQUIRED
```

由 JobDefinition固定。

---

# 95. Deadline

Job可有：

```text
deadlineAt
```

---

# 96. Deadline Expired Before Start

```text
EXPIRED
```

---

# 97. Expired Scheduled Job

按业务定义：

```text
no execution
```

---

# 98. Do Not Run Stale Trading Work

任何过期：

```text
trading action intent
```

不允许因为 worker恢复而执行。

---

# 99. ExecutionRequest Freshness

Trading handler必须重新：

```text
execution-time preflight
```

即使 Job未过deadline。

---

# 100. Cancellation

正式：

```text
RequestJobCancellationCommand
```

---

# 101. Cancellation Policy

```text
NOT_CANCELLABLE
COOPERATIVE
BEFORE_START_ONLY
DOMAIN_CONTROLLED
```

---

# 102. Cancel Before Start

`QUEUED/RETRY_WAIT`：

可原子：

```text
→ CANCELLED
```

---

# 103. Cancel Running

```text
RUNNING
→ CANCEL_REQUESTED
```

---

# 104. Handler Cancellation Token

```text
JobCancellationToken
```

在 safe checkpoints检查。

---

# 105. Cancellation Too Late

若 side effect已发生：

```text
JOB_CANCELLATION_TOO_LATE
```

Job继续完成/进入recovery。

---

# 106. Generic Cancel Never Means Exchange Cancel

特别禁止：

```text
Cancel Background Job
→ Binance cancel order
```

Order cancel必须走 10C正式流程。

---

# 107. Job Dead Letter

定义：

```text
JobDeadLetter
├── deadLetterId
├── jobId
├── jobType
├── finalAttemptId
├── failureClass
├── reasonCode
├── createdAt
├── acknowledgedByActorSnapshotId nullable
├── acknowledgedAt nullable
├── resolutionRef nullable
└── deadLetterHash
```

---

# 108. Dead Letter Is Durable

不能：

```text
log and forget
```

---

# 109. Dead Letter Retry

不复活原 Job 状态。

创建：

```text
new Job / rerun generation
```

并保留：

```text
parentJobId
```

---

# 110. Live External Mutation Dead Letter

不提供 generic rerun。

引导：

```text
Order Recovery / Incident
```

---

# 111. Failure Classification

Handler不可只：

```text
throw Exception
```

然后 scheduler猜。

必须映射：

```text
typed JobExecutionResult / FailureClass
```

---

# 112. Unhandled Exception

默认：

```text
PERMANENT or definition-specific safe transient
```

生产推荐：

```text
fail conservative
```

---

# 113. Retryable Exceptions

必须：

```text
allowlist/classifier
```

不是：

```text
retry all RuntimeException
```

---

# 114. Retry Backoff

V1支持：

```text
fixed
exponential
```

---

# 115. Jitter

V1可不实现。

若实现：

```text
bounded deterministic jitter
```

并记录 policy。

---

# 116. No Recursive Retry

Handler内部不得：

```text
while(true)
retry network forever
```

---

# 117. Schedule Definition

```text
JobSchedule
├── scheduleId
├── jobType
├── ownerModule
├── status
├── currentVersionId
├── createdAt
└── scheduleHash
```

---

# 118. Schedule Version

```text
JobScheduleVersion
├── scheduleVersionId
├── scheduleId
├── version
├── scheduleType
├── expression
├── timezone
├── payloadTemplate
├── misfirePolicy
├── maxCatchUpOccurrences
├── notBefore nullable
├── expiresAt nullable
├── productionSensitivity
├── status
├── createdByActorSnapshotId
├── approvedByActorSnapshotId nullable
└── versionHash
```

---

# 119. Schedule Status

```text
DRAFT
ACTIVE
PAUSED
RETIRED
```

---

# 120. Schedule Type

V1：

```text
CRON
FIXED_INTERVAL
ONE_SHOT
```

---

# 121. Timezone

生产默认：

```text
UTC
```

---

# 122. Cron

使用：

```text
Spring CronExpression
```

或等价稳定 parser。

---

# 123. No User Arbitrary Script Cron

Cron只定义：

```text
time
```

不定义 executable code。

---

# 124. Fixed Interval

明确：

```text
activation anchor + interval
```

避免 worker completion漂移。

---

# 125. Schedule Occurrence

```text
ScheduledOccurrence
├── occurrenceId
├── scheduleId
├── scheduleVersionId
├── scheduledFor
├── generatedAt
├── status
├── jobId nullable
├── misfireReason nullable
└── occurrenceHash
```

---

# 126. Occurrence Uniqueness

```text
unique(scheduleVersionId, scheduledFor)
```

---

# 127. Occurrence Status

```text
PLANNED
ENQUEUED
SKIPPED
MISFIRED
CANCELLED
```

---

# 128. Schedule Evaluator

只负责：

```text
calculate due occurrences
apply misfire policy
enqueue jobs
advance nextFireAt
```

---

# 129. No Business Calls In Evaluator

---

# 130. Misfire Policy

正式：

```text
SKIP
FIRE_ONCE_NOW
CATCH_UP_BOUNDED
DOMAIN_RECONCILE
```

---

# 131. SKIP

错过即：

```text
record skipped occurrence
```

---

# 132. FIRE_ONCE_NOW

多个 missed occurrences：

```text
collapse to one current job
```

---

# 133. CATCH_UP_BOUNDED

最多：

```text
maxCatchUpOccurrences
```

---

# 134. DOMAIN_RECONCILE

不重放每次历史 occurrence。

而是：

```text
create one current reconciliation/recovery job
```

---

# 135. Critical Rule

生产交易动作：

```text
must not use CATCH_UP_BOUNDED
```

---

# 136. No Scheduler-Generated Trading Decision

禁止 JobSchedule：

```text
create BUY
create SELL
replay signal edge
replay closed Kline decision
```

---

# 137. Strategy Evaluation Trigger

仍来自：

```text
KlineClosedEvent
```

不是 cron。

---

# 138. Reconciliation Schedule

推荐：

```text
DOMAIN_RECONCILE
```

---

# 139. Backup Schedule

推荐：

```text
FIRE_ONCE_NOW
```

或按 12C policy。

---

# 140. Research Schedule

可：

```text
SKIP / CATCH_UP_BOUNDED
```

由 research policy。

---

# 141. Schedule Activation

生产敏感 schedule：

```text
HUMAN approval
```

---

# 142. Schedule Change

生成：

```text
new JobScheduleVersion
```

不能编辑 ACTIVE version。

---

# 143. Schedule Pause

```text
ACTIVE → PAUSED
```

不会取消已经：

```text
ENQUEUED/RUNNING
```

的 jobs。

---

# 144. Schedule Resume

恢复：

```text
PAUSED → ACTIVE
```

再按 misfire policy处理暂停期间 missed times。

---

# 145. Schedule Retirement

不再生成 future occurrences。

---

# 146. Manual Trigger

正式：

```text
ManualJobTriggerRequest
```

---

# 147. Manual Trigger Policy

Definition：

```text
DISABLED
OPERATOR_ALLOWED
ADMIN_ONLY
```

---

# 148. Manual Payload

仍必须：

```text
typed schema
```

不能 arbitrary JSON。

---

# 149. Manual Live Execution Submit

V1：

```text
DISABLED
```

不能通过 Job UI：

```text
manually trigger ExecutionRequest submit
```

---

# 150. Manual Reconciliation

允许：

```text
operator trigger
```

---

# 151. Manual Backup Verify

允许。

---

# 152. Requested By vs Execution Actor

BackgroundJob记录：

```text
requestedByActorSnapshotId
```

但 handler权限来自：

```text
executionActorId
```

---

# 153. No Human Permission Inheritance

例如 Human拥有 `LIVE_ADMIN`：

手动触发 Reconciliation Job不意味着：

```text
SYSTEM_RECONCILIATION
```

获得 Live Admin。

---

# 154. System Actors

建议：

```text
SYSTEM_JOB_SCHEDULER
SYSTEM_MARKET_RECOVERY
SYSTEM_ACCOUNT_RECONCILIATION
SYSTEM_ORDER_RECOVERY
SYSTEM_EXECUTION_DISPATCH
SYSTEM_RESEARCH_WORKER
SYSTEM_MAINTENANCE_WORKER
SYSTEM_NOTIFICATION_WORKER
```

---

# 155. Capability Ceiling

每个 SYSTEM actor：

```text
explicit allowed commands
```

不能 generic superuser。

---

# 156. Worker Handler

接口建议：

```java
public interface BackgroundJobHandler<P> {
    JobType jobType();

    JobExecutionResult execute(
        JobExecutionContext context,
        P payload
    );
}
```

---

# 157. Execution Context

```text
JobExecutionContext
├── jobId
├── attemptId
├── attemptNo
├── workerInstanceId
├── fencingToken
├── executionActor
├── configRevision
├── QspClock
├── cancellationToken
├── deadline
├── correlationContext
└── source
```

---

# 158. Handler Must Not Receive Repository Escape Hatch

不提供：

```text
GenericJdbcTemplate
EntityManager
ShellExecutor
```

作为通用 context capability。

---

# 159. Module Handler

应调用：

```text
module application service
```

或 module internal use case。

---

# 160. Cross-Module

必须通过：

```text
api/
Public Application Contract
Application Events
```

不跨 module `internal/`。

---

# 161. Event-Driven Jobs

链：

```text
Committed Domain/Application Event
→ idempotent Job Enqueue Consumer
→ durable BackgroundJob
```

---

# 162. After Commit

不能在业务 transaction未提交时：

```text
worker开始读不存在的数据
```

---

# 163. Event Duplicate

相同：

```text
event id / domain idempotency key
```

只 enqueue一个 logical job。

---

# 164. Event Loss Recovery

不能完全相信：

```text
event delivery always perfect
```

对关键 durable work需要：

```text
DurableWorkReconciler
```

---

# 165. Durable Work Reconciler

扫描权威 domain state：

```text
pending ExecutionRequest without dispatch job
UNKNOWN Order requiring recovery
stale Reconciliation request
```

并：

```text
idempotently enqueue missing work
```

---

# 166. No Scanner Business Mutation

Scanner只：

```text
detect missing work
enqueue
```

---

# 167. ExecutionRequest Reconciler

如果：

```text
ExecutionRequest ready
no associated dispatch Job
```

可补 enqueue。

但不能：

```text
create second Order
```

Trading handler仍按 10C检查 local Order/clientOrderId状态。

---

# 168. Startup Recovery

应用启动：

```text
register worker instance
load job registry
validate definitions
recover expired leases
recover stale CLAIMED/RUNNING
evaluate due schedules
run durable-work reconciler
start worker polling
```

---

# 169. Startup Does Not Blindly Mark RUNNING Failed

---

# 170. Expired Lease Recovery

根据 definition：

```text
idempotent safe job
→ QUEUED / RETRY_WAIT

external ambiguous job
→ RECOVERY_REQUIRED
```

---

# 171. Example

`EXECUTION_REQUEST_SUBMIT` worker crash：

```text
do not requeue submit
→ inspect Order / clientOrderId / Exchange
```

---

# 172. Restart Missed Schedule

按：

```text
MisfirePolicy
```

---

# 173. No Missed Trading Action Replay

再次固定。

---

# 174. Graceful Shutdown

流程：

```text
worker state → DRAINING
stop new claims
signal cooperative cancellation if shutdown deadline near
wait bounded
flush heartbeat/state
exit
```

---

# 175. Worker Pool State

```text
STARTING
RUNNING
PAUSED
DRAINING
STOPPED
FAILED
```

---

# 176. Pause Pool

不取消 in-flight job。

---

# 177. DRAINING

允许：

```text
current jobs finish
```

不领取新 job。

---

# 178. Forced Process Exit

未完成 job由：

```text
lease expiry + startup recovery
```

处理。

---

# 179. Job Admission

enqueue前：

```text
schema validation
idempotency check
queue policy
deadline validation
production safety policy
```

---

# 180. Queue Admission Failure

不能静默 drop。

返回：

```text
typed rejection
```

并按关键性告警。

---

# 181. Backpressure Hierarchy

正式：

```text
protect LIVE_CRITICAL
protect RECOVERY
then OPERATIONAL
throttle RESEARCH
throttle MAINTENANCE
```

---

# 182. No Research Borrowing Critical Pool

默认禁止。

---

# 183. Recovery May Borrow Operational Capacity

可选，

但：

```text
bounded
```

---

# 184. Database Pool Protection

Research/Maintenance job必须有：

```text
DB concurrency semaphore / query timeout
```

---

# 185. No Separate DB Required V1

可共享 Hikari，

但必须限制：

```text
research active DB jobs
maintenance active DB jobs
```

---

# 186. Research Resource Budget

复用 11E：

```text
job admission
worker concurrency
DB concurrency
AI budget
```

---

# 187. Live Incident

SEV1/SEV2期间：

```text
pause autonomous Research admission
pause heavy Maintenance
```

按 12D/11E policy。

---

# 188. Do Not Pause Recovery

Live incident期间：

```text
RECOVERY queue should continue
```

---

# 189. Maintenance Window

12E maintenance可：

```text
pause Research/Maintenance schedules
```

不应停止：

```text
Order Recovery
Account Reconciliation
```

---

# 190. Job Deadline vs Timeout

```text
deadlineAt = latest useful start/finish domain time
executionTimeout = max attempt runtime
```

不同概念。

---

# 191. Long Jobs

例如：

```text
Backtest
Archive
```

必须：

```text
checkpoint
heartbeat
cooperative cancel
```

---

# 192. Checkpoint

Job framework可提供：

```text
JobCheckpointStore
```

只保存：

```text
operational continuation cursor
```

---

# 193. Domain Checkpoint Authority

Backtest/Experiment本身已有：

```text
run state
```

时优先 domain state。

不要重复第二套事实。

---

# 194. Job Checkpoint

适合：

```text
archive cursor
notification batch cursor
```

---

# 195. No Checkpoint Of Secret

---

# 196. Job Progress

可记录：

```text
0..1 progress
current phase
safe counters
```

---

# 197. Progress Is Advisory

不作为业务完成事实。

---

# 198. Job Progress Model

```text
JobProgress
├── jobId
├── phase
├── completedUnits nullable
├── totalUnits nullable
├── progressRate nullable
├── updatedAt
└── progressHash
```

---

# 199. Unknown Total

允许：

```text
totalUnits = null
```

---

# 200. No Fake 100%

只有 terminal success：

```text
completed
```

---

# 201. Job Schedule Governance

生产 schedule变更必须审计。

关键 schedule如：

```text
Account Reconciliation
Backup
DR checks
```

禁用时：

```text
warning / incident according to policy
```

---

# 202. Schedule Safety Ceiling

定义：

```text
JobScheduleSafetyCeiling
```

---

# 203. Safety Ceiling Examples

```text
ExecutionRequestSubmit
→ scheduleAllowed = false

OrderCancelDispatch
→ scheduleAllowed = false

StrategyDecision
→ no job type

Live BUY generator
→ no job type

Account Reconciliation
→ minimum/maximum interval policy

Backup
→ maximum allowed interval based on RPO
```

---

# 204. Ceiling Is Not Configurable Away

Generic config不能：

```text
enable schedule on forbidden job
```

---

# 205. Schedule Interval Validation

生产：

```text
too frequent
→ reject
too sparse for required control
→ reject
```

对有 operational bounds 的 jobs。

---

# 206. Cron Timezone

推荐 UTC。

如果允许其他 timezone：

必须：

```text
DST behavior explicit
```

V1生产建议只允许 UTC，降低歧义。

---

# 207. One-Shot Schedule

过期未运行：

按：

```text
misfire policy
```

---

# 208. One-Shot Critical Operational

例如 maintenance follow-up：

可 `FIRE_ONCE_NOW`。

---

# 209. Schedule Deletion

V1：

```text
no hard delete
```

使用：

```text
RETIRED
```

---

# 210. Job Deletion

历史 Job：

```text
no hard delete until 12F retention policy
```

---

# 211. Retention

Job / Attempt / DeadLetter属于：

```text
OPERATIONAL_DURABLE / GOVERNANCE_RECORD depending type
```

由 12F控制。

---

# 212. Financial Job Lineage

与：

```text
ExecutionRequest / Order
```

相关的 Job metadata需保留足够时间供 recovery/audit。

---

# 213. Audit

至少记录：

```text
JOB_MANUAL_TRIGGERED
JOB_CANCEL_REQUESTED
JOB_REQUEUED
JOB_DEAD_LETTER_ACKNOWLEDGED
JOB_POOL_PAUSED
JOB_POOL_RESUMED
JOB_SCHEDULE_CREATED
JOB_SCHEDULE_APPROVED
JOB_SCHEDULE_ACTIVATED
JOB_SCHEDULE_PAUSED
JOB_SCHEDULE_RETIRED
JOB_SCHEDULE_MISFIRE
JOB_DEFINITION_VALIDATION_FAILED
```

---

# 214. Automatic Worker State

高频：

```text
CLAIM/RUN/SUCCESS
```

不要求每次进入 SecurityAuditEvent。

有：

```text
JobAttempt
structured log
metrics
```

即可。

---

# 215. Human Governance Audit

必须用：

```text
AuditActorSnapshot
```

---

# 216. RBAC

向 12A 增加：

```text
JOB_READ
JOB_MANUAL_TRIGGER
JOB_CANCEL
JOB_REQUEUE
JOB_DEAD_LETTER_MANAGE
JOB_SCHEDULE_READ
JOB_SCHEDULE_MANAGE
WORKER_POOL_READ
WORKER_POOL_MANAGE
```

---

# 217. Human-Only

生产至少：

```text
JOB_REQUEUE for critical job
JOB_DEAD_LETTER_MANAGE
JOB_SCHEDULE_MANAGE for production-sensitive schedule
WORKER_POOL_MANAGE for LIVE_CRITICAL/RECOVERY
```

---

# 218. AI Boundary

AI 可以：

```text
inspect research job status
suggest research rerun
```

AI 不能：

```text
pause LIVE_CRITICAL pool
requeue ExecutionRequest submit
activate production schedule
cancel recovery job
```

---

# 219. Automation Boundary

SYSTEM scheduler可：

```text
generate occurrences
enqueue
expire jobs
recover safe leases
```

不能：

```text
override Human schedule policy
retry ambiguous external mutation
```

---

# 220. Manual Requeue Policy

每 JobDefinition声明：

```text
manualRequeueAllowed
```

---

# 221. Forbidden Manual Requeue

至少：

```text
EXECUTION_REQUEST_SUBMIT
ORDER_CANCEL_DISPATCH
```

V1默认禁止。

---

# 222. Recovery Job Requeue

可允许：

```text
Order Recovery
Reconciliation
```

因为它们是查询/对账流程。

---

# 223. Frontend

新增：

```text
System / Jobs
System / Job Schedules
System / Workers
System / Dead Letters
```

---

# 224. Jobs Page

展示：

```text
jobType
queueClass
priority
source
status
attemptCount
notBefore
deadline
nextAttemptAt
createdAt
duration
safe reason
```

---

# 225. No Secret Payload UI

Payload默认展示：

```text
safe structured summary
```

不 raw dump敏感 JSON。

---

# 226. Job Detail

展示：

```text
definition
sideEffectClass
retryPolicy
cancellationPolicy
idempotencyKey hash/summary
attempt history
lease history summary
progress
source lineage
```

---

# 227. External Mutation Warning

`DOMAIN_GOVERNED_EXTERNAL_MUTATION`：

固定提示：

```text
Generic Retry is disabled. Use domain recovery/reconciliation.
```

---

# 228. No Retry Button

对于禁止 requeue的 job：

```text
button absent
```

---

# 229. Dead Letter Page

展示：

```text
job type
failure class
reason
attempts
age
resolution/runbook
```

---

# 230. Schedule Page

展示：

```text
jobType
schedule type
expression
UTC timezone
misfire policy
next fire
last occurrence
status
sensitivity
version
```

---

# 231. Schedule Editor

只能：

```text
registered scheduleAllowed JobType
```

---

# 232. No Arbitrary Payload Template

使用：

```text
typed form
```

---

# 233. Worker Page

展示：

```text
pool
state
concurrency
active count
queue depth
oldest queued age
lease reclaim count
heartbeat
```

---

# 234. Worker Pool Controls

`PAUSE/RESUME`：

按 RBAC。

---

# 235. Safety Warning

暂停：

```text
RECOVERY
LIVE_CRITICAL
```

必须显示严重 warning。

---

# 236. No “Pause All” Casual Button

如需要全停：

走 10D/maintenance。

---

# 237. Manual Trigger UI

仅 definition允许时显示。

---

# 238. Manual Trigger Requires Reason

生产：

```text
reason required
```

---

# 239. SSE

可：

```text
JobUpdated
JobAttemptUpdated
WorkerPoolUpdated
JobScheduleUpdated
DeadLetterCreated
```

---

# 240. Public API

建议：

```text
ListJobsQuery
GetJobQuery
ListJobAttemptsQuery
GetWorkerPoolsQuery
GetJobRegistryQuery
GetJobQueueSummaryQuery

TriggerManualJobCommand
RequestJobCancellationCommand
RequeueJobCommand
AcknowledgeDeadLetterCommand

ListJobSchedulesQuery
GetJobScheduleQuery
CreateJobScheduleVersionCommand
ValidateJobScheduleVersionCommand
ApproveJobScheduleVersionCommand
ActivateJobScheduleVersionCommand
PauseJobScheduleCommand
ResumeJobScheduleCommand
RetireJobScheduleCommand

PauseWorkerPoolCommand
ResumeWorkerPoolCommand
```

---

# 241. No Raw Job Enqueue API

外部前端不可：

```text
POST /jobs { type, arbitrary payload }
```

---

# 242. Internal Enqueue API

```text
EnqueueTypedJobCommand<P>
```

只能被：

```text
registered producers
```

调用。

---

# 243. Job Producer

Definition可列：

```text
allowedProducerModules
```

---

# 244. Producer Validation

例如：

```text
EXECUTION_REQUEST_SUBMIT
```

只能来自：

```text
trading
```

---

# 245. No AI Producer For Live Jobs

Architecture test。

---

# 246. Persistence

建议：

```text
job_definition_metadata
job_schedule
job_schedule_version
scheduled_occurrence
background_job
job_attempt
job_lease
job_concurrency_lease
job_progress
job_dead_letter
worker_instance
worker_pool_state
job_audit
```

---

# 247. Job Payload JSONB

存：

```text
validated typed JSON
```

---

# 248. Important Indexes

至少：

```text
background_job(status, queue_class, next_attempt_at, priority)
background_job(job_type, idempotency_key)
job_lease(expires_at)
job_schedule(status, next_fire_at)
scheduled_occurrence(schedule_version_id, scheduled_for) UNIQUE
job_dead_letter(created_at)
```

---

# 249. Queue Claim Index

必须通过 explain/test验证不会全表扫描。

---

# 250. Lease Time Authority

单实例仍使用：

```text
UTC
```

若未来多 worker实例：

推荐 lease acquisition/expiry比较使用：

```text
PostgreSQL CURRENT_TIMESTAMP
```

作为共享时间基准。

---

# 251. Business Time

Job payload/domain facts仍使用：

```text
QspClock / exchange event time
```

---

# 252. Scheduler Clock

Schedule calculation：

```text
QspClock
```

测试使用：

```text
FixedQspClock
```

---

# 253. No `Instant.now()` In Scheduler Core

---

# 254. Config

12G定义以下 typed config：

```text
qsp.jobs.enabled
qsp.jobs.scheduler.enabled
qsp.jobs.scheduler.tick-interval

qsp.jobs.pool.live-critical.max-concurrency
qsp.jobs.pool.recovery.max-concurrency
qsp.jobs.pool.operational.max-concurrency
qsp.jobs.pool.research.max-concurrency
qsp.jobs.pool.maintenance.max-concurrency
qsp.jobs.pool.notification.max-concurrency

qsp.jobs.lease-duration
qsp.jobs.heartbeat-interval
qsp.jobs.shutdown-grace-period
```

---

# 255. Safety Validation

必须：

```text
heartbeatInterval < leaseDuration
```

---

# 256. Concurrency Zero

如果 production：

```text
recovery.maxConcurrency = 0
```

需：

```text
warning/fail per environment policy
```

---

# 257. Live Critical Pool Disable

不能通过普通 dynamic config轻易：

```text
set to 0
```

若要停生产侧执行：

```text
10D / Live Control
```

更明确。

---

# 258. Research Concurrency

可 dynamic reduce。

放大：

```text
bounded by ConfigSafetyCeiling / resource policy
```

---

# 259. Worker Health

```text
WorkerHealth
├── schedulerTickAge
├── activeWorkers
├── queueSummaries
├── oldestCriticalJobAge
├── leaseReclaimRate
├── deadLetterCount
├── recoveryRequiredCount
├── status
└── healthHash
```

---

# 260. Worker Health Status

```text
HEALTHY
DEGRADED
UNHEALTHY
UNKNOWN
```

---

# 261. Observability Metrics

至少：

```text
qsp_jobs_enqueued_total{queue,job_group}
qsp_jobs_completed_total{queue,result}
qsp_jobs_attempts_total{queue,result}
qsp_jobs_queue_depth{queue}
qsp_jobs_oldest_queued_age_seconds{queue}
qsp_jobs_execution_duration_seconds{queue,job_group}
qsp_jobs_retry_wait_total{queue}
qsp_jobs_dead_letter_total{queue,reason_group}
qsp_jobs_recovery_required_total{job_group}
qsp_jobs_lease_reclaimed_total{queue}
qsp_jobs_lease_lost_total{queue}
qsp_jobs_worker_active{pool}
qsp_jobs_worker_capacity{pool}
qsp_jobs_scheduler_tick_age_seconds
qsp_jobs_schedule_misfire_total{policy}
```

---

# 262. Job Group Label

`job_group`必须：

```text
small bounded catalog
```

不要直接使用无限 job id。

---

# 263. No Job ID Metric Tag

---

# 264. Alerts

至少：

```text
JOB_SCHEDULER_STALLED
LIVE_CRITICAL_QUEUE_BACKLOG
RECOVERY_QUEUE_BACKLOG
JOB_DEAD_LETTER_CREATED
JOB_RECOVERY_REQUIRED
JOB_LEASE_CHURN_HIGH
JOB_WORKER_POOL_FAILED
JOB_CONVERGENCE_STALLED
JOB_SCHEDULE_MISFIRE_EXCESSIVE
RESEARCH_QUEUE_SATURATED
MAINTENANCE_QUEUE_SATURATED
```

---

# 265. Critical Live Backlog

由：

```text
age
count
domain state
```

共同判断。

---

# 266. Do Not Alert On Normal Empty Queue

---

# 267. Recovery Required External Mutation

例如 Execution submit ambiguity：

应高优先级并联动：

```text
Order Recovery / Incident
```

---

# 268. Incident Integration

12D可新增/使用：

```text
BACKGROUND_JOB
```

Incident type，

或映射到原领域：

```text
ORDER_RECOVERY
ACCOUNT_RECONCILIATION
CAPACITY
```

---

# 269. Queue Backlog Incident

Research backlog：

```text
RESEARCH/CAPACITY
```

不默认 Live incident。

---

# 270. Live Queue Stalled

可能：

```text
SEV1/SEV2
```

由 12D policy。

---

# 271. Job Runbooks

Codex 必须生成：

```text
docs/runbooks/BACKGROUND-JOB-OPERATIONS.md
docs/runbooks/JOB-DEAD-LETTER.md
docs/runbooks/WORKER-POOL-STALLED.md
docs/runbooks/SCHEDULER-MISFIRE.md
docs/runbooks/LIVE-EXECUTION-JOB-RECOVERY.md
```

---

# 272. BACKGROUND-JOB-OPERATIONS

至少：

```text
inspect queues
inspect worker pools
inspect leases
manual trigger safety
cancel semantics
retry semantics
requeue lineage
graceful shutdown
restart recovery
```

---

# 273. JOB-DEAD-LETTER

至少：

```text
classify failure
check sideEffectClass
inspect attempts
determine whether generic requeue allowed
never requeue ambiguous trading mutation
link incident/runbook
create explicit rerun if safe
```

---

# 274. WORKER-POOL-STALLED

至少：

```text
scheduler tick
worker heartbeat
DB connection pool
thread pool
queue age
lease churn
pause/resume
research isolation
restart safety
```

---

# 275. SCHEDULER-MISFIRE

至少：

```text
identify schedule/version
missed occurrence range
misfire policy
why trading actions are never catch-up replayed
how DOMAIN_RECONCILE works
```

---

# 276. LIVE-EXECUTION-JOB-RECOVERY

必须写：

```text
ExecutionRequest dispatch Job timeout/crash
≠ safe retry

1. Stop generic requeue
2. Inspect local Order / ExecutionRequest
3. Inspect stable clientOrderId
4. Query Exchange
5. Reconcile private stream
6. Import Order/Fill facts
7. Resolve UNKNOWN/ambiguous state
8. Verify reservation/Position/Portfolio
9. Only domain-authorized next action may proceed
```

---

# 277. Production Acceptance Integration

10F 应增加：

```text
JobRegistry valid
critical JobDefinitions present
scheduler tick healthy
LIVE_CRITICAL pool healthy
RECOVERY pool healthy
no unresolved critical dead letter
no unexpected RECOVERY_REQUIRED external mutation
critical schedules active
schedule versions valid
no excessive misfire
```

---

# 278. Deployment Integration

12E deployment：

```text
worker pools → DRAINING
stop new claims where appropriate
restart
startup recovery
resume pools
verify queues
```

---

# 279. Deployment Does Not Drain External Reality

即使 app停止：

```text
Exchange can still fill open Orders
```

所以重启后：

```text
reconciliation
```

仍必须。

---

# 280. Backup / DR Integration

12C restore后：

```text
restored QUEUED jobs
restored RUNNING jobs
```

不能直接全量继续。

---

# 281. Post-Restore Job Policy

必须根据：

```text
job type
restore point
external reality
deadline
domain state
```

reconcile。

---

# 282. Post-Restore Trading Jobs

```text
ExecutionRequest submit
Cancel dispatch
```

默认：

```text
RECOVERY_REQUIRED
```

直到 10C/12C reconcile。

---

# 283. Post-Restore Research Jobs

默认：

```text
do not auto-resume autonomous research
```

沿用 12C/11E。

---

# 284. Post-Restore Maintenance Jobs

可：

```text
re-evaluate from current lifecycle state
```

不要盲目 replay old batch。

---

# 285. Post-Restore Schedules

重新计算：

```text
current active schedule
+
misfire policy
```

---

# 286. No Duplicate Historical Occurrence

unique occurrence key保护。

---

# 287. Config Integration

12G负责：

```text
pool sizing
lease duration
poll interval
schedule technical bounds
```

---

# 288. Schedule Version Is Specialized Governance

不把 cron表达式塞进：

```text
generic raw config key
```

绕过 12H validation。

---

# 289. Research Integration

11E Autonomous Research必须通过：

```text
RESEARCH Job Queue
```

---

# 290. Research Orchestrator Cannot Create Live Job

Architecture test。

---

# 291. Research Job Cancellation

可 cooperative。

---

# 292. Research Rerun

生成：

```text
new run / new job generation
```

不篡改旧结果。

---

# 293. Backtest Job

真正结果 authority：

```text
BacktestRun
```

Job只是执行载体。

---

# 294. Experiment Job

同理：

```text
ExperimentRun / CandidateRun
```

是 domain state。

---

# 295. Job Success But Domain Failed

可以存在：

```text
Job NO_OP/SUCCESS
```

而 domain run：

```text
FAILED
```

如果 handler成功完成“处理失败状态”这一职责。

必须避免 UI混淆。

---

# 296. Domain Outcome

Job detail可链接：

```text
domain subject status
```

---

# 297. Notification Jobs

外部 webhook/email可：

```text
bounded retry
```

但必须有：

```text
notification idempotency / dedup
```

---

# 298. Webhook Ambiguity

重复 notification通常可接受，

但若 provider支持 idempotency：

应使用。

---

# 299. Notification Dead Letter

不影响原 Incident存在。

---

# 300. Backup Verification Job

可 retry read-only。

---

# 301. Archive/Purge Jobs

Archive：

```text
idempotent / checkpointed
```

Purge：

```text
uses pre-approved PurgePlan
```

Job不能扩大 purge scope。

---

# 302. Config Convergence Job

只：

```text
verify/apply approved snapshot
```

不能自行修改 config。

---

# 303. Schedule Security

Cron/payload validation防：

```text
resource abuse
```

---

# 304. Minimum Schedule Interval

每 JobDefinition可定义：

```text
minInterval
```

---

# 305. Maximum Schedule Interval

关键 operational job可定义：

```text
maxInterval
```

---

# 306. No 1ms Cron

除非明确 JobDefinition允许；

V1默认拒绝过高频率。

---

# 307. Scheduler Tick Frequency

技术 tick可较频繁，

但：

```text
job schedule frequency != scheduler poll frequency
```

---

# 308. Poll Thundering Herd

单实例V1简单。

未来多实例：

```text
SKIP LOCKED
```

已提供安全基础。

---

# 309. Scheduler Leader

V1不要求 leader election。

多个实例可：

```text
claim due schedule rows using DB locks
```

---

# 310. Schedule Generation Transaction

```text
lock due schedule
calculate occurrence
insert occurrence idempotently
insert job
advance nextFireAt
commit
```

---

# 311. No Network In Schedule Transaction

---

# 312. Job Enqueue Transaction

短事务。

---

# 313. Worker Completion Transaction

短事务。

---

# 314. Handler Network Calls

事务外。

---

# 315. Domain Transaction

由具体 application use case管理。

---

# 316. Job Result Persistence Failure

如果 handler已完成 domain mutation，但 Job complete写失败：

可能再次执行。

因此：

```text
domain idempotency mandatory
```

---

# 317. This Is Expected At-Least-Once Case

必须测试。

---

# 318. Crash Point Tests

至少：

```text
after claim before handler
after handler domain commit before job completion
after external request may-have-sent
after attempt write before job state update
during heartbeat
during retry scheduling
during graceful shutdown
```

---

# 319. Testing Clock

使用：

```text
FixedQspClock
```

测试：

```text
schedule
misfire
deadline
retry
expiry
```

---

# 320. Test — Durable Enqueue

restart后 Job仍存在。

---

# 321. Test — Redis Loss

Job不丢。

---

# 322. Test — Duplicate Enqueue

same idempotency key returns existing logical job。

---

# 323. Test — Intentional Rerun

new generation allowed with lineage。

---

# 324. Test — Unknown Job Type

fail closed。

---

# 325. Test — Unsupported Payload Schema

fail closed。

---

# 326. Test — Secret Payload

rejected。

---

# 327. Test — Arbitrary SQL Payload

impossible by schema/API。

---

# 328. Test — Arbitrary Shell Payload

impossible。

---

# 329. Test — Queue Isolation

Research saturation does not consume Live threads。

---

# 330. Test — Recovery Isolation

Research cannot starve Recovery。

---

# 331. Test — Bounded Executor

queue/thread bounds enforced。

---

# 332. Test — Claim SKIP LOCKED

concurrent workers claim different jobs。

---

# 333. Test — Fencing Token

reclaim increments token。

---

# 334. Test — Stale Worker Completion

rejected。

---

# 335. Test — Lease Expiry

safe idempotent job requeued。

---

# 336. Test — External Mutation Lease Expiry

RECOVERY_REQUIRED。

---

# 337. Test — Heartbeat

extends lease。

---

# 338. Test — Heartbeat Lost

worker stops safe checkpoints。

---

# 339. Test — Domain Commit Then Job Completion Failure

duplicate invocation no duplicate economic effect。

---

# 340. Test — Retry Bounded

maxAttempts honored。

---

# 341. Test — Retry Wait Persisted

no sleeping worker。

---

# 342. Test — Retry All Exception Forbidden

classifier required。

---

# 343. Test — Execution Submit Timeout

no retry; recovery required。

---

# 344. Test — Execution Submit Pre-Send Failure

generic scheduler still does not create second automatic submit in V1。

---

# 345. Test — Cancel Dispatch Ambiguous

recovery required。

---

# 346. Test — Order Recovery Read Retry

bounded retry allowed。

---

# 347. Test — Cancel Queued Job

terminal CANCELLED。

---

# 348. Test — Cancel Running Job

CANCEL_REQUESTED cooperative。

---

# 349. Test — Cancel Too Late

side effect preserved; no lie。

---

# 350. Test — Generic Cancel Does Not Exchange Cancel

architecture/domain test。

---

# 351. Test — Dead Letter

retry exhausted persists record。

---

# 352. Test — Dead Letter Rerun

new Job, old history unchanged。

---

# 353. Test — No Rerun Button External Mutation

frontend/backend denied。

---

# 354. Test — Concurrency Singleton

only one account reconciliation。

---

# 355. Test — Keyed Concurrency

different accounts may run independently。

---

# 356. Test — Deadline Expired

job EXPIRED before start。

---

# 357. Test — Stale Trading Job

not executed。

---

# 358. Test — Execution-Time Preflight

still rechecks current Live state。

---

# 359. Test — Schedule Occurrence Unique

duplicate tick no duplicate occurrence。

---

# 360. Test — SKIP Misfire

no job。

---

# 361. Test — FIRE_ONCE_NOW

many missed → one job。

---

# 362. Test — CATCH_UP_BOUNDED

cap enforced。

---

# 363. Test — DOMAIN_RECONCILE

one current reconciliation, no historical replay storm。

---

# 364. Test — Trading Schedule Forbidden

cannot schedule Execution submit / BUY / SELL。

---

# 365. Test — Strategy Decision Cron Absent

registry has no job type。

---

# 366. Test — Schedule Version Immutable

ACTIVE version cannot edit。

---

# 367. Test — Pause Schedule

future occurrence stops; current jobs unchanged。

---

# 368. Test — Resume Misfire

policy applied。

---

# 369. Test — Retire

no future job。

---

# 370. Test — Manual Live Submit

denied。

---

# 371. Test — Manual Reconciliation

allowed with permission/reason。

---

# 372. Test — RequestedBy Does Not Grant Execution Permissions

pass。

---

# 373. Test — SYSTEM Actor Ceiling

cannot invoke unauthorized command。

---

# 374. Test — Event Duplicate

one Job。

---

# 375. Test — Missing Event Recovery

DurableWorkReconciler enqueues missing job。

---

# 376. Test — Reconciler No Business Mutation

architecture test。

---

# 377. Test — Startup Running Job

not blindly FAILED。

---

# 378. Test — Startup Execution Job

recovery required rather than resubmit。

---

# 379. Test — Restart Misfire

correct policy。

---

# 380. Test — No Historical Trade Catchup

pass。

---

# 381. Test — Graceful Shutdown

no new claim; current jobs bounded drain。

---

# 382. Test — Forced Shutdown

lease recovery works。

---

# 383. Test — Backpressure Research

new autonomous research deferred/rejected。

---

# 384. Test — Live Queue Not Rejected By Research Saturation

pass。

---

# 385. Test — Maintenance Paused Under DB Pressure

pass。

---

# 386. Test — Incident Pauses Research Not Recovery

pass。

---

# 387. Test — Job Progress Advisory

not domain truth。

---

# 388. Test — Unknown Total Progress

supported。

---

# 389. Test — Safety Ceiling Schedule

forbidden schedule cannot be enabled by config。

---

# 390. Test — Schedule Interval Bounds

enforced。

---

# 391. Test — Cron UTC

deterministic。

---

# 392. Test — Job Retention

12F policy integration。

---

# 393. Test — Job Payload UI Redaction

no Secret sentinel。

---

# 394. Test — Worker Pause RBAC

critical pool Human-only。

---

# 395. Test — AI Cannot Manage Critical Jobs

denied。

---

# 396. Test — AI Cannot Activate Schedule

denied。

---

# 397. Test — Post-Restore Execution Jobs

RECOVERY_REQUIRED。

---

# 398. Test — Post-Restore Research

does not auto-resume。

---

# 399. Test — Post-Restore Maintenance

re-evaluates current state, not blind replay。

---

# 400. Test — Config Pool Bounds

12G Safety Ceiling enforced。

---

# 401. Test — Scheduler Metrics Cardinality

no jobId/sourceRef tag。

---

# 402. Test — Scheduler Stalled Alert

fires。

---

# 403. Test — Live Critical Backlog Alert

fires on configured age。

---

# 404. Test — Recovery Required Incident

integration works。

---

# 405. Test — Deployment Drain/Resume

workers recover correctly。

---

# 406. Test — No Network In Scheduler Transaction

architecture/integration assertion。

---

# 407. Test — No Network In Claim Transaction

pass。

---

# 408. Test — Completion Idempotency

duplicate completion rejected/no-op。

---

# 409. Test — Concurrent Completion/Reclaim

fencing resolves correctly。

---

# 410. Architecture Tests

必须断言：

```text
business modules do not create unmanaged raw threads for durable work
business modules do not use commonPool for durable work
@Scheduled business methods do not execute domain work directly
SchedulerEvaluator has no Binance gateway dependency
Job framework has no StrategyDecision creation authority
Job framework has no LiveTradingControl mutation authority
Job framework has no RiskPolicy activation authority
Job framework has no Promotion approval authority
Research Orchestrator cannot produce LIVE_CRITICAL trading jobs
AI module cannot manage critical worker pools
generic cancellation cannot invoke Exchange cancel
generic retry cannot invoke a second ExecutionRequest submit attempt
Redis is not durable job authority
```

---

# 411. PostgreSQL Testcontainers

必须覆盖：

```text
enqueue/idempotency
claim with SKIP LOCKED
lease
fencing
heartbeat
retry
dead letter
cancellation
schedule occurrence
misfire
concurrency lease
worker instance
startup recovery
audit
indexes/query plans
concurrent workers
```

---

# 412. Multi-Worker Integration Test

至少启动：

```text
2 worker instances
```

共享 PostgreSQL，

验证：

```text
no same attempt ownership
safe reclaim
idempotent duplicate invocation handling
```

---

# 413. External Side-Effect Simulation

模拟：

```text
request sent
response lost
worker crashes
lease expires
second worker recovers
```

断言：

```text
no second automatic submit
RECOVERY_REQUIRED
domain reconciliation path
```

---

# 414. Queue Saturation Integration Test

灌入大量：

```text
RESEARCH
```

任务，

确认：

```text
LIVE_CRITICAL
RECOVERY
```

仍可在保留容量内执行。

---

# 415. Performance Requirements

Queue claim必须：

```text
indexed
bounded batch
short transaction
```

---

# 416. No Whole Queue Load

---

# 417. Polling

空队列时：

```text
bounded poll interval
```

避免 busy-spin。

---

# 418. Wake-up Optimization

可选：

```text
PostgreSQL LISTEN/NOTIFY
in-process signal
Redis hint
```

只作为：

```text
latency optimization
```

不能替代持久化队列。

---

# 419. Job Result Size

JobAttempt只保存：

```text
safe summary / refs
```

不保存巨大 result payload。

---

# 420. Logs

必须 safe structured：

```text
jobType
queue
attemptNo
status
reasonCode
workerPool
correlationId
```

---

# 421. No Raw Payload Log

默认不打印完整 `payloadJson`。

---

# 422. Runbooks

Codex 必须生成：

```text
docs/runbooks/BACKGROUND-JOB-OPERATIONS.md
docs/runbooks/JOB-DEAD-LETTER.md
docs/runbooks/WORKER-POOL-STALLED.md
docs/runbooks/SCHEDULER-MISFIRE.md
docs/runbooks/LIVE-EXECUTION-JOB-RECOVERY.md
```

---

# 423. Implementation Tasks

## Task 1 — Job Common Model

实现：

```text
JobType
JobDefinition
JobRegistry
JobPayloadSchema
JobSideEffectClass
JobRetryPolicy
JobTimeoutPolicy
JobConcurrencyPolicy
```

## Task 2 — Durable Job Persistence

实现：

```text
BackgroundJob
JobAttempt
JobLease
JobDeadLetter
JobProgress
```

## Task 3 — Enqueue API

实现 typed：

```text
EnqueueTypedJobCommand
```

含 payload validation / idempotency。

## Task 4 — Queue Claim

实现 PostgreSQL：

```text
FOR UPDATE SKIP LOCKED
```

短事务。

## Task 5 — Lease / Fencing

实现：

```text
claim token
heartbeat
reclaim
stale completion rejection
```

## Task 6 — Worker Registry

实现：

```text
WorkerInstance
WorkerPool
WorkerHealth
```

## Task 7 — Pool Isolation

建立独立 bounded executors：

```text
LIVE_CRITICAL
RECOVERY
OPERATIONAL
RESEARCH
MAINTENANCE
NOTIFICATION
```

## Task 8 — Handler Registry

code-first typed handler mapping。

## Task 9 — Failure Classification

实现：

```text
typed result
bounded retry
no retry-all
```

## Task 10 — External Mutation Safety

为：

```text
EXECUTION_REQUEST_SUBMIT
ORDER_CANCEL_DISPATCH
```

固定：

```text
generic retry NEVER
manual requeue forbidden
ambiguous → RECOVERY_REQUIRED
```

## Task 11 — Cancellation

实现 cooperative cancellation。

## Task 12 — Dead Letter

实现 durable DLQ metadata + governed rerun。

## Task 13 — Concurrency

实现 keyed/singleton concurrency lease。

## Task 14 — Schedules

实现：

```text
JobSchedule
JobScheduleVersion
ScheduledOccurrence
Cron/FixedInterval/OneShot
```

## Task 15 — Misfire

实现：

```text
SKIP
FIRE_ONCE_NOW
CATCH_UP_BOUNDED
DOMAIN_RECONCILE
```

## Task 16 — Schedule Safety Ceiling

禁止 Trading Decision / external mutation schedule。

## Task 17 — Manual Trigger

仅 registered/allowed JobDefinition。

## Task 18 — System Actors

实现 per-job capability ceiling。

## Task 19 — Event Producer

实现 after-commit idempotent enqueue。

## Task 20 — DurableWorkReconciler

为关键 pending domain work补漏。

## Task 21 — Startup Recovery

处理：

```text
expired leases
stale claimed/running
misfires
missing critical work
```

## Task 22 — Graceful Shutdown

实现 DRAINING。

## Task 23 — Backpressure

实现 queue admission / research throttling。

## Task 24 — Deployment / DR

集成 12C/12E restart/restore规则。

## Task 25 — Config

12G typed config + safety ceilings。

## Task 26 — RBAC

扩展 12A permissions。

## Task 27 — Frontend

实现 Jobs/Schedules/Workers/Dead Letters。

## Task 28 — Observability

实现 metrics/alerts/health。

## Task 29 — Runbooks

生成第 422 节文件。

## Task 30 — Tests

完成本规格全部 test matrix。

---

# 424. Production Job Definition Minimum Catalog

V1 至少注册并明确策略：

```text
MARKET_GAP_RECOVERY
ACCOUNT_RECONCILIATION
ORDER_RECOVERY
EXECUTION_REQUEST_SUBMIT
ORDER_CANCEL_DISPATCH
BACKUP_VERIFY
DR_VERIFY
CONFIG_CONVERGENCE_VERIFY
RESEARCH_RUN
BACKTEST_RUN
ARCHIVE_RUN
PURGE_RUN
NOTIFICATION_DELIVERY
```

对每个必须指定：

```text
queueClass
sideEffectClass
retryPolicy
timeoutPolicy
concurrencyPolicy
cancellationPolicy
manualTriggerPolicy
scheduleAllowed
systemActor
```

---

# 425. Recommended Critical Definitions

## ACCOUNT_RECONCILIATION

```text
queue = RECOVERY
sideEffect = READ_ONLY / INTERNAL_IDEMPOTENT_MUTATION
retry = BOUNDED_EXPONENTIAL
concurrency = SINGLETON_SCOPE(accountId)
manual trigger = OPERATOR_ALLOWED
schedule = allowed
misfire = DOMAIN_RECONCILE
```

## ORDER_RECOVERY

```text
queue = RECOVERY
sideEffect = READ_ONLY / INTERNAL_IDEMPOTENT_MUTATION
retry = BOUNDED_EXPONENTIAL
concurrency = KEYED(orderId)
manual trigger = OPERATOR_ALLOWED
schedule = false
```

## EXECUTION_REQUEST_SUBMIT

```text
queue = LIVE_CRITICAL
sideEffect = DOMAIN_GOVERNED_EXTERNAL_MUTATION
retry = NEVER
timeout outcome = RECOVERY_REQUIRED
manual requeue = false
manual trigger = false
schedule = false
idempotency = executionRequestId
```

## ORDER_CANCEL_DISPATCH

```text
queue = LIVE_CRITICAL
sideEffect = DOMAIN_GOVERNED_EXTERNAL_MUTATION
retry = NEVER
timeout outcome = RECOVERY_REQUIRED
manual requeue = false
manual trigger = false
schedule = false
```

## RESEARCH_RUN

```text
queue = RESEARCH
retry = bounded according to research task type
manual trigger = policy
schedule = optional
cancel = cooperative
```

## ARCHIVE_RUN

```text
queue = MAINTENANCE
retry = bounded
cancel = cooperative
checkpoint = required for large run
```

## PURGE_RUN

```text
queue = MAINTENANCE
retry = conservative
payload = exact approved PurgePlanId
cannot expand scope
```

---

# 426. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Job Registry:
- definitions:
- payload schemas:
- side-effect classes:
- safety ceilings:
- system actors:

Durable Queue:
- PostgreSQL schema:
- enqueue:
- idempotency:
- indexes:
- claim:
- SKIP LOCKED:

Lease / Fencing:
- token:
- heartbeat:
- expiry:
- reclaim:
- stale worker protection:

Workers:
- pools:
- bounded executors:
- queue isolation:
- resource budgets:
- health:
- graceful shutdown:

Retry:
- policies:
- failure classes:
- persisted backoff:
- timeout semantics:
- external mutation rules:

Cancellation:
- policies:
- cooperative token:
- too-late behavior:
- no Exchange cancel shortcut:

Dead Letter:
- persistence:
- acknowledgment:
- rerun lineage:
- forbidden external-mutation rerun:

Schedules:
- versioning:
- CRON:
- FIXED_INTERVAL:
- ONE_SHOT:
- occurrence identity:
- misfire policies:
- safety ceilings:

Manual Trigger:
- policies:
- RBAC:
- typed payload:
- reason/audit:

Event Jobs:
- after-commit enqueue:
- duplicate protection:
- DurableWorkReconciler:

Startup / Restart:
- stale jobs:
- expired leases:
- external mutation recovery:
- missed schedules:

Backpressure:
- Live/Recovery protection:
- Research throttling:
- Maintenance throttling:
- DB concurrency:

Deployment / DR:
- draining:
- restart:
- restore reconciliation:
- no historical trading replay:

RBAC:
- permissions:
- Human-only:
- AI boundaries:
- SYSTEM capability ceilings:

Persistence:
- ...

Frontend:
- ...

Observability:
- metrics:
- alerts:
- worker health:

Runbooks:
- BACKGROUND-JOB-OPERATIONS.md
- JOB-DEAD-LETTER.md
- WORKER-POOL-STALLED.md
- SCHEDULER-MISFIRE.md
- LIVE-EXECUTION-JOB-RECOVERY.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- Kafka/RabbitMQ/Pulsar
- Temporal/Airflow
- general DAG/workflow engine
- distributed exactly-once execution
- Kubernetes Jobs
- worker autoscaling
- user-defined executable jobs
- percentage scheduler sharding
- multi-region scheduler

TODO:
- ...

Blockers:
- ...
```

---

# 427. Acceptance Criteria

完成后必须满足：

1. Schedule ≠ Job。
2. Job ≠ Attempt。
3. Trigger ≠ Execution。
4. Enqueued ≠ Started。
5. Started ≠ Side Effect Happened。
6. Lease ≠ Exactly-Once。
7. Lease Expired ≠ Worker Dead。
8. Timeout ≠ Safe Retry。
9. Retry ≠ Replay。
10. Retry ≠ Recovery。
11. Dead Letter ≠ Deleted。
12. Cancel Requested ≠ Cancelled。
13. Job Cancelled ≠ External Side Effect Cancelled。
14. Scheduler ≠ Business Authority。
15. Worker ≠ Authorization Authority。
16. Research Queue ≠ Live Queue。
17. Missed Schedule ≠ Catch Up Everything。
18. Restart Recovery ≠ Replay Trading Action。
19. Generic Retry ≠ Order Retry。
20. Job Actor ≠ Human Requester。
21. durable jobs survive restart。
22. PostgreSQL is durable queue authority。
23. Redis is not authority。
24. invocation assumed at-least-once。
25. handlers idempotent or non-retryable。
26. no exactly-once claim。
27. ambiguous trading side effect no generic retry。
28. Execution submit no second auto attempt。
29. UNKNOWN routes recovery。
30. cancel ambiguity routes recovery。
31. lease uses fencing。
32. stale worker cannot complete。
33. payload typed/versioned。
34. no Secret payload。
35. no arbitrary SQL。
36. no arbitrary shell。
37. registry code-first。
38. unknown job fail closed。
39. workers bounded。
40. Research cannot starve Live/Recovery。
41. Maintenance cannot starve Live/Recovery。
42. explicit misfire policy。
43. no historical trade replay。
44. cancellation cooperative。
45. generic cancellation does not cancel Exchange order。
46. retries bounded。
47. backoff persisted。
48. crash recovery deterministic。
49. manual rerun lineage preserved。
50. SYSTEM actor ceiling explicit。
51. no requester permission inheritance。
52. AI cannot manage production critical jobs。
53. worker cannot bypass Live/Risk/Safety。
54. QspClock used。
55. no unmanaged durable threads。
56. PostgreSQL queue architecture completed。
57. no Kafka/middleware V1。
58. JobRegistry completed。
59. JobDefinition completed。
60. stable JobType completed。
61. no dynamic executable type。
62. payload canonical/bounded。
63. source model completed。
64. queue classes completed。
65. pool isolation completed。
66. no commonPool。
67. no direct business @Scheduled execution。
68. job priority semantics completed。
69. queue isolation stronger than priority。
70. side effect classes completed。
71. domain-governed external mutation completed。
72. retry modes completed。
73. submit/cancel generic retry NEVER。
74. Order Recovery retry allowed safely。
75. retry wait persistent。
76. attempts append-only。
77. failure classes completed。
78. timeout handling typed。
79. execution results completed。
80. reason codes completed。
81. BackgroundJob completed。
82. status model completed。
83. RECOVERY_REQUIRED semantics completed。
84. no generic requeue for external mutation。
85. idempotency keys per definition。
86. unique logical job enforced。
87. intentional rerun uses generation/lineage。
88. no delete-to-retry。
89. SKIP LOCKED claim completed。
90. deterministic claim order。
91. claim transaction short。
92. network outside claim transaction。
93. JobLease completed。
94. fencing monotonic。
95. stale completion rejected。
96. heartbeat completed。
97. lease lost safe stop。
98. domain writes independently idempotent。
99. at-least-once duplicate economic effect prevented。
100. external idempotency/reconciliation completed。
101. WorkerInstance completed。
102. pool policies completed。
103. bounded executors completed。
104. backpressure completed。
105. research admission throttling completed。
106. critical queue overflow not silent。
107. concurrency policies completed。
108. typed concurrency key。
109. concurrency lease fencing。
110. timeout policy completed。
111. deadline semantics completed。
112. stale trading work not executed。
113. execution-time preflight still required。
114. cancellation policies completed。
115. queued cancellation atomic。
116. running cancellation cooperative。
117. too-late cancellation truthful。
118. no generic Exchange cancel。
119. durable Dead Letter completed。
120. dead letter rerun creates new job。
121. no rerun UI for unsafe job。
122. exception classifier completed。
123. no retry-all RuntimeException。
124. backoff completed。
125. no recursive infinite retry。
126. JobSchedule completed。
127. version completed。
128. schedule status completed。
129. CRON/FIXED_INTERVAL/ONE_SHOT completed。
130. UTC default。
131. cron only time semantics。
132. occurrence completed。
133. occurrence uniqueness completed。
134. evaluator no business calls。
135. misfire policies completed。
136. trading catch-up prohibited。
137. no scheduler-generated decision。
138. Strategy evaluation remains KlineClosedEvent。
139. Reconciliation DOMAIN_RECONCILE。
140. Backup FIRE_ONCE compatible。
141. Research bounded misfire。
142. schedule activation governed。
143. ACTIVE version immutable。
144. pause/resume semantics completed。
145. retirement completed。
146. manual trigger typed。
147. live submit manual trigger denied。
148. manual reconciliation allowed。
149. requester/execution actor separation。
150. system actors completed。
151. capability ceiling completed。
152. handler interface completed。
153. execution context completed。
154. no generic DB/shell escape hatch。
155. module handler uses application API。
156. cross-module boundary respected。
157. event-driven enqueue after commit。
158. duplicate event one job。
159. DurableWorkReconciler completed。
160. scanner does not mutate business state。
161. ExecutionRequest missing-job recovery safe。
162. startup recovery sequence completed。
163. no running→failed blind conversion。
164. external expired lease → recovery required。
165. restart misfire correct。
166. no missed trade replay。
167. graceful shutdown completed。
168. pool states completed。
169. forced exit lease recovery completed。
170. enqueue admission completed。
171. admission rejection typed。
172. backpressure hierarchy completed。
173. no research critical-pool borrowing。
174. DB concurrency protection completed。
175. incident pauses research not recovery。
176. maintenance does not stop recovery。
177. deadline vs timeout separated。
178. long jobs checkpoint/heartbeat/cancel。
179. no duplicate domain checkpoint truth。
180. progress advisory completed。
181. unknown total supported。
182. no fake 100%。
183. schedule governance audited。
184. schedule safety ceiling completed。
185. schedule interval bounds completed。
186. no 1ms abuse by default。
187. no hard delete schedules/jobs outside retention。
188. financial job lineage retention completed。
189. governance audit completed。
190. SYSTEM transitions not over-audited。
191. RBAC permissions completed。
192. Human-only critical controls completed。
193. AI boundaries completed。
194. SYSTEM scheduler boundaries completed。
195. manual requeue policy completed。
196. external mutation requeue forbidden。
197. frontend pages completed。
198. payload UI redacted。
199. job detail completed。
200. external mutation warning completed。
201. no retry button completed。
202. dead letter page completed。
203. schedule page/editor typed。
204. worker page completed。
205. critical pool warning completed。
206. no casual Pause All。
207. manual reason required。
208. SSE completed。
209. public API completed。
210. no raw enqueue endpoint。
211. internal typed enqueue only。
212. allowed producer modules completed。
213. no AI live-job producer。
214. persistence tables completed。
215. JSONB typed payload completed。
216. indexes completed。
217. queue query plan bounded。
218. shared lease time authority defined。
219. no Instant.now scheduler core。
220. 12G config completed。
221. heartbeat < lease validation。
222. recovery pool zero production warning/fail。
223. Live pool disable governed。
224. research concurrency bounded。
225. WorkerHealth completed。
226. metrics completed。
227. no jobId metric tag。
228. alerts completed。
229. critical backlog semantics completed。
230. recovery-required incident integration completed。
231. runbooks generated。
232. 10F integration completed。
233. 12E drain/restart integration completed。
234. deployment does not erase exchange reality。
235. 12C restore integration completed。
236. post-restore execution jobs recovery required。
237. post-restore research does not auto resume。
238. post-restore maintenance re-evaluates。
239. schedule occurrence not duplicated after restore。
240. research runs via RESEARCH queue。
241. Research Orchestrator cannot create live job。
242. Backtest domain remains result authority。
243. Job status not confused with domain run status。
244. notification retry bounded/idempotent。
245. purge job cannot expand PurgePlan。
246. config convergence job cannot change config。
247. schedule resource abuse validation completed。
248. scheduler tick distinct from schedule frequency。
249. no leader required V1。
250. schedule generation transaction short/no network。
251. domain commit/job completion crash case tested。
252. crash-point tests completed。
253. FixedQspClock schedule tests completed。
254. Redis loss test passes。
255. duplicate enqueue test passes。
256. intentional rerun test passes。
257. unknown type/schema tests pass。
258. Secret/SQL/shell payload tests pass。
259. queue isolation tests pass。
260. SKIP LOCKED concurrent tests pass。
261. fencing tests pass。
262. external lease expiry test passes。
263. retry tests pass。
264. execution timeout no-retry test passes。
265. cancel semantics tests pass。
266. dead letter tests pass。
267. concurrency tests pass。
268. deadline tests pass。
269. schedule/misfire tests pass。
270. trading schedule forbidden tests pass。
271. manual trigger tests pass。
272. actor ceiling tests pass。
273. event duplicate/reconciler tests pass。
274. startup/restart tests pass。
275. graceful shutdown tests pass。
276. backpressure tests pass。
277. incident research isolation tests pass。
278. UI/RBAC tests pass。
279. post-restore tests pass。
280. config safety tests pass。
281. observability tests pass。
282. architecture tests pass。
283. PostgreSQL Testcontainers pass。
284. two-worker integration passes。
285. external ambiguous side-effect simulation passes。
286. queue saturation integration passes。
287. performance/index tests pass。
288. `mvn test` passes。
289. `mvn verify` passes。

---

# 428. Final Constraint

QSP Background Work 必须始终遵循：

```text
typed JobDefinition
→ validated durable enqueue
→ PostgreSQL authoritative queue
→ bounded queue/pool admission
→ claim
→ lease + fencing token
→ typed handler
→ existing domain application API
→ typed result
→ bounded retry OR domain recovery
→ audit / observability
```

Scheduled Work 必须始终遵循：

```text
versioned JobSchedule
→ UTC occurrence calculation
→ explicit MisfirePolicy
→ immutable ScheduledOccurrence
→ durable Job
→ normal worker lifecycle
```

External Live Mutation 必须始终遵循：

```text
durable dispatch job
→ exact ExecutionRequest / CancelRequest
→ QSP-10C domain preflight
→ stable exchange identity
→ one automatic submit attempt
→ authoritative exchange facts
```

如果存在不确定性：

```text
timeout / worker crash / lost response
→ RECOVERY_REQUIRED
→ query / reconciliation
→ never generic retry
```

绝不：

```text
Lease
→ claim Exactly-Once
```

绝不：

```text
Timeout
→ Retry Order
```

绝不：

```text
Worker Crash
→ Resubmit Exchange Order
```

绝不：

```text
Cancel Job
→ Cancel Binance Order
```

绝不：

```text
Missed Schedule
→ Replay Historical BUY
```

绝不：

```text
Cron
→ Generate StrategyDecision
```

绝不：

```text
Research Queue Saturated
→ consume Live critical capacity
```

绝不：

```text
@Scheduled
→ execute long business/network work directly
```

绝不：

```text
@Async / commonPool
→ durable critical work
```

绝不：

```text
Job Retry
→ bypass domain idempotency
```

绝不：

```text
Human requested job
→ SYSTEM inherits Human permissions
```

绝不：

```text
AI
→ requeue ExecutionRequest submit
```

绝不：

```text
Redis
→ durable job source of truth
```

必须始终成立：

```text
JobDefinition
= typed executable background-work contract

BackgroundJob
= durable logical work item

JobAttempt
= one physical handler invocation

JobLease
= temporary worker ownership, not exactly-once guarantee

FencingToken
= stale-worker completion protection

IdempotencyKey
= logical duplicate-work protection

JobRetryPolicy
= bounded transport/execution retry rules

RECOVERY_REQUIRED
= stop generic retry and invoke domain recovery

JobScheduleVersion
= immutable time-trigger definition

MisfirePolicy
= explicit missed-occurrence behavior

WorkerPool
= bounded resource-isolation boundary

DurableWorkReconciler
= recovery for missing durable work, not business mutation

PostgreSQL
= durable scheduling/job authority

Trading / Risk / Live / Strategy domains
= remain the business authority
```

只有当 QSP 能明确回答：

```text
这个 Job 是谁产生的？
它的 JobDefinition 是什么？
它属于哪个 Queue？
为什么这个 Queue 不会被 Research 挤占？
它的 idempotencyKey 是什么？
同一个 Job 被调用两次会不会产生两次经济副作用？
当前哪个 Worker 拥有 Lease？
FencingToken 是多少？
Lease 过期后为什么不能假设旧 Worker 已经死了？
这个 Timeout 是否允许 Retry？
为什么 ExecutionRequest submit 永远不能由 generic scheduler retry？
Job crash后 Order 是否可能已经发给 Exchange？
为什么这种情况进入 RECOVERY_REQUIRED？
这个 Schedule 错过了三次以后是 SKIP、FIRE_ONCE、CATCH_UP 还是 DOMAIN_RECONCILE？
为什么历史 Kline/BUY 不会因为 scheduler catch-up重新交易？
Dead Letter能否手动 rerun？
为什么 External Mutation Job没有 Retry按钮？
Research backlog达到上限时系统如何保护 Live/Recovery？
应用重启后 RUNNING jobs如何恢复？
DR Restore之后为什么不能直接继续旧 execution jobs？
```

QSP 才具备真实生产量化平台所需要的可靠后台任务、可恢复调度和资源隔离基础，而不是“多加几个 `@Scheduled` / `@Async`”。
