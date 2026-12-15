# Portfolio｜固定预算、逻辑买入及持仓责任

> V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。 新targetCapacity正整数最小1，旧值不静默改写。

## 功能目录

| 功能 | 实际入口 |
| --- | --- |
| [PF-11 未来买入预算及目标容量配置](#pf-11) | GET /api/portfolio/runs/{purpose}/{businessRunId}/buy-settings；POST 同路径 /preview；POST 同路径 |
| [PF-12 原逻辑买入及预算冻结](#pf-12) | Portfolio内部 prepareLogicalBuy / establishLogicalBuy，参加原T-ACCEPT |
| [PF-13 容量可靠关闭及迟到责任恢复](#pf-13) | Portfolio内部 resolveCapacityResponsibility，参加原T-ECON及必要原责任处理事务 |
| [PF-14 实际份额建立及归并](#pf-14) | Portfolio内部 prepareShareAllocation / applyShareTarget |
| [PF-15 firstFill/VWAP/W及在途事实](#pf-15) | Portfolio内部 projectBuyFacts / prepareOpportunityFacts |
| [PF-16 logicalBuy人工锁](#pf-16) | POST /api/portfolio/runs/{purpose}/{businessRunId}/logical-buys/{logicalBuyId}/manual-lock/preview；POST 同路径 /manual-lock |

PF-11三个候选HTTP供本人查看、预览/确认；实际查询组合见 [Portfolio查询合同](QUERY.md#query-common)，不新增独立容量预占、关闭或恢复HTTP。PF-14/15复用实际经济与查询，PF-16仅本人预览/确认；PF-12～16不新增公开Java组；既有 [PortfolioDecisionInput](DECISION-INPUT.md#pf-33) 提供原事实，Trading实际接纳调用见 [TR-05接纳事务](../trading/EXECUTION.md#acceptance-transaction)。唯一经济权威及原根复用[ECONOMICS PF-01～04](ECONOMICS.md#pf-01)、[CAPITAL PF-08～10](CAPITAL.md#pf-08)。依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#portfolio-data)、[R01](../../01-INDEX.md#joint-real)、[R10](../../01-INDEX.md#joint-contract-navigation)、[BUY](../strategy/BUY.md#opportunity-facts)、[EVALUATION](../strategy/EVALUATION.md)、固定V3 Portfolio（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/PORTFOLIO.md`；现行：[Portfolio/POSITION pf-11](#pf-11)、[Portfolio/POSITION pf-14](#pf-14)）、原容量合同（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ORDER-ECONOMICS.md#capacity`；现行：[Portfolio/POSITION j09-a01-capacity](#j09-a01-capacity)、[Portfolio/CAPITAL pf-38-transaction](CAPITAL.md#pf-38-transaction)）。

## 共同范围

所有运行可变状态固定scope=(purpose,businessRunId)、symbol及原账户（REAL）；模拟只使用各自固定虚拟经济。已可靠结束REAL不复活，不以当前同symbol运行代替旧身份。本人命令走共同会话安全、准确对象/原确认及原operationId核查；GET仅只读，不触发计算推进、外部查询、预占、恢复或关闭。数值按无损十进制/ExactRatio及实际证据，禁止显示舍入参与比较；容量计数为精确非负整数或明确未证范围，不能以假零表示缺证。逻辑类型、候选接口不代表已实施，物理表/DDL由后续批准实施确定。

<a id="pf-11"></a>

## PF-11 未来买入预算B及目标容量配置

**P04正式用途补充：** SHADOW运行中未来B/容量设置仅STARTED及实际P早序与资本保护、本人原条件下；BT固定值不变，旧B/订单不改。实际[Shadow P合同](LIFECYCLE.md#portfolio-shadow-lifecycle)。

> J09 A-01已确认三用途合法新targetCapacity为可精确表示的正整数、最小1，见[实际定向合同](#j09-a01-capacity)。原历史取值和实际表示/兼容责任保留，不静默改写历史值；下列现行正文及原验收按同一确认准确对齐。

### 1. 接口与数据

统一前缀 /api/portfolio/runs/{purpose}/{businessRunId}/buy-settings，symbol必填且核原scope。GET返回BuySettingsView；POST /preview预览；POST确认。三个候选HTTP，复用CAPITAL的原确认、未知结果核查和刷新规则，预览不预占、不改账、不锁资源跨用户交互、不外部获取。

| 类型/字段 | 必要语义 |
| --- | --- |
| BuySettingsView | scope/symbol、初始B/初始target（原创建固定值）、当前futureBudget、targetCapacity、settingsRevision、可信当前容量/原责任及实际可周转本金摘要/未证原因；显示配置不等于可交易 |
| BuySettingsPreviewRequest | 准确scope/symbol、futureBudget?、targetCapacity?（至少一项，未传字段保持原值）、expectedSettingsRevision；只允许未来配置，不接受原logicalBuy预算/占用写入 |
| BuySettingsPreview | 原当前值及拟新值、实际影响范围/原责任摘要、必要资金及订单/控制/生命周期依赖、原修订及确认摘要；只读，无预览表 |
| BuySettingsCommand | 原operationId、准确scope/symbol、原拟变更、expectedSettingsRevision、准确确认摘要及依赖；同原键同内容复用，异内容冲突 |
| BuySettingsReceipt | 原操作、实际前后值及修订、APPLIED/NO_CHANGE/ALREADY_APPLIED/REJECTED/STALE_INPUT/CONFLICT/RESULT_UNKNOWN及原因；成功仅指配置可靠保存 |

futureBudget为正的无损USDT名义金额；targetCapacity为精确整数，负数、非整数或超支持表示范围拒绝。J09 A-01已确认合法新配置必须为正整数≥1，拒0、负数/非整数/超表示范围，不静默改旧历史值，历史兼容/实际表示待验，不另以零容量替代R03买入开关。实际容量判定仍为count(A)<target。具体物理位宽及资源证据待验，不新增产品最大额度/币种数。预算和目标容量独立，不要求本金≥B×target；不因当前本金不足、行情暂缺或容量目标较小而自动缩B/撤单。实际资金及必要订单/身份/控制依据仍须可信；仅NAV暂缺证或非正且自身配置前提充分时可保存纯配置，不因此恢复任何交易资格。

### 2. 用途及处理

- REAL按准确已初始化未结束运行处理未来B及目标容量；待START仍属活动周期，不得再次授权初始化本金或启动交易；原初始化值保留。初次设置由 [PF-40](LIFECYCLE.md#pf-40) 初始化一次固定。旧周期设置只可作本人预填初值，不继承资金/授权/订单。
- SHADOW仅已START未结束周期受控调整未来B/容量，原创建条件及旧B不变；未启动固定初始化参数需要改变时按R10原结束重建，不用此命令绕开。BACKTEST固定任务条件拒绝。结束中、结束结果未知或不可信生命周期不接受依赖新配置写。
- 门外固定原scope、输入、当前设置、资金/容量/必要责任和真实依赖，向本人展示变化及影响；不以预览取得许可。确认按共同全序锁核原操作、scope/control、必要前序来源、Portfolio资本及实际设置/责任，集合变化退出重新准备；新RC视图核原操作结果。真实必要确认依据变化则STALE_INPUT，重新预览，不能自动替换数值或影响。
- 同一短事务写实际变化的futureBudget/targetCapacity、配置修订及必要影响/原回执；NO_CHANGE不虚造配置修订，仍可靠保原结果。不得改原B、原请求、已接纳预占、持仓、快照、原容量责任、E0/v/H_nav或风险锁存；不增自动启动、平仓、撤单或强制补仓。当前占用4、目标降3合法保存，后续新接纳只在实际占用<目标时可能通过。
- 变更先于原正式轮提交/尚未接纳候选时，实际依赖旧设置的结果须按P02当前性拒绝或进入合法新轮；不改原Candidate或原轮依据。已经T-ACCEPT的原B/请求/容量保留，不将降低目标或未来B改变单独作为撤旧单/重复申请容量的理由；最终执行仍复核其自身全部实际依赖及原授权。控制/应用变化、价格/费用等保护不被配置保存豁免。
- COMMIT未知保原操作、实际影响，沿SYSTEM原排他、等待旧事务、新RC核完整原结果；查无须封闭旧迟到路径才可判未生效。未证不以另键重复提交。普通重启读取原设置及修订，不重置旧B或容量责任。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| PF-11-T01 · V-06 | 本金1000、B400、target5 | 合法配置；不预留2000，不缩B；实际接纳逐笔核足额 |
| PF-11-T02 · V-06/11 | 非法/零/负B、非整数/负target、精度超限；target=0、合法1及原旧值兼容 | 拒非法、不截断；新配置target=0拒绝、正整数≥1，实际表示不足拒绝；历史原值不静默改写，未知保限制，不以0替R03买入开关 |
| PF-11-T03 · V-06 | 占用4、target降3 | 保存配置，原4项责任保持，新接纳受限，不强平撤单 |
| PF-11-T04 · V-06/10 | 原B1000已接纳或partial，futureBudget改600 | 原B/原请求/预占保持，新B仅供未来合法接纳 |
| PF-11-T05 · V-04/05/06 | 修改先于正式提交/未接纳，或原T-ACCEPT在先 | 旧依赖不可放行；已接纳原责任保持，不改历史候选或重占 |
| PF-11-T06 · V-11 | NAV暂未知/非正，纯配置自身条件齐；身份缺证对照 | 合法纯配置可存，不改变风险/授权；实际必要缺证拒 |
| PF-11-T07 · V-13/15/16/18 | SH已START、待START、BT及错scope | 仅适用真实范围内调整；未启动SH固定条件/BT保持 |
| PF-11-T08 · V-06/08/19 | 预览后修订变化、同键重送/异内容/COMMIT未知 | 重预览或原结果/冲突/待核，无重复效果 |
| PF-11-T09 · V-09/11/17 | 结束中、已结束、正常重启；旧值预填 | 不复活周期/重置状态，原值仅预填，无交易许可 |

<a id="pf-12"></a>

## PF-12 原logicalBuy建立、原预算冻结及容量占用

**P04正式用途补充：** BT原LogicalBuy创建同实际事务固定稳定祖先（原计划scheduledAt、BUY_SLOT、实际创建/接纳稳定子身份），随机ID只作原关系，不能用于跨等价运行的业务顺序。新share实际分配及原归并见[BT P合同](LIFECYCLE.md#portfolio-backtest-lifecycle)及唯一DATABASE。

### 1. 原身份与输入

内部prepareLogicalBuy/establishLogicalBuy为同一原T-ACCEPT的Portfolio职责，非独立事务或接口。Trading负责原候选、意图/请求及实际执行事实；Portfolio负责logicalBuy、原B、预占与容量。Strategy Candidate不是订单或占用；任何预生成ID仅用于原映射，可靠接纳之前不产生资金/容量效果。

| 逻辑数据 | 必要语义 |
| --- | --- |
| LogicalBuyKey | scope+logicalBuyId；原(scope,candidateId)到原intent/request/logicalBuy唯一映射；真实或模拟执行域准确隔离 |
| LogicalBuy | 原B、原requestId、适用固定买入快照/BT固定配置、原创建业务时点、原占用关联、责任/关闭证据、当前修订；原B及原身份不可随配置/partial/切版改写 |
| CapacityBasis | 准确scope、当前target/配置修订、实际占用的去重logicalBuy集合或有证等价基数、相关来源/事实/经济/影响头、覆盖及未知；不以现有share数/订单数替代 |
| AcceptCapitalInput | 原稳定candidate/round、固定原B及设置修订、原轮初可信资金/容量及实际依据、当前PF-10资源需求与本笔映射、实际控制/应用/来源/时效及执行依赖；候选原量价与依据由Trading核 |
| AcceptCapitalResult | 原logicalBuy映射、原B及唯一预占/容量、准确当前性/回执或拒绝/STALE_INPUT/CONFLICT/RESULT_UNKNOWN；外层T-ACCEPT可靠后才成立 |

条件关联沿PF-01：正常REAL/SHADOW原QSP买入必有request与固定买入快照，BT原子运行固定策略引用必有、不造应用快照；确证外部人工事实不捏造Candidate、B或logicalBuy。本轮只管理原实际买入及有证归属，疑似原QSP漏单先核原责任，不能用当前symbol造新逻辑买入。原外部身份/跨周期root保持。

### 2. 容量判定与同事务建立

原未清logicalBuy集合A按准确身份去重，每个原责任只占1项，不因Fill、多个share、Claim、发送H或经济更正重复占位。新接纳条件为可信完整A且count(A)<targetCapacity，满足实际新需求全部保护；count(A)+1≤target为等价判断。若可靠下界已达上限可明确拒绝，即使其余覆盖缺证；不足以证明完整性时不能推正向资格。允许真实占用>target，禁止物理约束occupied<=target阻止真实事实写入。容量不是永久BudgetGroup/GroupCycle，不预建固定槽或新配额服务。

1. Trading从完整可靠原Candidate及P02固定实际轮初依据准备接纳；原轮初足额B/容量等适用判断保持，轮中后来回款不提高原轮资格。门外复用原机会复核及PF-10真实资金/占用并集，核当前实际B与原固定配置/候选依赖，不改候选。当前新接纳须足额覆盖完整固定B，不能因余额不足缩预算、借用盈利或假设BNB付款；真实合法tick/step量价见 [Trading/EXECUTION tr-06](../trading/EXECUTION.md#tr-06)、[Portfolio/ECONOMICS pf-29](ECONOMICS.md#pf-29)。
2. 按SYSTEM REAL短门、原操作排他、scope/control、Account、Trading、Portfolio公共/运行资本、原logicalBuy/share/application/flow的实际必要集合顺序锁核，公共与运行资本同层稳定顺序；模拟自身scope等价，不取REAL门/Account。Portfolio仅参加该事务，不反向查询Trading私表。新RC视图核准确原接纳键与完整原结果、实际当前配置/候选/事实/影响及原本笔映射；集合变化退出重取。
3. 相同原接纳已可靠成功则返回原映射，不再冻结B或占容量；原内容冲突、结果未知、候选失效或实际必要依据缺证保原身份/限制，不换键接纳。对真正新接纳核完整当前容量与两层资金资格，满足才同一次可靠T-ACCEPT保存原intent/request、原logicalBuy及冻结B/固定依据、唯一原预占/容量实际责任、必要影响头及原回执。候选消费及原接纳身份同原可靠结果衔接；不得先预占后单独建立logicalBuy或先占位后生成请求。
4. 原接纳后的发送/模拟建单复核已证本笔，不再申请新容量；即使其他真实迟到责任导致3/2，原合法接纳不因容量已满单独撤销，不保证必然发送，仍须通过原控制、资金、费用、当前性、原机会及全部自身保护。仅有证唯一变化为本笔预占时适用ownReservationIncluded；不得排除他笔或忽略新事实。发送H/Claim/Permit完整规则见 [Trading/EXECUTION n1-claim-h](../trading/EXECUTION.md#n1-claim-h)、[Trading/EXECUTION tr-09](../trading/EXECUTION.md#tr-09)；恢复不补发原请求。
5. actualQuote按可靠原Fill事实应用，正常不得超过原B；实际超预占/模型外真实费照存及限制，不能因超目标/预算丢事实。PF-10释放有证未用部分不等于关闭logicalBuy。原首次成交、多个share、剩余真实尾量及后续退出按实际原身份保责任；详细份额及机会投影见PF-14/15。

### 3. 数据、查询与验收

复用DATABASE portfolio_logical_buy、reservation、capitalScope、原事实/经济应用及回执。逻辑键为scope+logicalBuyId，原candidate/request映射唯一；originalBudget及原买入依据固定。容量优先从原责任有界集合/有证聚合派生，不增加独立计数表；若性能需要计数投影，须与原责任及影响头同事务维护、有证可重建，不另立权威。完整集合不得以展示分页截断代替。J05 readRoundBasis按实际需求读完整一致集合/等价事实，GET/SSE仅展示当前已知占用/目标及待核原因。

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| PF-12-T01 · V-03/04/06 X-06 | Candidate成立、预生成逻辑ID但未接纳 | 资金/容量/原请求效果0 |
| PF-12-T02 · V-05/06 | 同候选并发接纳/重复/异内容 | 唯一映射及原B/预占/容量，同键返回原结果 |
| PF-12-T03 · V-06 | 占用1/target2，两不同候选竞争 | 原子竞争最多再接纳一项；不以旧计数双占 |
| PF-12-T04 · V-06 | B1000、本金不足但盈利/公共资金充足 | 不缩B、不借盈利/他运行，不接纳 |
| PF-12-T05 · V-03/04/06 | 轮初资金不足、轮中回款；原B设置变化 | 不用新回款改变旧轮，不改原候选 |
| PF-12-T06 · V-06/08 | B1000零/部分成交、多Fill/share/Claim | 仅一个原logicalBuy及原B不变，不补买 |
| PF-12-T07 · V-05/06/08 | 已接纳本笔、容量满或迟到3/2；另一费用变化 | 不重占或因容量单独撤销；自身实际保护仍核 |
| PF-12-T08 · V-04/05/06 | T-ACCEPT各写点失败、COMMIT未知 | 原请求/预占/容量/回执全成或无已证效果，查原键 |
| PF-12-T09 · V-01/08/17 | 有证外部事实无原请求、疑似漏单、错周期 | 不造逻辑买入/B/快照；疑似原责任待核 |
| PF-12-T10 · V-06/12/18 | 三用途同裸ID、模拟固定费率 | 独立原身份与虚拟资金，真实私有调用0 |
| PF-12-T11 · V-06/08 | 容量集合仅部分可见、下界已满/未满 | 可证不足可拒；未知不冒称有新容量 |
| PF-12-T12 · V-06/08 | 资金减少、关闭/迟到事实与接纳竞争 | 同原资本和必要头竞争，不双花、不沿旧资格 |
| PF-12-T13 · V-03/05/06 | 本笔映射未知、其他pending或新影响 | 不猜本笔、不重复占用或排除他笔，查原身份 |

全部NOT_EXECUTED。

<a id="pf-13"></a>

## PF-13 容量可靠关闭及迟到责任恢复

### 1. 完整责任集合及结果

内部resolveCapacityResponsibility由实际原T-ECON/订单责任应用、必要原关闭核查及恢复触发；不是用户释放容量按钮、普通GET或定时清空任务。以PF-12原logicalBuy为对象，核全部实际依赖。原责任与可靠关闭可由现有状态/修订及原关联表达，不增加新的运行状态机。

| 输入/证据 | 必须核清的内容 |
| --- | --- |
| 原买入及全部退出 | 原请求/发送/取消未知、订单及适用原终态、真实Fill/fee覆盖；无可能继续成交/到账或再生负担 |
| 实际份额 | 准确全体share、净剩余基础资产/不可交易尾量，实际全部退出/其他合法原处理依据；不以显示零代替实际零 |
| 预占与负担 | PF-10原未消费责任、可能余量、未反映负担、适用费用及经济待核，无影响关闭的未清部分 |
| 原源与经济依赖 | Account/Trading来源及影响、P自有待应用影响、实际消费修订与T-ECON回执、实际归属；源覆盖不足/同根冲突明确待核 |
| 关闭证据 | 准确完整对象及依赖集合、原身份、实际闭合业务时点/修订、原关闭回执；原历史记录仍可追溯 |

判定仅三种语义：实际未清责任存在→仍占；完整证明全部必要责任结束→可可靠关闭；依赖不齐→待核，保原可能责任及限制。不得将UNKNOWN等同已关闭，也不因仅有证不影响关闭的历史费用价值修订无限占位。已关闭的历史logicalBuy仍是原firstFill及实际收益统计依据，非当前容量。活动周期内不可只为释放容量删除其原身份或份额/尾量。

### 2. 可靠关闭及原子集合

1. 门外固定准确原logicalBuy及全部实际责任、覆盖/影响修订、原已应用分量和原关闭候选；无完整证据保责任，不为单张订单终态/404/显示0/本金回收创建关闭许可。部分成交后无可能再成交的未用额度可按PF-10独立释放，但剩余持仓、真实尾量及费用责任仍占容量。
2. 最终按SYSTEM共同全序锁核原操作、实际Account来源/影响（REAL）、由Trading组织适用前序事实资源、Portfolio资本、原logicalBuy及全部必要末端关系；独立Portfolio工作只经Account公开证据及自身已登记影响，不反向取Trading锁。新RC视图重核完整集合、实际头/依赖及原关闭结果。任何新影响、集合或修订改变退出重取；T-PAGE已存或T-MERGE已归并未应用时旧正常投影不可证明关闭。
3. 关闭证据、实际责任/适用预占释放及容量投影、原closedAt及关闭修订/回执同一次可靠提交；若在PF-03 T-ECON内则与实际资产、费用及应用分量同事务。不得先标closed或释放容量再补证。同根重复关闭不多释放；原关闭未知查原结果，不通过新ID或后来的普通读猜已释放。任何后续新接纳只能基于当前可靠实际责任集合。
4. 可靠迟到事实属于活动运行原logicalBuy时，沿TR-03/PF-02登记实际影响立即使依赖旧容量资格失效；PF-03同原root差额应用新增实际资产/负担时，若有证恢复未清责任，原logicalBuy恢复占用及实际关联/影响头/应用回执同事务。保原创建、原B、原请求/快照、firstFill原事实及原关闭证据；当前closedAt语义不得继续标已闭合，旧关闭历史保持，必要重新关闭使用准确新证据/修订，不新造逻辑买入、不重复容量。仅历史BNB等值等更正且无新增未清责任时，按实际经济依赖处理，不无理由重新占位；若其确影响关闭条件则按真实责任保护。不能在新pending尚未判明时用旧关闭放行。
5. 原算例：target=2，L1/L2原占用2；L1可靠关闭后L2占1，L3合法T-ACCEPT使占2；L1迟到真实Fill形成新未清责任后集合为{L1,L2,L3}，占3/2。L3不撤销、不重占，实际新买受限；L3仍按原自身执行条件复核。禁止occupied<=target约束、拒收迟到事实、强制撤销后来合法订单或虚构L1新身份。
6. 跨周期：已可靠结束REAL的原责任按PF-43/E02/E05交接独立遗留或实际公共范围（剩余受管资产含无挂单独立保存）；活动资格释放与冻结摘要一致（J09），非伪造其全部订单/费用已结清。旧事实迟到只影响独立遗留、实际公共责任及实际受影响活动运行资源，不将旧logicalBuy加入同symbol新周期容量、不恢复结束周期、不改冻结成绩；旧原根/必要安全证据继续保持。模拟正常结束及异常四前提按P04，不套REAL遗留交接。历史清理不得丢必要原根及防重证据（E05-N04）。

R13-4新独立遗留本人卖出不使用原logicalBuy/份额/容量及旧Strategy状态，也不占当前活动运行容量；实际资产数量与本次唯一预占独立，真正成交/费用按同原根及独立归属应用；整笔RETURN不产生新运行容量或绩效。只按真实共享资源影响限制现有运行，不将遗留动作视作其买卖。

### 3. 数据与验收
<a id="tail-eligibility"></a>
#### 独立余量退出条件（R13-5-A01）

PF-13在原经济交付、可靠责任关闭、原待核依赖补齐或合法正常截止准备中调用内部判定；无交易尝试要求，净到账首次就很小也适用。只读计算不会改变归属。实际退出由[PF-24](ECONOMICS.md#tail-settlement)提交。

| 必要输入 | 判定 |
| --- | --- |
| 活动域 | 原purpose、scope、symbol、logicalBuyId、shareId及创建分配，取该独立可卖share全部受管净余Q。先完成原有合法归并，原买仍可能到账、分配/管理边界不清或人工锁生效均保留。不同share即使同买也不拼。 |
| 遗留域 | 仅REAL稳定账户、originScopeKey、asset及独立legacyAssetId，核原symbol及全部真实成员，按[PF-44](LIFECYCLE.md#legacy-tail)整笔现有Q。不能从订单子量或旧share判断。 |
| 数量证据 | 可信正Q、适用LIMIT卖出数量网格、精度、下限及原规则来源/修订/有效边界。REAL按实际适用规则，模拟按原固定ModelBasis。不取free、展示小数、预计余量或经验金额。 |
| 责任证据 | 关联订单、可能发送、撤销、占用、实际锁定及固定保留、逐Fill与费用、应用和当前归属、可能新到账、待交及影响范围完整；无尚能消耗或改变该量的未决责任。真实资产及必要共享资源足额，不能用退出抹平缺口。活动另核双成本和前序。独立无关责任不阻。 |

1. 规则未证、矛盾、过期或异常量返回待核；确证Q=0无新效果。找出数量网格和适用下限允许的最小正数m。正常零原点正步长s且精度兼容时 m=s×max(1,ceil(minQty/s))，已证无下限才按0代入。其它网格须精确求最小正点，不能证明则待核。仅0<Q<m是数量候选。Q=m可形成正量；最大量、名义额、价格、暂停、费用支付、临时占用或完整单受阻都不能使Q≥m变尾量。
2. 尚有可卖正量，完整Q与成本继续受管，禁止先转Q−q。数量候选但闭包未证时保留原量、成本和真实限制。原锁期间继续处理既成事实；解锁只允许下一合法边界重新判断。暂停/关方向不产生交易许可，不取消已成经济责任。
3. 退出成功只消除对应受管量。按同事务新集合独立判整个logicalBuy容量、剩余VWAP参考、在途报价与占用；另一share或费用仍未清不得关槽。保持原B、首成交和历史分配。后继按本节迟到恢复，禁止借历史回执重复释放。


继续使用原logicalBuy、原关联及关闭依据、原经济应用/影响头、预占及回执；不增加关闭审批平台或独立容量账。仅下述有证尾量退出可改变对应受管量，禁止直接清零。物理关闭约束、准确集合锁核、跨owner原子性及工程故障留验证。以下均NOT_EXECUTED。

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| PF-13-T01 · V-06/08 X-27 | 零成交、准确未发/终态及全部费用/未知责任可证清结 | 可靠关闭一次，释放容量及适用未用占用，不计首成交 |
| PF-13-T02 · V-06/07 | IOC部分成交、余量已可靠结束但仍有份额 | 仅有证未用额度释放，容量仍占 |
| PF-13-T03 · V-06/08 | 仅见不可交易尾量、显示零或订单终态但费用未知 | 不关闭、不核销真实资产 |
| PF-13-T04 · V-05/08 | 查无/超时/取消未知/可能到账 | 原可能责任保持，不猜已结束 |
| PF-13-T05 · V-06/08 | 关闭与接纳竞争、新T-PAGE/T-MERGE影响先到 | 旧资格即时失效，原子闭合后才使用容量 |
| PF-13-T06 · V-06/08 | L1关闭、L3接纳、L1迟到真实Fill | 3/2；不撤L3、不另造L1，不拒真实事实 |
| PF-13-T07 · V-07/08 | 已关闭原根仅历史费值更正，无新增责任；真实费负担更正对照 | 前者不无故恢复占位；后者按实际影响/责任恢复或待核 |
| PF-13-T08 · V-06/08 | 迟到同修订重送、新后继再次关闭 | 原应用差额0、容量不重复增减，保原关闭历史 |
| PF-13-T09 · V-06/08 | 关闭逐写点失败/COMMIT未知/旧worker迟到 | 责任、释放、投影及回执同可靠结果，未知查原键 |
| PF-13-T10 · V-03/06/19 | 跨日、原已关闭但firstFill在机会窗、重启 | 不因跨日释放；保真实历史计数及原责任 |
| PF-13-T11 · V-17/20 | 结束周期旧单/旧Fill迟到、新同symbol周期 | 公共原责任/真实影响，旧成绩不改，新周期不继承容量 |
| PF-13-T12 · V-08/18/19 | 源缺证、GET/SSE、模拟异常结束 | 不用查询/显示释放；用途隔离及原异常前提保持 |
| PF-13-T13 · V-06/10 X-24 | s=0.01、下限0.015，Q为0、0.019、0.020 | 无效果、仅第二项可候选、等号仍有正量 |
| PF-13-T14 · V-06/08 X-27 | 同买两独立share，一份微量另一份有仓 | 按单份核，不拼仓，不释放整买容量 |
| PF-13-T15 · V-06/10 X-24 | 价格低、超最大量、暂停、free为零或规则未知 | 均不据此退出，缺证保原量 |
| PF-13-T16 · V-06/08 X-27 | 首到不足，后续可能到账或人工锁；解锁及核清 | 先保留，合法重核才退出，迟到按原身份恢复责任 |


<a id="pf-14"></a>

## PF-14 实际份额建立、归并及剩余数量

**P04正式用途补充：** BT实际share分配固定真实logicalBuy稳定祖先、原SimFill稳定订单来源/targetInterval和实际分配子身份/ordinal；归并不改祖先，缺证保真实效果与待核，不按随机ID替代排序。详见[BT P合同](LIFECYCLE.md#portfolio-backtest-lifecycle)。

### 1. 实际入口与身份

Portfolio内部prepareShareAllocation / applyShareTarget，参加[PF-03](ECONOMICS.md#pf-03)原T-ECON；不另建持仓写入HTTP、手工拆合仓、现价认领或独立应用事务。输入为可靠原买/卖Fill、实际feeItem及修订、原logicalBuy/request、实际分配关系及原管理阶段证据；输出为实际原share关联、已证数量/双成本目标引用、未解归属/影响、准确修订及原经济回执。Trading只提供实际原事实及合法关联，Portfolio确定实际经济分配，Strategy唯一维护当前卖出绑定、追踪及止损状态。

| 数据 | 必要语义 |
| --- | --- |
| ShareKey | scope+shareId，固定logicalBuyId、symbol；稳定身份不随当前配置/费用/订单改变 |
| BuyAllocation | 原FillRoot、实际分配子身份/ordinal及原可靠分配，毛数量/成交价、实际quote、原买入依据、费用及修订 |
| Share | 原买入来源集合或可证等价引用、实际剩余净基础资产Q、cashCost/economicCost及其证据、原buySnapshot或BT固定依据、实际经济/数量/归属修订 |
| ManagementEvidence | 原业务先后、适用原share及当前/历史卖出绑定、是否曾建立trackingEpoch（含未激活）、是否已开始卖出、实际管理边界及可信状态/修订；不复制Strategy状态权威 |
| ShareAllocationResult | 已证原根分配/新增或归并、实际数量目标、独立可靠资产分量、未证归属/成本及影响、准确原回执；不代表新交易资格 |

原买入快照随logicalBuy固定，卖出当前绑定和历史卖出请求依据分开；BT只用原固定子运行配置，不造REAL/SHADOW应用快照。正常原QSP事实须有原请求/买入依据，外部人工资产不造策略share或成本；疑似原QSP漏单先核原关联。不同logicalBuy、scope、symbol不可混摊；新建shareId与原实际分配关系可靠固定，重送原Fill不新造share。

### 2. 买入到账与归并

沿[APPLICATION迟到规则](../strategy/APPLICATION.md#late-fill)、[ST-40](../strategy/TAKE-PROFIT.md#st-40)及原批准经济合同§5：

| 实际管理证据 | 结果 |
| --- | --- |
| 同logicalBuy首次实际有证净到账 | 建立原实际share；初始卖出依据取原买入快照/BT固定配置，不取当前应用 |
| 同原logicalBuy已有合法归并目标，未曾建立trackingEpoch且未开始卖出，真实先后、买入来源、管理/绑定兼容均可证 | 可归并实际到账及原双成本目标；不因单纯省行改变原管理依据 |
| 已建立trackingEpoch（含未激活或后来结束的旧阶段）、已开始卖出后新到账 | 独立新share/basis，原买入依据固定，初始卖出依据取原买入；不继承旧H、不改旧share W |
| 新到账若归并会改变既有卖出绑定或历史管理边界 | 保原绑定及原实际到账初始依据，不以归并覆盖原授权；已证不相容则独立份额 |
| 管理状态、先后、归属、净数量或原分配缺证 | 保独立已证资产及原未解影响，不猜可归并/任意拆仓，不发布虚构完整share或退出资格 |

已开始卖出包含原卖出接纳形成实际责任的边界；不能因未首Fill或后来可靠零成交撤单就抹除曾开始的事实。原卖出Candidate未接纳本身不是实际卖出责任。迟到真实事实按原时点管理证据及可证经济前序确定原分配；如果已证原归属且需修正旧basis，走原经济更正闭包，不以当前管理状态强行把历史事实分到另一share。不能为了复用H人工拆合仓。真实净到账异常或未证时保原数量、费及实际影响，不能把毛量当净可卖量或强造一个零份额。

Portfolio不读取Strategy私表或反向调用Strategy。Trading按[TR-04真实管理证据及初绑接续](../trading/FACTS.md#share-handoff)组织：P公开readShareAllocationWork固定准确可能归并成员/原创建及前序；S经[readShareManagement](../strategy/CONTROL.md#share-management-evidence)提供原时刻适用的绑定、曾建立epoch及完整性、实际管理头；T以真实已接纳卖出原请求/subject及原回执证明曾开始卖出，含后来零成交/撤销，Candidate本身非接纳。三owner在同一原T-ECON全序保护下核实际完整成员、真实边界/先后、必要历史及各头，变化退出重备；P仅消费有证值/引用，不认T自报当前性，不存第二H/绑定权威。当前无epoch、缺行、已清理或历史不全均不证明从未追踪；仅真实尚未初绑且已证完整无管理效果时才按原买入依据/原真实归并兼容条件判断。未证不猜归并或新建。确证旧分配的后继更正沿PF-25，不因当前管理历史重分配。真实资产、费及独立已证分量始终照存。

实际新share先由原T-ECON可靠成立，原首次分配、original_buy_basis、实际管理证据及创建引用与P原经济回执同事务保存。新建而非归并时按[PF-03接续输入](ECONOMICS.md#share-allocation-work)和[ST-13初绑](../strategy/APPLICATION.md#initial-share-binding)独立可靠接续，T经济ACK与S初绑完成分开；不得在P建立S状态、从GET/当前应用补绑定。未证初绑/适用阶段限制该share实际依赖的新Candidate及执行，不拒绝原已成事实或猜零/虚构份额。新TRAILING仅有证阶段未激活无H，FIXED不造epoch；人工锁按PF-16继承，原B/容量/首次成交不重复。旧周期可靠结束后真实旧事实按独立遗留/公共原责任处理，不重建旧share或S状态。

### 3. 实际净数量及退出

- 正常买入实际毛基础资产数量扣真实基础资产买费后为净到账；USDT/BNB费不减少该基础资产数量。毛成交、净到账与实际成本分开；原币费只扣一次。卖出实际减少量包括实际名义成交及有证额外基础资产费（模型外事实照存/保护）；USDT或BNB卖费不虚减基础资产。未知费资产/数量不得猜0；可证独立分量先应用，净量未证不授可卖资格。
- 在原share中按真实原分配及有证顺序应用数量目标差额，普通partial只更新实际余量及对应成本目标，不重定义原B/原买入来源。完整退出仅在实际全部数量及相应依据有证时形成零余量；费用/负担/预占、容量关闭仍独立核PF-10/PF-13。真实超过剩余量、净到账≤0、分配冲突或精度不足照存真实事实/有符号差额并限制，不裁剪、不凭非负约束丢事实。
- 多share订单仅沿实际原固定分配集合及子身份/ordinal，不以消息顺序或便宜成本选择，不按当前持仓比例猜分配。J03统一定义精确双成本结转、实际fee离散单位/分配及尾量经济保护；本节只保实际分配与数量合同，不复制成本算法。
- Q是真实完整剩余量，包含不可交易尾量；可卖量、原占用、实际未清责任分别表达。正常自动退出使用完整合法范围（J03），不因step、占用、filters或费用不足自行缩为任意部分，不得在报价或成交分配时核销尾量。合法人工partial依独立确认和原责任，实际经济应用不等于新增自动部分卖出模式。

### 4. 事务与验收

门外准备原分配及管理证据，按SYSTEM全序在原T-ECON最终核原事实/影响、实际资金、logicalBuy/share及适用管理依据；资源或修订变化退出重取，不反向补锁。实际share建立/归并、可靠数量/成本分量、原分配关联、原经济应用/未解影响、必要容量变化及回执同事务。提交未知沿PF-03原根/原键查完整结果，不能重分配或新造share；有证实际资产先行时须保未解归属保护，不让旧正常投影放行。查询复用现有Strategy/后续Portfolio有界查询，不由GET建立份额、状态或H。

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| PF-14-T01 · V-06/07 | 买入毛0.010、基础资产费0.00001；BNB费对照 | 净0.00999或0.010，原费一次，毛量非可卖量 |
| PF-14-T02 · V-06/08 | 同logicalBuy同Fill多源重送/可靠补费 | 原分配及share身份保持，同根差额，无第二份额 |
| PF-14-T03 · V-01/10 X-30 | 未曾追踪/未开始卖出且兼容的原份额后续到账 | 有证归并，不重计容量/首次成交 |
| PF-14-T04 · V-01/10 X-30 | 未激活epoch、曾追踪、卖出接纳后到账 | 新独立share/basis，不继承H或改旧W |
| PF-14-T05 · V-01/10 | v1买入、当前应用v2，原买迟到/旧share已改绑 | 初始卖出依据v1，不覆盖旧绑定，不按当前应用认领 |
| PF-14-T06 · V-07/08/10 | 管理证据缺行/冲突、历史原时点晚到 | 不猜归并或阶段，保实际资产/未解影响，按证据原分配 |
| PF-14-T07 · V-07/10 | 原卖partial、实际基础资产额外费、超剩余 | 真实减少/异常照存，不截断，原B与原来源保持 |
| PF-14-T08 · V-06/07 | Q有真实step尾量、显示零或占用 | 尾量及对应成本不消失，不放容量或缩任意自动卖量 |
| PF-14-T09 · V-07/08 | 多share固定分配与重复/乱序消息 | 原集合/子身份保持，不按成本/到达顺序重选 |
| PF-14-T10 · V-08/10 X-27 | T-ECON/管理依据变化、绑定尚未可靠衔接 | 同原事务与当前性保护，无旧资格空窗、不猜H |
| PF-14-T11 · V-08/18 | 有证外部资产、疑似QSP漏单、错scope/BT | 不造B/share/快照或真实调用；原已证事实照存 |
| PF-14-T12 · V-17/20 | 结束旧周期迟到原买卖/费用 | 仅当前独立遗留/公共实际影响，不重建旧share或新周期持仓 |

全部NOT_EXECUTED。

<a id="pf-15"></a>

## PF-15 firstFill、logicalBuy VWAP、share W及有效在途事实

### 1. 内部事实投影

内部 projectBuyFacts / prepareOpportunityFacts，从PF-12原logicalBuy、PF-14原买入分配、TR-03可靠事实及PF-03应用/影响头派生。J05沿P02既有PortfolioDecisionInput.readRoundBasis与readApplicationBasis组织完整一致集合，复用[BUY OpportunityFacts](../strategy/BUY.md#opportunity-facts)及[STOP-LOSS](../strategy/STOP-LOSS.md)输入，不新增公开接口组、机会专表或第二计数权威。本节只定义事实，不复制六机会算法、正式轮或止损价算法。

| 事实 | 真实含义 |
| --- | --- |
| firstFillAt | 原logicalBuy最早可证真实正成交业务时点；原身份、覆盖、原业务顺序及修订 |
| firstFills | 按原logicalBuy去重的适用窗口内首成交及可靠依据，含已可靠关闭的本运行原历史 |
| pendingLogicalBuyIds | 已接纳、尚未首成交且仍有有效新发送/可能到账等原责任；准确原映射/覆盖 |
| actualBuyVwap | 原logicalBuy全部已证实际买入毛数量加权成交均价（适用有实际剩余持仓时） |
| W | 对应share实际原买入来源的毛数量加权成交均价，独立于logicalBuy其他share |
| activeRefs | 真实持仓余量（含尾量）、适用VWAP及全部有效未成交原固定报价集合；每项可信性/原责任与修订 |
| coverage / affectedReasons | 最新首成交、实际窗口、有效未首成交全集、适用价参考等分别有证范围/截止及缺证原因；非单一READY |

### 2. 时间与均价

firstFillAt不是接纳、下单、ACK、经济应用、接收或最后成交时间。REAL沿原Fill businessAt；BT用合法历史目标观察生效边界；Shadow用Trading实际合法处理并形成事实的业务时点。真实首成交后同原partial/多share不重复计数或重启冷却；零成交不计。已证更早迟到Fill可修正当前firstFill及归属统计，保原业务时间/证据、旧正式轮不改，不补历史交易。时间缺证、未来冲突或顺序不明按实际需要UNKNOWN，不能钳制到now；实际已知最早候选不自动证明全范围最早，可靠覆盖须支持实际结论。

均价用同一无损加权算法，取不同准确原集合：V=Σ(p_i×g_i)/Σg_i，其中g_i为真实毛基础资产成交数量（share采用其有证买入分配毛数量），p_i为实际成交价，分母>0。真实买入根/子分配去重，保精确分子/分母及原修订，使用ExactRatio/原有证等价比较；不使用经济成本/净余量、原B、委托价、卖价或Fill条数平均。费用不混入均价，实际买入数量/价格或分配可靠更正才修其对应均价；普通卖出不改变买入来源。

例：原logicalBuy先买毛量2、价100，后买毛量1、价110，VWAP=310/3。若后笔按PF-14独立share，则旧share W=100、新share W=110；普通部分卖出及手续费不改这三个均价。若原有证合并，则对应合并share W=310/3。原P02间隔精确比较使用abs(p×Q_g−A)与gap×Q_g，Q_g为实际毛量和、A为加权分子；显示舍入不回流。J03固定S及完整P计算消费真实W/实际Q/C/B，不用logicalBuy VWAP或净量成本均价替代W。

### 3. 实际在途及窗口

- 已接纳尚未首成且仍有有效原责任的logicalBuy进入pendingLogicalBuyIds，包括交易所尚未显示但可能继续发送/到账者；原映射或结果未知不当无。首成交成立后退出未首成交集合，但原余买责任、固定未成交报价及容量继续独立保留。不能因时间窗、跨日或首成交迁移而短暂无占位或双计。
- 有实际剩余持仓含尾量时提供logicalBuy VWAP；有有效未成交/可能继续原责任时提供其全部适用原固定报价。部分成交同时具备两类参考；已无真实持仓但仍有效在途只保报价；已证明无两类适用参考才可空。单纯费用待核或历史firstFill不虚构价格参考；仍保实际经济限制。报价非当前ask或计划重挂价，不因终态字样/查无/超时猜无在途。
- P02六机会窗口原算法不变：COOLDOWN/BAR_INTERVAL用可信最近firstFill；CURRENT_BUCKET_MAX含15m桶起点至now；ROLLING_MAX为(now−duration,now]；所需未首成交集合覆盖所有仍有效责任，不限历史窗。只按真实启用需求取必要范围/字段，可复用等价聚合；无价格机会不强取其独有VWAP，但共同保护保持。已可靠关闭历史仍供本运行真实firstFill统计，新的周期不继承旧机会。
- ownKey按PF-12原候选→可靠原logicalBuy/request映射，仅排除有证同一自己，不能排除同价他笔或全部pending；候选阶段不产生真实占位。价格参考多值按原logicalBuy去重计笔而非按价数计笔；实际六机会判断及时间/间隔/次数边界在BUY ST-31～37主定义，Portfolio不再写一套算法。实际已证违例可独立支持FALSE，其余缺证按原UNKNOWN，不以缺价/空页默认TRUE。

### 4. 数据、当前性及验收

优先从原经济分配及原逻辑买入必要事实派生；若需持久最近值、精确加权和或聚合，必须与实际原根、原分配/容量及影响头同事务维护并可证重建，不另立机会账、独立计时器或全历史快照。Trade事实先可靠而Portfolio未应用时按PF-02即时限制旧依赖，修订/覆盖实际一致；有证无关字段不阻独立可信时间/数量结论。有界完整集合读取、实际公开字段及最终锁核按 [PF-33有界读取](DECISION-INPUT.md#bounded-read)、[PF-37当前性核查](DECISION-INPUT.md#pf-37)，不能把单页或最大revision当全覆盖。历史安全清理须保当前事实及防重所需依据。

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| PF-15-T01 · V-03/06 X-06 | 多partial/多share/零成交、重复Fill | 原firstFill一次，零成不计 |
| PF-15-T02 · V-03/08 | 晚到更早业务时点、接收时点及未来冲突 | 当前真实首时修正或待核，旧轮不改 |
| PF-15-T03 · V-03/12/13/18 | REAL/BT/SH实际合法时钟 | 各自时点准确，无墙钟/未来代替 |
| PF-15-T04 · V-03/06/10 | 价100量2、价110量1，独立/归并share | VWAP310/3，W按实际份额，费/卖出不改 |
| PF-15-T05 · V-03/10 X-06 | 非有限均价及间隔边界、显示舍入 | 精确比值可用，不近似改变条件 |
| PF-15-T06 · V-03/06 | 后续买入/价格或分配更正 | 只对应原集合修订，不改无关旧W |
| PF-15-T07 · V-03/05 | 已接纳未首成、可能已发查无、随后partial | 未首成交迁移正确，余单/容量不丢 |
| PF-15-T08 · V-03/06 | 持仓尾量+多有效报价、零余量仍在途、已证空 | 保全部适用参考；不按价格重复计笔 |
| PF-15-T09 · V-03 X-06 | 桶边界/滚动窗/跨窗pending、已关闭firstFill | 原窗口/覆盖准确，不跨日重置或漏历史 |
| PF-15-T10 · V-03/05/06 | 本笔有证映射、他笔同价、映射未知 | 仅排有证自身，不猜空集合 |
| PF-15-T11 · V-03/04/08 | T-MERGE待交、分页缺证、仅局部违例 | 旧依据不可放行；有证FALSE/UNKNOWN真实表达 |
| PF-15-T12 · V-17/18/19 | 新周期、原历史清理、GET及关闭价格规则 | 不继承旧机会，不删除必要证据，不做业务写/无关读取 |

全部NOT_EXECUTED。

<a id="pf-16"></a>

## PF-16 logicalBuy人工锁及后续到账继承

**P04正式用途补充：** SH本人实际人工锁仅STARTED、实际P早序及资本/原成员锁内核原目标和独立保护；BT不提供此命令，已封旧scope不得因原查询缺失重建或写。见[Shadow P合同](LIFECYCLE.md#portfolio-shadow-lifecycle)。

### 1. 接口及原命令

仅REAL/SHADOW准确可管理已START活动周期的本人操作，BACKTEST固定执行条件不提供人工锁命令；待START不存在正常可管理份额，不提前授真实操作。候选HTTP统一前缀 /api/portfolio/runs/{purpose}/{businessRunId}/logical-buys/{logicalBuyId}/manual-lock：POST /preview及POST确认。读取当前锁随实际logicalBuy/份额及ST-19状态查询，不新增独立锁GET。预览不写、不自动暂停、不持锁等待本人。

ManualLockPreviewRequest：symbol、targetLocked（明确目标true/false，不采用toggle）、expectedLockRevision及准确对象。ManualLockPreview：原实际锁/修订、当前及可能后续份额范围、原已接纳/已发及未清责任摘要、实际自动动作/H/止损影响及未解原因、原依赖和确认摘要。ManualLockCommand：原operationId、准确scope/symbol/logicalBuyId、targetLocked、原确认/expectedDependencies。ManualLockReceipt：实际前后锁、修订、影响范围及原回执，APPLIED/NO_CHANGE/ALREADY_APPLIED/REJECTED/STALE_INPUT/CONFLICT/RESULT_UNKNOWN。不得通过单share锁、新建状态机或任意原ID扩大范围。

### 2. 唯一锁权威及实际影响

人工锁是Portfolio原logicalBuy上的事实，保目标值、可靠生效修订/边界及原操作回执；需有证当前值，缺行不当解锁。所有当前/后续真实归属的share依据同一原锁及修订，不能复制为各share可独立修改的锁。新logicalBuy不继承旧锁；原迟到恢复仍保原锁事实。Strategy只消费实际锁保护及其自身冻结/触发状态，Trading按实际当前性核执行。

| 实际操作/责任 | 原保护 |
| --- | --- |
| 本人锁定原logicalBuy | 限制该原逻辑买入相关新自动动作、新行情H及新止损触发；原未完成触发按R05/ST-44失效 |
| 锁生效前已可靠接纳/可能已发/实际订单 | 不自动撤销、不释放或改写原请求；未越发送H者仍核自身当前资格，只有原合法封闭/可靠未用才解除 |
| 锁中后续到账/实际Fill/费用/更正 | 继续原事实及经济应用，新share继承有效原锁；不阻真实NAV |
| 锁中合格改绑、合法人工卖出/单张取消 | 独立真实资格及本人确认；锁不解除、不绕实际数量/费用/客观禁写 |
| 解锁 | 只解除准确本人工锁原因，不清卖单占用/恢复门/经济不兼容/其他控制或风险，不复活失效触发、旧候选或请求 |
| H已冻结或经济basis变化 | 保原H、epoch、冻结边界和必要旧新依据；仅ST-40/41按J04实际变化、闭包及KEEP/NEW_STAGE/END/RESTRICTED处理，不能解锁重置或补历史峰值 |

### 3. 处理及当前性

1. 门外读取实际原logicalBuy、当前锁、实际已有/可能责任及适用控制、份额/影响；本人选择目标并确认。相关事实缺证不能假称无订单；保护性锁定不以无关经济/行情或NAV缺证否定，须能证明准确原身份及实际命令可靠性；解锁仍不授交易许可、不清独立未知。准确原作用范围或当前锁不可证则待核。非活动/结束中不可通过本入口复活。
2. 按SYSTEM全序在同一实际原操作、scope/control、必要前序来源及Portfolio资本/原logicalBuy/share关联资源锁核原当前值与必要依赖；不反向读Strategy/Trading私表，实际关联变化影响确认则重预览。新RC核原操作，同键同内容复用，异内容冲突。NO_CHANGE保原结果，不虚造新锁代次或重置任何状态。
3. 实际锁变更、可靠生效边界、原影响/执行依赖修订及原回执同事务保存。锁成立即限制旧相关资格，不等Strategy异步收到通知或逐share写freeze_reasons。Strategy正式轮/Trading T-ACCEPT、发送及取消接管最终核准确锁/修订；锁先可靠成立则旧依赖不可通过，原轮先成立保其历史，H发送在先保原实际责任。解锁后旧轮/触发仍须按实际锁生效及变更证据判失效，不能只看当前locked=false恢复旧许可。Strategy按ST-40/44在实际合法状态事务落实冻结/失效及必要关键事件，不复制锁权威。实际跨owner资格核查/原生效修订按 [PF-37](DECISION-INPUT.md#pf-37)、[T-ACCEPT](../trading/EXECUTION.md#acceptance-transaction)、[TR-08](../trading/EXECUTION.md#tr-08) 承接，实际工程验证仍待执行，不新增Strategy接口组或私表反读。
4. 新份额T-ECON归属核原logicalBuy当前锁/修订；无需遍历写每个share的人工锁。旧阶段冻结/解除与原经济应用各自可靠衔接，未证状态不推进H；卖单占用及其他原因仍在时不恢复新观察。正常重启加载原锁及修订，沿原恢复门逐运行确认，不自动解锁。COMMIT未知保原操作及影响，原排他/新RC查完整结果，查无须封旧迟到路径；不换键或猜解除。
5. 前端展示原锁状态、作用范围和“已有订单不会自动撤销”；本人明确确认。未知显示待核并只查原回执（共用原操作恢复入口），不盲重发。普通GET/SSE不锁/解锁、不交易。结束后不恢复旧周期/旧锁作为新运行资格。

### 4. 数据与验收

复用portfolio_logical_buy原锁/修订及原操作回执、现有Strategy状态与关键依据；不建锁表、批量锁队列或第二冻结账。物理字段/真实事务、合法公开状态衔接及故障待证。

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| PF-16-T01 · V-09/10 X-04/30 | 锁L1含多个share及后续到账、新L2 | L1同一锁保护，新L2不继承 |
| PF-16-T02 · V-05/09/10 | 锁与轮/接纳/发送H竞争 | 锁先旧资格拒绝；先发生原责任保持，不自动撤单 |
| PF-16-T03 · V-07/10 | 锁中卖单partial/费用更正及NAV | 实际经济/NAV继续，旧H不推进或逐Fill重置 |
| PF-16-T04 · V-10 | 人工锁+卖单占用，先解除任一 | 独立原因保持，不能单因解除恢复H |
| PF-16-T05 · V-01/10 X-30 | 锁中合格改绑、人工partial/取消 | 独立资格，原锁仍在，不改旧请求 |
| PF-16-T06 · V-09/10 | 原有效止损触发锁定→解锁 | 原未完成触发失效，解锁不复活，须新合法判断 |
| PF-16-T07 · V-09/10/15 | 停机/重启、缺历史H、解锁 | 保旧依据及恢复门，不补峰值/重置H |
| PF-16-T08 · V-08/09/10 | 同键重送、异内容、NO_CHANGE、COMMIT未知 | 原结果或冲突/待核，无重复锁变更/解锁 |
| PF-16-T09 · V-09/18/19 | 跨scope、BT、错原ID、GET/旧预览 | 拒越界/重核，GET业务写0，无真实私有调用 |
| PF-16-T10 · V-04/05/09/10 | 锁可靠发布但Strategy投影延迟、锁后又解锁 | 旧资格不越边界、不因当前false复活；工程纵向验证待验 |
| PF-16-T11 · V-09/17 | 原L关闭后迟到恢复/旧周期结束与新周期 | 活动原锁仍属原L，结束旧责任不复活、不传新运行 |

全部NOT_EXECUTED。


## 本批边界与开放责任

PF-11～16实际完成未来B/容量配置、原logicalBuy建立及可靠关闭/迟到责任、share数量/归并、firstFill/VWAP/W及人工锁；PF-08～10继续为实际资金/预占唯一主定义，本稿不修改其正文。J02-5独立NAV/统计，J03完整双成本/费用与保护，J04 H专项，J05公开经济输入及实际集合当前性，J06真实接纳/发送，J09结束/清理，J10查询整合。保R01～R10、P01/P02 HUMAN_PASS、J01及J02已确认合同、原52NOTE/69场景/539验收、V/X/B/N/SEC、E05/F05、UX/PERF/SEAM及全部技术待验。真实PG唯一约束、原接纳/关闭/迟到原子性、真实来源终态/费用覆盖、精确资源计数、旧根安全保留、纵向真实Fill→Portfolio→Strategy→Trading及故障均NOT_EXECUTED。不得据本稿启用REAL或自动启动下一批。


<a id="j09-a01-capacity"></a>

## J09-1 定向增补｜A-01目标容量正整数

**HUMAN_CONFIRMED / 方案A。** 原J02/J05/J06/J07/J08保留的targetCapacity=0取值核对事项经固定V3经济/Portfolio、V4 R01～R10及现存V2历史追溯，未取得明确0下限旧批准；Human本次明确选择REAL、SHADOW、BACKTEST三个用途统一正整数，最小1。下述确定原待核取值，不改原PF-11/12/13、PF-33/37、TR-06或正式Strategy控制及全部原验收的实质保护。原历史文字/编号照存；正式迁移已准确承接已确认取值；实际创建/任务确认及合法调整按 [Trading/LIFECYCLE tr-18](../trading/LIFECYCLE.md#tr-18)、[Backtest/TASK fixed-task](../backtest/TASK.md#fixed-task)、[Shadow/CYCLE sh-04](../shadow/CYCLE.md#sh-04)、[Portfolio/LIFECYCLE portfolio-shadow-lifecycle](LIFECYCLE.md#portfolio-shadow-lifecycle) 同口径，新配置拒0，历史值不静默改写，实际表示与历史兼容仍待工程。

- CREATE、Backtest任务确认、Shadow CREATE及原PF-11合法未来配置修改：targetCapacity必为可精确表示的正整数（最小1），拒0、负、非整数、溢出/实际表示不支持；不截断、不把0改1或用UI默认值代本人确认。当前已有原历史值缺证/不兼容按真实原依据/原保护，保实际历史；不静默改写旧值或以本次新规则回写历史。实际位宽/资源上界待验，不另增产品固定最大容量。
- count(A)<targetCapacity仍唯一新接纳条件，真实A去重logicalBuy原责任；允许当前占用0（不是目标0）、也允许真实占用大于目标；降低目标不强平、不撤单、不释放原责任、不重申请本笔容量。已可靠T-ACCEPT的原固定B、原请求、容量及预占继续按PF-12/37/N1/原本笔及实际全部保护，不因降低target单独撤销，也不放行无关失效。实际可信新事实与迟到责任照存。不得以occupied<=target物理约束拒真实事实。
- 停止新增自动买入使用原R03/正式ST-23方向开关；实际关闭先于H则原关闭方向的已接纳未发请求失去新发送资格，可靠未用闭包后才释放，已越H责任保留，重新开启不复活。容量降低与方向关闭不是等价执行动作；不新增零容量/排空模式或停止买入的另一开关。Backtest原固定条件无运行中开关，不为构造无交易对照引入0；正常正容量仍可能真实零交易。
- 原初始值、后续当前值、待START合法配置、SHADOW已START才准入调整与BT固定条件保持，A-01仅定值域。PF-11-T02中“0待核”以本决议实际预期收口；PF-11-T01/03～09、PF-12/13、PF-33-T06、PF-37-T17及TR实际容量/原本笔责任全部保持；联合新验收[TR-18-T08](../trading/LIFECYCLE.md#tr-18)、[PF-40-T07](LIFECYCLE.md#pf-40)。新CREATE主定义[PF-39/40](LIFECYCLE.md#pf-39)。本增补不重复计PF功能/原验收，全部NOT_EXECUTED。P04及正式迁移设计已完成，实际原参数验证及历史兼容仍待工程。
