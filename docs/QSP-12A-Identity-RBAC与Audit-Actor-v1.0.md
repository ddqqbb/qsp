# QSP-12A Identity、RBAC 与 Audit Actor v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Identity / Authentication Boundary / RBAC / Actor Attribution / Security Audit  
> **Primary Areas**: `common.security`, `common.audit`, `infrastructure.security`  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-11A-AI-Research-Context与Research-Memory-v1.0.md`
> - `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`

---

# 1. Objective

QSP 已经拥有：

```text
Research
Strategy
Backtest
Shadow
Promotion
Live Controls
Production Acceptance
AI Orchestration
```

但如果平台不能严格回答：

```text
是谁执行了这个动作？
这个 Actor 是 Human、System、Automation 还是 AI？
他/它当时拥有哪些角色？
最终为什么允许或拒绝？
Human 发起后，后续自动任务是谁代表谁执行？
Promotion Approval 是否真的是 Human？
AI 是否可能因为角色配置错误而获得 Live 权限？
历史用户改名/角色变化后，旧审计还能否准确解释？
```

那么：

```text
Promotion Gate
Human Gate
Live Control
Risk Governance
AI Research Boundary
Audit
```

都缺少统一可信的身份基础。

12A 正式建立：

```text
External Authentication
→ AuthenticatedPrincipal
→ QSP PrincipalAccount
→ Role Assignment
→ Role Catalog
→ Permission Set
→ ActorContext
→ Authorization Decision
→ Application Command
→ AuditActorSnapshot
→ Domain / Governance Audit
```

对于自动化：

```text
Human Initiator
→ delegated Research/System action
→ Effective Actor
→ Delegation Context
→ exact scope
→ audit chain
```

核心原则：

> **认证回答“你是谁”，RBAC 回答“你能做什么”，ActorContext 回答“当前动作是谁在执行”，AuditActorSnapshot 回答“历史上当时究竟是谁、以什么权限和委托链执行了什么”。四者必须分离。**

---

# 2. Architectural Placement

现有顶层业务模块保持不变：

```text
market
account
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

12A V1 **不新增新的业务模块**。

正式放置：

```text
common.security
├── ActorRef
├── ActorContext
├── PermissionCode
├── RoleCode
├── AuthorizationPort
└── security-neutral contracts

common.audit
├── AuditActorRef
├── AuditContext
├── CorrelationRef
└── audit attribution contracts

infrastructure.security
├── Spring Security integration
├── OIDC adapter
├── DEV_STATIC adapter
├── PrincipalAccount repository
├── RoleAssignment repository
├── RBAC resolver
├── security audit persistence
└── request/task context propagation
```

---

# 3. Why Not Reuse `account`

QSP `account` 已表示：

```text
exchange account facts
exchange balances
exchange reconciliation
```

因此绝不能把：

```text
human login account
```

也放进 `account`。

正式术语：

```text
PrincipalAccount
```

专指 QSP 身份主体映射。

---

# 4. Core Separation

永久成立：

```text
Authentication
≠ Authorization

Authorization
≠ Audit

Role
≠ Permission

Actor
≠ PrincipalAccount

Initiator
≠ Effective Actor

Research Admin
≠ Live Admin

Strategy Governor
≠ Live Operator

AI Session
≠ Human

Automation
≠ Human

System Actor
≠ unrestricted superuser

Authenticated
≠ allowed

Frontend visibility
≠ authorization

Role assignment
≠ production activation

Permission
≠ business precondition

APPROVE_PROMOTION permission
≠ Promotion Gate ELIGIBLE

ENABLE_LIVE permission
≠ Live readiness PASS
```

---

# 5. Core Invariants

必须永久成立：

```text
authorization
must be fail-closed

unknown role
must grant nothing

unknown permission
must deny

frontend
must never be the sole authorization layer

production-sensitive operations
must be authorized in backend application layer

client-provided actor identity
must never be trusted

client-provided role/permission
must never be trusted

AI_SESSION
must never receive production-governance permission

AUTOMATION
must never receive production-governance permission

SYSTEM
must not implicitly mean unrestricted

all production-sensitive approvals
must bind a HUMAN actor

role changes
must not rewrite historical audit

user rename
must not rewrite historical audit

audit actor snapshots
must be immutable

delegation
must be explicit and scope-bounded

delegation
must not increase initiator/effective permission ceiling

background tasks
must retain initiator lineage when applicable

security context
must not contain credentials in domain events

authentication provider outage
must not corrupt Live trading state

PostgreSQL
= PrincipalAccount / role assignment / audit source of truth

Redis
must not be authorization source of truth
```

---

# 6. Scope

本规格定义：

```text
AuthenticationMode
AuthenticatedPrincipal
PrincipalAccount
PrincipalIdentity
ActorType
ActorRef
ActorContext
ActorContext propagation
Initiator / Effective Actor
DelegationContext
RoleCode
PermissionCode
RoleCatalog
RoleCatalogVersion
RoleAssignment
RBAC authorization
actor-type permission ceiling
human-only permissions
production-sensitive actions
query/command authorization
Spring Security integration
OIDC production authentication
DEV_STATIC development authentication
session security
CSRF
bootstrap administration
audit actor snapshot
security audit events
authorization denial audit
role-assignment audit
correlation / causation IDs
events and async propagation
background/system actors
AI Session actor mapping
Research automation actor mapping
Public API
frontend route/action guarding
persistence
observability
tests
acceptance criteria
```

---

# 7. Non-Goals

V1 不实现：

```text
multi-tenant organization model
per-strategy ACL
per-portfolio ACL
resource-level ABAC engine
custom user-defined roles
dynamic permission scripting
OPA
XACML
LDAP direct bind
local production password database
password reset flow
social login
SCIM
SAML
hardware security key management
full PAM
impersonation UI
break-glass superuser bypass
automatic role escalation
AI-managed roles
automation-managed roles
production authorization through API key alone
```

---

# 8. V1 Workspace Model

V1：

```text
single QSP workspace
```

因此权限 scope：

```text
workspace-global
```

不是：

```text
per Strategy
per Symbol
per Portfolio
```

---

# 9. Future Multi-Tenant

未来如增加：

```text
organization / workspace / resource ACL
```

必须独立规格。

不得在 12A V1 偷塞复杂 ABAC。

---

# 10. Authentication Modes

正式：

```text
OIDC
DEV_STATIC
```

---

# 11. OIDC

生产支持模式：

```text
OpenID Connect
```

通过：

```text
Spring Security OAuth2/OIDC
```

适配。

---

# 12. DEV_STATIC

仅允许：

```text
local development
automated test
```

---

# 13. DEV_STATIC Production Guard

当：

```text
environment = production
```

且：

```text
auth mode = DEV_STATIC
```

应用必须：

```text
fail startup
```

---

# 14. No Local Production Password Store V1

V1 不自行实现：

```text
username/password DB
password recovery
password policy
```

生产身份认证交给：

```text
external OIDC provider
```

---

# 15. Authentication Is Pluggable

定义：

```java
public interface PrincipalAuthenticationAdapter {
    AuthenticationMode mode();
    AuthenticatedPrincipal authenticate(...);
}
```

实际 HTTP flow 由 Spring Security adapter 驱动。

Domain/Application 不依赖：

```text
OidcUser
Jwt
Spring Authentication
```

---

# 16. AuthenticatedPrincipal

统一：

```text
AuthenticatedPrincipal
├── authenticationMode
├── issuer nullable
├── subject
├── displayName nullable
├── email nullable
├── authenticatedAt
├── authSessionId nullable
├── authenticationAssurance
└── externalClaimsHash nullable
```

---

# 17. Principal Key

OIDC：

```text
principalKey = issuer + subject
```

不得只用：

```text
email
displayName
```

作为稳定身份。

---

# 18. Email Is Not Stable Identity

Email：

```text
display/contact metadata
```

不是 authoritative key。

---

# 19. PrincipalAccount

本地身份映射：

```text
PrincipalAccount
├── principalAccountId
├── principalKey
├── authenticationMode
├── issuer nullable
├── subject
├── displayName nullable
├── email nullable
├── status
├── firstSeenAt
├── lastAuthenticatedAt
├── rowVersion
└── createdAt
```

---

# 20. Principal Status

```text
ACTIVE
SUSPENDED
DISABLED
```

---

# 21. SUSPENDED

拒绝：

```text
new privileged actions
```

---

# 22. DISABLED

拒绝：

```text
all authenticated application access
```

---

# 23. Historical Audit Survives Disable

禁用 Principal：

```text
does not delete
audit actor snapshots
role history
approval history
```

---

# 24. Principal Synchronization

OIDC login 时允许更新：

```text
displayName
email
lastAuthenticatedAt
```

但不修改：

```text
principalAccountId
principalKey
historical snapshots
```

---

# 25. Actor Type

统一：

```text
HUMAN
SYSTEM
AUTOMATION
AI_SESSION
SERVICE
ANONYMOUS
```

---

# 26. HUMAN

已认证的真实用户。

---

# 27. SYSTEM

QSP 内部确定性系统行为。

例如：

```text
recovery
scheduled reconciliation
after-commit orchestration
```

---

# 28. AUTOMATION

由一个已批准工作流执行的：

```text
Research Run
Evolution Campaign
scheduled research
```

---

# 29. AI_SESSION

单个：

```text
AIResearchSession
```

作为 advisory/research action actor。

---

# 30. SERVICE

未来外部受信任服务身份。

V1 可保留 enum，但不要求完整 machine-to-machine auth。

---

# 31. ANONYMOUS

仅用于：

```text
authentication failure
authorization attempt audit
public health endpoint
```

不能执行业务 command。

---

# 32. ActorRef

轻量引用：

```text
ActorRef
├── actorType
├── actorId
└── displayLabel nullable
```

---

# 33. Actor ID

按类型：

