# experiment 功能讨论稿

## A. 模块简介

用途：在固定研究条件下比较参数候选，并进一步做滚动样本外验证，帮助个人判断研究结果是否可重复、有足够证据。

原文职责：定义实验、参数空间、候选与研究编排；Walk-Forward按既有顶层地图归本模块。策略配置／完整验证归strategy，历史运行与指标归backtest，实时模拟归shadow，生产晋升归evolution；本文件不是V2架构批准。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；07A L1–3397、07B L1–2853已全文，08A L1–3749已全文，08B L1–3636已全文，08C L1–5180已全文，15J L1–5893已全文对照，核心与14G研究界面已核，第4步本组必要关联／主归属／可讨论性已核，全局结果见[INVENTORY](../INVENTORY.md)。14G界面已由COM-148/149记录。全部功能默认未讨论，无已确认方案／确认依据／方案修订。

## B. 功能树

### 实验定义、受控参数与候选

#### EXP-001 建立、编辑和冻结实验定义

用途：把一次参数研究保存为可追溯的独立容器。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §1–13/119–121/139–140，L24–337、L1912–1968、L2282–2314。
- 原文归属与关联：experiment；STR-003/005 管策略版本，实验冻结有自己的边界。
- 原文性质与限制：V1 STRATEGY_PARAMETER_SEARCH。DRAFT 可改 baseline、条件、空间、约束及评价器；VALIDATING→READY 时冻结正式定义，之后更改须 clone 新实验。定义hash包含研究语义、排除名称描述及生成时间等展示身份；允许修改展示元数据为原文推荐。运行状态由07B补核，不把 DRAFT/READY 当策略的同名状态。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 07B关联：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §5/30，L137–174、L854–885。一个Experiment只对应一次正式执行，COMPLETED/FAILED/CANCELLED终态不可重新RUNNING；正式重做clone新ID保留旧事实，诊断Backtest重跑不替换原实验结果。
- 11B关联：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §14–19/171–180，L443–543、L2602–2724。AI参数范围提案先形成Experiment DRAFT，研究建议主点RSH-011；不经MutationEngine直接生成大批策略版本，正式count/conditions等沿本模块。
- 11D关联：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §197–205，L2880–2991。假设参数空间复用本模块DRAFT及全部planned candidates；最好一个variant不自动证明一般假设，未测参数不插值。fee/slippage压力是独立RSH-018条件研究，不能混进本模块同条件候选比较。

#### EXP-002 固定基线与候选共同的研究条件

用途：保证表现差异来自策略参数而非偷偷改变数据和成本。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §14–28/106–108，L338–557、L1720–1775。
- 原文归属与关联：experiment 研究条件；BKT-003/005/012/014/024/031 仍是数据、运行及评价主点。
- 原文性质与限制：V1 接受冻结的 CANDIDATE/SHADOW/CHAMPION/RETIRED baseline，拒绝 DRAFT；基线是参照而非最佳声明。所有候选共享 READY dataset revision及hash、品种周期、评价区间、初始资金、模拟费用滑点及交易规则、指标／评价器／运行代码修订。不能把环境、费用或日期混为可调策略参数；候选间仅派生策略版本变化。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 07B关联：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §16–17/36–37，L451–520、L1042–1104。只允许策略版本／配置不同，创建后验证共同条件投影一致；完整Backtest定义hash随策略变化是正常的。条件不一致在启动前拒绝，兼容性沿BKT-033。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §53–64/87–91，L1119–1302、L1600–1669。再次固定环境条件。§64将研究条件不符写为Experiment invariant failure，§88又写Candidate失败并诊断；07B §36以候选不变量失败描述。失败升级到整实验的准确范围仍需统一契约，不能把本轮记录当已裁决；兼容delta只在COMPATIBLE时产生。

#### EXP-003 用显式可调参数定义搜索空间

用途：只探索策略公开支持、类型与边界明确的变量。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §29–54/114–118/124，L558–962、L1844–1911、L2006–2025。
- 原文归属与关联：experiment 空间；strategy 的参数描述与完整配置验证通过公共契约复用 STR-004/023，不另建任意配置编辑器。
- 原文性质与限制：V1 CARTESIAN_GRID。描述符显式 tunable，默认不可调，限定 INTEGER/DECIMAL/BOOLEAN/ENUM；支持列举值与整数／十进制范围，十进制精确运算、正step、边界可达才含末值。规范化去重并稳定排序维度和值，枚举顺序固定；禁止任意 JSONPath、反射、自由字符串搜索及身份、代码、状态、密钥、Live权限等保护字段。参数/策略配置语义变更须能由版本／hash追溯；具体字段非独立功能。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §12–35，L524–861。参数descriptor域界可空，范围／列表须有界且规范化；§29的ENUM_COMPATIBILITY只是例子，并明确优先07A canonical vocabulary，不能据此添加已定义之外的约束DSL。RiskPolicy、LiveTradingControl等受保护，参数registry不赋予生产治理权。

#### EXP-004 用参数约束排除无意义组合

用途：在生成时表达参数之间的可解释关系。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §60–68/125–128，L1041–1156、L2026–2076。
- 原文归属与关联：experiment 约束；完整策略有效性仍归 STR-004，不重复实现指标／信号／退出验证器。
- 原文性质与限制：V1 比较两个参数或参数与常量，限定 LT/LTE/GT/GTE/EQ/NEQ；不允许表达式DSL。约束剪枝只是第二层，不能替代类型边界检查与物化后的策略完整验证。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-005 预览候选规模并阻止组合爆炸

用途：在正式创建大量候选前看到数量、少量样例和超限原因。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §55–59/148–151，L963–1040、L2411–2472。
- 原文归属与关联：experiment；COM-148 展示后端结果，COM-087/097 管资源准入与容量。
- 原文性质与限制：V1 对规范化维度求笛卡尔积，以防溢出的方式先计原始组合数，比较实验上限与平台安全上限，超限先拒绝，不能依赖剪枝后减少或生成中途才停。DRAFT preview可返回前N样例和警告，不持久化正式候选，不返回无界数组。500等是示例而非批准默认值。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-006 确定性生成同一组候选并安全重试

