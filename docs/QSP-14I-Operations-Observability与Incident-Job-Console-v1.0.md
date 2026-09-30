# QSP-14I Operations Observability 与 Incident / Job Console v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Operations Observability / Alerts / Incidents / Background Jobs / Worker Pools / Capacity / Runbook Navigation  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/operations/observability`
> - `/operations/alerts`
> - `/operations/incidents`
> - `/operations/incidents/:incidentId`
> - `/operations/jobs`
> - `/operations/jobs/:jobId`
> - `/operations/workers`
> - `/operations/capacity`
> - `/operations/runbooks`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12O-Data-Integrity-Reconciliation与Repair-Governance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`
> - `QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`

---

# 1. Objective

Operations Console 是 QSP 的运行态运营中心。

它必须同时回答：

```text
系统现在是否可观测？
哪些SLI/SLO正在偏离？
哪些Alert正在FIRING？
哪些Incident正在OPEN / MITIGATING？
某个Alert是否只是恢复了，还是Incident真的已经解决？
当前是否存在ENTRY_BLOCK / EXECUTION_HALT？
哪个Incident与这个Restriction有关？
哪些Background Job正在QUEUED / RUNNING / RECOVERY_REQUIRED？
某个Job是否卡住？
Worker Pool是否被Research任务占满？
Live-critical queue是否在等待？
有没有Dead Letter？
Lease是否过期？
是否存在stale worker completion风险？
数据库容量是否进入WARNING / HIGH / CRITICAL？
Redis是否只是降级，还是已经影响业务正确性？
哪个runbook适用于当前问题？
发生故障以后，到底是Alert恢复、Incident解决、Restriction释放，还是Live重新启用？
```

如果 UI 把这些混成一个：

```text
System Status: Green / Red
```

则会掩盖最重要的生产运营语义。

因此 14I 正式建立：

```text
Metrics / Logs / Traces / Health
→ SLI
→ SLO
→ Alert
→ Incident
→ Restriction / Mitigation
→ Recovery Evidence
→ Incident Resolution
→ Separate Restriction Release
→ Separate Re-arm / Live Enable
```

以及：

```text
Trigger / Schedule / Domain Event
→ Background Job
→ Attempt
→ Lease / Fencing
→ Worker
→ Completion / Retry / Recovery Required
→ Dead Letter / Incident
```

核心原则：

> **Operations Console 是“观察、解释、受治理地响应”的工作台，不是一个可以任意修改业务状态的超级管理员终端。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Metric
≠ SLI

SLI
≠ SLO

SLO Breach
≠ Incident

Alert
≠ Incident

Alert FIRING
≠ Restriction

Alert RECOVERED
≠ Incident RESOLVED

Incident RESOLVED
≠ Restriction CLEARED

Restriction CLEARED
≠ Guard ARMED

Guard ARMED
≠ Live ENABLED

Health Endpoint
≠ Live Readiness

Application Readiness
≠ Live Readiness

Observability Data
≠ Safety Authority

Prometheus Scrape
≠ Direct Safety Detector

Silence
≠ Alert Resolution

Acknowledge
≠ Incident Resolution

Incident
≠ Root Cause

Suspected Cause
≠ Confirmed Cause

Postmortem
≠ Incident Timeline

Job
≠ Attempt

Job Trigger
≠ Job Execution

Job Schedule
≠ Job

Lease
≠ Exactly-Once

Lease Expired
≠ Old Worker Definitely Stopped

Fencing Token
≠ Business Idempotency

Job Retry
≠ Replay

Job Retry
≠ Recovery

Generic Retry
≠ Order Retry

Dead Letter
≠ Deleted Job

CANCEL_REQUESTED
≠ CANCELLED

Job CANCELLED
≠ External Side Effect Cancelled

Timeout
≠ Safe Retry

Queue Delay
≠ Job Failure

Worker Busy
≠ Worker Broken

Worker Offline
≠ Job Lost

Research Queue
≠ Live-Critical Queue

Capacity Pressure
≠ Forced Liquidation

Database CRITICAL
≠ Automatically Disable Live Directly

Redis Down
≠ PostgreSQL Down

Redis Cache Loss
≠ Source-of-Truth Loss

Runbook
≠ Automated Repair

Operator Click
≠ Business Authority
```

---

# 3. Core Invariants

必须永久成立：

```text
frontend
must not compute authoritative SLI/SLO status

frontend
must not decide Alert firing state

frontend
must not decide Incident severity

frontend
must not close Incident because an Alert recovered

frontend
must not clear OperationalRestriction

frontend
must not enable Live

frontend
must not arm Guard

frontend
must not activate RiskPolicy

frontend
must not perform arbitrary database maintenance

frontend
must not execute arbitrary shell

frontend
must not execute arbitrary SQL

frontend
must not mutate job state directly

frontend
must not force a job to SUCCEEDED

frontend
must not delete a Dead Letter to hide failure

frontend
must not blindly retry external-side-effect jobs

frontend
must not recreate UNKNOWN order submission via generic Job retry

frontend
must not treat expired lease as proof old worker stopped

frontend
must not infer exactly-once execution

frontend
must not fabricate retry eligibility

frontend
must not treat Research queue saturation as Live queue failure

frontend
must preserve queue class

frontend
must preserve job definition identity

frontend
must preserve attempt identity

frontend
must preserve fencing token evidence where exposed

frontend
must preserve cause / correlation / incident refs

frontend
must expose stale / unknown operational data explicitly

backend
must provide typed capabilities for every mutation

backend
must revalidate state on every mutation

automatic safety
may only tighten restrictions

operations console
must never become a bypass around 10D / 10E / 12E / 12P governance

page load
must be read-only

refresh
must be read-only

all timeline events
must come from persisted/domain/audit evidence

all production-sensitive actions
must be audited with ActorContext

all metrics/logs/traces shown
must be secret-safe
```

---

# 4. Scope

本规格定义：

```text
Observability Overview
Health / Readiness Projection
SLI / SLO Projection
Alert List / Detail
Alert Acknowledge Boundary
Alert Silence Boundary
Incident List / Detail
Incident Timeline
Incident Acknowledge / Mitigation / Resolution Boundary
Postmortem Links
Background Job List / Detail
Job Attempt History
Lease / Fencing Visibility
Retry / Recovery / Cancellation Capability
Dead Letter UX
Worker Pool View
Queue Pressure
Scheduler / Misfire Visibility
Capacity View
Database / Redis Capacity Signals
Runbook Catalog
Cross-Links to Trading / Risk / Reconciliation / Live / Release / DR
Permissions
REST / SSE
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
generic infrastructure admin shell
arbitrary SQL console
database query editor
Kubernetes dashboard
Prometheus replacement
Grafana replacement
full log search platform
full trace explorer
SIEM replacement
PagerDuty replacement
generic workflow orchestrator UI
generic cron editor
blind job retry-all
dead-letter delete-all
one-click fix-all
automatic incident resolution
automatic restriction release
automatic Live re-enable
automatic database maintenance
```

---

# 6. Primary Routes

```text
/operations/observability
/operations/alerts
/operations/incidents
/operations/incidents/:incidentId
/operations/jobs
/operations/jobs/:jobId
/operations/workers
/operations/capacity
/operations/runbooks
```

Route names：

```text
operations.observability
operations.alerts
operations.incidents
operations.incidentDetail
operations.jobs
operations.jobDetail
operations.workers
operations.capacity
operations.runbooks
```

---

# 7. Permissions

按 canonical catalog 复用：

```text
OBSERVABILITY_READ
ALERT_READ
ALERT_ACKNOWLEDGE
ALERT_SILENCE
INCIDENT_READ
INCIDENT_ACKNOWLEDGE
INCIDENT_UPDATE
INCIDENT_RESOLVE
JOB_READ
JOB_CANCEL
JOB_REQUEUE
JOB_DEAD_LETTER_MANAGE
WORKER_READ
CAPACITY_READ
RUNBOOK_READ
```

实际名称以 12A / 12D / 12H 已定义权限为准。

---

# 8. No Generic Operations Superuser

禁止新增：