```text
HUMAN      → principalAccountId
AI_SESSION → aiResearchSessionId
AUTOMATION → researchRunId / automationRunId
SYSTEM     → stable system actor code
SERVICE    → service principal id
ANONYMOUS  → fixed anonymous code
```

---

# 34. ActorContext

当前执行上下文：

```text
ActorContext
├── effectiveActor
├── initiatorActor
├── delegationContext nullable
├── principalAccountId nullable
├── roleCodes
├── permissionCodes
├── roleCatalogVersion
├── roleCatalogHash
├── authenticationContext nullable
├── correlationId
├── requestId nullable
├── causationId nullable
└── contextHash
```

---

# 35. Effective Actor

实际执行当前 action 的 Actor。

例如：

```text
AI_SESSION
AUTOMATION
SYSTEM
HUMAN
```

---

# 36. Initiator Actor

最初发起当前因果链的 Actor。

例如：

```text
Human starts ResearchRun
→ Automation schedules AI session
→ AI proposes hypothesis
```

可以记录：

```text
initiator = HUMAN
effective = AI_SESSION
```

---

# 37. No Fake Human Attribution

自动化执行的动作不能只记：

```text
the human who started the workflow
```

否则会把 AI/System 行为伪装成人类行为。

---

# 38. Delegation Context

正式：

```text
DelegationContext
├── delegationType
├── delegatorActor
├── delegateActor
├── allowedPermissions
├── allowedTaskTypes nullable
├── subjectScope nullable
├── parentContextHash
├── issuedAt
└── delegationHash
```

---

# 39. Delegation Type

V1：

```text
RESEARCH_WORKFLOW
SYSTEM_JOB
AI_RESEARCH_SESSION
```

---

# 40. Delegation Is Internal

用户/API 不允许直接提交：

```text
DelegationContext
```

---

# 41. Delegation Cannot Escalate

正式：

```text
delegated permissions
⊆ delegator-authorized delegation scope
∩ delegate actor-type ceiling
∩ workflow permission profile
```

---

# 42. No General Impersonation

V1 不实现：

```text
act as user X
```

---

# 43. Actor Context Creation

HTTP HUMAN：

```text
Spring Security Authentication
→ PrincipalAccount
→ active RoleAssignments
→ RoleCatalog
→ ActorContext
```

后台任务：

```text
persisted originating ActorContext reference
→ bounded delegated ActorContext
```

---

# 44. Client Cannot Set Actor

禁止信任：

```text
X-User-Id
X-Role
X-Permission
X-Actor-Type
```

来自普通客户端。

---

# 45. Correlation Header

可接受：

```text
request correlation id
```

但必须：

```text
validate format/length
```

且不影响授权。

---

# 46. Authentication Context

建议：

```text
AuthenticationContext
├── mode
├── authenticatedAt
├── authSessionId nullable
├── assuranceLevel
└── authContextHash
```

---

# 47. Assurance Level

V1：

```text
DEVELOPMENT
STANDARD
ELEVATED
```

---

# 48. Elevated Authentication

12A 只保留契约。

是否要求 MFA/reauth：

```text
future security hardening
```

不得假装 V1 已实现 MFA。

---

# 49. Role Code

V1 built-in：

```text
VIEWER
AUDITOR
RESEARCHER
RESEARCH_ADMIN
STRATEGY_GOVERNOR
TRADING_OPERATOR
LIVE_ADMIN
SYSTEM_ADMIN
```

---

# 50. No Role Inheritance By Name

例如：

```text
SYSTEM_ADMIN
```

不因为名称而自动包含所有业务权限。

权限必须来自：

```text
RoleCatalog
```

显式映射。

---

# 51. Research Admin Is Not Live Admin

必须有架构/测试保证：

```text
RESEARCH_ADMIN
```

不包含：

```text
APPROVE_PROMOTION
ENABLE_LIVE
ACTIVATE_RISK_POLICY
ARM_PRODUCTION_SIDE_EFFECT_GUARD
```

---

# 52. Permission Code

Permission 是 authorization 的最小稳定语义单元。

命名：

```text
<AREA>_<ACTION>
```

---

# 53. Read Permissions

至少：

```text
MARKET_READ
PORTFOLIO_READ
STRATEGY_READ
TRADING_READ
RESEARCH_READ
SYSTEM_STATUS_READ
AUDIT_READ
```

---

# 54. Research Permissions

至少：

```text
RESEARCH_CREATE
RESEARCH_START
RESEARCH_PAUSE
RESEARCH_CANCEL
RESEARCH_REVIEW
RESEARCH_MEMORY_PUBLISH
AI_RESEARCH_START
EXPERIMENT_CREATE
EXPERIMENT_START
BACKTEST_START
WALK_FORWARD_START
SHADOW_START
COUNTERFACTUAL_START
MUTATION_PROPOSE
MUTATION_APPLY
STRATEGY_DRAFT_CREATE
CANDIDATE_FREEZE
```

---

# 55. Strategy Governance Permissions

至少：

```text
PROMOTION_EVIDENCE_BUILD
PROMOTION_REQUEST_CREATE
PROMOTION_APPROVE
PROMOTION_EXECUTE
```

---

# 56. Live Permissions

至少：

```text
LIVE_STATUS_READ
LIVE_DISABLE
LIVE_ENABLE
PRODUCTION_GUARD_ARM
PRODUCTION_GUARD_DISARM
PRODUCTION_ACCEPTANCE_SIGN
RISK_POLICY_ACTIVATE
KILL_SWITCH_CLEAR
```

---

# 57. Operational Trading Permissions

至少：

```text
TRADING_RECONCILIATION_TRIGGER
ORDER_RECONCILIATION_TRIGGER
```

V1 不要求提供：

```text
manual arbitrary order placement
```

---

# 58. System Administration Permissions

至少：

```text
IDENTITY_READ
ROLE_ASSIGN
ROLE_REVOKE
SECURITY_AUDIT_READ
SYSTEM_CONFIG_READ
```

---

# 59. No `SUPERUSER_ALL`

V1 不定义：

```text
*
ALL_PERMISSIONS
ROOT
```

---

# 60. Why No Wildcard

避免未来新增敏感 Permission 时：

```text
old admin role silently gains it
```

---

# 61. Role Catalog

正式：

```text
RoleCatalog
├── catalogVersion
├── roles
├── permissionMappings
├── humanOnlyPermissions
├── actorTypeCeilings
└── catalogHash
```

---

# 62. Role Catalog Is Code-Defined V1

V1：

```text
roles and role→permission mapping
```

由代码/配置版本管理。

用户不能通过 UI 创建任意 Role。

---

# 63. Role Catalog Version

每次语义修改：

```text
new catalog version
```

---

# 64. Catalog Hash

覆盖：

```text
role codes
permission codes
role mappings
human-only permissions
actor-type ceilings
```

---

# 65. Historical Authorization Reconstruction

AuditActorSnapshot 保存：

```text
roleCatalogVersion
roleCatalogHash
```

---

# 66. Permission Catalog Additive Safety

新增 Permission：

```text
no existing role receives it implicitly
```

必须显式更新 RoleCatalog。

---

# 67. Role Assignment

正式：

```text
RoleAssignment
├── roleAssignmentId
├── principalAccountId
├── roleCode
├── status
├── grantedByActorSnapshotId
├── grantedAt
├── revokedByActorSnapshotId nullable
├── revokedAt nullable
├── reason nullable
├── rowVersion
└── assignmentHash
```

---

# 68. Assignment Status

```text
ACTIVE
REVOKED
```

---

# 69. Role Grant Authorization

必须拥有：

```text
ROLE_ASSIGN
```

---

# 70. Role Revoke Authorization

必须拥有：

```text
ROLE_REVOKE
```

---

# 71. No Self-Elevation Without Permission

Human 不能因为操作自己的 Principal：

```text
self grant
```

除非本来就有 `ROLE_ASSIGN`。

---

# 72. Production Role Assignment Audit

授予：

```text
STRATEGY_GOVERNOR
LIVE_ADMIN
SYSTEM_ADMIN
```

必须记录高敏感审计事件。

---

# 73. Initial Bootstrap

V1 必须有可重复、可撤销的 bootstrap 方案。

推荐生产：

```text
configured OIDC issuer+subject
→ one-time SYSTEM bootstrap
→ assign SYSTEM_ADMIN
→ record bootstrap audit
```

---

# 74. Bootstrap Guard

仅在：

```text
no active SYSTEM_ADMIN exists
```

且显式：

```text
qsp.security.bootstrap.enabled=true
```

时执行。

---

# 75. Bootstrap Is One-Time

成功后：

```text
must not rerun every startup
```

---

# 76. Bootstrap Secret

不能依赖：

```text
hard-coded password
```

---

# 77. Bootstrap Audit

必须保存：

```text
configured external principal key
role granted
startup revision
timestamp
SYSTEM actor
```

---

# 78. Authorization Service

统一：

```java
public interface AuthorizationPort {
    AuthorizationDecision authorize(
        ActorContext actorContext,
        PermissionCode permission,
        AuthorizationSubject subject
    );
}
```

---

# 79. Authorization Decision

```text
AuthorizationDecision
├── decision
├── permission
├── actorType
├── reasonCode
├── roleCatalogHash
├── subjectRef nullable
└── decisionHash
```

---

# 80. Decision

```text
ALLOW
DENY
```

---

# 81. Fail Closed

以下一律：

```text
DENY
```

```text
unknown permission
missing ActorContext
invalid Principal status
role catalog unavailable
permission resolver failure
actor-type ceiling violation
```

---

# 82. Permission Does Not Replace Business Validation

例如拥有：

```text
PROMOTION_APPROVE
```

仍需要：

```text
PromotionRequest AWAITING_APPROVAL
Gate Evaluation ELIGIBLE
exact evidence hash
exact request hash
```

