# QSP-12D Observability、SLO 与 Incident Response v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Observability / SLI / SLO / Alerting / Incident Response / Postmortem  
> **Primary Areas**: `infrastructure.observability`, `common.audit`, cross-module operational contracts  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Operations**: `docs/runbooks/`, `scripts/`, monitoring configuration  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`

---

# 1. Objective

QSP 已经具备 Market Recovery、Order Recovery、Account Reconciliation、Kill Switch、Risk Limits、Production Acceptance、Identity/RBAC、Secrets Hardening 与 Backup/DR。

12D 正式回答：

```text
现在系统到底健康吗？
Market 数据是否新鲜？
Closed Kline 是否按时完成处理？
Strategy evaluation 是否积压？
有没有 UNKNOWN Order？
Private Stream 是否掉线？
Reconciliation 是否过期或不一致？
Risk Snapshot 是否陈旧？
数据库、线程池、磁盘、WAL 是否接近容量边界？
AI / Research 是否影响 Live 资源？
当前有哪些 Incident？
谁 Acknowledge、谁处理、谁批准 Resolution？
系统因此施加了哪些 Restriction？
指标恢复后为什么 Restriction 仍不能自动解除？
事故是否形成可审计 Postmortem 与 Follow-up？
```

正式链：

```text
Domain / Infrastructure Facts
→ Metrics / Logs / Traces / Health
→ SLI
→ SLO Evaluation
→ Alert Policy
→ Incident Detection
→ Incident
→ reduce-only Operational Restriction when required
→ Human Acknowledge / Mitigation
→ Recovery Evidence
→ Incident Resolution
→ separate Re-arm
→ Postmortem
→ Follow-up Actions
```

核心原则：

> **Observability 的职责是发现、解释、量化和追踪系统状态；它可以触发更严格的安全限制，但不能自动授予生产权限、不能自动恢复 Live、不能把“告警恢复”直接等同于“事故结束”。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Metric ≠ Business State
Health Check ≠ Live Readiness
Live Readiness ≠ Live Enable
SLI ≠ SLO
SLO ≠ SLA
Alert ≠ Incident
Incident ≠ Kill Switch
Incident Resolved ≠ Live Re-Armed
Metric Recovery ≠ Root Cause Fixed
No Alert ≠ System Is Safe
Dashboard Green ≠ Production Acceptance PASS
Log ≠ Audit
Trace ≠ Business Evidence
Postmortem ≠ Blame Assignment
Error Budget ≠ Trading Capital
```

---

# 3. Core Invariants

```text
observability must not mutate StrategyDecision
observability must not mutate Order/Fill facts
observability must not mutate Portfolio/PnL facts
observability must not alter StrategyVersion
observability must not approve Promotion
observability must not enable Live
observability must not activate RiskPolicy
observability must not clear Kill Switch
observability must not arm ProductionSideEffectGuard

automatic safety response may only reduce permission / increase restriction
automatic safety response must never restore permission
incident resolution must preserve history
metrics must avoid high-cardinality business identifiers
logs/traces must avoid secret/sensitive payloads
health endpoints must not expose sensitive internals publicly
SLI/SLO definitions must be versioned
target changes must not rewrite historical evaluations
production-sensitive incident actions must respect RBAC + HUMAN-only rules

PostgreSQL = incident/governance source of truth
metrics backend = observability time-series source, not business truth
log backend = operational evidence source, not authorization truth
```

---

# 4. Scope

本规格定义：

```text
MetricCatalog / MetricDefinition / MetricLabelPolicy
Structured Logging
Tracing / Correlation
Health / Readiness projections
SLI / SLO / Error Budget / Burn Rate
AlertRule / AlertEvent / Dedup / Silence
Incident / Severity / Lifecycle / Timeline
Incident Evidence / Recovery Evidence
Operational Restriction integration
Resolution / Re-arm separation
Postmortem / Follow-up
Runbook references
Dashboard / Operational Status
Capacity / Freshness / Latency / Availability / Correctness SLIs
Market / Trading / Account / Risk / Security / Research / Backup-DR observability
RBAC
Persistence
Frontend
Events
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
custom TSDB
custom log engine
custom tracing backend
commercial APM replacement
ML anomaly detection
automatic root-cause agent
automatic remediation
automatic Live re-enable
automatic RiskPolicy mutation
automatic deployment rollback
automatic scaling
full paging/on-call product
SIEM replacement
arbitrary alert DSL
```

---

# 6. Technology Baseline

沿用：

```text
Spring Boot Actuator
Micrometer
OpenTelemetry-compatible tracing
structured logging
Prometheus-compatible metrics exposition
```

不绑定具体厂商。

---

# 7. Correlation Context

```text
CorrelationContext
├── correlationId
├── requestId nullable
├── causationId nullable
├── traceId nullable
├── spanId nullable
└── contextHash
```

规则：

```text
traceId != business idempotency key
correlationId may cross HTTP/command/event/gateway
domain events never carry credentials or Spring Security objects
```

---

# 8. Metric Catalog

```text
MetricCatalog
├── catalogVersion
├── definitions
├── labelPolicies
├── metricGroups
└── catalogHash
```

`MetricDefinition`：

```text
metricName
metricType
description
unit
semanticOwner
labels
labelPolicyRef
retentionClass
definitionHash
```

类型：

```text
COUNTER
GAUGE
HISTOGRAM
TIMER
```

命名：

```text
qsp_<area>_<fact>_<unit?>
```

---

# 9. Cardinality Rules

禁止作为 metrics label：

```text
orderId
fillId
positionId
strategyVersionId
runId
principalId
email
clientOrderId
traceId
free-form exception message
```

允许但必须 bounded：

```text
environment
module
status
reason_group
execution_mode
interval
exchange
configured symbol
severity
```

`MetricLabelPolicy`：

```text
policyId
allowedLabels
forbiddenLabelPatterns
maxExpectedCardinality
policyHash
```

启动和测试必须验证已注册 metrics。

---

# 10. Structured Logging

生产推荐 JSON structured logs。

核心字段：

```text
timestamp
level
logger
module
eventCode
message
correlationId
requestId
causationId
traceId
actorType nullable
executionMode nullable
exchange nullable
symbol nullable
reasonCode nullable
```

禁止默认记录：

```text
signed request
Authorization
Cookie
API key
Secret
full account response
raw OIDC token
```

自动分析优先使用：

```text
eventCode
reasonCode
structured fields
```

不要解析 human message。

---

# 11. Trace Policy

```text
TracePolicy
├── enabled
├── samplingPolicy
├── inboundHttp
├── outboundHttp
├── asyncEvents
├── databaseSpans
├── sensitiveAttributePolicy
└── policyHash
```

至少追踪：

```text
HTTP
Market ingestion
Strategy evaluation
Trade Intent / Eligibility
Execution Request
Exchange Request
Reconciliation
Research Run
Backup / Restore
```

禁止 span payload dump。

Trace export必须：

```text
async / batch
```

不能进入交易 transaction。

---

# 12. Health

统一：

```text
UP
DEGRADED
DOWN
UNKNOWN
```

`QspHealthIndicator`：

```text
indicatorId
component
status
observedAt
reasonCodes
detailsSummary
healthHash
```

至少：

```text
DATABASE
REDIS
MARKET_PUBLIC_STREAM
EXCHANGE_PRIVATE_STREAM
EXCHANGE_REST
ACCOUNT_RECONCILIATION
ORDER_RECOVERY
RISK_SNAPSHOT
AI_PROVIDER
BACKUP_REPOSITORY
DR_READINESS
SECRET_PROVIDER
OIDC
RESEARCH_SCHEDULER
```

必须区分：

```text
Process Liveness
Application Readiness
Live Trading Readiness
```

即：

```text
Spring readiness UP
≠ LiveReadiness.READY
```

---

# 13. SLI

