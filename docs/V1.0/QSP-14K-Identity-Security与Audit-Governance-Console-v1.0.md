# QSP-14K Identity / Security 与 Audit Governance Console v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Identity / RBAC / Security / Credential Metadata / Audit / Access Review Governance  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/governance/identity`
> - `/governance/identity/:principalId`
> - `/governance/roles`
> - `/governance/permissions`
> - `/governance/access-reviews`
> - `/governance/security`
> - `/governance/credentials`
> - `/governance/credentials/:credentialProfileId`
> - `/governance/audit`
> - `/governance/audit/:auditEventId`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`
> - `QSP-14H-AI-Research与Evolution-Workbench-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`

---

# 1. Objective

QSP 已经拥有：

```text
OIDC identity
Role
Permission
ActorContext
AuditActorSnapshot
SecretRef
CredentialProfile
Security hardening
Production Human governance
AI / Automation actor ceilings
```

但如果 Operator Console 只是提供：

```text
User
Role
API Key
Audit Log
```

四个普通后台页面，会立即产生大量安全歧义：

```text
这个账号到底是OIDC identity还是本地用户名？
email改了以后是否变成新身份？
SYSTEM_ADMIN是不是自动拥有所有业务审批权限？
页面按钮隐藏是不是就等于没有权限？
某个Human发起AI Research以后，Audit里应该记Human还是AI_SESSION？
Automation触发生产限制以后，effectiveActor是谁？
Credential页面能不能显示API Key？
Secret轮换以后旧CredentialProfile是否还能继续用？
TESTNET credential能不能误用于LIVE？
某次Production Go-Live是谁批准的？
Audit里显示的actor是当时快照还是现在角色状态？
某个Role后来被删了，历史Audit是否会改变？
某个操作被拒绝以后是否也能追溯？
Security Incident和普通Audit Event是什么关系？
```

因此 14K 正式建立：

```text
External Identity Provider
→ Principal Identity
→ Role Assignment
→ Permission Resolution
→ ActorContext
→ Capability Evaluation
→ Typed Command
→ AuditActorSnapshot
→ Immutable Audit Event
```

Credential治理：

```text
Secret Provider
→ SecretRef
→ CredentialProfile
→ Scope / Environment Binding
→ Validation
→ Rotation
→ Revocation
→ Audit
```

Security治理：

```text
Security Policy
→ Enforcement
→ Finding / Event
→ Incident if required
→ Remediation / Rotation / Access Review
→ Verification
```

核心原则：

> **Identity / Security Console 负责“谁是谁、谁被允许做什么、密钥元数据如何治理、发生过什么”，但永远不能把浏览器变成 Secret Store、权限绕过器或 Audit 编辑器。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Identity
≠ Email

Identity
≠ Display Name

Principal
≠ Actor

Principal
≠ Session

Role
≠ Permission

Role Assignment
≠ Authorization Decision

UI Role
≠ Backend Permission

Navigation Visibility
≠ Authorization

Hidden Button
≠ Security Boundary

Disabled Button
≠ Permission Denial

SYSTEM_ADMIN
≠ Wildcard Business Permission

SYSTEM_ADMIN
≠ Promotion Approval

SYSTEM_ADMIN
≠ Go-Live Approval

SYSTEM_ADMIN
≠ RiskPolicy Activation

Human
≠ SYSTEM

Human
≠ AUTOMATION

Human
≠ AI_SESSION

EffectiveActor
≠ InitiatorActor

Delegation
≠ Impersonation

Delegation
≠ Permission Escalation

Authentication
≠ Authorization

Authorization
≠ Approval

Approval
≠ Execution

Permission
≠ Capability

Capability
≠ Command Success

OIDC Token
≠ QSP User Record

Session
≠ Identity

Session Expired
≠ Identity Revoked

Role Removed
≠ Historical Audit Rewritten

AuditActorSnapshot
≠ Current Principal State

Audit Event
≠ Mutable Activity Feed

Audit
≠ Log

Audit
≠ Trace

Audit
≠ Incident

Security Event
≠ Incident

SecretRef
≠ SecretMaterial

CredentialProfile
≠ Secret Value

Credential Rotation
≠ Secret Reveal

Credential Metadata
≠ Credential Material

TESTNET Credential
≠ LIVE Credential

Environment Binding
≠ UI Environment Badge

Secret Provider
≠ Database Secret Table

Redacted
≠ Empty String

Credential Revoked
≠ Historical Audit Removed

Security Finding
≠ Vulnerability Exploit

CSP
≠ Authorization

CSRF Protection
≠ Authentication

CORS
≠ Security Boundary For Server-Side Authorization
```

---

# 3. Identity Key

正式身份键必须：

```text
issuer + subject
```

绝不：

```text
email
username
displayName
```

---

# 4. Why

OIDC属性可能变化：

```text
email
name
locale
avatar
```

但 stable identity：

```text
iss + sub
```

---

# 5. DEV_STATIC

仅：

```text
local development / explicitly non-production profile
```

生产环境启动：

```text
DEV_STATIC enabled
→ startup fail
```

UI不得提供：

```text
Enable DEV_STATIC
```

按钮。

---

# 6. Core Invariants

必须永久成立：

```text
backend
must authorize every protected request

frontend
must never be the sole authorization layer

frontend
must not infer permission from role name alone

frontend
must use backend-provided permission/capability projection

frontend
must not fabricate permissions

frontend
must not treat hidden navigation as authorization

frontend
must not allow client-selected actor identity

frontend
must not allow client-selected effectiveActor

frontend
must not allow arbitrary initiatorActor

frontend
must not allow SYSTEM_ADMIN wildcard escalation

frontend
must not expose SecretMaterial

frontend
must not receive SecretMaterial if not strictly required

frontend
must not store SecretMaterial in localStorage/sessionStorage/IndexedDB

frontend
must not put token/secret/credential in URL

frontend
must not render API key reveal controls

frontend
must not copy SecretMaterial

frontend
must not log SecretMaterial

frontend
must not export SecretMaterial

frontend
must not accept raw secret values through generic configuration UI

frontend
must not mutate immutable Audit Event

frontend
must not delete Audit Event

frontend
must not rewrite historical ActorSnapshot

frontend
must not infer Human approval from SYSTEM/AUTOMATION/AI activity

backend
must preserve Human-only production governance

backend
must enforce AI_SESSION/AUTOMATION actor ceilings

backend
must snapshot actor identity/roles/permissions relevant to audit at execution time

backend
must fail closed when identity/permission state is UNKNOWN

backend
must bind CredentialProfile to allowed environment/account/scope

backend
must prevent TESTNET/LIVE credential confusion

backend
must validate SecretRef without persisting plaintext secret

backend
must audit credential rotation/revocation without secret contents

all security-sensitive mutation
must be typed, permissioned, idempotent where applicable, revision-bound and audited
```

---

# 7. Scope

本规格定义：

