# QSP-14O Frontend Interaction State 与 Realtime Resilience Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Frontend Interaction State / Async State / Command Lifecycle / Realtime Resync / Concurrency / Error Semantics / Notification / Dirty Form / Browser Lifecycle Governance  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Vue Router / Element Plus / Apache ECharts / Vitest / Playwright  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Applies To**: QSP Operator Console 全部 Workspace  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`
> - `QSP-14C-Market-Signal与Strategy-Monitoring-Workspace-v1.0.md`
> - `QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`
> - `QSP-14F-Strategy-Promotion与Champion-Governance-Workspace-v1.0.md`
> - `QSP-14G-Research-Backtest-Experiment与Shadow-Workspace-v1.0.md`
> - `QSP-14H-AI-Research与Evolution-Workbench-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md`
> - `QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md`
> - `QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md`
> - `QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md`

---

# 1. Objective

到 14N 为止，QSP Operator Console 已经拥有大量生产级页面：

```text
Overview
Market
Trading
Strategy
Research
Operations
Governance
System
Release
Acceptance
Diagnostics
```

这些页面共享大量看似“只是前端”的问题：

```text
接口第一次加载是什么状态？
没有数据和加载失败怎么区分？
旧数据仍然可见时发生刷新失败应该怎么办？
SSE连着是不是就代表当前状态已经同步？
浏览器Tab休眠十分钟以后回来还能相信旧页面吗？
用户双击按钮会不会提交两次？
HTTP timeout后要不要重试？
409 stale revision以后怎样避免覆盖别人刚做的变更？
202 ACCEPTED是不是等于动作成功？
某个后台Job仍在PENDING时Toast该显示什么？
页面跳转以后旧请求晚回来会不会覆盖新页面？
SSE乱序事件会不会把新状态回滚成旧状态？
权限在当前Dialog打开期间被撤销怎么办？
Command结果UNKNOWN时还能不能再点一次？
浏览器Back会不会重新提交POST？
多个Tab同时操作同一对象如何显示冲突？
某个页面是否可以自己“乐观地”把Live改成ENABLED？
```

如果每个 Workspace 各自实现，必然出现：

```text
Trading页面把timeout当失败
Release页面把timeout当未知
Config页面自动重试POST
Risk页面不自动重试
SSE页面A按event patch
SSE页面B整页refetch
页面C用updatedAt防乱序
页面D没有revision
```

这会直接破坏 QSP 已经建立的幂等、并发、恢复和生产治理。

因此本规格建立一个全前端统一交互状态模型：

```text
Route Enter
→ Permission Context
→ Query Request
→ Async State
→ Authoritative Snapshot
→ Realtime Subscription
→ Revision-aware Update
→ User Command
→ Local Validation
→ Confirmation
→ Idempotent Submission
→ Command Tracking
→ Authoritative Result
→ Snapshot Reconciliation
```

核心原则：

> **Frontend 可以改善交互，但不能自行创造业务真相。所有“成功、失败、未知、冲突、陈旧、实时同步、权限、命令完成”语义必须由统一状态机和后端权威共同决定。**

---

# 2. Fundamental Separation

必须永久成立：

```text
INITIAL
≠ LOADING

LOADING
≠ EMPTY

EMPTY
≠ ERROR

ERROR
≠ UNKNOWN

ERROR
≠ STALE

STALE
≠ FAILED

UNKNOWN
≠ FAILED

INDETERMINATE
≠ ERROR

UNAUTHORIZED
≠ NOT_FOUND

DISABLED
≠ UNAUTHORIZED

READ_ONLY
≠ HIDDEN

HTTP 200
≠ Business Completed

HTTP 202
≠ Business Succeeded

HTTP Timeout
≠ Server Did Nothing

Network Error
≠ Business Failure

Command Submitted
≠ Command Accepted

Command Accepted
≠ Command Completed

Command Completed
≠ Desired State Verified

Toast Success
≠ Durable Success Evidence

Optimistic UI
≠ Authoritative State

Local Validation
≠ Backend Validation

Frontend Permission
≠ Backend Authorization

Confirmation Dialog
≠ Approval Workflow

Double-Click Prevention
≠ Idempotency

Request ID
≠ Idempotency Key

ETag
≠ Idempotency Key

Revision
≠ Timestamp

updatedAt
≠ Revision

SSE Connected
≠ State Synchronized

SSE Disconnected
≠ Backend Unhealthy

SSE Event Received
≠ Snapshot Current

SSE Event Order
≠ Business Revision Order

Browser Online
≠ API Reachable

API Reachable
≠ Dependency Healthy

Tab Visible
≠ Data Fresh

Route Loaded
≠ Data Ready

Skeleton Finished
≠ Snapshot Fresh

Refresh
≠ Mutation

Retry
≠ Re-submit New Logical Command

Retry Transport
≠ Retry Business Command

Browser Back
≠ Re-execute POST

Route Query State
≠ Business Authority

Local Draft
≠ Persisted Draft

Dirty Form
≠ Server Changed

Server Conflict
≠ Local Dirty State

Notification
≠ Incident

Toast
≠ Audit

Client Cache
≠ Source Of Truth
```

---

# 3. Core Frontend Authority Boundary

必须永久成立：

```text
Backend Authoritative State
→ Typed API DTO
→ Adapter
→ Projection / Store
→ View
→ User Intent
→ Typed Command Request
→ Backend Authorization / Validation / Concurrency / Idempotency
→ New Authoritative State
```

Frontend不得反向变成：

```text
View State
→ Business Authority
```

---

# 4. Core Invariants

必须永久成立：

```text
frontend
must not synthesize authoritative business state

frontend
must not mark production command successful from button click alone

frontend
must not turn HTTP timeout into automatic FAIL

frontend
must not blindly retry state-changing command with new Idempotency-Key

frontend
must not generate a second logical command while first outcome is UNKNOWN

frontend
must not overwrite higher subjectRevision with lower subjectRevision

frontend
must not use event arrival order as authority

frontend
must not assume SSE reconnect means synchronized

frontend
must REST-resync after realtime uncertainty

frontend
must invalidate stale permissions before sensitive mutation

frontend
must preserve Idempotency-Key for same logical retry

frontend
must generate new Idempotency-Key only for a new logical action

frontend
must propagate expectedRevision / If-Match where required

frontend
must treat 409/412 as conflict rather than generic failure

frontend
must cancel or ignore obsolete route requests

frontend
must not let obsolete response overwrite current route state

frontend
must mark prior data STALE when refresh fails

frontend
must distinguish no-data from load-failure

frontend
must not show unknown/stale/indeterminate as green

frontend
must not store secrets in browser persistence

frontend
must not encode mutation in URL

frontend
must not depend on browser time for authoritative freshness

frontend
must not autosave production-sensitive configuration unless formal spec says so

frontend
must not use optimistic update for irreversible/production-critical state

frontend
must not treat Toast as sole durable command result

frontend
must not hide important failure behind transient notification

page reload
must not repeat command automatically

browser back/forward
must not repeat command automatically

multi-tab behavior
must tolerate concurrent mutation and stale revisions

all production-sensitive actions
must perform final capability/revision refresh when required
```

---

# 5. Scope

本规格定义：

```text
Async Page State
Resource Query State
Snapshot Metadata
Freshness
Staleness
Error Normalization
Authorization State
Command Lifecycle
Idempotency-Key Lifecycle
Optimistic Concurrency
Unknown Outcome Handling
Realtime Connection State
SSE Event Processing
Revision / Sequence Handling
Resync
Browser Visibility Lifecycle
Online / Offline Semantics
Route Request Lifecycle
Dirty Forms
Persisted Draft Boundaries
Notifications / Toasts
Global Activity / Command Tracking
Multi-Tab Concurrency
URL / Query State
Frontend Persistence Policy
Cancellation / AbortController
Common Stores
Common Components
Testing
Traceability
Acceptance Criteria
```

---

# 6. Non-Goals

V1 不实现：

```text
offline-first trading
offline mutation queue
service-worker command replay
PWA background trading
browser-side transaction log
browser-side source-of-truth cache
generic GraphQL client
generic event-sourcing frontend
full CQRS client framework
browser cross-tab distributed lock
optimistic production command execution
automatic conflict merge for governance forms
automatic POST retry middleware
generic "retry everything"
```

---

# 7. Frontend State Layers

必须分成至少四层：

```text
Transport State
Query State
Business State
Command State
```

---

# 8. Transport State

表示：

```text
API connectivity
SSE connectivity
browser online hint
```

不表示业务状态。

---

# 9. Query State

表示某次读取：

```text
initial
loading
ready
stale
error
unauthorized
not found
```

---

# 10. Business State

来自 DTO：

例如：

```text
OrderStatus
LiveTradingControl
ClockHealth
IntegrityFindingState
DeploymentState
```

---

# 11. Command State

表示用户发起动作：

```text
validating
confirming
submitting
accepted
pending
succeeded
failed
unknown
conflict
```

---

# 12. Do Not Collapse Layers

禁止：

```text
SSE disconnected
→ Order FAILED
```

或：

```text
Query ERROR
→ Live DISABLED
```

---

# 13. Canonical Async View State

统一定义：

```ts
export type AsyncViewState =
  | 'INITIAL'
  | 'LOADING'
  | 'READY'
  | 'EMPTY'
  | 'STALE'
  | 'ERROR'
  | 'UNAUTHORIZED'
  | 'NOT_FOUND'
  | 'INDETERMINATE';
```

---

# 14. INITIAL