```text
SLIDefinition
├── sliId
├── name
├── category
├── measurementType
├── sourceMetricRefs
├── numeratorDefinition nullable
├── denominatorDefinition nullable
├── aggregationWindow
├── evaluationFrequency
├── validityRules
├── version
└── definitionHash
```

Category：

```text
AVAILABILITY
LATENCY
FRESHNESS
CORRECTNESS
BACKLOG
RECOVERY
CAPACITY
SECURITY
```

Measurement：

```text
RATIO
DURATION
AGE
COUNT
RATE
BOOLEAN
```

---

# 14. SLO

```text
SLODefinition
├── sloId
├── name
├── sliDefinitionId
├── target
├── comparison
├── evaluationWindow
├── burnRateWindows
├── severityPolicy
├── enabled
├── version
└── sloHash
```

目标全部：

```text
configurable / versioned
```

不硬编码可靠性承诺。

---

# 15. SLO Evaluation

```text
SLOEvaluation
├── evaluationId
├── sloDefinitionId
├── sloVersion
├── windowStart
├── windowEnd
├── measuredValue
├── targetValue
├── status
├── errorBudgetSnapshot nullable
├── evaluatedAt
└── evaluationHash
```

状态：

```text
PASS
WARNING
BREACH
INDETERMINATE
```

规则：

```text
missing source data
≠ PASS
```

---

# 16. Error Budget / Burn Rate

Ratio型 SLO：

```text
allowedBad
consumedBad
remainingBad
remainingRate
```

Burn Rate：

```text
actual bad-event rate / allowed bad-event rate
```

若分母为 0：

```text
typed UNDEFINED / POSITIVE_INFINITY
```

禁止 NaN JSON。

Error Budget 是：

```text
reliability error budget
```

不是资金预算。

---

# 17. Required SLI Catalog v1

至少：

```text
MARKET_KLINE_FRESHNESS
MARKET_CLOSED_KLINE_PROCESSING_LATENCY
MARKET_STREAM_AVAILABILITY
STRATEGY_EVALUATION_LATENCY
STRATEGY_EVALUATION_BACKLOG_AGE
LIVE_UNKNOWN_ORDER_COUNT
LIVE_UNKNOWN_ORDER_AGE
PRIVATE_STREAM_HEALTH
ACCOUNT_RECONCILIATION_FRESHNESS
ACCOUNT_RECONCILIATION_SUCCESS
RISK_SNAPSHOT_FRESHNESS
DATABASE_AVAILABILITY
DATABASE_POOL_SATURATION
OPERATOR_API_AVAILABILITY
OPERATOR_API_LATENCY
BACKUP_FRESHNESS
PITR_ARCHIVE_HEALTH
DR_DRILL_RECENCY
AI_PROVIDER_AVAILABILITY
RESEARCH_QUEUE_AGE
```

---

# 18. Important SLI Semantics

Market freshness：

```text
now - latestAcceptedClosedKline.closeTime
```

Closed Kline processing latency：

```text
processingCompletedAt - exchangeCloseTime
```

Strategy evaluation backlog：

```text
pendingEvaluationCount
oldestPendingEvaluationAge
```

UNKNOWN Order：

```text
unknownOrderCount
oldestUnknownOrderAge
```

Reconciliation freshness：

```text
now - latest CONSISTENT reconciliation completedAt
```

Risk freshness：

```text
now - latest READY risk snapshot observedAt
```

Private Stream freshness必须结合：

```text
connection/heartbeat
```

不能在低消息流时误判。

---

# 19. Reliability vs Strategy Performance

可靠性 SLO 不得使用：

```text
PnL
Win Rate
Profit Factor
Sharpe
```

例如：

```text
Order Recovery succeeds
```

是 reliability。

```text
Strategy profitable
```

是 research/performance。

二者必须完全分离。

---

# 20. Alert Rule

```text
AlertRule
├── alertRuleId
├── name
├── sourceType
├── sourceRef
├── conditionType
├── threshold
├── evaluationWindow
├── minimumDuration
├── severity
├── dedupKeyTemplate
├── runbookRef nullable
├── automaticRestrictionPolicy nullable
├── missingDataPolicy
├── enabled
├── version
└── alertRuleHash
```

Source：

```text
METRIC
SLI
SLO
HEALTH
DOMAIN_OPERATIONAL_EVENT
```

Condition：

```text
ABOVE
BELOW
EQUALS
NOT_EQUALS
STATUS_EQUALS
ABSENT
RATE_ABOVE
AGE_ABOVE
```

V1 无 arbitrary script DSL。

---

# 21. Alert State

```text
INACTIVE
PENDING
FIRING
ACKNOWLEDGED
RECOVERED
SILENCED
```

`RECOVERED` 只表示：

```text
condition no longer true
```

不表示：

```text
incident resolved
restriction cleared
Live re-enabled
```

---

# 22. Alert Event

```text
AlertEvent
├── alertEventId
├── alertRuleId
├── alertRuleVersion
├── dedupKey
├── state
├── severity
├── startedAt
├── lastObservedAt
├── recoveredAt nullable
├── evidenceRefs
├── incidentId nullable
└── eventHash
```

同 dedupKey：

```text
one active event
```

避免 pager storm。

---

# 23. Missing Data Policy

每个规则显式：

```text
MISSING_IS_ALERT
MISSING_IS_INDETERMINATE
MISSING_IS_IGNORE
```

关键 freshness：

```text
Market
Risk
Reconciliation
Private Stream
```

默认不能 silent ignore。

---

# 24. Alert Silence

```text
AlertSilence
├── silenceId
├── scope
├── reason
├── createdByActorSnapshotId
├── startsAt
├── endsAt
├── status
└── silenceHash
```

规则：

```text
Silence = notification suppression
Silence ≠ Resolution
Silence ≠ Maintenance
Silence ≠ Restriction clear
```

Critical silence：

```text
HUMAN-only
must expire
```

---

# 25. Required Alert Catalog v1

至少：

```text
MARKET_KLINE_STALE
MARKET_STREAM_DISCONNECTED
MARKET_GAP_UNRESOLVED
STRATEGY_EVALUATION_BACKLOG
UNKNOWN_ORDER_PRESENT
UNKNOWN_ORDER_AGED
PRIVATE_STREAM_UNHEALTHY
RECONCILIATION_OVERDUE
RECONCILIATION_INCONSISTENT
PORTFOLIO_INVARIANT_VIOLATION
RISK_SNAPSHOT_STALE
RISK_HARD_BREACH
TIME_SKEW_HIGH
DATABASE_UNAVAILABLE
DATABASE_POOL_SATURATED
DATABASE_DISK_LOW
WAL_ARCHIVE_GAP
BACKUP_OVERDUE
BACKUP_VALIDATION_FAILED
CREDENTIAL_AUTH_REJECTED
SECRET_PROVIDER_UNAVAILABLE
AI_BOUNDARY_VIOLATION
RESEARCH_QUEUE_SATURATED
OBSERVABILITY_BLINDNESS
```

阈值、持续时间、severity：

```text
versioned config
```

---

# 26. Direct Operational Safety Detector

Safety-critical detection不能完全依赖外部 Prometheus scrape。

正式双路径：

```text
OperationalSafetyDetector
→ authoritative domain/readiness facts
→ immediate reduce-only restriction
→ alert/incident

SLI/SLO/Capacity monitoring
→ Micrometer/metrics backend
→ alert/incident
```

例如：

```text
UNKNOWN Order
Reconciliation INCONSISTENT
Risk hard breach
Market not ready
```

状态定义仍属于原业务模块。

12D只消费 Public Facts，不复制业务判断。

---

# 27. Automatic Restriction

与 QSP-10D 集成：

```text
OperationalRestrictionCause
sourceType = INCIDENT / OPERATIONAL_ALERT
```

允许自动：

```text
ENTRY_BLOCK
EXECUTION_HALT
ACCOUNT_QUARANTINE
```

