# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户本轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户补充提供2026-11-04产品总览及2026-11-03策略交接稿，两份均已全文读取。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)接入总览正文并准确调整七模块地图，保留来源版本、哈希和效力区别；材料中的旧执行建议不代替本轮授权。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)，然后读 [COMMON](COMMON.md) 与 [Market 样稿](qsp-market.md)。审核重点是完整使用方案及Market第6节真实取舍，不按功能编号逐题审批。本目录不建立 `modules/` 子目录，不预建其他模块空文件。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 已接入新总览；明确要求／规划方案／待定／已替代保持区分，七模块及依赖已调整 |
| [COMMON.md](COMMON.md) | 已提取本轮共性与协作边界，对照新旧差异；未全量继承旧共性稿 |
| [qsp-market.md](qsp-market.md) | r02结构优化样稿：七部分、七组场景、三张流程图＋21项旧功能映射；原规则和待审效力不变，非开发规格定稿 |
| `qsp-strategy.md` | 未生成 |
| `qsp-portfolio.md` | 未生成 |
| `qsp-trading.md` | 未生成 |
| `qsp-account.md` | 未生成 |
| `qsp-backtest.md` | 未生成；目标为“回测与验证”，含原 experiment 能力 |
| `qsp-shadow.md` | 未生成 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。新总览记载的八轮讨论主题保留为历史，不因模块合并改成七轮。旧11个讨论容器同样不改写为新地图数量。

本轮只优化 Market 样稿结构并按授权同步，不自动整理其他模块。实际读取覆盖、未核对范围与审核停点见 [STATE](../../STATE.md)，不沿用旧稿的历史全文阅读记录宣称本轮全量核验。