定义：

```text
request not yet started
```

---

# 15. LOADING

定义：

```text
initial authoritative request in progress
and no prior usable snapshot
```

---

# 16. READY

定义：

```text
authoritative response available
and freshness policy currently satisfied
```

---

# 17. EMPTY

定义：

```text
authoritative response successfully loaded
but result set/resource content is legitimately empty
```

---

# 18. STALE

定义：

```text
prior usable data exists
but freshness can no longer be guaranteed
```

---

# 19. ERROR

定义：

```text
current read attempt failed
and no more specific auth/not-found/indeterminate state applies
```

---

# 20. UNAUTHORIZED

表示：

```text
authenticated actor lacks read permission
```

403语义。

---

# 21. NOT_FOUND

表示：

```text
resource does not exist / not visible under formal contract
```

404语义。

---

# 22. INDETERMINATE

用于：

```text
system cannot establish authoritative read status
```

不能作为 generic catch-all error。

---

# 23. Prior Data + Refresh Error

必须：

```text
retain prior snapshot
→ mark STALE
→ show refresh error
```

禁止：

```text
clear table to empty
```

---

# 24. No Prior Data + Error

状态：

```text
ERROR
```

---

# 25. No Prior Data + 403

```text
UNAUTHORIZED
```

---

# 26. No Prior Data + 404

```text
NOT_FOUND
```

---

# 27. Empty Result

只能在：

```text
successful authoritative response
```

后显示。

---

# 28. Skeleton

只用于：

```text
LOADING
```

不应该覆盖已有 STALE data。

---

# 29. Long Loading

超过 UI policy：

显示：

```text
Still loading...
request correlation/support info if available
```

不自动判定失败。

---

# 30. Snapshot Metadata

所有安全敏感/运营数据推荐统一：

```ts
interface SnapshotMeta {
  observedAt?: string;
  asOf?: string;
  subjectRevision?: string;
  snapshotRevision?: string;
  source?: string;
  freshness?: 'FRESH' | 'STALE' | 'UNKNOWN';
  requestId?: string;
  correlationId?: string;
}
```

实际字段以 API canonical DTO为准。

---

# 31. Revision Type

禁止前端假设 revision一定是：

```text
number
```

可用 opaque：

```text
string
```

---

# 32. Timestamp Is Not Revision

不得：

```text
if incoming.updatedAt > current.updatedAt
```

替代正式 revision。

---

# 33. Freshness

由：

```text
backend metadata / frontend transport freshness policy
```

共同展示。

业务 freshness authority仍 backend。

---

# 34. Browser Time

只能用于：

```text
relative display approximation
```

正式 stale判定如果依赖时间：

使用 server-provided expiration / policy。

---

# 35. Global API Connectivity

统一：

```ts
type ApiConnectivityState =
  | 'UNKNOWN'
  | 'ONLINE'
  | 'DEGRADED'
  | 'OFFLINE';
```

---

# 36. Browser `navigator.onLine`

只作为：

```text
hint
```

不能成为 API authority。

---

# 37. API Connectivity Probe

只允许：

```text
safe read-only lightweight endpoint
```

不得通过业务 command测试连通性。

---

# 38. Error Taxonomy

建立统一：

```ts
type QspApiErrorKind =
  | 'AUTHENTICATION_REQUIRED'
  | 'AUTHORIZATION_DENIED'
  | 'VALIDATION'
  | 'CONFLICT'
  | 'PRECONDITION_FAILED'
  | 'IDEMPOTENCY_CONFLICT'
  | 'BUSINESS_REJECTED'
  | 'UNKNOWN_OUTCOME'
  | 'RATE_LIMITED'
  | 'SERVICE_UNAVAILABLE'
  | 'NETWORK'
  | 'NOT_FOUND'
  | 'INTERNAL'
  | 'INDETERMINATE';
```

---

# 39. Do Not Parse Message Strings

必须基于：

```text
HTTP status
stable errorCode
structured fields
```

---

# 40. Canonical Error DTO

建议：

```ts
interface QspApiError {
  kind: QspApiErrorKind;
  errorCode: string;
  message: string;
  fieldErrors?: Record<string, string[]>;
  requestId?: string;
  correlationId?: string;
  retryable?: boolean;
  currentRevision?: string;
  expectedRevision?: string;
  blockers?: string[];
  safeDetails?: Record<string, unknown>;
}
```

---

# 41. Authentication Required

401：

```text
session/authentication recovery path
```

---

# 42. Authorization Denied

403：

```text
do not retry automatically
```

---

# 43. Validation

400/422：

显示：

```text
field errors / business validation
```

---

# 44. Conflict

409：

表示：

```text
state changed / stale expectedRevision / idempotency conflict / domain conflict
```

必须按 code细分。

---

# 45. Precondition Failed

412：

表示：

```text
If-Match / expected state mismatch
```

---

# 46. Rate Limited

429：

可显示：

```text
retryAfter
```

但 production command不自动重新创建 logical action。

---

# 47. Service Unavailable

503：

读取可按策略 retry。

mutation必须遵 command语义。

---

# 48. Internal Error

500：

显示：

```text
safe message + requestId
```

不显示 stack trace。

---

# 49. Unknown Outcome

关键：

```text
request may have reached backend
but client cannot know final outcome
```

例如：

```text
network timeout after send
connection reset after submit
browser lost response
```

---

# 50. Unknown Outcome Is First-Class

必须：

```text
UNKNOWN_OUTCOME
```

不能归到：

```text
FAILED
```

---

# 51. Command Lifecycle

统一：

```ts
export type CommandState =
  | 'IDLE'
  | 'VALIDATING'
  | 'AWAITING_CONFIRMATION'
  | 'SUBMITTING'
  | 'ACCEPTED'
  | 'PENDING'
  | 'SUCCEEDED'
  | 'FAILED'
  | 'UNKNOWN_OUTCOME'
  | 'CONFLICT'
  | 'CANCELLED';
```

---

# 52. IDLE

未开始。

---

# 53. VALIDATING

前端做：

```text
required fields
format
obvious local constraints
```

但不是 backend authority。

---

# 54. AWAITING_CONFIRMATION

仅 UX。

---

# 55. SUBMITTING

HTTP request正在发送/等待初始响应。

---

# 56. ACCEPTED

表示：

```text
backend accepted command
```

通常 HTTP 202 / command record创建。

---

# 57. PENDING

表示：

```text
business workflow not final
```

例如：

```text
deployment
restore
background job
go-live approval workflow
```

---

# 58. SUCCEEDED

必须来自：

```text
authoritative final result
```

---

# 59. FAILED

必须来自：

```text
authoritative rejection/final failure
```

---

# 60. UNKNOWN_OUTCOME

客户端无法确认。

---

# 61. CONFLICT

stale/concurrency/idempotency conflict。

---

# 62. CANCELLED

仅表示：

```text
local flow cancelled before authoritative command
```

或正式 command cancellation outcome。

不能把 browser abort当 server cancellation。

---

# 63. Browser Abort

必须区分：

```text
abort request observation
```

和：

```text
cancel server command
```

---

# 64. Abort During GET

安全：

```text
ignore obsolete result
```

---

# 65. Abort During POST

如果 request已经发送：

```text
outcome may be UNKNOWN
```

不能假定未执行。

---

# 66. Command Descriptor

统一：

```ts
interface UiCommandDescriptor {
  commandKey: string;
  sensitivity: 'STANDARD' | 'SENSITIVE' | 'PRODUCTION_CRITICAL' | 'DESTRUCTIVE';
  idempotencyRequired: boolean;
  concurrencyRequired: boolean;
  resultMode: 'IMMEDIATE' | 'ASYNC_COMMAND' | 'RESOURCE_TRANSITION';
  refreshTargets: string[];
}
```

不包含业务授权逻辑。

---

# 67. Idempotency-Key Lifecycle

必须：

```text
one logical action
→ one Idempotency-Key
```

---

# 68. Generate Key

在：

```text
user commits a new logical action
```

时生成。

---

# 69. Preserve Key

如果：

```text
transport retry
same logical action
unknown-response recovery
```

必须保留同一 key。

---

# 70. New Key

只有：

```text
user intentionally creates a new logical action
```

才生成。

---

# 71. No Global POST Retry Middleware

严格禁止：

```text
Axios interceptor:
on timeout => retry POST with new key
```

---

# 72. Read Retry

GET可以：

```text
bounded exponential backoff
```

仅对：

```text
network
502
503
504
```

等明确 transient类别。

---

# 73. Read Retry Limit

必须 bounded。

---

# 74. Mutation Retry

默认：

```text
no automatic business retry
```

除非 command contract明确：

```text
same Idempotency-Key transport retry safe
```

---

# 75. Double Click

UI：

```text
disable submit while SUBMITTING
```

但 correctness仍靠：

```text
Idempotency-Key
```

---

# 76. Multiple Tabs

两个Tab可同时提交：

依赖：

```text
backend concurrency + idempotency
```

不是浏览器锁。

---

# 77. Command Record

如果 backend提供：

```text
commandId
```

统一跟踪：

```text
GET /commands/{id}
```

或 resource-specific status endpoint。

---

# 78. Async Command Tracking

流程：

```text
POST
→ ACCEPTED
→ receive command/resource reference
→ poll or SSE
→ final authoritative state
```

---

# 79. Polling

如果 SSE不可用：

允许：

```text
bounded adaptive polling
```

---

# 80. Polling Must Stop

在：

```text
final state
route leave
component dispose
user cancel observation
```

时停止。

