# QSP-15Q M14 Operator Console Core Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M14 — Operator Console Core`  
> **Repository**: `qsp/`  
> **Frontend**: `unm/`  
> **Backend Integration**: `unx/` REST `/api/v1` + SSE  
> **Frontend Stack**: Vue 3 / TypeScript / Vite 8 / Node.js 24 LTS / Pinia / Vue Router / Element Plus / Apache ECharts / Vitest / Playwright  
> **Primary Goal**: 在 M0–M13 backend authority 已稳定的前提下，实现完整、可长期运行、backend-authoritative、permission-aware、realtime-resilient、accessible、version-compatible 的 QSP Operator Console Core，并将 Market / Trading / Risk / Strategy / Research / AI / Operations / Release / Security / Data Governance / Diagnostics 等能力连接成统一 Operator 工作面，而不在浏览器中复制或发明任何生产业务 authority。  
> **Primary Source Specs**:
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`
> - `QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md`
> - `QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`
> - `QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md`
> - `QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md`
> - `QSP-14H-AI-Research与Evolution-Workbench-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md`
> - `QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md`
> - `QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md`
> - `QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md`
> - `QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md`
> - `QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md`
> - `QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md`
> **Implementation Governance**:
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md`
> **Entry Condition**: M13 已 `ACCEPTED`；M0–M13 backend APIs / authorities / safety controls / governance foundations 可作为稳定依赖。  
> **Exit Intent**: M14 完成后，所有 Q0 Operator Workspaces 均可路由、核心读取 backend-authoritative、关键治理 command 使用统一安全生命周期、SSE 可恢复、版本兼容、长会话稳定；M15 再把 System Acceptance / RC Evidence backend pipeline 完整接入，M16 再执行正式 Production Readiness & Go-Live Drill。  
> **Critical Boundary**: M14 是操作界面，不是业务 authority。任何页面、Store、Chart、Badge、Toast、Dialog、Route Guard 都不得成为 Trading / Risk / Readiness / Promotion / Live / Security authority。  
> **Production Boundary**: M14 不新增“一键 Enable Live / Go Live / Place Order / Force Sell / Approve Promotion”捷径。M13 仍停在 readiness / preflight dry-run；真实 Production Go-Live execution 留给 M16。

---

# 1. Objective

M14 把现有 backend 能力组织成：

```text
Authenticated Human
→ Session / Permission Snapshot
→ Trusted Environment Context
→ Persistent Safety Context
→ Permission-Aware Navigation
→ Read-Only Authoritative Query
→ Explicit User Intent
→ Typed Governed Command
→ Backend Authorization / Validation / Idempotency / Revision
→ Durable Backend Result
→ REST Refresh / SSE Projection
→ Operator Verification
```

前端永远不能反向变为：

```text
Browser State
→ Business Truth
```

---

# 2. M14 Implementation Order

正式顺序：

```text
App Shell / IA
→ Interaction Governance
→ Design System / Accessibility
→ Frontend Build / Compatibility / Performance
→ Overview
→ Market
→ Trading
→ Risk / Live Safety
→ Strategy
→ Research
→ AI Research
→ Operations
→ Release / Config
→ Identity / Security / Audit
→ Data Integrity / Backup / DR / Lifecycle
→ Acceptance / Evidence Foundation
→ Platform / Time / Supply Chain / Diagnostics
→ Cross-Workspace E2E / Long-Session Acceptance
```

---

# 3. Fundamental Separation

必须永久成立：

```text
Navigation
≠ Authorization

Visible Button
≠ Permission Granted

Hidden Button
≠ Security Boundary

Route Guard
≠ Backend Authorization

Frontend Projection
≠ Source Of Truth

Dashboard
≠ Readiness Engine

Dashboard Healthy
≠ Live Ready

Live Ready
≠ Live Enabled

Live Enabled
≠ Entry Allowed

Entry Allowed
≠ Order Submitted

Signal GREEN
≠ Success

Signal RED
≠ Error

Negative PnL
≠ Incident

Order UNKNOWN
≠ FAILED

HTTP 202
≠ Business Success

HTTP Timeout
≠ Server Did Nothing

Toast Success
≠ Durable Success

Dialog Confirmation
≠ Governance Approval

Double-Click Guard
≠ Idempotency

SSE Connected
≠ State Synchronized

SSE Disconnected
≠ Backend Failed

Browser Online
≠ API Reachable

Route Loaded
≠ Data Ready

EMPTY
≠ ERROR

STALE
≠ ERROR

INDETERMINATE
≠ FAIL

WAIVED
≠ PASS

Frontend Current
≠ API Compatible

API Compatible
≠ User Authorized

Browser Supported
≠ User Authorized

ChunkLoadError
≠ Business Failure

Reload
≠ Command Recovery

Client Cache
≠ Source Of Truth

Chart
≠ Business Calculation

Formatting
≠ Calculation

Rounded Display
≠ Rounded Authority

Open Candle
≠ Closed Candle

Downsampled Series
≠ Strategy Input

Current Champion
≠ Historical Position StrategyVersion

Release
≠ Deployment
≠ Production Acceptance
≠ Readiness
≠ Go-Live
```

---

# 4. M14 Scope

实现：

```text
Typed Route Catalog
QspAppShell
SessionStore
EnvironmentStore
SafetyContextStore
NavigationStore
RealtimeStore
CommandActivityStore
NotificationStore

central API client
error normalization
request/correlation handling
Idempotency-Key lifecycle
revision/ETag handling
command lifecycle
UNKNOWN_OUTCOME handling
dirty forms
browser lifecycle
SSE dispatcher
resync coordinator
environment isolation

Design Tokens
Visual Semantics
shared status/signal/environment components
financial/time formatting
tables
forms
dialogs
charts
accessibility
responsive/density rules

FrontendBuildIdentity
bundle manifest
route splitting
bundle budgets
old-tab detection
API compatibility
ChunkLoadError recovery
browser feature capability
long-session cleanup

Overview workspace
Market workspace
Trading workspace
Risk / Reconciliation / Live Safety workspace
Strategy workspace
Research workspace
AI Research workspace
Operations workspace
Release / Config workspace
Identity / Security / Audit workspace
Data Integrity / Backup / DR / Lifecycle workspace
Acceptance / Evidence foundation workspace
Platform / Time / Supply Chain / Diagnostics workspace

Playwright E2E
cross-browser verification
accessibility tests
long-session tests
bundle verification
```

---

# 5. Explicit Non-Goals

M14 不实现：

```text
browser-side strategy runtime
browser-side PnL authority
browser-side Risk calculation authority
browser-side readiness authority
browser-side order reconstruction
offline trading
offline mutation queue
Service Worker command replay
PWA
mobile-native app
public consumer trading terminal
arbitrary dashboard builder
runtime plugin navigation
remote micro-frontends
third-party runtime JavaScript
AI-controlled navigation
manual generic Buy / Sell terminal
manual arbitrary Exchange order
generic admin SQL console
generic shell console
automatic production Go-Live
automatic Promotion
automatic RiskPolicy activation
M15 acceptance execution backend
M16 real Go-Live execution
```

---

# 6. M14 Work Units

正式拆分：

```text
M14-W01 App Shell / Route / Session / Environment
M14-W02 Interaction State / Command / Realtime Resilience
M14-W03 Design System / Accessibility / Visualization
M14-W04 Frontend Build / Bundle / Browser Compatibility
M14-W05 Operator Overview
M14-W06 Market Monitoring
M14-W07 Trading Operations
M14-W08 Risk / Reconciliation / Live Safety
M14-W09 Strategy Management / Signal / Decision
M14-W10 Research / Experiment / Validation
M14-W11 AI Research / Evolution
M14-W12 Operations / Incidents / Jobs
M14-W13 Release / Deployment / Configuration
M14-W14 Identity / Security / Audit
M14-W15 Data Integrity / Backup / DR / Lifecycle
M14-W16 System Acceptance / Evidence Foundation
M14-W17 Platform / Time / Supply Chain / Diagnostics
M14-W18 Cross-Workspace / Long-Session / Browser Acceptance
M14-EXIT-B01
```

---

# 7. Recommended Batch Plan

```text
M14-W01-B01 Route Catalog / Area Modules
M14-W01-B02 Session / Permission / Capability Projection
M14-W01-B03 Environment Identity / Global Safety Header
M14-W01-B04 App Shell / Navigation / Breadcrumb / Deep Links

M14-W02-B01 AsyncViewState / Query State
M14-W02-B02 Command Lifecycle / Idempotency / UNKNOWN
M14-W02-B03 Revision / Conflict / Dirty Forms
M14-W02-B04 SSE / Revision / Gap / Resync
M14-W02-B05 Browser Visibility / Multi-Tab / Cleanup

M14-W03-B01 Tokens / Semantic Registries
M14-W03-B02 Shared Status / Money / Time Components
M14-W03-B03 Tables / Forms / Dialogs
M14-W03-B04 Chart / Kline / Gap / Marker Governance
M14-W03-B05 Accessibility / Keyboard / Visual Regression

M14-W04-B01 FrontendBuildIdentity / Runtime Compatibility
M14-W04-B02 Route Lazy Loading / Bundle Manifest / Budgets
M14-W04-B03 Static Asset Cache / ChunkLoadError
M14-W04-B04 Browser Matrix / Feature Detection
M14-W04-B05 Long-Session / Memory / Hidden-Tab Performance

M14-W05-B01 Backend Overview Query Projection
M14-W05-B02 Overview Status Matrix / Attention
M14-W05-B03 Overview Freshness / SSE Invalidation

M14-W06-B01 Market Overview / Health / Recovery
M14-W06-B02 Kline Workbench
M14-W06-B03 Indicator / Signal / Edge / Decision Overlay

M14-W07-B01 Portfolio / Position Workbench
M14-W07-B02 Order / Fill Workbench
M14-W07-B03 Intent / ExecutionRequest / Causal Timeline
M14-W07-B04 UNKNOWN / Recovery / Managed Cancel UX

M14-W08-B01 Risk / Limits / Admission Views
M14-W08-B02 Reconciliation / Drift / External Activity
M14-W08-B03 Live Safety / Restriction / Kill Switch

M14-W09-B01 Strategy / Version / Config Views
M14-W09-B02 Signal / Edge / Decision Workbench
M14-W09-B03 Promotion / Champion Governance Views

M14-W10-B01 Backtest / Historical Evidence
M14-W10-B02 Experiment / Parameter Space
M14-W10-B03 Walk-Forward / OOS / Robustness
M14-W10-B04 Shadow / Candidate Validation / Promotion Evidence

M14-W11-B01 AI Session / Context / Artifact
M14-W11-B02 Hypothesis / Counterfactual / Proposal
M14-W11-B03 Mutation / Evolution
M14-W11-B04 Research Program / Tool Audit / Budget / Memory

M14-W12-B01 Alerts / Incidents
M14-W12-B02 Jobs / Attempts / Queue / Worker
M14-W12-B03 Capacity / Health / Runbook Navigation

M14-W13-B01 Release / RC / Artifact Identity
M14-W13-B02 Change / Deployment / Migration / Rollback
M14-W13-B03 Config / Feature Flags / Drift
M14-W13-B04 Readiness / Preflight Read-Only Foundation

M14-W14-B01 Principal / Role / Permission
M14-W14-B02 Credential Metadata / Environment Safety
M14-W14-B03 Audit / Actor Snapshot / Access Review

M14-W15-B01 Integrity Findings / Repair Plans
M14-W15-B02 Backup / Restore / DR
M14-W15-B03 Retention / Archive / Purge / Hold / Privacy

M14-W16-B01 Acceptance Route / Capability-Aware Foundation
M14-W16-B02 Requirement / Evidence Read Models Available Pre-M15
M14-W16-B03 Explicit NOT_AVAILABLE Contract For Missing M15 Capabilities

M14-W17-B01 Clock / Time Health
M14-W17-B02 Runtime Identity / Build / Drift
M14-W17-B03 Supply Chain / SBOM / Dependency Evidence
M14-W17-B04 Read-Only Diagnostics

M14-W18-B01 Cross-Workspace Deep Link E2E
M14-W18-B02 Production-Sensitive Command E2E
M14-W18-B03 SSE / Sleep / Resume / Old-Tab E2E
M14-W18-B04 Accessibility / Browser Matrix
M14-W18-B05 Long-Session / Bundle / Memory Acceptance

M14-EXIT-B01
```

