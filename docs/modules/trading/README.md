# Trading｜功能与接口目录

> 原V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；R12变更已获Human验收HUMAN_PASS（见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)）；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。 新targetCapacity正整数最小1，旧值不静默改写。

<a id="functions"></a>

## 功能与HTTP/SSE目录

| 主定义 | 实际候选HTTP Method / URL 或内部/公开调用 | 主定义验收 |
| --- | --- | --- |
| [TR-01 原订单与成交身份归一](FACTS.md#tr-01) | 原order/fill复合身份归一 | 10（TR-01-T01～T10） |
| [TR-02 逐项费用与原事实修订](FACTS.md#tr-02) | 逐项fee及原事实修订 | 8（TR-02-T01～T08） |
| [TR-03 统一事实归并及经济待交](FACTS.md#tr-03) | T-MERGE/原经济待交 | 11（TR-03-T01～T11） |
| [TR-04 经济待交、应用回执及ACK恢复](FACTS.md#tr-04) | T-ECON/原ACK恢复 | 8（TR-04-T01～T08） |
| [TR-05 原意图、原请求及T-ACCEPT](EXECUTION.md#tr-05) | acceptOriginalRequest / readAcceptanceOutcome | 20（TR-05-T01～T20） |
| [TR-06 自动买入 LIMIT IOC 实际量价](EXECUTION.md#tr-06) | prepareAutoBuy / recheckFixedBuy | 18（TR-06-T01～T18） |
| [TR-07 自动退出 LIMIT GTC 实际量价及固定S](EXECUTION.md#tr-07) | prepareAutoExit / recheckFixedExit | 24（TR-07-T01～T24） |
| [TR-08 终生排他、唯一Claim/Permit及实际发送H](EXECUTION.md#tr-08) | executeOriginalOnce / claimOriginal / handoffOnce | 22（TR-08-T01～T22） |
| [TR-09 固定真实传输、结果分类及T-RECEIPT可靠交付](EXECUTION.md#tr-09) | prepareTransmission / receiveOriginalResult | 24（TR-09-T01～T24） |
| [TR-10 人工LIMIT GTC卖出、低价提醒及原责任竞争](EXECUTION.md#tr-10) | `POST /api/trading/runs/{purpose}/{businessRunId}/manual-exit/preview`；`POST /api/trading/runs/{purpose}/{businessRunId}/manual-exit` | 22（TR-10-T01～T22） |
| [TR-11 准确单张取消、PF-32原保护失效及共用N1](EXECUTION.md#tr-11) | `POST /api/trading/runs/{purpose}/{businessRunId}/orders/{orderRef}/cancel/preview`；`POST /api/trading/runs/{purpose}/{businessRunId}/orders/{orderRef}/cancel` | 26（TR-11-T01～T26） |
| [TR-12 原责任可靠关闭、确定未用释放及有界核查](EXECUTION.md#tr-12) | recoverOriginalOutcome / prepareResponsibilityClosure / closeOriginalResponsibility | 36（TR-12-T01～T36） |
| [TR-13 R05止损接管实际执行](EXECUTION.md#tr-13) | prepareTakeover / executeOriginalTakeover / recheckRegisteredTakeover | 32（TR-13-T01～T32） |
| [TR-14 共同模拟可靠建单](SIMULATION.md#tr-14) | TradingSimulationApi.acceptCandidate / readAcceptanceOutcome | 34（TR-14-T01～T34） |
| [TR-15 合法目标观察、限价代理与原观察责任](SIMULATION.md#tr-15) | observeTarget / readObservationOutcome | 32（TR-15-T01～T32） |
| [TR-16 固定模拟成交费用与原事实可靠经济交付](SIMULATION.md#tr-16) | 原模拟费用及可靠经济交付 | 34（TR-16-T01～T34） |
| [TR-17 共同顺序、可信检查点及原责任恢复](SIMULATION.md#tr-17) | readExecutionProgress / reconcileOriginal / closeExecutionForEnd | 44（TR-17-T01～T44） |
| [TR-18 REAL初始化准备、CREATE及原结果](LIFECYCLE.md#tr-18) | `POST /api/trading/real-cycles/evidence`；`POST /api/trading/real-cycles/create/preview`；`POST /api/trading/real-cycles/create`；`GET /api/trading/real-cycles/operations/{operationId}` | 20（TR-18-T01～T20） |
| [TR-19 独立首次START](LIFECYCLE.md#tr-19) | `POST /api/trading/real-cycles/{businessRunId}/start/preview`；`POST /api/trading/real-cycles/{businessRunId}/start` | 20（TR-19-T01～T20） |
| [TR-20 REAL结束进入及实际旧路径封闭](LIFECYCLE.md#tr-20) | `POST /api/trading/real-cycles/{businessRunId}/end/entry-preview`；`POST /api/trading/real-cycles/{businessRunId}/end/enter` | 25（TR-20-T01～T25） |
| [TR-21 有限核对及最终结束影响预览](LIFECYCLE.md#tr-21) | `POST /api/trading/real-cycles/{businessRunId}/end/final-preview` | 27（TR-21-T01～T27） |
| [TR-22 本人最终结束及可靠原子交接](LIFECYCLE.md#tr-22) | `POST /api/trading/real-cycles/{businessRunId}/end/finalize` | 24（TR-22-T01～T24） |
| [TR-23 E05遗留待办初始建立](LEGACY.md#tr-23) | prepareLegacyHandover / persistLegacyHandover | 24（TR-23-T01～T24） |
| [TR-24 遗留本人按需核对及独立遗留操作预览](LEGACY.md#tr-24) | `POST /api/trading/legacy-orders/{legacyId}/reconcile`；`POST /api/trading/legacy-orders/{legacyId}/resolution/preview`；`POST /api/trading/legacy-assets/{legacyAssetId}/action/preview` | 28（TR-24-T01～T28） |
| [TR-25 本人独立遗留操作确认及可靠闭包](LEGACY.md#tr-25) | `POST /api/trading/legacy-orders/{legacyId}/resolution`；`POST /api/trading/legacy-assets/{legacyAssetId}/action` | 42（TR-25-T01～T42） |
| [TR-26 本人旧REAL明细安全清理](LIFECYCLE.md#tr-26) | `POST /api/trading/real-cycles/{businessRunId}/cleanup/preview`；`POST /api/trading/real-cycles/{businessRunId}/cleanup` | 34（TR-26-T01～T34） |
| [TR-27 本人独立删除冻结摘要](LIFECYCLE.md#tr-27) | `POST /api/trading/real-cycles/{businessRunId}/summary/delete/preview`；`POST /api/trading/real-cycles/{businessRunId}/summary/delete` | 18（TR-27-T01～T18） |
| [TR-28 实际订单列表与详情](QUERY.md#tr-28) | `GET /api/trading/runs/{purpose}/{businessRunId}/orders`；`GET /api/trading/runs/{purpose}/{businessRunId}/orders/{orderRef}` | 18（TR-28-T01～T18） |
| [TR-29 原请求与真实执行阶段](QUERY.md#tr-29) | `GET /api/trading/runs/{purpose}/{businessRunId}/requests`；`GET /api/trading/runs/{purpose}/{businessRunId}/requests/{requestId}` | 18（TR-29-T01～T18） |
| [TR-30 实际Fill及逐项fee](QUERY.md#tr-30) | `GET /api/trading/runs/{purpose}/{businessRunId}/orders/{orderRef}/fills`；`GET /api/trading/runs/{purpose}/{businessRunId}/orders/{orderRef}/fills/{fillRef}` | 18（TR-30-T01～T18） |
| [TR-31 当前遗留订单及独立资产列表与详情](QUERY.md#tr-31) | `GET /api/trading/legacy-orders`；`GET /api/trading/legacy-orders/{legacyId}`；`GET /api/trading/legacy-assets`；`GET /api/trading/legacy-assets/{legacyAssetId}` | 26（TR-31-T01～T26） |
| [TR-32 Trading原本人操作结果](QUERY.md#tr-32) | `GET /api/trading/runs/{purpose}/{businessRunId}/operations/{operationId}` | 15（TR-32-T01～T15） |
| [TR-33 统一激活或更新的跨owner安全编排](ACCOUNT-BINDING.md#tr-33) | AC-13统一入口（不重复计HTTP） | 22（TR-33-T01～T22） |
| [TR-34 安全解绑](ACCOUNT-BINDING.md#tr-34) | `POST /api/trading/account-binding/detach/preview`；`POST /api/trading/account-binding/detach` | 22（TR-34-T01～T22） |
| [TR-36 灾后客观禁写的独立查询、预览、本人解除及原结果](EXECUTION.md#tr-36) | `GET /api/trading/disaster-protection`；`POST /api/trading/disaster-protection/release-preview`；`POST /api/trading/disaster-protection/release`；`GET /api/trading/disaster-protection/operations/{operationId}` | 40（TR-36-T01～T40） |
| [TR-37 Trading权威变化通知（SSE）](QUERY.md#tr-37) | `GET /api/trading/public/events`（SSE）；`GET /api/trading/runs/{purpose}/{businessRunId}/events`（SSE） | 21（TR-37-T01～T21） |

原同一路由用途复用不重复计数，HEAD/共同安全入口、外部交易所端点、内部算法不计。TR-10/11的共用HTTP表在EXECUTION原手工操作接缝，TR-18/19/20～22/26/27在原LIFECYCLE共用前缀；本目录展开真实原路径，不新增路由。Method/URL、字段、错误、准入、状态、事务及验收以各主定义为准。原当批历史计数/“后续”表述按最新实际主定义和[WORKFLOW](../../06-WORKFLOW.md#checkpoint)解释，不视作未编制，也不宣称实现。

<a id="java-api"></a>

## 公开Java合同

| 现有公开组 | 实际公开方法（完整签名见主定义） |
| --- | --- |
| [TradingSimulationApi](SIMULATION.md#simulation-api)（9） | `acceptCandidate`；`readAcceptanceOutcome`；`observeTarget`；`readObservationOutcome`；`readExecutionProgress`；`reconcileOriginal`；`closeExecutionForEnd`；`readSealedHistoryDeleteBasis`；`participateSealedHistoryDelete` |

后续同组扩展见[TR-15](SIMULATION.md#simulation-observation-api)、[TR-17](SIMULATION.md#simulation-orchestration-api)，不新增第二模拟执行模型。仅准确模拟合法后端调用，不开放真实出口或通用execute。T实际调用P/S/A/M原公开合同（见各自目录/原正文），不读取他方私表；A不反向调用T，P不反向依赖T/S。

<a id="common-contracts"></a>

## 共同边界

[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)为共同安全、资源、全序、未知、数据及待验的正式主定义；[联合导航](../../01-INDEX.md#joint-contract-navigation)仅定位实际owner。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类核真实symbol/scope。原可靠结果与当前事实、当前资格分离，接纳、Claim/Permit、真实发送H、受理、成交、归并、经济应用、ACK各自独立。确认绑定原身份/修订/真实影响，预览不预占/取证/写入，真实失败、未知、局部事实、合法删除及可信空分开。不从SSE/HTTP成功、当前同量订单、查无、ACK或显示舍入推许可或原操作结局。保P01/P02 HUMAN_PASS、全部R01～R10、原验收/NOTE和P04/P05/P06责任。

P06-F01实际接缝见[TR-04管理历史及初绑](FACTS.md#share-handoff)：原T持久交付/经济ACK与S初绑知识分开，T→P→S真实owner接续，原T公开组/方法保持；TR-06-T16原ID分支纠正。原独立审核REWORK_REQUIRED + INCOMPLETE保留，定点修订经独立复核获Human认可设计层闭合，覆盖收口完成，P06 HUMAN_PASS、V4整体设计HUMAN_PASS，见[正式验收记录](../../06-WORKFLOW.md#p06-v4-human-pass)；实际工程另行授权。

<a id="pages"></a>

## 固定交易对 Trading 页面及公共本人入口

| 区域 | 实际功能及页面行为 |
| --- | --- |
| 当前订单/历史 | TR-28准确运行/orderRef，OPEN_RESPONSIBILITY与RETAINED分列；分页、点读，取消分量按需。旧周期只按原scope。 |
| 原请求与执行阶段 | TR-29原requestId，分列Candidate、接纳、Claim/Permit/H、受理/可能已发、原事实及未清；未知无orderId不造伪订单，无浏览器自动接纳、发送、重领Claim入口。 |
| Fill及逐项fee | TR-30按真实orderRef/fillRef，费项分页；累计量非逐Fill、缺费非零，实际原币/历史价值、现金/完整经济独立；P实际应用通过真实原引用组合，不能以ACK或T读成功证明已结算。 |
| 人工卖出/准确单撤 | TR-10/11原只读预览及独立本人确认；低价提醒/准确范围量价与原修订，后端重核真实资格；不自动缩量、强制解除或批撤。提交未知查TR-32，接纳/登记可靠不等成交/已撤。 |
| CREATE/START/结束/清理 | TR-18～22/26/27在[Portfolio页面](../portfolio/README.md#pages)调用；T组织原事务，P周期/经济权威。END_ENTRY单向、原最终交接、独立明细/摘要安全清理及本人确认保持；旧scope不重定向。 |
| 遗留管理 | 公共首页TR-31独立遗留资产/订单各列表及详情。资产仅本人部分/全量合法LIMIT GTC卖出、整笔已核清资产归还，无独立核查。订单按真实状态撤单、未发送取消、按需核查及处理完成；ADJUST仅详情中有证条件及独立确认。TR-24/25复用原卖出/确认组件和TR-18结果；普通读取、预览不联网。真实执行沿原唯一N1，禁止自动卖撤归还、批量、专属轮询、旧周期复活。P独立资产/保护及经济为权威；T独立订单及事实为权威。 |
| 激活/更新及解绑 | Account公共页调用AC-13统一激活及TR-34解绑入口，T编排A/T/P必要真实影响及保护，A唯一原回执；停用由A直接承接。不借此改经济/控制。 |
| 自身真实事实及实际资产依赖 | 只处理真实QSP原订单/Fill/fee及必要实际外单占用/STP/未知；普通外部历史不入投资账，不设归属候选或人工变化确认。实际合法交易意图才按需要取证并独立核实际资源；详见[实际取证](EXECUTION.md#real-evidence-orchestration)。 |
| 灾后独立保护 | 公共首页TR-36真实安装/数据身份、原因/证据、独立预览与本人确认、原结果；必要真实旧路径封闭、原不可复用及安全连续性/实际发布证据缺失继续禁写。解除准确原因不恢复运行/NAV或自动发撤；固定窗口只显示准确scope的原真实限制，进入首页看公共原因。 |

<a id="operation-routing"></a>

### 原本人操作结果导航（不是新接口）

| 原域 | 权威入口及定位 |
| --- | --- |
| REAL准备、周期、清理 | TR-18 GET /api/trading/real-cycles/operations/{operationId}，accountRef、symbol及实际原businessRunId；CREATE未知可无原run。 |
| 遗留本人操作 | 同TR-18路由，operationDomain=LEGACY，accountRef/symbol及legacyId或legacyAssetId按原实际目标恰一；原scope仅实际来源值，不取当前run。原reconcile/ADJUST/COMPLETE、CANCEL_ORDER/CANCEL_UNSENT、实际资产PREPARE_EVIDENCE/SELL/RETURN分别按原键核查。 |
| MANUAL_EXIT/MANUAL_CANCEL | TR-32 GET /api/trading/runs/{purpose}/{businessRunId}/operations/{operationId}；kind及原目标，MANUAL_CANCEL另核原orderRef。 |
| DISASTER_RELEASE | TR-36原独立结果，准确原protectionRef/revision、原installationRef/dataRef及适用账户。 |
| 激活/更新、停用及解绑 | AC-12 GET /api/account/security/operations/{operationId}，原kind/实际原目标，A原同库回执。 |
| 资金/策略 | 原PF-49及ST-08/24按准确域；不以T结果替原owner。 |

保原operationId/目标及真实未知；有限原结果观察与普通5s展示、SSE、刷新分离，不扫描全回执、不换键盲提交。TR-37按实际可见需求订阅：固定窗口不收全安装流/其他币种业务，不调用全安装灾后列表；公共首页分别核账户/遗留/灾后实际范围。关闭页面只释放展示，真实事实、控制、保护及交易不依赖通知。所有读取复用[PF-51共同接缝](../portfolio/QUERY.md#p03-stream-seam)，一GET在途、实际预算及退避，旧响应/缺口保真实未核，不把不同owner读拼为原子事实。

<a id="verification"></a>

## 验收与联合导航

| 功能正文 | 功能 | 主定义验收 |
| --- | --- | --- |
| [ACCOUNT-BINDING](ACCOUNT-BINDING.md) | 2 | 44 |
| [EXECUTION](EXECUTION.md) | 10 | 264 |
| [FACTS](FACTS.md) | 4 | 37 |
| [LEGACY](LEGACY.md) | 3 | 90 |
| [LIFECYCLE](LIFECYCLE.md) | 7 | 168 |
| [QUERY](QUERY.md) | 6 | 116 |
| [SIMULATION](SIMULATION.md) | 4 | 140 |
| 合计 | 36 | 859 |

R13-2退出TR-35的24项E03业务验收，实际适用原安全责任按[处置映射](../../04-DEVELOPMENT.md#r13-2-acceptance-disposition)承接。真实N1唯一出口、原T-MERGE/T-ECON/ACK、原经济作用、R05接管、E05遗留、原未知和清理，以及P04模拟编排/终止/恢复仍按原合同待验。见[P03联合收口](../account/README.md#joint-closure)、[V/X联合索引](../account/README.md#vx-coverage)、[开放NOTE](../account/README.md#joint-notes)。全部工程NOT_EXECUTED。

<a id="p04-integration"></a>
## P04联合增补

R13-2候选36功能、841项主定义验收、38HTTP含2SSE及原公开组/方法保持；TradingSimulationApi原七方法增两个删除参与方法（九方法），无新组/HTTP/SSE。TR-BT 4、TR-SH 5、TR-QUERY-BT 2、TR-QUERY-SH 2、TR-DELETE 4，共17项跨owner增补验收，单列。

R13-4固定基线36功能、859项主定义验收、42HTTP含2SSE；不新增Trading公开Java组/方法。两资产GET及两资产POST在TR-24/25/31，原订单resolution扩展准确撤单/本地取消，原结果/通知复用；原17项跨owner增补验收保持。

[BT实际模拟资格](SIMULATION.md#trading-backtest-execution) · [SH实际模拟资格](SIMULATION.md#trading-shadow-execution) · [原删除参与](SIMULATION.md#trading-simulation-delete) · [实际模拟查询](QUERY.md#simulation-history-query)。真实模型、原事实/经济、旧路径与全部原D类保持，全部NOT_EXECUTED。


R13-5现行主定义验收867项，TR-16及TR-25各新增4，功能及接口身份不变。实际退出见[数量条件](../portfolio/POSITION.md#tail-eligibility)和[非成交结算](../portfolio/ECONOMICS.md#tail-settlement)。
