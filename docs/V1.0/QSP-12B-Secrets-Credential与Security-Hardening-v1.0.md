# QSP-12B Secrets、Credential 与 Security Hardening v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Secret Management / Credential Boundary / Security Hardening / Redaction / Secure Configuration  
> **Primary Areas**: `common.security`, `infrastructure.security`, exchange/AI/OIDC adapters  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03B-Binance行情网关-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-11A-AI-Research-Context与Research-Memory-v1.0.md`
> - `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`

---

# 1. Objective

12A 已经解决：

```text
谁在执行？
他/它有什么权限？
为什么允许或拒绝？
如何保留 Actor / Delegation / Audit lineage？
```

12B 正式解决：

```text
QSP 的密钥、密码、Token、Exchange API Secret、AI Provider Key、
OIDC Client Secret、Database Password 到底放在哪里？
业务代码如何使用它们而不泄露？
怎样确保 Secret 不进入 PostgreSQL、Redis、日志、异常、事件、
前端、AI Prompt、Research Memory、Metric、Trace？
怎样做 credential 轮换、失效、刷新、重新加载和故障降级？
怎样避免 Debug 日志、HTTP client logging、Actuator、配置端点、
线程 dump、错误响应或序列化无意暴露敏感值？
怎样建立生产环境的 HTTP/TLS/Headers/Outbound Client 安全基线？
```

正式边界：

```text
Secret Source
→ SecretProvider
→ SecretRef
→ bounded Secret Materialization
→ Credential Adapter
→ outbound authenticated operation
→ discard / zero best-effort
```

业务模型：

```text
stores SecretRef / CredentialProfileRef
never secret plaintext
```

核心原则：

> **Secret 是运行时能力，不是业务数据。QSP 业务层只知道“需要哪个 credential capability”，不持久化、不返回、不记录真正的 Secret；明文 Secret 只能在最小、最短、受控的 adapter 边界内出现。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Secret
≠ Config Value

SecretRef
≠ Secret Value

CredentialProfile
≠ Credential Material

Credential Metadata
≠ Credential Secret

Authentication Credential
≠ Authorization Permission

Exchange Credential
≠ Exchange Account Domain Fact

AI Provider Credential
≠ AI Research Context

OIDC Client Secret
≠ Human Principal Identity

Secret Rotation
≠ Business Configuration Mutation

Secret Availability
≠ Trading Readiness

SecretProvider
≠ Secret Database

Redaction
≠ Encryption

Encryption
≠ Authorization

TLS
≠ Application Authorization
```

---

# 3. Core Invariants

必须永久成立：

```text
secret plaintext
must never be persisted in PostgreSQL

secret plaintext
must never be persisted in Redis

secret plaintext
must never be written to application logs

secret plaintext
must never be written to audit logs

secret plaintext
must never appear in metrics

secret plaintext
must never appear in tracing attributes

secret plaintext
must never appear in domain/application events

secret plaintext
must never be returned to frontend

secret plaintext
must never enter AI prompts

secret plaintext
must never enter Research Context

secret plaintext
must never enter Research Memory

secret plaintext
must never be included in exception messages

secret plaintext
must never be included in `toString()`

secret plaintext
must never be included in hash/debug dumps intended for audit

business modules
must store only SecretRef / CredentialProfileRef

secret access
must be least-privilege and purpose-bound

production credential loading
must fail closed when required secret is missing

secret provider failures
must not silently substitute fake/default credentials

credential rotation
must be auditable without logging the secret

credential revocation
must stop future authenticated side effects

AI / Research tools
must have no secret-read capability

frontend
must have no API that reads plaintext secret

Actuator/config endpoints
must not expose secret values

PostgreSQL
= credential metadata source of truth

external secret source / mounted secret
= secret material source of truth

Redis
must not be used as secret material store
```

---

# 4. Scope

本规格定义：

```text
SecretClassification
SecretAlias
SecretRef
SecretProvider
SecretMaterial
SecretLease
SecretPurpose
SecretAccessContext
CredentialProfile
CredentialType
CredentialStatus
CredentialCapability
ExchangeCredentialProfile
AIProviderCredentialProfile
OidcClientCredentialProfile
DatabaseCredentialProfile
secret provider implementations
environment/file/external source policy
credential materialization
credential rotation
credential revocation
credential health
credential metadata
redaction
safe exception handling
safe HTTP logging
safe serialization
configuration sanitization
Actuator hardening
HTTP security headers
TLS requirements
outbound client TLS
proxy trust
CORS baseline
CSRF alignment
cookie/session security integration
request size/time limits
rate-limit hooks
SSRF hardening for configurable URLs
webhook/signature hooks if later used
dependency/serialization hardening
sensitive memory handling
frontend restrictions
API restrictions
events
persistence
observability
tests
acceptance criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
full enterprise secret vault product
custom HSM
custom KMS
custom PKI
certificate authority
automatic cloud IAM provisioning
automatic exchange API-key creation
automatic Binance key rotation
automatic OIDC secret rotation
automatic database password rotation
hardware-backed key attestation
secret sharing / Shamir
cryptographic signing service
client-side encryption product
DLP platform
WAF product
IDS/IPS
SIEM product
generic API gateway
zero-trust network mesh
service mesh
automatic dependency patching
penetration-testing framework
```

---

# 6. Secret Classification

正式：

```text
SecretClassification
├── CREDENTIAL
├── TOKEN
├── PASSWORD
├── PRIVATE_KEY
├── CLIENT_SECRET
├── API_SECRET
├── SESSION_SECRET
└── OTHER_SECRET
```

---

# 7. Sensitive But Not Secret

以下通常是敏感 metadata，但不是 Secret：

```text
exchange account id
API key identifier / key id
credential profile id
OIDC issuer
database hostname
AI provider name
credential rotation timestamp
masked key suffix
```

仍需最小化暴露。

---

# 8. Secret Purpose

正式：

```text
SecretPurpose
├── EXCHANGE_AUTHENTICATION
├── AI_PROVIDER_AUTHENTICATION
├── OIDC_CLIENT_AUTHENTICATION
├── DATABASE_AUTHENTICATION
├── REDIS_AUTHENTICATION
├── APPLICATION_SESSION
└── INTERNAL_INTEGRATION
```

---

# 9. Secret Alias

业务配置使用稳定逻辑名：

```text
SecretAlias
```

例如：

```text
BINANCE_LIVE_PRIMARY_API_KEY
BINANCE_LIVE_PRIMARY_API_SECRET
OPENAI_RESEARCH_API_KEY
OIDC_CLIENT_SECRET
POSTGRES_PASSWORD
REDIS_PASSWORD
```

---

# 10. Alias Is Not Secret

Alias 可以持久化/审计。

---

# 11. Alias Naming

只允许：

```text
[A-Z0-9_]+
```

并设置最大长度。

---

# 12. SecretRef

正式：

```text
SecretRef
├── alias
├── purpose
├── providerType
├── providerLocationRef
├── versionRef nullable
└── refHash
```

---

# 13. Provider Location Ref

它是：

```text
logical provider locator
```

不是 Secret。

例如：

```text
env:QSP_BINANCE_API_SECRET
file:/run/secrets/qsp-binance-api-secret
vault:qsp/prod/binance#secret
```

---

# 14. Location Privacy

API/UI 默认只展示：

```text
alias
provider type
version metadata
```

不需要展示完整 provider path。

---

# 15. SecretRef Hash

覆盖：

```text
alias
purpose
provider type
provider location logical ref
versionRef
```

---

# 16. SecretRef Does Not Contain

绝不包含：

```text
secret value
token
password
private key bytes
```

---

# 17. SecretProvider

核心接口建议：

```java
public interface SecretProvider {

    SecretProviderType type();

    SecretLease resolve(
        SecretRef secretRef,
        SecretAccessContext accessContext
    );
}
```

---

# 18. Secret Provider Type

V1：

```text
ENVIRONMENT
FILE_MOUNT
EXTERNAL_SECRET_STORE
```

---

# 19. ENVIRONMENT

适合：

```text
development
CI/test
simple deployment injection
```

---

# 20. FILE_MOUNT

适合 Docker/production：

```text
read-only mounted secret file
```

例如：

```text
/run/secrets/...
```

---

# 21. EXTERNAL_SECRET_STORE

正式抽象保留：

```text
Vault / cloud secret manager / equivalent
```

V1 可只提供 adapter SPI，不强制某云厂商实现。

---

# 22. No Database Secret Provider

正式禁止：

```text
POSTGRES_SECRET_PROVIDER
REDIS_SECRET_PROVIDER
```

用于存放 secret plaintext。

---

# 23. Secret Material

只存在于 adapter/runtime 短生命周期：

```text
SecretMaterial
```

---

# 24. SecretMaterial Representation

优先：

```text
char[]
byte[]
```

避免：

```text
long-lived String
```

---

# 25. Reality Note

Java 无法保证：

```text
perfect zeroization
```

因为：

```text
GC
copies
library conversions
```

但实现应：

```text
minimize lifetime
minimize copies
best-effort clear arrays
```

---

# 26. SecretLease

建议：

```text
SecretLease implements AutoCloseable
```

---

# 27. SecretLease Fields

```text
SecretLease
├── material
├── resolvedVersion nullable
├── providerType
├── resolvedAt
├── expiresAt nullable
└── close()
```

---

# 28. SecretLease `toString`

必须返回：

```text
[REDACTED_SECRET_LEASE]
```

---

# 29. SecretMaterial `toString`

必须：

```text
[REDACTED]
```

---

# 30. Secret Access Context

正式：

```text
SecretAccessContext
├── consumerComponent
├── purpose
├── credentialProfileId nullable
├── actorType
├── correlationId
└── accessContextHash
```

