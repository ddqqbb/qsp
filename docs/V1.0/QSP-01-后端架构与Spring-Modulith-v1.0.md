# QSP-01 后端架构与 Spring Modulith v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Repository**: `qsp`  
> **Backend**: `unx`  
> **Java Root Package**: `com.qsp`  
> **Architecture**: Modular Monolith  
> **Framework**: Spring Boot 4.1.1 + Spring Modulith 2.1.1  
> **Prerequisite**: `QSP-00-开发总基线-v1.0.md`  
> **Document Type**: Codex Development Specification

---

# 1. Objective

本文件定义 QSP 后端工程的架构骨架、Spring Modulith 模块组织方式、模块依赖规则、事务边界、事件边界和基础设施集成原则。

本阶段的目标不是实现 Market、Strategy、Trading 等完整业务，而是确保后续 Codex 在持续增加业务代码时不会逐渐退化成：

```text
Controller
→ Service
→ Repository
→ Everything Depends On Everything
```

完成本规格后，`unx` 应具备：

- 可启动的 Spring Boot 应用；
- 清晰的 Modular Monolith 包结构；
- Spring Modulith 模块识别能力；
- 明确的公开 API 与私有实现边界；
- Flyway / jOOQ / PostgreSQL / Redis 基础接入；
- QspClock 时间抽象；
- 统一基础错误模型；
- Actuator / Micrometer 基础能力；
- 模块架构验证测试；
- Testcontainers 集成测试基线；
- 为后续业务模块留出稳定扩展空间。

---

# 2. Scope

本规格包含：

```text
unx Maven project baseline
Spring Boot application bootstrap
Spring Modulith configuration
Module package skeleton
Module dependency rules
Named Interface strategy
Application / Domain / Infrastructure boundaries
Transaction conventions
Application Event conventions
Flyway baseline
jOOQ baseline
PostgreSQL baseline
Redis baseline
QspClock baseline
Exception baseline
Observability baseline
Architecture tests
Testcontainers baseline
```

---

# 3. Non-Goals

本规格不实现：

```text
Binance WebSocket
Binance REST market client
MarketKline business logic
Indicator calculation
Signal calculation
Strategy Runtime business rules
Paper Trading
Live Trading
Backtest
AI Integration
Frontend
Full database schema
```

这些能力由后续规格实现。

本阶段不得为了“先准备好”而创建大量空业务类。

允许创建模块骨架，但不要给每个模块提前生成：

```text
XxxController
XxxService
XxxRepository
XxxManager
```

除非当前规格确实需要。

---

# 4. Maven Project

后端目录：

```text
qsp/unx/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       └── java/
└── ...
```

Artifact 建议：

```xml
<groupId>com.qsp</groupId>
<artifactId>unx</artifactId>
<name>QSP Backend</name>
```

Java：

```text
25
```

编码：

```text
UTF-8
```

禁止建立：

```text
unx-market
unx-strategy
unx-trading
```

等多个 Maven 子模块。

QSP 当前使用：

> 单 Spring Boot Application + Spring Modulith 逻辑模块。

---

# 5. Required Backend Dependencies

`pom.xml` 至少应具备与后续开发相匹配的依赖类别。

核心：

```text
Spring Boot Web
Spring Validation
Spring Actuator
Spring Modulith
Spring JDBC
jOOQ
Flyway
PostgreSQL Driver
Redis
Micrometer
JUnit 5
Spring Boot Test
Spring Modulith Test
Testcontainers
Testcontainers PostgreSQL
```

Spring AI 可以在总版本管理中保留，但如果当前没有 AI 代码，不需要为了证明依赖存在而创建 AI Bean。

原则：

> Dependency 可以为近期确定需求准备，但不应为了依赖存在而提前实现空功能。

版本必须遵循 `QSP-00` 确定的技术基线。

Codex 不得擅自升级主要版本。

---

# 6. Application Bootstrap

主类固定：

```java
package com.qsp;

@SpringBootApplication
public class QspApplication {

    public static void main(String[] args) {
        SpringApplication.run(QspApplication.class, args);
    }
}
```

文件：

```text
unx/src/main/java/com/qsp/QspApplication.java
```

主类不得包含：

