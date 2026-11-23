# QSP 新规划区

本目录负责当前产品功能、使用场景与业务规则的主定义，以完整使用流程说明功能、自动行为、异常影响和重要取舍；已验收的整体技术设计及规格导航见 [V2 README r31](../../../README.md)，产品规划与技术设计各按其职责使用。

**V2 P0～P5 已完成 Human 文档验收，`V2_DESIGN_BASELINE_CONFIRMED` 已获正式批准。** 工程验证尚未完成，V3 尚未启动；准确验收依据见 [P5 Human 验收记录](../../STATE.md#p5-human-acceptance)，当前阶段、授权、未决与停点见 [STATE](../../STATE.md)。保存规划或技术规格不自动构成批准或开发授权。

## 当前入口与阅读顺序

先核验现场并读[STATE](../../STATE.md)、[WORKFLOW](../../WORKFLOW.md)和本页，再按下列层级读取与实际议题有关的材料。当前七模块版本为**Market r05、Strategy r06、Portfolio r03、Trading r02、Account r02、Backtest r03、Shadow r04**。

## V2编制的有效输入边界

| 层级 | 材料 | 使用与效力 |
| --- | --- | --- |
| 第一层：当前产品功能主定义 | [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)、[COMMON](COMMON.md)、下表七份qsp模块规划 | 提取现行功能、业务规则、用户操作及模块职责；总览说明整体，共性说明协作，各模块保留所属规则的完整主定义。必要安全摘要可在关联位置保留，但不另定义同一规则 |
| 第二层：决定、工程证据与验收 | [DECISIONS](../../DECISIONS.md)、[IMPLEMENTATION-READINESS](IMPLEMENTATION-READINESS.md) | DECISIONS核实确认事实及准确替代范围。排查报告提供公开证据、工程风险、15个未来确定性验收案例和实施依赖，不自动产生新产品功能，不证明实现／账户验证通过 |
| 第三层：历史与辅助材料 | [V1.0](../../../../V1.0/README.md)、[旧modules](../README.md)、[INVENTORY](../INVENTORY.md)、[COMMON-REVIEW](../COMMON-REVIEW.md)、[INTEGRATION-REVIEW](INTEGRATION-REVIEW.md)、[STATE历史](../../STATE.md) | 仅在核实来源、遗漏、历史决定或具体争议时定向读取；不直接转为当前首版需求、默认值或执行授权 |

现行描述若与更新的正式决定冲突，须核实具体对象、版本和替代范围并修正，**不能凭文件阅读顺序裁决**。不得递归扫描docs后机械合并全部功能，也不禁止为真实疑点读取必要历史。第一层文件中明确标为来源、历史候选或待验证的段落仍按其效力使用；历史保留不等于首版实现。STATE开头管当前任务授权，其历史不作为新增功能来源；WORKFLOW管执行流程，本页管阅读与来源，不另建业务权威。

| 当前文件 | 完整主定义及联读边界 |
| --- | --- |
| [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md) | 产品用途、七模块关系与整体流程；来源历史和当前规则分开 |
| [COMMON](COMMON.md) | 跨模块共同约束、事实归属和隔离；保留必要安全摘要并指向所属模块 |
| [Market r05](qsp-market.md) | 轻量供数、行情有效性、缓存及交付；峰值、持仓接续分别引用Strategy／Portfolio／Trading |
| [Strategy r06](qsp-strategy.md) | EMA／SMA、S01／S03／S08、完整买入组合、六类机会控制、固定／浮动止盈、只读版本比较及判断／状态恢复 |
| [Portfolio r03](qsp-portfolio.md) | 唯一资金核算、本金／盈利、持仓份额、稳定结算及真实差额更正；费用事实由Trading提供 |
| [Trading r02](qsp-trading.md) | 委托、原请求、执行与费用事实、人工冲突及启停；实现共同模拟模型的隔离执行，不另选模型 |
| [Account r02](qsp-account.md) | 账户身份、外部事实、覆盖与核对；可靠读存和业务核清分开，Portfolio仍唯一核算 |
| [Backtest r03](qsp-backtest.md) | 数据集、历史执行、参数比较及滚动验证；[§3](qsp-backtest.md#model)是Backtest／Shadow共同模拟模型唯一主定义 |
| [Shadow r04](qsp-shadow.md) | 每场固定策略版本的独立实时模拟、可知边界及操作／恢复；复用Backtest共同模型，独立资金、订单、持仓、状态和结果 |

## 首版范围与排除项

[PLAN-014](../../DECISIONS.md#plan-014)下首版独立指标为EMA／SMA，交付S01／S03／S08所需直接计算；S01合法绑定及位置、S03正确相邻前根、S08同根quote成交额保持。买入完整AND／OR／加权、必要嵌套与三态、六类机会控制、逐笔固定／浮动止盈、正式记录及交易／恢复保护均保留，具体规则只按模块主定义。

- 另外九类已确认指标仅保留设计与算法历史，暂缓首版代码、接口、配置界面及验收，不自动排后续版本；准确清单见[Strategy §3](qsp-strategy.md#components)。未选14项信号只作规划参考。
- PLAN-016首版排除独立自定义卖出组及止盈AND／OR自定义信号，未来仅保留扩展方向；不建空接口、配置或兼容引擎。Shadow场内热切换、暂停待应用及多版本分段执行不进入首版，新规则须按原收尾／名额释放条件另建，旧结果保留，实盘切换不变。
- 旧综合评分／颜色、利润复投、旧Paper撮合和研究晋升平台不恢复；旧结果与确认事实仍保留，不建兼容引擎或迁移旧活动任务。
- 固定500ms及强制UTC评估相位已退出，不能作为默认或验收前提；现行完整后续秒与迟到边界按[PLAN-013](../../DECISIONS.md#plan-013)及Backtest §3。
- 不恢复无真实用途的通用指标、数据或治理平台，不增加第二账本、重复核对或审批流程。按需计算、同轮持久依据复用、兼容固定输入共享，均受原隔离、保存与核查规则约束。

## 工程依据与历史复核

按[PLAN-016](../../DECISIONS.md#plan-016)已落实七项已确认方案：Strategy首版自动卖出仅固定／浮动止盈，Shadow每场固定策略版本；其余五项保持财务与IOC／GTC规则，简化部分成交展示、复用回测能力及收敛只读版本比较。其他模块不机械升版；该批次当时未编制V2手册。[PLAN-015](../../DECISIONS.md#plan-015)轻量运行日志及留存澄清保持。分类、关键事件与资源生命周期见[COMMON](COMMON.md#runtime-logs)，实时输出见[Strategy](qsp-strategy.md#live-output)，交易展示关联见[Trading](qsp-trading.md#event-display)；两类临时日志不代替正式记录或恢复依据，实际能力尚待实施验证。

此前三模块实现轻量化只补充已有规划的编制约束：统一执行事实与经济应用入口、取消处理复用、Portfolio计算及展示复用；见[Portfolio计算与保护](qsp-portfolio.md#capital)、[核算](qsp-portfolio.md#returns)、[展示](qsp-portfolio.md#collaboration)及[Trading执行链](qsp-trading.md#execution)、[撤核](qsp-trading.md#recovery)、[事实归并](qsp-trading.md#facts)和[COMMON](COMMON.md)。[Account §4—6](qsp-account.md#reconcile)已完整定义同一有界核对、读存／核清分离及现有差异详情，版本、产品规则和决定编号保持；该次差异的待独立Human复核事实保留，不由后来的P0入库或本次导航整理冒充通过。

[开发前排查](IMPLEMENTATION-READINESS.md)固定输入为`b4f3207f0de26ccdd76b0ddd823a96c4367531df`，成果提交为`127a5cf51057cdfbc9e575ba9eff0d0189b1e0fd`。报告原样保留：当时登记0项BLOCKER、8项VERIFY_LATER、1项DOC_CLEANUP及15个未来确定性案例。第6节的旧措辞建议已由此前净化接续，报告不追改为当前行号或新的检查结论；8组工程验证及15例仍是后续依据，PLAN-016给出本批准确关联，未变成已通过的代码测试；原报告不覆盖本轮两项产品范围修订。最高返工风险仍是判断／原请求／预占／成交／结算的持久关联及一次经济效果；公开样本、官方说明与具体账户／实现未验明确分开。

[全局一致性审计](INTEGRATION-REVIEW.md)的固定输入是`81fddf508b499b962302e4be03527c18b457f00f`（Strategy r04、Shadow r03，其余模块版本同上）。当时未发现P0／P1，登记8项P2并推演18个场景；这是历史审计，不覆盖Strategy r05／r06、Shadow r04、后续净化或日志增补，也不成为新的业务权威。其IR-001旧待定说明随当前正文及准确PLAN替代关系解释，不重开已确认选择。

既往文档复核事实继续保留：Portfolio r03对应`84bf08ba7eddd698aa1dda4d6497828be52729a7`（内容提交`1f7747aa8203472acdca56192b3e128b9d6e2f7b`）；Trading＋Account r02对应`f68583ebd0164b0147d05b6b48874f1e45dafe02`；此前用户已接受Backtest＋Shadow r03独立差异复核通过结论。各次范围和未覆盖事项见相应页首及STATE历史，不声称取得其他窗口完整报告，也不当作接口／交易运行验收。Strategy r05及此前必要关联的待复核历史保留；用户提供的834fd26轻量日志核心方案通过结论与58b0ad7留存修正待复核分开。本次PLAN-016文档自检不代替Strategy r06／Shadow r04及关联的独立Human差异复核。

## 来源保留与执行边界

初始化轮已明确平铺七模块，并将experiment的参数比较与滚动验证并入Backtest，不再确认目录方案、不新建modules子目录或空模块。2026-11-04产品总览与2026-11-03策略交接稿在r01接入时全文读取，原版本、哈希及效力见PRODUCT-OVERVIEW；旧材料中的执行建议不代替当前授权。旧[Backtest](../modules/backtest.md)与[experiment](../modules/experiment.md)保留，不生成qsp-experiment.md；八轮讨论与旧11个容器不改写为七轮／七个历史对象。

旧决定、用户确认和来源证据保持，未被现行规划覆盖的能力按具体疑点判断，不自动删除或全部继承，不双向重写旧稿。当前任务及提交／同步按[STATE](../../STATE.md)、[WORKFLOW](../../WORKFLOW.md)和Human明确指令执行；PLAN-016记录该批七项已确认选择及共用能力约束，PLAN-015及此前决定按准确替代范围保留；历史审计与排查报告原文保持，不新增独立报告、任务包、模块或平台。V2 P0～P5已完成Human文档验收，现行已验收技术规格见[V2 README r31](../../../README.md)，准确验收依据见[STATE](../../STATE.md#p5-human-acceptance)，版本路线仍按[HANDBOOK-PLAN r11](../../../HANDBOOK-PLAN.md)；V3及后续版本尚未启动，须独立授权，工程开发和真实账户／交易操作亦须另行明确授权。历史审计、旧讨论稿与只读V1仅按其准确效力参考，不替代现行规划或V2技术规格。
