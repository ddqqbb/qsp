# QSP-14A Operator Console Information Architecture 与 Navigation v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Operator Console Information Architecture / Navigation / Route Governance / Global Context  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Vue Router / Element Plus / Apache ECharts  
> **Backend**: `unx` / REST `/api/v1` / SSE  
> **Node.js**: 24 LTS  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-04A` ～ `QSP-11E`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-13A` ～ `QSP-13E`

---

# 1. Objective

QSP 的 Operator Console 不是一个普通“后台管理系统”。

它需要同时服务：

```text
Market observation
Strategy research
Trading operations
Position / Portfolio monitoring
Backtest / Experiment
Walk-Forward / Shadow
Promotion governance
Live operations
Risk
Incidents
Data Integrity
Release / Validation / Readiness / Go-Live
AI research
System / Security / Configuration / Jobs / Database
```

如果没有统一 Information Architecture，很容易演变为：

```text
菜单按后端模块机械堆叠
同一概念出现在多个入口
Live状态藏在某个二级页面
UNKNOWN状态被普通绿色Badge覆盖
Research与Production操作混在一起
“查看”和“操作”没有视觉区分
同一对象Deep Link无法稳定打开
页面刷新后上下文丢失
权限不足时只隐藏按钮，但路由仍可访问
环境切换/Production身份不明显
用户从Incident跳到Order后无法返回原上下文
状态页、Dashboard、Readiness、Go-Live各自展示不同版本的“系统是否正常”
```

因此 14A 正式建立：

```text
Operator Mental Model
→ Console Information Architecture
→ Route Catalog
→ Navigation Groups
→ Page Identity
→ Global Context
→ Safety Context
→ Permission-Aware Navigation
→ Deep Links
→ Breadcrumb / Back Context
→ Consistent State Semantics
→ Route-Level Authorization
→ Audit-Friendly Navigation
```

核心原则：

> **Operator Console 必须围绕“观察 → 研究 → 决策 → 执行 → 运营 → 治理”的操作者心智模型组织，而不是把 Spring Modulith 后端包名直接暴露成菜单。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Navigation
≠ Authorization

Hidden Menu
≠ Access Denied

Visible Button
≠ Permission Granted

Route Accessible
≠ Action Authorized

Page Status
≠ Domain Authority

Frontend Projection
≠ Source Of Truth

Dashboard Healthy
≠ Live Ready

Live Ready
≠ Live Enabled

Live Enabled
≠ New Entry Allowed

New Entry Allowed
≠ Order Submitted

Restriction
≠ Incident

Incident
≠ Alert

Alert Recovered
≠ Incident Resolved

Production Acceptance
≠ Production Readiness

Production Readiness
≠ Go-Live

Go-Live Approval
≠ Live Enabled

Research
≠ Production Governance

Strategy Champion
≠ Position StrategyVersion

Current Champion
≠ Historical Position Strategy

Release Candidate READY
≠ Production Release

Production Release
≠ Deployed Release

Deployed Release
≠ Live Enabled

Page Refresh
≠ New Business Command

Browser Back
≠ Business Rollback

UI Filter
≠ Server-Side Authorization

UI Sorting
≠ Business Ordering Authority

Client Cache
≠ Authoritative State

SSE Event
≠ Exactly-Once Delivery

UNKNOWN
≠ Healthy

STALE
≠ Healthy

INDETERMINATE
≠ Healthy

WAIVED
≠ PASS

DISABLED
≠ FAILED

Empty State
≠ Error State
```

---

# 3. Core UX Invariants

必须永久成立：

```text
Production environment identity
must always be visible

LiveTradingControl state
must always be visible on production-sensitive pages

ProductionSideEffectGuard state
must always be visible on production-sensitive pages

OperationalRestriction state
must always be visible on production-sensitive pages

UNKNOWN / STALE / INDETERMINATE
must never render as green healthy

critical operator actions
must never depend on hidden navigation state

all production-sensitive mutations
must be authorized by backend

all production-sensitive mutations
must show exact target/context before confirmation

route guards
must not replace backend authorization

permissions
must come from authenticated ActorContext/session projection

menu visibility
must derive from permission/read capability

direct deep-link access
must independently validate route permission

all entity detail pages
must have stable deep-linkable IDs

browser refresh
must preserve route identity

query/filter state
should be URL-serializable when operationally useful

business identifiers
must not be inferred from display names

current environment
must never be inferred only from hostname styling

production-sensitive pages
must show environment + account context

destructive/restrictive actions
must be visually distinct from ordinary navigation

safe restrictive action
must not be visually hidden behind release/enable actions

route transitions
must not silently trigger business mutations

page load
must be read-only unless user explicitly submits a command

SSE reconnect
must not duplicate user-visible mutations

stale projection
must disclose staleness

server denial
must be shown as denial, not generic network error

permission change
must invalidate stale frontend authorization state

logout/session expiry
must clear sensitive cached state

cross-page links
must preserve causal/business context where possible

frontend
must not hold SecretMaterial
```

---

# 4. Scope

本规格定义：

```text
Operator Console IA
Primary Navigation
Secondary Navigation
Route Catalog
Route Metadata
Route Naming
Page Identity
Global Shell
Top Context Bar
Environment Badge
Live Safety Summary
Global Search / Entity Jump
Breadcrumbs
Back Context
Deep Links
Permission-Aware Navigation
Route Authorization
Navigation State
Tab State
URL Query State
Page Status Semantics
Loading / Empty / Error / Stale States
SSE Projection Status
Entity Link Convention
Cross-Module Navigation
Frontend Store Boundaries
API Integration
Audit Context Propagation
Accessibility Baseline
Responsive Baseline
Testing
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
mobile-native app
multi-tenant white-label navigation
user-customizable dashboard builder
arbitrary drag-and-drop navigation
plugin-defined runtime menu injection
percentage-based UI experiments
personalized navigation by behavior tracking
AI-controlled navigation
voice-only operator console
full WCAG certification project
consumer-facing trading terminal
public anonymous pages
```

---

# 6. Operator Personas

V1 console至少考虑：

```text
Viewer
Auditor
Researcher
Research Admin
Strategy Governor
Trading Operator
Live Admin
System Admin
```

对应 12A built-in roles。

---

# 7. Role Is Not Navigation Persona

同一个 Human可有多个 role。

Frontend必须基于：

```text
permissionCodes
```

判断能力，

不是：

```text
if role === LIVE_ADMIN
```

硬编码。

---

# 8. Actor Types

必须正确处理：

```text
HUMAN
SYSTEM
AUTOMATION
AI_SESSION
SERVICE
ANONYMOUS
```

---

# 9. Interactive Console

正式 Operator Console主要面向：

```text
HUMAN
```

---

# 10. Non-Human Actors

SYSTEM/AUTOMATION/AI_SESSION：

可以出现在：

```text
Audit
Job
Research
Incident timeline
```

但不作为 browser interactive session默认身份。

---

# 11. Console Mental Model

V1 一级信息架构固定为：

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

# 12. Why Not Backend Modules

后端：

```text
market
portfolio
strategy
trading
research
backtest
experiment
shadow
ai
evolution
```

是代码边界。

前端导航按：

```text
operator task
```

组织。

---

# 13. Primary Navigation

建议顺序：

```text
1. Overview
2. Market
3. Trading
4. Strategies
5. Research
6. Operations
7. Release
8. System
9. Audit
```

---

# 14. Navigation Order Principle

优先：

```text
daily observation / trading operations
```

再到：

```text
governance / system administration
```

---

# 15. Overview

一级：

```text
Overview
```

默认：

```text
/overview
```

职责：

```text
cross-domain operational summary
```

---

# 16. Overview Does Not Become Mega Dashboard

14A只定义入口。

详细 Dashboard另文档。

---

# 17. Market Group

建议二级：

```text
Market Overview
Klines
Market Data Health
Recovery / Gaps
```

Routes：

```text
/market
/market/klines
/market/health
/market/recovery
```

---

# 18. Trading Group

建议二级：

```text
Portfolio
Positions
Orders
Fills
Trading Intents
Execution Requests
Risk
Reconciliation
```

Routes：

```text
/trading/portfolio
/trading/positions
/trading/orders
/trading/fills
/trading/intents
/trading/execution-requests
/trading/risk
/trading/reconciliation
```

---

# 19. Strategies Group

建议二级：

```text
Strategies
Strategy Versions
Champion
Signals
Decisions
Promotion
```

Routes：

```text
/strategies
/strategies/versions
/strategies/champion
/strategies/signals
/strategies/decisions
/strategies/promotion
```

---

# 20. Research Group

建议二级：

```text
Backtests
Experiments
Walk-Forward
Shadow
AI Research
Hypotheses
Evolution
Research Memory
```

Routes：

```text
/research/backtests
/research/experiments
/research/walk-forward
/research/shadow
/research/ai
/research/hypotheses
/research/evolution
/research/memory
```

---

# 21. Operations Group

建议二级：

```text
Live Operations
Incidents
Alerts
Data Integrity
Clock
Jobs
Backup / DR
Data Lifecycle
```

Routes：

```text
/operations/live
/operations/incidents
/operations/alerts
/operations/integrity
/operations/clock
/operations/jobs
/operations/dr
/operations/data-lifecycle
```

---

# 22. Release Group

建议二级：

```text
Release Candidates
Validation
System Acceptance
Traceability
RC Exit / Handoff
Deployments
Production Acceptance
Production Readiness
Go-Live
```

Routes：

```text
/release/candidates
/release/validation
/release/acceptance
/release/traceability
/release/handoff
/release/deployments
/release/production-acceptance
/release/readiness
/release/go-live
```

---

# 23. System Group

建议二级：

```text
Configuration
Feature Flags
Identity / RBAC
Credentials
Database
Capacity
Dependencies / Supply Chain
API Contracts
Runtime Info
```

Routes：

```text
/system/config
/system/features
/system/identity
/system/credentials
/system/database
/system/capacity
/system/supply-chain
/system/api-contracts
/system/runtime
```

---

# 24. Audit Group

建议二级：

```text
Audit Log
Actor Activity
Change History
```

Routes：

```text
/audit
/audit/actors
/audit/changes
```

---

# 25. Route Naming Convention

Vue Router route `name`：

```text
<area>.<resource>[.<view>]
```

例如：

```text
trading.orders
trading.orders.detail
research.backtests.detail
release.validation.detail
operations.incidents.detail
```

---

# 26. Path Convention

要求：

```text
lowercase
kebab-case
resource-oriented
```

---

# 27. No Action Verbs In Base Resource Route

避免：

```text
/trading/create-order
```

尤其 QSP本身禁止手工直接下单。

---

# 28. Detail Route

正式格式：

```text
/<area>/<resource>/:id
```

例如：

```text
/trading/orders/:orderId
/trading/positions/:positionId
/research/backtests/:backtestRunId
/operations/incidents/:incidentId
```

---

# 29. Nested Context Detail

当资源需要 parent：

```text
/strategies/:strategyId/versions/:strategyVersionId
```

可使用。

---

# 30. Avoid Deep Nesting

默认最多：

```text
3 semantic levels
```

避免 URL过深。

---

# 31. Route Catalog

必须建立：

```ts
export interface RouteCatalogEntry {
  name: RouteName;
  path: string;
  area: ConsoleArea;
  resource: string;
  pageTitleKey: string;
  requiredReadPermissions: PermissionCode[];
  productionSensitive: boolean;
  liveSensitive: boolean;
  supportsDeepLink: boolean;
  supportsSse: boolean;
  breadcrumb: BreadcrumbPolicy;
  navVisibility: NavVisibilityPolicy;
}
```

---

# 32. ConsoleArea

```ts
type ConsoleArea =
  | 'OVERVIEW'
  | 'MARKET'
  | 'TRADING'
  | 'STRATEGIES'
  | 'RESEARCH'
  | 'OPERATIONS'
  | 'RELEASE'
  | 'SYSTEM'
  | 'AUDIT';
