# QSP-15M M10 Live Safety Foundation Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M10 — Live Safety Foundation`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Primary Modules / Areas**: `account`, `portfolio`, `trading`, `strategy`, `infrastructure.security`, `infrastructure.observability`, `common.audit`, `common.integrity`, `infrastructure.integrity`  
> **Java Root Package**: `com.qsp`  
> **Primary Goal**: 在任何真实 Exchange Order submit/cancel 能力出现之前，先完成 Production Identity/RBAC、Audit Actor、Secrets/Credentials、Live Control、Operational Restrictions、Read-Only Account Reconciliation、Live Risk Limits、Clock Health、Critical Integrity Guard 与统一 Live Readiness，使 M11 的真实 Binance ExecutionGateway 从第一天起只能运行在 fail-closed 安全底座之上  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md`
> **Entry Condition**: M9 已 `ACCEPTED`；Champion lifecycle / Promotion governance 已完成，并且 Champion Switch 不会自动启用 Live  
> **Hard Dependency Rule**: `M10 ACCEPTED` **before** M11 可以加入任何真实 Exchange mutation path  
> **Hard Safety Defaults**:
> ```text
> qsp.live-trading.enabled=false
> qsp.live.execution.enabled=false
> LiveTradingControl = DISABLED
> ProductionSideEffectGuard = BLOCKED
> LiveReadiness = NOT_READY
> ```
> **Hard Safety Boundary**: M10 可以调用 Exchange **read-only** private endpoints 用于 account snapshot / reconciliation / credential validation，但不得实现或调用真实 `place order`、`cancel order`、`amend order`、withdrawal、transfer 等 mutation endpoint。  
> **Guard Naming**: persisted canonical state使用 `BLOCKED / ARMED`（沿 10F）。后续 UI 若使用“DISARMED”文案，只能作为 `BLOCKED` 的显示别名，不能创建第二套 Guard state machine。  
> **Important**: M10 的目标不是“把 Live 打开”，而是让系统在 Live 仍然不可用时就已经具备完整的身份、凭证、事实一致性、风险与 fail-closed 控制基础。

---

# 1. Objective

M10 正式建立：

```text
Authenticated Human / System Identity
→ ActorContext
→ explicit RBAC
→ Actor-Type Ceiling
→ immutable AuditActorSnapshot

SecretRef / CredentialProfile
→ bounded SecretLease
→ read-only authenticated Exchange access

Market Facts
+ Account Facts
+ Reconciliation
+ Champion
+ Symbol Rules
+ ClockHealth
+ LiveRiskSnapshot
+ OperationalIntegritySnapshot
+ CredentialHealth
+ OperationalRestrictions
+ LiveTradingControl
+ ExecutionChannelReadiness
→ LiveReadinessSnapshot

Live action request
→ LivePermissionService
→ TradeEligibility
→ LiveRiskGuard
→ ProductionSideEffectGuard
→ final execution boundary contract
```

但在 M10：

```text
final execution boundary
→ MUST STOP BEFORE real Exchange mutation
```

即：

```text
M10 builds every safety gate
but no real trading side-effect capability exists
```

---

# 2. Why M10 Must Precede M11

错误顺序：

```text
implement real Binance order submit
→ later add auth
→ later add risk
→ later add reconciliation
→ later add kill switch
```

会制造危险阶段：

```text
real side effect exists
while safety authority is incomplete
```

正确顺序：

```text
M9 Champion Governance
→ M10 Live Safety Foundation
→ M11 Controlled Live Execution
```

M10 Exit 必须证明：

```text
if M11 adapter were connected tomorrow,
all decisions required to block unsafe submission
already exist as authoritative contracts
```

---

# 3. Fundamental Separations

必须永久成立：

```text
Authentication
≠ Authorization

Authorization
≠ Business Gate

Permission
≠ Readiness

Role
≠ Permission

Actor
≠ PrincipalAccount

Initiator
≠ Effective Actor

SecretRef
≠ Secret Value

CredentialProfile
≠ Credential Material

Credential Health
≠ Trading Readiness

Exchange Account
≠ Human Account

Exchange Balance
≠ QSP Portfolio

Exchange Asset
≠ QSP Position

Account Snapshot
≠ Reconciliation

Reconciliation
≠ Recovery

Reconciliation CONSISTENT
≠ Live Enabled

Champion
≠ Live Ready

Champion
≠ Live Enabled

LiveTradingControl ENABLED
≠ LiveReadiness READY

LiveReadiness READY
≠ Side Effect Allowed Forever

RiskPolicy ACTIVE
≠ Live Ready

Risk Snapshot READY
≠ Operational Safety

OperationalRestriction
≠ LiveTradingControl

OperationalRestriction RECOVERED
≠ Cleared

Incident RESOLVED
≠ Restriction CLEARED

Restriction CLEARED
≠ Guard ARMED

Guard ARMED
≠ Live ENABLED

Guard ARMED
≠ Order Submitted

Clock HEALTHY
≠ Go-Live Approval

Integrity PASS
≠ Go-Live Approval

Risk Breach
≠ Stop-Loss Signal

Kill Switch
≠ Liquidation

EXIT_ONLY
≠ Force Sell

DISABLED
≠ Exchange Has No Open Order

Account Quarantine
≠ Rewrite Exchange Truth

Readiness Snapshot
≠ Lock

Frontend Button Visibility
≠ Authorization

Redis
≠ Authorization Authority

Redis
≠ Financial Authority

Metric
≠ Business State

No Alert
≠ Safe To Trade
```

---

# 4. M10 Scope

M10 实现以下安全能力：

```text
Production Authentication
Production OIDC
DEV_STATIC local development mode
production startup authentication guard

PrincipalAccount
PrincipalIdentity
ActorContext
Initiator / Effective Actor
DelegationContext
RoleCatalogVersion
RoleAssignment
PermissionCode
Actor-Type Ceiling
AuthorizationPort
AuditActorSnapshot
SecurityAuditEvent

SecretRef
SecretProvider
SecretLease
CredentialProfile
CredentialHealth
Credential environment separation
Credential rotation / suspend / revoke metadata workflow
SensitiveValueRedactor
Actuator / HTTP / TLS hardening

ExchangeAccountRef
ExchangeAccountBinding
read-only ExchangeAccountGateway
Account Snapshot
Account Baseline
ReconciliationRun
ReconciliationFinding
ReconciliationResult
external activity detection
UNKNOWN-awareness contract
balance adequacy
typed local repair/recovery handoff

LiveTradingControl
OperationalSafetyOverlay
OperationalRestrictionCause
Kill Switch
Re-Arm
Maintenance restrictions
LivePermissionService
ProcessLocalEmergencyGate
ProductionSideEffectGuard foundation

ClockHealth
Exchange/DB time observation
clock safety restriction integration

LiveRiskPolicy
LiveRiskSnapshot
LiveRiskGuard
RiskAdmissionReservation
daily counters
HWM / drawdown
risk breach
Capital Protection restriction

IntegrityRuleCatalog
startup / online critical scans
IntegrityFinding
OperationalIntegritySnapshot
critical safety integration
typed repair/recovery handoff

LiveReadinessSnapshot
LivePreflightEvaluation
readiness aggregation
freshness expiry
startup state
reason codes

direct safety detector hooks
metrics / logs / health
tests
```

---

# 5. M10 Explicit Non-Goals

M10 不实现：

```text
Binance order placement
Binance order cancel
Binance order amendment
LiveExecutionGateway
private user-data WebSocket final execution implementation
exchange Order recovery implementation for may-have-sent new M11 orders
actual UNKNOWN order creation from submit timeout
real Fill ingestion from private order stream
real managed-order emergency cancellation
Go-Live Approval
ProductionReadinessReview full workflow
Production release activation
automatic Live enable
automatic Guard arm
automatic liquidation
panic sell all
manual mark Fill
manual mark Position closed
multi-account routing
margin/futures/leverage
AI risk control
AI Live approval
AI credential access
full vendor-specific APM/SLO platform
generic integrity SQL DSL
self-healing financial database
```

---

# 6. M10 Work Units

正式：

```text
M10-W01 Identity / OIDC / Actor Context
M10-W02 RBAC / Actor-Type Ceiling / Audit Actor
M10-W03 Secrets / Credential / Security Hardening
M10-W04 Exchange Account Read Boundary / Reconciliation
M10-W05 Live Trading Control / Operational Restrictions / Kill Switch
M10-W06 Production Side-Effect Guard Foundation
M10-W07 Clock Health / Time Safety
M10-W08 Live Risk Limits / Capital Protection
M10-W09 Critical Operational Integrity
M10-W10 Unified Live Readiness / Preflight
M10-W11 Direct Safety Detection / Observability Hooks
M10-W12 Cross-Capability Recovery / Restart / Acceptance
M10-EXIT-B01 Milestone Exit Review
```

---

# 7. Recommended Batch Plan

```text
M10-W01-B01 Principal / AuthenticationMode / OIDC
M10-W01-B02 ActorContext / Initiator / Effective Actor
M10-W01-B03 HTTP / Async Context Propagation

M10-W02-B01 Permission / Role Catalog
M10-W02-B02 Actor-Type Ceiling
M10-W02-B03 Role Assignment / AuditActorSnapshot / SecurityAudit

M10-W03-B01 SecretRef / SecretProvider / SecretLease
M10-W03-B02 CredentialProfile / Binance Environment Binding
M10-W03-B03 Credential Health / Rotation / Revocation
M10-W03-B04 Redaction / TLS / Actuator / HTTP Hardening

M10-W04-B01 ExchangeAccount Domain / Binding
M10-W04-B02 Read-Only Binance Account Gateway
M10-W04-B03 Reconciliation Runner / Findings
M10-W04-B04 Balance / External Activity / Result / Repair Handoff

M10-W05-B01 LiveTradingControl
M10-W05-B02 OperationalRestrictionCause / Overlay
M10-W05-B03 Kill Switch / Re-Arm / Revision / Maintenance
M10-W05-B04 Effective LivePermissionService

M10-W06-B01 ProductionSideEffectGuard Domain
M10-W06-B02 Process-Local Emergency Gate
M10-W06-B03 Final Side-Effect Guard Contract / No-Arm Production Boundary

M10-W07-B01 QspClock Architecture Enforcement
M10-W07-B02 Exchange / DB Time Observation
M10-W07-B03 ClockHealth / Restriction Integration

M10-W08-B01 LiveRiskPolicy / Version / Hash / Activation
M10-W08-B02 LiveRiskSnapshot / HWM / Daily Counters
M10-W08-B03 Risk Guard / Atomic Reservation
M10-W08-B04 Breach / Capital Protection

M10-W09-B01 Integrity Rule Catalog / Scan Framework
M10-W09-B02 Financial / Trading / Risk Critical Rules
M10-W09-B03 Startup Guard / Finding / Restriction Integration
M10-W09-B04 Repairability / Reconciliation Handoff

M10-W10-B01 LiveReadiness Inputs / Aggregator
M10-W10-B02 LivePreflight
M10-W10-B03 Freshness / Startup / Re-evaluation

M10-W11-B01 Direct OperationalSafetyDetector
M10-W11-B02 Metrics / Logs / Health
M10-W11-B03 Incident / Restriction Evidence Link

M10-W12-B01 Restart Recovery
M10-W12-B02 Cross-Gate Integration
M10-W12-B03 Safety Acceptance / No-Mutation Proof

M10-EXIT-B01
```

---

# 8. Risk Classification

```text
W01 = R3
W02 = R3
W03 = R3
W04 = R3
W05 = R3
W06 = R3
W07 = R3
W08 = R3
W09 = R3
W10 = R3
W11 = R3
W12 = R3
EXIT = R3
```

原因：

```text
M10 defects may not place orders yet,
but M11 will trust these controls before real money side effects.
```

---

# 9. Package / Ownership

推荐：

```text
com.qsp.common.audit
com.qsp.common.security
com.qsp.common.integrity

com.qsp.infrastructure.security
com.qsp.infrastructure.observability
com.qsp.infrastructure.integrity
com.qsp.infrastructure.time

com.qsp.account
com.qsp.portfolio
com.qsp.trading
```

不得新建：

```text
security microservice
risk microservice
reconciliation microservice
```

---

# 10. M10-W01 — Authentication Mode

正式：

```text
OIDC
DEV_STATIC
```

---

# 11. Production Authentication

production profile：

```text
OIDC required
```

如果：

```text
authenticationMode = DEV_STATIC
```

生产：

```text
startup FAIL
```

---

# 12. DEV_STATIC

只用于：

```text
local developer
test
acceptance fixture
```

必须有：

```text
profile guard
startup validator
```

---

# 13. No Client-Provided Identity

禁止信任：

```text
X-User
X-Role
X-Actor-Type
request body actorId
```

作为认证事实。

---

# 14. Principal Identity

OIDC稳定key：

```text
issuer + subject
```

不是：

```text
email
display name
preferred_username
```

---

# 15. PrincipalAccount

至少：

```text
principalAccountId
issuer
subject
displayName
email nullable
status
firstSeenAt
lastAuthenticatedAt
rowVersion
```

---

# 16. Rename Safety

Human改名/email变化：

```text
historical AuditActorSnapshot unchanged
```

---

# 17. Principal Status

至少：

```text
ACTIVE
SUSPENDED
DISABLED
```

非ACTIVE：

```text
authorization fail closed
```

---

# 18. ActorType

统一使用：

```text
HUMAN
SYSTEM
AUTOMATION
AI_SESSION
SERVICE
ANONYMOUS
```

---

# 19. ActorRef

至少：

```text
actorId
actorType
principalAccountId nullable
displayNameSnapshot nullable
```

---

# 20. ActorContext

至少：

```text
effectiveActor
initiatorActor
delegationContext nullable
roleCatalogVersion
roles
permissions
correlationId
causationId nullable
authenticatedAt nullable
```

---

# 21. Initiator vs Effective

例如：

```text
Human starts bounded research automation
```

保存：

```text
initiator = HUMAN
effective = AUTOMATION
```

Automation仍不能因为initiator是Human就获得：

```text
LIVE_ENABLE
```

---

# 22. Delegation

必须：

```text
explicit
scope-bounded
permission-intersection
expiry-bounded
```

Delegation不能扩大：

```text
initiator ceiling
effective actor ceiling
```

---

# 23. HTTP Context

Spring Security完成认证后：

```text
build ActorContext
→ application layer
```

业务模块不依赖：

```text
SecurityContextHolder
Jwt
OAuth2User
```

框架类型。

---

# 24. Async Context

后台task/event：

不能依赖：

```text
ThreadLocal magically propagates
```

必须传：

```text
ActorContext snapshot/ref
```

---

# 25. Authentication Outage

OIDC不可用：

```text
new interactive login may fail
```

但不能：

```text
corrupt existing durable Live state
clear restrictions
rewrite actor audit
```

---

# 26. M10-W02 — PermissionCode

最小显式权限单位。

至少支持：

```text
MARKET_READ
PORTFOLIO_READ
STRATEGY_READ
TRADING_READ
RESEARCH_READ
SYSTEM_STATUS_READ