- Market 初始化业务；
- Binance 连接逻辑；
- Strategy 初始化；
- 数据修复；
- 下单逻辑。

Application Bootstrap 只负责启动 Spring Application。

---

# 7. Top-Level Package Structure

目标结构：

```text
com.qsp
├── account
├── ai
├── backtest
├── common
├── evolution
├── experiment
├── infrastructure
├── market
├── portfolio
├── research
├── shadow
├── strategy
└── trading
```

业务模块：

```text
account
ai
backtest
evolution
experiment
market
portfolio
research
shadow
strategy
trading
```

技术支持：

```text
common
infrastructure
```

不要增加无明确职责的：

```text
service
repository
util
helper
manager
model
```

作为全局一级包。

---

# 8. Business Module Internal Structure

每个业务模块采用：

```text
com.qsp.<module>/
├── api/
├── application/
├── domain/
└── internal/
```

示例：

```text
com.qsp.market
├── api
├── application
├── domain
└── internal
```

不是所有目录都必须提前放空类。

后续业务出现时再创建实际内容。

---

# 9. API Package

`api` 是模块对外公开契约。

允许：

```text
Command
Query
Request DTO
Response DTO
Facade Interface
Public Read Interface
Published Application Event
Public Value DTO
```

例如未来：

```text
com.qsp.market.api.MarketQueryService
com.qsp.market.api.KlineClosedEvent
```

禁止在 `api` 暴露：

```text
Jooq Record
Database Entity
Redis Object
Binance DTO
Internal Repository
Internal Adapter
```

API 必须表达 QSP 业务语义，而不是基础设施语义。

---

# 10. Application Package

`application` 负责 Use Case。

职责：

```text
Orchestration
Transaction Boundary
Calling Domain Logic
Calling Public Ports
Publishing Application Events
Mapping API Input to Domain Input
```

Application Service 可以依赖：

```text
Own Domain
Own Internal Port Interface where appropriate
Other Module Public API
```

Application Service 不应包含大量核心计算规则。

例如：

```text
calculateNetProfit()
evaluateTrailingStop()
transitionPositionState()
```

这类规则应进入 Domain。

---

# 11. Domain Package

`domain` 是业务核心。

允许：

```text
Aggregate
Entity
Value Object
Domain Service
Domain Rule
Domain Event
Domain Exception
```

Domain 必须保持 framework-light。

禁止 Domain 直接依赖：

```text
Spring Web
Controller
RedisTemplate
DSLContext
Jooq Record
Binance Client
HTTP Client
Spring AI Client
```

Domain 对时间有需求时，通过明确输入或 QSP 定义的时间抽象，而不是直接读取系统时间。

Domain 对金融计算使用：

```text
BigDecimal
```

---

# 12. Internal Package

`internal` 保存模块私有实现。

例如：

```text
com.qsp.market.internal.persistence
com.qsp.market.internal.binance
com.qsp.market.internal.config
```

允许：

```text
Repository Implementation
jOOQ Adapter
Redis Adapter
Binance Adapter
Framework Configuration
Persistence Mapper
Private Event Handler
```

其他业务模块禁止 import：

```text
com.qsp.market.internal.*
```

Spring Modulith Architecture Test 必须帮助发现这种违规。

---

# 13. Common Package

`common` 必须保持极小。

只允许真正跨领域、无业务归属的稳定基础类型，例如：

```text
QspClock contract
Money-independent numeric helper where truly generic
Correlation ID support
Generic error envelope
```

禁止把无法决定归属的代码全部扔进：

```text
common
```

尤其禁止形成：

```text
common.service
common.repository
common.domain
common.util
```

大杂烩。

判断规则：

> 如果一个类型明显属于 Market、Strategy、Trading 或 Portfolio，就放回对应模块。

---

# 14. Infrastructure Package

`infrastructure` 用于真正跨模块的技术设施，例如：

```text
Clock implementation
Global JSON configuration
Observability configuration
Global exception HTTP mapping
Database technical configuration
Redis technical configuration
```

模块专属基础设施应留在模块自己的 `internal`。

例如：

```text
BinanceMarketWebSocketClient
```

属于：

```text
market.internal
```

而不是全局：

