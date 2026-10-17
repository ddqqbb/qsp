# research 功能讨论稿

## A. 模块简介

用途：组织问题、证据、复核和可复用研究知识，保留矛盾及适用范围。ai负责模型调用／产物生成，research按11A §7拥有question、evidence composition、artifact review、memory semantics及cross-run lineage；11D/E的反事实与编排尚待全文。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`。11A L1–4865全文及14H界面已读；其余11系仅INVENTORY部分范围，不声称模块完整。DIR-001个人本地方向有效，全部具体功能未讨论，无批准方案或开发授权。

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
- 原文归属与关联：research假设；COM-158展示，11D详规待继续。
- 原文性质与限制：11A提供PROPOSED/TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE/RETIRED及statement/rationale/prediction/experiment/supporting/contradicting evidence。AI只能提出PROPOSED，后续实际Experiment/WF/Shadow证据才更新研究状态。14H的UNDER_TEST/INDETERMINATE/SUPERSEDED并非同一命名，需11D核对映射，未擅自合并。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。
- 11C关联：[11C](../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §212–220，L3099–3190。候选证据可关联多假设／问题，假设也可跨候选；由evidence evaluation服务更新TESTING/SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE，保留dataset/symbol/interval/runtime/policy范围，非AI直接设置；正式与11D的状态适配待续核。

#### RSH-003 记录有范围和质量依据的研究发现

用途：让研究结论保留适用范围与证据强弱。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §131–135，L2075–2143。
- 原文归属与关联：research findings／证据组合；各计算器提供源事实，COM-156/157展示。
- 原文性质与限制：V1 finding关联scope/confidence/反证及hash；证据质量结构化看来源完整、样本充分、OOS／Shadow支持和可复现性，不接受AI总分87/100作为权威。AI可解释候选差异，不能自行给出正式winner／晋升排名。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

#### RSH-004 提出附验证路径的研究建议与反事实设想

用途：把尚未观测的推测转成可继续调查的方向。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §69–71/136–141，L1223–1254、L2144–2230。
- 原文归属与关联：research建议；AI可生成文本／typed内容，11D正式反事实重放待核，COM-159展示。
- 原文性质与限制：V1建议关联目标、理由、证据、信息收益、风险及validation path，动作如实验/WF/Shadow、review参数、多收数据、candidate draft、查异常或NO_ACTION；推荐不直接执行，须独立application/个人动作。阈值／信号成分／费率等what-if未实际跑时只能COUNTERFACTUAL_HYPOTHESIS，不能报measured result；实际Backtest/Experiment结果才是测量证据，因果限制沿COM-159。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。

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

## C. 必要关联与待核实

- 11B/C候选生成／验证已补关联；11D假设／反事实、11E编排仍缺；14H状态与目录是示例，需以专项契约核对映射。11A只读工具与后续研究Job创建的自治边界、正式不硬删记录与12F受控purge层次仍未裁决。
- 11A非目标的多agent swarm、无界外网研究、自动代码／部署、RL/fine-tuning/custom training、Live在线模型等保留来源边界，不据旧非目标裁决个人产品去留。跨模块安全／审计／凭据沿COMMON-REVIEW，不重复建立功能号。

## D. 讨论位置

本轮仅提取，尚无用户逐点答复。按STATE继续准备，前四步未达标前不呈现首卡。
