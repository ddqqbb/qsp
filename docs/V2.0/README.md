# V2 已验收历史技术设计与资料来源

V2整体技术设计已获Human验收，保留为历史设计及来源；当前已批准的产品与系统技术设计见[V3 README](../V3.0/README.md)，开放工程及真实账户责任见[V3 VERIFICATION](../V3.0/VERIFICATION.md)。版本职责按[GOV-010](history/DECISIONS.md#gov-010)读取，V2不覆盖V3已确认的替代规则。

本目录的`history/`保存跨版本工作证据：[验收与阶段记录](history/STATE.md)、[重要决定](history/DECISIONS.md)、[历史流程](history/WORKFLOW.md)及[讨论与来源地图](history/workspace/README.md)。归档不撤销Human决定；这些记录及HANDBOOK-PLAN中的V2 P0～P5路线不自动授权未来工作。V4规划尚未启动，规划、编制、代码开发与真实交易均须分别授权。

> 以下保留r31编制与验收导航作为历史记录，仅修正迁移所需链接。旧“当前”“本批”“V3尚未启动”及阶段安排均按当时语境读取，不是当前执行指令；V2批准SHA、已验收设计和未执行工程责任保持。

导航修订：r31。本目录是 `docs/replan` 上的现行 V2 整体技术设计编制区，版本机制依据 [GOV-009](history/DECISIONS.md#gov-009)；产品规则来源见 [planning](history/workspace/planning/README.md#v2编制的有效输入边界)，准确验收证据与当前授权见 [STATE](history/STATE.md)。

## 当前阶段总览

| 阶段 | 范围 | 当前状态 |
| --- | --- | --- |
| P0 | 目录、覆盖、技术继承与防返工计划 | 已获 Human 文档验收 |
| P1 | 通用架构、行情与正式判断合同 | 文档设计已验收，`P1_EXIT_HUMAN_PASS` |
| P2 | 交易、经济、账户、安全及可靠保存／恢复 | 文档设计已验收，`P2_EXIT_HUMAN_PASS` |
| P3 | 完整共同模拟、Backtest、Shadow及必要跨层设计 | P3-01 SIMULATION r01 已获 Human 文档验收；P3-02 Backtest r02 及跨层 p302-r02 已获 Human 文档验收，`P3_02_HUMAN_PASS`；P3-03 Shadow r01 及四份 p303-r01 已获 Human 文档验收，`P3_03_HUMAN_PASS`；P3 阶段文档设计已获 `P3_EXIT_HUMAN_PASS` |
| P4 | 必要跨模块、安全及运维／测试设计整合 | P4 精简设计整合已获 Human 文档阶段验收，`P4_EXIT_HUMAN_PASS`；全部工程待验 |
| P5 | V2整体设计基线收口 | Human 已接受独立审核 PASS，正式批准 `V2_DESIGN_BASELINE_CONFIRMED`；仅限文档设计，工程待验保持 |

**V2 整体设计基线已获 Human 正式文档验收，状态为 `V2_DESIGN_BASELINE_CONFIRMED`；没有工程 VERIFIED。** 准确依据见 [P5 Human 验收记录](history/STATE.md#p5-human-acceptance)。P1 工程待验及 N1-V／N2-V／N2-C／N3-V／SEC-V／N4 仍开放，具体责任与非阻断意见见 [STATE](history/STATE.md#当前v2-p2-exit-human文档验收记录)。

### P5 整体设计基线与审核来源

P5 候选收口 `DOCS_ONLY / P5-V2-DESIGN-BASELINE-CLOSURE` 的实际起点及原技术审核源均为 [`46a203dedeff850ff36e50da8af13ebf29dc6396`](https://github.com/ddqqbb/qsp/tree/46a203dedeff850ff36e50da8af13ebf29dc6396)；已获 ChatGPT 独立审核 `PASS` 及 Human 正式验收的候选提交为 [`98980979e81d667fc30734854b68bc05225aff53`](https://github.com/ddqqbb/qsp/commit/98980979e81d667fc30734854b68bc05225aff53)。下方四类导航共 **19 份有效技术规格（架构7、合同4、模块7、质量1）**，有效正文及 Blob 以该已审核候选提交为准，与原技术来源完全相同；本次仅同步验收状态，不形成技术新修订。各主修订及跨阶段增补共同生效，不能只读取原 P1 正文；凭据 p203-r02 仅替代其明确范围，其余 p203-r01 继续有效。以下保留候选收口时的核查范围与结论，本次不重做技术审核。

- **产品与能力：**同一源提交内的 [planning 当前层级](history/workspace/planning/README.md#v2编制的有效输入边界)、七模块规划及 DECISIONS 提供产品来源；[HBP r11 附录A](HANDBOOK-PLAN.md#coverage)保留唯一70项计划对照。已逐项核到所属模块正文、适用共同合同／跨层接口、保存／异常／恢复及未来验收：Market 6、Strategy 11、Portfolio 16、Trading 14、Account 10、Backtest 7、Shadow 6。去向汇总见[综合验收§7](quality/INTEGRATION-ACCEPTANCE.md#coverage)，本页不复制第二份能力台账。
- **现行范围：**个人本地 Binance BTC/USDT 现货、15分钟框架、默认15秒可配置正式判断、默认5秒可配置普通展示及必要后台1秒输入分离；Strategy r06 产品范围、本金周转而盈利不自动复投、Backtest／Shadow 固定输入与版本边界保持。未恢复排除功能或增加业务模块。
- **一致性与安全：**已实际分段阅读19份技术正文及必要来源，核对四共同合同、SYSTEM 原15条依赖、唯一事实权威与正常／失败交接，未发现 DESIGN_BLOCKER。N1 唯一真实发送、N2 一次经济效果及费用分类、N3 唯一有界核对、Security r02 和恢复保护保持；API／前端／存储／恢复／运维可沿原身份与可靠结果接续。Backtest、Shadow 复用 SIMULATION 唯一技术模型及原 Trading／Portfolio 能力，真实发撤单、私有账户和凭据通路隔离；R1／R2及四层 p302-r02、p303-r01 均纳入候选收口时的核查。该核查是当时的 Codex 自检，不替代其后已获 Human 接受的 ChatGPT 独立审核 PASS。
- **验收与待证：**[综合验收§4](quality/INTEGRATION-ACCEPTANCE.md#responsibilities)及[§5](quality/INTEGRATION-ACCEPTANCE.md#inherited-tests)完整承接 RD-01～15、IRR-001～008、L15-01～03／L16-01～05、P1／P2 原固定测试、SIM-01～30、BKT-T01～16及12个R1／R2子场景、SHD-T01～20和SEC原测试；另有[P4-I01～16](quality/INTEGRATION-ACCEPTANCE.md#scenarios)与[OPS-01～11](architecture/OPERATIONS.md#acceptance)。核对包含原条件、主责、必须／禁止结果及证据要求，全部仍为 `NOT_EXECUTED / IMPLEMENTATION_UNVERIFIED`；IRR-009仍是历史 DOC_CLEANUP。N1-V／N2-V／N2-C／N3-V／SEC-V／N4、P1工程待验、真实账户能力及所有原开放项不关闭。
- **必要验证依赖：**未来另获授权后，先证明唯一发送、可靠事实、精度、事务与恢复，再验证完整经济链、外部核对和共同模拟，最后组合验证跨模块故障、真实本机环境与资源压力。这仅说明技术依赖，不编排 V3 编码任务或启动实施。

P0～P4 的 Human 文档验收按下方历史导航及 STATE 保持；规划来源、现行技术规范、历史验收事实和未来测试要求各按其效力读取。旧 SYSTEM／HBP 的阶段状态、P5详细实施计划及自足交付措辞按 [GOV-009](history/DECISIONS.md#gov-009)与 HBP r11 的准确替代范围理解，不恢复旧路线；P4 两项已接受 NOTE 继续见下文。P5 已经独立审核 PASS 并获 Human 正式文档验收，V3 尚未授权；基线确认不表示 V2 已具备 V3 级自足、可移动和最终编码准备。

## 按用途查找规格

### architecture/：系统与跨层设计

| 规格 | 有效修订 | 查找内容 |
| --- | --- | --- |
| [SYSTEM](architecture/SYSTEM.md#overview) | r01 | 七模块、单体运行、通信及故障边界；[依赖与权威](architecture/SYSTEM.md#modules)、[后续交接](architecture/SYSTEM.md#handoff)、[架构验收设计](architecture/SYSTEM.md#acceptance) |
| [API](architecture/API.md#overview) | P1 r02；p202-r01；p203-r02；p302-r02；p303-r01 | REST／SSE、查询与分页；[P2-02 增补](architecture/API.md#p202-api)、[P2-03／凭据增补](architecture/API.md#p203-api)；[P3-02 Backtest 已验收](architecture/API.md#p302-api)；[P3-03 Shadow 已验收](architecture/API.md#p303-api) |
| [FRONTEND](architecture/FRONTEND.md#overview) | P1 r02；p202-r01；p203-r02；p302-r02；p303-r01 | 页面、表单、状态与反馈；[P2-02 增补](architecture/FRONTEND.md#p202-frontend)、[P2-03／凭据增补](architecture/FRONTEND.md#p203-frontend)；[P3-02 Backtest 已验收](architecture/FRONTEND.md#p302-frontend)；[P3-03 Shadow 已验收](architecture/FRONTEND.md#p303-frontend) |
| [PERSISTENCE](architecture/PERSISTENCE.md#overview) | P1 r01；p202-r01；p203-r02；p302-r02；p303-r01 | 数据模型、唯一约束、事务及锁序；[P2-02 增补](architecture/PERSISTENCE.md#p202-model)、[P2-03／凭据增补](architecture/PERSISTENCE.md#p203-model)；[P3-02 Backtest 已验收](architecture/PERSISTENCE.md#p302-model)；[P3-03 Shadow 已验收](architecture/PERSISTENCE.md#p303-model) |
| [RECOVERY](architecture/RECOVERY.md#overview) | P1 r02；p202-r01；p203-r02；p302-r02；p303-r01 | 来源恢复、原操作核查与故障矩阵；[P2-02 增补](architecture/RECOVERY.md#p202-recovery)、[P2-03／凭据增补](architecture/RECOVERY.md#p203-recovery)；[P3-02 Backtest 已验收](architecture/RECOVERY.md#p302-recovery)；[P3-03 Shadow 已验收](architecture/RECOVERY.md#p303-recovery) |
| [SECURITY r02](architecture/SECURITY.md#secrets) | r02 | 本地凭据、自动解锁及安全合同；保留已确认的 AES-256-GCM／同机主密钥、96 位随机 nonce、无永久台账方案 |
| [OPERATIONS r01](architecture/OPERATIONS.md#overview) | r01 | P4 阶段文档设计已获 [Human 验收](history/STATE.md#当前-v2-p4-human-文档验收记录)；本地启动、配置与秘密、健康诊断、一致备份／恢复、资源预算及临时日志；[未来运维验收](architecture/OPERATIONS.md#acceptance) 全部 NOT_EXECUTED |

### quality/：综合质量设计

| 规格 | 有效修订 | 查找内容 |
| --- | --- | --- |
| [INTEGRATION-ACCEPTANCE r01](quality/INTEGRATION-ACCEPTANCE.md#overview) | r01 | P4 阶段文档设计已获 [Human 验收](history/STATE.md#当前-v2-p4-human-文档验收记录)；统一承接测试分层、故障覆盖及整链验收；七模块交接、RD／IRR／PLAN 与全部原固定测试的责任及证据，全部 NOT_EXECUTED |

P4 已按 [GOV-009](history/DECISIONS.md#gov-009) 和 Human 正式授权，将原 TEST-STRATEGY、FAILURE-CASES、INTEGRATION-ACCEPTANCE 三类职责集中到这一份质量规格；不创建另两份文件。SYSTEM／HBP 等旧阶段目录及“未启动”措辞按其编制时点读取，现行授权和停点见 STATE；原工程责任完整保留。历史目录与平台／数据库／凭据文件／备份／资源尚未实测的两项非阻断 NOTE 已被 Human 接受，详见 [P4 验收记录](history/STATE.md#当前-v2-p4-human-文档验收记录)。

两份 P4 r01 技术文件中的 `DRAFT / READY_FOR_INDEPENDENT_REVIEW` 保留为原编制提交时的历史状态，全部正文及 Blob 不变；当前 `P4_EXIT_HUMAN_PASS` 由 STATE 与本页接续记录，不表示工程 VERIFIED。

### contracts/：共同合同

| 规格 | 有效修订 | 查找内容 |
| --- | --- | --- |
| [MARKET-DECISION](contracts/MARKET-DECISION.md#overview) | r02 | 行情时间、固定输入、质量、正式轮及候选可靠交接 |
| [ORDER-ECONOMICS](contracts/ORDER-ECONOMICS.md#overview) | r01 | 稳定身份、预占与发送边界、成交费用及一次经济效果 |
| [ACCOUNT-RECONCILIATION](contracts/ACCOUNT-RECONCILIATION.md#overview) | r01 | 唯一有界核对、可靠读存与业务核清、覆盖差异及灾后边界 |
| [SIMULATION r01](contracts/SIMULATION.md#overview) | r01 | P3-01 共同模拟合同已获 Human 文档 PASS；[时间与输入](contracts/SIMULATION.md#input)、[订单／费用](contracts/SIMULATION.md#orders)、[顺序／控制](contracts/SIMULATION.md#sequence)、[保存／恢复](contracts/SIMULATION.md#persistence)、[固定验收设计](contracts/SIMULATION.md#acceptance) |

### modules/：已编制模块

| 规格 | 有效修订 | 查找内容 |
| --- | --- | --- |
| [Market](modules/MARKET.md#overview) | r02 | 行情适配、获取、重试／重连、缓存及查看／另存 |
| [Strategy](modules/STRATEGY.md#overview) | r02 | 版本、算法、买入组合、机会、止盈及正式判断／状态恢复 |
| [Portfolio r01](modules/PORTFOLIO.md#overview) | r01 | 资金、组与预占、份额成本、精确分配及差额更正 |
| [Trading r01](modules/TRADING.md#overview) | r01 | 原意图／请求、唯一发送交接、委托、成交费用及持久交付 |
| [Account r01／credential-r02](modules/ACCOUNT.md#overview) | r01＋credential-r02 | 身份、外部观察、覆盖、核清、恢复及凭据引用／故障 |
| [Backtest r02 已验收](modules/BACKTEST.md#overview) | r02 | BKT-01～07：[数据集](modules/BACKTEST.md#datasets)、[单次执行](modules/BACKTEST.md#execution)、[结果](modules/BACKTEST.md#results)、[参数](modules/BACKTEST.md#parameters)、[滚动／公平](modules/BACKTEST.md#rolling)、[任务恢复](modules/BACKTEST.md#tasks)、[未来验收](modules/BACKTEST.md#acceptance) |
| [Shadow r01 已验收](modules/SHADOW.md#overview) | r01 | SHD-01～06：[启动与唯一资格](modules/SHADOW.md#start)、[实时判断／观察](modules/SHADOW.md#observe)、[模拟经济](modules/SHADOW.md#execution)、[四类控制](modules/SHADOW.md#controls)、[恢复／固定版本](modules/SHADOW.md#recovery)、[异常终止](modules/SHADOW.md#abnormal-termination)、[结果历史](modules/SHADOW.md#results)、[未来验收](modules/SHADOW.md#acceptance) |

P3-01 [SIMULATION](contracts/SIMULATION.md) r01 为 `CONFIRMED / P3_01_HUMAN_PASS`：Human 已接受准确提交 `d9a7810a20ecd841017526d1ce3d74a6fe4faf0f` 上的独立审核 `PASS_WITH_NOTES`，仅批准文档设计；30 项未来测试设计未执行，尚未工程 VERIFIED。P3-02 首轮独立审核为 REWORK_REQUIRED；[BACKTEST r02](modules/BACKTEST.md) 及四份跨层 p302-r02 已针对 R1 执行领域／意图来源、R2 受损异常终止作定向修订；Human 已接受准确提交 `906049703669cd6a5a242eb10dfd697c27da2867` 上的独立审核 `PASS_WITH_NOTES`，正式批准 `P3_02_HUMAN_PASS`，状态为 `CONFIRMED`，仅限文档技术设计；原 16 组及 R1/R2 补充的 12 个子场景均未执行。Human 已接受准确提交 `cf11e7d9f980bcba1c9c33c2103d6c1c309f197e` 上的 P3-03 独立审核 `PASS_WITH_NOTES`，正式批准 [Shadow r01](modules/SHADOW.md) 与四份跨层 p303-r01 的 `P3_03_HUMAN_PASS`，状态为 `CONFIRMED`，仅限文档技术设计；SHD-T01～20 全部 NOT_EXECUTED，不表示工程 VERIFIED。P3-EXIT 整体设计已获 Human 文档验收，准确依据及范围见 [STATE](history/STATE.md#当前-v2-p3-exit-human-文档验收记录)；P4 已获 Human 文档阶段验收，准确依据见 [STATE](history/STATE.md#当前-v2-p4-human-文档验收记录)；P5 已获 Human 整体设计基线正式验收，准确依据见 [STATE](history/STATE.md#p5-human-acceptance)；V3、代码开发及工程测试仍未启动。

## 编制计划与后续阶段

[HANDBOOK-PLAN r11](HANDBOOK-PLAN.md)接续已批准的逐版本路线，保留七模块70项能力、全部RD／IRR及PLAN补充测试责任；原P0入库记录和停点按历史读取，当前授权与状态见STATE。

| 需要了解 | 计划入口 |
| --- | --- |
| 阶段依赖与目标文档职责 | [阶段路线](HANDBOOK-PLAN.md#phase) · [目标文件责任](HANDBOOK-PLAN.md#directory) |
| 编制质量与自检要求 | [质量要求](HANDBOOK-PLAN.md#quality) · [自检与执行](HANDBOOK-PLAN.md#gate) |
| 能力覆盖及未来验收依据 | [覆盖附录](HANDBOOK-PLAN.md#coverage) · [RD／IRR 与补充验收](HANDBOOK-PLAN.md#testing) |
| 技术来源与防返工经验 | [V1 技术继承](HANDBOOK-PLAN.md#inheritance) · [开发经验](HANDBOOK-PLAN.md#lessons) |
| 最终版本的独立交付与未来开发组织 | [main 正式交付](HANDBOOK-PLAN.md#main) · [未来有限并行](HANDBOOK-PLAN.md#parallel) |

P3 完整模拟与两模块文档设计收口已获 Human 验收；其后 **P4精简设计整合 → P5整体设计基线收口** 均已完成文档验收，P4 已获 `P4_EXIT_HUMAN_PASS`，P5 已获 `V2_DESIGN_BASELINE_CONFIRMED`。P3的API／前端／持久化／恢复和RD-13～15、IRR-006～007不减；P4保留七模块一致性、资金与交易安全、恢复及全部未来验收责任，质量文档可按需合并，不要求运行工程测试；P5固定准确设计基线与有效清单，不提前编写详细编码批次。该基线确认仅为Human文档验收，不表示工程VERIFIED或未来阶段获准启动。

**V3起另行授权开展完整详细开发设计**，覆盖实际功能交付、组件／接口／数据、前端、流程／异常／并发／恢复、测试与开发安排；可有据优化前版，实质变化先交Human。最终验收版本须自足、可移动、可独立开发，不能靠引用V2或planning补齐规则；草稿可分批完成。V3尚未启动，V4+仅为按实际需要继续完善的可能性，不机械重复P0～P5。

最终获Human认可的完整版本，经独立复制／集成授权和安全核验后整体接入main同名版本目录，例如`docs/V3.0/`→`main:docs/V3.0/`，保持内部结构、内容和引用；不拆分V2到main根目录，不合并整个docs/replan。正式开发仅采用这一获认可版本，其他版本保留历史效力；版本通过、复制、main集成及代码开发分别授权，根入口适配不改写版本正文。

各阶段编制仍需明确启动，规格落盘不自动成为CONFIRMED；P1起按需使用Work，其结果先经普通ChatGPT会话独立审核。[IMPLEMENTATION-READINESS](history/workspace/planning/IMPLEMENTATION-READINESS.md)中的RD／IRR仍是未来验收依据，V1仅按具体问题溯源，不恢复排除功能。

## 已确认范围与历史审核

下表仅作验收导航，详细历史、准确提交、工程待验和当前授权统一见 [STATE](history/STATE.md)，不在本页重复维护状态账本。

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
| P3-EXIT | Human 已接受准确提交 `d16fc5065557791f5f33445f60480698133bf403` 的整体设计独立审核 PASS_WITH_NOTES，正式批准 `P3_EXIT_HUMAN_PASS`；范围与非阻断导航 NOTE 见 [STATE](history/STATE.md#当前-v2-p3-exit-human-文档验收记录)，工程待验保持 |
| P4-EXIT | Human 已接受准确提交 `27dfd964de023fbedd0f595500406636d40c79c9` 的 P4 精简设计整合独立审核 PASS_WITH_NOTES，正式批准 `P4_EXIT_HUMAN_PASS`；两项已接受非阻断 NOTE 见 [STATE](history/STATE.md#当前-v2-p4-human-文档验收记录)，工程待验保持 |
| P5 整体设计基线 | Human 已接受准确提交 `98980979e81d667fc30734854b68bc05225aff53` 上的 ChatGPT 独立审核 PASS，正式批准 `V2_DESIGN_BASELINE_CONFIRMED`；范围与授权边界见 [STATE](history/STATE.md#p5-human-acceptance)，全部工程待验及既有 NOTE 保持 |

本批仅执行已正式授权的 DOCS_ONLY / P5-HUMAN-ACCEPTANCE：只在 STATE 顶部新增 Human 正式验收记录，并将本页 r30 接续为 r31；19份技术规格及全部白名单外文件的正文、原修订、状态与 Blob 保持，STATE 旧历史逐字保留。P0～P4全部 Human 验收保持，本次不重做 P5 技术审核，没有技术修订或新增质量文件。完成必要静态自检、一次正常提交、安全正常推送及准确远端 SHA 两文全文回读后，停于 `V2_DESIGN_BASELINE_CONFIRMED_RECORDED_READY_FOR_STATE_VERIFICATION`，等待 ChatGPT 独立核验新 GitHub 状态，无需再次请求 P5 Human PASS；实际同步结果见 Git 与完成回执。所有工程待验及已接受 NOTE 保留，不启动或准备 V3 任务方案，不启动工程测试、代码开发、真实账户／交易、版本复制或 main 集成。

[文档总入口](../../README.md) · [当前产品规划](history/workspace/planning/README.md) · [工作状态](history/STATE.md) · [执行规则](history/WORKFLOW.md) · [重要决定](history/DECISIONS.md) · [历史讨论与来源](history/workspace/README.md)
