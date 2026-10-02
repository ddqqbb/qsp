# Persistence conventions

## Schema and SQL

- PostgreSQL 是持久化权威；Flyway 是唯一 schema 演进权威。迁移放在 `unx/src/main/resources/db/migration/`，命名为 `V###__description.sql`。已共享或已应用的迁移不可改写；修复使用新的前向迁移，不用 schema reset 代替升级。
- SQL 名称使用 `snake_case`。适用时由应用生成 PostgreSQL `UUID` 主键；事实时间使用 `TIMESTAMPTZ`，Java 业务时间为 `Instant`/UTC；精度值使用 `NUMERIC` 和 Java `BigDecimal`，不预设全局 scale。
- 仅在确有乐观并发语义时使用 `revision BIGINT`，不为每张表机械添加。数据库约束承担唯一、非空和基本引用完整性，领域规则仍由领域/应用层维护。优先使用类型化列，不把 `JSONB` 当作通用领域容器。M1 不伪造 Actor 身份。
- W05 的 `V001` 是无业务表的技术基线；W07 的 `V002` 建立技术表 `http_idempotency_record`。当前没有业务表；后续业务表须由所属批次的新迁移建立。

## jOOQ 生成与边界

- 采用**提交生成源码，并在构建中验证一致性**的单一策略。源码位于 `unx/src/main/java/com/qsp/infrastructure/jooq/generated/`，当前由 jOOQ 3.21.7 从 PostgreSQL 18.6 的已迁移 `public` schema 生成。不要手改生成文件。
- 生成命令：在 Java 25 且 Docker 可用的环境运行 `scripts/generate-jooq.sh`。它通过 Maven Wrapper 执行 `JooqGenerationIT`：启动一次性 PostgreSQL Testcontainer、执行 Flyway 迁移/校验、生成 Java 源码。生成后审阅并提交差异。`./mvnw verify` 会再从独立的一次性数据库生成到 `target/`，逐文件比对提交源码；无需手工维护的 localhost 数据库或预建 schema。
- 采用提交源码策略，是为了让普通编译无需先启动 Docker，同时在 CI 的 `verify` 阶段用真实迁移库检查生成结果。生成输入为当前 Flyway 迁移、父 POM 管理的 jOOQ 版本和 `JooqGenerationIT` 中的固定配置；配置变化须重新生成并通过一致性检查。
- jOOQ 生成的 Record 是 SQL 持久化类型，不是领域实体，也不得出现在领域或公开 API 中。未来确有业务持久化用例时，在模块 `domain` 或 `application` 定义所需 Repository 契约，在该模块 `internal` 实现映射与 SQL；不要创建通用 Repository 框架。只有模块内部持久化适配器和 `infrastructure.persistence` 技术持久化代码可直接使用 `DSLContext`。Controller、API、application、domain 不能依赖 jOOQ；模块间不得访问其他模块的 `internal`。

## 事务和验证

- 应用 use case 开始并结束数据库事务；领域方法不启动事务，Repository 不随意使用 `REQUIRES_NEW`。PostgreSQL 默认隔离级别保持 `READ COMMITTED`，由具体用例决定是否需要锁或更强隔离。数据库事务不得跨外部网络调用；目前以架构审查约束该边界，后续引入真实网关时增加针对性门禁。
- `PostgresInfrastructureIT` 从空 PostgreSQL 18.6 Testcontainer 迁移、执行 Flyway `validate`、通过生成的 jOOQ 表模型查询迁移历史，并用测试连接的临时表证明提交、回滚、`Instant`/`TIMESTAMPTZ` 与高精度 `BigDecimal`/`NUMERIC` 往返。临时表不属于产品 schema。`JooqGenerationIT` 验证生成可重复且提交源码匹配。运行 `./mvnw verify` 即执行上述校验；不依赖 Compose 或 H2。
- 当前生产 JDBC 操作仅限 HTTP 幂等占位、查找和完成，使用内部固定 operationName 计时；不把 SQL 文本、bind 值或请求特定值放进指标标签。具体名称与语义见 `HTTP-IDEMPOTENCY.md`；更完整的数据库观测治理留待后续正式批次。