---

# 81. Polling Does Not Re-submit

---

# 82. Command Timeout

如果 backend command PENDING太久：

UI显示：

```text
Long-running
```

而不是：

```text
FAILED
```

除非 backend final state失败。

---

# 83. Unknown Outcome Recovery

标准流程：

```text
submit
→ connection uncertain
→ UNKNOWN_OUTCOME
→ retain Idempotency-Key
→ query command/resource/idempotency status
→ resolve to ACCEPTED/PENDING/SUCCEEDED/FAILED
```

---

# 84. No New Key After Unknown

---

# 85. If No Status Endpoint

允许：

```text
same-key idempotent retry
```

只有 backend contract明确安全。

---

# 86. Trading Special Case

Order/external side effect：

必须遵：

```text
UNKNOWN
→ domain recovery
```

不能 generic command retry。

---

# 87. Success Verification

对 production-critical command：

```text
initial response
→ fetch resulting authoritative resource
→ verify intended state
```

---

# 88. Example — Live Enable

不得：

```text
POST 200
→ toast "Live enabled"
```

必须：

```text
POST accepted
→ reload LiveTradingControl
→ state ENABLED
→ only then show authoritative success
```

---

# 89. Example — Config Activation

必须：

```text
activation accepted
→ new ConfigSnapshot revision
→ convergence
```

不能仅凭 POST成功。

---

# 90. Example — Repair

必须：

```text
repair completed
→ verification scan
→ finding recovered
```

---

# 91. Optimistic UI Policy

允许 optimistic：

```text
non-authoritative harmless preferences
local table expansion
local sorting control
dismiss local info notice
```

---

# 92. Optimistic UI Forbidden

禁止用于：

```text
LiveTradingControl
Guard
RiskPolicy
Order status
Fill
Position
Portfolio balance
Capital reservation
Champion
Promotion
Deployment
Migration
Config activation
Credential status
Incident resolution
Integrity finding recovery
Restore
Purge
Go-Live approval
```

---

# 93. Optimistic Form Draft

可以：

```text
locally edit unsaved draft fields
```

但显示：

```text
Unsaved local changes
```

---

# 94. Realtime Connection State

统一：

```ts
export type RealtimeConnectionState =
  | 'DISCONNECTED'
  | 'CONNECTING'
  | 'CONNECTED'
  | 'RECONNECTING'
  | 'RESYNC_REQUIRED'
  | 'FAILED';
```

---

# 95. CONNECTED

只表示：

```text
transport stream open
```

---

# 96. CONNECTED ≠ SYNCHRONIZED

必须保留：

```text
snapshot sync state
```

---

# 97. Realtime Sync State

建议：

```ts
export type RealtimeSyncState =
  | 'UNKNOWN'
  | 'SYNCED'
  | 'STALE'
  | 'RESYNCING'
  | 'FAILED';
```

---

# 98. On Initial Page Load

标准：

```text
GET authoritative snapshot
→ capture revision
→ establish subscription
→ reconcile gap
```

具体顺序需防 race。

---

# 99. Recommended Subscription Bootstrap

若 backend支持 cursor/revision：

```text
1. establish SSE
2. record stream cursor
3. fetch authoritative snapshot
4. process only events newer than snapshot revision
```

或：

```text
1. fetch snapshot with revision
2. subscribe from revision/cursor
```

以 API contract为准。

---

# 100. No Unbounded Race Window

必须有：

```text
revision / event cursor / resync
```

机制。

---

# 101. SSE Event Envelope

建议 canonical：

```ts
interface QspRealtimeEvent<T> {
  eventId: string;
  eventType: string;
  occurredAt: string;
  subjectType?: string;
  subjectId?: string;
  subjectRevision?: string;
  streamRevision?: string;
  correlationId?: string;
  payload?: T;
}
```

---

# 102. eventId

用于：

```text
deduplication
```

---

# 103. subjectRevision

用于：

```text
subject ordering
```

---

# 104. streamRevision / cursor

用于：

```text
stream gap detection
```

如果 backend支持。

---

# 105. Duplicate Event

必须：

```text
ignore duplicate eventId
```

---

# 106. Out-of-Order Event

如果：

```text
incoming subjectRevision <= current
```

不得覆盖。

---

# 107. Missing Revision

对安全关键 subject：

优先：

```text
invalidate + REST refetch
```

---

# 108. Gap Detected

进入：

```text
RESYNC_REQUIRED
```

---

# 109. Reconnect

标准：

```text
RECONNECTING
→ establish transport
→ authoritative REST resync
→ SYNCED
```

---

# 110. Reconnect Does Not Replay Mutation

---

# 111. SSE Error

页面仍可：

```text
read via REST
```

---

# 112. Realtime Banner

当 transport disconnected：

显示：

```text
Realtime updates unavailable.
Displayed data may become stale.
```

---

# 113. Transport Connected But Resyncing

显示：

```text
Realtime connected; state resynchronization in progress.
```

---

# 114. No Green Connection Badge As Health

---

# 115. Event Patch Policy

只允许直接 patch：

```text
complete typed event
subject revision present
patch semantics formally defined
```

---

# 116. Default Event Policy

推荐：

```text
event
→ invalidate resource query
→ refetch
```

对于安全/治理页面尤其如此。

---

# 117. High-Frequency Market Views

可使用：

```text
bounded event patch
```

但正式 decision state仍以 authoritative snapshot/revision为准。

---

# 118. Event Buffer

必须 bounded。

---

# 119. Backpressure

高频 event：

```text
coalesce
throttle rendering
batch invalidation
```

不能无限 push到 reactive store。

---

# 120. Browser Visibility Lifecycle

监听：

```text
document.visibilitychange
```

---

# 121. Hidden Tab

不能假设：

```text
timers / SSE callbacks remain timely
```

---

# 122. Visible Again

如果：

```text
hidden duration > freshness threshold
```

则：

```text
mark relevant views STALE
→ REST resync
```

---

# 123. Safety-Critical Page

即使 hidden很短，

若 command capability依赖 current revision：

提交前仍后端 revalidate。

---

# 124. Sleep / Resume

Laptop sleep后：

```text
SSE reconnect
→ REST resync
→ permission refresh
→ clock/freshness refresh
```

---

# 125. Browser Online Event

只触发：

```text
probe/resync
```

不自动 replay mutation。

---

# 126. Browser Offline Event

所有 mutation surface：

```text
disabled or blocked with explicit offline reason
```

---

# 127. No Offline Command Queue

V1禁止。

---

# 128. Route Request Lifecycle

Route进入：

```text
resolve route
→ check UX permission metadata
→ fetch page snapshot
→ subscribe realtime
```

---

# 129. Route Leave

必须：

```text
abort obsolete GETs
unsubscribe route-scoped realtime
stop polling
release timers
```

---

# 130. Global Subscriptions

例如：

```text
SessionContext
EnvironmentContext
Operational status
```

可由 App Shell长期持有。

---

# 131. Request Generation

每个 resource/query：

建议：

```text
requestGeneration
```

---

# 132. Obsolete Response

如果旧 request晚返回：

```text
ignore
```

---

# 133. AbortController

所有 route-level GET应可取消。

---

# 134. No State Update After Unmount

---

# 135. Query Key

统一：

```text
resource + normalized filters + pagination cursor + context
```

---

# 136. Context Must Include

安全敏感查询至少考虑：

```text
environment
actor/session
resource
```

避免跨环境缓存污染。

---

# 137. Cache Scope

禁止：

```text
production data reused in acceptance page
```

---

# 138. Actor Change

Session actor变化：

```text
clear permission-sensitive cache
```

---

# 139. Logout

必须：

```text
clear all session-scoped stores/cache
close SSE
remove harmless session persistence
```

---

# 140. Environment Change

如果 console支持环境切换：

必须：

```text
hard invalidate all environment-bound state
```

---

# 141. No Silent Cross-Environment Preservation

---

# 142. Optimistic Concurrency

统一支持：

```text
revision
ETag
If-Match
expectedRevision
```

按 API contract。

---

# 143. Edit Form Bootstrap

必须记录：

```text
baseRevision
baseSnapshotHash if applicable
```

---

# 144. Submit

带：

```text
expectedRevision
```

---

# 145. 409 Conflict UX

必须显示：

```text
The resource changed since you opened this form.
```

并提供：

```text
Reload Current State
Review Differences
Discard Local Draft
```

---

# 146. No Automatic Last-Write-Wins

---

# 147. No Automatic Merge For Critical Forms

例如：

```text
RiskPolicy
Config
Role Assignment
Purge Plan
Go-Live
```

必须人工重新确认。

---

# 148. Harmless Merge

可用于：

```text
non-critical notes
UI preferences
```

但需显式定义。

---

# 149. Conflict Diff

如果 backend返回：

```text
current state / changed fields
```

可展示。

---

# 150. Secret Fields

不得进入 diff。

---

# 151. Dirty Form

统一：

```ts
interface DirtyFormState {
  dirty: boolean;
  baseRevision?: string;
  localDraftId?: string;
  persistedDraftRef?: string;
}
```

---

# 152. Route Leave Guard

如果：

```text
dirty local changes
```

需要确认。

---

# 153. Browser Refresh Guard

可使用：

```text
beforeunload
```

提示。

不能保证自定义文案。

---

# 154. Local Draft Persistence

默认：

```text
memory only
```

---

# 155. sessionStorage

只允许：

```text
harmless preferences
filters
table density
collapsed panels
```

---

# 156. localStorage

默认禁止存：