```

---

# 33. Route Metadata Must Be Typed

禁止散落：

```ts
meta: {
  whatever: true
}
```

无 schema。

---

# 34. Route Catalog Is Code-Defined

V1：

```text
static typed frontend registry
```

---

# 35. No Backend-Controlled Arbitrary Routes

---

# 36. Route Permission

每 route至少声明：

```text
requiredReadPermissions
```

---

# 37. Read Permission Semantics

如果多个权限是：

```text
ANY_OF
```

必须显式。

如果：

```text
ALL_OF
```

也必须显式。

---

# 38. Permission Requirement

建议：

```ts
type PermissionRequirement =
  | { mode: 'ANY_OF'; permissions: PermissionCode[] }
  | { mode: 'ALL_OF'; permissions: PermissionCode[] };
```

---

# 39. Route Access

Route guard：

```text
session authenticated?
→ ActorContext loaded?
→ permission requirement satisfied?
→ allow
```

否则：

```text
403 page / login
```

---

# 40. Backend Remains Authority

即使前端 route guard错误：

Backend API仍必须：

```text
DENY
```

---

# 41. Menu Visibility

导航只显示用户可访问的：

```text
read pages
```

---

# 42. Hidden Menu ≠ Security

必须测试 direct URL。

---

# 43. Action Permission

页面按钮根据：

```text
specific action permission
```

决定。

例如：

```text
READINESS_READ
```

不等于：

```text
READINESS_APPROVE
```

---

# 44. No Role-Based Button Hardcoding

错误：

```ts
if (role === 'LIVE_ADMIN') showEnableLive()
```

正确：

```text
permissionCodes includes GO_LIVE_EXECUTE
```

---

# 45. Hard Actor Ceilings

即使 session claims异常，

Backend 12A actor ceilings仍 authority。

Frontend可以额外：

```text
hide impossible actions for AI/SYSTEM projection
```

但不是安全边界。

---

# 46. Global App Shell

建议：

```text
QspAppShell
├── AppHeader
├── PrimarySidebar
├── PageHeader
│   ├── Breadcrumb
│   ├── PageTitle
│   └── PageActions
├── GlobalContextBar
├── MainRouterView
└── GlobalOverlays
```

---

# 47. AppHeader

至少：

```text
QSP identity
environment
authenticated actor
session menu
global status shortcut
```

---

# 48. PrimarySidebar

包含：

```text
primary groups
permission-filtered children
collapse state
active route
```

---

# 49. Navigation Collapse State

可本地保存：

```text
localStorage
```

---

# 50. No Sensitive State In localStorage

仅：

```text
UI preference
```

---

# 51. PageHeader

每页统一：

```text
breadcrumb
title
optional context subtitle
primary read/write actions
```

---

# 52. Global Context Bar

生产敏感页面必须显示：

```text
Environment
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
Account
Data freshness summary
```

---

# 53. Global Context Is Not Optional On Production-Sensitive Pages

---

# 54. Environment Identity

显示：

```text
DEV
TEST
ACCEPTANCE
STAGING
PRODUCTION
```

---

# 55. Production Visual Treatment

Production必须：

```text
prominent
persistent
non-dismissable
```

但不依赖纯颜色。

---

# 56. Accessibility

Production提示应同时：

```text
text label + icon + color
```

---

# 57. Environment Source

从：

```text
trusted backend runtime/environment metadata
```

读取。

不是：

```text
window.location.hostname.includes("prod")
```

---

# 58. Account Context

Production-sensitive页显示：

```text
exchange
environment
account alias/id-safe-reference
```

---

# 59. No Secret Account Metadata

不显示：

```text
API key
credential secret
```

---

# 60. Global Safety Summary

正式状态至少：

```text
Live: ENABLED / DISABLED / UNKNOWN
Guard: ARMED / DISARMED / UNKNOWN
Restriction: NONE / ENTRY_BLOCK / EXECUTION_HALT / QUARANTINE / UNKNOWN
```

---

# 61. UNKNOWN Must Be Visually Unsafe

不能：

```text
gray and ignored
```

应明确：

```text
Unknown / cannot confirm
```

---

# 62. Live Summary Is Projection

点击进入：

```text
/operations/live
```

查看 authority详情。

---

# 63. Readiness Summary

可以显示：

```text
READY
NOT_READY
INDETERMINATE
STALE
```

---

# 64. Readiness ≠ Live

UI不能用一个：

```text
“Live Status: Ready”
```

混淆。

---

# 65. Global Context Refresh

通过：

```text
initial REST snapshot
+
SSE updates
+
periodic reconciliation/fallback refresh
```

---

# 66. SSE Disconnect

GlobalContextBar必须显示：

```text
Live updates disconnected
```

而不是继续假装实时。

---

# 67. Stale Threshold

来自 backend projection metadata。

Frontend不要自行猜业务 freshness。

---

# 68. Navigation Groups Permission

如果 group下：

```text
zero visible child
```

则 group隐藏。

---

# 69. Overview Visibility

只要 authenticated：

```text
OVERVIEW_READ
```

或对应 read permission。

---

# 70. Group Badges

允许：

```text
Incidents count
UNKNOWN orders count
Critical integrity count
```

但必须：

```text
bounded low-cardinality aggregate
```

---

# 71. Badge Is Not Authority

点击进入详情。

---

# 72. Badge Failure

如果 aggregate加载失败：

显示：

```text
?
```

或 unknown marker，

不能显示：

```text
0
```

---

# 73. Breadcrumbs

统一：

```text
Area
→ Resource
→ Entity
→ Subview
```

---

# 74. Breadcrumb Entity Label

优先：

```text
safe display label
```

fallback：

```text
opaque ID shortened
```

---

# 75. No Email/Secret In Breadcrumb

---

# 76. Breadcrumb Navigation

只进行：

```text
route navigation
```

不触发业务 mutation。

---

# 77. Back Context

Detail页支持：

```text
Back to previous filtered list
```

---

# 78. Back Context Storage

优先：

```text
URL query
```

其次：

```text
navigation state
```

---

# 79. Browser Refresh

不能使 Detail页变无法恢复。

---

# 80. Deep Link

所有主要业务实体至少支持：

```text
copyable URL
```

---

# 81. Stable Entity URLs

至少：

```text
Order
Fill
Position
Strategy
StrategyVersion
Decision
BacktestRun
Experiment
WalkForwardRun
ShadowRun
PromotionRequest
Incident
IntegrityFinding
ReleaseCandidate
ValidationRun
AcceptanceRun
ReadinessReview
GoLiveExecution
```

---

# 82. Entity Link Component

建议：

```ts
<QspEntityLink
  entityType="ORDER"
  entityId="..."