```text
infrastructure.binance
```

因为它是 Market 能力的一部分。

未来真实订单 Binance Adapter 则属于：

```text
trading.internal
```

不要因为二者都使用 Binance 就强行放到一个巨型 Binance Service 中。

---

# 15. Spring Modulith Module Detection

QSP 应使用 Spring Modulith 对业务模块进行识别和验证。

测试中应能够：

```java
ApplicationModules.of(QspApplication.class)
```

并执行：

```java
modules.verify();
```

目标：

- 检查循环依赖；
- 检查非法模块访问；
- 固化模块边界。

如 Spring Modulith 当前版本要求额外 package metadata 或 annotation，应按官方支持方式配置。

不要自己重新实现一套模块扫描器。

---

# 16. Named Interfaces

跨模块真正需要访问的包，应通过 Spring Modulith Named Interface 明确公开。

推荐公开：

```text
api
```

不要公开整个模块根包。

概念目标：

```text
market::api
strategy::api
trading::api
```

后续模块依赖应尽量只指向这些公开接口。

如果 Spring Modulith 需要 `package-info.java` 声明 Named Interface，则使用：

```java
@NamedInterface("api")
package com.qsp.market.api;
```

实际 annotation import 按当前 Spring Modulith 版本正确实现。

---

# 17. Module Dependency Direction

当前不强制把所有模块形成一条 Java compile-time 链。

业务逻辑方向大致为：

```text
market
  ↓ event
strategy
  ↓ decision
trading
  ↓ execution event
portfolio
  ↓ result
research
```

但很多连接应通过 Event，而不是直接同步依赖。

核心原则：

```text
Market does not depend on Strategy.
Strategy does not depend on Trading internals.
Trading does not depend on Strategy internals.
Portfolio does not access Trading persistence directly.
Research reads through public APIs / research projections.
```

禁止：

```text
market → strategy → trading → market
```

形成循环依赖。

---

# 18. Synchronous Call vs Event

使用同步 Public API 的场景：

- 当前 Use Case 必须立即得到结果；
- 查询另一个模块的公开状态；
- 必须在当前控制流中验证前置条件。

使用 Event 的场景：

- 一个已经完成的业务事实需要通知下游；
- 下游失败不应该反向修改已完成事实；
- 需要降低模块耦合。

例如：

```text
Closed Kline persisted
→ KlineClosedEvent
```

比：

```text
MarketService directly calls StrategyService
```

更符合 QSP 边界。

---

# 19. Event Naming

事件名称使用已经发生的事实，优先过去式语义：

```text
KlineClosedEvent
StrategyDecisionCreatedEvent
OrderFilledEvent
PositionSettledEvent
TradeCompletedEvent
```

不要使用模糊：

```text
ProcessKlineEvent
HandleTradeEvent
DoStrategyEvent
```

Command 与 Event 必须区分：

```text
Command = 希望系统做什么
Event   = 已经发生了什么
```

---

# 20. Event Payload

跨模块 Event 必须保持最小且稳定。

事件中优先携带：

```text
businessId
occurredAt
correlationId
minimal immutable facts
```

不要把整个 Aggregate 塞进 Event。

例如未来 `KlineClosedEvent` 可以包含：

```text
symbol
interval
openTime
closeTime
```

下游如需完整 MarketKline，可通过 Market Public Query 获取或读取明确的 Snapshot。

具体字段由 Market 规格确定。

---

# 21. Transaction Boundary

事务主要由 Application 层控制。

推荐：

```text
Controller
→ Application Service (@Transactional)
→ Domain
→ Repository
```

不要：

- Controller 开事务；
- Domain Entity 开事务；
- 到处嵌套 `REQUIRES_NEW`；
- 用事务掩盖错误的模块边界。

一个 Use Case 应有清晰的事务边界。

---

# 22. Event and Transaction Commit

关键业务事件应遵守：

```text
Persist Business Fact
→ Commit Transaction
→ Downstream Processing
```

不能：

```text
Publish KlineClosedEvent
→ downstream starts trading
→ Kline persistence later fails
```

Spring Modulith Event Publication / Transactional Event 能力应作为后续可靠事件处理基础。

本规格建立机制，不要求当前创建所有业务 Event。