```text
OPERATIONS_ALL
FORCE_ANYTHING
SUPER_ADMIN_OPERATION
```

作为绕过细粒度权限的入口。

---

# 9. `/operations/observability`

职责：

```text
current operational evidence overview
```

---

# 10. Observability Overview Sections

至少：

```text
Application Health
Live Readiness Summary
SLI / SLO Summary
Active Alerts
Active Incidents
Operational Restriction Summary
Job Queue Health
Worker Pool Health
Database Capacity
Redis Health
Recent Operational Changes
Runbook Shortcuts
```

---

# 11. Health Model

必须分开：

```text
Liveness
Application Readiness
Live Readiness
```

---

# 12. Liveness

仅表示：

```text
process is alive enough to answer
```

---

# 13. Application Readiness

表示：

```text
application can serve normal application requests
```

---

# 14. Live Readiness

来自 10B / 10F / 12P：

```text
production trading readiness
```

---

# 15. No Green Health Shortcut

禁止：

```text
Actuator health = UP
→ UI displays Live Ready
```

---

# 16. Observability Source Model

```text
OperationalEvidenceView
├── evidenceType
├── state
├── asOf
├── freshness
├── source
├── sourceRevision
├── reasonCodes
├── blocking
└── evidenceRef
```

---

# 17. State

至少：

```text
HEALTHY
DEGRADED
UNHEALTHY
UNKNOWN
STALE
```

按正式 source state适配。

---

# 18. UNKNOWN / STALE

不得渲染为绿色正常。

---

# 19. SLI Projection

至少支持：

```text
market freshness
strategy latency
strategy backlog
UNKNOWN order count
UNKNOWN order age
private stream state
reconciliation freshness
risk freshness
database availability
database pool saturation
API availability
backup/DR state
research backlog
```

以 12D 正式 SLI catalog 为准。

---

# 20. SLI View

```text
SliView
├── sliCode
├── name
├── currentValue
├── unit
├── state
├── asOf
├── window
├── source
└── reasonCodes
```

---

# 21. SLO View

```text
SloView
├── sloCode
├── sliCode
├── policyVersion
├── objective
├── window
├── currentState
├── errorBudgetState nullable
├── asOf
└── reasonCodes
```

---

# 22. SLO Is Reliability, Not Profitability

禁止把：

```text
PnL
Win Rate
Profit Factor
```

作为 reliability SLO。

---

# 23. Error Budget

必须标：

```text
Reliability Error Budget
```

避免与：

```text
Capital / Risk budget
```

混淆。

---

# 24. No Frontend SLO Calculation

所有 state由 backend authoritative evaluator提供。

---

# 25. Observability Data Freshness

每 panel显示：

```text
asOf
fresh/stale
```

---

# 26. Prometheus / Metrics Backend

如使用外部 metrics backend：

Web层只通过：

```text
typed observability adapter
```

不能让浏览器直接访问生产 metrics credentials。

---

# 27. Logs / Traces

V1建议：

```text
summary + deep-link
```

而不是内建完整 log/trace平台。

---

# 28. Trace Metadata

可显示：

```text
traceId
spanId
correlationId
```

但不得高基数写入业务 metrics labels。

---

# 29. `/operations/alerts`

职责：

```text
active/recent alert operations
```

---

# 30. Alert State

正式：

```text
INACTIVE
PENDING
FIRING
ACKNOWLEDGED
RECOVERED
SILENCED
```

---

# 31. Alert ≠ Incident

列表必须单独显示：

```text
incidentRef nullable
```

---

# 32. Alert List Columns

至少：

```text
Alert ID
Alert Rule
Severity
State
Started At
Last Evaluated At
Recovered At nullable
Acknowledged By nullable
Incident Ref nullable
Silence State
Source
```

---

# 33. Alert Detail

可以：

```text
drawer
```

或未来独立 route。

至少显示：

```text
Rule
SLI/SLO Ref
State
Severity
Evidence
Threshold/Policy Ref
Timeline
Incident Relation
Silence
Acknowledgement
Runbook
```

---

# 34. Alert Severity

backend authority。

---

# 35. Alert Acknowledge

如果 formal 12D支持：

```text
ACKNOWLEDGED
```

表示：

```text
Human has seen / owns response
```

不表示：

```text
problem fixed
```

---

# 36. Alert Silence

表示：

```text
notification suppression
```

不是：

```text
alert resolution
```

---

# 37. Silence Expiry

必须显示：

```text
expiresAt
```

---

# 38. Critical Silence

Human-only。

---

# 39. Silence Confirmation

至少：

```text
Alert
Severity
Reason
Start
Expiry
Affected notification scope
```

---

# 40. No Permanent Silent Default

V1所有 silence：

```text
time-bounded
```

除非正式政策明确允许。

---

# 41. Alert RECOVERED

UI必须保留：

```text
RECOVERED
```

与 Incident状态分开。

---

# 42. Auto-Create Incident

若 backend rule触发：

只显示：

```text
incidentRef
```

Frontend不自行创建/判断。

---

# 43. `/operations/incidents`

职责：

```text
production incident operations
```

---

# 44. Incident Types

至少支持：

```text
MARKET_DATA
EXCHANGE
ORDER
RECONCILIATION
PORTFOLIO
RISK
DATABASE
SECURITY
CREDENTIAL
BACKUP
RESEARCH
CAPACITY
DEPLOYMENT
```

以 12D正式 catalog 为准。

---

# 45. Severity

```text
SEV1
SEV2
SEV3
SEV4
```

---

# 46. Incident State

正式：

```text
OPEN
ACKNOWLEDGED
MITIGATING
RECOVERY_IN_PROGRESS
RESOLVED
CLOSED
```

---

# 47. Incident List Columns

至少：

```text
Incident ID
Type
Severity
Status
Title
Opened At
Owner nullable
Active Restriction nullable
Primary Runbook nullable
Last Activity
Resolved At nullable
```

---

# 48. No Root-Cause Guess In List

可以显示：

```text
causeStatus
```

但不直接写未经确认的 root cause。

---

# 49. Cause Classification

```text
CONFIRMED
SUSPECTED
UNKNOWN
```

---

# 50. Incident Detail

Route：

```text
/operations/incidents/:incidentId
```

Sections：

```text
Identity
Current Status
Severity
Affected Components
Operational Restriction
Active Alerts
Evidence
Cause
Mitigation
Recovery
Timeline
Related Orders / Positions
Reconciliation
Database / Capacity
Deployment / Release
Runbooks
Postmortem
Audit
```

---

# 51. Incident Timeline

Append-only projection：

```text
opened
acknowledged
alert linked
restriction applied
mitigation started
job started
cause updated
evidence recovered
incident resolved
restriction released
closed
postmortem linked
```

只有真实 backend evidence。

---

# 52. No Fabricated Incident Timeline

Frontend不得根据当前状态差异补造事件。

---

# 53. Incident Acknowledge

表示：

```text
Human ownership / awareness
```

不改变：

```text
restriction
Live
RiskPolicy
```

---

# 54. Incident Mitigation

V1 Incident page可记录：

```text
mitigation note / action refs
```

但真正业务动作跳对应治理 surface：

```text
Live Safety
Reconciliation
Order Recovery
Database Runbook
Release
DR
```

---

# 55. No Generic “Fix Incident” Button

---

# 56. Incident Resolve

Production-sensitive Incident：

```text
Human-only
```

---

# 57. Resolve Preconditions

backend capability至少考虑：

```text
current evidence
active causes
restriction state
required notes
required postmortem state for relevant policy
```

---

# 58. Incident Resolve ≠ Restriction Release

Resolve confirmation必须明确：

```text
Resolving this Incident does not clear OperationalRestriction or enable Live.
```

---

# 59. Incident Close

可作为：

```text
administrative final closure
```

与 RESOLVED分开。

---

# 60. Postmortem

SEV1 / SEV2默认要求。

UI显示：

```text
required?
state
owner
documentRef
dueAt
```

---

# 61. AI Postmortem Draft

AI可：

```text
draft summary
```

必须标：

```text
AI Draft
```