---

# 8. Risk Classification

```text
W01 R2
W02 R3
W03 R2
W04 R2
W05 R2
W06 R2
W07 R3
W08 R3
W09 R3
W10 R2
W11 R3
W12 R3
W13 R3
W14 R3
W15 R3
W16 R2
W17 R2
W18 R3
```

R3 的原因不是浏览器能成为 authority，而是：

```text
UI can initiate production-sensitive backend commands
and can dangerously misrepresent UNKNOWN / stale / permission / safety states
```

---

# 9. Frontend Directory Baseline

推荐：

```text
unm/src/
├── app/
│   ├── router/
│   ├── shell/
│   ├── stores/
│   ├── realtime/
│   ├── compatibility/
│   └── bootstrap/
├── api/
│   ├── client/
│   ├── contracts/
│   ├── adapters/
│   └── generated/
├── components/
│   ├── core/
│   ├── status/
│   ├── data/
│   ├── forms/
│   ├── charts/
│   └── commands/
├── design/
│   ├── tokens/
│   ├── semantics/
│   └── formatters/
├── workspaces/
│   ├── overview/
│   ├── market/
│   ├── trading/
│   ├── strategies/
│   ├── research/
│   ├── operations/
│   ├── release/
│   ├── governance/
│   └── system/
└── shared/
```

不要建立：

```text
one giant store
one giant api.ts
one giant dashboard.vue
```

---

# 10. M14-W01 — Primary Navigation

一级 IA 固定：

```text
Overview
Market
Trading
Strategies
Research
Operations
Release
System
Audit
```

---

# 11. Navigation Is Task-Oriented

禁止直接映射：

```text
market
portfolio
strategy
trading
research
backtest
```

后端package为菜单。

---

# 12. Typed Route Catalog

至少：

```ts
interface QspRouteDefinition {
  name: string;
  path: string;
  area: string;
  title: string;
  readPermission?: string;
  productionSensitive: boolean;
  featureCapability?: string;
  parent?: string;
  entityType?: string;
  lazyComponent: () => Promise<unknown>;
}
```

实际类型以项目风格调整。

---

# 13. Route Catalog Is Frontend Navigation Authority

但：

```text
not security authority
```

---

# 14. Initial Key Routes

至少：

```text
/overview

/market
/market/klines
/market/health
/market/recovery

/trading/portfolio
/trading/positions
/trading/positions/:positionId
/trading/orders
/trading/orders/:orderId
/trading/fills
/trading/intents
/trading/execution-requests
/trading/risk
/trading/reconciliation

/strategies
/strategies/:strategyId
/strategies/:strategyId/versions/:strategyVersionId
/strategies/champion
/strategies/signals
/strategies/decisions
/strategies/decisions/:decisionId
/strategies/promotion

/research/backtests
/research/experiments
/research/walk-forward
/research/shadow
/research/ai
/research/hypotheses
/research/evolution
/research/memory

/operations/observability
/operations/alerts
/operations/incidents
/operations/jobs
/operations/workers
/operations/capacity
/operations/live

/release/releases
/release/changes
/release/deployments
/release/configuration
/release/feature-flags
/release/migrations
/release/readiness

/governance/identity
/governance/roles
/governance/permissions
/governance/credentials
/governance/audit

/system/integrity
/system/backups
/system/dr
/system/lifecycle
/system/acceptance
/system/evidence
/system/time
/system/runtime
/system/builds
/system/supply-chain
/system/dependencies
/system/diagnostics
```

最终具体route names服从 canonical 14A–14N。

---

# 15. QspAppShell

必须至少：

```text
AppHeader
Sidebar
PageHeader
GlobalContextBar
RouterView
GlobalCriticalBanner
CommandActivityDrawer
NotificationArea
```

---

# 16. Production Identity Always Visible

当：

```text
environment=PRODUCTION
```

所有页面都必须持续显示：

```text
PRODUCTION
```

文字。

不能只靠：

```text
red background
```

---

# 17. Environment Identity Source

来自：

```text
trusted backend runtime/deployment metadata
```

不能来自：

```text
hostname guess
URL substring
localStorage preference
```

---

# 18. Unknown Environment

如果无法确定：

```text
UNKNOWN
```

production-sensitive mutation：

```text
blocked
```

---

# 19. Account Context

Live/Trading页面必须明确：

```text
environment
exchange
account binding
```

---

# 20. Global Safety Header

持久展示：

```text
Environment
Account
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
LiveReadiness
Frontend/API Compatibility
Realtime Sync State
```

---

# 21. Global Safety Header ≠ Readiness Engine

只显示backend projection。

---

# 22. SessionStore

只存：

```text
authenticated principal metadata
actor type
permissionCodes
session freshness
```

---

# 23. Do Not Hardcode Role Name

禁止：

```ts
if (role === 'LIVE_ADMIN')
```

判断业务能力。

使用：

```text
permissionCodes / backend capability DTO
```

---

# 24. Permission Refresh

production-sensitive command前：

```text
refresh capability / permission snapshot
```

若policy要求。

---

# 25. Direct URL

无read permission：

```text
403/UNAUTHORIZED page
```

不能只靠sidebar隐藏。

---

# 26. Feature Flag

只影响：

```text
feature availability
```

不影响：

```text
authorization
```

---

# 27. EntityRouteRegistry

统一：

```text
Order → order detail
Position → position detail
StrategyVersion → version detail
Incident → incident detail
Release → release detail
BuildIdentity → build detail
Evidence → evidence detail
```

---

# 28. Deep Links

必须：

```text
stable
reload-safe
permission-aware
```

---

# 29. Breadcrumbs

由：

```text
Route Catalog metadata
```

驱动。

---

# 30. Back Context

从列表进入详情：

```text
filter/sort/cursor context
```

尽可能URL化。

---

# 31. URL Must Not Contain

```text
secret
token
credential material
mutation body
raw PII
```

---

# 32. GET Page Load Is Read-Only

route enter / refresh不得触发：

```text
Recovery
Repair
Job execution
Exchange query side effect beyond ordinary read API
Exchange mutation
AI invocation
Deployment
Promotion
Config activation
Live enable
```

---

# 33. M14-W02 — State Layers

至少分：

```text
Transport State
Query State
Business State
Command State
```

---

# 34. Canonical AsyncViewState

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

# 35. EMPTY

仅在：

```text
successful authoritative response
+ legitimately no content
```

显示。

---

# 36. Prior Data + Refresh Failure

必须：

```text
keep prior snapshot
→ STALE
→ show refresh error
```

绝不清空为EMPTY。

---

# 37. Skeleton

只用于：

```text
initial LOADING with no prior snapshot
```

---

# 38. Snapshot Metadata

公共模型至少：

```text
observedAt
asOf
subjectRevision
snapshotRevision
freshness
requestId
correlationId
```

字段来自backend contract。

---

# 39. Revision Is Opaque

前端不要假设：

```text
revision = integer
```

---

# 40. Timestamp ≠ Revision

禁止通过：

```ts
incoming.updatedAt > current.updatedAt
```

替代正式revision。

---

# 41. Browser Time

只用于：

```text
relative display
```

权威freshness来自backend metadata/policy。

---

# 42. QspApiErrorKind

至少统一：

```text
AUTHENTICATION_REQUIRED
AUTHORIZATION_DENIED
VALIDATION
CONFLICT
PRECONDITION_FAILED
IDEMPOTENCY_CONFLICT
BUSINESS_REJECTED
UNKNOWN_OUTCOME
RATE_LIMITED
SERVICE_UNAVAILABLE
NETWORK
NOT_FOUND
INTERNAL
INDETERMINATE
```

---

# 43. No Error Message Parsing

前端逻辑必须基于：

```text
errorCode / HTTP status / typed details
```

---

# 44. CommandState

统一：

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

# 45. Command Lifecycle

```text
User Intent
→ Local Validation
→ Capability Refresh
→ Confirmation if required
→ SUBMITTING
→ backend response
→ ACCEPTED/PENDING
→ poll/SSE/refetch
→ authoritative verification
→ SUCCEEDED/FAILED
```

---

# 46. HTTP 202

映射：

```text
ACCEPTED / PENDING
```

不是SUCCEEDED。

---

# 47. Mutation Timeout

如果request可能已到server：

```text
UNKNOWN_OUTCOME
```

不能FAILED。

---

# 48. UNKNOWN_OUTCOME

必须：

```text
preserve same logical action identity
show persistent state
offer authoritative status/recovery path
```

---

# 49. One Logical Action One Idempotency-Key

---

# 50. Same Logical Retry Same Key

如果正式API允许transport retry：

```text
same key
```

---

# 51. New User Intent New Key

---

# 52. No Global POST Retry

禁止 axios/fetch middleware：

```text
retry every POST
```

---

# 53. GET Retry

可对safe read：

```text
bounded
```

---

# 54. Double Click

UI guard是：

```text
UX
```

真正幂等仍backend。

---

# 55. Optimistic Mutation

以下默认禁用：

```text
Live control
Risk
Promotion
Deployment
Config activation
Credential governance
Order recovery/cancel
Restriction clear
```

---

# 56. Success Verification

例如：

```text
POST accepted
→ refetch subject
→ verify revision/state
→ SUCCEEDED
```

---

# 57. Conflict

`409/412`：

```text
CONFLICT
→ refetch current authoritative state
→ show differences
→ require operator review
```

不能：

```text
last-write-wins
```

---

# 58. Dirty Form

至少记录：

```text
baseRevision
localDraft
dirtyFields
serverRevision
```

---

# 59. Dirty Form + Server Change

显示：

```text
conflict
```

不自动merge production-sensitive config。

---

# 60. Route Leave

dirty critical form：

```text
explicit warning
```

---

# 61. Frontend Persistence

允许：

```text
harmless UI preference
```

禁止 localStorage：

```text
secret
access token unless auth framework formally requires secure approved storage
production command
financial authority
pending Order truth
Risk state
Live state
```

---

# 62. SSE Transport State

至少：

```text
DISCONNECTED
CONNECTING
CONNECTED
RECONNECTING
FAILED
```

---

# 63. Realtime Sync State

独立：

```text
UNSYNCED
RESYNCING
SYNCED
STALE
```

---

# 64. CONNECTED ≠ SYNCED

---

# 65. SSE Event

至少使用：

```text
eventId
eventType
schemaVersion
subjectRef
subjectRevision
occurredAt
payload
```

按12I formal contract。

---

# 66. Event Dedup

same eventId：

```text
one projection effect
```

---

# 67. Out-Of-Order

收到低revision：

```text
ignore or resync
```

不能回退state。

---

# 68. Gap

检测：

```text
RESYNC_REQUIRED
```

---

# 69. Reconnect

```text
connect
→ RESYNCING
→ REST authoritative snapshot
→ SYNCED
```

---

# 70. Browser Sleep / Resume

