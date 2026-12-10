# QSP

QSP 是个人本地使用的 Binance 多交易对 USDT 计价现货自动交易系统，以实际使用方便、功能完整和交易正确性为目标。不引入不必要的企业级架构，也不以功能不完整的最小版本替代正式产品规划。

## 当前工作

当前在 `docs/replan` 分支编制 V4 开发设计手册。具体工作阶段、协作规范、授权及待办统一见 [V4 README](docs/V4.0/00-README.md#current-work)。

V3 的 14 份产品与系统技术设计已获 Human 整体验收：`V3_DESIGN_BASELINE_HUMAN_PASS`。固定批准 SHA 为 `d6932fe28e0678db858b5ad14aea20b545ca5d7e`；[正式验收记录](docs/V2.0/history/STATE.md#v3-design-baseline-human-pass)及 [V3→V4 交付边界 R01](docs/V3.0/VERIFICATION.md#v4-gates)保留批准依据。V4整体开发设计已获Human正式验收HUMAN_PASS，固定批准SHA为 `60de0da49a4fbf91d801bf264144bd84e510ea60`，见[正式验收记录](docs/V4.0/06-WORKFLOW.md#p06-v4-human-pass)，设计通过不代表工程或真实账户验证通过。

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

按照已确认的 [版本分工 GOV-010](docs/V2.0/history/DECISIONS.md#gov-010)，V4最终形成自足的开发设计手册。P01～P04各固定设计验收保持；P05设计阶段已获Human正式验收HUMAN_PASS，P05 CLOSED，见[P05正式验收记录](docs/V4.0/06-WORKFLOW.md#p05-human-pass)；P06独立首审REWORK_REQUIRED + INCOMPLETE历史保持；F01/F02/F03设计层闭合，B01条件满足，18行现行必要设计覆盖COMPLETE，最终组合独立技术审核PASS_WITH_NOTES；P06 HUMAN_PASS、CLOSED，V4整体开发设计HUMAN_PASS，见[正式验收记录](docs/V4.0/06-WORKFLOW.md#p06-v4-human-pass)；全部工程NOT_EXECUTED。现行正式入口为[V4 INDEX](docs/V4.0/01-INDEX.md)、[DEVELOPMENT](docs/V4.0/04-DEVELOPMENT.md)及[WORKFLOW](docs/V4.0/06-WORKFLOW.md#checkpoint)；R01～R10及P04-A01已按原移除条件获准收口，原临时决议见[固定历史](https://github.com/ddqqbb/qsp/blob/9c5333f0dbb8901e0abbb11a54b644eb3ac1c892/docs/V4.0/05-PENDING.md)；以后有真实待落实事项按[协作章程](docs/V4.0/00-README.md)重建临时文件，仅Human确认的准确变更在未完整落实范围按原过渡规则生效，未确认事项不覆盖批准内容；原V3固定批准历史不改。后续文档编制、代码开发、版本迁移、真实账户验证、真实交易及main集成分别授权，以用户最新明确指令为准。

## 历史资料

跨版本历史统一保存在 `docs/V2.0/history/`：[验收与状态](docs/V2.0/history/STATE.md)、[重要决定](docs/V2.0/history/DECISIONS.md)、[历史工作流程](docs/V2.0/history/WORKFLOW.md)、[讨论与来源资料](docs/V2.0/history/workspace/README.md)。

历史归档不撤销已有 Human 确认，也不自动授权后续工作。旧停点及旧开发路线仅按其历史适用范围读取。
