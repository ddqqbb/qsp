# QSP-15D M1 Architecture / Persistence 与 Core Infrastructure Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M1 — Architecture & Persistence Foundation`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Primary Goal**: 在 M0 可重复构建基线之上，建立全部业务模块必须共同遵循的 Spring Modulith 边界、时间、Decimal、Persistence、API Request Context 与 HTTP Idempotency 基础设施  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md`
> **Entry Condition**: M0 已 `ACCEPTED`，或当前实现环境明确具备与 M0 等价的已验证基线  
> **Important**: 本规格只实施 M1。不得提前实现 Market、Strategy、Portfolio、Trading、Backtest、AI 或 Live Execution 业务语义。

---

# 1. Objective

M1 的任务是把“可以构建的空项目”变成“后续领域代码只能按正确方式生长的项目”。

如果不先建立 M1，后续 Codex 很容易分别实现：

```text
Market 使用 Instant.now()
Trading 使用 System.currentTimeMillis()
Backtest 自己写 Replay 时间
Portfolio 使用 double
API 使用 number 传 Decimal
某模块直接访问另一个模块 Repository
Controller 直接写 SQL
Redis 被拿来做 authoritative state
每个 POST 自己实现一套 Idempotency
每个 API 自己定义错误 JSON
Flyway 和 jOOQ 不同步
```

这些问题一旦在 M2–M11 扩散，再治理成本很高。

因此 M1 固定以下共享底座：

```text
Spring Modulith Module Boundary
→ Common Technical Contracts
→ QspClock
→ BigDecimal / Decimal JSON Policy
→ Flyway / jOOQ Persistence Conventions
→ Transaction Boundary Rules
→ API Error / Request / Correlation Context
→ Cursor / Revision Primitives
→ PostgreSQL HTTP Idempotency Infrastructure
```

M1 完成后，后续领域模块必须：

```text
reuse these foundations
```

而不是重新定义。

---

# 2. Fundamental Separation

必须永久成立：

```text
Module
≠ Maven Submodule

api/
≠ application/
≠ domain/
≠ internal/

Public Module API
≠ Internal Implementation

Domain
≠ Spring Framework

Domain Event
≠ Integration Event Automatically

Repository Interface
≠ jOOQ Implementation

Persistence Record
≠ Domain Entity

Flyway Migration
≠ jOOQ Generated Code

Database Constraint
≠ Domain Rule By Itself

Transaction
≠ Network Request Boundary

QspClock
≠ System Clock Direct Access

Instant
≠ LocalDateTime For Canonical Event Time

Wall Clock
≠ Duration Measurement

BigDecimal
≠ double
≠ float

NUMERIC
≠ floating-point SQL type

Decimal JSON String
≠ JSON number

API DTO
≠ Domain Object

ErrorCode
≠ Human Message

requestId
≠ correlationId

HTTP Idempotency
≠ Domain Idempotency
≠ Exchange Idempotency
≠ Fill Idempotency
≠ Job Idempotency

Idempotency-Key
≠ Request ID

HTTP Timeout
≠ Server Did Nothing

Redis Cache
≠ Source Of Truth

PostgreSQL Persistence
≠ Cross-Module Repository Access

Cursor
≠ Offset Page Number

Optimistic Revision
≠ Database Sequence Number Automatically

M1 ACCEPTED
≠ Business Capability Implemented
```

---

# 3. M1 Scope

M1 只实现：

```text
Backend package/module skeleton
Spring Modulith module declarations
Module boundary verification
Public API vs internal boundary rules
Common domain-neutral technical primitives
QspClock
ProductionClock
TestClock / FixedQspClock
UTC / Instant conventions
Duration/monotonic timing helper boundary
BigDecimal / NUMERIC conventions
Decimal JSON string serialization/deserialization
Flyway conventions
jOOQ configuration and generation baseline
Repository implementation conventions
Transaction conventions
Request ID / Correlation ID
Canonical API error envelope
Validation error envelope
Cursor primitives
Optimistic revision primitive
HTTP Idempotency interfaces
PostgreSQL HTTP Idempotency persistence
Idempotency request fingerprint
Idempotency concurrency semantics
M1 architecture and integration tests
```

---

# 4. M1 Non-Goals

M1 明确不实现：

```text
Kline
Market gateway
Market readiness
Indicators
Signals
StrategyVersion
Portfolio
Capital reservation
Position
Order
Fill
PnL
Paper execution
Backtest
Experiment
Shadow
Promotion
OIDC / RBAC
Secret provider
Durable job engine
System configuration
Feature flags
LiveTradingControl
Kill Switch
AI
Frontend domain pages
```

M1 也不建立：

```text
generic workflow engine
generic rules engine
generic aggregate framework
generic repository framework
generic event bus abstraction
generic distributed lock framework
```

---

# 5. M1 Work Units

正式拆成：

```text
M1-W01 Module Skeleton
M1-W02 Spring Modulith Boundary Tests
M1-W03 QspClock & Time Foundation
M1-W04 Decimal / JSON Financial Representation Policy
M1-W05 Flyway / jOOQ / Persistence Foundation
M1-W06 API Error / Request Context / Cursor Foundation
M1-W07 PostgreSQL HTTP Idempotency Infrastructure
M1-EXIT-B01 Milestone Exit Review
```

---

# 6. M1 Recommended Batch Order

默认：

```text
M1-W01-B01
→ M1-W02-B01
→ M1-W03-B01
→ M1-W04-B01
→ M1-W05-B01
→ M1-W06-B01
→ M1-W07-B01
→ M1-EXIT-B01
```

允许有限并行：

```text
M1-W03-B01 QspClock
||
M1-W04-B01 Decimal Policy
```

前提：

```text
M1-W01/W02 module structure already stable
```

---

# 7. Package / Module Inventory

M1 必须建立以下业务模块 package roots：

```text
com.qsp.market
com.qsp.account
com.qsp.portfolio
com.qsp.strategy
com.qsp.trading
com.qsp.research
com.qsp.backtest
com.qsp.experiment
com.qsp.shadow
com.qsp.ai
com.qsp.evolution
```

技术模块：

```text
com.qsp.infrastructure
com.qsp.common
```

---

# 8. Standard Module Shape

业务模块最终统一：

```text
module/
├── api/
├── application/
├── domain/
└── internal/
```

M1 只建立：

```text
package structure
module metadata
boundary tests
```

不创建虚假业务 classes。

---

# 9. `api/`

只允许：

```text
cross-module public contracts
public DTO/value contracts where explicitly required
public application-facing interfaces
module events intended for other modules
```

---

# 10. `application/`

只允许：

```text
use cases
transaction orchestration
application services
authorization/capability invocation hooks later
```

---

# 11. `domain/`

只允许：

```text
entities
aggregates
value objects
domain services
domain rules
domain events
```

并尽量：

```text
framework independent
```

---

# 12. `internal/`

只允许：

```text
repository implementations
adapters
mappers
framework integration
jOOQ access
provider-specific implementation
```

其他模块不得访问。

---

# 13. Technical Modules

`common` 只放：

```text
truly cross-cutting
domain-neutral
small primitives
```

例如：

```text
QspClock interface
technical IDs if genuinely shared
API-neutral decimal helpers if required
```

不得成为：

```text
misc dumping ground
```

---

# 14. `infrastructure`

用于：

```text
framework integration
database/shared technical adapters
web filters
serialization config
build/runtime adapters
```

但业务 module persistence implementation优先留在各模块 `internal`，不是全部塞进 `infrastructure`。

---

# 15. Dependency Direction

正式目标：

```text
market
  ↓ event/API
strategy
  ↓
trading
  ↓
portfolio
```

以及研究模块按既定架构依赖。

M1 只建立边界，不提前编码此业务链。

---

# 16. Cross-Module Rule

其他模块：

```text
may depend on target module api/
```

不得：

```text
import target.internal.*
```

---

# 17. No Cross-Module Repository

永远禁止：

```text
strategy → market.internal.KlineRepository
trading → portfolio.internal.PortfolioRepository
```

---

# 18. No Controller → Internal Repository

后续 Web adapter必须走：

```text
application use case
```

---

# 19. No Domain → Framework

Domain package不得依赖：

```text
Controller
WebClient
JdbcTemplate
Jooq DSLContext
RedisTemplate
HttpServletRequest
```

Spring annotation是否完全禁止按 QSP-01正式规则；默认优先无框架污染。

---

# 20. M1-W01-B01 — Module Skeleton

## Batch ID

```text
M1-W01-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立 Spring Modulith 能识别的 QSP 模块 package skeleton，并确保没有空壳业务实现。

---

# 21. W01 Relevant Specs

```text
QSP-01
QSP-15A
QSP-15B
QSP-15D
```

---

# 22. W01 Scope

建立 package roots：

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
common
infrastructure
```

业务模块下建立：

```text
api
application
domain
internal
```

---

# 23. Module Metadata

优先使用 Spring Modulith 推荐方式声明模块边界。

可选择：

```text
package-info.java
@ApplicationModule
@NamedInterface
```

等当前 Spring Modulith 2.1.1正式支持方式。

不得自造 annotation framework。

---

# 24. Named Interface

如果 Spring Modulith需要显式导出：

```text
api
```

应作为公开 named interface。

---

# 25. Internal Packages

必须保持：

```text
non-exported
```

---

# 26. No Fake Service

不要为了让 package存在创建：

```text
EmptyMarketService
PlaceholderTradingService
```

如果 Git不跟踪空目录，可使用：

```text
package-info.java
```

作为结构与文档。

---

# 27. W01 Tests

至少验证：

```text
all expected modules discovered
technical modules classified
business modules have expected package shape
no com.ai.qsp
```

---

# 28. W01 Stop Conditions

停止如果：

```text
QSP-01 existing formal module declaration differs
Spring Modulith 2.1.1 API differs materially from expected
M0 backend root package is not com.qsp
```

---

# 29. W01 Completion

必须：

```text
all module roots exist
Spring Modulith discovers intended modules
no business behavior added
```

---

# 30. M1-W02-B01 — Spring Modulith Boundary Tests

## Batch ID

```text
M1-W02-B01
```

## Risk

```text
R2 HIGH
```

## Goal

把模块边界变成可自动失败的 architecture gate。

---

# 31. W02 Relevant Specs

```text
QSP-01
QSP-12K
QSP-15A
QSP-15B
QSP-15D
```

---

# 32. Required Architecture Verification

至少使用：

```text
ApplicationModules.of(QspApplication.class).verify()
```

或 Spring Modulith 2.1.1 等价 API。

---

# 33. Verification Must Detect

至少：

```text
cycles
illegal internal package dependency
invalid named-interface dependency
```

---

# 34. Additional Architecture Checks

建议使用：

```text
ArchUnit
```

如果 Spring Modulith 自身不能覆盖以下规则：

```text
domain must not depend on web layer
other modules must not depend on internal
controller must not depend directly on repository impl
```

如果 M0尚未引入 ArchUnit，可以添加小型测试依赖。

---

# 35. No New Architecture Framework

不要引入重量级工具。

---

# 36. Negative Architecture Fixture

至少用 test fixture / sample violation证明：

```text
boundary test actually fails
```

但不得把非法 production class提交在 main source。

---

# 37. Module Dependency Documentation

生成/维护：

```text
docs/backend/MODULE-BOUNDARIES.md
```

至少说明：

```text
module list
api/application/domain/internal
cross-module dependency rules
```

---

# 38. Optional Modulith Documentation

如果 Spring Modulith支持稳定：

可生成：

```text
module canvas / diagram
```

作为 build artifact或 docs。

不是 M1硬要求。

---

# 39. W02 Verification

至少：

```text
./mvnw test
```

并确认 architecture test运行。

---

# 40. W02 Completion

必须：

```text
module verification automated
illegal internal access testable
cycles blocked
```

---

# 41. M1-W03-B01 — QspClock & Time Foundation

## Batch ID