长时间hidden/sleep后：

```text
mark affected projection stale
→ resync
```

---

# 71. Environment Switch

必须：

```text
cancel requests
close/rebind SSE
clear environment-scoped stores
clear command activities that cannot safely cross context
reload permissions/capabilities
reload snapshots
```

---

# 72. Multi-Tab

不实现browser distributed lock。

正确性依赖：

```text
backend revision
idempotency
authorization
```

---

# 73. Toast

只：

```text
transient feedback
```

---

# 74. Persistent Conditions

例如：

```text
UNKNOWN Order
STALE data
Live restriction
old frontend
```

不能只toast。

---

# 75. M14-W03 — Semantic Layers

必须区分：

```text
System Status
Signal
Severity
Financial Sign
Environment
Execution Mode
Action Risk
```

---

# 76. Color ≠ State

所有关键状态：

```text
text + icon/shape + color
```

---

# 77. Signal

```text
GREEN
RED
NEUTRAL
```

使用：

```text
QspSignalBadge
```

不能用success/error badge。

---

# 78. UNKNOWN / STALE / INDETERMINATE

绝不能映射为：

```text
success/healthy green
```

---

# 79. Production Environment

必须有文字：

```text
PRODUCTION
```

及非颜色提示。

---

# 80. Design Tokens

至少：

```text
primitive tokens
semantic tokens
component tokens
density tokens
typography tokens
```

---

# 81. Shared Components

至少：

```text
QspStatusBadge
QspSeverityBadge
QspSignalBadge
QspEnvironmentBadge
QspModeBadge
QspTechnicalId
QspHash
QspMoney
QspQuantity
QspPrice
QspPercentage
QspTimestamp
QspDuration
QspMetric
QspDataTable
QspCriticalBanner
QspAsyncState
QspCommandStatus
QspAccessibleChart
QspChartDataTable
```

---

# 82. Decimal Authority

API decimal：

```text
string
```

前端不得转JS Number进行：

```text
authoritative financial arithmetic
```

---

# 83. Presentation Formatting

formatter应：

```text
preserve sign
group integer digits
apply presentation precision only
allow exact raw copy
never mutate raw value
```

---

# 84. No Blanket Fixed Scale

不同：

```text
money
price
quantity
fee
percentage
```

使用presentation policy。

---

# 85. Copy Exact

技术详情页应允许copy：

```text
exact backend decimal string
```

---

# 86. Chart Number Conversion

若ECharts需要Number：

```text
DecimalString
→ presentation-only chart adapter
→ Number for rendering
```

必须明确：

```text
chart coordinates are not financial authority
```

tooltip可同时保留raw string。

---

# 87. Time

canonical：

```text
UTC Instant
```

---

# 88. Local Time

只作为presentation。

可同时显示：

```text
local
UTC
```

在审计/交易详情中。

---

# 89. Kline Visualization

必须区分：

```text
OPEN / provisional candle
CLOSED candle
missing interval gap
recovery/backfill origin when relevant
```

---

# 90. No Silent Interpolation

Market gap必须可见。

---

# 91. Signal / Edge / Decision Markers

Chart marker必须不同：

```text
Signal state
Signal Edge
StrategyDecision
TradingIntent
Order
Fill
```

不能用一个buy/sell icon代表全链。

---

# 92. Downsampling

只用于显示。

不能回写：

```text
strategy input
metric
decision
```

---

# 93. Tables

必须：

```text
server cursor pagination
bounded DOM
explicit sort
critical columns
stale/error display
```

---

# 94. Responsive

desktop primary。

窄屏可重排，但不能静默隐藏：

```text
environment
Live
Guard
restriction
UNKNOWN
critical risk
```

---

# 95. Accessibility Target

开发目标：

```text
WCAG 2.2 AA
```

不是外部认证声明。

---

# 96. Keyboard

所有关键controls：

```text
keyboard reachable
visible focus
accessible name
```

---

# 97. Dialog

必须：

```text
focus trap
return focus
action title
target
environment
reason/context
```

---

# 98. Chart Accessibility

重要chart必须有：

```text
text summary / data table
```

不能tooltip-only。

---

# 99. Reduced Motion

尊重用户prefers-reduced-motion。

---

# 100. Visual Regression

必须：

```text
deterministic viewport
timezone
fixture
animation disabled
reviewed baselines
```

Visual PASS ≠ functional PASS。

---

# 101. M14-W04 — FrontendBuildIdentity

production frontend必须包含：

```text
frontendBuildId
sourceRevision
dirtyState
buildTimestamp metadata
dependencyLockHash
bundleManifestHash
supportedApiMajor
contractCompatibility metadata
```

---

# 102. Source Revision ≠ Frontend Build Identity

---

# 103. Runtime Identity

UI可查看：

```text
loaded frontend build
backend current build
deployed release
API contract revision
```

---

# 104. Compatibility State

至少：

```text
CURRENT
OUTDATED_COMPATIBLE
OUTDATED_RELOAD_RECOMMENDED
INCOMPATIBLE
UNKNOWN
```

---

# 105. Production Mutation Compatibility

当：

```text
INCOMPATIBLE
or UNKNOWN
```

production-critical mutation默认：

```text
blocked
```

---

# 106. Old Tab Banner

必须持久提示。

---

# 107. No Surprise Reload

禁止自动hard reload当：

```text
dirty critical form
UNKNOWN_OUTCOME
unreconciled command
unsaved non-durable draft
```

---

# 108. Reload ≠ Cancel

---

# 109. ChunkLoadError

专门分类。

标准：

```text
detect
→ check frontend identity
→ determine mismatch/network/cache
→ safe reload prompt
```

---

# 110. No POST Replay On Chunk Error

---

# 111. No Infinite Reload Loop

记录单次recovery marker。

---

# 112. Static Assets

```text
content-hashed assets → immutable cache
HTML entry → revalidate / non-immutable
```

---

# 113. No Service Worker V1

---

# 114. No Arbitrary CDN JavaScript

---

# 115. Source Maps

production public source map默认：

```text
OFF
```

---

# 116. Route Splitting

top-level workspaces：

```text
lazy load
```

---

# 117. Heavy Dependencies

ECharts / research-heavy modules：

```text
must not inflate unrelated critical routes
```

---

# 118. Bundle Manifest

machine-readable。

---

# 119. Bundle Budget

CI监控：

```text
initial JS
initial CSS
workspace chunks
large vendor chunks
```

---

# 120. Budget Breach

不能silent ignore。

---

# 121. Browser Policy

至少验证：

```text
Chromium
Firefox
WebKit engine
```

Playwright WebKit不声明：

```text
Safari certified
```

---

# 122. Feature Detection

production mutation所需API缺失：

```text
affected action blocked
```

而不是：

```text
unsupported browser = unauthorized
```

---

# 123. Long Session

必须测试：

```text
route enter/leave
SSE reconnect
timer cleanup
ECharts dispose
AbortController cleanup
buffer bounds
notification bounds
```

---

# 124. Hidden Tab

减少非必要：

```text
chart rendering
polling
high-frequency processing
```

但不能停止关键：

```text
safety synchronization logic
```

---

# 125. M14-W05 — Overview

`/overview` 是：

```text
read-only cross-domain operational projection
```

---

# 126. Overview Backend Query

如果M13之前没有统一projection：

实现：

```text
OperatorOverviewQueryFacade
```

只通过：

```text
public module query APIs
```

不得跨模块读internal repository。

---

# 127. Overview Is Partial-Safe

某section失败：

```text
section ERROR / STALE / INDETERMINATE
```

整个dashboard不必500。

---

# 128. Overview Snapshot

每section有：

```text
asOf
freshness
sourceRevision
status
```

---

# 129. Overview Must Show

至少：

```text
Environment / Account
Live / Guard / Restriction / Readiness
UNKNOWN Orders
Portfolio / Equity / PnL / Capital Utilization
Open Positions
Market readiness / last closed Kline / gaps
Private stream
Reconciliation
Risk entry state
Champion
Signal / Edge / last Decision
Incidents / Alerts
Integrity
Clock
PostgreSQL / Redis / Jobs
Capacity
Deployed Release
Production Readiness
Frontend compatibility
```

---

# 130. No Overall Health Score

禁止：

```text
System Health 97%
```

---

# 131. Attention Items

可计算：

```text
UNKNOWN Order
critical Incident
stale reconciliation
market gap
unsafe clock
integrity blocker
config drift
DB critical pressure
old incompatible frontend
```

但：

```text
Attention clear ≠ safe to trade
```

---

# 132. Attention Dismiss

backend critical facts不能被前端“dismiss为消失”。

---

# 133. M14-W06 — Market Workspace

必须展示：

```text
instrument
timeframe
source
latest closed Kline
current open Kline
readiness
freshness
gaps
recovery state
provenance
```

---

# 134. Initial Default

可默认：

```text
BTCUSDT
15m
```

但：

```text
not hardcoded into component/type names
```

---

# 135. Market Closed-Candle Semantics

formal strategy input：

```text
closed candles only
```

UI必须清晰区分open candle。

---

# 136. Kline Workbench

至少：

```text
OHLCV
taker buy volume/ratio when available
indicators
signal state
signal score
signal edge
strategy decision markers
```

---

# 137. Recovery Replay

必须显示origin。

不能把：

```text
recovery replay edge
```

视觉上当：

```text
fresh live trigger
```

---

# 138. Gap

缺失Kline：

```text
visible
```

不得插值隐藏。

---

# 139. Market Page GET

不得自动：

```text
start recovery
```

---

# 140. Recovery Command

如果backend提供typed operator recovery request：

必须显式button + permission + idempotency + state。

---

# 141. M14-W07 — Trading Workspace