---

# 31. Secret Consumer Component

使用 allowlist：

```text
BINANCE_ORDER_GATEWAY
BINANCE_ACCOUNT_GATEWAY
AI_MODEL_GATEWAY
OIDC_CLIENT
DATABASE_BOOTSTRAP
REDIS_CLIENT
SESSION_SECURITY
```

---

# 32. Secret Access Is Adapter-Only

业务模块：

```text
strategy
research
portfolio
backtest
```

不得直接调用 `SecretProvider`。

---

# 33. Secret Access Module Boundary

推荐：

```text
infrastructure.security
```

定义 resolver。

具体 adapter：

```text
trading.internal.binance
ai.internal.provider
```

通过受控 facade 获取 credential material。

---

# 34. No Generic `getSecret(String key)` In Business Layer

禁止公开：

```java
String getSecret(String name);
```

给任意模块。

---

# 35. Purpose Binding

如果：

```text
SecretRef.purpose = AI_PROVIDER_AUTHENTICATION
```

不能由：

```text
BINANCE_ORDER_GATEWAY
```

resolve。

---

# 36. Consumer Binding

`SecretAccessPolicy` 必须检查：

```text
consumer ↔ purpose
```

---

# 37. Secret Access Decision

```text
ALLOW
DENY
```

---

# 38. Secret Access Audit

记录：

```text
alias
purpose
consumer
provider type
resolved version metadata
result
reason
```

绝不记录 value。

---

# 39. Secret Access Frequency

避免每个 request：

```text
re-read secret source
```

但缓存必须谨慎。

---

# 40. Secret Cache

若实现：

```text
bounded in-memory only
```

---

# 41. No Redis Secret Cache

禁止。

---

# 42. In-Memory Cache Policy

可配置：

```text
max entries
TTL
refresh
invalidate
```

---

# 43. Cache Entries

保存最短必要形式。

Rotation 后必须可：

```text
invalidate
```

---

# 44. Credential Profile

业务/运维 metadata：

```text
CredentialProfile
├── credentialProfileId
├── name
├── credentialType
├── status
├── capability
├── secretRefs
├── environment
├── providerMetadata
├── createdAt
├── updatedAt
├── rowVersion
└── profileHash
```

---

# 45. Credential Type

V1：

```text
BINANCE_SPOT_API
AI_PROVIDER_API
OIDC_CLIENT
POSTGRES
REDIS
APPLICATION_SESSION
```

---

# 46. Credential Status

```text
DRAFT
ACTIVE
ROTATING
SUSPENDED
REVOKED
FAILED
```

---

# 47. DRAFT

metadata已建立，但不能用于 authenticated side effect。

---

# 48. ACTIVE

允许目标 adapter 使用。

---

# 49. ROTATING

允许受控双版本/切换流程。

---

# 50. SUSPENDED

临时不允许新 authenticated operation。

---

# 51. REVOKED

永久不可使用。

---

# 52. FAILED

credential health/resolve持续失败。

不能自动回 ACTIVE，除非明确恢复流程。

---

# 53. Credential Capability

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

# 54. Capability Is Metadata

QSP 不能仅根据：

```text
credential says ORDER_SUBMIT
```

就认为 exchange 端真实 permission 一定如此。

---

# 55. Exchange Permission Verification

如 API 支持：

```text
query actual permission metadata
```

可做 readiness check。

否则只能：

```text
configured expectation
```

---

# 56. Credential Profile Stores Only Refs

例如 Binance：

```text
apiKeyRef
apiSecretRef
```

不能存：

```text
apiKey value
apiSecret value
```

---

# 57. API Key Is Also Secret

即使 API key 常被视为 identifier，

QSP V1 仍按：

```text
secret material
```

处理。

---

# 58. Binance Credential Profile

建议 metadata：

```text
BinanceCredentialProfile
├── credentialProfileId
├── apiKeyRef
├── apiSecretRef
├── expectedPermissions
├── accountEnvironment
├── status
└── profileHash
```

---

# 59. Binance Account Environment

```text
TESTNET
LIVE
```

---

# 60. Testnet Credential Must Not Be Live

正式检查：

```text
profile.environment
```

---

# 61. Live Credential Must Not Be Used In Testnet Adapter

同理。

---

# 62. Credential Binding To Account

Exchange Account 可保存：

```text
credentialProfileId
```

不是 secret。

---

# 63. Credential Binding To Live Trading

Live execution需要：

```text
ACTIVE compatible credential profile
```

且仍需：

```text
Live Enabled
Production Acceptance
Risk
Readiness
TradeEligibility
```

---

# 64. Secret Availability Is Not Live Authorization

拿到 Binance key：

```text
≠ allowed to trade
```

---

# 65. AI Provider Credential

建议：

```text
AIProviderCredentialProfile
├── credentialProfileId
├── provider
├── apiKeyRef
├── organizationRef nullable
├── projectRef nullable
├── allowedModelPolicy
├── status
└── profileHash
```

---

# 66. AI Key Never Enters Research Context

AI 调用 adapter 使用 credential。

Prompt/context 不包含 key。

---

# 67. AI Provider HTTP Headers

例如：

```text
Authorization
api-key
x-api-key
```

必须统一 redaction。

---

# 68. OIDC Client Credential

```text
OidcClientCredentialProfile
├── clientId
├── clientSecretRef nullable
├── issuer
├── redirectPolicy
├── status
└── profileHash
```

---

# 69. Client ID Is Not Necessarily Secret

可持久化。

---

# 70. Client Secret Is Secret

仅通过 SecretRef。

---

# 71. Database Credential

Spring Boot datasource password：

推荐从：

```text
environment/file/external provider
```

在 bootstrap infrastructure 层注入。

---

# 72. Database Password Does Not Enter Application Domain

---

# 73. Redis Credential

同理。

---

# 74. Session Secret

如果 session/security implementation 需要 signing/encryption secret：

必须：

```text
SecretRef
```

---

# 75. Secret Configuration Binding

Spring property 中只能出现：

```text
alias/provider locator
```

生产不允许：

```yaml
api-secret: real_secret_value
```

提交到配置文件。

---

# 76. Repository Secret Scan

CI 应至少检查：

```text
known secret file patterns
private key headers
common API key patterns
```

---

# 77. Secret Scan Is Defense-In-Depth

不能保证发现所有 Secret。

---

# 78. `.gitignore`

必须覆盖：

```text
.env
.env.*
secrets/
*.pem
*.key
local-secret*
```

但允许：

```text
.env.example
```

只包含 placeholder。

---

# 79. Example Config

只能：

```text
QSP_BINANCE_API_SECRET=<set-outside-repo>
```

不得放真实值。

---

# 80. Docker Compose

本地可支持：

```text
env_file
file-mounted secrets
```

---

# 81. Production Recommendation

优先：

```text
FILE_MOUNT
or EXTERNAL_SECRET_STORE
```

---

# 82. Environment Provider Production Policy

不绝对禁止环境变量，因为部署系统可能安全注入。

但必须：

```text
explicit production policy
```

决定是否允许。

---

# 83. SecretProviderPolicy

```text
SecretProviderPolicy
├── allowedProviderTypesByEnvironment
├── forbiddenAliases
├── cachePolicy
├── rotationPolicy
├── accessAuditPolicy
└── policyHash
```

---

# 84. Production Fail Closed

如果 alias provider 不在允许类型：

```text
startup/readiness failure
```

---

# 85. Secret Resolution Failure

结果：

```text
SECRET_NOT_FOUND
SECRET_PROVIDER_UNAVAILABLE
SECRET_ACCESS_DENIED
SECRET_VERSION_NOT_FOUND
SECRET_FORMAT_INVALID
```

---

# 86. No Default Secret

禁止：

```text
secret missing
→ use "changeme"
```

---

# 87. No Empty Secret

生产：

```text
blank
```

视为 invalid。

---

# 88. Secret Format Validation

只验证必要结构：

```text
non-empty
length range
expected encoding if required
```

不记录 value。

---

# 89. Credential Health

定义：

```text
CredentialHealth
├── profileId
├── status
├── checkedAt
├── providerReachable
├── secretsResolvable
├── remoteAuthenticationValid nullable
├── capabilityCheck nullable
├── reasonCodes
└── healthHash
```

---

# 90. Health Status

```text
UNKNOWN
HEALTHY
DEGRADED
UNHEALTHY
```

---

# 91. Health Does Not Reveal Secret

---

# 92. Binance Credential Health

可以检查：

```text
signed account endpoint
server time
permission metadata if available
```

但不得：

```text
place order
```

作为健康检查。

---

# 93. AI Credential Health

可以：

```text
provider auth validation / lightweight model-list endpoint
```

如 provider支持。

不应产生昂贵推理默认。

---

# 94. OIDC Credential Health

验证：

```text
metadata/client setup
```

不记录 client secret。

---

# 95. Health Check Rate Limit

不能频繁打远端。

---

# 96. Credential Rotation

正式 lifecycle：

```text
ACTIVE(old)
→ ROTATING
→ validate new secret version
→ switch active version
→ invalidate old cache
→ ACTIVE(new)
→ revoke old externally
```

---

# 97. Rotation Is Metadata + Provider Operation

QSP V1 不负责：

```text
create Binance API key
rotate DB password automatically
```

---

# 98. Rotation Input

Operator 更新：

```text
external secret source
```

或 version ref。

---

# 99. Rotation Command

建议：

```text
BeginCredentialRotationCommand
ValidateCredentialRotationCommand
ActivateCredentialVersionCommand
CompleteCredentialRotationCommand
AbortCredentialRotationCommand
```

