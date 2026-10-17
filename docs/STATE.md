# QSP 当前状态

## 当前任务与授权

- 模式：DOCS_ONLY；仓库 `/home/pt-asky/ai/qsp`，`ddqqbb/qsp`，分支 `docs/replan`。
- 当前工作：GOV-004 五步准备的第4步全局检查。market、strategy、portfolio、trading、account、backtest、experiment已有实质功能树及已读关联；研究核心07A/B、08A/B/C与15J本组已核。shadow观察执行／指标评价及15K已核；evolution证据包与10A晋升／回退11点已提取，research／ai已据11A初建，11B/C策略变更与验证循环已提取，11D假设／反事实已提取，11E编排已提取，15O旧实施已核；第3步全部99份原文已读取并对应，正在核查遗漏／重复／归属／来源及可讨论性，尚未达到第5步条件。
- 产品方向：DIR-001 有效；D00 保持 D00_ACCEPTED。建树不等于批准功能，具体去留未确认。
- BASE_SHA：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；起始本地与远端 main：`65506f5076deb305ad99a45ed2850a44007681ea`。
- 起始核验：origin fetch/push 均为 `git@github.com:ddqqbb/qsp.git`；分支与远端一致、工作区和暂存区干净，无进行中的 Git 操作或额外 worktree。普通远端查询受系统 SSH 配置权限限制，经工具权限审查后正常查询成功。

## 材料、完成项与续接

- 第 1 步完成并发布：`068a1f29c7243da6b7512a32c1b17838612c0f4e`，9 个变更路径已按远端提交回读，工作区当时干净，main 未变。
- 第 2 步顶层地图已发布：`a442bf43a2b6f88f1ce83c6694f06a73f0c78e45`，4 个变更路径已回读；核实 11 个模块，未创建空模板。
- 第 3 步：[market](workspace/modules/market.md) 21 点、[strategy](workspace/modules/strategy.md) 76 点、[portfolio](workspace/modules/portfolio.md) 41 点、[trading](workspace/modules/trading.md) 59 点、[account](workspace/modules/account.md) 14 点、[COMMON-REVIEW](workspace/COMMON-REVIEW.md) 248 点、[backtest](workspace/modules/backtest.md) 34 点、[experiment](workspace/modules/experiment.md) 47 点、[shadow](workspace/modules/shadow.md) 24 点、[evolution](workspace/modules/evolution.md) 33 点、[research](workspace/modules/research.md) 40 点、[ai](workspace/modules/ai.md) 11 点已落盘。market 检查点 `4e321aae79ba3521b3d758a3467eb7ee288994c1` 已推送并回读 5 个变更路径。
- [INVENTORY](workspace/INVENTORY.md)：本轮 99 份全文、0 份部分、0 份未读。14E完整风险／对账／安全页已核；12P正式投产治理及14J发布／配置界面、12A身份／Actor与12B凭据／安全基线、14K安全界面及12M时钟、12I接口专项已核，14M验收界面已提取并已核13A–E，14N平台界面已核，12K质量、12L性能、12N供应链正式核心及14O共用交互及14P呈现及14Q浏览器／性能规则已核，14A及全部工程导航材料也已对应；全部模块第4步全局检查仍未完成。
- 本次接续核验：持续执行目标起点本地 HEAD、origin/docs/replan 与实际远端均为 `3faef1aeaf8997ab11717ef01bbfa1a6eac3f10c`；仓库／origin／分支正确，工作区与暂存区干净，无进行中 Git 操作或额外 worktree，main 未变，未发现未知提交／并发变化。只记实际核对，不扩大为所有恢复场景通过。
- 最近已发布：portfolio全局检查组 `4ded22b49cedbac7f0374e7cb12e9c22b0cdd78c`，4文件按实际远端回读一致，工作区当时干净，main未变。
- 下一步：第4步 backtest BKT-001起，核对冻结数据／回放／Runner／评价与experiment/shadow/evolution/research关联；随后其余模块、共性及99份覆盖总表。
- 本次保存：trading 59点与account 14点本组归属／重复／可讨论性已核，过期待读清理，真实费用／恢复／许可等差异留主点；market/strategy/portfolio/trading/account五组已记录，648点未变，全局及首卡未完。
- 剩余授权：按 GOV-004／WORKFLOW 完成五步及普通检查、提交、推送、远端回读，无须再申请。用户已明确持续执行到全树／覆盖检查达标并呈现首卡；普通检查点、模块切换及正常上下文压缩不作为停点，不新增自动续跑脚本／并行任务。仅目标完成、用户暂停或实际权限／现场／系统阻断时停止并报告。
- 最终停点：功能树与讨论机制准备可核验后，呈现建议范围与首个待讨论功能点，等待用户选择或回答；不自动确认取舍或展开第二个产品决定。

## 检查点与限制

历史定位：D00 验收基线 `2333d7c672de71d07c26ebe246c4517967d4616a`，验收记录 `58c6e804ef4aa6a6d247aec0f7dd1c1cdf9c6fa9`；旧 D01 总览与长篇执行报告见 BASE_SHA 下本文件及 GOV-001–003、DIR-001，未搬到新报告。旧工作稿已停用，Git 历史保留。

本轮已完成目录、顶层地图、market、strategy 核心组／关联界面、portfolio、trading 基础／Paper／Live 执行与运行控制、portfolio Live 风险组及相关界面提取，第3步99份提取已完成、第4步全局核验未完；历史22份正文阅读未直接算成本轮完成。此前新会话恢复与本次接续的实际核对已记录；未验证其他恢复场景，未执行业务运行验证或用户验收；V1.0 和 V2.0 保持不变。本轮禁止业务实现、测试实现、迁移、CI／运行配置、业务依赖安装、交易接口、外部业务副作用、main 合并／推送和其他分支／标签修改。