---

# 23. Event Consumer Idempotency

Event Consumer 必须假设：

> 同一个 Event 可能被处理多次。

因此后续 Consumer 不得依赖：

```text
"Spring 只会调用我一次"
```

关键业务操作必须有稳定业务键。

尤其：

```text
Kline processing
Strategy evaluation
Trading intent
Order submission
Fill processing
```

后续规格会定义具体 Idempotency Key。

---

# 24. Repository Pattern

Domain 不直接依赖 jOOQ。

推荐在模块内部定义业务所需 Repository Contract。

例如概念上：

```java
public interface PositionRepository {
    Optional<Position> findById(PositionId id);
    void save(Position position);
}
```

实现：

```text
trading.internal.persistence.JooqPositionRepository
```

Repository Contract 放置位置根据模块可见性决定，但不得为了形式机械创建 Repository。

只在确实存在持久化 Use Case 时创建。

---

# 25. jOOQ Baseline

jOOQ 用于：

- 类型安全 SQL；
- Query；
- Persistence Adapter；
- Reporting Query。

禁止：

- Controller 直接使用 `DSLContext`；
- Domain 直接使用 `DSLContext`；
- 跨模块直接查询另一个模块私有表来绕过 API。

jOOQ Generated Classes 属于 persistence/infrastructure concern。

不要让 Generated Record 泄漏到 Domain 或 Public API。

---

# 26. Flyway Baseline

数据库 Schema 统一由 Flyway 管理。

资源目录建议：

```text
unx/src/main/resources/db/migration/
```

Migration 命名保持一致，例如：

```text
V001__baseline.sql
V002__market_kline.sql
```

具体编号策略一旦项目已经存在则延续已有规则，不得随意重置。

规则：

1. 已执行的 migration 不修改。
2. Schema 修改新增 migration。
3. Migration 必须可以从空数据库顺序执行。
4. 测试环境必须实际运行 Flyway。

---

# 27. Database Ownership

虽然 V1 使用同一个 PostgreSQL Database，但表应有明确逻辑 Owner。

例如：

```text
market_kline        → market
strategy_version    → strategy
position            → trading
portfolio_snapshot  → portfolio
```

其他模块不得因为数据库就在同一个实例中，就直接随意 JOIN / UPDATE 私有业务表。

跨模块查询优先：

```text
Public Query API
Read Projection
Explicit Research Query
```

后续如确实需要跨域研究型 SQL，应在 Research 规格中显式设计，而不是偷偷绕过模块边界。

---

# 28. PostgreSQL Configuration

配置使用 Spring Externalized Configuration。

禁止把：

```text
host
username
password
```

硬编码进 Java。

本地配置可通过：

```text
application-local.yml
environment variables
Docker Compose environment
```

组合实现。

敏感值不得提交真实凭证。

---

# 29. Redis Baseline

Redis 是 runtime support，不是业务事实数据库。

Redis 技术配置可以放：

```text
com.qsp.infrastructure.redis
```

具体模块的 Cache Adapter 留在：

```text
<module>.internal
```

例如：

```text
market.internal.cache
```

后续 Redis Key 必须：

- 有明确 namespace；
- 有 TTL 时明确 TTL；
- 可以从 PostgreSQL / Exchange 事实重建。

---

# 30. QspClock

建立统一时间抽象。

建议 contract：

```java
package com.qsp.common.time;

public interface QspClock {
    Instant now();
}
```

生产实现：

```java
package com.qsp.infrastructure.time;

@Component
public final class SystemQspClock implements QspClock {
    @Override
    public Instant now() {
        return Instant.now();
    }
}
```

后续：

```text
ReplayQspClock
FixedQspClock
```

可分别用于 Backtest 和 Test。

核心业务类不得绕过 QspClock 自行读取系统时间。

---

# 31. Clock Boundary Clarification

不是所有时间字段都必须由 `QspClock.now()` 生成。

例如：

```text
Binance Kline openTime
Binance Fill executedAt
```

属于外部业务事实，应使用 Exchange 提供的时间。

`QspClock` 用于：

```text
system-created timestamp
decision timestamp
application operation time
simulation time
```

必须区分：