Human负责最终确认。

---

# 62. `/operations/jobs`

职责：

```text
durable BackgroundJob operational view
```

---

# 63. Job Model

```text
BackgroundJobView
├── jobId
├── jobType
├── queueClass
├── state
├── definitionVersion
├── payloadSchemaVersion
├── idempotencyKeyHash
├── sideEffectClass
├── createdAt
├── availableAt
├── claimedAt nullable
├── startedAt nullable
├── completedAt nullable
├── currentAttempt
├── maxAttempts
├── recoveryRequired
├── correlationId nullable
├── subjectRefs
└── revision
```

---

# 64. Queue Classes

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

# 65. Job State

正式：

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

# 66. Job List Columns

至少：

```text
Job ID
Job Type
Queue
State
Side Effect Class
Created At
Available At
Age
Current Attempt
Lease/Worker
Recovery Required
Subject
Correlation
```

---

# 67. Default Operational Filters

建议：

```text
RECOVERY_REQUIRED
DEAD_LETTER
FAILED
RUNNING
QUEUED
```

---

# 68. Queue Filter

必须一等公民。

---

# 69. LIVE_CRITICAL

始终明显标识。

---

# 70. RESEARCH

不得与 LIVE_CRITICAL混色/混组到看不清。

---

# 71. Job Detail

Route：

```text
/operations/jobs/:jobId
```

Sections：

```text
Identity
Definition
Payload Summary
Queue
Current State
Attempts
Lease / Fencing
Retry Policy
Cancellation
Recovery Requirement
Side Effect Boundary
Subject Relations
Timeline
Incident Relations
Audit
```

---

# 72. Payload Summary

只显示：

```text
safe typed summary
```

不显示：

```text
SecretMaterial
raw credentials
arbitrary unredacted payload
```

---

# 73. Attempt Model

```text
JobAttemptView
├── attemptNo
├── state
├── workerId
├── startedAt
├── completedAt nullable
├── leaseId
├── fencingToken
├── failureCode nullable
├── retryDecision nullable
└── duration
```

---

# 74. Attempt ≠ Job

一个 Job可以：

```text
multiple attempts
```

但业务 logical identity不变。

---

# 75. Lease View

至少：

```text
leaseId
workerId
fencingToken
acquiredAt
expiresAt
lastHeartbeatAt
state
```

---

# 76. Lease Expired

UI必须写：

```text
Lease expired; previous worker completion must be fenced/revalidated.
```

不能写：

```text
Worker definitely stopped
```

---

# 77. Fencing Token

可显示：

```text
monotonic token
```

用于解释 stale completion protection。

---

# 78. Exactly-Once

UI禁止出现：

```text
Exactly Once
```

除非明确描述：

```text
logical idempotency / fenced execution
```

---

# 79. Retry Policy

显示：

```text
NEVER
BOUNDED_FIXED
BOUNDED_EXPONENTIAL
DOMAIN_CONTROLLED
```

---

# 80. External Side-Effect Jobs

例如：

```text
EXECUTION_REQUEST_SUBMIT
ORDER_CANCEL_DISPATCH
```

generic retry必须：

```text
NEVER
```

---

# 81. Order Submit Job

UI必须明确：

```text
Do not generic-requeue ambiguous external side effects.
```

---

# 82. RECOVERY_REQUIRED

是：

```text
domain recovery path
```

不是：

```text
Retry button
```

---

# 83. Job Capabilities

建议：

```text
JobCapabilities
├── canRequestCancel
├── canRequestRequeue
├── canAcknowledgeDeadLetter
├── canOpenRecovery
├── blockers
├── revision
└── capabilityHash
```

---

# 84. Backend Authority

Frontend不维护硬编码：

```text
which job types can retry
```

---

# 85. Requeue

只对：

```text
safe/idempotent job types
```

且 backend capability允许。

---

# 86. Requeue Semantics

优先：

```text
new attempt on same logical Job
```

或 formal model定义的新 Job lineage。

不能：

```text
clone arbitrary job payload
```

---

# 87. No Requeue For UNKNOWN Order Submit

必须：

```text
open Order Recovery
```

---

# 88. Job Cancel

如果支持：

```text
Request Cancellation
```

---

# 89. CANCEL_REQUESTED

必须保留。

---

# 90. Job CANCELLED

不代表：

```text
external side effect rolled back
```

---

# 91. Dead Letter

`DEAD_LETTER`表示：

```text
automatic processing exhausted / halted
```

---

# 92. Dead Letter Is Evidence

不能：

```text
delete to make queue clean
```

---

# 93. Dead Letter Acknowledge

若 formal capability支持：

只表示：

```text
operator reviewed
```

不改变历史 failure。

---

# 94. No “Delete Dead Letter”

V1禁止。

---

# 95. Recovery Relation

Dead Letter可以关联：

```text
Incident
Runbook
Recovery workflow
```

---

# 96. DurableWorkReconciler

Operations页可显示：

```text
last reconciliation
missing-work findings
enqueued missing work count
```

但不允许 generic manual mutation。

---

# 97. Scheduler

如 Job由 Schedule产生：

显示：

```text
scheduleRef
scheduledOccurrence
misfirePolicy
```

---

# 98. Misfire Policies

```text
SKIP
FIRE_ONCE_NOW
CATCH_UP_BOUNDED
DOMAIN_RECONCILE
```

---

# 99. Trading Schedules

不得：

```text
catch up missed trading actions
```

---

# 100. Strategy Evaluation

继续由：

```text
KlineClosedEvent
```

不是 cron。

---

# 101. `/operations/workers`

职责：

```text
worker pool / executor health
```

---

# 102. Worker Pool View

至少：

```text
Queue Class
Configured Concurrency
Active Workers
Busy Workers
Idle Workers
Queue Depth
Oldest Queue Age
Running Jobs
Recovery Required
Last Heartbeat
State
```

---

# 103. Pool State

至少：

```text
HEALTHY
SATURATED
DEGRADED
UNAVAILABLE
UNKNOWN
```

backend authority。

---

# 104. No Frontend Saturation Threshold Guess

---

# 105. Queue Isolation

必须一眼看出：

```text
LIVE_CRITICAL
RECOVERY
OPERATIONAL
RESEARCH
MAINTENANCE
```

是否互相隔离。

---

# 106. Research Saturation

不得显示为：

```text
Live worker saturated
```

---

# 107. LIVE_CRITICAL Queue Age

显著。

---

# 108. Recovery Queue Age

显著。

---

# 109. Worker Instance

可显示：

```text
workerInstanceId
startedAt
lastHeartbeat
claimedJobs
state
```

不显示 host secret。

---

# 110. Worker Restart

V1不提供：

```text
restart process
kill thread
```

按钮。

---

# 111. Graceful Drain

如果 formal deployment/worker capability有：

可显示状态。

不在 14I创建 generic action。

---

# 112. `/operations/capacity`

职责：

```text
capacity evidence / pressure view
```

---

# 113. Capacity Sections

至少：

```text
PostgreSQL
Redis
Job Queues
Research Admission
Storage
WAL
Connection Pool
Largest Tables
Growth
Forecast
Retention / Archive Backlog
Backup Size
```

---

# 114. Database Capacity Model

复用 12J：

```text
DatabaseCapacitySnapshot
CapacityPressureLevel
DatabaseCapacityPolicy
```

---

# 115. Pressure Levels

```text
NORMAL
WARNING
HIGH
CRITICAL
UNKNOWN
```

---

# 116. No Hardcoded 80/90/95

UI显示 backend policy阈值。

---

# 117. Forecast

必须显示：

```text
estimate
method
confidence
asOf
```

---

# 118. Forecast Confidence

```text
SUFFICIENT
LOW_SAMPLE
VOLATILE
INDETERMINATE
```

---

# 119. Forecast ≠ Guarantee

---

# 120. Capacity Response

UI可显示当前：

```text
Research throttled?
Maintenance blocked?
Entry Block requested?
Incident open?
```

但不自己触发。

---

# 121. CRITICAL Capacity

不得自动显示：

```text
Liquidate
```

---

# 122. Database Maintenance