/>
```

---

# 83. Entity Route Registry

```ts
type EntityRouteResolver = {
  [K in EntityType]: (id: string) => RouteLocationRaw;
};
```

---

# 84. No Handcrafted URL Strings Everywhere

避免：

```ts
router.push(`/orders/${id}`)
```

散落。

---

# 85. Cross-Module Link Examples

Order detail：

```text
ExecutionRequest
TradingIntent
StrategyDecision
Position
Fill
Incident
Audit
```

都可导航。

---

# 86. Position Detail

链接：

```text
originating StrategyVersion
entry Order/Fills
exit Order/Fills
PnL ledger
Risk
Audit
```

---

# 87. Strategy Version Detail

链接：

```text
Backtests
Walk-Forward
Shadow
Promotion
open Positions originating from version
```

---

# 88. Incident Detail

链接：

```text
Alerts
Orders
Reconciliation
Integrity Findings
Deployment
Release
```

---

# 89. Release Candidate Detail

链接：

```text
Validation
Evidence Pack
System Acceptance
Traceability
RC Exit/Handoff
Deployment
```

---

# 90. Global Search / Entity Jump

V1可实现：

```text
search by exact ID / known prefix
```

---

# 91. Not Full-Text Everything

避免巨大搜索项目。

---

# 92. Search Targets

至少：

```text
Order ID
clientOrderId
Position ID
StrategyVersion ID
Incident ID
ReleaseCandidate ID
ValidationRun ID
```

---

# 93. Search Authorization

服务端返回：

```text
only entities caller may read
```

---

# 94. No Client-Side Search Over Sensitive Cached Data

---

# 95. Route Query State

列表页推荐 URL化：

```text
page/cursor
status
symbol
time range
strategyVersion
environment
```

---

# 96. Cursor

API cursor是 opaque。

Frontend：

```text
do not parse
```

---

# 97. Sort

只允许：

```text
server-supported allowlisted sort
```

---

# 98. URL State Example

```text
/trading/orders?status=UNKNOWN&symbol=BTCUSDT
```

---

# 99. Filter Serialization

必须：

```text
stable
bounded
```

---

# 100. Sensitive Filters

不要把：

```text
secret
token
PII
```

放 URL。

---

# 101. Time Range

统一组件：

```text
UTC authority
local display optional
```

---

# 102. Time Display

默认显示：

```text
UTC or configured operator timezone
```

但 hover/detail应可看到：

```text
exact UTC Instant
```

---

# 103. No Ambiguous Local Time

---

# 104. Status Semantics

全局统一：

```text
PASS
FAIL
INDETERMINATE
STALE
UNKNOWN
READY
NOT_READY
ENABLED
DISABLED
ARMED
DISARMED
BLOCKED
WAIVED
RECOVERED
RESOLVED
```

---

# 105. Status Token System

建议：

```ts
interface StatusVisualToken {
  labelKey: string;
  semantic: 'POSITIVE' | 'NEGATIVE' | 'WARNING' | 'NEUTRAL' | 'UNKNOWN';
  icon: string;
  ariaLabelKey: string;
}
```

---

# 106. UNKNOWN Semantic

统一：

```text
UNKNOWN
```

不能模块各自：

```text
N/A
-
No Data
```

混用。

---

# 107. INDETERMINATE

表示：

```text
无法得出可靠结果
```

---

# 108. STALE

表示：

```text
曾有结果，但已过 freshness/compatibility
```

---

# 109. WAIVED

表示：

```text
条件未PASS，但有治理例外
```

---

# 110. RECOVERED

表示：

```text
现象恢复
```

不等于：

```text
resolved / re-armed
```

---

# 111. Global Status Component

建议：

```ts
<QspStatusBadge status="INDETERMINATE" />
```

所有页面复用。

---

# 112. No Module-Specific Green Mapping

---

# 113. Severity Semantics

统一：

```text
INFO
WARNING
HIGH
CRITICAL
```

如果领域使用 SEV1-4：

通过 adapter映射展示，

不要改 domain enum。

---

# 114. Alert Severity

保持原业务值。

---

# 115. Loading State

必须区分：

```text
INITIAL_LOADING
REFRESHING
MUTATING
```

---

# 116. INITIAL_LOADING

首次加载：

显示 skeleton。

---

# 117. REFRESHING

已有数据：

```text
keep existing data visible
+
refresh indicator
```

---

# 118. MUTATING

提交业务 command：

```text
disable duplicate action
show command progress
```

---

# 119. Empty State

表示：

```text
successful query with zero results
```

---

# 120. Error State

表示：

```text
query failed
```

---

# 121. Permission Denied State

单独：

```text
403
```

不要渲染：

```text
“暂无数据”
```

---

# 122. Not Found

单独：

```text
404
```

---

# 123. Conflict

例如：

```text
revision conflict
stale approval
idempotency mismatch
```

显示：

```text
business conflict
```

不是 generic failure。

---

# 124. Unknown Outcome

mutation timeout/unknown：

必须：

```text
do not present as failed-and-safe-to-retry
```

---

# 125. Unknown Mutation UX

显示：

```text
Outcome unknown
→ query authoritative status
```

---

# 126. No Automatic Re-submit

Frontend不因为 timeout：

```text
generate new Idempotency-Key
```

自动重试 mutation。

---

# 127. Retry Read Requests

GET/read可以有限自动 retry。

---

# 128. Retry Mutation

仅按：

```text
same Idempotency-Key
```

且 API contract允许。

---

# 129. Mutation Confirmation

Production-sensitive command必须有：

```text
target
current state
new state
environment
account if relevant
reason if required
```

---

# 130. Confirm Dialog Is Not Authorization

---

# 131. Typed Confirmation

高风险 action可要求：

```text
type exact target name/hash
```

只作为 operator防误操作，

不是安全凭证。

---

# 132. Confirmation Examples

例如 Go-Live：

```text
PRODUCTION
Account
Release
Champion
RiskPolicy
planHash
```

---

# 133. Restrictive Action UX

安全动作例如：

```text
ENTRY_BLOCK
EXECUTION_HALT
```

应容易找到。

---

# 134. Permission-Increasing Actions

例如：

```text
Enable Live
Clear Restriction
Approve Promotion
Activate RiskPolicy
```

必须更强确认。

---

# 135. Safety Asymmetry In UI

正式：

```text
reduce permission
→ prominent / fast

