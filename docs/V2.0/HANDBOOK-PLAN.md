# QSP V2 开发手册目录与覆盖计划

> **入库路径**：`docs/V2.0/HANDBOOK-PLAN.md`
> **文档 ID**：V2-HBP｜**修订**：r10（以用户提供的r10为正文基础，仅作核实后的内容、引用及执行状态校正；有限并行、防撞车与统一集成等既定规划保持）｜**状态**：DRAFT／P0已入库，待独立审核
> **基线**：`ddqqbb/qsp` 的 `docs/replan`；本稿再次核验的远端 HEAD `9c19902600dbb7aa9a675a004b7357069117c362`。V1证据分支 `qsp-v1` 的远端 HEAD 为 `d813604e99ee8dca3e5bb22ba01203cdb81f98b7`。均仅用于溯源，不是回退目标。
> **本地核验**：入库起点为`/home/pt-asky/ai/qsp`、`docs/replan`，本地HEAD、fetch后跟踪分支及实际远端均为上述基线；工作区／暂存区干净，无未推送成果、分叉或进行中Git操作，仅当前worktree。main仅只读核验为`65506f5076deb305ad99a45ed2850a44007681ea`。本次授权为P0文档入库、自检及本地提交，未授权推送；当前任务、检查结果与独立审核停点见[STATE](../STATE.md)，本地提交以Git及完成回执为准。
> **性质**：DOCS_ONLY 的编制计划和覆盖账目；**不是已完成的 V2 开发规格，更不是业务代码或真实账户操作授权**。

<a id="quick"></a>
## 先看这里｜P0 一页总览

| 先看什么 | 当前结论 |
| --- | --- |
| **我们正在做什么** | 在 `docs/replan` 完成 P0：**一本手册的目录、来源覆盖、技术继承和防返工计划**，不写正式技术规格。 |
| **最终要交付什么** | P1～P5 分批形成七模块可编码、可测试、可恢复的完整手册；另经授权，在 `main:docs/` 以正式规格替代旧 V1 文档。 |
| **本批实际落盘** | `docs/V2.0/HANDBOOK-PLAN.md`、原 `docs/V2.0/README.md`，以及确有必要的现有状态／导航最小接续。 |
| **本批不做什么** | 不改七模块产品规划、DECISIONS 或 V1；不建后续空规格/代码目录；不启动 Work、代码开发、真实账户操作、main 迁移或删除。 |
| **P0 停点** | Codex 自检及获准本地提交后，停止于**独立文档审核**；是否推送按本批真实明示授权，P1和main集成均另行授权。 |
| **未来代码开发组织** | 仅在P5及main手册接入之后、另获开发授权时评估**有限并行**；高风险事实链统一设计、共享修改单一责任、分线验证后顺序集成，不提前启动开发。 |

```mermaid
flowchart TB
    A["P0 目录与覆盖计划"] --> B["P1–P3 按依赖分批编制"]
    B --> C["P4 全链与验收收口"]
    C --> D["P5 独立手册验收"]
    D --> E["另授权 main 文档集成"]
```

