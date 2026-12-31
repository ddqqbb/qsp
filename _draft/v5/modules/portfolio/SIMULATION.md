# Portfolio｜虚拟资本、经济应用与结果截面

[功能目录](README.md#functions) · [建立独立虚拟资本](#initialize) · [核定模拟资金与卖出全量](#eligibility) · [结算虚拟成交与尾量](#settle) · [固定模拟经济结果](#result)

[共用交易](../trading/SIMULATION.md#model) · [回测](../backtest/README.md#functions) · [实时模拟](../shadow/README.md#functions) · [运行资本](../../database/PORTFOLIO.md#capital)

按用途和准确运行隔离。以下均为内部方法。读取沿原运行的资金、持仓、经济和本金限制入口。Portfolio 只核调用方已经保护的运行、输入和事实，不反查任务、周期、策略或交易私表。

<a id="initialize"></a>

## PF-42　建立独立虚拟资本

`initializeVirtualCapital(scope,symbol,initKey,settings,modelRef,grant)` 核准确运行及原授予来源、用途、交易对、固定模型、可信授予、激活阶段、原初始化键及[初始条件](../trading/SIMULATION.md#model)。给 `capitalRef,initialRoot,initialEquity,versions,limitations,effectRef`。调用方核准确交易对、执行代次和全部参与者。

`initKey` 取 `(purpose,INIT,businessRunId)`。`modelRef` 在回测取 `(BACKTEST,TASK_MODEL,taskId)`，在实时模拟取 `(SHADOW,CYCLE_MODEL,businessRunId)`。核准任务归属，模型可在同任务复用，资本、分配和签收仍逐子项独立。

| 用途 | 建立时点 | 限制 |
| --- | --- | --- |
| BACKTEST | [领取](../backtest/TASK.md#claim)与该子运行首次初始化同一提交 | 排队无本金，同任务不同子项各有完整 X。任务 ID 不可代替子项 |
| SHADOW | [确认创建](../shadow/CYCLE.md#create)与活动资格、初始应用同一提交 | 首启、暂停、恢复和换策均不再分配，也不能承接同币旧周期 |

只在本运行建 `INITIAL_BASELINE`、资本及本金亏损阈值。实际虚拟 USDT = 可周转现金本金 = X，留存、未分类、基础币和已用名额为零，空仓无占用。E₀=X。按用途保唯一根和初始效果。确认未知查原键、资本、根、应用、资格和授权分量，不能从当前余额重设基准。预览不占资金。本人不能在运行中调预算、容量、本金亏损阈值或追加本金。

**隔离。** 公共资产、实盘原币、实际账户余额、BNB 支付、外部负担、原客户号和遗留均不进入模型。价格与规则来自本用途允许的公开输入，拒绝越域关联。无实盘写门。实盘共用机器、数据库或市场发生故障仍须核实际影响。

<a id="verify-initialize"></a>

**验收**

同币两子项及一周期各设 X=1,000。只领取第一项且周期已创建，应有两个独立根，各 1,000。排队第二项无根。第一项亏损不减少第二项初值。启动响应丢失不能再分配。使用相同裸号的另一个用途不能消费本次回执。

<a id="eligibility"></a>

## PF-43　核定模拟资金与卖出全量

`checkVirtualFunds(scope,source,model,basis,price,versions)` 核本场原余额、名额、全部影响和前序，返回 `principalAvailable,capacityUsed,quantity,required,fee,netQuantity,expectedNet,eligible,reasons`。与 Trading 的[当轮成交](../trading/SIMULATION.md#direct)共用保护和计算状态。核定本身不改资金。

1. **买入。** 按[本次权益](RISK.md#principal-loss)核本金亏损，计入本轮已生效的卖出和费用。以轮初和当前可用的交集核足额 B 与一个名额，不动留存盈利、不复投，不预支本轮卖出回款或拟释放容量。按 B 保障本次预算，实际成交金额可小于 B。按固定买费精度核净到账为正。不成交不生持仓。
2. **卖出。** 对同一笔已核清的完整受管净余 Q，在数量网格向下取全量 q。原仓管理、锁、卖出授权、真实可用量和其他限制各自满足。禁止合卖、重复抵扣、按最大量截小或去掉不利尾数。卖出按本次实际退出更新余量。
3. **计价。** 令 Ce 为含尾量的完整剩余经济成本。卖费沿[原币进位](../trading/SIMULATION.md#settle)，`profit(p)=q×p−ceilUnit(q×p×rs,uu)−Ce`。金额目标或允许亏损按配置额 × Ce ÷ 原 B，比例按[对应基数](DECISION-INPUT.md#solve)。原价上的保护判定与成交后按真实退出量分摊成本分开。
4. **保护价格。** 止盈按本轮合法参考价复核一次进位后的净收益并直接成交。止损按[固定模型两候选](DECISION-INPUT.md#solve)取 S₀。以 Ce 作 C，`D=Ce−L`，卖费率 rs，单位 uu，先核对齐的 `(D+f₀)/q`。仅因进位跨档令实际净额不足，才核对齐的 `(D+f₀+uu)/q`，不简单加一价档。`0<L<Ce`、`profit(S₀)≥−L` 且 `0<S₀<W`，W 为原毛成交加权均价。每次按候选实际价核净额，保合法性和精度，不为最低金额抬价。试算不扣费。

<a id="verify-eligibility"></a>

**验收**

B=500，实际金额 490，轮初 490 不能买。轮初可用 500，成交后剩 10，差额不计收入。Ce=200、原 B=400、配置获利 20，有效目标 10。计卖费后净收至少 210，少一记账单位也不通过。

<a id="settle"></a>

## PF-44　结算虚拟成交与尾量

[原成交](../trading/SIMULATION.md#settle)按 `SIM_FILL` 接入[经济应用](ECONOMICS.md#apply)。以用途、运行、交易对及唯一动作来源定根。主体、原分配、币种和含义定分量。按准确依赖取完整目标减已可靠应用值。已用不明时保护依赖，不从零重算。新效果、资产、成本、名额、经济修订与签收随成交同步生效。

**逐项判断能否省写。** 始终保经济根、必要分量、分配和轻量签收。Trading 是否能从原成交核实逻辑首版，由 Trading 单独判断。Portfolio 在本笔完整同步、可整体回滚且原值、前序及后继均能独立还原时才省普通首次效果。后续补齐、非成交尾量、异常、未决及必要后继照留。只有成交、费用、资产、成本、持仓及回执同次可靠且无保护缺口，才可省独立未解行。已用按分量、原签收、原分配及必要效果查，不在根复制结果。缺行先核实际原据，不从缺行判未应用。

| 原事实 | 应用及控制 |
| --- | --- |
| 可靠买成 | USDT 扣毛额一次，足额预算与实付的差额留在原本金。基础币只入净到账。按原模拟成交一次建笔，核净量、持仓、现金和经济成本，首成交按逻辑买入登记一次。绑定未成仍持仓，不用当前新策略接管 |
| 可靠卖成 | 扣实际退出基础币，按净回款入 USDT。两种余成本各按退出量 × 退出前余成本 ÷ 退出前净余精确分摊，最后一次结转准确余数。卖费已扣不再减 |
| 本金及损益 | 回收本金为本次净收与对应现金成本中较小者。超过现金成本的部分列留存盈利。成交净损益 = 净收 − 对应经济成本。余额、留存、已实现及预计退出分别显示 |
| 未成交 | 不动资产、费用及名额。买入有余仓或未结责任仍占名额，原笔责任清结才释放 |
| 正量不可交易 | 按[尾量条件](POSITION.md#tail)核整笔余量、精度和最小数量，确实不能形成合法正量且无待到账、费用、待核影响、锁或归属争议才唯一移出。虚拟原币不转实盘公共。无现金回款，余现金成本未回收，余经济成本负记非成交退出 |

回执晚到只补实际缺项。每个后继按原业务时点及版本核同一依赖，旧确认不清新影响。尾量只能在相关真实处理或适用正常截止核实。放弃成绩并结束、失败、价格低或暂不满足最低金额都不能借机剥离。没有到期清仓或用历史外价格结算的路径。

<a id="verify-settle"></a>

**验收**

[费用算例](../trading/SIMULATION.md#verify-settle)两种成本均 200 时，收回本金 200，留存和成交净收益均 19.56。若某次退出对应现金成本 80、经济成本 82、净收 81，则回收 80、留存 1、成交净损益 −1。另有合法尾量余经济成本 0.5、已实现成交净收益 10，合计 9.5。重复交付不增加首成交或重复退出。

<a id="result"></a>

## PF-45　固定模拟经济结果

`prepareVirtualResult(scope,cutoff,modelRef,positions,fillEvidence,coverage,backtestSummary?)` 用截止允许的原值及已证前序准备 `VirtualResult`。仅回测传入本子运行的累计值及完整性，按实际截止核一次最终统计，投影至回测结果。实时模拟不传此项。由 [BT 终结](../backtest/EXECUTION.md#finish)调用 `sealBacktestCapital`，由 [SH 正常终结](../shadow/ENDING.md#normal)调用 `sealShadowCapital`。按实际锁序取全体资本、名额、应用、分配及权益依据，复核原责任与依赖，只提交本运行的一次[固定截面](../../database/PORTFOLIO.md#capital)。组织方同次登记终态、范围、引用和封闭，不能异步重算覆盖。

`FINAL` 的 UUID 复用本行 `business_run_id`。引用按用途、FINAL 和原运行查，不能按裸号跨用途读、改或清理。终结事务核原授予、结局、实际签收、分配、未清和各方永久封闭，核准的引用与固定经济正文、覆盖及缺项同次成立。可预先算出键不代表已经终结。未领取消、技术失败或结果未知不补造成绩，[放弃成绩并结束](../shadow/ENDING.md#abnormal)时只核已生效原事实、未清范围及旧写永久封闭，不调用 `prepareVirtualResult` 或登记虚拟成绩。封闭效果由结束操作承接，不能通过拼键重算。

| 截止字段 | 必须满足 |
| --- | --- |
| `scope,cutoffUs,initialized,mode,initialEquity,asOfUs,coverage,missing` | 明示估值及各分量的原时点，未建立或未运行按实际不适用，不补虚构终值 |
| `cash,principal,retained,unclassified,quantity,liabilities,price,equity` | E = 所属 USDT + 全部受管基础币 × [截止估价](RISK.md#nav) − 未反映负担。含现金、持仓与受管尾量。费用和成本不重扣，不扣未来卖费。已证无价格依赖才可不取价 |
| `returnRatio` | [截止权益](RISK.md#nav)除以 E₀ 再减一。仅历史回测另在所属子运行结果中提供 `maxDrawdown` 和完整性，按[回测统计](RISK.md#history)含适用期末估值 |
| `tradeNet,nonTradeExit,realizedTotal,unrealized,remainingCosts` | 已实现合计含非成交退出。浮盈亏为受管余量市值减完整余经济成本。已退出量不再估值。预计退出净收益另列 |
| `tradeCounts,turnover,feesByAsset,positions,capacityUsed` | 逐笔以原成交去重，按原币列费。必要分日按业务时点归上海自然日。按本用途保留可查原证据，不写实盘日表或冻结表 |

在每次直接买入前按[本金亏损阈值](RISK.md#principal-loss)核当时已生效的现金、净量和负担。触线只放弃本次，下一次独立判断。保留原轮初预算、名额边界和独立卖出。回测按计划和实际经济次序累计统计，不增加逐秒采样。历史回测失败只给实际范围与未知。

**余仓与缺价。** 在截止边界核清原成交、费用及尾量。用同一截止估价计算仍受管的余量市值、未实现盈亏及权益，不重估已退出的量。仅缺必要估价时仍列现金、币量、剩余成本和可核实的已实现损益。权益、收益率和相关浮盈亏标未知，回测缺必要估值时最大回撤不补零。已证空仓且无其他依价项时，现金和负担均可核实时可独立计算权益。

<a id="verify-result"></a>

**验收**

X=1,000，USDT 900，余 1 币估 120，Ce=110，无其他负担。E=1,020、收益率 2%、浮盈 10。缺价仍显示 900 和 1，收益率未知。T=10，余仓已售且现金仅余 900 时本次不买。历史回测完整无交易、无负担时可证收益率和最大回撤均为零。另验已放弃成绩的原始成交可查、未知手续费不补零、权益及统计不计算。结束不清材料。另办整删时按[最后依赖](../../03-DATABASE.md#virtual-erasure)清本用途实际分配、签收与资金持仓，原操作仍能核实，不影响同号运行。