只能：

```text
reduce-only
```

V1 禁止：

```text
auto release
auto Live enable
auto guard arm
```

---

# 28. Default Restriction Mapping

语义建议：

```text
MARKET_KLINE_STALE
→ ENTRY_BLOCK

PRIVATE_STREAM_UNHEALTHY
→ ENTRY_BLOCK / stronger by policy

RECONCILIATION_INCONSISTENT
→ ENTRY_BLOCK or ACCOUNT_QUARANTINE

UNKNOWN_ORDER_PRESENT
→ ENTRY_BLOCK / EXECUTION_HALT by context

PORTFOLIO_INVARIANT_VIOLATION
→ EXECUTION_HALT

RISK_HARD_BREACH
→ ENTRY_BLOCK

TIME_SKEW_HIGH
→ ENTRY_BLOCK / EXECUTION_HALT

CREDENTIAL_AUTH_REJECTED
→ EXECUTION_HALT / ACCOUNT_QUARANTINE
```

全部：

```text
latched
no auto-release
```

---

# 29. Incident

```text
Incident
├── incidentId
├── title
├── incidentType
├── source
├── severity
├── status
├── sourceAlertRefs
├── detectedAt
├── acknowledgedAt nullable
├── resolvedAt nullable
├── closedAt nullable
├── commanderActorSnapshotId nullable
├── summary
├── restrictionRefs
├── recoveryEvidenceRefs
├── timelineRevision
├── rowVersion
└── incidentHash
```

Type：

```text
MARKET_DATA
EXCHANGE_CONNECTIVITY
PRIVATE_STREAM
ORDER_EXECUTION
ORDER_RECOVERY
ACCOUNT_RECONCILIATION
PORTFOLIO_ACCOUNTING
RISK
DATABASE
REDIS
SECURITY
CREDENTIAL
BACKUP_DR
AI_RESEARCH
CAPACITY
DEPLOYMENT
UNKNOWN
```

Source：

```text
AUTOMATIC_ALERT
HUMAN_REPORTED
SECURITY_FINDING
RISK_BREACH
DR_FINDING
SYSTEM_INVARIANT
```

---

# 30. Incident Severity

```text
SEV1
SEV2
SEV3
SEV4
```

建议语义：

```text
SEV1 = immediate production safety / financial integrity risk
SEV2 = major production degradation or high recovery risk
SEV3 = limited degradation / workaround available
SEV4 = minor operational issue
```

由 versioned `IncidentSeverityPolicy` 决定。

不以“利润损失估计”作为唯一等级。

---

# 31. Incident Lifecycle

```text
OPEN
ACKNOWLEDGED
MITIGATING
RECOVERY_IN_PROGRESS
RESOLVED
CLOSED
```

关键：

```text
RESOLVED
≠ restriction re-armed
```

若 10D Cause 已 latched：

```text
Incident RESOLVED
→ Cause still present/latched
→ explicit evidence-gated Human re-arm
```

---

# 32. Incident Cause

```text
IncidentCause
├── causeType
├── confidence
├── description
├── evidenceRefs
└── causeHash
```

Cause type：

```text
CONFIRMED
SUSPECTED
UNKNOWN
```

证据不足不能为了 closure 强行标 `CONFIRMED`。

---

# 33. Incident Timeline

```text
IncidentTimelineEntry
├── entryId
├── incidentId
├── entryType
├── actorSnapshotId nullable
├── occurredAt
├── summary
├── evidenceRefs
└── entryHash
```

至少：

```text
DETECTED
ACKNOWLEDGED
SEVERITY_CHANGED
MITIGATION_STARTED
RESTRICTION_APPLIED
RECOVERY_STARTED
EVIDENCE_ADDED
ALERT_RECOVERED
RESOLVED
REARM_REQUESTED
REARM_COMPLETED
POSTMORTEM_STARTED
POSTMORTEM_COMPLETED
CLOSED
```

Timeline：

```text
append-only
```

更正通过新 correction entry。

---

# 34. Automatic Incident Creation

指定 HIGH / CRITICAL AlertRule 可自动：

```text
create OPEN Incident
```

绝不自动：

```text
ACKNOWLEDGE
RESOLVE
CLOSE
```

---

# 35. Incident Dedup / Correlation

V1 deterministic typed rules。

例如：

```text
PRIVATE_STREAM_DISCONNECTED
+
RECONCILIATION_FAILED
→ one EXCHANGE_CONNECTIVITY incident
```

AI 只能建议 correlation，不能 authoritative merge。

宁可少合并，也不要把独立 critical incidents 合并掉。

---

# 36. Recovery Evidence

```text
RecoveryEvidence
├── evidenceId
├── incidentId
├── evidenceType
├── sourceRef
├── status
├── observedAt
├── expiresAt nullable
├── evidenceHash
└── immutable
```

类型例如：

```text
MARKET_READY
PRIVATE_STREAM_READY
RECONCILIATION_CONSISTENT
UNKNOWN_ORDER_ZERO
RISK_SNAPSHOT_READY
DATABASE_HEALTHY
BACKUP_VALID
SECURITY_CONTROL_RESTORED
```

Stale evidence：

```text
cannot resolve / cannot re-arm
```

---

# 37. Incident Resolution

`IncidentResolutionPolicy`：

```text
incidentType
requiredEvidenceTypes
maxEvidenceAge
requireHumanResolution
requirePostmortem
policyHash
```

系统可以：

```text
READY_TO_RESOLVE
```

但生产敏感 incident 由 Human：

```text
ResolveIncidentCommand
```

生成 immutable：

```text
IncidentResolutionRecord
├── incidentId
├── incidentRevision
├── evidenceHashes
├── resolvedByActorSnapshotId
├── resolutionSummary
├── resolvedAt
└── resolutionHash
```

---

# 38. Reopen

在 `CLOSED` 前复发：

```text
RESOLVED → OPEN
```

可按 policy。

`CLOSED` 后复发：

```text
new Incident
```

并链接 related incident。

---

# 39. Incident Commander

可指定 HUMAN：

```text
commanderActorSnapshotId
```

仅用于 coordination。

不能额外授予 RBAC。

---

# 40. Postmortem

默认：

```text
SEV1 = REQUIRED
SEV2 = REQUIRED
SEV3 = policy
SEV4 = optional
```

模型：

```text
IncidentPostmortem
├── postmortemId
├── incidentId
├── status
├── impactSummary
├── detectionSummary
├── timelineSummary
├── causeAnalysis
├── contributingFactors
├── whatWorked
├── whatDidNotWork
├── followUpActions
├── draftedByActorSnapshotId
├── approvedByActorSnapshotId nullable
├── createdAt
├── approvedAt nullable
└── postmortemHash
```

状态：

```text
DRAFT
IN_REVIEW
APPROVED
```

APPROVED 后 immutable；修订走 amendment/new revision。

---

# 41. Blameless Postmortem

重点：

```text
system condition
control gap
process gap
detection gap
recovery gap
```

不实现：

```text
operator score
blame ranking
```

---

# 42. Postmortem Action

```text
PostmortemAction
├── actionId
├── postmortemId
├── actionType
├── description
├── ownerActorRef nullable
├── dueAt nullable
├── status
├── linkedIssueRef nullable
├── reason nullable
└── actionHash
```

Type：

```text
CODE
TEST
ALERT
RUNBOOK
PROCESS
CAPACITY
SECURITY
DATA_RECOVERY
OTHER
```

Status：

```text
OPEN
IN_PROGRESS
DONE
WONT_DO
```

`WONT_DO` 必须有 reason。

---

# 43. AI Boundary

AI 可以：

```text
summarize sanitized evidence
draft Postmortem
suggest investigation hypotheses
suggest follow-up
```

AI 不能：

```text
AcknowledgeIncident
ResolveIncident
CloseIncident
ClearRestriction
EnableLive
SilenceCriticalAlert
mark cause CONFIRMED without governed review
```

