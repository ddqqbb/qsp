# Trading｜模拟直接成交与费用

[功能目录](README.md#functions) · [固定本场模拟规则](#model) · [核定成交条件](#eligibility) · [按本轮价格成交](#direct) · [交付模拟成交与费用](#settle) · [核实原效果与截止](#close)

[历史位置](../backtest/EXECUTION.md#position) · [实际输入](../shadow/EXECUTION.md#inputs) · [虚拟经济](../portfolio/SIMULATION.md#initialize) · [成交事实](../../database/TRADING.md#fill)

Backtest 与 Shadow 共用同一套成交规则。Strategy 按固定间隔判断并给出动作，Trading 在本轮核价和算费，Portfolio 同步更新本运行的资金与份额。本人从原任务或周期查[成交详情](QUERY.md#fills)。

<a id="model"></a>

## TR-52　固定本场模拟规则

`validateModel(purpose,symbol,settings,ruleRef,ruleRevision,sourceRevisions)` 返回 `eligible,modelBasis?,fieldIssues[],missing[],assumptions,version`。预览和确认均核下列条件。调用方核实际使用者及配置，按[固定配置](../strategy/APPLICATION.md#fix)逐策略校验。规则不足只通过 [Market 的公开准备](../market/SOURCE.md#rules)取得。查看不外查，准备后仅在原表单未变时打开预览。

| 输入 | 必要条件和固定范围 |
| --- | --- |
| `initialUsdt,buyBudget,capacity` | 正 USDT 本金 X 和预算 B，B ≤ X，正整数容量。每个启用的金额止损严格小于 B。无需 X 覆盖全部容量 |
| `principalLossPct,buyFeePct,sellFeePct` | 人类百分数分别必填，本金亏损阈值 T (0,100]，两费率分别 [0,5]，零要明填。T 直接按百分数比较，两费率仅一次除以 100 转计算比例。原设置和值域均保留 |
| `intervalUs` | 仅省略时用 15,000,000，显式值为可无损表示的正整数微秒。非法精度、空白、溢出拒绝 |
| `ModelBasis` | 公开市场、USDT 现货、基础币、交易状态、量价上下限、网格原点、步长、最小最大名义额、适用过滤及动态参考需要、两币费用单位和实际精度来源 |
| 固定依据 | 原规则值、响应依据、来源与核准时点、修订、适配、费用比例、量化、排序、算法和程序版本。在本场模型中固定[判断参考选择规则](../market/PRICE.md#sim-reference)及版本，整批任务或周期各存一份可独立核实的条件 |

固定的是本次假设，不保证等于历史当日规则。已选依据失证须重新准备，不能暗换版本。固定后不追改新规则。执行依赖的动态参考缺证时限制动作。模型不推演排队、滑点、冲击、流动性比例和部分成交。

**用途封闭。** `scope={purpose,businessRunId}` 限准确 BACKTEST 子运行或 SHADOW 周期，执行域为 SIMULATED。另核原授予和持有人、交易对、币种、代次、阶段和预期版本。历史登记序变化不改变在用授予，实时模拟按同币 `SHADOW_ACTIVE` 原修订核归属。复用公开不可变值，不交换资金、成交、控制或计算前态。真实账户、客户号、交易所单号、签名、发送认领、私有访问、实盘写门、公共资产及遗留均不可达。含这些字段的模拟输入直接拒绝。

<a id="verify-model"></a>

**验收**

X=B=500、容量 3 可通过本金检查。某策略止损 500 整批拒绝。买费 0%、卖费 5% 合法，空值不当零。断开全部私有能力仍能完成合法模拟。改变公开规则后旧任务仍读原模型。

<a id="eligibility"></a>

## TR-53　核定模拟成交条件

`checkSimulation(scope,source,frame,model,expected)` 读取[原候选](../strategy/ROUND.md#candidates)和本轮输入。Shadow [本人确认](EXECUTION.md#manual)独立定位。回 `sourceKey,action,shareId?,reference?,price?,quantity?,fee?,eligible,reasons,dependencies`，内部试算不能单独执行。

1. 自动来源键为本运行、交易对、原轮、原候选、动作及对应原份额（买入用固定买入标记）。人工来源为同范围、原操作和所选份额。每一原来源最多一次成交，同轮同份不能换动作重复退出。重入先读原效果。自动建议只读，同域核父轮、执行代次、原顺序、买入应用或退出绑定。普通未命中不造候选或拒绝。已有建议时，原判断和是否成交分别核，结果未明不得用空成交列表推定拒绝。
2. 自动动作在本用途许可、原应用、方向关断史、窗口和版本下核 `readCandidate / recheckStrategyBasis`，买入再核 `recheckOpportunities` 及[本次本金亏损](../portfolio/RISK.md#principal-loss)。锁后核完整前序、价格证据、经济版本和[资金与全量](../portfolio/SIMULATION.md#eligibility)。实时限原计划点至下一点前。回测只认原授予、段界、历史位置和阶段，在独占子运行的当前计算状态核，分段提交时校验归属和前序。
3. 自动只用原判断截点 F，人工只用 [TR-03](EXECUTION.md#manual) 复核通过后首次固定的确认截点 t。两者各按当时可知的[紧邻完整成交秒](../market/PRICE.md#sim-reference)定价。截点与发布边界只固定一次，本次执行中的试算和成交共用同一依据。记录截点、所取秒、原值、质量与版本或实际缺项。缺价、无成交、缺动态依据、量价不合法或动作已失效即本次不成交。不得更新参考、延长窗口或追补。估值独立核。
4. 本轮先按稳定顺序处理轮初旧份，再核一次买入。卖出及实际费用先计入本次权益，达到本金亏损阈值或必要失证只放弃本次买入，买入只用轮初与当前均可用的本金和名额。同轮新仓下轮才参与卖出。

<a id="verify-eligibility"></a>

**验收**

B=500，轮初可用 490，同轮回款 100 仍不能买。容量已满，同轮卖出也不补买。F=15.520 秒只认 [14,15)，即使写入跨过 16 秒也不能换价。窗口已失效时不成交。

<a id="direct"></a>

## TR-54　按本轮价格直接成交

`executeSimulation(scope,source,frame,model,expected)` 内部复用 TR-53。按同一快照完成下表及[结算](#settle)，回 `sourceKey,outcome,reason,fillRef?,effectRef?`。信号真假与是否实买分别记。未成交只保留必要判断及限制，不产生费用、份额、资金冻结或跨轮执行责任。

| 动作 | 成交价 p | 必要条件 |
| --- | --- | --- |
| 自动买入 | 有效参考价 R | 按[数量网格](EXECUTION.md#buy)取 `q=floorQty(B/R)`，先证足额 B、名额和六项机会，再验 `0<q×R≤B` 与费后净到账正 |
| 固定止盈、浮动止盈 | R | 原份绑定与触发有效，按 R 核完整成本、进位卖费和相应最低净收益。浮动回吐线只参与判断 |
| 固定止损 | 原固定止损价 S₀ | 按策略优先级核 `R≤S₀<W`，W 为原毛成交加权均价。按 S₀ 核允许亏损和交易条件，直接全量卖出 |
| Shadow 人工卖出 | 确认截点 t 的 R | 核本人权限、原份状态和全量，不受自动获利条件约束。Backtest 无此动作 |

卖出只取选中一份的全部合法数量。精确核 p、q 的上下限、网格、名义额和适用过滤，不另改价，不截小数量。保存触发价、成交价及各自用途。固定止损可能低估跳跌损失及历史回测的最大回撤，结果必须明示。全部为本地虚拟效果。

<a id="verify-direct"></a>

**验收**

买入 R=100 时按 100 成交，不看下一秒。止盈成立且 R=110 时按 110，只有秒内最高触及不成立。S₀=98、W=100、R=94 时按 98 计价及算费，R=98 同样触发，R=99 不触发。R 缺失不能仅凭 S₀ 成交。

<a id="settle"></a>

## TR-55　交付模拟成交与费用

[费用原值](../../database/TRADING.md#fee)按固定模型计算。`ceilUnit(z,u)=ceil(z/u)×u`，rb、rs 分别是买卖费率换算后比例，ub、uu 分别为基础币、USDT 的正记账单位，u 取对应原币单位。用未舍入乘积一次向上取整，整单位不多加。不能用数量步长或价格档代替。

| 结果 | 成交与费用 |
| --- | --- |
| 买入全成 | 支出 q×p USDT。费用 `ceilUnit(q×rb,ub)` 扣所收基础币。净到账 q 减该费，不再扣 USDT |
| 卖出全成 | 毛回款 q×p。费用 `ceilUnit(q×p×rs,uu)` 扣 USDT，净额按[实际退出](../portfolio/SIMULATION.md#settle)处理 |
| 未成交 | 无成交、无费用、资金与持仓不变 |

1. 以原来源唯一写[成交事实](../../database/TRADING.md#fill)，保存业务截点、原量价、未舍入费用依据及量化实值。以同一来源给 `SIM_FILL` 经济根。虚拟处理在本地直接调用 `applyEconomicFacts` 并以原成交来源为 `deliveryRef` 核 `readEconomicReceipt`，复用经济分量与前序核验。成交、费用、资金、持仓、经济修订和结果计数一起成立。
2. Shadow 在原保护内同连接提交，回测按子运行有界分段一次写齐段内必要事实和对应状态。任一不符整次或整段不生效。新份额按[买入时依据](FACTS.md#binding)登记绑定，待绑定仍列资产和限制。
3. 原因、截点和原效果供查询。回执丢失先查原来源、成交、费用、经济签收及段界或周期版本，已成立只返原结果。人工缺价不成交也按原操作保留该结果及截点，不生成成交或费用。未知时保护依赖，只核原效果，不用新价格或余额重建。

<a id="verify-settle"></a>

**验收**

买 2、成交价 100、费率 0.1%、基础币单位 0.001，扣 0.002，得 1.998。若全量合法按 110 卖，毛 219.78，卖费率 0.1%、单位 0.01，0.21978 进位到 0.22，净收 219.56。重复处理和回执丢失均不能多扣一笔费或多建一份仓。

<a id="close"></a>

## TR-56　核实模拟原效果与截止

`verifySimulationEnd(scope,cutoff,mode,expected)` 核本运行判断与人工动作已停止进入、在途写已收束、终止边界及成交、费用、经济签收、绑定和权益依据的实际范围。返回 `closed,through,receipts,missing,limitations`。核实本身不触发交易。

- [回测](../backtest/EXECUTION.md#finish)只接收截止内的可信计算段。[实时模拟](../shadow/ENDING.md#normal)核截止前已生效动作。终态必须挡住迟到写入，保留余仓和未明事项。
- 正常结束核齐必要事实。失败或异常只报可证范围及缺项。确认未生效的动作不补做。截止不平仓，不另取未来价格。

<a id="verify-close"></a>

**验收**

同一卖出在截止前已成立，确认晚到只返回原结果。截止先封闭则无新成交。中断后只核原效果，不能凭恢复时行情补成交。
