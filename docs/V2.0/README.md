# V2 开发手册编制入口

导航修订：r03。P0目录与覆盖计划的Human验收事实见[STATE](../STATE.md)；本目录已新增首份架构规格[SYSTEM r01](architecture/SYSTEM.md)，正文状态为DRAFT／待独立审核。

本目录是`docs/replan`上的V2手册编制区。[HANDBOOK-PLAN r10](HANDBOOK-PLAN.md)保留七模块70项计划级能力、四类手册目录、七份初始模块主规格、四份核心合同及P0～P5依赖路线。其页首及P0停点保留原入库记录，本批不改计划正文；新的验收与授权以STATE为准。P0通过不等于整本手册完成，SYSTEM落盘也不构成业务开发授权。

| 阅读入口 | 用途 |
| --- | --- |
| [SYSTEM一页概览](architecture/SYSTEM.md#overview) · [依赖与权威](architecture/SYSTEM.md#modules) | 已落盘的P1-01架构规格；七模块、单体运行、通信与故障边界，DRAFT／待独立审核 |
| [SYSTEM后续交接](architecture/SYSTEM.md#handoff) · [架构验收](architecture/SYSTEM.md#acceptance) | 未完成合同的责任与阶段；未来结构、真实数据库及整链检查要求，尚未运行 |
| [P0一页概览](HANDBOOK-PLAN.md#quick) | 原P0交付与计划范围；当前验收、授权与停点见STATE |
| [阶段与目录](HANDBOOK-PLAN.md#phase) · [目标文件责任](HANDBOOK-PLAN.md#directory) | P1～P5按依赖编制；未开始文件和空目录不预建 |
| [质量要求](HANDBOOK-PLAN.md#quality) · [自检与执行](HANDBOOK-PLAN.md#gate) | 完整性、可实施性、可验证性、可读性、可维护性及风险分级 |
| [覆盖附录](HANDBOOK-PLAN.md#coverage) · [RD/IRR与补充验收](HANDBOOK-PLAN.md#testing) | 七模块来源、唯一主定义与未来测试去向 |
| [技术继承](HANDBOOK-PLAN.md#inheritance) · [开发经验](HANDBOOK-PLAN.md#lessons) | V1定向证据、V2 `com.qsp.infra`及E01～E10防返工要求 |
| [main正式交付](HANDBOOK-PLAN.md#main) · [未来有限并行](HANDBOOK-PLAN.md#parallel) | P5后另行授权的自足手册接入与开发组织原则 |

现行产品输入以[planning入口](../workspace/planning/README.md#v2编制的有效输入边界)确定的层级、七模块最新主定义及[PLAN-014～016](../DECISIONS.md#plan-014)准确替代范围为准；[IMPLEMENTATION-READINESS](../workspace/planning/IMPLEMENTATION-READINESS.md)提供15个RD与8组IRR工程待验，不能当作已通过测试。V1仅按具体技术和经验问题定向溯源，不恢复排除功能，不复制旧业务体系。

后续正式规格在相应批次获准后逐步编制，标明文档ID、修订、范围、来源、状态和验收引用；落盘不自动变为CONFIRMED。P1起按需使用Work，其结果先经普通ChatGPT会话独立审核。P5后，审核通过的自足正式手册经独立授权才接入`main:docs/`；不直接合并整个`docs/replan`，不把本计划或planning当作main开发必读依赖。

当前授权、未决与最终停点只由[STATE](../STATE.md)维护。现有正式规格仅SYSTEM；其余目标文件按相应批次授权编制，不预建空规格。本批仅P1-01文档、自检和本地提交，未授权推送，不自动进入P1下一批、main接入、业务开发或真实账户操作。

[文档入口](../README.md) · [工作状态](../STATE.md) · [讨论区](../workspace/README.md) · [重要决定](../DECISIONS.md)