UI围绕：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ CapitalReservation
→ ExecutionRequest
→ Order
→ Fill
→ Position
→ Portfolio/PnL
```

---

# 142. No Generic Buy/Sell

禁止：

```text
Buy BTC
Sell BTC
Place Market Order
```

通用按钮。

---

# 143. Portfolio

显示backend提供：

```text
available capital
frozen capital
position capital
realized PnL
unrealized PnL
equity
capital utilization
```

---

# 144. No Frontend PnL Recalculation

---

# 145. Position

必须显示：

```text
Position id
state
origin StrategyVersion
remaining quantity
cost basis
entry fills
exit fills
realized/unrealized facts
pending entry/exit
dust
```

---

# 146. Current Champion Does Not Relabel Position

---

# 147. Order

至少：

```text
Order ID
ExecutionRequest
clientOrderId
exchangeOrderId
side
type
requested/normalized quantity
status
submit outcome
submit attempts
exchange observations
recovery
timestamps
```

---

# 148. UNKNOWN Order

必须persistent critical presentation：

```text
UNKNOWN
do not retry as new order
recovery required
```

---

# 149. No Retry-New-Order UI

---

# 150. Fill

显示：

```text
exchangeTradeId
actual quantity
actual price
actual fee amount
fee asset
feeQuoteValue
executedAt
```

---

# 151. Configured Fee ≠ Actual Fee

UI明确区分。

---

# 152. Partial Fill

不能显示成full complete。

---

# 153. Managed Cancel

如果backend允许：

```text
Cancel Requested ≠ Cancelled
```

UI必须进入command pending/unknown lifecycle。

---

# 154. Recovery

typed：

```text
Recover Order
```

只能调用正式recovery API。

不提供：

```text
Mark Filled
Mark Failed
Mark Cancelled
Release Reservation
```

---

# 155. Cross-Entity Timeline

按：

```text
event/occurred/executed time + stable identity
```

展示。

不能依赖DB insert order作为业务顺序。

---

# 156. M14-W08 — Risk Workspace

必须展示：

```text
Active RiskPolicy
policy version/hash
current risk snapshot
entry admission
risk utilization
limits
breaches
risk reservations
```

---

# 157. Risk Result

前端只呈现：

```text
backend reason codes
```

不重算。

---

# 158. Reconciliation

展示：

```text
run
freshness
status
exchange balance observations
QSP managed quantities
mismatches
external activity
unresolved items
```

---

# 159. Reconciliation ≠ Repair

页面不能把：

```text
mismatch
→ Fix
```

作为generic按钮。

---

# 160. Live Safety Page

同时展示：

```text
LiveTradingControl
Guard
OperationalRestriction
Readiness
Kill Switch state
Clock
Integrity
Reconciliation
UNKNOWN Orders
```

---

# 161. Restriction Semantics

必须区分：

```text
cause RECOVERED
restriction CLEARED
Guard ARMED
Live ENABLED
```

---

# 162. Kill Switch

若正式command存在：

必须：

```text
always high visibility
backend-authorized
idempotent
reasoned
audited
```

---

# 163. Kill Switch Does Not Mean

```text
force sell
cancel all
```

---

# 164. Permission-Increasing Safety Commands

M14不得自创：

```text
Clear All Restrictions
Arm Guard
Enable Live
```

快捷操作。

只在backend M16 formal workflow提供能力后集成。

---

# 165. M14-W09 — Strategy Workspace

必须显示：

```text
Strategy
StrategyVersion
ConfigSnapshot
status
definition/config hashes
lineage
frozen state
Champion
Promotion evidence
```

---

# 166. Version Editing

不可：

```text
edit frozen Candidate / Champion in place
```

---

# 167. DRAFT

可通过正式typed API修改。

---

# 168. Signal Workbench

显示：

```text
READINESS
GREEN/RED/NEUTRAL
score
previous state
edge
origin
asOf Kline
StrategyVersion
```

---

# 169. GREEN ≠ BUY_TRIGGER

UI分别显示：

```text
Signal State
Signal Edge
Decision
```

---

# 170. Edge ≠ Order

---

# 171. Decision Detail

必须展示：

```text
StrategyVersion
Kline
Indicators
Signal
Edge
ReasonCodes
Decision
runtime revision
```

---

# 172. Promotion

显示：

```text
Backtest
WalkForward
Shadow
Promotion Gate
Human approval
Champion switch
```

明确阶段。

---

# 173. No Highest-Return Winner UI

---

# 174. M14-W10 — Research

Backtest workspace显示：

```text
HistoricalDataset provenance
StrategyVersion
RuntimeRevision
ExecutionModel
Run
Metrics
Evaluator result
```

---

# 175. Backtest Success ≠ Evaluator PASS

---

# 176. Experiment

显示：

```text
ParameterSpace
Candidate count
runs
evaluation
failure/inconclusive
```

---

# 177. No Winner Label

可做：

```text
sortable factual comparison
```

不能定义：

```text
BEST
WINNER
```

---

# 178. Walk-Forward

必须区分：

```text
IS
OOS
window
aggregate OOS
robustness
```

---

# 179. Shadow

显示：

```text
candidate set
window
shadow execution
metrics
promotion evidence
```

明确：

```text
no production order
```

---

# 180. Candidate Validation

显示：

```text
Backtest
→ WalkForward
→ Shadow
```

及：

```text
PASS / FAIL / INDETERMINATE
```

---

# 181. M14-W11 — AI Research

必须持续显示：

```text
AI Research ≠ Production Authority
```

---

# 182. AI Session

显示：

```text
purpose
context hash
prompt version
model/config metadata
request/response status
artifacts
usage
```

---

# 183. Claim Presentation

区分：

```text
QSP Fact
AI Interpretation
Hypothesis
Recommendation
Counterfactual
```

---

# 184. Evidence Citation

claim可展开：

```text
source ref
hash
scope
metric/value
```

---

# 185. Proposal

必须显示：

```text
Proposal
MutationPlan
Materialized DRAFT
Candidate
```

为不同对象。

---

# 186. AI Proposal ≠ Candidate

---

# 187. Mutation Plan

显示typed changes。

禁止前端raw JSON patch editor。

---

# 188. Research Program

显示：

```text
AutonomyLevel
PermissionProfile
Budget
Tasks
Human Gates
Tool Invocations
Stop Conditions
```

---

# 189. Tool Denial

高可见：

```text
DENIED
reason
```

---

# 190. No Production CTA In AI

不得：

```text
Go Live
Place Order
Approve Promotion
Activate Risk
```

---

# 191. Evolution

显示：

```text
Campaign
Generation
Candidates
Validation outcomes
Memory feedback
```

不显示：

```text
Winner
Best
```

---

# 192. M14-W12 — Operations

Alert：

```text
active / recovered
```

Incident：

```text
open / resolved
```

必须分开。

---

# 193. Alert Recovered ≠ Incident Resolved

---

# 194. Incident Detail

显示append-only timeline：

```text
detector facts
alerts
restrictions
operator actions
recovery evidence
resolution
```

---

# 195. Jobs

显示：

```text
Schedule
Job
Attempt
Lease
FencingToken
RetryClass
Queue
Deadline
Dead Letter
```

---

# 196. Job Retry UX

若：

```text
retryClass=NEVER
```

绝无generic Retry按钮。

---

# 197. Execution Job

必须明确：

```text
domain recovery required
```

而不是：

```text
Retry Job
```

---

# 198. Workers

read-only：

```text
worker pool
capacity
lease counts
queue depth
```

不做：

```text
kill arbitrary thread
restart JVM
```

---

# 199. Capacity

显示：

```text
DB
Redis
job queues
worker pools
```

及：

```text
NORMAL/WARNING/HIGH/CRITICAL/UNKNOWN
```

---

# 200. M14-W13 — Release

显示：

```text
SourceRevision
BuildIdentity
ArtifactDigest
SBOM/Provenance
ReleaseCandidate
Release
Deployment
```

---

# 201. Same Commit ≠ Same Build

UI必须显示独立BuildIdentity。

---

# 202. No `latest`

Artifact必须显示digest。

---

# 203. Change / Deployment

明确：

```text
ChangeRequest
Approval
DeploymentPlan
Backup
Migration
DeploymentRun
PostVerification
Rollback
```

---

# 204. Deployment Success ≠ Live Ready

---

# 205. Config

显示：

```text
Definition
Current Snapshot revision/hash
ChangeSet
Validation
Activation
Convergence
Drift
```

---

# 206. Feature Flag

必须旁注/语义上明确：

```text
not Live / Risk / RBAC authority
```

---

# 207. Readiness

M14只消费M13：

```text
ReadinessRequirement
Evidence
PASS/FAIL/STALE/INDETERMINATE/WAIVED
blockers
context hash
review
preflight dry-run
```

---

# 208. No Readiness Score

---

# 209. M14 Go-Live Page

M14阶段最多：

```text
plan/readiness/preflight read-only foundation
```

真实production：

```text
Guard ARM / Live ENABLE
```

按钮不得激活，直到M16正式backend capability存在。

---

# 210. M14-W14 — Identity

显示：

```text
issuer
subject
display metadata
roles
permissions
assignments
```

---

# 211. Identity Key

UI不能把email当stable identity。

---

# 212. Role ≠ Wildcard

SYSTEM_ADMIN不要渲染为：

```text
All Permissions Automatically
```

除非backend明确permission list如此。

---

# 213. Credential Page

只显示：

```text
profile
environment
status
masked alias
rotation metadata
health
```

---

# 214. Credential Page Must Never Show

```text
API key plaintext
secret
token
```

---

# 215. Audit

必须显示：

```text
effectiveActor
initiatorActor
actorType
historical actor snapshot
action
target
outcome
reason
correlation
```

---

# 216. Audit Historical Stability

当前role变化不能重写历史显示语义。

---

# 217. Denied Action

也应可审计查看。

---

# 218. M14-W15 — Integrity

显示：

```text
Finding
Rule
severity
state
evidence
affected subjects
repairability
restriction linkage
```

---

# 219. Finding Resolved ≠ Live Reenabled

---

# 220. Repair Plan

必须展示：

```text
typed plan
preconditions
verification
```

不提供：

```text
Edit DB Row
```

---

# 221. Backup

显示：

```text
BackupRun
Manifest
Digest
Verification
Restore drill evidence
```

---

# 222. Backup ≠ Restore Verified

---

# 223. Restore / DR

显示：

```text
RestorePoint
RECOVERY_MODE
Redis rebuild
reconciliation
tombstone replay
integrity
cutover
```

---

# 224. Restore Complete ≠ Live

---

# 225. Lifecycle

显示：

```text
RetentionPolicy
Archive
Purge
Hold
Privacy Action
Lifecycle journal
```

---

# 226. Purge Button

必须只存在于正式typed plan/approval workflow。

不能：

```text
Delete Rows
```

---

# 227. M14-W16 — Acceptance Workspace Ordering Problem

M14 在 M15 之前实施，因此必须明确：

```text
Frontend route/workspace contract can exist
before M15 acceptance backend is fully implemented.
```

---

# 228. No Fake Acceptance Data

如果 M15 backend capability尚不存在：

必须显示：

```text
BACKEND_CAPABILITY_NOT_AVAILABLE
```

或formal capability DTO对应状态。

不得显示：

```text
PASS
0 scenarios
No issues
```

假装系统验收为空。

---

# 229. Capability-Aware Runtime

M14 Acceptance workspace必须先查询：

```text
backend capability / contract availability
```

---

# 230. Pre-M15 Allowed Content

可读取M13已有：

```text
Quality evidence
Performance evidence
Supply-chain evidence
Readiness evidence
Release metadata
```

但不能称为：

```text
SystemAcceptanceGate
ReleaseCoverageGate
RC ValidationGate
EvidencePack
```

除非对应M15 authority已存在。

---

# 231. Pre-M15 Route

`/system/acceptance`：

可路由、可解释缺失能力、可显示：

```text
M15 backend not yet installed
```

这不是ERROR。

---

# 232. M15 Activation

M15实施后：

```text
same workspace contracts
→ enable acceptance/traceability/evidence pages
```

不应重做整个App Shell。

---

# 233. Acceptance Status Semantics

未来必须区分：

```text
SystemAcceptanceGate
ReleaseCoverageGate
RC ValidationGate
EvidencePack validity
```

不能一个“Release Green”。

---

# 234. M14-W17 — Time

显示：

```text
Host clock
Exchange clock observation
DB clock
ClockHealth
sample age
offset
policy
```

---

# 235. Clock SAFE ≠ Live Ready

---

# 236. Runtime Identity

显示：

```text
RuntimeInstance
ProcessGeneration
BuildIdentity
ArtifactDigest
RuntimeRevision
SchemaVersion
ConfigRevision/Hash
```

---

# 237. Runtime Drift

必须明确：

```text
expected vs observed
```

不自动fix。

---

# 238. Supply Chain

显示：

```text
Build Input
Dependencies
SBOM
Provenance
Vulnerability
License
Exceptions
Gate
```

---

# 239. WAIVED Vulnerability ≠ RESOLVED

---

# 240. Diagnostics

read-only：

```text
runtime metadata
JVM safe summaries
thread count
pool summary
DB/Redis connectivity summary
queue state
frontend/backend build compatibility
```

---

# 241. Diagnostics Must Not Provide

```text
shell
jcmd arbitrary
heap dump button
set system time
restart process
force GC
change JVM flags
dependency update
```

---

# 242. Backend Projection Rule

M14可以新增：

```text
read-only aggregation/projection endpoints
```

但必须：

```text
use module public APIs
not cross-module internal repositories
not create new economic authority
not mutate on GET
```

---

# 243. Backend Command Rule

如果workspace需要command：

优先使用：

```text
existing M0–M13 typed application command API
```

---

# 244. Missing Backend Command

如果不存在：

```text
do not simulate command in frontend
```

要么：

```text
implement formally in owning backend module if already in M0–M13 scope
```

要么：

```text
mark unavailable/deferred
```

---

# 245. No Fake Success

按钮click后绝不能：

```text
set local state = success
```

除非backend authority已验证。

---

# 246. Production Command Descriptor

统一至少：

```text
commandType
target
environment
requiredPermission
productionSensitive
idempotencyKey
baseRevision
reason
submittedAt
backendOperationRef
```

---

# 247. Confirmation Context

production-sensitive dialog必须展示：

```text
Environment
Account if applicable
Target
Exact action
Current state
Expected state
Restriction/Readiness if relevant
Reason
```

---

# 248. Confirmation ≠ Approval

有正式审批对象时：

```text
dialog cannot replace approval workflow
```

---

# 249. Command Activity Drawer

显示：

```text
logical action
state
target
submittedAt
operationRef
unknown/pending
correlationId
```

---

# 250. Command Activity ≠ Audit

---

# 251. API Client

集中：

```text
base URL
auth integration
requestId/correlation
error normalization
safe GET retry
no generic POST retry
Idempotency-Key
ETag/If-Match
AbortController
```

---

# 252. API DTO

优先由：

```text
OpenAPI generated types
```

或canonical typed contracts。

---

# 253. No Ad-Hoc `any`

生产critical DTO不得：

```ts
any
```

绕类型。

---

# 254. Unknown Enum

必须：

```text
UNSUPPORTED / UNKNOWN presentation
```

不能fallback success。

---

# 255. Store Boundaries

建议：

```text
sessionStore
environmentStore
safetyStore
realtimeStore
navigationStore
notificationStore
commandActivityStore
```

Domain workspace数据：

```text
local composable / bounded domain store
```

---

# 256. No Giant Global Domain Cache

---

# 257. Caching

read cache可存在。

必须：

```text
revision-aware
freshness-aware
environment-scoped
```

---

# 258. Cache Invalidated On Environment Switch

---

# 259. Environment Binding

每个command必须绑定：

```text
environment identity
```

server最终验证。

---

# 260. Acceptance / Production Isolation

切换环境时：

```text
no stale production DTO remains actionable in acceptance context
and vice versa
```

---

# 261. Frontend Security

禁止：

```text
v-html with untrusted backend content
eval
new Function
runtime remote scripts
secret in telemetry
secret in URL
raw stack response rendering
```

---

# 262. External Links

必须safe allowlist / generated known URL。

---

# 263. Clipboard

允许copy：

```text
IDs
hashes
safe error details
```

不提供secret copy。

---

# 264. File Download

如Evidence/Report：

```text
server-provided safe filename
content type
authorization
```

---

# 265. M14 Test Strategy

至少：

```text
pure utility tests
state machine tests
Pinia tests
API adapter tests
component tests
chart tests
accessibility tests
visual regression
Playwright
cross-browser
long-session
bundle/build tests
backend projection/API integration tests
```

---

# 266. Mandatory Unit Tests — Async State

```text
InitialLoadingTest
LoadingReadyTest
LoadingEmptyTest
LoadingErrorTest
ReadyRefreshFailureBecomesStaleTest
StaleRefreshRecoveryTest
UnauthorizedStateTest
NotFoundStateTest
IndeterminateStateTest
EmptyRequiresSuccessfulResponseTest
```

---

# 267. Mandatory Unit Tests — Command

```text
CommandLifecycleTest
Http202IsPendingTest
TimeoutIsUnknownOutcomeTest
UnknownPreservesIdempotencyKeyTest
NewLogicalActionNewKeyTest
NoGlobalPostRetryTest
SuccessRequiresAuthoritativeVerificationTest
ConflictRequiresRefetchTest
DoubleClickOneLogicalCommandTest
```

---

# 268. Mandatory Tests — Realtime

```text
SseConnectTest
SseDuplicateEventTest
SseOutOfOrderRevisionTest
SseGapRequiresResyncTest
SseReconnectStillUnsyncedTest
SseRestResyncTest
BrowserResumeMarksStaleTest
EnvironmentSwitchRebindsSseTest
```

---

# 269. Mandatory Tests — Design Semantics

```text
SignalGreenNotSuccessTest
SignalRedNotErrorTest
UnknownNotHealthyTest
StaleNotHealthyTest
IndeterminateNotHealthyTest
ProductionNotColorOnlyTest
NegativePnlNotIncidentTest
UnknownEnumSafeFallbackTest
```

---

# 270. Mandatory Tests — Decimal / Time

```text
LargeDecimalDisplayNoPrecisionLossTest
ExactDecimalCopyTest
NoAuthoritativeNumberArithmeticArchitectureTest
UtcCanonicalDisplayTest
LocalTimePresentationOnlyTest
TimestampNotRevisionTest
```

---

# 271. Mandatory Tests — Charts

```text
MarketGapVisibleTest
OpenClosedCandleDistinctTest
SignalEdgeDecisionMarkersDistinctTest
ChartDownsamplePresentationOnlyTest
AccessibleChartAlternativeTest
EChartDisposedOnUnmountTest
```

---

# 272. Mandatory Tests — Routing / Permissions

```text
RouteCatalogValidationTest
UnauthorizedDirectUrlTest
HiddenMenuNotAuthorizationTest
PermissionCodeNotRoleNameTest
UnknownEnvironmentBlocksSensitiveMutationTest
EnvironmentContextAlwaysVisibleTest
DeepLinkReloadTest
BreadcrumbMetadataTest
```

---

# 273. Mandatory Tests — Overview

```text
OverviewPartialSectionFailureTest
OverviewNoOverallHealthScoreTest
OverviewUnknownOrderAttentionTest
OverviewSectionFreshnessTest
OverviewNoMutationOnLoadTest
```

---

# 274. Mandatory Tests — Market

```text
MarketOpenCandleNotFormalClosedTest
RecoveryReplayNotFreshTriggerTest
GapNoInterpolationTest
MarketGetNoRecoverySideEffectTest
```

---

# 275. Mandatory Tests — Trading

```text
NoManualBuyButtonArchitectureTest
NoManualSellButtonArchitectureTest
OrderUnknownNotFailedUiTest
OrderUnknownNoRetryNewOrderTest
PartialFillNotFullTest
ActualFillFeeDisplayedTest
NoFrontendPnlAuthorityTest
PositionStrategyVersionImmutableDisplayTest
CancelAcceptedNotCancelledUiTest
RecoveryNoManualStatusOverrideTest
```

---

# 276. Mandatory Tests — Risk / Safety

```text
RiskReasonFromBackendTest
ReconciliationMismatchNoAutoRepairTest
RestrictionRecoveredNotClearedUiTest
GuardArmedNotLiveUiTest
KillSwitchNoForceSellTextTest
NoM14DirectProductionEnableTest
```

---

# 277. Mandatory Tests — Strategy / Research

```text
SignalGreenNotBuyTriggerTest
EdgeNotOrderTest
DecisionLineageTest
FrozenStrategyReadOnlyTest
ChampionDoesNotRelabelPositionTest
BacktestCompleteNotEvaluatorPassTest
WalkForwardIsOosDistinctTest
ShadowNoProductionOrderTest
CandidateValidationStagesTest
NoResearchWinnerLabelTest
```

---

# 278. Mandatory Tests — AI

```text
AiOutputNotFactUiTest
AiProposalNotCandidateUiTest
MutationPlanTypedDiffTest
AiToolDeniedVisibleTest
AiNoProductionCtaTest
EvolutionNoWinnerLabelTest
ResearchBudgetVisibleTest
```

---

# 279. Mandatory Tests — Operations

```text
AlertRecoveredNotIncidentResolvedTest
JobAttemptDistinctTest
LeaseNotExactlyOnceUiTest
NeverRetryJobNoRetryButtonTest
ResearchQueueCapacityVisibleTest
NoWorkerKillButtonTest
```

---

# 280. Mandatory Tests — Release / Config

```text
BuildIdentityDistinctFromSourceRevisionTest
ArtifactDigestVisibleTest
DeploymentNotLiveReadyTest
ConfigSnapshotRevisionVisibleTest
FeatureFlagNotLiveControlTest
ConfigDriftVisibleTest
ReadinessNoScoreTest
M14GoLiveExecutionUnavailableTest
```

---

# 281. Mandatory Tests — Security / Audit

```text
IdentityIssuerSubjectVisibleTest
EmailNotStableIdentityTest
NoCredentialSecretRenderedTest
AuditActorSnapshotTest
DeniedAuditVisibleTest
FrontendPermissionNotBackendAuthorityTest
```

---

# 282. Mandatory Tests — Integrity / DR / Lifecycle

```text
IntegrityFindingNoGenericRepairTest
BackupNotRestoreVerifiedTest
RestoreRecoveryModeVisibleTest
RestoreNotLiveTest
RedisRebuildSemanticsTest
PurgeRequiresPlanTest
PrivacyNoEconomicRewritePresentationTest
```

---

# 283. Mandatory Tests — Acceptance Foundation

```text
AcceptanceRouteRoutableTest
AcceptanceCapabilityUnavailableExplicitTest
MissingM15BackendNotPassTest
PreM15QualityEvidenceNotCalledSystemAcceptanceTest
```

---

# 284. Mandatory Tests — Diagnostics

```text
ClockSafeNotLiveReadyTest
RuntimeIdentityFieldsTest
RuntimeDriftVisibleTest
SbomWaivedNotResolvedTest
DiagnosticsReadOnlyTest
NoShellDiagnosticsTest
```

---

# 285. Mandatory Tests — Compatibility

```text
FrontendBuildIdentityTest
OutdatedCompatibleBannerTest
IncompatibleBlocksCriticalMutationTest
UnknownCompatibilityBlocksCriticalMutationTest
ChunkLoadErrorNoPostReplayTest
DirtyFormBlocksAutoReloadTest
UnknownCommandBlocksAutoReloadTest
NoInfiniteReloadLoopTest
```

---

# 286. Browser Matrix

Playwright至少：

```text
Chromium
Firefox
WebKit
```

---

# 287. Browser Evidence Language

只能说：

```text
Playwright Chromium/Firefox/WebKit passed
```

不能直接说：

```text
Chrome/Firefox/Safari all certified
```

---

# 288. Accessibility Tests

至少：

```text
keyboard navigation
focus visibility
dialog focus
status accessible name
critical banner
form errors
table keyboard usability
chart alternative
zoom/reflow where practical
```

---

# 289. Visual Regression

至少覆盖：

```text
Overview
Market Kline
Order UNKNOWN
Live Safety restricted
Strategy decision
Research comparison
AI claim/evidence
Incident detail
Release/readiness
Integrity finding
Production environment shell
```

---

# 290. Long-Session Test

至少模拟：

```text
repeated route navigation
SSE disconnect/reconnect
visibility changes
charts mount/unmount
poll start/stop
old frontend detection
notification accumulation
command history bound
```

---

# 291. Long-Session Acceptance

检查：

```text
no unbounded timer count
no unbounded SSE listeners
no ECharts instance leak
bounded event buffer
bounded notification list
bounded DOM/table rows
stable memory trend within policy
```

---

# 292. Frontend Bundle Verification

至少：

```text
npm run build
bundle manifest
content hashes
source map policy
bundle budget
no remote runtime JS
```

---

# 293. Required Playwright Scenarios

至少：

```text
E2E-UI-NAVIGATION-001
E2E-UI-PRODUCTION-CONTEXT-001
E2E-UI-RBAC-DENY-001
E2E-UI-UNKNOWN-STATE-001
E2E-UI-SSE-RESYNC-001
E2E-UI-COMMAND-UNKNOWN-001
E2E-UI-CONFLICT-001
E2E-UI-OLD-TAB-001
E2E-UI-MARKET-GAP-001
E2E-UI-ORDER-UNKNOWN-001
E2E-UI-KILL-SWITCH-001
E2E-UI-RELEASE-READINESS-001
E2E-UI-AI-BOUNDARY-001
E2E-UI-DR-RECOVERY-MODE-001
```

M15会把这些纳入正式Acceptance Registry；M14先实现可重复E2E。

---

# 294. Fake Backend / Fixture Use

组件/Playwright fixture可以模拟API。

但：

```text
fixture PASS
≠ backend implementation PASS
```

---

# 295. Runtime Must Not Show Fixture Data

production build不得包含：

```text
demo portfolio
fake orders
fake safety state
fake acceptance PASS
```

除明确test profile/tree-shaken test harness。

---

# 296. Backend Contract Failure

API字段缺失/unknown：

```text
safe unsupported/incompatible state
```

不能猜。

---

# 297. Q0 Workspace Availability

M14 Exit要求：

```text
all Q0 workspace routes exist
```

且每个route必须是：

```text
backend-backed authoritative view
OR explicit capability-unavailable state
```

绝不能：

```text
placeholder pretending success
```

---

# 298. M14 Requirement Catalog

至少登记：

```text
QSP-15Q-REQ-001 Operator Console must remain a backend-authoritative projection/command surface and must not become Trading/Risk/Readiness/Promotion/Live authority