---

# 83. Backend Authorization Layers

正式至少两层：

```text
HTTP/API boundary
+
application command/use-case boundary
```

---

# 84. Why Two Layers

防止未来：

```text
internal event
scheduled task
non-HTTP caller
```

绕过 HTTP Security。

---

# 85. Annotation

可实现：

```java
@RequiresQspPermission(PermissionCode.X)
```

但最终必须：

```text
application service authorization
```

可测试。

---

# 86. Query Authorization

Sensitive Query 也必须授权。

例如：

```text
audit
positions
orders
identity
```

---

# 87. Frontend Is UX Only

Vue route/button guard：

```text
hide/disable
```

只是 UX。

Backend 必须独立 DENY。

---

# 88. Actor-Type Permission Ceiling

正式定义 actor type 最大权限上限。

---

# 89. HUMAN Ceiling

可以根据角色拥有：

```text
research
governance
live
admin
```

权限。

---

# 90. AI_SESSION Ceiling

最多：

```text
RESEARCH_READ
RESEARCH_CREATE
MUTATION_PROPOSE
STRATEGY_DRAFT_CREATE
```

具体还受 11E PermissionProfile。

永远禁止：

```text
PROMOTION_APPROVE
PROMOTION_EXECUTE
LIVE_ENABLE
LIVE_DISABLE
PRODUCTION_GUARD_ARM
PRODUCTION_GUARD_DISARM
PRODUCTION_ACCEPTANCE_SIGN
RISK_POLICY_ACTIVATE
KILL_SWITCH_CLEAR
ROLE_ASSIGN
ROLE_REVOKE
```

---

# 91. AUTOMATION Ceiling

可允许：

```text
research execution
backtest
experiment
walk-forward
shadow
mutation
candidate validation
promotion evidence build
```

永远禁止：

```text
PROMOTION_APPROVE
PROMOTION_EXECUTE
LIVE_ENABLE
PRODUCTION_GUARD_ARM
PRODUCTION_ACCEPTANCE_SIGN
RISK_POLICY_ACTIVATE
KILL_SWITCH_CLEAR
ROLE_ASSIGN
ROLE_REVOKE
```

---

# 92. SYSTEM Ceiling

只允许：

```text
explicit registered system tasks
```

不能：

```text
all permissions
```

---

# 93. SERVICE Ceiling

V1 默认：

```text
read-only / explicitly scoped integrations
```

生产治理权限：

```text
DENY
```

---

# 94. ANONYMOUS Ceiling

仅：

```text
public health/readiness endpoint if configured
```

其余 DENY。

---

# 95. Human-Only Permissions

正式至少：

```text
PROMOTION_APPROVE
PROMOTION_EXECUTE
LIVE_ENABLE
PRODUCTION_GUARD_ARM
PRODUCTION_ACCEPTANCE_SIGN
RISK_POLICY_ACTIVATE
KILL_SWITCH_CLEAR
ROLE_ASSIGN
ROLE_REVOKE
```

---

# 96. Risk-Reducing Permission

`LIVE_DISABLE` 可授予：

```text
TRADING_OPERATOR
LIVE_ADMIN
```

仍要求 HUMAN。

---

# 97. Why Disable Is Broader

紧急降低风险应比：

```text
enable
```

更容易授权。

---

# 98. AI Cannot Disable Live V1

即使是风险降低动作：

```text
AI_SESSION
AUTOMATION
```

V1 仍禁止操作 production controls。

---

# 99. Human-Only Check Is Independent

即使 role mapping 错误把：

```text
LIVE_ENABLE
```

给 `RESEARCH_ADMIN`，

如果 effective actor：

```text
AI_SESSION
```

仍：

```text
DENY
```

---

# 100. Production-Sensitive Action

统一分类：

```text
ProductionSensitiveAction
```

至少：

```text
PROMOTION_APPROVAL
PROMOTION_EXECUTION
LIVE_ENABLE
LIVE_DISABLE
PRODUCTION_GUARD_ARM
PRODUCTION_GUARD_DISARM
PRODUCTION_ACCEPTANCE_SIGN
RISK_POLICY_ACTIVATE
KILL_SWITCH_CLEAR
ROLE_GRANT
ROLE_REVOKE
```

---

# 101. Sensitive Action Audit

所有上述动作无论：

```text
ALLOW
DENY
SUCCESS
FAIL
```

都要审计。

---

# 102. Authorization Subject

统一：

```text
AuthorizationSubject
├── subjectType
├── subjectId nullable
├── subjectHash nullable
└── attributes
```

---

# 103. Subject Type

例如：

```text
STRATEGY_VERSION
PROMOTION_REQUEST
LIVE_CONTROL
RISK_POLICY
RESEARCH_RUN
ROLE_ASSIGNMENT
SYSTEM
```

---

# 104. No Business Decision In RBAC

AuthorizationSubject 不用于：

```text
evaluate profitability
validate market readiness
calculate risk
```

---

# 105. Audit Actor Snapshot

正式：

```text
AuditActorSnapshot
├── auditActorSnapshotId
├── effectiveActorType
├── effectiveActorId
├── effectiveDisplayLabel nullable
├── initiatorActorType nullable
├── initiatorActorId nullable
├── initiatorDisplayLabel nullable
├── principalAccountId nullable
├── principalKeyHash nullable
├── roleCodes
├── permissionSetHash
├── roleCatalogVersion
├── roleCatalogHash
├── authenticationMode nullable
├── authenticationAssurance nullable
├── delegationHash nullable
├── correlationId
├── requestId nullable
├── causationId nullable
├── capturedAt
└── snapshotHash
```

---

# 106. Why Snapshot Roles

历史上：

```text
Alice approved Promotion
```

即使之后 Alice 的角色被撤销，

审计仍必须知道：

```text
at that moment
which role catalog and permission set applied
```

---

# 107. Audit Actor Snapshot Immutable

永不更新。

---

# 108. Display Name Snapshot

保存当时 display label 是为了可读性。

身份 authoritative 仍是：

```text
principalAccountId / actorId
```

---

# 109. Principal Key Privacy

审计可存：

```text
principalKeyHash
```

而不是无必要复制完整外部 claims。

---

# 110. No Credential In Snapshot

绝不保存：

```text
access token
refresh token
ID token
password
API key
cookie
```

---

# 111. Permission Set Hash

canonical hash：

```text
sorted effective permission codes
```

---

# 112. Snapshot Hash

覆盖：

```text
actor identity
initiator identity
role codes
permission set hash
role catalog hash
auth mode/assurance
delegation hash
correlation/causation refs
```

可排除：

```text
snapshot UUID
capturedAt
```

---

# 113. Audit Context

业务模块使用：

```text
AuditContext
├── actorSnapshotId
├── actorSnapshotHash
├── correlationId
├── causationId nullable
└── requestId nullable
```

---

# 114. Module Audit Integration

现有：

```text
PromotionRecord
AIResearchAudit
EvolutionAudit
Order audit
Live control audit
```

不被一个 giant audit table 替代。

它们统一增加/引用：

```text
AuditContext
```

---

# 115. Global Security Audit

12A 另维护：

```text
SecurityAuditEvent
```

用于：

```text
authentication
authorization
role assignment
identity lifecycle
security boundary
```

---

# 116. Security Audit Event

```text
SecurityAuditEvent
├── securityAuditEventId
├── eventType
├── actorSnapshotId nullable
├── targetRef nullable
├── permissionCode nullable
├── decision nullable
├── reasonCode nullable
├── correlationId
├── occurredAt
├── details
└── eventHash
```

---

# 117. Security Event Types

至少：

```text
AUTHENTICATION_SUCCESS
AUTHENTICATION_FAILURE
PRINCIPAL_CREATED
PRINCIPAL_SUSPENDED
PRINCIPAL_DISABLED
ROLE_GRANTED
ROLE_REVOKED
AUTHORIZATION_DENIED
SENSITIVE_ACTION_AUTHORIZED
SENSITIVE_ACTION_COMPLETED
SENSITIVE_ACTION_FAILED
BOOTSTRAP_ADMIN_GRANTED
ACTOR_CONTEXT_INVALID
DELEGATION_DENIED
```

---

# 118. Do Not Audit Every Read By Default

为控制体量：

```text
normal low-risk successful reads
```

不必逐条 SecurityAuditEvent。

---

# 119. Must Audit Denials

所有：

```text
authorization DENY
```

至少结构化记录/计数。

可对高频恶意流量做：

```text
bounded aggregation/rate handling
```

但不能静默消失。

---

# 120. Authentication Failure Privacy

日志/审计：

```text
do not expose token contents
```

---

# 121. Session Strategy

Web V1 推荐：

```text
Spring Security server-side authenticated session
```

---

# 122. Session Cookie

生产：

```text
HttpOnly = true
Secure = true
SameSite = Lax or stricter
```

具体部署按反向代理验证。

---

# 123. CSRF

使用 Cookie Session 时：

```text
state-changing HTTP endpoints
must have CSRF protection
```

---

# 124. API Bearer Support

OIDC Resource Server/Bearer 模式未来可扩展。

V1 不要求同时支持所有模式。

---

# 125. CORS

生产：

```text
explicit origin allowlist
```

不允许：

```text
*
```

配合 credential。

---

# 126. Session Timeout

配置：

```text
qsp.security.session.max-idle
```

---

# 127. Session Revocation

Principal：

```text
SUSPENDED / DISABLED
```

后新请求必须重新检查 Principal 状态。

---

# 128. Role Change Visibility

V1 推荐每个 privileged request：

```text
resolve active RoleAssignments
```

或使用短 TTL cache + version invalidation。

---

# 129. Redis Role Cache

若使用：

```text
rebuildable
```

不能成为最终 source of truth。

---

# 130. Stale Privilege Cache Safety

对 production-sensitive action：

```text
must confirm current authoritative role assignment
```