---

# 100. Rotation Authorization

需要：

```text
credential-management permission
```

建议后续扩充 12A：

```text
CREDENTIAL_READ_METADATA
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE
```

---

# 101. Human-Only Credential Mutation

正式：

```text
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE
```

必须 HUMAN。

---

# 102. AI Cannot Rotate Credential

---

# 103. Automation Cannot Rotate Credential V1

---

# 104. Rotation Record

```text
CredentialRotationRecord
├── rotationId
├── credentialProfileId
├── oldVersionRef nullable
├── newVersionRef nullable
├── status
├── validationResult
├── actorSnapshotId
├── startedAt
├── completedAt nullable
└── rotationHash
```

---

# 105. Rotation Record Stores No Secret

---

# 106. Rotation Status

```text
STARTED
VALIDATING
READY_TO_ACTIVATE
ACTIVATED
COMPLETED
ABORTED
FAILED
```

---

# 107. Rotation Validation

至少：

```text
new secret resolvable
format valid
remote authentication valid if supported
expected environment/account matches
required capabilities acceptable
```

---

# 108. No Blind Activate

新 secret 未 validation：

```text
cannot ACTIVE
```

---

# 109. Rotation Atomicity

QSP metadata active version切换必须：

```text
atomic
```

---

# 110. Network Transaction

远端 validation 不放在 DB transaction 中。

---

# 111. Concurrent Rotation

同 CredentialProfile：

```text
only one active rotation
```

---

# 112. Credential Revocation

QSP 内：

```text
status = REVOKED
```

阻止未来使用。

---

# 113. External Revocation

Exchange/provider端撤销：

```text
operator/provider responsibility
```

QSP 可以提供：

```text
checklist/status
```

不声称已完成，除非 provider API明确成功。

---

# 114. Revoked Credential Cache

必须立即 invalidate。

---

# 115. Suspended Credential

不允许新 side effect。

---

# 116. Existing In-Flight Request

无法保证撤回已发出网络 request。

Audit 必须准确记录。

---

# 117. Credential Readiness

Live readiness可消费：

```text
CredentialHealth
```

---

# 118. Credential Failure During Live

应触发：

```text
execution/reconciliation readiness degradation
```

但具体 Live safety状态由既有 Live spec负责。

---

# 119. No Credential Auto-Fallback

如果 primary key失效：

```text
do not silently switch to another credential profile
```

除非未来明确 HA credential policy。

---

# 120. Why

防止：

```text
unexpected account / permission / environment
```

---

# 121. Secret Redaction

统一：

```text
SensitiveValueRedactor
```

---

# 122. Redaction Targets

至少：

```text
Authorization header
Proxy-Authorization
Cookie
Set-Cookie
X-Api-Key
api-key
x-api-key
client_secret
password
passwd
token
access_token
refresh_token
id_token
secret
apiSecret
privateKey
```

---

# 123. Case Insensitive

Header/property name匹配：

```text
case-insensitive
```

---

# 124. Redaction Output

统一：

```text
[REDACTED]
```

---

# 125. Partial Masking

仅对非-secret identifier 可：

```text
abc...xyz
```

真正 secret 不做：

```text
last 4
```

默认。

---

# 126. Why No Partial Secret Logging

部分泄漏也可能提高攻击价值。

---

# 127. Safe Exceptions

定义：

```text
SecretSafeException
```

或错误构造规则：

```text
message contains alias/reason
never value
```

---

# 128. Example

允许：

```text
Failed to resolve secret alias BINANCE_LIVE_PRIMARY_API_SECRET
```

禁止：

```text
Failed to use secret sk-abc123...
```

---

# 129. HTTP Client Logging

生产禁止：

```text
full request/response headers
full body logging
```

对 authenticated clients。

---

# 130. Wire Logging

例如：

```text
reactor.netty.http.client DEBUG
Apache wire
OkHttp BODY logging
```

生产必须禁用或严格redact。

---

# 131. Binance Request Query

签名 request 可能包含：

```text
signature
timestamp
recvWindow
```

`signature` 视为敏感。

不记录完整 URL query。

---

# 132. AI Request Body

Prompt 本身可能含：

```text
research-sensitive data
```

虽然不是 Secret，也应按 11A policy限制 logging。

---

# 133. OIDC Tokens

禁止日志。

---

# 134. Database URL

如果 URL 内嵌 password：

```text
never log raw JDBC URL
```

---

# 135. Config Logging

禁止 startup dump 全部：

```text
Environment
System properties
all config values
```

---

# 136. Spring Boot Actuator

生产：

```text
env
configprops
heapdump
logfile
mappings
beans
```

默认不公开。

---

# 137. Required Actuator Endpoints

建议只开放：

```text
health
info
metrics/prometheus as configured
```

并按网络/认证策略保护。

---

# 138. `/env` Sanitization Is Not Enough

最安全：

```text
do not expose
```

---

# 139. Heap Dump

可能包含 Secret material。

生产：

```text
no unauthenticated heapdump endpoint
```

---

# 140. Thread Dump

可能包含 request metadata。

谨慎保护。

---

# 141. Error Response

前端 API 错误只返回：

```text
error code
safe message
correlationId
```

---

# 142. No Stack Trace To Client Production

---

# 143. Server Logs

stack trace可以有，

但必须确保：

```text
exceptions do not embed secret
```

---

# 144. Serialization Guard

`SecretMaterial`：

```text
@JsonIgnore
```

或禁止成为 API DTO。

---

# 145. Secret DTO Ban

正式禁止：

```text
SecretValueResponse
CredentialSecretDto
```

---

# 146. Frontend Secret Ban

`unm` 中不得：

```text
store API keys
render API keys
persist API keys to localStorage
```

---

# 147. Browser DevTools

由于 secret从不发前端：

```text
network payload should not contain it
```

---

# 148. AI Context Secret Ban

11A Context Builder 必须有：

```text
secret-aware deny list
```

---

# 149. AI Tool Secret Ban

11E ToolRegistry：

```text
no secret capability
```

---

# 150. Research Memory Secret Ban

Memory validator：

```text
reject/redact known secret patterns
```

---

# 151. Audit Secret Ban

Audit details：

```text
alias/reference only
```

---

# 152. Event Secret Ban

Events：

```text
CredentialRotatedEvent
```

只能：

```text
profileId
oldVersionRef
newVersionRef
status
```

不能 value。

---

# 153. Metrics Secret Ban

Metrics tag绝不：

```text
secret alias path
token
credential value
```

Alias本身如高基数，也不建议作为 tag。

---

# 154. Tracing Secret Ban

OpenTelemetry attributes不能：

```text
authorization header
query signature
cookie
prompt with credentials
```

---

# 155. Logging Guard Tests

需要：

```text
capture logs
inject sentinel secret
assert sentinel absent
```

---

# 156. Sentinel Secret

测试例如：

```text
QSP_TEST_SECRET_DO_NOT_LOG_9F8E...
```

---

# 157. Security Hardening — TLS

生产外部访问必须：

```text
HTTPS/WSS/TLS
```

---

# 158. Binance

正式：

```text
https
wss
```

不允许：

```text
http
ws
```

生产。

---

# 159. AI Provider

生产必须 HTTPS。

---

# 160. OIDC

Issuer/authorization/token endpoints必须 HTTPS，

开发 localhost例外可配置。

---

# 161. Certificate Verification

默认：

```text
enabled
```

---

# 162. No Trust-All

禁止：

```text
trustAllCertificates
hostnameVerification=false
```

生产。

---

# 163. Custom CA

如果需要：

```text
explicit truststore
```

不使用 trust-all。

---

# 164. TLS Version

遵循 JVM 当前安全默认。

不要硬编码旧：

```text
TLSv1.0
TLSv1.1
```

---

# 165. Outbound Timeout

所有远端 client：

```text
connect timeout
read/response timeout
```

必须设置。

---

# 166. No Infinite Network Wait

---

# 167. HTTP Redirects

Authenticated API client：

```text
disable automatic cross-host redirect
```

或严格限制。

---

# 168. Why

避免 Authorization Header 被转发到恶意 host。

---

# 169. Proxy Trust

如果 QSP 在 reverse proxy 后：

```text
trusted proxy policy
```

必须明确。

---

# 170. Forwarded Headers

不要无条件信任互联网传入：

```text
X-Forwarded-For
X-Forwarded-Proto
Forwarded
```

---

# 171. Secure Cookie Behind Proxy

必须正确识别：

```text
external HTTPS
```

但基于可信 proxy。

---

# 172. HSTS

生产 HTTPS 可启用：

```text
Strict-Transport-Security
```

由部署拓扑决定在 proxy还是应用层。

---

# 173. Security Headers

生产 Web 建议：

```text
X-Content-Type-Options: nosniff
Referrer-Policy
Content-Security-Policy
frame-ancestors / X-Frame-Options
Permissions-Policy
```

---

# 174. CSP

Vue SPA 初始可采用保守策略。

若 Element Plus/ECharts需要特殊资源：

```text
explicit allow
```

不使用：

```text
unsafe-eval
```

除非有明确理由和审计。

---

# 175. Frame Protection

默认：

```text
deny same/foreign framing
```

如果无嵌入需求。

---

# 176. MIME Sniffing

禁用。

---

# 177. Referrer Policy

避免敏感路径/query泄露。

---

# 178. CORS

沿用 12A：

```text
explicit allowed origins
```

---

# 179. CSRF

Cookie Session：

```text
state-changing API protected
```

---

# 180. Request Body Limits

配置：

```text
max request size
max upload size
```

防止资源滥用。

---

# 181. JSON Limits

对外 JSON：

