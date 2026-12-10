# Strategy / STOP-LOSS — 独立预定价格止损

> P03-MIG-5 正式定向合入：本文件原P02验收及独立审核结论仅适用于原批准基线；本次P03变化按[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)记录，P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`。原P02批次题注及当时审核/验收说明为历史记录。全部工程NOT_EXECUTED。

> P02 正式迁移稿（S06 收口） · ST-42～45 全部完成，静态自检PASS_WITH_NOTES；已迁入正式目录，未独立审核或Human整体设计验收。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S06-1 父基线 b0b250ef7a49d4a49de80410869285a672b3cbca；S06-2 父基线 497f4d2234514b761d3694bce8abd5cca8207c37；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按 [WORKFLOW](../../06-WORKFLOW.md#checkpoint) 及精简CHART标准，继承 [CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)。Human已认可S05整体收口、自检及远端同步，认可S06前置核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排。继承 R05（历史出处：`ddqqbb/qsp@6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9:docs/V4.0/05-PENDING.md#r05`；现行：[Strategy/STOP-LOSS st-42](#st-42)、[Strategy/STOP-LOSS st-45](#st-45)、[Portfolio/ECONOMICS pf-31](../portfolio/ECONOMICS.md#pf-31)） HUMAN_CONFIRMED，包括H01固定价格优先及H02按明确失效边界保留有效触发。Human已认可S06-1编制、自检及远端同步，授权S06-2及整体收口；本批无新增A/B决议，未开发。

<a id="functions"></a>
## 功能目录