QSP-15Q-REQ-002 navigation visibility, route access and button visibility must remain distinct from backend authorization

QSP-15Q-REQ-003 production environment identity, account context and global safety context must remain persistently visible on production-sensitive workspaces

QSP-15Q-REQ-004 unknown environment or incompatible/unknown frontend-backend compatibility must fail closed for production-sensitive mutations

QSP-15Q-REQ-005 route entry/GET/read refresh must never implicitly execute recovery, repair, job, Exchange mutation, AI invocation, deployment or promotion

QSP-15Q-REQ-006 AsyncViewState must distinguish INITIAL/LOADING/READY/EMPTY/STALE/ERROR/UNAUTHORIZED/NOT_FOUND/INDETERMINATE

QSP-15Q-REQ-007 refresh failure with prior usable snapshot must preserve the snapshot and mark it STALE rather than EMPTY

QSP-15Q-REQ-008 frontend business projections must use backend revision/freshness metadata and must not use browser timestamp ordering as business authority

QSP-15Q-REQ-009 production-sensitive command lifecycle must distinguish SUBMITTING/ACCEPTED/PENDING/SUCCEEDED/FAILED/UNKNOWN_OUTCOME/CONFLICT

QSP-15Q-REQ-010 HTTP/network timeout after a mutating request may have been sent must become UNKNOWN_OUTCOME rather than automatic FAILED/re-submit