```text
nesting depth
string length
collection size
```

可使用框架限制。

---

# 182. AI Artifact Payload Limits

11A/11E：

```text
max prompt/context/artifact size
```

---

# 183. WebSocket/SSE Limits

限制：

```text
connections per user/IP where feasible
buffer size
event backlog
```

---

# 184. Rate-Limit Hook

12B 定义基础 hook：

```text
SecurityRateLimitPort
```

V1 可仅对敏感 endpoint：

```text
login callbacks
role changes
credential operations
Live controls
```

做轻量限制。

---

# 185. No Giant Distributed Rate Limiter V1

无需引入：

```text
API gateway
Redis token bucket cluster
```

除非实际需要。

---

# 186. Failed Auth Throttling

OIDC 大部分由 IdP负责。

QSP 仍应防：

```text
callback abuse
session endpoint abuse
```

---

# 187. SSRF Hardening

QSP 有可配置外部 URL：

```text
OIDC issuer
AI provider base URL
future webhook/provider endpoint
```

---

# 188. URL Policy

生产：

```text
scheme allowlist
host allowlist or configured trusted endpoints
no user-controlled arbitrary URL
```

---

# 189. AI Cannot Choose Provider URL

AI provider base URL：

```text
operator config only
```

---

# 190. Research Artifact URL

若未来 artifact含 URL：

```text
not automatically fetched by backend
```

---

# 191. Local Address Blocking

如果存在通用 fetcher：

V1 不应有。

未来必须考虑：

```text
localhost
link-local
metadata service IP
private ranges
DNS rebinding
```

---

# 192. Redirect SSRF

不能允许 approved public URL 302 到：

```text
metadata/internal
```

未经重新验证。

---

# 193. File Path Hardening

FILE_MOUNT SecretProvider：

```text
configured base directories
```

---

# 194. No Arbitrary File Read

Alias 不能带：

```text
../../
```

---

# 195. Symlink Policy

生产推荐：

```text
resolve real path
ensure within allowed base
```

---

# 196. File Permission Check

可检查：

```text
owner-readable
not world-writable
```

平台兼容允许 warning/strict policy。

---

# 197. Secret File Newline

常见 Docker secret末尾 newline：

```text
trim one terminal newline only if provider policy says
```

不能任意：

```text
trim whitespace
```

破坏 secret。

---

# 198. Environment Variable Enumeration

不要把：

```text
System.getenv()
```

全量输出日志/Actuator。

---

# 199. Secret Alias Lookup

只能解析：

```text
registered SecretRef
```

不允许 AI/user输入任意 env var name来读取。

---

# 200. Credential Metadata API

只返回：

```text
profileId
name
type
status
capabilities
environment
provider type
version metadata
health
rotation timestamps
```

---

# 201. It Never Returns

```text
api key
secret key
token
password
private key
full provider secret path
```

---

# 202. Credential Permissions

补充 12A PermissionCode：

```text
CREDENTIAL_READ_METADATA
CREDENTIAL_CREATE_PROFILE
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE
CREDENTIAL_HEALTH_CHECK
```

---

# 203. Credential Mutations Human-Only

至少：

```text
CREATE_PROFILE
ROTATE
SUSPEND
REVOKE
```

必须 HUMAN。

---

# 204. Role Mapping Recommendation

`SYSTEM_ADMIN` 可显式拥有：

```text
CREDENTIAL_READ_METADATA
CREDENTIAL_CREATE_PROFILE
CREDENTIAL_ROTATE
CREDENTIAL_SUSPEND
CREDENTIAL_REVOKE
CREDENTIAL_HEALTH_CHECK
```

---

# 205. LIVE_ADMIN Does Not Automatically Get Credential Rotation

如需要：

```text
assign SYSTEM_ADMIN or dedicated future security role
```

---

# 206. Why

credential administration：

```text
security administration
```

不等于交易操作。

---

# 207. Secret Access Actor

底层 adapter的 secret resolve通常：

```text
effectiveActor = SYSTEM / service-internal adapter
```

但 AuditContext 保留：

```text
causation chain
```

例如 Human Live action触发 signed request。

---

# 208. No Human Read Secret

即使 SYSTEM_ADMIN：

```text
no plaintext read endpoint
```

---

# 209. Secret Update Mechanism

QSP API 不接收 plaintext secret V1。

Operator 在：

```text
external secret source
```

更新 value。

QSP API 只：

```text
update/activate SecretRef version metadata
```

---

# 210. Why

避免：

```text
secret through browser/API/access log
```

---

# 211. Development Exception

DEV only 可从：

```text
environment
```

注入。

仍不通过前端表单传 secret。

---

# 212. Secret Rotation UX

UI 指引：

```text
1. update external secret source
2. enter/select version reference
3. validate
4. activate
5. revoke old externally
```

---

# 213. No Secret Copy Button

---

# 214. No Secret Reveal Button

---

# 215. Credential Health UI

显示：

```text
HEALTHY / DEGRADED / UNHEALTHY
last checked
reason code
capability expectation
```

---

# 216. Provider Error UI

只显示 safe：

```text
authentication rejected
secret missing
provider unavailable
environment mismatch
```

---

# 217. No Raw Provider Error Body

可能包含敏感信息。

---

# 218. Security Audit Integration

credential actions：

```text
PROFILE_CREATED
ROTATION_STARTED
ROTATION_VALIDATED
VERSION_ACTIVATED
ROTATION_COMPLETED
CREDENTIAL_SUSPENDED
CREDENTIAL_REVOKED
SECRET_ACCESS_DENIED
SECRET_PROVIDER_FAILURE
```

---

# 219. Secret Access Audit Volume

成功 resolve 可：

```text
sample/aggregate
```

对每次高频 signed order不一定单独 security event。

但失败/denied必须记录。

---

# 220. Production-Sensitive Credential Events

以下必须完整：

```text
rotation
suspension
revocation
activation
```

---

# 221. Persistence Tables

建议：

```text
credential_profile
credential_profile_secret_ref
credential_rotation_record
credential_health_snapshot
security_hardening_audit
```

---

# 222. No Secret Value Column

Flyway schema review必须确认不存在：

```text
secret_value
password
api_secret
token_value
private_key
```

---

# 223. SecretRef Persistence

允许：

```text
alias
provider type
logical locator
version ref
purpose
```

---

# 224. Locator Sensitivity

如果 locator 本身含敏感租户/路径信息：

API 默认隐藏。

---

# 225. Credential Health Snapshot

不可包含 provider raw response。

---

# 226. Rotation Record Immutable Terminal Facts

状态过程可更新 lifecycle row，

最终：

```text
activation/completion facts
```

不可重写。

---

# 227. Events

建议：

```text
CredentialProfileActivatedEvent
CredentialRotationStartedEvent
CredentialVersionActivatedEvent
CredentialSuspendedEvent
CredentialRevokedEvent
CredentialHealthChangedEvent
```

---

# 228. Event Payload Safe

仅 IDs/refs/status/hash。

---

# 229. No Secret In Kafka/Event Future

即使未来引入消息系统：

规则保持。

---

# 230. Credential Readiness API

建议：

```text
GetCredentialProfileQuery
ListCredentialProfilesQuery
GetCredentialHealthQuery
```

---

# 231. Commands

建议：

```text
CreateCredentialProfileCommand
BeginCredentialRotationCommand
ValidateCredentialRotationCommand
ActivateCredentialVersionCommand
CompleteCredentialRotationCommand
AbortCredentialRotationCommand
SuspendCredentialCommand
RevokeCredentialCommand
CheckCredentialHealthCommand
```

---

# 232. No `GetSecretCommand`

永久禁止。

---

# 233. Secret Provider Admin

V1 不通过业务 API：

```text
write external secret
```

---

# 234. Frontend Routes

```text
Security / Credentials
Security / Credential Rotations
```

---

# 235. Credential Profile View

展示 metadata，不展示 secret。

---

# 236. Rotation View

展示：

```text
old/new version refs
status
validation checks
actor
timestamps
```

---

# 237. Validation Checks

例如：

```text
SECRET_RESOLVABLE
FORMAT_VALID
REMOTE_AUTH_VALID
ENVIRONMENT_MATCH
EXPECTED_CAPABILITY_MATCH
```

---

# 238. No Value Preview

验证结果只能：

```text
PASS / FAIL / INDETERMINATE
```

---

# 239. Security Hardening Status Page

可展示：

```text
TLS policy
auth mode
CSRF enabled
CORS status
Actuator exposure policy
secret provider policy
unsafe debug logging detection
```

不展示 sensitive values。

---

# 240. Startup Security Validation

定义：

```text
SecurityHardeningValidator
```

---

# 241. Production Checks

至少：

```text
security enabled
OIDC auth mode
no DEV_STATIC
TLS-required external URLs
certificate verification enabled
no trust-all
CORS no wildcard+credentials
CSRF enabled for cookie session
Actuator sensitive endpoints not exposed
secret provider types allowed
required credential refs configured
no inline secret config
debug HTTP wire logging disabled
```

---

# 242. Validation Status

```text
PASS
FAIL
WARNING
```

---

# 243. Critical Production Failure

以下：

```text
FAIL startup
```

推荐：

```text
security disabled
DEV_STATIC
trust-all TLS
inline production exchange secret
sensitive Actuator unauthenticated exposure
```

---

# 244. Warning

例如：

```text
ENVIRONMENT secret provider allowed but FILE/EXTERNAL recommended
```

---

# 245. Inline Secret Detection

配置 binder可检查 known secret property names。

---

# 246. Do Not Echo Detected Value

错误只说：

```text
inline secret property detected: qsp.exchange.binance.api-secret
```

---