IDENTITY_READ
ROLE_ASSIGN
ROLE_REVOKE
SECURITY_AUDIT_READ

PROMOTION_REQUEST_CREATE
PROMOTION_APPROVE
PROMOTION_EXECUTE

LIVE_STATUS_READ
LIVE_DISABLE
LIVE_ENABLE
PRODUCTION_GUARD_ARM
PRODUCTION_GUARD_DISARM
KILL_SWITCH_CLEAR
TRADING_RECONCILIATION_TRIGGER
ORDER_RECONCILIATION_TRIGGER

RISK_POLICY_READ
RISK_POLICY_ACTIVATE
RISK_BREACH_ACKNOWLEDGE

CREDENTIAL_READ_METADATA
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE

INTEGRITY_READ
INTEGRITY_SCAN_TRIGGER
INTEGRITY_REPAIR_APPROVE
```

---

# 27. Role Catalog

V1：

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

# 28. No Wildcard Role

禁止：

```text
SYSTEM_ADMIN = *
```

---

# 29. SYSTEM_ADMIN

系统管理权限不自动等于：

```text
Live Admin
Strategy Governor
Research Admin
```

Human需要额外business role。

---

# 30. RoleCatalogVersion

至少：

```text
catalogVersion
roleDefinitions
permissionDefinitions
actorTypeCeilings
catalogHash
immutable
```

---

# 31. Unknown Role

```text
grant nothing
```

---

# 32. Unknown Permission

```text
DENY
```

---

# 33. Authorization Evaluation

推荐顺序：

```text
authenticated?
→ principal ACTIVE?
→ role catalog resolvable?
→ permission granted?
→ actor-type ceiling allows?
→ delegation scope allows?
→ HUMAN_ONLY requirement?
→ business gate later
```

---

# 34. Authorization Is Fail-Closed

任何：

```text
missing role
unknown catalog
corrupt assignment
unresolvable actor
```

→ DENY。

---

# 35. Actor-Type Ceiling

独立于role mapping。

---

# 36. HUMAN Ceiling

可按角色拥有：

```text
research
promotion
risk
live
security admin
```

---

# 37. AI_SESSION Ceiling

永远禁止：

```text
PROMOTION_APPROVE
PROMOTION_EXECUTE
LIVE_ENABLE
LIVE_DISABLE
PRODUCTION_GUARD_ARM
PRODUCTION_GUARD_DISARM
RISK_POLICY_ACTIVATE
KILL_SWITCH_CLEAR
ROLE_ASSIGN
ROLE_REVOKE
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE
INTEGRITY_REPAIR_APPROVE
```

---

# 38. AUTOMATION Ceiling

可研究。

永远禁止production governance mutation。

---

# 39. SYSTEM Ceiling

只执行：

```text
registered system capabilities
```

不是superuser。

允许自动：

```text
startup safety reset
freshness expiry
risk snapshot refresh
clock sampling
integrity scan
reconciliation schedule
restriction increase
```

不允许：

```text
LIVE_ENABLE
GUARD_ARM
KILL_SWITCH_CLEAR
RISK_POLICY_ACTIVATE
credential mutation
```

---

# 40. SERVICE Ceiling

默认：

```text
read / explicitly scoped integration
```

production governance：

```text
DENY
```

---

# 41. ANONYMOUS

最多公开：

```text
minimal liveness
```

按配置。

---

# 42. Human-Only Actions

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
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE
```

---

# 43. Risk-Reducing Permission

`LIVE_DISABLE` 可授予：

```text
TRADING_OPERATOR
LIVE_ADMIN
```

仍要求：

```text
HUMAN
```

---

# 44. AuditActorSnapshot

每个production-sensitive action持久化immutable：

```text
auditActorSnapshotId
effectiveActor
initiatorActor
delegation
principal identity key
display metadata snapshot
roleCatalogVersion
roles
permissions
authorizationDecisionRef
capturedAt
snapshotHash
```

---

# 45. Audit Snapshot Is Historical

后续：

```text
role revoked
user renamed
catalog updated
```

不改旧snapshot。

---

# 46. SecurityAuditEvent

至少记录：

```text
authentication success/failure
authorization deny
role grant/revoke
sensitive action allow/deny/success/fail
```

---

# 47. M10-W03 — SecretRef

业务层只持有：

```text
SecretRef
CredentialProfileRef
```

---

# 48. Secret Plaintext Prohibition

绝不进入：

```text
PostgreSQL
Redis
application logs
audit logs
events
metrics
trace attributes
exception messages
frontend
AI prompt
Research Context
Research Memory
toString()
debug hash dump
```

---

# 49. SecretProvider

port：

```text
resolve(SecretRef, SecretAccessContext)
→ SecretLease
```

---

# 50. No Generic Business getSecret

business module不可：

```text
secretProvider.getSecret("...") as String
```

---

# 51. SecretLease

必须：

```text
bounded lifetime
AutoCloseable
purpose-bound
consumer-bound
safe toString
best-effort zeroization
```

---

# 52. Provider Types

V1至少：

```text
ENVIRONMENT
FILE_MOUNT
EXTERNAL_SECRET_STORE SPI
```

禁止：

```text
DATABASE_SECRET_PROVIDER
REDIS_SECRET_PROVIDER
```

---

# 53. CredentialProfile

至少：

```text
credentialProfileId
name
credentialType
status
capabilities
secretRefs
environment
providerMetadata
activeVersionRef
rowVersion
profileHash
```

---

# 54. CredentialType

至少：

```text
BINANCE_SPOT_API
OIDC_CLIENT
POSTGRES
REDIS
APPLICATION_SESSION
AI_PROVIDER_API
```

---

# 55. CredentialStatus

```text
DRAFT
ACTIVE
ROTATING
SUSPENDED
REVOKED
FAILED
```

---

# 56. DRAFT

不可用于authenticated operation。

---

# 57. ACTIVE

adapter可按purpose使用。

仍不等于：

```text
business authorized
Live ready
```

---

# 58. SUSPENDED

阻止新authenticated operation。

---

# 59. REVOKED

永久阻止QSP未来使用。

---

# 60. FAILED

不能自动回ACTIVE。

---

# 61. Credential Capability

例如：

```text
MARKET_READ
ACCOUNT_READ
ORDER_SUBMIT
ORDER_CANCEL
AI_INFERENCE
OIDC_CLIENT_LOGIN
DATABASE_CONNECT
REDIS_CONNECT
```

---

# 62. Capability Is Metadata

不能仅因为profile写：

```text
ORDER_SUBMIT
```

就认为远端Exchange真实授权一定如此。

---

# 63. BinanceCredentialProfile

至少：

```text
credentialProfileId
apiKeyRef
apiSecretRef
expectedPermissions
accountEnvironment
status
profileHash
```

---

# 64. API Key Is Secret

API key本身也按：

```text
secret material
```

处理。

---

# 65. Environment

```text
TESTNET
LIVE
```

---

# 66. Hard Environment Isolation

禁止：

```text
TESTNET credential → LIVE adapter
LIVE credential → TESTNET adapter
```

---

# 67. Exchange Account Binding

Account只保存：

```text
credentialProfileId
```

不保存secret。

---

# 68. M10 Credential Scope

M10 read-only Binance account adapter只要求：

```text
ACCOUNT_READ
```

M10不得调用：

```text
ORDER_SUBMIT
ORDER_CANCEL
```

即使credential profile具有这些capabilities。

---

# 69. Least Privilege

建议M10 acceptance使用：

```text
read-only / trading-disabled test credential where provider supports
```

---

# 70. CredentialHealth

至少：

```text
status
credentialProfileId
environment
resolvable
formatValid
remoteAuthValid nullable
observedPermissions
observedAt
validUntil
reasonCodes
healthHash
```

---

# 71. Health Does Not Reveal Secret

---

# 72. Credential Rotation

lifecycle：

```text
ACTIVE(old)
→ ROTATING
→ validate new version
→ atomic metadata activation
→ invalidate secret cache
→ ACTIVE(new)
→ external old credential revoke confirmation
```

---

# 73. Rotation Human-Only

```text
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE
```

HUMAN-only。

---

# 74. No Blind Activate

new secret未经：

```text
resolve
format
environment/account
remote auth where supported
```

验证，不可ACTIVE。

---

# 75. Rotation Does Not Cross Long Network Transaction

remote validation在DB事务外。

metadata active-version switch短事务。

---

# 76. Redaction

统一：

```text
SensitiveValueRedactor
```

至少覆盖：

```text
Authorization header
Cookie / Set-Cookie
API keys
secret query params
credential exception content
HTTP client logs
Spring config dumps
```

---

# 77. Actuator Hardening

production不得公开：

```text
/env
/configprops raw sensitive
heap dump
thread dump unrestricted
```

详细health也要授权。

---

# 78. TLS

Production outbound：

```text
HTTPS/WSS
certificate verification ON
hostname verification ON
bounded connect/read timeout
```

禁止：

```text
trustAllCertificates=true
disableHostnameVerification=true
```

---

# 79. M10-W04 — ExchangeAccountRef

至少：

```text
exchangeAccountRef
exchange
environment
accountLabel
credentialProfileId
ownershipMode
status
```

---

# 80. AccountOwnershipMode

V1需明确。

推荐：

```text
DEDICATED_QSP_ACCOUNT
MIXED_EXTERNAL_ACTIVITY_DETECTED_NOT_ALLOWED
```

如果10B已有canonical enum，服从10B。

---

# 81. Exchange Account ≠ Portfolio

交易所额外USDT：

```text
unallocated exchange balance
```

绝不自动：

```text
Portfolio.availableCapital += excess
```

---

# 82. Existing External Base Asset ≠ Position

交易所已有BTC：

不自动创建QSP Position。

---

# 83. ExchangeAccountGateway

M10只读port至少：

```java
ExchangeAccountSnapshot fetchAccountSnapshot(...);

List<ExchangeOpenOrderObservation> fetchOpenOrders(...);

Optional<ExchangeOrderObservation> findOrderByClientOrderId(...);

ExchangeTradePage fetchTrades(...);
```

---

# 84. M10 No Mutation Methods

M10 gateway interface/adapter不得暴露：

```text
placeOrder
cancelOrder
cancelAll
transfer
withdraw
```

如果未来共享SDK存在这些方法：

M10 adapter必须通过wrapper让application无法访问。

---

# 85. Binance DTO Boundary

domain/application不出现Binance DTO。

---

# 86. Account Snapshot

至少：

```text
accountSnapshotId
exchangeAccountRef
balances
tradingAllowed
observedPermissions
observedAt
validUntil
snapshotHash
```

---

# 87. Account Data Readiness

至少可表达：

```text
INITIALIZING
READY
STALE
AUTH_FAILED
UNAVAILABLE
```

---

# 88. Baseline Snapshot

首次Live准备前需要：

```text
AccountBaselineSnapshot
```

用于明确：

```text
QSP managed assets
unallocated funds
external orders/trades
```

---

# 89. ReconciliationRun

至少：

```text
reconciliationRunId
accountRef
trigger
status
startedAt
observationBoundary
accountSnapshotId
localRevisionVector
findings
result
completedAt nullable
resultHash
```

---

# 90. Reconciliation Status

至少：

```text
NOT_STARTED
RUNNING
CONSISTENT
INCONSISTENT
FAILED
STALE
```

如10B canonical更细，服从10B。

---

# 91. One Active Run Per Account

同account最多：

```text
one active reconciliation
```

different accounts可并行。

---

# 92. Reconciliation Is Observation

不：

```text
place order
cancel order
invent Fill
adopt external Position
```

---

# 93. Reconciliation Findings

至少覆盖：

```text
PREEXISTING_OPEN_ORDER
EXTERNAL_OPEN_ORDER_DETECTED
EXTERNAL_TRADE_DETECTED
ORPHAN_QSP_EXCHANGE_ORDER
LOCAL_ORDER_MISSING_ON_EXCHANGE
UNKNOWN_ORDER_FOUND
ORDER_STATUS_MISMATCH
ORDER_FILLED_WITH_MISSING_FILL_DETAILS
MISSING_LOCAL_FILL
DUPLICATE_EXCHANGE_FILL
FILL_FEE_MISMATCH
MANAGED_ASSET_SHORTFALL
UNALLOCATED_EXCHANGE_BALANCE
PORTFOLIO_QUOTE_COVERAGE_SHORTFALL
POSITION_BASE_COVERAGE_SHORTFALL
SYMBOL_RULES_UNAVAILABLE
LOCAL_STATE_CHANGED_DURING_VERIFY
```

M10尚无M11 live Orders时，相关finding framework仍先实现。

---

# 94. External Activity

任何未归属QSP：

```text
open order
trade
asset movement evidence
```

不能自动采用。

---

# 95. External Activity Safety

根据severity/policy：

```text
ENTRY_BLOCK
or
ACCOUNT_QUARANTINE
```

---

# 96. Balance Shortfall

不能：

```text
shrink Position
```

以匹配Exchange。

---

# 97. Balance Excess

不能：

```text
grow Position
grow Portfolio
```

---

# 98. Repair Boundary

允许typed：

```text
trigger reconciliation
import authoritative observed Fill when formal recovery path permits
release definitely unused reservation after authoritative proof
rebuild derived projection
```

禁止：

```text
invent Fill
edit Fill
change Position owner
set Portfolio = exchange balance
```

---

# 99. Reconciliation Freshness

结果必须：

```text
validUntil
```

过期：

```text
STALE
```

---

# 100. Reconciliation RUNNING

new entry：

```text
blocked
```

---

# 101. Reconciliation INCONSISTENT

new entry：

```text
blocked
```

可能：

```text
ACCOUNT_QUARANTINE
```

---

# 102. Existing Risk-Reducing Exit