```text
Identity Catalog
Principal Detail
OIDC Identity Metadata
Role Catalog
Permission Catalog
Role Assignment
Access Review
Delegation Visibility
Actor Type Visibility
Actor Ceiling Visibility
Session/Security Metadata
Security Posture Summary
CredentialProfile Catalog
SecretRef Metadata
Credential Validation State
Credential Rotation / Revocation Governance
Environment / Account Binding
Audit Search
Audit Event Detail
Audit Actor Snapshot
Audit Subject / Resource Links
Denied Action Visibility
Security Events
Cross-Links to Incident / Release / Live / Strategy / Research
Permissions
REST / SSE
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 8. Non-Goals

V1 不实现：

```text
password database
local production username/password auth
secret reveal
API key copy
browser secret editor
browser secret generator for external exchange
browser credential vault
generic impersonation
generic sudo mode
generic wildcard permission
automatic privilege escalation
audit event editing
audit event deletion
SIEM replacement
full IAM suite replacement
SCIM provisioning engine
organization hierarchy
complex ABAC policy language
user-targeted feature flags
```

---

# 9. Top-Level Routes

正式：

```text
/governance/identity
/governance/identity/:principalId
/governance/roles
/governance/permissions
/governance/access-reviews
/governance/security
/governance/credentials
/governance/credentials/:credentialProfileId
/governance/audit
/governance/audit/:auditEventId
```

---

# 10. Route Names

```text
governance.identity
governance.identityDetail
governance.roles
governance.permissions
governance.accessReviews
governance.security
governance.credentials
governance.credentialDetail
governance.audit
governance.auditDetail
```

---

# 11. Canonical Roles

复用 12A：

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

# 12. Role Semantics

Role 是：

```text
permission grouping
```

不是：

```text
hardcoded frontend behavior
```

---

# 13. No Frontend Role Switch

禁止：

```text
if role == LIVE_ADMIN then allow enable
```

正确：

```text
backend capability / permission projection
```

---

# 14. Actor Types

正式：

```text
HUMAN
SYSTEM
AUTOMATION
AI_SESSION
SERVICE
ANONYMOUS
```

---

# 15. ANONYMOUS

只用于：

```text
unauthenticated/public edge cases
```

生产治理 command：

```text
ANONYMOUS denied
```

---

# 16. Production Human-Only Actions

至少：

```text
Approve Promotion
Execute governed Champion switch if Human-required by policy
Approve Go-Live
Activate/relax production-sensitive RiskPolicy when formal policy requires Human
Release OperationalRestriction
Credential rotation/revocation approval where required
Critical security waiver
Critical destructive data lifecycle approval
```

具体由正式 specs。

---

# 17. Actor Ceilings

`AI_SESSION` / `AUTOMATION`：

可以有：

```text
research
observation
bounded non-production actions
automatic restrictive safety action where explicitly designed
```

不能通过角色叠加获得：

```text
Human production approval authority
```

---

# 18. `/governance/identity`

职责：

```text
Principal / identity catalog
```

---

# 19. Principal List Columns

至少：

```text
Principal ID
Actor Type
Display Name
Issuer
Subject Suffix
Email nullable
Status
Roles
Last Seen At
Created At
Access Review State
```

---

# 20. Subject Display

默认：

```text
partially masked / copy full if permission allows
```

但：

```text
subject
```

本身不是 SecretMaterial。

---

# 21. Identity Status

至少：

```text
ACTIVE
DISABLED
REVOKED
UNKNOWN
```

按正式模型。

---

# 22. Email

只作为：

```text
profile attribute
```

不作为 identity key。

---

# 23. Principal Detail

Sections：

```text
Identity
Actor Type
OIDC Metadata
Status
Role Assignments
Effective Permissions
Actor Ceiling
Delegations
Recent Security Events
Recent Audit Events
Access Reviews
Related Sessions Metadata
Audit
```

---

# 24. OIDC Metadata

安全展示：

```text
issuer
subject
email
displayName
lastAuthenticatedAt
```

不展示：

```text
ID token
access token
refresh token
```

---

# 25. Session Metadata

如系统持久化：

```text
sessionId suffix
createdAt
lastSeenAt
expiresAt
client type
state
```

禁止展示：

```text
session cookie
bearer token
```

---

# 26. Session Revocation

如果 12A正式支持：

可提供：

```text
Revoke Session
```

typed governance。

不能：

```text
edit cookie
```

---

# 27. Identity Disable

如 formal capability支持：

```text
Disable Principal
```

必须：

```text
Human
permission
reason
expectedRevision
audit
```

---

# 28. Disable ≠ Delete

历史：

```text
AuditActorSnapshot
```

仍保留。

---

# 29. No Identity Hard Delete

生产身份有历史记录时：

V1不提供：

```text
Delete Principal
```

---

# 30. `/governance/roles`

职责：

```text
Role catalog + assignment governance
```

---

# 31. Role View

```text
RoleView
├── roleCode
├── displayName
├── description
├── permissionCodes
├── actorTypeConstraints
├── environmentConstraints
├── productionSensitive
├── version
└── roleHash
```

---

# 32. Role Catalog

V1推荐：

```text
code-defined / migration-defined
```

不是：

```text
free-form custom role builder
```

---

# 33. Why

避免 V1进入复杂：

```text
custom RBAC graph
policy explosion
```

---

# 34. Role Assignment

```text
RoleAssignmentView
├── assignmentId
├── principalId
├── roleCode
├── scope
├── environment
├── state
├── validFrom
├── validUntil nullable
├── grantedBy
├── grantedAt
├── reason
└── revision
```

---

# 35. Assignment Scope

至少：

```text
GLOBAL
ENVIRONMENT
```

如果正式模型存在更细 scope则复用。

---

# 36. No Account Wildcard Unless Formal

---

# 37. Assignment State

```text
ACTIVE
EXPIRED
REVOKED
PENDING
```

---

# 38. Role Grant

必须：

```text
typed command
target principal
role
scope
reason
validity
expected principal/assignment revision
```

---

# 39. Role Grant Does Not Override Actor Ceiling

例如：

```text
AI_SESSION + LIVE_ADMIN role
```

即使错误数据产生：

backend hard ceiling仍必须拒绝 Human-only command。

---

# 40. UI Must Surface Ceiling Conflict

显示：

```text
Role assignment does not grant production Human authority to AI_SESSION.
```

---

# 41. SYSTEM_ADMIN

必须明确 UI说明：

```text
SYSTEM_ADMIN manages technical/system administration capabilities.
It is not a wildcard for business governance.
```

---

# 42. `/governance/permissions`

职责：

```text
read-only canonical permission catalog
```

---

# 43. Permission View

```text
PermissionView
├── permissionCode
├── description
├── category
├── productionSensitive
├── humanOnly
├── allowedActorTypes
├── relatedRoutes
├── relatedCommands
└── version
```

---

# 44. Permission Catalog

Read-only。

不允许：

```text
Create Arbitrary Permission
```

V1。

---

# 45. Effective Permissions

Principal detail可显示：

```text
permissionCode
sourceRole
scope
allowed?
ceilingReason nullable
```

---

# 46. Allowed? Is Projection

真正授权：

```text
backend runtime authorization
```

---

# 47. Permission Unknown

必须：

```text
deny / UNKNOWN
```

不能前端乐观允许。

---

# 48. Navigation Permission

14A继续：

```text
route visibility
```

只改善 UX。

---

# 49. Direct URL

仍由 backend authorization。

---

# 50. `/governance/access-reviews`

职责：

```text
periodic / event-driven access review
```

---

# 51. Access Review Model

```text
AccessReviewView
├── accessReviewId
├── reviewType
├── scope
├── state
├── subjectCount
├── findingCount
├── owner
├── startedAt
├── dueAt nullable
├── completedAt nullable
└── reviewHash
```

---

# 52. Review Types

至少：

```text
PERIODIC
PRODUCTION_ACCESS
ROLE_CHANGE
INCIDENT_FOLLOWUP
SECURITY_EVENT
```

---

# 53. Review State

```text
OPEN
IN_REVIEW
COMPLETED
EXPIRED
CANCELLED
```

---

# 54. Review Finding

```text
AccessReviewFindingView
├── principalId
├── roleCode
├── permissionCode nullable
├── findingType
├── severity
├── recommendation
├── decision
└── evidenceRefs
```

---

# 55. Finding Types

例如：

```text
EXCESS_PERMISSION
STALE_ASSIGNMENT
EXPIRED_ASSIGNMENT
ACTOR_CEILING_CONFLICT
DORMANT_PRINCIPAL
UNREVIEWED_PRODUCTION_ACCESS
```

---

# 56. Recommendation ≠ Automatic Revocation

---

# 57. Review Decision

Human：

```text
KEEP
REVOKE
REDUCE_SCOPE
EXPIRE
INDETERMINATE
```

如正式模型支持。

---

# 58. Apply Review Decision

必须通过：

```text
typed RoleAssignment mutation
```

不是直接改数据库。

---

# 59. No Auto-Revoke Critical Human During Incident Without Policy

---

# 60. `/governance/security`

职责：

```text
security posture / events / governance summary
```

---

# 61. Security Overview Sections

至少：

```text
Authentication Mode
OIDC Provider State
Production Static-Auth Guard
Session Security
TLS / HTTPS State
CSP State
CORS Policy Summary
CSRF State
Credential Health
Secret Provider Health
Dependency / Supply-Chain Security Link
Open Security Findings
Security Incidents
Recent Denied Sensitive Actions
Access Review Status
```

---

# 62. Authentication Mode

显示：

```text
OIDC
DEV_STATIC
```

Production看到 `DEV_STATIC`：

```text
CRITICAL INVALID CONFIGURATION
```

理论上应用应已 fail startup。

---

# 63. TLS State

```text
ENFORCED
DEGRADED
UNKNOWN
```

---

# 64. CSP State

显示：

```text
policy version
mode
last validation
```

---

# 65. CORS

显示 safe summary：

```text
allowed origin count
policy version
```

不必暴露所有内部拓扑。

---

# 66. CSRF

根据认证架构展示：

```text
enabled / applicable / policy
```

---

# 67. Security Posture ≠ Authorization

绿色 Security Overview：

不代表：

```text
user can perform production action
```

---

# 68. Security Finding

```text
SecurityFindingView
├── findingId
├── category
├── severity
├── state
├── source
├── detectedAt
├── affectedComponent
├── evidenceRefs
├── incidentRef nullable
└── remediationRef nullable
```

---

# 69. Security Finding State

```text
OPEN
INVESTIGATING
MITIGATING
RECOVERED
RESOLVED
ACCEPTED_RISK
```

---

# 70. RECOVERED ≠ RESOLVED

遵 12D。

---

# 71. Finding ≠ Incident

可：

```text
security finding
```

无 Incident。

Critical可由 backend policy创建 Incident。

---

# 72. Accepted Risk

如果支持：

必须：

```text
Human
reason
owner
expiry/review date
```

---

# 73. No Permanent “Ignore”

---

# 74. Dependency Security

只 deep-link：

```text
Supply Chain / Release evidence
```

14K不重复 12N/14J完整 UI。

---

# 75. `/governance/credentials`

职责：

```text
CredentialProfile + SecretRef metadata governance
```

---

# 76. Credential Page Must Be Metadata-Only

必须永久显示：

```text
Secret values are never displayed in QSP.
```

---

# 77. CredentialProfile

```text
CredentialProfileView
├── credentialProfileId
├── providerType
├── purpose
├── environment
├── accountRef
├── secretRef
├── status
├── validationState
├── permissionsSummary
├── createdAt
├── rotatedAt nullable
├── expiresAt nullable
├── lastValidatedAt nullable
└── revision
```

---

# 78. Provider Types

至少：

```text
ENVIRONMENT
FILE_MOUNT
EXTERNAL_PROVIDER
```

---

# 79. No DATABASE_SECRET

12B明确：

```text
plaintext secret
must not live in PostgreSQL
```

---

# 80. SecretRef View

```text
SecretRefView
├── providerType
├── referenceIdMasked
├── secretPurpose
├── environment
├── versionRef nullable
├── status
└── metadataHash
```

---

# 81. No SecretMaterial Field

DTO中：

```text
must not exist
```

---

# 82. Credential Status

至少：

```text
ACTIVE
ROTATION_DUE
EXPIRED
REVOKED
INVALID
UNKNOWN
```

---

# 83. Validation State

```text
VALID
INVALID
NOT_VALIDATED
INDETERMINATE
```

---

# 84. Validation ≠ Reveal

验证可以：

```text
test credential through backend safe provider-specific validation
```

不能：

```text
return secret
```

---

# 85. Credential Scope

至少：

```text
environment
account
purpose
exchange/environment type
```

---

# 86. TESTNET / LIVE Isolation

必须明确：

```text
TESTNET
≠ LIVE
```

---

# 87. LIVE Credential

页面必须高可见：

```text
PRODUCTION / LIVE credential profile
```

---

# 88. Cross-Environment Reuse

默认：

```text
forbidden
```

---

# 89. Credential Permissions Summary

例如 Exchange key：

```text
read
spot trade
withdrawal
```

---

# 90. Withdrawal Permission

如果不需要：

应被：

```text
disallowed / security finding
```

按 12B政策。

---

# 91. No Raw Exchange Permission Discovery In Browser

Backend provider adapter返回 safe summary。

---

# 92. Credential Detail

Sections：

```text
Identity
Purpose
Environment
Account Binding
SecretRef Metadata
Validation
Allowed Capabilities
Rotation
Expiry
Security Findings
Usage References
Audit
```

---

# 93. Usage References

可显示：

```text
Exchange gateway profile
Reconciliation
Market private stream
Live execution
```

仅 safe refs。

---

# 94. Credential Rotation

正式链：

```text
New Secret provisioned out-of-band / provider
→ new SecretRef version
→ validation
→ CredentialProfile rotation request
→ approval if required
→ activation
→ old credential deactivation/revocation
→ verification
→ audit
```

---

# 95. Browser Does Not Receive New Secret

---

# 96. Rotation Request

```text
CredentialRotationRequest
├── credentialProfileId
├── newSecretRef
├── expectedRevision
├── validationEvidence
├── reason
└── requestHash
```

---

# 97. New SecretRef

必须 already exist via approved provider mechanism。

---

# 98. No Secret Text Field

---

# 99. Rotation Approval

production-sensitive：

```text
Human
```

---

# 100. Rotation Does Not Enable Live

---

# 101. Rotation May Affect Readiness

新 credential：

```text
validation/reconciliation/readiness
```

需重新收敛。

---

# 102. Revocation

typed action：

```text
Revoke CredentialProfile
```

---

# 103. Revoke ≠ Delete Metadata

---

# 104. Revocation Is Potentially Restrictive

可以阻止新 side effects。

不自动：

```text
cancel all
liquidate
```

---

# 105. Credential Expiry

UI提醒：

```text
expiresAt
rotationDueAt
```

---

# 106. No Secret Expiry Guess

backend authority。

---

# 107. Secret Provider Health

显示：

```text
AVAILABLE
DEGRADED
UNAVAILABLE
UNKNOWN
```

不暴露 provider auth details。

---

# 108. Secret Lease

如果 backend使用 bounded `SecretLease`：

UI不展示 secret lease内容。

最多安全 operational metadata：

```text
lease activity count
last provider access health
```

除非 12B正式允许。

---

# 109. No SecretLease Admin UI

---

# 110. `/governance/audit`

职责：

```text
immutable structured Audit Event explorer
```

---

# 111. Audit Event

```text
AuditEventView
├── auditEventId
├── eventType
├── occurredAt
├── recordedAt
├── actorSnapshot
├── initiatorActorSnapshot nullable
├── action
├── targetType
├── targetId
├── environment
├── outcome
├── permissionCode nullable
├── reasonCode nullable
├── requestId nullable
├── correlationId nullable
├── idempotencyKeyHash nullable
├── subjectRevisionBefore nullable
├── subjectRevisionAfter nullable
├── metadata
└── eventHash
```

---

# 112. AuditActorSnapshot

```text
AuditActorSnapshotView
├── actorType
├── principalId nullable
├── issuer nullable
├── subject nullable
├── displayNameSnapshot nullable
├── roleCodesSnapshot
├── permissionCodesSnapshotOrRelevantSubset
├── delegationRef nullable
└── snapshotHash
```

---

# 113. Historical Snapshot

必须显示：

```text
at time of action
```

而不是当前用户资料。

---

# 114. Current Principal Link

可额外链接当前 principal，

但必须标：

```text
Current identity state
```

与 snapshot分开。

---

# 115. Audit Outcome

至少：

```text
SUCCEEDED
DENIED
FAILED
ACCEPTED
INDETERMINATE
```

---

# 116. Denied Actions

必须可搜索。

---

# 117. Why Denials Matter

尤其：

```text
AI production-boundary denial
permission denial
stale revision denial
security policy denial
```

属于重要 evidence。

---

# 118. Audit Event Is Immutable

UI不存在：

```text
Edit
Delete
Correct
```

---

# 119. Correction

如果确实需要纠正 metadata：

使用：

```text
append-only correction/supersession event
```

不修改原事件。

---

# 120. Audit Search Filters

至少：

```text
time range
actor type
principal
action
target type
target ID
environment
outcome
permission
correlation ID
request ID
event type
```

---

# 121. Time Range Required For Broad Search

防止：

```text
full table scan
```

---

# 122. Cursor Pagination

必须。

---

# 123. No Giant Audit Export

导出：

```text
bounded
asynchronous if large
permissioned
```

---

# 124. Audit Export

如果支持：

必须包含：

```text
export query
time range
generatedAt
actor
hash/manifest
redaction policy
```

---

# 125. Audit Export ≠ Secret Dump

---

# 126. Metadata Redaction

Audit metadata必须：

```text
typed allowlist
```

而不是任意 request body。

---

# 127. No Raw HTTP Body In Audit

默认禁止。

---

# 128. No Authorization Header

绝不。

---

# 129. No SecretRef Material Resolution In Audit

---

# 130. Audit Detail

Route：

```text
/governance/audit/:auditEventId
```

Sections：

```text
Event Identity
Action
Outcome
Actor Snapshot
Initiator Actor
Permission / Capability
Target
Before / After Revision
Reason
Request / Correlation
Related Incident
Related Change / Release
Related Strategy / Trading Entity
Metadata
Integrity Hash
```

---

# 131. Related Resources

支持 deep-link：

```text
Release
Deployment
Config Change
Go-Live Approval
Risk Action
Order
Position
StrategyVersion
Promotion
AI Session
Research Program
Incident
CredentialProfile
Access Review
```

---

# 132. Audit Timeline vs Domain Timeline

Audit是：

```text
cross-cutting governance evidence
```

Domain timeline仍保持业务语义。

二者互链，不合并成一个假 timeline。

---

# 133. Audit Integrity

可显示：

```text
eventHash
chainHash if formal implementation has it
verificationState
```

---

# 134. Verification State

```text
VERIFIED
NOT_VERIFIED
FAILED
INDETERMINATE
```

---

# 135. No Frontend Hash Re-Authority

Frontend可本地显示/复制，

正式验证结果来自 backend。

---

# 136. Security Events

Security overview可以复用 Audit Event子集：

```text
AUTHENTICATION_FAILURE
AUTHORIZATION_DENIED
ACTOR_CEILING_DENIED
CREDENTIAL_INVALID
CREDENTIAL_ROTATED
CREDENTIAL_REVOKED
SECRET_PROVIDER_FAILURE
CSP_VIOLATION_SUMMARY
SUSPICIOUS_REQUEST
```

---

# 137. Security Event ≠ Audit Event Type Universality

所有 security governance动作有 Audit，

但 operational security telemetry可以有独立 event store / observability source。

---

# 138. Authentication Failures

不要泄露：

```text
whether specific private principal exists
```

给无权限用户。

---

# 139. Brute Force / Suspicious Activity

如有 detector：

可形成：

```text
SecurityFinding / Incident
```

14K只展示 authoritative结果。

---

# 140. Delegation

如 12A支持：

```text
DelegationView
├── delegationId
├── initiatorPrincipalId
├── effectiveActorType
├── scope
├── permissionCeiling
├── createdAt
├── expiresAt
└── state
```

---

# 141. Delegation Is Bounded

必须：

```text
scope + expiry + ceiling
```

---

# 142. No Generic “Act As”

UI禁止：

```text
Impersonate user
```

V1。

---

# 143. Automation Identity

Automation detail可显示：

```text
automation code
scope
capability ceiling
last run
```

不显示 secret token。

---

# 144. SERVICE Identity

同理：

```text
service code
scope
credentials metadata
```

---

# 145. AI_SESSION Identity

不作为 durable Human principal。

Session actor可在 Audit里追溯：

```text
AI_SESSION + initiator Human
```

---

# 146. Permission Evaluation

推荐 backend DTO：

```text
PermissionEvaluationView
├── permissionCode
├── allowed
├── actorType
├── scope
├── sourceRoles
├── actorCeilingApplied
├── denialReasonCodes
└── evaluatedAt
```

---

# 147. UI Permission Debug

只对：

```text
AUDITOR / authorized admin
```

显示。

---

# 148. No Policy Simulation That Grants Permission

只读解释。

---

# 149. Access Review UX

列表：

```text
Review
Type
Scope
State
Owner
Due At
Findings
Critical Findings
```

---

# 150. Review Detail

Sections：

```text
Scope
Subjects
Findings
Role Assignments
Permission Deltas
Actor Ceiling Conflicts
Human Decisions
Applied Mutations
Evidence
Audit
```

---

# 151. Dormant Principal

定义由 backend policy。

Frontend不自行：

```text
lastSeen > 90 days
```

判断。

---

# 152. Security Posture Current State

建议 backend composition：

```text
SecurityGovernanceOverviewView
```

聚合：

```text
auth mode
OIDC provider
TLS
CSP
CSRF
credential health
secret provider health
critical findings
access review overdue
security incidents
```

---

# 153. No Single Security Score

禁止：

```text
Security Score 87/100
```

---

# 154. Why

安全问题：

```text
critical finding
```

不能被平均分掩盖。

---

# 155. Credential Capability DTO

```text
CredentialCapabilities
├── canValidate
├── canRequestRotation
├── canApproveRotation
├── canRevoke
├── blockers
├── expectedRevision
└── capabilityHash
```

---

# 156. RoleAssignment Capability DTO

```text
RoleAssignmentCapabilities
├── canGrant
├── canRevoke
├── canReduceScope
├── blockers
├── expectedRevision
└── capabilityHash
```

---

# 157. AccessReview Capability DTO

```text
AccessReviewCapabilities
├── canStart
├── canDecide
├── canComplete
├── blockers
└── revision
```

---

# 158. Backend Authority

所有 mutation buttons：

```text
permission + capability
```

双重 UX判定。

Backend最终授权。

---

# 159. API — Identity

建议：

```http
GET /api/v1/governance/identity
GET /api/v1/governance/identity/{principalId}
GET /api/v1/governance/identity/{principalId}/role-assignments
GET /api/v1/governance/identity/{principalId}/permissions
GET /api/v1/governance/identity/{principalId}/audit
```

Mutation按 formal 12A commands：

```http
POST /api/v1/governance/identity/{principalId}/disable-requests
POST /api/v1/governance/identity/{principalId}/session-revocation-requests
```

仅 formal capability存在时。

---

# 160. API — Roles

```http
GET  /api/v1/governance/roles
GET  /api/v1/governance/permissions
POST /api/v1/governance/role-assignments
POST /api/v1/governance/role-assignments/{assignmentId}/revocation-requests
```

---

# 161. No Generic Role PATCH

禁止：

```http
PATCH /roles/{roleCode}
```

V1。

---

# 162. API — Access Reviews

```http
GET  /api/v1/governance/access-reviews
GET  /api/v1/governance/access-reviews/{accessReviewId}
GET  /api/v1/governance/access-reviews/{accessReviewId}/findings
POST /api/v1/governance/access-reviews
POST /api/v1/governance/access-reviews/{id}/decisions
POST /api/v1/governance/access-reviews/{id}/completion-requests
```

---

# 163. API — Security

```http
GET /api/v1/governance/security
GET /api/v1/governance/security/findings
GET /api/v1/governance/security/events
```

---

# 164. API — Credentials

```http
GET  /api/v1/governance/credentials
GET  /api/v1/governance/credentials/{credentialProfileId}
GET  /api/v1/governance/credentials/{credentialProfileId}/capabilities
POST /api/v1/governance/credentials/{credentialProfileId}/validation-requests
POST /api/v1/governance/credentials/{credentialProfileId}/rotation-requests
POST /api/v1/governance/credentials/{credentialProfileId}/revocation-requests
```

---

# 165. No Secret Reveal Endpoint

明确不存在：

```text
GET /credentials/{id}/secret
GET /secrets/{id}
POST /credentials/reveal
POST /credentials/export
```

---

# 166. No Raw Secret Mutation Endpoint

例如：

```text
PUT /credentials/{id}
{ apiKey, secret }
```

禁止。

---

# 167. API — Audit

```http
GET /api/v1/governance/audit
GET /api/v1/governance/audit/{auditEventId}
```

Export若实现：

```http
POST /api/v1/governance/audit/export-requests
```

生成受控异步 artifact。

---

# 168. Audit GET Is Read-Only

---

# 169. Page Load Is Read-Only

所有 Governance GET：

```text
must not grant roles
must not revoke sessions
must not rotate credentials
must not validate credential through external side effect unless explicit command
must not create access review
must not modify audit
```

---

# 170. Idempotency

以下 mutation：

```text
role grant
role revoke
principal disable
session revoke
access review decision
credential validate request
credential rotation request
credential revoke
audit export
```

必须使用：

```text
Idempotency-Key
```

如 command天然适用。

---

# 171. Optimistic Concurrency

使用：

```text
expectedRevision
If-Match
```

防 stale admin mutation。

---

# 172. Unknown Outcome

网络超时：

```text
query authoritative assignment / credential / review state
```

不盲目重发新命令。

---

# 173. Security Headers

Console必须继续遵：

```text
CSP
HSTS
X-Content-Type-Options
Referrer-Policy
Frame protection
```

以 12B正式配置。

---

# 174. CORS

仅允许正式 origin。

---

# 175. CSRF

若 browser cookie/session auth适用：

必须启用符合 12B规则的保护。

---

# 176. Token Storage

OIDC token处理遵 security architecture。

禁止：

```text
localStorage long-lived production access token
```

若正式 auth实现采用 BFF/session cookie则继续。

---

# 177. Open Redirect

所有：

```text
returnTo
redirect
```

必须内部 route allowlist。

---

# 178. SSRF

Security / Credential UI不得接受：

```text
arbitrary provider URL
arbitrary callback URL
```

绕过后台 registry。

---

# 179. Secret in URL

严格禁止。

---

# 180. Sensitive Data In Browser State

禁止：

```text
SecretMaterial
raw access token
raw refresh token
session cookie
private key
```

---

# 181. Clipboard

允许复制：

```text
principalId
auditEventId
credentialProfileId
SecretRef masked/ref ID
hashes
```

禁止复制：

```text
secret material
```

---

# 182. Audit Search URL

可把非敏感 filters放 query：

```text
actorType
outcome
targetType
time range
```

不能放：

```text
tokens
secret refs with sensitive raw values
```

---

# 183. SSE

可能事件：

```text
PrincipalChanged
RoleAssignmentChanged
AccessReviewChanged
SecurityFindingChanged
CredentialProfileChanged
CredentialValidationChanged
AuditEventAppended
PermissionProjectionChanged
```

复用正式 event。

---

# 184. Audit SSE

可：

```text
notify new event available
```

不建议把全量 audit payload通过 SSE广播。

---

# 185. Permission Change

当前用户自己的 permission projection变化：

必须：

```text
refresh SessionContext
re-evaluate routes
close/disable mutation surfaces
```

---

# 186. Open Dialog Permission Revocation

如果 Role在 dialog打开时被撤销：

提交：

```text
backend DENY
```

UI显示 authorization changed。

---

# 187. Credential Revocation Event

应刷新：

```text
Credential page
Security Overview
Live Readiness if dependency
```

但：

```text
UI does not decide restriction
```

---

# 188. SSE Disconnect

显示：

```text
Governance updates may be stale
```

production-sensitive mutation前：

```text
REST refresh capability/revision
```

---

# 189. Offline

所有 Governance mutations：

```text
disabled
```

---

# 190. Frontend Structure

建议：

```text
unm/src/pages/governance/
├── IdentityPage.vue
├── IdentityDetailPage.vue
├── RolesPage.vue
├── PermissionsPage.vue
├── AccessReviewsPage.vue
├── AccessReviewDetailPage.vue
├── SecurityPage.vue
├── CredentialsPage.vue
├── CredentialDetailPage.vue
├── AuditPage.vue
├── AuditDetailPage.vue
├── components/
│   ├── PrincipalStateBadge.vue
│   ├── ActorTypeBadge.vue
│   ├── RoleAssignmentTable.vue
│   ├── EffectivePermissionTable.vue
│   ├── ActorCeilingPanel.vue
│   ├── DelegationPanel.vue
│   ├── AccessReviewStateBadge.vue
│   ├── AccessReviewFindingTable.vue
│   ├── SecurityPosturePanel.vue
│   ├── SecurityFindingTable.vue
│   ├── CredentialProfileTable.vue
│   ├── CredentialStateBadge.vue
│   ├── CredentialScopePanel.vue
│   ├── CredentialValidationPanel.vue
│   ├── CredentialRotationPanel.vue
│   ├── SecretBoundaryBanner.vue
│   ├── AuditEventTable.vue
│   ├── AuditActorSnapshotPanel.vue
│   ├── AuditOutcomeBadge.vue
│   ├── AuditRelations.vue
│   └── GovernanceCapabilityPanel.vue
├── governance.api.ts
├── governance.types.ts
├── governance.adapters.ts
├── governance.events.ts
└── governance.spec.ts
```

---

# 191. Shared Security Components

至少复用/新增：

```text
QspPermissionGate
QspCapabilityGate
QspSecretBoundaryBanner
QspActorBadge
QspAuditActorSnapshot
```

---

# 192. QspPermissionGate

只能：

```text
UX visibility
```

不能成为 security boundary。

---

# 193. QspCapabilityGate

根据 backend capability：

```text
enabled / read-only / hidden
```

---

# 194. Read-Only ≠ Hidden

有 read权限、无 mutate权限：

应保留查看。

---

# 195. SecretBoundaryBanner

Credential页面固定：

```text
QSP never displays credential secret values.
```

---

# 196. Identity Detail UX

顶部必须显示：

```text
Actor Type
Principal Status
Issuer
Subject
Role count
Production access?
Actor ceiling
```

---

# 197. “Production Access?”

不是单一 boolean authority。

可以显示：

```text
Production-sensitive permissions present
```

并列出具体 permission。

---

# 198. No “Super Admin” Badge

---

# 199. Role Assignment Dialog

必须显示：

```text
Principal
Actor Type
Role
Scope
Environment
Validity
Actor Ceiling
Reason
```

---

# 200. Human-Only Permission Conflict

例如给 SERVICE分配 Human-only role：

backend拒绝。

UI可以提前提示：

```text
incompatible actor type
```

---

# 201. Access Review UX

必须显示：

```text
policy-generated finding
```

与：

```text
Human decision
```

分开。

---

# 202. No Automatic “Fix All Access”

---

# 203. Security Overview

不得生成：

```text
single security score
```

使用独立 status cards：

```text
Auth
TLS
CSP
Credential Health
Secret Provider
Findings
Access Reviews
Incidents
```

---

# 204. Credential List Columns

至少：

```text
Credential Profile
Purpose
Environment
Account
Provider
Status
Validation
Expires At
Last Rotated
Rotation Due
Security Findings
```

---

# 205. Credential Secret Column

不存在。

---

# 206. Credential Validation Action

按钮：

```text
Request Credential Validation
```

而不是：

```text
Test API Key
```

---

# 207. Why

避免暗示：

```text
browser receives key and tries exchange
```

---

# 208. Rotation Action

按钮：

```text
Request Credential Rotation
```

要求：

```text
new SecretRef
```

不是 raw secret。

---

# 209. Revoke Action

高风险：

```text
Revoke Credential Profile
```

---

# 210. Revocation Confirmation

显示：

```text
Environment
Account
Purpose
Dependent Components
Current Live State
Readiness Impact
Expected Result
```

---

# 211. No Auto-Live Disable Assumption

如果 backend policy自动收紧安全：

显示结果。

Frontend不自行组合：

```text
Revoke + Disable Live
```

---

# 212. Audit List Columns

至少：

```text
Time
Actor Type
Actor
Action
Target
Environment
Outcome
Permission
Correlation
```

---

# 213. Actor Snapshot Badge

如果 principal当前状态变了：

Audit仍显示：

```text
Historical Actor Snapshot
```

---

# 214. Initiator

Automation/AI场景显示：

```text
Effective: AI_SESSION
Initiator: Human A
```

---

# 215. No “Human A executed production action” Misattribution

如果 effectiveActor是 AI_SESSION：

必须显示 AI_SESSION。

---

# 216. Audit Denial UX

DENIED：

显示：

```text
permission / ceiling / policy reason
```

只展示安全可公开 reason。

---

# 217. Correlation Navigation

可以：

```text
find events with same correlationId
```

---

# 218. Request ID

用于 support/debug。

---

# 219. Idempotency Key

只显示：

```text
hash / fingerprint
```

不显示用户提交原值，如 policy要求。

---

# 220. Audit Metadata

必须 typed。

---

# 221. No Arbitrary JSON Dump As Default

高级 raw view：

仅 safe sanitized structured payload。

---

# 222. Performance — Identity

Principal / roles通常较小，

仍使用 server-side pagination。

---

# 223. Performance — Audit

必须：

```text
time-bounded indexed search
cursor pagination
```

---

# 224. Audit Index Expectations

至少：

```text
audit_event(occurred_at, audit_event_id)
audit_event(actor_type, occurred_at)
audit_event(principal_id, occurred_at)
audit_event(action, occurred_at)
audit_event(target_type, target_id, occurred_at)
audit_event(correlation_id, occurred_at)
audit_event(outcome, occurred_at)
```

按正式 schema。

---

# 225. Identity Index Expectations

至少：

```text
principal(issuer, subject) UNIQUE
role_assignment(principal_id, state)
role_assignment(role_code, state)
access_review(state, due_at)
credential_profile(environment, status)
credential_profile(account_ref, status)
security_finding(state, severity)
```

---

# 226. Operation IDs

12J建议：

```text
governance.identity.list
governance.identity.detail
governance.roles.list
governance.permissions.list
governance.access-reviews.list
governance.access-reviews.detail
governance.security.current
governance.security.findings
governance.credentials.list
governance.credentials.detail
governance.audit.list
governance.audit.detail
```

---

# 227. Workload Classes

当前安全治理：

```text
OPERATIONAL
```

大范围 Audit export：

```text
MAINTENANCE / OPERATIONAL_LOW
```

按 12J catalog。

---

# 228. Audit Export Must Not Starve Live

---

# 229. Redis

仅 cache。

---

# 230. No Permission Authority In Redis

PostgreSQL / authoritative identity service为真相。

---

# 231. Cache Stale Permission

Backend authorization不能因为 Redis旧缓存：

```text
grant excessive access
```

安全敏感路径必须：

```text
bounded TTL / revision / authoritative check
```

按 12A实现。

---

# 232. Secret Provider Failure

Credential page显示：

```text
provider unavailable
```

但不把 secret material fallback到 DB。

---

# 233. No Emergency Plaintext Secret Field

---

# 234. Security Headers Tests

必须有：

```text
CSP
HSTS
X-Content-Type-Options
Referrer-Policy
Frame policy
```

验证。

---

# 235. CORS Tests

非法 origin：

```text
rejected
```

---

# 236. CSRF Tests

适用 command：

```text
protected
```

---

# 237. Open Redirect Tests

恶意外部 return URL：

```text
rejected
```

---

# 238. SSRF Tests

任意 provider URL：

```text
rejected
```

---

# 239. XSS Tests

Principal display name / AI text / audit text：

```text
escaped / sanitized
```

---

# 240. Backend Tests — Identity

至少：

```text
issuer+subject unique identity
email change same principal
different issuer same subject different principal
different subject same email different principal
DEV_STATIC production startup fail
principal disabled
```

---

# 241. Backend Tests — RBAC

覆盖：

```text
role assignment
role revoke
scope
expiry
permission resolution
actor ceiling
SYSTEM_ADMIN no wildcard
```

---

# 242. Human-Only Tests

AI_SESSION / AUTOMATION / SERVICE：

不能执行：

```text
Promotion approval
Go-Live approval
Restriction release
other Human-only production actions
```

---

# 243. Frontend Hidden Button Test

即使手动调用 API：

```text
backend denies
```

---

# 244. Permission Revocation Test

Session中途撤权：

下一次敏感 command：

```text
denied
```

---

# 245. Audit Snapshot Test

Role变更后：

旧 audit actor snapshot：

```text
unchanged
```

---

# 246. Effective / Initiator Test

Human启动AI Session：

```text
effectiveActor = AI_SESSION
initiatorActor = HUMAN
```

---

# 247. Automation Test

Scheduler触发 job：

```text
effectiveActor = SYSTEM/AUTOMATION
```

按正式模型。

---

# 248. Access Review Tests

覆盖：

```text
periodic review
stale assignment
expired assignment
actor ceiling conflict
decision
applied revocation
```

---

# 249. Security Finding Tests

覆盖：

```text
OPEN
RECOVERED
RESOLVED
ACCEPTED_RISK
expiry
incident link
```

---

# 250. Backend Tests — Credentials

至少：

```text
CredentialProfile creation metadata
SecretRef validation
TESTNET/LIVE separation
environment/account binding
VALID/INVALID
rotation
revocation
expiry
provider unavailable
```

---

# 251. No Secret Persistence Test

扫描：

```text
PostgreSQL
Redis
logs
audit
events
metrics
traces
frontend JSON
```

不得出现 known test SecretMaterial。

---

# 252. No Secret DTO Test

API schema中不得：

```text
secret
apiSecret
privateKey
accessToken
refreshToken
```

作为 credential governance response字段。

---

# 253. Rotation Test

```text
new SecretRef
→ validate
→ rotate
→ revision increases
→ old ref inactive
→ no plaintext returned
```

---

# 254. Cross-Environment Credential Test

TESTNET SecretRef绑定 LIVE profile：

```text
denied
```

---

# 255. Revocation Test

撤销后：

```text
historical metadata/audit retained
```

---

# 256. Audit Backend Tests

覆盖：

```text
SUCCEEDED
DENIED
FAILED
ACCEPTED
INDETERMINATE
actor snapshot
initiator
target
revision before/after
correlation
event hash
```

---

# 257. Audit Immutability Test

```text
UPDATE / DELETE
```

应用层无能力。

数据库级策略如实现应额外验证。

---

# 258. Audit Redaction Test

不能记录：

```text
Authorization header
Cookie
SecretMaterial
OIDC token
raw credential
```

---

# 259. Audit Search Tests

覆盖：

```text
time range
actor
action
target
outcome
correlation
cursor
```

---

# 260. Audit Broad Search Guard

超大无界 query：

```text
rejected / bounded
```

---

# 261. GET Read-Only Tests

所有 governance GET：

```text
no role mutation
no credential validation
no rotation
no session revoke
no external secret provider side effect
```

---

# 262. Idempotency Tests

覆盖：

```text
role assignment
role revocation
principal disable
credential rotation
credential revoke
access review decision
audit export
```

---

# 263. Concurrency Tests

stale revision：

```text
409
```

---

# 264. Permission Tests

至少：

```text
VIEWER
AUDITOR
RESEARCHER
RESEARCH_ADMIN
STRATEGY_GOVERNOR
TRADING_OPERATOR
LIVE_ADMIN
SYSTEM_ADMIN
AI_SESSION
AUTOMATION
SERVICE
```

---

# 265. PostgreSQL Testcontainers

覆盖：

```text
issuer+subject uniqueness
role assignment lifecycle
audit search indexes
credential metadata
access review queries
security finding queries
```

---

# 266. No H2

---

# 267. Redis Loss Test

身份/权限/audit/credential metadata correctness不变。

---

# 268. Frontend Unit Tests — Identity

覆盖：

```text
issuer+subject display
email not identity
actor type
status
roles
permissions
```

---

# 269. Frontend Unit Tests — RBAC

覆盖：

```text
read-only
hidden navigation
direct permission denial
actor ceiling
SYSTEM_ADMIN no wildcard wording
```

---

# 270. Frontend Unit Tests — Credentials

覆盖：

```text
metadata-only
no secret column
LIVE badge
TESTNET badge
rotation due
validation
revoked
provider unavailable
```

---

# 271. Secret Render Test

Known secret fixture：

```text
must not appear in rendered DOM
```

---

# 272. Clipboard Test

无 secret reveal/copy action。

---

# 273. Frontend Unit Tests — Audit

覆盖：

```text
actor snapshot
initiator/effective
outcome
denial
target
correlation
historical/current principal separation
```

---

# 274. Frontend Unit Tests — Access Review

覆盖：

```text
findings
Human decision
actor ceiling conflict
no auto fix-all
```

---

# 275. Frontend Unit Tests — Security

覆盖：

```text
Auth mode
TLS
CSP
Credential Health
Findings
no security score
```

---

# 276. SSE Tests

覆盖：

```text
PrincipalChanged
RoleAssignmentChanged
CredentialProfileChanged
SecurityFindingChanged
AuditEventAppended
PermissionProjectionChanged
duplicate
out-of-order
disconnect
resync
```

---

# 277. Permission Self-Change SSE

当前用户权限被撤销：

```text
route/action refresh
```

---

# 278. Accessibility Tests

必须覆盖：

```text
actor type text
role state text
credential status text
security finding text
audit outcome text
table keyboard
dialog focus
```

---

# 279. Playwright Scenarios

至少：

```text
E2E-UI-IDENTITY-OIDC-001
E2E-UI-RBAC-ROLE-ASSIGNMENT-001
E2E-UI-RBAC-ACTOR-CEILING-001
E2E-UI-RBAC-PERMISSION-REVOCATION-001
E2E-UI-ACCESS-REVIEW-001
E2E-UI-SECURITY-POSTURE-001
E2E-UI-CREDENTIAL-METADATA-ONLY-001
E2E-UI-CREDENTIAL-ROTATION-001
E2E-UI-CREDENTIAL-ENVIRONMENT-ISOLATION-001
E2E-UI-AUDIT-ACTOR-SNAPSHOT-001
E2E-UI-AUDIT-DENIED-ACTION-001
E2E-UI-GOVERNANCE-PERMISSION-001
E2E-UI-GOVERNANCE-SSE-RESYNC-001
```

---

# 280. E2E — OIDC Identity

```text
issuer=A
subject=123
email=old@example
→ principal P1