用途：让同样研究输入得到同样顺序、身份和数量。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §69–80/109–110/113–118/122–123/141–142，L1157–1352、L1776–1797、L1831–1911、L1969–2005、L2315–2339。
- 原文归属与关联：experiment 候选集；BKT-022 的运行指纹不同于参数空间／候选hash。
- 原文性质与限制：V1 在任何回测之前生成完整候选集，不根据已看到的收益再追加组合。规范化、展开、校验、计数、稳定枚举、剪枝与候选hash／ordinal均可复现，生成与物化版本明确；候选key在实验内定位，不用显示名称作身份。重复生成返回原集合，不append。原始、剪枝、有效、已物化与基线等价计数分别表达，生成／验证／执行状态不混用。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 08A关联：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §14–19，L409–539。滚动研究的Candidate Universe在READY前生成、去重、物化并冻结，候选定义身份跨窗口不变，不依赖训练／验证／FORWARD结果或window ordinal；更改集合新建Study。07A候选hash含experimentDefinitionHash而08A要求时间无关，跨phase投影身份需08B/15J核对，不能直接复用带日期的hash而声称一致。
- 08B关联：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §25–27，L581–654。要求各TRAIN派生Experiment后的CandidateDefinitionHash集合严格等于冻结Universe；07A hash包含实验定义而各窗口日期不同的投影差异仍未解释，不能把此条等式当实现已解决。15J补证据见下，旧投影差异仍显式保留。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §36–44/108–112，L862–1001、L1916–1989。明确候选identity由baseline definition+typed assignment+materializer version决定，跨Window不含结果或ordinal，补清时间无关意图；07A含experimentDefinitionHash的旧具体hash投影与本规则仍须协调，未修改原文。§37允许hash ASC或07A正式key顺序，不能同时声称两种输出顺序相同；实际采用规则须冻结版本。

#### EXP-007 解释无效或被剪枝的候选

用途：保留研究失败事实并区分预期无效与系统故障。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §77–80/125–132，L1298–1352、L2026–2144。
- 原文归属与关联：experiment；COM-148 保留负结果，BKT-020 处理真正回测故障。
- 原文性质与限制：V1 参数无效或约束不满足不是服务故障，记录结构化原因及实际值／边界／基线／约束证据；PRUNED 不运行，推荐保存轻量候选记录供审计。数据库失败、hash不一致或未预期异常按系统故障处理，不能伪装为参数无效。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §39–42/339，L919–972、L4844–4983。轻量PRUNED及INVALID记录在15J为保留要求，07A原先只推荐；强度差异已记，未提升为用户批准。15J验证状态示例NOT_VALIDATED与07A PENDING需适配，不新建第三种业务功能。

#### EXP-008 保留独立基线对照并复用等价版本

用途：即使基线不在搜索空间也有公平参照，避免生成同一份策略。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §81–84/108，L1353–1398、L1760–1775。
- 原文归属与关联：experiment 对照；BKT-033 负责运行兼容条件，普通候选只展示对照EXP-016，窗口选取另由EXP-032处理。
- 原文性质与限制：V1 解析基线参数，等价候选标记 baselineEquivalent 并复用 baselineStrategyVersionId，不创建相同派生版本；基线在空间外仍独立回测，所有条件与候选一致。本文规定的是版本复用，不据此推导可以省略必需的对照结果。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 07B关联：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §18/35/50，L521–545、L1021–1041、L1466–1492。明确不重复运行等价Backtest，仍建CandidateResult并引用baseline run/metrics/evaluation，标REUSED_BASELINE／BASELINE_REUSE，不能伪装独立证据；基线先完成后才可复用。

#### EXP-009 把候选物化为可追溯的冻结策略版本

用途：在回测前得到正式且不可变的策略输入。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §85–105/123–124/143–145，L1399–1719、L1988–2025、L2340–2379。
- 原文归属与关联：experiment 发起，strategy 拥有 clone、参数应用、完整验证与冻结；关联 STR-003/004/005/010/013、BKT-015。
- 原文性质与限制：V1 读取冻结基线→内存草稿克隆→仅应用类型化参数→解析完整指标信号退出配置→策略验证→保存冻结 CANDIDATE→关联candidate。无效候选不留正式派生版本，CANDIDATE不等于获胜／晋升。copy-on-write不改基线；一候选最多一个派生版本，并发与部分批次失败后重试复用已有结果。07A要求回测前冻结CANDIDATE，与04D未来overlay成功后生成正式版及14G条件性materialize新DRAFT存在时点／状态差异，先记录而不假定同一操作或自行调和，07B §1/10再次要求执行前已有不可变版本，未定义14G的可选DRAFT动作；15J继续核对。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 07B关联：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §1/10，L22–54、L288–331。正式RunPlan只纳入MATERIALIZED、VALID且关联不可变策略版本的候选；支持07A的回测前物化，没有补足14G可选新DRAFT命令契约，差异仍未裁决。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §8/48–52/294，L396–426、L1036–1118、L4394–4403。明确必须通过strategy公共API clone→DRAFT→类型化应用→完整验证/解析→freeze→CANDIDATE，禁止实验直接写状态。这里DRAFT是物化中间步骤，正式Backtest只用不可变版；仍未定义14G条件性独立新DRAFT动作，不能用中间态冒充已解决界面契约。04D未来overlay保存正式版本的时点差异继续留STR-013。

