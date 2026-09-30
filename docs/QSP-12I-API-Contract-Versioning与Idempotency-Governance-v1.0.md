# QSP-12I API Contract Versioning 与 Idempotency Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: REST / SSE Contracts / API Versioning / Error Model / Idempotency / Optimistic Concurrency  
> **Primary Areas**: `common.api`, `infrastructure.web`, module `api/` contracts  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`

---

# 1. Objective

QSP 的前端、运维工具、CLI、自动化和未来集成方都要调用后端 API。

如果 API 契约没有统一治理，系统很容易出现：

```text
同一个字段在不同页面叫法不同
Decimal 被 JSON number 转成 double 后丢精度
时间字段有的 UTC、有的本地时区
错误只返回 500 + message
前端靠字符串匹配错误
分页接口今天 offset，明天 cursor
DTO 直接暴露 JPA/jOOQ/domain entity
改一个字段名就把前端全部打断
旧前端调用新后端行为不确定
重复点击“提交”产生两条命令
网络超时后用户重试造成重复副作用
相同 Idempotency-Key 却换了 payload
API 幂等被误认为 Exchange 下单幂等
PUT/PATCH 没有 revision，后写覆盖前写
SSE 客户端断线后无法恢复事件
SSE 事件 schema 静默改变
API 返回 Secret/PII/内部堆栈
manual Live 操作通过“便捷接口”绕过正式业务链
```

12I 正式建立：

```text
API Contract Catalog
→ Versioned REST Contract
→ Typed Request / Response DTO
→ Validation
→ Authorization
→ Command Idempotency
→ Optimistic Concurrency
→ Application Use Case
→ Stable Error Envelope
→ Audit / Correlation
```

事件流：

```text
Domain/Application Event
→ Projection Event
→ Versioned SSE Envelope
→ Cursor / Event ID
→ Client Resume
```

核心原则：

> **API 层负责契约、输入验证、权限、幂等入口与并发控制，但不拥有交易、风险、策略、订单或 Live 业务语义。重复 HTTP 请求必须安全，但 HTTP 幂等永远不能替代 Trading / Exchange / Job 层的领域幂等。**

---

# 2. Fundamental Separation

必须永久成立：

```text
API Contract
≠ Domain Model

DTO
≠ Entity

HTTP Idempotency
≠ Domain Idempotency

HTTP Idempotency
≠ Exchange Idempotency

HTTP Idempotency
≠ Job Idempotency

Request ID
≠ Idempotency Key

Correlation ID
≠ Idempotency Key

Idempotency Key
≠ Business Primary Key

ETag
≠ Idempotency Key

Optimistic Concurrency
≠ Retry

API Version
≠ Application Version

API Version
≠ Strategy Version

API Version
≠ Database Schema Version

Backward Compatibility
≠ Keep Every Bad Field Forever

Deprecation
≠ Immediate Removal

HTTP 200
≠ Business Action Succeeded

HTTP 202
≠ Job Completed

HTTP Timeout
≠ Server Did Nothing

Client Retry
≠ Safe External Retry

SSE Delivery
≠ Exactly-Once Event Processing

SSE Event
≠ Domain Event

OpenAPI
≠ Authorization Policy

Validation Error
≠ System Failure

409 Conflict
≠ 500 Error

404
≠ Authorization Leak
```

---

# 3. Core Invariants

必须永久成立：

```text
public REST APIs
must expose DTOs, not domain/internal entities

public DTOs
must be versioned by contract

financial Decimal
must never rely on binary floating-point

timestamps
must use ISO-8601 UTC / Instant semantics

IDs
must be opaque strings/UUIDs

API errors
must use stable machine-readable codes

frontend
must not parse human error messages for logic

production command APIs
must enforce authorization server-side

production command APIs
must enforce audit context

production mutating APIs
must define idempotency semantics explicitly

same Idempotency-Key + same normalized request
must return same logical result

same Idempotency-Key + different normalized request
must be rejected

idempotency records
must survive process restart

idempotency
must not be implemented only in browser memory

idempotency
must not bypass domain duplicate protection

live trading APIs
must not directly place Exchange orders

live trading APIs
must not bypass TradingIntent

live trading APIs
must not bypass TradeEligibility

live trading APIs
must not bypass LiveRiskGuard

live trading APIs
must not bypass LiveTradingControl

live trading APIs
must not bypass OperationalSafetyOverlay

live trading APIs
must not bypass ProductionSideEffectGuard

unsafe external mutation
must not be generically retried because HTTP timed out

concurrent mutable-resource updates
must use revision/ETag where applicable

stale write
must fail explicitly

API version changes
must be intentional and documented

removing/renaming response fields
must follow compatibility policy

unknown JSON fields
must have explicit policy

SSE schemas
must be versioned

SSE reconnect
must support bounded resume semantics

SecretMaterial
must never appear in API responses

internal exception stack traces
must never appear in production API responses

PostgreSQL
= idempotency record source of truth

Redis
must not be sole idempotency authority
```

---

# 4. Scope

本规格定义：

```text
API Contract Catalog
API Version
Endpoint Contract
Request DTO
Response DTO
JSON conventions
Decimal conventions
Time conventions
Enum conventions
Nullability
Validation
Error Envelope
Error Code
HTTP status mapping
Pagination
Sorting
Filtering
Resource identifiers
Request ID
Correlation ID
Idempotency-Key
Idempotency Record
Idempotency Scope
Command Result Snapshot
Optimistic Concurrency
ETag
If-Match
Revision
PATCH/PUT semantics
Deprecation
Compatibility rules
OpenAPI
Generated clients
SSE Envelope
SSE Event Type
SSE Versioning
SSE Cursor/Resume
API security
Rate / size limits
Audit
Observability
Frontend integration
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
GraphQL
gRPC public API
WebSocket command API
generic RPC framework
API gateway product
public internet developer platform
OAuth authorization server
third-party API marketplace
consumer-specific API variants
arbitrary field projection language
JSON:API full standard
OData
HATEOAS
full schema registry product
exactly-once SSE delivery
automatic API version translation for all old clients
```

---

# 6. API Surface Categories

正式区分：

```text
PUBLIC_UI_API
OPERATOR_API
INTERNAL_MODULE_API
SSE_PROJECTION_API
ACTUATOR_API
```

---

# 7. PUBLIC_UI_API

用于：

```text
unm frontend
```

---

# 8. OPERATOR_API

用于：

```text
authorized CLI
production operations
manual governed commands
```

---

# 9. INTERNAL_MODULE_API

不是 HTTP。

指：

```text
module/api/
Java public contracts
```

继续遵循 Spring Modulith。

---

# 10. SSE_PROJECTION_API

仅用于：

```text
UI projection updates
```

不传递 command。

---

# 11. ACTUATOR_API

继续由：

```text
Spring Boot Actuator
```

处理。

不能与业务 REST 混为一套。

---

# 12. Base Path

V1 REST：

```text
/api/v1
```

---

# 13. API Version Strategy

V1 使用：

```text
major version in path
```

例如：

```text
/api/v1/positions
```

---

# 14. Why Major In Path

简单、可见、前端明确。

V1 不采用：

```text
Accept: application/vnd...
```

作为唯一版本机制。

---

# 15. Minor Compatible Evolution

在 `/api/v1` 内允许：

```text
add optional response field
add new enum only when client policy safe
add optional request field with safe default
add new endpoint
add new error code
```

---

# 16. Breaking Change

需要：

```text
/api/v2
```

或显式 compatibility adapter。

Breaking 至少包括：

```text
remove field
rename field
change field type
change requiredness incompatibly
change semantic unit
change Decimal representation
change endpoint side-effect semantics
change idempotency behavior
change pagination semantics
```

---

# 17. API Version ≠ Release Version

例如：

```text
release 1.9.4
```

仍可运行：

```text
/api/v1
```

---

# 18. Contract Catalog

```text
ApiContractCatalog
├── apiMajorVersion
├── endpointContracts
├── dtoSchemas
├── errorCatalogVersion
├── sseCatalogVersion
└── catalogHash
```

---

# 19. Endpoint Contract

```text
ApiEndpointContract
├── operationId
├── method
├── path
├── requestSchemaRef nullable
├── responseSchemaRef
├── authorizationPermission nullable
├── idempotencyPolicy
├── concurrencyPolicy
├── auditPolicy
├── paginationPolicy nullable
├── deprecation nullable
└── contractHash
```

---

# 20. Stable operationId

OpenAPI `operationId`：

```text
stable
unique
semantic
```

例如：

```text
listPositions
getPosition
createConfigChangeSet
approveIncident
```

---

# 21. DTO Ownership

每个 module 的 REST DTO建议：

```text
module/api/web/
```

或统一：

```text
infrastructure/web/<module>/
```

但必须：

```text
domain model != HTTP DTO
```

---

# 22. No Entity Serialization

禁止：

```text
return PositionEntity
return jOOQ Record
return JPA Entity
```

直接给 Jackson。

---

# 23. DTO Naming

建议：

```text
PositionResponse
CreateConfigChangeSetRequest
IncidentSummaryResponse
PageResponse<T>
ApiErrorResponse
```

---

# 24. JSON Naming

统一：

```text
camelCase
```

---

# 25. JSON Encoding

```text
UTF-8
application/json
```

---

# 26. Financial Decimal Representation

正式：

```text
JSON string
```

例如：

```json
{
  "price": "103245.12000000",
  "quantity": "0.00125000",
  "netProfitRate": "0.0125"
}
```

---

# 27. Why Decimal String

避免：

```text
JavaScript IEEE-754
```

破坏精度。

---

# 28. Decimal Input

也使用：

```text
string
```

后端转：

```text
BigDecimal
```

---

# 29. Reject Invalid Decimal

禁止：

```text
NaN
Infinity
scientific notation if contract disallows
locale comma
```

---

# 30. Canonical Decimal

API可返回：

```text
plain string
```

不使用 scientific notation。

---

# 31. Scale

不要假设所有字段同 scale。

每字段 OpenAPI schema描述：

```text
precision/scale semantics
```

---

# 32. Rates

继续：

```text
0.01 = 1%
```

API字段名尽量：

```text
...Rate
```

---

# 33. Money Currency

若字段不是固定 quote currency，必须同时包含：

```text
currency
amount
```

或 typed object。

---

# 34. Time Representation

正式：

```text
ISO-8601 UTC
```

例如：

```text
2026-09-29T10:15:30.123Z
```

---

# 35. Java Time

后端：

```text
Instant
```

---

# 36. Local Date

只有日历语义如：

```text
riskDay
```

使用：

```text
YYYY-MM-DD
```

并明确 UTC。

---

# 37. Duration

API使用：

```text
ISO-8601 duration
```

例如：

```text
PT30S
```

---

# 38. ID Representation

UUID/opaque IDs：

```text
string
```

前端不能从 ID结构推导业务语义。

---

# 39. Enum Representation

JSON：

```text
UPPER_SNAKE_CASE
```

与 Java enum稳定值一致。

---

# 40. Enum Compatibility

新增 response enum可能打破：

```text
exhaustive frontend switch
```

因此 frontend必须：

```text
default UNKNOWN rendering
```

---

# 41. Unknown Enum Policy

对于 display-only response：

```text
render UNKNOWN / fallback
```

对于 command-critical enum：

```text
client must refresh/upgrade
```

---

# 42. Nullability

字段必须明确：

```text
required
nullable
optional
```

三者语义不混用。

---

# 43. Optional Request Field

未提供：

```text
not specified
```

不自动等于：

```text
null
```

除非 contract明确。

---

# 44. PATCH Null

若支持 Merge Patch：

必须明确：

```text
missing = unchanged
null = clear
```

---

# 45. V1 PATCH Policy

推荐：

```text
avoid generic PATCH
```

优先 typed command endpoints。

---

# 46. Why

QSP生产治理对象更适合：

```text
ApproveIncident
ActivateConfigChangeSet
RetireFeatureFlag
```

而不是：

```text
PATCH status = APPROVED
```

---

# 47. Resource CRUD vs Commands

读模型：

```text
GET /positions/{id}
GET /incidents
```

状态迁移：

```text
POST /incidents/{id}/acknowledge
POST /incidents/{id}/resolve
POST /config-change-sets/{id}/approve
```

---

# 48. Do Not Expose State Setter

禁止：

```text
PUT /incident/{id} {status:"RESOLVED"}
```

绕过 use case。

---

# 49. Request Validation

使用：

```text
Jakarta Validation
typed parser
domain precondition validation
```

---

# 50. Validation Layers

```text
Transport Validation
→ Application Validation
→ Domain Validation
```

---

# 51. Transport Validation

例如：

```text
required field
string length
format
enum parse
decimal parse
```

---

# 52. Application Validation

例如：

```text
resource exists
revision matches
actor allowed
command state valid
```

---

# 53. Domain Validation

由领域模块：

```text
business invariants
```

---

# 54. No Business Rules In Controller

Controller不实现：

```text
PnL eligibility
Risk rules
Live readiness
Promotion gate
```

---

# 55. API Error Envelope

统一：

```text
ApiErrorResponse
├── timestamp
├── requestId
├── correlationId
├── status
├── errorCode
├── message
├── details
├── fieldErrors
├── retryable
└── documentationRef nullable
```

---

# 56. Error Code

稳定机器码：

```text
UPPER_SNAKE_CASE
```

例如：

```text
VALIDATION_FAILED
RESOURCE_NOT_FOUND
REVISION_CONFLICT
IDEMPOTENCY_KEY_REUSED_WITH_DIFFERENT_REQUEST
LIVE_TRADING_DISABLED
RECONCILIATION_IN_PROGRESS
ORDER_STATE_UNKNOWN
PERMISSION_DENIED
```

---

# 57. Human Message

可以本地化未来扩展，

但：

```text
client logic must use errorCode
```

---

# 58. Field Error

```text
FieldError
├── field
├── code
├── message
└── rejectedValueSummary nullable
```

---

# 59. No Sensitive Rejected Value

对于：

```text
password
token
SecretRef content
```

不回显原值。

---

# 60. Details

只允许：

```text
safe structured metadata
```

不放：

```text
stack trace
SQL
exchange signed URL
secret
```

---

# 61. HTTP Status Mapping

基本规则：

```text
200 OK
201 Created
202 Accepted
204 No Content
400 Validation / malformed request
401 Unauthenticated
403 Forbidden
404 Resource unavailable/not found per disclosure policy
409 State/Revision/Idempotency conflict
412 If-Match precondition failed
422 Semantically invalid command when useful
429 Rate/backpressure limit
500 Unexpected server error
503 Temporarily unavailable/readiness dependency
```

---

# 62. 409 vs 422

建议：

```text
409 = current state conflict/concurrency/idempotency
422 = syntactically valid but semantically invalid request
```

---

# 63. No Blanket 500

业务拒绝：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
LIVE_TRADING_DISABLED
```

