# V2 开发手册编制入口

导航修订：r29。本目录是 `docs/replan` 上的现行 V2 整体技术设计编制区，版本机制依据 [GOV-009](../DECISIONS.md#gov-009)；产品规则来源见 [planning](../workspace/planning/README.md#v2编制的有效输入边界)，准确验收证据与当前授权见 [STATE](../STATE.md)。

## 当前阶段总览

| 阶段 | 范围 | 当前状态 |
| --- | --- | --- |
| P0 | 目录、覆盖、技术继承与防返工计划 | 已获 Human 文档验收 |
| P1 | 通用架构、行情与正式判断合同 | 文档设计已验收，`P1_EXIT_HUMAN_PASS` |
| P2 | 交易、经济、账户、安全及可靠保存／恢复 | 文档设计已验收，`P2_EXIT_HUMAN_PASS` |
| P3 | 完整共同模拟、Backtest、Shadow及必要跨层设计 | P3-01 SIMULATION r01 已获 Human 文档验收；P3-02 Backtest r02 及跨层 p302-r02 已获 Human 文档验收，`P3_02_HUMAN_PASS`；P3-03 Shadow r01 及四份 p303-r01 已获 Human 文档验收，`P3_03_HUMAN_PASS`；P3 阶段文档设计已获 `P3_EXIT_HUMAN_PASS` |
| P4 | 必要跨模块、安全及运维／测试设计整合 | P4 精简设计整合已获 Human 文档阶段验收，`P4_EXIT_HUMAN_PASS`；全部工程待验 |
| P5 | V2整体设计基线收口 | 尚未启动 |

**文档验收不等于工程 VERIFIED；工程验证尚未完成，V2 整体设计基线尚未完成。** P1 工程待验及 N1-V／N2-V／N2-C／N3-V／SEC-V／N4 仍开放，具体责任与非阻断意见见 [STATE](../STATE.md#当前v2-p2-exit-human文档验收记录)。

## 按用途查找规格

### architecture/：系统与跨层设计

| 规格 | 查找内容 |
| --- | --- |
| [SYSTEM](architecture/SYSTEM.md#overview) | 七模块、单体运行、通信及故障边界；[依赖与权威](architecture/SYSTEM.md#modules)、[后续交接](architecture/SYSTEM.md#handoff)、[架构验收设计](architecture/SYSTEM.md#acceptance) |
| [API](architecture/API.md#overview) | REST／SSE、查询与分页；[P2-02 增补](architecture/API.md#p202-api)、[P2-03／凭据增补](architecture/API.md#p203-api)；[P3-02 Backtest 已验收](architecture/API.md#p302-api)；[P3-03 Shadow 已验收](architecture/API.md#p303-api) |
| [FRONTEND](architecture/FRONTEND.md#overview) | 页面、表单、状态与反馈；[P2-02 增补](architecture/FRONTEND.md#p202-frontend)、[P2-03／凭据增补](architecture/FRONTEND.md#p203-frontend)；[P3-02 Backtest 已验收](architecture/FRONTEND.md#p302-frontend)；[P3-03 Shadow 已验收](architecture/FRONTEND.md#p303-frontend) |
| [PERSISTENCE](architecture/PERSISTENCE.md#overview) | 数据模型、唯一约束、事务及锁序；[P2-02 增补](architecture/PERSISTENCE.md#p202-model)、[P2-03／凭据增补](architecture/PERSISTENCE.md#p203-model)；[P3-02 Backtest 已验收](architecture/PERSISTENCE.md#p302-model)；[P3-03 Shadow 已验收](architecture/PERSISTENCE.md#p303-model) |
| [RECOVERY](architecture/RECOVERY.md#overview) | 来源恢复、原操作核查与故障矩阵；[P2-02 增补](architecture/RECOVERY.md#p202-recovery)、[P2-03／凭据增补](architecture/RECOVERY.md#p203-recovery)；[P3-02 Backtest 已验收](architecture/RECOVERY.md#p302-recovery)；[P3-03 Shadow 已验收](architecture/RECOVERY.md#p303-recovery) |
| [SECURITY r02](architecture/SECURITY.md#secrets) | 本地凭据、自动解锁及安全合同；保留已确认的 AES-256-GCM／同机主密钥、96 位随机 nonce、无永久台账方案 |
| [OPERATIONS r01](architecture/OPERATIONS.md#overview) | P4 阶段文档设计已获 [Human 验收](../STATE.md#当前-v2-p4-human-文档验收记录)；本地启动、配置与秘密、健康诊断、一致备份／恢复、资源预算及临时日志；[未来运维验收](architecture/OPERATIONS.md#acceptance) 全部 NOT_EXECUTED |

### quality/：综合质量设计

| 规格 | 查找内容 |
| --- | --- |
| [INTEGRATION-ACCEPTANCE r01](quality/INTEGRATION-ACCEPTANCE.md#overview) | P4 阶段文档设计已获 [Human 验收](../STATE.md#当前-v2-p4-human-文档验收记录)；统一承接测试分层、故障覆盖及整链验收；七模块交接、RD／IRR／PLAN 与全部原固定测试的责任及证据，全部 NOT_EXECUTED |

P4 已按 [GOV-009](../DECISIONS.md#gov-009) 和 Human 正式授权，将原 TEST-STRATEGY、FAILURE-CASES、INTEGRATION-ACCEPTANCE 三类职责集中到这一份质量规格；不创建另两份文件。SYSTEM／HBP 等旧阶段目录及“未启动”措辞按其编制时点读取，现行授权和停点见 STATE；原工程责任完整保留。历史目录与平台／数据库／凭据文件／备份／资源尚未实测的两项非阻断 NOTE 已被 Human 接受，详见 [P4 验收记录](../STATE.md#当前-v2-p4-human-文档验收记录)。

两份 P4 r01 技术文件中的 `DRAFT / READY_FOR_INDEPENDENT_REVIEW` 保留为原编制提交时的历史状态，全部正文及 Blob 不变；当前 `P4_EXIT_HUMAN_PASS` 由 STATE 与本页接续记录，不表示工程 VERIFIED。

### contracts/：共同合同

| 规格 | 查找内容 |
| --- | --- |
| [MARKET-DECISION](contracts/MARKET-DECISION.md#overview) | 行情时间、固定输入、质量、正式轮及候选可靠交接 |
| [ORDER-ECONOMICS](contracts/ORDER-ECONOMICS.md#overview) | 稳定身份、预占与发送边界、成交费用及一次经济效果 |
| [ACCOUNT-RECONCILIATION](contracts/ACCOUNT-RECONCILIATION.md#overview) | 唯一有界核对、可靠读存与业务核清、覆盖差异及灾后边界 |
| [SIMULATION r01](contracts/SIMULATION.md#overview) | P3-01 共同模拟合同已获 Human 文档 PASS；[时间与输入](contracts/SIMULATION.md#input)、[订单／费用](contracts/SIMULATION.md#orders)、[顺序／控制](contracts/SIMULATION.md#sequence)、[保存／恢复](contracts/SIMULATION.md#persistence)、[固定验收设计](contracts/SIMULATION.md#acceptance) |

### modules/：已编制模块

| 规格 | 查找内容 |
| --- | --- |
| [Market](modules/MARKET.md#overview) | 行情适配、获取、重试／重连、缓存及查看／另存 |
| [Strategy](modules/STRATEGY.md#overview) | 版本、算法、买入组合、机会、止盈及正式判断／状态恢复 |
| [Portfolio r01](modules/PORTFOLIO.md#overview) | 资金、组与预占、份额成本、精确分配及差额更正 |
| [Trading r01](modules/TRADING.md#overview) | 原意图／请求、唯一发送交接、委托、成交费用及持久交付 |
| [Account r01／credential-r02](modules/ACCOUNT.md#overview) | 身份、外部观察、覆盖、核清、恢复及凭据引用／故障 |
| [Backtest r02 已验收](modules/BACKTEST.md#overview) | BKT-01～07：[数据集](modules/BACKTEST.md#datasets)、[单次执行](modules/BACKTEST.md#execution)、[结果](modules/BACKTEST.md#results)、[参数](modules/BACKTEST.md#parameters)、[滚动／公平](modules/BACKTEST.md#rolling)、[任务恢复](modules/BACKTEST.md#tasks)、[未来验收](modules/BACKTEST.md#acceptance) |
| [Shadow r01 已验收](modules/SHADOW.md#overview) | SHD-01～06：[启动与唯一资格](modules/SHADOW.md#start)、[实时判断／观察](modules/SHADOW.md#observe)、[模拟经济](modules/SHADOW.md#execution)、[四类控制](modules/SHADOW.md#controls)、[恢复／固定版本](modules/SHADOW.md#recovery)、[异常终止](modules/SHADOW.md#abnormal-termination)、[结果历史](modules/SHADOW.md#results)、[未来验收](modules/SHADOW.md#acceptance) |

P3-01 [SIMULATION](contracts/SIMULATION.md) r01 为 `CONFIRMED / P3_01_HUMAN_PASS`：Human 已接受准确提交 `d9a7810a20ecd841017526d1ce3d74a6fe4faf0f` 上的独立审核 `PASS_WITH_NOTES`，仅批准文档设计；30 项未来测试设计未执行，尚未工程 VERIFIED。P3-02 首轮独立审核为 REWORK_REQUIRED；[BACKTEST r02](modules/BACKTEST.md) 及四份跨层 p302-r02 已针对 R1 执行领域／意图来源、R2 受损异常终止作定向修订；Human 已接受准确提交 `906049703669cd6a5a242eb10dfd697c27da2867` 上的独立审核 `PASS_WITH_NOTES`，正式批准 `P3_02_HUMAN_PASS`，状态为 `CONFIRMED`，仅限文档技术设计；原 16 组及 R1/R2 补充的 12 个子场景均未执行。Human 已接受准确提交 `cf11e7d9f980bcba1c9c33c2103d6c1c309f197e` 上的 P3-03 独立审核 `PASS_WITH_NOTES`，正式批准 [Shadow r01](modules/SHADOW.md) 与四份跨层 p303-r01 的 `P3_03_HUMAN_PASS`，状态为 `CONFIRMED`，仅限文档技术设计；SHD-T01～20 全部 NOT_EXECUTED，不表示工程 VERIFIED。P3-EXIT 整体设计已获 Human 文档验收，准确依据及范围见 [STATE](../STATE.md#当前-v2-p3-exit-human-文档验收记录)；P4 已获 Human 文档阶段验收，准确依据见 [STATE](../STATE.md#当前-v2-p4-human-文档验收记录)；P5、V3、代码开发及工程测试仍未启动。

## 编制计划与后续阶段

[HANDBOOK-PLAN r11](HANDBOOK-PLAN.md)接续已批准的逐版本路线，保留七模块70项能力、全部RD／IRR及PLAN补充测试责任；原P0入库记录和停点按历史读取，当前授权与状态见STATE。

| 需要了解 | 计划入口 |
| --- | --- |
| 阶段依赖与目标文档职责 | [阶段路线](HANDBOOK-PLAN.md#phase) · [目标文件责任](HANDBOOK-PLAN.md#directory) |
| 编制质量与自检要求 | [质量要求](HANDBOOK-PLAN.md#quality) · [自检与执行](HANDBOOK-PLAN.md#gate) |
| 能力覆盖及未来验收依据 | [覆盖附录](HANDBOOK-PLAN.md#coverage) · [RD／IRR 与补充验收](HANDBOOK-PLAN.md#testing) |
| 技术来源与防返工经验 | [V1 技术继承](HANDBOOK-PLAN.md#inheritance) · [开发经验](HANDBOOK-PLAN.md#lessons) |
| 最终版本的独立交付与未来开发组织 | [main 正式交付](HANDBOOK-PLAN.md#main) · [未来有限并行](HANDBOOK-PLAN.md#parallel) |

P3 完整模拟与两模块文档设计收口已获 Human 验收；后续路线为 **P4精简设计整合 → P5整体设计基线收口**，P4 已获 `P4_EXIT_HUMAN_PASS`，P5 尚未启动。P3的API／前端／持久化／恢复和RD-13～15、IRR-006～007不减；P4保留七模块一致性、资金与交易安全、恢复及全部未来验收责任，质量文档可按需合并，不要求运行工程测试；P5固定准确设计基线与有效清单，不提前编写详细编码批次。`V2_DESIGN_BASELINE_CONFIRMED`仅可在未来P5经独立审核、Human批准后使用，本批未通过。

**V3起另行授权开展完整详细开发设计**，覆盖实际功能交付、组件／接口／数据、前端、流程／异常／并发／恢复、测试与开发安排；可有据优化前版，实质变化先交Human。最终验收版本须自足、可移动、可独立开发，不能靠引用V2或planning补齐规则；草稿可分批完成。V3尚未启动，V4+仅为按实际需要继续完善的可能性，不机械重复P0～P5。

最终获Human认可的完整版本，经独立复制／集成授权和安全核验后整体接入main同名版本目录，例如`docs/V3.0/`→`main:docs/V3.0/`，保持内部结构、内容和引用；不拆分V2到main根目录，不合并整个docs/replan。正式开发仅采用这一获认可版本，其他版本保留历史效力；版本通过、复制、main集成及代码开发分别授权，根入口适配不改写版本正文。

各阶段编制仍需明确启动，规格落盘不自动成为CONFIRMED；P1起按需使用Work，其结果先经普通ChatGPT会话独立审核。[IMPLEMENTATION-READINESS](../workspace/planning/IMPLEMENTATION-READINESS.md)中的RD／IRR仍是未来验收依据，V1仅按具体问题溯源，不恢复排除功能。

## 已确认范围与历史审核

下表仅作验收导航，详细历史、准确提交、工程待验和当前授权统一见 [STATE](../STATE.md)，不在本页重复维护状态账本。

| 已验收范围 | 保持的确认状态 |
| --- | --- |
| P1-01～03 与 P1-EXIT | 八份核心规格原 P1 范围均 CONFIRMED；API r02、FRONTEND r02、PERSISTENCE r01、RECOVERY r02 及其余已确认修订保持 |
| P2-01 | ORDER-ECONOMICS、ACCOUNT-RECONCILIATION 两份共同合同已获 Human 文档 PASS，保持 CONFIRMED |
| P2-02 | TRADING／PORTFOLIO r01 及 API／FRONTEND／PERSISTENCE／RECOVERY 四文 p202-r01 已获 Human 文档 PASS，保持 CONFIRMED |
| P2-03 r01 | ACCOUNT／SECURITY r01 与四文 p203-r01 的历史 Human 文档 PASS 保留；未改范围继续有效 |
| 凭据 r02 | SECURITY r02、ACCOUNT credential-r02 与四文 p203-r02 凭据范围已获 Human 文档 PASS，接续 CONFIRMED；未改范围沿用原验收 |
| P2-EXIT | Human 已接受阶段完整性独立审核 PASS_WITH_NOTES，正式批准 `P2_EXIT_HUMAN_PASS`，仅限文档设计阶段 |
| P3-01 | SIMULATION r01 已获 `P3_01_HUMAN_PASS`；独立审核为 PASS_WITH_NOTES，仅限文档设计，SIM-01～SIM-30 仍未执行 |
| P3-02 | BACKTEST r02 及四份跨层 p302-r02 已获 `P3_02_HUMAN_PASS`；独立审核为 PASS_WITH_NOTES，仅限文档设计，BKT-T01～16 及 12 个 R1/R2 子场景仍未执行 |
| P3-03 | SHADOW r01 及四份跨层 p303-r01 已获 `P3_03_HUMAN_PASS`；独立审核为 PASS_WITH_NOTES，仅限文档设计，SHD-T01～20 仍未执行 |
| P3-EXIT | Human 已接受准确提交 `d16fc5065557791f5f33445f60480698133bf403` 的整体设计独立审核 PASS_WITH_NOTES，正式批准 `P3_EXIT_HUMAN_PASS`；范围与非阻断导航 NOTE 见 [STATE](../STATE.md#当前-v2-p3-exit-human-文档验收记录)，工程待验保持 |
| P4-EXIT | Human 已接受准确提交 `27dfd964de023fbedd0f595500406636d40c79c9` 的 P4 精简设计整合独立审核 PASS_WITH_NOTES，正式批准 `P4_EXIT_HUMAN_PASS`；两项已接受非阻断 NOTE 见 [STATE](../STATE.md#当前-v2-p4-human-文档验收记录)，工程待验保持 |

本批仅执行 DOCS_ONLY / P4-HUMAN-ACCEPTANCE：在 STATE 与本页记录已作出的 P4 Human PASS 并安全同步；两份 P4 r01、七模块、四共同合同、六份既有架构及全部其他文件的正文、原修订、状态和 Blob 不变，STATE 旧历史逐字保留。P0～P3-EXIT 全部 Human 验收保持；本轮不重新编制或重审技术规格。完成一次正常提交、安全推送及准确新 SHA 两文全文回读后，停于 `P4_EXIT_HUMAN_PASS_RECORDED_READY_FOR_STATE_VERIFICATION`，等待 ChatGPT 独立状态核验，不需 Human 再次批准 P4。P1 工程待验、N1-V／N2-V／N2-C／N3-V／SEC-V／N4、RD／IRR／L15／L16、SIM／BKT／SHD／SEC、全部 P1／P2 固定测试及 P4-I01～16／OPS-01～11仍开放，按原规格保持 NOT_EXECUTED／IMPLEMENTATION_UNVERIFIED。P5、V3、工程测试、代码开发、真实账户／交易和 main 集成未启动，V2 整体设计基线未批准；实际同步结果见 Git 与完成回执，当前授权与未决见 STATE。

[文档总入口](../README.md) · [当前产品规划](../workspace/planning/README.md) · [工作状态](../STATE.md) · [执行规则](../WORKFLOW.md) · [重要决定](../DECISIONS.md) · [历史讨论与来源](../workspace/README.md)
