# Trading｜自动核实清单与独立交接

[功能目录](README.md#functions) · [自动核实交接清单](#preview) · [确定独立订单与真实接手方](#orders) · [自动完成结束交接](#confirm)

[结束授权](ENDING.md#entry) · [资产去向](../portfolio/LIFECYCLE.md#transfer) · [截止成绩](../portfolio/RESULTS.md#freeze) · [后到事实](LATE-FACTS.md#route)

<a id="preview"></a>

## TR-34　自动核实交接清单

`prepareEndHandover(scope,entryOperationId,closureRevision)` 由 [Trading 续办](ENDING.md#review)调用。按已生效的原授权和一致截面核[旧执行](ENDING.md#paths)、策略封闭、仍须保留的旧锁、管理与历史，向 Portfolio 取 `prepareRealEndHandover`。准备阶段不取外部资料、不占责任号或写截止。

**清单覆盖整个周期。** `FinalBasis={entryOperationId,closureRevision,asOfUs,resultEstimate,released,orders,shares,components,pending,unknown,blockers,versions,coverage}`。逐项给原根、原请求、真实单号及原关联依据、买入和单份身份、数量单位、已用、未用、真实锁定、费用、交集、未知影响、去向及成立依据。订单和份额分别计数。分批准备须验证集合覆盖和版本，不能只看首屏、总数或合计。

| 当前依据 | 自动处理条件 |
| --- | --- |
| 进入可靠、旧出口封闭、在途有接收方、成员完整、影响及去向明确 | 进入同一截止的最终本地事务 |
| 有在挂、已交出未获交易所号、缺余额、缺成交费用或缺价 | 每项能定位、保护、接收和继续核实，可带具体未清影响交接，在报告中标成绩缺项。单纯历史估值缺失不制造资金责任 |
| 新交出仍可能发生、本地事务不清、交集矛盾、归属或保护不可证、时钟无据、资源超限 | 禁止执行，给实际待核键、应核范围及原因。不得省略成员、先转部分或由本人声明接受来解除 |

锁后核原键、集合及逐项内容。成员、已应用量、尾量资格、接手方或缺口改变，退回重新准备并自动再核。价格须按实际截止重新判断有效性。仅估值失效时按缺项生成报告，不改用旧价。

<a id="verify-preview"></a>

**验收**

同为 500 USDT 占用，撤去甲换成乙须重取清单。合格价从 160 到 161 可按截止 161 核，最坏年龄达 3 秒则列估值缺项。已发无单号而有确证接手方可交接，原预占提交未知须等待。

<a id="orders"></a>

## TR-35　确定独立订单与真实接手方

`planLegacyOrders(scope,originalPaths,orderFacts,appliedParts,exposures)` 依原请求、可证真实单和分量逐一归并，给出 `requestRef?,orderKey?,associationEvidence,attempts,cancelRefs,fillRoots,feeParts,deliveries,applicationRefs,reservationRef?,shareRefs,receiver,requiredEvidence`。原请求存在必引，单号待补不换身份。仅能证明本来无请求、确有受管实单、合法接手与独立原条款时可缺请求，须有准确真实单，不能补造请求或预占。涉及资产另核真实净量与分配。核正反关联和每个落点，保留原操作目标。另列不需订单的未清经济分量。用[独立订单责任](../../database/TRADING.md#legacy-order)定位当前处理方，原周期仅为不可变来源值。

| 截止对象 | 去向与验算 |
| --- | --- |
| 已接纳的原单可能交出、在挂、部分成交或有在途取消 | 每原单至多一项现行责任。原客户号、交出证据和全部取消沿原请求保留。补得外部号只扩同一身份，不复制请求、发号或发撤资格 |
| 无挂单仍有原币 | 按[原买入和份额](../portfolio/LEGACY.md#assets)逐份交接，不额外建单。卖单占用仍在对应份内，费用按各自原币跟踪 |
| 未清买单还无到账 | 订单接手，沿原未清 USDT、已用和后续到账去向保护。预计数量不当资产，无量无资产责任不建空资产 |
| 终态仍有实费、消费、归属或待交缺口 | 订单仍需办理才保订单。实际未清分量必须有接收人，单纯缺估值不虚增订单。外单只留必要影响 |
| 未接纳候选、确证未交且全清、全无余责 | 不制造待办，原历史按本人保留范围读取 |

对每一原占用核 `原量 = 已消费 + 已解除 + 剩余`，另列额外负担。只变当前承担者，不复制预占。持仓、预占、锁定和未反映负担按实际分量取有证并集，无证保未知和限制，禁止按预算、成交比例猜数。公共 BNB 不按单硬占。已有部分消费仍沿原根和真实分量，不带走旧策略、整本成本或净值。保存当前处置权、原授权及实际存储归属，三者可不同。

`reserveLegacyKeys` 在原保护下核有行和空位、真实单号、原请求和唯一约束，确定稳定键和当次责任版本。两原请求抢同一外部单、同一成交根指向不同单或同一分量接手相斥，停在结束中并限制所涉范围。后补单号、并发核清与新归并共用同一排他，不能先删除旧单再重建。

<a id="verify-orders"></a>

**验收**

同一买入两份 0.03、0.02，各自卖单仍占 0.01。交两份、两单，受管合计 0.05。一个原单两次取消不重复计单。仅旧买单待到账，在原历史已删后仍能沿同一原请求定位，补得交易所号不增一单。

<a id="confirm"></a>

## TR-36　自动完成结束交接

`finishEnding(scope,entryOperationId,FinalBasis)` 仅由本地续办调用。沿原 `REAL_LIFECYCLE` 域的 `ENTER_END` 和原周期完成同一个结束决定。预先备齐有界输入，不在门内取外部资料。按[共同锁序](../../03-DATABASE.md#locks)同一连接办理，任何等待后新读。

| 次序 | 同一次事务内的检查与写入 |
| --- | --- |
| 1 | 共同门和原操作先核已有效果、原授权、实际来源、`REAL_ACTIVE` 持有者及修订及进入键，已有结束回执只读返回，未明不重做。`lockRealCycleScope` 核活动头仍为原结束中，`lockRealLifecycleControl` 核控制、计划和原轮已封闭 |
| 2 | Account 核证据、覆盖、在途和新影响。Trading 锁原请求、Claim、每次取消、真实订单关联、事实、待交及影响，核原出口永久封闭和在途接收方。按上节预定独立键，不先发布 |
| 3 | `lockRealCycleCapital` 保护公共、原周期和独立资产、资金、保护、应用及未清。按全局末端顺序取实际份额、分配、应用和流等，复核全部成员、版本和限额。缺早序键退回重取 |
| 4 | 在保护连续时取唯一可靠 UTC `endedAtUs`，核实际分量、原锁、尾量及截止估值。`finalizeRealRuntimeEnd` 同时终止旧判断、管理、追踪、止损与未完绑定，保存必要历史 |
| 5 | `commitRealEnd` 按已核前态先处理合格尾量，再冻结成绩并生成最终报告，再转属，保存实际交还、资产及应用承担、未清范围、`ENDED`、资格释放及 Portfolio 参与效果 |
| 6 | `persistLegacyHandover` 仅用已锁键和真实转属结果写订单、接手版本及交付关系。双向复核清单、各分量唯一承担和接收能力，在原操作下保存各方效果及唯一结束回执，统一提交并可靠发布保护 |

结束回执含 `endedAtUs,snapshotRef,released[],orderRefs,shareRefs,unresolved[],admissionRevision,appliedParts,pendingParts`。交接已成立与遗留已清分别说明。释放无用行情、日志和运行需求，保留其他消费者。不自动清历史。同币新建重新授权和首次启动，旧挂单按实际共享资金、反向冲突及风险参与各次核验，不一律封死新建。

<a id="verify-confirm"></a>

**验收**

末项费用去向或订单写入失败，全退回原结束中，原资格、资产、订单仍在，无报告、无迁属或新增独立待办。确证回滚后沿原授权续办。提交丢回包，按原键核同一截止、原控制、资产、订单、资格及结果，禁止另取截止。新周期抢同币资格只能见完整成功后的新修订。交接后到达的原单回包不进新周期。
