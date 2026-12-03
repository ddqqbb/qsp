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
| S09 | README.md 及 Strategy 整体收口 | 功能目录、接口/owner 依赖、原规则及测试覆盖、导航。 |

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
| 正式设计素材基线 | [201a8e8](https://github.com/ddqqbb/qsp/commit/201a8e8773e10e83506f9b994025412e6e71b888)，完整 SHA `201a8e8773e10e83506f9b994025412e6e71b888`，P02-RW01；不是当前远端 HEAD。新会话读取实际 HEAD。最近 M04 收口提交为 `a6c998bb3cf153fbe831e8bb33e6f03174028d43`；指标与信号命名最终确认提交为 `eac0f34a763c8aab607a249aaa88f871f7f1ec44`；S01 编制提交为 `f070413387b3ce150bde7c69f079f992f78092f1`；S02 部分编制提交为 `20ae25b3e96504ec6cfabb4e1a107ea60565b716`；S02 A-01 及收口提交为 `4cc69dafd139034c366316eb658d634c827251a1`；S03 收口提交为 `d59e4111ee097c18f7f4ab4e035c9216720a7830`；S04-1 部分编制提交为 `512cf5da60ff733b5cf8abc12346beb91fccda24`；S04-2 部分编制提交为 `91ebb6ef02572e62b42b3c7f7b9f035b6e853b90`；S04整体收口提交为 `ca1d46c48ca9751bb870f847b905325aa22fc719`；S05-1 部分编制提交为 `c82b0739a446557cb08b34ccf320a23a3546d3b6`；S05整体收口提交为 `b0b250ef7a49d4a49de80410869285a672b3cbca`；S06-1 部分编制提交为 `497f4d2234514b761d3694bce8abd5cca8207c37`；S06整体收口提交为 `73cd037dd09561854d76818aa62b19338084f6d3`；S07-1 部分编制提交为 `e940398b1cbfba8ab77cf866dc334d41a5ffeb82`；S07-2 部分编制提交为 `02fbd3e67076249c65a9f7d857bd0a5eb452f53e`；S07整体收口提交为 `2d18e8fc7973da6486f6970e8e3a0d69ce6ae492`；S08-1编制提交为 `b2a75005319480611f7ce57bb4137f3d0c21c073`；S08-2收口提交为 `6797b74659b7df82db97f8bbf057b810dbefbe52`；120条日志定向修订及本次S08-OPT父基线 `79c121f47f24fdae2d8df31528afbabd5e3e192f`。 |
| 已验收基线 | P01 原共同基础及 R01～R10 定向更新 HUMAN_PASS 均保留；V3 固定批准继承 SHA `d6932fe28e0678db858b5ad14aea20b545ca5d7e`，不拿其他 V3 提交替代。 |
| 决议状态 | R01～R10 HUMAN_CONFIRMED / PARTIALLY_INTEGRATED；保留 [PENDING](05-PENDING.md#p01-integration) 及 [P02 位置](05-PENDING.md#p02-integration) 原权威和技术待验，不新增 R11。 |
| P02-RW01 | 原正式稿已提交、尚未独立审核/Human 验收；按接口驱动重编，仅作迁移素材，实质保护不废弃，不启动 RW01 独立审核。 |
| 最新 Human 确认 | 精简优化版 CHART.md 为组织样版；接口驱动式功能闭环、按复杂度编制；A/B/C/D 协作、WORKFLOW + _draft + 分批同步。界面驱动版不采用。指标与买入信号分别采用固定 IND/SIG 编号、中文名称、稳定技术标识及独立算法版本，共用原轻量注册描述。S02 A-01 方案 A 已明确确认：同源同完整业务配置/格式/算法版本复用现行快照，源修订仅作为实际并发确认依据；见本节 S02 收口。S03 A-01 方案 A 已明确确认：REAL 初始化时配置正式评估间隔（默认15s），各运行独立、周期内固定；Shadow/Backtest 原固定计划及全部保护保持，联合核查 PASS_WITH_NOTES、三项 NOTE 已接受，见 S03 收口。Human 已认可 S04 编制前完整核查 PASS_WITH_NOTES、三项非阻断编制注意事项及三组编制安排；无新增 A/B 类阻断。Human 已认可 S04-1/2 及S04整体收口、自检 PASS_WITH_NOTES 和远端同步；认可S05编制前完整核查 PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排，无新增A/B类阻断；Human已认可S05-1编制、自检PASS_WITH_NOTES及远端同步；H转换进一步轻量化仍留P03。Human已认可S05整体收口、自检PASS_WITH_NOTES及远端同步；认可S06编制前完整核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组编制安排，继承R05/H01/H02，无新增A/B阻断。Human已认可S06-1编制、自检PASS_WITH_NOTES及远端同步。Human已认可S06整体收口、自检PASS_WITH_NOTES及远端同步，认可S07编制前完整核查PASS_WITH_NOTES、三项非阻断编制注意事项及三组安排；继承S03 A-01固定计划、R07及原可靠轮规则，无新增A/B阻断。Human已认可S07-1编制、自检PASS_WITH_NOTES及远端同步。Human已认可S07-2编制、自检PASS_WITH_NOTES及远端同步。Human已认可S07整体收口、自检PASS_WITH_NOTES及远端同步，认可S08编制前完整核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排；继承R07历史精简及原临时打印/SSE合同，无新增A/B阻断。Human已认可S08-1编制、自检PASS_WITH_NOTES及远端同步，授权S08-2及S08整体收口；Human最新明确调整打印容量为最多120条完整日志（非120行），其他合同保持；Human已正式认可优化联合收口PASS_WITH_NOTES，OPT-01～05/07～08确认，OPT-06保原五组Java/23方法，OPT-09仅留P03讨论；详见[S08-OPT](#s08-opt)。会话交互保持按钮/讨论优先，见协作规则。 |
| 本次授权及完成范围 | Human明确授权S08-OPT，仅DOCS_ONLY更新HISTORY.md与本文件：OPT-01/02历史分页和SSE及相关验收、全部最新优化确认；保120条完整日志、原功能及全部技术待验。保护其他文件和分支，不自动启动S09、Codex、正式迁移、P03/P04、代码开发或真实账户执行。 |
| 当前停点 | **Market M04、Strategy S01～S08临时功能编制完成；S08-OPT定向优化落实、自检PASS_WITH_NOTES。无新增A/B阻断；未独立审核、Human整体设计验收或正式迁移。** |
| 下一步 | **S09 Strategy README.md及整体收口：功能目录、五组Java/23方法、接口/owner依赖、原42项场景与436项Strategy验收、优化原则及待验导航，落实OPT-08压缩重复WORKFLOW内容。等待Human明确授权；未启动。** |

### 已有临时成果（Market M04、Strategy S01～S08）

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
| Strategy README及整体收口 | 尚未编制 | — |

CHART 原选定样版仍可从 Git Blob `62043d9f068d944b26f604fbff046625dae271e3`（原 SHA-256 `deec1268dfa32247752a5ccf13bc2cf1f16f4bec2a7954b754f09928c42041eb`）追溯；M04 已获授权定向调整其接口、链接及状态说明，不改变选定组织方式。四份功能稿的103项原用例行逐字保留，全部 NOT_EXECUTED。原 RW01 Market 验收实际详细表27行（输入7、来源7、存储3、价格6、图表4；标题原21项及后加夹具），见 [联合映射](_draft/market/README.md#verification)。旧正式素材链接保持可追溯，临时稿间改用实际相对链接。

### M04 收口合同与保留责任

| 合同 | 最新处理 |
| --- | --- |
| Java / HTTP | 22功能、9个HTTP/SSE；[INPUT](_draft/market/INPUT.md#input-api) 唯一定义完整 MarketInputApi（含 cancelWork）、MarketDatasetInputApi；[PRICE](_draft/market/PRICE.md#price-api) 定义 MarketPriceApi，共14个公开方法。SOURCE 统一需求/工作DTO，CHART 复用HTTP投影；不另增重试、预览或价格查询HTTP。 |
| 需求/共享 | [SOURCE](_draft/market/SOURCE.md#demand-contract) 统一 ConsumerContext、DemandKey、MarketDemand；证据symbol与consumerSymbol及消费scope分别核。完全同范围兼容工作共享身份，重叠范围仅复用底层段；原消费者视图、修订、终态独立；取消工作不等于释放需求，失效临时键不复活。 |
| 固定内容/质量 | [INPUT](_draft/market/INPUT.md#freeze) 固定实际内容及同轮LiveCutoff；无成交覆盖与承接价有效性分开；原需求释放不删除尚需固定引用；Backtest 本次新获取、分块复制/释放及临时聚合不得冒充旧缓存或污染共享普通头。 |
| 控制/价格 | 真实控制效果及原回执同事务，必要限制/质量保护发布未证不能报控制完成；源封口与 REAL 共同门按实际边界顺序执行，不增加第二交易门。PriceDisplay 与 PriceEvidence 分离；价格用途、目标、精度、来源及实际依赖独立核。 |
| 经济保护 | 保留公共BNB三用途、原币/历史估值差额、独立NAV、R05固定S及有效触发保留、R09完整经济、T-ACCEPT/发送H及原冻结成绩；不把已确认业务规则改成新的A/B取舍。 |
| 数据 | 现有三个候选表及其实际权威不变，不增永久任务/价格/订阅/指标表；需持久保存的实际正式依据由原owner负责。最终正式迁移及 P03/P04 对应 owner 合同未提前完成。 |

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
- [S01 CONFIG](_draft/strategy/CONFIG.md#component-registry) 已落实 IND/SIG 注册与描述、信号新 componentId/algorithmVersion、原 EMA/SMA 技术标识/版本及配置校验（保 MAConfig.kind=EMA/SMA）；S04 BUY 仍须落实 IND-01/02、SIG-01～03 原公式、参数、输入/输出、状态、精度、版本及验收映射。后续各功能及验收一致使用已确认标识，编号和描述不作为重复业务主键。原 MARKET/STRATEGY、PENDING、SYSTEM/DATABASE/DEVELOPMENT 和 Market 收口稿中的旧编号在获准 P02 正式迁移时按准确映射统一；严禁按数字相同直接替换（旧 S03 对应 SIG-02，而非 SIG-03）。旧编号只用于追溯原材料，原 V3 和历史批准记录不重写。现阶段不新增 RSI/MACD 或其他组件。
- 验收须覆盖 IND/SIG 各自编号顺延、完整 code 与 kind/componentId 映射唯一、同组件多版本共享编号、重复注册拒绝、同版本快照完整、展示编号/名称不影响算法、EMA/SMA 原精确值/种子/形成及完成态、缺数保护、旧版不兼容明确提示、后续新组件不改既有算法及原真实执行合同。全部实际技术待验保留，未执行工程测试。

### 当前待确定事项与保留责任

| 事项 | 当前处理 |
| --- | --- |
| 正式评估间隔默认 15s 可配置 | [S03 A-01 已确认](_draft/strategy/CONTROL.md#a01-evaluation-interval)，无待定产品选择；各运行固定，REAL 初始化、Shadow 初始化、BT任务确认。S07 展开正式计划/实际锚点及轮，P03/P04 落实初始化/任务 owner；三项 NOTE 继续 D 类待验。 |
| 浮动 H 兼容转换、经济及订单责任 | 进一步轻量化讨论、买入快照/原请求条件必填或可空、经济原根业务键与修订分离、完整 P/T/S/H、费用、N1/N2/N3、来源及遗留责任由 P03 承接，不提前关闭。 |
| Backtest/Shadow | 整体历史删除单独讨论、固定配置、可信恢复、共同模拟及留存由 P04 承接。 |
| Market D 类 | R06 全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、B-03 P0 CONTRACT_OPEN；真实端点能力/单位/精度/分页/覆盖、最近性/同时间证明；独立真实盘口时效及连续性政策未证，不套成交3秒，不用K线替代。源控制、限额、回执/保护发布并发、未知提交/崩溃恢复、连接封闭、固定引用寿命、全程序资源与性能、备份均待实际工程证据。保留原全部 B/N、V/X、NOTE、B-05 等责任。 |
| 验收 | 本批仅内容与结构自检，未执行Java、PostgreSQL、真实Binance能力、Mermaid渲染或故障测试；未独立审核、未Human验收。 |

### S01 自检结论及保留责任

[CONFIG](_draft/strategy/CONFIG.md#functions) 完成十项功能、八个HTTP入口（GET configs/详情/components/operations；POST create/save/delete-preview/delete），复制及并排比较复用原详情/创建，不设独立 copy/compare/validate HTTP。统一 [StrategyConfig](_draft/strategy/CONFIG.md#strategy-config)、[配置合法性](_draft/strategy/CONFIG.md#validation)、[组件注册](_draft/strategy/CONFIG.md#component-registry) 与 [StrategyConfigApi](_draft/strategy/CONFIG.md#config-api)。四个公开 Java 方法保留 readConfig、validate、fixSavedConfig、descriptors；fixSavedConfig 实际确认事务由 S02/ST-17 承接，不将预览当已固定。

C 类细化：名称先拒原多行再按准确Unicode White_Space trim、码点计数/ASCII折叠；同symbol原子唯一；源/固定配置版本对按实际组件+算法版本集合保存，不用单值map覆盖旧版本。ConfigWriteResult 保原可靠结果及准确ID/修订，旧详情不可取时显式原因，不建永久历史源版本库；实际引用/快照计数按原关系与真实证据，未知不报0、不新增引用平台。保存完整合法配置、元数据实际变更推进源修订、同值NO_CHANGE；不自动生成应用快照或改变运行。活动/未知引用不独立禁删，保一次影响预览确认、源/原操作排他与同事务回执、准确旧路径封闭；不反向访问其他owner私表。关闭止损可不含阈值或保留原已填合法阈值，始终不生成计划；非活动组不参加活动权重/非空限制但结构、实际参数及组件版本仍校验；FIXED 只含 T，TRAILING 及六机会原规则保持。上述均不新增产品决议/R11、数据库表或运行授权。只要配置合法，不以行情/资金/账户不就绪拒存。

静态自检 PASS_WITH_NOTES：[验收映射](_draft/strategy/CONFIG.md#verification) 覆盖 RW01 实际4条策略库详细场景、原组件/组合配置及相关联合验收；35项用例、30张表、27个锚点、39个不同链接、1个JSON示例结构核对通过，名称trim/ASCII/Unicode正规化差异/码点边界、精确权重、量额比例和时间换算代表性静态算例通过。全部工程用例 NOT_EXECUTED；真实Unicode/SQL、PostgreSQL唯一与原操作/源固定竞争、删除及未知提交、原回执留存和迟到路径封闭、跨owner真实引用/未知、组件版本/精度、前端及实际资源仍待工程验证。R02/R04/R05/R08/R09/R10全部适用待验、R08 NOTE-01～04、R09 NOTE-04、F05-N07/N08、P02-PRE-N01/N04/N06及原B/N/V/X/NOTE全部保留。

### S02 编制收口、自检及 A-01 已确认决议

[APPLICATION](_draft/strategy/APPLICATION.md#functions) 已编制 ST-11 当前应用、ST-12 应用预览、ST-13 确认应用及改绑、ST-14 快照列表、ST-15 详情、ST-16 固定配置复制、ST-17 确认事务内固定源，七项全部完成。5个HTTP：GET application、POST application/preview、POST application/confirm、GET snapshots（源路径）、GET snapshots/{snapshotId}（准确运行）；原应用/控制回执共用已编制 ST-24 的运行 GET operations/{operationId}，不新增独立应用回执、快照直接应用/独立删除或复制入口。

**A-01（S02，非 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实临时稿。** 作为 R08 应用效果补充，不新增 R11，正式迁移时统一正式落点；原已批准 PENDING 及 CONFIG 本批不改。[唯一应用效果判定](_draft/strategy/APPLICATION.md#application-effect) 及 [A-01 已确认规则](_draft/strategy/APPLICATION.md#a01-application-effect)：同一源策略身份、完整业务配置、配置格式及算法版本均相同，即使名称、说明或未实际应用的中间编辑导致源revision变化，再次明确应用仍复用现行快照。无实际改绑则NO_CHANGE，仅保存必要原回执，不推进应用/绑定/执行代次或重建指标/H/止损；明确合格旧份额实际改绑为APPLIED、复用现行。原快照的snapshotId、sourceName/sourceRevision、实际应用时间/操作/依据、固定配置及快照计数保持历史事实。不同源ID同参数、实际配置/格式/版本变化以及真实X→Y→X仍产生新快照；普通源保存不生成快照。比较只用准确现行同scope实际完整配置及版本对，不扫描旧快照去重、不仅凭名称/hash/所谓数学等价。SOURCE 即使预计复用也须锁核当前实际源身份、存在性、expectedSourceRevision/完整内容和全部实际影响；预览后源变化仍重预览或准确拒绝。target.fixed保拟实际使用的历史固定依据，另保本次selectedSourceRevision及实际选源名称/确认依据；页面区分当前源和原快照名称/修订，不改写历史。CURRENT 仅现行快照，无源依赖；可靠同键重送优先返回原结果。选中任一不合格仍整体拒，未选及原订单/追踪/止损/其他独立保护保持。已补齐 ST-12-T04、ST-13-T02，原其余28项用例逐字不变。废弃候选不再维护，由Git历史追溯。

其余 C 类细化及原保护：复用 CONFIG FixedConfig、完整实际组件/版本对及源排他；快照稳定ID作为不可变复制依据，真实来源/引用及快照计数不建独立累计平台。明确空选中集合=不改旧份额，任一选中不合格/未清买卖/费用/占用则整体拒，锁中其余资格可信可改绑而人工锁保持。应用必须遵循已START先暂停及无未完正式轮原边界，预览不预占、不发撤、不提前生成快照/H/止损。确认仅实际新快照/指针、选中真实绑定/必要状态、关键事件及原回执同事务；未证成功不发布，未知原排他、新READ COMMITTED、封迟到路径，GET只读。原买入快照终身固定，迟到实际买入初始卖出快照仍原买入依据；已建trackingEpoch（含未激活）或已卖出后必要到账独立新份额，不继承H、不重复首次次数/容量；不人为拆仓、不自动补切。TRAILING兼容及必要转换保原共同正仿射/全部观察/精度证据，缺证不强制切换或清H；独立可信受控FIXED路径保持。真实卖出快照切换失效旧未完止损触发，按新合法计划处理，不改变原已发送订单；普通BNB价格变化不追S。ST-17 同原owner确认事务核固定源，多源稳定顺序，BT确认时固定而非队列领取，不造REAL/Shadow快照；实际生命周期/原经济/交易/模拟由P03/P04承接。

静态自检 PASS_WITH_NOTES：7个功能、5个HTTP、30项验收用例、28张表、24个锚点、48个不同链接（36个外部目标与原已核目标一致）、1个JSON示例、5个原StrategyApplicationApi方法语义（readOperation与ST-24共享）；原RW01实际6条应用详细验收逐项映射。A-01 15个静态判定夹具核改名/说明、未应用编辑恢复、仅改绑、不合格整体拒、源预览后变化、可靠原键重送、不同源/实际配置/格式/算法版本、真实X→Y→X、CURRENT及首次应用；原余量及条件性H转换算例保持。全部用例 NOT_EXECUTED，静态夹具不证明真实代码、数据库、并发或经济兼容。原R01/R02/R03/R04/R05/R07/R08/R09/R10全部适用技术待验、R08 NOTE-01～04、R07 H证据NOTE、R09 NOTE-03/04、F05-N07/N08、P02-PRE-N03/N04/N05/N06、B/N/V/X/NOTE 保留。真实PG、短门/锁序、可靠轮封口、原订单/份额/费用及H证明、快照/清理竞争、跨owner公开锁核、真实恢复与资源均待工程验证。CONFIG ST-04 原指向S02的应用效果事项由 APPLICATION 已确认规则收口，不需再讨论；S09 核跨文件引用，正式迁移另获授权。

### S03 编制收口、自检及 A-01 已确认决议

[CONTROL](_draft/strategy/CONTROL.md#functions) 完成 ST-18 运行状态、ST-19 份额状态、ST-20 暂停、ST-21 恢复预览、ST-22 确认恢复、ST-23 双方向修改、ST-24 原运行操作查询。7个HTTP（3 GET、4 POST）；合并 GET control/state，运行应用与控制共用 GET operations/{operationId}，源-only 回执保持独立。保原 StrategyControlApi 六方法语义，补 State/Share 共用只读 Java 投影；S02 readOperation 由 ST-24 共用实现，S09 统一总接口清单。未新增表、控制服务、独立运行状态权威、永久预览或动态调频 API。

**A-01（S03，非 S02 A-01 或 R10-A01）：HUMAN_CONFIRMED / 方案 A，已落实临时稿。** [正式评估计划](_draft/strategy/CONTROL.md#a01-evaluation-interval)：REAL 各准确运行在初始化前配置正式评估间隔，默认15s，原初始化可靠成功时固定；待启动、运行、暂停、切版、重启及普通配置重载均不改，需改变须依原生命周期建立新周期。首次 START 独立确认，不凭初始化自动评估；实际合法锚点及原计划调度由 S07 展开。Shadow 原初始化固定计划（anchor/interval），Backtest 原任务确认固定公共实际计划，均不改变原条件，P04 负责。每运行实际计划独立，归运行头/原固定条件，不混入 StrategyConfig、快照、算法版本或普通展示。新初始化默认15s，缺失旧计划不填默认。统一正式轮保持买入、FIXED、TRAILING/H、止损；15m/5s展示/1s模拟观察/行情通知各自独立，原事实与安全保护及时处理。无动态自适应、行情驱动额外轮、独立高频止盈/止损线程或新修改API。复用 schedule_anchor/interval/revision、原稳定 roundKey、真实控制/执行代次；REAL/Shadow 不重叠、不补漏轮、候选不延长原下一计划点，BT 完整历史钟。统一轻量调度/初始合法错峰为 C 类技术方向，不为错峰修改固定计划或增加每币种线程池，不声称性能已测。此项为既有 R03/R07/R10 计划边界补充，不新增 R11；正式迁移落实 Strategy 控制/评估、SYSTEM/DATABASE/DEVELOPMENT、P03/P04 原 owner，PENDING 本批不改。废弃候选不继续维护。

C 类细化及原保护：[控制语义](_draft/strategy/CONTROL.md#control-semantics) 区分 lifecycle/主控制/方向/恢复门/独立限制；双关仍观察及合格H，暂停停新轮/H，关卖/暂停失效未完自动触发新资格、关买不单独失效，原已生效订单/原撤核/经济及人工安全许可各自保护。统一短门及真实资源全序、同事务实际控制/必要触发失效/栅栏/关键事件/原回执，保护发布未证不报完成；可靠暂停与无未完轮独立，未知原轮保唯一 pending 及限制，应用/恢复另核原完整封闭。不开第二控制门，不凭关页/线程停止/超时/查无证明旧路径安全；H前按控制拒不合格新发送，有证未交接并封旧路径才释放确定未用责任；H后查原身份，不重领Claim/Permit或自动撤改。方向命令携两目标值及预期控制代次，旧未接纳候选重核旧代次，已接纳原请求不因重新开关复活，独立未变方向仍核真实责任及当前性。原同值可靠NO_CHANGE不推进代次或授权。恢复预览只读、有界原真实影响依据，确认重核；已RUN但重启有恢复门仍为实际恢复，逐运行本人确认，保开关/固定计划/其他保护，短时普通未知有界自动核查与全程序重启分离；BT原可信历史续跑独立。ST-18/19 用原 owner 实际份额/绑定/状态，未知不填0、不重算H/P/S，不持久化普通完整最新判断。S02 已确认 A-01 及旧份额/应用保护不改。GET/SSE 只读，ST-24 查询原可靠 target/data/修订而非现在状态；未知原排他、新 READ COMMITTED、封迟到路径，普通显示恢复不续开原操作观察预算。

静态自检 PASS_WITH_NOTES：[验收映射](_draft/strategy/CONTROL.md#verification) 覆盖原 RW01 3 条实际详细控制验收、7个功能、7个HTTP、43项验收（含4项A-01计划补充）、30张表、24个锚点、45个不同直接/引用定义链接（11个实际外部文件目标，路径及锚点核对）、1个JSON示例解析；8个主控制/双方向组合的静态逻辑夹具及15/5/30秒精确微秒换算核对。全部工程用例 NOT_EXECUTED，静态夹具不等于真实代码。保 Human 接受的 [S03-A01-NOTE-01～03](_draft/strategy/CONTROL.md#schedule-verification)：支持范围/最小间隔/承载，错峰/资源/真实执行延迟，PG事务/原轮封闭/防重/重启恢复均待实际工程证据。保 R01～R10、R03/R05/R07/R08/R09/R10 原适用技术待验、R08 NOTE-01～04、R09 NOTE-03/04、F05-N07/N08、P02-PRE-N02～N06、原 Market D 类、B/N/V/X/52 NOTE/69详细场景和既有 P03/P04 责任；真实短门/锁序/保护发布、原订单/费用/H兼容及 owner 公开保护、真实来源/并发/恢复/安全/资源仍未测试。无剩余 A/B 阻断，未独立审核/Human整体设计验收。仅本稿及本文件获准同步；不回写 CONFIG/APPLICATION/Market、PENDING、正式正文或其他分支。

### S04-1 部分编制、自检及原规则落实

Human 已认可 S04 编制前完整核查 PASS_WITH_NOTES、三项非阻断编制注意事项及三组安排；无新增 A/B 决议，不新增 R11。按复杂度分为 S04-1 ST-25～29、S04-2 ST-30～34、S04-3 ST-35～37及整体收口；始终同一 BUY.md，不拆算法文件。第一组已完成并获Human认可。

[BUY.md](_draft/strategy/BUY.md#functions) 部分稿完成 ST-25 IND-01 EMA/ema-r01、ST-26 IND-02 SMA/sma-r01、ST-27 SIG-01 MA_ABOVE/ma-above-r01、ST-28 SIG-02 PRICE_ABOVE_PREV_CLOSE/price-above-prev-close-r01、ST-29 SIG-03 TAKER_BUY_QUOTE_RATIO/taker-buy-quote-ratio-r01。继承 [CONFIG 注册](_draft/strategy/CONFIG.md#component-registry)、两原内部算法接口八方法语义及实际参数；0个新增HTTP，不提供独立手动评估或指标管理。ST-30～37 尚未编制，只有未完成范围说明，不预建空章节/假链接；OpportunityFacts、组合、六机会及完整BUY_SLOT待后续授权。

C类细化：[共用算法合同](_draft/strategy/BUY.md#component-api)、[正式位置](_draft/strategy/BUY.md#input-position)、[复用身份](_draft/strategy/BUY.md#reuse-identity)、[数值规则](_draft/strategy/BUY.md#precision)、[可信状态](_draft/strategy/BUY.md#state-contract)。复用原 Market INPUT/SOURCE 的实际固定值及同轮 LiveCutoff、BT固定历史钟；FORMING合法前缀、CLOSED_OFFSET(k)按准确15m应完成网格，不按最新有行位置、缩k或起点前预热；真实零成交有证承接价格仅用于适用字段，不能冒充新成交/执行价。允许共享实际合法不可变输入与同轮等价计算，不共享可变配置或跨scope状态。StateKey区分scope/symbol/组件与算法版本/完整参数/字段/真实序列/合法起点/计算代次；临时键另核原位置、内容/质量修订、可知截止及可信前态；独立itemId/权重不合并，历史偏移读取不回退完成头，同状态相容下一状态只推进必要实际位置，冲突不选最后到达。复用strategy_calc_state，组件无IO/业务写/发单，不引入独立状态表、全量指标历史、复杂DAG或每币种线程池。EMA首N连续样本均值种子、alpha先round34、精确乘加后一次舍入；形成值每次从前一完成态重算，可靠完成只推进一次，缺口/不兼容不任意重seed。SMA实际连续窗口精确和后除法，有证等价滑动和可重建，不由舍入均值反推精确和；必要窗口缺根受限，不能跳根。SIG-01同位置严格short>long、四种MA组合，等值FALSE、不新设短长周期约束、非金叉；SIG-02当前合法形成值或完成close严格比较准确前一完成根close，不用本根open/15秒前价；SIG-03真实同根同版本takerBuyQuote×100≥quoteVolume×thresholdPercent，0..100，分母0 UNKNOWN，等值TRUE，不平均细根比例/二次除100。原精度decimal-r01 34有效数字HALF_EVEN、无损参数、合法N/k无新增产品上限；资源不足不暗减。实际源保存/删除及NO_CHANGE不重建状态，真实切版按兼容依据，暂停/恢复及控制、固定计划不变。未证提交不发布或污染后轮，必要计算状态及原轮进度与正式事务可靠一致；S07主定义原轮原子性及恢复，R07普通无完整历史、Candidate轮保完整真实依据，无关买入UNKNOWN不连带禁止可信卖出。

静态自检 PASS_WITH_NOTES：[验收映射](_draft/strategy/BUY.md#verification) 覆盖原 verify-strategy-signals 5条详细场景中的指标/信号/输入/状态部分；第4条实际组合和第5条相关组合/原子事务继续由ST-30/S07承接，原六机会3条及完整轮5条不提前关闭。5个功能、27项验收（8/5/5/4/5）、18张表、15个锚点、43个不同直接链接/引用定义、13个实际外部文件目标已核路径及锚点；24项代表性静态精确算术（EMA/SMA完成/形成/临时种子、34位alpha及HALF_EVEN中点、成交额交叉乘临界/零分母、时间网格）通过。静态算术非实际Java/数据库或行情测试，全部功能用例 NOT_EXECUTED。保Human已接受三项编制注意事项：①连续状态/偏移/同轮复用真实身份，②六机会原事实、精确比较、本笔去重、P03公开事实及纵向验证（未编制），③大N/k、固定内容/资源/精度/可靠提交工程证据。原R01～R10、R04/R06/R07/R08/R09/R10全部适用待验、S02/S03 A-01及三项S03 NOTE、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及P03/P04责任保留；真实精度/复用等价/来源/资源/PG/并发/恢复均未验证，不宣称S04整体收口。

### S04-2 部分编制、自检及原规则落实

Human 已认可 S04-1 编制、自检 PASS_WITH_NOTES 及远端同步；本次只授权第二组。保持同一 [BUY.md](_draft/strategy/BUY.md) 部分稿，S04-1 ST-25～29 五个功能章节、共用算法合同及27项原验收行逐字保留；仅更新目录/部分状态/验收映射等必要内容。完成 [ST-30 两层组合](_draft/strategy/BUY.md#st-30)、[ST-31 冷却](_draft/strategy/BUY.md#st-31)、[ST-32 K线间隔](_draft/strategy/BUY.md#st-32)、[ST-33 当前桶次数](_draft/strategy/BUY.md#st-33)、[ST-34 滚动时间次数](_draft/strategy/BUY.md#st-34)，新增26项验收、累计53项。无新增 A/B 决议，不新增R11，不新增HTTP/表/服务。S04-3 ST-35～37 尚未编制，未整体收口。

[组合算法](_draft/strategy/BUY.md#group-algorithm)：根及一层子组、叶不计层，保多个并列子组及独立itemId；活动成员enabled且祖先活动，停用不取依赖但结构/版本仍验；AND任FALSE/OR任TRUE，WEIGHTED直接用精确人类百分数，活动权重>0合计100，T∈(0,100]，L=真权重和、U=L+未知权重，L≥T真、U<T假、其余UNKNOWN（U=T且L<T不判假）。子组先三态再按自身父权重贡献，不平摊内部叶权重、不合并重复实例/自动归一化、不增第三层或自定义表达式。实际缺证三态与非法固定树/未计算节点不同，不借OR绕过非法配置/完整性；Candidate轮（含独立卖出候选）保实际必要完整启用项判断及原状态，普通轮按R07不保存全量/最新完整普通历史。无关买入缺证不连带禁止可信旧仓退出。

[机会共用合同](_draft/strategy/BUY.md#opportunity-contract)、[OpportunityFacts](_draft/strategy/BUY.md#opportunity-facts) 复用原 PortfolioDecisionInput.readRoundBasis/RoundEconomicBasis、StrategyEvaluationApi.recheckOpportunities 及内部OpportunityRuleAlgorithm.evaluate，定义按需事实、原运行/事实修订/覆盖/firstFills/pendingLogicalBuyIds/activeRefs/受限原因、本笔映射、now及逐项结果，非新增经济owner或独立读取服务。实际原事实由Portfolio/Trading提供，按启用项合并最近首成交、所需历史区间、有效未首成交及价格引用需求；已证空/未知严格区分，真实聚合须证精确集合和本笔去重，不以分页/缓存0或旧投影证明覆盖。价格引用仅保原字段契约，实际VWAP/报价/最小价差/附近数量比较在ST-35/36，完整BUY_SLOT在ST-37；未编制规则不当关闭或通过。六项平铺独立启用、全启用项AND，空集合仅无额外机会门槛，原资金/容量/账户/订单/风险保护保持，不恢复已删除的日/浮亏门槛。

[业务时间](_draft/strategy/BUY.md#opportunity-time) 及 [本笔身份](_draft/strategy/BUY.md#opportunity-own-key)：now初检为evaluationAt，复核按原合法当前执行时钟，不改旧轮或延长候选；真实firstFillAt取最早可证成交业务时点，模拟按原businessAt，非ACK/创建/后续partial/恢复时刻。迟到更早成交可靠修当前首成交/机会事实，不追改旧轮；已关闭本运行真实首成交仍为历史，新周期/其他用途/币种不混入。冷却无他有效未首成交且无历史或elapsed≥duration；关冷却不造隐藏pending禁令。K线间隔按准确15m桶差（相差1秒跨桶亦可满足），不按行情行数或自然秒数。当前桶首成交（桶起点包含、截至now）、滚动(now−N分钟,now]（左开右闭）分别与有效未首成交及本笔身份求去重并集，≤max通过；跨桶/跨日不额外清零。仍有效未首成交不因位于历史窗前而丢弃，首成交后的partial及原余买单不重复当未首成交计数；实际原订单/容量责任继续。初检本笔逻辑身份仅计数不预占，接纳后原candidateId→logicalBuyId有证映射，本笔恰1、排自身不排他笔，未知查原身份不换键。必要覆盖缺证不推出TRUE，实际可独立证明违反（如他pending或可证去重下界已超上限）则FALSE并保相关原因；不以未知伪造0。无损整数时间/精确权重，不经double或舍入单位。复用原共同短门/锁序及当前性，原事实待交不能以旧正常投影放行，复核不改原候选/固定请求量价、不获新Claim/不重发；P03/P04真实事实、接纳/发送/模拟及S07正式事务仍待验，不建六套计数状态、独立计时器或历史账本。

静态自检 PASS_WITH_NOTES：[验收映射](_draft/strategy/BUY.md#verification) 覆盖原verify-strategy-signals五条详细场景（S07完整正式轮及ST-37联合保护仍承接），原verify-strategy-opportunity三条中共用事实及时间次数部分已落实，真实价格两项与完整买入判断留S04-3。S04-1旧27条用例及五章逐字核对，累计10个功能、53项验收（新增7/5/4/5/5）、34张表、27个锚点、63个不同直接链接/引用定义、15个实际外部文件目标核路径/锚点。56项本批静态逻辑/精确算术核对通过：18个AND/OR双成员三态、5个权重边界、3个嵌套、精确权重/微小差、冷却/微秒、桶/跨日、集合/本笔/partial、左开右闭及迟到更正、缺证/可证下界、空机会。静态夹具非真实Java/PG/行情/纵向经济验证，全部功能验收 NOT_EXECUTED。保已接受三项编制注意事项、R01～R10、S02/S03 A-01及S03三项NOTE、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及P03/P04/S07原责任；特别保真实首成交/在途/VWAP/原本笔映射、待交覆盖、源时间/报价、PG原子性/并发/未知及实际资源/精度验证，不能手拼DTO代替真实Fill→Portfolio→Strategy→Trading纵向链。无新增A/B阻断，尚未整体收口、独立审核、Human整体验收或正式迁移。

### S04-3 编制收口、自检及完整买入合同

Human 已认可 S04-2 编制、自检 PASS_WITH_NOTES 及远端同步，本次仅授权第三组及S04整体收口。保持同一[BUY.md](_draft/strategy/BUY.md)；ST-25～34 十个功能章节、共用指标算法合同、原53项验收行逐字保留，只调整必要目录/共用机会合同交叉引用及整体完成状态/验收映射。完成[ST-35](_draft/strategy/BUY.md#st-35)、[ST-36](_draft/strategy/BUY.md#st-36)、[ST-37](_draft/strategy/BUY.md#st-37)；13/13功能、累计78项验收用例。无新增A/B决议，不新增R11、HTTP、数据库表、业务服务、独立网格/机会状态机或第二事实账本。

[价格机会共同参考](_draft/strategy/BUY.md#price-reference)：REAL实际合法best ask、Shadow/BT此前合法已知且适用的已完成1s提交参考，按Market PRICE固定内容、原可知边界及实际用途/时效；不使用图表close、无证承接价或未来目标秒，不擅设盘口TTL。按原logicalBuy实际持仓/有效未成交责任收集真实买入VWAP及适用原固定报价，部分成交两类分别保留；零余量仍在途不丢报价，已证无持仓/无适用在途才无参考，不能按终态/查无/显示零猜无。VWAP为原真实去重买入Fill的Σ(p×q)/Σq，毛基础资产成交量分母，非经济成本/净余量或订单均价，卖出/费不改，真实新增买Fill/更正可更新当前事实不改旧轮。C类精确比较：非有限VWAP保原精确比值A/Q或等价证据，以abs(p×Q−A)和gap×Q/radius×Q比较；不经显示舍入/浮点，不增第二精度模型。原适用decimal-r01指标/经济投影仍保持。最小间隔所有适用他笔参考的绝对差≥gap（严格正参数）；附近数量任一参考差≤radius即该逻辑买入计一次，半径0合法、边界包含、与本笔求去重并集≤max。本笔初检/复核恰1、仅排有证自身；同价不同原身份仍分别计，不因接纳重复预占/占容量。共享同轮实际事实及差值但两规则独立，缺必要证据不推出TRUE，有证违反可FALSE并保真实缺证原因。真实公开事实、源时效及精确适用性仍待P03/P04及工程验证。

[完整BUY_SLOT](_draft/strategy/BUY.md#buy-protections) 统一实际 SignalGroup AND全部启用机会AND共同保护，仅三个域均可证TRUE且原完整性满足拟一项BUY；组可合法TRUE而部分叶UNKNOWN，不能绕独立必要保护；空机会不解除其他限制。准确固定轮初资金/原预算B、旧份额各自快照与唯一BUY_SLOT、Market和实际经济/影响/控制修订，门外先旧仓后新买，最多一项新logicalBuy候选，不消费轮中新回款、不在本轮退出本轮新仓。不用盈利/BNB/预计回款/账户free补本金，不缩B、不要求本金覆盖B×目标容量；真实原责任/目标降低/NAV及共享客观限制继续，已删除日/浮亏四项门槛不恢复。原正常费用路径/真实模型外费用、适用filters/STP/反向单及遗留等保护由原owner核。所有候选只是建议，未接纳不占本金/容量；最终核完整对象/原键/必要当前性，R07必要状态、进度及实际候选同一可靠轮事务，任何Candidate轮保完整实际判断及依据；普通轮不全量存，未证提交不发布或污染后轮。复用strategy_candidate/runtime/calc_state/key_round及原约束，不加候选消费表。S07主定义完整轮、原子性/未知/迟到恢复；S05/S06旧仓算法仍未编制。

[接纳边界](_draft/strategy/BUY.md#buy-acceptance-boundary)：Trading沿原T-ACCEPT、Claim/发送H及模拟建单，复用原机会/策略依据复核，核当前真实资金/容量/控制/事实/报价/费用及原规则；固定原请求不改量价、不延长候选、不换原键/重领Claim。原AUTO_BUY LIMIT IOC合法ask向下tick、原B向下step；模拟用原合法提交参考/固定模型，实际量价及订单规则P03/P04主定义；不缩B、追价、补挂或读未来目标秒。H前失效按原责任核查，H后保真实责任，普通信号/机会变化不撤改原订单，零/部分成交有证才释放未用。REAL/Shadow候选最迟下一计划点前有效，不因漏轮延长；BT固定历史钟。控制/应用/重启后失效旧资格不复活，独立可信卖出/止损/人工和既成事实继续。

静态整体自检 PASS_WITH_NOTES：[覆盖映射](_draft/strategy/BUY.md#coverage-map) 原信号5条、六机会3条详细场景全部映射，原正式轮5条为BUY适用映射（S07保完整原验收，不提前关闭）；[交叉收口](_draft/strategy/BUY.md#s04-closure) 核CONFIG/APPLICATION/CONTROL/Market及R04/R06/R07/R08/R09/R10、原V3适用规则，未发现需改原业务合同的阻断。13个功能、78项验收（原53逐字保留、新增7/6/12）、45张表、37个锚点、77个不同直接链接/引用定义、17个实际外部文件目标已核。62项本批静态精确算术/逻辑核对通过：15个VWAP/绝对价差、14个附近去重/边界/缺证、27个三条件域三态组合、6个空机会/独立价格规则/轮初本金及原预算容量/IOC算术；静态核对非真实Java/PG/行情/纵向经济或并发测试，全部功能验收NOT_EXECUTED。原三项Human已接受编制注意事项继续开放：①状态/偏移/同轮复用真实身份，②六机会原事实、精确比较、本笔去重和P03纵向验证，③大N/k、固定内容/资源、精度及可靠提交工程证据。原R01～R10、S02/S03 A-01及S03三项NOTE、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及P03/P04原责任全保留，特别保真实行情/独立盘口时效、实际原事实/待交影响、真实精度与复用、PG锁/并发/未知/原轮防重、真实费用/经济/执行/模拟。禁止手拼DTO替代实际Fill→Portfolio→Strategy→Trading纵向链。未独立审核、Human整体设计验收或正式迁移；本批只S04收口，无新增A/B阻断。

### S05-1 部分编制、自检及共用止盈合同

Human已认可S04整体收口及S05前置核查PASS_WITH_NOTES、三项非阻断编制注意事项、两组安排；无新增A/B决议，不新增R11。S05-1 ST-38～39、S05-2 ST-40～41及整体收口，集中同一[TAKE-PROFIT.md](_draft/strategy/TAKE-PROFIT.md)，本次仅第一组授权。完成[ST-38 FIXED](_draft/strategy/TAKE-PROFIT.md#st-38)及[ST-39 TRAILING](_draft/strategy/TAKE-PROFIT.md#st-39)，22项验收、0个新增HTTP；后续状态/转换不预建空章节，S05未整体收口。

[共用完整经济](_draft/strategy/TAKE-PROFIT.md#economic-basis)、[阈值精度](_draft/strategy/TAKE-PROFIT.md#thresholds)、[原经济接口](_draft/strategy/TAKE-PROFIT.md#economic-api) 保Portfolio唯一经济权威、原readRoundBasis/readApplicationBasis/quoteExit/solvePrice/verifyCurrent五项候选公开语义；Strategy消费完整share Q/C/原冻结B/全量q及实际适用费用/来源/修订，Trading独立最终精确保护。复用BUY原上下文/Decision/Candidate及owner事实，不建第二成本计算器/费用账本/止盈服务。P_s=q×p−u_s−V_s−C、P=min全部可信可达情景，须覆盖合法混合、量化及有限费用上界，缺证UNKNOWN；基础资产买费净Q、BNB买费历史价值入完整C，cashCost/实际已实现收益/NAV独立，尾量及成本保留，不为退出缩C/量/拆单。公共BNB原币只扣一次、历史价不重估、预计卖费用合法当前价，不虚扣USDT/自动补币/硬预占；BNB不足不一概拒普通路径，模型外费用照实保存及依赖保护，模拟只固定基础资产/USDT费用。金额T/A/F/D按C/B、收益率T/A/F按规范化比例×C，r直接作用USDT H；原B不变，可信C>0及适用B>0，无损ExactRatio和decimal-r01适用投影、最终精确复核，不经显示舍入。S06复用L换算而不套T/F门槛。

[价格证据](_draft/strategy/TAKE-PROFIT.md#profit-price-input)：REAL正式P/H用合法当前真实成交（<3s及尾部等实际证明），执行用独立有效bid，盘口时效D待验不套成交3s/BNB5s/正式间隔；预计BNB费当前<5s，真实历史fee用原业务时点合法≤60s及覆盖；模拟此前合法已知完成1s参考，不取真实盘口或未来目标秒。依赖按实际用途，不强取无关W/BNB/价；H观察资格与新单执行资格分别核，若P必要经济/观察缺证则不推进；独立bid不明本身不自动否定合法观察。FIXED只T>0、P≥T_eff、无独立F/激活/H/锁存/提前挂单，不静默改旧历史双参数语义。TRAILING A/F同单位0<F<A，D/r互斥，合法P≥A_eff激活H=P，已激活仅合法提高；金额line=max(H−D_eff,F_eff)，比例line=max(H×(1−r),F_eff)，已激活且F_eff≤P≤line为退出收益条件。先合法推进H再求回吐，P低于A不取消激活；未激活不造H，未知不猜0。实际FIXED保护目标T_eff、TRAILING保护目标F_eff（非A或line），共同[价格保护](_draft/strategy/TAKE-PROFIT.md#execution-protection)由Portfolio原solvePrice求最低有证合法tick价、Trading与有效bid/模拟合法参考取高向上tick、最终逐情景精确核全量；不能证合法最低价/全量及实际保护则受限，不近似降低门槛或假设单调。R05固定S/止损优先/接管及人工各自许可不混用。原AUTO_EXIT LIMIT GTC、原Candidate/T-ACCEPT/Claim/发送H及固定量价、到期/当前性/未知责任保持；未结partial不逐Fill定价，已生效单不因行情、切版、目标提高、重启自动撤改，可靠更正确证原保护失效才独立准确撤核，UNKNOWN非确证、无自动补挂；P03实际原保护对应关系及求解未完成。

[继承H状态边界](_draft/strategy/TAKE-PROFIT.md#tracking-boundary)：RUN关卖/双关仍合法激活及推进、禁新单；暂停/恢复门/无合法观察不推进；人工logicalBuy锁及卖T-ACCEPT占用独立冻结，全部解除且兼容可证才继续，经济/NAV/原订单独立。原追踪阶段/实际峰值/激活和必要证据保留；同一合法basis直接接续，原共同比/正仿射转换全部必要观察及精度可证才做一次，不逐partial转换、不从当前P重置或补停机峰值、不恢复完整P/H历史。实际完整状态/兼容转换留ST-40/41，P03实际数学证明与进一步轻量化专项仍待讨论。APPLICATION合法改绑及S02 A-01 NO_CHANGE、CONTROL及S03固定计划不改。ProfitInput/Decision及next为内部设计投影，先旧后新、真实一EXIT/份额、完整原子正式轮S07主定义；Candidate不预占，必要状态/进度/关键依据同提交，未证不发布/供后轮；R07普通不存完整副本、Candidate轮全实际依据。GET/SSE只读，不另建状态机或历史。

静态自检PASS_WITH_NOTES：2个功能/22项用例（10/12）、13张表、14锚点、45个不同直接链接/引用定义、15个实际外部文件目标已核；[原8条止盈验收映射](_draft/strategy/TAKE-PROFIT.md#verification)中前6条算法/经济内容已落实，第7/8条H状态及转换部分保S05-2；原应用/控制/止损/正式轮联合责任保留。48项代表性静态精确算术/逻辑夹具通过（净Q/BNB及情景缺证/尾量/真实成本结转、T/C/B及百分比/显示边界、合法激活H及回吐、部分basis及r、关卖观察/冻结/缺证、tick取高及条件转换算术）。算例序列明确前候选未T-ACCEPT，不绕真实冻结；条件转换算术不证明实际共同映射。所有功能验收NOT_EXECUTED，无真实Java/PG/行情/费用/订单测试。保Human接受的三项编制注意事项：①完整经济/预计/实际盈利区别及共用求解；②H观察、卖出许可、独立冻结和兼容分别表达；③不恢复全历史/复杂证明平台，P03实际转换及原保护对应关系和进一步轻量化未关闭。原R01～R10全部适用技术待验、R07/R09/R08 NOTE-01～04、S02/S03 A-01及S03/S04原三项注意事项、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及S06/S07/S08/P03/P04责任保留；实际精度/费用/报价/经济闭包/原状态并发及未知/资源等仍待工程证据。未整体收口、独立审核或Human整体验收。

### S05-2 编制收口、自检及可信H合同

Human已认可S05-1编制、自检PASS_WITH_NOTES及远端同步，明确授权第二组与S05整体收口。保持同一[TAKE-PROFIT.md](_draft/strategy/TAKE-PROFIT.md)，前批算法/API四段代码块及22项验收行逐字保留；原经济/精度/价格保护与算法不改，只调整必要目录/完成状态及7处原正文交叉引用。完成[ST-40](_draft/strategy/TAKE-PROFIT.md#st-40)及[ST-41](_draft/strategy/TAKE-PROFIT.md#st-41)，4/4功能、累计45项用例。无新增A/B决议，不新增R11、HTTP、H重置入口、数据库表或独立服务。

[最小可信追踪状态](_draft/strategy/TAKE-PROFIT.md#tracking-state)复用strategy_share_state：真实scope/symbol/share/绑定、trackingEpoch/activated/peakH及完整exact/适用投影和basis、实际原激活/峰值观察、独立冻结/状态原因、转换依据及唯一回执、原revision/必要最近观察与中断证据。FIXED无当前H/epoch；未激活无H、缺证不猜未激活或填0；H为USDT净利润峰值，非收益率/价格/发送H/H_nav。阶段存在与激活分开，原买入快照固定，晚到新份额在原已追踪或已开始卖出时独立，不继承H、不重计容量/首次成交；不人为拆合份额。仅同阶段合法正式观察按ST-39先激活/提高H再计算回吐，不重复计算；相等不伪造新峰值时间，真实必要并列/精度依据保留；P下降不取消激活，不补停机/轮间峰值。C类内部调用及状态投影不新增权威。S03固定评估计划、R07历史精简和实际完整轮保持。

[冻结及恢复](_draft/strategy/TAKE-PROFIT.md#freeze-recovery)：卖出T-ACCEPT可靠占用即冻结整受影响share、不等订单号；未接纳Candidate不冻结；人工logicalBuy锁（现有/后续份额）与占用、经济/历史H不兼容、必要输入缺证等实际原因独立，分别解除且兼容可证才继续；关卖/双关不冻结合格观察，独立bid/发送资格缺证不自动否定可证P，必要P/观察缺证不推进。PAUSED、断线、重启门、终止按原控制及真实历史钟，不补轮/复活旧候选。实际原锁/占用/待交影响先成立即限制依赖，不能等异步状态/UI；旧计算最终核真实owner修订，原轮先成立保原事实，后续保护阻新路径，P03落实跨owner真实事务及无空窗，不反向依赖私表。未结partial/fee继续经济/NAV/原责任，保冻结H/basis不逐Fill转换；原可靠结束、实际余量及经济核清后才核同basis/一次转换，实际全退出结束，人工锁仍独立。R05止损不借接管推进H、不与止盈重叠。原普通轮必要状态及进度同提交、Candidate轮完整实际依据，关键行为和必要旧H证据保留；普通峰值/重复UNKNOWN不建永久事件/曲线，缓存淘汰不丢必要真实证据，旧普通记录已删不证明更正无影响。原GET/SSE只读、未知原身份新RC及实际封闭，S07主定义完整轮事务。

[兼容算法](_draft/strategy/TAKE-PROFIT.md#compatibility-algorithm)组织为直接接续/有证一次转换/未证受限三路径：原实际语义/basis及状态可信且未实变或有证兼容则保阶段及激活/H；实际经济变化仅全部相关原合法观察共同P_new=a×P_old+b(a>0)、原激活语义、实际观察及精度投影均可证才H_new=a×H_old+b。仅成本比/单点峰值/当前P不足，二次舍入不等于一次投影，旧投影并列缺exact而无法证明新峰值唯一则受限；不机械缩放、强制清零或自动重新追踪，不把正仿射条件缩成两个例子的白名单。有证真实同比C400/H16→C200/H8、固定成本差额1003→1005/H20→18（仅真实余量分配成本差额），若旧16/15→新8/9则共同正映射不成立。普通行情/BNB估值在原兼容定义下为新观察输入，不按每价转换；实际经济/历史更正按影响判断。转换后的H仍关联原实际观察及转换依据，不造新峰值观察；实际可用证明、转换频率及进一步轻量化留P03专项讨论，不建通用证明平台/完整P历史。R07 NOTE-01真实可用性取舍保留。

[改绑边界](_draft/strategy/TAKE-PROFIT.md#transition-boundaries)、[转换回执](_draft/strategy/TAKE-PROFIT.md#conversion-receipt)继承APPLICATION准确合法选择/已START暂停及原轮封闭、预览/确认、原事实/订单闭包，真实FIXED→TRAILING新阶段未激活无H，兼容TRAILING→TRAILING保原激活/H及必要转换，改A不取消激活，F/D/r改变可即时退出须提示；不兼容选中整体拒/重预览，TRAILING→FIXED合法结束保历史，其他依据可信可受控固定/人工或独立止损路径。源保存/删源、S02 A-01 NO_CHANGE、未选不改，锁中改绑不清锁。一次转换以原轮/应用operation或实际经济变化身份、share/epoch、实际前态/旧新basis与修订、冻结边界及原证明核唯一内容；门外准备、共同全序最终核，原状态/必要事件/回执同所属原事务，经济事实独立不丢。可靠同键查回原结果、异内容冲突、后来真实新变化按新前态；未知查原排他新READ COMMITTED及封迟到，不据数值相同/查无猜已转或重套a/b，不先发布H_new。只复用strategy_share_state.conversion_basis、key_event、原轮进度/应用回执；不新增转换表/原操作查询。转换成功不自动恢复或修改原订单/保护；真实旧单保护对应及安全撤核仍Trading/P03。

静态整体自检PASS_WITH_NOTES：[覆盖映射](_draft/strategy/TAKE-PROFIT.md#coverage-map)原止盈8条全部映射、应用6/控制3/止损5/正式轮5条按S05适用部分承接（各原完整联合验收保持）；[交叉收口](_draft/strategy/TAKE-PROFIT.md#s05-closure)核CONFIG/APPLICATION/CONTROL/BUY、Market及R03/R05/R06/R07/R08/R09/R10与固定批准V3经济/Trading适用规则，无需改变原合同。4功能、45项用例（原22逐字保留、新增11/12）、24张表、26个锚点、60个不同直接链接/引用定义、15个实际外部文件目标已核；52项静态精确算术/逻辑夹具通过（13项映射/成本/原B、3项34位舍入/并列、6项追踪序列、16种观察冻结/方向组合、7项恢复及激活边界、7项原转换回执逻辑）。这些不是实际经济证明或事务测试；全部功能验收NOT_EXECUTED。Human接受三项编制注意事项及全部原R01～R10适用技术待验、R07/R08/R09 NOTE-01～04、S02/S03 A-01及S03/S04原三项注意事项、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、S06/S07/S08/P03/P04原责任全保留，特别保真实H转换及精度/原激活证明、原保护对应关系、实际来源/费用/盘口/经济闭包、原锁/事实待交无空窗及PG并发/故障/资源实测。无新增A/B阻断；H进一步简化仍待P03，不提前改变规则。未独立审核、Human整体设计验收或正式迁移。

### S06-1 部分编制、自检及固定计划/有效触发合同

Human已认可S05整体收口及S06前置核查PASS_WITH_NOTES、三项非阻断编制注意事项与两组安排；R05已确认H01固定价格优先/H02按明确失效边界保留，不重新选择产品规则、不新增R11。S06-1 ST-42～44、S06-2 ST-45及整体收口维护同一[STOP-LOSS.md](_draft/strategy/STOP-LOSS.md)，本次仅第一组。完成[ST-42](_draft/strategy/STOP-LOSS.md#st-42)、[ST-43](_draft/strategy/STOP-LOSS.md#st-43)、[ST-44](_draft/strategy/STOP-LOSS.md#st-44)，29项验收、0新增HTTP。ST-45仅必要前置依赖/接口边界，不编取消流程，不预建空章节；S06未整体收口。

[共用经济及行情](_draft/strategy/STOP-LOSS.md#economic-input)复用TAKE-PROFIT原完整经济/P及五项PortfolioDecisionInput、实际份额和真实W（当前share自身买入来源的毛成交量加权均价，非logicalBuy全部成交、委托价或含费成本均价）。原B冻结、完整剩余C及Q、全部合法step量q，尾量及成本保留，金额L=原loss×C/B、百分比一次除100×C；原参数默认关闭、启用正值、百分比0<loss<100。完整P=min全部适用可靠收费情景(q×p−u−V−C)，原双成本、BNB历史费/当前估值及支付、费用量化与来源闭包保持，不另建亏损账本或费用服务；真实亏损仅回实际本金，不从留存盈利补足。REAL新触发R为合法真实当前成交（<3s及原尾部/覆盖等证明），模拟用此前合法已知完成1s参考及各自固定/实际时钟；图表high/low、承接价、未来或补历史不是新观察。执行不套止盈bid取高/盈利T/F；实际必要动态filters、费用、账户/资源/权限及时效仍核，不新增盘口TTL。R05仅替代固定V3原不支持自动亏损止损及对应定价限制，其他经济、Trading/模拟适用合同保持。

[计划算法](_draft/strategy/STOP-LOSS.md#plan-algorithm)在首次具备可靠输入的合法正式轮按真实B/C/Q/q/W/配置/费用/精度及原状态求最低tick价S，P(S)≥−L且0<S<W、0<L<C，精确复核；先经济/价格精度最低价、再其他静态filters，不为minNotional抬S，不缩量/C/拆单或扩大亏损；不能证最小性/合法全量则受限，P03验证真实求解及精度、费用量化/非单调情景。已有适用计划保固定S和实际建立证明；原身份/适用性或原闭包未证先限制，不当作缺失计划重算。原历史证明的即时年龄不被后轮时间重新解释，当前新动作独立核必要证据。[H01生命周期](_draft/strategy/STOP-LOSS.md#plan-lifecycle)：普通价格/BNB或已覆盖收费变化不重算S、不单凭当前P(S)<−L阻原价；实际费用来源/支付及共同保护不能绕过。真实数量/成本/费用归属/来源/规则/绑定实变按实际影响失效重核，新合法计划；不逐Fill改原请求量价。原止盈零成交可靠撤清且basis/授权不变保S和有效触发，实变按新余basis重建并新判断、全退出结束；未知保责任。已生效旧单仅有证原保护失效沿独立安全撤核，非普通波动、正常partial或UNKNOWN；真实保护对应关系P03，H转换进一步简化专项仍保留。

[正式触发](_draft/strategy/STOP-LOSS.md#trigger-algorithm)在原统一正式轮按R≤S且R<W，等值/跳空均可，无穿越、反向信号或H激活要求；首次计划轮原旧份额可同时触发、不卖当轮新仓、不补漏轮。RUN关卖/双关可合法观察但不登记可执行新触发，暂停无新轮，锁/恢复门限制；独立H缺证或买入信号缺证不连带可信止损，原卖占用可观察完整basis但不推进冻结H或再次预占。有效止损优先于同份额新止盈，每EXIT一Candidate；实际新触发、当前候选、订单资格分别核。[固定执行](_draft/strategy/STOP-LOSS.md#fixed-execution)全量q LIMIT GTC以原S，不追价、不套T/F或bid取高；可能长期无法成交，L非最大亏损保证。模拟建单后合法完成1s close≥S且保护齐按S成交、原全成/零成，不用触发秒/未来/high/low或补停机秒；P04负责实际时序。原止盈接管仅同share准确自动止盈责任且先证替换可行，未知核原身份，不重叠占用/不cancelReplace，详细ST-45另编；人工/外部/其他份额/已有止损及原买不属接管。

[H02有效边界](_draft/strategy/STOP-LOSS.md#trigger-validity)：普通行情跌/升、关买、Candidate到期、等待原止盈撤核、临时执行限制及H01普通估值均按原适用性保触发；缺证限制新动作、不猜有效true，原观察自然到期不消灭历史真实触发，不再要求R≤S/R<W才能继续原有效决定。暂停/关卖、相关人工锁、真实sellSnapshot变化、实质basis/plan变化、REAL/Shadow全程序重启、周期结束封旧新资格，可靠止损订单建立/拒绝/结束转原责任或结束原触发；BT可信历史接续不套实时重启。原触发/原责任状态未知不当作无有效触发建立新记录，实际历史更正按原证据影响核，不补造历史。关买可能令旧Candidate代次过时但不单独失效触发；新合法正式轮/current Candidate才可新接纳，REAL/Shadow最迟下一计划点前有效，漏轮不延长，BT历史钟。同一原触发保实际triggerId/原R和计划，不重复记录；区分普通Candidate暂拒与原订单可靠拒绝，原失败原因及有界预算重核后才新判断。已接纳/可能发送/取消未知查原身份，确证未交接且封迟到才释放确定未用，不换键、不重领Claim/Permit。失效先成立阻新发送，已越发送H继续原事实；旧触发失效不倒推未发/自动撤单，人工仅撤止损未关卖/锁时新轮仍可能触发，页面明确提示。

[最小状态](_draft/strategy/STOP-LOSS.md#stop-state)复用strategy_share_state原planId/revision/S/L/basis/triggerId/roundRef/basis/stateReason；关键事件及原Candidate引用保必要真实依据，不增计划/触发/接管表、服务、独立线程、手工触发或编辑S/重置入口。计划、有效触发、候选当前性、原请求及实际订单事实分别核。[可靠事务](_draft/strategy/STOP-LOSS.md#round-commit)按原共同全序门外准备、最终核真实状态/影响头，原轮plan/trigger/H/必要状态/进度及Candidate同可靠提交；实际控制/应用失效同所属命令/回执，实际原责任保护先生效不得等异步通知；原COMMIT未知查原身份、新RC及封迟到，不先发布/换键。无Candidate的触发关键事件也保实际R及原计划/授权，Candidate轮完整依据，普通不存全轨迹；GET/SSE只读原真实状态，不补算/触发/发单。S07主定义完整原轮，P03/P04验证实际原事实/订单/事务及来源，S08展示/历史。

静态自检PASS_WITH_NOTES：[验收映射](_draft/strategy/STOP-LOSS.md#verification)原5条止损场景中计划/触发/H01/H02及适用事务/查询完成编制映射，第4条实际接管流程留ST-45；3功能/29项用例（9/9/11）、14张表、15锚点、40个不同直接链接及引用定义、16个实际外部文件目标已核。58项代表性静态算术/规则夹具通过（完整L/S、tick/尾量/费用边界、真实触发比较、计划缺证分支、H02事件分类、原触发准入及模拟限价条件）；静态规则核对不等实际状态机、订单、来源或事务测试。全部验收NOT_EXECUTED。保三项已接受编制注意事项：①固定S与真实basis变化，零成交可靠撤清不任意重算；②触发/候选/请求及订单责任分离；③复用原订单取消能力、不建第二接管状态机，ST-45及P03/P04实际替换/闭包待验。原R05全部技术待验、R01～R10、S02/S03 A-01、S03/S04/S05原注意事项、R07/R08/R09 NOTE-01～04、P03 H进一步简化、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及S07/S08/P03/P04原责任完整保持。尚未整体收口、独立审核、Human整体设计验收或正式迁移。

### S06-2 编制收口、自检及原止盈责任接管

Human已认可S06-1编制、自检PASS_WITH_NOTES及远端同步，本次仅授权第二组及S06整体收口。同一[STOP-LOSS.md](_draft/strategy/STOP-LOSS.md) 完成[ST-45](_draft/strategy/STOP-LOSS.md#st-45)，保前批三段算法代码块及29项验收行逐字一致，仅调整必要完成状态/目录及2处原正文交叉引用。4/4功能、累计46项验收（新增17项），0新增HTTP。R05/H01/H02原规则不改，无新增A/B决议、不增R11、接管任务/状态机/表/服务或第二资产预占。

[条件性替换可行性](_draft/strategy/STOP-LOSS.md#takeover-feasibility)：准确同scope/symbol/share的QSP FIXED/TRAILING原责任，核真实来源/发送知识、实际原量价、占用及成交/费用/经济/影响头。仅按目前可信事实、假设该原责任依法可靠解除且其他依据不变，核固定S、全部合法q的替换条件；仅同原责任locked/reservation可证并集的可解除范围，不当已释放、不借他笔或未来可能成交量、不提前新预占。free0且同一原占用/locked10不双计20，其他真实保护均可证方可建议；minNotional不合格/缺必要费用、支付、身份、动态filters或真实依据时不盲撤，不抬S/缩量/套T/F或bid取高、不单凭H01普通估值超L否决。实际未来撤中成交不要求预知，按后续真实闭包处理。复用原Candidate.basis及原RoundEconomicBasis/公开真实事实，无新权威DTO/服务，P03落实实际接口、求解及来源证明。

[原责任分支](_draft/strategy/STOP-LOSS.md#takeover-flow)：仅未接纳原止盈候选按同份额止损优先及当前性，不虚构原订单；已接纳但有证未越发送H（模拟未建单）先封全部迟到路径、终结原请求及确定未用占用，不做不必要交易所取消；可能已发/原结局未知查原身份、不因查无/超时/空单或Claim存在猜未发；有效同share自动止盈（含partial）按现有条件准确单张撤核。人工、外部、他份额、已有止损/原买单不属接管；原取消已登记或未知先核，不借新轮/另一授权重复取消。新接管登记核当前有效Candidate及原trigger/plan/授权和替换可行性；原已可靠登记CancelOperation独立按实际取消条件/当前授权复核，不机械套新卖出Candidate TTL，不延长旧候选或借新轮重获原Permit。原取消与后续新止损各自稳定原操作，不能同时接纳新卖出request或重复预占。

[单张撤核](_draft/strategy/STOP-LOSS.md#takeover-cancel) 复用Trading CancelOperation/OriginalRequest/DispatchClaim及原唯一出口、Portfolio原reservation，按SYSTEM真实资源全序，门外准备，最终核准确目标、当前自动卖/锁/恢复/触发/可行性依赖及客观禁写。N1一次原Claim/Permit/H，不重领、换键/重签或自动重发；控制先失效阻未越H新取消，H先发生查原责任，后续取消成功不复活旧触发。原COMMIT未知同排他等待、新RC及封迟到；取消未知保原责任、占用，不重复撤或替代卖。明确拒绝不等于原订单结束，只有前次结局核清、真实当前目标/授权及有界预算支持新合法动作才新登记，不能无界重试。本人单张取消、原保护确证失效安全撤核、R05接管三类授权独立、复用同一原取消能力，不互借授权、不恢复STOP/ONLY_NEW/批撤/cancelReplace。独立安全撤核不套新自动卖控制，但客观禁写仍适用，UNKNOWN/普通超L或接管失败不证保护失效。

[可靠收尾](_draft/strategy/STOP-LOSS.md#takeover-closure)：撤中真实Fill/费/更正照原T-PAGE/T-MERGE/T-ECON及N2/N3应用，原取消结局/订单终态与实际成交/费用、经济回执、来源覆盖及剩余责任分开，必要待交影响立即阻旧投影放行；原准确修订已证应用不因运输ACK在途无条件冻结，旧ACK不清新pending。仅确证不再承担责任部分可靠解除占用，不虚构回款/释放仍有尾量或持仓的容量。全部真实退出则结束；零成交且basis/授权仍适用保原S/trigger，不重算或再要求跌破；实际partial/经济实变使原触发失效，按新真实余量/C/原B及W重建并新合法R判断；H02控制等已失效不得因取消成功复活；任何原闭包未知禁止替代单。全部后续新止损均经新合法正式轮及当前Candidate独立接纳。H冻结不阻原经济/NAV，未结束不逐Fill转换；结束按S05原兼容、一次转换或受限，其他锁保留；无关H缺证不阻独立可信止损。模拟原取消/合法观察按实际顺序裁决、观察先成保真实事实、取消先行封余；可靠新建单后才后续合法1s按S撮合，不取REAL门/私有能力、补停机秒或重复历史事实。REAL结束旧责任按原遗留交接，不继承旧授权。

[数据与页面](_draft/strategy/STOP-LOSS.md#takeover-storage)：Strategy原份额/计划/触发、原Candidate及必要关键证据；Trading原取消/请求/事实/发送知识，Portfolio唯一原预占/经济。等待撤核、待核及替换受限由原真实事实组合展示，不新增接管状态权威/任务表或轮询重试平台。原轮必要状态及完整Candidate证据同提交，取消与后续新卖不是跨网络原子事务；GET/SSE不触发/发撤，S08按真实订单原因与事实显示，P03/P04实际原责任和事务验证继续。

静态整体自检PASS_WITH_NOTES：[覆盖映射](_draft/strategy/STOP-LOSS.md#coverage-map) 原止损5条全部映射；应用6、控制3、止盈8、正式轮5条为S06适用覆盖，原完整联合验收仍保留。[交叉收口](_draft/strategy/STOP-LOSS.md#s06-closure)核CONFIG/APPLICATION/CONTROL/BUY/TAKE-PROFIT/Market/SYSTEM/DATABASE、R03/R05/R07/R08/R09/R10及固定V3适用规则；无新增A/B阻断。4功能/46项用例（原29逐字保留、新增17）、22张表、23锚点、51个不同直接链接及引用定义、16个实际外部文件目标已核。65项静态逻辑/算术夹具通过：条件量/成本及固定价10项、责任分支16、取消登记3、发送保护8、控制先后2、闭包8、后续处理5、独立授权7、模拟先后3、原键防重3。全部功能验收NOT_EXECUTED，静态夹具非真实N1、SQL、账户、行情、费用、取消或模拟测试。保Human接受三项非阻断编制注意事项、R05全部技术待验、R01～R10、S02/S03 A-01、S03/S04/S05原注意事项、R07/R08/R09 NOTE-01～04、P03 H进一步简化、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及S07/S08/P03/P04原责任。真实替换可行性、原事实及占用闭包、真实取消发送/来源/锁序/并发/故障、精确S及费用、原单保护对应、资源及实际模拟均待验。未独立审核、Human整体设计验收或正式迁移。

### S07-1 部分编制、自检及调度/固定输入合同

Human已认可S06整体收口及S07前置核查PASS_WITH_NOTES、三项非阻断编制注意事项与三组安排；继承S03 A-01、R03/R04/R05/R06/R07/R08/R09/R10，不新增R11。S07-1 ST-46～47、S07-2 ST-48～49、S07-3 ST-50～51及整体收口，维护同一[EVALUATION.md](_draft/strategy/EVALUATION.md)。本次仅第一组获授权，完成[ST-46](_draft/strategy/EVALUATION.md#st-46)及[ST-47](_draft/strategy/EVALUATION.md#st-47)，28项验收（12/16）、0个新增HTTP。保原StrategyEvaluationApi六项能力，未编ST-48～51完整执行/原子写/查询复核/未知恢复，不建空章节或第二状态权威。

[计划字段](_draft/strategy/EVALUATION.md#schedule-contract)及[固定锚](_draft/strategy/EVALUATION.md#schedule-anchor)：REAL初始化固定正interval默认15s，待START无实际锚时UNESTABLISHED；采用本轮前置审核获认可C类方向，首次合法START原可靠业务事务中以实际有证START业务时点为锚基础，准确anchor/revision与START效果及回执可靠一致，不用后来ACK、查询或恢复时刻；P03原初始化/START实际事务待验。Shadow初始化原固定anchor/interval、BT任务确认公共固定计划与各独立子运行原条件保持，P04负责；不把间隔放入StrategyConfig/快照。精确UTC微秒、秒转微秒不截断、正值/溢出及实际支持范围核，旧缺证不补默认；不改已固定计划或为错峰强制墙钟相位。scheduledAt与evaluationAt/knownThrough/capturedAt、LIVE发布边界及提交时刻分别表达，不倒填或伪造旧时点。原RoundKey=(scope,scheduleRevision,scheduledAt)，另核symbol、executionEpoch/controlGeneration/applicationRevision及实际前态；重复原成功键不重算，不能靠新ID/计划修订或重启绕原身份。

[调度](_draft/strategy/EVALUATION.md#schedule-dispatch)：共享有界调度/各scope实际资格，允许不同scope独立门外计算、同scope不重叠；固定网格A+nI，正常唤醒偏迟只在当前点仍可首次合法准入时用实际时点，不补已过窗口或因前轮占用/暂停/恢复门等已错过的点，即使解除时仍在该窗口也不回补。例00轮跨15点且未闭合，15点不在16秒补做，原结局核清/封闭后30点可依资格继续。Candidate最迟scheduledAt+I前有效，等于到期，漏点/实际完成及ACK晚到不延长；过期计算不取得新提交/发布资格，不移用新点，实际原轮合法可靠成立则保历史，结局未证查原身份。BT全程序唯一历史推进槽，按固定历史点/秒及原检查点完整推进，墙钟慢或资源等待不跳；确证未生效且旧尝试封闭才原历史键重算，已成功续后序，未知保槽而非冻结无关实时。RUN双关仍合法观察及必要状态，暂停/恢复/控制原合同保持；关买不单独失效H02，REAL/Shadow重启逐运行本人恢复、旧未接纳候选/未完自动触发失去新资格，不补停机轮/H/止损/Shadow成交；实际REAL迟到Fill/fee及原独立保护继续。复用strategy_runtime原头、pending_round/trusted_progress/closed_boundary及执行代次；内存占位非跨重启权威，不建每点job、PREPARED/ABORTED普通记录、每币种池或补轮队列。S07-2/3实际原子性、原排他及封闭证据主定义；R06/R10总资源及实时必要业务优先，不故意跳BT点、降精度或缩合法范围。真实支持范围/错峰/容量/延迟为S03-A01-NOTE-01～03及工程待验。

[RoundInput](_draft/strategy/EVALUATION.md#round-input)复用原CalculationContext、PortfolioDecisionInput.readRoundBasis/DecisionDemand、OpportunityFacts及S04～06已有DTO，准确固定原轮/控制/前态、实际旧share全集、唯一BUY_SLOT、各自sell及当前buy固定快照（BT固定内容无应用快照）、Market实际值/范围/用途/可知与修订、完整经济及原必要事实/影响、轮初可信可周转本金；不造第二经济/行情快照服务。[经济前序](_draft/strategy/EVALUATION.md#economic-frontier)：REAL实际可靠发布既成事实及必要经济，模拟先合法旧订单观察和已成经济再固定；Strategy不查Trading/Account私表，原公开能力分次读取必须同一有证对象/经济截面及真实修订，不用后页拼旧头。固定前已核分类/保护的回款按原规则可用，固定后回款不增加当轮买资格（后续真实事实照实归原owner，不冻结事实），不借Account free/利润/公共BNB补本金。T-PAGE/T-MERGE/T-ECON真实待交影响使旧投影资格失效，准确修订已证应用不因运输ACK在途一概冻结，旧ACK不清新pending；实际P03纵向链、收费/真实归属/替换可行性及P04模拟时序待验。[完整对象](_draft/strategy/EVALUATION.md#subject-set)：原旧share按有证归属/完整集合，锁定/占用等应评估对象不因free或方向移除，已证空仍有BUY_SLOT，固定后新份额不插入本轮。局部已知对象必要费用/H/指标缺证保真实限制及独立可信路径；集合/归属/整体身份未知不造伪完整轮。可信前态核原算法/格式/StateKey/绑定/版本及修订，缺证非初始空态，不静默换算法/清H/重算S。

[Market固定](_draft/strategy/EVALUATION.md#market-freeze)：按实际启用/旧仓及保护收集必要字段、位置、连续状态及范围，兼容不可变值/同轮等价计算共享而各节点权重/可变状态独立。REAL/Shadow原合法起点，BT固定正式区间及非整桶限制，不额外预热、不用30天/1000根展示缓存扩大或缩N/k；显式prepare/需求与只读freeze/read分离。LIVE首次合法freeze/readPrice返回同一LiveCutoff(evaluationAt,knownThrough,capturedAt,inputEpoch,acceptedSeq)，后续全部必要价格/BNB同轮原截取，不用源时间早但后发布/未来/另一epoch内容补旧；取不到原版本真实缺证。HISTORY由Backtest owner供准确固定dataset/正文/块及覆盖，已完成合法1s，HISTORICAL_AVAILABLE_AT_CLOSE不造LIVE序；Shadow实际处理栅栏，不补旧秒。FORMING/CLOSED_OFFSET准确网格及连续前态，零成交/承接与缺根/新执行价区分，按需真实R<3s、独立ask/bid政策待验、BNB预计费<5s及历史原目标≤60s/覆盖、模拟此前合法完成1s用途，H01不为重价强取bid。固定页核原需求/范围/游标/内容及覆盖，有界资源，CONTENT_GONE不换新补旧。

[输入当前性](_draft/strategy/EVALUATION.md#input-currentness)：原RoundInput不变，新头只核实际适用性，不能回填旧值；合法无关变化不一概否定全轮，必要头/时效/质量/经济/对象/前态或真实影响缺证不得沿旧资格提交。ST-49按原SYSTEM全序短门最终核必要预备头，不联网/文件/分页/大计算，资源变化退出重取；REAL共同门，模拟自身scope且不取真实门。R07保必要状态/关键证据/可信进度，有Candidate保存完整实际共用输入一份多引用，普通无完整副本；原实际值/版本/依据不得只留hash或缓存，可靠保存或可靠封闭且无未清依赖才releaseFixed，未知不提前丢必要证据、不释放他消费者。无永久freeze/ACK账本，读接口不触发正式轮、取数或恢复。

批次自检PASS_WITH_NOTES：[验收映射](_draft/strategy/EVALUATION.md#verification)原正式轮5条实际适用部分已映射，ST-48～51保完整原子事务/候选/未知联合验收；2功能/28项验收（12/16）、10张表、14锚点、43个不同直接链接及引用定义、20个实际外部文件目标核路径/锚点。59项静态算术/规则夹具通过：7项interval换算/表示、5项固定网格、3项到期、11项LIVE准入/漏点、5项BT推进、6项完整对象、2项轮初本金、5项固定截取、4项事实应用/待交、7项年龄、4项引用释放。静态夹具非真实调度、PG、行情、账户、交易/模拟或工程测试，所有功能验收NOT_EXECUTED。保Human接受三项编制注意事项：①真实时间/调度、可知/原时效与迟到；②完整对象及局部UNKNOWN和整体缺证区分、必要状态/候选原子提交且不为精简减计算；③最小可靠恢复、原运行头/未决/可信封闭不冒称全历史成功及实际跨owner影响/旧执行者封闭待验。原R01～R10、S02/S03 A-01、S03-A01-NOTE-01～03、S04/S05/S06原注意事项、R07/R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化及S07/S08/P03/P04原责任保持。S07尚未整体收口、独立审核或Human整体设计验收。

### S07-2 部分编制、自检及完整正式轮/原子提交合同

Human已认可S07-1编制、自检PASS_WITH_NOTES及远端同步，明确仅授权第二组。保持同一[EVALUATION.md](_draft/strategy/EVALUATION.md)，完成[ST-48](_draft/strategy/EVALUATION.md#st-48)、[ST-49](_draft/strategy/EVALUATION.md#st-49)。原28项验收及调度算法代码块逐字保留，前批原正文仅4处必要交叉引用调整；新增31项用例（15/16）、累计4功能/59项。无新增A/B决议，不新增R11、HTTP、数据库表、独立正式轮状态机/任务、工作流平台或第二经济/订单权威。ST-50～51原候选查询/复核及原轮完整未知恢复仍未编制，S07未整体收口。

[完整结果](_draft/strategy/EVALUATION.md#round-result)与[统一执行](_draft/strategy/EVALUATION.md#round-flow)：复用原唯一后端StrategyEvaluationApi.evaluate、RoundTrigger/RoundInput、原Decision（BUY/EXIT/HOLD/SKIP/UNKNOWN）、CandidateView、RoundOutcome及原六项后端能力。C类临时RoundCalculation组织完整实际输入、全部真实Decision、必要相容next、实际keyEvents/proposedCandidates及依赖，不持久化完整attempt。真实原准入/原键查证、既成事实及必要经济前序（模拟先合法旧观察/经济）、固定实际集合/各自快照、门外先全部旧EXIT后唯一BUY_SLOT、合并及最终短事务。旧份额可稳定shareId遍历，不引入跨份额分配优先或资金循环；本轮固定后回款不增加买资格，本轮新仓不纳入退出集合。P03/P04原事实/经济/模拟检查点独立，Strategy事务失败不回滚已成真实经济或重做旧观察。

[退出编排](_draft/strategy/EVALUATION.md#exit-orchestration)使用各share自身原卖出依据、完整经济及真实责任，复用S05 FIXED/TRAILING、H激活/推进/冻结/兼容及S06计划/触发/H01/H02/接管。FIXED不造H，TRAILING合法观察先推进再判回吐，关卖不冻结合格观察，原卖占用/人工锁不推进；有证转换仍只一次。独立止损优先决定同份额新候选，不能因此跳原合法H观察、必要状态或真实依据；每EXIT至多一候选，合法有效止损但替换不明保trigger及原责任，不绕优先发重叠止盈。仅准确同share原自动止盈且有证替换可行时STOP_LOSS附接管依据，不造CANCEL候选、预占或先撤单；真实接纳/取消/发送由Trading。仅H缺证或无关买入UNKNOWN不连带阻可信止损；无关止损特有缺证不一概阻可信止盈，但实际优先/原责任未知不能猜无。H02跨轮触发与原Candidate期限独立，关卖不登记新有效触发。原各算法/经济/执行规则不重写。

[买入及状态合并](_draft/strategy/EVALUATION.md#buy-orchestration)仅一BUY_SLOT，按实际启用五组件、两层组及六机会、共同保护，精确复用原StateKey及固定输入，独立itemId/权重/位置保持；真实OR/WEIGHTED可证真且其他叶UNKNOWN不等必要保护全部通过，空机会不解除保护。关买仅限制新买而不跳实际必要正式观察/状态，停用节点不取独有依赖；足额原B及可信轮初本金、最多一新logicalBuy、不借本轮回款、不缩B/预占。门外合并相容next：指标准确StateKey/原revision及连续序列，保有证最远完成态、形成临时值/历史偏移不污染，不最后写赢；同share以同原revision合并H与止损字段，防整行旧副本覆盖/重复原转换或触发，绑定归原owner；事件按原效果/原轮/修订防重。已知合法局部缺证/类型化CALCULATION_ERROR保实际Decision及原因，独立可信路径继续；未执行/意外中断/整体对象结构或共享前态冲突无法证明完整性，不用统一catch造全UNKNOWN成功轮。[完整性](_draft/strategy/EVALUATION.md#round-completeness)要求expectedSubjects与全部Decision两边精确同集无缺多重、每候选kind/subject/原依据及必要状态一致；不因无打印/减少留存跳计算或压候选，不事后降格为普通轮。

[提交输入](_draft/strategy/EVALUATION.md#commit-input)及[最终当前性](_draft/strategy/EVALUATION.md#commit-currentness)：保原RoundKey=(scope,scheduleRevision,scheduledAt)、实际symbol、控制/执行/应用及前态/真实依赖；原roundId/candidateId与实际原身份关联，重复查原结果，不换ID。门外完成大计算、完整输出/状态合并及必要证据、预备资源；REAL按SYSTEM共同公平短门及原操作→scope/control→Account来源/影响→Trading事实/请求→Portfolio公共/运行资本→logicalBuy/share/application/flow必要资源全序，经允许方向公开能力及Portfolio自有待交影响核，不新增反向私表；模拟自身scope同向顺序、不取REAL门/账户。资源集合变化退出重取，门内无网络/文件/分页/大计算。最后核原身份、合法实际窗口/时效、精确对象/输出、原状态及绑定/配置、真实事实/经济/影响/占用/账户及实际行情用途/质量/到期；源真实待交阻旧投影、准确应用ACK迟不一概冻结，旧ACK不清新pending，无关变化可证不扩大限制。C类采用已算完整集合的短事务：最终必要依据失去可信适用性时退出，不门内自动重算/降格/删候选/改Decision或部分提交冒完整成功；计算时合法局部缺证仍适用可与独立可信结果同提交。新计算依原键、窗口、原结局及封闭，不改历史观察/补漏点。原轮与控制/保护先后真实可证，先成功保原历史，保护先行阻旧写；实际锁等待/时间/COMMIT线性化D待验，未证不猜回滚或篡改原结果。

[原子集合](_draft/strategy/EVALUATION.md#atomic-set)、[R07留存矩阵](_draft/strategy/EVALUATION.md#retention-matrix)：复用strategy_calc_state、strategy_share_state、strategy_key_event、strategy_key_round、strategy_candidate、strategy_runtime；必要合法指标完成态、H/计划/触发及原状态证据、真实关键事件、实际完整候选轮及候选、trusted_progress/原结局/closed_boundary/pending_round/realtime_fence等必要进度/封闭和实际依赖修订同一可靠事务。普通无动作/UNKNOWN也保存必要状态与可信进度，无完整普通历史/最新副本，普通峰值不全轨迹；无候选真实激活/计划/触发等保自身必要事件/证据，不强制完整关键轮。任一实际Candidate保整轮全部真实Decision及实际依据、共用输入一份多引用，即使过期/拒绝/未成单不丢；UNIQUE原轮逻辑键及(scope,candidateId)/(round,subject)，不复制消费/成交状态，不预占。R07覆盖V3模拟成功普通轮完整长期留存旧规则，BT完整历史推进不等完整普通历史。必要原状态/事实引用不可只留hash/临时缓存或删除未清责任。S08真实历史及打印，BT无打印文本/缓存。

[提交结局](_draft/strategy/EVALUATION.md#commit-outcome)：实际可靠成功才发布/供后轮，COMMITTED非成交；通知/打印不是提交权威，通知丢用合法查询，打印失败不回滚成功或补轮。确证无效果先可靠封全部迟到路径再按用途续，BT旧失败尝试封闭且已证未生效可同原历史键合法接续，不等原逻辑历史点最终封闭或重做成功；LIVE按下一合法计划点不补漏轮。COMMIT/ACK/原写或封闭不确定保RESULT_UNKNOWN/实际依赖保护、原键/可能效果及最小未决引用，不让后轮覆盖、不从查无、最大轮号/日志/退出猜结果；同原排他等待旧事务结束后新READ COMMITTED核实际原子效果及封闭，证据不足待核。只保原运行头和必要原责任/核查证据，不每点PREPARED/完整attempt；若需独立保护记录不冒成功轮，写限制未知不假称可靠保存，独立已证事实继续。固定引用可靠保必要证据或原路径封闭且无依赖才释放，未证不丢。ST-50/51完整公开候选/复核、原轮查证及最小恢复合同留第三组，P03/P04接纳/发送/模拟/取消及真实事务责任独立。

批次自检PASS_WITH_NOTES：[验收映射](_draft/strategy/EVALUATION.md#verification)原正式轮5条全部映射本批适用部分，联合控制/BUY/止盈/止损及Market/模拟保原完整验收；ST-50/51保真实候选/未知查证及整体收口。4功能/59项用例（原28逐字保留、新增15/16）、22张表、26锚点、77个不同直接链接及引用定义、20个实际外部文件目标核路径/锚点。82项独立静态逻辑/抽象原子集合夹具通过（11对象及候选、11退出/H、12买入/局部缺证、10状态合并、11当前性、13留存/抽象写点、14原结局/交付），非项目实际Java/SQL/PG故障注入/真实行情、账户、交易/模拟测试，所有功能验收NOT_EXECUTED。保Human接受三项编制注意事项、原R01～R10、S02/S03 A-01、S03-A01-NOTE-01～03、S04/S05/S06原注意事项、R07/R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化及S07/S08/P03/P04原责任。真实时间/资源、固定来源及实际对象/影响头、状态等价/精度、PG真实锁/原子性/线性化、原键并发/逐写故障/ACK未知及迟到封闭、真实候选执行链及BT/Shadow检查点均待验。S07未整体收口、独立审核或Human整体设计验收。

### S07-3 编制收口、自检及候选复核/最小可靠恢复合同

Human已认可S07-2编制、自检PASS_WITH_NOTES及远端同步，明确授权第三组与S07整体收口。同一[EVALUATION.md](_draft/strategy/EVALUATION.md) 完成[ST-50](_draft/strategy/EVALUATION.md#st-50)/[ST-51](_draft/strategy/EVALUATION.md#st-51)；保前两批59项验收行及四段原算法代码块逐字一致，前批原正文仅5处必要交叉引用调整。6/6功能、累计92项用例（新增15/18），0新增HTTP。无新增A/B决议，不新增R11、数据库表、独立EvaluationAttempt/恢复平台、候选消费队列或新执行出口。

[原六项公开方法](_draft/strategy/EVALUATION.md#evaluation-api-contract)保持原StrategyEvaluationApi.evaluate/readOutcome/readCandidate/readEligibleCandidates/recheckStrategyBasis/recheckOpportunities完整方法及原DTO语义，evaluate由ST-46～49主定义；其余只读查询/复核不提供恢复写、手工评估、交易/取消HTTP。准确原scope/symbol/子运行与候选/轮身份、实际可靠提交及留存依据；readOutcome返回实际原结局/阶段/修订、可证candidateIds及详情可用性，未证不填空；readCandidate读取不可变历史（已失效/过期/未成单亦按真实留存可读），不表示许可。[有界读取](_draft/strategy/EVALUATION.md#candidate-read)复用原索引、按稳定实际唯一顺序及准确scope/筛选/读取边界绑定游标，只返回当时可证适用候选；预算/未知不能报已穷尽或空事实，短页/空页可能仍有后续游标。不扫描全历史求可执行旧项、不因分页或响应迟到延长资格，不承诺分页锁或执行顺序；错scope/裸ID不泄露他运行。普通读不启动evaluate、行情/私有取数、经济修复、恢复写、原预算续开或发撤，S08历史/打印按原读合同。

[原策略依据复核](_draft/strategy/EVALUATION.md#candidate-currentness)：准确原Candidate/整轮/固定配置及scope、控制/应用/执行代次与实际绑定/前态、原计划/历史位置，实际公开经济/事实/影响/原责任及必要行情价格质量与真实时效。REAL/Shadow最迟下一固定计划点严格前（等于到期），漏点/响应/ACK或重开不复活，BT用原历史点/检查点及真实未完阶段而非墙钟。原未接纳候选全重启失新资格；H02触发与候选期限独立，关买不单独失效触发、原候选仍核原代次。实际待交阻旧正常投影，已证准确应用ACK在途不一概冻结；仅有证无关变化或全部必要依据仍适用才保资格。复核不重做原正式轮、H/止损/指标，不将新值写回Candidate/原Decision或偷改原固定请求。仅有证变化为本笔预占且全部实际适用依据/数值结论仍成立，沿原ownReservationIncluded派生本次核查basis；不忽略其他事实/费/价格/资金变化。门外准备当前实际公开输入与纯判定、最终按原SYSTEM全序及短门核真实依赖/时效，资源集合变化退出重取，不反查他owner私表、不替代Trading/Account/Portfolio/Market独立许可，P03/P04验证实际owner公开字段、真实锁/执行。

[六机会复核](_draft/strategy/EVALUATION.md#opportunity-recheck)沿BUY同一OpportunitySetInput/Result及六项纯算法，原固定参数/版本与实际scope、当前合法now、referencePrice、OpportunityFacts和原映射。未接纳本笔拟买身份恰计一次不预占；接纳后仅有证candidate→logicalBuy/原请求映射，计数/附近并集一次、冷却排本笔未首成交pending、价格不自撞，他笔同价/独立事实仍计；映射未知保原责任，不猜未占/换ownKey。例A真实firstFill、B本笔/C他pending计3，非4；精确比值/边界及各实际覆盖保持，逐项/合取三态，不用旧布尔值，空启用机会TRUE不解除其他保护。REAL实际业务钟/合法报价，Shadow实际处理及已知适用参考，BT固定历史钟；T-ACCEPT及原发送/模拟建单适用边界复核不延长原时效、不改固定请求、不获得新Claim/Permit。[执行责任](_draft/strategy/EVALUATION.md#candidate-execution-boundary)候选只建议，不预占/不领队列租约；Trading按原(scope,candidateId)唯一接纳、真实原预占/请求及回执，原当前性/资金/容量/费/来源/filters等独立保护。已越H及真实订单保原责任，旧失效不倒推未发、改量价/重发/释放。R05新接管登记须当前合法候选及trigger/plan/替换证据；已可靠成立CancelOperation按其自身原条件/授权/实际发送知识，不套新卖出Candidate TTL；H01固定S/H02保留及独立止损与H缺证保持，原取消结果不复活旧触发/重叠预占。Strategy不存consumed/ordered/filled副本或过期扫描写状态。

[最小恢复证据](_draft/strategy/EVALUATION.md#recovery-evidence)复用strategy_runtime的准确RoundKey=(scope,scheduleRevision,scheduledAt)、原执行/控制/应用/状态代次、trusted_progress（原有证结局/必要实际状态修订及处理阶段）、pending_round（真实未决/未完原身份、可能效果、影响/必要原前后态及引用）、closed_boundary/realtime_fence（实际最终封闭范围及适用原栅栏）、revision/recovery_basis；不增完整attempt或每点PREPARED/ABORTED。普通成功轮必要状态/进度同ST-49原事务，候选轮完整依据；单个事件/孤立行、最大轮号、查无普通历史非原完整效果证明。实际崩溃在COMMIT未知到保存待核引用间，空pending不证明无未知，冷启动先隔离旧执行资格、核真实可能原键/范围、实际可靠运行头/原事务效果和未完阶段，未证保实际影响限制，不虚构逐轮结果。若保护保存/数据库不可用仍拒依赖新动作，不假称已可靠保存；实际最小字段/崩溃窗口/原排他及后续防重须真实PG与执行者工程测试。

[封闭证明](_draft/strategy/EVALUATION.md#closure-proof)：closed_boundary证明旧逻辑点/范围全部迟到写、发布及推进路径已可靠封闭，不证明区间逐点成功/失败。正常可靠原子提交推进必要栅栏，确证无效果仍须可靠封闭所有旧迟到路径；不能靠线程退出、取消Future、超时、心跳、查无或内存锁。只在真实被覆盖原点均永久封闭、必要原结果/责任核清或独立引用保护、未越过未决时压缩封闭范围（可含LIVE真实漏点），不按最大点机械推进。原执行代次变不是新业务键。BT已证原失败尝试无效果且封闭时，未最终完成的同一历史点可在原固定输入/可信前态及新合法执行资格下继续；区别旧尝试栅栏与逻辑历史点最终封闭。已成功/最终封闭不可重做；实际历史槽与检查点/后序由P04核，Strategy COMMITTED不证明模拟已全部结束。

[核查流程](_draft/strategy/EVALUATION.md#recover-flow)先限制真实依赖并保原可能效果，沿原SYSTEM全序取原排他及必要资源，旧事务未结束或锁不可得退出短门、不持全程序门长等；在有证原排他、旧事务结束后的新READ COMMITTED视图核原准确完整效果及前态。成功返原结果、仅接续未完真实阶段，不重复状态/Candidate；确证未生效并封全部迟到路径才按用途合法续；缺证/冲突保持RESULT_UNKNOWN、不修半个原子集合、不覆盖唯一未决。核查/封闭写未知同原责任保护。LIVE不补漏点，REAL/Shadow全重启逐运行本人恢复、旧候选与未完成触发失新资格、不补H/停机秒，已成事实继续；BT原成功但检查点落后只核/接续真实未完订单观察/Fill/经济等，不重撮合、未知不提前放全程序唯一历史槽。暂停效果与roundClosure分别核，pause回执不证明无未完轮；实际应用/恢复另核NO_PENDING_PROVEN及自身准入。原有界后台/控制/实际owner核查，不建全量普通历史扫描或自动无限重试，readOutcome/GET/SSE不清待核/续预算。真实独立事实/无关scope不连带冻结，公共影响按真实范围；不从Strategy未知推Trading未发/释放或重领Claim/Permit。

[原轮查询状态](_draft/strategy/EVALUATION.md#round-status)：COMMITTED须准确原完整效果可靠已证（详情可未留存），REJECTED为有证原拒绝/未生效结果（继续还须独立封闭；BT失败尝试不冒称历史点最终失败），RESULT_UNKNOWN为原必要效果/证据未证，CLOSED_DETAIL_NOT_RETAINED仅在原点可靠最终封闭而精确历史结局不足时使用。保更精确原已证结局，未知后序与原COMMITTED分开，不以封闭覆盖精确结果、不凭查无/最大编号重建无动作历史；候选ID未证不填空。00/30已证成功不推出15成功，若15可靠封闭且详情不足按原证据返回。原具体轮封闭不等整个运行NO_PENDING_PROVEN。[留存](_draft/strategy/EVALUATION.md#recovery-retention)复用原运行头/关键轮、事件/候选与各owner未完引用，普通轮不建独立operation永久记录；必要真实依赖不被清理或进度覆盖，模拟异常终止原四条件、REAL可靠结束/遗留保护保持，S08展示/P03/P04实际终结与恢复仍待证。

静态整体自检PASS_WITH_NOTES：[覆盖映射](_draft/strategy/EVALUATION.md#coverage-map)原正式轮5条全部映射，应用/控制、BUY信号/机会、止盈、止损、Market/经济/模拟、历史及打印为S07实际适用联合覆盖，原完整联合验收保持；[交叉收口](_draft/strategy/EVALUATION.md#s07-closure)核六份Strategy及Market、SYSTEM/DATABASE、R01～R10、S03 A-01及固定V3适用条款。6功能/92用例（原59逐字保留、新增15/18）、33张表、40锚点、86个不同直接链接及引用定义、20个实际外部文件目标核路径/锚点；104项独立静态规则/集合及精确比较夹具通过（候选身份/读取15、当前性/原动作23、本笔及精确比较13、原结局证据10、未知恢复/封闭18、三用途接续/原责任25）。全部功能验收NOT_EXECUTED，非真实项目Java/PG事务/锁/故障注入/账户、行情、经济/交易或模拟测试。Human已接受三项编制注意事项继续开放；原R01～R10、S02/S03 A-01、S03-A01-NOTE-01～03、S04/S05/S06原注意事项、R07/R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化及S08/P03/P04原责任保持。真实时钟/资源/来源及固定内容、经济及影响闭包、实际原子集合及状态合并/精度、原键并发/锁序/逐写故障/COMMIT未知/冷启动与旧执行者封闭、真实候选复核及接纳/发送/取消链、BT检查点/Shadow栅栏、R07实际资源收益仍待验。不得用手拼DTO或静态夹具代替实际持久Fill→Portfolio→Strategy→Trading纵向链。未独立审核、Human整体设计验收或正式迁移。

### S08-1 部分编制、自检及可靠历史只读合同

Human已认可S07整体收口及S08前置核查PASS_WITH_NOTES、三项非阻断编制注意事项与两组安排，R07原留存/打印及R01/R10清理合同保持，不新增R11。S08-1 ST-52～55、S08-2 ST-56～59及整体收口维护同一[HISTORY.md](_draft/strategy/HISTORY.md)，该批仅第一组获授权；后续S08-2及S08-OPT已另获授权。完成[ST-52](_draft/strategy/HISTORY.md#st-52)、[ST-53](_draft/strategy/HISTORY.md#st-53)、[ST-54](_draft/strategy/HISTORY.md#st-54)、[ST-55](_draft/strategy/HISTORY.md#st-55)，原4个GET入口/32项验收（10/8/7/7）；该批当时ST-56～59尚未编制，现见下节整体收口。复用原Strategy三历史表、EVALUATION六项Java及CONTROL ST-18/19/24，不增加Java公开方法、统一历史账本、独立日志/审计服务、持久分页快照、逐轮映射或删除墓碑、普通最新完整判断、历史导出/重算/删除、候选重放或执行接口。

[共用查询](_draft/strategy/HISTORY.md#common)：原运行前缀及准确scope/symbol/owner、REAL新旧周期与三用途隔离，BT子运行不以批任务ID替代；真实已结束且保留运行可读非活动资格。精确同源/Host/有效session及正常GET/HEAD可缺Origin，明确非法/跨源拒，错误不泄露他scope对象。无损Id/TimeUs/Decimal/ExactRatio/原版本及原业务时点，读取不改历史或当前状态。GET/HEAD业务写0、正式轮0、出站0、恢复写0、需求/预占/发撤0，不反查私表、不续原核查预算，历史响应/索引/序列化/浏览器有界及实时必要业务优先，实际页默认/上限100待验，不持REAL短门长扫描。实际订单/成交/费/经济/收益/核清及模拟结果由原owner公开事实组合，保持各自时点/修订及缺证，不复制账本、不输出秘密。

[留存合同](_draft/strategy/HISTORY.md#retention-contract)复用EVALUATION原子集合/R07：普通信号/机会/HOLD/SKIP/重复无变化UNKNOWN不存完整普通历史或最新完整副本，必要连续状态/可信进度/防重及H当前峰值真实证据仍可靠保存。任一Candidate保完整实际轮及全部Decision/原输入（共用一份多引用），过期/未成单不删；关键事件无Candidate也保自身必要真实依据，不强制完整轮，不逐峰/逐重复异常建日志。原应用/控制/恢复回执、原订单/费/经济/NAV/统计/模拟逐秒观察/数据集/来源及待交责任保持。保原固定配置/算法/实际值及必要引用，不只hash/临时Market缓存；源删/改名或后续不兼容不改历史。R07替代固定V3适用完整普通历史及旧打印规则，不减少计算、抑制候选或删实际证据。REAL可靠结束、原交接及封闭后仅本人按R01/R10原安全条件清理可删明细；保必要公共/遗留/来源授权、防重及实际活动引用，冻结摘要独立且不随旧单后事实改成绩，不扩展普通30×24h摘要清理至正式事实/模拟历史。BT/Shadow终态及原必要历史/检查点/栅栏、复现冲突两原结果及现有差异证据保持；新任务只新研究，不还原原普通历史。P03/P04主定义真实清理/终结/复现，P03 H进一步简化及原风险保持。

[可用性](_draft/strategy/HISTORY.md#history-availability)沿S07原COMMITTED/REJECTED/RESULT_UNKNOWN/CLOSED_DETAIL_NOT_RETAINED，原轮结局、详情可用性、后序及当前资格分开。原成功可证但普通详情未留存不造空Decision；准确原键最终封闭才按详情不足表达，不冒称成功；实际安全清理须已有可靠范围/原证据，未证不猜已删除。仅查无或404非未执行/未生效/无订单/无责任证明，最大轮号非历史结局；应保留关键证据缺失/冲突不冒称R07普通精简。实际可证不完整按原DTO availability/Reason或共同错误，不能标完整；读失败/资源限区分已证空，不触发恢复或补算。

[ST-52列表](_draft/strategy/HISTORY.md#history-pagination)：GET /history(from?,to?,kind?,shareId?,cursor?,limit)，复用Page<KeyHistorySummary>及key_round/key_event/candidate原表、同库有界联合查询/归并。C类区分ROUND/EVENT/CANDIDATE对象族及原实际细类（EVENT:原kind、CANDIDATE:原kind），不增加业务事件类型。原scope/族/actualId唯一，ROUND/CANDIDATE按原实际evaluationAt、EVENT按真实businessAt，半开微秒[from,to)；降序businessAt、同值CANDIDATE/EVENT/ROUND及actualId升序，tie仅展示/分页非因果。shareId筛选ROUND匹配完整subjects真实EXIT仍返回整轮，候选仅自身EXIT（BUY_SLOT不附后来share），事件按实际subject/有证明示影响；不由同logicalBuy/当前绑定推关系。旧份额可按原真实关系读。keyset游标绑定原scope/symbol/筛选/排序及最后排序键；单页可靠一致。Human最新OPT-01替代原跨页一致性要求：正常新增/删除不强制失效，允许本次遗漏迟到记录，刷新重新读；不承诺固定快照或完整遍历，不跨HTTP持事务/永久快照或新增历史代次表。短/空页须实际已证穷尽或真实限制，不能无界扫；实际SQL/索引/读一致性及资源D待验。

[ST-53轮详情](_draft/strategy/HISTORY.md#round-detail) GET /history/rounds/{roundId} 复用KeyRoundDetail、实际完整原RoundInput/全部Decision/候选ID及可靠提交证据，每旧EXIT及BUY_SLOT原快照、算法版本、真实行情/经济/阈值/状态/时点准确；不得只返回触发对象、用新值补缺或静默截断大详情。原普通点不保证持久roundId，有可靠原身份到RoundKey映射才使用readOutcome原结局，查无/无映射不猜旧普通轮成功、失败或已清理；不新增映射/墓碑表。原轮已证成功后序未知独立，候选列表缺证不填空。实际大详情、并发清理及引用读取按资源保护，非完整须明示。 [ST-54事件详情](_draft/strategy/HISTORY.md#event-detail) GET /history/events/{eventId} 复用KeyEventDetail及原事件自身basis/修订/原时点、实际roundRef/operationRef/相关身份；无完整轮仍可保实际激活/触发等事件，只有有证真实同scope轮才给详情链接；事件不能证明整轮或订单结果，控制/应用回执由ST-24/实际owner，后续更正/解除不覆盖原历史。 [ST-55候选历史](_draft/strategy/HISTORY.md#candidate-history) GET /candidates/{candidateId} 直接复用EVALUATION readCandidate及原不可变CandidateView，非eligible/recheck，无浏览器执行复核；真实完整轮及原建议/身份/固定配置/实际保护/量价/期限与当前资格分开，过期/拒绝/未成单仍可读保留历史。候选、接纳、发送、受理、实际Fill、经济核清分别取原owner，不以历史建议预测净利润为实际收益；H01/H02及原接管/取消/未清责任不因历史读取恢复/结束。四GET只读实际证据，GET不补轮、不推进H/S/状态、不给新许可。

批次自检PASS_WITH_NOTES：[验收映射](_draft/strategy/HISTORY.md#verification)原历史/打印/模拟恢复3条详细场景已映射本批适用部分，完整打印/通知验收留ST-56～59，原S07正式轮5条及其他原联合验收保持。4功能/32项用例、14张表、13锚点、50个不同直接链接及引用定义、14个实际外部文件目标核路径/锚点，JSON例有效。68项独立静态规则算例（13历史身份/筛选、19分页/时间、17留存/详情、12独立事件/候选、7安全清理）及8项文档合同检查均通过；静态模型非实际项目Java、SQL、PG并发、浏览器、SSE、资源/经济/模拟测试，全部功能验收NOT_EXECUTED。保Human接受三项编制注意事项：①历史真实性/必要依据及责任不随展示释放；②同scope共享打印、独立需求、完整块/字节及总资源；③SSE真实范围/epoch/游标/缺口与业务执行隔离。原R07 NOTE-01～04、R01～R10、S02/S03 A-01及S03-A01-NOTE-01～03、S04/S05/S06/S07原注意事项、R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化及S08/P03/P04原责任完整保留。特别保真实分页及实际读修订/完整证据、PG实际并发/原子提交/未知、原owner事实/经济、BT检查点/Shadow栅栏、真实清理/复现、长期资源/存储/备份、打印丢失及隔离待验。S08-1当时未整体收口，现见下节；未独立审核或Human整体设计验收。

### S08-2 编制、自检及S08整体收口

Human已认可S08-1编制、自检PASS_WITH_NOTES及远端同步，明确授权ST-56～59及S08整体收口。完成[HISTORY.md](_draft/strategy/HISTORY.md)全部8功能/8HTTP含SSE/67项验收（前批四GET及32项逐字保留，新35项7/6/11/11）。无新增A/B阻断，不新增R11、持久打印、独立日志、Redis、消息平台或公开Java方法。

[ST-56](_draft/strategy/HISTORY.md#st-56)受保护POST显式登记，REAL/Shadow默认关，原requestId/demandId绑定实际会话及scope/symbol，独立需求共享内容，重复原键有证复用、异内容拒、迟到不复活；有界寿命、活动证据及异常离开回收，不建心跳/续租接口或需求表。[ST-57](_draft/strategy/HISTORY.md#st-57)释放指定需求，仅显示资源；末需求停止普通格式化，旧页/回调不影响新需求，终结/退出/重启释放实际范围，不暂停、撤单、清业务责任。

[ST-58](_draft/strategy/HISTORY.md#st-58)复用PrintPage/PrintBlock，按原可靠正式结果及其他owner实际事件生成完整块；失败/未知明确阶段，不冒成功；候选/请求/发送/受理/Fill/经济各自标签，颜色非许可/盈亏。共享scope最多120条完整PrintBlock整块FIFO淘汰（替代原约200行）、字节及在途限制、超大块明确摘要或缺口，原全进程关键事件约8MiB待验初值不按symbol叠加；普通及关键块可淘汰，可靠关键事实独立。无需求普通格式化0，不拖住完整RoundInput/事务/固定引用，不反压业务，断线/重启/关闭/淘汰不补印。浏览器旧位置及回最新有界。

[ST-59](_draft/strategy/HISTORY.md#st-59)复用SYSTEM及MK-06共同SSE，原scope/symbol/epoch/过滤/需求范围、真实cursor/Last-Event-ID及独立业务修订；OPT-02优先简单有证接续或建立通知接收边界后有界权威重读，读取中变化按资源合并为待重读标记，不让旧响应清除后到变化；不同权威/打印切面不假造原子快照，不追求逐条中间通知恢复。仅打印丢失print.gap读剩余，必要权威变更缺失reset/断开后有界重读；重复/迟到/跨范围/会话撤销保护，单连接≤128条且≤256KiB原待验初值及全局预算，不逐条ACK、不持久重放；control.changed使用ST-18 /state，不恢复/control。BT打印文本/缓存/专属通知0，正常状态任务通知保持；GET/HEAD/SSE不新建需求、不评估/恢复/取数/发撤。

[整体收口](_draft/strategy/HISTORY.md#s08-closure)及[验收映射](_draft/strategy/HISTORY.md#verification)核七份Strategy及Market适用接缝，原历史/打印/模拟恢复3条场景全部映射，前批正文及32项验收逐字保持，新增35项；内部锚点唯一及本文内部链接检查通过。静态文档自检PASS_WITH_NOTES，全部功能验收NOT_EXECUTED，未真实Java/PG/SSE/浏览器/资源测试或独立审核。原三项编制注意事项及R07 NOTE-01～04、R01～R10、S02/S03 A-01及S03-A01-NOTE-01～03、S04/S05/S06/S07原注意事项、R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化及P03/P04责任完整保留。真实原owner事件发布与接缝/资源、需求寿命、原子并发、实际分页、打印丢失隔离、BT检查点/Shadow栅栏及安全清理/复现待验。Human定向修订：S08收口提交 `6797b74659b7df82db97f8bbf057b810dbefbe52` 后确认最多120条完整日志（一条即一个PrintBlock，可多行），日志121进入淘汰日志1，浏览器与后端一致；字节/总量限制可使实际保留更少。ST-58-T03/T04当时更新，其余65项当时不变；S08-OPT另见下节，67项仍NOT_EXECUTED。R07、SYSTEM、DEVELOPMENT正式素材原约200行口径待获准正式迁移统一替换；本轮只改HISTORY及WORKFLOW，不新增R11。S09仅另获明确授权启动，未正式迁移或Human整体设计验收。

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
| OPT-08 | WORKFLOW保最新规则/授权/停点/未落实确认及全部待验或准确引用；已被主定义完整承接的重复回顾压缩，历史由Git保存，不设强制行数。 | S09建立可靠README导航后再压缩，本次不大范围删除旧记录。 |
| OPT-09 | 仅留P03结合真实经济、partial、费用及原保护对应关系讨论H简化；保持原全部可证转换及缺证限制，不提前选方案。 | P03专项，S09保责任。 |

本次S08-OPT只改HISTORY与WORKFLOW。静态自检PASS_WITH_NOTES：ST-52-T06～08、ST-59-T01～03/T06共7项定向调整，其他60项验收不变；ST-53～58正文逐字保留、8功能/8HTTP含SSE/67项验收ID及本文内部锚点保持。Market 22功能/9HTTP含SSE/103项、Strategy 59功能/28HTTP含SSE/436项，合计81功能/37HTTP含SSE/539项责任不删，全部NOT_EXECUTED。原三项编制注意事项、原R01～R10及52 NOTE、69详细场景、V/X、B-01～05/N1/N2/N3、全部S02/S03 A-01及各阶段注意事项、P03/P04与其他原技术待验完整保持（见上文及原PENDING/DEVELOPMENT）。实际单页SQL、动态分页、SSE连接读取竞态/合并/资源、真实写入/调用次数/共享调度及原事务故障均待工程证据。未独立审核、未正式迁移。S09仅另获授权启动。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="new-chat"></a>

## 7. 新会话启动词

> 继续 QSP V4，请先读取 ddqqbb/qsp 仓库 docs/replan 分支下的 docs/V4.0/06-WORKFLOW.md，按照其中最新协作规则、工作进度及授权范围衔接当前任务。

新会话先读实际远端 HEAD 和本文件，核清当前已完成稿、未决项及下一步，遵守 Human 最新明确指令。不需要重复上传交接包，不重复已确认事项，不回退到旧组织方式。不因读到本文件而自动启动下一批、修改正式设计、启动 Codex 或代码开发。

[返回协作入口](#start) · [当前停点](#checkpoint)