```text
business drafts
permissions
financial snapshots
secrets
tokens
credential metadata if sensitive
production command state
```

---

# 157. Persisted Business Draft

必须：

```text
backend DRAFT resource
```

如果业务需要恢复。

---

# 158. Production-Sensitive Draft

不自动 browser autosave。

---

# 159. Command Drawer

建议全局：

```text
Command Activity Drawer
```

用于显示：

```text
recent submitted commands
state
target
startedAt
result
requestId
```

---

# 160. Command Drawer Is Not Audit

---

# 161. Command Drawer Persistence

仅当前 session：

```text
memory
```

可选 sessionStorage只存 safe refs。

---

# 162. Command Drawer Source

最终状态仍：

```text
backend command/resource state
```

---

# 163. Notifications

区分：

```text
Toast
Persistent Banner
Notification Center
Incident / Alert
```

---

# 164. Toast

适合：

```text
copy succeeded
filter saved
command accepted
non-critical acknowledgement
```

---

# 165. Toast Not Sole Result

以下不能仅Toast：

```text
Live enable
Deployment
Restore
Purge
Credential revocation
Incident resolution
Risk change
Order recovery
```

必须页面 durable state。

---

# 166. Persistent Banner

用于：

```text
offline
stale
realtime disconnected
critical restriction
clock unsafe
production environment
```

---

# 167. Notification Center

可以聚合：

```text
user-facing transient product notifications
```

但不是 Incident authority。

---

# 168. Incident / Alert

由 14I authoritative state。

---

# 169. Success Toast Timing

同步 command：

```text
after authoritative success
```

异步 command：

初始：

```text
Command accepted
```

最终：

```text
Completed
```

可另提示。

---

# 170. No “Success” For ACCEPTED

文案必须：

```text
Accepted
Submitted
Started
```

而不是：

```text
Succeeded
```

---

# 171. Error Notification

应包含：

```text
safe summary
errorCode
requestId/correlationId copy
```

---

# 172. No Stack Trace In UI

---

# 173. Global Error Boundary

Vue app必须：

```text
capture unexpected component/render errors
```

---

# 174. Error Boundary Behavior

显示：

```text
safe fallback
request/correlation context if available
reload workspace
```

不能：

```text
silently blank page
```

---

# 175. Error Boundary Does Not Retry Mutation

---

# 176. Component Error ≠ Backend Failure

---

# 177. Query Error Boundary

每 Workspace允许局部失败：

```text
panel error
```

不需要整页崩溃。

---

# 178. Safety-Critical Header

即使某 panel失败：

尽量保留：

```text
environment
Live
Guard
Restriction
```

来自独立 global store。

---

# 179. Store Architecture

全局 Pinia建议：

```text
sessionStore
environmentStore
operationalContextStore
realtimeStore
notificationStore
commandActivityStore
```

---

# 180. No Giant `appStore`

禁止把全部 workspace业务状态塞进：

```text
one mutable global store
```

---

# 181. Workspace Stores

例如：

```text
marketStore
tradingStore
researchStore
operationsStore
```

route/domain scoped。

---

# 182. Resource State Shape

建议：

```ts
interface ResourceState<T> {
  data: T | null;
  viewState: AsyncViewState;
  meta?: SnapshotMeta;
  error?: QspApiError;
  requestGeneration: number;
}
```

---

# 183. Collection State

建议：

```ts
interface CollectionState<T> {
  items: T[];
  viewState: AsyncViewState;
  nextCursor?: string;
  filters: Record<string, unknown>;
  meta?: SnapshotMeta;
  error?: QspApiError;
}
```

---

# 184. No Shared Mutable DTO

Adapter后：

```text
freeze / immutable conventions
```

避免组件直接改 authoritative projection。

---

# 185. DTO Adapter Layer

必须：

```text
API DTO
→ frontend typed view model
```

---

# 186. No Ad-Hoc String Parsing

---

# 187. Decimal Handling

金额：

```text
backend decimal string
```

Frontend：

```text
display formatting
```

不得使用 JS float做 authoritative PnL。

---

# 188. Date Handling

API：

```text
ISO-8601 UTC Instant
```

Frontend统一解析。

---

# 189. No Local-Time Mutation Logic

---

# 190. Status Mapping

统一：

```text
canonical status dictionary
```

不要每页面自己决定：

```text
GREEN = success
RED = error
```

---

# 191. Signal GREEN / RED

属于业务信号，

不等于：

```text
success/failure
```

视觉语义必须区分。

---

# 192. Unknown Status

统一使用：

```text
UNKNOWN
```

文本 + icon。

---

# 193. INDETERMINATE

不能映射成：

```text
warning but probably okay
```

---

# 194. Permission Refresh

触发条件：

```text
login
session refresh
role assignment event
403 sensitive request
SSE permission change
browser resume
```

---

# 195. Permission Refresh Failure

生产敏感 action：

```text
disable
```

---

# 196. Route Guard

只做：

```text
UX access gating
```

---

# 197. Backend 403

必须正确处理，

不能认为：

```text
route guard passed => impossible
```

---

# 198. Capability Refresh

production-critical command提交前：

建议：

```text
GET current capabilities
```

或 command endpoint内部 authoritative revalidation。

---

# 199. Capability Hash

如果 backend提供：

提交：

```text
expected capabilityHash
```

按业务 contract。

---

# 200. Stale Capability

必须：

```text
CONFLICT / blocked
```

---

# 201. Confirmation Dialog

只用于：

```text
operator awareness
```

---

# 202. Confirmation Must Show

production-sensitive动作至少：

```text
Environment
Target
Current State
Requested State
Reason
Relevant revision/hash
Expected consequence
```

---

# 203. Confirmation Does Not Add Authority

---

# 204. Typed Confirmation

仅在高风险 action需要：

例如：

```text
type PRODUCTION
type target ID
```

但不能滥用。

---

# 205. No Generic Force Button

---

# 206. Button States

统一区分：

```text
HIDDEN
READ_ONLY
DISABLED_WITH_REASON
ENABLED
```

---

# 207. Disabled Reason

必须可查看：

```text
permission
capability blocker
offline
stale
conflict
workflow state
```

---

# 208. Disabled ≠ Unauthorized

例如：

```text
user has permission
but readiness blocker exists
```

属于 disabled-with-reason。

---

# 209. Multi-Tab Semantics

V1不实现跨Tab锁。

---

# 210. Multi-Tab Conflict

依赖：

```text
revision
idempotency
backend capability
```

---

# 211. Optional BroadcastChannel

可用于：

```text
logout propagation
session invalidation hint
environment change hint
```

---

# 212. BroadcastChannel Not Authority

---

# 213. Cross-Tab Command

不能靠：

```text
BroadcastChannel
```

防重复经济动作。

---

# 214. URL State

允许放：

```text
filters
sort
cursor anchor if shareable
time range
selected tab
resource IDs
```

---

# 215. URL State Forbidden

禁止：

```text
secret
token
credential
raw command payload
Idempotency-Key
approval hash if sensitive
unsaved form draft
```

---

# 216. Query Parsing

必须：

```text
typed
validated
bounded
```

---

# 217. Unknown Query Value

回退安全默认值。

---

# 218. Open Redirect

任何：

```text
returnTo
```

仅 internal route allowlist。

---

# 219. Browser History

GET filters：

可：

```text
push/replace route
```

---

# 220. Mutation

不得：

```text
encoded into route change
```

---

# 221. Back Button

只恢复：

```text
view/navigation state
```

不重放 command。

---

# 222. Table State

标准：

```text
filters
sort
cursor
page size
column visibility
```

---

# 223. Server Pagination

大集合：

```text
cursor-based
```

---

# 224. Cursor State

不假设：

```text
page number stable
```

---

# 225. Selection State

Filter变化后：

默认：

```text
clear multi-row selection
```

避免对旧集合误操作。

---

# 226. Bulk Actions

必须：

```text
exact selected IDs
snapshot/revision policy
```

---

# 227. Production Bulk Actions

默认：

```text
avoid
```

除非 formal spec明确定义。

---

# 228. Chart Data Lifecycle

Chart数据：

```text
derived presentation
```

---

# 229. Missing Data

必须显示 gap，

不能静默插值。

---

# 230. Realtime Chart

可 throttle UI，

但不能丢掉 authoritative business event semantics。

---

# 231. Chart Resize / Hidden Tab

重新显示时：

```text
resize
refresh if stale
```

---

# 232. Accessibility

所有异步状态必须：

```text
textual
ARIA-friendly
```

---

# 233. Loading

使用：

```text
aria-busy
```

适当设置。

---

# 234. Error

焦点策略：

重要 dialog error：

```text
focus error summary
```

---

# 235. Toast

必须：

```text
screen-reader announcement
```

但重要状态仍有 durable representation。

---

# 236. Realtime Banner

不依赖颜色。

---

# 237. Conflict Dialog

键盘可操作。

---

# 238. Reduced Motion

禁止用高频动画表达实时状态。

---

# 239. Security

统一禁止：

```text
secret in localStorage
token in query
raw HTML error rendering
unsanitized backend message HTML
stack trace
authorization header logging
full request body debug logging
```

---

# 240. Client Logging

只允许：

```text
safe structured telemetry
```

---

# 241. Client Telemetry

建议：

```text
route
operation name
error code
requestId
correlationId
latency bucket
realtime state transition
```

不得：

```text
financial secret
credential
token
raw strategy config if sensitive
```

---

# 242. Frontend Observability

可以记录：