不能因为new-entry readiness规则机械一刀切。

由：

```text
LiveReadiness.allowRiskReducingExit
+ OperationalOverlay
+ Position/Account safety
```

共同决定。

---

# 103. M10-W05 — LiveTradingControl

正式唯一状态：

```text
DISABLED
EXIT_ONLY
ENABLED
```

---

# 104. Global Capability

配置：

```text
qsp.live-trading.enabled=false
```

M10默认false。

---

# 105. Execution Capability

配置：

```text
qsp.live.execution.enabled=false
```

M10默认false。

---

# 106. Effective Base Mode

```text
if qsp.live-trading.enabled == false:
    effectiveBaseMode = DISABLED
else:
    effectiveBaseMode = persisted mode
```

---

# 107. Persisted Initial Mode

```text
DISABLED
```

---

# 108. ENABLED Meaning

仅：

```text
operator intent allows normal Live path
```

不表示：

```text
readiness ready
guard armed
execution adapter available
```

---

# 109. EXIT_ONLY

```text
OPEN_POSITION blocked
safe CLOSE_POSITION may continue
```

---

# 110. DISABLED

```text
automatic strategy-originated Exchange mutation blocked
```

但继续：

```text
market intake
account reads
reconciliation
monitoring
clock sampling
integrity scans
risk projection
```

---

# 111. Control Persistence

至少：

```text
accountBindingId
mode
controlRevision
changedByActorSnapshotId
changedAt
reasonCode
rowVersion
```

---

# 112. Control Revision

每次真实控制变更：

```text
+1
```

---

# 113. Startup

生产推荐：

```text
qsp.live-trading.reset-control-on-startup=true
```

启动：

```text
persisted intent may be reset to DISABLED
```

SYSTEM可以执行该风险降低动作并审计：

```text
STARTUP_SAFETY_RESET
```

---

# 114. Environment Degradation

可以自动：

```text
Readiness READY → NOT_READY
Overlay NONE → ENTRY_BLOCK
```

但不要偷偷：

```text
LiveTradingControl ENABLED → DISABLED
```

除非显式安全policy规定control reset。

保持：

```text
operator intent
≠ factual safety
```

---

# 115. OperationalSafetyOverlay

canonical：

```text
NONE
ENTRY_BLOCK
EXECUTION_HALT
ACCOUNT_QUARANTINE
```

---

# 116. ENTRY_BLOCK

```text
OPEN blocked
eligible CLOSE may continue
```

---

# 117. EXECUTION_HALT

```text
automatic OPEN blocked
automatic CLOSE blocked
```

但：

```text
read/reconcile/recover/monitor
```

继续。

---

# 118. ACCOUNT_QUARANTINE

所有自动Exchange mutation阻止。

只允许safe read/recovery/reconciliation/local fact processing。

---

# 119. Overlay Is Reduce-Only

不能：

```text
DISABLED → ENABLED
NOT_READY → READY
risk REJECT → ALLOW
```

---

# 120. OperationalRestrictionCause

至少：

```text
causeId
sourceType
sourceId
requestedOverlay
active
activatedAt
recoveredAt nullable
clearedAt nullable
evidenceRefs
reasonCode
causeHash
```

---

# 121. Cause Sources

至少：

```text
OPERATOR_KILL_SWITCH
MARKET_SAFETY
ACCOUNT_RECONCILIATION
RISK_LIMIT
CLOCK_HEALTH
INTEGRITY
CREDENTIAL
INCIDENT
MAINTENANCE
STARTUP_GUARD
```

---

# 122. Most Restrictive Wins

```text
effectiveOverlay
=
maxRestriction(active causes)
```

---

# 123. Clear One Cause

只清：

```text
that cause
```

不：

```text
set global NONE
```

---

# 124. Restriction Latching

默认：

```text
latched
```

condition recovered：

```text
cause may mark RECOVERED
```

但仍active/restrictive直到显式clear/re-arm。

---

# 125. Kill Switch Operator Levels

```text
BLOCK_ENTRIES
HALT_STRATEGY_EXECUTION
QUARANTINE_ACCOUNT
```

映射：

```text
ENTRY_BLOCK
EXECUTION_HALT
ACCOUNT_QUARANTINE
```

---

# 126. Restrictive Command

必须：

```text
fast
PostgreSQL durable
no Binance dependency
no AI dependency
no Market READY dependency
no reconciliation success dependency
```

---

# 127. Stale Restrictive Command

若当前已更严格：

旧command不能降低限制。

例如：

```text
current ACCOUNT_QUARANTINE
stale BLOCK_ENTRIES
→ remain ACCOUNT_QUARANTINE
```

---

# 128. Re-Arm

单独：

```text
ReArmLiveOperationsCommand
```

---

# 129. Re-Arm Requirements

至少：

```text
HUMAN
authorized
fresh readiness evidence
recovered causes identified
expected controlRevision
no stronger active cause
no blocking clock/risk/integrity/reconciliation condition
```

---

# 130. Re-Arm Is Not Enable

只清/降低允许清除的restriction。

不得：

```text
set LiveTradingControl ENABLED
arm Guard
```

---

# 131. Maintenance

V1：

```text
ENTRY_BLOCK
EXECUTION_HALT
```

planned restriction。

结束maintenance：

```text
does not auto resume
```

---

# 132. LiveAction Types

至少：

```text
OPEN_POSITION
CLOSE_POSITION
CANCEL_MANAGED_ORDER
READ_EXCHANGE_FACTS
RECOVER_ORDER
RECONCILE_ACCOUNT
PROCESS_PRIVATE_EVENT
```

M10实际执行只：

```text
READ_EXCHANGE_FACTS
RECONCILE_ACCOUNT
```

mutation action只做permission evaluation contracts/tests。

---

# 133. LivePermissionService

集中计算：

```text
EffectiveLivePermission
=
intersection(
    global capability,
    LiveTradingControl,
    OperationalSafetyOverlay,
    LiveReadiness,
    action-specific safety,
    TradeEligibility,
    LiveRisk decision,
    ProductionSideEffectGuard,
    execution-time preflight
)
```

M10 no-execution stage还必须叠加：

```text
qsp.live.execution.enabled=false
→ exchange mutation denied
```

---

# 134. No Boolean Explosion

禁止业务各处散：

```java
if (enabled && ready && !halted && riskOk && ...)
```

---

# 135. LiveActionPermission

至少：

```text
action
allowed
primaryReasonCode
contributingReasons
controlRevision
readinessSnapshotHash
riskSnapshotHash nullable
guardState
evaluatedAt
evidenceRefs
permissionHash
```

---

# 136. Permission Is Snapshot

不能拿旧结果永久用。

未来M11 side effect前必须：

```text
re-evaluate
```

---

# 137. M10-W06 — ProductionSideEffectGuard

canonical states：

```text
BLOCKED
ARMED
```

---

# 138. M10 Default

始终启动：

```text
BLOCKED
```

---

# 139. Guard Purpose

未来真实Exchange mutation最终边界：

```text
guard must be ARMED
```

否则硬拒绝。

---

# 140. Guard Is Additional Barrier

即使：

```text
ARMED
```

仍必须通过：

```text
control
overlay
readiness
eligibility
risk
execution preflight
```

---

# 141. M10 Production Arm Boundary

M10尚未实现正式：

```text
ProductionReadinessReview
GoLiveApproval
LaunchAuthorization
```

因此 M10 production profile：

```text
no command may successfully arm Guard
```

任何production ARM：

```text
GO_LIVE_AUTHORIZATION_REQUIRED
```

---

# 142. Test / Controlled Testnet

可通过显式：

```text
TestLaunchAuthorizationProvider
```

在：

```text
test / dedicated non-production profile
```

验证 `ARMED` path。

该provider生产startup必须fail。

---

# 143. Guard Blocking Command

风险降低：

```text
BlockProductionSideEffects
```

可由Human或registered SYSTEM safety action执行。

---

# 144. Restart

无论之前任何状态：

process-local effective guard先：

```text
BLOCKED
```

未来即使 durable authorization存在，也必须重新完成startup safety sequence。

---

# 145. ProcessLocalEmergencyGate

进程内只允许：

```text
open → blocked
```

的收紧方向。

进程启动默认：

```text
BLOCKED
```

---

# 146. No Process Memory Authority

durable safety facts仍在PostgreSQL。

process-local gate只是：

```text
additional fail-closed barrier
```

---

# 147. M10 Final Boundary Contract

必须提供给M11：

```java
ProductionMutationDecision check(
    ProductionMutationContext context
);
```

至少检查：

```text
process gate
global execution capability
guard
effective Live permission
latest revisions
```

M10 acceptance adapter永远：

```text
BLOCKED_BEFORE_NETWORK
```

---

# 148. No Order SDK Invocation

必须用spy证明M10：

```text
0 placeOrder
0 cancelOrder
0 transfer
0 withdraw
```

---

# 149. M10-W07 — QspClock

所有业务/application时间：

```text
QspClock
```

---

# 150. No Direct Time Calls

架构检查阻止业务代码：

```java
Instant.now()
System.currentTimeMillis()
System.nanoTime()
```

`System.nanoTime()`可只存在批准的monotonic infrastructure abstraction内部。

---

# 151. UTC

backend业务时间：

```text
Instant / UTC
```

---

# 152. Clock Sources

至少：

```text
System/JVM
Exchange
Database
```

Host NTP metadata如环境可用可追加。

---

# 153. ExchangeTimeObservation

使用：

```text
midpoint offset
round-trip
uncertainty
```

---

# 154. DatabaseClockObservation

比较：

```text
QSP before
DB now
QSP after
```

---

# 155. ClockDriftStatus

```text
UNKNOWN
HEALTHY
WARNING
UNSAFE
STALE
```

---

# 156. ClockHealth

至少：

```text
status
systemTimeObservedAt
exchangeStatus
databaseStatus
maxAbsoluteOffset
sampleAge
recentJumpDetected
reasons
evaluatedAt
healthHash
```

---

# 157. ClockHealthPolicy

阈值versioned：

```text
maxHealthyOffset
maxWarningOffset
maxUnsafeOffset
maxSampleAge
maxAcceptableRoundTrip
jumpWarningThreshold
jumpUnsafeThreshold
recoveryStableDuration
policyHash
```

---

# 158. No Hardcoded Time Drift Threshold

---

# 159. Stale

last sample曾HEALTHY但过期：

```text
STALE
```

不是HEALTHY。

---

# 160. Missing Evidence

```text
UNKNOWN
```

不是HEALTHY。

---

# 161. Clock Jump

比较：

```text
wall-clock delta
vs
monotonic elapsed
```

检测：

```text
positive
negative
```

jump后旧HEALTHY失效。

---

# 162. Clock To Live Safety

```text
UNSAFE
→ allowNewEntry=false
→ OperationalRestriction cause at least ENTRY_BLOCK
```

如timestamp safety严重，可：

```text
EXECUTION_HALT
```

按policy。

---

# 163. Clock Does Not Create SELL

---

# 164. Safe Exit

Clock UNSAFE不机械阻止所有close。

若未来execution request仍可安全签名构造：

```text
close may remain allowed
```

否则更强restriction。

---

# 165. Clock Recovery

HEALTHY恢复：

```text
cause RECOVERED
```

但不自动re-arm。

---

# 166. Clock Sampling

M10可用：

```text
bounded scheduler / existing job framework
```

queue semantic：

```text
OPERATIONAL
READ_ONLY
```

---

# 167. Timestamp Error Future Rule

M11遇到timestamp error：

不得blind resubmit mutation。

M10先建立classification contract。

---

# 168. M10-W08 — LiveRiskPolicy

必须first-class versioned immutable。

---

# 169. Risk Policy Structure

至少：

```text
LiveRiskPolicyVersion
├── portfolioRiskLimits
├── symbolRiskLimits
├── activityRiskLimits
├── lossRiskLimits
├── warningPolicy
├── version
├── policyHash
├── status
└── immutable
```

---

# 170. One ACTIVE Policy

每Live portfolio/context：

```text
one ACTIVE
```

---

# 171. Policy Lifecycle

至少：

```text
DRAFT
VALIDATED
ACTIVE
SUPERSEDED
REJECTED
```

若10E canonical不同，服从10E。

---

# 172. Policy Activation

生产：

```text
HUMAN
+ RISK_POLICY_ACTIVATE
```

---

# 173. AI Cannot Activate

---

# 174. Policy Change Classification

```text
TIGHTENING
LOOSENING
MIXED
SAME
```

---

# 175. Loosening

不能自动：

```text
clear existing Capital Protection restriction
```

---

# 176. Portfolio Limits

至少支持：

```text
maxActivePositionCount
maxPendingEntryCount
maxCapitalUtilization
minAvailableCapital
maxAggregateUnrealizedLossQuote nullable
```

---

# 177. Symbol Limits

至少：

```text
maxOpenBudgetQuote
maxSymbolExposureQuote
maxSymbolPositionCount nullable
```

---

# 178. Activity Limits

UTC day：

```text
maxDailyOpenNotionalQuote
maxDailyOpenCount nullable
```

---

# 179. Loss Limits

至少：

```text
maxDailyRealizedLossQuote
maxEquityDrawdownRate
maxAggregateUnrealizedLossQuote nullable
```

---

# 180. Daily Risk Day

固定：

```text
[00:00Z, next 00:00Z)
```

---

# 181. Pending Entry Counts As Risk

在Fill前就计入：

```text
projected exposure
daily reserved notional
pending entry count
```

---

# 182. LiveRiskSnapshot

至少：

```text
riskSnapshotId
portfolioId
riskPolicyVersionId
status
asOf
portfolioRevision
accountReconciliationRevision
marketDataAsOf

costBasisCapital
availableCapital
frozenCapital
positionCapital
capitalUtilization
activePositionCount
pendingEntryCount

symbolExposures

dailyOpenNotionalConsumed
dailyOpenNotionalReserved
dailyOpenCountConsumed
dailyOpenCountReserved
dailyRealizedPnL
dailyRealizedLoss

unrealizedPnL
aggregateUnrealizedLoss
equity
equityHighWaterMark
equityDrawdownQuote
equityDrawdownRate

warningStates
hardBreachStates
snapshotHash
```

---

# 183. Snapshot Status

```text
READY
NOT_READY
STALE
INCONSISTENT
```

---

# 184. Non-READY

```text
OPEN_POSITION denied
```

---