AI Incident Context只能包含：

```text
sanitized metric summary
sanitized log excerpt
timeline
safe trace refs
```

无 Secret、Credential、raw account payload。

---

# 44. Runbook Model

```text
RunbookRef
├── runbookId
├── pathOrUrl
├── title
├── version
├── owner
└── runbookHash
```

Monorepo位置：

```text
docs/runbooks/
```

Critical alert必须关联 Runbook。

---

# 45. Mandatory Runbooks

Codex 必须生成：

```text
docs/runbooks/OBSERVABILITY-ALERT-RESPONSE.md
docs/runbooks/INCIDENT-RESPONSE.md
docs/runbooks/LIVE-EXECUTION-INCIDENT.md
docs/runbooks/MARKET-DATA-INCIDENT.md
docs/runbooks/ACCOUNT-RECONCILIATION-INCIDENT.md
docs/runbooks/UNKNOWN-ORDER-INCIDENT.md
docs/runbooks/DATABASE-CAPACITY-INCIDENT.md
```

---

# 46. UNKNOWN Order Runbook Minimum Flow

```text
1. Confirm automatic restriction
2. Locate local Order / ExecutionRequest
3. Query Exchange using same clientOrderId
4. Inspect private stream gap/reconnect
5. Run reconciliation
6. Import authoritative Order/Fill/Fee facts
7. Verify capital reservation
8. Verify Position
9. Verify Portfolio
10. Collect fresh recovery evidence
11. Resolve Incident
12. Re-arm separately through 10D
```

永久禁止：

```text
UNKNOWN
→ create a new order with new clientOrderId
```

---

# 47. Operational Dashboards

至少：

```text
Operations Overview
Market
Trading
Account
Risk
Database
Research
Security
Backup / DR
```

Operations Overview第一屏：

```text
LiveTradingControl
OperationalSafetyOverlay
Market readiness
Account readiness
Private stream
Reconciliation age/status
Unknown order count/age
Risk snapshot
Active hard breaches
Open SEV1/SEV2
Database health
Backup age
DR readiness
```

---

# 48. Operational Status View

```text
OperationalStatusView
├── state
├── liveControl
├── safetyOverlay
├── readinessSummary
├── activeIncidents
├── criticalAlerts
├── riskSummary
├── backupDrSummary
├── observedAt
└── projectionRevision
```

State：

```text
NORMAL
DEGRADED
RESTRICTED
INCIDENT
RECOVERY
```

只是 projection。

```text
NORMAL
≠ automatic Live approval
```

---

# 49. Incident Evidence Snapshot

事故创建时冻结关键状态：

```text
IncidentEvidenceSnapshot
├── incidentId
├── runtimeRevision
├── buildArtifactHash nullable
├── configFingerprint nullable
├── schemaVersion
├── championRevision nullable
├── riskPolicyVersion nullable
├── liveControl
├── safetyOverlay
├── readinessHashes
├── snapshotAt
└── snapshotHash
```

用于回答：

```text
incident发生时系统是什么状态
```

---

# 50. Reliability Process Metrics

可测：

```text
MTTD
MTTA
MTTR
mitigation start time
postmortem completion age
follow-up overdue count
```

样本不足：

```text
INSUFFICIENT_SAMPLE
```

不要输出误导性平均数。

不做 operator performance ranking。

---

# 51. Capacity Observability

至少：

```text
DB connection pool
DB latency/errors
DB size
disk
WAL volume/archive lag
heap
GC pause
threads
CPU
worker queue depth
file descriptor pressure if available
```

容量策略只：

```text
measure
alert
trend
```

不自动扩容或 kill process。

---

# 52. Research Isolation

至少观察：

```text
research queue depth
research worker saturation
AI provider latency
research DB timeout
live worker starvation
```

如果 Research 影响 Live：

```text
pause/restrict Research first
```

而不是默认限制 Live。

---

# 53. Reason Classification

统一：

```text
BUSINESS_EXPECTED
SAFETY_RESTRICTION
OPERATIONAL_DEGRADED
SYSTEM_ERROR
```

例如：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
PROFIT_NOT_ELIGIBLE
```

属于正常业务，不计系统 error rate。

---

# 54. HTTP Semantics

```text
401 = unauthenticated
403 = authorization deny
409 = stale/concurrency business conflict
4xx validation = client/business input
5xx = server/system failure
```

SLO error rate不能把所有 4xx都算 failure。

---

# 55. Low-Traffic Semantics

Ratio SLI必须有：

```text
minimumSampleCount
```

不足：

```text
INDETERMINATE
```

Market fixed-period场景更适合：

```text
AGE/FRESHNESS
```

而不是纯 ratio。

---

# 56. Notification Port

```text
NotificationPort
```

可实现：

```text
LOG
EMAIL
WEBHOOK
```

不强制全部。

Notification failure：

```text
does not delete alert/incident
```

Webhook如实现：

```text
HTTPS
allowlisted endpoint
SecretRef
bounded retries
safe payload
```

---

# 57. Notification Payload

最多：

```text
incident id
severity
safe summary
runbook link
dashboard link
```

不能含：

```text
secret
raw account payload
full stack
signed exchange request
```

---

# 58. RBAC

向 12A 增加：

```text
OBSERVABILITY_READ
OBSERVABILITY_MANAGE
ALERT_ACKNOWLEDGE
ALERT_SILENCE
INCIDENT_CREATE
INCIDENT_ACKNOWLEDGE
INCIDENT_MANAGE
INCIDENT_RESOLVE
INCIDENT_CLOSE
POSTMORTEM_CREATE
POSTMORTEM_APPROVE
SLO_READ
SLO_MANAGE
DASHBOARD_READ
```

Human-only至少：

```text
HIGH/CRITICAL ALERT_SILENCE
production-sensitive INCIDENT_RESOLVE
INCIDENT_CLOSE
POSTMORTEM_APPROVE
SLO_MANAGE
```

---

# 59. Persistence

建议：

```text
slo_definition
slo_evaluation
alert_event
alert_silence
incident
incident_alert_link
incident_timeline_entry
incident_evidence_ref
incident_evidence_snapshot
incident_resolution_record
incident_postmortem
postmortem_action
dashboard_definition_metadata
observability_audit
```

不把：

```text
raw metric samples
ordinary logs
traces
```

写业务 PostgreSQL。

---

# 60. Idempotency / Concurrency

SLO evaluation key：

```text
sloId + version + windowStart + windowEnd
```

Alert evaluation：

```text
ruleId + version + evaluation slot
```

Incident creation：

```text
dedup semantic key + active incident
```

Incident governance mutation：

```text
rowVersion / optimistic locking
```

Timeline：

```text
append-only
```

---

# 61. Observability Audit

至少记录：

```text
ALERT_ACKNOWLEDGED
ALERT_SILENCED
ALERT_SILENCE_CANCELLED
INCIDENT_CREATED
INCIDENT_ACKNOWLEDGED
INCIDENT_COMMANDER_ASSIGNED
INCIDENT_SEVERITY_CHANGED
INCIDENT_EVIDENCE_ADDED
INCIDENT_RESOLVED
INCIDENT_REOPENED
INCIDENT_CLOSED
POSTMORTEM_CREATED
POSTMORTEM_APPROVED
SLO_VERSION_ACTIVATED
ALERT_RULE_VERSION_ACTIVATED
```

Actor使用 12A `AuditActorSnapshot`。

---

# 62. System Actors

```text
SYSTEM_OBSERVABILITY_ALERT
SYSTEM_INCIDENT_DETECTOR
SYSTEM_OPERATIONAL_SAFETY
```

都是显式 capability actor。

不是万能 SYSTEM。

---

# 63. API

建议：

```text
GetOperationalStatusQuery
GetHealthSummaryQuery
GetMetricCatalogQuery
GetSloDefinitionsQuery
GetSloEvaluationsQuery