```text
M1-W03-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立全项目唯一可注入的业务时间入口。

---

# 42. W03 Relevant Specs

```text
QSP-12M
QSP-01
QSP-12K
QSP-15A
QSP-15B
QSP-15D
```

---

# 43. QspClock Interface

建议：

```java
public interface QspClock {
    Instant now();
}
```

允许增加：

```text
ClockSourceId
```

等必要 metadata，但 M1保持最小。

---

# 44. Production Implementation

例如：

```text
SystemQspClock
```

内部可使用：

```java
Clock.systemUTC()
```

---

# 45. Business Code Rule

后续业务逻辑：

不得直接：

```java
Instant.now()
System.currentTimeMillis()
LocalDateTime.now()
ZonedDateTime.now()
```

---

# 46. Test Clock

至少提供：

```text
FixedQspClock
MutableTestQspClock
```

二选一或同时。

必须支持 deterministic tests。

---

# 47. UTC

正式：

```text
Instant = canonical business timestamp
UTC = canonical zone
```

---

# 48. LocalDateTime

仅允许：

```text
local/calendar semantics
```

明确有业务需要时。

不能用于 canonical event/audit/exchange时间。

---

# 49. Duration

业务 elapsed duration 如需要：

```text
must not derive from local timezone
```

M1可建立：

```text
Duration measurement helper
```

但不必实现 ClockHealth。

---

# 50. Monotonic Time

对于：

```text
latency / elapsed timeout measurement
```

未来应使用 monotonic source。

M1至少文档明确：

```text
QspClock Instant is not guaranteed monotonic
```

---

# 51. Database Timestamp

映射：

```text
TIMESTAMPTZ
```

为默认 canonical temporal SQL type。

---

# 52. JSON Timestamp

API采用：

```text
ISO-8601 UTC / offset-aware Instant
```

例如：

```text
2026-09-30T12:34:56.789Z
```

---

# 53. No Epoch Millis Default API

除非特定协议要求。

---

# 54. QspClock Spring Bean

Production配置：

```text
one authoritative QspClock bean
```

Test可 override。

---

# 55. No Static Time Utility

禁止：

```text
TimeUtils.now()
```

内部偷偷调 system time。

---

# 56. Time Architecture Test

可加入静态规则，扫描核心业务 package禁止：

```text
Instant.now
LocalDateTime.now
System.currentTimeMillis
```

如果工具可可靠实现。

---

# 57. W03 Tests

至少：

```text
fixed now
advance test clock
UTC behavior
serialization
no system timezone dependence
```

---

# 58. JVM Timezone Test

至少一个测试在不同默认 timezone下仍得到相同 canonical Instant行为。

---

# 59. W03 Non-Goals

不实现：

```text
NTP
exchange clock offset
ClockHealth
ClockSafety
```

这些在 M10/M13。

---

# 60. W03 Completion

必须：

```text
QspClock available
production UTC implementation
deterministic test implementation
time conventions documented
```

---

# 61. M1-W04-B01 — Decimal / JSON Financial Representation Policy

## Batch ID

```text
M1-W04-B01
```

## Risk

```text
R3 CRITICAL
```

## Goal

在任何 Portfolio/Trading 金融代码出现之前，固定精确 Decimal 的 Java / SQL / JSON 表示边界。

---

# 62. W04 Relevant Specs

```text
QSP-00
QSP-05A
QSP-05D
QSP-05F
QSP-12I
QSP-12K
QSP-15A
QSP-15B
QSP-15D
```

W04 不实现这些业务规格中的业务对象，只建立 representation rule。

---

# 63. Java Financial Type

正式：

```text
BigDecimal
```

禁止：

```text
double
float
```

承担 financial authority。

---

# 64. SQL Financial Type

正式：

```text
NUMERIC
```

禁止：

```text
REAL
FLOAT
DOUBLE PRECISION
```

承担金融值。

---

# 65. JSON Financial Representation

跨 API 的 Decimal 默认：

```json
"123.456789"
```

即：

```text
JSON string
```

不是：

```json
123.456789
```

---

# 66. Why String

避免：

```text
JavaScript IEEE-754 precision loss
```

---

# 67. Decimal Serialization

建立统一 Jackson module / serializer：

```text
BigDecimal → plain decimal string
```

---

# 68. Scientific Notation

金融 API 默认禁止输出：

```text
1E-8
```

优先：

```text
0.00000001
```

---

# 69. Decimal Deserialization

必须：

```text
string → BigDecimal exact
```

---

# 70. Invalid Decimal

例如：

```text
NaN
Infinity
1,234.5
abc
```

必须拒绝。

---

# 71. Decimal Scale

M1 不建立全局“统一小数位”。

不同业务未来由：

```text
asset/exchange/domain rule
```

决定。

---

# 72. No Premature Rounding

M1不得全局：

```text
setScale(8)
```

---

# 73. Equality Policy

BigDecimal业务 equality不应无脑依赖：

```text
equals()
```

如果 scale无业务意义。

应通过：

```text
compareTo
```

或封装的 exact policy。

M1只文档/工具层约束。

---

# 74. JSON DTO Rule

任何未来包含金融 Decimal 的 API DTO：

必须使用统一 serializer。

不能每个 field：

```text
@JsonSerialize(...)
```

重复实现，除非特殊格式。

---

# 75. Non-Financial Decimal

统一 serializer是否影响所有 BigDecimal要谨慎。

推荐仅对：

```text
API contract BigDecimal
```

全局 string化，因为 QSP API 规范要求 decimals strings。

---

# 76. OpenAPI

如果当前已生成 OpenAPI：

BigDecimal schema应呈现：

```text
type: string
format/pattern: decimal
```

M1可建立 converter。

---

# 77. Decimal Pattern

可以使用合理 pattern，例如：

```text
^-?(0|[1-9]\d*)(\.\d+)?$
```

不得接受 locale commas。

---

# 78. Zero

规范化输出：

```text
0
```

或保留业务 scale？

M1推荐：

```text
toPlainString()
```

保留 BigDecimal实例 scale表达。

具体业务 formatter属于 frontend，不在 backend改变值。

---

# 79. Negative Zero

Java BigDecimal本身应通过输入规范处理。

如果存在：

```text
-0.00
```

API可保留精确输入或规范成0，必须选一种并测试。

推荐：

```text
numerically zero → "0"
```

仅用于 API canonicalization，前提不损害 scale语义。

如果未来 scale有业务意义，则应在对应 DTO明确定义。

---

# 80. W04 Utility Scope

可建立：

```text
DecimalStrings
```

只用于：

```text
parse
canonical string
```

不得包含：

```text
PnL formulas
fee formulas
price rounding
```

---

# 81. W04 Tests

至少：

```text
large decimal
tiny decimal
negative decimal
zero
high precision
no scientific notation
round trip
invalid string
JSON exact string output
JS-unsafe integer/decimal range
```

---

# 82. Example Precision Test

例如：

```text
12345678901234567890.123456789012345678
```

round-trip必须完全相同。

---

# 83. W04 Architecture Rule

可以添加测试：

```text
financial packages in future may not use double/float fields
```

M1尚无 financial package实现时可先准备规则。

---

# 84. W04 Completion

必须：

```text
BigDecimal policy documented
JSON decimal string infrastructure active
precision tests pass
no global rounding policy invented
```

---

# 85. M1-W05-B01 — Flyway / jOOQ / Persistence Foundation

## Batch ID

```text
M1-W05-B01
```

## Risk

```text
R3 CRITICAL
```

## Goal

建立后续所有 PostgreSQL 持久化必须遵循的 Migration / jOOQ / Repository / Transaction 基线。

---

# 86. W05 Relevant Specs

```text
QSP-01
QSP-12I
QSP-12J
QSP-12K
QSP-12M
QSP-12N
QSP-15A
QSP-15B
QSP-15D
```

---

# 87. Flyway Migration Location

固定：

```text
unx/src/main/resources/db/migration/
```

---

# 88. Migration Naming

正式：

```text
V###__description.sql
```

例如：

```text
V001__create_http_idempotency_record.sql
```

实际序号以 repository现有 history为准。

---

# 89. Applied Migration Immutability

已共享/应用 migration：

```text
immutable
```

修复：

```text
new forward migration
```

---

# 90. No Schema Reset

禁止：

```text
drop schema
recreate all
```

作为常规升级路径。

---

# 91. PostgreSQL Extensions

M1不默认启用扩展。

如果 UUID/hash能力需要数据库扩展：

必须有正式理由。

优先应用层生成 UUID/hash。

---

# 92. SQL Naming

统一：

```text
snake_case
```

---

# 93. Table Primary Key

默认：

```text
UUID
```

由应用层生成。

不强制所有领域表都一样，但 M1 technical tables采用。

---

# 94. Temporal Columns

默认：

```text
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ
```

按语义。

---

# 95. Revision

需要 optimistic concurrency 的表：

建议：

```text
revision BIGINT NOT NULL
```

但不要给所有表无脑加。

---

# 96. Audit Actor

M1尚未实现 12A。

不得伪造：

```text
actor_id
```

为正式安全 authority。

技术表如需 request metadata可先存：

```text
request_id
correlation_id
```

Actor integration留 M10/M13。

---

# 97. jOOQ Configuration

必须：

```text
connect to migrated PostgreSQL schema
generate Java records/tables
```

---

# 98. jOOQ Generated Package

建议：

```text
com.qsp.infrastructure.jooq.generated
```

或 QSP-01正式指定路径。

不得放：

```text
domain
```

---

# 99. Generated Code

不得手改。

---

# 100. Generation Command

必须有稳定命令，例如：

```text
./mvnw generate-sources
```

---

# 101. Build Integration

需要决定：

```text
CI whether regenerates
or verifies generated code
```

并文档固定。

---

# 102. Preferred V1 Strategy

推荐：

```text
generate during Maven build/test from Testcontainers/migrated schema
```

如果工具复杂/不稳定，可：

```text
commit generated sources
+ verify generation consistency
```

必须只选一种正式策略并记录。

---

# 103. No Hidden Developer DB For jOOQ

生成不得依赖：

```text
localhost manually maintained schema
```

---

# 104. Repository Interface

领域 Repository interface：

未来放在模块：

```text
domain
or application contract
```

按 QSP-01。

Implementation：

```text
module.internal
```

---

# 105. jOOQ Access Boundary

只有：

```text
internal persistence adapters
infrastructure technical persistence
```

可以直接使用 `DSLContext`。

---

# 106. No jOOQ In Controller

---

# 107. No jOOQ In Domain

---

# 108. Persistence Mapping

必须明确：

```text
jOOQ record
→ mapper
→ domain/value
```

不得把 generated record作为 domain entity。

---

# 109. Transaction Boundary

事务由：

```text
application layer
```

控制。

---

# 110. Domain Method

不自己开启事务。

---

# 111. Repository Method

不随意用：

```text
REQUIRES_NEW
```

绕开 use case。

---

# 112. No Network In Transaction

M1 必须建立测试/规范：

```text
DB transaction must not span external network calls
```

静态自动检测困难时，至少列为 architecture review invariant。

---

# 113. TransactionTemplate

如果需要编程式事务：

仅在 application/infrastructure orchestration中使用。

---

# 114. Isolation

默认 PostgreSQL：

```text
READ COMMITTED
```

除非具体 use case需要更强。

不能全局升级 isolation解决所有问题。

---

# 115. Locking

使用：

```text
SELECT ... FOR UPDATE
unique constraints
compare-and-set revision
```

由具体领域后续决定。

M1只提供 conventions。

---

# 116. SQL Constraints

数据库约束应承担：

```text
uniqueness
not-null
basic relational integrity
```

但不替代 domain semantics。

---

# 117. Index Naming

统一，例如：

```text
idx_<table>_<columns>
uq_<table>_<columns>
fk_<table>_<target>
```

按现有规范一致。

---

# 118. JSONB

M1不把：

```text
JSONB
```

作为默认 domain schema逃生口。

Typed columns优先。

---

# 119. Arbitrary Payload

技术表如 HTTP idempotency存响应 payload可使用：

```text
JSONB or TEXT
```

但必须限于该技术语义，不成为 generic data dump。

---

# 120. Persistence Integration Test

至少：

```text
empty PostgreSQL container
→ Flyway migrate
→ jOOQ access
→ transaction rollback/commit smoke
```

---

# 121. Flyway Validate

必须：

```text
./mvnw flyway:validate
```

或 build内部等价验证。

---

# 122. Migration Test

至少验证：

```text
fresh migration
migration ordering
checksum validity
```

---

# 123. W05 Non-Goals

不创建：

```text
Kline
Order
Fill
Position
Portfolio
Strategy
```

业务表。

唯一允许的 durable表可以是：

```text
M1 technical infrastructure table
```

例如 W07 idempotency。

---

# 124. W05 Completion

必须：

```text
Flyway conventions active
jOOQ generation deterministic
PostgreSQL Testcontainers migration works
repository boundary documented
transaction conventions documented
```

---

# 125. M1-W06-B01 — API Error / Request Context / Cursor Foundation

## Batch ID

```text
M1-W06-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立所有 `/api/v1` Endpoint 以后共同使用的 request identity、correlation、error、validation、cursor 与 revision 基础语义。