email changes
→ same P1
```

另：

```text
issuer=B
subject=123
→ different principal
```

---

# 281. E2E — Role Assignment

```text
Human principal
→ grant RESEARCHER
→ permissions update
→ navigation refresh
→ audit event
```

---

# 282. E2E — Actor Ceiling

```text
AI_SESSION
→ attempted LIVE_ADMIN role assignment / capability
→ Human-only production command still DENIED
→ audit actor ceiling reason
```

---

# 283. E2E — Permission Revocation

```text
operator opens mutation page
→ role revoked in another session
→ submit
→ backend DENY
→ UI refreshes permissions
```

---

# 284. E2E — Access Review

```text
production access review
→ stale assignment finding
→ Human decides REVOKE
→ typed revocation
→ assignment REVOKED
→ audit
```

---

# 285. E2E — Security Posture

```text
OIDC healthy
TLS enforced
CSP valid
secret provider healthy
one security finding OPEN
→ page does not collapse to one green score
```

---

# 286. E2E — Credential Metadata Only

```text
credential profile exists
→ UI displays SecretRef metadata/status
→ known fixture secret absent from DOM/network response/audit
```

---

# 287. E2E — Credential Rotation

```text
new provider SecretRef prepared
→ request validation
→ VALID
→ Human rotation request
→ profile revision increases
→ old SecretRef inactive
→ no plaintext secret visible
```

---

# 288. E2E — Environment Isolation

```text
TESTNET credential
→ attempted LIVE binding
→ denied
→ audit
```

---

# 289. E2E — Audit Actor Snapshot

```text
Human has LIVE_ADMIN
→ performs governed action
→ role later revoked
→ old Audit Actor Snapshot still shows execution-time snapshot
→ current principal shows new state separately
```

---

# 290. E2E — Denied Action

```text
AI_SESSION attempts production action
→ DENIED
→ no production side effect
→ Audit event searchable
→ initiator/effective actor visible
```

---

# 291. E2E — Governance Permission

```text
AUDIT_READ only
→ audit visible
→ roles/credentials mutation unavailable
→ direct API mutation denied
```

---

# 292. E2E — SSE Resync

```text
current principal permission changes during SSE disconnect
→ reconnect
→ resync
→ routes/actions reevaluated
→ stale privileged action unavailable
```

---

# 293. Traceability Requirements

13C 至少新增：

```text
QSP-14K-REQ-001 principal identity must be keyed by issuer + subject rather than email/display name
QSP-14K-REQ-002 navigation/button visibility must not be treated as backend authorization
QSP-14K-REQ-003 SYSTEM_ADMIN must not become wildcard business-governance authority
QSP-14K-REQ-004 AI_SESSION/AUTOMATION actor ceilings must prevent Human-only production authority even if roles are misassigned
QSP-14K-REQ-005 effectiveActor and initiatorActor must remain distinct and auditable
QSP-14K-REQ-006 historical AuditActorSnapshot must remain immutable after current role/identity changes
QSP-14K-REQ-007 SecretMaterial must never be rendered, returned by governance APIs, stored in browser state, logs, audit, Redis or PostgreSQL
QSP-14K-REQ-008 CredentialProfile and SecretRef metadata must remain distinct from credential secret values
QSP-14K-REQ-009 TESTNET and LIVE credentials must not be cross-bound
QSP-14K-REQ-010 credential rotation must consume a pre-existing governed SecretRef and must not accept raw secret material from the browser
QSP-14K-REQ-011 audit events must be append-only and must not support edit/delete semantics
QSP-14K-REQ-012 denied sensitive actions must remain searchable audit evidence
QSP-14K-REQ-013 access-review recommendations must not automatically mutate access without governed typed commands
QSP-14K-REQ-014 page load/read-only inspection must not trigger role, session, credential, secret-provider or audit mutation
QSP-14K-REQ-015 security-sensitive mutations must be typed, permissioned, revision-bound, idempotent where applicable and audited
QSP-14K-REQ-016 DEV_STATIC authentication must be impossible in Production startup/runtime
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
REQ-014
REQ-015
REQ-016
```

Q1：

```text
REQ-013
```

---

# 294. Required Documentation

Codex必须生成：

```text
docs/frontend/IDENTITY-GOVERNANCE.md
docs/frontend/RBAC-GOVERNANCE.md
docs/frontend/ACTOR-AND-DELEGATION-SEMANTICS.md
docs/frontend/CREDENTIAL-GOVERNANCE.md
docs/frontend/SECRET-BOUNDARY-UX.md
docs/frontend/AUDIT-EXPLORER.md
docs/frontend/ACCESS-REVIEW-UX.md
docs/frontend/SECURITY-POSTURE-UX.md
```

---

# 295. `IDENTITY-GOVERNANCE.md`

至少：

```text
issuer+subject
principal
actor type
OIDC metadata
session metadata
disable/revoke semantics
```

---

# 296. `RBAC-GOVERNANCE.md`

至少：

```text
roles
permissions
assignments
scope
expiry
SYSTEM_ADMIN no wildcard
frontend vs backend authorization
```

---

# 297. `ACTOR-AND-DELEGATION-SEMANTICS.md`

至少：

```text
HUMAN
SYSTEM
AUTOMATION
AI_SESSION
SERVICE
initiator
effective actor
ceilings
delegation
```

---

# 298. `CREDENTIAL-GOVERNANCE.md`

至少：

```text
CredentialProfile
SecretRef
scope
TESTNET/LIVE
validation
rotation
revocation
expiry
```

---

# 299. `SECRET-BOUNDARY-UX.md`

至少：

```text
no reveal
no copy
no browser storage
no logs/audit
no raw secret API
```

---

# 300. `AUDIT-EXPLORER.md`

至少：

```text
immutable events
actor snapshots
search
denials
correlation
redaction
exports
```

---

# 301. `ACCESS-REVIEW-UX.md`

至少：

```text
reviews
findings
decisions
typed access mutation
no auto fix-all
```

---

# 302. `SECURITY-POSTURE-UX.md`

至少：

```text
OIDC
TLS
CSP
CORS
CSRF
credential health
findings
incidents
no aggregate score
```

---

# 303. Implementation Tasks

## Task 1 — Principal Read Models

实现 identity list/detail。

## Task 2 — Role / Permission Catalog

read-only canonical catalog。

## Task 3 — Role Assignment Governance

grant/revoke/scope/expiry。

## Task 4 — Actor Ceiling Projection

Human/System/Automation/AI boundaries。

## Task 5 — Access Review

list/detail/findings/decisions。

## Task 6 — Security Overview

OIDC/TLS/CSP/CORS/CSRF/findings。

## Task 7 — Credential Catalog

metadata only。

## Task 8 — Credential Detail

scope/validation/rotation/revocation。

## Task 9 — Secret Boundary

DTO/UI/log/audit guarantees。

## Task 10 — Audit Explorer

search/detail/actor snapshot/denials。

## Task 11 — Audit Redaction

typed metadata allowlist。

## Task 12 — Cross Links

Incident/Release/Trading/Strategy/AI/Config。

## Task 13 — Capability DTOs

identity/access/credential/review。

## Task 14 — SSE

permission/credential/security/audit updates。

## Task 15 — Idempotency / Concurrency

12I-compatible。

## Task 16 — Security Headers / Web Hardening

12B-compatible。

## Task 17 — Permissions

backend + frontend UX filtering。

## Task 18 — Performance

audit bounded queries/indexes。

## Task 19 — Accessibility

states/tables/dialogs。

## Task 20 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 21 — Traceability

13C requirements/scenarios。

## Task 22 — Documentation

生成第 294 节文件。

---

# 304. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /governance/identity
- /governance/identity/:id
- /governance/roles
- /governance/permissions
- /governance/access-reviews
- /governance/security
- /governance/credentials
- /governance/credentials/:id
- /governance/audit
- /governance/audit/:id

Identity:
- key:
- issuer:
- subject:
- email semantics:
- actor types:
- principal states:
- OIDC:
- DEV_STATIC production guard:
- sessions:

RBAC:
- roles:
- permissions:
- assignments:
- scopes:
- expiry:
- SYSTEM_ADMIN no wildcard:
- frontend navigation:
- backend authorization:

Actors:
- effectiveActor:
- initiatorActor:
- delegation:
- actor ceilings:
- Human-only actions:
- AI_SESSION:
- AUTOMATION:
- SERVICE:

Access Reviews:
- types:
- findings:
- decisions:
- applied mutations:
- no auto fix-all:

Security:
- auth mode:
- OIDC provider:
- TLS:
- CSP:
- CORS:
- CSRF:
- security findings:
- incidents:
- no single score:

Credentials:
- CredentialProfile:
- SecretRef:
- metadata only:
- TESTNET/LIVE:
- environment:
- account:
- validation:
- rotation:
- revocation:
- expiry:
- provider health:
- no SecretMaterial:

Audit:
- append-only:
- ActorSnapshot:
- initiator:
- outcome:
- denials:
- target:
- before/after revision:
- correlation:
- request:
- event hash:
- search:
- export:
- redaction:

Capabilities:
- role assignment:
- access review:
- credential:
- blockers:
- revisions:

Idempotency:
- keys:
- unknown outcome:

Concurrency:
- expectedRevision:
- stale handling:

SSE:
- events:
- permission refresh:
- duplicate:
- out-of-order:
- resync:

Security Hardening:
- no token in URL:
- no secret in browser storage:
- no secret in logs/audit:
- CSP:
- CORS:
- CSRF:
- open redirect:
- SSRF:
- XSS:

Performance:
- operation IDs:
- indexes:
- pagination:
- audit bounds:

Accessibility:
- actor:
- role:
- credential:
- finding:
- audit:
- dialogs:

Traceability:
- QSP-14K requirements:
- E2E scenarios:

Documentation:
- IDENTITY-GOVERNANCE.md
- RBAC-GOVERNANCE.md
- ACTOR-AND-DELEGATION-SEMANTICS.md
- CREDENTIAL-GOVERNANCE.md
- SECRET-BOUNDARY-UX.md
- AUDIT-EXPLORER.md
- ACCESS-REVIEW-UX.md
- SECURITY-POSTURE-UX.md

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
- custom role builder
- complex ABAC
- SCIM
- generic impersonation
- secret vault UI
- secret reveal/copy
- SIEM replacement
- full session management suite

TODO:
- ...

Blockers:
- ...
```