不得仅依赖 stale Redis。

---

# 131. Actor Context Thread Propagation

同步 HTTP：

```text
request scoped
```

---

# 132. Async Propagation

不能依赖：

```text
ThreadLocal magically survives executor
```

必须显式：

```text
ActorContextSnapshot
```

传递。

---

# 133. Event Propagation

Domain/Application Event 只传：

```text
actorSnapshotId / AuditContext
```

不传：

```text
Spring Security Authentication
token
```

---

# 134. Scheduled Job Actor

每个 scheduled job 有：

```text
stable SYSTEM actor code
```

例如：

```text
SYSTEM_MARKET_RECOVERY
SYSTEM_ORDER_RECONCILIATION
SYSTEM_RESEARCH_RECOVERY
```

---

# 135. No Generic `SYSTEM`

高价值审计最好区分：

```text
system actor code
```

---

# 136. System Permission Registry

SYSTEM actor 也需要：

```text
registered allowed permissions
```

---

# 137. Example

`SYSTEM_ORDER_RECONCILIATION` 可：

```text
ORDER_RECONCILIATION_TRIGGER
```

不能：

```text
LIVE_ENABLE
PROMOTION_APPROVE
```

---

# 138. Automation Actor

Research Run：

```text
effectiveActor = AUTOMATION(researchRunId)
initiatorActor = HUMAN(startedBy)
```

---

# 139. AI Session Actor

AI tool/proposal：

```text
effectiveActor = AI_SESSION(aiResearchSessionId)
initiatorActor = original HUMAN or AUTOMATION initiator
```

---

# 140. AI Actor Role

AI_SESSION 不通过普通 RoleAssignment 获权。

它的权限来自：

```text
actor-type ceiling
∩ ResearchPermissionProfile
∩ DelegationContext
```

---

# 141. Why

防止把 AI 当作：

```text
ordinary user
```

误授 Live Admin。

---

# 142. Automation Actor Role

同理。

---

# 143. Human Role Assignment Only Applies To Human

不能把：

```text
LIVE_ADMIN
```

RoleAssignment 绑定到 AI session ID。

Schema/Application 必须阻止。

---

# 144. Service Actor

如果未来启用：

```text
ServicePrincipal
```

必须独立 credential/auth spec。

12A V1 不把 HUMAN session token复用给 service。

---

# 145. Permission Evaluation Order

推荐正式顺序：

```text
1. ActorContext valid?
2. Principal/Actor active?
3. Permission known?
4. Actor-type ceiling allows?
5. Effective permission set contains permission?
6. Delegation scope allows?
7. Human-only rule satisfied?
8. Subject scope allowed?
9. ALLOW
```

任何失败：

```text
DENY
```

---

# 146. Role Catalog Failure

加载失败：

```text
deny privileged action
```

---

# 147. Auth Provider Outage

已经运行的：

```text
Live execution/reconciliation
```

不得因为 OIDC provider不可达而停摆。

---

# 148. Human UI Access During IdP Outage

新登录可能失败。

这是：

```text
identity availability incident
```

不是自动改变交易状态。

---

# 149. Emergency Live Disable

如果系统提供本地已认证 session且仍有效：

具 `LIVE_DISABLE` Human 可执行。

12A 不设计离线 break-glass。

---

# 150. Break-Glass Deferred

未来单独设计：

```text
offline emergency governance
```

不能用：

```text
hard-coded admin password
```

偷实现。

---

# 151. Promotion Integration

`PROMOTION_REQUEST_CREATE`：

允许发起 request。

---

# 152. Promotion Approval

必须：

```text
ActorType = HUMAN
permission = PROMOTION_APPROVE
request/evidence/gate hashes exact
```

---

# 153. Promotion Execution

必须：

```text
ActorType = HUMAN
permission = PROMOTION_EXECUTE
```

或 10A 如定义批准后内部 SYSTEM 执行，则：

```text
Human approval actor
must remain authoritative governance actor
SYSTEM execution actor
must preserve initiator/approval chain
```

---

# 154. No AI Promotion

即使：

```text
AIResearchArtifact says PASS
```

AI actor ceiling永久阻止。

---

# 155. Separation Of Duties Policy

定义轻量：

```text
GovernanceSeparationPolicy
```

---

# 156. V1 Default

为兼容单操作者部署：

```text
promotionRequesterMayApprove = true
```

但：

```text
request actor
approval actor
```

都必须完整审计。

---

# 157. Future Strict Mode

可配置：

```text
promotionRequesterMayApprove = false
```

---

# 158. No Fake Two-Person Control

如果只有一个 Principal：

系统不得假装满足：

```text
two-person approval
```

---

# 159. Live Enable Integration

必须同时满足：

```text
HUMAN
LIVE_ENABLE permission
Live readiness/business rules
Production acceptance
Production side-effect guard requirements
```

---

# 160. Permission Alone Never Enables Live

---

# 161. Live Disable Integration

必须：

```text
HUMAN
LIVE_DISABLE
```

其余业务层按正式 Live control spec。

---

# 162. Risk Policy Activation

必须：

```text
HUMAN
RISK_POLICY_ACTIVATE
```

---

# 163. Kill Switch Clear

必须：

```text
HUMAN
KILL_SWITCH_CLEAR
```

---

# 164. Production Acceptance Signoff

必须：

```text
HUMAN
PRODUCTION_ACCEPTANCE_SIGN
```

---

# 165. Production Guard Arm

必须：

```text
HUMAN
PRODUCTION_GUARD_ARM
```

---

# 166. Research Integration

`RESEARCH_ADMIN` 可拥有：

```text
RESEARCH_CREATE
RESEARCH_START
RESEARCH_PAUSE
RESEARCH_CANCEL
RESEARCH_REVIEW
AI_RESEARCH_START
MUTATION_APPLY
CANDIDATE_FREEZE
```

具体 mapping 由 RoleCatalog。

---

# 167. Research Cannot Grant Itself More Privilege

11E PermissionProfile：

```text
must be subset of actor-authorized research permissions
```

---

# 168. Human Starts Autonomous Research

Human 需要：

```text
RESEARCH_START
```

---

# 169. Automation Delegation

运行中权限：

```text
frozen ResearchPermissionProfile
∩ DelegationContext
∩ AUTOMATION ceiling
```

---

# 170. Role Revoked Mid Research Run

已冻结 Research Run 不应自动获得更多权限。

对于收紧：

```text
high-risk future tasks
```

在 dispatch 前重新执行：

```text
delegation validity / safety overlay
```

---

# 171. Principal Disabled Mid Run

Research automation：

```text
pause new delegated actions
```

推荐。

已完成 evidence保留。

---

# 172. System Recovery Not Blocked By Human Disable

纯 SYSTEM recovery：

```text
does not require original Human login to remain active
```

但不能扩大业务权限。

---

# 173. Audit Correlation

每个入口生成/继承：

```text
correlationId
```

---

# 174. Causation ID

异步 action：

```text
causationId = triggering event/command id
```

---

# 175. Request ID

HTTP：

```text
requestId
```

用于 trace。

---

# 176. IDs Are Operational

默认不进入：

```text
research semantic hash
```

除非 spec明确。

---

# 177. Security Audit Retention

安全审计：

```text
append-only
long-lived
```

V1 不 hard delete。

---

# 178. PII Minimization

只保存：

```text
identity/audit必需信息
```

避免复制全部 OIDC claims。

---

# 179. Token Storage

服务器不长期持久化：

```text
access token
refresh token
ID token
```

除非未来连接外部 API明确需要。

---

# 180. Frontend User Context API

建议：

```text
GET /api/security/me
```

返回：

```text
principalAccountId
displayName
roles
permissions
authMode
```

不返回：

```text
tokens
external claims
```

---

# 181. Frontend Permission Store

Pinia：

```text
securityStore
```

只用于：

```text
UX visibility
route guards
button state
```

---

# 182. Route Guard

例如：

```text
Audit page → AUDIT_READ
Identity Admin → IDENTITY_READ
Research action → relevant research permission
```

---

# 183. Backend Still Authoritative

用户手工调用隐藏 API：

```text
backend DENY
```

---

# 184. Forbidden UI

AI Research 页面不显示：

```text
Enable Live
Approve Promotion
Activate Risk
```

仅凭研究角色。

---

# 185. Identity Admin UI

V1 页面：

```text
Security / Principals
Security / Role Assignments
Security / Audit
```

---

# 186. Principal List

展示：

```text
displayName
principal key summary
status
roles
last authenticated
```

---

# 187. Role Assignment UI

显示：

```text
role
permissions summary
grantedBy
grantedAt
reason
```

---

# 188. High-Risk Role Warning

授予：

```text
STRATEGY_GOVERNOR
LIVE_ADMIN
SYSTEM_ADMIN
```

UI 明确提示能力。

---

# 189. No Permission Checkbox Editor V1

用户不能任意勾：

```text
individual permissions
```

只授予 built-in Role。

---

# 190. Audit UI

可过滤：

```text
actor
event type
decision
permission
date range
correlationId
target
```

---

# 191. Audit Actor Detail

展示：

```text
effective actor
initiator
roles at time
catalog version
delegation
correlation/causation
```

---

# 192. Current Roles vs Historical Roles

UI 必须区分：

```text
Current Roles
Roles At Action Time
```

---

# 193. Authentication Endpoints

由 Spring Security/OIDC flow 提供。

应用 API 至少：

```text
GET /api/security/me
POST /api/security/logout
```

---

# 194. Identity Commands

建议：

```text
SuspendPrincipalCommand
ActivatePrincipalCommand
DisablePrincipalCommand
GrantRoleCommand
RevokeRoleCommand
```

---

# 195. Identity Queries

建议：

```text
GetCurrentPrincipalQuery
GetPrincipalQuery
ListPrincipalsQuery
ListRoleAssignmentsQuery
GetRoleCatalogQuery
SearchSecurityAuditQuery
```