ListActiveAlertsQuery
GetAlertEventQuery
AcknowledgeAlertCommand
CreateAlertSilenceCommand
CancelAlertSilenceCommand

ListIncidentsQuery
GetIncidentQuery
CreateIncidentCommand
AcknowledgeIncidentCommand
AssignIncidentCommanderCommand
ChangeIncidentSeverityCommand
AddIncidentEvidenceCommand
MarkIncidentRecoveryInProgressCommand
ResolveIncidentCommand
CloseIncidentCommand

GetIncidentPostmortemQuery
CreateIncidentPostmortemCommand
SubmitPostmortemForReviewCommand
ApprovePostmortemCommand
UpdatePostmortemActionCommand

GetDashboardMetadataQuery
```

业务 API 不返回：

```text
all raw time series
```

原始指标由监控系统负责。


---

# 64. Frontend

新增：

```text
System / Operations Overview
System / Alerts
System / Incidents
System / SLO
System / Health
System / Postmortems
```

Operations Overview：

```text
LiveTradingControl
Safety Overlay
Market Ready
Account Ready
Private Stream
Unknown Orders
Risk Snapshot
Open SEV1/SEV2
DB Health
Backup Age
DR Readiness
```

Alert Page：

```text
rule
severity
state
startedAt
duration
runbook
linked incident
```

Incident Page：

```text
severity
status
timeline
commander
source alerts
restrictions
evidence
recovery readiness
postmortem
```

必须高可见显示：

```text
Incident Resolved
but Restriction Still Latched
```

永久禁止：

```text
Resolve Incident + Enable Live
```

单按钮。

---

# 65. SLO UI

展示：

```text
definition version
SLI
target
window
current value
status
error budget
burn rate
history
```

Missing data：

```text
INDETERMINATE
```

不能显示绿色。

历史版本必须可查看。

---

# 66. Postmortem UI

支持：

```text
Draft
In Review
Approved
Follow-up Actions
```

AI draft必须：

```text
AI-DRAFT
```

正式 approval仍 HUMAN。

---

# 67. SSE

可推送：

```text
OperationalStatusUpdated
AlertStateChanged
IncidentUpdated
IncidentTimelineEntryAdded
SloEvaluationUpdated
```

SSE 只是 projection。

刷新后走 Query API。

---

# 68. Health Endpoint Security

匿名最多：

```text
simple liveness
```

Detailed health：

```text
authenticated operator / internal network
```

Prometheus endpoint：

```text
network/auth protected
```

不得公网匿名暴露。

---

# 69. Metrics Backend Failure

如果 Prometheus/外部 metrics backend故障：

```text
core business continues
basic status still works
SLO evaluation may become INDETERMINATE
observability health becomes DEGRADED
```

不得：

```text
metrics backend down
→ automatically enable/disable Live
```

---

# 70. Log / Trace Backend Failure

普通 log/trace backend失败：

```text
must not stop Live core
```

但：

```text
required Audit persistence
```

仍按 12A fail-closed规则。

---

# 71. Monitoring Blindness

定义高优先级 condition：

```text
OBSERVABILITY_BLINDNESS
```

包括：

```text
critical alert evaluator stopped
critical source metric missing
metrics collector failure
time source invalid
notification path broken for required route
```

Blindness本身：

```text
does not automatically mean all Live must halt
```

由 affected business readiness rule决定。

---

# 72. Self-Observability

至少：

```text
qsp_observability_metric_collection_errors_total
qsp_observability_alert_evaluation_errors_total
qsp_observability_notification_failures_total
qsp_observability_incident_persistence_failures_total
```

---

# 73. Time Semantics

全部：

```text
Instant / UTC
QspClock
```

Latency必须区分：

```text
event time
processing time
```

若出现负值：

```text
do not clamp silently
```

标：

```text
INVALID / CLOCK_SKEW
```

---

# 74. Typed Measurements

必要时：

```text
VALID
INVALID
UNAVAILABLE
```

SLO/API不得把：

```text
NaN
Infinity
```

直接当普通 JSON number。

---

# 75. Clock Health

生产必须观察：

```text
exchange time skew
system clock sync indicator if available
```

超过阈值：

```text
Alert
```

可按 10D policy：

```text
ENTRY_BLOCK / EXECUTION_HALT
```

阈值配置化。

---

# 76. Database Observability

至少：

```text
availability
connection pool active/max
pending acquire
acquire latency
transaction latency
deadlocks
timeouts
constraint violations
DB size
disk
WAL volume
WAL archive lag
```

错误分类：

```text
CONNECTION
TIMEOUT
DEADLOCK
CONSTRAINT
SERIALIZATION
OTHER
```

Idempotency duplicate constraint不一定是系统错误。

---

# 77. Business Rejection Classification

统一：

```text
BUSINESS_EXPECTED
SAFETY_RESTRICTION
OPERATIONAL_DEGRADED
SYSTEM_ERROR
```

例如：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
PROFIT_NOT_ELIGIBLE
```

是 `BUSINESS_EXPECTED`。

不能把正常 HOLD/Reject计入系统 failure rate。

---

# 78. Required Metric Catalog v1

至少实现：

## Market

```text
qsp_market_stream_state
qsp_market_kline_delay_seconds
qsp_market_kline_processing_seconds
qsp_market_gap_count
qsp_market_backfill_total{result}
qsp_market_reconnect_total{result}
```

## Strategy / Signal

```text
qsp_strategy_evaluation_total{status,mode}
qsp_strategy_evaluation_duration_seconds{mode}
qsp_strategy_evaluation_backlog
qsp_strategy_oldest_pending_seconds
qsp_signal_calculation_total{status}
qsp_signal_edge_total{edge,mode}
```

## Trading

```text
qsp_trading_intents_total{action,result}
qsp_trading_eligibility_total{action,result_group}
qsp_trading_orders_total{status,side,mode}
qsp_trading_unknown_orders
qsp_trading_oldest_unknown_order_seconds
qsp_trading_execution_duration_seconds{exchange,side}
qsp_trading_order_recovery_total{result}
qsp_trading_order_recovery_duration_seconds
```

## Account / Reconciliation

```text
qsp_account_private_stream_state
qsp_account_private_event_age_seconds
qsp_account_reconciliation_total{result}
qsp_account_reconciliation_duration_seconds
qsp_account_reconciliation_age_seconds
qsp_account_reconciliation_findings{severity}
```

## Portfolio / Risk

```text
qsp_portfolio_active_positions
qsp_portfolio_pending_entries
qsp_portfolio_capital_utilization
qsp_portfolio_accounting_invariant_violations_total

qsp_live_risk_snapshot_age_seconds
qsp_live_risk_snapshot_status
qsp_live_risk_breaches_total{type}
qsp_live_risk_active_breaches{type}
qsp_live_risk_warning_total{type}
qsp_live_risk_entry_block_active
```

不要把精确敏感账户余额大规模暴露到通用 metrics backend。

## Live Operations

```text
qsp_live_control_state
qsp_live_safety_overlay_state
qsp_live_restriction_causes{source,severity}
qsp_live_incidents_open{severity}
```

## Research

```text
qsp_research_runs_total{status,autonomy}
qsp_research_tasks_total{type,status}
qsp_research_queue_depth{type}
qsp_research_ai_invocations_total{result}
qsp_research_boundary_denied_total{reason}
```

## Security

```text
qsp_security_authentication_total{result,mode}
qsp_security_authorization_total{result,permission_group}
qsp_security_credential_health_total{type,status}
qsp_security_secret_provider_total{provider,result}
```

## Backup / DR

```text
qsp_backup_runs_total{mode,status}
qsp_backup_age_seconds
qsp_backup_validation_total{status}
qsp_wal_archive_lag_seconds
qsp_dr_drills_total{result}
qsp_dr_drill_duration_seconds
```

## JVM / Process

至少复用：