---

# 126. W06 Relevant Specs

```text
QSP-12I
QSP-12A relevant actor separation concepts
QSP-12K
QSP-15A
QSP-15B
QSP-15D
```

M1 不实现正式 Actor/RBAC，只避免将 request identity误当 Actor。

---

# 127. API Prefix

正式：

```text
/api/v1
```

---

# 128. DTO Only

API以后：

```text
must not expose domain entity directly
```

M1建立示例/architecture test。

---

# 129. Request ID

每 HTTP request：

必须有：

```text
requestId
```

如果客户端提供合法允许的 request ID是否复用，需要固定策略。

推荐：

```text
server-generated authoritative requestId
```

客户端ID可作为另一个 metadata。

---

# 130. Correlation ID

`correlationId` 用于：

```text
group related operations/events/logs
```

---

# 131. Request ID vs Correlation ID

必须保持：

```text
requestId = one HTTP request identity
correlationId = broader causal/trace grouping
```

---

# 132. Request Headers

建议：

```text
X-Request-Id
X-Correlation-Id
```

名称可按正式 API规范。

---

# 133. Response Headers

至少返回：

```text
X-Request-Id
X-Correlation-Id
```

---

# 134. Invalid Incoming ID

如果客户端提供 malformed/oversized：

```text
ignore and regenerate
or reject
```

必须选一种稳定策略。

推荐：

```text
regenerate
```

避免可用性问题。

---

# 135. ID Format

推荐：

```text
UUID
```

或安全随机 compact ID。

不得：

```text
Math.random
timestamp only
```

---

# 136. Logging Context

Request / Correlation ID注入日志 MDC。

---

# 137. No Sensitive Header Logging

不得把：

```text
Authorization
Cookie
Secret
```

写日志。

---

# 138. API Error Envelope

至少：

```json
{
  "errorCode": "VALIDATION_FAILED",
  "message": "Request validation failed",
  "requestId": "...",
  "correlationId": "...",
  "timestamp": "...",
  "details": []
}
```

---

# 139. Error Code

必须：

```text
stable machine-readable
```

---

# 140. Human Message

允许变化/本地化。

机器逻辑不得解析 message。

---

# 141. Stack Trace

不进入 API response。

---

# 142. Internal Exception

映射：

```text
INTERNAL_ERROR
```

并保留 requestId供排查。

---

# 143. Validation Error

至少 details：

```text
field
code
message
rejectedValue? only if safe
```

---

# 144. Rejected Value

默认不要回显：

```text
secret / credential
```

---

# 145. Not Found

统一：

```text
RESOURCE_NOT_FOUND
```

或规范化 family。

---

# 146. Conflict

为后续 optimistic concurrency预留：

```text
CONFLICT
REVISION_CONFLICT
```

---

# 147. Forbidden / Unauthorized

后续 12A接入：

```text
401
403
```

M1只建立 envelope，不实现 auth。

---

# 148. Cursor Primitive

正式大集合使用：

```text
opaque cursor
```

---

# 149. Cursor Must Be Opaque

客户端不得依赖：

```text
DB primary key layout
SQL offset
```

---

# 150. Cursor Encoding

可：

```text
Base64URL encoded typed cursor payload
```

并签名/校验是否需要视安全需求。

M1推荐：

```text
versioned encoded cursor with integrity check
```

但不要过度实现 cryptographic token平台。

---

# 151. Cursor Content

例如：

```text
version
sort key
tie-breaker ID
direction
```

---

# 152. Cursor Validation

Invalid cursor：

```text
400 INVALID_CURSOR
```

---

# 153. Page Size

建立 bounded：

```text
default
max
```

数值可由 API policy配置。

M1不要随意给很大值。

例如：

```text
default 50
max 200
```

可作为初始工程默认，后续按 workload调整。

---

# 154. No Offset Default

不要建立：

```text
page=1234
```

为核心 API默认模式。

---

# 155. Revision Primitive

建立：

```text
long revision >= 0
```

用于后续 expectedRevision。

---

# 156. Expected Revision Header/Field

M1只定义 contract primitive。

实际 mutation API以后可以用：

```text
expectedRevision
```

field。

---

# 157. ETag

M1不要求使用 HTTP ETag 替代 domain revision。

---

# 158. API Date/Decimal Integration

W06必须复用：

```text
QspClock/Instant serialization
Decimal string policy
```

---

# 159. Global Exception Handler

使用：

```text
@RestControllerAdvice
```

或 Boot 4.1正式方式。

---

# 160. ProblemDetail

如果 Spring ProblemDetail与 QSP-12I正式 envelope兼容可使用。

否则不要为了框架便利改变 QSP contract。

---

# 161. W06 Tests

至少：

```text
request ID generated
correlation ID propagated
response headers
MDC cleared after request
validation error
not found
conflict
internal error no stack
invalid cursor
decimal string
Instant serialization
```

---

# 162. Thread Reuse Safety

MDC必须：

```text
clear in finally
```

避免 servlet thread复用污染。

---

# 163. Async Context

M1不要求完整 async propagation。

后续 Background Job/Events必须显式传播相关 context。

---

# 164. W06 Completion

必须：

```text
canonical request context active
canonical error envelope active
cursor/revision primitives available
API serialization consistent
```

---

# 165. M1-W07-B01 — PostgreSQL HTTP Idempotency Infrastructure

## Batch ID

```text
M1-W07-B01
```

## Risk

```text
R3 CRITICAL
```

## Goal

建立 `/api/v1` mutation 以后可复用的 HTTP-level Idempotency 基础设施，同时严格避免把它误用为 Exchange/Fill/Job/Domain exactly-once机制。

---

# 166. W07 Relevant Specs

```text
QSP-12I
QSP-12H
QSP-05D relevant idempotency separation
QSP-10C relevant exchange separation
QSP-12K
QSP-15A
QSP-15B
QSP-15D
```

---

# 167. Core Separation

永久：

```text
HTTP Idempotency
≠ Domain Idempotency
≠ Exchange Idempotency
≠ Fill Idempotency
≠ Job Idempotency
```

---

# 168. Purpose

HTTP Idempotency只解决：

```text
same logical HTTP mutation
resent because client did not receive/understand response
```

---

# 169. It Does Not Prove

```text
external exchange did not execute twice
job ran exactly once
Fill event was unique
domain transition cannot duplicate
```

这些各自有自己的 identity/invariant。

---

# 170. Header

正式：

```text
Idempotency-Key
```

---

# 171. Key Rules

一个 logical action：

```text
one Idempotency-Key
```

Transport retry：

```text
same key
```

真正新 action：

```text
new key
```

---

# 172. Key Format

推荐：

```text
UUID / sufficiently random opaque token
```

最大长度必须 bounded，例如：

```text
<= 128 chars
```

---

# 173. No Weak Key

禁止：

```text
timestamp only
incremental browser counter only
Math.random
```

---

# 174. Operation Scope

Idempotency record必须绑定：

```text
operationId
```

例如未来：

```text
portfolio.create
incident.acknowledge
config.activate
```

而不是只按 key全局唯一。

---

# 175. Scope Key

建议唯一性：

```text
(operation_id, idempotency_key)
```

如果未来需要 actor/tenant scope，可正式扩展。

QSP V1没有 multi-tenant。

---

# 176. Actor Binding

M1尚未有 Identity/RBAC。

因此 W07 不应把：

```text
anonymous request
```

误当正式 Actor。

设计表时可以保留 nullable：

```text
actor_key
```

或未来 migration扩展。

推荐 M1先不持久化 Actor字段，M10接入时新增。

---

# 177. Request Fingerprint

必须计算：

```text
requestHash
```

用于防止：

```text
same key
+ different request
```

---

# 178. Fingerprint Inputs

至少：

```text
HTTP method
canonical route/operationId
canonical request body
relevant immutable command fields
```

不得包含：

```text
Authorization
Cookie
requestId
correlationId
volatile timestamp header
```

---

# 179. Canonicalization

JSON body fingerprint必须：

```text
stable property ordering
UTF-8
numeric/string semantics preserved
```

---

# 180. Secret-Sensitive Request

如果未来 mutation含 secret reference：

hash可以包含：

```text
SecretRef identifier
```

不得把 SecretMaterial存入 idempotency表。

---

# 181. Idempotency Record Model

建议：

```text
HttpIdempotencyRecord
├── id
├── operationId
├── idempotencyKey
├── requestHash
├── state
├── responseStatus nullable
├── responseContentType nullable
├── responseBody nullable
├── createdAt
├── completedAt nullable
├── expiresAt nullable
└── revision
```

---

# 182. Record State

最小：

```text
IN_PROGRESS
COMPLETED
FAILED_REPLAYABLE
```

是否需要 `FAILED_FINAL` 按实现选择。

注意：

```text
HTTP request FAILED
≠ external side effect absent
```

所以 external-side-effect mutation必须由业务层返回可恢复状态，不允许 HTTP idempotency自行判定 economic failure。

---

# 183. Recommended State Set

M1建议：

```text
IN_PROGRESS
COMPLETED
TERMINAL_RESPONSE
```

其中：

```text
TERMINAL_RESPONSE
```

表示可安全重放相同 HTTP response，而不是声明业务成功。

---

# 184. Response Snapshot

为了 transport retry能返回同一语义，可以持久化：

```text
HTTP status
content type
bounded sanitized response body
```

---

# 185. Response Body Safety

必须：

```text
bounded
no secret
no binary
no stream
```

---

# 186. Large Response

Idempotent mutation response应本身保持小型。

如果超出配置 limit：

可存：

```text
resource reference / result summary
```

而不是无限 JSON。

---

# 187. Maximum Snapshot

应配置 bounded size，例如：

```text
64 KiB
```

初始值可调整。

---

# 188. HTTP Error Replay

以下稳定错误可重放：

```text
validation/domain rejection
conflict if tied to original request execution
successful accepted result
```

---

# 189. Authentication Error

不建议持久化：

```text
401
403
```

因为权限可能变化，且 M10才接入 identity。

---

# 190. 5xx

默认不把随机 infrastructure 5xx永久缓存为 terminal response。

必须按 error class决定。

---

# 191. IN_PROGRESS Retry

相同 key 请求看到：

```text
IN_PROGRESS
```

不能并行再执行 handler。

---

# 192. Concurrent Same Key

必须通过 PostgreSQL：

```text
unique constraint
transactional insert
lock / compare-and-set
```

保证只有一个 owner执行。

---

# 193. Same Key Same Hash

如果原记录：

```text
COMPLETED/TERMINAL_RESPONSE
```

返回已保存结果。

---

# 194. Same Key Different Hash

必须：

```text
409 IDEMPOTENCY_KEY_REUSED
```

或正式等价 error code。

---

# 195. IN_PROGRESS Timeout

如果一个 request owner crash：

不能永远卡住。

需要：

```text
lease/owner timeout
```

或：

```text
stale in-progress recovery policy
```

---

# 196. HTTP Idempotency Recovery

M1建议字段：

```text
ownerToken
startedAt
heartbeatAt nullable
```

但不要发展成通用 job lease framework。

更简单可：

```text
IN_PROGRESS + createdAt + staleAfter
```

由后续请求执行安全 takeover。

---

# 197. Takeover Safety

只有当：

```text
wrapped use case itself is safe under its own domain/external idempotency semantics
```

才能重新执行。

所以 M1 HTTP infrastructure不能宣称所有 mutation都可 takeover。

---

# 198. Critical Rule

如果 mutation可能产生 external side effect：

HTTP layer看到 stale `IN_PROGRESS`：

```text
must not blindly re-execute
```

而应：

```text
return indeterminate / recovery required
```

交给 domain-specific recovery。

---

# 199. Therefore Idempotency Policy

每个 mutation endpoint未来必须声明：

```text
IdempotencyExecutionClass
```

建议：

```text
LOCAL_ATOMIC
DOMAIN_RECOVERABLE
EXTERNAL_AMBIGUOUS
```

---

# 200. LOCAL_ATOMIC

纯 PostgreSQL事务，可在确定前一 transaction未提交后安全重试。