QSP-15Q-REQ-011 one logical UI action must retain one Idempotency-Key across safe transport recovery and a new key may be created only for a new logical action

QSP-15Q-REQ-012 frontend networking infrastructure must not contain generic automatic POST retry

QSP-15Q-REQ-013 successful mutation presentation must require authoritative backend result/state verification and must not rely on button click/HTTP 202/toast

QSP-15Q-REQ-014 409/412 optimistic-concurrency conflicts must refetch/show current authoritative state and must not silently last-write-win

QSP-15Q-REQ-015 SSE connection state and synchronization state must remain separate and reconnect must require authoritative REST resync after uncertainty

QSP-15Q-REQ-016 duplicate/out-of-order/gapped realtime events must not regress higher subject revisions or fabricate current state

QSP-15Q-REQ-017 browser sleep/resume/environment switch must invalidate or resynchronize affected projections rather than trust old in-memory state

QSP-15Q-REQ-018 frontend persistent storage must never contain secret material or authoritative trading/risk/live state

QSP-15Q-REQ-019 design semantics must centrally distinguish system status, signal, severity, financial sign, environment and action risk

QSP-15Q-REQ-020 Signal GREEN/RED must never be rendered semantically as generic success/error

QSP-15Q-REQ-021 UNKNOWN/STALE/INDETERMINATE must never be visually mapped to healthy/success

QSP-15Q-REQ-022 financial DecimalString values must not be converted into JS floating-point arithmetic for authoritative financial calculations

QSP-15Q-REQ-023 formatting/rounding/chart conversion must remain presentation-only and exact backend values must remain recoverable/copied

QSP-15Q-REQ-024 UTC Instant must remain canonical and local/relative time must remain presentation-only

QSP-15Q-REQ-025 missing Market data must remain visibly gapped and open/provisional candles must remain distinct from closed strategy candles

QSP-15Q-REQ-026 chart downsampling/interpolation/presentation transforms must never feed authoritative strategy/business calculations

QSP-15Q-REQ-027 critical controls/statuses must be keyboard accessible and not rely on color alone

QSP-15Q-REQ-028 responsive layouts must never silently hide environment/Live/Guard/restriction/UNKNOWN/critical risk context

QSP-15Q-REQ-029 production frontend must have immutable FrontendBuildIdentity, content-hashed assets and machine-readable bundle/compatibility metadata

QSP-15Q-REQ-030 old/incompatible frontend runtime must be detectable and incompatible/unknown critical mutation must fail closed

QSP-15Q-REQ-031 ChunkLoadError/version mismatch must never retry the previous business mutation and automatic reload must not discard dirty critical forms or UNKNOWN commands

QSP-15Q-REQ-032 M14 V1 must not introduce Service Worker/offline mutation queue/runtime remote JavaScript/public production source maps by default

QSP-15Q-REQ-033 top-level workspaces must be lazy-loadable and heavy Research/ECharts code must not inflate unrelated critical routes without review

QSP-15Q-REQ-034 long-running tabs must clean up SSE subscriptions/timers/chart instances/buffers and large collections must remain bounded

QSP-15Q-REQ-035 Overview must remain read-only/partial-safe and must not synthesize an overall health/readiness score

QSP-15Q-REQ-036 Market UI must preserve closed-candle/gap/recovery-origin semantics and must not treat recovery replay as fresh Live trigger

QSP-15Q-REQ-037 Trading UI must preserve Decision→Intent→Eligibility→Risk→ExecutionRequest→Order→Fill→Position→Portfolio causal separation

QSP-15Q-REQ-038 Trading UI must not expose generic manual Buy/Sell/place-order shortcuts bypassing canonical trading flow

QSP-15Q-REQ-039 Order UNKNOWN must remain distinct from FAILED and the UI must never offer retry-as-new-order/new-clientOrderId behavior

QSP-15Q-REQ-040 actual Fill quantity/price/commission from backend must remain authoritative in trading display and frontend must not recalculate authoritative PnL/fees

QSP-15Q-REQ-041 Position origin StrategyVersion must remain visible even after Champion changes and UI must not relabel historical positions

QSP-15Q-REQ-042 Reconciliation mismatch must not be represented as automatic repair and Kill Switch/restriction operations must preserve reduce-only safety semantics

QSP-15Q-REQ-043 M14 must not create direct production Guard ARM/Live ENABLE shortcuts ahead of M16 Go-Live governance

QSP-15Q-REQ-044 Strategy UI must distinguish Signal/Edge/Decision/Intent and GREEN must not imply BUY_TRIGGER or executed trade

QSP-15Q-REQ-045 Research UI must distinguish Backtest execution completion, evaluator result, OOS robustness, Shadow and Promotion evidence and must not label a candidate winner solely by return

QSP-15Q-REQ-046 AI UI must distinguish QSP facts from AI interpretations/hypotheses/proposals and must expose no production trading/promotion/risk/secret action authority

QSP-15Q-REQ-047 Operations UI must keep Alert/Incident/Restriction/Job/Attempt/Lease semantics separate and must suppress generic retry for NEVER/external-ambiguous jobs

QSP-15Q-REQ-048 Release UI must visibly separate Build/Release/Deployment/Acceptance/Readiness/Go-Live and show exact BuildIdentity/artifact digest/config/schema identity

QSP-15Q-REQ-049 Feature Flag UI must not imply Live/Risk/RBAC/Promotion authority and Config drift must remain explicit rather than silently corrected

QSP-15Q-REQ-050 Identity UI must use issuer+subject semantics, permission codes and historical AuditActorSnapshot rather than current display metadata as historical authority

QSP-15Q-REQ-051 Credential UI must never render plaintext secret/API key/token material

QSP-15Q-REQ-052 Integrity/Backup/DR/Lifecycle UI must distinguish Check/Repair/Backup/Restore/Archive/Purge and must not provide generic direct-data mutation shortcuts

QSP-15Q-REQ-053 Restore/RECOVERY_MODE UI must never imply Live restored merely because database restore completed

QSP-15Q-REQ-054 because M14 precedes M15, System Acceptance routes must represent absent M15 backend capabilities explicitly and must never fabricate empty/PASS acceptance state

QSP-15Q-REQ-055 pre-M15 Quality/Performance/SupplyChain evidence may be displayed but must not be mislabeled as SystemAcceptanceGate/ReleaseCoverageGate/RC ValidationGate/EvidencePack

QSP-15Q-REQ-056 Platform Diagnostics must remain read-only and must not expose shell/restart/set-time/force-GC/arbitrary-jcmd/dependency-update operations

QSP-15Q-REQ-057 all Q0 workspace routes must be routable at M14 exit and must show either real backend-authoritative data or explicit capability-unavailable state

QSP-15Q-REQ-058 frontend correctness must be tested across unit/component/API adapter/Pinia/SSE/Playwright/accessibility/browser/long-session/bundle layers

QSP-15Q-REQ-059 Chromium/Firefox/WebKit engine test evidence must not be overstated as exact vendor-browser certification