# 247. Logging Level Validation

生产检测已知危险 logger：

```text
wire/http body debug
```

---

# 248. It May Warn/Fail

对 credential-bearing client：

推荐：

```text
FAIL if full wire logging known enabled
```

---

# 249. Dependency Hardening

Build：

```text
dependency lock/version management
known-vulnerability scanning
```

可在 CI 接入。

---

# 250. Vulnerability Scanner

不指定厂商。

目标：

```text
report critical/high known CVEs
```

---

# 251. Build Failure Policy

生产 release pipeline：

```text
critical vulnerability
```

默认阻断，允许明确 waiver record。

---

# 252. Waiver Is Audit Metadata

不在 12B 实现完整漏洞治理系统。

---

# 253. Serialization Hardening

禁止：

```text
unsafe polymorphic deserialization
```

来自不可信输入。

---

# 254. Jackson

不要启用：

```text
default typing
```

给外部任意 payload。

---

# 255. Java Native Deserialization

禁止处理不可信：

```text
ObjectInputStream
```

---

# 256. Template/Expression Injection

V1 不引入：

```text
SpEL from user input
Groovy
JS eval
```

---

# 257. SQL Injection

继续使用：

```text
jOOQ bind parameters
```

禁止拼用户输入 SQL。

---

# 258. Dynamic Sort/Column

必须：

```text
allowlist
```

---

# 259. File Upload

若未来上传 dataset：

另有文件安全策略。

12B 只要求：

```text
size/type/name validation
no path traversal
```

---

# 260. Filename

永远不能直接当 server path。

---

# 261. Path Traversal

测试：

```text
../
..\
encoded traversal
```

---

# 262. Temporary Files

权限最小化，

使用：

```text
controlled directory
```

---

# 263. Frontend XSS Baseline

Vue：

```text
do not use v-html on untrusted content
```

---

# 264. AI Text Rendering

AI artifact Markdown：

```text
sanitize
```

禁止任意 HTML/script。

---

# 265. Markdown Renderer

使用：

```text
HTML disabled
or sanitized output
```

---

# 266. External Links

建议：

```text
rel=noopener noreferrer
```

---

# 267. CSP Supports XSS Defense

但不能替代正确 escaping。

---

# 268. Secret In Clipboard

前端无 secret，自然不存在 copy/reveal。

---

# 269. Browser Storage

禁止保存：

```text
sensitive credentials
tokens if using HttpOnly session
```

---

# 270. LocalStorage

只存：

```text
non-sensitive UI preferences
```

---

# 271. Session Token

使用 Cookie 时：

```text
HttpOnly
```

前端 JS不可访问。

---

# 272. Clickjacking

frame protection开启。

---

# 273. Open Redirect

Login redirect target：

```text
allowlisted relative path
```

---

# 274. OAuth State/Nonce

OIDC flow依赖 Spring Security正式实现。

不得自行省略。

---

# 275. Logout

清理：

```text
local session
```

并按 IdP capability处理。

---

# 276. Sensitive Operation Reauthentication

V1 不强制，但为：

```text
LIVE_ENABLE
CREDENTIAL_ROTATE
PROMOTION_APPROVE
```

预留：

```text
AuthenticationAssurance = ELEVATED
```

policy hook。

---

# 277. No Fake Elevated Level

未实现 re-auth/MFA 时：

```text
do not mark ELEVATED
```

---

# 278. Clock

security timestamps使用：

```text
QspClock / SystemQspClock
```

运营语义。

---

# 279. Secret Expiry

如果 provider有：

```text
expiresAt
```

CredentialHealth应反映。

---

# 280. Expiring Credential Alert

可告警：

```text
credential version expiring soon
```

---

# 281. No Auto-Rotation Without Provider Spec

---

# 282. Observability Metrics

建议：

```text
qsp_security_secret_resolution_total{provider,purpose,result}
qsp_security_secret_resolution_duration_seconds{provider}
qsp_security_credential_profiles_total{type,status}
qsp_security_credential_health_total{type,status}
qsp_security_credential_rotation_total{type,result}
qsp_security_secret_access_denied_total{purpose,reason}
qsp_security_redaction_guard_total{surface,result}
qsp_security_hardening_checks_total{check,result}
qsp_security_tls_client_failures_total{client,reason}
```

---

# 283. No Secret Alias Metric Tag

Alias可能高基数/敏感，

不作为 metrics tag。

---

# 284. No Provider Path Metric Tag

---

# 285. Alerts

至少：

```text
required secret missing
secret provider unavailable
repeated secret access denied
credential health UNHEALTHY
Live exchange credential authentication rejected
credential rotation FAILED
credential nearing expiry if known
trust-all TLS detected
production HTTP endpoint configured
sensitive Actuator endpoint exposed
dangerous wire logging enabled
redaction sentinel leak in test
```

---

# 286. Structured Logs

安全字段：

```text
credentialProfileId
credentialType
secretPurpose
secretProviderType
credentialStatus
healthStatus
rotationStatus
reasonCode
correlationId
```

---

# 287. Never Log

```text
secret value
api key
token
password
private key
full signed request
Authorization header
Cookie
```

---

# 288. Secret-Safe Logger Wrapper

可提供：

```text
SecuritySafeLogger
```

但不要试图替换整个 logging framework。

---

# 289. Primary Defense

真正防线：

```text
do not pass secret into logger args
```

Redactor 是 defense-in-depth。

---

# 290. Tests — SecretRef

SecretRef无value字段。

---

# 291. Test — SecretMaterial ToString

不含value。

---

# 292. Test — SecretLease ToString

不含value。

---

# 293. Test — JSON Serialization

SecretMaterial不可序列化为明文。

---

# 294. Test — PostgreSQL Schema

无secret plaintext column。

---

# 295. Test — Redis Usage

无secret缓存逻辑。

---

# 296. Test — Business Module Dependency

strategy/research/backtest不直接依赖SecretProvider。

---

# 297. Test — Purpose Binding

AI key不能给Binance gateway。

---

# 298. Test — Consumer Binding

unauthorized component resolve DENY。

---

# 299. Test — Secret Resolve Success Audit

metadata-only。

---

# 300. Test — Secret Resolve Failure Audit

无value。

---

# 301. Test — Missing Secret

fail closed。

---

# 302. Test — Blank Secret

production invalid。

---

# 303. Test — No Default Secret

无 `changeme` fallback。

---

# 304. Test — Env Provider

按environment policy。

---

# 305. Test — File Provider

读取allowed base。

---

# 306. Test — File Path Traversal

reject。

---

# 307. Test — File Symlink Escape

reject/strict policy。

---

# 308. Test — Terminal Newline Handling

按policy只处理允许newline。

---

# 309. Test — External Provider SPI

不泄露provider SDK types到business layer。

---

# 310. Test — In-Memory Cache

bounded。

---

# 311. Test — Cache Rotation Invalidate

new version后旧cache失效。

---

# 312. Test — No Redis Secret Cache

Architecture test。

---

# 313. Test — Credential Profile Stores Refs Only

通过。

---

# 314. Test — Binance API Key Treated Secret

API不返回。

---

# 315. Test — Testnet Credential Not Live

reject。

---

# 316. Test — Live Credential Not Testnet

reject。

---

# 317. Test — Secret Availability Not Live Authorization

Live disabled时仍不交易。

---

# 318. Test — AI Key Not In Context

sentinel absent。

---

# 319. Test — AI Key Not In Prompt

sentinel absent。

---

# 320. Test — OIDC Client Secret Not Audit

sentinel absent。

---

# 321. Test — DB Password Not Log

sentinel absent。

---

# 322. Test — Redis Password Not Log

sentinel absent。

---

# 323. Test — Credential Health No Side Effect

Binance health不下单。

---

# 324. Test — Health Raw Response Not Persisted

通过。

---

# 325. Test — Rotation Requires Human Permission

AI/AUTOMATION denied。

---

# 326. Test — Rotation One Active

并发安全。

---

# 327. Test — New Version Validation

未通过不能activate。

---

# 328. Test — Metadata Switch Atomic

通过。

---

# 329. Test — Rotation No Network Transaction

通过。

---

# 330. Test — Rotation Record No Secret

通过。

---

# 331. Test — Revoked Credential

future resolve/use denied。

---

# 332. Test — Revoke Cache Invalidate

立即。

---

# 333. Test — Suspended Credential

new side effect denied。

---

# 334. Test — No Auto Credential Fallback

primary failure不会切其他account key。

---

# 335. Test — Authorization Header Redacted

sentinel absent。

---

# 336. Test — Cookie Redacted

sentinel absent。

---

# 337. Test — Query Signature Redacted

sentinel absent。

---

# 338. Test — Client Secret Redacted

sentinel absent。

---

# 339. Test — Exception Message Safe

sentinel absent。

---

# 340. Test — Stack Trace Safe

sentinel absent if exception uses safe fields。

---

# 341. Test — Actuator Env Not Exposed

production。

---

# 342. Test — Actuator ConfigProps Not Exposed

production。

---

# 343. Test — Heapdump Protected/Disabled

production。

---

# 344. Test — Error Response No Stack

production。

---

# 345. Test — No Secret DTO

architecture scan。

---

# 346. Test — Frontend No Credential Storage

static/test check。

---

# 347. Test — Research Memory Redaction

sentinel rejected/redacted。

---

# 348. Test — Event Secret Ban

serialization sentinel absent。

---

# 349. Test — Metrics Secret Ban

registry scrape sentinel absent。

---

# 350. Test — Trace Secret Ban

span attributes sentinel absent。

---

# 351. Test — HTTPS Binance Production

HTTP config rejected。

---

# 352. Test — WSS Binance Production