increase permission
→ governed / explicit
```

---

# 136. No Symmetric Styling

“Stop”与“Enable”不能视觉上只是两个同权按钮。

---

# 137. Global Safety Action Surface

14A只规定：

```text
fixed location
```

建议：

```text
AppHeader / GlobalContextBar
```

具体功能另文档。

---

# 138. No Hidden Kill Switch

有权限 Operator必须：

```text
within one navigation action
```

访问 Live safety页面。

---

# 139. Page Title Convention

例如：

```text
Orders
Position ABC123
Release Candidate RC-2026-...
```

---

# 140. Document Title

Browser tab：

```text
<Page> · QSP
```

Production-sensitive页面可：

```text
[PROD] <Page> · QSP
```

---

# 141. Favicon/Title Not Sole Environment Signal

---

# 142. Page Action Placement

统一：

```text
top-right PageHeader actions
```

---

# 143. Row Actions

低风险：

可 row menu。

高风险：

跳 detail页再确认。

---

# 144. No Destructive Primary Action In Dense Table

例如：

```text
Clear Kill Switch
```

不能藏在 table row三点菜单。

---

# 145. Tabs

Detail页可使用：

```text
Overview
Timeline
Relations
Audit
```

---

# 146. Tab State In URL

推荐：

```text
?tab=audit
```

或 child route。

---

# 147. Child Route Preferred When Deep Link Valuable

---

# 148. Modal vs Page

规则：

```text
small confirmation / simple form → modal
complex governance / multi-evidence review → page
```

---

# 149. Production Approval

默认：

```text
dedicated page
```

而不是 tiny modal。

---

# 150. Drawers

适合：

```text
quick inspect
```

不承载关键 final approval。

---

# 151. Table Standard

统一支持：

```text
server pagination
filters
sort
column visibility
loading
empty/error
row deep link
```

---

# 152. No Giant Client-Side Dataset

---

# 153. Table ID Columns

ID可：

```text
shortened display
copy full
```

---

# 154. Financial Values

显示：

```text
DecimalString → exact formatting
```

前端不转换为 binary float进行财务逻辑。

---

# 155. Decimal Library

如需 arithmetic display：

必须使用：

```text
decimal-safe library
```

或 backend计算值。

---

# 156. Frontend Does Not Recalculate Authoritative PnL

---

# 157. Amount Formatting

显示：

```text
base qty
quote value
fee asset
```

避免混淆。

---

# 158. Time Formatting

统一 utility：

```text
formatInstant
formatDuration
formatAge
```

---

# 159. Age Status

如果 backend提供 freshness：

使用 backend status。

前端 `formatAge`只显示时间，不独立决定 READY。

---

# 160. Navigation Store

建议：

```ts
useNavigationStore()
```

只保存：

```text
sidebar collapsed
recent entities
last safe list context
```

---

# 161. Session Store

```ts
useSessionStore()
```

保存：

```text
actor
permissions
auth status
```

---

# 162. Environment Store

```ts
useEnvironmentStore()
```

保存：

```text
environment identity
runtime metadata
```

---

# 163. Safety Store

```ts
useSafetyStore()
```

保存：

```text
Live
Guard
Restriction
Readiness summary
SSE connection state
```

---

# 164. Store Boundary

禁止一个：

```text
useAppStore()
```

包含所有业务。

---

# 165. Domain Stores

按页面需要：

```text
market
trading
strategies
research
operations
release
system
```

但避免把后端 aggregate复制成 giant mutable cache。

---

# 166. Server State

优先：

```text
query/service layer
```

而不是 Pinia永久缓存一切。

---

# 167. Store Persistence

默认：

```text
not persisted
```

除 UI preference。

---

# 168. Logout

必须清：

```text
session
permissions
business cache
SSE subscriptions
recent sensitive entities
```

---

# 169. Session Expiry

同样。

---

# 170. Permission Refresh

如果 backend actor/permission revision变化：

Frontend：

```text
refresh session
re-evaluate routes
hide invalid actions
```

---

# 171. Current Route Becomes Unauthorized

跳：

```text
403
```

或 nearest allowed route，

同时提示：

```text
permissions changed
```

---

# 172. No Silent Redirect For Critical Pages

优先显式 403。

---

# 173. SSE Architecture

统一：

```text
SseClient
→ event envelope parser
→ subject revision guard
→ typed event dispatcher
→ store/query invalidation
```

---

# 174. SSE Does Not Directly Mutate Arbitrary Components

---

# 175. SSE Event Envelope

遵 12I：

```text
eventId
type
version
eventTime
correlation
subject
payload
```

---

# 176. Revision Ordering

旧 revision事件：

```text
ignored
```

---

# 177. RESYNC_REQUIRED

客户端：

```text
clear relevant projection
→ REST snapshot
→ resume
```

---

# 178. SSE Disconnected

页面上：

```text
Realtime updates unavailable
```

---

# 179. No Fake “Live” Badge

---

# 180. Global Error Handling

建立：

```text
ApiError → UiError
```

---

# 181. Error Code Mapping

使用：

```text
errorCode
```

不解析 message。

---

# 182. Common Error UX

至少：

```text
UNAUTHORIZED
FORBIDDEN
NOT_FOUND
CONFLICT
VALIDATION
IDEMPOTENCY
STALE
UNKNOWN_OUTCOME
RATE_LIMIT
SERVICE_UNAVAILABLE
```

---

# 183. Correlation ID

Error panel可显示：

```text
correlationId
```

方便排障。

---

# 184. No Stack Trace To User

---

# 185. Page-Level Error Boundary

Vue组件异常：

```text
page fallback
```

并保留 AppShell。

---

# 186. Global Fatal Error

如果 AppShell关键 metadata无法加载：

```text
safe degraded screen
```

---

# 187. Production Metadata Unknown

生产环境若 environment identity无法确认：

```text
do not allow production-sensitive mutation UI
```

---

# 188. Navigation Under Unknown Environment

只读可按 policy保留，

但：

```text
mutation actions disabled
```

---

# 189. Feature Flags

Navigation可读取：

```text
12G FeatureFlag
```

用于：

```text
hide incomplete non-authority feature
```

---

# 190. Feature Flag Is Not Authorization

---

# 191. Production Sensitive Feature

即使 flag ON：

仍需：

```text
permission
backend governance
```

---

# 192. Route Availability

`RouteAvailability`建议：

```text
AVAILABLE
HIDDEN_BY_FEATURE
DENIED
UNSUPPORTED
```

---

# 193. Unsupported

页面/feature未实现：

不要显示 dead menu。

---

# 194. No Placeholder Menus In Production

---

# 195. Audit Navigation

重要 mutation完成后：

UI可提供：

```text
View Audit Entry
```

---

# 196. Audit Deep Link

例如：

```text
/audit?correlationId=...
```

或 detail route。

---

# 197. Correlation Navigation

从：

```text
Order
Incident
Release
```

可进入相关 Audit。

---

# 198. Audit Read Permission

独立：

```text
AUDIT_READ
```

---

# 199. Audit Not Automatically Visible To All Operators

---

# 200. Recent Items

V1可支持：

```text
recently viewed entities
```

---

# 201. Recent Items Storage

仅：

```text
entity type + opaque ID + safe label
```

本地短期。

---

# 202. No Sensitive Payload Cache

---

# 203. Favorites

V1不必实现。

---

# 204. Keyboard Navigation

至少：

```text
sidebar keyboard accessible
tab order
Enter activation
Escape modal
```

---

# 205. No Keyboard Shortcut For Dangerous Production Action

例如：

```text
Ctrl+Enter = Enable Live
```

禁止。

---

# 206. Accessibility Baseline

必须：

```text
semantic buttons
aria labels
focus management
status not color-only
form labels
dialog focus trap
table accessible names
```

---

# 207. Responsive Baseline

Operator Console优先：

```text
desktop 1440+
laptop 1280+
```

---

# 208. Narrow Screen

允许：

```text
sidebar collapse
table horizontal scroll
```

---

# 209. Mobile

V1只保证：

```text
readable emergency view
```

不保证所有生产 mutation体验。

---

# 210. Production Action On Narrow View

可以：

```text
disable complex high-risk mutation
```

并提示 desktop。

---

# 211. No Device-Specific Security Assumption

Backend仍 authority。

---

# 212. Page Layout Width

数据密集型：

```text
full width
```

研究/表单：

可 constrained content width。

---

# 213. Charts

ECharts仅用于：

```text
time series
PnL
market
capacity
metrics
```

---

# 214. Chart Is Not Sole Evidence

表格/数值应可读取。

---

# 215. Tooltip Time

显示 exact timestamp/value。

---

# 216. Financial Chart Precision

chart可用 number用于绘制，

但原始 authoritative values：

```text
DecimalString
```

保留。

---

# 217. Navigation Analytics

V1不做用户行为追踪。

---

# 218. Privacy

不采集：

```text
clickstream for personalization
```

---

# 219. Frontend Route File Structure

建议：

```text
unm/src/router/
├── index.ts
├── route-catalog.ts
├── route-types.ts
├── guards/
│   ├── auth.guard.ts
│   ├── permission.guard.ts
│   └── environment.guard.ts
└── areas/
    ├── overview.routes.ts
    ├── market.routes.ts
    ├── trading.routes.ts
    ├── strategies.routes.ts
    ├── research.routes.ts
    ├── operations.routes.ts
    ├── release.routes.ts
    ├── system.routes.ts
    └── audit.routes.ts