V1只显示：

```text
runbook / change required
```

不提供：

```text
VACUUM FULL
REINDEX
ALTER SYSTEM
DROP INDEX
```

按钮。

---

# 123. Redis Capacity

显示：

```text
memory
eviction state
connections
keyspace
rebuild status
```

---

# 124. Redis Loss

必须说明：

```text
Redis is rebuildable and not authoritative.
```

---

# 125. Cache Stampede

如 detector发现：

显示：

```text
cache rebuild pressure
```

---

# 126. `/operations/runbooks`

职责：

```text
typed runbook catalog and contextual navigation
```

---

# 127. Runbook Catalog

至少包含：

```text
OBSERVABILITY-ALERT-RESPONSE.md
INCIDENT-RESPONSE.md
LIVE-EXECUTION-INCIDENT.md
MARKET-DATA-INCIDENT.md
ACCOUNT-RECONCILIATION-INCIDENT.md
UNKNOWN-ORDER-INCIDENT.md
DATABASE-CAPACITY-INCIDENT.md
BACKGROUND-JOB-OPERATIONS.md
JOB-DEAD-LETTER.md
WORKER-POOL-STALLED.md
SCHEDULER-MISFIRE.md
LIVE-EXECUTION-JOB-RECOVERY.md
DATABASE-PERFORMANCE.md
DATABASE-CAPACITY-PRESSURE.md
DATABASE-LOCK-DEADLOCK.md
QUERY-PLAN-REGRESSION.md
POSTGRES-MAINTENANCE.md
REDIS-CAPACITY-AND-RECOVERY.md
```

---

# 128. Runbook View

```text
RunbookView
├── runbookCode
├── title
├── category
├── version
├── relatedAlertTypes
├── relatedIncidentTypes
├── relatedJobTypes
├── relatedRestrictionCauses
├── documentRef
└── lastReviewedAt
```

---

# 129. Runbook ≠ Automation

点击 runbook：

```text
open instructions
```

不会：

```text
execute commands
```

---

# 130. Contextual Runbook Links

Alert / Incident / Job / Capacity：

都应提供：

```text
recommended runbook links
```

由 backend mapping或静态 catalog提供。

---

# 131. No Arbitrary Shell Embedded In UI

即使 runbook有命令示例，

V1只：

```text
display/copy text
```

不执行。

---

# 132. Cross-Links

Operations Console必须和既有工作台互链。

---

# 133. Incident → Live Safety

如果 active restriction：

```text
/operations/live
```

---

# 134. Incident → Reconciliation

如果 mismatch：

```text
/trading/reconciliation
```

---

# 135. Incident → Trading

如果 Order/Position：

```text
/trading/orders/:id
/trading/positions/:id
```

---

# 136. Incident → Release

部署相关：

```text
/release/...
```

按后续/现有路由。

---

# 137. Incident → DR

备份/恢复相关：

进入对应运维页面或 runbook。

---

# 138. Job → Subject

Job detail必须可 deep-link：

```text
Order
Position
Backtest
Experiment
Reconciliation Run
Archive Run
Purge Run
```

按 subject refs。

---

# 139. Alert → Incident

存在：

```text
incidentRef
```

则可跳。

---

# 140. Capacity → Incident

CRITICAL且 Incident存在：

可跳。

---

# 141. No Cross-Link Side Effect

所有 deep-link：

```text
read-only navigation
```

---

# 142. API — Observability

建议：

```http
GET /api/v1/operations/observability
GET /api/v1/operations/observability/slis
GET /api/v1/operations/observability/slos
```

---

# 143. API — Alerts

```http
GET  /api/v1/operations/alerts
GET  /api/v1/operations/alerts/{alertId}
POST /api/v1/operations/alerts/{alertId}/acknowledgements
POST /api/v1/operations/alerts/{alertId}/silences
```

仅 formal capability存在时。

---

# 144. API — Incidents

```http
GET  /api/v1/operations/incidents
GET  /api/v1/operations/incidents/{incidentId}
GET  /api/v1/operations/incidents/{incidentId}/timeline
POST /api/v1/operations/incidents/{incidentId}/acknowledgements
POST /api/v1/operations/incidents/{incidentId}/resolution-requests
```

如正式 model支持 mitigation notes，可另用 typed endpoint。

---

# 145. API — Jobs

```http
GET  /api/v1/operations/jobs
GET  /api/v1/operations/jobs/{jobId}
GET  /api/v1/operations/jobs/{jobId}/attempts
GET  /api/v1/operations/jobs/{jobId}/timeline
POST /api/v1/operations/jobs/{jobId}/cancellation-requests
POST /api/v1/operations/jobs/{jobId}/requeue-requests
```

只有 backend capability允许才使用 requeue。

---

# 146. No Generic Job State PATCH

禁止：

```http
PATCH /api/v1/operations/jobs/{id}
{
  "state": "SUCCEEDED"
}
```

---

# 147. API — Workers

```http
GET /api/v1/operations/workers
GET /api/v1/operations/workers/pools
```

---

# 148. API — Capacity

```http
GET /api/v1/operations/capacity
GET /api/v1/operations/capacity/database
GET /api/v1/operations/capacity/redis
GET /api/v1/operations/capacity/jobs
```

---

# 149. API — Runbooks

```http
GET /api/v1/operations/runbooks
GET /api/v1/operations/runbooks/{runbookCode}
```

---

# 150. All GET Are Read-Only

不得：

```text
trigger health probe side effects
run reconciliation
retry jobs
resolve incidents
execute runbook
```

---

# 151. Mutation Idempotency

Acknowledge / Silence / Incident resolve / Job cancel/requeue：

```text
Idempotency-Key
```

---

# 152. Expected Revision

状态类 mutation必须：

```text
expectedRevision
```

---

# 153. Unknown Mutation Outcome

HTTP timeout：

```text
query authoritative state
```

不得盲目发新命令。

---

# 154. Capability DTOs

建议：

```text
AlertCapabilities
IncidentCapabilities
JobCapabilities
```

---

# 155. AlertCapabilities

```text
canAcknowledge
canSilence
blockers
revision
```

---

# 156. IncidentCapabilities

```text
canAcknowledge
canAddMitigationNote
canRequestResolution
canClose
blockers
revision
capabilityHash
```

---

# 157. JobCapabilities

```text
canRequestCancel
canRequestRequeue
canOpenRecovery
canAcknowledgeDeadLetter
blockers
revision
capabilityHash
```

---

# 158. Backend Authority

Frontend不以 enum硬编码 mutation eligibility作为最终权威。

---

# 159. SSE

可能事件：

```text
OperationalHealthChanged
SliChanged
SloChanged
AlertChanged
IncidentChanged
IncidentTimelineAppended
BackgroundJobChanged
JobAttemptChanged
WorkerPoolChanged
CapacityChanged
OperationalRestrictionChanged
```

复用正式事件。

---

# 160. SSE Handling

默认：

```text
invalidate + REST refetch
```

---

# 161. Incident Timeline

可 append：

仅当 event带：

```text
stable eventId
revision/sequence
full safe item
```

否则 refetch。

---

# 162. Duplicate SSE

不得：

```text
duplicate timeline row
duplicate alert
duplicate attempt
```

---

# 163. Out-of-Order

不得回退：

```text
Incident status
Job state
Alert state
```

---

# 164. RESYNC_REQUIRED

REST重新加载。

---

# 165. SSE Disconnected

Operations header显示：

```text
Realtime operations updates unavailable
```

---

# 166. Offline

所有 mutations禁用。

允许：

```text
stale cached read
```

且必须标 STALE。

---

# 167. No Local Emergency Job Retry

---

# 168. Frontend Structure

建议：