QSP-15Q-REQ-060 M0–M13 regression/backend authorization must remain the final authority and Codex may mark M14 READY_FOR_REVIEW but not ACCEPTED
```

建议全部 Q0/Q1，production command / trading / risk / UNKNOWN / permissions / realtime / compatibility 为 Q0。

---

# 299. Rejection Conditions — Authority

任一：

```text
frontend calculates authoritative PnL
frontend infers Fill from Order
frontend infers Position from balance
frontend decides Risk
frontend decides Readiness
frontend changes Champion locally
frontend marks command success before backend verification
```

→ M14拒绝。

---

# 300. Rejection — Interaction

```text
timeout → failed → new POST
202 → success
SSE reconnect → synchronized
refresh failure → empty
409 → overwrite
route change repeats POST
reload repeats POST
```

---

# 301. Rejection — Safety UX

```text
UNKNOWN shown green
STALE hidden
Production identified only by red color
Kill Switch described as force sell
Feature Flag described as Live switch
Guard ARMED displayed as Live enabled
```

---

# 302. Rejection — Trading

```text
generic Buy button
generic Sell button
Retry UNKNOWN with new order
configured fee displayed as actual fee
Champion relabels old position
partial Fill displayed complete
```

---

# 303. Rejection — Browser Version

```text
incompatible old tab can execute production mutation
ChunkLoadError repeats command
auto reload destroys dirty production form
Service Worker queues mutation
```

---

# 304. Rejection — Acceptance Foundation

```text
M15 not implemented
→ UI shows System Acceptance PASS
```

或：

```text
0 scenarios = PASS
```

---

# 305. Rejection — Security

```text
credential plaintext rendered
token in URL
v-html untrusted content
frontend role name used as backend permission
hidden menu considered authorization
```

---

# 306. M14 Integrated Operator Scenario

必须完整演示：

```text
Human login
→ environment identity
→ permission-aware nav
→ Overview
→ Market Kline
→ Signal/Decision deep link
→ TradingIntent
→ ExecutionRequest
→ Order UNKNOWN
→ Recovery command
→ authoritative resolution
→ Position/Portfolio
→ Incident deep link
→ Audit actor
```

不产生第二Order。

---

# 307. Production Safety Scenario

```text
Production environment
→ persistent PRODUCTION banner
→ Live DISABLED
→ Guard BLOCKED
→ restriction visible
→ frontend/API compatibility current
```

用户尝试不可用permission-increasing action：

```text
blocked / unavailable
```

不模拟成功。

---

# 308. SSE Recovery Scenario

```text
READY snapshot rev 20
→ SSE rev 21
→ disconnect
→ backend advances 22..25
→ reconnect
→ frontend RESYNCING
→ REST rev 25
→ SYNCED
```

不能停在21。

---

# 309. Unknown Command Scenario

```text
operator starts typed mutation
→ request timeout after send
→ UNKNOWN_OUTCOME
→ same Idempotency-Key retained
→ status/refetch
→ authoritative result
```

无第二logical command。

---

# 310. Conflict Scenario

```text
tab A opens Config revision 7
tab B applies revision 8
tab A submits expectedRevision=7
→ 409/412
→ conflict view
→ reload revision 8
→ explicit new decision
```

---

# 311. Old Tab Scenario

```text
frontend build A loaded
→ deployment build B
→ A detects OUTDATED/INCOMPATIBLE
→ critical mutation blocked if incompatible
→ safe reload prompt
```

若存在UNKNOWN command：

```text
no auto reload
```

---

# 312. Browser Resume Scenario

```text
tab hidden / machine sleeps
→ SSE stale
→ resume
→ mark stale
→ reconnect/resync
→ fresh
```

---

# 313. Accessibility Scenario

Keyboard-only Operator能够：

```text
navigate shell
open Order UNKNOWN detail
read critical state text
trigger allowed recovery dialog
cancel dialog
return focus
```

---

# 314. Long Session Scenario

至少：

```text
4h synthetic session or accelerated equivalent
```

覆盖：

```text
route cycles
SSE reconnect cycles
chart mount/unmount
notifications
polling
```

无unbounded growth。

---

# 315. Backend API Changes

M14如需新增read model：

必须：

```text
DTO-only
/api/v1
read-only
cursor where large
stable errors
permission filtering
```

---

# 316. Overview Aggregation Timeout

section级bounded timeout。

不能一个慢Research query拖死整个Overview。

---

# 317. Frontend Performance

`/overview`、`/trading/orders/:id`、`/operations/live` 等critical route必须优先保证：

```text
small enough critical path
no unnecessary research bundle
```

---

# 318. Command Form Reason

生产governance command需要reason时：

```text
required field
```

但前端不替代backend验证。

---

# 319. Safe Error Copy

允许：

```text
errorCode
requestId
correlationId
safe detail
```

---

# 320. No Raw Response Dump

---

# 321. Required Documentation

至少生成/更新：

```text
docs/frontend/OPERATOR-CONSOLE-IA.md
docs/frontend/ROUTE-CATALOG.md
docs/frontend/STATUS-SEMANTICS.md
docs/frontend/FRONTEND-PERMISSION-GUIDE.md

docs/frontend/ASYNC-STATE-SEMANTICS.md
docs/frontend/COMMAND-LIFECYCLE.md
docs/frontend/IDEMPOTENCY-AND-CONCURRENCY-UX.md
docs/frontend/REALTIME-RESYNC-GOVERNANCE.md
docs/frontend/BROWSER-LIFECYCLE-RESILIENCE.md
docs/frontend/DIRTY-FORM-AND-CONFLICT-UX.md
docs/frontend/FRONTEND-PERSISTENCE-SECURITY.md

docs/frontend/DESIGN-SYSTEM.md
docs/frontend/VISUAL-SEMANTICS.md
docs/frontend/ACCESSIBILITY-GUIDE.md
docs/frontend/FINANCIAL-FORMATTING.md
docs/frontend/TIME-PRESENTATION.md
docs/frontend/CHART-VISUALIZATION-GOVERNANCE.md

docs/frontend/FRONTEND-BUILD-IDENTITY.md
docs/frontend/BUNDLE-GOVERNANCE.md
docs/frontend/STATIC-ASSET-CACHE-AND-VERSIONING.md
docs/frontend/FRONTEND-BACKEND-COMPATIBILITY.md
docs/frontend/BROWSER-SUPPORT-POLICY.md
docs/frontend/LONG-SESSION-STABILITY.md
```

---

# 322. Workspace Documentation

至少：

```text
docs/frontend/workspaces/OVERVIEW.md
docs/frontend/workspaces/MARKET.md
docs/frontend/workspaces/TRADING.md
docs/frontend/workspaces/LIVE-SAFETY.md
docs/frontend/workspaces/STRATEGIES.md
docs/frontend/workspaces/RESEARCH.md
docs/frontend/workspaces/AI-RESEARCH.md
docs/frontend/workspaces/OPERATIONS.md
docs/frontend/workspaces/RELEASE-CONFIG.md
docs/frontend/workspaces/IDENTITY-AUDIT.md
docs/frontend/workspaces/DATA-GOVERNANCE.md
docs/frontend/workspaces/ACCEPTANCE-EVIDENCE.md
docs/frontend/workspaces/PLATFORM-DIAGNOSTICS.md
```

---

# 323. AGENTS Update

至少加入：

```text
Frontend is never business authority.
Navigation/visibility is not authorization.
Production environment and safety context remain persistently visible.
Never interpret timeout as server did nothing.
One logical mutation keeps one Idempotency-Key.
No global POST retry.
SSE connected is not synchronized; resync after gaps/reconnect/sleep.
Never overwrite higher backend revision with lower event revision.
Refresh failure with prior data becomes STALE, not EMPTY.
UNKNOWN/STALE/INDETERMINATE never render as healthy.
Signal GREEN/RED are not success/error.
Never calculate authoritative PnL/Risk/Readiness in JavaScript.
Financial decimal strings remain authoritative; formatting is presentation-only.
Open Kline is visually distinct from closed Kline; gaps are never silently interpolated.
No generic manual Buy/Sell order UI.
Order UNKNOWN has no retry-as-new-order action.
Feature Flag is not Live/Risk/RBAC authority.
M14 must not expose production Guard ARM/Live ENABLE before M16.
No secret material in frontend storage, URLs, telemetry or rendering.
No Service Worker/offline mutation queue in V1.
ChunkLoadError/reload never retries business mutations.
M14 Acceptance workspace must show capability unavailable rather than fake PASS before M15.
Diagnostics are read-only.
```

---

# 324. PROJECT_STATUS

```text
Current Milestone: M14
```

---

# 325. WORK-QUEUE

登记：

```text
M14-W01 ... M14-W18
M14-EXIT-B01
```

---

# 326. Risk Register

至少：

```text
frontend authority duplication
old-tab critical mutation
UNKNOWN command duplicate
POST retry
stale SSE projection
out-of-order revision regression
dirty-form overwrite
environment context mix-up
production identity ambiguity
permission leakage
decimal precision loss
chart gap interpolation
signal/status color collision
Order UNKNOWN retry UX
actual fee vs configured fee confusion
Champion/Position lineage confusion
kill-switch semantics confusion
AI production CTA leakage
credential secret rendering
M15 acceptance fake PASS
chunk reload loop
chart/timer/SSE memory leak
large-table DOM explosion
bundle regression
unsupported-browser critical mutation
```

---

# 327. M14 Completion Report

Codex必须输出：

```text
Milestone: M14
State:
Source Revision:
Frontend Build Identity:

App Shell:
- route catalog:
- primary navigation:
- QspAppShell:
- environment:
- account:
- safety context:
- permissions:
- deep links:
- breadcrumbs:

Interaction:
- AsyncViewState:
- error model:
- CommandState:
- Idempotency-Key:
- UNKNOWN_OUTCOME:
- conflicts:
- dirty forms:
- browser lifecycle:
- multi-tab:

Realtime:
- SSE:
- connection state:
- sync state:
- event dedup:
- revision guard:
- gap detection:
- REST resync:
- environment rebind:

Design System:
- tokens:
- status semantics:
- signal semantics:
- environment semantics:
- financial semantics:
- shared components:
- tables:
- forms:
- dialogs:
- charts:
- accessibility:
- visual regression:

Formatting:
- DecimalString:
- exact copy:
- no authoritative JS arithmetic:
- UTC:
- local time:

Frontend Build / Compatibility:
- frontendBuildId:
- source revision:
- lock hash:
- bundle manifest:
- route splitting:
- bundle budgets:
- cache policy:
- source maps:
- runtime JS policy:
- compatibility:
- old tab:
- ChunkLoadError:
- browser matrix:
- long-session:

Overview:
- backend query facade:
- sections:
- freshness:
- partial failure:
- attention:
- no score:

Market:
- routes:
- Kline:
- open/closed:
- gaps:
- recovery:
- indicators:
- signal:
- edge:
- decision:

Trading:
- portfolio:
- positions:
- orders:
- fills:
- intents:
- execution requests:
- UNKNOWN:
- recovery:
- cancel:
- actual fees:
- no manual buy/sell:

Risk / Safety:
- RiskPolicy:
- admission:
- reconciliation:
- restrictions:
- Kill Switch:
- Live:
- Guard:
- readiness:
- no direct Go-Live:

Strategies:
- versions:
- config:
- signal:
- edge:
- decisions:
- promotion:
- Champion:
- lineage:

Research:
- Backtest:
- Experiment:
- WalkForward:
- Shadow:
- Candidate Validation:
- evidence:
- no winner:

AI Research:
- sessions:
- facts vs interpretation:
- hypothesis:
- counterfactual:
- proposal:
- mutation:
- program:
- tools:
- budget:
- evolution:
- memory:
- no production CTA:

Operations:
- alerts:
- incidents:
- jobs:
- attempts:
- workers:
- queues:
- capacity:
- runbooks:

Release / Config:
- BuildIdentity:
- artifact digests:
- Release:
- Deployment:
- Migration:
- Rollback:
- Config:
- Feature Flags:
- drift:
- readiness:
- preflight:
- Go-Live execution unavailable in M14:

Identity / Security / Audit:
- principals:
- roles:
- permissions:
- credentials metadata:
- secrets not rendered:
- audit actor snapshot:
- access review:

Data Governance:
- integrity:
- repair plan:
- backup:
- restore:
- DR:
- retention:
- archive:
- purge:
- hold:
- privacy:

Acceptance Foundation:
- route:
- capability check:
- pre-M15 unavailable behavior:
- no fake PASS:
- M13 evidence views:
- M15 integration readiness:

Platform Diagnostics:
- clock:
- runtime identity:
- runtime drift:
- builds:
- supply chain:
- SBOM:
- dependencies:
- diagnostics read-only:

Security:
- no v-html untrusted:
- no secret URL:
- no secret local storage:
- no remote runtime JS:
- no generic admin endpoint:

Tests:
- unit:
- API adapters:
- Pinia:
- components:
- chart:
- accessibility:
- visual:
- Playwright:
- browser matrix:
- long-session:
- backend integration:
- architecture:

