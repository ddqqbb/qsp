# QSP 当前状态

## 当前任务与授权

- 模式：DOCS_ONLY；仓库 `/home/pt-asky/ai/qsp`，`ddqqbb/qsp`，分支 `docs/replan`。
- 当前工作：按 GOV-004 执行目录重整、V1 功能树与逐点讨论机制准备；正在第 3 步；market、strategy 核心及关联界面、portfolio 资金／独立仓位／盈亏与 strategy 退出组已落盘，整体仍部分完成。
- 产品方向：DIR-001 有效；D00 保持 D00_ACCEPTED。建树不等于批准功能，具体去留未确认。
- BASE_SHA：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；起始本地与远端 main：`65506f5076deb305ad99a45ed2850a44007681ea`。
- 起始核验：origin fetch/push 均为 `git@github.com:ddqqbb/qsp.git`；分支与远端一致、工作区和暂存区干净，无进行中的 Git 操作或额外 worktree。普通远端查询受系统 SSH 配置权限限制，经工具权限审查后正常查询成功。

## 材料、完成项与续接

- 第 1 步完成并发布：`068a1f29c7243da6b7512a32c1b17838612c0f4e`，9 个变更路径已按远端提交回读，工作区当时干净，main 未变。
- 第 2 步顶层地图已发布：`a442bf43a2b6f88f1ce83c6694f06a73f0c78e45`，4 个变更路径已回读；核实 11 个模块，未创建空模板。
- 第 3 步：[market](workspace/modules/market.md) 21 点、[strategy](workspace/modules/strategy.md) 76 点、[portfolio](workspace/modules/portfolio.md) 27 点、[COMMON-REVIEW](workspace/COMMON-REVIEW.md) 35 点已落盘。market 检查点 `4e321aae79ba3521b3d758a3467eb7ee288994c1` 已推送并回读 5 个变更路径。
- [INVENTORY](workspace/INVENTORY.md)：本轮 18 份全文、17 份部分、64 份未读。portfolio 与 trading 等全局关联、其余 8 模块、完整共性能力和第 4 步全局交叉检查仍未完成。
- 恢复核验：本次确为新会话，本地与远端 docs/replan 均为 `700ec5c730b7b31a85dc81e567bd8c103bf5687b`，没有后续提交；origin、仓库、分支与预期一致，工作区／暂存区干净，无进行中的 Git 操作或额外 worktree，main 仍为起点。按入口、GOV-004／DIR-001 和覆盖记录恢复至 05A L221；这只验证本次实际恢复，不代表其他恢复场景均通过。
- 最近已发布：盈亏／退出与相关界面组 `e6c9c8561630550fa30edeb1d66969530a0a7ee1`，6 个变更路径已按远端提交回读，工作区当时干净，main 未变。
- 下一步：进入 trading，从 05C L221 续读（L1–220 已读），再核对 05D/E 与 10C/D/E，14D 最早未读 L1288（已读区间见 INVENTORY，不重复整份）。05A/B/F、04A–E/14F/15F/15G 已全文读。未选定未来讨论范围。
- 本次保存：15G 对照检查点；补核原子准入、UNKNOWN 预留、Fill 一致应用、结算与估值口径。15G trading 正文已读但尚未建立 trading 功能树，不能视为已提取。整体仍部分完成，第 4 步未完成，第 5 步首卡未准备或呈现。
- 剩余授权：按 WORKFLOW 完成五步及普通检查、提交、推送、远端回读，无须逐项再申请。允许路径见 GOV-004。
- 最终停点：功能树与讨论机制准备可核验后，呈现建议范围与首个待讨论功能点，等待用户选择或回答；不自动确认取舍或展开第二个产品决定。

## 检查点与限制

历史定位：D00 验收基线 `2333d7c672de71d07c26ebe246c4517967d4616a`，验收记录 `58c6e804ef4aa6a6d247aec0f7dd1c1cdf9c6fa9`；旧 D01 总览与长篇执行报告见 BASE_SHA 下本文件及 GOV-001–003、DIR-001，未搬到新报告。旧工作稿已停用，Git 历史保留。

本轮已完成目录、顶层地图、market、strategy 核心组／关联界面及 portfolio 资金／仓位组提取，尚未完成全部功能树提取与核验；历史 22 份正文阅读不算本轮完成。本次新会话的实际恢复核对已完成；未验证其他恢复场景，未执行业务运行验证或用户验收；V1.0 和 V2.0 保持不变。本轮禁止业务实现、测试实现、迁移、CI／运行配置、业务依赖安装、交易接口、外部业务副作用、main 合并／推送和其他分支／标签修改。