---

# 201. DOMAIN_RECOVERABLE

由 domain identity/invariant可安全恢复。

---

# 202. EXTERNAL_AMBIGUOUS

涉及：

```text
Exchange submit
deployment side effect
other may-have-sent
```

不能由 generic HTTP layer重执行。

---

# 203. W07 M1 Implementation Scope

M1只需完整实现：

```text
LOCAL_ATOMIC
```

基础。

并定义其它 class contract。

不要在 M1实现 Exchange recovery。

---

# 204. Database Table

创建 technical table：

```text
http_idempotency_record
```

属于 infrastructure authority。

---

# 205. Required Columns

至少：

```text
id UUID PK
operation_id VARCHAR(...)
idempotency_key VARCHAR(...)
request_hash CHAR(64)
state VARCHAR(...)
response_status INTEGER NULL
response_content_type VARCHAR(...) NULL
response_body TEXT/JSONB NULL
execution_class VARCHAR(...)
created_at TIMESTAMPTZ NOT NULL
completed_at TIMESTAMPTZ NULL
expires_at TIMESTAMPTZ NULL
revision BIGINT NOT NULL
```

若实现需要：

```text
owner_token
```

可增加。

---

# 206. Unique Constraint

必须：

```text
UNIQUE(operation_id, idempotency_key)
```

---

# 207. Index

至少考虑：

```text
expires_at
state + created_at
```

用于后续 cleanup/diagnostics。

---

# 208. Retention

M1只需配置：

```text
retention duration
```

例如：

```text
24h / 7d
```

具体生产 policy留 12F/M13。

不能立即删除仍可能被客户端重试的记录。

---

# 209. Cleanup

M1可以：

```text
not implement scheduled cleanup yet
```

只保留 repository方法/文档。

Durable job属于 M13。

---

# 210. API Filter/Interceptor

可以实现：

```text
Idempotency-Key validation
```

但实际 endpoint opt-in。

---

# 211. No Global Idempotency On GET

---

# 212. Mutation Annotation

可选择：

```java
@HttpIdempotent(operationId = "...", executionClass = LOCAL_ATOMIC)
```

但避免 magic AOP过度复杂。

---

# 213. Preferred V1

优先显式 application/web decorator：

```text
IdempotentCommandExecutor
```

由 mutation endpoint/use case明确调用。

---

# 214. Why Explicit

使：

```text
transaction
request hash
execution class
replay
```

更可审查。

---

# 215. No Generic AOP Magic

R3关键路径避免难以看出 handler是否重执行。

---

# 216. Idempotency Transaction

LOCAL_ATOMIC执行建议：

```text
begin transaction
→ claim idempotency record
→ execute local mutation
→ persist response snapshot
→ commit
```

---

# 217. Same Transaction

对于纯本地事务：

```text
idempotency claim + domain mutation + response state
```

可在同一 DB transaction，避免：

```text
mutation committed
but idempotency still IN_PROGRESS
```

---

# 218. External Side Effect

未来：

```text
must not hold DB transaction across network
```

因此不能使用同样 transaction模板。

这就是 execution class必须区分的原因。

---

# 219. Response After Commit

HTTP write body发生在 transaction后。

如果网络断开：

客户端重试 same key，读取：

```text
COMPLETED snapshot
```

---

# 220. Request Timeout

客户端 timeout：

```text
≠ server rollback automatically
```

所以 same key重试必须查询 record。

---

# 221. Idempotency Repository

放在：

```text
infrastructure
```

因为是 HTTP technical infrastructure。

---

# 222. Domain Modules

不得直接依赖：

```text
HttpIdempotencyRepository
```

---

# 223. API Layer Use

Web/application adapter负责调用。

---

# 224. W07 Tests — Basic

至少：

```text
new key executes once
same key same request returns same result
same key different request returns conflict
two concurrent same-key requests execute handler once
request hash stable
invalid key rejected
oversized key rejected
```

---

# 225. W07 Tests — Failure

至少：

```text
handler validation rejection
handler domain rejection
transaction rollback
unexpected exception
response snapshot bound
```

---

# 226. W07 Tests — Crash/Indeterminate

至少模拟：

```text
IN_PROGRESS stale
```

验证：

```text
LOCAL_ATOMIC policy
vs
EXTERNAL_AMBIGUOUS policy
```

后者必须：

```text
not execute generic retry
```

---

# 227. W07 Tests — Persistence

使用：

```text
PostgreSQL Testcontainers
```

覆盖：

```text
unique constraint
concurrency
TIMESTAMPTZ
revision
expiration query
```

---

# 228. W07 Tests — Security

响应 snapshot：

不得包含测试 SecretMaterial。

加入：

```text
secret redaction / rejection
```

基础测试。

---

# 229. W07 Non-Goals

不实现：

```text
Exchange order idempotency
Fill dedup
Job lease/retry
AI tool dedup
SSE event replay
```

---

# 230. W07 Completion

必须：

```text
HTTP Idempotency semantics explicit
PostgreSQL storage works
concurrent same key safe
different payload conflict
external ambiguous class cannot generic-retry
```

---

# 231. Common ID Policy

M1可以建立 domain-neutral：

```text
UUID generation service
```

但不要创建所有业务ID class。

---

# 232. UUID

推荐：

```text
UUID.randomUUID()
```

用于 server-side entity/request technical IDs。

如果未来排序/DB locality需要 UUIDv7，可通过正式 spec修订。

M1不自行引入新ID方案。

---

# 233. ClientOrderId

M1不实现。

M11正式实现 collision-resistant scheme。

---

# 234. Correlation ID Security

不得使用：

```text
sequential guessable ID
```

如果对外暴露。

UUID足够。

---

# 235. Common Error Codes

M1只建立基础：

```text
VALIDATION_FAILED
INVALID_REQUEST
RESOURCE_NOT_FOUND
CONFLICT
REVISION_CONFLICT
IDEMPOTENCY_KEY_REQUIRED
IDEMPOTENCY_KEY_INVALID
IDEMPOTENCY_KEY_REUSED
INTERNAL_ERROR
```

业务 reason code以后各模块定义。

---

# 236. No Giant Global Error Enum

基础 error code registry不能吞并所有业务 domain reason。

---

# 237. Domain Rejection Mapping

未来 domain exception：

```text
ReasonCode
→ API error DTO
```

由 adapter映射。

---

# 238. No Throw `RuntimeException("bad")`

核心路径应使用 typed exception/result。

M1可以提供基础：

```text
QspApplicationException
```

但避免庞大异常继承树。

---

# 239. Result vs Exception

业务 rejected command未来可用：

```text
typed result
```

或 exception。

M1不强制整个项目一种 style，QSP-01若已有正式规则则服从。

---

# 240. Validation

使用：

```text
Jakarta Validation
```

用于 DTO shape。

---

# 241. Validation ≠ Domain Rule

例如：

```text
@NotNull
```

不替代：

```text
capital eligibility
strategy state transition
```

---

# 242. Request Size

M1可建立 server request size baseline。

避免：

```text
unbounded JSON
```

具体值按 Spring配置。

---

# 243. Error Details Bound

validation details数量应 bounded。

---

# 244. SQL Error Mapping

不要把：

```text
constraint name
raw SQL
stack trace
```

返回用户。

---

# 245. Constraint Mapping

如果唯一约束映射到业务 conflict：

必须显式 mapper。

---

# 246. Database Error Logging

允许内部记录 operation/query ID，但不得记录 SecretMaterial。

---

# 247. Transaction Logging

不要在 debug默认打印所有 bind values，尤其未来可能有 sensitive data。

---

# 248. jOOQ Execute Logging

Production默认避免：

```text
full SQL bind values
```

如果使用 jOOQ logging，安全配置。

---

# 249. SQL Observability

后续 12J使用 stable query/operation IDs。

M1可建立：

```text
operationName
```

惯例。

---

# 250. Repository Method Naming

应反映业务语义：

```text
findById
save
lock...
```

避免：

```text
executeArbitrarySql
```

---

# 251. No Generic SQL Endpoint

永远禁止。

---

# 252. Redis Foundation

M1不需要实现 Redis business cache。

只保留 M0 client/connection baseline（如存在）。

---

# 253. No Redis Idempotency Authority

HTTP Idempotency必须：

```text
PostgreSQL
```

---

# 254. Why PostgreSQL

因为：

```text
command replay semantics
must survive Redis loss
```

---

# 255. Spring Transaction Integration

优先：

```text
@Transactional
```

在 application use case层。

---

# 256. Self-Invocation Caveat

文档说明 Spring proxy transaction self-invocation问题。

避免把 transaction拆成同类内部调用造成误解。

---

# 257. Transaction Tests

至少验证：

```text
rollback on failure
commit on success
```

W07会进一步证明同 transaction idempotency。

---

# 258. Application Events

M1应建立 Spring Modulith event baseline：

```text
publish after domain/application decision
```

但不建立业务 event。

---

# 259. Event Publication Rule

未来：

```text
domain state mutation
→ transaction
→ event publication semantics
```

必须由 QSP-01正式规则约束。

---

# 260. Event Registry

M1不建立 generic event table，除非 QSP-01明确要求。

---

# 261. Outbox

M1不自动引入 Outbox。

Modular Monolith 内部优先：

```text
Spring Modulith application events
```

后续有可靠外部 integration需求再正式设计。

---

# 262. No Kafka

继续禁止。

---

# 263. API Module Location

Web controllers建议：

```text
module internal/web
```

或技术 web adapter结构。

不要把 Controller放：

```text
domain
```

---

# 264. API DTO Location

跨 module公共 contract与HTTP DTO不一定相同。

建议：

```text
HTTP DTO
= internal/web/dto
```

除非需要正式共享。

---

# 265. API Contract ≠ Module API

必须保持。

---

# 266. Versioning

HTTP路径：

```text
/api/v1
```

Module Java package不需要：

```text
v1
```

除非 contract revision确实需要。

---

# 267. Error Timestamp

来自：

```text
QspClock
```

不是直接 `Instant.now()`。

---

# 268. Request Filter Time

如果 technical filter在 QspClock初始化之前：

仍优先注入 QspClock。

---

# 269. Test Clock In MVC Tests

可以 override QspClock，确保 error timestamp deterministic。

---

# 270. Serialization Config

统一 Jackson：

```text
Instant ISO-8601
BigDecimal as string
unknown fields policy
```

---

# 271. Unknown Request Fields

建议 API input：

```text
fail on unknown properties
```

用于 mutation安全。

Read/filter DTO可按兼容性策略。

M1需要固定策略。

---

# 272. Recommended V1

默认：

```text
mutation command DTO
→ fail unknown properties
```

减少客户端误拼字段被静默忽略。

---

# 273. Response Additional Fields

客户端应：

```text
tolerate additive response fields
```

这属于兼容性约定。

---

# 274. Enum Unknown

后端 request未知 enum：

```text
400
```

Frontend未知 response enum安全降级由 14P。

---

# 275. Case Sensitivity

technical enums API：

建议：

```text
UPPER_SNAKE_CASE
```

严格。

---

# 276. Null Semantics

DTO必须明确：

```text
missing
null
empty
```

不要自动互换。

---

# 277. Optional

Java API DTO可使用 nullable/Optional策略统一。

不要在 entity字段使用 `Optional`无节制。

---

# 278. Cursor DTO

响应建议：

```json
{
  "items": [],
  "nextCursor": "...",
  "hasMore": true
}
```

或正式等价。

---

# 279. No Fake Total

如果查询不计算 total：

不要返回：

```text
total = guessed
```

---

# 280. Request ID Persistence

默认不需要每个request写数据库。

只在：

```text
idempotency/audit/business entity
```

需要时关联。

---

# 281. Correlation Propagation

Application event metadata可在未来带 correlationId。

M1可建立：

```text
RequestContextAccessor
```

但 Domain不应依赖 servlet thread local。

---

# 282. RequestContext

建议：

```text
RequestContext
├── requestId
├── correlationId
└── receivedAt
```

M1没有 Actor。

---

# 283. Actor Context

后续 12A：

```text
ActorContext
```

独立，不要现在把 request context叫 ActorContext。

---

# 284. ThreadLocal

如果使用：

必须：

```text
set
try
finally clear
```

---

# 285. Reactive

QSP backend默认不是 WebFlux reactive架构。

不要为了 context propagation引入 reactive stack。

---