# 185. Non-READY Does Not Auto Deny Safe Close

---

# 186. HWM

`LiveEquityHighWaterMark`：

```text
Portfolio live history fact
```

不属于某RiskPolicyVersion。

---

# 187. HWM Update

只在：

```text
RiskSnapshot READY
equity > HWM
```

时提高。

---

# 188. HWM Monotonic

V1：

```text
never decreases
```

---

# 189. External Exchange Funds

不得提高：

```text
QSP HWM
QSP risk capacity
QSP available capital
```

---

# 190. Drawdown

```text
equityDrawdownQuote
=
max(0, HWM - equity)

equityDrawdownRate
=
equityDrawdownQuote / HWM
```

---

# 191. Invalid HWM

```text
HWM <= 0
→ INCONSISTENT
→ OPEN blocked
```

---

# 192. Daily Realized Loss

```text
dailyRealizedPnL
=
Portfolio.realizedPnL(now)
-
Portfolio.realizedPnL(dayStart)

dailyRealizedLoss
=
max(0, -dailyRealizedPnL)
```

---

# 193. RiskAdmissionReservation

至少：

```text
riskReservationId
portfolioId
tradingIntentId
executionRequestId nullable
riskPolicyVersionId
riskDay
symbol
reservedQuoteBudget
reservedOpenCount
status
createdAt
consumedAt nullable
releasedAt nullable
rowVersion
```

---

# 194. Status

```text
RESERVED
PARTIALLY_CONSUMED
CONSUMED
RELEASED
```

---

# 195. One Reservation Per OPEN Intent

unique：

```text
tradingIntentId
```

---

# 196. CLOSE

不消耗：

```text
new entry exposure budget
daily open budget
new position slot
```

---

# 197. RiskReservation ≠ CapitalReservation

必须两者都成功。

---

# 198. Atomic OPEN Admission Foundation

M10实现并验证：

```text
lock/read risk counters
→ evaluate projected limits
→ reserve risk budget
→ reserve capital
→ create PENDING_ENTRY
→ persist admission
→ commit
```

但：

```text
do not create real Exchange Order
```

M11在此后接ExecutionRequest/Live worker。

---

# 199. No Network In Admission Transaction

---

# 200. Concurrent OPEN

不得同时消费同一剩余risk capacity。

不能只靠：

```text
synchronized
```

---

# 201. RiskLimitDecision

```text
ALLOW
ALLOW_WITH_WARNING
REJECT
```

---

# 202. Risk Decision Does Not Rewrite Strategy

```text
StrategyDecision = BUY
RiskDecision = REJECT
```

两者都保留。

---

# 203. Risk Breach

actual Fill未来如果导致超限：

```text
accept authoritative Fill
→ breach
→ block future exposure
```

不改写Fill。

M10通过synthetic integration fact测试该语义。

---

# 204. UNKNOWN Future Rule

未来M11 `UNKNOWN BUY`：

```text
risk reservation retained
```

M10先把reservation lifecycle与integrity rule准备好。

---

# 205. No TTL Blind Release

---

# 206. Capital Protection

hard breach默认：

```text
OperationalRestrictionCause source=RISK_LIMIT
requestedOverlay=ENTRY_BLOCK
```

---

# 207. Capital Protection Is Not Liquidation

---

# 208. New UTC Day

daily metric reset。

但昨天latched restriction：

```text
remains
```

---

# 209. M10-W09 — Integrity Rule Catalog

versioned：

```text
IntegrityRuleCatalog
```

---

# 210. Rule

至少：

```text
ruleId
version
category
severityPolicy
scopeTypes
requiredSources
evaluationMode
repairability
ownerModule
ruleHash
```

---

# 211. Category

支持：

```text
REFERENTIAL
UNIQUENESS
STATE_MACHINE
ECONOMIC
ACCOUNTING
TEMPORAL
IDEMPOTENCY
RESERVATION
RECOVERY
AUDIT
PROJECTION
SECURITY_GOVERNANCE
```

---

# 212. Severity

```text
INFO
WARNING
HIGH
CRITICAL
```

---

# 213. Integrity Observation

结果：

```text
PASS
FAIL
INDETERMINATE
```

---

# 214. INDETERMINATE

不是健康。

---

# 215. Scan Types M10

至少：

```text
ONLINE_LIGHT
ONLINE_TARGETED
STARTUP_GUARD
PRODUCTION_ACCEPTANCE-compatible snapshot
REPAIR_VERIFICATION
```

`OFFLINE_DEEP`可实现framework，但不要求M10完成全量长期运维能力。

---

# 216. Bounded Scan

不得：

```text
full table lock / scan
```

阻塞Live/Recovery。

---

# 217. Revision Vector

跨模块scan记录：

```text
portfolioRevision
reconciliationRevision
riskSnapshotRevision
order/fill high-water marks where applicable
config revision
```

---

# 218. Snapshot Modes

```text
SAME_DB_TRANSACTION
REVISION_BOUNDED
```

---

# 219. Revision Moves

超出规则容忍：

```text
INDETERMINATE
```

不假装全局原子snapshot。

---

# 220. IntegrityFinding

至少：

```text
findingId
ruleId
ruleVersion
category
severity
scope
status
summary
observedEvidence
expectedEvidence
detectedAt
firstScanId
lastSeenScanId
occurrenceCount
repairability
findingHash
```

---

# 221. Finding Status

```text
OPEN
ACKNOWLEDGED
REPAIR_PROPOSED
REPAIR_APPROVED
REPAIR_IN_PROGRESS
RECOVERED
RESOLVED
FALSE_POSITIVE
INDETERMINATE
```

---

# 222. RESOLVED

必须：

```text
verification re-scan PASS
```

---

# 223. FALSE_POSITIVE

需要：

```text
Human
reason
evidence
rule version
```

AI不能自动标记。

---

# 224. Repairability

```text
NOT_REPAIRABLE
REBUILD_DERIVED_STATE
RECOVER_FROM_AUTHORITY
DOMAIN_COMMAND_REPAIR
MANUAL_INVESTIGATION
```

---

# 225. M10 Critical Initial Rules

至少实现阻断相关：

```text
FIN-001 CostBasisCapital Formula
FIN-002 Equity Formula
FIN-003 Realized PnL Aggregate
FIN-005 Frozen Capital vs Reservation
FIN-007 Active Position Count
FIN-008 Position Quantity Conservation
FIN-010 CLOSED Position Zero Remaining

TRD-002 Admitted Intent Has ExecutionRequest
TRD-003 Rejected Intent Has No ExecutionRequest
TRD-004 One Order Per ExecutionRequest
TRD-005 clientOrderId Unique
TRD-006 Fill Identity Unique
TRD-007 Fill References Order
TRD-008 FILLED Order Has Fill Detail
TRD-009 UNKNOWN Keeps Reservations

RSK-001 One Active Risk Policy
RSK-002 Risk Reservation Lifecycle
RSK-003 UNKNOWN Keeps Risk Reservation

OPS-001 Live Re-arm Audit Exists
```

对于M11尚未存在的Live facts，规则必须：

```text
NOT_APPLICABLE / PASS only when semantically truly no applicable entity
```

不能把missing required source默认为PASS。

---

# 226. Critical Finding

```text
CRITICAL
or policy-classified blocking INDETERMINATE
```

→

```text
block new Live entry
create/maintain restriction cause
```

---

# 227. Integrity Scanner Is Read-Only

不能：

```text
create Fill
close Position
change Portfolio
release reservation
activate RiskPolicy
enable Live
change Champion
```

---

# 228. Missing Exchange Fact

必须交给：

```text
Reconciliation / future Order Recovery
```

不能scanner合成。

---

# 229. Derived Projection

可以通过typed rebuild use case重建。

---

# 230. Critical Recovery

finding condition消失：

```text
RECOVERED
```

但restriction仍latched。

---

# 231. M10-W10 — LiveReadiness

沿10B扩展，不创建第二套同义readiness。

canonical status：

```text
READY
DEGRADED
NOT_READY
```

---

# 232. READY

表示：

```text
all required current prerequisites satisfied
allowNewEntry=true
allowRiskReducingExit=true
```

只有当execution channel未来M11可用且其他facts都满足时才可能。

M10 production normal状态因为：

```text
execution channel NOT_CONFIGURED
global capability false
guard BLOCKED
```

通常仍：

```text
NOT_READY
```

这是正确结果，不是缺陷。

---

# 233. DEGRADED

典型：

```text
allowNewEntry=false
allowRiskReducingExit=true
```

---

# 234. NOT_READY

无法证明安全执行。

通常：

```text
allowNewEntry=false
allowRiskReducingExit=false
```

---

# 235. LiveReadinessSnapshot

至少：

```text
readinessSnapshotId
exchangeAccountRef
portfolioId
strategyId nullable
championVersionId nullable
championRevision

marketReadinessRef
accountConnectionState
accountDataReadiness
accountSnapshotId nullable
reconciliationRunId nullable
reconciliationStatus

symbolRulesRevision nullable
executionChannelReadiness

credentialHealthRef
clockHealthRef
riskSnapshotRef
integritySnapshotRef

liveTradingControlMode
operationalOverlay
productionSideEffectGuardState

allowNewEntry
allowRiskReducingExit
status
reasonCodes

evaluatedAt
validUntil
snapshotHash
schemaVersion
```

---

# 236. Inputs

给定冻结：

```text
MarketReadiness
AccountReadiness
ReconciliationResult
ChampionSnapshot
SymbolRules
ExecutionChannelReadiness
CredentialHealth
ClockHealth
LiveRiskSnapshot
OperationalIntegritySnapshot
LiveTradingControl
OperationalSafetyOverlay
Guard
evaluationTime
```

必须得到相同：

```text
status
capabilities
reasons
hash
```

---

# 237. No Champion

```text
allowNewEntry=false
```

但不必阻止旧Position合法exit。

---

# 238. Market Not Ready

new entry false。

---

# 239. Account Snapshot Missing/Stale

new entry false。

---

# 240. Reconciliation Not Started/Running/Stale/Inconsistent

new entry false。

---

# 241. Symbol Rules Missing

需要quantity normalization的new execution不能盲目继续。

---

# 242. Credential Health Bad

new authenticated side effect false。

---

# 243. Clock UNSAFE/STALE/UNKNOWN

按policy阻止new entry。

---

# 244. Risk Snapshot Non-READY

new entry false。

---

# 245. Integrity Blocking

new entry false。

---

# 246. Active Restriction

按overlay降低capability。

---

# 247. Guard BLOCKED

真实mutation必须false。

---

# 248. Execution Channel M10

production：

```text
NOT_CONFIGURED
```

因此：

```text
allowNewEntry=false
```

直到M11引入real execution channel。

---

# 249. Readiness Snapshot Is Not Lock

M11实际submit前仍需：

```text
final preflight
```

---

# 250. validUntil

由最早required source expiry计算。

---

# 251. Re-Evaluation Triggers

至少：

```text
Market readiness changed
Account snapshot updated
Account connection changed
Reconciliation changed
Champion changed
Symbol rules changed
Credential health changed
Clock health changed
Risk snapshot changed
Integrity snapshot changed
Operational restriction changed
Live control changed
Guard changed
Execution channel changed
freshness timer expired
```

---

# 252. Startup State

```text
Account = INITIALIZING
Reconciliation = NOT_STARTED
Clock = UNKNOWN
Risk = NOT_READY
Integrity startup scan = pending
LiveReadiness = NOT_READY
LiveTradingControl effective = DISABLED
Guard = BLOCKED
```

---

# 253. Last READY Is Not Reused Across Restart

---

# 254. LivePreflightEvaluation

至少：

```text
preflightId
accountRef
portfolioId
championVersionId
championRevision
marketReadinessRef
accountSnapshotId
reconciliationRunId
symbolRulesRevision
credentialHealthRef
clockHealthRef
riskSnapshotRef
integritySnapshotRef
restrictionRevision
controlRevision
guardState
executionChannelObservation
checks
status
reasonCodes
evaluatedAt
validUntil
preflightHash
```

---

# 255. Preflight Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 256. M10 Enable Behavior

即使persisted control command请求：

```text
ENABLED
```

由于M10 production execution channel/guard/global capability尚未满足：

```text
preflight cannot yield production-live PASS
```

不得假装READY。

---

# 257. Live Reason Codes

至少沿10B并新增：

```text
LIVE_READY
LIVE_GLOBAL_CAPABILITY_DISABLED
LIVE_EXECUTION_CAPABILITY_DISABLED
LIVE_CONTROL_DISABLED
LIVE_CONTROL_EXIT_ONLY
LIVE_CHAMPION_NOT_AVAILABLE
LIVE_MARKET_NOT_READY
LIVE_ACCOUNT_UNCONFIGURED
LIVE_ACCOUNT_AUTH_FAILED
LIVE_ACCOUNT_SNAPSHOT_MISSING
LIVE_ACCOUNT_SNAPSHOT_STALE
LIVE_RECONCILIATION_NOT_STARTED
LIVE_RECONCILIATION_IN_PROGRESS
LIVE_RECONCILIATION_STALE
LIVE_RECONCILIATION_INCONSISTENT
LIVE_SYMBOL_RULES_NOT_READY
LIVE_EXECUTION_CHANNEL_NOT_CONFIGURED
LIVE_EXECUTION_CHANNEL_DEGRADED
LIVE_CREDENTIAL_NOT_READY
LIVE_CLOCK_UNKNOWN
LIVE_CLOCK_STALE
LIVE_CLOCK_UNSAFE
LIVE_RISK_NOT_READY
LIVE_RISK_STALE
LIVE_RISK_INCONSISTENT
LIVE_INTEGRITY_BLOCKING
LIVE_OPERATIONAL_RESTRICTION_ACTIVE
LIVE_PRODUCTION_GUARD_BLOCKED
LIVE_EXTERNAL_ACTIVITY_DETECTED
LIVE_MANAGED_ASSET_SHORTFALL
LIVE_UNKNOWN_ORDER_UNRESOLVED
```

---

# 258. M10-W11 — Direct Operational Safety Detection

Safety-critical fact不能等Prometheus scrape。

---

# 259. Detector Inputs

至少：

```text
Market not ready
Reconciliation inconsistent
Credential auth rejected
Clock unsafe
Risk hard breach
Critical integrity finding
```

M11后增加：

```text
UNKNOWN order
private stream failure
```

---

# 260. Detector Behavior

