# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户本轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户提及的“新总览”正文尚未提供到本次可读消息或仓库。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md) 目前仅记录本轮明确方向和接入缺口，不冒充新总览原文或完成融合。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)，其后阅读已生成的共性与模块规划。本目录不建立 `modules/` 子目录，不预建其他模块空文件。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 已记录本轮七模块方向；新总览正文待提供，接入未完成 |
| [COMMON.md](COMMON.md) | 已提取本轮必要共性与关联边界；新总览融合未完成，未核对范围已标明 |
| `qsp-market.md` | 未生成；已核旧稿21个最新修订及C/E节，依赖新总览正文后形成样稿 |
| `qsp-strategy.md` | 未生成 |
| `qsp-portfolio.md` | 未生成 |
| `qsp-trading.md` | 未生成 |
| `qsp-account.md` | 未生成 |
| `qsp-backtest.md` | 未生成；目标为“回测与验证”，含原 experiment 能力 |
| `qsp-shadow.md` | 未生成 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。此前八轮讨论主题属于用户指出的历史事实，不因模块合并改成七轮；本轮尚未拿到这些讨论的新总览记录。

本轮仅初始化与 Market 样稿工作，不自动整理其他模块。实际读取覆盖、未核对范围与接续缺口见 [STATE](../../STATE.md)，不沿用旧稿的历史全文阅读记录宣称本轮全量核验。