```text
Event Time
Processing Time
```

这是后续 Replay 正确性的基础。

---

# 32. JSON Baseline

系统需要存储部分扩展数据，例如：

```text
Decision Evidence
Indicator Parameters
Signal Component Scores
```

可以使用 PostgreSQL JSONB。

但禁止所有领域对象都退化成 JSON。

原则：

- 需要查询、约束、关联的重要字段 → 正式列；
- 可扩展但结构相对松散的 Evidence / Parameters → JSONB；
- Java 侧尽量使用明确 DTO / Value Object 映射，而不是到处传裸 `Map<String, Object>`。

---

# 33. BigDecimal Baseline

后端必须统一金融精度规则。

禁止：

```java
double price;
float profitRate;
```

允许：

```java
BigDecimal price;
BigDecimal quantity;
BigDecimal fee;
BigDecimal profitRate;
```

比较使用：

```java
value.compareTo(other)
```

而不是依赖 `equals()` 判断数值大小。

除法必须指定：

```text
scale
rounding mode
```

后续各 Domain 可以定义自己的 precision policy。

---

# 34. ID Strategy

业务实体 ID 应使用稳定、不可依赖数据库排序语义的 ID。

V1 推荐：

```text
UUID
```

Java 使用：

```java
UUID
```

数据库使用 PostgreSQL：

```text
uuid
```

Exchange ID 单独保存。

例如：

```text
order_id          = QSP UUID
exchange_order_id = Binance ID
```

不得把 Exchange Order ID 当 QSP 全局主键。

---

# 35. Error Model

建立统一基础错误响应，但业务异常归属各 Domain。

建议 HTTP Error Envelope：

```text
timestamp
code
message
correlationId
details
```

示例：

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "correlationId": "...",
  "details": []
}
```

不要向 API 用户暴露：

```text
SQL
Stack Trace
Database Password
Internal Class Details
```

---

# 36. Exception Categories

至少区分概念：

```text
Validation Error
Domain Rule Violation
Not Found
Conflict
Infrastructure Failure
Exchange Failure
Temporary Failure
```

禁止：

```java
catch (Exception e) {
    return null;
}
```

或：

```java
catch (Exception e) {
    log.warn(...);
}
```

然后假装成功。

---

# 37. Global Exception Mapping

HTTP 层可在：

```text
com.qsp.infrastructure.web
```

建立统一：

```text
@RestControllerAdvice
```

职责仅限：

```text
Exception
→ HTTP Status
→ Error Response
```

不得在 Global Exception Handler 中补偿业务事务或修改 Position。

---

# 38. Validation

API 输入使用：

```text
Jakarta Validation
```

例如：

```text
@NotNull
@NotBlank
@Positive
```

但业务规则不能全部依赖 Bean Validation。

例如：

```text
position state allows sell
profit threshold satisfied
```

属于 Domain / Application Business Rule。

---

# 39. Configuration Properties

技术配置优先使用：

```text
@ConfigurationProperties
```

而不是在大量类中散布：

```java
@Value("${...}")
```

配置对象应：

- 有明确 prefix；
- 支持 validation；
- 不包含业务行为；
- 不打印 secret。

例如未来：

```text
qsp.market.binance.*
qsp.trading.live.*
```

---

# 40. Environment Profiles

建议：

```text
local
test
paper
production
```

要求：

```text
local      → live trading disabled
test       → live trading disabled
paper      → live trading disabled
production → still disabled unless explicitly enabled
```

Production Profile 本身不代表自动允许真实交易。

真实交易必须另有明确 Safety Flag。

---

# 41. Secret Handling

禁止提交：

```text
Binance API Secret
AI API Key
Database Production Password
Private Token
```

本地开发使用：

```text
environment variable
ignored local env file
Docker secret-like injection
```

README 可以提供变量名称，但不能提供真实 secret。

---

# 42. Observability

启用：

```text
Spring Boot Actuator
Micrometer
```

本阶段至少确保：

```text
health
info
metrics infrastructure
```

可以工作。

后续模块增加自己的 Metric。

不要在本阶段虚构大量无数据来源的 Metric。

---

# 43. Correlation ID

HTTP Request 和关键后台链路应具备：

```text
correlationId
```

如果外部请求提供受支持的 correlation ID，可以按明确规则复用；否则生成。

后台 Event 传播时应保留 correlation context 或显式字段。

目标：

未来能够从：

```text
Kline
→ Decision
→ Order
→ Fill
→ Position
```

追踪同一链路。

实现方式保持简单，不引入分布式追踪平台作为 V1 强依赖。

---

# 44. Logging

使用结构化、参数化日志。

正确：

```java
log.info("Strategy decision created: decisionId={}, strategyVersionId={}",
        decisionId, strategyVersionId);