| 功能 | 调用入口 |
| --- | --- |
| [ST-42 预定止损价格计划](#st-42) | prepareStopPlan（Strategy内部） |
| [ST-43 正式止损触发](#st-43) | evaluateStop（统一正式轮内部） |
| [ST-44 有效触发保留与失效](#st-44) | checkStopTrigger / applyStopEffect（原轮及原合法状态变更路径） |
| [ST-45 原自动止盈责任接管](#st-45) | prepareTakeoverBasis / recheckStrategyBasis（内部） |

四项共用 [经济与行情输入](#economic-input)、[当前状态](#stop-state)、[原正式事务](#round-commit)。逻辑入口名称为C类内部组织，不要求新增公开服务或固定Java类数。[ST-45](#st-45) 定义实际接管条件、原操作及可靠闭包，P03/P04仍负责真实取消/订单/经济和模拟实施。无新增HTTP、手工触发、单独发单、编辑S或重置触发入口。

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 功能定位 | 独立可选止损，不构成第三种止盈模式；[R05][r05]替代固定V3原无自动亏损止损、所有自动退出必须正盈利及对应定价限制，保其他适用原经济、执行、模拟合同。FIXED/TRAILING及H原语义不变。 |
| 配置和身份 | [CONFIG](CONFIG.md#exit-config)唯一StopConfig；新建默认关闭，开启明确unit/loss；准确scope={purpose,businessRunId}、symbol、logicalBuyId、shareId、唯一实际sellSnapshotId或BT固定配置、bindingRevision。旧份额未选择改绑继续原卖出依据；源保存/删除不改变固定配置或已有责任。 |
| Owner | Strategy拥有计划/触发/正式建议；Portfolio唯一真实份额、经济、买入来源W及精确求解；Market唯一行情证据；Trading唯一接纳、原请求/订单/取消及实际发送责任；Account核适用账户/来源。按允许方向公开接口，不读他owner私表、不复制经济/订单状态。 |
| 时钟与控制 | [CONTROL](CONTROL.md#evaluation-plan)原统一正式轮，默认15s、每运行独立配置且固定；REAL/SHADOW不补漏轮，BT完整固定历史钟。无第二高频止损线程或行情事件驱动正式轮。主控制、方向、人工锁及恢复门依原合同；BT不造REAL/SHADOW运行开关。 |
| 精确及异常 | 无损Decimal/IntegerText/TimeUs、ExactRatio及适用decimal-r01；真实依据、修订、合法时间和实际原因。缺证不填0、false或猜当前性，不以显示值或未知原责任代替合法资格。 |
| 退出独立 | 每个旧份额一个EXIT，先旧后新，不在本轮退出本轮新买；止损优先于同份额新自动止盈，独立可信止损不依赖H或无关买入指标/组合/机会。共同经济及执行保护仍核；无关止损计划缺证不一概阻止可信独立止盈/人工。 |

所有功能验收 `NOT_EXECUTED`。本稿为设计合同，真实求解、订单/账户、来源、事务及模拟设计由已正式迁入的P03/P04及S07主定义承接，实际证据仍待工程验证。

<a id="economic-input"></a>
## 共用经济及实际价格输入

复用 [TAKE-PROFIT完整经济](TAKE-PROFIT.md#economic-basis)、[有效阈值与精度](TAKE-PROFIT.md#thresholds)、[原五项经济接口](TAKE-PROFIT.md#economic-api)及 [Portfolio/ECONOMICS pf-26](../portfolio/ECONOMICS.md#pf-26)、[Portfolio/ECONOMICS pf-31](../portfolio/ECONOMICS.md#pf-31)。不另建损益账本、止损费用模型、份额数量权威或价格求解服务。

| 变量 | 实际含义 |
| --- | --- |
| B / C | 原logicalBuy冻结的名义USDT买入预算；当前share完整剩余economicCost（含真实BNB买费原业务时点历史价值）。B不因买/卖partial、手续费、预算修改、改绑或恢复改变；C不是cashCost或当前市值。 |
| Q / q | share完整真实剩余基础资产数量；Q按适用step向下的全部合法可卖量q，按原模型及全部合法数量约束核。不用当前free、任意可卖子集、拟卖比例或账户余额替代；尾量及其成本仍保留。 |
| W | 该share实际买入来源的真实成交加权均价，使用原有证买入价与毛成交量，不含费、不用委托价或C/Q。与BUY最小价差所用logicalBuy层级VWAP不同；后续独立share不改变旧share的W，普通部分卖出不重算原买入来源。 |
| L | 当前份额有效预计净亏损金额（USDT，正数），原配置金额或百分比按实际完整经济换算。 |
| S / R | S为实际可靠建立的固定止损触发及限价；R为本次合法正式轮实际观察的成交参考，二者不能互代。 |
| P_s(p) / P(p) | 完整成本覆盖的预计经济净利润保护值，全部实际可达收费情景中最保守值，非已实现损益。 |

```text
L = loss_usdt * C / B     # USDT
L = (loss_percent / 100) * C  # PERCENT; normalize once
P_s(p) = q * p - u_s(p) - V_s(p) - C
P(p) = min over all proven applicable fee scenarios s of P_s(p)
```

u_s为预计USDT卖费，V_s为预计BNB卖费可靠USDT等值/有限上界；原混合情景、量化及覆盖完整，不能选择有利情景或叠加互斥费用。基础资产买费已反映净Q，不重复扣减；历史实际费不按当前价重估。BNB公共储备、实际扣量、支付能力与模型外费用沿R10/S05，零BNB本身不排除已证合法普通收费路径，不自动补BNB、不虚构USDT回款。模拟买费扣基础资产、卖费扣USDT，使用固定费率/规则，不取真实或虚拟BNB。实际亏损只回收真实可靠回款对应本金，不以留存盈利补齐、不新增补偿账本。真正实际Fill/费及双成本结转由原owner可靠处理，不因计划/触发不可用丢已证事实。

| 用途 | 原价格合同 |
| --- | --- |
| REAL 新正式触发 | [MK-18](../market/PRICE.md#mk-18) CURRENT_TRADE，真实当前成交R，年龄上界<3s且原覆盖/尾部/时钟/可知性/质量证明完整。无成交承接价、图表high/low、过期或未来值不是R。 |
| REAL 费用 | 计划建立所需适用 [MK-20](../market/PRICE.md#mk-20) 预计BNB卖费当前价（<5s及原证据）；实际历史费沿 [MK-21](../market/PRICE.md#mk-21) 原业务时点前或同刻可靠最近价、最坏年龄≤60s及覆盖。仅实际依赖才请求。 |
| REAL 固定价执行 | [MK-19](../market/PRICE.md#mk-19) 固定S不采用止盈bid取高；不为重定价要求新bid。实际动态filters、原必要行情/时效及费用等执行证据仍按原政策核，不能借固定S放宽必要报价合同或自造盘口TTL。 |
| SHADOW / BACKTEST | MK-18原SIMULATION_REFERENCE及现行 [共同模拟](../trading/SIMULATION.md#simulation-reference)适用部分；合法此前已知完成1s真实价，按实际接收核验处理栅栏/固定历史钟；不读取未来目标秒、不套真实私有账户及盘口。 |
| 更正及失效 | [MK-22](../market/PRICE.md#mk-22)及原经济更正/待交影响按真实范围传播；原触发的实际观察与后来普通价格到期分开，真实历史更正不能当作普通波动忽略。 |

同轮 [MK-16](../market/INPUT.md#freeze) 固定实际Market内容及可知截止，复用真实RoundEconomicBasis、DecisionDemand/CalculationContext；不为止损关闭的份额读取独有W或反算需求，其他实际用途保持。原共同依赖已发布待交不能沿旧正常投影放行。取数/求解在门外，最终核原真实当前性；P03定实际字段来源、接口实现、收费情景及精确最小性证明。

<a id="stop-state"></a>
### 计划、触发及既成责任的最小状态

复用 [strategy_share_state][share-state]，PK(scope,share_id)，不新增计划/触发状态机表、独立调度、历史价格轨迹或第二订单权威。下列为已有字段的逻辑表达，不新建DDL。

| 现有字段/实际对象 | 必要语义 |
| --- | --- |
| scope/symbol/shareId、sellSnapshotId或fixedConfigRef、bindingRevision、revision | 原唯一当前份额绑定及可信状态；原buySnapshotId由实际owner保存。 |
| stop_plan_id / stop_plan_revision | 当前实际已建计划身份及修订；关闭、尚未建立不造ID；真实失效计划仅必要历史引用，不充当前有效。实际新计划/实质变更具有可区分身份或修订，不能沿同一授权改写原S。 |
| stop_price_s / effective_loss_l / stop_basis | 真实S、有效L（exact及适用投影）、完整B/C/Q/q/W、配置/快照、实际费用情景/估值/规则/版本/精度及经济、数量、来源修订、原可靠建立依据。有效性依据实际当前适用性，不是单看ID存在。 |
| trigger_id / trigger_round_ref / trigger_basis | 实际触发身份、原正式轮和实际R/价格质量/可知截止、准确计划及经济/绑定、真实自动卖出授权及适用失效边界；保原必要失效/结束原因及原请求关联。触发非订单、Candidate、预占、Claim/Permit或发送许可。 |
| state_reason / 必要key_event | 当前实际受限、计划/触发关键变化及真实依据；原控制/订单事实经原owner取得，不另持久化“撤单成功/已挂单”权威。 |

每share仅一个当前适用计划及实际有效触发；原已失效/结束且仍有未清责任的触发及计划依据可保必要历史引用，不能用新头覆盖旧责任。计划状态、触发是否有效、Candidate当前性、Trading原请求/订单实际阶段分别判断，不强制新增互斥枚举或每轮触发日志。逻辑DTO为StopPlan/StopTrigger及原Decision/Candidate适用投影，状态展示复用CONTROL ST-19，不再定义另一套读取API。

---

<a id="st-42"></a>
## ST-42 预定止损价格计划

**prepareStopPlan** — 仅在合法统一正式轮，对启用止损且实际已有可信经济依据的旧share建立/重核实际计划，使用已有Portfolio.solvePrice的STOP_PLAN语义。计划不预占、不产生订单或单独授权。

### 输入 / 输出

| 对象 | 内容 |
| --- | --- |
| StopConfig | [CONFIG](CONFIG.md#exit-config)的{enabled,unit?,loss?}，启用时unit为USDT/PERCENT，loss>0且PERCENT<100；关闭不生成计划，允许原合法保留参数但不参与。源配置合法性不因某个share运行中无合法S而改变。 |
| StopPlanInput | 实际原RoundInput/CalculationContext、EXIT(shareId)、当前固定卖出配置/绑定、完整ShareEconomicBasis（B/C/Q/q/W、真实来源、费用情景、精度/filters、实际修订）、原计划/触发及实际限制、必要合法价格证据。 |
| StopPlanResult | {plan?,effect,reasons[],actualBasis}；effect表达原实际保留/建立或重建/关闭或失效/受限；不强制定新的持久枚举。新plan只为候选next，整轮可靠提交后才成为可信状态。缺证不返回伪造S/可用计划。 |

<a id="plan-algorithm"></a>
### 建立及精确求解

```text
if stop disabled: no new plan; apply actual invalidation per H02
require legal formal round, exact share/binding and complete economic basis
if existing plan proven applicable: retain fixed S and original basis
else if prior plan identity/applicability or original closure unknown:
    restricted; preserve prior evidence, no replacement plan
else:  # proven absent or substantively invalid and new plan eligible
    require meaningful C>0, B>0, Q>0, q>0, W>0
    derive exact L from actual config, require 0<L<C
    S = lowest tick price with P(S)>=-L and 0<S<W
    verify actual price precision, all applicable fee scenarios and minimality
    validate static filters for exactly q at S (do not raise S for filters)
    if any necessary basis/proof missing or no legal S: restricted
    else prepare actual plan identity/revision, S/L and complete evidence
```

实际求解沿原STOP_PLAN/ProtectionTarget传−L及实际完整basis、W与合法价格范围；可复用止盈的精确求解基础，但必须保持本功能先得经济/价格精度合法最低S、再做其余静态filters校验的顺序。不把minNotional等其他静态规则作为提高S的搜索目标。简单单调收费情景可用精确反算、正常tick向上对齐并精确复核；费用量化或多情景时不能假设简单单调或仅验前一tick即证明全局最小性，可证算法及资源边界见 [PF-29](../portfolio/ECONOMICS.md#pf-29)、[PF-31](../portfolio/ECONOMICS.md#pf-31)、[PF-36](../portfolio/DECISION-INPUT.md#pf-36)。若求解无法证明最小合法S、0<S<W或全量单不成立，明确原因。不得下调S、放宽L、缩q/拆单、减C或直接按市价卖。动态filters在实际执行时复核；临时受限不暗改原计划。既有计划的历史建立价格/费证明须真实可核，但不要求其历史当前价在后轮仍满足当时的即时年龄阈值；当前新动作按实际所需证据独立核。

简化单一USDT卖费情景示例（非真实求解器）：B=C=1000、Q=q=10、W=100、金额L=20、费率0.001、tick0.01，理论价980/9.99，向上tick得98.10，P(S)=−19.981，前一tick98.09的P=−20.0809不满足；若minNotional990而q×S=981，则计划受限，不改成99。C400/原B1000、配置20USDT或2%时有效L=8。若L≥C、q=0、必要费用/来源缺证、求出S≥W或精度不能形成合法单，不能用任意正价格代替。阈值合法并不保证每份额存在合法计划。

<a id="plan-lifecycle"></a>
### H01固定计划生命周期与经济更正

| 真实事件 | 计划处理 |
| --- | --- |
| 初次实际可管理份额，启用止损且输入可信 | 首次具备可靠输入的合法正式轮建计划；同轮已有旧份额可判断触发，不提前挂单，不在买Fill写入时偷偷执行新正式轮。 |
| 普通行情/BNB估值、原计划已覆盖收费方式变化 | H01保持原S及其真实建立basis，不逐轮反算，不仅因当前P(S)<−L禁止原价执行。实际最新估值可独立用于必要展示或执行费用核查，不能覆盖原计划证明。 |
| 临时费用来源/支付、动态filters或其他执行限制缺证 | 限制相应动作，不用旧价/旧收费证据绕保护；不能把暂不可执行直接当经济basis实变。证据恢复后核真实原计划及授权适用性。 |
| 真实买入/卖出部分成交、可靠成本/数量/费用归属/实际买入来源或收费规则实变 | 原owner核实际剩余完整basis及影响；原计划不再适用则失效，旧触发按H02失效，在适用合法正式轮据新可信basis重新建立。原买未建立追踪/未开始卖出时的合法归并与晚到独立share沿APPLICATION，不跨份额继承S/W/H。 |
| 原精度/静态规则实变、原计划不合法 | 不继续使用旧S发送；按实际新规则及原算法重核，不借动态filters提高/降低S。实际是否实变须依据证明，不只比较任意revision。 |
| 真实卖出快照切换或关闭止损 | 原合法改绑后原计划适用性重核/失效，原未完成触发失效；启用时后续合法轮建立适用计划，关闭不建。预览不分配新planId；源保存、S02 A-01 NO_CHANGE、未选份额不改计划（暂停的H02效果独立）。 |
| 原卖出责任未清 | 原已接纳/生效请求的固定量价、快照/计划和授权保留；不得逐Fill改原单S。已有本份额原自动止盈占用并不单独阻断可信止损观察；是否能依据实际完整余量形成适用计划和替换依据须核实际经济/责任，不能把free当完整量、虚构原责任解除或重叠占用。实际替换可行性及接管由ST-45。 |
| 原卖出责任可靠结束 | 真实全部退出则结束计划；剩余份额按新的完整余量/C/原B及适用快照核计划。原止盈零成交可靠撤清且basis及授权不变，保持原S/有效触发，不能借“重新建立”按普通费用变价重算；真实partial/basis实变则重建并新判断。原止损订单可靠拒绝或结束时原触发结束（ST-44），新动作须新的正式判断，不以原单结束自动挂单。 |
| 周期可靠结束、清理 | 封旧计划/触发新资格，保实际未清订单及必要遗留责任；尾量、残余成本、未知费用及逻辑容量按原owner处理，不假称全部退出。新周期不继承旧计划/触发，模拟独立留存。 |

普通估值变化与真正经济更正区分。可靠经济更正对已生效自动卖单的保护核查，沿 [TAKE-PROFIT原订单保护](TAKE-PROFIT.md#execution-protection)、[Trading/EXECUTION pf32-safety-cancel](../trading/EXECUTION.md#pf32-safety-cancel)、[Portfolio/ECONOMICS pf-32](../portfolio/ECONOMICS.md#pf-32)适用规则及R05 H01，由Trading核原完整授权、已实现部分、未成交责任、尾量、费用及原保护对应；不把原整份C/L机械套剩余单，不因正常partial或最新BNB估值超L判保护失效。仅确证原保护失效方可独立安全撤核，UNKNOWN保责任；不自动追价/改单/重挂。真实经济证明/原保护对应及H阶段按 [Portfolio/ECONOMICS pf-32](../portfolio/ECONOMICS.md#pf-32)、[Strategy/TAKE-PROFIT st-41](TAKE-PROFIT.md#st-41)；[ST-45](#st-45) 保止损接管独立授权。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-42-T01 · V-01/09/10 | 默认关闭、合法金额/百分比、0/负值/100%及未启用保留参数 | CONFIG原校验；关闭不造计划、不读独有依赖；合法源参数不因个别份额无S被拒。 |
| ST-42-T02 · V-09/10 | B1000/C1000或400、20USDT或2%、后续预算变更及实际partial | 有效L20/8，百分比一次规范化，B不变；用完整经济C而非现金成本。 |
| ST-42-T03 · V-09/10 / X-24/30 | 真实买入价格及毛数量、买费净Q、BNB历史费、原买晚到/独立share、部分卖出 | W取该share实际来源，不取委托价、成本均价或其他份额；真实C/Q及原来源/归属保持。 |
| ST-42-T04 · V-09/10 / X-24 | B=C1000、q10/W100/L20、费0.1%、tick0.01；多收费情景/量化 | 简单算例S98.10、P−19.981、前tick不足；实际求解完整情景及最低价证据，不假设单调。 |
| ST-42-T05 · V-09/10 | minNotional990而q×S981、q=0、尾量、S≥W、L≥C、非法/缺证数值 | 原计划受限，不为filters抬S、不缩q/C/拆单或猜价格；尾量/成本及独立事实保留。 |
| ST-42-T06 · V-05/09/10/20 / X-24/26 | 已建S、普通BNB估值/已覆盖收费变化、当前预计亏损超L、必要费用/支付未知 | S及原证明保留，超L不单独阻断；缺实际费用/支付/保护受限，不用估值变化撤核旧单。 |
| ST-42-T07 · V-07/09/10 / X-04/30 | 实际partial、归并或经济/精度实变、原止盈零成交可靠撤清、未知终态 | 实变失效旧适用性及触发，新可信余basis才重建；零成交且basis不变保持S；原固定请求及未清责任不改。 |
| ST-42-T08 · V-01/09/10 / X-02/30 | 真实改绑启用/关闭、未选份额、源保存/删除、S02 NO_CHANGE、预览 | 实际绑定变化按原规则，预览不建计划，未选及无变化不重建；暂停触发失效独立，原单保持。 |
| ST-42-T09 · V-04/05/09/10 / X-01/03 | 首次合法旧份额计划/触发同轮、COMMIT未知、同原轮重复、旧basis晚到 | 必要状态与正式轮同可靠提交，未证不发布或供后轮，不重复建立、无读时反算。 |

---

<a id="st-43"></a>
## ST-43 正式止损触发

**evaluateStop** — 统一正式轮的EXIT适用判断。可调用ST-42准备新合法计划、ST-44核原触发当前性；不独立调度、提交、预占或发单。

### 输入 / 输出

| 对象 | 内容 |
| --- | --- |
| StopInput | 原RoundInput/CalculationContext、EXIT及固定sell配置、实际完整经济、StopPlanResult/原触发及可信前态、当前合法R证据（新触发必需）、实际主控制/方向/人工锁/恢复及原责任/其他共同保护。 |
| StopDecision | 原Decision的适用内容：实际plan/trigger、R及依据（有实际观察时）、价格条件/触发资格、实际限制与结果、必要next；原EXIT/HOLD/SKIP/UNKNOWN等沿S07，不自造订单状态。 |
| STOP_LOSS Candidate | 原CandidateView kind=STOP_LOSS、同scope/symbol/roundKey/EXIT(shareId)、准确固定配置、实际q/S、完整计划/触发及原观察证据、适用控制/执行/经济/事实/影响修订及原时效；如有原自动止盈责任，附准确原接管判断所需依据，具体ST-45。不是独立卖出模式、接纳回执或取消操作。 |

<a id="trigger-algorithm"></a>
### 正式条件及优先级

```text
prepare or retain actual applicable stop plan per ST-42
check old trigger per H02 (invalidate only on actual defined boundary)
if disabled / no applicable plan: no new stop trigger
if old trigger status or associated responsibility unproven:
    restrict dependent new action; preserve original evidence
if proven no effective trigger and eligible for a new trigger:
    require legal formal observation R and actual automatic-sell authorization
    if R <= S and R < W:
        prepare actual new trigger, bind plan and observed round
    else no new trigger
if effective trigger:
    do not demand another R<=S crossing
    recheck actual current authorization and required protection
    if exact unresolved own AUTO_EXIT take-profit liability:
        only bounded takeover advice if ST-45 feasibility proven
    else if other unresolved sell liability:
        restrict new stop advice
    else if required current execution basis permits:
        prepare at most one STOP_LOSS advice(q,S)
    else retain trigger only within H02, record actual restriction
# all next state and candidate content subject to unified reliable round commit
```

新触发价格条件严格R≤S且R<W，等于S成立；无需先在S上方、金叉/反向买入信号、同根K线限制或H已激活。首次建立可信S的合法旧份额轮可以同时触发。缺合法R不建立新触发；不得用瞬间K线low、无成交承接价、事后补价、两轮间/停机/暂停触价补造事实。合法计划建立与新触发分别核所需证据，不凭已有计划猜已触发。只有有证原计划未建立或已实质失效且符合新计划准入才反算；读失败、原适用性待核或仅执行受限不当作无计划。原触发状态/责任未核清时亦不以“当前未证有效”冒充可建立新触发。

REAL/Shadow须已START且RUNNING、自动卖出开启、无相关人工锁及实际恢复限制；BT按原固定执行资格及历史钟，不套真实开关。关闭卖出时可有合法观察/展示及原H推进、适用计划处理，但不能登记待重开后可执行的触发；重新开启须新合法判断。暂停停止新正式轮及H/新触发。存在原止盈占用时可以观察可信完整份额止损条件，不推进冻结H或重复预占。新触发的可靠成立与当前能否建单分开；临时实际执行限制按H02保真实触发和原因，不以触发表示全部执行保护通过。

同份额合法有效止损优先，不同时产生FIXED/TRAILING和STOP_LOSS两个新Candidate，不在等待原止盈撤核时另起重叠卖单。计划未建立/失效或无关止损缺证时，独立可信止盈/人工仍按自身原条件核；存在有效触发但实际依赖未知时不得通过选择止盈分支绕过止损优先或原责任保护。完整合法H观察仍按S05；仅H缺证、无关买入信号/机会缺证不阻断可信独立止损。

<a id="fixed-execution"></a>
### 固定S执行与必要接管边界

实际止损为全量q的LIMIT GTC，原可靠计划S既是触发价也是提交限价。R远低于S或触发后回升仍不追价，不采用max(保护价,bid)、原T/F盈利门槛、H回吐线或市价卖出。H01已建计划不以当前估值重新证明必须P(S)≥−L；实际收费路径/来源/支付、全量及原资产责任、权限/账户/filters/客观真实写保护仍核。Trading按原候选/原接纳身份独立复核，T-ACCEPT后实际请求固定，原Claim/发送H及未知恢复按CONTROL/SYSTEM；未可靠结束旧卖出责任不得重复建立。已生效原单不随普通行情/触发失效自动撤改。真实成交可能优于限价，不能低于合法卖出限价，市场一直低于S可长期无法成交，L不是最终最大亏损保证。

模拟可靠建立后才观察原后续合法完成1s，close≥S且其他保护成立按原限价S成交（原全成/零成模型）；不以close改善成交价、不用high/low或触发秒倒推成交；原目标秒、建单时序、取消及可信检查点见 [Trading/SIMULATION simulation-common-order](../trading/SIMULATION.md#simulation-common-order)、[Trading/SIMULATION simulation-checkpoint-recovery](../trading/SIMULATION.md#simulation-checkpoint-recovery)、[Backtest/EXECUTION bt-19](../backtest/EXECUTION.md#bt-19)、[Shadow/EXECUTION sh-11](../shadow/EXECUTION.md#sh-11)，R05替代固定V3自动止盈定价部分，其余共同模拟规则保持。REAL/Shadow漏轮/停机不补历史观察，BT完整历史钟及原已证事实继续。

原止盈接管共用前置条件：同share准确QSP FIXED/TRAILING原责任、先证解除后按S合法替换可行、未知查原身份、不重叠占用、不cancelReplace；原止盈零成交且依据不变保有效触发，真实partial实变须新计划/新合法判断。取消与后续新卖各自稳定原操作及授权，原责任未核清不建替代单。实际取消流程、原操作回执及替换可行性见 [ST-45](#st-45)；人工/外部/其他份额/买入/已有止损单不属该接管。独立经济安全撤核仍按原授权，不被止损开关取代。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-43-T01 · V-09/10 | S98.10/W100，合法R98.10/90/98.11/100；之前未在S上方 | 前二满足，后二否；不要求穿越、反向信号或H激活。 |
| ST-43-T02 · V-02/09/10/20 / X-26 | 无成交承接、high/low触价、过期/未来/缺证R、轮间/停机漏点 | 不造新触发，不补轮；只有真实合法R可证明新价格条件。 |
| ST-43-T03 · V-04/09/10 | 首次建计划轮原旧share、多个旧share不同绑定、本轮新买及错scope | 原旧份额可同轮建plan/trigger；完整对象、每EXIT一候选；不卖本轮新仓或跨运行。 |
| ST-43-T04 · V-09/10 / X-05/18 | RUN关卖/双关、关买、PAUSED、锁、恢复门、重开卖；BT固定运行 | 合法观察与自动授权分开；关卖不登记有效触发，暂停不新轮，重开新判断，关买不单独禁止止损。 |
| ST-43-T05 · V-09/10 | 无关H/买入指标缺证、H因原卖单冻结、计划缺证但独立止盈可信、同share两个退出条件 | 独立可信止损/止盈按原条件，合法止损优先且无重叠；不推进冻结H，不借其他分支绕实际保护。 |
| ST-43-T06 · V-05/09/10 / X-03/24 | R90/回升105、bid变化、原T/F、普通估值超L及动态filters/支付缺证 | 固定S98.10、全量q，不取bid高者或T/F，不追价；实际共同保护缺证受限，触发不等成交。 |
| ST-43-T07 · V-05/09/10 | 本份额旧自动止盈、其他未清责任、替换可行性缺证、原触发有效 | 仅有证ST-45前提才拟接管依据，无重复占用/自动撤非目标单；本批不宣称接管实现。 |
| ST-43-T08 · V-12/13/15 / X-11/22 | 模拟可靠建单后close低于/等于/高于S、无成交、触发秒/未来目标 | 低不成交，等于/高于且保护齐按S；无成交/建单前不撮合，无真实Claim/私有调用，不补停机秒。 |
| ST-43-T09 · V-04/05/09/19 / X-01/03/08 | 计划/触发/候选/必要进度任一写失败、ACK丢、重复原轮及GET/SSE | 全成或全无；未证不发布，原身份新RC/封迟到；GET/SSE无补算、发单或状态写。 |

---

<a id="st-44"></a>
## ST-44 有效触发保留及失效（H02）

**checkStopTrigger / applyStopEffect** — 原正式轮及原控制、应用、事实/订单恢复、运行终止路径共同消费实际规则。不是独立任务/触发重试服务。触发的有效性、当前可执行性及已发生原请求责任分别核。

<a id="trigger-validity"></a>
### H02唯一有效边界

| 事件 | 原未完成触发及后续动作 |
| --- | --- |
| 普通行情下跌/回升 | 保留有效触发；新轮无需再次满足R≤S且R<W。 |
| 关闭买入（卖出仍合法） | 不单独失效触发；共同controlGeneration变化仍按原候选当前性核，不拿原Candidate直接执行。 |
| Candidate正常到期、暂未被接纳 | 触发按原依据/授权保留；仅新合法正式轮当前Candidate可供新接纳。 |
| 等待准确原止盈可靠撤核 | 保留原有效触发及实际原责任；未知先核、无替代单。 |
| 临时执行限制、缺证或暂不能接纳 | 未证实质失效不机械删触发，实际依赖禁止新动作；恢复后核原计划、授权及原责任仍适用。缺证不能显示当前资格已知true。 |
| H01普通预计费用估值/已覆盖收费变化 | 保留；不重算S或单凭超过L失效，实际必要保护仍核。 |
| 主暂停、关卖 | 原未完成触发新自动执行资格失效，与实际控制变化及必要旧路径栅栏、回执可靠一致；重开/恢复不复活。 |
| 人工锁定相关logicalBuy | 原未完成触发失效；准确原锁影响其相关份额，解除锁仅允许新的合法判断。 |
| 当前share真实sellSnapshotId变化（含启用/关闭） | 原触发失效；原计划适用性按ST-42/原应用处理，不改已有原订单。NO_CHANGE及未选份额不因应用请求本身失效。 |
| 份额经济basis/实际计划实质变化 | 原触发失效，按新可信计划及合法当前行情重新触发；不以普通价格/无关修订变化冒充实变。可靠历史更正若破坏原实际触发证据，旧证据不再提供资格；影响未证先限制，恢复只按真实可证依据。 |
| REAL/Shadow全程序重启 | 旧未完成自动触发失去新发送资格，保计划/历史原证及未清责任；逐运行本人恢复后新判断。普通短时缺证/同进程未知按真实影响与原核查，不等同全重启。 |
| 止损订单可靠建立 | 该触发完成建立责任的用途，后续由Trading原请求/订单承担；不再新触发/接纳同责任。 |
| 原止损订单可靠拒绝或结束 | 原触发结束，不直接复用；核真实拒绝原因、实际余量及当前合法条件/原有界预算，后续新正式轮重新判断。 |
| 运行/REAL周期结束 | 可靠封闭原新执行资格，按owner终止及安全清理；不自动撤销交易所遗留单、不继承到新周期。 |

上述H02来自 [R05][r05]，未新增失效条件。原触发使用实际已知当时合法R及原授权；正常当前价格变化或原R随时间自然过期不否定当时观察。对原观察的可靠更正属于实际证据适用性核查，不补造历史触发。原仍有效触发不需每次重证价格触及条件，但每个新动作所需当前真实保护、原有效计划/授权、时效及责任必须重新核。BT可信历史接续按原检查点/固定历史时钟，不能套用REAL/Shadow重启重新触发规则；原历史事实/原轮防重保持。

<a id="trigger-identity"></a>
### 原身份、候选及实际请求

原triggerId在同一适用计划/份额及实际有效触发期间保持；新轮不重复登记触发/替换原观察时点。不将同一触发的多轮Candidate当成多次触发；各Candidate仍有稳定原(round,subject)身份、实际控制/应用/执行/事实修订及独立时效。REAL/Shadow候选最迟下一计划点前有效，漏轮不延长；BT按历史位置，不套墙钟TTL。只有可靠正式轮结果可读，Trading复用原readCandidate/readEligibleCandidates/recheckStrategyBasis及自己的唯一接纳保护（S07定完整API），不从触发ID直接发单。关买等保留事件可使旧候选不再当前，不能用旧候选或重设其代次绕检查；新合法轮可引用同一个仍有效triggerId。

| 责任阶段 | 处理 |
| --- | --- |
| 仅trigger / 未接纳Candidate | 无资产预占或订单；按实际失效/保留条件，候选过期不单独结束触发。 |
| 暂不能接纳或普通候选拒绝 | 核实际原因；不能仅以“Candidate被拒”当作原止损订单可靠拒绝；若原因证实H02实质失效则结束旧资格，否则按H02限制/保留。 |
| 已T-ACCEPT或取消接管已建立原操作、实际发送知识未明 | 原请求内容/量价/预占/取消身份及实际责任保持；沿原身份核查，不以触发保留或失效代替原请求处理，不换键、重领Claim/Permit或建重叠请求。确证未交接且旧迟到路径封闭才解除确定未用责任。 |
| 原止损请求已可靠形成订单或可靠拒绝/结束 | 后续真实订单责任或对应原结局为权威，触发按H02完成/结束；不以旧触发再发送。明确失败先核原原因、当前资格及有界预算，不因持续触价无界自动重试。 |
| 控制/改绑/计划失效与原发送竞争 | 失效先成立则不再取得新的发送资格；已越真实发送H的原请求/取消及既成事实继续核原身份。旧触发失效不倒推原请求未发送、释放占用或自动撤已生效订单。 |

同份额已有止盈责任的接管取消与新止损发单使用各自稳定原操作身份；原控制失效后，已发送取消仍核原责任，但可靠取消结果不能复活失效触发。ST-45完整定义该流程，本稿不额外建立接管状态机。人工仅撤销已挂止损单而不锁定相关logicalBuy或关闭自动卖出时，原单可靠结束后新的合法正式轮仍可能触发新止损；页面明确提示，不增“撤销即永久禁止止损”标记。人工及独立原保护确证失效安全撤核的许可分别按自身规则，客观禁写不绕过。

<a id="round-commit"></a>
### 可靠提交、实际影响及查询

沿 [SYSTEM全序][coordination]、[DATABASE事务][transactions]、[原正式轮][evaluation]、CONTROL原[封闭](CONTROL.md#round-closure)及[控制事务](CONTROL.md#control-transaction)、APPLICATION[确认事务](APPLICATION.md#application-transaction)：

1. 固定实际完整旧份额及BUY_SLOT、原实际sell绑定/可信前态、Market固定内容及Portfolio完整事实/经济/影响修订和必要控制。门外计算ST-42/43/44实际next，不先写计划/触发或发布候选。
2. 原正式轮在实际必要资源全序及共同短门下最终核原键、完整对象、状态/绑定/控制/执行/实际依赖修订、时钟与价格/费用适用性；资源变化退出重取，门内不联网/长查询/大计算。真实限制或待交影响先生效时阻止旧计算晚到；原轮先可靠成立则保实际历史，后续真实失效封新资格。不能只靠异步通知/页面判断。
3. 必要当前计划、触发建立/失效、实际H/指标等适用状态、原关键行为、可信轮进度及实际Candidate同一可靠原子提交；首次同轮建计划和触发时不可留下半成功资格。控制/改绑的真实触发失效与所属原命令实际效果/回执同提交；人工锁、真实订单/经济变化由原owner可靠发布保护，Strategy按实际合法事务核对应状态，不复制原事实权威。P03/P04/S07须验证实际跨owner原子性/无空窗。
4. 复用strategy_share_state、strategy_key_event、strategy_key_round、strategy_candidate及原运行头/操作回执。实际计划建立/实变、触发建立/失效/结束及必要实际责任引用保存真实依据；即使该触发当轮无Candidate，也保必要关键事件及实际R/计划/授权/轮引用。凡有任一Candidate的轮保完整实际判断及证据，普通无动作轮不恢复完整历史或最新完整副本，不为每次相同触发/等待/UNKNOWN写永久轨迹。原未清责任、必要关键证据和原经济/来源引用不能随普通历史清理丢失。
5. COMMIT/ACK未知保原键/可能效果、待核责任及实际限制；按[共同未知恢复][recovery]原排他等待旧事务结束后以新READ COMMITTED核完整原子效果、实际原状态/事件/回执及迟到封闭，未证不发布、不换键重做、不从查无/最大轮号/当前S相等推断结局。后续只按原合法新轮/历史接续规则处理。
6. CONTROL ST-18/19只读真实计划/触发及理由，Trading/Portfolio原公开查询组合实际订单、成交、费用及经济。显示未开启/待计划/实际可用/受限、有效触发/失效/结束、原等待撤核/未知/已挂/partial/结束等实际含义，不另建订单状态投影权威。旧S可作历史诊断而非当前许可，未知不填false/0。GET/SSE/打印不反算S、不登记触发、不查询外部私有数据进行修复或发单；历史/展示见 [HISTORY](HISTORY.md#functions)。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-44-T01 · V-09/10 / X-04 | 有效触发、普通回升/下跌、关买、Candidate过期、同一原plan及授权 | 同triggerId/原观察保留，新合法轮才可形成新候选，不需再次跌破；旧候选不延长/换代次复活。 |
| ST-44-T02 · V-09/10/20 / X-04/26 | 等待原撤核、动态filters/暂缺证据/暂不能接纳、H01超L、恢复 | 保原实际触发及责任，缺证限新动作，恢复核实际适用性；不因普通费用重算S或绕支付/时效保护。 |
| ST-44-T03 · V-09/10/18 / X-05 | pause/关卖/再开启、同值NO_CHANGE、关买、实际控制先后 | 实际暂停/关卖同提交失效，不复活；关买或同值不单独失效，旧候选仍核；原责任保留。 |
| ST-44-T04 · V-01/07/09/10 / X-02/04/30 | 人工logicalBuy锁/解除、真实改绑、未选、原basis实变、原R历史更正可能影响资格 | 准确影响范围内失效或受限重核；解除不复活；真实新计划及新合法观察才再触发；不追改原历史。 |
| ST-44-T05 · V-05/09/10/15 / X-04/18 | REAL/Shadow全重启、短断线/同进程未知、BT可信历史接续、周期结束 | 重启旧未完触发失去新资格逐运行恢复；短时未知按实际边界；BT不套墙钟、可靠原事实防重，结束不继承。 |
| ST-44-T06 · V-05/09/10 / X-03/04 | Candidate暂拒、原止损订单可靠建立/拒绝/结束、拒绝原因及有界预算 | 区分候选拒与真实订单结局；可靠订单建立转原责任，拒绝/结束旧触发结束；新的合法轮方可再判断，不无界重发。 |
| ST-44-T07 · V-05/09/10 / X-03/04 | 原T-ACCEPT、Claim/发送H或取消未知，触发失效与实际发送先后 | 原请求/取消身份及固定内容、预占/责任保持；未证不猜失败/释放/换键；失效后不新增动作，H后原事实继续。 |
| ST-44-T08 · V-07/09/10 / X-04 | 旧止盈零成交可靠撤清、撤中partial实变、全部退出，控制期间失效 | 依据/授权不变保S及有效触发，新轮候选；实变新计划新判断，全部退出终止；控制失效不能从取消结果复活。ST-45展开实际接管。 |
| ST-44-T09 · V-09/10/18 | 本人单张取消止损单、未锁/未关卖与已锁/关卖，原独立安全撤核 | 明确提示原单结束后新轮仍可能再触发；原锁/开关保护保持，原独立撤核按自身授权，非恢复旧触发。 |
| ST-44-T10 · V-04/05/09/19 / X-01/03/05 | 原轮计划/触发/关键事件/进度及候选逐写失败、控制/改绑回执未知、原键重送/旧计算迟到 | 原所属事务原子性、真实影响即时保护、原排他新RC/封迟到；未证不发布/供后轮、不重复触发。 |
| ST-44-T11 · V-10/18/19 / X-08/22 | 无Candidate触发关键事件、普通等待多轮、候选过期、旧原单引用及GET/SSE | 必要实际R/计划/授权和未清责任保留，普通无全轨迹；只读真实有效/未知/历史及原订单状态，不写或授许可。 |

---

<a id="st-45"></a>
## ST-45 原自动止盈责任接管

**prepareTakeoverBasis / recheckStrategyBasis（内部）** — 在现有STOP_LOSS Candidate及原Trading请求/取消合同中附实际接管依据，不是新的交易类型、独立撤单Candidate、公开手工触发接口或持久接管任务。继承 [R05][r05]、[实际接管合同](../trading/EXECUTION.md#tr-13)、[CONTROL原订单边界](CONTROL.md#order-boundary)、[S05原订单保护](TAKE-PROFIT.md#execution-protection)。仅准确同share的QSP FIXED/TRAILING自动止盈责任可接管；目标是可靠终结该责任，再由新的合法正式轮决定是否建立固定S止损单。每份额同一时刻最多一项未结自动卖出责任（含已接纳未发、可能已发、已生效、撤中及未核清）。不同时占用、不cancelReplace、不将接管与新卖出合为一项原子外部动作。

### 输入 / 输出

| 逻辑对象 | 实际合同 |
| --- | --- |
| TakeoverInput | 原StopInput、实际有效plan/trigger及适用授权、当前EXIT/share及完整经济basis；由允许方向的原公开事实取得准确原止盈责任、其量价/发送知识/占用、已知成交/费用/经济及影响头。REAL另核准确稳定账户/环境、symbol及来源、公共与运行资产/权限；模拟只自身scope和固定条件。 |
| OriginalExitBasis | 原Intent/OriginalRequest、来源Candidate及真实退出kind、scope/symbol/share/logicalBuy、原固定卖出快照/保护、原请求/委托身份、原数量/限价及准确未清责任、原reservationRef、实际发送知识、外部或模拟订单及覆盖、已存在CancelOperation和待交影响/必要修订。订单号未成立/未知须如实，不能把显示状态、查无、当前可卖量或当前策略配置当原责任证明。 |
| ReplacementCheck | {applicablePlanRef,triggerRef,oldResponsibilityRef,conditionalQ,conditionalS,economicBasisRef,ownReleaseBasis,dependencyRefs,verdict,reasons[]}；只表达基于目前可证事实、在准确原责任可靠解除后的合法替换可行性；PROVEN_FEASIBLE / PROVEN_INFEASIBLE / UNKNOWN为逻辑三态，不新增持久状态。conditionalQ/S非新请求固定量价或预占，不是未来保证。 |
| TakeoverBasis | 原STOP_LOSS Candidate.basis的适用部分，含准确原plan/trigger、实际原责任身份及适用阶段、ReplacementCheck、实际授权及修订；可靠整轮提交才可被Trading用于本次接管准入，不授直接发/撤。 |
| 原操作结果 | 原Trading终结请求、取消及后续新卖出各自原身份/回执；结果如实表达有证终结、原操作未决/拒绝/已生效等，不由Strategy生成撤单成功状态。ST-18/19复用实际计划/触发只读视图，结合原Trading/Portfolio公开结果展示。 |

以上为原DTO适用内容，不新设第二套接口/数据权威。Strategy通过既有RoundEconomicBasis及原公开实际影响/责任投影取得必要事实，沿原Candidate查询/复核提供Strategy依据；Trading主动消费及最终核自身原责任，并与Portfolio/Account按既有公开能力核实，不由Strategy反向访问Trading私表、发起私有查询或持资源锁调用网络。准确字段、公开事务参与及真实来源见 [PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[PF-37](../portfolio/DECISION-INPUT.md#pf-37)、[AC-05](../account/SOURCE.md#ac-05) 及 [TR-13](../trading/EXECUTION.md#tr-13)；Candidate完整读取/复核接口见 [ST-50](EVALUATION.md#st-50)，模拟实际时序见 [TR-17](../trading/SIMULATION.md#tr-17)。

<a id="takeover-feasibility"></a>
### 撤核之前：替换可行性不是预占

1. 原合法正式轮核有效计划、真实触发及H02适用性；RUN/卖出开启、无相关人工锁/恢复限制，客观保护适用。BT按固定执行资格；关买不单独失效触发但原Candidate当前性仍核。原止盈占用冻结H，并不使独立可信止损不能观察；不借接管推进H。
2. 核准确原share同一QSP自动止盈责任及真实发送知识、原请求/订单/取消关系、当前实际成交与余量/经济。若原始身份、实际责任或必要依据不可证，先限制新接管动作，沿原身份核查；不得猜这是自动止盈单。只选择同一准确share，不按logicalBuy整体、同symbol、价格或当前模式名称自动扩大取消范围。人工/外部/他份额/原买入/原止损单以及未归属订单均不在接管授权内。
3. 依据现有可信资料作**条件性替换检查**：假设仅这一原责任依法可靠解除，真实剩余经济basis及其他依赖不变，检查按当前适用计划S、全部合法q是否具备合法全量替换条件；按H01保原S，不用bid取高或T/F，不仅因已覆盖费情景的普通估值超L否决。若真实已发生partial、费用或数量/规则实变，先核当前实际适用计划及触发；旧触发失效不能靠模拟解除占用而复活。
4. 条件性可用量只允许剔除有证同一原责任对应的将来可解除占用（以真实locked和原reservation的可证并集处理），不得把可能成交部分当必然释放，不双加同一份locked/预占，不借其他运行/外部单/遗留/人工锁定资源。核实际完整Q/C/q、适用静态及动态filters、价格精度、费用覆盖/支付、来源/账户身份、反向订单/STP、原公共及运行资产依赖。不能因为当前free不足就把自身原自动止盈占用当不可卖全仓，也不能因假设解除就授真实预占。
5. 依据充分且在上述限定假设下能形成合法替换，才准备有界接管建议；已知无合法S/全量、必要费用/来源/执行保护等受限或无法证实必要替换条件时，不为接管盲目撤销原止盈单。保真实原因及仍适用触发，不重算原S、缩量或提前挂单。不要求预测撤中未来成交；实际未来变化由可靠收尾后新的合法判断处理。该检查不是已解除证明、交易许可或成交承诺。

条件算例：同share Q=q=10、原自动止盈唯一预占10，实际free=0且有证locked=10为同一原责任；若原责任无新增成交地可靠终结，条件性可用量可以为10（不是20），且其他保护均可信时可以建议接管。原单依然未清时实际新预占为0。若S98.10×10=981而适用minNotional990，条件替换不合法，不得为此撤单或抬S至99。若撤中成交4且实际余6、完整C由1000按实际原成本结转为600（仅同成本且费用分配可证的简化例），原q/旧basis实变，不能继续把条件性10当真实可卖量，必须按原B及剩余真实basis新计划、新触发和新候选。

<a id="takeover-flow"></a>
### 原责任分支及处理顺序

| 真实原阶段 | 允许的处理 / 禁止 |
| --- | --- |
| 原止盈仅有未接纳Candidate，无已成卖出责任 | 同份额有效止损优先，原候选按原当前性/实际优先级失去冲突新接纳资格；不虚构原订单或占用，不发取消。若准确证明无其他未结卖出责任，按正常STOP_LOSS候选接纳规则处理。 |
| 原止盈已接纳，可靠证明未越不可撤回发送H（模拟未合法建单） | 在接管当前合法且替换可行时，按原请求排他及全部迟到发送/建单路径封闭，原请求有证终结，可靠解除确定未用责任及原占用。无需发送交易所取消，不因原Claim存在就猜已发/未发，也不删除或重领Claim/Permit。终结未交接原路径与新止损接纳分开；新卖出仍须后续合法新轮。 |
| 发送知识MAY_HAVE_BEEN_SENT、原接纳/Claim/发送结局未明 | 先按原request/clientOrderId/准确归属核原请求及覆盖，保可能责任与实际占用。查无、404、openOrders空、超时、进程退出、Claim日志缺失不证未发或未受理；不盲发取消、不建替代卖单、不换请求键重发。已确证接受则走准确订单分支；确证未交接且封闭或有证未受理后按原真实结局收尾。 |
| 原自动止盈有效单（含部分成交） | 当前接管授权及替换检查可证，且无未决原取消冲突时，仅对原准确单张QSP自动止盈必要未成交责任可靠登记/执行取消；允许部分成交单，不恢复ONLY_NEW及STOP模式，不批撤或cancelReplace。原取消无权改变已成Fill，可能继续撮合。 |
| 原取消已经登记/发送/未知（含独立人工或安全取消） | 不创建重复取消或替换另一授权标签，按原CancelOperation及其独立授权/发送知识核真实责任；原已合法发送或原实际建单/取消结果继续处理。即使新一轮仍有效触发，也不能绕原未决责任重复取消。 |
| 已有原止损、人工、第三方、其他份额等责任 | 不适用接管，不自动撤改；实际相关共同保护限制新动作，独立有证操作各核自身权限。 |
| 原责任已可靠结束 | 不再取消；按下节实际闭包及原触发/计划适用性处理，不能从“已结束”状态字样直接发新止损。 |

同一可靠Candidate的接管依据只是本次建议，不能同时可靠接纳一个新STOP_LOSS卖出request及其份额预占。Trading登记原接管取消/封闭未发责任前核当前有效Candidate及适用触发、原授权、实际替换可行性和真实依赖；使用既有原readEligibleCandidates/recheckStrategyBasis语义（[原EvaluationApi][evaluation-api]），不把过期Candidate当新接管许可。可靠成立的CancelOperation是独立原操作，后续按其真实取消条件/当前授权/适用依据与H02复核；不能把新卖出Candidate的TTL机械作为取消结果或撤核责任的到期。旧Candidate已失效不能用于新操作；原已可靠登记的取消不得借其他轮更新旧固定内容、延长或重获原调用资格。

<a id="takeover-cancel"></a>
### 单张撤核、发送保护及原未知

复用 [Trading数据对象][trading-data] 的CancelOperation、OriginalRequest、DispatchClaim（REAL）、ExchangeOrder/SimOrder、Fill/fee、EconomicDelivery及Portfolio唯一原reservation；不新增TakeoverTask、接管生命周期表或独立调度服务。原候选或原责任查核经原有界后端编排；不因浏览器刷新/轮询触发接管或续开查询/重试预算。

| 边界 | 合同 |
| --- | --- |
| 原取消登记 | 真实cancelOperationId及原目标（交易所/环境/账户/symbol/orderId及对应原请求；模拟准确原simOrder）、scope/share、R05接管来源、实际trigger/plan/candidate、原可行性/授权及适用条件和修订、固定原取消内容与可靠回执。重复同原键同内容查原结果，异内容冲突；原取消受理不等于新卖出预占。P03核原实际唯一性、同一原目标的并发取消互斥。 |
| 原封闭及实际发送前 | 门外准备真实事实/必要可行性及影响范围；按 [SYSTEM资源全序][coordination]：REAL_WRITE_INTERLOCK→原操作→scope/control→Account来源/影响→Trading原请求/事实→Portfolio公共及运行资本→实际logicalBuy/share/application必要资源。无网络/长查询/分页/大计算在共同短门，资源变化先退出重取。最终核原作用范围、取消授权、实际控制/人工锁/恢复、触发计划适用性、原责任/取消当前性及客观禁写，实际替换可行性依赖失效先限制并核查，不用旧布尔值放行。 |
| N1 真实取消 | 沿 [Trading/EXECUTION n1-boundary](../trading/EXECUTION.md#n1-boundary)、[Trading/EXECUTION n1-claim-h](../trading/EXECUTION.md#n1-claim-h)、[Trading/EXECUTION cancel-transaction](../trading/EXECUTION.md#cancel-transaction) 适用合同及R03/R05：终生OS排他、短门、唯一持久Claim及仅该明确成功调用的一次Permit、最后当前性/来源预算和唯一真实出口；取消请求固定内容，禁止重领、转移、自动重试/重签或换原键。同原request/cancel至多进入一次不可撤回路径，非交易所exactly-once保证。取消不套新单预算/信号/新单报价；R05额外替换可行性及自动授权仍核。P03实际请求/适配及出口验证。 |
| 发送H竞态 | 暂停/关卖/锁/实质依据失效或客观禁写先可靠成立，未越H原取消不再获发送资格（关买本身不失效触发，其他实际当前性仍核）；已越取消H则原操作按准确身份继续核，不倒推未发、恢复原Permit或撤回已发生取消。原订单同时可能成交。之后可靠取消也不复活失效触发，不自动建替代单。 |
| COMMIT / 取消结果未知 | 原取消登记、Claim或本地封闭提交未知按原排他等待旧事务结束、新READ COMMITTED核完整原结果和真实迟到封闭；只有原明确成功Claim的原调用才可能持Permit，查询发现Claim不授重发。发送后超时/响应丢失/限制失败/查无不证目标已取消或未成交；保原操作、原订单及可能责任/占用，禁止替代发单及换键重复撤。 |
| 明确失败或有证结束 | 记录准确原结局、原因、实际外部事实及必要经济影响。明确取消拒绝不等于订单结束；核真实目标、失败原因、原操作已核清、当前合法授权及原有界预算，确有新的合法取消需要时才按当前合法新轮/原保护流程登记新的原操作，不无界重试。已确证无剩余取消必要则查真实闭包，不补取消。 |

原取消与后续新止损分别使用自己的稳定原操作身份；不因取消登记/成功/发送知识变化就释放旧资产或以同键替换payload。已有实际可靠的取消原结果按原键重用，不覆盖后来原订单状态。安全撤核、人工取消、接管三类授权可指向同一原单，但不能相互借权限，也不需要为三类授权建三套取消实现。

| 授权来源 | 适用边界 |
| --- | --- |
| 本人准确单张取消 | 实际目标、本人确认、当前取消权限及原客观保护；独立人工许可不由本次触发授予。 |
| 原保护确证失效的安全撤核 | 真实经济更正且按原保护/余量/实际费用及对应关系确证失效；可独立于新Strategy自动判断、H02与关卖执行原许可，不以UNKNOWN、普通估值超L或接管失败推出。 |
| R05止损接管取消 | 实际仍有效触发、同share原自动止盈、先核替换可行性、主运行/自动卖/原锁与恢复门、适用客观保护；不恢复STOP/ONLY_NEW。 |

三者均不能绕准确账户身份、灾后只读、客观禁写、原责任及N1。真实自动退出责任仍只有一份；不把取消操作本身视为一份新的卖出预占。

<a id="takeover-closure"></a>
### 撤中成交、经济闭包及下一合法正式轮

撤核期间原Fill、费用、经济更正及账户事实继续可靠处理，取消结果与成交事实独立。沿SYSTEM原T-PAGE/T-MERGE/T-ECON及[N2/N3共同事务][transactions]，按真实原根、准确业务身份及来源修订保实际待交影响；未应用新事实不能沿旧正常投影放行。原订单终态、取消原结局、实际全部有关成交/费项、经济应用回执及可证剩余责任均须对应；已证某修订全部经济应用不因运输ACK尚在途无条件冻结，但旧ACK不能清新pending。仅有证不再承担的原责任才可靠解除确定未用占用；消费部分不虚构资金返还，取消成功不能释放尚有持仓/尾量的logicalBuy容量。经济事实独立照实，原可靠终结/释放及必要回执与实际原影响保护可靠衔接，不留两个owner都无pending的放行空窗。实际来源覆盖见 [AC-04](../account/SOURCE.md#required-coverage)；真实来源、原锁/SQL及经济闭包仍待工程验证；不在本稿规定交易所最终状态证明的具体字段。

| 原可靠收尾后实际状态 | 下一步 |
| --- | --- |
| 原份额实际全部退出 | 结束接管及对应计划/触发；不建新止损。尾量/残余成本/未清事实如实保留，不用q=0或界面0冒充完全退出。 |
| 无实际basis实变且原触发仍有效（如零成交取消成功） | 保原plan/trigger/S及历史观察，不因普通价格回升/已覆盖费用变化要求再次跌破或重算S；下一新的合法正式轮核当前所有依赖后方可拟一项新STOP_LOSS Candidate。 |
| 撤中partial或其他实际事实导致basis/plan实变 | 原触发失效，原计划适用性按ST-42重核；据真实余量、完整剩余C/Q/q、原B及W/配置/费用重新建立适用计划，以当前新合法R/授权重新判断，不沿原数量、S或Candidate直接发单。 |
| 期间暂停/关卖/锁/改绑/全程序重启等H02失效 | 即使原单零成交可靠结束、原S仍适用，也不复活原触发。新合法授权及正式观察条件成立后才可新触发。 |
| 原订单/取消/成交/费/经济/剩余责任或闭包仍未知 | 保原责任和依赖限制，不建替代单；沿准确原身份/实际待交继续核查，不猜已结束或可释放。 |

未可靠结束原卖出责任期间沿[S05冻结](TAKE-PROFIT.md#freeze-recovery)保旧可信H/basis，真实经济继续，不逐Fill建阶段，接管不重置。原实际可靠结束后依[S05阶段处理](TAKE-PROFIT.md#compatibility-algorithm)：无实变KEEP，实变/新basis/相关责任可信且有余TRAILING建未激活无H阶段，全退出END，缺证RESTRICTED，其他人工锁等独立保护不清。无关H缺证不阻独立可信新止损；共同经济缺证仍限制。原止损单可靠建立后由真实订单责任承担，partial按固定原S、不追价/补卖；终结后原触发结束。R05不是最大亏损保证。

模拟使用同一业务顺序但只自身历史/实时处理栅栏、固定模型及原simOrder/Observation/经济身份；原模拟取消可靠先于合法观察则余量不再撮合，观察先可靠成立保原Fill/经济。原观察/取消未知不提前释放或生成重叠替代单；新止损候选须新合法正式轮，可靠建单后按原唯一目标及后续合法完成1s观察执行S。BT可信检查点按原历史处理顺序恢复，不重复经济或成交；Shadow停机不补观察/触发。无真实门/Claim/Permit/私有调用或公共BNB。P04验证实际模拟顺序、故障及结束；REAL周期结束保原遗留交接及独立安全清理，不为接管自动取消遗留订单/继承旧触发。

<a id="takeover-storage"></a>
### 数据、页面与轻量化

Strategy仅保原plan/trigger、实际接管建议和必要关键依据，原Candidate同一EXIT唯一；Trading原请求及CancelOperation保存准确原授权/目标/结果、原订单/事实待交及发送知识，Portfolio维护唯一占用/经济及可靠释放。等待撤核、原责任待核、替换受限等由这些可靠事实组合为实际查询结果，不新增状态机权威或定时重试任务。状态变化以原owner实际事务发布，Strategy原轮next及候选仍同[原正式事务](#round-commit)可靠提交；不把跨网络接管整个过程冒称单次ACID事务。实际未决责任及其必要引用不随普通判断清理或过期消失。S08历史按原FIXED/TRAILING/STOP_LOSS/MANUAL实际订单原因及关键行为显示，真实已实现收益只读Portfolio。CONTROL ST-19及原订单查询分别展示计划/有效触发、受限/等待撤核、原单结果、替代单实际状态及成交，取消成功不显示止损已成交；无证显示待核。GET/SSE/打印业务写0，不在查询时发撤、补算S/H或触发。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-45-T01 · V-09/10 | 同share有效触发和未接纳FIXED/TRAILING Candidate；他份额独立责任、已有STOP_LOSS/人工/外部/原买单 | 同share止损优先、旧未接纳冲突候选不接纳；仅准确原自动止盈可接管，不虚构占用/发取消或波及非目标。 |
| ST-45-T02 · V-05/09/10 | Q=q10、自身原预占及locked10、free0；另有独立他笔占用或未知归属 | 条件替换仅按同责任并集且有证的将来解除范围核，不算20/借他笔；原未清时新预占0，不因free0丢完整Q。 |
| ST-45-T03 · V-09/10/20 / X-24/26 | S98.10/q10/minNotional990、动态filters、必要费用/支付/身份缺证、H01普通估值超L | 不具合法替换/缺必要证明不为此撤；不抬S/缩量/改T/F，不单凭超L禁止已证适用固定S。 |
| ST-45-T04 · V-05/09 / X-03/04 | 原T-ACCEPT未发、Claim存在但有证未H且封全部迟到路径；旧worker/控制与封闭竞争 | 仅确证未交接才终结并解除确定未用责任，无交易所取消、不重领Claim；可靠封闭后新轮另建新候选。 |
| ST-45-T05 · V-05/09 / X-03/04 | MAY_HAVE_BEEN_SENT、查无/超时/404/空活动单、后来有证已受理或未受理 | 原身份核真实覆盖，未知不释放/重发/盲撤或建替代；有证结局分支收尾。 |
| ST-45-T06 · V-05/09/10 / X-03/04 | 原止盈GTC有效/已partial、准确原目标，另一份额同logicalBuy、人工/安全取消并发 | 只准确单张自动止盈未成交责任，部分成交合法接管；同目标原未决取消互斥，不ONLY_NEW/批撤/cancelReplace或叠加授权。 |
| ST-45-T07 · V-05/09 / X-03/05 | 当前Candidate登记接管前到期/触发失效，原CancelOperation已可靠登记后Candidate到期 | 新接管必须当前候选及真实授权；已成立原取消按自身条件核，过期不抹原责任、不延长/更新旧候选或重复登记。 |
| ST-45-T08 · V-05/09/15 / X-03/05/18 | 暂停/关卖/锁/改绑/灾后禁写与原取消H或模拟可靠取消竞争；关买与重启 | 原先后确定，必要授权失效先行阻新发送，H先行保责任；关买不单独失效触发、原候选仍核；重启不重领，不复活旧授权。 |
| ST-45-T09 · V-05/09 / X-03 | 取消登记/Claim/封闭原事务逐写失败、COMMIT ACK丢、重复原键/异内容、实际取消超时 | 原排他新RC及迟到封闭；可靠同键原结果、异内容冲突，Claim只明确成功原调用；未知不换键/重撤或释放。 |
| ST-45-T10 · V-05/07/09/10 / X-04/30 | 取消返回成功但原Fill/fee/经济未齐，T-MERGE待交、旧ACK、真实locked/占用仍未核 | 实际终态与事实闭包分离，新动作受限，保原占用及待交；仅准确原根经济回执和真实剩余责任证明才解除确定未用。 |
| ST-45-T11 · V-09/10 / X-04 | 原零成交可靠取消、basis/授权不变、行情回升；普通BNB估值变化 | 保原S/trigger及原观察，新的合法轮及当前Candidate复核后按S；不再要求R≤S、不按新估值重算或自动挂单。 |
| ST-45-T12 · V-07/09/10 / X-04/30 | 原Q10/C1000，撤中成交4，实际余6/C600（成本结转可证），或全退出/尾量/实际经济更正 | 真实经济及原B保持，余basis实变失效旧触发并新计划/新R，全部退出结束，尾量/成本及逻辑容量不虚构释放；不自动补卖。 |
| ST-45-T13 · V-07/09/10 / X-04/30 | 原止盈冻结H，人工锁同时存在，撤中多Fill、可靠结束、真实余basis实变/无实变或缺证 | 不逐Fill建阶段或推进H，不清锁；可靠结清后J04真实阶段效果或KEEP/RESTRICTED，独立可信止损不被无关H缺证连带，共同经济仍核。 |
| ST-45-T14 · V-05/09/10 | 取消明确拒绝/原目标状态变化、前次未知或已核清、持续有效触发及预算耗尽 | 拒绝不等原单结束，核当前状态、原结局和原因/有界预算，确有合法新取消才另立真实原操作；不无界重试或借失败授安全撤核。 |
| ST-45-T15 · V-09/10/15 / X-05/18 | PAUSED/关卖/人工锁下独立确证原保护失效、本人准确单撤及R05接管 | R05无新自动取消许可；其他独立授权各核，不从UNKNOWN/普通超L判安全失效，客观禁写对所有真实写有效。 |
| ST-45-T16 · V-12/13/15 / X-11/22 | 模拟取消与合法旧观察先后、原未决责任及BT检查点恢复/Shadow停机 | 取消先行封余，观察先行保真实Fill；无重叠、重复经济或补旧秒；新建止损仍新合法轮及可靠后续观察，不触真实出口。 |
| ST-45-T17 · V-04/05/18/19 / X-01/03/08 | 完整正式轮接管建议、重复原轮、事实/授权头迟到、GET/SSE、旧周期结束/遗留及错scope | 可靠候选/依据同提交且每EXIT唯一，不先撤发/预占；实际原责任独立核查，查询写0，旧周期不继承资格，不删未清原根。 |

---

<a id="verification"></a>
## S06 整体编制收口、自检及待验

4/4功能ST-42～45已临时编制（0新增HTTP）；S06-1算法代码块及29项原验收行逐字保留，仅调整必要完成状态/交叉引用。复用TAKE-PROFIT完整经济及精确求解、原份额状态/关键事件/Candidate、原Trading请求/取消及Portfolio唯一预占，不新增独立接管状态机、任务表、服务、线程、编辑S/重置触发或额外出口。C类细化为原责任准确识别、当前条件性替换可行性、原取消与新止损身份、可靠闭包及下一正式轮、原查询组合；不改R05/H01/H02及原经济/安全合同。无新增A/B阻断，编制自检PASS_WITH_NOTES，非独立审核、Human整体设计验收或工程通过。

<a id="coverage-map"></a>
### 原详细验收映射

| 原 RW01 verify-strategy-stop 5条详细场景 | 本稿覆盖及后续责任 |
| --- | --- |
| 第1项 V-09/10：L、完整C/q/W、最低合法S及filters | ST-42-T01～06、ST-45-T02/T03/T12；P03实际完整费用及精确求解、真实W/余量与资源/精度。 |
| 第2项 V-09/10：R=S/跌破、固定S、漏轮、无成交、普通BNB | ST-42-T06、ST-43-T01～06/T08、ST-44-T01/T02、ST-45-T03/T11/T16；P04真实模拟时序。 |
| 第3项 V-09/10 / X-04：回升、跨轮、候选到期、临时缺证及失效 | ST-44-T01～07/T09/T10、ST-45-T07/T08/T11/T14/T16；原应用/控制、原取消及BT可信接续。 |
| 第4项 V-09/10：原止盈接管、实际替换可行性、未知、撤中partial及隔离 | ST-43-T07、ST-44-T07～09、ST-45-T01～17；接管原流程、原权限及事实闭包完整设计覆盖，P03/P04真实实施/纵向验证。 |
| 第5项 V-09/10：配置、原子计划/触发、读取及无手工触发 | ST-42-T01/T08/T09、ST-43-T03/T09、ST-44-T10/T11、ST-45-T17；S07/S08实际轮/事务/显示及原历史继续。 |

| 其他原详细验收分组 | S06适用覆盖（不替代原完整联合验收） |
| --- | --- |
| [应用/改绑][verify-application] 6条 | ST-42-T07/T08、ST-44-T03/T04/T10、ST-45-T08/T12/T13；原选择/实际绑定与旧单保护、NO_CHANGE、晚到归属及原回执保持。 |
| [运行/控制][verify-control] 3条 | ST-43-T04、ST-44-T01～07/T09/T10、ST-45-T04/T07～10/T15；方向、暂停、原候选时效及真实发送先后，独立人工/安全撤核保持。 |
| [经济/止盈/H][verify-profit] 8条 | ST-42-T02～07、ST-43-T05/T06、ST-45-T03/T10～13/T15；完整C/真实费用、H冻结与真实阶段处理、原保护对应、独立止损不套T/F；S05/P03实际责任保持。 |
| [正式轮][verify-round] 5条 | ST-42-T09、ST-43-T03/T09、ST-44-T10/T11、ST-45-T07/T09/T17；完整对象/原原子性/真实候选及必要关键事实、普通历史精简、未知恢复；S07/S08保完整正式轮及历史。 |

原[止损验收][verify-stop]5条全部映射；其他分组仅适用部分，所有原场景及V/X/B/N不删减。

<a id="s06-closure"></a>
### 交叉收口及保留责任

| 已有合同 | S06整体收口 |
| --- | --- |
| CONFIG / R05 | 独立StopConfig默认关闭，金额/百分比正值及百分比<100%，不增第三止盈模式、参数或隐藏门槛。 |
| APPLICATION / R08 / S02 A-01 | 原实际绑定与原买入/订单保护，真实切换失效触发及计划适用性，未选/NO_CHANGE不改，原选择/确认与暂停条件保持。 |
| CONTROL / R03 / S03 A-01 | 固定正式计划、方向及实际失效，关买不单独失效trigger，暂停/关卖/锁/重启封旧资格，原责任仍按原身份处理；不新增独立高频轮。 |
| BUY / R04 / R07 | 旧份额先评估，每EXIT一候选，不受无关买入缺证；必要计划/触发/进度及关键事实可靠，Candidate轮完整依据，普通不全量留存。 |
| TAKE-PROFIT / R09 | 完整经济接口及原T/F/H独立保护，固定S不套止盈定价，接管不推进/清零H；J04真实阶段处理及原安全撤核保持。 |
| Market / R06 / R10 | 真实合法观察与执行/费用用途分离；H01普通估值不重新定价，原实际来源/支付与动态filters仍核；真实BNB/历史经济及模拟独立。 |
| SYSTEM/DATABASE / P03/P04 | 原资源全序、N1/N2/N3、原事实待交、准确原取消及真实新卖、唯一占用及真实余量；不提前声称真实取消/替换/求解/模拟工程通过。 |

Human已接受三项非阻断编制注意事项继续开放：①固定S与真实basis实变区分，零成交可靠撤清且basis/授权不变保原S及合法触发；②触发/候选/请求/订单责任分开，关买不单独失效触发，不复活旧候选或旧授权；③复用原订单/取消能力，不建第二状态机，P03/P04真实替换可行性、原责任闭包及实际执行证据待验。原R05全部技术待验保持：真实W归属/归并、B/C/Q/q及尾量、金额/百分比精度、全部费用/量化及最低价求解、H01固定S与原保护更正、真实触发及H02时效/失效、原止盈未交接/可能发/有效、撤中部分或全部成交、未知取消/防重、唯一未结责任及预占不重叠、N1/N2/N3、动态filters与有界重试、独立H冻结/阶段处理及人工锁、重启/未知/历史接续/周期结束清理、三用途隔离及模拟实际时序。保原R01～R10、S02/S03 A-01、S03/S04/S05原注意事项、R07/R08/R09 NOTE-01～04及J04已确认方案B及原阶段工程待验、B-01～05、N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及 [原工程待验][notes]。全部功能验收NOT_EXECUTED；静态算术/逻辑夹具不能证明实际Java、PG、真实来源/账户/交易所/费用/求解、跨owner事务/影响头无空窗、真实取消及故障、资源或模拟执行通过。

原批次已收口并迁入正式目录；相关后续功能已完成，见 [EVALUATION](EVALUATION.md)、[HISTORY](HISTORY.md) 与 [Strategy README](README.md)。P03/P04、独立审核及Human验收另获授权，原工程待验保持。

[返回功能目录](#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[r05]: ../../01-INDEX.md#joint-stop-loss
<!-- 原引用 [stop-original] 历史出处：ddqqbb/qsp@201a8e8773e10e83506f9b994025412e6e71b888:docs/V4.0/modules/STRATEGY.md#stop-loss（仅追溯，非现行执行依赖） -->
[share-state]: ../../03-DATABASE.md#table-strategy-share-state
[transactions]: ../../03-DATABASE.md#transactions
[coordination]: ../../02-SYSTEM.md#coordination
[recovery]: ../../02-SYSTEM.md#operation-recovery
[evaluation]: EVALUATION.md#st-48
[verify-stop]: ../../04-DEVELOPMENT.md#verify-strategy-stop
[notes]: ../../04-DEVELOPMENT.md#open-items
<!-- 原引用 [v3-economics] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ORDER-ECONOMICS.md#profit-basis（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-trading] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md#L52（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-simulation] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/SIMULATION.md（仅追溯，非现行执行依赖） -->
[evaluation-api]: EVALUATION.md#evaluation-api-contract
[trading-data]: ../../03-DATABASE.md#trading-data
<!-- 原引用 [v3-n1] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md#L65（仅追溯，非现行执行依赖） -->
[verify-application]: ../../04-DEVELOPMENT.md#verify-strategy-application
[verify-control]: ../../04-DEVELOPMENT.md#verify-strategy-control
[verify-profit]: ../../04-DEVELOPMENT.md#verify-strategy-profit
[verify-round]: ../../04-DEVELOPMENT.md#verify-strategy-round