```text
authoritative fact
→ reduce-only OperationalRestrictionCause
→ operational event/alert hook
```

---

# 261. Detector Must Not

```text
enable Live
clear restriction
arm Guard
activate risk policy
repair fact
```

---

# 262. Recovery

fact恢复：

```text
mark cause condition RECOVERED
```

仍不自动clear。

---

# 263. Minimal LiveOperationalIncident

M10实现足够的incident record：

```text
incidentId
incidentKey
category
severity
status
source
triggerReasonCode
restrictionRefs
detectedAt
acknowledgedAt nullable
resolvedAt nullable
recoveryEvidenceRefs
rowVersion
```

---

# 264. Incident Status

至少：

```text
OPEN
ACKNOWLEDGED
RECOVERY_IN_PROGRESS
RESOLVED
CLOSED
```

---

# 265. M10 Incident Boundary

M10只要求：

```text
safety incident + restriction linkage
```

完整12D：

```text
SLO/error-budget/postmortem/follow-up program
```

可在后续Operations milestone补齐。

不得因此削弱：

```text
direct restriction
audit
recovery evidence
```

---

# 266. Alert Recovery

```text
≠ Incident RESOLVED
≠ Restriction CLEAR
≠ Re-arm
```

---

# 267. Metrics

至少：

```text
qsp_authentication_total{result}
qsp_authorization_total{result,action_class}
qsp_sensitive_action_total{action,result}

qsp_credential_health{type,status}
qsp_credential_resolution_failures_total{type}

qsp_account_snapshot_total{status}
qsp_reconciliation_total{status}
qsp_reconciliation_findings_total{severity,category}

qsp_live_control_changes_total{mode}
qsp_operational_restriction_active{level}
qsp_kill_switch_total{level}
qsp_rearm_total{result}

qsp_clock_health{status}
qsp_clock_offset_seconds{source}

qsp_live_risk_snapshot{status}
qsp_live_risk_decision_total{decision}
qsp_live_risk_breach_total{type}

qsp_integrity_scan_total{type,result}
qsp_integrity_findings_total{severity,status}

qsp_live_readiness{status}
qsp_live_preflight_total{status}

qsp_production_guard_state{state}
```

---

# 268. Metric Cardinality

禁止label：

```text
principalId
actorId
accountId
portfolioId
strategyVersionId
orderId
findingId
secretRef
```

---

# 269. Health Endpoints

必须分：

```text
Liveness
Application Readiness
Live Readiness
```

不能：

```text
/health UP
→ Live READY
```

---

# 270. Detailed Health Protection

detailed production status需要授权。

---

# 271. Secret-Safe Logs

所有M10structured log通过redaction。

---

# 272. M10-W12 — Restart Safety Sequence

production restart：

```text
1. authentication/security config validation
2. Secret/Credential metadata load
3. effective Live base DISABLED
4. Guard BLOCKED
5. process-local emergency gate BLOCKED
6. Account connection INITIALIZING
7. fresh Clock samples
8. account snapshot
9. reconciliation
10. risk policy/counters/HWM recovery
11. startup integrity scan
12. restriction causes recovery
13. LiveReadiness re-evaluation
```

---

# 273. Restart Must Not

```text
reuse previous READY
auto clear incident
auto clear restriction
auto arm Guard
auto enable Live
```

---

# 274. Risk Reservation Recovery

non-terminal reservations must be restored/reconciled.

M10 synthetic tests cover future UNKNOWN-safe semantics。

---

# 275. Daily Counter Recovery

从durable facts恢复。

---

# 276. HWM Recovery

不能因restart reset。

---

# 277. Credential Restart

REVOKED/SUSPENDED不能因restart变ACTIVE。

---

# 278. Integrity Findings Restart

active critical finding必须继续影响restriction。

---

# 279. Reconciliation Restart

abandoned RUNNING run：

必须：

```text
recover/fail old attempt
start fresh bounded run
```

不能假装CONSISTENT。

---

# 280. Clock Restart

fresh sample required。

---

# 281. Cross-Gate OPEN Model

未来M11前完整逻辑必须可离线evaluate：

```text
Champion executable
AND Market ready
AND Account ready
AND Reconciliation consistent/fresh
AND Credential healthy
AND Clock safe
AND Risk READY
AND RiskDecision ALLOW/ALLOW_WITH_WARNING
AND Integrity non-blocking
AND LiveTradingControl ENABLED
AND OperationalOverlay allows OPEN
AND Guard ARMED
AND global capabilities enabled
AND TradeEligibility passes
AND final preflight passes
=
OPEN side effect may be attempted
```

M10 production至少一项永远false：

```text
real execution capability / Guard authorization
```

因此：

```text
no real mutation possible
```

---

# 282. Cross-Gate CLOSE Model

Future：

```text
origin Position valid
AND action-specific account facts trustworthy
AND operational overlay allows close
AND control mode in (ENABLED, EXIT_ONLY)
AND credential/execution safety
AND TradeEligibility close passes
AND final preflight
```

Risk hard exposure breach本身不能机械阻止safe close。

---

# 283. No “Everything Green” Boolean

Readiness/result必须：

```text
typed sources
reason codes
refs/hashes
freshness
```

---

# 284. Persistence Tables

M10建议新增/完成：

```text
principal_account
role_catalog_version
role_assignment
audit_actor_snapshot
security_audit_event

credential_profile
credential_rotation_record
credential_health_snapshot

exchange_account_binding
exchange_account_snapshot
account_baseline_snapshot
reconciliation_run
reconciliation_finding

live_trading_control
operational_restriction_cause
live_operational_incident
live_maintenance_window
live_operation_audit

production_side_effect_guard

clock_health_policy
clock_drift_sample
clock_health_snapshot

live_risk_policy_version
live_risk_daily_counter
live_equity_high_water_mark
risk_admission_reservation
live_risk_snapshot
live_risk_breach

integrity_rule_catalog
integrity_scan
integrity_observation
integrity_finding
operational_integrity_snapshot

live_readiness_snapshot
live_preflight_evaluation
```

避免复制已有M1–M9 authority表。

---

# 285. Source Of Truth Summary

```text
PostgreSQL
= identities/roles/audit metadata
= credential metadata
= live control/restrictions
= reconciliation evidence
= risk policy/reservations/counters/HWM
= integrity findings
= readiness snapshots

External secret source
= secret material

Exchange read APIs
= exchange account/order/trade observations

Market module
= market facts/readiness

Portfolio/Trading
= QSP economic facts

Redis
= rebuildable cache/projection only
```

---

# 286. Public API — Security

至少：

```http
GET /api/v1/security/me
GET /api/v1/security/roles
GET /api/v1/security/principals
GET /api/v1/security/audit

POST /api/v1/security/role-assignments
POST /api/v1/security/role-revocations
```

role mutation Human + permissions + audit。

---

# 287. Public API — Credentials

只metadata：

```http
GET /api/v1/security/credentials
GET /api/v1/security/credentials/{id}
GET /api/v1/security/credentials/{id}/health
```

typed mutation：

```http
POST /api/v1/security/credentials/{id}/rotation-requests
POST /api/v1/security/credentials/{id}/suspension-requests
POST /api/v1/security/credentials/{id}/revocation-requests
```

绝无：

```http
GET /credentials/{id}/secret
```

---

# 288. Public API — Account / Reconciliation

```http
GET  /api/v1/accounts/{id}
GET  /api/v1/accounts/{id}/snapshots
GET  /api/v1/accounts/{id}/reconciliation
GET  /api/v1/reconciliations/{id}
POST /api/v1/accounts/{id}/reconciliation-requests
```

---

# 289. Public API — Live Operations

```http
GET  /api/v1/operations/live
GET  /api/v1/operations/live/restrictions
GET  /api/v1/operations/live/incidents

POST /api/v1/operations/live/disable-requests
POST /api/v1/operations/live/exit-only-requests
POST /api/v1/operations/live/kill-switch-requests
POST /api/v1/operations/live/rearm-requests
```

`enable` endpoint可存在但M10 production必须因preflight/execution/guard boundary拒绝，或按实现计划直到M11/Go-Live milestone才暴露；不得提供可绕过的generic control PATCH。

---

# 290. Public API — Guard

M10至少：

```http
GET /api/v1/operations/live/production-side-effect-guard
POST /api/v1/operations/live/production-side-effect-guard/block-requests
```

production ARM：

```text
not available
or always reject with GO_LIVE_AUTHORIZATION_REQUIRED
```

直到正式Go-Live governance milestone。

---

# 291. Public API — Risk

```http
GET  /api/v1/risk/live/policy
GET  /api/v1/risk/live/snapshot
GET  /api/v1/risk/live/breaches
GET  /api/v1/risk/live/headroom

POST /api/v1/risk/live/policies
POST /api/v1/risk/live/policies/{id}/validation-requests
POST /api/v1/risk/live/policies/{id}/activation-requests
POST /api/v1/risk/live/breaches/{id}/acknowledgement-requests
```

---

# 292. Public API — Clock / Integrity / Readiness

```http
GET  /api/v1/system/clock-health
POST /api/v1/system/clock-health/sample-requests

GET  /api/v1/system/integrity
GET  /api/v1/system/integrity/findings
POST /api/v1/system/integrity/scan-requests

GET  /api/v1/operations/live/readiness
POST /api/v1/operations/live/preflight-requests
```

---

# 293. Mutation Rules

所有production-sensitive mutation：

```text
server ActorContext
AuthorizationPort
Human-only ceiling where required
Idempotency-Key
expectedRevision
structured reason
AuditActorSnapshot
append-only audit
```

---

# 294. No Generic PATCH

禁止：

```text
PATCH risk.status
PATCH restriction.active=false
PATCH credential.secret
PATCH liveControl.mode
PATCH readiness.status
```

---

# 295. Read APIs Side-Effect Free

GET不得：

```text
trigger reconciliation
rotate credential
clear restriction
activate risk policy
run deep scan implicitly
change Live control
```

---

# 296. Frontend Scope M10

至少提供基础管理/状态页面：

```text
/security/me
/security/principals
/security/roles
/security/audit
/security/credentials

/trading/reconciliation
/trading/risk
/operations/live
/system/time
/system/integrity
```

可复用14E/14K以后正式IA。

---

# 297. Frontend Authority

按钮显示不是security。

后端必须重新授权。

---

# 298. Live Safety Matrix

UI不得把全部折叠成一个green badge。

至少分别：

```text
LiveTradingControl
OperationalRestriction
ProductionSideEffectGuard
LiveReadiness
Market
Account
Reconciliation
Credential
Clock
Risk
Integrity
Champion
ExecutionChannel
```

---

# 299. Conservative Unknown Rendering

```text
UNKNOWN / STALE / INDETERMINATE
```

不得显示绿色。

---

# 300. M10 Mandatory Test Inventory — Identity

```text
OidcPrincipalKeyTest
OidcIssuerSubjectIdentityTest
DevStaticProductionStartupFailTest
PrincipalDisabledAuthorizationTest
ActorContextHttpTest
ActorContextAsyncPropagationTest
InitiatorEffectiveActorTest
DelegationIntersectionTest

RoleCatalogHashTest
UnknownRoleDeniesTest
UnknownPermissionDeniesTest
SystemAdminNoWildcardTest
AiActorCeilingTest
AutomationActorCeilingTest
SystemActorCeilingTest
HumanOnlyPermissionTest
AuthorizationFailClosedTest

AuditActorSnapshotImmutableTest
UserRenameAuditSnapshotTest
RoleRevokeHistoricalAuditTest
SensitiveActionAuditTest
```

---

# 301. Mandatory Tests — Secrets

```text
SecretRefTest
SecretProviderPurposeTest
SecretConsumerAllowlistTest
SecretLeaseCloseTest
SecretLeaseSafeToStringTest
SecretMaterialSafeToStringTest
NoSecretPostgresTest
NoSecretRedisTest
NoSecretLogTest
NoSecretAuditTest
NoSecretMetricTest
NoSecretTraceTest
NoSecretEventTest
NoSecretFrontendTest
NoSecretAiContextTest

CredentialProfileTest
CredentialStatusTest
CredentialEnvironmentIsolationTest
BinanceApiKeyIsSecretTest
CredentialHealthTest
CredentialRotationTest
CredentialRotationHumanOnlyTest
CredentialRevocationCacheInvalidationTest
CredentialNoBlindActivateTest

ActuatorSecretExposureTest
TlsCertificateValidationTest
HttpAuthorizationHeaderRedactionTest
ProductionHardeningValidatorTest
```

---

# 302. Mandatory Tests — Account / Reconciliation

```text
ExchangeAccountBindingTest
ExchangeBalanceNotPortfolioTest
ExchangeAssetNotPositionTest
ReadOnlyExchangeAccountGatewayArchitectureTest
AccountSnapshotFreshnessTest
AccountBaselineTest
ReconciliationLifecycleTest
ReconciliationSingleActiveRunIT
ReconciliationFindingTest
ExternalOpenOrderDetectionTest
ExternalTradeDetectionTest
UnallocatedBalanceTest
ManagedAssetShortfallTest
ReconciliationDoesNotAdoptPositionTest
ReconciliationDoesNotInventFillTest
ReconciliationDoesNotPlaceOrderTest
ReconciliationResultHashTest
ReconciliationRestartTest
```

---

# 303. Mandatory Tests — Live Control

```text
LiveTradingControlTest
GlobalCapabilityOverridesEnabledTest
LiveControlRevisionTest
StartupControlResetTest
OperationalOverlayPrecedenceTest
MultipleRestrictionCauseTest
ClearOneCauseDoesNotClearOthersTest
RestrictionLatchTest
KillSwitchEscalationTest
KillSwitchStaleCommandDoesNotRelaxTest
KillSwitchNoExchangeDependencyTest
ReArmRequiresFreshEvidenceTest
ReArmHumanOnlyTest
MaintenanceDoesNotAutoResumeTest
LivePermissionOpenCloseMatrixTest
LivePermissionSnapshotHashTest
```

---

# 304. Mandatory Tests — Guard

```text
ProductionSideEffectGuardDefaultBlockedTest
ProductionGuardProductionArmRejectedM10Test
ProductionGuardTestProfileArmTest
ProcessLocalEmergencyGateStartupBlockedTest
GuardBlockIsReduceOnlyTest
GuardDoesNotReplaceReadinessTest
FinalMutationBoundaryBlockedTest
NoOrderSdkInvocationM10Test
```

