# V2 开发手册编制入口

导航修订：r18。本目录是 `docs/replan` 上的现行 V2 技术规格编制区；产品规则来源见 [planning](../workspace/planning/README.md#v2编制的有效输入边界)，准确验收证据与当前授权见 [STATE](../STATE.md)。

## 当前阶段总览

| 阶段 | 范围 | 当前状态 |
| --- | --- | --- |
| P0 | 目录、覆盖、技术继承与防返工计划 | 已获 Human 文档验收 |
| P1 | 通用架构、行情与正式判断合同 | 文档设计已验收，`P1_EXIT_HUMAN_PASS` |
| P2 | 交易、经济、账户、安全及可靠保存／恢复 | 文档设计已验收，`P2_EXIT_HUMAN_PASS` |
| P3 | 共同模拟、Backtest、Shadow | 尚未启动 |
| P4 | 前后端全链、运行维护、安全及验收总装 | 尚未启动 |
| P5 | 开发实施计划与完整手册验收 | 尚未启动 |

**文档验收不等于工程 VERIFIED；工程验证尚未完成，V2 整本开发手册尚未完成。** P1 工程待验及 N1-V／N2-V／N2-C／N3-V／SEC-V／N4 仍开放，具体责任与非阻断意见见 [STATE](../STATE.md#当前v2-p2-exit-human文档验收记录)。

## 按用途查找规格

### architecture/：系统与跨层设计

| 规格 | 查找内容 |
| --- | --- |
| [SYSTEM](architecture/SYSTEM.md#overview) | 七模块、单体运行、通信及故障边界；[依赖与权威](architecture/SYSTEM.md#modules)、[后续交接](architecture/SYSTEM.md#handoff)、[架构验收设计](architecture/SYSTEM.md#acceptance) |
| [API](architecture/API.md#overview) | REST／SSE、查询与分页；[P2-02 增补](architecture/API.md#p202-api)、[P2-03／凭据增补](architecture/API.md#p203-api) |
| [FRONTEND](architecture/FRONTEND.md#overview) | 页面、表单、状态与反馈；[P2-02 增补](architecture/FRONTEND.md#p202-frontend)、[P2-03／凭据增补](architecture/FRONTEND.md#p203-frontend) |
| [PERSISTENCE](architecture/PERSISTENCE.md#overview) | 数据模型、唯一约束、事务及锁序；[P2-02 增补](architecture/PERSISTENCE.md#p202-model)、[P2-03／凭据增补](architecture/PERSISTENCE.md#p203-model) |
| [RECOVERY](architecture/RECOVERY.md#overview) | 来源恢复、原操作核查与故障矩阵；[P2-02 增补](architecture/RECOVERY.md#p202-recovery)、[P2-03／凭据增补](architecture/RECOVERY.md#p203-recovery) |
| [SECURITY r02](architecture/SECURITY.md#secrets) | 本地凭据、自动解锁及安全合同；保留已确认的 AES-256-GCM／同机主密钥、96 位随机 nonce、无永久台账方案 |

### contracts/：共同合同

| 规格 | 查找内容 |
| --- | --- |
| [MARKET-DECISION](contracts/MARKET-DECISION.md#overview) | 行情时间、固定输入、质量、正式轮及候选可靠交接 |
| [ORDER-ECONOMICS](contracts/ORDER-ECONOMICS.md#overview) | 稳定身份、预占与发送边界、成交费用及一次经济效果 |
| [ACCOUNT-RECONCILIATION](contracts/ACCOUNT-RECONCILIATION.md#overview) | 唯一有界核对、可靠读存与业务核清、覆盖差异及灾后边界 |

### modules/：已编制模块

| 规格 | 查找内容 |
| --- | --- |
| [Market](modules/MARKET.md#overview) | 行情适配、获取、重试／重连、缓存及查看／另存 |
| [Strategy](modules/STRATEGY.md#overview) | 版本、算法、买入组合、机会、止盈及正式判断／状态恢复 |
| [Portfolio r01](modules/PORTFOLIO.md#overview) | 资金、组与预占、份额成本、精确分配及差额更正 |
| [Trading r01](modules/TRADING.md#overview) | 原意图／请求、唯一发送交接、委托、成交费用及持久交付 |
| [Account r01／credential-r02](modules/ACCOUNT.md#overview) | 身份、外部观察、覆盖、核清、恢复及凭据引用／故障 |

P3 的 SIMULATION 共同合同、Backtest 与 Shadow 正式规格尚未生成；其产品规则仍在 planning，待相应批次获准后编制。

## 编制计划与后续阶段

[HANDBOOK-PLAN r10](HANDBOOK-PLAN.md)保留七模块 70 项计划级能力、目标目录与 P0～P5 依赖路线。页首及 P0 停点是原入库历史，当前状态按 STATE 读取。

| 需要了解 | 计划入口 |
| --- | --- |
| 阶段依赖与目标文档职责 | [阶段路线](HANDBOOK-PLAN.md#phase) · [目标文件责任](HANDBOOK-PLAN.md#directory) |
| 编制质量与自检要求 | [质量要求](HANDBOOK-PLAN.md#quality) · [自检与执行](HANDBOOK-PLAN.md#gate) |
| 能力覆盖及未来验收依据 | [覆盖附录](HANDBOOK-PLAN.md#coverage) · [RD／IRR 与补充验收](HANDBOOK-PLAN.md#testing) |
| 技术来源与防返工经验 | [V1 技术继承](HANDBOOK-PLAN.md#inheritance) · [开发经验](HANDBOOK-PLAN.md#lessons) |
| P5 后的独立交付与开发组织 | [main 正式交付](HANDBOOK-PLAN.md#main) · [未来有限并行](HANDBOOK-PLAN.md#parallel) |

后续按 P3 共同模拟与两模块 → P4 全链收口与运维／验收总装 → P5 实施计划与整本手册验收推进，**各阶段编制及工程开发均需要新的明确授权**。规格落盘不自动成为 CONFIRMED；P1 起按需使用 Work，其结果先经普通 ChatGPT 会话独立审核。

P5 后通过审核的自足正式手册，须另行授权才接入 `main:docs/`；不直接合并整个 `docs/replan`，不把本计划或 planning 设为 main 开发必读依赖。[IMPLEMENTATION-READINESS](../workspace/planning/IMPLEMENTATION-READINESS.md)中的 RD／IRR 是未来验收依据；V1 仅按具体问题定向溯源，不恢复已排除功能或旧业务体系。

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

本页整理不改变技术正文、产品决定或批准范围，也不构成 P3、工程测试、代码开发、真实账户／交易或 main 操作授权。后续授权、未决与停点按 STATE 和 Human 明确指令执行。

[文档总入口](../README.md) · [当前产品规划](../workspace/planning/README.md) · [工作状态](../STATE.md) · [执行规则](../WORKFLOW.md) · [重要决定](../DECISIONS.md) · [历史讨论与来源](../workspace/README.md)
