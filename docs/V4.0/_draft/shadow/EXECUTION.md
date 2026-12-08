# Shadow / EXECUTION — 实时编排、原控制接线、恢复及结束

> P04-3 DOCS_ONLY 候选；父基线6d725b482b9c2976f965de9910a48bde0bca3f32，全部工程NOT_EXECUTED。[CYCLE](CYCLE.md#cycle-contract) / [RESULT](RESULT.md#functions) / [WORKFLOW](../../06-WORKFLOW.md#checkpoint)。P01/P02/P03原HUMAN_PASS及Backtest四份候选保持。以下正式接缝仅完整待合入候选，未实施；不恢复V3双资格、STOP、全量普通判断留存或跨币种管理。

<a id="functions"></a>
## 功能目录

HTTP前缀 /api/shadow/{symbol}；后台推进/恢复无浏览器触发入口。

| 功能 | 入口 |
| --- | --- |
| [SH-08 合法实时需求与共享有界调度](#sh-08) | 内部 prepareCycleInputs / dispatchCycle |
| [SH-09 实时旧单观察、首次固定与正式轮](#sh-09) | 内部 processLiveBoundary / evaluateOriginal |
| [SH-10 控制、应用、资金及人工实际接线](#sh-10) | 复用原ST/PF/TR接口 |
| [SH-11 重启三许可及原未知接续](#sh-11) | 内部 reconcileCycle / recoverOriginal；本人ST-21/22 |
| [SH-12 正常/异常结束预览及确认](#sh-12) | POST /cycles/{runId}/end/preview；POST /cycles/{runId}/end |
| [SH-13 全未结收尾、固定终态及资格释放](#sh-13) | 内部 drainOriginal / finalizeOriginal |

<a id="shadow-order"></a>
### 共用真实资源顺序与权威

每周期独立scope=(SHADOW,businessRunId)，symbol准确。生命周期/活动资格唯一归Shadow；S原控制/应用/轮权威，P原经济权威，T原事实权威，M原输入权威。P/S下游只保存可靠同事务产生的必要固定条件引用、实际阶段/执行保护，不自行领取/释放活动资格、不复制Shadow可独立推进的状态机。普通控制/资金/交易命令走原owner，不由Shadow代理写。全路径拒真实账户/凭据/私有API、真实发撤、REAL门及N1 Claim/Permit/发送H；无公共BNB/真实费率/E05。遵[CYCLE共同合同](CYCLE.md#common)、[SYSTEM原全序](../../02-SYSTEM.md#coordination)。

```text
original operation / round / exact original fact exclusion
 -> (only Shadow lifecycle owner needs it) stable symbol active head / cycle
 -> P-owned early Shadow scope guard (one exact stable scope)
 -> S scope/control (when action requires it)
 -> T original request / order / fact resources
 -> P capital / economic / impact resources
 -> actual logicalBuy/share/application/flow and S source etc. in stable order
```

P早序guard与P资本锁分开：使用普通PG事务级稳定键排他（或实际可证等价的既有稳定行锁），同一准确purpose/run身份在所有原S/P/T/Shadow实际写入口共享，空键初始化亦可锁；不以hash/锁持有声明证明业务身份，碰撞只可额外串行，不能跨scope授许可。P的直接HTTP/独立经济写可不取无关S/T资源，仍先取同一P早序guard；S/T不得先持S/T/末端资源再补P早序。Shadow活动头只由本owner在外层生命周期事务中更改，下游不得反向取该头或读取其私表。源-only锁仍末端且不反向取运行前序。真实等候/外部IO/长计算/分页/用户确认门外，原排他后新RC读真实头及完整必要集合；变化退出重取。M短发布保护仅在已取必要scope保护时短读/比较实际不可变头，不持M锁等DB/调用下游。非REAL调用不取REAL门；M自己发布共享REAL值仍履行原REAL保护。所有实际新写、迟到回调/发布、原事实/ACK及控制/恢复路径纳入本顺序及实际门内复核；DB/保护发布不可靠时保真实可能影响，不以异步通知、缓存或旧正常头授新资格。

<a id="sh-08"></a>
## SH-08 合法实时需求与共享有界调度

Shadow仅在原可靠CREATE后为准确周期明确登记/准备公开需求；M仍唯一维护公开工作、兼容流、来源预算/质量。沿[MK-10](../../modules/market/SOURCE.md#demand-contract)、[MK-16](../../modules/market/INPUT.md#freeze)、[MK-18/22](../../modules/market/PRICE.md#mk-18)。实际需求={稳定consumerId/scope/symbol、use、适用字段/能力、合法allowedFrom、实际可知边界、sourcePolicy及revision、LIVE或明确当前基础补证、continuous仅实际实时需求true}。从S原当前应用/旧绑定及实际合法必要对象、T原旧单责任、P实际估值及风险需求组织；不因页面打开创建业务需求或加载全部曾用交易对。待START可准备必要基础输入但不推进正式轮、H、观察/交易；已START根据实际控制、订单/经济及风险独立维护必要需求。无接续对象从Asia/Shanghai业务日当日起；有真实仍需接续对象按最早真实必要日期；已结束或仅锁定对象不独立扩大范围。不额外N根预热、不为样本不足挪起点；历史补证仅未来合法当前基础及原已成事实核查，不能作为旧实际成交/轮/H。实时1s及15m/形成值、合法价格证据按原M合同；共享同symbol不可变兼容输入，不共享scope授权/状态、需求游标或真实价格用途。

实际执行沿LAB-08：程序级普通共享有界执行器、每scope一个固定网格游标/至多一个未处理合并唤醒，事实/控制/风险及实时必要工作优先，限制后台实际worker/连接/队列占用，不在worker长期等资源、不为每币种/每秒/每轮建线程或持久job。原scope不同可并行门外工作，同scope不重叠原正式轮及实际未封闭路径；原合法旧单观察及既成经济独立于正式轮派发（通过原共享资源短门核真实先后），不由每个tick额外evaluate。PAUSED不发正式轮、仍维持实际旧单/NAV/合法事实需求；运行双关仍合法正式观察/H。待START、自动恢复门、原未决及结束禁止新正式轮；普通源暂不可用依真实范围限制，不把一symbol故障一概冻结其它运行。

派发时用ST-46准确A+nI、current窗口、实际时钟和原可信/封闭边界，真正worker开始才确定实际evaluationAt；保下一合法点/已错过范围，不能只floor(now)恢复曾错过点。到下一点时旧轮未可靠封闭则该点错过，退出实际旧责任后从下一新合法点继续，即使原错过点当前窗口仍在也不补做。正常迟醒但未实际错过且仍合法可首次准入当前点，不倒填时刻。候选最迟下一计划点前有效，相等即到期；旧回执不延长期限。实际资源不足如实记必要缺口/未决，不降精度、不跳应先处理已成事实；后台回测等待/降速而非跳秒。有限预算/实验worker数非产品容量承诺。普通程序退出封推进但不结束周期/自动撤单；SH-13可靠结束后释放本scope自有业务需求/固定临时引用，保其他消费者；原释放未知核原引用，不借release成功证明终态。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-08-T01 | 多symbol、同symbol REAL/Shadow共享兼容行情 | 正确各需求/预算/起点及独立状态，真实私有/REAL门0。 |
| SH-08-T02 | 待START、暂停、双关、重启门及已结束 | 真实适用需求，独立旧单/NAV，禁止非法新轮/旧路径。 |
| SH-08-T03 | 新周期样本不足/非整桶、历史补证 | 合法起点不扩，不预热/补离线成交或H。 |
| SH-08-T04 | 固定网格正常迟醒、前轮跨下点、资源竞争 | 原窗口/错过边界准确，共享有界，BT不跳历史。 |
| SH-08-T05 | 关页/源短断/释放未知 | 保已授权业务及原责任，自有临时资源释放不影响他者。 |

---

<a id="sh-09"></a>
## SH-09 实时旧单观察、首次固定与正式轮

### 实际时钟与观察保护

TR-14～17为唯一模拟模型：[合法观察](../../modules/trading/SIMULATION.md#tr-15)、[实时栅栏](../../modules/trading/SIMULATION.md#simulation-live-fence)、[控制/取消顺序](../../modules/trading/SIMULATION.md#simulation-control-order)。仅合法已知完整1s新成交close作提交参考；买LIMIT IOC唯一首目标、卖LIMIT GTC后续合法完整秒、close代理判价（BUY close≤限价，SELL close≥限价）、原限价记账、全成或零成；买费扣基础资产、卖费扣USDT，固定实际费率/费用单位及原量化，零费须有证。不用盘口/滑点/部分流动性，不以历史最终15m、承接旧close、未完成目标或当前墙钟代实际值。真实完整零成交与无价/缺行/冲突分别表达，独立完整零量证据成立时NO_TRADE而不是造价。原建单时点及首目标不可改，IOC错过/受限不换目标，GTC只未来合法秒。建单/观察的真实业务时点取原实际受保护本地事件时点，不填目标结束时刻、源时间、ACK或当前显示时刻（LAB-09实际夹具18.180≠18.000）。

实际源事件、目标结束、receivedAt、核验发布(inputEpoch,acceptedSeq)、处理/控制顺序、正式首次固定F、COMMIT及ACK独立。实际F=本轮首次合法MK-16 freeze/MK-18 readPrice截取（非准备/计划点/墙钟）；同轮后续只读同一F的实际版本，不能移动F补前序。已到达且受F或实际控制/处理边界封闭的过去不可再插入；未完成目标不提前封其未来合法处理。真实同业务边界无法分先后且旧观察本来合法，旧观察在控制/取消前；已证取消在先则不撮合，先可靠Fill照存，无法证明同边界/原事务结局则待核，不按价格择序。

| 实际可靠栅栏（复用原S/T头及原事实） | 最小依据 |
| --- | --- |
| S runtime realtime_fence / closed_boundary / trusted_progress / pending_round | scope/symbol/epoch、原控制/应用及计划、实际固定F或控制/处理/断连/封闭边界、原真实覆盖及缺口/可能范围、原RoundKey/operation、实际发布序及可靠修订；可证真实未决，不以最大序/最后成功轮覆盖。 |
| T sim order / observation / coverage | 准确原目标、旧单全集及稳定实际顺序（同scope既有可靠建单/原业务来源序，随机ID不证明业务先后）、原观察及结果/缺口、真实原可知/处理/控制证据、原根/费用/经济与ACK；按原实际需要有界范围压缩，不造逐秒空任务。 |
| P资本/影响/原经济回执 | 独立原经济、真实已应用分量及必要前序/风险、P窄生命周期/实际执行代次；已应用与运输ACK独立。 |

### 实际首次固定及故障窗口

轻量实现以S原运行头和一次实际F短事务保护，不另建时序服务或永久PREPARED账。实际需要在F之前为原可能固定窗口保一个可恢复的原引用（可复用同一runtime未完字段；不是每轮历史记录/正式成功效果）；已可靠原控制/处理证据充分覆盖的情形可等价复用，不重复保存。必须覆盖“F已实际捕获、可靠栅栏未写或COMMIT未知”窗口：

1. 在实际正常准入前门外按S/T/P真实必要集合和M诊断发布头（下方M候选）准备原合法旧目标及全部真实前序。按原T observeTarget/reconcileOriginal及PF原根应用/必要ACK先处理，T自己确定实际旧单全集，调用者不挑单；合法旧目标及其可靠结果有证，必要经济已应用且准确未完运输可核。冻结普通观察输入不是正式F，标实际用途；M取不到真实值则原未知/缺口，不能造普通零成。正式前序未齐不报成功。
2. 在原operation/RoundKey排他、P早序及S实际scope门内核当前真实允许正式轮、原窗口/代次/控制及原前序，可靠登记同一实际待固定引用：原RoundKey/epoch/计划、真实准入位置、最近已证处理/封闭边界、实际诊断发布头和可能受影响的原目标范围/确定范围的原依据。只保当前必要未完引用，不造普通轮行/结果；未知须原键核查，未证不捕获F。若使用等价已可靠边界，必须能够定位真实可能原键及范围；仅内存占位不够。单次新固定尝试在原门内串行，旧未决不能被后轮覆盖。
3. 实际固定短事务取相同早序guard/S门及真实必要T/P前序保护，核原待固定引用、实际前序和成员/头，通过S实际recordShadowFence(RECORD_FIXATION)在同一事务内调用S自身合法需求的原freeze窄CUTOFF_ONLY分支（M候选），在同一次M实际发布短保护内比较真实预期相关头/覆盖并捕获实际F及受保护不可变引用；F由M实际返回而非Shadow任意传值。M不能反向调用S/T/P或持锁等数据库。若有新实际旧目标/影响且在F前已发现，退出且未捕获F；先在相同原键及P/S实际保护下以RECONCILE_FIXATION核该次捕获确证无F且旧尝试实际封闭、可靠解除该未固定窗口的限制（只封旧尝试，不冒称原轮成功/最终封闭），再合法处理新前序。否则保持待核。原点未实际错过、原计划窗口仍合法才按同RoundKey再准备，不因真实新尝试另立业务轮。若实际已经捕获F才发现前序/时钟/完整性不齐，可靠记真实F及过去范围/未决、禁止本轮冒称成功，不移F；有证已成事实依原根保全，尚未处理目标仅依其原实际可知/封闭许可核查，不补原已封闭过去或回填本轮。F实际时间及截至它的已完成/已发布目标全集、T实际处理范围和P经济依据须可证合取，不以相等时间戳/单一max序证明。未完成目标不封未来。S在实际短事务内以recordShadowFence登记原F、准确已封过去/实际未知范围及真实原前序，可靠后才允许释放门外正式计算；不写普通成功轮。固定引用的必要实际值/证明仍可读，实际截取后行情更正不能回填。
4. 若F捕获后进程退出、栅栏可靠登记失败/未知或实际原范围丢失，原待固定引用及原可能范围继续约束所有相关T/S新动作（当前捕获窗口未完成时禁止新原观察/接纳，已成事实的独立原合法交付不丢）；新RC先核原真实记录、旧事务/实际旧执行者及迟到路径。能证F则按原F保护；不能证实际F/是否发生则保真实未知及保守可能范围，不猜具体F或补过往，须可靠封旧路径、保存实际缺口/原未解后仅未来合法新点/秒继续。未能缩小可能影响时保实际相关保护，未知不放依赖动作；不以清空pending或新epoch当证明。未发生正式固定且原尝试确证无效果也不能回放已错过的实时计划点；普通合法前序仍按真实合法未封边界执行。此最小待固定保护与ST-49整轮提交不同，不把两者强行一个长事务，不增加永久轮attempt。
5. F可靠、实际前序及当前性可证后，Shadow调用原StrategyEvaluationApi.evaluate(RoundTrigger)，附实际shadowContext={原P资格revision/epoch、准确原RoundKey及S固定栅栏revision、原实际F和S固定引用的真实身份、实际原T/P前序引用}，由S自身核已可靠登记的原F和自有实际需求/固定版本（不是新捕获或客户端指定值），门外按原同一F读取/固定实际必要Market内容和P原完整对象/轮初资金及可信S前态，复用ST-47/48唯一算法；原合法NAV观察沿PF-17实际节奏/经济边界准备，在正式固定所依赖的经济边界前或实际本轮合法固定证据上依原PF合同可靠处理，不能用固定后新回款增加本轮本金。统一evaluate最终ST-49短事务锁核真实P/S/T门及原F、控制/计划/应用/状态/依赖、真实窗口，实际完整原子集合才COMMITTED；失败/过期/无关键记录不撤销既成F。仅可靠候选及适用原业务顺序后续T acceptCandidate（含原TR-13止损接管；接管核清后只在新合法轮再判新止损），每轮至多一个新BUY，固定旧份额集合；可靠前序、原H01/H02/J04及R09保持，不把新成交/回款加入同轮循环。原成功轮后序未完只查原Candidate/原订单/经济，不再次evaluate。原完整关键事实/实际依据和可信头保留，R07普通完整判断不长期存；打印仅合法需求及可靠结果之后，不能参与栅栏。
6. PAUSED没有正式F，不造空轮/固定500ms等待；原合法在线观察按实际处理/控制栅栏继续，可在计划点之后合法观察真正尚未封闭的目标。真实控制/断连/恢复/处理形成的边界以原真实事实及必要可靠写保全；连续范围压缩仅实际完整原覆盖/缺口、每订单必要原结果与永久封闭可证。观察本身可推进经济/NAV及原firstFill等，非正式轮/H/指标/机会额外推进。S/P/T不以打印、数据通知、线程空闲或源时间代实际许可。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-09-T01 | 目标[16,17)，17.150已接收核验发布且合法先处理，F17.200 | 先合法观察/经济再正式固定，不回填后序。 |
| SH-09-T02 | 17.150收到17.210核验；或17.250收到 | F后不补原过去，IOC原目标受限/GTC未来；接收早不等可知。 |
| SH-09-T03 | F16.800目标未完；PAUSED无F且17.250合法收到 | 前者不提前封未来，后者按实际处理边界而非虚构计划F。 |
| SH-09-T04 | 预读后实际发布头变化/旧前序未齐 | F前退出处理；实际F已成则保原边界和未解，不移F伪成功。 |
| SH-09-T05 | F捕获前后进程故障/登记COMMIT未知/正式计算失败 | 原可能范围与真实F防复活，未知保保护，不靠空pending。 |
| SH-09-T06 | 同边界观察/取消先后、未完成或时序不明 | 真先后/合法平局规则，既成Fill不撤；无证不择有利价。 |
| SH-09-T07 | 固定模型不同、零成交无价/缺行、未来秒 | 原精确模型/费用，真实零成与缺证区分，不补价/目标。 |
| SH-09-T08 | 旧回款固定前后、多个原Candidate/接管 | 真实轮初资金、唯一正式轮/候选后序，不重H或循环新单。 |
| SH-09-T09 | 旧worker换epoch/关方向/应用/结束竞争 | 真实最终门内核原资格及实际时序，不用旧快照或通知授权。 |
| SH-09-T10 | 普通HOLD/UNKNOWN、实际普通历史淘汰、打印关闭 | 必要栅栏/关键事实真实保留，普通不长期存、不因打印影响执行。 |
| SH-09-T11 | F前新前序及原窗口解除未知；S/T/P不同需求的固定页 | 仅确证无F及原尝试封闭才释该窗口，实际S自有F与各消费者独立合法引用，禁止越权或新捕获。 |

---

<a id="sh-10"></a>
## SH-10 原控制、应用、资金及人工操作的实际编排接线

Shadow页面的独立功能是按准确周期组织原owner已有能力，不增加重复命令、第二控制/资金/应用状态或通用“全部操作”接口。[ST-20/22/23](../../modules/strategy/CONTROL.md#control-transaction)、[ST-12/13](../../modules/strategy/APPLICATION.md#application-basis)、[PF-09](../../modules/portfolio/CAPITAL.md#pf-09)、[PF-11/16](../../modules/portfolio/POSITION.md#pf-11)、[PF-19](../../modules/portfolio/RISK.md#pf-19)、[TR-10/11](../../modules/trading/EXECUTION.md#tr-10)各自主定义；页面输入/输出沿原DTO，准确scope/symbol/原对象及原预期修订，使用各自原回执查询，Shadow不代审批。

| 实际动作 | 本用途真实准入及效果 |
| --- | --- |
| 暂停/恢复/方向 | STARTED时ST-20/21/22/23；待START仅原合法方向设置（PAUSED内部值不显示已启动暂停）；主RUNNING且双关仍合法正式观察/H，PAUSED不新轮/H。关买/卖仅相应新自动动作失效，不取消已合法旧单，不清独立风险/未知。恢复独立本人确认、真实无未完轮及原保护，保原anchor/interval、方向及其他限制。 |
| 应用/旧份额 | 待START原合法初始应用或STARTED先PAUSED且原轮实际NO_PENDING_PROVEN；ST-11实际P成员页、ST-12/13本人明确选源及全部选中旧份额，ST-17锁核源及原配置。原买入快照终身固定、未选旧份额保卖出快照/H/计划、已建原订单不撤改；相关买/卖/占用/费用/归属未核份额不可改绑，选中任一不合格整体拒；NO_CHANGE不造快照。实际新应用/改绑按原J04兼容、R05/09及原状态，不自动恢复。 |
| 虚拟资金 | PF-09仅已START未结束，独立本人预览确认，P实际同一scope guard及资本原事务。ADD_PRINCIPAL仅本场Human模拟流入；REDUCE_PRINCIPAL或REDUCE_RETAINED_PROFIT仅真实合法对应类别已结算未占用、未核负担之外现金。不读A/公共来源，不强卖/撤单或换类别，不继承旧周期。 |
| 未来B/容量 | PF-11仅STARTED，初始值及旧原B/订单不改，B>0/target≥1；降低容量可小于现占用，仅限制未来新买，不强平/释放。纯配置自身证据充分可独立保存，不借其清NAV/风险/恢复门；未START需结束重建。 |
| 人工锁/风险恢复 | PF-16/19准确已START活动周期、独立原本人确认/必要经济及原原因；锁不冻结合法经济/NAV，相关H/自动退出按原规则；回撤恢复须DD<原阈值及实际原前提，不能借ST恢复或增资清锁。 |
| 人工卖/单撤 | TR-10/11原已START准确自身份额/订单，PAUSED/关方向/自动恢复门既不授也不单独否定独立本人许可；可证合法部分/全部LIMIT GTC卖、允许亏损但不负净回款/超卖，固定量价/费用/尾量/原占用仍核，单张合法取消按实际原余量，既成Fill保留。不提供人工买、批撤、改价/自动重挂或真实单。低价提示用合法模拟参考，原TR-A05提醒例外不豁免模型必需输入。 |

资金流精确沿PF-17/18：原流前可信v>0，F有符号，U'=U+F/v，E'=E+F，合法流不改v/H_nav；实际独立原经济变化先于原流锚；非正/缺证拒普通流，合法全清零规模只按实际原正锚接续，不重置1。例X=1000、交易亏100、E=900、U=1000、v=.9，增F=500，E'=1400、U'=1000+500/.9、v'=.9；交易亏100不改。已占用资金和真实未反映负担按PF-10原并集，不二次扣、无预期回款或虚拟BNB；调资与新接纳不能消费同一旧可用本金。真实P资金/NAV/原AUTHORIZATION_FLOW/已应用分量/回执同事务，影响头可靠先行；P直接写只通过P自有真实早序保护与实际资本/影响及M合法证据，不反查S/T/Shadow。S控制/应用及T新/旧动作同一P早序guard，真实必要变化当场限制旧依赖，不等SSE。实际控制/应用/调资/结束与观察按真实原先后，原已成经济独立保留。无旧快照/旧Candidate复活、无自动解除风险/恢复、无新策略轮因资金或切版触发。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-10-T01 | 双关/暂停/恢复，旧有效单及独立人工 | R03实际语义、旧责任照存，不恢复STOP或自动撤。 |
| SH-10-T02 | 待启动改方向/应用、试调资/B/容量或人工 | 仅原允许的待START动作，不授START；固定初始化条件不改。 |
| SH-10-T03 | 多快照、选中旧份额未清、源改删、NO_CHANGE | 原真实同集与H/绑定保护，未选不改，不造空快照/自动恢复。 |
| SH-10-T04 | X1000亏100增500，原NAV/回撤及非正/零锚 | E1400、v.9、亏损不变；缺锚拒、不重设高点/风险。 |
| SH-10-T05 | 减资与预占并发、容量4降3、未来B变化 | 同原资源一次消费，原订单/旧B/占用保持，不强平。 |
| SH-10-T06 | 人工部分卖/单撤vs旧单/自动接管，提醒缺证 | 原合法明确量价/单张、实际经济竞争，不能缩量、重发或借提醒越模型。 |
| SH-10-T07 | P直接HTTP与END/START及旧回调竞争 | 真实同P早序门，结束先封新写，未知不靠显示/通知授许可。 |

---

<a id="sh-11"></a>
## SH-11 重启三许可、短断连及原未知

正常退出保原周期/控制/方向/资金/快照/订单/应用及活动资格，不自动结束或撤单。全程序重启从真实未结束周期及原未完操作有界核查，先实际关闭旧执行者/事务/迟到路径、核原scope/固定条件/真实S前态、原T订单/观察/费用/取消及P已应用范围、原可信栅栏/市场发布epoch及可能缺口。确证旧路径封闭及必要原身份后，在Shadow原slot不变、P早序/S门及必要T/P资源同一短事务更新真实执行代次、P窄保护、S恢复门及必要实际关闭范围、原回执；保原mainControl/方向/计划/应用，旧未接纳Candidate和原未完成自动止损触发失去新资格，不能用保留的历史触发/打印复活。待START仍待START，原结束意图优先原收尾；无已START的周期不能借重启建立新交易。原保护提交未知保持相关限制；实际新代次不是新业务根/新时间，不因DB空pending或线程停止推断原无效果。

| 独立许可 | 实际条件 |
| --- | --- |
| 新自动正式轮/新自动建单 | 每准确已START周期本人经ST-21/22确认真实原恢复条件；保原方向及独立风险/客观限制，从原固定网格下一合法新点继续，不补停机、暂停、待核旧轮/H/止损。原PAUSED只有本人明确恢复才转RUNNING。 |
| 已可靠有效旧单观察 | 对应原单/事实/经济/原观察及实际新接收、核验发布/控制栅栏已核，可按真实新代次仅观察重启后合法新秒，不等待新自动确认。IOC原目标错过准确受限/原责任关闭，不换秒；GTC未来合法秒。 |
| 人工卖出/单张取消 | 仅对应准确对象/实际经济/原独立本人权限可证时由TR-10/11新预览确认，不解除自动恢复门或其他对象限制。 |

原短断连（同程序且实际原路径/控制可信）恢复合法当前输入不每次Human审批；真实断连/错过/封闭范围保实际缺口，不补离线成交、轮、H、峰值、止损或伪造连续状态；后续合法行情只用于新动作，独立已成事实照存。不能用source reconnect/GET/session重配自动解除原全程序恢复门。各许可实际范围由T/S/P分别真实核定；未知对象保护，已证无关路径不误伤。

原建单/观察/应用/ACK/轮/取消/终止未知优先原实际键：readAcceptanceOutcome、readObservationOutcome、readExecutionProgress、reconcileOriginal、PF-03 readEconomicReceipt及ST-51 readOutcome，查可靠整组效果而非最大游标。已成T-MERGE不重撮合，已成P经济只续必要ACK，原可靠轮不重算H或生成第二候选，旧未知不得补普通无动作成功。原同排他等待旧事务、新READ COMMITTED、真实全部迟到路径封闭；查无/404/心跳/interrupt/租约/换epoch不足。S原固定待核窗口沿SH-09实际保护；未知保护写本身同样核原键。冷启动无证范围保守限制，避免长等全程序门；不另建恢复服务或让GET触发核查写。事故损坏/原版本不兼容时不以最新源/规则或新run修旧账，不能正常恢复/取消者才SH-12异常条件；实际真实运行状态和原业务效果分开。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-11-T01 | 原RUNNING/PAUSED/待START重启 | 保原状态/方向/资格；新自动等待本人，待START不自启。 |
| SH-11-T02 | 旧GTC合法新秒，原IOC错过；自动门未解除 | 独立旧单可证观察，IOC不换目标，无补过去。 |
| SH-11-T03 | 已核人工对象及另一个未核对象 | 独立本人确认，不解除自动/他对象保护。 |
| SH-11-T04 | 短断连vs全程序重启、旧候选/H02 | 真实新合法点，已失效旧许可不复活、不补轮/H/峰。 |
| SH-11-T05 | T-ACCEPT/T-MERGE/T-ECON/ACK/原轮未知 | 复用原键/原效果，仅续合法未完，不二次成交/资金。 |
| SH-11-T06 | 换代或保护提交未知、原END已登记 | 真实封旧路径及原集合；原END优先，不以新epoch掩盖未知。 |

---

<a id="sh-12"></a>
## SH-12 正常/异常结束预览及确认

**POST /cycles/{runId}/end/preview → ShadowEndPreview；POST /cycles/{runId}/end → OperationView + ShadowEndReceipt**。统一入口，两种准确本人意图 NORMAL / ABNORMAL，不另建批量/全局结束、REAL资产交接、恢复重试或清理入口。请求mode、expectedCycleRevision/qualificationRevision、原正常结束operationRef?（ABNORMAL存在T1时必带）、实际原预览依据；确认另operationId及本人明确确认。正常一次准确影响确认，不增第二确认；收尾及最终固定为同一原结束责任。预览只读已存实际事实及必要范围，不主动撮合/撤单、补账/封口、外部取数或持锁等待用户。

| 预览对象 | 必须表达 |
| --- | --- |
| 共用 | 精确symbol/scope/原资格及生命周期、原初始化/START/控制、当前实际订单/请求/资产/经济/预占/未决的必要完整影响（大集合以实际可核完整引用及有界摘要；未知不填0）、原拟关闭及保留责任、实际已知/未知原因、本人确认依据及有效条件。 |
| NORMAL待START | 原初始化与可能迟到START，实际无订单需证，不造取消；结束仅保初始实际结果及独立必要依据。 |
| NORMAL已START | 封全部新自动/人工及其他新依赖写、可靠收尾全部未结模拟请求/订单（含自动及人工）、原已成事实/费用/应用；不强平、固定剩余资产/成本/合法估值或未知；无REAL交还/E05。显示实际已知影响，非预览时刻提前固定最终截止。 |
| ABNORMAL | 仅受损/必要事实未核且不能正常恢复/结束；原T1实际结果/停止及可证永久封闭条件、完整真实已知未知影响正文、原准确自有资格、不可复活、经济仍未核及不完整结果；明确要求本人接受此准确不完整影响。 |

正常确认锁核原operation、symbol活动头/原cycle及P早序/S门、必要T/P原真实影响及预期修订；同一scope/正常意图实际变化不以每个无关行情刷新要求重新确认，但原重要范围、原新增实际风险/订单责任、模式/生命周期或本人理解的影响发生实质变化须重预览，不扩大授权。正常确认同一可靠事务登记原END_NORMAL及实际原截止/控制边界、cycle=ENDING、P窄生命周期禁止新资金/设置/风险/锁写、S关闭新轮/接纳/应用/控制/恢复/人工新请求及相应实际栅栏，T所有实际新自动/人工入口通过该共享门立即受限。合法旧观察与控制的实际顺序依SH-09：已成事实照存，原明确同边界且本来合法的旧观察可先处理；不再准入新秒。保实际截止事实及可知边界，合法截止估值证据（有证才存，缺证明确）独立于后来收尾/ACK墙钟。若原F/前序未清不能假称全部已核；先可靠保护，原必要未知保持。实际S/P早序门及T最终核查不等待异步通知。可靠意图PENDING≠正常终态；未知保实际可能影响/资格，原同键核查，不重新确认同一已成原意图、不换键或取消保护。

异常四条件必须同时成立：①旧执行者及原事务可靠停止；②全部推进/恢复/观察/撮合/经济交付/ACK/控制回调/迟到写及发布永久封闭；③完整实际已知/未知影响正文可靠保存；④本人明确接受绑定准确run/scope/资格及事实修订的不完整结果。超时、租约/心跳/interrupt、仅换代或WAITING_CHECK不满足。原合法后台保护可先核原未知并停止旧路径/准备可证封闭范围，预览不调用该写；实际不能证明停止/可永久封闭及完整影响时不给可确认资格。最终异常确认按同一短事务重核真实原条件，在释放前同事务完成所有实际永久封闭和影响/确认保存；不能先释放后补证明。原正常T1未知必须先查原T1；T1可靠正常完成拒异常覆盖，T1未成或可靠未能正常收口且四条件成立时才独立明确T2。T2同原键未知不放资格，不能以本人接受代真实封闭/未知核查。异常不自动撤清/补账/清余额或成本、预占、订单/费、容量；仅真实准确自身资格释放。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-12-T01 | 待START/已START正常预览、本人放弃 | 准确影响，无预览写/假撤或自动结束。 |
| SH-12-T02 | 正常确认与START/人工/调资/旧观察竞争 | 同一真实门内生效，禁止全部新写，已成/合法优先旧事实保留。 |
| SH-12-T03 | 影响实质变化、普通价格变化、原确认重复/未知 | 真变化重预览；同已成原键复用，PENDING/UNKNOWN不等已结束。 |
| SH-12-T04 | 异常四条件任缺、只线程停止或超时 | 不给资格/不放活动头，不用接受替证明。 |
| SH-12-T05 | T1未知/正常成功及明确T2 | 先核T1，成功不覆盖；T2独立原影响确认及四条件。 |
| SH-12-T06 | 错scope/旧周期/其他币种、结束中GET或重启 | 精确原键和真实影响，不扩大范围/复活或借历史释放。 |

---

<a id="sh-13"></a>
## SH-13 全未结收尾、固定终态及资格释放

后台只消费原可靠END意图或实际获准异常原终结。不同于BT保期末GTC，Shadow正常结束必须可靠关闭所有实际未结模拟原请求/订单及必要费用/经济；无真实外部未成责任交还、无新日常批撤权限。

1. NORMAL待START：核真实P/S初始原子集合、原START可能提交及旧路径已证封闭，准确无T未结订单/请求须实际证据；不初始化第二次、不虚构撤单或首轮；正常固定原初始经济/实际合法待启动管理历史（无新交易时有证初始权益），非执行成绩承诺。
2. NORMAL已START：可靠ENDING及真实生效边界后使用原TR-17 closeExecutionForEnd DRAIN_ORIGINAL；T按真实原全集有界处理所有自动/人工未结及原可能请求，先核原合法优先观察/既成Fill/fee与原待交。对实际有效未成交余量仅经原TR-11/12同一准确订单取消/本地事实及PF闭包；结束授权属原明确正常终止的内部收尾，不开普通批撤、覆盖已有未知取消、改价或重挂。已成全成交保原效果、余量0不造取消；原已接纳未建单异常按原真实无效果及封旧证明释放未用责任，不补建单。必要费用/经济、取消/实际前序及ACK须核真实闭包，不能拿最大修订/单一回执/空列表证明全体。已成事实按原businessAt、原根差额应用，迟ACK不丢；截止后不观察新秒、不强平、卖尾量、清仓或重估旧时点。实际结束未完保ENDING及原资格，重启优先原收尾；正常无法核清不得自动异常。
3. 固定结果依据：在实际停止推进的可靠截止边界固定真实合法估值证据（仅当有证），P最终使用该截止合法PriceEvidence及所有实际已成截止责任核清后的真实经济截面；允许截止后处理原已成经济/实际本地撤核的必要责任，不用后来市场价/未来秒补原估值。原实际NAV终态观察仅正常合法截止且前序实际可证（与原收尾后真实资产/截止估值相合），缺合法估值或已错过观察不造峰/补旧值；无依价资产且完整真实可证可独立算现金权益。缺估值可在其余实际必要事实/执行可靠核清后正常结束并标结果受限；费用/归属/必要应用未知不假正常闭包。实际终态资产、双成本、分类、NAV/实际最大可信回撤、收益及原合法流、人工/切版、观察覆盖及缺口见SH-15；不强平。
4. 最终原短事务：原END键→Shadow symbol头/cycle→P早序→S scope门→T原事实→P资本及末端，锁后新RC核真实准确owner/资格修订/epoch、实际停止和原完整成员、正常全部必要原执行/经济核清或异常四条件及真实完整影响、截止/估值/原结果准备修订。S封永久旧轮/计算/候选/控制/打印发布资格（T在同一外层可凭原真实锁定终结上下文完成FINAL_SEAL），T closeExecutionForEnd FINAL_SEAL保存原执行侧封闭/全部已成及实际未解证据，P原经济最终不可变截面及永久写封闭，Shadow原ENDED/真实终态（NORMAL或FAILED/DAMAGED_ABNORMAL_TERMINATION/INCOMPLETE）、原结果引用/影响/回执与仅释放本symbol原准确owner的资格及更新revision同一可靠COMMIT。异常分支若尚未进入ENDING，在本人准确T2、旧实际停止/可永久封闭证据齐备时直接在同一最终事务完成S/T/P及Shadow永久封闭（P/S原实际阶段锁核允许该特定异常转移，不先取得后序P资本再补T锁），不补造正常END意图、撤清或FINAL观察，不清经济未知或资产/占用/原责任；保原未解和所有既成事实。若实际存在原T1正常意图，T2同事务关联其真实已成意图及未完成正常终态/终止知识，不能标T1正常APPLIED或继续待正常收尾，不改写原已成事实。P/S/T原分量回执仅外层可靠成立才授最终知识，禁止独立COMMIT或先释放。实际必要集合变动退出重备，不在短门大扫或外部IO；无永久第二结束状态机。
5. 原终态/释放提交未知按同原键、symbol头及全部P/S/T原集合新RC核；原已可靠结束复用原结果，不重开、自动补账/撮合/恢复；未证活动资格不提前放，新CREATE不得越过。可靠终态后异步释放自有合法Market运行需求及临时打印/页面连接（真实最终各入口核永久封闭，不让通知失效形成新授权）；旧打印回调最后核当前实际scope/epoch/需求，不能写历史或新周期。实际临时资源释放失败仅留原自有清理责任/未知，不倒改已可靠终态或复活业务，不影响其他消费者。历史及原完整必要正式依据保留；P04-A01尚未确认，无整体历史删除、自动TTL、E05、生成Backtest数据集或清理别的scope。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-13-T01 | 未START合法结束、迟到START/初始化未知 | 真实无单或待核，不造撤/新资金，准确资格保护。 |
| SH-13-T02 | 多个自动/人工GTC/IOC、已成Fill及原未建单 | 正常原全未结收尾、实际未用释放与经济闭包，禁止强平/补建/批撤API。 |
| SH-13-T03 | 原取消未知、已应用ACK晚、实际费用未核 | 原键接续，已成效果不重复，必要未知不放资格。 |
| SH-13-T04 | 截止有剩余仓/尾量、估值缺证或后来行情 | 原资产/成本/实际终态，未知不填0，不以当前价重算。 |
| SH-13-T05 | 正常/异常终结与旧worker/新CREATE/COMMIT未知 | P/S/T实际永久封闭及结果/准确资格同可靠集合，未知不提前释放。 |
| SH-13-T06 | 异常经济未知、他币种/REAL/BT，历史查询及释放通知失败 | 原完整影响及事实保留，仅自身释放，旧不可复活，其他运行不误伤。 |
| SH-13-T07 | 未进入正常ENDING的合法T2、或原T1已进入但不能正常终结 | 准确四条件/真实同事务直接永久封闭，原T1真实意图与未正常终结关联，不造正常结果或倒序锁。 |

---

<a id="shadow-seams"></a>
## 完整跨owner正式合入候选

原P04-2 [M规则](../backtest/TASK.md#market-rules-candidate) Blob 85fb1576962fa3fe1beae3a2c21cc6a361a9ca29；[S/P/T候选](../backtest/EXECUTION.md#simulation-seams) Blob 34d526d64abf4c325ebac724d1551e093454f70c及原全部验收保持；本批不改Backtest候选。后续P04-4按实际同一正式模块目标合并增补，复用共通私有普通方法（虚拟初始化、真实epoch/封闭、NAV/终态、原事实核查及页面查询）；保BT无快照/开关/资金调整、固定历史钟/期末GTC、S/P五方法各自原合同及T七方法。Shadow无历史槽、需快照及独立START/实时栅栏/正常全撤核；不强制统一成有任意用途参数的通用生命周期平台。以下为完整可合入的用途增补。

**SYSTEM定向增补候选。** 实际目标 [SYSTEM资源全序](../../02-SYSTEM.md#coordination) Blob 02ae55f28ba164b478130df326754768212a5df9，在原模拟本地全序之后追加：“Shadow生命周期外层仅本owner取本symbol稳定活动头，准确SHADOW scope各实际业务写在原操作排他后、S/T及资本前取得同一P早序scope保护；P直接操作使用同一保护不反查S/T/Shadow。真实P早序与P资本分开，所有适用S/T调用遵同一顺序。M自有实时发布短保护只核实际头/捕获，不持锁等下游/数据库，REAL相关发布仍服从原REAL门；Shadow不取REAL门。真实同事务原效果、旧路径/未知及实际保护发布须证明，P/S窄投影不成为第二生命周期权威。” 原REAL及BT实际全序不改，具体主定义见本文件shadow-order及M/P/S/T候选；不新增common业务协调服务。

<a id="market-live-seam"></a>
### M：实际实时发布头及窄首次截取

实际目标：[INPUT](../../modules/market/INPUT.md#freeze) Blob 7d3b6757fce64636c3c827277111f5f2ae27d4fa，在MarketInputApi及MK-16固定流程追加；[PRICE](../../modules/market/PRICE.md#price-interlock) Blob 73d55a3ae23eab26f982e534fce73767994f736e，原发布保护段补适用Shadow；[SOURCE](../../modules/market/SOURCE.md#demand-contract) Blob df2f12b3a1d5b7a8211b501afed78ec883aa38fb，明确本用途原实际需求及有界临时资源；[README](../../modules/market/README.md#functions) Blob e9e71b2194f2d460f91b219bd973d3d06833300d，原接口目录在P04-2两规则方法之上加以下一方法（不加新组）。原MK-16六验收、原冻结语义及REAL保护不变。

**可合入正文：MK-16 Shadow实时发布头补充**

```java
LivePublicationHead readLivePublicationHead(LivePublicationDemand demand);
```

LivePublicationDemand={原DemandKey/真实SHADOW运行的合法Shadow或Strategy消费者上下文,准确symbol,适用原需要1s目标/相关合法范围/fields/capability及实际预期政策}；LivePublicationHead={真实inputEpoch/acceptedSeq,实际发布时间/可读时间及相关头、真实已完成目标/覆盖/质量和原相关范围修订、实际适用证据/Reason}。仅M既有不可变发布头/原有界范围信息的只读诊断，不首次固定F、不准备/取源、不锁定交易资格；缺证保真实范围。普通大范围实际页查询门外，头不得用最大seq代真实必要成员。原FixedInputRequest增加可选mode=CUTOFF_ONLY（仅S经真实原Shadow正式首次固定后台路径、原cutoff为空），expectedRelevantPublication（实际准备的相关头/必要目标与覆盖依据）及exactRequiredRanges（原真实需求的有界描述）。原普通freeze不传则保持。

1. M实际发布按原真实source epoch及不可变内容/质量头单调有效顺序，使用普通自有短发布保护：在同一实际发布原子边界读取/更新实际相关头、核验发布序、覆盖及真正已知时钟；REAL相关自有头仍按原REAL门后取M短保护发布；独立Shadow消费者只短取M本地保护（不取REAL门），禁止持M保护再取REAL门或等待S/T/P/DB。M无反向依赖/业务准入；真实必要失效必须进入实际可核发布头，若头发布失败/未知，最终读侧不复用已知旧正常头；真实旧发布者封闭及epoch按原MK-12/15/22。
2. CUTOFF_ONLY在原实际Shadow scope保护下被调用，M仅在真实短发布保护中比较相关头/范围/完成/质量及可知时钟，若真正所需头变化或不能证明原适用，则返回STALE_INPUT/UNKNOWN，明确本次未捕获F；无关更新只有实际可证不影响相关前序/固定需求才可继续。成立则以实际时钟及原evaluationAt/knownThrough合法边界捕获真实LiveCutoff及有界受保护原固定内容/版本索引引用（非大复制/大计算/联网），返回MarketSnapshot含actual cutoff、真实范围/覆盖及必要可读证据；实际捕获后即有F，若后来前序不齐也不能改F。M不自行证明T旧单或P经济已成；Shadow按原真实F及S/T/P实际前序核。后续门外原freeze/readFixedPage/readPrice须携相同真实F、按原合法需求及实际可读版本核，缺引用CONTENT_GONE不换最新；releaseFixed只释自有引用，不删实际正式依据。正式首次截取由S自身合法消费者在recordShadowFence内捕获；Shadow诊断、T观察、P合法估值各用自己的实际ConsumerContext/DemandKey。原固定F的真实身份、作用域及发布版本可供同scope合法兼容需求复核/固定（M核各消费者实际权限及相同F/原值，不能把一个消费者的fixedContentId及游标当另一消费者的读取权），或沿允许方向交付实际不可变值及原证据。原固定引用保持到所需可靠证据保全，释放仅自身，普通共享M内容不共享权限。CUTOFF_ONLY不放宽实际字段/完成/质量、不会以header冒充正式输入全文。实际临时引用/头的资源约束沿R06，有界失败不假成功。
3. M真实捕获与S可靠登记之间由SH-09原待固定窗口保护，不要求M写S表/持M锁跨COMMIT、不另建永久freeze账；实际时间/发布/保护及故障原顺序留工程。原其他freeze/readPrice首次捕获语义保持；对同一Shadow正式轮，非正式诊断/观察调用不得冒充正式F，后续正式需求不能另捕新F。

| 增补验收（保原MK行） | 输入 | 预期 |
| --- | --- | --- |
| MK-SH-T01 | 诊断头变化、合法无关更新、实际捕获后更新 | 区分未捕获/真实F，固定值/覆盖可核，绝不移F。 |
| MK-SH-T02 | 真实发布失效/epoch及故障，独立Shadow与REAL | M短保护单向、实际失效/未知限制，不取REAL门或假最新值。 |
| MK-SH-T03 | CUTOFF_ONLY后缺实际页/资源不足、错误scope | 真实截取与实际完整正文分开，缺证/释放准确，不反向取owner。 |

<a id="portfolio-shadow-seam"></a>
### P：直接owner操作的早序保护及共同虚拟经济

实际目标：[LIFECYCLE](../../modules/portfolio/LIFECYCLE.md#pf-39) Blob d068da9a8128fba4d52a939a5499bafbadd54a0a，在REAL主合同之外追加本附属；[CAPITAL](../../modules/portfolio/CAPITAL.md#pf-09) Blob cc1d8b723e2b231ac67eda77a243b28c8e4df0ff，在PF-08/09/38增本用途；[POSITION](../../modules/portfolio/POSITION.md#pf-11) Blob 6ec83f7964161c1a716ec3ac661dee76ef045bc8，PF-11/16；[RISK](../../modules/portfolio/RISK.md#pf-17) Blob c713f8b4f940e3bac0a2facdec2b3b39786618a8，PF-17/19；[ECONOMICS](../../modules/portfolio/ECONOMICS.md#pf-02) Blob e05091e43c259b69d66e9316674fc211600c125b，PF-02/03；[DECISION-INPUT](../../modules/portfolio/DECISION-INPUT.md#pf-33) Blob 440f9363bb6334b24720eb71ef1ab9eee8ee8ef4，PF-33/34/37；[README](../../modules/portfolio/README.md#functions) Blob 8b42d358819c401c391e0d88aeddc8f72a928678，目录追加本五方法及用途，原REAL15方法及P04-2 BT五方法保持。原经济公式和五个经济输入方法保持，不增加第六个。

**可合入正文：PortfolioShadowLifecycleApi（五方法，无HTTP）**

```java
ShadowBasis readShadowBasis(ShadowBasisDemand input);
ShadowScopeLocked lockShadowScope(ShadowScopeCheck input);
ShadowCapitalReceipt initializeShadowCapital(ShadowCapitalInit input);
ShadowCapitalReceipt transitionShadowCapital(ShadowCapitalTransition input);
NavObservationReceipt observeShadowNav(ShadowNavInput input);
```

| P自有值类型 | 必须实际字段/语义 |
| --- | --- |
| ShadowBasisDemand/Basis | 准确SHADOW scope/symbol、use=LIFECYCLE / CONTROL_PAGE / CONTROL_POINT / APPLICATION_PAGE / END_BASIS、适用cursor/limit/shareId/原截止及expected原P头；返回真实原生命周期投影、原固定条件/资本/影响/epoch及封闭知识，各用途准确独立真实P页/点或EndBasis（见RESULT），不授写资格。 |
| ShadowScopeCheck/Locked | 准确原scope/symbol、原operation/动作类别、expected原资格/生命周期/epoch、实际拟建或已有原头；实际同一事务早序稳定scope排他、新RC核原P投影/原实际限制，Locked仅真实本次事务内部有效，不是可序列化许可/客户端布尔。 |
| ShadowCapitalInit | 原Locked、真实外层CREATE/准确拟scope/initKey/原确认、原资格及固定模型/实际条件、X/B/target/drawdown、真实原初始化时点与epoch；返回真实P初始根/资产分类/首锚及原分量回执。 |
| ShadowCapitalTransition | 闭合类型START / RESTART / BEGIN_END / SEAL；原Locked及真实原外层生命周期键/准确原资格及原预期/新修订、实际同事务前序中立证据。START含可靠初始化/真实firstStartAt；RESTART含实际旧路径/原事实核查及新epoch；BEGIN_END含真实原本人结束/截止及原未解；SEAL含真实正常原闭包或异常四条件/完整影响、实际截止EndBasis及原P预期头/必要前序封闭。返回实际原效果/原P修订/分量回执及适用固定结果引用，不放活动资格。 |
| ShadowNavInput | scope/symbol、原实际epoch/合法业务边界及真实先后、原NavObservationKey、用途PLAN / REQUIRED_ACTION / FINAL或原独立合法风险观察、实际固定ModelBasis引用/PriceEvidence、真实P经济/影响当前性；输出PF-17/19原E/U/v/H_nav/DD/maxDD、风险及可用性/回执。 |

1. P不读Shadow/S/T私表，不反向调用其接口。P在自身capital/实际原运行资源上存窄保护投影{原固定scope/symbol/资格revision及外层原cycle修订,stage:PENDING_START/STARTED/ENDING/SEALED,epoch,原固定模型必要实际值/引用,原init/START/END/封闭依据}；权威生命周期仍Shadow，只有真实Shadow外层可靠CREATE/START/END/恢复事务可改变，不自行推进/领取。真实原关联与外层事务/原操作实际保护及P自有结果共同证明，调用者自报阶段/已核true无效。lockShadowScope为P实际早序guard，在原operation之后、S/T及P资本之前取准确稳定资源、新RC核真实投影，INIT实际拟scope空键保护。P内部原直接写使用同一guard；S/T允许方向调用本方法（S实际lockShadowExecution可复用已取得的P Locked，不重复/反取），各后续真实P资本/末端资源仍按原全序。任何直接写均不能绕该guard或凭旧读视图；实际数据库不可读、原保护发布未知限制相关新动作。
2. initialize仅原外层CREATE，先S早序后P实际资本，建立一次独立INITIAL_BASELINE及虚拟资产/分类/首锚，与BT初始化私有算法共用。X>0/B>0/target≥1及固定风险/模型，USDT=X/base=0及真实有证无旧责任，U=E0=X、v=H_nav=1、DD=0；无真实A/来源认领、虚拟公共钱包、后续资金流、假Fill/利润。原源快照由S在实际末端ST-17建立，P不存第二固定配置；P原初始化分量与S/Shadow外层同事务，失败全回滚、未知核原根，不重复本金。
3. transition只供Shadow真实同库原生命周期事务，P取得实际资本及必要末端后最终核原P头、真实S/T前序中立证据和原原子集合。START仅PENDING_START→STARTED，不改初始资金/模型、首锚/风险；RESTART原scope/阶段保持，旧实际执行/事务/迟到路径有证封闭及原前序可信方换epoch，不清风险/原未解或重建本金；BEGIN_END设置ENDING及真实截止/原责任，立即禁新资金/设置/人工锁/风险恢复及新预占，保已成原合法事实/必要结算；SEAL仅真实原终结同事务：正常须实际原ENDING；异常可从已ENDING或确有停止/全部可永久封闭证据的PENDING_START/STARTED直接形成永久SEALED（准确T2本人四条件，非正常START/END或伪正常收尾），P早序实际保护及原S/T前序已证，正常核原全部实际经济/占用必要闭包、异常保完整已知未知不清账，固定P原不可变经济截面/原证据及本scope永久写封闭，与T/S/Shadow结果同外层。结束后原历史只读、禁止自动补应用/释放/风险/NAV，不能用旧执行代次或新公共值复活；原已可靠效果可读复用。正常和异常实际结果值/覆盖按SH-15，真实缺估值不造0。
4. PF-09/11/16/19的SHADOW原HTTP只在真实P早序guard及实际P资本/影响/必要资源内最终核STARTED、原资格/修订、准确本人动作及原经济/独立限制；无需P反查Shadow/S，不以自动恢复门/PAUSED单独授或拒原独立本人许可。PF-09仅本scope明确虚拟流，P原AUTHORIZATION_FLOW/实际资产分类/NAV/已应用分量/回执同事务；不读公共来源、真实费用或A，不调用REAL门。PF-11原初始值与旧B/订单保持，PF-16人工锁及PF-19风险恢复原条件保持。S/T所有实际可影响这些P依赖的写先取同一P早序，T事实/影响仍同原T-MERGE及PF-02，P不从未归并外部状态猜结果。PF-38新接纳只STARTED及真实适用epoch、原T已在同事务取得S实际动作保护，P独立核自身实际资源，不能信调用者布尔。PF-02/03真实已成事实/经济及ACK收尾可在ENDING按原实际原责任合法接续，不因旧epoch拒存原已成；最终P永久封闭后不得产生新应用/ACK副作用，原异常未解真实保留。所有自主待交/回调、风险/资金/保护写也在P早序/资本最终核，已成事实不可丢、迟到非法尝试不产生新效果。
5. observeShadowNav仅准确真实PLAN/必要动作/独立合法观察/正常截止编排，使用PF-17/19唯一公式及原NavObservationKey、实际原经济与合法SIMULATION_REFERENCE/适用合法价格证据、真实接收/处理/时点及实际时序；S/T需要原控制时前序真实保护，由调用者实际取得，P自己核原生命周期/epoch及经济。独立合法风险/NAV可在PAUSED/自动恢复门下继续，不能补停机峰或新轮。原T-ECON真实观察可复用实际原回执，重复不推进；无依价资产且有证才无需取价。PF-33/34/37原ScopeIdentity/ReadBoundary/DecisionDemand/Dependency增加实际Shadow固定模型/费用单位及真实epoch/合法时序和必要P投影依据；P只核自身固定模型/真实当前经济及原影响/价格，不把新公共规则/真实费率替原值、不把当前性当全部S/T资格。S/T通过原方法真实必要集合及最终保护合取，显示页不冒充正式完整集合/明确选择。

| 增补验收（保PF原行） | 输入 | 预期 |
| --- | --- | --- |
| PF-SH-T01 | 同symbol不同周期/CREATE未知、重复本金 | P一次初始根/首锚，外层真实同事务，不共享资金。 |
| PF-SH-T02 | P直接调资/设置/锁/风险与START/END竞争 | 同早序guard及实际资本，待START/ENDING禁新写，已成事实独立。 |
| PF-SH-T03 | 调资/预占及NAV原键、非正/零锚、旧B | 精确原公式/占用及回执，不清风险/旧状态。 |
| PF-SH-T04 | 重启换epoch及旧T原已成/待交 | 旧新动作拒，合法原事实续，不以新epoch复活/丢事实。 |
| PF-SH-T05 | 正常/异常终结、迟到P写、原COMMIT未知 | 同外层永久封闭/实际固定结果及真实未解，不清账/放资格。 |

<a id="strategy-shadow-seam"></a>
### S：初始快照、原计划、真实门和实时栅栏

实际目标：[CONTROL](../../modules/strategy/CONTROL.md#control-api) Blob 076c454d2190f8d45c4caba8c9c69f4ffea6cba0，在REAL生命周期外追加本节、ST-20/22/23真实门补用途；[APPLICATION](../../modules/strategy/APPLICATION.md#application-basis) Blob 370f003f98f2934f06eedcceab24d2e23847eb84，在ST-11～13/17增实际生命周期/原同库顺序；[EVALUATION](../../modules/strategy/EVALUATION.md#schedule-contract) Blob 2f983a09ae1fe691869a2ce1e6e0b42b628c8107，在ST-46/47/49/50/51增真实F及终结门；[README](../../modules/strategy/README.md#functions) Blob 7e0a7da395c28eabd3e987df457f3c82b645c5e5，目录增本四方法，原REAL10、BT5及原5组保持。原全部ST验收、H及算法不改。

**可合入正文：StrategyShadowLifecycleApi（四方法，无HTTP）**

```java
ShadowExecutionLocked lockShadowExecution(ShadowExecutionCheck input);
ShadowRuntimeReceipt initializeShadowRuntime(ShadowRuntimeInit input);
ShadowRuntimeReceipt transitionShadowRuntime(ShadowRuntimeTransition input);
ShadowFenceReceipt recordShadowFence(ShadowFenceCommand input);
```

| S自有逻辑类型 | 实际字段/语义 |
| --- | --- |
| ShadowExecutionCheck/Locked | scope/symbol、实际P早序Locked或同事务实际取得依据（允许类型方向S→P）、原operation/RoundKey或原T责任/动作类别、实际expected原P/S生命周期/epoch/控制/应用/计划/栅栏及实际边界；S取得同一scope/control资源后新RC核真实允许分量/原前态及实际限制，Locked仅本事务，不是交易token。 |
| ShadowRuntimeInit | 原Locked（拟建空键）、真实外层CREATE/原确认及P已保护初始实际引用、准确sourceId/expectedSourceRevision及原完整预览、实际anchor/interval/plan/epoch及固定模型引用；实际初始snapshot/runtime/计划/控制及原分量回执。 |
| ShadowRuntimeTransition | 闭合类型START / RESTART / BEGIN_END / SEAL；准确原Locked/生命周期键/实际前序及原预期头。START实际原firstStartAt/当前应用及方向/原固定anchor；RESTART真实旧路径及原事实/新epoch/恢复条件；BEGIN_END真实确认/截止及未解；SEAL正常闭包或异常四条件/真实完整影响和实际旧路径封闭。返回实际原S控制/封闭/栅栏及分量回执，无资格释放。 |
| ShadowFenceCommand/Receipt | 闭合类型 OPEN_FIXATION / RECORD_FIXATION / RECORD_PROCESS_CLOSURE / RECONCILE_FIXATION；原S Locked、真实原轮/控制/观察/断连身份、原epoch及预期头、原待固定范围、实际LiveCutoff/真实覆盖、必要T/P中立前序证据、真实已成或未知/原封闭范围；输出原实际可靠栅栏/未决知识及修订，不保存伪成功轮。 |

1. S原所有Shadow实际命令、ST-49最终提交及合法T实际动作核查先使用P同一早序lockShadowScope，再实际锁S scope/control，新RC核真实P窄生命周期、S实际控制/应用/epoch/计划/栅栏及原条件。待START禁止正式轮/自动接纳/人工交易；原合法方向/应用依真实原前提；STARTED按真实自动/旧单/人工三许可分别核，ENDING只允许原合法优先旧观察及原已成事实/结束责任核查，禁新轮/接纳/控制/应用/人工命令；SEALED全部新业务写拒，可靠旧结果只读。S的lockShadowExecution只提供真实原动作当前性分量，T仍核自己真实事实/订单/经济/P及M保护，不以S单一许可代所有条件。P直接动作不反取S；T晚到回调、S候选发布及所有原必要写均复核实际原epoch/生命周期及栅栏，不从当前头刷新旧worker授权。原控制收紧/保护发布未知保真实限制，不假可靠PAUSED。
2. initialize只在Shadow真实CREATE外层、原S早序保护与P必要资本资源已取得后、末端原源资源调用ST-17锁核真实源全文/修订及原本人确认；一次保存独立初始strategy_snapshot、唯一current_snapshot_id、原运行控制/固定计划anchor=真实初始化时点（待START内部PAUSED、方向true/true）、实际原执行/应用/控制代次及空可信状态。无旧H/计数/份额、正式轮或候选。原完整快照为唯一配置权威，不与BT源固定或其它scope共用快照ID；P/S/Shadow原子结果同外层。START核真实原已成CREATE及现行实际快照/方向/计划，真实firstStartAt独立，设置RUNNING并保原anchor/interval、当时跨过的原合法错过范围/实际新执行栅栏，原其它限制不清、不再fixSavedConfig或初始化；仅真实可靠START后后台正常派发。
3. ST-11/18/19实际Shadow页经PortfolioShadowLifecycleApi.readShadowBasis真实PAGE/POINT/应用页读取P成员（RESULT定义），S按实际页批量读自己的状态/绑定，不从S行猜P成员，不用PF-34所选集合/正式轮全集替分页。ST-12/13已START须PAUSED及真实NO_PENDING_PROVEN，待START按原允许；按同一P早序/S及实际所选P经济/影响与末端源/快照/绑定锁，ST-17固定实际源；原选中完整集、NO_CHANGE、J04/R05/09及实际未清、旧单不改、未选份额保护保持。应用/方向/暂停/本人恢复实际生效与T原观察/新接纳在同一门核，实际已成事实独立；不新增自动恢复/STOP、控制状态权威或原写HTTP。ST-22本人普通恢复只解除原新自动门及适用主控，不能代P风险/其它限制，不补旧点或复活旧候选/触发。
4. recordShadowFence按SH-09的OPEN_FIXATION/RECORD_FIXATION/真实处理关闭及原核查短事务，在已有实际P/S保护内维护原runtime真实pending引用/realtime_fence/closed_boundary。精确F=原实际M首次捕获，原诊断/旧观察不当F。OPEN_FIXATION为实际可能F窗口必要保护，不是成功/普通轮PREPARED表；已有等价可靠原保护可复用，未知禁止后续依赖越过。RECORD_FIXATION在S自己实际合法需求内调用M窄捕获、保实际F/真实范围、原可知/处理及未解（不接受调用者伪造F），失败/未知同原键新RC及实际旧路径核查，不清已成过去。RECONCILE_FIXATION只有确证无F且实际旧捕获尝试已封，才可靠解除该未固定窗口阻塞以处理实际前序；原点仍合法且未错过才按同原RoundKey再准备；实际可能F未核不以此释放。处理/控制/断连真实边界只在有实际完整范围及原责任证据时压缩；不能把未完成目标提前封闭。ST-46固定原网格；ST-47首次正式捕获沿M窄分支及本实际保护，RoundTrigger增加SH-09真实shadowContext并由S核自己的原已可靠固定引用及原P/T证据，后续同真实F，无新截取回填；ST-49最终锁核实际P/S门、原F及真实前序/窗口/必要依赖，仍一次可靠整轮提交，未核前不发布候选；ST-50/51原真实当前性/未完/成功防重保留，旧执行代次或已封过去不得新计算/接纳。PAUSED无F、不造空轮。
5. RESTART实际旧执行者/事务及迟到路径关闭后在真实外层同事务更新原S执行epoch、保原控制/方向/快照/计划/经济独立，已START设置本人新自动恢复门，原旧未接纳Candidate及未完自动止损触发失效；实际原未知范围保留，不能自动重放。BEGIN_END真实原结束意图/截止可靠封新正式轮/接纳/人工/应用/控制/恢复，保实际旧合法责任；SEAL真实旧路径停止及原正常完整闭包或异常四条件，在同一真实外层终结保存S永久封闭与必要原引用。正常原ENDING；异常可从已ENDING或实际已经停止且具备永久封闭证据的PENDING_START/STARTED直接形成SEALED，核原确切T2及P真实早序Locked，不伪造正常结束。T FINAL_SEAL仅在本次已真实S锁定的同一原终结事务内使用其SEALED待提交分量、实际外层原终结键及原P Locked（正常ENDING、异常真实原允许阶段及四条件；不是已终结后的新许可），S/P/T原结果与Shadow外层一致。原普通打印发布及所有晚回调复核真实scope/生命周期/epoch/需求，旧终态不可复活，原R07历史保持。

| 增补验收（保原ST行） | 输入 | 预期 |
| --- | --- | --- |
| ST-SH-T01 | CREATE/START竞争、源修改、初始化锚/方向 | 同库初始快照及固定计划，START不重锚/重置方向。 |
| ST-SH-T02 | P直接写与S应用/控制/T新动作竞争 | 实际P早序及S门，原NO_CHANGE、未选份额和真实原责任保护。 |
| ST-SH-T03 | 实际F失败/未知/旧回调，普通轮无关键历史 | 原待固定窗口及真实F封闭保持，不补过去或造成功。 |
| ST-SH-T04 | 全重启/短断/旧Candidate/人工旧单 | 三许可与固定计划、旧路径不复活。 |
| ST-SH-T05 | BEGIN_END/SEAL及原未知 | 原新动作即时封闭、准确终结实际原子集合，无独立放资格。 |

<a id="trading-shadow-seam"></a>
### T：既有七方法、人工入口及实际正常收尾

实际目标：[SIMULATION](../../modules/trading/SIMULATION.md#simulation-api) Blob 45b30cede7d5d9cac4fc77c840c2068b80c3f49d，TR-14/15/16/17实际Shadow资格、实时顺序及终结增补；[EXECUTION](../../modules/trading/EXECUTION.md#tr-10) Blob 49762bd22af78059a6ebfe4779f9f78874700f42，TR-10/11/12/13适用模拟段；[FACTS](../../modules/trading/FACTS.md#tr-03) Blob a48bca858d6737dcdbf7b3e511cb07094d826067，TR-03/04原模拟归并/交付/ACK门；原TradingSimulationApi七方法、TR-10/11 HTTP及BT候选保持，无新组/方法/HTTP。

**可合入正文：Shadow实际模拟执行资格与收尾（TR-14～17附属）**

1. SimCandidateAcceptance/SimTargetInput/SimOriginalCheck/SimEndExecutionInput中SHADOW实际必要上下文={准确scope/symbol,原固定模型实际值/引用,原资格revision,epoch,真实S控制/应用/计划及F/处理栅栏,原实际动作/目标身份及原真实可知/处理证据}；真实原T结果和候选来源必须由原实际公开接口/自有事实核。T在原operation排他后、T事实前实际取P lockShadowScope及S lockShadowExecution（复用同事务P保护），新RC核实际动作类别（新自动、人工、原观察、原未完/取消/事实、正常收尾/最终封闭）、真实原门及原T成员、P经济保护、M实际合法输入。readBasis/页面或caller字段不授许可。新自动只已START/RUN、方向及本人恢复/原候选窗口、实际保护均成立；已成旧单观察独立，真实新接收核验且原实际边界合法；人工卖/单撤仅准确本人原确认及独立保护，不因暂停/关闭方向或恢复门自动授/拒；待START/ENDING拒新的本人交易。正常SHADOW本地建单与PF-38同T-ACCEPT原子集合，不走REAL N1/外部transport/签名；人工合法部分量GTC仍全成/零成。TR-A05仅提醒实际参考缺证的原本人特别确认，不放宽原共同模型必需参考和保护。
2. TR-15准确目标、实际建单/处理/控制顺序、实际M完成/核验发布及F/其他已封边界按SH-09及TR-17，T实际旧单全集由原事实决定；不以源时间/墙钟/收到早或客户端集合替实际前序。原S待固定窗口未核阻新依赖观察/接纳，保已成原事实及其真实合法交付；确证无F且原尝试可靠封闭、原窗口限制已合法解除后才处理新前序。PAUSED无正式F仍按真实处理边界合法观察，关方向不取消已成原单；实际过往已封不可回填。原T-MERGE、原取消/止损接管、安全撤核、待交/ACK及全部晚到写/发布在原实际P/S门内最终核准确原scope/epoch/边界与T原责任，独立P应用沿P真实早序/资本封闭；已成可靠事实保真实原根，不因换代丢失，不以旧回执生成新效果。IOC错过原目标不换，GTC未来，原R05接管/保护不变。原合法前序完整性使用readExecutionProgress原有界实际证据及P04-2 CHECK_LOCKED兼容分支（Shadow按实际P/S锁后T事实资源、原真实边界与完整必要成员/原修订核；只读不恢复、不放资格）；不要求额外T回调服务。
3. closeExecutionForEnd复用原两阶段DRAIN_ORIGINAL / FINAL_SEAL（Shadow与BT不同具体合同）。DRAIN仅原可靠ENDING及准确本人正常结束授权、真实截止/已成合法前序及实际完整T未结范围；先原合法优先观察/既成事实及原费用应用，按真实全未结订单/请求集合有界续原TR-11/12/16本地取消及未用关闭，每个原订单同一原取消排他、原操作键及明确原正常结束授权关联，不新建每单任务表或日常批撤API；原未知取消先核原结果，不换授权标签重撤。真实未成交有效余量沿原取消/观察/经济闭包，已成Fill不撤，不新增未来目标、新单/卖仓或改价。正常T必要原请求/订单、原未用、实际费用/待交/应用/必要ACK全部可靠核清及真实封闭，未证维持ENDING。待START真实无单需证不造取消。
4. FINAL_SEAL仅原Shadow真实外层终结短事务中，在P早序/S原真实终结门（正常Closing，异常实际已停止/可永久封闭的原阶段及准确T2确认）及实际S待提交SEALED分量/原终结键锁核后取得真实T资源，核真实旧路径及完整原正常闭包（异常四条件与真实完整未解，不补账/撤清）保存实际执行侧截止/原封闭及原回执。原TR-17/coverage及原事实/回执复用，不自行更新Shadow活动头、S状态或P资产。所有实际T晚回调、旧观察/取消/接纳/交付/ACK和原新事实写在真实永久封闭后拒新效果；可靠已成原结果只读。P/S/T原终结分量只随外层可靠提交，未知不释放资格、不重开旧路径。真实正常结束保余仓/尾量与成本，不以REAL E05或BT期末保挂单替代。
5. 原固定实际ModelBasis/费率及必要量价/费用规则由P/S/T准确同scope固定依据核，S及T允许方向取得P原公开必要实际模型/当前性，不读取真实费率/账户/当前市场规则替原条件。原SIM_FILL/费用根、原T-MERGE及PF-02影响同事务、PF原已应用目标差额、双成本及原ACK不变；实际归并与消费均同一早序及真实必要保护。保持原全部TR/PF/S验收及原真实路径，不扩大自动授权。

| 增补验收（保原TR行） | 输入 | 预期 |
| --- | --- | --- |
| TR-SH-T01 | 伪造scope/phase/epoch、ENDING或重启自动门 | 真实P/S门内核三许可，拒非法新效果，已成责任独立。 |
| TR-SH-T02 | F前/后核验、暂停及同边界取消/观察 | 合法真实先后，原缺口及目标不移，门内拒旧路径。 |
| TR-SH-T03 | 人工部分卖/单撤、原自动接管、旧取消未知 | 原确认及实际原经济，单张同一责任，不缩量/批撤/替代。 |
| TR-SH-T04 | 正常全部未结自动/人工及必要ACK，待START无单 | 原真实收尾和完整证据，不强平、不造取消、未知不结束。 |
| TR-SH-T05 | 异常未解、最终COMMIT未知、迟到回调 | 同外层真实封闭，保原效果/未知，不补账/放资格。 |

<a id="execution-data"></a>
## 逻辑数据、原子集合及开放责任

唯一[DATABASE](../../03-DATABASE.md#shadow-data)（Blob 95d98dcec40017c6a4b869b0052df7944303ce0a）正式详细合入留P04-4。原S [strategy_runtime](../../03-DATABASE.md#table-strategy-runtime)复用realtime_fence/pending_round/closed_boundary/trusted_progress及原控制/应用/计划，补同一实际待固定引用/原可能范围/真实生命周期保护；P [portfolio_capital](../../03-DATABASE.md#table-portfolio-capital)附真实窄投影/固定模型引用及epoch/permanentSeal，P早序guard非新业务表；原T [sim coverage](../../03-DATABASE.md#table-trading-sim-coverage)及原观察/原事实实际范围/原结束封闭证据，保实际必要原值，不建逐秒表、第二生命周期/经济或打印账。Shadow活动头/周期/原操作及固定终态实际字段见CYCLE/RESULT，实际物理表、索引、精确位宽、锁实现留唯一DATABASE与工程。

| 原子集合 | 真实效果 |
| --- | --- |
| CREATE/START | 原Shadow单资格/原cycle、P/S初始化或首次启动、实际固定计划/原回执，任何未证不新动作。 |
| 实际固定/控制/事实 | 原真实F窗口及栅栏在S短事务可靠保护；正式轮一次原提交；T-MERGE及PF-02实际影响同事务，P-ECON独立原根；P直接命令同早序及自己原经济/回执，不跨整轮长事务。 |
| RESTART/BEGIN_END | 原cycle/epoch或可靠结束意图、P窄投影、S原控制/恢复/实际封闭同外层；T所有写路径门内核，原实际已成事实/未完独立保护。 |
| FINAL_SEAL | S/T/P永久封闭及真实原正常闭包或异常完整影响、Shadow固定终态/回执与准确自有资格释放同事务，不先放资格。 |

承接原SH-A/B/C/E全部未替代责任、F04-N01～06、F05-N07/08、R03/R05/R06/R07/R08/R09/R10及J04/J09、全部原验收；LAB-08 [固定报告](https://github.com/ddqqbb/qsp-lab/blob/0f9338a93e3e08ba72aabd51148127f85d52cd21/experiments/lab-08/REPORT.md)共享有界方向、LAB-09 [固定报告](https://github.com/ddqqbb/qsp-lab/blob/d88a1e492ae80a0623cfaba01f9d2c02a636ef64/experiments/lab-09/REPORT.md)原范围/代次及门内核查、落后进度/原ACK反例的适用BT/Shadow候选已承接，不重跑，不把合成F/真实PG有限夹具当生产真实M/时钟/资格/事务/故障验证。实际真实PG早序稳定键及真实空键、真实M发布/捕获/失败保护、F未知窗口、所有实际旧写/发布入口、来源/精度/模型/NAV/经济、共同资源及备份灾后均D类；全部工程NOT_EXECUTED。P04-A01未确认，原历史留存保持。