```

---

# 220. Layout Structure

建议：

```text
unm/src/layouts/
├── QspAppShell.vue
├── components/
│   ├── AppHeader.vue
│   ├── PrimarySidebar.vue
│   ├── GlobalContextBar.vue
│   ├── PageHeader.vue
│   ├── QspBreadcrumb.vue
│   └── GlobalConnectionStatus.vue
```

---

# 221. Shared Components

建议：

```text
QspStatusBadge
QspEntityLink
QspEnvironmentBadge
QspPermissionGuard
QspEmptyState
QspErrorState
QspLoadingState
QspStaleBanner
QspUnknownBanner
QspDangerAction
QspRestrictiveAction
QspCopyId
QspUtcTime
```

---

# 222. Permission Guard Component

只负责：

```text
presentation
```

不能替代 API authorization。

---

# 223. Page Meta

建议：

```ts
interface QspRouteMeta {
  area: ConsoleArea;
  titleKey: string;
  permission: PermissionRequirement;
  productionSensitive: boolean;
  liveSensitive: boolean;
  requiresEnvironmentIdentity: boolean;
  featureFlag?: FeatureFlagKey;
  breadcrumb: BreadcrumbPolicy;
}
```

---

# 224. Route Catalog Validation

启动/测试时验证：

```text
unique route name
unique path
valid area
valid permission
valid feature flag
valid breadcrumb
```

---

# 225. Navigation Catalog

从 route catalog生成：

```text
sidebar
```

避免两套配置漂移。

---

# 226. Not Every Route Is Sidebar Item

Detail route：

```text
navVisibility = HIDDEN
```

但仍在 catalog。

---

# 227. Nav Item Metadata

```ts
interface NavigationItem {
  id: string;
  labelKey: string;
  icon: string;
  routeName: RouteName;
  order: number;
  permission: PermissionRequirement;
  badgeSource?: BadgeSource;
}
```

---

# 228. Icon Semantics

不要靠图标表达安全状态。

---

# 229. Internationalization

V1即使仅中文 UI，也应：

```text
labelKey
```

而不是 route config写死中文。

---

# 230. Technical Identifiers

页面可显示英文 enum/id。

中文解释由 i18n。

---

# 231. API Service Structure

建议：

```text
unm/src/api/
├── client.ts
├── errors.ts
├── types/
├── market.api.ts
├── trading.api.ts
├── strategy.api.ts
├── research.api.ts
├── operations.api.ts
├── release.api.ts
├── system.api.ts
└── audit.api.ts
```

---

# 232. No Axios/Fetch Directly In Components

---

# 233. Generated API Types

如 12I OpenAPI生成：

```text
generated/
```

业务 UI adapter与 generated DTO分离。

---

# 234. View Model Adapter

允许：

```text
API DTO
→ typed UI ViewModel
```

---

# 235. No Domain Logic Duplication

例如：

```text
PnL calculation
Risk admission
Readiness computation
```

不要前端重写。

---

# 236. Route Guards Order

建议：

```text
1. session
2. environment metadata
3. feature availability
4. permission
5. route-specific context
```

---

# 237. Guard Failure

不得：

```text
trigger mutation
```

---

# 238. Navigation Loading

ActorContext未加载时：

```text
show shell loading
```

不要先显示所有菜单再闪烁隐藏。

---

# 239. Permission Denied Deep Link

返回：

```text
403 page
```

包括：

```text
requested route name
correlation if API denied
```

不泄露资源内容。

---

# 240. Entity Not Found Vs Forbidden

Frontend遵 backend响应。

不要通过：

```text
先查存在性
```

泄露资源。

---

# 241. Global Not Found

```text
404
```

含：

```text
Back to Overview
```

---

# 242. Default Redirect

`/`：

```text
→ /overview
```

若 Overview无权限：

```text
→ first allowed route
```

---

# 243. Login Redirect

登录后恢复：

```text
safe intended route
```

---

# 244. Open Redirect Protection

`redirect` query必须：

```text
internal route only
```

---

# 245. Logout Redirect

→ login。

---

# 246. Session Timeout

保存的 intended route：

不得包含敏感 token query。

---

# 247. URL Secrets

全系统禁止：

```text
accessToken
secret
credential
API key
```

出现在 URL。

---

# 248. URL IDs

opaque entity IDs允许。

---

# 249. Navigation On Mutation Success

原则：

```text
do not unexpectedly navigate away
```

除 create flow明确。

---

# 250. Create Flow

例如 Research Experiment创建：

```text
success
→ detail route
```

---

# 251. Governance Approval Flow

完成 approval：

```text
stay detail
→ refresh authoritative state
```

---

# 252. Delete Semantics

QSP大多数 governance records不可 delete。

Navigation不设计 generic Delete。

---

# 253. Archive/Retire

如果 domain支持：

使用：

```text
Retire
Archive
```

明确语义。

---

# 254. No Generic CRUD Language For Governance

---

# 255. Navigation State Versioning

Route rename时：

考虑：

```text
legacy redirect
```

至少一个 release周期。

---

# 256. Bookmark Compatibility

重要 detail routes不随意改。

---

# 257. Route Alias

仅：

```text
safe GET navigation
```

不用于 action route。

---

# 258. UI Version Metadata

App可显示：

```text
frontend artifact digest/version
backend build identity
```

在：

```text
/system/runtime
```

---

# 259. Global Footer

V1不需要持续显示 build hash，

避免占空间。

---

# 260. Runtime Mismatch

如果 frontend/backend API incompatible：

显示：

```text
Version mismatch
```

并禁用 mutation。

---

# 261. API Compatibility Check

启动时读取：

```text
API version/contract metadata
```

---

# 262. Frontend Build + Backend API

必须：

```text
supported combination
```

---

# 263. Unsupported Combination

fail safe：

```text
read-only/degraded or hard block
```

按 severity。

---

# 264. Global Connection State

至少：

```text
API CONNECTED/DISCONNECTED
SSE CONNECTED/RECONNECTING/DISCONNECTED
```

---

# 265. Connection State Is Not Market Readiness

---

# 266. Page-Specific Data Freshness

页面显示：

```text
asOf
revision
freshness
```

按 API返回。

---

# 267. No Silent Data Freeze

---

# 268. Cache Busting

frontend deploy应：

```text
content-hashed assets
```

---

# 269. Old Frontend Tab

如果检测到 incompatible backend：

提示：

```text
Reload required
```

---

# 270. No Auto-Reload During Mutation

---

# 271. Page Error Recovery

read-only页：

```text
Retry
```

mutation页 unknown outcome：

```text
Check Status
```

不是 Retry Command。

---

# 272. Cross-Page Context Chips

例如：

```text
Symbol BTCUSDT
StrategyVersion SV-...
Position P-...
```

可显示在 PageHeader。

---

# 273. Context Chip Click

跳相关 entity。

---

# 274. Context Chip Does Not Imply Filter Authority

---

# 275. Production-Sensitive Route Definition

至少：

```text
Trading
Operations Live
Risk
Reconciliation
Release Deployments
Production Acceptance
Readiness
Go-Live
Credentials
Config production changes
```

---

# 276. Research Pages

默认：

```text
productionSensitive = false
```

但如果读取 production-derived Research Memory：

仍遵 permission。

---

# 277. AI Research Page

必须显著：

```text
AI has no production authority
```

可显示 boundary status。

---

# 278. Release Page

显著显示：

```text
Validation ≠ Deployment ≠ Go-Live
```

在关键流程标题/stepper中。

---

# 279. Stepper

适用于：

```text
Release Candidate
→ Validation
→ RC Exit/Handoff
→ Deployment
→ Production Acceptance
→ Readiness
→ Go-Live
```

---

# 280. Stepper Is Historical/State Projection

不能点击任意未来步骤强制跳转业务状态。

点击只：

```text
navigate to page
```

---

# 281. Strategy Lifecycle Stepper

可：

```text
DRAFT
→ CANDIDATE
→ Backtest
→ Walk-Forward
→ Shadow
→ Promotion
→ Champion
```

同样只显示，不直接 mutate。

---

# 282. Operator Breadcrumb + Lifecycle

两者不要混为一个控件。

---

# 283. Search Params Type Safety

建议：

```text
zod-like schema
```

但除非项目已选库，不强制新增依赖。

可以自建 typed parser。

---

# 284. Invalid Query Param

回退：

```text
safe default
```

并不执行 mutation。

---

# 285. ID Param Validation

仅格式级校验。

存在性由 backend。

---

# 286. Frontend Testing Strategy

必须覆盖：

```text
route catalog
navigation rendering
permission guards
environment identity
status semantics
deep links
browser refresh
SSE reconnect
unknown outcome UX
403/404
production-sensitive action boundaries
```

---

# 287. Unit Tests — Route Catalog

至少：

```text
all route names unique
all paths unique
all areas valid
all sidebar entries resolve route
all detail routes hidden from sidebar
all production-sensitive routes require environment identity
all permission metadata valid
no forbidden direct action route
```

---

# 288. Unit Tests — Permission Navigation

至少：

```text
VIEWER sees read-only allowed pages
RESEARCHER sees research pages
TRADING_OPERATOR sees trading operations
LIVE_ADMIN sees Go-Live governed actions
SYSTEM_ADMIN does not magically gain business permissions unless permission exists
```

---

# 289. Permission Tests Use Permission Sets

不要测试：

```text
role name → menu
```

作为唯一逻辑。

---

# 290. Direct Route Test

菜单隐藏后：

```text
direct URL
→ 403
```

---

# 291. Backend Denial Test

即使 UI错误显示按钮：

mock/test backend 403：

```text
UI displays denied
no optimistic success
```

---

# 292. Environment Tests

```text
DEV
ACCEPTANCE
STAGING
PRODUCTION
UNKNOWN
```

---

# 293. Production Badge Test

不依赖颜色。

---

# 294. Environment Unknown Test

生产-sensitive mutation：

```text
disabled
```

---

# 295. Status Badge Tests

```text
UNKNOWN
STALE
INDETERMINATE
WAIVED
PASS
FAIL
READY
NOT_READY
```

都独立 rendering。

---

# 296. Never Green Tests

断言：

```text
UNKNOWN/STALE/INDETERMINATE/WAIVED
```

不使用 clean-positive semantic。

---

# 297. Loading State Tests

```text
initial
refresh
mutation
```

---

# 298. Empty/Error/Denied Tests

三者必须不同。

---

# 299. Deep Link Tests

至少：

```text
Order
Position
StrategyVersion
Incident
ReleaseCandidate
ValidationRun
ReadinessReview
GoLiveExecution
```

刷新可恢复。

---

# 300. Breadcrumb Tests

detail route：

```text
correct hierarchy
```

---

# 301. Back Context Tests

filtered list：

```text
detail
→ back
→ filter preserved
```

---

# 302. SSE Tests

至少：

```text
connect
disconnect
reconnect
old revision ignored
RESYNC_REQUIRED
REST snapshot refresh
```

---

# 303. SSE Unknown State

disconnect期间：

```text
realtime unavailable
```

visible。

---

# 304. Mutation Timeout Test

```text
timeout
→ unknown outcome UI
→ no new Idempotency-Key retry
```

---

# 305. Revision Conflict Test

```text
409 conflict
→ stale state
→ refresh
```

---

# 306. Session Permission Change Test

permission revoked：

```text
current critical route
→ 403
```

---

# 307. Logout Test

clears：

```text
session
business stores
SSE
recent items
```

---

# 308. Search Tests

exact ID：

```text
authorized entity
```

unauthorized：

```text
not exposed
```

---

# 309. URL Secret Test

navigation/search：

```text
no token/secret
```

---

# 310. Financial Formatting Test

大 decimal/small decimal：

```text
no JS precision loss in display source
```

---

# 311. Timezone Test

same Instant：

```text
correct UTC exact value
```

---

# 312. Accessibility Tests

至少：

```text
keyboard nav
focus dialog
aria status
non-color production indicator
```

---

# 313. Playwright Core Navigation

至少：

```text
login
overview
market
trading
strategies
research
operations
release
system
audit
```

按 permission访问。

---

# 314. Playwright Production Safety

在 acceptance env：

```text
production-like UI label
Live/Guard/Restriction visible
```

但 gateway仍 fake。

---

# 315. Playwright 403

direct deep link unauthorized。

---

# 316. Playwright Unknown Order

从：

```text
global badge
→ Orders filtered UNKNOWN
→ Order detail
→ Incident/Audit relation
```

---

# 317. Playwright Release Journey

从：

```text
ReleaseCandidate
→ Validation
→ Acceptance
→ Traceability
→ Handoff
→ Deployment
→ Production Acceptance
→ Readiness
→ Go-Live
```

只导航，不绕过 governance。

---

# 318. Architecture Tests

必须断言：

```text
components do not import raw fetch client directly
route catalog is single nav source
permission checks use PermissionCode
no role-name-only action authorization
no component reimplements PnL/Risk/Readiness
no SecretMaterial type in frontend
no production mutation on route enter
no test-only acceptance control route in production UI
```

---

# 319. API Contract Tests

前端：

```text
generated types compile
error code mapping exhaustive enough
DecimalString respected
SSE envelopes parsed
```

---

# 320. Visual Regression

V1可选。

不能成为：

```text
financial correctness proof
```

---

# 321. Frontend Performance

Navigation shell：

```text
route-level code splitting
```

建议。

---

# 322. Lazy Routes

大页面：

```text
lazy import
```

---

# 323. Critical Global Shell

保持小。

---

# 324. No Entire App Eager Load

---

# 325. Navigation Latency

不需要微秒 SLA，

但：

```text
sidebar interaction immediate
route transition shows loading
```

---

# 326. Error Telemetry

Frontend error可发送：

```text
safe error telemetry
```

不含：

```text
secret
full sensitive payload
```

---

# 327. Browser Console

Production不要打印：

```text
tokens
credential refs with secret material
full API response indiscriminately
```

---

# 328. Debug Mode

production：

```text
off by default
```

---

# 329. Copy ID

允许 copy：

```text
opaque business IDs
correlation IDs
hashes
```

---

# 330. Copy Secret

无此 UI。

---

# 331. Route-Level Documentation

每一级 route catalog entry建议有：

```text
purpose
primary user
permissions
production sensitive?
deep link?
```

---

# 332. Navigation Documentation

Codex必须生成：

```text
docs/frontend/OPERATOR-CONSOLE-IA.md
docs/frontend/ROUTE-CATALOG.md
docs/frontend/STATUS-SEMANTICS.md
docs/frontend/FRONTEND-PERMISSION-GUIDE.md
```

---

# 333. OPERATOR-CONSOLE-IA

至少包含：

```text
primary areas
secondary nav
mental model
production context
cross-module links
```

---

# 334. ROUTE-CATALOG

至少：

```text
route name
path
page
permission
productionSensitive
feature flag
deep link
```

---

# 335. STATUS-SEMANTICS

至少：

```text
PASS/FAIL
READY/NOT_READY
UNKNOWN
STALE
INDETERMINATE
WAIVED
RECOVERED/RESOLVED
```

---

# 336. FRONTEND-PERMISSION-GUIDE

至少：

```text
route read permission
action permission
direct deep link
backend authority
session refresh
```

---

# 337. Implementation Tasks

## Task 1 — Typed Route Catalog

建立：

```text
route-types.ts
route-catalog.ts
```

## Task 2 — Area Route Modules

建立第 219 节目录。

## Task 3 — Navigation Generation

sidebar从 Route Catalog派生。

## Task 4 — Permission Guards

session + permission + environment。

## Task 5 — QspAppShell

实现：

```text
AppHeader
Sidebar
PageHeader
GlobalContextBar
RouterView
```

## Task 6 — Environment Context

trusted backend metadata。

## Task 7 — Safety Context

Live/Guard/Restriction/Readiness。

## Task 8 — Global Status Semantics

`QspStatusBadge`。

## Task 9 — Entity Link Registry

统一 deep links。

## Task 10 — Breadcrumbs

route metadata驱动。

## Task 11 — Back Context

列表filter URL化。

## Task 12 — Error State

403/404/conflict/unknown outcome。

## Task 13 — SSE Infrastructure

typed central dispatcher。

## Task 14 — Stores

session/environment/safety/navigation边界。

## Task 15 — API Client

centralized typed client。

## Task 16 — Decimal / Time Utilities

统一 formatting。

## Task 17 — Production Safety UX

persistent environment + safety indicators。

## Task 18 — Feature Availability

Feature Flag只控制availability，不控制authorization。

## Task 19 — Global Search

exact entity jump。

## Task 20 — Accessibility

基础 keyboard/focus/status。

## Task 21 — Tests

完成 unit/component/Playwright。

## Task 22 — Documentation

生成第 332 节文件。

---

# 338. Suggested Initial Route Catalog

V1最少：

```text
overview