```text
JVM memory
GC
threads
process CPU
HikariCP
system CPU if available
disk free if available
```

---

# 79. Required SLO Catalog v1

生产至少有：

```text
Market Data Freshness SLO
Closed Kline Processing SLO
Strategy Evaluation Latency SLO
Unknown Order Resolution SLO
Private Stream Availability SLO
Account Reconciliation Freshness SLO
Risk Snapshot Freshness SLO
Database Availability SLO
Operator API Availability SLO
Backup Freshness SLO
DR Drill Recency Objective
```

具体 target：

```text
configuration
```

不是文档 magic number。

---

# 80. SLO Error Budget Policy

V1只：

```text
measure
report
alert
```

不自动：

```text
block deployment
disable Live
change Risk
```

未来 12E 可消费 SLO/error budget 作为 release evidence。

---

# 81. Alert Rule Validation

启动时必须验证：

```text
source exists
threshold type compatible
duration valid
severity valid
missing-data policy present
restriction mapping valid
critical runbook exists
```

Critical rule非法：

```text
production warning/fail per policy
```

---

# 82. Notification Escalation

可定义：

```text
no acknowledgment within configured duration
→ notify next target
```

绝不：

```text
auto acknowledge
```

---

# 83. Incident Process SLI

可定义：

```text
SEV1 acknowledge age
SEV2 acknowledge age
mitigation start age
resolution age
postmortem completion age
```

仅是 process objective。

不产生授权。

---

# 84. Maintenance vs Silence

正式：

```text
Maintenance = operational control context (10D)
Silence = notification suppression (12D)
```

二者不能互相自动创建。

---

# 85. Change Correlation

Incident 可关联：

```text
deployment revision
config change
role change
risk policy change
strategy promotion
credential rotation
```

但：

```text
correlation ≠ causation
```

UI只显示“recent related change evidence”。

---

# 86. Observability Retention

```text
ObservabilityRetentionPolicy
```

分类：

```text
HIGH_RESOLUTION_SHORT
STANDARD
LONG_TERM_ROLLUP
AUDIT_REFERENCE
```

Incident/Postmortem：

```text
no hard delete V1
```

AlertEvent可归档，但 active/incident-linked必须保留。

---

# 87. Postmortem Closure

Incident `CLOSED` 前至少：

```text
RESOLVED
required Postmortem completed per severity policy
follow-up actions recorded
```

Follow-up action可在 incident close后继续执行。

---

# 88. Production Acceptance Integration

10F 增加检查：

```text
critical alert catalog valid
critical runbooks present
metrics endpoint protected
detailed health protected
notification route configured if required
no active SEV1/SEV2
no unresolved critical alert
OBSERVABILITY_BLINDNESS absent
required SLO definitions active
```

首次 launch 缺长期历史可：

```text
INDETERMINATE history
```

但：

```text
collection working
rules valid
alerts testable
notification tested
```

必须通过。

---

# 89. Observability Drill

推荐 pre-production：

```text
inject UNKNOWN order fixture
→ direct detector observes UNKNOWN
→ alert fires
→ incident auto-created
→ restriction applied
→ operator acknowledges
→ reconciliation fixture resolves order
→ alert RECOVERED
→ incident still active
→ fresh recovery evidence collected
→ Human resolves
→ restriction remains latched
→ Human re-arms via 10D
```

验证：

```text
recovery != re-arm
```

---

# 90. Public Events

建议：

```text
AlertStateChangedEvent
IncidentOpenedEvent
IncidentAcknowledgedEvent
IncidentResolvedEvent
IncidentClosedEvent
SloEvaluationUpdatedEvent
```

任何消费者不得实现：

```text
IncidentResolvedEvent
→ EnableLive
```

---

# 91. Persistence Consistency

Incident governance transaction应保持：

```text
incident state
timeline entry
audit record
```

一致。

Notification：

```text
after commit / async
```

Safety-critical restriction：

```text
prefer durable restrictive action first
```

再补 incident/timeline。

---

# 92. Restart Recovery

应用重启后：

```text
active alerts restore/re-evaluate
open incidents remain open
silences retain expiry
restrictions remain from 10D source of truth
pending postmortems remain
```

历史 AlertEvent 不重写。

---

# 93. Performance

Observability不得成为 Live hot path阻塞点：

```text
metrics recording low-overhead
logs bounded
trace sampled + async export
notification async
no monitoring backend query inside trading transaction
incident queries paged
timeline paged
dashboard uses summary projection
alert evaluation bounded
SLO evaluation bounded
```

---

# 94. Configuration

建议：

```text
qsp.observability.enabled=true
qsp.observability.metrics.enabled=true
qsp.observability.tracing.enabled=true
qsp.observability.alerting.enabled=true
qsp.observability.incidents.enabled=true

qsp.observability.tracing.sample-rate=
qsp.observability.alert-evaluation.interval=
qsp.observability.slo-evaluation.interval=
qsp.observability.notification.enabled=
```

Production：

```text
OperationalSafetyDetector
```

不能整体关闭。

Tracing/SLO backend可 graceful degrade。

---

# 95. Implementation Tasks

## Task 1 — Correlation Context

统一：

```text
correlationId
requestId
causationId
traceId
spanId
```

并与 12A AuditContext兼容。

## Task 2 — Metric Catalog

实现：

```text
MetricCatalog
MetricDefinition
MetricLabelPolicy
cardinality validation
```

## Task 3 — Micrometer

补齐 Market / Strategy / Trading / Account / Portfolio / Risk / Research / Security / DR / JVM 指标。

## Task 4 — Structured Logging

实现：

```text
eventCode
reasonCode
safe fields
12B redaction
rate-limited repeated logs
```

## Task 5 — Tracing

覆盖：

```text
HTTP
events
exchange clients
reconciliation
strategy evaluation
research
backup/restore
```

## Task 6 — Health

实现：

```text
QspHealthIndicator
health summary
Actuator integration
```

明确区分 app vs Live readiness。

## Task 7 — SLI

实现：

```text
SLIDefinition
typed measurement
validity
minimum sample count
```

## Task 8 — SLO

实现：

```text
SLODefinition
SLOEvaluation
ErrorBudget
BurnRate
versioning
```

## Task 9 — Alert Engine

实现：

```text
AlertRule
validation
state machine
minimumDuration
missing data
dedup
recovery
```

## Task 10 — Alert Silence

实现：

```text
scope
expiry
RBAC
audit
```

## Task 11 — OperationalSafetyDetector

消费已有 domain/readiness facts。

不得复制 Trading/Risk semantics。

## Task 12 — 10D Integration

创建：

```text
OperationalRestrictionCause
```

reduce-only、latched、no auto-release。

## Task 13 — Incident Domain

实现：

```text
Incident
severity
status
source
timeline
evidence
revision
```

## Task 14 — Incident Detection

实现：

```text
automatic
manual
dedup
typed correlation
```

## Task 15 — Recovery Evidence

实现 fresh evidence + expiry。

## Task 16 — Resolution

实现：

```text
Human resolution
ResolutionPolicy
ResolutionRecord
no auto re-arm
```

## Task 17 — Postmortem

实现：

```text
draft/review/approve
actions
AI-draft boundary
```

## Task 18 — Notification

实现 `NotificationPort`，至少 LOG adapter；EMAIL/WEBHOOK可选但接口完整。

## Task 19 — Dashboards / Status

实现：

```text
OperationalStatusView
frontend overview
module dashboards
```

## Task 20 — RBAC

扩展 12A permissions与Human-only checks。

## Task 21 — Persistence

Flyway + jOOQ 实现第 59 节。

## Task 22 — Audit

实现 `ObservabilityAuditRecord`。

## Task 23 — Runbooks

生成第 45 节全部 runbook。

## Task 24 — Production Acceptance

为 10F 提供 observability evidence adapter。

## Task 25 — Tests

完成本规格所有 test/acceptance。