WS config rejected。

---

# 353. Test — AI HTTPS Production

HTTP rejected。

---

# 354. Test — OIDC HTTPS Production

non-local HTTP issuer rejected。

---

# 355. Test — Trust-All Production

startup fail。

---

# 356. Test — Hostname Verification Disabled

startup fail。

---

# 357. Test — Custom CA

works without trust-all。

---

# 358. Test — Client Timeout Set

all authenticated clients。

---

# 359. Test — Redirect Does Not Leak Auth

cross-host redirect denied/no auth forwarded。

---

# 360. Test — Proxy Header Trust

untrusted direct header不改变secure/client identity facts。

---

# 361. Test — Security Headers

production responses contain configured headers。

---

# 362. Test — CSP No Unsafe Eval

unless explicit reviewed exception。

---

# 363. Test — Frame Protection

enabled。

---

# 364. Test — CORS Wildcard Credentials

startup/config validation fail。

---

# 365. Test — CSRF

state change protected。

---

# 366. Test — Request Size Limit

oversized request rejected。

---

# 367. Test — JSON Nesting Limit

malicious deep payload rejected。

---

# 368. Test — SSE Connection Limit Hook

configured enforcement。

---

# 369. Test — Rate Limit Sensitive Endpoints

bounded。

---

# 370. Test — AI Cannot Choose Provider URL

no API field allows arbitrary baseUrl。

---

# 371. Test — Secret File Alias No Arbitrary Path

reject。

---

# 372. Test — Env Enumeration Not Logged

sentinel absent。

---

# 373. Test — Credential API Metadata Only

no secret fields。

---

# 374. Test — No GetSecret API

route/service absent。

---

# 375. Test — Credential Create Human Only

AI/AUTOMATION denied。

---

# 376. Test — Credential Revoke Human Only

denied for non-human。

---

# 377. Test — SYSTEM_ADMIN Credential Permission

only explicit mapping。

---

# 378. Test — LIVE_ADMIN No Implicit Rotation

DENY without additional role。

---

# 379. Test — No Secret Update Through Browser

API schema no plaintext secret field。

---

# 380. Test — Rotation UI No Reveal

frontend test。

---

# 381. Test — Startup Hardening Validator

all checks reported。

---

# 382. Test — Security Disabled Production

startup fail。

---

# 383. Test — Inline Exchange Secret Production

startup fail。

---

# 384. Test — Dangerous Wire Logging

fail/warn per policy。

---

# 385. Test — Dependency Scanner Hook

CI target exists。

---

# 386. Test — Unsafe Jackson Default Typing

disabled。

---

# 387. Test — Java Native Deserialization

no untrusted ObjectInputStream path。

---

# 388. Test — No Dynamic SpEL

no untrusted eval。

---

# 389. Test — jOOQ Bind Parameters

security-sensitive dynamic query tests。

---

# 390. Test — Dynamic Sort Allowlist

invalid field rejected。

---

# 391. Test — Path Traversal Upload Hook

if upload exists。

---

# 392. Test — Vue No Unsafe v-html

untrusted AI content sanitized。

---

# 393. Test — Markdown Script

script stripped/not executed。

---

# 394. Test — External Link noopener

frontend。

---

# 395. Test — No Sensitive LocalStorage

frontend。

---

# 396. Test — OIDC Redirect Allowlist

open redirect rejected。

---

# 397. Test — Elevated Assurance Not Faked

standard session never marked elevated。

---

# 398. Test — Expiry Health

provider expiry metadata reflected。

---

# 399. Test — Metrics Cardinality

no alias/path/value tags。

---

# 400. Architecture Tests

必须断言：

```text
business modules do not persist SecretMaterial
business modules do not expose SecretProvider
strategy module has no secret dependency
research module has no secret dependency
backtest module has no secret dependency
AI ResearchContext builder cannot access SecretProvider
ResearchToolRegistry has no secret-read tool
frontend API DTOs contain no plaintext credential field
security audit types contain no secret field
domain/application events contain no secret field
Redis adapters contain no secret material cache
credential adapters are infrastructure/internal only
```

---

# 401. PostgreSQL Testcontainers

覆盖：

```text
credential profile persistence
SecretRef persistence
no secret columns
rotation concurrency
status transitions
active rotation uniqueness
health snapshot persistence
revocation
audit append-only
restart behavior
```

---

# 402. Security Integration Tests

使用 sentinel secret 贯穿：

```text
environment/file provider
Binance adapter
AI adapter
OIDC config
errors
logs
events
audit
metrics
HTTP responses
```

最终断言：

```text
sentinel only exists inside expected provider/adapter memory path
```

---

# 403. Performance

Secret 管理不应成为 Live hot path瓶颈。

要求：

```text
bounded in-memory cache
no DB query per signed request if avoidable
no remote vault query per order if safe cache active
rotation invalidation immediate
cache miss bounded timeout
```

---

# 404. Cache Tradeoff

性能优化不能牺牲：

```text
revocation
rotation correctness
```

---

# 405. Secret Provider Timeout

external secret store：

```text
short bounded timeout
```

---

# 406. Live Hot Path

如果 secret已在合法 bounded lease/cache：

```text
sign request
```

不需要每次访问 PostgreSQL。

---

# 407. Credential Metadata

status/version变化：

```text
atomic/readiness cache invalidation
```

---

# 408. Security Hardening Does Not Add Microservice

仍为：

```text
modular monolith
```

---

# 409. Implementation Tasks

## Task 1 — Common Secret Contracts

实现：

```text
SecretClassification
SecretPurpose
SecretAlias
SecretRef
SecretProviderType
```

## Task 2 — Runtime Secret Types

实现：

```text
SecretMaterial
SecretLease
SecretAccessContext
```

确保：

```text
safe toString
no JSON serialization
best-effort clear
```

## Task 3 — Secret Provider SPI

实现：

```text
SecretProvider
SecretProviderRegistry
SecretAccessPolicy
```

## Task 4 — ENVIRONMENT Provider

实现并受 environment policy限制。

## Task 5 — FILE_MOUNT Provider

实现：

```text
base path allowlist
traversal protection
symlink/real-path validation
newline policy
```

## Task 6 — External Provider SPI

保留 vendor-neutral interface。

如本阶段不接具体 Vault：

```text
do not fake implementation
```

## Task 7 — Credential Profile Domain

实现：

```text
CredentialProfile
CredentialType
CredentialStatus
CredentialCapability
```

只存 refs/metadata。

## Task 8 — Binance Credential Adapter

将：

```text
apiKeyRef/apiSecretRef
```

接入实际 signed REST gateway。

不得泄漏 DTO/domain。

## Task 9 — AI Credential Adapter

AI Provider API key通过受控 SecretProvider取得。

## Task 10 — OIDC Credential Adapter

Client secret走 SecretRef/provider。

## Task 11 — Database/Redis Bootstrap Secret Integration

从安全 source注入。

## Task 12 — Credential Health

实现：

```text
CredentialHealthService
```

不产生交易 side effect。

## Task 13 — Rotation

实现：

```text
Begin
Validate
Activate
Complete
Abort
```

及并发控制。

## Task 14 — Revoke/Suspend

状态、cache invalidation、readiness integration。

## Task 15 — Redaction

实现：

```text
SensitiveValueRedactor
safe header/query/body metadata handling
```

## Task 16 — Logging Hardening

禁止 authenticated client wire/body debug。

## Task 17 — Actuator Hardening

生产只开放明确 endpoints。

## Task 18 — TLS / HTTP Client Hardening

实现：

```text
HTTPS/WSS enforcement
certificate verification
timeouts
redirect restrictions
```

## Task 19 — Web Security Headers

与 12A Spring Security整合：

```text
CSP
frame protection
nosniff
referrer policy
CORS
CSRF
```

## Task 20 — Request / JSON Limits

实现 bounded payload。

## Task 21 — SSRF / URL Policy

限制 configurable remote endpoints。

## Task 22 — Frontend

实现：

```text
Credential metadata
health
rotation workflow
no reveal/copy
hardening status
```

## Task 23 — Security Hardening Validator

production startup checks。

## Task 24 — Persistence

Flyway + jOOQ 实现 221 节。

## Task 25 — Audit / Events

实现 safe metadata events。

## Task 26 — Observability

metrics / alerts / logs。

## Task 27 — CI Security Hooks

加入：

```text
secret scan
dependency vulnerability scan hook
```

## Task 28 — Tests

完成 290～402 节。

---

# 410. Suggested Configuration Model

示例：

```yaml
qsp:
  security:
    secrets:
      provider-policy:
        production-allowed:
          - FILE_MOUNT
          - EXTERNAL_SECRET_STORE
        environment-allowed-in-production: false
      file-provider:
        allowed-base-paths:
          - /run/secrets
      cache:
        enabled: true
        ttl: 5m
        max-entries: 32

    hardening:
      fail-closed: true
      require-https-external: true
      reject-trust-all-tls: true
      reject-inline-secret-properties: true
      reject-dangerous-wire-logging: true

    http:
      max-request-size: 2MB
      cors:
        allowed-origins: []
      security-headers:
        enabled: true
```

实际 property 名可按现有项目 conventions 调整。

---

# 411. Production Credential Example

数据库只保存：

```text
CredentialProfile:
  name = BINANCE_LIVE_PRIMARY
  type = BINANCE_SPOT_API
  environment = LIVE
  apiKeyRef = SECRET_REF_BINANCE_KEY
  apiSecretRef = SECRET_REF_BINANCE_SECRET
```

SecretRef：