不是 500。

---

# 64. Security Disclosure

某些资源无权限时可：

```text
404
```

避免存在性泄露。

由 endpoint policy决定。

---

# 65. Unexpected Exception

返回：

```text
INTERNAL_ERROR
```

安全 message。

完整 stack：

```text
logs with correlationId
```

---

# 66. Request ID

每个 HTTP 请求：

```text
requestId
```

---

# 67. Incoming Request ID

客户端可提供：

```text
X-Request-ID
```

但后端验证：

```text
length/charset
```

否则生成新的。

---

# 68. Correlation ID

复用 12D：

```text
X-Correlation-ID
```

---

# 69. Request ID ≠ Correlation ID

Request ID：

```text
one HTTP attempt
```

Correlation ID：

```text
broader operation chain
```

---

# 70. Idempotency Key

Header：

```text
Idempotency-Key
```

---

# 71. Idempotency Applicability

所有可能被网络重复提交的：

```text
mutating command endpoint
```

必须明确：

```text
REQUIRED
OPTIONAL
NOT_SUPPORTED
```

---

# 72. Idempotency Policy

```text
ApiIdempotencyPolicy
├── mode
├── scope
├── retention
├── responseReplayPolicy
├── conflictPolicy
└── policyHash
```

---

# 73. Mode

```text
REQUIRED
OPTIONAL
NOT_SUPPORTED
```

---

# 74. Scope

```text
ACTOR_ENDPOINT
ACTOR_OPERATION
GLOBAL_OPERATION
RESOURCE_OPERATION
```

---

# 75. Recommended Default

生产敏感 command：

```text
ACTOR_ENDPOINT
```

或更严格业务 scope。

---

# 76. Key Format

Opaque：

```text
1..128 chars
```

推荐：

```text
UUID
```

但不要求必须 UUID。

---

# 77. Key Storage

保存：

```text
hash of Idempotency-Key
```

即可，

不必明文长期存储。

---

# 78. Request Fingerprint

```text
IdempotencyRequestFingerprint
├── method
├── normalizedPath
├── actorId
├── apiMajorVersion
├── normalizedRequestBodyHash
├── relevantHeadersHash
└── fingerprintHash
```

---

# 79. Body Normalization

使用：

```text
parsed typed request
→ canonical JSON
→ SHA-256
```

而不是原始字节。

---

# 80. Whitespace

以下请求应相同：

```json
{"reason":"x","value":"1.0"}
```

和格式不同但语义相同 JSON。

---

# 81. Decimal Canonicalization

例如：

```text
"1.0"
"1.00"
```

是否同语义由 DTO字段定义。

推荐 BigDecimal canonical：

```text
strip insignificant zeros for fingerprint
```

但原始 display可保留。

---

# 82. Idempotency Record

```text
ApiIdempotencyRecord
├── idempotencyRecordId
├── keyHash
├── scope
├── actorId
├── operationId
├── requestFingerprint
├── status
├── firstRequestId
├── correlationId
├── resourceRef nullable
├── commandRef nullable
├── responseSnapshot nullable
├── httpStatus nullable
├── createdAt
├── completedAt nullable
├── expiresAt
├── rowVersion
└── recordHash
```

---

# 83. Idempotency Status

```text
IN_PROGRESS
COMPLETED
FAILED_REPLAYABLE
UNKNOWN
EXPIRED
```

---

# 84. Create Record Before Command

对于 REQUIRED endpoint：

```text
validate transport
→ reserve Idempotency-Key record
→ invoke application command
→ persist logical result snapshot/ref
→ complete
```

---

# 85. Transaction Boundary

如果 command是纯数据库 transaction且可同库原子：

推荐：

```text
idempotency reservation
+ domain command
+ result ref
```

同 transaction或可靠 orchestration。

---

# 86. External Side Effect Command

HTTP层不能把：

```text
API request + exchange network
```

放一个 DB transaction。

仍按领域链。

---

# 87. API Idempotency For External Side Effect

API只保证：

```text
duplicate HTTP call
→ same logical domain command / ExecutionRequest
```

真正：

```text
Exchange Order duplicate safety
```

由 10C stable clientOrderId负责。

---

# 88. Same Key Same Request

如果 `COMPLETED`：

```text
return stored logical response
```

或重新查询稳定 resource并返回同 logical result。

---

# 89. Same Key Different Request

必须：

```text
409
IDEMPOTENCY_KEY_REUSED_WITH_DIFFERENT_REQUEST
```

---

# 90. Same Key In Progress

返回：

```text
409 or 202
```

统一建议：

```text
409 IDEMPOTENCY_REQUEST_IN_PROGRESS
```

并提供：

```text
resource/operation status ref
```

若已创建。

---

# 91. Unknown Idempotency State

例如服务器在外部副作用边界崩溃：

```text
UNKNOWN
```

不能：

```text
delete record and retry
```

---

# 92. UNKNOWN Handling

返回：

```text
409/503 with stable error
```

并引导：

```text
query operation/resource status
```

---

# 93. No Blind Retry From API Layer

---

# 94. Failed Replayable

对于明确：

```text
command未产生业务副作用
```

可以保存失败响应并允许同 key replay同失败结果。

是否允许新 key重试由业务决定。

---

# 95. Validation Failure

在 idempotency record reserve前：

```text
400
```

通常无需占 key。

---

# 96. Authorization Failure

同样：

```text
403
```

不建立成功 command idempotency record。

---

# 97. Domain Rejection

例如：

```text
LIVE_TRADING_DISABLED
```

如果 command已经进入业务处理，

推荐记录：

```text
COMPLETED logical rejection
```

重复相同 key返回一致拒绝。

---

# 98. Why

避免同一用户点击多次后：

```text
第一次 reject
第二次环境变好突然执行
```

造成 request语义变化。

