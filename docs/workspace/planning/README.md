# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户在初始化轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户补充提供2026-11-04产品总览及2026-11-03策略交接稿，r01接入时均全文读取。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)接入总览正文并准确调整七模块地图，保留来源版本、哈希和效力区别；Market轻量化、Strategy r02—r04及Portfolio r02收敛均注明后续依据，材料中的旧执行建议不代替当前授权。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)、[COMMON](COMMON.md)、[Market](qsp-market.md)、[Strategy r04](qsp-strategy.md)及本轮[Portfolio r03](qsp-portfolio.md)。Market及Strategy既往复核事实不变；附件提供的Portfolio r02文档落实与一致性复核事实、本轮r03自检和待独立审核状态分开，见STATE。PLAN-009取消复投等取舍保留，PLAN-010仅补本轮结算边界与验证／信息要求，不等于全部规格或开发授权。本目录不建立 `modules/` 子目录，不预建其他模块空文件。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 保留既有方向；r03仅同步稳定结算及真实更正边界，不恢复复投 |
| [COMMON.md](COMMON.md) | r03仅补结算与更正协作，其余共同保护保留；未全量继承旧共性稿 |
| [qsp-market.md](qsp-market.md) | r05按当前规划阶段通过，正文不改；相关峰值及持仓事项由Strategy r02在明确范围内承接，其他待决与实施细节保留 |
| [qsp-strategy.md](qsp-strategy.md) | r04基线及上轮最小协作修正保留，本轮不改正文 |
| [qsp-portfolio.md](qsp-portfolio.md) | r03保留r02八部分及PLAN-009取舍；补结算单位、真实更正、资源／尾差验证和操作说明，自检完成，待独立审核 |
| `qsp-trading.md` | 未生成 |
| `qsp-account.md` | 未生成 |
| `qsp-backtest.md` | 未生成；目标为“回测与验证”，含原 experiment 能力 |
| `qsp-shadow.md` | 未生成 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。新总览记载的八轮讨论主题保留为历史，不因模块合并改成七轮。旧11个讨论容器同样不改写为新地图数量。

本轮仅局部补全Portfolio r03，并更新决定、状态及必要关联口径；不重审旧41项或其他模块，不恢复逐点审批。整理阶段仅自检与本地提交；另行同步授权及实际状态统一见[STATE](../../STATE.md)和Git核验，旧同步许可不延续。停止在r03独立审核，不进入Trading或开发，不另开纯排版收尾任务。