- strategy关联（2026-10-24 18:56:09Z）：[STR-013/r01确认](strategy.md#str-013--r01-确认记录)已排除单次运行临时覆盖，改变配置须运行前形成冻结版本；实验批量候选不取消、不要求逐个手工操作。本条仅承接上游边界，不整体批准EXP-009；04D旧overlay与14G独立DRAFT原文差异保留，完整物化／复用及失败契约仍待讨论。


#### EXP-010 在实验就绪前验证全部候选可运行条件

用途：避免生成后才发现部分候选缺预热历史或输入未解析。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §21–23/101–103/146–147，L445–485、L1636–1691、L2380–2410。
- 原文归属与关联：experiment preflight；BKT-005/015 管单次回测预热及准入，STR-024/030/031等指标仍由策略解析。
- 原文性质与限制：V1 评价区间固定，指标参数可改变候选预热需求；READY前须覆盖全部合法候选所需的最大warm-up、完成定义与空间验证、固定候选集合并解析共同条件。原文推荐VALIDATING内完成有效候选物化后才READY；就绪不等于运行成功或研究通过。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §33–35/69–71，L814–861、L1356–1406。超上限失败而非静默取前N候选，READY前查最大预热；原始组合、有效候选、可运行候选分开。

#### EXP-011 查询实验定义、候选与来源链

用途：能从结果追回输入，并保持已经使用的研究事实。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §92–93/133–140/148，L1501–1533、L2145–2314、L2411–2425。
- 原文归属与关联：experiment 查询；COM-148 是界面，COM-126–132/139–140 管统一保留与隐私政策。
- 原文性质与限制：V1 保存实验、定义、候选、基线、派生版本、参数hash与物化版本关系；稳定唯一键和分页／计数支撑查询，不把存储表或索引单列用户功能。READY/RUNNING/COMPLETED定义及候选不能硬删；无结果DRAFT可按后续生命周期政策删除，不能从此推导任意删除历史证据的权力。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 07B关联：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §39/46–51/57/61–62，L1123–1167、L1379–1528、L1662–1681、L1763–1833。可查询plan、进度、基线、候选执行／结果及汇总。进度分母只计runnable，PRUNED/INVALID另列，基线独立展示；SSE仅投影可由查询重建。正式执行记录不可硬删，hash与运行状态分别展示。
- 08A关联：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §94–103/114–116/124–126，L2026–2271、L2427–2471、L2608–2671。滚动研究可查冻结定义／窗口计划／逐窗口时间轴、数据与候选hash、有效首尾边界及未用前缀／尾段，后者可能用于预热或不足完整末窗。READY之后定义／plan／windows不能硬删或改时间边界；未来ARCHIVED visibility不破坏lineage，统一归COM-126–132，不另建本模块删除政策。
- 08B关联：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §128/135–141，L2477–2495、L2596–2735。可逐层查Study进度、窗口、admission、validation、selection解释、forward结果与执行汇总；正式运行事实不可hard delete，进度不进入研究hash。UI需展示考虑／排除候选与原因及tie-break，No Selection不当Error。
- 08C关联：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §159–172，L3196–3444。可查询聚合快照、typed指标、窗口观测、双轨指数曲线及多份稳健性评价。界面收益旁显著展示覆盖率，NO_SELECTION单列，指数不是账户资金；N/A不显示0，POST_HOC明确，规则主位置EXP-035–045。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §256–260/276–285，L3822–3923、L4097–4238。typed查询与命令分离；GET不生成候选、不物化、不启动、不聚合、不评价。SSE revision-aware失效重取及RESYNC_REQUIRED沿COM-018，不能由UI累算研究金融事实；来源链和默认非winner视图均沿现有主点。

#### EXP-012 未来按历史观察自适应提出候选

用途：在明确算法、种子和观察历史的情况下探索非网格搜索。

- V1 来源：[07A](../../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) §4/111–112，L118–141、L1798–1830。
- 原文归属与关联：experiment 的未来搜索；AI建议AIR-011／RSH-011与演化EVL-027/028另有主记录，不从研究能力获得Live或Champion权力。
- 原文性质与限制：原文未来：Bayesian、genetic、adaptive AI等需冻结算法版本、历史、seed与观察顺序；V1网格无随机搜索／结果驱动候选追加。此处记录原文边界，不代表本轮延期或取消决定。
- 证据：07A/B已全文提取，08A/B窗口计划与执行关联已核，08C聚合已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

### 实验执行、评价与恢复

#### EXP-013 启动一次有明确计划的实验运行

用途：先验证基线与共同条件，再执行候选对照。

- V1 来源：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §6–15，L175–450。
- 原文归属与关联：experiment 编排；EXP-010就绪、BKT-015/016启动与EXP-008基线对照。
- 原文性质与限制：V1 仅READY可启动，重查定义hash、不可变基线／候选、数据READY及模型／评价器／代码可解析；冻结带runnerVersion的计划和按ordinal排列的work。Baseline必须先Backtest COMPLETED、指纹存在并取得MetricSnapshot，才调度普通候选；基线评价PASS/FAIL/INDETERMINATE不阻止后续，基线运行／指标失败或事实损坏则整个实验FAILED。15J已明确Evaluator可选，07B旧结果表必填evaluation的契约差异按本点关联保留。
- 证据：07A/B全文与已读backtest／14G必要关系已核，08/15J及本组必要关联已核，具体差异见C。讨论：未讨论。
- 08B关联：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §22/39–41/52–53，L508–528、L850–902、L1097–1132。08B明确支持未配置Evaluator时TRAIN完整成功结果入选及VALIDATION完整指标参与选择，评价字段可空；这补充研究流程意图，但07B普通候选结果／表的必填evaluation契约仍未同步，15J已明确optional流程，旧表适配差异仍保留，不自行删评价功能。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §53/69–76/83–93/144，L1119–1149、L1356–1477、L1547–1699、L2394–2401。§83明确普通Candidate链的Evaluator optional，§93 evaluationHash nullable，补清07B可选语义；07B原表NOT NULL与终态命名仍须数据契约适配，不再把无Evaluator流程本身标未知。08B无评价器时按完整指标准入的政策必须显式冻结，不发明隐藏阈值。

#### EXP-014 有界并行执行并隔离每个候选

用途：缩短研究等待而不互相污染资金、信号或回放时间。

- V1 来源：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §25–29/59–60，L718–853、L1701–1762。
- 原文归属与关联：experiment 调度；BKT-007/016、COM-085/087提供隔离／任务／资源准入，不重建第二套回测。
- 原文性质与限制：V1 同时尊重实验并行上限和全局Backtest容量，按稳定ordinal领取有界任务；容量满保持等待，不算业务失败、不忙轮询。每候选独立run、clock、signal、portfolio、position、order/fill及可变指标／模拟器；不可变数据可共享。一个work至多一个active run，由持久协调保证，完成顺序不改变身份／报告顺序。TaskExecutor是原技术建议，不能由此绕过统一durable job契约。
- 证据：07A/B全文与已读backtest／14G必要关系已核，08/15J及本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §78–82/261–265，L1484–1546、L3924–3966。RESEARCH队列／执行类和候选、Experiment、Study并发上限明确，沿12H COM-085/087保留资源隔离，不抢LIVE_CRITICAL；示例数量不能硬编码成产品默认。

#### EXP-015 形成不可变的候选评价结果

用途：把回测、指标、评价与对照连接成一份可追溯证据。

- V1 来源：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §19–21/31–35/60，L546–647、L886–1041、L1730–1762。
- 原文归属与关联：experiment 组合证据；指标／评价算法沿BKT-024–032，业务决策不在Runner重算。
- 原文性质与限制：V1 Backtest COMPLETED→验证指纹→指标→冻结评价器→基线比较→保存结果。只有EVALUATED或REUSED_BASELINE才公开正式结果；结果与hash不可变，定义和执行状态分开。Evaluator FAIL/INDETERMINATE仍是EVALUATED，不是执行FAILED；真正运行、后处理、评价器系统故障或不变量破坏才FAILED。结果hash排除时间、线程和完成顺序。
- 证据：07A/B全文与已读backtest／14G必要关系已核，08/15J及本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §83–101，L1547–1814。可选评价时保留空evaluationHash，成功研究结果及候选失败仍分别统计；resultSource/terminal descriptor的版本投影须与07B统一，不能用线程／顺序影响结果。

#### EXP-016 展示相对于基线的事实差异

用途：帮助个人按指定指标观察变化而不自动宣布赢家。

- V1 来源：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §24/36–38，L695–717、L1042–1122。
- 原文归属与关联：experiment 对照结果；BKT-033兼容性、COM-148/152显示。
- 原文性质与限制：V1 同条件正常候选必须兼容；不兼容是候选不变量失败，不能输出正式比较。差值为候选减基线，任一值null则delta仍null，不补0。默认按ordinal，用户可显式按某指标排序浏览；无综合排名、best/winner、自动Champion或Pareto结论。
- 证据：07A/B全文与已读backtest／14G必要关系已核，08/15J及本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-017 保留全部终态并核验实验结果一致性

用途：完整看到失败和不确定结果，且串行并行研究事实一致。

- V1 来源：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §22–23/41–45，L648–694、L1202–1378。
- 原文归属与关联：experiment 完成与结果完整性；COM-148/151避免把完成解释为策略优秀。
- 原文性质与限制：V1 候选级失败不终止其他候选；只要基线可信、所有可运行work终态且汇总原子保存，可COMPLETED，包括全部评价FAIL、全部INDETERMINATE甚至全部候选执行失败。实验级计划／定义损坏、重复active run、结果链接破坏或无法一致finalize才FAILED。汇总保留各类计数，按ordinal的结果／终态／失败原因形成hash，不包含并行数或墙钟；相同输入且回测全部成功时串并行研究hash相同，不声称系统故障也必定产生相同结果。
- 证据：07A/B全文与已读backtest／14G必要关系已核，08/15J及本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-018 协作取消研究运行并保留已有结果

用途：停止新工作，明确等待在途工作结束。

- V1 来源：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §40/85–88，L1168–1201、L2204–2262。
- 原文归属与关联：experiment取消；BKT-019单次取消、COM-074界面及任务操作。
- 原文性质与限制：V1 取消后不再调度新候选，未启动转CANCELLED且不建run，对在途Backtest发best-effort取消并等终态；恰好完成结果可保留。基线阶段取消也不得启动候选。最终实验CANCELLED，不能resume；继续正式研究须clone新实验，不能把发送取消请求当已完成取消。
- 证据：07A/B全文与已读backtest／14G必要关系已核，08/15J及本组必要关联已核，具体差异见C。讨论：未讨论。
- 08B关联：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §110–112，L2103–2154。WalkForward取消停止新phase/window，按阶段取消当前Experiment／Backtest并等终态；TRAIN取消后无Validation，VALIDATION取消后无选择，选择已冻结则保留并取消Forward。已完成窗口和不可变事实保留，活动Window与Study标CANCELLED，不能resume，正式续作clone新Study。共用取消原则不再新编号。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §102–103/185，L1815–1837、L2941–2946。取消保留已完成事实，等待在途终态，同一取消实验不可resume；WalkForward传播取消沿08B已提取规则。

#### EXP-019 在崩溃或丢事件后核对并继续编排

用途：恢复已经授权的研究过程而不重复运行或覆盖结果。

- V1 来源：[07B](../../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §29–31/52–57，L828–924、L1529–1681。
- 原文归属与关联：experiment恢复；BKT-020/021与COM-093区分单次回测终止、诊断重跑及外层编排恢复。
- 原文性质与限制：V1 重启查RUNNING实验及未终态work，先查询已关联backtestRunId，不能立即创建第二个run；重复／乱序事件幂等、不回退状态。已完成run漏事件可补指标／评价并复用已有snapshot/result，重复finalize只有同一summary/hash。失败work默认一个正式attempt，不blind retry；RUNNING实验继续调度不意味着中途恢复ReplayClock，也不授权复活终态实验或任何Live副作用。
- 证据：07A/B全文与已读backtest／14G必要关系已核，08/15J及本组必要关联已核，具体差异见C。讨论：未讨论。
- 08B关联：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §96–109/129–134，L1887–2102、L2496–2595。RUNNING Study按已有child关联核对首个未完成确定步骤；已提交SelectionRecord必须复用，未提交可基于冻结输入确定重算；已建Forward run先查而不重复建。已有WindowResult核验hash后幂等完成。child系统失败不静默替换，诊断run不覆盖正式lineage；终态Study只能clone重做，容量满等待不重新选择。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §104–105/190–192/266–271，L1838–1861、L2997–3022、L3967–4031。恢复只从持久边界核对既有Experiment/Backtest/metric/result，已提交selection不重选，未提交可确定重算，同一逻辑Forward不重复创建；已有完成工作不因丢事件重跑。

### 滚动验证的设计、时间计划与隔离

#### EXP-020 建立并冻结滚动验证研究设计

用途：先确定怎样研究多个时间窗口，再产生任何表现结果。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §1–12/20–22/91–100/119–121，L23–386、L540–597、L1977–2205、L2507–2569。
- 原文归属与关联：experiment Walk-Forward；EXP-001单实验与EXP-006候选集合分别复用，Study／Plan／Window／Experiment／BacktestRun保持区别。
- 原文性质与限制：V1 DRAFT可改数据、候选、ROLLING/ANCHORED、各段长度及边界／共同条件；VALIDATING拒绝并发编辑，READY时定义hash、plan、所有窗口与状态一致保存。条件包含不可变READY数据修订与hash、单品种周期、初始资金／模型／规则／指标评价器／代码和时钟信号语义，跨窗口只改变时间范围及phase等研究定位。READY后更改clone新Study，不修改旧计划；纯时间计划没有赢家或运行绩效。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §106–131，L1862–2246。Study、冻结候选、窗口及研究条件与08A一致；候选语义复用EXP-006，时间无关身份不是每窗重新默认化参数。

#### EXP-021 按实际行情序列生成滚动或扩展训练窗口

用途：得到可复现且连续的训练、验证、样本外时间计划。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §24–25/29–47/55–72/84–86/104–106/117–118，L627–668、L721–1118、L1265–1625、L1833–1881、L2272–2325、L2472–2506。
- 原文归属与关联：experiment Window Planner；BKT-003/005提供冻结序列与回放时间，不用当前行情重算历史边界。
- 原文性质与限制：V1 按Dataset连续sequence及bar count，范围以Kline openTime首尾包含，事件回放仍closeTime。ROLLING训练长度固定；ANCHORED训练起点固定、长度随step增长。TRAIN→VALIDATION→FORWARD三段相邻且非零，stepBars=forwardBars，使FORWARD连续不重叠；完整末窗不足则不生成。指定首尾须精确存在，不取最近bar；按时间顺序截取maxWindowCount，不随机抽窗口，至少满足minimumWindowCount。稳定ordinal与plannerVersion进入计划hash，UTC与实际数据时间为准，墙钟／UUID／创建日期不决定边界。长度例子不是产品默认值。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-022 校验窗口质量、预热容量与规模

用途：在正式研究前说明数据为何足够或为何不能开始。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §48–52/81–90/101/107–113，L1119–1224、L1781–1976、L2206–2223、L2326–2426。
- 原文归属与关联：experiment就绪；BKT-002数据质量、EXP-010和STR-024策略预热解析，不能再硬编码EMA/MACD预热算法。
- 原文性质与限制：V1 校验所有候选与基线最大预热需求、冻结候选非空与hash、数据READY及质量、品种周期、边界、最小窗口数、平台数量上限与算术溢出。默认首TRAIN从数据首序列加最大预热开始；显式起点不足则失败，不偷偷后移。运行按各策略真实需求预热，不强迫一样长；记录resolverVersion。缺数据不能补假Kline，结构化列出required/available等证据。08A的HEALTHY为质量要求，具体与06A质量报告状态适配仍需保留，不新建领域状态。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-023 隔离每个研究阶段可见的数据与结果

用途：避免看过未来行情或绩效后反过来调整研究选择。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §3/26–28/73–80，L88–107、L669–720、L1626–1780。
- 原文归属与关联：experiment时间隔离；BKT-006逐事件回放是基础，选择算法见EXP-032，本点不替其作赢家决定。
- 原文性质与限制：V1 TRAIN只见截至TRAIN末尾，VALIDATION可见已冻结TRAIN事实但不能见FORWARD；FORWARD逐事件推进。通过run范围、replay feed及增量history等结构边界限制，不把全量数据交给逻辑后只靠约定。已存在数据库的未来MetricSnapshot/缓存同样不可读取。窗口选择只能用冻结候选、TRAIN/VALIDATION事实及预冻结政策，必须在FORWARD开始前定案；未来人工选择也须记录允许证据及时间，不能事后回填。后续窗口可以使用已成为过去的早期FORWARD时间段，phase是窗口相对关系。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 08B关联：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §51/62/66–70，L1072–1096、L1280–1297、L1353–1443。选择输入也排除later-window、Shadow、Live结果；纯selector不访问DB/AI/交易所/墙钟/随机。SelectionRecord提交后才可创建Forward，不能因结果差替换候选、目标或tie-break；详见EXP-032。

#### EXP-024 让各窗口各阶段从独立资金状态开始

用途：保证训练、验证和样本外结果具有相同资金起点。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §23/49–54，L598–626、L1141–1264。
- 原文归属与关联：experiment phase隔离；BKT-007、EXP-014运行状态隔离，POR-001资金语义保持原主位置。
- 原文性质与限制：V1 TRAIN仓位／资金不带入VALIDATION，VALIDATION不带入FORWARD，窗口之间也不继承；每个phase以冻结initialPortfolioDefinition初始化。可用phase开始前的真实历史预热指标与信号，但预热不产生交易／成交／仓位／盈亏。08C明确通过归一化合成指数连接跨窗表现，不能共享mutable portfolio；见EXP-037。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 08B关联：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §43–45/77–80/116–118，L916–972、L1537–1608、L2228–2297。验证和Forward均重置资金／仓位／信号等状态，再用过去历史预热；每child启动前核对共同条件投影、phase精确范围及角色策略。跨phase的CommonConditionFingerprint排除范围／策略身份，不能要求不同日期的完整定义hash相等。

#### EXP-025 预览窗口计划并区分正式研究身份

用途：在冻结前理解窗口数、边界和未使用数据。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §114–116/124–128，L2427–2471、L2608–2707。
- 原文归属与关联：experiment preview／query；COM-149时间轴与计划界面，EXP-011查询正式事实。
- 原文性质与限制：V1 DRAFT可预览临时计划，显示数据首尾、有效首训练／末forward、未用前后缀及窗口数。preview不是可执行、不可变的正式研究记录；即使有preview hash，只有READY冻结持久化的plan hash才是正式身份。规划页面不展示尚未执行的收益／PnL。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-026 未来支持多品种同步滚动验证

用途：把多个品种的共同时间推进纳入同一研究。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §13，L387–408。
- 原文归属与关联：experiment未来能力；BKT-010多品种基础与market来源另行关联。
- 原文性质与限制：原文未来；当前单Study单symbol单interval，不据此批准取消多品种需求。同步规则未在08A定义，不能自行泛化出多资产同步引擎。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-027 未来支持非固定日历周期的窗口规划

用途：在月份等非固定bar推进语义下明确定义研究边界。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §32，L793–811。
- 原文归属与关联：experiment未来Window Planner；BKT-005回放范围需相应兼容。
- 原文性质与限制：原文未来；08A只支持固定bar progression，非固定calendar interval需独立扩展，算法未规定。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-028 未来扩展窗口抽样和分段研究模式

用途：表达当前三段连续滚动之外的明确研究方法。

- V1 来源：[08A](../../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §38–39/67，L899–952、L1511–1524。
- 原文归属与关联：experiment未来研究模式，当前正式模式见EXP-021。
- 原文性质与限制：原文将重叠FORWARD或带间隔FORWARD、两段TRAIN+FORWARD、随机／bootstrap日期抽样留给另发版本或独立模式；随机模式须冻结seed。这里只按同一窗口研究方式保存候选分支，不视作已批准整体保留／延期，讨论时可选择其中一种具体方法；不能静默validation=0或step不等forward。
- 证据：08A/B全文已提取，08C关联已核，15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

### 滚动研究执行、准入与窗口选择

#### EXP-029 按时间顺序执行滚动研究并在证据损坏时停止

用途：保持完整的窗口顺序及每个阶段的执行依赖。

- V1 来源：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §5–18/97–100，L144–461、L1902–1973。
- 原文归属与关联：experiment Walk-Forward编排；EXP-013普通Experiment可部分失败的语义与本层完整性门槛分开。
- 原文性质与限制：V1 仅READY可Start，重查定义／计划／候选集合／数据／选择政策与代码及不可变策略hash，生成一次冻结执行计划。同Study最多一个活动窗口，前窗COMPLETED才开下一窗；窗内TRAIN→VALIDATION→选择冻结→FORWARD，阶段内有界并行沿EXP-014。系统或研究完整性失败使Window/Study FAILED、后窗留PENDING；无合格候选则记录NO_SELECTION并跑Forward基线，窗口仍可完成。终态不能原地重开。
- 证据：08B全文与已读关联已核；08C关联已核，15J已核，本组关联与全局对应已核。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §132–138/183–189/339，L2247–2338、L2914–2996、L4844–4983。§135及08B明确前窗COMPLETED才开下窗；REQ-031只写前窗terminal的宽松措辞不能用于绕过§184失败即停止。保留原文粒度差异，本稿按正文描述完整条件，不批准新跳窗政策。

#### EXP-030 用训练结果形成明确的候选准入集合

用途：让每个候选有可追溯的训练通过或排除理由。

- V1 来源：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §22–35，L508–801。
- 原文归属与关联：experiment TRAIN复用EXP-001–019；不重写参数展开、物化、回测或评价器。
- 原文性质与限制：V1 从冻结Study按TRAIN精确范围派生Experiment，核对候选身份集合、条件和完整结果。配置Evaluator时只PASS admitted，FAIL/INDETERMINATE是正常EXCLUDED；未配置时完整成功结果admitted。任何可运行候选系统FAILED、意外CANCELLED或结果缺失是证据不完整，不能装作EXCLUDED，必须停止Study。保存不可变admission与原因/hash；零admitted合法，跳过验证、冻结NO_TRAIN_ELIGIBLE_CANDIDATE，仅跑Forward基线。
- 证据：08B全文与已读关联已核；08C关联已核，15J已核，本组关联与全局对应已核。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §139–146，L2339–2430。无Evaluator按08B完整metrics admission政策明确冻结；有评价器FAIL/INDETERMINATE是未准入而非系统失败。TRAIN主要供准入／审计，不参与V1词典序目标。

#### EXP-031 在独立验证区间评估训练准入候选

用途：使用下一段数据验证已冻结候选，避免再次调参。

- V1 来源：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §36–50，L802–1071。
- 原文归属与关联：experiment VALIDATION；EXP-024隔离、BKT-024–033指标与评价／比较；窗口选择另见EXP-032。
- 原文性质与限制：V1 只对TRAIN admitted冻结版本独立回测，不展开参数／生成／修改候选。存在admitted时先取得验证基线，再有界调度候选，精确匹配VALIDATION范围，公共回测指标评价链形成不可变结果。所有期待结果完整、无系统失败才进入VALIDATION_COMPLETED；评价FAIL/INDETERMINATE可完成但不可选。任一admitted执行／指标／评价器系统失败或链接损坏停止batch/window/study，不从残缺证据继续选择。
- 证据：08B全文与已读关联已核；08C关联已核，15J已核，本组关联与全局对应已核。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §147–151，L2431–2512。只验证准入集，任何admitted系统失败停止Window/Study；评价不通过仍是完整事实，不借旧实施改成忽略失败候选继续选。

#### EXP-032 按预先冻结的政策选择窗口候选并解释理由

用途：以可复现的验证指标选择本窗口要观察的版本。

- V1 来源：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §19–21/51–70/115，L462–507、L1072–1443、L2208–2227。
- 原文归属与关联：experiment Selection；EXP-023负责数据隔离，evolution才负责生产晋升。
- 原文性质与限制：V1 选择政策作为研究条件typed子定义在READY前冻结，至少一个typed MetricKey及MAXIMIZE/MINIMIZE方向。候选须TRAIN admitted、验证完整且有评价器时PASS；目标值只取VALIDATION，TRAIN只用于准入及审计。按目标顺序LEXICOGRAPHIC，数值按精确比较；任一必需目标null/undefined/missing则排除，不补0；全目标相等按candidateDefinitionHash升序稳定破同值，不表示hash更优。无合格验证候选记录NO_VALIDATION_ELIGIBLE_CANDIDATE及原因；政策无目标须preflight拒绝。保存考虑／排除集合、目标值、比较轨迹与选择hash，原子提交SelectionRecord后才可创建Forward，之后不可事后改选。无加权魔法分数、全局best或Champion声明。
- 证据：08B全文与已读关联已核；08C关联已核，15J已核，本组关联与全局对应已核。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §152–175，L2513–2825。typed validation目标、词典序、null排除及hash tie-break与08B一致，纯selector禁止AI和后续市场输入，冻结后不能因Forward差而改选。

#### EXP-033 对已选候选与基线做受保护的样本外运行

用途：记录没有参与选择的后续区间表现。

- V1 来源：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §71–89，L1444–1775。
- 原文归属与关联：experiment FORWARD；EXP-023/024隔离、BKT-006/033回放及兼容比较。
- 原文性质与限制：V1 SelectionRecord冻结后，每个正常到达Forward的窗口都跑基线；SELECTED则另跑选中版本，NO_SELECTION只有基线且不伪造候选。两角色共同条件／范围相同，可有界并行；完全等价时只跑一次并显式BASELINE_REUSE。独立资金起点、无预热交易，逐事件回放。基线或选中版本运行／指标／评价器系统失败使窗口失败；评价FAIL/INDETERMINATE仍是完整样本外结果。兼容比较及不可变结果hash关联selection，不把表现差解释为执行错误或反过来。
- 证据：08B全文与已读关联已核；08C关联已核，15J已核，本组关联与全局对应已核。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §176–185，L2826–2946。每正常到Forward窗口保留基线，选中才跑候选，严格等价可显式复用；无选中是CASH政策的输入，不是把基线当候选。

#### EXP-034 冻结逐窗结果与完整执行汇总

用途：追溯训练、选择和样本外事实链是否完整执行。

- V1 来源：[08B](../../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §90–96，L1776–1901。
- 原文归属与关联：experiment execution summary；EXP-017单实验汇总不同，08C负责跨窗样本外聚合与稳健性。
- 原文性质与限制：V1 每窗结果绑定TRAIN结果、admission、validation、selection和forward的hash；只有所有有序窗口COMPLETED后Study才完成并保存选中／未选窗口数及有序结果hash。执行hash不含并行数、时间或机器；不在08B执行汇总生成robustnessScore、bestParameter、recommendedStrategy或promotionDecision，不能把执行完成当研究验收。
- 证据：08B全文与已读关联已核；08C关联已核，15J已核，本组关联与全局对应已核。讨论：未讨论。

### 样本外聚合、稳定性与明确规则评价

#### EXP-035 核验完整样本外证据并生成版本化聚合

用途：只把完整、兼容的已完成窗口汇成正式研究事实。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §5–10/19–36/94–105/131–144/152–160，L154–292、L471–849、L1924–2205、L2651–2878、L3068–3235。
- 原文归属与关联：experiment OOS聚合；EXP-034执行事实是输入，BKT-024/028提供权威指标与完整权益曲线。
- 原文性质与限制：V1 仅COMPLETED Study可正式聚合，RUNNING/FAILED/CANCELLED仅诊断，不能截取成功前几窗冒充完整研究。核对全部有序窗口、selection/forward链接、连续FORWARD、相同基币／初始资金／共同条件、metric版本/hash及完整曲线；选中则必须有匹配结果，未选不得挂候选结果，基线每窗必有。不换汇、不读当前策略／行情／Live账户或AI解释。起始权益>0、每点非负、同窗双轨event时间轴相等，Return与权益比按明确精度一致。完成快照不可变，聚合／指标算法版本变化新建；相同输入幂等、并发只一正式结果，复用先验hash，损坏不重写。聚合失败不回写已完成Study，未完成聚合可重算；有界流式读取既有权益／指标，不重新回测。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §193–209/227–232/255–258/271，L3023–3250、L3428–3534、L3812–3892、L4022–4031。聚合只读已完成不可变事实，不重跑、不物化、不改selection，版本升级新快照；GET无隐式聚合，恢复同execution/版本得到同hash。原文接口/表命名差异属于契约映射，不新增用户功能。
- 11C关联：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §85–92/187–194，L1414–1502、L2781–2892。演化WF阶段须使用本域完整OOS/Robustness，同时要求同一候选version/config；08系允许逐窗选择不同候选，具体怎样限制候选集合或校验证据归属未完整说明。故通用Study聚合不能自动证明某固定候选通过；待核主点EVL-021，不改现有选择算法。

#### EXP-036 把无人入选窗口明确记作现金空仓

用途：保留选择政策真正没有候选的区间。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §15–20/23/38/160，L372–532、L579–596、L876–897、L3215–3235。
- 原文归属与关联：experiment OOS policy；EXP-033仍运行独立基线，不把基线偷换成选中结果。
- 原文性质与限制：V1 NoSelectionPolicy固定CASH，窗口policy收益0、指数保持水平、交易数0；借基线的时间轴，不复制其涨跌。等价候选确实SELECTED但执行复用基线时仍属SELECTED_CANDIDATE，和未选现金有本质区别。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-037 拼接样本外研究指数并计算复利与跨窗回撤

用途：看整个选择政策经历的连续收益路径与损失。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §11–15/31–49，L293–396、L730–1115。
- 原文归属与关联：experiment研究投影；EXP-024资金重置契约不变，BKT-028回撤定义复用。
- 原文性质与限制：V1 POLICY与BASELINE两轨各从指数1开始，以每窗equity/startingEquity归一化乘上前窗末指数；第一窗保留初始点，后窗不重复初始边界点。选中用其曲线，未选现金平线。复利为各窗(1+r)乘积减1并核对末指数，不加总收益／EndingEquity。最大回撤从完整拼接曲线及跨窗历史峰值计算，不能只取各窗自身最大回撤。指数是合成研究投影，不写回Portfolio、不表示真实账户或跨窗转移资金。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-038 显示样本外选择覆盖率与零样本情况

用途：避免少数有候选的窗口掩盖整段研究的空白。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §50–59/140–141，L1116–1322、L2792–2829。
- 原文归属与关联：experiment覆盖与样本分母；COM-149显著展示，不另造默认充分性阈值。
- 原文性质与限制：V1 保存总窗W、选中S、未选N及S/W。全部未选时policy收益／回撤为0且覆盖0，selected-only统计为null/NOT_APPLICABLE，不能说策略稳定赚0%。仅选中窗计算正负比例、均值、中位数、总体标准差、最优／最差窗收益，零收益不算正或负；均值不同于复利，极值不是全局最佳候选。所有比率/统计用明确BigDecimal精度，分母0不补0。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §210–219/230–231/284–285，L3251–3345、L3470–3519、L4222–4238。selected-only分母排除CASH窗口，0覆盖明确，coverage与双轨同屏；不把零值与缺样本混用。

#### EXP-039 比较样本外政策与独立基线的表现

用途：明确收益改善发生在哪些已选窗口及整体路径。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §60–64，L1323–1409。
- 原文归属与关联：experiment基线相对事实；BKT-033兼容性、EXP-035输入核验先成立。
- 原文性质与限制：V1 已选窗收益差=候选forward−同窗baseline，超越率只计严格大于，tie不计；另记平均差、整体复利差与最终指数比。基线末指数0时relative wealth为null及明确状态。单一收益超越不自动表示总体更好，未选窗口不混入selected-only分母。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-040 观察验证到样本外的表现偏离与评价分布

用途：检视选中候选离开验证区间后的变化。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §65–71，L1410–1509。
- 原文归属与关联：experiment泛化描述；EXP-032选择用validation、EXP-033 forward事实不反向改选。
- 原文性质与限制：V1 每已选窗算ForwardReturn−ValidationReturn及跨窗均值／绝对偏离均值，负差不自动诊断过拟合。已选却缺ValidationReturn是lineage损坏，不能少算。若配置Evaluator，按选中窗统计Forward PASS率及FAIL/INDETERMINATE数；没配置则null/NOT_CONFIGURED，不伪造0或1；零选中亦无样本。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-041 汇总样本外交易活跃度与交易结果

用途：用实际样本数量解释窗口收益背后的交易行为。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §72–77，L1510–1621。
- 原文归属与关联：experiment pooled统计；BKT-026的completed trade／盈亏／ProfitFactor边界复用。
- 原文性质与限制：V1 汇总选中窗交易数、发生交易的窗口占比、赢亏数，胜率用总赢单/总trade而非平均窗口胜率，breakeven留分母。ProfitFactor用汇总GrossProfit/GrossLoss，零亏损按06D保留null及POSITIVE_WITH_NO_LOSS或NO_PROFIT_NO_LOSS。原始NetPnL求和可诊断，不替代policy复利或作主要稳健性指标。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-042 描述候选选择的集中程度与切换

用途：知道政策是否一直选择同一候选或经常空仓。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §78–83/127–130，L1622–1725、L2577–2650。
- 原文归属与关联：experiment selection path；EXP-032选择已冻结，不由统计改写。
- 原文性质与限制：V1 序列包含SELECTED:hash与NO_SELECTION；不同候选数不计空仓，集中度为最常选候选占已选窗比例。相邻状态变化包括进出NO_SELECTION，变化率分母W−1；CandidateSwitch只计相邻两窗均SELECTED且hash不同。频率／集中度不代表质量、不自动产生最终候选。聚合描述选择政策的OOS，未必是一个固定StrategyVersion的OOS。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-043 描述相邻已选窗口的参数稳定性

用途：区分候选身份改变和参数实际变化幅度。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §84–93，L1726–1923。
- 原文归属与关联：experiment参数距离；EXP-003冻结ParameterSpace／descriptor／assignment是唯一来源。
- 原文性质与限制：V1 只比相邻且均SELECTED窗口，不跨NO_SELECTION跳连。数值参数在冻结descriptor有效min/max下用绝对差除域宽，固定维度距离0；布尔／枚举同值0异值1，各可调维度等权均值，再以1−平均transition距离得稳定性指数。无可比transition或无可调维度为null/N/A，lineage缺失则聚合完整性失败。高低仅描述，不自动判好坏。数值descriptor缺少min/max的处理未明，不擅自用样例值域或当前配置补算，15J要求显式版本化而未补具体公式，留待关联审查。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §222–226，L3364–3427。要求严格复用08C canonical公式；某维度归一化细节未固定时须在WALK_FORWARD_OOS_METRICS_V1显式版本化，不能临时猜。15J descriptor仍允许min/max空，未给该情形具体距离，保留算法缺口而不阻功能提取。

#### EXP-044 以明确约束评价样本外稳健性

用途：回答一份具体规则是否被证据满足。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §106–117/122–126，L2206–2397、L2468–2576。
- 原文归属与关联：experiment RobustnessEvaluator；区别BKT-031单run评价与evolution生产批准。
- 原文性质与限制：V1 可选、不可变版本化typed WalkForwardMetricKey约束，GT/GTE/LT/LTE/EQ简单比较，不用脚本DSL或万能加权分。所有必要约束满足PASS、明确不满足FAIL、必要指标null/N/A/NOT_CONFIGURED/UNDEFINED不可判则INDETERMINATE；每项保存实际／预期／状态／原因，样例阈值非默认。混合明确FAIL与不可判时整体优先级未明确，与BKT-032同类缺口如实保留。可记录目标值但不自动排名Study。PASS不晋升Champion、不启Live、不修改选择或执行事实；多个规则各留结果，同定义／来源幂等。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §233–251/329–330，L3535–3761、L4750–4771。typed约束、无默认阈值、必要null→INDETERMINATE、多评价不覆盖及不自动晋升再确认；没有补明混合FAIL/不可判总体优先级，缺口仍保留。

#### EXP-045 区分事先登记的评价规则与事后分析

用途：让阈值是在观察结果前还是之后关联有迹可查。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §118–125/149–151/161–162，L2398–2550、L2997–3067、L3236–3273。
- 原文归属与关联：experiment评价来源；COM-149显示来源，个人确认与来源审计沿COM-047。
- 原文性质与限制：V1 Evaluator在Study进入RUNNING前不可变并关联才PRE_REGISTERED，DRAFT/VALIDATING/READY可登记；RUNNING之后新关联只能POST_HOC（§161补足§120只举COMPLETED后的例子）。provenance由登记历史决定，不让命令自填伪装。评价identity绑定aggregateHash、evaluatorHash与provenance，不进入执行hash、不反向改变TRAIN/选择/FORWARD；同聚合可多份评价且不覆盖旧记录。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15J关联：[15J](../../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §107/242–250，L1892–1915、L3637–3748。再次规定pre/post来源且不影响ExecutionResultHash；§107定义模型列robustnessEvaluatorDefinitionId，而§246要求不影响执行hash，需在定义hash投影中明确分离，本文未给完整投影。08C §161的RUNNING后只能POST_HOC仍为更精确时间边界，15J完成后例子不撤销它。

#### EXP-046 未来采用明确的无人入选替代政策

用途：研究使用基线或前次选择代替空仓时的不同含义。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §17–18，L425–470。
- 原文归属与关联：experiment未来OOS policy；EXP-036当前CASH，不能通过展示层悄悄改语义。
- 原文性质与限制：原文未来BASELINE_FALLBACK或PREVIOUS_SELECTION_FALLBACK须新明确版本，08C当前不支持。它们会改变覆盖与policy曲线解释，尚无本轮取舍批准。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

#### EXP-047 未来增加统计检验与风险调整研究方法

用途：在另行定义方法和适用样本后扩展稳健性分析。

- V1 来源：[08C](../../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §4，L127–153。
- 原文归属与关联：experiment未来研究方法；当前描述性指标EXP-038–043不自动提供统计显著性结论。
- 原文性质与限制：原文非目标并要求未来独立版本：Sharpe/Sortino、统计显著性检验、Monte Carlo重采样、bootstrap置信区间等只保留候选方法边界，尚无算法／默认阈值。多品种仍引用EXP-026，AI变更／演化与生产晋升回对应模块，不从此新增万能分数功能。
- 证据：08C全文已提取并核对已读07/08及06D；15J已核，本组必要关联已核，具体差异见C。讨论：未讨论。

## C. 必要关联与待核实

- 07A物化的冻结CANDIDATE、14G条件性DRAFT与04D未来overlay差异集中EXP-009，不据此改写原文或批准实现。
- 第4步本组47点来源／用途／性质／讨论状态已核。参数、比较公式、hash字段与重试规则留在已有功能点，未新增编号或决定合并；实验并行、逐窗执行、OOS聚合分别解决不同问题。07A/B、08A/B/C、14G及15J均已有正文对应，清除其过期待读标记。
- 运行与证据：BKT-014–034是历史执行／指标／评价主记录；EXP-019外层编排恢复不把中断的BKT子run复活或替换正式证据。普通实验候选全部终态即可汇总，与Walk-Forward缺必需phase结果即失败是不同层次。SHD-004/010实时隔离与屏障复用公共经济规则，不替代历史时间隔离；EVL-021所需单候选WF证据桥接仍是明确缺口，EXP-035不替任意多候选聚合背书。
- 候选与建议：EVL-013–018负责单个类型化变更／确定应用／去重，RSH-011负责AI建议到Experiment DRAFT，EXP-001–010才负责网格／预检／冻结候选。EVL-027/028可在完整代际证据后生成下一代，AIR-011只建议研究图；它们不授予在已冻结实验内追加结果驱动候选的权限，也未实现EXP-012未来自适应搜索。RSH-012/014的假设事前登记和独立证据，比EXP-045评价器登记范围更广，不能互相替代。
- 共性关系：COM-085/087/093调度／容量／恢复、COM-101配置、COM-127–133留存／归档、COM-148/149/151–153研究界面与证据查看、COM-190时间、COM-193命令幂等及COM-194–206/227/228质量／验收均引用已有主记录。冻结输入不自动保证模型文字或跨runtime字节复现，研究结果不产生正式晋升／Live权力。
- 保留原文设计缺口：EXP-002失败升级范围，006候选身份／排序算法版本，009物化入口，013旧表可选评价适配，022质量态映射，035固定候选证据，043可空范围与归一化距离，044混合失败／不可判优先级，045定义与执行hash投影。未来多品种／日历／抽样／替代空仓／统计方法仍标原性质，不作本轮取舍。
- 原文日志、指标维度与敏感值保护归COM-046/057；多人分权按DIR-001排除，个人可追溯与正确性仍需讨论。旧测试／任务／验收均仅作功能依据，未执行。

## D. 讨论位置

尚未进入逐点产品讨论；全局结果见INVENTORY，首卡进度与停点见[STATE](../../STATE.md)。
