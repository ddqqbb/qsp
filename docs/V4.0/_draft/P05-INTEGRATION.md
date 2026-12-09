# P05-1 全系统联合主定义及决议覆盖候选

> 状态：P05-1 编制候选，待Human认可；仅供后续P05-2与P05-3使用，**不是第二正式权威**。本批不得直接替换任何现行正式业务正文或移除PENDING，不关闭D类技术待验，不提前启动P05-2/3、P06、Codex、实验室、代码或真实账户操作。

## 1. 固定基线、授权和范围

- 固定HEAD：`6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9`；Tree：`d070f4bdc8bb5b0a80db63a3a18d5ba59e10646f`；V3固定批准基线：`d6932fe28e0678db858b5ad14aea20b545ca5d7e`。
- P04正式设计验收基线仍为10487350128f7b4484bddd114131439d6a21393b；6d817807仅是状态同步基线，不替代设计验收基线。P01～P04 HUMAN_PASS，P04 CLOSED，全部工程 NOT_EXECUTED。
- 继承P05-PRE PASS_WITH_NOTES、N01～09、三批完整工作及C类主动轻量化。仅允许新建本文和更新WORKFLOW。原50份正式文档中仅WORKFLOW状态/历史记录变化；其余原文件及全部原业务正文保护。
- 复用原阶段实际独立审核及定点复核，不重复发起审核。固定版本52份文件全部实际读取并重算Blob（50份正式V4、根README/AGENTS），按来源章节及实际功能锚点形成责任映射；不能把结构映射冒充逐句独立技术复验。
- 现行235功能、3063唯一验收编号、158 HTTP/SSE、24组140 Java方法、89详细表、69详细场景、52 NOTE、V/X/B/N/SEC及全部其他原决议/安全合同/待验保护。HTTP/SSE及Java统计继承已认可阶段基线，通过原文件不改保护，本批不宣称重新逐方法计数。

## 2. R01～R10及P04-A01逐项联合主定义覆盖

以下每行给出固定原决议实际位置、当前应保留的完整责任核心及实际owner锚点。链接定位不是新主定义；需结合目标完整正文与其原接口、表、失败分支使用。范围重叠表示联合责任，不重复计数功能。108行由R01～R10实际106个子标题、R02完整规则及P04-A01完整规则组成。每项原细节不得因归纳遗漏；P05-2以固定原文逐项验收语义落定，P05-3须验证现行完整正文自足才可移除相应临时原文。