```

避免：

```java
System.out.println(...)
```

禁止打印 Secret。

不要在每根内部循环中无控制输出大量 INFO。

行情高频细节应合理使用 DEBUG / TRACE。

---

# 45. Health and Readiness

应用技术健康与业务交易 Ready 必须区分。

例如：

```text
Spring Application Health = UP
```

不代表：

```text
Market Ready = true
Trading Ready = true
```

未来业务 Readiness 应由 Market / Account / Trading 自己定义。

不要简单把：

```text
Actuator UP
```

当成允许交易的依据。

---

# 46. Testing Directory

测试结构应尽量对应生产模块：

```text
src/test/java/com/qsp/
├── architecture/
├── market/
├── strategy/
├── trading/
└── ...
```

本规格至少创建：

```text
Application Context Test
Modulith Architecture Test
Database Integration Baseline Test
Clock Test
```

不要生成大量空测试类。

---

# 47. Spring Modulith Architecture Test

至少建立类似：

```java
class ModularityTest {

    private final ApplicationModules modules =
        ApplicationModules.of(QspApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }
}
```

如果实际 Spring Modulith 2.1.1 API 有变化，以当前版本编译通过的官方 API 为准。

验收重点不是复制示例代码，而是：

> CI/Test 可以自动发现模块边界违规。

---

# 48. Module Documentation Test

如 Spring Modulith 支持生成 module documentation / diagrams，可以作为开发辅助，但不是本阶段必须产物。

不要为了生成漂亮图而增加复杂构建流程。

优先：

```text
verify architecture
```

而不是：

```text
generate documentation site
```

---

# 49. Testcontainers Baseline

涉及 PostgreSQL 的 Integration Test 必须优先使用 Testcontainers。

目标：

```text
Real PostgreSQL behavior
Real Flyway migration
Real jOOQ SQL
```

不要用 H2 模拟 PostgreSQL 作为主要 Integration Test 数据库。

原因：

QSP 会使用：

```text
NUMERIC
UUID
JSONB
TIMESTAMPTZ
PostgreSQL-specific behavior
```

H2 不能作为可靠等价替代。

---

# 50. Redis Integration Test

Redis 相关能力出现后使用 Testcontainers Redis 或项目确定的容器方案。

本阶段可以只建立基础配置和 smoke test。

不要让 Unit Test 必须启动 Redis。

---

# 51. Unit Test Rule

纯 Domain Test：

- 不启动 Spring；
- 不启动数据库；
- 不启动 Redis；
- 执行速度快；
- 使用固定输入。

例如未来：

```text
ProfitCalculationTest
SignalEdgeTest
PositionStateTest
```

必须保持为纯 Unit Test。

---

# 52. Integration Test Rule

只有测试：

```text
Persistence
Transaction
Event Publication
Infrastructure Adapter
```

时才启动 Spring / Container。

禁止所有测试都使用：

```text
@SpringBootTest
```

否则后续测试套件会越来越慢。

---

# 53. Package Dependency Rule

Codex 后续实现时，在新增 import 前应检查：

```text
Is this class in another module?
Is it public API?
Am I importing internal?
Will this create a cycle?
```

如果需要访问其他模块的内部对象：

> 优先设计 Public API，而不是放宽整个模块可见性。

---

# 54. No Generic Service Dump

禁止出现无明确领域边界的巨型：

```text
QspService
TradingPlatformService
CommonBusinessService
DataService
BinanceService
```

例如 Binance 相关能力应按业务用途拆开：

```text
Market Binance Adapter
Trading Binance Adapter
Account Binance Adapter
```

它们可以共享极少量纯技术 HTTP/WebSocket 支撑，但不能共享业务状态。

---

# 55. No Anemic Cross-Module Model

不要建立一个全局：

```text
com.qsp.model
```

然后所有模块共享：

```text
Order
Position
Kline
Strategy
```

领域对象必须有明确 Owner。

例如：

```text
MarketKline → market
Position    → trading
Portfolio   → portfolio
Strategy    → strategy
```

跨模块需要数据时使用 Public DTO / Snapshot。

---

# 56. Snapshot Boundary

跨模块读取复杂状态时，优先使用不可变 Snapshot。

例如：

```text
PortfolioContext
MarketSnapshot
IndicatorSnapshot
```

而不是让 Strategy Runtime 持有可变：

```text
Portfolio Aggregate
Market Repository
```

这对 Replay 和 Determinism 很重要。

---

# 57. Build Rules

Codex 每次完成后端规格至少运行：

```text
mvn test
```

如项目已有：

```text
mvn verify
```

并包含 Architecture / Integration 检查，则优先运行完整 verify。

不得只确认 IDE 无红线就宣称完成。

---

# 58. Formatting and Static Quality

遵循项目已有 Formatter / Checkstyle / Spotless 配置。

如果当前项目尚未引入，不要在本规格擅自增加复杂质量插件。

代码质量优先通过：

```text
clear naming
small cohesive classes
module boundary tests
unit tests
```

保证。

后续如需要统一 formatter，再单独决定。

---

# 59. Docker Compose Expectations

本阶段后端本地运行至少需要：

```text
PostgreSQL
Redis
```

Docker Compose 配置归：

```text
qsp/docker/
```

或项目已有约定位置。

要求：

- 有明确 volume；
- 有 health check；
- 使用环境变量；
- 不包含 production secret；
- 本地启动说明进入 README。

具体 Compose 总体规格可以随工程基线实现，不在业务模块重复定义。

---

# 60. Initial Flyway Baseline

如果数据库尚为空，本规格可以建立最小 baseline migration。

Baseline 只建立当前确实需要的技术结构。

不要一次性提前创建：

```text
30+ business tables
```

业务表应跟随对应模块规格增加。

如果项目已经存在 migration，则 Codex 必须先检查现状并延续，不得重新从 V001 开始覆盖。

---

# 61. PROJECT_STATUS.md

Repository 根目录维护：

```text
PROJECT_STATUS.md
```

建议只记录：

```text
Current phase
Completed specifications
Current specification
Known blockers
Important temporary decisions
```

不要把它变成第二份架构文档。

架构规则以 `docs` 规范为准。

---

# 62. AGENTS.md

根目录：

```text
AGENTS.md
```

用于给 Codex / coding agent 提供仓库级执行说明。

至少应指向：

```text
docs/QSP-00-开发总基线-v1.0.md
```

并要求 Agent：

```text
read current specification
respect module boundaries
run tests
do not enable live trading
```

不要把所有详细规格复制进 AGENTS.md。

---

# 63. Recommended Initial Files

本规格实现后，合理存在的基础文件包括：

```text
unx/pom.xml