---

# 196. Suspension Permission

建议：

```text
ROLE_ASSIGN / SYSTEM_ADMIN policy
```

可独立定义：

```text
IDENTITY_MANAGE
```

如实现更清晰。

---

# 197. Role Catalog Query

普通用户可读取：

```text
own effective roles/permissions
```

完整 catalog：

```text
IDENTITY_READ
```

---

# 198. Security Reason Codes

至少：

```text
AUTHENTICATION_REQUIRED
AUTHENTICATION_INVALID
PRINCIPAL_DISABLED
PRINCIPAL_SUSPENDED
UNKNOWN_PERMISSION
PERMISSION_DENIED
ACTOR_TYPE_FORBIDDEN
HUMAN_ACTOR_REQUIRED
ROLE_CATALOG_UNAVAILABLE
ROLE_ASSIGNMENT_INACTIVE
DELEGATION_REQUIRED
DELEGATION_SCOPE_VIOLATION
DELEGATION_PERMISSION_ESCALATION
SUBJECT_SCOPE_FORBIDDEN
BOOTSTRAP_NOT_ALLOWED
BOOTSTRAP_ALREADY_COMPLETED
CSRF_INVALID
SESSION_EXPIRED
ACTOR_CONTEXT_INVALID
```

---

# 199. HTTP Mapping

推荐：

```text
401 → unauthenticated/invalid session
403 → authenticated but denied
409 → stale governance subject / role assignment conflict
```

业务 reason code放：

```text
structured error body
```

---

# 200. No Permission Leakage

403 响应不要暴露：

```text
all internal roles
all security policy internals
```

---

# 201. Persistence Tables

建议：

```text
principal_account
role_assignment
audit_actor_snapshot
security_audit_event
security_bootstrap_state
```

---

# 202. Role Catalog Persistence

V1 不需要 role/permission 主表。

Catalog：

```text
code-defined/versioned
```

可保存当前：

```text
catalogVersion/catalogHash
```

到 audit/security metadata。

---

# 203. Principal Unique Constraint

OIDC：

```text
unique(authentication_mode, issuer, subject)
```

---

# 204. DEV_STATIC Principal

使用稳定：

```text
dev subject
```

---

# 205. Active Role Constraint

建议：

```text
one ACTIVE assignment
per principalAccountId + roleCode
```

---

# 206. Re-Grant

撤销后再 grant：

```text
new RoleAssignment row
```

历史保留。

---

# 207. Audit Snapshot Dedup

可以按：

```text
snapshotHash
```

复用 immutable snapshot，

但不强制。

---

# 208. Security Audit Append-Only

普通 application API：

```text
no UPDATE
no DELETE
```

---

# 209. Database Protection

jOOQ repository仅提供：

```text
insert/query
```

对 audit event/snapshot。

---

# 210. Audit Transaction

敏感 command：

```text
authorization
→ actor snapshot
→ business mutation
→ domain audit
```

应保证足够原子一致性。

---

# 211. No Network In Security DB Transaction

OIDC token验证完成后再进入业务 transaction。

---

# 212. Role Assignment Transaction

```text
capture actor snapshot
insert role assignment
insert security audit
commit
```

---

# 213. After-Commit Events

可发布：

```text
RoleGrantedEvent
RoleRevokedEvent
PrincipalStatusChangedEvent
```

---

# 214. Cache Invalidation

Role change event：

```text
invalidate permission cache
```

---

# 215. Cache Loss Safe

无 cache：

```text
fallback PostgreSQL
```

---

# 216. Observability Metrics

建议：

```text
qsp_security_authentication_total{mode,result}
qsp_security_authorization_total{permission_group,result}
qsp_security_authorization_denied_total{reason}
qsp_security_role_changes_total{action,role}
qsp_security_principals_total{status}
qsp_security_actor_type_actions_total{actor_type}
qsp_security_delegation_denied_total{reason}
qsp_security_sensitive_actions_total{action,result}
```

---

# 217. No High-Cardinality Tags

禁止：

```text
principalAccountId
actorId
email
subject
correlationId
requestId
strategyVersionId
```

---

# 218. Alerts

至少：

```text
OIDC authentication failure spike
production DEV_STATIC startup attempt
repeated authorization denied on sensitive actions
AI/Automation production-permission attempt
role grant to high-risk role
SYSTEM_ADMIN role revoked with no remaining admin
role catalog load/hash failure
bootstrap repeated attempt
audit persistence failure
```

---

# 219. Audit Persistence Failure

对普通 read：

可 fail request 或降级由 policy决定。

对生产敏感 mutation：

```text
fail closed
```

如果无法记录 required audit。

---

# 220. Structured Logs

字段：

```text
actorType
principalAccountId
roleCatalogVersion
permission
authorizationDecision
reasonCode
targetType
correlationId
requestId
causationId
```

---

# 221. No Sensitive Identity Logs

默认不打：

```text
full email
OIDC claims
tokens
cookie
```

---

# 222. Configuration

建议：

```text
qsp.security.enabled=true
qsp.security.auth-mode=DEV_STATIC
qsp.security.oidc.issuer-uri=
qsp.security.session.max-idle=
qsp.security.cors.allowed-origins=
qsp.security.bootstrap.enabled=false
qsp.security.bootstrap.issuer=
qsp.security.bootstrap.subject=
qsp.security.authorization.fail-closed=true
```

---

# 223. Production Validation

production profile：

```text
security.enabled = true
auth-mode = OIDC
fail-closed = true
DEV_STATIC = forbidden
```

---

# 224. No “Disable Security” Production Mode

production：

```text
qsp.security.enabled=false
```

必须：

```text
fail startup
```

---

# 225. Development Mode

DEV_STATIC：

可从 environment 提供：

```text
stable dev principal
dev role set
```

不得 commit secret。

---

# 226. Test Mode

可使用：

```text
test authentication fixture
```

但必须走同一个：

```text
ActorContext / AuthorizationPort
```

---

# 227. Security Test Strategy

必须覆盖：

```text
authentication modes
principal mapping
role assignment
permission resolution
actor-type ceiling
human-only rules
delegation
context propagation
audit snapshot
historical role snapshot
production-sensitive actions
OIDC/DEV guards
CSRF
frontend/backend separation
concurrency
cache invalidation
restart
module architecture
PostgreSQL Testcontainers
```

---

# 228. Test — OIDC Principal Stable Key

同 issuer+subject：

```text
same PrincipalAccount
```

---

# 229. Test — Email Change

不创建新 Principal。

---

# 230. Test — Same Subject Different Issuer

不同 Principal。

---

# 231. Test — Suspended Principal

privileged command denied。

---

# 232. Test — Disabled Principal

application access denied。

---

# 233. Test — Historical Audit After Disable

仍可查询。

---

# 234. Test — DEV_STATIC Dev

允许。

---

# 235. Test — DEV_STATIC Production

startup fail。

---

# 236. Test — Security Disabled Production

startup fail。

---

# 237. Test — Unknown Permission

DENY。

---

# 238. Test — Missing Actor Context

DENY。

---

# 239. Test — Unknown Role

grants nothing。

---

# 240. Test — Viewer Read

仅映射的 read 权限。

---

# 241. Test — Researcher No Live

DENY Live permission。

---

# 242. Test — Research Admin No Promotion Approval

DENY。

---

# 243. Test — Strategy Governor No Live Enable Unless Explicit Role

DENY。

---

# 244. Test — Live Admin Explicit Permission

按 catalog。

---

# 245. Test — No Wildcard Superuser

catalog无 `*`。

---

# 246. Test — New Permission Not Implicitly Granted

通过。

---

# 247. Test — Role Catalog Hash

deterministic。

---

# 248. Test — Catalog Metadata Independence

排序/metadata不影响semantic hash。

---

# 249. Test — Role Grant Requires Permission

无 `ROLE_ASSIGN`：

```text
DENY
```

---

# 250. Test — Role Revoke Requires Permission

通过。

---

# 251. Test — Regrant Creates New Row

历史保留。

---

# 252. Test — Production Role Audit

高风险 role grant有security event。

---

# 253. Test — Bootstrap First Admin

无admin + explicit config：

```text
one grant
```

---

# 254. Test — Bootstrap Does Not Repeat

restart不重复。

---

# 255. Test — Bootstrap Existing Admin

拒绝。

---

# 256. Test — Bootstrap Disabled

无动作。

---

# 257. Test — Bootstrap Audit

完整。

---

# 258. Test — Human Actor Ceiling

可按role获得human-only permission。

---

# 259. Test — AI Session Production Permission

即使伪造role mapping：

```text
DENY
```

---

# 260. Test — Automation Production Permission

DENY。

---

# 261. Test — Service Production Permission

DENY V1。

---

# 262. Test — Anonymous Business Command

DENY。

---

# 263. Test — System Actor Explicit Capability

registered system job only。

---

# 264. Test — System Is Not Superuser

unregistered permission DENY。

---

# 265. Test — Human-Only Promotion Approval

AI/AUTOMATION denied。

---

# 266. Test — Human-Only Live Enable

AI/AUTOMATION denied。

---

# 267. Test — Human-Only Risk Activation

AI/AUTOMATION denied。

---

# 268. Test — Human-Only Guard Arm

AI/AUTOMATION denied。

---

# 269. Test — Human-Only Kill Switch Clear

AI/AUTOMATION denied。

---

# 270. Test — Live Disable Human Only

AI cannot disable Live V1。

---

# 271. Test — Permission Not Business Gate

PROMOTION_APPROVE role但gate不eligible：

```text
business command rejected
```

---

# 272. Test — Permission Not Live Readiness

LIVE_ENABLE permission但readiness fail：

```text
Live remains disabled
```

---

# 273. Test — Frontend Hidden Button Bypass