---

# 99. Retry With New Intent

如果用户希望重新尝试：

```text
new Idempotency-Key
```

表示：

```text
new command attempt
```

---

# 100. Idempotency Retention

由 endpoint policy定义。

生产 command需覆盖：

```text
reasonable client retry window
incident/recovery window
```

---

# 101. Idempotency Expiry

记录 expiry后：

旧 key是否可复用？

V1：

```text
no intentional key reuse
```

客户端必须新 key。

---

# 102. Server Expired Record

若收到已知 expired key hash：

可：

```text
409 IDEMPOTENCY_KEY_EXPIRED
```

在 tombstone窗口内。

---

# 103. Idempotency Tombstone

可按 12F：

```text
retain key hash + operation
```

更久，

避免危险复用。

---

# 104. No Secret In Response Snapshot

---

# 105. Response Snapshot

只保存：

```text
minimal replayable response
```

不保存：

```text
full giant list
transient generated URLs
secret
```

---

# 106. Async Commands

返回：

```text
202 Accepted
```

带：

```text
operationId / jobId / resourceRef
```

---

# 107. 202 Meaning

只表示：

```text
accepted for processing
```

不是：

```text
completed
```

---

# 108. Async Idempotency

同 key重复：

返回同：

```text
operation/job/resource ref
```

---

# 109. Job Idempotency Separate

12H Job自身仍有：

```text
job idempotency key
```

HTTP Idempotency-Key只映射到：

```text
same application command
```

---

# 110. Example — Manual Reconciliation

```text
POST /api/v1/accounts/{id}/reconciliations
Idempotency-Key: X

→ creates one ReconciliationRequest
→ may enqueue one Job
→ duplicate HTTP key returns same ReconciliationRequest
→ Job queue also independently deduplicates
```

---

# 111. Example — Live Control Change

如果有：

```text
POST /api/v1/live-control/enable
```

必须：

```text
Human RBAC
fresh preconditions
Idempotency-Key
expected revision
audit
```

重复同 key：

```text
same logical command
```

绝不绕过 10D/10F。

---

# 112. Example — Emergency Restriction

```text
POST /api/v1/live-control/block-entries
```

允许 idempotent：

同 key/same payload：

```text
same restriction action
```

---

# 113. Example — Execution Order

V1 不提供：

```text
POST /api/v1/orders
```

让 operator直接买卖。

交易订单只能来自：

```text
StrategyDecision
→ TradingIntent
→ Eligibility
→ ExecutionRequest
```

---

# 114. No Generic Order Placement API

Architecture/API test必须确认不存在。

---

# 115. Optimistic Concurrency

可修改 governance resource：

```text
rowVersion
```

或：

```text
revision
```

---

# 116. ETag

GET 单资源可返回：

```text
ETag: "rev-17"
```

---

# 117. If-Match

敏感 update/command：

客户端可/必须：

```text
If-Match: "rev-17"
```

---

# 118. Stale Revision

返回：

```text
412 PRECONDITION_FAILED
```

或领域使用：

```text
409 REVISION_CONFLICT
```

必须项目统一。

---

# 119. Recommended Rule

标准资源替换：

```text
If-Match mismatch → 412
```

typed command expectedRevision：

```text
domain conflict → 409 REVISION_CONFLICT
```

---

# 120. Revision In Request

对于命令：

```text
expectedRevision
```

可显式在 request body中。

---

# 121. Do Not Trust ETag Alone For Domain Meaning

例如：

```text
ChampionRevision
RiskPolicyVersion
LiveControlRevision
```

必须继续由领域检查。

---

# 122. Lost Update Prevention

任何管理页面：

```text
load
edit
save
```

若 resource可并发修改，

必须：

```text
revision-aware
```

---

# 123. No Last-Write-Wins By Default

生产治理对象禁止无条件覆盖。

---

# 124. PUT Semantics

若使用：

```text
PUT
```

表示：

```text
complete replacement of mutable representation
```

---

# 125. PATCH Semantics

V1尽量避免通用 PATCH。

若存在：

```text
application/merge-patch+json
```

必须单独 contract/test。

---

# 126. Command Endpoint

优先：

```text
POST /resource/{id}/actions
```

---

# 127. Read Endpoint Idempotency

GET天然：

```text
safe
idempotent
```

但不能产生隐藏业务 side effect。

---

# 128. No GET Mutation

永久禁止：

```text
GET /enable-live
GET /cancel-order
```

---

# 129. DELETE Semantics

只有真正资源删除才使用。

QSP 多数治理/正式记录：

```text
no hard delete
```

所以更常用：

```text
POST /retire
POST /cancel
POST /archive
```

---

# 130. Pagination

统一：

```text
cursor-based
```

用于不断增长的大表。

---

# 131. Cursor Page Response

```text
CursorPageResponse<T>
├── items
├── nextCursor nullable
├── hasMore
└── pageSize
```

---

# 132. Cursor Opaque

客户端不得解析。

---

# 133. Cursor Contents

可编码：

```text
sort key
tie-breaker ID
filter hash
```

并签名/完整性保护可选。

---

# 134. Cursor Filter Binding

如果 filter变了：

旧 cursor：

```text
invalid
```

---

# 135. Page Size

每 endpoint：

```text
default
max
```

---

# 136. No Unlimited Page

禁止：

```text
size=1000000
```

---

# 137. Offset Pagination

小静态列表可用，

但 V1统一建议：

```text
cursor for history/event tables
simple list for bounded catalogs
```

---

# 138. Sorting

只允许：

```text
allowlisted fields
```

---

# 139. No Arbitrary SQL Sort

---

# 140. Filtering

typed query params。

例如：

```text
status
symbol
from
to
severity
strategyId
```

---

# 141. Filter Limits

时间范围、list长度、search长度必须 bounded。

---

# 142. Search

V1使用：

```text
simple safe search
```

不接受 Lucene/SQL表达式。

---

# 143. Empty Collection

返回：

```json
[]
```

不是 `null`。

---

# 144. Map

只有 key domain稳定时使用 JSON object。

否则：

```text
list of entries
```

避免动态字段schema不可控。

---

# 145. Boolean Naming

统一：

```text
enabled
ready
active
allowed
```

避免：

```text
isXxx
```

在 JSON 中混乱，除非已有约定。

---

# 146. Derived Values

Response必须区分：

```text
authoritative
derived
projection
```

可通过命名/DTO文档说明。

---

# 147. Monetary Snapshot Freshness

涉及：

```text
Portfolio
Risk
Market
```

Response应带：

```text
asOf / observedAt / revision
```

---

# 148. API Read Consistency

V1默认：

```text
read committed / projection consistency
```

不承诺跨多个 endpoint的全局事务快照。

---

# 149. Composite Dashboard

需要一致性时：

提供：

```text
single composed query endpoint
```

并返回各 component：

```text
revision/asOf
```

---

# 150. No Frontend Join Of Hidden Business Rules

Dashboard API可组合 display projection，

但不能让前端自己推导：

```text
Live Ready
Risk Allow
Eligibility
```

---

# 151. OpenAPI

必须生成：

```text
OpenAPI 3.x
```

---

# 152. OpenAPI Authority

代码与 automated contract tests共同为 authority。

推荐：

```text
springdoc/openapi compatible generation
```

需确认 Spring Boot 4兼容依赖。

---

# 153. Dependency Version

Codex实现时：

```text
use project-approved compatible OpenAPI library
```

不要盲用旧版本。

---

# 154. OpenAPI Must Include

```text
operationId
request/response schemas
enum values
Decimal as string
date-time format
error response
auth requirements
idempotency header
If-Match where applicable
deprecation
```

---

# 155. OpenAPI CI

生成 spec并：

```text
validate
diff against baseline
```

---

# 156. Contract Diff

至少区分：

```text
NON_BREAKING
BREAKING
UNKNOWN
```

---

# 157. Breaking Diff

CI：

```text
fail
```

除非：

```text
approved major-version change
```

---

# 158. Generated Client

前端可：

```text
generate TypeScript types/client
```

或手写 client + generated types。

---

# 159. Single API Client Layer

unm：

```text
src/api/
```

统一封装。

---

# 160. No Direct fetch Everywhere

业务组件禁止散落：

```text
fetch()
axios.create()
```

---

# 161. Client Responsibilities

统一：

```text
base URL
auth credentials/token handling
requestId/correlation
error parsing
idempotency header
ETag
timeout
retry policy
```

---

# 162. Client Retry Policy

GET：

可对明确 transient network错误：

```text
bounded retry
```

---

# 163. Mutating Request Retry

只有：

```text
Idempotency-Key present
endpoint policy permits
```

前端才可自动重发 HTTP。

---

# 164. Even With Key

如果返回：

```text
UNKNOWN / ambiguous operation status
```

客户端不得无限重试。

---

# 165. Client Timeout

超时显示：

```text
Operation status unknown; check resource/operation status
```

对于 production-sensitive command。

---

# 166. No “Request Failed, Try Again” Blind Message

尤其：

```text
Live / Order / Cancel / Deployment / Purge
```

---

# 167. Error Mapping Frontend

统一：

```text
errorCode → typed UI behavior
```

human message只展示。

---

# 168. SSE Endpoint

V1：

```text
/api/v1/events
```

或按 scope：

```text
/api/v1/events/system
```

---

# 169. SSE Is Read-Only

客户端不能通过 SSE：

```text
send command
```

---

# 170. SSE Envelope

```text
ApiSseEvent
├── eventId
├── eventType
├── eventVersion
├── occurredAt
├── emittedAt
├── correlationId nullable
├── subjectRef nullable
├── payload
└── payloadHash nullable
```

---

# 171. Event ID

用于：

```text
resume cursor
```

不等于：

```text
domainEventId
```

---

# 172. Event Type

稳定：

```text
MarketUpdated
SignalUpdated
DecisionCreated
PositionUpdated
PortfolioUpdated
SystemStateChanged
AlertStateChanged
IncidentUpdated
ConfigSnapshotUpdated
JobUpdated
...
```

---

# 173. Event Version

每 event type独立：

```text
integer
```

---

# 174. SSE Breaking Change

若 payload breaking：

```text
eventVersion +1
```

---

# 175. Compatible Addition

同 eventVersion可：

```text
add optional field
```

但需 contract test。

---

# 176. SSE Projection

payload应为：

```text
small projection/ref
```

