# V2 开发手册编制入口

导航修订：r08。P0、P1-01、P1-02及P1-03均已获Human文档验收，准确事实见[STATE](../STATE.md)。Human已接受P1-03准确提交`890a46f1864ede66ac8af64c0566e0740c16c039`的独立复审PASS_WITH_NOTES；API r02、FRONTEND r02、PERSISTENCE r01、RECOVERY r02接续为CONFIRMED，仅确认各文已编制的P1范围。当前进行P1-EXIT轻量阶段核查，阶段独立审核与最终Human EXIT PASS仍须区分，不因单批验收宣布整个P1通过。

本目录是`docs/replan`上的V2手册编制区。[HANDBOOK-PLAN r10](HANDBOOK-PLAN.md)保留七模块70项计划级能力、四类手册目录、七份初始模块主规格、四份核心合同及P0～P5依赖路线。其页首及P0停点保留原入库记录，本批不改计划正文；新的验收与授权以STATE为准。P0通过不等于整本手册完成，SYSTEM落盘也不构成业务开发授权。

| 阅读入口 | 用途 |
| --- | --- |
| [SYSTEM一页概览](architecture/SYSTEM.md#overview) · [依赖与权威](architecture/SYSTEM.md#modules) | 已验收的P1-01架构规格；七模块、单体运行、通信与故障边界 |
| [MARKET-DECISION](contracts/MARKET-DECISION.md#overview) | P1-02共同合同：时间、固定输入、质量、正式轮及候选可靠交接，P1-02已验收 |
| [MARKET](modules/MARKET.md#overview) | P1-02行情规格：适配、获取、重试／重连、缓存、API及查看／另存边界，P1-02已验收 |
| [STRATEGY](modules/STRATEGY.md#overview) | P1-02策略规格：版本、算法／组合／机会／止盈、正式保存与恢复、API及页面，P1-02已验收 |
| [API](architecture/API.md#overview) | P1公共REST／SSE、身份／表示、原操作只读查询与分页；P1-03已验收 |
| [FRONTEND](architecture/FRONTEND.md#overview) | P1页面／表单／状态、默认5秒展示、有界自动恢复及即时重要反馈；P1-03已验收 |
| [PERSISTENCE](architecture/PERSISTENCE.md#overview) | P1数据模型、唯一约束、事务锁序及真实PostgreSQL验收设计；P1-03已验收 |
| [RECOVERY](architecture/RECOVERY.md#overview) | P1来源恢复、原操作／原轮排他核查及故障矩阵；P1-03已验收 |
| [SYSTEM后续交接](architecture/SYSTEM.md#handoff) · [架构验收](architecture/SYSTEM.md#acceptance) | 未完成合同的责任与阶段；未来结构、真实数据库及整链检查要求，尚未运行 |
| [P0一页概览](HANDBOOK-PLAN.md#quick) | 原P0交付与计划范围；当前验收、授权与停点见STATE |
| [阶段与目录](HANDBOOK-PLAN.md#phase) · [目标文件责任](HANDBOOK-PLAN.md#directory) | P1～P5按依赖编制；未开始文件和空目录不预建 |
| [质量要求](HANDBOOK-PLAN.md#quality) · [自检与执行](HANDBOOK-PLAN.md#gate) | 完整性、可实施性、可验证性、可读性、可维护性及风险分级 |
| [覆盖附录](HANDBOOK-PLAN.md#coverage) · [RD/IRR与补充验收](HANDBOOK-PLAN.md#testing) | 七模块来源、唯一主定义与未来测试去向 |
| [技术继承](HANDBOOK-PLAN.md#inheritance) · [开发经验](HANDBOOK-PLAN.md#lessons) | V1定向证据、V2 `com.qsp.infra`及E01～E10防返工要求 |
| [main正式交付](HANDBOOK-PLAN.md#main) · [未来有限并行](HANDBOOK-PLAN.md#parallel) | P5后另行授权的自足手册接入与开发组织原则 |

现行产品输入以[planning入口](../workspace/planning/README.md#v2编制的有效输入边界)确定的层级、七模块最新主定义及[PLAN-014～016](../DECISIONS.md#plan-014)准确替代范围为准；[IMPLEMENTATION-READINESS](../workspace/planning/IMPLEMENTATION-READINESS.md)提供15个RD与8组IRR工程待验，不能当作已通过测试。V1仅按具体技术和经验问题定向溯源，不恢复排除功能，不复制旧业务体系。

后续正式规格在相应批次获准后逐步编制，标明文档ID、修订、范围、来源、状态和验收引用；落盘不自动变为CONFIRMED。P1起按需使用Work，其结果先经普通ChatGPT会话独立审核。P5后，审核通过的自足正式手册经独立授权才接入`main:docs/`；不直接合并整个`docs/replan`，不把本计划或planning当作main开发必读依赖。

当前授权、未决与最终停点只由[STATE](../STATE.md)维护。八份P1核心规格为SYSTEM、三份P1-02规格及四份P1-03跨层规格。本批仅DOCS_ONLY阶段核查、必要审核状态／导航接续、自检、本地提交、安全正常推送及固定SHA逐文件回读，技术正文保持。未实施的P1工程验证、P2订单／资金／账户及SECURITY、P3模拟／数据集等合同分别沿[阶段责任](HANDBOOK-PLAN.md#phase)和各文交接，不能将未设计／未测试部分随文档验收标为完成。核查完成后等待独立P1-EXIT审核，不自动启动P2／P3、main接入、业务开发或真实账户操作。

[文档入口](../README.md) · [工作状态](../STATE.md) · [讨论区](../workspace/README.md) · [重要决定](../DECISIONS.md)
