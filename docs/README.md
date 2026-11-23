# QSP 文档入口

QSP 面向个人本地实际使用，当前文档工作位于 `ddqqbb/qsp` 的 `docs/replan` 分支。

## 当前进度

**V3 全部14份产品与系统技术设计已获最终 Human 验收，正式状态为 `V3_DESIGN_BASELINE_HUMAN_PASS`。** 固定批准基线为 `d6932fe28e0678db858b5ad14aea20b545ca5d7e`，准确依据见 [V3 Human 验收记录](STATE.md#v3-design-baseline-human-pass)，当前设计入口见 [V3 README](V3.0/README.md)。V2 P0～P5 的既有 Human 验收保持，作为历史设计与来源参考。全部工程待验继续开放，未执行项目仍为 `NOT_EXECUTED / IMPLEMENTATION_UNVERIFIED`；V4 规划尚未启动。当前准确状态、授权与停点以 [STATE](STATE.md) 为准。

## 当前有效资料

| 要查什么 | 入口与职责 |
| --- | --- |
| 当前已批准的产品与系统技术设计 | [V3 设计基线](V3.0/README.md)：七模块、系统关系、四共同合同及验收要求的当前主定义 |
| 已验收的历史整体技术设计 | [V2 技术设计基线](V2.0/README.md)：保留历史设计、证据及来源价值，不覆盖 V3 已确认的替代规则 |
| 项目进度、授权与停点 | [STATE](STATE.md#v3-design-baseline-human-pass)：当前状态及正式 Human 验收依据 |
| 如何执行与同步 | [WORKFLOW](WORKFLOW.md)：文档工作、检查、提交与同步规则 |
| 重要选择及替代关系 | [DECISIONS](DECISIONS.md)：Human 决定及其准确生效范围 |
| V4 与 REAL 启用前待验责任 | [V3 VERIFICATION](V3.0/VERIFICATION.md#v4-gates)：开放合同、未执行工程测试及真实账户门槛 |
| 开发前证据与待验风险 | [IMPLEMENTATION-READINESS](workspace/planning/IMPLEMENTATION-READINESS.md)：工程依据及未来验收案例，不是新功能来源或已通过测试 |

## 历史与来源参考

| 入口 | 使用边界 |
| --- | --- |
| [历史产品规划](workspace/planning/README.md) | 总览、共性规则及七模块的历史讨论与来源；已被 V3 替代的规则按 V3 读取 |
| [workspace 历史讨论与来源地图](workspace/README.md) | 旧模块讨论、共性能力及功能树；按准确时点与替代关系溯源 |
| [INVENTORY](workspace/INVENTORY.md) | V1 迁移映射、原哈希及历史读取／核验记录 |
| [V1 历史开发文档](V1.0/README.md) | 整个目录只读；按具体问题定向溯源，旧实施命令不构成授权 |

## 文档职责与执行边界

按 [GOV-010](DECISIONS.md#gov-010)，V2 保留历史设计与来源，V3 为当前已批准的完整产品与系统技术设计，V4 承担面向实际 Java 开发的自足工程手册。该分工仅替代 [GOV-009](DECISIONS.md#gov-009)的原 V3/V4 内容职责；独立交付、可追溯、已确认业务不静默更改及分别授权原则保留。V3 不是已具备完整 API/SQL 的最终编码手册，设计通过不表示 V4 已完成或获准启动；历史讨论及 V1/V2 按准确时点、效力与替代关系参考，不覆盖 V3 已确认规则。WORKFLOW 管流程，STATE 管当前状态、授权、验收与历史，DECISIONS 管重要决定，本页只作导航。

开始或恢复工作时，先核验实际仓库、分支、提交和本地成果，再读[执行入口](../AGENTS.md)、STATE、WORKFLOW 及议题所需原文。Human 明确决定是正式授权依据，Codex 是获授权的仓库文档执行端；GitHub 实际 SHA 与现行 STATE 是当前状态核验依据。D00 验收与 DIR-001 继续有效。V3 设计验收不等于工程 VERIFIED 或开发授权；V4 规划与编制、历史整理、版本复制、main 集成、代码开发及真实账户／交易分别授权，提交与同步按 WORKFLOW 和当批授权执行。发现分支或记录矛盾先检查现场，不重置或覆盖既有成果。
