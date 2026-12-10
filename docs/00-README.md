# QSP V4｜工作说明与协作章程

> P03-MIG-5 正式目录及共同设计定向合入已编制；原P01/P02 HUMAN_PASS仅对应各自已批准基线；P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`，Codex最终定点复核PASS、ChatGPT实际交叉复核PASS，见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)。原批次题注、自检及待认可说明为历史记录；全部工程NOT_EXECUTED，V4整体开发设计已获Human正式验收HUMAN_PASS，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)，实际停点见[WORKFLOW](06-WORKFLOW.md#checkpoint)。 P04-4B已正式联合迁移Backtest/Shadow、P04-A01及M/P/S/T适用接缝，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)；全部工程NOT_EXECUTED，P01～P03固定验收基线保持。

> V4-P01 原共同基础 `HUMAN_PASS` 历史保留；本次按已确认 R01～R10 完成共同基础定向更新，经 Codex 独立审核 `PASS_WITH_NOTES`、N01/N02 最小修订及 ChatGPT 定点复核 PASS，Human 已正式确认本次定向更新 `HUMAN_PASS`。V4-R01～R10 保持 Human 已确认，原阶段部分落实及剩余责任见固定历史（历史出处：`ddqqbb/qsp@463538999a3d4baca578c6ae093998255cc6c7ec:docs/V4.0/05-PENDING.md#p01-integration`），当前正式入口见[联合导航](01-INDEX.md#joint-contract-navigation)，全部技术待验保留。P02 Market + Strategy 接口驱动式功能重编已完成并获Human授权迁入正式目录；Codex 对正式迁移基线独立审核 PASS_WITH_NOTES（0项新增P0/P1、3项P2）；三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS，详见 [WORKFLOW](06-WORKFLOW.md#p02-review-closeout)。V4整体开发设计已获Human正式验收HUMAN_PASS，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)，不是代码开发授权。

QSP 是本人在本机使用的 Binance 多交易对 USDT 计价现货自动交易工具。目标是功能完整、操作方便、正确性可验证，保持单仓库、单后端应用和七个业务模块，不为个人项目引入不必要的企业级系统。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 阅读入口

开发者从INDEX具体功能进入，按需查SYSTEM、唯一DATABASE、DEVELOPMENT及实际owner；当前原PENDING已移除；未来有真实待落实事项时才按原有效范围及移除条件维护临时决议，既有正式主定义不另设第二实现说明。

