# QSP 当前状态

## 当前任务与授权

- 模式：DOCS_ONLY；仓库 `/home/pt-asky/ai/qsp`，`ddqqbb/qsp`，分支 `docs/replan`。
- 当前工作：按 GOV-004 执行目录重整、V1 功能树与逐点讨论机制准备；正在第 3 步；market、strategy 核心及关联界面、portfolio 资金／独立仓位／盈亏、strategy 退出与 trading 意图／准入／订单／成交／费用与 Paper 会话／模拟执行、Live 下单／通道／恢复及运行控制、Live 风险政策与资金保护、account 账户／对账／就绪及 15M/N 全文相关保护／完整性／受控测试网验证及 14B 总览、14I 运行工作台及 12D 观测／事故及 12H 持久任务／调度及 12J 数据库／容量／缓存、12G 配置／开关及 12E 发布／变更／迁移／部署回退、12C 备份／还原／灾备与账户资金恢复能力及 12F 保留／归档／隐私处理及 12O 完整性专项和 14L 综合界面已落盘，整体仍部分完成。
- 产品方向：DIR-001 有效；D00 保持 D00_ACCEPTED。建树不等于批准功能，具体去留未确认。
- BASE_SHA：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；起始本地与远端 main：`65506f5076deb305ad99a45ed2850a44007681ea`。
- 起始核验：origin fetch/push 均为 `git@github.com:ddqqbb/qsp.git`；分支与远端一致、工作区和暂存区干净，无进行中的 Git 操作或额外 worktree。普通远端查询受系统 SSH 配置权限限制，经工具权限审查后正常查询成功。

## 材料、完成项与续接

- 第 1 步完成并发布：`068a1f29c7243da6b7512a32c1b17838612c0f4e`，9 个变更路径已按远端提交回读，工作区当时干净，main 未变。
- 第 2 步顶层地图已发布：`a442bf43a2b6f88f1ce83c6694f06a73f0c78e45`，4 个变更路径已回读；核实 11 个模块，未创建空模板。
- 第 3 步：[market](workspace/modules/market.md) 21 点、[strategy](workspace/modules/strategy.md) 76 点、[portfolio](workspace/modules/portfolio.md) 41 点、[trading](workspace/modules/trading.md) 59 点、[account](workspace/modules/account.md) 14 点、[COMMON-REVIEW](workspace/COMMON-REVIEW.md) 146 点已落盘。market 检查点 `4e321aae79ba3521b3d758a3467eb7ee288994c1` 已推送并回读 5 个变更路径。
- [INVENTORY](workspace/INVENTORY.md)：本轮 40 份全文、14 份部分、45 份未读。账户／交易完整运行页面与旧实施、全局关联、其余 6 模块、完整共性能力和第 4 步全局交叉检查仍未完成。
- 本次接续核验：本地 HEAD、origin/docs/replan 和实际远端均为 `d80223116f105651f6feda669cdaddc98bca3065`；仓库、origin 和分支符合预期，工作区／暂存区干净，无进行中的 Git 操作或额外 worktree，main 未变。没有发现未知提交或并发改动；这是本次实际核对，不新增“所有恢复场景通过”的结论。
- 最近已发布：12O 完整性与受控修复组 `5710064bf2f807668ff0cf37d7cb0286aee34775`，5 个实际变更路径推送后已按远端提交回读，工作区当时干净，main 未变。
- 下一步：backtest，06A **L241**（共 2645 行，Historical Dataset／Replay Clock；本轮旧覆盖 L1–240），接剩余业务模块。14L L1–5631 已全文读取；必要时再核 12A/B/I/K/L/M/N/P、10F 与其余界面／验收，已读组不机械重读。
- 本次保存：14L 界面补核已有完整性／备份／灾备／留存／隐私点，新增 COM-144–146 非关键异常限时例外／灾备声明／匿名化 3 点，累计 357 点；其独立后端契约仍缺。扫描／finding／repairability、备份／恢复／barrier、hold 到期／隐私类型与后端适配未定，事故接受不豁免 critical 差异；此前灾后来源与风险基线／HWM、12F journal／权限及跨文差异保留。按容量保存部分成果；其余 6 模块、完整共性／安全／验收与全局关联尚缺，第 4 步及首卡未完成，无功能取舍或业务执行。
- 剩余授权：按 WORKFLOW 完成五步及普通检查、提交、推送、远端回读，无须逐项再申请。允许路径见 GOV-004。
- 最终停点：功能树与讨论机制准备可核验后，呈现建议范围与首个待讨论功能点，等待用户选择或回答；不自动确认取舍或展开第二个产品决定。

## 检查点与限制

历史定位：D00 验收基线 `2333d7c672de71d07c26ebe246c4517967d4616a`，验收记录 `58c6e804ef4aa6a6d247aec0f7dd1c1cdf9c6fa9`；旧 D01 总览与长篇执行报告见 BASE_SHA 下本文件及 GOV-001–003、DIR-001，未搬到新报告。旧工作稿已停用，Git 历史保留。

本轮已完成目录、顶层地图、market、strategy 核心组／关联界面、portfolio、trading 基础／Paper／Live 执行与运行控制、portfolio Live 风险组及相关界面提取，尚未完成全部功能树提取与核验；历史 22 份正文阅读不算本轮完成。此前新会话恢复与本次接续的实际核对已记录；未验证其他恢复场景，未执行业务运行验证或用户验收；V1.0 和 V2.0 保持不变。本轮禁止业务实现、测试实现、迁移、CI／运行配置、业务依赖安装、交易接口、外部业务副作用、main 合并／推送和其他分支／标签修改。
