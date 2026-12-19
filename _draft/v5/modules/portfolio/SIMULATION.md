# Portfolio｜虚拟资本、经济应用与结果截面

[功能目录](README.md#functions) · [建立独立虚拟资本](#initialize) · [核定虚拟委托占用](#reserve) · [结算虚拟成交与尾量](#settle) · [固定模拟经济结果](#result)

[共用交易](../trading/SIMULATION.md#model) · [回测](../backtest/README.md#functions) · [实时模拟](../shadow/README.md#functions) · [运行资本](../../database/PORTFOLIO.md#capital)

按用途和准确运行隔离。以下均为内部方法。读取沿原运行的资金、份额、经济和风险入口。Portfolio 只核调用方已经保护的运行、输入和事实，不反查任务、周期、策略或交易私表。

<a id="initialize"></a>

## PF-42　建立独立虚拟资本

`initializeVirtualCapital(scope,symbol,initKey,settings,modelRef,grant)` 核数据身份、用途、交易对、固定模型、可信授予、激活阶段、原初始化键及[初始条件](../trading/SIMULATION.md#model)。给 `capitalRef,initialRoot,initialEquity,versions,limitations,effectRef`。调用方核准确交易对、执行代次和全部参与者。

| 用途 | 建立时点 | 限制 |
| --- | --- | --- |
| BACKTEST | [领取](../backtest/TASK.md#claim)与该子运行首次初始化同一提交 | 排队无本金，同任务不同子项各有完整 X。任务 ID 不可代替子项 |
| SHADOW | [确认创建](../shadow/CYCLE.md#create)与活动资格、初始应用同一提交 | 首启、暂停、恢复和换策均不再分配，也不能承接同币旧周期 |

只在本运行建 `INITIAL_BASELINE`、资本和风险初值。实际虚拟 USDT = 可周转现金本金 = X，留存、未分类、基础币和已用名额为零，空仓无占用。E₀=X，净值和可信高点 1，回撤 0。按用途保唯一根和初始效果。确认未知查原键、资本、根、应用、资格和授权分量，不能从当前余额重设基准。预览不占资金。本人不能在运行中调预算、容量、回撤阈值或追加本金。

**隔离。** 公共资产、实盘原币、实际账户余额、BNB 支付、外部负担、原客户号和遗留均不进入模型。价格与规则来自本用途允许的公开输入，拒绝越域关联。无实盘写门。实盘共用机器、数据库或市场发生故障仍须核实际影响。

<a id="verify-initialize"></a>

**验收**

同币两子项及一周期各设 X=1,000。只领取第一项且周期已创建，应有两个独立根，各 1,000。排队第二项无根。第一项亏损不减少第二项初值。启动响应丢失不能再分配。使用相同裸号的另一个用途不能消费本次回执。

<a id="reserve"></a>

## PF-43　核定虚拟委托占用

`prepareVirtualReservation(scope,source,model,basis,orderPlan,versions)` 核本场原余额、相关[占用分量](CAPITAL.md#reserve)、名额、全部影响和前序，回 `principalAvailable,capacityUsed,protectedQuantity,required,feeBound,netQuantity,expectedNet,eligible,reasons`。与 Trading 的[原建单](../trading/SIMULATION.md#build)在同一保护下锁后新读，可靠接纳同时写唯一预占、逻辑买入或卖出冻结和效果。

1. **买入。** 以轮初和当前可用的交集核足额 B 与一个名额，不动留存盈利、不复投，不预支本轮卖出回款或拟释放容量。按 B 保障本次预算，实际委托金额可小于 B。按固定买费精度核净到账为正。不成交不生份额。
2. **卖出。** 对同一份完整受管净余 Q，在数量网格向下取全量 q。原仓管理、锁、卖出授权、真实可用量和其他占用各自满足。禁止合卖、重复抵扣、按最大量截小或去掉不利尾数。委托占用冻结该份，不预减持仓。
3. **计价。** 令 Ce 为含尾量的完整剩余经济成本。卖费沿[原币进位](../trading/SIMULATION.md#settle)，`profit(p)=q×p−ceilUnit(q×p×rs,uu)−Ce`。金额目标或允许亏损按配置额 × Ce ÷ 原 B，比例按[对应基数](DECISION-INPUT.md#solve)。原价上的保护判定与成交后按真实退出量分摊成本分开。
4. **求解。** 沿[最低合法价格](DECISION-INPUT.md#solve)在精确网格求解，完整谓词未证单调不能直接二分。逐段证明更低档均不合格或在上限内逐档核。无解、证据缺失和计算能力不足分列。止盈最终档还要复核，不试挂多次。止损允许亏损 L 须 `0<L<Ce`，`profit(S₀)≥−L` 且 `0<S₀<W`，W 为原毛成交加权均价。固定后不得为凑最低金额抬价。
5. **撤换。** 仅在模拟接管试算里假设解同一笔原止盈占用一次，保留其他占用和必要费用。试算通过不产生新可用量。确证撤清且到后续合法新轮才能按实时前态重新占用。控制关闭、原执行未决、成本实变及触发失效分别核。

<a id="verify-reserve"></a>

**验收**

B=500，量价对齐后实际只用 490，轮初 490 不能建买单。若已足额占 500，实用 490，核实后释放 10，不能计收入。Ce=200、原 B=400、配置获利 20，则有效目标 10。核最终价格档的卖费进位后至少净收 210，少一记账单位也不通过。

<a id="settle"></a>

## PF-44　结算虚拟成交与尾量

[原成交](../trading/SIMULATION.md#settle)按 `SIM_FILL` 接入[经济应用](ECONOMICS.md#apply)。以用途、运行、交易对、模拟单及原成交观察定根。主体、原分配、币种和含义定分量。先登记可能影响，再按准确依赖修订取完整目标减已可靠应用值。已用不明时保护实际范围，不从零重算。新效果、实际资产、成本、占用、风险、签收分量及剩余待核同一事务成立。

| 原事实 | 应用及控制 |
| --- | --- |
| 可靠买成 | USDT 扣毛额一次，原预占核消费与未用。基础币只入净到账。按原买入建立份额、现金和经济成本，首成交按逻辑买入登记一次。绑定未成仍持仓，不用当前新策略接管 |
| 可靠卖成 | 扣实际退出基础币，按净回款入 USDT。两种余成本各按退出量 × 退出前余成本 ÷ 退出前净余精确分摊，最后一次结转准确余数。卖费已扣不再减 |
| 本金及损益 | 回收本金为本次净收与对应现金成本中较小者。超过现金成本的部分列留存盈利。成交净损益 = 净收 − 对应经济成本。余额、留存、已实现及预计退出分别显示 |
| 未成交或撤销 | 核原单及原观察后只解确证未用，无退款、无费用。买入有余仓或未结责任仍占名额。原笔所有责任清结才释放 |
| 正量不可交易 | 按[尾量条件](POSITION.md#tail)核整份余量、精度和最小数量，确实不能形成合法正量且无订单、可并到账、费用、占用、待交、锁或归属争议才唯一移出。虚拟原币不转实盘公共。无现金回款，余现金成本未回收，余经济成本负记非成交退出 |

回执晚到只补实际缺项。每个后继按原业务时点及版本核同一依赖，旧确认不清新影响。尾量只能在相关真实处理或适用正常截止核实。异常结束、失败、价格低或暂不满足最低金额都不能借机剥离。没有到期清仓或用历史外价格结算的路径。

<a id="verify-settle"></a>

**验收**

[费用算例](../trading/SIMULATION.md#verify-settle)两种成本均 200 时，收回本金 200，留存和成交净收益均 19.56。若某次退出对应现金成本 80、经济成本 82、净收 81，则回收 80、留存 1、成交净损益 −1。另有合法尾量余经济成本 0.5、已实现成交净收益 10，合计 9.5。重复交付不增加首成交或重复退出。

<a id="result"></a>

## PF-45　固定模拟经济结果

`prepareVirtualResult(scope,cutoff,modelRef,positions,orderEvidence,coverage)` 用截止允许的原值及已证前序准备 `VirtualResult`。由 [BT 终结](../backtest/EXECUTION.md#finish)调用 `sealBacktestCapital`，由 [SH 终结](../shadow/ENDING.md#normal)调用 `sealShadowCapital`。按实际锁序取全体资本、预占、应用、分配及风险，复核原责任与依赖，只提交本运行的一次[固定截面](../../database/PORTFOLIO.md#capital)。组织方同次登记终态、范围、引用和封闭，不能异步重算覆盖。

| 截止字段 | 必须满足 |
| --- | --- |
| `scope,cutoffUs,initialized,mode,initialEquity,asOfUs,coverage,missing` | 明示估值及各分量的原时点，未建立或未运行按实际不适用，不补虚构终值 |
| `cash,principal,retained,unclassified,quantity,liabilities,price,equity` | E = 所属 USDT + 全部受管基础币 × 合法估价 − 未反映负担。含已占用现金、持仓与受管尾量。费用、成本和预占不重扣，不扣未来卖费。已证无价格依赖才可不取价 |
| `nav,navReturn,highNav,drawdown,maxDrawdown` | 按[净值观察](RISK.md#history)核 v=E/E₀，收益率 v−1，高点取原可信高点与 v 的较大者，回撤为高点与 v 的差除以高点。最大回撤含适用期末观察，超过 100% 按实保留 |
| `tradeNet,nonTradeExit,realizedTotal,unrealized,remainingCosts` | 已实现合计含非成交退出。浮盈亏为受管余量市值减完整余经济成本。已退出量不再估值。预计退出净收益另列 |
| `tradeCounts,turnover,feesByAsset,openOrders,positions,reservations` | 逐笔以原成交去重，按原币列费。必要分日按业务时点归上海自然日。按本用途保留可查原证据，不写实盘日表或冻结表 |

仅在初始化、原判断节奏、成交费用等实际经济变化、必要风险检查和合法截止观察，不按秒额外采样。达到或超过阈值锁存停买，核未建请求，保合法卖出和既有责任。回升、跨日和重启不解锁。BT 不接受本人解除，SH 按[独立恢复](RISK.md#recovery)。缺估价列可信分量和原时点，不用事后价格。失败或异常保实际范围与未知，不能伪造最后观察。

<a id="verify-result"></a>

**验收**

X=1,000，USDT 900 含已占 100，余 1 币估 120，Ce=110，无其他负担。E=1,020、收益率 2%、浮盈 10。缺价仍显示 900 和 1，收益率未知。高点 1.20、当前 1.08、阈值 10%，等号仍限制。历史完整无交易、无负担时可证收益率和回撤均为零。