unx/src/main/java/com/qsp/QspApplication.java

unx/src/main/java/com/qsp/common/time/QspClock.java
unx/src/main/java/com/qsp/infrastructure/time/SystemQspClock.java

unx/src/main/java/com/qsp/infrastructure/web/...
unx/src/main/java/com/qsp/infrastructure/config/...

unx/src/main/resources/application.yml
unx/src/main/resources/application-local.yml
unx/src/main/resources/application-test.yml
unx/src/main/resources/db/migration/...

unx/src/test/java/com/qsp/architecture/ModularityTest.java
unx/src/test/java/com/qsp/QspApplicationTest.java
```

业务模块 package metadata 可以按 Spring Modulith 需要创建。

不要为了“目录看起来完整”生成几十个空 Java 文件。

---

# 64. Implementation Tasks

Codex 应按以下任务执行。

## Task 1 — Inspect Existing Backend

检查：

```text
pom.xml
existing package structure
existing migrations
existing configuration
existing tests
```

如果已有正确实现，复用而不是重建。

## Task 2 — Align Maven Baseline

确保：

```text
Java 25
Spring Boot 4.1.1
Spring Modulith 2.1.1
required persistence/test dependencies
```

## Task 3 — Align Root Package

确保：

```text
com.qsp
```

以及：

```text
QspApplication
```

## Task 4 — Establish Module Packages

建立业务模块边界和必要 package metadata。

不要生成无业务内容的 Service/Repository。

## Task 5 — Configure Spring Modulith

确保模块可被识别并验证。

## Task 6 — Establish QspClock

实现：

```text
QspClock
SystemQspClock
```

并添加 Unit Test。

## Task 7 — Establish Persistence Baseline

配置：

```text
PostgreSQL
Flyway
jOOQ
```

## Task 8 — Establish Redis Baseline

完成连接配置，但不创建业务缓存。

## Task 9 — Establish Error/Web Baseline

建立最小统一 Error Envelope 和 Exception Mapping。

## Task 10 — Establish Observability

启用 Actuator / Micrometer 基础能力。

## Task 11 — Establish Testcontainers

PostgreSQL Integration Test 必须实际启动数据库并执行 migration。

## Task 12 — Architecture Verification

实现 Spring Modulith architecture test。

## Task 13 — Run Full Tests

运行 Maven test/verify，并修复当前规格引入的问题。

---

# 65. Test Requirements

本规格至少需要以下测试。

## 65.1 Context Test

验证 Spring Boot Application 可以启动。

## 65.2 Modularity Test

验证 Spring Modulith：

```text
no cycle
valid module access
```

## 65.3 QspClock Test

验证时间抽象工作正常。

## 65.4 PostgreSQL Integration Test

通过 Testcontainers 验证：

```text
connection
Flyway migration
jOOQ usable
```

## 65.5 Configuration Test

至少验证关键 configuration properties 可以绑定。

如本规格尚未存在业务 Redis 操作，不要求复杂 Redis 测试。

---

# 66. Acceptance Criteria

完成本规格后必须满足：

1. `unx` 可以使用 Java 25 正常编译。
2. Spring Boot 4.1.1 Application 可以启动。
3. 根包固定为 `com.qsp`。
4. 主类为 `com.qsp.QspApplication`。
5. Spring Modulith 能识别 QSP 业务模块。
6. `modules.verify()` 或当前版本等价验证通过。
7. 不存在业务模块循环依赖。
8. `api/application/domain/internal` 边界已经明确。
9. 其他模块不能合法依赖另一个模块 `internal`。
10. PostgreSQL 使用真实 Testcontainer 完成 Integration Test。
11. Flyway migration 在空测试数据库上可以执行。
12. jOOQ 可以正常连接/生成或使用当前 Schema。
13. Redis 基础配置存在但未承载关键业务事实。
14. `QspClock` 已建立。
15. 核心业务未来不需要直接依赖 `Instant.now()`。
16. 基础 Error Response 不泄漏 Stack Trace / Secret。
17. Actuator 基础健康检查可用。
18. Live Trading 没有因为本规格而被开启。
19. 没有提前创建大量无用业务表。
20. 没有提前创建大量空 Service / Repository / Manager。
21. Maven tests 通过。
22. 本次实现没有擅自改变 QSP 技术栈和模块命名。

---

# 67. Codex Completion Report

完成后 Codex 应输出简洁报告：

```text
Implemented:
- ...

Changed files:
- ...

Database migrations:
- ...

Tests added:
- ...

Verification:
- mvn test / mvn verify result

Remaining TODO:
- ...

Blockers:
- ...
```

如果没有 TODO / Blocker，明确写：

```text
None
```

不得把未完成内容描述为完成。

---

# 68. Final Architecture Constraint

后端架构的最终判断标准不是“用了多少 Spring 特性”，而是：

> Market、Strategy、Trading、Portfolio、Backtest 和 AI 能否在同一个应用中保持清晰边界，同时又不付出微服务的复杂成本。

Spring Modulith 在 QSP 中的作用是：

```text
Make boundaries explicit
Verify dependencies
Support reliable application events
Keep one deployable application
```

而不是为了形式把每个 Java Package 变成复杂框架。

后续所有业务规格都必须建立在本文件定义的模块边界之上。