# 286. Spring MVC

V1使用：

```text
Spring MVC
```

如果 M0 Boot baseline如此。

---

# 287. No Dual Web Stack

不要同时引入：

```text
spring-webmvc
spring-webflux
```

除非 gateway client需要 WebClient且不切换 server stack。

---

# 288. HTTP Client

M1不规定外部 gateway HTTP client，M2再决定。

---

# 289. Transaction And Servlet Thread

M1保持同步 application transaction baseline。

---

# 290. Database Pool

M1可使用 Boot/Hikari默认基础配置。

完整 pool/admission在 12J/M13。

---

# 291. Pool Config

不要过早设置极大：

```text
maximumPoolSize
```

---

# 292. Migration Credentials

Local/test可与 app credential相同。

Production分离属于 M13。

---

# 293. Schema Ownership

单 PostgreSQL database。

M1不建立每module schema。

---

# 294. Database Search Path

保持明确。

---

# 295. Timezone Session

可执行：

```text
SET TIME ZONE 'UTC'
```

或 datasource/JDBC确保。

---

# 296. TIMESTAMP WITHOUT TIME ZONE

canonical instant字段避免使用。

---

# 297. BigDecimal SQL Precision

技术表不需金融 Decimal。

M1只定义未来：

```text
NUMERIC(p,s) chosen per domain
```

而不是无限 `NUMERIC` everywhere。

---

# 298. UUID SQL Type

使用 PostgreSQL：

```text
UUID
```

不是 VARCHAR。

---

# 299. Hash SQL Type

SHA-256 hex：

```text
CHAR(64)
```

或 bytea。

M1 idempotency request_hash使用：

```text
CHAR(64)
```

简单可读。

---

# 300. Response Body SQL Type

推荐：

```text
JSONB
```

如果只存 JSON API response。

如果 content type不保证JSON，使用：

```text
TEXT + content_type
```

V1 API主要JSON，因此 `JSONB`可以。

必须避免 JSONB自动数值转换破坏 stored decimal string。

---

# 301. Preferred W07 Response Snapshot

推荐：

```text
response_body JSONB
```

因为 API response本身使用 decimal strings。

---

# 302. Response Serialization

先用最终 API serializer生成 JSON，再持久化。

---

# 303. Replay

重放时应：

```text
return stored serialized response
```

避免用当前代码重新计算导致 response变化。

---

# 304. Header Replay

只重放必要 headers：

```text
Content-Type
resource Location if needed
```

不要重放：

```text
Set-Cookie
dynamic Date
requestId
```

新的 retry request应该有自己的：

```text
requestId
```

但业务 response result相同。

---

# 305. Correlation On Replay

新 request可有新 requestId，并沿用/新建 correlation按客户端语义。

Idempotency record不应该强行固定 requestId。

---

# 306. Original Request Metadata

可以记录：

```text
first_request_id
```

供 diagnostics。

不是 idempotency scope。

---

# 307. Expiration

过期后 same key语义：

如果 record已删除：

可能被当新 action。

所以生产 retention必须足够。

M1文档明确风险。

---

# 308. No Premature Cleanup Scheduler

---

# 309. Idempotency Key Reuse After Expiry

API文档必须说明：

```text
clients must not intentionally reuse keys
```

---

# 310. Idempotency Endpoint Opt-In

Read-only：

不需要。

Mutation：

根据风险/12I通常必须。

M1没有业务 endpoint。

---

# 311. Missing Key

未来 required mutation：

```text
400/422
IDEMPOTENCY_KEY_REQUIRED
```

由 endpoint policy。

M1 executor允许：

```text
require key
```

配置。

---

# 312. Idempotency Test Endpoint

M1可在 test scope建立：

```text
/test-only idempotent command
```

不得进入 production routing。

---

# 313. No Debug Production Endpoint

---

# 314. Architecture Test — Internal Access

至少人为创建 test-class dependency graph或 ArchUnit fixture证明：

```text
other module internal
```

会失败。

---

# 315. Architecture Test — Domain Framework

至少阻止核心：

```text
org.springframework.web
org.jooq
jakarta.servlet
```

进入 `*.domain..`

是否完全禁止 `org.springframework`视正式 architecture。

---

# 316. Architecture Test — Common Dumping Ground

自动检测困难。

Code review规则：

```text
common cannot depend on business modules
```

可测试。

---

# 317. `common` Dependency

允许：

```text
JDK
small shared annotations/value types
```

不允许：

```text
market
trading
strategy
```

---

# 318. `infrastructure` Dependency

可以依赖 common和 framework。

不得直接拥有业务决策。

---

# 319. Module Event Test

如果只是 baseline，不强制 event example。

可使用 test-only sample。

---

# 320. Spring Modulith Event Publication Registry

如果默认启用 persistent event publication，需要明确。

M1不要无意创建：

```text
event_publication
```

表却没人理解。

---

# 321. Preferred M1

只启用：

```text
module boundary / application events baseline
```

是否启用 Event Publication Registry由 QSP-01正式需求决定。

---

# 322. If Event Publication Registry Enabled

必须通过：

```text
Flyway
```

管理 schema，而不是 framework auto-DDL。

---

# 323. Hibernate/JPA

QSP主 persistence是：

```text
jOOQ
```

M1不引入 JPA/Hibernate作为业务 persistence。

---

# 324. No Dual Persistence Stack

避免：

```text
JPA + jOOQ
```

双重模型。

---

# 325. Spring Data Redis

可以用于 Redis adapter，不能引入 JPA语义。

---

# 326. Schema Auto DDL

禁止：

```text
hibernate ddl-auto
```

作为 schema管理。

---

# 327. Flyway Is Schema Authority

正式：

```text
Flyway migration history
= schema evolution authority
```

---

# 328. jOOQ Is SQL Access Model

正式：

```text
jOOQ generated schema model
= compile-time SQL access model
```

不是 domain model。

---

# 329. Persistence Naming Docs

生成：

```text
docs/backend/PERSISTENCE-CONVENTIONS.md
```

至少：

```text
Flyway
jOOQ
SQL naming
TIMESTAMPTZ
UUID
NUMERIC
transactions
no network in transaction
```

---

# 330. Time Docs

生成：

```text
docs/backend/TIME-CONVENTIONS.md
```

---

# 331. Decimal Docs

生成：

```text
docs/backend/DECIMAL-CONVENTIONS.md
```

---

# 332. API Docs

生成：

```text
docs/backend/API-FOUNDATION.md
```

至少：

```text
/api/v1
requestId
correlationId
error envelope
decimal strings
Instant
cursor
revision
idempotency separation
```

---

# 333. Idempotency Docs

生成：

```text
docs/backend/HTTP-IDEMPOTENCY.md
```

明确：

```text
HTTP ≠ Exchange ≠ Fill ≠ Job
```

---

# 334. Test Docs

可更新：

```text
docs/backend/TESTING-FOUNDATION.md
```

说明：

```text
PostgreSQL Testcontainers
QspClock
architecture tests
```

---

# 335. M1 Work Queue

建议：

```text
| Batch | Work Unit | Priority | Risk | Dependencies | State |
| M1-W01-B01 | Module Skeleton | P0 | R2 | M0 | READY |
| M1-W02-B01 | Modulith Boundary Tests | P0 | R2 | W01 | BACKLOG |
| M1-W03-B01 | QspClock | P0 | R2 | W02 | BACKLOG |
| M1-W04-B01 | Decimal / JSON | P0 | R3 | W02 | BACKLOG |
| M1-W05-B01 | Flyway / jOOQ / Persistence | P0 | R3 | W02,W03,W04 | BACKLOG |
| M1-W06-B01 | API Foundation | P0 | R2 | W03,W04 | BACKLOG |
| M1-W07-B01 | HTTP Idempotency | P0 | R3 | W05,W06 | BACKLOG |
| M1-EXIT-B01 | M1 Exit Review | P0 | R2 | all | BACKLOG |
```

---

# 336. W01 Codex Task Packet

```text
Batch:
M1-W01-B01

Goal:
Create Spring Modulith-recognizable package/module skeleton for all QSP business and technical modules.

Relevant Specs:
QSP-01, QSP-15A, QSP-15B, QSP-15D

Scope:
- module package roots
- api/application/domain/internal package structure
- package-info / Modulith metadata

Non-Goals:
- no business service/entity/repository
- no DB schema
- no API endpoints

Forbidden:
- no com.ai.qsp
- no fake placeholder services
- no new Maven submodules unless QSP-01 requires
- no circular dependencies

Verification:
- compile
- module discovery test
```

---

# 337. W02 Codex Task Packet

```text
Batch:
M1-W02-B01

Goal:
Make module-boundary violations fail automated tests.

Scope:
- Spring Modulith ApplicationModules verification
- ArchUnit only if needed
- module boundary documentation
- negative test fixtures in test scope

Must Detect:
- cycles
- cross-module internal imports
- domain → web/jOOQ/servlet dependencies
- common → business module dependency

Forbidden:
- no production illegal fixture
- no disabling failing architecture test

Verification:
- ./mvnw test
- demonstrate expected violation fails in test fixture
```

---

# 338. W03 Codex Task Packet

```text
Batch:
M1-W03-B01

Goal:
Implement QspClock and UTC/Instant time foundation.

Scope:
- QspClock
- system UTC implementation
- deterministic test clock
- Spring bean
- time serialization baseline
- docs
- tests

Forbidden:
- no business Instant.now()
- no LocalDateTime canonical timestamps
- no NTP/ClockHealth yet

Verification:
- unit tests
- timezone-independence test
- ./mvnw test
```

---

# 339. W04 Codex Task Packet

```text
Batch:
M1-W04-B01

Goal:
Implement exact BigDecimal / decimal-string API representation foundation.

Risk:
R3

Scope:
- Jackson decimal string serialization
- decimal parsing
- no scientific notation
- precision tests
- OpenAPI mapping if present
- docs

Non-Goals:
- no PnL
- no fee formula
- no exchange precision rounding

Forbidden:
- double/float authority
- JSON numeric financial values
- global setScale(8)

Verification:
- high precision round-trip
- invalid values
- serialization
- ./mvnw test
```

---

# 340. W05 Codex Task Packet

```text
Batch:
M1-W05-B01

Goal:
Establish Flyway/jOOQ/PostgreSQL persistence and transaction conventions.

Risk:
R3

Scope:
- Flyway conventions
- jOOQ generation
- Testcontainers generation/migration
- persistence package boundaries
- transaction rules
- UTC/TIMESTAMPTZ conventions
- docs

Non-Goals:
- no domain business tables
- no JPA/Hibernate business persistence

Forbidden:
- no schema reset
- no manual generated-code edits
- no localhost DB dependency for generation
- no jOOQ in domain/controller
- no network inside transaction

Verification:
- fresh PostgreSQL migration
- Flyway validate
- jOOQ generation
- integration smoke
- ./mvnw verify
```

---

# 341. W06 Codex Task Packet

```text
Batch:
M1-W06-B01

Goal:
Implement API request/correlation context, canonical errors, cursor and revision primitives.

Scope:
- /api/v1 convention
- requestId
- correlationId
- MDC lifecycle
- global error envelope
- validation errors
- cursor primitive
- revision primitive
- Instant/Decimal serialization reuse

Non-Goals:
- no auth/RBAC
- no business endpoint

Forbidden:
- no stack traces in response
- no raw SQL error
- no secret rejected values
- no offset pagination as default
- no domain entity exposure

Verification:
- MVC tests
- MDC cleanup
- validation/error tests
- cursor invalid test
```

---

# 342. W07 Codex Task Packet

```text
Batch:
M1-W07-B01

Goal:
Implement PostgreSQL-backed HTTP idempotency for local atomic mutation semantics.

Risk:
R3

Scope:
- Idempotency-Key validation
- operationId scope
- request fingerprint
- http_idempotency_record migration
- jOOQ generation
- repository
- LOCAL_ATOMIC executor
- terminal response replay
- EXTERNAL_AMBIGUOUS no-generic-retry contract
- concurrency tests
- docs

Core Invariant:
same logical action
→ same Idempotency-Key

Separation:
HTTP Idempotency
≠ Exchange
≠ Fill
≠ Job
≠ Domain idempotency

Forbidden:
- no Redis authority
- no blind stale IN_PROGRESS re-execution for external ambiguous actions
- no secret request body persistence
- no generic AOP magic hiding retries
- no network in transaction

Verification:
- PostgreSQL Testcontainers
- same key same request
- same key different request
- concurrent same key
- rollback
- response replay
- stale IN_PROGRESS behavior
- ./mvnw verify
```

