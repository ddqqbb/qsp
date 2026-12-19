# Trading｜共用模拟规则、限价单与逐秒观察

[功能目录](README.md#functions) · [固定本场模拟规则](#model) · [接纳模拟限价单](#build) · [按目标秒观察成交](#observe) · [交付模拟成交与费用](#settle) · [撤销与封闭模拟订单](#close)

[历史位置](../backtest/EXECUTION.md#position) · [实际输入](../shadow/EXECUTION.md#inputs) · [虚拟经济](../portfolio/SIMULATION.md#initialize) · [模拟单](../../database/TRADING.md#sim-order)

Backtest 和 Shadow 调同一组普通方法。前者只给已授权的历史位置，后者给实际可知的实时边界。Trading 决定能否建单、看哪一秒和成交多少。本人从原任务或周期查[订单详情](QUERY.md#orders)，没有直接指定成交、回放或试发的入口。

<a id="model"></a>

## TR-52　固定本场模拟规则

`validateModel(purpose,symbol,settings,ruleRef,ruleRevision,sourceRevisions)` 返回 `eligible,modelBasis?,fieldIssues[],missing[],assumptions,version`。预览和确认均核下列条件。调用方核实际使用者及配置，按[固定配置](../strategy/APPLICATION.md#fix)逐策略校验。规则不足只通过 [Market 的公开准备](../market/SOURCE.md#rules)取得。查看不外查，准备后仅在原表单未变时打开预览。

| 输入 | 必要条件和固定范围 |
| --- | --- |
| `initialUsdt,buyBudget,capacity` | 正 USDT 本金 X 和预算 B，B ≤ X，正整数容量。每个启用的金额止损严格小于 B。无需 X 覆盖全部容量 |
| `drawdownPct,buyFeePct,sellFeePct` | 人类百分数分别必填，回撤 (0,100]，两费率分别 [0,5]，零要明填。仅一次除以 100 转计算比例。原设置和值域均保留 |
| `intervalUs` | 仅省略时用 15,000,000，显式值为可无损表示的正整数微秒。非法精度、空白、溢出拒绝 |
| `ModelBasis` | 公开市场、USDT 现货、基础币、交易状态、LIMIT 和 IOC/GTC 能力，量价上下限、网格原点、步长、最小最大名义额、适用过滤及动态参考需要、两币费用单位和实际精度来源 |
| 固定依据 | 原规则值、响应依据、来源与核准时点、修订、适配、费用比例、量化、排序、算法和程序版本。由整批任务或周期各存一份可独立核实的条件 |

固定的是本次假设，不保证等于历史当日规则。已选依据失证须重新准备，不能暗换版本。固定后不追改新规则。执行依赖的动态参考缺证时限制动作。模型不推演排队、滑点、冲击、流动性比例和部分成交。

**用途封闭。** `scope={purpose,businessRunId}` 限准确 BACKTEST 子运行或 SHADOW 周期，执行域为 SIMULATED。另核数据身份、交易对、币种、代次、阶段和预期版本。复用公开不可变值，不交换占用、成交、控制或计算前态。真实账户、客户号、交易所单号、签名、发送认领、私有访问、实盘写门、公共资产及遗留均不可达。含这些字段的模拟请求直接拒绝。

<a id="verify-model"></a>

**验收**

X=B=500、容量 3 可通过本金检查。某策略止损 500 整批拒绝。买费 0%、卖费 5% 合法，空值不当零。断开全部私有能力仍能完成合法模拟。改变公开规则后旧任务仍读原模型。

<a id="build"></a>

## TR-53　接纳模拟限价单

`acceptCandidate(scope,roundKey,candidateId,model,clock,expected)` 只消费已可靠提交的[原候选](../strategy/ROUND.md#candidates)。Shadow 人工卖出按[原本人确认](EXECUTION.md#manual)单独定位。返回 `sourceRef,requestId?,simOrderId?,reservationRef?,buildAtUs?,firstTarget?,outcome,restrictions,dependencies`，原来源可查 `readAcceptanceOutcome`。

1. 取本用途位置许可或实际控制、原应用与方向关断史、有效窗口、模型版本。核 `readCandidate / recheckStrategyBasis` 和适用的 `recheckOpportunities`。与本运行反向委托及同份已有占用查完整冲突。不能用另一个子项、兄弟订单或当前策略代替。
2. 用 [`SIMULATION_REFERENCE`](../market/PRICE.md#trade) 取本运行允许范围内建单前完成、当时可知、有新成交且适用的秒收盘。不可用承接价、盘口、起点前指标数据、未来目标或图表终值。不套实盘三秒期限，也不无限沿用旧价。估值另核。
3. 量价按[网格](EXECUTION.md#buy)用精确值处理。重核过滤、名义额、动态条件、费用、净量、[虚拟占用](../portfolio/SIMULATION.md#reserve)及完整前序。需要额外早序资源则退出重取。按原组织方的保护顺序，同连接提交。

| 来源 | 委托 | 量价与限制 |
| --- | --- | --- |
| 自动买入 | LIMIT IOC | `p=floorGrid(参考价)`，`q=floorQty(B/p)`。价格与数量用各自网格。先证正价、足额 B 和一个名额，再核 `0 < q×p ≤ B`、净到账正及六项机会。不得缩预算 |
| 固定及浮动止盈 | LIMIT GTC | 单份全部合法量，取[最低保护价](../portfolio/SIMULATION.md#reserve)与合法参考价的较高值向上对齐，再验实际收益。不能随意加档、拆卖或拿回吐线当限价 |
| 固定限价止损 | LIMIT GTC | 复核同份止损优先，参考 ≤ 已核 S₀ 且严格低于毛成交加权均价 W 才新触发。按 S₀ 挂单，不随观察价下调 |
| Shadow 本人卖出 | LIMIT GTC | 本人固定正限价、选中份额只读全量，核原接受项。不适用自动获利条件，仍要有支付能力和合法建单参考 |

**接纳效果。** 原来源、意图、请求、[模拟单](../../database/TRADING.md#sim-order)、实际建单时刻与首目标、Portfolio 唯一预占、买入逻辑笔和名额、必要冻结及回执一次成立。卖出占用生效即冻结该份新峰值。未成交不扣资产，不生费用。一个原候选或确认至多一请求，一请求一模拟单。未知核全套效果及迟到路径。仅见预占不能后台补单，确证无单、无后果且永久封闭才释放对应未用量。

<a id="verify-build"></a>

**验收**

可用 490、B=500，即使同轮预计回款 100 也不能接纳。两次消费同候选仅一张单。原止损价 98、观察 94 时仍挂 98，后续收盘 97 不成交。换策略后的旧卖单仍核原份额。提交跨秒无可靠时点不倒填建单时间。

<a id="observe"></a>

## TR-54　按目标秒观察成交

以受保护的实际建单生效时点 `buildAtUs` 定首目标。令 U=1,000,000 微秒，a 按 `ceil(buildAtUs/U)×U` 取整秒，整除不进位，先验范围、余数再检查乘加溢出。首目标为 `[a,a+U)`。必须证明目标整段不早于建单，观察前建单已可靠成立。不得用信号、点击、事务开始或回包时点。

`orderedDueOrders` 按[所属时钟](../backtest/EXECUTION.md#position)列全体到期旧单及未决。实时另核[接收及固定次序](../shadow/EXECUTION.md#inputs)。`observeTarget(scope,simOrderId,targetFromUs,input,permit,priorRevision)` 核原身份、准入、准确一秒、覆盖、完成、实际可知、原顺序及保护，返回 `observationRef,conclusion,reason,effectiveAtUs?,fillRef?,remaining,coverageRef,pending`。同一合法秒可分别观察不同单。仅有观察不增加正式轮。

| 原目标 | 买入 IOC | 卖出 GTC |
| --- | --- | --- |
| 完整、有新成交、保护齐备 | 收盘 ≤ 限价一次全成，否则零成结束 | 收盘 ≥ 限价一次全成，否则保留至下一合法秒 |
| 完整且有证无成交 | 正常零成，原因与价格未达分列 | 没有执行价，保原单 |
| 已证错过且旧效果永久封闭 | 受限终结，不换秒，不记普通零成 | 留实际缺口，只观察后续合法秒 |
| 尚未完成、收集中、顺序或结果未明 | 保留原责任 | 不越过未决秒挑价 |
| 触价但费用、成本、数量或保护未证 | 限制并核原效果 | 保原占用，确证保护失效才按权限撤核 |

只看有效收盘，满足条件时全量按**原限价**成交。每个目标以[原单及起秒](../../database/TRADING.md#sim-observation)唯一。保真实覆盖与前序，未决不被下一条覆盖。已有结论读原结果。目标秒是否已错过须有对应处理边界，不能从某个计划点或缺报推断。

<a id="verify-observe"></a>

**验收**

15.520 秒与 16.000 秒建单均观察 [16,17)，16.000001 秒建单看 [17,18)。买限价 100，低 98 收 101 不成，收 99 且合法按 100 成交。无成交承接 99 仍不成。卖单高 110 收 109，限价 110 不成。已触价但费用未证不能登记价格未达。

<a id="settle"></a>

## TR-55　交付模拟成交与费用

[费用原值](../../database/TRADING.md#fee)按固定模型计算。`ceilUnit(z,u)=ceil(z/u)×u`，rb、rs 分别是买卖费率换算后比例，ub、uu 分别为基础币、USDT 的正记账单位，u 取对应原币单位。用未舍入乘积一次向上取整，整单位不多加。不能用委托步长或价格档代替。

| 结果 | 成交与费用 |
| --- | --- |
| 买入全成 | 支出 q×p USDT。费用 `ceilUnit(q×rb,ub)` 扣所收基础币。净到账 q 减该费，不再扣 USDT |
| 卖出全成 | 毛回款 q×p。费用 `ceilUnit(q×p×rs,uu)` 扣 USDT，净额按[实际退出](../portfolio/SIMULATION.md#settle)处理 |
| 零成或取消 | 无成交、无费用。释放确证未用，未清影响继续保护 |

1. 原观察、订单状态、真实覆盖同一提交。全成时同时保存唯一模拟成交、量价、未舍入费用依据及量化实值、业务时点、待交及 Portfolio 的 `registerPendingImpact`。BT 取合法历史生效边界，SH 取实际处理生效时刻，均不能取通知或回执时间。
2. 依原根及版本交 `applyEconomicFacts`。应用锁释放后查 `readEconomicReceipt`，只完成准确依赖范围。已应用未获确认只补原确认。原单已成不再撮合。新份额按[旧买入依据](FACTS.md#binding)核初始绑定，待绑定仍列资产和限制。
3. 每次处理核原执行和前序，已知影响立即限制依赖动作。交易接收、资金应用和绑定分别给证据。结果未知回查原单及目标，不用最新余额反推或自行冲销。失败终结仍须证明关闭全部旧路径。

<a id="verify-settle"></a>

**验收**

买 2、限价 100、费率 0.1%、基础币单位 0.001，扣 0.002，得 1.998。若全量合法按 110 卖，毛 219.78，卖费率 0.1%、单位 0.01，0.21978 进位到 0.22，净收 219.56。重复观察和回执丢失均不能多扣一笔费或多建一份仓。

<a id="close"></a>

## TR-56　撤销与封闭模拟订单

`closeExecutionForEnd(scope,cutoff,mode,orderVersions,closureEvidence)` 与日常[单撤](CANCEL.md#register)共用原单、目标覆盖和实际效果，区分本次授权。核所有新建、观察、撤核、经济待交、绑定与迟到写。返回各单原结论、占用、关闭或继续保留的依据、缺项和永久封闭版本。

- **观察与撤销。** 已可靠生效的观察保事实，撤销先成禁止后续撮合。仅同一已准入业务边界确实不能再分先后，旧观察本来合法时才优先。显示同刻、线程顺序或证据缺失均不足。未知先保原占用。
- **接管。** 只准[同份自动止盈](CANCEL.md#takeover)。`prepareTakeover` 仅假设释放该笔同一占用一次，保其他责任，能按原 S₀ 全量替代并有有效触发和控制才登记。本人单不接管。全成在先则只结原单。零成且已撤清，原触发和经济仍有效时即使价格回升，也只能由后续合法新轮重核接纳。撤单回调不建替代单。原候选到期与触发失效分别核。
- **截止。** [回测](../backtest/EXECUTION.md#finish)保截止挂单与占用状态，禁止继续撮合。[实时模拟正常结束](../shadow/ENDING.md#normal)用本次授权逐单关闭。失败或异常只记录能证明的状态及未知，并验证所有旧写已被封住。不能把封闭当成交或已撤。

<a id="verify-close"></a>

**验收**

同一自动止盈撤中全成，保一次止盈成交，无替代单。若未成且已撤清，下一合法轮才可能建止损。取消在先的目标不成交。无证同刻不得抢判。到期挂单在回测结果仍能定位，实时模拟正常结束不能留下可撮合的单。