---

# 96. Required Tests

必须至少覆盖：

```text
Metric catalog deterministic hash
High-cardinality label rejection
Bounded symbol label
Secret sentinel absent from metrics/logs/traces
Structured event codes
Detailed health protection
App readiness != Live readiness
SLI/SLO version immutability
Historical SLO evaluation uses old target
Missing data -> INDETERMINATE
Error budget calculation
Zero denominator typed result

Alert minimum duration
Alert dedup
Alert recovery
Alert silence
Silence expiry
Critical silence Human-only
Alert rule versioning
Missing data policy
Critical runbook validation

Auto incident creation
Incident dedup
Unrelated incident separation
Timeline append-only
Severity change audit
Commander no extra permission
Incident snapshot immutable
Recovery evidence freshness
Stale evidence rejected
Human resolution
AI cannot resolve
Automation cannot resolve sensitive incident
Incident resolved does not re-arm
Alert recovered does not release restriction

Automatic restriction reduce-only
10D cause reuse
No async safety gap
No parallel safety engine
Unknown order direct detector
Reconciliation direct detector
Risk direct detector

Postmortem required SEV1/SEV2
Postmortem approval Human-only
Approved postmortem immutable
AI postmortem only draft
WONT_DO requires reason

Operational dashboard fields
No Resolve+EnableLive action
SLO UI missing data not green
Silence UI expiry
Runbook existence/content

Metrics backend outage
Log backend outage
Trace backend outage
Basic status without Prometheus
Monitoring blindness
Alert evaluator self-monitoring
Notification retry bounded
No pager storm

Business expected rejection not system error
HTTP 409 not 5xx
Low-traffic SLO sample validity
Negative latency not silently clamped
No NaN business JSON

Restart recovery
SLO evaluation idempotency
Alert evaluation idempotency
Incident revision optimistic locking
PostgreSQL persistence
Architecture boundaries
```

---

# 97. Architecture Tests

必须断言：

```text
observability cannot mutate StrategyDecision
observability cannot mutate Order/Fill
observability cannot mutate Portfolio/PnL
observability cannot approve Promotion
observability cannot enable Live
observability cannot activate RiskPolicy
observability cannot clear KillSwitch
observability cannot arm ProductionSideEffectGuard

IncidentResolvedEvent has no LiveEnable handler
AI has no incident-resolution authority
Research automation has no production incident governance
raw metric samples are not stored in business PostgreSQL
logs/traces are not authorization sources
OperationalSafetyDetector uses public facts/contracts only
Alert engine does not duplicate Order/Fill semantics
```

---

# 98. PostgreSQL Testcontainers

覆盖：

```text
alert event persistence
dedup
silence persistence/expiry
incident lifecycle
timeline append-only
incident revision concurrency
evidence refs
resolution records
postmortem lifecycle
postmortem immutability
SLO version refs
SLO evaluation idempotency
observability audit append-only
restart recovery
```

---

# 99. Production Runbook Acceptance

每个 critical Runbook至少回答：

```text
What does this alert mean?
What facts are authoritative?
What should operator inspect first?
What actions are safe?
What actions are forbidden?
Which Restriction is expected?
Which RecoveryEvidence is required?
When may Incident be resolved?
Why does resolution not re-arm Live?
```

---

# 100. Acceptance Criteria

完成后必须满足：

1. Metric ≠ Business State。
2. Health ≠ Live Readiness。
3. Live Readiness ≠ Live Enable。
4. SLI ≠ SLO。
5. SLO ≠ SLA。
6. Alert ≠ Incident。
7. Incident ≠ Kill Switch。
8. Incident Resolved ≠ Live Re-Armed。
9. Metric Recovery ≠ Root Cause Fixed。
10. No Alert ≠ Safe。
11. Dashboard Green ≠ Production Acceptance。
12. Log ≠ Audit。
13. Trace ≠ Business Evidence。
14. Error Budget ≠ Capital。
15. Observability不能改StrategyDecision。
16.不能改Order/Fill。
17.不能改Portfolio/PnL。
18.不能改StrategyVersion。
19.不能approve Promotion。
20.不能enable Live。
21.不能activate Risk。
22.不能clear Kill Switch。
23.不能arm Production Guard。
24. automatic response只reduce-only。
25. automatic response不恢复permission。
26. incident历史append-auditable。
27. metrics无高基数业务ID。
28. logs无Secret。
29. traces无Secret。
30. detailed health受保护。
31. SLI versioned。
32. SLO versioned。
33. target change不重写历史。
34. severity change可audit。
35. sensitive incident actions遵守RBAC。
36. PostgreSQL是Incident治理source of truth。
37. metrics backend不是business truth。
38. logs不是authorization truth。
39. CorrelationContext完成。
40. MetricCatalog完成。
41. MetricDefinition完成。
42. MetricLabelPolicy完成。
43. cardinality validation完成。
44. structured logging完成。
45. stable eventCode完成。
46.不靠message regex做业务逻辑。
47. TracePolicy完成。
48. no trace payload dump。
49. HealthIndicator完成。
50. app/Live readiness分离。
51. SLIDefinition完成。
52. typed measurements完成。
53. SLODefinition完成。
54. targets配置化。
55. SLOEvaluation完成。
56. missing data不PASS。
57. ErrorBudget完成。
58. BurnRate完成。
59. no NaN JSON。
60. AlertRule完成。
61. rule source/condition完整。
62.无arbitrary DSL。
63. minimum duration完成。
64. Alert state machine完成。
65. AlertEvent完成。
66. dedup完成。
67. missing-data policy完成。
68. AlertSilence完成。
69. silence不等于resolution。
70. critical silence Human-only。
71. required alert catalog完成。
72. direct OperationalSafetyDetector完成。
73. critical safety不完全依赖外部metrics backend。
74. 10D restriction复用。
75.无parallel Kill Switch。
76. restriction latched。
77. no auto release。
78. Incident domain完成。
79. IncidentType完整。
80. severity完整。
81. severity policy versioned。
82. Incident lifecycle完整。
83. RESOLVED不等于Re-arm。
84. Cause typed。
85. UNKNOWN/SUSPECTED/CONFIRMED语义正确。
86. Timeline append-only。
87. auto Incident只OPEN。
88. typed correlation完成。
89. recovery evidence完成。
90. evidence freshness完成。
91. stale evidence不能resolve。
92. Human resolution完成。
93. IncidentResolutionRecord immutable。
94. reopen policy完成。
95. Commander不授额外权限。
96. Postmortem完成。
97. SEV1/2 postmortem默认required。
98. postmortem blameless。
99. AI postmortem仅draft。
100. PostmortemAction完成。
101. WONT_DO有reason。
102. Runbook模型完成。
103. mandatory runbooks全部生成。
104. Unknown Order runbook完整。
105. Operational dashboards完成。
106. operations overview完整。
107. OperationalStatusView完成。
108. overall state只是projection。
109. IncidentEvidenceSnapshot完成。
110. reliability process metrics完成。
111.样本不足typed。
112.不做operator ranking。
113. capacity metrics完成。
114.不自动扩容/kill。
115. research isolation metrics完成。
116. research影响Live时优先限制research。
117. rejection classification完成。
118. expected rejection不算system error。
119. HTTP 4xx/5xx语义正确。
120. low traffic SLO validity完成。
121. NotificationPort完成。
122. notification failure不丢Incident。
123. webhook安全约束完成。
124. notification payload安全。
125. RBAC permissions完成。
126. Human-only rules完成。
127. AI不能resolve/critical silence。
128. persistence tables完成。
129. raw metrics不写业务DB。
130.普通logs不写PostgreSQL。
131. traces不写PostgreSQL。
132. SLO/Alert/Incident idempotency完成。
133. Incident concurrency完成。
134. Audit完成。
135. System actors显式。
136. Public API完成。
137. frontend完成。
138. SSE只projection。
139. health/prometheus endpoint受保护。
140. metrics backend failure core继续。
141. log backend failure core继续。
142. trace backend failure core继续。
143. Monitoring Blindness完成。
144. self-observability metrics完成。
145. time semantics UTC/QspClock。
146. negative latency不silent clamp。
147. clock skew alert完成。
148. DB metrics/error classification完成。
149. required metric catalog完成。
150. required SLI catalog完成。
151. required SLO catalog完成。
152. SLO error budget无自动production side effect。
153. alert validation完成。
154. no auto acknowledge。
155. process SLI完成。
156. silence与maintenance分离。
157. change correlation不冒充cause。
158. retention policy完成。
159. Incident no hard delete。
160. Postmortem long-lived。
161. transaction/timeline/audit一致。
162. restart recovery完成。
163. performance不阻塞Live hot path。
164. metrics无network call/update。
165. trace async export。
166. notification after commit。
167. config完成。
168. production safety detector不能disable。
169. Production Acceptance integration完成。
170. Observability drill完成。
171. Metric/Cardinality tests通过。
172. Secret sentinel metrics/logs/traces tests通过。
173. Health security tests通过。
174. SLI/SLO version tests通过。
175. Missing data tests通过。
176. Alert state/dedup/silence tests通过。
177. Incident lifecycle/dedup tests通过。
178. Restriction integration tests通过。
179. No auto-release/re-arm tests通过。
180. Recovery evidence tests通过。
181. AI/Automation boundary tests通过。
182. Timeline append-only tests通过。
183. Severity tests通过。
184. Commander RBAC test通过。
185. Snapshot tests通过。
186. Postmortem tests通过。
187. Runbook validation tests通过。
188. Frontend no Resolve+Live test通过。
189. Dashboard tests通过。
190. Backend outage degradation tests通过。
191. Safety detector direct-facts tests通过。
192. Duplicate event tests通过。
193. No IncidentResolved→LiveEnable architecture test通过。
194. Error budget no production action test通过。
195. Backup/Credential/AI integration alerts tests通过。
196. Clock/typed measurement tests通过。
197. Idempotency/concurrency tests通过。
198. Monitoring Blindness tests通过。
199. Notification bounded retry tests通过。
200. Business rejection classification tests通过。
201. Low-traffic SLO tests通过。
202. Architecture Tests通过。
203. PostgreSQL Testcontainers Tests通过。
204. Restart recovery tests通过。
205. Performance/overhead tests通过。
206. `mvn test`通过。
207. `mvn verify`通过。