```text
unm/src/pages/operations/
├── ObservabilityPage.vue
├── AlertsPage.vue
├── IncidentsPage.vue
├── IncidentDetailPage.vue
├── JobsPage.vue
├── JobDetailPage.vue
├── WorkersPage.vue
├── CapacityPage.vue
├── RunbooksPage.vue
├── components/
│   ├── OperationalHealthSummary.vue
│   ├── SliTable.vue
│   ├── SloTable.vue
│   ├── AlertStateBadge.vue
│   ├── AlertTable.vue
│   ├── AlertDetailDrawer.vue
│   ├── AlertSilenceDialog.vue
│   ├── IncidentStateBadge.vue
│   ├── IncidentSeverityBadge.vue
│   ├── IncidentTimeline.vue
│   ├── IncidentCausePanel.vue
│   ├── IncidentRelations.vue
│   ├── JobStateBadge.vue
│   ├── JobQueueBadge.vue
│   ├── JobAttemptTable.vue
│   ├── JobLeasePanel.vue
│   ├── JobRecoveryPanel.vue
│   ├── WorkerPoolTable.vue
│   ├── QueuePressurePanel.vue
│   ├── DatabaseCapacityPanel.vue
│   ├── RedisCapacityPanel.vue
│   ├── CapacityForecastPanel.vue
│   ├── RunbookCatalog.vue
│   └── RunbookLinks.vue
├── operations.api.ts
├── operations.types.ts
├── operations.adapters.ts
├── operations.events.ts
└── operations.spec.ts
```

---

# 169. Reuse Shared Components

```text
QspStatusBadge
QspEntityLink
QspUtcTime
QspCopyId
QspStaleBanner
QspUnknownBanner
QspDangerAction
QspRestrictiveAction
```

---

# 170. Alert Badge

独立：

```text
QspAlertStateBadge
```

---

# 171. Incident Badge

独立：

```text
QspIncidentStateBadge
QspIncidentSeverityBadge
```

---

# 172. Job Badge

独立：

```text
QspJobStateBadge
QspQueueClassBadge
```

---

# 173. Visual Semantics

必须避免：

```text
RECOVERED = green everything is done
```

Alert recovered应：

```text
Recovered
```

Incident可能仍：

```text
OPEN / MITIGATING
```

---

# 174. Filters — Alerts

至少：

```text
state
severity
rule
incident linked?
time range
```

---

# 175. Filters — Incidents

至少：

```text
status
severity
type
restriction active?
owner
time range
```

---

# 176. Filters — Jobs

至少：

```text
state
job type
queue class
side effect class
recovery required
subject type
time range
```

---

# 177. Quick Filters — Jobs

建议：

```text
Recovery Required
Dead Letter
Failed
Live Critical
Recovery Queue
Research
Long Running
```

---

# 178. Server-Side Filters

全部：

```text
backend
```

---

# 179. Pagination

历史 Alerts / Incidents / Jobs：

```text
cursor-based
```

---

# 180. No Giant COUNT Requirement

---

# 181. Sort

server allowlist。

---

# 182. Jobs Default Sort

Operational：

```text
severity/urgency projection + createdAt
```

但若 backend没有 urgency字段：

用：

```text
state grouping + createdAt DESC
```

不要前端自创业务优先级。

---

# 183. Incident Default Sort

```text
OPEN first
severity
last activity
```

最好由 backend projection。

---

# 184. Observability Read Models

必须 bounded。

---

# 185. No Raw PromQL In Browser

---

# 186. No Raw SQL In Capacity Page

---

# 187. Logs Safety

如果显示 log excerpt：

必须：

```text
redacted
bounded
structured
```

---

# 188. No Secret In Logs

遵 12B。

---

# 189. Trace Safety

同样。

---

# 190. Worker IDs

允许显示 opaque identifier。

---

# 191. Hostnames

如果属于安全敏感拓扑：

仅按权限显示 safe alias。

---

# 192. Performance

Operations页属于高频运营页面。

必须：

```text
bounded current-state queries
lazy historical tabs
cursor pagination
SSE invalidation
no N+1
```

---

# 193. Query Operation IDs

12J建议：

```text
operations.observability.current
operations.observability.slis
operations.observability.slos
operations.alerts.list
operations.alerts.detail
operations.incidents.list
operations.incidents.detail
operations.incidents.timeline
operations.jobs.list
operations.jobs.detail
operations.jobs.attempts
operations.jobs.timeline
operations.workers.pools
operations.capacity.current
operations.runbooks.list
```

---

# 194. Workload Classes

Current operational state：

```text
OPERATIONAL
```

Live-critical safety current views：

```text
LIVE_CRITICAL
```

仅在 12J正式 catalog允许时。

历史重查询：

```text
OPERATIONAL
```

不得抢占 LIVE_CRITICAL。

---

# 195. PostgreSQL Index Expectations

至少覆盖：

```text
alert(state,severity,startedAt)
incident(status,severity,lastActivityAt)
incident(type,status)
background_job(state,queueClass,availableAt)
background_job(jobType,state)
background_job(recoveryRequired,state)
job_attempt(jobId,attemptNo)
job_lease(jobId,state)
worker_pool(queueClass)
```

以正式 schema 为准。

---

# 196. Redis

仅 cache / hint。

---

# 197. Job Authority

必须来自：

```text
PostgreSQL
```

---

# 198. Incident Authority

PostgreSQL。

---

# 199. Alert Governance Authority

持久化/正式 backend state。

---

# 200. Redis Loss

Operations Console可降级，

但：

```text
must remain correct
```

---

# 201. Accessibility

必须：

```text
Alert state not color-only
Incident severity not color-only
Job queue class not color-only
RECOVERY_REQUIRED text visible
Dead Letter text visible
Lease expiry warning textual
SLO state textual
charts have table summary
timeline keyboard accessible
runbook links accessible
```

---

# 202. Critical Action Naming

使用：

```text
Acknowledge Alert
Silence Alert
Acknowledge Incident
Request Incident Resolution
Request Job Cancellation
Request Safe Requeue
Open Recovery
```

禁止模糊：

```text
Fix
Reset
Retry
Clear
```

---

# 203. Job Requeue Button Label

必须：

```text
Request Safe Requeue
```

而不是：

```text
Retry
```

---

# 204. Recovery Job

对于：

```text
RECOVERY_REQUIRED
```

按钮优先：

```text
Open Recovery
```

---

# 205. UNKNOWN Order Job

跳：

```text
/trading/orders/:orderId
```

并进入 14D Recovery语义。

---

# 206. Alert Silence UX

Silence按钮必须解释：

```text
notifications only
```

---

# 207. Incident Resolve UX

必须解释：

```text
does not clear restrictions or re-enable Live
```

---

# 208. Worker Pool UX

Research saturation不应使用红色 production critical语义，除非 backend severity如此。

---

# 209. Capacity UX

Forecast confidence文本。

---

# 210. Responsive

Desktop优先。

Mobile：

```text
read-only operations overview
```

mutations可要求 desktop。

---

# 211. Security

Operations Console禁止：

```text
shell
SQL editor
database superuser command
credential reveal
secret reveal
raw environment dump
Actuator /env mutation
Redis CONFIG SET
```

---

# 212. Runbook Copy

命令文本可复制，

但 UI不执行。

---

# 213. Audit

所有 mutation必须记录：

```text
ActorContext
effectiveActor
initiatorActor
target
old state
new state
reason
requestId
correlationId
```

---

# 214. Alert Silence Audit

记录：

```text
alert
reason
expiry
actor
```

---

# 215. Incident Resolution Audit

记录：

```text
incident
evidence refs
reason
actor
```

---

# 216. Job Requeue Audit

记录：

```text
job
capability decision
retry policy
actor
```

---

# 217. No Client Audit Authority

---

# 218. Backend Tests — Observability

至少：

```text
liveness vs app readiness vs Live readiness
SLI state
SLO state
stale evidence
unknown evidence
error budget
```

---

# 219. No Profitability SLO Test

确保：

```text
PnL / win rate
```

不进入 reliability SLO catalog。

---

# 220. Alert Tests

覆盖：

```text
PENDING
FIRING
ACKNOWLEDGED
RECOVERED
SILENCED
silence expiry
```

---

# 221. Alert Separation Test

```text
Alert RECOVERED
→ Incident unchanged
```

---

# 222. Silence Test

```text
SILENCED
→ notification suppressed
→ alert underlying state preserved
```

---

# 223. Incident Tests

覆盖：

