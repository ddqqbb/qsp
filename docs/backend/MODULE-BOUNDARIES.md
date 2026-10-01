# QSP 后端模块边界

本页记录 M1 的可执行模块边界。正式依据是 QSP-01、QSP-12K 与 QSP-15D；具体业务规则仍以 `docs/QSP-*.md` 为准。

## 模块清单

| 类型 | 模块（`com.qsp.<module>`） |
|---|---|
| 业务 | `market`, `account`, `portfolio`, `strategy`, `trading`, `research`, `backtest`, `experiment`, `shadow`, `ai`, `evolution` |
| 技术 | `common`, `infrastructure` |

每个业务模块有 `api/`、`application/`、`domain/`、`internal/` 四层：

- `api`：跨模块公开契约，使用 Spring Modulith named interface 显式导出。
- `application`：用例、事务边界与编排；通过目标模块的公开 API 或事件协作。
- `domain`：聚合、实体、值对象、领域规则与事件；不依赖 Web/Controller、Servlet、jOOQ 或全局 infrastructure 实现。
- `internal`：仓储实现、适配器、映射与框架集成；绝不作为跨模块公开接口。

`common` 只容纳真正跨领域、稳定且无业务归属的基础类型，不依赖任何业务模块。`infrastructure` 容纳全局技术设施；模块专属基础设施留在所属模块的 `internal`。

跨模块访问走目标模块 `api` 或应用/领域事件。不得导入另一模块的 `internal.*`，不得直接访问另一模块的仓储实现，也不得形成模块依赖环。Controller/Web 适配器进入 application 用例，不直接依赖 `internal` 仓储实现。模块根包在 Spring Modulith 中默认可见，但 QSP 不把它当作跨模块契约；`application` 和 `domain` 也不应被跨模块直接访问。

## 自动验证

`ModularityTest` 对真实 `QspApplication` 模块树执行 `ApplicationModules.of(QspApplication.class).verify()`，并断言 11 个业务模块、2 个技术模块及 `api` named interface 的发现结果。Spring Modulith 拒绝模块环、访问未导出的包和违反允许的 named interface 依赖。

`LayerArchitectureTest` 用 ArchUnit 检查领域层到 Web/Controller、Servlet、jOOQ、全局 infrastructure，`common` 到业务模块，以及 Controller/Web 到 `internal` 的依赖。当前生产树还没有 Controller，相关规则允许空来源；一旦增加来源类，违规依赖即会失败。

`src/test/java/architecturefixture/` 下的独立夹具只用于负向验证。Modulith 夹具显式导入 test classes，ArchUnit 夹具复用生产规则；生产架构扫描只导入主源码，不把夹具当作 QSP 模块。