```text
page load latency
API request latency
SSE reconnect count
resync count
unexpected render error
```

---

# 243. High Cardinality

不要把：

```text
orderId
positionId
principalId
```

作为 metrics label。

可在 logs/traces safe field。

---

# 244. Client Trace Correlation

如果 backend返回：

```text
requestId
correlationId
```

应保留。

---

# 245. No Frontend Self-Heal Mutation

检测到 error：

只能：

```text
refetch
resync
navigate to runbook/workflow
```

不能自行：

```text
repair backend
```

---

# 246. Common Components

至少实现：

```text
QspAsyncState
QspStaleBanner
QspRealtimeStatus
QspCommandButton
QspCommandDialog
QspCommandStatus
QspConflictDialog
QspErrorPanel
QspErrorDetails
QspPermissionGate
QspCapabilityGate
QspDirtyFormGuard
QspAuthoritativeTimestamp
QspRevisionBadge
QspOfflineBanner
QspCommandActivityDrawer
```

---

# 247. `QspAsyncState`

负责统一：

```text
INITIAL
LOADING
EMPTY
STALE
ERROR
UNAUTHORIZED
NOT_FOUND
INDETERMINATE
```

展示。

---

# 248. `QspCommandButton`

只处理：

```text
UI lifecycle
disabled reason
loading state
```

不内置业务 permission。

---

# 249. `QspCommandDialog`

接收：

```text
target
environment
summary
reason
sensitivity
```

---

# 250. `QspConflictDialog`

提供：

```text
current revision
local base revision
reload
discard
review diff
```

---

# 251. `QspRealtimeStatus`

显示两层：

```text
Transport
Synchronization
```

---

# 252. `QspRevisionBadge`

只在 operator/debug需要时显示，

避免普通页面噪声。

---

# 253. API Client Architecture

建议：

```text
unm/src/shared/api/
├── client.ts
├── errors.ts
├── idempotency.ts
├── concurrency.ts
├── request-context.ts
├── retry-policy.ts
├── abort.ts
└── types.ts
```

---

# 254. Realtime Architecture

```text
unm/src/shared/realtime/
├── realtime-client.ts
├── event-envelope.ts
├── event-dedup.ts
├── revision-guard.ts
├── resync.ts
├── reconnect-policy.ts
└── types.ts
```

---

# 255. Interaction Architecture

```text
unm/src/shared/interaction/
├── async-state.ts
├── command-state.ts
├── command-controller.ts
├── dirty-form.ts
├── conflict.ts
├── notification-policy.ts
├── browser-lifecycle.ts
└── types.ts
```

---

# 256. Stores

```text
unm/src/stores/
├── session.ts
├── environment.ts
├── operational-context.ts
├── realtime.ts
├── notifications.ts
└── command-activity.ts
```

---

# 257. No Axios Magic

所有 interceptor必须透明、有限。

---

# 258. Allowed Interceptor Responsibilities

例如：

```text
attach auth/session context
requestId headers
parse canonical error DTO
safe telemetry
```

---

# 259. Forbidden Interceptor Responsibilities

禁止：

```text
auto retry all POST
auto turn 401 into repeated request without auth state control
auto suppress 409
auto convert UNKNOWN to FAILED
auto toast every error
```

---

# 260. Retry Policy

集中：

```ts
interface RetryDecision {
  allowed: boolean;
  delayMs?: number;
  preserveIdempotencyKey?: boolean;
  reason: string;
}
```

---

# 261. GET Retry Policy

可配置：

```text
maxAttempts
baseDelay
jitter
retryable status
```

---

# 262. Mutation Retry Policy

默认：

```text
allowed = false
```

除非 command-specific contract。

---

# 263. Reconnect Policy

SSE：

```text
bounded exponential backoff
jitter
max delay cap
```

---

# 264. Reconnect Forever

可以持续尝试，

但：

```text
state remains disconnected/stale
```

不得假装正常。

---

# 265. Rate-Limit Coordination

429：

遵：

```text
Retry-After
```

---

# 266. Reconnect Storm

多个 workspace不能各自建立重复SSE。

---

# 267. Shared Realtime Connection

推荐 App级：

```text
one logical SSE manager
```

按 channel/topic订阅。

---

# 268. Multiple SSE Connections

如后端 contract需要，

必须 bounded。

---

# 269. Connection Ownership

必须明确：

```text
global
workspace
resource-specific
```

---

# 270. Memory Leak Tests

route反复进入/退出：

```text
subscription count stable
timer count stable
```

---

# 271. Command Observation Ownership

离开页面后：

全局 command drawer可继续观察 async command，

但不影响服务器执行。

---

# 272. Route Leave Does Not Cancel Server Workflow

除非用户显式：

```text
Request Cancellation
```

且 backend支持。

---

# 273. Page Refresh

正在PENDING command：

通过：

```text
resource state / command ref
```

恢复观察。

---

# 274. No Browser-Only Pending Authority

---

# 275. Long-Lived Workflow

例如：

```text
Backtest
Deployment
Restore
Purge
Acceptance Run
```

页面刷新后必须从 backend恢复状态。

---

# 276. Command Activity Recovery

如果 browser memory丢失：

业务页面仍可从 backend发现 workflow。

---

# 277. Session Expiry During Command

如果 command已经被 accepted：

server继续按自身 actor snapshot/governance执行。

客户端：

```text
reauthenticate
→ refetch status
```

不能重复submit。

---

# 278. Permission Revocation During Pending Workflow

不能把已接受 workflow本地取消。

后端决定：

```text
continue / cancel / require new authorization
```

按业务规范。

---

# 279. Session Expiry UX

不得丢失：

```text
target refs
requestId
commandId
```

可在 reauth后安全恢复。

---

# 280. Cross-Environment Safety

所有 global stores必须绑定：

```text
environmentIdentity
```

---

# 281. Production Context

Production header：

始终可见。

---

# 282. Acceptance Context

不得复用 Production command state。

---

# 283. Environment Identity Unknown

production-sensitive action：

```text
disabled
```

---

# 284. Environment Identity Change

硬清：

```text
resource cache
command draft
selection
realtime subscriptions
```

---

# 285. Form Validation Layer

分：

```text
Syntactic Validation
Local Structural Validation
Backend Domain Validation
Backend Governance Validation
```

---

# 286. Frontend Validation

只能减少无效请求。

---

# 287. Backend Validation

永远重复。

---

# 288. Server Error Field Mapping

必须基于：

```text
field path
stable error code
```

---

# 289. Unknown Field Error

显示在：

```text
form-level summary
```

---

# 290. Reason Field

生产治理 command经常需要：

```text
reason
```

Frontend可要求非空，

但 backend继续验证长度/政策。

---

# 291. Unsaved Draft + Server Update

同时发生时：

显示：

```text
Server state changed while you have unsaved local edits.
```

---

# 292. Auto Refetch With Dirty Form

默认：

```text
do not overwrite local fields
```

但更新：

```text
serverConflictAvailable = true
```

---

# 293. Read-Only Panels

仍可实时更新。

---

# 294. Dirty Critical Form

禁止自动merge server state。

---

# 295. Draft Comparison

可显示：

```text
Base
Current Server
Local Draft
```

---

# 296. No Secret Diff

---

# 297. Pagination Refresh

实时变更时：

不要随意：

```text
insert rows and shift current page
```

导致用户误操作。

---

# 298. Collection Realtime Policy

推荐：

```text
show "New updates available"
→ user refresh
```

或安全 refetch。

---

# 299. Critical Current Lists

例如 active incidents：

可自动 refetch。

---

# 300. Historical Lists

例如 Audit history：

可提示有新条目，

避免不断跳动。

---

# 301. Selection Safety

任何 refetch后：

如果 selected row revision变了：

重新验证 selection/action capability。

---

# 302. Bulk Selection Across Cursor Pages

V1默认：

```text
not persistent
```

---

# 303. Search Debounce

只对：

```text
read-only GET
```

---

# 304. Search Abort

新查询发出：

旧查询 abort/ignore。

---

# 305. No Debounced Mutation

---

# 306. Keyboard Submit

Enter键：

必须遵：

```text
same submit guard
same idempotency
```

---

# 307. Modal Double Submit

必须保护。

---

# 308. File Upload

如果未来 evidence/import使用：

上传：

```text
explicit
bounded
content-type validated
hash tracked
```

本规格不新增业务文件上传。

---

# 309. Download

受控文件下载：

```text
server-provided filename
content-disposition safe
```

---

# 310. No `window.open(userUrl)`

外链：

allowlist / safe generated URL。

---

# 311. Error Details Copy

允许复制：

```text
errorCode
requestId
correlationId
safe details
```

---

# 312. No Raw Response Dump

---

# 313. Frontend Testing Strategy

必须覆盖：

```text
pure state machine unit tests
API adapter tests
Pinia store tests
SSE ordering tests
browser lifecycle tests
component tests
Playwright E2E
```

---

# 314. Unit Tests — Async State

至少：

```text
INITIAL → LOADING
LOADING → READY
LOADING → EMPTY
LOADING → ERROR
READY → STALE
STALE → READY
STALE + refresh error retains data
403 → UNAUTHORIZED
404 → NOT_FOUND
```

---

# 315. Unit Tests — Error Mapping

覆盖：

```text
401
403
404
409
412
422
429
500
502
503
504
network timeout
connection reset
```

---

# 316. Unknown Outcome Test

POST发送后 timeout：

```text
UNKNOWN_OUTCOME
```

不是 FAILED。

---

# 317. Unit Tests — Idempotency