direct API request still DENY。

---

# 274. Test — Actor From Client Header

伪造 header 不改变 actor。

---

# 275. Test — Actor Snapshot Immutable

principal rename后旧 snapshot不变。

---

# 276. Test — Historical Roles Immutable

role revoked后旧 action仍显示旧roles-at-time。

---

# 277. Test — Permission Set Hash

deterministic。

---

# 278. Test — Audit Snapshot No Token

无 credential。

---

# 279. Test — Human Initiator + Automation Effective Actor

链正确。

---

# 280. Test — Human Initiator + AI Effective Actor

链正确。

---

# 281. Test — No Fake Human Attribution

AI action audit effective actor=AI_SESSION。

---

# 282. Test — Delegation Scope

超 scope DENY。

---

# 283. Test — Delegation Permission Escalation

DENY。

---

# 284. Test — Delegation Actor Ceiling

即使delegator有Live permission，AI delegate仍 DENY。

---

# 285. Test — Client Cannot Create Delegation

API schema无入口。

---

# 286. Test — No Impersonation

无 act-as-user endpoint。

---

# 287. Test — Async Context Propagation

executor task actor chain正确。

---

# 288. Test — ThreadLocal Not Required

重启/异步仍从snapshot恢复。

---

# 289. Test — Event Contains No Token

通过。

---

# 290. Test — Scheduled Job Stable Actor Code

通过。

---

# 291. Test — System Job Permission Scope

order reconciliation actor不能Live enable。

---

# 292. Test — Research Permission Profile Intersection

不能超过Human/delegation权限。

---

# 293. Test — Human Role Revoked Mid-Research

新高风险delegated task按policy阻止/暂停。

---

# 294. Test — Principal Disabled Mid-Research

新delegated research action暂停。

---

# 295. Test — System Recovery Continues

不依赖原human session。

---

# 296. Test — Promotion Approval Actor

exact HUMAN snapshot持久化。

---

# 297. Test — Promotion Execution Chain

如SYSTEM执行，human approval lineage保留。

---

# 298. Test — Self Approval Policy True

单用户模式允许且完整audit。

---

# 299. Test — Self Approval Policy False

requester=approver时拒绝。

---

# 300. Test — No Fake Two Person

一人不会被记录成两个human actor。

---

# 301. Test — Live Enable Sensitive Audit

ALLOW/SUCCESS均可追踪。

---

# 302. Test — Live Enable Denied Audit

可追踪。

---

# 303. Test — Risk Activate Audit

完整。

---

# 304. Test — Role Grant Audit

完整。

---

# 305. Test — Auth Failure No Token Leak

通过。

---

# 306. Test — Server Session Cookie Flags

production secure。

---

# 307. Test — CSRF State Change

invalid CSRF rejected。

---

# 308. Test — GET Query CSRF Behavior

按 Spring Security正确配置。

---

# 309. Test — CORS Credential Wildcard

production config rejected。

---

# 310. Test — Principal Status Rechecked

disable后旧session无法继续敏感操作。

---

# 311. Test — Role Cache Invalidation

grant/revoke后生效。

---

# 312. Test — Redis Loss

authorization fallback DB。

---

# 313. Test — Stale Cache Sensitive Action

authoritative role check阻止旧权限。

---

# 314. Test — Security Audit Append Only

无update/delete。

---

# 315. Test — Sensitive Audit Failure

production mutation fail closed。

---

# 316. Test — Correlation Propagation

HTTP→command→event→audit一致。

---

# 317. Test — Causation Propagation

异步链正确。

---

# 318. Test — Role Catalog Failure

privileged action DENY。

---

# 319. Test — OIDC Provider Outage

已运行Live core不被自动停止。

---

# 320. Test — New Login During OIDC Outage

失败且有安全事件。

---

# 321. Test — Metrics Cardinality

无principal/email等高基数标签。

---

# 322. Architecture Tests

必须断言：

```text
business modules do not depend on Spring Security classes
business modules do not depend on OIDC/JWT provider DTOs
account module is not used for human identities
AI module cannot assign roles
Research Orchestrator cannot assign production roles
ActorContext cannot be created from arbitrary client headers
AI_SESSION has no production-governance authorization path
AUTOMATION has no production-governance authorization path
frontend guards are not backend authorization implementation
security audit repository exposes no normal update/delete
```

---

# 323. PostgreSQL Testcontainers

覆盖：

```text
principal unique identity
principal lifecycle
active role uniqueness
grant/revoke history
concurrent role grant
bootstrap concurrency
actor snapshot immutability
security audit append-only
role cache fallback
transaction rollback
restart persistence
```

---

# 324. Concurrent Bootstrap

两个节点同时启动：

```text
at most one bootstrap grant
```

---

# 325. Concurrent Role Grant

相同 Principal + Role：

```text
at most one ACTIVE assignment
```

---

# 326. Concurrent Role Revoke

幂等处理。

---

# 327. Authorization Performance

普通 request 不允许：

```text
N+1 role queries
```

---

# 328. Permission Resolution

推荐：

```text
one role assignment query
+ in-memory RoleCatalog resolution
```

---

# 329. Sensitive Authorization Freshness

生产敏感操作允许额外：

```text
authoritative DB check
```

优先安全。

---

# 330. Audit Snapshot Efficiency

同 request 多个低层动作可复用：

```text
one AuditActorSnapshot
```

如果 permission/actor context未变化。

---

# 331. New Delegation Boundary

必须：

```text
new snapshot or new delegation hash
```

---

# 332. No Global Security ThreadLocal As Source Of Truth

可用 ThreadLocal/request context 便利访问，

但 durable async flow必须：

```text
explicit snapshot/ref
```

---

# 333. Implementation Tasks

## Task 1 — Common Security Contracts

实现：

```text
ActorType
ActorRef
ActorContext
AuthenticationContext
RoleCode
PermissionCode
AuthorizationPort
AuthorizationDecision
AuthorizationSubject
```

## Task 2 — Common Audit Contracts

实现：

```text
AuditActorSnapshot DTO/ref
AuditContext
correlation/causation refs
```

## Task 3 — Spring Security

加入：

```text
Spring Security
OAuth2/OIDC client/resource support as selected
session security
CSRF
CORS
```

不得泄露框架类型到业务模块。

## Task 4 — Authentication Modes

实现：

```text
OIDC
DEV_STATIC
```

及 production guards。

## Task 5 — PrincipalAccount

实现：

```text
mapping
lifecycle
OIDC synchronization
```

## Task 6 — Role Catalog

实现 built-in：

```text
roles
permissions
human-only list
actor ceilings
catalog version/hash
```

## Task 7 — Role Assignment

实现：

```text
grant
revoke
history
concurrency
audit
```

## Task 8 — Bootstrap

实现 one-time：

```text
OIDC principal bootstrap admin
```

并发安全。

## Task 9 — Authorization Service

实现 fail-closed evaluation order。

## Task 10 — Actor-Type Ceilings

强制：

```text
AI_SESSION
AUTOMATION
SYSTEM
SERVICE
ANONYMOUS
```

边界。

## Task 11 — Delegation

实现：

```text
DelegationContext
scope intersection
initiator/effective actor
```

## Task 12 — HTTP Actor Context

认证后构建：

```text
ActorContext
```

## Task 13 — Async Actor Context

实现：

```text
snapshot/ref propagation
```

不依赖 ThreadLocal 跨异步边界。

## Task 14 — Audit Actor Snapshot

持久化 immutable snapshot。

## Task 15 — Security Audit

实现：

```text
authentication
authorization denials
role changes
sensitive action audit
```

## Task 16 — Production Governance Integration

为：

```text
Promotion
Live
Risk
Production Acceptance
Production Guard
Kill Switch
```

增加正式 Permission + Human actor check。

## Task 17 — Research Integration

将 11E：

```text
PermissionProfile
AI_SESSION
AUTOMATION
HumanGate
```

接入统一 ActorContext。

## Task 18 — Frontend

实现：

```text
securityStore
/api/security/me
route/action guards
Principals
Role Assignments
Audit
```

## Task 19 — Observability

实现 metrics/alerts/logs。

## Task 20 — Persistence

Flyway + jOOQ 实现 201 节。

## Task 21 — Tests

完成 227～326 节。

---

# 334. Suggested Role Catalog v1

V1 建议映射保持明确、保守。

## VIEWER

```text
MARKET_READ
PORTFOLIO_READ
STRATEGY_READ
TRADING_READ
RESEARCH_READ
SYSTEM_STATUS_READ
```

## AUDITOR

```text
VIEWER permissions
AUDIT_READ
SECURITY_AUDIT_READ
IDENTITY_READ
```

注意：实现中不要用 wildcard role inheritance；这里仅是语义展开建议。

## RESEARCHER

```text
read permissions
RESEARCH_CREATE
AI_RESEARCH_START
BACKTEST_START
EXPERIMENT_CREATE
EXPERIMENT_START
COUNTERFACTUAL_START
MUTATION_PROPOSE
STRATEGY_DRAFT_CREATE
```

## RESEARCH_ADMIN

显式包含所需 Researcher permissions，再增加：

```text
RESEARCH_START
RESEARCH_PAUSE
RESEARCH_CANCEL
RESEARCH_REVIEW
RESEARCH_MEMORY_PUBLISH
WALK_FORWARD_START
SHADOW_START
MUTATION_APPLY
CANDIDATE_FREEZE
PROMOTION_EVIDENCE_BUILD
```

但绝不包含：

```text
PROMOTION_APPROVE
PROMOTION_EXECUTE
LIVE_ENABLE
RISK_POLICY_ACTIVATE
PRODUCTION_GUARD_ARM
```

## STRATEGY_GOVERNOR

建议：

```text
STRATEGY_READ
RESEARCH_READ
PROMOTION_EVIDENCE_BUILD
PROMOTION_REQUEST_CREATE
PROMOTION_APPROVE
PROMOTION_EXECUTE
```

