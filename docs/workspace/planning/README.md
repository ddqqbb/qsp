# QSP 新规划区

本目录用于整理面向个人本地实际使用的产品规划，以完整使用流程说明功能、自动行为、异常影响和重要取舍。当前授权、未决与停点只在 [STATE](../../STATE.md) 维护；保存文档不等于批准方案或完成开发规格。

## 来源与效力

- 用户在初始化轮明确要求平铺本目录，采用七个目标模块，并把 experiment 的参数比较与滚动验证并入 backtest。该目录与合并方向已明确，不需要再次确认。
- 用户补充提供2026-11-04产品总览及2026-11-03策略交接稿，r01接入时均全文读取。[PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)接入总览正文并准确调整七模块地图，保留来源版本、哈希和效力区别；Market轻量化、Strategy r02—r04及Portfolio r02收敛均注明后续依据，材料中的旧执行建议不代替当前授权。
- [旧模块稿](../README.md)和[旧共性稿](../COMMON-REVIEW.md)是对照来源，保留原稿与稳定编号；新规划不双向重写两份正文。旧确认、委托采用、新建议及未决分别标识。未被新总览覆盖的能力逐项判断，不自动删除或全部继承。
- [DECISIONS](../../DECISIONS.md)保留重要决定及替代关系；旧稿中的历史待答以其最新修订为准。V1.0 仅作只读来源，V2.0 与业务代码不属于本轮写入范围。

## 阅读顺序与整理进度

先读 [STATE](../../STATE.md) 和本页，再读 [PRODUCT-OVERVIEW](PRODUCT-OVERVIEW.md)、[COMMON](COMMON.md)；本批主读 [Backtest r03](qsp-backtest.md)和[Shadow r03](qsp-shadow.md)。共同模拟模型及唯一[联合方案与实施验证](qsp-backtest.md#review)在Backtest维护，Shadow引用；Market r05、Strategy r04、Portfolio r03、Trading r02和Account r02作为输入基线，不重开业务优化。

用户本批指令接续的既往审核事实：辅助审核窗口对`f68583ebd0164b0147d05b6b48874f1e45dafe02`完成Trading＋Account r02独立差异复核。已认可方案及份额互斥、读存／核清分离两处衔接均已落实，未发现阻断当前规划收口的问题，两份r02作为后续规划基线。实际接入、实施与运行验证仍未完成。这是此前已发生的文档复核，不是Codex本轮再次独立审核，不扩大为全部开发规格、交易所适配或开发授权。

Portfolio既往收尾复核继续有效：辅助审核窗口已对`84bf08ba7eddd698aa1dda4d6497828be52729a7`（内容提交`1f7747aa8203472acdca56192b3e128b9d6e2f7b`）完成r03文档复核，稳定结算、真实更正、资源竞争、尾差及操作说明已落实，未发现阻断当时规划收口的问题；未覆盖产品事项和实施验证仍保留。

本目录不建立 `modules/` 子目录，不预建空模块。本批依据用户《QSP Backtest＋Shadow r03：最终观察规则收敛》：r02参考提交`c9fbdbf335f33258e1b9fd731c05bfe86733eced`已审核；用户对首版观察模型优化方案明确回复“好，接受你的建议，继续。”按[PLAN-013](../../DECISIONS.md#plan-013)原位落实完整后续秒、close代理、IOC／GTC及真无成交／缺失／迟到区别，退出固定500ms和强制UTC评估相位；PLAN-012其他规则保持。以上依本次指令记录，不编造完整审核报告或通过结论；r03文档落实／Codex自检与尚待独立差异复核分开。

| 文件 | 当前整理情况 |
| --- | --- |
| [README.md](README.md) | 已建立用途、来源关系、阅读顺序与进度入口 |
| [PRODUCT-OVERVIEW.md](PRODUCT-OVERVIEW.md) | 最小接续PLAN-013最终观察语义，原比较／操作保持，实际接入及实现仍待验证 |
| [COMMON.md](COMMON.md) | 最小接续模拟输入、暂停待应用和异常终止隔离；既有费用／份额／账户边界保持 |
| [qsp-market.md](qsp-market.md) | r05按当前规划阶段通过，正文不改；相关峰值及持仓事项由Strategy r02在明确范围内承接，其他待决与实施细节保留 |
| [qsp-strategy.md](qsp-strategy.md) | r04基线及上轮最小协作修正保留，本轮不改正文 |
| [qsp-portfolio.md](qsp-portfolio.md) | r03既往文档收尾复核已接续，作为本批输入；本轮不改文件 |
| [qsp-trading.md](qsp-trading.md) | r02既往独立差异复核已接续；本批仅§7衔接共同模型，不改实盘业务 |
| [qsp-account.md](qsp-account.md) | r02既往独立差异复核已接续，读存／核清分离保持；本批不改文件 |
| [qsp-backtest.md](qsp-backtest.md) | r03最终观察规则：原评估计划、完整后续秒close、真无成交／缺失／迟到区分；保留期末／比较／滚动及唯一联合摘要 |
| [qsp-shadow.md](qsp-shadow.md) | r03实时观察衔接：实际接收及正式快照边界，不倒插过去；暂停待应用和隔离模拟异常终止等原规则保持 |

不生成 `qsp-experiment.md`；旧 [backtest](../modules/backtest.md) 与 [experiment](../modules/experiment.md) 两份稿均保留。新总览记载的八轮讨论主题保留为历史，不因模块合并改成七轮。旧11个讨论容器同样不改写为新地图数量。

本批依[GOV-008](../../DECISIONS.md#gov-008)及本次附件明确授权，自检、本地提交后直接正常同步origin/docs/replan并固定实际远端HEAD回读；无需再次请求同步许可。实际提交与回读结果见Git核验和回执，不在STATE追写自身SHA。保存、同步、Codex自检、既往独立审核及新产品批准分别记录；本批DECISIONS新增PLAN-013记录最终取舍，PLAN-012当时待审原文保留，不冒充运行验证。当前任务及最终停点只在[STATE](../../STATE.md)维护；不自动进入七模块全局复核、正式V2手册或开发，不建联合超级文档、审计包或新审批体系。
