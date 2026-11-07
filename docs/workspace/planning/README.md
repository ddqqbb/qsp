# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户在初始化轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户补充提供2026-11-04产品总览及2026-11-03策略交接稿，r01接入时均全文读取。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)接入总览正文并准确调整七模块地图，保留来源版本、哈希和效力区别；Market轻量化、Strategy r02—r04及Portfolio r02收敛均注明后续依据，材料中的旧执行建议不代替当前授权。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)、[COMMON](COMMON.md)、[Market](qsp-market.md)、[Strategy r04](qsp-strategy.md)及本轮[Portfolio r02](qsp-portfolio.md)。Market规划基线及Strategy r04首版范围落实与一致性复核通过的历史事实不变；本轮附件记载的Portfolio r01独立复核与本轮r02文稿自检分开，r02仍待独立审核。PLAN-006—009效力及未覆盖事项保留，不等于全部规格或开发授权。本目录不建立 `modules/` 子目录，不预建其他模块空文件。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 七模块、Market及Strategy方向保留；原位同步Portfolio r02本金周转、盈利留存、当前权益、首版裁剪及切换／锁定边界 |
| [COMMON.md](COMMON.md) | 必要接续Portfolio资金、估值与锁定协作，其余共同保护保留；未全量继承旧共性稿 |
| [qsp-market.md](qsp-market.md) | r05按当前规划阶段通过，正文不改；相关峰值及持仓事项由Strategy r02在明确范围内承接，其他待决与实施细节保留 |
| [qsp-strategy.md](qsp-strategy.md) | r04基线不变，仅删除运行设置中复投的现行协作引用；信号、组合、机会、退出及状态设计不改 |
| [qsp-portfolio.md](qsp-portfolio.md) | r02按PLAN-009落实A—F，利润复投退出当前范围，本金周转与盈利留存明确；本轮文稿自检完成，待独立审核 |
| `qsp-trading.md` | 未生成 |
| `qsp-account.md` | 未生成 |
| `qsp-backtest.md` | 未生成；目标为“回测与验证”，含原 experiment 能力 |
| `qsp-shadow.md` | 未生成 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。新总览记载的八轮讨论主题保留为历史，不因模块合并改成七轮。旧11个讨论容器同样不改写为新地图数量。

本轮原位形成Portfolio r02，同步必要总览、COMMON、DECISIONS、本入口及STATE，Strategy仅一处最小关联修正。旧Portfolio只定向核对被替代的风险、估值、交接、深度持有及调整恢复确认，不重审41项或恢复逐点审批。整理阶段仅自检与本地提交；另行同步授权及实际状态统一见[STATE](../../STATE.md)和Git核验，旧同步许可不延续。停止在r02独立审核，不进入Trading或开发，不另开纯排版收尾任务。
