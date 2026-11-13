# QSP 文档入口

QSP 面向个人本地实际使用，当前文档工作位于 `ddqqbb/qsp` 的 `docs/replan` 分支。

## 当前进度

**V2 P0～P5 已全部完成 Human 文档验收；P5 独立审核结论为 PASS，Human 已正式批准 `V2_DESIGN_BASELINE_CONFIRMED`。** V2 整体技术设计基线已正式确认，准确依据见 [P5 Human 验收记录](STATE.md#p5-human-acceptance)，技术导航见 [V2 README r31](V2.0/README.md)。全部工程待验继续开放，未执行项目仍为 `NOT_EXECUTED / IMPLEMENTATION_UNVERIFIED`；V3 尚未启动。当前准确状态、授权与停点以 [STATE](STATE.md) 为准。

## 当前有效资料

| 要查什么 | 入口与职责 |
| --- | --- |
| 产品功能与使用方案 | [当前产品规划](workspace/planning/README.md)：总览、共性规则及七模块主定义 |
| 已验收的整体技术设计 | [V2 技术设计基线](V2.0/README.md)：架构、共同合同、七模块及质量规格；保留阶段路线与工程待验 |
| 项目进度、授权与停点 | [STATE](STATE.md)：当前状态及准确验收记录 |
| 如何执行与同步 | [WORKFLOW](WORKFLOW.md)：文档工作、检查、提交与同步规则 |
| 重要选择及替代关系 | [DECISIONS](DECISIONS.md)：Human 决定及其准确生效范围 |
| 开发前证据与待验风险 | [IMPLEMENTATION-READINESS](workspace/planning/IMPLEMENTATION-READINESS.md)：工程依据及未来验收案例，不是新功能来源或已通过测试 |

## 历史与来源参考

| 入口 | 使用边界 |
| --- | --- |
| [workspace 历史讨论与来源地图](workspace/README.md) | 旧模块讨论、共性能力及功能树；现行产品规划使用上方 planning 入口 |
| [INVENTORY](workspace/INVENTORY.md) | V1 迁移映射、原哈希及历史读取／核验记录 |
| [V1 历史开发文档](V1.0/README.md) | 整个目录只读；按具体问题定向溯源，旧实施命令不构成授权 |

## 文档职责与执行边界

按 [GOV-009](DECISIONS.md#gov-009)，V2 为现行已验收的整体技术设计基线，不等同于 V3 级自足开发手册；V3 起可按需另行授权形成独立、自足、可移动的详细开发手册，未来版本目录不预创建。现行产品规则按 [planning 的有效输入层级](workspace/planning/README.md#v2编制的有效输入边界)读取，V2 将已确认规则编制为技术规格；历史讨论及 V1 按准确时点、效力与替代关系参考，不自动成为现行 V2 要求。WORKFLOW 管流程，STATE 管当前状态、授权、验收与历史，DECISIONS 管重要决定，本页只作导航。

开始或恢复工作时，先核验实际仓库、分支、提交和本地成果，再读[执行入口](../AGENTS.md)、STATE、WORKFLOW 及议题所需原文。Human 明确决定是正式授权依据，Codex 是获授权的仓库文档执行端；GitHub 实际 SHA 与现行 STATE 是当前状态核验依据。D00 验收与 DIR-001 继续有效。V2 文档验收不等于工程 VERIFIED 或开发授权；V3、版本复制、main 集成、代码开发及真实账户／交易分别授权，提交与同步按 WORKFLOW 和当批授权执行。发现分支或记录矛盾先检查现场，不重置或覆盖既有成果。