---

# 305. Acceptance Criteria

必须满足：

1. Identity ≠ email。
2. Identity ≠ display name。
3. Principal ≠ Actor。
4. Principal ≠ Session。
5. Role ≠ Permission。
6. Role Assignment ≠ authorization。
7. UI Role ≠ backend permission。
8. navigation visibility ≠ authorization。
9. hidden button ≠ security boundary。
10. SYSTEM_ADMIN ≠ wildcard business permission。
11. Human ≠ SYSTEM/AUTOMATION/AI_SESSION。
12. effectiveActor ≠ initiatorActor。
13. delegation ≠ impersonation。
14. authentication ≠ authorization。
15. authorization ≠ approval。
16. permission ≠ capability。
17. capability ≠ success。
18. OIDC token ≠ QSP user record。
19. session ≠ identity。
20. role removed ≠ audit rewritten。
21. AuditActorSnapshot ≠ current principal。
22. Audit ≠ log。
23. Audit ≠ incident。
24. SecretRef ≠ SecretMaterial。
25. CredentialProfile ≠ secret value。
26. rotation ≠ reveal。
27. TESTNET ≠ LIVE credential。
28. provider ≠ DB secret table。
29. backend authorizes every protected request。
30. frontend not sole authorization。
31. no role-name-only authorization。
32. backend permission/capability projection完成。
33. no client actor selection。
34. no client effectiveActor selection。
35. no SYSTEM_ADMIN wildcard escalation。
36. no SecretMaterial render。
37. no SecretMaterial browser storage。
38. no secret URL。
39. no reveal control。
40. no secret copy。
41. no secret logs。
42. no secret exports。
43. no secret generic config。
44. no audit edit。
45. no audit delete。
46. historical actor snapshot immutable。
47. Human approval not inferred from AI/Automation。
48. Human-only governance enforced。
49. actor ceilings enforced。
50. fail-closed unknown identity/permission。
51. credential environment/account scope enforced。
52. TESTNET/LIVE isolation完成。
53. no plaintext persistence完成。
54. credential audit safe完成。
55. security mutations typed/audited完成。
56. routes完成。
57. canonical roles完成。
58. actor types完成。
59. Identity page完成。
60. issuer+subject key完成。
61. email profile-only完成。
62. OIDC metadata safe完成。
63. no token display完成。
64. session metadata safe完成。
65. principal disable semantics完成。
66. no hard delete完成。
67. roles page完成。
68. code-defined role catalog完成。
69. RoleAssignment完成。
70. assignment scope/expiry完成。
71. actor ceiling conflict UI完成。
72. SYSTEM_ADMIN wording完成。
73. Permission catalog完成。
74. effective permission projection完成。
75. no arbitrary permission creation。
76. Access Review完成。
77. findings完成。
78. recommendation ≠ auto mutation完成。
79. typed review decision完成。
80. no fix-all access完成。
81. Security Overview完成。
82. auth mode完成。
83. DEV_STATIC production guard完成。
84. TLS/CSP/CORS/CSRF状态完成。
85. security findings完成。
86. no security score完成。
87. Credential page metadata-only完成。
88. CredentialProfile完成。
89. SecretRef完成。
90. no SecretMaterial DTO完成。
91. credential states完成。
92. validation states完成。
93. validation ≠ reveal完成。
94. environment/account scope完成。
95. LIVE high-visibility完成。
96. cross-environment reuse denied。
97. permission summary完成。
98. withdrawal policy surfacing完成。
99. rotation flow完成。
100. no raw secret field完成。
101. rotation Human governance完成。
102. rotation no Live enable完成。
103. readiness impact完成。
104. revocation semantics完成。
105. secret provider health完成。
106. no SecretLease admin UI。
107. Audit Explorer完成。
108. AuditEvent model完成。
109. AuditActorSnapshot完成。
110. historical/current identity distinction完成。
111. audit outcomes完成。
112. denied actions searchable完成。
113. append-only correction semantics完成。
114. filters完成。
115. time-bounded broad search完成。
116. cursor pagination完成。
117. bounded export完成。
118. typed metadata redaction完成。
119. no raw HTTP body audit。
120. no authorization header audit。
121. Audit Detail完成。
122. resource deep-links完成。
123. Audit vs domain timeline分离完成。
124. audit integrity state完成。
125. security event projection完成。
126. delegation bounded完成。
127. no generic impersonation。
128. automation/service metadata safe完成。
129. AI_SESSION audit semantics完成。
130. capability DTOs完成。
131. APIs完成。
132. no generic role PATCH。
133. no secret reveal endpoint。
134. no raw secret mutation endpoint。
135. Audit GET read-only。
136. page load read-only。
137. idempotency完成。
138. optimistic concurrency完成。
139. unknown outcome safe handling完成。
140. security headers完成。
141. CORS完成。
142. CSRF完成。
143. no unsafe token storage。
144. open redirect防护完成。
145. SSRF防护完成。
146. secret browser-state防护完成。
147. clipboard边界完成。
148. SSE完成。
149. current-user permission refresh完成。
150. dialog-open revocation安全完成。
151. credential event integration完成。
152. offline mutation disabled。
153. frontend structure完成。
154. PermissionGate仅UX完成。
155. CapabilityGate完成。
156. SecretBoundaryBanner完成。
157. no Super Admin badge。
158. role assignment dialog完成。
159. credential columns无secret。
160. request validation wording完成。
161. request rotation wording完成。
162. revoke confirmation完成。
163. no revoke+disable hidden combo。
164. audit actor/initiator display完成。
165. denial reason完成。
166. no arbitrary JSON default audit dump。
167. audit performance bounded完成。
168. indexes完成。
169. Redis non-authority完成。
170. no emergency plaintext secret fallback。
171. security header tests完成。
172. CORS/CSRF tests完成。
173. open redirect/SSRF/XSS tests完成。
174. issuer+subject backend tests完成。
175. email-change identity test完成。
176. RBAC tests完成。
177. Human-only tests完成。
178. hidden-button/backend deny test完成。
179. permission revocation test完成。
180. actor snapshot immutability test完成。
181. effective/initiator tests完成。
182. access review tests完成。
183. security finding tests完成。
184. credential backend tests完成。
185. no secret persistence tests完成。
186. no secret DTO tests完成。
187. rotation tests完成。
188. cross-environment credential tests完成。
189. revocation tests完成。
190. audit backend tests完成。
191. audit immutability tests完成。
192. audit redaction tests完成。
193. audit search tests完成。
194. broad search guard完成。
195. GET read-only tests完成。
196. idempotency tests完成。
197. concurrency tests完成。
198. permission matrix tests完成。
199. PostgreSQL Testcontainers完成。
200. no H2完成。
201. Redis loss完成。
202. frontend identity tests完成。
203. frontend RBAC tests完成。
204. frontend credential tests完成。
205. secret DOM test完成。
206. clipboard test完成。
207. frontend audit tests完成。
208. access review UI tests完成。
209. security UI tests完成。
210. SSE tests完成。
211. self-permission-change SSE test完成。
212. accessibility tests完成。
213. OIDC Identity E2E完成。
214. Role Assignment E2E完成。
215. Actor Ceiling E2E完成。
216. Permission Revocation E2E完成。
217. Access Review E2E完成。
218. Security Posture E2E完成。
219. Credential Metadata-only E2E完成。
220. Credential Rotation E2E完成。
221. Credential Environment Isolation E2E完成。
222. Audit Actor Snapshot E2E完成。
223. Audit Denied Action E2E完成。
224. Governance Permission E2E完成。
225. SSE Resync E2E完成。
226. traceability登记完成。
227. docs生成完成。
228. `mvn test`通过。
229. `mvn verify`通过。
230. frontend lint通过。
231. frontend typecheck通过。
232. frontend unit tests通过。
233. frontend build通过。
234. Playwright通过。