---

# 305. Mandatory Tests — Clock

```text
QspClockArchitectureTest
UtcBackendTimeTest
ExchangeOffsetTest
DatabaseOffsetTest
ClockHealthUnknownTest
ClockHealthHealthyTest
ClockHealthWarningTest
ClockHealthUnsafeTest
ClockHealthStaleTest
ClockJumpPositiveTest
ClockJumpNegativeTest
ClockUnsafeBlocksNewEntryTest
ClockUnsafeDoesNotGenerateSellTest
ClockRecoveryDoesNotRearmTest
RestartNeedsFreshClockSampleTest
```

---

# 306. Mandatory Tests — Risk

```text
LiveRiskPolicyValidationTest
LiveRiskPolicyHashTest
OneActiveRiskPolicyIT
RiskPolicyHumanActivationTest
RiskPolicyAiActivationRejectedTest
RiskPolicyChangeClassificationTest

LiveRiskSnapshotReadyTest
LiveRiskSnapshotStaleTest
LiveRiskSnapshotInconsistentTest
CapitalUtilizationCanonicalTest
SymbolExposureTest
DailyRiskDayUtcTest
DailyOpenNotionalTest
DailyRealizedLossTest
HighWaterMarkTest
HighWaterMarkMonotonicTest
ExternalFundsDoNotRaiseHwmTest
EquityDrawdownTest

RiskLimitDecisionTest
RiskViolationOrderingTest
RiskAdmissionReservationTest
RiskReservationOnePerIntentIT
AtomicRiskAndCapitalAdmissionIT
ConcurrentOpenRiskCapacityIT
NoNetworkInAdmissionTransactionTest
UnknownReservationRetainedContractTest
RiskHardBreachRestrictionTest
RiskRecoveryDoesNotRearmTest
NewUtcDayDoesNotRearmTest
```

---

# 307. Mandatory Tests — Integrity

```text
IntegrityRuleCatalogHashTest
IntegrityObservationTest
IntegrityIndeterminateNotPassTest
IntegrityRevisionBoundedTest
IntegrityFindingDedupTest
IntegrityFindingEpisodeTest

CostBasisCapitalIntegrityTest
EquityIntegrityTest
RealizedPnlIntegrityTest
FrozenCapitalReservationIntegrityTest
PositionQuantityConservationTest
ClosedPositionZeroRemainingTest
IntentExecutionRequestIntegrityTest
OrderFillReferenceIntegrityTest
FillIdentityIntegrityTest
UnknownKeepsReservationIntegrityTest
OneActiveRiskPolicyIntegrityTest
RiskReservationIntegrityTest

CriticalIntegrityRestrictionTest
IntegrityRecoveredDoesNotRearmTest
IntegrityScannerReadOnlyArchitectureTest
IntegrityNoSyntheticFillTest
IntegrityStartupGuardTest
```

---

# 308. Mandatory Tests — Readiness

```text
LiveReadinessDeterminismTest
LiveReadinessHashTest
NoChampionBlocksEntryTest
OldPositionExitWithoutChampionTest
MarketNotReadyBlocksEntryTest
AccountStaleBlocksEntryTest
ReconciliationRunningBlocksEntryTest
ReconciliationInconsistentBlocksEntryTest
CredentialBadBlocksEntryTest
ClockUnsafeBlocksEntryTest
RiskNotReadyBlocksEntryTest
IntegrityCriticalBlocksEntryTest
RestrictionBlocksEntryTest
GuardBlockedBlocksMutationTest
ExecutionChannelNotConfiguredM10Test
ReadinessValidUntilTest
ReadinessFreshnessExpiryTest
StartupNotReadyTest
RestartDoesNotReuseReadyTest
LivePreflightPassFailIndeterminateTest
```

---

# 309. Mandatory Cross-Gate Tests

```text
AuthorizationAllowButReadinessFailTest
ReadinessReadyButAuthorizationDenyTest
RiskHealthyButAccountInconsistentTest
OperationsNormalButRiskRejectTest
CredentialHealthyButGuardBlockedTest
ChampionExistsButGlobalLiveDisabledTest
RestrictionEntryBlockAllowsEligibleExitTest
ExecutionHaltBlocksAutomaticCloseTest
AccountQuarantineAllowsReadOnlyReconcileTest
MultipleSafetyCausesMostRestrictiveTest
```

---

# 310. No-Mutation Proof

M10 full integration tests必须安装spy/mock：

```text
placeOrder
cancelOrder
amendOrder
withdraw
transfer
```

最终调用次数：

```text
0
```

---

# 311. Network Allowlist

M10允许network：

```text
OIDC metadata/auth flow
SecretProvider where configured
Binance public market/time reads
Binance private read-only account/order/trade queries
database
redis
```

M10禁止Exchange mutation。

---

# 312. Architecture Tests

至少断言：

```text
business modules do not access Spring Security types
business modules do not resolve plaintext secret
account application does not expose exchange mutation gateway
reconciliation cannot depend on Live order submit adapter
integrity scanner cannot depend on mutation ports
clock module cannot place/cancel order
risk module cannot enable Live
observability detector cannot clear restriction
AI module cannot access SecretProvider
AI module cannot approve production actions
Redis not authorization authority
```

---

# 313. PostgreSQL Testcontainers

必须覆盖：

```text
role assignment
AuditActorSnapshot
credential metadata
control revision
restriction causes
reconciliation
risk reservation concurrency
one active risk policy
HWM
integrity finding
readiness
restart recovery
```

---

# 314. No H2 Sole Proof

---

# 315. Security Tests

至少：

```text
CSRF/session setup
CORS production allowlist
security headers
session cookie Secure/HttpOnly/SameSite per deployment mode
Actuator restrictions
error response no secret
403 vs business denial separation
```

---

# 316. M10 Requirement Catalog

至少登记：

```text
QSP-15M-REQ-001 M10 must be accepted before any real Exchange order submit/cancel path is introduced

QSP-15M-REQ-002 production authentication must use OIDC and DEV_STATIC must fail production startup

QSP-15M-REQ-003 stable human identity must use issuer+subject rather than email/display name

QSP-15M-REQ-004 client-provided actor/role/permission headers or payload fields must never be trusted as authentication/authorization authority

QSP-15M-REQ-005 ActorContext must preserve effectiveActor, initiatorActor and bounded delegation semantics across HTTP and async boundaries

QSP-15M-REQ-006 authorization must fail closed and unknown roles/permissions/catalog state must grant nothing

QSP-15M-REQ-007 role catalogs must be explicit/versioned and SYSTEM_ADMIN must not be an unrestricted business superuser

QSP-15M-REQ-008 actor-type ceilings must independently prevent AI_SESSION/AUTOMATION/SYSTEM/SERVICE actors from production governance even under incorrect role assignment

QSP-15M-REQ-009 production-sensitive actions must bind immutable AuditActorSnapshot and later principal/role changes must not rewrite historical actor facts

QSP-15M-REQ-010 secret plaintext must never be persisted to PostgreSQL/Redis or emitted to logs, audit, events, metrics, traces, frontend or AI/Research context

QSP-15M-REQ-011 business modules must retain only SecretRef/CredentialProfileRef and secret materialization must occur only through purpose/consumer-bound bounded SecretLease

QSP-15M-REQ-012 production missing/invalid secrets must fail closed without fallback/default credentials

QSP-15M-REQ-013 Binance TESTNET and LIVE credentials/adapters must be strictly environment-separated

QSP-15M-REQ-014 M10 Exchange account access must be read-only and application-visible gateway contracts must expose no place/cancel/transfer/withdraw mutation methods

QSP-15M-REQ-015 Exchange balance must not be treated as QSP Portfolio capital and external base assets must not be auto-created as QSP Positions

QSP-15M-REQ-016 Account Reconciliation must compare authoritative Exchange observations with local facts without submitting orders, inventing Fills or silently adopting external activity

QSP-15M-REQ-017 account/reconciliation findings must preserve external activity, managed-asset shortfall, orphan/unknown and source instability as typed evidence

QSP-15M-REQ-018 LiveTradingControl must use the single DISABLED/EXIT_ONLY/ENABLED model and qsp.live-trading.enabled=false must override persisted ENABLED intent

QSP-15M-REQ-019 OperationalSafetyOverlay must remain separate from LiveTradingControl, be reduce-only and use NONE/ENTRY_BLOCK/EXECUTION_HALT/ACCOUNT_QUARANTINE semantics

QSP-15M-REQ-020 multiple OperationalRestrictionCause records must aggregate by most-restrictive-wins and clearing one cause must never erase unrelated active causes

QSP-15M-REQ-021 restrictive Kill Switch transitions must be durable before success response and must not depend on Exchange network, AI, readiness or Champion

QSP-15M-REQ-022 recovered safety conditions must not automatically clear latched restrictions or restore Live permissions

QSP-15M-REQ-023 Re-Arm must be a separate Human/evidence-gated action and must not itself enable Live or arm ProductionSideEffectGuard

QSP-15M-REQ-024 ProductionSideEffectGuard must default BLOCKED on process startup and must be an additional final Exchange-mutation barrier

QSP-15M-REQ-025 M10 production must not permit Guard ARM because formal Go-Live/LaunchAuthorization is not yet implemented; non-production test arming must be explicitly profile-scoped

QSP-15M-REQ-026 qsp.live.execution.enabled must default false and M10 must prove zero real Exchange mutation SDK calls

QSP-15M-REQ-027 domain/application time must use QspClock/Instant/UTC and direct uncontrolled wall-clock calls must be architecture-tested out of business paths

QSP-15M-REQ-028 ClockHealth must distinguish UNKNOWN/HEALTHY/WARNING/UNSAFE/STALE using versioned thresholds and fresh Exchange/DB observations

QSP-15M-REQ-029 Clock UNSAFE/critical uncertainty must block new entry without generating a SELL signal or automatically re-arming after recovery

QSP-15M-REQ-030 LiveRiskPolicy must be immutable/versioned, have one active version per governed scope, and production activation must require explicit Human authorization

QSP-15M-REQ-031 OPEN risk evaluation must include pending/reserved exposure so concurrent admissions cannot oversubscribe financial limits

QSP-15M-REQ-032 RiskAdmissionReservation and CapitalReservation must remain separate claims and both must succeed atomically with PENDING_ENTRY/admission state

QSP-15M-REQ-033 LiveRiskSnapshot must distinguish READY/NOT_READY/STALE/INCONSISTENT and non-READY snapshots must block new OPEN risk

QSP-15M-REQ-034 Live risk formulas must reuse canonical Portfolio/PnL capital/utilization/valuation semantics and external Exchange funds must not enlarge QSP risk capacity

QSP-15M-REQ-035 LiveEquityHighWaterMark must be durable, monotonic, policy-independent and updated only from trustworthy READY QSP equity

QSP-15M-REQ-036 hard risk breach must protect future capital through a durable restriction and must not rewrite StrategyDecision, Fill, Position or force-liquidate

QSP-15M-REQ-037 UTC day rollover or looser risk policy must not automatically clear a previously latched Capital Protection restriction

QSP-15M-REQ-038 Integrity checks must be read-only by default, versioned, bounded and must distinguish PASS/FAIL/INDETERMINATE

QSP-15M-REQ-039 Integrity scanner must never invent Exchange facts, create Fill, close Position, change Portfolio capital, activate RiskPolicy, enable Live or mutate Champion

QSP-15M-REQ-040 M10 must implement the critical financial/trading/reservation/risk integrity rule set needed to guard M11 entry

QSP-15M-REQ-041 critical Integrity findings or blocking INDETERMINATE integrity conditions must prevent new Live risk and create/maintain safety restriction evidence

QSP-15M-REQ-042 integrity condition recovery must require verification re-scan and must not automatically re-arm Live operations

QSP-15M-REQ-043 LiveReadiness must remain the single readiness model and must aggregate typed Market, Account, Reconciliation, Champion, Rules, Credential, Clock, Risk, Integrity, Control, Restriction, Guard and ExecutionChannel facts

QSP-15M-REQ-044 LiveReadiness READY/DEGRADED/NOT_READY must preserve separate allowNewEntry and allowRiskReducingExit capabilities

QSP-15M-REQ-045 LiveReadinessSnapshot must be freshness-aware, hash-bound, source-revision-aware and treated as a snapshot rather than a side-effect lock

QSP-15M-REQ-046 startup must always begin LiveReadiness NOT_READY, Guard BLOCKED and effective LiveTradingControl DISABLED, regardless of previous healthy state

QSP-15M-REQ-047 M10 production must normally remain NOT_READY for real entry while ExecutionChannel is NOT_CONFIGURED and real execution is disabled; this is an intentional milestone invariant

QSP-15M-REQ-048 live preflight must produce PASS/FAIL/INDETERMINATE with exact source refs/revisions but M10 must not use a PASS to perform real Exchange mutation

QSP-15M-REQ-049 safety-critical authoritative facts must be able to trigger direct reduce-only OperationalRestrictionCause without waiting for external metric scraping

QSP-15M-REQ-050 alert/condition recovery, incident resolution, restriction clearance, Guard arming and Live enabling must remain separate transitions

QSP-15M-REQ-051 metrics/health/UI projections must never become authorization, financial or readiness authorities and UNKNOWN/STALE/INDETERMINATE must not render as green PASS

QSP-15M-REQ-052 all production-sensitive mutation APIs must use backend authorization, actor-type ceilings, typed commands, idempotency, expectedRevision where applicable and append-only audit

QSP-15M-REQ-053 GET/read endpoints must remain side-effect free and must not trigger reconciliation, credential rotation, restriction clearing, risk activation or integrity repair implicitly

QSP-15M-REQ-054 restart recovery must restore durable controls/restrictions/risk/reservations/HWM/findings and require fresh Clock/Reconciliation/Integrity/Readiness evidence without auto enable/re-arm

QSP-15M-REQ-055 M10 must provide a final production-mutation guard contract that M11 can call immediately before network mutation, while M10 itself always blocks before the mutation

QSP-15M-REQ-056 automated verification must prove zero Exchange mutation calls across the entire M10 test suite

QSP-15M-REQ-057 M10 must not implement LiveExecutionGateway, private execution stream, UNKNOWN submit recovery or real order placement/cancel logic

QSP-15M-REQ-058 M0–M9 regression, security architecture and Spring Modulith verification must remain green

QSP-15M-REQ-059 Codex may mark M10 READY_FOR_REVIEW but must not self-declare M10 ACCEPTED
```

