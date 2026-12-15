# Portfolio｜功能与接口目录

> V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；R12变更已获Human验收HUMAN_PASS；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。 新targetCapacity正整数最小1，旧值不静默改写。

<a id="functions"></a>

## 功能与HTTP/SSE目录

| 主定义 | 实际候选HTTP Method / URL 或内部/公开调用 | 主定义验收 |
| --- | --- | --- |
| [PF-01 原经济根及应用身份](ECONOMICS.md#pf-01) | 原经济根/应用身份 | 10（PF-01-T01～T10） |
| [PF-02 原根待应用影响登记](ECONOMICS.md#pf-02) | registerPendingImpact | 10（PF-02-T01～T10） |
| [PF-03 原根可靠分量及目标差额应用（T-ECON）](ECONOMICS.md#pf-03) | applyEconomicFacts / readEconomicReceipt | 15（PF-03-T01～T15） |
| [PF-05 公共实际资产、归属及初始化资格](CAPITAL.md#pf-05) | `GET /api/portfolio/public/assets` | 19（PF-05-T01～T19） |
| [PF-07 公共BNB储备及实际经济归属](CAPITAL.md#pf-07) | `GET /api/portfolio/public/bnb` | 10（PF-07-T01～T10） |
| [PF-08 独立运行资金及实际可周转本金](CAPITAL.md#pf-08) | `GET /api/portfolio/runs/{purpose}/{businessRunId}/capital` | 10（PF-08-T01～T10） |
| [PF-10 一份原预占、实际占用并集及两层资金资格](CAPITAL.md#pf-10) | prepareResourceBasis / evaluateResourceEligibility / applyReservationTarget | 15（PF-10-T01～T15） |
| [PF-11 未来买入预算B及目标容量配置](POSITION.md#pf-11) | `GET /api/portfolio/runs/{purpose}/{businessRunId}/buy-settings`；`POST /api/portfolio/runs/{purpose}/{businessRunId}/buy-settings/preview`；`POST /api/portfolio/runs/{purpose}/{businessRunId}/buy-settings` | 9（PF-11-T01～T09） |
| [PF-12 原logicalBuy建立、原预算冻结及容量占用](POSITION.md#pf-12) | prepareLogicalBuy / establishLogicalBuy | 13（PF-12-T01～T13） |
| [PF-13 容量可靠关闭及迟到责任恢复](POSITION.md#pf-13) | resolveCapacityResponsibility | 16（PF-13-T01～T16） |
| [PF-14 实际份额建立、归并及剩余数量](POSITION.md#pf-14) | prepareShareAllocation / applyShareTarget | 12（PF-14-T01～T12） |
| [PF-15 firstFill、logicalBuy VWAP、share W及有效在途事实](POSITION.md#pf-15) | projectBuyFacts / prepareOpportunityFacts | 12（PF-15-T01～T12） |
| [PF-16 logicalBuy人工锁及后续到账继承](POSITION.md#pf-16) | `POST /api/portfolio/runs/{purpose}/{businessRunId}/logical-buys/{logicalBuyId}/manual-lock/preview`；`POST /api/portfolio/runs/{purpose}/{businessRunId}/logical-buys/{logicalBuyId}/manual-lock` | 11（PF-16-T01～T11） |
| [PF-17 独立实际资产权益、固定初始权益NAV](RISK.md#pf-17) | prepareNavBasis / deriveNavTarget | 12（PF-17-T01～T12） |
| [PF-18 NAV历史更正闭包、实际非正权益及缺证](RISK.md#pf-18) | prepareNavCorrection / applyNavCorrection | 12（PF-18-T01～T12） |
| [PF-19 回撤风险锁存、人工恢复及真实统计](RISK.md#pf-19) | `GET /api/portfolio/runs/{purpose}/{businessRunId}/risk`；`POST /api/portfolio/runs/{purpose}/{businessRunId}/risk/recovery-preview`；`POST /api/portfolio/runs/{purpose}/{businessRunId}/risk/recovery` | 12（PF-19-T01～T12） |
| [PF-20 实际资产向量及真实费用经济处理](ECONOMICS.md#pf-20) | P内部实际经济计算/原事务（见主定义） | 12（PF-20-T01～T12） |
| [PF-21 买入净到账、双成本及实际历史费用价值](ECONOMICS.md#pf-21) | P内部实际经济计算/原事务（见主定义） | 12（PF-21-T01～T12） |
| [PF-22 原份额精确分配及真实费用量化守恒](ECONOMICS.md#pf-22) | P内部实际经济计算/原事务（见主定义） | 12（PF-22-T01～T12） |
| [PF-23 实际退出消耗及双成本精确结转](ECONOMICS.md#pf-23) | P内部实际经济计算/原事务（见主定义） | 12（PF-23-T01～T12） |
| [PF-24 逐Fill本金回收、现金盈利及完整实际净收益](ECONOMICS.md#pf-24) | P内部实际经济计算/原事务（见主定义） | 18（PF-24-T01～T18） |
| [PF-25 真实费用/成本/分配更正及完整后继经济闭包](ECONOMICS.md#pf-25) | P内部实际经济计算/原事务（见主定义） | 14（PF-25-T01～T14） |
| [PF-26 完整份额经济基准、真实尾量及预计完整P](ECONOMICS.md#pf-26) | P内部实际经济计算/原事务（见主定义） | 12（PF-26-T01～T12） |
| [PF-27 全部可信可达收费情景、混合费用及有限上界](ECONOMICS.md#pf-27) | P内部实际经济计算/原事务（见主定义） | 14（PF-27-T01～T14） |
| [PF-28 有效阈值换算及统一ExitQuote](ECONOMICS.md#pf-28) | P内部实际经济计算/原事务（见主定义） | 14（PF-28-T01～T14） |
| [PF-29 共用精确价格求解、最低tick及最小性证明](ECONOMICS.md#pf-29) | P内部实际经济计算/原事务（见主定义） | 13（PF-29-T01～T13） |
| [PF-30 FIXED/TRAILING保护价格、报价取高及最终复核](ECONOMICS.md#pf-30) | P内部实际经济计算/原事务（见主定义） | 12（PF-30-T01～T12） |
| [PF-31 R05固定S、静态/动态filters及H01边界](ECONOMICS.md#pf-31) | P内部实际经济计算/原事务（见主定义） | 13（PF-31-T01～T13） |
| [PF-32 原订单整体经济保护对应及失效核查](ECONOMICS.md#pf-32) | P内部实际经济计算/原事务（见主定义） | 16（PF-32-T01～T16） |
| [PF-33 完整正式轮与实际动作经济事实读取](DECISION-INPUT.md#pf-33) | readRoundBasis | 20（PF-33-T01～T20） |
| [PF-34 选中份额应用经济依据读取](DECISION-INPUT.md#pf-34) | readApplicationBasis | 15（PF-34-T01～T15） |
| [PF-35 给定实际价格的公开经济纯计算](DECISION-INPUT.md#pf-35) | quoteExit | 16（PF-35-T01～T16） |
| [PF-36 精确最低保护价的公开纯计算](DECISION-INPUT.md#pf-36) | solvePrice | 18（PF-36-T01～T18） |
| [PF-37 原实际经济依赖及当前性核查](DECISION-INPUT.md#pf-37) | verifyCurrent | 28（PF-37-T01～T28） |
| [PF-38 原T-ACCEPT最小公开事务参与](CAPITAL.md#pf-38) | reserveForAcceptance | 18（PF-38-T01～T18） |
| [PF-39 REAL周期、唯一活动资格及原生命周期事务保护](LIFECYCLE.md#pf-39) | readRealCycleBasis / lockRealCycleScope / lockRealCycleCapital | 12（PF-39-T01～T12） |
| [PF-40 初始经济、一次本金归属及首次启动的P事务参与](LIFECYCLE.md#pf-40) | commitRealCreate / commitRealStart | 35（PF-40-T01～T35） |
| [PF-41 REAL结束中生命周期及经济责任保持](LIFECYCLE.md#pf-41) | commitRealEndEntry / readRealEndBasis | 22（PF-41-T01～T22） |
| [PF-42 交还前经济及不可变结束摘要](LIFECYCLE.md#pf-42) | prepareRealEndHandover | 22（PF-42-T01～T22） |
| [PF-43 公共资产、原来源及同一责任交接](LIFECYCLE.md#pf-43) | commitRealEnd | 24（PF-43-T01～T24） |
| [PF-44 公共遗留固定保留调整、解除、整笔归还及实际公共可用量](LIFECYCLE.md#pf-44) | prepareLegacyResolution / commitLegacyResolution / readLegacyProtectionViews / readLegacyAssetPage | 31（PF-44-T01～T31） |
| [PF-45 旧经济明细及冻结摘要安全清理](LIFECYCLE.md#pf-45) | readRealCleanupBasis / lockRealCleanupEvidence / commitRealCleanup | 28（PF-45-T01～T28） |
| [PF-46 REAL活动周期、历史周期及冻结摘要查询](QUERY.md#pf-46) | `GET /api/portfolio/real-cycles`；`GET /api/portfolio/runs/{purpose}/{businessRunId}/cycle` | 17（PF-46-T01～T17） |
| [PF-47 logicalBuy、share及实际持仓详情](QUERY.md#pf-47) | `GET /api/portfolio/runs/{purpose}/{businessRunId}/logical-buys`；`GET /api/portfolio/runs/{purpose}/{businessRunId}/shares`；`GET /api/portfolio/runs/{purpose}/{businessRunId}/shares/{shareId}` | 18（PF-47-T01～T18） |
| [PF-48 必要经济及NAV历史](QUERY.md#pf-48) | `GET /api/portfolio/runs/{purpose}/{businessRunId}/economic-history`；`GET /api/portfolio/runs/{purpose}/{businessRunId}/economic-history/{kind}/{recordId}` | 17（PF-48-T01～T17） |
| [PF-49 Portfolio原本人操作结果查询](QUERY.md#pf-49) | `GET /api/portfolio/runs/{purpose}/{businessRunId}/operations/{operationId}` | 15（PF-49-T01～T15） |
| [PF-51 Portfolio权威变化通知（SSE）](QUERY.md#pf-51) | `GET /api/portfolio/public/events`（SSE）；`GET /api/portfolio/runs/{purpose}/{businessRunId}/events`（SSE） | 24（PF-51-T01～T24） |

同一路由原用途复用不重复计数；HEAD/共同安全入口、交易所来源端点、内部算法不计。Method/URL、字段、错误、准入、状态、算法、事务、原身份和验收以主定义为准；POST预览严格只读并受原同源保护。原当批历史计数/“后续”表述按最新实际主定义及[WORKFLOW](../../06-WORKFLOW.md#checkpoint)解释，不视为未编制，也不宣称已实施。

<a id="java-api"></a>

## 公开Java合同

| 现有公开组及主定义 | 实际公开方法名称（完整签名见主定义） |
| --- | --- |
| [PortfolioEconomicDeliveryApi](ECONOMICS.md#pf-02)（4，原3＋1） | `registerPendingImpact`；`applyEconomicFacts`；`readEconomicReceipt`；P06附属[readShareAllocationWork](ECONOMICS.md#share-allocation-work) |
| [PortfolioDecisionInput](DECISION-INPUT.md#read-contract)（5） | `readRoundBasis`；`readApplicationBasis`；`quoteExit`；`solvePrice`；`verifyCurrent` |
| [PortfolioOrderAcceptanceApi](CAPITAL.md#pf-38)（1） | `reserveForAcceptance` |
| [PortfolioActualResourceApi](CAPITAL.md#actual-resource-api)（2） | `readActualResourceBasis`；`verifyActualResourceBasis` |
| [PortfolioRealLifecycleApi](LIFECYCLE.md#real-cycle-api)（16） | `readRealCycleBasis`；`lockRealCycleScope`；`lockRealCycleCapital`；`commitRealCreate`；`commitRealStart`；`commitRealEndEntry`；`readRealEndBasis`；`prepareRealEndHandover`；`commitRealEnd`；`prepareLegacyResolution`；`commitLegacyResolution`；`readRealCleanupBasis`；`lockRealCleanupEvidence`；`commitRealCleanup`；`readLegacyProtectionViews`；`readLegacyAssetPage` |
| [PortfolioBacktestLifecycleApi](LIFECYCLE.md#portfolio-backtest-lifecycle)（6） | `initializeBacktestCapital`；`observeBacktestNav`；`readBacktestEndBasis`；`sealBacktestCapital`；`readBacktestHistoryDeleteBasis`；`participateBacktestHistoryDelete` |
| [PortfolioShadowLifecycleApi](LIFECYCLE.md#portfolio-shadow-lifecycle)（7） | `readShadowBasis`；`lockShadowScope`；`initializeShadowCapital`；`transitionShadowCapital`；`observeShadowNav`；`readShadowHistoryDeleteBasis`；`participateShadowHistoryDelete` |

生命周期后续扩展见[结束](LIFECYCLE.md#end-lifecycle-api)、[最终交接](LIFECYCLE.md#real-final-end-api)、[遗留](LIFECYCLE.md#legacy-resolution-api)、[清理](LIFECYCLE.md#real-cleanup-p-api)、[遗留只读](LIFECYCLE.md#legacy-protection-read)及[ST-18/19原CONTROL展示](QUERY.md#real-control-display)、[ST-11 REAL应用页APPLICATION展示](QUERY.md#real-application-display)。均复用readRealCycleBasis：原运行读取签名及既有用途保持；R13-4独立资产页/点读另用既有生命周期组新readLegacyAssetPage，prepare/commitLegacyResolution承接整笔RETURN；APPLICATION仅有界真实成员及同页基础事实，CONTROL保原身份页/点，摘要不取份额。展示PAGE/POINT不能作正式经济、本人选择或写保护依据。经济交付追加方法见[PF-03](ECONOMICS.md#pf-03)，五个原经济输入见PF-33～37；不扩PF-33/PF-34用途、不新增第六个经济输入或第二账本。P不反向依赖S/T，浏览器仅REST；SHADOW实际展示按[模拟真实查询](QUERY.md#simulation-history-query)。

<a id="common-contracts"></a>

## 共同边界

[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)为共同安全、资源、原全序、未知、数据及待验的正式主定义；[联合导航](../../01-INDEX.md#joint-contract-navigation)仅定位实际owner。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类真实symbol/scope必核。预览不预占/取证/写入，确认依原身份/实际修订及本人准确影响。原可靠结果与当前状态分离；错误、真实未知、局部已知、合法删除、无适用事实不混，HTTP/SSE/ACK不授许可。不从显示舍入、JS Number、旧响应、查无或零余额推正式依据。保P01/P02 HUMAN_PASS、R01～R10及全部旧验收/NOTE，P04/P05设计阶段HUMAN_PASS，见[P05正式验收记录](../../06-WORKFLOW.md#p05-human-pass)，P06原独立审核REWORK_REQUIRED + INCOMPLETE；F01设计层RESOLVED，独立定点复核及覆盖收口已完成，P06 HUMAN_PASS、V4整体设计HUMAN_PASS，见[正式验收记录](../../06-WORKFLOW.md#p06-v4-human-pass)；实际工程另行授权。

<a id="pages"></a>

## 固定交易对 Portfolio 页面

从公共首页或合法固定symbol窗口进入，先按PF-46实际活动键确定运行；无可靠活动资格仅显示实际未知/合法创建入口，不造run。Account集中公共首页，其他六模块在固定交易对窗口，见[公共首页](../account/README.md#pages)。窗口不切symbol，旧周期仅指原scope。

| 区域/动作 | 实际浏览器调用及反馈 |
| --- | --- |
| 当前/历史周期 | PF-46 ACTIVE/HISTORY及点读；待START、已START、ENDING、ENDED及实际未知分开。原冻结摘要按PF-42原值，INITIAL/FINAL原观察按需读，晚事实/清理不改成绩；T原结果独立。 |
| CREATE/首次START | TR-18显式evidence、预览、本人CREATE；TR-19独立START，旧设置预填不授权，不自动START/重复本金和快照；未知查TR-18原键。 |
| 资金、预算、容量 | PF-08/11当前视图、PF-05实际公共可用与TR-18独立新周期初始化、PF-11未来设置预览/确认；初始化后本金固定；分列本金、现金盈利、待分类、占用、实际可周转，B与容量独立。J09 A-01原合法取值与兼容、A-03运行中参数权限保持。 |
| 实际资产依赖 | PF-05/07/08只读实际已存证据；分列实际资产、受管归属、可证缺口、占用及未证范围。普通显示不触发网读；真实交易由Trading按需取证。缺口恢复不自动改本金、持仓、风险或普通恢复门。 |
| 持仓/份额 | PF-47 logicalBuy/share及点读；PF-16人工锁作用于原logicalBuy及后续到账；单份额原绑定/H/S使用ST-19，应用及锁中改绑走原ST-11～17，不从当前源重建原快照。订单/Fill见TR-28～30。 |
| 运行控制/应用 | 直接调用[ST-18～24](../strategy/CONTROL.md#st-18)、[ST-11～17](../strategy/APPLICATION.md#st-11)，不由P后端反向调用S。集中暂停、方向、选源、应用及恢复；原各独立确认保留，应用不恢复，初始化已固定初始策略不重复应用。分列主控制、方向、原恢复门、风险/客观限制。 |
| 风险/收益 | PF-19/08及PF-48按需历史，实际权益/独立NAV/回撤、现金盈利和完整收益分别；公共BNB不进NAV，不复活四项已取消风控。风险恢复PF-19、普通恢复ST-21/22、灾后公共首页TR-36及实际资产缺口各自独立。 |
| 人工卖/撤 | TR-10/11原准确份额/订单预览及本人确认；真实低价提醒、锁/数量/费/禁写等后端重核，无全局或批量交易。 |
| 结束/清理 | TR-20单向END_ENTRY，TR-21有限核对及最终只读预览，TR-22独立本人最终确认；END中仍占资格，可靠摘要/交接后才释放。TR-26明细安全清理、TR-27摘要独立删除分开；GET不触发。公共遗留至独立资产/订单；资产由P实际归属，整笔归还与订单完成独立，不复制余额、预占或旧管理权威。 |
| 原本人结果 | PF-49仅BUY_SETTINGS/MANUAL_LOCK/RISK_RECOVERY；CREATE/START/END/清理归TR-18，应用/控制归ST-24，人工卖撤归TR-32。保原operationId/目标/kind和有限观察，不以旧结果授当前许可。 |
| 临时打印 | 仅实际REAL（Shadow P04接线），默认关，原[ST-56～59](../strategy/HISTORY.md#st-56)实际显式登记/释放、GET/SSE；最多120条完整PrintBlock，整块FIFO、全局字节预算，向上查看不强制滚底/可返回最新，超大摘要/缺口提示，不补印/重放、不造未证成交。关页不停止后台；Backtest打印0。 |

普通显示5s、同资源一GET在途，隐藏详情按需；PF-51/ST-59按实际显示需求订阅，共原预算/退避。轻量展示自动处理中、部分受限、需本人处理及原真实Reason（可展开），不新增持久状态。读失败保最后可信值/原时点和未核；P/T/S/A独立GET不拼成全局原子经济或许可。原H、S、真实经济及候选资格不受页面影响。

<a id="verification"></a>

## 验收与联合导航

| 功能正文 | 功能 | 主定义验收 |
| --- | --- | --- |
| [CAPITAL](CAPITAL.md) | 5 | 72 |
| [DECISION-INPUT](DECISION-INPUT.md) | 5 | 97 |
| [ECONOMICS](ECONOMICS.md) | 16 | 203 |
| [LIFECYCLE](LIFECYCLE.md) | 7 | 174 |
| [POSITION](POSITION.md) | 6 | 69 |
| [QUERY](QUERY.md) | 5 | 91 |
| [RISK](RISK.md) | 3 | 36 |
| 合计 | 47 | 742 |

R13-1：PF-06原10项按PF-05-T10～T19承接，PF-09原13项按PF-40-T23～T35定向替换；原PF-51的24项保持（含ST-18/19真实P窄展示接缝）；不重复计映射引用。实际共同合同及开放责任见[P03联合收口](../account/README.md#joint-closure)、[V/X联合索引](../account/README.md#vx-coverage)、[开放NOTE](../account/README.md#joint-notes)。全部工程NOT_EXECUTED，真实精度、来源、PG事务、当前性、浏览器、资源及后续P04/P05责任保持。

P06-FIX原PortfolioEconomicDeliveryApi必要读取/锁核方法保持；R13-2现行7组40方法，原两组全面比较与混用参与由一组两方法实际资源证据合同替换，见[实际资源](CAPITAL.md#actual-resource-api)与[原验收处置](../../04-DEVELOPMENT.md#r13-2-acceptance-disposition)。不新增兼容入口或第二权威。

<a id="p04-integration"></a>
## P04联合增补

原P04整合基线为51功能、770项原验收、27HTTP含2SSE、六组28方法；R13-1固定历史基线49功能、770项主定义验收、24HTTP含2SSE；R13-2候选47功能、737项主定义验收、21HTTP含2SSE、7组40方法；P04新增两个窄生命周期组14方法（共八组42方法），新增PF-BT 5、PF-SH 5、PF-QUERY-BT 1、PF-QUERY-SH 2、PF-DELETE 4，共17项跨owner增补验收。至R13-3，除R13-1/R13-2已明确退出PF号及实际资源接口替换外的原身份、经济权威、五个DecisionInput及REAL 15方法保持；R13-4的窄只读方法增量见下述现行口径，不新增P HTTP/SSE。R13-3由PF-43承接独立遗留资产实际归属（含无挂单）、同一原reservation/应用根迁属及公共可用量隔离；独立存储主定义见[独立遗留资产表](../../03-DATABASE.md#table-portfolio-legacy-asset)，不复制旧成本或余额。

R13-4固定基线47功能、742项主定义验收、21HTTP含2SSE、八组43方法（REAL组16，新增readLegacyAssetPage；原prepare/commitLegacyResolution、reserveForAcceptance及实际资源接口扩准确独立目标）。P原17项跨owner增补验收保持，T独立资产页面入口不计P重复HTTP。

[历史资格及虚拟经济](LIFECYCLE.md#portfolio-backtest-lifecycle) · [实时早序及虚拟经济](LIFECYCLE.md#portfolio-shadow-lifecycle) · [原删除参与](LIFECYCLE.md#portfolio-simulation-delete) · [模拟真实查询](QUERY.md#simulation-history-query)。全部NOT_EXECUTED；原D类及P04联合验证保持。


R13-5现行主定义验收752项，PF-13新增4、PF-24新增6，功能及接口身份不变。实际退出见[数量条件](../portfolio/POSITION.md#tail-eligibility)和[非成交结算](../portfolio/ECONOMICS.md#tail-settlement)。
