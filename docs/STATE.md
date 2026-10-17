# QSP 当前状态

## 当前任务与授权

- 模式：DOCS_ONLY；仓库 `/home/pt-asky/ai/qsp`，`ddqqbb/qsp`，分支 `docs/replan`。
- 当前工作：按 GOV-004 执行目录重整、V1 功能树与逐点讨论机制准备；正在第 3 步；market、strategy 核心及关联界面、portfolio 资金／独立仓位／盈亏、strategy 退出与 trading 意图／准入／订单／成交／费用与 Paper 会话／模拟执行、Live 下单／通道／恢复及运行控制、Live 风险政策与资金保护、account 账户／对账／就绪及 15M/N 全文相关保护／完整性／受控测试网验证及 14B 总览、14I 运行工作台及 12D 观测／事故及 12H 持久任务／调度及 12J 数据库／容量／缓存、12G 配置／开关及 12E 发布／变更／迁移／部署回退、12C 备份／还原／灾备与账户资金恢复能力及 12F 保留／归档／隐私处理及 12O 完整性专项和 14L 综合界面及 backtest 的 06A–D 数据集／回放／模拟／Runner／指标／评价及 15I 旧实施／14G研究界面核对、experiment 07A/B定义／参数候选／执行评价与恢复及08A/B/C窗口计划／隔离／执行选择／OOS与稳健性已落盘，整体仍部分完成。
- 产品方向：DIR-001 有效；D00 保持 D00_ACCEPTED。建树不等于批准功能，具体去留未确认。
- BASE_SHA：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；起始本地与远端 main：`65506f5076deb305ad99a45ed2850a44007681ea`。
- 起始核验：origin fetch/push 均为 `git@github.com:ddqqbb/qsp.git`；分支与远端一致、工作区和暂存区干净，无进行中的 Git 操作或额外 worktree。普通远端查询受系统 SSH 配置权限限制，经工具权限审查后正常查询成功。

## 材料、完成项与续接

- 第 1 步完成并发布：`068a1f29c7243da6b7512a32c1b17838612c0f4e`，9 个变更路径已按远端提交回读，工作区当时干净，main 未变。
- 第 2 步顶层地图已发布：`a442bf43a2b6f88f1ce83c6694f06a73f0c78e45`，4 个变更路径已回读；核实 11 个模块，未创建空模板。
- 第 3 步：[market](workspace/modules/market.md) 21 点、[strategy](workspace/modules/strategy.md) 76 点、[portfolio](workspace/modules/portfolio.md) 41 点、[trading](workspace/modules/trading.md) 59 点、[account](workspace/modules/account.md) 14 点、[COMMON-REVIEW](workspace/COMMON-REVIEW.md) 153 点、[backtest](workspace/modules/backtest.md) 34 点、[experiment](workspace/modules/experiment.md) 47 点已落盘。market 检查点 `4e321aae79ba3521b3d758a3467eb7ee288994c1` 已推送并回读 5 个变更路径。
- [INVENTORY](workspace/INVENTORY.md)：本轮 51 份全文、11 份部分、37 份未读。账户／交易完整运行页面与旧实施、全局关联、其余 4 模块及 experiment 后续、完整共性能力和第 4 步全局交叉检查仍未完成。
- 本次接续核验：持续执行目标起点本地 HEAD、origin/docs/replan 与实际远端均为 `3faef1aeaf8997ab11717ef01bbfa1a6eac3f10c`；仓库／origin／分支正确，工作区与暂存区干净，无进行中 Git 操作或额外 worktree，main 未变，未发现未知提交／并发变化。只记实际核对，不扩大为所有恢复场景通过。
- 最近已发布：08B 执行组 `43d4aed3463be0e7ca53795a31ca9c954f4d7c84`，5 文件按实际远端回读一致，工作区当时干净，main 未变。
- 下一步：experiment 旧实施关联，15J **L1**；07A/B及08A/B/C已全文提取。之后按STATE与全局缺口继续shadow、evolution、research、ai。
- 本次保存：08C L1–5180全文，新增 EXP-035–047、补查询与COM-149；累计445点。候选hash／可选评价器跨文契约、参数距离缺域界及混合评价状态优先级仍待关联。15J、其余4模块、完整共性与全局检查未完，首卡未准备。
- 剩余授权：按 GOV-004／WORKFLOW 完成五步及普通检查、提交、推送、远端回读，无须再申请。用户已明确持续执行到全树／覆盖检查达标并呈现首卡；普通检查点、模块切换及正常上下文压缩不作为停点，不新增自动续跑脚本／并行任务。仅目标完成、用户暂停或实际权限／现场／系统阻断时停止并报告。
- 最终停点：功能树与讨论机制准备可核验后，呈现建议范围与首个待讨论功能点，等待用户选择或回答；不自动确认取舍或展开第二个产品决定。

## 检查点与限制

历史定位：D00 验收基线 `2333d7c672de71d07c26ebe246c4517967d4616a`，验收记录 `58c6e804ef4aa6a6d247aec0f7dd1c1cdf9c6fa9`；旧 D01 总览与长篇执行报告见 BASE_SHA 下本文件及 GOV-001–003、DIR-001，未搬到新报告。旧工作稿已停用，Git 历史保留。

本轮已完成目录、顶层地图、market、strategy 核心组／关联界面、portfolio、trading 基础／Paper／Live 执行与运行控制、portfolio Live 风险组及相关界面提取，尚未完成全部功能树提取与核验；历史 22 份正文阅读不算本轮完成。此前新会话恢复与本次接续的实际核对已记录；未验证其他恢复场景，未执行业务运行验证或用户验收；V1.0 和 V2.0 保持不变。本轮禁止业务实现、测试实现、迁移、CI／运行配置、业务依赖安装、交易接口、外部业务副作用、main 合并／推送和其他分支／标签修改。