不是完整 domain aggregate dump。

---

# 177. SSE No Secret

---

# 178. SSE Ordering

保证：

```text
per connection emission order
```

但不承诺：

```text
global domain total order
```

---

# 179. SSE Delivery

语义：

```text
at-least-once possible
```

客户端必须：

```text
idempotently update projection
```

---

# 180. Last-Event-ID

支持：

```text
Last-Event-ID
```

---

# 181. Resume Store

V1 可维护 bounded durable/short-lived：

```text
SSE replay buffer
```

---

# 182. Replay Buffer Authority

不是 domain event source of truth。

只是：

```text
UI resume projection
```

---

# 183. Resume Window

配置：

```text
max age
max events
```

---

# 184. Resume Too Old

返回/发送：

```text
RESYNC_REQUIRED
```

客户端：

```text
reload current projections via REST
```

---

# 185. No Infinite SSE History

---

# 186. SSE Event Dedup

前端按：

```text
eventId
```

短窗口 dedup。

---

# 187. Projection Revision

事件 payload尽量带：

```text
subjectRevision
```

防止旧事件覆盖新状态。

---

# 188. Out-of-Order UI Events

若：

```text
incoming revision <= current revision
```

忽略。

---

# 189. Event Snapshot Fallback

关键页 reconnect：

```text
REST snapshot first
→ subscribe/resume
```

---

# 190. SSE Authorization

连接时：

```text
authenticated
authorized event scope
```

---

# 191. No Sensitive Event Broadcast

不同权限用户：

```text
filter event payload/scope
```

---

# 192. SSE Actor Leakage

不广播：

```text
email
secret
token
```

---

# 193. SSE Backpressure

慢客户端：

```text
bounded buffer
```

---

# 194. Slow Client Overflow

断开并：

```text
RESYNC_REQUIRED
```

不无限缓存。

---

# 195. SSE Heartbeat

可发送：

```text
comment/heartbeat
```

用于连接健康。

---

# 196. SSE Does Not Define Business Freshness

Market freshness仍由：

```text
Market Readiness
```

定义。

---

# 197. API Authentication

沿用 12A。

---

# 198. Authorization

每 EndpointContract明确：

```text
required permission
```

---

# 199. No Frontend-Only Authorization

按钮隐藏不是权限边界。

---

# 200. CSRF / Session

若使用 cookie session：

生产 mutating API必须：

```text
CSRF protection
```

按 12A/12B。

---

# 201. Bearer Token

如使用 OIDC bearer：

按标准验证。

---

# 202. CORS

沿用 12B allowlist。

---

# 203. Request Size Limit

必须：

```text
global + endpoint-specific
```

---

# 204. JSON Depth Limit

防：

```text
deep nesting abuse
```

---

# 205. Collection Length Limit

Request arrays：

```text
bounded
```

---

# 206. String Length Limit

所有 free text：

```text
bounded
```

---

# 207. Reason Fields

例如：

```text
reason
comment
summary
```

允许 human text但有限长。

---

# 208. HTML

API默认接收：

```text
plain text
```

前端输出 escape。

---

# 209. File Upload

不属于通用 API。

如未来导入：

```text
dedicated endpoint
content type/size/hash scanning
```

---

# 210. URI Input

复用 12B SSRF policy。

---

# 211. Rate Limiting

V1 可实现简单：

```text
per principal / endpoint group
```

特别保护：

```text
auth
manual production commands
expensive research commands
```

---

# 212. Rate Limit ≠ Authorization

---

# 213. 429

返回：

```text
RATE_LIMITED
```

可带：

```text
Retry-After
```

---

# 214. No Rate Limit On Critical Internal Recovery

HTTP rate limiter不影响内部 12H recovery jobs。

---

# 215. Command Audit

生产敏感 endpoint：

```text
request actor
requestId
correlationId
operationId
resource
idempotency key hash
expected revision
result
```

进入 audit。

---

# 216. No Full Sensitive Body In Audit

只存：

```text
safe semantic summary / hashes
```

---

# 217. API Access Log

结构化：

```text
method
route template
status
duration
requestId
correlationId
actorType
```

---

# 218. No Raw Query In Metrics

route label：

```text
/api/v1/incidents/{id}
```

而不是具体 ID path。

---

# 219. Metrics

建议：

```text
qsp_api_requests_total{method,route_group,status_group}
qsp_api_request_duration_seconds{method,route_group}
qsp_api_errors_total{error_group}
qsp_api_idempotency_total{result,operation_group}
qsp_api_concurrency_conflicts_total{operation_group}
qsp_api_sse_connections
qsp_api_sse_events_total{event_group}
qsp_api_sse_resync_total{reason}
```

---

# 220. No ID Metric Tags

---

# 221. Error Group

低基数：

```text
VALIDATION
AUTH
AUTHZ
CONFLICT
BUSINESS_REJECTION
DEPENDENCY
SYSTEM
```

---

# 222. Observability

12D Dashboard应可看到：

```text
API error rate
latency
409/412 rate
idempotency conflicts
SSE connection health
SSE resync count
```

---

# 223. Alerts

至少：

```text
API_5XX_RATE_HIGH
API_LATENCY_HIGH
API_IDEMPOTENCY_UNKNOWN_STATE
API_IDEMPOTENCY_CONFLICT_SPIKE
API_SSE_RESYNC_SPIKE
API_CONTRACT_DRIFT
```

---

# 224. API 4xx Spike

不自动等于系统故障。

需按：

```text
auth abuse / client bug / deployment mismatch
```

分类。

---

# 225. Frontend/Backend Compatibility

12E 已要求 release bundle兼容。

12I增加：

```text
frontendSupportedApiMajor
backendApiMajor
```

---

# 226. Runtime Version Endpoint

可返回：

```text
apiMajorVersion
contractCatalogHash
```

---

# 227. Frontend Startup Check

如果 frontend不支持 backend major：

```text
blocking compatibility screen
```

而不是继续错误调用。

---

# 228. Contract Catalog Hash

用于：

```text
diagnostic
```

不要求完全相同才兼容。

---

# 229. Deprecation

```text
ApiDeprecation
├── deprecatedSince
├── replacementOperationId nullable
├── plannedRemovalMajor nullable
├── message
└── deprecationHash
```

---

# 230. Deprecated Endpoint

响应可加：

```text
Deprecation
Sunset
Link
```

标准 header（若适用）。

---

# 231. No Silent Removal

至少：

```text
one documented transition
```

再 major removal。

---

# 232. Internal Frontend-Only API

即使只有 unm 调用，

仍遵：

```text
contract governance
```

---

# 233. OpenAPI Snapshot

Release中保存：

```text
openapi-v1.json/yaml hash
```

---

# 234. Release Manifest Integration

12E ReleaseManifest增加：

```text
apiMajorVersion
openApiSpecHash
sseCatalogVersion
```

---

# 235. Production Acceptance Integration

10F检查：

```text
OpenAPI generation PASS
contract diff PASS
frontend/backend major compatible
no unresolved breaking diff
idempotency persistence healthy
SSE endpoint authenticated
production command endpoints require correct permissions
```

---

# 236. Deployment Integration

部署后验证：

```text
/api/v1 health-compatible probe
version endpoint
OpenAPI hash expected
frontend compatibility
```

---

# 237. Idempotency Persistence

建议表：

```text
api_idempotency_record
```

---

# 238. Idempotency Unique Key

例如：

```text
(scope, actor_id, operation_id, key_hash)
```

唯一。

---

# 239. Concurrent Duplicate Request

第一个：

```text
IN_PROGRESS
```

第二个同 key：

```text
does not execute command
```

---

# 240. Crash Before Domain Command

重启可：

```text
mark safely replayable / expire according to state
```

---

# 241. Crash After Domain Commit Before Idempotency Completion

必须：

```text
reconcile by command/resource reference
```

不能重执副作用。

---

# 242. Idempotency Reconciler

```text
ApiIdempotencyReconciler
```

扫描：

```text
stale IN_PROGRESS
UNKNOWN
```

---

# 243. Reconciler

根据 EndpointContract：

```text
query domain command/resource state
```

不自己产生业务副作用。

---

# 244. External Side Effect Unknown

如果 API command最终映射到：

```text
Order UNKNOWN
```

IdempotencyRecord保持：

```text
UNKNOWN / result ref
```

直到 domain recovery明确。

---

# 245. No HTTP Layer Exchange Query

API IdempotencyReconciler不直接调用 Binance。

调用：

```text
trading application query/recovery status
```

---

# 246. Idempotency Recovery Reason Codes

至少：

```text
IDEMPOTENCY_KEY_REQUIRED
IDEMPOTENCY_KEY_INVALID
IDEMPOTENCY_KEY_REUSED_WITH_DIFFERENT_REQUEST
IDEMPOTENCY_REQUEST_IN_PROGRESS
IDEMPOTENCY_KEY_EXPIRED
IDEMPOTENCY_RESULT_UNKNOWN
IDEMPOTENCY_RECORD_RECOVERED
```

---

# 247. API Operation Record

长命令可统一：

```text
ApiOperation
├── operationId
├── operationType
├── status
├── subjectRef
├── requestedAt
├── completedAt nullable
├── resultRef nullable
├── errorCode nullable
├── revision
└── operationHash
```

---

# 248. Operation Status

```text
ACCEPTED
RUNNING
SUCCEEDED
FAILED
REJECTED
UNKNOWN
CANCELLED
```

---

# 249. Do Not Duplicate Domain Run

如果已有：

```text
BacktestRun
ReconciliationRun
DeploymentRun
ArchiveRun
```

API直接返回 domain run ref。

不要创建多余 ApiOperation。

---

# 250. Generic Operation Only When Needed

---

# 251. Commands With Immediate DB Result

返回：

```text
200/201
```

---

# 252. Commands Enqueuing Job

返回：

```text
202
```

---

# 253. Commands Rejected By Domain

返回：

```text
409/422
```

带稳定 errorCode。

---

# 254. Command Result Snapshot

```text
ApiCommandResultSnapshot
├── operationId
├── resultType
├── subjectRef nullable
├── domainStatus nullable
├── responseBody
├── responseHash
└── immutable
```

---

# 255. Idempotency Response Replay

不需要保留：

```text
dynamic timestamp per retry
```

应该返回：

```text
original logical result
```

---

