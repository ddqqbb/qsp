# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户在初始化轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户补充提供2026-11-04产品总览及2026-11-03策略交接稿，r01接入时均全文读取。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)接入总览正文并准确调整七模块地图，保留来源版本、哈希和效力区别；Market r03、r04及r05轻量化后续修订均注明依据，材料中的旧执行建议不代替当前授权。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)、[COMMON](COMMON.md)、[Market](qsp-market.md)及[Strategy r01](qsp-strategy.md)。用户已表示“Market模块先过了”，按当前规划阶段通过记录，r05继续作为当前Market规划基线；跨模块待决和实施细节仍保留，不等于开发规格完成或开发授权。Strategy r01现供整体方案审核，原确认、已纳入规划的方向与新推荐分开，不按功能编号逐题审批。本目录不建立 `modules/` 子目录，不预建其他模块空文件。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 总览及七模块依赖已接入；r05就地对齐轻量接入、普通下载替代和实际依据主责，其余效力不变 |
| [COMMON.md](COMMON.md) | 已提取必要共性，接续r05职责及保护边界；未全量继承旧共性稿 |
| [qsp-market.md](qsp-market.md) | r05按当前规划阶段通过；正文不再收尾或优化，跨模块待决与实施细节保留；独立复核及后续记录见STATE |
| [qsp-strategy.md](qsp-strategy.md) | r01完整方案样稿已形成；覆盖方案管理、组件与组合、买入机会、逐笔止盈及状态接续，真实差异集中待整体审核 |
| `qsp-portfolio.md` | 未生成 |
| `qsp-trading.md` | 未生成 |
| `qsp-account.md` | 未生成 |
| `qsp-backtest.md` | 未生成；目标为“回测与验证”，含原 experiment 能力 |
| `qsp-shadow.md` | 未生成 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。新总览记载的八轮讨论主题保留为历史，不因模块合并改成七轮。旧11个讨论容器同样不改写为新地图数量。

本轮新增Strategy r01，仅接续本入口和STATE；Market通过状态并入记录，不改Market正文、总览、COMMON、DECISIONS或旧稿。范围内对照、自检后本地提交，本轮未授权推送，不进入其他模块或开发。实际读取覆盖、未核对范围与“Strategy r01整体方案待审核”停点见 [STATE](../../STATE.md)。
