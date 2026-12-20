# Trading｜单张撤单、保护失效与止损接管

[功能目录](README.md#functions) · [预览并确认单张撤单](#manual) · [登记和执行唯一取消](#register) · [保护已失效的自动委托](#invalid) · [执行止损接管撤单](#takeover)

[运行协议 T](README.md#http) · [实际交出](DISPATCH.md#handoff) · [原单结果](QUERY.md#orders)

仅实盘适用。三种来源各有授权。同一张原单只处理一项未结取消。撤单只能争取取消该单尚未成交的余量，不能撤回已发生的成交。独立遗留按自己的操作范围处理。

<a id="manual"></a>

## TR-10　预览并确认单张撤单

从原周期订单详情点「撤单」，看清范围后直接确认。目标 `orderRef` 必须是本运行可操作的确切订单，核调用证据及真实对应。未发本地请求、仅有建议和未知订单不伪装成可撤挂单。本人不输数量，不按客户号选单，不批量。

| 入口 | 输入和结果 |
| --- | --- |
| POST `T/orders/{orderRef}/cancel/preview` | `symbol,scope,expectedRevision`。返回 `previewRef,expiresAtUs,orderRef,orderRevision,origin,accountLabel?,side,price,quantity,executed,remaining,reservations,existingCancel?,impactRef,risks,reasons`。仅 REAL，显示脱敏账户和准确外部单依据 |
| POST `T/orders/{orderRef}/cancel` | [确认命令](README.md#receipt)，`action=CANCEL_ORDER,objectRef=orderRef,payload={}`。绑定预览目标及修订。返回 `OperationView`，data 另列 `orderRef,cancelOperationId?,registeredRemaining?,actualCanceled?,pendingEffects` |

**本人同意取消该原单在实际撤成时仍未成交的全部余量。** 实盘预览后仅同一单新增可靠逐笔成交使余量单向下降，且其余必要条件不变，可沿用原确认。保留原确认版本，另记这次核到的真实版本、成交和余量。不能仅凭累计减少、版本更大或相同价格跳过差异验证。

- 目标、归属、授权、范围改变，余量增大、出现新不确定性或确认过期，先核实，必要时重新预览确认。全成或已证不可再撤时不发撤，给实际原因。
- 已有未清取消先查原动作。取消撤单确认页不改变原单。暂停、关卖和整笔锁不单独禁止本人有资格的单撤。停用、真实交易禁令、原权限和结束边界另核。

<a id="verify-manual"></a>

**验收**

预览余 10，确认前新增原单逐笔 5，可按同一确认办余 5。撤中再成 1，最终成交 6、实际撤掉 4。先收到撤成仍须收齐 6 的费用与经济效果。若确认前全成，外撤次数为零。余量从 5 变 6 或目标换单不能沿用旧确认。

<a id="register"></a>

## TR-11　登记和执行唯一取消

`registerCancel(target,origin,authorization,expected,dependencies) → CancelOutcome`。目标含真实账户域、交易对、已证订单身份和原请求。原键由本人操作、确切更正影响或已核原触发的接管授权给出。

| 来源 | 成立条件 | 交出前再核 |
| --- | --- | --- |
| MANUAL | 本人确认且在具体权限和范围内 | 原单对应、有效余量、原确认适用性与当前实际许可 |
| PROTECTION | [原自动卖单确已失效](#invalid)，有独立安全授权 | 有证原因仍成立，实际目标仍可撤，不能因另一个原因猜测而续办 |
| TAKEOVER | [同份止损替换可行](#takeover)，原建议登记时有效 | 原接管授权、触发、控制及假设解除后可行性 |

1. 按[共同顺序](../../03-DATABASE.md#locks)核原操作、真实处置资格、准确目标订单和所有既有取消。原单排他与[未结唯一约束](../../database/TRADING.md#cancel)共同防并发。已登记同键按原结果返回，其他请求遇到已有未决仅报告和查该次，不借用或改变其授权。
2. 确为新动作，核原理由和对象、最新完整逐笔、真实未成和权限。写 `cancelOperationId,target,origin,authorizationRef,confirmedBasis,remaining,revision,impact`、原回执及必要保护，同成同败。不能新增反向单、叠加原预占或把订单先改成已撤。
3. 实盘由[原调用](DISPATCH.md#claim)用 CANCEL 及本次 `cancelOperationId` 唯一认领，按原来源核 H。只撤已证明的确切外部原单，不依靠同号猜测。必要撤单权限、真实签名和限额仍有效，无关的新单报价、资金或替换条件不附加到本人或安全单撤。
4. `CancelOutcome` 逐项给登记、实际交出、外部取消结果、目标终态、成交与费用覆盖、保护和下一可查对象。原单和取消各核各的。超时不重发，撤拒仍看原单，已撤仍查成交。只有前次取消及影响已核清且目标仍可撤，才可按新的合法依据另办。

撤清不自动重挂、解锁或停止策略。未锁且自动资格有效，后续合法轮可以再给新建议。只想停止这笔自动管理可另办[整笔锁定](../portfolio/POSITION.md#lock)。

<a id="verify-register"></a>

**验收**

本人确认、止损接管、保护失效同时竞争，最多一项未清。失败方查胜方，不换原因再交出。目标隔离到遗留时不得同时使用两套处置权。取消已发后原单全成，真实成交全量入原处理，撤单回执不能增加可用资产。

<a id="invalid"></a>

## TR-12　保护已失效的自动委托

仅由可靠真实经济更正精确影响原自动卖单的授权、费用、成本或数量保护时，沿原依赖调用 `evaluateOriginalProtection(orderRef,correctionRef,basis)`。不扫全部挂单。必须有原授权、真实目标和仍有未成量。返回 `profitCheck,quantityCheck,failedParts,evidence,remaining,revision`，各项区分成立、失效、未知。

**原整单收益。** 将已成部分经更正的完整实际净收益记为 E，原单名义未成交量为 u，原限价为 p，可比的最不利剩余卖费为 V，原保护范围未结转的完整经济成本为 Cᵣ。用 `E + u×p − V − Cᵣ` 对照原固定目标 T、原浮动最低盈利 F 或原止损负额度 −L。含等号仍成立。要能证明已成和剩余不漏不重，不能重摊保护线、换用当前策略或仅算余单。

**数量与归属。** 另核是否有证不能承担原单准确余量。核真实更正、归属、原锁及支付重叠。账户可用低、锁量未证、普通部分成交、估值波动或暂缺费项单独均不能证明失效。收益达标也不能覆盖有证数量不足。

任一项有充分失效证据且授权与实际目标完整，可据独立安全依据登记单撤。另一无关项缺证不额外拦截。实发前复核更正、最新成交、目标和原失效依据。依据已变、已无余量、目标不明或仍禁发撤均不交出。不需新判断、替换单或再次人工确认。不能据此撤人工单、外单或自动改价。

<a id="verify-invalid"></a>

**验收**

已成收益 15、余单贡献 −5，原保护 10，等号保持。更正使余量需 5、可靠证明只能承担 4，按数量失效核单撤。仅可用 4 而尚有确属原单的锁量不能径判不足。原授权缺失即使价格大跌也不发。

<a id="takeover"></a>

## TR-13　执行止损接管撤单

`prepareTakeover(scope,shareId,originalRequestRef,planRef,triggerRef,basis)` 为[替换可行性](../strategy/EXIT.md#takeover)提供有证输入。组织方按实际意图准备必要账户与交易事实，核原自动止盈、同一份额、当前 S、触发、控制及原执行。登记时还须有本轮有效 TAKEOVER 建议。已有建议不能替代最新可替换证据。

**只读试算**　假定无新增成交及其他变化，仅解除确属这一单且确可解除的占用。以当前完整净余重新求 q，按 S 核支付、全部费用情景、账户实际锁量与可用、公共和运行两层保护、反向单及静动态限制。原预占与实际锁若重叠只释放同一分量一次。保留所有其他负担。返回 `canReplace,originalRef,releaseParts,q,S,feeCoverage,checks,dependencies,reasons`。可行性不明或失败均不得先撤。

| 原止盈位置 | 动作 |
| --- | --- |
| 只有建议 | 无单可撤。无其他冲突时由原轮按正常止损判断 |
| 已接纳且确证未交出 | 仍须可替换。先封闭所有旧发送路径，核原请求未用量，无外撤 |
| 原接纳、交出或映射未知 | 核原单，保留责任，不凭客户号撤 |
| 有效自动止盈单，含部分成交 | 只办这一单余量，已登记其他取消则等原次。人工单、买单、止损单和外单均排除 |
| 已可靠结束 | 不再撤，核成交和经济后果，等待后续判断 |

`recheckRegisteredTakeover(cancelOperationId,currentBasis)` 在 H 前重核原授权、同一计划、有效触发、方向、锁史和最新替换假设。已登记的撤单不因原轮到期单独终止。不能拿新计划补旧授权。暂停、关卖或锁定先使之失效则不得交出，H 在先仍查原结果。

<a id="verify-takeover"></a>

**验收**

原量 10，撤中成交 4，先结算成交、费用、成本和保护，无其他消耗才按余 6 在后续合法轮重新核计划与触发。不能沿用 10 或收到回执立即卖 6。零成撤清且原触发仍有效，价格回升不清触发。全成则无单再卖。未经证实可替换不得撤。