# 256. Header `Idempotent-Replay`

可选：

```text
Idempotent-Replay: true
```

方便诊断。

---

# 257. Header `X-QSP-Config-Revision`

响应可：

```text
X-QSP-Config-Revision
```

用于诊断。

不是业务 authority。

---

# 258. Header `X-QSP-Release`

可选安全短版本。

---

# 259. No Internal Host Header Leakage

---

# 260. API Error Retryable

`retryable` 只是：

```text
transport/application guidance
```

不是：

```text
safe to repeat external side effect
```

---

# 261. For Production Mutation

即使：

```text
retryable=true
```

客户端仍需：

```text
same Idempotency-Key
```

---

# 262. Error Documentation

`documentationRef`只能：

```text
safe relative doc/runbook identifier
```

不暴露内部 file path/secret。

---

# 263. Stable Error Catalog

```text
ApiErrorCatalog
├── version
├── errorDefinitions
└── catalogHash
```

---

# 264. Error Definition

```text
errorCode
defaultHttpStatus
category
retrySemantics
description
```

---

# 265. Domain Reason Code Mapping

例如 05C：

```text
LIVE_TRADING_DISABLED
RECONCILIATION_IN_PROGRESS
NO_AVAILABLE_CAPITAL
```

API尽量直接保留稳定 reason code，

不重新发明不同名字。

---

# 266. Multiple Violations

对于 validation：

返回：

```text
fieldErrors[]
```

对于 domain decision：

保留：

```text
primary reason
details/evidence summary
```

---

# 267. No Full Decision Evidence Leak

Production API只暴露：

```text
safe evidence
```

内部敏感字段根据 permission过滤。

---

# 268. Field-Level Authorization

V1尽量避免复杂字段 ACL。

优先：

```text
separate summary/detail endpoints
```

---

# 269. Security-Sensitive Detail

例如：

```text
Security Incident
Credential metadata
```

用独立 permission。

---

# 270. API Documentation

必须提供：

```text
OpenAPI
error catalog
idempotency semantics
concurrency semantics
SSE event catalog
```

---

# 271. Markdown Developer Docs

建议：

```text
docs/api/API-CONVENTIONS.md
docs/api/IDEMPOTENCY.md
docs/api/SSE.md
```

---

# 272. Runbooks

Codex 必须生成：

```text
docs/runbooks/API-IDEMPOTENCY-UNKNOWN.md
docs/runbooks/API-CONTRACT-BREAKING-CHANGE.md
docs/runbooks/SSE-RESYNC.md
```

---

# 273. API-IDEMPOTENCY-UNKNOWN

至少：

```text
locate IdempotencyRecord
inspect operation/resource ref
do not delete record
do not blind retry
inspect domain status
for trading inspect Order/ExecutionRequest through Trading API
resolve/reconcile
mark record only from authoritative result
```

---

# 274. API-CONTRACT-BREAKING-CHANGE

至少：

```text
generate current OpenAPI
diff baseline
classify breaking/non-breaking
choose v1-compatible adaptation or v2
update frontend support
release together
verify production compatibility
```

---

# 275. SSE-RESYNC

至少：

```text
inspect Last-Event-ID
determine resume-window status
if too old → REST snapshot
reset local projection revision
resubscribe
never infer missing business events manually
```

---

# 276. Persistence

建议：

```text
api_idempotency_record
api_command_result_snapshot
api_operation
api_contract_metadata
api_error_catalog_metadata
api_sse_cursor_metadata optional
api_audit
```

---

# 277. SSE Replay Storage

如果 durable：

可以：

```text
api_sse_event_buffer
```

只保留短窗口。

---

# 278. Alternative SSE Buffer

也可：

```text
in-memory + resync-required
```

如果 V1接受断线后 snapshot reload。

推荐：

```text
bounded PostgreSQL short replay for operator UX
```

但不是 domain authority。

---

# 279. SSE Buffer Retention

12F：

```text
SHORT
```

---

# 280. Idempotency Retention

12F：

```text
OPERATIONAL_DURABLE / GOVERNANCE_RECORD depending endpoint
```

---

# 281. Privacy

Idempotency Record不应包含：

```text
full personal request body
```

只存：

```text
hash + safe result snapshot
```

---

# 282. Secret Handling

API Request DTO若包含：

```text
SecretRef
```

仅 alias。

无 plaintext secret返回。

---

# 283. Credential APIs

如未来 rotation：

请求 secret material也必须：

```text
dedicated secret channel
never response echo
```

继续由 12B治理。

---

# 284. Contract Tests

必须自动验证：

```text
DTO serialization
Decimal strings
Instant format
Enum values
Nullability
Error envelope
OpenAPI
Idempotency headers
ETag
SSE schemas
```

---

# 285. Golden Contract Snapshot

保存：

```text
OpenAPI baseline
SSE catalog baseline
error catalog baseline
```

在 repo。

---

# 286. Contract Snapshot Review

变更时：

```text
human-readable diff
```

---

# 287. No Blind Snapshot Update

禁止测试失败时：

```text
update golden
```

不审查。

---

# 288. Consumer Contract

unm frontend build对：

```text
generated types/current OpenAPI
```

编译。

---

# 289. Frontend Type Strictness

TypeScript：

```text
strict
```

---

# 290. Decimal Client Type

可定义：

```text
type DecimalString = string
```

---

# 291. Instant Client Type

可定义：

```text
type InstantString = string
```

---

# 292. No `number` For Financial Amount

TypeScript contract test检查。

---

# 293. API Client Idempotency Helper

unm：

```text
createIdempotencyKey()
```

每个用户 intent一次。

---

# 294. UI Double Click

按钮提交后：

```text
disabled/pending
```

但这只是 UX。

真正安全：

```text
server Idempotency-Key
```

---

# 295. Browser Reload

若 command pending：

UI可通过：

```text
operation/resource status
```

恢复。

---

# 296. Do Not Generate New Key On Automatic Retry

同 logical user action：

```text
same key
```

---

# 297. New Explicit User Action

用户明确：

```text
Try Again
```

在确认前次 terminal rejection后，

生成：

```text
new key
```

---

# 298. Unknown Previous Action

不能直接“Try Again”。

应：

```text
Check Status
```

---

# 299. API Timeout Classes

建议：

```text
CONNECT_TIMEOUT
READ_TIMEOUT
CLIENT_ABORT
SERVER_TIMEOUT
```

---

# 300. Timeout UI

Production mutation：

```text
status unknown
```

优先于：

```text
failed
```

---

# 301. Request Cancellation

Browser取消 HTTP：

```text
does not imply server command cancelled
```

---

# 302. No AbortController Business Assumption

Frontend不能因为：

```text
AbortController.abort()
```

就显示业务已取消。

---

# 303. Async Cancel

若业务支持取消：

调用专用：

```text
Cancel...Command
```

---

# 304. HTTP Retry Intermediaries

反向代理可能重试。

因此 production mutation：

```text
idempotency required
```

不能只信浏览器不会重复。

---

# 305. Proxy Timeout

同样：

```text
request may have reached server
```

---

# 306. Idempotency Reservation Concurrency

两个节点/线程同 key：

数据库 unique constraint + lock：

```text
one owner
```

---

# 307. Multi-Instance Future

12I设计应支持：

```text
shared PostgreSQL idempotency
```

---

# 308. No Sticky Session Assumption

---

# 309. API Read Caching

敏感/快速变化状态：

默认：

```text
Cache-Control: no-store
```

---

# 310. Static Catalog

例如：

```text
Config Catalog
Error Catalog
```

可：

```text
ETag + conditional GET
```

---

# 311. Financial/Live State

默认：

```text
no-store
```

避免 stale browser/proxy。

---

# 312. ETag For Read Cache

不等于 concurrency ETag语义，

但同 header机制。

---

# 313. Last-Modified

V1可不依赖。

---

# 314. Compression

HTTP gzip/br可由服务器/proxy。

不得影响 request fingerprint：

```text
fingerprint parsed semantic body
```

---

# 315. Content-Type

Mutation：

```text
application/json
```

不接受：

```text
text/plain JSON
```

---

# 316. Accept

客户端：

```text
application/json
```

SSE：

```text
text/event-stream
```

---

# 317. Unsupported Media

```text
415
```

---

# 318. Method Not Allowed

```text
405
```

---

# 319. API Root

可提供：

```text
GET /api/v1
```

返回：

```text
apiMajorVersion
release
docs capability refs
```

不返回敏感内部信息。

---

# 320. OpenAPI Endpoint

生产可：

```text
authenticated
```

或发布静态 spec。

---

# 321. Swagger UI

生产默认：

```text
disabled or operator-only
```

---

# 322. Actuator Separation

不要把：

```text
/actuator
```

挂到 `/api/v1`。

---

# 323. API RBAC Permissions

沿用各 module既有权限。

12I可新增：

```text
API_CONTRACT_READ
API_IDEMPOTENCY_READ
API_IDEMPOTENCY_ADMIN
```

---

# 324. Idempotency Admin

仅用于：

```text
inspect/reconcile records
```

不能：

```text
delete unknown record to force retry
```

---

# 325. Human-Only Idempotency Recovery

对于生产敏感 UNKNOWN record：

```text
Human/operator review
```

或 domain recovery自动明确。

---

# 326. No “Force Complete”

UI不提供：

```text
mark idempotency completed
```

手工按钮。

只能：

```text
reconcile from authoritative domain state
```

---

# 327. API Audit Events

至少：

```text
API_IDEMPOTENCY_CONFLICT
API_IDEMPOTENCY_UNKNOWN
API_IDEMPOTENCY_RECOVERED
API_CONTRACT_BREAKING_CHANGE_APPROVED
API_DEPRECATED_OPERATION_USED
```

---

# 328. Deprecation Usage Metrics

低基数按：

```text
operation_group
```

---

# 329. No operationId Explosion

operationId catalog bounded。

可作为 metric label。

---

# 330. SSE Event Catalog

```text
SseEventCatalog
├── catalogVersion
├── eventDefinitions
└── catalogHash
```

---

# 331. SSE Event Definition

```text
eventType
eventVersion
payloadSchema
authorizationScope
retentionClass
subjectRevisionField nullable
definitionHash
```

---

# 332. Unknown SSE Event

Frontend：

```text
ignore safely + log diagnostic
```

不得 crash整个 event loop。

---

# 333. Unknown SSE Version