---

# 343. M1-EXIT-B01 — Exit Review

## Goal

验证后续 M2 可以安全依赖 M1。

不得添加业务能力。

---

# 344. Exit Entry

必须：

```text
W01–W07 all READY_FOR_REVIEW
```

---

# 345. Exit Architecture Verification

必须：

```text
Spring Modulith verify
no cross-module internal access
no cycles
domain framework restrictions pass
```

---

# 346. Exit Time Verification

必须：

```text
QspClock production
test clock
UTC serialization
timezone test
```

---

# 347. Exit Decimal Verification

必须：

```text
BigDecimal exact
decimal strings
high precision round trip
no scientific notation
```

---

# 348. Exit Persistence Verification

必须：

```text
fresh PostgreSQL
Flyway migrate
Flyway validate
jOOQ generate
integration tests
```

---

# 349. Exit API Verification

必须：

```text
requestId
correlationId
error envelope
MDC cleanup
cursor
revision
Instant/Decimal JSON
```

---

# 350. Exit Idempotency Verification

必须：

```text
PostgreSQL source of truth
same key replay
different request conflict
concurrent one execution
external ambiguous generic retry blocked
```

---

# 351. Full Backend Verification

运行：

```text
cd unx
./mvnw verify
```

---

# 352. M1 Must Still Have No Business Capability

检查：

```text
no Kline
no Strategy logic
no Position
no Order
no Fill
no PnL
no Live gateway
no AI provider
```

---

# 353. M1 Completion State

Codex只能：

```text
READY_FOR_REVIEW
```

不能：

```text
ACCEPTED
```

---

# 354. M1 Completion Report

必须：

```text
Milestone: M1
State:
Source Revision:

Module Architecture:
- discovered modules:
- boundary verification:
- cycles:
- internal access:
- domain restrictions:

Time:
- QspClock:
- production implementation:
- test clock:
- UTC:
- serialization:

Decimal:
- BigDecimal:
- JSON strings:
- precision:
- invalid values:
- scientific notation:

Persistence:
- PostgreSQL:
- Flyway:
- migrations:
- jOOQ:
- generation:
- repository rules:
- transactions:
- network boundary:

API:
- /api/v1:
- requestId:
- correlationId:
- MDC:
- error envelope:
- cursor:
- revision:

HTTP Idempotency:
- table:
- scope:
- fingerprint:
- concurrency:
- response replay:
- external ambiguous behavior:
- retention:

Tests:
- architecture:
- unit:
- MVC:
- PostgreSQL:
- concurrency:

Documentation:
- MODULE-BOUNDARIES.md
- TIME-CONVENTIONS.md
- DECIMAL-CONVENTIONS.md
- PERSISTENCE-CONVENTIONS.md
- API-FOUNDATION.md
- HTTP-IDEMPOTENCY.md

QSP-15D Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- ...

Deferred To M2+:
- ...

Blockers:
- ...

Recommended Next:
- M2 Market Data Foundation

Ready For Review:
- YES / NO
```

---

# 355. M1 Requirement Mapping

至少登记：

```text
QSP-15D-REQ-001 all QSP business modules must be represented as Spring Modulith module boundaries before domain implementation expands

QSP-15D-REQ-002 other modules must access a module only through its exported public API and must not import another module's internal package

QSP-15D-REQ-003 module cycles and illegal internal dependencies must fail automated architecture verification

QSP-15D-REQ-004 domain packages must remain isolated from web, servlet and jOOQ implementation dependencies

QSP-15D-REQ-005 QspClock must be the injectable canonical business-time source and direct wall-clock access must not become domain authority

QSP-15D-REQ-006 canonical business timestamps must use Instant/UTC rather than local timezone-dependent timestamps

QSP-15D-REQ-007 financial and precision-sensitive decimal values must use BigDecimal/NUMERIC rather than binary floating point

QSP-15D-REQ-008 API decimal values must be serialized as exact decimal strings and must round-trip without IEEE-754 precision loss

QSP-15D-REQ-009 M1 must not introduce a global arbitrary decimal scale or rounding policy before domain/exchange rules exist

QSP-15D-REQ-010 Flyway migration history must be the schema-evolution authority and applied/shared migrations must not be rewritten

QSP-15D-REQ-011 jOOQ generated schema types must remain persistence types and must not become domain entities

QSP-15D-REQ-012 jOOQ/DSLContext access must remain inside permitted persistence/internal infrastructure boundaries

QSP-15D-REQ-013 application transaction boundaries must not span external network calls

QSP-15D-REQ-014 PostgreSQL Testcontainers must prove migration/jOOQ/persistence behavior without requiring a manually maintained developer database

QSP-15D-REQ-015 API contracts must use /api/v1 and DTOs rather than exposing domain objects directly

QSP-15D-REQ-016 requestId and correlationId must remain distinct and must be propagated safely without leaking sensitive headers

QSP-15D-REQ-017 API errors must use stable machine-readable error codes and must not expose stack traces/raw SQL/secrets

QSP-15D-REQ-018 cursor pagination primitives must remain opaque and must not establish offset pagination as the default collection contract

QSP-15D-REQ-019 revision primitives must exist for later optimistic concurrency without being conflated with request identity

QSP-15D-REQ-020 HTTP idempotency must be persisted in PostgreSQL and must not depend on Redis as authority

QSP-15D-REQ-021 one logical HTTP mutation action must reuse the same Idempotency-Key across transport retries

QSP-15D-REQ-022 reuse of the same operation/idempotency key with a different canonical request fingerprint must be rejected as conflict

QSP-15D-REQ-023 concurrent requests with the same operation/idempotency key must not execute the local atomic command more than once

QSP-15D-REQ-024 HTTP idempotency must remain explicitly distinct from exchange, fill, job and domain idempotency mechanisms

QSP-15D-REQ-025 generic HTTP idempotency infrastructure must not blindly retry stale/ambiguous external-side-effect operations

QSP-15D-REQ-026 persisted idempotency request data must use request fingerprints and must not store SecretMaterial

QSP-15D-REQ-027 terminal idempotent response replay must preserve original command result semantics while allowing a new transport requestId

QSP-15D-REQ-028 M1 must not introduce business tables or business behavior belonging to Market/Strategy/Trading/AI milestones

QSP-15D-REQ-029 M1 verification must execute architecture, time, decimal, migration, API and PostgreSQL idempotency tests before the milestone is ready for review

QSP-15D-REQ-030 Codex may mark M1 READY_FOR_REVIEW but must not self-declare M1 ACCEPTED
```

建议全部 Q0。

---

# 356. M1 Mandatory Tests

至少：

```text
Spring Modulith verification
module cycle test
internal access negative test
domain dependency architecture test
QspClock deterministic test
timezone independence test
Instant JSON test
BigDecimal JSON exact string test
large/tiny decimal round trip
invalid decimal test
Flyway fresh migration
Flyway validate
jOOQ generation
jOOQ persistence smoke
transaction rollback
requestId generation
correlation propagation
MDC cleanup
validation error envelope
internal error sanitization
cursor validation
revision primitive
Idempotency-Key validation
request fingerprint determinism
same-key replay
different-payload conflict
same-key concurrency
idempotency rollback
stale IN_PROGRESS policy
external ambiguous generic retry denial
```

---

# 357. Architecture Rejection Conditions

任一即不能进入 M2：

```text
module cycle
cross-module internal import
domain uses DSLContext
domain uses servlet/web type
controller directly uses another module repository
common depends on business module
```

---

# 358. Time Rejection Conditions

任一即不能进入 M2：

```text
business foundation calls Instant.now directly
canonical timestamps use LocalDateTime
tests rely on sleep
timezone changes alter canonical result
```

---

# 359. Decimal Rejection Conditions

任一即不能进入 M2：

```text
financial API BigDecimal serialized as JSON number
double/float recommended for money
precision round trip fails
global setScale invented
```

---

# 360. Persistence Rejection Conditions

任一即不能进入 M2：

```text
H2 used as only persistence proof
jOOQ generation depends on local developer DB
business code uses JPA as parallel authority
schema auto-DDL enabled
applied migration rewritten
network call in transaction pattern introduced
```

---

# 361. API Rejection Conditions

任一即不能进入 M2：

```text
stack trace returned
raw SQL returned
secret header logged
requestId/correlationId conflated
domain entity exposed directly
offset pagination established as only default
```

---

# 362. Idempotency Rejection Conditions

任一即不能进入 M2：

```text
Redis idempotency authority
same key different body executes
concurrent same key executes twice
Idempotency-Key confused with requestId
generic stale IN_PROGRESS external action re-executes
raw SecretMaterial stored
```

---

# 363. Deferred To M2

正常推迟：

```text
MarketInstrument
Timeframe
Kline
Binance REST
Binance WebSocket
Market recovery
Market readiness
```

---

# 364. Deferred To M4/M11/M13

分别：

```text
Domain Fill idempotency → M4
Exchange Order/clientOrderId idempotency → M11
Durable Job idempotency/lease → M13
```

不得在 W07提前合并成一个“Universal Idempotency Service”。

---

# 365. No Universal Idempotency Service

明确禁止：

```text
IdempotencyService
that claims to solve HTTP + Exchange + Fill + Job
```

这些机制的 authority完全不同。

---

# 366. No Generic Repository Base

明确禁止：

```java
interface GenericRepository<T, ID>
```

作为所有领域持久化入口。

---

# 367. No Generic Entity Base

不创建：

```text
BaseEntity
id/createdAt/updatedAt/version
```

强迫所有 domain继承。

不同 aggregate未来语义可能不同。

---

# 368. No Generic DTO Base

同理。

---

# 369. No Global Transaction Helper Hiding Boundaries

可有小型 technical helper，但 application transaction必须可审查。

---

# 370. No Reflection-Based Mapper Framework Requirement

M1不强制 MapStruct等。

简单 mapper可手写。

若后续量大再评估。

---

# 371. Serialization Security

Jackson不得启用：

```text
default typing
polymorphic arbitrary class deserialization
```

---

# 372. Date/Time Module

显式配置：

```text
JavaTimeModule
```

若 Boot默认足够，测试固定行为即可。

---

# 373. Decimal Module

不得破坏其他 JSON类型。

---

# 374. API Content Type

默认：

```text
application/json
```

---

# 375. Character Encoding

```text
UTF-8
```

---

# 376. Request Body Limit

M1可设 reasonable default，例如：

```text
1 MiB
```

但需不影响未来 upload API；文件上传若出现会单独设计。

---

# 377. No Arbitrary File Upload

M1无上传 endpoint。

---

# 378. CORS

仍按 M0：

```text
local development only
```

M1不扩大生产 CORS。

---

# 379. CSRF

M1尚未有 auth模型。

不要为了测试方便定义最终 production security策略。

M10正式处理。

---

# 380. HTTP Method Conventions

未来：

```text
GET = read
POST = typed command
```

不要用：

```text
GET to mutate
```

---

# 381. PUT/PATCH

M1不禁止，但治理类资源未来优先：

```text
typed transition command
```

而不是 generic PATCH。

---

# 382. Request Fingerprint Hash

推荐：

```text
SHA-256
lowercase hex
```

---

# 383. Canonical JSON Fingerprint

必须使用：

```text
stable JSON canonicalizer
```

或：

```text
deserialize typed DTO
→ canonical serialize
```

推荐后者，防止：

```text
whitespace/property order
```

影响 hash。

---

# 384. Duplicate JSON Keys

Parser应拒绝或明确处理，避免 fingerprint ambiguity。

推荐：

```text
reject duplicate object keys
```

若 Jackson配置可稳定支持。

---

# 385. Request Hash Version

建议 fingerprint中包含：

```text
fingerprintVersion
```

例如：

```text
v1
```

方便未来算法升级。

---

# 386. Idempotency Operation ID

必须由服务端定义。

不能信任客户端随便传：

```text
operationId
```

---

# 387. Idempotency Key Log

可以记录截断/哈希后的 key用于 diagnostics。

避免把任意用户字符串无边界写log。

---

# 388. Idempotency Metrics

M1可增加：

```text
claims
replays
conflicts
in_progress
```

低基数 metrics。

---

# 389. No Key-As-Metric-Label