---

# 101. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Observability:
- metrics:
- logs:
- traces:
- health:
- correlation:

Metric Catalog:
- definitions:
- labels:
- cardinality guards:
- required metrics:

SLI:
- definitions:
- typed measurements:
- freshness:
- latency:
- availability:
- backlog:
- correctness:
- capacity:

SLO:
- definitions:
- versioning:
- targets:
- evaluations:
- error budget:
- burn rate:
- missing-data semantics:

Alerting:
- rule catalog:
- state machine:
- dedup:
- flapping:
- silence:
- notifications:
- direct safety detector:

Incident:
- types:
- severity:
- lifecycle:
- dedup:
- timeline:
- evidence:
- commander:
- hashes:

Restriction Integration:
- 10D cause:
- reduce-only:
- immediate safety:
- latch:
- no auto release:
- no auto re-arm:

Resolution:
- required evidence:
- freshness:
- Human resolution:
- resolution record:
- reopen:

Postmortem:
- lifecycle:
- actions:
- approval:
- AI draft boundary:

Dashboards:
- operations:
- market:
- trading:
- account:
- risk:
- database:
- research:
- security:
- backup/dr:

Runbooks:
- OBSERVABILITY-ALERT-RESPONSE.md
- INCIDENT-RESPONSE.md
- LIVE-EXECUTION-INCIDENT.md
- MARKET-DATA-INCIDENT.md
- ACCOUNT-RECONCILIATION-INCIDENT.md
- UNKNOWN-ORDER-INCIDENT.md
- DATABASE-CAPACITY-INCIDENT.md

RBAC:
- permissions:
- human-only controls:
- AI/Automation boundaries:

Persistence:
- ...

Frontend:
- ...

Self-Monitoring:
- blindness:
- evaluator failures:
- notification failures:
- backend outages:

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- vendor-specific APM backend
- custom time-series storage
- automatic root-cause AI
- automatic remediation
- automatic Live re-enable
- automatic deployment rollback
- automatic scaling
- full paging product
- SIEM integration
- advanced anomaly detection
- arbitrary alert DSL
- full error-budget release governance

TODO:
- ...

Blockers:
- ...
```

---

# 102. Final Constraint

QSP Observability 必须始终遵循：

```text
authoritative domain/runtime facts
→ safe Metrics / Logs / Traces / Health
→ typed SLI
→ versioned SLO
→ Alert evaluation
→ AlertEvent
→ Incident
→ optional reduce-only Restriction
→ Human response
→ fresh RecoveryEvidence
→ Incident Resolution
→ separate Re-arm
→ Postmortem
```

Safety-critical chain：

```text
critical existing business state
→ direct OperationalSafetyDetector
→ 10D OperationalRestrictionCause
→ Alert / Incident / Notification
```

而不是：

```text
critical fact
→ wait for external Prometheus scrape
→ maybe later react
```

绝不：

```text
Dashboard Green
→ Enable Live
```

绝不：

```text
Alert RECOVERED
→ Clear Kill Switch
```

绝不：

```text
Incident RESOLVED
→ Arm Production Guard
```

绝不：

```text
SLO PASS
→ Bypass Production Acceptance
```

绝不：

```text
Metrics Missing
→ PASS
```

绝不：

```text
UNKNOWN Order Alert
→ Blind Retry
```

绝不：

```text
AI Postmortem Says Root Cause
→ CONFIRMED
```

绝不：

```text
Alert Silence
→ Hide Restriction
```

绝不：

```text
On-call Assignment
→ Grant RBAC
```

绝不：

```text
Logs / Traces
→ Authorization Source
```

绝不：

```text
Business Expected Rejection
→ System Failure
```

必须始终成立：

```text
Metric
= bounded operational measurement

SLI
= versioned indicator definition

SLO
= internal reliability objective

Alert
= observed condition requiring attention

Incident
= governed operational episode

OperationalRestrictionCause
= durable reduce-only safety control

RecoveryEvidence
= fresh proof that required conditions recovered

IncidentResolution
= Human-governed end of active incident impact

Re-arm
= separate 10D governance action

Postmortem
= evidence-based learning record

Audit
= actor/governance history

Dashboard
= projection only

LiveReadiness / Risk / TradeEligibility
= independent business safety gates
```

只有当 QSP 能明确回答：

```text
当前 Market Kline 多旧？
Closed Kline processing latency是多少？
Strategy evaluation是否积压？
有没有 UNKNOWN Order？
最老 UNKNOWN Order多久？
Private Stream是否健康？
最近一次 consistent reconciliation什么时候？
Risk Snapshot是否新鲜？
DB pool / disk / WAL是否接近容量边界？
Backup和DR Drill是否过期？
哪些 SLO breach？
哪些是 INDETERMINATE？
有哪些 HIGH/CRITICAL Alert？
它们关联哪个 Incident？
谁 Acknowledge？
系统因此加了什么 Restriction？
Alert恢复后为什么 Restriction仍在？
Resolve Incident需要哪些 fresh evidence？
为什么 Incident Resolved后仍然不能自动 Live？
Postmortem Cause 是 CONFIRMED、SUSPECTED 还是 UNKNOWN？
有哪些 Follow-up Action？
Observability backend故障时为什么核心交易事实仍正确？
Critical safety为什么不完全依赖外部 metrics backend？
```

QSP 才具备真实生产量化平台需要的可观测性、可靠性目标和事故响应治理基础。
