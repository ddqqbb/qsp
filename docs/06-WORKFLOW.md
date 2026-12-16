# QSP V4｜协作规则与工作流程

> 本文件是长期协作入口，不是业务技术主定义或变更日志。以 Human 最新明确授权为准；最新有效规则和真实停点优先，历史按固定 Git 追溯。

<a id="start"></a>

## 1. 工作入口

- 仓库 `ddqqbb/qsp`，唯一现行正式开发手册为 `main/docs/`；原 `docs/replan` 为冻结源。先核实际远端分支、HEAD、必要 Git 对象、任务范围及依赖；不得仅凭聊天摘要或旧停点推断状态。
- 先读[项目与协作章程](00-README.md)、[功能索引](01-INDEX.md)、[当前工作状态](#checkpoint)，按任务读取[共同设计](02-SYSTEM.md)、[唯一DATABASE](03-DATABASE.md)、[开发与验收](04-DEVELOPMENT.md)及实际 owner。若存在获准的05-PENDING.md，核实际有效确认与承接范围。无需每轮机械通读全部文件。
- 正式业务、接口、数据、验收以当前实际主定义为准；INDEX只导航。固定历史及候选不是第二实现权威。实际冲突、缺证或远端意外变化先核清，不覆盖未知成果。

<a id="collaboration"></a>

## 2. 三方职责与协作

| 角色 | 职责 |
| --- | --- |
| Human | 确定产品目标、实质业务及重要技术/安全取舍，明确授权，认可方案和阶段成果，最终验收。 |
| ChatGPT | 架构及设计顾问、实际文档主笔；主动核查和轻量优化，编制、静态自检、获准GitHub同步；对Codex实际方案、代码、测试和证据作独立核查，不替Human决策。 |
| Codex | 文档阶段经另行授权独立只读技术审核；代码阶段先提出有意义任务的具体实施方案，Human认可后实施、测试、提交。不得自行改写已批准合同或代替Human验收。 |

**完整工作标准与效率原则（005/008）**：边核查、边设计、边优化、边确认、边落实；以实际正式正文、Git对象、实际成果及证据为依据，不只复述报告或统计数字。主动指出矛盾、缺口、复杂度及不必要平台，说明实际影响和风险；复用已认可的实质成果，只对新增/变化/真实疑点作必要定点核查，不机械重复编制、审核、实验、参考断言或前置流程。按真实依赖组成能完整交付和验收的任务，不拆成无意义小往返；独立无依赖部分可继续。需要确认/授权时提交完整可执行指令；支持交互按钮时，点击直接发送完整认可或授权内容（目标、固定身份、范围、白名单、保护、验证、禁止事项、停点），不发送简短标题、不扩大授权；也接受直接文字回复。按钮出现不代表已经授权。

<a id="authorization-rules"></a>

## 3. 决议、授权及结果判断

| 分类 | 处理 |
| --- | --- |
| A — 产品/业务取舍 | 功能、用户行为、资金/运行规则、删除等实质变化：说明现行规则、问题、可选方案、代价、风险和推荐，必须Human明确确认。 |
| B — 重要技术/安全取舍 | 资金、订单、授权、精度、关键状态/数据不变量、真实恢复、留存、兼容及重要架构变化：提出可行轻量方案及风险，改变合同前必须Human确认。 |
| C — 普通技术细节 | 在已批准合同和授权内主动完成命名、DTO组织、普通类型、分页、复用、文档排版、导航和等价澄清；记录有影响的实际选择，不用C类掩盖A/B实质改变。 |
| D — 需要工程证据 | 真实来源、精度、PG事务与并发、故障、资源、安全、性能等，保留准确待验范围、验证方式及缺证限制。不以确认、文档、Mock或纸面计算冒称验证。 |

- A/B只暂停真实依赖未决选择的部分；确认过的规则直接继承。普通C/D不逐项审批、不自动新增产品决议编号。新决议记录完整有效结论、适用范围、影响及待验，不能只写“同意上条”。
- 按[README维护原则](00-README.md#maintenance)按需建立05-PENDING.md：DISCUSSING/CANDIDATE不覆盖批准规则；HUMAN_CONFIRMED只在准确变更范围有过渡权威；PARTIALLY_INTEGRATED按实际已落实owner与剩余责任读取。仅在所有适用owner、共同设计、数据、验收真实承接并获覆盖核查与相应Human认可后移除；不留永久第二权威。原R01～R10及P04-A01已按条件移除，新增V4-R从R11起，不复用原编号。
- 讨论、文档候选、正式写入/同步、独立Codex审核、实施方案、代码、实验、真实账户只读、试单/试撤、REAL启用、资金操作与main集成分别按明确授权执行；本文件、已验收设计和历史授权均不能自动授予后续操作权限。超白名单或A/B变化先确认。完整授权规则见[README](00-README.md#authorization)。
- 审核结论PASS / PASS_WITH_NOTES / REWORK_REQUIRED，分别写明阻断项、非阻断项、已核证据和未执行范围。自检不等于独立审核，独立审核不等于HUMAN_PASS，设计验收不等于工程通过或实际启用。

<a id="writing-standard"></a>
<a id="plan"></a>

## 4. 开发手册维护

遵循API First + Feature First；参考现行[CHART](modules/market/CHART.md)功能组织，不回到旧界面驱动或单模块巨篇幅方式。

| 事项 | 标准 |
| --- | --- |
| 功能闭环 | 从真实REST/SSE、Java公开调用、内部算法或调度入口展开。稳定功能编号、语义锚点和验收ID；相关功能集中，非每API新建文件。 |
| 简单与复杂功能 | 简单功能直达用途、请求响应、处理/异常、验收；复杂功能写清类型/必填/必要JSON、有序算法、状态、实际读写/事务、未知恢复及验收；伪代码、决策表、时序图按实际需要。 |
| 前端 | 保真实调用者、触发、页面动作、状态和反馈；演示只负责视觉，不反向改变正式业务合同，不强设重复页面映射或流程图。 |
| 共同与owner | SYSTEM为共同协议/架构/事务/安全，DATABASE为唯一详细数据，模块owner为功能及接口/算法主定义，DEVELOPMENT为联合验收和工程待验，INDEX及模块README只作导航及相应功能目录。DTO首次定义后复用，不跨owner复制规则或读私表。 |
| 设计深度 | 明确可实现接口、实际字段、算法、状态、事务和验收。私有代码组织、物理SQL/DDL、最终序列化、Vue实现、精确依赖与脚本在获准实施方案细化，不后移实质业务选择。 |
| 轻量化 | 单程序、单PostgreSQL、七业务模块。按实际职责使用普通类/纯函数/轻量注册、有界共享资源；不为内部计算强设HTTP，不增加无业务必要的平台、独立服务、缓存/状态/账本或每功能线程。正确性保护不可削弱。 |

保持真实symbol/purpose/scope、事实身份、依赖及实际字段。普通编写量参考：简单8～12功能、普通4～8、复杂3～6、高风险1～3；通常1～2紧密相关文件，按真实完整闭环决定而非强制数量。候选与正式正文分离，不预建空文件/无效链接；需临时稿时在获准分支的`_draft/`范围内明确隔离，正式INDEX不列为有效设计。正式合入逐实际目标、原文/Blob、字段、数据及验收语义、引用和实际范围核查，不以计数代替。批次自检实查接口字段及scope、算法、实际数据/事务/状态、异常、引用、原规则与验收覆盖；报告已完成、未完成、阻断、待验、实际证据及下一步。单功能验收随功能，联合验收归DEVELOPMENT；未证明完整承接的责任不删、不关闭。

文档维护流程：Human明确必要选择与授权 → ChatGPT定点核查、完整编制、必要C类优化及自检 → 按授权同步 → 需要独立技术审核时另行授权Codex只读实际审核 → 按实际问题获准最小修订及必要复核 → Human认可/验收。等价维护不自动重走已收口的全量设计流程。

<a id="code-workflow"></a>

## 5. 正式代码开发与审核

V4设计已验收，但正式工程尚未启动。实际任务遵循[开发路线D01～D08](04-DEVELOPMENT.md#development-roadmap)及[实施方案](04-DEVELOPMENT.md#implementation-plan)，该路线本身不授予执行权限。

1. Human明确目标和当前任务的授权范围；核实际基线、依赖与阻断，不先启动编码。
2. Codex提出具体实施方案：实际目标/依赖/白名单及不做事项、正式API/DTO/SSE及前端映射、真实Java包/类/公开接口/算法、数据库DDL/迁移/索引/精确类型/事务锁与恢复、测试场景与命令、风险、缺证、完成及停止条件。普通私有方法、Helper和局部组件不逐个审批。
3. ChatGPT按实际正式设计、代码基线及必要证据审查方案的范围、可实施性、合同一致性、测试及风险，主动提出轻量化与纠正建议；涉及A/B另行确认。Human明确认可实施方案后才编码。
4. Codex按获准方案开发、测试、提交；偏离合同或超范围先停相关部分并报告。交付真实代码差异、测试命令/结果、提交身份、未验范围及实际失败；不能以合成模型/Mock代替所需真实环境。
5. ChatGPT独立核实际代码、测试、Git对象及必要证据，检查受影响合同、接口/字段、精确算法、身份/状态、事务/故障/安全、依赖、验收和风险，不只转述Codex报告；按实际发现定向修订、必要复核。无实际访问证据不得宣称通过。
6. Human最终验收；到明确停点停止。设计修改、后续开发、真实账户验证、试单/试撤与启用均另行授权，不凭模拟结果或已实现功能提前放行。

按[工程验证要求](04-DEVELOPMENT.md#engineering-checks)执行必要纯计算、模块整链、真实PostgreSQL、OS/进程/文件、API/浏览器及独立获准来源测试。独立设计或代码审核、Human认可与真实工程证据分别记录，全部适用P0/D、安全合同及[REAL四层门槛](04-DEVELOPMENT.md#real-gate)保持。

<a id="sync"></a>

## 6. GitHub同步、安全与交付

- 只操作明确获准仓库/分支、实际白名单。同步前核实际HEAD、父提交、Tree/Blob、完整差异、受保护对象及必要检查；能访问本地时核工作区、暂存区和未推送成果，不能访问则不宣称本地干净或已同步。两方不得同时写同一分支，读取审核可并行。
- 仅提交有实际必要的修改；一个有意义任务尽量一次提交。只显式暂存获准文件，正常快进、预期父保护，不强推、不改写历史、不自动stash/rebase/重置/清理未知成果。意外远端变化、冲突或阻断保现场并停止，不能自动覆盖。
- 同步后回读实际远端HEAD、父提交、Tree、实际改动及完整目标正文/Blob，核保护范围。以真实结果记录静态检查/独立审核/工程证据及未验事项，不把本提交自身SHA硬填到同一提交正文。当前任务有实际必要状态变化且获准时更新当前停点；不制造空状态提交。
- 原固定验收、冻结源docs/replan、旧版本、其它分支/代码、独立HTML演示和实验室、真实业务数据保持保护；不新建根AGENTS，不读取、输出或提交秘密。账户、私有API、发撤、资金及实际启用各自独立授权。
- 交付实际成果、差异、检查、提交/同步状态、阻断和NOTE，完成后停止。确需交接包时才生成，仅收最新必要资料和准确证据，不能假定未同步成果已可从GitHub取得。原外部附件不可得时如实注明，按固定身份补证，不假称已读或复算。

<a id="checkpoint"></a>

## 7. 当前工作状态与开放责任

| 项目 | 状态 |
| --- | --- |
| 正式入口 | `main/docs/`。原 R13 专项以 main `3652160b96cad218d5d47738524bd995023dbc2b` 为起点，Root Tree `b1be835620c8744f6e7ac3b4c1a34727bab1d3d9`。当前版本以实际远端 HEAD 为准。 |
| 已完成 | 原P01～P06及V4整体设计、正式main迁移、V4-DOCS-CLEANUP-024、V4-WORKFLOW-CLEANUP、V4-README-CLEANUP、V4-DEVELOPMENT-CLEANUP及V4-TABLE-NAMING-025及V4-R11均HUMAN_PASS；R12亦已获Human最终验收HUMAN_PASS；原固定设计、审核、迁移与维护验收各自独立。 |
| 工程 | 全部NOT_EXECUTED；尚未启动正式代码开发，无活动工程任务、无真实账户或交易授权。 |
| 开放责任 | [验收设计](04-DEVELOPMENT.md#acceptance)、[当前开放合同](04-DEVELOPMENT.md#open-items)、[原决议及NOTE](04-DEVELOPMENT.md#decision-verification)、[B/N/SEC/H-A](04-DEVELOPMENT.md#p05-open-gates)、[P06定点验收](04-DEVELOPMENT.md#p06-fix-verification)、[REAL门槛](04-DEVELOPMENT.md#real-gate)。B-01～04 P0、B-05重要异常、ACCOUNT_UNVERIFIED、CONTRACT_OPEN、CREDENTIAL_MEMORY_UNVERIFIED及全部原D保持；缺证限制实际依赖，不自动关闭。 |
| 当前停点 | [R13-1～5 各阶段](#r13-five)均获 HUMAN_PASS。R13 阶段性收尾，整体未最终验收。停止 R13-6、R13-FINAL 的原实施计划。V5 正在梳理业务，行情阶段小结已认可，其他模块尚未启动。 |
| V5 承接 | 实盘周期与遗留的完整删除、尚未落实的产品取舍、未决候选、跨模块联合核查和工程待验按各自状态移交。既有安全限制继续有效，未决候选不改变现行设计。工作记录仅供讨论，未授权启动 V5 正式编制、独立审核、开发或真实账户操作。 |

R13-1专项设计范围：228功能、3010唯一验收（原27映射、原32及ST-41-T07仍按实际适用语义保护）、148HTTP/SSE、24组145Java方法、82详细表（非最终物理表数）、69场景、52原NOTE、77非编号待验、V-01～20、X-01～31、原决议及安全合同。保持精确原语义、用例和实际owner，不以数量证明等价。

R13-2本阶段实际设计范围：222功能、2841功能级验收、138HTTP/SSE、23组135Java方法、72详细表（非最终物理表数）。AC-06/07/10/19、PF-04/50、TR-35七功能及193条原验收退出活跃目录；AC-22新增24项，原193条逐项处置见[DEVELOPMENT](04-DEVELOPMENT.md#r13-2-acceptance-disposition)。原69场景、52 NOTE、77非编号待验及所有适用P0/D、原映射、固定本金及安全目标继续保护，不能以数量证明已闭合。

### R12最小验收收口及R13专项

R12 Backtest轻量化已获Human认可HUMAN_PASS。本次仅同步原待验收说明，不新发独立审核结论；原R12设计固定正文见[3652160](https://github.com/ddqqbb/qsp/tree/3652160b96cad218d5d47738524bd995023dbc2b/docs)。原一次执行、已开始未可靠终结跨进程失败终结、可靠未开始队列、失败历史整体删除及最小安全证据规则保持；无真实工程通过声明。

R13-PRE-R1定向修订、联合准备自检PASS_WITH_NOTES及PRE-R1-N01～03已Human认可，A05固定周期本金、A01来源确认退出、A03/A04作废、A02/B01～B03保持。R13-1直接以现有owner正式正文重构；PF-06的10条由PF-05-T10～T19实际承接、PF-09的13条由PF-40-T23～T35定向映射；原入口及三张来源/认领/资金流表退役，不提供兼容入口。现有现金本金回收、留存盈利禁复投、实际初始化防重、共享占用与固定E0 NAV/观察更正继续有效。R12最小状态收口不扩大其它变更。31业务路径、13状态路径按本次明确授权，实际变动及Git证据随交付。

### R13-1-N01 定点闭合记录

Human已正式认可原R13-1授权范围实际成果（固定专项HEAD [da1e92ba](https://github.com/ddqqbb/qsp/commit/da1e92ba4b69435c594e040b390a1e83bdb0eae6)、Root Tree 3253c3f75881aa0974d1b1b8f19d03a996d1f152；30业务文件及13状态文件、23项验收映射、三表三HTTP退出、R12 HUMAN_PASS收口），授权仅Market/PRICE、Trading/QUERY及05-PENDING、06-WORKFLOW。N01两业务文件固定行重放实际8+4行，原文件408/430行保持；139条原验收行的ID及原映射保持，其中三条定向修改实际输入/预期；主定义和显式锚保持，未新增业务功能或接口。原BNB历史60秒政策、同时间完整候选及顺序缺证、B-05真实高点/回撤观察闭包、真实遗留固定R/消费/解除及L/I/D、只读与原本人确认分离均保留。两候选Blob完整正文回读一致。N01-NOTE01：PF-44批量只读DTO尚有“原来源及剩余资格”旧措辞，保持该非授权文件原Blob，后续含该路径的获准批次承接；不以旧措辞恢复退役资金来源合同。Human已最终认可R13-1/N01实际成果并授权R13-2。N01-NOTE01已在R13-2获准正文实际定向净化并完成定点承接核查；无独立Codex或工程通过声明。


### R13-2 已获准实施及候选边界

正式基线 docs/r13 `d544f6fa961fa77d11ba0f0e59c9daffb98da539`，Root Tree `7717e7aba9f920d684cdf01d746a383d0ace50be`，Docs Tree `f52c444d1559e1121b2a09ecc8c521b8a4924465`。承接原未发布候选 `15454bbc3da01cc8470b32a4a38ece86238a10c6` 的14份正文（RECOVERY替代RECONCILIATION）；不重新开启PRE。只在获准范围内完成真实账户/资产、真实自身事实及实际不足限制；不增加普通外部流水、人工变化确认、归属或混用管理机制，不改固定本金/NAV及独立安全。候选不得直接发布，实际联合检查、路径及非目标Blob/mode保护、正式基线唯一父提交、正常非强制同步及完整回读均为交付门槛。本阶段获准设计及定点接缝已完成，静态联合结论PASS_WITH_NOTES；下列固定成果及实际SYNC_PASS已获Human最终阶段认可。

续办实际检查：原905219b58a16609b612c27c945869593088deba4未发布候选及结构核查Blob 3db1fe0a27eb3c43a5fc60cb02a33480a56c552e已承接。Human独立授权R13-2-N01仅RISK第13行；实际仅改该行，原199行及其它198行完全保持、36项验收原ID和映射保持，Blob c5194970ef36e3636ba3193ec46a2fcd21bfe5f0。N01 CLOSED。补回原适用来源端点参数/有证分页/流及有界读取/交接、原专项NOTE具体验证目标，纠正固定历史路径、独立恢复/历史价等残留；不增加实质A/B取舍，不修改其余未获准路径。原结构级证据仅用于历史追溯。

R13-2设计联合静态自检PASS_WITH_NOTES。逐份核查51份Markdown真实正文、现行222功能目录、2786主定义验收及55项原P04跨owner增补（55项原行一致）、193项原退役验收逐项处置及全部目标ID；原905219b候选主定义ID/VX映射无漂移。实际12旧Account表退出、2张新表，Account 9张/总72张详细表；12旧HTTP退出、2新实际资产刷新入口，现行138HTTP/SSE；原3旧公开组替换为2窄组，现行23组135方法。源/实际资产/真实事实与经济权威、实际缺口、唯一H、恢复/灾后、旧责任及同库事务原安全合同按实际依赖核；原DEVELOPMENT既有556表项身份、52原编号NOTE、77非编号待验及P0/D开放状态保持，未关闭真实工程责任。实际技术待验沿PENDING及原正式owner；全部NOT_EXECUTED。

实际候选语义及结构核查固定检查点 8a8191941ed9b1bfcb6b68b6ad7f770ce06f1841（未发布，唯一父为正式R13-1 HEAD）；四份逐文件结构审计Blob 0473f0d1f188bd7b9524aaa5d86c5390c38f633b、e02073776d76e3ac0f39f62aa5587790779aa275、ef92b62caa6ba6c64433f6a403ef1ba415bc96c5、c66a8609c43cc2cb53d25a214f2f3c6f01a9ade0。实际最终交付以最终Tree、白名单/Blob/mode、原HEAD保护、唯一父提交、非强制同步及完整远端回读为准，不把候选提交本身当正式结果。

R13-2正式固定验收：[HEAD 1e396039](https://github.com/ddqqbb/qsp/commit/1e39603925fde9bab011fe99b9b22caf81afd054)，Root Tree `c32b0ceae89fba9c23fbe56ff5aa000ed5d87812`，Docs Tree `45ac66f82be9be6473f2a7383b9c8740cb7e13f2`，最终联合核查证据Blob `5c35b45fe63115c354a8f0e2d55d013ddd5eb47a`。Human已认可030实际衔接、32路径白名单、21非目标Blob/mode保护、31份新增/修改正文完整远端回读及正常非强制同步SYNC_PASS，R13-2 HUMAN_PASS正式收口。保全部适用原P0/D/NOTE、原决议及安全合同；工程NOT_EXECUTED。

### R13-3 获准实施及实际阶段交付

以R13-2正式固定验收HEAD及两个Tree为唯一父基线，按Human最新完整授权的27路径上限实施；不另开PRE或状态同步。独立T订单责任、P遗留实际资产及必要真实原根/占用/应用/事实行迁属、实际END同库原子交接、独立引用闭包及后继真实事实，见[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[TR-23](modules/trading/LEGACY.md#tr-23)和[DATABASE](03-DATABASE.md#legacy-data)。不依赖原周期专属历史活行，不复制完整历史/经济，不增加后续实际遗留卖出、撤单、归还、尾量经济或完整删除执行。原222功能、2786主定义及55跨owner验收身份和原193退役映射保持，现73详细表、138HTTP/SSE及23组135Java方法保持。26份实际必要正文，原52文件规模保持，不超27白名单，不新增后续阶段接口或第四用途。联合静态自检PASS_WITH_NOTES：实际END原子交接、P独立资产/T独立订单、必要原根/占用/应用与安全引用迁属、真实后继不依赖旧周期/S管理、原订单完成不清独立资产、公共资源并集与账户安全逐实际合同交叉核查。原E05-N01～05、适用P0/D/NOTE保持开放；真实DB约束/锁序、故障和恢复、真实源与费用/数量、独立存续及实际完整删除执行仍须各适用工程或获准后续阶段验证，全部工程NOT_EXECUTED。该批交付时尚未启动后续阶段。

固定正文核查点 `3681238d101ec047a5e766efd8dc8f84e924a53c`（唯一父R13-2固定HEAD，未发布候选）。四份逐文件原文结构核查证据Blob `356fa84c29d9c49ba46c319f5e0421d4d2781f22`、`71b5218479111a10246bd7e912c9648a3ee0ae8d`、`12e5ad7081075c0e186b84180fd5dbc8910dbe1e`、`6fa167a22df95f889548a9ce14735770f05331db`；实际最终交付须以最终Tree、白名单/Blob/mode、原HEAD保护、唯一父、正常非强制同步及完整远端回读为准。以上为交付前的候选记录，正式同步和验收见下。

R13-3正式固定验收：[HEAD 0e2628b](https://github.com/ddqqbb/qsp/commit/0e2628bc6732ecc80ddee1f8667e1990f6f69005)，Root `567742cf64b0e528b1d7c2b8fe276a46b1ef4189`，Docs `0a06df061db7e869e07668e5e58b9cd163b3882d`，最终静态核查Blob `8a81fb979fa50c9cd3c322614933004895d5130e`，实际同步及回读Blob `4fb8704808a1f02b97384f08e35095671a102b1f`。Human已认可031实际衔接PASS、原R13-3实际26份正文回读一致及SYNC_PASS，R13-3 HUMAN_PASS收口；不另建状态提交。

### R13-4 获准实施及实际阶段边界

以以上R13-3固定正式HEAD/Root/Docs为唯一父基线。Human认可031定点PASS_WITH_NOTES/F01～F07、CHECKPOINT_SYNC_PASS，确认A01=A（独立资产本人部分/全量合法LIMIT GTC，归还仅整笔已核清）及B01=A（新SELL复用唯一真实预占及原E05保护/核查/独立完成，不复制R），认可资产仅卖出/归还、订单按状态撤单/取消/核查/完成、ADJUST详情独立确认、原组件复用/普通读取预览不隐式联网。授权24路径：01-INDEX、02-SYSTEM、03-DATABASE、04-DEVELOPMENT、05-PENDING、06-WORKFLOW；Account README/RECOVERY/SECURITY/SOURCE；Trading README/ACCOUNT-BINDING/EXECUTION/FACTS/LEGACY/LIFECYCLE/QUERY；Portfolio README/CAPITAL/DECISION-INPUT/ECONOMICS/LIFECYCLE/POSITION/QUERY。保护其它28文件Blob/mode，不增文件/业务表/第四用途/独立执行器/定时任务/兼容层；实际共同安全、原193退役映射与全部适用P0/D/NOTE保护，工程NOT_EXECUTED。

联合静态自检PASS_WITH_NOTES：24份实际正文；52文件保持，28非目标原Blob/mode不变，零新增/删除/超白名单。实际核算增23主定义验收，现222功能、2809主定义＋55原跨owner＝2864功能验收、142HTTP/SSE（7 SSE）、23组136Java方法、73详细表。原2786主定义ID及V/X映射保持，193条原退役处置映射逐行保持且目标有效，6134处相对引用零失效。逐实际主定义交叉核对A证据与权限、T真实独立目标/来源及原T-ACCEPT/Claim/Permit/H、原单撤/确证未H关闭、P唯一预占/固定R/实际消费及归还同库原子性、真实根差额及后继、缺口/未知/本人确认/结果复用，保原E05-N01～05、全部适用P0/D/NOTE及工程启用门槛。联合结构证据Blob `4f175b4534b19c06bd16e93bb3377a87cfec2746` 固定核查候选 `42ad4b8fa839e4b46131c483dcc74fc83c6df661`；最终仅定点澄清同一P窄接口的mode类型联合及目录历史口径、承接本核查状态，须另以实际最终Tree/证据、正式唯一父/原HEAD保护、正常非强制同步及全文回读验收。全部工程NOT_EXECUTED。该候选核查未启动独立审核，正式同步及验收见下。

<a id="r13-five"></a>
### R13-5 数量尾量与三用途经济

R13-4正式HUMAN_PASS。固定唯一父 `6cac9a179c6fb3fd1bc2620ed6ee55d017a69091`，Root `17e80ecbddb0ddfefe065d6f72e6e6c6d75c7852`，Docs `dd0a1e776af087a4b73dce7c58647ae10b6db491`。原24路径联合静态自检PASS_WITH_NOTES（证据 `e7343fe26499a79d555cb548136e95bb228c53bb`）、正式SYNC_PASS及24份回读（证据 `173f84236a11c0ba746ddebce50a6796737c1d73`）已获Human认可。

Human确认R13-5-A01=A、B01=A，授权38路径上限内必要正文及C类净化、联合静态自检、无阻断后原HEAD保护正常非强制快进及全部目标回读。承接PRE A02和原有效决议，见[独立数量条件](modules/portfolio/POSITION.md#tail-eligibility)与[非成交结算](modules/portfolio/ECONOMICS.md#tail-settlement)。保护原222功能、2864验收身份及适用语义、193退役映射、接口及73表。新增18项见[联合验收](04-DEVELOPMENT.md#tail-review)。不扩大本人操作或真实出口，不提前实施完整删除。33份必要正文，19份非目标保持；联合静态自检PASS_WITH_NOTES，保原P0/D/NOTE、三用途真实顺序、精度、来源、故障及启用门槛，全部工程 NOT_EXECUTED，静态自检与独立审核分开。

R13-5 固定验收提交为 `8b9ee41c7bf4dd73b9e1d86a4dd3a38a52e6fe8c`，Root Tree `7353f08995840ffdc9be565f25768aa1d8e4d77a`，Docs Tree `60eec570bb4cced75b2e00bd4c39ba5f1f5dfe23`。Human 已认可 33 份目标正文、19 份非目标保护、联合静态自检 PASS_WITH_NOTES、正式同步 SYNC_PASS 和完整回读，阶段结论为 HUMAN_PASS。核查及回读证据分别为 `d528253851ed3eae583c687a9e1f620148e6c19a`、`caceedd73af07b98cfe755932225966c2c2dbeda`。

### R11最小验收收口

R11 Account安全简化已获Human最终验收HUMAN_PASS。原Codex独立审核PASS_WITH_NOTES，三组P2/C按四文件九处实际纠正，ChatGPT静态复核与正式同步SYNC_PASS；Human明确豁免再行Codex定点复核，不记录为独立复核通过。固定正式验收正文见[9dd7580](https://github.com/ddqqbb/qsp/tree/9dd7580617c4c41e9bacf6eb860d37e242e4e0e4/docs)，原审核及历史证据保持，不倒写。AS-N01：PBKDF2-HMAC-SHA256 600000次迭代、AES-256-GCM固定格式、120秒候选确认期限的实际工程验证及适用审核责任保持；AS-N02：JVM内存保护、实际清理能力、OS排他、数据库事务、并发发布及真实外部权限均待真实验证；AS-N03：原状态收口与临时决议清理依本次获准实际正文承接，不额外制造中间提交。原Codex审核当时未获得AS-N01～03独立原始定义，后补原对话出处不改变该历史证据限制。全部适用P0/D及工程NOT_EXECUTED保持。

### 实施时必须保留的专项责任入口

[DEVELOPMENT的52项原编号NOTE](04-DEVELOPMENT.md#p05-original-notes)、原非编号待验及开放门槛是联合验证主定义。以下仅定位仍须实际执行的专项责任，既不是重新审批事项，也不是新的测试台账。后续实施必须按实际依赖核对相应正式owner及所列固定原要求；未证明逐项完全等价承接的分项仍按原精确要求继续开放，不能以这里的摘要减轻原责任、缩小覆盖或判定已闭合。原过程、白名单、临时候选、已结束的授权和重复统计不再进入日常正文。

| 责任范围 | 当前应验证或保留的具体要求 | 正式入口及精确原记录 |
| --- | --- | --- |
| 事实、经济原根（J00/J01） | 原三批N01～03及P03-N01～08：真实源ID/fee覆盖和后继、跨归属原根与最小防重证据、物理条件约束、事实/待交/P影响同事务；多目标/子范围完整接收、直接输入未存、原根未知与责任转接；精确差额/掩码/闭包、PENDING_EVIDENCE仅在未解责任可靠承接时运输ACK、旧ACK不清新修订；实际自身事实及必要资源证据、固定初始权益及实际观察前序及真实Fill→P→S→T纵向验证。 | [事实与待交](modules/trading/FACTS.md#tr-03)；[经济应用](modules/portfolio/ECONOMICS.md#pf-03)；[可靠初绑](modules/trading/FACTS.md#share-handoff)；[同库事务](03-DATABASE.md#joint-atomic-sets)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L543-L584) |
| 资金、份额与风险（J02） | 五批N01～03及前置：混合来源可认领/跨周期原资格、同一预占两层资格及真实占用并集、原认领/减少/释放与NAV前锚同事务；实际B/容量/firstFill/VWAP/W及全部有效在途、有证完整集合/等价聚合、原关闭迟到恢复/本笔例外/原键；新share原买入绑定、管理/epoch、缺行不猜未追踪、人工锁代次/冻结触发/解锁不复活；真实NAV/价格/流更正、业务日统计、回撤锁存/本人恢复、资源和故障。原target=0产品选择已由J09 A-01确认，实际表示/历史兼容仍待验。 | [公共资本](modules/portfolio/CAPITAL.md#pf-05)；[占用并集](modules/portfolio/CAPITAL.md#pf-10)；[容量](modules/portfolio/POSITION.md#pf-12)；[分配](modules/portfolio/POSITION.md#pf-14)；[NAV风险](modules/portfolio/RISK.md#pf-17)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L585-L631) |
| 精确经济与保护（J03） | 五批N01～03及前置：真实逐费覆盖、总项/子项转接、模型外资产影响、历史价格/时序/现金和完整成本掩码；真实分配权重/ordinal/记账单位不得以LOT step替代，真实前序/逐Fill分类、资金缺口及NAV后继闭包/保留；多份额归属若原批准规则不能唯一决定，仍须Human确认。完整C/q/尾量、全部可信收费情景/量化/真实支付、K及A+K×h上界须可证；精确投影不替最终比较。真实tick网格/全域最小性/非单调/有界性能，4096仅原候选初值、域不足不称无解。PF-32整单实际保护与独立数量、partial/更正可比归因、真实取消/N1及撤中事实/未知、R05固定S/H01/H02与H阶段各自保留。 | [逐费与分配](modules/portfolio/ECONOMICS.md#pf-20)；[经济闭包](modules/portfolio/ECONOMICS.md#pf-25)；[完整P及尾量](modules/portfolio/ECONOMICS.md#pf-26)；[最低合法价](modules/portfolio/ECONOMICS.md#pf-29)；[原订单保护](modules/portfolio/ECONOMICS.md#pf-32)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L632-L684) |
| 追踪H（J04） | J04-PRE及N01～03：真实实变/无实变/UNKNOWN、实际可信basis/原影响与精度、原阶段恰一次、真实PG/跨owner/冻结、原保留及三用途/资源。方案B取消历史转换，只在真实实变或可靠更正影响原依据且原责任核清才新阶段；Human接受可能错过原H退出机会。不得把缺证当重置，不恢复仿射转换或改变独立保护。 | [ST-41](modules/strategy/TAKE-PROFIT.md#st-41)；[原验收映射](modules/strategy/TAKE-PROFIT.md#j04-verification)；[原整单保护](modules/portfolio/ECONOMICS.md#pf-32)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L685-L700) |
| 公开经济输入与当前性（J05） | 前置及三批各N01～03：真实一致截面/完整对象/已证空与UNKNOWN/有界批读，原影响无空窗、管理历史及初绑、阶段事务；价格类型/精确派生、费用/最低性/资源、固定S/整单保护及真实纵向调用；本笔例外/两层资金/原依赖、最终短门、真实未知与实际保护、取消及留存/模拟。 | [五方法及具体待验](modules/portfolio/DECISION-INPUT.md#closure)；[原依赖当前性](modules/portfolio/DECISION-INPUT.md#current-transaction)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L701-L739) |
| 真实接纳、发送、撤核（J06） | 五批各N01～03及前置：原请求/Claim/Permit/H、终生OS排他及唯一出口、真实报价/filters/STP/费用及最后短门、客户端/代理禁止重送、实际H/limiter/时钟、原接纳及本笔责任；真实人工选择/确认/提示、准确PF-32归因与独立数量、撤中Fill和原关闭/释放/未知。J06-5-N02实际Account公开新获取及READ_HANDOFF/共享持久预算仍须真实验证，接口已承接不等于来源通过。 | [接纳](modules/trading/EXECUTION.md#tr-05)；[原H](modules/trading/EXECUTION.md#n1-claim-h)；[五批待验](modules/trading/EXECUTION.md#j06-joint-closure)；[READ_HANDOFF](modules/account/SOURCE.md#read-handoff)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L740-L796) |
| 止损接管与共同模拟（J07） | 前置及四批各N01～03，含J07-2专项复核：R05固定S/H01/H02、真实条件资源与原取消闭包/竞态/下一新轮；实际合法参考、建单时间线性化、跨秒/回拨/溢出/精确量化/最后量价保护，固定条件/编排资格及实际执行者；合法1s目标、实际观察/完整费/全成及T-MERGE→T-ECON→ACK，业务时刻非ACK；历史复现/真实F、旧路径及检查点/三许可、可靠终态与资格释放；模拟真实私有/凭据/发撤为0。 | [接管](modules/trading/EXECUTION.md#takeover-contract)；[共同模拟与NOTE](modules/trading/SIMULATION.md#j07-joint-closure)；[模拟验证](04-DEVELOPMENT.md#p04-verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L797-L852) |
| 来源、实际证据、秘密及恢复（原J08） | 原前置及五批NOTE、实际UID/权限/端点覆盖/fees/filters/STP/时间、有限work/共享预算/READ_HANDOFF、实际必要同库RR与最终RC/锁核、原事实后继；真实KDF/GCM/OS/内存准入及非秘密备份、激活/更新/停用/解绑与多运行/遗留保护、原普通恢复/灾后均保。原比较发布和混用四条件退出，按实际依赖及独立保护验证。 | [来源](modules/account/SOURCE.md#ac-04)；[实际证据](modules/account/RECOVERY.md#ac-22)；[安全](modules/account/SECURITY.md#j08-4-closure)；[恢复](modules/account/RECOVERY.md#ac-11)；[原验收处置](04-DEVELOPMENT.md#r13-2-acceptance-disposition)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L853-L937) |
| REAL创建与首次启动（J09-1） | J09总体A-01～03及前置/J09-1-N01～03：新targetCapacity正整数最小1，历史不静默改写，低于占用不撤单/强卖/释放；方向关断先生效的尚未H请求失去新发送资格，开启不复活。CREATE初始NAV回撤0%＜阈值≤100%、无默认/禁用，实际DD可≥100%，原运行中权限不变。单向结束见下。真实唯一键/原子事务/账户及初始经济/参数表示/anchor和调度继续待验。 | [容量决议](modules/portfolio/POSITION.md#j09-a01-capacity)；[回撤决议](modules/portfolio/RISK.md#j09-a03-drawdown)；[初始周期](modules/portfolio/LIFECYCLE.md#pf-39)；[启动待验](modules/trading/LIFECYCLE.md#j09-1-closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L938-L980) |
| REAL结束进入（J09-2） | 前置及N01～03：可靠进入结束后不可撤回/恢复，未确认最终结束不自动完成；真实旧路径/共同门/原H/栅栏及故障、一次有限核对/真实来源/经济闭包、实际最终预览/截止/交接；未知保活动资格和责任，不自动清仓/撤单/划转。 | [结束原合同](modules/portfolio/LIFECYCLE.md#pf-41)；[封闭与NOTE](modules/trading/LIFECYCLE.md#j09-2-closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L981-L1011) |
| 最终结束与交接（J09-3） | 前置及N01～03：真实截止/原子事务/活动键、不可变交还前摘要、E04原根/真实实际资产归属/同一原占用、迟到与冻结成绩分离，原固定保留/实际遗留身份、真实性与资源。 | [冻结摘要](modules/portfolio/LIFECYCLE.md#real-end-snapshot)；[原子交接](modules/portfolio/LIFECYCLE.md#real-end-atomic-handover)；[待验](modules/trading/LIFECYCLE.md#j09-3-closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1012-L1046) |
| 遗留核对及本人确认（J09-4） | 前置及N01～03、A-01：真实取证/N2/实际账户证据/费用/原责任、固定保留调整与按需核对分离，准确P权威/来源/同库事务及未知；全部必要责任核清后独立本人确认完成，非任填或自动解除/借调为零绕过。真实后继及安全依据保留。 | [遗留确认](modules/trading/LEGACY.md#legacy-user-contract)；[额度目标](modules/portfolio/LIFECYCLE.md#legacy-resolution-target)；[待验](modules/trading/LEGACY.md#j09-4-closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1047-L1082) |
| REAL安全清理（J09-5） | 前置、N01～03及J09-N01～02：真实可靠终态/永久旧路径、独立摘要/原曾可靠存在、原根/已应用/Claim不可复用/实际保留，跨运行共享引用/复制竞争、P/T/S/A同库事务/FK/锁序/有界集合/未知、五批纵向工程。E05-N04缺证保必要逐笔记录或不删，不承诺清空旧历史。 | [清理保留](modules/portfolio/LIFECYCLE.md#real-cleanup-p-retention)；[清理待验](modules/trading/LIFECYCLE.md#j09-5-closure)；[E05验证](04-DEVELOPMENT.md#decision-verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1083-L1115) |
| 权威查询（J10-1及总体） | J10前置及J10-1-N01～03：真实scope/终态/历史可用性及读删竞争、实际分页/资源/精确值/跨owner、页面SSE预算及原操作未知，模拟用途隔离；普通GET不产生业务写。 | [P查询NOTE](modules/portfolio/QUERY.md#closure)；[共同协议](02-SYSTEM.md#http-contract)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1116-L1173) |
| 交易事实查询（J10-2） | 前置及N01～03：真实原身份/订单/逐Fill/逐fee和防重、P/T真实映射/RR、实际原责任/后继、原本人结果/未知、观察及模拟用途、有界资源和页面。 | [T查询NOTE](modules/trading/QUERY.md#closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1174-L1210) |
| 本人安全及绑定（J10-3） | 前置及N01～03：安全输入/内存保护/敏感未知、真实身份来源权限/READ_HANDOFF与H栅栏、A/T/P同库完整成员、激活/更新/停用/安全解绑及原结果、旧凭据不可复活。 | [A本人入口](modules/account/SECURITY.md#security-personal-http)；[绑定NOTE](modules/trading/ACCOUNT-BINDING.md#closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1211-L1253) |
| 原公共核对及E03归属（J10-4历史） | 原前置及N01～03固定追溯；原普通外部核对/归属候选/无Fill流不作为现行业务。实际自身事实原根、真实源/有限work、经济闭包、E05、安全结果与资源的适用验证目标逐项承接，不关闭待验。 | [原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1254-L1290)；[原验收处置](04-DEVELOPMENT.md#r13-2-acceptance-disposition)；[真实事实](modules/trading/FACTS.md#tr-03)；[实际经济](modules/portfolio/ECONOMICS.md#pf-03) |
| 灾后独立解除（J10-5） | 前置及N01～03：B01方案A保守证据闭包，无独立防回退账本、不保证任意静默回退可检测；连续性、原不可复用、完整公共/活动/遗留责任、唯一真实出口及旧路径不证继续客观禁写，可能长期不能解除；真实A/T/P/S同库RR、新RC全序、可靠决定及真实发布，解除不自动恢复/发撤、原结果/资源及新原因。 | [灾后证据](modules/account/RECOVERY.md#ac-20)；[连续性](modules/trading/EXECUTION.md#disaster-continuity-proof)；[灾后NOTE](modules/trading/EXECUTION.md#j10-5-closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1291-L1327) |
| 页面、SSE及联合责任（J10-6） | J10-6前置/N01～03、J10-N01～02、P03-N01～02：原公共首页、交易对scope、真实结果/未知及诊断、REST权威/SSE提示、PAGE/POINT及ST-18真实摘要；每资源一GET在途及5秒共同预算/退避、队列有界与变化并集，不触发业务写/许可；真实并发资源、浏览器及纵向验证。BNB展示0.01仅原展示候选，不是风险/支付许可。 | [联合NOTE](modules/account/README.md#joint-notes)；[控制摘要](modules/strategy/CONTROL.md#st-18-control-summary)；[SSE](02-SYSTEM.md#sse-contract)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1328-L1353) |
| 详细数据、原接缝及迁移（MIG-1～5） | MIG-PRE、MIG-1～5所有前置及N01～03：真实来源/权限/内存凭据/PG/OS、A/P/T共同键与完整原子集合、空键/条件唯一、精度、原根/费/NAV、实际资源及自身责任分量、Claim/H不可复用、真实两级接收/ACK及保护发布、固定R与最小安全保留、完整成员/旧路径/未知/有界资源、真实DDL/索引/ER与物理实现；原J04/ST-41、PF-32/33～37、普通恢复、生命周期、灾后及控制摘要等专项实际正式接缝不重开。 | [数据共同语义](03-DATABASE.md#p03-common-data)；[A数据NOTE](03-DATABASE.md#mig1-closure)；[P数据NOTE](03-DATABASE.md#mig2-closure)；[T数据NOTE](03-DATABASE.md#mig3-closure)；[联合事务](03-DATABASE.md#joint-atomic-sets)；[工程责任](04-DEVELOPMENT.md#p03-data-detail)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1354-L1520) |
| P03独立审核及实验约束 | REV-01/02、INC-01/INC-N01已设计闭合，原REWORK_REQUIRED及后续独立PASS不改写；实验PRE-N02/03、LAB-10-N01～03保真实H-A条件接受/时钟/limiter、OS锁/句柄/第三方路径/原子失效/JVM可见性、真实非秘密锁对象/native生命周期、内存凭据/密码学及实际代次边界、完整Account停用未知/头恢复/排空/短期材料、真实平台与灾后；未验证生产来源/收费/事务、完整路径及资源。实验有限证据不替工程。 | [ST-11现行主定义](modules/strategy/APPLICATION.md#st-11)；[唯一真实出口](modules/trading/EXECUTION.md#os-egress-lock)；[安全存储](modules/account/SECURITY.md#ac-08)；[工程开放门槛](04-DEVELOPMENT.md#p05-open-gates)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1521-L1614) |
| Backtest、Shadow及整体删除（P04） | 全部P04-1～3/4A/4B及前置NOTE：独立数据集真实MK-17覆盖/文件无覆盖发布/读pin/磁盘/PG及备份；单历史槽/固定配置/历史钟与同次执行可靠进度、中断失败永久封闭；真实公开规则/费单位、模拟经济及隔离、实际F可能窗口/早序/真实控制/终态，三许可/正常全未结/异常四条件；整体删除与结束独立，确定性工程验证、真实依赖/读者/复制/旧回调竞争、原操作和必要共享证据、实际PG空键/锁/COMMIT未知/有界接续及资源。LAB-08/09已承接，LAB-11/12/13仅实施参考；原LAB-12/13-N01定点实施纠正与全部待验保持。 | [数据集](modules/backtest/DATASET.md#dataset-contract)；[BT验收](modules/backtest/README.md#verification)；[Shadow验收](modules/shadow/README.md#verification)；[共同删除](02-SYSTEM.md#simulation-history-deletion)；[原验收映射](04-DEVELOPMENT.md#p04-acceptance-mapping)；[P04联合工程](04-DEVELOPMENT.md#p04-verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L367-L538) |
| P04定点复核 | REV-01/02 CLOSED，P04-REV-N01独立闭合已完成；N02/N03及原各批NOTE仍待实际SQL/GET/RR/前端等工程。ST-18 REAL/SHADOW准确摘要不扫份额、不接成员参数、零业务写；原FULL/POINT及BT用途不减，整体删除已落实而工程未验。 | [摘要](modules/strategy/CONTROL.md#st-18-control-summary)；[删除](modules/backtest/RESULT.md#bt-26)；[联合验证](04-DEVELOPMENT.md#p04-verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L330-L366) |
| 联合决议、待验及PENDING收口（P05） | 原11项决议已完整正式承接且按资格移除；P05各前置/候选/合入/CLOSE的设计工作已结束，原B/N/SEC/H-A、真实来源/精度/事务/恢复/资源/前端及全部NOTE仍待工程；不把原候选静态检查当独立审核或穷尽验证。 | [联合验证](04-DEVELOPMENT.md#p05-joint-verification)；[52项NOTE](04-DEVELOPMENT.md#p05-original-notes)；[77非编号待验](04-DEVELOPMENT.md#decision-verification)；[原安全门槛](04-DEVELOPMENT.md#p05-open-gates)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L235-L329) |
| P06定点设计及覆盖 | F01原时刻管理历史/实际卖接纳与新share可靠创建后S初绑、F03原预占释放、F02引用已设计闭合；FIX-N01～04、RETURN、COVERAGE各NOTE原真实PG/全写者/空键/新RC/完整成员/未知旧worker/公平扫描、15 Mermaid未实渲染及94外链未联网探测、历史原样本/参数限制继续保持。18行现行必要设计覆盖COMPLETE不等于历史复算或工程。 | [实际历史](modules/strategy/CONTROL.md#share-management-evidence)；[可靠接续](modules/trading/FACTS.md#share-handoff)；[自动初绑](modules/strategy/APPLICATION.md#initial-share-binding)；[原定点验收](04-DEVELOPMENT.md#p06-fix-verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L199-L234) |
| 组件命名 | IND/SIG原编号、不可复用、componentId/algorithmVersion及原算法精度/三态、原版本兼容；不按旧S数字机械替换、不为旧试编建立运行时别名、无RSI/MACD新增授权。 | [注册](modules/strategy/CONFIG.md#component-registry)；[算法及验收](modules/strategy/BUY.md#verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1632-L1651) |
| 应用效果及评估计划（S02/S03） | S02 A-01同源ID/完整配置/格式/版本等价才复用当前快照；保历史事实、原源当前性/预览确认、原同键及整体拒绝。S03 A-01默认15s，可靠初始化/任务确认固定，旧缺失不补默认，原首次START及三用途固定计划，三项NOTE仍待工程；不增加额外轮或高频止盈止损线程。 | [应用效果](modules/strategy/APPLICATION.md#a01-application-effect)；[评估间隔](modules/strategy/CONTROL.md#a01-evaluation-interval)；[正式计划](modules/strategy/EVALUATION.md#schedule-contract)；[计划验收](modules/strategy/CONTROL.md#schedule-verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1662-L1667) |
| 已确认OPT-01～09 | 动态keyset单页正确、默认最近100条；REST权威/SSE仅提示、缺口有界重读；120完整PrintBlock FIFO/BT零打印；仅写必要变化/可靠进度，兼容同轮输入/可信增量与有界复用，程序级共享资源不移动固定计划；StateQueryApi独立两方法，普通轻量组织；WORKFLOW不积累历史；J04方案B替代旧OPT-09专项。真实SQL/分页、SSE竞态、写入/调用数及性能保待验。 | [历史分页](modules/strategy/HISTORY.md#history-pagination)；[SSE](modules/strategy/HISTORY.md#stream-seam)；[打印](modules/strategy/HISTORY.md#print-cache)；[实际轮提交](modules/strategy/EVALUATION.md#atomic-set)；[Strategy验收](modules/strategy/README.md#closure)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1675-L1694) |
| P02审核及原MIG-N01～03 | 原三项P2已收口，历史结论PASS_WITH_NOTES不改写；真实DDL/索引/PG、原四项字段与索引语义待验（schedule_interval、可信进度与未知、completed_position、evaluation_at分页）；原历史外链未穷举审核。 | [runtime](03-DATABASE.md#table-strategy-runtime)；[calc state](03-DATABASE.md#table-strategy-calc-state)；[key round](03-DATABASE.md#table-strategy-key-round)；[原NOTE](04-DEVELOPMENT.md#p05-original-notes)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1701-L1724) |
| UX/PERF/SEAM实施注意 | 原UX-01～04、PERF-01～03、SEAM-01～07继续有效：同运行集中操作但独立原命令/确认/恢复；如实显示受限及需本人处理，无全局恢复/盲重送；同窗口资源共用GET结果/5秒预算，优先有界集合避免N+1，真实完整basis等价才复用；完整真实Fill经济、公共资本、P/B/C/Q/q、正式输入及当前性、接纳Claim/Permit/H、生命周期和新H阶段全部沿主定义实证。 | [控制](modules/strategy/CONTROL.md#control-semantics)；[经济输入](modules/portfolio/DECISION-INPUT.md#read-contract)；[联合导航](01-INDEX.md#joint-contract-navigation)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1725-L1749) |
| 行情来源及价格待验 | R06、F02-N01～05、F05-N04/N07/N08、P02-PRE-N02及B-03 P0 CONTRACT_OPEN：真实公开端点/字段单位/精度/分页覆盖、最近性/同时间证明、独立盘口时效和连续性未证，不套成交3秒、不用K线替代；真实源控制/限额/保护发布并发、未知/崩溃、连接封闭、固定引用寿命、资源与备份仍待验。已确认的15s、H方案B、模拟整体删除见对应正式入口，不重开。 | [Market开放责任](modules/market/README.md#verification)；[独立盘口与来源待验](modules/market/PRICE.md#verification)；[共同待验](04-DEVELOPMENT.md#open-items)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1652-L1661) |
| 共同工程责任与S09 | 原S09-N01～03、40专项、P02-PRE-N01～06、S03-A01-NOTE-01～03、S04～S08注意事项、原R07/R08/R09 NOTE-01～04及全部原适用责任：真实Unicode/SQL、精度、跨owner原子及旧执行者封闭、事实与经济待交、真实来源/时钟/调度/共享资源、纵向真实持久Fill验证，不用手拼DTO。120条完整PrintBlock（非120行），后端及浏览器FIFO、资源不足可少于120；全进程关键临时事件约8MiB、单连接≤128条且≤256KiB均为原待验初值，BT零打印；OPT-01/02优先于旧描述。 | [S09原闭环及NOTE](modules/strategy/README.md#closure)；[打印/队列](modules/strategy/HISTORY.md#print-cache)；[SSE及验证](modules/strategy/HISTORY.md#stream-seam)；[原工程验收](04-DEVELOPMENT.md#decision-verification)；[原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1668-L1674) |

### 审核与证据限制（保持原分类）

- P06-COVERAGE-B01方案B已HUMAN_CONFIRMED：现行全部必要设计责任、原验收承接、原确定值/精确关系经独立核查，18行现行设计覆盖COMPLETE，最终组合独立审核PASS_WITH_NOTES。原首审REWORK_REQUIRED + INCOMPLETE不改写。历史P01～P08、IRR-001九行原样本未取得、未独立复算；不声称所有外部备份均无，若取得按原身份核查，不以新下载代替。V-08、V-09、JOINT-SUPPLEMENT-02、RD-08、RD-12、IRR-002/003/005、L16-04九行INPUT_UNDERSPECIFIED，不能编造原参数或唯一黄金值；按原确定值、精确关系、状态及不变量验证。IRR-001真实来源/归一/覆盖/删行/重复乱序/真实适配及原P0/D保持。[原B01及限制](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L227-L229)。
- 原P06 FIX/RETURN/COVERAGE各NOTE、原外部附件未取得/过期、原模型范围、原报告所述检查与实际复核分列，不把复用当重跑。原15 Mermaid未实际渲染及94外链未联网探测，不冒称工程或浏览器已验。[首审限制](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L208-L213)；[FIX及覆盖限制](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L225-L229)。
- 原迁移CHECK REWORK_REQUIRED、CHECK-F01/F02/F03和FIX-N03-1～3设计层闭合、独立CHECK-RECHECK/Codex与交叉复核PASS_WITH_NOTES及RECHECK-N01～03、第56处D保留。CODEX-N01为原历史发现，当前TR-19结束导航已等价修正，非新的独立审核结论。[迁移审核登记](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L166-L168)；[完整原迁移记录](https://github.com/ddqqbb/qsp/blob/c514e3177955b9b0c743d89d83672e7038ea97ee/docs/06-WORKFLOW.md#L204-L208)。
- V4-DOCS-CLEANUP-024已Human最终验收，原静态PASS_WITH_NOTES、SYNC_PASS_WITH_NOTES及SYNC-N01（对象准备分批补齐）/N02（未实际GitHub浏览器交互验证）保留；不重新执行上一轮，也不修改原固定验收。

<a id="history-index"></a>

## 8. 固定基线与历史追溯

下列均为固定历史身份，不是实时HEAD。后续文档维护不替代原设计验收、独立审核或正式迁移验收；旧授权不得执行。

| 身份 | 固定记录 |
| --- | --- |
| V3批准继承 | [d6932fe28e0678db858b5ad14aea20b545ca5d7e](https://github.com/ddqqbb/qsp/commit/d6932fe28e0678db858b5ad14aea20b545ca5d7e)；原P01及R01～R10定向批准记录见[README现行状态](00-README.md#current-work)及固定历史。 |
| <a id="p02-preacceptance-notes"></a>P02设计 HUMAN_PASS | [0aef202a692f9a393ef09852b6b11569278c1f09](https://github.com/ddqqbb/qsp/commit/0aef202a692f9a393ef09852b6b11569278c1f09)；原独立PASS_WITH_NOTES、三P2及定点PASS，原UX/PERF/SEAM见本文件专项责任入口与[原完整验收](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1725-L1749)。 |
| <a id="p03-human-pass"></a>P03设计 HUMAN_PASS | [1a2cf311451255a9389472aedd1f15f31aded33e](https://github.com/ddqqbb/qsp/commit/1a2cf311451255a9389472aedd1f15f31aded33e)；Tree `d4932d06559f2e1ed9e100f855d9ab5600872ba5`，REV/INC原问题独立定点PASS，[原完整验收](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1596-L1614)。 |
| <a id="p04-human-pass"></a>P04设计 HUMAN_PASS | [10487350128f7b4484bddd114131439d6a21393b](https://github.com/ddqqbb/qsp/commit/10487350128f7b4484bddd114131439d6a21393b)；原独立审核及定点PASS_WITH_NOTES，REV-01/02 CLOSED，[原完整验收](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L330-L341)。 |
| <a id="p05-human-pass"></a>P05设计 HUMAN_PASS | [e9e3360a88349803f74818b1285d35092c63e521](https://github.com/ddqqbb/qsp/commit/e9e3360a88349803f74818b1285d35092c63e521)；Tree `41ae369394bdb7421da7f93acca78fdd7d49e97a`，[原完整验收](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L235-L249)。 |
| <a id="p06-v4-human-pass"></a>P06及V4设计 HUMAN_PASS | [60de0da49a4fbf91d801bf264144bd84e510ea60](https://github.com/ddqqbb/qsp/commit/60de0da49a4fbf91d801bf264144bd84e510ea60)；Tree `e5273492c3132edddb4b6257c3432095e2c51dca`，原首审/修订/定点/覆盖独立历史保持，[原完整整体验收](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L217-L234)。 |
| 正式main迁移 HUMAN_PASS | [c514e3177955b9b0c743d89d83672e7038ea97ee](https://github.com/ddqqbb/qsp/commit/c514e3177955b9b0c743d89d83672e7038ea97ee)；root `6334fd74d87eb81fbdc7ad8e137e24ec61c3011b`，docs `0a21c57e2eb09d345218f881c9f032d7e6ee0eae`，原完整SYNC证据SHA256 `f7dc77b3cf5658cc6887d308261358aa40dbe9bb30b31973e3f5ef8efc8705c9`。 |
| 冻结源docs/replan | [fe3d571955e99f49e40866791649253514a9fa5b](https://github.com/ddqqbb/qsp/commit/fe3d571955e99f49e40866791649253514a9fa5b)；Tree `48662dec6df63708d995ff875db90e3fb650c2d6`，继续冻结。 |
| 正式维护V4-DOCS-CLEANUP-024 HUMAN_PASS | [3ec6a1a0005916f5d09d20854eb9ee2ffc739c26](https://github.com/ddqqbb/qsp/commit/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26)；root `54f69a519d498412589c170ac0950deac045cef5`，docs `be64bd3582aa2c429ffcf662ee263f4403eba926`，51文件完整回读，SYNC证据SHA256 `7e5e094625959723ba08c3521651cff0515c408bc81587d9997702230ef1d5cc`。 |

<a id="p05-close"></a>

**原决议收口**：R01～R10与P04-A01共11项已实际正式承接并获Human认可移除，固定原临时决议[05-PENDING.md](https://github.com/ddqqbb/qsp/blob/9c5333f0dbb8901e0abbb11a54b644eb3ac1c892/docs/V4.0/05-PENDING.md)，原Blob `8932eb5ff9e1bcba240a6744bc52cbe908ae799a`；[原移除资格及收口](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L250-L273)。现行主定义见[联合导航](01-INDEX.md#joint-contract-navigation)与[决议待验](04-DEVELOPMENT.md#decision-verification)，无第二权威，全部技术待验保持。

<a id="p06-review-fix"></a>

**P06原审核与定点修订**：[原首审与FIX完整记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L199-L216)；[独立复核、覆盖及Human最终认可](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L217-L234)。现行责任见[P06定点联合验收](04-DEVELOPMENT.md#p06-fix-verification)，不把历史首审改写为PASS。

<a id="s08-opt"></a>

**原S08-OPT确认**：[OPT-01～09完整原记录](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1675-L1694)；现行[历史及打印](modules/strategy/HISTORY.md#verification)、[正式轮](modules/strategy/EVALUATION.md#verification)、[H阶段](modules/strategy/TAKE-PROFIT.md#st-41)及本文件协作规则。原产品及技术待验保持，不重新开启旧方案。

### 旧语义锚点兼容索引

保留原锚点供既有链接及必要历史追溯。下列链接定位固定版本原正文和原证据索引，非新任务或现行授权；对应正式技术主定义及待验见第7节。原全量编制/审核/同步记录仅保存在[固定Git正文](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md)，不在本手册再展开，不建立额外归档文件。

- **P02及P05：** <a id="p05-3"></a>[P05-3](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L274-L295)；<a id="p05-2"></a>[P05-2](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L296-L313)；<a id="p05-1"></a>[P05-1](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L314-L329)；<a id="p02-review-closeout"></a>[P02-REVIEW-CLOSEOUT](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1701-L1724)。
- **P03与数据迁移：** <a id="p03-migration"></a>[P03-MIGRATION](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1354-L1386)；<a id="p03-mig-1"></a>[P03-MIG-1](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1387-L1411)；<a id="p03-mig-2"></a>[P03-MIG-2](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1412-L1436)；<a id="p03-mig-3"></a>[P03-MIG-3](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1437-L1463)；<a id="p03-mig-4"></a>[P03-MIG-4](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1464-L1485)；<a id="p03-mig-5"></a>[P03-MIG-5](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1486-L1520)；<a id="p03-review-fix"></a>[P03-REVIEW-FIX](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1521-L1545)；<a id="p03-lab-absorption"></a>[P03-LAB-ABSORPTION](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1546-L1574)；<a id="p03-lab-inc-fix"></a>[P03-LAB-INC-FIX](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1575-L1595)。
- **P04模拟及审核：** <a id="p04-review-fix"></a>[P04-REVIEW-FIX](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L342-L366)；<a id="p04-4b-merge"></a>[P04-4B-MERGE](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L367-L395)；<a id="p04-4a-data-delete"></a>[P04-4A-DATA-DELETE](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L396-L433)；<a id="p04-3-shadow"></a>[P04-3-SHADOW](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L434-L473)；<a id="p04-2-backtest"></a>[P04-2-BACKTEST](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L474-L513)；<a id="p04-1-dataset"></a>[P04-1-DATASET](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L514-L684)。
- **经济、执行、账户及追踪：** <a id="j04-tracking"></a>[J04-TRACKING](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L685-L700)；<a id="j05-decision-input"></a>[J05-DECISION-INPUT](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L701-L739)；<a id="j06-execution"></a>[J06-EXECUTION](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L740-L796)；<a id="j07-takeover-simulation"></a>[J07-TAKEOVER-SIMULATION](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L797-L852)；<a id="j08-account"></a>[J08-ACCOUNT](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L853-L937)。
- **REAL生命周期与遗留：** <a id="j09-real-lifecycle"></a>[J09-REAL-LIFECYCLE](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L938-L980)；<a id="j09-2-end-entry"></a>[J09-2-END-ENTRY](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L981-L1011)；<a id="j09-3-final-handover"></a>[J09-3-FINAL-HANDOVER](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1012-L1046)；<a id="j09-4-legacy"></a>[J09-4-LEGACY](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1047-L1067)；<a id="j09-4-a01"></a>[J09-4-A01](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1068-L1082)；<a id="j09-5-cleanup"></a>[J09-5-CLEANUP](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1083-L1115)。
- **查询、安全与灾后：** <a id="j10-query"></a>[J10-QUERY](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1116-L1149)；<a id="j10-1"></a>[J10-1](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1150-L1173)；<a id="j10-2"></a>[J10-2](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1174-L1210)；<a id="j10-3"></a>[J10-3](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1211-L1253)；<a id="j10-4"></a>[J10-4](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1254-L1290)；<a id="j10-5"></a>[J10-5](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1291-L1327)；<a id="j10-6"></a>[J10-6](https://github.com/ddqqbb/qsp/blob/3ec6a1a0005916f5d09d20854eb9ee2ffc739c26/docs/06-WORKFLOW.md#L1328-L1353)。

<a id="new-chat"></a>

## 9. 新会话启动词

> 继续 QSP V4。先只读核对 ddqqbb/qsp 当前获准分支实际HEAD，读取 main/docs/06-WORKFLOW.md、00-README.md、01-INDEX.md、05-PENDING.md（若存在）及当前任务相关正式正文。按实际停点、授权及现行三方协作规则衔接，继承005完整工作标准和008效率优化。原历史授权不执行；未获授权不写仓库、不启动Codex、代码、工程、实验或真实账户及交易。遇远端身份变化、文件或证据不可得，保现场并如实报告。

优先从实际远端恢复；未同步的认可由Human补充，确有需要再交付必要交接资料。到当前授权停点停止。

[工作入口](#start) · [当前工作状态](#checkpoint)
