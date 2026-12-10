# QSP｜Codex 仓库执行规则

## 项目与规范来源

QSP 是个人本地使用的 Binance 多交易对 USDT 计价现货自动交易系统。

- 固定已批准的产品与系统技术设计基线见 [V3 入口](docs/V3.0/README.md)，正式状态为 `V3_DESIGN_BASELINE_HUMAN_PASS`，批准基线不因 V4 编制而改写。
- 工程待验、真实账户能力和启用门槛以[V4 DEVELOPMENT](docs/V4.0/04-DEVELOPMENT.md)、对应正式owner合同和[WORKFLOW](docs/V4.0/06-WORKFLOW.md#checkpoint)为现行入口；原决议及移除依据见[WORKFLOW收口记录](docs/V4.0/06-WORKFLOW.md#p05-close)，原[V3固定批准VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)保继承与追溯。未明确替代的原责任保持，设计验收或纸面推演不等于工程通过。
- [V1](docs/V1.0/README.md)、[V2](docs/V2.0/README.md) 及 [history](docs/V2.0/history/) 是历史设计、决议与来源证据，不自动覆盖 V3 已确认规则；归档或精简入口不撤销已有 Human 确认。V1 原始文档只读，例外须明确授权。
- V4面向Java实际开发的正式设计按[README](docs/V4.0/00-README.md)、[INDEX](docs/V4.0/01-INDEX.md)、[SYSTEM](docs/V4.0/02-SYSTEM.md)、[唯一DATABASE](docs/V4.0/03-DATABASE.md)及实际owner定位；P05设计阶段已获Human正式验收HUMAN_PASS，P05 CLOSED，见[P05正式验收记录](docs/V4.0/06-WORKFLOW.md#p05-human-pass)；P06独立首审REWORK_REQUIRED + INCOMPLETE历史保持；F01/F02/F03设计层闭合，B01条件满足，18行现行必要设计覆盖COMPLETE，最终组合独立技术审核PASS_WITH_NOTES；P06 HUMAN_PASS、CLOSED，V4整体开发设计HUMAN_PASS，见[正式验收记录](docs/V4.0/06-WORKFLOW.md#p06-v4-human-pass)；全部工程NOT_EXECUTED。每次核当前授权及按协作章程未来确有需要时建立的`docs/V4.0/05-PENDING.md`（存在时），仅Human已确认且未完整落实的准确变更替代冲突旧规则，DISCUSSING/CANDIDATE不生效，部分落实按实际owner及剩余责任读取；原V3固定批准和未替代责任保持。INDEX仅导航，不另建权威。R01交付分工已获Human确认，见[固定V3 §7](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md#v4-gates)。
- V4 文档阶段由 ChatGPT 主笔及获准同步，Codex 默认按明确任务只读独立技术审核，不擅自改写；代码开发须另行授权，先提交实施方案经 Human 认可再编码。具体协作以 V4 README 为准。

## 执行与授权原则

- 用户最新明确授权决定当前任务范围，只修改本次授权的文件及内容；不凭历史状态、旧阶段停点、旧 Codex 任务或审批记录自动启动工作。
- 修改前核对仓库、分支、HEAD、工作区、暂存区和未推送成果；恢复任务、新范围开始及同步时核对必要远端。分支由对应任务授权确定。
- 保留已确认的产品、资金、交易、安全与恢复规则；重大变更须先说明影响与取舍并取得 Human 确认。
- 普通技术细节可在已授权范围内按现有设计合理实现、自检和提交，无须 Human 逐字段审批；不另建审批平台。
- 文档设计、工程编制、代码开发、真实账户验证、真实交易及 main 集成分别授权；各阶段获明确授权后，可在对应范围内正常执行。
- 如实区分草稿、设计批准与验证结果，不将未验证事项写成已通过，不虚构 Human 确认。

## Git、安全与交付

- 保护已有未提交、未推送及来源未知的成果，不覆盖未知文件或提交；未经授权不操作 main。
- 不擅自 reset、clean、自动 stash、rebase、改写历史或强推。
- 提交前核对实际 diff 与授权范围，只显式暂存本次允许的文件；运行适用的静态检查及必要测试。
- 仅在获得明确同步授权时正常快进推送；推送前核对实际远端 HEAD，推送后按实际远端 SHA 回读内容并核对 Git blob。
- 遇到未知分叉、范围冲突或安全阻断时保留现场并报告，不自行扩大授权或覆盖成果。
- 不读取、输出或提交真实秘密和敏感凭据；真实账户及其私有 API、发单、撤单和资金操作须单独授权。
- 交付说明实际变更、检查结果、提交与同步状态及未解决问题，到达本次授权停点后停止。