如果 unsupported：

```text
resync / reload client
```

---

# 334. SSE Event Authorization Change

属于：

```text
breaking/security-sensitive contract change
```

---

# 335. SSE Payload Size

必须：

```text
bounded
```

---

# 336. Large Detail

event只给：

```text
ref
```

客户端 GET detail。

---

# 337. API Security Headers

12B补充：

```text
Content-Type-Options
Frame options/CSP as applicable
Referrer policy
```

主要由 frontend server负责。

---

# 338. No Sensitive URL Query

Mutation不把：

```text
token
secret
reason with PII
```

放 query string。

---

# 339. Command Body

使用 JSON body。

---

# 340. GET Filter PII

尽量不用：

```text
email
```

作为 query。

如果需要 identity search：

独立授权 endpoint。

---

# 341. Logging Query Strings

默认：

```text
redacted/allowlisted
```

---

# 342. Idempotency Key Logging

只记录：

```text
hash prefix
```

不必完整值。

---

# 343. Correlation Propagation

HTTP → Application Command → Job/Event：

保留：

```text
correlationId
causationId
```

---

# 344. Idempotency Key Propagation

不要把 HTTP Idempotency-Key当：

```text
job idempotency key
exchange clientOrderId
```

直接透传。

可以从 logical command映射出各自领域 key。

---

# 345. Example Full Chain

```text
POST /live-control/disable
Idempotency-Key = H1
→ ApiIdempotencyRecord(H1)
→ DisableLiveCommand(commandId=C1)
→ LiveControl revision changes
→ audit
→ HTTP result

H1 ≠ C1
```

---

# 346. Trading Chain Example

```text
StrategyDecision D1
→ TradingIntent T1
→ ExecutionRequest E1
→ Job J1
→ Order O1
→ clientOrderId X1
```

如果某个 API只触发：

```text
manual reconciliation R1
```

则 HTTP key H1只保证：

```text
one R1
```

绝不能映射成：

```text
new E1/O1
```

---

# 347. Idempotency Layering

必须文档化：

```text
HTTP command
→ Api Idempotency

Application command
→ Command/aggregate idempotency

Background Job
→ Job idempotency

Exchange order
→ clientOrderId

Fill
→ exchange trade/fill idempotency
```

---

# 348. Each Layer Independent

任何一层都不能假设：

```text
上层已经幂等
```

所以自己不用保护。

---

# 349. API Rate/Backpressure

昂贵 command如：

```text
start backtest
create archive run
```

可返回：

```text
429 / 503
```

但必须解释：

```text
whether command accepted
```

---

# 350. Admission Before Idempotency?

推荐顺序：

```text
transport validation
auth/authz
idempotency reservation
application admission
```

若 rate limit在 idempotency前：

重复请求可能每次429。

可接受，但文档化。

---

# 351. Production Sensitive Command

优先：

```text
auth
idempotency reserve
domain decision
```

避免重复。

---

# 352. Rate Limit After Reservation

如果拒绝：

可记录逻辑 rejection。

---

# 353. Bulk APIs

V1谨慎。

如果需要：

```text
bulk read
```

可以。

生产 mutation：

```text
avoid generic bulk mutation
```

---

# 354. Bulk Command

若必须：

```text
each item has stable item key/result
```

不能全批模糊成功。

---

# 355. Partial Result

统一：

```text
itemResults[]
```

---

# 356. No Partial Live Bulk Actions

例如：

```text
sell all positions
cancel all exchange orders
```

不通过通用 API暴露。

---

# 357. API Timeouts

区分：

```text
server request timeout
external gateway timeout
job timeout
```

---

# 358. Server Request Timeout

长任务不要保持 HTTP：

```text
minutes
```

应转：

```text
202 + run/job
```

---

# 359. Synchronous Command Budget

短数据库 command。

---

# 360. Long Process

例如：

```text
Backtest
Archive
Deployment
Reconciliation
```

返回 run ref。

---

# 361. Deployment API

12E production deploy command：

必须：

```text
Idempotency-Key
planHash
expected state/revision
Human auth
```

---

# 362. Purge API

12F destructive purge：

必须：

```text
Idempotency-Key
exact planHash
Human auth
```

---

# 363. Config Activation API

12G：

```text
Idempotency-Key
expectedRevision
changeSetHash
```

---

# 364. Job Manual Trigger API

12H：

```text
Idempotency-Key
registered job type
reason
```

---

# 365. Incident Resolve API

12D：

```text
Idempotency-Key
expectedRevision
evidence refs/hash
```

---

# 366. Promotion Approval API

10A：

```text
Idempotency-Key
promotionRequestId
expectedChampionRevision
Human auth
```

---

# 367. Live Enable API

10B/10D/10F：

```text
Idempotency-Key
expectedLiveControlRevision
fresh evidence/preflight
Human auth
```

---

# 368. No “Force” Boolean

Production command DTO禁止模糊：

```text
force=true
```

若有 override：

必须：

```text
separate explicit use case
separate permission
reason
audit
```

---

# 369. No Generic Admin Endpoint

禁止：

```text
POST /admin/execute
POST /admin/state
POST /admin/force
```

---

# 370. API Controller Structure

建议：

```text
Controller
→ Request Mapper
→ Application Command/Query
→ Response Mapper
```

---

# 371. No Repository In Controller

Architecture test。

---

# 372. No Exchange Gateway In Controller

Architecture test。

---

# 373. No AI Gateway In Controller

除 AI Research专用 application use case。

---

# 374. Mapper

DTO ↔ application contract。

不能偷偷：

```text
evaluate business rules
```

---

# 375. JSON Unknown Field Policy

Request：

生产推荐：

```text
reject unknown fields
```

---

# 376. Why

避免 client拼错：

```text
maxPositionCounnt
```

却 silently ignored。

---

# 377. Response Unknown Field

客户端：

```text
ignore unknown optional fields
```

支持兼容扩展。

---

# 378. Jackson Configuration

Request strict：

```text
FAIL_ON_UNKNOWN_PROPERTIES = true
```

至少对 governed mutation DTO。

Read-only query DTO可统一严格。

---

# 379. Enum Unknown Request

```text
400
```

---

# 380. Enum Unknown Response

frontend fallback。

---

# 381. Numeric Overflow

parse：

```text
fail
```

不截断。

---

# 382. Integer IDs

不要用可溢出的 JS number作为 domain ID。

统一 UUID/string。

---

# 383. Boolean Coercion

禁止：

```text
"true"
1
```

自动变 boolean，

除 contract明确。

---

# 384. Date Coercion

禁止：

```text
epoch number
```

混用。

统一 ISO string。

---

# 385. Content Canonicalization

Idempotency fingerprint必须基于：

```text
typed parsed values
```

因此上述 coercion应严格，避免不同原始输入意外同义。

---

# 386. OpenAPI Decimal Schema

例如：

```yaml
type: string
pattern: '^-?[0-9]+(\.[0-9]+)?$'
```

具体可复用 component。

---

# 387. OpenAPI Instant Schema

```text
type: string
format: date-time
```

并文档：

```text
UTC required
```

---

# 388. Common Components

至少：

```text
DecimalString
InstantString
ApiErrorResponse
CursorPageResponse
IdempotencyKeyHeader
IfMatchHeader
```

---

# 389. Error Response All Endpoints

OpenAPI统一引用。

---

# 390. API Schema Names Stable

避免 build生成：

```text
FooDto1
FooDto2
```

随机变化。

---

# 391. Generic Wrapper Caution

OpenAPI对 Java generic：

必须确保 schema清晰。

---

# 392. No `Map<String,Object>` Public DTO

除：

```text
explicit evidence field
```

且有 schema限制。

---

# 393. Evidence JSON

若存在：

```text
evidence
```

应：

```text
typed by context
```

或明确：

```text
JSON object with bounded known structure
```

---

# 394. No Arbitrary Internal Stack In Evidence

---

# 395. API Contract CI

至少：

```text
mvn test
mvn verify
frontend typecheck
OpenAPI generation
OpenAPI lint/validation
breaking-change diff
SSE schema tests
```

---

# 396. Contract Fixture Tests

对关键 endpoint保存：

```text
request/response fixtures
```

---

# 397. Fixture Secret Scan

fixtures不能含真实：

```text
API keys
emails
tokens
```

---

# 398. Example IDs

使用：

```text
synthetic UUIDs
```

---

# 399. API Security Tests

覆盖：

```text
401
403
CSRF if cookie
CORS
unknown fields
oversized body
invalid content type
Secret response scanning
```

---

# 400. Idempotency Tests

至少：

```text
same key same body concurrent
same key same body after restart
same key different body
same key different actor
same key different endpoint
same key in progress
same key completed
same key unknown
expired key
validation failure before reserve
domain rejection replay
DB crash/restart
domain commit then record completion crash
```

---

# 401. External Mutation Idempotency Test

模拟：

```text
HTTP command accepted
domain creates ExecutionRequest
worker sends Exchange order
response lost
HTTP/client times out
same HTTP key retried
```

断言：

```text
no second ExecutionRequest
no second Order
same clientOrderId
UNKNOWN/recovery path
```

---

# 402. Concurrency Tests

至少：

```text
same resource expectedRevision
two updates
one succeeds
one conflict
```

---

# 403. ETag Tests

```text
GET ETag
If-Match correct
If-Match stale
```

---

# 404. Pagination Tests

```text
stable sort
tie breaker
nextCursor
filter mismatch
max page
insert between pages
no duplicate/loss under supported consistency semantics
```

---

# 405. SSE Tests

至少：

```text
event envelope
event version
event id
resume
duplicate event
out-of-order revision
resume too old
slow client overflow
auth filtering
unknown event type
unknown event version
```

---

# 406. Frontend Tests

至少：

```text
DecimalString not number
typed API client only
errorCode mapping
same key on automatic retry
new key on explicit new action
unknown previous action → status check
ETag/revision conflict UI
SSE resync
major compatibility screen
```

---

# 407. Architecture Tests

必须断言：

```text
controllers do not access repositories directly
controllers do not access Binance gateway
controllers do not mutate LiveControl directly outside application command
public DTOs do not expose internal entities/jOOQ records
financial public DTO fields are not double/float
Strategy domain does not depend on web DTOs
API idempotency layer does not call Exchange gateway
API idempotency key is not used as clientOrderId
API idempotency key is not used as Job idempotency key directly
SSE publisher consumes projection/application events, not exposes internal domain object serialization
no generic order placement controller exists
no generic admin force endpoint exists
```

