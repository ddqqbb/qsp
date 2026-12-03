# Strategy｜功能与接口目录

> S09 模块收口稿 · DOCS_ONLY / PASS_WITH_NOTES；待独立审核及 Human 整体验收，所有工程用例 NOT_EXECUTED。收口父基线 `83a78c060b22e82126d99c046d42e655b677bed3`。依据已验收 P01、R01～R10、固定批准 V3（d6932fe28e0678db858b5ad14aea20b545ca5d7e）及实际八份临时正文；继承 [WORKFLOW 最新优化](../../06-WORKFLOW.md#s08-opt)。不是正式迁移或开发授权。

Strategy 是每交易对源策略、独立运行固定配置、正式判断及自动控制的唯一 owner。REAL/SHADOW/BACKTEST 独立 scope，算法共用，业务事实和许可不共享。Strategy 依赖 Market、Portfolio 的公开能力；Trading、Backtest、Shadow 合法调用 Strategy，不反向调用 Trading/Account，不读取其他 owner 私表。实际订单、资金、经济及模拟编排仍归其原 owner。

<a id="functions"></a>
## 功能及 HTTP/SSE 目录

S = `/api/strategy/{symbol}`（源/交易对）；R = `/api/strategy/{symbol}/runs/{purpose}/{businessRunId}`（准确运行）。下表同时为59项功能和28个实际HTTP/SSE入口目录，不重复维护第二份路径清单。方法、DTO、事务、异常和验收以主定义为准；非HTTP算法/后端入口不增加浏览器手工评估或交易能力。

| 功能 | 入口 |
| --- | --- |
| [ST-01 查询策略列表](CONFIG.md#st-01) | S GET `/configs` |
| [ST-02 查询策略详情](CONFIG.md#st-02) | S GET `/configs/{strategyId}` |
| [ST-03 创建策略](CONFIG.md#st-03) | S POST `/configs/create` |
| [ST-04 保存策略](CONFIG.md#st-04) | S POST `/configs/{strategyId}/save` |
| [ST-05 删除影响预览](CONFIG.md#st-05) | S POST `/configs/{strategyId}/delete-preview` |
| [ST-06 确认永久删除](CONFIG.md#st-06) | S POST `/configs/{strategyId}/delete` |
| [ST-07 查询组件定义](CONFIG.md#st-07) | S GET `/components` |
| [ST-08 查询原源配置操作结果](CONFIG.md#st-08) | S GET `/operations/{operationId}` |
| [ST-09 复制为新策略](CONFIG.md#st-09) | ST-02 / ST-03；固定配置按其owner详情读取 |
| [ST-10 并排比较](CONFIG.md#st-10) | 两次 ST-02，前端只读比较 |
| [ST-11 查询当前应用](APPLICATION.md#st-11) | R GET `/application` |
| [ST-12 应用及改绑预览](APPLICATION.md#st-12) | R POST `/application/preview` |
| [ST-13 确认应用及改绑](APPLICATION.md#st-13) | R POST `/application/confirm` |
| [ST-14 查询应用快照列表](APPLICATION.md#st-14) | S GET `/snapshots` |
| [ST-15 查询快照详情](APPLICATION.md#st-15) | R GET `/snapshots/{snapshotId}` |
| [ST-16 固定配置复制为新策略](APPLICATION.md#st-16) | ST-15 + ST-03；Backtest 原owner详情 + ST-03 |
| [ST-17 确认事务内固定已保存配置](APPLICATION.md#st-17) | StrategyConfigApi.fixSavedConfig |
| [ST-18 查询当前运行状态](CONTROL.md#st-18) | R GET `/state` |
| [ST-19 查询原份额策略状态](CONTROL.md#st-19) | R GET `/shares/{shareId}/state` |
| [ST-20 暂停运行](CONTROL.md#st-20) | R POST `/control/pause` |
| [ST-21 恢复预览](CONTROL.md#st-21) | R POST `/control/resume-preview` |
| [ST-22 确认恢复](CONTROL.md#st-22) | R POST `/control/resume` |
| [ST-23 修改买卖双开关](CONTROL.md#st-23) | R POST `/control/directions` |
| [ST-24 查询原运行操作结果](CONTROL.md#st-24) | R GET `/operations/{operationId}` |
| [ST-25 IND-01 指数移动平均线](BUY.md#st-25) | IndicatorAlgorithm.evaluate，EMA / ema-r01 |
| [ST-26 IND-02 简单移动平均线](BUY.md#st-26) | IndicatorAlgorithm.evaluate，SMA / sma-r01 |
| [ST-27 SIG-01 双均线多头](BUY.md#st-27) | SignalAlgorithm.evaluate，MA_ABOVE / ma-above-r01 |
| [ST-28 SIG-02 前收盘价比较](BUY.md#st-28) | SignalAlgorithm.evaluate，PRICE_ABOVE_PREV_CLOSE / price-above-prev-close-r01 |
| [ST-29 SIG-03 主动买入成交额占比](BUY.md#st-29) | SignalAlgorithm.evaluate，TAKER_BUY_QUOTE_RATIO / taker-buy-quote-ratio-r01 |
| [ST-30 两层买入信号组合](BUY.md#st-30) | evaluateGroup（内部） |
| [ST-31 冷却](BUY.md#st-31) | OpportunityRuleAlgorithm.evaluate，COOLDOWN |
| [ST-32 K线间隔](BUY.md#st-32) | OpportunityRuleAlgorithm.evaluate，BAR_INTERVAL |
| [ST-33 当前桶次数](BUY.md#st-33) | OpportunityRuleAlgorithm.evaluate，CURRENT_BUCKET_MAX |
| [ST-34 滚动时间次数](BUY.md#st-34) | OpportunityRuleAlgorithm.evaluate，ROLLING_MAX |
| [ST-35 最小价格间隔](BUY.md#st-35) | OpportunityRuleAlgorithm.evaluate，MIN_PRICE_GAP |
| [ST-36 附近数量](BUY.md#st-36) | OpportunityRuleAlgorithm.evaluate，NEARBY_MAX |
| [ST-37 完整买入判断](BUY.md#st-37) | evaluateBuySlot（内部） |
| [ST-38 FIXED 固定止盈](TAKE-PROFIT.md#st-38) | evaluateFixed（Strategy内部） |
| [ST-39 TRAILING 浮动止盈](TAKE-PROFIT.md#st-39) | evaluateTrailing（Strategy内部） |
| [ST-40 H 推进、独立冻结及恢复](TAKE-PROFIT.md#st-40) | advanceTracking / readTrackingBasis（内部） |
| [ST-41 经济basis兼容与一次转换](TAKE-PROFIT.md#st-41) | checkTrackingCompatibility / prepareTrackingTransition（内部） |
| [ST-42 预定止损价格计划](STOP-LOSS.md#st-42) | prepareStopPlan（Strategy内部） |
| [ST-43 正式止损触发](STOP-LOSS.md#st-43) | evaluateStop（统一正式轮内部） |
| [ST-44 有效触发保留与失效](STOP-LOSS.md#st-44) | checkStopTrigger / applyStopEffect（原轮及原合法状态变更路径） |
| [ST-45 原自动止盈责任接管](STOP-LOSS.md#st-45) | prepareTakeoverBasis / recheckStrategyBasis（内部） |
| [ST-46 正式评估调度](EVALUATION.md#st-46) | 原后端 StrategyEvaluationApi.evaluate(RoundTrigger) 的调度准入 |
| [ST-47 固定行情及经济事实](EVALUATION.md#st-47) | prepareRoundInput（evaluate内部，复用原owner公开能力） |
| [ST-48 完整正式轮与统一编排](EVALUATION.md#st-48) | StrategyEvaluationApi.evaluate（完整后端执行） |
| [ST-49 原子提交](EVALUATION.md#st-49) | commitRound（evaluate内部） |
| [ST-50 Candidate 查询及复核](EVALUATION.md#st-50) | 原StrategyEvaluationApi查询/复核 |
| [ST-51 原轮未知恢复](EVALUATION.md#st-51) | 原合法后端核查及readOutcome（只读） |
| [ST-52 关键历史列表](HISTORY.md#st-52) | R GET /history |
| [ST-53 正式轮详情](HISTORY.md#st-53) | R GET /history/rounds/{roundId} |
| [ST-54 关键事件详情](HISTORY.md#st-54) | R GET /history/events/{eventId} |
| [ST-55 候选历史](HISTORY.md#st-55) | R GET /candidates/{candidateId} |
| [ST-56 登记打印需求](HISTORY.md#st-56) | R POST /print/demands |
| [ST-57 释放打印需求](HISTORY.md#st-57) | R POST /print/demands/{demandId}/release |
| [ST-58 临时打印读取](HISTORY.md#st-58) | R GET /print |
| [ST-59 SSE](HISTORY.md#st-59) | R GET /events |

| 主定义 | 功能 | HTTP/SSE | 验收 |
| --- | ---: | ---: | ---: |
| [CONFIG](CONFIG.md#functions) | 10 | 8 | 35 |
| [APPLICATION](APPLICATION.md#functions) | 7 | 5 | 30 |
| [CONTROL](CONTROL.md#functions) | 7 | 7 | 43 |
| [BUY](BUY.md#functions) | 13 | 0 | 78 |
| [TAKE-PROFIT](TAKE-PROFIT.md#functions) | 4 | 0 | 45 |
| [STOP-LOSS](STOP-LOSS.md#functions) | 4 | 0 | 46 |
| [EVALUATION](EVALUATION.md#functions) | 6 | 0 | 92 |
| [HISTORY](HISTORY.md#functions) | 8 | 8 | 67 |
| 合计 | 59 | 28 | 436 |

复制复用详情/创建，比较复用两次详情，校验复用保存及原Java；GET /control并入R /state，运行应用/控制原回执共用R /operations/{operationId}，不同于S源操作。ST-14跨本symbol快照列表与ST-15准确运行详情区分；不恢复独立copy/compare/validate/control、历史补算/删除、手工触发或发撤HTTP。原初始化/START/结束由各运行owner另行编制。

<a id="java-api"></a>
## 公开 Java 合同

五组23方法（OPT-06不合并）。以下仅列方法名，完整签名及语义见实际主定义，不复制DTO或另设状态权威。算法内部接口不计入公开模块合同。

| 接口及主定义 | 方法（原名） | 数量 |
| --- | --- | ---: |
| [StrategyConfigApi](CONFIG.md#config-api) | readConfig、validate、fixSavedConfig、descriptors | 4 |
| [StrategyApplicationApi](APPLICATION.md#st-17) | getCurrent、preview、confirm、readOperation、readSnapshot | 5 |
| [StrategyControlApi](CONTROL.md#control-api) | read、pause、previewResume、resume、changeDirections、readBasis | 6 |
| [StrategyStateQueryApi](CONTROL.md#control-api) | readState、readShareState | 2 |
| [StrategyEvaluationApi](EVALUATION.md#evaluation-api-contract) | evaluate、readOutcome、readCandidate、readEligibleCandidates、recheckStrategyBasis、recheckOpportunities | 6 |
| 合计 | | 23 |

CONFIG固定源须在合法owner确认事务中核实际修订；APPLICATION readOperation供ST-24共用，CONTROL read/readBasis及StateQuery共用真实控制投影，不建立独立查询服务。EVALUATION evaluate唯一后端正式入口，readOutcome/readCandidate等只读；当前性及机会复核不构成执行授权。内部 IndicatorAlgorithm/SignalAlgorithm、OpportunityRuleAlgorithm、止盈/止损及编排见 [BUY](BUY.md#component-api)、[TAKE-PROFIT](TAKE-PROFIT.md#profit-decision)、[STOP-LOSS](STOP-LOSS.md#stop-state)、[EVALUATION](EVALUATION.md#round-flow)，不作新增公开模块入口。

<a id="contracts"></a>
## 唯一主定义与跨文件合同

| 实际合同 | 主定义及必要保护 |
| --- | --- |
| 源配置、组件、精度及版本 | [CONFIG](CONFIG.md#strategy-config)、[注册](CONFIG.md#component-registry)、[校验](CONFIG.md#validation)、[BUY精度](BUY.md#precision)。完整合法配置、同symbol名称唯一、原版本固定；保存/删除不改原运行；无静默升级。 |
| 固定配置、应用及原份额 | [APPLICATION](APPLICATION.md#snapshot-contract)、[A-01](APPLICATION.md#a01-application-effect)、[事务](APPLICATION.md#application-transaction)、[晚到成交](APPLICATION.md#late-fill)。同源同完整配置/格式/算法版本复用现行；原快照名称/来源修订保持；真实X→Y→X/不同源生成新快照，旧订单/买入依据独立。 |
| 控制及调度 | [CONTROL](CONTROL.md#control-semantics)、[A-01](CONTROL.md#a01-evaluation-interval)、[封闭](CONTROL.md#round-closure)、[EVALUATION计划](EVALUATION.md#schedule-contract)。初始化固定间隔默认15s，运行内不改；暂停/方向/恢复门分开，实际旧责任不凭页面或通知结束。 |
| 组件与六机会 | [BUY固定输入](BUY.md#input-position)、[复用](BUY.md#reuse-identity)、[连续状态](BUY.md#state-contract)、[组合](BUY.md#group-algorithm)、[机会事实](BUY.md#opportunity-facts)、[本笔](BUY.md#opportunity-own-key)、[复核](EVALUATION.md#opportunity-recheck)。两层组合三态、六机会合取、真实首成交/在途/VWAP及本笔恰一次；不同合法起点/前态不可混用。 |
| 完整经济、止盈及H | [TAKE-PROFIT经济](TAKE-PROFIT.md#economic-basis)、[阈值](TAKE-PROFIT.md#thresholds)、[执行保护](TAKE-PROFIT.md#execution-protection)、[H](TAKE-PROFIT.md#tracking-state)、[兼容](TAKE-PROFIT.md#compatibility-algorithm)。FIXED单T，TRAILING原A/F/D或r、独立冻结及共同正仿射转换保持；OPT-09仅P03讨论。 |
| 固定止损及接管 | [STOP-LOSS计划](STOP-LOSS.md#plan-lifecycle)、[触发](STOP-LOSS.md#trigger-validity)、[接管](STOP-LOSS.md#takeover-flow)、[闭包](STOP-LOSS.md#takeover-closure)。固定S/有效触发与实际原请求责任区分，先证替换可行，不重叠占用、不盲撤/重发；H01/H02保持。 |
| 正式轮与原子性 | [EVALUATION输入](EVALUATION.md#round-input)、[对象集合](EVALUATION.md#subject-set)、[固定行情](EVALUATION.md#market-freeze)、[完整性](EVALUATION.md#round-completeness)、[原子集合](EVALUATION.md#atomic-set)、[留存](EVALUATION.md#retention-matrix)。先旧仓后唯一BUY_SLOT，轮初资金、门外纯计算/最终短门复核，必要变化及可信进度同可靠提交。 |
| 候选与未知恢复 | [EVALUATION当前性](EVALUATION.md#candidate-currentness)、[执行边界](EVALUATION.md#candidate-execution-boundary)、[恢复](EVALUATION.md#recovery-evidence)、[封闭](EVALUATION.md#closure-proof)、[原结局](EVALUATION.md#round-status)。原键/实际结果/封闭独立证明，不凭查无、最大轮号、超时、日志或重启宣称原效果；不重复执行、接纳、发撤。 |
| 真实历史与临时观察 | [HISTORY留存](HISTORY.md#retention-contract)、[分页](HISTORY.md#history-pagination)、[可用性](HISTORY.md#history-availability)、[打印](HISTORY.md#print-cache)、[SSE](HISTORY.md#stream-seam)。OPT-01动态keyset默认100条、不承诺跨页完整；单页及详情真实。OPT-02 REST权威、SSE提示及临时打印，缺证有界重读。最多120条完整PrintBlock FIFO（非行数）、字节及全局限制，BT打印0。 |

<a id="owners"></a>
## 跨模块及数据责任

| owner / 共用入口 | 实际接缝及剩余责任 |
| --- | --- |
| [Market](../market/README.md#contracts) | SOURCE需求与工作、INPUT固定内容/LiveCutoff及合法起点、PRICE用途/实际价格头；共享兼容只读证据不共享交易状态；最终核真实依赖和时效。MK-06必要完成根/更正/质量不因OPT-02减少。 |
| Portfolio（P03） | 提供真实轮初资金、份额、成本B/C/Q/q、完整经济P、原逻辑买入/firstFill/pending/VWAP及容量/费用事实，唯一预占及经济原根；Strategy不复制账本。真实公开DTO、待交影响、同事务保护、H兼容与固定S/原保护对应待验。 |
| Trading（P03） | 原Candidate接纳/复核、唯一请求/Claim/Permit、真实H出口、原订单/Fill/费用/取消及交付；建议非许可。未交接/可能发/已发、撤中partial及未知各按原责任，实际纵向链待验。 |
| Account（P03，经合法依赖） | 实际来源/覆盖、真实账户及公共BNB、遗留核对和灾后禁写；Strategy不反向访问Account/私表，实际缺证限制其真实依赖。 |
| Backtest/Shadow（P04） | 原固定内容、独立历史/实时钟、原初始化/START/终结及共同模拟；BT检查点不得领先真实完整事实，不重撮合，Shadow不补过去，模拟私有/密钥/发撤0。整体历史删除另议，不套REAL安全清理。 |
| [SYSTEM](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md) / [DATABASE](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#strategy-data) | 共同安全、无损数值、实际资源全序/短门、事务及恢复；现有9张Strategy候选表，不增状态/打印/工作流表。正式迁移统一实际相对链接及旧冲突。 |

现有候选表权威入口：strategy_config（CONFIG）、strategy_snapshot（APPLICATION）、strategy_runtime（CONTROL/EVALUATION）、strategy_calc_state（BUY/EVALUATION）、strategy_share_state（APPLICATION/CONTROL/止盈/止损/EVALUATION）、strategy_key_round / strategy_candidate / strategy_key_event（EVALUATION可靠写、HISTORY只读）、strategy_operation（CONFIG/APPLICATION/CONTROL原回执）。物理DDL/索引/实际锁序待真实工程；原安全清理只删除可删明细，未决及活动引用独立保护。

<a id="decisions"></a>
## 已确认决议及优化承接

| 原决议 | 实际主定义及共同责任 |
| --- | --- |
| R01 | CONTROL生命周期、EVALUATION封闭、HISTORY安全清理，P03原交接/冻结摘要。 |
| R02 | CONFIG源删除、APPLICATION固定配置独立。 |
| R03 | CONTROL主控制/双开关、EVALUATION真实调度及候选当前性；S03 A-01固定间隔。 |
| R04 | CONFIG注册及BUY原五组件、版本、状态、两层组合；原旧编号映射见WORKFLOW。 |
| R05 | STOP-LOSS固定S/H01/H02及接管、EVALUATION实际完整轮，P03/P04原经济及执行。 |
| R06 | Market、BUY固定行情及EVALUATION实际可知边界，保正式/展示隔离。 |
| R07 | EVALUATION必要可靠状态/关键轮、HISTORY留存与临时打印；最新120条及OPT-01/02优先。 |
| R08 | CONFIG统一源库、APPLICATION固定快照及旧绑定；S02 A-01复用规则。 |
| R09 | TAKE-PROFIT单T及完整经济/精度；P03保原费用、原保护与H专项。 |
| R10 | 全部文件准确symbol/scope及公共BNB/独立资金责任，SYSTEM/原owner及安全清理。 |

最新 [OPT-01～09](../../06-WORKFLOW.md#s08-opt) 为有效确认：01/02已定向落实；03必要变化写及可信进度同事务、04同轮兼容复用/可信增量、05共享有界资源/固定计划、07普通类和纯函数/单一权威、不建设通用平台；06保原五接口23方法；08本次压缩重复WORKFLOW；09仅留P03讨论。不新增业务表/模块/HTTP/算法、不关闭任何原技术待验。实际收益须测真实数据库写入、调用数、等价性、资源及故障。

<a id="verification"></a>
## 原42项详细场景逐项覆盖

原 [DEVELOPMENT](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md) 九组共42行（4+6+3+5+3+8+5+5+3），与八份正文原验收映射对应；旧compare/validate/control入口按已认可合并规则，原约200行改120条完整块，OPT-01/02按最新合同，旧编号按明确映射。下表为导航，不复制436条详细测试，不能代替真实工程执行。原跨模块及V/X完整联合验收保留。

| 原场景（组内序号） | 功能验收及责任 |
| --- | --- |
| [library 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-library) 名称、Unicode、唯一并发、跨symbol | ST-03-T01/T02、ST-04-T02、ST-09-T01、ST-10-T02 |
| [library 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-library) 保存合法性与运行适用性、原不兼容 | ST-02-T02、ST-03-T03～08、ST-04-T04、ST-07-T03 |
| [library 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-library) 活动源修改删除、并发及未知、固定配置独立 | ST-04-T01/T03、ST-05-T01、ST-06-T01～04、ST-09-T02/T03、ST-08-T03 |
| [library 4](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-library) 查询/创建/保存/验证/删除预览/确认、原operation及引用 | ST-01-T01～03、ST-02-T01、ST-03-T07、ST-05-T01/T02、ST-06-T02/T03、ST-08-T01～03、ST-10-T01/T02 |
| [application 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-application) 保存/重复/无变化/X→Y→X/仅改绑 | ST-12-T03/T04、ST-13-T01/T02；A-01 同源同配置复用、源修订并发复核及原历史保留均已纳入。 |
| [application 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-application) v1/v2/v3、未清、预览事实变化、晚到买入、H/计数 | ST-12-T02/T05/T06、ST-13-T03～06。 |
| [application 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-application) 计数/删源/复制、BT排队、REAL清理 | ST-14-T01～03、ST-15-T01/T02、ST-16-T01～03、ST-17-T02。 |
| [application 4](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-application) RUN暂停、整体拒绝、影响重核、CURRENT、原锁 | ST-11-T02、ST-12-T01/T02/T05/T06、ST-13-T02/T03/T05/T06/T09。 |
| [application 5](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-application) 原子写入及ACK丢、原键、源后删 | ST-13-T07/T08、ST-17-T01/T03。 |
| [application 6](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-application) 快照筛选、源已删/同名重建、准确详情及固定复制 | ST-14-T01/T02、ST-15-T01/T02、ST-16-T01～03。 |
| [control 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-control) V-09/10 / X-05/18：RUN双开/单开/双关、PAUSE、恢复、新旧控制；关卖TRAILING | ST-18-T02、ST-19-T02/T03、ST-20-T01/T08、ST-22-T01/T06、ST-23-T01/T02/T07 |
| [control 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-control) V-05/09 / X-03/05：控制/应用先后、下一计划点/漏轮、BT历史钟、H前后、关页 | ST-18-T03/T05、ST-20-T02～05/T08、ST-22-T03/T04、ST-23-T03/T05/T06；固定计划共同合同及下列 A-01 验收；原应用 ST-12/13、S07 正式轮继续承接 |
| [control 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-control) V-09/18 / X-05：同代次pause/directions、迟到resume、重启、GET/SSE | ST-20-T06/T07、ST-21-T03/T04、ST-22-T02～05、ST-23-T02/T04～06、ST-24-T01～05 |
| [signals 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-signals) V-02 / X-07/10：完成/形成/种子/重复/缺根/版本 | ST-25-T01～08、ST-26-T01～05；可信状态/原子提交由S07联合验证。 |
| [signals 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-signals) V-02 / X-07：旧S01/S03/S08三信号边界 | ST-27-T01～05、ST-28-T01～04、ST-29-T01～05，准确新编号映射。 |
| [signals 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-signals) V-02/04：N/k、位置、状态隔离/复用、迟到 | 共用输入/复用/状态、ST-25-T04～08、ST-26-T03～05、ST-27-T03/T05、ST-28-T02、ST-29-T03/T05、ST-30-T06、ST-37-T06/T08；S07最终复核保持。 |
| [signals 4](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-signals) V-03 / X-06：AND/OR/WEIGHTED、未知权重及层数 | ST-30-T01～07、ST-37-T01；原CONFIG结构校验及机会/共同保护不被OR绕过。 |
| [signals 5](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-signals) V-01/02/04：无损配置、版本、第三层/权重、纯计算与状态保存故障 | ST-25-T06～08、ST-26-T05、ST-27-T02/T05、ST-29-T02/T04/T05、ST-30-T04/T05/T07、ST-37-T08/T12；S07真实原子提交继续。 |
| [opportunity 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-opportunity) V-03 / X-06：首成交/冷却/partial/他pending/跨桶 | ST-31-T01～05、ST-32-T01～04；真实业务时钟及冷却关闭不造隐藏门槛。 |
| [opportunity 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-opportunity) V-03 / X-06：当前桶/滚动/真实VWAP/在途/附近及本笔 | ST-33-T01～05、ST-34-T01～05、ST-35-T01～05、ST-36-T01～05及共用原事实/ownKey；原价例105/120/122与gap10、同logicalBuy附近去重完整承接。 |
| [opportunity 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-opportunity) V-03/05 / X-06：公开真实事实、映射、部分成交、覆盖缺证及执行复核 | [机会事实](BUY.md#opportunity-facts)、[本笔身份](BUY.md#opportunity-own-key)、[复核边界](BUY.md#opportunity-recheck)，ST-31-T02/T03、ST-33-T02/T03/T05、ST-34-T03/T05、ST-35-T02/T04～07、ST-36-T03～06、ST-37-T03/T09；P03/P04真实纵向链、S07事务待验。 |
| [profit 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-10：FIXED有效T、等值与精度 | ST-38-T01/T05/T06；R09 NOTE-01实际精度/反算一致性P03。 |
| [profit 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-10：两模式参数合法及规范化 | ST-38-T02、ST-39-T01、原CONFIG，旧固定版本保护。 |
| [profit 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-10 / X-24：完整P、费用及尾量 | 共用经济及ST-38-T03/T04/T06；P03/P04真实经济、收费情景/量化/来源。 |
| [profit 4](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-10：激活/回吐及最低F | ST-39-T02～04、ST-40-T02；实际合法推进/完整提交S07。 |
| [profit 5](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-10：C/B部分成本及比例r | ST-39-T05、ST-41-T02/T03/T06；真实partial与原B/余量/转换一致性。 |
| [profit 6](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-10：必要依据、非法及显示舍入 | ST-38-T05、ST-39-T06、ST-40-T02/T10/T11、ST-41-T05/T11；保原exact/适用投影及真实缺证。 |
| [profit 7](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-07/10 / X-04/30：冻结/partial/费用/H8或18 | ST-38-T09、ST-39-T08/T09、ST-40-T05～08/T10、ST-41-T01～06/T10/T11；共同映射/原实际观察/精度及原单保护P03真实证明。 |
| [profit 8](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-profit) V-10 / X-24/30：固定精简、浮动互斥/关卖及兼容缺证 | ST-38-T02/T07、ST-39-T01/T07～09/T11、ST-40-T03/T06/T09、ST-41-T04/T05/T07～12；原配置/冻结/转换及留存保持。 |
| [stop 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-stop) V-09/10：L、完整C/q/W、最低合法S及filters | ST-42-T01～06、ST-45-T02/T03/T12；P03实际完整费用及精确求解、真实W/余量与资源/精度。 |
| [stop 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-stop) V-09/10：R=S/跌破、固定S、漏轮、无成交、普通BNB | ST-42-T06、ST-43-T01～06/T08、ST-44-T01/T02、ST-45-T03/T11/T16；P04真实模拟时序。 |
| [stop 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-stop) V-09/10 / X-04：回升、跨轮、候选到期、临时缺证及失效 | ST-44-T01～07/T09/T10、ST-45-T07/T08/T11/T14/T16；原应用/控制、原取消及BT可信接续。 |
| [stop 4](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-stop) V-09/10：原止盈接管、实际替换可行性、未知、撤中partial及隔离 | ST-43-T07、ST-44-T07～09、ST-45-T01～17；接管原流程、原权限及事实闭包完整设计覆盖，P03/P04真实实施/纵向验证。 |
| [stop 5](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-stop) V-09/10：配置、原子计划/触发、读取及无手工触发 | ST-42-T01/T08/T09、ST-43-T03/T09、ST-44-T10/T11、ST-45-T17；S07/S08实际轮/事务/显示及原历史继续。 |
| [round 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-round) V-04/05 / X-01/03：2EXIT+BUY、轮初1000/后来500、精确集合/迟到 | ST-46-T04/T05、ST-47-T01～04/T13、ST-48-T01/T02/T11、ST-49-T01～04、ST-50-T08/T15、ST-51-T04/T10；完整旧后新及原子集合。 |
| [round 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-round) V-04/19 / X-01/08：普通轮、逐写失败、未知、并发/封闭 | ST-46-T07/T11、ST-47-T11/T14、ST-48-T09/T10、ST-49-T05/T06/T08～11/T16、ST-51-T01～12/T15/T16/T18；真实原键/原子效果及封闭、详情未留存。 |
| [round 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-round) V-04/19 / X-08/22：候选过期/未成单、多候选、H及关键证据 | ST-46-T04/T05、ST-47-T08/T14、ST-48-T03/T13、ST-49-T05～07/T13、ST-50-T02～06/T11/T12、ST-51-T01/T15/T16；完整关键轮与原状态、查询非许可。 |
| [round 4](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-round) V-18/19：局部缺证/独立卖出、错scope、普通读失败 | ST-46-T12、ST-47-T02/T11/T12/T16、ST-48-T04/T05/T07/T12/T15、ST-49-T14、ST-50-T01/T04/T07/T08/T14、ST-51-T14/T15；独立可信路径及查询写0。 |
| [round 5](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-round) V-04/05/19 / X-01/03/08：真实evaluate、2EXIT+BUY、逐写故障/并发 | ST-46-T01/T04/T07、ST-47-T01/T02/T13/T14、ST-48-T01/T09～12、ST-49-T01～03/T08～12/T15/T16、ST-50-T03/T13/T15、ST-51-T02～08/T11/T12/T18；真实工程验收待执行。 |
| [history 1](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-history) V-04/19 / X-08：打印开关、原约200行整块（Human最新调整为最多120条完整日志）/超大块、慢客户端、重启、BT无打印 | ST-52-T02/T10、ST-54-T05、ST-55-T07保真实历史与展示隔离；ST-56-T01/06/07、ST-57-T01/04、ST-58-T01～11、ST-59-T05/06/08覆盖完整打印及资源。 |
| [history 2](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-history) V-12/13/14/15/18：三用途scope、固定配置、BT检查点、Shadow栅栏及REAL旧路径 | ST-52-T01/T09、ST-53-T02/T06、ST-54-T07、ST-55-T06；ST-56-T03、ST-57-T04/06、ST-58-T06/08、ST-59-T08/09；S07原控制/提交/未知及P03/P04实际生命周期/隔离继续保持。 |
| [history 3](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-history) V-04/18/19 / X-08/22：GET各历史、POST打印登记/释放、SSE跨scope/gap及只读 | ST-52-T01～10、ST-53-T01～08、ST-54-T01～07、ST-55-T01～07；历史四GET及ST-56～59全部编制，原联合验收仍待真实执行。 ST-56～59各项验收，尤其ST-52-T06～08、ST-59-T01～06/T10；最新OPT-01/02为准。 |

各功能验收主定义：[CONFIG](CONFIG.md#verification) · [APPLICATION](APPLICATION.md#verification) · [CONTROL](CONTROL.md#verification) · [BUY](BUY.md#verification) · [TAKE-PROFIT](TAKE-PROFIT.md#verification) · [STOP-LOSS](STOP-LOSS.md#verification) · [EVALUATION](EVALUATION.md#verification) · [HISTORY](HISTORY.md#verification)。原42项Strategy与Market27项合计69项详细场景；81功能/37HTTP含SSE/539项功能验收（Strategy436、Market103），全为NOT_EXECUTED。

<a id="closure"></a>
## 整体自检及开放责任

静态核对：实际59连续功能、28个完整前缀区分的HTTP/SSE（无重复）、5组23方法、436个唯一验收ID、九组42场景及原映射所引测试编号/区间存在；八份功能稿及Market未改。核对上述主定义与实际控制、配置、完整对象、输入/状态、原子集合、候选、历史及SSE接缝；无新增A/B阻断。此为文档目录/映射与合同审查，不是逐字段独立审核、真实实现或工程测试。

| 收口注意事项 | 必须保留及验证 |
| --- | --- |
| S09-N01 接口及主定义 | 五组23方法，源/运行前缀、共享回执、实际owner调用，旧正式稿四接口及旧HTTP/信号标识在获准迁移时统一，不能把旧稿当第二有效合同。 |
| S09-N02 决议及覆盖 | 原42+27详细场景、436+103用例、V-01～20/X-01～31、52 NOTE、R01～R10、S02/S03 A-01与S03-A01-NOTE-01～03、S04～S08原三项注意事项及R07/R08/R09 NOTE-01～04全保留；120条、OPT-01/02及有效最新确认优先，正式迁移统一PENDING/SYSTEM/DEVELOPMENT等。 |
| S09-N03 工程接缝 | B-01～05（B-01～04 P0）、N1/N2/N3、原N/SEC/N4及灾后、F02-N01～05、F05-N04/N07/N08及其他40专项、P02-PRE-N01～06、Market D类及原全部待验；真实来源/价格/独立盘口时效、账户、精度、资源、PG锁/原子性/ACK未知/冷启动栅栏、实际经济待交、接纳/发送/撤核、BT检查点/Shadow栅栏及实际历史清理/备份。P03 H进一步简化及P04历史删除不提前决定。 |

实际持久Fill→Portfolio经济/份额/原事实→Strategy完整正式轮→Trading接纳/发送及原责任须真实纵向验证，不用手拼DTO替代。所有原待验以 [PENDING](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md)、[DEVELOPMENT开放项](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#open-items)、[Market待验](../market/README.md#verification)、八份功能验收和[WORKFLOW](../../06-WORKFLOW.md#checkpoint)为准；不以静态收口关闭。独立审核、Human整体验收及正式迁移尚未启动；仅另获明确授权推进，不自动启动P03/P04、Codex或代码。

[WORKFLOW](../../06-WORKFLOW.md#checkpoint) · [Market](../market/README.md) · [原Strategy素材](https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md)