覆盖：

```text
double click same key
same logical retry same key
new logical command new key
unknown outcome preserves key
```

---

# 318. Unit Tests — Command Lifecycle

覆盖所有：

```text
IDLE
VALIDATING
AWAITING_CONFIRMATION
SUBMITTING
ACCEPTED
PENDING
SUCCEEDED
FAILED
UNKNOWN_OUTCOME
CONFLICT
CANCELLED
```

---

# 319. Unit Tests — 202

```text
HTTP 202
→ ACCEPTED/PENDING
not SUCCEEDED
```

---

# 320. Unit Tests — Success Verification

Live/Config等 mock：

```text
POST accepted
→ refetch still old state
→ no success
→ later new state
→ SUCCEEDED
```

---

# 321. Unit Tests — GET Retry

transient retry bounded。

---

# 322. Unit Tests — POST Retry

generic interceptor：

```text
must not retry
```

---

# 323. Unit Tests — Realtime

覆盖：

```text
connect
disconnect
reconnect
duplicate event
out-of-order revision
gap
resync
```

---

# 324. Duplicate Event Test

same eventId：

只处理一次。

---

# 325. Out-of-Order Test

revision 12后收到11：

```text
ignore / refetch
```

不得回滚。

---

# 326. Gap Test

检测 gap：

```text
RESYNC_REQUIRED
```

---

# 327. Reconnect Test

CONNECTED后：

仍：

```text
RESYNCING
```

直到 REST snapshot完成。

---

# 328. Visibility Tests

Tab hidden：

超 threshold后 visible：

```text
mark stale
refetch
```

---

# 329. Sleep Resume Test

模拟 timer jump / disconnected：

```text
resync
```

---

# 330. Abort Test

旧route GET晚返回：

不更新当前 state。

---

# 331. Dirty Form Test

route leave：

提示。

---

# 332. Dirty Form + Server Change Test

不覆盖 local draft，

显示 conflict。

---

# 333. Conflict Test

409：

```text
CONFLICT
→ reload/review
```

---

# 334. Multi-Tab Test

两个 client revision：

第二个 stale submit：

```text
409
```

---

# 335. Permission Revocation Test

Dialog打开后撤权：

submit：

```text
403
→ no mutation
→ permission refresh
```

---

# 336. Environment Switch Test

切换：

```text
cache cleared
realtime reconnected
selection cleared
draft handled
```

---

# 337. Offline Test

offline：

```text
mutation disabled
GET stale visible
```

---

# 338. Toast Test

202：

不能显示：

```text
Succeeded
```

---

# 339. Critical Result Persistence Test

Toast关闭后：

页面仍显示 durable final state。

---

# 340. No LocalStorage Secret Test

扫描：

```text
localStorage
sessionStorage
IndexedDB
```

不得出现 known test secret。

---

# 341. No URL Secret Test

route/query/history：

不得出现 known test secret。

---

# 342. Decimal Test

大金额/高精度：

不得因 JS Number rounding改变显示 authoritative value。

---

# 343. Time Test

UTC解析一致。

---

# 344. Frontend Architecture Test

禁止：

```text
business modules direct fetch()
business modules direct EventSource()
business modules direct localStorage secrets
```

必须经过 shared infrastructure。

---

# 345. Playwright Scenarios

至少：

```text
E2E-UI-STATE-LOADING-STALE-001
E2E-UI-COMMAND-IDEMPOTENCY-001
E2E-UI-COMMAND-UNKNOWN-OUTCOME-001
E2E-UI-COMMAND-ASYNC-202-001
E2E-UI-CONCURRENCY-409-001
E2E-UI-REALTIME-DUPLICATE-001
E2E-UI-REALTIME-OUT-OF-ORDER-001
E2E-UI-REALTIME-RESYNC-001
E2E-UI-BROWSER-RESUME-001
E2E-UI-PERMISSION-REVOKED-MID-FLOW-001
E2E-UI-DIRTY-FORM-CONFLICT-001
E2E-UI-ENVIRONMENT-SWITCH-001
E2E-UI-OFFLINE-READONLY-001
E2E-UI-NO-SECRET-PERSISTENCE-001
E2E-UI-BROWSER-BACK-NO-RESUBMIT-001
```

---

# 346. E2E — Loading / Stale

```text
load Portfolio
→ READY
→ break API refresh
→ prior data remains
→ STALE banner
→ not EMPTY
```

---

# 347. E2E — Idempotency

```text
double click one command
→ one logical Idempotency-Key
→ one business effect
```

---

# 348. E2E — Unknown Outcome

```text
submit governed command
→ server accepts
→ response connection dropped
→ UI UNKNOWN_OUTCOME
→ query authoritative state
→ resolve to SUCCEEDED/PENDING
→ no second logical command
```

---

# 349. E2E — Async 202

```text
submit Backtest/Deployment-like command
→ 202
→ UI says Accepted/Pending
→ backend workflow runs
→ final state
→ UI says Succeeded only then
```

---

# 350. E2E — Concurrency

```text
Tab A loads revision 5
Tab B modifies to 6
Tab A submits expectedRevision 5
→ 409
→ conflict dialog
→ no overwrite
```

---

# 351. E2E — Realtime Duplicate

```text
same event twice
→ one state transition
```

---

# 352. E2E — Realtime Out-of-Order

```text
revision 8
then revision 7
→ state remains 8
```

---

# 353. E2E — Resync

```text
disconnect
→ backend changes
→ reconnect
→ RESYNC_REQUIRED
→ REST snapshot
→ SYNCED
```

---

# 354. E2E — Browser Resume

```text
hide tab / simulate sleep
→ backend state changes
→ resume
→ stale
→ resync
→ fresh
```

---

# 355. E2E — Permission Revoked

```text
open critical dialog
→ permission revoked elsewhere
→ submit
→ backend 403
→ no side effect
→ UI refresh permissions
```

---

# 356. E2E — Dirty Form Conflict

```text
open config draft revision 10
→ edit locally
→ server changes to 11
→ realtime update
→ local draft preserved
→ conflict banner
→ no auto merge
```

---

# 357. E2E — Environment Switch

```text
Acceptance environment open
→ switch to Production
→ all environment-bound state cleared
→ production identity refetched
→ no acceptance selection/command reused
```

---

# 358. E2E — Offline Read-Only

```text
page READY
→ browser offline
→ data remains STALE
→ mutations disabled
→ online
→ authoritative resync
```

---

# 359. E2E — No Secret Persistence

known test secret经过 credential-related mock flow：

```text
DOM
localStorage
sessionStorage
IndexedDB
URL
client logs
```

均不存在。

---

# 360. E2E — Browser Back

```text
submit command
→ navigate
→ browser Back/Forward
→ no POST replay
```

---

# 361. Traceability Requirements

13C 至少新增：

```text
QSP-14O-REQ-001 frontend async state must distinguish INITIAL, LOADING, READY, EMPTY, STALE, ERROR, UNAUTHORIZED, NOT_FOUND and INDETERMINATE
QSP-14O-REQ-002 prior usable data must remain visible as STALE when refresh fails rather than being converted to EMPTY
QSP-14O-REQ-003 HTTP timeout/network uncertainty after mutation must remain UNKNOWN_OUTCOME until authoritative recovery determines the result
QSP-14O-REQ-004 one logical mutation must preserve one Idempotency-Key across safe transport retry/recovery and must not create a second logical command while outcome is unknown
QSP-14O-REQ-005 HTTP 202/command acceptance must not be rendered as business success before authoritative completion
QSP-14O-REQ-006 production-critical state must not use optimistic UI as authoritative state
QSP-14O-REQ-007 optimistic concurrency conflicts must block last-write-wins and require authoritative refresh/review
QSP-14O-REQ-008 SSE transport connection and state synchronization must remain distinct
QSP-14O-REQ-009 duplicate and out-of-order realtime events must not duplicate effects or roll state back
QSP-14O-REQ-010 realtime gap/reconnect/browser resume uncertainty must trigger authoritative resynchronization
QSP-14O-REQ-011 obsolete route requests must not overwrite current route state
QSP-14O-REQ-012 permission/capability revocation during an open interaction must still be enforced by backend at submit time
QSP-14O-REQ-013 dirty critical forms must not be auto-overwritten or auto-merged after concurrent server changes
QSP-14O-REQ-014 browser persistence and URLs must not contain SecretMaterial, credentials, auth tokens or production command payloads
QSP-14O-REQ-015 browser back/forward, page reload or reconnect must not automatically re-submit mutations
QSP-14O-REQ-016 frontend stores/cache must remain projections and must not become authoritative business state
QSP-14O-REQ-017 environment changes must invalidate all environment-bound cache, realtime subscriptions, selections and command context
QSP-14O-REQ-018 toasts/notifications must not be the sole durable representation of critical workflow outcomes
QSP-14O-REQ-019 generic mutation retry middleware must be forbidden; mutation retry must follow command-specific idempotency/domain rules
QSP-14O-REQ-020 frontend time/freshness logic must not use browser wall clock as production authority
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
REQ-016
REQ-017
REQ-018
REQ-019
REQ-020
```

---

# 362. Required Documentation

Codex必须生成：

```text
docs/frontend/ASYNC-STATE-SEMANTICS.md
docs/frontend/COMMAND-LIFECYCLE.md
docs/frontend/IDEMPOTENCY-AND-CONCURRENCY-UX.md
docs/frontend/REALTIME-RESYNC-GOVERNANCE.md
docs/frontend/BROWSER-LIFECYCLE-RESILIENCE.md
docs/frontend/DIRTY-FORM-AND-CONFLICT-UX.md
docs/frontend/FRONTEND-PERSISTENCE-SECURITY.md
docs/frontend/NOTIFICATION-AND-COMMAND-ACTIVITY.md
```

