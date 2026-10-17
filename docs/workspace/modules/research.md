# research 功能讨论稿

## A. 模块简介

用途：组织问题、证据、复核和可复用研究知识，保留矛盾及适用范围。ai负责模型调用／产物生成，research按11A §7拥有question、evidence composition、artifact review、memory semantics及cross-run lineage；11D假设与反事实已全文提取，11E编排尚待全文。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`。11A L1–4865全文及14H界面已读；11B/C已补必要关联，11D全文，11E仍部分，不声称模块完整。DIR-001个人本地方向有效，全部具体功能未讨论，无批准方案或开发授权。

## B. 功能树

### 问题、证据与复核

#### RSH-001 记录研究问题及其进展

用途：保存为何开展研究和问题是否得到回答。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §7–8/97–98/175–177，L274–309、L1613–1643、L2624–2655。
- 原文归属与关联：research问题语义；AIR-001可关联question，COM-155显示会话目标。
- 原文性质与限制：V1 question含scope/subjects/priority与来源，OPEN/IN_RESEARCH/ANSWERED/INCONCLUSIVE/CLOSED；研究方向为何运行／暂停／改变作为ResearchDecision记忆，不能与StrategyDecision交易规则混淆。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

#### RSH-002 提出可检验假设并保留支持与反对证据

用途：防止研究只积累有利故事或由AI自己确认正确。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §81–84，L1379–1440。
- 原文归属与关联：research假设；COM-158展示，11D详规见RSH-012–024。
- 原文性质与限制：11A提供PROPOSED/TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE/RETIRED及statement/rationale/prediction/experiment/supporting/contradicting evidence。AI只能提出PROPOSED，后续实际Experiment/WF/Shadow证据才更新研究状态。14H的UNDER_TEST/INDETERMINATE/SUPERSEDED并非同一命名，11D已明确沿用11A，14H显示映射仍须适配，未擅自合并。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。
- 11C关联：[11C](../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §212–220，L3099–3190。候选证据可关联多假设／问题，假设也可跨候选；由evidence evaluation服务更新TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE，保留dataset/symbol/interval/runtime/policy范围，非AI直接设置；11D已确认沿用11A的正式状态，14H显示命名仍需适配。
- 11D关联：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §5–36/172–176，L261–691、L2554–2617。正式沿用11A PROPOSED/TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE/RETIRED；TESTING须immutable registration。包含8类性能／稳健性／行为／成分／参数／执行敏感性／regime／失败主张，falsifiable且限定scope。14H的SUPERSEDED不能直接当本假设退役，11D是registration有SUPERSEDED；当前结论来自latest accepted evaluation，详见RSH-012–015。

#### RSH-003 记录有范围和质量依据的研究发现

用途：让研究结论保留适用范围与证据强弱。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §131–135，L2075–2143。
- 原文归属与关联：research findings／证据组合；各计算器提供源事实，COM-156/157展示。
- 原文性质与限制：V1 finding关联scope/confidence/反证及hash；证据质量结构化看来源完整、样本充分、OOS／Shadow支持和可复现性，不接受AI总分87/100作为权威。AI可解释候选差异，不能自行给出正式winner／晋升排名。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

#### RSH-004 提出附验证路径的研究建议与反事实设想

用途：把尚未观测的推测转成可继续调查的方向。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §69–71/136–141，L1223–1254、L2144–2230。
- 原文归属与关联：research建议；AI可生成文本／typed内容，11D正式反事实见RSH-016–024，COM-159展示。
- 原文性质与限制：V1建议关联目标、理由、证据、信息收益、风险及validation path，动作如实验/WF/Shadow、review参数、多收数据、candidate draft、查异常或NO_ACTION；推荐不直接执行，须独立application/个人动作。阈值／信号成分／费率等what-if未实际跑时只能COUNTERFACTUAL_HYPOTHESIS，不能报measured result；实际Backtest/Experiment结果才是测量证据，因果限制沿COM-159。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。
- 11D关联：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §186–188/192–196/242–243，L2739–2776、L2813–2879、L3496–3524。反事实建议经schema／controls／registration再运行，AI只提PROPOSED/DRAFT；测量结果本身无权直接建策略版本，仍新proposal→11B；也不重写11C outcome。正式研究与结果主点RSH-016–024。

#### RSH-005 复核研究产物并决定是否接受或要求修订

用途：让重要产物进入后续研究前留下明确检查结果。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §60–62/166–169/196，L1109–1140、L2510–2560、L2880–2889。
- 原文归属与关联：research artifact review，ai保存产物；COM-160/164界面，EVL-005晋升批准独立。
- 原文性质与限制：V1 candidate proposal、高影响memory synthesis、research decision推荐/要求Human Review，PENDING/APPROVED/REJECTED/REVISION_REQUESTED；具体哪些必须复核按policy，生产式draft materialize推荐require review。批准artifact不批准Champion；修订不能改原不可变artifact，后续新产物与review关联契约待11B/11E补核。多人分权排除，个人检查未自动删除。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。
- 11B关联：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §8–13/181–186/219–220，L342–442、L2725–2801、L3243–3264。AI来源默认VALIDATED并满足review，生产式流程推荐APPROVED；每proposal独立，不以AI rank决定物化，修订新artifact/proposal，不原地改。AI不能在required review缺失时自行物化。

### 研究记忆与后续建议

#### RSH-006 按发布政策建立有来源的研究记忆

用途：把通过检查的研究知识保存供后续使用。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §99–102/107–109/170–177/197，L1644–1717、L1762–1807、L2561–2655、L2890–2903。
- 原文归属与关联：research记忆语义／publication，ai可创建来源产物；COM-157界面。
- 原文性质与限制：V1记忆不是聊天dump，FINDING/HYPOTHESIS/LESSON/FAILURE_MODE/REGIME_OBSERVATION/PARAMETER_SENSITIVITY/EXECUTION_OBSERVATION/RESEARCH_DECISION/OPEN_QUESTION；DRAFT artifact不自动ACTIVE。发布检查artifact/citation有效、scope、confidence、反证及个人复核要求；可由确定代码直接生成，不强制LLM。保留SYSTEM/HUMAN/AI_SESSION创建来源、artifact/session/evidence；confidence结合证据不只模型自评。scope含策略版本、symbol/interval、时期、regime、mode/runtime等，局部经验不扩为普遍规则。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。
- 11C关联：[11C](../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §152–158/205–211，L2308–2404、L3021–3098。代际记忆复用publication policy，包含失败／不可判的原因及条件，不只收录成功候选；未运行阶段标NOT_RUN，memory仍不是指标权威。
- 11D关联：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §172–180，L2554–2663。支持／不支持均可按publication policy发布，不能决定时可OPEN_QUESTION，保留validityScope/testPlan/evidenceSet/evaluation hashes；新反证可使旧memory CONTESTED，旧评价不删。

#### RSH-007 追加修订并追溯研究记忆的历史

用途：让新结论替代旧结论时仍能回看原依据。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §102–105/110–111/129–130/180–181/197/209–210，L1694–1751、L1808–1833、L2053–2074、L2680–2701、L2890–2903、L3053–3084。
- 原文归属与关联：research记忆版本／links；COM-157检索，COM-126–140保留政策。
- 原文性质与限制：V1 revision append-only，变更须新revision与supersedes引用，旧修订不重写；entry状态ACTIVE/CONTESTED/SUPERSEDED/RETIRED。支持SUPPORTS/CONTRADICTS/REFINES/SUPERSEDES/RELATED_TO/TESTED_BY/DERIVED_FROM来源links；AI summary递归追溯原运行／evidence，不能只剩文字。正式memory no hard delete与12F受控清理需全局协调；14H RAW_TRANSCRIPT/summary类是展示分类，不等11A memoryType，RESTRICTED/ARCHIVED亦需保留层状态适配。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

#### RSH-008 标记研究记忆的重要冲突

用途：保留新反证并避免有争议结论继续被当成可靠知识。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §104–107/178–180/197，L1728–1773、L2656–2691、L2890–2903。
- 原文归属与关联：research contest语义；COM-157展示，RSH-009检索考虑status。
- 原文性质与限制：V1新证据冲突建contradiction link，重要冲突标CONTESTED；可规则检测同subject/tag下相反结构化finding，AI只建议不能单独覆盖状态。新修订才可supersede，不能以争议删除旧证据。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

#### RSH-009 检索相关记忆修订并解释匹配理由

用途：为当前问题选取有用且范围相符的知识。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §115–122/197/223，L1878–1985、L2890–2903、L3246–3260。
- 原文归属与关联：research记忆语义检索／ai context调用；COM-157搜索界面、AIR-003输入预算。
- 原文性质与限制：V1按purpose/strategy/symbol/interval/subjects/time/tags/max items有界查询，输出有序memory revisions及relevance evidence；支持结构化filter、tag、全文。推荐deterministic-first看scope匹配、status、新近、人工重要性、证据质量；不是仅semantic snippet。禁止模型任意无限请求记忆，context policy限定数量；具体排名权重未定义，不自动补算法。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

#### RSH-010 可选使用可重建的语义检索索引

用途：在需要时改善记忆查找而不改变原始知识记录。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §112–116/120/207，L1834–1905、L1940–1959、L3027–3036。
- 原文归属与关联：research派生检索，COM-100缓存／COM-157展示；ai embedding适配不成为事实权威。
- 原文性质与限制：11A V1可选vector index，不强制外部vector DB，优先PG text/JSON；启用embedding需model/config/version，可重建、semantic score仅排序特征。14H §136称未来支持，并不表示本轮已选采用或延期，保留来源表述差别。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

#### RSH-011 把AI实验建议校验为独立实验草稿

用途：把参数研究建议变成可审阅配置再进入实验流程。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §85–88/198–203，L1441–1492、L2904–2964。
- 原文归属与关联：research提案组织／application物化，experiment EXP-001–010负责正式定义与执行。
- 原文性质与限制：V1 AI可提baseline、tunable params/ranges/constraints、dataset requirements、evaluator引用／理由／evidence；先确定性验证，再个人/application显式materialize Experiment DRAFT，不直接READY/RUNNING。请求带artifactId/hash/expected review，base/schema变化拒绝，保存source artifact/session/evidenceSetHash，不能修改原版本。与07A/B正式冻结定义／预检及11E受控Job调用如何衔接待后文，不能把建议当已运行实验。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。
- 11B关联：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §14–19/171–180/222，L443–543、L2602–2724、L3286–3297。PARAMETER_SPACE range/set/grid必须交07A；先确定计数、类型／tunable／跨参数约束／统一研究条件，过大拒绝不暗截断或随机采样，不批量生成StrategyVersion。仅Experiment DRAFT，后续显式验证／启动，具体候选单计划交EVL-013。

### 假设登记、检验与反事实研究

#### RSH-012 登记可证伪假设并区分事前与事后研究

用途：说明假设是在知道哪些结果之前提出，以及什么证据会推翻它。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §5–11/29–48/181–185/211–214/231–234/241–243，L261–352、L574–856、L2664–2738、L3068–3117、L3348–3389、L3463–3524。
- 原文归属与关联：research假设登记，RSH-002维护主张，AIR-002提供context provenance，COM-158展示。
- 原文性质与限制：V1明确origin PRE_REGISTERED/POST_HOC/EXPLORATORY创建后不可偷换；confirmatory要求具体范围、可检验预测和反证条件，不能结果出来后扩大品种／周期等适用范围。Registration冻结hypothesis/testPlan/evidenceBoundary/hash，须检查目标结果未终态、未在context／metric引用中，仅registeredAt早于completedAt不够。一个active registration，变计划建新registration并supersede保留旧者；事后解释想确认，须新PRE_REGISTERED假设及独立future/holdout/OOS证据，不能把同一已见结果再确认一遍。AI只建PROPOSED/DRAFT，human/research policy核对origin/boundary/plan，review不能直接Mark Supported；外部网页或手填数字不是V1权威指标。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-013 冻结假设的检验方案与主要判据

用途：在运行前约定什么结果支持、反对或不足以判断假设。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §49–74/150–151/164–167，L857–1190、L2231–2260、L2440–2503。
- 原文归属与关联：research HypothesisTestPlan；EXP-001参数空间、EVL-021多阶段验证、RSH-016反事实研究。
- 原文性质与限制：V1可single-run、matched counterfactual、parameter-space、multi-stage validation、replication、stress。冻结baseline/interventions/conditions、primary与secondary、证据／独立复验要求、undefined策略及全部planned variants。Primary决定结论，secondary默认仅诊断，看结果后升格须新计划／事后重解释。typed已登记metric key与绝对／差值／状态／数量／覆盖率比较，无任意公式DSL；阈值来自注册计划。默认required primary undefined不可判，政策枚举另含FAIL/IGNORE_IF_SECONDARY，和§157必需指标未定义即INCONCLUSIVE的优先关系仍需明确。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-014 核验假设证据的范围、充分性与完整性

用途：避免用缺失、挑选或重复的实验结果作确认依据。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §68–79/146–149/167–176/197–201/381–385，L1098–1249、L2169–2230、L2488–2617、L2880–2939、L4626–4692。
- 原文归属与关联：research证据组装，RSH-015评价，BKT/EXP/SHD/EVL提供权威引用。
- 原文性质与限制：V1证据可来自BT、Experiment、WF Robustness、Shadow、Counterfactual及CandidateValidation，核对strategy/scope/dataset/runtime/schema/testPlan/controls；范围外仅exploratory context。充分性SUFFICIENT/INSUFFICIENT/INDETERMINATE分开；少数据不能NOT_SUPPORTED。全部required planned variants须有终态证据，PRUNED/FAILED/CANCELLED/缺项都可见，遗漏则INCONCLUSIVE除非预先optional，不只挑最好两项。独立复验须在预注册中明确不同数据范围／OOS窗／Shadow活动，重评同run不算独立；改变revision不自动证明样本统计独立，原文未完整定义重叠检测。每次评价冻结有界证据refs，不复制全量Kline/Fill。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-015 确定性评价假设并保留结论变化历史

用途：让支持、反对与无法判断来自固定规则，并能被新证据修正。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §21–28/150–176/177–180，L475–573、L2231–2617、L2618–2663。
- 原文归属与关联：research纯HypothesisEvaluation，RSH-002当前状态投影；RSH-006/008记忆与矛盾。
- 原文性质与限制：V1固定registration/evidence/evaluation definition产生相同criterion results/status/hash，无DB/AI/network/clock参与判定。充分且全部required primary支持规则通过、无required反证失败并满足复验才SUPPORTED；充分且必需判据失败为NOT_SUPPORTED；不足／不兼容／缺必需指标或variant／复验未完为INCONCLUSIVE。默认重大矛盾不可判，不以2:1多数票自动支持；NOT_SUPPORTED不证明反命题。每次新证据或新evaluator生成新immutable evaluation，不能重写原注册标准；当前状态为latest accepted evaluation投影，可由支持变不可判／不支持，旧历史保留且相关memory可CONTESTED。并发多评价的accepted选择／投影更新顺序未完整规定，不能用到达顺序隐式决定。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-016 建立并登记有明确对照条件的反事实研究

用途：把“如果改变某项会怎样”转成可运行、可审计的比较。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §80–105/186–188/215/235–243，L1250–1637、L2739–2776、L3118–3130、L3390–3524。
- 原文归属与关联：research CounterfactualStudy/Plan；RSH-004只是设想，RSH-017–020执行细分用途。
- 原文性质与限制：V1固定baseline身份与hash、interventions、controlled variables、allowed differences、downstream定义／metric／evaluation及证据要求；confirmatory目标run开始前REGISTERED，事后设计可探索但如实标origin。参数、成分、退出、fee/slippage、slice和compound各有明确类型；除声明差异其他条件相同，隐藏差异不可作为正常measured证据。一个compound一次改多变量只能对组合描述，不归因单变量。改数据／baseline／intervention看新结果须新study，原注册plan不可改；Study与结果状态独立见RSH-021/022。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-017 研究策略参数、组成成分或退出方式的影响

用途：在固定研究环境下比较具体策略变更。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §82–86/90–91/94–99/106–108/192–201，L1286–1356、L1395–1424、L1450–1544、L1638–1671、L2813–2939。
- 原文归属与关联：research干预定义；EVL-013–017按11B变更，STR-005冻结，EXP-001/003参数空间。
- 原文性质与限制：V1参数扰动、component ablation/addition、exit variant全部走typed Mutation→新DRAFT→正式冻结定义，不给Backtest临时内存patch；保持data/model/fee/slippage/capital/runtime/rules/clock/metric条件。参数范围复用Experiment DRAFT，保留所有planned候选、有序参数值／metric／undefined，不以最好一项证明普遍结论，不对未测0.35作线性插值。11D示例增删Signal component，但11B正式七种operation仅含indicator增删及signal权重／参数，没有明确component结构增删操作；映射／能力支持待定义，不能自行增枚举或把权重0等同移除。结果只可经新proposal链产生候选，不能直接物化或重写已有Candidate outcome。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-018 在明确的手续费与滑点压力下检验研究结果

用途：了解执行假设变化的影响并保持策略定义不变。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §18/87–88/100–111/202–206，L436–453、L1357–1380、L1545–1717、L2940–3010。
- 原文归属与关联：research-condition stress，TRD-028–033/BKT提供模拟模型，EVL-014禁止把条件当策略mutation。
- 原文性质与限制：V1fee/slippage水平在study plan预先冻结，只允许声明的条件维度变化；strategy definition/config、dataset/capital/runtime/rules/clock/metric等其余匹配。独立stress study，不能混进07A同条件candidate experiment并称策略改善；不改StrategyVersion。11D允许Shadow反事实，但09A V1同Campaign固定相同模型／fee/slippage，故不能推定现有Shadow支持同场不同成本压力，具体适用媒介／适配仍待明确。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-019 按冻结的数据区间或行情分组开展研究

用途：明确结论只适用于哪些数据与分类假设。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §19–20/89/121–130，L454–474、L1381–1394、L1827–1959。
- 原文归属与关联：research轻量ResearchSliceDefinition；BKT-001/006数据与时间隔离，STR-023正式指标另议。
- 原文性质与限制：V1可DATE_RANGE、预计算regime label、volatility/trend bucket，保存dataset revision、selection policy/params、ranges与sliceHash，不新建复杂regime engine。标签须披露生成方法和lookback/lookforward；使用未来信息的标签只能回顾性描述，不能宣称可部署预测器。若要在线使用须另建因果时间安全指标／信号并正式候选验证；post-run AI可看结果作解释，不回注历史策略输入。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-020 运行成对研究并核对受控变量

用途：让基线与干预的差异由同条件模拟产生。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §97–120/128–145/206–208/215–227/381–385，L1497–1826、L1920–2168、L2992–3035、L3118–3271、L4626–4692。
- 原文归属与关联：research runner编排，复用BKT/EXP/SHD公共接口，RSH-021只聚合权威指标差值。
- 原文性质与限制：V1主要媒介Backtest，也可WF；Shadow须同Campaign／同event sequence冻结COMPARATOR/CANDIDATE，启动后不动态取current Champion、不late-add intervention，第二个未来窗口不是同一次公平反事实。保存study/intervention/role/plan身份，先核controls再聚合，required runs终态才finalize；不自写下游引擎或核心metric计算。HISTORICAL_SIMULATION/FORWARD_SHADOW明确区分。14H的EVENT_LOCAL/FULL_STRATEGY_REPLAY/FULL_PORTFOLIO_REPLAY并未在11D正式执行类型中定义，不能仅凭界面示例声称三种重放已获完整契约。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-021 查看反事实测量差值及其解释限制

用途：知道改变某项后哪些指标变了，哪些结论仍不能得出。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §131–145/206–210/227–228/246–265，L1960–2168、L2992–3067、L3248–3304、L3555–3804。
- 原文归属与关联：research CounterfactualResult，COM-159展示，RSH-015另判假设是否受支持。
- 原文性质与限制：V1MEASURED要求匹配证据有效、指标可用和controls通过；不足／undefined／控制不符／缺variant为INDETERMINATE，系统失败独立FAILED_EXECUTION，取消独立。保存baseline/intervention值、typed delta、nullable deltaRate、有序证据hash与attribution；undefined不补0、ProfitFactor infinity不做NaN JSON算术，drawdown magnitude用明确metric key。不保存自动improved或causalEffect，compound不能拆单变量因果；结构化claim不允许CAUSAL_FACT，文本用模型内模拟限定语并review，不保证关键词检测能证明因果合规。结果不可变、历史／scope可查，与观察事实和AI解释区分。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-022 限制并结束反事实研究的工作量

用途：在预算不足、取消或失败时保留全部已计划研究记录。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §75–81/102–105/188–191/237–243/381–385，L1191–1285、L1576–1637、L2765–2812、L3406–3524、L4626–4692。
- 原文归属与关联：research study预算及生命周期，AIR-007/EVL-025/后续11E总体约束，COM-159入口。
- 原文性质与限制：V1有限maxInterventions/downstreamRuns/AIReviewSessions，禁止无限试阈值；预算耗尽按证据完整性收尾，未完成variants仍保留并影响INCONCLUSIVE。Study正式DRAFT/REGISTERED/RUNNING/COMPLETED/FAILED/CANCELLED，公共Cancel仅中止研究，不删证据。§102和§191把INDETERMINATE／INCONCLUSIVE写在Study结果表述里但Study enum没有，须区分Study执行状态、CounterfactualResult及HypothesisEvaluation，原文未给完整映射；不能把所有预算耗尽直接置FAILED或SUPPORTED。正式不硬删与12F受控保留清理尚待全局协调。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-023 显式复用完全兼容的已完成研究证据

用途：减少重复模拟计算且不掩盖证据来源。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §43–48/72–74/215–221，L772–856、L1153–1190、L3118–3188。
- 原文归属与关联：research evidence reuse；BKT-021有意新Run、RSH-012事前登记与RSH-014独立复验。
- 原文性质与限制：V1baseline/intervention已有immutable run在strategy hashes、research conditions、runtime、metric/evaluator要求及dataset/range完全相同时可复用并标REUSED_EXISTING；近似fee/runtime/data不同不可用，只减计算不改plan。复用不等独立replication，也不绕过pre-registration未见目标结果规则；既有baseline与confirmatory target证据具体如何区分须在注册计划明确，不能仅有兼容hash就称事前确认。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

#### RSH-024 恢复中断的假设与反事实研究

用途：从下游权威记录继续未完成汇总并避免重复运行。

- V1 来源：[11D](../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §222–240/244–245/384–385，L3189–3462、L3525–3554、L4671–4692。
- 原文归属与关联：research runner恢复／评价服务，COM-085/086/093持久任务与审计基础。
- 原文性质与限制：V1WorkKey绑定study/plan/role/intervention/runType，重复scheduler不建双authoritative run；重启恢复registered study、下游running refs、pending aggregation/evaluation，公共API reconciliation可重建状态。事务不包AI／Backtest／Shadow执行；注册plan／已用evidence／evaluation／terminal result不可改，audit追加。注册替代与历史评价保留，恢复不补手工metric或虚构成功；跨模块work与计数的原子细节仍实现约束，非本轮运行验证。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E及全局仍缺。讨论：未讨论。

## C. 必要关联与待核实

- 11B/C候选生成／验证已补关联；11D假设／反事实已全文；11E编排仍缺；14H状态与目录是示例，需以专项契约核对映射。11A只读工具与后续研究Job创建的自治边界、正式不硬删记录与12F受控purge层次仍未裁决。
- 11D与11B的成分增删operation、14H三类重放显示与正式媒介、Shadow同模型与成本压力研究、undefined政策优先级和Study/Result状态映射均已记录于RSH-013/017/018/020/022；不补造实现契约。
- 11A非目标的多agent swarm、无界外网研究、自动代码／部署、RL/fine-tuning/custom training、Live在线模型等保留来源边界，不据旧非目标裁决个人产品去留。跨模块安全／审计／凭据沿COMMON-REVIEW，不重复建立功能号。

## D. 讨论位置

本轮仅提取，尚无用户逐点答复。按STATE继续准备，前四步未达标前不呈现首卡。