market.overview
market.klines
market.health
market.recovery

trading.portfolio
trading.positions
trading.positions.detail
trading.orders
trading.orders.detail
trading.fills
trading.fills.detail
trading.intents
trading.intents.detail
trading.executionRequests
trading.executionRequests.detail
trading.risk
trading.reconciliation

strategies.list
strategies.detail
strategies.versions
strategies.versionDetail
strategies.champion
strategies.signals
strategies.decisions
strategies.decisionDetail
strategies.promotion
strategies.promotionDetail

research.backtests
research.backtestDetail
research.experiments
research.experimentDetail
research.walkForward
research.walkForwardDetail
research.shadow
research.shadowDetail
research.ai
research.hypotheses
research.hypothesisDetail
research.evolution
research.memory

operations.live
operations.incidents
operations.incidentDetail
operations.alerts
operations.integrity
operations.integrityDetail
operations.clock
operations.jobs
operations.jobDetail
operations.dr
operations.dataLifecycle

release.candidates
release.candidateDetail
release.validation
release.validationDetail
release.acceptance
release.acceptanceDetail
release.traceability
release.handoff
release.deployments
release.deploymentDetail
release.productionAcceptance
release.readiness
release.readinessDetail
release.goLive
release.goLiveDetail

system.config
system.features
system.identity
system.credentials
system.database
system.capacity
system.supplyChain
system.apiContracts
system.runtime

audit.log
audit.actors
audit.changes
```

---

# 339. Route Permission Mapping Principle

不要在本规格硬写全部 permission catalog复制版。

实现时：

```text
reuse 12A canonical PermissionCode
```

---

# 340. Examples

例如：

```text
trading.orders
→ ORDER_READ

release.readiness
→ READINESS_READ

release.goLive
→ GO_LIVE_READ or appropriate existing read permission

system.config
→ CONFIG_READ