**按需阅读：** [编制阶段](#phase) · [后续开发并行原则](#parallel) · [目标目录](#directory) · [规格质量要求](#quality) · [P0执行与审核](#gate) · [main交付](#main) · [七模块覆盖](#coverage) · [RD/IRR验收](#testing) · [V1技术继承](#inheritance) · [V1防返工](#lessons)。附录用于追溯，日常推进优先看前六节。

<a id="scope"></a>
## 1. 目标、权威来源与权限边界

把现行七模块产品规划，转换为可以直接支持实际代码实现、前后端联调、持久化与恢复、确定性测试、故障演练及验收的可维护 V2 开发手册。完整性优先于最少文档；文件数**无上限或下限**。七个业务模块初始各规划一份主规格；正式编制时如出现明确的独立实现责任或维护负担，再按需要拆分/合并，绝不出现同一业务真相的两处定义。

现行产品基线：Market r05、Strategy r06、Portfolio r03、Trading r02、Account r02、Backtest r03、Shadow r04，个人本地 Binance BTC/USDT 现货，15 分钟策略框架，正式评估默认 15 秒可配置。Experiment 参数比较与滚动验证已归 Backtest。所有已批准首版能力须明确映射；明确排除的旧能力与未来候选不得被文档编制暗中带回。

**本次统一 P0 的三个覆盖面**：完整可实施 V2 手册目录与能力追踪、合理继承 V1 已使用的技术架构和工程结构、从 V1 实际代码/数据库/Issue/PR/CI 失败与返工中提炼可验证的防返工条件。全部写在**同一份本计划**，不另建技术报告或经验审计报告。

**三分支边界与最终交付决策**：`qsp-v1`永久保留V1代码、旧技术规格及Issue/PR/CI历史，仅作参考；`docs/replan`保留现行七模块planning、DECISIONS、本`HANDBOOK-PLAN`及V2编制成果，编制路径保持`docs/V2.0/`；`main`未来作为V2开发主线，仅以P5正式审核通过并经独立集成批准的**自足版**V2开发手册为业务规格权威，直接置于`main:docs/`根目录，不在main建立`docs/V1.0/`或`docs/V2.0/`版本容器。此决定**只规定未来交付方式**；本批P0不得操作main、清理旧文件或迁移文档。

**资料效力**：

1. **当前产品主定义**：`docs/workspace/planning/PRODUCT-OVERVIEW.md`、`COMMON.md`、七份 `qsp-*.md`。模块所属完整业务规则仍以这里为主，V2负责实现契约，不把 planning 改成第二份技术规范。
2. **决定与工程证据**：`docs/DECISIONS.md`（尤其 PLAN-014～016 的准确替代范围）与 `docs/workspace/planning/IMPLEMENTATION-READINESS.md`（RD-01～15、IRR-001～008）。后者是待实现、待验证的依据，不是新的产品功能来源或已经通过的测试结论。
3. **V1技术与实施经验**：`qsp-v1` 分支实际工程、指定 QSP-00/01/02/15C/15D 规格、M0～M4必要报告及定向Issue/PR。对技术选型和验证教训有参考价值，**不覆盖现行规划、不自动成为 V2 已验证实现或首版功能**。V1归档和旧`workspace/modules/`仍只在具体疑点时定向追溯，不执行历史开发命令，不重做近百份旧稿审计。

### 1.1 可直接核对的现行来源索引

- [产品总览](../workspace/planning/PRODUCT-OVERVIEW.md) · [共性规则](../workspace/planning/COMMON.md) · [规划入口/版本与效力](../workspace/planning/README.md)
- [Market r05](../workspace/planning/qsp-market.md) · [Strategy r06](../workspace/planning/qsp-strategy.md) · [Portfolio r03](../workspace/planning/qsp-portfolio.md) · [Trading r02](../workspace/planning/qsp-trading.md) · [Account r02](../workspace/planning/qsp-account.md) · [Backtest r03](../workspace/planning/qsp-backtest.md) · [Shadow r04](../workspace/planning/qsp-shadow.md)
- [正式决定（PLAN-015/016及替代）](../DECISIONS.md) · [实施前排查与RD/IRR](../workspace/planning/IMPLEMENTATION-READINESS.md)

上述现行产品链接使用仓库内相对路径；V1跨分支证据保留准确GitHub链接。入库时验证目标和必要锚点；完整覆盖检查以当时本地/远端实际核验结果为准，不以固定 SHA 覆盖新提交。

**范围权限**：Codex 为唯一仓库文档写入端，ChatGPT 为规划与独立只读核查端。先核对本地与远端，未知成果不得覆盖、重置、清理、强推或修改 main；现阶段绝不修改业务代码、业务数据、私有账户权限或交易所状态。文件、审阅、代码实施、离线测试、账户只读核验和真实交易权限分开授权。

<a id="phase"></a>
## 2. P0～P5 编制路线与交付关口

**P0：目录和完整覆盖计划（本次唯一执行批次）**
- 编写并核验本 `HANDBOOK-PLAN.md`，更新现有 `docs/V2.0/README.md` 为真实导航及“仅规划目录、未形成正式规格”的状态。
- 仅做必要 `docs/STATE.md`、`docs/WORKFLOW.md`、`docs/README.md`、`AGENTS.md`、`docs/workspace/planning/README.md` 的新授权/旧停点与导航接续；保留历史。
- 以七份 planning 最新全文为基础校对附录A覆盖矩阵；保留全部首版、排除项、RD/IRR 与未决，不创建后续文档、空目录或模板、测试代码。
- 在本计划§4.3～4.5确定可读性/图表、高内聚低耦合，以及按风险分级的规格完成/变更控制原则；P0仅记录规范，实际技术合同、目标验证与检查从P1开始逐步落实。
- **出口**：覆盖矩阵每个确认首版能力有责任文档与验证去向；目录充分覆盖架构、跨模块合同、模块、前后端 API、持久化恢复、安全、测试和开发计划；无已知冲突或有清楚待决记录；独立文档审核后再启动 P1。

**P1：通用架构与行情/正式判断合同**
- 在`architecture/SYSTEM.md`明确七模块依赖方向、公开API/必要可靠事件的界限及无环依赖的架构测试设计；`common`/`infra`不形成业务权威。
- 优先形成 `architecture/SYSTEM.md`，并同步给出本阶段完整可编码的 API/前端状态、数据精度/模型、可靠保存/重启及测试方案；完成 `contracts/MARKET-DECISION.md` 和 Market、Strategy两份模块主规格。`architecture/API.md`、`architecture/PERSISTENCE.md`、`architecture/FRONTEND.md`等跨阶段文件可按已编制部分渐进成文，但不能等P4才开始；文档状态区分哪些部分已经完成。P1另依据官方文档、实际依赖解析和可重复构建测试在**后续获准工程验证阶段**锁定Java/Spring/Vue/Node等最终版本，并审定是否需要Redis。
- 验收设计锁定 RD-01～05 与 RD-13 的市场输入部分、IRR-001；应能离线复放形成根、零成交和正式判断一致性。
- 所有范围内正文完整且交叉引用可验证，才进入下一依赖阶段；不要求先实际运行代码。

**P2：交易/经济/账户及可靠持久化恢复合同（最高风险）**
- 按§4.4验证Trading事实与Portfolio经济核算、Account外部核对的一处主权威，接口交接不代替事务原子性、一次应用或未知恢复证据。
- 完成 `contracts/ORDER-ECONOMICS.md`、`ACCOUNT-RECONCILIATION.md`，以及Trading、Portfolio、Account三份模块主规格，**同时补完所需具体 API/前端状态、PostgreSQL实体/约束、事务/幂等、凭据安全、恢复和故障夹具**；`architecture/PERSISTENCE.md`、`architecture/RECOVERY.md`、`architecture/SECURITY.md`须在关键真实资金合同编码前具备可实施深度，不等待P4。旧V1迁移/数据起点、新建V2数据库基线与历史保留必须明确分离。
- 明确一次经济效果、原请求/预占/成交身份与保存边界、未知责任、账户读存/核清、真实费用与差额更正，以及仅由验证能力支持的交易所适配。
- 锁定 RD-06～12、IRR-002～005；没有可证安全的设计就不能将相关规格标为可以启动开发。

**P3：共同模拟、Backtest 与 Shadow**
- 验证共用模拟模型的单一主定义和实盘/Shadow/Backtest可变状态隔离，避免为方便跨模块复用而共享运行中资金、委托或策略峰值。
- 完成 `contracts/SIMULATION.md`、Backtest、Shadow两份模块主规格，复用P1/P2已有Market/Strategy/Portfolio合同；**同步落地三种用途所需API/页面、运行身份与持久化、任务恢复/取消、数据集引用/删除和可重放测试**，不建设第二模拟核算体系。
- 锁定 RD-13～15、IRR-006～007，覆盖时间可知性、迟到、参数比较、滚动验证、数据生命周期、Shadow 固定策略版本及恢复。

**P4：前后端全链、运行维护、安全及验收总装**
- 全链检查跨模块公开API、实际依赖与数据归属，审查循环依赖、越界仓储访问、重复计算/状态、事件必要性和异常恢复路径；不通过额外平台掩盖耦合。
- 对P1/P2/P3已同步建立的`architecture/FRONTEND.md`、`architecture/API.md`、`architecture/PERSISTENCE.md`、`architecture/RECOVERY.md`做全链一致性**收口**，补完整`architecture/OPERATIONS.md`与`quality/TEST-STRATEGY.md`、`FAILURE-CASES.md`、`INTEGRATION-ACCEPTANCE.md`。**P4不是首次设计先前模块必需的接口、数据模型或故障恢复。**
- 覆盖 PLAN-015 日志及真实/模拟隔离、配置/人工操作和资金风险、分页/事务/恢复等跨模块端到端流程；对照全部 RD/IRR 和产品映射回查，含 IRR-008 资源压力测试计划。

**P5：开发实施计划与完整手册验收**
- 完成 `IMPLEMENTATION-PLAN.md`：开发顺序、批次前提、**并行候选与禁止并行的高风险链、共享修改归属和顺序集成条件**、依赖验收、离线替身→授权账户只读→可能授权真实验证的权限关口、部署/迁移/回退安排与阻断条件。具体是否并行只在未来获准代码开发时按实际依赖与工作树判断，不在P0固定多线排期。
- 对全 V2 文档做一次最终独立一致性/可实现性/可验证性/可读性/可维护性检查，**增加脱离planning的手册独立可用性和`docs/V2.0/`→`main:docs/`路径适配专项验收**（详见§5.1与第6节），而不是重做 V1 全量审计。达到文档准备就绪不等于已进入main、代码或真实账户验收；正式main接入与代码开发须**分别另行明确授权**。

### 2.1 P1起选择性使用ChatGPT Work（P0仅记录）

从**P1正式编制开发规格**开始，只有当某项具体技术合同或已识别风险需要云端资料核验、V1历史证据定向调查，或具备明确目标及安全边界的可执行验证时，才**按需选择**ChatGPT Work；先明确所核问题、证据来源、允许操作、预期结果和停止条件。无具体用途不做全局验证，**不要求每批都使用Work**，不另建独立报告库、状态台账或额外审批关口。

**证据使用顺序**：Work形成可核查的结果（涉及的来源/固定版本、核验方法、实际发现、未验证边界及风险）→ **普通ChatGPT会话先独立审核**其准确性、适用范围与现行planning/决定的一致性 → 审核后再决定是否由Codex在**当前获准的文档编制范围内**纳入相应V2合同或模块规格。Work原始结论不是直接变更产品规则、技术主合同或授予Codex新权限的指令；确有重要产品、资金、交易或重大架构取舍，仍须Human另行确认。调查报告随相关批次/规格引用即可，无需另设管理流程。

**权限与验证分级**：Work可在获准且隔离的条件下执行适当安全验证，但调查或模拟结果只能按实际证据等级记录，不能替代正式代码测试、CI、独立审核或Human决策；凡涉及真实账户、业务副作用、实际交易或新增执行权限，必须取得对应的独立明确授权，不能由“采用Work”推导获得。**P0不启动任何Work任务**；本节仅记录后续协作方式，不改变本批文件白名单、提交/同步边界、P0独立审核停点或P1另行启动条件。

**允许的效率优化**：同批可并行只读分析，不可多人同时写入同一公共合同；普通接口字段、实体结构、索引、测试细节由 Codex 直接设计；用按依赖的一次集中审核替代逐文件审批。以上 P0～P5 是本计划的新编制阶段标签，不替代历史 D00，也不是新开发任务编号。

<a id="parallel"></a>
### 2.2 后续代码开发的有限并行与防撞车原则（P0仅记录）

**适用时点**：本节只约束将来**P5手册通过、正式文档接入main且另行取得代码开发授权**后的实施组织。P0～P5仍按技术依赖分批编制，由单一主端写入公共规格；此节**不授权现在建立代码分支、并行编码、修改main或启动开发**。不为追求同时运行更多Codex而强制并行；评价标准是**经独立验收的整链交付速度与返工成本**，而非并发任务数量。

**默认策略**：以一条高风险核心实施/集成主线为轴，开始时最多再开**一条真正独立的编码支线**；“最多两条”是稳妥起点，**不是必须凑齐的任务数或永久上限**。仅在已有批次的依赖、隔离、合并与真实数据库回归被证明稳定后，才重新评估第三条线。独立的前端只读页面、合同稳定后的纯计算、测试夹具可作为候选；**Trading／Portfolio／Account共享资金、订单、费用、结算或恢复责任的核心变更原则上顺序实现和集成**，不能仅因分属不同包/文件就认定可安全并行。Backtest与Shadow须待共同模拟合同稳定，才能拆分各自运行编排。

| 并行前必须核实 | 防撞车判据（任何一项不满足则先串行或停止受影响支线） |
| --- | --- |
| **稳定的输入合同** | 上游接口、身份、状态、经济与恢复语义已在对应正式规格中确认；未决的重要架构或资金交易决定不允许靠各线自行假设。 |
| **独立修改权** | 每线固定目标、负责人、分支/独立工作树、允许修改路径及关联测试。**不仅查文件重叠，还查同一API、数据库表/迁移编号、领域状态与经济不变量的语义冲突**。 |
| **共享内容单一责任** | 公共合同、`common`/`infra`、依赖锁定、Flyway迁移顺序、jOOQ生成物、CI及公共构建脚本由明确的一位集成负责人或一个指定批次协调修改；需要改变时先通知并冻结依赖它的其他支线，**禁止两线各自提交竞争版本**。 |
| **可隔离验证** | 支线具备固定契约/替身、可重复测试和明确“禁止结果”；没有所需真实依赖时只能如实标未验证，不能把模拟通过标为整链通过。 |
| **有序合并** | 各线独立评审、保持提交和来源可追踪；集成负责人逐线按依赖顺序接入、处理最新基线差异并运行综合回归。不得把未审核分支直接并行合入main。 |

**统一集成关口**：每条支线先完成范围内测试与独立审核；每接入一线后核对最新合同、Spring Modulith/ArchUnit模块边界、Flyway/jOOQ一致性和前后端质量检查。触及交易/资金链的集成必须使用真实PostgreSQL/Testcontainers验证并发、事务回滚、重复/乱序事实、迟到成交、一次经济效果、崩溃恢复与资源守恒；单线绿灯不能代替整链验收。合并、代码开发和真实账户操作仍分别服从后续Human授权。发现**重叠改动、上游合同变更、未知提交/分叉、共享迁移冲突、测试红灯或关键证据不足**，立即暂停受影响线并保存成果，定向调整依赖与集成顺序；不得自动reset、clean、强推或未经核验rebase来消除冲突。

**落入正式计划的方式**：P5仅要求`IMPLEMENTATION-PLAN.md`标出可能并行的工作、不可并行的共享责任、依赖、每线允许范围、验收与顺序集成门槛；不提前创建具体开发分支、固定人数/批次数、额外任务平台或报告库。正式开工时再按当时源码和合同重新作一次并行准入判断。

<a id="directory"></a>
## 3. 开发手册目标目录与各文档责任

以下是`docs/replan`上按实现责任组织的**编制期规划清单**，不是main的最终路径。任何文件在对应批次开始前均不需要预先建立；空目录和空占位文件不要创建。文件名可在编制期有理由地微调，但功能覆盖和唯一主定义不得减损。

```text
docs/V2.0/
├── README.md                         # V2导航、规格状态、来源与阅读顺序
├── HANDBOOK-PLAN.md                  # 本目录及覆盖计划，主追踪表
├── architecture/
│   ├── SYSTEM.md                     # 单体架构、七模块依赖、运行边界、实盘/模拟隔离
│   ├── FRONTEND.md                   # 页面、操作流程、交互状态、重要异常展示
│   ├── API.md                        # 前端-后端接口/推送、公共错误与并发语义
│   ├── PERSISTENCE.md                # 领域对象、数据库结构、事务/幂等/迁移/证据
│   ├── SECURITY.md                   # 凭据、权限、签名、敏感数据、真实操作保护
│   ├── RECOVERY.md                   # 停止、重启、未知、灾后只读、恢复与补查
│   └── OPERATIONS.md                 # 本地部署、配置、健康、资源、轻量日志及维护
├── contracts/
│   ├── MARKET-DECISION.md            # 时间/覆盖/价格/正式判断与候选交付
│   ├── ORDER-ECONOMICS.md            # 意图/原请求/预占/成交/费用/结算与更正
│   ├── ACCOUNT-RECONCILIATION.md     # 外部事实、可靠读存/业务核清及影响限制
│   └── SIMULATION.md                 # Backtest/Shadow共同模型与可知时序契约
├── modules/
│   ├── MARKET.md                     # 实时/历史获取、数据有效性与缓存
│   ├── STRATEGY.md                   # 策略版本、指标信号、买入组合、止盈与正式判断
│   ├── PORTFOLIO.md                  # 资金保护、预占、持仓成本、本金盈利与更正
│   ├── TRADING.md                    # IOC/GTC、请求/订单/成交费用、人工与启停
│   ├── ACCOUNT.md                    # 专用账户、外部事实、核对、密钥与绑定
│   ├── BACKTEST.md                   # 历史执行、数据集、参数比较与滚动验证
│   └── SHADOW.md                     # 固定版本实时模拟、控制、恢复与结果
├── quality/
│   ├── TEST-STRATEGY.md              # 测试层级、夹具、确定性/守恒/属性验证
│   ├── FAILURE-CASES.md              # RD-01～15及附加故障用例的实施方案
│   └── INTEGRATION-ACCEPTANCE.md     # 集成矩阵、IRR追踪、验收门槛与实测证据
└── IMPLEMENTATION-PLAN.md           # 依赖顺序、开发批次、关口、退出/回退原则
```

此树初步对应**24份目标文档**（含本批已有的README与本计划），不是数量限制或创建任务。七模块一开始各有一份主规格；Strategy、Portfolio、Trading、Backtest是否拆分，由P1～P4的实际正文复杂度、独立职责及可测边界决定。architecture和quality如无职责冲突也可合理合并；**四份核心跨模块合同独立保留**。`ACCOUNT-RECONCILIATION`仅定义跨模块核对交接，不建立第二核对流程；Trading唯一执行事实，Portfolio唯一经济核算。P0不创建树中的未开始文件或空目录。

**正式进入main的目录映射（仅P5审核通过后独立执行）：** 编制态`docs/V2.0/{architecture,contracts,modules,quality}/...`分别映射为main的`docs/{architecture,contracts,modules,quality}/...`，`docs/V2.0/IMPLEMENTATION-PLAN.md`映射为`main:docs/IMPLEMENTATION-PLAN.md`。main的`docs/README.md`须重新生成面向代码开发的最小入口；仓库根`README.md`与`AGENTS.md`按最终开发规则作必要导航适配。`HANDBOOK-PLAN.md`、planning、STATE、DECISIONS及旧V1稿**不属于默认迁入的正式手册正文**。**禁止直接合并整个`docs/replan`分支**。准确接入步骤与质量关口见第6节。


### 3.1 各文档负责交付什么

| 计划文档 | 必须交付的内容（不等同于全部技术字段） | 关联模块／检验 |
| --- | --- | --- |
| `architecture/SYSTEM.md` | 本地单体进程/部署边界、七模块依赖与调用方向、实盘/模拟身份隔离、生命周期、可靠事实流、故障域、架构图；明确 `com.qsp.common` 与 `com.qsp.infra` 均非第八业务模块，`infra` 仅放必要跨模块技术基础设施，不建设通用平台；无重复业务主权威 | 全模块；与全部合同一致 |
| `architecture/FRONTEND.md` | 导航与页面/表单、查看/保存/确认/应用分离、买卖/恢复/资金操作的安全确认、状态/未知/缺口/摘要与展开、订阅释放、无数据/失败展示、实盘与模拟明显区分 | 七模块 UI；端到端用例 |
| `architecture/API.md` | 命令与查询、资源身份、请求/响应版本、输入校验、十进制/时间、分页/游标、重复调用/幂等、异步进度/订阅、错误码、授权与状态冲突、客户端重试及一致性约束 | 前后端；接口契约测试 |
| `architecture/PERSISTENCE.md` | 规范化领域对象与关系、身份作用域、字段精度、原始/规范化事实、事务边界、outbox/等效提交约束（按最小必要技术设计）、迁移、恢复依据、正式记录留存与删除、备份校验；不规定第二财务账本 | Strategy/Trading/Portfolio/Account、Backtest/Shadow；RD-05～12、15 |
| `architecture/SECURITY.md` | API key/secret 持有与保存、最小权限、脱敏、账户/环境与模拟隔离、外部接口签名与时间/限速、受控人工确认、拒绝与不可证处理、数据安全、公开/私有接口验证关口；不引入多人 RBAC | Account/Trading/共性；私有只读能力待验 |
| `architecture/RECOVERY.md` | 正常启停/重启、保存失败和结果未知、发送前后崩溃、业务责任保留、补查边界、灾后只读、恢复授权、重复启动/复放、恢复不重复初始化、故障表 | Strategy/Trading/Portfolio/Account/Shadow；RD-05、07～12、15 |
| `architecture/OPERATIONS.md` | 本地安装/启动/配置与安全默认、健康/数据新鲜度、诊断、资源预算、备份/维护/清理、故障可观察性、PLAN-015临时日志和正式证据分开；需要实测的阈值注明待验 | 共性；IRR-008、性能/资源测试 |
| `contracts/MARKET-DECISION.md` | 15m/1s时间与完成、有效覆盖、零成交、价格代理、同根前缀、正式快照、三态及策略状态推进、正式保存后候选交付 | Market/Strategy/Backtest/Shadow；RD-01～05、13 |
| `contracts/ORDER-ECONOMICS.md` | 意图/原请求/预占/发送和查询身份、真实成交/费用、经济顺序、一次应用、人工竞争、部分成交与补费/更正、可靠保存及未知责任；唯一权威归属 | Strategy/Trading/Portfolio/Account；RD-06～12 |
| `contracts/ACCOUNT-RECONCILIATION.md` | 账户与环境身份、外部事实、覆盖范围与缺口、读存推进与业务核清独立、回补与重复消息、差异归属、依赖动作限制、灾后只读 | Account/Trading/Portfolio；RD-08、12 |
| `contracts/SIMULATION.md` | 共用完成秒close代理、限价记账、IOC/GTC全成/零成、固定计划/实际接收、无成交/缺行、暂停/控制顺序、时钟/运行隔离、不混入真实部分成交假设 | Trading/Backtest/Shadow/Strategy/Portfolio；RD-13～14 |
| `quality/TEST-STRATEGY.md` | 单元、契约、状态迁移、数据库故障、端到端、资源压力、真实适配证据分级；测试夹具规范、时间/金额精度、差分与守恒断言 | 全模块；所有 RD/IRR |
| `quality/FAILURE-CASES.md` | 每个RD用例输入、注入点、执行步骤、绝对禁止项、预期数值/状态、重放、来源与证据；新增 PLAN-015/016 覆盖，不篡改原 RD 编号 | RD-01～15；新补充用例 |
| `quality/INTEGRATION-ACCEPTANCE.md` | 七模块整链、前后端、存储、恢复、真实/模拟隔离、安全、可操作性、性能预算、IRR-001～008及未验证前置；证据级别和最终审核关口 | 全模块；IRR-001～008 |
| `IMPLEMENTATION-PLAN.md` | 先合同后编码、每阶段依赖/测试/出口、数据迁移与部署回退、风险矩阵、无私有权限时的替身验证路线；**标注有限并行候选、禁止并行的共享责任、单一修改归属与顺序集成/复验门槛**，Human关口；计划不等于开发授权 | 全模块；READINESS §5、本计划§2.2 |

模块规格分别负责上表目录中写明的本领域主实现，不复制上述全局协议：每份仍需给出实际模块对外接口、内部数据与状态转移、输入验证、可靠保存点、并发和异常、界面关联及测试。

<a id="quality"></a>
## 4. 规格质量与写作要求

### 4.1 共用原则与“完整”的含义

1. **一处主定义**：跨模块共同边界只在 contracts 定义；具体算法／状态权威只在所属模块规格定义；前后端传输协议只在 API 规格定义；持久化/恢复共用原则只在 architecture 定义。其他文件只引用并标出自己的输入／输出和错误处理，不照抄第二套逻辑。
2. **从场景到合同到代码再到测试**：每项确认的首版能力至少找到责任模块规格，涉及 UI 的找到界面和 API，涉及可靠事实的找到持久化与恢复，涉及跨模块的找到合同，且找到可执行验收或具体测试设计。
3. **不以章节标题代替可实现规格**：明确标识、数据类型/精度/单位、来源、作用域、状态及转移、并发与事务边界、输入不足、异常和补查、权限保护、用户可见结果、测试夹具。普通字段和存储细节由 Codex 在已定行为下决定；交易、经济结果、重大用户限制或新的架构取舍须提交 Human。
4. **正向与负向保证同等重要**：不仅描述成功执行，更写重复/乱序、缺口、超时、权限变化、部分成交、费用更正、断线、停机、重启、误删、残缺备份和未知结果。
5. **真实／模拟共用确定性语义，隔离可变状态**：Backtest／Shadow 共用模拟执行模型；同一经济核算语义可复用，但实盘与模拟的身份、资金、订单、策略状态、峰值、时钟、证据与执行通路必须严格隔离。
6. **真实证据分级**：设计值、公开官方接口文档、公开样本、离线模拟测试、授权的私有只读账户核验、授权的真实操作验证应清楚区分；不能以“文档完成”冒称已实测。
7. **先一模块一份、按需拆并**：本目录为责任划分建议，不设文件数量上限或下限。仅当正文复杂、独立维护责任或可验证性需要时再拆并；修改主规格文件名时同步更新本计划中的覆盖去向。
8. **正式手册必须独立可用**：编制期planning是产品权威输入，但最终main中的正式V2规格必须完整表达开发所必需的业务规则、接口、状态、数据模型、真实资金保护、订单恢复、异常及验收；历史分支及固定SHA仅用于来源追溯，**不得要求开发者再去docs/replan的planning/DECISIONS补齐规范性规则**。不把编制追踪、状态台账或旧V1规格带入main充当必要依赖。
9. **高内聚、低耦合且不削弱安全**：七个业务模块只维护各自的业务规则与权威事实，通过明确、最小必要的公开API或可证明可靠的事件交接；禁止循环依赖、跨模块访问私有实现/仓储、重复订单与资金真相。`common`与`infra`仅放真正共用的非业务技术能力，不设第八业务模块或通用协调平台。减少接口和可变共享状态，不以形式解耦牺牲交易原子性、幂等和故障恢复。

### 4.2 每份正式规格的最低完成内容

每份**真正进入编制批次的规格**至少包含以下信息，内容按职责裁剪深浅，不能出现空标题或只写“参照规划”而缺少实施含义：

1. **文档身份**：ID、修订、状态（DRAFT/CONFIRMED/NEEDS_REVIEW）、规划来源与适用模式/范围、首版排除项。
2. **责任与边界**：用户行为/系统行为、唯一主定义、依赖和非职责，相关模块明确引用。
3. **可实现合同**：输入/输出/标识/单位与精度、状态及迁移、数据新鲜度/覆盖、配置与默认值、版本/快照、接口和必要数据模型引用。
4. **流程与一致性**：正常操作、幂等/并发、可靠保存前提与事务/未知边界；必要时附顺序图、状态图或算例。
5. **异常与恢复**：输入不足、第三方失败、重复/乱序、持久化错误、停机/重启、未知结果、人为干预与受限后的可恢复操作。
6. **前后端联动**：用户入口、确认方式、查询/命令接口、可见状态和错误、回执与及时刷新；纯后台规格可声明 UI 不适用。
7. **验证与验收**：所属 RD/IRR、补充单元/集成/故障/安全测试、夹具、预期结果、明确禁止结果、测试证据与实测状态。
8. **关联/待确认**：上下游合同、外部能力是否只公开可知、技术待验证事项与真正需 Human 裁决的变化；不得用“实现时再说”隐藏已知阻断。

API 文档还需给请求/响应/事件、版本、错误码、权限、幂等键、分页和长任务状态的具体字段；Persistence 文档还需给数据实体、约束、主外键/唯一性、保存/迁移/恢复/删除、精度及关键事务边界；Frontend 文档还需给页面状态/操作表和关键错误/未知结果展示；Acceptance 文档还需给可重复执行步骤与通过判据。普通技术细节由 Codex 在已确定产品语义下直接细化。

### 4.3 可读性与图表规范

**五项质量同等重要：完整性、可实施性、可验证性、可读性、可维护性（高内聚、低耦合）。** 不能为了简短省略业务安全条件，也不能用密集长段落掩盖已存在的接口、状态或异常责任。全部正式规格采用“**概览 → 核心流程 → 详细合同 → 异常与恢复 → 验收**”的渐进式阅读顺序，特殊文档可按实际职责调节，不为形式增加空章节或模板文件。

- **首页先看懂**：开头用简短定位、一张职责/上下游概览表（或等价小图）和少量关键不变量，直接回答“做什么、不做什么、依赖谁、交付谁、最危险的失败是什么”；提供目录导航。模块文档在首页展示一条可读的主流程，读者不用先读数据库细节也能理解。
- **正文按场景分层**：一个章节解决一个完整场景或合同；优先用短段落与准确小标题。状态/操作权限/错误处理/输入输出/验收条件适合对照表；计算公式单独展示并配有带单位、精度和适用范围的固定算例；字段细表放在关联章节，不挤满首页。
- **图表按职责选用，不强制每章画图**：架构关系图说明模块权威和依赖，业务流程图说明步骤与分支，状态转换图说明合法迁移和禁止状态，时序图说明跨模块先后、事务提交及未知恢复。优先使用仓库可渲染的 Mermaid，保持语义明确、节点少且可读；复杂流程拆主链/异常子图，禁止把七模块全部细节塞进一张图。图后用文字标明关键边界，图不能替代精确合同。
- **重点显示安全分支**：未知订单、保存结果不明、费用待核、数据缺口、灾后只读等必须在相关图表或紧邻表格中明确停止/待核/受限，不得让简化箭头暗示自动重发、成功或无证释放。颜色不承担唯一语义；状态和连接关系须有文字标签，避免普通Markdown阅读时失去含义。
- **不复制第二套主定义**：首页摘要和流程图只做导航及语义概括；详细规则在唯一权威合同/模块中完整给出，其他规格以链接和自身责任接续，图与正文冲突时须修订而不能留两套解释。每次合同变更检查受影响的图、表和验收引用。

**执行与验收方式**：P0只记录这些写作要求，不另建样板文件/图表库、管理台账或审批节点。P1首批正式规格先以实际页面效果检验一屏概览和核心流程是否清楚，按需微调表达，之后由Codex在同一编制闭环内沿用；不要求每批额外“版式批准”。独立审核除正确性外，增加“非作者仅看首页及核心图能否说清主要用途、上下游和关键限制”的阅读检查；同时确认图表不遮蔽异常、安全与可实现细节。

### 4.4 高内聚、低耦合与模块边界验证

**目标是职责明确、依赖少而可靠，不是让七个模块业务上彼此隔绝。** 保持个人本地单体和Spring Modulith方向；重要跨模块业务流程可以协作，但各模块只能在自己的权威边界内修改事实。

- **一个事实一位主人**：Market负责规范化行情与有效性；Strategy负责正式判断和策略状态；Trading负责原请求、订单、成交和实际费用事实；Portfolio负责资金、预占、持仓、成本与一次经济应用；Account负责外部账户观察和一套有界核对；Backtest负责共同模拟模型的业务定义；Shadow使用该模型管理自身实时模拟运行。复用计算或只读事实，不共享实盘、回测、Shadow之间的可变经济状态。
- **公开边界最小且稳定**：跨模块调用只走所属模块公开API或有明确交付责任的可靠事件；禁止依赖其他模块`internal`、直接读写对方私有仓储或形成环形依赖。跨模块读取不能暗中升级为另一业务真相或第二核算入口；`common`仅承载真正稳定的公共基础类型，`com.qsp.infra`仅承载必要跨模块技术基础设施，不积累通用业务编排。
- **优先简单协作，不追求形式解耦**：同一进程内确定性查询/协调优先使用清晰的类型化接口；只有具备异步、重放或事务后交付必要时才引入事件。不能为解耦新增微服务、通用消息总线或补偿平台；发布普通内存事件不等于可靠交付，跨模块必要原子性和提交恢复须按`ORDER-ECONOMICS`、`PERSISTENCE`与`RECOVERY`合同证实。
- **可执行的架构约束**：P1在`architecture/SYSTEM.md`给出七模块依赖关系和公开API/事件边界，形成可测试的允许依赖；后续使用Spring Modulith模块边界测试与必要ArchUnit规则检查环依赖、私有包越界、领域层依赖基础设施及`common`/`infra`误承载业务。普通接口设计由Codex细化，不为每个字段或类单独审批。
- **分阶段验收**：P2核验Trading／Portfolio／Account之间的事实主权和原子/幂等/恢复边界；P3核验共同模拟模型复用与三类运行状态隔离；P4检查全部接口数量、重复状态、循环/隐式依赖和端到端故障路径；P5将可维护性与已确认安全不变量一起纳入最终独立手册审核。必要时可按实际问题调整模块接口，不机械追求零依赖。

P0只确定这些约束及后续交付位置，**不提前写Java接口、建空包/类或新增模块边界管理文件**。测试设计和正式验收在对应编制阶段形成，文档可读性标准仍按§4.3执行。

### 4.5 按风险确定规格深度、非功能与信任边界

**只明确实际开发必须解决的歧义与风险，不新增第六项质量口号、独立治理文档、逐字段审批或统一复杂架构。** 下述要求并入现有§4.2规格内容及§5.1的自检/独立审核，不另设完成证明平台或专门审批关口。

- **按风险安排设计深度**：真实发撤单、资金预占、部分成交、费用/更正、未知责任、账户隔离及灾后恢复属于高风险，必须明确稳定身份、合法状态、必要事务/保存顺序、幂等与补查/保护、故障注入及通过/禁止结果；行情覆盖、策略计算与正式判断、版本、模拟时序和数据集管理等按实际影响完善输入、状态、有效性与确定性测试；普通只读展示、筛选和非关键交互以行为、错误反馈和必要测试为主，**不得为每个按钮强制新状态机、事务或故障平台**。涉及资金/交易/恢复的页面操作仍按高风险合同处理。
- **规格完成以能实施、能验证、能安全维护为准**：后续每批正式规格必须让Codex能基于已定业务规则编码，而不猜测重要安全行为；关键合同能对应固定测试场景与证据；修改时能查明关联模块、接口、数据和回归测试。暂缺真实账户能力或需实测的内容，写清依赖、受限行为、验证办法及未完成状态，**不得把未验证写成通过**。普通实现细节可按已授权边界由Codex自主决定，不逐字段报批。
- **非功能要求有用才定量**：只针对会影响真实使用或正确性的时效/新鲜度、查询与队列有界、资源/日志预算、持久写入/恢复、数据库增长与构建等提出有依据的目标、观测方法和失败时行为；已确认数值沿用，未核实数值标设计目标/待测，后续实测或实际依赖解析再确定。不为追求量化而编造性能保证、默认阈值或建设通用监控平台。
- **变更影响复用已有追踪**：合同或模块语义发生变化时，利用附录A的能力覆盖、现有跨模块链接、RD/IRR与Git差异核对受影响的UI/API、持久化/迁移、恢复、图表及测试；只修实际影响范围，不新增第二套变更矩阵、追踪台账或审批流程。涉及原产品决定、资金风险、交易行为或重大架构取舍，才集中交Human确认。
- **信任边界与保护结果明确**：区分实盘/模拟、交易所真实观察/本地推断、可信完整输入/缺口未知、用户确认/实际交易所权限、公开证明/私有账户待验证；不凭页面状态、余额差、缓存、临时日志或普通内存事件替代可靠业务证据。来源不足时按所属模块限制受影响动作，继续允许可靠事实接收与核对，不能为简单化放宽一次经济效果、未知不重发或灾后只读规则。

**落实时点**：P0仅记录上述完成尺度；P1先在基础架构与Market/Strategy规格上应用，P2完整落实资金/交易/账户的高风险合同，P3落实模拟可知时序与隔离，P4核对接口、非功能测试及变更影响闭环，P5把这些检查并入现有手册独立审核。风险等级用于选择详略，**不产生新的实现层、模块、审批或文件数量指标**。

<a id="gate"></a>
## 5. 自检、状态与当前P0执行边界

### 5.1 现有批次的统一检查

- **来源**：七模块最新规划全部现行首版能力在覆盖表可追溯；新建议与旧排除项不被错当已确认。
- **归属**：每个关键事实只有一个主定义和一个必要的更新入口；Trading/Portfolio/Account、Backtest/Shadow 不出现平行订单系统/账本/核对/模拟引擎。
- **实现性**：每个将来编码的模块知道合法输入、输出、状态、依赖、异常、配置、接口、持久化和恢复；每个 UI 操作有明确命令/结果/失败行为。
- **安全性**：真实资金占用及原请求不重复经济效果；未知不自动重发、不无证释放；灾后只读；可靠事实和临时日志严格分开。
- **验证性**：RD-01～15 与 IRR-001～008 均可落实为确定性夹具、故障注入、预期状态/金额和证据要求；实盘相关验证必须另行授权，不靠公开样本冒称。
- **可维护性（模块边界）**：七模块高内聚低耦合、无循环与跨模块私有访问；共同事实只有一处权威，公开API/必要可靠事件最小明确，`common`/`infra`不成为业务编排或第八模块。P1～P4需明确Spring Modulith/ArchUnit验证去向；不能以解耦牺牲原子性、幂等和恢复。文件拆并时同步更新导航与覆盖去向；Git提交可追溯、状态真实，不为每个接口新建治理表或审批卡。
- **后续开发可控并行（P5计划检查）**：未来并行候选必须满足§2.2的输入合同稳定、任务/语义修改范围互斥、共享文件单一责任、分线测试、顺序集成及整链复验；不能因多线CI各自通过就宣称整体安全。P0仅记录这一检查项，不启动代码工作或增加审批平台。
- **可读性**：正式规格首页有清晰定位/上下游/主流程/关键限制，正文按场景分层，图表与文字合同一致；能用表格、简明公式与小图快速读懂，又不遗漏异常、恢复和验收。以§4.3为准，不因排版增加新审批或第二套业务定义。
- **风险适配与完成尺度**：按§4.5确保高风险合同具备可编码的可靠保存/故障恢复/一次效果和测试依据；一般功能不制造多余状态、平台和审批。必要非功能目标标明设计值/实测值及验证方法，合同变更沿已有覆盖/链接/Git检查真实影响，来源与授权的信任边界明确。
- **正式版独立可用性及main路径适配（P5）**：以将来获准进入main的正式规格文件清单为唯一必读范围，检查70项当前能力的开发必需语义、完整跨模块合同、接口/持久化/恢复和RD/IRR验收能在**没有planning、DECISIONS、HANDBOOK-PLAN及V1旧规格**的条件下独立理解与实施；将所有相对链接从`docs/V2.0/`编制位置适配到`main:docs/`，核对锚点、交叉引用和根导航，不保留影响实施的旧规格权威冲突。未通过不宣称P5完成，也不得以跨分支链接代替缺失的规则。

### 5.2 状态词义

- `PLANNED`：在目录/覆盖计划中，文件不必存在。
- `DRAFT`：正文存在，技术方案尚待独立审核/必要重要裁决。
- `NEEDS_REVIEW`：发现需要额外确认或阻断一致性的问题。
- `CONFIRMED`：获相应 Human 文档批准的具体修订与范围；仍不表示已开发或实测。
- `VERIFIED` 等实现/运行验证结果只有实际证据满足相应验证才可在验收追踪中使用，不因正文确认自动升级。

### 5.3 P0允许的写入与停止条件

本次首次执行只新增 `docs/V2.0/HANDBOOK-PLAN.md`，并更新 `docs/V2.0/README.md`。仅在必要时最小修改 `AGENTS.md`、`docs/README.md`、`docs/WORKFLOW.md`、`docs/STATE.md`、`docs/workspace/planning/README.md` 的当前导航/授权/停点；这些并非全部必改，依现场真实差异决定。其余所有目录/文件先不创建。不得改变七模块业务规则、DECISIONS、READINESS 或 V1 历史。先由 Codex 核对本地实际状态、核对覆盖，再按仓库 WORKFLOW 显式暂存获准文件、自检、本地提交。是否推送以**实际给 Codex 的本批明确同步授权**为准，不继承其他旧批次的推送许可。

**P0 完成回执应报告**：远端/本地实际HEAD、修改清单、七模块覆盖与逐项落地责任、RD/IRR+L15/L16覆盖、V1技术继承四分类及E01～E10经验闭环、未来main正式交付路径及独立手册审核关口、需要Human裁决的真正冲突、Markdown/链接/变更范围与`git diff --check`、本地提交及是否获得本批真实同步授权。**先核本地后写**；当前用户要求按本批授权与WORKFLOW确定同步权限，并未下达本批明确的推送操作指令，若没有单独明确同步指令，Codex只做获准本地提交。文档尚未独立Human审核之前不能写为CONFIRMED。停在 P0 的独立审查，不自动进入 P1，也不启动代码开发或真实账户操作。

<a id="main"></a>
## 6. P5以后：main正式手册接入（本批不执行）

### 6.1 分支职责与main目标目录

- **`qsp-v1`（历史）**：保留原代码、V1开发规格、M0～M4成果、PR/Issue/CI证据，不重命名、不清理、不改写历史。旧资料有具体疑点时从该分支或固定提交引用。
- **`docs/replan`（编制）**：保留七模块planning、PLAN决定、`docs/V2.0/HANDBOOK-PLAN.md`、P0～P5的过程与完整V2草稿/审核通过版本，不把整分支合入main。
- **`main`（最终V2开发）**：只接入已获独立审核通过的**正式V2规格**。其`docs/`不需要planning、历史编制台账或V1版容器；各模块开发可仅凭该分支正式手册开展。

目标结构（不含本阶段待创建文件）：

```text
main:docs/
├── README.md                 # 正式V2开发入口与最小导航
├── architecture/             # 经审核的总体架构/前后端/API/持久化/安全/恢复/运行规格
├── contracts/                # 四份核心跨模块合同
├── modules/                  # 七模块正式规格；实际拆并以P5通过版为准
├── quality/                  # 确定性、故障、集成与验收规格
└── IMPLEMENTATION-PLAN.md    # 正式实施依赖与开发验收关口
```

仓库根`README.md`、`AGENTS.md`在接入阶段作最小必要更新。**main不以`docs/V1.0/`或`docs/V2.0/`承载新旧两套规格，也不迁入本`HANDBOOK-PLAN.md`作为开发必读文档。** 若最终规格在P1～P4有合理拆并，以上只保持职责和覆盖要求，不把P0文件名当作固定数量。

### 6.2 最终手册必须独立可用

最终main每份正式规格必须在其主定义/合同内完整写明实施所需的已确认业务行为、接口、字段/精度、状态/事务、资金/订单安全、失败和恢复、界面结果与可执行验收；同一关键规则只在主文件完整定义，其他文件通过main内有效引用协作。**不能把“阅读docs/replan的planning/DECISIONS或旧V1规格”作为代码实现的必需前置。**

允许在来源与审查信息中引用`qsp-v1`、`docs/replan`及固定SHA，但这些链接只用于追溯决定和历史证据，不得成为正文缺失的技术规范。正式文档的相互引用应指向main内实际存在的`docs/`路径；若引用保留在编制分支的计划ID、RD/IRR、L15/L16等编号，必须在main正式质量规格中提供其**完整可操作的测试要求**，而非仅保留去另一分支阅读的引用。

### 6.3 未来的集成、审核与合并步骤

仅当P5整套手册的**准确源提交、完整文件清单及独立审核范围**均固定并通过后，才另行请求Human授权执行以下独立集成（不自动随P5放行）：

1. **现场核验**：重新读取最新`main`远端、本地工作树、未提交/未推送提交、分叉和未识别成果；固定当前main基线与审核通过的`docs/replan`源提交/正式规格清单。任何差异或未知文件先查明，不覆盖。
2. **建立独立集成分支**：从核验过的最新main新建文档集成分支，不直接改main，不merge整个docs/replan，不reset、clean、强推或改写Git历史。
3. **仅迁入正式文件**：按获批清单将`docs/V2.0/`中的正式架构、四核心合同、七模块及经批准的合理拆分规格、质量规格和实施计划映射到`docs/`根结构；不携带HANDBOOK-PLAN、planning、STATE、DECISIONS、无关草稿、空占位或旧历史规则。
4. **定向处理旧文档**：先列出该集成分支对应main树中**真实存在的旧V1文件准确清单**，逐项确认来源、被替代范围及是否存在未知/非V1文件；只删除经核验且获准退出的旧V1开发规格，不静默删除其他文档，不在main再次归档V1。qsp-v1、docs/replan及Git历史保持原样。
5. **重建导航及路径**：在main内重建`docs/README.md`，最小更新根`README.md`/`AGENTS.md`及开发入口；适配相对路径/锚点、正式版本身份及部署/构建前置说明，确保没有V1规格效力冲突或指向缺失planning的规范性链接。
6. **独立完整性验收**：以main文档树本身为唯一开发规范核对七模块全部首版能力、跨模块事实权威、前后端/数据库/恢复/安全、RD-01～15、IRR-001～008及PLAN-015/016新增测试；检查所有正式链接、开发顺序、构建前提、旧V1文件退出范围和Git差异。Codex文档自检不等于独立Human审核。
7. **等待Human决定**：提交独立审核结果及准确集成分支HEAD、源SHA和文件增删清单；仅在本人明确批准后由获准流程合入main，且不因文档接入自动创建、运行或授权业务代码/私有账户/真实交易。

**停止与权限**：本节只是未来集成合同，**不授予当前P0任何main写入、V1文档删除、目录迁移、开发或账户操作权**。P0仍仅完成本编制计划及必要导航状态接续，在独立文档审核处停止；P1、P5及main集成分别需后续相应授权。

<a id="coverage"></a>
## 附录 A｜七模块已确认首版能力及排除项

下表按当前产品规划**正向能力和重要异常**建立首轮覆盖。列中的文件路径均相对 `docs/V2.0/`；“来源”引用现行 planning 的模块章节。此表是**编制阶段的覆盖索引，不是新功能编号或代码实现状态**。Codex 入库前应逐章核查七份最新模块正文，补齐任何此表遗漏的已确认首版能力；新增行应指定唯一主要实现位置和必要关联，而不是新增一套规则。

### A.1 Market

| 临时ID | 已确认首版能力／责任 | 主实施规格 | 相关合同与验收 | 产品来源 |
| --- | --- | --- | --- | --- |
| MKT-01 | BTCUSDT现货实时供数、15m根、必要1s前缀与行情有效性 | `modules/MARKET.md` | `contracts/MARKET-DECISION.md`；RD-01～03、13 | `qsp-market.md` §§1–3 |
| MKT-02 | 按需历史获取、数据范围/来源/时间单位/覆盖与断点判定 | `modules/MARKET.md` | `architecture/API.md`、`architecture/PERSISTENCE.md`；IRR-001 | Market §§2–3、§5 |
| MKT-03 | 完成根与形成根、相邻根、零成交/缺行/旧价承接、同根quote金额 | `modules/MARKET.md` | `contracts/MARKET-DECISION.md`；RD-01～03 | Market §3；Strategy §3 |
| MKT-04 | 无效/过期/部分覆盖/断连、单次历史有界重试与持续实时受控重连、受影响动作限制 | `modules/MARKET.md` | `architecture/OPERATIONS.md`；IRR-001 | Market §3 |
| MKT-05 | 实时与历史缓存复用、回收、停用、重启丢缓存，正式证据不能丢 | `modules/MARKET.md` | `architecture/PERSISTENCE.md`；RD-05、15 | Market §4 |
| MKT-06 | 只读行情、按现行方式另存数据集、固定输入与删除/引用边界 | `modules/MARKET.md`（保存数据集与生命周期衔接见Backtest） | `architecture/FRONTEND.md`、`modules/BACKTEST.md`；RD-15 | Market §§2、4–5；Backtest §2 |

### A.2 Strategy

| 临时ID | 已确认首版能力／责任 | 主实施规格 | 相关合同与验收 | 产品来源 |
| --- | --- | --- | --- | --- |
| STR-01 | 新建/复制/编辑、启用/禁用、归档及恢复、保存自动校验、查看影响、本人确认应用、版本历史查询及来源保存 | `modules/STRATEGY.md` | `architecture/API.md`、`architecture/FRONTEND.md`、`architecture/PERSISTENCE.md` | `qsp-strategy.md` §2 |
| STR-02 | 同/跨策略两份合法版本，只读先看变化再看完整语义差异 | `modules/STRATEGY.md` | `architecture/FRONTEND.md`；PLAN-016补充用例 | Strategy §2；PLAN-016 |
| STR-03 | 首版 EMA/SMA、S01/S03/S08 的合法绑定、初始化、相邻根与同根quote | `modules/STRATEGY.md` | `contracts/MARKET-DECISION.md`；RD-01～03 | Strategy §3 |
| STR-04 | 形成根/完成根准确推进；输入不足、未知、等值、重复完成 | `modules/STRATEGY.md` | `contracts/MARKET-DECISION.md`；RD-01～04 | Strategy §§3–4 |
| STR-05 | 买入AND/OR/加权投票、活动权重、三态、必要嵌套和必选限制 | `modules/STRATEGY.md` | `contracts/MARKET-DECISION.md`；RD-04 | Strategy §4 |
| STR-06 | 六类机会控制、冷却/次数/分布、在途参考/成交均价及本笔预占复用 | `modules/STRATEGY.md` | `contracts/ORDER-ECONOMICS.md`；RD-04～05 | Strategy §5 |
| STR-07 | 每轮多旧仓独立退出、最多一项有效新买、同轮资金快照与无新仓再卖 | `modules/STRATEGY.md` | `contracts/MARKET-DECISION.md`；RD-05 | Strategy §7 |
| STR-08 | 固定/浮动止盈二选一、最低净盈利、峰值/激活、份额与部分成交后的剩余退出 | `modules/STRATEGY.md` | `contracts/ORDER-ECONOMICS.md`；RD-05、11、补充用例 | Strategy §6；PLAN-016 |
| STR-09 | 默认15秒可配置的正式轮、完整判断依据、存储未知不下交、读取不消耗状态 | `modules/STRATEGY.md` | `architecture/PERSISTENCE.md`、`architecture/RECOVERY.md`；RD-05 | Strategy §7 |
| STR-10 | 旧仓接续、新配置应用、停买/暂停/重启、峰值和计数可靠恢复 | `modules/STRATEGY.md` | `architecture/RECOVERY.md`；RD-05、12 | Strategy §7 |
| STR-11 | 实时判断输出默认关闭、打开自动显示、约200行临时预算、正式证据不受影响 | `modules/STRATEGY.md` | `architecture/FRONTEND.md`、`architecture/OPERATIONS.md`；PLAN-015用例 | Strategy §7、COMMON日志 |

### A.3 Portfolio

| 临时ID | 已确认首版能力／责任 | 主实施规格 | 相关合同与验收 | 产品来源 |
| --- | --- | --- | --- | --- |
| POR-01 | 原授权资金、固定预算/目标组容量与运行中增减核查、可用本金与留存盈利分离 | `modules/PORTFOLIO.md` | `architecture/FRONTEND.md`、`architecture/API.md`；RD-05、10 | `qsp-portfolio.md` §§2、6 |
| POR-02 | 组/逻辑买入/管理份额与原责任、预占和持仓数量排他、不重复占用 | `modules/PORTFOLIO.md` | `contracts/ORDER-ECONOMICS.md`；RD-06～09 | Portfolio §§1、3–4 |
| POR-03 | 当前行情估值、权益/现金流中性回撤及原高点可靠状态 | `modules/PORTFOLIO.md` | `contracts/MARKET-DECISION.md`、`architecture/PERSISTENCE.md`；RD-12 | Portfolio §2 |
| POR-04 | BTC 买费影响净数量与成本；按管理份额保存成本、尾量与锁定 | `modules/PORTFOLIO.md` | `contracts/ORDER-ECONOMICS.md`；RD-06、08、11 | Portfolio §§3–4 |
| POR-05 | 真实部分卖出及时核清、GTC剩余占用、组责任不能仅凭回款释放 | `modules/PORTFOLIO.md` | `contracts/ORDER-ECONOMICS.md`；RD-09～10 | Portfolio §5 |
| POR-06 | 本金周转、盈利留存、不自动复投、亏损减少本金，精确十进制归属 | `modules/PORTFOLIO.md` | `architecture/PERSISTENCE.md`；RD-10～11 | Portfolio §5 |
| POR-07 | 费用补充/原结算真实更正、只应用一次差额、不能虚增现金 | `modules/PORTFOLIO.md` | `contracts/ORDER-ECONOMICS.md`；RD-08、11 | Portfolio §5.4 |
| POR-08 | 人工结算/资金调整操作、冲突时资源核查与保留未知责任 | `modules/PORTFOLIO.md` | `architecture/API.md`、`architecture/FRONTEND.md`、`modules/TRADING.md`；RD-09 | Portfolio §6 |
| POR-09 | 主界面按逻辑买入/持仓、成本费用/占用按需展开；异常与可用性如实解释 | `modules/PORTFOLIO.md` | `architecture/FRONTEND.md`；集成UI测试 | Portfolio §7 |
| POR-10 | 重启不重置本金/组/成本/锁定/可信高点；缺证保护受影响动作 | `modules/PORTFOLIO.md` | `architecture/RECOVERY.md`；RD-12 | Portfolio §6.3 |
| POR-11 | 当日买入金额与可选次数限制；日界按Asia/Shanghai，未知及未完买入仍占额度 | `modules/PORTFOLIO.md` | `architecture/API.md`、`architecture/PERSISTENCE.md`；资金限额/跨日夹具、RD-05/07 | Portfolio §2.2、PLAN-009 |
| POR-12 | 当日已实现净亏损及现金流中性资金权益回撤：限制新买、保存可信高点与恢复条件 | `modules/PORTFOLIO.md` | `contracts/ORDER-ECONOMICS.md`、`architecture/RECOVERY.md`；真实成交/现金流/重启/解锁测试 | Portfolio §§2.2–2.4 |
| POR-13 | 可选总浮亏保护（默认关闭）与触发后的本人明确恢复，不与普通余额不足等同 | `modules/PORTFOLIO.md` | `architecture/FRONTEND.md`、`architecture/API.md`、`architecture/RECOVERY.md`；生效配置/来源可信性测试 | Portfolio §2.2 |
| POR-14 | 运行中授权资金/目标组容量调整、增减与并发新买资金竞争，不要求先停机 | `modules/PORTFOLIO.md` | `contracts/ORDER-ECONOMICS.md`、`architecture/API.md`、`architecture/PERSISTENCE.md`；资金守恒/冲突用例 | Portfolio §§2.1、6.2、8.2 |
| POR-15 | 人工锁定/解锁及后续同逻辑买入到账承接锁定，不释放原责任 | `modules/PORTFOLIO.md` | `architecture/FRONTEND.md`、`architecture/API.md`、`architecture/RECOVERY.md`；锁定/换方案/重启/尾量回归 | Portfolio §§4.3、6.1 |
| POR-16 | 原买单仍有效、后续到账、独立份额及未完组责任：核清回款不等于组空闲 | `modules/PORTFOLIO.md` | `contracts/ORDER-ECONOMICS.md`、`architecture/PERSISTENCE.md`；RD-06/08/09/12及份额续接 | Portfolio §§1、3–5 |

### A.4 Trading

| 临时ID | 已确认首版能力／责任 | 主实施规格 | 相关合同与验收 | 产品来源 |
| --- | --- | --- | --- | --- |
| TRD-01 | 正式候选或人工意图→稳定原请求→发送前检查/预占→唯一提交 | `modules/TRADING.md` | `contracts/ORDER-ECONOMICS.md`、`architecture/PERSISTENCE.md`；RD-07 | `qsp-trading.md` §2 |
| TRD-02 | 自动买 LIMIT IOC、自动卖 LIMIT GTC、人工卖 LIMIT GTC，价格数量过滤器 | `modules/TRADING.md` | `architecture/API.md`、`architecture/SECURITY.md`；RD-06、09、IRR-004 | Trading §3 |
| TRD-03 | 原请求未知、查原单不重发，查询未覆盖/查无/响应丢失与安全保存 | `modules/TRADING.md` | `architecture/RECOVERY.md`；RD-07 | Trading §4 |
| TRD-04 | 人工与自动同份额互斥，旧预览/确认失效、撤中成交、精确取消授权 | `modules/TRADING.md` | `contracts/ORDER-ECONOMICS.md`；RD-09、12 | Trading §§2、4、6 |
| TRD-05 | ONLY_NEW、EXPIRE_TAKER及交易所支持能力的实际适配边界 | `modules/TRADING.md` | `architecture/SECURITY.md`；IRR-004、RD-12 | Trading §§4、8 |
| TRD-06 | 原请求/订单/成交/真实费用唯一事实，自动/人工/补查同链、重复去重 | `modules/TRADING.md` | `contracts/ORDER-ECONOMICS.md`；RD-06、08 | Trading §5 |
| TRD-07 | 成交资产/数量/价格/经济顺序、费用资产与费状态、第三资产缺证 | `modules/TRADING.md` | `architecture/PERSISTENCE.md`；RD-06、08、11 | Trading §5 |
| TRD-08 | 实际补费与可证更正提供给Portfolio唯一核算，不另造成交 | `modules/TRADING.md` | `contracts/ORDER-ECONOMICS.md`；RD-11 | Trading §5 |
| TRD-09 | 正常停止、策略切换、重启/断连及灾后只读；有责任继续接收事实 | `modules/TRADING.md` | `architecture/RECOVERY.md`；RD-12 | Trading §6 |
| TRD-10 | 订单进度统一摘要/成交费用展开、未知/核清独立呈现 | `modules/TRADING.md` | `architecture/FRONTEND.md`、`architecture/API.md`；PLAN-016用例 | Trading §1、§5 |
| TRD-11 | 模拟执行适配与真实适配严格隔离，并共用模拟合同 | `modules/TRADING.md` | `contracts/SIMULATION.md`；RD-13 | Trading §7 |
| TRD-12 | 人工限价结算的初始可配置5%低价提醒、参考不足暂缓、本人可确认亏损 | `modules/TRADING.md` | `architecture/FRONTEND.md`、`architecture/API.md`；价格参考失效/阈值等号/输入修改用例 | Trading §§3.3、9–10，PLAN-011 |
| TRD-13 | 紧急批量取消受管委托：先确切清单与本人确认，再逐单复核、逐单回执 | `modules/TRADING.md` | `architecture/API.md`、`architecture/RECOVERY.md`、`architecture/SECURITY.md`；撤中成交/未知/账户隔离用例 | Trading §6.2 |
| TRD-14 | 停买、停全部自动动作、禁全部新单、禁交易所写入及灾后只读的不同许可与解除 | `modules/TRADING.md` | `architecture/SECURITY.md`、`architecture/RECOVERY.md`、`architecture/FRONTEND.md`；RD-12及状态转换用例 | Trading §6.2 |

### A.5 Account

| 临时ID | 已确认首版能力／责任 | 主实施规格 | 相关合同与验收 | 产品来源 |
| --- | --- | --- | --- | --- |
| ACC-01 | Binance 专用交易用途的账户绑定、权限与凭据保护，不要求空账户 | `modules/ACCOUNT.md` | `architecture/SECURITY.md`、`architecture/API.md`；IRR-004～005 | `qsp-account.md` §2 |
| ACC-02 | 外部余额、委托、成交、资金及可见事实的来源/时效/账户环境作用域 | `modules/ACCOUNT.md` | `contracts/ACCOUNT-RECONCILIATION.md`；RD-08 | Account §3 |
| ACC-03 | 一个有界核对流程、可靠读存覆盖与业务核清进度分别维护 | `modules/ACCOUNT.md` | `contracts/ACCOUNT-RECONCILIATION.md`；RD-08 | Account §4.1 |
| ACC-04 | 不连续分页、补查、缺费/未决、重复消息、安全的继续读存 | `modules/ACCOUNT.md` | `architecture/PERSISTENCE.md`、`architecture/RECOVERY.md`；RD-08、12 | Account §4 |
| ACC-05 | 外部人工交易/资金活动及差异核查，不用外部余额补写资金账本 | `modules/ACCOUNT.md` | `contracts/ACCOUNT-RECONCILIATION.md`；RD-08、11 | Account §5 |
| ACC-06 | 不可信范围的动作限制、对无关可靠事实继续读存与核算 | `modules/ACCOUNT.md` | `architecture/SECURITY.md`、`architecture/RECOVERY.md`；RD-08、12 | Account §§3–5 |
| ACC-07 | 停用、解绑、历史解释与敏感信息保护；灾后来源不足只读 | `modules/ACCOUNT.md` | `architecture/FRONTEND.md`、`architecture/RECOVERY.md`；RD-12 | Account §6 |
| ACC-08 | 密钥更换/停用：先证实同账户与权限，失败保留原可信来源，历史与秘密分开 | `modules/ACCOUNT.md` | `architecture/SECURITY.md`、`architecture/API.md`、`architecture/RECOVERY.md`；换钥竞态/错误账户/禁写测试 | Account §§2.3、6.2 |
| ACC-09 | 外部BTC/USDT/费用资产、非QSP委托与真实人工成交的来源/差异/归属，不自动认领 | `modules/ACCOUNT.md` | `contracts/ACCOUNT-RECONCILIATION.md`、`architecture/FRONTEND.md`；RD-08/09/12 | Account §§2.2、3、5 |
| ACC-10 | 绑定停用、归档、解除及未完资金/真实尾量/未知责任保留；删除秘密不等于交易所撤销 | `modules/ACCOUNT.md` | `architecture/SECURITY.md`、`architecture/PERSISTENCE.md`、`architecture/RECOVERY.md`；停用/解绑重放测试 | Account §6.2 |
### A.6 Backtest（含原 Experiment 已纳入能力）

| 临时ID | 已确认首版能力／责任 | 主实施规格 | 相关合同与验收 | 产品来源 |
| --- | --- | --- | --- | --- |
| BKT-01 | 选择并固定历史数据集、完整覆盖/纠正/删除/引用与复现限制 | `modules/BACKTEST.md` | `contracts/MARKET-DECISION.md`、`architecture/PERSISTENCE.md`；RD-13、15 | `qsp-backtest.md` §2 |
| BKT-02 | 单次回测、固定初始输入、完整盘中可知时序、成交/估值和期末不强平 | `modules/BACKTEST.md` | `contracts/SIMULATION.md`；RD-13 | Backtest §§3–4 |
| BKT-03 | 结果解释、未完成/受限/失败状态、成本与证据引用 | `modules/BACKTEST.md` | `architecture/FRONTEND.md`；RD-13、15 | Backtest §4 |
| BKT-04 | 参数比较对合法候选独立执行、不共享可变经济/指标状态 | `modules/BACKTEST.md` | `contracts/SIMULATION.md`；RD-14 | Backtest §5 |
| BKT-05 | 两段滚动验证、默认28/7日模板、前段选择/后段验证的独立时序 | `modules/BACKTEST.md` | `contracts/SIMULATION.md`；RD-14 | Backtest §6 |
| BKT-06 | 窗口/候选结果合规比较、失败与无交易候选、非复利合计、来源可追溯 | `modules/BACKTEST.md` | `quality/FAILURE-CASES.md`；RD-14 | Backtest §§4–6 |
| BKT-07 | 历史执行槽/队列/资源预算、并行压力、安全取消、可信恢复/新运行重跑和输入保留 | `modules/BACKTEST.md` | `architecture/OPERATIONS.md`、`architecture/RECOVERY.md`；RD-14～15、IRR-007～008 | Backtest §§2、4.1、7 |

### A.7 Shadow

| 临时ID | 已确认首版能力／责任 | 主实施规格 | 相关合同与验收 | 产品来源 |
| --- | --- | --- | --- | --- |
| SHD-01 | 新建场次选定且固定一份合法保存策略版本、独立虚拟初始资金 | `modules/SHADOW.md` | `contracts/SIMULATION.md`；PLAN-016用例 | `qsp-shadow.md` §§1、4 |
| SHD-02 | 接入实时行情，按真实收到、快照与可知截止判断，不倒插过去事实 | `modules/SHADOW.md` | `contracts/MARKET-DECISION.md`、`contracts/SIMULATION.md`；RD-13 | Shadow §2、§4 |
| SHD-03 | 与实盘隔离的订单、持仓、费用假设、计数、峰值、证据与结果 | `modules/SHADOW.md` | `architecture/SYSTEM.md`、`architecture/PERSISTENCE.md`；RD-13～14 | Shadow §§1–2、5 |
| SHD-04 | 停买、暂停、停止、终止、恢复和唯一活动名额；无证据不释放责任 | `modules/SHADOW.md` | `architecture/RECOVERY.md`；RD-12～13 | Shadow §§3–4 |
| SHD-05 | 规则改变必须先按原场收口再开新场，不继承原可变经济状态 | `modules/SHADOW.md` | `architecture/FRONTEND.md`；PLAN-016用例 | Shadow §4.2 |
| SHD-06 | 结果/未卖仓快照/正式判断证据保留、状态与异常解释 | `modules/SHADOW.md` | `architecture/FRONTEND.md`、`architecture/PERSISTENCE.md`；RD-13、15 | Shadow §5 |

### A.8 共性、界面、接口、可信保存与运营

| 需落地的共性能力 | 主要实现文档 | 相关验证 |
| --- | --- | --- |
| 个人本地单体、服务启动关闭与运行模式隔离；不引入未授权多角色/管理平台 | `architecture/SYSTEM.md`、`architecture/OPERATIONS.md` | 集成场景、IRR-008 |
| 实时运行仪表、行情/策略/资金/交易/核对、回测与Shadow等界面可见状态 | `architecture/FRONTEND.md`；相关模块规格 | 页面状态矩阵和用户流测试 |
| 前后端配置、查询、保存、确认、人工命令、实时订阅及错误状态 | `architecture/API.md` | 契约测试、并发/幂等测试 |
| 所有跨模块稳定身份、十进制精度、状态转移、数据迁移、备份与可靠恢复证据 | `architecture/PERSISTENCE.md` | RD-05～12、15、IRR-002～005 |
| 私有密钥/签名、账户环境隔离、实际许可和限流/时间漂移、安全拒绝 | `architecture/SECURITY.md` | 离线适配/私有只读待验、IRR-004～005 |
| 正常停止、主动暂停、保存结果未知、交易未知、重启、灾后只读与完整恢复 | `architecture/RECOVERY.md` | RD-05、07～12、15 |
| PLAN-015：判断输出默认关闭；约200行实时文本、约8MiB独立关键事件，仅进程临时保存、重启清空、正式证据不受影响 | `architecture/OPERATIONS.md`、`architecture/FRONTEND.md`，Strategy/Trading各自规格 | UI/内存/恢复/敏感信息测试 |
| 旧的普通已结束操作/恢复摘要与正式证据留存边界；不把临时日志视为账本 | `architecture/PERSISTENCE.md`、`architecture/OPERATIONS.md` | 生命周期、删除/恢复测试 |
| 数据/资金/数量/费用一次经济效果和交易所外部结果不明的边界 | `contracts/ORDER-ECONOMICS.md`、`architecture/RECOVERY.md` | RD-06～12 |
| 官方已公开的接口能力与实际账户可用能力分级；无真实操作权限时使用替身与只读计划 | `architecture/SECURITY.md`、`quality/INTEGRATION-ACCEPTANCE.md` | IRR-004～005；正式授权关口 |

**覆盖完成判据**：以上每行都要从已确认规划条款核到唯一“负责的具体模块规格”，及适用的接口/存储/UI/安全/合同/验收位置；缺项写明缺什么、是否产品决策、是否技术待设计、阻断哪个开发阶段。对于明确无需 UI/持久化的纯计算能力，须明示“不适用及理由”，而不是留空。后续编制期如果发现 planning 中被遗漏的首版能力，补充本表而不是以“文档精简”跳过。

### A.9 覆盖表的身份、唯一责任与后续细化

附录A.1～A.7保留**70条P0计划追踪项**（MKT-01～06、STR-01～11、POR-01～16、TRD-01～14、ACC-01～10、BKT-01～07、SHD-01～06）。这些**两位编号仅在本计划内用于对照**，不是旧功能编号（例如历史`MKT-001`），不是正式需求ID或已开发/验收状态；其中对高风险细节的拆行不意味着新建第二资金、订单或核对权威。

P0仅固定**现行业务来源、唯一主实施规格与关联合同/测试去向**。覆盖表不预设U/D/R编码、全部接口、表和事务。P1～P4每编写一项正式规格，需就该能力在**同一份计划条目或所属规格引用**中，核实并写出：用户入口/前后端API（纯后台注明不适用）、关键状态/持久化与事务（纯计算或可丢临时态注明不适用）、异常与恢复（无独立恢复状态说明原因）、RD/补充测试的确定性验证。缺口必须标待设计/待验证，不能凭计划文件名宣布完成。

跨模块流程按**真实业务主权威**分工：Trading维护稳定原请求、订单、成交与实际费用事实；Portfolio维护预占、持仓成本、本金/盈利及结算经济应用；Account维护外部观察、覆盖缺口与业务核清；Strategy维护正式判断；Market维护行情；Backtest维护共同模拟模型，Trading实现共享模拟执行，Shadow维护独立场次。每模块写自己可实施的输入输出和失败交接，不因跨越多个模块就另建总业务模块。P4复核所有计划ID与实际规格章节/验收证据的闭环，P5才判定手册是否完整可开发。

重点对照：POR-11～16的业务日界、回撤/可选浮亏、运行中资金竞争、锁定与后续到账；TRD-12～14的人工5%提醒、紧急批量取消和分级禁写；ACC-08～10的换钥、外部资产、停用/解绑。全部属于现行七模块首版范围，不新增功能。

### A.10 首版明确排除项：防止旧方案潜回

以下不是新的功能待办；相关文件应在“适用范围/排除”中准确说明，不得偷偷提前建设兼容入口。若产品决定后来明确改变，另作受控追溯。

| 已确认不纳入当前首版/不再采用 | 具体限制与溯源 |
| --- | --- |
| Strategy 额外九类独立指标、参考的14项信号 | 首版只交付 EMA/SMA、S01/S03/S08 所需能力；不建设额外通用指标平台、空配置、空测试或代码框架（PLAN-014） |
| Strategy 自定义卖出条件组与止盈 AND/OR 扩展 | 首版每策略固定或浮动止盈二选一；未来方向不转成空接口/兼容层（PLAN-016） |
| 旧评分、颜色、研究晋升/自动择优平台 | 已取消或未纳入；不借只读版本比较或滚动验证恢复旧产品（Strategy、PLAN-016） |
| Shadow 场内策略热切换/暂停待应用/多版本阶段执行 | 每场唯一固定策略版本，换规则须合规收尾并创建新场（PLAN-016） |
| Experiment 作为独立第八模块 | 参数比较与滚动验证均由 Backtest 负责（planning/README） |
| 利润自动复投、第二资金账本、组钱包、普通费用补偿平台 | Portfolio 唯一成本、本金、盈利、结算核算入口；只做真实更正差额（Portfolio、PLAN-016） |
| 实盘 MARKET/FOK 订单、IOC 追价补买、自动拆单/补挂、cancelReplace | 只交付已确认的买 LIMIT IOC、卖 LIMIT GTC 与独立授权取消（Trading、PLAN-011/016） |
| 固定500ms或强制UTC评估相位、伪造缺行/零成交价格 | 由当前真实评估计划与时序决定，数据缺失不能补零伪造（Backtest、PLAN-013） |
| 市场完整历史修订工作台、超出当前范围的行情治理平台 | Market 保持轻量供数及原已选数据集管理，不复活退出的复杂平台（Market、PLAN-003/005） |
| 两类临时日志的独立永久数据库/文件/30天保存 | PLAN-015 新增临时日志只在进程内；原正式证据及其他独立普通摘要规则不受影响 |
| 多人角色/RBAC、微服务、消息总线、第二套核对或模拟引擎 | 个人本地单体，必要接口/存储正确性仍须完整实现（DIR-001、COMMON、PLAN-016） |
| **Portfolio四项额外资金限制** | 已明确退出：**资金使用比例、最低闲置资金、单独BTC成本敞口上限、单独待买数量上限**。不得以默认关闭的隐藏配置或空接口恢复（Portfolio §2.2；PLAN-009） |
| **Portfolio深度持有专用状态** | 不创建专用状态、转化流程或筛选。仍保留历史标记/真实持有时长、正常持仓成本与组责任（Portfolio §4.3） |
| **AI、Research、Evolution及完整研究晋升/企业身份治理** | 不作为当前七模块首版依赖，也不建立Spring AI、独立Research/AI包、OIDC/RBAC治理平台或旧研究晋升服务；必要本地凭据/本人确认仍须完成（COMMON、DIR-001、PLAN-016） |

<a id="testing"></a>
## 附录 B｜RD／IRR 与 PLAN 补充验收

### B.1 RD-01～15（原编号保持，均为未来测试）

| 案例 | 核心保证 | 首要文档 | 关联工程风险 |
| --- | --- | --- | --- |
| RD-01 | EMA/SMA初始化、根推进一次、形成/完成态 | `contracts/MARKET-DECISION.md`、`modules/STRATEGY.md` | IRR-001 |
| RD-02 | S03相邻根而非跨缺根/本根open | `contracts/MARKET-DECISION.md`、`modules/STRATEGY.md` | IRR-001 |
| RD-03 | S08同根quote前缀、零成交、去重/不偷未来 | `modules/MARKET.md`、`modules/STRATEGY.md`、`contracts/SIMULATION.md` | IRR-001、006 |
| RD-04 | 加权上下界与三态、AND/OR、共同账户保护 | `modules/STRATEGY.md`、`contracts/MARKET-DECISION.md`、`contracts/ORDER-ECONOMICS.md` | IRR-001、002 |
| RD-05 | 正式轮同轮顺序、旧仓退出、新买入唯一、保存未知不交付 | `modules/STRATEGY.md`、`architecture/PERSISTENCE.md`、`architecture/RECOVERY.md` | IRR-002、007 |
| RD-06 | 真实IOC部分成交、BTC买费、未用预算与原组责任 | `modules/TRADING.md`、`modules/PORTFOLIO.md` | IRR-002、003、004 |
| RD-07 | 发送前后崩溃、可证未发/可能已发、查原单不重发 | `contracts/ORDER-ECONOMICS.md`、`architecture/PERSISTENCE.md`、`architecture/RECOVERY.md` | IRR-002、005 |
| RD-08 | 乱序/重复/分页缺口/补费、读存与核清分离 | `contracts/ACCOUNT-RECONCILIATION.md`、`modules/TRADING.md`、`modules/PORTFOLIO.md` | IRR-003、005 |
| RD-09 | 自动/人工BTC抢占、撤中成交、旧预览失效 | `modules/TRADING.md`、`modules/PORTFOLIO.md`、`architecture/API.md`、`architecture/FRONTEND.md` | IRR-002、005 |
| RD-10 | 两笔结算950本金/50盈利、费用和批次不变性 | `modules/PORTFOLIO.md` | IRR-003 |
| RD-11 | 补费、真实更正、仅差额一次生效、成本分类正确 | `modules/TRADING.md`、`modules/PORTFOLIO.md`、`architecture/PERSISTENCE.md` | IRR-003 |
| RD-12 | 停止、ONLY_NEW竞态、重启不初始化、灾后只读 | `modules/TRADING.md`、`architecture/RECOVERY.md`、`modules/ACCOUNT.md` | IRR-004、005 |
| RD-13 | 完整后续秒close代理、IOC/GTC、迟到与控制顺序 | `contracts/SIMULATION.md`、`modules/BACKTEST.md`、`modules/SHADOW.md` | IRR-001、006 |
| RD-14 | 候选/滚动窗隔离、调度不变、失败/无交易保留 | `modules/BACKTEST.md`、`contracts/SIMULATION.md`、`modules/STRATEGY.md` | IRR-006、007 |
| RD-15 | 数据集删除未知、固定输入不可重现与正式证据保留 | `modules/BACKTEST.md`、`modules/MARKET.md`、`architecture/PERSISTENCE.md`、`architecture/RECOVERY.md` | IRR-007 |

### B.2 IRR-001～008 工程待验证（均未执行）

| 风险 | 计划归属 | 后续证明方式/停止线 |
| --- | --- | --- |
| IRR-001 市场数据单位/零成交/首成交价 | `modules/MARKET.md`、`contracts/MARKET-DECISION.md`、`quality/TEST-STRATEGY.md` | P01～P08样本回放、重复/乱序/删行/缺口，不能用错价格或假覆盖 |
| IRR-002 稳定请求/预占/发送边界 | `contracts/ORDER-ECONOMICS.md`、`modules/TRADING.md`、`architecture/PERSISTENCE.md`、`architecture/RECOVERY.md` | 每个持久化与调用边界注入崩溃；未知不重发和资源不双占 |
| IRR-003 真实费用、成本、补费与更正 | `modules/TRADING.md`、`modules/PORTFOLIO.md`、`architecture/PERSISTENCE.md` | 精度、金额/数量守恒、原结算差额和重放一致性 |
| IRR-004 交易所约束/ONLY_NEW/STP/费 | `modules/TRADING.md`、`architecture/SECURITY.md`、`modules/ACCOUNT.md` | 公开过滤器适配与权限分级，关键能力若实际不可用再请 Human 定方案 |
| IRR-005 外部账户覆盖/未决及灾后恢复 | `modules/ACCOUNT.md`、`contracts/ACCOUNT-RECONCILIATION.md`、`architecture/RECOVERY.md` | 分页失败/缺口/重复恢复、无授权/缺来源只读，不以余额配平 |
| IRR-006 模拟时序和控制竞态 | `contracts/SIMULATION.md`、`modules/BACKTEST.md`、`modules/SHADOW.md` | RD-13接收、迟到、暂停与取消参数化，无未来泄漏 |
| IRR-007 固定输入/证据/数据删除 | `modules/BACKTEST.md`、`modules/STRATEGY.md`、`architecture/PERSISTENCE.md` | RD-14/15、保存未知/删后证据、正式输入可重放边界 |
| IRR-008 历史槽与实时处理资源竞争 | `architecture/OPERATIONS.md`、`modules/BACKTEST.md`、`quality/INTEGRATION-ACCEPTANCE.md` | 同机压力、控制延迟、内存/磁盘与正式记录增长，实测失败后限制负载 |

原 `IRR-009` 为历史 `DOC_CLEANUP`，不是第九组工程待验证；由本计划和原净化结果定向解释，不将其改成新的产品/工程阻断。PLAN-015、PLAN-016 的新增检验在 `quality/FAILURE-CASES.md` 中增加扩展用例但不改写原 RD-01～15。


### B.3 PLAN-015／016 补充验收（不重编号 RD）

| 临时测试标签（非RD） | 未来合同与必须检查的失效行为 |
| --- | --- |
| L15-01 | 默认关闭实时判断展示；打开自动显示最新合法正式轮、约200行按完整块淘汰，关闭/关页释放订阅，不漏正式记录。`STRATEGY/FRONTEND/OPERATIONS` |
| L15-02 | 关键事件约8 MiB独立进程缓存、筛选和同源合并；订单/成交/经济结果不误并，慢前端不阻断交易；容量预算须实测。`TRADING/FRONTEND/OPERATIONS/TEST-STRATEGY` |
| L15-03 | 进程重启两类临时日志清空，旧普通独立摘要仍按其已确认期限，未决交易、正式依据和恢复证据不消失；敏感凭据不进入日志。`PERSISTENCE/RECOVERY/SECURITY` |
| L16-01 | 首版仅固定/浮动止盈二选一：规则校验/应用/部分成交/剩余份额/峰值/保护，不创建自定义卖出信号组或隐藏空实现。`STRATEGY/ORDER-ECONOMICS` |
| L16-02 | Shadow同场固定一份版本，暂停/重启仍同版本；换新规则需合规收口、释放名额后新建，不继承可变状态。`SHADOW/SIMULATION/RECOVERY` |
| L16-03 | 同策略/跨策略合法已保存两版本只读语义差异比较；输入语义而非JSON键顺序，不更改应用版本。`STRATEGY/FRONTEND/API` |
| L16-04 | 真实IOC部分成交/费用待核与GTC有效余量在同一订单摘要中正确展开，仍保留唯一成交/结算身份及责任。`TRADING/PORTFOLIO/FRONTEND` |
| L16-05 | Backtest单次/参数/滚动共用基础执行和一份模拟合同，候选经济状态/时钟隔离；不建第二账本。`BACKTEST/SIMULATION` |

上述标签只为P0覆盖索引，**不改变原RD编号、正式产品默认参数或已通过状态**。P1～P4将其写成可重复的测试规格，P5按证据判手册完整，实际运行测试仍需另行授权。

<a id="inheritance"></a>
## 附录 C｜V1 技术与工程结构承接矩阵

**证据范围**：已定向核对 `qsp-v1` 远端树（`d813604…`）、[QSP-00](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/QSP-00-开发总基线-v1.0.md)、[QSP-01](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/QSP-01-后端架构与Spring-Modulith-v1.0.md)、[QSP-02](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/QSP-02-前端架构-v1.0.md)、[QSP-15C](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md)、[QSP-15D](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md)、[实际POM](https://github.com/ddqqbb/qsp/blob/qsp-v1/unx/pom.xml)、[前端package.json](https://github.com/ddqqbb/qsp/blob/qsp-v1/unm/package.json)、[CI](https://github.com/ddqqbb/qsp/blob/qsp-v1/.github/workflows/ci.yml)及[Compose](https://github.com/ddqqbb/qsp/blob/qsp-v1/docker/compose.yml)。区分“V1设计建议”“V1分支真实存在”“V2继承方向”和“V2版本已锁定”；本批**不做依赖解析/构建或修改代码**。

| 承接类别 | V1设计及可核实实际证据 | V2原则与后续责任 |
| --- | --- | --- |
| **直接继承：后端工程方向** | V1实际 `unx/pom.xml` 使用 Java 25、Spring Boot 4.1.1、Modulith 2.1.1、Maven Wrapper、jOOQ、Flyway、PostgreSQL，含 Spring Actuator/测试依赖；实际单Spring Boot应用 `com.qsp` | 沿 Java 25 LTS、Spring Boot、Spring Modulith、Maven/Wrapper、PostgreSQL、jOOQ、Flyway、Actuator、必要Micrometer、JUnit/Spring Test/Testcontainers；具体版本不是V2已验证版。落 `SYSTEM/PERSISTENCE/OPERATIONS/TEST-STRATEGY/IMPLEMENTATION-PLAN` |
| **直接继承：精度与事实权威** | M1验证 BigDecimal ↔ PostgreSQL NUMERIC、十进制 JSON 字符串、时钟及真实PostgreSQL事务；以 Flyway 为迁移权威、jOOQ 由迁移数据库生成 | 保留非浮点经济计算、精度/舍入由所属业务定义、时间单位/来源、NUMERIC/字符串/唯一性。P1/P2形成具体合同及真实PostgreSQL测试；落 `API/PERSISTENCE/ORDER-ECONOMICS` |
| **直接继承：前端工程方向** | V1实际`unm/package.json`包含 Vue3、TS、Vite、Pinia、Vue Router、Element Plus、ECharts、Vitest、Playwright、ESLint、Prettier，锁文件存在；CI有双端验证 | 保留Vue 3+TypeScript严格模式/Vite/Node.js LTS/Pinia/Router/Element Plus/ECharts及测试工具、单一API客户端与REST+SSE方向；具体版本P1核实。落 `FRONTEND/API/TEST-STRATEGY` |
| **直接继承：仓库与构建流程** | `qsp-v1`实际有 `unm/`,`unx/`,`docker/`,`docs/`,`scripts/`、`.github/workflows/ci.yml`、前后端检查脚本、Maven Wrapper、Node lockfile、Testcontainers/Flyway/jOOQ一致性检查 | 保留单Git仓库、可重复构建/数据库迁移验证/真实PostgreSQL集成门槛/双端CI、失败分类与红灯复现；落 `SYSTEM/OPERATIONS/TEST-STRATEGY/IMPLEMENTATION-PLAN` |
| **七模块适配继承：后端包** | V1 `qsp-v1` 的 `com.qsp` 包含11个旧业务包，以及 `common` / **`infrastructure`**；`MODULE-BOUNDARIES.md` 定义 `api/application/domain/internal` 分层、named interface和无环约束。此列是V1历史事实，不重命名旧代码 | V2七个业务包保持 `market/strategy/portfolio/trading/account/backtest/shadow`；保留 `com.qsp.common`，将旧 `com.qsp.infrastructure` 的**V2目标命名**改为 `com.qsp.infra`。`infra/` 仅承担必要的跨模块技术基础设施，不是第八业务模块，不建设通用平台。各业务模块内部按需设 `api/application/domain/internal`，禁止空目录/空类、跨模块访问私有 `internal` 或循环依赖，保留 Modulith/ArchUnit 正反向测试。落 `SYSTEM/PERSISTENCE/TEST-STRATEGY` 与七模块规格 |
| **适配继承：前端目录** | V1 `QSP-02`设计了 `api/components/composables/layouts/router/stores/types/views`；但 `qsp-v1/unm/src` 当前实际主要只有 App、bootstrap、router、views，**不能说整套目录已经完成** | V2按七模块真实页面和交互逐步创建需要的目录，不继承旧治理/AI界面。落 `FRONTEND/API`，P1～P4按模块同步约定UI/API |
| **适配继承：事件与事务** | V1已有Spring Modulith事务事件/ JDBC publication registry及多模块实现；M3保存正式判断与发布同一事务的链路有实证 | 保留可靠事件/明确公共接口方向，但对意图、预占、订单、费用、结算须证明稳定身份、同事务/可恢复边界及至少一次投递下幂等；普通内存事件不等于已完成经济责任。落 `SYSTEM/PERSISTENCE/RECOVERY/ORDER-ECONOMICS` |
| **不再继承：旧模块及业务结构** | V1存在 `ai/research/evolution/experiment` 等历史包、旧评分/研究晋升/深度持有等规划 | 不作为V2七模块业务包或未启用空依赖；已被规划替代的算法、页面和流程不得复活。落 `SYSTEM/FRONTEND`及附录A.10的排除 |
| **不自动继承：旧数据库迁移** | `qsp-v1`最后代码历史包含 Flyway **V001～V023**，这些脚本及数据是V1实现演进事实 | 不把旧迁移文件、已存在账户或旧业务实体当成 V2 新库基线；P1/P2明确新库/既有数据的起点、迁移及保留历史义务，未经授权不修改数据。落 `PERSISTENCE/RECOVERY/IMPLEMENTATION-PLAN` |
| **不再继承：Spring AI及企业身份平台** | QSP-00写过Spring AI；当前已读的V1 `pom.xml` 未列Spring AI，也无已核实可直接移植的生产身份来源 | Spring AI/AI模块不进入首版依赖；不因V1 Issue #78恢复外部OIDC、RBAC、审批治理。保留个人密钥保护、账户绑定和必要本人确认。落 `SECURITY/SYSTEM` |
| **待P1决策：Redis** | V1 Compose确有Redis 8.10.2，并明确非权威；当前已读POM未见Redis生产依赖 | 仅为**待核选项**。P1基于实时缓存/资源、进程重启丢临时日志、单体维护成本给出采用/不采用建议；正式业务事实不可仅存Redis。落 `SYSTEM/PERSISTENCE/OPERATIONS` |
| **待P1/P2验证：版本及真实适配** | V1前端Node 24/npm11/Vite8等、后端Boot4.1.1等是**历史候选版本**，不能替代今天的依赖解析/兼容性/官方接口验证 | P1锁定兼容版本与可重复构建证明；P2固定交易所账号权限、过滤器、ONLY_NEW/EXPIRE_TAKER、费用、时钟、限流的待核能力，真实账户读取/操作另行授权。落 `SECURITY/API/OPERATIONS/TEST-STRATEGY` |

**项目结构目标（目录是实施过程中按需逐渐形成，不在P0创建）：**

```text
qsp/
├── unm/                  # Vue 3前端，视实际模块UI创建子目录
├── unx/                  # 单个Spring Boot + Spring Modulith应用
│   └── src/main/java/com/qsp/
│       ├── market/  strategy/  portfolio/  trading/  account/
│       ├── backtest/  shadow/
│       ├── common/                         # 非业务共用基础类型
│       └── infra/                          # 仅必要的跨模块技术基础设施，非业务模块
├── docker/                # 只放实际所需本地依赖
├── docs/                  # 编制期planning与V2分离；main正式手册按第6节接入
├── scripts/               # 可重复检查与构建
├── AGENTS.md
├── README.md
└── .gitignore
```

**V2命名约定**：本计划及未来 `architecture/SYSTEM.md`、`architecture/PERSISTENCE.md`、相关模块规格和架构测试均使用 `com.qsp.infra`；`com.qsp.infrastructure` 仅作为 V1 历史代码、旧路径或原文证据出现，不视为 V2 待创建目录，也不执行 V1 代码重命名。`infra` 与 `common` 都不是额外业务模块。

不提前创建未用包、空接口、通用消息总线、另一个资金账本、第二套Account核对、第二套回测执行引擎。**后端与前端实际版本锁定是P1证据义务，重大架构改变需Human确认**。

<a id="lessons"></a>
## 附录 D｜V1 开发经验与防返工要求

本表证据主要来自 V1完成报告/Issue/PR及实际代码路径，**区分已证实的失败、当时未完成的限制及V2新增预防要求**。曾经存在的V1 bug不等于本次V2代码已有该bug；V1绿灯/通过不等于当前V2合同已经设计或实现。每项落点都要在P1～P4转换为**具体接口/状态/存储/故障测试**，而不是仅在摘要中引用。

| V1真实证据与事实类别 | 已发现问题/已知限制 | V2防返工合同与将来验收 |
| --- | --- | --- |
| **E01 已证实返工**：[PR #34 R1/R2](https://github.com/ddqqbb/qsp/pull/34)（Fill接收时间和并发身份碰撞） | 同源同经济事实仅本地`receivedAt`变化曾被误拒；并发复用同一`fillId`、但来源键不同的碰撞曾泄漏数据库异常；独立Human要求Rework | `TRADING`/`ORDER-ECONOMICS`/`PERSISTENCE`：明确源身份作用域、业务等价比较不以本地接收时刻当经济身份；重放/补查/重启/并发碰撞应一次应用、类型化冲突，使用真实PostgreSQL冲突与事务测试（RD-08/11） |
| **E02 已证实返工**：[PR #40 初审R1](https://github.com/ddqqbb/qsp/pull/40#pullrequestreview-5469525911)及[同PR修复](https://github.com/ddqqbb/qsp/pull/40#issuecomment-6080487803)、[并发死锁记录](https://github.com/ddqqbb/qsp/blob/d813604e99ee8dca3e5bb22ba01203cdb81f98b7/docs/implementation/WORK-UNIT-LOG.md#L151) | 旧退出流A已有迟到/未核成交，随后新退出B开始；无准确出场意图/订单归属可能把A的Fill计入B。该PR初版绿CI没有覆盖此边界；并另记录并发结算死锁 | `TRADING`/`PORTFOLIO`/`ORDER-ECONOMICS`/`PERSISTENCE`：持续保存退出意图、原订单、管理份额/活动余量的稳定关系；迟到旧Fill不得改写新退出经济状态，原可靠事实仍可核对；并发锁序/回滚/原子应用测试，RD-06/08/09/11 |
| **E03 已证实返工**：[PR #49 R1/R2](https://github.com/ddqqbb/qsp/pull/49) | 仅看最新CLOSED价格可错过中间历史缺口/冲突；无界历史查又造成规格与资源问题 | `MARKET-DECISION`/`MARKET`/`PERSISTENCE`/`TEST-STRATEGY`：来源、完成、连续覆盖、冲突与可知时点结合；有界查询及溢出保守失效，有必要时证明持久连续性依据，P01～P08/RD-01～03、13/IRR-001；**不借此恢复V1全量行情仓库** |
| **E04 已证实缺项+返工**：[Issue #55](https://github.com/ddqqbb/qsp/issues/55)、[PR #56 R1](https://github.com/ddqqbb/qsp/pull/56#pullrequestreview-5480118814)及修订 | 完整持仓利润率曾缺权威实施/验收；后续把Portfolio级历史TradeRecord审计覆盖缺口扩成全局门槛，阻断独立已证实的Position利润率，限制范围过宽 | `PORTFOLIO`/`API`/`PERSISTENCE`：每类已实现/未实现/估算、分子分母、成本/费用、对象范围和可信度要可实现；缺证只影响有依赖的查询/动作，不能把可靠独立值强制变UNKNOWN；真实PostgreSQL端到端和数值断言（RD-10/11） |
| **E05 已证实独立复核差距**：[PR #62 初次Human R1](https://github.com/ddqqbb/qsp/pull/62#pullrequestreview-5496816793) | 单独Portfolio/Strategy绿色测试无法证明真实已应用成交经过持久数据库状态进入Strategy正式判断；补做纵向真实数据链及证据不足路径 | `SYSTEM`/`PORTFOLIO`/`STRATEGY`/`INTEGRATION-ACCEPTANCE`：以真PostgreSQL的 Trading Fill→Portfolio成本/持仓→Strategy输入→正式判断/保存纵向用例作为门槛，同时覆盖无证时HOLD与事务回滚；只靠手工构造上下游对象的测试不得标集成通过（RD-05/06/11） |
| **E06 已证实返工**：[PR #64 R3-01](https://github.com/ddqqbb/qsp/pull/64#pullrequestreview-5497609292) | 必要的中间Peak观察/经济前序缺失时，后续结果不能伪称连续可信，曾需红灯重放及连续性修正 | `STRATEGY`/`PORTFOLIO`/`RECOVERY`/`MARKET-DECISION`：按**V2现行正式15秒可配置评估**及可信输入/保存规则验证激活/峰值/恢复；缺必需观察保守限制，不能补历史峰值或偷引入V1高频目标（RD-05/12、额外峰值缺口用例） |
| **E07 已证实缺项**：[Issue #66](https://github.com/ddqqbb/qsp/issues/66) | V1旧浮动止盈两字段复制到新v2定义时，校验/构造规则不匹配，缺显式字段不能随意推断默认 | `STRATEGY`/`API`/`PERSISTENCE`/`FRONTEND`：保存/复制/只读比较/应用/恢复需核完整**现行**卖出配置，非法或缺证不自动填参；旧V1语义不自动进入V2，也不建立空兼容引擎。PLAN-016首版两种止盈模式测试 |
| **E08 历史未解决来源依赖**：[Issue #69](https://github.com/ddqqbb/qsp/issues/69)、[#72](https://github.com/ddqqbb/qsp/issues/72)、[#78](https://github.com/ddqqbb/qsp/issues/78) | M4-W09缺足够可靠的策略/资金授权/实际金额来源，使真实链前置任务扩大；#78讨论的企业OIDC生产来源未证实，属于旧功能背景 | `ORDER-ECONOMICS`/`ACCOUNT-RECONCILIATION`/`SECURITY`/`PERSISTENCE`：在编码前证明现行个人本地身份/授权、策略版本、预算、金额、账户绑定与发送许可的可追溯来源；缺证时拒发/只读。不从旧OIDC/RBAC/审批平台求解个人产品的来源问题，RD-07/09/12及IRR-002/005 |
| **E09 已证实环境/测试/实施阻断**：[M0报告](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/implementation/M0-COMPLETION-REPORT.md)、[M1报告](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/implementation/M1-COMPLETION-REPORT.md)、[M2报告](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/implementation/M2-COMPLETION-REPORT.md) | Docker访问不可用、旧Playwright文字断言、M1观测缺项、M2指标及异常隔离问题、版本化迁移/生成代码/CI结论与实际运行范围不一致的风险 | `TEST-STRATEGY`/`OPERATIONS`/`IMPLEMENTATION-PLAN`：区分 `ENVIRONMENT_FAILURE/TEST_DEFECT/IMPLEMENTATION_GAP/SPEC_GAP/REGRESSION`；先复现红灯→最小修复→新HEAD测试与CI；不跳过Docker/PostgreSQL、不弱化断言、不按旧测试计数宣称新代码通过；PLAN-015日志与观察能力按真实范围独立验收 |
| **E10 可择优继承的验证资产**：[M1模块边界](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/backend/MODULE-BOUNDARIES.md)、[M3正式判断](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/backend/STRATEGY-EVALUATION.md)、[M3编排](https://github.com/ddqqbb/qsp/blob/qsp-v1/docs/backend/STRATEGY-ORCHESTRATION.md)、[CI](https://github.com/ddqqbb/qsp/blob/qsp-v1/.github/workflows/ci.yml) | Modulith/ArchUnit正反例、可注入时钟、BigDecimal/NUMERIC JSON字符串、Flyway+jOOQ生成一致、PostgreSQL事务/并发、可靠发布与恢复顺序已有真实工程参考；**M3旧指标与买卖算法不直接继承** | `SYSTEM`/`PERSISTENCE`/`TEST-STRATEGY`/`RECOVERY`：重建适合七模块的结构性失败夹具、同机离线替身、正式判断完整保存及纵向故障注入，锁版本并从零迁移核验；避免复制V1旧13模块架构断言、旧V001～V023或旧策略业务规则 |

**证据使用禁令**：不能把 PR 初版绿色CI当成独立Human验收，不能把 PR 被修复解释成V2已通过；V1历史证据若不能确认准确分支、提交或适用范围，应标 `SOURCE_TO_VERIFY`，由Codex在入库时定向读相关评论/源码/测试，不凭用户描述推断唯一原因。M0～M4经验已按必要报告/源码/评论定向阅读，**不是全量代码审计**，不推断项目停止的唯一原因。

### D.1 P1/P2 优先防返工证明

- **纵向最短链路**：Market准确可知→Strategy唯一正式判断并可靠保存→Trading稳定意图/请求→Portfolio预占→Trading外部执行/成交与费用事实→Portfolio唯一经济应用→Account外部对照→重启恢复；每一个持久前后失败点都要能重放。不要求P0写实现字段，但P1/P2写正文必须做到可编码、可测试。
- **账户来源与权限**：专用账户身份/环境、本人已批准资金范围、固定预算、Strategy版本与原判断、原请求、费用和订单查询范围必须分别标示来源和失效条件；不能用业务金额/身份默认值填缺项。
- **技术阻断分类**：设计值不等于实测能力，测试红灯也不等于一定业务缺陷。正式报告必须保留精确版本、红灯证据、修复后同范围测试和对应状态；禁止通过跳过、忽略、调低断言掩盖。
