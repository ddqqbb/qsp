# ai 功能讨论稿

## A. 模块简介

用途：为个人研究组装事实、调用模型并校验可追溯产物；不拥有交易决策、订单、资金、策略生命周期或正式研究指标。原文§5–8将provider/prompt/context/模型调用／结构解析／artifact及memory创建交ai，research拥有记忆语义与复核；模块稿是功能讨论主记录，不批准V2架构。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`。11A–E及15O全文、14H界面已读提取／关联；第4步本组必要关联／归属／可讨论性已核，全局结果见[INVENTORY](../INVENTORY.md)。DIR-001个人本地方向有效，全部具体功能未讨论，无批准方案或开发授权。

## B. 功能树

### 研究会话与输入

#### AIR-001 建立并查询明确用途的AI研究会话

用途：把一次AI研究与问题、输入及产物关联。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §9–13/195–196/214–218，L310–403、L2866–2889、L3122–3192。
- 原文归属与关联：ai会话；RSH-001问题、AIR-002上下文、AIR-004/005模型输入、COM-155界面。
- 原文性质与限制：V1类型包括review/hypothesis/counterfactual/experiment design/candidate proposal/post-run/memory synthesis，正式会话经历CREATED/CONTEXT_BUILDING/READY/INVOKING/RESPONSE_RECEIVED/VALIDATING至COMPLETED或FAILED/CANCELLED。完成仅指收到响应、结构校验和产物保存，不保证结论正确或允许晋升。列表／详情及产物查询保留purpose、exact输入和失败原因；14H的RUNNING/WAITING_HUMAN/BUDGET_EXHAUSTED/INDETERMINATE展示模型尚需与11E及本状态表适配，不能直接添加域终态。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### AIR-002 按政策组装并冻结精确研究上下文

用途：让每次模型调用依据可追溯的事实集合。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §14–29/142–145/182–193/194/247–249，L404–668、L2231–2279、L2702–2853、L2854–2865、L3535–3552。
- 原文归属与关联：ai assembler通过各模块公共snapshot；research组织证据，COM-156展示、COM-054/057安全。
- 原文性质与限制：V1按versioned policy限定item types、必需项、样本／token／memory／时间窗／排序／脱敏与摘要；build/preview/query结构化DTO，不把entity toString或数据库dump作prompt。调用开始后snapshot不可改，保存subject、source refs/hash、scope、有序item/evidence hashes与schema/policy，canonical hash排除UUID/createdAt；missing required拒绝/NOT_READY。正式使用immutable终态结果；失败Run可作failure证据而非performance，RUNNING可变指标默认不作正式事实。无隐藏上下文；账户只聚合相关无密钥事实，身份元数据留审计。11A工具若启用仅读冻结context、已授权指定证据或schema验证并审计，和14H/11E研究Job工具范围尚待协调。外部非可信文本仅未来单独标记并防注入，不自动纳入V1。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11C关联：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §137–144/205–209，L2098–2214、L3021–3079。代际POST_RUN_ANALYSIS冻结全代outcomes／stage证据／lineage／memory／policy；未运行阶段明确NOT_RUN，不省掉失败原因或注入下一代证据。预算内复核可输出NO_ACTION，不能替evaluator改结果。
- 11E关联：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §137–152/218–225，L2106–2287、L3008–3087。每个研究AI任务仍冻结context并经过正式session，工具scope限制可见事实，结果／错误不带secret；大输出refs/hash不全塞prompt。研究写／运行工具只在RSH-033显式profile内，11A只读会话不自动扩权。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §10–11/22–35/37/41–42，L539–612、L822–1090、L1103–1121、L1176–1210。§10将context composition semantics明确交research，ai负责会话／调用／解析；这里保留AIR-002为功能主记录，不由建树裁决V2类放置。正式context逐项核source/hash，required缺失或不符则build失败；request可绑定toolRegistrySnapshotHash，但仍未完整定义11A只读toolPolicy与研究写／执行profile的会话协商。
- 12B关联：[12B](../../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §65–67/148–150/413，L1089–1128、L2063–2092、L4852–4866。contextbuilder有secret-aware denylist且没有SecretProvider依赖，key仅modeladapter取lease，不进prompt／context或产物；known-pattern过滤是附加防线，不保证消除全部外部输入秘密，主权限边界见COM-045/057。

#### AIR-003 在有限上下文中保留代表样本及反证

用途：控制输入规模且不悄悄挑选支持结论的材料。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §117–130/146–150/317–320，L1906–2074、L2280–2331、L3986–4039。
- 原文归属与关联：ai context预算／抽样；RSH-009记忆检索，COM-163展示预算。
- 原文性质与限制：V1估算token、有界并发／加载，避免全历史Kline和逐ref查询；版本化selector同输入同sample identities，类型例有大赢／大亏／长持有／高利用／NO_CAPITAL／边沿错过／退出。context披露选样policy。overflow优先required facts→当前对象证据→反证→相关memory→示例，不能先丢反证；摘要保留sourceRef/hash且不代替原证据，若AI摘要需独立session/audit并递归追溯。required facts本身超预算时的拒绝／摘要边界未完整定义，不补选择算法。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### AIR-004 版本化研究提示模板

用途：知道一次研究遵循哪份说明和输出要求。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §30–35，L669–745。
- 原文归属与关联：ai提示模板；AIR-005调用快照、COM-156安全查看。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED，ACTIVE不可修改，改内容产生新version/hash；hash包含system/user模板、output schema和artifact types。正式模板须要求无订单／晋升、不得造指标、引用证据、区分事实假设及结构化输出。模板指令本身不取代COM-054的执行权限上限；具体编辑采用与交互未讨论。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### AIR-005 使用可追溯的模型配置并记录调用依据

用途：复查模型、参数、输入和返回内容之间的准确对应。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §36–48/204–210/234–239，L746–943、L2965–3084、L3392–3468。
- 原文归属与关联：ai模型调用／审计；provider adapter属于infrastructure，不成为业务域；COM-055/057凭据与COM-153产物。
- 原文性质与限制：V1 provider-neutral gateway，模型配置冻结provider/model、参数、可选seed、response format、tool/retry/timeout和hash；支持时记录model revision，低temperature只是建议，不宣称LLM确定性。保存context/prompt/model配置及rendered prompt request hash、返回parsed output/hash、finishReason和model身份；可选sanitized raw prompt/response可用外部blob引用，原始内容受留存保护。正式元数据／parsed结果／lineage长期保留，禁止硬删与12F受控purge的层次已在C对照，具体对象／引用保护适配仍留缺。AI默认disabled，core正常启动；provider故障不停止market/strategy/paper/backtest/live。密钥用credentialRef等，不入配置文件或prompt。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §12–15/36–46/287/315–318，L613–710、L1091–1274、L5093–5110、L5679–5740。缺provider key/model/endpoint标UNAVAILABLE/NOT_CONFIGURED，不暗换公共模型；provider完全不可用也不影响核心、对账、恢复或晋升治理。凭据沿COM-055/057，raw prompt/response生产日志默认关闭，受控脱敏快照另存；可选真实provider smoke缺凭据为NOT RUN，不能冒充验证。
- 12B关联：[12B](../../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §65–67/93–95/159–168/187–192/413，L1089–1128、L1427–1458、L2203–2299、L2522–2595、L4852–4866。provider凭据profile可限定model，HTTPS／证书与timeout／redirect遵COM-187；baseURL由个人正式配置，不让AI/artifact选择或自动fetch外链。健康检查仅provider支持时轻量auth/model-list，不默认产生昂贵推理，产物来源记录不含key。

- strategy关联（2026-10-24 18:56:09Z）：[STR-021/r01确认](strategy.md#str-021--r01-确认记录)当前不接入AI快照作为策略信号／买卖输入，包含预先冻结快照；独立AI研究、解释及建议未被取消。本条不批准AIR-005或AI模块完整方案，原文未来允许快照的线索仍保留为历史依据。


### 产物校验与运行控制

#### AIR-006 校验结构化研究产物、事实主张和证据引用

用途：阻止虚构引用或模型算出的数值被当成QSP事实。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §56–80/163/196，L1050–1378、L2477–2486、L2880–2889。
- 原文归属与关联：ai解析并创建artifact；RSH-005复核，QSP各域计算仍权威。
- 原文性质与限制：V1正式输出必须schema，按session type裁剪findings/hypotheses/recommendations等；初始artifact DRAFT，VALIDATED仅结构／lineage及policy校验或复核通过，不代表盈利／假设真实；REJECTED/SUPERSEDED保留历史。claim明确FACTUAL_SUMMARY/INTERPRETATION/HYPOTHESIS/RECOMMENDATION/COUNTERFACTUAL；事实引用非空且全部存在冻结context并核source hash。已知numeric自动比对，正式财务按BigDecimal语义，不宽容掩错；缺权威metric则claim invalid，不由模型补值。简单derived须标签，反事实非观察事实，LOW/MEDIUM/HIGH为模型判断不是统计概率。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11D关联：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §181–188/209–214/242–243，L2664–2776、L3036–3117、L3496–3524。假设proposal必须statement/scope/prediction/falsification/建议判据与证据要求，context已见目标结果则POST_HOC/EXPLORATORY。structured schema不含CAUSAL_FACT，文本解释须模拟限定语并review，不能手填权威metric或由AI直接REGISTERED/SUPPORTED；主点RSH-012/015/021。

#### AIR-007 计量AI研究用量并执行调用预算

用途：限制研究调用消耗而保持交易核心独立。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §49–52/224/228–231，L944–1010、L3261–3272、L3301–3365。
- 原文归属与关联：ai预算／usage；COM-163界面，RSH-030统一多工具预算，局部计量仍本点。
- 原文性质与限制：V1记录可用input/output/cached tokens和估算成本；计量只作运行预算，不改变结论。政策可限制每天sessions、每session输入／输出token和每日成本，耗尽拒绝新AI会话，不停交易核心。未知usage允许nullable，不造0；原文未完整定义外部provider计费不可得时的预留／结算语义，11E已给通用预算交集，仍未补明该外部计费契约。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11E关联：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §95–105/114–118/183–184，L1568–1710、L1826–1878、L2633–2652。RSH-030统一Run预算reserve/consume/release及child扣减，局部模型预算同时适用；未知价格／用量不能静默0，具体外部调用预留仍待资源policy，未因此宣称可绝对控制账单。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §251–255，L4475–4536。AI provider预算和RSH-030 Run预算必须同时通过；耗尽前不发调用，concurrent sessions有界。仍未补全未知账单的预留结算规则，不假定nullable等于0。

#### AIR-008 有界重试模型故障或修复无效输出

用途：在暂时故障后恢复研究并保留每次尝试。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §151–159/228–233，L2332–2434、L3301–3391。
- 原文归属与关联：ai provider失败处理；COM-046/066运行诊断。
- 原文性质与限制：V1 transient/rate-limit/确定响应前timeout可配置有界重试；结构坏输出可一次或有限repair，使用相同frozen context但新request snapshot审计，不无限自我纠正。鉴权、限流、timeout/network、invalid request/model unavailable/content filter/schema/oversize/provider/unknown分开记录；内容过滤拒绝记录类别，不绕过。失败只影响会话，不损坏原研究事实，不默认触发Live Kill或视为生产事故。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §249–250/322–326，L4440–4474、L5776–5832。每attempt保留request/response；同session保留context/prompt/model冻结依据，repair有界且计入预算。不得因模型建议NO_ACTION而反复索要候选；provider失败不是已有研究evaluation FAIL。

#### AIR-009 取消研究会话并隔离迟到模型响应

用途：停止不再需要的研究而不让迟到结果自动生效。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §195/321–322，L2866–2879、L4040–4071。
- 原文归属与关联：ai取消；COM-155请求状态显示，COM-074协作取消不重复。
- 原文性质与限制：V1 CREATED/CONTEXT_BUILDING/READY可安全取消，已提交provider则best-effort；迟到响应仍可审计但不得自动publish artifact。请求取消与真正终态分开，不把外部取消保证写成已完成。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### AIR-010 重跑研究并比较模型解释差异

用途：在保留相同依据时观察不同模型输出而不覆盖旧记录。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §160–165，L2435–2509。
- 原文归属与关联：ai会话比较；COM-155重跑入口，AIR-005/006保存输入与产物。
- 原文性质与限制：V1同explicit requestId防UI重试重复创建；有意rerun建新session，即使context/prompt/model相同也允许，sessionHash覆盖语义输入但不作唯一键。比较responseHash、claims及artifact differences；研究证据可复现不代表LLM文字字节一致。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

### 结构化研究计划建议

#### AIR-011 生成有证据和预算估算的下一步研究计划

用途：辅助提出下一步值得做的研究，并交由确定性流程检查后再执行。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §54–60/233–241/258–267/315–318，L988–1078、L3189–3282、L3442–3567、L4193–4233。
- 原文归属与关联：ai可选Planner产物；RSH-026正式图校验、RSH-028权限、RSH-029个人门、RSH-030预算及RSH-033工具执行。
- 原文性质与限制：V1经AIResearchSession生成typed/versioned ResearchPlanProposal，含tasks/dependencies/rationale/evidence/expectedInformationGain/budgetEstimate；视为untrusted proposal，不由AI自己验证自己。未知task/tool、越scope／权限／生产边界、无界循环／嵌套、虚构或stale refs全部拒绝；schema可有界repair，free-form文本不可执行。AI只能用冻结profile子集，information gain与成本是建议不能覆盖gate/budget，也不能自己提高priority。每session留context/prompt/model/response/artifact，模型升级不改metric权威。如何将合法动态proposal纳入单一frozen workflow snapshot见RSH-026的契约缺口。
- 证据：11E全文已提取并与11A/C/D关联；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

## C. 必要关联与待核实

- 11B/C候选生成／验证已补关联；11D假设／反事实已补关联，11E编排已补RSH-025–040及AIR-011，15O已核；14H状态与目录是示例，需以专项契约核对映射。11A只读工具与11E受控研究写／执行的session政策协商、正式不硬删记录与12F受控purge层次仍未裁决。
- 第4步11点来源／用途／性质／讨论状态已核。AIR-002组装输入与RSH证据组合、AIR-006产物校验与RSH-005复核、AIR-011计划建议与RSH-026正式流程分别有主位置；15O context语义归research与11A职责表差异明确保留，不从建树决定新架构。EVL-012实际物化草稿、EXP正式实验、EVL-005生产批准不由模型完成。
- 共性COM-054 Actor上限、COM-055/057秘密保护、COM-186/187网络目标、COM-101/106配置开关、COM-085/087/093工作恢复、COM-154–166界面／固定模型验证、COM-190时间与COM-193命令幂等已关联。模型故障／关闭不应挡住已有确定性研究或交易核心；context、指标和构建复现与LLM文字字节确定性区分。
- 保留AIR-001界面状态映射、002旧只读工具到研究profile的显式协商、003必需事实超预算处理、005保留适配、007未知计费与多层预算、011动态计划入冻结图等准确缺口。取消不能保证provider已停，重试不能保证只计费一次；未验证真实provider/API兼容，不把原验收材料当运行结果。未按字段／provider参数增加编号。
- 11A非目标的多agent swarm、无界外网研究、自动代码／部署、RL/fine-tuning/custom training、Live在线模型等保留来源边界，不据旧非目标裁决个人产品去留。跨模块安全／审计／凭据沿COMMON-REVIEW，不重复建立功能号。

- 保留／隐私定向复查：[12F](../../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §105–114/139（L1857–1985、L2362–2376）区分summary、candidate evidence、raw traces与prompt/response；晋升所用证据升级GOVERNANCE_RECORD，失败scratch可短留但最小来源保留，curated memory不依赖raw transcript永久存在。COM-127/128/130/133主记政策／引用保护／归档／清理；11A/E正式不可硬删与具体资产层对象映射未全部补明，不能推断删掉所有原始或正式证据。RESEARCH_CONTENT限制沿COM-137阻个人元数据进入context；外部provider删除不是本地purge能保证，沿COM-139。

## D. 讨论位置

本组提取与第4步复核完成，尚无用户逐点答复。全局结果见[INVENTORY](../INVENTORY.md)，首卡与等待位置见[STATE](../../STATE.md)。