audit.log
→ AUDIT_READ
```

---

# 341. Missing Read Permission

若 12A现有 permission catalog缺少某纯read permission：

必须：

```text
extend 12A-style catalog
```

而不是借用 write permission。

---

# 342. Read vs Write

必须尽可能分离：

```text
READ
CREATE
APPROVE
EXECUTE
MANAGE
```

---

# 343. Operator Console Startup

正式顺序：

```text
load session
→ load ActorContext/permissions
→ load environment/runtime metadata
→ load global safety snapshot
→ connect SSE
→ resolve intended route
→ render allowed navigation
```

---

# 344. Startup Failure — Session

→ login。

---

# 345. Startup Failure — Environment Metadata

如果无法确认：

```text
safe degraded shell
```

production mutations禁用。

---

# 346. Startup Failure — Safety Snapshot

显示：

```text
Safety status UNKNOWN
```

---

# 347. Startup Failure — SSE

REST still usable，

但：

```text
Realtime disconnected
```

明显显示。

---

# 348. Startup Failure Does Not Fabricate Healthy

---

# 349. Page Refresh

每 detail页：

```text
route params
→ REST authoritative load
```

不依赖内存 store已有数据。

---

# 350. Navigation Race

快速切换页面时：

```text
cancel/ignore stale requests
```

---

# 351. Stale Request Response

旧 route request不能覆盖新 route state。

---

# 352. AbortController

可用于 GET。

---

# 353. Mutation Request

不能因为导航切走：

```text
assume cancelled
```

结果必须按 authoritative API查询。

---

# 354. Page Leave During Mutation

可以提示：

```text
operation submitted
```

并保留 operation link。

---

# 355. Browser Close

不会回滚 server command。

---

# 356. Route State & Idempotency

Idempotency-Key：

属于 command，

不存入 URL。

---

# 357. Command Result Deep Link

mutation完成后应能：

```text
open created/affected entity
```

---

# 358. Global Toast

适合：

```text
success informational
read request failure
```

---

# 359. Critical State Change

不能只 toast。

应：

```text
page state update
+
persistent status
```

---

# 360. Toast Expiry

不能导致用户忘记：

```text
Live ENABLED
Restriction ACTIVE
```

这些由 persistent context bar显示。

---

# 361. Confirmation Reason

某些治理 action要求：

```text
reason
```

应使用 structured field。

---

# 362. No Free-Text As Sole Approval Data

---

# 363. Hash Display

长 hash：

```text
short display
copy full
```

---

# 364. Exact Hash Confirmation

高风险 approval页可要求：

```text
full/short hash comparison
```

---

# 365. Entity Labels

例如 Strategy：

```text
displayName
+
version
+
ID
```

避免只显示名字。

---

# 366. Duplicate Names

不影响 identity。

---

# 367. Symbol

V1 BTCUSDT初始，

但 UI route/filter不得：

```text
hardcode BTC
```

---

# 368. Interval

V1 15m初始，

但 UI不得：

```text
hardcode 15m only
```

除 initial default。

---

# 369. Exchange

V1 Binance Spot初始，

但导航概念：

```text
Market
Trading
```

不能叫：

```text
Binance Orders
```

---

# 370. AI

导航叫：

```text
AI Research
```

而不是：

```text
AI Trading
```

---

# 371. Research vs Live Visual Separation

Research页面：

```text
Research context
```

Production pages：

```text
Production context
```

不能混同。

---

# 372. Shadow

明确：

```text
Simulated / no production order
```

---

# 373. Paper

明确：

```text
Paper
```

---

# 374. Backtest

明确：

```text
Historical replay
```

---

# 375. Environment + Execution Mode

必要页面同时显示：

```text
Environment
Execution Mode
```

---

# 376. Execution Mode

至少：

```text
BACKTEST
PAPER
SHADOW
LIVE
```

---

# 377. LIVE Badge

只有：

```text
actual execution mode
```

使用。

不要把：

```text
Live Readiness
```

渲染成 LIVE mode。

---

# 378. List Detail Navigation

列表 row click：

默认打开：

```text
detail
```

但文本选择/按钮不应误触。

---

# 379. New Tab

Deep links支持 browser：

```text
open in new tab
```

---

# 380. Session In New Tab

同浏览器 auth机制。

---

# 381. Multi-Tab Stale State

SSE + revision处理。

---

# 382. Permission Change Across Tabs

session refresh/SSE或 periodic auth metadata refresh。

---

# 383. No Cross-Tab Mutation Lock Assumption

Backend optimistic concurrency/idempotency authority。

---

# 384. Global Navigation Loading Budget

不硬编码 SLA，

但 route shell不应等待：

```text
all domain data
```

才渲染。

---

# 385. Lazy Business Data

page mount后加载。

---

# 386. Page Skeletons

统一设计。

---

# 387. Error Retry Button

read request：

```text
Retry
```

mutation unknown：

```text
Check Status
```

---

# 388. Auditability Of UI

无需记录每次 page view。

---

# 389. Sensitive Mutation

后端审计已记录。

---

# 390. UI Reason/Target

必须传给 typed command，

不靠客户端日志。

---

# 391. Browser Storage

允许：

```text
sidebar preference
timezone preference
table column preference
```

---

# 392. Browser Storage Forbidden

```text
access token if auth design forbids
secret
credential material
full audit payload
financial authority cache
```

---

# 393. Local Time Preference

可保存。

---

# 394. UTC Authority

后台/数据保持 UTC。

---

# 395. Navigation Version

可定义：

```text
NAV_CATALOG_VERSION
```

用于 debug，不必DB持久化。

---

# 396. Build Validation

13D frontend stage应验证：

```text
route catalog
permission metadata
production-sensitive routes
```

---

# 397. 13A Operator UI Acceptance

必须消费 14A routes。

---

# 398. 13C Traceability

14A新增Q0/Q1 UX requirements：

加入：

```text
Requirement Registry
```

尤其：

```text
UNKNOWN not green
Production identity persistent
direct route auth
Live/Guard/Restriction visible
```

---

# 399. 13E Handoff

如果新增 Operator-critical route：

Runbook/Handoff需确认：

```text
UI available
```

---

# 400. Required Playwright Traceability

至少建立：

```text
E2E-UI-NAVIGATION-001
E2E-UI-PRODUCTION-CONTEXT-001
E2E-UI-RBAC-DENY-001
E2E-UI-UNKNOWN-STATE-001
E2E-UI-SSE-RESYNC-001
```

---

# 401. E2E-UI-NAVIGATION-001

验证：

```text
all allowed primary groups
deep links
breadcrumbs
back context
refresh
```

---

# 402. E2E-UI-PRODUCTION-CONTEXT-001

验证：

```text
PRODUCTION always visible
Live
Guard
Restriction
Account
```

---

# 403. E2E-UI-RBAC-DENY-001

验证：

```text
menu hidden
direct route denied
backend API denied
```

---

# 404. E2E-UI-UNKNOWN-STATE-001

验证：

```text
UNKNOWN/STALE/INDETERMINATE
never render healthy
```

---

# 405. E2E-UI-SSE-RESYNC-001

验证：

```text
disconnect
reconnect
RESYNC_REQUIRED
REST snapshot
correct revision
```

---

# 406. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Information Architecture:
- primary areas:
- secondary navigation:
- mental model:
- operator personas:

Route Catalog:
- route types:
- route metadata:
- route names:
- paths:
- detail routes:
- deep links:
- validation:

Permissions:
- route read permissions:
- action permissions:
- direct URL:
- backend deny:
- session refresh:

App Shell:
- AppHeader:
- Sidebar:
- PageHeader:
- GlobalContextBar:
- Global overlays:

Environment:
- trusted source:
- PRODUCTION indicator:
- UNKNOWN behavior:
- account context:

Safety Context:
- Live:
- Guard:
- Restriction:
- Readiness:
- SSE state:

Status Semantics:
- PASS/FAIL:
- UNKNOWN:
- STALE:
- INDETERMINATE:
- WAIVED:
- RECOVERED/RESOLVED:

Navigation:
- breadcrumbs:
- back context:
- query-state:
- entity links:
- global search:

State Management:
- session store:
- environment store:
- safety store:
- navigation store:
- domain stores:
- persistence rules:

SSE:
- envelope:
- revision:
- reconnect:
- resync:

Errors:
- 401/403/404:
- conflict:
- idempotency:
- unknown outcome:
- correlation:

Production UX:
- restrictive actions:
- permission-increasing actions:
- confirmation:
- persistent safety state:

Frontend Utilities:
- DecimalString:
- UTC:
- IDs:
- status badges:

Accessibility:
- keyboard:
- aria:
- non-color status:

Tests:
- unit:
- component:
- Playwright:
- architecture:

Traceability:
- E2E-UI-NAVIGATION-001
- E2E-UI-PRODUCTION-CONTEXT-001
- E2E-UI-RBAC-DENY-001
- E2E-UI-UNKNOWN-STATE-001
- E2E-UI-SSE-RESYNC-001

Documentation:
- OPERATOR-CONSOLE-IA.md
- ROUTE-CATALOG.md
- STATUS-SEMANTICS.md
- FRONTEND-PERMISSION-GUIDE.md

Verification:
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- mvn verify where contract integration applies

Changed files:
- ...

Deferred:
- mobile-native console
- custom dashboard builder
- user-personalized navigation
- runtime plugin menus
- navigation analytics
- full-text global search
- AI-controlled navigation

TODO:
- ...

Blockers:
- ...
```

---

# 407. Acceptance Criteria

完成后必须满足：