Verification:
- npm ci:
- lint:
- typecheck:
- unit:
- build:
- bundle budget:
- dist integrity:
- Playwright:
- backend mvnw verify if changed:

QSP-15Q Requirements:
- covered:
- missing:
- indeterminate:

Known Deviations:
- ...

Deferred To M15:
- full System Acceptance backend
- ReleaseCoverageGate
- RC Validation pipeline
- EvidencePack final integration

Deferred To M16:
- production Go-Live execution
- Guard ARM
- Live ENABLE
- observation-window launch controls

Blockers:
- ...

Recommended Next:
- M15 System Acceptance / Release Evidence

Ready For Review:
- YES / NO
```

---

# 328. Required Verification

实际执行：

```text
cd unm
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

如果scripts存在：

```text
npm run test:e2e
npm run verify:dist
npm run bundle:check
```

若名称不同，使用repo实际脚本。

---

# 329. Backend Verification

如果M14新增backend read models/contracts：

```text
cd unx
./mvnw verify
```

---

# 330. Playwright

必须实际运行正式configured projects。

---

# 331. Accessibility

若项目配置axe或等价：

实际执行。

没有时：

```text
do not add arbitrary large dependency without task scope
```

但至少实现可重复keyboard/component/E2E checks。

---

# 332. Browser Matrix

必须记录：

```text
engine
version
result
known limitations
```

---

# 333. Bundle Evidence

必须记录：

```text
initial assets
workspace chunks
large chunks
budget result
build identity
manifest hash
```

---

# 334. Long-Session Evidence

如果完整长时测试无法在Codex环境执行：

```text
NOT RUN
```

同时给出：

```text
exact harness / command
```

不能fake PASS。

---

# 335. M14 Exit Gate

全部满足：

```text
all Q0 routes routable
backend-authoritative state
persistent production context
permission-aware navigation
server-side authorization preserved

AsyncViewState complete
UNKNOWN_OUTCOME complete
idempotency lifecycle complete
conflict/revision complete
dirty-form complete
SSE resync complete
browser lifecycle complete

design semantics centralized
DecimalString safe
UTC safe
Market gap semantics safe
accessible critical controls
responsive critical context safe

FrontendBuildIdentity
bundle manifest
lazy workspaces
old-tab detection
compatibility fail-closed
ChunkLoadError safe
browser matrix
long-session resource cleanup

Overview
Market
Trading
Risk
Strategy
Research
AI
Operations
Release
Security
Data Governance
Platform Diagnostics
all operational

Acceptance workspace
explicitly non-fake before M15

production Go-Live execution
still unavailable in M14
```

---

# 336. M14 Final Acceptance Criteria

必须至少全部满足：

1. Frontend不是business authority。
2. Navigation不是authorization。
3. Hidden menu不是security。
4. Visible button不是permission。
5. Route guard不是backend auth。
6. Production环境持续可见。
7. Production环境不只靠颜色。
8. Account context清晰。
9. Live/Guard/Restriction/Readiness同时可见。
10. Unknown environment fail closed。
11. Session permission来自backend。
12. permissionCode而非role hardcode。
13. direct URL 403正确。
14. GET无mutation。
15. AsyncViewState完整。
16. INITIAL≠LOADING。
17. LOADING≠EMPTY。
18. EMPTY≠ERROR。
19. READY refresh fail→STALE。
20. prior data保留。
21. INDETERMINATE独立。
22. Revision opaque。
23. timestamp≠revision。
24. browser time非authority。
25. typed error model。
26. no message parsing。
27. CommandState完整。
28. 202不是success。
29. timeout→UNKNOWN_OUTCOME。
30. one logical action one key。
31. same logical retry same key。
32. new logical action new key。
33. no generic POST retry。
34. bounded GET retry。
35. success authoritative verification。
36. 409/412 conflict。
37. no last-write-wins。
38. dirty-form base revision。
39. no auto merge critical form。
40. SSE transport/sync分离。
41. connected≠synced。
42. event dedup。
43. revision guard。
44. gap detection。
45. reconnect REST resync。
46. sleep/resume resync。
47. environment switch isolation。
48. multi-tab backend correctness。
49. Toast非authority。
50. persistent critical condition。
51. semantic token system。
52. Signal和status解耦。
53. GREEN非success。
54. RED非error。
55. PnL非health。
56. UNKNOWN非healthy。
57. STALE非healthy。
58. INDETERMINATE非healthy。
59. color-independent。
60. shared components。
61. DecimalString authority。
62. no authoritative JS float math。
63. formatting presentation-only。
64. exact copy。
65. UTC canonical。
66. local time presentation-only。
67. open candle distinct。
68. closed candle formal。
69. gaps visible。
70. no interpolation。
71. signal/edge/decision marker distinct。
72. downsampling presentation-only。
73. table bounded。
74. critical columns。
75. keyboard accessibility。
76. visible focus。
77. dialog focus。
78. accessible chart alternative。
79. responsive does not hide safety。
80. visual regression separate。
81. FrontendBuildIdentity。
82. source revision distinct。
83. content-hashed assets。
84. HTML not immutable。
85. bundle manifest。
86. bundle budget。
87. no arbitrary CDN JS。
88. no runtime remote code。
89. no public production source maps。
90. no Service Worker。
91. route lazy loading。
92. heavy code isolation。
93. compatibility state。
94. old-tab detection。
95. incompatible mutation blocked。
96. UNKNOWN compatibility blocked for critical command。
97. no surprise auto reload。
98. dirty form blocks reload。
99. unknown command blocks reload。
100. ChunkLoadError specialized。
101. ChunkLoadError no POST retry。
102. no reload loop。
103. browser support policy。
104. feature detection。
105. unsupported≠unauthorized。
106. long-session cleanup。
107. hidden-tab performance。
108. bounded buffers。
109. Overview read-only。
110. Overview partial-safe。
111. Overview freshness。
112. Overview no score。
113. UNKNOWN attention。
114. Market readiness。
115. closed Kline semantics。
116. recovery replay origin。
117. gaps。
118. no recovery on GET。
119. Trading causal chain。
120. no manual BUY。
121. no manual SELL。
122. no direct exchange。
123. Order UNKNOWN critical。
124. no retry-new-order。
125. partial fill distinct。
126. actual fee authoritative display。
127. no frontend PnL authority。
128. Position StrategyVersion preserved。
129. cancel requested≠cancelled。
130. recovery typed。
131. no mark-filled。
132. no release-reservation manual。
133. Risk reasons backend。
134. no frontend Risk calculation。
135. reconciliation mismatch≠repair。
136. restriction recovered≠cleared。
137. Guard armed≠Live。
138. Kill Switch≠force sell。
139. M14 no direct Go-Live。
140. Strategy version lineage。
141. frozen version read-only。
142. GREEN≠BUY_TRIGGER。
143. Edge≠Order。
144. Decision lineage。
145. Promotion stages visible。
146. no highest-return winner。
147. Backtest run≠evaluator。
148. IS≠OOS。
149. Shadow no production order。
150. Candidate stages。
151. AI facts/interpretation distinct。
152. AI proposal≠candidate。
153. MutationPlan typed。
154. tool denial visible。
155. AI no production CTA。
156. Evolution no winner。
157. Research budget visible。
158. Alert≠Incident。
159. recovered≠resolved。
160. Job≠Attempt。
161. Lease≠exactly once。
162. NEVER job no retry。
163. no worker kill UI。
164. BuildIdentity displayed。
165. exact digest displayed。
166. Deployment≠Readiness。
167. Config snapshot revision/hash。
168. FeatureFlag≠Live。
169. drift visible。
170. readiness no score。
171. M14 Go-Live execution unavailable。
172. issuer+subject identity。
173. email not identity。
174. permissions explicit。
175. no credential plaintext。
176. audit actor snapshots。
177. denied audit visible。
178. finding≠repair。
179. backup≠restore verification。
180. restore RECOVERY_MODE。
181. restore≠Live。
182. Redis rebuild semantics。
183. purge typed plan。
184. privacy economics protected。
185. acceptance route exists。
186. missing M15 backend explicit。
187. no fake acceptance PASS。
188. M13 quality evidence correctly labeled。
189. Clock SAFE≠Live Ready。
190. runtime identity。
191. runtime drift。
192. SBOM/provenance。
193. waived≠resolved。
194. diagnostics read-only。
195. no shell。
196. no set-time。
197. no force GC।
198. all Q0 routes real/unavailable-explicit。
199. no fixture runtime data。
200. no `any` critical contract bypass。
201. unknown enum safe。
202. central API client。
203. server cursor pagination。
204. no giant global store。
205. environment-scoped cache。
206. no secret URL。
207. no untrusted raw HTML。
208. safe clipboard。
209. tests across layers。
210. Chromium Playwright。
211. Firefox Playwright。
212. WebKit Playwright。
213. no Safari overclaim。
214. accessibility evidence。
215. visual evidence。
216. bundle evidence。
217. long-session evidence/NOT RUN explicit。
218. backend `mvnw verify` if changed。
219. frontend lint。
220. frontend typecheck。
221. frontend unit tests。
222. production build。
223. Playwright。
224. AGENTS updated。
225. PROJECT_STATUS updated。
226. WORK-QUEUE updated。
227. WORK-UNIT-LOG updated。
228. RISK-REGISTER updated。
229. KNOWN-DEVIATIONS explicit。
230. QSP-15Q requirement mapping。
231. no Q0 silent defer。
232. Completion Report。
233. Codex READY_FOR_REVIEW only。
234. Codex not ACCEPTED。
235. next recommendation M15 only。

---

# 337. Final Constraint

M14 的最终原则必须一直保持：

```text
Backend Authoritative State
→ Typed DTO
→ Frontend Projection
→ Human Understanding
→ Explicit Intent
→ Typed Command
→ Backend Authority
→ Durable Result
→ Projection Refresh
```

而绝不允许：

```text
Frontend State
→ pretend backend state changed
```

前端遇到不确定性：

```text
UNKNOWN
STALE
INDETERMINATE
CONFLICT
OUTDATED
INCOMPATIBLE
```

必须把不确定性展示出来，而不是“为了界面好看”自动变绿。

对于production command：

```text
permission
+ capability
+ environment
+ revision
+ Idempotency-Key
+ reason
+ backend validation
+ authoritative verification
```

缺一不可。

对于Realtime：

```text
connected
→ not enough

connected
+ REST resync
+ revision converged
→ synchronized
```

对于Trading：

```text
Signal
→ Edge
→ Decision
→ Intent
→ Eligibility
→ Risk
→ ExecutionRequest
→ Order
→ Fill
→ Position
→ Portfolio
```

每一层必须在UI中保持独立。

对于UNKNOWN：

```text
UNKNOWN
→ recovery / observation
```

永远不是：

```text
UNKNOWN
→ retry new command
```

对于视觉：

```text
Signal GREEN
≠ success

Signal RED
≠ error

Positive PnL
≠ system healthy

Negative PnL
≠ incident
```

对于版本：

```text
Frontend Loaded
≠ Current
≠ API Compatible
≠ Authorized
```

对于M14与M15/M16边界：

```text
M14
= complete operator surface

M15
= formal system acceptance / release evidence authority

M16
= production readiness / Guard ARM / Live ENABLE / observation drill
```

所以 M14 Acceptance workspace在M15之前必须诚实显示：

```text
capability unavailable
```

而不是假装：

```text
PASS
```

M14 Go-Live页面在M16之前必须诚实停在：

```text
readiness / plan / preflight view
```

而不是为了“页面完整”提供一个绕过正式治理的：

```text
Enable Live
```

只有这样，Operator Console 才是 QSP 的安全操作面，而不是另一个隐藏的交易与治理引擎。