永远禁止。

---

# 390. Idempotency Response Metrics

不记录 response body。

---

# 391. Observability Baseline

M1至少：

```text
requestId/correlationId logs
module architecture test
DB operation names
idempotency counters
```

---

# 392. No Sensitive MDC

MDC只放：

```text
requestId
correlationId
```

Actor以后接入时按12A安全规则。

---

# 393. API Test Controller

如果为测试 error/idempotency创建：

必须放：

```text
test source
```

---

# 394. No `/test/**` Production Endpoint

---

# 395. Flyway Test Database

使用：

```text
ephemeral PostgreSQL Testcontainers
```

---

# 396. jOOQ Generation Database

可复用 build期间 ephemeral container。

---

# 397. Maven Lifecycle

必须避免：

```text
every unit test starts separate codegen DB
```

导致过慢。

设计合理 lifecycle：

```text
generate-sources
test
verify
```

---

# 398. Build Performance

M1正确性优先，但 verify不能因错误配置无限慢。

记录 baseline时间即可。

---

# 399. Integration Test Split

可用 Maven Failsafe：

```text
*IT
```

若 M0已配置。

否则单一 test lifecycle也可，只要正式文档明确。

---

# 400. Recommended V1

```text
Surefire → unit/architecture/MVC
Failsafe → PostgreSQL integration
```

如果工程复杂度合理。

---

# 401. No Parallel DB Race

Integration tests并行时，使用独立 schema/container。

---

# 402. Testcontainers Reuse

CI不依赖 reuse。

---

# 403. Clock Test Isolation

Mutable test clock：

每测试独立实例。

不能 static global共享。

---

# 404. ObjectMapper Test Isolation

使用 production ObjectMapper配置。

不要测试另一个默认 mapper。

---

# 405. API Contract Test

可通过：

```text
MockMvc
```

验证 exact JSON shape。

---

# 406. Error Timestamp Determinism

用 FixedQspClock。

---

# 407. Request ID Determinism

测试可注入：

```text
RequestIdGenerator
```

如果需要 exact assertion。

---

# 408. Production Request ID Generator

使用：

```text
UUID
```

---

# 409. Request ID Generator Interface

可以技术抽象：

```text
RequestIdGenerator
```

便于测试。

不要成为 generic domain ID generator authority。

---

# 410. Correlation Incoming

如果已有合法 correlation header：

可以传播。

必须限制：

```text
length
character set
```

---

# 411. Correlation Header Injection

防：

```text
newline/log injection
```

---

# 412. Header Max Length

建议：

```text
128
```

---

# 413. Request ID Response

即使 error：

必须返回。

---

# 414. Idempotency Conflict Response

也必须带：

```text
requestId
correlationId
```

---

# 415. Idempotency Record Request ID

可记录 first request ID用于 audit-style diagnostics。

---

# 416. Audit ≠ Request Log

M1不建立 immutable business audit。

12A/M10正式实现。

---

# 417. Application Event Correlation

M1可准备 metadata carrier，但不强制所有 domain event依赖 RequestContext。

因为：

```text
scheduler/replay/system event
```

可能没有 HTTP request。

---

# 418. Event Context

未来应支持：

```text
SYSTEM
AUTOMATION
HTTP
```

来源。

M1不提前实现 Actor。

---

# 419. No HTTP Dependency In Domain Event

---

# 420. Docs Source Of Truth

M1生成的 backend docs是：

```text
implementation conventions
```

不覆盖正式 QSP specs。

---

# 421. AGENTS Update

M1实施后应补充：

```text
module internal rule
QspClock rule
BigDecimal/decimal string rule
Flyway/jOOQ rule
HTTP idempotency separation
```

---

# 422. PROJECT_STATUS Update

M1进行中：

```text
Current Milestone: M1
```

---

# 423. WORK-QUEUE Update

登记 W01–W07 / EXIT。

---

# 424. WORK-UNIT-LOG

每个 Batch完成后记录：

```text
verification
requirements
state
```

---

# 425. Risk Register

M1至少评估：

```text
jOOQ codegen reproducibility
migration ordering
idempotency stale IN_PROGRESS
decimal API compatibility
Spring Modulith boundary configuration
```

---

# 426. Known Deviations

如没有：

```text
No known deviations.
```

---

# 427. M1 Codex Stop Conditions

立即停止受影响 Batch，如果：

```text
QSP-01 module semantics conflict
Spring Modulith verification cannot express required boundary
Flyway history already has conflicting applied migration
jOOQ generation requires hidden local DB state
decimal API existing contract uses incompatible JSON number semantics
existing idempotency implementation uses Redis as authority
real business code already violates architecture at scale
```

必须报告，不得自行重写历史。

---

# 428. Q0 Stop Conditions

立即停止并标 blocker，如果发现：

```text
financial double/float authority already introduced
applied migration modified
SecretMaterial persisted/logged
external side effect inside DB transaction
generic idempotency retries ambiguous external action
```

---

# 429. M1 No Frontend Dependency

M1 backend基础不应要求 frontend存在才能 verify。

---

# 430. Frontend Impact

只有 API serialization/error contract可能需要 frontend未来适配。

M14再正式实现。

---

# 431. OpenAPI

如果 M0已有 OpenAPI依赖：

M1应生成基础 schema并测试。

如果没有：

不要求为了 M1额外引入。

QSP-12I后续可以正式加入 contract generation。

---

# 432. API Client Generation

不在 M1。

---

# 433. Redis

M1 HTTP idempotency明确：

```text
do not use Redis
```

---

# 434. PostgreSQL Availability

M1 integration verify需要 PostgreSQL Testcontainers。

如果 Docker不可用：

```text
ENVIRONMENT_FAILURE
```

不是 PASS。

---

# 435. Development Database

本地 Compose DB只用于 manual dev。

---

# 436. Database User

M1不要求 migration/app user分离。

M13再硬化。

---

# 437. Migration Transaction

PostgreSQL Flyway migration默认transactional。

需要非事务DDL未来单独注明。

---

# 438. Concurrent Migration

Production deployment治理 M13。

M1只做 local/test correctness。

---

# 439. jOOQ Dialect

固定：

```text
POSTGRES
```

---

# 440. SQL Portability

QSP不追求：

```text
database agnostic
```

不要为多DB抽象牺牲 PostgreSQL能力。

---

# 441. No MySQL/H2 Compatibility Layer

---

# 442. Exception Logging

Internal 5xx必须 log：

```text
requestId
correlationId
exception class
safe message
```

可有 stack trace在 server logs，但不得含 secret，且不返回客户端。

---

# 443. 4xx Logging

避免每个validation 400都 ERROR级别。

---

# 444. Idempotency Conflict Logging

可：

```text
WARN/INFO
```

按安全策略。

---

# 445. Structured Fields

尽量：

```text
errorCode
operationId
requestId
correlationId
```

---

# 446. No Raw Request Body Log

---

# 447. No Raw Response Body Log

尤其 idempotency snapshot。

---

# 448. Transaction ID

不需要暴露 PostgreSQL xid。

---

# 449. Revision Semantics

Future resource revision：

```text
resource state revision
```

不是：

```text
DB transaction ID
```

---

# 450. Initial Revision

建议：

```text
0
```

或：

```text
1
```

项目需统一。

推荐：

```text
0 on creation
increment on mutation
```

但真正 aggregate可由具体 spec决定。

M1 primitive不要强迫所有表。

---

# 451. Revision Type

Java：

```text
long
```

SQL：

```text
BIGINT
```

---

# 452. Overflow

实践不可达，但 parser拒绝 negative。

---

# 453. Cursor Signature

如果 cursor未签名，至少：

```text
strict decode/validation
```

客户端篡改只产生：

```text
400
```

不能 SQL injection。

---

# 454. Cursor SQL Binding

所有值通过 jOOQ bind。

---

# 455. No Cursor Raw SQL

---

# 456. Cursor Version

包括：

```text
v1
```

方便升级。

---

# 457. Cursor Sort Stability

必须使用：

```text
deterministic tie-breaker
```

例如：

```text
created_at + id
```

未来具体 API定义。

---

# 458. Cursor Common Type

可以：

```text
CursorToken
```

但 payload由各查询明确 typed。

---

# 459. No Universal `Map<String,Object>` Cursor

---

# 460. API Validation Order

建议：

```text
transport parse
→ DTO validation
→ idempotency fingerprint/claim
→ application/domain validation
```

但对于 idempotency，需确保同一 invalid request是否也重放一致。

---

# 461. Invalid Shape

如果 JSON本身无效：

不创建 idempotency record。

---

# 462. DTO Validation Failure

可不创建 idempotency record，因为 command未进入执行。

---

# 463. Domain Rejection

如果已经通过 idempotency executor：

可作为 terminal response snapshot。

---

# 464. Authentication

未来：

```text
auth before idempotency claim
```

避免未授权用户污染 key space。

M10接入。

---

# 465. Authorization Change

因此 401/403默认不做 durable replay。

---

# 466. Rate Limit

M1不实现。

未来 rate limit通常：

```text
before expensive command
```

但不破坏 same-key replay语义。

---

# 467. HTTP Idempotency Observability

至少 metric：

```text
qsp_http_idempotency_claim_total
qsp_http_idempotency_replay_total
qsp_http_idempotency_conflict_total
qsp_http_idempotency_in_progress_total
```

命名可按项目 Micrometer规范。

---

# 468. Metric Labels

只允许低基数：

```text
operation
state
executionClass
```

---

# 469. No Idempotency Key Label

---

# 470. DB Cleanup Query

Repository可提供：

```text
findExpired
deleteExpiredCompleted
```

但不 schedule。

---

# 471. Do Not Delete IN_PROGRESS Blindly

过期 `IN_PROGRESS`：

要先按 execution class判断。

---

# 472. Technical Table Retention

M13/12F正式治理。

---

# 473. M1 Performance

不做深度 benchmark，但 idempotency concurrency test必须验证：

```text
no table-level broad lock
```

至少通过并发不同 key不互相阻塞明显。

---

# 474. Different Keys

并发不同 key应可独立执行。

---

# 475. Same Key

只有一个 owner。

---

# 476. Deadlock

测试合理并发。

如果发生：

修 schema/locking，不靠无限 retry。

---

# 477. DB Retry

M1不建立 generic DB retry。

---

# 478. Serialization Fingerprint

必须使用同一 API ObjectMapper或专用 canonical mapper。

---

# 479. Canonical Mapper

不得启用：

```text
pretty print
unstable locale
unstable timezone
```

影响 fingerprint。

---

# 480. Decimal Fingerprint

因为 Decimal是 string，客户端：

```json
"1.0"
```

与：

```json
"1.00"
```

是否同 request？

M1推荐：

```text
typed DTO parse to BigDecimal
→ canonical decimal representation for fingerprint
```

使数值相等时可规范一致，前提业务 scale不重要。

但若某字段 scale有业务语义，DTO canonicalizer可覆盖。

---

# 481. General Fingerprint Rule

Fingerprint基于：

```text
semantic typed command
```

优于 raw bytes。

---

# 482. Missing vs Null

如果 DTO语义不同：

fingerprint必须保留差异。

---

# 483. List Order

如果 command中列表顺序有语义：

保留。

如果没有：

具体 DTO canonicalizer负责排序。

不要 generic乱排。

---

# 484. Idempotency Testing Utility

可以建立：

```text
FakeAtomicCommand
```

仅 test scope。

---

# 485. Idempotency Executor API

示例方向：

```java
<T> T execute(
    HttpIdempotencyCommand<T> command,
    Supplier<T> action
)
```

但不要依赖 Java generic序列化 magic过度。

---

# 486. Preferred Explicit Model

例如：

```text
IdempotencyDescriptor
operationId
key
requestHash
executionClass
responseCodec
```

加 explicit action。

Codex可根据实际框架实现，只要语义满足。

---

# 487. No Annotation-Only Hidden Semantics

如果 annotation使用，代码 review仍必须看得到：

```text
executionClass
operationId
```

---

# 488. Request Body Capture

不要 servlet filter无界缓存所有 body。

---

# 489. Typed Command Fingerprint

在 controller解析 DTO后生成。

---

# 490. Error Before Controller

例如 malformed JSON：

由 global handler处理，无 idempotency record。

---

# 491. HTTP Idempotency and Transaction

LOCAL_ATOMIC必须有 integration test模拟：