| 决议及原位置 | 保留/现行责任 | 实际正式落点 |
| --- | --- | --- |
| R01 [L62–69](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L62-L69) 周期生命周期及初始化 | 每稳定账户/环境/symbol一个活动REAL；初始化/START分离，基础资产0、有证本金及独立NAV，旧控制/H/资金不继承。 | [PF-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-39)～[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40)、[TR-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-18)～[TR-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-19)、[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-13)、[ST-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18)～[ST-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-23) |
| R01 [L70–75](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L70-L75) 结束周期及清理范围 | 单向结束、有限核对、旧路径可靠封闭、冻结交还前摘要、实际公共交接/资格/回执同事务，清理及摘要删除独立。 | [PF-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-41)～[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[TR-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-20)～[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27)、[TR-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-31)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07) |
| R01 [L76–82](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L76-L82) 新旧周期隔离及重新启用 | 旧事实原根不转新周期，已结束历史/待办不单阻新建，共享缺证限制，普通退出/重启不结束。 | [TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04)、[TR-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08)～[TR-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12)、[PF-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-39)～[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[AC-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-10)～[AC-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-11)、[TR-36](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-36) |
| R02 [L110–117](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L110-L117) R02 策略配置删除 | 删除准确源、活动引用不阻删、名称复用非身份复用，固定快照/配置/经济/结果无级联，取消归档/恢复/独删快照。 | [ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-10)、[ST-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-14)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)、[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04)、[SH-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-17)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| R03 [L142–155](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L142-L155) 控制语义 | RUN双开/单关/双关/PAUSE，独立人工/单撤/确证安全撤核，BT固定无开关；新双开，重启保。 | [ST-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[SH-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-10)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13)、[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[BT-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-17) |
| R03 [L156–162](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L156-L162) H 及正式评估 | 双关仍合法正式观察/H、暂停禁新轮及行情H、独立冻结，J04新阶段、NAV/事实独立。 | [ST-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-39)～[ST-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-41)、[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09)～[SH-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-11) |
| R03 [L163–169](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L163-L169) 执行及恢复边界 | T-ACCEPT/Claim/H及模拟建单前控制；失效候选不复活、已H保原责，重启独立恢复、关页只界面。 | [ST-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-20)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13) |
| R04 [L194–201](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L194-L201) 组件职责与配置 | 普通Java纯组件、独立参数/依赖/版本/三态、不增插件或独立指标页。 | [ST-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-03)～[ST-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-07)、[ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-37)、[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)、[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16) |
| R04 [L202–208](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L202-L208) 计算状态与复用 | 精确scope/epoch/起点/输入/版本，同轮复用，EMA形成重算/完成一次、SMA连续，无缺证造状态。 | [ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-37)、[ST-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-47)～[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)、[MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)～[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16)、[BT-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-17)～[BT-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-18)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09) |
| R04 [L209–215](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L209-L215) 版本兼容、前端与数据库 | 统一配置/必要状态、参数后端校验、算法/状态格式分开、版本不兼容如实受限，不每组件表。 | [ST-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-02)～[ST-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-07)、[ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-30](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-30)、[BT-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-10)～[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[SH-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-02)～[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04) |
| R04 [L216–219](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L216-L219) 当前交付及扩展原则 | 仅EMA/SMA及SIG01–03，两层AND/OR/WEIGHTED，六机会真实firstFill/在途/VWAP，USDT/基础资产单位。 | [ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-37)、[PF-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-12)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[PF-33](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37)、[TR-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-06) |
| R05 [L246–254](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L246-L254) 功能定位与策略配置 | 止损默认关，金额或正小于100%亏损率，各份额卖出快照，非第三止盈/高频线程。 | [ST-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-03)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[ST-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-12)～[ST-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-13)、[PF-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07) |
| R05 [L255–280](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L255-L280) 经济基准与有效亏损阈值 | 完整C/q，固定原B、L金额×C/B或率×C，W真实成交VWAP，双成本；不缩C或选小q。 | [ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)、[PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-15)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32) |
| R05 [L281–312](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L281-L312) 预定止损价格 | 0<S<W精确价格网格内P(S)≥−L最小S；其他静态filters只校验、动态执行核，不移动S。 | [ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)、[PF-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26)～[PF-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-31)、[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07) |
| R05 [L313–332](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L313-L332) 止损触发与固定价格执行 | 合法正式成交R≤S触发，原S LIMIT GTC，非止盈max(保护价,bid)；原限价/未来秒。 | [ST-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-43)～[ST-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-44)、[MK-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-18)～[MK-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-19)、[PF-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-31)、[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07)、[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[TR-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-15) |
| R05 [L333–348](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L333-L348) 手续费变化与价格保护 | H01日常价格/覆盖内费用变不改S或仅超L拒绝；真实收费/支付保护，确证更正失效才独立撤核。 | [ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[PF-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-27)、[PF-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-31)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07)、[TR-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-11)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[MK-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-20)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22) |
| R05 [L349–379](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L349-L379) 有效止损触发的保留与失效 | H02原有效触发跨轮，普通回升/年龄不抹旧证据；实质变化及独立锁/控制/恢复真实失效，缺证保责任。 | [ST-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-43)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[ST-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-40)～[ST-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-41)、[TR-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13) |
| R05 [L380–403](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L380-L403) 与原自动止盈订单的接管关系 | 精确本份额自动止盈接管先证替换可行；未发封闭，可能H核清，生效单独撤；撤中事实/旧责任可靠闭包后新轮，不cancelReplace/叠预占。 | [ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[TR-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-11)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[PF-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-38) |
| R05 [L404–415](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L404-L415) 部分成交与价格计划生命周期 | 实际买入份额、部分成交、原余单限价，可靠终结余仓重算计划，非自动新卖；尾量/费用/容量未清保。 | [PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[PF-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-23)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[TR-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13) |
| R05 [L416–431](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L416-L431) H、控制、人工处理及恢复 | H/运行/方向/人工独立冻结及恢复，止损计划/触发真实各自核，不补停机行情。 | [ST-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-20)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[ST-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-40)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[TR-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[SH-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-10)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13)、[BT-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-18) |
| R05 [L432–447](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L432-L447) 用途隔离、模拟执行与记录 | 模拟各自时钟及实际固定，BT无打印，原计划/触发/实际接管事实关键历史保。 | [TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[BT-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-17)～[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09)～[SH-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-15)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59) |
| R05 [L448–470](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L448-L470) 页面及必要数据 | 页面真实S/L/触发/原依据/接管原因，不授许可或伪手工触发。 | [ST-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-19)、[ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55)、[PF-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-47)、[TR-28](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28)～[TR-30](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-30)、[SH-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-15)～[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16)、[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22) |
| R06 [L532–539](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L532-L539) 总体定位与技术原则 | 单Market、公共来源预算、实际需求，不全市场/缓存平台。 | [MK-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-07)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-06) |
| R06 [L540–555](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L540-L555) 行情存储分工 | 可信完成15m DB、形成/有限1s临时；BT独立固定正文文件，关键依据不只缓存。 | [MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)～[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17)、[BT-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-03)～[BT-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-08) |
| R06 [L556–566](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L556-L566) 15m 行情持久化 | 实际有证完成根长期保存，不全量年份/TTL/归档。 | [MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)～[MK-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15)、[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22) |
| R06 [L567–586](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L567-L586) 按需建立的 30 天内存窗口 | 30×24h最多2880完成位置、形成根独立，可信时间边界不从DB末行倒推。 | [MK-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15)、[MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-02) |
| R06 [L587–603](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L587-L603) 需求建立、近期图表准备与断线恢复 | 实际需求，近期1000、仅缺段获取、普通GET/重挂/SSE不隐式下载，正式范围独立。 | [MK-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-02)～[MK-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-05)、[MK-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-07)～[MK-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-12)、[MK-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15)～[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16) |
| R06 [L604–617](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L604-L617) 按实际需求共享行情 | 兼容来源共享订阅、消费者独立证据，图表不启无关1s/BNB/私有。 | [MK-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-10)～[MK-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-12)、[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16)～[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17)、[MK-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-20)～[MK-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-21) |
| R06 [L618–642](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L618-L642) Market 行情页面 | Vue/ECharts 15m主图/成交量、轻量操作/来源，非完整平台。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-09) |
| R06 [L643–672](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L643-L672) 图表历史浏览及有界加载 | 历史可浏览、每批有界、先本地后缺段、失败保可信范围。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-05)、[MK-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15) |
| R06 [L673–695](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L673-L695) 浏览器工作窗口 | 窗约3000位置、批≤1000含MA99前置≤98、不额外下载；形成独立，远窗释放。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-02)、[MK-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-06) |
| R06 [L696–714](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L696-L714) 实时图表刷新 | REST权威/SSE增量或重读，OPT02可合并、必要完成/更正/质量不丢，非5s全图。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)、[MK-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-06)、[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22) |
| R06 [L715–746](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L715-L746) 展示指标规则 | 前端显示指标不注册正式组件、不回流正式判断，缺根不补0。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)、[MK-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-06)、[ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-29](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-29) |
| R06 [L747–758](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L747-L758) 正式行情与展示行情隔离 | 展示不扩allowedFrom/knownThrough，非整桶合法起点，真实F/质量/修订。 | [MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)～[MK-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-19)、[ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-30](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-30)、[ST-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-47)、[BT-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-06)、[BT-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-17)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09) |
| R06 [L759–785](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L759-L785) 普通行情库故障与恢复 | 普通行情DB故障与正式保存失败分开，真实影响/源控制和旧路径，无关独立可继续。 | [MK-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-07)～[MK-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-09)、[MK-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-12)、[MK-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15)、[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51) |
| R06 [L786–799](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L786-L799) Backtest 数据管理保持 | BT唯一新获取固定1s正文，独立安全引用/删除，不普通缓存15m替代。 | [BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-09)、[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17) |
| R06 [L800–827](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L800-L827) 候选数据库组织 | DATABASE三Market表，symbol/根/质量，物理索引D，无第二表。 | [MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)～[MK-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15)、[MK-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-07)～[MK-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-09)、[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22) |
| R07 [L893–904](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L893-L904) 总体原则 | REAL初始化前默认15秒可配、固定后不改，BT/SH各固定；完整算法。 | [ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[BT-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-11)～[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[BT-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-17)、[SH-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-03)～[SH-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-06)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09) |
| R07 [L905–929](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L905-L929) 普通判断与关键业务历史 | 普通轮不留完整副本，必要状态/证据/进度可靠。 | [ST-48](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-48)～[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55) |
| R07 [L930–953](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L930-L953) 关键判断与实际业务事实 | 任一Candidate即保完整轮/依据，即使拒绝过期。 | [ST-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-47)～[ST-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-50)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)、[TR-28](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28)～[TR-30](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-30) |
| R07 [L954–974](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L954-L974) 可靠当前运行状态 | 必要配置/状态/绑定/H/机会/止损及可信进度，非缓存。 | [ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-26)、[ST-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-40)～[ST-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-44)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)、[PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16) |
| R07 [L975–986](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L975-L986) 浮动止盈 H 的证据保存 | J04取消共同正仿射H转换；保实际历史峰/原证据/日常冻结与KEEP/NEW_STAGE/END/RESTRICTED。 | [ST-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-39)～[ST-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-41)、[PF-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[PF-33](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37) |
| R07 [L987–1004](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L987-L1004) 止损及其他跨轮责任 | 有效止损跨轮及原责任不随打印淘汰。 | [ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[TR-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16) |
| R07 [L1005–1034](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1005-L1034) 正式评估与可靠提交 | 完整原对象/BUY_SLOT、先旧后新、轮初资金、不循环，锁外纯算、原子提交。 | [ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[PF-33](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-38)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)～[TR-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08) |
| R07 [L1035–1058](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1035-L1058) 原轮身份、未知结果与恢复证据 | 原轮/执行代次及未知，实际排他后新RC，封旧路径另证。 | [ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[TR-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-03)～[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)、[BT-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-18)、[SH-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-11) |
| R07 [L1059–1096](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1059-L1096) REAL 与 Shadow 实时判断打印 | REAL/SH临时需求默认关，BT零打印，不第二账本。 | [ST-56](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-56)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16) |
| R07 [L1097–1130](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1097-L1130) 临时打印缓存与页面行为 | 120完整PrintBlock FIFO/字节/总量/8MiB/128条256KiB待验，超大摘要、慢客户不阻业务。 | [ST-56](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-56)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[MK-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-06)、[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16) |
| R07 [L1131–1144](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1131-L1144) REAL 留存与恢复 | REAL活动关键证据/恢复，旧结束安全清理例外。 | [ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55)、[PF-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-39)～[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[TR-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-26)～[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27) |
| R07 [L1145–1174](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1145-L1174) Backtest 留存与恢复 | BT历史钟检查点/固定配置/关键事实，无打印、不开重撮合。 | [BT-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-16)～[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51) |
| R07 [L1175–1192](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1175-L1192) Shadow 留存、实时顺序与恢复 | SH实际F/可能F/真实顺序三许可/不补过去。 | [SH-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-08)～[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17) |
| R07 [L1193–1212](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1193-L1212) 历史查询与结果展示 | 精确历史/结果有界动态分页，缺证/删除/普通未存分离。 | [ST-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-14)～[ST-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-19)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[PF-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-46)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[TR-28](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28)～[TR-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-32)、[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22)～[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[SH-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-14)～[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16) |
| R07 [L1213–1228](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1213-L1228) 不属于本次精简范围 | 不减资金/订单/来源/保护，P04-A01只明确范围删除。 | [PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04)、[TR-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[BT-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-26)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-17)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| R08 [L1312–1324](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1312-L1324) 统一策略配置库 | 同symbol统一源库、归属不可变，三用途共用，无REAL前提。 | [ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-10)、[BT-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-11)～[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[SH-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-03)～[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04) |
| R08 [L1325–1336](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1325-L1336) 策略名称与配置合法性 | trim/ASCII大小写/单行1–80码点/说明2000，同symbol唯一；原身份不复用。 | [ST-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-02)～[ST-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-04)、[ST-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-09)～[ST-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-10) |
| R08 [L1337–1358](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1337-L1358) 源配置与运行配置隔离 | 源编辑无需暂停，不改变已固定配置/快照。 | [ST-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-04)～[ST-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-06)、[ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04)、[SH-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-10) |
| R08 [L1359–1387](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1359-L1387) REAL 与 Shadow 应用快照 | 同scope快照，S02同源/同完整业务/版本复用、NO_CHANGE/真实切换/明确改绑。 | [ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[PF-34](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-34)、[PF-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-47)、[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04)、[SH-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-10) |
| R08 [L1388–1407](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1388-L1407) 原持仓、判断与订单引用 | 原买快照固定，旧份额默认卖绑定不变，合法明确改绑不改原订单。 | [ST-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-12)～[ST-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-15)、[ST-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-19)、[PF-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-12)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[PF-34](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-34)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07) |
| R08 [L1408–1446](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1408-L1446) 源策略配置删除 | 活动引用源允许删，一次确认、真正并发固定，历史独立不级联。 | [ST-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-05)～[ST-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-06)、[ST-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-08)、[ST-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-14)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[BT-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-06)、[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04)、[SH-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-17)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| R08 [L1447–1481](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1447-L1481) 策略管理与快照查看 | 两轻量区域，实际源/快照详情与使用统计，精确scope。 | [ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-10)、[ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-19)、[PF-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-47)、[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22)、[SH-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-15) |
| R08 [L1482–1497](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1482-L1497) 从固定配置复制为新策略 | 现存同symbol固定配置复制为独立新源，按现行校验，不从已删正文造配置。 | [ST-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-09)、[ST-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-16)、[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25) |
| R08 [L1498–1519](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1498-L1519) 快照生命周期 | 快照所属生命周期，REAL安全清理、P04-A01整体删除，不独立TTL。 | [ST-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-14)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55)、[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[TR-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-26)、[BT-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-26)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-17)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| R08 [L1520–1564](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1520-L1564) Backtest 固定运行配置 | BT登记固定完整策略/条件、不应用快照、领取不重读源。 | [ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[BT-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-10)～[BT-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-18)、[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22)～[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25) |
| R08 [L1565–1580](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1565-L1580) Backtest 原设置新建与复用 | 原设置独立新任务、实际固定配置不冒当前源，复现冲突原结果保。 | [BT-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-11)～[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[BT-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-24)～[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[ST-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-16) |
| R08 [L1581–1596](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1581-L1596) 模块职责与依赖 | 真实owner，公开接口、无反向私表。 | [ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16)、[PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)、[BT-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-06)、[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04) |
| R09 [L1672–1690](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1672-L1690) 固定止盈配置 | FIXED单T，金额或百分比；TRAILING A/F/D或r，独立止损。 | [ST-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-03)、[ST-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-07)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)、[ST-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-39) |
| R09 [L1691–1718](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1691-L1718) 完整经济基准 | 固定B/完整C/全部合法q/完整净P、可信收费情景，现金和完整经济分开。 | [PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)～[ST-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-41)、[MK-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-20)～[MK-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-21) |
| R09 [L1719–1740](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1719-L1740) 目标金额换算 | T金额×C/B或率×C，一次规范化；D折算/r不再缩H。 | [PF-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26)～[PF-30](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-30)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)～[ST-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-39) |
| R09 [L1741–1758](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1741-L1758) 固定止盈正式判断 | P≥T_eff含等号、必要证据可信，精确不回流显示。 | [ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)、[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-50)、[PF-33](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37) |
| R09 [L1759–1786](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1759-L1786) 固定止盈卖出价格保护 | 同T_eff最低保护价与bid取高，实际全filters，不小q/降门槛。 | [PF-29](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-29)～[PF-30](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-30)、[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07)、[MK-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-19)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38) |
| R09 [L1787–1802](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1787-L1802) 订单接纳、发送及原责任 | 候选/接纳/Claim/H或模拟建单原资格；生效旧单不日常自动撤改。 | [ST-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-50)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)～[TR-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-09)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14) |
| R09 [L1803–1829](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1803-L1829) 部分成交与经济更正 | partial、实际更正/原剩余保护，确证安全撤核，非机械重算。 | [PF-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-23)～[PF-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25)、[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-11)～[TR-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12)、[ST-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-41) |
| R09 [L1830–1875](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1830-L1875) 浮动止盈保持 | TRAILING激活/H/回吐/F日常保持、J04真实阶段替代转换。 | [ST-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-39)～[ST-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-41)、[PF-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32) |
| R09 [L1876–1891](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1876-L1891) R05 止损保持 | R05固定S/亏损/触发接管独立不混T。 | [ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[PF-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-31)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13) |
| R09 [L1892–1909](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1892-L1909) 策略配置、快照及用途隔离 | 同symbol快照/固定版本真实兼容，三用途共享纯规则不共享状态。 | [ST-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-03)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[BT-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-10)～[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[SH-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-02)～[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04) |
| R09 [L1910–1936](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1910-L1936) 页面及必要数据 | 页面单T、实际P/门槛/原保护/证据，历史原值。 | [ST-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-07)、[ST-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-19)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[PF-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-47)、[TR-28](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28)～[TR-30](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-30)、[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22)、[SH-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-15) |
| R10 [L2012–2021](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2012-L2021) 总体架构与运行身份 | 单程序/单DB/七owner/USDT Spot/多symbol/准确scope与账户，非跨币种组合或自动调度。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-37)、[BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| R10 [L2022–2027](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2022-L2027) A01 手动填写交易对 | 本人输入基础资产代码、规范化准确Spot USDT，拒BNB非USDT杠杆合约，不逐键请求/注册平台。 | [MK-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-02)、[MK-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-10)、[MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)、[MK-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-18)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[AC-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-02)、[AC-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-17)、[TR-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-18)、[ST-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-03)、[BT-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-03)、[SH-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-03) |
| R10 [L2028–2043](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2028-L2043) 公共首页与独立工作窗口（A02） | 公共首页与固定symbol窗口、同源会话/后端准确隔离，旧页不操作新周期。 | [AC-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-12)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[PF-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-46)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[TR-28](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28)～[TR-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-37)、[MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-06)、[ST-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[BT-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-13)～[BT-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-15)、[SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)、[SH-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-14)～[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16) |
| R10 [L2044–2049](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2044-L2049) 公共资金归属与本金授权 | 结束盈利及旧持仓/卖单净回款仅新周期初始化本金，原本金与活动盈利区别。 | [PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40)、[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)～[PF-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-44) |
| R10 [L2050–2057](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2050-L2057) B01 本金分配与调整 | 公共及运行分类、先减再增两个独立授权，旧B/风险保，不自动划转。 | [PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[PF-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-11)～[PF-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-13)、[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40) |
| R10 [L2058–2065](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2058-L2065) B02 一份预占，两层资金资格 | 一份预占、两层资格、locked有证并集、真实公共依赖及未知。 | [PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[PF-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-38)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)～[TR-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-09)、[TR-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12)、[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07) |
| R10 [L2066–2079](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2066-L2079) B03 外部 USDT 流 | 外部真实流先公共未分配，只有合法所属资金流计NAV，超量不分摊。 | [AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)、[AC-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-04)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)、[AC-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-19)、[PF-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04)、[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-09)、[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-18)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50) |
| R10 [L2080–2083](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2080-L2083) 公共 BNB 与完整交易经济 | 公共BNB及完整经济。 | [PF-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[MK-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-20)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[TR-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-02) |
| R10 [L2084–2097](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2084-L2097) C01 公共交易耗材、费用及经济计算 | BNB第一次可信基线、原币一次、历史费值不虚扣USDT、不入NAV；可信收费情景/支付。 | [PF-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-27)、[PF-03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-03)、[PF-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25)、[MK-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-20)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[TR-02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-02)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04) |
| R10 [L2098–2111](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2098-L2111) C02 费用留存与展示 | 当前储备及低提示、活动费展示、冻结旧摘要，不报表/自动补币。 | [PF-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07)、[PF-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-42)～[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[PF-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-46)～[PF-48](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-48)、[AC-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-12)、[AC-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-18)、[TR-28](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28)～[TR-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-31) |
| R10 [L2112–2115](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2112-L2115) 独立 NAV 与风险 | 独立实际权益及风险，非完整经济绩效NAV。 | [PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-09) |
| R10 [L2116–2123](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2116-L2123) D01 实际资产权益及风险 | E=所属USDT+基础资产价−未反映负担，不重复扣，排除公共BNB。 | [PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25)、[PF-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07) |
| R10 [L2124–2139](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2124-L2139) D02 精确 NAV、资金流及接续 | E0>0首锚，ExactRatio，流前正v中性，零规模保原锚，非正不补资重置。 | [PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[PF-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04)、[PF-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-09)、[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50) |
| R10 [L2140–2145](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2140-L2145) REAL 结束、冻结摘要、遗留责任与安全清理 | REAL结束与清理分离，非模拟整体删除。 | [PF-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-39)～[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[TR-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-18)～[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27) |
| R10 [L2146–2157](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2146-L2157) E02 结束、冻结汇总及资产管理权交还 | 可靠本地封闭、有限核对、本人最终确认；实际截止/冻结/交还/资格同事务。 | [TR-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-20)～[TR-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-22)、[PF-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-41)～[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)、[ST-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-20)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07) |
| R10 [L2158–2163](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2158-L2163) E03 公共账户核对及人工修正 | E03真实证据受控归属与原根实际差额，不任填余额/强制解除。 | [AC-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-17)～[AC-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-19)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)、[TR-35](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-35)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50) |
| R10 [L2164–2182](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2164-L2182) E04 不可变周期结束快照 | 不可变交还前摘要、各字段缺证，后续不改旧成绩、独立删除。 | [PF-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-42)、[PF-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-46)、[TR-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-22)、[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27) |
| R10 [L2183–2184](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2183-L2184) E05 遗留订单待处理表及安全删除 | E05轻量T待办/P唯一保留/A来源，不第二订单。 | [TR-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-23)～[TR-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-25)、[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)～[PF-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-44)、[TR-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-31) |
| R10 [L2185–2192](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2185-L2192) 1. 定位、归属及数据 | 稳定外部订单及clientOrderId、原请求/原已应用分量及未知，后补orderId同记录。 | [TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04)、[TR-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-23)、[TR-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-31)、[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)～[PF-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-44) |
| R10 [L2193–2196](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2193-L2196) 2. 周期结束自动交接 | 实际原责任公共交接，可靠未发封闭可释放，未知保；同一预占、资格/摘要。 | [PF-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-42)～[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)、[TR-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-22)～[TR-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-23)、[TR-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12) |
| R10 [L2197–2204](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2197-L2204) 3. 额度与实际资产 | 固定额度非实际余额/远端冻结，实际消耗/超额照存/限制，按需调整。 | [PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)～[PF-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-44)、[TR-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-23)～[TR-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-25)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07) |
| R10 [L2205–2212](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2205-L2212) 4. 人工处理与确认 | 本人在Binance，J09-4 ADJUST/COMPLETE独立，终态不等核清，无批撤/专属轮询。 | [TR-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-24)～[TR-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-25)、[TR-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-31)、[PF-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-44)、[AC-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-17)～[AC-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-19)、[TR-35](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-35)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50) |
| R10 [L2213–2234](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2213-L2234) 5. 旧周期明细清理 | 安全删除已可靠结束明细、真实依赖/原安全依据保证；不需全遗留清或完整旧成绩。 | [TR-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-26)～[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27)、[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55)、[AC-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-09)、[AC-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-19) |
| R10 [L2235–2246](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2235-L2246) Strategy 与 Market | 同symbol源库、合法行情/固定输入/资源。 | [ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22) |
| R10 [L2247–2250](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2247-L2250) Backtest｜单任务单交易对、全程序一个历史槽 | 独立单symbol任务、全程序历史槽、页面不泄漏他任务。 | [BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17) |
| R10 [L2251–2257](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2251-L2257) 数据、任务与比较 | 固定独立数据集、本次新获取、确认固定各子run/模型/规则/费/计划，旧配置独立。 | [BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-15)、[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22)～[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17) |
| R10 [L2258–2275](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2258-L2275) 执行及恢复 | 单槽排队、历史钟、一次初始化、检查点/取消/异常四条件、实时优先不跳点。 | [BT-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-16)～[BT-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-24)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51) |
| R10 [L2276–2279](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2276-L2279) Shadow｜每交易对单活动模拟周期 | 单symbol单活动周期，CREATE/START分离同资格，与REAL并行隔离。 | [SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19) |
| R10 [L2280–2288](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2280-L2288) 生命周期、资格及页面 | 准确模拟当前/历史页及单活动资格，无Key/REAL前提，统一周期术语。 | [SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-07)、[SH-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-14)～[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16)、[ST-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24) |
| R10 [L2289–2303](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2289-L2303) 统一业务规则及必要差异 | SH-E01已START虚拟资金/未来B/容量、控制/人工及旧单独立。 | [SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04)、[SH-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-10)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13)、[ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[TR-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-10)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17) |
| R10 [L2304–2313](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2304-L2313) 实时观察、恢复及结束 | 实际F、三许可、真实处理顺序、不补过去、P早序、正常全未结/异常四条件/资格。 | [SH-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-08)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13)、[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51) |
| R10 [L2314–2331](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2314-L2331) 七模块与共同合同 | 七owner共同数据/安全/资源/恢复，公开事务、不跨私表。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-37)、[BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| P04-A01 [L2572–2579](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2572-L2579) P04-A01 整体安全历史删除 | P04-A01全任务/全周期整体安全删除，已可靠终态/普通失败，未知或受损/必要复现冲突阻删，缺估值/GTC可靠期末不独阻，墓碑/原回执及共享证据，独立BT-08/REAL E05。 | [BT-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-26)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-17)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18)、[ST-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-14)～[ST-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-19)、[ST-52](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52)～[ST-55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55)、[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[TR-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-26)、[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16) |

### 已明确继承的变更与安全边界

- IND-01 EMA/ema-r01、IND-02 SMA/sma-r01；SIG-01 MA_ABOVE/ma-above-r01、SIG-02 PRICE_ABOVE_PREV_CLOSE/price-above-prev-close-r01、SIG-03 TAKER_BUY_QUOTE_RATIO/taker-buy-quote-ratio-r01。旧S01/S03/S08不能当作新编号；原公式/种子/前态及合法起点保护。
- S02 A-01同源同完整业务配置、格式及算法版本复用现行快照；仅名称说明/未应用revision变化不新建；NO_CHANGE、真实X→Y→X及明确合法改绑分开。S03 A-01默认15秒在初始化前可配、可靠初始化后固定；BT/SH固定各自计划，旧计划不默补。
- OPT-01动态keyset默认100，不保证跨页固定快照/完整遍历；OPT-02 REST权威、SSE变化提示与临时打印，缺口有界重读；OPT-03必要变化/修订/进度原子提交；OPT-04同轮兼容计算复用；OPT-05共享有界调度，独立状态/实际资源保护；OPT-06不合并StateQuery；OPT-07普通类/纯函数无通用平台；OPT-08 WORKFLOW不是第二主定义；OPT-09原讨论由J04 A-01方案B取消共同正仿射历史H转换的明确确认替代。
- J04 A-01：保持原冻结H及实际历史证据，KEEP/NEW_STAGE/END/RESTRICTED按真实阶段处理。J08-5 A-01混用原因RUNNING四条件及ST21/22本人明确确认，不擅加暂停前置；J09 A-01新targetCapacity为正整数最小1，旧历史不静默改；A-02结束单向；A-03初始回撤阈值必填、0<d≤100，无默认/禁用；J09-4 A-01 ADJUST/COMPLETE独立；J10-5 B01灾后独立解除，不连带其他保护。
- P04-A01按整体任务/周期实际安全资格；终态和普通已可靠失败可核，未知/受损或必要复现冲突证据阻删；不以缺估值或可靠期末GTC独立阻删。原墓碑、回执及共享证据保留；不把BT-08、REAL E05和模拟历史删除合并。
- 未发现需新A/B取舍的实际候选内容；本批只做C类主定义入口/已完成职责纠正及覆盖组织。若P05-2实际精确映射发现新实质差异，必须独立提交Human，不将其作为C类改写。

## 3. V3固定批准基线继承

原文定位使用固定SHA，不引用可能变化的分支。下表为章节级继承责任及最新决议取代处，不代替原验收逐场景闭合。V3 README的历史批准及版本分工永久保留。

| 固定V3原章节 | 继承边界 | V4实际落点 |
| --- | --- | --- |
| [SYSTEM.md L5-118](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/SYSTEM.md#L5-L118) | 单程序单库、owner方向、实际共享运行资源；共同边界由 SYSTEM、DATABASE，工程落地留D。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-37)、[BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| [SYSTEM.md L119-157](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/SYSTEM.md#L119-L157) | 精确身份、N1、原请求/预占/发送、真实来源影响。 | [TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)、[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51) |
| [SYSTEM.md L158-222](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/SYSTEM.md#L158-L222) | 控制、物理安全、故障恢复、留存；R03、R07、R10及P04-A01改变处以最新确认。 | [ST-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[TR-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[AC-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-08)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[SH-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-08)～[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16)、[BT-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-16)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27) |
| [contracts/ACCOUNT-RECONCILIATION.md L5-92](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#L5-L92) | 真实R/C/G、范围、交付、实际缺证及待应用。 | [AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04) |
| [contracts/ACCOUNT-RECONCILIATION.md L93-147](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#L93-L147) | 初始、外部流、归属及NAV；R10公共/运行双边界。 | [AC-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-04)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)、[AC-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-17)～[AC-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-19)、[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10)、[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50) |
| [contracts/ACCOUNT-RECONCILIATION.md L148-215](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#L148-L215) | 可靠核对与恢复，不任填余额或无证解除。 | [AC-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-08)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[TR-35](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-35)～[TR-36](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-36)、[PF-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-46)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51) |
| [contracts/MARKET-DATA.md L6-81](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/MARKET-DATA.md#L6-L81) | 真实时间/覆盖/根、固定输入与用途隔离。 | [MK-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-07)～[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17)、[ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-37)、[ST-47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-47)、[BT-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-06)、[BT-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-17)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09) |
| [contracts/MARKET-DATA.md L82-168](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/MARKET-DATA.md#L82-L168) | 价格、三类BNB使用、来源预算、真实费用及完整经济。 | [MK-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-18)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[PF-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-06)～[TR-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-09) |
| [contracts/MARKET-DATA.md L169-176](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/MARKET-DATA.md#L169-L176) | 失败保护、可核证据、无关业务独立。 | [MK-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-07)～[MK-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-09)、[MK-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-12)、[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[ST-49](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51) |
| [contracts/ORDER-ECONOMICS.md L5-96](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#L5-L96) | 身份、原B/占用/容量、全序与N1。 | [PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[PF-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-38)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-09) |
| [contracts/ORDER-ECONOMICS.md L97-154](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#L97-L154) | 真实三资产、双成本及事实原根一次应用。 | [PF-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04) |
| [contracts/ORDER-ECONOMICS.md L155-226](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#L155-L226) | 完整P/H；R05、R09及J04取代处不恢复旧双参数/历史仿射。 | [PF-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26)～[PF-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[TR-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-06)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13) |
| [contracts/ORDER-ECONOMICS.md L227-280](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#L227-L280) | 差额、修正、独立NAV；R10公共BNB与运行分离。 | [PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04)、[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07) |
| [contracts/SIMULATION.md L5-63](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md#L5-L63) | 历史/实时时钟、原limit、IOC/GTC真实模拟执行。 | [TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[BT-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-16)～[BT-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-18)、[SH-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-08)～[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09) |
| [contracts/SIMULATION.md L64-122](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md#L64-L122) | 模拟费、真实F、原责任/故障恢复与检查点。 | [TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[BT-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-18)～[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13) |
| [modules/ACCOUNT.md L5-51](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md#L5-L51) | 稳定账户身份、资格、证据及受控归属。 | [AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)、[AC-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-17)～[AC-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-19)、[TR-35](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-35)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50) |
| [modules/ACCOUNT.md L52-83](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md#L52-L83) | 本地GCM、文件及独立恢复，凭据不入模拟。 | [AC-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-08)～[AC-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-11)、[TR-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08)～[TR-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-09)、[TR-36](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-36) |
| [modules/ACCOUNT.md L84-131](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md#L84-L131) | 能力与页面、确认门槛/操作反馈。 | [AC-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-12)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[PF-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-46)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[TR-28](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28)～[TR-36](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-36) |
| [modules/BACKTEST.md L5-36](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/BACKTEST.md#L5-L36) | 独立历史数据集、真实覆盖/质量/引用。 | [BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-09)、[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17) |
| [modules/BACKTEST.md L37-78](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/BACKTEST.md#L37-L78) | 任务冻结、独立子运行、历史结果、原配置复现。 | [BT-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-10)～[BT-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-15)、[BT-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22)～[BT-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25)、[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17) |
| [modules/BACKTEST.md L79-108](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/BACKTEST.md#L79-L108) | 历史槽、续跑、取消/失败；P04-A01新增整体删除。 | [BT-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-16)～[BT-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-21)、[BT-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-26)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17) |
| [modules/MARKET.md L6-69](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/MARKET.md#L6-L69) | 实际需求、源控制及来源能力。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-12)、[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16)～[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17) |
| [modules/MARKET.md L70-98](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/MARKET.md#L70-L98) | 可信缓存/完成根/价格及发布；R06边界。 | [MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)～[MK-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15)、[MK-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-18)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22) |
| [modules/PORTFOLIO.md L5-37](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md#L5-L37) | 本金、配置、容量；R10公共与运行。 | [PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-13)、[PF-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-38)～[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40) |
| [modules/PORTFOLIO.md L38-57](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md#L38-L57) | logicalBuy及三资产完整经济。 | [PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32) |
| [modules/PORTFOLIO.md L58-79](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md#L58-L79) | 风险、恢复、旧周期交接与清理。 | [PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[PF-33](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-41)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51) |
| [modules/SHADOW.md L5-30](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md#L5-L30) | R10单活动资格取代旧双资格，CREATE/START独立。 | [SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-07) |
| [modules/SHADOW.md L31-79](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md#L31-L79) | 真实F、正式轮、控制与三许可。 | [SH-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-08)～[SH-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-11)、[SH-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-14)～[SH-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16)、[ST-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17) |
| [modules/SHADOW.md L80-124](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md#L80-L124) | 正常/异常结束、SH-E01、结果及P04-A01。 | [SH-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-12)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13)、[SH-15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-15)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18)、[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19) |
| [modules/STRATEGY.md L7-40](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/STRATEGY.md#L7-L40) | R02/R08删除替代归档，源/快照/应用实际归属。 | [ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17) |
| [modules/STRATEGY.md L41-107](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/STRATEGY.md#L41-L107) | R03控制、R04纯算法、六机会。 | [ST-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18)～[ST-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-37) |
| [modules/STRATEGY.md L108-135](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/STRATEGY.md#L108-L135) | R05/R09及J04替代旧公式，原保护/实际旧证据保持。 | [ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[PF-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07)、[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13) |
| [modules/STRATEGY.md L136-208](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/STRATEGY.md#L136-L208) | 正式轮、提交/恢复、R07关键历史及打印。 | [ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59) |
| [modules/TRADING.md L6-63](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md#L6-L63) | 身份、三类型实际订单、人工撤核与原保护。 | [TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07)、[TR-10](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-10)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13) |
| [modules/TRADING.md L64-117](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md#L64-L117) | N1/故障、R03控制替代旧STOP语义，REAL可靠结束。 | [TR-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[TR-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-18)～[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27)、[TR-36](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-36) |
| [modules/TRADING.md L118-152](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md#L118-L152) | 费用、原事实、合并交付及模拟隔离。 | [TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25)、[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07) |
| [VERIFICATION.md L5-160](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md#L5-L160) | 原逐项验收覆盖责任；本批定位owner，精确场景/断言留P05-2。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-37)、[BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| [VERIFICATION.md L161-251](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md#L161-L251) | 原20V/31X、边界示例及B03门槛，全部原始义务保留，精确映射与更新由P05-2完成。 | [MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51)、[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-37)、[BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |

## 4. 跨owner联合责任与真实接口、事务、失败

### REAL周期与结束

单稳定账户/环境/symbol活动资格；初始化与START分离，有证本金与初始基础资产0、独立NAV及新控制。END单向，可靠封闭旧路径；实际截止、交还前冻结摘要、公共交接、原额度/待办及资格同事务，可靠回执；旧事实保持原根。普通停机不结束，独立清理不改冻结结果。

正式责任入口：[PF-39](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-39)～[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[TR-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-18)～[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27)、[ST-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-20)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 源策略与快照

同symbol统一可编辑源，源删除不级联历史、活动引用不阻删，名称可复用而原身份不复用。同源同完整业务配置及格式/算法版本复用，真实变更/明确改绑另行确认；旧买依据固定，旧卖绑定默认保留。

正式责任入口：[ST-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01)～[ST-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17)、[PF-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)、[BT-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12)、[SH-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 正式控制、执行资格

运行双关仍观察和合法H，PAUSE禁新正式轮及行情H，独立人工/单撤/确证安全撤核各核原资格；真实T-ACCEPT/Claim/H或模拟建单再核，失效候选不复活，已H保原责。BT固定条件不加双开关。

正式责任入口：[ST-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18)～[ST-24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24)、[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)、[SH-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09)～[SH-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 纯指标与信号

统一纯Java组件及实际参数描述，版本、输入、输出、前态、三态、合法起点明确；EMA形成重算/完成一次，SMA连续，两层组合及六机会真实依据；状态与正式轮可靠提交。

正式责任入口：[ST-25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25)～[ST-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-37)、[MK-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13)～[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16)、[PF-12](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-12)～[PF-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16)、[PF-33](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 预定价格止损

独立可选止损；固定原B，完整C与q，L及W依真实成本和成交，求合法网格最小S；H01/H02原证据及实质失效保持。只在确证可行且原许可满足时接管精确旧自动止盈；先封未发或可靠撤核，核实际撤中事实，旧责任可靠闭包后新合法轮。

正式责任入口：[ST-42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[PF-26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07)、[TR-11](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-11)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 行情、来源、图表

共享来源预算/兼容订阅，真实完成15m、有限内存和图表需求；显示不扩大正式起点。数据集本次真实新获取、固定1s正文及独立安全引用；原始质量与价格证据不冒用。

正式责任入口：[MK-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-09)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 正式判断与历史

一次原轮原子提交，任一Candidate保完整关键轮及依据，普通轮保必要状态/事实/进度；REAL/SH临时打印最多120完整块，BT零打印。动态keyset与SSE重读；受损/未知不造结果，合法结束后安全删除仅依对应责任。

正式责任入口：[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59)、[BT-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-16)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[SH-08](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-08)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 完整经济及止盈

固定B、完整C/q和真实净P、全部可信收费情景；FIXED单T，TRAILING原A/F/D或r，日常冻结/回吐及旧证据；J04方案B取消共同仿射历史H转换，新阶段/保留/结束/受限实际处理。

正式责任入口：[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37)、[ST-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38)～[ST-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45)、[TR-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-06)～[TR-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 公共资金与运行授权

公共资产来源及运行有证归属，本金实际授权，跨周期调资先减再增；结束盈利/旧净回款仅新周期初始化本金，外部流先未分配。原预占唯一，公共及运行两层资格，真实locked有证并集，缺证保影响。

正式责任入口：[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-13](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-13)、[PF-38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-38)～[PF-44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-44)、[TR-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05)～[TR-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-09)、[AC-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-04)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 公共BNB与真实费用

原币量一次、历史费值进入完整经济，不虚扣USDT或计入运行NAV；第一次可信公共基线、当前费用情景/真实支付、模型外事实保留及缺证限制；只展示实际公共储备、必要提示及活动费用。

正式责任入口：[MK-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-20)～[MK-22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22)、[PF-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07)、[PF-20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 独立NAV与风险

E0>0首锚，所属实际资产及未反映负担，排除公共BNB；合法资金流流前正v中性，非正不补资重置，合法零规模保原锚，旧周期冻结不回算。

正式责任入口：[PF-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)、[PF-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04)、[PF-09](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-09)、[PF-40](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### E05遗留订单与安全清理

原外部稳定订单/clientOrderId及实际未知责任，T待办、P保留、A来源；固定保留不是远端冻结，终态不等核清，本人Binance处理；独立ADJUST/COMPLETE及原子确认，明细安全删除与冻结摘要独立。

正式责任入口：[TR-23](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-23)～[TR-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27)、[TR-31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-31)、[PF-43](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43)～[PF-45](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45)、[AC-06](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06)～[AC-07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 来源、归属、影响和恢复

A真实R/C/G及T-PAGE→T-MERGE+PF-02待应用同事务→P T-ECON原根差额/回执→ACK；释放前锁再确认，旧ACK不清新影响；无Fill A直P；E03只真实证据受控归属，不任填余额；灾后独立解除不自动恢复其他保护。

正式责任入口：[AC-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01)～[AC-21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21)、[TR-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01)～[TR-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04)、[TR-35](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-35)～[TR-36](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-36)、[PF-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01)～[PF-04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04)、[PF-50](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 独立数据集与历史执行

全程序一个历史推进槽，确认固定各子run及独立数据集引用，历史钟/可信检查点/真实顺序，取消与异常四条件；实时优先不跳点，复现冲突保原结果；完整任务整体安全删除独立BT-08数据集删除。

正式责任入口：[BT-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01)～[BT-27](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[MK-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17)、[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 实时模拟周期

单symbol单活动资格，CREATE/START分离同资格，真实F/可能F及P早序实际保护，三许可各核，不补过去；SH-E01已START资金/未来B/容量，正常全未结与异常四条件，可靠释放资格；完整历史周期安全删除。

正式责任入口：[SH-01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01)～[SH-18](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18)、[TR-14](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14)～[TR-17](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17)、[MK-16](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16)、[ST-46](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46)～[ST-51](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51)、[PF-05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05)～[PF-19](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19)。仅使用现有公开接口和实际owner内部写入口；不能因共同导航新增跨私表读取、重复聚合主账本或统一运行生命周期。

### 4.16 共同事务与全序（保持现行SYSTEM/DATABASE）

- REAL：REAL_WRITE_INTERLOCK→原operation→P/S早序scope/control（P先S）→A来源/影响→T请求/事实→P公共及运行资金→实际logicalBuy/share/application/flow/source等稳定末端顺序。网络/文件/大计算不持短锁；M发布锁不调用下游。外部实际发送唯一边界、Claim可靠提交与内存Permit连续持真实门至H/退出；网络发送在既有边界之外。T-ACCEPT与P唯一预占/容量同库原子。
- BT：原operation/key→必要全程序唯一历史槽→task/run→数据集引用头→S gate→T→P→末端。文件门先于DB，DB不等待文件。独立历史时钟、检查点、确定原顺序，实时优先不跳点；数据集删除、复现冲突及任务整体历史删除分别核真实依赖。
- SH：原operation/轮/事实→必要symbol活动头/周期→P早序保护→S→T→P→末端。实际F/可能F、三许可独立；不以计划时刻替代真实时钟，不补过去。
- 实际空key排他；等待后新RC语句重新读取，可靠封闭旧执行路径与查询不到相互独立。原身份同内容可靠复用，内容冲突拒绝；COMMIT未知不等失败或可重复；重启不重新Claim/Permit，迟到真实事实不丢。可靠原子组中的事实、效果/进度/回执按既有合同提交，不能先假定效果完成。
- N3：A来源观察与T-PAGE；T-MERGE与PF-02待应用影响原子；P T-ECON原根实际修订差额和回执原子；释放前锁再ACK，旧ACK不消新待应用；无Fill A直P。原可靠已应用分量不重复入账。费用、真实来源及资金归属缺证仍保独立责任。
- 整体模拟历史删除采用普通同库原子或必要有界原操作；精确slice效果和进度同事务，最终原回执/墓碑可靠；未知、受损、未闭合和必要复现证据不擅清，其他用途/公共共享来源不误删。P04-A01不新增通用删除平台。
- GET/HEAD/SSE只读；真实操作经现有owner及准确scope/修订/原对象/本人授权。公共首页按实际owner组合，不冒称多独立读的全局原子快照。旧页/旧周期不操作新周期；有界分页、失败/未知/缺证和已可靠原结果分开。BT无打印，REAL/SH的临时PrintBlock与正式关键历史分开。现行HTTP/SSE与Java签名、表/字段不改。
- B-01～04 P0、B05及原N1/N2/N3、SEC/H-A、实际GCM、文件、真实PG空键/RC/锁/事务/未知恢复、精度、来源质量、时钟、模拟私有API/凭据/真实出口零调用、性能/资源/SSE、真实账户门槛均保留。以上是设计合同及责任定位，不是工程证据。

## 5. 原验收/NOTE完整保护与移除条件

69详细场景原入口为 [Market README](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/README.md) 27项及 [Strategy README](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/README.md) 42项；原语义、失败断言和验收行全部保护。P05-2需逐场景、V01～20、X01～31、精确示例与下列NOTE及所有其他原技术待验形成准确现行映射，保留原编号/原义务；R09、J04、P04-A01等最新已确认预期取代处写明具体替代，不得恢复旧语义或关闭D。原P0与真实启用门槛不因设计合入解除。

| NOTE | 固定原位置 | 原记录（保留） | 处理 |
| --- | --- | --- | --- |
| R07 NOTE-01 | [L1289](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1289) | R07 NOTE-01 \| 原历史：H历史证据精简可能降低复杂转换可用性；J04已取消转换算法，实际影响/必要历史、阶段及精度/缺证/恢复与资源待验保留（原NOTE不删除） | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R07 NOTE-02 | [L1290](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1290) | R07 NOTE-02 \| 原轮防重复、Backtest 检查点及 Shadow 时序栅栏仍需可靠实现 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R07 NOTE-03 | [L1291](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1291) | R07 NOTE-03 \| 实际存储、写入及回测性能改善程度须实测 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R07 NOTE-04 | [L1292](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1292) | R07 NOTE-04 \| 临时打印窗口、消息丢失处理及展示与业务执行隔离须实际验证 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R08 NOTE-01 | [L1649](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1649) | R08 NOTE-01 \| 源策略删除不影响活动运行的实际独立性及并发安全须验证 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R08 NOTE-02 | [L1650](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1650) | R08 NOTE-02 \| 快照统计、已删除来源查询及跨模块公开依赖须验证 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R08 NOTE-03 | [L1651](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1651) | R08 NOTE-03 \| Backtest 固定配置、排队期间配置隔离及可信恢复须验证 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R08 NOTE-04 | [L1652](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1652) | R08 NOTE-04 \| Shadow、Backtest 整体运行删除机制留 P04 单独决议，本次不改变现行留存 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R09 NOTE-01 | [L1987](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1987) | R09 NOTE-01 \| 单一 T 在正式判断、价格反算、发送前精确保护之间的一致性须验证 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R09 NOTE-02 | [L1988](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1988) | R09 NOTE-02 \| 部分成交及经济更正后的原保护对应关系须在 P03 详细落实 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R09 NOTE-03 | [L1989](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1989) | R09 NOTE-03 \| R05 止损与 R09 固定止盈的定价、接管及许可隔离须验证 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| R09 NOTE-04 | [L1990](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L1990) | R09 NOTE-04 \| 新旧配置语义、不可变快照及三用途固定配置兼容须验证 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| E05-N01 | [L2405](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2405) | E05-N01 \| 结束交接、冻结汇总、预占转移、活动资格及回执原子性；旧发送与并发事实边界 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| E05-N02 | [L2406](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2406) | E05-N02 \| Binance 稳定订单身份、实际查询覆盖、partial、取消、费用及支付能力，未知发送/查无 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| E05-N03 | [L2407](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2407) | E05-N03 \| 交易所冻结与原保留不双扣，实际消耗/回款/公共 BNB 不重复应用，超责任保护 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| E05-N04 | [L2408](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2408) | E05-N04 \| 历史删除后原事实隔离、防重复、来源接续、授权资格，能否彻底清理逐笔安全依据 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| E05-N05 | [L2409](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2409) | E05-N05 \| 人工确认、额度解除、待办删除及未知结果、重启、故障恢复 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F01-N01 | [L2415](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2415) | F01-N01 \| 同交易对名称唯一、归属不可变、并发创建/编辑/删除及同名新身份 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F01-N02 | [L2416](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2416) | F01-N02 \| 后端拒绝跨交易对应用、复制、比较及错误对象归属 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F01-N03 | [L2417](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2417) | F01-N03 \| 同交易对三个用途固定配置、独立计算/控制及可信恢复 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F01-N04 | [L2418](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2418) | F01-N04 \| 源删除及周期清理隔离其他用途、交易对、共享依据及公共责任 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F02-N01 | [L2424](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2424) | F02-N01 \| 多交易对行情身份、时间根、来源版本及合法固定输入隔离 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F02-N02 | [L2425](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2425) | F02-N02 \| 需求建立/共享/释放、重启恢复、避免重复订阅及下载 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F02-N03 | [L2426](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2426) | F02-N03 \| 单交易对 30 天窗口、全程序总资源上界、历史与实时竞争 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F02-N04 | [L2427](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2427) | F02-N04 \| 独立行情故障、共享来源限制、执行前价格/质量复核 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F02-N05 | [L2428](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2428) | F02-N05 \| 公共 BNB 价格共享、费历史时点、独立 NAV 及结束证据边界 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F03-N01 | [L2434](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2434) | F03-N01 \| 数据集、策略、任务、子运行、订单、规则及前后端操作的交易对一致性 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F03-N02 | [L2435](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2435) | F03-N02 \| 全程序历史槽唯一性、多币种队列、故障释放及实时资源竞争 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F03-N03 | [L2436](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2436) | F03-N03 \| 各币种量价精度、费用单位、模拟成交及经济计算 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F03-N04 | [L2437](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2437) | F03-N04 \| 固定配置、历史时钟、活动引用、取消、可信恢复及复现冲突 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F03-N05 | [L2438](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2438) | F03-N05 \| 同币种页面查询、比较、原设置复用、复制及留存 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F03-N06 | [L2439](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2439) | F03-N06 \| 模拟路径真实私有账户、凭据、资金及订单出口调用为零 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F04-N01 | [L2445](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2445) | F04-N01 \| 每交易对单活动周期唯一性、初始化/启动/结束及未知结果竞争 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F04-N02 | [L2446](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2446) | F04-N02 \| REAL、Shadow 及不同交易对的配置、资金、控制和计算隔离 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F04-N03 | [L2447](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2447) | F04-N03 \| 多周期实时行情共享、资源竞争及合法观察/迟到事实顺序 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F04-N04 | [L2448](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2448) | F04-N04 \| 模拟量价精度、费用、成交、资金调整、占用及精确经济 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F04-N05 | [L2449](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2449) | F04-N05 \| 单周期生命周期、独立恢复、正常/异常结束、准确资格释放及留存 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F04-N06 | [L2450](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2450) | F04-N06 \| 界面/术语统一、查询与打印隔离、模拟真实私有及订单出口调用为零 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N01 | [L2456](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2456) | F05-N01 \| 真实复合身份含交易所/环境/稳定账户/symbol/orderId/tradeId、原 clientOrderId 及周期归属；同一账户环境 clientOrderId 不复用，不能仅按 symbol/当前周期归属。遗留单、外单及新单竞争仍核反向订单、STP、实际占用及交易规则；无证不猜互不影响 \| P03 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N02 | [L2457](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2457) | F05-N02 \| B01/B03/MC-01/E02：真实 USDT、各运行所属现金/本金/盈利、未分配及可授权资金区分。新周期专用资金只在初始化本金授权使用，已初始化待启动也属活动周期；释放原本金可授权活动或新周期，结束盈利及旧持仓/卖单净回款仅新周期，不绕道活动盈利、不按比例分摊差额 \| P03 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N03 | [L2458](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2458) | F05-N03 \| B02 一份预占、运行及公共两层资格；真实 locked 与同一预占可证并集。统一 REAL 门及原操作→scope/control→Account 来源/影响→Trading 请求/事实→Portfolio 公共及运行资本→logicalBuy/share/application/flow；同层按稳定身份顺序、不逆序补锁、变集合重新固定；网络/大计算门外。无需资金仲裁器 \| P03 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N04 | [L2459](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2459) | F05-N04 \| C/D 公共 BNB 原币数量仅一次扣、历史等值计完整经济、不虚扣 USDT、不直接进入运行 NAV；当前储备不保证未来收费，核全部可信收费情景/上界及支付能力。模型外真实费可能影响其他资产/运行，按实际影响保事实与保护 \| P02/P03 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N05 | [L2460](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2460) | F05-N05 \| N3 覆盖实际受影响资产、外单及未知请求；T-PAGE→T-MERGE→T-ECON→准确 ACK 无待交空窗，任何可靠新事实及时使实际依赖旧头失效，旧 ACK 不清新修订。混用保护、凭据换钥/停用/安全解绑核全部活动 REAL 及遗留责任，结束周期或停用不等于核清/解绑；无需全局 READY \| P03 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N06 | [L2461](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2461) | F05-N06 \| E05 可靠结束封闭、摘要冻结、原占用/资产及责任交接、活动资格和回执；同真实根/已应用分量不得因移入公共范围或删除旧明细重新应用，不漏真实公共影响、不丢来源及防重依据。待办与历史清理独立，缺证保必要原记录/暂缓清理；E05-N01～N05 全留 \| P03/P05 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N07 | [L2462](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2462) | F05-N07 \| A02 同源唯一本人会话、多工作窗口复用及异常重复窗口保护；后端 symbol/purpose/run/对象/修订隔离，旧周期页面不能操作新周期，Shadow 不触达 REAL，GET/SSE/会话恢复不授交易许可；不增窗口锁平台 \| P02～P05 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| F05-N08 | [L2463](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2463) | F05-N08 \| 程序总内存、CPU、连接、事务、磁盘、SSE/打印/历史块及来源预算有界；实时必要业务优先，资源不足不冒称就绪。REAL/Shadow 分别 Human 恢复，Backtest 可信续跑；备份与灾后恢复不得遗漏公共/旧责任 \| P02～P05 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| P02-PRE-N01 | [L2469](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2469) | P02-PRE-N01 \| R01～R09 相关冲突旧表述、状态及验收完整替换（后续兼核多币种最终决议） | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| P02-PRE-N02 | [L2470](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2470) | P02-PRE-N02 \| 行情缓存、固定证据与正式合法起点隔离 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| P02-PRE-N03 | [L2471](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2471) | P02-PRE-N03 \| 普通判断精简后必要状态、可信进度及原轮防重复 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| P02-PRE-N04 | [L2472](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2472) | P02-PRE-N04 \| 策略库、快照及机会事实查询不形成反向依赖 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| P02-PRE-N05 | [L2473](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2473) | P02-PRE-N05 \| 完整经济、费用、止盈止损执行及J04真实阶段经济证据为P03联合责任；原取消转换不再实施，工程待验 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |
| P02-PRE-N06 | [L2474](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#L2474) | P02-PRE-N06 \| 模拟固定配置、可信恢复、整体运行删除留 P04 | 原义务完整保留；P05-2精确验收映射、技术待验未执行。 |

**移除判定**：R01～R10与P04-A01当前一律KEEP_PENDING。108项责任定位并不构成验收逐项闭合。只有P05-2精确覆盖无丢失，P05-3完整候选重放并复核实际主定义足以独立表达全部现行规则、原NOTE及验收/引用已可靠转移，且Human明确认可和授权后，才可按原PENDING移除原则删除相应条款/文件。历史决议和历史审核链接固定原SHA而非指向变化的临时正文；任何未闭合条款、引用或实质差异均阻止相应移除。不得因完成P05-1或P05-2提前宣布整体HUMAN_PASS。

## 6. 固定文件与实际功能锚点证据

52份读取内容的Git blob按UTF-8重算与固定Tree一致。原50份V4正式文件与根文件如下。验收列是原行首匹配次数，包含27次既有重复映射；去重后3063个编号，不把映射计作新增验收。详细表锚点90个table-*中table-design为导航，实际89表。

| 文件 | 原Blob | UTF-8字节 | 功能锚点 | 验收行首 |
| --- | --- | ---: | ---: | ---: |
| docs/V4.0/00-README.md | `98098bb65efd99aa6220831b4331f4aa029f3cbb` | 20719 | 0 | 0 |
| docs/V4.0/01-INDEX.md | `003148229f00e02e866061f6aaff67c6a3283706` | 7665 | 0 | 0 |
| docs/V4.0/02-SYSTEM.md | `70020e09a727a44d091a246f4342b6b307fee3b9` | 79891 | 0 | 0 |
| docs/V4.0/03-DATABASE.md | `dc79164c0d170d01927a3c8373dc54cb246c3517` | 550918 | 0 | 0 |
| docs/V4.0/04-DEVELOPMENT.md | `d4373b5aa6f14f2329acf2bed2ae26258769ae2b` | 75601 | 0 | 0 |
| docs/V4.0/05-PENDING.md | `8932eb5ff9e1bcba240a6744bc52cbe908ae799a` | 241456 | 0 | 0 |
| docs/V4.0/06-WORKFLOW.md | `41cf4adffd87a0e50574d713b5f71ef71ebf0242` | 436896 | 0 | 0 |
| README.md | `05b3ba6a9b61041c29b4b4ad53c43f2933c72bc4` | 2951 | 0 | 0 |
| AGENTS.md | `6639ea8aed39f31c1d5e3ace6655b0122a872038` | 3777 | 0 | 0 |
| docs/V4.0/modules/market/README.md | `cfa82feb8728490efae26ed2a93db10b22bf4ca8` | 11632 | 0 | 0 |
| docs/V4.0/modules/market/CHART.md | `1259dcf89d215ffc76f9cbbca252efa65bb2d523` | 33546 | 6 | 24 |
| docs/V4.0/modules/market/INPUT.md | `7a7b42e0e0550b9e7dfa76e9b83036d8b0a52107` | 59801 | 5 | 28 |
| docs/V4.0/modules/market/SOURCE.md | `6c9d778a28d20c8174c3f49f8bc74cbf91971511` | 60390 | 6 | 29 |
| docs/V4.0/modules/market/PRICE.md | `67ea17267e3cdef649e8e7b7e860c9ecbcfed763` | 52626 | 5 | 27 |
| docs/V4.0/modules/strategy/README.md | `c0cc1410343c904882a667628fad28c2fb4b279f` | 34038 | 0 | 0 |
| docs/V4.0/modules/strategy/CONFIG.md | `fdeccaae4b021cbd16f6c3d9412b3c2ec92c6c37` | 62788 | 10 | 35 |
| docs/V4.0/modules/strategy/APPLICATION.md | `177e2708da3074c50155440b96537a3b010219b4` | 66735 | 7 | 30 |
| docs/V4.0/modules/strategy/CONTROL.md | `92a3d0115d92f2458d7b63f92e2e557562278d8d` | 129815 | 7 | 56 |
| docs/V4.0/modules/strategy/BUY.md | `82217a3bf57c0a87d92ecb3618c61af8e53be90d` | 109695 | 13 | 78 |
| docs/V4.0/modules/strategy/TAKE-PROFIT.md | `605c3860968be344f0cb36b01f651495e28d3ad1` | 80868 | 4 | 51 |
| docs/V4.0/modules/strategy/STOP-LOSS.md | `10d2c6cadb4196e7160b97125934d5013ab9fdaf` | 72063 | 4 | 46 |
| docs/V4.0/modules/strategy/EVALUATION.md | `e6b9a1e52afb5598eb1599fb057350b268973979` | 120527 | 6 | 92 |
| docs/V4.0/modules/strategy/HISTORY.md | `0b1eee86d1095d8b9115e079651d471eeadd954a` | 71744 | 8 | 70 |
| docs/V4.0/modules/account/README.md | `500cedd604dc8735917ac67c3f02de9d7f3d7451` | 34035 | 0 | 0 |
| docs/V4.0/modules/account/RECONCILIATION.md | `4bbec88e053030babef92fb490c81d3fc8a11835` | 156765 | 6 | 204 |
| docs/V4.0/modules/account/SECURITY.md | `d2b0e116df031af3a316e71e55830bf4a2b949f2` | 157794 | 9 | 230 |
| docs/V4.0/modules/account/SOURCE.md | `00cba7c55b249b4e50a09fda1d02945d19d271a3` | 96999 | 6 | 146 |
| docs/V4.0/modules/portfolio/README.md | `67d0a25b86580404e81f9742fcd027e434ce940a` | 19044 | 0 | 0 |
| docs/V4.0/modules/portfolio/CAPITAL.md | `96b5f673ee492e880fcd577d7302066c48abb99b` | 90418 | 7 | 85 |
| docs/V4.0/modules/portfolio/DECISION-INPUT.md | `6ed3cd024adfa2a4c8a647ce8d883240f87fe93c` | 107441 | 5 | 97 |
| docs/V4.0/modules/portfolio/ECONOMICS.md | `584369246d44957e087309599a817ae5b4281396` | 181813 | 18 | 236 |
| docs/V4.0/modules/portfolio/LIFECYCLE.md | `64063ab1623d7ffc5ca0d411a613c6cce1d435d6` | 164603 | 7 | 170 |
| docs/V4.0/modules/portfolio/POSITION.md | `cfa0a7f2ab4a264a08b8ea1b4401475c7e0fae08` | 52042 | 6 | 69 |
| docs/V4.0/modules/portfolio/QUERY.md | `ba2a6809d9beec303fdb16392081ac2941e6c6cb` | 75851 | 5 | 94 |
| docs/V4.0/modules/portfolio/RISK.md | `92b518c269e499401d36a1604155a4ac9eef85cd` | 31666 | 3 | 36 |
| docs/V4.0/modules/trading/README.md | `a581bef13a8401bb30745d7220c784b1f7f0dce8` | 16082 | 0 | 0 |
| docs/V4.0/modules/trading/FACTS.md | `41792bf3a741837d89905f2bf001dd1657452c44` | 28473 | 4 | 37 |
| docs/V4.0/modules/trading/EXECUTION.md | `55c6634b3cc1e69608b70677b028b0e9367540ca` | 285100 | 11 | 288 |
| docs/V4.0/modules/trading/SIMULATION.md | `5841b0dec10a35d6a3e85f239449566540714f3c` | 140735 | 4 | 153 |
| docs/V4.0/modules/trading/ACCOUNT-BINDING.md | `94261bac1a6ac26112c4db6bfd2b5e33fea20d3c` | 31622 | 2 | 44 |
| docs/V4.0/modules/trading/LEGACY.md | `b893c2a59cef1f51e76b499e50fb0519cd9ab996` | 58078 | 3 | 76 |
| docs/V4.0/modules/trading/LIFECYCLE.md | `d0eb61fa2c805c121d7f57f62641374f4d525323` | 153847 | 7 | 168 |
| docs/V4.0/modules/trading/QUERY.md | `c160dc3a0a72cffe0dd52d43f808f927eacacf06` | 77795 | 6 | 116 |
| docs/V4.0/modules/backtest/README.md | `e5cab4b022d315217208011608aa72d87ce33785` | 5388 | 0 | 0 |
| docs/V4.0/modules/backtest/DATASET.md | `aaaa898f9d587dcd9c10d66a974601a69fe36a97` | 52718 | 9 | 57 |
| docs/V4.0/modules/backtest/TASK.md | `d5b09467b90cdfdae46be387e8ce412a538fe158` | 22449 | 6 | 25 |
| docs/V4.0/modules/backtest/EXECUTION.md | `7a1749294df59895f22048d7a466d255a3127e7e` | 38565 | 6 | 38 |
| docs/V4.0/modules/backtest/RESULT.md | `bd42d6b94429f7b77db8c01b1838d1cf900e8e72` | 31509 | 6 | 47 |
| docs/V4.0/modules/shadow/README.md | `3fcf0311465a797c43aa12e3c68372cc7592c8a9` | 4449 | 0 | 0 |
| docs/V4.0/modules/shadow/CYCLE.md | `4785fdd866bc3b92ea4583293d85edf3c0d3cdff` | 25547 | 7 | 27 |
| docs/V4.0/modules/shadow/EXECUTION.md | `bee274b980061102cfc68a2f13b936f917952139` | 41807 | 6 | 42 |
| docs/V4.0/modules/shadow/RESULT.md | `146eb9e90e72bdb1b35900ce6b58e12e4ecdc6a9` | 27909 | 5 | 39 |

实际235项功能的目标原路径、锚点、位置如下，Blob见上表。

| ID | 固定真实位置 |
| --- | --- |
| AC-01 | [docs/V4.0/modules/account/SOURCE.md:22](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-01) |
| AC-02 | [docs/V4.0/modules/account/SECURITY.md:25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-02) |
| AC-03 | [docs/V4.0/modules/account/SECURITY.md:101](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-03) |
| AC-04 | [docs/V4.0/modules/account/SOURCE.md:91](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-04) |
| AC-05 | [docs/V4.0/modules/account/SOURCE.md:204](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-05) |
| AC-06 | [docs/V4.0/modules/account/RECONCILIATION.md:20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-06) |
| AC-07 | [docs/V4.0/modules/account/RECONCILIATION.md:159](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-07) |
| AC-08 | [docs/V4.0/modules/account/SECURITY.md:229](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-08) |
| AC-09 | [docs/V4.0/modules/account/SECURITY.md:377](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-09) |
| AC-10 | [docs/V4.0/modules/account/RECONCILIATION.md:307](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-10) |
| AC-11 | [docs/V4.0/modules/account/RECONCILIATION.md:445](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-11) |
| AC-12 | [docs/V4.0/modules/account/SECURITY.md:559](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-12) |
| AC-13 | [docs/V4.0/modules/account/SECURITY.md:625](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-13) |
| AC-14 | [docs/V4.0/modules/account/SECURITY.md:674](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-14) |
| AC-15 | [docs/V4.0/modules/account/SECURITY.md:720](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-15) |
| AC-16 | [docs/V4.0/modules/account/SECURITY.md:765](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SECURITY.md#ac-16) |
| AC-17 | [docs/V4.0/modules/account/SOURCE.md:372](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-17) |
| AC-18 | [docs/V4.0/modules/account/SOURCE.md:422](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-18) |
| AC-19 | [docs/V4.0/modules/account/RECONCILIATION.md:635](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-19) |
| AC-20 | [docs/V4.0/modules/account/RECONCILIATION.md:744](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/RECONCILIATION.md#ac-20) |
| AC-21 | [docs/V4.0/modules/account/SOURCE.md:480](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/account/SOURCE.md#ac-21) |
| BT-01 | [docs/V4.0/modules/backtest/DATASET.md:62](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-01) |
| BT-02 | [docs/V4.0/modules/backtest/DATASET.md:86](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-02) |
| BT-03 | [docs/V4.0/modules/backtest/DATASET.md:109](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-03) |
| BT-04 | [docs/V4.0/modules/backtest/DATASET.md:143](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-04) |
| BT-05 | [docs/V4.0/modules/backtest/DATASET.md:213](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-05) |
| BT-06 | [docs/V4.0/modules/backtest/DATASET.md:231](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-06) |
| BT-07 | [docs/V4.0/modules/backtest/DATASET.md:281](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-07) |
| BT-08 | [docs/V4.0/modules/backtest/DATASET.md:307](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-08) |
| BT-09 | [docs/V4.0/modules/backtest/DATASET.md:345](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/DATASET.md#bt-09) |
| BT-10 | [docs/V4.0/modules/backtest/TASK.md:41](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-10) |
| BT-11 | [docs/V4.0/modules/backtest/TASK.md:64](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-11) |
| BT-12 | [docs/V4.0/modules/backtest/TASK.md:86](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-12) |
| BT-13 | [docs/V4.0/modules/backtest/TASK.md:109](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-13) |
| BT-14 | [docs/V4.0/modules/backtest/TASK.md:124](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-14) |
| BT-15 | [docs/V4.0/modules/backtest/TASK.md:140](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/TASK.md#bt-15) |
| BT-16 | [docs/V4.0/modules/backtest/EXECUTION.md:25](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-16) |
| BT-17 | [docs/V4.0/modules/backtest/EXECUTION.md:56](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-17) |
| BT-18 | [docs/V4.0/modules/backtest/EXECUTION.md:125](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-18) |
| BT-19 | [docs/V4.0/modules/backtest/EXECUTION.md:155](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-19) |
| BT-20 | [docs/V4.0/modules/backtest/EXECUTION.md:178](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-20) |
| BT-21 | [docs/V4.0/modules/backtest/EXECUTION.md:199](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/EXECUTION.md#bt-21) |
| BT-22 | [docs/V4.0/modules/backtest/RESULT.md:21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-22) |
| BT-23 | [docs/V4.0/modules/backtest/RESULT.md:80](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-23) |
| BT-24 | [docs/V4.0/modules/backtest/RESULT.md:104](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-24) |
| BT-25 | [docs/V4.0/modules/backtest/RESULT.md:129](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-25) |
| BT-26 | [docs/V4.0/modules/backtest/RESULT.md:145](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-26) |
| BT-27 | [docs/V4.0/modules/backtest/RESULT.md:163](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/backtest/RESULT.md#bt-27) |
| MK-01 | [docs/V4.0/modules/market/CHART.md:34](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-01) |
| MK-02 | [docs/V4.0/modules/market/CHART.md:146](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-02) |
| MK-03 | [docs/V4.0/modules/market/CHART.md:228](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-03) |
| MK-04 | [docs/V4.0/modules/market/CHART.md:253](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-04) |
| MK-05 | [docs/V4.0/modules/market/CHART.md:285](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-05) |
| MK-06 | [docs/V4.0/modules/market/CHART.md:317](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/CHART.md#mk-06) |
| MK-07 | [docs/V4.0/modules/market/SOURCE.md:33](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-07) |
| MK-08 | [docs/V4.0/modules/market/SOURCE.md:102](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-08) |
| MK-09 | [docs/V4.0/modules/market/SOURCE.md:161](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-09) |
| MK-10 | [docs/V4.0/modules/market/SOURCE.md:182](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-10) |
| MK-11 | [docs/V4.0/modules/market/SOURCE.md:241](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-11) |
| MK-12 | [docs/V4.0/modules/market/SOURCE.md:321](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/SOURCE.md#mk-12) |
| MK-13 | [docs/V4.0/modules/market/INPUT.md:32](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-13) |
| MK-14 | [docs/V4.0/modules/market/INPUT.md:105](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-14) |
| MK-15 | [docs/V4.0/modules/market/INPUT.md:183](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-15) |
| MK-16 | [docs/V4.0/modules/market/INPUT.md:267](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-16) |
| MK-17 | [docs/V4.0/modules/market/INPUT.md:386](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/INPUT.md#mk-17) |
| MK-18 | [docs/V4.0/modules/market/PRICE.md:82](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-18) |
| MK-19 | [docs/V4.0/modules/market/PRICE.md:127](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-19) |
| MK-20 | [docs/V4.0/modules/market/PRICE.md:166](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-20) |
| MK-21 | [docs/V4.0/modules/market/PRICE.md:205](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-21) |
| MK-22 | [docs/V4.0/modules/market/PRICE.md:300](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/market/PRICE.md#mk-22) |
| PF-01 | [docs/V4.0/modules/portfolio/ECONOMICS.md:31](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-01) |
| PF-02 | [docs/V4.0/modules/portfolio/ECONOMICS.md:122](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-02) |
| PF-03 | [docs/V4.0/modules/portfolio/ECONOMICS.md:184](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-03) |
| PF-04 | [docs/V4.0/modules/portfolio/ECONOMICS.md:279](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-04) |
| PF-05 | [docs/V4.0/modules/portfolio/CAPITAL.md:29](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-05) |
| PF-06 | [docs/V4.0/modules/portfolio/CAPITAL.md:76](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-06) |
| PF-07 | [docs/V4.0/modules/portfolio/CAPITAL.md:131](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-07) |
| PF-08 | [docs/V4.0/modules/portfolio/CAPITAL.md:176](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-08) |
| PF-09 | [docs/V4.0/modules/portfolio/CAPITAL.md:224](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-09) |
| PF-10 | [docs/V4.0/modules/portfolio/CAPITAL.md:279](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-10) |
| PF-11 | [docs/V4.0/modules/portfolio/POSITION.md:24](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-11) |
| PF-12 | [docs/V4.0/modules/portfolio/POSITION.md:69](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-12) |
| PF-13 | [docs/V4.0/modules/portfolio/POSITION.md:121](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-13) |
| PF-14 | [docs/V4.0/modules/portfolio/POSITION.md:168](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-14) |
| PF-15 | [docs/V4.0/modules/portfolio/POSITION.md:232](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-15) |
| PF-16 | [docs/V4.0/modules/portfolio/POSITION.md:286](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/POSITION.md#pf-16) |
| PF-17 | [docs/V4.0/modules/portfolio/RISK.md:21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-17) |
| PF-18 | [docs/V4.0/modules/portfolio/RISK.md:84](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-18) |
| PF-19 | [docs/V4.0/modules/portfolio/RISK.md:129](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/RISK.md#pf-19) |
| PF-20 | [docs/V4.0/modules/portfolio/ECONOMICS.md:323](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-20) |
| PF-21 | [docs/V4.0/modules/portfolio/ECONOMICS.md:376](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-21) |
| PF-22 | [docs/V4.0/modules/portfolio/ECONOMICS.md:430](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-22) |
| PF-23 | [docs/V4.0/modules/portfolio/ECONOMICS.md:479](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-23) |
| PF-24 | [docs/V4.0/modules/portfolio/ECONOMICS.md:533](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-24) |
| PF-25 | [docs/V4.0/modules/portfolio/ECONOMICS.md:593](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-25) |
| PF-26 | [docs/V4.0/modules/portfolio/ECONOMICS.md:660](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-26) |
| PF-27 | [docs/V4.0/modules/portfolio/ECONOMICS.md:723](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-27) |
| PF-28 | [docs/V4.0/modules/portfolio/ECONOMICS.md:781](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-28) |
| PF-29 | [docs/V4.0/modules/portfolio/ECONOMICS.md:845](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-29) |
| PF-30 | [docs/V4.0/modules/portfolio/ECONOMICS.md:906](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-30) |
| PF-31 | [docs/V4.0/modules/portfolio/ECONOMICS.md:945](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-31) |
| PF-32 | [docs/V4.0/modules/portfolio/ECONOMICS.md:1000](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-32) |
| PF-33 | [docs/V4.0/modules/portfolio/DECISION-INPUT.md:116](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-33) |
| PF-34 | [docs/V4.0/modules/portfolio/DECISION-INPUT.md:210](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-34) |
| PF-35 | [docs/V4.0/modules/portfolio/DECISION-INPUT.md:322](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-35) |
| PF-36 | [docs/V4.0/modules/portfolio/DECISION-INPUT.md:384](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-36) |
| PF-37 | [docs/V4.0/modules/portfolio/DECISION-INPUT.md:450](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/DECISION-INPUT.md#pf-37) |
| PF-38 | [docs/V4.0/modules/portfolio/CAPITAL.md:338](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/CAPITAL.md#pf-38) |
| PF-39 | [docs/V4.0/modules/portfolio/LIFECYCLE.md:21](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-39) |
| PF-40 | [docs/V4.0/modules/portfolio/LIFECYCLE.md:81](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-40) |
| PF-41 | [docs/V4.0/modules/portfolio/LIFECYCLE.md:147](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-41) |
| PF-42 | [docs/V4.0/modules/portfolio/LIFECYCLE.md:246](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-42) |
| PF-43 | [docs/V4.0/modules/portfolio/LIFECYCLE.md:332](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-43) |
| PF-44 | [docs/V4.0/modules/portfolio/LIFECYCLE.md:427](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-44) |
| PF-45 | [docs/V4.0/modules/portfolio/LIFECYCLE.md:521](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/LIFECYCLE.md#pf-45) |
| PF-46 | [docs/V4.0/modules/portfolio/QUERY.md:47](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-46) |
| PF-47 | [docs/V4.0/modules/portfolio/QUERY.md:100](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-47) |
| PF-48 | [docs/V4.0/modules/portfolio/QUERY.md:155](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-48) |
| PF-49 | [docs/V4.0/modules/portfolio/QUERY.md:208](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-49) |
| PF-50 | [docs/V4.0/modules/portfolio/ECONOMICS.md:1082](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/ECONOMICS.md#pf-50) |
| PF-51 | [docs/V4.0/modules/portfolio/QUERY.md:309](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/portfolio/QUERY.md#pf-51) |
| SH-01 | [docs/V4.0/modules/shadow/CYCLE.md:44](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-01) |
| SH-02 | [docs/V4.0/modules/shadow/CYCLE.md:59](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-02) |
| SH-03 | [docs/V4.0/modules/shadow/CYCLE.md:76](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-03) |
| SH-04 | [docs/V4.0/modules/shadow/CYCLE.md:96](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-04) |
| SH-05 | [docs/V4.0/modules/shadow/CYCLE.md:118](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-05) |
| SH-06 | [docs/V4.0/modules/shadow/CYCLE.md:133](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-06) |
| SH-07 | [docs/V4.0/modules/shadow/CYCLE.md:150](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/CYCLE.md#sh-07) |
| SH-08 | [docs/V4.0/modules/shadow/EXECUTION.md:36](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-08) |
| SH-09 | [docs/V4.0/modules/shadow/EXECUTION.md:55](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-09) |
| SH-10 | [docs/V4.0/modules/shadow/EXECUTION.md:97](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-10) |
| SH-11 | [docs/V4.0/modules/shadow/EXECUTION.md:125](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-11) |
| SH-12 | [docs/V4.0/modules/shadow/EXECUTION.md:151](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-12) |
| SH-13 | [docs/V4.0/modules/shadow/EXECUTION.md:178](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/EXECUTION.md#sh-13) |
| SH-14 | [docs/V4.0/modules/shadow/RESULT.md:20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-14) |
| SH-15 | [docs/V4.0/modules/shadow/RESULT.md:38](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-15) |
| SH-16 | [docs/V4.0/modules/shadow/RESULT.md:88](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-16) |
| SH-17 | [docs/V4.0/modules/shadow/RESULT.md:137](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-17) |
| SH-18 | [docs/V4.0/modules/shadow/RESULT.md:154](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/shadow/RESULT.md#sh-18) |
| ST-01 | [docs/V4.0/modules/strategy/CONFIG.md:42](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-01) |
| ST-02 | [docs/V4.0/modules/strategy/CONFIG.md:90](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-02) |
| ST-03 | [docs/V4.0/modules/strategy/CONFIG.md:113](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-03) |
| ST-04 | [docs/V4.0/modules/strategy/CONFIG.md:271](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-04) |
| ST-05 | [docs/V4.0/modules/strategy/CONFIG.md:298](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-05) |
| ST-06 | [docs/V4.0/modules/strategy/CONFIG.md:326](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-06) |
| ST-07 | [docs/V4.0/modules/strategy/CONFIG.md:365](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-07) |
| ST-08 | [docs/V4.0/modules/strategy/CONFIG.md:429](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-08) |
| ST-09 | [docs/V4.0/modules/strategy/CONFIG.md:481](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-09) |
| ST-10 | [docs/V4.0/modules/strategy/CONFIG.md:514](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONFIG.md#st-10) |
| ST-11 | [docs/V4.0/modules/strategy/APPLICATION.md:54](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-11) |
| ST-12 | [docs/V4.0/modules/strategy/APPLICATION.md:98](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-12) |
| ST-13 | [docs/V4.0/modules/strategy/APPLICATION.md:237](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-13) |
| ST-14 | [docs/V4.0/modules/strategy/APPLICATION.md:330](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-14) |
| ST-15 | [docs/V4.0/modules/strategy/APPLICATION.md:359](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-15) |
| ST-16 | [docs/V4.0/modules/strategy/APPLICATION.md:382](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-16) |
| ST-17 | [docs/V4.0/modules/strategy/APPLICATION.md:406](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/APPLICATION.md#st-17) |
| ST-18 | [docs/V4.0/modules/strategy/CONTROL.md:95](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-18) |
| ST-19 | [docs/V4.0/modules/strategy/CONTROL.md:170](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-19) |
| ST-20 | [docs/V4.0/modules/strategy/CONTROL.md:205](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-20) |
| ST-21 | [docs/V4.0/modules/strategy/CONTROL.md:286](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-21) |
| ST-22 | [docs/V4.0/modules/strategy/CONTROL.md:350](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-22) |
| ST-23 | [docs/V4.0/modules/strategy/CONTROL.md:408](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-23) |
| ST-24 | [docs/V4.0/modules/strategy/CONTROL.md:451](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/CONTROL.md#st-24) |
| ST-25 | [docs/V4.0/modules/strategy/BUY.md:149](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-25) |
| ST-26 | [docs/V4.0/modules/strategy/BUY.md:205](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-26) |
| ST-27 | [docs/V4.0/modules/strategy/BUY.md:244](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-27) |
| ST-28 | [docs/V4.0/modules/strategy/BUY.md:278](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-28) |
| ST-29 | [docs/V4.0/modules/strategy/BUY.md:308](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-29) |
| ST-30 | [docs/V4.0/modules/strategy/BUY.md:343](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-30) |
| ST-31 | [docs/V4.0/modules/strategy/BUY.md:504](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-31) |
| ST-32 | [docs/V4.0/modules/strategy/BUY.md:540](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-32) |
| ST-33 | [docs/V4.0/modules/strategy/BUY.md:572](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-33) |
| ST-34 | [docs/V4.0/modules/strategy/BUY.md:610](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-34) |
| ST-35 | [docs/V4.0/modules/strategy/BUY.md:645](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-35) |
| ST-36 | [docs/V4.0/modules/strategy/BUY.md:711](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-36) |
| ST-37 | [docs/V4.0/modules/strategy/BUY.md:749](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/BUY.md#st-37) |
| ST-38 | [docs/V4.0/modules/strategy/TAKE-PROFIT.md:152](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-38) |
| ST-39 | [docs/V4.0/modules/strategy/TAKE-PROFIT.md:203](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-39) |
| ST-40 | [docs/V4.0/modules/strategy/TAKE-PROFIT.md:287](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-40) |
| ST-41 | [docs/V4.0/modules/strategy/TAKE-PROFIT.md:367](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/TAKE-PROFIT.md#st-41) |
| ST-42 | [docs/V4.0/modules/strategy/STOP-LOSS.md:83](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-42) |
| ST-43 | [docs/V4.0/modules/strategy/STOP-LOSS.md:152](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-43) |
| ST-44 | [docs/V4.0/modules/strategy/STOP-LOSS.md:223](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-44) |
| ST-45 | [docs/V4.0/modules/strategy/STOP-LOSS.md:295](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/STOP-LOSS.md#st-45) |
| ST-46 | [docs/V4.0/modules/strategy/EVALUATION.md:37](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-46) |
| ST-47 | [docs/V4.0/modules/strategy/EVALUATION.md:121](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-47) |
| ST-48 | [docs/V4.0/modules/strategy/EVALUATION.md:219](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-48) |
| ST-49 | [docs/V4.0/modules/strategy/EVALUATION.md:333](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-49) |
| ST-50 | [docs/V4.0/modules/strategy/EVALUATION.md:469](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-50) |
| ST-51 | [docs/V4.0/modules/strategy/EVALUATION.md:573](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/EVALUATION.md#st-51) |
| ST-52 | [docs/V4.0/modules/strategy/HISTORY.md:83](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-52) |
| ST-53 | [docs/V4.0/modules/strategy/HISTORY.md:143](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-53) |
| ST-54 | [docs/V4.0/modules/strategy/HISTORY.md:187](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-54) |
| ST-55 | [docs/V4.0/modules/strategy/HISTORY.md:230](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-55) |
| ST-56 | [docs/V4.0/modules/strategy/HISTORY.md:270](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-56) |
| ST-57 | [docs/V4.0/modules/strategy/HISTORY.md:305](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-57) |
| ST-58 | [docs/V4.0/modules/strategy/HISTORY.md:330](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-58) |
| ST-59 | [docs/V4.0/modules/strategy/HISTORY.md:385](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/strategy/HISTORY.md#st-59) |
| TR-01 | [docs/V4.0/modules/trading/FACTS.md:20](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-01) |
| TR-02 | [docs/V4.0/modules/trading/FACTS.md:95](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-02) |
| TR-03 | [docs/V4.0/modules/trading/FACTS.md:151](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-03) |
| TR-04 | [docs/V4.0/modules/trading/FACTS.md:202](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/FACTS.md#tr-04) |
| TR-05 | [docs/V4.0/modules/trading/EXECUTION.md:34](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-05) |
| TR-06 | [docs/V4.0/modules/trading/EXECUTION.md:202](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-06) |
| TR-07 | [docs/V4.0/modules/trading/EXECUTION.md:264](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-07) |
| TR-08 | [docs/V4.0/modules/trading/EXECUTION.md:353](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-08) |
| TR-09 | [docs/V4.0/modules/trading/EXECUTION.md:452](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-09) |
| TR-10 | [docs/V4.0/modules/trading/EXECUTION.md:575](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-10) |
| TR-11 | [docs/V4.0/modules/trading/EXECUTION.md:665](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-11) |
| TR-12 | [docs/V4.0/modules/trading/EXECUTION.md:768](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-12) |
| TR-13 | [docs/V4.0/modules/trading/EXECUTION.md:956](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-13) |
| TR-14 | [docs/V4.0/modules/trading/SIMULATION.md:34](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-14) |
| TR-15 | [docs/V4.0/modules/trading/SIMULATION.md:207](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-15) |
| TR-16 | [docs/V4.0/modules/trading/SIMULATION.md:343](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-16) |
| TR-17 | [docs/V4.0/modules/trading/SIMULATION.md:479](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/SIMULATION.md#tr-17) |
| TR-18 | [docs/V4.0/modules/trading/LIFECYCLE.md:26](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-18) |
| TR-19 | [docs/V4.0/modules/trading/LIFECYCLE.md:123](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-19) |
| TR-20 | [docs/V4.0/modules/trading/LIFECYCLE.md:199](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-20) |
| TR-21 | [docs/V4.0/modules/trading/LIFECYCLE.md:314](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-21) |
| TR-22 | [docs/V4.0/modules/trading/LIFECYCLE.md:421](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-22) |
| TR-23 | [docs/V4.0/modules/trading/LEGACY.md:15](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-23) |
| TR-24 | [docs/V4.0/modules/trading/LEGACY.md:101](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-24) |
| TR-25 | [docs/V4.0/modules/trading/LEGACY.md:188](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LEGACY.md#tr-25) |
| TR-26 | [docs/V4.0/modules/trading/LIFECYCLE.md:536](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-26) |
| TR-27 | [docs/V4.0/modules/trading/LIFECYCLE.md:663](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/LIFECYCLE.md#tr-27) |
| TR-28 | [docs/V4.0/modules/trading/QUERY.md:65](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-28) |
| TR-29 | [docs/V4.0/modules/trading/QUERY.md:121](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-29) |
| TR-30 | [docs/V4.0/modules/trading/QUERY.md:175](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-30) |
| TR-31 | [docs/V4.0/modules/trading/QUERY.md:229](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-31) |
| TR-32 | [docs/V4.0/modules/trading/QUERY.md:289](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-32) |
| TR-33 | [docs/V4.0/modules/trading/ACCOUNT-BINDING.md:56](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/ACCOUNT-BINDING.md#tr-33) |
| TR-34 | [docs/V4.0/modules/trading/ACCOUNT-BINDING.md:105](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/ACCOUNT-BINDING.md#tr-34) |
| TR-35 | [docs/V4.0/modules/trading/EXECUTION.md:1172](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-35) |
| TR-36 | [docs/V4.0/modules/trading/EXECUTION.md:1254](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/EXECUTION.md#tr-36) |
| TR-37 | [docs/V4.0/modules/trading/QUERY.md:354](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/modules/trading/QUERY.md#tr-37) |

## 7. 必要C类完整修订候选（不是当前写入授权）

145条候选替换，包括分组扫描得到141条、INDEX导航插入1条、根入口3条。均为后续合入候选。精确原文/hash/位置用于核对和重放；不可按旧行号盲改。历史批次真实记录保持，历史链接固定原父版本；未改业务算法、签名、表或验收。对于现行引用，PENDING尚未移除前不得先实施；实际P05-3以完成P05-2的新Blob重新核准每处属于现行规则还是历史来源，避免把历史记录改写成新决议。条件不成立时保持现行原文。长行仅替换明确原子串，核整行hash及其余字符一致。

### C-001 docs/V4.0/00-README.md:5

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`c59001805c33f875c6da53f3ec69d6cdc4a1c5e8`。
- 类型：现行入口候选。

原文：
~~~~text
> V4-P01 原共同基础 `HUMAN_PASS` 历史保留；本次按已确认 R01～R10 完成共同基础定向更新，经 Codex 独立审核 `PASS_WITH_NOTES`、N01/N02 最小修订及 ChatGPT 定点复核 PASS，Human 已正式确认本次定向更新 `HUMAN_PASS`。V4-R01～R10 保持 Human 已确认，按 [PENDING](05-PENDING.md#p01-integration) 记录部分落实及剩余责任，全部技术待验保留。P02 Market + Strategy 接口驱动式功能重编已完成并获Human授权迁入正式目录；Codex 对正式迁移基线独立审核 PASS_WITH_NOTES（0项新增P0/P1、3项P2）；三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS，详见 [WORKFLOW](06-WORKFLOW.md#p02-review-closeout)。V4 尚未完成整体验收，不是代码开发授权。
~~~~
替换全文：
~~~~text
> V4-P01 原共同基础 `HUMAN_PASS` 历史保留；本次按已确认 R01～R10 完成共同基础定向更新，经 Codex 独立审核 `PASS_WITH_NOTES`、N01/N02 最小修订及 ChatGPT 定点复核 PASS，Human 已正式确认本次定向更新 `HUMAN_PASS`。V4-R01～R10 保持 Human 已确认，按 [正式联合合同](01-INDEX.md#joint-contract-navigation) 记录部分落实及剩余责任，全部技术待验保留。P02 Market + Strategy 接口驱动式功能重编已完成并获Human授权迁入正式目录；Codex 对正式迁移基线独立审核 PASS_WITH_NOTES（0项新增P0/P1、3项P2）；三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS，详见 [WORKFLOW](06-WORKFLOW.md#p02-review-closeout)。V4 尚未完成整体验收，不是代码开发授权。
~~~~

### C-002 docs/V4.0/00-README.md:25

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`faecb07c51ab1ef229485110bbdfe2ce79366765`。
- 类型：现行入口候选。

原文：
~~~~text
| 正式模块与剩余责任 | [正式模块](01-INDEX.md#planned-modules) · [PENDING 落实位置](05-PENDING.md#p02-integration) |
~~~~
替换全文：
~~~~text
| 正式模块与剩余责任 | [正式模块](01-INDEX.md#planned-modules) · [PENDING 落实位置](01-INDEX.md#joint-contract-navigation) |
~~~~

### C-003 docs/V4.0/00-README.md:32

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`6d8b996dff89d14908e55a6a40e243ef1b06e4a0`。
- 类型：现行入口候选。

原文：
~~~~text
- [PENDING｜待落实决议](05-PENDING.md)：当前讨论及已确认但尚未完整进入正式正文的事项；编制、审核先核相关决议。
~~~~
替换全文：
~~~~text
- [PENDING｜待落实决议](01-INDEX.md#joint-contract-navigation)：当前讨论及已确认但尚未完整进入正式正文的事项；编制、审核先核相关决议。
~~~~

### C-004 docs/V4.0/00-README.md:37

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`be0daa88c10f4ac8758f66c9059419ac47f2e390`。
- 类型：现行入口候选。

原文：
~~~~text
- [R10｜多交易对独立运行与公共账户架构](05-PENDING.md#r10)：总体架构、公共资金与 BNB、独立 NAV、周期结束与遗留责任、模拟及技术待验。
~~~~
替换全文：
~~~~text
- [R10｜多交易对独立运行与公共账户架构](01-INDEX.md#joint-contract-navigation)：总体架构、公共资金与 BNB、独立 NAV、周期结束与遗留责任、模拟及技术待验。
~~~~

### C-005 docs/V4.0/00-README.md:41

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`773c0cda98a55000f6255996ee29787acf13f925`。
- 类型：现行入口候选。

原文：
~~~~text
V4 按阶段继承并展开该设计，未完成范围仍按 V3 批准合同约束。例外仅为 [PENDING](05-PENDING.md) 中 Human 已明确确认且尚未落实的准确变更范围，其相冲突旧规则暂由对应已确认条款替代；DISCUSSING/CANDIDATE 不覆盖已批准内容，部分落实事项按该文件标明的正式位置和剩余范围读取。P02 正式设计在原准确验收范围内 HUMAN_PASS，独立审核原结论 PASS_WITH_NOTES；P03在固定验收基线的正式设计及P02定向合入范围内 HUMAN_PASS，详见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)；未完整落实范围仍保留 PENDING 的已确认规则及其有效性。V4 最终手册须自足，历史资料仅用于核对与追溯。
~~~~
替换全文：
~~~~text
V4 按阶段继承并展开该设计，未完成范围仍按 V3 批准合同约束。例外仅为 [正式联合合同](01-INDEX.md#joint-contract-navigation) 中 Human 已明确确认且尚未落实的准确变更范围，其相冲突旧规则暂由对应已确认条款替代；DISCUSSING/CANDIDATE 不覆盖已批准内容，部分落实事项按该文件标明的正式位置和剩余范围读取。P02 正式设计在原准确验收范围内 HUMAN_PASS，独立审核原结论 PASS_WITH_NOTES；P03在固定验收基线的正式设计及P02定向合入范围内 HUMAN_PASS，详见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)；未完整落实范围仍保留 PENDING 的已确认规则及其有效性。V4 最终手册须自足，历史资料仅用于核对与追溯。
~~~~

### C-006 docs/V4.0/00-README.md:110

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`6448cc8dfd6a8bde5caee48cb00770148c3f93a9`。
- 类型：现行入口候选。

原文：
~~~~text
9. **临时决议集中管理。** 新需求、候选规则和已确认待落实事项统一进入 [PENDING](05-PENDING.md)，采用稳定 V4-Rxx 编号、状态索引和独立章节；同一事项维护最新内容，实质变更须重新确认。未确认事项只阻断实际依赖范围。按阶段纳入所属正式正文，更新冲突规则、数据及验收，经覆盖核对及相应验收后移除该项；没有待落实事项时可删除临时文件及导航，未来需要时再建立。具体生效及维护规则以 PENDING 为准，不在 README 重复业务决议。多交易对架构现统一按 PENDING 的 R10 及定向更新的 R01～R09 读取，不另设第二套有效设计。
~~~~
替换全文：
~~~~text
9. **临时决议集中管理。** 新需求、候选规则和已确认待落实事项统一进入 [正式联合合同](01-INDEX.md#joint-contract-navigation)，采用稳定 V4-Rxx 编号、状态索引和独立章节；同一事项维护最新内容，实质变更须重新确认。未确认事项只阻断实际依赖范围。按阶段纳入所属正式正文，更新冲突规则、数据及验收，经覆盖核对及相应验收后移除该项；没有待落实事项时可删除临时文件及导航，未来需要时再建立。具体生效及维护规则以 PENDING 为准，不在 README 重复业务决议。多交易对架构现统一按 PENDING 的 R10 及定向更新的 R01～R09 读取，不另设第二套有效设计。
~~~~

### C-007 docs/V4.0/00-README.md:164

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`a11e8580efe249df2c9fd61974c5c1fa9a10ca30`。
- 类型：现行入口候选。

原文：
~~~~text
| V4-R01～R10 | Human 已确认；现均为 `PARTIALLY_INTEGRATED`，P01共同基础及P02适用部分已编制并获验收，完整规则、正式落实位置及剩余责任见 [PENDING](05-PENDING.md#p01-integration)。P02 两模块及适用基础设计已正式迁移并获Human验收 HUMAN_PASS，独立审核原结论 PASS_WITH_NOTES；不扩大至未编制owner及未执行工程验证。P03适用正式设计已获Human验收HUMAN_PASS，P03/P04设计阶段HUMAN_PASS，原工程待验及P05/P06联合责任保持；不删除决议，不关闭技术待验。 |
~~~~
替换全文：
~~~~text
| V4-R01～R10 | Human 已确认；现均为 `PARTIALLY_INTEGRATED`，P01共同基础及P02适用部分已编制并获验收，完整规则、正式落实位置及剩余责任见 [正式联合合同](01-INDEX.md#joint-contract-navigation)。P02 两模块及适用基础设计已正式迁移并获Human验收 HUMAN_PASS，独立审核原结论 PASS_WITH_NOTES；不扩大至未编制owner及未执行工程验证。P03适用正式设计已获Human验收HUMAN_PASS，P03/P04设计阶段HUMAN_PASS，原工程待验及P05/P06联合责任保持；不删除决议，不关闭技术待验。 |
~~~~

### C-008 docs/V4.0/00-README.md:184

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`3cacbd89c949f5dc054c9ee10c2ca38df77922bc`。
- 类型：现行入口候选。

原文：
~~~~text
- V4-R01～R10 已获 Human 确认；完整有效规则、原设计调整范围、分阶段落实责任及技术待验统一维护于 [PENDING](05-PENDING.md)。正式设计编制前核相关决议，全部适用正文和验收落实并核对后移除对应事项；README 不保留重复业务决议。
~~~~
替换全文：
~~~~text
- V4-R01～R10 已获 Human 确认；完整有效规则、原设计调整范围、分阶段落实责任及技术待验统一维护于 [正式联合合同](01-INDEX.md#joint-contract-navigation)。正式设计编制前核相关决议，全部适用正文和验收落实并核对后移除对应事项；README 不保留重复业务决议。
~~~~

### C-009 docs/V4.0/00-README.md:190

- 原Blob：`98098bb65efd99aa6220831b4331f4aa029f3cbb`；原行SHA1（Git blob）：`bc8f2164c8864b6159de95835e7310fffd4fabb5`。
- 类型：现行入口候选。

原文：
~~~~text
- [P04-A01](05-PENDING.md#p04-a01)方案A已HUMAN_CONFIRMED，实际整体历史删除已纳入[共同规则](02-SYSTEM.md#simulation-history-deletion)及两模块功能，未结束/未知/受损未解及必要冲突证据不删；独立审核及定点复核已完成，原工程待验保持。
~~~~
替换全文：
~~~~text
- [P04-A01](02-SYSTEM.md#simulation-history-deletion)方案A已HUMAN_CONFIRMED，实际整体历史删除已纳入[共同规则](02-SYSTEM.md#simulation-history-deletion)及两模块功能，未结束/未知/受损未解及必要冲突证据不删；独立审核及定点复核已完成，原工程待验保持。
~~~~

### C-010 docs/V4.0/01-INDEX.md:18

- 原Blob：`003148229f00e02e866061f6aaff67c6a3283706`；原行SHA1（Git blob）：`083819322191e75b3bd107c6f92fc2fa5a68b310`。
- 类型：现行入口候选。

原文：
~~~~text
| [PENDING](05-PENDING.md) | 决议及尚未落实的责任；不是已落实功能的第二套正文 |
~~~~
替换全文：
~~~~text
| [正式联合合同](01-INDEX.md#joint-contract-navigation) | 决议及尚未落实的责任；不是已落实功能的第二套正文 |
~~~~

### C-011 docs/V4.0/01-INDEX.md:75

- 原Blob：`003148229f00e02e866061f6aaff67c6a3283706`；原行SHA1（Git blob）：`d9c15beb3add04e45518da65e21719ba5911d59d`。
- 类型：现行入口候选。

原文：
~~~~text
[已验收 P01 位置](05-PENDING.md#p01-integration) · [P02 落实与剩余责任](05-PENDING.md#p02-integration) · [R10](05-PENDING.md#r10) · [P03 数据责任](04-DEVELOPMENT.md#p03-data-detail)
~~~~
替换全文：
~~~~text
[已验收 P01 位置](01-INDEX.md#joint-contract-navigation) · [P02 落实与剩余责任](01-INDEX.md#joint-contract-navigation) · [R10](01-INDEX.md#joint-contract-navigation) · [P03 数据责任](04-DEVELOPMENT.md#p03-data-detail)
~~~~

### C-012 docs/V4.0/02-SYSTEM.md:5

- 原Blob：`70020e09a727a44d091a246f4342b6b307fee3b9`；原行SHA1（Git blob）：`100a1ddc560d6abd2bbd1db67e4bb8b69454f59e`。
- 类型：现行入口候选。

原文：
~~~~text
> 原 P01 共同基础 HUMAN_PASS 历史保留；本次 R01～R10 共同系统合同定向更新已获 Human 验收 `HUMAN_PASS`，独立审核及收口记录见 [README](00-README.md#current-work)。P02 正式迁移 [Market](modules/market/README.md) 与 [Strategy](modules/strategy/README.md) 已按 Human 认可的技术设计标准迁入正式目录，Codex独立审核PASS_WITH_NOTES、三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS；P03 Account、Portfolio、Trading已按同一标准迁入正式模块；P04 Backtest/Shadow、P04-A01及既有M/P/S/T适用接缝已正式联合迁移，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)。本次补充共同技术表达及导航，不重新选择 P01 已验收业务/安全合同。本文件定义系统级合同，不预设全部 Java 类、SQL 或前端组件。尚未完整落实的模块规则见 [PENDING](05-PENDING.md)。全部技术待验保持，设计验收不代表工程或真实账户验证通过。
~~~~
替换全文：
~~~~text
> 原 P01 共同基础 HUMAN_PASS 历史保留；本次 R01～R10 共同系统合同定向更新已获 Human 验收 `HUMAN_PASS`，独立审核及收口记录见 [README](00-README.md#current-work)。P02 正式迁移 [Market](modules/market/README.md) 与 [Strategy](modules/strategy/README.md) 已按 Human 认可的技术设计标准迁入正式目录，Codex独立审核PASS_WITH_NOTES、三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS；P03 Account、Portfolio、Trading已按同一标准迁入正式模块；P04 Backtest/Shadow、P04-A01及既有M/P/S/T适用接缝已正式联合迁移，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)。本次补充共同技术表达及导航，不重新选择 P01 已验收业务/安全合同。本文件定义系统级合同，不预设全部 Java 类、SQL 或前端组件。尚未完整落实的模块规则见 [正式联合合同](01-INDEX.md#joint-contract-navigation)。全部技术待验保持，设计验收不代表工程或真实账户验证通过。
~~~~

### C-013 docs/V4.0/02-SYSTEM.md:163

- 原Blob：`70020e09a727a44d091a246f4342b6b307fee3b9`；原行SHA1（Git blob）：`648e096ca85fb4257feaedbcb0a9f131f072db28`。
- 类型：现行入口候选。

原文：
~~~~text
旧订单由本人在 Binance 处理，QSP 只按需核对并确认完成，不新增遗留发撤改、批量执行或专属轮询；常规公共核对与最终执行资格仍核所有可能影响受管资产的外单、未知请求及来源，不限活动 symbol。结束后的已证非受管事实只处理当前公共影响，不重算冻结成绩；实际影响活动运行则按原正确性合同处理。未知归属不能按当前 symbol 或查不到本地订单猜成外单。历史清理与结束分开，清理失败不撤销已结束状态。完整资金、结束摘要及 E05 详细规则按 [R01](05-PENDING.md#r01)、[R10](05-PENDING.md#r10-real-end)，现见[Portfolio REAL周期](modules/portfolio/LIFECYCLE.md#pf-39)、[Trading REAL生命周期](modules/trading/LIFECYCLE.md#tr-18)及[遗留责任](modules/trading/LEGACY.md#tr-23)。
~~~~
替换全文：
~~~~text
旧订单由本人在 Binance 处理，QSP 只按需核对并确认完成，不新增遗留发撤改、批量执行或专属轮询；常规公共核对与最终执行资格仍核所有可能影响受管资产的外单、未知请求及来源，不限活动 symbol。结束后的已证非受管事实只处理当前公共影响，不重算冻结成绩；实际影响活动运行则按原正确性合同处理。未知归属不能按当前 symbol 或查不到本地订单猜成外单。历史清理与结束分开，清理失败不撤销已结束状态。完整资金、结束摘要及 E05 详细规则按 [R01](01-INDEX.md#joint-real)、[R10](01-INDEX.md#joint-real)，现见[Portfolio REAL周期](modules/portfolio/LIFECYCLE.md#pf-39)、[Trading REAL生命周期](modules/trading/LIFECYCLE.md#tr-18)及[遗留责任](modules/trading/LEGACY.md#tr-23)。
~~~~

### C-014 docs/V4.0/02-SYSTEM.md:171

- 原Blob：`70020e09a727a44d091a246f4342b6b307fee3b9`；原行SHA1（Git blob）：`a435b21baff2a39e1ddf5565959ff7ed6dde2c8e`。
- 类型：现行入口候选。

原文：
~~~~text
REAL 与 Shadow 按准确运行各自持有运行/暂停主控制、独立买入和卖出开关（新运行默认双开）。运行且方向关闭只禁止相应新自动动作，双关仍合法正式观察及适用 H；暂停禁止新正式评估和新行情 H 推进。保持必要行情、风险/经济观察、既成事实、旧订单合法处理及未清责任。不存在 STOP 模式、专属 ONLY_NEW 自动撤单、全局启动/暂停、全局买卖开关或批量结束。人工卖出、单张取消、原保护确证失效安全撤核与止损接管按自身独立准入；暂停不授予或取消独立合法人工许可，客观禁写始终有效。Backtest 固定条件不新增运行中买卖开关。详细控制与止损/止盈语义见 [R03](05-PENDING.md#r03)、[R05](05-PENDING.md#r05)、[R09](05-PENDING.md#r09)。
~~~~
替换全文：
~~~~text
REAL 与 Shadow 按准确运行各自持有运行/暂停主控制、独立买入和卖出开关（新运行默认双开）。运行且方向关闭只禁止相应新自动动作，双关仍合法正式观察及适用 H；暂停禁止新正式评估和新行情 H 推进。保持必要行情、风险/经济观察、既成事实、旧订单合法处理及未清责任。不存在 STOP 模式、专属 ONLY_NEW 自动撤单、全局启动/暂停、全局买卖开关或批量结束。人工卖出、单张取消、原保护确证失效安全撤核与止损接管按自身独立准入；暂停不授予或取消独立合法人工许可，客观禁写始终有效。Backtest 固定条件不新增运行中买卖开关。详细控制与止损/止盈语义见 [R03](01-INDEX.md#joint-control)、[R05](01-INDEX.md#joint-stop-loss)、[R09](01-INDEX.md#joint-profit)。
~~~~

### C-015 docs/V4.0/02-SYSTEM.md:207

- 原Blob：`70020e09a727a44d091a246f4342b6b307fee3b9`；原行SHA1（Git blob）：`4ee557f1a3b693e6bedc4fb2c43ca0a1f44805da`。
- 类型：现行入口候选。

原文：
~~~~text
Portfolio 统一拥有公共实际资产归属及各运行经济；不创建各币种钱包、第二账本或公共第二份订单预占。实际余额、所属现金、本金分类、留存盈利、待分类、未分配、可授权量与占用必须区分。初始/追加授权只认领真实有证可用来源，活动运行只能使用本轮可信可周转本金。跨运行本金调整经合法减少原运行本金、再明确授权另一运行两个独立操作，不借资金、不自动划转、缩 B 或复投。结束周期留存盈利、退出管理的旧持仓/旧卖单可信净回款仅可授权新周期初始化本金；已初始化待启动不属此例外。原本金可靠释放可依法授权活动或新周期，活动留存盈利不得绕道复投。外部真实流先公共核归属，未分配流不自动改变运行 NAV；超出可信未分配或归属不明则记录并限制实际依赖，不按比例分摊。详细资格与来源分类见 [R10](05-PENDING.md#r10-funds)及[Portfolio资金](modules/portfolio/CAPITAL.md#pf-05)。
~~~~
替换全文：
~~~~text
Portfolio 统一拥有公共实际资产归属及各运行经济；不创建各币种钱包、第二账本或公共第二份订单预占。实际余额、所属现金、本金分类、留存盈利、待分类、未分配、可授权量与占用必须区分。初始/追加授权只认领真实有证可用来源，活动运行只能使用本轮可信可周转本金。跨运行本金调整经合法减少原运行本金、再明确授权另一运行两个独立操作，不借资金、不自动划转、缩 B 或复投。结束周期留存盈利、退出管理的旧持仓/旧卖单可信净回款仅可授权新周期初始化本金；已初始化待启动不属此例外。原本金可靠释放可依法授权活动或新周期，活动留存盈利不得绕道复投。外部真实流先公共核归属，未分配流不自动改变运行 NAV；超出可信未分配或归属不明则记录并限制实际依赖，不按比例分摊。详细资格与来源分类见 [R10](01-INDEX.md#joint-capital)及[Portfolio资金](modules/portfolio/CAPITAL.md#pf-05)。
~~~~

### C-016 docs/V4.0/02-SYSTEM.md:209

- 原Blob：`70020e09a727a44d091a246f4342b6b307fee3b9`；原行SHA1（Git blob）：`a27c97766bc8d4bd77663fae6170fdc06d67a914`。
- 类型：现行入口候选。

原文：
~~~~text
T-ACCEPT 和实际真实发送前按各自边界复核运行资金/容量/经济与公共实际余额、来源、占用及费用支付能力。真实执行仍核准确交易对/filters、相关反向单、STP、遗留/外单的实际占用及来源；专属账户或不同 symbol 不单独证明互不影响。一笔原责任一份预占；真实 locked 与同一原责任占用按可证并集，不能双扣或漏扣独立负担。已知超预占实际事实照存，未知按可能范围保护。遗留订单的原占用随责任交接公共范围，不产生第二冻结。公共 BNB 首次可信账户基线纳入，区分 free/locked 和未清负担；原币实际费用仅应用一次，不因创建/结束/清理周期重复认领，不建逐单 BNB 硬预占或自动补币。BNB 不足本身不阻断有证普通收费路径；全部可信可达收费情景、可靠上界、混合费及支付能力仍须核。完整经济历史费等值不虚扣 USDT；运行实际资产 NAV 排除公共 BNB，独立资金流按原精确中性及零规模/非正保护，完整利润、现金盈利与 NAV 不混用。详细经济见 [R10](05-PENDING.md#r10-bnb) 及 [独立 NAV](05-PENDING.md#r10-nav)及[Portfolio风险与NAV](modules/portfolio/RISK.md#pf-17)。无全局用户控制不取消共享客观保护。
~~~~
替换全文：
~~~~text
T-ACCEPT 和实际真实发送前按各自边界复核运行资金/容量/经济与公共实际余额、来源、占用及费用支付能力。真实执行仍核准确交易对/filters、相关反向单、STP、遗留/外单的实际占用及来源；专属账户或不同 symbol 不单独证明互不影响。一笔原责任一份预占；真实 locked 与同一原责任占用按可证并集，不能双扣或漏扣独立负担。已知超预占实际事实照存，未知按可能范围保护。遗留订单的原占用随责任交接公共范围，不产生第二冻结。公共 BNB 首次可信账户基线纳入，区分 free/locked 和未清负担；原币实际费用仅应用一次，不因创建/结束/清理周期重复认领，不建逐单 BNB 硬预占或自动补币。BNB 不足本身不阻断有证普通收费路径；全部可信可达收费情景、可靠上界、混合费及支付能力仍须核。完整经济历史费等值不虚扣 USDT；运行实际资产 NAV 排除公共 BNB，独立资金流按原精确中性及零规模/非正保护，完整利润、现金盈利与 NAV 不混用。详细经济见 [R10](01-INDEX.md#joint-fees) 及 [独立 NAV](01-INDEX.md#joint-nav)及[Portfolio风险与NAV](modules/portfolio/RISK.md#pf-17)。无全局用户控制不取消共享客观保护。
~~~~

### C-017 docs/V4.0/02-SYSTEM.md:536

- 原Blob：`70020e09a727a44d091a246f4342b6b307fee3b9`；原行SHA1（Git blob）：`8dfb47c07c68ca307e4f0d86b8218cef526c41b2`。
- 类型：现行入口候选。

原文：
~~~~text
Market 按实际需求及 symbol 建立、共享和释放合法兼容公开输入；恢复正式需求独立于图表。实际进入 Market 才准备最近 1000 个完成位置及当前形成根；按需普通内存窗口 30×24h（最多 2880 完成位置），优先本地已有内容，准确缺口；无需求可释放普通缓存，在用固定内容不受损。普通刷新/重挂/重连不隐式下载；每批历史及浏览器窗口有界，详细设计见 [Market](modules/market/INPUT.md#mk-15)（P02 设计阶段HUMAN_PASS），已确认规则仍见 [R06](05-PENDING.md#r06)。不把展示历史扩大为正式计算起点，公共 BNB 和非受管资产只按必要估值/费用/外部流需求取证，不建完整策略缓存。
~~~~
替换全文：
~~~~text
Market 按实际需求及 symbol 建立、共享和释放合法兼容公开输入；恢复正式需求独立于图表。实际进入 Market 才准备最近 1000 个完成位置及当前形成根；按需普通内存窗口 30×24h（最多 2880 完成位置），优先本地已有内容，准确缺口；无需求可释放普通缓存，在用固定内容不受损。普通刷新/重挂/重连不隐式下载；每批历史及浏览器窗口有界，详细设计见 [Market](modules/market/INPUT.md#mk-15)（P02 设计阶段HUMAN_PASS），已确认规则仍见 [R06](01-INDEX.md#joint-market)。不把展示历史扩大为正式计算起点，公共 BNB 和非受管资产只按必要估值/费用/外部流需求取证，不建完整策略缓存。
~~~~

### C-018 docs/V4.0/04-DEVELOPMENT.md:486

- 原Blob：`d4373b5aa6f14f2329acf2bed2ae26258769ae2b`；原行SHA1（Git blob）：`38ed41132e43f27b0e380edae5c43bd01af7faae`。
- 类型：现行入口候选。

原文：
~~~~text
P02 统一验收入口：[Market](modules/market/README.md#verification) 22功能/103项/27原场景；[Strategy](modules/strategy/README.md#verification) 59功能/436项/42原场景。全部539项NOT_EXECUTED，原69项详细场景及V/X保留。S02 A-01、S03 A-01、IND/SIG、120条、OPT-01/02最新规则见 [PENDING](05-PENDING.md#p02-current-confirmations)；原五组Strategy Java/23方法、Market三组/14方法保留。工程联测OPT-03必要变化及可信进度同事务（含证据变化）、OPT-04等价复用与调用数、OPT-05共享调度/固定计划及资源、OPT-07单一权威及轻量实现；不得以性能改善推断安全通过。实际PG故障、真实来源/经济及SSE重读收敛仍待验。 P03定向合入保原81/539/37HTTP及8组37方法、69场景/52NOTE，J04只准确替换已确认旧转换预期及引用，J08～J10附属验收归原P/T/A不重复计。[P03联合入口](modules/account/README.md#joint-closure)：109功能2194验收、84HTTP含5SSE、12组71方法（含S附属10）；全部NOT_EXECUTED，P03设计阶段HUMAN_PASS，准确设计验收范围及审核证据见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)；全部原工程验证责任仍开放。
~~~~
替换全文：
~~~~text
P02 统一验收入口：[Market](modules/market/README.md#verification) 22功能/103项/27原场景；[Strategy](modules/strategy/README.md#verification) 59功能/436项/42原场景。全部539项NOT_EXECUTED，原69项详细场景及V/X保留。S02 A-01、S03 A-01、IND/SIG、120条、OPT-01/02最新规则见 [正式联合合同](01-INDEX.md#joint-contract-navigation)；原五组Strategy Java/23方法、Market三组/14方法保留。工程联测OPT-03必要变化及可信进度同事务（含证据变化）、OPT-04等价复用与调用数、OPT-05共享调度/固定计划及资源、OPT-07单一权威及轻量实现；不得以性能改善推断安全通过。实际PG故障、真实来源/经济及SSE重读收敛仍待验。 P03定向合入保原81/539/37HTTP及8组37方法、69场景/52NOTE，J04只准确替换已确认旧转换预期及引用，J08～J10附属验收归原P/T/A不重复计。[P03联合入口](modules/account/README.md#joint-closure)：109功能2194验收、84HTTP含5SSE、12组71方法（含S附属10）；全部NOT_EXECUTED，P03设计阶段HUMAN_PASS，准确设计验收范围及审核证据见[P03正式验收记录](06-WORKFLOW.md#p03-human-pass)；全部原工程验证责任仍开放。
~~~~

### C-019 docs/V4.0/04-DEVELOPMENT.md:528

- 原Blob：`d4373b5aa6f14f2329acf2bed2ae26258769ae2b`；原行SHA1（Git blob）：`ad8ca8ef092353954fbc1901471af49470ca8674`。
- 类型：现行入口候选。

原文：
~~~~text
已验收共同合同与已编制模块按正式正文核对；[PENDING](05-PENDING.md) R01～R10 保留完整已确认规则、P02 编制位置及待验责任，P02已验收适用部分以正式正文为主，未完成的后续owner范围及原技术待验仍保留。本轮不关闭或删减任何项。R10 中 [40 项专项及 P02 前置 NOTE](05-PENDING.md#r10-verification) 保持原编号、内容和技术状态，以下仅定位验证责任，不复制一套 NOTE 账本。
~~~~
替换全文：
~~~~text
已验收共同合同与已编制模块按正式正文核对；[正式联合合同](01-INDEX.md#joint-contract-navigation) R01～R10 保留完整已确认规则、P02 编制位置及待验责任，P02已验收适用部分以正式正文为主，未完成的后续owner范围及原技术待验仍保留。本轮不关闭或删减任何项。R10 中 [40 项专项及 P02 前置 NOTE](04-DEVELOPMENT.md#decision-verification) 保持原编号、内容和技术状态，以下仅定位验证责任，不复制一套 NOTE 账本。
~~~~

### C-020 docs/V4.0/04-DEVELOPMENT.md:540

- 原Blob：`d4373b5aa6f14f2329acf2bed2ae26258769ae2b`；原行SHA1（Git blob）：`0a83026229727a4bba937b2d259a29e27d6ff198`。
- 类型：现行入口候选。

原文：
~~~~text
| P02-PRE-N01～N06 | P02 主体：旧冲突、输入隔离、必要状态/原轮防重、公开依赖；N05 P03 联合经济/执行/H，N06 P04 固定配置/可信恢复及[P04-A01](05-PENDING.md#p04-a01)整体历史删除已正式落实，见[BT-26/27](modules/backtest/RESULT.md#bt-26)及[SH-17/18](modules/shadow/RESULT.md#sh-17)，原技术待验保持；P05 收口。 |
~~~~
替换全文：
~~~~text
| P02-PRE-N01～N06 | P02 主体：旧冲突、输入隔离、必要状态/原轮防重、公开依赖；N05 P03 联合经济/执行/H，N06 P04 固定配置/可信恢复及[P04-A01](02-SYSTEM.md#simulation-history-deletion)整体历史删除已正式落实，见[BT-26/27](modules/backtest/RESULT.md#bt-26)及[SH-17/18](modules/shadow/RESULT.md#sh-17)，原技术待验保持；P05 收口。 |
~~~~

### C-021 docs/V4.0/06-WORKFLOW.md:12

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`a0c8208794b887b82ecdcd2e75d01e8a829b88c2`。
- 类型：现行入口候选。

原文：
~~~~text
- 正式资料：[00-README](00-README.md)、[01-INDEX](01-INDEX.md)、[SYSTEM](02-SYSTEM.md)、[DATABASE](03-DATABASE.md)、[DEVELOPMENT](04-DEVELOPMENT.md)、[PENDING](05-PENDING.md)。先读当前任务相关内容，不要求每轮机械通读整个仓库。
~~~~
替换全文：
~~~~text
- 正式资料：[00-README](00-README.md)、[01-INDEX](01-INDEX.md)、[SYSTEM](02-SYSTEM.md)、[DATABASE](03-DATABASE.md)、[DEVELOPMENT](04-DEVELOPMENT.md)、[正式联合合同](01-INDEX.md#joint-contract-navigation)。先读当前任务相关内容，不要求每轮机械通读整个仓库。
~~~~

### C-022 docs/V4.0/06-WORKFLOW.md:13

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`598d3f2b0350f3a8675b799731692fad65e9cc52`。
- 类型：现行入口候选。

原文：
~~~~text
- P01/P02原设计验收HUMAN_PASS保持；P03 J00～J10及MIG-1～5正式编制迁移获Human认可。首次Codex独立审核固定f30ae560f110653802ce7927cdc7620a78d69955为REWORK_REQUIRED（REV-01 P1/C、REV-02 P2/C），历史不改；[六文件最小修订](#p03-review-fix)固定2e389c07dae0ddfafd3932bba05aff7860abaa8f，独立定点复核PASS、ChatGPT交叉复核PASS及Human认可保持。[六实验定向吸纳](#p03-lab-absorption)固定45e20a7604eabd615156b23226f9ee77f5d2168f，Human认可；该目标独立增量复核REWORK_REQUIRED（INC-01 P1/C、INC-N01 P2/C），其余五实验及H-A PASS。[两文件最小收口](#p03-lab-inc-fix)固定1a2cf311451255a9389472aedd1f15f31aded33e，Human认可修订、Codex最终定点复核PASS及ChatGPT实际交叉复核PASS。Human于2026-12-08正式确认P03设计阶段HUMAN_PASS，固定设计验收基线1a2cf311451255a9389472aedd1f15f31aded33e；唯一正式验收记录见[P03 HUMAN_PASS](#p03-human-pass)。P04设计阶段亦已HUMAN_PASS，固定验收基线10487350128f7b4484bddd114131439d6a21393b，见[P04 HUMAN_PASS](#p04-human-pass)。全部工程NOT_EXECUTED，V4尚未整体验收，不自动启动P05/P06、Codex、代码或真实账户。正式入口见[总目录](01-INDEX.md)、[唯一DATABASE](03-DATABASE.md)、[验收](04-DEVELOPMENT.md#p03-verification)、[决议落点](05-PENDING.md#p03-integration)；[MIG-5迁移父基线完整历史](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/06-WORKFLOW.md)保持。
~~~~
替换全文：
~~~~text
- P01/P02原设计验收HUMAN_PASS保持；P03 J00～J10及MIG-1～5正式编制迁移获Human认可。首次Codex独立审核固定f30ae560f110653802ce7927cdc7620a78d69955为REWORK_REQUIRED（REV-01 P1/C、REV-02 P2/C），历史不改；[六文件最小修订](#p03-review-fix)固定2e389c07dae0ddfafd3932bba05aff7860abaa8f，独立定点复核PASS、ChatGPT交叉复核PASS及Human认可保持。[六实验定向吸纳](#p03-lab-absorption)固定45e20a7604eabd615156b23226f9ee77f5d2168f，Human认可；该目标独立增量复核REWORK_REQUIRED（INC-01 P1/C、INC-N01 P2/C），其余五实验及H-A PASS。[两文件最小收口](#p03-lab-inc-fix)固定1a2cf311451255a9389472aedd1f15f31aded33e，Human认可修订、Codex最终定点复核PASS及ChatGPT实际交叉复核PASS。Human于2026-12-08正式确认P03设计阶段HUMAN_PASS，固定设计验收基线1a2cf311451255a9389472aedd1f15f31aded33e；唯一正式验收记录见[P03 HUMAN_PASS](#p03-human-pass)。P04设计阶段亦已HUMAN_PASS，固定验收基线10487350128f7b4484bddd114131439d6a21393b，见[P04 HUMAN_PASS](#p04-human-pass)。全部工程NOT_EXECUTED，V4尚未整体验收，不自动启动P05/P06、Codex、代码或真实账户。正式入口见[总目录](01-INDEX.md)、[唯一DATABASE](03-DATABASE.md)、[验收](04-DEVELOPMENT.md#p03-verification)、[决议落点](01-INDEX.md#joint-contract-navigation)；[MIG-5迁移父基线完整历史](https://github.com/ddqqbb/qsp/blob/55a53827a6fac77d4669298df36f5e7a16420a54/docs/V4.0/06-WORKFLOW.md)保持。
~~~~

### C-023 docs/V4.0/06-WORKFLOW.md:201

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`da88851c07e2a54a1a15abd278706e7808017c6d`。
- 类型：现行入口候选。

原文：
~~~~text
| 决议状态 | R01～R10 HUMAN_CONFIRMED / PARTIALLY_INTEGRATED，原权威及全部技术待验保持；P04-A01 方案A HUMAN_CONFIRMED，已进入[共同正式合同](02-SYSTEM.md#simulation-history-deletion)、[P04-A01](05-PENDING.md#p04-a01)、BT-26/27及SH-17/18；不新增R11。 |
~~~~
替换全文：
~~~~text
| 决议状态 | R01～R10 HUMAN_CONFIRMED / PARTIALLY_INTEGRATED，原权威及全部技术待验保持；P04-A01 方案A HUMAN_CONFIRMED，已进入[共同正式合同](02-SYSTEM.md#simulation-history-deletion)、[P04-A01](02-SYSTEM.md#simulation-history-deletion)、BT-26/27及SH-17/18；不新增R11。 |
~~~~

### C-024 docs/V4.0/06-WORKFLOW.md:233

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`e37e95bbf7a7391fdfaf6b740807a06495a2b683`。
- 类型：历史引用固定。

原文：
~~~~text
| REV-02 P3/C | Strategy README原134行、DEVELOPMENT原540行、本文件原1333/1346行四处现行导航改为[P04-A01](05-PENDING.md#p04-a01)方案A已确认并正式落实至[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)，工程待验；不改原R08 NOTE-04、P02-PRE-N06及历史批次原话、不改删除合同。 |
~~~~
替换全文：
~~~~text
| REV-02 P3/C | Strategy README原134行、DEVELOPMENT原540行、本文件原1333/1346行四处现行导航改为[P04-A01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p04-a01)方案A已确认并正式落实至[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)，工程待验；不改原R08 NOTE-04、P02-PRE-N06及历史批次原话、不改删除合同。 |
~~~~

### C-025 docs/V4.0/06-WORKFLOW.md:1233

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`7d6be896e763a11f02bc1736781bc5437201f6b0`。
- 类型：历史引用固定。

原文：
~~~~text
现行导航：[Portfolio](modules/portfolio/README.md#functions)、[Trading](modules/trading/README.md#functions)、[Account](modules/account/README.md#functions)、[P03联合收口](modules/account/README.md#joint-closure)、[P03验收](04-DEVELOPMENT.md#p03-verification)、[决议正式落点](05-PENDING.md#p03-integration)、[全局核心ER](03-DATABASE.md#joint-core-er)。J04原专项[ST-41](modules/strategy/TAKE-PROFIT.md#st-41)，J08-5及J10-6 [CONTROL](modules/strategy/CONTROL.md#st-21-22-mixing-recovery)及[摘要](modules/strategy/CONTROL.md#st-18-control-summary)，J09十方法及J10-5灾后证据[Strategy实际参与](modules/strategy/CONTROL.md#real-runtime-participation)。
~~~~
替换全文：
~~~~text
现行导航：[Portfolio](modules/portfolio/README.md#functions)、[Trading](modules/trading/README.md#functions)、[Account](modules/account/README.md#functions)、[P03联合收口](modules/account/README.md#joint-closure)、[P03验收](04-DEVELOPMENT.md#p03-verification)、[决议正式落点](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p03-integration)、[全局核心ER](03-DATABASE.md#joint-core-er)。J04原专项[ST-41](modules/strategy/TAKE-PROFIT.md#st-41)，J08-5及J10-6 [CONTROL](modules/strategy/CONTROL.md#st-21-22-mixing-recovery)及[摘要](modules/strategy/CONTROL.md#st-18-control-summary)，J09十方法及J10-5灾后证据[Strategy实际参与](modules/strategy/CONTROL.md#real-runtime-participation)。
~~~~

### C-026 docs/V4.0/06-WORKFLOW.md:1364

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`d74d4987ba9fe75fbd1b97ebe1ad913588f06288`。
- 类型：历史引用固定。

原文：
~~~~text
| Backtest/Shadow | 固定配置、可信恢复、共同模拟及留存由P04正式承接；[P04-A01](05-PENDING.md#p04-a01)整体历史删除方案A已确认并落实至[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)，实际工程待验。 |
~~~~
替换全文：
~~~~text
| Backtest/Shadow | 固定配置、可信恢复、共同模拟及留存由P04正式承接；[P04-A01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p04-a01)整体历史删除方案A已确认并落实至[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)，实际工程待验。 |
~~~~

### C-027 docs/V4.0/06-WORKFLOW.md:1376

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`702d9a55661a9899bec01f0eefce98895922ec73`。
- 类型：历史引用固定。

原文：
~~~~text
- 原各批自检PASS_WITH_NOTES不是工程证据，所有验收NOT_EXECUTED。原R01～R10、52 NOTE、69详细场景、V-01～20/X-01～31、B-01～05/N1/N2/N3及全部原技术待验、S03-A01-NOTE-01～03、S04～S08已接受编制注意事项、R07/R08/R09 NOTE-01～04、F02-N01～05、F05-N04/N07/N08、全部40专项及P02-PRE-N01～06保持，见 [DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](05-PENDING.md)、[Market](modules/market/README.md#verification) 与 [Strategy](modules/strategy/README.md#closure) 和各功能实际验收。真实Unicode/SQL、精度、来源、独立盘口时效、真实账户、PG原子性/锁序/未知/旧执行者封闭、原事实与经济待交、原接纳/发送/撤核、时钟/调度/共享资源、分页/SSE/打印、备份及灾后均待工程证据。
~~~~
替换全文：
~~~~text
- 原各批自检PASS_WITH_NOTES不是工程证据，所有验收NOT_EXECUTED。原R01～R10、52 NOTE、69详细场景、V-01～20/X-01～31、B-01～05/N1/N2/N3及全部原技术待验、S03-A01-NOTE-01～03、S04～S08已接受编制注意事项、R07/R08/R09 NOTE-01～04、F02-N01～05、F05-N04/N07/N08、全部40专项及P02-PRE-N01～06保持，见 [DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md)、[Market](modules/market/README.md#verification) 与 [Strategy](modules/strategy/README.md#closure) 和各功能实际验收。真实Unicode/SQL、精度、来源、独立盘口时效、真实账户、PG原子性/锁序/未知/旧执行者封闭、原事实与经济待交、原接纳/发送/撤核、时钟/调度/共享资源、分页/SSE/打印、备份及灾后均待工程证据。
~~~~

### C-028 docs/V4.0/06-WORKFLOW.md:1377

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`9ed68695731b890aed7e3396894417f942896e7f`。
- 类型：历史引用固定。

原文：
~~~~text
- P03保真实经济/费用、原根与修订、买入快照/原请求条件可空、公共及运行资本锁序、遗留/清理/原责任、完整P/T/S/H、H阶段轻量化专项（J04 A-01方案B已确认及正式定向合入，独立审核及工程验证仍待）；P04保固定配置/数据集/历史槽/检查点/Shadow栅栏、模拟执行/恢复及[P04-A01](05-PENDING.md#p04-a01)已正式落实的整体历史删除（[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)），全部实际工程待验。不提前关闭。真实持久Fill→Portfolio→Strategy→Trading纵向验证，不用手拼DTO。
~~~~
替换全文：
~~~~text
- P03保真实经济/费用、原根与修订、买入快照/原请求条件可空、公共及运行资本锁序、遗留/清理/原责任、完整P/T/S/H、H阶段轻量化专项（J04 A-01方案B已确认及正式定向合入，独立审核及工程验证仍待）；P04保固定配置/数据集/历史槽/检查点/Shadow栅栏、模拟执行/恢复及[P04-A01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#p04-a01)已正式落实的整体历史删除（[BT-26/27](modules/backtest/RESULT.md#bt-26)、[SH-17/18](modules/shadow/RESULT.md#sh-17)），全部实际工程待验。不提前关闭。真实持久Fill→Portfolio→Strategy→Trading纵向验证，不用手拼DTO。
~~~~

### C-029 docs/V4.0/06-WORKFLOW.md:1421

- 原Blob：`41cf4adffd87a0e50574d713b5f71ef71ebf0242`；原行SHA1（Git blob）：`f53b7cdd399c0d64f96c0fe5b26b144e271f653b`。
- 类型：历史引用固定。

原文：
~~~~text
| MIG-N03 | 迁移前后实际比较69项详细场景、539项验收、52项NOTE及所有原技术待验，不仅比较数量 | 正式迁移539项验收行保护、69原场景64逐行一致/5项获准定向修订；52 NOTE、V20/X31/B5逐行一致。Codex报告实际逐项审核验收语义、原场景承接、原NOTE及技术责任；[DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](05-PENDING.md#r10-verification)及各模块责任保持。全部工程验收NOT_EXECUTED。 |
~~~~
替换全文：
~~~~text
| MIG-N03 | 迁移前后实际比较69项详细场景、539项验收、52项NOTE及所有原技术待验，不仅比较数量 | 正式迁移539项验收行保护、69原场景64逐行一致/5项获准定向修订；52 NOTE、V20/X31/B5逐行一致。Codex报告实际逐项审核验收语义、原场景承接、原NOTE及技术责任；[DEVELOPMENT](04-DEVELOPMENT.md#open-items)、[PENDING](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r10-verification)及各模块责任保持。全部工程验收NOT_EXECUTED。 |
~~~~

### C-030 docs/V4.0/modules/market/README.md:106

- 原Blob：`cfa82feb8728490efae26ed2a93db10b22bf4ca8`；原行SHA1（Git blob）：`8f5842f7e4eeb5741a37236e9b013762af191a34`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r06]: ../../05-PENDING.md#r06
~~~~
替换全文：
~~~~text
[r06]: ../../01-INDEX.md#joint-market
~~~~

### C-031 docs/V4.0/modules/market/README.md:107

- 原Blob：`cfa82feb8728490efae26ed2a93db10b22bf4ca8`；原行SHA1（Git blob）：`a051b427a329c3077e6a9276770de7ca39f93264`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[notes]: ../../05-PENDING.md#r10-verification
~~~~
替换全文：
~~~~text
[notes]: ../../04-DEVELOPMENT.md#decision-verification
~~~~

### C-032 docs/V4.0/modules/market/CHART.md:415

- 原Blob：`1259dcf89d215ffc76f9cbbca252efa65bb2d523`；原行SHA1（Git blob）：`8f5842f7e4eeb5741a37236e9b013762af191a34`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r06]: ../../05-PENDING.md#r06
~~~~
替换全文：
~~~~text
[r06]: ../../01-INDEX.md#joint-market
~~~~

### C-033 docs/V4.0/modules/market/INPUT.md:478

- 原Blob：`7a7b42e0e0550b9e7dfa76e9b83036d8b0a52107`；原行SHA1（Git blob）：`8f5842f7e4eeb5741a37236e9b013762af191a34`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r06]: ../../05-PENDING.md#r06
~~~~
替换全文：
~~~~text
[r06]: ../../01-INDEX.md#joint-market
~~~~

### C-034 docs/V4.0/modules/market/INPUT.md:479

- 原Blob：`7a7b42e0e0550b9e7dfa76e9b83036d8b0a52107`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-035 docs/V4.0/modules/market/INPUT.md:480

- 原Blob：`7a7b42e0e0550b9e7dfa76e9b83036d8b0a52107`；原行SHA1（Git blob）：`cbba4ff7d06390fff11db03bb154d078b1abfdd5`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r10]: ../../05-PENDING.md#r10
~~~~
替换全文：
~~~~text
[r10]: ../../01-INDEX.md#joint-contract-navigation
~~~~

### C-036 docs/V4.0/modules/market/INPUT.md:481

- 原Blob：`7a7b42e0e0550b9e7dfa76e9b83036d8b0a52107`；原行SHA1（Git blob）：`8b57237e7d4e694fdd5256a4ad4e3e3c8ba35538`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[bt]: ../../05-PENDING.md#f03
~~~~
替换全文：
~~~~text
[bt]: ../../01-INDEX.md#joint-backtest
~~~~

### C-037 docs/V4.0/modules/market/INPUT.md:484

- 原Blob：`7a7b42e0e0550b9e7dfa76e9b83036d8b0a52107`；原行SHA1（Git blob）：`a051b427a329c3077e6a9276770de7ca39f93264`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[notes]: ../../05-PENDING.md#r10-verification
~~~~
替换全文：
~~~~text
[notes]: ../../04-DEVELOPMENT.md#decision-verification
~~~~

### C-038 docs/V4.0/modules/market/SOURCE.md:490

- 原Blob：`6c9d778a28d20c8174c3f49f8bc74cbf91971511`；原行SHA1（Git blob）：`a051b427a329c3077e6a9276770de7ca39f93264`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[notes]: ../../05-PENDING.md#r10-verification
~~~~
替换全文：
~~~~text
[notes]: ../../04-DEVELOPMENT.md#decision-verification
~~~~

### C-039 docs/V4.0/modules/market/PRICE.md:151

- 原Blob：`67ea17267e3cdef649e8e7b7e860c9ecbcfed763`；原行SHA1（Git blob）：`1c6937969518882883693fc75d808788d69c55e1`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
Trading 的原完整合同见[固定批准 V3][trading]，R05/R09的变更范围按[已确认决议][r05]、[完整经济][r09]。原合法请求量价及保护不因普通行情更新自动撤改；具体定价/接纳/费用及安全撤核在P03展开。这里不将“价有效”写成“订单可发”。
~~~~
替换全文：
~~~~text
Trading 的原完整合同见[固定批准 V3][trading]，R05/R09的变更范围按[已确认决议][r05]、[完整经济][r09]。原合法请求量价及保护不因普通行情更新自动撤改；具体定价、接纳、费用及安全撤核见[PF-26～32](../portfolio/ECONOMICS.md#pf-26)、[TR-05～09](../trading/EXECUTION.md#tr-05)、[TR-11～13](../trading/EXECUTION.md#tr-11)。这里不将“价有效”写成“订单可发”。
~~~~

### C-040 docs/V4.0/modules/market/PRICE.md:397

- 原Blob：`67ea17267e3cdef649e8e7b7e860c9ecbcfed763`；原行SHA1（Git blob）：`284ec10267a773859b2ed5fed6375c35b1ec795e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r05]: ../../05-PENDING.md#r05
~~~~
替换全文：
~~~~text
[r05]: ../../01-INDEX.md#joint-stop-loss
~~~~

### C-041 docs/V4.0/modules/market/PRICE.md:398

- 原Blob：`67ea17267e3cdef649e8e7b7e860c9ecbcfed763`；原行SHA1（Git blob）：`49f00fa02d5cf4f0bb0fa938cb7f3e262b2a7372`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r09]: ../../05-PENDING.md#r09
~~~~
替换全文：
~~~~text
[r09]: ../../01-INDEX.md#joint-profit
~~~~

### C-042 docs/V4.0/modules/market/PRICE.md:399

- 原Blob：`67ea17267e3cdef649e8e7b7e860c9ecbcfed763`；原行SHA1（Git blob）：`9804bd2b785bbca69325084655ee741905aeacfe`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r10-bnb]: ../../05-PENDING.md#r10-bnb
~~~~
替换全文：
~~~~text
[r10-bnb]: ../../01-INDEX.md#joint-fees
~~~~

### C-043 docs/V4.0/modules/market/PRICE.md:403

- 原Blob：`67ea17267e3cdef649e8e7b7e860c9ecbcfed763`；原行SHA1（Git blob）：`a051b427a329c3077e6a9276770de7ca39f93264`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[notes]: ../../05-PENDING.md#r10-verification
~~~~
替换全文：
~~~~text
[notes]: ../../04-DEVELOPMENT.md#decision-verification
~~~~

### C-044 docs/V4.0/modules/strategy/README.md:134

- 原Blob：`c0cc1410343c904882a667628fad28c2fb4b279f`；原行SHA1（Git blob）：`cc8bac43b22476262d1e5423214673f334be307c`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
| Backtest/Shadow（P04） | 原固定内容、独立历史/实时钟、原初始化/START/终结及共同模拟；BT检查点不得领先真实完整事实，不重撮合，Shadow不补过去，模拟私有/密钥/发撤0。整体历史删除按[P04-A01](../../05-PENDING.md#p04-a01)已确认方案A及[BT-26/27](../backtest/RESULT.md#bt-26)、[SH-17/18](../shadow/RESULT.md#sh-17)正式落实，实际工程待验，不套REAL安全清理。 |
~~~~
替换全文：
~~~~text
| Backtest/Shadow（P04） | 原固定内容、独立历史/实时钟、原初始化/START/终结及共同模拟；BT检查点不得领先真实完整事实，不重撮合，Shadow不补过去，模拟私有/密钥/发撤0。整体历史删除按[P04-A01](../../02-SYSTEM.md#simulation-history-deletion)已确认方案A及[BT-26/27](../backtest/RESULT.md#bt-26)、[SH-17/18](../shadow/RESULT.md#sh-17)正式落实，实际工程待验，不套REAL安全清理。 |
~~~~

### C-045 docs/V4.0/modules/strategy/README.md:220

- 原Blob：`c0cc1410343c904882a667628fad28c2fb4b279f`；原行SHA1（Git blob）：`e8cfaeb900e3a9041d5e2103634c809261732581`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
实际持久Fill→Portfolio经济/份额/原事实→Strategy完整正式轮→Trading接纳/发送及原责任须真实纵向验证，不用手拼DTO替代。所有原待验以 [PENDING](../../05-PENDING.md)、[DEVELOPMENT开放项](../../04-DEVELOPMENT.md#open-items)、[Market待验](../market/README.md#verification)、八份功能验收和[WORKFLOW](../../06-WORKFLOW.md#checkpoint)为准；不以静态收口关闭。已迁入正式目录并获P02 Human设计验收HUMAN_PASS；仅另获明确授权推进，不自动启动P03/P04、Codex或代码。
~~~~
替换全文：
~~~~text
实际持久Fill→Portfolio经济/份额/原事实→Strategy完整正式轮→Trading接纳/发送及原责任须真实纵向验证，不用手拼DTO替代。所有原待验以 [PENDING](../../01-INDEX.md#joint-contract-navigation)、[DEVELOPMENT开放项](../../04-DEVELOPMENT.md#open-items)、[Market待验](../market/README.md#verification)、八份功能验收和[WORKFLOW](../../06-WORKFLOW.md#checkpoint)为准；不以静态收口关闭。已迁入正式目录并获P02 Human设计验收HUMAN_PASS；仅另获明确授权推进，不自动启动P03/P04、Codex或代码。
~~~~

### C-046 docs/V4.0/modules/strategy/CONFIG.md:561

- 原Blob：`fdeccaae4b021cbd16f6c3d9412b3c2ec92c6c37`；原行SHA1（Git blob）：`598260d7388eb95f4e85223effad72d1eacc17b0`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[a01]: ../../05-PENDING.md#a01
~~~~
替换全文：
~~~~text
[a01]: ../account/README.md#workspace-entry
~~~~

### C-047 docs/V4.0/modules/strategy/CONFIG.md:562

- 原Blob：`fdeccaae4b021cbd16f6c3d9412b3c2ec92c6c37`；原行SHA1（Git blob）：`3847516b99a8a0522251deef46e1d81e0015a3b9`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r04]: ../../05-PENDING.md#r04
~~~~
替换全文：
~~~~text
[r04]: ../../01-INDEX.md#joint-components
~~~~

### C-048 docs/V4.0/modules/strategy/CONFIG.md:569

- 原Blob：`fdeccaae4b021cbd16f6c3d9412b3c2ec92c6c37`；原行SHA1（Git blob）：`a051b427a329c3077e6a9276770de7ca39f93264`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[notes]: ../../05-PENDING.md#r10-verification
~~~~
替换全文：
~~~~text
[notes]: ../../04-DEVELOPMENT.md#decision-verification
~~~~

### C-049 docs/V4.0/modules/strategy/APPLICATION.md:498

- 原Blob：`177e2708da3074c50155440b96537a3b010219b4`；原行SHA1（Git blob）：`284ec10267a773859b2ed5fed6375c35b1ec795e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r05]: ../../05-PENDING.md#r05
~~~~
替换全文：
~~~~text
[r05]: ../../01-INDEX.md#joint-stop-loss
~~~~

### C-050 docs/V4.0/modules/strategy/APPLICATION.md:499

- 原Blob：`177e2708da3074c50155440b96537a3b010219b4`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-051 docs/V4.0/modules/strategy/APPLICATION.md:500

- 原Blob：`177e2708da3074c50155440b96537a3b010219b4`；原行SHA1（Git blob）：`15bd631fdd3bdf9ce7b20d2fcf30024802509827`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[real-end]: ../../05-PENDING.md#r10-real-end
~~~~
替换全文：
~~~~text
[real-end]: ../../01-INDEX.md#joint-real
~~~~

### C-052 docs/V4.0/modules/strategy/APPLICATION.md:502

- 原Blob：`177e2708da3074c50155440b96537a3b010219b4`；原行SHA1（Git blob）：`a051b427a329c3077e6a9276770de7ca39f93264`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[notes]: ../../05-PENDING.md#r10-verification
~~~~
替换全文：
~~~~text
[notes]: ../../04-DEVELOPMENT.md#decision-verification
~~~~

### C-053 docs/V4.0/modules/strategy/CONTROL.md:758

- 原Blob：`92a3d0115d92f2458d7b63f92e2e557562278d8d`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-054 docs/V4.0/modules/strategy/CONTROL.md:759

- 原Blob：`92a3d0115d92f2458d7b63f92e2e557562278d8d`；原行SHA1（Git blob）：`72b959cca6e9f5142d25d957246574b85f070b32`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[pending]: ../../05-PENDING.md
~~~~
替换全文：
~~~~text
[pending]: ../../01-INDEX.md#joint-contract-navigation
~~~~

### C-055 docs/V4.0/modules/strategy/BUY.md:890

- 原Blob：`82217a3bf57c0a87d92ecb3618c61af8e53be90d`；原行SHA1（Git blob）：`3847516b99a8a0522251deef46e1d81e0015a3b9`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r04]: ../../05-PENDING.md#r04
~~~~
替换全文：
~~~~text
[r04]: ../../01-INDEX.md#joint-components
~~~~

### C-056 docs/V4.0/modules/strategy/BUY.md:891

- 原Blob：`82217a3bf57c0a87d92ecb3618c61af8e53be90d`；原行SHA1（Git blob）：`8f5842f7e4eeb5741a37236e9b013762af191a34`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r06]: ../../05-PENDING.md#r06
~~~~
替换全文：
~~~~text
[r06]: ../../01-INDEX.md#joint-market
~~~~

### C-057 docs/V4.0/modules/strategy/BUY.md:892

- 原Blob：`82217a3bf57c0a87d92ecb3618c61af8e53be90d`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-058 docs/V4.0/modules/strategy/BUY.md:893

- 原Blob：`82217a3bf57c0a87d92ecb3618c61af8e53be90d`；原行SHA1（Git blob）：`b75dc95e008200017691aaea16c90785b2513712`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r08]: ../../05-PENDING.md#r08
~~~~
替换全文：
~~~~text
[r08]: ../../01-INDEX.md#joint-source-config
~~~~

### C-059 docs/V4.0/modules/strategy/BUY.md:894

- 原Blob：`82217a3bf57c0a87d92ecb3618c61af8e53be90d`；原行SHA1（Git blob）：`49f00fa02d5cf4f0bb0fa938cb7f3e262b2a7372`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r09]: ../../05-PENDING.md#r09
~~~~
替换全文：
~~~~text
[r09]: ../../01-INDEX.md#joint-profit
~~~~

### C-060 docs/V4.0/modules/strategy/BUY.md:895

- 原Blob：`82217a3bf57c0a87d92ecb3618c61af8e53be90d`；原行SHA1（Git blob）：`cbba4ff7d06390fff11db03bb154d078b1abfdd5`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r10]: ../../05-PENDING.md#r10
~~~~
替换全文：
~~~~text
[r10]: ../../01-INDEX.md#joint-contract-navigation
~~~~

### C-061 docs/V4.0/modules/strategy/TAKE-PROFIT.md:556

- 原Blob：`605c3860968be344f0cb36b01f651495e28d3ad1`；原行SHA1（Git blob）：`27f2a62956eca6e258e89a4a81e93b3a6d68c084`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r03]: ../../05-PENDING.md#r03
~~~~
替换全文：
~~~~text
[r03]: ../../01-INDEX.md#joint-control
~~~~

### C-062 docs/V4.0/modules/strategy/TAKE-PROFIT.md:557

- 原Blob：`605c3860968be344f0cb36b01f651495e28d3ad1`；原行SHA1（Git blob）：`284ec10267a773859b2ed5fed6375c35b1ec795e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r05]: ../../05-PENDING.md#r05
~~~~
替换全文：
~~~~text
[r05]: ../../01-INDEX.md#joint-stop-loss
~~~~

### C-063 docs/V4.0/modules/strategy/TAKE-PROFIT.md:558

- 原Blob：`605c3860968be344f0cb36b01f651495e28d3ad1`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-064 docs/V4.0/modules/strategy/TAKE-PROFIT.md:559

- 原Blob：`605c3860968be344f0cb36b01f651495e28d3ad1`；原行SHA1（Git blob）：`b75dc95e008200017691aaea16c90785b2513712`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r08]: ../../05-PENDING.md#r08
~~~~
替换全文：
~~~~text
[r08]: ../../01-INDEX.md#joint-source-config
~~~~

### C-065 docs/V4.0/modules/strategy/TAKE-PROFIT.md:560

- 原Blob：`605c3860968be344f0cb36b01f651495e28d3ad1`；原行SHA1（Git blob）：`49f00fa02d5cf4f0bb0fa938cb7f3e262b2a7372`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r09]: ../../05-PENDING.md#r09
~~~~
替换全文：
~~~~text
[r09]: ../../01-INDEX.md#joint-profit
~~~~

### C-066 docs/V4.0/modules/strategy/TAKE-PROFIT.md:561

- 原Blob：`605c3860968be344f0cb36b01f651495e28d3ad1`；原行SHA1（Git blob）：`cbba4ff7d06390fff11db03bb154d078b1abfdd5`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r10]: ../../05-PENDING.md#r10
~~~~
替换全文：
~~~~text
[r10]: ../../01-INDEX.md#joint-contract-navigation
~~~~

### C-067 docs/V4.0/modules/strategy/TAKE-PROFIT.md:562

- 原Blob：`605c3860968be344f0cb36b01f651495e28d3ad1`；原行SHA1（Git blob）：`9804bd2b785bbca69325084655ee741905aeacfe`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r10-bnb]: ../../05-PENDING.md#r10-bnb
~~~~
替换全文：
~~~~text
[r10-bnb]: ../../01-INDEX.md#joint-fees
~~~~

### C-068 docs/V4.0/modules/strategy/STOP-LOSS.md:5

- 原Blob：`10d2c6cadb4196e7160b97125934d5013ab9fdaf`；原行SHA1（Git blob）：`dd5a66a179c2ad7e76d7ef3e974f58d936e60cf4`。
- 类型：历史引用固定。

原文：
~~~~text
> P02 正式迁移稿（S06 收口） · ST-42～45 全部完成，静态自检PASS_WITH_NOTES；已迁入正式目录，未独立审核或Human整体设计验收。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S06-1 父基线 b0b250ef7a49d4a49de80410869285a672b3cbca；S06-2 父基线 497f4d2234514b761d3694bce8abd5cca8207c37；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按 [WORKFLOW](../../06-WORKFLOW.md#checkpoint) 及精简CHART标准，继承 [CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)。Human已认可S05整体收口、自检及远端同步，认可S06前置核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排。继承 [R05][r05] HUMAN_CONFIRMED，包括H01固定价格优先及H02按明确失效边界保留有效触发。Human已认可S06-1编制、自检及远端同步，授权S06-2及整体收口；本批无新增A/B决议，未开发。
~~~~
替换全文：
~~~~text
> P02 正式迁移稿（S06 收口） · ST-42～45 全部完成，静态自检PASS_WITH_NOTES；已迁入正式目录，未独立审核或Human整体设计验收。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S06-1 父基线 b0b250ef7a49d4a49de80410869285a672b3cbca；S06-2 父基线 497f4d2234514b761d3694bce8abd5cca8207c37；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按 [WORKFLOW](../../06-WORKFLOW.md#checkpoint) 及精简CHART标准，继承 [CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)。Human已认可S05整体收口、自检及远端同步，认可S06前置核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排。继承 [R05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r05) HUMAN_CONFIRMED，包括H01固定价格优先及H02按明确失效边界保留有效触发。Human已认可S06-1编制、自检及远端同步，授权S06-2及整体收口；本批无新增A/B决议，未开发。
~~~~

### C-069 docs/V4.0/modules/strategy/STOP-LOSS.md:452

- 原Blob：`10d2c6cadb4196e7160b97125934d5013ab9fdaf`；原行SHA1（Git blob）：`284ec10267a773859b2ed5fed6375c35b1ec795e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r05]: ../../05-PENDING.md#r05
~~~~
替换全文：
~~~~text
[r05]: ../../01-INDEX.md#joint-stop-loss
~~~~

### C-070 docs/V4.0/modules/strategy/EVALUATION.md:748

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`27f2a62956eca6e258e89a4a81e93b3a6d68c084`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r03]: ../../05-PENDING.md#r03
~~~~
替换全文：
~~~~text
[r03]: ../../01-INDEX.md#joint-control
~~~~

### C-071 docs/V4.0/modules/strategy/EVALUATION.md:749

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`3847516b99a8a0522251deef46e1d81e0015a3b9`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r04]: ../../05-PENDING.md#r04
~~~~
替换全文：
~~~~text
[r04]: ../../01-INDEX.md#joint-components
~~~~

### C-072 docs/V4.0/modules/strategy/EVALUATION.md:750

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`284ec10267a773859b2ed5fed6375c35b1ec795e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r05]: ../../05-PENDING.md#r05
~~~~
替换全文：
~~~~text
[r05]: ../../01-INDEX.md#joint-stop-loss
~~~~

### C-073 docs/V4.0/modules/strategy/EVALUATION.md:751

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`8f5842f7e4eeb5741a37236e9b013762af191a34`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r06]: ../../05-PENDING.md#r06
~~~~
替换全文：
~~~~text
[r06]: ../../01-INDEX.md#joint-market
~~~~

### C-074 docs/V4.0/modules/strategy/EVALUATION.md:752

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-075 docs/V4.0/modules/strategy/EVALUATION.md:753

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`b75dc95e008200017691aaea16c90785b2513712`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r08]: ../../05-PENDING.md#r08
~~~~
替换全文：
~~~~text
[r08]: ../../01-INDEX.md#joint-source-config
~~~~

### C-076 docs/V4.0/modules/strategy/EVALUATION.md:754

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`49f00fa02d5cf4f0bb0fa938cb7f3e262b2a7372`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r09]: ../../05-PENDING.md#r09
~~~~
替换全文：
~~~~text
[r09]: ../../01-INDEX.md#joint-profit
~~~~

### C-077 docs/V4.0/modules/strategy/EVALUATION.md:755

- 原Blob：`e6b9a1e52afb5598eb1599fb057350b268973979`；原行SHA1（Git blob）：`cbba4ff7d06390fff11db03bb154d078b1abfdd5`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r10]: ../../05-PENDING.md#r10
~~~~
替换全文：
~~~~text
[r10]: ../../01-INDEX.md#joint-contract-navigation
~~~~

### C-078 docs/V4.0/modules/strategy/HISTORY.md:5

- 原Blob：`0b1eee86d1095d8b9115e079651d471eeadd954a`；原行SHA1（Git blob）：`82a2ffbb8f71a09b175fb7be92dec51990645eb1`。
- 类型：历史引用固定。

原文：
~~~~text
> P02 正式迁移稿（S08 收口） · ST-52～59完成；Human已认可S08-1，授权S08-2及整体收口。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S08-1父基线 2d18e8fc7973da6486f6970e8e3a0d69ce6ae492；S08-2父基线 b2a75005319480611f7ce57bb4137f3d0c21c073；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按[WORKFLOW](../../06-WORKFLOW.md#checkpoint)及精简CHART标准，继承[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)、[STOP-LOSS](STOP-LOSS.md)、[EVALUATION](EVALUATION.md)与[Market](../market/README.md)。Human已认可S07整体收口、自检及远端同步，认可S08编制前核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排。继承[R07][r07] HUMAN_CONFIRMED，保原R01/R10安全清理及全部原技术待验。S08-OPT：Human已确认OPT-01/02展示取舍，定向替代原分页/通知要求，其他合同保持；未开发、未独立审核或Human整体设计验收。
~~~~
替换全文：
~~~~text
> P02 正式迁移稿（S08 收口） · ST-52～59完成；Human已认可S08-1，授权S08-2及整体收口。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S08-1父基线 2d18e8fc7973da6486f6970e8e3a0d69ce6ae492；S08-2父基线 b2a75005319480611f7ce57bb4137f3d0c21c073；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按[WORKFLOW](../../06-WORKFLOW.md#checkpoint)及精简CHART标准，继承[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)、[STOP-LOSS](STOP-LOSS.md)、[EVALUATION](EVALUATION.md)与[Market](../market/README.md)。Human已认可S07整体收口、自检及远端同步，认可S08编制前核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排。继承[R07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r07) HUMAN_CONFIRMED，保原R01/R10安全清理及全部原技术待验。S08-OPT：Human已确认OPT-01/02展示取舍，定向替代原分页/通知要求，其他合同保持；未开发、未独立审核或Human整体设计验收。
~~~~

### C-079 docs/V4.0/modules/strategy/HISTORY.md:477

- 原Blob：`0b1eee86d1095d8b9115e079651d471eeadd954a`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-080 docs/V4.0/modules/strategy/HISTORY.md:478

- 原Blob：`0b1eee86d1095d8b9115e079651d471eeadd954a`；原行SHA1（Git blob）：`c5071e675621d589ce1cea1b0e29845e4e72fea3`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r01]: ../../05-PENDING.md#r01
~~~~
替换全文：
~~~~text
[r01]: ../../01-INDEX.md#joint-real
~~~~

### C-081 docs/V4.0/modules/strategy/HISTORY.md:479

- 原Blob：`0b1eee86d1095d8b9115e079651d471eeadd954a`；原行SHA1（Git blob）：`cbba4ff7d06390fff11db03bb154d078b1abfdd5`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r10]: ../../05-PENDING.md#r10
~~~~
替换全文：
~~~~text
[r10]: ../../01-INDEX.md#joint-contract-navigation
~~~~

### C-082 docs/V4.0/modules/account/README.md:54

- 原Blob：`500cedd604dc8735917ac67c3f02de9d7f3d7451`；原行SHA1（Git blob）：`c7da13d14fb907ea80526e104f203064eec90af9`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[PENDING](../../05-PENDING.md)仍是共同安全、资源、事务/全序、未知及待验权威。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类真实symbol/scope必核。原状态/target/resultKnown及原规范内容、原操作回执保持；错误、真实未知、局部已知、合法删除、无适用事实及可信空独立。预览不取证、不写、不预占；本人确认绑定原身份、原修订/影响与实际期限。HTTP/SSE/ACK不授许可，不从显示舍入、JS Number、当前状态或查无反推原结果。P01/P02 HUMAN_PASS、R01～R10及全部继承责任保持，P04/P05/P06另授权。
~~~~
替换全文：
~~~~text
[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[正式联合合同](../../01-INDEX.md#joint-contract-navigation)仍是共同安全、资源、事务/全序、未知及待验权威。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类真实symbol/scope必核。原状态/target/resultKnown及原规范内容、原操作回执保持；错误、真实未知、局部已知、合法删除、无适用事实及可信空独立。预览不取证、不写、不预占；本人确认绑定原身份、原修订/影响与实际期限。HTTP/SSE/ACK不授许可，不从显示舍入、JS Number、当前状态或查无反推原结果。P01/P02 HUMAN_PASS、R01～R10及全部继承责任保持，P04/P05/P06另授权。
~~~~

### C-083 docs/V4.0/modules/account/README.md:77

- 原Blob：`500cedd604dc8735917ac67c3f02de9d7f3d7451`；原行SHA1（Git blob）：`73b6ee2b41fc4337fd03217e0dc8c710d7863c92`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
公共首页可同时打开不同固定交易对的窗口/标签，正常同一交易对尽可能复用/激活，关闭可重新进入，不保证跨浏览器绝对物理唯一或新建复杂窗口锁。固定symbol窗口无其他币种详情/菜单/操作。Market/Strategy保持P02原正式页面；[Portfolio](../portfolio/README.md#pages)、[Trading](../trading/README.md#pages)按各自组织；Backtest/Shadow仅保P04独立责任，历史槽等待不泄漏其他任务名称/进度/控制。策略、行情与两类模拟不要求活动REAL或真实本金/密钥。共同前端采用类型化client、同源会话与准确资源键，后端原身份/操作原子性才是真实防重复，不依赖窗口唯一。公共页操作不传其他交易对实际业务给固定窗口再过滤。
~~~~
替换全文：
~~~~text
公共首页可同时打开不同固定交易对的窗口/标签，正常同一交易对尽可能复用/激活，关闭可重新进入，不保证跨浏览器绝对物理唯一或新建复杂窗口锁。固定symbol窗口无其他币种详情/菜单/操作。Market/Strategy保持P02原正式页面；[Portfolio](../portfolio/README.md#pages)、[Trading](../trading/README.md#pages)按各自组织；[Backtest](../backtest/README.md#functions)和[Shadow](../shadow/README.md#functions)按各自正式独立责任，历史槽等待不泄漏其他任务名称/进度/控制。策略、行情与两类模拟不要求活动REAL或真实本金/密钥。共同前端采用类型化client、同源会话与准确资源键，后端原身份/操作原子性才是真实防重复，不依赖窗口唯一。公共页操作不传其他交易对实际业务给固定窗口再过滤。
~~~~

### C-084 docs/V4.0/modules/account/README.md:132

- 原Blob：`500cedd604dc8735917ac67c3f02de9d7f3d7451`；原行SHA1（Git blob）：`758a49c4c6a1ebdc26405e48da6f1fc1406eb937`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
| 原共同安全及工程 | [SYSTEM](../../02-SYSTEM.md#security)、[开发验收](../../04-DEVELOPMENT.md)、[PENDING](../../05-PENDING.md)。真实Java/PG/FK/RR/RC/全序/发布未知、来源/权限/精度/OS/秘密/文件/恢复、会话/SSE/实时资源/备份均未执行；P01/P02原设计验收保持。 |
~~~~
替换全文：
~~~~text
| 原共同安全及工程 | [SYSTEM](../../02-SYSTEM.md#security)、[开发验收](../../04-DEVELOPMENT.md)、[正式联合合同](../../01-INDEX.md#joint-contract-navigation)。真实Java/PG/FK/RR/RC/全序/发布未知、来源/权限/精度/OS/秘密/文件/恢复、会话/SSE/实时资源/备份均未执行；P01/P02原设计验收保持。 |
~~~~

### C-085 docs/V4.0/modules/account/README.md:144

- 原Blob：`500cedd604dc8735917ac67c3f02de9d7f3d7451`；原行SHA1（Git blob）：`1aea9b57ffec4cc9e4f7dd9e6ff49cc66ab2294c`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
| B-01～05、N1/N2/N3、V-01～20/X-01～31、SEC、E05/F05、原52NOTE/69场景/539验收及J00～J10全部前置/批次NOTE | 继承[WORKFLOW](../../06-WORKFLOW.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[PENDING](../../05-PENDING.md)、[Market](../market/README.md#verification)、[Strategy](../strategy/README.md#verification)及各实际主定义。不删原合同/验收、不关闭D；P04/P05需逐项实际承接及整体核验。 |
~~~~
替换全文：
~~~~text
| B-01～05、N1/N2/N3、V-01～20/X-01～31、SEC、E05/F05、原52NOTE/69场景/539验收及J00～J10全部前置/批次NOTE | 继承[WORKFLOW](../../06-WORKFLOW.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[正式联合合同](../../01-INDEX.md#joint-contract-navigation)、[Market](../market/README.md#verification)、[Strategy](../strategy/README.md#verification)及各实际主定义。不删原合同/验收、不关闭D；P04/P05需逐项实际承接及整体核验。 |
~~~~

### C-086 docs/V4.0/modules/account/RECONCILIATION.md:18

- 原Blob：`4bbec88e053030babef92fb490c81d3fc8a11835`；原行SHA1（Git blob）：`c5e7819cd83a1ab6ef0654c7a997a0fbf579049f`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据：[SYSTEM模块边界](../../02-SYSTEM.md#module-boundaries)、[共同资源全序](../../02-SYSTEM.md#coordination)、[原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE Account对象](../../03-DATABASE.md#account-data)、[原子集合](../../03-DATABASE.md#transactions)、[R10资金](../../05-PENDING.md#r10-funds)、[公共BNB](../../05-PENDING.md#r10-bnb)、[E03](../../05-PENDING.md#e03)/[E05](../../05-PENDING.md#e05)、[固定V3 N3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[原经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[原ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[原TRADING](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[原VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)。[AC-01/04/05](SOURCE.md#ac-01)仍唯一原来源/交付/有界获取，[AC-02/03](SECURITY.md#ac-02)为身份/能力/当前执行依据。[Portfolio公共投影](../portfolio/CAPITAL.md#n3-public-basis)、[Trading N3编排](../trading/EXECUTION.md#n3-local-orchestration)为本批实际owner附属合同；不修改原PF/TR编号/正文，不新增第六Strategy经济输入方法。
~~~~
替换全文：
~~~~text
依据：[SYSTEM模块边界](../../02-SYSTEM.md#module-boundaries)、[共同资源全序](../../02-SYSTEM.md#coordination)、[原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE Account对象](../../03-DATABASE.md#account-data)、[原子集合](../../03-DATABASE.md#transactions)、[R10资金](../../01-INDEX.md#joint-capital)、[公共BNB](../../01-INDEX.md#joint-fees)、[E03](../../01-INDEX.md#joint-reconciliation)/[E05](../../01-INDEX.md#joint-legacy)、[固定V3 N3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[原经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[原ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[原TRADING](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[原VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)。[AC-01/04/05](SOURCE.md#ac-01)仍唯一原来源/交付/有界获取，[AC-02/03](SECURITY.md#ac-02)为身份/能力/当前执行依据。[Portfolio公共投影](../portfolio/CAPITAL.md#n3-public-basis)、[Trading N3编排](../trading/EXECUTION.md#n3-local-orchestration)为本批实际owner附属合同；不修改原PF/TR编号/正文，不新增第六Strategy经济输入方法。
~~~~

### C-087 docs/V4.0/modules/account/RECONCILIATION.md:612

- 原Blob：`4bbec88e053030babef92fb490c81d3fc8a11835`；原行SHA1（Git blob）：`73e46952e3061ca44fa8b001f498a8c44baa4ea7`。
- 类型：历史引用固定。

原文：
~~~~text
> DOCS_ONLY；父基线 [46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)。Human认可J09-5前置、八项NOTE及五文件授权。依据[E05](../../05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#coordination)、[PF-45](../portfolio/LIFECYCLE.md#pf-45)、[TR-26](../trading/LIFECYCLE.md#tr-26)、原[AC-01/05](SOURCE.md#ac-05)、AC-06/07及[AC-09](SECURITY.md#ac-09)。仅补A自有旧专属明细真实参与，原11功能362验收及原全部正文保持。
~~~~
替换全文：
~~~~text
> DOCS_ONLY；父基线 [46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)。Human认可J09-5前置、八项NOTE及五文件授权。依据[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#coordination)、[PF-45](../portfolio/LIFECYCLE.md#pf-45)、[TR-26](../trading/LIFECYCLE.md#tr-26)、原[AC-01/05](SOURCE.md#ac-05)、AC-06/07及[AC-09](SECURITY.md#ac-09)。仅补A自有旧专属明细真实参与，原11功能362验收及原全部正文保持。
~~~~

### C-088 docs/V4.0/modules/account/RECONCILIATION.md:639

- 原Blob：`4bbec88e053030babef92fb490c81d3fc8a11835`；原行SHA1（Git blob）：`29c1e2e919444ec9386700243ce764fea1b1ecfb`。
- 类型：历史引用固定。

原文：
~~~~text
> J10-4 DOCS_ONLY。继承[公共核对共同合同](SOURCE.md#public-reconciliation-http)、[AC-17/18](SOURCE.md#ac-17)、本文件[AC-06](#ac-06)/[AC-07](#ac-07)/[原归属](#attribution-resolution)、[E03](../../05-PENDING.md#e03)、[E05](../../05-PENDING.md#e05)及[原经济闭包](../portfolio/ECONOMICS.md#pf-25)。本段只落实原结果、差异、证据及归属选择读取和现有Java方法的必要用途，不重做N3算法、增加核清状态机或改写原150项验收。Account拥有真实来源/解释/核清，Trading拥有订单事实，Portfolio拥有经济。所有工程NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J10-4 DOCS_ONLY。继承[公共核对共同合同](SOURCE.md#public-reconciliation-http)、[AC-17/18](SOURCE.md#ac-17)、本文件[AC-06](#ac-06)/[AC-07](#ac-07)/[原归属](#attribution-resolution)、[E03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e03)、[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)及[原经济闭包](../portfolio/ECONOMICS.md#pf-25)。本段只落实原结果、差异、证据及归属选择读取和现有Java方法的必要用途，不重做N3算法、增加核清状态机或改写原150项验收。Account拥有真实来源/解释/核清，Trading拥有订单事实，Portfolio拥有经济。所有工程NOT_EXECUTED。
~~~~

### C-089 docs/V4.0/modules/account/SECURITY.md:23

- 原Blob：`d2b0e116df031af3a316e71e55830bf4a2b949f2`；原行SHA1（Git blob）：`9da678b7276bb740b53192e8522c6d6656b722db`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据：[SYSTEM模块边界](../../02-SYSTEM.md#module-boundaries)、[共同顺序](../../02-SYSTEM.md#coordination)、[安全](../../02-SYSTEM.md#security)、[DATABASE](../../03-DATABASE.md#account-data)、[R10](../../05-PENDING.md#r10)、[原固定V3 ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[ACCOUNT-RECONCILIATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[ORDER-ECONOMICS](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[TRADING](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)。本文件为实际身份/能力及安全材料主定义；[AC-01](SOURCE.md#ac-01)仍唯一原观察可靠保存及待交；AC-04～05落实外部获取及持久预算，AC-06～07落实N3比较，AC-08～09落实秘密与绑定生命周期，AC-10～11落实混用和恢复。没有新增HTTP/SSE、主账户Key、第二真实写出口或新增第八业务模块。
~~~~
替换全文：
~~~~text
依据：[SYSTEM模块边界](../../02-SYSTEM.md#module-boundaries)、[共同顺序](../../02-SYSTEM.md#coordination)、[安全](../../02-SYSTEM.md#security)、[DATABASE](../../03-DATABASE.md#account-data)、[R10](../../01-INDEX.md#joint-contract-navigation)、[原固定V3 ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[ACCOUNT-RECONCILIATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[ORDER-ECONOMICS](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[TRADING](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)。本文件为实际身份/能力及安全材料主定义；[AC-01](SOURCE.md#ac-01)仍唯一原观察可靠保存及待交；AC-04～05落实外部获取及持久预算，AC-06～07落实N3比较，AC-08～09落实秘密与绑定生命周期，AC-10～11落实混用和恢复。没有新增HTTP/SSE、主账户Key、第二真实写出口或新增第八业务模块。
~~~~

### C-090 docs/V4.0/modules/account/SECURITY.md:536

- 原Blob：`d2b0e116df031af3a316e71e55830bf4a2b949f2`；原行SHA1（Git blob）：`c9a67764f3129b31a8d53b48c44c7799db66734f`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据[稳定账户](#account-identity)、[原安全文件](#secret-store)、[原有限验证](#staged-validation)、[原绑定及停用/解绑](#binding-lifecycle)、[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)/[安全](../../02-SYSTEM.md#security)/[共同全序](../../02-SYSTEM.md#coordination)/[未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE](../../03-DATABASE.md#account-data)、[AC-05](SOURCE.md#ac-05)、[AC-07](RECONCILIATION.md#ac-07)、[R10](../../05-PENDING.md#r10)。原固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及全部已确认替代范围保持。不重新选择密码学、权限、存储恢复、解绑或生命周期产品规则。
~~~~
替换全文：
~~~~text
依据[稳定账户](#account-identity)、[原安全文件](#secret-store)、[原有限验证](#staged-validation)、[原绑定及停用/解绑](#binding-lifecycle)、[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)/[安全](../../02-SYSTEM.md#security)/[共同全序](../../02-SYSTEM.md#coordination)/[未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE](../../03-DATABASE.md#account-data)、[AC-05](SOURCE.md#ac-05)、[AC-07](RECONCILIATION.md#ac-07)、[R10](../../01-INDEX.md#joint-contract-navigation)。原固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及全部已确认替代范围保持。不重新选择密码学、权限、存储恢复、解绑或生命周期产品规则。
~~~~

### C-091 docs/V4.0/modules/account/SOURCE.md:20

- 原Blob：`00cba7c55b249b4e50a09fda1d02945d19d271a3`；原行SHA1（Git blob）：`ff3e086e4935d68a6046bb5bce1765cd5ce6cce0`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据：[SYSTEM共同顺序](../../02-SYSTEM.md#coordination)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[R10](../../05-PENDING.md#r10)、[固定V3账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[Trading事实](../trading/FACTS.md#tr-03)、[Portfolio影响](../portfolio/ECONOMICS.md#pf-02)。不新增HTTP/SSE，普通GET不执行来源获取/交付或恢复。
~~~~
替换全文：
~~~~text
依据：[SYSTEM共同顺序](../../02-SYSTEM.md#coordination)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[R10](../../01-INDEX.md#joint-contract-navigation)、[固定V3账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[Trading事实](../trading/FACTS.md#tr-03)、[Portfolio影响](../portfolio/ECONOMICS.md#pf-02)。不新增HTTP/SSE，普通GET不执行来源获取/交付或恢复。
~~~~

### C-092 docs/V4.0/modules/account/SOURCE.md:97

- 原Blob：`00cba7c55b249b4e50a09fda1d02945d19d271a3`；原行SHA1（Git blob）：`346d884a150f3cfd308dedf31fa5841497eacfd6`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
内部 planRequiredCoverage / prepareSourcePage / ingestPrivateObservation；只由Account原合法来源工作调用（AC-05）、原AC-02有限验证或已证私有流接收。AC-04定义实际来源范围、能力、覆盖计算及事实接入，不直接做外部核清比较，不另起工作/经济权威。依赖[AC-02/03](SECURITY.md#ac-02)、[AC-01](#ac-01)、[Trading原事实](../trading/FACTS.md#tr-01)、[TR-12](../trading/EXECUTION.md#tr-12)、[PF-04](../portfolio/ECONOMICS.md#pf-04)、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#account-data)、[R10资金](../../05-PENDING.md#r10-funds)及[原E05](../../05-PENDING.md#e05)。固定V3 [账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[TRADING](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)及[VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)的有效N1/N2/N3语义保持；单BTC及BNB旧运行NAV按R10替换。
~~~~
替换全文：
~~~~text
内部 planRequiredCoverage / prepareSourcePage / ingestPrivateObservation；只由Account原合法来源工作调用（AC-05）、原AC-02有限验证或已证私有流接收。AC-04定义实际来源范围、能力、覆盖计算及事实接入，不直接做外部核清比较，不另起工作/经济权威。依赖[AC-02/03](SECURITY.md#ac-02)、[AC-01](#ac-01)、[Trading原事实](../trading/FACTS.md#tr-01)、[TR-12](../trading/EXECUTION.md#tr-12)、[PF-04](../portfolio/ECONOMICS.md#pf-04)、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#account-data)、[R10资金](../../01-INDEX.md#joint-capital)及[原E05](../../01-INDEX.md#joint-legacy)。固定V3 [账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[TRADING](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)及[VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)的有效N1/N2/N3语义保持；单BTC及BNB旧运行NAV按R10替换。
~~~~

### C-093 docs/V4.0/modules/account/SOURCE.md:356

- 原Blob：`00cba7c55b249b4e50a09fda1d02945d19d271a3`；原行SHA1（Git blob）：`c7539e3fc4073d3903866702eeb88f2bd3058db9`。
- 类型：历史引用固定。

原文：
~~~~text
> DOCS_ONLY。继承[AC-01](#ac-01)、[AC-04/05](#ac-04)、[AC-06/07](RECONCILIATION.md#ac-06)、[E03](../../05-PENDING.md#e03)、[E05](../../05-PENDING.md#e05)、[J10-3公共本人安全入口](SECURITY.md#security-personal-http)、[SYSTEM HTTP/未知](../../02-SYSTEM.md#http-contract)、[共同全序](../../02-SYSTEM.md#coordination)、[DATABASE Account](../../03-DATABASE.md#account-data)、[PF-46～49共同读](../portfolio/QUERY.md#query-common)、[TR-28～32共同读](../trading/QUERY.md#query-common)。Human已认可J10-4前置PASS_WITH_NOTES及八项责任、五功能和五文件白名单。本批只增加实际HTTP及原方法的必要用途，不重新设计来源、经济或核清；原AC-01/04/05全部正文和80项验收保持。固定V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e与全部已确认替代范围保持。所有工程NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> DOCS_ONLY。继承[AC-01](#ac-01)、[AC-04/05](#ac-04)、[AC-06/07](RECONCILIATION.md#ac-06)、[E03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e03)、[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[J10-3公共本人安全入口](SECURITY.md#security-personal-http)、[SYSTEM HTTP/未知](../../02-SYSTEM.md#http-contract)、[共同全序](../../02-SYSTEM.md#coordination)、[DATABASE Account](../../03-DATABASE.md#account-data)、[PF-46～49共同读](../portfolio/QUERY.md#query-common)、[TR-28～32共同读](../trading/QUERY.md#query-common)。Human已认可J10-4前置PASS_WITH_NOTES及八项责任、五功能和五文件白名单。本批只增加实际HTTP及原方法的必要用途，不重新设计来源、经济或核清；原AC-01/04/05全部正文和80项验收保持。固定V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e与全部已确认替代范围保持。所有工程NOT_EXECUTED。
~~~~

### C-094 docs/V4.0/modules/portfolio/README.md:88

- 原Blob：`67d0a25b86580404e81f9742fcd027e434ce940a`；原行SHA1（Git blob）：`1228d8296a7d3fa66888a767387777a8ac468dc8`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[PENDING](../../05-PENDING.md)仍是共同安全、资源、原全序、未知、数据及待验权威。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类真实symbol/scope必核。预览不预占/取证/写入，确认依原身份/实际修订及本人准确影响。原可靠结果与当前状态分离；错误、真实未知、局部已知、合法删除、无适用事实不混，HTTP/SSE/ACK不授许可。不从显示舍入、JS Number、旧响应、查无或零余额推正式依据。保P01/P02 HUMAN_PASS、R01～R10及全部旧验收/NOTE，P04/P05/P06另行授权。
~~~~
替换全文：
~~~~text
[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[正式联合合同](../../01-INDEX.md#joint-contract-navigation)仍是共同安全、资源、原全序、未知、数据及待验权威。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类真实symbol/scope必核。预览不预占/取证/写入，确认依原身份/实际修订及本人准确影响。原可靠结果与当前状态分离；错误、真实未知、局部已知、合法删除、无适用事实不混，HTTP/SSE/ACK不授许可。不从显示舍入、JS Number、旧响应、查无或零余额推正式依据。保P01/P02 HUMAN_PASS、R01～R10及全部旧验收/NOTE，P04/P05/P06另行授权。
~~~~

### C-095 docs/V4.0/modules/portfolio/CAPITAL.md:19

- 原Blob：`96b5f673ee492e880fcd577d7302066c48abb99b`；原行SHA1（Git blob）：`732ed6da50084a54516259661d02dd386fb6fd32`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
PF-05～08为候选只读HTTP，PF-09为本人资金预览/确认，PF-10为内部资格及原预占合同。J10核查询组合；原J02-1/2未增加公开Java接口组，J06-1新增PF-38一组一方法，仅参加原T-ACCEPT。本批实际资产与资格逻辑复用[PF-01～04](ECONOMICS.md#pf-01)，不建立第二经济应用机制。依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)、[R10 B/C/D](../../05-PENDING.md#r10-funds)、[E02/E05](../../05-PENDING.md#r10-real-end)、[Market PRICE](../market/PRICE.md#mk-20)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)、[原经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)。R10替换原单币种/BNB进入运行NAV规则。
~~~~
替换全文：
~~~~text
PF-05～08为候选只读HTTP，PF-09为本人资金预览/确认，PF-10为内部资格及原预占合同。J10核查询组合；原J02-1/2未增加公开Java接口组，J06-1新增PF-38一组一方法，仅参加原T-ACCEPT。本批实际资产与资格逻辑复用[PF-01～04](ECONOMICS.md#pf-01)，不建立第二经济应用机制。依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)、[R10 B/C/D](../../01-INDEX.md#joint-capital)、[E02/E05](../../01-INDEX.md#joint-real)、[Market PRICE](../market/PRICE.md#mk-20)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)、[原经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)。R10替换原单币种/BNB进入运行NAV规则。
~~~~

### C-096 docs/V4.0/modules/portfolio/ECONOMICS.md:29

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`dfdb821af164d1a487135963199785124b915b1c`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
不新增REST/SSE；PF-02定义候选公开经济交付接口组。Trading通过Portfolio公开命令参与原事务，传Portfolio自有类型，不传Trading私有表/实体。Account无Fill来源由Portfolio直接消费原公开证据，不经Trading中转。依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[P03数据责任](../../04-DEVELOPMENT.md#p03-data-detail)、[R10资金](../../05-PENDING.md#r10-funds)、[E05](../../05-PENDING.md#e05)、[TR-01/02](../trading/FACTS.md#tr-01)、[V3经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[V3账户流](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#flow-delivery)。
~~~~
替换全文：
~~~~text
不新增REST/SSE；PF-02定义候选公开经济交付接口组。Trading通过Portfolio公开命令参与原事务，传Portfolio自有类型，不传Trading私有表/实体。Account无Fill来源由Portfolio直接消费原公开证据，不经Trading中转。依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[P03数据责任](../../04-DEVELOPMENT.md#p03-data-detail)、[R10资金](../../01-INDEX.md#joint-capital)、[E05](../../01-INDEX.md#joint-legacy)、[TR-01/02](../trading/FACTS.md#tr-01)、[V3经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[V3账户流](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#flow-delivery)。
~~~~

### C-097 docs/V4.0/modules/portfolio/ECONOMICS.md:213

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`ff5916de668d0b1c9f44fd02469348b1948f4b9a`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
沿PF-01原根保存同一应用的实际经济目标、已应用值及依赖，不另建一套成交账。数值采用原无损十进制及ExactRatio（精确派生/分摊），显示舍入不回流；未证字段不填0。原经济公式见[固定V3经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)及现行[R10](../../05-PENDING.md#r10-bnb)，J02/J03细化全部实际计算，不在本批发明新经济模式。
~~~~
替换全文：
~~~~text
沿PF-01原根保存同一应用的实际经济目标、已应用值及依赖，不另建一套成交账。数值采用原无损十进制及ExactRatio（精确派生/分摊），显示舍入不回流；未证字段不填0。原经济公式见[固定V3经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)及现行[R10](../../01-INDEX.md#joint-fees)，全部实际计算见本文件[PF-20～32](#pf-20)，不另立经济模式。
~~~~

### C-098 docs/V4.0/modules/portfolio/ECONOMICS.md:485

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`22bb0dadf72b99ff316afeda134224c124a5d29e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
Portfolio内部 deriveExitCostTarget，参加[PF-03](#pf-03)唯一T-ECON；消费PF-20实际SELL向量、PF-21原成本/实际历史费用值、PF-22有证原分配及[POSITION PF-14](POSITION.md#pf-14)实际份额。只计算已经发生的真实退出，不建立新卖出请求、人工分仓或预计P/价格求解入口，不从当前策略推导历史成本。依据[固定V3双成本§4.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#dual-cost)及[R10](../../05-PENDING.md#r10-bnb)。
~~~~
替换全文：
~~~~text
Portfolio内部 deriveExitCostTarget，参加[PF-03](#pf-03)唯一T-ECON；消费PF-20实际SELL向量、PF-21原成本/实际历史费用值、PF-22有证原分配及[POSITION PF-14](POSITION.md#pf-14)实际份额。只计算已经发生的真实退出，不建立新卖出请求、人工分仓或预计P/价格求解入口，不从当前策略推导历史成本。依据[固定V3双成本§4.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#dual-cost)及[R10](../../01-INDEX.md#joint-fees)。
~~~~

### C-099 docs/V4.0/modules/portfolio/ECONOMICS.md:666

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`e6bddc758d9471ffbcedc5b56cb9eb7de0d6511d`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
Portfolio内部 prepareShareEconomicBasis / deriveExitProfit，作为P02既有[PortfolioDecisionInput](../strategy/TAKE-PROFIT.md#economic-api) 的readRoundBasis/readApplicationBasis、quoteExit及后续solvePrice的共用经济计算，不新增第六方法、独立接口组、REST/SSE或持久P状态。J05组织公开集合/当前性，PF-29～31求解价格；本节定义完整经济基准及给定价格的精确计算。消费PF-01～03、PF-20～25及[POSITION PF-14/15](POSITION.md#pf-14)可靠原事实、份额、分配及[CAPITAL PF-10](CAPITAL.md#pf-10)实际占用依据。依据[R09](../../05-PENDING.md#r09)、[R05](../../05-PENDING.md#r05)、[R10](../../05-PENDING.md#r10-bnb)和[原完整经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#profit-basis)；FIXED按R09单T替换旧T/F。
~~~~
替换全文：
~~~~text
Portfolio内部 prepareShareEconomicBasis / deriveExitProfit，作为P02既有[PortfolioDecisionInput](../strategy/TAKE-PROFIT.md#economic-api) 的readRoundBasis/readApplicationBasis、quoteExit及后续solvePrice的共用经济计算，不新增第六方法、独立接口组、REST/SSE或持久P状态。J05组织公开集合/当前性，PF-29～31求解价格；本节定义完整经济基准及给定价格的精确计算。消费PF-01～03、PF-20～25及[POSITION PF-14/15](POSITION.md#pf-14)可靠原事实、份额、分配及[CAPITAL PF-10](CAPITAL.md#pf-10)实际占用依据。依据[R09](../../01-INDEX.md#joint-profit)、[R05](../../01-INDEX.md#joint-stop-loss)、[R10](../../01-INDEX.md#joint-fees)和[原完整经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#profit-basis)；FIXED按R09单T替换旧T/F。
~~~~

### C-100 docs/V4.0/modules/portfolio/ECONOMICS.md:866

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`646228358a8029ee254b7892474a60e461744c3b`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
- PROFIT_FLOOR：按[R09](../../05-PENDING.md#r09)及P02共用保护，固定M=T_eff或F_eff且M>0。在可证静态合法价格网格/范围求经济保护最低价；对完整q的真实静态价格相关filters（例如有证固定minNotional、maxNotional）可准确转换成该用途的静态域/谓词，不改变q或M，动态依赖不用于猜未来域。价格无关静态条件不能满足则受限。最终与bid取高并再核全部实际filters，见PF-30。此为最低合法价的候选技术组织，不增新的自动调价/重试授权。
~~~~
替换全文：
~~~~text
- PROFIT_FLOOR：按[R09](../../01-INDEX.md#joint-profit)及P02共用保护，固定M=T_eff或F_eff且M>0。在可证静态合法价格网格/范围求经济保护最低价；对完整q的真实静态价格相关filters（例如有证固定minNotional、maxNotional）可准确转换成该用途的静态域/谓词，不改变q或M，动态依赖不用于猜未来域。价格无关静态条件不能满足则受限。最终与bid取高并再核全部实际filters，见PF-30。此为最低合法价的候选技术组织，不增新的自动调价/重试授权。
~~~~

### C-101 docs/V4.0/modules/portfolio/ECONOMICS.md:867

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`4e91418d48159ef77096842a7786b055e271f2b1`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
- STOP_PLAN：按[R05](../../05-PENDING.md#r05)及[ST-42](../strategy/STOP-LOSS.md#st-42)，M=−L，须B/C/Q/q/W可信且正、0<L<C。先在实际价格精度网格、0<p<W内求最低经济保护价，其他静态filters（包括额外价格/名义金额限制）只在求得S后校验，绝不为了满足它们移动S或跳过原经济最低价另求更高价。真实网格/精度自身的必要定义必须有证。动态filters仅实际执行阶段核验，见PF-31。
~~~~
替换全文：
~~~~text
- STOP_PLAN：按[R05](../../01-INDEX.md#joint-stop-loss)及[ST-42](../strategy/STOP-LOSS.md#st-42)，M=−L，须B/C/Q/q/W可信且正、0<L<C。先在实际价格精度网格、0<p<W内求最低经济保护价，其他静态filters（包括额外价格/名义金额限制）只在求得S后校验，绝不为了满足它们移动S或跳过原经济最低价另求更高价。真实网格/精度自身的必要定义必须有证。动态filters仅实际执行阶段核验，见PF-31。
~~~~

### C-102 docs/V4.0/modules/portfolio/ECONOMICS.md:1006

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`5f53eda4b4e979ebf91fab39e3eaf43b2c6814c6`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
J03-5只读定点核查以实际远端基线 efbd055d94848a88ffeb593c79d063b29c50a1f2 为准，核固定V3 [Trading §2.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[ORDER-ECONOMICS](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#profit-basis)、原V2历史决议、[R09](../../05-PENDING.md#r09) NOTE-02、[R05](../../05-PENDING.md#r05) H01/H02、[P02原订单保护](../strategy/TAKE-PROFIT.md#execution-protection)及[ST-42/45](../strategy/STOP-LOSS.md#st-42)。原合同已确定可靠经济更正确证失效才可独立安全撤核、实际余量/已实现部分/尾量区别及UNKNOWN保护，但不足以唯一确定整单或剩余责任的经济对应。Human已明确选方案A并正式确认最小合同及本批编制授权：冻结原授权有效T/F或−L及原固定量价；同一原订单实际已实现完整收益（含可靠更正）加准确未成交责任在原限价下的全部适用收费情景预计经济贡献（含原真实尾量成本），核原整体保护。允许原单超额实现收益覆盖原单剩余经济不足，也纳入原单已实现的可靠更正损失；不纳入其他订单收益、不重算原授权目标。独立数量保护、H01、UNKNOWN非确证失效、独立安全撤核与R05接管及E05均保持。方案B（剩余责任独立保护/分配原预计贡献）不再是待选方案，不建设该对应分配算法。本决议为P03已有R05/R09落实范围的专项A-01，不新增R11，不修改H转换；正式跨层迁移/独立审核及全部工程仍待验。
~~~~
替换全文：
~~~~text
J03-5只读定点核查以实际远端基线 efbd055d94848a88ffeb593c79d063b29c50a1f2 为准，核固定V3 [Trading §2.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[ORDER-ECONOMICS](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#profit-basis)、原V2历史决议、[R09](../../01-INDEX.md#joint-profit) NOTE-02、[R05](../../01-INDEX.md#joint-stop-loss) H01/H02、[P02原订单保护](../strategy/TAKE-PROFIT.md#execution-protection)及[ST-42/45](../strategy/STOP-LOSS.md#st-42)。原合同已确定可靠经济更正确证失效才可独立安全撤核、实际余量/已实现部分/尾量区别及UNKNOWN保护，但不足以唯一确定整单或剩余责任的经济对应。Human已明确选方案A并正式确认最小合同及本批编制授权：冻结原授权有效T/F或−L及原固定量价；同一原订单实际已实现完整收益（含可靠更正）加准确未成交责任在原限价下的全部适用收费情景预计经济贡献（含原真实尾量成本），核原整体保护。允许原单超额实现收益覆盖原单剩余经济不足，也纳入原单已实现的可靠更正损失；不纳入其他订单收益、不重算原授权目标。独立数量保护、H01、UNKNOWN非确证失效、独立安全撤核与R05接管及E05均保持。方案B（剩余责任独立保护/分配原预计贡献）不再是待选方案，不建设该对应分配算法。本决议为P03已有R05/R09落实范围的专项A-01，不新增R11，不修改H转换；正式跨层迁移/独立审核及全部工程仍待验。
~~~~

### C-103 docs/V4.0/modules/portfolio/ECONOMICS.md:1086

- 原Blob：`584369246d44957e087309599a817ae5b4281396`；原行SHA1（Git blob）：`09e5d79140d96e061ba7a9778c09efe1b48b3f85`。
- 类型：历史引用固定。

原文：
~~~~text
> J10-4 DOCS_ONLY。继承[PF-01～04](#pf-01)、[PF-25实际后继闭包](#pf-25)、[PF-05/06/09/10](CAPITAL.md#pf-05)、[原公共截面](CAPITAL.md#n3-public-basis)、[AC-07原归属](../account/RECONCILIATION.md#attribution-resolution)、[AC-19共同E03入口](../account/RECONCILIATION.md#ac-19)、[AC-17/18公共核对](../account/SOURCE.md#ac-17)、[TR-35](../trading/EXECUTION.md#tr-35)、[E03/E04/E05](../../05-PENDING.md#e03)。本节只追加无Fill外部流本人受控入口及P公共原效果读取；原PF-01～04/20～32完整正文及212项验收、所有原经济算法和方法保持。0新增公开Java方法/组、表、服务、SSE、真实交易或划转出口；所有工程NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J10-4 DOCS_ONLY。继承[PF-01～04](#pf-01)、[PF-25实际后继闭包](#pf-25)、[PF-05/06/09/10](CAPITAL.md#pf-05)、[原公共截面](CAPITAL.md#n3-public-basis)、[AC-07原归属](../account/RECONCILIATION.md#attribution-resolution)、[AC-19共同E03入口](../account/RECONCILIATION.md#ac-19)、[AC-17/18公共核对](../account/SOURCE.md#ac-17)、[TR-35](../trading/EXECUTION.md#tr-35)、[E03/E04/E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e03)。本节只追加无Fill外部流本人受控入口及P公共原效果读取；原PF-01～04/20～32完整正文及212项验收、所有原经济算法和方法保持。0新增公开Java方法/组、表、服务、SSE、真实交易或划转出口；所有工程NOT_EXECUTED。
~~~~

### C-104 docs/V4.0/modules/portfolio/LIFECYCLE.md:19

- 原Blob：`64063ab1623d7ffc5ca0d411a613c6cce1d435d6`；原行SHA1（Git blob）：`02f7b10e7d2e39301a67118b72583010bf931dc8`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
本人入口与完整跨owner事务见[TR-18/19](../trading/LIFECYCLE.md#tr-18)，Strategy固定依据见[专项实际合同](../strategy/CONTROL.md#real-runtime-participation)。依据：[R01](../../05-PENDING.md#r01)、[R10资金](../../05-PENDING.md#r10-funds)、[独立NAV](../../05-PENDING.md#r10-nav)、[结束/遗留](../../05-PENDING.md#r10-real-end)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[资源全序](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)/[原子集合](../../03-DATABASE.md#transactions)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)、[固定V3资金及NAV](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[固定V3初始流](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#flow-delivery)。旧V3单活动REAL、已有BTC成本认领及BNB入运行权益被R01/R10准确替代；其余原经济、真实责任、未知及安全保留不降级。
~~~~
替换全文：
~~~~text
本人入口与完整跨owner事务见[TR-18/19](../trading/LIFECYCLE.md#tr-18)，Strategy固定依据见[专项实际合同](../strategy/CONTROL.md#real-runtime-participation)。依据：[R01](../../01-INDEX.md#joint-real)、[R10资金](../../01-INDEX.md#joint-capital)、[独立NAV](../../01-INDEX.md#joint-nav)、[结束/遗留](../../01-INDEX.md#joint-real)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[资源全序](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)/[原子集合](../../03-DATABASE.md#transactions)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)、[固定V3资金及NAV](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[固定V3初始流](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#flow-delivery)。旧V3单活动REAL、已有BTC成本认领及BNB入运行权益被R01/R10准确替代；其余原经济、真实责任、未知及安全保留不降级。
~~~~

### C-105 docs/V4.0/modules/portfolio/LIFECYCLE.md:151

- 原Blob：`64063ab1623d7ffc5ca0d411a613c6cce1d435d6`；原行SHA1（Git blob）：`6a907f50f842248787c901b0db811633cf365a73`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-2 DOCS_ONLY，父基线 [181999e0](https://github.com/ddqqbb/qsp/commit/181999e0343bb0fd593bcc8d09c5adfaf687fab5)。Human已认可J09-1 PF-39/40、TR-18/19全部74验收设计、自检及同步、J09-1-N01～03；认可J09-2前置PASS_WITH_NOTES、J09-2-PRE-N01～06、PF-41/TR-20/21及四文件授权。以下定向扩展原生命周期主定义；此前CREATE/START限定语义、正文及验收完整保持。依据[R01](../../05-PENDING.md#r01)、[E02](../../05-PENDING.md#e02)、[E04](../../05-PENDING.md#e04)、[E05](../../05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[原子集合](../../03-DATABASE.md#transactions)及[原TR-12](../trading/EXECUTION.md#tr-12)。本批不编制最终结束提交、冻结摘要、资产交接或活动资格释放；J09-3另获授权。全部NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J09-2 DOCS_ONLY，父基线 [181999e0](https://github.com/ddqqbb/qsp/commit/181999e0343bb0fd593bcc8d09c5adfaf687fab5)。Human已认可J09-1 PF-39/40、TR-18/19全部74验收设计、自检及同步、J09-1-N01～03；认可J09-2前置PASS_WITH_NOTES、J09-2-PRE-N01～06、PF-41/TR-20/21及四文件授权。以下定向扩展原生命周期主定义；此前CREATE/START限定语义、正文及验收完整保持。依据[R01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r01)、[E02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e02)、[E04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e04)、[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[原子集合](../../03-DATABASE.md#transactions)及[原TR-12](../trading/EXECUTION.md#tr-12)。本批不编制最终结束提交、冻结摘要、资产交接或活动资格释放；J09-3另获授权。全部NOT_EXECUTED。
~~~~

### C-106 docs/V4.0/modules/portfolio/LIFECYCLE.md:250

- 原Blob：`64063ab1623d7ffc5ca0d411a613c6cce1d435d6`；原行SHA1（Git blob）：`e68696aca35afff023a99e5c5092d1235c696a41`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-3 DOCS_ONLY，父基线 [ad84f47a](https://github.com/ddqqbb/qsp/commit/ad84f47ac1b4db69376925e97909b593d4cf94e5)。Human认可J09-2完整编制、自检/实际同步及J09-2-N01～03，认可J09-3定点前置PASS_WITH_NOTES、J09-3-PRE-N01～06、PF-42/43、TR-22/23及五文件白名单。原PF-39～41及56验收、CREATE/START及END_ENTRY/END_CLOSURE_CHECK全部原文保持；本节与[PF-43](#pf-43)、[TR-22](../trading/LIFECYCLE.md#tr-22)、[TR-23](../trading/LEGACY.md#tr-23)、[Strategy最终参与](../strategy/CONTROL.md#real-final-runtime)构成唯一最终结束合同。依据[R01](../../05-PENDING.md#r01)、[E02](../../05-PENDING.md#e02)/[E04](../../05-PENDING.md#e04)/[E05](../../05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[DATABASE](../../03-DATABASE.md#transactions)、[原经济](ECONOMICS.md#pf-01)及[独立NAV](RISK.md#pf-17)。不提前编制J09-4解除待办、J09-5清理或正式迁移；全部NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J09-3 DOCS_ONLY，父基线 [ad84f47a](https://github.com/ddqqbb/qsp/commit/ad84f47ac1b4db69376925e97909b593d4cf94e5)。Human认可J09-2完整编制、自检/实际同步及J09-2-N01～03，认可J09-3定点前置PASS_WITH_NOTES、J09-3-PRE-N01～06、PF-42/43、TR-22/23及五文件白名单。原PF-39～41及56验收、CREATE/START及END_ENTRY/END_CLOSURE_CHECK全部原文保持；本节与[PF-43](#pf-43)、[TR-22](../trading/LIFECYCLE.md#tr-22)、[TR-23](../trading/LEGACY.md#tr-23)、[Strategy最终参与](../strategy/CONTROL.md#real-final-runtime)构成唯一最终结束合同。依据[R01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r01)、[E02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e02)/[E04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e04)/[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[DATABASE](../../03-DATABASE.md#transactions)、[原经济](ECONOMICS.md#pf-01)及[独立NAV](RISK.md#pf-17)。不提前编制J09-4解除待办、J09-5清理或正式迁移；全部NOT_EXECUTED。
~~~~

### C-107 docs/V4.0/modules/portfolio/LIFECYCLE.md:431

- 原Blob：`64063ab1623d7ffc5ca0d411a613c6cce1d435d6`；原行SHA1（Git blob）：`b95a76352804f52fa8f0b0989de45268ee653605`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-4 DOCS_ONLY，父基线 [8573548b](https://github.com/ddqqbb/qsp/commit/8573548b9b8d0397833e2c379882ad57be3106ee)。Human认可J09-3完整成果及N01～03、J09-4前置PASS_WITH_NOTES/PRE-N01～06、A-01方案A及三文件授权。依据[E03/E05](../../05-PENDING.md#e05)、[PF-43](#pf-43)、[PF-06](CAPITAL.md#pf-06)/[PF-10](CAPITAL.md#pf-10)、[PF-01～04](ECONOMICS.md#pf-01)/[PF-20](ECONOMICS.md#pf-20)、[TR-12](../trading/EXECUTION.md#tr-12)、[TR-24/25](../trading/LEGACY.md#tr-24)。原全部初始、START、ENDING及最终交接保持；仅E05本人明确处理的P实际参与，不建立第二经济账/占用或通用资金释放服务。全部NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J09-4 DOCS_ONLY，父基线 [8573548b](https://github.com/ddqqbb/qsp/commit/8573548b9b8d0397833e2c379882ad57be3106ee)。Human认可J09-3完整成果及N01～03、J09-4前置PASS_WITH_NOTES/PRE-N01～06、A-01方案A及三文件授权。依据[E03/E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[PF-43](#pf-43)、[PF-06](CAPITAL.md#pf-06)/[PF-10](CAPITAL.md#pf-10)、[PF-01～04](ECONOMICS.md#pf-01)/[PF-20](ECONOMICS.md#pf-20)、[TR-12](../trading/EXECUTION.md#tr-12)、[TR-24/25](../trading/LEGACY.md#tr-24)。原全部初始、START、ENDING及最终交接保持；仅E05本人明确处理的P实际参与，不建立第二经济账/占用或通用资金释放服务。全部NOT_EXECUTED。
~~~~

### C-108 docs/V4.0/modules/portfolio/LIFECYCLE.md:525

- 原Blob：`64063ab1623d7ffc5ca0d411a613c6cce1d435d6`；原行SHA1（Git blob）：`8dfe8e88d04746b93f339a8d815b40149acaac09`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-5 DOCS_ONLY，父基线 [46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)。Human认可J09-4完整成果/N01～03、J09-5前置PASS_WITH_NOTES/PRE-N01～08及五文件授权。依据[R01](../../05-PENDING.md#r01)、[R07](../../05-PENDING.md#r07)、[E04/E05](../../05-PENDING.md#r10-real-end)、[SYSTEM](../../02-SYSTEM.md#retention)/[DATABASE](../../03-DATABASE.md#transactions)、[PF-42～44](#pf-42)及[TR-26/27](../trading/LIFECYCLE.md#tr-26)。P周期/公共资产及经济唯一权威，T组织本人操作，S/A仅其自有数据。全部NOT_EXECUTED；不提前关闭E05-N04。
~~~~
替换全文：
~~~~text
> J09-5 DOCS_ONLY，父基线 [46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)。Human认可J09-4完整成果/N01～03、J09-5前置PASS_WITH_NOTES/PRE-N01～08及五文件授权。依据[R01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r01)、[R07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r07)、[E04/E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r10-real-end)、[SYSTEM](../../02-SYSTEM.md#retention)/[DATABASE](../../03-DATABASE.md#transactions)、[PF-42～44](#pf-42)及[TR-26/27](../trading/LIFECYCLE.md#tr-26)。P周期/公共资产及经济唯一权威，T组织本人操作，S/A仅其自有数据。全部NOT_EXECUTED；不提前关闭E05-N04。
~~~~

### C-109 docs/V4.0/modules/portfolio/POSITION.md:18

- 原Blob：`cfa0a7f2ab4a264a08b8ea1b4401475c7e0fae08`；原行SHA1（Git blob）：`f73eb086286a60dd9b266490580548cc1f20c378`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
PF-11三个候选HTTP供本人查看、预览/确认；J10核实际查询组合，不新增独立容量预占、关闭或恢复HTTP。PF-14/15复用实际经济与查询，PF-16仅本人预览/确认；PF-12～16不新增公开Java组；J05以既有PortfolioDecisionInput提供原事实，J06定版Trading实际接纳调用。唯一经济权威及原根复用[ECONOMICS PF-01～04](ECONOMICS.md#pf-01)、[CAPITAL PF-08～10](CAPITAL.md#pf-08)。依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)、[R01](../../05-PENDING.md#r01)、[R10](../../05-PENDING.md#r10)、[BUY](../strategy/BUY.md#opportunity-facts)、[EVALUATION](../strategy/EVALUATION.md)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)、[原容量合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#capacity)。
~~~~
替换全文：
~~~~text
PF-11三个候选HTTP供本人查看、预览/确认；J10核实际查询组合，不新增独立容量预占、关闭或恢复HTTP。PF-14/15复用实际经济与查询，PF-16仅本人预览/确认；PF-12～16不新增公开Java组；J05以既有PortfolioDecisionInput提供原事实，J06定版Trading实际接纳调用。唯一经济权威及原根复用[ECONOMICS PF-01～04](ECONOMICS.md#pf-01)、[CAPITAL PF-08～10](CAPITAL.md#pf-08)。依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)、[R01](../../01-INDEX.md#joint-real)、[R10](../../01-INDEX.md#joint-contract-navigation)、[BUY](../strategy/BUY.md#opportunity-facts)、[EVALUATION](../strategy/EVALUATION.md)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)、[原容量合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#capacity)。
~~~~

### C-110 docs/V4.0/modules/portfolio/QUERY.md:23

- 原Blob：`ba2a6809d9beec303fdb16392081ac2941e6c6cb`；原行SHA1（Git blob）：`d4ca210017494ea2ecacc86264a8ae29a5e5c4e4`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据 [SYSTEM共同HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)、[窗口](../../02-SYSTEM.md#workspaces)、[共同未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE精度](../../03-DATABASE.md#data-semantics)、[ST-52动态分页](../strategy/HISTORY.md#history-pagination)、[ST-59](../strategy/HISTORY.md#stream-seam)、[R10 E02/E04/E05](../../05-PENDING.md#r10-real-end)、[R07](../../05-PENDING.md#r07)及[PF-45](LIFECYCLE.md#pf-45)。旧V3固定批准继承 d6932fe28e0678db858b5ad14aea20b545ca5d7e，只在已确认变更范围内替代。以下为自有只读DTO，不把写入方法、锁对象、私有实体、内部依赖全集或密钥暴露给浏览器。
~~~~
替换全文：
~~~~text
依据 [SYSTEM共同HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)、[窗口](../../02-SYSTEM.md#workspaces)、[共同未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE精度](../../03-DATABASE.md#data-semantics)、[ST-52动态分页](../strategy/HISTORY.md#history-pagination)、[ST-59](../strategy/HISTORY.md#stream-seam)、[R10 E02/E04/E05](../../01-INDEX.md#joint-real)、[R07](../../01-INDEX.md#joint-history)及[PF-45](LIFECYCLE.md#pf-45)。旧V3固定批准继承 d6932fe28e0678db858b5ad14aea20b545ca5d7e，只在已确认变更范围内替代。以下为自有只读DTO，不把写入方法、锁对象、私有实体、内部依赖全集或密钥暴露给浏览器。
~~~~

### C-111 docs/V4.0/modules/portfolio/QUERY.md:161

- 原Blob：`ba2a6809d9beec303fdb16392081ac2941e6c6cb`；原行SHA1（Git blob）：`7729602c1171c457f89e2abc145870c87a6cf38b`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
只读原经济合同已可靠保存且有实际展示用途的历史，非审计导出、全量账本、投资分析、普通P/H判断历史或全采样NAV曲线。原[R07](../../05-PENDING.md#r07)、[E04](../../05-PENDING.md#e04)及PF-45保留限制优先。无实际保存的显示点不插值、补算、复原或强制追加留存。
~~~~
替换全文：
~~~~text
只读原经济合同已可靠保存且有实际展示用途的历史，非审计导出、全量账本、投资分析、普通P/H判断历史或全采样NAV曲线。原[R07](../../01-INDEX.md#joint-history)、[E04](LIFECYCLE.md#pf-42)及PF-45保留限制优先。无实际保存的显示点不插值、补算、复原或强制追加留存。
~~~~

### C-112 docs/V4.0/modules/portfolio/RISK.md:15

- 原Blob：`92b518c269e499401d36a1604155a4ac9eef85cd`；原行SHA1（Git blob）：`d032bd7ab2fcb8a40dff02328977be3479a3c979`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
三个候选HTTP供真实只读及本人恢复，不新增公开Java组。J05既有PortfolioDecisionInput承接准确风险依据；J06执行前核实际保护。复用[CAPITAL PF-05～10](CAPITAL.md#pf-05)、[POSITION PF-11～16](POSITION.md#pf-11)、[ECONOMICS PF-01～04](ECONOMICS.md#pf-01)。依据：[R10 D01/D02](../../05-PENDING.md#r10-nav)、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)、[Market PRICE](../market/PRICE.md#mk-18)、[Strategy CONTROL](../strategy/CONTROL.md#control-api)、[固定V3经济§7](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#nav)、[固定V3账户流](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#flow-delivery)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)。R10明确替换旧BNB纳入运行NAV规则，其他未替代保护保持。
~~~~
替换全文：
~~~~text
三个候选HTTP供真实只读及本人恢复，不新增公开Java组。J05既有PortfolioDecisionInput承接准确风险依据；J06执行前核实际保护。复用[CAPITAL PF-05～10](CAPITAL.md#pf-05)、[POSITION PF-11～16](POSITION.md#pf-11)、[ECONOMICS PF-01～04](ECONOMICS.md#pf-01)。依据：[R10 D01/D02](../../01-INDEX.md#joint-nav)、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)、[Market PRICE](../market/PRICE.md#mk-18)、[Strategy CONTROL](../strategy/CONTROL.md#control-api)、[固定V3经济§7](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#nav)、[固定V3账户流](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md#flow-delivery)、[固定V3 Portfolio](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/PORTFOLIO.md)。R10明确替换旧BNB纳入运行NAV规则，其他未替代保护保持。
~~~~

### C-113 docs/V4.0/modules/trading/README.md:67

- 原Blob：`a581bef13a8401bb30745d7220c784b1f7f0dce8`；原行SHA1（Git blob）：`5d7124fe0e48dbf01002708271197bf8c542a3ab`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[PENDING](../../05-PENDING.md)为共同安全、资源、全序、未知、数据及待验权威。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类核真实symbol/scope。原可靠结果与当前事实、当前资格分离，接纳、Claim/Permit、真实发送H、受理、成交、归并、经济应用、ACK各自独立。确认绑定原身份/修订/真实影响，预览不预占/取证/写入，真实失败、未知、局部事实、合法删除及可信空分开。不从SSE/HTTP成功、当前同量订单、查无、ACK或显示舍入推许可或原操作结局。保P01/P02 HUMAN_PASS、全部R01～R10、原验收/NOTE和P04/P05/P06责任。
~~~~
替换全文：
~~~~text
[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[正式联合合同](../../01-INDEX.md#joint-contract-navigation)为共同安全、资源、全序、未知、数据及待验权威。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类核真实symbol/scope。原可靠结果与当前事实、当前资格分离，接纳、Claim/Permit、真实发送H、受理、成交、归并、经济应用、ACK各自独立。确认绑定原身份/修订/真实影响，预览不预占/取证/写入，真实失败、未知、局部事实、合法删除及可信空分开。不从SSE/HTTP成功、当前同量订单、查无、ACK或显示舍入推许可或原操作结局。保P01/P02 HUMAN_PASS、全部R01～R10、原验收/NOTE和P04/P05/P06责任。
~~~~

### C-114 docs/V4.0/modules/trading/FACTS.md:18

- 原Blob：`41792bf3a741837d89905f2bf001dd1657452c44`；原行SHA1（Git blob）：`0f353357a34026ec70b0ed17d5f232678fd4136e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R10](../../05-PENDING.md#r10)、[E05](../../05-PENDING.md#e05)、[V3 Trading固定批准原文](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[V3经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[V3账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[V3模拟合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md)。旧STOP/ONLY_NEW、固定T/F、单BTCUSDT、全量普通轮留存按最新决议替换。
~~~~
替换全文：
~~~~text
依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R10](../../01-INDEX.md#joint-contract-navigation)、[E05](../../01-INDEX.md#joint-legacy)、[V3 Trading固定批准原文](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[V3经济合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[V3账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[V3模拟合同](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md)。旧STOP/ONLY_NEW、固定T/F、单BTCUSDT、全量普通轮留存按最新决议替换。
~~~~

### C-115 docs/V4.0/modules/trading/EXECUTION.md:26

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`3e030ab340266c2dd1447a48dcb5e87a12b8bb56`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[原N1固定V3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[R03](../../05-PENDING.md#r03)、[R05](../../05-PENDING.md#r05)、[R09](../../05-PENDING.md#r09)、[R10](../../05-PENDING.md#r10)、[J04](../strategy/TAKE-PROFIT.md#st-41)。V3单活动REAL改为R10每symbol独立活动周期，全程序真实出口和共同门仍唯一；STOP/ONLY_NEW专属撤单已取消，原安全撤核、本人单撤及R05接管独立。原N1四层防线保持，实际Claim/Permit/发送H由TR-08/09主定义；文档不制造真实发送资格。
~~~~
替换全文：
~~~~text
依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[原N1固定V3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[R03](../../01-INDEX.md#joint-control)、[R05](../../01-INDEX.md#joint-stop-loss)、[R09](../../01-INDEX.md#joint-profit)、[R10](../../01-INDEX.md#joint-contract-navigation)、[J04](../strategy/TAKE-PROFIT.md#st-41)。V3单活动REAL改为R10每symbol独立活动周期，全程序真实出口和共同门仍唯一；STOP/ONLY_NEW专属撤单已取消，原安全撤核、本人单撤及R05接管独立。原N1四层防线保持，实际Claim/Permit/发送H由TR-08/09主定义；文档不制造真实发送资格。
~~~~

### C-116 docs/V4.0/modules/trading/EXECUTION.md:347

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`68dc96268d49b9b598a34c0b4128c26b3a443192`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
唯一主定义承接[固定批准V3 Trading §3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#transactions)、[R03](../../05-PENDING.md#r03)、[R10](../../05-PENDING.md#r10)及[N1原责任](../../04-DEVELOPMENT.md#decision-verification)。同机、单体、固定实际数据身份，全程序唯一真实私有写出口；R10多symbol独立活动REAL周期不拆OS锁/共同门/适配出口。保证范围为每个准确原request或cancelOperation**至多一次QSP外发尝试**及本地相关控制和实际H的可证先后；不保证交易所exactly-once、受理、成交、远端行情/权限同步或控制后旧单不再成交。不为无法证明的传输失败重新取得一次资格。
~~~~
替换全文：
~~~~text
唯一主定义承接[固定批准V3 Trading §3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#transactions)、[R03](../../01-INDEX.md#joint-control)、[R10](../../01-INDEX.md#joint-contract-navigation)及[N1原责任](../../04-DEVELOPMENT.md#decision-verification)。同机、单体、固定实际数据身份，全程序唯一真实私有写出口；R10多symbol独立活动REAL周期不拆OS锁/共同门/适配出口。保证范围为每个准确原request或cancelOperation**至多一次QSP外发尝试**及本地相关控制和实际H的可证先后；不保证交易所exactly-once、受理、成交、远端行情/权限同步或控制后旧单不再成交。不为无法证明的传输失败重新取得一次资格。
~~~~

### C-117 docs/V4.0/modules/trading/EXECUTION.md:552

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`acb041bd50dccdc9b9db6ce4bbf24ac755cba2f3`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
承接[固定V3 Trading §2.2/2.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[固定V3 Shadow §3.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md)、[R03/R05](../../05-PENDING.md#r03)、[PF-32](../portfolio/ECONOMICS.md#pf-32)、[原控制](../strategy/CONTROL.md#order-boundary)及[E05](../../05-PENDING.md#e05)。原TR-A01=B（无批撤）、TR-A04=A（自动恢复与人工许可分离）、TR-A05=B（仅提醒参考缺证的本人本次专门风险确认）保持；旧STOP/ONLY_NEW专属撤单已按R03取消，不复活。人工、自动、外部真实事实按原权威独立；不为外部/遗留订单新增QSP交易授权，不在旧REAL周期发撤。本人在Binance处理E05遗留单。本人准确单撤仅限原允许管理/操作的真实对象，不因看到任意账户订单、同symbol或外部clientId取得新权限；外部/人工订单绝不由自动安全撤核或R05接管擅自取消。
~~~~
替换全文：
~~~~text
承接[固定V3 Trading §2.2/2.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[固定V3 Shadow §3.3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md)、[R03/R05](../../01-INDEX.md#joint-control)、[PF-32](../portfolio/ECONOMICS.md#pf-32)、[原控制](../strategy/CONTROL.md#order-boundary)及[E05](../../01-INDEX.md#joint-legacy)。原TR-A01=B（无批撤）、TR-A04=A（自动恢复与人工许可分离）、TR-A05=B（仅提醒参考缺证的本人本次专门风险确认）保持；旧STOP/ONLY_NEW专属撤单已按R03取消，不复活。人工、自动、外部真实事实按原权威独立；不为外部/遗留订单新增QSP交易授权，不在旧REAL周期发撤。本人在Binance处理E05遗留单。本人准确单撤仅限原允许管理/操作的真实对象，不因看到任意账户订单、同symbol或外部clientId取得新权限；外部/人工订单绝不由自动安全撤核或R05接管擅自取消。
~~~~

### C-118 docs/V4.0/modules/trading/EXECUTION.md:857

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`7e003a14e8c9142bf8c69c4372e456758e73fb3b`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
- H01固定S历史依据保持，普通行情/已覆盖收费估值超L不重价或单独否决。H02真实失效边界独立于取消回执：R05同share接管及条件性替换须原合法有效触发，真实撤中partial/basis实变、控制/锁/重启等按原ST-42～45判；原单可靠闭包后才由后续合法正式轮重新判断，零成交且原basis/授权/触发适用可保原S/trigger，不自动重挂或复活过期Candidate。本人接管需新余量预览确认。J07完整接管及共同模拟不提前展开。
~~~~
替换全文：
~~~~text
- H01固定S历史依据保持，普通行情/已覆盖收费估值超L不重价或单独否决。H02真实失效边界独立于取消回执：R05同share接管及条件性替换须原合法有效触发，真实撤中partial/basis实变、控制/锁/重启等按原ST-42～45判；原单可靠闭包后才由后续合法正式轮重新判断，零成交且原basis/授权/触发适用可保原S/trigger，不自动重挂或复活过期Candidate。本人接管需新余量预览确认。实际完整接管见[TR-13](#tr-13)，共同模拟见[TR-14～17](SIMULATION.md#tr-14)。
~~~~

### C-119 docs/V4.0/modules/trading/EXECUTION.md:858

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`deda1ffb8a37a397b0f53ad24231a3252f9262ee`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
- [E05](../../05-PENDING.md#e05)已结束REAL的原请求/订单/未核费用等必要责任依法在J09原结束事务交接公共范围；可靠未交接且迟到封闭者按原未用解除，不虚构遗留订单。真实尚未清者保原clientOrderId及后续可靠orderId同一记录、原预占/必要已应用分量及影响；不是新订单、第二预占或新逻辑买入。结束/冻结摘要、原责任交接及活动资格释放同原事务的具体定义留J09，不以本地关闭某单代表结束周期；已有原遗留表只沿原设计，TR-12不新建数据表。
~~~~
替换全文：
~~~~text
- [E05](../../01-INDEX.md#joint-legacy)已结束REAL的原请求/订单/未核费用等必要责任依法在J09原结束事务交接公共范围；可靠未交接且迟到封闭者按原未用解除，不虚构遗留订单。真实尚未清者保原clientOrderId及后续可靠orderId同一记录、原预占/必要已应用分量及影响；不是新订单、第二预占或新逻辑买入。结束/冻结摘要、原责任交接及活动资格释放同原事务的具体定义见[PF-42/43](../portfolio/LIFECYCLE.md#pf-42)、[TR-22](LIFECYCLE.md#tr-22)与[TR-23](LEGACY.md#tr-23)，不以本地关闭某单代表结束周期；已有原遗留表只沿原设计，TR-12不新建数据表。
~~~~

### C-120 docs/V4.0/modules/trading/EXECUTION.md:859

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`b391b68014d890cb21d3d8eefd38da7785dde955`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
- 已结束旧周期只处理实际尚未反映的公共原根/资产/费用及实际新影响，保旧根防重、不加入新同symbol运行容量、不回写冻结收益/NAV/H。E05固定保留额度按原已认可人工按需核对调整/解除（不是实际余额或远端冻结）；不为每遗留单持续定时核查/自动发撤，公共常规账户核对及实际执行资格仍核共享影响。本人在Binance处理，后续E05核对并确认、必要E03协助和安全删除留J08/09/10，不能用原活动关闭自动解除遗留额度；无关旧成本/历史BNB等值不强求重算，实际公共责任、原已应用量及真实影响充分才可靠解除。冻结摘要删除不级联原待办/安全依据。
~~~~
替换全文：
~~~~text
- 已结束旧周期只处理实际尚未反映的公共原根/资产/费用及实际新影响，保旧根防重、不加入新同symbol运行容量、不回写冻结收益/NAV/H。E05固定保留额度按原已认可人工按需核对调整/解除（不是实际余额或远端冻结）；不为每遗留单持续定时核查/自动发撤，公共常规账户核对及实际执行资格仍核共享影响。本人在Binance处理，后续E05核对及独立调整/完成确认见[TR-24/25](LEGACY.md#tr-24)、[PF-44](../portfolio/LIFECYCLE.md#pf-44)，必要E03协助见[AC-19](../account/RECONCILIATION.md#ac-19)、[TR-35](#tr-35)、[PF-50](../portfolio/ECONOMICS.md#pf-50)，安全清理见[TR-26/27](LIFECYCLE.md#tr-26)，不能用原活动关闭自动解除遗留额度；无关旧成本/历史BNB等值不强求重算，实际公共责任、原已应用量及真实影响充分才可靠解除。冻结摘要删除不级联原待办/安全依据。
~~~~

### C-121 docs/V4.0/modules/trading/EXECUTION.md:860

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`4fb7cc2070b2b184671c0725d40456f563da246e`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
- SHADOW/BT只核自身原模拟事实/可靠观察、固定历史/合法处理钟及虚拟资源；原可靠建单/取消/全成零成、正常终止或异常四条件与可信检查点仍J07/P04，未证不补模拟成交/清场。不走真实Account、OS门、Claim/Permit/H或E05公共交接。
~~~~
替换全文：
~~~~text
- SHADOW/BT只核自身原模拟事实/可靠观察、固定历史/合法处理钟及虚拟资源；原可靠建单/取消/全成零成、正常终止或异常四条件与可信检查点见[TR-14～17](SIMULATION.md#tr-14)、[BT-18～21](../backtest/EXECUTION.md#bt-18)、[SH-11～13](../shadow/EXECUTION.md#sh-11)，未证不补模拟成交/清场。不走真实Account、OS门、Claim/Permit/H或E05公共交接。
~~~~

### C-122 docs/V4.0/modules/trading/EXECUTION.md:962

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`1adc8b9f18683e137581c14d61d4ccf962185437`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
**prepareTakeover / executeOriginalTakeover / recheckRegisteredTakeover**（Trading内部职责，沿原可靠STOP_LOSS Candidate及原请求/取消/事实入口；不是新交易类型、独立取消Candidate、后台接管任务或公开接口）。主定义承接[ST-42～45](../strategy/STOP-LOSS.md#st-42)、[ST-45条件性替换](../strategy/STOP-LOSS.md#takeover-feasibility)、[H02](../strategy/STOP-LOSS.md#st-44)、[ST-50原策略复核](../strategy/EVALUATION.md#candidate-execution-boundary)、[R05](../../05-PENDING.md#r05)、[J04已确认方案B](../strategy/TAKE-PROFIT.md#st-41)、[PF-31](../portfolio/ECONOMICS.md#pf-31)、[PF-32已确认方案A](../portfolio/ECONOMICS.md#pf-32)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[PF-33～37](../portfolio/DECISION-INPUT.md#functions)、[TR-05～12](#functions)。只接管准确同一share的原QSP FIXED/TRAILING自动止盈责任；真实、模拟同原业务语义而各自原执行边界。先核替换可行，再依法封闭未交接原请求或取消准确有效原单，可靠核清原责任，后续新合法正式轮才可判断新止损。无第二占用、第二取消出口、自动换单或同一跨网络ACID事务。
~~~~
替换全文：
~~~~text
**prepareTakeover / executeOriginalTakeover / recheckRegisteredTakeover**（Trading内部职责，沿原可靠STOP_LOSS Candidate及原请求/取消/事实入口；不是新交易类型、独立取消Candidate、后台接管任务或公开接口）。主定义承接[ST-42～45](../strategy/STOP-LOSS.md#st-42)、[ST-45条件性替换](../strategy/STOP-LOSS.md#takeover-feasibility)、[H02](../strategy/STOP-LOSS.md#st-44)、[ST-50原策略复核](../strategy/EVALUATION.md#candidate-execution-boundary)、[R05](../../01-INDEX.md#joint-stop-loss)、[J04已确认方案B](../strategy/TAKE-PROFIT.md#st-41)、[PF-31](../portfolio/ECONOMICS.md#pf-31)、[PF-32已确认方案A](../portfolio/ECONOMICS.md#pf-32)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[PF-33～37](../portfolio/DECISION-INPUT.md#functions)、[TR-05～12](#functions)。只接管准确同一share的原QSP FIXED/TRAILING自动止盈责任；真实、模拟同原业务语义而各自原执行边界。先核替换可行，再依法封闭未交接原请求或取消准确有效原单，可靠核清原责任，后续新合法正式轮才可判断新止损。无第二占用、第二取消出口、自动换单或同一跨网络ACID事务。
~~~~

### C-123 docs/V4.0/modules/trading/EXECUTION.md:1176

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`69f40f49b3e20cda9bc49d942e15f0967fba3b35`。
- 类型：历史引用固定。

原文：
~~~~text
> J10-4 DOCS_ONLY。继承[TR-01～04](FACTS.md#tr-01)、[原N3及订单归属实际编排](#n3-local-orchestration)、[TR-12](#tr-12)、[AC-07原归属](../account/RECONCILIATION.md#attribution-resolution)、[AC-19共同归属HTTP](../account/RECONCILIATION.md#ac-19)、[AC-17/18](../account/SOURCE.md#ac-17)、[PF-02/03/25](../portfolio/ECONOMICS.md#pf-02)、[E03/E05](../../05-PENDING.md#e03)。本节只追加本人受控入口及公共原事实效果读取；原TR-05～13全部正文224验收及原公开接口保持。0新增公开Java方法/组、数据表、服务、SSE或真实写出口。所有工程NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J10-4 DOCS_ONLY。继承[TR-01～04](FACTS.md#tr-01)、[原N3及订单归属实际编排](#n3-local-orchestration)、[TR-12](#tr-12)、[AC-07原归属](../account/RECONCILIATION.md#attribution-resolution)、[AC-19共同归属HTTP](../account/RECONCILIATION.md#ac-19)、[AC-17/18](../account/SOURCE.md#ac-17)、[PF-02/03/25](../portfolio/ECONOMICS.md#pf-02)、[E03/E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e03)。本节只追加本人受控入口及公共原事实效果读取；原TR-05～13全部正文224验收及原公开接口保持。0新增公开Java方法/组、数据表、服务、SSE或真实写出口。所有工程NOT_EXECUTED。
~~~~

### C-124 docs/V4.0/modules/trading/EXECUTION.md:1260

- 原Blob：`55c6634b3cc1e69608b70677b028b0e9367540ca`；原行SHA1（Git blob）：`3b3577a5a0f9a22c0ccb186fd21187dac6453b67`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据[SYSTEM恢复](../../02-SYSTEM.md#recovery)/[备份留存](../../02-SYSTEM.md#retention)/[共同全序](../../02-SYSTEM.md#coordination)/[原结果未知](../../02-SYSTEM.md#operation-recovery)/[HTTP](../../02-SYSTEM.md#http-contract)、[原DATABASE](../../03-DATABASE.md#trading-data)、[原N1 OS排他](#os-egress-lock)/[真实H](#n1-claim-h)、[AC-20](../account/RECONCILIATION.md#ac-20)、[P灾后公共截面](../portfolio/CAPITAL.md#disaster-public-cut)/[早序资格](../portfolio/LIFECYCLE.md#disaster-cycle-check)、[S旧执行封闭](../strategy/CONTROL.md#real-recovery-closure)、[原ST-21/22](../strategy/CONTROL.md#recovery-boundary)、[AC-10混用](../account/RECONCILIATION.md#mixing-release)、[PF-19风险](../portfolio/RISK.md#pf-19)、[R10 E05](../../05-PENDING.md#e05)。固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及已确认替代范围保持。不新增R11，不以本功能替代工程安全证据。
~~~~
替换全文：
~~~~text
依据[SYSTEM恢复](../../02-SYSTEM.md#recovery)/[备份留存](../../02-SYSTEM.md#retention)/[共同全序](../../02-SYSTEM.md#coordination)/[原结果未知](../../02-SYSTEM.md#operation-recovery)/[HTTP](../../02-SYSTEM.md#http-contract)、[原DATABASE](../../03-DATABASE.md#trading-data)、[原N1 OS排他](#os-egress-lock)/[真实H](#n1-claim-h)、[AC-20](../account/RECONCILIATION.md#ac-20)、[P灾后公共截面](../portfolio/CAPITAL.md#disaster-public-cut)/[早序资格](../portfolio/LIFECYCLE.md#disaster-cycle-check)、[S旧执行封闭](../strategy/CONTROL.md#real-recovery-closure)、[原ST-21/22](../strategy/CONTROL.md#recovery-boundary)、[AC-10混用](../account/RECONCILIATION.md#mixing-release)、[PF-19风险](../portfolio/RISK.md#pf-19)、[R10 E05](../../01-INDEX.md#joint-legacy)。固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及已确认替代范围保持。不新增R11，不以本功能替代工程安全证据。
~~~~

### C-125 docs/V4.0/modules/trading/SIMULATION.md:20

- 原Blob：`5841b0dec10a35d6a3e85f239449566540714f3c`；原行SHA1（Git blob）：`37b64a162a886a0df6fc5bae04f3754acbe80862`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据：[固定V3 SIMULATION §1～6][v3-sim]、[V3 Trading][v3-trading]、[V3 Backtest][v3-bt]、[V3 Shadow][v3-sh]、[V3 VERIFICATION][v3-verify]；[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R03](../../05-PENDING.md#r03)、[R07](../../05-PENDING.md#r07)、[R10](../../05-PENDING.md#r10)、[TR-01～04](FACTS.md#tr-01)、[TR-05～13](EXECUTION.md#functions)。V4定向替代旧BTCUSDT单交易对、Shadow四模式/STOP、普通正式轮完整长期留存，其余原模拟语义保持。本文件主定义共同模拟执行，不复制Portfolio经济、Strategy算法或P04生命周期。
~~~~
替换全文：
~~~~text
依据：[固定V3 SIMULATION §1～6][v3-sim]、[V3 Trading][v3-trading]、[V3 Backtest][v3-bt]、[V3 Shadow][v3-sh]、[V3 VERIFICATION][v3-verify]；[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R03](../../01-INDEX.md#joint-control)、[R07](../../01-INDEX.md#joint-history)、[R10](../../01-INDEX.md#joint-contract-navigation)、[TR-01～04](FACTS.md#tr-01)、[TR-05～13](EXECUTION.md#functions)。V4定向替代旧BTCUSDT单交易对、Shadow四模式/STOP、普通正式轮完整长期留存，其余原模拟语义保持。本文件主定义共同模拟执行，不复制Portfolio经济、Strategy算法或P04生命周期。
~~~~

### C-126 docs/V4.0/modules/trading/SIMULATION.md:485

- 原Blob：`5841b0dec10a35d6a3e85f239449566540714f3c`；原行SHA1（Git blob）：`a87751e7349265a8394654d3a6365fab831b0e7f`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
**TradingSimulationApi.readExecutionProgress / reconcileOriginal / closeExecutionForEnd** 与原TR-14/15四方法组成最小实际模拟编排合同；原[TR-13](EXECUTION.md#tr-13)、[TR-14](#tr-14)、[TR-15](#tr-15)、[TR-16](#tr-16)实际事实/原权限及原交易经济不改。依据：[固定V3 SIMULATION §2/5/6][v3-sim]、[BACKTEST §4～5][v3-bt]、[SHADOW §3～6][v3-sh]、[VERIFICATION][v3-verify]、[SYSTEM资源与恢复](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#transactions)、[R03](../../05-PENDING.md#r03)、[R07](../../05-PENDING.md#r07)、[R10 Backtest](../../05-PENDING.md#f03)/[Shadow](../../05-PENDING.md#f04)、[ST-46～51](../strategy/EVALUATION.md#st-47)。本功能只定义共同执行的实际顺序、可见原效果、可靠封闭与编排接缝；Backtest历史槽/数据集/任务及Shadow生命周期仍由P04主定义。
~~~~
替换全文：
~~~~text
**TradingSimulationApi.readExecutionProgress / reconcileOriginal / closeExecutionForEnd** 与原TR-14/15四方法组成最小实际模拟编排合同；原[TR-13](EXECUTION.md#tr-13)、[TR-14](#tr-14)、[TR-15](#tr-15)、[TR-16](#tr-16)实际事实/原权限及原交易经济不改。依据：[固定V3 SIMULATION §2/5/6][v3-sim]、[BACKTEST §4～5][v3-bt]、[SHADOW §3～6][v3-sh]、[VERIFICATION][v3-verify]、[SYSTEM资源与恢复](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#transactions)、[R03](../../01-INDEX.md#joint-control)、[R07](../../01-INDEX.md#joint-history)、[R10 Backtest](../../01-INDEX.md#joint-backtest)/[Shadow](../../01-INDEX.md#joint-shadow)、[ST-46～51](../strategy/EVALUATION.md#st-47)。本功能只定义共同执行的实际顺序、可见原效果、可靠封闭与编排接缝；Backtest历史槽/数据集/任务及Shadow生命周期仍由P04主定义。
~~~~

### C-127 docs/V4.0/modules/trading/ACCOUNT-BINDING.md:20

- 原Blob：`94261bac1a6ac26112c4db6bfd2b5e33fea20d3c`；原行SHA1（Git blob）：`034c30f43534aaba786c93236ff8a5153d02faef`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据[SYSTEM](../../02-SYSTEM.md#security)/[HTTP](../../02-SYSTEM.md#http-contract)/[全序](../../02-SYSTEM.md#coordination)/[未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[AC-08](../account/SECURITY.md#ac-08)/[AC-09](../account/SECURITY.md#ac-09)/[AC-07](../account/RECONCILIATION.md#ac-07)、[TR原N3编排](EXECUTION.md#n3-local-orchestration)、[TR-08](EXECUTION.md#n1-types)、[TR-12](EXECUTION.md#closure-evidence)、[PF-39/41](../portfolio/LIFECYCLE.md#pf-39)、[PF-43/44](../portfolio/LIFECYCLE.md#pf-43)、[PF公共经济截面](../portfolio/CAPITAL.md#n3-public-basis)及[本批必要用途](../portfolio/CAPITAL.md#binding-public-cut)、[R01/R10 E02/E05](../../05-PENDING.md#e02)。原固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及已确认替代范围保持。
~~~~
替换全文：
~~~~text
依据[SYSTEM](../../02-SYSTEM.md#security)/[HTTP](../../02-SYSTEM.md#http-contract)/[全序](../../02-SYSTEM.md#coordination)/[未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[AC-08](../account/SECURITY.md#ac-08)/[AC-09](../account/SECURITY.md#ac-09)/[AC-07](../account/RECONCILIATION.md#ac-07)、[TR原N3编排](EXECUTION.md#n3-local-orchestration)、[TR-08](EXECUTION.md#n1-types)、[TR-12](EXECUTION.md#closure-evidence)、[PF-39/41](../portfolio/LIFECYCLE.md#pf-39)、[PF-43/44](../portfolio/LIFECYCLE.md#pf-43)、[PF公共经济截面](../portfolio/CAPITAL.md#n3-public-basis)及[本批必要用途](../portfolio/CAPITAL.md#binding-public-cut)、[R01/R10 E02/E05](../../01-INDEX.md#joint-real)。原固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及已确认替代范围保持。
~~~~

### C-128 docs/V4.0/modules/trading/LEGACY.md:5

- 原Blob：`b893c2a59cef1f51e76b499e50fb0519cd9ab996`；原行SHA1（Git blob）：`d4ba4bf90d190bec7d3023c04260bb4579c64978`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-3 DOCS_ONLY，父基线 [ad84f47a](https://github.com/ddqqbb/qsp/commit/ad84f47ac1b4db69376925e97909b593d4cf94e5)。Human认可J09-3前置PASS_WITH_NOTES、J09-3-PRE-N01～06及五文件授权。本稿仅TR-23 E05初始遗留责任建立及必要真实迟到事实接缝；J09-4本人按需核对/确认/调整解除/待办删除、J09-5明细与摘要安全清理另授权，不先编制。依据[E02](../../05-PENDING.md#e02)/[E05](../../05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[DATABASE](../../03-DATABASE.md#legacy-data)/[原子集合](../../03-DATABASE.md#transactions)、[TR-01～04](FACTS.md#tr-01)、[TR-08～12](EXECUTION.md#tr-12)、[PF-43](../portfolio/LIFECYCLE.md#pf-43)、[TR-22](LIFECYCLE.md#tr-22)。原E05-N01～05全部待验保持，全部NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J09-3 DOCS_ONLY，父基线 [ad84f47a](https://github.com/ddqqbb/qsp/commit/ad84f47ac1b4db69376925e97909b593d4cf94e5)。Human认可J09-3前置PASS_WITH_NOTES、J09-3-PRE-N01～06及五文件授权。本稿仅TR-23 E05初始遗留责任建立及必要真实迟到事实接缝；J09-4本人按需核对/确认/调整解除/待办删除、J09-5明细与摘要安全清理另授权，不先编制。依据[E02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e02)/[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)、[DATABASE](../../03-DATABASE.md#legacy-data)/[原子集合](../../03-DATABASE.md#transactions)、[TR-01～04](FACTS.md#tr-01)、[TR-08～12](EXECUTION.md#tr-12)、[PF-43](../portfolio/LIFECYCLE.md#pf-43)、[TR-22](LIFECYCLE.md#tr-22)。原E05-N01～05全部待验保持，全部NOT_EXECUTED。
~~~~

### C-129 docs/V4.0/modules/trading/LEGACY.md:105

- 原Blob：`b893c2a59cef1f51e76b499e50fb0519cd9ab996`；原行SHA1（Git blob）：`e92e2a90820982b0a22dd82ccb4c4802266d1b31`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-4 DOCS_ONLY，父基线 [8573548b](https://github.com/ddqqbb/qsp/commit/8573548b9b8d0397833e2c379882ad57be3106ee)。Human正式认可J09-3及N01～03、J09-4前置PASS_WITH_NOTES/PRE-N01～06、A-01 HUMAN_CONFIRMED方案A及三文件授权。原TR-23只定义初始建立，本节为实际后续处理。依据[E02](../../05-PENDING.md#e02)/[E03](../../05-PENDING.md#e03)/[E05](../../05-PENDING.md#e05)、[PF-43/44](../portfolio/LIFECYCLE.md#pf-44)、[TR-01～04](FACTS.md#tr-01)、[TR-12](EXECUTION.md#tr-12)、[AC-01/05](../account/SOURCE.md#ac-05)、[AC-06/07](../account/RECONCILIATION.md#ac-06)及[SYSTEM](../../02-SYSTEM.md#coordination)。只REAL公共原责任，不重新管理旧周期，不提供遗留发撤改或新真实发送资格。全部NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J09-4 DOCS_ONLY，父基线 [8573548b](https://github.com/ddqqbb/qsp/commit/8573548b9b8d0397833e2c379882ad57be3106ee)。Human正式认可J09-3及N01～03、J09-4前置PASS_WITH_NOTES/PRE-N01～06、A-01 HUMAN_CONFIRMED方案A及三文件授权。原TR-23只定义初始建立，本节为实际后续处理。依据[E02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e02)/[E03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e03)/[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[PF-43/44](../portfolio/LIFECYCLE.md#pf-44)、[TR-01～04](FACTS.md#tr-01)、[TR-12](EXECUTION.md#tr-12)、[AC-01/05](../account/SOURCE.md#ac-05)、[AC-06/07](../account/RECONCILIATION.md#ac-06)及[SYSTEM](../../02-SYSTEM.md#coordination)。只REAL公共原责任，不重新管理旧周期，不提供遗留发撤改或新真实发送资格。全部NOT_EXECUTED。
~~~~

### C-130 docs/V4.0/modules/trading/LIFECYCLE.md:24

- 原Blob：`d0eb61fa2c805c121d7f57f62641374f4d525323`；原行SHA1（Git blob）：`d847f9c24019c371bbc1bbd86c6f607dc50762ea`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
6候选HTTP（实际操作4、显式取证1、原结果查询1），不新增SSE/Trading公开Java组。普通活动周期列表/页面查询统一J10，当前按[PF-39](../portfolio/LIFECYCLE.md#pf-39)权威内部读取；原ST-18只读控制/计划按真实生命周期投影。实际P经济[PF-40](../portfolio/LIFECYCLE.md#pf-40)、S初始/计划[专项](../strategy/CONTROL.md#real-runtime-participation)为本批必要实际公开主定义。依据：[R01](../../05-PENDING.md#r01)、[R03](../../05-PENDING.md#r03)、[R10](../../05-PENDING.md#r10)、[R10资金](../../05-PENDING.md#r10-funds)、[E02/E05](../../05-PENDING.md#r10-real-end)、[SYSTEM生命周期](../../02-SYSTEM.md#real-lifecycle)/[模块边界](../../02-SYSTEM.md#module-boundaries)/[全序](../../02-SYSTEM.md#coordination)/[HTTP](../../02-SYSTEM.md#http-contract)/[安全](../../02-SYSTEM.md#security)/[原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[固定V3 SYSTEM](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/SYSTEM.md)、[ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[原N3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[原经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)。只在R01/R10准确替代范围内变更原V3单活动REAL/三资产初始管理规则。
~~~~
替换全文：
~~~~text
6候选HTTP（实际操作4、显式取证1、原结果查询1），不新增SSE/Trading公开Java组。普通活动周期列表/页面查询统一J10，当前按[PF-39](../portfolio/LIFECYCLE.md#pf-39)权威内部读取；原ST-18只读控制/计划按真实生命周期投影。实际P经济[PF-40](../portfolio/LIFECYCLE.md#pf-40)、S初始/计划[专项](../strategy/CONTROL.md#real-runtime-participation)为本批必要实际公开主定义。依据：[R01](../../01-INDEX.md#joint-real)、[R03](../../01-INDEX.md#joint-control)、[R10](../../01-INDEX.md#joint-contract-navigation)、[R10资金](../../01-INDEX.md#joint-capital)、[E02/E05](../../01-INDEX.md#joint-real)、[SYSTEM生命周期](../../02-SYSTEM.md#real-lifecycle)/[模块边界](../../02-SYSTEM.md#module-boundaries)/[全序](../../02-SYSTEM.md#coordination)/[HTTP](../../02-SYSTEM.md#http-contract)/[安全](../../02-SYSTEM.md#security)/[原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[固定V3 SYSTEM](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/SYSTEM.md)、[ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[原N3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[原经济](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)。只在R01/R10准确替代范围内变更原V3单活动REAL/三资产初始管理规则。
~~~~

### C-131 docs/V4.0/modules/trading/LIFECYCLE.md:203

- 原Blob：`d0eb61fa2c805c121d7f57f62641374f4d525323`；原行SHA1（Git blob）：`77a829d96dbc65b9412c53eed882fa96052f56c0`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-2 DOCS_ONLY，父基线 [181999e0](https://github.com/ddqqbb/qsp/commit/181999e0343bb0fd593bcc8d09c5adfaf687fab5)。Human已认可J09-1 4功能74验收、自检及实际同步、J09-1-N01～03；认可J09-2定点前置PASS_WITH_NOTES、J09-2-PRE-N01～06、PF-41/TR-20/21及最小P/T/S接缝和四文件白名单。A-02单向结束正式生效；本节只完成结束进入及本地封闭，不编制最终确认写入、冻结、公共交接、E05待办、释放资格或清理。原TR-18/19及40验收完整保持；全部NOT_EXECUTED。依据[R01](../../05-PENDING.md#r01)、[R03](../../05-PENDING.md#r03)、[E02](../../05-PENDING.md#e02)/[E04](../../05-PENDING.md#e04)/[E05](../../05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)/[全序](../../02-SYSTEM.md#coordination)/[未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE](../../03-DATABASE.md#transactions)、[固定V3 Trading N1](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[固定V3来源](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)。保原TR-08～13/N1真实H、三类取消、R05及PF-32，R01/R10已替代V3旧单活动REAL/STOP规则部分不复活。
~~~~
替换全文：
~~~~text
> J09-2 DOCS_ONLY，父基线 [181999e0](https://github.com/ddqqbb/qsp/commit/181999e0343bb0fd593bcc8d09c5adfaf687fab5)。Human已认可J09-1 4功能74验收、自检及实际同步、J09-1-N01～03；认可J09-2定点前置PASS_WITH_NOTES、J09-2-PRE-N01～06、PF-41/TR-20/21及最小P/T/S接缝和四文件白名单。A-02单向结束正式生效；本节只完成结束进入及本地封闭，不编制最终确认写入、冻结、公共交接、E05待办、释放资格或清理。原TR-18/19及40验收完整保持；全部NOT_EXECUTED。依据[R01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r01)、[R03](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r03)、[E02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e02)/[E04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e04)/[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)/[全序](../../02-SYSTEM.md#coordination)/[未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE](../../03-DATABASE.md#transactions)、[固定V3 Trading N1](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[固定V3来源](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)。保原TR-08～13/N1真实H、三类取消、R05及PF-32，R01/R10已替代V3旧单活动REAL/STOP规则部分不复活。
~~~~

### C-132 docs/V4.0/modules/trading/LIFECYCLE.md:425

- 原Blob：`d0eb61fa2c805c121d7f57f62641374f4d525323`；原行SHA1（Git blob）：`0ef7de50d96496aa34eceebf3db3d922607d8ec7`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-3 DOCS_ONLY，父基线 [ad84f47a](https://github.com/ddqqbb/qsp/commit/ad84f47ac1b4db69376925e97909b593d4cf94e5)。Human认可J09-2 PF-41/TR-20/21、S实际接缝、自检/同步及J09-2-N01～03；认可J09-3前置PASS_WITH_NOTES、J09-3-PRE-N01～06、PF-42/43、TR-22/23、P/T/S/A最小接缝及五文件白名单。原TR-18～21及92验收逐字保持。依据[R01](../../05-PENDING.md#r01)、[E02](../../05-PENDING.md#e02)/[E04](../../05-PENDING.md#e04)/[E05](../../05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)/[共同全序](../../02-SYSTEM.md#coordination)/[原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)；实际P[PF-42](../portfolio/LIFECYCLE.md#pf-42)/[PF-43](../portfolio/LIFECYCLE.md#pf-43)，S[最终管理终止](../strategy/CONTROL.md#real-final-runtime)，T[TR-23](LEGACY.md#tr-23)。本批不编制遗留本人核对/解除/删除、历史清理或正式迁移。全部NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J09-3 DOCS_ONLY，父基线 [ad84f47a](https://github.com/ddqqbb/qsp/commit/ad84f47ac1b4db69376925e97909b593d4cf94e5)。Human认可J09-2 PF-41/TR-20/21、S实际接缝、自检/同步及J09-2-N01～03；认可J09-3前置PASS_WITH_NOTES、J09-3-PRE-N01～06、PF-42/43、TR-22/23、P/T/S/A最小接缝及五文件白名单。原TR-18～21及92验收逐字保持。依据[R01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r01)、[E02](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e02)/[E04](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e04)/[E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#e05)、[SYSTEM](../../02-SYSTEM.md#real-lifecycle)/[共同全序](../../02-SYSTEM.md#coordination)/[原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)；实际P[PF-42](../portfolio/LIFECYCLE.md#pf-42)/[PF-43](../portfolio/LIFECYCLE.md#pf-43)，S[最终管理终止](../strategy/CONTROL.md#real-final-runtime)，T[TR-23](LEGACY.md#tr-23)。本批不编制遗留本人核对/解除/删除、历史清理或正式迁移。全部NOT_EXECUTED。
~~~~

### C-133 docs/V4.0/modules/trading/LIFECYCLE.md:540

- 原Blob：`d0eb61fa2c805c121d7f57f62641374f4d525323`；原行SHA1（Git blob）：`12f4170c38ec7133510af7ff9060970fac7ffc77`。
- 类型：历史引用固定。

原文：
~~~~text
> J09-5 DOCS_ONLY，父基线 [46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)。Human正式认可J09-4成果及N01～03、J09-5前置PASS_WITH_NOTES/PRE-N01～08及五文件授权。依据[R01](../../05-PENDING.md#r01)、[R07](../../05-PENDING.md#r07)、[E02/E04/E05](../../05-PENDING.md#r10-real-end)、[SYSTEM](../../02-SYSTEM.md#coordination)/[留存](../../02-SYSTEM.md#retention)、[DATABASE](../../03-DATABASE.md#transactions)、[PF-45](../portfolio/LIFECYCLE.md#pf-45)、[TR-23～25](LEGACY.md#tr-23)、[S参与](../strategy/CONTROL.md#real-runtime-cleanup)及[A参与](../account/RECONCILIATION.md#real-reconciliation-cleanup)。只可靠结束的REAL旧明细，不改原CREATE/START/ENDING/最终结束/遗留合同，不扩展模拟历史删除，不新增R11。全部NOT_EXECUTED。
~~~~
替换全文：
~~~~text
> J09-5 DOCS_ONLY，父基线 [46259424](https://github.com/ddqqbb/qsp/commit/46259424145700bb5bbab902073f0c6bcc083ea9)。Human正式认可J09-4成果及N01～03、J09-5前置PASS_WITH_NOTES/PRE-N01～08及五文件授权。依据[R01](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r01)、[R07](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r07)、[E02/E04/E05](https://github.com/ddqqbb/qsp/blob/6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9/docs/V4.0/05-PENDING.md#r10-real-end)、[SYSTEM](../../02-SYSTEM.md#coordination)/[留存](../../02-SYSTEM.md#retention)、[DATABASE](../../03-DATABASE.md#transactions)、[PF-45](../portfolio/LIFECYCLE.md#pf-45)、[TR-23～25](LEGACY.md#tr-23)、[S参与](../strategy/CONTROL.md#real-runtime-cleanup)及[A参与](../account/RECONCILIATION.md#real-reconciliation-cleanup)。只可靠结束的REAL旧明细，不改原CREATE/START/ENDING/最终结束/遗留合同，不扩展模拟历史删除，不新增R11。全部NOT_EXECUTED。
~~~~

### C-134 docs/V4.0/modules/trading/QUERY.md:24

- 原Blob：`c160dc3a0a72cffe0dd52d43f808f927eacacf06`；原行SHA1（Git blob）：`bbef54f0a4d80428fde6d448e400da2a8ddc9e0f`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
依据[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)、[窗口](../../02-SYSTEM.md#workspaces)、[提交未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE数据语义](../../03-DATABASE.md#data-semantics)/[Trading数据](../../03-DATABASE.md#trading-data)、[ST-52动态分页](../strategy/HISTORY.md#history-pagination)/[ST-59](../strategy/HISTORY.md#stream-seam)、[PF-46～49共同读](../portfolio/QUERY.md#query-common)、[R05](../../05-PENDING.md#r05)、[R07](../../05-PENDING.md#r07)、[R10 E02/E04/E05](../../05-PENDING.md#r10-real-end)。固定批准V3为d6932fe28e0678db858b5ad14aea20b545ca5d7e，原已确认替代范围之外的合同保持。
~~~~
替换全文：
~~~~text
依据[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)、[窗口](../../02-SYSTEM.md#workspaces)、[提交未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE数据语义](../../03-DATABASE.md#data-semantics)/[Trading数据](../../03-DATABASE.md#trading-data)、[ST-52动态分页](../strategy/HISTORY.md#history-pagination)/[ST-59](../strategy/HISTORY.md#stream-seam)、[PF-46～49共同读](../portfolio/QUERY.md#query-common)、[R05](../../01-INDEX.md#joint-stop-loss)、[R07](../../01-INDEX.md#joint-history)、[R10 E02/E04/E05](../../01-INDEX.md#joint-real)。固定批准V3为d6932fe28e0678db858b5ad14aea20b545ca5d7e，原已确认替代范围之外的合同保持。
~~~~

### C-135 docs/V4.0/modules/trading/QUERY.md:240

- 原Blob：`c160dc3a0a72cffe0dd52d43f808f927eacacf06`；原行SHA1（Git blob）：`2c0da813a48e0c2f4ea69d000fb60d24567e80c9`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
原Account公共区域入口不建立Account→T/P后端依赖；T唯一当前遗留待办owner，P唯一公共资产/当前固定保留及经济权威，A唯一真实来源及核清。依据[TR-23](LEGACY.md#tr-23)、[TR-24](LEGACY.md#legacy-user-contract)、[TR-25](LEGACY.md#tr-25)、[PF-43](../portfolio/LIFECYCLE.md#pf-43)、[PF-44](../portfolio/LIFECYCLE.md#pf-44)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[E05](../../05-PENDING.md#e05)。不提供完成历史列表、全账户外单浏览、批量处置或遗留发撤改。
~~~~
替换全文：
~~~~text
原Account公共区域入口不建立Account→T/P后端依赖；T唯一当前遗留待办owner，P唯一公共资产/当前固定保留及经济权威，A唯一真实来源及核清。依据[TR-23](LEGACY.md#tr-23)、[TR-24](LEGACY.md#legacy-user-contract)、[TR-25](LEGACY.md#tr-25)、[PF-43](../portfolio/LIFECYCLE.md#pf-43)、[PF-44](../portfolio/LIFECYCLE.md#pf-44)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[E05](../../01-INDEX.md#joint-legacy)。不提供完成历史列表、全账户外单浏览、批量处置或遗留发撤改。
~~~~

### C-136 docs/V4.0/modules/backtest/DATASET.md:388

- 原Blob：`aaaa898f9d587dcd9c10d66a974601a69fe36a97`；原行SHA1（Git blob）：`8f5842f7e4eeb5741a37236e9b013762af191a34`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r06]: ../../05-PENDING.md#r06
~~~~
替换全文：
~~~~text
[r06]: ../../01-INDEX.md#joint-market
~~~~

### C-137 docs/V4.0/modules/backtest/DATASET.md:389

- 原Blob：`aaaa898f9d587dcd9c10d66a974601a69fe36a97`；原行SHA1（Git blob）：`fddb22c3e24156a8a8da443047de3cf7387b61ca`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[r07]: ../../05-PENDING.md#r07
~~~~
替换全文：
~~~~text
[r07]: ../../01-INDEX.md#joint-history
~~~~

### C-138 docs/V4.0/modules/backtest/DATASET.md:390

- 原Blob：`aaaa898f9d587dcd9c10d66a974601a69fe36a97`；原行SHA1（Git blob）：`b1c5e2fd8b1eaf29e7470b2270980bf3fde6fe6a`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
[f03]: ../../05-PENDING.md#f03
~~~~
替换全文：
~~~~text
[f03]: ../../01-INDEX.md#joint-backtest
~~~~

### C-139 docs/V4.0/modules/backtest/TASK.md:37

- 原Blob：`d5b09467b90cdfdae46be387e8ce412a538fe158`；原行SHA1（Git blob）：`3861ac512e92c5584fb2e629f60a4190ed5817b4`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
正常新条件：X与B均正无损USDT，不要求X≥B×target、不自动缩B；target正整数最小1（[J09 A-01](../../modules/portfolio/POSITION.md#j09-a01-capacity)）。按[PF-19及J09 A-03](../../modules/portfolio/RISK.md#j09-a03-drawdown)实际P04适用固定风险条件，本人必填总NAV回撤阈值0%＜d≤100%，一次精确转比例，不默认/禁用或增运行中编辑/恢复。费率各必填0～5%且0明示零费假设，缺值不补0/0.1%。schedule固定anchor=正式from、intervalUs正且无损可表示（新任务默认15000000），计划点from+nI<to，实际计划/版本保存；此为既有固定计划的C类具体组织，不增用户相位选项、不强制整15m起点，interval不因慢机/恢复改变。from/to为合法完整1s区间内整秒微秒边界，选择非整15m桶可合法；正式起点不预热。实际支持区间、大小、位宽和资源依真实能力明确限制，不预设60天、币种数或任务总量上限。策略勾选1～N个同symbol合法已保存源ID，每ID一次、保实际确认次序；单份/多份同一入口。原V3批准及最新[R10 Backtest](../../05-PENDING.md#f03)、[R03](../../05-PENDING.md#r03)、[R07](../../05-PENDING.md#r07)、[R08](../../05-PENDING.md#r08)优先于旧用途/全量历史规则。
~~~~
替换全文：
~~~~text
正常新条件：X与B均正无损USDT，不要求X≥B×target、不自动缩B；target正整数最小1（[J09 A-01](../../modules/portfolio/POSITION.md#j09-a01-capacity)）。按[PF-19及J09 A-03](../../modules/portfolio/RISK.md#j09-a03-drawdown)实际P04适用固定风险条件，本人必填总NAV回撤阈值0%＜d≤100%，一次精确转比例，不默认/禁用或增运行中编辑/恢复。费率各必填0～5%且0明示零费假设，缺值不补0/0.1%。schedule固定anchor=正式from、intervalUs正且无损可表示（新任务默认15000000），计划点from+nI<to，实际计划/版本保存；此为既有固定计划的C类具体组织，不增用户相位选项、不强制整15m起点，interval不因慢机/恢复改变。from/to为合法完整1s区间内整秒微秒边界，选择非整15m桶可合法；正式起点不预热。实际支持区间、大小、位宽和资源依真实能力明确限制，不预设60天、币种数或任务总量上限。策略勾选1～N个同symbol合法已保存源ID，每ID一次、保实际确认次序；单份/多份同一入口。原V3批准及最新[R10 Backtest](../../01-INDEX.md#joint-backtest)、[R03](../../01-INDEX.md#joint-control)、[R07](../../01-INDEX.md#joint-history)、[R08](../../01-INDEX.md#joint-source-config)优先于旧用途/全量历史规则。
~~~~

### C-140 docs/V4.0/modules/shadow/CYCLE.md:5

- 原Blob：`4785fdd866bc3b92ea4583293d85edf3c0d3cdff`；原行SHA1（Git blob）：`480a3522434795f4186dc4d329ed754d8894f02c`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
Shadow 是薄周期owner：唯一拥有模拟周期、每symbol活动资格、生命周期原操作和终态组织；S拥有策略、应用、控制及正式轮，T唯一拥有模拟订单事实，P唯一拥有虚拟经济，M拥有合法行情。依赖方向按[R10](../../05-PENDING.md#f04)、[SYSTEM](../../02-SYSTEM.md#coordination)。不反向查Shadow私表；Shadow不依赖Backtest模块，也不重建其引擎。共用实际 M/S/T/P 能力和纯计算，隔离每个scope的状态、资金、订单、控制、授权、恢复、打印。全路径真实私有读、凭据/真实账户、真实发撤、Claim/Permit/发送H、REAL_WRITE_INTERLOCK调用为0；无需活动REAL、Key或历史槽。统一术语“模拟周期/初始化/待启动/首次启动/进行中/结束/历史周期”，不恢复旧场次双资格、STOP/ONLY_NEW、全局控制或提前创建下一周期。V3原批准[SHADOW](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md)、[VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)全部未替代责任保持；R03/R06/R07/R08/R10及既定J04/J09优先。
~~~~
替换全文：
~~~~text
Shadow 是薄周期owner：唯一拥有模拟周期、每symbol活动资格、生命周期原操作和终态组织；S拥有策略、应用、控制及正式轮，T唯一拥有模拟订单事实，P唯一拥有虚拟经济，M拥有合法行情。依赖方向按[R10](../../01-INDEX.md#joint-shadow)、[SYSTEM](../../02-SYSTEM.md#coordination)。不反向查Shadow私表；Shadow不依赖Backtest模块，也不重建其引擎。共用实际 M/S/T/P 能力和纯计算，隔离每个scope的状态、资金、订单、控制、授权、恢复、打印。全路径真实私有读、凭据/真实账户、真实发撤、Claim/Permit/发送H、REAL_WRITE_INTERLOCK调用为0；无需活动REAL、Key或历史槽。统一术语“模拟周期/初始化/待启动/首次启动/进行中/结束/历史周期”，不恢复旧场次双资格、STOP/ONLY_NEW、全局控制或提前创建下一周期。V3原批准[SHADOW](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md)、[VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)全部未替代责任保持；R03/R06/R07/R08/R10及既定J04/J09优先。
~~~~

### C-141 docs/V4.0/modules/shadow/RESULT.md:123

- 原Blob：`146eb9e90e72bdb1b35900ce6b58e12e4ecdc6a9`；原行SHA1（Git blob）：`593d9bfda11cf0ce55f5be702ca082504588ee59`。
- 类型：现行入口/已完成职责候选。

原文：
~~~~text
原[R07](../../05-PENDING.md#r07)和[ST-56～59](../../modules/strategy/HISTORY.md#st-56)主定义保持。每个准确可观察当前Shadow scope默认关；本人开启用原受保护POST /print/demands（精确symbol/purpose/run、requestId及真实会话），同scope共享一份有限进程内内容，独立页面需求身份/有效期，非共享控制状态。仅实际有效需求及展示资源下，对真实可靠正式判断和相关实际业务事件按原语义格式化，不因关闭而省正式计算/事实/保护；待START/PAUSED仅实际已有合法事件/状态，无虚构轮或F。最多120条完整PrintBlock（每条可多行，整块FIFO淘汰），单块/窗口字节/总内存及在途资源共同限制，浏览器也最多120完整块。超大块按原有证摘要/缺口，不截断伪完整判断，原关键事实可通过owner详情读取；普通淘汰/重启/无需求期间不补印，不持久化。颜色及实际文字标签只作显示，不代表成交/许可。跟随最新、向上看保位置及回最新，淘汰正在查看块提示。关页/会话到期原ST-57释放，结束后真实S永久门及需求代次阻迟到回调，新周期不混内容；打印/订阅失效不结束运行。全进程关键临时事件约8MiB仅原待验初值，不为每symbol分配独立额度。
~~~~
替换全文：
~~~~text
原[R07](../../01-INDEX.md#joint-history)和[ST-56～59](../../modules/strategy/HISTORY.md#st-56)主定义保持。每个准确可观察当前Shadow scope默认关；本人开启用原受保护POST /print/demands（精确symbol/purpose/run、requestId及真实会话），同scope共享一份有限进程内内容，独立页面需求身份/有效期，非共享控制状态。仅实际有效需求及展示资源下，对真实可靠正式判断和相关实际业务事件按原语义格式化，不因关闭而省正式计算/事实/保护；待START/PAUSED仅实际已有合法事件/状态，无虚构轮或F。最多120条完整PrintBlock（每条可多行，整块FIFO淘汰），单块/窗口字节/总内存及在途资源共同限制，浏览器也最多120完整块。超大块按原有证摘要/缺口，不截断伪完整判断，原关键事实可通过owner详情读取；普通淘汰/重启/无需求期间不补印，不持久化。颜色及实际文字标签只作显示，不代表成交/许可。跟随最新、向上看保位置及回最新，淘汰正在查看块提示。关页/会话到期原ST-57释放，结束后真实S永久门及需求代次阻迟到回调，新周期不混内容；打印/订阅失效不结束运行。全进程关键临时事件约8MiB仅原待验初值，不为每symbol分配独立额度。
~~~~

### C-142 README.md:26

- 原Blob：`05b3ba6a9b61041c29b4b4ad53c43f2933c72bc4`；原行SHA1（Git blob）：`48fdf37f14c9c2a50c0fc9a458b2d06dd6b868c4`。
- 类型：最终自足入口条件候选（仅P05-3、全部移除条件满足后）。

原文：
~~~~text
按照已确认的 [版本分工 GOV-010](docs/V2.0/history/DECISIONS.md#gov-010)，V4 最终形成自足的开发设计手册。当前未编制或未批准的范围仍受 V3 已批准合同约束，但 [V4 PENDING](docs/V4.0/05-PENDING.md)（存在时）中 Human 已明确确认的待落实决议，仅在准确变更范围内替代相冲突的旧规则；DISCUSSING/CANDIDATE 不覆盖已批准内容，部分落实按 PENDING 标明的正式位置和剩余范围读取。具体生效及维护规则以 V4 工作指南与 PENDING 为准，不改变 V3 固定批准基线。后续文档编制、代码开发、版本迁移、真实账户验证、真实交易及 main 集成分别授权，以用户最新明确指令为准。
~~~~
替换全文：
~~~~text
按照已确认的 [版本分工 GOV-010](docs/V2.0/history/DECISIONS.md#gov-010)，V4形成自足开发设计候选；[正式手册 INDEX](docs/V4.0/01-INDEX.md)、[开发与验收](docs/V4.0/04-DEVELOPMENT.md)、[WORKFLOW](docs/V4.0/06-WORKFLOW.md)为当前入口。V3固定批准基线及原历史保留供追溯，不作为补正文的第二权威。P05收口不等于P06整体验收或工程通过；当前状态及后续门槛以WORKFLOW为准。
~~~~

### C-143 AGENTS.md:8

- 原Blob：`6639ea8aed39f31c1d5e3ace6655b0122a872038`；原行SHA1（Git blob）：`54c3bf345da9976bf95ae986310b0db1277ca9bb`。
- 类型：最终自足入口条件候选（仅P05-3、全部移除条件满足后）。

原文：
~~~~text
- 工程待验、真实账户能力和启用门槛先核 [V4 DEVELOPMENT](docs/V4.0/04-DEVELOPMENT.md) 及适用 PENDING 决议的最新责任，再对照 [V3 VERIFICATION](docs/V3.0/VERIFICATION.md) 的原批准要求；未明确替代的原责任保持。设计验收或纸面推演不等于工程测试通过。
~~~~
替换全文：
~~~~text
- 工程待验、真实账户能力和启用门槛：以 [V4 DEVELOPMENT](docs/V4.0/04-DEVELOPMENT.md)、[WORKFLOW](docs/V4.0/06-WORKFLOW.md) 及对应正式owner合同为准。V3固定批准基线保留用于历史追溯；未经实际验收不得宣称工程通过。
~~~~

### C-144 AGENTS.md:10

- 原Blob：`6639ea8aed39f31c1d5e3ace6655b0122a872038`；原行SHA1（Git blob）：`99e4c062421cc3d1a4d978e0fc20d8bf268f10b8`。
- 类型：最终自足入口条件候选（仅P05-3、全部移除条件满足后）。

原文：
~~~~text
- V4 面向 Java 实际开发的工程手册正在分阶段编制，尚未整体验收。读取 [V4 README](docs/V4.0/00-README.md) 了解当前协作、授权及工作状态，通过 [INDEX](docs/V4.0/01-INDEX.md) 查找设计；未编制或未批准范围仍以 V3 批准合同约束。每次编制或审核先读 [PENDING](docs/V4.0/05-PENDING.md)（存在时）的相关决议：Human 已明确确认的待落实规则仅在准确变更范围内替代相冲突的旧规则，DISCUSSING/CANDIDATE 不覆盖已批准内容，部分落实按 PENDING 标明的正式位置和剩余范围读取。具体生效及维护规则以 V4 README 和 PENDING 为准。R01 交付分工已获 Human 确认，见 [V3 §7](docs/V3.0/VERIFICATION.md#v4-gates)。
~~~~
替换全文：
~~~~text
- V4 面向 Java 实现的正式设计候选以 [INDEX](docs/V4.0/01-INDEX.md) 导航至各owner主定义；跨owner共同边界以 [SYSTEM](docs/V4.0/02-SYSTEM.md)、[DATABASE](docs/V4.0/03-DATABASE.md) 为准。P05完整合入后仍须P06整体验收；原V3批准历史及全部未执行技术待验不变。
~~~~

### C-145 docs/V4.0/01-INDEX.md:50

- 原Blob：`003148229f00e02e866061f6aaff67c6a3283706`；原行SHA1（Git blob）：`60e11afa927e210a3ccd9c7714c1e56ea9165d65`。
- 类型：完整导航插入（仅P05-3）。

原文：
~~~~text
<a id="planned-modules"></a>
~~~~
替换全文：
~~~~text
<a id="joint-contract-navigation"></a>

## 联合业务主定义导航

本节仅提供跨owner入口，不重复定义合同。以各实际功能、SYSTEM及DATABASE为正式主定义，原验收和技术待验见DEVELOPMENT；历史决议见固定Git基线。

<a id="joint-real"></a>

- **REAL周期与结束**：[PF-39](modules/portfolio/LIFECYCLE.md#pf-39)～[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)～[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[ST-20](modules/strategy/CONTROL.md#st-20)～[ST-24](modules/strategy/CONTROL.md#st-24)、[AC-06](modules/account/RECONCILIATION.md#ac-06)～[AC-07](modules/account/RECONCILIATION.md#ac-07)。

<a id="joint-source-config"></a>

- **源策略与快照**：[ST-01](modules/strategy/CONFIG.md#st-01)～[ST-17](modules/strategy/APPLICATION.md#st-17)、[PF-14](modules/portfolio/POSITION.md#pf-14)～[PF-16](modules/portfolio/POSITION.md#pf-16)、[TR-01](modules/trading/FACTS.md#tr-01)、[BT-12](modules/backtest/TASK.md#bt-12)、[SH-04](modules/shadow/CYCLE.md#sh-04)。

<a id="joint-control"></a>

- **正式控制、执行资格**：[ST-18](modules/strategy/CONTROL.md#st-18)～[ST-24](modules/strategy/CONTROL.md#st-24)、[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-51](modules/strategy/EVALUATION.md#st-51)、[TR-05](modules/trading/EXECUTION.md#tr-05)～[TR-13](modules/trading/EXECUTION.md#tr-13)、[SH-09](modules/shadow/EXECUTION.md#sh-09)～[SH-13](modules/shadow/EXECUTION.md#sh-13)。

<a id="joint-components"></a>

- **纯指标与信号**：[ST-25](modules/strategy/BUY.md#st-25)～[ST-37](modules/strategy/BUY.md#st-37)、[MK-13](modules/market/INPUT.md#mk-13)～[MK-16](modules/market/INPUT.md#mk-16)、[PF-12](modules/portfolio/POSITION.md#pf-12)～[PF-16](modules/portfolio/POSITION.md#pf-16)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)～[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)。

<a id="joint-stop-loss"></a>

- **预定价格止损**：[ST-42](modules/strategy/STOP-LOSS.md#st-42)～[ST-45](modules/strategy/STOP-LOSS.md#st-45)、[PF-26](modules/portfolio/ECONOMICS.md#pf-26)～[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-11](modules/trading/EXECUTION.md#tr-11)～[TR-13](modules/trading/EXECUTION.md#tr-13)。

<a id="joint-market"></a>

- **行情、来源、图表**：[MK-01](modules/market/CHART.md#mk-01)～[MK-22](modules/market/PRICE.md#mk-22)、[BT-01](modules/backtest/DATASET.md#bt-01)～[BT-09](modules/backtest/DATASET.md#bt-09)。

<a id="joint-history"></a>

- **正式判断与历史**：[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-59](modules/strategy/HISTORY.md#st-59)、[BT-16](modules/backtest/EXECUTION.md#bt-16)～[BT-27](modules/backtest/RESULT.md#bt-27)、[SH-08](modules/shadow/EXECUTION.md#sh-08)～[SH-18](modules/shadow/RESULT.md#sh-18)。

<a id="joint-profit"></a>

- **完整经济及止盈**：[PF-20](modules/portfolio/ECONOMICS.md#pf-20)～[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[ST-38](modules/strategy/TAKE-PROFIT.md#st-38)～[ST-45](modules/strategy/STOP-LOSS.md#st-45)、[TR-06](modules/trading/EXECUTION.md#tr-06)～[TR-13](modules/trading/EXECUTION.md#tr-13)。

<a id="joint-capital"></a>

- **公共资金与运行授权**：[PF-05](modules/portfolio/CAPITAL.md#pf-05)～[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)～[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[TR-05](modules/trading/EXECUTION.md#tr-05)～[TR-09](modules/trading/EXECUTION.md#tr-09)、[AC-04](modules/account/SOURCE.md#ac-04)～[AC-07](modules/account/RECONCILIATION.md#ac-07)。

<a id="joint-fees"></a>

- **公共BNB与真实费用**：[MK-20](modules/market/PRICE.md#mk-20)～[MK-22](modules/market/PRICE.md#mk-22)、[PF-07](modules/portfolio/CAPITAL.md#pf-07)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)～[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[TR-01](modules/trading/FACTS.md#tr-01)～[TR-04](modules/trading/FACTS.md#tr-04)、[AC-06](modules/account/RECONCILIATION.md#ac-06)～[AC-07](modules/account/RECONCILIATION.md#ac-07)。

<a id="joint-nav"></a>

- **独立NAV与风险**：[PF-17](modules/portfolio/RISK.md#pf-17)～[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)。

<a id="joint-legacy"></a>

- **E05遗留订单与安全清理**：[TR-23](modules/trading/LEGACY.md#tr-23)～[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[TR-31](modules/trading/QUERY.md#tr-31)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)～[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[AC-06](modules/account/RECONCILIATION.md#ac-06)～[AC-07](modules/account/RECONCILIATION.md#ac-07)。

<a id="joint-reconciliation"></a>

- **来源、归属、影响和恢复**：[AC-01](modules/account/SOURCE.md#ac-01)～[AC-21](modules/account/SOURCE.md#ac-21)、[TR-01](modules/trading/FACTS.md#tr-01)～[TR-04](modules/trading/FACTS.md#tr-04)、[TR-35](modules/trading/EXECUTION.md#tr-35)～[TR-36](modules/trading/EXECUTION.md#tr-36)、[PF-01](modules/portfolio/ECONOMICS.md#pf-01)～[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)。

<a id="joint-backtest"></a>

- **独立数据集与历史执行**：[BT-01](modules/backtest/DATASET.md#bt-01)～[BT-27](modules/backtest/RESULT.md#bt-27)、[TR-14](modules/trading/SIMULATION.md#tr-14)～[TR-17](modules/trading/SIMULATION.md#tr-17)、[MK-17](modules/market/INPUT.md#mk-17)、[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-51](modules/strategy/EVALUATION.md#st-51)。

<a id="joint-shadow"></a>

- **实时模拟周期**：[SH-01](modules/shadow/CYCLE.md#sh-01)～[SH-18](modules/shadow/RESULT.md#sh-18)、[TR-14](modules/trading/SIMULATION.md#tr-14)～[TR-17](modules/trading/SIMULATION.md#tr-17)、[MK-16](modules/market/INPUT.md#mk-16)、[ST-46](modules/strategy/EVALUATION.md#st-46)～[ST-51](modules/strategy/EVALUATION.md#st-51)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)～[PF-19](modules/portfolio/RISK.md#pf-19)。

<a id="planned-modules"></a>
~~~~

## 8. 后续正式合入范围及静态自检

候选目标路径（本批禁止直接修改）：

- `AGENTS.md`
- `README.md`
- `docs/V4.0/00-README.md`
- `docs/V4.0/01-INDEX.md`
- `docs/V4.0/02-SYSTEM.md`
- `docs/V4.0/04-DEVELOPMENT.md`
- `docs/V4.0/06-WORKFLOW.md`
- `docs/V4.0/modules/account/README.md`
- `docs/V4.0/modules/account/RECONCILIATION.md`
- `docs/V4.0/modules/account/SECURITY.md`
- `docs/V4.0/modules/account/SOURCE.md`
- `docs/V4.0/modules/backtest/DATASET.md`
- `docs/V4.0/modules/backtest/TASK.md`
- `docs/V4.0/modules/market/CHART.md`
- `docs/V4.0/modules/market/INPUT.md`
- `docs/V4.0/modules/market/PRICE.md`
- `docs/V4.0/modules/market/README.md`
- `docs/V4.0/modules/market/SOURCE.md`
- `docs/V4.0/modules/portfolio/CAPITAL.md`
- `docs/V4.0/modules/portfolio/ECONOMICS.md`
- `docs/V4.0/modules/portfolio/LIFECYCLE.md`
- `docs/V4.0/modules/portfolio/POSITION.md`
- `docs/V4.0/modules/portfolio/QUERY.md`
- `docs/V4.0/modules/portfolio/README.md`
- `docs/V4.0/modules/portfolio/RISK.md`
- `docs/V4.0/modules/shadow/CYCLE.md`
- `docs/V4.0/modules/shadow/RESULT.md`
- `docs/V4.0/modules/strategy/APPLICATION.md`
- `docs/V4.0/modules/strategy/BUY.md`
- `docs/V4.0/modules/strategy/CONFIG.md`
- `docs/V4.0/modules/strategy/CONTROL.md`
- `docs/V4.0/modules/strategy/EVALUATION.md`
- `docs/V4.0/modules/strategy/HISTORY.md`
- `docs/V4.0/modules/strategy/README.md`
- `docs/V4.0/modules/strategy/STOP-LOSS.md`
- `docs/V4.0/modules/strategy/TAKE-PROFIT.md`
- `docs/V4.0/modules/trading/ACCOUNT-BINDING.md`
- `docs/V4.0/modules/trading/EXECUTION.md`
- `docs/V4.0/modules/trading/FACTS.md`
- `docs/V4.0/modules/trading/LEGACY.md`
- `docs/V4.0/modules/trading/LIFECYCLE.md`
- `docs/V4.0/modules/trading/QUERY.md`
- `docs/V4.0/modules/trading/README.md`
- `docs/V4.0/modules/trading/SIMULATION.md`

P05-2另授权仅新建验收候选与更新WORKFLOW；P05-3在实际新Blob上按必要性复核上述路径、PENDING及P05-2验收候选的真实影响，形成明确文件白名单再请求Human授权。当前不授权删除任何候选/正式文件或修改根文件。DATABASE无为合入而制造的字段/表变化；任何新实质变化先A/B确认。不存在必须重做P01～P04全量独立审核的依据。

### 静态检查

- 固定HEAD/Tree、52份实际文件Blob一致；原218个文件的Tree基线已核。235真实功能锚点，3090验收行首/3063唯一编号（27次映射引用），89实际表，52 NOTE；原69场景及158 HTTP/SSE、24组140 Java方法按原基线保护。
- R01～R10/P04-A01共108行位置和owner锚点映射；V3共38个章节区间；15组共同业务责任及全序、真实事务、失败、安全边界。所有展开功能编号均存在。
- 145条实际修订候选，332次新增/改写链接检查，无未解析目标；原行hash校验，分组模拟确认验收行不改。实际写入仍限定本文和WORKFLOW，非目标保护与最终远端读回以实际Git对象核查为准。
- 读取聚合触及单次工具调用上限后分组执行；初次计数包含历史映射行，已用唯一ID区分，不计为新增验收；初次聚合/输出错误不作为通过证据。未运行工程、测试、实验室或Codex，未重新独立审核每个原规则；V3精确验收与全部NOTE的逐项断言对照是P05-2责任。

### P05-1-N01～03（保留，待Human认可）

- **N01**：原详细语义/精确验收覆盖尚待P05-2逐项落实；本批完成章节与真实owner联合主定义候选、链接及原文保护的静态核查，不宣称完整验收闭合。
- **N02**：PENDING/正式主定义/根入口的实际移除和替换仅在P05-2完成及P05-3明确授权、实际新Blob复核、原验收/NOTE全量保护后进行。候选非第二权威。
- **N03**：全部原B/N/SEC/H-A及技术待验、原真实账户/工程启用门槛不变；物理实现、真实锁序/故障及费用/来源证据/精度/性能/资源/文件/出口零调用均NOT_EXECUTED。

**静态结论：PASS_WITH_NOTES（P05-1候选范围）**。最终Git快进、完整回读及非目标文件Blob/mode保护以实际同步证据核实。阶段停止，等待Human认可，不提前执行后批。
