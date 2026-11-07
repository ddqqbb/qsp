# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户在初始化轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户补充提供2026-11-04产品总览及2026-11-03策略交接稿，r01接入时均全文读取。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)接入总览正文并准确调整七模块地图，保留来源版本、哈希和效力区别；Market轻量化、Strategy r02—r04及Portfolio r02收敛均注明后续依据，材料中的旧执行建议不代替当前授权。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)、[COMMON](COMMON.md)；本批主读 [Trading r02](qsp-trading.md)和[Account r02](qsp-account.md)，其中[联合方案及剩余依赖](qsp-trading.md#review)只在Trading集中维护。Market、Strategy及Portfolio作为输入基线，不重开业务优化。

用户本批指令接续的既往独立审核事实：辅助审核窗口已对`84bf08ba7eddd698aa1dda4d6497828be52729a7`（Portfolio内容提交`1f7747aa8203472acdca56192b3e128b9d6e2f7b`）完成Portfolio r03文档收尾复核；稳定结算、真实更正、资源竞争、尾差和操作说明已落实，未发现阻断当前规划收口的问题。Portfolio r03作为后续联合规划输入，未覆盖的跨模块产品事项及实施验证继续保留。这不是Codex本轮自检、财务代码验收、全部V2规格完成或开发批准。

本目录不建立 `modules/` 子目录，不预建未选模块空文件。r01样稿已完成并同步；依本轮附件，用户在联合审阅、推荐及两处澄清后表示“你以上所说我基本同意，继续下一步。”本轮按[PLAN-011](../../DECISIONS.md#plan-011)落实实际列明方案及代价，不伪称逐题答复、所有参数获批或r02独立差异复核已通过。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 接续PLAN-011已列选择及两处衔接，已定项移出未决，保留真正剩余产品依赖与实施验证 |
| [COMMON.md](COMMON.md) | 补齐份额退出、账户进度及费用／恢复协作；未全量继承旧共性稿 |
| [qsp-market.md](qsp-market.md) | r05按当前规划阶段通过，正文不改；相关峰值及持仓事项由Strategy r02在明确范围内承接，其他待决与实施细节保留 |
| [qsp-strategy.md](qsp-strategy.md) | r04基线及上轮最小协作修正保留，本轮不改正文 |
| [qsp-portfolio.md](qsp-portfolio.md) | r03既往文档收尾复核已接续，作为本批输入；本轮不改文件 |
| [qsp-trading.md](qsp-trading.md) | r02已采用方案、份额互斥及16类文档场景推演，等待独立差异复核 |
| [qsp-account.md](qsp-account.md) | r02已采用账户方案，区分可靠读存与业务核清进度，等待独立差异复核 |
| `qsp-backtest.md` | 未生成；目标为“回测与验证”，含原 experiment 能力 |
| `qsp-shadow.md` | 未生成 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。新总览记载的八轮讨论主题保留为历史，不因模块合并改成七轮。旧11个讨论容器同样不改写为新地图数量。

本批依[GOV-008](../../DECISIONS.md#gov-008)授权完成文档自检、本地提交后直接同步origin/docs/replan并回读，无需再次请求同步许可；实际提交与回读结果见Git核验和回执，不在STATE追写自身SHA。产品认可依据为本轮明确回复及PLAN-011，不能由同步反推更多批准。当前任务及最终停点只在[STATE](../../STATE.md)维护；不继续Backtest＋Shadow，不开发，不建联合超级文档、审计包或新审批体系。