```text
OPEN
ACKNOWLEDGED
MITIGATING
RECOVERY_IN_PROGRESS
RESOLVED
CLOSED
SEV1-4
cause CONFIRMED/SUSPECTED/UNKNOWN
```

---

# 224. Incident Resolve Separation Test

```text
Incident RESOLVED
→ OperationalRestriction unchanged
→ Live unchanged
```

---

# 225. Postmortem Test

SEV1/SEV2 required policy。

---

# 226. Job Backend Tests

覆盖：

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

# 227. Attempt Tests

多个 attempts：

```text
same logical Job
```

---

# 228. Lease Tests

```text
acquire
heartbeat
expiry
new fencing token
stale completion rejected
```

---

# 229. Exactly-Once Test

不得存在：

```text
assert exactly-once runtime
```

而应验证：

```text
logical idempotency / stale fencing rejection
```

---

# 230. External Side Effect Retry Test

`EXECUTION_REQUEST_SUBMIT`：

```text
generic requeue capability = false
```

---

# 231. UNKNOWN Order Test

Job：

```text
RECOVERY_REQUIRED
```

UI/backend只能：

```text
open recovery path
```

---

# 232. Dead Letter Test

不能删除，

history保留。

---

# 233. Cancellation Test

```text
CANCEL_REQUESTED
≠ CANCELLED
```

---

# 234. Job Cancel Side Effect Test

Job CANCELLED：

不自动回滚 Exchange side effect。

---

# 235. Queue Isolation Test

Research saturation：

```text
LIVE_CRITICAL worker capacity remains isolated
```

---

# 236. Worker Pool Tests

```text
healthy
saturated
degraded
unavailable
unknown
```

---

# 237. Capacity Tests

覆盖：

```text
NORMAL
WARNING
HIGH
CRITICAL
UNKNOWN
forecast confidence
policy thresholds
```

---

# 238. No Hardcoded Threshold Test

UI/backend use policy。

---

# 239. Redis Loss Test

```text
job/incident correctness remains
```

---

# 240. GET Read-Only Tests

所有 Operations GET：

```text
no job mutation
no incident mutation
no reconciliation
no Exchange call
no maintenance execution
```

---

# 241. Idempotency Tests

覆盖：

```text
alert acknowledge
alert silence
incident resolve
job cancel
job requeue
```

---

# 242. Concurrency Tests

stale `expectedRevision`：

```text
409
```

---

# 243. Permission Tests

至少：

```text
viewer
auditor
trading operator
live admin
system admin without business-specific permission
```

---

# 244. Hard Ceiling Tests

Operations permission不能：

```text
enable Live
activate RiskPolicy
switch Champion
```

---

# 245. PostgreSQL Testcontainers

覆盖：

```text
alerts filters
incidents filters
jobs claim state queries
attempt ordering
dead letters
capacity metadata
```

---

# 246. No H2

---

# 247. Frontend Unit Tests — Observability

覆盖：

```text
liveness/app readiness/live readiness separation
stale
unknown
SLO
error budget
```

---

# 248. Frontend Unit Tests — Alerts

覆盖：

```text
FIRING
RECOVERED
SILENCED
ACKNOWLEDGED
incident relation
silence expiry
```

---

# 249. Frontend Unit Tests — Incidents

覆盖：

```text
status
severity
cause status
timeline
restriction relation
resolve warning
```

---

# 250. Frontend Unit Tests — Jobs

覆盖：

```text
queue class
state
attempts
lease
fencing
recovery required
dead letter
cancel requested
safe requeue capability
```

---

# 251. Frontend Unit Tests — Workers

覆盖 queue isolation。

---

# 252. Frontend Unit Tests — Capacity

覆盖：

```text
pressure
forecast
confidence
Redis authority note
```

---

# 253. SSE Tests

覆盖：

```text
AlertChanged
IncidentChanged
BackgroundJobChanged
JobAttemptChanged
WorkerPoolChanged
CapacityChanged
duplicate
out-of-order
disconnect
RESYNC_REQUIRED
```

---

# 254. Accessibility Tests

badges/tables/timeline/actions。

---

# 255. Playwright Scenarios

至少：

```text
E2E-UI-OPS-OBSERVABILITY-001
E2E-UI-OPS-ALERT-INCIDENT-SEPARATION-001
E2E-UI-OPS-INCIDENT-RESOLUTION-001
E2E-UI-OPS-JOB-LIFECYCLE-001
E2E-UI-OPS-JOB-RECOVERY-001
E2E-UI-OPS-DEAD-LETTER-001
E2E-UI-OPS-QUEUE-ISOLATION-001
E2E-UI-OPS-CAPACITY-001
E2E-UI-OPS-RUNBOOK-001
E2E-UI-OPS-PERMISSION-001
E2E-UI-OPS-SSE-RESYNC-001
```

---

# 256. E2E — Observability

```text
seed health/SLI/SLO
→ UI shows liveness/app readiness/live readiness separately
→ stale SLI visible
→ active alerts/incidents linked
```

---

# 257. E2E — Alert / Incident Separation

```text
Alert FIRING
→ Incident OPEN
→ Alert RECOVERED
→ Incident remains OPEN
→ Restriction remains unchanged
```

---

# 258. E2E — Incident Resolution

```text
Incident MITIGATING
→ evidence recovered
→ Human resolves
→ Incident RESOLVED
→ Restriction still active
→ Live unchanged
```

---

# 259. E2E — Job Lifecycle

```text
QUEUED
→ CLAIMED
→ RUNNING
→ SUCCEEDED
```

with attempts/lease visible。

---

# 260. E2E — Job Recovery

```text
EXECUTION_REQUEST_SUBMIT
→ ambiguous outcome
→ RECOVERY_REQUIRED
→ no generic Retry
→ Open Recovery
→ Order Recovery workbench
```

---

# 261. E2E — Dead Letter

```text
safe bounded retries exhausted
→ DEAD_LETTER
→ historical attempts preserved
→ no Delete
→ runbook/incident link
```

---

# 262. E2E — Queue Isolation

```text
RESEARCH queue saturated
→ LIVE_CRITICAL remains available
→ Workers page shows isolated pools
```

---

# 263. E2E — Capacity

```text
Database pressure HIGH
→ Research admission reduced
→ Capacity page shows policy/evidence
→ no forced liquidation
```

---

# 264. E2E — Runbook

```text
UNKNOWN Order Incident
→ contextual UNKNOWN-ORDER-INCIDENT runbook
→ open/copy instructions
→ no command execution
```

---

# 265. E2E — Permission

```text
OBSERVABILITY_READ only
→ view
→ cannot acknowledge/silence/resolve/requeue
→ API denies mutation
```

---

# 266. E2E — SSE Resync

```text
Incident/Job changes while disconnected
→ reconnect
→ RESYNC_REQUIRED
→ authoritative reload
→ no duplicate timeline rows
```

---

# 267. Traceability Requirements

13C 至少新增：

```text
QSP-14I-REQ-001 Alert RECOVERED must remain distinct from Incident RESOLVED
QSP-14I-REQ-002 Incident RESOLVED must not clear OperationalRestriction or enable Live
QSP-14I-REQ-003 Operations UI must preserve Liveness, Application Readiness and Live Readiness as distinct states
QSP-14I-REQ-004 Observability data must not become a substitute for direct safety authority
QSP-14I-REQ-005 Silence must suppress notification only and must not resolve underlying Alert/Incident state
QSP-14I-REQ-006 Job and JobAttempt must remain distinct
QSP-14I-REQ-007 lease expiry must not be presented as proof that the previous worker stopped
QSP-14I-REQ-008 generic job retry must not be available for ambiguous external-side-effect jobs
QSP-14I-REQ-009 RECOVERY_REQUIRED execution jobs must route to domain recovery rather than generic retry
QSP-14I-REQ-010 Dead Letter jobs must preserve failure/attempt history and must not be deletable to hide failure
QSP-14I-REQ-011 RESEARCH worker saturation must not consume or be displayed as LIVE_CRITICAL worker authority
QSP-14I-REQ-012 Capacity pressure must not be translated into forced liquidation by the Operations UI
QSP-14I-REQ-013 page load and read-only inspection must not mutate jobs, incidents, Exchange state or database maintenance state
QSP-14I-REQ-014 Operations mutation capability must remain typed, permissioned, idempotent, revision-bound and audited
QSP-14I-REQ-015 Runbooks must remain read-only guidance and must not execute shell/SQL from the browser
```

