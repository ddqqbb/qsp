# Trading｜一次确认结束与本地核清

[功能目录](README.md#functions) · [确认进入结束](#entry) · [核清旧执行与发撤先后](#paths) · [本地核清结束条件](#review)

[实盘协议](README.md#real) · [首次启动](LIFECYCLE.md#start) · [真实交出](DISPATCH.md#handoff) · [自动交接](HANDOVER.md#confirm)

**本人看清影响后确认一次「结束周期」。** 进入结束后不再交易。系统核清本地状态，自动生成最终报告并交接。原挂单仍可能成交。尚不能安全交接时保留资格、资产和责任，说明受阻原因和仍在处理的对象。

<a id="entry"></a>

## TR-31　确认进入结束

| 请求 | 输入与返回 |
| --- | --- |
| POST `TR/end/entry/preview` | `previewEndEntry` 按原 REAL、交易对和当前修订读实际前态。返回 `entryBasis={cycle,started,control,positions,shares,requests,openOrders,possibleDispatch,cancellations,fees,asOfUs,coverage,unknown,expectedDestinations,consequences}` 及预览依据 |
| POST `TR/end/entry` | `enterEnding` 按 `ENTER_END`、原周期、原预览和本人确认办理。返回 `entryOperationId,enteredAtUs,closureRevision,pendingParts`。进入已成只证明封闭生效，交接结果见[进度](#review) |

页面显著列出不可撤回、不会自动撤单或清仓、在途可能新增成交。分列原订单、各份净余、尾量及费用，说明按实际截止核账、生成报告、交回可释放资产、逐份和逐单移交未清责任并释放资格。预览是当前估计，确认覆盖沿这些规则自动处理后到变化。初看允许明确缺项，不能把未取齐的订单写成无单。本人取消预览保持原状态。待启动、运行、暂停、停买、等恢复都可进入。即使停用、余额待核或无价，只要有本人权限、原身份与前态可靠且能封住新执行，仍允许收紧。创建或首启的本地效果不清，先[查原操作](QUERY.md#original)。

1. 在[共同保护](../../03-DATABASE.md#locks)下核原操作。已可靠进入的重复点击只返回原进入或进度。新键不能改绑原进入、产生另一份授权。锁原活动资格、[策略控制](../strategy/CONTROL.md#real-lifecycle)、必要来源、所有实际动作与资产影响。等待后用新语句核实际状态。首启刚生效、责任或归属实质改变须重看。
2. `enterRealEnd` 将真实进入时点、原进入键和 `ENDING` 一起固定，[活动资格](../portfolio/LIFECYCLE.md#admission)仍归原周期。`sealExecution` 使判断、绑定推进、追踪、换策、方向、计划与恢复失去执行资格。保留适用旧锁、旧管理及已成立结果供结算。
3. `sealRunActions` 同时禁止新接纳、原请求再交出、本人发撤、保护性撤单、接管、替换、活动锁变更等全部原运行操作。与原结果、控制、封闭依据同一提交。已成立的事实接收、实际费用、经济交付和必要风险保护继续。无用的判断需求可释放，保留其他消费者和截止估值。
4. 回滚核实后沿原前态办理。提交或保护发布未知限制相关两侧，先核各方原效果。不能把超时当作已进入或恢复执行。本步不冻结、不交还、不释放活动位置。可靠进入后由 Trading 在事务外调度本地续办，页面、会话和原预览到期不撤销已生效的结束决定。

<a id="verify-entry"></a>

**验收**

- 未启动时打开预览，另一窗口先启动，旧确认拒绝并展示首启影响。进入在先，迟到首启不得写计划。两者同微秒也按实际提交次序。
- 停用且无当前估值，仍可封闭已证周期。刷新、切钥、重启或重复提交都不能恢复判断。原单后续成交仍接收，不能由结束逻辑替本人下单。

<a id="paths"></a>

## TR-32　核清旧执行与发撤先后

`inspectOriginalPaths(scope,entryKey,closureRevision)` 核全部原轮、请求、Claim、传输尝试、取消和真实经济影响，返回逐项 `originalRef,attempt,executionGeneration,handoffEvidence,closedPaths,localEffects,exposure,receiver,missing`。检查查单、撤单和本地释放的依据各自成立。

| 确认的先后或缺项 | 处理 |
| --- | --- |
| 计算未提交、纯候选 | 封闭迟到写。原正式历史保留。确证未接纳不建预占或遗留 |
| 接纳、原轮、占用、授权或消费的本地提交不明 | 在原键上等实际结果，核所有参与效果及相反结果不存在。两侧继续限制，阻止最终交接 |
| 进入先且能证全部尝试未到 H | 禁止认领及交出。沿 [`closeOriginalResponsibility`](RECOVERY.md#closure) 核真实未用量后处理，保唯一解除效果。无真实订单不编订单号 |
| H 在先或无法排除已发 | 保留原请求、原客户号、尝试和可能影响，按原身份核单。允许单号暂缺，禁止换号补发。任何执行者还能新交出便不能交接 |
| 撤中或接管中 | 分别核原单、每次取消及成交。只沿原占用处理已用、已释、剩余和未明，不补撤、不替换、不重挂 |

**H 取不可撤回的实际传输接受点。** 签名、排进可取消队列、拿到发送资格均不能证明已到。进入与最后检查到 H 的短门要连续互斥，含重连、重试或替代发送路径。不能只核数据库中的一次读取。保护门内不等待远端回包。核明进程排他、原执行者已退出或失去实际出口、每个迟到提交仍核原代次。旧锁过时、页面关闭、线程中断、日志缺失都不足以证明未发。[真实出口门槛](../../04-DEVELOPMENT.md#real-gate)未通过不得实发。

<a id="verify-paths"></a>

**验收**

让原发单、本人撤单、保护撤单和接管分别停在占用后、真实交出前后。进入先则后续没有一次新交出。H 先则原尝试继续查，不多发一次。仅丢预占提交回包不得包装成远端未知单。旧执行者能绕过保护时，即使挂单列表空也禁止释放资格。

<a id="review"></a>

## TR-33　本地核清结束条件

GET `TR/end` 的 `readEndProgress` 只读 `entryOperationId,enteredAtUs,closureRevision,state,pathEvidence,covered,missing,inFlight,affected,blockers,nextActions,receipt?`。按稳定键分页展示已进入、核清中、受阻或已交接。已结束返回原截止、报告和移交结果。页面不驱动续办，缺证不能显示为全清。

1. `resumeEnding(scope,entryOperationId)` 从已提交的 [ENDING](../../database/PORTFOLIO.md#real-cycle) 定位工作。进入成功、相关事实或限制改变、资源恢复和启动核实后，合并同周期唤醒。以原操作和活动资格排他，已结束只读回执，提交不明先[查原效果](QUERY.md#original)。确证未进入不得推定本人同意。
2. `inspectEndSafety` 有界读取本地原控制、[发撤路径](#paths)、Account 已存观察、真实订单与逐笔、费用、应用、在途和未清影响。含早期缺页、可能已发无单号、共享锁定和可新增成员的范围。列出可证范围、缺项、接收者及版本。结束流程只用本地可知数据，不发起联网请求、不申请网络额度。既有订单和成交按自身权限继续取证与接收。
3. 原执行仍可交出、本地效果不明、归属相争或没有可靠接手方，停在原状态。列实际对象、应补依据及限制。无变化时不忙等，重启按持久状态重新发现。条件具备即自动[核清单](HANDOVER.md#preview)并[交接](HANDOVER.md#confirm)，不重开实盘或代发任何交易指令。

<a id="verify-review"></a>

**验收**

确认后立即关页，分别在进入提交前后断电。只续办已证生效的原决定。旧发送者未封闭时始终受阻，证实封闭后自动推进。停用、刷新、重启和并发唤醒均不新增私有读或发撤。可独立承接的在途原单有唯一去向，未知费用按真实覆盖列示。