---

# 306. Final Constraint

Identity Governance 必须始终遵循：

```text
OIDC issuer + subject
→ Principal
→ Role Assignments
→ Permission Resolution
→ ActorContext
→ Backend Authorization
→ Capability
→ Typed Command
→ AuditActorSnapshot
→ Immutable Audit Event
```

绝不：

```text
email
→ identity key
```

绝不：

```text
frontend hidden button
→ security boundary
```

RBAC 必须始终遵循：

```text
Role
→ grouped Permissions
```

而：

```text
SYSTEM_ADMIN
≠ *
```

Actor Governance 必须始终遵循：

```text
initiatorActor
≠ effectiveActor
```

并且：

```text
AI_SESSION / AUTOMATION actor ceiling
→ cannot gain Human production authority
```

Credential Governance 必须始终遵循：

```text
Secret Provider
→ SecretRef
→ CredentialProfile
→ environment/account binding
→ validation
→ rotation/revocation
→ audit
```

绝不：

```text
browser
→ SecretMaterial
```

绝不：

```text
PostgreSQL
→ plaintext secret
```

绝不：

```text
TESTNET secret
→ LIVE credential
```

Audit 必须始终遵循：

```text
business/security action
→ execution-time ActorSnapshot
→ append-only Audit Event
→ immutable history
```