建议全部 Q0。

---

# 317. M10 Rejection Conditions — Identity

任一不能进入M11：

```text
DEV_STATIC allowed in production
client X-Role trusted
SYSTEM treated as wildcard superuser
AI can LIVE_ENABLE
Audit actor resolved from mutable current profile only
Redis authoritative for permissions
```

---

# 318. Rejection Conditions — Secret

```text
plaintext secret in DB
plaintext secret in Redis
secret in log/exception
secret reveal API
AI GetSecret tool
TESTNET credential usable in LIVE
missing secret falls back to default
trust-all TLS
```

---

# 319. Rejection Conditions — Account

```text
Exchange balance overwrites Portfolio
external BTC auto Position
Reconciliation creates synthetic Fill
Reconciliation places/cancels order
external activity silently adopted
stale reconciliation still READY
```

---

# 320. Rejection Conditions — Operations

```text
Kill Switch auto liquidates
Kill Switch waits for Binance before local restriction
condition recovery auto clears restriction
ReArm auto enables Live
one cause clear erases another cause
stale restrictive command reduces protection
```

---

# 321. Rejection Conditions — Guard

```text
production startup ARMED
M10 production ARM succeeds without Go-Live authorization
Guard replaces readiness/risk
qsp.live.execution.enabled=true by default
real order SDK invoked
```

---

# 322. Rejection Conditions — Clock

```text
UNKNOWN treated HEALTHY
stale sample remains HEALTHY forever
hardcoded application clock offset
UNSAFE generates SELL
recovery auto re-arms
```

---

# 323. Rejection Conditions — Risk

```text
pending OPEN not counted
concurrent risk oversubscription
risk and capital reservation conflated
risk breach rewrites StrategyDecision
risk breach force-sells
extra exchange funds increase QSP limit
HWM reset on policy change/restart
new UTC day auto resumes
```

---

# 324. Rejection Conditions — Integrity

```text
scanner mutates financial facts
missing Fill synthesized
UNKNOWN reservation released by age
INDETERMINATE treated PASS
critical finding no entry block
finding RECOVERED auto re-arm
deep scan starves recovery/live resources
```

---

# 325. Rejection Conditions — Readiness

```text
one boolean everythingLooksFine
Champion implies READY
Live control ENABLED implies READY
last READY reused after restart
Guard BLOCKED ignored
execution channel NOT_CONFIGURED shown READY
GET /health UP used as Live authority
```

---

# 326. M10 Exit — Identity

必须证明：

```text
OIDC production
DEV_STATIC blocked
RBAC explicit
actor ceilings
audit snapshots
```

---

# 327. Exit — Secrets

必须证明：

```text
SecretRef only
bounded materialization
no plaintext persistence/exposure
credential environment isolation
```

---

# 328. Exit — Reconciliation

必须：

```text
read-only Exchange account facts
external activity visible
Portfolio/account separation
fresh consistency result
```

---

# 329. Exit — Operational Control

必须：

```text
DISABLED/EXIT_ONLY/ENABLED model
restrictive overlay
Kill Switch
latched causes
Human re-arm
```

但：

```text
effective production execution remains disabled
```

---

# 330. Exit — Guard

必须：

```text
BLOCKED startup
real mutation final guard contract
production arm impossible in M10
```

---

# 331. Exit — Clock

必须：

```text
fresh Exchange/DB evidence
UNKNOWN/STALE/UNSAFE semantics
entry safety integration
```

---

# 332. Exit — Risk

必须：

```text
active policy
risk snapshot
projected limit checks
atomic reservations
breach protection
```

---

# 333. Exit — Integrity

必须：

```text
startup critical scan
blocking findings
read-only scanner
restriction integration
```

---

# 334. Exit — Readiness

必须可以解释：

```text
why entry is blocked
why an exit may or may not remain allowed
which exact source is stale/unsafe
```

---

# 335. Exit — No Mutation

必须自动证明：

```text
M10 real Exchange mutation invocation count = 0
```

---

# 336. M10 Safety Demo

必须可展示：

```text
OIDC Human
→ LIVE_ADMIN authorization
→ Credential metadata healthy
→ read-only Exchange account snapshot
→ Reconciliation CONSISTENT
→ Clock HEALTHY
→ Risk READY
→ Integrity PASS
→ Champion exists
→ Market HEALTHY
→ Live Readiness evaluated
```

但由于：

```text
qsp.live-trading.enabled=false
qsp.live.execution.enabled=false
Guard BLOCKED
ExecutionChannel NOT_CONFIGURED
```

最终：

```text
real OPEN side effect = DENIED
```

并能明确解释原因。

---

# 337. Failure Demo

注入：

```text
Reconciliation INCONSISTENT
```

必须：

```text
LiveReadiness blocks entry
OperationalRestrictionCause activates
Incident/evidence visible
```

恢复：

```text
Reconciliation CONSISTENT
```

后：

```text
cause RECOVERED
but restriction remains latched
```

直到Human Re-Arm。

---

# 338. Risk Demo

模拟两个并发OPEN申请：

```text
remaining risk budget only enough for one
```

结果：

```text
one reservation succeeds
one REJECT
```

且无Exchange call。

---

# 339. Clock Demo

```text
HEALTHY
→ sample stale
→ STALE
→ entry blocked
→ new fresh healthy samples
→ HEALTHY
```

但旧restriction：

```text
not auto-cleared
```

---

# 340. Integrity Demo

人为破坏测试fixture：

```text
Frozen Capital vs Reservation
```

scan：

```text
FAIL CRITICAL
→ ENTRY_BLOCK
```

repair/rebuild/reconcile后：

```text
verification PASS
→ finding RECOVERED/RESOLVED according workflow
```

仍无auto re-arm。

---

# 341. M0–M9 Regression

全部通过。

---

# 342. Full Verification

必须实际：

```text
cd unx
./mvnw verify
```

Frontend如M10页面已实现：

```text
cd unm
npm test
npm run build
```

按repo scripts适配。

---

# 343. Documentation

至少生成/更新：

```text
docs/backend/IDENTITY-RBAC.md
docs/backend/AUDIT-ACTOR.md
docs/backend/SECRETS-CREDENTIALS.md
docs/backend/ACCOUNT-RECONCILIATION.md
docs/backend/LIVE-OPERATIONS.md
docs/backend/PRODUCTION-SIDE-EFFECT-GUARD.md
docs/backend/CLOCK-SAFETY.md
docs/backend/LIVE-RISK.md
docs/backend/OPERATIONAL-INTEGRITY.md
docs/backend/LIVE-READINESS.md

docs/runbooks/ACCOUNT-RECONCILIATION-INCIDENT.md
docs/runbooks/CREDENTIAL-AUTH-FAILURE.md
docs/runbooks/LIVE-KILL-SWITCH.md
docs/runbooks/LIVE-REARM.md
docs/runbooks/CLOCK-DRIFT-LIVE-SAFETY.md
docs/runbooks/FINANCIAL-INTEGRITY-MISMATCH.md
```

已有同义文件则更新，不重复造文档。

---

# 344. AGENTS Update

至少加入：

```text
No real Exchange mutation path may be introduced before M10 acceptance.
Production authentication must use OIDC; DEV_STATIC is never a production fallback.
Never trust client-provided actor, role or permission.
Actor-type ceilings are hard safety boundaries independent of role mappings.
Secrets never enter PostgreSQL/Redis/logs/audit/events/metrics/traces/frontend/AI.
Business modules store SecretRef/CredentialProfileRef only.
M10 ExchangeAccountGateway is read-only.
Exchange balance never becomes QSP Portfolio capital automatically.
LiveTradingControl, OperationalRestriction, LiveReadiness and ProductionSideEffectGuard are separate authorities.
Operational restrictions can tighten automatically but never auto-release.
Kill Switch is not liquidation.
ProductionSideEffectGuard starts BLOCKED and cannot be ARMED in M10 production.
Clock UNKNOWN/STALE/UNSAFE is never treated as healthy.
Pending entry risk counts before Fill.
Risk breach blocks future exposure; it never rewrites exchange/economic facts.
Integrity scanner is read-only and never invents Exchange facts.
LiveReadiness is a freshness-aware snapshot, not a side-effect lock.
Restart always requires fresh Clock/Reconciliation/Integrity/Readiness evidence.
M10 must produce zero real Exchange mutation calls.
```

---

# 345. PROJECT_STATUS

```text
Current Milestone: M10
```

---

# 346. WORK-QUEUE

登记：

```text
M10-W01 ... M10-W12
M10-EXIT-B01
```

---

# 347. Risk Register

至少：

```text
DEV_STATIC production leakage
client actor spoofing
SYSTEM superuser leakage
role catalog wildcard drift
audit actor mutability

secret persistence leakage
HTTP wire credential leak
TESTNET/LIVE credential cross-use
credential fallback

exchange balance adoption
external activity adoption
reconciliation false-positive consistency

restriction auto-release
kill-switch vs side-effect race
cause-clear precedence bug
guard arm before authorization

clock stale-as-healthy
clock jump
timezone leakage

risk reservation oversubscription
HWM reset
daily rollover auto-resume
external funds raising capacity

integrity scanner mutation
synthetic Fill repair
INDETERMINATE-as-PASS
critical finding no block

readiness stale reuse
health/readiness collapse
guard/readiness collapse

real mutation SDK accidental invocation
```

---

# 348. M10 Completion Report

Codex完成后必须输出：

```text
Milestone: M10
State:
Source Revision:

Identity:
- authentication mode:
- production OIDC:
- DEV_STATIC guard:
- Principal key:
- ActorContext:
- initiator/effective:
- delegation:
- async propagation:

RBAC:
- catalog version/hash:
- roles:
- permissions:
- actor ceilings:
- Human-only:
- fail-closed:
- SYSTEM_ADMIN:
- role assignment:

Audit Actor:
- snapshot:
- immutability:
- security audit:
- sensitive actions:

Secrets:
- SecretRef:
- providers:
- SecretLease:
- plaintext persistence proof:
- redaction:
- frontend:
- AI boundary:

Credentials:
- Binance profile:
- environment:
- status:
- health:
- rotation:
- suspension/revocation:
- metadata API:
- secret reveal API:

Security Hardening:
- TLS:
- cert verification:
- headers:
- CSRF/CORS:
- Actuator:
- HTTP logging:
- startup validation:

Account:
- ExchangeAccountRef:
- binding:
- ownership:
- snapshot:
- baseline:
- read-only gateway:

Reconciliation:
- lifecycle:
- one-active-run:
- findings:
- external activity:
- balance adequacy:
- hash:
- freshness:
- restart:
- mutation count:

Live Control:
- global capability:
- execution capability:
- persisted mode:
- controlRevision:
- startup reset:

Operational Restrictions:
- overlay:
- cause model:
- precedence:
- latching:
- Kill Switch:
- Re-Arm:
- maintenance:

Production Side-Effect Guard:
- canonical states:
- startup state:
- production ARM behavior:
- test ARM behavior:
- process-local gate:
- M11 boundary contract:

Clock:
- QspClock:
- exchange time:
- DB time:
- health policy:
- UNKNOWN:
- HEALTHY:
- WARNING:
- UNSAFE:
- STALE:
- jump detection:
- restriction integration:

Risk:
- policy:
- version/hash:
- active version:
- activation auth:
- portfolio limits:
- symbol limits:
- activity limits:
- loss limits:
- UTC risk day:
- snapshot:
- HWM:
- reservations:
- concurrency:
- breach:
- Capital Protection:

Integrity:
- rule catalog:
- critical rule set:
- scan modes:
- revision vector:
- findings:
- repairability:
- startup guard:
- restriction integration:
- read-only proof:

Live Readiness:
- status:
- source refs:
- allowNewEntry:
- allowRiskReducingExit:
- reason codes:
- validUntil:
- hash:
- startup:
- re-evaluation:
- execution channel M10 state:

Live Preflight:
- checks:
- PASS/FAIL/INDETERMINATE:
- M10 no-side-effect behavior:

Direct Safety Detection:
- sources:
- restrictions:
- incident linkage:
- recovery:
- no auto release:

Observability:
- metrics:
- health:
- cardinality:
- secret-safe logs:

Restart:
- startup sequence:
- no stale READY:
- no auto enable:
- no auto guard arm:
- fresh evidence:

No-Exchange-Mutation Proof:
- placeOrder calls:
- cancelOrder calls:
- transfer calls:
- withdraw calls:

Tests:
- identity:
- RBAC:
- audit:
- secrets:
- credentials:
- account:
- reconciliation:
- operations:
- guard:
- clock:
- risk:
- integrity:
- readiness:
- cross-gate:
- PostgreSQL:
- architecture:
- security:

Verification:
- commands:
- results:

QSP-15M Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- no LiveExecutionGateway
- no real order submit/cancel
- no private execution stream
- execution channel NOT_CONFIGURED
- Guard cannot production ARM
- no Go-Live approval
- no full 12D postmortem/SLO program
- ...

Deferred To M11:
- Binance LiveExecutionGateway
- persist-before-submit
- clientOrderId
- UNKNOWN recovery
- private stream
- Fill reconciliation
- cancel race
- controlled Testnet acceptance

Deferred Later:
- Production Readiness Review
- Go-Live approval/activation
- launch observation window

Blockers:
- ...

Recommended Next:
- M11 Controlled Live Execution

Ready For Review:
- YES / NO
```

---

# 349. Final Acceptance Criteria

M10必须全部满足：

