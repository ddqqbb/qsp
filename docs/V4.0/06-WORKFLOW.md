# QSP V4｜协作规则与工作衔接

> 长期协作入口（非产品技术设计正文）。本文件由 Human 与 ChatGPT 共同维护，用于跨会话持续编制、重要事项确认、成果同步及后续 Codex 审核。只保留最新有效约定和工作停点，不积累聊天记录、废弃方案或逐次提交日志。任何执行授权以 Human 最新明确指令为准。

<a id="start"></a>

## 1. 新会话先读这里

- 仓库：`ddqqbb/qsp`；正式设计主线：`docs/replan`。
- [当前工作停点](#checkpoint) 是本轮衔接入口；[协作规则](#collaboration)、[编制标准](#writing-standard)、[编制路线](#plan)、[同步规则](#sync) 必须继承。
- 新会话先只读取得 `docs/replan` **实际远端 HEAD**，按该提交读取本文件、实际已完成正式成果及相关设计，不以旧聊天摘要或文件名推断状态。比对停点、实际目录、授权和依赖是否一致；变化先核清，不覆盖别人的修改。
- 正式资料：[00-README](00-README.md)、[01-INDEX](01-INDEX.md)、[SYSTEM](02-SYSTEM.md)、[DATABASE](03-DATABASE.md)、[DEVELOPMENT](04-DEVELOPMENT.md)、[联合导航](01-INDEX.md#joint-contract-navigation)；原临时决议已按条件移除，见[收口记录](#p05-close)；以后实际存在按需重建的05-PENDING.md时按实际未证范围核其原确认及移除责任。先读当前任务相关内容，不要求每轮机械通读整个仓库。
- P01/P02原设计验收HUMAN_PASS保持；P03 J00～J10及MIG-1～5正式编制迁移获Human认可。首次Codex独立审核固定f30ae560f110653802ce7927cdc7620a78d69955为REWORK_REQUIRED（REV-01 P1/C、REV-02 P2/C），历史不改；[六文件最小修订](#p03-review-fix)固定2e389c07dae0ddfafd3932bba05aff7860abaa8f，独立定点复核PASS、ChatGPT交叉复核PASS及Human认可保持。[六实验定向吸纳](#p03-lab-absorption)固定45e20a7604eabd615156b23226f9ee77f5d2168f，Human认可；该目标独立增量复核REWORK_REQUIRED（INC-01 P1/C、INC-N01 P2/C），其余五实验及H-A PASS。[两文件最小收口](#p03-lab-inc-fix)固定1a2cf311451255a9389472aedd1f15f31aded33e，Human认可修订、Codex最终定点复核PASS及ChatGPT实际交叉复核PASS。Human于2026-12-08正式确认P03设计阶段HUMAN_PASS，固定设计验收基线1a2cf311451255a9389472aedd1f15f31aded33e；唯一正式验收记录见[P03 HUMAN_PASS](#p03-human-pass)。P04设计阶段亦已HUMAN_PASS，固定验收基线10487350128f7b4484bddd114131439d6a21393b，见[P04 HUMAN_PASS](#p04-human-pass)。P05设计阶段已获Human正式验收HUMAN_PASS、CLOSED，固定设计验收基线e9e3360a88349803f74818b1285d35092c63e521，见[P05 HUMAN_PASS](#p05-human-pass)。P06独立首审REWORK_REQUIRED + INCOMPLETE历史保持，见[P06首审及修订](#p06-review-fix)；定点复核及覆盖收口已完成，三项发现设计层闭合、18行现行必要设计覆盖COMPLETE、最终组合独立技术审核PASS_WITH_NOTES；P06 HUMAN_PASS、CLOSED，V4整体开发设计HUMAN_PASS，见[唯一正式验收记录](#p06-v4-human-pass)。全部工程NOT_EXECUTED；未来增量、实施及工程另获授权。正式入口见[总目录](01-INDEX.md)、[唯一DATABASE](03-DATABASE.md)、[验收](04-DEVELOPMENT.md#p03-verification)、[决议落点](01-INDEX.md#joint-contract-navigation)；[MIG-5迁移父基线完整历史](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/06-WORKFLOW.md)保持。
- 正式目录以实际owner功能、SYSTEM、唯一DATABASE及DEVELOPMENT为当前正式主定义与验收；INDEX仅导航。P01～P05已验收设计实质合同保持，原PENDING已按获准条件移除；未来临时决议未证承接范围仍按已确认有效条款核对，移除须满足原条件；候选与固定历史不并列成为第二权威。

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
| 05-PENDING.md | 按需建立的临时待落实产品决议及技术责任；本次原文件已按条件移除，未来确有事项再建，按原规则覆盖核对并获验收后处理。 |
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
| M04 | [Market README](modules/market/README.md) 及整体收口 | 已完成临时收口、自检；22功能、9个HTTP/SSE、103项原用例；三公开Java接口统一，正式迁移完成，当时独立审核/Human验收待授权（历史）；P02及整体V4后续已获Human正式设计验收。 |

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

原P02编制路线记录（历史）：P03 Portfolio/Trading/Account、P04 Backtest/Shadow 仍按后续独立授权编制，不提前创建五个模块的空目录或正文。 后续P03、P04及P05均已正式完成并获Human设计验收HUMAN_PASS；本段仅原历史编制路线，不为当前任务授予授权。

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
| 已验收基线 | P01 原共同基础及 R01～R10 定向更新 HUMAN_PASS 均保留；V3 固定批准继承 SHA `d6932fe28e0678db858b5ad14aea20b545ca5d7e`，不拿其他 V3 提交替代；P02原设计HUMAN_PASS基线 `0aef202a692f9a393ef09852b6b11569278c1f09` 保持；P03设计阶段HUMAN_PASS固定验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`，见[P03正式验收记录](#p03-human-pass)；P04设计阶段HUMAN_PASS固定验收基线 `10487350128f7b4484bddd114131439d6a21393b`，见[P04正式验收记录](#p04-human-pass)。；P05设计阶段HUMAN_PASS固定验收基线 `e9e3360a88349803f74818b1285d35092c63e521`，见[P05正式验收记录](#p05-human-pass)，P06 HUMAN_PASS、CLOSED及V4整体开发设计HUMAN_PASS，固定整体设计验收基线 `60de0da49a4fbf91d801bf264144bd84e510ea60`、Tree `e5273492c3132edddb4b6257c3432095e2c51dca`，见[唯一正式验收记录](#p06-v4-human-pass)，状态同步提交不替代设计验收基线。 |
| 决议状态 | R01～R10原HUMAN_CONFIRMED / PARTIALLY_INTEGRATED历史及P04-A01方案A HUMAN_CONFIRMED保持；11项原决议已获实际合入与移除资格认可，按原条件移除临时正文，现行落点见[联合导航](01-INDEX.md#joint-contract-navigation)及[联合验收和原待验](04-DEVELOPMENT.md#decision-verification)，原固定历史及收口依据见[P05-CLOSE](#p05-close)，P05设计阶段已获Human正式验收HUMAN_PASS，见[P05正式验收记录](#p05-human-pass)。以后有真实待落实事项按需重建，不复用原编号，不关闭任何技术待验。 |
| P02-RW01 | 已被正式功能目录替代，仅固定Git历史追溯，原实质保护不废弃；不再审核旧稿。 |
| 历次 Human 确认（MIG-4及以前历史） | Human已正式认可J07-4 TR-17及J07整体5功能172验收联合收口PASS_WITH_NOTES、实际同步（71b78261ab3a31db47e484b09f82ba18d59e9121）及J07-4-N01～03，继承J07前置、J07-1～3及J07-2完整专项复核补充责任和原NOTE。正式认可J08编制前完整核查PASS_WITH_NOTES、J08-PRE-N01～08及五批路线；正式认可J08-1 AC-02～03稳定账户、真实执行依据及TR-09短期材料完整编制、自检PASS_WITH_NOTES、实际远端同步（df1ae751eadcf7626586047ba6d8bcab4659d8eb）及J08-1-N01～03；正式认可J08-2 AC-04～05完整编制、自检PASS_WITH_NOTES、实际同步（733075b557300ef2a051cbfdc9838161b50bf995）及J08-2-N01～03；正式认可J08-3编制前定点核查PASS_WITH_NOTES、J08-3-PRE-N01～06、跨owner最小组织及四文件白名单。正式认可J08-3 AC-06～07及P/T必要接缝完整编制、自检PASS_WITH_NOTES、实际同步（3054a60e5086b7b8a2a7b2356a77b26f0c7ec63d）及J08-3-N01～03；按005完整标准授权J08-4 AC-08～09本地秘密与绑定生命周期完整编制、自检和同步，仅SECURITY.md新增AC-08/09及必要导航、本文件，原AC-02/03全部正文/56验收及原AC-01/04～07、P/T原合同保护，全部原合同/验收/技术待验及targetCapacity=0保持。普通批次准确范围授权卡片/短句确认，A/B独立确认。 正式认可J08-4 AC-08～09完整编制、自检PASS_WITH_NOTES及实际远端同步（7809738ee775d722f2f467eb5abbe93d923fab38）和J08-4-N01～03；认可008只读衔接及效率优化；授权J08-5 AC-10/11及Account整体收口。**J08-5 A-01 HUMAN_CONFIRMED 方案A**：已RUNNING但存在准确持续混用原因的运行，原四条件齐备通过原ST-21/22明确确认，无需暂停；混用解除不改变原模式、方向或其他独立保护。认可最小跨owner事务及四文件白名单（RECONCILIATION.md、本文件、CAPITAL.md仅追加、临时CONTROL-RECOVERY.md新建），原正式CONTROL/P02 HUMAN_PASS及全部原验收保护；无R11。 正式认可J08-5 AC-10/11、A-01实际跨owner接缝、Account11功能362验收整体联合收口、自检PASS_WITH_NOTES、实际远端同步（8765517a3181b5fadc6baebd0bddbda960c8fcec）及J08-5-N01～03。正式认可J09编制前完整只读核查PASS_WITH_NOTES、J09-PRE-N01～08、五批路线及Portfolio唯一REAL周期权威/Trading跨owner编排。J09 A-01/02/03均HUMAN_CONFIRMED方案A（准确结论见[J09](#j09-real-lifecycle)）；按005完整标准与008效率优化正式授权J09-1 CREATE/START完整编制、自检及实际同步，六文件白名单：P/T/S三份_draft LIFECYCLE.md、新增POSITION/RISK的必要A-01/A-03定向增补、本文件；原正文及验收保护，A/B独立确认，超范围先获授权；不自动启动后批。 正式认可J09-1 PF-39/40、TR-18/19、S实际参与、A-01/A-03参数增补、完整编制及自检PASS_WITH_NOTES、实际远端同步回读（181999e0343bb0fd593bcc8d09c5adfaf687fab5）及J09-1-N01～03。正式认可J09-2定点前置PASS_WITH_NOTES、J09-2-PRE-N01～06、PF-41/TR-20/21候选功能、P/T/S最小实际接缝和四文件白名单；按005完整标准、008效率优化正式授权J09-2完整编制、自检及同步，仅P/T/S三份LIFECYCLE.md及本文件，严格A-02单向结束、R01/R10/E02/E04/E05、原74验收/CREATE/START及全部原保护；不提前冻结摘要、公共交接、释放活动资格。新增A/B独立确认，超白名单先获授权。 正式认可J09-2 PF-41、TR-20/21、S实际结束封闭、A-02单向结束、原未清责任及确定未用释放、一次有限核对/最终影响预览、完整编制、自检PASS_WITH_NOTES及实际远端同步回读（ad84f47ac1b4db69376925e97909b593d4cf94e5），接受J09-2-N01～03。正式认可J09-3定点前置PASS_WITH_NOTES、J09-3-PRE-N01～06、PF-42/43及TR-22/23候选功能、P/T/S/A最小接缝及五文件白名单；按005完整标准、008效率优化授权J09-3完整编制、自检及实际同步，仅P/T/S三份LIFECYCLE.md、新建Trading LEGACY.md仅TR-23初始交接、本文件。严格R01/R10/E02/E04/E05及J09 A-01～03，实际本人最终确认/真实截止/不可变交还前摘要/公共归属来源/同一原占用/原根已应用分量/必要遗留/活动资格及原子事务未知；原148验收及原正文保护。A/B独立确认，超白名单先获授权，J09-4/5不自动启动。 正式认可J09-3 PF-42/43及TR-22/23四功能92验收、S必要终止接缝、静态自检PASS_WITH_NOTES/83项合成重跑及实际同步与009只读复核（8573548b9b8d0397833e2c379882ad57be3106ee），接受J09-3-N01～03。正式认可J09-4定点前置PASS_WITH_NOTES、J09-4-PRE-N01～06、TR-24/25及PF-44候选功能、最小P/T/A接缝及三文件白名单；J09-4 A-01 HUMAN_CONFIRMED方案A（见[实际决议](#j09-4-a01)），本人按需核对与固定保留调整确认分离，全部必要责任可靠核清后独立本人确认完成。按005完整标准及008效率优化正式授权J09-4完整编制、自检及实际同步，仅Trading LEGACY.md、Portfolio LIFECYCLE.md及本文件；原TR-23/PF-39～43及J09原240验收/全部原合同保护，新增A/B独立确认，超白名单先获授权，禁止自动启动后批。 正式认可J09-4 TR-24/25及PF-44三功能80验收、A-01 HUMAN_CONFIRMED方案A实际落实、自检PASS_WITH_NOTES、80项有效合成夹具及实际同步回读（46259424145700bb5bbab902073f0c6bcc083ea9），接受J09-4-N01～03。正式认可J09-5定点前置PASS_WITH_NOTES、J09-5-PRE-N01～08、TR-26/27及PF-45候选功能、最小P/T/S/A接缝及五文件白名单，按005完整标准及008效率优化正式授权J09-5完整编制、静态自检、J09整体联合收口及正常快进同步；仅P/T/S三份LIFECYCLE.md、Account RECONCILIATION.md及本文件，保持一次本人确认的有界安全集合和原真实原子合同，不自动/持久分批清理，原320验收及全部原正文/合同/待验保护，A/B独立确认，超范围先获授权，不自动启动J10等。 正式认可J09-5三功能80验收、S/A必要安全清理参与、99项有效合成夹具及J09整体17功能400验收联合静态收口PASS_WITH_NOTES、实际GitHub同步回读（c6b31b4672bbab314c25a8630b3eb9ef4a07b539）、J09-5-N01～03及J09-N01～02，J09整体正式收口、全部工程待验开放。009正式认可J10编制前定点核查PASS_WITH_NOTES、J10-PRE-N01～08，保六批候选路线；当时未授权J10-1且不修改GitHub。010只读衔接确认基线一致；现Human按005完整工作标准与008效率优化明确授权J10-1 PF-46～49完整编制、必要定点核查、静态自检及实际正常快进同步，仅新建Portfolio QUERY.md及本文件。保护全部原83功能1662验收/原合同/技术待验，准确原scope、既有经济与原结果、前端组合和无隐式写；A/B独立确认，超白名单先授权，不自动启动后批。 010 Human正式认可J10-1 PF-46～49四功能67验收、8候选GET、完整编制、静态自检PASS_WITH_NOTES、48项合成参考断言、实际GitHub同步回读（466b214af47ce98adf8c1dc36c37fd7e020401ee）及J10-1-N01～03，全部原合同/验收/工程待验保持；另授权J10-2定点只读核查。Human正式认可J10-2前置PASS_WITH_NOTES、J10-2-PRE-N01～08、TR-28～32候选功能、最小T→P遗留原保护批量只读接缝及三文件白名单，按005完整工作标准/008效率优化正式授权DOCS_ONLY完整编制、自检及实际同步，仅新建Trading QUERY.md、Portfolio LIFECYCLE.md只追加PF-44必要只读接缝及导航、本文件。保原27功能645验收、P03原87功能1729验收、PF-44及J10-1完整正文和全部原责任。A/B独立确认，超白名单先获授权，不自动启动后批。 010 Human正式认可J10-2 TR-28～32五功能91验收、9候选GET、PF-44原组内1必要批量只读方法、完整编制、静态自检PASS_WITH_NOTES、82项合成参考断言、实际GitHub同步及完整远端回读PASS（1bdcef1ca8b2551384cae4b22b0d1ce97adee6e0）、J10-2-N01～03及独立演示分支变化的保护处理；全部原合同/验收/工程待验保持。另授权J10-3定点只读核查并正式认可其PASS_WITH_NOTES、J10-3-PRE-N01～08、AC-12～16及TR-33/34七功能候选、最小A/T/P安全接口与事务及四文件白名单，按005完整工作标准/008效率优化授权DOCS_ONLY完整编制、自检及正常快进同步。仅A SECURITY.md追加新功能/非秘密只读及导航、T ACCOUNT-BINDING.md新建、P CAPITAL.md按需追加原两方法安全绑定用途/完整成员及锁核、本文件；原Account11功能362验收、SECURITY原132验收、P03原92功能1820验收及全部原责任保护，A/B独立确认、超白名单先授权，不操作演示分支或自动启动后批。 010 Human正式认可J10-3 AC-12～16/TR-33/34七功能131验收、11候选HTTP、原AccountBindingApi增1非秘密只读方法及原P两方法安全用途、完整编制、自检PASS_WITH_NOTES、132项合成参考断言、实际GitHub同步及完整回读PASS（10c9aae271b47c0836ee93ed5c60e10e93edc571）、J10-3-N01～03及本批C类组织，原全部合同/验收/工程待验保持。另授权J10-4定点只读核查，正式认可前置PASS_WITH_NOTES、J10-4-PRE-N01～08、AC-17～19/TR-35/PF-50五功能候选、最小A/T/P接口及事务接缝与五文件白名单；按005完整工作标准/008效率优化授权DOCS_ONLY完整编制、自检及实际同步。仅A SOURCE.md追加AC-17/18及导航、A RECONCILIATION.md追加AC-19及原查询必要接缝、T EXECUTION.md追加TR-35、P ECONOMICS.md追加PF-50、本文件；原Account16功能449验收、P03原99功能1951验收、J10-1～3及全部原正文与责任保护；原单账户work/R/C/G/共享预算、E03真实候选/同根差额/原owner事务、E05独立确认及冻结保护，普通GET/HEAD/SSE/预览无隐式取证/归并/经济/核清/恢复/交易/清理；A/B独立确认，超白名单先授权，不操作演示分支，不自动启动后批。 010 Human正式认可现有J10-4提交44493454ce979161f615a05aed1bda91755eb9e1、AC-17～19/TR-35/PF-50五功能112验收、12候选HTTP、完整编制、本轮独立只读联合复核PASS_WITH_NOTES、162项独立合成参考断言、完整Tree及五文件正文回读PASS，接受J10-4-N01～03及现有成果保护处理，正式收口；全部原合同/验收/工程待验保持。另授权J10-5定点只读核查，认可PASS_WITH_NOTES、J10-5-PRE-N01～08及AC-20/TR-36两功能候选、最小A/T/P/S接口与事务接缝及六文件白名单。独立确认J10-5-B01方案A（HUMAN_CONFIRMED）：保守证据闭包，复用原受控维护恢复及可核安全证据，不新增独立防回退账本，不承诺任意静默回退自动识别；必要连续性、原不可复用身份、完整责任或真实出口不证继续客观禁写。另按005完整工作标准/008效率优化正式授权DOCS_ONLY完整编制、自检及正常快进同步。仅A RECONCILIATION.md追加AC-20及原证据接缝、T EXECUTION.md追加TR-36及原唯一真实出口接缝、P CAPITAL.md追加原公共截面灾后用途、P LIFECYCLE.md追加必要早序资格锁核用途、S LIFECYCLE.md追加原控制/旧执行路径必要证据接缝、本文件。保原104功能2063验收、75候选HTTP、12组70公开Java方法、J10-1～4及P01/P02完整原成果、全部R01～R10及继承责任；最多新增原S组1必要只读方法、候选4HTTP，不新增接口组/表/服务/SSE/独立安全账本/第八模块或真实出口；真实灾后原因、旧路径封闭、原不可复用/已应用及真实必要责任、A/T/P/S同库RR及新RC原全序、可靠外层提交及真实发布，禁写期间所有发撤0，解除不自动恢复/交易、重领Claim或重建Permit。A/B新实质取舍独立确认、超白名单先授权，远端异常先保护，不操作演示专项、不自动启动后批。；011 Human正式认可J10-5 AC-20/TR-36完整编制、自检PASS_WITH_NOTES、165项合成参考断言、实际GitHub同步及远端回读（df7216d82399c6b1f58748f6d0eae7fc7f888640）和J10-5-N01～03。正式认可J10-6定点只读前置PASS_WITH_NOTES、J10-6-PRE-N01～08、PF-51/TR-37/AC-21三候选功能、五SSE、ST-18最小兼容控制摘要接缝、三模块README组织及八文件白名单；按005完整标准/008效率优化授权DOCS_ONLY完整编制、必要定点核查、主动轻量化、静态自检、J10整体及P03临时稿联合静态收口、实际正常快进同步。保护原106功能2127验收/79HTTP/12组71Java方法、P01/P02、原R01～R10及全部继承责任；无新聚合服务、第二权威、消息平台、持久事件账本；A/B实质取舍或超白名单独立确认；完成停点，不启动Codex/正式迁移/P04/P05/代码/真实账户操作。 011 Human正式认可J10-6实际远端完整编制、联合静态自检PASS_WITH_NOTES、正常快进及独立只读回读（7f4335c098d8514e37683fc4334b3386bc82392a）、现有成果保护及61项独立补充参考断言；接受J10-6-N01～03、J10-N01～02、P03-N01～02，J10整体及P03临时稿联合编制正式收口。73项参考断言为实际远端原记录，不冒称重新执行。P03尚非正式设计HUMAN_PASS；前次认可先保会话，本次按授权补记。 Human正式认可P03正式迁移前定点只读核查PASS_WITH_NOTES、MIG-PRE-N01～08及五批候选迁移路线。按005完整工作标准及008效率优化授权P03-MIG-1共同数据语义及Account逐表详细设计、必要定点核查、主动轻量化、完整编制、静态自检及实际GitHub同步。仅新建docs/V4.0/_draft/DATABASE-P03.md并更新06-WORKFLOW.md两文件；候选稿不得成为第二权威。完整保护原109功能2194验收、84HTTP/SSE、12组71方法、P01/P02及全部原合同、决议、NOTE和技术待验，补记J10/P03临时稿Human认可。A/B实质取舍及超白名单事项独立确认，不预设表数量，不修改正式DATABASE或模块正文，不启动后批、正式迁移、Codex、P04/P05、代码或真实账户操作。完成后停止并提交Human认可。 012 Human正式认可P03-MIG-1共同数据语义及Account逐表详细候选设计、完整编制、自检PASS_WITH_NOTES、94项合成参考断言、实际GitHub同步回读（8fd80487ae444c0dc6e3f1fcf8fcf88083c99398）及MIG-1-N01～03；本次获准补记，不重复执行MIG-1原94项。 Human正式认可P03-MIG-2编制前定点只读核查PASS_WITH_NOTES、MIG-2-PRE-N01～08、八组数据责任、C类轻量化方向、实际跨owner接缝及两文件白名单。按005完整工作标准及008效率优化，正式授权MIG-2 Portfolio逐表详细设计、必要定点核查、主动轻量化、完整编制、静态自检及实际GitHub同步。仅在docs/V4.0/_draft/DATABASE-P03.md追加Portfolio完整数据候选设计及必要导航和共用引用对齐，更新docs/V4.0/06-WORKFLOW.md并补记MIG-1 Human认可。完整保护MIG-1原共同语义及Account全部成果、Portfolio原51功能770验收、P03原109功能2194验收84HTTP/SSE及12组71方法、P01/P02及所有原合同、决议、NOTE和技术待验。落实原经济根、精确应用分量、资金来源、两层占用、logicalBuy/share、NAV及风险、唯一活动资格、冻结摘要、公共交接和安全清理；不预设表数量，不建立第二经济或数据权威。A/B实质取舍及超白名单独立确认，不修改正式DATABASE或模块正文，不启动MIG-3～5、正式迁移、Codex、P04/P05、代码或真实账户操作。完成正常快进及实际远端回读后停止并提交Human认可。 012 Human正式认可P03-MIG-2 Portfolio逐表详细候选设计、完整编制、自检PASS_WITH_NOTES、126项合成参考断言、实际GitHub正常快进及完整远端回读（c8c7a2d6e5e376506bc48d8a64074c56319752a9）、MIG-2-N01～03及C类组织；本次获准补记，未重复执行原126项。 Human正式认可P03-MIG-3编制前定点只读核查PASS_WITH_NOTES、MIG-3-PRE-N01～08、九组数据责任、C类轻量化方向、实际A/T/P/S及Market数据接缝、全局核心ER方向、独立演示分支保护及两文件白名单。按005完整工作标准及008效率优化，正式授权MIG-3 Trading逐表详细设计、必要定点核查、主动轻量化、完整编制、A/T/P/S联合数据收口、全局核心ER、静态自检及实际GitHub同步。仅在docs/V4.0/_draft/DATABASE-P03.md追加Trading完整详细候选及联合数据收口，允许必要导航、共用引用及有证等价接缝澄清，完整保护MIG-1/2原成果；更新docs/V4.0/06-WORKFLOW.md并补记MIG-2 Human认可。完整保护Trading原37功能865验收、P03原109功能2194验收84HTTP/SSE及12组71方法、P01/P02及全部原合同、决议、NOTE和技术待验。落实原唯一请求/Claim/Permit/H、真实订单及Fill根、逐费项、原待交及回执、取消及接管、共同模拟、REAL编排、E05原遗留及安全保留、灾后保护及跨owner完整原子集合。不预设表数量，不新增第二权威或防回退平台，严格保护P04边界。A/B实质取舍及超白名单事项独立确认，不修改正式DATABASE或模块正文，不启动MIG-4/5、正式迁移、Codex、P04/P05、代码或真实账户操作。完成正常快进及完整实际远端回读后停止并提交Human认可。 012 Human正式认可P03-MIG-3 Trading完整逐表详细候选设计、A/T/P/S联合数据收口、全局核心ER、16.3无Fill原责任效果四字段及条件唯一性的C类等价澄清、静态自检PASS_WITH_NOTES、154项合成参考断言、实际GitHub正常快进及完整远端回读（9b9a12c786d13d102c4c97a9cd24e50110c7769c）、MIG-3-N01～03和本批轻量化组织。正式认可P03三个模块详细数据候选及联合数据设计收口。 Human正式认可P03-MIG-4编制前定点只读核查PASS_WITH_NOTES、MIG-4-PRE-N01～08、六组工作责任、实际J04/J05/J08～J10专项替换映射、C类轻量化、实际正式目标文件分析及两文件白名单。按005完整工作标准及008效率优化，正式授权MIG-4完整定向合入候选编制、必要定点核查、主动轻量化、完整替换及增补正文、原验收ID及实际语义前后映射、共同数据/接口/事务/导航对齐、静态自检及实际GitHub同步。仅新建docs/V4.0/_draft/P02-INTEGRATION-P03.md并更新docs/V4.0/06-WORKFLOW.md两文件，补记MIG-3 Human认可。候选必须有实际目标位置、固定原Blob、完整可合入正文及检查，不止待办清单，不成为第二权威。完整保护MIG-1～3、原P02 81功能539验收37HTTP/SSE及8组37方法、69场景52NOTE、P03 109功能2194验收84HTTP/SSE及12组71方法、P01/P02及全部原合同、决议、NOTE和技术待验。准确落实J04方案B及ST-41原十二项、PF-33～37与PF-32保护、J08-5混用、J09生命周期十方法、J10-5/6灾后及控制摘要/PAGE/POINT、共同OperationView及SSE、字段和原事务。A/B实质取舍及超白名单独立确认，不改正式正文、原三个Strategy专项及DATABASE-P03，不启动MIG-5、正式迁移、Codex、P04/P05、代码或真实账户操作。完成正常快进及完整实际远端回读后停止并提交Human认可。 |
| 本次授权及完成范围 | DOCS_ONLY；Human正式认可020/021全部P06-FIX、独立定点复核及COVERAGE实际收口、P06/V4-PASS-PRE，正式确认整体设计HUMAN_PASS并仅授权11文件最小状态同步；完整记录、B01、历史限制、实际证据及保护见[唯一正式验收记录](#p06-v4-human-pass)。 |
| 当前停点 | **P01～P06 HUMAN_PASS，P04/P05/P06 CLOSED，V4整体开发设计HUMAN_PASS；P06原首审REWORK_REQUIRED + INCOMPLETE历史不改，F01/F02/F03设计层闭合，18行现行必要设计覆盖COMPLETE，历史九行未复算、参数九行INPUT_UNDERSPECIFIED保持，最终组合独立审核PASS_WITH_NOTES。全部工程NOT_EXECUTED；本次仅验收状态登记，实际同步及回读以Git证据为准。** |
| 下一步 | **实际11文件正常快进及完整远端回读后停止，提交Human认可最终状态同步成果。未来功能增量、实施方案、代码、工程、实验、账户、交易及main集成分别另获明确授权；不自动启动，不关闭D。** |

<a id="p06-review-fix"></a>

### P06 独立首审、实际回收与定点修订（DOCS_ONLY）

- 019 Human正式认可P05-PASS实际正常快进及九文件完整远端回读；固定状态登记提交[0cf6c424](https://github.com/ddqqbb/qsp/commit/0cf6c42481de45d4bd0280e78f50e63b30dcf08b)、Tree e8c044f949e030df0cb0df90089d45ec6bfdfc97。P05设计验收仍为原e9e3360a88349803f74818b1285d35092c63e521，不替代。020实际只读衔接PASS_WITH_NOTES及020-N01/02获Human认可：README现行停点/后续与本文件P02历史路线状态陈旧，随本批最小同步纠正。P06-PRE范围、固定审核输入/任务及NOTE获Human认可，另获独立审核明确授权；原51份现行全文、14份固定V3、3份核心历史对象、34份候选材料的实际输入102条保持，不将候选追溯当第二权威。
- Codex独立首审固定父HEAD 0cf6c42481de45d4bd0280e78f50e63b30dcf08b、Tree e8c044f949e030df0cb0df90089d45ec6bfdfc97，报告**REWORK_REQUIRED + INCOMPLETE**，Human认可报告及证据包；ZIP SHA256 `6dafb84ce16fe633c6470ad3066d39e4bfe8f84d2c3446b2e145000fdf5d54da`（Human实际附件，非仓库文件）。实际ChatGPT回收及定点交叉复核PASS_WITH_NOTES、441条SHA256保护、118份基础对象Blob重算、102固定输入一致均获认可。原2459参考case是有限参考结果，不是独立不相交要求或工程通过；未取得P01～P05外部独立审核历史附件，不声称重读。
- Human认可实际发现：F01 P1/C（PF-14需要的原时刻完整S历史/T实际卖出接纳与可靠新share后S初绑接缝未闭合）；F03 P2/C（TR-06-T16将不同释放分支统一800）；F02 P3/C（Shadow BT-22相对链接正确但括注旧候选Blob）。RETURN-N01～04保持：原样本未随固定Git保存、9行原参数未指定、独立外部历史报告未取得、定点复核/覆盖及所有工程责任保持。原首审不降级为普通NOTE。
- **本批授权：** Human按005/008明确授权P06-FIX，固定上述父HEAD/Tree；最大28现有路径（根AGENTS/README、V4六共同文档、S六/P五/T五、BT EXECUTION、SH EXECUTION/RESULT、A README仅状态）。不强制改满；仅真正必要C类等价修订，新增A/B实质取舍、重要事务/安全语义改变、超白名单另确认；不重建PENDING、不新建第二权威。
- **定点实际设计：** [S管理历史](modules/strategy/CONTROL.md#share-management-evidence)提供真实覆盖及原时刻适用、T实际接纳历史/完整成员、[P创建回执](modules/portfolio/ECONOMICS.md#share-allocation-work)及最终锁核；[TR-04持久接续](modules/trading/FACTS.md#share-handoff)保持原T-ECON先可靠创建实际份额，再合法[S自动初绑](modules/strategy/APPLICATION.md#initial-share-binding)及原必要阶段；经济ACK与初绑完成独立，真实新RC/原键/未知/旧路径封闭，REAL/BT/SH实际原全序与gate、检查点、结束及删除保持，不反向调用或由GET补建。原三组增3窄Java方法（24组143，原140全保）；[唯一DATABASE](03-DATABASE.md#p06-share-handoff-data)三表四逻辑字段，89表保持。F03原ID分别零成交零费核清1000、成200余责费核清800、未证及迟到/异常；F02仅去掉陈旧Blob括注。原235功能、3063唯一验收及27映射、158HTTP/SSE、89表、69场景、V/X、52NOTE、77非编号待验、全部原精确夹具/决议/P0/D及固定验收基线保持。[补充定点验收](04-DEVELOPMENT.md#p06-fix-verification)不新增功能级ID。
- **原INCOMPLETE单列：** 原始样本缺失9行P01～P08、IRR-001，不能复算全部原body/CSV/WS及桶/哈希断言；另9行INPUT_UNDERSPECIFIED为V-08、RD-08、IRR-002/003/005、V-09、JOINT-SUPPLEMENT-02、RD-12、L16-04，保原可算值及符号/状态关系、不虚构唯一数值。本批不联网获取替代样本、不重跑原2459case、不关闭18行或D，不自动启动实验/Codex/工程/真实账户。
- **P06-FIX-N01～03：** N01 原实际历史覆盖、PG唯一性/索引、锁序、原提交及跨提交崩溃恢复/真实终结均待工程，现行仅设计。N02 三项修订、受影响原合同、静态及实际同步证据待Human认可后另授权独立定点复核；不得据本批自检改写首审。N03 原INCOMPLETE及全部技术待验单独开放，固定V3及P01～P05原历史保持，V4尚未整体验收。实际Git对象、检查及完整回读见本批交付；同步后停止，不提前登记P06/V4 HUMAN_PASS。

<a id="p06-v4-human-pass"></a>

### P06 正式收口及 V4 整体开发设计 HUMAN_PASS（P06 CLOSED）

**唯一整体正式设计验收记录（2026-12-10 Human明确确认）。** Human正式认可P06/V4-PASS-PRE只读核查PASS_WITH_NOTES、PASS-PRE-N01～03、实际固定远端、51份正式文件现行状态核查、11文件最小状态同步白名单及全部保护方案，确认P06设计审核阶段HUMAN_PASS、P06 CLOSED、QSP V4整体开发设计HUMAN_PASS。固定设计验收提交 [60de0da49a4fbf91d801bf264144bd84e510ea60](https://github.com/ddqqbb/qsp/commit/60de0da49a4fbf91d801bf264144bd84e510ea60)，Tree `e5273492c3132edddb4b6257c3432095e2c51dca`，唯一父 `0cf6c42481de45d4bd0280e78f50e63b30dcf08b`，父Tree `e8c044f949e030df0cb0df90089d45ec6bfdfc97`。本次仅验收状态同步，后续登记提交不替代该固定设计验收基线。原V3固定批准d6932fe28e0678db858b5ad14aea20b545ca5d7e、P01原共同基础及R01～R10定向更新各自历史、P02 0aef202a692f9a393ef09852b6b11569278c1f09、P03 1a2cf311451255a9389472aedd1f15f31aded33e、P04 10487350128f7b4484bddd114131439d6a21393b、P05 e9e3360a88349803f74818b1285d35092c63e521全部保持，P05-PASS状态同步不替代P05基线。Human原暂缓整体正式验收及不写入的停点已由本次最新明确正式验收及限定写入授权取代。以后实际新增或改变功能须另行授权、按A/B/C/D及受影响合同增量编制和必要定向审核，不自动重启全量P01～P06，也不将本基线批准扩大到未来变化。

**P06真实历史及020/021已认可成果补记。** 上节为原首审与FIX当时记录，按历史保留，不用当前结论改写原REWORK_REQUIRED + INCOMPLETE。首审102固定输入、51份现行正式全文、14份V3、3份核心历史、34份候选、原2459有限参考case及原证据包SHA256 `6dafb84ce16fe633c6470ad3066d39e4bfe8f84d2c3446b2e145000fdf5d54da` 保持；原RETURN-N01～04、F01 P1/C、F03 P2/C、F02 P3/C原分类和证据保持。020 Human已正式认可P06-FIX完整定点修订、自检PASS_WITH_NOTES、P06-FIX-N01～03及268项有限参考断言、217文件、28修改/零新增零删除零mode变化、189非目标Blob/mode、实际正常快进和28份完整远端回读/Blob重算PASS；固定上列60de0da及Tree。F01 S/T/P实际历史、原时刻管理及P真实新share创建后S合法初绑两个闭包，原24组140方法及增补3方法、三表四字段及strategy_key_event原字段必要历史/约束增补；F03 TR-06-T16原ID零成交零费可靠核清释放1000、实际消费200余责费用核清释放800；F02仅去陈旧Blob括注、保BT-22。原实际接缝与补充验收见[修订记录](#p06-review-fix)、[联合验收](04-DEVELOPMENT.md#p06-fix-verification)。020 Human认可FIX独立定点复核准备PASS_WITH_NOTES及完整任务/固定输入，并明确授权Codex在原会话独立只读复核。外部任务文件QSP-V4-P06-FIX-Codex-ReadOnly-Recheck-Task.md SHA256 `271f01fa703290894ec12aee127150a7f02156a20a029425cad907b282f3c481`，QSP-V4-P06-FIX-Recheck-Inputs.json SHA256 `bdc0c7bc4f205c921c282266d3e4a4eaa985f8ae8769eea14c02086b97d636ce`（本批从FIX包内固定成员核得）。021只读衔接PASS_WITH_NOTES、远端/父对象一致，021-N01为已知后续认可未登记时间差；本次获准补记，实际登记与远端回读完成后解决该时间差。

**FIX独立复核与回收。** Human正式认可P06-FIX-ReadOnly-Recheck-Report.md、QSP-V4-P06-FIX-ReadOnly-Evidence.zip及校验文件；ZIP SHA256 `5043f66ff584e3ea49fa0ccbf033b30aad68a01ff0169d6c0f99e3f2fee0ce1d`。独立PASS_WITH_NOTES、限定定点覆盖COMPLETE；F01-A原时刻管理证据、F01-B可靠经济后自动初绑、F03、F02均RESOLVED（DOCS_ONLY设计层），无新增设计缺陷。实际独立51份正式审核文件（17全文实读、34必要分段）、51差异hunk、103受影响合同判断、13步接续、18接口/数据/事务、12用途生命周期、23联合/横切判断，213有限独立断言（H19/L39/C35/U24/P10/G66/R16/F4）均符合预期；非工程证据。Human认可ChatGPT P06-FIX-RETURN PASS_WITH_NOTES：1032包内文件、1031散列、内嵌原首审442文件及441散列、434 Blob、2 Tree、2 Commit重算、28完整差异重放及51 hunk、原验收/接口/数据/责任保护；复核新share无旧S行正常可达、原首次键、原经济ACK独立、原未知和旧worker封闭、后继补证以及三用途结束/删除保护。原268/2459未重跑。FIX-N01～04保持：真实Java/PG、全写者、空键、新RC、完整成员、未知/旧worker及公平扫描工程待验；原18行残余及当时整体INCOMPLETE；15 Mermaid未实际渲染及94普通外部URL未联网探测；213有限模型不能替代原工程。P06-FIX-RETURN-N01～03保持：固定证据复用及必要实际合同交叉核而非第三次全量审核；内嵌首审材料复核不冒称原首审ZIP原字节重算、部分早期附件不可取；原覆盖、P0/D及整体Human验收当时开放。原F01/F02/F03设计发现经Human明确认可闭合；不关闭工程责任。

**COVERAGE-PRE及B01完整确认。** Human认可P06-COVERAGE-PRE PASS_WITH_NOTES、COVERAGE-PRE-N01～04、18行原文与证据、2022主case关联/798去重（另V-09相关owner不同输入4例独立列计，含该组为2026/802）、原样本可取得性和现行必要合同核查。原9历史样本行P01～P08、IRR-001：原2026-11-09报告明确临时材料不作长期恢复点；本次固定Git和证据/可访问临时目录未取得原样本，不能断言所有外部主机或备份均无。原9参数未指定行V-08、V-09、JOINT-SUPPLEMENT-02、RD-08、RD-12、IRR-002、IRR-003、IRR-005、L16-04：原INPUT_UNDERSPECIFIED保持，原RD-08明确不捏造金额；原确定值、完整精确符号/参数关系、状态和不变量必须审核。COVERAGE-PRE-N01～04分别保样本可取得性边界、798原case实际证据核验非重跑、原参数事实及真实逐分量/工程、当时B01须Human确认及独立判断。**P06-COVERAGE-B01方案B HUMAN_CONFIRMED**：区分现行正式设计审核与原历史公开样本独立复算；仅当现行全部必要设计责任、原验收承接、原确定数值及有限精确关系实际独立核查充分、无必要设计覆盖缺口时，允许历史九行原样本复算未完成作为明确接受、持续可追溯、不单独阻断设计验收的历史证据限制。原历史事实及首审REWORK_REQUIRED + INCOMPLETE不得追溯改写为PASS；原样本若实际重新取得按原身份和证据核查，不以新下载代原样本，不虚构原参数或唯一黄金值。参数九行按原确定值、精确关系、状态和不变量审核，不豁免实际遗漏或工程责任。IRR-001实际来源/归一/覆盖/删行/重复乱序/真实适配及全部原P0/D、安全合同、启用门槛保持，不将历史复算缺口改名为已关闭D。

**COVERAGE独立收口及回收。** Human认可完整任务准备PASS_WITH_NOTES、COVERAGE-TASK-N01～03、33固定文件对象、37指定证据成员、18原记录及2022主关联/798去重，并另明确授权Codex限定18行独立只读审核。任务QSP-V4-P06-COVERAGE-Codex-ReadOnly-Closeout-Task.md SHA256 `39267c9d9dc2b1b6e1b40590600bce2243c26582576d15205d16bd1d253d2f53`；固定输入QSP-V4-P06-COVERAGE-Inputs.json SHA256 `7f245347f87391e7e57a798b20ce8ad094ae9804cf6dc8dfcc8c67e14d81114d`。TASK-N01固定证据身份核验非逐文件再下载；N02复用但必须独立判断不以准备代收口；N03历史限制/原参数/NOTE/P0/D保留，B01非无条件豁免。Human认可P06-COVERAGE-ReadOnly-Closeout-Report.md、QSP-V4-P06-COVERAGE-ReadOnly-Evidence.zip及校验文件，ZIP SHA256 `804a7bf8164f8f8fd3ebc9d3fe7dd5e955c65dfd83634610685ac82393b5b5c7`，独立限定18行设计覆盖COMPLETE、独立建议PASS_WITH_NOTES，无新增设计缺陷/必要设计覆盖缺口。实际33固定对象/37指定成员，18原文承接，153细分断言；旧根Counter及去重模型有限性明确，补完整V*逐资产、双成本、逐笔分类、实际目标差额、非加法NAV真实先后、实际提交/ACK切点、价格/固定S/控制及IOC/GTC正反合同推导；三个最小前缀整数证书，非实际工程。Human正式认可ChatGPT P06-COVERAGE-RETURN PASS_WITH_NOTES、176包内文件/175散列、84复用成员实际身份、18原字段与原文保护、153断言、2022/798主关联及另4例、42/159/98/57组实际原结果身份及三整数证书，未重跑原套件。COV-N01～04保历史九行未复算、原参数九行INPUT_UNDERSPECIFIED、有限参考/合同推导非真实事务来源H及恢复、复用已认可全系统审核非第三次全量。P06-COVERAGE-RETURN-N01～03保主关联与4额外算例分开、证据身份与必要合同交叉核/三个证书非重复模型、原首审ZIP整体散列由Codex实际记录及原认可支持而ChatGPT直接核FIX包/嵌入原首审，早期外部审核附件不可取或过期不冒称已读。以上任务与证据包为Human/Codex实际外部附件，非Git仓库文件；需原附件时按固定身份取证，已过期确需读取时再补传。**Human已认可B01条件实际满足、18行现行必要设计覆盖COMPLETE（历史九行复算未完成及参数九行INPUT_UNDERSPECIFIED分列保持），P06最终组合独立技术审核PASS_WITH_NOTES及技术审核收口。** 不追溯改写首审，不把设计通过写成历史全样本复算或工程通过。

**整体验收范围和原开放责任。** Human认可P01～P06完整正式设计、原决议及继承、历次审核/修订/闭合、联合验收、覆盖收口及全部保留NOTE。API First、Feature First、单程序七模块、PostgreSQL、唯一DATABASE、实际owner唯一权威、INDEX仅导航和轻量化不变。保235功能、3063唯一验收及27映射、158HTTP/SSE、24组143Java方法、89详细表（非最终物理表数）、69场景、52原NOTE、77非编号待验及全部待验正文，V01～20、X01～31、R01～R10、P04-A01、108原决议分段、38段V3继承、15组联合、八组横切、145原候选及147处基础合入证据。P04/P05 CLOSED、原PENDING按条件移除并保[固定历史](https://github.com/ddqqbb/qsp/blob/9c5333f0dbb8901e0abbb11a54b644eb3ac1c892/docs/V4.0/05-PENDING.md)，不自动重建或新建永久台账。B-01～04原P0、B-05、N1/N2/N3、SEC/H-A、E05-N04、IRR-001、ACCOUNT_UNVERIFIED、CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED及原全部D/真实启用门槛保持。全部工程NOT_EXECUTED；[DEVELOPMENT REAL门槛](04-DEVELOPMENT.md#real-gate)四层前置完整保持，设计验收不授予代码、真实账户/交易或main集成。

**本批授权、白名单及停点。** Human认可PASS-PRE-N01～03：51份现行状态定点核而非全量技术审核（批量工具上限已分批补齐）；拟同步实际差异/正常快进/完整回读待真实完成；原历史与全部工程责任保持，旧附件确需读取时再补。本批P06/V4-PASS DOCS_ONLY，仅AGENTS.md、README.md、docs/V4.0/00-README.md、01-INDEX.md、02-SYSTEM.md、04-DEVELOPMENT.md、06-WORKFLOW.md及modules/account/README.md、portfolio/README.md、strategy/README.md、trading/README.md（均在docs/V4.0下）11现有文件；按前置核查现行位置，仅四模块README原L54/88/110/69各一处状态子句；SYSTEM仅页首；DEVELOPMENT仅现行验收状态/入口；WORKFLOW现行停点、必要时间语境澄清、本唯一正式验收记录。217文件总数保持、206非目标Blob/mode、39未修改模块、唯一DATABASE原Blob 386c84005eaa7e0b4e1e118eabe5e55ac70e2e04、四README其余字节及全部业务/数据/接口/验收/事务保持；零新增/删除/mode变化。固定父为上述已验收设计基线，正常快进且预期父保护、候选自检和完整远端回读/Blob重算以本次实际Git对象及交付证据为准，不预填本登记提交自身SHA或未发生结果。只操作docs/replan，不改main、旧版本、实验室、UI演示及其它分支；完成实际同步回读后停止，提交Human认可最终状态同步成果。未来功能增量、实施方案、代码、工程、实验、账户、交易、main集成均另获授权，不自动启动。

<a id="p05-human-pass"></a>

### P05 正式设计验收 HUMAN_PASS（P05 CLOSED）

**Human正式验收：** Human正式认可P05-CLOSE完整正式移除与状态同步成果、联合静态自检PASS_WITH_NOTES、P05-CLOSE-N01～03、八路径实际变更（七修改、一删除、零新增）、217份文件、210份非目标Blob/mode保护、15处现行相对引用清零、唯一DATABASE及43份模块正文保护、实际正常快进及七份完整远端回读PASS、原PENDING完整固定历史Blob重算PASS。2026-12-09 Human正式确认P05设计阶段HUMAN_PASS，P05 CLOSED；认可P05-PRE、P05-1、P05-2、P05-3-PRE、P05-3、P05-CLOSE-PRE及P05-CLOSE全部正式设计成果、历次实际核查、联合验收设计、原决议正式承接、PENDING正式移除、原全部NOTE及实际同步/回读证据。固定P05正式设计验收基线 [e9e3360a88349803f74818b1285d35092c63e521](https://github.com/ddqqbb/qsp/commit/e9e3360a88349803f74818b1285d35092c63e521)、Tree `41ae369394bdb7421da7f93acca78fdd7d49e97a`。P05-PASS仅状态登记，不替代该固定设计验收基线；P01～P04各固定批准历史不变，V3固定批准仍为d6932fe28e0678db858b5ad14aea20b545ca5d7e。

**验收范围及边界：** P05全系统正式联合设计、R01～R10及P04-A01共11项原决议实际承接及获准移除、共同设计及真实owner、唯一DATABASE、联合验收、原技术待验与原历史保护均按获准成果认可。保原108决议分段/38段V3继承/15组联合责任、145条修订候选与147处基础合入、P05-3原44文件完整回读、P05-CLOSE七文件回读及[原PENDING固定历史](https://github.com/ddqqbb/qsp/blob/9c5333f0dbb8901e0abbb11a54b644eb3ac1c892/docs/V4.0/05-PENDING.md)。历史原候选、原各批审核及PASS_WITH_NOTES/NOTE完整保持；P05不是P06独立最终技术审核，不是V4整体验收或工程通过，不将原静态核查升级为独立或实际工程验证。原235功能、3063验收（另27原映射行）、158 HTTP/SSE、24组140 Java方法、89详细表、69场景、52 NOTE、77条非编号待验及全部原待验正文、原决议/安全合同/审核历史保持。

**P05-PASS授权及最小状态同步：** 按005/008，Human明确授权原根README/AGENTS、00-README、01-INDEX、02-SYSTEM、04-DEVELOPMENT、06-WORKFLOW七份现行状态及必要引用/唯一验收记录；补充核查实际读取43份模块及唯一DATABASE的P05相关状态，发现Account README原L54/L142及Portfolio README原L88的三个现行状态子句不一致（C01～C03），Human明确补充授权仅这两份README的上述子句及必要正式验收引用。合计九文件修改、零新增零删除；不改业务、接口、事务、数据、验收或原NOTE。41份未修改模块正文及唯一DATABASE原Blob/mode保护；两份README只修已授权三处状态。固定父HEAD为上述验收基线，原Tree217文件，预期208份非目标Blob/mode保护；实际Tree、最小差异、正常快进及九份完整远端回读以本次Git对象和交付证据为准。复用原认可证据，不重复147处合入、PENDING移除、全量验收哈希或已完成编制；原批次题注/当时停点按历史保留，以本正式验收记录及当前停点为现行状态。

**开放责任及停点：** P01～P05 HUMAN_PASS、P04/P05 CLOSED；原B-01～04 P0、B-05、N1/N2/N3、SEC/H-A、E05-N04、ACCOUNT_UNVERIFIED、CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、原全部D类、安全与真实启用门槛保持，全部工程NOT_EXECUTED。P06独立最终审核、后续问题收口及Human整体验收另行授权；不自动启动Codex、实验室、代码、真实账户或main集成。实际状态同步、正常快进及完整回读后停止，提交Human认可本次同步成果；V4尚未整体验收。

---


<a id="p05-close"></a>

### P05-CLOSE 原临时决议正式移除及收口状态同步（当时停点，后续已获Human认可）

**Human正式认可及本次授权。** Human正式认可P05-3完整实际联合合入、PASS_WITH_NOTES、P05-3-N01～03、147处基础操作、46路径实际变更、174份非目标Blob/mode保护、44份文件完整远端回读PASS及PENDING条件保留，固定交付[9c5333f0dbb8901e0abbb11a54b644eb3ac1c892](https://github.com/ddqqbb/qsp/commit/9c5333f0dbb8901e0abbb11a54b644eb3ac1c892)，Tree 01a3e1d733dee70e3b644f88b64dc20325ae64bc。Human认可019实际只读衔接及P05-CLOSE-PRE最终移除资格定点只读核准PASS_WITH_NOTES、N01～03、11项移除资格、52项原NOTE原要求列承接、15处现行相对引用及八路径最小白名单。按005/008授权仅根README/AGENTS、00-README、01-INDEX、02-SYSTEM、04-DEVELOPMENT、本文件七份定向引用和状态同步，及在全部原条件成立后移除05-PENDING.md；未证保留、实质A/B和超范围另确认。本批不提前登记P05 HUMAN_PASS、不启动P06、Codex、实验室或工程。

**移除资格及固定历史。** [原PENDING完整历史](https://github.com/ddqqbb/qsp/blob/9c5333f0dbb8901e0abbb11a54b644eb3ac1c892/docs/V4.0/05-PENDING.md)（原Blob8932eb5ff9e1bcba240a6744bc52cbe908ae799a，mode 100644）及[原移除条件 L47～48](https://github.com/ddqqbb/qsp/blob/9c5333f0dbb8901e0abbb11a54b644eb3ac1c892/docs/V4.0/05-PENDING.md#L47-L48)保原确认与追溯。P05-1的108原分段及P05-2完整联合验收、P05-3正式合入和原认可证据继承；P05-CLOSE-PRE定点核实际正式owner、共同设计、唯一DATABASE、联合验收和原技术待验，52项原编号及原要求列52/52对应，未发现需重新落实的具体语义缺口或新A/B。R01～R10及P04-A01共11项按累计证据具备移除资格，本次Human已正式认可该资格及实际合入成果并授权移除；临时正文和现行入口整体清除，不删有效业务责任，不另建永久决议档案，不将历史链接变成开发时补正文的权威。当前正式实现以实际owner、SYSTEM、唯一DATABASE为主，INDEX仅导航，[DEVELOPMENT联合验收](04-DEVELOPMENT.md#p05-joint-verification)及[原待验](04-DEVELOPMENT.md#decision-verification)保验收与验证责任。原HUMAN_CONFIRMED、历次PARTIALLY_INTEGRATED、原P01～P04固定验收历史及P04-A01方案A保持；以后有实际待落实事项才按原维护规则按需建立05-PENDING.md，编号不复用，下一新增V4-R决议从R11起，不把P04-A01计为R编号。

**保护和本次核查边界。** P05-CLOSE仅现行入口/状态/收口记录，不重新编制业务、数据或验收。完整保护原235功能、3063验收（另27映射行）、158 HTTP/SSE、24组140 Java方法、89详细表、69场景、52 NOTE、77条非编号待验及全部原待验正文、V/X/B/N/SEC/H-A、安全与启用门槛；唯一DATABASE原Blob dc79164c0d170d01927a3c8373dc54cb246c3517及全部43份正式模块文档不改。原固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及P01～P04固定设计验收基线不变，P04 CLOSED。复用P05-3已有重放、哈希及44文件回读证据；不重复147处合入或3063全量哈希，不冒称P06独立审核或穷尽全部语义。

- **P05-CLOSE-N01**：本次移除原临时决议是实际设计承接及Human认可后的文档收口，不关闭原技术责任，不等于P05整体HUMAN_PASS或V4最终验收。原P05-3-N01移除门槛以本次已获认可资格、实际候选Tree与移除证据核准；N02/N03及所有原NOTE继续适用。
- **P05-CLOSE-N02**：本次仅七份入口/状态文档及一处条件移除；固定历史链接及实际历史题注、原决议管理机制保持。原15处现行相对链接定向移除或改实际正式/历史入口，后续真实待决可按需重建，不预建空文件。实际Tree、非目标Blob/mode、正常快进及七份完整远端回读以本次Git对象和实际交付证据为准；固定历史用途不等于现行第二权威。
- **P05-CLOSE-N03**：B-01～04 P0、B-05、N1/N2/N3、SEC/H-A、E05-N04、ACCOUNT_UNVERIFIED、CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED及全部D类实际验证和启用门槛保持，全部工程NOT_EXECUTED。P06独立最终审核及Human整体验收另获授权。

**停点：** P05-CLOSE实际正常快进、七份完整远端回读及实际移除/保护核准后停止，提交Human认可；P05尚未HUMAN_PASS，P06未启动，V4尚未整体验收。收口状态同步提交不替代任何原固定设计验收基线。

---


<a id="p05-3"></a>

### P05-3 正式联合合入（当时停点，后续已获Human认可）

- Human正式认可P05-2完整联合验收及原待验候选、20V/31X、69场景、52NOTE、全部原精确夹具和B/N/SEC/H-A、3063验收保护、N01～03、218非目标Blob/mode及实际正常快进和两文件回读PASS（固定463538999a3d4baca578c6ae093998255cc6c7ec）。Human认可P05-3-PRE PASS_WITH_NOTES及P05-3-PRE-N01～08、145条原文定位、147处基础操作、必要C类纠正和47路径白名单；仅授权本批正式合入、自检、条件移除与正常快进，P06/工程另授权。
- 实际固定父HEAD 463538999a3d4baca578c6ae093998255cc6c7ec，Tree 1c08a48bcd98676d1423218a5f21f453c70a43d2；V3固定批准d6932fe28e0678db858b5ad14aea20b545ca5d7e。固定P01～P04正式设计验收基线保持，P04 CLOSED；P05-1候选[固定交付](https://github.com/ddqqbb/qsp/blob/487d5ba182b45d0c74e0be566623f150bfa1aaba/docs/V4.0/_draft/P05-INTEGRATION.md)（原Blob5d361196e0a2059f6a03425a5fae109a6bf5ab18）、P05-2候选[固定交付](https://github.com/ddqqbb/qsp/blob/463538999a3d4baca578c6ae093998255cc6c7ec/docs/V4.0/_draft/DEVELOPMENT-P05.md)（原Blob829956c964518b9fada7737a5be610e69d413924）。前者108决议分段/38继承/15联合/145修订/332引用、后者完整验收候选与原自检、NOTE、Human认可作为历史证据保持。
- 合入组织：原145条候选C-019/020由P05-2完整B承接；其余143处按实际原Blob及原文定位，WORKFLOW原9处按当前真实位置重放，C-142/143/144根入口按PENDING仍保留条件等价调整，不提前解除原过渡合同。P05-2两导语及A/B完整合入[DEVELOPMENT](04-DEVELOPMENT.md#p05-joint-verification)与[52NOTE/原待验](04-DEVELOPMENT.md#decision-verification)。原69场景、52原NOTE全文、77条非编号待验与4段原待验正文保持。原各阶段历史不改；已完成职责在现行入口消歧，ST-11-T01、J06-5-N02原文保持，另附现行责任。INDEX仅[联合导航](01-INDEX.md#joint-contract-navigation)，不接管临时决议/业务规则；A/P/T README不将导航作为权威。REAL/BT/SH全序分别以SYSTEM和DATABASE准确原主定义承接，P早序只按实际适用scope，文件门/短锁/新RC/原事务及所有安全保护保持。精确权重、费率、百分比反例及复现冲突保护按既有owner与原批准夹具澄清。
- 原235功能、3063验收（另27原映射行）、158HTTP/SSE、24组140Java方法、89详细表、69场景、52NOTE、V/X/B/N/SEC/H-A、R01～R10、P04-A01及全部原决议/安全/审核史/技术待验保护；不新增功能、接口、表、服务或技术关闭。43模块中37条修改路径及5共同文档、2根文件；唯一DATABASE及7份不需修改的正式文件保持（DATABASE含于7份）。实际编制/预检和完整远端回读、Tree/白名单及非目标Blob/mode保护以本次真实Git证据为准，未独立重做P06或工程验证。
- **P05-3-N01（移除条件）**：原两候选已有Human认可，其实际完整吸纳/引用固定与保护核准后允许移除，保固定Git历史。不将P05-1/2候选认可或PRE核查冒称P05-3实际合入HUMAN_PASS；原PENDING规定须全部适用owner/共同设计/数据/验收落实、覆盖核对及相应验收确认。本批保PENDING原Blob8932eb5ff9e1bcba240a6744bc52cbe908ae799a及R01～R10/P04-A01原记录，未证明完整承接的实质责任不得丢；待Human验收实际合入版及相应移除条件确认后单独处理。不另建永久决议账本。
- **P05-3-N02（验收/自足范围）**：实际合入按原批准合同及已有审核成果完成，结构、原文和定点精确断言检查不等于穷尽V3/V4原语义或独立最终技术审核。P06仍待独立授权，未证语义保持保护；若发现新A/B或超白名单问题另提交Human。不得以PENDING仍存在宣称全部设计未落实，也不得以导航消除或候选吸纳宣称最终自足已验收。
- **P05-3-N03（实际待验）**：原B-01～04 P0、B-05、N1/N2/N3、SEC/H-A、E05-N04、ACCOUNT_UNVERIFIED、CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED及全部原NOTE、真实Java/PG/OS/文件/来源/费用/精度/恢复/资源/前端及真实启用门槛保持。全部工程NOT_EXECUTED；未启动P06、Codex、实验室、代码或真实账户操作。

**停点：** 完成实际联合静态检查、正常快进、全部实际变更后仍存在的文件完整远端回读及非目标保护，提交Human认可P05-3；不提前标P05 HUMAN_PASS。PENDING保留，移除及状态登记另获准确授权。

---


<a id="p05-2"></a>

### P05-2 联合验收及全部原待验收口候选

- Human正式认可P05-1（固定交付487d5ba182b45d0c74e0be566623f150bfa1aaba）108决议分段、38段V3继承、15组联合、145条候选、332次链接核查、自检PASS_WITH_NOTES及N01～03、217原非目标保护、实际同步和回读PASS；完整继承005/008、固定P01～P04正式验收基线及原P0/D。授权P05-2仅两文件；未授权P05-3/P06或工程。
- 交付[_draft/DEVELOPMENT-P05.md](https://github.com/ddqqbb/qsp/blob/463538999a3d4baca578c6ae093998255cc6c7ec/docs/V4.0/_draft/DEVELOPMENT-P05.md)，候选Blob `829956c964518b9fada7737a5be610e69d413924`，固定父HEAD `487d5ba182b45d0c74e0be566623f150bfa1aaba`、V3批准基线d6932fe28e0678db858b5ad14aea20b545ca5d7e。现行20V/31X、69详细场景（27+42）、15组V10、5组联合补充、15 RD、16 IRR/PLAN、8 P202、16 SEC、12 B/N/SEC/H-A组及52 NOTE（12+40）、R01～R09非编号与R10额外责任；原后续技术NOTE沿原owner和WORKFLOW保完整正文。原失效预期按R03/R09/J04/R10/P04-A01等已确认规则替代；新增A/B实质取舍未发现。
- 静态自检PASS_WITH_NOTES：43份实际模块原Blob及3090行首匹配哈希与P05-1证据一致，3063主定义唯一、27映射不重复计；252验收编号组含跨owner增补，非新增功能；69原场景具体编号展开659次，现行联合/NOTE复用范围编号核对15898次，均为引用而非新用例。候选DEV内存重放原69/69行保留、原30锚点保留，新增3锚点唯一；原P05-1候选Blob及145条不改。本批不重新逐方法/表计数，235功能、3063验收、158 HTTP/SSE、24组140 Java方法、89表、50正式文档按固定原文件保护。
- **P05-2-N01**：共同精确夹具及技术责任候选与静态核查不等于独立审核、逐排列穷尽验证或工程执行，P06仍需独立复核。**N02**：PENDING各项仍KEEP_PENDING，块A/B及P05-1正式替换尚未实施；P05-3先核实际44路径及DEV重叠、引用、原决议/验收/NOTE保护、原移除条件及实际白名单，未证不删。**N03**：所有原P0/D、真实H-A/SEC/账户/来源/事务/精度/资源及启用门槛保持，全部工程NOT_EXECUTED；新A/B另行Human确认。
- P05-2实际同步与回读证据以Git对象为准，完成后停止；不自动启动后批。

---

<a id="p05-1"></a>

### P05-1 联合主定义及决议覆盖候选（待Human认可）

- Human正式认可P05-PRE PASS_WITH_NOTES、P05-PRE-N01～09、主动轻量化方向及三批完整路线；明确授权仅新建联合主定义候选及更新WORKFLOW，实际同步回读后停止。固定父HEAD `6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9`、Tree `d070f4bdc8bb5b0a80db63a3a18d5ba59e10646f`，V3固定批准基线d6932fe28e0678db858b5ad14aea20b545ca5d7e。P04设计验收基线10487350128f7b4484bddd114131439d6a21393b保持，状态同步提交不替代该基线。
- [P05-1完整候选](https://github.com/ddqqbb/qsp/blob/487d5ba182b45d0c74e0be566623f150bfa1aaba/docs/V4.0/_draft/P05-INTEGRATION.md)：Blob `5d361196e0a2059f6a03425a5fae109a6bf5ab18`，458325 UTF-8字节。R01～R10及P04-A01逐项108行（106子标题加R02、P04-A01）、38段V3原章节继承、15组跨owner联合责任及真实资源全序/原事务/失败恢复/页面安全。235真实功能位置及52个文件的原路径、原Blob、行号、实际责任映射；52 NOTE原记录保留。145条可核原文/hash/位置的C类后续修订候选，涉及44条路径，332次新增/改写链接核查无未解析目标。涉及PENDING移除、INDEX/根入口与已完成职责导航纠正的候选仅供后续获准合入，不是第二正式权威。
- 实际静态自检：52份固定文件UTF-8 Blob重算一致（原50份正式V4、根README/AGENTS）；235功能、3090验收首列匹配、3063唯一验收编号（27次原映射重复出现）、89详细表及52 NOTE；158 HTTP/SSE、24组140 Java方法、69场景按原认可基线和原文件保护。分组模拟确认验收行保持，原聚合触及工具调用上限后分组完成，初次输出/计数问题不作为通过证据。复用原独立审核及定点复核，不宣称重做全量语义审核或工程验证。未发现需要新A/B确认的实际修订；P05-2如发现实质取舍独立提交Human。
- **P05-1-N01**：本批完成真实owner联合主定义及来源章节候选，原详细场景、精确断言、V/X及全部NOTE与最新决议逐项闭合由P05-2完成；不冒称完整验收闭合。**N02**：所有R01～R10/P04-A01仍KEEP_PENDING；正式修订、历史链接迁移和PENDING移除仅在P05-2完成、P05-3实际新Blob复核及Human明确授权后实施。**N03**：全部原P0、B/N/SEC/H-A、技术待验及真实启用门槛保持，工程NOT_EXECUTED。
- **P05-1静态结论 PASS_WITH_NOTES**；实际快进及两目标完整回读与全部原非目标文件Blob/mode保护以本次Git证据为准。P05-2拟仅新增`_draft/DEVELOPMENT-P05.md`并更新本文件，完整验收覆盖候选、自检、正常快进和回读须另获授权；不启动P05-3/P06/Codex/实验室/代码/真实账户，不提前关闭任何D类待验。


<a id="p04-human-pass"></a>

### P04 正式设计验收（HUMAN_PASS）

**2026-12-09 Human正式验收。** Human正式认可完整P04设计、P04-4B实际联合合入、原独立审核、两项最小纠正、独立定点复核及ChatGPT最终定点交叉复核；正式确认P04开发手册设计阶段HUMAN_PASS。固定设计验收基线[10487350128f7b4484bddd114131439d6a21393b](https://github.com/ddqqbb/qsp/commit/10487350128f7b4484bddd114131439d6a21393b)，Tree `5ddf4edcc695982253b5f0f24898e6a66e8a78a1`。本次状态同步提交仅登记验收，不替代该基线；P01/P02/P03原固定验收基线不变。V4尚未整体验收，全部工程NOT_EXECUTED。

**独立审核历史及问题闭合。** 原完整Codex独立审核固定[e7b6635b297b12b480b44fec53c5563006c802ba](https://github.com/ddqqbb/qsp/commit/e7b6635b297b12b480b44fec53c5563006c802ba)，结论PASS_WITH_NOTES，REV-01 P2/C、REV-02 P3/C，原51份正文、9候选及完整覆盖证据保留，见[审核回收及最小修订](#p04-review-fix)。Human已认可四文件修订10487350128f7b4484bddd114131439d6a21393b、联合静态自检PASS_WITH_NOTES、P04-REV-N01～03及实际正常快进和完整回读PASS；另认可完整定点复核任务并授权Codex只读复核。独立定点复核固定该修订提交，原报告结论PASS_WITH_NOTES，REV-01与REV-02均CLOSED，无新增P0～P3发现、覆盖缺口或新A/B取舍；原报告实际+31/-12、214文件Blob/mode保护、3063验收定义零增删零改写、修改行24处内部链接有效。ChatGPT最终定点交叉复核PASS_WITH_NOTES，Human正式认可完整报告、证据包及交叉复核，P04-REV-N01独立闭合判断完成；两次独立审核原结论不改写为PASS，不等于工程验收。P04-REV-N02/N03及P04-1～3/4A/4B全部NOTE、真实SQL/GET/一致读/前端等工程责任保持，原B-01～04等既有P0责任及启用门槛不降级、不关闭。

**正式成果及继承责任。** Backtest 27功能167本owner验收23HTTP，Shadow 18功能108本owner验收14HTTP，55跨owner增补及32新增Java方法（4新增窄组）、12新增详细表及22个原表增补字段；P04共45功能330验收37HTTP。累计235功能3063验收158HTTP/SSE、24组140Java方法、89详细表、50正式V4文档；原190功能2733验收及P01～P03合同、P04-A01 HUMAN_CONFIRMED方案A、R01～R10 HUMAN_CONFIRMED / PARTIALLY_INTEGRATED、69详细场景、52NOTE、V/X/B/N/SEC、H-A、N1/N2/N3及全部原技术待验保持。唯一DATABASE及所有原数据/接口/事务/安全合同不改；LAB-08/09既有适用成果和LAB-11/12/13实施参考保持，不重复吸纳或实验。

**本批状态同步授权及边界。** Human认可前置定点只读核查PASS_WITH_NOTES及P04-PASS-PRE-N01～03（仅现行状态、固定设计验收基线不变、原正文及全部责任保护），按005/008授权仅38份既有文件（7共同文档、M4/P8/S5/T5/BT5/SH4）；22份跨owner文件仅第3行现行P04题注，BT/SH九文件仅题注及已核准现行状态说明，共同文档仅状态、导航、停点与本唯一验收记录。保护其它180文件Blob/mode、不增删文件；原各历史批次记录保留。实际联合静态自检、正常快进和38份完整远端回读以本次Git对象及实际证据为准，不预填本提交自身SHA或未发生结果。完成后停止并提交Human认可，不自动启动P05/P06、Codex、实验室、代码或真实账户操作。

<a id="p04-review-fix"></a>

### P04 独立审核回收与两项最小修订（017 DOCS_ONLY）

**Human认可及固定输入。** Human正式认可P04-4B完整成果及N01～03、原47路径白名单、180文件保护、实际正常快进及38文件完整回读PASS；固定P04独立审核目标[e7b6635b297b12b480b44fec53c5563006c802ba](https://github.com/ddqqbb/qsp/commit/e7b6635b297b12b480b44fec53c5563006c802ba)，父f8efb95302c7bb91cf45180e62358dae30265e48，Tree bd048daff37736125e4e18c1dcc4139cc92f330b。Human认可完整审核任务准备并授权Codex只读执行，随后正式认可独立审核报告、证据包及ChatGPT定点交叉复核PASS_WITH_NOTES。P04独立审核基线不是P04正式Human设计验收基线；P03原设计验收基线1a2cf311451255a9389472aedd1f15f31aded33e及状态同步c561b74d6cc3cdb7206c33a7fe00aeaafb216307分别保持。

**Codex独立审核历史结论：PASS_WITH_NOTES（2026-12-09）。** 原报告称完整阅读50份V4及根AGENTS共29871行、9份候选全部语义核对；45功能、330新增验收、37HTTP、32新增Java方法、12新表及22既有表增补字段、18组实际原子集合、17类删除竞态完整覆盖，无必需覆盖缺口。原2733验收完整原定义行零删改，5678处内部链接检查无缺失；P04-A01核心安全合同闭合。新增P0/P1=0、REV-01 P2/C及REV-02 P3/C，不阻断正式设计验收；原B-01～04 P0及其他实际启用门槛、全部D类仍开放。实际独立报告和证据包由Human提供；本记录不伪造外部报告Git链接，不把独立结论改成PASS或工程通过。

**ChatGPT回收及本批授权。** 实际回读固定正文确认两项冲突及P/S/HISTORY既有查询接缝，证据包CRC、145份源文件Blob重算、51份读取清单Blob和2733原验收/330新增验收实际正文核对一致；不声称重做Codex全文审核、链接扫描、有限数学断言或工程。Human按005/008明确授权四文件最小C类纠正：仅Strategy CONTROL的ST-18摘要用途、Strategy README/DEVELOPMENT/本文件四处现行删除导航及本文件必要审核和停点记录，无新增A/B，不增删文件，保护其它214份文件及其它分支。

| 发现 | 实际纠正及保护 |
| --- | --- |
| REV-01 P2/C | [ST-18](modules/strategy/CONTROL.md#st-18-control-summary)请求、响应和处理统一准确REAL/SHADOW摘要。REAL原窄生命周期及公共首页不变，SHADOW复用P readShadowBasis(use=LIFECYCLE)，不扫P/S份额、不接成员参数、零业务写；BACKTEST原用途、FULL/POINT、分页、实际准入、历史可用性及全部原验收保持。原[模拟查询](modules/strategy/HISTORY.md#simulation-history-query)及[P查询](modules/portfolio/QUERY.md#simulation-history-query)不修改。 |
| REV-02 P3/C | Strategy README原134行、DEVELOPMENT原540行、本文件原1333/1346行四处现行导航改为[P04-A01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p04-a01)方案A已确认并正式落实至[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)，工程待验；不改原R08 NOTE-04、P02-PRE-N06及历史批次原话、不改删除合同。 |

**联合静态自检与待验。** 定点原文替换及必要记录；四文件白名单，原验收正文及接口/数据/业务合同不增删，235功能、3063验收、158HTTP/SSE、24组140方法、89详细表、50正式文档保持。实际候选及最终Git对象、非目标214文件保护、新增引用、完整回读以本次检查与实际提交证据为准；不预填本提交自身SHA或未发生的同步结果。保留原独立审核PASS_WITH_NOTES、P04-4B-N01～03、原各批NOTE、69场景/52NOTE/R01～R10/H-A/N1/N2/N3及全部技术待验。本批未进行工程测试、实验室或真实账户操作，全部工程NOT_EXECUTED。

**停止。** 完成本批实际正常快进及远端完整回读后等待Human认可，后续独立定点复核另获授权。不提前P04 HUMAN_PASS，不自动启动Codex、P05/P06、代码、实验室或真实账户。

<a id="p04-4b-merge"></a>

### P04-4B 正式联合合入

**Human确认及授权：** Human正式认可P04-4A实际提交 [f8efb953](https://github.com/ddqqbb/qsp/commit/f8efb95302c7bb91cf45180e62358dae30265e48)、联合静态自检PASS_WITH_NOTES、55项有限参考断言、P04-4A-N01～03及C类组织，授权本批DOCS_ONLY。固定父Tree `c3a21d9a0a9e425d8ced0ae44bd13027b1dd04d6`，严格47路径：七份共同文档、M四份、P八份、S五份、T五份、BT五份和SH四份；仅在完整吸纳后移除九份原候选。原候选固定历史见[4A基线目录](https://github.com/ddqqbb/qsp/tree/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft)及以下历次实际记录。

**正式主定义组织：** BT-01～27、SH-01～18进入各正式模块；共同删除规则与跨owner实际参与语义归SYSTEM，逐表及联合事务、实际条件及引用归唯一DATABASE。原跨owner候选在真实M/P/S/T目标内吸纳；两模拟模块不建立互相业务依赖或第二权威。P04-A01不重新选择，原安全禁止、完整保留责任和可靠原操作全部保持。共同实现选择沿原C类方向，P资本实际同scope最终结果、S/T实际永久封闭与历史可用性、原请求父子关系、可靠原回执及删除保留均按正式逐表接缝组织。

| P04正式成果 | 实际入口 |
| --- | --- |
| Backtest 27功能、167本owner验收 | [README](modules/backtest/README.md) |
| Shadow 18功能、108本owner验收 | [README](modules/shadow/README.md) |
| 55跨owner增补：M5/P17/S16/T17 | [联合验收](04-DEVELOPMENT.md#p04-verification) |
| 37HTTP、32公开Java方法（四新增窄组及原M/T组内增补） | [INDEX](01-INDEX.md)及正式owner目录 |
| 原77张详细表、12张新表及既有表必要字段/关系/约束 | [DATABASE](03-DATABASE.md#p04-data-shapes) |
| 原验收语义映射、真实删除保护及原操作 | [实际映射](04-DEVELOPMENT.md#p04-acceptance-mapping)、[SYSTEM](02-SYSTEM.md#simulation-history-deletion) |

按正式合入范围累计为235功能、3063验收、158HTTP/SSE、24组140方法、89张实际详细表（不是预设最终物理表数），所有工程NOT_EXECUTED。原69场景、52NOTE、R01～R10、原决议、历史审核与全部技术待验继续有效。原55项有限参考断言为4A已认可记录，本批不冒称重新执行。实验室LAB-08/09既有适用吸纳不重做，LAB-11/12/13仍仅实施参考；本批不操作独立实验室或其他分支。

**联合静态自检 PASS_WITH_NOTES：** 候选Tree严格47路径，29修改、9新增、9移除，原180份文件Blob/mode不变，218文件总量及V4五十份保持；九候选由固定父基线追溯，不保留第二权威。原2733正式验收ID齐全，实际变更旧owner文件的原验收行逐行无缺失；275项本owner与55项跨owner原候选验收行逐项完全匹配，合计3063。实际原77表/原字段标识无缺失、12张候选表吸纳，既有表22个新增字段（S4/P13+2/T3）；50份V4文档本地导航检查5898处，含一处V4之外已有文件引用仅查路径；V4内路径/锚点未发现缺失、显式锚点无重复，围栏成对。发现的迁移记录锚点、BT/SH两列表旧删除入口表述及结果目录排版已定向修正；不重选A/B。外部历史链接未做网络重验，Mermaid未做实际渲染，未执行工程或复跑实验；原55参考断言仍仅4A已认可历史。实际远端Tree/正常快进及回读以本次同步证据为准。

**P04-4B-N01～03：** N01 正式合入静态核查不能替代独立Codex语义审核及Human正式验收；N02 实际DDL/SQL/PG锁序、原事务、恢复及删除有界执行、全量数据与性能、真实证据待工程验证；N03 原接口/验收的文档保持不等于Java实现、真实交易、时间源、实际文件及前端验证通过，继承P04全部NOTE及技术待验。无新增实质A/B选择。完成本批实际正常快进、完整远端回读后停止，不启动后批。

<a id="p04-4a-data-delete"></a>

### P04-4A 整体模拟历史删除与联合详细数据完整候选（016 DOCS_ONLY）

**015最终Human认可补记。** Human正式认可[P04-3固定交付 c9dc380e6dc5cf4359643ccda540b1bb37922f91](https://github.com/ddqqbb/qsp/commit/c9dc380e6dc5cf4359643ccda540b1bb37922f91) SH-01～16十六功能87验收12HTTP、24跨owner增补及10候选Java方法，完整正文、实际M/P/S/T合入候选、REAL及BT适用能力复用、15项有限参考断言、P04-3-N01～03、静态自检PASS_WITH_NOTES及真实正常快进/完整回读PASS。P04-1/2此前认可保持，不重新执行原实验或夹具。P04-3认可及P04-A01在015已明确确认，016仅在本次获准合法提交补记，不另制造状态提交。

**P04-A01：HUMAN_CONFIRMED / 方案A（015最终独立确认）。** 允许本人整体删除满足实际安全条件的已可靠结束Backtest完整任务及其全部子运行、Shadow完整历史模拟周期。正常完成、可靠取消及责任核清的普通技术失败可删；缺估值或Backtest可靠期末留仓/GTC快照不单独阻删。未结束、原操作/封闭/依赖未知、受损未解及必须保留的复现冲突原结果和处理依据不得删除。删除与结束独立，一次准确影响确认，实际清除无必要保留责任的专属历史正文及结果，保最小原身份、可靠终态、不可复活、原操作及删除回执和真实必要共享证据。不删除独立数据集、源策略、已独立复制的新策略、其他运行、REAL或公共账户。不提供单项子运行、单笔事实、独立快照、批量/强制删除、回收站、TTL、归档或通用清理平台。认可普通同库事务及必要有界原操作接续；不与BT-08独立数据集正文删除合并、不套REAL E05。本决议不再重新讨论A/B。实际功能候选见[整体删除](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/P04-HISTORY-DELETE.md#delete-common)，实际数据及保留见[联合数据](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/DATABASE-P04.md#p04-relationships)，正式PENDING/SYSTEM/DATABASE/模块仅在4B授权迁入后对齐；旧历史“当时未确认”不改。

**016接续、前置及授权。** 只读实际确认原正式HEAD=c9dc380e6dc5cf4359643ccda540b1bb37922f91、直接父6d725b482b9c2976f965de9910a48bde0bca3f32、Tree=1f05933ed4112114977fdd8f29f36ea71363ea28（216文件，V4 48），七份候选及WORKFLOW原Blob一致，P04-3实际+727/−0四文件，未重做全量审核。Human正式认可接续PASS及实验室独立变化保护。前置只读核查PASS_WITH_NOTES，Human认可P04-4-PRE-N01～09：01完整目标/真实安全资格及复现保护；02专属删除/最小保留/共享及独立对象；03真实同库事务与必要原操作接续、四项候选功能；04唯一DATABASE逐表及P/S/T真实字段/原父键，REAL E04不套模拟；05两类时钟/资格/配置/恢复/经济/正常结束差异及普通共用；06真实资源全序、M首次F/P早序及原原子集合；07实际M/P/S/T合入目标及原验收映射；08当前共同文档及旧待议对齐；09 LAB-08/09实际方向和全部工程待验。前置51处固定模块Blob引用匹配，20关键锚点定点核查；一次批量锚点检查遇工具调用数量限制，不冒称完整迁移引用审核。认可两个完整批次：4A整体删除及共同详细数据候选、4B实际正式迁移及联合收口（另授权）。Human按005完整标准/008效率优化明确授权4A DOCS_ONLY完整编制、定点核查、C类优化、联合静态自检、实际GitHub正常快进及完整回读；仅本文件及两份新候选，原七份候选、正式主定义、全部原成果和D类保持。新A/B或超白名单独立确认，不启动后批、Codex、代码、实验室或真实账户。

**实验室独立变化保护。** 016接续实际发现qsp-lab/main从015的140ee92c97651722de2856aac7dd0e859988d95f前进至[4b440db52daf75912b8971338d02c6a68907e457](https://github.com/ddqqbb/qsp-lab/commit/4b440db52daf75912b8971338d02c6a68907e457)，一提交仅docs/RUNS.md +1/−1，实际前后除LAB-13登记行完全一致；LAB-13交付分支[ed9eae0705f5911bc478655210108a05199fdba9](https://github.com/ddqqbb/qsp-lab/commit/ed9eae0705f5911bc478655210108a05199fdba9)保持。已登记技术审阅PASS_WITH_NOTES、Human认可LAB-13-N01～03，正式开发实施参考，无需现阶段修改正式手册或重复吸纳；N01原责任封闭依据定点纠正及全部真实待验保持。4A起点实际实验室main及11个独立实验分支匹配016，LAB-08 0f9338a93e3e08ba72aabd51148127f85d52cd21、LAB-09 d88a1e492ae80a0623cfaba01f9d2c02a636ef64及LAB-11/12/13固定成果保持。不操作实验室、重跑实验或自动吸纳。独立变化不影响本批真实依赖。

**实际完成候选。**

| 交付 | 实际内容及范围 |
| --- | --- |
| [P04-HISTORY-DELETE](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/P04-HISTORY-DELETE.md#delete-common)（Blob 31a1fb0475c61d58fd06a61cd8de49fbfcae9c75） | BT-26/27及SH-17/18完整功能：4功能、4POST、45本owner验收（10/14/9/12）、S/P/T各4项增补共12；实际原操作BT-15/SH-07新增kind、无新SSE。四个已有P/S候选窄组及T原Simulation组各加读准备/同库参与各一，共10新增候选Java方法，不增组，原22及T原7方法保持。原准确HTTP根已核/api/backtest/{symbol}及/api/shadow/{symbol}；共同删除及参与结构语义合入SYSTEM，不形成BT/SH业务依赖。准确完整目标、预览/一次确认、单事务优先/必要有界原操作接续、真实依赖及跨任务复现保护、原可靠回执与删除后可用性/不可复活、完整M/P/S/T实际接缝及固定目标/原验收语义映射。 |
| [DATABASE-P04](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/DATABASE-P04.md#db-p04-merge)（Blob 8e18679d42a18d2ca1822dccb719586e153801b6） | 原唯一DATABASE固定Blob 95d98dcec40017c6a4b869b0052df7944303ce0a，12个实际新增候选表（BT9/SH3，297字段，非预设最终表数）、精确类型/条件约束/PK/UQ/关系/索引、原操作和文件实际责任、全局历史槽/可信检查点、复现真实成员、SH活动资格/初始anchor/F/恢复/结束；原S/P/T各实际表字段/关系/生命周期及删除保留定向增补，45功能逐项数据覆盖、原43及新12跨owner验收映射、核心ER及全部实际原子集合。 |
| WORKFLOW | 本节及现行停点定向更新，补记P04-3 Human认可/P04-A01/016接续和前置认可；历史确认、原旧批次原文不改。 |

C类实际组织：复用原BT单槽短登记资源串行真实比较成员/删除封闭，非占用执行槽；实际比较原读取依赖先保护、真实原值/新结果及受影响成员在锁内复核，保护必须保留的跨任务冲突，不复制全量历史。实际删除不等结束，不清零/强平/新经济/真实取证，保实际原操作所需完整原值（不以hash代）及最小可靠身份/封闭，已合法删内部历史事实如实不可取不冒称未成；不为每个观察/普通轮建立永久回执。已存在S/P/T永久封闭头收缩最小表示，未初始化不造新头；P固定经济截面与原capital同scope一次冻结，不新建模拟E04/第二账本；P原初始根仍按原scope，initKey只核原初始化身份；稳定祖先用实际P logicalBuy/share必要字段及原allocation键/ordinal关系，原S/T真实证据复用。普通独立短RR查询不建永久读者表，真实可能后继依赖/跨事务读者或文件引用须实际核闭。Shadow早序guard沿P原lockShadowScope(HISTORY_DELETE)且不授活动权限。原模型/固定计划/时钟、实际F可能窗口、历史/实时三用途隔离、正常与异常原闭包和LAB-08/09共享有界/原效果优先方向保持。无新实质A/B。

**联合静态自检 PASS_WITH_NOTES。** 实际读原七份候选，230本owner及43跨owner原验收ID各唯一，原七Blob一致；新增45+12实际验收行，与全部原候选合计330个验收ID无重号；45功能表级覆盖唯一。原DATABASE实际77详细表，新增12表名不重，297个候选字段逐表无重复，原正式表/字段不修改；两候选37显式锚点无重复。实际核删除候选27处固定目标及数据候选7处原Blob引用均匹配原Tree，原正式DATABASE原Blob一致；实际新增10签名。55项有限设计参考断言通过（26删除资格及非独立阻删条件、24原操作/竞争/普通回滚和必要有界接续、5精确Ratio比较），为纯参考模型非实际Java/PG/文件/交易测试。自检定点纠正原候选HTTP根、共同SYSTEM归属、原INITIAL_BASELINE键/原祖先实际字段及内部已删事实查询语义；未改变既有已认可正文。原正式190功能2733验收及全部原责任以原文件Blob/mode保护，不复算已验收全部工程。累计P04候选45功能275本owner验收37HTTP，55跨owner增补及32候选Java方法，无新增SSE；不提前混计正式。预期候选完整Tree仅三白名单路径改变（2新增/1修改；原其他215文件Blob/mode保持）；实际远端Git对象、父、Tree、白名单差异及完整回读为准，未预写本次commit SHA。真实工程全部NOT_EXECUTED，非独立Codex审核或Human认可。

| 注意事项 | 后续责任（均保持开放） |
| --- | --- |
| P04-4A-N01 | 4B实际唯一DATABASE逐表/条件字段/原ER及原M/P/S/T候选、四项删除功能、原验收语义/实际链接重放和正式导航必须完整；候选不成第二权威，不以静态数量代原合同。保持原真实E04/公共/Account/REAL及七份原候选历史。 |
| P04-4A-N02 | 实际删除及复现/读者/复制/旧回调竞争、必要安全承接及原操作精确保留、真实PG空键/锁序/COMMIT未知/实际同库事务和大规模有界接续、物理DDL/索引/精确排序/文件和备份灾后须工程证据；未证不放行。有限参考断言非产品实现。 |
| P04-4A-N03 | LAB-08/09实际设计接缝、真实来源/费用单位/模型/经济、真实M首次F、实际全部旧路径/恢复/隔离/真实出口0及全程序资源/页面/SSE/打印待工程；原P04-1～3 NOTE、全部R01～R10、H-A、N1/N2/N3、69场景52NOTE及原V/X/B/N/SEC、F03/F04/F05/P02-PRE-N06等开放责任保持。LAB-11/12/13仅实施参考。 |

**停点。** 4A候选编制及静态自检完成，正常快进及完整实际回读后停止等待Human认可。4B预审路径仍为7共同文档、M4/P8/S5/T5既有模块、两新模块7原功能正文+2 README、9候选移除，共47路径（29修改/9新增/9移除）；本次新增实际目标不扩大预审白名单，4B须另获明确授权并在实际迁移前核准最终路径及原Blob。不得自动启动4B/正式迁移、Codex、P05/P06、工程、实验室或真实账户；P04整体未HUMAN_PASS，V4未整体验收，全部工程NOT_EXECUTED。P03固定设计验收基线1a2cf311451255a9389472aedd1f15f31aded33e与状态登记c561b74d6cc3cdb7206c33a7fe00aeaafb216307分别保持。

<a id="p04-3-shadow"></a>

### P04-3 Shadow模拟周期完整候选（015 DOCS_ONLY）

**P04-2 Human认可补记。** Human正式认可[6d725b482b9c2976f965de9910a48bde0bca3f32](https://github.com/ddqqbb/qsp/commit/6d725b482b9c2976f965de9910a48bde0bca3f32) BT-10～25十六功能86验收14HTTP、19项跨owner增补及12候选Java方法，认可C类组织、实际M/P/S/T合入候选、LAB-08/09适用方向、静态自检PASS_WITH_NOTES及13项有限参考断言、P04-2-N01～03和真实正常快进/完整回读PASS，接受LAB-11/12独立变化保护。累计Backtest25功能143本owner验收21HTTP及19增补保持。四份Backtest正文原Blob不改，不再重复审核；P01/P02/P03原HUMAN_PASS、190功能2733验收及固定P03正式验收基线1a2cf311451255a9389472aedd1f15f31aded33e保持。

**P04-3前置确认与授权。** Human认可定点核查PASS_WITH_NOTES、P04-3-PRE-N01～07：01每symbol单活动资格、独立初始化/首次START与固定初始化锚；02真实M/P/S/T最小接缝、共同模拟及原功能复用；03实时固定/处理栅栏、共享有界调度及LAB-08/09；04控制/应用/虚拟流/未来B与容量/人工操作；05重启三许可及原未知；06正常全未结收尾、异常四条件、固定终态和准确资格释放；07页面原组件/查询/SSE/120完整PrintBlock。按005/008明确授权仅CYCLE/EXECUTION/RESULT和本文件，完整候选/自检、实际Git正常快进及回读；不改原Backtest及现有正式模块/唯一DATABASE，不启动后批/工程。P04-A01独立未确认，不新增A/B实质决议。

**实际编制及轻量组织。**

| 候选文件 | 实际成果 |
| --- | --- |
| [CYCLE](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/shadow/CYCLE.md#functions) | SH-01～07七功能27验收8HTTP；每symbol稳定单活动头、真实固定模型/两费率/初始资金/源快照、可靠CREATE和首次START、初始化锚保持、原结果查询。 |
| [EXECUTION](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/shadow/EXECUTION.md#functions) | SH-08～13六功能42验收2HTTP；共享实时需求/调度、真实旧单前序与F、直接owner控制/应用/调资/人工、重启三许可、正常/异常一次明确确认、实际全未结收尾/永久封闭及终态资格释放。 |
| [RESULT](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/shadow/RESULT.md#functions) | SH-14～16三功能18验收2HTTP；历史/固定原结果、现金流中性NAV/真实损益、P/S真实成员页、原TR观察/费用及原回执、既有SSE/120完整PrintBlock及页面接线。 |

本批16功能87本owner验收12HTTP，另24项跨owner增补（M3/P5/S5/T5及查询6）；候选Java方法10（原MarketInputApi增加readLivePublicationHead一方法，P五方法/S四方法各一窄生命周期组；T原七方法保持），无新增SSE或重复原业务HTTP。P04累计Backtest+Shadow 41功能230本owner验收33HTTP，另43项跨owner增补及22候选Java方法，单独候选统计、不混计原190/2733；原全部验收NOT_EXECUTED。C类选择：Shadow唯一周期owner及每symbol稳定单资格，P自有早序scope保护与实际资本锁分开、S原控制锁/可信头及T/P真实资源同向，P/S窄投影与原Shadow资格同库原子效果、不建第二生命周期权威或通用授权平台。原直接owner命令不反向查询Shadow私表。M真实发布短保护/诊断头与S自身合法需求的首次捕获分开，已有runtime只保当前必要F待核引用，不建逐秒/逐轮永久任务；确证无F且旧尝试封闭才解除该窗口以处理新前序，实际F未知保真实可能影响、不补过去；实际S/T/P不同消费者各自合法需求/引用，不能跨scope/游标借权。正常全未结撤核且不强平；确有异常四条件及本人准确接受时在最终事务直接封闭（无需伪造正常ENDING），原T1真实意图/未正常结束与T2结果分别保留；原永久封闭/固定终态/准确自有资格释放同事务。真实初始时点固定锚、不因START/恢复改锚；P唯一资金/NAV/经济、S原快照/控制/H、T原共同模拟与真实根及ACK；重启新自动许可、旧合法单观察、本人准确人工三许可保持。原R07普通轮精简及BT零打印、Shadow有界120块保持。LAB-08/09适用候选落实，不重跑或声称完整工程通过；正式联合资源及全部原技术待验保持。

**独立实验变化保护。** 正式起点HEAD=6d725b482b9c2976f965de9910a48bde0bca3f32、Tree=03fbdb8b440b2880dbf68bb25439ddc7db59ed20，其他正式保护分支保持。前置核查已发现LAB-12分支实际前进至[19fed2fab5b4cd8e145d17108ca43960c49ab035](https://github.com/ddqqbb/qsp-lab/commit/19fed2fab5b4cd8e145d17108ca43960c49ab035)（一提交、9项实验文件新增），本批起点实验室main已从1a423ee6前进至[bab6967228e816bef94ff40b4bdd73571b877c50](https://github.com/ddqqbb/qsp-lab/commit/bab6967228e816bef94ff40b4bdd73571b877c50)，一提交仅RUNS.md一行替换，前后其余行一致：独立实验窗口登记LAB-12已交付、技术审阅PASS_WITH_NOTES及Human认可N01～03，作为正式开发实施参考、无需重复吸纳/改正式手册；其N01实施定点纠正和全部待验继续保持。编制后同步前实际又观察main前进至[140ee92c97651722de2856aac7dd0e859988d95f](https://github.com/ddqqbb/qsp-lab/commit/140ee92c97651722de2856aac7dd0e859988d95f)，与bab69672比较仅RUNS.md新增LAB-13登记一行、其余行一致；独立exp/lab-13-sell-simplification实际HEAD=ed9eae0705f5911bc478655210108a05199fdba9，RUNS登记卖出策略轻量实验待执行。原八项固定分支及LAB-11/12交付分支保持；本轮仅只读核实际变化和登记，不审核LAB-12/13新实验、不吸纳、启动、复跑、修改实验室或回退。独立变化不影响本批依赖。

**联合静态自检及原保护。** 三稿689行、16唯一功能、87唯一验收及24唯一增补、12不同Method/URL、10候选Java方法；93处相对链接（25处新候选内部/相互链接、68处既有目标引用）、28个既有目标文件/52个不同文件锚点对、32处固定原Blob声明实际核对通过。15项有限设计参考断言检查固定初始化计划/错过点/候选到期、实际接收核验与F及关闭/未完成边界、未捕获F原尝试封闭、异常四条件、虚拟流中性及完整PrintBlock FIFO，仅设计级参考计算，不是生产Java/PG/SSE/文件或真实交易测试。实际Backtest四份完整UTF-8 Git Blob复算、原WORKFLOW完整Blob复算一致；原WORKFLOW三条旧停点原文转入下方历史，其余正文及历史均保持；原正式模块及DATABASE不改。联合静态自检PASS_WITH_NOTES，实际候选Tree/四文件白名单/差异/正常快进及完整远端回读按Git对象核证，不预写本提交SHA。全部工程NOT_EXECUTED。

| 编制注意事项 | 准确剩余责任 |
| --- | --- |
| P04-3-N01 | M真实发布/截取与原可能F窗口、P早序稳定scope及S/T/P门、原各消费者固定引用、真实正常/异常终结原子集合已有完整合入候选；P04-4正式逐表/映射/共同接缝联合收口及工程实际锁、未知/旧路径保护仍待验，不能把候选当已迁入或已实现。 |
| P04-3-N02 | LAB-08/09适用设计方向已在BT/Shadow候选落实，真实公开规则/来源及费用单位、真实时间/发布/输入、并发/恢复/隔离、经济、PG/文件/备份灾后、共享资源/页面及SSE/打印待工程证据，保全部D类，不重复实验或将有限夹具当生产验收。 |
| P04-3-N03 | Backtest/Shadow候选功能主线已编，P04-A01整体模拟历史删除仍须独立产品确认、当前原留存；P04-4统一正式数据及共同owner合入/原验收保护、联合静态与独立审核、Human正式验收另授权，不将本批收口等同P04 HUMAN_PASS。 |

本批完成实际正常快进及完整远端回读后停止，等待Human认可。全部工程NOT_EXECUTED。

### P04-2原编制停点（历史，非当前授权）

| 项目 | 当时状态 |
| --- | --- |
| 本次授权及完成范围 | DOCS_ONLY；Human正式认可P04-1完整候选、自检PASS_WITH_NOTES及实际同步回读，认可P04-2前置PASS_WITH_NOTES、P04-2-PRE-N01～07、四文件白名单及C类轻量方向；仅新建[_draft/backtest/TASK.md](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/TASK.md#functions)、[EXECUTION.md](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/EXECUTION.md#functions)、[RESULT.md](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/RESULT.md#functions)及本文件。原DATASET、正式P01/P02/P03全部成果及技术待验保持。 |
| 当前停点 | **P04-2 Backtest任务/执行/结果完整候选已编制、静态自检PASS_WITH_NOTES；实际候选Tree、正常快进及回读以Git对象为准。P04-1已Human认可，P04-2待Human认可，P04整体尚未HUMAN_PASS；原P01/P02/P03 HUMAN_PASS保持，全部工程NOT_EXECUTED，V4未整体验收。** |
| 下一步 | **完成本次正常快进及完整远端回读后停止，等待Human认可P04-2及下一明确授权。P04-3 Shadow、P04-4详细数据/正式收口、P05/P06及Codex/代码/实验室/真实账户均未授权。P04-A01整体模拟历史删除未确认，原留存保持。LAB-08/09本批适用候选已落实，剩余Shadow及全程序联合责任保持；LAB-11实施参考及LAB-12独立登记不自动吸纳。原全部技术待验开放。** |

<a id="p04-2-backtest"></a>

### P04-2 Backtest任务、执行及结果（015 DOCS_ONLY）

**P04-1 Human认可补记。** Human正式认可[ef6430c251b03d221919f0391cc4e847d384ac2c](https://github.com/ddqqbb/qsp/commit/ef6430c251b03d221919f0391cc4e847d384ac2c) BT-01～09九功能57验收7HTTP完整候选、C类轻量化、静态自检PASS_WITH_NOTES、P04-1-N01～02、正常快进及完整远端回读PASS，接受LAB-11原独立登记变化保护。原DATASET Blob b44c22b7ccff219f0b3b9df0c24c4b8f520141fe完整保留；不重新审核原57项，不扩大为P04设计验收。P01/P02/P03原HUMAN_PASS及190功能2733验收、原固定P03验收基线1a2cf311451255a9389472aedd1f15f31aded33e保持。

**P04-2前置确认及授权。** Human正式认可定点核查PASS_WITH_NOTES、P04-2-PRE-N01～07：01固定任务/源配置/自有活动引用同事务；02全程序单槽/领取时独立一次初始化；03固定历史钟/合法秒与计划点/稳定业务序及共同模拟；04原可信检查点及LAB-08/09适用方向；05整批/单项取消、正常及异常四条件；06固定终态、可信比较、复现冲突及原设置新建；07 M/P/S/T实际最小公开接缝、原唯一权威保护。按005/008授权完整候选正文、自检、正常快进和实际回读，仅TASK/EXECUTION/RESULT及本文件。现有正式模块/唯一DATABASE不修改，候选附实际正式目标/固定原Blob/完整可合入增补及验收；不新增A/B实质决议。P04-A01整体历史删除保持未确认。

**实际成果及组织。**

| 候选文件 | 实际功能、验收、接口 |
| --- | --- |
| [TASK](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/TASK.md#functions) | BT-10～15六功能25验收7HTTP；实际公开规则准备/读取，预览、同事务固定源/任务及全体引用、稳定排队、查询及原回执。 |
| [EXECUTION](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/EXECUTION.md#functions) | BT-16～21六功能38验收4HTTP；单历史槽、领取时P/S一次初始化、固定历史钟/共同模拟、原可信检查点、取消及正常/异常终结，实际M/P/S/T接缝。 |
| [RESULT](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/RESULT.md#functions) | BT-22～25四功能23验收3HTTP；P唯一固定经济、截止责任、原查询/观察详情、同任务可信比较、复现冲突及原设置独立新建。 |

本批16功能86本owner验收14HTTP，另19项待合入M/P/S/T增补验收（原行不改、不重复计正式2733）；M原MarketInputApi增2方法、S/P各新增一组五方法，T原TradingSimulationApi七方法保持，不新增SSE。候选合计原P04-1至本批25个BT功能、143本owner验收、21HTTP；跨owner增补19独立计，全部NOT_EXECUTED，不计入原190/2733。C类：新任务anchor=from、稳定队列序/ordinal，排队不造本金、原S runtime窄资格与BT原进度同事务、P资本原头执行代次/封闭保护、原T范围真实核查与原结果复用、固定历史合法秒/计划点合并，无每秒任务、第二槽/钱包/撮合/恢复/授权平台、第二经济权威或新固定配置档案；明确T实际最终核锁、S原Candidate全集而非筛后集合、P原稳定逻辑买入/份额祖先及原固定模型、实际历史截止/正常与异常责任。仅用真实固定条件及P原不可变结果比较，不以今日价格、显示舍入、未知0或随机ID替代原值，复现冲突原双边证据及受影响范围保持；原R07普通轮精简及BT零打印不改。LAB-08/09固定实验方向本批已落实相应BT候选，非全系统吸纳或工程验证；Shadow及全程序联合剩余责任保持。

**独立实验变化保护。** 本批起点正式HEAD ef6430c2、Tree 2e1073b0f7c66d7f6e5bd4b88ada6234a3d23b8f，其他正式分支未变。起点实验室main 57f6a043，实际发现LAB-11分支前进至[fcd9318dddf5395f526d75176272ca8dd7446e97](https://github.com/ddqqbb/qsp-lab/commit/fcd9318dddf5395f526d75176272ca8dd7446e97)，与原实验基座比较一提交、12项实验交付文件新增。随后main独立前进至[1a423ee6cfc2eb910455ecfb2c0624653639c384](https://github.com/ddqqbb/qsp-lab/commit/1a423ee6cfc2eb910455ecfb2c0624653639c384)（相对57f6a043两提交，仅docs/RUNS.md +2/−1，实际前后其余行一致）；LAB-11登记已由独立实验窗口完成Human认可、作为开发实施参考无需改正式手册，LAB-12买入策略判断等价轻量实验登记、独立分支基座0610b9b667d6775cb73fda7ed94aee65107af5fa。原八固定实验分支均保持；本批只查范围及RUNS，未审核LAB-11新实验或启动LAB-12、不吸纳新结果、不操作实验室或回退独立成果。

**本批静态自检及保护。** 实际原WORKFLOW、DATASET及三份候选完整UTF-8 Git Blob复算一致；16唯一功能ID及86唯一功能验收、19唯一跨owner增补、14不同Method/URL、12候选Java方法核对；三份新稿681行，实际77处相对链接（25处候选文件/内部链接、52处既有路径引用）、26个实际既有目标文件/47个不同文件锚点对、26处固定原Blob声明均核实，全部通过。有限13项参考断言核准确历史首目标/非整秒合并/截止/合法可知及权益/回撤口径，仅设计级参考计算，非Java/PG/文件/完整生产测试。静态自检PASS_WITH_NOTES；P04-1原9功能57验收7HTTP完整字节保持，原WORKFLOW三个状态行转入下方历史并逐字保留，其余全部原正文保护。实际候选Tree白名单、Git差异、真实快进及远端回读按实际Git对象，不预写本提交SHA。

| 编制注意事项 | 剩余责任 |
| --- | --- |
| P04-2-N01 | P/S窄资格同库参与、T真实门内校验、原稳定祖先/固定输入、历史位置与原P/T/S可靠封闭及实际唯一槽，已给完整候选及原目标Blob；P04-4实际唯一DATABASE逐表/合入/导航、原验收映射及生产真实事务/恢复待验，不能把候选当已迁入接口。 |
| P04-2-N02 | M实际公开规则/费用单位及适用filter、真实历史来源、有限数据/资源、Java/PG实际时钟/排序/经济/文件及所有模拟真实出口零调用须工程证据；LAB-08/09原有限证据保持，不重复实验或关闭D类。 |
| P04-2-N03 | 实际固定结果及复现冲突保护、原历史/数据集引用继续保持；P04-A01未确认，Shadow及全系统剩余责任另授权；候选不是Codex独立审核或Human验收。 |

本批完成实际正常快进及完整远端回读后停止，等待Human认可。全部工程NOT_EXECUTED。

### P04-1原编制停点（历史，非当前授权）

| 项目 | 当时状态 |
| --- | --- |
| 本次授权及完成范围 | DOCS_ONLY；015 Human正式认可P04前置PASS_WITH_NOTES、P04-PRE-N01～07、LAB-08/09定向吸纳及轻量化方向、四批候选路线，授权仅P04-1完整编制、自检及正常快进/回读。仅新建[_draft/backtest/DATASET.md](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/DATASET.md#functions)及本文件；原P03固定验收基线及190功能2733验收、全部原正文、决议、安全、实验及待验保持。 |
| 当前停点 | **P04-1 Backtest独立数据集完整候选已编制，静态自检PASS_WITH_NOTES，实际候选Tree/同步及回读以Git对象为准；P04尚未HUMAN_PASS。P01/P02/P03原HUMAN_PASS保持，V4未整体验收，全部工程NOT_EXECUTED。** |
| 下一步 | **完成本次正常快进及远端回读后停止，等待Human认可P04-1及后续明确授权。P04-2任务/历史槽、P04-3 Shadow、P04-4联合数据与正式迁移均未授权；P04-A01整体模拟历史删除另议，原留存保持；LAB-08/09适用方向分批落实，未全量吸纳。P05/P06、Codex、工程/真实账户及实验室另授权。原全部技术待验开放。** |

<a id="p04-1-dataset"></a>

### P04-1 独立历史数据集（015 DOCS_ONLY）

**014最终确认补记。** Human已明确正式认可P03 HUMAN_PASS状态同步完整成果、36文件最小状态调整、190功能2733验收及全部原业务正文保护、联合静态自检PASS和实际GitHub正常快进及完整远端回读PASS（[c561b74d6cc3cdb7206c33a7fe00aeaafb216307](https://github.com/ddqqbb/qsp/commit/c561b74d6cc3cdb7206c33a7fe00aeaafb216307)，Tree ec0e031220aed0348688b63ab5389ae389e5b98b）。P03固定正式设计验收基线仍为1a2cf311451255a9389472aedd1f15f31aded33e；P03正式收口，历史REWORK_REQUIRED、修订、实验、决议及全部原技术待验保持。此前会话认可本次获准补记，不重新验收或重做36文件检查。

**015前置认可。** 本轮开始实际只读确认正式HEAD=c561b74d6cc3cdb7206c33a7fe00aeaafb216307、原Tree一致、WORKFLOW原Blob ec3f70733bd0d143cd6dece1d2d60f95ee30659f；V3批准基线d6932fe28e0678db858b5ad14aea20b545ca5d7e；实验室main实核2ed05f4e1f364589b59b3da04a1f9d3291679bbf。Human认可P04编制前定点核查PASS_WITH_NOTES、P04-PRE-N01～07：01最新R03/R07/R10不复活旧设计；02固定数据集、原保存续接/活动引用/删除；03固定配置、单历史槽、可信接续与比较；04 Shadow单活动周期、控制、虚拟资金与结束；05模拟生命周期真实跨owner公开接缝且不建第二权威；06 LAB-08/09定向吸纳及技术待验；07整体模拟历史删除独立确认。认可四批候选：P04-1数据集、P04-2 Backtest任务执行、P04-3 Shadow周期、P04-4联合详细数据/正式收口（按实际规模可另议拆分，不自动授权）。LAB-08固定[0f9338a9](https://github.com/ddqqbb/qsp-lab/blob/0f9338a93e3e08ba72aabd51148127f85d52cd21/experiments/lab-08/REPORT.md)共享有界游标/唤醒、后台资源保留方向；LAB-09固定[d88a1e49](https://github.com/ddqqbb/qsp-lab/blob/d88a1e492ae80a0623cfaba01f9d2c02a636ef64/experiments/lab-09/REPORT.md)共同纯内核、稳定来源序、原回执和落后不可领先的进度/真实栅栏方向；实际报告及部分原运行证据已读取，不重跑，不将夹具当工程验收或采用实验限额。P04-A01尚未确认，原整体历史留存保持。

**同步前独立变化保护。** 实际只读发现实验室main由起点2ed05f4e正常前进至[57f6a043e228f986f169e8f52912aab13597f8a3](https://github.com/ddqqbb/qsp-lab/commit/57f6a043e228f986f169e8f52912aab13597f8a3)，唯一父为起点，仅docs/RUNS.md增加一行LAB-11 REAL周期结束等价轻量实验登记（完整前后正文核对，仅新增该行），独立分支exp/lab-11-end-simplification位于2ed05f4e；八项既有实验固定分支及LAB-08/09成果保持。非本轮操作，不影响P04-1依赖，不回退、不合入、不修改实验室或正式REAL合同。原正式分支未变化，未参照未知LAB-11结果改设计。

**实际编制：** [DATASET](https://github.com/ddqqbb/qsp/blob/f8efb95302c7bb91cf45180e62358dae30265e48/docs/V4.0/_draft/backtest/DATASET.md#functions) BT-01～09，9功能/57项候选验收/7HTTP、无新增公开Java组/SSE。独立管理、明确CREATE可靠登记、MK-17原获取、固定文件块与清单、保存历史与正文可用性分离、原块可靠发布/接续、名称说明修改、准确活动引用/历史输入、一次删除确认、失败部分、墓碑、原未知及实际数据/接口/页面和验收。原MK-17三方法、MK-16 HistoryInput及原releaseFixed直接复用，不新建下载平台/逐秒表、普通长期1s仓库或第二权威。C类等价组织采用服务器受控固定文件、同dataset文件执行互斥及短事务单向组织，真实旧路径封闭、原预期/实际文件可靠发布和清理未知分别核查，不降低原保护。LAB-08有界后台和LAB-09原效果/可信进度原则仅在适用处承接。

**本批静态自检及保护：** 原WORKFLOW完整UTF-8 Git Blob复算一致；新稿9唯一功能ID、57唯一验收ID及各功能覆盖、7不同Method/URL、内部锚点、12正式引用定义目标真实锚点已核。仅本节及当前停点更新，原三条状态同步停点逐字转入下方历史，原其余WORKFLOW正文保持；正式模块及共同技术正文不在白名单，原190/2733等不重新计算/不改动。候选自检PASS_WITH_NOTES，非Codex独立审核或Human验收。实际Git候选Tree、差异及远端结果另按真实Git对象核实，不在本次提交自身预写SHA。

| 编制注意事项 | 准确剩余责任 |
| --- | --- |
| P04-1-N01 | 本稿文件/数据逻辑候选完整，正式逐表设计、原任务及子运行实际活动引用/原槽/领取/终态接缝留P04-2及P04-4唯一DATABASE；不提前授权。文件系统实际不覆盖发布/同步、进程实际封闭、PG及备份/磁盘工程待验。 |
| P04-1-N02 | MK-17实际公开源能力/完成/覆盖/原内容续接、全程序资源与真实隔离未验；LAB-08/09只承接适用方向，完整生产验证/联合责任保留。P04-A01未确认，原整体任务及周期留存不变。 |

完成本批候选正常快进及完整远端回读后停止，等待Human认可；全部工程NOT_EXECUTED。

### 014原状态登记停点（历史，非当前授权）

| 项目 | 当时状态 |
| --- | --- |
| 本次授权及完成范围 | DOCS_ONLY；Human已正式认可MIG-5、REV-01/02六文件收口、六实验吸纳、INC-01/INC-N01两文件收口及相应自检/实际同步；历次固定审核与认可见[p03-review-fix](#p03-review-fix)、[p03-lab-absorption](#p03-lab-absorption)、[p03-lab-inc-fix](#p03-lab-inc-fix)。Human已认可最终定点独立复核PASS、ChatGPT实际交叉复核PASS及报告证据，正式确认P03设计阶段HUMAN_PASS，固定验收基线1a2cf311451255a9389472aedd1f15f31aded33e。按005/008认可验收状态同步前定点核查PASS_WITH_NOTES及36文件白名单，授权仅状态题注/共同文档状态段落、唯一[p03-human-pass](#p03-human-pass)记录、自检及实际正常快进回读。原全部业务正文、190功能2733验收、决议、安全合同、实验及技术待验保持；不含后阶段、Codex、代码、真实账户或实验室修改。 |
| 当前停点 | **P03设计阶段HUMAN_PASS，Human正式验收决定已成立，固定验收基线1a2cf311451255a9389472aedd1f15f31aded33e。本次只进行正式验收状态登记，实际登记提交及完整远端回读以Git对象为准；登记不移动原设计验收基线。V4尚未整体验收，P04/P05/P06均未启动，全部工程NOT_EXECUTED。** |
| 下一步 | **实际状态登记正常快进及完整远端回读完成后停止，等待Human认可本次同步成果及下一独立授权。P04 Backtest/Shadow完整设计、LAB-08/09承接及原模拟历史整体删除待议仍留相应授权；P05/P06联合及最终整体验收、Codex、代码和真实账户另授权，不自动启动。B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、J06-5-N02、E05-N04及全部原技术待验开放。不修改实验室或其它分支。** |

### P03 联合编制路线与 J01 成果

Human正式认可J00 PASS_WITH_NOTES（核心原合同核查及实际迁移前后539验收行、52 NOTE逐行一致，69场景64一致/5定向修订；R01～R09待验仅两处已确认命名/打印更新；P03接缝关键词初筛118项并重点语义核对，非539项独立设计证明；V类本次差集匹配11行，原V20责任映射保持）。无已确认新增设计阻断；不关闭任何工程待验。

| 组 | 联合范围 |
| --- | --- |
| J01 | 原事实、经济身份及可靠交付；J01-1～3及J01整体收口均已获Human认可 |
| J02 | 公共资金、独立运行经济、份额、容量及NAV |
| J03 | 完整经济、精确价格及原保护对应 |
| J04 | H进一步轻量化专项：A-01方案B、临时合同及映射、静态自检与同步已获Human整体认可；全部技术待验保持 |
| J05 | Portfolio公开经济输入及当前性；J05-1/2/3及整体五方法/97验收、自检及同步已获Human认可，原工程待验保持 |
| J06 | Trading接纳及真实执行；J06-1～5及整体9功能210验收、自检及同步已获Human认可，工程及J08实际获取接缝保持 |
| J07 | 止损接管与共同模拟模型；前置/J07-1～4及J07-2专项复核、整体5功能172验收联合收口均已获Human认可 |
| J08 | Account来源、核清与安全；前置8NOTE及五批路线、J08-1～5各成果及NOTE、J08-5 A-01实际接缝、Account11功能362验收整体临时收口及实际同步均已获Human认可 |
| J09 | REAL生命周期及遗留责任；编制前PASS_WITH_NOTES及8NOTE、P周期权威/T跨owner编排、五批路线、A-01～03方案A已获Human认可；J09-1成果/自检/实际同步及NOTE已获Human认可；J09-2定点前置、6NOTE及四文件授权已获确认，PF-41/TR-20/21及S实际接缝编制、自检/实际同步与NOTE已获Human认可；J09-3前置及6NOTE/五文件授权已确认，PF-42/43、TR-22/23及S最终参与完整编制、自检PASS_WITH_NOTES、实际同步及NOTE获Human认可；J09-4前置及6NOTE/A-01方案A/三文件授权已确认，TR-24/25、PF-44编制、自检PASS_WITH_NOTES、实际同步及NOTE获Human认可；J09-5前置及8NOTE/五文件授权已确认，TR-26/27、PF-45及S/A实际接缝完整编制、J09整体17功能400验收联合静态收口PASS_WITH_NOTES、实际同步及J09-5-N01～03/J09-N01～02均获Human正式认可 |
| J10 | 查询、页面及三模块联合收口；前置PASS_WITH_NOTES及J10-PRE-N01～08、六批候选路线已获Human认可；[J10-1 PF-46～49](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md)完整成果/NOTE/实际同步已获Human认可；[J10-2 TR-28～32](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md)及PF-44只读接缝完整成果/NOTE/实际同步及独立演示分支保护已获认可；[J10-3 AC-12～16](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-12)/[TR-33/34](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/ACCOUNT-BINDING.md)完整成果/NOTE/实际同步及C类组织已获认可；[J10-4 AC-17/18](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-17)/[AC-19](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-19)/[TR-35](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-35)/[PF-50](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-50)及原A/T/P接缝现有完整编制、独立联合复核/NOTE/实际同步与现有成果保护已获Human认可；[J10-5 AC-20](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-20)/[TR-36](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-36)及A/T/P/S接缝、B01方案A已独立确认，完整编制、自检PASS_WITH_NOTES、165项合成参考断言及实际同步回读/NOTE已获Human正式认可；[J10-6](#j10-6)三功能67验收五SSE、原ST-18兼容接缝、三模块完整目录及J10整体/P03临时稿联合静态收口PASS_WITH_NOTES完成，实际同步回读/61项独立补充参考断言及Human认可完成；J10/P03临时稿联合编制正式收口 |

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

J01-1实际完成[TR-01/02](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/FACTS.md#tr-01)与[PF-01](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-01)：真实成交根按稳定账户/环境/symbol/tradeId并核orderId，模拟按scope/原订单/合法观察；真实经济根跨归属不重立，来源/事实/经济目标/消费修订分离；正常原QSP请求与买入依据条件必填，BT保固定子运行配置不造应用快照，确证外部事实可无QSP关联，疑似漏单待核。逐项费用总/分项覆盖、未知/冲突/可靠后继及原币/历史估值区分。三内部功能、28项候选验收；0新增HTTP/SSE或公开Java组，不新增表、不单独发布事实或经济效果。J01-2必须定版T-PAGE/T-MERGE及同事务Portfolio待应用影响；J01-3定版T-ECON/ACK及原根差额；其余经济公式、H、N1、来源覆盖、结束及删除后续展开。

静态自检PASS_WITH_NOTES：三功能编号与28验收ID唯一、互引及原批准依据、正常/异常条件关系和原根保护核对；未运行Java/PG/真实来源/账户或故障测试。实际来源身份及费用覆盖、条件字段物理约束、跨周期安全删除及原子性仍D类。无新增A/B选择，原P03 H专项保持；P01/P02及R01～R10、原52 NOTE/69场景/539验收、V/X/B/N/SEC及UX/PERF/SEAM全留。J01-1批次已获Human认可（非P03正式验收或独立审核）。

J01-1-N01～03 Human已接受：真实来源ID/费项覆盖及后继待验；跨归属原根、物理条件约束及最小保留证据待设计/验证；归一定位不独立发布，J01-2须保证事实/待交/P影响同事务。

J01-2实际完成[AC-01](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-01)、[TR-03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/FACTS.md#tr-03)、[PF-02](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-02)：T-PAGE原观察/C/G/待交/影响及回执同提交；T-MERGE原事实/修订/待交/自身头与P自有影响登记同事务，登记失败整体不成；Account来源ACK仅准确可靠接收范围，旧ACK不清新pending，直接响应/流失败保原可能责任及缺口；P独立流/NAV经Account公开头和自身影响核查，不反向依赖Trading。新增候选公开组AccountSourceDeliveryApi四方法、PortfolioEconomicDeliveryApi一登记方法（累计本批2组5方法，J01-3再补经济应用），0 HTTP/SSE、不新增表或消息平台。原28验收行保持，新增31项；累计59项均NOT_EXECUTED。J01-3仍负责完整T-ECON、差额/掩码、消费回执及经济ACK；J08保实际读取预算/端点/账户比较/安全。静态自检PASS_WITH_NOTES；实际PG事务传播、故障/直接输入未存保护、来源覆盖与准确ACK证据待验。

J01-2后续三项注意：N01同库公开事务参与及失败/未知不可分裂须实测；N02来源页多目标/子范围完整接收及旧ACK/新pending须实际覆盖；N03直接输入未存、未知原根/责任转接及有证已应用ACK延迟的实际保护须验证。无新增A/B决议；全部原R01～R10、52NOTE/69场景/539验收、V/X/B/N/SEC、P03-N01～08、UX/PERF/SEAM、S03～S09及MIG待验保持。未启动J01-3/J02/H、Codex、正式迁移、P04或代码。
J01-2-N01～03 Human已接受，保同库事务传播/失败未知、多目标及准确ACK、直接输入未存与原责任转接的实际工程待验。

J01-3实际完成[PF-03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-03)、[PF-04](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-04)、[TR-04](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/FACTS.md#tr-04)：原根可靠目标与已应用值差额、knownMask/finalMask及准确消费依赖、原经济回执、T-ECON完整原子集合及未知恢复、无Fill流直接消费及来源ACK、经济运输ACK与业务pending分离。新增PortfolioEconomicDeliveryApi两方法applyEconomicFacts/readEconomicReceipt；J01累计2组7候选公开方法、9功能/91验收（原59验收行保持，新增32），0 HTTP/SSE，不新增表或通用平台。J01整体联合静态收口PASS_WITH_NOTES：AC-01 T-PAGE→TR-03 T-MERGE/PF-02同事务登记→PF-03 T-ECON→TR-04准确ACK；PF-04直接消费Account无Fill流。原根、条件字段、原修订、已证分量、可靠回执及未解影响连续；Account/Portfolio无反向依赖，模拟真实私有调用为0的设计要求保持。原经济三阶段及成本更正算例保留，工程未执行。

J01-3非阻断注意：N01实际精确差额/掩码/闭包及真实PG原子性和未知恢复仍待证，J02/J03必须细化全部目标公式和实际数据；N02准确接收范围与已应用/未解范围分离，PENDING_EVIDENCE的运输ACK仅在自身未解责任可靠承接时成立，实际崩溃/旧ACK/新修订须验证；N03跨周期原根/无Fill来源归属/合法流前锚及最小保留证据、纵向真实Fill→Portfolio→Strategy→Trading仍待J02/J03/J05/J09和工程证据。无新增A/B决议，不预选H。保全部R01～R10、52NOTE/69场景/539验收、V/X/B/N/SEC、P03-N01～08、UX/PERF/SEAM、S03～S09/MIG及所有原待验。J01不是P03正式验收，不自动启动J02。
### J02 编制路线及当前成果

Human正式认可J01-3、J01联合收口PASS_WITH_NOTES及实际同步（基线 `60bb624dde179ff8125098b40b228a70d031ee09`），接受J01-3-N01～03；原J01三批全部注意事项及工程待验保持。Human正式认可J02前置核查PASS_WITH_NOTES、以下四项非阻断注意事项及五组路线。核查实际阅读R10 B/C/D、固定V3 Portfolio及相关经济合同、J01/P02经济接缝，无必须先选A/B项；非整个P02重审或工程验证。

| 注意事项 | 保护 |
| --- | --- |
| J02-PRE-N01 | 未分配、可授权及原来源资格分离，归属/清理不丢限制 |
| J02-PRE-N02 | 一份预占、两层资格，有证占用并集不双扣/漏扣 |
| J02-PRE-N03 | 容量、firstFill、有效在途、logicalBuy VWAP、share W及唯一人工锁分别表达 |
| J02-PRE-N04 | J01原根差额、资金调整、NAV闭包及J02/J03/J05主定义分工 |

| 组 | 联合编制范围 |
| --- | --- |
| J02-1 | 公共资产及来源资格、公共BNB，已获Human认可 |
| J02-2 | 运行资金、实际授权/减少、原预占并集及两层资格，保NAV前锚及原子集合，已获Human认可 |
| J02-3 | 固定未来B、原预算、logicalBuy容量及迟到恢复，已获Human认可 |
| J02-4 | 份额、原真实数量、firstFill、VWAP/W、人工锁，已获Human认可 |
| J02-5 | 独立NAV、合法流、风险及统计、J02整体收口，已获Human认可 |

J02-1实际完成[PF-05～07](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#pf-05)：外部观察与经济已应用/归属/占用分离；公共基线不重复初始化、无Fill及原费用沿PF-03/04应用；资金来源类别及目标资格保留，待START非新初始化例外，混合来源缺证不任选；公共BNB原币/历史价值分离、独立NAV排除、真实费用及当前/历史价格按MK-20/21；旧周期原责任不重复、冻结成绩不改。新增3候选只读HTTP（J10核组合），0新增公开Java组/方法及表，不新增钱包、资金流平台或BNB额度。3功能29项验收，累计12功能120验收，均NOT_EXECUTED。J01全部91验收及正式正文不修改。

J02-1静态自检PASS_WITH_NOTES，保三项非阻断注意：J02-1-N01实际来源归属/混合来源可认领、来源资格跨周期及最小防重证据仍待实证；J02-1-N02可授权量依赖实际占用并集及两层资格、实际认领/释放与NAV前锚原子集合，J02-2/J02-5必须闭合，不以候选查询值放行；J02-1-N03公共BNB实际费及支付能力、价格来源与真实精度待验，J03/J06完成收费保护，J10核查询组合与提示，不预选H。无新增A/B决议。保R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM及全部原技术待验。未启动J02-2、Codex、正式迁移、P04或代码。

J02-1及J02-1-N01～03已获Human认可，实际来源/认领、占用并集/NAV前锚及BNB支付/价格待验继续保留。

J02-2实际完成[PF-08～10](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#pf-08)：独立实际现金本金/留存盈利/待分类与名义本金/真实资产分离；合法资金预览及确认、原AUTHORIZATION_FLOW、准确来源认领/释放、现金类别及NAV前锚/流效果/回执同事务，跨运行两独立操作；原预占唯一，实际同边界占用并集L+R−I+D（仅有证重叠I，D剔除已反映/重叠负担），公共与运行两层核、不双扣，本笔原占用有证映射及原责任释放，未证不猜。新增1只读GET、2本人POST候选HTTP，无新增Java组/方法或表；3功能38项验收，原29行保持，P03累计15功能158验收/6HTTP/2组7方法，均NOT_EXECUTED。完整NAV历史闭包留J02-5，固定B配置/容量留J02-3，完整双成本/费用/保护留J03，公开实际接纳留J05/J06；不提前实施不完整资金操作。

J02-2静态自检PASS_WITH_NOTES：J02-2-N01实际混合来源及占用重叠/独立负担映射、真实来源及两层资本并发仍须验证；J02-2-N02原授权/减少与精确NAV前锚及流效果同事务，J02-5须补齐历史更正闭包/风险及真实PG故障，缺能力不先实施半套资金；J02-2-N03原预占/本笔例外/真实消耗及关闭容量、原订单保护与公开执行须J02-3/J03/J05/J06闭合，实际来源/费用/未知恢复待验。无新增A/B选择，不新增R11或预选H；全部R01～R10、P01/P02、原52NOTE/69场景/539验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM、J01及J02前置注意事项保持。未启动J02-3、Codex、正式迁移、P04或代码。

J02-2及J02-2-N01～03已获Human认可；实际占用/来源映射及共享资本、合法NAV前锚/原子性、原预占/本笔例外及容量/真实执行工程责任全保留。

J02-3实际完成[PF-11～13](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/POSITION.md#pf-11)：未来B/target独立配置、原确认与修订、原创建值/旧B保持；纯配置不以NAV缺证/非正单独拒绝，必要自身证据仍核；SH已START调整、BT固定；原Candidate未接纳无占用，T-ACCEPT原请求/预占/唯一logicalBuy及冻结B/容量/回执同事务；实际责任集合去重，完整证据才关闭，迟到真实责任可3/2且不撤L3、不重占本笔，纯历史费值更正不无故重开，旧周期不归新容量。新增3候选HTTP（GET及本人预览/确认），不新增Java组/方法或表，不建永久槽/容量账/自动关闭平台。3功能34验收，累计18功能192验收/9HTTP/2组7方法，全部NOT_EXECUTED。CAPITAL已足够衔接，不修改。J02-4份额及原事实投影、J02-5独立NAV、J05/06公开接纳及真实执行后续闭合。

J02-3静态自检PASS_WITH_NOTES，保三项非阻断注意：J02-3-N01未来配置与未接纳候选/原接纳先后、原键/实际条件字段及PG唯一/事务故障须验证；原target=0合法性未取得明确原批准依据，正整数仅候选校验，正式定版前核原范围，若改变可选范围须Human确认；J02-3-N02容量依据须为实际完整责任集合或有证等价聚合，关闭/迟到恢复与原应用及影响同事务，真实来源/尾量/费用覆盖待验，J02-4/J03补齐；J02-3-N03已接纳本笔不重新申请容量但须核自身保护，3/2及跨周期旧根/原关闭证据、纵向实际调用与安全清理由J05/J06/J09及工程承接。无新增已确认A/B决议，target取值边界按上项保留，不预选H；全部R01～R10、P01/P02、52NOTE/69场景/539验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM及J01/J02所有待验保持。未启动J02-4、Codex、正式迁移、P04或代码。

J02-3及J02-3-N01～03 Human已认可；target=0原规则核对仍开放，正整数校验仅候选，不改变原可选范围。原容量关闭/迟到、PG及实际来源、接纳执行与旧根保护全保留。

J02-4实际完成[PF-14～16](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/POSITION.md#pf-14)：原share/Fill分配身份、真实净余量、曾建立epoch或开始卖出后独立到账、原买入/初始卖出依据不随当前应用、缺管理证据保真实资产/待核；firstFill实际原时点及窗口、logicalBuy VWAP与share W按实际毛数量不同集合精确派生、真实持仓与全部适用在途报价、原本笔去重；logicalBuy唯一人工锁及后续到账继承，锁/卖单占用及其他冻结独立，锁失效旧止损触发、解除不复活，真实经济/NAV继续。新增2候选本人POST，无新增公开Java组/方法或表，不建机会计数账/份额锁表/第二H权威。新增3功能35验收，原34项验收行保持；累计21功能227验收/11HTTP/2组7方法，均NOT_EXECUTED。J03双成本/费用/尾量/精确保护，J04 H专项，J05/J06实际公开份额/状态与接纳衔接，J09清理继续负责。PF-08～10及其他原文件不修改。

J02-4静态自检PASS_WITH_NOTES：J02-4-N01实际原分配/净量/管理阶段与原买入绑定、跨owner新share绑定/epoch及修订核验待证，缺行不猜未追踪，不新增P→S依赖或虚构写入口；J02-4-N02真实firstFill/VWAP/W、有效在途完整集合、精确精度及有界读取须实际验证，J05承接原公开输入、J03成本/量价；J02-4-N03人工锁可靠生效/失效代次、后续份额及ST-40/44冻结/触发衔接、原发送及故障原子性须验证，解锁不复活，J04不预选H。无新增已确认A/B决议，原target取值边界不关闭；全部R01～R10、P01/P02、52NOTE/69场景/539验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM及J01/J02全部待验保持。未启动J02-5、Codex、正式迁移、P04或代码。

J02-4及J02-4-N01～03 Human已认可；原份额/管理证据、跨owner绑定/epoch、精确事实及锁/冻结/触发/真实执行的待验保持。

J02-5实际完成[PF-17～19](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/RISK.md#pf-17)：R10独立实际权益、公共BNB排除、真实未反映负担、精确U/v/H_nav/DD及合法资金流，PF-09原子前锚与原认领/归属/流效果/回执同提交；历史更正按实际原观察/前序完整闭包，缺锚/非正停止可信派生而保事实，严格合法全清零规模按原正锚接续，风险锁存及本人准确恢复，保真实日统计不恢复四项限制。原同时间流/费两序夹具按R10用所属USDT费及合法本金流承接，公共BNB流不直接改变运行NAV。CAPITAL仅PF-09公式指向RISK唯一主定义及开放责任导航；原67验收行保持，POSITION与J01不改。新增3候选HTTP（1GET、2本人恢复POST）、无新增Java组/方法或表。新增3功能36验收，P03累计24功能263验收/14HTTP/2组7方法，均NOT_EXECUTED。

J02整体联合静态收口PASS_WITH_NOTES：PF-05～19十五功能、172项候选验收（29+38+34+35+36）、14候选HTTP、无新增公开Java组；三文件CAPITAL/POSITION/RISK；J01原根与影响→实际来源/分类/一份预占→原B/容量及份额/锁→真实独立NAV及流/风险闭合到功能设计边界。完整经济目标、公开实际状态/接纳、来源能力及物理数据仍由J03/J05～10与工程落实，不冒称整套可实施已定版。target=0原规则核对开放，正整数仅候选。J02-5-N01实际NAV/流前锚、原时序/价格、精确闭包及最小观察留存/性能待验，B-05不关闭；J02-5-N02回撤比较/锁存及本人恢复与实际新买资格、旧订单、控制及故障原子性待J05/06与工程，原风险参数配置范围不擅改；J02-5-N03统计原业务日/完整经济值及旧根安全保留、跨owner份额/锁和NAV当前性由J03/J05/J09/J10及工程补齐。无新增已确认A/B决议，不预选H。保全部R01～R10、P01/P02、52NOTE/69场景/539验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM及J01/J02全部原待验。J02非P03正式验收；不自动启动J03、Codex、正式迁移、P04或代码。

### J03 编制路线及当前成果

Human已正式认可J02-5及J02整体收口PASS_WITH_NOTES/实际同步（基线 `1e492a6de0a24a8b7c1fa78962b833a05a0f118b`）、J02-5-N01～03，J01/J02全部待验保留。Human已正式认可J03前置核查PASS_WITH_NOTES，接受六项非阻断注意事项及五组路线。原订单partial后更正保护对应按J03-5专项定点核查及Human已确认A-01方案A处理，见下方PF-32；原技术待验不关闭。target=0原规则核对继续开放。

| 注意事项 | 保护 |
| --- | --- |
| J03-PRE-N01 | 原费项身份/覆盖、实际资产向量、双成本及缺证按实际依赖 |
| J03-PRE-N02 | 精确原分配/实际消耗比例/逐Fill现金分类/完整闭包，复用J01一次应用 |
| J03-PRE-N03 | B/C/Q/q、尾量、实际净收益与预计P分离 |
| J03-PRE-N04 | 全部可信收费情景及混合/量化覆盖、最低价证明，未证不假设单调 |
| J03-PRE-N05 | FIXED T、TRAILING F、R05固定S与人工卖出保护分别适用 |
| J03-PRE-N06 | partial后原保护对应、可靠更正确证失效与UNKNOWN分离，必要Human确认，不扩大撤核 |

| 组 | 范围 |
| --- | --- |
| J03-1 | 真实费用、双成本及精确分配，已获Human认可 |
| J03-2 | 实际退出、现金分类/完整收益、逐Fill目标及更正闭包，已获Human认可 |
| J03-3 | 完整P、B/C/Q/q、尾量、有效阈值及全部可信收费情景/上界，已获Human认可 |
| J03-4 | 精确最低保护价、量化/最小性/filters及R05固定S，已获Human认可 |
| J03-5 | 原订单整体经济保护对应（A-01已确认）、J03联合收口，已获Human认可 |

J03-1实际完成[PF-20～22](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-20)：原root真实gross/fee带符号资产向量，TR-02总项/分项覆盖及目标转接一次应用，未知/异常费用照存；实际买入净量与cashCost/economicCost、MK-21逐实际费项历史价值及原币/现金分离；原有证固定分配、ExactRatio精确比例、实际离散单位及稳定ordinal最大余数、逐费项价值对应及守恒，原根可靠更正沿PF-03。新增3功能36验收，原44验收行保持，P03累计27功能299验收/14HTTP/2组7方法，全部NOT_EXECUTED。0新增HTTP/Java方法/表；FACTS保留原TR-02覆盖及事实权威，不重复建费用账或分配平台。J03-2补齐实际退出及完整闭包，J03-3/4预计收费与保护，J03-5原订单对应；J04不预选H。

J03-1静态自检PASS_WITH_NOTES，三项非阻断注意：J03-1-N01真实fee覆盖、总项/子项转接、异常费用及其它资产实际影响、PG原子性待验（B-01/N2/N3）；J03-1-N02逐费实际历史价/时序及可知证据、现金与完整成本掩码及后继闭包留J03-2/J04/J05及工程，B-03不关闭；J03-1-N03真实原分配权重/ordinal/记账单位、精确守恒及资源/故障待验，不以LOT step冒充fee单位。无新增A/B决议；保J03-5原保护对应及target=0原规则核对，不新增R11、不预选H。全部R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景/539验收、V/X/B/N/SEC、F05/E05、UX/PERF/SEAM及J01/J02原技术待验保持。未启动J03-2、Codex、正式迁移、P04或代码。

J03-1及J03-1-N01～03已获Human认可；真实费项/覆盖、历史价值/时序、原分配及精确单位、守恒/事务工程待验全部保持。

J03-2实际完成[PF-23～25](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-23)：实际退出消耗d=g+b、原有证前序Q及两成本精确比例/全结转、尾量/异常及独立分量；逐实际退出Fill及原份额分配的本金回收/留存盈利、完整实际净收益及待分类/业务日，不能整单净额复投；同原根可靠费用/成本/分配更正、实际后继闭包和各原目标差额/掩码，独立事实先行须同事务保未决，不能半闭包放行。原3阶段、现金分类更正、历史BNB成本3→5、实际混合费及精确1/3算例保持；增加净量10→9后两次退出的守恒夹具。CAPITAL PF-08仅将重复公式转为PF-23～25主定义引用，原67项验收行保持；ECONOMICS原80项验收行保持。新增3功能38验收，P03累计30功能337验收/14HTTP/2组7方法，均NOT_EXECUTED；无新增HTTP/Java方法或表，不建独立结算/更正账或平台。

J03-2静态自检PASS_WITH_NOTES，保三项非阻断注意：J03-2-N01真实原退出消耗/分配、原经济前序、精确成本及分类守恒/实际Fee覆盖仍待B-01/N2/N3及工程证明；J03-2-N02逐Fill及有证原份额分类、原已承诺/减少资金缺口、完整收益/业务日与真实NAV依赖闭包须验证，若实际多份额归属无法由原批准规则唯一确定不擅选；J03-2-N03完整后继闭包资源/最小安全留存、PG原子性/故障、旧新影响与ACK、真实纵向接缝及原保护/H适用性由J03-5/J04/J05/J06/J09及工程承接。原订单partial后保护对应仍待定点核查/必要Human确认，不选整单或剩余责任解释；target=0原规则核对开放。无新增已确认A/B决议，不新增R11、不预选H。全部R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM及J01/J02/J03原技术待验保持。未启动J03-3、Codex、正式迁移、P04或代码。

J03-2及J03-2-N01～03已获Human认可；真实退出/成本分类及后继闭包、资金缺口/NAV、实际多份额归属若原规则不唯一的必要Human责任及全部工程待验保留。

J03-3实际完成[PF-26～28](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-26)：完整B/C/Q/q及真实尾量，step候选与实际全量合法/占用资格分开，P_s=q×p−u_s−V_s−C、P=min及P/C，实际净收益独立；非空全部可信可达收费族/混合/量化联合上界，实际可证计费粒度及有限范围，不猜Fill数/LOT step或互斥费用相加，BNB普通回退及支付独立、MK-18/19/20/21用途和自然到期、模拟固定ceil单位/费率；T/A/F/D/r/L精确一次规范化/有效值及统一ExitQuote，FIXED T/TRAILING F/STOP_PLAN −L用途分离，原decimal-r01一次适用投影与最终精确保护、H01固定S保持。3功能40验收，原118行保持；P03累计33功能377验收/14HTTP/2组7已编制候选公开Java方法；本批仅细化P02既有quoteExit内部数学及原类型，原五项公开输入由J05统一编制计数，不新增第六方法/组、HTTP或表。采用有证有限收费族压缩和条件量化上界而非未来Fill组合平台，不虚构来源能力；精确最低价及S留J03-4，旧原单对应留J03-5，H专项留J04，J05/J06/J08实际公开输入/接纳/源能力后续。

J03-3静态自检PASS_WITH_NOTES：J03-3-N01真实全部收费情景/混合、费单位/量化粒度/有限上界及实际支付/BNB来源与真实价格依赖待B-01/B-03、J03-4/J06/J08及工程；条件A+K×h等上界只有真实K/规则可证才适用，不假定LOT step或实际单调。J03-3-N02完整C/q/尾量及合法观察与执行资格、费用变更/自然到期和原本笔依赖的纵向实际验证待J03-4/J05/J06，原实际订单不静默改。J03-3-N03阈值规范化、ExactRatio/decimal-r01投影及最终精确比较、原五公开方法/共用计算代码及H兼容/原保护对应由J03-4/5、J04/J05及工程落实；不得由投影通过代替实际保护。无新增已确认A/B决议，target=0及原订单partial后保护对应定点核查/必要Human确认保持，不新增R11、不预选H。保全部R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、V/X/B/N/SEC、F05/E05、UX/PERF/SEAM及J01/J02/J03原技术待验。未启动J03-4、Codex、正式迁移、P04或代码。

J03-3及J03-3-N01～03已获Human认可；实际收费覆盖/量化/支付、完整C/q与观察/执行及精确阈值/投影、公开调用、H/原保护全部待验保持。

J03-4实际完成[PF-29～31](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-29)：复用原solvePrice及固定完整P/fee上界，实际价格网格/开闭域、必要非负费用下界、可证仿射交集/单调快速路径及默认低价有界枚举/区间排除，只有完整较低前缀排除且最终全情景精确通过才给最低tick，未知/资源截断与完整域无解区分。非单调夹具最低100、100.01失败、100.10又通过，禁止只验前tick；PROFIT_FLOOR静态合法域候选组织及最终bid取高后全情景/filters重核，最终失败不另自动追价/低价回退。STOP_PLAN先经济/价格精度最低S再核其它静态filters，不为minNotional抬S，H01固定价及当前支付/来源保护，原触发/接管及原订单边界保持；98.10/−19.981算例。候选单次4096情景/区间证明工作单位及实际共享资源/截止/精确算术上限，非产品价格上限或实测值；预算不足不返回假最低价/无解。无新增HTTP/Java方法/表，不建求解/止损计划平台，不重复Strategy/Trading公式。3功能38验收，原158验收行保持，P03累计36功能415验收/14HTTP/2组7已编制候选方法；既有P02五项经济输入留J05统一编制计数。全部NOT_EXECUTED。

J03-4静态自检PASS_WITH_NOTES：J03-4-N01真实tick网格/边界、费规则/上界函数及全域最小性、非单调/量化、精确算术及有界性能待工程，4096仅候选资源初值、实际真实域不足不声称无解，B-01/B-03不关闭；J03-4-N02止盈静态合法域/实际bid、最终全部收费/filters/支付及原固定请求、当前性/N1执行纵向由J05/J06/J08实证，盘口独立有效性仍待验；J03-4-N03固定S静态后验校验、H01普通变价与真实实变/缺证区分、H02触发/接管、原保护对应由J03-5/J04/J05/J06/J07/P04及实际工程承接。原订单partial后保护对应仍须定点核原规则及必要Human确认，不选择整单/剩余责任解释；target=0原规则核对开放。无新增已确认A/B决议，不新增R11、不预选H。保全部R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、V/X/B/N/SEC、F05/E05、UX/PERF/SEAM及全部J01/J02/J03原技术待验。未启动J03-5、Codex、正式迁移、P04或代码。

J03-4及J03-4-N01～03已获Human认可；真实求解/资源、bid/filters/支付、H01/H02及实际执行/接管全部待验保持。

**J03-5 A-01 HUMAN_CONFIRMED（方案A）**：本专项只读定点核查原V2历史、固定V3 Trading §2.3/ORDER-ECONOMICS、R05/R09/R10及P02、J01～J03已编制合同，原规则不足以唯一确定partial后原保护数学对应。Human正式选原订单整体经济保护，并授权仅PF-32及J03联合收口。冻结原M0（原T_eff/F_eff或−L）及原固定量价，R_done（同一原订单经可靠更正后实际已实现完整净收益）+min_s(qr×p0−u_r,s−V_r,s−Cr)核原目标，Cr含原真实尾量成本；允许同一原单已实现超额盈利弥补剩余贡献不足，亦纳入可靠更正的已实现损失。不使用其它订单收益、不重算M0，不选剩余独立保护/分摊目标方案B。独立数量保护、H01普通估值例外、可靠更正确证失效与UNKNOWN、独立安全撤核/R05接管/本人单撤及E05边界保持。不新增R11、不选择H方案；实际工程待验不关闭。

J03-5实际完成[PF-32](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-32)：准确原保护范围/订单/真实已成交及未成交名义余量、完整剩余成本/尾量，全部可信剩余收费情景及原口径可比证据、实际更正归因、精确整单核查，数量保护独立；普通partial/行情/估值/切版不授撤核、缺证不当失效，原独立安全撤核仅准确原单，复用原取消能力及N1/N2/N3，原未知/撤中Fill/占用/H冻结/安全清理保持，已结束REAL不新增出口。无新增HTTP/Java方法/表/监控或订单利润账。新增1功能16验收，原196验收行保持；J03五批13功能168验收（36+38+40+38+16），P03累计37功能431验收/14HTTP/2组7已编制候选公开Java方法，既有P02五项经济输入留J05统一编制，均NOT_EXECUTED。

J03整体联合静态自检PASS_WITH_NOTES：PF-20～32完整覆盖实际费用/分配/双成本、逐Fill实际结算/现金分类/更正闭包、预计完整P/尾量/收费情景/精确阈值、最低合法价与固定S、已确认原订单整体保护；J01唯一事实/原经济应用与J02资金/份额/NAV保持，P02现有经济调用及R05/R09边界不改。J03-5-N01实际原订单范围、真实已成交/准确未成交、尾量及独立数量保护、完整更正和可比收费上界/归因及H01例外待B-01/B-03/N2/N3及实际验证；J03-5-N02原保护证据/当前性及独立安全撤核与真实取消原键、客观禁写、撤中成交、未知及释放由J05/J06/J07/J08及工程承接，不建第二取消机制；J03-5-N03精确最小性/资源、H兼容、实际公开输入及安全留存/清理由J04/J05/J09/J10/P04与工程落实。A-01产品取舍已确认但R09 NOTE-02及全部原技术待验不关闭，target=0原规则核对仍开放；保R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、V/X/B/N/SEC、F05/E05、UX/PERF/SEAM、J01/J02/J03原待验。J03未正式迁移/独立审核；Human已正式认可J03-5及整体联合收口PASS_WITH_NOTES、实际远端同步（ca52465f1c24255974e6407f2d6e2d9837705e65），接受J03-5-N01～03，全部原待验保留。此认可发生在J03-5提交后，由本次获准J04同步补齐，不重复J03编制或验收。

<a id="j04-tracking"></a>

### J04 H 进一步轻量化专项

**J04 A-01 HUMAN_CONFIRMED（方案B）**：保持日常H激活、推进、冻结、恢复及兼容TRAILING参数切换；仅在真实经济基准实质变化或可靠更正确切影响原追踪依据且相关原责任可靠核清后，结束旧阶段，有实际余量的TRAILING按新可信basis建立未激活、无H的新trackingEpoch，由随后合法正式观察达到有效A才激活。完全退出结束阶段。取消共同正仿射、a/b及历史峰值转换证明，不从当前P、预览或历史峰值播种。普通行情、BNB正常波动、重启、暂停、解锁、零成交撤单、普通修订变化或无实变不重置；仅缺证、状态损坏/影响或责任未知保旧证据及限制。未结卖单继续冻结，不逐Fill建阶段；兼容TRAILING参数改绑保原激活/H，原FIXED↔TRAILING合法阶段切换保持。新阶段不解人工锁、卖占用、控制、恢复或其他独立限制，不改变share/logicalBuy、原B、买入快照、实际成本/容量或恢复归并资格。不改变PF-32原订单整体保护、R05固定S/H01/H02、NAV/H_nav。不新增手工重置按钮、独立表、线程、任务队列、公开接口或恢复平台。Human接受实变后可能错过原H退出机会。准确临时合同与正式落点见[H-TRACKING](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/H-TRACKING.md#j04-a01)，不新增R11；本次未修改PENDING及已验收正文，临时确认仅在明确授权变化范围供后续编制承接。

Human正式认可J04前置PASS_WITH_NOTES及J04-PRE-N01（真实实变/无实变/UNKNOWN）、N02（阶段恰一次及独立冻结/跨owner保护）、N03（定向替换及历史/证据保护）、两文件白名单及正式定向衔接路线。前置实际取得27份V4 Markdown文本并重点核H相关内容，不等于逐项重审970验收。

本次实际完成[唯一临时合同与数据/事务](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/H-TRACKING.md#reliable-stage)、[ST-41十二项逐项及关联验收映射](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/H-TRACKING.md#verification)、[后续正式落点](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/H-TRACKING.md#migration)。保既有state/原事务/关键事件/原回执及跨owner唯一权威，未激活epoch亦有可证阶段basis，实际迁移评估移除专用conversion_basis（必要历史先保）。无独立新接口、表、功能或验收计数；原正式539项及P03 431项原行和六份P03既有稿保持。静态自检PASS_WITH_NOTES：ST-41十二项完整映射，50个显式原验收ID实际核存在，关联范围/原V/X、NOTE/场景责任保留；未执行工程。J04-N01～03为非阻断待验（真实basis/影响/精度、PG/恰一次/跨owner/未知、正式迁移与留存/资源/三用途），详见[本批开放责任](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/H-TRACKING.md#closure)，Human已正式认可（实际同步基线 d82be9a4794087828092edffd1e2792a6090439d），不关闭B/N、R07 NOTE-01剩余责任或R09 NOTE-02等。J05核原公开经济输入/当前性、J06～10及P04各保原责任，targetCapacity=0仍开放；不自动启动。

<a id="j05-decision-input"></a>

### J05 Portfolio 公开经济输入及当前性

Human正式认可J05编制前完整核查PASS_WITH_NOTES及以下六项编制注意事项、三个实际批次安排；前置核对原五方法与J01～J04合同、跨owner当前性及实际计数，非工程或全部原验收独立复核。不新增A/B已确认项、R11或第六个经济输入方法。

| 注意事项 | 本轮认可范围 |
| --- | --- |
| J05-PRE-N01 | 原五方法职责/唯一权威、真实scope/条件字段及完整对象、已证空集合与UNKNOWN区别 |
| J05-PRE-N02 | 轮初本金、完整旧份额、机会事实、容量及两层资格，按需、有界一致读取，不截断 |
| J05-PRE-N03 | 原责任/份额管理证据、T-PAGE/T-MERGE/T-ECON无空窗、允许依赖方向 |
| J05-PRE-N04 | 复用PF-26～31纯计算，完整费用、精确保护、真实观察/假设价格及资源边界 |
| J05-PRE-N05 | J04新阶段、PF-32原整单及R05 H01/H02，普通波动/缺证不错误重置或撤核 |
| J05-PRE-N06 | 当前性、原本笔预占例外、资源全序及未知恢复；J06/07/08实际调用及工程待验不关闭 |

| 批次 | 完整编制范围 | 状态 |
| --- | --- | --- |
| J05-1 | PF-33～34 readRoundBasis/readApplicationBasis；共用经济事实、原责任、J04证据、完整对象及有界一致读取 | 已获Human认可 |
| J05-2 | PF-35～36 quoteExit/solvePrice；复用PF-26～31，精确公开输入输出与用途/保护/资源 | 已获Human认可 |
| J05-3 | PF-37 verifyCurrent；实际依赖/原本笔例外/事务与J05整体联合收口 | 已获Human认可（含J05整体） |

J05-1已获Human认可（实际同步 b305fe3d11b7c2469ea1987a8856fa4118af7f72），实际成果：[共用读取合同](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#read-contract)、[原责任证据](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#responsibility-basis)、[J04与PF-32接缝](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#tracking-evidence)、[PF-33](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#pf-33)、[PF-34](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#pf-34)。正式轮全成员含受限对象，按实际需求分量；既有方法内成员预读/补读同可证截面，批量读取候选128键/批非持仓上限；真实空/部分/UNKNOWN/整体不可证区分。资金/机会/容量及本笔映射复用原定义，按原责任/实际范围读，普通读业务写/联网/预占/恢复/发撤0。原应用仅准确选择，基础签名不新增目标参数，确需独有字段沿同一readRoundBasis实际应用补充分量及Market固定证据，不扫未选份额。Trading原责任由既有接纳、交付及Portfolio自有影响/经济投影可靠衔接，PF-14原管理证据由允许方向提供；Portfolio不读S/T私表或维护第二H/订单状态。J04阶段由Strategy判断；PF-32原保护与新份额P分开，实际公开纯计算见下方J05-2，verifyCurrent见下方J05-3，实际接纳/执行/撤核/来源仍J06～08承担。

J05-1当批仅两文件，2功能35验收（PF-33 20项、PF-34 15项），P03累计39功能466验收/14候选HTTP/3组9已编制候选Java方法；原一组五方法中本批实际展开2项，余3项不冒称已编制。自检PASS_WITH_NOTES，详见[本批开放责任](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#closure)：J05-1-N01真实一致截面/覆盖/批读/聚合/资源，N02原责任投影、影响无空窗、管理证据/初始绑定与阶段事务，N03 PF-32原保护调用、R05条件性替换、实际价格/费用来源及后续方法/执行接缝。以上为非阻断工程及后续编制待验，Human已正式认可J05-1整体、自检PASS_WITH_NOTES、实际远端同步及J05-1-N01～03；原B/N、R09 NOTE-02、J04-N01～03等全部保持，targetCapacity=0原规则核对继续开放。

J05-2已获Human认可（实际同步 9ae2a60bb867f548da2e44c3af53567f2b4bc5b3），实际完成[共用纯计算合同](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#pure-calculation)、[PF-35](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#pf-35)、[PF-36](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#pf-36)。直接复用PF-26～31、PF-28有效目标精确派生及PF-29原最低性算法，无第二经济内核。原签名内区分实际FORMAL_OBSERVATION/EXECUTION_REFERENCE、真实固定价FIXED_PRICE_CHECK及内部SOLVER_EVALUATION；有证固定价且不依赖独立行情参考的数学路径条件空reference，必保准确固定价来源/原身份/推导，不伪造Market PriceEvidence，不减少实际时效或执行保护。PF-28唯一派生逻辑候选复用Portfolio导出不可变值类型（C类代码组织，实际依赖待验）；不新增第六方法。原B/C/Q/q、尾量、全部费用情景、精确值/投影及实际量价独立；PROFIT_FLOOR合法静态域与STOP_PLAN经济最低价后验静态检查区别，取高后精确复核、固定S/H01/H02及PF-32原整单/独立数量保护均保持。PF-29原4096工作单位初值及真实资源预算不绕过，门外纯计算、门内实际短核。verifyCurrent及设计级调用衔接见下方J05-3；实际最终锁核、真实执行/取消、PF-32实际调用与来源仍由J06～08及工程闭合。

J05-2当批仅两文件，2功能34验收（PF-35 16项、PF-36 18项），原PF-33～34完整正文及35验收逐字一致；P03累计41功能500验收/14候选HTTP/3组11已编制候选公开Java方法，原五方法余verifyCurrent一项。静态自检PASS_WITH_NOTES，47处本稿相对链接及174（J05-1历史）/147（J05-2本批）次V/X引用编号范围核查无异常；非单调最低100、100.01不满足和固定S98.10/静态minNotional990反例以精确算术静态核对，非工程通过。新[J05-2-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#closure)分别保真实价格类型/固定价来源/精确派生与Java边界、真实收费/价格域/最低性/资源、固定S/原整单保护及实际纵向调用和最终当前性等技术待验，Human已正式认可J05-2整体、自检PASS_WITH_NOTES、实际远端同步及J05-2-N01～03。原J05-1及全部原技术待验保持，targetCapacity=0仍开放。

J05-3及J05整体已获Human认可（实际同步 296bdac21ef0915069b969e614610e76953937d2），实际完成[PF-37 verifyCurrent](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#pf-37)、[原本笔例外](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#own-reservation)、[原保护接缝](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#protection-currentness)、[共同短门及未知](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#current-transaction)和[J05整体联合收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#joint-closure)。核准确实际动作、完整成员/选择及资源、原来源/经济/费用/占用/容量/真实事实与影响，T-PAGE/T-MERGE/T-ECON无空窗、实际适用头及自然到期；CURRENT仅证本次原经济依据与真实限制仍适用，不是统一交易许可，不将局部UNKNOWN门内降格或部分提交。仅已可靠接纳、真实原映射且唯一实际必要变化为本笔预占时适用ownReservationIncluded，不重复扣款/容量、不忽略其他变化；真实3/2保原责任、原机会/资金/当前性等仍核。按SYSTEM全序门外准备、门内短核、原owner合取及原事务/实际出口，诊断/旧CURRENT不能跨锁作许可，未知查原排他/新RC/封迟到，不由核查恢复写或重领。J04新阶段及原独立冻结、固定S/H01/H02、PF-32同原整单/独立数量、R05接管和本人单撤独立保持。PF-32按既有PF-33 ACTION_RECHECK的明确原责任需求，Portfolio门外显式用原内部整单内核派生ProtectionAssessment及实际依赖，PF-37只核已准备证据，Trading另核原授权/事实；该C类只读投影组织不新增第六方法或写入口，实际可靠调用与执行仍J06/07/08及工程，若证据不足限制原路径并报告，不以普通quote/solve代整单或增接口绕过。

J05-3及J05整体联合静态自检PASS_WITH_NOTES：本批PF-37 28项；J05-1/2完整PF-33～36正文及69项验收逐字保留，J05五项原签名全部匹配、5功能97验收。P03累计42功能528验收/14候选HTTP/3组12已编制候选公开Java方法，原431验收与P02 539验收不改，全部NOT_EXECUTED。63处本稿相对链接、158次本批V/X引用编号范围及7个联合映射原验收ID实际核对；本笔资源并集/剩余量算例静态核算，不是工程验证。新[J05-3-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/DECISION-INPUT.md#closure)分别保实际依赖/无空窗/短门与未知、原本笔/容量/两层资金/管理历史及资源、PF-32原保护投影/固定S/取消和实际来源/调用及后续留存/模拟责任；Human已正式认可J05-3及J05整体联合收口、自检PASS_WITH_NOTES、实际远端同步及J05-3-N01～03。原J05-1/2-N01～03已获认可且全部待验保持，R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景、J01～J04及UX/PERF/SEAM/OPT/B/N/V/X原责任不关闭，targetCapacity=0仍开放。不新增R11、不修改PENDING；不自动启动J06、Codex、正式迁移、P04或代码。

<a id="j06-execution"></a>

### J06 Trading 接纳及真实执行

Human正式认可J06编制前完整核查PASS_WITH_NOTES、八项注意事项及五批路线。前置实际取得29份V4文本、针对相关原合同/接缝核查并对照固定批准V3，实际计数P02 539/P03 528验收、P03 42功能；非全部1067项重新独立审核或工程验证。不新增A/B待选或R11。原V3单活动REAL按R10改为每symbol独立活动周期但全程序唯一真实写出口，R03取消STOP/ONLY_NEW专属自动撤单；原N1四防线、人工及独立安全撤核和R05各自授权保持。

| 编制注意事项 | 继承范围 |
| --- | --- |
| J06-PRE-N01 | 原意图/请求/clientOrderId/操作/回执唯一，发送知识与订单状态分离 |
| J06-PRE-N02 | Portfolio最小公开事务参与、T-ACCEPT原子、唯一预占/容量及原轮初 |
| J06-PRE-N03 | 原五项经济输入、完整费用/量价、filters/STP、固定S及原保护 |
| J06-PRE-N04 | N1四防线与多交易对全程序唯一真实出口，OS排他及Claim/Permit不减 |
| J06-PRE-N05 | Claim明确成功、同一原调用、最终门/H及来源预算，客户端/代理不自动重送 |
| J06-PRE-N06 | 原请求/Claim/发送未知、迟到封闭、未用责任可靠释放、重启不补发 |
| J06-PRE-N07 | 人工/安全撤核/R05各自授权、PF-32实际调用，不恢复STOP/ONLY_NEW |
| J06-PRE-N08 | 真实来源/权限/时钟/限流、事务/故障及三用途隔离待验，J07～10/P04责任保持 |

| 批次 | 完整编制范围 | 状态 |
| --- | --- | --- |
| J06-1 | TR-05原意图/原请求/T-ACCEPT及PF-38 Portfolio最小事务参与 | 已获Human认可 |
| J06-2 | TR-06～07 自动买入及自动退出实际量价/固定S | 已获Human认可 |
| J06-3 | TR-08～09 N1唯一真实出口、OS锁/Claim/Permit/H、适配与T-RECEIPT | 已获Human认可 |
| J06-4 | TR-10～11 人工卖出、准确单张取消、独立安全撤核/PF-32及共用取消 | 已获Human认可 |
| J06-5 | TR-12 原责任关闭、确定未用释放、原请求核查/未知恢复及J06联合收口 | 已获Human认可（含J06整体） |

J06-1已获Human认可（实际同步 7b324f9bd74b407036d134c4cc9f226bf4dca819），实际完成[TR-05](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-05)原身份/固定原业务正文及回执、[各owner调用](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#acceptance-owners)、[T-ACCEPT原事务](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#acceptance-transaction)、[原接纳未知](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#acceptance-recovery)，以及CAPITAL[PF-38](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#pf-38)最小公开写参与。原AcceptanceKey按scope及原Candidate或本人原操作恰一，真实原来源同内容查原可靠结果；并发临时拟价不造第二意图，已固定请求不得改价/换ID。原clientOrderId不可复用、原业务正文及签名材料分离，物理分配/外部格式/安全清理待验。Trading组织外层T-ACCEPT、核Strategy/Account/Market/自身真实资格并用原PF-33～37；PortfolioOrderAcceptanceApi.reserveForAcceptance一组一方法只参加同库原事务，PF-38复用PF-10/12/13，真实外层/前序资源必证、不独立提交或REQUIRES_NEW。原intent/request、唯一预占、适用logicalBuy/冻结B/容量、P真实责任/影响、原回执全成全败；PF-38暂定结果不发布成功或授发送，卖占用可靠即限制旧H依据，不P写Strategy状态。真实两层资格、轮初B、原机会/容量、原本笔及3/2保护保持；相关变化退出重取；未知查原排他、新RC及封迟到，重启不补发，不建任意releaseReservation。原真实N1/量价/人工/取消及关闭细节仍后续批，实际交易、模拟及工程不提前执行。

J06-1当批三文件，2功能38验收（TR-05 20项、PF-38 18项），P03累计44功能566验收/14候选HTTP/4组13已编制候选公开Java方法；新增一组一方法是原T-ACCEPT写参与而非第六经济输入，原PF-05～10完整正文及67验收逐字保持，原528验收不改，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES，34处本批相对链接/192次V/X编号范围/原占用并集、释放及剩余量算例实际核对，非工程通过。新[J06-1-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure)分别保原身份/物理不可复用/事务与未知、PF-38真实事务/资源/两层/容量及即时影响、实际量价/来源/人工/取消/N1及后续闭包；Human已正式认可J06-1整体、自检PASS_WITH_NOTES、实际同步及J06-1-N01～03。原J01～J05及R01～R10、52NOTE/69场景/P02 539验收、B/N/V/X/SEC、E05/F05、UX/PERF/SEAM/OPT及全部技术待验保持；targetCapacity=0继续开放。

J06-2已获Human认可（实际同步 c45fdc88e24b147b0a6a0bf80b05a1260abfeb58），实际完成[共用自动订单实际保护](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#execution-basis)、[TR-06](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-06)及[TR-07](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-07)，只组织实际量价、授权及依赖，不重写PF-26～31/PF-33～37或Strategy六机会/H/止损算法。原买IOC按实际ask向下tick、毛数量按B/p向下step，名义N≤B而T-ACCEPT仍完整预占B，实际买入价格机会仍真实ask而非对齐后p；不为filters改价/缩量，不另设USDT常规买费或BNB硬预占。自动止盈按原完整q/完整C含尾量、T_eff或F_eff及原最低价，与真实bid取高再ceilGrid，PF-35固定价全情景精确重核，不因价高假定保护通过；STOP_LOSS原固定S/全量q，不取bid、不因普通估值超L重价/单独拒绝，H02适用触发与Candidate时效分开。实际费用/原币支付、静态动态filters、账户/反向单/STP及两层资源须各自有证；有证支持EXPIRE_TAKER不担保未来maker行为，不试单/试撤。TR-05/PF-38唯一接纳/预占后原量价及授权不改，只核当前必需证据、原本笔/容量、固定价保护；门外准备、门内原全序短核，N1出口仍J06-3。原生效GTC不因普通变价/partial/切版/候选过期自动撤改；PF-32原整单、R05接管、本人单撤及原关闭保持独立后续责任。

J06-2当批两文件，2功能42验收（TR-06 18项、TR-07 24项），P03累计46功能608验收/14候选HTTP/4组13已编制候选公开Java方法，原TR-05完整正文及20验收逐字保护，原566验收不改，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES：43处EXECUTION相对链接、196次本批V/X编号范围，精确整数算例核买入B1000/ask100.037/tick0.01/step0.001得p100.03、n9.997、N999.99991仍预占完整B；PF-29非单调最低100、100.01失败；PF-31固定S98.10、minNotional990不抬S，非工程通过。新[J06-2-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure)分别保真实报价/网格/filters/STP/账户及机会、完整费用/精确保护/固定S与阶段、原接纳/N1/原本笔/未知及实际取消与关闭；Human已正式认可J06-2整体、自检PASS_WITH_NOTES、实际同步及J06-2-N01～03。J06-1-N01～03已获认可仍全部待验，原全部R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、J01～J05及UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05技术责任保持；targetCapacity=0仍开放。

J06-3已获Human认可（实际同步 c5f29398a4b4612ce8ac263fc8a03de96103d514），实际完成[N1共同边界](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#n1-boundary)、[TR-08](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-08)、[同一调用T-CLAIM/H](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#n1-claim-h)、[TR-09](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-09)、[真实预算](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#write-budget)、[发送知识](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#send-knowledge)及[T-RECEIPT](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#t-receipt)。保持同机固定数据目录real-egress.lock终生排他、全程序公平REAL_WRITE_INTERLOCK及原资源全序、持久唯一Claim、同一明确COMMIT成功原调用不可重建/不可序列化Permit四防线；多symbol不拆出口，旧进程暂停/DB断连/线程取消不夺锁。原T-CLAIM只唯一插入，实际必要责任影响沿PF-02同事务保护；明确成功原调用才创建Permit，查询发现已成/未知/重启均不授。DB写锁释放但共同门连续至H或退出，适配器CAS消费后再核实际依赖、时间、权限/原固定内容、来源预算及实际不可撤回交接；H不是签名/Claim/布尔值入队/HTTP结果。候选FileChannel/私有对象/单次传输直接交接为C类组织，实际OS/PG/Java/客户端H原语及时间线性化仍待工程，未证禁止真实写。H后一次有界网络尝试，不重签/重领/换键，固定可信HTTPS/TLS/原账户、原签名时钟政策及共享真实预算，门→limiter、冷启动零可用、429/418收紧，关闭并实测客户端/代理所有应用层自动重送；无真实账户或适配能力验证。取消沿同一出口，三类原授权独立，不恢复STOP/ONLY_NEW或第二出口。

T-RECEIPT为TR-03 T-MERGE原直接响应/结局来源特化，同事务真实发送知识、原事实/待交及PF-02自有影响/原回执，登记失败整体不成；HTTP成功不等经济应用或核清。原四发送知识与订单状态/费用/经济/账户分开，H后DNS/5xx/超时、一次查无或预算耗尽不证未受理；可靠未交接须封迟到路径，Claim提交未知、新RC查原键、原事实重交付不等交易重送。普通重启已接纳无Claim不补发，灾后禁发撤，真实晚响应照归原根。J06-4/5及J07～10、P04/P05分别保实际取消、原责任关闭/确定未用释放、真实来源、生命周期及安全留存；不以本批文档宣称真实执行已验证。

J06-3当批两文件，2功能46验收（TR-08 22项、TR-09 24项），P03累计48功能654验收/14候选HTTP/4组13已编制候选公开Java方法；原TR-05～07正文及62验收逐字保持，原608验收不改，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES：58处EXECUTION相对链接、211次本批V/X编号范围核查；原N1边界及真实发送/未知/事实交付为静态合同核查而非真实OS/多进程/传输故障实测。新[J06-3-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure)分别保终生OS排他/唯一Claim/Permit及H真实原语与短门、实际适配/签名/共享预算及客户端代理禁重送、Claim必要影响与T-RECEIPT/未知/原取消关闭及留存，Human已正式认可J06-3整体、自检PASS_WITH_NOTES、实际同步及J06-3-N01～03。J06-1/2原6项NOTE、J01～J05、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及全部原技术待验保持；targetCapacity=0仍开放。

J06-4已获Human认可（实际同步 c64121975001fb8d041f5c4c0e9d136f206b44a8），实际完成[人工操作共用合同](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#manual-operation)、[TR-10](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-10)、[低价提醒](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#manual-warning)、[人工冲突](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#manual-conflict)、[TR-11](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-11)、[三类取消授权](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#cancel-authorities)、[PF-32实际调用](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#pf32-safety-cancel)及[原取消事务](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#cancel-transaction)。四个候选HTTP只用于原本人卖出和准确单张取消各自预览/确认，POST真实同源/CSRF/会话/归属、原确认与revision、同键回执及未知保护；预览不预占/持久写/联网/发撤，不持锁跨用户交互。本人原合法经济已核份额、部分或全部明确量价LIMIT GTC、允许亏损，不套自动T/F/H/−L或另建容量；原真实选择/分配及费用、量价/filters/STP、两层资源、实际身份和客观禁写仍核。theta本人可配置、人类百分数建议初值5；C类最小组织为本次表单明确输入及确认绑定，无独立设置平台；R=100/theta=5、L95.01/95/94.99分别不提醒/提醒/提醒，等号提醒，只有提醒参考缺证且其余实际保护齐全及本人本次专门确认才继续；无永久忽略或自动改价。原人工优先只对可靠未交接/封旧路径的冲突原责任，有效自动单须本人另行准确单撤；撤中真实Fill/费用/经济闭包后重预览确认，不静默缩量。PF-38唯一原卖占用及即时影响、N1原固定请求保持。

三类原取消（本人单撤、PF-32独立安全撤核、R05接管）授权独立、同一准确目标排他与唯一未决原CancelOperation，原登记/回执及必要P影响同事务，复用TR-08/09唯一Claim/Permit/H及T-RECEIPT，不新预占或改单。PF-32严格J03-5 A-01方案A，Trading经既有PF-33 ACTION_RECHECK显式原责任需求取得同原单ProtectionAssessment、原冻结M0与p0/q0、准确qr、R_done/Cr及实际余收费/可比归因和独立数量证据，PF-37核最终适用性；整单达标不掩盖确证数量失效，UNKNOWN非确证，H01普通估值/正常partial不触发新撤核。PF-32无需新Candidate/替换可行性或逐单新审批；R05额外实际触发、同share原止盈、条件性替换及自动卖控制/H02，实际完整接管仍J07。撤中真实Fill/费用、取消结果/原单余责、经济应用各自处理，未知查原键/封迟到，不重领或换键重发、不凭取消ACK先释放、无旧周期E05新出口。原确定未用释放、容量关闭及原请求核查由J06-5完整定版；共同模拟及真实来源/权限/故障待J07/08/P04及工程。

J06-4当批两文件，2功能48验收（TR-10 22项、TR-11 26项），P03累计50功能702验收/18候选HTTP/4组13已编制候选公开Java方法；新增4候选HTTP为原本人操作，0新公开Java/SSE/表。原TR-05～09完整正文及108验收逐字保持，原654验收不改，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES：78处EXECUTION相对链接、222次本批V/X编号范围，低价提醒精确边界、原撤中0.010−0.004=0.006（旧0.008确认拒）、PF-32整单15−5=10等号保持及原真实费更正使整单10→6等合成算例实际核算，非工程实测。新[J06-4-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure)分别保人工准确选择/确认/提醒与实际资源及接口、PF-32真实投影/可比归因/独立数量/同目标排他与N1、撤中事实/原关闭/未知/R05/J04/E05留存及模拟，Human已正式认可J06-4整体、自检PASS_WITH_NOTES、实际同步及J06-4-N01～03。J06-1～3原9项NOTE、J01～J05、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及全部原技术待验保持；targetCapacity=0仍开放。

J06-5及J06整体已获Human认可（实际同步 5bb5d3acf67f217c5960c43d35df09c91c55f32b），实际完成[TR-12](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-12)、[原责任证据](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure-evidence)、[原请求有界核查](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#bounded-original-check)、[实际关闭事务](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure-transaction)、[原预占与容量](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#release-capacity)、[阶段及E05](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure-stage-legacy)、[原未知恢复](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#original-unknown-recovery)及[J06整体联合收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#j06-joint-closure)。原T-ACCEPT/Claim/H/取消/事实及经济各实际回执完整对应；已证未交接须原排他及全部旧迟到执行路径封闭（不阻真实晚事实），H未知或可能已发只查原键、不重领/换键/补发；已受理、明确未受理、真实终态及取消结局独立，查无/超时/ACK/预算耗尽不证未用。无Fill关闭以现有PF-02准确原责任影响身份，经TR-03同事务保存真实责任证据及P自有影响、TR-04交付PF-03 EconomicApplyCommand；Portfolio内部PF-10/13推导原实际消费/确定未用及容量，真实同T-ECON目标/释放/影响/回执，Trading查原readEconomicReceipt及准确ACK，不传任意释放值或负PF-38、不造Fill/授权流、独立释放命令或新事务平台。已有合同支持该语义，实际公开调用/物理映射、真实闭包及资源锁核仍待验；不足须保护并报告，不扩接口绕过。B1000实际消费200可靠余责清只解除800，不返还消费或补买；实际卖余量/尾量及费用、容量独立完整集合、迟到恢复3/2、J04原H冻结/实变新未激活阶段、固定S/H02、R05后续合法轮及E05原公共责任保持；不由Trading/P写H、不以旧历史影响污染新周期或重算冻结成绩。

原请求核查先有界读取原可靠对象/AC-01已存观察/影响/待交及原经济回执；GET/SSE/前端刷新不触发恢复或私有抓取。明确实际公开接缝：AC-01已有四方法不含Trading→Account新外部获取公开签名/工作DTO，不能假装readObservation联网、越权读凭据或新增方法。本批只定实际所需R/C/G及消费，证据不足保原责任，J08须另行落实真实Account原合法有界获取入口/来源能力及可靠交付；原V3单slice8页/12读/30s/单次≤5s等全部原预算初值、原READ_HANDOFF及共享来源限制保留，未实测；不新建每单线程或无限核查队列。本地候选100键/批为待验资源初值，不是业务上限。E05不专属定时轮询或新发撤、真实来源及原冻结/清理留J08/09/10；模拟自身原事务及固定模型、三用途隔离留J07/P04。恢复本地原结果/同一事实交付不恢复发送，普通重启不补发/新增自动撤。

J06-5当批仅两文件，TR-12新增1功能36验收；J06整体9功能210验收（38+42+46+48+36，含PF-38），P03累计51功能738验收/18候选HTTP/4组13已编制候选公开Java方法，原TR-05～11正文及156验收、原702验收逐字保持，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES：91处EXECUTION相对链接、175次本批V/X编号范围及8个联合映射原验收ID/实际行核对，原未用800、余Q6.5/C650含尾量成本50、迟到容量3/2合成夹具静态算术/集合核对（非工程验证）。新[J06-5-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure)分别保PF-02/03无Fill关闭实际调用/真实回执与无空窗、AC-01新获取公开接缝及J08来源/READ_HANDOFF/预算、J04/R05/共同模拟/E05安全留存及真实工程，Human已正式认可J06-5成果、J06整体联合收口、自检PASS_WITH_NOTES、实际同步及J06-5-N01～03。J06-1～4原12项NOTE及J01～J05、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及全部原技术待验保持；targetCapacity=0仍开放。原批未修改PENDING、不新增R11/独立释放命令/第二预占/第二真实出口/表。

<a id="j07-takeover-simulation"></a>

### J07 止损接管与共同模拟模型

Human正式认可J07编制前完整核查PASS_WITH_NOTES、八项注意事项及四批路线。实际核对固定V3 SIMULATION/Trading/Backtest/Shadow/VERIFICATION及当前V4相关合同与公开调用，实际P02 539、P03 738验收ID唯一，P03 51功能、J06 210验收计数一致；非1277项重新独立审核或工程执行。继承R03/R07/R10定向替代旧STOP/ONLY_NEW、Shadow双资格及固定BTCUSDT、普通全轮长期明细要求，保持三用途隔离及唯一经济权威，不新增A/B产品事项或R11。

| 编制注意事项 | 继承范围 |
| --- | --- |
| J07-PRE-N01 | 固定S/H01/H02、原同share自动止盈、trigger与Candidate独立 |
| J07-PRE-N02 | PF-10条件性并集、真实原对应、PF-33/37及条件假设不预占 |
| J07-PRE-N03 | 三类取消授权、N1/TR-12闭包、撤中Fill及J04新阶段 |
| J07-PRE-N04 | 固定模拟模型、T-ACCEPT与simOrder建单原子性、实际建单时刻/唯一首目标 |
| J07-PRE-N05 | 合法完成1s、真实零成交、缺证/待核、IOC唯一目标、GTC未来秒及原限价 |
| J07-PRE-N06 | 固定模拟收费/精确量化、原观察/Fill/fee及T-MERGE/T-ECON原子交付 |
| J07-PRE-N07 | BT固定历史钟、Shadow实际栅栏、固定观察取消顺序、原businessAt及可信恢复 |
| J07-PRE-N08 | 最小Trading模拟公开接口、三用途隔离、R03/R07/R10、P04生命周期及全部工程待验 |

| 批次 | 完整编制范围 | 状态 |
| --- | --- | --- |
| J07-1 | TR-13 R05实际止损接管；沿EXECUTION.md | 已获Human认可 |
| J07-2 | TR-14 共同模拟可靠建单/固定模型/首目标及最小实际公开能力；[SIMULATION.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#tr-14) | 已获Human认可（含专项复核） |
| J07-3 | TR-15～16 共同模拟观察、成交费用及可靠事实交付；[SIMULATION.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#tr-15) | 已获Human认可 |
| J07-4 | TR-17 共同顺序、恢复及[J07整体联合收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#j07-joint-closure)；[SIMULATION.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#tr-17) | 已编制/联合静态自检及同步已获Human认可 |

J07前置三处接缝：原SIMULATION要求正常模拟原建单/预占可靠原子集合，建议同T-ACCEPT原intent/request/simOrder/buildAt/首目标/PF-38/适用容量及回执；异常已接纳未建单/未知仍保旧路径保护。MarketPriceApi.readPrice(SIMULATION_REFERENCE)仅提交参考，实际目标观察复用MarketInputApi.freeze/readFixedPage准确完成1s及覆盖/零成交证据，不增行情接口。SYSTEM允许BT/Shadow依赖Trading模拟接口但尚未编制，建议最小TradingSimulationApi按实际需要定公开签名/范围，后续J07-2～4逐批完成；不提前建通用撮合服务/队列或P04生命周期。真实来源获取公开接缝仍J08独立负责。

J07-1实际完成[TR-13](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-13)、[原公开调用](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#takeover-public-seams)、[条件性替换](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#conditional-replacement)、[实际分支及N1](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#takeover-execution)、[三类授权/未知](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#takeover-unknown)及[原闭包后新轮](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#takeover-next-round)。沿原ST-45 TakeoverBasis/ReplacementCheck，Trading核同share准确原FIXED/TRAILING责任及实际原候选/plan/trigger，PF-33 ACTION_RECHECK原responsibilityDemand取真实占用/重叠/归属/源/影响及必要明细，不以聚合余额猜同责任；限定无新增成交及其它basis变化，仅剔除有证同原责任可解除分量，重新核PF-10原并集O_c及两层来源/实际支付/规则、固定S/全量q，条件结论非真实释放/预占/本笔例外。不重算S/取高bid或单凭普通估值超L拒，当前真实必要保护仍核。PF-37只核真实依赖，原Strategy recheckStrategyBasis核实际边界；若原公开投影/已登记取消复核无法提供真实完整证据须保护并报告，不扩第六方法、不反向读私表、不修改其它稿。未接纳原止盈按止损优先而无取消；有证未交接按TR-12封旧路径/原PF-02/03实际关闭；可能已发/未知查原键；有效原止盈按TR-11准确单张STOP_TAKEOVER且无未决冲突，已登记原取消按自身授权/H02而非机械Candidate TTL，三类授权独立、同目标唯一未决。原共同全序/N1及实际H先后、未知不重领/重发，撤中Fill/费、原影响及经济/回执/确定未用闭包；后续新合法轮才新接纳，原真实partial实变旧触发失效，零成无实变保适用原S/trigger，J04方案B真实实变后新未激活阶段无H、无仿射转换或播种、不清锁。PF-38仅真正新正常接纳，不在接管旧责任阶段调用；E05无旧出口，真实来源不足保限制。模拟共用原授权/本地可靠取消与观察顺序，J07-2～4及P04定实际模型，不提前编制。

J07-1本次两文件，TR-13新增1功能32验收，P03累计52功能770验收/18候选HTTP/4组13已编制候选公开Java方法；原TR-05～12及J06联合收口正文、192验收及原738验收逐字保持，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES：110处EXECUTION相对链接、169次本批V/X编号范围、22项原接管/保护/执行验收ID存在核查，原同责任10/10/10只占10、复杂并集14→8/上界6→12、固定S名义981不足990、撤中真实余6/C600静态核算，非工程验证。新[J07-1-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#closure)分别保真实条件资源/原公开分量与候选边界、原取消/关闭/N1及实际竞态/后续新轮、J04阶段/共同模拟/E05/J08及全部后续待验；Human已正式认可J07-1整体、自检PASS_WITH_NOTES、实际同步（d0a3bb92555076dd8354e296fe60ee29a1685c5b）及J07-1-N01～03。原J01～J06、J06各批15项NOTE、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及全部原技术待验保持，J08实际来源获取公开接缝及targetCapacity=0开放。不修改PENDING、不新增接管任务表/第二取消出口/第六经济输入/条件预占/R11，不自动启动J07-2、Codex、正式迁移、P04或代码。

J07-2实际完成[TR-14](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#tr-14)、[固定模型](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-model)、[最小公开能力](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-api)、[合法提交参考](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-reference)、[实际建单时刻及唯一首目标](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-build-time)、[原T-ACCEPT同事务](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-acceptance)及[异常与未知](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-build-unknown)。核固定V3 SIMULATION §1～6/Trading/BT/Shadow/VERIFICATION及V4 R03/R07/R10、SYSTEM/DATABASE、Market MK-16/18、TR-05～13/PF-38。模型固定symbol/baseAsset/USDT、两项必填0～5%假设费、实际费用单位及规则/程序/计划；合法完成1s close代理、全成或零成、原限价，非实盘仿真。提交参考独立于观察，用Market现有方法核实际可知性，禁止未来/承接旧价/真实盘口；买/止盈/止损/人工原量价与保护复用，止损S固定，R05不自动换单。正常原T-ACCEPT同时可靠保存intent/request/simOrder、buildAtUs/唯一首目标、PF-38唯一预占/适用容量及回执，禁止异步补建。BT固定历史钟不按机器耗时变，Shadow实际建单生效时点与可靠先后须证；整数ceil取唯一半开秒，16.000不多跳、15.520不用旧秒，时序缺证不改时点/移IOC。异常已接纳未建单/未知依原TR-05/12排他、新RC、完整结果、封迟到及有证原未用关闭；不重建、不补时点。两用途独立scope/固定模型/虚拟资本，真实私有/发撤/密钥/门/Claim/Permit/H调用0；不恢复旧STOP、固定BTCUSDT或普通全轮留存，BT打印0。

TradingSimulationApi本批候选两方法acceptCandidate(SimCandidateAcceptance)、readAcceptanceOutcome(SimAcceptanceRead)，前者仅BT/Shadow合法编排原自动候选，Shadow本人沿TR-10，后者只读原回执/实际待核；不预建观察/终止通用命令。P04落实固定条件、合法时钟/实际执行者/运行资格及原资源保护公开证据，不反向读编排私表或增授权平台。J07-3/4负责观察/成交费/交付/顺序恢复，P04实际生命周期/资格释放，J08真实来源获取仍独立。

J07-2本次两文件，TR-14新增1功能34验收，P03累计53功能804验收/18候选HTTP/5组15已编制候选公开Java方法，原770项P03与539项P02及原TR-05～13正文不改，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES：4个整数微秒边界、34项验收ID及原V/X映射、相对链接核查，非工程验证。新[J07-2-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#closure)保实际模型/来源/参考与规则、原子集合/建单时间线性化/未知闭包、公开编排资格/观察恢复及三用途隔离；Human已正式认可J07-2成果、自检PASS_WITH_NOTES、实际同步（794bf9922348b124d68854025106be2dd1a66daa）及J07-2-N01～03。J07-1-N01～03、J07-PRE-N01～08、J06各批15NOTE、J01～J05、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及全部原待验保持；J08实际来源获取公开接缝及targetCapacity=0开放。无新增HTTP/SSE、独立模拟任务表、通用撮合平台或R11，不自动启动J07-3、Codex、正式迁移、P04或代码。

J07-2完整只读专项复核已获Human认可PASS_WITH_NOTES：实际重新统计P02 539、P03 804验收ID唯一，原770验收逐字一致，53功能唯一；42项相关原验收实际存在、158次V/X映射、SIMULATION17与WORKFLOW157相对链接（31目标文件）、原14显式锚点及207个按规则展开的保护编号保持，10组整数时间夹具含溢出及费用量化静态核算；完整Git Tree其余197份文件（29份V4）不变，四分支保持。非1343项重新独立审核或工程执行。专项复核加强原N01精确量化/最终量价保护、N02跨秒实际生效时点/回拨/提交/控制、N03固定条件/编排资格及实际执行者公开证据；不新增重复NOTE或A/B，保全部原工程待验。原专项复核无写，本批一并记录认可。

J07-3实际完成[TR-15](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#tr-15)、[观察公开接口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-observation-api)、[目标输入](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-target-input)、[结果分支](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-observation-results)、[原订单保护](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-observation-protection)、[原观察T-MERGE](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-observation-merge)、[TR-16](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#tr-16)、[费用事实](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-fee-facts)、[精确保护](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-fee-protection)、[原根及businessAt](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-fill-identity)、[原可靠交付](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-economic-delivery)及[未知](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-delivery-unknown)。实际核固定V3 SIMULATION §2～6、VERIFICATION及V4 MK-10/13/16/22、TR-01～04/11～14、PF-02/03/10/13/15/20～32/33/37、ST-47/48及R03/R07/R10。Trading自有准确需求和实际固定1s证据，不能越权读别owner DemandKey或以AVAILABLE/close/空页作成交/零成证明；零成交独立已证即使承接价缺证仍合法，不造价格。close买≤价/卖≥价（等号），原限价、全成零成；正常零成、缺口可靠封闭受限结束、待核及提交未知分别，IOC唯一目标不移动，GTC仅未来合法秒/无10根上限，不跳未清目标。旧单观察资格不机械套新Candidate TTL/开关/新T/F/H，本笔原占用有证例外不重复扣/预占，PF-32原确证失效独立，原取消/观察顺序非按价格择序。同scope按固定原时序及可复现稳定订单身份，有界处理不择单；同条件新run随机ID不得改变原相对序。已证先后按真实先后，仅同一业务边界无法证先后才合法旧观察先、控制后；MK-16实际能力须能独立表达有证零成交（无合法close亦可），投影缺证保UNKNOWN。后续TR-17/P04实证栅栏/进度。现有TradingSimulationApi增加observeTarget(SimTargetInput)与readObservationOutcome(SimObservationRead)两方法，实际owner证据及顺序/旧单全集须工程证明，非新任务平台。

固定原q/price、rb/rs及ub/uu一次精确ceilUnit，买扣实际baseAsset、卖扣USDT，netBase>0、netQuote≥0且其它原保护齐，不猜真实收费/缩量；明确零费完整证据，正常全成唯一SimFillRoot/原观察及fee，原业务时间BT历史生效边界/Shadow实际合法生效时刻，不用ACK。TR-03原T-MERGE同事务保存原观察/订单/Fill/fee/待交及P自有PF-02影响，普通GTC无实际经济/责任变化不造待交；有证无Fill关闭走TR-12原责任影响语义。PF-03/T-ECON由P唯一推导原资产/成本/收益/预占消费与确定未用/容量/统计，TR-04准确回执及ACK；已存/已应用/运输结束/实际责任独立，未知查原键不重撮合、旧ACK不清新项，原后继仅差额，普通后到行情不补旧Fill。R07普通判断精简不删真实观察，BT打印0，不第二账本/撮合/事件平台、逐秒正式轮或真实出口；J04、R05原责任及J08真实来源接缝保持。

J07-3本次两文件，TR-15/16新增2功能62验收（32+30），P03累计55功能866验收/18候选HTTP/5组17已编制候选公开Java方法，原TR-14完整正文/34验收、原804项P03及539项P02保持，全部NOT_EXECUTED。静态自检PASS_WITH_NOTES：实际重新统计P03 55功能/866验收及P02 539验收编号唯一，原TR-14正文及34验收/3NOTE逐字一致、原其余770验收及原539验收所属文件Blob不变；本批278次V/X编号（33个不同ID）及61项相关原验收存在核查，SIMULATION46与WORKFLOW171处行内相对链接（31目标文件），原14个WORKFLOW显式锚点及210个展开保护标识保持（新增3NOTE）；精确有理数48项静态断言通过（9个判价、9组费用夹具及未用/尾量/差额等），非工程执行。候选完整Git Tree只变两文件、其余197份含29份V4保持。新[J07-3-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#closure)分别保实际目标证据/合法性/公开观察与原时序、真实量价费用及原唯一全成/T-MERGE/P影响、原T-ECON/未用容量/ACK/业务时间和后续恢复等；Human已正式认可J07-3成果、自检PASS_WITH_NOTES、实际同步（96a068e3b1f07b538e4e12d9234a4676d6a96443）及J07-3-N01～03。J07-2专项复核补充责任及J07-1/2各3NOTE、J07-PRE-N01～08、J06各批15NOTE、J01～J05、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及原技术待验保持；J08实际来源获取公开接缝及targetCapacity=0开放。无新HTTP/SSE/表/通用撮合或R11，不自动启动J07-4、Codex、正式迁移、P04或代码。

J07-4实际完成[TR-17](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#tr-17)、[公开编排闭环](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-orchestration-api)、[共同前序](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-common-order)、[BT历史钟及复现](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-historical-order)、[Shadow真实栅栏](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-live-fence)、[控制取消](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-control-order)、[可信检查点/未知](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-checkpoint-recovery)、[三许可及执行侧结束](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-restart-and-end)、[原businessAt](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#simulation-business-time)及[J07整体联合收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#j07-joint-closure)。实际核固定V3 SIMULATION §2/5/6、BT/Shadow及V3 VERIFICATION、V4 SYSTEM/DATABASE/R03/R07/R10、ST-46～51、MK-16/22、原TR-11～16/PF-02/03/10/13/15/33/37。原合法旧观察及已成经济先于实际一致正式输入固定，后续原一次正式提交及新接纳，轮初可信本金/旧份额、同轮不循环、逐秒不推进指标/H/机会。BT固定历史钟及完整旧单实际可复现原序，不因新run随机ID/线程/机器耗时/分块改顺序或跳点；复现冲突保两结果不择优。Shadow真实接收/核验发布/处理顺序、实际首次正式固定F及其它可靠控制/处理栅栏；真实F不是计划墙钟、失败计算/普通HOLD仍保实际过去封闭，不造每轮PREPARED或固定超时。实际F前先核可靠前序，已实际固定不移动F或回填晚数据；实际栅栏/首次截取故障缺证保限制。复用原strategy_runtime可信头/原owner进度及实际原事实证据，Trading经既有StrategyControlApi.readBasis及ST-50真实适用复核、最终共同保护核实际控制/栅栏，不能把控制投影当原历史槽/结束授权或全部执行证据；各owner不反向读私表，实际可证短核及跨owner保护须工程。已证取消/控制与观察先后按真实先后，只有同一实际业务边界无法证先后且观察本来合法才旧观察先；R05三类取消原权限、H02及J04新阶段保持、不自动替代。

原业务时间BT历史生效边界/Shadow实际合法生效时刻，firstFill/机会/统计用原值非ACK。编排检查点只在原owner真实阶段可证后推进，落后核已成，领先/未知不跳；区分BT旧尝试封闭与原历史点最终完成，原无效果/封迟到/可信固定前态及新执行资格齐才同键续；Shadow不补旧轮/成交/H，IOC不换目标。原排他、旧事务真实结局、新RC、迟到路径可靠封闭及有界核查，心跳/查无/只换generation不证明。三许可独立，普通短断连不逐次确认；原新自动判断逐周期本人恢复，已核旧单仅未来合法秒、本人卖/撤独立原资格。现有TradingSimulationApi再增readExecutionProgress(SimProgressRead)、reconcileOriginal(SimOriginalCheck)、closeExecutionForEnd(SimEndExecutionInput)，共7候选方法；只读无执行写、原责任核查不新交易、执行侧结束不授生命周期/放槽。BT截止/取消保余仓及原GTC责任快照，Shadow正常全未结原请求/单/经济收尾、不强平，异常四条件与原终态/资格释放仍P04，未知不补账或释放。无新普通批撤/第四日常取消授权、第二撮合/恢复平台或独立模拟任务表。实际P04原owner固定条件/资格/执行者公开证据与共同短保护、真实来源/时钟/PG/故障待验。

J07-4本次两文件，TR-17新增1功能44验收，J07整体TR-13～17五功能172验收（32+34+32+30+44）、1组7候选模拟公开Java方法，P03累计56功能910验收/18候选HTTP/5组20已编制候选公开Java方法，原TR-14～16完整正文/96验收/6NOTE及原866项P03与539项P02保持，全部NOT_EXECUTED。J07-4及J07整体联合静态自检PASS_WITH_NOTES：实际重新统计P03 56功能/910验收及P02 539验收编号唯一，原866项P03验收逐字保持、原TR-14～16正文/96验收/6NOTE逐字一致、原539验收所属Blob不变；本批256次V/X、J07全部861次V/X编号引用（47个不同ID），联合8类映射展开129项验收ID实际存在；SIMULATION69、WORKFLOW185处行内相对链接（31目标文件）全部有效，原14个WORKFLOW显式锚点与213个展开保护标识保持（新增3NOTE），SIMULATION原22锚点保持且累计32唯一；46项独立合成逻辑/时间/边界静态断言通过（含10个实时边界、5个取消先后、7个原结果续接、三许可、异常四条件、稳定序/资金/业务时间/检查点及执行侧收口），非工程执行；完整候选Git Tree只变两文件、其余197份含29份V4不变。新[J07-4-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/SIMULATION.md#closure)保真实时序/历史复现/业务时间、原子集合/检查点/真实公开编排及未知封闭、P04实际生命周期/资格释放/终态和工程，Human已正式认可本批、J07整体收口、自检PASS_WITH_NOTES、实际同步（71b78261ab3a31db47e484b09f82ba18d59e9121）及J07-4-N01～03。J07前置8NOTE及J07各批NOTE、J07-2专项复核补充责任、J06各15NOTE、J01～J05、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及全部原技术待验保持；J08实际来源获取公开接缝及targetCapacity=0开放。无新增A/B或R11，不自动启动J08核查/编制、Codex、正式迁移、P04或代码。

<a id="j08-account"></a>

### J08 Account 来源、核清与安全

Human已正式认可J08编制前完整只读核查PASS_WITH_NOTES、J08-PRE-N01～08及五批路线；前置基线 71b78261ab3a31db47e484b09f82ba18d59e9121 / 完整树 c83d11cfc8282ab7e031248fec0feddeaac063d9。006前置成果：原P02 539、P03 56功能910验收编号唯一，78项相关原验收/13份功能文件定点核对，54项合成静态断言，WORKFLOW185与Account SOURCE 7处行内相对链接/31目标文件、14显式锚点、216个展开保护标识；199份完整树未变、四分支不变、GitHub写入0。007实际重核同HEAD/树/四分支、P02原12功能正文Blob及2份README状态变化、原功能/验收计数、AC-01原内容及主要接缝；上述006静态证据继承，非本批重执行或真实工程。无新增A/B阻断、不新增R11。

| 已认可前置注意事项 | 实际承接要求 |
| --- | --- |
| J08-PRE-N01 | 稳定账户/绑定/凭据身份独立、STAGED有限验证、真实READ/TRADE及短期材料公开接缝 |
| J08-PRE-N02 | R/C/G、跨symbol外单及遗留责任、原订单/Fill/费用/双向流准确候选来源能力 |
| J08-PRE-N03 | 新外部获取公开入口、READ_HANDOFF、原有限work、持久预算及公共私有共享限制 |
| J08-PRE-N04 | Trading组织一致本地截面、Portfolio公共范围只读投影、Account可靠比较及动作适用性 |
| J08-PRE-N05 | T-PAGE/MERGE/ECON及ACK原交付保护、直接响应未存故障窗口、原影响即时失效 |
| J08-PRE-N06 | 公共BNB、无Fill流、来源授权及运行经济分离、持续混用范围和四项恢复前提 |
| J08-PRE-N07 | 原AES-GCM、秘密文件与数据库、凭据换钥/停用/删除、安全解绑及实际平台故障 |
| J08-PRE-N08 | 原N1/N2/N3分层恢复、灾后禁写、E05/J09/J10接缝及全部原工程待验 |

| 批次 | 实际范围及文件 | 状态 |
| --- | --- | --- |
| J08-1 | AC-02～03 稳定账户与真实执行依据；[SECURITY.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-02) | 已编制/自检及同步已获Human认可 |
| J08-2 | AC-04～05 真实来源获取与有界读取；[SOURCE.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-01)，[AC-04](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-04)、[AC-05](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-05)，保护AC-01 | 已编制/自检及同步已获Human认可 |
| J08-3 | AC-06～07 N3账户比较与真实归属；[RECONCILIATION.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-06)、[CAPITAL.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#n3-public-basis)、[EXECUTION.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#n3-local-orchestration)及本文件，原合同保护 | 前置/四文件路线、编制/自检及同步均已获Human认可 |
| J08-4 | AC-08～09 本地秘密与绑定生命周期；[SECURITY.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-08)及本文件，保护原AC-02/03 | 已编制/自检及同步已获Human认可 |
| J08-5 | AC-10～11 混用保护、分层恢复及Account整体收口；[AC-10](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-10)/[AC-11](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-11)、[P实际恢复参与](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#mixing-recovery-participation)、[S临时专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/CONTROL-RECOVERY.md#st-21-22-mixing-recovery)及本文件 | A-01方案A和四文件范围已认可；已编制/联合自检PASS_WITH_NOTES待Human认可 |

五处公开接缝：Trading请求Account获取新真实外部证据（J06-5-N02；J08-2在[AC-05](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-05)实际编制原组requestAcquisition/readAcquisition，不让readObservation隐式联网；实际调用/真实能力及工程待验）；准确当前稳定账户、权限、规则及费用依据、TR-09短期材料与最后权限核准（J08-1实际编制）；原N3公共账户一致本地经济截面及Trading组织跨owner比较、Account发布可靠核清（J08-3实际在[AC-06](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-06)/[AC-07](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-07)、[P公共截面](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#n3-public-basis)及[T编排](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#n3-local-orchestration)落实，PF-33不替代无活动运行/公共资产/全部遗留责任；真实工程仍待验）。保持允许依赖方向及共同资源顺序，Account不反向查私表、不新增第六Strategy经济输入方法或第二账本/来源交付体系/消息平台。

原关键保护：R10单公共专属Spot子账户、多独立USDT交易对、公共BNB不进运行NAV/不重复扣实际费/不自动补充或划转；新REAL初始受管基础资产0；绑定、换钥、解密、核清、资金授权及真实许可独立；同UID可信换钥不重置经济/订单/H/NAV，旧合法响应不刷新新Key权限/当前性。无主账户Key、提现或自动划转权限/试单试撤；真实来源不只活动symbol。空/短/满页、最大ID/时间戳不证明完整，不跳饱和桶；slice结束、work完成、STORED、RECONCILED、经济应用及许可独立；T-PAGE/MERGE/ECON/ACK无待交空窗；无Fill流直接P消费、不造Fill，USDT到账先公共未分配再原合法授权。持续混用停止/可靠核清/原保护允许/本人恢复四条件齐备；GET/HEAD/SSE及普通结果查询无副作用；模拟解析真实秘密、Account私有读、真实发撤、Claim/Permit/发送H为0。AES-256-GCM、同机master.key及自动解锁原取舍；停用不等安全解绑/清结责任。

原V3待验私有预算全部保持：单slice8页/12次全部私有读/30秒，单次≤5秒，同账户一项active work/一个请求在途；16端点范围/每范围≤24小时、最早旧G至少2页；30秒周期/最小1秒、120秒重叠、已知剩余IP预算至多20%、同slice原页最多再试1次、跨slice退避1/2/4/8/16/32/60秒、每slice最多2次一致比较尝试。429/418/真实Retry-After及未知等待保持；重启/点击/换Key或work不抹已耗及退避。余额/锁定5秒、权限60秒、费率/filters5分钟为待验政策，从真实获取requestStart单调时钟算，非落库/刷新；J08-1采用到期即失效的保守候选组织。J08-2已核当前官方双向划转方向、默认时间/limit矛盾、myTrades合法组合及同桶ID接续条件、私有流部分资产更新/断线覆盖，实际子账户能力仍待证；全部预算在[AC-05](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#acquisition-budget)具体落实为待验候选合同。

J08-1实际完成[AC-02](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-02)、[稳定身份](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#account-identity)、[STAGED有限验证](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#staged-validation)、[AC-03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-03)、[真实来源矩阵](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#execution-evidence)、[当前性](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#execution-freshness)、[短期材料](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#signing-material)。稳定AccountKey、公共非运行选择器、BindingRef、CredentialRef独立；未证身份隔离；原操作及有限验证不循环要求ACTIVE/READ，不授资金/交易资格。本人非秘密关系证据须准确关联实际UID/环境/Key，冲突保B-02。能力可靠发布与实际影响/原结果同提交，订单/Fill/费/无Fill流仍走AC-01原链；旧Key晚响应只保真实历史事实，不刷新新权限。AccountExecutionApi三候选方法readExecutionBasis（只读已存）、prepareSigningMaterial（受保护Trading原调用门外技术材料）、verifyExecutionBasis（共同资源顺序内Account短核、H前真实当前头/时钟复核）；无隐式联网/通用签名、无第二真实出口。真实Key READ/TRADE、account.canTrade、Spot、规则/费用/折扣、账户myFilters/公共exchangeInfo及STP/取消实际条件独立。官方schema和FAQ折扣示例不同，保原字段/适配版本/语义验证，绝不猜优惠率或用test order；费用覆盖、原数学及实际支付仍P/T/Market唯一owner。取消不套无关新单费价/B/TTL；原R03 STOP专属撤单已取消，不恢复ONLY_NEW授权。门外文件安全取用，门内不IO/联网/等预算，Account资源先于Trading/Portfolio；最终H须原同调用Claim明确成功、一次Permit/真实不可撤回交接、当前材料、权限/时钟及实际预算。H先保责任、失效先拒、未知不重领；保原N1/2/3及全部原工程责任。

J08-1新增2功能56验收（24+32）/1组3候选公开Java方法，累计P03 58功能966验收/18候选HTTP/6组23已编制候选公开Java方法；Account 3功能66验收。静态自检PASS_WITH_NOTES：新稿56验收编号唯一且连续、2功能/3方法、8显式锚点、11行内相对链接/8目标文件（含2原验收引用文件）、47项跨模块原验收实际存在核查，70项独立合成静态断言（当前性/身份/旧Key、STAGED限制、实际H/取消合取及未知封闭），非真实执行；原910及539验收所属功能正文不修改，原AC-01原Blob保持。新[J08-1-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#closure)分别保真实UID/权限/有限验证/换钥与实际来源、真实费率/filters/STP/时效/N3、短期秘密/共同门/实际H/预算与SEC平台故障，Human已正式认可本批、自检PASS_WITH_NOTES、实际同步（df1ae751eadcf7626586047ba6d8bcab4659d8eb）及J08-1-N01～03。C类只组织身份/字段、证据分量、三方法和保守期限边界；无新增A/B决议或R11，D类全部开放。保护J01～J07、J07各NOTE/专项、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及全部原技术待验；targetCapacity=0开放，B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN，P04/J09/J10及AC-04～11在J08-1未提前完成。全部NOT_EXECUTED。未启动Codex、正式迁移、P04、代码或真实账户操作。

J08-2实际完成[AC-04](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-04)、[必要范围](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#required-coverage)、[真实来源矩阵](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#source-capability)、[R/C/G及分页](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#coverage-algorithm)、[私有流](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#private-stream)、[AC-05](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-05)、[持久work](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#acquisition-work)、[实际预算](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#acquisition-budget)、[READ_HANDOFF](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#read-handoff)、[独立状态](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#acquisition-status)；原AC-01全文/原10验收/四方法保持，仅增导航/历史说明及AC-04/05。真实R按动作、公共USDT/BNB及实际关联基础资产、未知symbol集合、外单、旧GTC、原请求/取消及E05遗留，而非仅活动symbol；首次可信当前基线不代替灾后责任。按准确来源/能力/范围的已证明区间并集和缺口表达C/G，不以最大游标/短页/空页/满页判完整；端点包含边界仅有证单位转换，满多桶有界分割，单桶只在有证前缀、同域ID链及结束判据成立才续接，否则SATURATED_BUCKET，不跳同毫秒。实际已存事实可交，不必等完整R；能力更正仅撤回错误覆盖及资格，不删原历史。官方myTrades列出symbol+orderId+fromId，未列时间窗+fromId；transfer type=1/2分别转入/出，默认仅转出/近30日，limit上限200与默认500矛盾，显式保守候选及实际权限/分页/保留期/状态/生效边界均待验；allOrders创建时间不代替旧活动单，历史累计quote负为不可用。官方当前Spot私有流outboundAccountPosition只含可能变化资产、balanceUpdate不证明稳定流根，executionReport/STP及externalLockUpdate真实分量分别保存；断线/未知/缓冲丢失保原epoch/G/影响，签名订阅是原HMAC方案候选而非已验证，不自动改密钥体系、重连不闭旧G。订单/Fill/费T归并，可靠无Fill流P直接消费，未证流别名/生效顺序不猜；R10公共BNB/USDT原资格、E05无专属轮询及持续混用四前提保持。

AC-05在原AccountSourceDeliveryApi组实际增两方法requestAcquisition（显式Trading合法需求登记/共享或原结果；非同步网络、不持T/P私锁）及readAcquisition（只读原需求/work及已知进度，不触发任何读写/恢复）。TR-12先已有事实及回执后必要新需求，Account内部首次/周期/重连/核对/恢复同一工作，Portfolio无Fill直交不经T；普通GET/HEAD/SSE无副作用。原同键同内容回执、同键异内容冲突、未知查原键；单账户/预期绑定一项active work及一请求在途，固定有限R、重叠共享、超16范围延后/真实续接，不新建无界队列或重置预算。全部V3待验初值保持，C类保守组织按获准尝试计数据页/全部私有读（含失败、重试及未知），slice开始可证剩余IP的20%下取整为累计上界并在实际交接核当前更严限制，最早旧G预留2页，实际共享IP/UID/连接/读写维度合计，未知余量不出站，冷启动零可用；退避与实际等待持久，比较2次每slice而非每work终身。门外材料/计划，原共同顺序及门→limiter下可靠固定acquisitionId/真实范围、计量/在途责任，提交明确可靠且连续短保护才READ_HANDOFF，门外有界网络；原结果未知、旧执行/在途未封不新取，合法重新获取才新ID，原同账户晚事实仍接纳但不刷新新权限/推进新work。AC-01 T-PAGE原集合附准确work保存进度同事务，计量不重复扣；未存响应及直接T归并失败保原影响，不能可靠保存限制则停依赖新动作；T-MERGE原P影响登记同事务，T-ECON及ACK原链保持。slice结束、work完成、STORED、交付/经济、RECONCILED和实际许可独立。B-02、N3及J06-5-N02真实工程保持，设计调用缺口已落实；旧Trading历史时态不重写。

J08-2新增2功能70验收（32+38），同一组增2候选公开Java方法，P03累计60功能1036验收/18候选HTTP/6组25候选公开Java方法；Account累计5功能136验收。静态自检PASS_WITH_NOTES：原SOURCE全部文本除新增导航/状态说明外可逐字重构、AC-01功能正文及原10验收/4方法逐字一致；新增70编号唯一连续，原组共6方法，SOURCE 12显式锚点、21处行内相对链接/9目标文件、51项相关原验收实际存在，70行V/X编号范围核查；97项独立合成静态断言（区间/边界、饱和桶、参数组合、时效/预算/旧G/退避/比较、流状态及影响），非真实执行。新[J08-2-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#j08-2-closure)分别保真实端点/范围/时序与来源、实际公开调用/持久work及共享计量/READ_HANDOFF、真实流/故障无空窗/无Fill及N3/E05恢复，Human已正式认可本批、自检PASS_WITH_NOTES、实际同步（733075b557300ef2a051cbfdc9838161b50bf995）及J08-2-N01～03。无新增A/B或R11，全部原责任不关闭；P01/P02 HUMAN_PASS、原966与539验收、R01～R10、J01～J07、J08-PRE-N01～08/J08-1-N01～03、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05、targetCapacity=0、P04/J09/J10及全部技术待验保持。全部NOT_EXECUTED；J08-2当批未启动AC-06～11、Codex、正式迁移、P04、代码或真实账户操作。

J08-3编制前定点只读核查PASS_WITH_NOTES及六项候选NOTE、跨owner最小组织、四文件白名单已获Human正式认可。实际前置基线 733075b557300ef2a051cbfdc9838161b50bf995 / 完整树 666495543bf45d362422328bf3b5fcfb4cc8d372，200份文件/32份V4，四分支前后不变；GitHub写入0。重统P02 539、P03 60功能1036验收编号唯一，9份功能文件86项相关原验收实际定点核查，73项合成静态断言通过，原AC-01～05保持；前次231处全链接验证按不变Git Tree继承，非前置重穷举。固定V3 N3 §5、实际P/T/A及SYSTEM共同全序核明PF-05展示页、PF-33/37运行/动作投影不足以承接公共完整核清，T组织同库RR及最后新RC，A唯一发布，P唯一经济权威；无新增A/B阻断或R11。

| 已获认可的J08-3前置注意事项 | 实际承接要求 |
| --- | --- |
| J08-3-PRE-N01 | 公共完整经济截面、无活动运行、实际跨symbol外单及全部必要遗留，不用PF-05展示页/PF-33代替 |
| J08-3-PRE-N02 | Trading同库只读REPEATABLE READ、真实各owner内容/完整成员证据，禁止跨事务拼接及长持快照 |
| J08-3-PRE-N03 | 原生同边界或完整有界事件桥、真实资产/free/locked/费/流及顺序，缺证保BOUNDARY_UNPROVEN |
| J08-3-PRE-N04 | 原work持久比较计量、新RC、Account先锁后发布、集合/头/到期及未知恢复 |
| J08-3-PRE-N05 | 真实差异/有证归属、原根修正、公共BNB/原来源授权、E05本人确认及冻结成绩 |
| J08-3-PRE-N06 | 实际动作及本笔例外、准确消费回执、独立P不反向依赖T、无待交空窗及实际工程 |

J08-3实际完成[AC-06](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-06)、[公开合同](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#reconciliation-api)、[原比较work](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#comparison-work)、[一致本地截面](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#consistent-local-cut)、[外部逻辑边界](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#external-boundary)、[锁外比较](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#comparison-evaluate)、[AC-07](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-07)、[发布](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#reconciliation-publish)、[动作当前性](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#reconciliation-currentness)、[差异归属](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#attribution-resolution)，P/T附属实际合同仅追加[CAPITAL.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#n3-public-basis)、[EXECUTION.md](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#n3-local-orchestration)；原全文及85/224验收逐字保持。AccountReconciliationApi八候选方法readComparisonWork（真实原work发现，不循环要求T发起demand）、beginComparisonAttempt（可靠计入原slice比较尝试）、readComparisonBasis（同RR已存A证据）、evaluateComparison（锁外纯比较）、lockComparisonForPublish（Account资源位置，COMPARISON/FAILURE_ONLY/ATTRIBUTION）、publishComparison（外层同事务可靠结果）、readReconciliationResult（只读历史/实际A侧当前性及owner所需依赖）、resolveAttribution（真实唯一或本人有证选择）。相对于前置六职责补实际工作发现和归属证据命令；不新增第二任务/修复平台。P独立PortfolioAccountReconciliationApi两方法readAccountReconciliationBasis/verifyAccountReconciliationBasis，实际公共/运行资产、原资金来源及授权、原唯一预占、真实未反映负担/已应用分量/自有影响及完整成员；不扩PF-33/37或第六Strategy经济输入。T内部原工作/一致截面/发布及准确归属修正编排，不新增T公开组/HTTP；类型沿实际owner，T映射A中立证据，A/P不反向读T。

实际流程：原AC-05同账户work/slice内可靠开始一次比较（每slice最多2次，旧耗/失败/等待/封迟到保持；无额外私有读预算）；同库短寿命read-only RR取得A/T/P实际固定内容/原消费/成员完整性及依赖，不能各开事务、跨RR拼页或只留snapshot token/hash；无活动运行、未知无orderId请求、旧GTC/外单/终态未齐费/全部必要遗留及清理后安全信息均纳入。实际边界采用原生同逻辑点或可信锚+完整有界事件桥，真实原身份/同源与跨源别名、准确Δfree/Δlocked、实际订单/费/流、包含边界和先后、R/C/G及本地已应用同边界证明；绝对余额片段不能与同一变化重复增减，不能从委托名义量猜冻结/解锁；时间相近、余额相等、最大ID、无推送不证明完整，未知保BOUNDARY_UNPROVEN，不倒推缺证历史。官方PG隔离、Spot Account/私有流资料核读仅候选非能力实证。事件桥非第二经济账；资产原币量、归属/资金类别、占用/独立未反映负担分开，PF-10唯一并集O=L+R−I+D、P唯一资格/经济；初始公共可信取证供原PF-05/01/J09，不循环要求已有P基线、不自动授权/重置旧根。锁外比较后新RC按原门→原操作→scope/control→A先锁→T→P→末端资源，核实际完整成员/头/期限及同一真实保护，外层COMMIT后才发布A结果/原attempt回执；自身发布修订明确对应，不掩盖其他变化。失败仅准确原attempt结局、原因/续接，不覆盖更新结论；未知查原键封迟到，不重领。当前性仍原5s/60s/5min从requestStart算；实际动作独立合取、原本笔例外及Claim后继分开，P独立只用A公开和自身原影响/原应用，不反查T；T相关P影响必须在原事实/责任事务可靠登记，不能保护则停依赖新增动作。P无法证明实际必要T分量时限制，不以旧核清绕过。

E03真实差异唯一可证自动沿原事实链，多合法候选只本人实际有证选择，J10实际HTTP另编。已有A观察的可靠归属解释按同原观察后继修订/准确固定目标待交及影响/原回执同提交（不重用acquisitionId异内容、不改原物理正文/获取回执、同原数量/hash不自动是运输重复），订单/Fill/fee T归并、无Fill P直接消费；直接T已有可靠原事实无A观察的，A解释和原TR-03/T-RECEIPT及PF-02登记参加同一外层事务，全有全无，不伪造观察/ACK；仅结束已证接纳的准确选择原因，原经济/其它责任保护继续。后续PF-03/04/25同根差额/原回执，真实未证保影响，不强行配平/改成本/造历史授权；实际USDT先公共未分配，公共BNB不进运行NAV/不双扣，原E05本人核对及确认处理完成、旧摘要不可变、原R10及混用四条件保持。不得由归属确认或比较直接释放旧责任/授资金/真实许可。

J08-3新增2功能76联合验收（36+40），2组10候选公开Java方法（A8/P2，T内部）；P03累计62功能1112验收/18候选HTTP/8组35候选公开Java方法，Account累计7功能212验收。附属P/T不重复功能及验收；静态自检PASS_WITH_NOTES：新增76编号唯一连续/76行V-X范围，86项相关原验收实际存在核查；102项独立合成静态断言（精确占用/归属、事件桥、同RR、完整集合及发布合取、真实时效、原本笔、准确回执、原slice预算、归属/直接T原子边界及P独立依赖），非工程执行。原P/T完整文本仅追加实际附属合同、原85/224验收逐字保持，原AC-01～05及原其余功能/验收保护。新[J08-3-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#j08-3-closure)保真实同库/外部边界及公共完整范围、实际持久比较/短门/当前性/P影响及PG故障、真实归属后继/原链及E05/后续安全恢复，Human已正式认可本批、自检PASS_WITH_NOTES、实际同步（3054a60e5086b7b8a2a7b2356a77b26f0c7ec63d）及J08-3-N01～03。无新增A/B/R11；原R01～R10、P01/P02 HUMAN_PASS、J01～J07、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02、PF-32方案A、J08-PRE-N01～08/J08-1/2各NOTE及J08-3-PRE-N01～06、targetCapacity=0及全部技术待验保持；B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN，原J06-5-N02真实工程开放。J08-3当批未启动AC-08～11、J09/J10、Codex、正式迁移、P04、代码或真实账户操作；全部NOT_EXECUTED。

J08-4实际完成[AC-08](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-08)、[秘密存储](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#secret-store)、[认证记录](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#credential-record)、[文件发布](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#file-publication)、[原敏感操作与未知](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#secret-recovery)、[文件栅栏/删除](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#secret-fence)、[最小暴露/备份](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#secret-exposure)、[AC-09](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-09)、[生命周期](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#binding-lifecycle)、[正向绑定公开接缝](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#binding-change-api)、[同UID切换](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#binding-switch)、[停用/删除](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#credential-disable-delete)、[安全解绑](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#safe-detach)。固定V3 ACCOUNT/SEC、SYSTEM安全/备份、原TR-08终生FileLock、AC-02/03短期材料、AC-05 READ_HANDOFF、AC-06/07及P/T公开实际接缝回核；NIST正式GCM与2026修订征询、Java25 Cipher/NIO、Linux文件/目录同步及无覆盖发布官方说明仅技术候选，不是已获安全认证/实测。原AES-256-GCM、单一同机32字节master.key/自动解锁、随机12字节nonce/16字节tag、原每key随机IV低频调用2^32界（含失败后实际重加密）、QSPCRED1固定头及64KiB总记录上限、不可变AAD原始字节、完整认证前无明文、独立数据目录0700/0600或证等价ACL、同UID/root同机失陷边界保持。C类定v1大端有界记录及明确长度/严格UTF-8/身份核查，唯一进程排他复用TR-08实际锁，可信目录句柄、拒越界/符号链接/不可靠文件身份，实际原子无覆盖发布及目录持久化/回读分别证明；ATOMIC_MOVE/force名称不证明平台能力。初次master固定原初始化身份、预期keyId及发布/DB结果，未知不生成覆盖，旧引用/密文/残留及缺钥不自动重建；本人显式新安全空store仍保旧历史/责任，不藉换store换账户。

原stage可靠预留不可复用ref及原操作（不是STAGED），门外存储互斥及文件I/O、CREATE_NEW临时密文、同步/完整认证/实际不覆盖发布/目录持久化/回读后再新短事务可靠STAGED及回执；K1不可覆盖，文件/DB非同一ACID。敏感正文不进通用操作payload/hash或DB/日志，不用客户端hash证同秘密；显式原操作只凭可信完整认证原记录核等价，已删/损坏时普通回执可读但敏感重复未证不得重建。旧原未知先查文件和DB、实际原操作及迟到路径，不能换键逃未知；孤儿清理仅准确受控文件、原引用/原操作终结及全部旧路径有证封闭。真实短门可靠撤销并发布非秘密文件准入头、门外文件互斥中核准入及实际执行代次；旧已获准I/O可能完成但旧STAGED登记拒，后获互斥不得绕新封口；删除等待原在途I/O结束并证旧发布路径封闭，核准确受控文件及目录可靠缺失，再原删除回执，失败/未知仍DISABLED，不远端吊销/撤单或声称SSD/JVM/旧备份擦除。文件互斥不反取业务锁，短门不等待文件；普通读/GET/SSE/模拟无真实秘密操作，实际短期材料不入日志/URL/DB/浏览器持久/导出，关闭含秘密的trace/heap/core等；维护窗口完整敏感集合备份与原灾后禁写保持。

AC-09沿原AC-A01=B无Account归档。新增一组AccountBindingApi三方法prepareBindingChange（显式合法命令门外准备A原文件认证及验证/确认非秘密证据，不联网/写业务）、lockBindingChange（同一新RC Account前序资源短核）、commitBindingChange（T组织原完整A/T/P实际锁核后A同外层提交）。首次有证STAGED可按准确PUBLIC_ACCOUNT取本地证据/已证空集合，不要求先CURRENT、运行或公共基线；正向变更核所有实际活动REAL及公共/遗留范围，T复用原J08-3内部N3编排和P公开投影，不新增T/P接口或第六Strategy经济输入。T同库RR固定实际内容、门外准备、新RC按原门→操作→scope/control→A→T→P→末端全序，不在门内解密/联网/长算、不反向读私表，变化重准备，外层可靠COMMIT及原栅栏发布后才成功。初次绑定不自动授本金/初始化/START，R10新运行受管基础资产0、公共BNB独立；同UID可信换Key允许在旧订单/来源/经济未清时恢复合法读取（原READ/TRADE分离），实际本地范围与保护须证，保原稳定身份、经济、授权/订单/Claim/预占/H/NAV/控制/风险、G/原已耗及共享预算，不双Key工作池、不重领Claim。不同UID/环境不得接管未解绑旧绑定（含停用/删密文/未知）。撤销准确绑定/凭据（含STAGED）不要求成功N3或旧账清结，未知范围保守限制全部实际依赖；安全停止不自动批量暂停/结束/撤单/改其他owner。原停用先于READ_HANDOFF/H则新交接0，原合法交接先发生则原事实与可能责任保持，旧响应不刷新新Key/当前性、不重签重发，实际平台竞态待验。停用后同账户重新使用需本人新的合法STAGED不可复用ref及有限验证，即便重新输入相同Key材料也不复活旧已封闭路径；未正向提交前绑定仍DISABLED，仅原有限验证例外可成立。

安全解绑严格独立于停用、删除密文与周期结束。按原V3受管USDT/各实际基础资产及公共BNB真实退出/清结与R10多运行扩展，须核所有实际活动/待启动/结束未知的绑定依赖、旧出口封闭、原资金/尾量/费用/占用/外单/Claim/H/取消/遗留及实际E05本人处理完成、AC-06/07准确适用完整核清及真实当前性、原本人确认；不以改分类、无运行、零余额/查无、旧ACK、删Key或旧结果代替，不清空有证无关非受管资产，不造dust阈值或自动出售/转账。已停用无READ缺新证据时保待核，必要同账户可信新Key恢复合法读取；旧已存证据只有实际仍适用才可用，不刷新旧当前性。可靠DETACHED及原封口、状态/修订/影响/回执同提交，不自动删文件/改经济/完成E05/解除独立保护；未知保原可能绑定及禁用，不新UID接管；迟到事实沿原稳定身份/原根处理，不重新领用资产/改冻结成绩。AC-10/11、J09/J10/P04及真实故障/来源/安全待验保持。

J08-4新增2功能76验收（38+38），1组3候选公开Java方法，P03累计64功能1188验收/18候选HTTP/9组38候选公开Java方法，Account 9功能288验收。静态自检PASS_WITH_NOTES：新76验收唯一连续、76行V/X映射范围，79项相关原验收实际存在核查；117项合成静态断言（初始化前提、记录长度/认证、文件可靠发布、敏感幂等、master原尝试、10种合法停用/旧I/O/登记/删除先后、删除、真实H/有限验证、绑定及安全解绑保护），非实际密码学/Java/PG/OS/真实账户测试。原AC-02/03完整正文、56验收逐字一致，仅增加导航/说明及AC-08/09；SECURITY 22显式锚点、24相对链接/9目标文件，原AC-01/04～07、P/T等原功能保持。新[J08-4-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#j08-4-closure)保真实密码学/OS/文件/目录/备份、原文件DB及停用/删除/真实交接竞态、实际跨owner绑定与多运行/公共BNB/E05安全解绑及后续恢复，Human已正式认可本批、自检PASS_WITH_NOTES、实际同步（7809738ee775d722f2f467eb5abbe93d923fab38）及J08-4-N01～03。C类具体编码、非秘密原初始化/预留及准入栅栏、三公开方法及旧ref不复活；无新增A/B决议或R11，原J08-PRE-N01～08、J08-1/2/3各NOTE、J08-3-PRE-N01～06、P01/P02 HUMAN_PASS、R01～R10、J01～J07、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02、PF-32方案A、targetCapacity=0及全部原待验保持；SECRET_STORAGE_UNVERIFIED、B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN、J06-5-N02真实工程继续开放。全部NOT_EXECUTED；J08-4当批未启动AC-10/11、J09/J10、Codex、正式迁移、P04、代码或真实账户操作。


**J08-5 A-01 HUMAN_CONFIRMED / 方案A（非R11）**：实际固定V3 ACCOUNT §6四项混用解除前提保持。S仅依赖P/Market；原ST-21/22的已RUNNING无普通恢复门NO_CHANGE不能解除A原因，PF-33～37五方法只读/纯计算/核查，原A八方法无本人解除写入。Human已确认已RUNNING准确运行可直接原恢复预览/确认，无需先暂停，混用-only不改变原模式、方向或清其它独立保护。最小四文件组织经Human授权：原正式CONTROL及43验收与P02 HUMAN_PASS保持，通过[S临时专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/CONTROL-RECOVERY.md#st-21-22-mixing-recovery)定向增补，后续获准正式迁移；[P窄参与](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#mixing-recovery-participation) PortfolioControlRecoveryApi两方法readMixingRecoveryBasis（已存只读P自有投影）及participateMixingRecovery（原本人S事务，A先锁/P后核/A原已锁资源写入）；原AccountReconciliationApi增lockMixingRelease、releaseMixing，同一实际新RC、原操作/控制、A原因与影响、S实际原回执全有全无。旧已证回执优先、异内容冲突、实质变化重新预览、未知保实际限制及原键排他核查，不能借一运行确认清共享原因或其他运行。原普通恢复若独立明确选择且实际前提成立仍按原合同，不由混用效果自动清原门。P实际必要T分量必须由原可靠影响/原消费及真实保护证明，缺证UNKNOWN；不反向读T，不新增第六Strategy经济输入或通用恢复平台。

J08-5实际完成[AC-10](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-10)、[原因及证据](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#mixing-reason)、[准确解除](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#mixing-release)、[A公开写入](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#mixing-release-api)、[AC-11](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-11)、[原责任恢复层](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#recovery-layers)、[灾后独立禁写](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#disaster-recovery)及[Account整体收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#j08-5-closure)。可靠持续混用持久准确资产/订单/占用/来源及共享依赖，不机械把单次活动/无关资产/来源不明当持续；受影响新BUY停止，独立合法退出/准确单撤及事实经济继续，客观禁写发撤0。四条件为真实停止、相关来源/余额/订单/经济可靠核清、原模式及实际其它保护允许、本人原ST-21/22明确确认；作用域绑定准确scope/原因代次与证据，公共影响尚未清不解除任何依赖运行；已证停止且共享前提齐备时只解除已明确确认运行的实际限制，其他运行/新周期不继承，保公共/旧责任及历史。直接T输入走原TR-03/PF-02影响、N3必要相关新事实与判定实际同截面/发布，T-ECON/ACK完成不恢复旧N3或清混用；无保护空窗证据则限制依赖新动作。新混用/实质否定停止证据使旧解除不适用，不以无关普通事实/旧ACK机械重置，不新增阈值/全局开关/账本。

AC-11分层：原获取/READ_HANDOFF/T-PAGE未知、已存未交、T-MERGE/P登记、T-ECON/ACK、原请求/Claim/H/取消及确定未用关闭、原work/预算/旧G/比较及等待、绑定/秘密/权限/真实来源、经济/N3、混用、各运行本人恢复、灾后独立禁写。各owner原身份、可靠分量及回执，不串行阻断独立已证处理；无Fill直接P。普通重启不新撤、不补旧轮/秒/H/候选、不恢复Claim/Permit，不重置资金、预占、计数、固定S、H/NAV；短断线有证原授权可当前合法续评估。灾后先保护全部真实发撤（含人工及取消），合法读存及已证经济独立；实际数据/存储/旧出口、来源身份/权限、缺失范围/原责任/公共/遗留与可靠经济核清及本人独立确认，实际各owner只解除已证准确原因；普通resume、解密、余额相等、旧ACTIVE或换钥不能解除。R03取消旧STOP专属ONLY_NEW，R10多symbol公共BNB不进运行NAV、不双扣/自动补充，原J04方案B/固定S及PF-32保持。无新恢复HTTP、队列、全局READY、第二授权/经济/恢复账或私表反向依赖；J09/J10/P04实际入口/编排继续开放。

J08-5静态自检PASS_WITH_NOTES：原9功能288验收重新统计、AC-10/11新增36+38共74项连续唯一及74行V/X编号范围核查，合并11功能362项、四组22候选公开方法均有唯一实际定义；全P/T原功能重新统计38/17、499/401，P03合计66功能1262验收/18候选HTTP/10组42方法（接口总数按不变原9组38方法及本批4方法差量）。Account三份主文件及本批P/S附属共138处相对链接/17实际目标文件、65显式锚点无重号；459个显式完整验收编号均可定位实际主定义（含自身与跨owner完整引用，不展开缩写范围）；实际原AC-06/07正文/76验收可逐字重构、原CAPITAL全文/85验收为完整前缀，原CONTROL Blob及43项与P02保持；四条件及准确scope/原因代次23个合成夹具通过，非真实工程。新[J08-5-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#j08-5-closure)保实际持续/停止来源与共享范围、直收/N3/P影响及当前性，A-01实际跨owner事务/本人确认/作用域/原回执/故障与P02定向迁移，分层恢复/真实平台/灾后/公共遗留与J09/J10/P04/P05工程。所有原52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、J08-PRE-N01～08、J08-3-PRE-N01～06及J08-1/2/3/4各NOTE继承，R01～R10、P01/P02 HUMAN_PASS、J01～J07保持，J06-5-N02真实工程、targetCapacity=0、B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED不关闭；全部NOT_EXECUTED。无新增A/B未决；未启动J09/J10/Codex/正式迁移/P04/代码或真实账户操作。Account整体临时编制完成不等于最终Human验收。



<a id="j09-real-lifecycle"></a>

### J09 编制前核查、Human确认与五批路线

J08-5 Account整体及实际同步8765517a3181b5fadc6baebd0bddbda960c8fcec已获Human正式认可，J08-5-N01～03全部接受、不关闭工程。J09前置完整只读核查PASS_WITH_NOTES已获认可：按实际正式设计基线读取相关V4、固定V3批准合同及现有V2历史追溯（V3固定提交中的V2部分路径不可取，不用V2替换有效V3/V4规则）；确定P周期/活动资格/经济唯一权威，T组织真实跨owner事务，S拥有快照/控制/计划/正式轮，A拥有来源/权限/核清。保持SYSTEM允许依赖及同库公开事务参与，不增业务owner。原P/T/A66功能1262验收、P02 539验收、全部原NOTE保留。五批路线及下列前置NOTE均获Human认可；普通批次仅独立准确授权，不提前扩写或修改正式P02。

| 编号 | J09实际前置承接 |
| --- | --- |
| J09-PRE-N01 | CREATE准确活动资格、真实本金/初始经济、初始应用快照及原回执原子性；无半套初始化。 |
| J09-PRE-N02 | START独立当前资格、固定计划/实际anchor、账户客观保护及旧周期影响。 |
| J09-PRE-N03 | 周期级可靠封闭、原请求/Claim/H、迟到真实事实、结束未知及原活动资格。 |
| J09-PRE-N04 | 可靠冻结截止及交还前经济、未知分量、可信估值与不可变结束摘要。 |
| J09-PRE-N05 | 公共资产/同一原占用、实际来源授权及责任交接；无重复认领/第二预占。 |
| J09-PRE-N06 | E05准确遗留责任、固定额度、真实公共影响、本人核清确认及可靠解除/待办删除未知。 |
| J09-PRE-N07 | 安全清理、原必要防重/身份不可复用/迟到范围及共享证据保护，缺证保必要原记录。 |
| J09-PRE-N08 | P/T/S/A实际公开接缝、真实共同锁序/事务/资源及J10/P04/P05和实际工程。 |

**J09 A-01 HUMAN_CONFIRMED 方案A**：REAL、SHADOW、BACKTEST目标容量为正整数最小1；不另设零容量/排空模式或固定产品最大值。容量低于实际占用合法，不自动撤销原接纳/预占/订单、强卖或释放；已接纳本笔原固定内容及实际保护继续。停止新增自动买入用原R03方向开关，关断先生效则尚未H的原请求失去新发送资格；重新开启不复活，已越H保实际责任，容量降低不是方向关断。不静默改写旧历史值。原targetCapacity=0取值待核由此收口，实际精度/支持范围及原B/容量/本笔/迟到/工程保持。实际定向落点[POSITION](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/POSITION.md#j09-a01-capacity)，J09-1 CREATE落实；P04承接两个模拟用途，正式迁移更新原各待核文字，不删改原验收保护，不新增R11。

**J09 A-02 HUMAN_CONFIRMED 方案A**：单向结束流程。初次进入结束确认前只读影响预览可取消，不改变后台；本人明确确认且可靠进入结束中后不提供撤回或恢复原周期。保有限核对及独立最终确认，未确认不自动完成，关闭页面/退出会话/重启仍按原结束操作继续，不恢复交易或释放活动资格。结束失败/未知保原活动资格及所有真实事实/原责任/客观保护和E05；不自动清仓、撤单或划转。本批仅记录已确认边界，不提前写J09-2～5实际结束功能。

**J09 A-03 HUMAN_CONFIRMED 方案A**：REAL CREATE初始总NAV回撤阈值须本人明确填写，0%＜阈值≤100%，无默认或禁用开关；实际DD按原精确公式如实保留，可≥100%，非正NAV独立，达到阈值锁存及当前可靠合格/本人恢复规则保持。仅定初始参数范围，不扩大运行中编辑权限。实际定向落点[RISK](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/RISK.md#j09-a03-drawdown)，P04按原实际适用风险合同承接，不提前增加模拟风险功能。全部技术待验开放。

| 批次 | 实际候选路线及状态 |
| --- | --- |
| J09-1 | CREATE/START、真实初始经济及活动资格、S实际固定/启动；[PF-39/40](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-39)/[TR-18/19](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-18)、[S专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-runtime-participation)、POSITION/RISK定向及本文件；已编制、自检及实际同步均已获Human认可。 |
| J09-2 | 结束进入、原旧轮/请求/Claim/H及取消路径封闭、原责任可靠续核、一次有限核对与最终影响预览；[PF-41](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-41)、[TR-20](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-20)/[TR-21](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-21)、[S专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-end-runtime-participation)及本文件；前置及授权已获Human认可，已编制、自检及实际同步均获Human认可。 |
| J09-3 | 最终可靠截止/冻结、资产及同一原占用/原根/必要遗留待办交公共、活动资格释放与回执；[PF-42/43](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-42)/[TR-22](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-22)/[TR-23](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#tr-23)、[S专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-final-runtime)及本文件；前置及授权获Human认可，已编制、自检PASS_WITH_NOTES、实际同步及N01～03均获Human认可。 |
| J09-4 | E05原身份/待办、本人按需核对、独立调整确认与处理完成、实际经济影响/固定保留及来源资格/待办安全删除；[TR-24/25](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#tr-24)/[PF-44](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-44)及本文件；前置与A-01方案A/三文件授权已确认，完整编制、自检PASS_WITH_NOTES、实际同步及N01～03均获Human认可。 |
| J09-5 | 旧明细及独立摘要本人安全清理、原身份/迟到/防重及实际有界集合；[TR-26/27](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-26)/[PF-45](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-45)、[S专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-runtime-cleanup)/[A专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#real-reconciliation-cleanup)及本文件；前置/五文件授权已确认，完整编制及[J09整体联合收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#j09-5-closure)PASS_WITH_NOTES及实际同步已获Human正式认可，J09-5-N01～03/J09-N01～02保全部原待验。 |

J09-1实际编制：P唯一稳定账户/environment/symbol活动键及有证空闲边界、准确原scope/初始化/首启权威，创建中/未知及结束中不提前放资格。P五方法readRealCycleBasis、lockRealCycleScope、lockRealCycleCapital、commitRealCreate、commitRealStart；S三方法lockRealLifecycleControl、initializeRealRuntime、startRealRuntime；原ST-17 fixSavedConfig实际末端同源保存/删除排他；T本人生效命令/原操作回执、原共同门→原操作→准确scope/control（P/S）→A→T→P资本→末端源/应用/flow，真实同库新RC全成全败，P/S内部回执非独立提交，不反查私表。显式evidence命令复用AC-05合法原公共/启动必要核对、同work及计量，预览/GET不隐式取证；无实际拟订单时不伪造AC-03 ExecutionDemand/DispatchKey，使用AC-07原真实分量与AC-01/实际来源/影响锁核、T/P原完整成员及当前性，必要真实证据不足保UNKNOWN。未建run只允许MK-10原合法非运行证据用途，不为拟配置新建持续行情；实际待START/活动scope才按真实用途登记共享需求。Account基线独立先可靠PF-05/01、一次新run INITIAL_BASELINE/来源认领及完整初始E0>0/U=E0/v=H_nav=1，初始受管base=0，公共BNB不进运行NAV；不把待核/旧持仓/历史费用/估值当本金，不重复初始流，不绕新周期专用来源。P初始/后续值区分、实际期初Spot观察摘要和原来源/原回执完整。

S初始快照与原固定interval/初始控制同CREATE可靠成立；待START独立生命周期隔离新正式轮和全部新增真实发撤，候选内部main_control初值PAUSED仅表示尚未自动推进，非页面已启动暂停；初次本人START可靠成立才RUNNING，原待START合法方向/配置保持，默认双开仅初始。START当前资格及初始/现有实际经济、来源/控制/应用/权限/客观保护/行情，必要缺证不生效；独立限制不因START自动解除，不要求每个拟订单全部可成交、样本不足走原合法缺证，不造旧轮。真实首启业务时点一次固定anchor、同原P/S/T原子集合，非ACK/客户端/重启时点，不改变interval/既有初始经济，不发撤、不取Claim/Permit/秘密材料，不补待START或漏轮，实际可靠头后原共享调度；重启未START仍待启动、已START按原本人恢复、未知查原键。A-02原后续结束保护保持。初始内部控制表示、候选HTTP路径、窄公开方法及显式准备的具体组织为C类落地，不扩大原授权。

J09-1静态自检PASS_WITH_NOTES：实际PF-39/40 12+22，TR-18/19 20+20，共4功能74项连续唯一、74行V/X编号范围核查；P/S8个实际唯一候选方法及调用，6候选HTTP/不增SSE；原POSITION69、RISK36验收与原全文可逐字重构（仅准确导航说明及定向增补），其余原功能按不变Blob继承。五份本批功能/参数文档89处相对链接/23实际目标，28显式锚点无重复，181个显式完整验收编号（含自身及原引用）可定位；检查目标存在及实际显式锚点。48组合成静态夹具（容量8、回撤配置10、回撤边界5、CREATE准入7、START准入9、原资金占用/守恒4、计划网格5）通过，非工程测试。实际修正有证空闲资格边界、绑定完整成员、末端资源顺序、MK-10合法需求及AC原work/登记结果的真实边界；不增独立数据/任务/控制/协调平台。P03累计70功能1336验收/24候选HTTP/12组50方法，原P02 539验收保持；接口与累计数量按实际本批差量及不变历史基线。新[J09-1-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#j09-1-closure)保实际唯一键/事务/锁序/故障、A实际来源权限和真实初始经济/当前性、真实参数/历史值及anchor/调度/后续责任。全原J09-PRE-N01～08、J08全部NOTE及J01～J07、R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED保持；targetCapacity=0仅原取值选择已定，工程及兼容责任保持。全部NOT_EXECUTED；未启动J09-2～5/J10/Codex/正式迁移/P04/代码或真实账户操作。待Human认可本批及实际同步，后批独立授权。


<a id="j09-2-end-entry"></a>

### J09-2 结束进入、可靠封闭与有限核对

J09-1已获Human正式认可：PF-39/40、TR-18/19、S实际初始化/首次START接缝及A-01/A-03定向增补，原4功能74验收、自检PASS_WITH_NOTES、实际同步181999e0343bb0fd593bcc8d09c5adfaf687fab5及J09-1-N01～03保持。J09-2定点前置只读PASS_WITH_NOTES获Human认可：实际远端181999e0343bb0fd593bcc8d09c5adfaf687fab5 / 完整树4e710cc458f2387a6cfae51863eb46e7a8651a91，205文件、现存四分支保持、写入0。原J09-1 74验收重新统计唯一连续；核R01/R10 E02/E04/E05、原TR-08/09/11/12、ST-20/49～51、J04、AC-05/06/07/11、P/T/S原生命周期真实接缝。Human正式认可PF-41及TR-20/21、最小P/T/S扩展、四文件白名单并授权完整编制/自检/同步，不提前最终交接。

| 编号 | 已认可前置责任 |
| --- | --- |
| J09-2-PRE-N01 | 区分意图、可靠结束禁写、旧本地路径实际封闭与最终交接，原活动资格不提前放。 |
| J09-2-PRE-N02 | 正式轮/Candidate、人工/自动交易、Claim/H、三类取消及R05替换真实先后。 |
| J09-2-PRE-N03 | 原可能H、迟到Fill/fee、真实经济应用及确定未用解除与真实终态独立。 |
| J09-2-PRE-N04 | AC-05/06/07、TR-12一次有限核对、共享预算/实际工作及真实未清分量。 |
| J09-2-PRE-N05 | 最终影响预览、本地完整集合、真实估值时效/确认影响变化、最终提交依赖。 |
| J09-2-PRE-N06 | P/S实际接口扩展、原共同事务/操作/锁序、结束未知、重启及J09-3/E05衔接。 |

J09-2 A-02实际落实：初次只读影响预览可取消、后台不变；本人准确确认并可靠进入ENDING后单向不可撤回，保持同一稳定活动键及原scope/资产/来源/占用。P [PF-41及接口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-41)拥有ENDING及原进入operation/time/保护修订；进入时点不是最终截止。原PortfolioRealLifecycleApi新增commitRealEndEntry、readRealEndBasis，原readRealCycleBasis/lockRealCycleScope/lockRealCycleCapital按END_ENTRY/END_CLOSURE_CHECK准确扩展；S原组新增sealRealRuntimeForEnd/readRealEndClosure，原lockRealLifecycleControl按对应动作扩展，见[Strategy专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-end-runtime-participation)。原J09-1方法及旧动作前提保持；T [TR-20](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-20)组织本人命令、实际T出口禁止及原操作回执。原共门→原操作→P/S scope/control→必要A→T→P资本→末端，实际同一新RC原子集合及真实头发布。安全收紧不强求正向READ/TRADE/资金/NAV/行情资格，不以缺证猜身份/旧路径；本地保护未证保持真实限制，不报可靠进入。S保最后原主控制/方向配置，实际生命周期优先，结束栅栏及原控制/执行代次失效全部新推进，不伪造PAUSE、第三主控制、每share任务或删除Candidate/原trigger；不复活H02/R05原执行资格，保原固定S/H/计划及原真实事实。

[实际旧路径封闭](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#end-old-paths)依ST-49/51、TR-08/09/11/12真实原键、相同资源/原操作排他及新RC。原旧事务、旧JVM/唯一出口能力及H前实际保护必须有证，不靠超时、interrupt、单纯epoch或关页；H在先保真实可能责任，结束先生效则无新H（包括原本人单撤/PF-32安全撤核/R05接管取消及替换），不把封未来路径等同此前未发。未知原本地T-ACCEPT、Claim、T-PAGE/MERGE/ECON、S正式轮须核实际本地效果及原保全；远端仍有效/可能H/无orderId/费用未知可保准确身份、原责任及影响。确定未用沿TR-12原T-MERGE/PF-02、TR-04/PF-03/10/13 T-ECON及准确回执/ACK，不新释放API、不伪Fill/授权流、不返已耗本金；已证独立分量继续，保余责及真实容量。进入结束中直到最终交接，真实晚Fill/fee及必要原经济/NAV观察仍归实际原运行/原根，不提前转公共、不停止真实事实或改初始值，关页/重启不恢复、不自动最终确认或释放资格。P自有资金/配置/人工锁/风险恢复及S/T原动作均核实际P生命周期，不借混用/换钥/普通resume复活。实际其他交易对、公共BNB/源及必要影响按原范围保护。

[TR-21一次有限核对](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#end-bounded-review)为原可靠END_ENTRY后一个原reviewKey/合法预算机会，先已存证据，确需取证才原AC-05 requestAcquisition/共享兼容work及真实剩余slice；保原单work/单在途、8页/12全部私有读/30s/单次≤5s/2比较、旧G至少2页、16范围/≤24h、实际共享20%/原退避及全部实际已耗。结束专用机会至多一个合法slice及实际不超过30s（C类候选，不延长原期限），不等待整个work/远端全核清，不为结束重开专用slice。无实际兼容资源/读取能力或专用有限终止不可证，复用已有实际合法工作或保明确缺证；不能以T本地到限宣称Account停止，不加新Account字段/API或反向查T；其它独立合法常规/原未清责任工作可续，旧G/晚事实不得丢。真实当时原登记/交接/预算/进度未知按原键，不重领/复位；普通GET/预览无业务写/新取数。MK-10/18/22仅实际需要的真实合法估值用途，普通策略需求可靠无依赖才释放，不停其他共享消费者。

[最终影响预览](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#end-final-impact)只读同一实际短寿命RR内固定P实际readRealEndBasis、S实际readRealEndClosure、T真实原责任及A已存实际来源/影响/核清，真实完整成员及各分量缺证分别，门外准备、不拼接跨RR页面。confirmable需可靠进入/旧路径实际封闭、本地原事务效果及原可能责任可完整保全、一次有限核对实际结束/不可取及真实影响可表达；不强求远端全部终结/费用全部已知，不能让本人接受未知代本地证据。按E04/PF-41真实交还前清点、原本金/实际流/现金盈利与完整净收益/双成本、logicalBuy真实余量去重、实际订单/可能H/原占用、NAV/最大回撤及本期真实BNB费用，公共BNB不进NAV，期初/期末Spot参考真实时点及覆盖，估值盈亏未扣未来卖费，未START不造时长/成绩；MK-18当前成交最坏年龄严格<3s，A实际余额/锁定<5s等原时效，缺最新观察可真实展示最后可信历史值及缺证，禁止填0/后来价格。绑定准确原本人会话/期限、原结束身份、真实作用域/成员/归属/责任/完整性及实际保护/头；普通有效价格显示波动不机械重确认，实质数量/归属/责任/影响或已知变未知重预览。最终实际截止/可信值、新RC及全部冻结/交接/活动释放的写入由J09-3另授权编制。本批不建最终确认命令、冻结摘要、E05待办/额度、资金交接或清理。

J09-2静态自检PASS_WITH_NOTES：原三份LIFECYCLE全文可逐字重构（P/T仅新增导航行及功能正文，S仅追加），J09-1原74验收保持；PF-41 22、TR-20 25、TR-21 27共3功能74新验收连续唯一，合并148项唯一连续，新74行V/X编号范围及实际重点语义定点核；P/S新增4方法唯一实际定义及调用、原组和原方法签名不另计，3候选HTTP。三份功能文档84处相对链接/22实际目标文件、32显式锚点无重复，原链接50处按不变目标证据继承，39处新增或受影响链接实际核查，148显式完整验收编号可定位。65个合成静态夹具（进入11、H边界6、未用解除6、一次核对9、预算8、最终预览11、确认影响8、进入保持1、持仓去重1、估值4）通过；非实际Java/PG/N1/源/并发或工程验收。实际自检修正未H全未用与真实部分成交分支、本地事务未知与外部缺证、T有限等待与Account实际出站终止的区别。P03累计73功能1410验收/27候选HTTP/12组54方法（按不变基线及本批差量）。新[J09-2-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#j09-2-closure)保真实栅栏/共同门/原H及全部旧路径故障、一次有限机会/真实来源及原经济闭包、最终预览/真实截止和后续实际交接/资源。全部J09-PRE-N01～08、J09-1-N01～03、J09-2-PRE-N01～06、J08各批及原全部NOTE、J01～J07、R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景/539验收、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED保持；A-01/A-03已确认及真实表示/兼容工程保留。无新增R11或未确认实质A/B，全部NOT_EXECUTED。待Human认可本批及实际同步；未启动J09-3～5/J10/Codex/正式迁移/P04/代码/真实账户操作。


<a id="j09-3-final-handover"></a>

### J09-3 可靠最终结束、冻结摘要与公共交接

J09-2全部成果/实际同步ad84f47ac1b4db69376925e97909b593d4cf94e5及J09-2-N01～03已获Human认可。J09-3定点只读前置PASS_WITH_NOTES获Human认可：父基线ad84f47ac1b4db69376925e97909b593d4cf94e5、完整树72f41db524d354baeb72dd13dc611a0301576c35、205文件、四现存分支前后保持、J09-1/2原148验收连续唯一、9组合成经济夹具通过、写入0。原R01/R10 E02/E04/E05及B01/MC-01、固定V3原经济/N3、PF-01/03/06/10/13/17～25及TR-03/12、S/J04/H02、原生命周期接口实际核；Human确认PF-42/43及TR-22/23、最小P/T/S/A接缝及五文件白名单并授权完整编制/自检/同步。

| 编号 | 已认可前置责任 |
| --- | --- |
| J09-3-PRE-N01 | 最终本人确认、实际截止、原真实保护/头及完整成员、未知与活动资格。 |
| J09-3-PRE-N02 | E04不可变摘要、交还前经济/NAV、未START时间、估值/缺证。 |
| J09-3-PRE-N03 | 公共资产、真实来源/授权类别，防重复认领、虚假回款及复投。 |
| J09-3-PRE-N04 | 同一原reservation、固定额度、真实消耗及超额影响、遗留身份唯一。 |
| J09-3-PRE-N05 | 原根/已应用分量/消费修订、迟到事实与冻结成绩分离。 |
| J09-3-PRE-N06 | P/T/S/A真实事务、最终旧阶段终止、共享资源及J09-4/5真实责任。 |

[PF-42](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-42)及[PF-43](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-43)为P实际唯一冻结/归属/经济/资格权威，原PortfolioRealLifecycleApi增加prepareRealEndHandover（门外纯准备）、commitRealEnd（同真实新RC唯一P参与），原读取及scope/capital锁核增加FINALIZE_PREPARE/END_FINALIZE，原CREATE/START/END_ENTRY/END_CLOSURE_CHECK完整保持。S原StrategyRealLifecycleApi增加finalizeRealRuntimeEnd，原读/早序锁核对应扩展，见[最终终止专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-final-runtime)；旧H/固定S/实际trigger/原控制/计划/快照/历史及必要安全证据真实保留，以真实P/S终止边界永久封闭旧管理、不重置H或建新阶段、不因实际未清订单而恢复。T [TR-22](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-22)新增独立POST cycle/end/finalize，复用TR-21最终预览与原TR-18结果查询；真实原END_ENTRY及ENDING、本人最终确认、完整本地闭包/原本地事务结果、可保全实际全部责任/当前性，远端未核清允许保真实未知，不另开启专用有限核对。普通合法价格波动不机械重确认，实际数量/归属/原占用/来源/未解完整性/影响实变重预览。不得以缺证猜身份或借结束解禁/解绑。

[实际最终事务](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#real-final-transaction)：原共门→原最终operation→P/S scope/control→必要A源/影响→T原请求/Claim/H/取消/事实/legacy稳定身份及完整资源→P公共/运行资本→实际末端全序；门外固定完整RR截面、真实原非DB保护与实际证据、P纯准备/准确必要集合；新RC重新核实全部真实当前性及本人确认，资源变化退出重取。T先取得实际遗留身份/锁保护而不填猜测额度；可信实际截止核原时间顺序、非未来/时效，S最终终止，P commitRealEnd写冻结/资产及原占用/来源/原归属与原活动键释放及暂定回执，T按P本事务实际额度及原预定身份在既有资源中写必要待办/原影响与原最终回执；外层一成全成。禁止P后序再取T锁、各owner另COMMIT、网络大事务、先释放后补待办、分批半交接。实际截止/保护发布未知保原操作、活动资格及两侧可能影响，真实外部事实可存及待交，不猜归属；同一原排他/真实旧路径/new RC核P/S/T完整集合，原可靠结果优先、不二次冻结/交接/释放或释放同symbol新owner。可靠终态后临时打印及不再需要的策略/行情引用由实际owner门外安全释放，失败不复活旧run、不删可靠历史，保其它共享消费者。

[E04](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#real-end-snapshot)一次不可变真实交还前汇总：准确周期、createAt/firstStartedAt?/endEnteredAt/真实endedAt及实际持续时间（含暂停/关机，未START无首启/时长及虚构绩效）、实际初始本金及真实增减/资金分类/期末现金和资产、完整已实现净收益区别现金盈利、余仓logicalBuy去重/数量及双成本、真实适用估值及未扣未来卖费的估值盈亏、真实已知订单/可能请求/原占用及未核影响、独立NAV/最大可信回撤、实际本期BNB原币费及历史价值、R01期初/期末Spot观察原时点/覆盖/缺证。最终可信非流观察沿原PF-17/18 E=M+Q×p−L、精确U/v/H_nav/DD及真实前态；公共BNB不入NAV，非正值如实、合法零规模不除0，未知不补造新锚。截止估值按MK-18/22实际年龄严格<3s，Q确证0则市值0且无其它依价分量不强取价，成本未知独立；期末账户缺当前可留真实最近可信历史观察及缺证，不假外部原子/后来价。endedAt非进入、预览、事务开始或ACK时点，真实时钟及实际线性化待验；时间顺序不证不造可靠时长。冻结后所有真实迟到/更正及公共核清/历史清理均不回改摘要，无事后结算报表。

[公共交接](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#real-end-asset-handover)真实全部剩余资产及未清保全，原所属/公共/他run及BNB隔离，真实数量守恒；非外部流/减资F/零规模锚，不虚构卖出/回款或增加资产。PF-06实际来源/认领与剩余量：可靠原现金本金可核活动/新初始化；结束留存盈利（含先前合法退出公共且真实仍在、原来源可证的本周期部分）及旧持仓/旧卖后可信净款仅新初始化，未START仍活动；旧买单释放依原来源，未核/占用/非USDT估值不授权。不能借结束重分类他run盈利/已消耗款或重复认领。原E05固定额度以实际交接时未清责任/已消费为依据，P唯一原reservation或原真实影响转公共，非第二预占；实际locked及同一保留按有证并集O=L+R−I+D，实际消耗/费用照存、固定额度不自动缩减、超额度真实独立未反映负担保护，不能把固定量当真实冻结/返款或侵占其它运行。实际可用资源上界max(0,total−O)，原来源资格另核。无逐单BNB硬预占。旧logicalBuy不伪造全清、不继承新容量。

[原根路由](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#real-end-root-routing)保持真实root/ComponentKey/known/final/appliedComponents、原已应用目标及消费修订/必要前序和待交；原scope不变且当前管理归属独立。结束前可靠已应用入交还前经济；原可靠已存未应用及未证目标按原保全转公共；本地COMMIT未知先核真实效果，不能混作远端缺证。结束后TR-03/04、PF-02/03/04实际最后归属及当前头须重核，旧prepared不可跨截止写旧经济；同根已应用不归零/复制根，重复效果0、有证后继delta=targetNew−appliedTarget；旧businessAt亦只处理当前公共/实际受影响运行影响，不重算冻结。真实原币费/净款/来源继续，纯旧历史成本/BNB历史价值不要求重算；不以当前symbol/查无猜旧单归属，旧ACK不清新影响。

[TR-23 LEGACY](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#tr-23)新建只含初始责任建立；T内部prepareLegacyHandover/persistLegacyHandover（非新增公开Java/HTTP），一实际原目标责任/原请求与准确复合orderId或未知clientOrderId唯一，取消与同目标关联，不增第二预占。已完整核清/证未H且确定未用沿原TR-12不造远端遗留；有效/partial/可能H/撤中未知/终态未清费或资产影响保必要待办或真实原公共责任，非订单差异仍A/P机制。T保存必要原事实/已应用与P同一占用/保留引用，不另算额度；以后有证orderId补同一legacyId、别名冲突不强合并且保不同原请求的独立可能责任。晚事实沿T-MERGE/PF-02/T-ECON准确原映射/影响，无待办不等无责任，不因重复旧事实重新建立已处理待办；必要真实后继保护不依赖待办存在，后续实际处置由J09-4已落实，历史安全清理由J09-5承接。遗留待办不随摘要/明细级联删除，原必要防重、来源/身份/原证据未证不删；不复制旧投资成本/永久待办历史，不新增遗留发撤改/自动替换/专属监控。J09-3当批不编制本人按需核对/额度调整或解除/待办删除；后由J09-4落实。

J09-3静态自检PASS_WITH_NOTES：原三份LIFECYCLE正文可逐字重构（P/T加导航及正文，S只追加），J09-1/2原148验收完整；新PF-42 22、PF-43 24、TR-22 24、TR-23 22共4功能92验收，合并240项连续唯一，92新行V/X编号范围检查及重点语义定点核；3新增公开方法各唯一实际定义及调用，1新增候选HTTP；四份功能正文135处相对链接/25实际目标、52显式锚点无重复，原84链接按不变目标证据继承，60新增或受影响链接核查，240显式验收编号可定位。83个合成夹具（最终准入16、截止6、估值8、NAV4、交接3、来源12、占用10、原根差额5、遗留选择10、别名3、原子模型6）完整通过；第一次脚本因最后模型使用环境不支持的structuredClone中断，改兼容复制后全部重跑通过，非真实Java/PG/并发/交易所/故障验收。实际自检修正P额度输出与T待办的循环前置、真实时间顺序、Q0与未知成本独立、可用上界术语及别名冲突责任保持。累计77功能1502验收/28候选HTTP/12组57方法按不变基线与本批差量。新[J09-3-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#j09-3-closure)保实际时间/原子事务/活动键及性能、E04原根/来源/占用/迟到影响、真实遗留身份/原保留及J09-4/5/J10/P04/P05。全部J09-PRE-N01～08、J09-1-N01～03、J09-2-PRE-N01～06/J09-2-N01～03、J09-3-PRE-N01～06、J08各批/前置及J01～J07全部NOTE、R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景/539验收、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED保持；A-01/A-03实际参数与兼容责任保持。无新增R11或未确认实质A/B，全部NOT_EXECUTED。当批待Human认可；现Human已认可本批、实际同步及N01～03（8573548b9b8d0397833e2c379882ad57be3106ee）。当批未自动启动后批。


<a id="j09-4-legacy"></a>

### J09-4 遗留本人核对、独立调整/完成确认及实际责任

实际父基线[8573548b](https://github.com/ddqqbb/qsp/commit/8573548b9b8d0397833e2c379882ad57be3106ee)，206文件完整未截断树1b570d9e58761250cd0954c06f1c8991eea7a2b6。Human正式认可J09-3成果/NOTE/同步及009只读复核，J09-4定点前置PASS_WITH_NOTES及以下6项、最小P/T/A接缝/三文件白名单；先独立确认A-01，再另行授权本批DOCS_ONLY完整编制、自检及正常快进同步。仅Trading LEGACY.md、Portfolio LIFECYCLE.md及本文件；其它文件/分支保护。原TR-23、PF-39～43完整正文及J09原240验收不改，全部继承责任保持。

| 编号 | 已认可前置责任 |
| --- | --- |
| J09-4-PRE-N01 | 原遗留稳定身份、无orderId、真实别名、取消关联及实际后继责任。 |
| J09-4-PRE-N02 | 原Account有限获取、R/C/G、真实必要核清范围、E03证据修正及当前性。 |
| J09-4-PRE-N03 | 真实终态、partial、逐费、净款、已应用分量及公共来源资格。 |
| J09-4-PRE-N04 | 固定保留与实际消费分离、本人调整/完成授权及原占用并集。 |
| J09-4-PRE-N05 | P/T同一真实事务、实际原回执、未知恢复及待办安全删除。 |
| J09-4-PRE-N06 | 新后继与重复旧输入区分、必要安全证据、资源轻量化及J09-5衔接。 |

<a id="j09-4-a01"></a>

**J09-4 A-01（非J09总体A-01） HUMAN_CONFIRMED 方案A**，实际唯一落点[TR-24](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#legacy-user-contract)及[PF-44](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#legacy-resolution-target)：本人按需核对与固定保留额度调整确认分离；按需核对沿原事实及经济链可靠处理真实影响，不自动调整或解除固定保留。只有确证原必要责任、实际公共影响及来源条件充分，并经本人明确确认才按P实际权威调整；仍有必要责任保待办及实际保护。全部必要责任可靠核清后另行本人确认处理完成，同一真实事务完成原保留解除、必要公共影响及资格、待办安全删除和原回执。接受必要时多一次确认，复用同一详情和确认组件，不增加独立调整页面。禁止任填额度、自动解除或借调整为零绕过最终确认，不新增R11；正式迁移时准确纳入原E05合同，所有技术待验保持。

[TR-24](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#tr-24)新增显式单笔POST /api/trading/legacy-orders/{legacyId}/reconcile及POST同前缀/resolution/preview；真实准确REAL稳定账户/环境/symbol/legacyId/当次责任，先原TR-12本地事实/回执、AC-01及P原应用，缺证才门外AC-05 requestAcquisition/readAcquisition合法PUBLIC_ACCOUNT原需求，复用单账户单work、预算、覆盖/旧G/退避及真实READ_HANDOFF；不新建A方法或专属后台任务。原AC-06/07同RR/新RC、真实外部边界及E03证据修正继续，归属选择不代经济及本人完成；J10通用E03本人HTTP与页面列表/组合GET后续。真实终态/partial/取消/可能H/逐费/净款/原本地提交、原应用与源资格独立；有证独立事实照原链应用，不等待本人确认、不改固定保留或冻结绩效。预览只读实际已存A/T/P依据和P纯准备，绑定真实影响、当次身份/成员、本人session及期限；实质变化重预览、真实新鲜度另核，GET/preview/结果查询不取网、不持久在线锁。

[PF-44](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-44)原PortfolioRealLifecycleApi 9→11新增prepareLegacyResolution（短RR固定后门外纯准备）及commitLegacyResolution（TR-25同一真实新RC），原9方法保持。P唯一确定原固定控制分量/实际消费/真实责任、占用并集O=L+R−I+D、实际来源/资格及其影响；普通TR-12关闭/经济事实/ACK/N3不自动解除固定限制。ADJUST证据充分且本人确认、仍有责任保待办，不以整笔归零代COMPLETE；无真实固定额不造正额或虚构reservation，真实D/UNKNOWN及独立负担保护。实际已耗不返，不双扣locked/已反映费，不建BNB硬预占；原旧卖/退出持仓可信净款及结束留存盈利仅新初始化，旧买按原来源，待START仍活动；不重算旧成本、收益/NAV/H或历史BNB等值，不产生新流或自动授权本金。实际新未清负担即时保护，原根与已应用/消费修订保持。可靠原经济应用先行，本次确认只在已证必要集合内更新原保留及相应公共资格/影响，不再次应用旧Fill/fee。

[TR-25](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#tr-25)新增POST同前缀/resolution，mode=ADJUST/COMPLETE绑定完整本人预览及真实当前性；复用TR-18已有GET /api/trading/real-cycles/operations/{operationId}，只扩展operationDomain=LEGACY和准确legacyId/原账户/symbol身份及原操作回执，原scope purpose仍REAL，已删待办/摘要不阻合法原结果读取。T组织原共同门→原operation→必要scope/control→A原读及短核→T原请求/事实/别名/legacy稳定键及当次成员→P公共/实际受影响资本及末端全序→P实际参与→T更新或安全删除及回执，同一外层可靠COMMIT。真实前序和完整集合不可证退出重准备；P不反向取锁/私表、不另COMMIT，不能先解除再补待办。全部必要责任/实际影响及安全证据确证且本人COMPLETE才删，保必要原事实/原身份/原根/应用/来源/回执及防重引用，不另建永久已处理待办表。未知按同键实际排他、旧迟到路径封闭及新RC核完整原结果；查无待办/R0/余额相等不证明已成或未成。已可靠原结果优先、异内容冲突，不换键/补偿重复释放；实际独立事实继续。

[真实后继](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#legacy-successor-responsibility)：重复/旧祖先效果0，不复活待办；可靠仅独立费用差额而已核清不造待办；真正新必要未清订单责任沿T-MERGE同事务P影响登记、稳定原身份及可证原legacyId映射保持/恢复当前待办，真实新当次责任修订/成员区别原已完成范围，不复制第二reservation或自动恢复旧固定额。真实P保护按实际原责任/独立负担，后续确认绑定当次责任；旧完成结果只证明原操作，不清新责任。独立新人工单/非订单差异仍原公共路径，未知身份/后继或防重证据不足保实际可能影响，不猜或重放。J09-5另核安全明细/摘要清理及实际保留，不以删待办证明可删全部历史。

J09-4静态自检PASS_WITH_NOTES：两份功能原文通过逐字重构（仅新增3条目录导航及追加正文），原PF-39～43 102项、TR-23 22项及未修改T LIFECYCLE 116项，共240项原验收保持；新增PF-44 26、TR-24 24、TR-25 30，共80项，合并320项连续唯一，80新行V/X编号范围检查及重点语义定点核；2新增公开Java方法各唯一实际定义及调用、3新增候选HTTP各唯一实际定义；两份功能正文85处相对链接、36个显式锚点无重复，新链接30处/11实际目标全部核验，原55处按原有效证据及原锚点保全继承。合成参考夹具80项（确认准入20、占用12、来源8、原根差额8、后继/身份8、原子模型13、有界预算11）全部通过：首轮76项通过，其中预算7项为合并示意，改为11项按数据页/非页读/比较尝试分别验证，另外69项原结果保持；不是实际Java/PG/交易所、并发、限流或故障测试。静态脚本首次因正则转义语法错误未运行，修正后完整执行通过。正文自检修正P准备的RR与锁外计算边界、最后P投影与普通经济应用的区别、操作域不混REAL scope、待办事实更新与自动删除区别、已删除待办的原ID定位。P03累计80功能1582验收/31候选HTTP/12组59方法按原不变基线与实际差量。新[J09-4-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LEGACY.md#j09-4-closure)保真实取证/N2/N3/实际费及原责任、原固定保留/来源与真实P/T原子事务/未知、真实后继与安全证据及J09-5/J10/P04/P05。全部J09-4-PRE-N01～06及J09前置/1～3全部NOTE、J01～J08全部前置/批次NOTE、R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED及原技术待验保持。J09总体A-01实际表示/历史兼容及A-03运行中权限保持；无新增R11或未确认A/B。全部工程NOT_EXECUTED。当批待Human认可；现Human已认可本批、A-01实际落实、实际同步及N01～03（46259424145700bb5bbab902073f0c6bcc083ea9）。当批未自动启动后批。


<a id="j09-5-cleanup"></a>

### J09-5 旧明细及独立摘要安全清理、J09整体收口

实际父基线[46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)，206文件完整未截断树34f0de4e4b090d2c4eefa83d9bfaae50a576a0cd。Human认可J09-4完整成果/A-01实际落实/NOTE及实际同步，正式认可J09-5定点前置PASS_WITH_NOTES及以下八项、TR-26/27及PF-45候选功能、最小P/T/S/A接缝及五文件白名单；按005/008明确授权DOCS_ONLY完整编制、自检、J09整体联合收口及实际同步。仅Trading/Portfolio/Strategy LIFECYCLE.md、Account RECONCILIATION.md及本文件；原J09 320验收及原正文/全部原合同、正式P02、其它文件与分支保护，不新增R11，不自动启动后批。

| 编号 | 已认可前置责任 |
| --- | --- |
| J09-5-PRE-N01 | 可靠ENDED、原冻结及交接证据、永久旧路径封闭与清理状态独立。 |
| J09-5-PRE-N02 | 独立摘要删除、曾可靠保存与当前存在性区别，不重建摘要。 |
| J09-5-PRE-N03 | 原真实根、已应用分量、逐费、后继及重复事实处理安全。 |
| J09-5-PRE-N04 | 原身份、Claim不可复用、原保留、遗留待办及必要原操作回执。 |
| J09-5-PRE-N05 | 公共资产、来源资格、共享账户观察及真实影响保护。 |
| J09-5-PRE-N06 | S快照/历史/固定引用、复制竞争、其他运行及共享行情。 |
| J09-5-PRE-N07 | 有界安全删除集合、真实同库事务、实际锁序、未知及资源待验。 |
| J09-5-PRE-N08 | J09原320验收保护、整体联合收口、J10/P04/P05接续及全部工程待验。 |

[TR-26/27](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#tr-26)实际新增四候选HTTP：原cycles/{businessRunId}/cleanup/preview、cleanup、summary/delete/preview、summary/delete（POST）；复用TR-18原结果查询，LEGACY原域保持。本人明细清理与摘要删除独立模式/预览/确认，稳定历史账户/环境/scope及真实权限，不要求当前READ/TRADE或活动run；不借清理恢复绑定/真实写。可靠ENDED、唯一截止及曾冻结、全部资产/必要责任实际交接、活动资格已释放及旧交易/计算/恢复/迟到业务写路径永久封闭为准入。真实未清远端责任可独立存在，不强制清仓、撤单、解除遗留或旧成绩完整。真实合法晚事实仍按原根处理，不以旧路径封闭拒事实。摘要已可靠生成后合法独立删除时，原生成/删除/终止及交接证据可核即可清明细；摘要查无/不可读取不猜合法删除或原结果。DETAIL_CLEANUP保冻结摘要值，SUMMARY_DELETE仅准确P原摘要及无其它依赖专属内容，不附带S/A/T明细删除；必要安全依据只在摘要时同事务承接必要真实值或拒删，不复制/重建冻结摘要。原普通30×24h结束摘要条件清理不适用REAL冻结摘要，备份仍按原合同，不承诺物理数据全清。

[PF-45](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#pf-45)在原PortfolioRealLifecycleApi增readRealCleanupBasis/lockRealCleanupEvidence/commitRealCleanup（11→14），原read及scope/capital锁核定向扩展；P保可靠终态/实际交接/曾生成及独立清理状态，原公共归属/资产、同一固定保留与消费、原root/ComponentKey/已应用及准确consumedRevision、真实原费项/后继、实际未清及来源认领/剩余资格必须可靠承载。真正不再必要旧资本/持仓成本/NAV/风险等方可进入安全集合；未证原安全最小保留则保原记录，不建第二公共基线/永久逐笔档案或凭hash/时间/最大ID/余额/空待办删除防重。原T真实请求/Claim/不可复用、真实复合身份及有证别名、取消/实际Fill/fee与待交/ACK/原结果保护；TR-23～25当前遗留及原占用独立，不在清理内解除或删除。旧重复及祖先差额0，有证后继按真实目标差量，原已应用/身份未证则待核保护、不从0重放或猜非受管；真正新未清沿同一原身份及实际当次责任承接，旧清理/完成回执不清新责任。来源类别/剩余/认领保持，清理不产生资产/经济、资金授权或活动资格变化。

[S专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-runtime-cleanup)原StrategyRealLifecycleApi增readRealRuntimeCleanupBasis/lockRealRuntimeCleanupEvidence/commitRealRuntimeCleanup（6→9），原早序control锁核定向扩展。仅旧不再必要的固定快照/关键轮/计算/H/状态等，保实际原请求/恢复及当前依赖、终止及原旧不可复活证据；与原快照复制在同一准确snapshot资源竞争，清理先拒后来复制，复制先可靠新源独立保。策略源/其他REAL/SHADOW/BT、共享固定内容/行情不删，临时打印及原固定引用由原owner按原安全条件门外释放，不以临时释放证明正式依据可删。 [A专项](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#real-reconciliation-cleanup)原AccountReconciliationApi增readRealReconciliationCleanupBasis/lockRealReconciliationCleanup/commitRealReconciliationCleanup（10→13；Account原四组22→25方法，11功能362验收保持），仅确证专属旧scope且无实际安全用途的旧核对明细，保稳定身份/绑定/来源观察/实际R/C/G、work/预算/待交、归属解释、当前影响及必要防重，不删秘密或共享源、不自动解绑/核清或恢复。SUMMARY_DELETE只在实际必要时读/锁核S/A安全证据，不调用其明细清理写。

[真实清理事务](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#real-cleanup-transaction)：门外短同RR固定各owner自有实际候选、全部实际必要引用/保留闭包及真实资源段，锁外准备本次可确认有界安全DeleteSet及ProtectedSet/未纳入范围；不能证依赖全集保相应记录，实质集合/确认影响变化重预览。REAL共同门→原operation→P/S必要旧scope/control→A原来源及实际必要全部A资源→T原责任/事实/legacy及成员→P资本→实际末端全序按各owner窄资源段锁核→所有必要保护齐备后按真实引用依赖的安全owner顺序执行各自删除/保留及原回执。不得后序补锁、跨私表或CASCADE绕过，真实FK/隐式锁/整块删除顺序不证则保相应记录或重准备可证独立范围。仅同一已确认有界集合、同一真实外层COMMIT；超短门资源退出重准备，禁止确认后自动缩/扩大实质范围或跨提交后台删除。保原ENDED/全部已发生经济/当前占用/源授权/新owner及实际影响；真实必要引用/成员头依原保护发布，不清无关限制。原未知同键实际排他/旧写路径封闭、新RC核完整参与删除/保留、原回执及真实保护，不凭查无/计数/ENDED单行断言；可靠原结果优先，异内容冲突，失败不恢复旧周期；合法历史读取与异常缺证及原操作结果独立，GET不取证/清理/重建。

J09-5及J09整体静态自检PASS_WITH_NOTES：P/T原正文去新增目录与当批正文可逐字重构，S/A原全文为完整前缀，LEGACY原Blob不变；原320验收全部保留，新增TR-26 34、TR-27 18、PF-45 28，共80项，J09累计17功能400项连续唯一（P7/156、T10/244），80新行V/X编号范围检查通过；新增9公开方法实际定义及T调用定位、4候选HTTP唯一主定义；整体17候选HTTP实际入口及P14/S9/A13三实际组36方法唯一主定义核对通过（首次清单将S原sealRealRuntimeForEnd误记为enterRealRuntimeEnd，实际正文原名不变，按真实定义修正检查并通过）。四份业务正文256处相对链接/86个显式锚点，原锚点完整且各文内无重号；65处新增功能/导航链接及15实际目标全部核验，原191处依原证据及不变锚点继承。合成参考夹具最终99项（可靠准入16、独立摘要10、候选/保留闭包12、确认当前性7、原根差额12、来源/占用8、真实后继6、快照/资源6、原子模型18、空安全集合状态4）全部通过；首轮92项通过，15项原子简化模型替换为18项按键独立原回执模型，新增空集合4项，其他77项保持。均非真实Java/PG/FK、来源、并发、事务、资源/故障测试。实际自检细化SUMMARY_DELETE仅S/A必要只读锁核且无清理写，以及原T目录当前累计与J09-1历史计数区分；C类实际末端资源段窄锁核与写入分离，真实顺序及物理约束D，不新增B类分批平台。P03累计83功能1662验收/35候选HTTP/12组68方法按原有效基线及实际差量。J09纵向实际功能及新增[J09-5-N01～03/J09-N01～02](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/LIFECYCLE.md#j09-5-closure)保真实可靠终态/独立摘要/身份与防重/实际保留、共享引用/复制竞争、真实P/T/S/A同库事务/FK/锁序/资源/未知、五批纵向真实工程及J10/P04/P05衔接。全部J09-PRE-N01～08、J09-1～4各前置及各批NOTE、J09-5-PRE-N01～08、J01～J08全部前置/批次NOTE、R01～R10、P01/P02 HUMAN_PASS、原52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED及全部原开放工程保持；E05-N04不关闭，不承诺缺证时清空旧历史。J09总体A-01～03及J09-4 A-01均HUMAN_CONFIRMED实际落实，保历史兼容/真实表示/原容量及运行中参数权限。无新增R11或未确认A/B，全部工程NOT_EXECUTED，待Human认可本批及J09整体收口/NOTE/实际同步。非P03整体验收；未启动J10、Codex、正式迁移、P04/P05、代码或真实账户操作。 009 Human已正式认可J09-5三功能80验收、S/A实际安全清理参与、99项有效合成夹具及J09整体17功能400验收联合静态收口PASS_WITH_NOTES、实际同步及远端回读（c6b31b4672bbab314c25a8630b3eb9ef4a07b539），接受J09-5-N01～03/J09-N01～02，J09整体编制正式收口。此认可发生于原提交后，本次获准J10-1同步准确补记；全部原合同、验收及工程待验继续开放，不作P03整体Human验收。

<a id="j10-query"></a>

### J10 编制前定点核查、Human认可及候选六批路线

009已实际读取P/T/A十四份功能正文并重新统计P45/655/14HTTP、T27/645/21HTTP、A11/362/0HTTP，共83功能1662验收、35候选HTTP及12组68公开候选Java方法；全部功能/验收编号唯一，工程NOT_EXECUTED。J09整体实际17功能400验收及17候选HTTP，P/S/A三组原14/9/13方法。009完成J10前置只读核查PASS_WITH_NOTES，Human已明确认可以下八项及保留六批候选路线，当时未授权J10-1，不修改仓库；此确认由本次授权同步补记，不重复整轮核查或改变原已认可规则。

| 编号 | 认可的前置责任（原合同及全部待验保持） |
| --- | --- |
| J10-PRE-N01 | 原owner权威及既有接口复用，禁止反向依赖及第二业务投影。 |
| J10-PRE-N02 | 公共首页、固定交易对窗口及实际scope隔离。 |
| J10-PRE-N03 | 真实经济、订单、生命周期、历史及原操作结果查询。 |
| J10-PRE-N04 | Account身份、凭据、绑定及安全本人操作。 |
| J10-PRE-N05 | 原有限核对、E03受控归属及实际经济闭包。 |
| J10-PRE-N06 | 灾后保护解除、逐运行恢复及真实动作许可分离。 |
| J10-PRE-N07 | 有界REST/SSE、分页、打印、UX/PERF/OPT及资源。 |
| J10-PRE-N08 | P03原83功能1662验收保护、整体联合收口及后续衔接。 |

| 批次 | 候选范围及真实状态 |
| --- | --- |
| J10-1 | Portfolio活动/历史周期及冻结摘要、logicalBuy/share/持仓、必要资金流/经济/NAV历史、原本人操作结果；[PF-46～49](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md)，完整编制、自检PASS_WITH_NOTES及实际同步回读已获Human正式认可，接受J10-1-N01～03，工程待验保持。 |
| J10-2 | Trading权威查询：实际订单/原请求/逐Fill及fee、真实执行阶段、遗留待办及原本人操作结果；定点核查PASS_WITH_NOTES/J10-2-PRE-N01～08、TR-28～32、PF-44窄读接缝及三文件白名单获认可并授权；[完整编制](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md)、自检PASS_WITH_NOTES及实际同步回读已获Human正式认可，接受J10-2-N01～03及独立演示分支保护。 |
| J10-3 | Account安全本人入口：准确身份、凭据暂存、有限验证、绑定、同账户换钥、停用、密文删除及安全解绑；定点核查PASS_WITH_NOTES/J10-3-PRE-N01～08、AC-12～16/TR-33/34及最小A/T/P接缝、四文件白名单已获认可并授权；[A本人入口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-12)/[T绑定及解绑](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/ACCOUNT-BINDING.md)完整编制、自检PASS_WITH_NOTES及实际同步回读已获Human正式认可，接受J10-3-N01～03及本批C类组织。 |
| J10-4 | Account核对及E03修正：公共本人按需核对、真实获取/核清进度、差异与证据及受控归属确认；定点核查PASS_WITH_NOTES/J10-4-PRE-N01～08、AC-17～19/TR-35/PF-50及最小A/T/P接缝、五文件白名单已获认可并授权；[A公共核对](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-17)/[差异及原结果](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-19)/[T归属](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-35)/[P归属](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-50)现有完整编制及独立只读联合复核PASS_WITH_NOTES、162项独立合成参考断言、完整Tree/五文件回读、J10-4-N01～03及现有成果保护均获Human正式认可。 |
| J10-5 | 灾后独立保护解除：实际安全证据、原owner责任、必要本人确认、真实未知及唯一出口保护；定点核查PASS_WITH_NOTES/J10-5-PRE-N01～08、AC-20/TR-36及最小A/T/P/S接缝、六文件白名单获认可；J10-5-B01方案A独立HUMAN_CONFIRMED并授权编制；[A灾后证据](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-20)/[T独立解除](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-36)及P/S必要接缝完整编制、自检PASS_WITH_NOTES、165项合成参考断言、实际同步回读及J10-5-N01～03已获Human正式认可。 |
| J10-6 | 页面、SSE及P03联合收口：定点前置PASS_WITH_NOTES、J10-6-PRE-N01～08及八文件白名单获Human认可并正式授权；[PF-51](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#pf-51)/[TR-37](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#tr-37)/[AC-21](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-21)、[ST-18](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/CONTROL-RECOVERY.md#st-18-control-summary)、三模块README及[联合收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/README.md#joint-closure)完整编制；新增3功能67验收5SSE，73项参考断言通过，J10/P03联合静态自检PASS_WITH_NOTES，实际同步回读及61项独立补充参考断言均获Human认可，J10/P03临时稿联合编制正式收口。 |

保原公共首页为前端组合，不设后端公共聚合业务owner/第二经济投影/通用聚合服务。Account页面集中本人操作不反向依赖T/P；跨owner绑定/解绑由Trading原事务组织，订单E03归T、无Fill外部流E03归P、A保原身份/凭据/来源/核清；持续混用复用ST-21/22，不造一键解除。灾后独立保护、账户核清、逐运行恢复及具体动作许可分离，不设全局READY/启动/批量恢复/交易。5秒普通显示、每资源最多一GET在途、共享预算/退避、隐藏详情按需；REST权威/SSE变化提示、动态keyset和真实单页准确、缺口有界重读、不追逐条补偿、ST-56～59临时打印最多120完整PrintBlock、不隐式取证/写入/恢复/清理，全部UX-01～04、PERF-01～03、SEAM-01～07、OPT-01～09保持。前置未发现须立即改变实质A/B，后续发现另确认；不预定后批实际功能数量及白名单。

<a id="j10-1"></a>

### J10-1 Portfolio权威查询

010先实际只读取得docs/replan HEAD c6b31b4672bbab314c25a8630b3eb9ef4a07b539，父46259424145700bb5bbab902073f0c6bcc083ea9、完整Tree af9e551c50015f23fd02a00d81cd1be26e0b1459，206文件/未截断，WORKFLOW原Blob fc781ee6db865cd83a8a224b1f7807ab0fd7ac2e，三个保护分支与009一致，QUERY.md原不存在。Human正式授权本批完整编制、必要定点核查、自检及同步，仅新建QUERY.md及本文件；原R01～R10及P/T/A/S原正文全部保护。实际定点读取AGENTS、WORKFLOW、P六份原正文、SYSTEM/DATABASE/PENDING、S HISTORY/CONTROL、T LIFECYCLE/LEGACY及固定V3 Portfolio有关合同；继承009未改变的全部历史证据，不机械重跑原历史验收。

[PF-46](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#pf-46)两GET，公共准确稳定账户及可选symbol的ACTIVE/HISTORY列表、准确REAL scope点查及原冻结摘要。复用PF-39/41～43/45与原readRealCycleBasis，待START/已START/ENDING真实占资格、已证ENDED才历史，CREATE未知不造run/空闲，T原操作独立；原生成、当前可用、合法删除、异常缺失及明细清理分别表达，不重建摘要或用后来公共余额/价格/新周期改冻结；期初/期末观察在同GET按实际固定观察阶段有界分页，不为展示留新副本。

[PF-47](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#pf-47)三GET，logicalBuy、share列表及点查，原Q/双成本、原B、毛量VWAP/W、原占用/容量/人工锁与真实未解分别表达，实际量含尾量、不将q或市值视为执行许可；P仅自身经济及中立引用，T订单/Fill/fee、S绑定/固定快照/H/止损/已保存P分别由原owner查询及前端组合；ENDED仅可证留存历史、不把公共或新scope资产当旧持仓。

[PF-48](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#pf-48)两个GET，一个固定三类查询（FUNDING_FLOW、ECONOMIC_APPLICATION、NAV_OBSERVATION）及原记录详情，使用真实原根、组件、原观察/流锚及实际用途，列表与组件详情维持准确原logicalBuy/share筛选，按原业务时点及稳定身份动态keyset。目标/差额、真实已发生流/预览、原观察与可靠替代投影区分；合法零规模不除零，公共BNB不虚扣NAV，缺证不补0。只读已可靠保存且有实际展示用途的原记录，不强制保存普通P/H、全量观察或永久逐笔历史，不重算冻结成绩、旧成本/NAV或建分析报表。

[PF-49](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#pf-49)一个GET，明确FUNDING/BUY_SETTINGS/MANUAL_LOCK/RISK_RECOVERY原键及准确目标域；复用四原回执及SYSTEM OperationView、原结果知识与详情可用性独立，原可靠结果不因后来目标变化/清理而改写。TR-18及TR-25/27跨owner生命周期/遗留/清理原结果保持原入口；GET/HEAD/SSE/普通刷新不调未知恢复写、不重发、不重开已耗尽观察预算。真实未知按原合法同键排他、旧执行者封闭、新RC及完整回执核，查询不替代该过程。

C类选择：8新增GET，0新增POST/SSE/公开Java方法/组/表；原14个P HTTP复用，共同FactPart、QueryMeta、既有Page、真实只读RR或有证等价、动态keyset候选默认/上限100（原CAPITAL上限200不改），同页真实覆盖、每资源一GET、隐藏详情按需、原操作观察与普通展示分离；固定阶段账户观察页与经济分量页只在实际需要时读取，无额外查询平台。PF-47/48的共同类型为P04可复用候选，当前只完成REAL接口合同，不提前启用模拟新功能；PF-49仅原已允许本人操作用途。不改变任何A/B已确认规则，无新增R11。

本批静态自检PASS_WITH_NOTES：新PF-46 17、PF-47 18、PF-48 17、PF-49 15，共67项新验收连续唯一及67行V/X引用编号范围；实际原P45/655及新增后P49/722编号唯一，原T27/645、A11/362及P02 539项按不变Blob继承，P03累计87功能1729验收/43候选HTTP/12组68方法，全部NOT_EXECUTED。48项合成参考断言（活动资格9、摘要7、动态分页7、持仓/估值11、历史6、原结果8）通过；为静态参考模型及精确算术，不是Java/PG/浏览器/真实源、锁/清理竞争或性能实测。实际自检收紧账户观察分页绑定原阶段/观察身份、单share列表与组件详情筛选、零规模E=U=0表述、摘要与删除证据冲突不任选；无新业务取舍。新增[J10-1-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#closure)分别保真实scope/终态/历史可用性及读清理竞争、实际分页/资源/精确/跨owner及页面SSE/预算、原操作回执/未知/观察与模拟用途。全部原J10-PRE-N01～08、J09-5-N01～03/J09-N01～02及J01～J09前置/批次NOTE、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04、targetCapacity实际表示/历史兼容及所有原开放责任保持。待Human认可本批及实际远端同步回读；未启动J10-2～6、Codex、正式迁移、P04/P05、代码或真实账户操作。 010 Human正式认可J10-1 PF-46～49四功能67验收、8候选GET、完整编制、自检PASS_WITH_NOTES、48项合成参考断言、实际同步及远端回读PASS（466b214af47ce98adf8c1dc36c37fd7e020401ee），接受J10-1-N01～03；原全部工程待验保持。认可发生于原提交后，本次获准J10-2同步补记。

<a id="j10-2"></a>

### J10-2 Trading权威查询

010实际只读取得父HEAD [466b214a](https://github.com/ddqqbb/qsp/commit/466b214af47ce98adf8c1dc36c37fd7e020401ee)，完整Tree 5c0605943782d650435b42c9fbc28d8bcc644680，207文件未截断，原WORKFLOW Blob ab09a19b5e2be9388c5745ebddf2d3b9bd7a29a0，初次核查时三个保护分支与J10-1一致。提交前复核test/ui-demo已由独立演示工作从ce8856b6fdd85af66f2d2154e757a214adc30a3b正常快进至34e755bcfd25863f2d579f71f3687995efea13aa；只读核实直接父提交及compare为ahead 1/behind 0、15个变化均在demo/，docs/replan仍为原HEAD，未改变或回退演示分支，按实际新HEAD保护，main/qsp-v1未变。实际Trading五份正文27功能645验收编号唯一，21候选HTTP（20 POST/1 GET）；P03原87功能1729验收/43候选HTTP/12组68方法按J10-1及不变Blob继承。定点核实际TR-01～27、PF-39/44/45、CAPITAL、Portfolio QUERY、原AC来源/核清、SYSTEM/DATABASE/DEVELOPMENT/PENDING、S状态/历史及固定V3 Trading等原合同。原PF-44准备须ADJUST/COMPLETE实际业务上下文，原N3读取须真实核清需求，原公共资产GET非逐遗留原保护权威读取；确认有必要且最小T→P有界批量只读接缝。Human正式认可前置PASS_WITH_NOTES及以下八项、五功能和三文件白名单，并按005/008正式授权本批完整编制、自检及实际同步；不机械重做J10全前置，无新增需立即选择A/B。

| 前置责任 | 实际保护 |
| --- | --- |
| J10-2-PRE-N01 | 真实复合身份、原请求及订单归属、稳定orderRef、真实与模拟隔离。 |
| J10-2-PRE-N02 | 原接纳、Claim、发送知识、实际订单、取消及关闭状态独立。 |
| J10-2-PRE-N03 | 真实逐Fill、逐fee、总额与分项覆盖、事实修订及真实缺证。 |
| J10-2-PRE-N04 | 原经济待交、实际应用、运输ACK、原保护与账户核清分别展示。 |
| J10-2-PRE-N05 | 当前遗留待办、同一原占用、实际P保留额度、真实后继及本人处理。 |
| J10-2-PRE-N06 | 原人工卖出/取消结果、TR-18复用、原未知及历史可用性保护。 |
| J10-2-PRE-N07 | 有界只读、动态keyset、真实单页、共享5秒预算、隐藏详情按需。 |
| J10-2-PRE-N08 | 原27功能645验收及P03全部87功能1729验收保护，P04/P05后续衔接。 |

[TR-28](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#tr-28)两个GET，实际订单列表/详情及按需取消分量页；真实RealOrderKey及原orderRef、已证原scope，实际订单存在须有证，未知原请求不造订单。原固定请求与真实订单事实独立，原T_eff/F_eff/S、固定快照及实际有证原保护依据保持；T不重算当前P/H。原逐Fill/fee覆盖、发送/取消、经济/关闭与核清分量分别读，真实终态不等全部已核。可靠ENDED仅真实历史/留存，不把公共E05或新scope当旧可交易状态。

[TR-29](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#tr-29)两个GET，原可靠T-ACCEPT、原request及真实执行阶段。候选/拟ID/接纳未知不造已接纳行；原Claim不可复用，存在Claim不证H，四类发送知识/真实未知分离，确证未交接须封闭旧路径。真实orderId后来有证补原关联，查询不写；取消、真实后继、实际应用/运输ACK及关闭各自证明，原旧结果不随新配置/后续状态改写。

[TR-30](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#tr-30)两个GET，实际原订单内Fill列表及真实FillRoot详情/费项有界页；同真实tradeId根不同orderId冲突，不立第二根。真实quote、毛量、原业务时间、接收/可知及事实修订、原费用原币/带符号值、总额与分项覆盖、真实0与未知/最终性及实际后继独立；无逆造Fill、不跨币加、不拿现价或预计费补历史。原P成本、现金分类、净收益及历史Fee价值由Portfolio权威，原T实际已证交付/回执/运输ACK不冒称当前完整经济。

[TR-31](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#tr-31)两个GET，只读当前公共遗留待办及详情，按实际稳定账户/原责任/当次修订/同一原占用定位。新增[PF-44附属只读接缝](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#legacy-protection-read)原PortfolioRealLifecycleApi.readLegacyProtectionViews(LegacyProtectionRead)→LegacyProtectionPage（14→15方法），T本页准确去重主体（最多100，空页不调用P）同库真实短read-only RR一次有界P批读；P独立核原公共归属/实际原reservation/component或真实独立D/影响及真实来源/原责任关联，返回原当前固定R、实际已消费/已可靠解除、独立未反映D、真实L及有证同责I/原修订/覆盖。交接时R与当前P R、L、D及原真实来源分量分开，不以旧交接/回执/金额猜当前或计算单笔可释放量，不虚构ADJUST/COMPLETE预览/N3 work，不扫账户全集、无重复经济/第二reservation。T/P同截面未证返回独立局部/真实失败，不拼假一致；本地读不刷新源时效。原COMPLETE、真实新后继及当次修订与安全清理保持，普通GET不调整/解除固定保留、不复活待办、不新增已处理历史页。

[TR-32](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#tr-32)一个GET，准确原MANUAL_EXIT/MANUAL_CANCEL域、原operationId及实际原目标；复用TR-10/11 AcceptanceReceipt/CancelReceipt及SYSTEM OperationView。APPLIED分别为原接纳/原登记可靠，非已发/已撤/已成交；原结果与当前状态、详情合法不可取及实际未知分开。TR-18及LEGACY原域、PF-49等继续复用各自入口，不复制结果。查询不取得恢复写排他/封闭旧路径、新RC核查写或重领Claim/Permit，不重开耗尽原观察预算。

C类实际选择：五功能9新增GET、0新增POST/SSE/Trading公开Java/组/表，1原P组内窄读；P原PF-39～45全文及156验收通过删除新增导航/附属合同逐字重构，原PF-44准备/确认不改。新查询复用J10-1共同只读/精确类型/动态keyset默认及上限100、真实单页、原资源/安全、前端各owner组合；原PF-39 readRealCycleBasis用于REAL生命周期/历史分类，实际独立读取边界不冒称同一原子截面；原P经济/原S状态/原A来源、E03及灾后独立安全权威保持。TR-28～30当前完成REAL，模拟同形接口及固定原模型的实际入口/终态由P04承接，TR-32仅原已允许本人操作用途。不改变原A/B及留存，无新增R11。

本批静态自检PASS_WITH_NOTES：TR-28 18、TR-29 18、TR-30 18、TR-31 22、TR-32 15，共91项新验收连续唯一及V/X原编号实际存在；原T27/645重新统计，新T32/736唯一。原21个HTTP入口实际定位，新9个GET唯一主定义；P14原方法保持、新1方法实际主定义及T调用，原12组68→69方法。P03累计92功能1820验收/52候选HTTP，原P49/722、A11/362、P02 539项不变。82项合成参考断言（身份14、执行阶段15、fee覆盖及精确14、分页8、遗留保护18、原操作结果13）通过；为参考模型/整数算术，不是Java/PG/真实源/真实事务或资源性能测试。实际自检收紧PF-39真实周期分类及独立读取边界、空页0次P读/冲突引用不静默去重、外部观察时效不随P本地读刷新。新增[J10-2-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#closure)保真实原身份/事实/fee及防重、P/T真实映射/RR/资源/后继/页面、原本人结果/未知/观察及模拟用途。全部J10-PRE-N01～08、J10-1-N01～03、J10-2-PRE-N01～08、J09-5-N01～03/J09-N01～02及原J01～J09全部NOTE、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04、targetCapacity实际表示/历史兼容及全部原待验保持。全部NOT_EXECUTED，待Human认可本批及实际同步回读；不自动启动J10-3～6、Codex、正式迁移、P04/P05、代码或真实账户操作。 010 Human正式认可J10-2五功能91验收、9候选GET、PF-44原组内1个必要批量只读方法、完整编制、自检PASS_WITH_NOTES、82项合成参考断言、实际GitHub同步及完整远端回读PASS（1bdcef1ca8b2551384cae4b22b0d1ce97adee6e0），接受J10-2-N01～03及独立演示分支变化的保护处理；原全部合同、验收和工程待验保持。本次获准J10-3同步补记，不另作状态提交。

<a id="j10-3"></a>

### J10-3 Account安全本人入口及跨owner绑定

010实际只读取得父HEAD [1bdcef1c](https://github.com/ddqqbb/qsp/commit/1bdcef1ca8b2551384cae4b22b0d1ce97adee6e0)，父Tree 19780e66836b311480123c1c23068936648c8917，208文件未截断，原WORKFLOW Blob 266454a265c2c8f303edc13ea7c9c5e31a4516dc；main/qsp-v1及test/ui-demo 34e755bcfd25863f2d579f71f3687995efea13aa初次与J10-2回读一致。实际重新核Account三份正文，按验收主定义（含“·”的验收行而非联合映射引用）确认11功能362验收（SECURITY 4/132、SOURCE 3/80、RECONCILIATION 4/150）全部唯一连续、原4组25候选公开方法、0HTTP。实际核AC-02/03/08/09、AC-05/07及T N3原编排、PF-39及原公共经济截面、SYSTEM/DATABASE/DEVELOPMENT/PENDING、固定V3 Account等原权威；J10-1/2及不变Blob继承，不机械重做J10整体前置。发现AC-09实际prepareBindingChange含显式确认门外文件认证，不能由预览调用；公共非运行操作不得造symbol/run；原P两方法须明确绑定用途、完整成员及真实最终保护。Human正式认可前置PASS_WITH_NOTES、八项责任、七功能及最小A/T/P接缝、四文件白名单并授权完整编制、自检、正常快进及实际回读。

| 前置责任 | 实际保护 |
| --- | --- |
| J10-3-PRE-N01 | 稳定账户、环境、绑定、凭据身份独立；公共非运行操作不造scope。 |
| J10-3-PRE-N02 | 原秘密存储、可靠发布、敏感幂等及真实未知。 |
| J10-3-PRE-N03 | STAGED有限验证、非秘密证据、共享work及读取预算。 |
| J10-3-PRE-N04 | 首次绑定、同账户换钥及原A/T/P完整可靠事务。 |
| J10-3-PRE-N05 | 停用与真实READ_HANDOFF/H竞争、缺证时可靠撤使用资格。 |
| J10-3-PRE-N06 | 先停用后删除、旧发布路径封闭、文件与DB结果独立。 |
| J10-3-PRE-N07 | 安全解绑真实清结、公共BNB、遗留及实际来源保护。 |
| J10-3-PRE-N08 | 非秘密查询/原结果、全部原验收保护、J10-4/5/6后续责任。 |

[AC-12](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-12)两个GET，准确非秘密安全状态及原操作结果；公共原OperationView以真实target定位，symbol/scope不适用省略，首次UID未知用原store/ref/operation上下文，不造虚拟账号/交易对/run。原可靠回执与当前文件/绑定/权限/核清独立；有权原查询不要求当前Key或仍为STAGED，不解密/现场检查文件/联网/恢复，不重开原观察预算。原AccountBindingApi追加readBindingChangeBasis(BindingChangeRead)→BindingChangeReadView（3→4），仅T准确PREVIEW及ORIGINAL_RESULT非秘密只读；显式重复确认须完整原规范非秘密内容/可靠原确认引用等价，不凭hash或同目标。原prepare/lock/commit不改，A唯一原绑定回执权威，T不造第二持久回执。

[AC-13](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-13)一个POST暂存，唯一客户端operationId映射原stageOperationId。仅合法真实新空存储按原AC-08初始化身份及预期keyId可靠发布master，已有缺失/损坏/未知残留不重建。原预留→门外唯一合法FileLock/存储互斥及原AES-256-GCM/QSPCRED1/完整认证/可靠无覆盖发布、文件与父目录同步及回读→新短RC核原栅栏、可靠STAGED/回执；文件与DB非同一ACID，未知查原操作/旧路径，不重复加密、换ref或自动删孤儿。原敏感同内容仅显式原命令可信后端短期核原认证记录，历史可靠结果可查而内容等价可能不可证。stage不自动验证/激活；原AC-08失效master独立安全空存储重配的明确本人授权及原恢复路径保持，不为本批新增独立重配HTTP，不把普通暂存作为修复路径。候选HTTP有界512KiB（含JSON转义开销，原认证记录仍64KiB及原源格式），Cache-Control:no-store，无秘密回显/持久明文/通用payload hash、日志/URL/SSE/打印/自动重提，实际编码和安全暴露待验。

[AC-14](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-14)一个POST独立本人有限验证，真实STAGED及预期身份、非秘密可核证据和只读授权，不循环要求CURRENT/活动run或已证READ。复用AC-05单账户work/一个私有请求在途、共享IP/预算/退避/旧G，未知UID隔离并共享实际可能账户，真实身份后关联原消耗不清零。AC-08门外短期材料、原READ_HANDOFF及真实时效、0试单试撤/Claim/Permit/H；真实身份/专属关系、READ/TRADE/canTrade/SPOT及禁止额外权限逐项、原R/C/G、可靠原观察/影响/待交及回执。验证完成可部分/不通过，非自动绑定。原有权同规范内容可靠回执先于后来STAGED/文件/使用变化，当前进度另列，不新预算/隐式恢复。

[AC-15](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-15)两POST停用绑定或准确凭据；未清账/READ缺失/跨owner清单缺证不阻可靠撤新使用资格，范围不能缩小则保全部可能依赖。A原短门/原operation/实际早序及A资源新RC可靠撤资格、工作/文件发布/材料准入及影响头与回执；真实COMMIT及保护发布前不报成功。停用先生效相关新READ_HANDOFF/H（含人工取消）0，先合法交接保可能责任/晚事实，不重领Claim、清旧G/预算。A不反写T/P/S，不自动结束/发撤/吊销/解绑/删文件；原已封ref不复活。

[AC-16](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SECURITY.md#ac-16)一个POST本地密文删除，单原删除operation及原停用阶段，可靠停用/准入禁止先成；真实旧发布/迟到DB路径封闭及在途文件I/O结束后，门外实际安全目录/身份、唯一存储互斥删准确目标、同步父目录及核可靠缺失，再原短RC保存删除回执。DELETE_PENDING/UNKNOWN保拒使用，权限/路径错或exists=false不证缺失；DB/文件未知各核原键不复活。未清账不阻可靠删除，保历史身份/ref/原经济/责任，不删master、不远端吊销/解绑/清仓，不承诺SSD/JVM/备份物理擦除。

[TR-33](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/ACCOUNT-BINDING.md#tr-33)两个POST非秘密预览/独立本人确认，首次绑定/可信同UID换钥；未解绑DISABLED/未知关系不得新UID接管。真实STAGED/稳定身份/专属关系/必要安全能力/本人确认及实际本地完整成员保护。首次无CURRENT/运行/已建公共基线合法，不自动初始化或注资；可信同UID新Key即使原K1停用/删密文、旧订单/费用/经济及外部G未清仍可按原条件恢复合法读取，不循环要求全部RECONCILED，不授未证TRADE或真实动作。预览同库短RR读A窄非秘密方法/T实际事实/P原公开截面，不解密/取证/虚构核清工作；实际确认门外prepareBindingChange认证，最终真实新RC全序核A/T/P、原绑定/指针/权限/影响/旧工作与材料栅栏及原A回执同一外层COMMIT，实际保护发布前不报成功。原稳定身份/全部订单/Claim/经济/授权/H/NAV/风险/控制/旧G/预算保留；旧晚事实不刷新新Key权限。AC-12原域读取结果。

[TR-34](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/ACCOUNT-BINDING.md#tr-34)两个POST安全解绑预览/最终确认，真实全相关成员及旧路径、原受管USDT/相关base及尾量、公共BNB实际退出、资金/来源/占用/E05本人可靠处理及全部必要请求/取消/Fill/fee、未存/应用/消费、A真实适用核清R/C/G/外部同一边界及实际时效全证。无活动/零余额/终态/停用/删密文/本人接受差异不替代，有证无关非受管资产不强制清空，不新增dust阈值，独立无关旧ACK/仅冻结历史缺证不回算。无READ仅原可靠证据实际适用可核；缺证不解绑，原合法同UID换钥及独立核对可接续，不要求先删密文或TRADE。原同库RR准备、新RC全序及本人确认，可靠DETACHED及新使用准入封口/回执；未知保可能关系及客观禁用，不允许新UID。无自动结束/释放/核清/发撤/转账，旧晚事实及后继依原真实历史身份。

[P必要接缝](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#binding-public-cut)仅原PortfolioAccountReconciliationApi两方法readAccountReconciliationBasis/verifyAccountReconciliationBasis签名及用途精化，固定INITIAL_BIND/SAME_ACCOUNT_SWITCH/DETACH、合法预览/原operation及真实PUBLIC_ACCOUNT，无假N3 work/attempt/虚拟run/订单。P完整PF-39活动资格/成员、原归属/来源/占用/已应用及影响/真实退出证据，确证空/无基线与未知分开。正向绑定可保外部未清但本地保护须证，DETACH须原全部必要清结。全序REAL_WRITE_INTERLOCK→原operation→必要scope/control→A→T→P资本→实际末端；真实共同门覆盖相关成员变化，必要早序保护不证则退出，不假CREATE/START/END或后序补锁，不新增P/S方法。P核自身权威与实际保护，不写经济/关系或反向查T/S；A commit仅写自有绑定/影响及原回执，外层实际可靠结果及保护为准。停用/删除不依赖本正向核清前置。

C类实际选择：7功能11候选HTTP、1个原A组内非秘密读方法，0新接口组/Trading或Portfolio公开方法/SSE/表/服务；公共非运行OperationView省略不适用symbol/scope，J10-6统一登记，不造新状态机。阶段独立、原AC-08安全恢复不变、文件/网络门外；新增有界HTTP资源及no-store不改变原认证记录64KiB及源格式。原AC-02/03/08/09、PF-05～10/38及J10-1/2原正文保护，无新A/B实质取舍，无R11。

本批静态自检PASS_WITH_NOTES：AC-12 18、AC-13 19、AC-14 18、AC-15 16、AC-16 16、TR-33 22、TR-34 22，共131项新增连续唯一且V/X原编号实际存在；Account原11/362→16/449、Trading原32/736→34/780、Portfolio49/722不变。原SECURITY132及CAPITAL85项原验收逐字不变，原全文去新增导航及附属/新功能可逐字重构；11候选HTTP唯一实际主定义、A25原方法保持及新增1方法主定义/T实际调用、P原两签名保持；P03累计99功能1951验收/63候选HTTP/12组70方法（A4组26方法）。132项合成参考断言（同源/身份16、暂存22、有限验证26、停用/删除23、绑定17、解绑18、原结果10）通过；为静态参考模型而非真实Java/PG/文件/网络/浏览器、并发或性能测试。实际自检收紧HTTP编码资源、原重复确认规范内容等价、原master初始化身份、有限验证原回执优先于后来目标变化（替换11项模型断言并新增6项）、共享work进度及实际必要能力与旧未清区分。[J10-3-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/ACCOUNT-BINDING.md#closure)保安全输入/存储/敏感未知、真实身份/来源/权限及读写栅栏、A/T/P同库完整成员/原绑定/解绑真实退出/回执及后续联合责任。全部J10-PRE-N01～08、J10-1/2-N01～03、J10-3-PRE-N01～08、J09及原J01～J08全部NOTE、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04、targetCapacity实际表示/历史兼容及全部原待验保持。全部NOT_EXECUTED，待Human认可本批及实际同步回读；不启动J10-4～6、Codex、正式迁移、P04/P05、代码或真实账户操作，不操作演示分支。 010 Human正式认可J10-3七功能131验收、11候选HTTP、A原组新增1非秘密只读方法、原P两方法安全用途、完整编制、自检PASS_WITH_NOTES、132项合成参考断言、实际同步及完整回读PASS（10c9aae271b47c0836ee93ed5c60e10e93edc571），接受J10-3-N01～03及C类组织；全部原责任保持。本次获准J10-4同步补记，不单独作状态提交。

<a id="j10-4"></a>

### J10-4 Account公共核对及E03受控归属

010实际父HEAD [10c9aae2](https://github.com/ddqqbb/qsp/commit/10c9aae271b47c0836ee93ed5c60e10e93edc571)，完整Tree 885b029c13392ffc59a2dddd196cbf9417f52f19，209文件未截断，原WORKFLOW Blob a1c703cb5d86804567e13addbe56c5c2b1ee12df；main/qsp-v1/test/ui-demo 34e755bcfd25863f2d579f71f3687995efea13aa初次与J10-3回读一致。J10-4定点核查实际Account三正文16功能449验收唯一连续，4组26方法及7HTTP原主定义；核AC-01/04～07、原T N3/直接事实/E05及P原流根/PF-03/04/25、原查询、E03/E04/E05、SYSTEM/DATABASE/DEVELOPMENT及固定V3原N3合同；继承J10-1～3实际不变Blob/原成果，未机械重做全前置或历史夹具。Human正式认可前置PASS_WITH_NOTES、以下八项、五功能和五文件白名单并授权完整编制、自检、正常快进及实际回读。

| 前置责任 | 实际落点 |
| --- | --- |
| J10-4-PRE-N01 | 公共准确稳定账户及真实必要范围，不造scope、不漏未知责任。 |
| J10-4-PRE-N02 | 原有界work/共享预算、R/C/G、真实来源及续接。 |
| J10-4-PRE-N03 | 获取、归并、应用、ACK、核清及实际许可独立。 |
| J10-4-PRE-N04 | 真实比较值/同边界、差异与原证据、独立合法候选。 |
| J10-4-PRE-N05 | T原归属及直接事实原子归并/P影响登记。 |
| J10-4-PRE-N06 | P直接无Fill外部流、原流根及实际经济闭包。 |
| J10-4-PRE-N07 | E05固定保留与处理完成独立确认，旧冻结及真实后继保护。 |
| J10-4-PRE-N08 | 原本人结果、有界只读、前端组合及原99功能1951验收保护。 |

[AC-17](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-17)一个POST公共本人按需核对，准确PUBLIC_ACCOUNT稳定账户/environment、原operationId及本人真实用途，复用AC-05登记及单账户work。A从自己原来源/R/C/G/影响固定初始需求及未知范围，不自行认定T/P全部责任；原readComparisonWork有界发现真实已登记work需补范围或真实比较，T同RR固定自己实际必要成员及P原公共截面/A已存公开依据，按AC-05原requestAcquisition补实际范围及原关联，不虚构work/attempt，不为范围发现消耗比较次数；重复相同真实补范围复用原需求，实际新范围依法续接。已存来源但仍需本地处理/比较则保合法真实需求，不直接NO_CHANGE。原回执与工作结果独立；同键/真实未知沿原合同。保原1 work/1请求、8页/12读/30s slice、单次≤5s及剩余、16端点/每范围≤24h、最早旧G至少2页、已知剩余IP20%累计限制、同页再试1次、退避1～60s及429/418、每slice两比较、通常30s周期/最小1s/120s重叠；不改原待验初值、不清计量。原AC-05 READ_HANDOFF、停用/晚事实、DB不可用及未存影响保护；不发撤/恢复，不自动调E05固定保留。

[AC-18](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-18)两个GET概览及原DEMAND/WORK/RESULT进度，按真实原关联、part、原修订有界读取真实R/C/G、原预算/等待、原acquisition及T-PAGE/待交/ACK、真实核清及各自时点；C可非连续及有证撤回，未知集合/同桶/能力/顺序/边界保G；已存不等完整，工作终结不等经济/N3，旧ACK不清新修订。A只提供自有事实/可靠历史引用，不宣称T/P当前应用；按需前端组合TR-35/PF-50原效果GET及各自头，不拼独立截面冒称原子核清。普通5s/一资源一GET/动态keyset/实际覆盖、隐藏按需、原观察预算独立、SSE仅提示；新GET默认/上限100不改AC-01/05内部100/200。

[AC-19](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-19)三个GET原差异列表/详情（证据及候选分页）/PUBLIC_RECONCILE、EXECUTION_ATTRIBUTION、EXTERNAL_FLOW_ATTRIBUTION原操作域。公共原OperationView不造symbol/run；原结果/差异/候选及修订真实定位，预期与观察同真实边界、同原币及可靠值方有差额，否则UNKNOWN；原实际证据/原因/影响、候选全集、原已应用及历史/当前性分开。E03唯一可证事实原自动链，多个真实合法候选仅本人明确选择实际允许范围，缺证不猜唯一或开可确认；预览只读原证据/必要真实纯准备，原本人确认绑定完整规范内容/实际修订及实际影响。原readReconciliationResult、readComparisonWork及ATTRIBUTION锁核/resolveAttribution必要用途精化，签名及原前置不变，无新Java方法/组。原A可靠归属回执与实际外层COMMIT/保护发布、后续应用独立，原已知结果优先于后来候选/工作/绑定变化，原同内容须证，不靠同目标/hash。无第二操作日志或任意改账。

[TR-35](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-35)两个POST非秘密预览/本人归属确认及一个GET公共原T归并效果。只实际订单/Fill/fee及疑似原QSP真实证据候选，未知原H/无orderId不猜外单。门外实际同RR固定A/T/P必要集合、证据及真实影响，T不另算P成本/资格；新RC按REAL_WRITE_INTERLOCK→原operation→必要scope/control→A ATTRIBUTION→T→P资本→实际末端，所有实际前序/成员/时效/原后继及未存保护须证。已有A观察时同ObservationRef有证解释后继/固定TRADING待交/影响/原回执可靠同事务，保原获取正文/业务时点/acquisitionId，不增C/刷新时效，后续TR-03/PF-02/T-ECON；无A观察直接T事实时，原A解释及回执、T原TR-03/T-RECEIPT同事务可靠归并与PF-02实际影响登记全有全无，不伪造A观察/待交/ACK。实际未知查原完整集合及旧路径。GET按准确DIFFERENCE/SOURCE/FACT及原修订/实际关联，原T归并/经济待交/P实际回执引用分开，不以ACK代P当前权威，不新建公共订单历史。

[PF-50](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/ECONOMICS.md#pf-50)两个POST非秘密预览/本人无Fill外部流归属确认及一个GET公共P原经济效果（同时服务实际T-ECON）。真实外部流及合法候选、无稳定流根不按时间/金额猜，不将疑似QSP事实标无Fill；P复用A公开证据及自己原影响/消费/经济/源，若必要T依据不可由允许方向证明则待核。原同库RR准备、真实新RC A→P资本→实际末端，A原解释后继/固定PORTFOLIO待交/影响/回执可靠，原不可变获取内容/身份/时点保留；后续PF-04直接消费，原PF-03/25同根实际新可信目标减已应用值，未知不撤零、旧祖先/重复效果0，真实经济闭包及必要前序/源资格保持。确认非经济已应用，不造Fill/第二来源、不得重复扣币/虚构本金/历史成本；USDT到账先公共未分配、独立合法授权才改变本金/NAV，合法减少后物理转出不再减运行NAV，公共BNB原币一次不进运行NAV。GET按DIFFERENCE/SOURCE/ROOT及真实原依赖，P自有真实根/回执/known/final/applied/消费/未解分量，TRADING源须P实际有证源/事实映射，不越目标授权、不反查T/造新映射。两个效果GET不触发归并/应用/核清/估值/取证或恢复，不重建旧投资历史。E05原TR-24/25本人核对、ADJUST、COMPLETE分离及PF-44固定保留权威、旧冻结摘要、安全留存及真实后继保持，公共核对/E03/原消费均不自动调整/完成/删除；只影响旧成绩的缺证不要求补齐。

C类实际组织：5功能12候选HTTP（7 GET/5 POST，两POST为只读预览），0新增Java方法/组、SSE、表、服务。真实既有A/T/P调用/用途精化，不造N3 work/attempt、虚拟scope、反向依赖或第二账。实际自检收紧同一范围补需求复用、已有证据仍需本地处理时登记语义、候选全集/必要影响可证及原目标选择、当前P效果准确映射与原源目标隔离、确认不提前应用经济。原工程无法证真实源/原完整保护时继续UNKNOWN/BOUNDARY_UNPROVEN，不降低标准。未发现新增A/B实质取舍，不新增R11。

本批静态自检PASS_WITH_NOTES：AC-17 20、AC-18 20、AC-19 24、TR-35 24、PF-50 24，共112项新增验收连续唯一，实际V/X原编号核对112项；原四文件80/150/224/212共666项验收及原全文去新导航/追加段可逐字重构。12候选HTTP唯一主定义（7GET/5POST），新增48处业务相对链接/12实际目标通过；复用原公开方法，接口组/方法总量12/70不变。原P49/722→50/746、T34/780→35/804、A16/449→19/513，累计P03 104功能2063验收/75候选HTTP。126项合成参考断言（登记13、预算21、覆盖及时效18、交付/核清14、比较/候选16、归属原子及后继15、经济差额/流14、E05六、原结果9）全部通过；参考模型/精确整数算术，不是实际Java/PG/来源/事务/浏览器/性能或真实账户测试。[J10-4-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#j10-4-closure)保实际来源/工作/真实边界、E03事务与经济闭包/E05、原效果/结果及资源/后续联合验证。J10-1～3及全部原J10-PRE-N01～08、J10-4-PRE-N01～08、J01～J09及J09-4 A-01、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、targetCapacity实际表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原待验保持。全部NOT_EXECUTED，待Human认可本批及实际同步回读；不启动J10-5/6、Codex、正式迁移、P04/P05、代码或真实账户操作，不操作演示分支。 010 本次J10-4授权后实际HEAD已是44493454ce979161f615a05aed1bda91755eb9e1，与原父10c9aae271b47c0836ee93ed5c60e10e93edc571直接正常前进一提交；按Human确认保护现有成果，不重复编制或覆盖。实际独立只读完整联合复核PASS_WITH_NOTES：父/当前完整Tree均209文件未截断、仅五白名单文件改变、204文件Blob/mode/type不变，五文件完整正文与实际Blob一致，四业务原全文重构及原666验收保持，原1951验收/全部原合同保护；新增112验收/V-X/12HTTP实际核验，77处新增及受影响相对链接/14目标及WORKFLOW原199保护标识保持，重新统计P03 104功能2063验收；原126项参考断言只有原记录、未取得原可重跑脚本，本轮独立执行162项合成参考断言全部通过，不冒称复现或实际工程验证。四实际分支不变。Human正式认可现有J10-4、独立只读联合复核/162断言及完整Tree/正文、J10-4-N01～03、现有成果保护处理，正式收口。此次J10-5获准同步补记，不另作状态提交。

<a id="j10-5"></a>

### J10-5 灾后独立保护解除

010实际只读基线 [44493454](https://github.com/ddqqbb/qsp/commit/44493454ce979161f615a05aed1bda91755eb9e1)，Tree 94c17e213b64bb787a357c5e28cfefafef9d58cf，209文件未截断，原WORKFLOW Blob 97143f0e2c076d0b21052755a909eaab111539d2；main/qsp-v1/test/ui-demo（34e755bcfd25863f2d579f71f3687995efea13aa）与J10-4只读核验一致。按005完整标准及008继承不变证据，实际核原AC-11分层及灾后、AC-02/03/08/09/10、原TR-08/09/12及真实出口、P公共截面/PF-39/44/37、S原ST-21/22及控制/旧路径和原P/S公开接口、SYSTEM/DATABASE/DEVELOPMENT/PENDING及固定V3原恢复合同；Human认可前置PASS_WITH_NOTES、八项责任、两功能及六文件白名单。本批独立B01方案A正式Human确认后另获完整编制、必要定点核查、主动轻量化、自检及正常快进授权；实际编制前再次固定父HEAD/Tree，无重复成果。旧备份可能丢失已发生原request/Claim/H、原clientOrderId非复用及本地授权/经济，当前余额或空订单不证无责任。B01方案A为保守证据闭包，复用原受控维护及可核真实证据；无独立防回退账本、不承诺自动识别任意静默回退，必要连续性/非复用/完整责任或真实出口不证必须保客观禁写，可能长期不能解除。若须增独立防回退机制另获A/B授权；不降低原安全要求。

| 前置责任 | 实际落点 |
| --- | --- |
| J10-5-PRE-N01 | 真实灾后触发、准确原因/修订及原守卫先禁。 |
| J10-5-PRE-N02 | B01方案A、实际安装/数据/秘密/备份与连续性证据。 |
| J10-5-PRE-N03 | 实际终生OS排他、唯一真实出口及旧执行/传输路径永久封闭，原H责任。 |
| J10-5-PRE-N04 | AC-20稳定账户/来源能力、实际缺失区间/R/C/G及真实当前性。 |
| J10-5-PRE-N05 | T原身份/防重、P全部必要公共/活动/遗留责任、原经济根及实际消费/占用。 |
| J10-5-PRE-N06 | P/S早序、S旧路径及真实A/T/P/S同库RR、新RC全序，原逐运行门独立。 |
| J10-5-PRE-N07 | 本人准确解除、可靠原决定与真实发布、原回执/未知与新原因。 |
| J10-5-PRE-N08 | 原独立限制、非秘密只读及原104功能2063验收/全部原合同保持。 |

[AC-20](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/RECONCILIATION.md#ac-20)仅原AccountReconciliationApi（13方法保持）readReconciliationResult的DISASTER_RELEASE_PREPARE非秘密读及lockComparisonForPublish的DISASTER_RELEASE_CHECK专用锁核用途，真实原保护ref/revision/恢复范围、准确StableAccountKey/environment及真实合法身份/关系/绑定/秘密技术证据、实际所需权限/来源能力、缺失区间/R/C/G/实际边界、原工作/计量/待交/ACK及原核清、A实际头与影响/独立限制及T/P待核依赖。预览不造operation/work/attempt，不联网/解密/现场文件操作；确认也不借签名准备或绑定变更自动认证/取证，实际新证据只经原合法技术/有界工作及事实链，必要文件当前性不证保禁写。实际同RR准备、同一新RC A资源位置锁核真实原身份/证据/完整成员/时效及实际持续保护；不调用publishComparison/resolveAttribution/releaseMixing等写分支，不清A原因或建立第二回执。原AC-05真实单账户work/单在途、8页/12读/30s、16范围/24h、旧G预留2页、20%累计共享预算及原退避/两次比较保持；旧库缺计量/epoch不猜可用余额度，真实等待不明不解除。真实A已存或ACK/旧RECONCILED不证完整同边界或P应用。新证/旧合法晚事实按真实原身份保存不刷新新Key/资格；独立无关旧成绩缺证不强迫重算。

[TR-36](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#tr-36)4候选HTTP：GET /api/trading/disaster-protection（实际SUMMARY/CAUSES/CAUSE/EVIDENCE）、POST 同前缀/release-preview（纯读）、POST 同前缀/release（独立本人确认）、GET 同前缀/operations/{operationId}（原结果）。原公共非运行OperationView真实目标/权限，不虚构symbol/run或未知UID。Trading落实原灾后真实出口保护原因/实际影响头及唯一原解除回执，复用原保护/operation持久化，真实原因ref/revision、安装/数据/恢复上下文及准确实际范围，不新增表/服务或第二安全权威；实际范围无法缩小时保所有可能依赖REAL，不按当前窗口缩小。启动及已知旧恢复/基础不证先实际拒发撤，DB无法写保护也不得开放；真实终生FileLock、数据/路径/inode身份与旧JVM/所有可能进入H的路径永久封闭、实际适配器及真实共同门/无隐藏重送均须证。取得OS锁、旧心跳消失、旧ACTIVE/旧DB成功记录、当前余额相等、空活动单及新UUID/Key均不代真实证明。原已越H保可能远端责任及合法晚事实，禁止重领Claim/重建Permit或补发；灾后客观禁写含人工卖/单撤/R05/PF-32等发撤0，独立合法读存/原事实经济可继续。受控维护/原备份及可信缺失区间证明原身份、原不可复用/Claim/取消/订单/Fill/fee/源/授权/已应用分量及全部必要保护；真实已知存续订单/遗留固定保留可依法保留，不强制清仓或全部E05完成，必要未知不假已清。

[P公共截面](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/CAPITAL.md#disaster-public-cut)复用原readAccountReconciliationBasis/verifyAccountReconciliationBasis两签名固定DISASTER_RELEASE用途，真实公共/活动及必要旧成员、原来源/资金/预占/真实应用/消费/前序/风险等实际必要闭包、原固定保留及未解影响；原O=L+R−I+D一份占用，已证应用与运输ACK独立，公共BNB一次、不进运行NAV；P不反查T/S、不写经济/资格、风险或其它限制。[P早序](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/LIFECYCLE.md#disaster-cycle-check)复用readRealCycleBasis及lockRealCycleScope的灾后用途，只核真实必要稳定键/原scope及原活动资格/原结果、完整成员/空闲边界及实际保护，不虚构CREATE/START/END/清理或虚拟run。[S接缝](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/LIFECYCLE.md#real-recovery-closure)原StrategyRealLifecycleApi 9→10，新增RealRecoveryClosureBasis readRealRecoveryClosure(RealRecoveryClosureDemand input)仅T实际必要真实scope同RR非秘密读取原控制/应用/计划/执行/轮/候选/原逐运行恢复门、真实旧执行/迟到推进封闭与必要安全留存；原结束/清理接口不是灾后证明，原lockRealLifecycleControl增专用灾后检查仅实际早序锁核。P真实无活动成员可证时无需造S对象；实际未知不填空。原S/P关系保持，P02正式CONTROL/EVALUATION及原43 CONTROL验收保持，不修改正式正文或重置H/计划/旧候选。

实际事务：门外固定真实原原因及完整必要证据，T同库真实短read-only RR（A/T/P/S原公开方向，不读私表），真实非DB未存/OS/文件/缺失范围和外部同逻辑边界独立证明，不以同RR或页面拼页当完整跨系统安全。原合法本人预览固定原目标/真实影响/实际保持项/原必要证据与确认时限，0新获取/解密/核清或业务写；不持锁跨用户。最终新RC按REAL_WRITE_INTERLOCK→原operation→必要P/S scope/control（同一真实P稳定键先P后S、跨键原稳定全序）→A→T→P资本→必要末端，真实相关写者/完整成员、真实当前性及实际保护连续性必证；集合/影响/原确认实质条件变、到期、需补前序或资源未证退出重准备，不倒锁/联网/文件I/O/分页/长算。仅T在同一外层事务写原准确灾后解除决定、原保护/影响头及原操作回执，不写他owner事实或清其他原因。实际COMMIT可靠与守卫发布知识独立，守卫默认拒，真实同一共同保护内确认原可靠决定及实际头同步、必要条件仍成立才APPLIED；可靠DB决定但发布未知继续禁写，不凭持久记录或旧结果开放。原同键恢复须旧执行者/迟到路径封闭、新RC原完整结果及真实当前授权/范围/证据，原合法同键续核可同步原决定（不重复写解除），实际新原因/实质变化需独立确认；旧回执不清新原因。历史同键同完整规范内容可靠结果优先于后来变化，等价/可信性不证不猜，GET不恢复、不补登记/同步守卫。正常重启仍先证实际连续性及真实基础，不凭旧库成功放行，已证普通重启不强制每次新灾后审批。解除只清准确原因，不改变原S控制/方向/恢复门、A身份/秘密/混用、P风险/资金/原占用、原生命周期、H/NAV/固定S及原真实授权；本动作发撤/Claim/Permit为0，后续真实合法新调用仍原全部许可及唯一H，旧已接纳无Claim/已有Claim/旧候选均不复活。旧晚事实/新影响正常原链，不自动清E05或改冻结成绩。

C类实际组织：保两功能4HTTP（2GET/2POST，其中1POST为只读预览），1个原S接口组内必要窄只读（原9方法→10），原Account/P两公开组签名不变，P/S早序只增实际固定用途；0新增公开组/表/服务/SSE/第二安全权威。原灾后保护/operation为逻辑复用，实际工程容纳/真实约束未证，若必须扩大安全架构或持久化另获A/B授权。不新增独立重配master/备份导入/强制解除/全局恢复HTTP；B01方案A已独立确认，本批无新实质A/B取舍。普通查询/预览不解密/外部取证/文件诊断写/核清/归并/应用/恢复/交易/清理，真实守卫及原可靠结果/当前独立状态分开、准确有界分页及5s共享预算，SSE仅后续变化提示。未证必要证据绝不显示READY或实际许可。

本批静态自检PASS_WITH_NOTES：AC-20 24、TR-36 40，共64项新验收连续唯一及实际V/X原编号存在；五业务文件原完整正文为实际前缀，原四A/T/P文件174+248+85+156=663项验收原行保持，S原接缝原文保持；58处新增业务相对链接/14实际目标与锚点通过。4候选HTTP唯一主定义、S新增1方法主定义/T实际调用，A原13方法、P原两方法及P/S早序原签名保持。A19/513→20/537、T35/804→36/844、P50/746不变；累计P03 106功能2127验收/79候选HTTP/12组71方法（原104功能2063验收、P02 539不变）。165项独立合成参考断言（启动及真实排他16、连续性与不可复用22、Account来源及当前性26、完整成员与锁核18、经济责任及存续14、解除决定及实际发布28、唯一出口与独立保护23、只读及原结果18）全部通过。为条件化逻辑参考模型及BigInt精确单位算术，实际安全连续性、真实成员及原保护输入须实证，非真实Java/PG/OS/文件/交易所/并发或UI/性能测试；提交未知模型不等于未提交，不证明任意静默回退检测。[J10-5-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/EXECUTION.md#j10-5-closure)保持真实受控恢复/连续性/不可复用/OS及旧路径、实际来源/经济及A/T/P/S完整事务/真实发布、原结果/有界读及后续联合；全部J10-PRE-N01～08、J10-1～4各NOTE、J10-5-PRE-N01～08、J01～J09原NOTE、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09-4 A-01、targetCapacity实际表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原待验保持。全部NOT_EXECUTED，待Human认可本批及实际同步回读；不启动J10-6、Codex、正式迁移、P04/P05、代码或真实账户操作，不操作演示专项。

011补记： Human正式认可J10-5 AC-20/TR-36完整编制、自检PASS_WITH_NOTES、165项合成参考断言、实际GitHub同步及远端回读（df7216d82399c6b1f58748f6d0eae7fc7f888640）和J10-5-N01～03；J10-5正式收口，原真实证据、B01方案A及全部待验继续开放。

<a id="j10-6"></a>

### J10-6 页面、SSE及P03临时稿联合收口

011 Human正式认可前置定点只读核查PASS_WITH_NOTES、J10-6-PRE-N01～08及PF-51/TR-37/AC-21、五SSE、ST-18最小兼容控制摘要接缝、三模块README组织及八文件白名单，按005完整工作标准/008效率优化正式授权完整编制、自检、J10整体/P03临时稿联合静态收口及正常快进同步。父基线 `df7216d82399c6b1f58748f6d0eae7fc7f888640`。限定P QUERY、T QUERY、A SOURCE、S CONTROL-RECOVERY、三个模块README及本文件，不修改其它合同或演示分支。没有新增实质A/B取舍或超白名单。

实际成果与前置责任：
- J10-6-PRE-N01～08保留公共首页及固定交易对窗口、原权威读/本人操作、真实结果/未知/诊断、作用域与身份、跨owner合法接缝、REST权威/SSE提示、UX/PERF/OPT与打印、联合目录/验收及实际技术待验。准确落实见[Portfolio目录](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/README.md)、[Trading目录](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/README.md)、[Account目录](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/README.md)。
- [PF-51](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#pf-51)24验收、[TR-37](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/trading/QUERY.md#tr-37)21验收、[AC-21](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/SOURCE.md#ac-21)22验收。五SSE为P/T各public/events及runs/{purpose}/{businessRunId}/events、A /api/account/events；准确归属/过滤/epoch/cursor、会话及合法同源；REST权威、变化提示、丢失有界补读，单资源一GET在途、5s普通展示/刷新/SSE补读共同预算和退避；连接候选128条且256KiB、全局真实资源保护，合并保影响并集，不能恢复接缝则reset/断开，不阻塞业务。真实结果观察不因展示/刷新/通知/重新配对重启。SSE不授予业务许可、不触发出站/恢复/正式轮/业务写，不建第二权威或持久事件。
- [ST-18兼容摘要](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/strategy/CONTROL-RECOVERY.md#st-18-control-summary)原默认FULL不变，CONTROL_SUMMARY仅准确REAL运行与现有本人会话、无份额扫描；本次定点识别原FULL/ST-19真实成员身份页/点接缝，在[原P生命周期只读方法的窄展示用途](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/portfolio/QUERY.md#real-control-display)兼容PAGE/POINT投影，不增方法/组/HTTP，不作正式轮或写保护依据。未知明确表达，进入具体运行走原ST-21/22本人操作，不提供全局恢复。C类组织含实际BNB展示候选0.01阈值（零、低量、未知独立，非配置/支付/风险/交易资格），新symbol仅原合法Market需要中的公开身份核验，固定窗口不读取全安装灾后列表；不新增安全/经济决议。
- 三模块README从实际定义提取完整功能与候选HTTP目录、公开Java、页面入口、原结果域、共约、验收及跨owner联合导航；[联合收口](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/README.md#joint-closure)、[联合NOTE](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/README.md#joint-notes)、[V/X实际索引](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/README.md#vx-coverage)。模块间原owner职责、真实事务/安全、正常恢复、原全序及前序依赖保持，P02正式43项CONTROL和原ST-56～59打印120完整PrintBlock不修改。

实际静态自检PASS_WITH_NOTES：原106功能2127项验收保持，新3功能67项连续唯一；实际109功能2194项主表验收首列连续唯一及有效V/X，原51编号中48在P03主表直接映射，X-09/X-16/X-20无P03直接编号映射，原P02/P04/P05责任保留，不以计数替代覆盖。84候选HTTP目录Method+URL唯一（40GET含5SSE、44POST）；原12组71公开Java方法按实际主定义/名称核对，0新增方法。P/T/A/S四原业务正文通过去除各新导航行及追加段还原原文，三README不改原定义；新增业务相对链接476处、37目标文件、130个外部目标锚点核对通过，所核文件锚点唯一；无正式正文修改。静态合成参考断言73项（身份12、游标10、dirty竞态9、读取预算8、队列9、结果7、原操作观察8、展示及BNB精确阈值10）通过，仅条件化逻辑模型与BigInt算术，非Java/PG/OS/浏览器/并发/性能/真实账户测试。未重跑原已认可的独立参考断言；原合同、原验收与开放责任按原成果保护。曾遇单次工具调用数限制，改分批完成。

J10整体26功能532验收49HTTP（35→84）、3个原接口组内新增必要方法（68→71）；P03累计P51/770/27HTTP/6组28方法、T37/865/43HTTP/1组7方法、A21/559/14HTTP/4组26方法，另S原辅助接缝1组10方法，合计109功能2194验收84候选HTTP/12组71方法。J10-6-N01～03、J10-N01～02、P03-N01～02见[联合NOTE](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/account/README.md#joint-notes)。全部J10-PRE-N01～08、J10-1～5前置及批次NOTE、J10-6-PRE-N01～08、J01～J09原NOTE、R01～R10（不新增R11）、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09-4 A-01、J09 A-01/A-02/A-03、targetCapacity实际表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原待验保持。全部NOT_EXECUTED。P03仅临时稿联合静态收口，未正式迁移、未Codex独立审核、未Human设计验收；不启动P04/P05、代码、工程验收或真实账户操作。正常快进后的实际同步/回读以实际远端HEAD/Tree/正文为准；待Human认可，不自动启动下一阶段。



011 Human正式认可J10-6实际远端完整编制、联合静态自检PASS_WITH_NOTES、正常快进及独立只读回读（7f4335c098d8514e37683fc4334b3386bc82392a）、现有成果保护及61项独立补充参考断言；接受J10-6-N01～03、J10-N01～02、P03-N01～02，J10整体及P03临时稿联合编制正式收口。73项参考断言为实际远端原记录，不冒称重新执行。P03尚非正式设计HUMAN_PASS；前次认可先保会话，本次按授权补记。

<a id="p03-migration"></a>

### P03 正式迁移前核查与五批路线

父基线 [7f4335c0](https://github.com/ddqqbb/qsp/commit/7f4335c098d8514e37683fc4334b3386bc82392a)、Tree 6a2dad26d11d840f487f2c644164b8e1bf40d9b3，212文件未截断。定点只读核查PASS_WITH_NOTES获Human认可：20份P/T/A临时正文及3份S专项保持，原DATABASE的P01骨架尚需逐核心表设计，J04已确认方案B及J08～J10真实公开接缝须准确正式合入。保护P02原MIG-N01～03、539验收/69场景/52NOTE及P03原2194验收和原合同；不是简单搬文件。

| 编号 | 已认可前置责任 |
| --- | --- |
| MIG-PRE-N01 | 固定实际基线及已认可临时稿完整保护 |
| MIG-PRE-N02 | 三模块逐表数据设计及必要条件字段 |
| MIG-PRE-N03 | 真实原根、唯一性、原子集合及可靠未知 |
| MIG-PRE-N04 | J04方案B及原验收的准确替换映射 |
| MIG-PRE-N05 | J08～J10及原P02公开接缝正式合入 |
| MIG-PRE-N06 | 共同基础、页面、真实身份、接口及资源 |
| MIG-PRE-N07 | 正式路径、唯一主定义及完整导航 |
| MIG-PRE-N08 | 原全部验收、NOTE、技术待验及后续审核边界 |

| 批次 | 已认可路线 |
| --- | --- |
| P03-MIG-1 | 共同数据语义及Account逐表详细候选，完整编制、自检PASS_WITH_NOTES、实际同步回读及Human认可已完成；MIG-1-N01～03保持。 |
| P03-MIG-2 | Portfolio逐表及公共资产/来源/原占用/周期/经济/NAV及冻结，完整编制、自检PASS_WITH_NOTES、实际同步回读及Human认可已完成；MIG-2-N01～03保持。 |
| P03-MIG-3 | Trading逐表、A/T/P/S联合数据收口/全局ER/真实键及原事务，完整编制、自检、实际回读及Human认可完成；MIG-3-N01～03保留。 |
| P03-MIG-4 | [固定完整候选](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#complete-replacements)，22份原文本201块；自检PASS_WITH_NOTES、125参考断言及实际同步已获Human认可，MIG-4-N01～03开放。原31行统计按实际重放修正为32行（24ST/5PF/3TR），不增改授权。 |
| P03-MIG-5 | [正式迁移](#p03-mig-5)：20份P/T/A正式文件、共同数据及P02专项合入、61路径白名单；前置核查获Human认可，正式迁移成果待Human认可；Codex及Human正式验收独立。 |

前3批共用[原DATABASE-P03固定候选](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md)，本次合入[唯一DATABASE](03-DATABASE.md#p03-common-data)，原初步58路径以实际61路径获准白名单替代（20新增/16修改/25条件删除）。原三个S专项与一次性候选仅Git历史追溯。独立审核、问题收口和P03正式设计验收另授权。

<a id="p03-mig-1"></a>

### P03-MIG-1 共同数据语义及Account逐表候选设计

Human正式认可P03正式迁移前定点只读核查PASS_WITH_NOTES、MIG-PRE-N01～08及五批候选迁移路线。按005完整工作标准及008效率优化授权P03-MIG-1共同数据语义及Account逐表详细设计、必要定点核查、主动轻量化、完整编制、静态自检及实际GitHub同步。仅新建docs/V4.0/_draft/DATABASE-P03.md并更新06-WORKFLOW.md两文件；候选稿不得成为第二权威。完整保护原109功能2194验收、84HTTP/SSE、12组71方法、P01/P02及全部原合同、决议、NOTE和技术待验，补记J10/P03临时稿Human认可。A/B实质取舍及超白名单事项独立确认，不预设表数量，不修改正式DATABASE或模块正文，不启动后批、正式迁移、Codex、P04/P05、代码或真实账户操作。完成后停止并提交Human认可。

读取实际Account SOURCE/SECURITY/RECONCILIATION/README，定点核AC-01～21实际数据、身份/权限/文件/绑定、work/获取/R/C/G、原观察与交付、比较/E03/混用/恢复/灾后、原P01逐表规范与共同语义、PF-01与TR-01原根及条件字段。实际21功能559唯一验收重数一致；其他P/T/S及正式合同按不变Blob继承。保护分支main 65506f5076deb305ad99a45ed2850a44007681ea、qsp-v1 d813604e99ee8dca3e5bb22ba01203cdb81f98b7、test/ui-demo 4f54a50a6d287bcbd6e35efa923fefb2dca1428a。

[共同语义](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#p03-common-data)明确StableAccountKey与未证隔离、REAL/模拟scope、真实Order/Fill原根、sourceFlowRef/真实别名、五类经济根/ComponentKey及源/事实/目标/已消费修订；正常QSP原request/buy_snapshot、BT固定配置、有证外部/疑似QSP未知条件区分。保无损Decimal/ExactRatio/UTC微秒及单调epoch，原操作/旧路径封闭、共同全序同库RR/新RC及可靠提交与实际发布独立，B01方案A保守证据闭包，无新增防回退账本；不预设P/T物理表。

[Account候选表](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#account-candidates)21张/313字段定义：每表候选类型、必填条件、业务含义、PK/UQ/关系/索引、创建/更新/安全留存及功能验收定位。实际不同身份/多值关系/独立工作及可靠恢复必要性决定候选组织，不限定最终物理表数；同owner有证等价拆并可优化。原identity/store/binding/credential/operation、source head/coverage/demand/work/slice/acquisition/observation/delivery、external flow/alias、result/difference/candidate/evidence、restriction/mixing release。实际验证、比较attempt、敏感文件原阶段及E03原解释等复用原operation，不为DTO/SSE/短期材料/Permit/预览/每GET或每nonce建持久平台，不新增经济/安全权威。

[局部ER及文件边界](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#account-relationships)、[18项事务及只读定位](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#account-transactions)、[21功能实际表级落点](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#account-data-coverage)完成。真实预留→安全文件→DB STAGED、单绑定/单账户work/单在途、R/C/G/原计量及真实T-PAGE/ACK、同RR比较新RC可靠发布、E03真实后继、逐scope混用解除、AC-20既有证据、旧专属安全清理；A不反查T/P/S。密钥/明文hash/签名/Permit不入DB，原QSPCRED1/GCM及文件/PG独立边界保持；原真实账户/OS/文件、共享资源/来源与工程待验开放。

实际静态自检PASS_WITH_NOTES：21张表313字段，逐表字段唯一/键/索引关系/生命周期/功能验收定位齐全，21实际功能覆盖无遗漏、原559项验收编号唯一；256处相对链接、16实际文件目标（含候选稿自身）、74不同目标锚点均核对通过，27个显式锚点唯一。94项独立合成参考断言通过（身份与原根10、安全与单资格10、文件阶段15、工作计量15、覆盖与时效12、原交付5、核清/归属/解除19、精确分量/保留8）；条件化逻辑模型及BigInt，不是真实Java/PG/OS/文件/外部来源/并发/浏览器/性能验证。自检收紧master候选生成与预期keyId登记先后、原流复合规范键、未知能力不作C、混用实际后继确认及原历史回执、业务时点与真实提交/发布独立、真实异常超限保存保护；未新增实质A/B。新增[MIG-1-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#mig1-closure)，真实源/权限/安全文件/PG/OS、A/P/T共同键及完整事务、留存与正式合入/独立审核待验。原109功能2194验收84HTTP/SSE/12组71方法、P01/P02 HUMAN_PASS及539验收/69场景/52NOTE、R01～R10、MIG-PRE-N01～08、J01～J10全部前置和NOTE、J10-6-N01～03/J10-N01～02/P03-N01～02、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09 A-01～03及J09-4 A-01、J10-5 B01方案A、targetCapacity表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原待验保持。全部NOT_EXECUTED；仅候选稿和本文件，待实际正常快进回读及Human认可，不启动后批、正式迁移、Codex、P04/P05、代码或真实账户操作。


012 Human正式认可P03-MIG-1共同数据语义及Account逐表详细候选设计、完整编制、自检PASS_WITH_NOTES、94项合成参考断言、实际GitHub同步回读（8fd80487ae444c0dc6e3f1fcf8fcf88083c99398）及MIG-1-N01～03；本次获准补记，不重复执行MIG-1原94项。

<a id="p03-mig-2"></a>

### P03-MIG-2 Portfolio逐表详细候选设计

Human正式认可P03-MIG-2编制前定点只读核查PASS_WITH_NOTES、MIG-2-PRE-N01～08、八组数据责任、C类轻量化方向、实际跨owner接缝及两文件白名单。按005完整工作标准及008效率优化，正式授权MIG-2 Portfolio逐表详细设计、必要定点核查、主动轻量化、完整编制、静态自检及实际GitHub同步。仅在docs/V4.0/_draft/DATABASE-P03.md追加Portfolio完整数据候选设计及必要导航和共用引用对齐，更新docs/V4.0/06-WORKFLOW.md并补记MIG-1 Human认可。完整保护MIG-1原共同语义及Account全部成果、Portfolio原51功能770验收、P03原109功能2194验收84HTTP/SSE及12组71方法、P01/P02及所有原合同、决议、NOTE和技术待验。落实原经济根、精确应用分量、资金来源、两层占用、logicalBuy/share、NAV及风险、唯一活动资格、冻结摘要、公共交接和安全清理；不预设表数量，不建立第二经济或数据权威。A/B实质取舍及超白名单独立确认，不修改正式DATABASE或模块正文，不启动MIG-3～5、正式迁移、Codex、P04/P05、代码或真实账户操作。完成正常快进及实际远端回读后停止并提交Human认可。

父基线 [8fd80487](https://github.com/ddqqbb/qsp/commit/8fd80487ae444c0dc6e3f1fcf8fcf88083c99398)、Tree `6979ac1acef526f76f76237e86548c6731b1ca52`。012 定点前置实际读取Portfolio七功能正文及README、原正式DATABASE数据骨架、MIG-1共同/A候选及真实Trading/Account/Strategy接缝，51功能770项原验收编号唯一；27HTTP含2SSE/6组28方法为原实际README目录，未重新独立接口验收。原J09 A-01正整数target最小1及历史兼容、A-02单向结束、A-03初始回撤阈值(0,100%]且无默认/禁用不扩大运行中权限，J04方案B取消历史H转换、PF-32独立原整单保护及J09-4 A-01固定R独立本人ADJUST/COMPLETE均按最新有效决议继承，不修改历史待核措辞或原770验收。无新增实质A/B。

[详细候选](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#portfolio-candidates)完整25张表437字段：每表类型/必填条件/业务含义、PK/UQ/关系/索引、可靠创建更新及安全留存、原功能验收定位。真实稳定活动键/周期、公共与运行资本/单一资产归属、原资金来源/认领、原reservation及多资产分量/独立负担、五类application原根/精确component/receipt/必要effect/待应用影响、logicalBuy/share/原分配、合法资金流锚/NAV状态及必要真实观察/风险、原P操作及不可变摘要/期初末参考。25为当前候选组织非最终表数；MIG-1原题注/共同及Account第1～6节逐字保留，仅顶部插入现行导航。共用Ref、作用域、Decimal/Ratio、TimeUs及实际Integer候选（非Rev），不把外部身份/原修订改成新经济根。

[关系及精确数据](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#portfolio-relationships)、[23项事务及只读定位](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#portfolio-transactions)、[51功能实际落点](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#portfolio-data-coverage)完成。保A稳定账户/真实流归一/观察/固定目标及准确接收回执，T事实/原请求/Claim/真实出口独立，P唯一经济权威，S唯一控制/绑定/H/止损。原经济差额与实际归属/分类/消费、源/事实/目标/已消费及准确回执同事务；原T-MERGE及时影响无空窗、直接无Fill及E03解释后继、原ACK独立；公共BNB不入运行NAV、同一原占用并集、来源资格与实际流前锚、真实结束截止及固定R/真实消费独立、原安全保留；实际P/S早序、A/T及P资本/末端全序、完整成员/空键/真实未知和门内实际发布保持。仅C类组织，不为报价、历史H转换、统计、容量、预览、GET/SSE或恢复建第二权威；MIG-3联核实际T键及全局ER。

静态自检PASS_WITH_NOTES：25表437字段逐表字段唯一、键/索引/生命周期/验收定位齐全；7份Portfolio正文51功能770验收唯一（CAPITAL85/POSITION69/RISK36/LIFECYCLE156/ECONOMICS236/DECISION-INPUT97/QUERY91），51功能数据覆盖通过，原MIG-1内容可逐字恢复；新增866处相对链接、16外部文件目标、113不同链接目标、合计57显式锚点唯一；实际23项事务及只读边界定位。第一轮生成在写入候选正文前由覆盖检查发现PF-27/29/30/35/36纯计算没有显式数据定位，补为读取已有经济basis/分量而不新表，完整候选再检通过；收紧NAV原观察/替代版本身份及准确回执同键真实后继语义。126项合成参考断言通过（原身份14、经济差额13、分配与成本18、来源/占用26、NAV/风险16、责任/生命周期24、未知恢复/留存15），为独立条件化逻辑及BigInt有理数参考算术，不是实际Java/PG/OS/交易所/并发/资源/故障/浏览器工程验证。保所有原P/T/A/S功能与正式文件不变，实际候选Tree/差异及同步回读以真实远端为准。

新增[MIG-2-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#mig2-closure)：真实精度/原根/成本/费用/NAV/来源与PG工程；真实稳定资格空键、联合事务/保护发布、固定R与安全保留及MIG-3实际对齐；实际有界索引/资源、正式合入及原验收语义/路径、P04及独立审核。原MIG-2-PRE-N01～08、MIG-PRE-N01～08、MIG-1-N01～03、P03原109功能2194验收84HTTP/SSE/12组71方法、P01/P02 HUMAN_PASS及539验收/69场景/52NOTE、R01～R10、J01～J10原全部前置和NOTE、J10-6-N01～03/J10-N01～02/P03-N01～02、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09 A-01～03/J09-4 A-01、J10-5 B01方案A、targetCapacity实际表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及原全部技术待验保持。全部NOT_EXECUTED；仅两白名单文件，待实际快进同步回读及Human认可。未启动MIG-3～5、正式迁移、Codex、P04/P05、代码或真实账户操作。


012 Human正式认可P03-MIG-2 Portfolio逐表详细候选设计、完整编制、自检PASS_WITH_NOTES、126项合成参考断言、实际GitHub正常快进及完整远端回读（c8c7a2d6e5e376506bc48d8a64074c56319752a9）、MIG-2-N01～03及C类组织；本次获准补记，未重复执行原126项。

<a id="p03-mig-3"></a>

### P03-MIG-3 Trading逐表详细候选及联合数据收口

Human正式认可P03-MIG-3编制前定点只读核查PASS_WITH_NOTES、MIG-3-PRE-N01～08、九组数据责任、C类轻量化方向、实际A/T/P/S及Market数据接缝、全局核心ER方向、独立演示分支保护及两文件白名单。按005完整工作标准及008效率优化，正式授权MIG-3 Trading逐表详细设计、必要定点核查、主动轻量化、完整编制、A/T/P/S联合数据收口、全局核心ER、静态自检及实际GitHub同步。仅在docs/V4.0/_draft/DATABASE-P03.md追加Trading完整详细候选及联合数据收口，允许必要导航、共用引用及有证等价接缝澄清，完整保护MIG-1/2原成果；更新docs/V4.0/06-WORKFLOW.md并补记MIG-2 Human认可。完整保护Trading原37功能865验收、P03原109功能2194验收84HTTP/SSE及12组71方法、P01/P02及全部原合同、决议、NOTE和技术待验。落实原唯一请求/Claim/Permit/H、真实订单及Fill根、逐费项、原待交及回执、取消及接管、共同模拟、REAL编排、E05原遗留及安全保留、灾后保护及跨owner完整原子集合。不预设表数量，不新增第二权威或防回退平台，严格保护P04边界。A/B实质取舍及超白名单事项独立确认，不修改正式DATABASE或模块正文，不启动MIG-4/5、正式迁移、Codex、P04/P05、代码或真实账户操作。完成正常快进及完整实际远端回读后停止并提交Human认可。

固定实际父基线 [c8c7a2d6](https://github.com/ddqqbb/qsp/commit/c8c7a2d6e5e376506bc48d8a64074c56319752a9)、Tree `d594bd9cd365cd1f74f1d095116935b3b5aa076f`。012 前置及本轮实际核Trading七功能正文、A/P实际候选及原正式DATABASE/真实跨owner接缝。37功能865验收，实际A559/P770/T865合计109功能2194唯一连续原验收，A另9行原验收映射不重复计。84HTTP含5SSE/12组71方法为原联合目录，不冒称独立接口验收。保护分支本轮始点main 65506f5076deb305ad99a45ed2850a44007681ea、qsp-v1 d813604e99ee8dca3e5bb22ba01203cdb81f98b7、test/ui-demo 0fad6674e40c547a2ca984f6a894e39f6d45a685；演示分支相较MIG-2完成时4f54a50a已有独立变化，前置Human已确认隔离；不读演示内容/回退或操作该分支。

[Trading逐表详细候选](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#trading-candidates)19表364字段，原Intent/OriginalRequest严格一对一同表保双原身份、真实授权成员、唯一DispatchClaim、真实Order/alias、真实或模拟Fill/逐项fee、原事实版本、统一T-MERGE接收/实际子范围/经济待交、取消、simOrder/唯一观察/真实覆盖、当前E05遗留、原operation、T影响头及原保护。每表类型/条件/业务含义、PK/UQ/关系/索引、生命周期及安全保留、原功能验收定位齐全。实际H及Permit依原唯一边界，Permit/签名/秘密不入库；无第二发送状态、Claim租约、第二经济/绑定、通用消息/恢复平台、专属灾后表或永久完成遗留史。真实费用后继/实际覆盖、原取消同目标竞争及R05/PF-32真实关系保持；模拟原模型/首目标、全成或零成、费用及真实顺序，P04槽/终态/整体删除未编制。

[局部ER](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#trading-relationships)、[33项事务及只读定位](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#trading-transactions)、[37功能导航](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#trading-data-coverage)。[联合键及实际接缝](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#joint-data-keys)准确A固定DeliveryKey及实际子范围、T接收/事实版本/固定经济待交、P目标/准确消费回执，实际接收/应用/未解/ACK分别，直接T事实E03不造A observation/ACK，无保护空窗。联合16.3依据TR-12 §4/PF-03实际无Fill原责任效果，原P application_component/effect ROOT原键和全部语义保留，两既有表各补effect_parent_kind及responsibility_key（共4字段），root_id条件及RESPONSIBILITY准确原责任+ComponentKey唯一分支；不造第六经济根/新表/F/新接口，不重复应用已成分量，不将未知根造目标，同一reservation/容量及E05固定R保持。C类等价澄清，原A/P第1～11节逐字保留，正式合入收敛同一字段规范。无新增实质A/B。

[全局核心ER](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#joint-core-er)三组图及原M/S正式候选、A/P/T局部，[31项联合原子集合](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#joint-atomic-sets)定位真实T-PAGE/T-MERGE/T-ECON/两级ACK/T-ACCEPT/T-CLAIM/H、P经济/周期及S正式轮、绑定/混用/E03/灾后/遗留及独立清理；真实P/S早序→A→T→P资本→末端，实际完整成员/空键/非DB在途、DB提交及守卫发布独立，原旧路径封闭+新RC查完整结果，无跨owner私表/级联或协调服务。累计65表、1114逐表字段+4联合补充=1118字段，109功能导航。Market三表及Strategy九表原P02引用不重复计入，P04仅原骨架接缝，非最终物理数量。

静态自检PASS_WITH_NOTES：65表字段内唯一，A313/P437/T364实际字段及16.3四补充字段，21/51/37功能数据导航；实际559/770/865主定义验收连续唯一，完整候选3128行，原MIG-1/2正文除现行顶部导航逐字恢复。全稿2188处相对链接、26外部文件目标、228不同链接目标、84显式锚点唯一；本批新追加及现行导航1071处/115不同链接目标；外部486+596处分两批实查，内部全部定位。T局部及三组全局ER共96关系线/64实际不同节点，均在候选或原P02表实际定义（静态节点检查，非Mermaid渲染/物理FK验证）。一次完整链接/统计批超工具调用上限，未形成完整候选Blob，拆分生成/核查通过；字段脚本正则结束边界少计，改逐行区段计数得真实313/437/364；WORKFLOW旧状态出现三处非预计两处，保护检查先停止，定点定位3处后更新。实际安装级保护不造第三执行域、模拟顺序索引依实际simOrder、A原固定父目标/子接收规范键、无Fill原责任分支收紧。154项独立合成参考断言全部通过（身份及接纳21、事实费项15、N1/Claim/H及取消17、交付及原子模型25、原责任效果18、模拟31、遗留/未知/灾后27），条件化逻辑/BigInt精确整数及网格/原子集合模型，非实际Java/PG/OS/网络/交易所/并发/资源/故障/UI验证，未重跑原94/126。实际211非白名单文件Tree/Blob/mode/type保护及同步以候选Tree及真实远端回读为准。

新增[MIG-3-N01～03](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/DATABASE-P03.md#mig3-closure)：真实原根/fee/Claim/H/不可复用、无Fill实际分量及安全留存；实际同库事务/完整成员/真实发布/旧路径与两级接收/ACK及资源/删除；全局ER/候选非DDL、MIG-4/5准确正式合入/原验收/独立审核与P04/P05。MIG-1-N02/MIG-2-N02联合候选对齐已展开但不关闭工程待验。全部MIG-3-PRE-N01～08、MIG-PRE-N01～08、MIG-1-N01～03、MIG-2-PRE-N01～08/MIG-2-N01～03、原P03 109功能2194验收84HTTP/SSE/12组71方法、P01/P02 HUMAN_PASS及539验收/69场景/52NOTE、R01～R10、J01～J10原全部前置及NOTE、J10-6-N01～03/J10-N01～02/P03-N01～02、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09 A-01～03/J09-4 A-01、J10-5 B01方案A、targetCapacity实际表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原待验保持。全部NOT_EXECUTED，P03尚非HUMAN_PASS；仅两文件，待实际快进/回读及Human认可，未启动MIG-4/5、正式迁移、Codex、P04/P05、代码或真实账户操作。


012 Human正式认可P03-MIG-3 Trading完整逐表详细候选设计、A/T/P/S联合数据收口、全局核心ER、16.3无Fill原责任效果四字段及条件唯一性的C类等价澄清、静态自检PASS_WITH_NOTES、154项合成参考断言、实际GitHub正常快进及完整远端回读（9b9a12c786d13d102c4c97a9cd24e50110c7769c）、MIG-3-N01～03和本批轻量化组织。正式认可P03三个模块详细数据候选及联合数据设计收口。 本次获准补记；未重复执行154项原参考断言。

<a id="p03-mig-4"></a>

### P03-MIG-4 P02专项完整定向合入候选

Human正式认可P03-MIG-4编制前定点只读核查PASS_WITH_NOTES、MIG-4-PRE-N01～08、六组工作责任、实际J04/J05/J08～J10专项替换映射、C类轻量化、实际正式目标文件分析及两文件白名单。按005完整工作标准及008效率优化，正式授权MIG-4完整定向合入候选编制、必要定点核查、主动轻量化、完整替换及增补正文、原验收ID及实际语义前后映射、共同数据/接口/事务/导航对齐、静态自检及实际GitHub同步。仅新建docs/V4.0/_draft/P02-INTEGRATION-P03.md并更新docs/V4.0/06-WORKFLOW.md两文件，补记MIG-3 Human认可。候选必须有实际目标位置、固定原Blob、完整可合入正文及检查，不止待办清单，不成为第二权威。完整保护MIG-1～3、原P02 81功能539验收37HTTP/SSE及8组37方法、69场景52NOTE、P03 109功能2194验收84HTTP/SSE及12组71方法、P01/P02及全部原合同、决议、NOTE和技术待验。准确落实J04方案B及ST-41原十二项、PF-33～37与PF-32保护、J08-5混用、J09生命周期十方法、J10-5/6灾后及控制摘要/PAGE/POINT、共同OperationView及SSE、字段和原事务。A/B实质取舍及超白名单独立确认，不改正式正文、原三个Strategy专项及DATABASE-P03，不启动MIG-5、正式迁移、Codex、P04/P05、代码或真实账户操作。完成正常快进及完整实际远端回读后停止并提交Human认可。


> 历史编制授权记录。Human已于MIG-5前置正式认可本批完成、原自检和实际远端回读；31行原统计按MIG-5实际重放修正为32行，非额外验收或实质业务变更。
实际父基线 [9b9a12c7](https://github.com/ddqqbb/qsp/commit/9b9a12c786d13d102c4c97a9cd24e50110c7769c)、Tree `2a1f93a0d45377c9ea6831bfe399e4e756763673`，213个原文件；保护分支始点main 65506f5076deb305ad99a45ed2850a44007681ea、qsp-v1 d813604e99ee8dca3e5bb22ba01203cdb81f98b7、test/ui-demo 0fad6674e40c547a2ca984f6a894e39f6d45a685。原P02功能正文12份与0aef202a基线Blob一致，公共导航以实际父基线为准。原P02 MK22/103、ST59/436合计81功能539唯一验收；P03原109/2194/84HTTP/SSE/12组71方法保护。

[完整候选](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#integration-scope)实际Blob `2685e50ab09a8df8fb6331c18f089f296deb16e4`，1498逻辑行，22份固定原文本（15份未来正式目标、6份P/T迁移复制件、1份DATABASE-P03合入复制件）、201完整逐字旧/新替换块；[六组责任](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#integration-decisions)、[可重放正文](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#complete-replacements)、[验收映射](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#acceptance-preservation)、[未来迁入及锚点映射](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#migration-map)。J04已认可方案B的ST-41十二项映射及实际S阶段字段、应用/正式轮/历史/原单保护；PF-33～37原权威/精确值及PF-32；J08-5原ST-21/22混用四条件/原效果/原事务；J09十方法、P周期/T编排、实际S参与；J10-5灾后只读证据及J10-6 FULL/POINT/CONTROL_SUMMARY与P窄PAGE/POINT、公共非运行OperationView、五SSE；共同身份、锁顺序及真实事务准确承接。J09 A-01已确认的新容量最小1及历史兼容，原待核历史不冒充未决新规则。MIG-3 §16.3四字段和互斥条件唯一性准确收敛于未来03中两表字段，16.3仅保真实语义解释；原五类根、实际无Fill责任、原消费/效果/固定R及原安全保护不变。原P02 37HTTP/SSE/8组37方法与P03含S附属10方法不重复计数，不新增功能、接口、方法或物理表。无新增实质A/B。

[自检](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#mig4-verification)PASS_WITH_NOTES：22份原Blob/实际旧文本、201块逐块重放及差分逆解析通过；原锚点、原验收首列ID及V/X、局部引用保护，替换块128处相对文件引用/89不同目标+片段/33份实际目标（迁移虚拟映射）通过；23条ST、8条P/T原验收行定向映射，其它验收行不改，69项场景首列及顺序相同、52编号NOTE保留。十方法实际定义核对；125项独立合成参考断言（J04 21、混用35、生命周期24、清理8、展示18、OperationView 8、无Fill父键6、容量5）通过，非真实工程或独立审核；未重跑MIG-1～3参考断言。编制期间实际原行保护停止预设位置错误后改唯一定位；修正ResumeEffects表尾与J05段落位置再重放，另补一块16.3字段规范收敛；无异常分支写入。全部实际正式正文、原三个Strategy专项及DATABASE-P03不修改，候选内容仅MIG-5输入。下一批必须完整核实际正式Tree、所有迁移引用、单一主定义、原验收保护及删旧前安全，不能以本次静态局部链接检查替代。

新增MIG-4-N01～03见[实际候选](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/_draft/P02-INTEGRATION-P03.md#mig4-verification)：原J04真实阶段/精确值/证据及原单、容量实际验证；真实A/P/S/T事务、权限/代次/守卫/完整成员和展示资源验证；MIG-5全Tree/全部引用/唯一03及实际验收保护、独立审核和P04/P05。MIG-PRE-N01～08、MIG-1～3全部前置及NOTE、MIG-4-PRE-N01～08、R01～R10、J01～J10及原决议、P01/P02 HUMAN_PASS、P02 81/539/37HTTP/SSE/8组37方法/69场景52NOTE、P03 109/2194/84HTTP/SSE/12组71方法、B/N/V/X/SEC、E05/F05、UX/PERF/SEAM/OPT及全部原开放责任保持。J06-5-N02、B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04不关闭。当前两文件白名单，实际同步以正常快进及远端HEAD/Tree/两份完整正文回读为准；待Human认可，不启动MIG-5、正式迁移、Codex、P04/P05、代码或真实账户操作；全部工程NOT_EXECUTED，P03尚非HUMAN_PASS。


<a id="p03-mig-5"></a>

### P03-MIG-5 正式迁移、完整自检及交付

Human正式认可MIG-4完整定向合入候选、自检PASS_WITH_NOTES、201块重放、原验收映射、125项参考断言及实际同步回读（[固定父提交](https://github.com/ddqqbb/qsp/commit/55a53827a6fac77d4669298df36f5e7a16420a54)）、MIG-4-N01～03；认可MIG-5前置定点只读核查PASS_WITH_NOTES及MIG-5-PRE-N01～08、32条实际验收行变化统计修正、ST-41内部命名、schedule_anchor原SHADOW/Backtest条件保护、历史状态澄清、唯一DATABASE及全量引用、61路径白名单。按005完整工作标准与008效率优化正式授权完整迁移、必要定点核查、主动轻量化、实际完整正文合入、自检、条件安全删除及正常快进同步。本次仅DOCS_ONLY，不启动Codex、P04/P05、代码、DDL、账户、真实交易或P03正式验收；A/B及超白名单独立确认。

实际固定父HEAD `55a53827a6fac77d4669298df36f5e7a16420a54`，Tree `5fc72d43839caa04ff343f0e85fd1910ccccadc4`，214文件；保护分支main 65506f5076deb305ad99a45ed2850a44007681ea、qsp-v1 d813604e99ee8dca3e5bb22ba01203cdb81f98b7、test/ui-demo 0fad6674e40c547a2ca984f6a894e39f6d45a685。61路径精确范围相对V4.0：新增modules/account四份（README/RECONCILIATION/SECURITY/SOURCE），portfolio八份（CAPITAL/DECISION-INPUT/ECONOMICS/LIFECYCLE/POSITION/QUERY/README/RISK），trading八份（ACCOUNT-BINDING/EXECUTION/FACTS/LEGACY/LIFECYCLE/QUERY/README/SIMULATION）；修改00～06七文件、Strategy八文件（APPLICATION/BUY/CONTROL/EVALUATION/HISTORY/README/STOP-LOSS/TAKE-PROFIT）、Market PRICE；仅全部实际承接并完成候选保护检查后移除对应20份旧路径、三个S专项（H-TRACKING/CONTROL-RECOVERY/LIFECYCLE）及DATABASE-P03、P02-INTEGRATION-P03共25份。全部原临时稿以父提交固定Blob追溯，不保留第二权威。原其余173文件完全保护。

| 前置NOTE | 本批实际承接及继续责任 |
| --- | --- |
| MIG-5-PRE-N01 | 固定HEAD/Tree、原合同、准确白名单及保护分支；同步前后核实际ref。 |
| MIG-5-PRE-N02 | 22份原Blob、201个完整替换块按原逻辑行及逐字旧文本重放；实为24 ST + 5 PF + 3 TR共32原功能验收定向行，原首列/V/X不变，ST-41内部统一prepareTrackingTransition/checkTrackingBasis。 |
| MIG-5-PRE-N03 | [唯一DATABASE](03-DATABASE.md#p03-common-data)：原130行P/T/A骨架由65详细候选表1118字段（A313/P441/T364）及原安全约束落点替代；P02十二表共77表，31项[联合原子集合](03-DATABASE.md#joint-atomic-sets)，原四补充字段收敛在两既有表；非物理DDL。 |
| MIG-5-PRE-N04 | [schedule_anchor](03-DATABASE.md#table-strategy-runtime)保REAL首次START、SHADOW初始化固定不重设、BT原固定计划；原P04骨架、模型、留存和独立授权不变。 |
| MIG-5-PRE-N05 | 迁入文件按真实源目录解析、按实际目标重算相对链接；已合入专项指唯一主定义；历史工作记录固定父提交链接；最终候选全路径/片段及旧路径安全移除须实际检查。 |
| MIG-5-PRE-N06 | 190功能2733验收、121HTTP/SSE、20组108方法，P03附属Strategy十方法不重计；原69详细场景、52NOTE、V20/X31、全部B/N/SEC及原验收语义保护。 |
| MIG-5-PRE-N07 | J04方案B、J09 A-01～03/J09-4 A-01、J08-5混用、J10-5 B01、控制摘要/PAGE/POINT/OperationView和五SSE实际合入；历史待核措辞明确为历史，不重开决议或关工程待验。 |
| MIG-5-PRE-N08 | 按正常快进提交完整候选，仅在全量自检通过后移动分支，实际远端回读及Human认可；Codex独立审核及设计验收另授权。 |

现行导航：[Portfolio](modules/portfolio/README.md#functions)、[Trading](modules/trading/README.md#functions)、[Account](modules/account/README.md#functions)、[P03联合收口](modules/account/README.md#joint-closure)、[P03验收](04-DEVELOPMENT.md#p03-verification)、[决议正式落点](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p03-integration)、[全局核心ER](03-DATABASE.md#joint-core-er)。J04原专项[ST-41](modules/strategy/TAKE-PROFIT.md#st-41)，J08-5及J10-6 [CONTROL](modules/strategy/CONTROL.md#st-21-22-mixing-recovery)及[摘要](modules/strategy/CONTROL.md#st-18-control-summary)，J09十方法及J10-5灾后证据[Strategy实际参与](modules/strategy/CONTROL.md#real-runtime-participation)。

实际静态检查记录：PASS_WITH_NOTES。22份固定原Blob、201替换块完整重放；29份新增/定向模块文件实际Git Blob回读与获准完整正文相等（仅排除授权题注、原链接重定位及ST-41内部名称）；5份其余原模块文件Blob不变。190功能/2733原验收ID唯一，实际24ST+5PF+3TR共32行语义定向，其他验收不变（迁入链接按真实位置重算）；69场景27/42首列及顺序保持、两条利润场景定向变化；52原NOTE首列及顺序保持，仅R07 NOTE-01、P02-PRE-N05定向，V20/X31保持（V-10、X-04/X-30定向）。实际README接口目录121HTTP/SSE及20组108Java方法（含S附属10）；65表1118字段逐行与批准候选重放一致，77实际表锚点、31联合原子集合，P04原骨架逐字相等。41份正式候选及根README/AGENTS实际Blob回读，按最终保留路径检查5433相对引用及目标显式锚点、3个历史外部相对锚点、343个固定父提交旧稿引用（271不同目标及片段，25源文件逐一回读），无未解决错误或当前旧路径链接。前置165份V1/V2/V3入链扫描及本次168份非V4 Blob保持，确保不改历史。首次共同文件替换保护拒绝3处非唯一文字，改用实际完整上下文后通过；跨组锚点汇总漏录Market SOURCE的mk-12/budget，实际Blob复核存在。未生成额外A/B或超白名单改动。原旧25份路径在全部候选验证前均保持；最终删除仅获准集合，最终Tree及同步以实际远端回读为准。非独立Codex审核，未重跑既有参考断言，所有工程NOT_EXECUTED。

| 开放NOTE | 实际后续责任 |
| --- | --- |
| MIG-5-N01 | 实际精确字段表示、真实稳定身份/外部来源、原根及条件唯一性、资金/费用/价格、原完整原子集合、PG/故障/发布/安全留存及实际跨owner调用须工程证据；MIG-1～4及全部旧NOTE保持。 |
| MIG-5-N02 | 真实权限/OS/秘密/唯一出口/不可复用、实际恢复与完整成员、E05固定R及原保护、三用途隔离、资源/查询/SSE及浏览器验证仍开放；J06-5-N02、B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04不得关闭。 |
| MIG-5-N03 | 正式迁移成果Human认可后另授权Codex独立审核、按实际问题最小收口及P03正式Human设计验收；P04/P05/P06及代码、真实账户操作均另授权。原P01/P02历史HUMAN_PASS保持但不覆盖新变化。 |

<a id="p03-review-fix"></a>

### P03 独立审核回收与六文件最小修订

**基线与Human确认。** MIG-5提交f30ae560f110653802ce7927cdc7620a78d69955、Tree ea10d9f1ee62229015b6000d8005c519eb4770bf已获Human正式认可，编制收口，MIG-5-N01～03开放。2026-12-08独立只读报告QSP V4 P03正式设计审核为REWORK_REQUIRED：QSP-P03-REV-01（P1/C）指出ST-11缺少合法P真实份额分页与基础事实读取；QSP-P03-REV-02（P2/C）指出README仍称A/P/T尚未编制。报告记载43文件全文、61路径、201块重放、2733验收与引用检查通过；这不消除公开接口缺口，也不等于工程通过。报告及一次性附件由Human提供，未加入仓库或重跑其全部核查。

**本次授权。** Human认可两项发现、沿现有readRealCycleBasis窄展示能力补齐ST-11 REAL用途的C类方向及六文件准确白名单：modules/portfolio/QUERY.md、modules/portfolio/LIFECYCLE.md、modules/portfolio/README.md、modules/strategy/APPLICATION.md、00-README.md、06-WORKFLOW.md；零新增/删除。授权完整最小正文、自检及正常快进同步，完成后停止，Codex定点复核另授权。原MIG-1～5、P01/P02、全部合同/决议/NOTE/验收、工程待验保护；A/B及超白名单独立确认。

| 发现 | 修订落点与必须保护的原合同 |
| --- | --- |
| REV-01 P1/C | [P唯一展示合同](modules/portfolio/QUERY.md#real-control-display)区分CONTROL及仅ST-11 PAGE的APPLICATION，复用原方法签名；[应用页基础事实](modules/portfolio/QUERY.md#real-application-display)逐分量定义Q、管理/买入依据、人工锁、原责任/影响和缺证，P真实成员有界枚举，S缺行不漏P份额。 [LIFECYCLE](modules/portfolio/LIFECYCLE.md#real-cycle-api)及[P目录](modules/portfolio/README.md#java-api)指向唯一值类型；[ST-11](modules/strategy/APPLICATION.md#st-11)及[应用依据](modules/strategy/APPLICATION.md#application-basis)明确实际调用及P/S读边界，不再以“留P03”代接口。页面集合不变成本人selectedShareIds；PF-33/34、ST-12/13原用途/空选择/完整确认及写保护不变。 |
| REV-02 P2/C | [README维护规则](00-README.md#maintenance)准确表述M/S/A/P/T已迁入，BT/Shadow完整详细设计仍留P04；保无预建空文件、独立授权、原验收及工程未执行。 |

原ST-11-T01～03及PF-51-T20～23在原ID和V/X首列下补强：101份额稳定100+1、缺S行、未选择/跨页选择、动态成员/真实游标失效、P/S分量缺证/页失败、用途混搭、CONTROL_SUMMARY/POINT回归及展示不得成为写保护。其余原验收不改，不新增功能/HTTP/公开Java方法/表或反向依赖；保190功能2733验收、121HTTP含7SSE、20组108方法及原详细表设计。上述计数为原正式基线保护目标，未用本次片段检查冒称完整重验。

**实际检查与未完成范围。** 已在固定基线读取全部被替换的实际旧段并核各文件Blob；在仓库外制作具有整文件Blob前置校验的精确补丁，检查替换块不重叠、原7条验收首列、表格/围栏/锚点及定点引用；独立有限参考模型验证101/分页、缺S、选择分离、用途隔离、失败与缺证分量等文本推导。不是Java/PG/浏览器/实际账户测试，不证明真实分页SQL或并发通过。前次GitHub写入动作不可用且终端无法连接，故仅保留补丁及检查证据；本次恢复GitHub写入能力，实际读取六份完整原文并核Git Blob、11块完整原段与补丁，续行完整候选及实际同步，不以片段检查代替。本次完整候选静态自检PASS_WITH_NOTES：完整6份原始正文独立重算Git Blob均匹配固定父Tree；11块原段及已保存补丁新正文逐项校验通过，5份非WORKFLOW文件按原补丁完整应用，WORKFLOW仅续记本次实际执行状态/证据。实际候选Tree保持209文件、V4.0共41文件，精确6修改/0新增/0删除、其余203个原Blob及mode保持。6份完整候选正文回读检查277项受影响文件内原功能验收行（P QUERY 91、LIFECYCLE 156、S APPLICATION 30）首列及顺序保持，仅7行既有ST-11-T01～03/PF-51-T20～23按授权补强，无新增删除ID；其他验收由原Blob保持证明。完整6文件中原显式锚点全保、2个必要新锚点、表格列宽无新增异常；实际扫描436处相对目标定义均有文件目标，新增18处相对引用定义（按来源文件及URL去重15项）逐一核实际目标及片段，未发现失效或新增外部链接。未修改PF-33/34原公开用途、DATABASE、原接口目录方法/签名、业务写及控制摘要/POINT边界；原190功能、2733验收、121HTTP/SSE、20组108方法、77表及所有原待验通过原基线和精确差异保护，不冒称再次独立全量审核。前次40项有限参考断言结果保留，本轮未重跑历史模型，未执行任何工程或真实账户测试。保护分支test/ui-demo在本次前已独立更新至fbb94c8c68b3c305f41f8e659fa55a3a0131d9ed（非本批变更），按其实际最新基线保护，与main及qsp-v1同样不写。最终Tree及提交范围、正常快进和实际远端回读须以本次实际结果确认。原Codex结论仍为REWORK_REQUIRED，定点独立复核及Human正式设计验收尚未执行。

MIG-5-N01～03、原52NOTE、69场景、V/X、J00～J10、B-01～05、N1/N2/N3、SEC、J06-5-N02、E05-N04、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED均保留。后续定点复核及Human正式设计验收未执行；不自动启动P04/P05、代码、物理DDL或真实账户操作。

<a id="p03-lab-absorption"></a>

### P03 正式验收前实验定向吸纳（DOCS_ONLY）

**历史复核补记（PRE-N01）。** 上一轮六文件修订实际提交 [2e389c07dae0ddfafd3932bba05aff7860abaa8f](https://github.com/ddqqbb/qsp/commit/2e389c07dae0ddfafd3932bba05aff7860abaa8f)，Tree 9ce3a9851ea1dcbbcbb0f9ec37767bf4d388489b，父f30ae560f110653802ce7927cdc7620a78d69955，六改+74/−31、0新增删除。Human已认可修订及静态PASS_WITH_NOTES、实际回读。2026-12-08 Codex报告《QSP V4 P03 REV-01 / REV-02 独立定点只读复核报告》结论PASS，两原问题解决、无新增设计阻断/NOTE；报告记载3084行六文件全文、809次引用核查、50项有限参考检查、277条受影响验收仅7条补强及270条整行不变、2733总验收保留。ChatGPT随后实读远端HEAD、差异、前后12个Blob、277验收首列与七行差异及DATABASE事实来源，交叉复核PASS；未读取Codex本机附件或重跑其模型。两方PASS均获Human明确认可，主动暂缓P03正式验收。原首次REWORK_REQUIRED保留；前节原修订阶段未复核/待认可文字为当时记录，不覆盖本节。证据来源为Human交付的真实报告及正式会话认可，不新增报告文件，不虚构Git内报告。

**本次授权。** Human认可实验室吸纳前只读核查PASS_WITH_NOTES及PRE-N01～04，选择B：LAB-03/07/10关键正确性安全合同，LAB-04/05/06条件算法与反例；LAB-08/09留P04/P05。独立确认H-A（HUMAN_CONFIRMED）：保持原严格时效、真实不可撤回条件接受，未证真实出口禁用，不采H-B，不改变READ_HANDOFF。按005完整工作标准/008效率优化授权一次定向正文、原验收增补、自检和实际正常快进同步；仅SYSTEM、T EXECUTION、A SECURITY、P ECONOMICS、P CAPITAL、A RECONCILIATION及本文件七现有文件。无新增功能、HTTP/SSE、Java公开方法、表/字段、R11、第二权威或平台。新A/B实质取舍与超白名单另授权；不重复运行任何实验、不操作实验室、不启动Codex/P04/P05/P06/代码/真实账户，完成后停点。实验室main固定d65b6a69b8e17da9237e5288de2d79c27339fe8d，[RUNS](https://github.com/ddqqbb/qsp-lab/blob/d65b6a69b8e17da9237e5288de2d79c27339fe8d/docs/RUNS.md)及六实际分支头与固定报告匹配；历史RUNS仍为原登记，正式吸纳认可后由实验室窗口另行处理。

| 固定证据 | 正式落点及本次实际处置 |
| --- | --- |
| [LAB-03](https://github.com/ddqqbb/qsp-lab/blob/7a8cdf2d911d1f2304b715b3412ba9da4cad884d/experiments/lab-03/REPORT.md)、[H06原报告](https://github.com/ddqqbb/qsp-lab/blob/7a8cdf2d911d1f2304b715b3412ba9da4cad884d/evidence/lab-03/REPORT.md)、[独立代理复验](https://github.com/ddqqbb/qsp-lab/blob/7a8cdf2d911d1f2304b715b3412ba9da4cad884d/evidence/lab-03/review.md) | [TR-08 H-A](modules/trading/EXECUTION.md#n1-claim-h)、[TR-09实际传输](modules/trading/EXECUTION.md#real-transmission)：严格条件接受、H06最后检查间隙、默认缓冲客户端隐藏重放；受限JDK仅候选。真实H/预算/时钟、TLS/代理/HTTP2/DNS及全部真实出口待验。 |
| [LAB-07](https://github.com/ddqqbb/qsp-lab/blob/2298b110267cf012a90a391226fee4fcb107e815/experiments/lab-07/REPORT.md) | [SYSTEM原操作恢复](02-SYSTEM.md#operation-recovery)、[PF-03](modules/portfolio/ECONOMICS.md#pf-03)：新RC语句、持锁查无与事务外旧worker、持久代次及封闭自身未知、空键实际排他；真实COMMIT协议两种故障。TR-04 ACK及DATABASE不改，生产全入口/注册封闭未知/故障转移待验。 |
| [LAB-10](https://github.com/ddqqbb/qsp-lab/blob/2f63f1fb9dabddfbbe39f8ea08f5372eda7fca3c/experiments/lab-10/REPORT.md) | [TR-08共同排他](modules/trading/EXECUTION.md#os-egress-lock)、[AC-08](modules/account/SECURITY.md#ac-08)、[AC-15](modules/account/SECURITY.md#ac-15)、[AC-16](modules/account/SECURITY.md#ac-16)：同inode别名通道失效、原子移动非无覆盖、COMMIT前禁止头与可靠停用/删除分离、真实排空及最终持久栅栏。小型Linux候选非最终选型；LAB-10-N01～03及SECRET_STORAGE_UNVERIFIED保持。 |
| [LAB-04](https://github.com/ddqqbb/qsp-lab/blob/30dff2060a38aedb8441c8006281e4a433d99313/experiments/lab-04/REPORT.md) | [PF-27](modules/portfolio/ECONOMICS.md#pf-27)/[PF-29](modules/portfolio/ECONOMICS.md#pf-29)：混合费用8.6超纯max8，条件联合界9；固定费用非减的已证前向段必要界，严格失败tick排除；额外粒度/单ceil仅工程候选，原非单调、最小性、用途域、最终核价、4096及真实收费待验。 |
| [LAB-05](https://github.com/ddqqbb/qsp-lab/blob/103d332f51cb17f84fa2372001f90998c68f5f66/experiments/lab-05/REPORT.md) | [PF-22](modules/portfolio/ECONOMICS.md#pf-22)/[PF-23](modules/portfolio/ECONOMICS.md#pf-23)/[PF-25](modules/portfolio/ECONOMICS.md#pf-25)：离散目标差额[-1,+1,+1]、有证无注入双成本直接公式、完整分量后继闭包；整数余数仅候选；实际完整依赖、资金分类/NAV、T-ECON、资源待验。 |
| [LAB-06](https://github.com/ddqqbb/qsp-lab/blob/ac0e396838251fdd44f0847dc22bb46a48de282e/experiments/lab-06/REPORT.md) | [PF-10](modules/portfolio/CAPITAL.md#pf-10)、[AC-06](modules/account/RECONCILIATION.md#ac-06)：有证分片并集、纯加法独立坐标最坏前缀；负界不证实际历史必非法，原覆盖、责任、资金流、实际成员、AC-07最终复核保持。 |

PRE-N02：H-A实际条件接受/时钟线性化、limiter及真实短门待验，未证禁真实出口。PRE-N03：全部实验仅其实际有限条件，真实安全平台、来源/收费、生产事务、资源及灾后仍待验；LAB-10-N01锁/句柄/第三方路径、N02平台原语/对象及native生命周期/持久性/密码学/每key边界、N03完整Account事务/停用未知/头恢复/封闭排空/短期材料及灾后验证保持。PRE-N04：原复核PASS仅固定父基线，新增差异另获Codex独立增量复核，不标P03 HUMAN_PASS。所有实验先前ChatGPT PASS_WITH_NOTES为技术审阅而非独立复跑；本次只读固定证据，未复跑实验。LAB-08/09不吸纳、不删除原分支或证据。

**原验收增补映射（保原ID、V/X首列和原输入/预期）。** TR-08-T02（真实锁句柄）、T13/T22（H06及条件接受）、TR-09-T07/T08（独立完整请求计数/实际禁重送）；AC-08-T02/T21/T29～33（共同锁/无覆盖/禁止头/可靠停用/排空/最终栅栏及删除证据）、AC-15-T10/T11、AC-16-T03～06（停用与删除分离）；PF-03-T09/T15（真实COMMIT协议、新RC及旧worker）、PF-22-T07（完整目标差额）、PF-23-T04/PF-25-T06/T11（双成本/完整依赖）、PF-27-T07/PF-29-T06/T07/T10（混合及有证跳跃/资源）、PF-10-T02/T03及AC-06-T21/T22（原分片并集及有限前缀）。本次增补32条既有验收，无新增/删除ID或原语义撤销；原MIG-5的32条历史迁移映射及REV-01/02七行原修订保持，不与本批32条混淆。

**联合静态自检。** 固定父Tree 9ce3a9851ea1dcbbcbb0f9ec37767bf4d388489b；七文件原Blob逐一独立以完整UTF-8 Git blob复算并核实际Tree及mode；六业务/共同文件精确插入和授权验收行原两内容列后增补，受影响功能验收共1043行，32行定向增强，其余1011行保持。保原全部190功能、2733验收、121HTTP含7SSE、20组108方法、唯一DATABASE 77表及原69场景/52 NOTE、V/X、R01～R10、J00～J10、MIG-1～5、原REV-01/02、B/N/SEC、E05-N04、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED及全部技术待验。69项有限精确整数/分配/守恒/并集/前缀/严格前向区间参考检查，不重跑原实验或工程。候选Tree、实际差异、引用检查及实际同步以本次远端Git对象和完整回读证据为准；无工程执行，全部NOT_EXECUTED。保原账户/真实出口禁用门槛。自检PASS_WITH_NOTES的NOTE即上述PRE及有限证据、生产技术待验，无新A/B实质取舍。待Human认可后再授权独立增量只读复核，不自动启动后续。


<a id="p03-lab-inc-fix"></a>

### P03 实验增量独立复核及两文件最小收口

**实际基线与Human认可。** 六实验吸纳[固定提交45e20a7604eabd615156b23226f9ee77f5d2168f](https://github.com/ddqqbb/qsp/commit/45e20a7604eabd615156b23226f9ee77f5d2168f)（Tree 06b1fb996cae04b73238b78a5209b9528c383a78，唯一父2e389c07dae0ddfafd3932bba05aff7860abaa8f，七改+83/−36、0新增删除、202未改）已获Human认可，包括H-A、32条原验收增强、69项有限参考、联合静态PASS_WITH_NOTES、实际同步回读PASS及PRE-N01～04。2026-12-08 Codex《QSP V4 P03 验收前实验吸纳独立增量只读复核报告》对该固定目标结论 **REWORK_REQUIRED**：INC-01 P1/C必修，INC-N01 P2/C非阻断；LAB-03/04/05/06/07及H-A均PASS，LAB-10原锁、无覆盖、最终DB栅栏及排空保护通过，仅禁止头失败实际准入缺口待收口。报告称245不同tree/blob对象哈希复算、31组独立数学检查，未重跑实验或工程。ChatGPT实际回读同一远端HEAD、七文件差异、SECURITY必要原合同及五文件前后验收，确认两发现；未读取Codex本机附件或重跑其检查。Human已明确认可报告REWORK_REQUIRED、ChatGPT交叉核查、两发现及最小方案，按005/008授权仅本文件及[SECURITY](modules/account/SECURITY.md)完整定向修订、自检、实际正常快进回读。原历史REWORK_REQUIRED及原2e389基线双PASS均不改，不预先认定本次新目标通过。

| 发现 | 最小正式落实及原保护 |
| --- | --- |
| INC-01 P1/C | [AC-08存储栅栏](modules/account/SECURITY.md#secret-fence)唯一主定义：原权威准入头预置拒绝、基础无分配非阻塞实际原子失效先于精确DENY构造/发布及COMMIT；读侧在原互斥内最终原子读取同一已核当前头，明确准入与失效先后、在途与未准入，禁止旧OPEN对象/资格回装或刷新。准确范围优先，不能可靠缩小时预置拒绝作为临时文件准入退路，不改变无证相关K1持久资格；失败/未知不自动开放。最终STAGED还核当前拒绝状态及原持久栅栏，避免回滚旧DB代次绕过；受控恢复/删除只按独立合法用途，实际停用、封闭、排空、文件缺失、目录同步及回执分别核证。[AC-09](modules/account/SECURITY.md#credential-disable-delete)、[AC-13](modules/account/SECURITY.md#ac-13)、[AC-15](modules/account/SECURITY.md#ac-15)、[AC-16](modules/account/SECURITY.md#ac-16)定向接缝。仅增强AC-08-T30及AC-15-T10（精确构造/替换失败、原子读取先后、回滚旧代次及范围负控），不删原输入/预期、ID或V/X。基础能力未证不得启用，运行受损实际停止相关执行的能力、真实原子性/内存可见性及故障注入继续D类；不冒称已实测该失败支。不改变H-A、READ_HANDOFF、原终生锁/互斥/DB全序或原停用、删除及安全合同，不新增锁、接口、表/字段或平台。 |
| INC-N01 P2/C | 原吸纳自检的1043/1011为行首ID宽口径，混入17条交叉引用行。严格单ID+V/X首列：SECURITY219（13增补、206不变、11引用），RECONCILIATION198（2增补、196不变、6引用），CAPITAL85（2/83），ECONOMICS236（10/226），EXECUTION288（5/283），合计1026真实验收、32增强、994整行不变、17引用整行不变。1043=1026+17，1011=994+17；ChatGPT实读前后五文件复核一致，原验收无丢失。全V4仍190功能2733唯一验收（Codex独立机械核），原吸纳32增强保持；本次两条为其中已有ID再次增强，不增加功能/验收数或第33/34条。上节历史宽口径原文保留，本节澄清，不改写当时检查。 |

**实验室独立变化。** Codex审核起止之间qsp-lab/main独立从d65b6a69b8e17da9237e5288de2d79c27339fe8d前进至[d47b14fd380b6ecc6e93168480d56e70b7903445](https://github.com/ddqqbb/qsp-lab/commit/d47b14fd380b6ecc6e93168480d56e70b7903445)，仅RUNS.md +8/−8，实际Blob e6cb668182ab53a816cbaae8ef9913e905ae2d39；ChatGPT实际回读确认。登记六项已合入、待复核/验收，LAB-08/09留P04/P05；原固定报告、八实验分支均保持，原吸纳前RUNS固定链接仍为历史证据。本专项不写实验室、不重复吸纳或清理，后续登记须实验室另获授权。

**本次联合静态自检。** 完整两文件原UTF-8 Git Blob复算匹配实际父Tree；SECURITY原219条严格验收，217整行不变、仅上述2条保原内容增补，11交叉引用行整行不变；与原吸纳前2e389的SECURITY比较仍恰13个增强ID，其余206不变，故六实验原32个增强ID保持，不增新ID。84项有限纯内存准入合同参考断言（两范围、精确准备/发布/回滚/未知/成功、准入先后、最终登记、删除独立、旧错误组织负控及K1范围）通过；只证明声明的有限状态推导，不是JVM原子性/PG/实际文件I/O测试，不重跑LAB或Codex模型。候选Tree、实际白名单、引用及实际同步以本次远端完整Git对象与回读为准。原190功能、2733验收、121HTTP/SSE、20组108方法、唯一DATABASE77表及原69场景/52NOTE、V/X、R01～R10、J00～J10、MIG-1～5、REV-01/02、全部安全合同和既有NOTE保持。自检PASS_WITH_NOTES，原PRE-N01～04、LAB-10-N01～03、MIG-5-N01～03、B-01～05、N1/N2/N3、SEC、J06-5-N02、E05-N04、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED及全部原工程待验开放；本次未验证基础原子失效原语、真实内存可见性、完整生产路径和故障/灾后能力。没有新增A/B实质选择，全部工程NOT_EXECUTED。当前停止待Human认可及另行授权Codex仅就INC-01、INC-N01和必要回归定点只读复核；不标P03 HUMAN_PASS，不自动启动P04/P05/P06、实验或代码/真实账户。


<a id="p03-human-pass"></a>

### P03 正式设计验收（HUMAN_PASS）

**正式确认。** 2026-12-08 Human 明确认可Codex《QSP V4 P03 INC-01 / INC-N01 最终定点独立只读复核报告》PASS、实际报告及证据、ChatGPT实际定点交叉复核PASS，正式确认P03设计阶段 **HUMAN_PASS**。唯一固定设计验收基线 [1a2cf311451255a9389472aedd1f15f31aded33e](https://github.com/ddqqbb/qsp/commit/1a2cf311451255a9389472aedd1f15f31aded33e)，Tree d4932d06559f2e1ed9e100f855d9ab5600872ba5，唯一直接父45e20a7604eabd615156b23226f9ee77f5d2168f。覆盖该固定提交的P03 Account/Portfolio/Trading正式功能及详细数据、P02定向合入、六实验吸纳、H-A和全部审核问题收口；不追溯改写P01/P02原验收基线，不扩大到未编制P04/P05/P06及未执行工程。原各批题注、候选收口、审核/认可待办及历史NOTE按当时语境保留，不作为当前阶段状态。

| 实际固定设计基线 | 历史审核及实际收口 |
| --- | --- |
| [f30ae560f110653802ce7927cdc7620a78d69955](https://github.com/ddqqbb/qsp/commit/f30ae560f110653802ce7927cdc7620a78d69955) | 首次独立审核 REWORK_REQUIRED；REV-01 P1/C、REV-02 P2/C，原43文件审核、201块重放及证据保留，不改为PASS。 |
| [2e389c07dae0ddfafd3932bba05aff7860abaa8f](https://github.com/ddqqbb/qsp/commit/2e389c07dae0ddfafd3932bba05aff7860abaa8f) | REV-01/02六文件最小修订，原独立定点复核PASS、ChatGPT实际交叉复核PASS、Human认可；当时暂缓P03正式验收。 |
| [45e20a7604eabd615156b23226f9ee77f5d2168f](https://github.com/ddqqbb/qsp/commit/45e20a7604eabd615156b23226f9ee77f5d2168f) | 六实验定向吸纳及H-A获Human认可；Codex增量独立复核REWORK_REQUIRED，LAB-03/04/05/06/07及H-A PASS，LAB-10局部INC-01 P1/C待修、INC-N01 P2/C统计澄清；原结论保持。 |
| [1a2cf311451255a9389472aedd1f15f31aded33e](https://github.com/ddqqbb/qsp/commit/1a2cf311451255a9389472aedd1f15f31aded33e) | INC-01/INC-N01两文件最小修订、84项有限参考断言、自检PASS_WITH_NOTES、正常快进/回读PASS获Human认可；Codex最终独立定点复核PASS，两发现完整解决、必要回归无新增阻断或实质NOTE；ChatGPT实际交叉复核PASS；Human正式验收HUMAN_PASS。 |

**最终复核证据与边界。** Codex报告针对45e20a7→1a2cf311实际两文件差异+33/−9，核原209文件、V4共41文件、207未改对象、219条SECURITY实际验收（2条增强、217整行不变）及11条交叉引用；原吸纳累计1026条真实验收、32增强、994整行不变、另17引用行保持，保原1043/1011宽口径历史记录。独立有限模型1140个有效顺序及必要负控、实际Git/结构/引用检查通过（非原ChatGPT84项复跑，非实际JVM/PG/文件I/O测试）。ChatGPT实读固定远端HEAD、父提交、Tree、两文件前后4个Blob标识、完整验收前后集合、准入失败闭环及DATABASE已有执行/封闭字段、全部正式及实验分支状态，与报告一致，定点交叉复核PASS；未读取Codex本机临时目录附件或重跑其模型。证据来源为Human交付的实际报告及明确会话认可；不虚构仓库内报告、附件或工程测试，不重做其余五实验/H-A或P03全量审核。

**实际设计范围及待验。** P03 109功能2194验收84HTTP/SSE（含5SSE）、12组71公开Java方法（含S附属10）、65详细表1118字段；保P02原81功能539验收37HTTP/SSE（含2SSE）、8组37方法、12表及P01原共同合同。累计190功能2733验收121HTTP/SSE（含7SSE）、20组108方法、唯一DATABASE 77详细表、69详细场景及52NOTE。原R01～R10 HUMAN_CONFIRMED / PARTIALLY_INTEGRATED、J00～J10、MIG-1～5、REV-01/02、六实验原成果、J04 A-01方案B、H-A、所有原业务正文、规则、决议、V/X及原安全合同保持。PRE-N01～04、MIG-5-N01～03、LAB-10-N01～03等历史及待验记录完整保留；MIG-5-N03/PRE-N04的设计审核及正式验收前置已完成，不据此关闭任何技术待验。B-01～05、N1/N2/N3、SEC、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、J06-5-N02、E05-N04及全部真实条件接受/时钟、真实传输、来源/收费、账户/秘密、实际PG事务、原子失效/JVM可见性、平台/密码学/设备、故障恢复/灾后及资源待验继续开放。**全部工程NOT_EXECUTED；设计验收不授工程启用或真实操作资格。**

**状态登记授权与停点。** Human认可验收状态同步前定点核查PASS_WITH_NOTES及36现有文件白名单：7共同文档（00-README至06-WORKFLOW），20份A/P/T正式模块（account README/SOURCE/SECURITY/RECONCILIATION；portfolio README/CAPITAL/POSITION/RISK/ECONOMICS/DECISION-INPUT/LIFECYCLE/QUERY；trading README/FACTS/EXECUTION/SIMULATION/LIFECYCLE/LEGACY/ACCOUNT-BINDING/QUERY），9份P02专项（market PRICE；strategy README/APPLICATION/BUY/CONTROL/EVALUATION/HISTORY/STOP-LOSS/TAKE-PROFIT）。仅当前状态段及现行迁移题注、此唯一正式验收记录；所有业务正文、2733验收行、数据/接口/事务、决议、技术待验及历史审核保持，不扩大P02历史维护。模块其余字节、DATABASE页首之外字节须保持；本轮候选联合静态自检：36份原正文完整UTF-8 Git Blob复算与固定验收Tree一致；29份模块各仅替换第3行现行题注，其余完整字节保持；共同文档仅定向状态行及本记录，SYSTEM/DATABASE页首之外完整字节保持。实际机械清点190功能2733验收（P03 109/2194、P02 81/539），全部原验收行保持；完整候选Tree共209文件、V4共41文件，36修改、0新增删除、173其余原文件Blob/mode保持。完整实际差异、正常快进、全文件回读以实际Git对象为准，不预写新提交SHA。此状态登记不移动原正式设计验收基线。本轮起点实验室main d47b14fd380b6ecc6e93168480d56e70b7903445；正常快进前的实际分支保护检查发现其独立前进至[2ed05f4e1f364589b59b3da04a1f9d3291679bbf](https://github.com/ddqqbb/qsp-lab/commit/2ed05f4e1f364589b59b3da04a1f9d3291679bbf)，唯一直接父为该起点，仅修改docs/EXPERIMENTS.md及docs/ROADMAP.md（各+9/−9、+9/−3），实际为实验轻量实现原则及选题规则调整，不改变正式设计目标或固定实验报告、RUNS、八条实验分支；非本轮操作，不回退，保护其实际最新状态。LAB-08/09留P04/P05；不修改实验室RUNS、不清理分支，不改根README/AGENTS及其他分支。V4尚未整体验收；P04/P05/P06、Codex、代码、DDL、真实账户操作均未授权。完成本次正常快进及实际远端回读后停止，等待Human认可同步成果及下一明确授权。

### 正式成果入口

| 模块 | 实际成果 |
| --- | --- |
| [Market](modules/market/README.md) | 5份正式文件，22功能/9HTTP含SSE/14Java方法/103验收/27原场景 |
| [Strategy](modules/strategy/README.md) | 9份正式文件，59功能/28HTTP含SSE/23Java方法/436验收/42原场景 |
| 原临时稿完整基线 | [迁移父提交](https://github.com/ddqqbb/qsp/commit/efa250a330d133ae5da6be3c63409bbbfaf3a831)，不再保留重复有效正文。 |
| [Account](modules/account/README.md) | 4份正式文件，21功能/14HTTP含1SSE/4组26方法/559验收 |
| [Portfolio](modules/portfolio/README.md) | 8份正式文件，51功能/27HTTP含2SSE/6组28方法/770验收 |
| [Trading](modules/trading/README.md) | 8份正式文件，37功能/43HTTP含2SSE/1组7方法/865验收；另S附属1组10方法计P03 |
| 原P03临时稿完整基线 | [迁移父提交](https://github.com/ddqqbb/qsp/commit/55a53827a6fac77d4669298df36f5e7a16420a54)，原P02历史父基线见上一行。 |
CHART 原选定样版仍可从 Git Blob `62043d9f068d944b26f604fbff046625dae271e3`（原 SHA-256 `deec1268dfa32247752a5ccf13bc2cf1f16f4bec2a7954b754f09928c42041eb`）追溯；M04 已获授权定向调整其接口、链接及状态说明，不改变选定组织方式。四份功能稿的103项原用例行逐字保留，全部 NOT_EXECUTED。原 RW01 Market 验收实际详细表27行（输入7、来源7、存储3、价格6、图表4；标题原21项及后加夹具），见 [联合映射](modules/market/README.md#verification)。旧正式素材链接保持可追溯，临时稿间改用实际相对链接。

### 模块收口与唯一导航

Market [README](modules/market/README.md#verification) 已收口22功能/9HTTP含SSE/14公开Java方法/103项验收及27原场景；Strategy [README](modules/strategy/README.md#closure) 已收口59功能/28HTTP含SSE/23公开Java方法/436项验收及42原场景。各批正文、实际决议、验收、注意事项及原待验按README导航回读；原详细批次回顾由Git保留（[S08-OPT前完整停点](https://github.com/ddqqbb/qsp/blob/83a78c060b22e82126d99c046d42e655b677bed3/docs/V4.0/06-WORKFLOW.md)），不再重复作为第二业务正文。S09不改八份正文及Market，原有效合同保持。

### 已确认：指标与买入信号命名（S01 编制前补充）

HUMAN_CONFIRMED / 原S01编制前待正式落实（历史）；已按下文实际主定义完成正式承接。指标及信号命名均已确认，作为 R04 的组件标识及展示命名细化记录，不新增 R11，不改变现有指标/信号数学条件、参数、状态、精度、三态、依赖、合法输入、机会组合或交易保护。原文档和固定 V3 的旧标识保持可追溯。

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
| 浮动 H 及经济、订单责任 | J04 A-01方案B已确认并定向合入[ST-41](modules/strategy/TAKE-PROFIT.md#st-41)，原[专项](#j04-tracking)为历史记录；买入依据条件字段、五类经济根、原事务及安全留存见[唯一DATABASE](03-DATABASE.md#p03-common-data)，完整P/T/S/H、费用、N1/N2/N3、来源及遗留工程待验不关闭。 |
| Backtest/Shadow | 固定配置、可信恢复、共同模拟及留存由P04正式承接；[P04-A01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p04-a01)整体历史删除方案A已确认并落实至[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)，实际工程待验。 |
| Market D 类 | R06 全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、B-03 P0 CONTRACT_OPEN；真实端点能力/单位/精度/分页/覆盖、最近性/同时间证明；独立真实盘口时效及连续性政策未证，不套成交3秒，不用K线替代。源控制、限额、回执/保护发布并发、未知提交/崩溃恢复、连接封闭、固定引用寿命、全程序资源与性能、备份均待实际工程证据。保留原全部 B/N、V/X、NOTE、B-05 等责任。 |
| 验收 | 原当批仅内容与结构自检，未执行Java、PostgreSQL、真实Binance能力、Mermaid渲染或故障测试；当时未独立审核、未Human验收；后续正式验收见[唯一正式记录](#p06-v4-human-pass)，全部工程仍NOT_EXECUTED。 |

### S02/S03 已确认补充（原完整规则保留）

**A-01（S02，非 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实正式功能正文。** 作为 R08 应用效果补充，不新增 R11，正式落点已统一，保原已批准P01范围。[唯一应用效果判定](modules/strategy/APPLICATION.md#application-effect) 及 [A-01 已确认规则](modules/strategy/APPLICATION.md#a01-application-effect)：同一源策略身份、完整业务配置、配置格式及算法版本均相同，即使名称、说明或未实际应用的中间编辑导致源revision变化，再次明确应用仍复用现行快照。无实际改绑则NO_CHANGE，仅保存必要原回执，不推进应用/绑定/执行代次或重建指标/H/止损；明确合格旧份额实际改绑为APPLIED、复用现行。原快照的snapshotId、sourceName/sourceRevision、实际应用时间/操作/依据、固定配置及快照计数保持历史事实。不同源ID同参数、实际配置/格式/版本变化以及真实X→Y→X仍产生新快照；普通源保存不生成快照。比较只用准确现行同scope实际完整配置及版本对，不扫描旧快照去重、不仅凭名称/hash/所谓数学等价。SOURCE 即使预计复用也须锁核当前实际源身份、存在性、expectedSourceRevision/完整内容和全部实际影响；预览后源变化仍重预览或准确拒绝。target.fixed保拟实际使用的历史固定依据，另保本次selectedSourceRevision及实际选源名称/确认依据；页面区分当前源和原快照名称/修订，不改写历史。CURRENT 仅现行快照，无源依赖；可靠同键重送优先返回原结果。选中任一不合格仍整体拒，未选及原订单/追踪/止损/其他独立保护保持。已补齐 ST-12-T04、ST-13-T02，原其余28项用例逐字不变。废弃候选不再维护，由Git历史追溯。

**A-01（S03，非 S02 A-01 或 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实正式功能正文。** [正式评估计划](modules/strategy/CONTROL.md#a01-evaluation-interval)：REAL 各准确运行在初始化前配置正式评估间隔，默认15s，原初始化可靠成功时固定；待启动、运行、暂停、切版、重启及普通配置重载均不改，需改变须依原生命周期建立新周期。首次 START 独立确认，不凭初始化自动评估；实际合法锚点及原计划调度见[EVALUATION](modules/strategy/EVALUATION.md#schedule-contract)。Shadow 原初始化固定计划（anchor/interval），Backtest 原任务确认固定公共实际计划，均不改变原条件，P04 负责。每运行实际计划独立，归运行头/原固定条件，不混入 StrategyConfig、快照、算法版本或普通展示。新初始化默认15s，缺失旧计划不填默认。统一正式轮保持买入、FIXED、TRAILING/H、止损；15m/5s展示/1s模拟观察/行情通知各自独立，原事实与安全保护及时处理。无动态自适应、行情驱动额外轮、独立高频止盈/止损线程或新修改API。复用 schedule_anchor/interval/revision、原稳定 roundKey、真实控制/执行代次；REAL/Shadow 不重叠、不补漏轮、候选不延长原下一计划点，BT 完整历史钟。统一轻量调度/初始合法错峰为 C 类技术方向，不为错峰修改固定计划或增加每币种线程池，不声称性能已测。此项为既有 R03/R07/R10 计划边界补充，不新增 R11；正式迁移落实 Strategy 控制/评估、SYSTEM/DATABASE/DEVELOPMENT、P03/P04 原 owner，PENDING 本批不改。废弃候选不继续维护。

### 当前有效开放责任与迁移注意事项

- 原各批自检PASS_WITH_NOTES不是工程证据，所有验收NOT_EXECUTED。原R01～R10、52 NOTE、69详细场景、V-01～20/X-01～31、B-01～05/N1/N2/N3及全部原技术待验、S03-A01-NOTE-01～03、S04～S08已接受编制注意事项、R07/R08/R09 NOTE-01～04、F02-N01～05、F05-N04/N07/N08、全部40专项及P02-PRE-N01～06保持，见 [DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md)、[Market](modules/market/README.md#verification) 与 [Strategy](modules/strategy/README.md#closure) 和各功能实际验收。真实Unicode/SQL、精度、来源、独立盘口时效、真实账户、PG原子性/锁序/未知/旧执行者封闭、原事实与经济待交、原接纳/发送/撤核、时钟/调度/共享资源、分页/SSE/打印、备份及灾后均待工程证据。
- P03保真实经济/费用、原根与修订、买入快照/原请求条件可空、公共及运行资本锁序、遗留/清理/原责任、完整P/T/S/H、H阶段轻量化专项（J04 A-01方案B已确认及正式定向合入，已纳入后续正式设计审核及Human验收，实际工程验证仍待）；P04保固定配置/数据集/历史槽/检查点/Shadow栅栏、模拟执行/恢复及[P04-A01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p04-a01)已正式落实的整体历史删除（[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)），全部实际工程待验。不提前关闭。真实持久Fill→Portfolio→Strategy→Trading纵向验证，不用手拼DTO。
- 最新120条完整PrintBlock（不是120行），后台及浏览器FIFO，资源不足可少于120，原8MiB全进程关键临时事件及单连接128条且256KiB待验；BT零打印。OPT-01/02优先于旧分页/通知描述。本次正式迁移统一SYSTEM/DATABASE/DEVELOPMENT/PENDING及模块正文中的旧接口、旧编号、A-01、120条、OPT规则，保原V3和已验收记录，不提前清PENDING。
- S09-N01～03保接口/唯一主定义、原决议与验收迁移、跨owner工程接缝；[S09整体自检](modules/strategy/README.md#closure)。完整原批次内容可按上方固定Git历史追溯；不关闭任何未落实决议或待验。

<a id="s08-opt"></a>

### S08-OPT 最新有效优化确认及定向落实

Human正式认可联合收口PASS_WITH_NOTES。OPT-01～05、07～08 HUMAN_CONFIRMED；OPT-06不合并，原五组公开Java合同23方法保持（Config 4、Application 5、Control 6、Evaluation 6、StateQuery 2）；OPT-09原P02只确认P03专项讨论（历史确认）；现J04 A-01方案B已Human确认，准确变更见[专项](#j04-tracking)，P02历史确认及未被改变保护保持。OPT编号仅本轮定位，不新增R11或决议文件。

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
| OPT-09 | 原P02仅留P03专项讨论；现J04 A-01方案B HUMAN_CONFIRMED：取消历史H转换，真实实变/可靠更正确证影响且原责任核清才新阶段，日常激活/冻结/恢复/缺证限制保持。 | [J04正式合同](modules/strategy/TAKE-PROFIT.md#st-41)，原历史见[#j04-tracking](#j04-tracking)，后续正式设计审核及Human验收已完成，实际工程验证待执行；原历史验收保持。 |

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
| MIG-N03 | 迁移前后实际比较69项详细场景、539项验收、52项NOTE及所有原技术待验，不仅比较数量 | 正式迁移539项验收行保护、69原场景64逐行一致/5项获准定向修订；52 NOTE、V20/X31/B5逐行一致。Codex报告实际逐项审核验收语义、原场景承接、原NOTE及技术责任；[DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r10-verification)及各模块责任保持。全部工程验收NOT_EXECUTED。 |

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
| SEAM-07 | P02历史注意事项：P03结合真实经济讨论H简化；现J04 A-01方案B已确认并临时编制，见[专项](#j04-tracking)。原激活/冻结/恢复/缺证保护及全部技术待验保持。 |

P03先联合核真实事实、完整经济、资金与执行接缝，不分别封闭三owner后拼接；实际未决事项按A/B/C/D及另行授权处理。P04原固定数据集、模拟、检查点、Shadow栅栏及整体历史删除专项保持。R01～R10仍PARTIALLY_INTEGRATED，P01及P02已验收适用正文为主，后续owner和全部技术待验不关闭。全部539验收NOT_EXECUTED；不以设计验收推定真实账户资格或工程正确性。

<a id="new-chat"></a>

## 7. 新会话启动词

> 继续 QSP V4，请先读取 ddqqbb/qsp 仓库 docs/replan 分支下的 docs/V4.0/06-WORKFLOW.md，按照其中最新协作规则、工作进度及授权范围衔接当前任务。

新会话先读实际远端 HEAD 和本文件，核清当前已完成稿、未决项及下一步，遵守 Human 最新明确指令。不需要重复上传交接包，不重复已确认事项，不回退到旧组织方式。不因读到本文件而自动启动下一批、修改正式设计、启动 Codex 或代码开发。

[返回协作入口](#start) · [当前停点](#checkpoint)
