# Trading｜从原建议或本人确认到接纳

[功能目录](README.md#functions) · [生成自动买入委托](#buy) · [生成自动退出委托](#exit) · [预览及确认人工全量卖出](#manual) · [核实交易条件与冲突](#check) · [接纳并预占原请求](#accept)

自动路径读取[已成原轮](../strategy/ROUND.md#candidates)，本人路径读取[准确原操作](README.md#receipt)。先备齐事实再进短事务。`OrderPlan` 为待核内容，实际接纳才有 `requestId`、预占及后续责任。预览和准备均不能产生可发送的授权。

<a id="buy"></a>

## TR-01　生成自动买入委托

**用途约束。** 委托、接纳、买一卖一、真实资产、公共 BNB、Account 和发送保护均限实盘。两种模拟用[原轮直接成交](SIMULATION.md#direct)，只共用精确网格计算及适用的保护条件。实时模拟人工卖出用下列独立输入。

`prepareAutoBuy(scope,symbol,candidateId,asOf,dependencies) → OrderPlan`。核唯一买入位置、预算 B、原应用、计划、当前方向和实际执行。只用当前[有效卖一](../market/PRICE.md#book) a。取档前核原点 o 与正步长 d，向下取 `o + floor((x−o)/d) × d`，向上同理用 ceil。仅在有效网格定义域内取正档。以整数或精确比值判档，不先舍入除法结果。

1. 价格 `p=floorGrid(a)`。以实际价格档向下对齐，取不到合法正档失败。机会用 a，不能换成 p。
2. 毛委托量 `q=floorQty(B/p)`。核 `q>0`、`q×p≤B`，并证明再加一个数量步会超过预算。名义金额按原精度。另核全部量价规则，不能因最大量、缺口、容量或费率把 q 截小。
3. 固定 `BUY,LIMIT,IOC,p,q,B`。不从 B 另扣假设的买费。按买入方向核预计费用、正净量、真实支付及普通回退。不能用预计量冒充到账。接纳按[完整 B 与一个容量](../portfolio/CAPITAL.md#reserve)占用。排除自身只对已证本次占用生效。
4. IOC 未成交部分不转挂、不补买。按真实成交、费用与终态核未用部分。空成交列表不足以释放，后续可买须有新的合法建议。

<a id="verify-buy"></a>

**验收**

B=1,000，a=100.037，零原点，价格档 0.01、量步 0.001。得 p=100.03，q=9.997，名义金额 999.99991，仍占 1,000。若最大量 9.9 或最小名义金额 1,000 则拒绝。不能改价、拆单、缩小预算或把余额当作预算。已成三笔仍只占一个买入名额。

<a id="exit"></a>

## TR-02　生成自动退出委托

`prepareAutoExit(scope,symbol,candidateId,positionBasis,asOf) → OrderPlan`。核本笔[数量已清](../portfolio/POSITION.md#allocation)、实际经济依赖、卖出绑定、锁史、阶段、触发、完整净余 Q 和[整笔委托量 q](../portfolio/DECISION-INPUT.md#basis)。单笔只允许一项相容退出责任。原单未核清转相应[接管](CANCEL.md#takeover)或原责任核查，不能把 TAKEOVER 当卖单。

| 原建议 | 价格推导 | 最终保护 |
| --- | --- | --- |
| FIXED_PROFIT | 按[保护价格](../portfolio/DECISION-INPUT.md#solve)取 `(C+T)/(q×(1−r))`，与当前有效买一取高后向上对齐价格档 | `P(p) ≥ T` |
| TRAILING_PROFIT | 取 `(C+F)/(q×(1−r))`，与有效买一取高后向上对齐 | `P(p) ≥ F`。不用峰值、回吐线或观察利润 |
| STOP | 只取[已证固定 S](../strategy/EXIT.md#stop)，核原计划、有效触发和当前全量。无需为抬价取买一 | 不因普通费率或公共 BNB 价格变化重定 S。核实变、现行规则和全部实际支付 |

固定 `SELL,LIMIT,GTC,p,q,logicalBuyId,protectionRef`。止盈用 `PROFIT_FLOOR`。C 含尾量，r 取本次适用普通综合费率较高者。按真实原点、正步长及精确比值取档。依据不足、无合法解和最终档不合格分别报告。以最终量价复核原保护、适用费率、实际支付及静动态过滤。卖出资格不靠任意截取可用子集。卖完 q 仍有尾量时按[真实尾量](../portfolio/POSITION.md#tail)处理。实质改变先核适用性，不能挪用其他持仓的成本。已接纳后只核原委托，不按新买一改价。GTC 不按时间自动结案。

<a id="verify-exit"></a>

**验收**

零原点、价格档 0.05，底价 100，买一 100.01，止盈取 100.05。若动态上限为 100.02 则拒绝，不能退回 100、试其他价或少卖。Q=10.5、量步 1，q=10，仅能支付 9 时不卖。止损 S=98.10、现价 94，仍只核 98.10，不能改成市价。

<a id="manual"></a>

## TR-03　预览及确认人工全量卖出

**实时模拟。** 仅 SHADOW 在原 T 域按 [SH-07](../shadow/EXECUTION.md#manual) 选一笔。POST `T/manual-exit/preview` 仅收 `symbol,scope,logicalBuyId,expectedRevision`。返回 `previewRef,expiresAtUs,buyRevision,impactRef,logicalBuyId,Q,q,tail,reference?,fees,lock,risks,reasons`，量只读，预览价只作说明。POST `T/manual-exit` 沿[确认命令](README.md#receipt)用 `MANUAL_EXIT,objectRef=logicalBuyId,payload={logicalBuyId,quantity}`，数量必须等于原 q。拒绝价格及提醒字段。BACKTEST 无人工入口。

**人工确认截点。** 服务端先核访问权限和原操作。仅新动作按 [SHADOW 锁序](../../03-DATABASE.md#locks)取得周期、持仓等必要保护，重核确认未过期、对象与版本、原锁、实际可卖全量及权限。全部通过后，第一次同时固定本地行情的可知边界与取价时刻，记该时刻为 t。只取一次[模拟参考价](../market/PRICE.md#sim-reference)。页面点击、服务端收件、预览和最终提交的时间均不用于选价。本次 `MANUAL_EXIT` 属本人 RUN_TRADE 域，按原周期、原操作和持仓定位。合法时以该截点收盘结算本笔全部合法数量并独立提交，不与自动动作或结束合并。原结果未明不重新定价，停止先于成交生效即禁止新卖出。

本金亏损阈值不限制独立卖出。按该参考核实际费用和成交条件，成立即按原 q [直接成交](SIMULATION.md#direct)。缺价时记录本次不成交及原因，不等行情。`OperationView.data` 给 `outcome,fillRef?,price?,quantity?,fees?,reasons`。结果未明按原操作查，不能重取行情改写。

**实盘。** 从[持仓](../portfolio/POSITION.md#position)选准一笔活动持仓，输入合法正限价 p 和低价提醒阈值 θ。θ 为非负人类百分数，无偏好时建议 5。原量、全量 q 和尾量只读。允许本人确认亏损，不依赖自动信号、自动止盈或解锁。须按[整笔核量](../portfolio/POSITION.md#allocation)证实最终净到账。仍可能漏基础币成交或原基础币费用数量未定，不能按暂见量卖出。全部原币量已证、只欠 BNB 历史折价且不依赖所缺收益计算时，可按本人实际授权预览及确认。按[普通费率](#check)列预计卖费及其依据，不推定完整成本或收益，不依赖公共 BNB 价格。仍须核实有、占用、全部相关订单、费用支付及净回款非负，真实异常扣费已经发生时照实接收。不能跨笔合并、指定部分、含未来到账或借用此入口处理独立遗留。

| [T 入口](README.md#http) | 输入 | 返回 |
| --- | --- | --- |
| POST `T/manual-exit/preview` | `symbol,scope,logicalBuyId,expectedRevision,price,warningPercent`，修订取该笔 | `previewRef,expiresAtUs,buyRevision,impactRef,logicalBuyId,Q,q,tail,price,notional,warningPercent,warning,reference?,lock,application,existingOrders,fees,risks,reasons` |
| POST `T/manual-exit` | `action=MANUAL_EXIT,objectRef=logicalBuyId`。[确认命令](README.md#receipt)，`payload={logicalBuyId,price,quantity,warningPercent,warningAccepted?}`。quantity 只能原样回传 q | `OperationView`，接纳时给原请求与实际占用，未交出和外部状态另查 |

**只提醒一次。** 生成确认单时只读一次已有的[最新可信成交](../market/PRICE.md#trade) R 和时点。`p<R` 且 `100×(R−p) ≥ θ×R` 时 `LOW`，必须明确接受低价。仅提醒价无效时 `UNVERIFIED`，单列「本次无法核实偏离」，须明确接受这一项。两种情况 `warningAccepted` 取对应枚举，与依据绑定。其他为 `NONE`，不要求额外接受。不能用买一、成本或旧图代 R。

同一有效确认单不跟踪提醒价。其自然变动、过期不重评，限价、阈值、数量、目标或其他必要影响改变、确认过期则重新预览。取消即不执行。本次确认不含撤单、改策略或解锁。确认后按具体意图再核实际资产、费用、整笔委托量和全部必要交易条件。合法时按原 p、q 生成 SELL LIMIT GTC。提醒豁免不能替代必要取证。

| 与旧自动管理相遇 | 处理 |
| --- | --- |
| 仅有建议 | 预览不抢占。实际办理能可靠封闭冲突路径才人工优先，人工预占成立后旧冲突建议不能再占 |
| 已接纳且确证未交出 | 先封闭旧发送路径，核清原影响及释放，按新状态重新预览确认。无对外撤单 |
| 可能已发、未核清或已有真实单 | 查原结果。真实挂单另办[单撤](CANCEL.md#manual)。已有人工卖单也不叠卖 |
| 独立其他持仓、外单、原买单 | 不擅自撤改。另核实际资源和冲突，未证净量不提交，已核清后出现矛盾新证据转异常 |

<a id="verify-manual"></a>

**验收**

R=100、θ=5，p=96 不提醒，随后 R=102 同单不再弹窗。p=95 恰提醒，θ=0 且 p=R 不提醒。无法核偏离时普通接受低价不能代替专项确认。浏览器篡改 q、未清旧单、同笔重复确认均不得新占用。锁中卖出不解除本笔锁或改变另一笔的锁。SHADOW 取价前确认已过期或原笔已售，不能成交。确认价 102 则按 102 成交，缺价不卖。两种结果重放均不再取价。

<a id="check"></a>

## TR-04　核实交易条件与冲突

实盘先核本地资格和可确定的限制，由 Trading 通过 `prepareExecutionBasis` 组织取得 [Account 执行依据](../account/SOURCE.md#execution)、[Market 规则](../market/SOURCE.md#rules)及必要价格，尽量最后核实际余额和锁量。按同一次意图限定范围，全部网络在短保护外。下列检查按接纳和真实交出两个时点独立执行。

| 检查 | 输入、判定和返回依据 |
| --- | --- |
| 原许可 | `recheckStrategyBasis` 核控制史、方向、执行、原对象和自动候选期限。`recheckOpportunities` 用本次有效卖一、实际时点和集合重查买入六项，按[原规则](../strategy/BUY.md#price)排除准确自身。自动来源按[原轮与候选](../strategy/ROUND.md#candidates)取交易对、计划及当时依据，原信号不重算。人工按原确认风险及当前资格 |
| 量价与真实资格 | `recheckFixedBuy / recheckFixedExit` 核固定方向、时效类型、网格、名义额上下限、数量、必要动态参考、执行报价、当前可交易、原保护及真实订单限制。缺规则或未知时效不放行 |
| 账户和时间 | 核稳定账户域、当前激活、权限、短期凭据、余额、锁和限制头。余额从请求发起算最坏年龄严格小于 5 秒，费率及规则按各自政策，盘口年龄须独立证明。静态规则和费率从请求发起算最坏年龄各自严格小于 300 秒。头提前失效立即受限。仅执行余额过期时，在原意图期限内由 Account 做一次有界核验，不改变原判断或增加发送机会 |
| 真实反向单 | 同账户同交易对核全部反向活动及可能已发请求，含外部单、其他来源和独立遗留。买价 ≥ 对手卖价或卖价 ≤ 对手买价有相遇风险，先挡冲突。覆盖缺失不能当无冲突 |
| 防自成交 | 实盘新单须证实支持并显式固定 `EXPIRE_TAKER`。不假设默认或未来作为挂单方也受全保护。防自成交取消量不得当成交。不能代本人撤对手单 |
| 资金与权益 | [evaluateResourceEligibility](../portfolio/README.md#eligibility) 核实际可用和归属两层、共享负担、已扣未反映、原预占重叠、可能责任、实际经济影响。买入在接纳及实际交出前再按[原本金与当时权益](../portfolio/RISK.md#principal-loss)核实，缺证或触线不放行本次。原币逐一可付，不能以等值或账户总额代替 |

### 实盘普通费率与实际支付

`prepareFeeBasis(accountDomain,symbol,side,orderType,sources)` 取 [Account](../account/SOURCE.md#execution) 有效的角色、方向、费用分量与支付依据。按同域和真实类型交 [Portfolio](../portfolio/DECISION-INPUT.md#quote) 的 `estimateFeeRate` 分别合计适用 Maker、Taker 普通综合比例并取高，返回 `rate?,feeBasis,validUntilUs?,missing[],reasons[]`。预估不含 BNB 优惠，不索取预计费用折算行情。`paymentBasis` 单列实际可用原币、锁定、负担、预占、允许的支付与回退条件、实际核验时点及修订，不能以估计值充当可支付证明。

在本次实际委托前，净利润判断与执行条件分开。按[上限筛查](../portfolio/DECISION-INPUT.md)决定是否需在轮外补取费率，不为普通峰值观察调取专属委托规则。上限相等或未证不能跳过，已激活浮动持续核可信费率，缺证不倒填。实际买卖及止损计划、接管按用途补齐[私有依据](../account/SOURCE.md#execution)。实际费用只用真实成交证明。

- 买费通常取所收基础币或公共 BNB，预估基础币费用 `q×r`。卖费用收到的 USDT 或公共 BNB，预计卖费 `q×p×r`。核实本次真实支付来源和普通回退。公共 BNB 不逐单硬分配，普通回退有证且可支付时 BNB 不足本身不否决。费用、回退或必要支付不明则限制依赖的新动作。保实际预算与原币占用，不能因估费偏低多放余额。
- 原判断、接纳、[实际交出](DISPATCH.md#handoff)按各自需要核费率及来源、原建议或确认、量价、过滤、支付、权限及期限。普通费率变化不重建有效 S。接纳前不沿失效依据接纳，已接纳后依赖费率实变不按旧据发送，先核原路径和占用。已挂单不因估算变化撤改补，只保本人撤单或有独立条件的止损接管。
- 预计净利和止损金额不保证实际结果。真实成交后按逐笔实际费项、原币、净到账及实际归属结算，运行按适用范围核双成本。独立卖出只核实际扣量、可释净款、负担和经济签收，免经营结转。实扣 BNB 先核原币，有经济用途才按[首次历史折算](FACTS.md#fees)。模型外结果照收，未证限制相关使用并交本人核查。不能用预计额填缺、冲抵实费或重做原交易。

<a id="verify-check"></a>

**验收**

同价反向单在独立遗留仍拦。只有活动列表一页不放行。签名前余额尚差一微秒到期而 H 已满五秒必须拒绝。卖费按普通比例预计 1.01，真实两笔合计扣 1.02 时按实扣入账，预计额不再扣一次。只有估费需求时 BNB 行情请求为零。两交易对并发使用同一公共余额，后取得保护者按实有重核。模拟不得触发任何账户读取。

<a id="accept"></a>

## TR-05　接纳并预占原请求

本节只处理实盘。`BUY / FIXED_PROFIT / TRAILING_PROFIT / STOP / MANUAL_EXIT / LEGACY_EXIT` 均须先可靠接纳一个带原授权、唯一目标和预占的请求。接管撤单不产生新卖权。BACKTEST 和 SHADOW 由原运行方调用 [executeSimulation](SIMULATION.md#direct)，按本域来源核原成交及经济效果。

`acceptOriginalRequest(source,authorization,plan,dependencies) → AcceptanceOutcome`。稳定来源为原运行候选或本人确认的原意图，核目标和业务域，不以随机操作号代替。`OrderPlan` 给 `scope?,symbol,sourceRef,subject,side,type,timeInForce,price,quantity,resourcePlan,protection?,ruleRefs,feeBasis,paymentBasis,validity`，固定账户身份、适用防自成交模式。运行请求必填 REAL 的 scope。[独立新卖出](LEGACY.md#sell)只用原来源、截止和指定独立资产及其修订。签名、会话或临时票据正文不落业务记录。原建议不改写。请求持有独立可核的授权、原应用或买入绑定及生效边界，不能只留临时行情引用。核清原结果优先于判定新动作是否过期。

1. 准备后按[锁序](../../03-DATABASE.md#locks)先争原键，再取所需早序资格、控制、来源、冲突、资本和实际对象。等待后用新读取核成员、时间、版本及原结果。已成返回原结果，未明先查，不能重新生成请求。范围扩大或缺早序保护退出重备，不逆序补锁。自动接纳、必要拒绝和未决共用同一规范来源保护，空位也要保护。等待后用新语句同时查 `trading_request` 和 `trading_operation`。核域、原内容、目标和有效前序，命中原结果不再消费。矛盾先隔离，仅两边均无原效果且已排除旧事务才可首次办理。
2. 确为新请求且适用的策略、资金、账户和交易条件均可靠时才固定 [TR-06 实盘号码](DISPATCH.md#number)。服务端在原事务内确定 `requestId`，这也是主预占的唯一键。买入为该次原意图分配整笔买入 ID，活动卖出核原买入、数量核清及指定目标的唯一退出责任，遗留新卖出核本人确认的单一独立目标。`subject` 须与原意图和资金参数逐项相符。买入只在此处补入新买入 ID，已有卖出对象不得替换。按 `(source_domain,source_key)` 唯一接纳，原意图由来源及授权目标共同证明，冲突按命中约束办理。
3. 插入[含唯一授权目标的请求](../../database/TRADING.md#request)，在同一事务调用 [reserveForAcceptance](../portfolio/CAPITAL.md#reserve)。以同一 `requestId` 贯穿六类真实来源。`BUY` 按同一买入 ID 建立整笔并占一个名额，另占完整预算。`FIXED_PROFIT / TRAILING_PROFIT / STOP / MANUAL_EXIT` 保护原笔合法全量，登记管理经历及 [Strategy 冻结](../strategy/EXIT.md#binding)。`LEGACY_EXIT` 核独立确认、目标版本和在途空位，同成[独立卖单](LEGACY.md#sell)及整笔合法量的保护，不取得原周期的交易资格。核回传请求键、目标、保护和影响修订，写 `acceptance_basis` 作为自动成功回执。本人命令仍保本人原回执。未获接纳且确需留据的拒绝或未决只记最小原操作，不能据此认领真实订单，普通判断不记交易流水。任一必要效果未成，全组撤销。
4. `readAcceptanceOutcome(domain,sourceRef)` 按原键给 `accepted,known,requestId?,appliedParts,pendingParts,reasons`，已有请求时按同一键核原接纳及预占实际成立范围，未知时不得解释为否。可靠接纳只允许[原正常调用](DISPATCH.md#claim)继续。提交不明先按[原事务](RECOVERY.md#unknown)核清，不能凭新读到请求补发。已证拒绝无请求也能查。传输进度分别按认领、交出事实、实际受理和成交取证。

<a id="verify-accept"></a>

**验收**

并发重复通知、本人双击、不同操作号重用确认，各只能有一次原请求、预占和管理效果。原目标缺失、改投另一笔或独立资产修订失配均拒绝。首单占用后第二笔不能透支。写冻结失败时无卖出请求和孤立占用。可靠接纳后尚无真实订单号时可查原请求，不得伪造挂单或再次买入。缺准确原请求时，即使外部有相同客户号、量价和时间，也不能补造授权、预占、受管单或持仓。并发一方接纳另一方拒绝，两种先后和等待方初次读空均要验证。不得一边已有请求另一边又落拒绝，也不得将提交未知伪装为拒绝。六种来源逐个核请求号与预占主键相同、目标互斥，交接后原号不变。独立单写失败时，本次请求和预占也须回滚。
