# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户在初始化轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户补充提供2026-11-04产品总览及2026-11-03策略交接稿，r01接入时均全文读取。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)接入总览正文并准确调整七模块地图，保留来源版本、哈希和效力区别；Market轻量化、Strategy r02收敛及r03整体建议纳入规划均注明后续依据，材料中的旧执行建议不代替当前授权。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)、[COMMON](COMMON.md)、[Market](qsp-market.md)及[Strategy r03](qsp-strategy.md)。用户已表示“Market模块先过了”，按当前规划阶段通过记录，r05继续作为当前Market规划基线；跨模块待决和实施细节仍保留，不等于开发规格完成或开发授权。Strategy保留 [PLAN-006](../../DECISIONS.md#plan-006) 的A—F及旧评分退出，按 [PLAN-007](../../DECISIONS.md#plan-007) 将本轮整体建议纳入规划，r03补齐判断、状态与执行交接，等待整体审核；不是逐条问答确认，未覆盖事项保留。本目录不建立 `modules/` 子目录，不预建其他模块空文件。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 总览及七模块依赖已接入；保留Market轻量边界及Strategy A—F，必要口径同步r03整体建议，其余效力不变 |
| [COMMON.md](COMMON.md) | 已提取必要共性，接续Market职责及Strategy r03计算、状态与执行协作边界；未全量继承旧共性稿 |
| [qsp-market.md](qsp-market.md) | r05按当前规划阶段通过，正文不改；相关峰值及持仓事项由Strategy r02在明确范围内承接，其他待决与实施细节保留 |
| [qsp-strategy.md](qsp-strategy.md) | r03设计补全稿已形成；买入分层、四类基础信号优先方向、穿越仅当轮及计算／交接边界已纳入规划；剩余产品细节与实施事项保留，等待整体审核 |
| `qsp-portfolio.md` | 未生成 |
| `qsp-trading.md` | 未生成 |
| `qsp-account.md` | 未生成 |
| `qsp-backtest.md` | 未生成；目标为“回测与验证”，含原 experiment 能力 |
| `qsp-shadow.md` | 未生成 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。新总览记载的八轮讨论主题保留为历史，不因模块合并改成七轮。旧11个讨论容器同样不改写为新地图数量。

本轮原位补全Strategy r03，更新必要总览、COMMON、本入口、DECISIONS及STATE，共六份文档；不改Market正文、旧稿或其他模块。保留全部正式判断与必要实际依据，减少重复内容不减少记录；新信号具体语义与技术参数尚未全部完成。整体建议纳入规划与本轮文稿审核分开，范围内自检后本地提交，本轮未授权推送，不进入其他模块或开发。实际读取覆盖、未核对范围与停点见 [STATE](../../STATE.md)。