Q0 建议：

```text
REQ-001
REQ-002
REQ-003
REQ-004
REQ-005
REQ-006
REQ-007
REQ-008
REQ-009
REQ-010
REQ-011
REQ-012
REQ-013
REQ-014
REQ-015
```

---

# 268. Required Documentation

Codex必须生成：

```text
docs/frontend/OPERATIONS-OBSERVABILITY.md
docs/frontend/ALERT-INCIDENT-SEMANTICS.md
docs/frontend/BACKGROUND-JOB-CONSOLE.md
docs/frontend/WORKER-POOL-UX.md
docs/frontend/CAPACITY-OPERATIONS.md
docs/frontend/RUNBOOK-NAVIGATION.md
```

---

# 269. `OPERATIONS-OBSERVABILITY.md`

至少：

```text
health
readiness
SLI
SLO
freshness
cross-links
```

---

# 270. `ALERT-INCIDENT-SEMANTICS.md`

至少：

```text
Alert lifecycle
Silence
Acknowledge
Incident lifecycle
cause
resolution
restriction separation
```

---

# 271. `BACKGROUND-JOB-CONSOLE.md`

至少：

```text
Job
Attempt
Lease
Fencing
Retry
Recovery Required
Dead Letter
Cancellation
```

---

# 272. `WORKER-POOL-UX.md`

至少：

```text
queue classes
pool isolation
saturation
heartbeats
no process-kill UI
```

---

# 273. `CAPACITY-OPERATIONS.md`

至少：

```text
PostgreSQL
Redis
forecast
pressure
research throttling
no forced liquidation
```

---

# 274. `RUNBOOK-NAVIGATION.md`

至少：

```text
catalog
contextual links
read-only semantics
no shell execution
```

---

# 275. Implementation Tasks

## Task 1 — Observability Read API

实现 current health / SLI / SLO read models。

## Task 2 — Observability Page

实现 `/operations/observability`。

## Task 3 — Alert APIs / Page

list/detail/ack/silence capability。

## Task 4 — Incident APIs / Pages

list/detail/timeline/ack/resolve capability。

## Task 5 — Incident Cross Links

Live/Trading/Reconciliation/Release/Capacity。

## Task 6 — Job APIs / Pages

list/detail/attempt/timeline。

## Task 7 — Job Capabilities

cancel/requeue/recovery/dead-letter acknowledgement。

## Task 8 — Lease / Fencing UX

明确 stale-worker semantics。

## Task 9 — Queue Isolation

Live/Recovery/Research/Maintenance视图。

## Task 10 — Worker Pools

health/depth/age/saturation。

## Task 11 — Capacity Page

DB/Redis/queue/forecast。

## Task 12 — Runbook Catalog

typed contextual links。

## Task 13 — SSE

revision-aware invalidation/resync。

## Task 14 — Permissions

backend + frontend。

## Task 15 — Idempotency / Concurrency

12I-compatible。

## Task 16 — Security

no shell/SQL/secret/raw env。

## Task 17 — Performance

bounded operational queries。

## Task 18 — Accessibility

states/timeline/tables/actions。

## Task 19 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 20 — Traceability

13C requirements/scenarios。

## Task 21 — Documentation

生成第 268 节文件。

---

# 276. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /operations/observability
- /operations/alerts
- /operations/incidents
- /operations/incidents/:id
- /operations/jobs
- /operations/jobs/:id
- /operations/workers
- /operations/capacity
- /operations/runbooks

Observability:
- liveness:
- app readiness:
- Live readiness:
- SLIs:
- SLOs:
- freshness:
- error budget:
- restrictions:

Alerts:
- states:
- severity:
- acknowledge:
- silence:
- expiry:
- incident relation:
- runbook:

Incidents:
- type:
- severity:
- status:
- cause:
- timeline:
- mitigation:
- resolution:
- restriction separation:
- postmortem:
- relations:

Jobs:
- types:
- queue classes:
- states:
- attempts:
- lease:
- fencing:
- retry policy:
- recovery required:
- cancellation:
- dead letter:
- subject links:

Workers:
- pools:
- isolation:
- queue depth:
- oldest age:
- heartbeats:
- saturation:

Capacity:
- PostgreSQL:
- Redis:
- pool:
- WAL:
- storage:
- forecast:
- confidence:
- research admission:
- incidents:

Runbooks:
- catalog:
- contextual links:
- read-only:
- no execution:

Capabilities:
- alert:
- incident:
- job:
- revision:
- blockers:

Idempotency:
- mutation keys:
- unknown outcome:

SSE:
- events:
- revision:
- duplicate:
- out-of-order:
- resync:

Permissions:
- read:
- acknowledge:
- silence:
- resolve:
- cancel:
- requeue:
- server filtering:

Security:
- no shell:
- no SQL editor:
- no secret:
- no raw env:
- no Actuator mutation:
- no Redis CONFIG SET:

Performance:
- operation IDs:
- pagination:
- indexes:
- workload classes:

Accessibility:
- alert:
- incident:
- job:
- timeline:
- capacity:
- runbooks:

Traceability:
- QSP-14I requirements:
- E2E scenarios:

Documentation:
- OPERATIONS-OBSERVABILITY.md
- ALERT-INCIDENT-SEMANTICS.md
- BACKGROUND-JOB-CONSOLE.md
- WORKER-POOL-UX.md
- CAPACITY-OPERATIONS.md
- RUNBOOK-NAVIGATION.md

Tests:
- backend:
- PostgreSQL:
- Redis loss:
- frontend:
- Playwright:

Verification:
- mvn test
- mvn verify
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- traceability validation

Changed files:
- ...

Deferred:
- generic shell console
- arbitrary SQL console
- Kubernetes dashboard
- full log platform
- full trace platform
- auto incident resolution
- auto restriction release
- blind Retry All
- dead-letter deletion
- automatic DB maintenance

TODO:
- ...