仍不自动包含 Live/Risk 权限。

## TRADING_OPERATOR

建议：

```text
MARKET_READ
PORTFOLIO_READ
TRADING_READ
SYSTEM_STATUS_READ
LIVE_STATUS_READ
LIVE_DISABLE
TRADING_RECONCILIATION_TRIGGER
ORDER_RECONCILIATION_TRIGGER
```

## LIVE_ADMIN

显式：

```text
LIVE_STATUS_READ
LIVE_DISABLE
LIVE_ENABLE
PRODUCTION_GUARD_ARM
PRODUCTION_GUARD_DISARM
PRODUCTION_ACCEPTANCE_SIGN
RISK_POLICY_ACTIVATE
KILL_SWITCH_CLEAR
```

## SYSTEM_ADMIN

显式：

```text
IDENTITY_READ
ROLE_ASSIGN
ROLE_REVOKE
SECURITY_AUDIT_READ
SYSTEM_CONFIG_READ
```

是否同时授予其他业务角色：

```text
NO
```

Human 如需 Research/Live/Promotion：

```text
assign additional roles explicitly
```

---

# 335. Why SYSTEM_ADMIN Is Not Business Superuser

必须避免：

```text
security administrator
= automatic trading administrator
```

这是正式最小权限原则。

---

# 336. Permission Review Rule

每新增一个高风险 command：

Codex 必须回答：

```text
需要什么 PermissionCode？
是否 HUMAN_ONLY？
允许哪些 ActorType？
是否属于 production-sensitive action？
需要哪些 business preconditions？
如何 audit？
```

---

# 337. New Permission Checklist

不得只：

```text
add endpoint
```

而不更新：

```text
PermissionCode
RoleCatalog
actor ceiling
tests
frontend UX
audit classification
```

---

# 338. Acceptance Criteria

完成后必须满足：

1. 不新增身份业务模块破坏既有模块边界。
2. human identity 不使用 exchange account 模块。
3. Authentication 与 Authorization 分离。
4. Authorization 与 Audit 分离。
5. Role 与 Permission 分离。
6. Actor 与 PrincipalAccount 分离。
7. Initiator 与 Effective Actor 分离。
8. RESEARCH_ADMIN 不等于 LIVE_ADMIN。
9. STRATEGY_GOVERNOR 不等于 LIVE_ADMIN。
10. AI_SESSION 不等于 HUMAN。
11. AUTOMATION 不等于 HUMAN。
12. SYSTEM 不等于 unrestricted superuser。
13. authenticated 不等于 allowed。
14. frontend visibility 不等于 authorization。
15. Permission 不替代业务 precondition。
16. authorization fail-closed。
17. unknown role grants nothing。
18. unknown permission DENY。
19. backend是authoritative authorization。
20. production-sensitive command在application层鉴权。
21.不信任client actor header。
22.不信任client role/permission。
23. AI_SESSION无production governance权限。
24. AUTOMATION无production governance权限。
25. SYSTEM权限显式注册。
26. production-sensitive approval绑定HUMAN。
27. role change不改历史audit。
28. principal rename不改历史audit。
29. audit actor snapshot immutable。
30. delegation显式且bounded。
31. delegation不能扩大权限。
32. background task保留initiator lineage。
33. domain event不包含credential。
34. IdP outage不自动破坏Live state。
35. PostgreSQL是identity/role/audit source of truth。
36. Redis不是authorization authority。
37. V1 single workspace明确。
38.无per-resource ABAC。
39. AuthenticationMode支持OIDC。
40.支持DEV_STATIC。
41. DEV_STATIC production启动失败。
42. production无local password DB。
43. Spring Security provider type不泄露业务层。
44. AuthenticatedPrincipal完成。
45. OIDC principal key使用issuer+subject。
46. email不是identity key。
47. PrincipalAccount完成。
48. Principal lifecycle完成。
49. suspend/disable语义完成。
50.历史audit在disable后保留。
51. OIDC metadata sync不改identity。
52. ActorType完整。
53. HUMAN语义完成。
54. SYSTEM语义完成。
55. AUTOMATION语义完成。
56. AI_SESSION语义完成。
57. SERVICE保留但不越权。
58. ANONYMOUS不能业务command。
59. ActorRef完成。
60. Actor ID按类型稳定。
61. ActorContext完成。
62. EffectiveActor准确。
63. InitiatorActor准确。
64.无fake human attribution。
65. DelegationContext完成。
66. delegation types完成。
67.客户端不能直接创建delegation。
68.无general impersonation。
69. HTTP ActorContext构建链完成。
70. client actor header不可伪造。
71. AuthenticationContext完成。
72. assurance level契约完成。
73.不虚假宣称MFA已实现。
74. built-in roles完成。
75. role name不产生隐式继承。
76. RESEARCH_ADMIN无Live/Promotion approval。
77. PermissionCode稳定。
78. read permissions完成。
79. research permissions完成。
80. strategy governance permissions完成。
81. live permissions完成。
82. reconciliation permissions完成。
83. system admin permissions完成。
84.无SUPERUSER_ALL。
85.无permission wildcard。
86. RoleCatalog完成。
87. RoleCatalog code-defined/versioned。
88.用户不能创建自定义Role。
89. catalog version完成。
90. catalog hash deterministic。
91. AuditActorSnapshot保存catalog version/hash。
92. new permission不隐式授予旧role。
93. RoleAssignment完成。
94. grant/revoke history完成。
95. grant需要ROLE_ASSIGN。
96. revoke需要ROLE_REVOKE。
97.无自我越权提升。
98.高风险角色授予有audit。
99. bootstrap方案完成。
100. bootstrap仅无active admin时允许。
101. bootstrap必须显式enabled。
102. bootstrap one-time。
103. bootstrap不使用hard-coded password。
104. bootstrap audit完成。
105. AuthorizationPort完成。
106. AuthorizationDecision完成。
107. missing context DENY。
108. disabled principal DENY。
109. catalog unavailable DENY。
110. actor ceiling violation DENY。
111. Permission不替代Promotion Gate。
112. Permission不替代Live readiness。
113. HTTP + application双层鉴权。
114.内部调用不能绕application auth。
115. Query authorization完成。
116. frontend guard仅UX。
117. HUMAN ceiling按role。
118. AI_SESSION ceiling完成。
119. AUTOMATION ceiling完成。
120. SYSTEM ceiling完成。
121. SERVICE ceiling完成。
122. ANONYMOUS ceiling完成。
123. Human-only permission list完成。
124. LIVE_DISABLE仍要求HUMAN。
125. AI不能Live disable。
126. actor-type check独立于role mapping。
127. ProductionSensitiveAction分类完成。
128. sensitive ALLOW/DENY/SUCCESS/FAIL审计。
129. AuthorizationSubject完成。
130. RBAC不执行profit/readiness/risk业务逻辑。
131. AuditActorSnapshot完成。
132. effective actor snapshot保存。
133. initiator snapshot保存。
134. roles-at-time保存。
135. permission set hash保存。
136. auth mode/assurance保存。
137. delegation hash保存。
138. correlation/causation保存。
139. snapshot immutable。
140. display label只是可读metadata。
141. principal key最小化/可hash。
142. snapshot无credential。
143. permission hash canonical。
144. snapshot hash canonical。
145. AuditContext完成。
146.现有模块audit引用统一AuditContext。
147.不以giant audit table替换领域audit。
148. SecurityAuditEvent完成。
149. security event types完整。
150.不默认audit每个低风险read。
151.所有DENY可观察。
152. auth failure不泄漏token。
153. server-side session方案完成。
154. production cookie flags正确。
155. CSRF保护完成。
156. CORS explicit allowlist。
157. session timeout可配置。
158. principal禁用后旧session不能继续敏感command。
159. role change及时生效。
160. Redis role cache可重建。
161. sensitive action不依赖stale cache。
162. HTTP request actor propagation完成。
163. async不依赖ThreadLocal跨边界。
164. event只传audit ref，不传Authentication/token。
165. scheduled job stable SYSTEM actor code。
166.无generic万能SYSTEM权限。
167. system permission registry完成。
168. automation effective actor正确。
169. AI session effective actor正确。
170. AI权限不走普通human RoleAssignment。
171. Automation权限不走普通human RoleAssignment。
172. Human RoleAssignment不能绑定AI actor。
173. SERVICE auth不复用human token。
174. permission evaluation顺序完成。
175. catalog failure fail closed。
176. IdP outage不停止已有Live core。
177. break-glass明确deferred。
178. Promotion create permission接入。
179. Promotion approve HUMAN_ONLY。
180. Promotion execute HUMAN governance链完整。
181.无AI promotion。
182. SeparationOfDutyPolicy完成。
183. V1可配置single operator self approval。
184. strict mode可禁self approval。
185.无fake two-person control。
186. Live enable HUMAN_ONLY。
187. Live enable仍要求正式business gates。
188. Live disable HUMAN_ONLY。
189. Risk activation HUMAN_ONLY。
190. Kill switch clear HUMAN_ONLY。
191. Production acceptance HUMAN_ONLY。
192. Production guard arm HUMAN_ONLY。
193. Research role mapping显式。
194. Research PermissionProfile不能超Human授权范围。
195. Research start需要permission。
196. automation delegation是交集。
197. role revoke mid-run不扩大已有权限。
198. principal disable可暂停新delegated action。
199. pure SYSTEM recovery不依赖human login。
200. correlationId完成。
201. causationId完成。
202. requestId完成。
203. operational IDs不进入研究semantic hash。
204. security audit长期append-only。
205. PII最小化。
206.不长期持久化OIDC tokens。
207. `/api/security/me` 完成。
208.前端不接收token/claims。
209. Pinia security store仅UX。
210. route guards完成。
211. direct API bypass仍DENY。
212. AI Research UI无production controls。
213. Principals页面完成。
214. Role Assignment页面完成。
215. high-risk role warning完成。
216.无permission checkbox editor。
217. Audit页面完成。
218.历史roles与current roles UI区分。
219. logout/me endpoint完成。
220. identity commands完成。
221. identity queries完成。
222. role catalog query权限正确。
223. security reason codes完成。
224. 401/403/409 mapping完成。
225. 403不泄漏internal policy。
226. persistence tables完成。
227.不需要dynamic role catalog DB tables。
228. principal unique约束完成。
229. active role uniqueness完成。
230. re-grant创建新history row。
231. audit snapshot可选dedup。
232. security audit repository append-only。
233. sensitive transaction actor snapshot一致。
234.不跨network持DB transaction。
235. role assignment transaction一致。
236. role change event after commit。
237. cache invalidation完成。
238. cache loss安全。
239. metrics完成。
240. metrics无高基数PII。
241. security alerts完成。
242. audit persistence failure对敏感mutation fail closed。
243. structured logs完成。
244.无token/email claim泄漏。
245. production config强制OIDC。
246. production不能disable security。
247. dev principal仅环境配置。
248. test fixture仍走AuthorizationPort。
249. OIDC stable key Test通过。
250. Email Change Test通过。
251. Issuer Isolation Test通过。
252. Suspended Principal Test通过。
253. Disabled Principal Test通过。
254. Historical Audit Test通过。
255. DEV_STATIC Dev Test通过。
256. DEV_STATIC Production Test通过。
257. Security Disabled Production Test通过。
258. Unknown Permission Test通过。
259. Missing Actor Test通过。
260. Unknown Role Test通过。
261. Viewer Read Test通过。
262. Researcher No Live Test通过。
263. Research Admin No Promotion Test通过。
264. Strategy Governor No Live Test通过。
265. Live Admin Explicit Test通过。
266. No Wildcard Test通过。
267. New Permission Safety Test通过。
268. Role Catalog Hash Test通过。
269. Role Grant Permission Test通过。
270. Role Revoke Permission Test通过。
271. Regrant History Test通过。
272. Production Role Audit Test通过。
273. Bootstrap First Admin Test通过。
274. Bootstrap No Repeat Test通过。
275. Bootstrap Existing Admin Test通过。
276. Bootstrap Disabled Test通过。
277. Bootstrap Audit Test通过。
278. Human Ceiling Test通过。
279. AI Production Permission Test通过。
280. Automation Production Permission Test通过。
281. Service Production Permission Test通过。
282. Anonymous Command Test通过。
283. System Explicit Capability Test通过。
284. System Not Superuser Test通过。
285. Human Promotion Approval Test通过。
286. Human Live Enable Test通过。
287. Human Risk Activation Test通过。
288. Human Guard Arm Test通过。
289. Human Kill Switch Test通过。
290. Live Disable Human Test通过。
291. Permission vs Business Gate Test通过。
292. Permission vs Live Readiness Test通过。
293. Frontend Bypass Test通过。
294. Client Header Forgery Test通过。
295. Audit Snapshot Immutable Test通过。
296. Historical Roles Test通过。
297. Permission Hash Test通过。
298. No Token Snapshot Test通过。
299. Human→Automation Actor Chain Test通过。
300. Human→AI Actor Chain Test通过。
301. No Fake Human Attribution Test通过。
302. Delegation Scope Test通过。
303. Delegation Escalation Test通过。
304. Delegation Actor Ceiling Test通过。
305. No Client Delegation Test通过。
306. No Impersonation Test通过。
307. Async Context Propagation Test通过。
308. Event No Token Test通过。
309. Scheduled Actor Test通过。
310. System Job Scope Test通过。
311. Research Profile Intersection Test通过。
312. Role Revoked Mid Research Test通过。
313. Principal Disabled Mid Research Test通过。
314. System Recovery Test通过。
315. Promotion Actor Test通过。
316. Promotion Execution Chain Test通过。
317. Self Approval Allowed Test通过。
318. Self Approval Strict Test通过。
319. No Fake Two-Person Test通过。
320. Sensitive Action Audit Tests通过。
321. Auth Failure Redaction Test通过。
322. Cookie Flags Test通过。
323. CSRF Test通过。
324. CORS Test通过。
325. Principal Recheck Test通过。
326. Role Cache Invalidation Test通过。
327. Redis Loss Test通过。
328. Sensitive Cache Freshness Test通过。
329. Security Audit Append-Only Test通过。
330. Audit Failure Fail-Closed Test通过。
331. Correlation Test通过。
332. Causation Test通过。
333. Role Catalog Failure Test通过。
334. OIDC Outage Core Independence Test通过。
335. Metrics Cardinality Test通过。
336. Architecture Tests通过。
337. PostgreSQL Testcontainers Tests通过。
338. concurrent bootstrap/role tests通过。
339. `mvn test`通过。
340. `mvn verify`通过。

