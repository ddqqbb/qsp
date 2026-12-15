# QSP V4｜Trading · 共同模拟执行

> 原V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；R12变更已获Human验收HUMAN_PASS（见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)）；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。 新targetCapacity正整数最小1，旧值不静默改写。 PF-32方案A及全部原技术待验保持。

<a id="functions"></a>

## 功能目录

| 功能 | 实际入口 |
| --- | --- |
| [TR-14 共同模拟可靠建单](#tr-14) | TradingSimulationApi.acceptCandidate / readAcceptanceOutcome；原TR-05 T-ACCEPT、TR-10本人确认内部共用 |
| [TR-15 合法目标观察及限价代理](#tr-15) | TradingSimulationApi.observeTarget / readObservationOutcome；原TR-03/12 |
| [TR-16 固定模拟成交费用及可靠经济交付](#tr-16) | Trading内部prepareSimFillFacts / mergeExecutionFacts / deliverEconomicFacts；原PF-02/03 |
| [TR-17 共同顺序、可靠进度及原责任核查](#tr-17) | TradingSimulationApi.readExecutionProgress / reconcileOriginal / closeExecutionForEnd；原正式轮及真实原责任 |

[J07整体联合收口](#j07-joint-closure)

依据：[Trading/SIMULATION tr-14](#tr-14)、[Trading/SIMULATION tr-17](#tr-17)、[Trading真实执行](EXECUTION.md#functions)、[Backtest/DATASET dataset-contract](../backtest/DATASET.md#dataset-contract)、[Backtest/TASK fixed-task](../backtest/TASK.md#fixed-task)、[Backtest/EXECUTION bt-16](../backtest/EXECUTION.md#bt-16)、[Shadow/CYCLE cycle-contract](../shadow/CYCLE.md#cycle-contract)、[Shadow/EXECUTION sh-08](../shadow/EXECUTION.md#sh-08)、[04-DEVELOPMENT p04-verification](../../04-DEVELOPMENT.md#p04-verification)、[04-DEVELOPMENT decision-verification](../../04-DEVELOPMENT.md#decision-verification)；[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R03](../../01-INDEX.md#joint-control)、[R07](../../01-INDEX.md#joint-history)、[R10](../../01-INDEX.md#joint-contract-navigation)、[TR-01～04](FACTS.md#tr-01)、[TR-05～13](EXECUTION.md#functions)。V4定向替代旧BTCUSDT单交易对、Shadow四模式/STOP、普通正式轮完整长期留存，其余原模拟语义保持。本文件主定义共同模拟执行，不复制Portfolio经济、Strategy算法或P04生命周期。

<!-- 原引用 [v3-sim] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/SIMULATION.md（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-trading] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-bt] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/BACKTEST.md（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-sh] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/SHADOW.md（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-verify] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/VERIFICATION.md（仅追溯，非现行执行依赖） -->

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-14"></a>

## TR-14 共同模拟可靠建单

**P04正式用途补充：** 最终接纳按[BT](#trading-backtest-execution)或[SH](#trading-shadow-execution)原真实窄资格：BT先S gate、SH先P早序再S，之后T/P原同库核查；准确原固定模型及费用，禁止 caller 字段或显示替代。

**acceptCandidate(SimCandidateAcceptance) → SimAcceptanceOutcome**：Backtest/Shadow合法编排消费原可靠自动Candidate，Trading通过原TR-05接纳事务同时可靠建立唯一SimOrder。Shadow本人卖出沿TR-10原确认同一内部建单；不是第二本人HTTP、第二接纳、模拟真实发送或独立撮合任务。**readAcceptanceOutcome(SimAcceptanceRead) → SimAcceptanceOutcome**仅按原键只读可靠原结果，支持编排核查，不授恢复写或再次建单。

<a id="simulation-model"></a>

### 1. 固定模型及三用途边界

| 实际条件 | 合同 |
| --- | --- |
| executionDomain / scope | SIMULATED；purpose恰为BACKTEST/SHADOW，完整businessRunId、固定symbol/baseAsset/USDT；BT准确子运行而非父任务。sourceKind为原自动/本人来源，与执行域正交。所有键、缓存、事实、引用均核完整身份。 |
| ModelBasis | 创建/任务确认固定的实际模型及程序兼容修订、条件正文或可信不可变引用、实际symbol/baseAsset/quoteAsset、tick/step/网格、最小量额及适用filters/精度、两个明确rb/rs、基础资产/USDT费用单位ub/uu及量化修订、实际可验证来源；本场假设而非历史真实交易所规则。 |
| 费用条件 | 两费率分别必填，人类百分数0～5%精确换为比例[0,0.05]，0明示零费假设；缺值不按0或默认0.1%；ub/uu为实际正记账单位，不由LOT step猜测。买费只扣收到的基础资产，卖费只扣USDT；原向上量化及精确保护，详细观察/成交费事实见 [Trading/SIMULATION tr-15](#tr-15)、[Trading/SIMULATION tr-16](#tr-16)。 |
| 固定模型 | 合法已知参考建立固定LIMIT；建单后合法完整1s有效新成交close作限价代理，买X≤限价、卖X≥限价且原保护满足时原合法委托全成，成交价始终原限价。IOC唯一首目标、GTC后续合法秒；无排队、滑点、参与率、冲击、流动性partial，不代表真实成交率或收益。无成交承接旧close不造执行价。 |
| 运行依据 | 原可靠初始化/固定配置、执行资格、实际模型/程序/评估anchor与interval及版本、输入固定范围及合法时钟；BT固定历史起点/截止、数据集与程序版本；Shadow准确CREATE/START及实际控制/恢复。场内模型、费率、filters、评估计划不可变；合法已START资金/未来B/容量调整、策略应用独立按原合同，不改旧订单。 |

Trading唯一拥有intent/request/simOrder、观察与Fill/fee/交付；Portfolio唯一拥有虚拟资金、占用、logicalBuy容量、份额及经济应用；Strategy唯一拥有原正式判断、自动控制、H及必要状态；Market提供合法输入；BT/Shadow只编排各自任务/场次、时钟与控制。不得反向读编排模块私表或另建钱包/撮合引擎。只共享兼容只读输入和纯计算代码，三个用途、不同symbol/运行不共享可变资金、订单、许可、经济、H、指标状态、计数或恢复。拒REAL scope及真实accountRef/activationId/订单ID/clientOrderId/Claim/Permit/签名等真实引用；异常、人工、取消、恢复及读取路径同样，真实私有读/发/撤/密钥、REAL_WRITE_INTERLOCK调用均0。允许Market合法公开输入，无REAL账户不限制独立模拟。

<a id="simulation-api"></a>

### 2. 最小实际公开能力（候选Java）

```java
interface TradingSimulationApi {
    SimAcceptanceOutcome acceptCandidate(SimCandidateAcceptance input);
    SimAcceptanceOutcome readAcceptanceOutcome(SimAcceptanceRead input);
}
```

SYSTEM已允许BT/Shadow依赖Trading模拟接口，本节列原接纳两方法；同组原观察/恢复/终结五方法仍见TR-15/17，P04删除两方法见[删除参与](#trading-simulation-delete)，全组九方法。名称/类型为C类组织，不强制物理类数。调用者为准确运行的合法后端编排，不是浏览器交易入口。原TR-10本人确认、TR-11/13取消/接管继续原入口；模拟观察、旧单查询/可靠恢复/终止编排实际公开合同见 [Trading/SIMULATION simulation-observation-api](#simulation-observation-api)、[Trading/SIMULATION simulation-orchestration-api](#simulation-orchestration-api)、[Trading/SIMULATION trading-backtest-execution](#trading-backtest-execution)、[Trading/SIMULATION trading-shadow-execution](#trading-shadow-execution)，不添加空方法或通用execute(command)。

| 输入或结果 | 必要字段及语义 |
| --- | --- |
| SimCandidateAcceptance | scope/symbol、原可靠candidateId/roundKey及expected原源身份/修订；实际固定ModelBasis、运行/资格证据引用、原合法历史位置或实际处理边界、必要已有输入证据及依赖；准确所属运行与执行代次。Trading取得并复核原Candidate、实际量价及完整保护，不接受调用者任填q/价、触发或可写布尔值。 |
| SimAcceptanceRead | 准确scope/symbol、原AcceptanceKey（candidateId或manualOperationId恰一）及必要原内容/期望身份；不用父任务、裸ID、相似金额或当前运行替代。 |
| SimAcceptanceOutcome | 复用TR-05 AcceptanceReceipt及REJECTED/STALE_INPUT/CONFLICT/RESULT_UNKNOWN实际语义；可靠正常成功须原intent/request/simOrder、固定model、buildAtUs、唯一首目标、原量价/来源/预占/适用logicalBuy及完整原回执引用，原接受回执与当前订单/观察/应用状态分开。异常已接纳未可靠建单保实际阶段/原因及待核责任，不冒充正常成功，不另设持久结果状态机。 |

原结果只读取实际原可靠集合/回执或明确未决/不一致；查无仅为本次有证结果，不证旧路径封闭；无取行情、建单、补状态、复活许可或核查写。重复acceptCandidate同原键同原来源已成返回原可靠结果，无新时效许可、取新价、重建或新预占；异内容冲突。本人确认量价为原固定内容；自动并发门外拟价不同由首个可靠提交固定，另一路重读原结果，沿TR-05。

实际当前性由owner合取。编排仅提供有证所属运行固定条件、处理位置/资格/代次及允许公开不可变内容；Trading在原操作排他及scope/control保护下核真实性、当前性和完整性，不信任单个时间戳、声明或hash。P04真实编排运行资格、历史槽/实际执行者、固定条件与控制的公开证据及同向原资源保护见[BT实际资格](#trading-backtest-execution)、[SH实际资格](#trading-shadow-execution)（不得Trading反向依赖BT/Shadow、另造授权平台）；当前证据不足限制新建单，不假装公开能力已实现。Trading读取Strategy原可靠候选及recheckStrategyBasis、BUY适用recheckOpportunities，Portfolio原PF-33/35/36/37、PF-38及Market既有能力；不增第六经济输入。历史可靠结果可读不要求当前新建单许可。

<a id="simulation-reference"></a>

### 3. 合法提交参考及固定订单准备

1. [MK-18](../market/PRICE.md#mk-18) MarketPriceApi.readPrice(SIMULATION_REFERENCE, TRADE)按scope/symbol、实际本次合法准备目标及截止，取此前已知、适用、未失效的已完成1s细根有效close及实际身份/正文或可信引用、区间、成交/覆盖/质量、可知性、政策及修订。BT按固定数据集/历史钟及合法起点，无真实历史接收证据明确HISTORICAL_AVAILABLE_AT_CLOSE；Shadow核实际接收、核验、处理序及有效性。未完成目标、未来终值、旧close承接的零成交、无证0量/缺行、普通15m终值、正式观察R或真实盘口不能代参考。不新增统一参考年龄，不套真实3s/BNB5s；既有实际用途时效须有证，未证不启新建单，不无限沿用旧价。依赖变化/到期拒或退出重取。
2. 参考合法性与实际目标观察分开；后者只由[MK-16 freeze/readFixedPage](../market/INPUT.md#mk-16)准确完成1s及覆盖、成交/零成交与可知证据消费，见 [TR-15](#tr-15)。readPrice仅提交参考，不触发网络、隐式准备、读目标终值或撮合授权；固定历史值由允许方向交付，不读BT文件/私表。
3. 沿[TR-06](EXECUTION.md#tr-06)、[TR-07](EXECUTION.md#tr-07)、[TR-10](EXECUTION.md#tr-10)、[TR-13](EXECUTION.md#tr-13)及PF-26～31/PF-33～38原量价/精确保护及六机会，不建第二内核。模拟用本场固定假设费与规则，不套REAL fee、BNB、动态真实盘口/私有STP；适用规则缺证限制，不猜实盘规则。同资产虚拟责任互斥，不能借同一秒/其它运行绕占用。

| 实际种类 | 建单前固定内容 |
| --- | --- |
| 自动买入 LIMIT IOC | 足额原B，参考向下tick取合法限价，按B/限价向下step得q，核实际最小量额、净基础资产>0、当前机会/容量/本金和原轮初可用；不缩B、不抬价追买、不借预期回款。 |
| FIXED/TRAILING 自动退出 LIMIT GTC | 合格单share完整q/C含尾量，原精确最低保护价与合法参考取高向上tick，重验最终价全部适用情景及固定费、虚拟占用；不缩量、拆单或用H回吐线作限价。 |
| STOP_LOSS 自动退出 LIMIT GTC | 原固定止损价格S、完整q、有效plan/trigger、实际模型必要参考/规则/费及共同保护；参考不抬S/重算S，不要求再触价或因普通估值超L独立拒。R05接管建议不建单，原责任可靠闭包后新合法轮才正常接纳。 |
| Shadow本人 MANUAL_EXIT LIMIT GTC | 原TR-10明确确认量价/归属和独立许可；可卖部分份额、允许亏损，单张委托仍全成零成。参考不改本人价；仅提醒缺证专门确认不豁免模拟实际必需参考或其它保护。BT不增人工。 |

参考、固定条件、候选授权、费用/精度、资金/容量及共同保护分别证明。原候选过期/真实依赖或控制失效拒新接纳；原本笔例外只已可靠实际本笔有证覆盖，不用于新候选、接管假设或第二建单。

<a id="simulation-build-time"></a>

### 4. 实际建单时刻及唯一首目标

避免混淆R05止损价格S，V3 SIMULATION §3.1建单时刻S本文件命名buildAtUs（UTC Unix整数微秒），限价price、量quantity。源时间、接收/核验、合法可知截止、实际处理/业务生效顺序、建单时刻、事务可靠结果分别保存。区间半开，保原单位/精度；不经浮点秒或毫秒截断。后续fill businessAt沿原合同，不用buildAtUs替成交时间。

- BACKTEST：固定历史钟中实际合法建单位置，旧观察及已生效经济先于本轮输入固定、正式提交先于接纳，实际建单事件在原顺序中。机器延迟/资源等待不推进历史钟、跳轮或改buildAtUs；历史位置冻结及接纳/取消先后须可信编排/事务保护，不自动用signalAt或计划时间替建单。
- SHADOW：实际合法当前处理钟及原有序建单生效边界。不预填候选、点击、准备或事后看到close的时间；不以墙钟回拨、事务开始/客户端提交成功时间、仅receivedAt或任意补写的时间冒称建单。原短事务中实际受保护建单生效时点及完整证据与原集合共同可靠；实际时钟/提交/控制/观察线性化、跨秒/回拨为工程待验。须证明首目标整个区间不早于实际合法建单、且合法观察前已可靠建立及原顺序；已提交却不能证明建单/目标时序，保责任与时序待核，不改buildAtUs/首目标或猜成功，沿后续TR-15/17受限/待核规则，不取后一个秒替IOC，不人为固定延迟绕边界。

唯一计算（t=buildAtUs，u=1_000_000）：

```text
k = floorDiv(t, u)
r = floorMod(t, u)       // 0 <= r < u
a = checkedMultiply(k + (r == 0 ? 0 : 1), u)
firstTarget = [a, checkedAdd(a, u))
```

整数溢出/时间缺证拒新建单或保已存在未知；无隐含跳秒、500ms补偿、IOC毫秒等待或观察逆算。首目标完整结束且合法可知前不可判成/零成/缺失；原时点及首目标可靠后不可移动，GTC以后合法秒是后续观察而非重建首目标。目标完成后的缺口/零成/待核及GTC后续观察见 [Trading/SIMULATION simulation-observation-results](#simulation-observation-results)、[Trading/SIMULATION simulation-common-order](#simulation-common-order)。

| 整数微秒夹具（同一时钟分钟内） | 首目标（秒） |
| --- | --- |
| 15_520_000 | [16,17) |
| 15_999_999 | [16,17) |
| 16_000_000 | [16,17) |
| 16_000_001 | [17,18) |

16.000不多跳一秒；15.520不可消费[15,16)。同一目标可服务有证独立订单，但本scope资源不重叠；无全局秒消费或每秒一单限制。

<a id="simulation-acceptance"></a>

### 5. 正常T-ACCEPT与simOrder同一可靠原子集合

| 既有对象 | 必须共同固定或提交 |
| --- | --- |
| 原AcceptanceKey / Intent / OriginalRequest | [TR-05](EXECUTION.md#tr-05)唯一原来源、kind/sourceKind、scope/symbol/执行域、固定业务正文、确认/候选、实际量价、原授权、模型/规则/参考/依赖及原引用；不含真实外部身份/发送知识。 |
| SimOrder | scope+simOrderId、唯一原request映射、固定方向/类型/量价/ModelBasis/提交参考、buildAtUs/唯一首目标、合法建单顺序/控制及回执；初始余量=quantity，已成交0仅因可靠新建且未发生观察有证成立，不造Fill/fee/观察。原可靠建立与后续当前状态/经济分开。 |
| Portfolio原资源 | [PF-38](../portfolio/CAPITAL.md#pf-38)同一外层事务唯一原reservation、适用新logicalBuy/冻结B/容量、自有责任/修订/影响及参与结果；PF-10/12/13仅本scope虚拟资源，无外部locked/公共账户/BNB，接纳不虚减资产、不写H、不造经济Fill。 |
| 原可靠结果 | 完整接纳/建单映射、实际条件/时点/保护、资源/回执、自有事实/影响头同事务；PF-38返回、单一SimOrder行或消息入队不等可靠。 |

1. 门外有界取得可靠原候选/本人确认、ModelBasis与参考/时钟、合法运行资格及实际经济依赖；先辨原可靠结果/未决，已成复用。准备固定量价/费用/保护/机会及依赖；旧合法观察和已生效经济按实际可知顺序先处理，固定轮输入后不循环消费同轮新订单回款/新仓。
2. SYSTEM模拟全序：原操作排他→准确scope/control及实际执行栅栏→Trading原请求/订单/事实→Portfolio本scope虚拟资本→logicalBuy/share/application等实际末端稳定资源。与控制、应用/锁、原观察/取消、经济竞争在真实同向资源下核先后。无REAL门/OS锁/Account/签名/Claim/Permit/H；网络、历史文件读、分页、求解及大计算门外，集合变化退出重取。
3. 排他内新RC核原唯一源、旧事务结局及完整原结果，未决不新增。最终核Strategy可靠候选时效/控制/绑定/执行代次、必要六机会、实际ModelBasis与参考/时钟、Market原依赖、PF-37真实当前性及PF-10/12/13虚拟资源/容量、模型费/filters、量价/授权及保护。Shadow自动候选严格下一原计划点前，漏轮不延时，须已START/本人恢复、RUN及对应方向开；本人独立卖按TR-10，暂停或关卖不单独授/丧失许可。BT固定历史条件/位置、槽及真实执行者/取消边界，不套运行中双开关。控制/失效在先拒旧自动建单，合法建单在先保原单资源，观察按原许可，不自动撤改、不恢复STOP/ONLY_NEW。
4. 同一PostgreSQL原T-ACCEPT保存完整集合，固定实际受保护建单时刻/唯一首目标，PF-38仅原一次参与，保存回执及必要修订。任一步不成全部回滚，不吞异常、不发布半成功。FK/插入顺序、同库事务传播、时钟线性化、共享锁及实际资格留工程，未证不放行。正常无另一个建单事务、无acceptance后后台补simOrder，无先建单后预占或先预占后异步建单。可靠成立后才发布可观察原单，不消费未完成/不合法目标，不凭接纳造Fill/fee/经济应用。
5. 可靠建单及必要影响立即可被各owner实际当前性核查看到，不等消息/SSE、H写入或第二T-ECON。Strategy原事务处理冻结/状态，不P/T写H。新logicalBuy在途容量、实际本金及卖占用按原身份只计一次，J09 A-01合法新配置正整数≥1、历史兼容及实际表示待验；不以未建单/未成交冒充已释放。已成回执重读不改参考、时点、首目标及旧配置。

<a id="simulation-build-unknown"></a>

### 6. 异常已接纳未建单、提交未知及封闭

| 实际证据 | 处理 |
| --- | --- |
| 完整原子集合可靠存在 | 同键同源返回完整原回执；旧单按合法观察/取消/经济，ACK丢失不再建单/换键/取新时点。已可靠成立但时序/观察资格未证则保限制，不补旧成交。 |
| 原事务明确未成且旧路径封闭 | 无部分预占/订单；仅原业务合法资格和实际路径仍成立时按TR-05原身份处理，不复活Shadow旧候选/补停机秒；BT仅同次原合法执行仍成立时按原历史位置/原键继续；进程中断只核结果及失败终结。 |
| T-ACCEPT提交未知/单行或回执不完整 | 不宣称已成/未成；原操作排他、真实旧事务结束、封迟到路径及新RC核完整集合/实际P效果；短时未证退出保可能责任，不重建/重占/换键。404、超时、日志缺、旧SELECT查无、仅P返回均不证无效果。 |
| 异常已可靠接纳但无可靠SimOrder | 原异常而非正常第二阶段。核原request、资源、全部可能建单路径、原时点/首目标、原观察/事实/经济；不自动补建/补时点、倒填目标、用当前close撮旧单或删除request。仅确证无合法建单且全部迟到路径封闭、实际责任与经济证据齐全，沿[TR-12](EXECUTION.md#closure-transaction)、TR-03/04及PF-02/03/10/13原证据/影响/回执关闭确定未用，不造Fill/取消或任意释放命令；若可靠证明原已合法建立则查回原结果，不另造；不能证无仍保原可能责任。 |
| 与控制/取消/经济未知竞争 | 依原可靠先后及权限，真实晚事实照归原根，不以未知作零成或终止。后续仅当前合法新候选/本人新确认走原正常接纳，不由恢复/取消回调自动替代。 |

Shadow普通重启不恢复旧自动Candidate、不补旧未建单或目标，已核旧单仅重启后实际合法观察资格；独立人工、旧单观察、新自动判断三许可不可互代。BT当前合法执行不跳历史位置，进程中断按BT-20失败终结不续算。进度、观察控制顺序及原核查见[TR-17](#tr-17)、[BT-17](../backtest/EXECUTION.md#bt-17)、[BT-19/20](../backtest/EXECUTION.md#bt-19)、[SH-09～13](../shadow/EXECUTION.md#sh-09)，BT统一终结及Shadow异常四条件与资格释放依各owner原正式合同，原待核影响不因结束或读接口消失。REAL旧周期/E05及J08来源接缝独立，模拟不代替真实账户事实/保护。GET/HEAD/SSE、打印、原结果查询均无业务写、外部获取或恢复。

<a id="simulation-lightweight"></a>

### 7. 轻量化及实际待验

复用原Intent/OriginalRequest/SimOrder/Observation、固定运行配置、reservation/回执/经济待交及必要自有影响；保存真实内容或可靠引用而非仅hash。实际建单、关键候选/订单及必要恢复证据留存，R07普通判断不保存完整历史、BT打印0，必要可信进度/连续状态不删。同作用范围固定不可变模型/公共条件可引用，不复制每单完整数据集、不共享可变账本。无SimBuildTask、独立建单队列/租约、第二撮合服务、额外账户表、通用时间事件平台、第二预占/容量账本或每单线程。处理有界、沿全程序预算；历史资源等待不跳轮/改时钟，性能/故障实测保留。目标观察、成交费用及事实交付、共同顺序/恢复见 [Trading/SIMULATION tr-15](#tr-15)、[Trading/SIMULATION tr-16](#tr-16)、[Trading/SIMULATION tr-17](#tr-17)，生命周期由 [Backtest/EXECUTION bt-16](../backtest/EXECUTION.md#bt-16)、[Shadow/CYCLE cycle-contract](../shadow/CYCLE.md#cycle-contract) 主定义。

### 8. 验收（全部NOT_EXECUTED）

| 编号及原联合覆盖 | 夹具/分支 | 期望 |
| --- | --- | --- |
| TR-14-T01 · V-12/18 X-31 | REAL scope、模拟携account/activation/真实order/Claim | 拒错域，真实私有读/发撤/密钥/REAL门0 |
| TR-14-T02 · V-12/13/18 X-07/31 | 同裸ID不同symbol、BT子运行、Shadow/REAL | 原身份独立，父任务/其它scope不可替代 |
| TR-14-T03 · V-12/13/15 X-14 | 多symbol固定baseAsset/USDT，旧BTCUSDT假设 | 实际symbol固定规则、买费基础资产 |
| TR-14-T04 · V-12/13/15 X-14 | rb/rs缺、0、5%、超界、费用单位缺 | 缺证/非法拒；0明示，5%精确0.05，单位非step |
| TR-14-T05 · V-12/13/15 X-14 | 模型/程序/filters未知、旧版本不兼容 | 限制，不猜历史规则、静默切版或默认参数 |
| TR-14-T06 · V-12/15/16 X-31 | Shadow合法资金/B/容量变化、应用、费率改写 | 原独立变化照核，固定模型/旧订单不改 |
| TR-14-T07 · V-04/12/13 X-07/11 | 无可靠原Candidate、伪造量价/计划/授权 | 原可靠候选和owner复核，不由编排造单 |
| TR-14-T08 · V-12/13 X-07/10 | BT固定起点、此前完整1s、未来/未结束目标 | 此前合法参考，历史钟/来源真实、不预热 |
| TR-14-T09 · V-12/15 X-07/17 | Shadow早收晚核、处理序缺证、过期旧close | 实际合法可知才用，不补过去 |
| TR-14-T10 · V-02/12 X-07/17 | 完整零成交承接close、缺行、15m终值、真实bid/ask | 不代合法新参考、不换用途或补值 |
| TR-14-T11 · V-06/12 X-03/14 | B足额、tick/step向下、净基础资产/最小金额 | TR-06合法量价与固定费，不缩B |
| TR-14-T12 · V-03/04/12 X-04/06 | BUY六机会当前重核、原轮可用/新回款 | 仅原快照前合法资金，不同轮循环 |
| TR-14-T13 · V-09/12 X-04/14 | FIXED/TRAILING保护、参考取高、尾量 | 完整q/C及最终价保护，不缩量/第二内核 |
| TR-14-T14 · V-09/10/12 X-04/30 | 固定S、参考回升、H01普通估值 | 不抬S/重solve或单凭超L拒，必要保护核 |
| TR-14-T15 · V-09/12 X-04/27 | R05旧止盈未清、条件替换 | 无替代单/预占，闭包后新合法轮 |
| TR-14-T16 · V-05/09/12/15 X-03/05 | Shadow本人部分量价/亏损、BT人工企图 | 本人原许可/参考，单委托全成零成；BT拒 |
| TR-14-T17 · V-12 X-07/17 | 15_520_000、15_999_999 | 唯一[16,17)，不能[15,16) |
| TR-14-T18 · V-12 X-07/17 | 16_000_000、16_000_001 | [16,17)、[17,18)，无多跳/毫秒等待 |
| TR-14-T19 · V-12/14 X-11 | BT机器延迟、固定位置、旧经济 | 不按机器钟改时刻/跳轮，原序建单 |
| TR-14-T20 · V-12/15/19 X-17 | Shadow事务跨秒、回拨、提交未知/先后缺证 | 实际生效需证，不预填/改时点/移IOC |
| TR-14-T21 · V-12/15 X-17 | 首目标未结束、建单先后未证 | 不提前读终值/判零成/判缺，不观察半成 |
| TR-14-T22 · V-05/06/12 X-03/27 | intent/request/simOrder/PF-38/回执逐步失败 | T-ACCEPT全有全无，无半预占/异步补单 |
| TR-14-T23 · V-06/12/16 X-03/31 | 新买B/容量、同share/资产两单、他运行 | 原一次占用/容量，互斥、无共享资金 |
| TR-14-T24 · V-04/05/12 X-01/03 | 同候选并发拟价不同、同键重复/异内容 | 首个可靠结果复用，冲突拒，不重复占用 |
| TR-14-T25 · V-05/12/15 X-03/05 | 关方向/暂停/改绑/恢复先于建单或反之 | 真实先后，旧单不自动撤；无STOP/ONLY_NEW |
| TR-14-T26 · V-05/12/14/15 X-03/11 | BT槽/执行者未知，Shadow未START/未恢复 | 新自动建单拒，独立许可另核 |
| TR-14-T27 · V-05/08/12/19 X-03/08 | COMMIT ACK丢、单行/P返回、旧SELECT查无 | 新RC核完整集合，未知不重建/释放 |
| TR-14-T28 · V-05/06/12 X-03/27 | 异常已接纳未建单、迟到路径未封 | 保原可能责任，封闭且经济核清才原关闭 |
| TR-14-T29 · V-05/08/12 X-03/27 | 有证未建单关闭、经济ACK迟到/容量未清 | TR-12确定未用解除，非自动放槽/假Fill/撤 |
| TR-14-T30 · V-04/12/14/15 X-01/11/17 | Shadow重启旧候选、BT可信未提交位置 | 不补旧单/时点，BT同次合法执行核原键；原进程中断只失败终结 |
| TR-14-T31 · V-07/09/10/12 X-04/30 | 卖占用早于H写入、接管闭包新轮 | 即时限制原依据，不P/T写H或建立S阶段，J04真实阶段及原保护独立 |
| TR-14-T32 · V-12/18/19 X-22/31 | 原结果/GET/SSE/打印、错scope引用 | 不外部获取/恢复/建单，隔离，BT打印0 |
| TR-14-T33 · V-12/13/19 X-07/14/22 | 模型/参考复用、R07精简、数据删除 | 保关键候选/订单/真实依据、防重，无完整输入重复 |
| TR-14-T34 · V-05/12/18/19 X-03/17/31 | 候选→准备→可靠建单→首目标及故障 | 原回执/时序、唯一目标、真实出口0，非观察成交验证 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-15"></a>

## TR-15 合法目标观察、限价代理与原观察责任

**P04正式用途补充：** BT合法历史旧目标及稳定业务序，SH真实接收/核验/处理、原F及实际待核窗口，T自身确定真实旧单全集。真实缺证不移目标或补过去；实际输入与控制门见[BT](#trading-backtest-execution)、[SH](#trading-shadow-execution)。

**TradingSimulationApi.observeTarget(SimTargetInput) → SimTargetOutcome**（真实后端编排的准确scope目标观察）；**readObservationOutcome(SimObservationRead) → SimObservationOutcome**（准确原观察/责任只读核查）。承接[TR-14](#tr-14)、[Trading/SIMULATION simulation-target-input](#simulation-target-input)、[Trading/SIMULATION simulation-observation-results](#simulation-observation-results)、[Trading/SIMULATION simulation-business-time](#simulation-business-time)、[MK-13/16](../market/INPUT.md#mk-13)、[ST-47](../strategy/EVALUATION.md#st-47)、[TR-01～04](FACTS.md#tr-01)及[TR-11～13](EXECUTION.md#tr-11)。Trading是唯一观察与成交判定权威；目标观察与建单参考、Strategy正式轮及经济应用分离。不按行情事件生成第二正式轮，不令Backtest/Shadow决定交易结果。

<a id="simulation-observation-api"></a>

### 1. 现有模拟公开接口的实际补充

沿TR-14原TradingSimulationApi，在同一组中增加下列两方法；原acceptCandidate/readAcceptanceOutcome不变，本批不提前增加终止/生命周期/恢复写入口。

```java
SimTargetOutcome observeTarget(SimTargetInput input);
SimObservationOutcome readObservationOutcome(SimObservationRead input);
```

| 对象 | 必要实际字段与语义 |
| --- | --- |
| SimTargetInput | 准确scope/symbol、合法目标半开1s范围、实际固定运行/模型引用、调用者执行代次与合法观察资格、实际历史位置或实时可知/处理边界与控制/原封闭证据；BT由owner交合法固定HistoryInput及清单/实际范围，Shadow按真实截取取得Market值。调用者不能指定可成交单集合、close替代值、成交量/价/费、结果、businessAt或强制封闭。合法证据未齐可保待核，不由传入布尔值授许可。 |
| SimTargetOutcome | 本次准确目标范围、按原稳定顺序处理的有界原观察结果/引用、尚未处理或待核的实际范围与原因、原待交经济依赖/回执引用、是否有证已完成本次所需原范围；非全局READY/经济完成。目标范围相同的重复调用可继续原未处理有证位置，不是重放整个批次；已可靠观察返回原结果。 |
| SimObservationRead | scope/symbol、原simOrderId、准确targetInterval，必要原观察/期望修订；只读原有可靠观察、对应订单/Fill/费用及交付回执引用与未决范围，核准确原身份与调用归属。 |
| SimObservationOutcome | 原SimObservationKey、可读实际目标证据/依赖、结果及原因、前后名义余量、原可靠观察/订单修订、适用Fill/fee根与原交付/影响回执；实际待核/已接收/已应用/运输ACK分开。查无、不可读和确证无原效果分开；只读不补建、不补观察、不重撮合、不释放。 |

同一合法目标调用服务实际同scope原订单集合，由Trading按自身有证前态确定，不允许调用者选择只处理盈利或有利单。以原SimObservationKey及实际源/修订防重，不另建目标批次任务表；批次返回只是原事实与有界进度投影，不假称整批一个大事务。实际旧单全集及稳定顺序、真实历史槽/执行者、Shadow时序栅栏和控制等编排证据仍按TR-14的允许方向及 [Trading/SIMULATION simulation-common-order](#simulation-common-order)、[Trading/SIMULATION trading-backtest-execution](#trading-backtest-execution)、[Trading/SIMULATION trading-shadow-execution](#trading-shadow-execution) 落实；Trading不得反向查询BT/Shadow私表。接口不足不能直接采用调用者提供的资格或新时间戳，须保护并报告。

<a id="simulation-target-input"></a>

### 2. 原目标、Market固定证据及双时钟

1. 先核原TR-14完整可靠建单、固定模型/原请求/原实际余量、准确原订单归属及观察时序。目标为UTC Unix整数微秒半开区间[a,a+1000000)，a在原1s网格，长度/加法无溢出，不早于唯一首目标；首目标不得改写。IOC只处理该目标；GTC从首目标沿后续合法秒处理，实际原目标序、已观察或有证封闭范围不能有未处理的可合法观察缺口。尚未到合法完成边界先等待，不在此刻读取目标终值、不提前记缺失或零成。
2. 使用[MK-10原需求](../market/SOURCE.md#demand-contract)及[MarketInputApi](../market/INPUT.md#input-api)已有freeze/readFixedPage/releaseFixed。Trading以准确实际owner/consumer、scope及symbol绑定合法需求，复用兼容不可变行情/流；不拿BT/Shadow别的owner的DemandKey越权读，确需原固定内容由允许方向交付。BT不为执行另下载/订阅行情，固定HistoryInput包含原datasetId、实际正文/有界块、schema/来源及manifest/覆盖证明，Market按原历史钟截取；Shadow按合法实际LIVE截取，不回填旧cutoff。无已登记合法需求/固定内容时按原owner合法准备，read/freeze不隐式联网；合法新需求也不能补旧离线成交。
3. FixedInputRequest固定requested为准确目标秒、granularity=1s、allowedFrom及knownThrough/evaluationAt、实际policyRevision及所需字段/能力：rootKey、endExclusive/contentThrough、completion及证明、close/priceKind、tradeCount、baseVolume/quoteVolume/takerBuyBase/takerBuyQuote、必要OHLC/来源语义核验、内容/质量及实际可知性。CandlePage核原fixedContentId/需求/游标/范围；未读后页、缺块、返回空或CONTENT_GONE不等于完成零成交。必须对准确秒逐字段/能力核真实覆盖和完成，不能以一个AVAILABLE或整块checksum替代原目标证据。实际requiredCapability应能分别表达完整零成交及合法新价所需分量，不能把有效close设为两类观察共同必需字段；若仅价格不可用且独立零成交证据齐全仍可分类NO_TRADE。若实际MK-16返回不能表达/证明独立有证分量，保UNKNOWN并报告公开接缝，不增Market新接口绕过。
4. 复用[MK-13零成交](../market/INPUT.md#zero-trade)：有证CLOSED及完整覆盖、正tradeCount、有效TRADE close>0和全部所需字段/来源质量才是合法新价；有证完整零成交须tradeCount及四量额为0、来源完成/覆盖及实际语义一致。若承接价关系未证但零成交独立可信，价格不可用不损害零成交结论；CARRIED_CLOSE不得当新价。单个零量、无行/断流、非法/矛盾字段、不明后继、普通15m或FORMING不能生成零成交或新执行价。目标完整结束仅为必要条件，须实际完成证据，REST200/WS标志/closeTime独立不足。
5. 保原固定真实内容及修订、来源与覆盖、sourceEventAt、receivedAt、acceptedAt/epoch+seq、实际可知截止、实际处理/控制与建单/观察先后。BT固定历史截止只读合法已完成细根，无真实历史接收证据标HISTORICAL_AVAILABLE_AT_CLOSE，不伪造接收时间或机器墙钟；Shadow须可靠接收、核验、发布且实际原序允许观察。目标[16,17)、真实后续首次输入固定边界17.200：17.150接收且核验、处理原序合法才可先处理；17.250迟到不可补入旧轮，只有receivedAt=17.150也不足。PAUSED无实际轮不造17.200等墙钟栅栏；真实控制/处理也可封闭过去。精确顺序、同边界取消/观察及可信进度由TR-17收口，本批不提前建立新时序状态机。
6. 门外固定实际目标及原必要证据，按[MK-22](../market/PRICE.md#price-interlock)及原scope资源保护短核真实当前适用质量/依赖。原不可变值不随新头改写；新实际影响使本次未完成判断受限，不用旧好值放行。可靠保存原观察实际所需内容或可信可读引用后释放本需求临时固定引用；未证保存且原仍依赖时保必要引用/可靠副本或实际限制，不以hash/缓存地址为永久证据。只读结果不新建需求、不重开已封闭目标。

<a id="simulation-observation-results"></a>

### 3. 合法性、判价及结果分支

令price为原固定限价、X为本目标合法新成交close；BUY在X≤price，SELL在X≥price且原全部实际必要保护齐备时，原合法名义委托全成。等号成立；实际生成的成交价始终price。open/high/low即使触及原限价也不作秒内撮合，X更有利不改善成交价。目标合法新价不等于订单/经济可执行，正常观察与实际保护分别记录。

| 原实际情况 | LIMIT IOC（自动BUY） | LIMIT GTC（SELL） |
| --- | --- | --- |
| 未完成目标或目标证据尚未合法可知，且无可靠封闭依据 | 等原唯一目标，不生成终结观察 | 等对应原目标 |
| 合法新价满足限价且原实际保护齐 | 原合法q一次全成 | 原合法全部未成交委托量一次全成 |
| 合法新价确证不符，正常结果依据齐 | 正常零成结束，原因PRICE_NOT_MATCHED | 保原余量，继续未来合法秒 |
| 完整有证零成交，正常结果依据齐（可无close） | 正常零成结束，原因NO_TRADE | 保原余量，继续未来合法秒，不造执行价 |
| 目标缺失/失效/迟到或顺序资格已确证失去，且原目标效果可证封闭 | 受限结束，无Fill，不计普通零成样本 | 可靠记缺口及原责任，仅向未来合法秒 |
| 目标或原处理顺序尚未判明、无封闭依据 | 待核并保原占用，不换目标、不造超时 | 待核并保原责任；不能跳过待核目标冒充可连续处理 |
| 数量/成本/费用/保护不可证 | 受限核查，不能成交或伪称限价不符；只有原效果可靠封闭才受限结束 | 保原责任及限制，确证原保护失效另沿受控撤核 |
| 原取消/终止可靠先于合法观察生效 | 已取消/封闭量不成交，保已成事实 | 同左，不用旧观察重开订单 |
| 观察/事实/经济提交未知 | 查准确原观察/事实/回执，不再生成Fill或提前释放 | 同左，不以之后新目标绕过本目标未清责任 |
| 原委托已可靠全成或终态已封闭 | 返回原已证结果/不适用，不撮合 | 同左，不重挂、补买或生成第二Fill |

上表为实际原因/事实投影，不强制新增持久枚举。目标时钟到达但完成/合法性不明是待核，不以请求空页、单次失败或固定毫秒等待自动判缺；已有可靠失效/顺序封闭证据才按受限收口。已证价格不符或零成交不需要猜一个成交费用，但正常结果统计与原资源/经济责任闭包独立；原自身仍有未证数量/经济/时序时保实际限制，不以filled=false覆盖全部原因。GTC缺口须可靠保存实际范围与封闭依据，不把最大时间游标当已处理证明，只有已证封闭且原依赖不阻才进入未来合法秒；无10根/时长上限。Backtest不跳历史秒/正式点，不用Shadow的实时迟到政策替固定历史证据；数据不可信须按实际受限/待核与原恢复处理。Shadow历史补取可用于未来合法基础，不能补已封闭或停机过去的成交。

原判价夹具（合法目标/保护已证）：

| 原委托price | 目标close X | 结果 |
| --- | --- | --- |
| BUY 100 | 99 / 100 | 按100全成 |
| BUY 100 | 101 | 正常零成结束 |
| SELL 100 | 101 / 100 | 按100全成 |
| SELL 100 | 99 | GTC保持 |
| SELL STOP_LOSS 固定S=98.10 | 98.09 / 98.10 / 99 | 保持 / 按98.10全成 / 按98.10全成 |
| 任一 | 有证零成交、旧close=101或无价 | 无Fill；按IOC/GTC零成交分支 |
| 任一 | 仅high/low触价、close不符 | 不以high/low撮合 |

<a id="simulation-observation-protection"></a>

### 4. 原已接纳订单保护与同scope观察处理

- 当前新自动接纳资格和已合法建立旧单观察资格分开。R03暂停/关方向、原Candidate到期、普通策略切版、市场价格波动或H02触发后续失效，不单独取消已合法建单的原订单，也不机械按新Candidate TTL、当前BUY六机会、新T/F/新H或新买预算复核旧单。Shadow已START的原生命周期、实际合法观察时序及原客观保护仍核；重启后未核旧单不观察，Shadow合法已核旧单仅未来合法秒，BT仅同次合法执行按固定原历史位置处理；中断不继续观察或经济。本人单撤、PF-32独立安全撤核、R05接管的原授权独立，沿TR-11/13，不将观察缺证直接变成取消授权；取消/控制与观察已有证实际生效先后则按真实先后；仅在同一业务边界无法证明先后时，按原固定规则先处理原本合法的旧观察、再处理控制，不按X有利性选择。是否属于同一业务边界也须有证，未知不冒充同边界；实际协调TR-17。
- 对可能成交的原单，门外用[PF-33](../portfolio/DECISION-INPUT.md#pf-33) ACTION_RECHECK准确responsibilityDemand及原固定模型、原实际未成交责任、份额/成本/资源及全部必要证据；原已承诺reservation映射与覆盖按[PF-10](../portfolio/CAPITAL.md#pf-10)复核，PF-37核真实依赖。仅有证本笔例外纳入自身预占，既不再次扣本笔也不无条件加回B；不重新调用PF-38或申请容量。原满槽/降低target、当前B变化不单独取消已接纳本笔，不用新资金改原固定量价。模拟仅本scope虚拟资产，无外部locked、公共BNB/真实费率/私有STP或Account。必要量价、资金/归属、固定模型、费用及原保护复核不过不撮合，不借另一订单预占、其它scope资产或预期回款。
- 自动退出按原授权对应（原T_eff/F_eff或R05固定S及H01、实际原完整经济范围含尾量）核真实适用保护，不以现策略/普通估值重算原量价、重取较高bid、缩量或拆单。若真实经济更正确证影响原保护，沿[PF-32](../portfolio/ECONOMICS.md#pf-32)原整单及独立数量证据经现有PF-33/37、TR-11安全撤核，缺证UNKNOWN保原责任、不冒充已证失效；不是每秒新求保护价。人工原确认量价可亏损，不套自动盈利目标；当前真实资源及原客观保护仍核。单张正常模拟委托全成/零成；真实及既有历史partial证据不删除、不将不一致旧余量当第二次正常全成路径。异常有证旧事实按原归并核查，必要责任保留。
- 同scope按固定目标时序及原稳定订单身份顺序处理同一目标中的旧单，候选以事先固定、可复现的原订单身份排序键规范比较，实际simOrderId作为原唯一关联；若现有ID/原来源顺序可证明在相同固定回测条件下保持相对序则直接复用，不能以新run随机ID或生成时间改变同条件的相对顺序（实际排序键/规则及必要前态集合随原观察证据保留，不能用线程完成顺序、当前盈利、方向或任意请求顺序决定；实际组织与可复现性见 [Trading/SIMULATION simulation-common-order](#simulation-common-order)、[Trading/SIMULATION trading-backtest-execution](#trading-backtest-execution)）。同一行情可供多张资源独立且各自合法的订单；不存在全市场一秒一单或按成交量分配；同基础资产/USDT实际资金与份额责任仍互斥。Trading以准确原目标/旧单实际集合及有界分段消费，不允许调用者只传有利子集；前序或集合变动须核实际顺序/依赖，不能先处理后序来改变共同资源或观察结果。若前序待核影响后序的合法性或经济，后序受限；只在可证独立且不违反固定顺序/原边界时独立处理。跨批/跨控制可信进度见 [TR-17可信进度](#simulation-checkpoint-recovery)；不提前添加永久目标队列或每单线程。

<a id="simulation-observation-merge"></a>

### 5. 观察身份、可靠提交及原未用闭包

SimObservationKey沿[TR-01](FACTS.md#tr-01)为scope+simOrderId+targetInterval，symbol/原model/原request准确一致；原目标不是source revision、重试次数或当前价格。逻辑记录含原Market实际内容/质量/覆盖及可知性/处理和控制边界、原订单/授权/修订及前后名义余量、原结果及原因、真实业务时序、适用Fill/fee/待交/影响与回执引用。等待尚未形成可靠结果可用实际有界临时准备；存在真实待核责任须保必要可靠证据/原限制。已可靠结论不可末写覆盖；同内容重送返回原结果，原内容冲突保证据与限制；同目标待核的新证据仅在原目标尚未可靠封闭、真实原时序仍允许且已证原未形成效果时沿同原键核查，不能在后来时刻补合法性或重撮合已闭目标。证据后继与实际可靠原结果分开。已全成原单即使不同新目标亦不得再生成正常Fill。

1. 门外准备原固定输入、合法目标/当前性、原订单/实际余量、精确保护及TR-16源事实（仅有证拟全成），固定真实影响和所需资源；不在门外发布成交/前进可靠游标。先查原可靠观察或未决，可靠已成优先返回原结果，不因当前源头不同重撮合。
2. 最终依[SYSTEM](../../02-SYSTEM.md#coordination)模拟全序：原操作排他→scope/control及原实际执行栅栏→Trading原请求/订单/观察/取消及事实→Portfolio本scope虚拟资本→实际末端资源。新RC核完整原结果/原订单头/实际前序及目标合法性、原控制与真实依赖、原余量及必要保护；实际集合变化退出门外重取。无文件I/O/网络/分页/求解入短事务，无REAL门或真实私有入口。
3. 实际可靠观察沿唯一[TR-03 T-MERGE](FACTS.md#tr-03)：保存原观察证据、原结果/前后余量及实际状态修订、适用TR-16 Fill/fee与准确经济待交、必要Trading头和原回执；凡实际影响原经济/占用/容量/责任或真实限制的分量，经PF-02同事务登记P自有准确影响。普通GTC正常不符/无成交且原责任和经济无变化，保存原实际观察/结果及必要进度，不虚构经济待交、假Fill或每秒无意义变更经济头；真实新责任/未解影响仍须登记，不以“无成交”免除；普通无变化观察的实际可靠进度不成为经济影响头，已有其它未决影响不因此清除。任何必要写/登记失败整体不成；同一事务或有证原可靠结果前不能推进代表已处理的进度。TR-17再定可靠检查点衔接，不新增第二观察写入口。
4. IOC正常零成、可靠受限终结或原取消等无Fill责任变化沿[TR-12](EXECUTION.md#closure-transaction)：实际原目标及效果/迟到路径有证封闭、原实际无成交/费用责任和未用范围齐全才生成原责任证据；TR-03/PF-02以原准确责任影响身份登记，TR-04交PF-03/T-ECON，由Portfolio推导实际未用及PF-13容量闭包并可靠回执。不伪造数量0的Fill、虚拟资金流、负预占或直接释放命令。正常零成与受限结束统计不同，二者均不以观察终态或ACK提前放资源。GTC未终结继续保原reservation。
5. 保存未知依TR-03/12原操作排他、实际旧事务结束及封迟到路径、新RC核准确观察/订单/Fill/fee/待交/P登记完整集合；查无/超时不证无效果。若已可靠成立只复用；未成且实际合法时序仍允许才沿原目标/原键执行，Shadow不补封闭过去；证据不足保原可能责任和准确影响，不能新目标/新订单/新根绕过。经济提交未知由TR-16原交付核查，不是重新观察。GET/HEAD/SSE/原结果读取写0。

### 6. 验收（全部NOT_EXECUTED）

| 编号及原联合覆盖 | 夹具/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-15-T01 · V-12/18 X-07/31 | REAL、错误scope/symbol、他owner的固定引用、BT父任务 | 拒错归属；真实私有读/发撤/门/密钥0 |
| TR-15-T02 · V-05/12 X-03/17 | TR-14半建单、时序未知、首目标前秒 | 无合法观察/Fill，保原责任 |
| TR-15-T03 · V-12 X-07/17 | 15.520建单，[15,16)或[16,17)，16.999999 | 拒旧秒，唯一目标未完成先等，不提前读终值 |
| TR-15-T04 · V-02/12 X-07 | CLOSED标记/200/closeTime单独、FORMING、contentThrough不足 | 完成和实际覆盖齐证才可处理 |
| TR-15-T05 · V-02/12/13 X-07/10 | 准确1s、错粒度/网格/越界/15m终值、错根 | 仅原准确完成秒，无拆15m/前填 |
| TR-15-T06 · V-02/12 X-07/17 | tradeCount及四量额0、可信零成交/有证承接 | IOC正常零成，GTC保持，无新执行价 |
| TR-15-T07 · V-02/12 X-07 | 零成交独立有证、承接关系/close缺证 | 保真实零成交，不要求虚造close |
| TR-15-T08 · V-02/12 X-07/17 | 单个0量、缺行/空页/断流、字段冲突 | 不认零成交；按有证封闭或待核 |
| TR-15-T09 · V-12/13/19 X-07/14/22 | BT原固定正文/manifest、未读后页、CONTENT_GONE | 不取最新值替代、不冒称已读/已封闭 |
| TR-15-T10 · V-12/14 X-11/17 | BT合法历史钟、机器迟缓、无历史真实接收 | 不跳秒/轮，不伪造receivedAt |
| TR-15-T11 · V-12/15 X-07/17 | Shadow17.150接收核验合法、17.250迟到 | 按真实前序及封闭，不补过去 |
| TR-15-T12 · V-12/15 X-17 | 仅receivedAt早、校验/发布/实际顺序未知 | 待核不成交，非普通零成 |
| TR-15-T13 · V-12/15 X-05/17 | PAUSED无实际轮、合法旧单及真实控制栅栏 | 不造固定墙钟边界；旧单独立合法观察 |
| TR-15-T14 · V-12 X-17 | BUY100，X99/100/101，high/low反例 | 99/100按100全成，101正常零成 |
| TR-15-T15 · V-09/12 X-04/17 | SELL100，X101/100/99 | 101/100按100全成，99保GTC |
| TR-15-T16 · V-09/10/12 X-04/30 | STOP_LOSS S98.10，X98.09/98.10/99 | 保持/按S全成/按S全成，不抬价 |
| TR-15-T17 · V-12 X-17 | IOC缺失或价不符后另一秒价格合格 | 不移动唯一目标、不补买 |
| TR-15-T18 · V-12/19 X-17/22 | GTC超10秒、正常不符/零成交、多次合法后续 | 保原量价，后续合法秒，无10根上限 |
| TR-15-T19 · V-08/12 X-17/27 | GTC已证缺口与未证目标、后续秒 | 前者可靠封闭后未来，后者保原责任/顺序 |
| TR-15-T20 · V-06/09/12 X-27 | X满足但实际数量/费用/原保护缺证 | 不缩量/伪称不符，不猜取消/释放 |
| TR-15-T21 · V-05/09/12/15 X-05/17 | 关卖/暂停、已接纳旧单、Candidate到期/切版 | 旧单观察资格独立，不恢复自动候选或重挂 |
| TR-15-T22 · V-07/09/10/12 X-04/30 | 真实更正确证原经济/数量失效与普通估值 | PF-32独立授权、UNKNOWN非确证，固定S保持 |
| TR-15-T23 · V-06/12/16 X-03/27/31 | 本笔有证reservation、容量已满、其它真实占用竞争 | 本笔不双扣/重占，独立责任与实际资源仍核 |
| TR-15-T24 · V-05/09/12 X-03/17 | 原取消先、合法观察先、同业务边界 | 原可靠事实及原固定先后，非按价格择序 |
| TR-15-T25 · V-06/12/19 X-17/22/27 | 同scope多单、相同秒、线程反序、调用者择单、同固定回测条件新run随机ID | 原稳定可复现顺序和互斥资源，不按利润或随机ID改变相对序 |
| TR-15-T26 · V-05/08/12 X-03/17 | 同目标同源重送/异内容、待核补证、已封闭 | 原键核查，冲突保护，已闭不重撮合 |
| TR-15-T27 · V-05/08/12 X-03/27 | 观察/订单/Fill/fee/P登记/回执各写点失败 | T-MERGE原子，无先推进游标后丢事实 |
| TR-15-T28 · V-06/08/12 X-27 | IOC正常零成/受限终态，P经济未核清 | 原责任事实/待交，统计区分，不提前释放/造Fill |
| TR-15-T29 · V-08/12/19 X-08/17 | 观察提交未知、查无、同键晚结果 | 原排他新RC及迟到封闭，不再生成Fill |
| TR-15-T30 · V-12/18/19 X-22/31 | GTC无责任变化正常观察、GET/SSE、引用释放 | 保存实际观察，无无谓经济待交；只读不执行 |
| TR-15-T31 · V-12/14/15 X-11/17 | 已全成后新目标、旧异常partial、重启旧目标 | 无第二正常Fill/补离线成交，异常核原事实 |
| TR-15-T32 · V-04/08/12/15 X-01/11/17/27 | 旧观察已成、经济未清、后续正式固定输入 | 按原可靠前序保影响，不跳进度或同轮循环 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-16"></a>

## TR-16 固定模拟成交费用与原事实可靠经济交付

**P04正式用途补充：** 模拟T-MERGE与P真实待交影响在实际适用S/P早序/原T资源内同事务；原根差额和ACK独立。已可靠终态不可新事实或补经济；原待核继续保护。

**prepareSimFillFacts / mergeExecutionFacts / deliverEconomicFacts**（Trading内部原TR-01～04路径的模拟特化，非新增公开接口或第二经济内核）。实际合法观察通过TR-15后，产生固定原委托的成交及逐项费用事实，原T-MERGE与Portfolio自有影响同事务可靠保存；T-ECON及原ACK独立可靠交付。经济权威为[PF-01～03](../portfolio/ECONOMICS.md#pf-01)、[PF-20～25](../portfolio/ECONOMICS.md#pf-20)、[PF-27](../portfolio/ECONOMICS.md#pf-27)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[PF-13/15](../portfolio/POSITION.md#pf-13)，不另定义成本、收益、NAV、容量或H。

<a id="simulation-fee-facts"></a>

### 1. 固定模型、精确量化及原资产事实

输入为可靠原SimOrder/固定原ModelBasis及准确实际scope/symbol/baseAsset/USDT、TR-15本次合法目标及原保护、原request/份额分配与原reservation、原固定quantity/price及有证真实未成交名义余量。原正常模型全成或零成，成功全成时q为该原合法完整未成交委托量（正常未有前次成交，故等于原quantity），不以close X、K线成交量、当前余额、可卖尾量或未来配置重新定量。异常历史partial或真实矛盾先核原事实，不将补余成交当正常模型路径。

费率rb/rs按TR-14原人类百分数一次无损规范化为[0,0.05]，必填，0明示零费；基础资产正费用单位ub、USDT正费用单位uu及量化版本、规则来源必须固定且适用，缺证不是0。使用[PF-27](../portfolio/ECONOMICS.md#pf-27)同精确数学内核/原固定量化：
```text
ceilUnit(x, u) = ceil(x / u) * u   // x >= 0, u > 0
quote = q * price                 // price是原固定限价，不是close
BUY:  feeBase = ceilUnit(q * rb, ub)
      netBase = q - feeBase
SELL: feeQuote = ceilUnit(quote * rs, uu)
      netQuote = quote - feeQuote
```
精确无损Decimal/整数有理运算；对精确非负整数比n/d计算ceil可用quotient及remainder，余数为0不额外加一；不得先舍入乘积、以double/epsilon判断整点、按LOT step作费用单位或使用前端投影。中间数值资源/精度不足返回实际限制，不截断或近似放行。只在实际费用原固定单位处量化一次，原quote按合法q×price精确乘积，不擅自再按费用单位量化毛款或汇总/恢复重复量化。

| 方向 | Trading生成的原成交及费用事实 | Portfolio唯一资产/成本含义（核对，不另计算经济目标） |
| --- | --- | --- |
| BUY | Fill毛基础资产q、price、quote，明确费用项asset=实际baseAsset，amount=feeBase，原覆盖完整；原合法净到账计算q−feeBase用于事前保护 | 实际USDT−quote、基础资产+netBase；原cashCost/economicCost按PF-21处理，正常模型仅基础资产买费时两成本均为quote，不能再从USDT或成本扣/加该笔基础资产费等值；PF-14准确share、原B不改 |
| SELL | Fill毛基础资产q、price、grossQuote=quote，明确费用项asset=USDT，amount=feeQuote，覆盖完整；netQuote用于事前保护 | 基础资产−q、USDT+netQuote；PF-23/24按实际原分配精确结转双成本、现金本金/盈余与完整收益，尾量成本不裁掉，不因有盈利补足旧本金 |
| 无Fill | 仅实际原观察/责任/封闭证据 | 无成交、无成交费用、无firstFill/成交额/利润；原未用预占与容量按真实闭包，不记退款或资金流 |

只有实际拟全成且原模型/合法性齐全才准备Fill/fee；明确零费要保有证完整零值或等价完整收费证明，不能用缺项表示免收费；不为未成交订单保存预计费为已实现事实，不猜maker/taker、第三资产费、BNB、默认滑点或真实账户费率。

<a id="simulation-fee-protection"></a>

### 2. 成交前实际保护及静态反例

门外按原量价/实际固定条件重验全部必要保护：精确q/price、原适用网格/filters（含量价/最小金额及固定模型适用规则）、原真实未成交委托及占用/归属、必要完整经济成本、合法观察与真实实际先后；BUY须足额原固定B的已可靠预占与实际quote≤B、实际虚拟资源覆盖、netBase>0，不能因较低quote释放后同轮补买或改变原B；SELL须原实际占用/完整合法数量及netQuote≥0，自动原保护按TR-15/PF-32及适用H01核原授权、人工允许亏损但不允许负净回款或超卖。费率0～5%不保证量化后净到账为正，不能省略边界核查。准备结果尚非Fill，最终TR-15短事务重新核原必要依赖、实际固定值及可观察性；不重算新候选、新利润价或重复PF-38。缺证/不合格沿TR-15受限/待核，不缩q、追价、补单或伪称正常零成。

| 合成夹具（完整合法模型的独立算例） | 精确结果 |
| --- | --- |
| q=1，price=100，rb=rs=5%，ub/uu支持精确值；BUY X99、SELL X101 | 均按100；买费0.05基础资产、净0.95、两成本100；卖费5 USDT、净95 |
| q=0.123，price=100，rb=5%，ub=0.001 | 原quote12.30；原费0.00615→0.007，净0.116；不再扣0.70 USDT |
| 同q/price，rs=5%，uu=0.01 | 毛12.30、原费0.615→0.62、净11.68 |
| q=0.1，rb=1%，ub=0.001；或rb=0 | 恰整单位费0.001不加一；零费0且有证 |
| q=0.001，rb=5%，ub=0.001 | feeBase=0.001，netBase=0，拒/受限；不猜更小单位 |
| q=0.001，price=10，rs=5%，uu=0.01 | quote0.01，feeQuote0.01，netQuote0；仅净款边界成立，仍须全部规则/原保护，不能据此授成交 |
| 同上一SELL但uu=0.1 | feeQuote0.1>quote，净为−0.09，拒/受限 |
| 原B=1000、实际合法q×price=980，原买费只扣基础资产 | 原消费980，原B仍1000；原终结及全部必要责任可靠核清后才解除未用20，不增本金流、不补买 |
| 原完整share Q=1.005、step=0.01、q=1、完整C=100.5、price=110、rs=0（尾量均真实有证） | 真实毛/净110，基础资产实际消耗1；原保护必须覆盖完整C（110−100.5=9.5），不能忽略tail0.005；实际结转成本及余成本按PF-23，不把预计完整保护当实际净收益 |

以上是静态精确算例，不声称真实交易所规则、实际模型适配、模拟引擎或实际成本分配已验证。最后一例只核完整保护与实际事实边界；若简化按原可信均匀成本100/基础资产结转100，则实际该Fill净收益10、尾成本0.5仍保留，不把完整预计9.5当成交收益或擅自核销尾量。 后续独立满足[PF-13](../portfolio/POSITION.md#tail-eligibility)时，再由[PF-24](../portfolio/ECONOMICS.md#tail-settlement)结转0.5，完整合计9.5，成交收益仍为10。

<a id="simulation-fill-identity"></a>

### 3. 稳定原根、实际业务时间及来源修订

| 对象 | 必要事实 |
| --- | --- |
| SimObservationKey | TR-15准确scope+simOrderId+targetInterval；原可靠全成结果确定唯一合法成交观察 |
| SimFillRoot | [TR-01](FACTS.md#tr-01) scope+simOrderId+原合法成交观察身份；实际domain=SIMULATED、symbol/原request/intent及原份额/模型、方向、q/price/quote、原实际业务时点及生效序、真实原观察/费用依据；不伪造exchange tradeId、clientOrderId、账户或签名 |
| SimFee | 原fillRoot内按[TR-02](FACTS.md#tr-02)稳定原费用语义项（该模型买基础资产或卖USDT的一个完整项/等价完整零费证据），asset/amount、TOTAL或原等价完整覆盖、固定模型/计算版本及实际来源修订、原业务时点。fee数量保量化后的无损值；无另一个独立模型收费根 |
| EconomicDelivery | 原FillRoot或准确原无Fill责任影响身份、原factRevision/实际源依赖、PF-02影响回执及完整实际原事实/证据、适用scope/原资源，原应用和ACK分别核 |

原正常全成模型另须在原订单排他下核该simOrder已经存在的真实成交/原全成状态及完整事实集合：一张正常模拟订单最多一次合法全成，不能仅靠SimFillRoot含目标秒不同而允许第二次全成。原业务键及物理唯一约束/锁核须实施验证；旧事实/矛盾异常不静默覆盖或删除；异常原事实可靠核清前保限制。重复原观察的源修订变化不生成新FillRoot；同根同证据重送效果0、异内容冲突不末写覆盖、只有有证原事实后继才按TR-02/PF-03/25原根修订及目标差额。模型费率/单位是本场固定假设，不因后来规则、当前费率或重取行情改旧费用；发现模型/实现异常须可靠证据和原后继闭包，不能当普通更正入口补历史成交。原已合法成交事实与后来市场内容更正分开，保当时可知原证据；不能因新close更有利/不利而倒推旧撮合或造/抹Fill。

businessAt无损UTC微秒，独立于建单时间、target源时间/接收、T-MERGE/T-ECON提交或运输ACK：BT使用固定历史钟中实际合法观察生效边界（正常完整秒为endExclusive）；Shadow使用Trading按原合法处理顺序实际形成事实的生效时刻，不倒填目标endExclusive、收到时间、后来ACK/重启时间。原实际可知及生效时序、回拨/同边界可靠证据必须齐，未证不造新成交；实际时钟/处理栅栏见 [Trading/SIMULATION simulation-business-time](#simulation-business-time)、[Trading/SIMULATION simulation-live-fence](#simulation-live-fence)。原businessAt随Fill/fee可靠保留，PF-15以实际原首成交记firstFill及VWAP/W、机会窗及15m桶、统计业务日按Asia/Shanghai及原实际Fill一次计入，不以观察次数、原委托、重复交付或下一正式轮时间增加次数；Portfolio权威，不在Trading重算机会、NAV或H。

<a id="simulation-economic-delivery"></a>

### 4. T-MERGE至T-ECON可靠交付及责任保护

1. TR-15门外prepareSimFillFacts输出实际拟归一事实及必要依赖；按TR-01/02原键归一、区分源修订/事实修订，不直接写独立Fill/fee。最终原模拟T-MERGE在原实际观察排他及资源全序下，新RC核原观察未已成、真实当前原余量/原全成防重、模型/合法性及依赖、原实际保护。模拟成交的实际事实成立点为原可靠观察/事实事务，不是网络响应或纯计算。已可靠原事实不得因后续控制/撤核/经济应用失败而丢弃。
2. 同一PostgreSQL T-MERGE可靠原子集合：原Observation及真实目标/处理序/必要证据、SimOrder实际前后余量/终态、原Fill/fee及各实际事实修订、原EconomicDelivery、Trading自身影响/事实头与原MergeReceipt；经[PF-02 registerPendingImpact](../portfolio/ECONOMICS.md#pf-02)在同事务登记P自有准确原根/修订/可能影响及头，使用原实际scope、影响资源、sourceDependency与原事实；不传任意目标余额/释放量，不单独提交或异步补。影响须涵盖实际资产、原reservation/容量、份额经济及实际依赖；登记失败整体回滚。不先推进代表可靠处理的进度再保存事实；不以已知费用或全成绕影响。无Fill终结以准确原责任影响身份，保有证封闭/未用前提，非假Fill；普通GTC无责任变化仅可靠观察。
3. T-MERGE可靠后释放原锁，由[TR-04](FACTS.md#tr-04)有界扫描/交付原持久EconomicDelivery，通知只唤醒，不创建新经济任务平台、不重新下载行情或重新计算模型费用。调用现有PortfolioEconomicDeliveryApi.applyEconomicFacts(EconomicApplyCommand)，携准确根/原责任、SIMULATED、实际scope及原固定事实/证据、原sourceDependency/factRevision和PF-02回执；P不反向读T私表、不用真实Account。模拟无AC-01 T-PAGE/来源ACK，不借真实来源或J08新外部获取入口。
4. PF-03 T-ECON按PF-01原根目标/分量及原可信前序唯一推导并精确应用：真实资产及份额/双成本/分类/收益/firstFill等、原实际消费与确定未用、适用容量/风险、已应用值/未解影响/准确消费修订及回执同事务。T不提供经济目标，不按交易终态、fillRoot存在或预计金额直接写可用余额、释放或修改容量。T-MERGE先可靠使相关旧经济资格受限，P影响一直保护至准确T-ECON已应用及必要闭包；已成事实与应用成功分开，防止已成交但两owner均无pending。已成且实际消费/终态/费用及原责任完全证实，才由PF-10/13释放确定未用，买入有真实持仓/尾量等仍占容量，卖后有尾量/未清不自动关容量。零成或受限终结经原无Fill责任语义，只有全部实际必要责任可靠清结才闭包；不以容量目标降低、原0成交显示或ACK放槽，targetCapacity=0原核对保持。
5. Portfolio原结果APPLIED/ALREADY_APPLIED按准确根/交付及真实依赖核，不把状态枚举当所有分量完成。PENDING_EVIDENCE/CONFLICT如已完整可靠接收且未解责任由P可靠承接，TR-04才可结束准确运输待交；否则部分接收/STALE_INPUT/RESULT_UNKNOWN保对应待交及相关影响。准确readEconomicReceipt(EconomicReceiptQuery)只读查原依赖/交付回执，NOT_FOUND非未成。T在P原锁释放后独立可靠经济ACK，仅对应原实际回执及已接收/应用/未解范围，不释放P资源、不清新修订/其他根；已准确可靠应用而ACK运输延迟不一概阻断真实独立可证后续资格，实际未解依然保护。
6. 原应用后继差额为PF-03原目标减已应用精确目标；重复同修订或可证旧祖先差额0。未证目标不当0，非加法firstFill/容量投影按原可信前序重核，不把时间/状态做算术差。只有可靠原后继更正才更新实际经济，原费用源值不在恢复/应用中再量化；例如另一笔SELL的原费用事实曾错误记为0.62，实际可靠证据证明按其原固定模型及实际原量价应为0.61，则对应USDT差额+0.01，非再记整笔新净款；旧0.62重送差额0。仅演示N2同根真实后继更正，不把上文0.615按0.01向上量化的正确0.62改为0.61，不允许改本场模型或为调整结果虚造更正。完整成本/分类/风险后继闭包由PF-25决定，不用更正补离线Fill或重写旧正式轮/H。

P06-F01：TR-16共同模拟交付沿[TR-04](FACTS.md#share-handoff)真实管理证据及P可靠新share后S初绑，使用实际BT稳定业务序/固定子运行配置或SH实际处理先后/原买入快照，不以随机ID排序，不接真实账户或REAL门；BT使用原槽/S gate、SH使用P早序guard/S control，复用reconcileOriginal原合法前序处理，不额外观察、撮合或正式轮。已成T-ECON、经济ACK及S初绑分别查原效果，未证不授依赖动作。 原模拟闭包按固定ModelBasis实际数量条件和原合法先后核独立退出。只影响本scope虚拟归属及损益，不入真实公共资产。必要接续区分已退出不再适用初绑与未证，不能使正常进度越过真实待应用。正常截止只处理截止内合法已成前序，不追加行情。

<a id="simulation-delivery-unknown"></a>

### 5. 保存/应用未知、轻量化及正式顺序接缝

| 原阶段 | 未知/失败实际处理 |
| --- | --- |
| T-MERGE前纯计算或输入丢失 | 尚无有证成交；原目标若仍合法可按原键准备，必要旧效果/时序缺证保持限制，不从价格满足推定成交 |
| T-MERGE提交未知 | 原观察/订单及事实排他、旧事务结局、封迟到及新RC核完整集合/P影响；可靠已成查回，不重复撮合或推进另一目标；未成且实际时序仍允许才原键处理 |
| T-MERGE可靠、T-ECON未成/未知 | 保原已成Fill/fee及原待交/P影响；按PF-03原交付/依赖查回，实际合法原键续交，不改量价/费用/业务时间、不补偿原成交 |
| T-ECON可靠、ACK丢失/未知 | 查准确P原可靠回执、原ACK身份新RC及封迟到，重复确认不重复经济；旧ACK不能清新修订/其他责任 |
| 证据无法核清或原引用已失 | 保原实际已知/未知和相关限制，不凭查无、空结果或超时释放、不造0、不更换原键；GET/SSE只读 |

原观察、订单、费用及真实影响必须保存，R07普通判断精简不删除模拟逐秒观察责任；可共享同一合法不可变1s证据的一份真实可读内容及原引用，保每原订单/目标结果、实际时序及必要前后量，不能只存最大游标/hash，不能压缩丢失未决/真实零成/缺口差异。复用SimOrder/Observation/Fill/fee/EconomicDelivery及原回执/影响；无第二事实账、逐秒Strategy轮、撮合任务表、消息总线、每单线程或全量数据集复制。正常GTC无经济变化不强制经济事务，实际新影响仍可靠登记；全程序共享资源有界，BT历史等待不跳秒/轮，Shadow不补过去；实际负载/PG故障待验。

正式输入固定前应先完成实际合法旧观察及已生效经济的原前序处理（[ST-47](../strategy/EVALUATION.md#st-47)）；不能把尚待应用的Fill当可用回款/新仓、也不因Strategy计算失败回滚此前可靠事实。不影响原可证独立无关路径；若共享原资源或真实处理顺序未清则限制对应新动作/可信进度，不能把观察完成回执等同所有经济已清。后续真实businessAt、同边界取消/控制、可靠进度、完整编排/原效果核查接口及原终止前提见 [Trading/SIMULATION tr-17](#tr-17)、[Backtest/EXECUTION bt-19](../backtest/EXECUTION.md#bt-19)、[Shadow/EXECUTION sh-11](../shadow/EXECUTION.md#sh-11)；TR-16不重复定义完整运行操作或额外生命周期；J08实际Account来源获取接缝及E05真实遗留、J04阶段原责任保持，模拟不写Strategy H/计划，不自动替代R05订单，不触发真实私有读/发撤/凭据/门/Claim/Permit/H。

### 6. 验收（全部NOT_EXECUTED）

| 编号及原联合覆盖 | 夹具/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-16-T01 · V-12/18 X-31 | REAL/错scope/symbol、模型携BNB/真实凭据 | 拒错域，独立baseAsset/USDT及真实调用0 |
| TR-16-T02 · V-12/13/15 X-14 | rb/rs独立，0、5%、缺值/超界/默认0.1%企图 | 固定有证比率，缺证/非法不放行 |
| TR-16-T03 · V-07/12/13 X-14/24 | ub/uu缺/非正、LOT step代单位、模型版本变化 | 原固定真实单位及精确模型，不猜/换 |
| TR-16-T04 · V-12 X-17/24 | q1/price100，X99买/101卖，rb/rs5% | 原价100；买净0.95、成本100；卖净95 |
| TR-16-T05 · V-07/12 X-24 | q0.123/price100/rb5%/ub0.001 | fee0.007、净0.116、quote12.30，不重复扣等值 |
| TR-16-T06 · V-07/12 X-24 | q0.123/price100/rs5%/uu0.01 | 毛12.30、费0.62、净11.68 |
| TR-16-T07 · V-07/12 X-24 | 恰整数费用单位、明确0费、精确跳点 | 只ceil一次，整点不加，0有完整证明 |
| TR-16-T08 · V-06/07/12 X-24 | q0.001/rb5%/ub0.001，净到账0 | 拒/受限，不缩量或猜单位 |
| TR-16-T09 · V-06/07/12 X-24 | quote0.01/rs5%/uu0.01或0.1 | 净0仅边界可，净负拒，其余保护须证 |
| TR-16-T10 · V-06/07/12 X-14/24 | 精确quote、显示舍入/epsilon、费用单位重复量化 | 原无损乘积与一次量化，资源不足受限 |
| TR-16-T11 · V-06/12 X-03/27 | 原B1000/quote980、旧占用与当前B变化 | 原消费980，可靠闭包才释放20，无补买/新流 |
| TR-16-T12 · V-06/07/09/12 X-04/24 | Q1.005/q1/C100.5/price110，尾量 | 完整保护9.5，实际收益按PF-23，尾量成本不丢 |
| TR-16-T13 · V-09/10/12 X-04/30 | 固定S、原T/F、后来策略/估值或更正 | 不重定价，原保护和PF-32独立证据 |
| TR-16-T14 · V-09/12/15 X-04/24 | Shadow本人部分持仓量价、原委托全成零成 | 可亏损且真实合法量价，不虚造流动性partial |
| TR-16-T15 · V-07/12 X-24 | 无成交、承接价、受限终结、预计收费 | 无Fill/fee/firstFill，闭包非假资金流 |
| TR-16-T16 · V-08/12 X-17/27 | 同SimObservationKey重复，另一目标后全成 | 唯一正常全成根，不能第二Fill/费用 |
| TR-16-T17 · V-07/08/12 X-24/27 | 同根费用同证据、异内容无后继、旧祖先 | 重复0、冲突保限制、旧祖先不回退 |
| TR-16-T18 · V-07/08/12 X-07/24 | 后来Market更正、改模型费率、历史partial | 保原实际当时合法证据，不补/抹旧Fill，真实异常核原根 |
| TR-16-T19 · V-03/12/14/15 X-06/11/17 | BT endExclusive、Shadow实际生效、ACK晚/重启 | 原businessAt一次保存，不倒填/重归桶 |
| TR-16-T20 · V-03/06/12 X-06/29 | 跨15m/上海业务日、首Fill/重复及成交额 | PF-15原firstFill/原实际Fill统计各自一次 |
| TR-16-T21 · V-05/08/12 X-03/27 | T-MERGE观察/订单/Fill/fee/待交/P登记故障 | 全成全败，不先推进进度/发布 |
| TR-16-T22 · V-08/12 X-27 | 已知全成但T-ECON未应用、独立资金工作 | P影响即时限制旧依赖，无零pending空窗 |
| TR-16-T23 · V-07/08/12 X-24/27 | PF-03原应用各写点失败/提交未知 | 原目标差额/实际投影/回执原子，查原根 |
| TR-16-T24 · V-08/12 X-08/27 | 应用成功ACK丢、原回执查回/ACK重复 | 准确原确认，经济差额0，不清新项 |
| TR-16-T25 · V-07/08/12 X-24 | 另一笔原费用错记0.62、原固定模型可靠证应0.61、旧重送 | +0.01、旧重送0，不重记净款/成本，不改前述正确量化 |
| TR-16-T26 · V-08/12 X-27 | 部分接收、P可靠承接未解、STALE/UNKNOWN | 仅可靠完整承接可结束运输，业务待核保留 |
| TR-16-T27 · V-06/07/08/12 X-27 | IOC零成/受限闭包、买全成仍持仓、卖有尾量 | 仅真实未用及容量条件，非ACK放槽 |
| TR-16-T28 · V-04/08/12/19 X-01/11/22 | 原合法旧观察→经济→正式输入，依赖未知 | 不借预期回款/同轮循环，必要前序/限制保持 |
| TR-16-T29 · V-12/18/19 X-22/31 | 共享1s实际证据、删除/缓存回收、GET/SSE/打印 | 原观察/事实/必要依据保持，只读无写/取数 |
| TR-16-T30 · V-05/07/08/12/18 X-03/08/27/31 | 全链观察→事实→影响→应用→ACK及各处故障 | 唯一原效果、真实未知保护、模拟真实出口0 |
| TR-16-T31 · V-07/12 X-24 | 固定模型原例，先成后核尾量 | 成交10、退出−0.5、合计9.5，无第二成交 |
| TR-16-T32 · V-06/12 X-27 | 同一模型两子运行或SH与REAL同币种 | 只改原虚拟域，真实账户读取和写出均零 |
| TR-16-T33 · V-07/12 X-27 | BT截止GTC未结，SH正常核撤成功 | 前者保原责任，后者实际核清再判，不强平 |
| TR-16-T34 · V-08/12 X-27 | 失败封闭、旧接续或重复消费 | 不补账，不跨封闭生效，不二次扣损 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-17"></a>

## TR-17 共同顺序、可靠进度及原责任核查

**P04正式用途补充：** 实际BT/SH各自原资格、BT同次执行/失败终结、SH恢复及最终封闭依据按[BT](#trading-backtest-execution)、[SH](#trading-shadow-execution)原七方法适用补充；历史删除独立[原删除参与](#trading-simulation-delete)，不清理活动责任。

**TradingSimulationApi.readExecutionProgress / reconcileOriginal / closeExecutionForEnd** 与原TR-14/15四方法组成最小实际模拟编排合同；原[TR-13](EXECUTION.md#tr-13)、[TR-14](#tr-14)、[TR-15](#tr-15)、[TR-16](#tr-16)实际事实/原权限及原交易经济不改。依据：[Trading/SIMULATION simulation-common-order](#simulation-common-order)、[Trading/SIMULATION simulation-checkpoint-recovery](#simulation-checkpoint-recovery)、[Backtest/EXECUTION bt-16](../backtest/EXECUTION.md#bt-16)、[Backtest/EXECUTION bt-20](../backtest/EXECUTION.md#bt-20)、[Shadow/EXECUTION sh-08](../shadow/EXECUTION.md#sh-08)、[Shadow/EXECUTION sh-13](../shadow/EXECUTION.md#sh-13)、[04-DEVELOPMENT p05-joint-verification](../../04-DEVELOPMENT.md#p05-joint-verification)、[04-DEVELOPMENT p04-verification](../../04-DEVELOPMENT.md#p04-verification)、[SYSTEM资源与恢复](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#transactions)、[R03](../../01-INDEX.md#joint-control)、[R07](../../01-INDEX.md#joint-history)、[R10 Backtest](../../01-INDEX.md#joint-backtest)/[Shadow](../../01-INDEX.md#joint-shadow)、[ST-46～51](../strategy/EVALUATION.md#st-47)。本功能只定义共同执行的实际顺序、可见原效果、可靠封闭与编排接缝；Backtest历史槽/数据集/任务及Shadow生命周期仍由各运行owner按 [BT历史槽](../backtest/EXECUTION.md#bt-16)、[BT数据集](../backtest/DATASET.md#dataset-contract)、[BT任务](../backtest/TASK.md#fixed-task)、[SH生命周期](../shadow/CYCLE.md#cycle-contract) 主定义。

<a id="simulation-orchestration-api"></a>

### 1. 最小公开编排闭环（同一TradingSimulationApi候选接口组）

| 实际方法 | 作用及边界 |
| --- | --- |
| acceptCandidate(SimCandidateAcceptance) | TR-14正常新自动Candidate接纳，原T-ACCEPT完整可靠建单；非恢复授权。 |
| readAcceptanceOutcome(SimAcceptanceRead) | TR-14只读原接纳/建单结果。 |
| observeTarget(SimTargetInput) | TR-15准确目标合法观察，Trading权威确定原订单集合及结果。 |
| readObservationOutcome(SimObservationRead) | TR-15只读准确原观察及关联事实。 |
| readExecutionProgress(SimProgressRead) | 准确scope及有证目标/原业务边界内，有界查询原Trading执行责任、实际已成阶段/未解范围及可靠证据；不推进历史或恢复。 |
| reconcileOriginal(SimOriginalCheck) | 仅真实已存在或确有可能效果的准确原操作/原根，沿TR-12/TR-03/04核查及合法原效果接续；不授新交易或生命周期许可。 |
| closeExecutionForEnd(SimEndExecutionInput) | 仅已获原运行owner合法结束/取消授权的Trading执行侧收口，区分BT截止保责任快照与Shadow全未结订单收尾；不改变运行终态、不释放活动资格。 |

本批在既有接口组增加下列三项实际候选能力，不另建公开接口组；原四方法定义不变。生命周期owner不需要读取Trading私表或调用REAL出口；不预建通用execute、任意写进度/改状态、批量本人撤单或恢复任务接口。
```java
SimExecutionProgress readExecutionProgress(SimProgressRead input);
SimOriginalOutcome reconcileOriginal(SimOriginalCheck input);
SimEndExecutionOutcome closeExecutionForEnd(SimEndExecutionInput input);
```

| 输入或结果 | 必要实际字段与语义 |
| --- | --- |
| SimProgressRead | scope/symbol、准确原固定条件/历史位置或实时业务边界、请求的实际原责任/阶段范围、必要期望修订及有界页/游标；不得裸ID/任意跨scope。当前活动责任读取与固定原截止证据分开。 |
| SimExecutionProgress | 同一有证实际截面及实际覆盖/完整性、原intent/request/SimOrder/观察/取消及待交和实际回执的必要身份/修订、已成/未成/未知、原处理边界及前序是否满足；分量明确影响与真实缺证。按需有界分页，游标绑定原scope/边界/截面修订，不拼后来头；读失败/缺页不是已证空集。实际P原经济结果/闭包可由合法owner读取准确原回执或实际公开经济依据，不复制账本。 |
| SimOriginalCheck | scope/symbol、原有证责任种类（接纳/建单、观察、原取消/关闭、原经济待交或ACK）、对应准确原业务键及必要原事实/证据/期望修订、原执行代次与允许本次核查的原资格；原未知键必须可由真实可能范围定位。恰一实际原责任；不得传新量价、新时间、任意目标余额、强制完成/释放或改授权。 |
| SimOriginalOutcome | 原可靠结局/完整原效果与实际未完后序、真实封闭及已成/已应用/已回执证明，或明确未知/受限；原读结果与核查动作分别表达，确证无旧效果不等于可新执行；仅有证的本次实际变化产生原回执。 |
| SimEndExecutionInput | scope/symbol、准确原结束或取消operation及已可靠原意图/授权/当前生效边界证据、执行代次/必要修订、原执行侧仍需收口范围；BT固定截止/取消位置或Shadow当前原周期，不信任客户端声明“已封闭”。BT失败及SH受损异常结束非本方法补账/撤清入口，原永久封闭与完整影响只供P04核定。 |
| SimEndExecutionOutcome | 原结束operation绑定的真实Trading执行侧收口结果/原身份、实际封闭范围及有证截止订单/余量/未清责任快照引用、原经济待交/回执与未决范围、必要事实和实际执行侧完整性；非运行结束回执或槽释放许可。BT保实际未完成GTC，Shadow正常收尾核全部必要未结执行责任；任何未证必要范围不报完整。 |

只读能力不隐式reconcileOriginal/closeExecutionForEnd，不补历史取数、重撮合、重算正式轮、写经济或清pending；服务端合法显式编排与GET/SSE/显示严格分开。后两命令均复用真实原键、既有原操作排他/锁序/事务及实际owner原权限，不引入新独立业务动作键来掩盖原未知；重复已可靠原结果只复用，原内容冲突保限制。同原结束操作的有界分段按真实未完原订单/取消/经济关联推进，不新建每单收尾任务表。Trading通过既有StrategyControlApi.readBasis(scope)核实际ControlBasis（准确scope/symbol、生命周期/控制、恢复与适用限制、应用/执行/控制代次、实际计划/栅栏及修订）；原候选/接管当前性仍由ST-50原recheckStrategyBasis按真实动作边界核，不以有旧单为由伪造Candidate。不用显示ControlView、旧读取结果替代最终原共同保护下的真实当前性。ControlBasis不能独自证明BT历史槽/固定输入、Shadow原运行owner结束授权或Trading实际旧观察集合。实际运行owner经允许方向提供可复核固定条件、真实历史槽/活动资格、执行代次、原结束授权与处理边界的共同保护：BT在T资源前调用 `StrategyBacktestLifecycleApi.lockBacktestExecution`（[Strategy/CONTROL strategy-backtest-lifecycle](../strategy/CONTROL.md#strategy-backtest-lifecycle)、[Trading/SIMULATION trading-backtest-execution](#trading-backtest-execution)）；SHADOW在原operation后、T事实前实际取P `lockShadowScope` 与S `lockShadowExecution`，复用同事务P保护（[Portfolio/LIFECYCLE portfolio-shadow-lifecycle](../portfolio/LIFECYCLE.md#portfolio-shadow-lifecycle)、[Strategy/CONTROL strategy-shadow-lifecycle](../strategy/CONTROL.md#strategy-shadow-lifecycle)、[Trading/SIMULATION trading-shadow-execution](#trading-shadow-execution)）。按原新RC及真实动作/成员/前序与原owner保护锁核；实际合同已定义，工程仍待验；不能由Trading反向依赖BT/Shadow或直接读其私表，也不以caller字段/hash/旧回执推定当前权限。实际跨owner锁核与同库参与能力不足时保UNKNOWN并报告，不新增通用授权/恢复平台绕过。

<a id="simulation-common-order"></a>

### 2. 共同正常推进及正式轮前序

按准确scope及固定计划组织有界工作，BT与Shadow各自编排，Trading只拥有实际执行。原轮计划anchor/interval/revision（新初始化默认15s、实际可配）、历史合法起止、symbol、执行代次不可凭普通恢复改写。时间无损UTC整数微秒，区间半开，源时点/接收/核验发布/实际顺序/处理时点/knownThrough/提交及ACK分别保留，不以单一时间戳证明顺序。逐秒观察不新增正式轮或按行情更新H/指标/机会。

| 顺序 | 实际owner/调用及可靠边界 |
| --- | --- |
| 1 原执行准入与位置 | BT/Shadow核准确原运行、固定条件、真实执行者/控制代次、合法时间/边界和实际未完责任；旧路径/结果未知先沿第6节核原身份。既有合法控制或结束生效优先按其实际先后，不按价格选择。 |
| 2 原合法旧单观察 | Trading以TR-15 observeTarget处理本位置已完成且实际可知、合法的目标；完整旧单实际集合按第3节稳定顺序，原事实及必要影响同T-MERGE可靠保存。未完成目标不先判缺，未知目标不提前封闭。 |
| 3 经济可靠前序 | Trading沿TR-16、TR-04交原待交，Portfolio PF-03可靠应用；准确已应用/未解分量及回执可证，实际需先处理的原观察/经济前序满足后才能固定依赖输入。已应用但ACK晚不等于未应用；未清影响不得用预期回款、旧可用额或假空集放行。 |
| 4 固定原正式输入 | 仅原合法计划点且控制/准入满足才由原owner组织Strategy.evaluate(RoundTrigger)；先核实际前序，再依ST-47固定一致实际Market/Portfolio/Strategy及控制/对象/轮初资金，实际未清影响按ST-47/49允许的独立性保真实缺证；原完整对象/必要结构不可信则不伪造成功轮。Shadow须有第4节真实固定/处理栅栏，BT固定历史位置。 |
| 5 原正式计算及提交 | Strategy唯一ST-48/49纯计算/最终短事务保存必要可信状态、实际关键行为、Candidate及原可信进度。R07普通轮不存完整普通判断、不强建每轮PREPARED；失败不回滚此前原已成Fill/经济、不以普通UNKNOWN冒称成功。 |
| 6 原候选接纳及其它原后序 | Trading经原可靠Candidate/合法原确认与TR-13/14原保护处理：后续可能是新建单、原R05接管取消、或有证拒绝/失效/待核；每轮最多一新BUY，保原旧份额集合，原新单只能消费建单后目标。已接纳不重新预占或再求价；无新同轮回款循环，不在取消/观察/ACK回调再次evaluate。 |
| 7 原可信进度 | 各owner实际提交对应原进度/回执与证据；编排只在本位置所需原阶段已可靠可证或按原合同可靠受限/封闭且未完影响有准确独立保护时更新自己可信位置。非最大时间/最近ACK；BT不能以“受限”跳过本应继续合法处理而尚待核的历史位置。 |

轮初本金只含实际固定边界以前可靠应用并完成原分类/资金保护的可周转本金。若固定前本金1000、原合法旧卖单回款500且可信归类可周转，则轮初可为1500；若回款在固定后或尚待核，轮初仍只用原可信1000，本轮B1200不能因后来回款放行/缩B。后到可靠事实仍即时按原根处理，不等下一轮或改轮初。固定后新仓不加入本轮EXIT；准确后续新合法轮再判断。不可将原T-ACCEPT或观察成功当已应用、已关仓或状态已更新。

<a id="simulation-historical-order"></a>

### 3. Backtest固定历史钟、稳定订单序及可信可比性

- 每子运行独立scope与原固定datasetId/正文/清单、合法半开测试范围、程序/模型/规则/费用及固定策略内容、实际计划与原资金。无真实历史接收记录用HISTORICAL_AVAILABLE_AT_CLOSE，不伪造LIVE序。按固定历史钟合并实际完成1s边界、正式计划点、原合法控制/取消及未完后序，依真实原业务先后推进；不能按机器处理速度、分块/缓存读取先后或排队等待改businessAt、跳秒/轮、提前用未来终值。非整桶起点不补前缀、不延后正式起点，不为指标预热向前读；输入保存损坏/适用缺证与样本不足区别。固定文件/队列/全程序单历史槽按 [BT数据集](../backtest/DATASET.md#dataset-contract)、[BT任务](../backtest/TASK.md#fixed-task) 及 [BT-16](../backtest/EXECUTION.md#bt-16)，真实执行者未证停止/旧路径未封闭或槽释放未知不放槽；实时必要业务优先，历史可靠边界等待/降速而非跳历史位置。
- 同一目标所有应合法观察的旧单由Trading从自己可靠事实按实际原目标边界确定（含原已有待核），不可由调用者选单。先固定原不可变稳定相对序；复用可证明跨相同固定条件复现的原身份键。候选逻辑组织：以原历史建单位置及原正式轮/subject的可复现来源身份与实际稳定业务序作排序依据，BT logicalBuy/share以其原创建/分配的可复现祖先和稳定子身份映射；simOrderId保原作用域唯一关联，但不可用新run随机UUID、DB插入时间、线程顺序、收益、方向/价格择序。若原现有身份不能证明相对序一致，P04须补实际稳定序证据（可随原request/观察既有记录保留，不新建排序账/队列；键比较的规范及版本必须固定，不依机器locale；同键冲突/顺序无法证明则待核，不回退用随机UUID择序），未证不宣称精确复现。排序不是新增跨份额利润或优先级产品策略；原ST-48/同share止损优先、唯一自动退出及共同资源互斥保持。仅合法独立旧单可共享同一1s证据；必要前序未清不得选后序有利单。
- 同目标有界分段可使用绑定原实际集合/稳定键/修订的临时续读位置，不以游标或页尾当处理完成；实际集合变动时核原目标时点归属、控制及真实前态，不能后来新单插入既定旧单全集，也不丢原未完订单。必要原观察结果及可靠影响/经济前序按TR-15/16逐原键核；阶段需要先处理前序经济时先可靠处理，不改历史时钟。不同子运行资源/结果独立，即使同任务及相同行情也不共享资金、状态、机会或许可。
- 同固定数据正文、策略/程序/模型、费用规则、计划及全部实际条件的独立可信完整运行应可复现；工程验证须比较完整实际订单/成交/经济及业务时点，改变顺序、分块、机器速度或无关run/运输ID不改变真实结果。发现差异须核实际原因/影响，已知错误结果不作可信成绩，不择盈利或改旧成绩；R07不保证逐轮定位。运行时仅BT-23同任务可信比较，不自动扫描旧任务。真实无交易/亏损非技术失败，独立可信项可继续。结果、队列、截止及引用见[BT-22/23](../backtest/RESULT.md#bt-22)、[BT-16](../backtest/EXECUTION.md#bt-16)、[活动引用](../backtest/DATASET.md#dataset-references)。

<a id="simulation-live-fence"></a>

### 4. Shadow真实可知性与最小可靠栅栏

实际目标完成、真实接收、核验发布及实际处理许可缺一不可。正式输入首次实际固定边界F不是计划点、墙钟到秒、收到消息、计算结束或COMMIT/ACK。沿MK-16真实LiveCutoff（evaluationAt,knownThrough,capturedAt,inputEpoch,acceptedSeq）及实际处理/控制序核准确目标。订单建单时序、合法目标完成及原当前保护先独立成立；源事件时间早、receivedAt早或后取历史不能补原核验/处理。

候选最小组织（C类；不是新时序服务）：原scope/control及实际Market发布边界下保真实先后；复用Strategy既有strategy_runtime的realtime_fence/closed_boundary/trusted_progress/pending_round及原owner的必要可靠处理边界、原Observation/控制/取消/事实回执证据；原owner各自维护自身数据，通过合法公开调用与原共同保护核一致，不共享可写私表。实际栅栏内容最少包括准确scope/symbol/原执行代次、控制/实际边界种类（正式固定、原处理/控制、确认断连/缺口/可靠封闭等）、实际覆盖/封闭范围及原目标/顺序和必要来源证据、适用原轮/operation与原可靠修订、未清原责任/引用。只在真实推进/封闭需要时更新既有可信头与原实际证据，不强制每个墙钟点/每轮生成永久PREPARED、逐秒栅栏表或第二轮账。

1. 门外准备实际合法需求/目标证据和必要资源，先处理已可合法处理旧目标和已生效经济。正式轮首次固定前在真实scope/控制及适用Market当前性保护下核原前序/完整性与实际发布边界；如果准备以来有新旧单合法前序或必要影响，未开始正式固定时先退出并处理实际前序，不能先固定后补旧经济。预读/准备不是正式LiveCutoff，实际固定必须用MK-16或MK-18原首次合法截取；同轮后续读取复用该截取，不偷换。短核只处理已准备的必要证据/头，实际无法短时取得/完整性变化则退出，不在门内大计算/历史页/网络/文件I/O。实际Market发布与原scope时序的可证短核接缝须工程证明；不能靠先读两个头时间接近推定原子边界。
2. 真实正式固定或真实处理/控制已形成过去封闭边界时，原owner通过既有实际可信头/原控制或事实的可靠提交保其最小实际证据；即使随后纯计算失败、正式提交未知或无关键历史，该过去边界也不得被后到观察突破。需要在正式结果提交前即封闭过去时，在原scope保护内由实际owner先可靠登记实际固定/封闭证据（不是ST-47纯准备私写，不是伪成功正式轮）；后续ST-49正常事务仍一次提交整轮实际效果。可复用已可靠的同边界原控制/处理证据，不重复写每个普通轮PREPARED。实际首次截取与可靠保护之间故障/新接纳竞争必须可核；若不能证明已登记或是否已发生固定，保原可能范围及限制，禁止继续放行，冷启动不以空字段推未发生。已有实际首次正式固定不得为了处理晚到秒移动F；若在实际固定时发现前序不齐，该轮不能以伪一致成功放行，原真实已成事实照存、封闭/待核按原实际证据，不回填其输入。未可靠确认的旧路径不能继续写、发布或推进。具体事务传播、字段/锁核及崩溃窗口留工程及P04，不扩Strategy接口组或另建持久轮生命周期。
3. 对目标结束后截至原对应实际首次固定F的合法观察，须证明实际接收、核验发布且可按真实原顺序先处理；已实际封闭过去的控制/处理边界同样有效。原固定输入实际knownThrough、合法内容覆盖截止及inputEpoch/acceptedSeq必须与该次真实截取对应；不能用较早源时点、相等墙钟时间或后来核验替代实际可知序，也不能人为改knownThrough把后来目标带回原轮。若目标在F时尚未完成，不提前判缺或封该目标未来合法处理；F封闭的是实际已到达且受该边界限制的过去，不用计划点覆盖未来。已提交普通HOLD/UNKNOWN同样保实际封闭证据，失败计算已有真实固定/控制/处理边界仍不可补插。缺可靠时序/封闭证据保待核，而非为了省事生成超时、正常零成或新目标。
4. PAUSED无实际正式轮不造F、空轮、500ms等待或固定超时；原合法在线旧单继续观察，其真实处理/控制栅栏仍有效。关方向仍RUN合法正式观察/H，暂停不新轮/H。合法短断连恢复不逐次Human审批，但缺口/断连的过去不可补；重启新自动判断独立门，详第7节。历史补证仅供未来合法当前基础及原已成事实核查，不倒填过去成交、H、指标连续状态、原正式依据或插值收益。
5. 连续范围可压缩保存真实已封闭边界及必要引用，但必须证明所有覆盖目标实际不可再插入、各准确订单结果/缺口及待核仍可追溯；不能只存max(acceptedSeq)、lastSecond或最后一次成功轮。R07不存普通完整判断，不删除必要实际订单逐秒观察和防迟到证据；未知范围不得被后续头覆盖。

| 静态时序夹具（目标[16,17)，合法建单及保护另核） | 结论 |
| --- | --- |
| 17.150已接收、核验、发布，真实原顺序允许处理，实际F=17.200 | 先合法旧观察与必要经济，再固定原正式输入。 |
| 17.150收到但17.210才核验，实际F=17.200 | 不补原过去；已证封闭则IOC受限/GTC仅未来。 |
| 17.250收到，实际F=17.200 | 同上；源时点较早不能替接收/核验。 |
| 17.150收到但核验/处理序不明 | 待核，不能从接收时间推合法观察。 |
| F=16.800，目标尚未结束 | 不提前判目标缺失或正常零成。 |
| PAUSED且无实际正式F，17.250合法收到并核验，原处理/控制尚允许 | 不凭计划17.200拒绝；按真实合法观察资格核，不是自动成交许可。 |
| 正式计算失败但实际F或其它真实处理边界已可靠封过去 | 不以失败或无关键轮记录重新打开过去。 |

<a id="simulation-control-order"></a>

### 5. 观察、取消、控制及固定止损接管竞争

取消申请到达、可靠原登记、实际授权仍适用、可靠生效、事实/经济闭包分开。沿[TR-11原取消登记](EXECUTION.md#cancel-transaction)、[TR-12](EXECUTION.md#closure-transaction)、[TR-13](EXECUTION.md#tr-13)同一准确simOrder/原责任与唯一未决取消排他，模拟实际本地效果只经原操作及TR-03/T-MERGE保存，不走REAL N1/外部响应或第二取消出口。

| 实际有证顺序 | 原处理 |
| --- | --- |
| 合法取消已可靠生效在先 | 原已取消余量不再撮合；原之前已成事实仍保留；后到旧观察不重开。 |
| 原合法全成观察先可靠成立 | 保原Fill/fee及经济待交，取消不撤销成交；有效余量已0不再造取消效果/假Fill。 |
| 同一实际业务边界无法证明二者先后 | 先判旧观察本来合法（目标已完成、实际可知/资格/保护均成立），合法则固定旧观察先、控制后；不能按X有利与否排序。 |
| 同边界本来不合法/未完成的观察 | 不能借平局规则先撮合；合法控制/取消仍按自身准确权限与真实依赖，缺实际先后/对象证据保待核。 |
| 无法证明是否同一业务边界、原事务未知 | 不套平局规则猜先后；排他核原观察、原取消及实际完整效果，保相关原资源。 |
| 普通暂停/关方向在先 | 拒相应新正式轮/新自动建单，原已可靠旧订单观察及独立本人/安全撤核按其原资格；不等于取消旧单。 |
| 真实应用/绑定/更正或结束竞争 | 原已成事实不倒推无效，未成旧路径按真实控制/保护/封闭限制；不改原价格/原费用或自动替代。 |

实际控制/取消本地生效在原scope/control与原订单排他及必要Portfolio资源保护下重核原授权、原当前性、目标和余量；门外准备必要事实/原保护及固定顺序，已有证前序依实际规则先可靠处理。不以锁获得先后或线程先后替业务原顺序；锁内不等待未完成秒/网络或长历史扫描，无法证明必要先后时退出待核。R05新接管登记须当前有效原Candidate及同share条件性替换，原已登记取消按其自身原固定授权、H02和适用当前性复核，不机械套新Candidate TTL，也不因重启/原失效获得新执行资格；PF-32确证原保护失效与本人单撤各自独立，不以缺证自动借权。原同目标只一未决取消，不用生命周期或不同授权标签覆盖未知取消。原取消仅处理原责任，不建替代STOP_LOSS、不先释放、不改S、不重算H。零成且真实basis未变保原适用阶段/触发（仍需H02）；有证经济实变且原责任核清后J04方案B新未激活阶段无H，新合法轮独立判断；全退出不再新卖。P/T不写Strategy H，原真实影响即时保护，不等待H写入。

<a id="simulation-checkpoint-recovery"></a>

### 6. 可靠进度、提交未知及原迟到路径封闭

复用[ST-51最小恢复证据](../strategy/EVALUATION.md#recovery-evidence)、[SYSTEM原操作核查](../../02-SYSTEM.md#operation-recovery)、[TR-12原责任关闭](EXECUTION.md#tr-12)、[TR-03/04](FACTS.md#tr-03)、[PF-02/03](../portfolio/ECONOMICS.md#pf-02)；可靠进度为实际编排owner的最小进度与原owner证据引用，非第二账本或恢复授权。BT在backtest_run内仅表达原固定身份、当前合法执行的可靠位置/阶段/进度和唯一执行身份，下一点按固定计划派生；真实原未完键及结果仍由实际owner保有；Shadow原周期与Strategy可信头/实时栅栏分别归各owner，必要原旧观察/取消/经济范围按原事实关联。

| 证据/阶段 | 最小必须可证 |
| --- | --- |
| 原运行/固定位置 | scope/symbol、固定历史dataset及条件或实际实时边界、原计划、真实控制及执行代次、原运行资格与修订；不换run/任务/配置/时间。 |
| 原观察阶段 | 该目标完整原应处理订单集合/边界及实际稳定序，实际各原Observation结局/缺口/未决、对应原订单/Fill/fee/待交及有证前序；已封闭目标不等所有订单均成交。 |
| 原经济阶段 | 原根/实际影响、经济目标/已应用范围/未解及可靠回执/ACK；原责任消费/确定未用/容量闭包可证，不用最高修订或某ACK代全部。 |
| 原正式轮阶段 | 原RoundKey、固定前态/适用输入及实际可靠状态/关键Candidate、真实原结局及必要原后序；普通成功轮可不保完整详情，旧封闭范围不证明每轮成功。 |
| 原接纳/控制/取消后序 | 准确原Candidate或原操作/请求/取消、真实原可靠集合或确证无效果及封闭；原旧尝试与原业务位置最终完成区别；未知保原可能影响及实际未完引用。 |

真实推进必须先证相应owner原原子集合完整成立，再可靠推进本owner的有证阶段；编排可靠进度可落后并核实际已成事实，不能领先；BT仅同一原合法执行内可续后序，进程中断仅核原结果及封闭，不恢复计算。跨owner无需强制一次全流程长事务：Trading原事实、Portfolio原经济、Strategy原正式提交及所属编排进度分别可靠；每次消费前核准确实际原回执/覆盖，必要影响不空窗，原进度更新亦须在原scope/执行代次及相同顺序保护下保存。进度读失败、旧值、未存pending或进程停止不证明未发生；实际可靠前序不足时保真实可能范围，不回滚账本到旧进度、不删半集合后重造。原关键实际证据必须可读；原历史数据删除仅在P04可靠合法释放真实引用后，且原实际业务证据/防重不丢失。

原提交未知核查（同一原有业务根，非新恢复命令权威）：

```text
protect(actual affected resources and original keys)
acquire original exclusion + necessary resources in SYSTEM order
if old transaction not concluded or exclusion unavailable: leave short gate; keep UNKNOWN
read exact original atomic result in fresh READ COMMITTED under exclusion
if proven committed: preserve it; reconcile original unfinished phases only if purpose and current execution permit
else if proven no effect:
    fence all actual late write / advance / publish / callback paths reliably
    if fence unproven: retain UNKNOWN
    else follow purpose-specific legal continuation; interrupted BT only closes as failed, never changes original business key
else: retain actual known/unknown effects and restrict dependent new work
```

原同库事务的实际结束、真实执行者停止或失去原推进能力及实际持久栅栏都须证明。旧SELECT、锁前查无、404、超时、心跳消失、interrupt/Future.cancel、租约到期或单纯增加generation不能证明无效果/封闭。避免持后序锁反取前序，长等退出共同短保护，有界后端按实际未决/新事实核查；无无限重试或普通GET/SSE触发恢复。原已可靠成功不可因为旧执行代次失效而拒收其已成事实；仅封后续旧路径，不清真实责任。未知阶段的保护保存本身失败/COMMIT未知亦须原键核查，冷启动按真实可能范围保守限制，不能假定空pending即安全。

| 原未知或落后位置 | 确证后接续（其它真实保护仍核） |
| --- | --- |
| T-ACCEPT可靠、调用结果丢失 | 复用原SimOrder/原时点/首目标及预占，不再建单。异常已接纳未建单沿TR-14/12有证封闭未用，绝不补时点或假建单。 |
| T-MERGE可靠，编排游标仍旧 | 核原Observation/Fill/fee与实际影响；不重撮合，不再生成Fill，仅续可靠未完经济。 |
| T-ECON可靠、ACK丢失 | 原PF-03 readEconomicReceipt及TR-04准确ACK恢复；同根同修订差额0，旧ACK不清新责任。 |
| 正式轮可靠、执行进度落后/原接纳未知 | ST-51读原轮及准确Candidate/Trading原结果；不再次计算H/指标或造候选，只核原未完后序。 |
| BT原历史阶段确证无效果且旧尝试已封 | 原同一合法执行、唯一原身份及实际历史前态仍可信才按原键续；若执行进程已停止，只按BT-20核原终态及失败封闭，不另授计算资格。 |
| Shadow原未成观察/正式点已错过或旧时序封闭 | 原过去不重演；IOC保持唯一目标按可靠受限收口，GTC仅未来合法秒，原旧未接纳候选不恢复。 |
| 任一原完整集合、前态、必要资源或封闭证据未知 | 保原未决及影响，不跳位置/释放资格/补账或擅自把责任归为正常零成。 |

P06-F01：TR-17 readExecutionProgress原实际完整范围增加原管理分配待证与实际新share初绑接续知识及可靠原创建/回执引用；只读，不推测完成。reconcileOriginal在原实际历史/实时合法gate及原业务键下仅续已证未完TR-04接续，执行进度不得领先必要初绑/管理前序，不凭ACK或后序游标判完整；已成观察、经济、绑定、正式轮不重做。正常结束沿原真实成员/已成事实、正常闭包、固定结果及实际封闭；不再适用管理须真实终结证据，不能以其掩盖未清经济/原操作。Shadow异常四条件与必要保留、P04-A01安全删除不改变；BT失败终结不补管理或经济，真实原写/回调及必要共享依赖永久封闭；原FINAL_SEAL同时核原接续所有写路径实际永久封闭，禁止晚到worker补绑旧run。

<a id="simulation-restart-and-end"></a>

### 7. 恢复三许可、生命周期执行侧交接

全程序重启保原固定条件、控制与真实资产/订单/费用、经济及原活动资格。先核实际数据/版本与原执行者、原可能范围、旧迟到路径及原必要事实；不将旧数据库/旧epoch、普通读结果或已连接行情当可交易。BT先核实际原终态/领取，已成终态保持；已开始而未可靠终结者按BT-20关闭全部写路径并失败终结，不续算或补账。可靠未开始且旧尝试已封的原队列可继续，已可靠取消范围不领取；未知原槽不释放。Shadow严格区分：

| 许可 | 全程序重启后 |
| --- | --- |
| 新自动正式轮及新自动建单 | 每准确周期须本人独立恢复确认、原START/主控/方向及全部实际保护；原失效Candidate/未完自动止损触发不复活，不补旧轮/H/止损。 |
| 原已可靠有效旧单观察 | 对应原单、事实、经济、真实处理栅栏及观察资格已核即可处理重启后新接收核验合法秒，不等新自动判断确认；IOC不换目标，错过原目标有证受限；GTC仅未来合法秒。 |
| 本人卖出/单张取消 | 对应准确份额/订单、实际经济及原独立许可已核，按TR-10/11本人预览确认；不恢复自动、不因未核其它对象一概放行，不借新自动许可代本人。 |

普通短断连按真实当前合法性恢复，无须每次本人重新审批，但不补已断连/封闭过去、不自动解除风险或未知。原暂停/方向不由重启自动改，普通关页/退出登录不结束周期/取消任务；Shadow后端正常退出不结束周期，BT后端退出停止已开始未终结的计算并按BT-20失败收口，均保真实原责任，不新增自动撤/平仓/划转。真实已成事实与恢复写许可独立。原已登记取消结果未知先核原操作，不以重启自动重新发送/建立新取消；Shadow原正常结束已可靠授权的实际未完收尾按原生命周期及本地合法权限续核，不把普通重启当新结束；BT只核已有可靠终态，否则按BT-20中断失败规则收口。

P04的实际运行结束/取消owner调用closeExecutionForEnd，仅本共同执行部分：

| 真实原场景 | 必须提供给编排owner的实际Trading证据（非最终结束） |
| --- | --- |
| BT到期或单项/整批原取消实际生效 | 停止准确原历史推进及新建单，核原控制/边界与已成合法观察/费用及后续应用；不越固定截止使用未来秒。原IOC若目标超截止/效果未明，依可靠实际封闭/待核按原责任表达，不假普通零成。保截止未卖仓/原未完成GTC及占用责任快照，不按Shadow伪撤清、强平或改原限价；有证执行路径封闭、实际经济必要事实及结果责任由Backtest按 [BT-19/20](../backtest/EXECUTION.md#bt-19) 及 [BT-22](../backtest/RESULT.md#bt-22) 收口，独立子项及引用不动。 |
| Shadow待START结束 | 原初始化/可能迟到START及未有可靠订单须证；无订单不造取消。P04封闭原启动/推进权限及自身单活动资格；Trading仅回实际无/待核执行责任。 |
| Shadow已START正常结束 | 原owner可靠封全部新自动/人工请求，先处理真实已成/合法优先观察，按准确原结束授权收尾全部未结自动/人工订单及原请求，真实未成交余量沿TR-11原本地单一取消/原操作排他及TR-12/16事实经济闭包；生命周期收尾是原已确认结束权限的执行侧，不新增普通本人批撤/第四类日常取消授权，不能绕原未知取消或自行扩大作用域。可靠已成事实照存，剩余仓不强平；未证任何必要取消、费用、应用或封闭则维持原待核，不称正常结束完成。 |
| BT中断或实际不可继续的技术失败 | BT-20核准确原终结身份、原已有结果、实际旧执行者/事务真实停止、全部写入/推进/发布/回调永久封闭及真实范围/必要共享依赖；T提供自身真实已知未知和封闭证明，不补观察、建单、撤清、经济或ACK，不要求虚拟结果完整。已成正常终态保持，未知封闭不放槽。 |
| Shadow受损异常结束 | 原四条件同时成立：旧执行者及原事务可靠停止；全部推进/恢复/观察/经济交付/ACK/控制回调及迟到路径永久封闭；完整已知/未知影响真实正文可靠保存；本人准确run/scope/资格/事实修订影响明确接受。原异常操作及同一终结/准确资格释放由 [SH-12](../shadow/EXECUTION.md#sh-12)、[SH-13](../shadow/EXECUTION.md#sh-13) 主定义；Trading仅提供本owner原封闭/事实与未解影响证据，不自动撤清/补账/删未知或用正常收口冒充已证经济。原正常结束未知先核原操作，已正常成功不被异常覆盖。 |

最终终态/固定结果与准确资格、活动引用释放由原BT/SH owner按 [Backtest/RESULT bt-22](../backtest/RESULT.md#bt-22)、[Shadow/RESULT sh-15](../shadow/RESULT.md#sh-15)、[03-DATABASE joint-atomic-sets](../../03-DATABASE.md#joint-atomic-sets) 在其可靠原子集合完成（原结束/异常提交未知不提前放槽/资格）；Trading不释放历史槽/Shadow活动资格、不写其它owner生命周期/终态摘要、不删数据集正文或共享需求；已可靠结束/永久封闭运行不可再推进、观察、自动补账/恢复或新增人工。已成事实/历史回执只读保存，异常终止仍有经济未知必须明确保留，不因结束生成新的经济根或清责任，不影响其它scope/REAL/E05。旧原结果不随当前市场估值重算；实际终态估值/未知及完整结果由BT-22/SH-15主定义；历史删除按[P04-A01](#trading-simulation-delete)独立，不再执行终结。普通历史只读不恢复，必要数据引用、实际键/原依据及未知按R07/R10保留；不引入跨用途排名/认证、自动晋升或Shadow另存数据集。

<a id="simulation-business-time"></a>

### 8. 原businessAt、统计与轻量化

TR-16实际Fill可靠保存原businessAt：BT为固定历史钟中实际合法生效边界，通常完整目标endExclusive；Shadow为Trading按原实际合法处理顺序形成事实的生效时刻，不倒填sourceEventAt/receivedAt/目标结束或以后T-ECON/ACK/重启。原时间与实际生效序、源精度、业务日归属可核；时间回拨/同刻无序缺证时不造确定顺序。firstFill由PF-15按原logicalBuy首个正成交一次确定，冷却、15m桶及滚动机会、成交额/日统计按原业务时点及真实原根，重复原应用/ACK不增加机会。J04旧责任冻结/可靠新阶段及H01/H02保持，逐秒观察无策略状态推进。NAV/收益、完整成本与资金分类由Portfolio唯一计算，不将模拟观察值当已实现收益或恢复风险许可。

例：目标[16,17)，BT合法全成businessAt=17.000000；Shadow实际合法生效17.180000，则分别保原值，不改成17.250000的ACK。实际上海午夜前最后一微秒与次日首微秒按Asia/Shanghai不同业务日；15m桶右端归下一半开桶。冷却仅原firstFill时间，恢复不重复入账；必要历史更正按原可信前序和PF-03差额，非重演过去正式轮/观察。

最小数据：复用原SimOrder/Observation/Fill/fee/原取消/经济待交及回执、Strategy原必要可信头、BT可靠执行进度/Shadow原周期资格及实际必要回执/证据，保准确原根、真实值/可读引用、已知/未知及封闭范围。不新建每秒任务、永久每轮PREPARED、通用事件/时间/恢复平台、第二撮合/资金账、重复完整数据集/策略/经济账本或每币种/订单线程。兼容公开行情/不可变证据可共享，状态/权限及资源归属不共享；各模块只经现有依赖方向，不能以common/infra隐藏反向业务依赖。实际有界锁/页/工作/证据资源按SYSTEM/R06；实时必要业务优先，独立无关范围可继续；基础设施实际共同故障按真实影响限制，不许用隔离假设忽略DB/进程/共同资源故障。真实私有调用、Account、REAL门/Claim/Permit/发送H为0；J08真实来源获取公开接缝、targetCapacity=0及全部原工程待验继续开放。

### 9. 验收（全部NOT_EXECUTED）

| 编号及原联合覆盖 | 夹具/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-17-T01 · V-12/18 X-07/31 | REAL/错scope/symbol、BT父任务、错调用owner | 拒跨域/归属，真实私有/门/Claim/Permit/发送H0 |
| TR-17-T02 · V-04/12/13/15 X-01/11/22 | 旧观察→实际经济→固定→正式提交→接纳 | 各原owner真实前序/原可靠效果，无逐秒第二轮 |
| TR-17-T03 · V-03/04/06 X-03/06 | 轮初1000、B1200、固定前/后回款500 | 只用原可信轮初分类，后回款不增旧轮资格、不缩B |
| TR-17-T04 · V-04/08/12 X-01/11/27 | Fill已存/经济未知、已应用ACK晚、其它pending | 实际分量及原影响，旧资格不漏保护，不全局猜冻结 |
| TR-17-T05 · V-04/12/13 X-07/10/11 | 固定历史非整桶、无历史接收、未来终值 | 原合法历史时钟/起点，不预热/造LIVE序或读未来 |
| TR-17-T06 · V-12/14/19 X-11/12/22 | 机器慢、分块/资源竞争、真实业务优先 | 历史可靠位置等待，不跳秒/轮或改业务时间 |
| TR-17-T07 · V-12/13/14 X-11/17 | 同目标多独立旧单、随机新run ID、线程反序 | 可复现固定相对序、完整集合，不择有利单 |
| TR-17-T08 · V-06/12/19 X-17/22/27 | 同资产互斥、前序待核、分页集合变化 | 保必要前序和准确实际集合，不漏未完或后序插入 |
| TR-17-T09 · V-12/13 X-11/13/14 | 相同固定条件A→B/B→A、慢速/分块/独立完整执行 | 可信结果不随无关ID/处理速度改变，独立经济 |
| TR-17-T10 · V-13/19 X-13/21/22 | 工程测试完整同条件独立执行结果差异、普通轮详情精简 | 核真实完整条件/订单/经济差异及原因，不仅比较余额/hash；已知错误不作可信成绩，不择盈利/改旧值 |
| TR-17-T11 · V-12/15 X-07/17 | 17.150已核验处理合法 vs F17.200 vs 17.250才收到 | 前者合法前序；后者不补过去，IOC原目标/GTC未来 |
| TR-17-T12 · V-12/15 X-07/17 | 17.150收到17.210核验、相等时间但接纳序/epoch不符、处理序不明 | 晚核不可补；按真实截取/顺序证据，缺先后待核，不以receivedAt授成交 |
| TR-17-T13 · V-12/15 X-17 | F16.800，目标[16,17)未完成 | 不提前判缺/零成，不封未来合法目标 |
| TR-17-T14 · V-04/12/15 X-01/11/17 | 首次实际固定前出现新合法旧观察/影响 | 先可靠前序再固定；若已实际固定不得移动F/补旧输入 |
| TR-17-T15 · V-04/12/19 X-01/08/17 | 真实固定后计算失败、普通HOLD/UNKNOWN、无关键轮记录 | 实际封闭不失，普通详情精简不等无原效果 |
| TR-17-T16 · V-08/12/19 X-08/17/22 | 截取/栅栏保存间崩溃、发布代次变、时钟回拨 | 原真实边界/可能范围保限制，不凭新头/空pending放行 |
| TR-17-T17 · V-09/12/15 X-05/17/18 | PAUSED无实际轮、在线合法旧观察与控制 | 不造计划墙钟F或固定超时，不停独立合法旧观察 |
| TR-17-T18 · V-12/15 X-17/18 | 短断连、历史补证、实际封闭过去 | 仅未来合法基础，不补过去Fill/H/正式轮 |
| TR-17-T19 · V-05/09/12 X-03/17 | 取消可靠生效先/合法观察可靠先 | 实际先后，原已成事实保留，取消余量不成交 |
| TR-17-T20 · V-05/09/12 X-03/17 | 同一业务边界先后未知，观察本来合法 | 固定合法旧观察先，不按盈利/价格择序 |
| TR-17-T21 · V-05/08/12 X-03/17 | 同边界观察未完成/无资格，或同边界本身未证 | 不借平局撮合，原权限核查/待核 |
| TR-17-T22 · V-05/09/10/15 X-04/05/30 | R05原登记前后、H02/控制/切版变化 | 新候选与已登记取消独立，原失效不复活，不重算S |
| TR-17-T23 · V-06/07/10/12 X-04/27/30 | 原取消零成或真实basis实变、费用/尾量未知 | 原闭包及J04阶段、适用trigger/新轮，非自动替代 |
| TR-17-T24 · V-05/08/12 X-03/08 | 同目标两取消/观察并发、COMMIT未知 | 唯一原未决取消，核同原键/完整结果，无第二出口 |
| TR-17-T25 · V-03/12/14/15 X-06/11/17 | BT17.000000、Shadow17.180000、ACK17.250000 | 原合法businessAt各自保存，不移到ACK或下轮 |
| TR-17-T26 · V-03/06/12 X-06/29 | 跨15m桶及上海午夜、firstFill/重复ACK | 原半开归属，首成交/真实成交统计一次，不按观察数 |
| TR-17-T27 · V-04/08/14 X-01/08/11 | 执行进度领先/落后、缺页/最新头 | 领先拒，落后核原已成后序，不回滚账本/猜空 |
| TR-17-T28 · V-05/08/12 X-03/08/11 | 原接纳已成ACK丢、异常已接纳未建单 | 复用原单/首目标或原有证关闭，不补建/重复预占 |
| TR-17-T29 · V-08/12/14 X-08/11/27 | T-MERGE后崩溃，原观察游标旧 | 查原结果/待交，唯一Fill，不重撮合 |
| TR-17-T30 · V-07/08/12 X-24/27 | T-ECON成功ACK丢/新修订 | 原回执、重复差额0，旧ACK不清新项 |
| TR-17-T31 · V-04/05/14 X-01/08/11 | 正式轮已成但原后序未完、普通轮无详情 | 原轮成功不重算，原后序核实际结果 |
| TR-17-T32 · V-04/05/14 X-01/11/12 | BT原尝试无效果且封闭、历史点未最终完成 | 同一原合法执行且前态可信才同键续；原进程中断仅终结，非换run/代次/跳点 |
| TR-17-T33 · V-05/08/14/19 X-08/11/12 | 锁前查无/超时/心跳/interrupt/旧事务未结 | 保未知、同排他新RC及实际封迟到，不放槽 |
| TR-17-T34 · V-09/12/15 X-05/17/18 | Shadow重启新自动恢复与已核旧单观察/人工 | 三许可独立；不补旧成交/轮/H，不复活旧Candidate |
| TR-17-T35 · V-05/12/14/15 X-11/18 | 重启旧取消意图、普通关页/退出登录/短断连及BT进程停止 | 原取消范围保持；普通展示或短断连不终结；BT已开始未终结的进程停止后失败，SH原重启规则保持，无新增撤单或自动恢复 |
| TR-17-T36 · V-12/14/18/19 X-11/22/31 | readExecutionProgress分页/错截面/读失败/GET/SSE | 准确覆盖/未决/原回执，只读无恢复、执行或取数 |
| TR-17-T37 · V-05/08/12/18 X-03/08/31 | reconcileOriginal原身份、同键/异内容、任意新量价 | 仅原合法核查/续原效果，异内容冲突，非新交易 |
| TR-17-T38 · V-12/14/17 X-12/19 | BT到期/取消、跨截止目标、未卖仓/GTC | 截止封闭/原责任快照，不未来秒、伪撤或强平 |
| TR-17-T39 · V-15/17 X-15/19 | Shadow待START结束及迟到START、单活动资格 | 核真实原初始化/无订单/封闭，不造撤，不提前释放 |
| TR-17-T40 · V-12/15/17 X-17/19 | Shadow正常结束、自动/人工全部旧单/经济未知 | 原权限收尾，既成事实保留，未证不正常结束/强平 |
| TR-17-T41 · V-14/15/17 X-12/19 | SH异常四条件任缺或正常结束未知/已成功；BT中断失败及原终结未知 | SH原四条件保持；BT真实停止/全写永久封闭及共享依赖可证即失败终结，不补账；两用途未知不放资格、不覆盖已有可靠终态 |
| TR-17-T42 · V-13/17/19 X-12/21/23 | 运行结果/数据正文删除引用、缓存/历史清理 | 保原实际证据/墓碑及真实必要依赖，不删未封闭引用或新造账；可靠失败且永久封闭的专属虚拟结果可依法删除 |
| TR-17-T43 · V-12/14/15/18/19 X-12/15/22/31 | 多symbol、三用途、共享行情/资源、DB共同故障 | 独立业务及真实共同影响保护，无真实出口/跨scope释放 |
| TR-17-T44 · V-04/05/08/12/14/15/17/19 X-01/08/11/17/19/22 | 全链合法观察/经济/轮/建单/取消/进度/同次执行防重、SH恢复/结束与故障 | 各原子集合/边界/原回执贯通，未知保原责任、无重复效果；工程待验 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="j07-joint-closure"></a>

## J07 整体联合收口（TR-13～17）

J07-1原[R05接管](EXECUTION.md#tr-13)与本文件TR-14～17共同构成实际编制闭环。原四批功能及全部原验收、固定V3共同模型、R01～R10、J04方案B及PF-32方案A保持；TR-13原完整正文不迁写成本文件第二主定义。J07整体静态自检PASS_WITH_NOTES，非Human本批认可、Codex独立审核、P03正式迁移或任何工程验证。

| 原功能/职责 | 真实主定义及联合边界 |
| --- | --- |
| TR-13 R05接管 | 原固定S/H01/H02、ST-45与PF-10条件并集、PF-33/37实际分量、原同share三类取消授权/N1或模拟本地取消、原可靠闭包后新轮；原假设不预占、不自动换单。 |
| TR-14 建单 | 固定模型、合法此前完成1s提交参考，原T-ACCEPT同事务SimOrder/首目标/PF-38及原回执；异常无建单/未知不补时点。 |
| TR-15 观察 | MK-13/16合法准确目标、零成交/缺证/未知分离、IOC唯一目标、GTC未来合法秒、原限价、全成/零成、原观察/保护/责任。 |
| TR-16 事实及交付 | PF-27固定精确费用，唯一正常全成原根及实际businessAt，TR-03/PF-02同事务影响、TR-04/PF-03/T-ECON及原ACK、真实未用与容量闭包。 |
| TR-17 顺序/恢复 | BT固定历史钟/可复现稳定序，Shadow真实可知/处理栅栏、同边界原合法观察先、原实际前序/可信进度/未知封闭、三许可及执行侧结束接缝；P04主定义生命周期。 |

### 原验收覆盖联合映射

下表是原验收/本阶段实际验收的定向联合映射，不增加编号、不计作额外测试，保原[DEVELOPMENT](../../04-DEVELOPMENT.md#open-items)及[04-DEVELOPMENT p04-verification](../../04-DEVELOPMENT.md#p04-verification)、[04-DEVELOPMENT decision-verification](../../04-DEVELOPMENT.md#decision-verification)全部适用预期和禁止结果。原阶段后续设计已正式落实；实际来源或工程责任继续开放。

| 原联合覆盖 | 已编制实际验收映射 | 仍需联合实证 |
| --- | --- | --- |
| V-09/10、X-04/30 固定S/H01/H02/同share替换、原阶段 | ST-43-T06/T08、ST-44-T01；TR-13-T24/T31；TR-14-T14/T15；TR-15-T16/T22；TR-17-T22/T23 | PF-33真实原责任投影、取消与真实闭包、J04阶段，J08及P04 |
| V-05/06/08、X-03/27 同原接纳/容量/取消/未知 | TR-05-T06/T08、PF-38-T01/T02、TR-12-T18；TR-14-T22/T27/T28；TR-15-T27/T28/T29；TR-16-T21/T23/T27；TR-17-T24/T28/T33 | 真实同库事务传播、排他、故障、原未用及容量；targetCapacity=0仍开放 |
| V-12、X-07/17 完整1s/首目标/close/零成交/缺口/顺序 | MK-13-T04、MK-16-T06、MK-18-T04；TR-14-T17/T18/T20；TR-15-T03/T06/T07/T11/T17/T18/T24；TR-17-T11/T12/T13/T19/T20/T21 | 实际1s/零成交独立证据、Shadow真实固定/处理及取消边界 |
| V-07/08/12、X-24/27 固定费、原事实/一次经济 | PF-27-T12、TR-03-T02、TR-04-T02、PF-02-T01、PF-03-T01/T09/T13；TR-16-T04～T09/T21～T26；TR-17-T29/T30 | 精确费用/原模型、唯一根、T-MERGE/T-ECON/ACK实际故障 |
| V-03/04/12、X-01/06/11/29 正式前序/业务日/firstFill | ST-47-T03/T15、ST-48-T02/T14、PF-15-T01；TR-16-T19/T20/T28；TR-17-T02/T03/T04/T25/T26/T31 | 真实时序/经济/轮边界、可信状态、机会及实际业务时间 |
| V-13/14、X-10～14/23 BT固定条件/历史槽/当前合法执行及确定性验证 | MK-16-T01/T06、ST-47-T05/T07；TR-14-T08/T19/T30；TR-15-T10/T25/T31；TR-17-T05～T10/T27/T32/T33/T38/T42 | P04实际数据集/任务/槽/引用、固定前态、真实可复现排序 |
| V-15/16/17、X-15～21 Shadow控制/恢复/固定本金/终结 | ST-20-T05、TR-11-T26、PF-12-T07；TR-14-T06/T25/T26；TR-15-T21/T23/T24；TR-17-T17/T18/T34/T35/T39～T41 | P04单活动资格、初始化/START、三许可、A05固定本金、终结及原四条件 |
| V-18/19、X-22/31 隔离/资源/保留/只读 | MK-10-T01/T04、TR-01-T04、PF-03-T13；TR-14-T01/T32/T33；TR-15-T01/T30；TR-16-T29/T30；TR-17-T01/T36/T37/T42～T44 | 实际公开编排/来源能力、三用途真实出口0、有界资源/安全留存；E05/J08/J09/10/P04～05 |

P04后续执行接缝明确保留：BT数据集正文/清单/引用/统一队列及全程序单历史槽、子运行固定条件/程序/评估计划及确定性顺序、可靠进度、取消/失败终结及结果；Shadow每symbol单活动资格、初始化/START、真实运行控制/恢复三许可、应用/资金调整及原单合法观察、正常/异常结束与终态/资格释放。实际编排owner证据与原scope短保护、Market独立零成交投影、真实时间/PG事务、共同资源及安全留存未获工程证据前不得声称已实现或放行。J08真实Account来源获取公开接缝不因共同模拟编制收口而关闭，targetCapacity=0原规则核对继续开放。 以上为J07当批历史接缝清单；现行BT/SH生命周期和共同模拟已完成设计验收，AC-05实际来源获取公开接缝已定义，targetCapacity取值按Human确认J09 A-01（新配置正整数最小1，历史兼容及实际表示仍待验）。见 [Backtest/EXECUTION bt-16](../backtest/EXECUTION.md#bt-16)、[Shadow/EXECUTION sh-08](../shadow/EXECUTION.md#sh-08)、[Trading/SIMULATION trading-backtest-execution](#trading-backtest-execution)、[Trading/SIMULATION trading-shadow-execution](#trading-shadow-execution)、[Account/SOURCE ac-05](../account/SOURCE.md#ac-05)、[Portfolio/POSITION j09-a01-capacity](../portfolio/POSITION.md#j09-a01-capacity)。全部工程NOT_EXECUTED。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="closure"></a>

## 本批自检与开放责任

J07-1及J07-1-N01～03已获Human认可（实际基线 d0a3bb92555076dd8354e296fe60ee29a1685c5b）；J07-2新增TR-14一功能34验收、候选公开Java一组两方法，P03累计53功能804验收/18候选HTTP/5组15已编制候选公开Java方法。原770验收、原TR-05～13及J06整体、P02原539验收与全部旧NOTE不改，均NOT_EXECUTED。静态自检PASS_WITH_NOTES，非Codex独立审核、J07-2当时Human验收或工程验证。 Human已正式认可J07-2及完整专项复核PASS_WITH_NOTES、实际同步（794bf9922348b124d68854025106be2dd1a66daa）、J07-2-N01～03及跨秒建单/公开编排资格/精确量化补充验证责任；原TR-14完整正文及34验收逐字保持。

| 编号 | 保留的实际待验 |
| --- | --- |
| J07-2-N01 | 固定模型/规则/费用实际来源和兼容、SIMULATION_REFERENCE完整性/时效、固定历史与Shadow实际参考、精确量价/保护须工程证据；未证不启新路径。TR-15/16落实观察/费用事实。 |
| J07-2-N02 | T-ACCEPT/SimOrder/PF-38同库原子集合、建单生效时点/整数边界/跨秒/回拨、控制竞态、唯一键/异常半集合与TR-12闭包须PG/故障实证；静态夹具非时序证明，targetCapacity=0开放。 |
| J07-2-N03 | TradingSimulationApi两方法实际调用、P04编排资格/固定条件/执行者及共同保护公开证据、J07-3/4观察/交付/业务时间/恢复与P04终止生命周期、R03/R07/R10、三用途隔离及有界资源须证；J08实际来源获取公开接缝、E05/F05及原待验保持。 |

J07-3新增TR-15/16两功能62项验收（32+30），现有TradingSimulationApi增加两候选方法，不增接口组；P03累计55功能866验收/18候选HTTP/5组17已编制候选公开Java方法。原804项P03及539项P02验收与各原合同/NOTE保持。静态自检PASS_WITH_NOTES，实际重新统计P03 55功能/866验收及P02 539验收编号唯一，原TR-14正文及34验收/3NOTE逐字一致、原其余770验收及原539验收所属文件Blob不变；本批278次V/X编号（33个不同ID）及61项相关原验收存在核查，SIMULATION46与WORKFLOW171处行内相对链接（31目标文件），原14个WORKFLOW显式锚点及210个展开保护标识保持（新增3NOTE）；精确有理数48项静态断言通过（9个判价、9组费用夹具及未用/尾量/差额等），非工程执行。候选完整Git Tree只变两文件、其余197份含29份V4保持。非Codex独立审核、Human本批验收或工程验证。

| 编号 | 保留的实际待验 |
| --- | --- |
| J07-3-N01 | MK-10/13/16/22实际目标证据/需求/固定读取及真实零成交、无价与缺证区分、IOC唯一目标/GTC后续合法秒、真实适用性/封闭、原观察稳定顺序及两项公开调用、实际来源/资源边界须工程验证；TR-17/P04落实真实时序及进度，不以最大游标或假可知放行。 |
| J07-3-N02 | 固定原量价及完整资源/原保护、精确模型费/单位/零值/跳点与净额、同原观察/全成唯一根、T-MERGE及PF-02同事务/未知、实际PG锁/故障须证；不以新模型、后到行情或异常partial补旧Fill，不增第二经济/释放入口。 |
| J07-3-N03 | TR-04/PF-03原可靠交付、T-ECON原分量及原未用/容量闭包、真实回执/ACK与无空窗、原businessAt/firstFill/正式前序、J04阶段、TR-17/P04可信恢复/终止及三用途隔离、真实资源/性能/安全留存仍待验；J08实际来源获取公开接缝、targetCapacity=0、E05/F05及原待验保持。 |

J07-3成果、自检PASS_WITH_NOTES及实际同步（96a068e3b1f07b538e4e12d9234a4676d6a96443）、J07-3-N01～03已获Human正式认可；其62项验收、原TR-14～16完整正文及原6NOTE逐字保持。

J07-4新增TR-17一功能44项验收，现有TradingSimulationApi新增三候选方法；J07整体TR-13～17五功能172验收（32+34+32+30+44）、一组7模拟公开Java方法，无新增HTTP/SSE或独立表。P03累计56功能910验收/18候选HTTP/5组20已编制候选公开Java方法，原866项P03及539项P02验收保持，全部NOT_EXECUTED。J07-4及J07整体联合静态自检PASS_WITH_NOTES；实际重新统计P03 56功能/910验收及P02 539验收编号唯一，原866项P03验收逐字保持、原TR-14～16正文/96验收/6NOTE逐字一致、原539验收所属Blob不变；本批256次V/X、J07全部861次V/X编号引用（47个不同ID），联合8类映射展开129项验收ID实际存在；SIMULATION69、WORKFLOW185处行内相对链接（31目标文件）全部有效，原14个WORKFLOW显式锚点与213个展开保护标识保持（新增3NOTE），SIMULATION原22锚点保持且累计32唯一；46项独立合成逻辑/时间/边界静态断言通过（含10个实时边界、5个取消先后、7个原结果续接、三许可、异常四条件、稳定序/资金/业务时间/检查点及执行侧收口），非工程执行；完整候选Git Tree只变两文件、其余197份含29份V4不变。非Human本批认可、Codex独立审核或工程验证。

| 编号 | 保留的实际待验 |
| --- | --- |
| J07-4-N01 | BT固定历史钟/原稳定可复现序及原槽/条件/前态证据，Shadow首次实际固定、真实接收核验处理及控制栅栏、跨秒/回拨/失败计算/断连、同边界取消与观察及原businessAt/firstFill/正式前序，真实时钟、Market及原scope保护/并发须证；保J07-2/3原时序和模型责任。 |
| J07-4-N02 | 原观察/经济/正式轮/接纳/取消各原子集合、实际编排进度不领先、同原排他/新RC/迟到路径封闭/未知范围及原有界核查、7项模拟公开能力及P04实际owner资格/固定证据/事务接缝须实证；不把旧尝试封闭当历史点完成、不将恢复查无变新交易许可。 |
| J07-4-N03 | BT截止保原GTC/余仓与全程序单槽/确定性工程验证、失败永久封闭，Shadow单活动周期、独立三许可、正常全未结责任与异常四条件及终态/准确资格引用释放、实际资源/安全留存、J04及R05真实闭包、三用途隔离与全部工程验证仍P04及后续；J08实际Account来源获取公开接缝、targetCapacity=0、E05/F05与原全部待验保持。 |

继承J07-PRE-N01～08、J07-1～4各3NOTE、J07-2专项复核补充责任、J06各批15NOTE、J01～J05、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、R01～R10、P01/P02 HUMAN_PASS。未运行Java/PG/模拟引擎/真实行情、账户、故障或性能测试。无新增A/B事项、R11、HTTP/SSE、第二撮合/恢复平台、独立模拟任务表或第二账本。J07整体待Human认可，不自动启动J08编制前核查或编制、Codex、正式迁移、P04或代码。

<a id="trading-backtest-execution"></a>
## TR-14～17附属｜Backtest真实历史资格、稳定序及终结

1. SimCandidateAcceptance/SimTargetInput/SimOriginalCheck/SimEndExecutionInput增加实际BT窄资格依据{taskId,slotGrantRevision,executionEpoch,gateRevision,原固定条件/position/phase及原动作身份}（BT条件必填，Shadow原合同不变）。真实固定ModelBasis/HistoryInput实际值及证据仍原要求；不能由调用者指定成交集合/量价、虚假已核清或slot owner。原操作排他后，在T资源前实际调用StrategyBacktestLifecycleApi.lockBacktestExecution核S真实同事务窄grant及当前性：acceptCandidate只当前POST原轮已成原Candidate，observeTarget仅已准入OBSERVE准确目标或BEGIN_CLOSE时原明确允许的同边界合法旧观察；原止损接管及独立原责任关闭依实际POST/原合法原责任，reconcileOriginal只在当前合法执行及正常收口许可下续原效果；失败仅核真实已有结果及封闭，无原后序写许可。原已可靠原回执只读/可复用，不能授新资格。实际最终T-MERGE、T-ACCEPT、观察、取消/接管、原待交/ACK及所有迟到写/推进/发布均同一S门内最终核原epoch/phase及T实际范围、P原保护；独立T-ECON应用由P自身实际资本/封闭门保护。正常当前执行/关闭不拒已可靠事实，合法未完交付继续至永久封闭；BT中断/失败不再应用或补ACK，保原实际未知；全部实际入口核当前失败关闭或SEALED，不新观察、补账或写ACK。无T→BT依赖、第二slot或新的可重放permit。
2. 稳定业务序在原请求/SimOrder/原观察实际证据中保可复现原祖先键，原稳定业务序比较按任务固定规则版本：历史buildAt、原RoundKey scheduledAt、BUY_SLOT固定或EXIT原logicalBuy创建RoundKey/BUY_SLOT与share稳定原分配祖先/子序、原接管来源/类型及必要稳定子身份；数值按无损整数、字符串规范固定字节序，不依赖locale或随机ID。T真实旧单全集及前序由自身可靠事实确定，B不能挑单；S/P生成原稳定身份证据随原业务记录（不新增排序表），同键冲突/未知待核。原SimOrder/Fill唯一业务根及原请求/固定配置引用不变。后序消费原Candidate集合的顺序同该稳定祖先规则；原H01/H02/止损优先及原共同资源保护保持。
3. readExecutionProgress保既有只读语义，增加实际最终核查模式CHECK_LOCKED（仅B同库短事务，在原S真实gate锁之后、P前），核原准确目标/范围/固定epoch、实际旧单成员/原观测/请求/取消/交付/ACK实际完整性及真实修订；在自身真实范围/成员保护内返回原可核证据，不能靠页数、最后游标、最大修订或调用者列表证明全体。门外原有界read准备，最终按真实完整成员/头复核，不做长扫描。此模式不推进、恢复、生成新观察或放槽。B推进可靠进度时只消费真实已成或合法已证封闭的必要阶段。
4. closeExecutionForEnd保持原BT截止责任快照与Shadow收尾差异。BT输入仍phase=DRAIN_ORIGINAL / FINAL_SEAL，准确原终结键、实际正常/失败结果性质、真实到期/取消/中断/技术失败依据、原实际gate及范围。正常DRAIN_ORIGINAL只处理同一次合法执行已成/原合法同边界责任及必要交付，关闭新执行，保原GTC/占用及真实IOC截止知识，不强平、不造取消、不提前清P责任；失败DRAIN只限制所有原新写/推进，核实际旧路径及原结果，不产生模拟新效果或补账。FINAL_SEAL仅BT-20最终同库短事务，S原gate已可靠Closing并在本事务锁核永久封闭（复用本次S早序及原终结键、真实SEALED待提交分量）；正常核T完整成员/必要经济运输闭包，失败核实际原成员/真实范围、旧事务及所有写/回调可靠停止并可永久封闭、必要共享依赖与原真实已知未知，不要求虚拟经济核清。保存T原执行侧封闭、实际截止/原事实及未清范围与回执，复用原trading_sim_coverage及原事实，不另建终态权威。实际可靠成功依外层BT/P/S/T同事务；不得独立COMMIT、放BT槽/引用、清经济或改原事实。原执行关闭/真实归属或必要共享依赖不证维持UNKNOWN，不以新位置、时间或epoch掩盖。已终结只读，旧路径不复活。
5. 原HISTORY SimOrder的MODEL/费用/观察/交付及PF原根完全保持，真实sourceEventAt/receivedAt缺省不伪造，businessAt=原合法历史观察生效边界，不以ACK/CPU/墙钟变更。原T、P、S正式验收不删、不改原历史语义。新增适用验收仅补实际BT接缝。

| 增补验收（保原TR行） | 输入 | 预期 |
| --- | --- | --- |
| TR-BT-T01 | 伪造slot字段、错epoch/position/phase及旧回调 | 实际S锁核及T/P实际成员保护，拒新非法效果。 |
| TR-BT-T02 | 不同run随机ID/分块、同目标真实多单 | 稳定原祖先顺序及全集，原量价/根/模型不变。 |
| TR-BT-T03 | 执行进度落后/原ACK晚、最终CHECK_LOCKED | 原真实证据/覆盖，读不推进、不假完整；同次合法执行必要原后序继续，中断只核结果及封闭。 |
| TR-BT-T04 | 正常截止GTC/跨截止IOC、失败未解、终结未知 | 原真实责任保留、永久封闭及真实原回执，不假撤/补账/放槽。 |

<a id="trading-shadow-execution"></a>
## TR-14～17附属｜Shadow真实实时资格与正常/异常收尾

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

<a id="trading-simulation-delete"></a>
## P04-A01｜已可靠结束模拟历史的T实际删除参与

TradingSimulationApi原七个实际模拟执行方法保持，增加下列两个方法（同组九方法），不增加新HTTP或T功能号。DTO及真实同库参与四phase遵[共同参与合同](../../02-SYSTEM.md#simulation-delete-participation)，T定义自身类型。实际历史删除与closeExecutionForEnd独立。

```java
SealedHistoryDeleteBasis readSealedHistoryDeleteBasis(SealedHistoryDeleteRead input);
SealedHistoryDeletePart participateSealedHistoryDelete(SealedHistoryDeleteCommand input);
```

仅BACKTEST/SHADOW，实际S/P早序及真实T原资源保护内核准确终态、原真实封闭/结束模式、原请求/模拟单/目标观察及覆盖/Fill/fee/归并/交付/ACK、原取消与接管/本人操作、必要保护与真实依赖。BT合法截止保GTC和可靠未观察IOC真实历史知识，SH正常须已完成全部未结收尾；不得用closeExecutionForEnd作删除或把BT历史截面当活动余量去撤单。Shadow原未清建单/观察/费用/原应用/ACK、真实异常未解仍拒；BT可靠失败且实际原写路径永久封闭、真实归属和必要共享依赖可证时，仅专属虚拟结果不完整不独立阻删。两用途真实写路径或必要依赖未证均拒。T只删除已封旧scope无必要专属执行/事实/结果正文及实际子关系，保原不可复活、真实必要原操作及最小安全证据；不能按symbol删除真实订单/alias/Claim/Permit/H或他scope。实际交易和原交付所有可能路径门内核原S/P永久封闭及自己实际T头，原仍须保留的已成回执优先只读；TR-14/15原readAcceptanceOutcome/readObservationOutcome等内部历史事实若已在全部原责任封闭后合法清除，则明确历史不可取及原封闭知识，不以查无判未成、不重新建单/撮合。TR-32本人操作及必要原安全/防重回执仍准确可查；不把每个观察正文复制进永久回执。删除不产生新事实、恢复、经济或ACK。普通GET/SSE不触发删除；旧详情准确不可取，TR-32原本人操作可靠结果保持；真实账户、E05及原REAL清理完全不变。README原组7方法加2（9）。

| 验收 | 输入/操作 | 预期及禁止（NOT_EXECUTED） |
| --- | --- | --- |
| TR-DELETE-T01 | BT截止原GTC/IOC、SH正常已全收尾 | 不撮合、不撤/强平、不造Fill；只清无责任的已封旧历史。 |
| TR-DELETE-T02 | 原待交/取消/观察、真实根和跨scope依赖未知；BT可靠失败且专属虚拟结果不完整 | 完整核实际成员/前序及永久封闭，不以终态/空列表假闭包；BT失败的专属虚拟结果未核不独立阻删，真实归属/共享依赖未证拒，Shadow原未清责任仍拒。 |
| TR-DELETE-T03 | 已删旧scope重送原accept/观察/人工操作、查询旧结果 | 原可靠回执仍可查，旧命令不复活，不输出真实请求。 |
| TR-DELETE-T04 | 删除部分失败/未知及REAL/新scope并发 | 共同事务/准确原片续接，仅目标模拟；真实私有/发撤及REAL门0。 |

所有增补验收NOT_EXECUTED。实际数据、真实资源全序及原封闭见[唯一DATABASE](../../03-DATABASE.md#p04-atomic-sets)。