Blockers:
- ...
```

---

# 277. Acceptance Criteria

必须满足：

1. Metric ≠ SLI。
2. SLI ≠ SLO。
3. SLO breach ≠ Incident。
4. Alert ≠ Incident。
5. Alert FIRING ≠ Restriction。
6. Alert RECOVERED ≠ Incident RESOLVED。
7. Incident RESOLVED ≠ Restriction CLEARED。
8. Restriction CLEARED ≠ Guard ARMED。
9. Guard ARMED ≠ Live ENABLED。
10. Health ≠ Live readiness。
11. App readiness ≠ Live readiness。
12. observability ≠ safety authority。
13. silence ≠ resolution。
14. acknowledge ≠ resolution。
15. Incident ≠ root cause。
16. suspected ≠ confirmed。
17. Postmortem ≠ timeline。
18. Job ≠ Attempt。
19. Trigger ≠ execution。
20. Schedule ≠ Job。
21. Lease ≠ exactly-once。
22. lease expired ≠ worker definitely stopped。
23. fencing ≠ business idempotency。
24. retry ≠ replay。
25. retry ≠ recovery。
26. generic retry ≠ order retry。
27. Dead Letter ≠ deleted。
28. cancel requested ≠ cancelled。
29. Job cancelled ≠ external side effect cancelled。
30. timeout ≠ safe retry。
31. queue delay ≠ job failure。
32. Research queue ≠ Live queue。
33. capacity pressure ≠ liquidation。
34. Redis down ≠ PostgreSQL down。
35. runbook ≠ automation。
36. no frontend SLI/SLO authority。
37. no frontend alert state authority。
38. no frontend incident severity authority。
39. no auto close Incident from alert recovery。
40. no frontend restriction clear。
41. no frontend Live enable。
42. no frontend Guard arm。
43. no RiskPolicy activation。
44. no arbitrary DB maintenance。
45. no shell。
46. no SQL。
47. no direct job state mutation。
48. no force success。
49. no dead-letter delete。
50. no blind side-effect retry。
51. no UNKNOWN order submit generic retry。
52. no exactly-once claim。
53. queue class preserved。
54. job definition identity preserved。
55. attempt identity preserved。
56. stale/unknown explicit。
57. typed capabilities完成。
58. automatic safety only tightens。
59. page load read-only。
60. timelines backend-evidence only。
61. mutations audited。
62. secret-safe telemetry完成。
63. routes完成。
64. permissions完成。
65. no generic Ops superuser。
66. observability page完成。
67. liveness/app/live readiness分离完成。
68. SLI/SLO page完成。
69. no profitability SLO完成。
70. freshness完成。
71. Alert states完成。
72. Alert≠Incident UX完成。
73. acknowledge semantics完成。
74. silence semantics完成。
75. silence expiry完成。
76. recovered alert distinct完成。
77. Incident types完成。
78. severity完成。
79. Incident lifecycle完成。
80. cause status完成。
81. detail/timeline完成。
82. no fabricated events。
83. resolve does not clear restriction完成。
84. postmortem state完成。
85. Jobs list/detail完成。
86. queue classes完成。
87. all job states完成。
88. attempts完成。
89. lease/fencing完成。
90. no exactly-once wording完成。
91. retry policies完成。
92. external side-effect generic retry disabled。
93. RECOVERY_REQUIRED domain recovery完成。
94. job capabilities完成。
95. no arbitrary payload clone完成。
96. cancellation semantics完成。
97. dead-letter preserved完成。
98. no delete dead letter。
99. scheduler/misfire display完成。
100. no trading catch-up完成。
101. workers page完成。
102. queue isolation完成。
103. no worker restart button。
104. capacity page完成。
105. no hardcoded thresholds。
106. forecast confidence完成。
107. no liquidation suggestion。
108. no DB maintenance buttons。
109. Redis rebuildable semantics完成。
110. runbook catalog完成。
111. runbook read-only完成。
112. contextual deep links完成。
113. APIs完成。
114. no generic job PATCH。
115. GET read-only完成。
116. idempotency完成。
117. expectedRevision完成。
118. unknown mutation outcome完成。
119. capability DTOs完成。
120. SSE完成。
121. duplicate/out-of-order safe完成。
122. offline mutation disabled。
123. frontend structure完成。
124. specialized badges完成。
125. filters/pagination完成。
126. no raw PromQL browser完成。
127. no raw SQL capacity页面完成。
128. safe log/trace metadata完成。
129. performance bounded完成。
130. operation IDs完成。
131. indexes完成。
132. PostgreSQL authority完成。
133. Redis loss correctness完成。
134. accessibility完成。
135. explicit action naming完成。
136. Job requeue wording完成。
137. Alert silence warning完成。
138. Incident resolve warning完成。
139. security restrictions完成。
140. audit mutations完成。
141. observability backend tests完成。
142. no profitability SLO tests完成。
143. Alert lifecycle tests完成。
144. Alert recovery separation tests完成。
145. silence tests完成。
146. Incident lifecycle tests完成。
147. Incident resolve separation test完成。
148. postmortem tests完成。
149. Job lifecycle tests完成。
150. attempt tests完成。
151. lease/fencing tests完成。
152. external-side-effect retry tests完成。
153. UNKNOWN order recovery tests完成。
154. dead-letter tests完成。
155. cancellation tests完成。
156. queue isolation tests完成。
157. worker pool tests完成。
158. capacity tests完成。
159. no hardcoded threshold tests完成。
160. Redis loss tests完成。
161. GET read-only tests完成。
162. idempotency tests完成。
163. concurrency tests完成。
164. permission tests完成。
165. hard ceiling tests完成。
166. PostgreSQL Testcontainers完成。
167. no H2完成。
168. frontend observability tests完成。
169. frontend alert tests完成。
170. frontend incident tests完成。
171. frontend job tests完成。
172. frontend worker tests完成。
173. frontend capacity tests完成。
174. SSE tests完成。
175. accessibility tests完成。
176. Observability E2E完成。
177. Alert/Incident separation E2E完成。
178. Incident resolution E2E完成。
179. Job lifecycle E2E完成。
180. Job recovery E2E完成。
181. Dead Letter E2E完成。
182. Queue isolation E2E完成。
183. Capacity E2E完成。
184. Runbook E2E完成。
185. Permission E2E完成。
186. SSE Resync E2E完成。
187. traceability登记完成。
188. documentation生成完成。
189. `mvn test`通过。
190. `mvn verify`通过。
191. frontend lint通过。
192. frontend typecheck通过。
193. frontend unit tests通过。
194. frontend build通过。
195. Playwright通过。

---

# 278. Final Constraint

QSP Operations Console 必须始终遵循：

```text
Metrics / Health
→ SLI
→ SLO
→ Alert
→ Incident
→ Mitigation / Restriction
→ Recovery Evidence
→ Human Resolution
→ separate Restriction Release
→ separate Re-arm
→ separate Live Enable
```

绝不：

```text
Alert RECOVERED
→ everything healthy
→ auto resolve incident
→ auto clear restriction
→ auto enable Live
```

Background Jobs 必须始终遵循：

```text
Trigger
→ Job
→ Attempt
→ Lease + Fencing
→ Handler
→ Completion / Retry / Recovery Required
```

绝不：

```text
Lease Expired
→ old worker definitely stopped
```

绝不：

```text
Job
→ exactly once
```

绝不：

```text
UNKNOWN external side effect
→ generic Retry
```

而是：

```text
UNKNOWN / ambiguous external side effect
→ RECOVERY_REQUIRED
→ domain recovery
```

Dead Letter 必须始终遵循：

```text
failure evidence
→ preserved attempts
→ incident/runbook/recovery
```

绝不：

```text
Delete
→ queue looks clean
```

Queue Governance 必须始终遵循：

```text
LIVE_CRITICAL
> RECOVERY
> OPERATIONAL
> RESEARCH
> MAINTENANCE
```

并保持资源隔离。

Capacity 必须始终遵循：

```text
measure
→ forecast
→ pressure level
→ staged non-critical reduction
→ incident / restrictive request when necessary
```

绝不：

```text
capacity CRITICAL
→ forced liquidation
```

Runbook 必须始终遵循：

```text
guidance
→ Human/operator execution through formal governed systems
```

绝不：

```text
browser
→ shell / SQL / maintenance command
```

必须始终成立：

```text
ObservabilityPage
= current operational evidence view

Alert
= monitoring condition state

Incident
= governed operational response object

BackgroundJob
= durable logical work item

JobAttempt
= one bounded execution attempt

Lease/Fencing
= stale-worker protection, not exactly-once guarantee

WorkerPool
= queue execution capacity

CapacityView
= resource pressure evidence, not business authority

Runbook
= contextual operational guidance

Operations Console
= observation + governed response surface, never an unrestricted admin terminal
```

只有当 QSP 能明确回答：

```text
当前是Application Ready还是Live Ready？
哪个SLI正在异常，SLO是否真正被违反？
这个Alert只是FIRING，还是已经关联Incident？
Alert已经RECOVERED以后为什么Incident仍可能OPEN？
Incident RESOLVED以后为什么Restriction仍然可能存在？
这个Job到底是哪种queue class？
它有几个Attempt？
当前Lease是谁持有，fencing token是多少？
Lease过期以后为什么不能假定旧worker已经停止？
为什么某些Job可以Safe Requeue，而Order Submit Job不能？
为什么RECOVERY_REQUIRED不等于Retry？
Dead Letter为什么不能直接删除？
Research queue爆满为什么不应该拖死LIVE_CRITICAL queue？
数据库Capacity HIGH时为什么先限制Research，而不是自动卖出Position？
Runbook为什么只能指导操作而不能直接执行shell？
```

QSP 才真正拥有一个可以支撑真实生产运营、故障响应和后台任务治理的 Operations Console，而不是一个把所有状态和权限都塞进同一个“Admin Dashboard”的高风险后台。