---

# 408. PostgreSQL Testcontainers

覆盖：

```text
idempotency unique scope
concurrent reserve
record transitions
restart recovery
unknown reconciliation
response snapshot
expiry/tombstone
API operation refs
audit
```

---

# 409. Multi-Instance Idempotency Test

两个 app/service instances共享 PostgreSQL，

并发同 key：

```text
only one application command executes
```

---

# 410. Contract Upgrade Test

模拟：

```text
v1 frontend
new v1 backend with additive optional field
```

仍兼容。

---

# 411. Breaking Change Test

删除/改类型：

```text
CI detects BREAKING
```

---

# 412. Deprecation Test

deprecated endpoint：

```text
headers/docs/metrics
```

正确。

---

# 413. API Performance

要求：

```text
idempotency lookup indexed
cursor query indexed
no N+1 DTO mapping
SSE bounded buffers
OpenAPI generation build-time
```

---

# 414. Idempotency Index

至少：

```text
(scope, actor_id, operation_id, key_hash)
```

unique + indexed。

---

# 415. Cursor Index

对应：

```text
sort/filter fields
```

---

# 416. No Full Count By Default

Cursor page不要每次：

```text
COUNT(*) huge table
```

---

# 417. `totalCount`

只有：

```text
cheap/bounded catalog
```

才提供。

---

# 418. SSE Connection Limit

配置：

```text
per principal / total
```

---

# 419. Slow Client Resource Cap

必须：

```text
bounded
```

---

# 420. API Docs Files

Codex 必须生成：

```text
docs/api/API-CONVENTIONS.md
docs/api/IDEMPOTENCY.md
docs/api/SSE.md
```

---

# 421. Runbooks

Codex 必须生成：

```text
docs/runbooks/API-IDEMPOTENCY-UNKNOWN.md
docs/runbooks/API-CONTRACT-BREAKING-CHANGE.md
docs/runbooks/SSE-RESYNC.md
```

---

# 422. Implementation Tasks

## Task 1 — Common API Contracts

实现：

```text
ApiErrorResponse
FieldError
CursorPageResponse
DecimalString conventions
Instant conventions
request/correlation headers
```

## Task 2 — API Contract Catalog

实现 endpoint/error/SSE metadata catalog。

## Task 3 — DTO Separation

重构/验证所有 controller：

```text
no domain/jOOQ entity exposure
```

## Task 4 — Jackson Strictness

实现：

```text
unknown field policy
enum strictness
numeric coercion rules
```

## Task 5 — Error Handling

统一：

```text
@ControllerAdvice
stable error codes
safe exception mapping
```

## Task 6 — OpenAPI

生成：

```text
/api/v1 OpenAPI
```

含所有 common components。

## Task 7 — Contract Diff CI

保存 baseline并检测 breaking changes。

## Task 8 — Idempotency Domain

实现：

```text
ApiIdempotencyPolicy
ApiIdempotencyRecord
request fingerprint
response snapshot
```

## Task 9 — Idempotency Filter/Interceptor

在 authorized command执行前：

```text
validate/reserve/replay/conflict
```

## Task 10 — Idempotency Reconciler

处理 stale：

```text
IN_PROGRESS
UNKNOWN
```

只查询 domain authority。

## Task 11 — Optimistic Concurrency

实现：

```text
revision
ETag
If-Match
expectedRevision
```

## Task 12 — Pagination

统一 cursor utilities。

## Task 13 — SSE

实现：

```text
event catalog
versioned envelope
resume
bounded replay buffer
slow-client policy
```

## Task 14 — Frontend Client

统一：

```text
unm/src/api
```

和 generated/typed contracts。

## Task 15 — Frontend Idempotency

实现：

```text
one key per logical action
same key on network retry
status-check on unknown
```

## Task 16 — Security

实现：

```text
body limits
content types
authz mapping
CSRF/CORS integration
Secret response scanning
```

## Task 17 — Observability

实现：

```text
API metrics
idempotency metrics
SSE metrics
alerts
```

## Task 18 — Release Integration

12E ReleaseManifest记录：

```text
apiMajorVersion
openApiSpecHash
sseCatalogVersion
```

## Task 19 — Production Acceptance

为 10F提供 contract/idempotency/SSE evidence。

## Task 20 — Persistence

Flyway + jOOQ实现第 276 节。

## Task 21 — Docs / Runbooks

生成第 420～421 节文件。

## Task 22 — Tests

完成全部 test matrix。

---

# 423. Required Production-Sensitive Endpoint Checklist

每个生产敏感 endpoint必须明确：

```text
operationId
permission
Human-only? yes/no
request schema
response schema
Idempotency-Key mode
idempotency scope
expected revision/ETag
audit policy
safe error codes
timeout semantics
async/sync
status query path
retry semantics
runbook ref
```

---

# 424. Endpoints That Must Never Be Generic CRUD

至少：

```text
Live Enable/Disable/Exit-Only
Kill Switch / Re-arm
Promotion Approval
RiskPolicy Activation
Production Acceptance Authorization
Deployment Execute
Rollback Execute
Config Activation
Feature Flag Sensitive Activation
Purge Execute
Hold Release
Incident Resolve
Job Critical Requeue
```

必须是：

```text
typed commands
```

---

# 425. Required Idempotency Examples

## Incident Resolve

```text
POST /api/v1/incidents/{id}/resolve
Idempotency-Key: K1
expectedRevision: 7

first request
→ resolution R1

retry K1 same body
→ same R1

K1 different evidence body
→ 409
```

## Config Activation

```text
POST /api/v1/config-change-sets/{id}/activate
Idempotency-Key: K2

→ activation A1
→ config revision 19

retry K2
→ A1 / revision 19
```

## Manual Reconciliation

```text
POST /api/v1/accounts/{id}/reconciliations
Idempotency-Key: K3

→ reconciliation run R3
→ one durable Job

retry K3
→ same R3
```

## Deployment

```text
POST /api/v1/deployments
Idempotency-Key: K4
planHash: H4

→ DeploymentRun D4

network timeout
retry K4
→ same D4
```

绝不能：

```text
timeout
→ create D5
```

---

# 426. Acceptance Criteria

完成后必须满足：