```text
DB mutation committed
HTTP response not delivered
retry same key
```

可以通过直接调用 executor/adapter模拟。

---

# 492. M1 No Real Mutation Endpoint

因此使用 test-only fixture证明机制。

---

# 493. Documentation Example

`HTTP-IDEMPOTENCY.md` 必须含：

```text
client sends key K
server executes once
network response lost
client retries K
server returns stored result
```

以及：

```text
same K + different command
→ conflict
```

和：

```text
external ambiguous
→ generic layer must not resubmit
```

---

# 494. M1 Milestone Evidence

开发 evidence至少：

```text
architecture test report
time/decimal unit tests
PostgreSQL migration/jOOQ integration test
MockMvc API contract tests
idempotency concurrency test
full mvnw verify
```

不是 Release Evidence Pack。

---

# 495. M1 Exit Review Checklist

```text
[ ] M0 still green
[ ] module list correct
[ ] api/application/domain/internal structure correct
[ ] Spring Modulith verify passes
[ ] no module cycles
[ ] internal access blocked
[ ] QspClock implemented
[ ] direct clock rule documented/tested
[ ] Instant/UTC canonical
[ ] BigDecimal/NUMERIC policy documented
[ ] decimal JSON string serializer active
[ ] high precision tests pass
[ ] Flyway authority active
[ ] jOOQ generation deterministic
[ ] no JPA business persistence
[ ] PostgreSQL Testcontainers pass
[ ] transaction conventions documented
[ ] no network-in-transaction pattern
[ ] requestId/correlationId active
[ ] canonical error envelope active
[ ] MDC cleanup tested
[ ] cursor/revision primitives active
[ ] HTTP idempotency persisted in PostgreSQL
[ ] same-key replay works
[ ] same-key/different-payload conflicts
[ ] concurrent same-key executes once
[ ] external ambiguous generic retry blocked
[ ] no SecretMaterial persisted
[ ] no business capability accidentally implemented
[ ] docs updated
[ ] PROJECT_STATUS updated
[ ] WORK-UNIT-LOG updated
[ ] mvnw verify passed
```

---

# 496. Required Implementation Documentation

M1完成应至少存在：

```text
docs/backend/MODULE-BOUNDARIES.md
docs/backend/TIME-CONVENTIONS.md
docs/backend/DECIMAL-CONVENTIONS.md
docs/backend/PERSISTENCE-CONVENTIONS.md
docs/backend/API-FOUNDATION.md
docs/backend/HTTP-IDEMPOTENCY.md
```

如已有同义文件：

```text
update existing
```

不要重复创建近义文档。

---

# 497. AGENTS Additions

至少增加：

```text
Only module api packages are cross-module public.
Never import another module's internal package.
Use QspClock; do not use direct wall-clock calls in business code.
Use Instant/UTC for canonical timestamps.
Use BigDecimal/NUMERIC for financial values.
Serialize API decimals as strings.
Use Flyway for schema evolution.
Do not hand-edit jOOQ generated sources.
Do not use jOOQ in domain/controller layers.
Do not span DB transactions across network calls.
HTTP idempotency uses PostgreSQL and is not Exchange/Fill/Job idempotency.
```

---

# 498. PROJECT_STATUS After Exit

Codex准备完成时：

```text
Current Milestone: M1
State: READY_FOR_REVIEW
Current Work Unit: M1-EXIT
Current Batch: M1-EXIT-B01
```

下一步：

```text
M2 Market Data Foundation
```

---

# 499. Acceptance Criteria

M1 必须全部满足：

1. 所有正式业务 module roots已建立。
2. `api/application/domain/internal`结构已建立。
3. Spring Modulith可以发现模块。
4. Spring Modulith verification通过。
5. module cycle会失败。
6. cross-module internal import会失败。
7. common不能依赖业务 module。
8. domain不能依赖 servlet/web。
9. domain不能依赖 jOOQ。
10. Controller不能直接绕过 application进入另一个module repository。
11. module boundaries文档存在。
12. QspClock interface存在。
13. production clock使用UTC。
14. deterministic test clock存在。
15. canonical timestamp使用Instant。
16. LocalDateTime不是canonical event time。
17. business time不得直接使用Instant.now。
18. business time不得直接System.currentTimeMillis。
19. timezone independence测试通过。
20. BigDecimal是precision/financial Java baseline。
21. NUMERIC是precision/financial SQL baseline。
22. double/float不作为financial authority。
23. API BigDecimal序列化为string。
24. API BigDecimal不输出scientific notation。
25. high precision round-trip通过。
26. invalid decimal拒绝。
27. 不存在全局setScale(8)之类预设。
28. decimal conventions文档存在。
29. Flyway migration目录固定。
30. migration naming固定。
31. applied migration immutable规则明确。
32. schema reset不是升级路径。
33. PostgreSQL Testcontainers migration通过。
34. Flyway validate通过。
35. jOOQ配置存在。
36. jOOQ generation不依赖手工localhost DB。
37. generated code不手改。
38. jOOQ record不是domain entity。
39. DSLContext不进入domain/controller。
40. JPA/Hibernate未成为平行business persistence。
41. application layer控制transaction。
42. repository不随意REQUIRES_NEW。
43. network不得位于DB transaction中。
44. PostgreSQL timezone/Instant mapping明确。
45. TIMESTAMPTZ作为canonical instant SQL类型。
46. SQL naming convention明确。
47. UUID SQL type使用PostgreSQL UUID。
48. JSONB不作为generic domain escape hatch。
49. persistence conventions文档存在。
50. API prefix固定`/api/v1`。
51. API使用DTO。
52. requestId每请求存在。
53. correlationId与requestId区分。
54. response包含request/correlation ID。
55. header输入有长度/格式约束。
56. MDC在请求后清理。
57. Authorization/Cookie不记录。
58. canonical error envelope存在。
59. machine errorCode稳定。
60. human message不作为机器逻辑。
61. stack trace不返回客户端。
62. raw SQL不返回客户端。
63. validation details bounded。
64. sensitive rejected value不回显。
65. cursor opaque。
66. invalid cursor返回typed error。
67. cursor含version。
68. cursor支持stable tie-breaker。
69. offset不是默认pagination模式。
70. revision primitive存在。
71. revision与requestId不混淆。
72. HTTP Idempotency使用PostgreSQL。
73. HTTP Idempotency不使用Redis authority。
74. Idempotency-Key有长度/格式限制。
75. operationId由服务端定义。
76. `(operation_id,idempotency_key)`唯一。
77. requestHash使用SHA-256或等价强hash。
78. fingerprint canonical。
79. fingerprint不含Authorization/Cookie/requestId。
80. SecretMaterial不持久化。
81. same key + same request重放。
82. same key + different request冲突。
83. concurrent same key只执行一次。
84. different keys可独立执行。
85. terminal response snapshot bounded。
86. stable terminal response可重放。
87. random infrastructure 5xx不被永久缓存为业务结果。
88. 401/403默认不持久化为业务idempotent结果。
89. stale IN_PROGRESS有明确策略。
90. LOCAL_ATOMIC可安全处理。
91. DOMAIN_RECOVERABLE contract已定义。
92. EXTERNAL_AMBIGUOUS contract已定义。
93. EXTERNAL_AMBIGUOUS禁止generic retry。
94. HTTP idempotency ≠ Exchange idempotency。
95. HTTP idempotency ≠ Fill idempotency。
96. HTTP idempotency ≠ Job idempotency。
97. HTTP idempotency ≠ Domain idempotency。
98. 没有Universal Idempotency Service。
99. idempotency metrics低基数。
100. key不作为metric label。
101. cleanup scheduler未被过早实现。
102. expired IN_PROGRESS不盲删。
103. API malformed JSON不创建idempotency record。
104. auth未来必须先于idempotency claim的规则已记录。
105. RequestContext不被冒充ActorContext。
106. M1未实现RBAC。
107. M1未实现business audit。
108. M1未实现Market。
109. M1未实现Strategy。
110. M1未实现Portfolio。
111. M1未实现Trading。
112. M1未实现Backtest。
113. M1未实现Live gateway。
114. M1未实现AI。
115. no Kafka。
116. no Kubernetes。
117. no microservices。
118. no generic workflow engine。
119. no generic repository base。
120. no generic entity base。
121. no arbitrary SQL endpoint。
122. Spring MVC保持单一server stack。
123. serialization禁用unsafe polymorphic default typing。
124. unknown request fields策略固定。
125. enum request严格。
126. null/missing semantics文档化。
127. test-only endpoints不进入production。
128. full architecture tests通过。
129. full time tests通过。
130. full decimal tests通过。
131. full migration/jOOQ tests通过。
132. full API contract tests通过。
133. full idempotency tests通过。
134. `./mvnw verify`通过。
135. M0 regression仍通过。
136. docs更新完成。
137. AGENTS更新完成。
138. PROJECT_STATUS更新完成。
139. WORK-QUEUE更新完成。
140. WORK-UNIT-LOG更新完成。
141. Risk Register评估完成。
142. Known Deviations显式。
143. QSP-15D requirements登记完成。
144. 未执行验证标NOT RUN。
145. 无Q0被silent defer。
146. Codex只标READY_FOR_REVIEW。
147. 不自行标ACCEPTED。
148. M2只有在M1 review accepted后开始依赖这些基础。
149. no spec conflict hidden。
150. no destructive migration/history rewrite。

---

# 500. Final Constraint

M1 必须把 QSP 后端从：

```text
buildable application
```

变成：

```text
architecturally constrained application
```

正式模块边界必须：

```text
Module
→ Public API
→ Application
→ Domain
→ Internal
```

绝不：

```text
Any Module
→ Any Repository
```

Time 必须：

```text
QspClock
→ Instant
→ UTC
```

绝不：

```text
business code
→ system wall clock directly
```

Decimal 必须：

```text
BigDecimal
→ NUMERIC
→ JSON decimal string
```

绝不：

```text
double
→ JSON number
→ browser precision loss
```

Persistence 必须：

```text
Flyway
→ Migrated PostgreSQL Schema
→ jOOQ Generation
→ Internal Repository Adapter
→ Domain/Application
```

绝不：

```text
framework auto-DDL
→ hidden schema
```

也绝不：

```text
jOOQ Record
→ Domain Entity
```

Transaction 必须：

```text
Application Use Case
→ DB Transaction
→ Commit
```

外部网络 side effect必须在 transaction边界之外按后续正式 recovery规则处理。

API 必须：

```text
HTTP Request
→ RequestId / CorrelationId
→ Typed DTO
→ Application Use Case
→ Typed Result/Error
→ Canonical Response
```

绝不：

```text
Controller
→ raw repository / SQL
```

HTTP Idempotency 必须：

```text
OperationId
+ Idempotency-Key
+ Canonical Request Hash
→ PostgreSQL Claim
→ Local Atomic Mutation
→ Stored Terminal Response
→ Safe Replay
```

但必须永远保持：

```text
HTTP Idempotency
≠ Exchange Idempotency
≠ Fill Idempotency
≠ Job Idempotency
≠ Domain Idempotency
```

尤其：

```text
EXTERNAL_AMBIGUOUS
→ Generic Retry FORBIDDEN
```

必须始终成立：

```text
QspClock
= canonical injectable business time source

Decimal String
= API-safe exact decimal representation

Flyway
= schema evolution authority

jOOQ
= PostgreSQL SQL access model, not domain model

RequestContext
= transport/correlation context, not Actor authority

HttpIdempotencyRecord
= transport retry memory for one HTTP logical action

M1
= shared architectural/persistence foundation that all later QSP capabilities must reuse rather than reinvent
```

只有当后续 Codex 在实现 Market、Strategy、Trading 时，可以直接回答：

```text
我应该把跨模块contract放在哪里？
为什么不能import另一个模块internal？
业务时间从哪里取得？
为什么不能直接Instant.now()？
金融Decimal为什么必须BigDecimal并以string过API？
Schema为什么只能通过Flyway演进？
jOOQ为什么不能进入domain？
Transaction应该在哪里开始和结束？
为什么不能在DB transaction里调Exchange？
API错误应该长什么样？
requestId和correlationId有什么区别？
分页为什么默认是opaque cursor？
HTTP重试为什么必须复用Idempotency-Key？
为什么HTTP idempotency不能替代Exchange UNKNOWN recovery？
```

M1 才真正达到了可以让 M2 Market Data Foundation 安全开始实施的成熟度。