1. M10 accepted before M11 real mutation。
2. production OIDC。
3. DEV_STATIC production fail。
4. issuer+subject identity。
5. email不是identity key。
6. client actor untrusted。
7. client role untrusted。
8. client permission untrusted。
9. PrincipalAccount。
10. Principal status。
11. ActorType统一。
12. ActorRef。
13. ActorContext。
14. initiator/effective分离。
15. delegation bounded。
16. delegation不能增权。
17. HTTP actor propagation。
18. async actor propagation。
19.业务模块无Spring Security types。
20. RoleCatalogVersion。
21. role catalog hash。
22. explicit permissions。
23. no wildcard SYSTEM_ADMIN。
24. unknown role denies。
25. unknown permission denies。
26. fail-closed authorization。
27. HUMAN ceiling。
28. AI_SESSION ceiling。
29. AUTOMATION ceiling。
30. SYSTEM ceiling。
31. SERVICE ceiling。
32. ANONYMOUS ceiling。
33. human-only actions。
34. LIVE_ENABLE Human-only。
35. RISK_POLICY_ACTIVATE Human-only。
36. KILL_SWITCH_CLEAR Human-only。
37. credential mutation Human-only。
38. Authorization != business gate。
39. AuditActorSnapshot。
40. actor snapshot immutable。
41. rename no history rewrite。
42. revoke no history rewrite。
43. security audit。
44. allow/deny sensitive audit。
45. SecretRef。
46. SecretProvider。
47. SecretLease。
48. purpose bound。
49. consumer bound。
50. safe toString。
51. no plaintext DB。
52. no plaintext Redis。
53. no secret logs。
54. no secret audit。
55. no secret events。
56. no secret metrics。
57. no secret trace。
58. no secret frontend。
59. no secret AI。
60. no secret exception。
61. no generic business getSecret。
62. ENV provider。
63. FILE provider。
64. external SPI。
65. no DB secret provider。
66. CredentialProfile。
67. DRAFT。
68. ACTIVE。
69. ROTATING。
70. SUSPENDED。
71. REVOKED。
72. FAILED。
73. capability metadata。
74. Binance profile refs only。
75. API key secret。
76. TESTNET/LIVE separation。
77. M10 account read only。
78. rotation human-only。
79. no blind activation。
80. revocation blocks future use。
81. redaction。
82. TLS validation。
83. no trust-all。
84. Actuator hardened。
85. security headers。
86. ExchangeAccountRef。
87. account binding。
88. exchange balance != Portfolio。
89. exchange asset != Position。
90. baseline snapshot。
91. read-only gateway。
92. no place order method。
93. no cancel method。
94. no transfer method。
95. no withdraw method。
96. Binance DTO boundary。
97. account freshness。
98. ReconciliationRun。
99. one active account reconciliation。
100. typed findings。
101. external activity detected。
102. no external activity adoption。
103. no balance overwrite。
104. no Position adoption。
105. no synthetic Fill。
106. no reconciliation order submit。
107. bounded retry。
108. auth failure no retry storm。
109. reconciliation freshness。
110. RUNNING blocks entry。
111. INCONSISTENT blocks entry。
112. safe exit separate。
113. LiveTradingControl one model。
114. DISABLED。
115. EXIT_ONLY。
116. ENABLED。
117. global capability false default。
118. execution capability false default。
119. global false overrides。
120. persisted default DISABLED。
121. control revision。
122. actor/reason audit。
123. startup reset。
124. startup reset SYSTEM risk-reducing allowed。
125. OperationalOverlay separate。
126. NONE。
127. ENTRY_BLOCK。
128. EXECUTION_HALT。
129. ACCOUNT_QUARANTINE。
130. overlay reduce-only。
131. restriction causes。
132. most restrictive wins。
133. clear one cause only。
134. latching。
135. kill switch BLOCK_ENTRIES。
136. HALT_STRATEGY_EXECUTION。
137. QUARANTINE_ACCOUNT。
138. restrictive command fast。
139. no Binance dependency kill。
140. stale restrictive no relaxation。
141. ReArm separate。
142. ReArm Human/evidence。
143. ReArm not enable。
144. maintenance restriction。
145. maintenance end no resume。
146. LivePermissionService。
147. action-specific permission。
148. permission structured reasons。
149. permission snapshot。
150. ProductionSideEffectGuard。
151. canonical BLOCKED/ARMED。
152. BLOCKED startup。
153. Guard extra gate。
154. production ARM unavailable M10。
155. test arm profile-scoped。
156. test arm cannot load production。
157. process emergency gate。
158. process gate BLOCKED startup。
159. final mutation boundary contract。
160. qsp.live.execution.enabled false。
161. M10 zero real mutation。
162. QspClock。
163. UTC。
164. no direct Instant.now business。
165. no direct currentTimeMillis business。
166. exchange time observation。
167. DB time observation。
168. midpoint/uncertainty。
169. UNKNOWN clock。
170. HEALTHY。
171. WARNING。
172. UNSAFE。
173. STALE。
174. versioned clock policy。
175. no hardcoded drift。
176. stale not healthy。
177. missing not healthy。
178. jump detect。
179. unsafe entry block。
180. clock no SELL。
181. safe close not mechanically blocked。
182. recovery no rearm。
183. fresh restart sample。
184. LiveRiskPolicy。
185. immutable risk version。
186. one active。
187. policy hash。
188. human activation。
189. AI cannot activate。
190. change classification。
191. tightening。
192. loosening no auto clear。
193. max positions。
194. pending entry limit。
195. utilization limit。
196. min available。
197. symbol budget。
198. symbol exposure。
199. daily open notional。
200. daily open count。
201. daily loss。
202. drawdown。
203. unrealized loss optional。
204. UTC risk day。
205. pending exposure counted。
206. LiveRiskSnapshot。
207. READY risk。
208. NOT_READY risk。
209. STALE risk。
210. INCONSISTENT risk。
211. nonready blocks OPEN。
212. safe close separate。
213. canonical portfolio formulas。
214. HWM durable。
215. HWM monotonic。
216. HWM policy-independent。
217. stale snapshot no HWM increase。
218. external funds no HWM。
219. drawdown formula。
220. daily realized loss formula。
221. risk reservation。
222. one reservation/open intent。
223. risk vs capital reservation separate。
224. atomic admission。
225. no network transaction。
226. concurrency safe。
227. risk ALLOW。
228. ALLOW_WITH_WARNING。
229. REJECT。
230. deterministic violation order。
231. BUY decision preserved on risk reject。
232. no risk auto retry。
233. no TTL blind release。
234. UNKNOWN future contract retains reservation。
235. hard breach restriction。
236. hard breach no liquidation。
237. new day no rearm。
238. Integrity catalog。
239. versioned rules。
240. categories。
241. severity。
242. PASS observation。
243. FAIL observation。
244. INDETERMINATE observation。
245. bounded online scan。
246. startup scan。
247. revision-bounded semantics。
248. no fake global snapshot。
249. finding model。
250. finding dedup。
251. finding episodes。
252. repairability。
253. initial financial rules。
254. initial trading rules。
255. initial risk rules。
256. scanner read-only。
257. no synthetic Fill。
258. no Portfolio mutation。
259. no risk activation scanner。
260. no Live enable scanner。
261. critical finding entry block。
262. recovered no rearm。
263. verification rescan before resolved。
264. LiveReadiness single model。
265. READY。
266. DEGRADED。
267. NOT_READY。
268. allowNewEntry separate。
269. allowRiskReducingExit separate。
270. Champion ref/revision。
271. Market ref。
272. Account ref。
273. Reconciliation ref。
274. Rules ref。
275. Credential ref。
276. Clock ref。
277. Risk ref。
278. Integrity ref。
279. control ref。
280. restriction ref。
281. guard ref。
282. execution channel ref。
283. deterministic readiness。
284. snapshot hash。
285. validUntil。
286. source freshness。
287. no Champion blocks entry。
288. old Position exit without Champion possible。
289. Market not ready blocks entry。
290. account stale blocks entry。
291. reconciliation running blocks entry。
292. credential bad blocks entry。
293. clock unsafe blocks entry。
294. risk nonready blocks entry。
295. integrity blocking blocks entry。
296. guard blocked blocks mutation。
297. execution channel NOT_CONFIGURED M10。
298. M10 production usually NOT_READY。
299. readiness snapshot not lock。
300. timer expiry reevaluation。
301. startup NOT_READY。
302. no old READY reuse。
303. preflight model。
304. PASS。
305. FAIL。
306. INDETERMINATE。
307. preflight no side effect M10。
308. direct safety detector。
309. detector authoritative inputs。
310. auto restriction reduce-only。
311. no auto clear。
312. minimal incident linkage。
313. alert recovered != resolved。
314. resolved != restriction clear。
315. restriction clear != Guard arm。
316. Guard arm != Live enable。
317. metric low cardinality。
318. liveness != app readiness。
319. app readiness != live readiness。
320. detailed health protected。
321. restart sequence safe。
322. no auto enable restart。
323. no auto Guard arm restart。
324. risk reservation recovery。
325. HWM recovery。
326. credential state recovery。
327. integrity finding recovery。
328. reconciliation restart safe。
329. clock restart fresh。
330. cross-gate OPEN evaluation。
331. cross-gate CLOSE evaluation。
332. no everything-green boolean。
333. PostgreSQL authoritative controls。
334. Redis no authorization authority。
335. Redis no financial authority。
336. typed mutation APIs。
337. idempotency。
338. expectedRevision。
339. structured reason。
340. GET side-effect free。
341. no generic status PATCH。
342. frontend conservative UNKNOWN。
343. frontend state matrix。
344. identity tests pass。
345. RBAC tests pass。
346. audit tests pass。
347. secret leak tests pass。
348. credential tests pass。
349. security hardening tests pass。
350. account tests pass。
351. reconciliation tests pass。
352. control tests pass。
353. restriction tests pass。
354. guard tests pass。
355. clock tests pass。
356. risk tests pass。
357. integrity tests pass。
358. readiness tests pass。
359. cross-gate tests pass。
360. zero mutation proof pass。
361. PostgreSQL Testcontainers pass。
362. no H2 sole proof。
363. architecture tests pass。
364. Spring Modulith verify pass。
365. M0–M9 regression pass。
366. `./mvnw verify`实际执行。
367. frontend tests/build if changed。
368. docs更新。
369. runbooks更新。
370. AGENTS更新。
371. PROJECT_STATUS更新。
372. WORK-QUEUE更新。
373. WORK-UNIT-LOG更新。
374. Risk Register更新。
375. Known Deviations显式。
376. QSP-15M requirements登记。
377. 未运行项NOT RUN。
378. 无Q0 silent defer。
379. Completion Report完成。
380. Codex只标READY_FOR_REVIEW。
381. Codex不自行ACCEPTED。
382. no LiveExecutionGateway。
383. no real place order。
384. no real cancel order。
385. no private execution stream。
386. no Go-Live activation。
387. 下一步只推荐M11。
```

---

# 350. Final Constraint

M10 必须实现一个非常重要的系统状态：

```text
QSP 已经知道“什么时候绝对不能真钱下单”
但 QSP 还没有真钱下单能力
```

这是有意设计，不是“功能没做完”。

必须先完成：

```text
Identity
→ 谁在操作？

RBAC / Actor Ceiling
→ 他是否有权？

AuditActorSnapshot
→ 当时到底是谁、拥有什么权？

Secret/Credential Boundary
→ authenticated adapter如何使用secret而不泄露？

Account Snapshot
→ Exchange实际上有什么？

Reconciliation
→ Exchange事实和QSP事实是否一致？

ClockHealth
→ 当前时间依据是否可信？

LiveRisk
→ 即使系统健康，最多允许承担多少风险？

Operational Integrity
→ 财务/订单/Reservation事实是否内部一致？

LiveTradingControl
→ Human当前基础意图是什么？

OperationalRestriction
→ 系统当前是否因风险事实被收紧？

ProductionSideEffectGuard
→ 最终技术边界是否允许生产mutation？

LiveReadiness
→ 当前完整事实是否足够可信？
```

但最后仍必须：

```text
M10
→ no real Exchange mutation
```

Identity 必须始终：

```text
authenticated HUMAN
→ explicit Permission
→ Actor-Type Ceiling
→ independent business safety gate
→ immutable audit
```

绝不能：

```text
frontend hides button
→ secure
```

Secret 必须始终：

```text
SecretRef
→ bounded SecretLease
→ adapter
→ discard
```

绝不能：

```text
secret
→ DB / Redis / logs / frontend / AI
```

Account 必须始终：

```text
Exchange facts
≠ QSP ownership
```

所以：

```text
extra exchange USDT
≠ QSP capital increase

external BTC
≠ QSP Position
```

Operational Safety 必须遵循：

```text
restriction can happen fast
permission restoration must require fresh evidence
```

因此：

```text
problem recovered
≠ restriction cleared
```

Kill Switch 必须：

```text
block future unsafe QSP side effects
```

而不是：

```text
rewrite exchange truth
sell everything
pretend orders cancelled
```

Risk 必须：

```text
before exposure
→ project
→ reserve risk
→ reserve capital
→ admit
```

而不是等Fill后才发现超限。

即使未来真实Fill超限：

```text
Fill remains truth
→ future exposure restricted
```

Clock必须：

```text
UNKNOWN/STALE/UNSAFE
→ not green
```

Integrity必须：

```text
observe
→ compare
→ finding
→ restriction
→ recovery/repair through authority
→ re-scan
```

绝不能：

```text
scanner detects missing Fill
→ scanner creates Fill
```

统一LiveReadiness必须能够明确说明：

```text
exactly which fact blocks entry
```

而不是：

```text
everythingLooksFine = false
```

ProductionSideEffectGuard 必须在M10就存在，并且：

```text
startup = BLOCKED
production ARM = impossible in M10
```

这样M11加入真实网络mutation时，不会出现：

```text
adapter exists
but guard does not
```

最终 M10 必须自动、重复证明：

```text
为什么OIDC认证成功仍不等于可以Enable Live？
为什么SYSTEM_ADMIN不能天然拥有Live权限？
为什么AI即使被错误分配Role仍无法Live/Risk/Credential治理？
为什么SecretRef可以持久化而Secret Value绝不可以？
为什么拿到Exchange credential仍不代表Live Ready？
为什么Exchange余额不能直接覆盖Portfolio？
为什么Reconciliation不能自动采用外部BTC？
为什么Account不一致时不能因为Risk健康就下单？
为什么Risk健康时也不能绕过OperationalRestriction？
为什么Kill Switch恢复条件消失后仍不能自动恢复权限？
为什么Clock样本过期必须从HEALTHY变STALE？
为什么新UTC日不能自动清昨天的risk restriction？
为什么Critical Integrity finding恢复后还要Verification + Re-Arm？
为什么LiveReadiness READY仍不是一个永久Lock？
为什么Guard BLOCKED必须独立于LiveTradingControl？
为什么M10 production绝不能ARM Guard？
为什么M10测试必须证明placeOrder/cancelOrder调用次数严格为0？
```

只有当这些问题都由：

```text
domain model
database constraints
hashes
typed reason codes
authorization
restrictions
freshness
tests
```

而不是靠开发者自觉回答，QSP 才真正达到进入：

```text
M11 — Controlled Live Execution
```

的安全成熟度。