绝不：

```text
current roles changed
→ historical actor rewritten
```

绝不：

```text
DENIED action
→ disappear
```

Security Console 必须始终遵循：

```text
independent facts:
Auth
TLS
CSP
Credential Health
Secret Provider
Findings
Access Reviews
Incidents
```

而不是：

```text
Security Score = 92
→ everything safe
```

必须始终成立：

```text
Principal
= stable issuer+subject identity

Role
= permission grouping

Permission
= named authorization capability

ActorContext
= execution identity and authority context

ActorCeiling
= hard maximum authority by actor type

AuditActorSnapshot
= immutable execution-time actor evidence

CredentialProfile
= safe credential metadata and binding

SecretRef
= pointer to external secret material, never the material itself

AccessReview
= governed review of current access

SecurityFinding
= explicit security evidence requiring investigation/remediation

AuditEvent
= immutable governance evidence

Identity / Security Console
= access/security/audit governance surface, never a secret vault or privilege bypass
```

只有当 QSP 能明确回答：

```text
这个Principal为什么由issuer+subject识别，而不是email？
这个用户现在有哪些Role，它们具体授予哪些Permission？
SYSTEM_ADMIN为什么仍不能批准Promotion或Go-Live？
AI_SESSION为什么即使被错误赋予高权限Role也仍被actor ceiling挡住？
某次AI Tool Call是谁发起、又是谁实际执行的？
为什么Audit里的ActorSnapshot不会随当前Role变化？
Credential页面为什么永远看不到API Secret？
当前CredentialProfile到底属于TESTNET还是LIVE、哪个Account、什么Purpose？
Rotation为什么只接受SecretRef而不是浏览器输入的Secret文本？
这个DENIED生产操作为什么仍然能在Audit里找到？
Access Review为什么只能提出/执行受治理的权限变更，而不能一键“Fix All”？
```

QSP 才真正拥有一个可信、最小权限、可审计、不会泄露Secret或把系统管理员变成业务超级用户的 Identity / Security / Audit Governance Console。