---

# 363. `ASYNC-STATE-SEMANTICS.md`

至少：

```text
INITIAL
LOADING
READY
EMPTY
STALE
ERROR
UNAUTHORIZED
NOT_FOUND
INDETERMINATE
```

---

# 364. `COMMAND-LIFECYCLE.md`

至少：

```text
VALIDATING
CONFIRMATION
SUBMITTING
ACCEPTED
PENDING
SUCCEEDED
FAILED
UNKNOWN_OUTCOME
CONFLICT
```

---

# 365. `IDEMPOTENCY-AND-CONCURRENCY-UX.md`

至少：

```text
Idempotency-Key
logical action
retry
unknown outcome
revision
If-Match
409
conflict
```

---

# 366. `REALTIME-RESYNC-GOVERNANCE.md`

至少：

```text
transport
sync state
event envelope
revision
duplicate
out-of-order
gap
reconnect
resync
```

---

# 367. `BROWSER-LIFECYCLE-RESILIENCE.md`

至少：

```text
visibility
sleep/resume
online/offline
route leave
abort
polling
subscriptions
```

---

# 368. `DIRTY-FORM-AND-CONFLICT-UX.md`

至少：

```text
base revision
local draft
server change
conflict diff
no auto merge
leave guard
```

---

# 369. `FRONTEND-PERSISTENCE-SECURITY.md`

至少：

```text
memory
sessionStorage allowlist
localStorage restrictions
no secret
no token
environment scoping
logout cleanup
```

---

# 370. `NOTIFICATION-AND-COMMAND-ACTIVITY.md`

至少：

```text
toast
persistent banner
notification center
command activity
incident separation
durable result
```

---

# 371. Implementation Tasks

## Task 1 — Async State Model

统一 `AsyncViewState`。

## Task 2 — Canonical Error Adapter

HTTP/errorCode → `QspApiError`。

## Task 3 — Resource State Helpers

single resource / collection。

## Task 4 — Request Generation / Abort

obsolete response prevention。

## Task 5 — Command State Machine

统一 command lifecycle。

## Task 6 — Idempotency Manager

logical action key lifecycle。

## Task 7 — Retry Policy

GET vs mutation严格分离。

## Task 8 — Unknown Outcome Recovery

status/refetch/same-key path。

## Task 9 — Optimistic Concurrency

revision / If-Match / conflict UX。

## Task 10 — Realtime Client

SSE shared manager。

## Task 11 — Event Dedup / Revision Guard

duplicate/out-of-order。

## Task 12 — Realtime Resync

gap/reconnect/resume。

## Task 13 — Browser Lifecycle

visibility/online/offline/sleep。

## Task 14 — Route Lifecycle

subscriptions/timers/requests cleanup。

## Task 15 — Dirty Forms

route leave / conflict / draft semantics。

## Task 16 — Persistence Policy

session/local storage guardrails。

## Task 17 — Notification Policy

toast/banner/notification/incident separation。

## Task 18 — Command Activity Drawer

async workflow tracking。

## Task 19 — Permission / Capability Refresh

mid-flow revocation safe。

## Task 20 — Environment Isolation

cache/store/subscription invalidation。

## Task 21 — Common Components

第 246 节。

## Task 22 — Client Telemetry

safe errors/realtime/render diagnostics。

## Task 23 — Accessibility

async/error/conflict/realtime。

## Task 24 — Unit Tests

state machines/adapters/stores。

## Task 25 — Playwright

第 345 节 scenarios。

## Task 26 — Traceability

注册 14O requirements。

## Task 27 — Documentation

生成第 362 节文件。

---

# 372. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Async State:
- INITIAL:
- LOADING:
- READY:
- EMPTY:
- STALE:
- ERROR:
- UNAUTHORIZED:
- NOT_FOUND:
- INDETERMINATE:
- prior-data refresh failure:

Error Model:
- canonical DTO:
- error codes:
- 401:
- 403:
- 404:
- 409:
- 412:
- 422:
- 429:
- 5xx:
- network:
- unknown outcome:

Commands:
- state machine:
- local validation:
- confirmation:
- submit:
- accepted:
- pending:
- succeeded:
- failed:
- unknown:
- conflict:
- cancellation:
- result verification:

Idempotency:
- logical action:
- key generation:
- key preservation:
- no new key on unknown:
- no global POST retry:

Concurrency:
- revision:
- ETag/If-Match:
- 409 handling:
- conflict diff:
- no last-write-wins:

Realtime:
- transport state:
- sync state:
- event envelope:
- dedup:
- revision:
- gap detection:
- reconnect:
- resync:
- throttling:
- shared connection:

Browser Lifecycle:
- visibility:
- sleep/resume:
- online/offline:
- route leave:
- abort:
- polling:
- cleanup:

Dirty Forms:
- base revision:
- local draft:
- leave guard:
- server update:
- conflict:
- no auto merge:
- persistence:

Stores:
- session:
- environment:
- operational context:
- realtime:
- notifications:
- command activity:
- no giant app store:

Environment Isolation:
- environment binding:
- switch invalidation:
- production/acceptance separation:

Notifications:
- toast:
- persistent banner:
- notification center:
- command drawer:
- incident separation:
- durable outcomes:

Security:
- no secret storage:
- no token URL:
- no raw HTML:
- no stack trace:
- safe client telemetry:

Accessibility:
- async states:
- errors:
- conflicts:
- realtime:
- toasts:
- banners:

Traceability:
- QSP-14O requirements:
- E2E scenarios:

Documentation:
- ASYNC-STATE-SEMANTICS.md
- COMMAND-LIFECYCLE.md
- IDEMPOTENCY-AND-CONCURRENCY-UX.md
- REALTIME-RESYNC-GOVERNANCE.md
- BROWSER-LIFECYCLE-RESILIENCE.md
- DIRTY-FORM-AND-CONFLICT-UX.md
- FRONTEND-PERSISTENCE-SECURITY.md
- NOTIFICATION-AND-COMMAND-ACTIVITY.md

Tests:
- unit:
- API adapter:
- Pinia:
- SSE:
- browser lifecycle:
- components:
- Playwright:

Verification:
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- architecture tests
- traceability validation

Changed files:
- ...

Deferred:
- offline-first mode
- service-worker mutation queue
- PWA background commands
- client-side distributed locks
- optimistic production mutations
- automatic governance conflict merge

TODO:
- ...

