# QSP

QSP 是个人本地使用的 Binance 多交易对 USDT 计价现货自动交易系统，以实际使用方便、功能完整和交易正确性为目标。不引入不必要的企业级架构，也不以功能不完整的最小版本替代正式产品规划。

## 当前工作

当前在 `docs/replan` 分支编制 V4 开发设计手册。具体工作阶段、协作规范、授权及待办统一见 [V4 README](docs/V4.0/00-README.md#current-work)。

V3 的 14 份产品与系统技术设计已获 Human 整体验收：`V3_DESIGN_BASELINE_HUMAN_PASS`。固定批准 SHA 为 `d6932fe28e0678db858b5ad14aea20b545ca5d7e`；[正式验收记录](docs/V2.0/history/STATE.md#v3-design-baseline-human-pass)及 [V3→V4 交付边界 R01](docs/V3.0/VERIFICATION.md#v4-gates)保留批准依据。V4 尚未完成整体验收，设计通过不代表工程或真实账户验证通过。

## 文档导航

| 版本 | 简介 |
| --- | --- |
| [V4.0｜开发设计手册](docs/V4.0/01-INDEX.md) | 面向 Java 实际开发的手册，当前编制入口。 |
| [V3.0｜产品与系统设计](docs/V3.0/README.md) | 固定已批准的产品及系统技术设计基线；[工程待验与开放责任](docs/V3.0/VERIFICATION.md)。 |
| [V2.0｜历史技术设计](docs/V2.0/README.md) | 已验收的历史技术设计及资料来源，不覆盖 V3 已确认的替代规则。 |
| [V1.0｜原始历史文档](docs/V1.0/README.md) | 原始开发文档，只读溯源。 |

## 协作与执行

- [V4 工作指南与协作章程](docs/V4.0/00-README.md)：Human、ChatGPT、Codex 的分工、文档维护及会话衔接。
- [Codex 执行规则](AGENTS.md)：仓库操作及授权边界。
- [V4 开发指南与验收](docs/V4.0/04-DEVELOPMENT.md)：编制路线、实施方案、测试及 REAL 启用条件。

按照已确认的 [版本分工 GOV-010](docs/V2.0/history/DECISIONS.md#gov-010)，V4 最终形成自足的开发设计手册。当前未编制或未批准的范围仍受 V3 已批准合同约束，但 [V4 PENDING](docs/V4.0/05-PENDING.md)（存在时）中 Human 已明确确认的待落实决议，仅在准确变更范围内替代相冲突的旧规则；DISCUSSING/CANDIDATE 不覆盖已批准内容，部分落实按 PENDING 标明的正式位置和剩余范围读取。具体生效及维护规则以 V4 工作指南与 PENDING 为准，不改变 V3 固定批准基线。后续文档编制、代码开发、版本迁移、真实账户验证、真实交易及 main 集成分别授权，以用户最新明确指令为准。

## 历史资料

跨版本历史统一保存在 `docs/V2.0/history/`：[验收与状态](docs/V2.0/history/STATE.md)、[重要决定](docs/V2.0/history/DECISIONS.md)、[历史工作流程](docs/V2.0/history/WORKFLOW.md)、[讨论与来源资料](docs/V2.0/history/workspace/README.md)。

历史归档不撤销已有 Human 确认，也不自动授权后续工作。旧停点及旧开发路线仅按其历史适用范围读取。
