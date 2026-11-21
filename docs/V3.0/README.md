# QSP V3 产品与系统技术设计

状态：`DRAFT / HUMAN_REVIEW_PENDING`。文档批次：`V3-P01 / DOCS_ONLY`。

QSP 是个人在本机使用的 Binance BTC/USDT 现货自动交易工具。用户保存策略，以独立历史回测和实时模拟观察其行为，再在专属真实账户中明确启动自动运行。系统保留真实订单、资金、费用、判断和恢复依据；模拟结果不授予实盘资格，也不保证未来收益。

## 1. 本版地位

本版以用户最新确认的七模块 r06 整体 `HUMAN PASS_WITH_NOTES` 及独立 `B01-H01=A` 为产品输入，编制完整产品及系统技术规则。该产品确认不等于本套 V3 文档已通过最终 Human 验收。

版本分工为：V2 保留历史设计和证据；V3 描述完整产品及系统技术设计；未来 V4 单独编制面向 Java 实际开发的完整工程手册。此分工替代旧版本规划中相应职责，独立交付、安全、历史留存和分别授权边界继续保持。本版不是当前唯一正式开发规范，不授权开发或真实账户操作。

规范正文以本目录内部主定义为准，不要求查阅旧版本或交接包才能理解产品。来源名称和历史提交只用于审查追溯，不构成跨版本规范依赖。

| 标记 | 含义 |
| --- | --- |
| `PRODUCT_CONFIRMED` | 用户已确认的功能、资金与使用语义 |
| `CONTRACT_OPEN` | 产品语义明确，实施级技术合同仍需定版；不能把建议字段、公式或参数当成已验事实 |
| `ACCOUNT_UNVERIFIED` | 实际专属账户身份、权限或来源能力尚未核验 |
| `IMPLEMENTATION_UNVERIFIED` | Java、数据库、操作系统、网络及故障测试尚未执行 |

没有其他标记的规范条款表达本草稿要求，绝不表示已实现。B-01～B-04 保持 P0，B-05 保持重要异常合同，见[验证与交接](VERIFICATION.md#open-contracts)。

## 2. 阅读入口及完整文件清单

先读 [SYSTEM](SYSTEM.md)，按使用场景阅读模块；涉及跨模块正确性时转至四份共同合同。最后用 [VERIFICATION](VERIFICATION.md) 核对覆盖、未决及未来验证。

| 文件 | 唯一职责 |
| --- | --- |
| [README.md](README.md) | 版本地位、阅读入口和规范权威分工 |
| [SYSTEM.md](SYSTEM.md) | 系统关系、运行架构、跨模块生命周期、安全及分层恢复 |
| [modules/STRATEGY.md](modules/STRATEGY.md) | 策略保存与应用、指标、三态组合、机会、止盈判断和正式轮 |
| [modules/BACKTEST.md](modules/BACKTEST.md) | 历史数据集、统一单次/多策略入口、队列和可信历史接续 |
| [modules/SHADOW.md](modules/SHADOW.md) | 实时模拟场次、双资格、受控切版、人工操作及终止 |
| [modules/PORTFOLIO.md](modules/PORTFOLIO.md) | 受管范围、预算与容量配置、持仓锁、统计和资金操作 |
| [modules/TRADING.md](modules/TRADING.md) | 唯一真实发送 N1、准确订单行为、撤核、事实归并 |
| [modules/ACCOUNT.md](modules/ACCOUNT.md) | 专属账户接入、停用/解绑、凭据及个人操作 |
| [modules/MARKET.md](modules/MARKET.md) | 行情服务、当前展示、后台获取、缓存和连接恢复 |
| [contracts/ORDER-ECONOMICS.md](contracts/ORDER-ECONOMICS.md) | N2、三资产费用、双成本、P/H 经济基准、容量、NAV；B-01/B-04 |
| [contracts/ACCOUNT-RECONCILIATION.md](contracts/ACCOUNT-RECONCILIATION.md) | N3、身份、R/C/G、资产来源、资金流及异常；B-02/B-05 |
| [contracts/MARKET-DATA.md](contracts/MARKET-DATA.md) | 行情来源、时间、质量、正式输入及三类 BNB 价格用途；B-03 |
| [contracts/SIMULATION.md](contracts/SIMULATION.md) | 唯一共同模拟成交模型、时钟差异、观察和恢复约束 |
| [VERIFICATION.md](VERIFICATION.md) | 决议/功能/X-01～31 覆盖、开放合同、未执行测试及 V4 输入 |

以上为本版全部 14 份文件。重要公式只在相应主定义中维护；模块中的例子和流程不能覆盖合同。出现歧义时保留真实事实并限制依赖动作，提出具体冲突，不能自行选一个有利于成交或资金释放的解释。

## 3. 产品范围

七模块覆盖策略、历史回测、实时模拟、资金持仓、订单执行、账户和行情。REAL 仅一个活动受管专属 Binance Spot 子账户，仅交易 BTCUSDT；USDT/BTC/BNB 三资产受管，BNB 只作费用储备及估值。Backtest 和 Shadow 各有独立虚拟资金，使用相同模拟引擎和经济语义，不使用真实密钥。

保留 15m 策略框架、默认 15s 可配置正式评估、默认 5s 可配置普通展示及必要 1s 模拟输入。四种用户运行模式、真实未结单、独立风险锁存及恢复限制分别表示。暂停、关页面、换策略与程序重启都不会抹掉已有责任。

不提供多人权限与组织协作、自动划转/提现、BNB 自动交易/补充、利润复投、永久资金组、参数网格、滚动验证、独立基准、紧急批量撤单、Account 独立归档、Market 独立历史查询页。Strategy 的简单归档保留。功能删除不删除原订单、真实经济历史或正式判断依据。

## 4. 来源与本轮边界

产品来源为 `QSP-V2-Handoff-7Modules-r06-2026-11-21.zip` 的 `00-INDEX.md` 与 `01-STRATEGY.md`～`07-MARKET.md` 全部八文，包含 Portfolio §14。用户本轮 V3-P01 指令确认整体产品及版本分工，并授权本地编制；包内旧的暂停/下一模块指令按历史背景读取。技术来源为基线 `540229e7a29d46b646d961c64ffc04213f7f5788` 的 V2 模块、共同合同、架构及综合验收中仍有效的约束，失效功能未继承。

起点本地分支为 `docs/replan`，工作区和暂存区干净，无未推送成果，无既有 V3 目录；GitHub 只读接口核实实际分支 HEAD 与上述基线一致。旧入口仍指向 V2 是本次过渡安排，旧文件及 STATE 不在本轮写入范围。

本轮仅编制、自检、本地保存及提交这 14 份 Markdown，并交付只含这些文件的审阅 ZIP。静态检查不是独立审核，也不是工程验证。完成后停在 `V3-P01 DOCS_ONLY DRAFT_READY_FOR_INDEPENDENT_REVIEW`，等待 ChatGPT 独立审核及 Human 决定；推送、入口切换、旧目录整理、下一阶段、V4 和实际开发分别另行启动。