1. Navigation ≠ Authorization。
2. Hidden menu ≠ denied。
3. Visible button ≠ permission。
4. Route accessible ≠ action authorized。
5. Page status ≠ domain authority。
6. frontend projection ≠ source of truth。
7. Dashboard healthy ≠ Live Ready。
8. Live Ready ≠ Live Enabled。
9. Live Enabled ≠ entry allowed。
10. entry allowed ≠ order submitted。
11. Restriction ≠ Incident。
12. Incident ≠ Alert。
13. recovered ≠ resolved。
14. Production Acceptance ≠ Readiness。
15. Readiness ≠ Go-Live。
16. Champion ≠ Position StrategyVersion。
17. RC READY ≠ Production Release。
18. Production Release ≠ deployed。
19. deployed ≠ Live enabled。
20. refresh ≠ command。
21. browser back ≠ rollback。
22. filter ≠ authorization。
23. client cache ≠ authority。
24. SSE ≠ exactly-once。
25. UNKNOWN not healthy。
26. STALE not healthy。
27. INDETERMINATE not healthy。
28. WAIVED not PASS。
29. empty ≠ error。
30. Production identity always visible。
31. Live state always visible on sensitive pages。
32. Guard always visible。
33. Restriction always visible。
34. route guard not backend replacement。
35. exact permission-based navigation。
36. deep links stable。
37. refresh preserves identity。
38. URL filter state where useful。
39. no display-name identity。
40. environment not inferred from hostname。
41. production pages show account context。
42. restrictive actions visually distinct。
43. route transition no mutation。
44. page load read-only。
45. SSE stale disclosed。
46. server deny not generic network error。
47. permission changes invalidate stale UI auth。
48. logout clears sensitive state。
49. cross-page causal links完成。
50. no SecretMaterial frontend。
51. primary IA完成。
52. Market nav完成。
53. Trading nav完成。
54. Strategies nav完成。
55. Research nav完成。
56. Operations nav完成。
57. Release nav完成。
58. System nav完成。
59. Audit nav完成。
60. route naming完成。
61. path convention完成。
62. typed route catalog完成。
63. code-defined catalog完成。
64. permission requirement模式完成。
65. direct route permission完成。
66. menu filtered by permission完成。
67. action permissions独立完成。
68. no role-only auth logic。
69. AppShell完成。
70. GlobalContextBar完成。
71. environment source trusted。
72. production indicator non-dismissible。
73. account context完成。
74. safety summary完成。
75. UNKNOWN unsafe visual完成。
76. readiness separate Live完成。
77. global snapshot + SSE完成。
78. SSE disconnect visible。
79. group badges unknown behavior正确。
80. breadcrumbs完成。
81. back context完成。
82. deep links完成。
83. entity route registry完成。
84. no handcrafted URLs散落。
85. cross-module links完成。
86. exact ID search完成。
87. search auth完成。
88. URL query state完成。
89. cursor opaque完成。
90. server sort allowlist完成。
91. no sensitive URL params。
92. UTC time semantics完成。
93. status token system完成。
94. UNKNOWN/INDETERMINATE/STALE/WAIVED统一完成。
95. loading states分离完成。
96. empty/error/denied分离完成。
97. unknown mutation UX完成。
98. no auto mutation retry。
99. same idempotency retry规则完成。
100. production mutation confirmation完成。
101. restrictive vs permission-increasing asymmetry完成。
102. Kill/Safety path one-navigation-away完成。
103. title convention完成。
104. page action placement完成。
105. high-risk row action restriction完成。
106. tabs/deep link policy完成。
107. modal/page/drawer rule完成。
108. table standard完成。
109. DecimalString safety完成。
110. frontend no PnL authority完成。
111. time utility完成。
112. store boundaries完成。
113. no giant app store。
114. server state not overcached。
115. logout/session expiry clearing完成。
116. permission refresh完成。
117. 403 route behavior完成。
118. SSE dispatcher完成。
119. revision/resync完成。
120. common error mapping完成。
121. correlation display完成。
122. no stack trace exposure。
123. safe degraded shell完成。
124. env unknown disables mutations。
125. feature flags not auth完成。
126. no placeholder menus。
127. audit deep links完成。
128. keyboard/accessibility baseline完成。
129. no dangerous shortcut。
130. responsive baseline完成。
131. chart not sole evidence。
132. no navigation behavior tracking。
133. router structure完成。
134. layout structure完成。
135. shared components完成。
136. typed route meta完成。
137. route catalog validation完成。
138. sidebar derived from catalog。
139. i18n keys完成。
140. centralized API client完成。
141. no fetch in components。
142. generated API adapter boundary完成。
143. no domain logic duplication。
144. guard order完成。
145. no menu flash before permissions。
146. not found vs forbidden正确。
147. default/login redirect正确。
148. open redirect防护完成。
149. no URL secrets。
150. mutation navigation semantics完成。
151. no generic delete governance。
152. route alias/bookmark compatibility完成。
153. runtime metadata page完成。
154. API compatibility mismatch处理完成。
155. global connection state完成。
156. page data freshness完成。
157. old frontend tab mismatch提示完成。
158. read retry vs mutation status check完成。
159. lifecycle steppers不触发状态转换。
160. search param typed parsing完成。
161. route catalog tests完成。
162. permission tests完成。
163. direct URL tests完成。
164. backend deny tests完成。
165. environment tests完成。
166. status tests完成。
167. loading/empty/error tests完成。
168. deep link tests完成。
169. breadcrumb/back-context tests完成。
170. SSE tests完成。
171. mutation timeout tests完成。
172. conflict tests完成。
173. session permission change tests完成。
174. logout tests完成。
175. search authorization tests完成。
176. URL secret tests完成。
177. decimal/time tests完成。
178. accessibility tests完成。
179. Playwright core navigation完成。
180. production context E2E完成。
181. 403 E2E完成。
182. UNKNOWN Order navigation E2E完成。
183. Release journey E2E完成。
184. architecture tests完成。
185. API contract tests完成。
186. code splitting完成。
187. safe frontend telemetry完成。
188. no secret console logs。
189. browser storage policy完成。
190. BTC/symbol not hardcoded。
191. 15m not hardcoded beyond default。
192. Binance not baked into nav naming。
193. AI Research not AI Trading。
194. execution mode labels完成。
195. multi-tab safety reliance on backend完成。
196. critical toast not sole state indication。
197. 13D frontend validation integration完成。
198. 13A operator acceptance integration完成。
199. 13C traceability updates完成。
200. 13E handoff UI availability integration完成。
201. required E2E UI scenarios完成。
202. frontend lint通过。
203. frontend typecheck通过。
204. frontend unit tests通过。
205. frontend build通过。
206. Playwright通过。

---

# 408. Final Constraint

QSP Operator Console 必须始终遵循：

```text
Authenticated Human
→ ActorContext / Permission Snapshot
→ Trusted Environment Context
→ Global Safety Context
→ Permission-Aware Navigation
→ Read-Only Page Load
→ Explicit User Command
→ Backend Authorization
→ Authoritative Result
→ UI Refresh / SSE Projection
```

信息架构必须始终保持：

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

生产敏感操作必须始终让操作者看到：

```text
Environment
Account
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
Readiness / freshness where relevant
Target Entity
Exact Action
```

绝不：

```text
hidden menu
→ assume secured
```

绝不：

```text
button visible
→ assume user authorized
```

绝不：

```text
UNKNOWN / STALE / INDETERMINATE
→ render healthy
```

绝不：

```text
Dashboard green
→ imply Live ready
```

绝不：

```text
Go-Live approved
→ imply Live enabled
```

绝不：

```text
current Champion
→ relabel old Position strategy
```

绝不：

```text
SSE disconnected
→ keep pretending realtime
```

绝不：

```text
mutation timeout
→ automatically send new command
```

绝不：

```text
route enter
→ perform business mutation
```

绝不：

```text
frontend
→ recalculate authoritative Risk/PnL/Readiness
```

绝不：

```text
Feature Flag
→ grant permission
```

绝不：

```text
Production
→ be identifiable only by color
```

必须始终成立：

```text
RouteCatalog
= typed frontend navigation authority

PermissionCode
= frontend capability projection from backend identity governance

QspAppShell
= stable operator workspace shell

GlobalContextBar
= persistent environment and safety context

QspStatusBadge
= globally consistent state semantics

EntityRouteRegistry
= stable cross-module deep-link resolver

SseClient
= versioned realtime projection transport

Backend API
= business/security authority

Frontend
= operator projection and command surface, never business authority
```

只有当 QSP 能明确回答：

```text
Operator现在到底处于DEV、ACCEPTANCE、STAGING还是PRODUCTION？
当前Live是ENABLED还是DISABLED？
Guard是否ARMED？
有没有ENTRY_BLOCK或EXECUTION_HALT？
SSE断开以后为什么页面不会继续假装“实时”？
UNKNOWN Order为什么绝不会显示成绿色？
一个VIEWER直接输入Go-Live URL会发生什么？
为什么隐藏按钮不是安全措施？
从Position如何稳定跳到原始StrategyVersion、Order、Fill和Audit？
浏览器刷新后为什么仍能恢复同一个业务实体页面？
Release Candidate如何一路导航到Validation、Acceptance、Traceability、Handoff、Deployment、Readiness和Go-Live？
为什么Research页面不会让AI产生任何Production authority？
```

QSP 才真正拥有一个适合量化交易平台操作者使用的统一 Console 骨架，而不是一组互相独立、状态语义不一致的后台页面。
