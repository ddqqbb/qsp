# QSP V4｜协作规则与工作衔接

> 长期协作入口（非产品技术设计正文）。本文件由 Human 与 ChatGPT 共同维护，用于跨会话持续编制、重要事项确认、成果同步及后续 Codex 审核。只保留最新有效约定和工作停点，不积累聊天记录、废弃方案或逐次提交日志。任何执行授权以 Human 最新明确指令为准。

<a id="start"></a>

## 1. 新会话先读这里

- 仓库：`ddqqbb/qsp`；正式设计主线：`docs/replan`。
- [当前工作停点](#checkpoint) 是本轮衔接入口；[协作规则](#collaboration)、[编制标准](#writing-standard)、[编制路线](#plan)、[同步规则](#sync) 必须继承。
- 新会话先只读取得 `docs/replan` **实际远端 HEAD**，按该提交读取本文件、实际已完成正式成果及相关设计，不以旧聊天摘要或文件名推断状态。比对停点、实际目录、授权和依赖是否一致；变化先核清，不覆盖别人的修改。
- 正式资料：[00-README](00-README.md)、[01-INDEX](01-INDEX.md)、[SYSTEM](02-SYSTEM.md)、[DATABASE](03-DATABASE.md)、[DEVELOPMENT](04-DEVELOPMENT.md)、[PENDING](05-PENDING.md)。先读当前任务相关内容，不要求每轮机械通读整个仓库。
- 当前P02已正式迁移并获Human验收HUMAN_PASS；P03 J00已获Human认可，J01整体临时编制完成。后续阶段获准编制仍先用 `_draft/` 临时区，不将草稿当作已验收合同或新授权。
- 正式目录以实际模块README及功能正文为唯一当前编制主定义，P01已验收实质合同及PENDING有效决议保持；历史材料仅追溯，不并列生效。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="collaboration"></a>

## 2. 三方配合与工作流程

| 角色 | 职责 |
| --- | --- |
| Human | 决定产品目标、重要设计取舍，明确授权与最终验收。 |
| ChatGPT | 设计顾问及文档主笔；主动审查、提出轻量化建议、编制、自检、维护本文件并按授权同步 GitHub。未来代码阶段按约定独立审查实际方案及代码证据。 |
| Codex | 文档阶段另获授权后独立只读审核；代码阶段先提出实施方案，经 Human 认可再开发、测试、提交。不能自行覆盖产品决议。 |

按有意义的功能组推进：**核对原决议及依赖 → 识别待确定项 → 设计与必要确认 → 编写完整功能 → 批次自检 → 同步临时成果和工作停点。**

边审查、边设计、边优化、边确认、边编写；不要仅把旧文档搬到新文件，也不要在设计已经明确时反复向 Human 提问。发现旧设计复杂、不必要、重复或不适合个人本地 QSP 时，主动指出问题、替代方案、成本、风险及推荐，不能未经确认改变实质合同。

### 会话交互偏好（Human 已明确）

有实际 A/B 取舍时先讨论原规则、影响、候选方案、风险及推荐，再提供可选择的简洁确认按钮（保留直接文字回复）；普通已明确范围的阶段推进，优先使用简洁授权按钮或短句讨论，不默认重复输出长篇启动词。按钮仅发送清晰的本次选择/授权消息，不能自动写仓库、扩大授权或跳过真实确认；界面不支持按钮时用简短可回复选项。跨会话明确请求启动词时仍按本文件最新停点提供。此偏好只改变交互表达，不改变 A/B/C/D、授权及审查机制。

### 待确定项分级

| 类别 | 识别及处理 |
| --- | --- |
| A — 产品、业务取舍 | 涉及实际功能、用户行为、运行中调整、历史删除等，必须由 Human 明确确认。先说明现行规则、真实问题、可选方案、影响与推荐。 |
| B — 重要技术与安全取舍 | 涉及资金、订单、授权、精度、关键状态、不变量、可靠恢复、实质兼容、留存或重要架构代价，先提出可行轻量化方案及风险，经 Human 确认后改变规则。 |
| C — 普通技术细节 | 在已确认合同内直接完成接口命名、DTO 字段组织、普通类型、分页、代码/组件复用、文档排版及导航；不逐项审批。记录实际有影响的设计选择，不用普通命名掩盖实质改变。 |
| D — 需要工程证据 | 来源端点、字段/单位/精度、真实 PostgreSQL 事务与并发、故障恢复、资源、性能等，保留技术待验及验证方式。不以 Human 同意、文档自检、Mock 或纸面算例冒称已验证。 |

A/B 项只暂停实际依赖未决选择的功能；独立部分继续编制。不替 Human 确认，不将候选方案视作已生效。确认过的问题直接继承。新决议要保留**实际完整有效结论、适用范围、影响和剩余待验**，不能只写“同意上条”。涉及产品决议时按 PENDING 维护原则在获准同步时纳入；在正式合入前，本文件动态区可记录准确临时结论及其状态、正式落点与依赖，避免另建永久决议账本。普通 C/D 项不自动增设 R11 等产品决议编号。

每批报告已完成内容、明确未完成/阻断范围、必要选择、原技术待验、实际自检证据和下一步。自检不是 Codex 独立审核，不提前标记 HUMAN_PASS；编制阶段不执行代码、迁移、真实账户核验或交易。

### 单次编写量

| 复杂度 | 单批参考量 |
| --- | --- |
| 简单查询、配置管理 | 8～12 项功能 |
| 普通业务、交互 | 4～8 项功能 |
| 复杂算法、状态管理 | 3～6 项功能 |
| 高风险交易、经济、原子事务 | 1～3 项复杂功能 |

通常完成 1～2 份紧密相关的功能文件；按实际完整开发闭环决定，不限制行数、字数或文件数，不要求每个接口单独审批。复杂应用、止损接管、正式轮等独立成批；BUY 内相对独立的纯计算可集中编制。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="writing-standard"></a>

## 3. 选定编制标准：接口优先、功能闭环、轻量表达

唯一参考：[已选定精简优化版 CHART.md](modules/market/CHART.md)。采用 API First + Feature First，不采用旧试编稿、界面驱动版或单模块超长正文组织方式。

| 项目 | 规则 |
| --- | --- |
| 功能组织 | 从实际 REST/SSE、Java 公开调用、内部算法或调度入口展开；一个功能尽可能形成独立实现闭环。稳定 MK/ST 编号与锚点；相关功能集中在一份文件，不为每 API 新建文件。 |
| 功能目录 | 简洁列出功能、Method/URL 或实际调用入口；模块 README 维护接口目录，总 INDEX 只导航，不重复完整接口表。 |
| 简单功能 | 接口用途、请求响应、处理与异常、验收；相同约束集中表达。 |
| 复杂功能 | 请求响应（类型、必填、必要 JSON）、有序处理、状态、实际数据读写/事务、异常/未知恢复、功能验收；算法/流程图仅在真正有帮助时采用。 |
| 前端 | 简要说明接口用途、调用者、触发及反馈，保留实际页面行为和业务效果；不强制界面示意、页面映射表或重复流程图。HTML 演示负责视觉风格，不能反向改正式业务合同。 |
| 唯一主定义 | 共同协议、表结构和各功能算法分别由其实际 owner 维护；相关章节准确引用，不将同一规则写成多段等价说明。DTO 首次定义后复用。 |
| 技术深度 | 明确可实现接口、实际字段、算法、状态、事务及测试。最终私有代码组织、具体 SQL/DDL、Vue 实现、精确依赖版本、脚本留给获准实施方案，不能后移实质业务选择。 |
| 轻量化 | 单程序、单 PostgreSQL、七业务模块；不为内部计算强设 HTTP，不增加无业务需要的服务、通用平台、缓存/状态或永久账本。正确性保护不能因精简而减少。 |

所有功能需按准确 symbol/purpose/scope、原事实身份与实际依赖设计。未编制的功能不得伪造链接、接口已实现或工程证据；试编可引用固定正式设计基线真实位置，最终迁移替换为真实相对路径和锚点。

### 文档分工（重编目标，当前不改正式文件）

| 文件 | 主要职责 |
| --- | --- |
| 00-README.md | 项目说明、正式协作章程与授权入口；最终链接 WORKFLOW，不重复动态任务清单。 |
| 01-INDEX.md | 七模块入口、共同技术导航。 |
| 02-SYSTEM.md | 共同架构、协议、安全、精度、资源全序、共同生命周期、事务与恢复。 |
| 03-DATABASE.md | 唯一核心表字段、键、约束、索引建议、关系/ER、生命周期。 |
| 04-DEVELOPMENT.md | 编制/开发顺序、工程规范、V/X 联合覆盖、跨功能/跨模块验收、技术待验。 |
| 05-PENDING.md | 现有临时待落实产品决议及技术责任；按原规则覆盖核对并获验收后处理。 |
| 06-WORKFLOW.md | 本协作规则、最新编制停点、成果入口、确认及未决范围；不作为第二套业务规范。 |

单功能验收直接跟随功能设计，联合验收保留在 DEVELOPMENT。原 69 个详细验收场景、V-01～V-20、X-01～X-31、52 项原编号 NOTE、B/N、四项编制注意事项及其他原技术待验必须完整迁移或明确保留责任，不因拆分而丢失。原十二份正式 Markdown 数量限制不再作为重编约束；不提前建立空文件、废弃方案或第二套有效正文。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="plan"></a>

## 4. 分批计划与候选接口精简

每个临时成果位于 `docs/V4.0/_draft/{module}/{FILE}.md`，完成整阶段迁移后正式目录为 `docs/V4.0/modules/{module}/{FILE}.md`。只建立已实际编制的文件。MK/ST 是功能定位编号，不是产品决议编号或强制逐功能审批顺序。

### Market（先完成并收口）

| 批次 | 文件 | 功能范围 |
| --- | --- | --- |
| 参考 | [CHART.md](modules/market/CHART.md) | MK-01 图表查询；02 历史准备/重试；03 准备进度；04 取消本次获取；05 释放需求；06 SSE。 |
| M01 | [INPUT.md](modules/market/INPUT.md) | MK-13 行情归一/校验；14 去重/1s 聚合；15 15m 完成根持久化/缓存；16 固定正式输入；17 Backtest 独立数据集获取。 |
| M02 | [SOURCE.md](modules/market/SOURCE.md) | MK-07 行情状态；08 来源暂停/恢复；09 原来源操作结果；10 按需订阅/释放；11 有限历史获取；12 限流、重连与恢复。 |
| M03 | [PRICE.md](modules/market/PRICE.md) | MK-18 当前真实成交价；19 执行买卖报价；20 公共 BNB 当前估值及预计费；21 BNB 历史费及适用外部流；22 价格失效/可靠更正。 |
| M04 | [Market README](modules/market/README.md) 及整体收口 | 已完成临时收口、自检；22功能、9个HTTP/SSE、103项原用例；三公开Java接口统一，正式迁移完成，独立审核/Human验收待授权。 |

INPUT 先于 SOURCE：行情身份、质量、存储是来源处理及价格证据的基础。

### Strategy（Market 收口后逐批）

| 批次 | 文件 | 功能范围 |
| --- | --- | --- |
| S01 | [CONFIG.md](modules/strategy/CONFIG.md) | ST-01～10 已完成临时编制、自检；8个HTTP入口、35项验收用例、统一配置及 IND/SIG 注册描述。 |
| S02 | [APPLICATION.md](modules/strategy/APPLICATION.md) | ST-11～17 完成编制及自检；A-01 方案 A 已确认并落实；5个HTTP、30项用例。 |
| S03 | [CONTROL.md](modules/strategy/CONTROL.md) | ST-18～24 已完成临时编制、自检；7个HTTP、43项用例；A-01 固定运行评估间隔已确认并落实。 |
| S04-1 | [BUY.md](modules/strategy/BUY.md) | ST-25～29 完成临时编制及自检：IND-01 EMA、IND-02 SMA、SIG-01 双均线多头、SIG-02 前收盘价比较、SIG-03 主动买入成交额占比；27项原用例保留。 |
| S04-2 | 同一 [BUY.md](modules/strategy/BUY.md#st-30) | ST-30～34 完成临时编制及自检：两层组合、统一OpportunityFacts、冷却/K线间隔/当前桶次数/滚动次数；26项原用例保留。 |
| S04-3 | 同一 [BUY.md](modules/strategy/BUY.md#st-35) | ST-35～37 完成临时编制及S04整体收口：最小价格间隔、附近数量、完整买入判断；新增25项用例，累计13功能/78用例，0个新增HTTP。 |
| S05-1 | [TAKE-PROFIT.md](modules/strategy/TAKE-PROFIT.md) | ST-38～39 完成临时编制、自检：统一完整经济输入/有效阈值/原保护价合同、FIXED及TRAILING；22项原验收保留。 |
| S05-2 | 同一 [TAKE-PROFIT.md](modules/strategy/TAKE-PROFIT.md#st-40) | ST-40～41 完成临时编制、自检及S05整体收口：H推进/冻结、兼容转换；新增23项、累计4功能/45项验收，0个新增HTTP。 |
| S06-1 | [STOP-LOSS.md](modules/strategy/STOP-LOSS.md) | ST-42～44 完成临时编制、自检：固定止损计划、正式触发及H01/H02有效触发状态；29项原验收保留。 |
| S06-2 | 同一 [STOP-LOSS.md](modules/strategy/STOP-LOSS.md#st-45) | ST-45 原止盈责任接管及S06整体收口完成；新增17项、累计4功能/46项验收，0个新增HTTP。 |
| S07-1 | [EVALUATION.md](modules/strategy/EVALUATION.md) | ST-46～47完成临时编制及自检：固定调度、行情/经济事实及完整对象；28项原验收保留。 |
| S07-2 | 同一 [EVALUATION.md](modules/strategy/EVALUATION.md#st-48) | ST-48～49完成临时编制及自检：完整正式轮、统一编排、原子提交；31项原验收保留。 |
| S07-3 | 同一 [EVALUATION.md](modules/strategy/EVALUATION.md#st-50) | ST-50～51完成Candidate查询/复核、原轮未知恢复及S07整体收口；新增33项，累计6功能/92项验收，0新增HTTP。 |
| S08-1 | [HISTORY.md](modules/strategy/HISTORY.md)（部分） | ST-52～55完成临时编制及自检：关键历史列表、正式轮/事件/候选详情，统一留存及只读；4个HTTP、32项验收。 |
| S08-2 | 同一 [HISTORY.md](modules/strategy/HISTORY.md#st-56) | ST-56～59及S08整体编制收口，自检PASS_WITH_NOTES；新增35项，累计8功能/8HTTP含SSE/67项验收。 |
| S08-OPT | [HISTORY.md](modules/strategy/HISTORY.md#st-52)及本文件 | OPT-01/02定向落实、全部优化确认，67项验收责任保持；静态自检PASS_WITH_NOTES。 |
| S09 | [Strategy README](modules/strategy/README.md)及整体收口 | 已完成59功能/28HTTP含SSE/5组Java23方法/436项验收及42原场景映射；OPT-08精简、自检PASS_WITH_NOTES。 |

P03 Portfolio/Trading/Account、P04 Backtest/Shadow 仍按后续独立授权编制，不提前创建五个模块的空目录或正文。

### Human 已认可的候选接口精简方向

| 模块 | 处理 |
| --- | --- |
| Market | GET /price、GET /sources 并入 GET /status；独立历史 POST retry 复用 MK-02 POST /chart/prepare 的明确重试分支。 |
| Strategy | 比较复用两份同币种源详情，独立 validate 复用创建/保存的权威校验；GET /control 并入轻量 GET /state；应用和控制的运行回执合用同准确 scope 下 GET /operations/{operationId}。 |

RW01 44 个 HTTP 入口（含两 SSE）对应候选 37 个（Market 9、Strategy 28），非强制数量目标。不得为凑数取消必要保护：GET 只读、实际获取、取消本次获取、释放需求保持各自语义；重试必须核原工作/修订、实际预算及来源限制。预览与确认、暂停与恢复保持独立；不取消原身份、防重、确认、授权或恢复边界。精确路径、DTO、异常及技术设计在各功能中确定；若出现实质取舍按 A/B 处理。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="sync"></a>

## 5. GitHub 持续同步与跨会话衔接

### 分批同步

- 既有正式设计主线是 `docs/replan`，临时稿与正式正文明确隔离。后续阶段普通获准编制成果放入 `_draft/`；正式 INDEX 不将草稿列为有效技术设计，不改原模块正文或已验收合同。
- 每完成一个有意义的已授权编制批次，同时同步实际 Markdown 和本文件动态区（当前停点、已完成、重要确认、未决项及依赖、待验、下一步）。重要决议确认或准备切换窗口时也在获准范围内同步，不等会话自动关闭；没有有效变化不用制造空提交。
- Human 最新指令优先。启动下一批、重要产品/安全变化、正式目录迁移、P03/P04、Codex、代码、真实账户读写各按授权边界执行。常规临时同步为本协作机制的一部分，在当前获准批次及相应白名单内执行；明确“暂不修改 GitHub”时先保留本地成果，不因本文件自行写入。不得用同步机制推定新的任务或正式正文修改权限。
- 每次 Git 写入前核实际 HEAD、文件白名单、父提交和相关保护；仅有实际必要改动，正常快进、不强推，意外远端变化先核清，不能自动覆盖。完成后回读实际远端 HEAD、父提交、变更文件及正文；没有本地工作区证据不宣称本地干净或同步。保存最新准确停点，当前提交自身的 SHA 不硬填到同一提交的正文；新窗口读取实际 HEAD 并核文件。
- 未确认的 A/B 项记录原规则、问题、候选与阻断范围；已确认的新决议保留实际结论及正式落点，后续获准纳入 PENDING/实际 owner，消除临时重复。保留原技术待验及原因。
- 不重复生成交接包。只有无法访问 GitHub、临时成果尚未获准同步或 Human 明确需要时才提供干净交接文件；不能把未同步成果假定已可从仓库读取。

### 模块收口、阶段正式迁移与独立审核

Market、Strategy 分别整体核查后，P02 全部功能及跨文件合同一致才另获明确授权做正式迁移：将 `_draft/` 实际成果移至新 `modules/` 结构，更新五份基础文档、PENDING 落实位置、全部相关验收及链接；删除被替代的 MARKET.md、STRATEGY.md 和已经迁移的临时文件，不留两套有效设计。WORKFLOW 长期保留并更新停点。原阶段已批准历史由 Git 保留，不新增永久变更日志。

批次自检必须核实际完整功能、接口字段及作用域、算法/数据/事务/状态、异常、真实引用、原规则与验收覆盖；分别报告静态检查、未执行工程验证及实际阻断。整体核查 P01、R01～R10、原 69 个详细场景、V/X、52 项 NOTE、P03/P04 责任及所有适用 B/N 技术待验。独立 Codex 审核另行授权，Human 验收后才继续后阶段；不能冒称 PASS 或提前标记 HUMAN_PASS。

全程保护 main、V1/V2/V3、根 README/AGENTS、其他分支、代码、真实业务数据及独立 HTML 演示线。HTML 演示分支不作为正式设计依据，不读写演示内容以替代实质技术设计；正式线不修改其分支。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="checkpoint"></a>

## 6. 当前真实停点（每次有效同步更新本节）

| 项目 | 当前状态 |
| --- | --- |
| 正式设计素材基线 | P02-RW01 `201a8e8773e10e83506f9b994025412e6e71b888`；P02正式迁移父基线 `efa250a330d133ae5da6be3c63409bbbfaf3a831`；实际HEAD每次只读核查。原各批由Git追溯。 |
| 已验收基线 | P01 原共同基础及 R01～R10 定向更新 HUMAN_PASS 均保留；V3 固定批准继承 SHA `d6932fe28e0678db858b5ad14aea20b545ca5d7e`，不拿其他 V3 提交替代。 |
| 决议状态 | R01～R10 HUMAN_CONFIRMED / PARTIALLY_INTEGRATED；保留 [PENDING](05-PENDING.md#p01-integration) 及 [P02 位置](05-PENDING.md#p02-integration) 原权威和技术待验，不新增 R11。 |
| P02-RW01 | 已被正式功能目录替代，仅固定Git历史追溯，原实质保护不废弃；不再审核旧稿。 |
| 最新 Human 确认 | J00及P03-N01～08、J01～J10路线已认可；J01-1/2及自检/实际同步已获Human认可，J01-1-N01～03、J01-2-N01～03已接受；仅授权J01-3及J01整体收口，不新增R11、不预选H。 |
| 本次授权及完成范围 | J01-3 DOCS_ONLY：[_draft/portfolio/ECONOMICS.md](_draft/portfolio/ECONOMICS.md)、[_draft/trading/FACTS.md](_draft/trading/FACTS.md)、[_draft/account/SOURCE.md](_draft/account/SOURCE.md)及本文件；基线 `06028d5a094bb021ce8bbe3d1cfe5522b641367f`，新增PF-03/04、TR-04三功能及32项验收；累计9功能/91验收，全部NOT_EXECUTED；J01联合静态自检PASS_WITH_NOTES。 |
| 当前停点 | **P03 J01整体临时编制及联合收口完成，待Human认可；J01-1/2已认可。P02 HUMAN_PASS及原验收基线 `0aef202a692f9a393ef09852b6b11569278c1f09` 保持，539验收NOT_EXECUTED。** |
| 下一步 | **等待Human另行授权J02公共资金、独立运行经济、份额、容量及NAV的分批编制前核对；不自动启动J02、H专项、正式迁移、Codex、P04或代码/真实账户操作。** |

### P03 联合编制路线与 J01 成果

Human正式认可J00 PASS_WITH_NOTES（核心原合同核查及实际迁移前后539验收行、52 NOTE逐行一致，69场景64一致/5定向修订；R01～R09待验仅两处已确认命名/打印更新；P03接缝关键词初筛118项并重点语义核对，非539项独立设计证明；V类本次差集匹配11行，原V20责任映射保持）。无已确认新增设计阻断；不关闭任何工程待验。

| 组 | 联合范围 |
| --- | --- |
| J01 | 原事实、经济身份及可靠交付；J01-1/2已认可，J01-3及J01整体收口完成待认可 |
| J02 | 公共资金、独立运行经济、份额、容量及NAV |
| J03 | 完整经济、精确价格及原保护对应 |
| J04 | H进一步轻量化专项，另行Human确认，不预选 |
| J05 | Portfolio公开经济输入及当前性 |
| J06 | Trading接纳及真实执行 |
| J07 | 止损接管与共同模拟模型 |
| J08 | Account来源、核清与安全 |
| J09 | REAL生命周期及遗留责任 |
| J10 | 查询、页面及三模块联合收口 |

| 已接受注意事项 | 实际保护 |
| --- | --- |
| P03-N01 | 唯一owner、准确依赖及私表隔离 |
| P03-N02 | 原根/修订/条件字段及无待交空窗 |
| P03-N03 | 完整经济、资金来源、精度、尾量及迟到责任 |
| P03-N04 | N1、人工许可、原保护及R05接管 |
| P03-N05 | R/C/G、有限预算、安全及恢复 |
| P03-N06 | 冻结摘要、遗留交接及安全删除 |
| P03-N07 | 共同模拟模型、实际观察及三用途隔离 |
| P03-N08 | H专项、公开经济能力、有界集合读取及全部待验 |

J01-1实际完成[TR-01/02](_draft/trading/FACTS.md#tr-01)与[PF-01](_draft/portfolio/ECONOMICS.md#pf-01)：真实成交根按稳定账户/环境/symbol/tradeId并核orderId，模拟按scope/原订单/合法观察；真实经济根跨归属不重立，来源/事实/经济目标/消费修订分离；正常原QSP请求与买入依据条件必填，BT保固定子运行配置不造应用快照，确证外部事实可无QSP关联，疑似漏单待核。逐项费用总/分项覆盖、未知/冲突/可靠后继及原币/历史估值区分。三内部功能、28项候选验收；0新增HTTP/SSE或公开Java组，不新增表、不单独发布事实或经济效果。J01-2必须定版T-PAGE/T-MERGE及同事务Portfolio待应用影响；J01-3定版T-ECON/ACK及原根差额；其余经济公式、H、N1、来源覆盖、结束及删除后续展开。

静态自检PASS_WITH_NOTES：三功能编号与28验收ID唯一、互引及原批准依据、正常/异常条件关系和原根保护核对；未运行Java/PG/真实来源/账户或故障测试。实际来源身份及费用覆盖、条件字段物理约束、跨周期安全删除及原子性仍D类。无新增A/B选择，原P03 H专项保持；P01/P02及R01～R10、原52 NOTE/69场景/539验收、V/X/B/N/SEC及UX/PERF/SEAM全留。J01-1批次已获Human认可（非P03正式验收或独立审核）。

J01-1-N01～03 Human已接受：真实来源ID/费项覆盖及后继待验；跨归属原根、物理条件约束及最小保留证据待设计/验证；归一定位不独立发布，J01-2须保证事实/待交/P影响同事务。

J01-2实际完成[AC-01](_draft/account/SOURCE.md#ac-01)、[TR-03](_draft/trading/FACTS.md#tr-03)、[PF-02](_draft/portfolio/ECONOMICS.md#pf-02)：T-PAGE原观察/C/G/待交/影响及回执同提交；T-MERGE原事实/修订/待交/自身头与P自有影响登记同事务，登记失败整体不成；Account来源ACK仅准确可靠接收范围，旧ACK不清新pending，直接响应/流失败保原可能责任及缺口；P独立流/NAV经Account公开头和自身影响核查，不反向依赖Trading。新增候选公开组AccountSourceDeliveryApi四方法、PortfolioEconomicDeliveryApi一登记方法（累计本批2组5方法，J01-3再补经济应用），0 HTTP/SSE、不新增表或消息平台。原28验收行保持，新增31项；累计59项均NOT_EXECUTED。J01-3仍负责完整T-ECON、差额/掩码、消费回执及经济ACK；J08保实际读取预算/端点/账户比较/安全。静态自检PASS_WITH_NOTES；实际PG事务传播、故障/直接输入未存保护、来源覆盖与准确ACK证据待验。

J01-2后续三项注意：N01同库公开事务参与及失败/未知不可分裂须实测；N02来源页多目标/子范围完整接收及旧ACK/新pending须实际覆盖；N03直接输入未存、未知原根/责任转接及有证已应用ACK延迟的实际保护须验证。无新增A/B决议；全部原R01～R10、52NOTE/69场景/539验收、V/X/B/N/SEC、P03-N01～08、UX/PERF/SEAM、S03～S09及MIG待验保持。未启动J01-3/J02/H、Codex、正式迁移、P04或代码。
J01-2-N01～03 Human已接受，保同库事务传播/失败未知、多目标及准确ACK、直接输入未存与原责任转接的实际工程待验。

J01-3实际完成[PF-03](_draft/portfolio/ECONOMICS.md#pf-03)、[PF-04](_draft/portfolio/ECONOMICS.md#pf-04)、[TR-04](_draft/trading/FACTS.md#tr-04)：原根可靠目标与已应用值差额、knownMask/finalMask及准确消费依赖、原经济回执、T-ECON完整原子集合及未知恢复、无Fill流直接消费及来源ACK、经济运输ACK与业务pending分离。新增PortfolioEconomicDeliveryApi两方法applyEconomicFacts/readEconomicReceipt；J01累计2组7候选公开方法、9功能/91验收（原59验收行保持，新增32），0 HTTP/SSE，不新增表或通用平台。J01整体联合静态收口PASS_WITH_NOTES：AC-01 T-PAGE→TR-03 T-MERGE/PF-02同事务登记→PF-03 T-ECON→TR-04准确ACK；PF-04直接消费Account无Fill流。原根、条件字段、原修订、已证分量、可靠回执及未解影响连续；Account/Portfolio无反向依赖，模拟真实私有调用为0的设计要求保持。原经济三阶段及成本更正算例保留，工程未执行。

J01-3非阻断注意：N01实际精确差额/掩码/闭包及真实PG原子性和未知恢复仍待证，J02/J03必须细化全部目标公式和实际数据；N02准确接收范围与已应用/未解范围分离，PENDING_EVIDENCE的运输ACK仅在自身未解责任可靠承接时成立，实际崩溃/旧ACK/新修订须验证；N03跨周期原根/无Fill来源归属/合法流前锚及最小保留证据、纵向真实Fill→Portfolio→Strategy→Trading仍待J02/J03/J05/J09和工程证据。无新增A/B决议，不预选H。保全部R01～R10、52NOTE/69场景/539验收、V/X/B/N/SEC、P03-N01～08、UX/PERF/SEAM、S03～S09/MIG及所有原待验。J01不是P03正式验收，不自动启动J02。
### 正式成果入口

| 模块 | 实际成果 |
| --- | --- |
| [Market](modules/market/README.md) | 5份正式文件，22功能/9HTTP含SSE/14Java方法/103验收/27原场景 |
| [Strategy](modules/strategy/README.md) | 9份正式文件，59功能/28HTTP含SSE/23Java方法/436验收/42原场景 |
| 原临时稿完整基线 | [迁移父提交](https://github.com/ddqqbb/qsp/commit/efa250a330d133ae5da6be3c63409bbbfaf3a831)，不再保留重复有效正文。 |

CHART 原选定样版仍可从 Git Blob `62043d9f068d944b26f604fbff046625dae271e3`（原 SHA-256 `deec1268dfa32247752a5ccf13bc2cf1f16f4bec2a7954b754f09928c42041eb`）追溯；M04 已获授权定向调整其接口、链接及状态说明，不改变选定组织方式。四份功能稿的103项原用例行逐字保留，全部 NOT_EXECUTED。原 RW01 Market 验收实际详细表27行（输入7、来源7、存储3、价格6、图表4；标题原21项及后加夹具），见 [联合映射](modules/market/README.md#verification)。旧正式素材链接保持可追溯，临时稿间改用实际相对链接。

### 模块收口与唯一导航

Market [README](modules/market/README.md#verification) 已收口22功能/9HTTP含SSE/14公开Java方法/103项验收及27原场景；Strategy [README](modules/strategy/README.md#closure) 已收口59功能/28HTTP含SSE/23公开Java方法/436项验收及42原场景。各批正文、实际决议、验收、注意事项及原待验按README导航回读；原详细批次回顾由Git保留（[S08-OPT前完整停点](https://github.com/ddqqbb/qsp/blob/83a78c060b22e82126d99c046d42e655b677bed3/docs/V4.0/06-WORKFLOW.md)），不再重复作为第二业务正文。S09不改八份正文及Market，原有效合同保持。

### 已确认：指标与买入信号命名（S01 编制前补充）

HUMAN_CONFIRMED / 待正式落实。指标及信号命名均已确认，作为 R04 的组件标识及展示命名细化记录，不新增 R11，不改变现有指标/信号数学条件、参数、状态、精度、三态、依赖、合法输入、机会组合或交易保护。原文档和固定 V3 的旧标识保持可追溯。

| 原试编标识 / 版本 | 固定编号（code） | 中文显示名（displayName） | componentId | 初始 algorithmVersion |
| --- | --- | --- | --- | --- |
| EMA / ema-r01 | IND-01 | 指数移动平均线 | EMA | ema-r01 |
| SMA / sma-r01 | IND-02 | 简单移动平均线 | SMA | sma-r01 |
| S01 / s01-r01 | SIG-01 | 双均线多头 | MA_ABOVE | ma-above-r01 |
| S03 / s03-r01 | SIG-02 | 前收盘价比较 | PRICE_ABOVE_PREV_CLOSE | price-above-prev-close-r01 |
| S08 / s08-r01 | SIG-03 | 主动买入成交额占比 | TAKER_BUY_QUOTE_RATIO | taker-buy-quote-ratio-r01 |

- SIG-01 仍是同位置合法短均线 > 长均线，EMA/SMA 四种组合、相等 FALSE，不要求金叉。SIG-02 仍是所选根形成当前价或完成 close > 准确时间相邻前一完成根 close，不是本根 open 比较。SIG-03 仍为同根同版本 takerBuyQuote×100 ≥ quoteVolume×thresholdPercent；分母0或缺证 UNKNOWN。原 R04/R06 全部算法及验收保持。
- IND 为指标固定展示编号，SIG 为信号固定展示编号，两类独立编号；新增指标从 IND-03 顺延，新增信号从 SIG-04 顺延，至少两位数字，超过99自然扩展，不为未确定组件预占编号。编号一经分配不因停用、删除、排序或算法升级而改变/复用，不表示优先级、权重、业务主键或运行顺序。EMA/SMA 原技术身份及版本不改，仅增加 IND 编号；六项机会、止盈/止损不纳入该编号体系。ST/MK 功能编号及 S01 编制批次编号不是组件编号。
- 原轻量内部注册维护 code/componentId 一一对应，完整编号（含 IND/SIG 前缀）唯一，所有同一组件算法版本共享固定编号；(componentId,algorithmVersion) 唯一查找实际实现，冲突拒绝。IND 对应 kind=INDICATOR，SIG 对应 kind=SIGNAL。两类共用原 ComponentDescriptor，包含 code、kind、componentId、displayName、algorithmVersion 及原参数描述、输入能力、兼容性等必要字段。指标仍须表达实际参数、输入/依赖、具名输出（允许单值/多值）、必要初始化/前态/递推及验收；不为未来未确认指标预先设计算法或通用表单平台。中文 displayName 是展示名称，可作不改变算法含义的说明优化；不另建名称身份。界面可显示“SIG-01 · 双均线多头”，在信号内部指标选择中显示“IND-01 · EMA”“IND-02 · SMA”；指标参数继续嵌入信号实例，不新增独立指标管理页或全局可变指标配置。用户自定义完整策略名称及 R08 同symbol唯一规则不变。
- 业务配置及固定快照仍使用 componentId+algorithmVersion 和独立 itemId、参数、位置、启用、权重等原必要依据；不将 code/displayName 再作为重复业务主键或可编辑参数，不新增编号表/配置平台/插件平台。指标及信号实质算法变更用新算法版本，新增不同业务含义组件才分配新组件标识及其类别编号；禁止静默升级旧快照，沿 R04 原兼容规则。不得仅为 V4 未开发的旧试编编号建立运行时兼容别名或迁移平台；若实际发现既有数据兼容责任，先核证据并按 R04 处理。
- IND-01/02 继续使用原 EMA/SMA 公式、周期及价格字段参数、合法连续样本、种子、形成值临时计算、完成态仅推进一次、精度 decimal-r01、缺根/冲突保护及原独立状态身份；不因新增展示编号而改变算法版本、状态格式或合法起点，不增加额外预热。指标纯计算不自行取数、提交状态或交易，仍由 Strategy 统一固定输入及可靠提交。
- [S01 CONFIG](modules/strategy/CONFIG.md#component-registry) 已落实 IND/SIG 注册与描述、信号新 componentId/algorithmVersion、原 EMA/SMA 技术标识/版本及配置校验（保 MAConfig.kind=EMA/SMA）；S04 BUY 已落实 IND-01/02、SIG-01～03 原公式、参数、输入/输出、状态、精度、版本及验收映射。后续各功能及验收一致使用已确认标识，编号和描述不作为重复业务主键。本次P02正式迁移已按准确映射统一正式模块及共同文档中的旧编号；严禁按数字相同直接替换（旧 S03 对应 SIG-02，而非 SIG-03）。旧编号只用于追溯原材料，原 V3 和历史批准记录不重写。现阶段不新增 RSI/MACD 或其他组件。
- 验收须覆盖 IND/SIG 各自编号顺延、完整 code 与 kind/componentId 映射唯一、同组件多版本共享编号、重复注册拒绝、同版本快照完整、展示编号/名称不影响算法、EMA/SMA 原精确值/种子/形成及完成态、缺数保护、旧版不兼容明确提示、后续新组件不改既有算法及原真实执行合同。全部实际技术待验保留，未执行工程测试。

### 当前待确定事项与保留责任

| 事项 | 当前处理 |
| --- | --- |
| 正式评估间隔默认 15s 可配置 | [S03 A-01 已确认](modules/strategy/CONTROL.md#a01-evaluation-interval)，无待定产品选择；各运行固定，REAL 初始化、Shadow 初始化、BT任务确认。S07 展开正式计划/实际锚点及轮，P03/P04 落实初始化/任务 owner；三项 NOTE 继续 D 类待验。 |
| 浮动 H 兼容转换、经济及订单责任 | 进一步轻量化讨论、买入快照/原请求条件必填或可空、经济原根业务键与修订分离、完整 P/T/S/H、费用、N1/N2/N3、来源及遗留责任由 P03 承接，不提前关闭。 |
| Backtest/Shadow | 整体历史删除单独讨论、固定配置、可信恢复、共同模拟及留存由 P04 承接。 |
| Market D 类 | R06 全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、B-03 P0 CONTRACT_OPEN；真实端点能力/单位/精度/分页/覆盖、最近性/同时间证明；独立真实盘口时效及连续性政策未证，不套成交3秒，不用K线替代。源控制、限额、回执/保护发布并发、未知提交/崩溃恢复、连接封闭、固定引用寿命、全程序资源与性能、备份均待实际工程证据。保留原全部 B/N、V/X、NOTE、B-05 等责任。 |
| 验收 | 本批仅内容与结构自检，未执行Java、PostgreSQL、真实Binance能力、Mermaid渲染或故障测试；未独立审核、未Human验收。 |

### S02/S03 已确认补充（原完整规则保留）

**A-01（S02，非 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实正式功能正文。** 作为 R08 应用效果补充，不新增 R11，正式落点已统一，保原已批准P01范围。[唯一应用效果判定](modules/strategy/APPLICATION.md#application-effect) 及 [A-01 已确认规则](modules/strategy/APPLICATION.md#a01-application-effect)：同一源策略身份、完整业务配置、配置格式及算法版本均相同，即使名称、说明或未实际应用的中间编辑导致源revision变化，再次明确应用仍复用现行快照。无实际改绑则NO_CHANGE，仅保存必要原回执，不推进应用/绑定/执行代次或重建指标/H/止损；明确合格旧份额实际改绑为APPLIED、复用现行。原快照的snapshotId、sourceName/sourceRevision、实际应用时间/操作/依据、固定配置及快照计数保持历史事实。不同源ID同参数、实际配置/格式/版本变化以及真实X→Y→X仍产生新快照；普通源保存不生成快照。比较只用准确现行同scope实际完整配置及版本对，不扫描旧快照去重、不仅凭名称/hash/所谓数学等价。SOURCE 即使预计复用也须锁核当前实际源身份、存在性、expectedSourceRevision/完整内容和全部实际影响；预览后源变化仍重预览或准确拒绝。target.fixed保拟实际使用的历史固定依据，另保本次selectedSourceRevision及实际选源名称/确认依据；页面区分当前源和原快照名称/修订，不改写历史。CURRENT 仅现行快照，无源依赖；可靠同键重送优先返回原结果。选中任一不合格仍整体拒，未选及原订单/追踪/止损/其他独立保护保持。已补齐 ST-12-T04、ST-13-T02，原其余28项用例逐字不变。废弃候选不再维护，由Git历史追溯。

**A-01（S03，非 S02 A-01 或 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实正式功能正文。** [正式评估计划](modules/strategy/CONTROL.md#a01-evaluation-interval)：REAL 各准确运行在初始化前配置正式评估间隔，默认15s，原初始化可靠成功时固定；待启动、运行、暂停、切版、重启及普通配置重载均不改，需改变须依原生命周期建立新周期。首次 START 独立确认，不凭初始化自动评估；实际合法锚点及原计划调度见[EVALUATION](modules/strategy/EVALUATION.md#schedule-contract)。Shadow 原初始化固定计划（anchor/interval），Backtest 原任务确认固定公共实际计划，均不改变原条件，P04 负责。每运行实际计划独立，归运行头/原固定条件，不混入 StrategyConfig、快照、算法版本或普通展示。新初始化默认15s，缺失旧计划不填默认。统一正式轮保持买入、FIXED、TRAILING/H、止损；15m/5s展示/1s模拟观察/行情通知各自独立，原事实与安全保护及时处理。无动态自适应、行情驱动额外轮、独立高频止盈/止损线程或新修改API。复用 schedule_anchor/interval/revision、原稳定 roundKey、真实控制/执行代次；REAL/Shadow 不重叠、不补漏轮、候选不延长原下一计划点，BT 完整历史钟。统一轻量调度/初始合法错峰为 C 类技术方向，不为错峰修改固定计划或增加每币种线程池，不声称性能已测。此项为既有 R03/R07/R10 计划边界补充，不新增 R11；正式迁移落实 Strategy 控制/评估、SYSTEM/DATABASE/DEVELOPMENT、P03/P04 原 owner，PENDING 本批不改。废弃候选不继续维护。

### 当前有效开放责任与迁移注意事项

- 原各批自检PASS_WITH_NOTES不是工程证据，所有验收NOT_EXECUTED。原R01～R10、52 NOTE、69详细场景、V-01～20/X-01～31、B-01～05/N1/N2/N3及全部原技术待验、S03-A01-NOTE-01～03、S04～S08已接受编制注意事项、R07/R08/R09 NOTE-01～04、F02-N01～05、F05-N04/N07/N08、全部40专项及P02-PRE-N01～06保持，见 [DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](05-PENDING.md)、[Market](modules/market/README.md#verification) 与 [Strategy](modules/strategy/README.md#closure) 和各功能实际验收。真实Unicode/SQL、精度、来源、独立盘口时效、真实账户、PG原子性/锁序/未知/旧执行者封闭、原事实与经济待交、原接纳/发送/撤核、时钟/调度/共享资源、分页/SSE/打印、备份及灾后均待工程证据。
- P03保真实经济/费用、原根与修订、买入快照/原请求条件可空、公共及运行资本锁序、遗留/清理/原责任、完整P/T/S/H、H兼容进一步轻量化专项（不预选方案）；P04保固定配置/数据集/历史槽/检查点/Shadow栅栏、模拟执行/恢复及整体历史删除另议。不提前完成。真实持久Fill→Portfolio→Strategy→Trading纵向验证，不用手拼DTO。
- 最新120条完整PrintBlock（不是120行），后台及浏览器FIFO，资源不足可少于120，原8MiB全进程关键临时事件及单连接128条且256KiB待验；BT零打印。OPT-01/02优先于旧分页/通知描述。本次正式迁移统一SYSTEM/DATABASE/DEVELOPMENT/PENDING及模块正文中的旧接口、旧编号、A-01、120条、OPT规则，保原V3和已验收记录，不提前清PENDING。
- S09-N01～03保接口/唯一主定义、原决议与验收迁移、跨owner工程接缝；[S09整体自检](modules/strategy/README.md#closure)。完整原批次内容可按上方固定Git历史追溯；不关闭任何未落实决议或待验。

<a id="s08-opt"></a>

### S08-OPT 最新有效优化确认及定向落实

Human正式认可联合收口PASS_WITH_NOTES。OPT-01～05、07～08 HUMAN_CONFIRMED；OPT-06不合并，原五组公开Java合同23方法保持（Config 4、Application 5、Control 6、Evaluation 6、StateQuery 2）；OPT-09仅确认P03专项讨论，不选择H转换方案、不改变原共同正仿射转换、激活/推进/冻结/恢复/缺证限制或新增重置入口。OPT编号仅本轮定位，不新增R11或决议文件。

| 优化 | 已确认最新有效合同及实际取舍 | 责任/正式落点 |
| --- | --- | --- |
| OPT-01 | [ST-52](modules/strategy/HISTORY.md#history-pagination)默认最近100条，普通动态keyset，真实排序键/范围及单页准确性保持；正常并发新增/删除不要求游标失效，允许本次遗漏迟到记录，刷新重新读，身份去重；放弃固定跨页快照/完整遍历保证，不减真实历史留存、详情、安全清理及错误区分。 | 本次HISTORY已落实；S09导航及本次SYSTEM/DEVELOPMENT/PENDING对齐。 |
| OPT-02 | [ST-59](modules/strategy/HISTORY.md#stream-seam)REST权威、SSE变化提示和临时打印；可合并可替代中间通知，简单有证接续或建立通知接收边界后有界读，读中变化保待重读，不能证明接续不追逐条补偿。缺口/安全/真实范围/epoch/旧响应/资源保护保持；120条完整日志FIFO及BT零打印保持。 | 本次HISTORY已落实；Market MK-06已有有证接续或重读，必要完成根/更正/质量不删；本次迁移已统一SYSTEM共同表述。 |
| OPT-03 | 仅写实际必要变化（含真实证据/完成位置/修订，不仅显示数值），普通轮可信进度仍可靠，同一必要原子集合不变，不延迟跨轮批量提交；减少重复写不减少实际证据。 | EVALUATION/BUY/TAKE-PROFIT/STOP-LOSS原合同已支持，S09强化导航，实施及DEVELOPMENT验证真实写入与原子性/故障。 |
| OPT-04 | 同轮兼容行情、算法参数/版本/起点/可信前态、六机会原事实及适用经济/价格证据复用；EMA/SMA可信增量，普通有界映射，不建通用缓存，不共享跨运行可变状态/权限。 | BUY/EVALUATION及Market INPUT/SOURCE/PRICE原合同支持；S09强化，实际调用次数/等价性/资源待验。 |
| OPT-05 | 程序级共享有界调度/执行/连接及兼容行情订阅，独立运行状态；初始化可错峰，已固定计划不移动；真实资源竞争按原必要业务优先，不降精度/偷跳轮/自动暂停他运行。 | CONTROL/EVALUATION/Market原合同支持；S09及实施验证。 |
| OPT-06 | 原StateQueryApi独立保留，不合并、不删两项查询，不意味着独立服务/线程/数据库。 | S09按五组23方法如实列目录。 |
| OPT-07 | 实际业务职责组织普通类/纯函数/轻量注册，单一业务权威、原子集合及有界内存；不建通用插件/工作流/事件溯源/独立日志/Redis/消息平台或每功能独立线程池，不提前抽象。 | WORKFLOW长期规则、S09及后续SYSTEM/DEVELOPMENT/实施方案审查。 |
| OPT-08 | WORKFLOW保最新规则/授权/停点/未落实确认及全部待验或准确引用；已被主定义完整承接的重复回顾压缩，历史由Git保存，不设强制行数。 | S09已建立可靠README导航并压缩重复批次回顾；保有效确认、待验及固定Git历史。 |
| OPT-09 | 仅留P03结合真实经济、partial、费用及原保护对应关系讨论H简化；保持原全部可证转换及缺证限制，不提前选方案。 | P03专项，S09保责任。 |

此前S08-OPT只改HISTORY与WORKFLOW。静态自检PASS_WITH_NOTES：ST-52-T06～08、ST-59-T01～03/T06共7项定向调整，其他60项验收不变；ST-53～58正文逐字保留、8功能/8HTTP含SSE/67项验收ID及本文内部锚点保持。Market 22功能/9HTTP含SSE/103项、Strategy 59功能/28HTTP含SSE/436项，合计81功能/37HTTP含SSE/539项责任不删，全部NOT_EXECUTED。原三项编制注意事项、原R01～R10及52 NOTE、69详细场景、V/X、B-01～05/N1/N2/N3、全部S02/S03 A-01及各阶段注意事项、P03/P04与其他原技术待验完整保持（见上文及原PENDING/DEVELOPMENT）。实际单页SQL、动态分页、SSE连接读取竞态/合并/资源、真实写入/调用次数/共享调度及原事务故障均待工程证据。当时未独立审核、未正式迁移。S09已另获授权完成临时收口；本次正式迁移、独立审核、最小收口及Human设计验收均已完成。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="p02-review-closeout"></a>

### P02 独立审核与三项 P2 最小收口

- Codex 独立只读审核基线：[4da718d1b81a381b3cbb4b51abc53fad3bea3eb6](https://github.com/ddqqbb/qsp/commit/4da718d1b81a381b3cbb4b51abc53fad3bea3eb6)；报告结论 **PASS_WITH_NOTES**，未发现可确认的新增P0/P1设计阻断，3项P2。报告称完整读取AGENTS及21份V4文件，1643次本地链接核查通过；24项买入数学检查、720次三态组合核对及40项经济断言与正文一致。上述为Codex报告所述静态证据，不是工程验收；其本地旧工作区未用于替代固定远端正文。
- Human 当时认可独立审核、ChatGPT 定点复核和三项P2并授权最小修订；该次授权本身不是P02 HUMAN_PASS，后续正式验收另行确认。ChatGPT 已核实际远端原文与四项DATABASE落点；不冒称重新执行Codex数学夹具或读取其本机临时报告。
- P02-N01：修订CONFIG中S02 A-01旧待核表述、CONTROL旧S04授权停点、EVALUATION的ST-52～59未编制表述、CHART/SOURCE旧迁移时态及紧邻过时状态；当前权威以实际功能及WORKFLOW停点为准，不修改业务合同或验收行。
- P02-N02：INPUT原L90/L166三个旧S08信号称谓改为SIG-03；零分母UNKNOWN、90/120=75%、算法版本及Market不执行信号均不变。
- P02-N03：以下补录本会话《P02 迁移前补充核查报告》中MIG-N01～03原始要求，Human已明确认可恢复原文及最小收口。原始报告来自本会话，不伪造Git历史来源；正式迁移证据为上列固定提交及独立审核报告。

| 原编号 | 原始要求（原文） | 实际承接及剩余验证 |
| --- | --- | --- |
| MIG-N01 | 迁移时逐个重定向有效链接，保留固定历史追溯链接；候选树生成后完成实际链接验证 | 14份正式模块文件、7份基础及协作文档已迁移，旧16路径移除；正式迁移静态路径/锚点核查及Codex报告1643次本地链接核查通过。固定历史材料保留追溯用途；历史外部链接未穷举审核。 |
| MIG-N02 | 落实四项 DATABASE 字段及索引语义对齐，不增加无必要数据表 | [DATABASE 运行表](03-DATABASE.md#table-strategy-runtime)：固定schedule_interval、必要可信进度及未知恢复；[计算状态表](03-DATABASE.md#table-strategy-calc-state)：种子前completed_position；[关键轮表](03-DATABASE.md#table-strategy-key-round)：evaluation_at分页。DB-MIG-01～04已定点核实；Market三表/Strategy九表不变，真实DDL、索引及PG证据待验。 |
| MIG-N03 | 迁移前后实际比较69项详细场景、539项验收、52项NOTE及所有原技术待验，不仅比较数量 | 正式迁移539项验收行保护、69原场景64逐行一致/5项获准定向修订；52 NOTE、V20/X31/B5逐行一致。Codex报告实际逐项审核验收语义、原场景承接、原NOTE及技术责任；[DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](05-PENDING.md#r10-verification)及各模块责任保持。全部工程验收NOT_EXECUTED。 |

原三项P2最小收口仅八份现有文档，原539项验收行、69场景、52 NOTE、V/X、B/N、P01历史、R01～R10、120条打印、OPT及所有技术待验不变。P02-N01～03修订后最终定点复核PASS；Human已另行正式确认HUMAN_PASS，不得改写Codex原结论为PASS，不得自动启动Codex、P03/P04、代码、真实数据库/账户操作。

<a id="p02-preacceptance-notes"></a>

### P02 正式验收及后续编制注意事项

Human正式确认P02设计阶段 **HUMAN_PASS**，验收基线 [0aef202a692f9a393ef09852b6b11569278c1f09](https://github.com/ddqqbb/qsp/commit/0aef202a692f9a393ef09852b6b11569278c1f09)。保留原独立审核PASS_WITH_NOTES、三项P2最小收口、ChatGPT最终定点复核PASS；验收前产品体验、轻量化及P03衔接专项审查PASS_WITH_NOTES获认可（无新增验收阻断、无须立即修改P02业务合同或新增产品决议）。专项审查为实际正文阅读及假设成本推演，未执行浏览器/HTML联测、Java/PG/性能测试。以下仅为后续编制及实施注意事项，不新增R11、不预选经济或H方案，不新增API/表/模块或安全许可。

| 编号 | 后续注意事项及边界 |
| --- | --- |
| UX-01 | 前端在同一运行页面集中暂停、选择源、预览应用/改绑、确认及恢复；保独立原命令与确认，不自动恢复。P03初始化已可靠固定初始策略时不重复要求独立应用；首次START仍独立确认。 |
| UX-02 | 默认运行/买卖方向、实际受限范围/主要原因、是否需本人处理；技术详情按需展开，不把RUNNING当许可或掩盖真实限制。 |
| UX-03 | 展示自动处理中、部分受限、需本人处理三层；保真实Reason及现有合法入口，不增后端状态枚举/待办平台，不盲重发未知操作。 |
| UX-04 | P03公共首页集中显示待恢复运行及进入对应恢复流程；保逐运行本人确认，不增全局启动、批量恢复授权或自动恢复。 |
| PERF-01 | 实施时同一窗口共用同资源权威GET结果；5s展示、SSE补读、手动刷新共预算/退避及待更新状态，每资源至多一GET在途，隐藏详情按需读。 |
| PERF-02 | P03 readRoundBasis等优先有界集合读取，避免逐份额N+1查询；保完整对象、精确修订、证据及原子复核，不强求一SQL/无限集合或第二账本。 |
| PERF-03 | P03 quoteExit/solvePrice等仅在真实完整经济basis、费用情景、价格、目标及规则有证等价时复用，保最终当前性及原保护，不跨份额/运行共享可变经济。 |
| SEAM-01 | P03真实Fill/费用/更正一次经济应用、原根与修订分离。 |
| SEAM-02 | P03公共及运行资金、独立归属与共享资本竞争。 |
| SEAM-03 | P03完整P、B/C/Q/q、尾量、混合费及精确保护。 |
| SEAM-04 | P03正式轮完整经济输入、对象集合、有界读取及当前性复核。 |
| SEAM-05 | P03 Candidate与实际订单、接纳/Claim/Permit/发送/撤核。 |
| SEAM-06 | P03初始化、首次START、结束及遗留责任。 |
| SEAM-07 | P03结合真实经济讨论H兼容进一步简化，仅讨论，不改现行正仿射映射、激活/冻结/恢复/缺证保护。 |

P03先联合核真实事实、完整经济、资金与执行接缝，不分别封闭三owner后拼接；实际未决事项按A/B/C/D及另行授权处理。P04原固定数据集、模拟、检查点、Shadow栅栏及整体历史删除专项保持。R01～R10仍PARTIALLY_INTEGRATED，P01及P02已验收适用正文为主，后续owner和全部技术待验不关闭。全部539验收NOT_EXECUTED；不以设计验收推定真实账户资格或工程正确性。

<a id="new-chat"></a>

## 7. 新会话启动词

> 继续 QSP V4，请先读取 ddqqbb/qsp 仓库 docs/replan 分支下的 docs/V4.0/06-WORKFLOW.md，按照其中最新协作规则、工作进度及授权范围衔接当前任务。

新会话先读实际远端 HEAD 和本文件，核清当前已完成稿、未决项及下一步，遵守 Human 最新明确指令。不需要重复上传交接包，不重复已确认事项，不回退到旧组织方式。不因读到本文件而自动启动下一批、修改正式设计、启动 Codex 或代码开发。

[返回协作入口](#start) · [当前停点](#checkpoint)