---

# 339. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Authentication:
- modes:
- OIDC:
- DEV_STATIC:
- production guards:
- session/CSRF/CORS:

Principal:
- PrincipalAccount:
- stable identity:
- lifecycle:
- bootstrap:

RBAC:
- RoleCode:
- PermissionCode:
- RoleCatalog version/hash:
- role assignments:
- permission resolver:
- fail-closed behavior:

Actor:
- ActorType:
- ActorRef:
- ActorContext:
- initiator/effective actor:
- authentication context:

Delegation:
- types:
- scope:
- permission intersection:
- research automation:
- AI sessions:

Production Boundaries:
- human-only permissions:
- Promotion:
- Live:
- Risk:
- Production Acceptance:
- Guard/Kill Switch:
- AI/Automation ceilings:

Audit:
- AuditActorSnapshot:
- AuditContext:
- SecurityAuditEvent:
- role-at-action-time:
- correlation/causation:
- sensitive action audit:

Persistence:
- ...

Public API:
- ...

Frontend:
- ...

Observability:
- ...

Security Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- multi-tenancy
- resource-level ACL
- custom roles
- OPA/ABAC
- production local password database
- MFA enforcement
- SAML/LDAP/SCIM
- machine-to-machine service credentials
- break-glass emergency access
- impersonation
- PAM

TODO:
- ...

Blockers:
- ...
```

---

# 340. Final Constraint

QSP Identity / RBAC / Audit 必须始终遵循：

```text
external authentication
→ stable PrincipalAccount
→ active RoleAssignments
→ versioned RoleCatalog
→ explicit Permission Set
→ ActorContext
→ fail-closed Authorization
→ business preconditions
→ command
→ immutable AuditActorSnapshot
→ domain/security audit
```

自动化必须：

```text
Human Initiator
→ bounded DelegationContext
→ AUTOMATION / AI_SESSION Effective Actor
→ actor-type ceiling
→ workflow permission profile
→ exact allowed research action
→ immutable actor/audit chain
```

生产敏感动作必须：

```text
authenticated HUMAN
→ explicit production Permission
→ actor-type HUMAN_ONLY check
→ exact business gate/readiness
→ immutable audit
```

绝不：

```text
frontend hides button
→ therefore secure
```

绝不：

```text
client sends X-Role: LIVE_ADMIN
→ trusted
```

绝不：

```text
SYSTEM
→ automatic superuser
```

绝不：

```text
RESEARCH_ADMIN
→ Live Admin
```

绝不：

```text
AI_SESSION
+ mistaken role mapping
→ Promotion Approval
```

绝不：

```text
AUTOMATION
→ Live Enable
```

绝不：

```text
role revoked today
→ rewrite yesterday's audit
```

绝不：

```text
user renamed
→ historical approval identity changes
```

绝不：

```text
Redis says permission exists
→ sensitive action authorized without authoritative check
```

绝不：

```text
Permission = LIVE_ENABLE
→ bypass readiness / production acceptance / guard
```

绝不：

```text
SYSTEM_ADMIN
→ wildcard all future permissions
```

必须始终成立：

```text
PrincipalAccount
= stable human identity mapping

RoleAssignment
= current authorization membership

RoleCatalog
= versioned role-to-permission semantics

PermissionCode
= smallest explicit authorization capability

ActorContext
= exact current effective/initiating actor context

DelegationContext
= bounded automation authority

Actor-Type Ceiling
= hard privilege ceiling independent of role mistakes

AuthorizationPort
= fail-closed permission decision

AuditActorSnapshot
= immutable historical identity/role/delegation snapshot

SecurityAuditEvent
= append-only security decision history

Business Gate
= still required after RBAC ALLOW

AI / Automation
= research actors, never production governance actors

Human
= mandatory actor class for production-sensitive approvals
```

只有当 QSP 能明确回答：

```text
这个请求是谁认证的？
OIDC 中稳定 principal key 是什么？
这个 Principal 当前状态是什么？
他当前有哪些 Role？
这些 Role 在哪个 RoleCatalogVersion 下对应哪些 Permission？
当前 effective actor 是 Human、System、Automation 还是 AI？
最初 initiator 又是谁？
是否存在 Delegation？
Delegation 精确允许哪些 scope/permissions？
为什么这个 Permission 被 ALLOW 或 DENY？
是否触发 Human-only ceiling？
这个操作还需要哪些独立 business preconditions？
历史审计保存的是当前角色，还是 action 当时角色？
用户后来改名/撤权后，旧记录为什么不变？
为什么 AI 即使拿到错误 Role 也无法 Promotion/Live/Risk？
为什么 SYSTEM job 只能做注册过的 system capability？
为什么 Redis 丢失不会让权限判断失去依据？
为什么 OIDC provider 故障不会直接停止正在运行的 Live core？
为什么 SYSTEM_ADMIN 仍不能天然获得 Live/Promotion 权限？
```

QSP 才具备可信的身份、授权和全平台审计归因基础。