```text
SECRET_REF_BINANCE_KEY:
  alias = BINANCE_LIVE_PRIMARY_API_KEY
  provider = FILE_MOUNT
  providerLocationRef = qsp-binance-live-api-key
  versionRef = 2026-09-v2

SECRET_REF_BINANCE_SECRET:
  alias = BINANCE_LIVE_PRIMARY_API_SECRET
  provider = FILE_MOUNT
  providerLocationRef = qsp-binance-live-api-secret
  versionRef = 2026-09-v2
```

真正 value：

```text
outside PostgreSQL
outside Git
outside frontend
outside audit
outside AI
```

---

# 412. Live Execution Credential Flow

正式：

```text
ExecutionRequest
→ BinanceExecutionGateway
→ CredentialProfileRef
→ verify profile ACTIVE/LIVE/capability
→ SecretAccessPolicy
→ resolve apiKey/apiSecret leases
→ sign request
→ send HTTPS
→ discard/close leases
→ persist only Order/Fill/exchange facts
```

---

# 413. AI Credential Flow

```text
AIResearchSession
→ AIModelGateway
→ AIProviderCredentialProfile
→ resolve API key lease
→ HTTPS provider call
→ close lease
→ persist prompt/model/response provenance
→ never persist API key
```

---

# 414. OIDC Credential Flow

```text
Spring Security OIDC
→ client config
→ clientSecretRef
→ infrastructure resolver
→ provider authentication
→ PrincipalAccount
```

业务层永远不知道：

```text
client secret
```

---

# 415. Secret Leak Incident Rule

如果怀疑 Secret 泄漏：

操作优先级：

```text
1. suspend/revoke affected credential in QSP
2. revoke/rotate at external provider
3. invalidate QSP cache
4. verify new credential health
5. inspect audit/log exposure scope
6. restore readiness explicitly
```

---

# 416. Do Not “Clean Log And Continue”

Secret 泄漏后不能只：

```text
delete log line
```

真正 Secret 必须：

```text
rotate/revoke
```

---

# 417. Incident Audit

记录：

```text
credentialProfileId
incident classification
affected surfaces
rotation/revocation references
actor
timestamps
```

不记录泄漏 secret。

---

# 418. Acceptance Criteria

完成后必须满足：

1. Secret 与 Config Value 分离。
2. SecretRef 与 Secret Value 分离。
3. CredentialProfile 与 Credential Material 分离。
4. Credential Metadata 与 Secret 分离。
5. Authentication Credential 与 Authorization Permission 分离。
6. Exchange Credential 与 Account Domain Fact 分离。
7. AI Provider Credential 不进入AI Context。
8. OIDC Client Secret不进入Principal。
9. Secret Rotation不等于business config mutation。
10. Secret availability不等于trading readiness。
11. Secret plaintext不落PostgreSQL。
12. Secret plaintext不落Redis。
13. Secret plaintext不进application log。
14. Secret plaintext不进audit log。
15. Secret plaintext不进metrics。
16. Secret plaintext不进trace。
17. Secret plaintext不进events。
18. Secret plaintext不发frontend。
19. Secret plaintext不进AI prompt。
20. Secret plaintext不进Research Context。
21. Secret plaintext不进Research Memory。
22. Secret plaintext不进exception message。
23. Secret plaintext不进toString。
24.业务模块仅存ref/profile ref。
25. secret access least privilege。
26. production缺secret fail closed。
27. provider failure不使用default credential。
28. rotation可审计且无secret。
29. revocation阻止future use。
30. AI/Research无secret-read capability。
31. frontend无plaintext secret API。
32. Actuator不暴露secret。
33. external source是secret material authority。
34. SecretClassification完成。
35. Sensitive metadata与Secret区分。
36. SecretPurpose完成。
37. SecretAlias完成。
38. Alias无secret value。
39. Alias格式校验。
40. SecretRef完成。
41. SecretRef只含reference metadata。
42. SecretRef hash canonical。
43. SecretProvider完成。
44. ProviderType支持ENVIRONMENT。
45.支持FILE_MOUNT。
46.支持EXTERNAL_SECRET_STORE SPI。
47.无DB secret provider。
48. SecretMaterial短生命周期。
49.避免long-lived String。
50. best-effort zeroization。
51. SecretLease AutoCloseable。
52. SecretLease toString安全。
53. SecretMaterial toString安全。
54. SecretAccessContext完成。
55. consumer allowlist完成。
56.业务模块不可直接resolve secret。
57.无generic getSecret给业务层。
58. purpose binding完成。
59. consumer binding完成。
60. secret access decision完成。
61. secret access audit metadata-only。
62. cache bounded。
63.无Redis secret cache。
64. rotation可invalidate cache。
65. CredentialProfile完成。
66. CredentialType完整。
67. CredentialStatus完整。
68. DRAFT不能用。
69. ACTIVE可用。
70. ROTATING流程受控。
71. SUSPENDED不允许新operation。
72. REVOKED永久阻止使用。
73. FAILED不自动恢复。
74. CredentialCapability完成。
75. capability metadata不冒充远端权限事实。
76. profile只存SecretRef。
77. Binance API key也按secret处理。
78. Binance profile完成。
79. TESTNET/LIVE环境隔离。
80. Account只存credentialProfileId。
81. Live执行要求ACTIVE兼容credential。
82. credential不绕Live/Risk/Eligibility。
83. AI provider profile完成。
84. AI key不进context/prompt。
85. OIDC credential profile完成。
86. client secret只走SecretRef。
87. DB password不进domain。
88. Redis password不进domain。
89. session secret走SecretRef。
90. production配置不含真实secret。
91. CI secret scan hook完成。
92. `.gitignore`覆盖常见secret文件。
93. example config只有placeholder。
94. Docker支持安全注入。
95. production推荐file/external provider。
96. Environment provider受明确policy。
97. SecretProviderPolicy完成。
98. production provider allowlist完成。
99. missing secret reason code完成。
100.无default secret。
101. blank production secret invalid。
102. format validation不泄值。
103. CredentialHealth完成。
104. health status完整。
105. health不泄Secret。
106. Binance health不下单。
107. AI health不产生昂贵默认请求。
108. health rate bounded。
109. rotation lifecycle完成。
110. QSP不假装自动创建provider key。
111. rotation commands完成。
112. credential permissions补充12A。
113. credential mutation HUMAN_ONLY。
114. AI不能rotate。
115. Automation不能rotate。
116. RotationRecord完成。
117. RotationRecord无secret。
118. rotation status完整。
119. new secret必须validation。
120. metadata switch atomic。
121.不跨network持DB transaction。
122. concurrent rotation受控。
123. revocation状态完成。
124. external revoke状态不虚报。
125. revoked cache立即失效。
126. suspended credential不用于新side effect。
127. in-flight network limitation明确。
128. credential health可供readiness消费。
129. credential failure语义与Live safety分离。
130.无silent credential fallback。
131. SensitiveValueRedactor完成。
132. sensitive header/property targets完整。
133. case-insensitive redaction。
134. redaction统一[REDACTED]。
135.真正secret默认不partial-mask。
136. safe exception规则完成。
137. HTTP wire logging production安全。
138. signed query不完整日志。
139. AI body按research policy限制log。
140. OIDC token不记录。
141. JDBC raw URL不泄password。
142.不dump全部Environment。
143. Actuator敏感endpoint不公开。
144. heapdump不匿名暴露。
145. error response无stack trace。
146. SecretMaterial不能API serialize。
147.无SecretValueResponse DTO。
148. frontend不存/显示secret。
149. AI context secret denylist完成。
150. ResearchToolRegistry无secret tool。
151. Research Memory secret guard完成。
152. audit只存alias/ref。
153. events只存safe refs。
154. metrics不存secret。
155. traces不存secret。
156. log sentinel tests完成。
157. production outbound要求TLS。
158. Binance HTTPS/WSS强制。
159. AI HTTPS强制。
160. OIDC HTTPS强制。
161. certificate verification默认开启。
162. production无trust-all。
163. custom CA正确使用。
164.不启用旧TLS。
165. outbound timeout完成。
166.无infinite network wait。
167. cross-host redirect不泄Authorization。
168. proxy trust policy明确。
169. forwarded headers不无条件信任。
170. secure cookie proxy逻辑正确。
171. HSTS部署策略明确。
172. security headers完成。
173. CSP完成。
174. CSP无不必要unsafe-eval。
175. frame protection完成。
176. nosniff完成。
177. Referrer-Policy完成。
178. CORS explicit allowlist。
179. CSRF保持。
180. request size限制。
181. JSON结构限制。
182. AI payload限制。
183. SSE/WS资源限制hook。
184.敏感endpoint rate-limit hook。
185.不引入过度复杂distributed limiter。
186. SSRF URL policy完成。
187. AI不能选provider URL。
188. artifact URL不自动fetch。
189. generic fetcher V1不存在。
190. file secret path限制。
191. path traversal rejected。
192. symlink escape受控。
193. file permission检查policy完成。
194. terminal newline策略完成。
195.不log全部environment。
196. alias不能读任意env var。
197. credential metadata API安全。
198. credential API从不返回value。
199. credential permissions完成。
200. credential mutations human-only。
201. SYSTEM_ADMIN权限显式。
202. LIVE_ADMIN不隐式获得rotation。
203. secret access保留causation chain。
204. human admin也无plaintext read endpoint。
205. QSP API不接收plaintext secret V1。
206. dev secret仍通过environment/file。
207. rotation UX完成。
208.无Reveal按钮。
209.无Copy Secret按钮。
210. health UI完成。
211. raw provider error不直出。
212. credential audit事件完成。
213.高频resolve成功可聚合。
214. mutation events完整审计。
215. persistence tables完成。
216. schema无secret value column。
217. SecretRef persistence安全。
218. locator默认不暴露。
219. health snapshot无raw response。
220. event payload安全。
221.无GetSecretCommand。
222. QSP不写external secret store。
223. frontend credential routes完成。
224. validation checks完成。
225. Hardening status page安全。
226. SecurityHardeningValidator完成。
227. production checks完整。
228. critical insecure config startup fail。
229. warnings与fails区分。
230. inline secret detection不echo value。
231. dangerous logger detection完成。
232. CI dependency vulnerability hook完成。
233. unsafe polymorphic deserialization禁用。
234. ObjectInputStream不处理untrusted input。
235.无动态SpEL/Groovy/JS eval。
236. jOOQ bind parameter规则保持。
237. dynamic sort allowlist。
238.上传路径安全hook。
239. Vue不对untrusted content用unsafe v-html。
240. AI Markdown sanitize。
241. external link noopener完成。
242. browser storage无credential。
243. HttpOnly session token保持。
244. open redirect防护。
245. OIDC state/nonce不自行绕过。
246. elevated assurance hook保留。
247.不伪造ELEVATED。
248. expiry metadata可观测。
249.不自动rotate unsupported provider。
250. metrics完成。
251. metrics无alias/path/value tag。
252. alerts完成。
253. structured logs安全。
254.无secret log fields。
255. secret-safe logging defense-in-depth完成。
256. business modules dependency tests通过。
257. SecretRef Test通过。
258. SecretMaterial Test通过。
259. SecretLease Test通过。
260. JSON Secret Serialization Test通过。
261. PostgreSQL Schema Test通过。
262. Redis Secret Test通过。
263. Purpose Binding Test通过。
264. Consumer Binding Test通过。
265. Secret Audit Tests通过。
266. Missing/Blank/Default Secret Tests通过。
267. Env Provider Test通过。
268. File Provider Test通过。
269. Path Traversal Test通过。
270. Symlink Escape Test通过。
271. Newline Test通过。
272. External SPI Test通过。
273. Cache Tests通过。
274. Credential Ref-Only Test通过。
275. Binance Key Secret Test通过。
276. Testnet/Live Isolation Tests通过。
277. Live Authorization Separation Test通过。
278. AI Key Context/Prompt Tests通过。
279. OIDC/DB/Redis Redaction Tests通过。
280. Health No Side Effect Test通过。
281. Rotation Human Permission Test通过。
282. Concurrent Rotation Test通过。
283. New Version Validation Test通过。
284. Rotation Atomicity Test通过。
285. Revocation/Suspension Tests通过。
286. No Auto Fallback Test通过。
287. Header/Cookie/Signature Redaction Tests通过。
288. Exception/Stack Safe Tests通过。
289. Actuator Tests通过。
290. Error Response Test通过。
291. No Secret DTO Test通过。
292. Frontend Secret Ban Test通过。
293. Memory/Event/Metric/Trace Leak Tests通过。
294. HTTPS/WSS Tests通过。
295. Trust-All/Hostname Verification Tests通过。
296. Timeout/Redirect Tests通过。
297. Proxy Trust Test通过。
298. Security Headers/CSP Tests通过。
299. CORS/CSRF Tests通过。
300. Request/JSON Limit Tests通过。
301. Rate-limit hook Tests通过。
302. URL/SSRF Tests通过。
303. Credential Metadata API Test通过。
304. No GetSecret API Test通过。
305. Credential RBAC Tests通过。
306. No Browser Secret Update Test通过。
307. Rotation UI Tests通过。
308. Startup Hardening Tests通过。
309. Inline Secret Test通过。
310. Dangerous Wire Logging Test通过。
311. Dependency Scan Hook Test通过。
312. Serialization Hardening Tests通过。
313. SQL/Sort Security Tests通过。
314. Frontend XSS/Markdown Tests通过。
315. Open Redirect Test通过。
316. Elevated Assurance Test通过。
317. Expiry Health Test通过。
318. Metrics Cardinality Test通过。
319. Architecture Tests通过。
320. PostgreSQL Testcontainers Tests通过。
321. End-to-end sentinel leak suite通过。
322. bounded cache/performance tests通过。
323. `mvn test`通过。
324. `mvn verify`通过。

