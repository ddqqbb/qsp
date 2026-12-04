# QSP V4｜Trading · 共同模拟执行

> P03 J07-2 DOCS_ONLY：TR-14实际完整临时稿，父基线 [d0a3bb92](https://github.com/ddqqbb/qsp/commit/d0a3bb92555076dd8354e296fe60ee29a1685c5b)。J07-1及J07-1-N01～03、J07前置及四批路线已获Human认可；P01/P02 HUMAN_PASS、R01～R10、J01～J06、J04方案B、PF-32方案A及全部原技术待验保持。未独立审核或工程执行。TR-15～17、P04、J08及正式迁移不提前编制。

<a id="functions"></a>

## 功能目录

| 功能 | 实际入口 |
| --- | --- |
| [TR-14 共同模拟可靠建单](#tr-14) | TradingSimulationApi.acceptCandidate / readAcceptanceOutcome；原TR-05 T-ACCEPT、TR-10本人确认内部共用 |

依据：[固定V3 SIMULATION §1～6][v3-sim]、[V3 Trading][v3-trading]、[V3 Backtest][v3-bt]、[V3 Shadow][v3-sh]、[V3 VERIFICATION][v3-verify]；[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[R03](../../05-PENDING.md#r03)、[R07](../../05-PENDING.md#r07)、[R10](../../05-PENDING.md#r10)、[TR-01～04](FACTS.md#tr-01)、[TR-05～13](EXECUTION.md#functions)。V4定向替代旧BTCUSDT单交易对、Shadow四模式/STOP、普通正式轮完整长期留存，其余原模拟语义保持。本文件主定义共同模拟执行，不复制Portfolio经济、Strategy算法或P04生命周期。

[v3-sim]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md
[v3-trading]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md
[v3-bt]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/BACKTEST.md
[v3-sh]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md
[v3-verify]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-14"></a>

## TR-14 共同模拟可靠建单

**acceptCandidate(SimCandidateAcceptance) → SimAcceptanceOutcome**：Backtest/Shadow合法编排消费原可靠自动Candidate，Trading通过原TR-05接纳事务同时可靠建立唯一SimOrder。Shadow本人卖出沿TR-10原确认同一内部建单；不是第二本人HTTP、第二接纳、模拟真实发送或独立撮合任务。**readAcceptanceOutcome(SimAcceptanceRead) → SimAcceptanceOutcome**仅按原键只读可靠原结果，支持编排核查，不授恢复写或再次建单。

<a id="simulation-model"></a>

### 1. 固定模型及三用途边界

| 实际条件 | 合同 |
| --- | --- |
| executionDomain / scope | SIMULATED；purpose恰为BACKTEST/SHADOW，完整businessRunId、固定symbol/baseAsset/USDT；BT准确子运行而非父任务。sourceKind为原自动/本人来源，与执行域正交。所有键、缓存、事实、引用均核完整身份。 |
| ModelBasis | 创建/任务确认固定的实际模型及程序兼容修订、条件正文或可信不可变引用、实际symbol/baseAsset/quoteAsset、tick/step/网格、最小量额及适用filters/精度、两个明确rb/rs、基础资产/USDT费用单位ub/uu及量化修订、实际可验证来源；本场假设而非历史真实交易所规则。 |
| 费用条件 | 两费率分别必填，人类百分数0～5%精确换为比例[0,0.05]，0明示零费假设；缺值不按0或默认0.1%；ub/uu为实际正记账单位，不由LOT step猜测。买费只扣收到的基础资产，卖费只扣USDT；原向上量化及精确保护，详细观察/成交费事实由J07-3完成。 |
| 固定模型 | 合法已知参考建立固定LIMIT；建单后合法完整1s有效新成交close作限价代理，买X≤限价、卖X≥限价且原保护满足时原合法委托全成，成交价始终原限价。IOC唯一首目标、GTC后续合法秒；无排队、滑点、参与率、冲击、流动性partial，不代表真实成交率或收益。无成交承接旧close不造执行价。 |
| 运行依据 | 原可靠初始化/固定配置、执行资格、实际模型/程序/评估anchor与interval及版本、输入固定范围及合法时钟；BT固定历史起点/截止、数据集与程序版本；Shadow准确CREATE/START及实际控制/恢复。场内模型、费率、filters、评估计划不可变；合法已START资金/未来B/容量调整、策略应用独立按原合同，不改旧订单。 |

Trading唯一拥有intent/request/simOrder、观察与Fill/fee/交付；Portfolio唯一拥有虚拟资金、占用、logicalBuy容量、份额及经济应用；Strategy唯一拥有原正式判断、自动控制、H及必要状态；Market提供合法输入；BT/Shadow只编排各自任务/场次、时钟与控制。不得反向读编排模块私表或另建钱包/撮合引擎。只共享兼容只读输入和纯计算代码，三个用途、不同symbol/运行不共享可变资金、订单、许可、经济、H、指标状态、计数或恢复。拒REAL scope及真实accountRef/credentialRef/订单ID/clientOrderId/Claim/Permit/签名等真实引用；异常、人工、取消、恢复及读取路径同样，真实私有读/发/撤/密钥、REAL_WRITE_INTERLOCK调用均0。允许Market合法公开输入，无REAL账户不限制独立模拟。

<a id="simulation-api"></a>

### 2. 最小实际公开能力（候选Java）

```java
interface TradingSimulationApi {
    SimAcceptanceOutcome acceptCandidate(SimCandidateAcceptance input);
    SimAcceptanceOutcome readAcceptanceOutcome(SimAcceptanceRead input);
}
```

SYSTEM已允许BT/Shadow依赖Trading模拟接口，本批仅两个实际用途。名称/类型为C类组织，不强制物理类数。调用者为准确运行的合法后端编排，不是浏览器交易入口。原TR-10本人确认、TR-11/13取消/接管继续原入口；模拟观察、旧单查询/可靠恢复/终止编排新增公开需要由J07-3/4及P04核定，不提前添加空方法或通用execute(command)。

| 输入或结果 | 必要字段及语义 |
| --- | --- |
| SimCandidateAcceptance | scope/symbol、原可靠candidateId/roundKey及expected原源身份/修订；实际固定ModelBasis、运行/资格证据引用、原合法历史位置或实际处理边界、必要已有输入证据及依赖；准确所属运行与执行代次。Trading取得并复核原Candidate、实际量价及完整保护，不接受调用者任填q/价、触发或可写布尔值。 |
| SimAcceptanceRead | 准确scope/symbol、原AcceptanceKey（candidateId或manualOperationId恰一）及必要原内容/期望身份；不用父任务、裸ID、相似金额或当前运行替代。 |
| SimAcceptanceOutcome | 复用TR-05 AcceptanceReceipt及REJECTED/STALE_INPUT/CONFLICT/RESULT_UNKNOWN实际语义；可靠正常成功须原intent/request/simOrder、固定model、buildAtUs、唯一首目标、原量价/来源/预占/适用logicalBuy及完整原回执引用，原接受回执与当前订单/观察/应用状态分开。异常已接纳未可靠建单保实际阶段/原因及待核责任，不冒充正常成功，不另设持久结果状态机。 |

原结果只读取实际原可靠集合/回执或明确未决/不一致；查无仅为本次有证结果，不证旧路径封闭；无取行情、建单、补状态、复活许可或核查写。重复acceptCandidate同原键同原来源已成返回原可靠结果，无新时效许可、取新价、重建或新预占；异内容冲突。本人确认量价为原固定内容；自动并发门外拟价不同由首个可靠提交固定，另一路重读原结果，沿TR-05。

实际当前性由owner合取。编排仅提供有证所属运行固定条件、处理位置/资格/代次及允许公开不可变内容；Trading在原操作排他及scope/control保护下核真实性、当前性和完整性，不信任单个时间戳、声明或hash。P04须落实真实编排运行资格、历史槽/实际执行者、固定条件与控制的公开证据及同向原资源保护（不得Trading反向依赖BT/Shadow、另造授权平台）；当前证据不足限制新建单，不假装公开能力已实现。Trading读取Strategy原可靠候选及recheckStrategyBasis、BUY适用recheckOpportunities，Portfolio原PF-33/35/36/37、PF-38及Market既有能力；不增第六经济输入。历史可靠结果可读不要求当前新建单许可。

<a id="simulation-reference"></a>

### 3. 合法提交参考及固定订单准备

1. [MK-18](../../modules/market/PRICE.md#mk-18) MarketPriceApi.readPrice(SIMULATION_REFERENCE, TRADE)按scope/symbol、实际本次合法准备目标及截止，取此前已知、适用、未失效的已完成1s细根有效close及实际身份/正文或可信引用、区间、成交/覆盖/质量、可知性、政策及修订。BT按固定数据集/历史钟及合法起点，无真实历史接收证据明确HISTORICAL_AVAILABLE_AT_CLOSE；Shadow核实际接收、核验、处理序及有效性。未完成目标、未来终值、旧close承接的零成交、无证0量/缺行、普通15m终值、正式观察R或真实盘口不能代参考。不新增统一参考年龄，不套真实3s/BNB5s；既有实际用途时效须有证，未证不启新建单，不无限沿用旧价。依赖变化/到期拒或退出重取。
2. 参考合法性与实际目标观察分开；后者只由[MK-16 freeze/readFixedPage](../../modules/market/INPUT.md#mk-16)准确完成1s及覆盖、成交/零成交与可知证据消费，J07-3编制。readPrice仅提交参考，不触发网络、隐式准备、读目标终值或撮合授权；固定历史值由允许方向交付，不读BT文件/私表。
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

整数溢出/时间缺证拒新建单或保已存在未知；无隐含跳秒、500ms补偿、IOC毫秒等待或观察逆算。首目标完整结束且合法可知前不可判成/零成/缺失；原时点及首目标可靠后不可移动，GTC以后合法秒是后续观察而非重建首目标。目标完成后的缺口/零成/待核及GTC后续观察留J07-3，顺序留J07-4。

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
5. 可靠建单及必要影响立即可被各owner实际当前性核查看到，不等消息/SSE、H写入或第二T-ECON。Strategy原事务处理冻结/状态，不P/T写H。新logicalBuy在途容量、实际本金及卖占用按原身份只计一次，targetCapacity=0原核对开放；不以未建单/未成交冒充已释放。已成回执重读不改参考、时点、首目标及旧配置。

<a id="simulation-build-unknown"></a>

### 6. 异常已接纳未建单、提交未知及封闭

| 实际证据 | 处理 |
| --- | --- |
| 完整原子集合可靠存在 | 同键同源返回完整原回执；旧单按合法观察/取消/经济，ACK丢失不再建单/换键/取新时点。已可靠成立但时序/观察资格未证则保限制，不补旧成交。 |
| 原事务明确未成且旧路径封闭 | 无部分预占/订单；仅原业务合法资格和实际路径仍成立时按TR-05原身份处理，不复活Shadow旧候选/补停机秒；BT可信未提交历史位置依原恢复，J07-4。 |
| T-ACCEPT提交未知/单行或回执不完整 | 不宣称已成/未成；原操作排他、真实旧事务结束、封迟到路径及新RC核完整集合/实际P效果；短时未证退出保可能责任，不重建/重占/换键。404、超时、日志缺、旧SELECT查无、仅P返回均不证无效果。 |
| 异常已可靠接纳但无可靠SimOrder | 原异常而非正常第二阶段。核原request、资源、全部可能建单路径、原时点/首目标、原观察/事实/经济；不自动补建/补时点、倒填目标、用当前close撮旧单或删除request。仅确证无合法建单且全部迟到路径封闭、实际责任与经济证据齐全，沿[TR-12](EXECUTION.md#closure-transaction)、TR-03/04及PF-02/03/10/13原证据/影响/回执关闭确定未用，不造Fill/取消或任意释放命令；若可靠证明原已合法建立则查回原结果，不另造；不能证无仍保原可能责任。 |
| 与控制/取消/经济未知竞争 | 依原可靠先后及权限，真实晚事实照归原根，不以未知作零成或终止。后续仅当前合法新候选/本人新确认走原正常接纳，不由恢复/取消回调自动替代。 |

Shadow普通重启不恢复旧自动Candidate、不补旧未建单或目标，已核旧单仅重启后实际合法观察资格；独立人工、旧单观察、新自动判断三许可不可互代。BT可信历史恢复不跳未完位置、不按机器钟补建/重初始化。检查点/观察控制顺序/恢复留J07-4，终止/异常四条件与资格释放留P04，原待核影响不因结束或读接口消失。REAL旧周期/E05及J08来源接缝独立，模拟不代替真实账户事实/保护。GET/HEAD/SSE、打印、原结果查询均无业务写、外部获取或恢复。

<a id="simulation-lightweight"></a>

### 7. 轻量化及实际待验

复用原Intent/OriginalRequest/SimOrder/Observation、固定运行配置、reservation/回执/经济待交及必要自有影响；保存真实内容或可靠引用而非仅hash。实际建单、关键候选/订单及必要恢复证据留存，R07普通判断不保存完整历史、BT打印0，必要可信进度/连续状态不删。同作用范围固定不可变模型/公共条件可引用，不复制每单完整数据集、不共享可变账本。无SimBuildTask、独立建单队列/租约、第二撮合服务、额外账户表、通用时间事件平台、第二预占/容量账本或每单线程。处理有界、沿全程序预算；历史资源等待不跳轮/改时钟，性能/故障实测保留。TR-15/16目标观察、成交费用及事实交付、TR-17共同顺序/恢复及整体收口待后批，P04生命周期不提前编制。

### 8. 验收（全部NOT_EXECUTED）

| 编号及原联合覆盖 | 夹具/分支 | 期望 |
| --- | --- | --- |
| TR-14-T01 · V-12/18 X-31 | REAL scope、模拟携account/credential/真实order/Claim | 拒错域，真实私有读/发撤/密钥/REAL门0 |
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
| TR-14-T30 · V-04/12/14/15 X-01/11/17 | Shadow重启旧候选、BT可信未提交位置 | 不补旧单/时点，BT按可信原恢复 |
| TR-14-T31 · V-07/09/10/12 X-04/30 | 卖占用早于H写入、接管闭包新轮 | 即时限制原依据，不P/T写H或旧转换 |
| TR-14-T32 · V-12/18/19 X-22/31 | 原结果/GET/SSE/打印、错scope引用 | 不外部获取/恢复/建单，隔离，BT打印0 |
| TR-14-T33 · V-12/13/19 X-07/14/22 | 模型/参考复用、R07精简、数据删除 | 保关键候选/订单/真实依据、防重，无完整输入重复 |
| TR-14-T34 · V-05/12/18/19 X-03/17/31 | 候选→准备→可靠建单→首目标及故障 | 原回执/时序、唯一目标、真实出口0，非观察成交验证 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="closure"></a>

## 本批自检与开放责任

J07-1及J07-1-N01～03已获Human认可（实际基线 d0a3bb92555076dd8354e296fe60ee29a1685c5b）；J07-2新增TR-14一功能34验收、候选公开Java一组两方法，P03累计53功能804验收/18候选HTTP/5组15已编制候选公开Java方法。原770验收、原TR-05～13及J06整体、P02原539验收与全部旧NOTE不改，均NOT_EXECUTED。静态自检PASS_WITH_NOTES，非Codex独立审核、Human本批验收或工程验证。

| 编号 | 保留的实际待验 |
| --- | --- |
| J07-2-N01 | 固定模型/规则/费用实际来源和兼容、SIMULATION_REFERENCE完整性/时效、固定历史与Shadow实际参考、精确量价/保护须工程证据；未证不启新路径。TR-15/16落实观察/费用事实。 |
| J07-2-N02 | T-ACCEPT/SimOrder/PF-38同库原子集合、建单生效时点/整数边界/跨秒/回拨、控制竞态、唯一键/异常半集合与TR-12闭包须PG/故障实证；静态夹具非时序证明，targetCapacity=0开放。 |
| J07-2-N03 | TradingSimulationApi两方法实际调用、P04编排资格/固定条件/执行者及共同保护公开证据、J07-3/4观察/交付/业务时间/恢复与P04终止生命周期、R03/R07/R10、三用途隔离及有界资源须证；J08实际来源获取公开接缝、E05/F05及原待验保持。 |

继承J07-PRE-N01～08、J07-1-N01～03、J06各批15NOTE、J01～J05、52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、R01～R10、P01/P02 HUMAN_PASS。未运行Java/PG/模拟引擎/真实行情、账户、故障或性能测试。无新增A/B事项、R11、HTTP/SSE、通用撮合平台、独立模拟任务表或第二账本，不自动启动J07-3/4、J08、Codex、正式迁移、P04或代码。
