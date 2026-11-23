# research 功能讨论稿

## A. 模块简介

用途：组织问题、证据、复核和可复用研究知识，保留矛盾及适用范围。ai负责模型调用／产物生成，research按11A §7拥有question、evidence composition、artifact review、memory semantics及cross-run lineage；11D假设与反事实已全文提取，11E编排已全文，15O旧实施已对照，本组必要关联／归属／可讨论性已核，具体差异见C。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`。11A L1–4865全文及14H界面已读；11B/C已补必要关联，11D全文，11E全文已提取，本组已完成第4步复核，全局结果见[INVENTORY](../INVENTORY.md)。DIR-001个人本地方向有效，全部具体功能未讨论，无批准方案或开发授权。

## B. 功能树

### 问题、证据与复核

#### RSH-001 记录研究问题及其进展

用途：保存为何开展研究和问题是否得到回答。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §7–8/97–98/175–177，L274–309、L1613–1643、L2624–2655。
- 原文归属与关联：research问题语义；AIR-001可关联question，COM-155显示会话目标。
- 原文性质与限制：V1 question含scope/subjects/priority与来源，OPEN/IN_RESEARCH/ANSWERED/INCONCLUSIVE/CLOSED；研究方向为何运行／暂停／改变作为ResearchDecision记忆，不能与StrategyDecision交易规则混淆。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### RSH-002 提出可检验假设并保留支持与反对证据

用途：防止研究只积累有利故事或由AI自己确认正确。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §81–84，L1379–1440。
- 原文归属与关联：research假设；COM-158展示，11D详规见RSH-012–024。
- 原文性质与限制：11A提供PROPOSED/TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE/RETIRED及statement/rationale/prediction/experiment/supporting/contradicting evidence。AI只能提出PROPOSED，后续实际Experiment/WF/Shadow证据才更新研究状态。14H的UNDER_TEST/INDETERMINATE/SUPERSEDED并非同一命名，11D已明确沿用11A，14H显示映射仍须适配，未擅自合并。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11C关联：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §212–220，L3099–3190。候选证据可关联多假设／问题，假设也可跨候选；由evidence evaluation服务更新TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE，保留dataset/symbol/interval/runtime/policy范围，非AI直接设置；11D已确认沿用11A的正式状态，14H显示命名仍需适配。
- 11D关联：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §5–36/172–176，L261–691、L2554–2617。正式沿用11A PROPOSED/TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE/RETIRED；TESTING须immutable registration。包含8类性能／稳健性／行为／成分／参数／执行敏感性／regime／失败主张，falsifiable且限定scope。14H的SUPERSEDED不能直接当本假设退役，11D是registration有SUPERSEDED；当前结论来自latest accepted evaluation，详见RSH-012–015。

#### RSH-003 记录有范围和质量依据的研究发现

用途：让研究结论保留适用范围与证据强弱。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §131–135，L2075–2143。
- 原文归属与关联：research findings／证据组合；各计算器提供源事实，COM-156/157展示。
- 原文性质与限制：V1 finding关联scope/confidence/反证及hash；证据质量结构化看来源完整、样本充分、OOS／Shadow支持和可复现性，不接受AI总分87/100作为权威。AI可解释候选差异，不能自行给出正式winner／晋升排名。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### RSH-004 提出附验证路径的研究建议与反事实设想

用途：把尚未观测的推测转成可继续调查的方向。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §69–71/136–141，L1223–1254、L2144–2230。
- 原文归属与关联：research建议；AI可生成文本／typed内容，11D正式反事实见RSH-016–024，COM-159展示。
- 原文性质与限制：V1建议关联目标、理由、证据、信息收益、风险及validation path，动作如实验/WF/Shadow、review参数、多收数据、candidate draft、查异常或NO_ACTION；推荐不直接执行，须独立application/个人动作。阈值／信号成分／费率等what-if未实际跑时只能COUNTERFACTUAL_HYPOTHESIS，不能报measured result；实际Backtest/Experiment结果才是测量证据，因果限制沿COM-159。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11D关联：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §186–188/192–196/242–243，L2739–2776、L2813–2879、L3496–3524。反事实建议经schema／controls／registration再运行，AI只提PROPOSED/DRAFT；测量结果本身无权直接建策略版本，仍新proposal→11B；也不重写11C outcome。正式研究与结果主点RSH-016–024。

#### RSH-005 复核研究产物并决定是否接受或要求修订

用途：让重要产物进入后续研究前留下明确检查结果。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §60–62/166–169/196，L1109–1140、L2510–2560、L2880–2889。
- 原文归属与关联：research artifact review，ai保存产物；COM-160/164界面，EVL-005晋升批准独立。
- 原文性质与限制：V1 candidate proposal、高影响memory synthesis、research decision推荐/要求Human Review，PENDING/APPROVED/REJECTED/REVISION_REQUESTED；具体哪些必须复核按policy，生产式draft materialize推荐require review。批准artifact不批准Champion；修订不能改原不可变artifact，11B已要求新artifact/proposal，11E继续Gate与artifact review分别核对，见本点关联。多人分权排除，个人检查未自动删除。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11B关联：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §8–13/181–186/219–220，L342–442、L2725–2801、L3243–3264。AI来源默认VALIDATED并满足review，生产式流程推荐APPROVED；每proposal独立，不以AI rank决定物化，修订新artifact/proposal，不原地改。AI不能在required review缺失时自行物化。
- 11E关联：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §85–94/149–152/216–217，L1433–1567、L2250–2287、L2990–3007。Run继续门RSH-029与artifact review可关联但不混为同一批准；subject/evidence/hash变更不能复用旧gate，memory自动或个人发布由显式profile且仍遵11A publication。

### 研究记忆与后续建议

#### RSH-006 按发布政策建立有来源的研究记忆

用途：把通过检查的研究知识保存供后续使用。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §99–102/107–109/170–177/197，L1644–1717、L1762–1807、L2561–2655、L2890–2903。
- 原文归属与关联：research记忆语义／publication，ai可创建来源产物；COM-157界面。
- 原文性质与限制：V1记忆不是聊天dump，FINDING/HYPOTHESIS/LESSON/FAILURE_MODE/REGIME_OBSERVATION/PARAMETER_SENSITIVITY/EXECUTION_OBSERVATION/RESEARCH_DECISION/OPEN_QUESTION；DRAFT artifact不自动ACTIVE。发布检查artifact/citation有效、scope、confidence、反证及个人复核要求；可由确定代码直接生成，不强制LLM。保留SYSTEM/HUMAN/AI_SESSION创建来源、artifact/session/evidence；confidence结合证据不只模型自评。scope含策略版本、symbol/interval、时期、regime、mode/runtime等，局部经验不扩为普遍规则。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11C关联：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §152–158/205–211，L2308–2404、L3021–3098。代际记忆复用publication policy，包含失败／不可判的原因及条件，不只收录成功候选；未运行阶段标NOT_RUN，memory仍不是指标权威。
- 11D关联：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §172–180，L2554–2663。支持／不支持均可按publication policy发布，不能决定时可OPEN_QUESTION，保留validityScope/testPlan/evidenceSet/evaluation hashes；新反证可使旧memory CONTESTED，旧评价不删。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §55–66/239–240，L1404–1610、L4282–4309。版本化MemoryPublicationPolicy显式允许时，BOUNDED_AUTONOMOUS可发布validated、immutable evidence、scope明确的记忆；是否需个人复核按该policy及profile，不能自动免掉原required review。
- 12B关联：[12B](../../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §148–150，L2063–2092。memory validator拒绝或脱敏已知secret patterns，研究工具无秘密能力；这不授予覆盖既有immutable记忆／evidence hash权，已发布资料的隐私处置仍沿COM-137/138等正式生命周期，模式匹配不当绝对无泄漏保证。

#### RSH-007 追加修订并追溯研究记忆的历史

用途：让新结论替代旧结论时仍能回看原依据。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §102–105/110–111/129–130/180–181/197/209–210，L1694–1751、L1808–1833、L2053–2074、L2680–2701、L2890–2903、L3053–3084。
- 原文归属与关联：research记忆版本／links；COM-157检索，COM-126–140保留政策。
- 原文性质与限制：V1 revision append-only，变更须新revision与supersedes引用，旧修订不重写；entry状态ACTIVE/CONTESTED/SUPERSEDED/RETIRED。支持SUPPORTS/CONTRADICTS/REFINES/SUPERSEDES/RELATED_TO/TESTED_BY/DERIVED_FROM来源links；AI summary递归追溯原运行／evidence，不能只剩文字。正式memory no hard delete与12F受控清理的对象／引用保护适配仍有缺口，层次已在C对照；14H RAW_TRANSCRIPT/summary类是展示分类，不等11A memoryType，RESTRICTED/ARCHIVED亦需保留层状态适配。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### RSH-008 标记研究记忆的重要冲突

用途：保留新反证并避免有争议结论继续被当成可靠知识。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §104–107/178–180/197，L1728–1773、L2656–2691、L2890–2903。
- 原文归属与关联：research contest语义；COM-157展示，RSH-009检索考虑status。
- 原文性质与限制：V1新证据冲突建contradiction link，重要冲突标CONTESTED；可规则检测同subject/tag下相反结构化finding，AI只建议不能单独覆盖状态。新修订才可supersede，不能以争议删除旧证据。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### RSH-009 检索相关记忆修订并解释匹配理由

用途：为当前问题选取有用且范围相符的知识。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §115–122/197/223，L1878–1985、L2890–2903、L3246–3260。
- 原文归属与关联：research记忆语义检索／ai context调用；COM-157搜索界面、AIR-003输入预算。
- 原文性质与限制：V1按purpose/strategy/symbol/interval/subjects/time/tags/max items有界查询，输出有序memory revisions及relevance evidence；支持结构化filter、tag、全文。推荐deterministic-first看scope匹配、status、新近、人工重要性、证据质量；不是仅semantic snippet。禁止模型任意无限请求记忆，context policy限定数量；具体排名权重未定义，不自动补算法。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。

#### RSH-010 可选使用可重建的语义检索索引

用途：在需要时改善记忆查找而不改变原始知识记录。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §112–116/120/207，L1834–1905、L1940–1959、L3027–3036。
- 原文归属与关联：research派生检索，COM-100缓存／COM-157展示；ai embedding适配不成为事实权威。
- 原文性质与限制：11A V1可选vector index，不强制外部vector DB，优先PG text/JSON；启用embedding需model/config/version，可重建、semantic score仅排序特征。14H §136称未来支持，并不表示本轮已选采用或延期，保留来源表述差别。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §67–69/261，L1611–1657、L4673–4684。§68/验收清单称vector可选，§261又称未来实现；保留11A可选与14H未来的来源差异，SQL-backed结构化检索为明确基线，不据此裁决延期。

#### RSH-011 把AI实验建议校验为独立实验草稿

用途：把参数研究建议变成可审阅配置再进入实验流程。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §85–88/198–203，L1441–1492、L2904–2964。
- 原文归属与关联：research提案组织／application物化，experiment EXP-001–010负责正式定义与执行。
- 原文性质与限制：V1 AI可提baseline、tunable params/ranges/constraints、dataset requirements、evaluator引用／理由／evidence；先确定性验证，再个人/application显式materialize Experiment DRAFT，不直接READY/RUNNING。请求带artifactId/hash/expected review，base/schema变化拒绝，保存source artifact/session/evidenceSetHash，不能修改原版本。后续沿EXP-001–014的定义／计数／验证／正式启动和RSH-028/033权限检查，不能把建议当已运行实验。
- 证据：11A全文已提取，14H界面已关联；11A–E及15O相关正文已读提取，本组必要关联／归属／可讨论性已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11B关联：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §14–19/171–180/222，L443–543、L2602–2724、L3286–3297。PARAMETER_SPACE range/set/grid必须交07A；先确定计数、类型／tunable／跨参数约束／统一研究条件，过大拒绝不暗截断或随机采样，不批量生成StrategyVersion。仅Experiment DRAFT，后续显式验证／启动，具体候选单计划交EVL-013。

### 假设登记、检验与反事实研究

#### RSH-012 登记可证伪假设并区分事前与事后研究

用途：说明假设是在知道哪些结果之前提出，以及什么证据会推翻它。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §5–11/29–48/181–185/211–214/231–234/241–243，L261–352、L574–856、L2664–2738、L3068–3117、L3348–3389、L3463–3524。
- 原文归属与关联：research假设登记，RSH-002维护主张，AIR-002提供context provenance，COM-158展示。
- 原文性质与限制：V1明确origin PRE_REGISTERED/POST_HOC/EXPLORATORY创建后不可偷换；confirmatory要求具体范围、可检验预测和反证条件，不能结果出来后扩大品种／周期等适用范围。Registration冻结hypothesis/testPlan/evidenceBoundary/hash，须检查目标结果未终态、未在context／metric引用中，仅registeredAt早于completedAt不够。一个active registration，变计划建新registration并supersede保留旧者；事后解释想确认，须新PRE_REGISTERED假设及独立future/holdout/OOS证据，不能把同一已见结果再确认一遍。AI只建PROPOSED/DRAFT，human/research policy核对origin/boundary/plan，review不能直接Mark Supported；外部网页或手填数字不是V1权威指标。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-013 冻结假设的检验方案与主要判据

用途：在运行前约定什么结果支持、反对或不足以判断假设。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §49–74/150–151/164–167，L857–1190、L2231–2260、L2440–2503。
- 原文归属与关联：research HypothesisTestPlan；EXP-001参数空间、EVL-021多阶段验证、RSH-016反事实研究。
- 原文性质与限制：V1可single-run、matched counterfactual、parameter-space、multi-stage validation、replication、stress。冻结baseline/interventions/conditions、primary与secondary、证据／独立复验要求、undefined策略及全部planned variants。Primary决定结论，secondary默认仅诊断，看结果后升格须新计划／事后重解释。typed已登记metric key与绝对／差值／状态／数量／覆盖率比较，无任意公式DSL；阈值来自注册计划。默认required primary undefined不可判，政策枚举另含FAIL/IGNORE_IF_SECONDARY，和§157必需指标未定义即INCONCLUSIVE的优先关系仍需明确。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-014 核验假设证据的范围、充分性与完整性

用途：避免用缺失、挑选或重复的实验结果作确认依据。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §68–79/146–149/167–176/197–201/381–385，L1098–1249、L2169–2230、L2488–2617、L2880–2939、L4626–4692。
- 原文归属与关联：research证据组装，RSH-015评价，BKT/EXP/SHD/EVL提供权威引用。
- 原文性质与限制：V1证据可来自BT、Experiment、WF Robustness、Shadow、Counterfactual及CandidateValidation，核对strategy/scope/dataset/runtime/schema/testPlan/controls；范围外仅exploratory context。充分性SUFFICIENT/INSUFFICIENT/INDETERMINATE分开；少数据不能NOT_SUPPORTED。全部required planned variants须有终态证据，PRUNED/FAILED/CANCELLED/缺项都可见，遗漏则INCONCLUSIVE除非预先optional，不只挑最好两项。独立复验须在预注册中明确不同数据范围／OOS窗／Shadow活动，重评同run不算独立；改变revision不自动证明样本统计独立，原文未完整定义重叠检测。每次评价冻结有界证据refs，不复制全量Kline/Fill。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-015 确定性评价假设并保留结论变化历史

用途：让支持、反对与无法判断来自固定规则，并能被新证据修正。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §21–28/150–176/177–180，L475–573、L2231–2617、L2618–2663。
- 原文归属与关联：research纯HypothesisEvaluation，RSH-002当前状态投影；RSH-006/008记忆与矛盾。
- 原文性质与限制：V1固定registration/evidence/evaluation definition产生相同criterion results/status/hash，无DB/AI/network/clock参与判定。充分且全部required primary支持规则通过、无required反证失败并满足复验才SUPPORTED；充分且必需判据失败为NOT_SUPPORTED；不足／不兼容／缺必需指标或variant／复验未完为INCONCLUSIVE。默认重大矛盾不可判，不以2:1多数票自动支持；NOT_SUPPORTED不证明反命题。每次新证据或新evaluator生成新immutable evaluation，不能重写原注册标准；当前状态为latest accepted evaluation投影，可由支持变不可判／不支持，旧历史保留且相关memory可CONTESTED。并发多评价的accepted选择／投影更新顺序未完整规定，不能用到达顺序隐式决定。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §143–166，L2819–3188。再次明确confirmatory先registration/testPlan再run，out-of-scope只能探索背景，required undefined/missing variant/replication incomplete/material contradiction均可INCONCLUSIVE；保留11D undefined FAIL政策的优先级差异，不因实施摘要而静默改写专项。

#### RSH-016 建立并登记有明确对照条件的反事实研究

用途：把“如果改变某项会怎样”转成可运行、可审计的比较。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §80–105/186–188/215/235–243，L1250–1637、L2739–2776、L3118–3130、L3390–3524。
- 原文归属与关联：research CounterfactualStudy/Plan；RSH-004只是设想，RSH-017–020执行细分用途。
- 原文性质与限制：V1固定baseline身份与hash、interventions、controlled variables、allowed differences、downstream定义／metric／evaluation及证据要求；confirmatory目标run开始前REGISTERED，事后设计可探索但如实标origin。参数、成分、退出、fee/slippage、slice和compound各有明确类型；除声明差异其他条件相同，隐藏差异不可作为正常measured证据。一个compound一次改多变量只能对组合描述，不归因单变量。改数据／baseline／intervention看新结果须新study，原注册plan不可改；Study与结果状态独立见RSH-021/022。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-017 研究策略参数、组成成分或退出方式的影响

用途：在固定研究环境下比较具体策略变更。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §82–86/90–91/94–99/106–108/192–201，L1286–1356、L1395–1424、L1450–1544、L1638–1671、L2813–2939。
- 原文归属与关联：research干预定义；EVL-013–017按11B变更，STR-005冻结，EXP-001/003参数空间。
- 原文性质与限制：V1参数扰动、component ablation/addition、exit variant全部走typed Mutation→新DRAFT→正式冻结定义，不给Backtest临时内存patch；保持data/model/fee/slippage/capital/runtime/rules/clock/metric条件。参数范围复用Experiment DRAFT，保留所有planned候选、有序参数值／metric／undefined，不以最好一项证明普遍结论，不对未测0.35作线性插值。11D示例增删Signal component，但11B正式七种operation仅含indicator增删及signal权重／参数，没有明确component结构增删操作；映射／能力支持待定义，不能自行增枚举或把权重0等同移除。结果只可经新proposal链产生候选，不能直接物化或重写已有Candidate outcome。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-018 在明确的手续费与滑点压力下检验研究结果

用途：了解执行假设变化的影响并保持策略定义不变。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §18/87–88/100–111/202–206，L436–453、L1357–1380、L1545–1717、L2940–3010。
- 原文归属与关联：research-condition stress，TRD-028–033/BKT提供模拟模型，EVL-014禁止把条件当策略mutation。
- 原文性质与限制：V1fee/slippage水平在study plan预先冻结，只允许声明的条件维度变化；strategy definition/config、dataset/capital/runtime/rules/clock/metric等其余匹配。独立stress study，不能混进07A同条件candidate experiment并称策略改善；不改StrategyVersion。11D允许Shadow反事实，但09A V1同Campaign固定相同模型／fee/slippage，故不能推定现有Shadow支持同场不同成本压力，具体适用媒介／适配仍待明确。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-019 按冻结的数据区间或行情分组开展研究

用途：明确结论只适用于哪些数据与分类假设。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §19–20/89/121–130，L454–474、L1381–1394、L1827–1959。
- 原文归属与关联：research轻量ResearchSliceDefinition；BKT-001/006数据与时间隔离，STR-023正式指标另议。
- 原文性质与限制：V1可DATE_RANGE、预计算regime label、volatility/trend bucket，保存dataset revision、selection policy/params、ranges与sliceHash，不新建复杂regime engine。标签须披露生成方法和lookback/lookforward；使用未来信息的标签只能回顾性描述，不能宣称可部署预测器。若要在线使用须另建因果时间安全指标／信号并正式候选验证；post-run AI可看结果作解释，不回注历史策略输入。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-020 运行成对研究并核对受控变量

用途：让基线与干预的差异由同条件模拟产生。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §97–120/128–145/206–208/215–227/381–385，L1497–1826、L1920–2168、L2992–3035、L3118–3271、L4626–4692。
- 原文归属与关联：research runner编排，复用BKT/EXP/SHD公共接口，RSH-021只聚合权威指标差值。
- 原文性质与限制：V1主要媒介Backtest，也可WF；Shadow须同Campaign／同event sequence冻结COMPARATOR/CANDIDATE，启动后不动态取current Champion、不late-add intervention，第二个未来窗口不是同一次公平反事实。保存study/intervention/role/plan身份，先核controls再聚合，required runs终态才finalize；不自写下游引擎或核心metric计算。HISTORICAL_SIMULATION/FORWARD_SHADOW明确区分。14H的EVENT_LOCAL/FULL_STRATEGY_REPLAY/FULL_PORTFOLIO_REPLAY并未在11D正式执行类型中定义，不能仅凭界面示例声称三种重放已获完整契约。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-021 查看反事实测量差值及其解释限制

用途：知道改变某项后哪些指标变了，哪些结论仍不能得出。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §131–145/206–210/227–228/246–265，L1960–2168、L2992–3067、L3248–3304、L3555–3804。
- 原文归属与关联：research CounterfactualResult，COM-159展示，RSH-015另判假设是否受支持。
- 原文性质与限制：V1MEASURED要求匹配证据有效、指标可用和controls通过；不足／undefined／控制不符／缺variant为INDETERMINATE，系统失败独立FAILED_EXECUTION，取消独立。保存baseline/intervention值、typed delta、nullable deltaRate、有序证据hash与attribution；undefined不补0、ProfitFactor infinity不做NaN JSON算术，drawdown magnitude用明确metric key。不保存自动improved或causalEffect，compound不能拆单变量因果；结构化claim不允许CAUSAL_FACT，文本用模型内模拟限定语并review，不保证关键词检测能证明因果合规。结果不可变、历史／scope可查，与观察事实和AI解释区分。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-022 限制并结束反事实研究的工作量

用途：在预算不足、取消或失败时保留全部已计划研究记录。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §75–81/102–105/188–191/237–243/381–385，L1191–1285、L1576–1637、L2765–2812、L3406–3524、L4626–4692。
- 原文归属与关联：research study预算及生命周期，AIR-007/EVL-025局部及RSH-030总体约束，COM-159入口。
- 原文性质与限制：V1有限maxInterventions/downstreamRuns/AIReviewSessions，禁止无限试阈值；预算耗尽按证据完整性收尾，未完成variants仍保留并影响INCONCLUSIVE。Study正式DRAFT/REGISTERED/RUNNING/COMPLETED/FAILED/CANCELLED，公共Cancel仅中止研究，不删证据。§102和§191把INDETERMINATE／INCONCLUSIVE写在Study结果表述里但Study enum没有，须区分Study执行状态、CounterfactualResult及HypothesisEvaluation，原文未给完整映射；不能把所有预算耗尽直接置FAILED或SUPPORTED。正式不硬删与12F受控保留清理的对象／引用保护适配仍有缺口，层次已在C对照。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-023 显式复用完全兼容的已完成研究证据

用途：减少重复模拟计算且不掩盖证据来源。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §43–48/72–74/215–221，L772–856、L1153–1190、L3118–3188。
- 原文归属与关联：research evidence reuse；BKT-021有意新Run、RSH-012事前登记与RSH-014独立复验。
- 原文性质与限制：V1baseline/intervention已有immutable run在strategy hashes、research conditions、runtime、metric/evaluator要求及dataset/range完全相同时可复用并标REUSED_EXISTING；近似fee/runtime/data不同不可用，只减计算不改plan。复用不等独立replication，也不绕过pre-registration未见目标结果规则；既有baseline与confirmatory target证据具体如何区分须在注册计划明确，不能仅有兼容hash就称事前确认。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-024 恢复中断的假设与反事实研究

用途：从下游权威记录继续未完成汇总并避免重复运行。

- V1 来源：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §222–240/244–245/384–385，L3189–3462、L3525–3554、L4671–4692。
- 原文归属与关联：research runner恢复／评价服务，COM-085/086/093持久任务与审计基础。
- 原文性质与限制：V1WorkKey绑定study/plan/role/intervention/runType，重复scheduler不建双authoritative run；重启恢复registered study、下游running refs、pending aggregation/evaluation，公共API reconciliation可重建状态。事务不包AI／Backtest／Shadow执行；注册plan／已用evidence／evaluation／terminal result不可改，audit追加。注册替代与历史评价保留，恢复不补手工metric或虚构成功；跨模块work与计数的原子细节仍实现约束，非本轮运行验证。
- 证据：11D全文已提取，11A/B/C和14H必要关联已核；11E已提取，15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

### 长期研究计划与受控自动编排

#### RSH-025 管理长期研究目标与研究计划容器

用途：把多次执行组织在明确的问题、范围和停止定义下。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §6–17/268–270/298/307，L310–495、L3568–3604、L3975–3982、L4061–4101。
- 原文归属与关联：research Program/Objective；RSH-001问题，RSH-026流程、RSH-027具体Run，COM-161界面。
- 原文性质与限制：V1Program是长期目标容器，DRAFT/ACTIVE/PAUSED/COMPLETED/CANCELLED/ARCHIVED不同于单次Run；可创建／激活／暂停／归档，绑定workflow和能力配置。研究目标可回答问题、形成有界候选证据或完成登记研究，不能把赚钱／晋升／启Live当自动终点动作。同语义Program不强制唯一。可预置候选改进、失败分析、参数敏感性、执行压力、Shadow后续模板，但模板须映射显式版本workflow，没有隐藏循环。Program ACTIVE不自动无限创建Run，具体开始RSH-027/040。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-026 编辑并校验版本化的研究流程图

用途：在执行前看清步骤、依赖、分支和合法终点。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §18–34/255–257/271–274/299–300/448–453，L496–760、L3420–3441、L3605–3650、L3983–4000、L5301–5360。
- 原文归属与关联：research WorkflowDefinition/Version；AIR-011只提计划，正式校验与编译归本点。
- 原文性质与限制：V1普通有界图为DAG，循环只经有限ITERATION_CONTROLLER；typed节点和dependency条件来自registry，无任意表达式／代码，required outputs须可消费、Human Gate可达且有terminal path。激活前验证权限、预算／迭代／嵌套上限、无生产能力，ACTIVE不可改，新version仅新Run用。可确定性编译拓扑／控制器／权限预算／terminal规则为immutable snapshot，编译不执行。AI可提出下一步而每Run仅一个frozen workflowVersion；如何把动态proposal纳入已冻图／iteration子图并形成可回放snapshot，原文未完整定义，不推定允许热改ACTIVE。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-027 冻结一次研究执行的输入并显式启动

用途：让实际运行使用确定的流程、权限、预算和证据。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §9–14/35–45/119–129/261–267/275–276/300–305，L358–451、L761–890、L1879–2010、L3472–3567、L3651–3679、L3991–4040。
- 原文归属与关联：research Run与任务结果绑定；COM-161展示，RSH-032调度、RSH-039最终结果。
- 原文性质与限制：V1创建／校验Run时取active workflow/profile，冻结budget、objective、subjects与初始证据，compile并过boundary，READY后显式Start。每Run一个version，任务启动前exact refs/hashes，不在执行中跟随latest Champion/metric/version；输出type/schema/hash不匹配不得消费，source变更block并review/fail。Task COMPLETED/Result SUCCESS是完成研究任务，不等于下游假设SUPPORTED或候选PASS；未选分支才SKIPPED，required不能无记录消失。Run COMPLETED代表合法研究终点，FAILED是workflow系统／完整性问题，WAITING_HUMAN与WAITING_EXTERNAL分别记录。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-028 配置自动研究的能力范围与自治程度

用途：决定哪些研究步骤可自动继续，哪些需个人确认。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §69–84/199–217/284–290，L1212–1432、L2798–3007、L3766–3856。
- 原文归属与关联：research能力配置，COM-054自动化上限；多人角色组织分工按DIR-001排除，个人确认RSH-029。
- 原文性质与限制：V1正式ASSISTED仅分析建议、执行研究动作人工启动；SUPERVISED可自动确定性研究但AI下一步需HumanGate；BOUNDED_AUTONOMOUS在已冻workflow/profile/budget/gate内规划和执行。允许task/tool/subject范围、嵌套和并发明确配置，Policy不等默认允许；freeze默认HumanGate，生产晋升／Champion／Live/Risk/Arm/部署永不属于这些研究级别。ACTIVE profile不可改，运行中不扩权，可沿旧snapshot或暂停另建Run；紧急限制overlay只收紧。14H MANUAL/ASSISTED示例与正式三级需明确适配，不凭名字自动映射或建立多用户权限系统。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-029 批准或拒绝绑定具体对象的研究继续请求

用途：在研究推进前确认准确对象、证据和本次后果。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §85–94/185–186/286–290/302/327–329，L1433–1567、L2653–2672、L3807–3856、L4009–4018、L4338–4374。
- 原文归属与关联：research HumanGate；RSH-005产物review、RSH-012假设登记、EVL-005生产批准各有独立语义。
- 原文性质与限制：V1Gate可覆盖AI计划、假设登记、实验草稿、变更物化、候选冻结、下一轮或记忆发布；PENDING/APPROVED/REJECTED/EXPIRED/CANCELLED，required gate只能HUMAN。批准绑定exact gate/subject/evidence hashes且默认一次对象状态使用，变更或过期无效，不转授新版本，超时等待或按policy正常停，不能自动同意。相同task/subject一个pending，拒绝说明理由。研究gate不批准Promotion/Live/Risk；旧requiredRole不继承多人分工，仍需保留个人来源与必要确认。并发批准消费与下游动作的原子契约未完整展开，不能凭UI批准假定动作已完成。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §190–193，L3582–3647。gate示例为计划／freeze／高成本／Shadow准入／记忆发布，需不需要由profile明确；HUMAN决定精确decisionScopeHash，依赖变化重建Gate，不把批准迁给改变后的任务。

#### RSH-030 统一限制研究任务、模型与子流程的预算

用途：防止并发或嵌套研究绕过个人设置的消耗上限。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §95–105/114–118/183–184/221/303，L1568–1710、L1826–1878、L2633–2652、L3036–3047、L4019–4024。
- 原文归属与关联：research顶层预算；AIR-007模型、EVL-025演化、RSH-022反事实局部预算，COM-163展示。
- 原文性质与限制：V1Run冻结totalTasks/iterations/AI invocations/tokens/estimatedCost及各类研究运行／mutation/freeze/可选墙钟限制；至少总任务／迭代／AI调用／BT／mutation有限。dispatch前原子reserve防超额，未启动释放，authoritative started消费，重启不能重复消费；child workflow从parent预留扣减不获新整套预算，可另限tool invocations。预算耗尽可正常收尾COMPLETED，估算成本是运行上限不参与策略评价。多层局部预算与parent具体归属／退款按资源policy仍需明确；11A未知价格／tokens的外部计费上限问题未因此自动解决。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-031 在明确迭代边界继续研究或正常结束

用途：让自动研究有有限轮次，并允许没有新候选的结论。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §106–118/130–136/314，L1711–1878、L2011–2105、L4181–4192。
- 原文归属与关联：research迭代控制；EVL-026/027是候选代际内层，COM-161/163显示。
- 原文性质与限制：V1显式context→analysis→bounded execution→evidence→review→next-step边界后才迭代+1，不允许AI递归自调用绕计数。嵌套depth有限，推荐≤2仅配置建议不是已批准默认。终点含目标完成、无后续动作、预算／代数耗尽、无新语义候选、证据不可判待新数据、个人拒绝／停止、runtime/权限/流程变化、系统失败或取消；可问题回答／不支持假设／更多数据结束，不强迫产出候选。纯controller只按budget/stop/next-step判定，不隐藏直连模型。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-032 按依赖和资源额度调度研究任务

用途：让多个研究计划有序运行，同时保护行情与交易所需资源。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §35–45/153–160/191–198/242–254/309–314/448–453，L761–890、L2288–2388、L2720–2797、L3283–3419、L4118–4192、L5301–5360。
- 原文归属与关联：research dispatcher；COM-078/085等通用Job基础，具体BKT/EXP/SHD不重复实现。
- 原文性质与限制：V1任务区分deterministic、AI、external、human及control，依赖typed条件满足再READY，资源不足可等待；仅明确不选分支才SKIPPED。各worker/DB查询有界，优先级由workflow/个人/policy而非AI自改，同priority按run/task/iteration ordinal稳定；多Program有限公平调度、全局quota和分离pools，Live核心优先，研究间公平不意味着抢占Live。Shadow自身fairness/event barrier不可当普通并行任务改写。原子claim/可选lease及下游idempotency，WAITING_EXTERNAL或Gate持久等待不占线程；每tick/graph/查询有界，无任务不忙循环。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-033 控制并追溯每次研究工具调用

用途：确认模型请求的工具在范围内，且拒绝记录与执行结果可查。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §61–68/137–152/199–225/233–241/317–318，L1079–1211、L2106–2287、L2798–3087、L3189–3282、L4211–4233。
- 原文归属与关联：research工具registry/gateway与审计；AIR-001/002/006会话／上下文／产物，COM-162界面。
- 原文性质与限制：V1显式版本化registry只含read evidence、research draft/write/execution/memory等能力。每次先schema/scope/subject/permission/budget/gate/boundary检查再ALLOW执行，未知一律DENY且记录原因；返回schema/hash验证、脱敏，大输出ref+hash。工具不能直接写StrategyVersion，须11B受控命令；候选freeze也须profile与正式命令；不能下／撤Live单、启Live、改风险／Champion／生产批准、shell/SQL/secret/部署/删审计。模型层不直调adapter，所有AI任务走冻结context的AIResearchSession。11A §187–193仅只读模型工具，11E增加受profile限制研究写／启动工具；11E明确新能力但未完整写明session/toolPolicy协商或切换机制，不能默认给既有11A会话扩权。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §70–93/318–321，L1658–2040、L5723–5775。明确注册READ_EVIDENCE/CREATE_RESEARCH_DRAFT/START_RESEARCH_RUN/REVIEW_RESEARCH_RESULT/WRITE_RESEARCH_MEMORY及三类副作用，只可用冻结profile子集，AI不能安装／注册／启用工具。模型产物及context文本不授予权限，schema/scope拒绝SQL/path/shell注入；15O仍未详述旧只读session与新研究执行profile之间的协商，不能隐式扩权。
- 12A关联：[12A](../../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §38–45/88–99/138–145/166–170，L838–955、L1561–1767、L2340–2445、L2688–2756。12A正式actor ceiling额外限制工具：AI_SESSION最多read/create/propose/draft，AUTOMATION可受界限运行研究引擎；11E含execute的统一registry不意味着每种actor均可调用，需明确实际调用者和委托交集。11A只读session与11E研究write/execute协商仍缺全契约，12A给权限上限但未补全部session快照和动态计划接口。

#### RSH-034 立即收紧研究自动化并显示越界尝试

用途：在研究异常时阻止更多规划或新执行而不扩大能力。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §81–84/226–232/307/331，L1388–1432、L3088–3188、L4061–4101、L4391–4400。
- 原文归属与关联：research ResearchSafetyOverlay；COM-162/046显示与告警，TRD运行控制独立。
- 原文性质与限制：V1NORMAL/BLOCK_AI_PLANNING/BLOCK_NEW_RESEARCH_EXECUTION/PAUSE_ALL只限制不放宽。越界先deny、audit和research告警，重复越界可阻AI规划；不存在已执行后再补授权。研究越界未产生生产副作用时默认不直接Kill Live，共享核心完整性怀疑另交10D/system safety。overlay对已发出的子任务如何取消／等待的细节须与RSH-035/036一致，不能假定收紧等于回滚已完成研究。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 12A关联：[12A](../../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §166–172，L2688–2782。已冻结profile不能因后来新增权力自动扩大；后续高风险dispatch重新核delegation与安全overlay，主体被停用建议暂停新的委托动作，既成证据保留；纯SYSTEM恢复不因原Human登录失效阻塞，不等研究自动化继续扩权。

#### RSH-035 暂停研究并在重新核对条件后恢复

用途：保留进度，阻止暂停期间的迟到结果自行推进研究。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §161–169/255–260，L2389–2475、L3420–3471。
- 原文归属与关联：research Run控制，COM-161入口，各下游取消保留自身语义。
- 原文性质与限制：V1Pause立即停新dispatch，运行确定性任务可安全完成，Backtest/Experiment/Shadow按各域policy；AI best-effort cancel，late response默认audit-only，除非resume policy显式接受。Resume检查workflow/profile可用、runtime兼容、预算计数、source hashes及批准freshness；被撤销能力不可恢复越权，固定runtime变化拒绝或clone新Run。新workflow/profile不热替旧运行；各AI session冻结model config，若整Run需同模型须policy明确，模型漂移不改变metric权威。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-036 正常收尾或取消研究且保留已产生草稿

用途：明确停止后哪些工作不会继续，哪些已有成果仍可追溯。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §170–173/305–306/332–337，L2476–2530、L4029–4060、L4401–4478。
- 原文归属与关联：research Run生命周期；EVL-030与RSH-022为下层活动控制。
- 原文性质与限制：V1Cancel停新dispatch、尽力取消child work、标未决tasks并保留evidence及Hypothesis/Experiment/Strategy DRAFT lineage；不删除草稿抵消已发生操作。可提供Stop Gracefully在safe boundary收尾COMPLETED/MANUAL_STOP，区别CANCELLED。终态结果不原地重开，新研究newRun；活动与子任务最终状态需通过下游核对，不能仅点击取消就声称外部运行已停止。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-037 按有限策略重试或转交失败研究任务

用途：恢复执行故障，同时避免把反复运行当成研究证据改善。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §46–53/137–140/180/233–241/346–348，L891–987、L2106–2155、L2599–2612、L3189–3282、L4597–4632。
- 原文归属与关联：research attempt／timeout policy，AIR-008模型重试和EVL-031具体研究attempt沿既有主点。
- 原文性质与限制：V1只有retryable infrastructure failure自动retry，有限maxAttempts/categories/backoff，保留attempt历史及external refs。NOT_SUPPORTED或evaluator FAIL不重跑求成功。timeout可FAIL_TASK、HOLD_FOR_REVIEW或CANCEL_EXTERNAL，由policy明确，不改下游评价。AI schema invalid可有界repair，虚构／stale引用拒绝；provider必需任务不可用失败／hold，不伪造完成。AI disabled时不需AI的确定性workflow仍可运行；故障不默认影响Live。通用dead-letter已有COM-076，本来源scope提及manual review但没有独立重写正式研究结果权限。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-038 重启后恢复研究、预算和个人等待事项

用途：从持久事实和下游运行状态找回工作而不重复扣费或执行。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §43–45/174–198/294–306，L853–890、L2531–2797、L3909–4060。
- 原文归属与关联：research recovery；COM-085/086/093基础、EVL-012/032、RSH-024分别提供下游幂等。
- 原文性质与限制：V1PG权威扫描RUNNING/WAITING_EXTERNAL、pending gates、预算reservation与external refs，public APIs核对BT/WF/Shadow；Redis丢失不丢这些事实。AI provider结果无法可靠查询则FAILED或有界retry，不能伪造completed；mutation凭plan/application，DRAFT凭lineage关联旧成果。orphan reservation核对且不double-consume，PENDING gate仍pending并检查expiry；after-commit事件可重复，state仍由DB/公共接口恢复。短事务不包网络／引擎执行，lease是运行元数据不进semantic hash。正式记录no-hard-delete与12F保留清理的对象／引用保护适配仍有缺口，层次已在C对照。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-039 查询最终研究结论、来源与停止原因

用途：把多种研究产物组成可核查结果，同时保留模型解释的位置。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §119–136/261–267/291–305/319–337/454，L1879–2105、L3472–3567、L3857–4040、L4234–4478、L5361–5378。
- 原文归属与关联：research Outcome／查询；COM-161/162/163/164呈现，EVL-001负责独立晋升证据。
- 原文性质与限制：V1Outcome可问题已答、假设支持／不支持／不可判、候选已验证／无通过候选、更多数据、无后续动作、取消或失败，0..N候选／晋升证据refs不自动排名或选winner。事实由系统组装，AI summary只是解释不改outcomeType；终态不可变，run/outcome hash绑定frozen workflow/profile/budget/objective/input及terminal results，排除普通完成顺序／worker/UUID。确定性任务复现、workflow来源及AI provenance分开，LLM文字不保证字节一致。query/paged图与timeline、tool/gate/budget/audit和SSE投影，可追完整context/prompt/model/response/artifact；大rawpayload沿retention，不把审计摘要当可删除所有正式事实。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### RSH-040 可选按人工配置的频率启动研究

用途：让固定研究计划定期运行，同时限制重叠和消耗。

- V1 来源：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §275–279/243–246，L3651–3707、L3298–3341。
- 原文归属与关联：research scheduled start；COM-088/090通用schedule与misfire，RSH-025长期Program。
- 原文性质与限制：V1可支持manual schedule configuration但不是必须；每次仍显式scheduled policy触发新Run、受同样profile/budget/boundary检查。频率有界，未明确允许不重叠，Program／global activeRun额度控制，不能ACTIVE就持续无界daemon。与12H具体misfire／timezone等技术合同复用通用调度，不另造产品定时规则，是否采用尚未讨论。
- 证据：11E全文已提取，11A–D与14H必要关联已核；15O关联已核，本组必要关联已核，具体差异见C。讨论：未讨论。

## C. 必要关联与待核实

- 11B/C候选生成／验证已补关联；11D假设／反事实已全文；11E编排已补RSH-025–040，15O已核；14H状态与目录是示例，需以专项契约核对映射。11A只读工具与11E受控研究写／执行的session政策协商、正式不硬删记录与12F受控purge层次仍未裁决。
- 11D与11B的成分增删operation、14H三类重放显示与正式媒介、Shadow同模型与成本压力研究、undefined政策优先级和Study/Result状态映射均已记录于RSH-013/017/018/020/022；不补造实现契约。
- 11E动态AI计划与frozen workflow的纳入机制、11A只读工具policy向研究执行能力的显式协商、预算多层归属与Gate消费原子性仍待明确，见RSH-026/029/030/033；15O已核，仍保留这些契约差异，不以单组完成宣布全项目完成。
- 第4步40点来源／用途／性质与讨论状态已核：问题／发现／假设／建议是不同知识对象，产物复核／记忆发布／假设登记／研究Gate各有对象和后果，未自动合并。证据引用BKT/EXP/SHD/EVL，计算和评价不迁入AI；RSH-017调用EVL变更，RSH-025–040只调度公共能力。复用兼容证据不等独立复验，不同data revision不自动证明统计独立。
- 共性COM-054来源与能力上限、COM-055/057凭据／脱敏、COM-085–093工作／资源／恢复、COM-101配置、COM-154–165研究界面、COM-190时间和COM-193命令恢复已核；COM-166/194–206/227/228记录验证义务，未执行验收。研究停止／取消保留下游既成事实，影子事件屏障和Backtest新run重跑不被上层Job retry覆盖。
- RSH-009检索权重、010可选／未来性质、013未知值政策、014重叠／独立性、015accepted评价顺序、022执行／结果映射及034–038子任务收敛／恢复均保留具体契约缺口。字段／图节点／各类型参数不另添功能号；本组完成不代表共性全量复核完成。
- 11A非目标的多agent swarm、无界外网研究、自动代码／部署、RL/fine-tuning/custom training、Live在线模型等保留来源边界，不据旧非目标裁决个人产品去留。跨模块安全／审计／凭据沿COMMON-REVIEW，不重复建立功能号。

- 保留／隐私定向复查：[12F](../../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §105–114/139（L1857–1985、L2362–2376）区分summary、candidate evidence、raw traces与prompt/response；晋升所用证据升级GOVERNANCE_RECORD，失败scratch可短留但最小来源保留，curated memory不依赖raw transcript永久存在。COM-127/128/130/133主记政策／引用保护／归档／清理；11A/E正式不可硬删与具体资产层对象映射未全部补明，不能推断删掉所有原始或正式证据。RESEARCH_CONTENT限制沿COM-137阻个人元数据进入context；外部provider删除不是本地purge能保证，沿COM-139。

## D. 讨论位置

本组提取与第4步复核完成，尚无用户逐点答复。全局结果见[INVENTORY](../INVENTORY.md)，首卡与等待位置见[STATE](../../STATE.md)。