Blockers:
- ...
```

---

# 373. Acceptance Criteria

必须满足：

1. INITIAL ≠ LOADING。
2. LOADING ≠ EMPTY。
3. EMPTY ≠ ERROR。
4. ERROR ≠ STALE。
5. UNKNOWN ≠ FAILED。
6. INDETERMINATE ≠ ERROR。
7. UNAUTHORIZED ≠ NOT_FOUND。
8. disabled ≠ unauthorized。
9. read-only ≠ hidden。
10. HTTP 200 ≠ business complete。
11. HTTP 202 ≠ success。
12. timeout ≠ server did nothing。
13. network error ≠ business failure。
14. submitted ≠ accepted。
15. accepted ≠ completed。
16. completed ≠ desired state verified。
17. Toast ≠ durable evidence。
18. optimistic UI ≠ authoritative state。
19. local validation ≠ backend validation。
20. frontend permission ≠ backend authorization。
21. dialog confirmation ≠ approval。
22. double-click prevention ≠ idempotency。
23. Request ID ≠ Idempotency-Key。
24. revision ≠ timestamp。
25. SSE connected ≠ synchronized。
26. SSE disconnected ≠ backend unhealthy。
27. browser online ≠ API reachable。
28. tab visible ≠ fresh。
29. client cache ≠ source of truth。
30. AsyncViewState完成。
31. prior data refresh fail→STALE完成。
32. legitimate empty完成。
33. skeleton仅initial load完成。
34. snapshot metadata完成。
35. no timestamp-as-revision完成。
36. API connectivity完成。
37. navigator.onLine hint-only完成。
38. canonical errors完成。
39. no message parsing完成。
40. 401/403/404 mapping完成。
41. 409/412 conflict完成。
42. 429 handling完成。
43. 5xx safe details完成。
44. UNKNOWN_OUTCOME first-class完成。
45. CommandState完成。
46. 202→ACCEPTED/PENDING完成。
47. authoritative success完成。
48. browser abort semantics完成。
49. command descriptor完成。
50. one logical action one key完成。
51. same logical retry same key完成。
52. new action new key完成。
53. no global POST retry完成。
54. bounded GET retry完成。
55. mutation default no-auto-retry完成。
56. double-click guard完成。
57. multi-tab correctness backend-based完成。
58. async command tracking完成。
59. polling does not resubmit完成。
60. long-running ≠ failed完成。
61. unknown recovery完成。
62. no new key after unknown完成。
63. Order UNKNOWN domain recovery preserved。
64. success verification完成。
65. Live enable verification完成。
66. Config convergence verification完成。
67. Repair verification完成。
68. optimistic policy完成。
69. no optimistic critical state完成。
70. realtime transport state完成。
71. sync state完成。
72. connected≠synced完成。
73. race-safe bootstrap完成。
74. event envelope完成。
75. eventId dedup完成。
76. subjectRevision guard完成。
77. gap→RESYNC_REQUIRED完成。
78. reconnect+REST resync完成。
79. no reconnect mutation replay。
80. realtime banner完成。
81. default invalidate/refetch完成。
82. bounded high-frequency patch完成。
83. event buffer bounded完成。
84. backpressure完成。
85. visibility lifecycle完成。
86. hidden tab stale处理完成。
87. sleep/resume完成。
88. browser online no mutation replay。
89. offline mutation disabled。
90. no offline command queue。
91. route lifecycle完成。
92. obsolete request ignored。
93. AbortController完成。
94. no post-unmount updates。
95. cache context binding完成。
96. no cross-environment cache pollution。
97. actor change invalidation完成。
98. logout cleanup完成。
99. environment switch hard invalidation完成。
100. optimistic concurrency完成。
101. baseRevision完成。
102. 409 conflict UX完成。
103. no last-write-wins。
104. no auto critical merge。
105. safe conflict diff完成。
106. dirty form完成。
107. leave guard完成。
108. beforeunload完成。
109. memory-only default draft完成。
110. sessionStorage allowlist完成。
111. localStorage restrictions完成。
112. persisted business draft backend-only完成。
113. no sensitive autosave。
114. command drawer完成。
115. command drawer ≠ audit。
116. notifications分层完成。
117. toast not sole critical result。
118. persistent banners完成。
119. 202 wording完成。
120. safe error details完成。
121. global error boundary完成。
122. no mutation retry from error boundary。
123. panel-local failure完成。
124. global safety header independent完成。
125. store architecture完成。
126. no giant appStore。
127. workspace stores完成。
128. resource state types完成。
129. DTO adapter layer完成。
130. no ad-hoc parsing。
131. decimal-string handling完成。
132. UTC parse完成。
133. status dictionary完成。
134. Signal GREEN/RED不等于success/fail完成。
135. UNKNOWN textual完成。
136. permission refresh triggers完成。
137. permission failure disables critical actions。
138. route guard UX-only完成。
139. backend 403 handling完成。
140. capability refresh完成。
141. confirmation summary完成。
142. no force button。
143. button state model完成。
144. disabled reason完成。
145. no cross-tab lock dependency。
146. optional BroadcastChannel non-authority完成。
147. URL safe state完成。
148. no secret/token/idempotency URL。
149. typed query parsing完成。
150. open redirect protection完成。
151. browser history no mutation replay。
152. cursor pagination semantics完成。
153. selection reset完成。
154. critical bulk actions restricted。
155. chart gaps visible。
156. chart throttle完成。
157. accessibility完成。
158. reduced motion完成。
159. no secret browser persistence。
160. no raw HTML error。
161. no auth header logging。
162. safe client telemetry完成。
163. no high-cardinality metrics IDs。
164. no frontend self-heal mutation。
165. common components完成。
166. shared API client完成。
167. shared realtime layer完成。
168. shared interaction layer完成。
169. allowed/forbidden interceptor职责完成。
170. retry policy集中完成。
171. reconnect backoff完成。
172. 429 Retry-After完成。
173. shared SSE connection完成。
174. subscription ownership完成。
175. memory leak tests完成。
176. route leave does not cancel server workflow。
177. refresh restores backend workflow state。
178. no browser-only pending authority。
179. session expiry pending-command recovery完成。
180. permission revocation pending-flow semantics完成。
181. cross-environment safety完成。
182. environment identity unknown blocks critical mutation。
183. form validation layers完成。
184. server field error mapping完成。
185. dirty form + server update完成。
186. Base/Current/Local diff完成。
187. no secret diff。
188. collection realtime refresh policy完成。
189. selection revalidation完成。
190. no cross-page bulk selection default。
191. search GET debounce完成。
192. search abort完成。
193. no debounced mutation。
194. keyboard submit same guards完成。
195. controlled download完成。
196. no unsafe window.open完成。
197. safe error copy完成。
198. no raw response dump。
199. unit state machine tests完成。
200. error mapping tests完成。
201. unknown outcome tests完成。
202. idempotency tests完成。
203. command lifecycle tests完成。
204. 202 tests完成。
205. success verification tests完成。
206. GET retry tests完成。
207. POST no-retry tests完成。
208. realtime tests完成。
209. duplicate tests完成。
210. out-of-order tests完成。
211. gap/resync tests完成。
212. visibility tests完成。
213. sleep resume tests完成。
214. abort tests完成。
215. dirty form tests完成。
216. conflict tests完成。
217. multi-tab tests完成。
218. permission revocation tests完成。
219. environment switch tests完成。
220. offline tests完成。
221. toast semantics tests完成。
222. durable result tests完成。
223. no-storage-secret tests完成。
224. no-URL-secret tests完成。
225. decimal tests完成。
226. UTC time tests完成。
227. frontend architecture tests完成。
228. Loading/Stale E2E完成。
229. Idempotency E2E完成。
230. Unknown Outcome E2E完成。
231. Async 202 E2E完成。
232. Concurrency 409 E2E完成。
233. Duplicate SSE E2E完成。
234. Out-of-Order SSE E2E完成。
235. Resync E2E完成。
236. Browser Resume E2E完成。
237. Mid-flow Permission Revocation E2E完成。
238. Dirty Form Conflict E2E完成。
239. Environment Switch E2E完成。
240. Offline Read-only E2E完成。
241. No Secret Persistence E2E完成。
242. Browser Back No Resubmit E2E完成。
243. traceability登记完成。
244. documentation生成完成。
245. frontend lint通过。
246. frontend typecheck通过。
247. frontend unit tests通过。
248. frontend build通过。
249. Playwright通过。
250. architecture tests通过。
251. traceability validation通过。

---

# 374. Final Constraint

Frontend Async State 必须始终遵循：

```text
INITIAL
→ LOADING
→ READY / EMPTY / ERROR / UNAUTHORIZED / NOT_FOUND / INDETERMINATE
```

如果已有 authoritative snapshot：

```text
refresh failure
→ STALE
```

绝不：

```text
refresh failure
→ EMPTY
```

Command Lifecycle 必须始终遵循：

```text
User Intent
→ Local Validation
→ Confirmation
→ SUBMITTING
→ ACCEPTED / PENDING
→ Authoritative Result
→ SUCCEEDED / FAILED
```

发生网络不确定性：

```text
→ UNKNOWN_OUTCOME
→ authoritative recovery
```

绝不：

```text
timeout
→ assume FAILED
→ create new command
```

Idempotency 必须始终遵循：

```text
one logical action
→ one Idempotency-Key
```

绝不：

```text
retry
→ new key
→ duplicate business effect
```

Concurrency 必须始终遵循：

```text
baseRevision
→ expectedRevision / If-Match
→ backend compare
→ apply or CONFLICT
```

绝不：

```text
stale form
→ last-write-wins
```

Realtime 必须始终遵循：

```text
Transport Connection
→ Snapshot / Revision
→ Event Dedup
→ Revision Guard
→ Gap Detection
→ RESYNC_REQUIRED
→ Authoritative REST Resync
→ SYNCED
```

绝不：

```text
SSE Connected
→ assume current
```

Browser Lifecycle 必须始终遵循：

```text
hidden / sleep / offline / reconnect
→ freshness uncertainty
→ stale
→ resync
```

绝不：

```text
browser resumed
→ trust old in-memory state
```

Frontend Persistence 必须始终遵循：

```text
memory
→ safe ephemeral UI state

sessionStorage
→ harmless allowlisted preferences only

backend
→ durable business drafts / authoritative workflows
```

绝不：

```text
localStorage
→ secret / token / production command / financial authority
```

Notification 必须始终遵循：

```text
Toast
= transient UX feedback

Persistent Banner
= persistent UI condition

Command Activity
= session observation

Incident / Alert
= backend authoritative operational object
```

绝不：

```text
Toast "Success"
→ business truth
```

必须始终成立：

```text
AsyncViewState
= frontend read-state semantics

CommandState
= one user-command observation lifecycle

Idempotency-Key
= identity of one logical mutation

Revision / ETag
= concurrency control evidence

RealtimeConnectionState
= transport condition only

RealtimeSyncState
= whether current projection is synchronized

ResourceState
= frontend projection, never source of truth

DirtyForm
= local uncommitted user edits

CommandActivity
= session-level workflow observation, never Audit

Frontend Interaction Governance
= a consistency layer that preserves backend authority across loading, errors, realtime, retries, browser lifecycle and concurrent operators
```

只有当 QSP 能明确回答：

```text
为什么“没数据”和“加载失败”不是一回事？
为什么已有表格刷新失败以后应该显示STALE而不是清空？
为什么HTTP 202只能显示Accepted/Pending而不能显示Succeeded？
为什么POST timeout以后不能立刻再发一条新命令？
为什么同一个logical retry必须继续用同一个Idempotency-Key？
为什么SSE重新连上以后仍然必须REST resync？
为什么revision 12之后到达revision 11不能覆盖当前状态？
为什么浏览器睡眠恢复后旧页面必须重新验证freshness？
为什么Dialog打开以后权限被撤销，最终submit仍必须被backend拒绝？
为什么Config表单遇到409不能自动覆盖别人刚提交的revision？
为什么Toast永远不能成为Live Enable、Deployment或Restore的唯一结果证据？
为什么localStorage不能变成业务工作流或生产状态的持久化层？
```

QSP 才真正拥有一套可以支撑所有生产 Operator Workspace 的统一前端交互语义，而不是十几个页面各自实现一套互相矛盾的 Loading、Retry、Realtime 和 Success 逻辑。
