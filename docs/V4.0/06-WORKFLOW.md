# QSP V4｜协作规则与工作衔接

> 长期协作入口（非产品技术设计正文）。本文件由 Human 与 ChatGPT 共同维护，用于跨会话持续编制、重要事项确认、成果同步及后续 Codex 审核。只保留最新有效约定和工作停点，不积累聊天记录、废弃方案或逐次提交日志。任何执行授权以 Human 最新明确指令为准。

<a id="start"></a>

## 1. 新会话先读这里

- 仓库：`ddqqbb/qsp`；正式设计主线：`docs/replan`。
- [当前工作停点](#checkpoint) 是本轮衔接入口；[协作规则](#collaboration)、[编制标准](#writing-standard)、[编制路线](#plan)、[同步规则](#sync) 必须继承。
- 新会话先只读取得 `docs/replan` **实际远端 HEAD**，按该提交读取本文件、实际已完成临时成果及相关正式设计，不以旧聊天摘要或文件名推断状态。比对停点、实际目录、授权和依赖是否一致；变化先核清，不覆盖别人的修改。
- 正式资料：[00-README](00-README.md)、[01-INDEX](01-INDEX.md)、[SYSTEM](02-SYSTEM.md)、[DATABASE](03-DATABASE.md)、[DEVELOPMENT](04-DEVELOPMENT.md)、[PENDING](05-PENDING.md)。先读当前任务相关内容，不要求每轮机械通读整个仓库。
- 当前处于 P02 接口驱动式重编期；`_draft/` 是获准同步的临时编制区，不是已验收设计。不要把草稿当作正式技术合同、已实现接口、真实验证证据或新的执行授权。
- 若旧 README/DEVELOPMENT 仍描述 RW01 或十二份文档结构，按本文件记录的最新 Human 确认执行重编组织与协作；原正式实质业务、安全及经济合同继续有效。最终迁移时统一消除组织冲突，当前不得顺手改旧正式正文。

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

唯一参考：[已选定精简优化版 CHART.md](_draft/market/CHART.md)。采用 API First + Feature First，不采用旧试编稿、界面驱动版或单模块超长正文组织方式。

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
| 参考 | [CHART.md](_draft/market/CHART.md) | MK-01 图表查询；02 历史准备/重试；03 准备进度；04 取消本次获取；05 释放需求；06 SSE。 |
| M01 | [INPUT.md](_draft/market/INPUT.md) | MK-13 行情归一/校验；14 去重/1s 聚合；15 15m 完成根持久化/缓存；16 固定正式输入；17 Backtest 独立数据集获取。 |
| M02 | [SOURCE.md](_draft/market/SOURCE.md) | MK-07 行情状态；08 来源暂停/恢复；09 原来源操作结果；10 按需订阅/释放；11 有限历史获取；12 限流、重连与恢复。 |
| M03 | [PRICE.md](_draft/market/PRICE.md) | MK-18 当前真实成交价；19 执行买卖报价；20 公共 BNB 当前估值及预计费；21 BNB 历史费及适用外部流；22 价格失效/可靠更正。 |
| M04 | [Market README](_draft/market/README.md) 及整体收口 | 已完成临时收口、自检；22功能、9个HTTP/SSE、103项原用例；三公开Java接口统一，正式迁移/独立审核/Human 验收尚未启动。 |

INPUT 先于 SOURCE：行情身份、质量、存储是来源处理及价格证据的基础。

### Strategy（Market 收口后逐批）

| 批次 | 文件 | 功能范围 |
| --- | --- | --- |
| S01 | [CONFIG.md](_draft/strategy/CONFIG.md) | ST-01～10 已完成临时编制、自检；8个HTTP入口、35项验收用例、统一配置及 IND/SIG 注册描述。 |
| S02 | [APPLICATION.md](_draft/strategy/APPLICATION.md) | ST-11～17 完成编制及自检；A-01 方案 A 已确认并落实；5个HTTP、30项用例。 |
| S03 | [CONTROL.md](_draft/strategy/CONTROL.md) | ST-18～24 已完成临时编制、自检；7个HTTP、43项用例；A-01 固定运行评估间隔已确认并落实。 |
| S04-1 | [BUY.md](_draft/strategy/BUY.md) | ST-25～29 完成临时编制及自检：IND-01 EMA、IND-02 SMA、SIG-01 双均线多头、SIG-02 前收盘价比较、SIG-03 主动买入成交额占比；27项原用例保留。 |
| S04-2 | 同一 [BUY.md](_draft/strategy/BUY.md#st-30) | ST-30～34 完成临时编制及自检：两层组合、统一OpportunityFacts、冷却/K线间隔/当前桶次数/滚动次数；26项原用例保留。 |
| S04-3 | 同一 [BUY.md](_draft/strategy/BUY.md#st-35) | ST-35～37 完成临时编制及S04整体收口：最小价格间隔、附近数量、完整买入判断；新增25项用例，累计13功能/78用例，0个新增HTTP。 |
| S05-1 | [TAKE-PROFIT.md](_draft/strategy/TAKE-PROFIT.md) | ST-38～39 完成临时编制、自检：统一完整经济输入/有效阈值/原保护价合同、FIXED及TRAILING；22项原验收保留。 |
| S05-2 | 同一 [TAKE-PROFIT.md](_draft/strategy/TAKE-PROFIT.md#st-40) | ST-40～41 完成临时编制、自检及S05整体收口：H推进/冻结、兼容转换；新增23项、累计4功能/45项验收，0个新增HTTP。 |
| S06-1 | [STOP-LOSS.md](_draft/strategy/STOP-LOSS.md) | ST-42～44 完成临时编制、自检：固定止损计划、正式触发及H01/H02有效触发状态；29项原验收保留。 |
| S06-2 | 同一 [STOP-LOSS.md](_draft/strategy/STOP-LOSS.md#st-45) | ST-45 原止盈责任接管及S06整体收口完成；新增17项、累计4功能/46项验收，0个新增HTTP。 |
| S07-1 | [EVALUATION.md](_draft/strategy/EVALUATION.md) | ST-46～47完成临时编制及自检：固定调度、行情/经济事实及完整对象；28项原验收保留。 |
| S07-2 | 同一 [EVALUATION.md](_draft/strategy/EVALUATION.md#st-48) | ST-48～49完成临时编制及自检：完整正式轮、统一编排、原子提交；31项原验收保留。 |
| S07-3 | 同一 [EVALUATION.md](_draft/strategy/EVALUATION.md#st-50) | ST-50～51完成Candidate查询/复核、原轮未知恢复及S07整体收口；新增33项，累计6功能/92项验收，0新增HTTP。 |
| S08-1 | [HISTORY.md](_draft/strategy/HISTORY.md)（部分） | ST-52～55完成临时编制及自检：关键历史列表、正式轮/事件/候选详情，统一留存及只读；4个HTTP、32项验收。 |
| S08-2 | 同一 [HISTORY.md](_draft/strategy/HISTORY.md#st-56) | ST-56～59及S08整体编制收口，自检PASS_WITH_NOTES；新增35项，累计8功能/8HTTP含SSE/67项验收。 |
| S08-OPT | [HISTORY.md](_draft/strategy/HISTORY.md#st-52)及本文件 | OPT-01/02定向落实、全部优化确认，67项验收责任保持；静态自检PASS_WITH_NOTES。 |
| S09 | [Strategy README](_draft/strategy/README.md)及整体收口 | 已完成59功能/28HTTP含SSE/5组Java23方法/436项验收及42原场景映射；OPT-08精简、自检PASS_WITH_NOTES。 |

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

- 既有正式设计主线是 `docs/replan`，临时稿与正式正文明确隔离。当前阶段普通获准编制成果放入 `_draft/`；正式 INDEX 不将草稿列为有效技术设计，不改原模块正文或已验收合同。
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
| 正式设计素材基线 | P02-RW01 `201a8e8773e10e83506f9b994025412e6e71b888`；S09父基线（S08-OPT） `83a78c060b22e82126d99c046d42e655b677bed3`；M04及各批历史可由Git追溯，不累计逐次SHA。 |
| 已验收基线 | P01 原共同基础及 R01～R10 定向更新 HUMAN_PASS 均保留；V3 固定批准继承 SHA `d6932fe28e0678db858b5ad14aea20b545ca5d7e`，不拿其他 V3 提交替代。 |
| 决议状态 | R01～R10 HUMAN_CONFIRMED / PARTIALLY_INTEGRATED；保留 [PENDING](05-PENDING.md#p01-integration) 及 [P02 位置](05-PENDING.md#p02-integration) 原权威和技术待验，不新增 R11。 |
| P02-RW01 | 原正式稿已提交、尚未独立审核/Human 验收；按接口驱动重编，仅作迁移素材，实质保护不废弃，不启动 RW01 独立审核。 |
| 最新 Human 确认 | 选定精简CHART/API First + Feature First、A/B/C/D及双线隔离；IND/SIG命名、S02/S03 A-01、120条完整日志及OPT-01～09见本节有效确认；Human已认可S08-OPT同步、自检PASS_WITH_NOTES及远端回读，授权S09。原各批认可与非阻断注意事项见实际功能正文及原停点Git历史。 |
| 本次授权及完成范围 | S09：仅DOCS_ONLY新增Strategy README并精简本文件，59功能/28HTTP含SSE/5组Java23方法/42原场景/436项验收及跨合同核查；继承全部有效确认和待验。不修改其他文件/分支，不自动启动正式迁移、Codex、P03/P04、代码或真实账户执行。 |
| 当前停点 | **Market M04、Strategy S01～S09临时编制整体收口、自检PASS_WITH_NOTES；P02临时编制完成。81功能/37HTTP含SSE/539项验收，全部NOT_EXECUTED。未正式迁移、独立审核或Human整体设计验收。** |
| 下一步 | **等待Human认可S09及明确授权P02正式迁移前核查/迁移；不自动迁移或启动Codex/P03。** |

### 已有临时成果（Market M04、Strategy S01～S09）

| 文件 | 功能 / 用例 | Git Blob（本次稿） |
| --- | --- | --- |
| [README.md](_draft/market/README.md) | 模块目录、唯一合同入口、数据关系及联合核查 | `772d831189ded2a2c764b40cf86327c9a86cb3c4` |
| [CHART.md](_draft/market/CHART.md) | MK-01～06 / 24 | `0b18d59e8ddb7484f877c238ed34c06a79bb0bad` |
| [SOURCE.md](_draft/market/SOURCE.md) | MK-07～12 / 27 | `04016fbbfd1cf1a5eb6c0d08d34229e00b5c7a73` |
| [INPUT.md](_draft/market/INPUT.md) | MK-13～17 / 25 | `bfadd7210e0c995eccecb37055578109f5b5074c` |
| [PRICE.md](_draft/market/PRICE.md) | MK-18～22 / 27 | `ce0f1c85d615dc2e11a4bfda2a5fb566a43b5536` |
| [CONFIG.md](_draft/strategy/CONFIG.md) | ST-01～10 / 35（569行、64,011字节，S01自检完成） | `6aecbbca2507763448337dbb68ed565a673495c1` |
| [APPLICATION.md](_draft/strategy/APPLICATION.md) | ST-11～17 / 30（489行、62,490字节；A-01 已确认并落实，S02编制收口） | `670edbd2848fb1cd5a091f5e10195ccd113b4858` |
| [CONTROL.md](_draft/strategy/CONTROL.md) | ST-18～24 / 43（526行、58,762字节；A-01 已确认并落实，S03 编制收口） | `5c9e5c8a65b2d1686f6a22c228f77a700f7b41f0` |
| [BUY.md](_draft/strategy/BUY.md) | ST-25～37 / 78（910行、111,014字节；S04-1/2/3 全部完成，S04整体收口） | `80864eaa6745f4224ca5b26fd763d1825dc1c9ca` |
| [TAKE-PROFIT.md](_draft/strategy/TAKE-PROFIT.md) | ST-38～41 / 45（523行、75,782字节；S05-1/2全部完成、S05整体收口） | `19701d8519c14df3e5272713758e877e9e4413ed` |
| [STOP-LOSS.md](_draft/strategy/STOP-LOSS.md) | ST-42～45 / 46（468行、72,634字节；S06-1/2全部完成，S06整体收口） | `8895f17c29553aa819e30e68b0f134eb7c1d7678` |
| [EVALUATION.md](_draft/strategy/EVALUATION.md) | ST-46～51 / 92（757行、119,775字节；S07-1/2/3全部完成，S07整体收口） | `ca8d3a8e83c90d2381d3bb5d22160a5d4dff9ce0` |
| [HISTORY.md](_draft/strategy/HISTORY.md) | ST-52～59 / 67（S08整体编制收口） | `0163baa88f9506540fbb2bf682efc656f34f92bc` |
| [Strategy README](_draft/strategy/README.md) | S09模块入口/59功能/28HTTP/5组Java23方法/42场景/436验收 | `4eda970117858b316eab97236ba29e64244f54ea` |

CHART 原选定样版仍可从 Git Blob `62043d9f068d944b26f604fbff046625dae271e3`（原 SHA-256 `deec1268dfa32247752a5ccf13bc2cf1f16f4bec2a7954b754f09928c42041eb`）追溯；M04 已获授权定向调整其接口、链接及状态说明，不改变选定组织方式。四份功能稿的103项原用例行逐字保留，全部 NOT_EXECUTED。原 RW01 Market 验收实际详细表27行（输入7、来源7、存储3、价格6、图表4；标题原21项及后加夹具），见 [联合映射](_draft/market/README.md#verification)。旧正式素材链接保持可追溯，临时稿间改用实际相对链接。

### 模块收口与唯一导航

Market [README](_draft/market/README.md#verification) 已收口22功能/9HTTP含SSE/14公开Java方法/103项验收及27原场景；Strategy [README](_draft/strategy/README.md#closure) 已收口59功能/28HTTP含SSE/23公开Java方法/436项验收及42原场景。各批正文、实际决议、验收、注意事项及原待验按README导航回读；原详细批次回顾由Git保留（[S08-OPT前完整停点](https://github.com/ddqqbb/qsp/blob/83a78c060b22e82126d99c046d42e655b677bed3/docs/V4.0/06-WORKFLOW.md)），不再重复作为第二业务正文。S09不改八份正文及Market，原有效合同保持。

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
- [S01 CONFIG](_draft/strategy/CONFIG.md#component-registry) 已落实 IND/SIG 注册与描述、信号新 componentId/algorithmVersion、原 EMA/SMA 技术标识/版本及配置校验（保 MAConfig.kind=EMA/SMA）；S04 BUY 已落实 IND-01/02、SIG-01～03 原公式、参数、输入/输出、状态、精度、版本及验收映射。后续各功能及验收一致使用已确认标识，编号和描述不作为重复业务主键。原 MARKET/STRATEGY、PENDING、SYSTEM/DATABASE/DEVELOPMENT 和 Market 收口稿中的旧编号在获准 P02 正式迁移时按准确映射统一；严禁按数字相同直接替换（旧 S03 对应 SIG-02，而非 SIG-03）。旧编号只用于追溯原材料，原 V3 和历史批准记录不重写。现阶段不新增 RSI/MACD 或其他组件。
- 验收须覆盖 IND/SIG 各自编号顺延、完整 code 与 kind/componentId 映射唯一、同组件多版本共享编号、重复注册拒绝、同版本快照完整、展示编号/名称不影响算法、EMA/SMA 原精确值/种子/形成及完成态、缺数保护、旧版不兼容明确提示、后续新组件不改既有算法及原真实执行合同。全部实际技术待验保留，未执行工程测试。

### 当前待确定事项与保留责任

| 事项 | 当前处理 |
| --- | --- |
| 正式评估间隔默认 15s 可配置 | [S03 A-01 已确认](_draft/strategy/CONTROL.md#a01-evaluation-interval)，无待定产品选择；各运行固定，REAL 初始化、Shadow 初始化、BT任务确认。S07 展开正式计划/实际锚点及轮，P03/P04 落实初始化/任务 owner；三项 NOTE 继续 D 类待验。 |
| 浮动 H 兼容转换、经济及订单责任 | 进一步轻量化讨论、买入快照/原请求条件必填或可空、经济原根业务键与修订分离、完整 P/T/S/H、费用、N1/N2/N3、来源及遗留责任由 P03 承接，不提前关闭。 |
| Backtest/Shadow | 整体历史删除单独讨论、固定配置、可信恢复、共同模拟及留存由 P04 承接。 |
| Market D 类 | R06 全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、B-03 P0 CONTRACT_OPEN；真实端点能力/单位/精度/分页/覆盖、最近性/同时间证明；独立真实盘口时效及连续性政策未证，不套成交3秒，不用K线替代。源控制、限额、回执/保护发布并发、未知提交/崩溃恢复、连接封闭、固定引用寿命、全程序资源与性能、备份均待实际工程证据。保留原全部 B/N、V/X、NOTE、B-05 等责任。 |
| 验收 | 本批仅内容与结构自检，未执行Java、PostgreSQL、真实Binance能力、Mermaid渲染或故障测试；未独立审核、未Human验收。 |

### S02/S03 已确认补充（原完整规则保留）

**A-01（S02，非 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实临时稿。** 作为 R08 应用效果补充，不新增 R11，正式迁移时统一正式落点；原已批准 PENDING 及 CONFIG 本批不改。[唯一应用效果判定](_draft/strategy/APPLICATION.md#application-effect) 及 [A-01 已确认规则](_draft/strategy/APPLICATION.md#a01-application-effect)：同一源策略身份、完整业务配置、配置格式及算法版本均相同，即使名称、说明或未实际应用的中间编辑导致源revision变化，再次明确应用仍复用现行快照。无实际改绑则NO_CHANGE，仅保存必要原回执，不推进应用/绑定/执行代次或重建指标/H/止损；明确合格旧份额实际改绑为APPLIED、复用现行。原快照的snapshotId、sourceName/sourceRevision、实际应用时间/操作/依据、固定配置及快照计数保持历史事实。不同源ID同参数、实际配置/格式/版本变化以及真实X→Y→X仍产生新快照；普通源保存不生成快照。比较只用准确现行同scope实际完整配置及版本对，不扫描旧快照去重、不仅凭名称/hash/所谓数学等价。SOURCE 即使预计复用也须锁核当前实际源身份、存在性、expectedSourceRevision/完整内容和全部实际影响；预览后源变化仍重预览或准确拒绝。target.fixed保拟实际使用的历史固定依据，另保本次selectedSourceRevision及实际选源名称/确认依据；页面区分当前源和原快照名称/修订，不改写历史。CURRENT 仅现行快照，无源依赖；可靠同键重送优先返回原结果。选中任一不合格仍整体拒，未选及原订单/追踪/止损/其他独立保护保持。已补齐 ST-12-T04、ST-13-T02，原其余28项用例逐字不变。废弃候选不再维护，由Git历史追溯。

**A-01（S03，非 S02 A-01 或 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实临时稿。** [正式评估计划](_draft/strategy/CONTROL.md#a01-evaluation-interval)：REAL 各准确运行在初始化前配置正式评估间隔，默认15s，原初始化可靠成功时固定；待启动、运行、暂停、切版、重启及普通配置重载均不改，需改变须依原生命周期建立新周期。首次 START 独立确认，不凭初始化自动评估；实际合法锚点及原计划调度由 S07 展开。Shadow 原初始化固定计划（anchor/interval），Backtest 原任务确认固定公共实际计划，均不改变原条件，P04 负责。每运行实际计划独立，归运行头/原固定条件，不混入 StrategyConfig、快照、算法版本或普通展示。新初始化默认15s，缺失旧计划不填默认。统一正式轮保持买入、FIXED、TRAILING/H、止损；15m/5s展示/1s模拟观察/行情通知各自独立，原事实与安全保护及时处理。无动态自适应、行情驱动额外轮、独立高频止盈/止损线程或新修改API。复用 schedule_anchor/interval/revision、原稳定 roundKey、真实控制/执行代次；REAL/Shadow 不重叠、不补漏轮、候选不延长原下一计划点，BT 完整历史钟。统一轻量调度/初始合法错峰为 C 类技术方向，不为错峰修改固定计划或增加每币种线程池，不声称性能已测。此项为既有 R03/R07/R10 计划边界补充，不新增 R11；正式迁移落实 Strategy 控制/评估、SYSTEM/DATABASE/DEVELOPMENT、P03/P04 原 owner，PENDING 本批不改。废弃候选不继续维护。

### 当前有效开放责任与迁移注意事项

- 原各批自检PASS_WITH_NOTES不是工程证据，所有验收NOT_EXECUTED。原R01～R10、52 NOTE、69详细场景、V-01～20/X-01～31、B-01～05/N1/N2/N3及全部原技术待验、S03-A01-NOTE-01～03、S04～S08已接受编制注意事项、R07/R08/R09 NOTE-01～04、F02-N01～05、F05-N04/N07/N08、全部40专项及P02-PRE-N01～06保持，见 [DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](05-PENDING.md)、[Market](_draft/market/README.md#verification) 与 [Strategy](_draft/strategy/README.md#closure) 和各功能实际验收。真实Unicode/SQL、精度、来源、独立盘口时效、真实账户、PG原子性/锁序/未知/旧执行者封闭、原事实与经济待交、原接纳/发送/撤核、时钟/调度/共享资源、分页/SSE/打印、备份及灾后均待工程证据。
- P03保真实经济/费用、原根与修订、买入快照/原请求条件可空、公共及运行资本锁序、遗留/清理/原责任、完整P/T/S/H、H兼容进一步轻量化专项（不预选方案）；P04保固定配置/数据集/历史槽/检查点/Shadow栅栏、模拟执行/恢复及整体历史删除另议。不提前完成。真实持久Fill→Portfolio→Strategy→Trading纵向验证，不用手拼DTO。
- 最新120条完整PrintBlock（不是120行），后台及浏览器FIFO，资源不足可少于120，原8MiB全进程关键临时事件及单连接128条且256KiB待验；BT零打印。OPT-01/02优先于旧分页/通知描述。正式迁移另获授权后统一旧正式SYSTEM/DATABASE/DEVELOPMENT/PENDING及模块素材中的旧接口、旧编号、A-01、120条、OPT规则，保原V3和已验收记录，不提前清PENDING。
- S09-N01～03保接口/唯一主定义、原决议与验收迁移、跨owner工程接缝；[S09整体自检](_draft/strategy/README.md#closure)。完整原批次内容可按上方固定Git历史追溯；不关闭任何未落实决议或待验。

<a id="s08-opt"></a>

### S08-OPT 最新有效优化确认及定向落实

Human正式认可联合收口PASS_WITH_NOTES。OPT-01～05、07～08 HUMAN_CONFIRMED；OPT-06不合并，原五组公开Java合同23方法保持（Config 4、Application 5、Control 6、Evaluation 6、StateQuery 2）；OPT-09仅确认P03专项讨论，不选择H转换方案、不改变原共同正仿射转换、激活/推进/冻结/恢复/缺证限制或新增重置入口。OPT编号仅本轮定位，不新增R11或决议文件。

| 优化 | 已确认最新有效合同及实际取舍 | 责任/正式落点 |
| --- | --- | --- |
| OPT-01 | [ST-52](_draft/strategy/HISTORY.md#history-pagination)默认最近100条，普通动态keyset，真实排序键/范围及单页准确性保持；正常并发新增/删除不要求游标失效，允许本次遗漏迟到记录，刷新重新读，身份去重；放弃固定跨页快照/完整遍历保证，不减真实历史留存、详情、安全清理及错误区分。 | 本次HISTORY已落实；S09导航，正式迁移核SYSTEM/DEVELOPMENT/PENDING适用旧表述。 |
| OPT-02 | [ST-59](_draft/strategy/HISTORY.md#stream-seam)REST权威、SSE变化提示和临时打印；可合并可替代中间通知，简单有证接续或建立通知接收边界后有界读，读中变化保待重读，不能证明接续不追逐条补偿。缺口/安全/真实范围/epoch/旧响应/资源保护保持；120条完整日志FIFO及BT零打印保持。 | 本次HISTORY已落实；Market MK-06已有有证接续或重读，必要完成根/更正/质量不删；正式迁移统一SYSTEM共同表述。 |
| OPT-03 | 仅写实际必要变化（含真实证据/完成位置/修订，不仅显示数值），普通轮可信进度仍可靠，同一必要原子集合不变，不延迟跨轮批量提交；减少重复写不减少实际证据。 | EVALUATION/BUY/TAKE-PROFIT/STOP-LOSS原合同已支持，S09强化导航，实施及DEVELOPMENT验证真实写入与原子性/故障。 |
| OPT-04 | 同轮兼容行情、算法参数/版本/起点/可信前态、六机会原事实及适用经济/价格证据复用；EMA/SMA可信增量，普通有界映射，不建通用缓存，不共享跨运行可变状态/权限。 | BUY/EVALUATION及Market INPUT/SOURCE/PRICE原合同支持；S09强化，实际调用次数/等价性/资源待验。 |
| OPT-05 | 程序级共享有界调度/执行/连接及兼容行情订阅，独立运行状态；初始化可错峰，已固定计划不移动；真实资源竞争按原必要业务优先，不降精度/偷跳轮/自动暂停他运行。 | CONTROL/EVALUATION/Market原合同支持；S09及实施验证。 |
| OPT-06 | 原StateQueryApi独立保留，不合并、不删两项查询，不意味着独立服务/线程/数据库。 | S09按五组23方法如实列目录。 |
| OPT-07 | 实际业务职责组织普通类/纯函数/轻量注册，单一业务权威、原子集合及有界内存；不建通用插件/工作流/事件溯源/独立日志/Redis/消息平台或每功能独立线程池，不提前抽象。 | WORKFLOW长期规则、S09及后续SYSTEM/DEVELOPMENT/实施方案审查。 |
| OPT-08 | WORKFLOW保最新规则/授权/停点/未落实确认及全部待验或准确引用；已被主定义完整承接的重复回顾压缩，历史由Git保存，不设强制行数。 | S09已建立可靠README导航并压缩重复批次回顾；保有效确认、待验及固定Git历史。 |
| OPT-09 | 仅留P03结合真实经济、partial、费用及原保护对应关系讨论H简化；保持原全部可证转换及缺证限制，不提前选方案。 | P03专项，S09保责任。 |

此前S08-OPT只改HISTORY与WORKFLOW。静态自检PASS_WITH_NOTES：ST-52-T06～08、ST-59-T01～03/T06共7项定向调整，其他60项验收不变；ST-53～58正文逐字保留、8功能/8HTTP含SSE/67项验收ID及本文内部锚点保持。Market 22功能/9HTTP含SSE/103项、Strategy 59功能/28HTTP含SSE/436项，合计81功能/37HTTP含SSE/539项责任不删，全部NOT_EXECUTED。原三项编制注意事项、原R01～R10及52 NOTE、69详细场景、V/X、B-01～05/N1/N2/N3、全部S02/S03 A-01及各阶段注意事项、P03/P04与其他原技术待验完整保持（见上文及原PENDING/DEVELOPMENT）。实际单页SQL、动态分页、SSE连接读取竞态/合并/资源、真实写入/调用次数/共享调度及原事务故障均待工程证据。未独立审核、未正式迁移。S09已另获授权完成临时收口；正式迁移仍待授权。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="new-chat"></a>

## 7. 新会话启动词

> 继续 QSP V4，请先读取 ddqqbb/qsp 仓库 docs/replan 分支下的 docs/V4.0/06-WORKFLOW.md，按照其中最新协作规则、工作进度及授权范围衔接当前任务。

新会话先读实际远端 HEAD 和本文件，核清当前已完成稿、未决项及下一步，遵守 Human 最新明确指令。不需要重复上传交接包，不重复已确认事项，不回退到旧组织方式。不因读到本文件而自动启动下一批、修改正式设计、启动 Codex 或代码开发。

[返回协作入口](#start) · [当前停点](#checkpoint)