| 阅读目的 | 入口 |
| --- | --- |
| 行情、数据与图表实现 | [Market 功能索引](01-INDEX.md#market-functions) |
| 策略库、应用、控制及正式判断实现 | [Strategy 功能索引](01-INDEX.md#strategy-functions) |
| 工程、协议、数值、事务及安全 | [共同规范索引](01-INDEX.md#system-navigation) |
| 开发任务与验收 | [设计门槛](04-DEVELOPMENT.md#design-gate) · [验收覆盖](04-DEVELOPMENT.md#acceptance) |
| 正式模块与联合责任 | [正式模块](01-INDEX.md#planned-modules) · [联合导航](01-INDEX.md#joint-contract-navigation) · [待验承接](04-DEVELOPMENT.md#decision-verification) |

- [WORKFLOW｜协作规则与当前停点](06-WORKFLOW.md#checkpoint)：最新有效确认、授权及衔接。
- [INDEX｜总目录与功能导航](01-INDEX.md)：从实际功能找到当前设计。
- [SYSTEM｜系统设计](02-SYSTEM.md)：工程结构、共同协议、安全和恢复。
- [DATABASE｜数据库设计](03-DATABASE.md)：核心数据对象及持久化合同。
- [DEVELOPMENT｜开发指南与验收](04-DEVELOPMENT.md)：编制路线、开发流程、待验和验收。
- [联合主定义导航](01-INDEX.md#joint-contract-navigation)：只定位实际正式owner；原临时决议及移除依据见[WORKFLOW收口记录](06-WORKFLOW.md#p05-close)，原生效和维护规则不变。
- [MARKET｜公开行情与价格证据](modules/market/README.md)：需求、来源、缓存、固定输入及图表。
- [STRATEGY｜策略、正式判断与控制](modules/strategy/README.md)：源策略库、应用快照、计算、机会、止盈止损及关键历史。
- [Backtest｜独立历史数据集与固定任务](modules/backtest/README.md)：历史槽、可靠执行、结果、比较及整体任务删除。
- [Shadow｜实时模拟周期](modules/shadow/README.md)：单资格、实际初始化/START、实时控制、恢复、终结及历史删除。
- [R10｜多交易对独立运行与公共账户架构](01-INDEX.md#joint-contract-navigation)：总体架构、公共资金与 BNB、独立 NAV、周期结束与遗留责任、模拟及技术待验。

V3 是固定已批准的继承设计基线（仅历史追溯；现行开发主定义为本独立V4手册），批准 SHA 为 d6932fe（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e`）。R01 交付边界已获 Human 确认，状态见 原V3 §7（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/VERIFICATION.md#v4-gates`）；现行交付与启用边界见 [04-DEVELOPMENT design-gate](04-DEVELOPMENT.md#design-gate)、[04-DEVELOPMENT implementation-plan](04-DEVELOPMENT.md#implementation-plan)、[04-DEVELOPMENT engineering-checks](04-DEVELOPMENT.md#engineering-checks)、[04-DEVELOPMENT real-gate](04-DEVELOPMENT.md#real-gate)。

V4 按阶段继承并展开固定批准设计。P01～P04正式设计验收均按各自固定基线保持；P05设计阶段已获Human正式验收HUMAN_PASS，P05 CLOSED，见[P05正式验收记录](06-WORKFLOW.md#p05-human-pass)；P06独立首审REWORK_REQUIRED + INCOMPLETE历史保持；F01/F02/F03设计层闭合，B01条件满足，18行现行必要设计覆盖COMPLETE，最终组合独立技术审核PASS_WITH_NOTES；P06 HUMAN_PASS、CLOSED，V4整体开发设计HUMAN_PASS，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)；全部工程NOT_EXECUTED。当前实现主定义按SYSTEM、唯一DATABASE及实际owner，联合验收按DEVELOPMENT；R01～R10及P04-A01按原条件核准并移除临时正文，现行规则及原技术待验仍由正式正文承接；原确认与移除依据见固定历史（历史出处：`ddqqbb/qsp@9c5333f0dbb8901e0abbb11a54b644eb3ac1c892:docs/V4.0/05-PENDING.md`）及[WORKFLOW收口记录](06-WORKFLOW.md#p05-close)。未确认事项不覆盖已批准正文；不得用导航、候选或历史版本拼造第二正式权威。本独立V4手册以本目录正式正文为唯一现行开发依据；原V3固定批准及历次验收仅用于继承保护与历史追溯。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="cooperation"></a>

## 三方协作章程

| 角色 | 主要职责 |
| --- | --- |
| Human | 确定产品目标及重要取舍、授权工作、确认实质设计变化、最终验收。 |
| ChatGPT | 架构顾问；主笔 V4 文档，负责组织、表达、排版、自检及获准的 GitHub 提交；未来代码阶段负责方案评估与独立审核。 |
| Codex | 文档阶段以独立开发者视角审核技术可实施性、遗漏、矛盾及仓库一致性；代码阶段负责提出实施方案、开发、迁移、测试及提交。 |

### 文档阶段

Human 与 ChatGPT 讨论 → 明确必要选择及授权 → ChatGPT 编写、自检、提交 → Codex 只读独立审核实际成果 → Human 与 ChatGPT 处理意见 → 获准修订 → Human 验收。

ChatGPT 不把自己的自检冒称独立审核；Codex 审核时不擅自改写正文，也不因为便于实现而改变产品合同。

确需 Codex 代为落库时另获授权，保持文稿内容和格式，核对差异。

### 代码阶段

完整 V4 经 Human 验收且另获开发授权后，Codex 针对一个有意义的任务先提出具体实施方案；经 Human 审核认可后编码、测试并提交。

ChatGPT 独立核对实际代码、测试及风险，Human 最终验收。具体实施要求见 [DEVELOPMENT](04-DEVELOPMENT.md#implementation-plan)。

审核结论使用 PASS / PASS_WITH_NOTES / REWORK_REQUIRED，明确阻断项、非阻断项及证据；没有实际独立审核不得宣称通过。通过一轮审核不等于 Human 验收，也不自动授权下一阶段。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="authorization"></a>

## 授权与 Git 同步

- 讨论、文档编制/同步、代码开发、真实账户只读核验、试单/试撤、REAL 启用及 main 集成分别授权。最新明确指令决定范围，不从历史任务或本章程推定执行授权。
- 原文档编制阶段使用 `docs/replan`，该冻结源及已批准基线、历史、无关文件保持保护。迁移通过独立CHECK、Codex定向审核和Human明确认可并另获SYNC授权、实际同步回读后，main 的 `docs/` 为独立正式入口；同步前本副本仅为BUILD候选。任务分支由Human明确授权，不凭目标目录推定main写入许可。提交前核实际仓库、分支、HEAD、工作区、暂存区、未推送成果、预期父提交、文件白名单和内容差异；只显式暂存获准文件、运行适用静态检查及必要测试；一次有意义的修订尽量形成一次提交。
- ChatGPT 经授权使用 GitHub 直接提交，正常快进更新，拒绝覆盖意外变化，不强推；提交后以实际远端 HEAD 回读并核对文件、提交范围及受保护分支。没有本地工作区访问时，不宣称本地状态干净或已同步。 仅在取得明确同步授权后推送；回读实际远端SHA及Git Blob。遇未知分叉、范围冲突或安全阻断，保留现场、停止并报告，不自行扩大授权。
- Codex 使用本地仓库前先核对工作区、暂存区、未推送成果及远端；不清理、重置、自动 stash、rebase 或覆盖未知成果。两方不要同时写同一分支；读取审核可以并行。
- 任何实质业务、安全、交易、资金、关键 API 或数据不变量的变化，须说明影响并经 Human 明确确认；普通私有方法、Helper、组件组织不逐个审批。 不读取、输出或提交真实秘密和敏感凭据；真实账户、私有API、发单、撤单及资金操作分别另获明确授权。交付实际变更、检查、提交和同步状态及未解决问题，到授权停点停止。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="maintenance"></a>

## 文档编写与维护原则

1. **最新有效正文即完整设计。** 新增、修改、删除直接作用于正文；不追加修订条款，不保留废弃方案、聊天记录或变更历史供开发者拼接。Git 保存版本演变。
2. **功能集中。** 模块正文以可独立实现的功能为单元，将业务规则、输入输出、REST/SSE/Java 合同、状态、算法、流程、数据操作、页面行为、异常与验收链接置于该功能；SYSTEM 定义共同规范，DATABASE 是核心表及持久化约束的主定义，DEVELOPMENT 是测试/验收主定义。INDEX 只导航。
3. **唯一主定义。** 跨模块只引用真正需要的公开合同；不复制公式、字段、协议或完整状态表，不增加独立追踪平台。业务关联必须保留，但不人为增加文档耦合。
4. **精确导航。** INDEX 负责模块及共同技术导航，模块README负责功能、接口、数据及验收入口。模块目录和正文使用稳定语义锚点；核心表具有独立锚点，测试按功能分组。未编制范围只链接真实存在的骨架及待落实决议，不预建空文档或无效锚点。
5. **按可开发性与风险确定深度。** 简单功能不套空模板；每项可操作功能应有明确接口和页面动作，核心计算须有输入、输出、伪代码、边界及算例，高风险操作必须有准入、状态转换、身份/幂等、原子事务、失败与恢复。用字段表、决策表、流程/时序图直接表达可执行逻辑，不以长段业务说明代替技术合同。各大章节、独立功能组之间采用水平分隔线及明显留白，目标为常见 GitHub 阅读尺寸下约 3 厘米的视觉间距；普通小节不强制增加大间隔。
6. **控制修改范围。** 只更新实际受影响的正文、导航及验收引用；检查链接和真实业务影响，不以减少文件数为由留下矛盾。
7. **最新文稿不等于已批准文稿。** 在编制/审核期间标明有效状态，候选变更不得冒充 Human 决议。未解决合同、未验证责任、已生效的排除约束及必要测试证据不能当作历史清掉。
8. **技术设计先行，机械实现后移。** V4 正文确定 REST Method/URL、请求响应 DTO/条件字段及错误，SSE 事件与接缝，Java 公开接口/核心组件合同，算法、状态与事务顺序，页面操作映射；DATABASE 确定候选表、逐表字段/键/约束/建议类型及索引、生命周期和 ER。最终序列化、Java 类内组织、SQL/物理 DDL、Vue 组件实现、依赖精确版本和测试脚本留在获准的实施方案；不得把业务选择、接口语义、精度与状态设计后移。见 [数据库表设计](03-DATABASE.md#table-design)、[设计门槛](04-DEVELOPMENT.md#design-gate)。

9. **临时决议集中管理。** 新需求、候选规则和已确认待落实事项统一进入按需建立的`05-PENDING.md`，采用稳定V4-Rxx编号、状态索引及独立章节；同一事项仅维护最新内容，实质变更须重新获Human确认。DISCUSSING/CANDIDATE不覆盖批准规则；HUMAN_CONFIRMED仅在准确变更范围内有过渡权威，PARTIALLY_INTEGRATED按实际已落实owner和剩余责任读取。未确认事项只阻断实际依赖范围。按阶段纳入所属正式正文、替换冲突规则、更新数据及验收；全部适用owner、共同设计、数据及验收完整落实并经覆盖核对与相应验收确认后才移除对应事项。没有待落实事项时可移除临时文件及入口，未来需要再建，保原编号不复用，历史由固定Git追溯。INDEX仅导航，不接管PENDING管理或重复业务主定义。本次R01～R10及P04-A01已按原条件获准移除；原编号不复用，后续新增V4-R决议从R11起（P04-A01不另占R编号）。当前临时文件不再存在，未来有真实待落实事项时按需重建。

现行结构为五份基础文档及长期06-WORKFLOW；05-PENDING仅未来有需要时建立；七模块在 modules/{module}/ 内按功能组织 Markdown，不限定总文件数。七模块均已按实际功能迁入各自正式目录；P04 Backtest/Shadow及共同适用接缝已正式迁移，已获Human正式设计验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)，不预建空文件。P01/P02原验收保持，P03设计阶段HUMAN_PASS，准确验收基线及审核历史见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)，当前授权以[WORKFLOW](06-WORKFLOW.md#checkpoint)为准，设计验收不等于工程通过。不另设 contracts、SIMULATION、API、FRONTEND 或历史变更文档。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="communication"></a>

## 聊天沟通规范

| 场景 | 约定 |
| --- | --- |
| 讨论设计 | 说明原设计、实际问题、候选方案、代价和推荐；没有真正决策时直接提出建议。 |
| Human 选择 | 重要问题逐项讨论，不替 Human 确认；已有明确结论不重复询问。需要确认或授权下一任务时，聊天界面支持的情况下优先提供可点击按钮，明确任务与授权范围，点击后发送相应指令，无需复制确认词。按钮出现不代表授权已取得。 |
| 任务安排 | 优先安排有意义、能完整验收的任务，不拆成无价值的小往返。 |
| 审核 | 读取实际 GitHub/本地成果及测试证据，不只复述执行报告；明确未验证范围。 |
| 表达 | 清楚、直接、适度详细；主动指出问题，不盲目迎合，不为个人项目过度设计。 |
| 交付 | 正常使用 GitHub 同步；确需交接包时仅含本次所需最新资料，不混入旧版、缓存及临时脚本。 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="handoff"></a>

## 新会话衔接

新会话先只读核对仓库、目标分支及实际 HEAD，再读 [WORKFLOW](06-WORKFLOW.md#checkpoint)、本文件、INDEX、PENDING（若存在）及当前任务涉及的正文，核对当前状态和待办。不要假设聊天记忆已完整继承。尚未落库的明确决议由 Human 在新会话补充；遇到冲突先说明，未经授权不自行同步。

可使用以下启动词：

> 继续 QSP V4。先只读核对 ddqqbb/qsp 当前获准分支的实际 HEAD；迁移完成并实际同步后读取 main 的 docs/06-WORKFLOW.md、docs/00-README.md、docs/01-INDEX.md、docs/05-PENDING.md（若存在）；迁移期间核固定源、实际候选及当前授权和当前任务相关文档，遵循现行协作章程与最新 Human 指令。核对当前工作状态后继续讨论或审核；未经授权不修改仓库、不启动 Codex、不编码、不操作真实账户。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="current-work"></a>

## 当前工作状态

| 项目 | 状态 |
| --- | --- |
| V3 | V3_DESIGN_BASELINE_HUMAN_PASS；R01 / HUMAN_PASS 已同步，原批准 SHA 保持。 |
| V4-P00 | Human 已认可十二份文档结构、样版格式及最新正文维护方式；允许后续按实际需要修改。 |
| V4-P01 原共同基础（历史验收） | `HUMAN_PASS`。Codex 对 原审核基线 a5dd467（历史出处：`ddqqbb/qsp@a5dd46702ea1b0767b92e5a611bd478c9cd00f67`） 给出 PASS_WITH_NOTES；Human 接受，安全范围消歧及排版按获准方案收口，数据库条件字段及原根键在 P03 完善。原收口自检不冒称新增独立审核；原验收记录不因本次定向更新改写。 |
| V4-R01～R10 | Human原确认保持；P01共同基础定向更新及P02/P03/P04各固定正式设计基线HUMAN_PASS。P05-3及P05-CLOSE均已获Human认可，P05设计阶段HUMAN_PASS，见[P05正式验收记录](06-WORKFLOW.md#p05-human-pass)，[联合导航](01-INDEX.md#joint-contract-navigation)定位真实正式正文，[DEVELOPMENT](04-DEVELOPMENT.md#decision-verification)承接全部原待验；R01～R10及P04-A01原临时正文按获准移除资格收口，原确认及依据见[WORKFLOW](06-WORKFLOW.md#p05-close)。不关闭技术待验；P06独立首审REWORK_REQUIRED + INCOMPLETE历史保持；P06设计审核HUMAN_PASS、CLOSED及V4整体设计HUMAN_PASS，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)。 |
| P01 共同基础定向更新 | `HUMAN_PASS`。Human 已认可编制前 PASS_WITH_NOTES、六项编制 NOTE 及六文件白名单；Codex 对 定向编制审核基线 f3cb086（历史出处：`ddqqbb/qsp@f3cb0860520905f26d0a77762f830cbc47314364`） 独立审核 PASS_WITH_NOTES（0 阻断、N01/N02 两项非阻断 NOTE），Human 接受并授权最小收口。收口提交 f50adc8（历史出处：`ddqqbb/qsp@f50adc8e2d49d82b2b5667c0297a48d91c4aded7`） 完成 REAL/Shadow 停机成交消歧及根 README/AGENTS 入口统一，ChatGPT 自检及实际远端定点复核 PASS（非新增 Codex 独立审核）；Human 正式验收本次共同基础定向更新。全部原技术待验保持。 |
| P02 Market + Strategy | M04/S09临时收口经Human认可，P02正式迁移已获授权并编制完成；81功能、37HTTP/SSE、8组Java37方法、539项验收；Codex 独立审核 PASS_WITH_NOTES，三项P2最小收口、最终定点复核PASS，专项审查PASS_WITH_NOTES获认可；Human正式验收 HUMAN_PASS，验收基线 `0aef202a692f9a393ef09852b6b11569278c1f09`。原P01实质合同及全部后续责任保持。 |
| P03 Portfolio / Trading / Account | MIG-1～5正式编制及迁移成果已获Human认可，MIG-5-N01～03保持；20份P/T/A模块、P02专项及唯一DATABASE已迁入，109功能2194验收84HTTP/SSE及12组71方法（含Strategy附属10）、三owner65表1118字段和原P02十二表保持。首次Codex独立审核及六实验吸纳增量审核的REWORK_REQUIRED历史保留；REV-01/02、INC-01/INC-N01已分别定点复核PASS，最终ChatGPT实际交叉复核PASS。P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`，全部审核历史及证据见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)；不由本行授予后批，全部工程NOT_EXECUTED。 |
| P04 Backtest / Shadow | P04-1～3及4A候选获Human认可，P04-A01方案A已HUMAN_CONFIRMED，P04-4B实际正式合入完成；45功能275本owner验收、37HTTP、55跨owner增补及32Java方法，12新增详细表及原表必要接缝。原独立审核及定点复核PASS_WITH_NOTES、REV-01/02 CLOSED，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)，全部工程NOT_EXECUTED。见[P04联合记录](06-WORKFLOW.md#p04-4b-merge)。 |
| 当前有效授权及停点 | 唯一权威见[WORKFLOW](06-WORKFLOW.md#checkpoint)。P01～P06 HUMAN_PASS、P06 CLOSED，V4整体开发设计HUMAN_PASS，固定设计验收基线 `60de0da49a4fbf91d801bf264144bd84e510ea60`，见[正式验收记录](06-WORKFLOW.md#p06-v4-human-pass)；原DOCS_ONLY最小验收状态同步已完成（固定源 `fe3d571955e99f49e40866791649253514a9fa5b`）。原独立迁移BUILD未审停点为历史；Human现已正式确认V4-MAIN-MIGRATION-PASS迁移设计文档HUMAN_PASS，固定已审核迁移基线docs Tree `a40b1e3111accb573445dc519a1055bb9891fb50`，正式CHECK-RECHECK、Codex独立审核及ChatGPT交叉复核均PASS_WITH_NOTES，原CHECK REWORK_REQUIRED历史保持；本次仅PASS最小状态登记，前述迁移前BUILD候选称谓为历史，实际当前状态及main正式入口条件以本停点和WORKFLOW为准。全部工程NOT_EXECUTED。 |
| 后续 | PASS最小状态登记完成后提交Human认可最终固定候选；main SYNC须另获明确授权、核冻结源及目标父HEAD、按批准范围正常快进及完整远端回读。仅当实际main落地与回读通过后，main的独立docs/为正式入口；实际Git对象及同步证据为准，不由本行预认同步成功。功能增量、实施方案、代码、工程、实验、真实账户/交易分别另行授权，不自动启动；原全部技术待验和安全启用门槛开放。 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="notes"></a>

## 当前待办与备忘

### 待落实设计决议

- V4-R01～R10已获Human确认，现行正式落点见[联合导航](01-INDEX.md#joint-contract-navigation)、原联合验收及NOTE见[DEVELOPMENT](04-DEVELOPMENT.md#decision-verification)。原临时正文已按原条件移除，原决议固定历史及收口依据见[WORKFLOW](06-WORKFLOW.md#p05-close)；不在README复制业务决议。

### 编制及其他待办

- 当前停点及实际授权以[WORKFLOW](06-WORKFLOW.md#checkpoint)为准；原P01/P02 HUMAN_PASS及独立审核记录继续保留；P03 HUMAN_PASS见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)。P03真实业务、逐表数据及联合接缝见[总目录](01-INDEX.md)、[DATABASE](03-DATABASE.md)和各owner正式主定义；不从本行授予后批或代码权限。
- J04 A-01方案B已确认取消历史H转换；原五类经济根、真实无Fill责任效果、request/买入依据条件字段及原精确保护见[开发待验](04-DEVELOPMENT.md#p03-data-detail)。P03独立审核及Human正式设计验收已完成，全部工程验证仍独立且未执行。
- [P04-A01](02-SYSTEM.md#simulation-history-deletion)方案A已HUMAN_CONFIRMED，实际整体历史删除已纳入[共同规则](02-SYSTEM.md#simulation-history-deletion)及两模块功能，未结束/未知/受损未解及必要冲突证据不删；独立审核及定点复核已完成，原工程待验保持。
- P02 Market、Strategy 原HUMAN_PASS保留；P03 Account、Portfolio、Trading已迁入正式模块且设计阶段HUMAN_PASS，共同与详细表设计统一在DATABASE。P04 Backtest/Shadow完整主定义及共同模拟接缝已正式迁移；见[Backtest](modules/backtest/README.md#functions)、[Shadow](modules/shadow/README.md#functions)与唯一DATABASE，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)。

备忘仅保存当前有效信息；处理完直接清理，形成正式设计即归入所属正文。不要将本文件变成任务日志或第二套业务规范。