1. API Contract ≠ Domain Model。
2. DTO ≠ Entity。
3. HTTP Idempotency ≠ Domain Idempotency。
4. HTTP Idempotency ≠ Exchange Idempotency。
5. HTTP Idempotency ≠ Job Idempotency。
6. Request ID ≠ Idempotency Key。
7. Correlation ID ≠ Idempotency Key。
8. ETag ≠ Idempotency Key。
9. API Version ≠ Release Version。
10. API Version ≠ Strategy Version。
11. API Version ≠ DB Schema Version。
12. Deprecation ≠ Immediate Removal。
13. HTTP 202 ≠ Completion。
14. HTTP Timeout ≠ No Side Effect。
15. SSE ≠ Exactly-Once。
16. OpenAPI ≠ Authorization。
17. validation rejection ≠ system failure。
18. public APIs只暴露DTO。
19. public financial decimals不使用float/double。
20. timestamps统一UTC ISO-8601。
21. IDs opaque string。
22. stable error codes完成。
23. frontend不解析message做逻辑。
24. server-side authz完成。
25. mutating endpoints声明idempotency语义。
26. same key + same request返回same logical result。
27. same key + different request拒绝。
28. idempotency跨restart。
29. idempotency不只在browser。
30. API idempotency不替代domain protection。
31. Live API不直接place order。
32.不绕TradingIntent。
33.不绕Eligibility。
34.不绕Risk。
35.不绕LiveControl。
36.不绕SafetyOverlay。
37.不绕ProductionGuard。
38. ambiguous external mutation不generic retry。
39. stale writes显式失败。
40. breaking contract有治理。
41. unknown JSON field policy明确。
42. SSE versioned。
43. SSE resume bounded。
44. Secret不进response。
45. stack不进production response。
46. PostgreSQL是idempotency authority。
47. Redis不是sole authority。
48. API categories完成。
49. `/api/v1` major path完成。
50. additive compatibility policy完成。
51. breaking policy完成。
52. ApiContractCatalog完成。
53. stable operationId完成。
54. DTO naming/conventions完成。
55. JSON camelCase/UTF-8完成。
56. DecimalString完成。
57. invalid Decimal拒绝。
58. rate semantics 0.01=1%。
59. money currency semantics完成。
60. Instant完成。
61. LocalDate仅日历语义。
62. Duration完成。
63. Enum convention完成。
64. unknown enum策略完成。
65. nullability明确。
66.通用PATCH避免。
67. typed command endpoint完成。
68. no state setter完成。
69.三层validation分离。
70. controller无业务规则。
71. ApiErrorResponse完成。
72. stable code完成。
73. FieldError完成。
74. sensitive rejected value不回显。
75. safe details完成。
76. HTTP status mapping完成。
77. business reject非500。
78. security disclosure policy完成。
79. unexpected exception安全。
80. requestId完成。
81. correlationId完成。
82. Idempotency-Key header完成。
83. idempotency modes完成。
84. scope完成。
85. key validation完成。
86. key hash storage完成。
87. request fingerprint完成。
88. canonical typed body完成。
89. Decimal fingerprint语义完成。
90. ApiIdempotencyRecord完成。
91. status完整。
92. command前reserve完成。
93. external transaction边界正确。
94. API idempotency仅保证same domain command。
95. replay same response/result完成。
96. different body冲突完成。
97. in-progress语义完成。
98. unknown语义完成。
99. no blind retry完成。
100. domain rejection replay完成。
101. new intent uses new key。
102. expiry/tombstone完成。
103. response snapshot安全。
104. async 202完成。
105. async duplicate returns same run ref。
106. Job idempotency保持独立。
107. manual reconciliation layered idempotency完成。
108. Live Control endpoint不绕治理。
109.无generic Order placement API。
110. Optimistic concurrency完成。
111. ETag完成。
112. If-Match完成。
113. stale revision正确status/code。
114. no last-write-wins governance resources。
115. no GET mutation。
116. no hard-delete misuse。
117. cursor pagination完成。
118. cursor opaque。
119. filter binding完成。
120. page size bounded。
121. allowlisted sort。
122. typed filters。
123. empty collection []。
124. projections有asOf/revision。
125. composite status不由前端推导business gates。
126. OpenAPI 3.x完成。
127. OpenAPI含Decimal/time/error/idempotency/ETag。
128. OpenAPI diff CI完成。
129. breaking diff fail。
130. generated/typed frontend client完成。
131.单一client layer完成。
132. no scattered fetch/axios。
133. client retry policy完成。
134. mutation auto retry requiressame key。
135. unknown operation status不blind retry。
136. SSE read-only。
137. SSE envelope完成。
138. eventId/version完成。
139. breaking SSE version+1。
140. projection payload bounded。
141. no Secret SSE。
142. no global total-order false promise。
143. at-least-once客户端dedup完成。
144. Last-Event-ID完成。
145. bounded replay window完成。
146. RESYNC_REQUIRED完成。
147. subject revision防旧事件覆盖。
148. SSE auth完成。
149. slow client buffer bounded。
150. heartbeat完成。
151. SSE不定义Market freshness。
152. authentication/authorization完成。
153. CSRF/CORS integration完成。
154. body/depth/collection/string limits完成。
155. URI SSRF validation复用。
156. rate limit不替代auth。
157. internal recovery不受HTTP limiter。
158. audit完成。
159. audit不存full sensitive body。
160. structured API access log完成。
161. route template metrics完成。
162. metrics完成。
163. no ID tags。
164. error grouping完成。
165. dashboard integration完成。
166. alerts完成。
167. frontend/backend API major compatibility完成。
168. runtime version endpoint含api metadata。
169. incompatible frontend blocking screen。
170. deprecation model完成。
171. no silent removal。
172. OpenAPI spec hash进ReleaseManifest。
173. 10F integration完成。
174. deployment post-check完成。
175. idempotency unique index完成。
176. concurrent duplicate只执行一次command。
177. crash-before-command recovery完成。
178. domain-commit-before-idempotency-complete recovery完成。
179. IdempotencyReconciler完成。
180. external UNKNOWN不直接重试。
181. no HTTP-layer Binance query。
182. recovery reason codes完成。
183. generic ApiOperation只在需要时用。
184. domain run优先作为authority。
185. command result snapshot完成。
186. Idempotent-Replay header可用。
187. config/release diagnostic headers安全。
188. retryable语义不误导external retry。
189. stable error catalog完成。
190. domain reason code复用。
191. field-level复杂ACL避免。
192. API docs完成。
193. runbooks完成。
194. persistence完成。
195. SSE buffer短期retention完成。
196. idempotency privacy最小化完成。
197. contract tests完成。
198. golden snapshots完成。
199. no blind golden update。
200. frontend strict typecheck完成。
201. DecimalString TS type完成。
202. financial amount非number。
203. UI same-key retry完成。
204. double-click仅UX不作为安全。
205. browser reload可恢复pending operation。
206. explicit new action生成new key。
207. unknown prior action先status check。
208. timeout UI truthful。
209. request abort不等于command cancel。
210. proxy retry风险被idempotency覆盖。
211. shared DB support multi-instance。
212. no sticky session assumption。
213. caching policy完成。
214. financial/live state no-store。
215. content-type严格。
216. unsupported media 415。
217. method not allowed 405。
218. Swagger生产限制完成。
219. Actuator path分离。
220. API idempotency admin无force-complete/delete unknown。
221. audit events完成。
222. SSE event catalog完成。
223. unknown event安全。
224. payload size bounded。
225. security headers集成。
226. sensitive query避免。
227. query log redaction完成。
228. idempotency key仅hash log。
229. correlation传播完成。
230. HTTP key不直接透传job/exchange key。
231. layered idempotency文档完成。
232. rate/backpressure acceptance语义完成。
233. bulk mutation限制完成。
234. no sell-all/cancel-all generic API。
235. long process转202完成。
236. Deployment/Purge/Config/Incident/Promotion/Live敏感endpoint checklist完成。
237. no `force=true` generic override。
238. no generic admin force endpoint。
239. controller结构完成。
240. controller无repository/gateway。
241. mapper无business logic。
242. request unknown field strict。
243. response additive compatibility完成。
244. numeric/boolean/date coercion严格。
245. OpenAPI common components完成。
246. no Map<String,Object> public DTO abuse。
247. API CI完成。
248. fixtures secret scan完成。
249. auth/security tests完成。
250. idempotency tests完成。
251. external mutation idempotency simulation通过。
252. ETag/concurrency tests通过。
253. pagination tests通过。
254. SSE tests通过。
255. frontend tests通过。
256. architecture tests通过。
257. PostgreSQL Testcontainers通过。
258. multi-instance idempotency test通过。
259. contract upgrade test通过。
260. breaking change detection test通过。
261. deprecation test通过。
262. performance/index tests通过。
263. `mvn test`通过。
264. `mvn verify`通过。

---

# 427. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

REST Contract:
- base path:
- versioning:
- DTO separation:
- JSON conventions:
- Decimal:
- time:
- enums:
- nullability:

Errors:
- envelope:
- catalog:
- HTTP mapping:
- domain reason mapping:
- frontend mapping:

Idempotency:
- header:
- policy:
- scopes:
- request fingerprint:
- persistence:
- replay:
- conflict:
- in-progress:
- unknown:
- expiry:
- reconciler:

Layered Idempotency:
- HTTP:
- application:
- job:
- exchange:
- fill:

Concurrency:
- revision:
- ETag:
- If-Match:
- conflict semantics:

Pagination:
- cursor:
- sorting:
- filtering:
- limits:

OpenAPI:
- generation:
- components:
- baseline:
- breaking diff:
- release manifest hash:

SSE:
- envelope:
- event catalog:
- versions:
- resume:
- replay window:
- slow-client handling:
- auth:
- resync:

Security:
- RBAC:
- CSRF/CORS:
- payload limits:
- Secret scanning:
- logging:

Frontend:
- API client:
- generated types:
- DecimalString:
- idempotency helper:
- unknown-status UX:
- SSE resync:
- version compatibility:

Persistence:
- ...

Observability:
- metrics:
- alerts:
- audit:

Docs:
- API-CONVENTIONS.md
- IDEMPOTENCY.md
- SSE.md

Runbooks:
- API-IDEMPOTENCY-UNKNOWN.md
- API-CONTRACT-BREAKING-CHANGE.md
- SSE-RESYNC.md

Tests:
- ...

Verification:
- mvn test
- mvn verify
- frontend typecheck
- OpenAPI diff

Changed files:
- ...

Deferred:
- public third-party developer API
- GraphQL
- gRPC public API
- API gateway product
- exactly-once SSE
- consumer-specific schemas
- percentage traffic routing
- arbitrary field projection/query DSL

TODO:
- ...

Blockers:
- ...
```

---

# 428. Final Constraint

QSP API 必须始终遵循：

```text
Versioned Endpoint Contract
→ typed Request DTO
→ transport validation
→ authentication
→ authorization
→ Idempotency reservation when required
→ optimistic concurrency check when required
→ application command/query
→ domain authority
→ typed Response DTO
→ stable Error Envelope
→ audit / correlation
```

异步命令：

```text
HTTP 202
→ stable Run/Operation reference
→ durable Job/domain run
→ status query
```

SSE：

```text
Projection Event
→ versioned SSE Envelope
→ bounded delivery/resume
→ client revision check
→ REST resync when needed
```

幂等必须分层：

```text
HTTP Request
→ ApiIdempotencyRecord

Application Command
→ domain command identity

Background Job
→ Job idempotency

Exchange Order
→ stable clientOrderId

Fill
→ Exchange Fill/Trade identity
```

绝不：

```text
HTTP Idempotency-Key
→ use directly as clientOrderId
```

绝不：

```text
HTTP timeout
→ create new order
```

绝不：

```text
same Idempotency-Key + different payload
→ execute second command
```

绝不：

```text
Controller
→ BinanceExecutionGateway
```

绝不：

```text
POST /orders
→ direct manual market buy
```

绝不：

```text
PATCH status=CHAMPION
```

绝不：

```text
PUT riskLimit
→ bypass RiskPolicy lifecycle
```

绝不：

```text
GET /enable-live
```

绝不：

```text
request abort
→ assume business command cancelled
```

绝不：

```text
SSE disconnect
→ infer business event did not happen
```

绝不：

```text
unknown SSE history
→ manually reconstruct trading facts in frontend
```

绝不：

```text
JSON number
→ financial BigDecimal
```

绝不：

```text
frontend hidden button
→ authorization
```

绝不：

```text
500
→ every business rejection
```

绝不：

```text
API version
→ tied to every release version
```

必须始终成立：

```text
API Contract
= stable transport agreement

DTO
= transport representation only

ApiErrorCode
= stable machine-readable failure semantics

ApiIdempotencyRecord
= duplicate HTTP command protection

RequestFingerprint
= proof that same key means same logical request

ETag / Revision
= stale-write protection

OpenAPI
= versioned machine-readable REST contract

SSE Event Catalog
= versioned projection-stream contract

Last-Event-ID
= bounded UI resume cursor

Domain Application Service
= business-use-case authority

Trading / Risk / Live / Strategy domains
= economic/business authority

PostgreSQL
= API idempotency persistence authority
```

只有当 QSP 能明确回答：

```text
这个 Endpoint 属于哪个 API major version？
它的 operationId 是什么？
Request/Response DTO schema是什么？
金融 Decimal 为什么不是 JSON number？
这个错误应该按哪个 errorCode处理？
这是 400、409、412、422还是500？
这个 command 是否必须带 Idempotency-Key？
同一个 key重复三次会发生什么？
同一个 key换 payload为什么必须拒绝？
服务在 domain commit后、HTTP响应前崩溃怎么办？
为什么 Idempotency-Reconciler不能直接查询 Binance 下单？
这个资源的 revision是多少？
stale If-Match为什么会失败？
这个 cursor能否配另一个 filter继续用？
SSE断线后能从哪个 eventId恢复？
resume窗口过期后为什么必须 REST resync？
Frontend和Backend API major不兼容时为什么必须阻断？
为什么重复 HTTP 调用、重复 Job、重复 Exchange Order分别需要不同的幂等层？
```

QSP 才具备真实生产量化平台所需要的稳定 API 契约、可演进版本控制、并发安全和端到端幂等治理能力。