---

# 419. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Secret Model:
- classifications:
- purposes:
- aliases:
- SecretRef:
- hashes:

Secret Providers:
- registry:
- ENVIRONMENT:
- FILE_MOUNT:
- EXTERNAL_SECRET_STORE SPI:
- provider policy:
- cache:
- access policy:

Runtime Secret Safety:
- SecretMaterial:
- SecretLease:
- safe toString:
- serialization:
- zeroization:
- audit:

Credential Profiles:
- types:
- statuses:
- capabilities:
- Binance:
- AI provider:
- OIDC:
- DB/Redis:
- metadata-only API:

Credential Health:
- checks:
- remote auth:
- environment validation:
- readiness integration:

Rotation / Revocation:
- commands:
- records:
- validation:
- atomic activation:
- cache invalidation:
- human-only authorization:

Redaction:
- headers:
- query:
- exceptions:
- logs:
- audit:
- events:
- metrics:
- traces:
- AI context/memory:

HTTP / TLS Hardening:
- HTTPS/WSS:
- certificate validation:
- timeouts:
- redirects:
- proxy trust:
- headers:
- CSP:
- CORS:
- CSRF:
- payload limits:
- rate-limit hooks:

SSRF / File Safety:
- URL policy:
- provider URL restrictions:
- file path allowlist:
- traversal:
- symlink:
- permissions:

Actuator:
- exposed endpoints:
- production restrictions:

Frontend:
- credential metadata:
- health:
- rotations:
- no secret reveal:
- hardening status:

Persistence:
- ...

Observability:
- ...

CI Security:
- secret scanning:
- dependency vulnerability hook:

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- vendor-specific Vault/cloud secret manager implementation
- automatic exchange API-key creation
- automatic provider credential rotation
- HSM/KMS
- full WAF/IDS/SIEM
- distributed rate-limiter
- MFA enforcement
- break-glass credentials
- service-to-service PKI
- certificate automation

TODO:
- ...

Blockers:
- ...
```

---

# 420. Final Constraint

QSP Secret / Credential 使用必须始终遵循：

```text
business config
→ SecretRef / CredentialProfileRef
→ infrastructure credential adapter
→ SecretAccessPolicy
→ SecretProvider
→ bounded SecretLease
→ authenticated outbound operation
→ lease close / cache lifecycle
```

Credential 治理必须：

```text
external secret source updated
→ QSP rotation metadata
→ new version validation
→ atomic activation
→ cache invalidation
→ health verification
→ external old credential revocation
→ audit
```

生产安全必须：

```text
OIDC / secure session
+ explicit RBAC
+ no inline secret
+ TLS certificate verification
+ safe outbound clients
+ hardened Actuator
+ security headers
+ CSRF/CORS
+ redaction
+ bounded inputs
+ audit
```

绝不：

```text
secret
→ PostgreSQL
```

绝不：

```text
secret
→ Redis
```

绝不：

```text
secret
→ log / stack message / audit / event / metric / trace
```

绝不：

```text
secret
→ frontend
```

绝不：

```text
secret
→ AI prompt / Research Context / Research Memory
```

绝不：

```text
browser form
→ plaintext production API key
→ QSP DB
```

绝不：

```text
missing secret
→ default "changeme"
```

绝不：

```text
trustAllCertificates=true
```

绝不：

```text
HTTP wire DEBUG
→ Authorization header
```

绝不：

```text
Actuator /env
→ production public exposure
```

绝不：

```text
AI tool
→ GetSecret
```

绝不：

```text
credential exists
→ Live allowed
```

绝不：

```text
primary exchange credential fails
→ silently use another account credential
```

必须始终成立：

```text
SecretRef
= stable logical reference, never secret material

SecretProvider
= controlled runtime secret source boundary

SecretLease
= short-lived materialization boundary

CredentialProfile
= credential metadata/capability/reference

CredentialHealth
= availability/authentication evidence, not business authorization

CredentialRotation
= human-governed secret version transition

SensitiveValueRedactor
= defense-in-depth leak barrier

SecurityHardeningValidator
= production startup safety baseline

TLS
= transport protection

RBAC
= authorization

Business Gate
= domain safety

AI / Research
= no secret authority

Frontend
= no plaintext credential surface
```

只有当 QSP 能明确回答：

```text
这个 credential 的真正 Secret 存在哪里？
PostgreSQL 为什么只保存 SecretRef？
哪个 adapter 有权 materialize 它？
这个 Secret 的 purpose 是什么？
什么 consumer 可以读取？
SecretLease 生命周期多长？
日志、exception、event、audit、metric、trace 为什么都看不到 value？
AI Prompt / Research Memory 为什么永远拿不到 key？
Binance key属于 TESTNET 还是 LIVE？
它是否 ACTIVE、SUSPENDED、REVOKED？
最近一次 CredentialHealth 是什么？
轮换时 old/new version 如何验证和原子切换？
如果新 Secret 无效，为什么不会 blind activate？
Credential revoke后 cache 如何立即失效？
为什么 SYSTEM_ADMIN 也没有 Reveal Secret 按钮？
为什么 Live Admin 不天然拥有 credential rotation？
为什么拿到 credential仍不能绕过 Live/Risk/Production Gate？
生产 HTTP client 是否强制TLS且验证证书？
是否存在 trust-all / wire logging / Actuator 暴露？
如果出现 Secret 泄漏，为什么必须 rotate/revoke而不是只删日志？
```

QSP 才具备适合真实 Exchange、AI Provider、OIDC 与生产环境的 Secret / Credential 安全基础。
