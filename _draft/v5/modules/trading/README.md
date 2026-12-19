# Trading｜交易请求、执行和真实事实

[功能目录](#functions) · [页面协议](#http) · [操作及阶段](#receipt) · [调用边界](#calls) · [数据分卷](../../database/TRADING.md#ownership) · [开发与验证](#development)

从交易对窗口进入原运行。看某次操作先查原结果，看交易经过先找原请求。实际订单出现后按订单查每笔成交、费用、撤单和处理进度。**接纳请求、交给传输、交易所受理、实际成交、经济应用各有自己的证据。**

<a id="functions"></a>

## 功能目录

| 功能 | 要解决的问题 | 核对 |
| --- | --- | --- |
| [TR-01 生成自动买入委托](EXECUTION.md#buy) | 预算内固定限价和数量 | [验收](EXECUTION.md#verify-buy) |
| [TR-02 生成自动退出委托](EXECUTION.md#exit) | 逐份核利润底价或固定止损价 | [验收](EXECUTION.md#verify-exit) |
| [TR-03 预览及确认人工全量卖出](EXECUTION.md#manual) | 指定一份，一次低价提醒 | [验收](EXECUTION.md#verify-manual) |
| [TR-04 核实交易条件与冲突](EXECUTION.md#check) | 核真实来源、支付、反向单及规则 | [验收](EXECUTION.md#verify-check) |
| [TR-05 接纳并预占原请求](EXECUTION.md#accept) | 同一事务取得唯一意图和实际资源 | [验收](EXECUTION.md#verify-accept) |
| [TR-06 确定实盘客户订单号](DISPATCH.md#number) | 本表一次生成，撞号原次失败 | [验收](DISPATCH.md#verify-number) |
| [TR-07 认领一次发单或撤单](DISPATCH.md#claim) | 单独提交，原调用取得一次许可 | [验收](DISPATCH.md#verify-claim) |
| [TR-08 复核并向传输层唯一交出](DISPATCH.md#handoff) | 在不可撤回点执行最后一道检查 | [验收](DISPATCH.md#verify-handoff) |
| [TR-09 区分交出与外部结果](DISPATCH.md#outcome) | 按证据推进原责任 | [验收](DISPATCH.md#verify-outcome) |
| [TR-10 预览并确认单张撤单](CANCEL.md#manual) | 核同单剩余和本人确认边界 | [验收](CANCEL.md#verify-manual) |
| [TR-11 登记和执行唯一取消](CANCEL.md#register) | 三种来源共用同一目标排他 | [验收](CANCEL.md#verify-register) |
| [TR-12 保护已失效的自动委托](CANCEL.md#invalid) | 核更正影响及原授权 | [验收](CANCEL.md#verify-invalid) |
| [TR-13 执行止损接管撤单](CANCEL.md#takeover) | 先核替换，再撤原单和等待重判 | [验收](CANCEL.md#verify-takeover) |
| [TR-14 归属订单与合并状态](FACTS.md#orders) | 核实际身份、别名、累计和终态 | [验收](FACTS.md#verify-orders) |
| [TR-15 归并逐笔成交及更正](FACTS.md#fills) | 按成交根判同、补齐或保留冲突 | [验收](FACTS.md#verify-fills) |
| [TR-16 认列费用与补齐估值](FACTS.md#fees) | 按原费项和历史秒估值 | [验收](FACTS.md#verify-fees) |
| [TR-17 接收原来源并确认分量](FACTS.md#merge) | 按真实交付和原范围回查 | [验收](FACTS.md#verify-merge) |
| [TR-18 交付经济影响并核实应用](FACTS.md#delivery) | 先保护再按版本核各项实际效果 | [验收](FACTS.md#verify-delivery) |
| [TR-19 接续新份额与原绑定](FACTS.md#binding) | 按实际到账份额核初始管理 | [验收](FACTS.md#verify-binding) |
| [TR-20 查原请求和本人操作](QUERY.md#requests) | 分开核本地接纳、发送和外部结果 | [验收](QUERY.md#verify-requests) |
| [TR-21 查看订单与取消进度](QUERY.md#orders) | 按原单展示累计、在途及限制 | [验收](QUERY.md#verify-orders) |
| [TR-22 查看成交、费用与应用](QUERY.md#fills) | 从逐笔追溯原费项和更正 | [验收](QUERY.md#verify-fills) |
| [TR-23 核查未明发撤与订单](RECOVERY.md#unknown) | 以原身份求证，禁止未知重发 | [验收](RECOVERY.md#verify-unknown) |
| [TR-24 接续旧责任与封闭执行](RECOVERY.md#closure) | 逐项判断保护、释放和移交 | [验收](RECOVERY.md#verify-closure) |
| [TR-25 查看灾后交易保护](RECOVERY.md#disaster) | 定位原原因及影响范围 | [验收](RECOVERY.md#verify-disaster) |
| [TR-26 确认解除指定灾后保护](RECOVERY.md#release) | 一次核清一项，保留其他限制 | [验收](RECOVERY.md#verify-release) |

<a id="http"></a>

## 页面协议

按[会话与权限](../../02-SYSTEM.md#access)、[固定路由](../../02-SYSTEM.md#http)和[资源限制](../../02-SYSTEM.md#resources)处理。只开放正文列明的方法。无页面通用下单、代签、外部查询、补发、改价、批撤或手工登记交易所结果入口。

| 简写 | 前缀和定位 |
| --- | --- |
| `T` | `/api/trading/runs/{purpose}/{businessRunId}`。REAL 与 SHADOW 各用原周期，BACKTEST 用子运行。GET 另带查询参数 `symbol`，POST 体必带 `symbol,scope={purpose,businessRunId}`。核原运行固定交易对及本人资格 |
| `D` | `/api/trading/disaster-protection`。按独立保护和原操作定位，不接受客户端自选账户或活动周期来缩小影响。只适用实盘安全责任 |

`runs / disaster-protection / orders / requests / operations / manual-exit / cancel / fills / preview / release-preview / release` 等固定段先匹配，再解析类型。内部路径 ID 为单段规范 UUID，`orderRef,fillRef` 为本地不透明引用。禁止直接传客户号、外部订单号或裸成交号代替。非法编码、重复段、越域、不明对象不投其他入口。运行清理后不能转到新周期。

- **读。** GET、HEAD、订阅和预览只用已有本地证据。跨模块组合用同一短只读 REPEATABLE READ，内存另核版本和时点。多次读取不假定同一截面。列表 `Page<T>` 可传 `cursor?,limit?`，1 至 100，默认 100。区间 `[fromUs,toUs)`。稳定游标绑定域、筛选、排序、末键和实际读取修订，变化致失效返回 409 后重读。
- **字段。** `?` 表示按条件可省，未允许不传空。ID、引用、枚举、UTC Unix 微秒、整数、修订、原币数量和价格用字符串，开关布尔，精确值遵守[无损表示](../../03-DATABASE.md#values)。视图给 `readAtUs,revision,coverage,missing[],reasons[]`，运行视图给 `symbol,scope`。覆盖 COMPLETE、PARTIAL 或 UNKNOWN。缺证、实际零与不适用分列。
- **写。** POST 必须本人有效会话、精确 Origin、JSON、CSRF 和当前权限，预览也须核。本人交易只用于已启动且未进入结束、确有授权的 REAL 或 SHADOW。BACKTEST 只读结果。预览无外查、占位、确认消费及资金效果。确认提交后才为具体动作准备真实证据。票据与权限不跨目标、窗口身份、运行或用途借用。
- **确认。** 命令带 `operationId,target={action,objectRef},payload,expectedRevision,previewRef,confirmation={accepted:true,basisRef}`，`basisRef=previewRef`。各动作另列字段。本人确认绑定预览所示对象、范围、时限、内容、修订和实际风险。拒绝未知字段、批量、带入权限事实及客户端指定来源。修改实质条件须重看，只有正文明确的同一目标变化可沿用。
- **响应。** 已证成功或无变化 200，待处理或待核 202，参数错误 400，会话或权限 401/403，当前不可取 404，原内容、版本或范围冲突 409，业务不适用 422，限额或服务不可用 429/503。用 `Error` 返回稳定原因及真实等待边界，有可靠原操作时附 `outcome`，不能把 HTTP 失败伪装成已保存拒绝。

<a id="receipt"></a>

## 原操作与业务阶段

按[共同五态](../../02-SYSTEM.md#operation)返回 `OperationView`。`APPLIED / NO_CHANGE / REJECTED` 已知，`PENDING / RESULT_UNKNOWN` 未有最终结论。`data={action,appliedParts[],pendingParts[],observedAt,originalRevision?,requestId?,cancelOperationId?,protectionId?,currentRestrictions[]}` 与各动作专有项分列。`status` 仅描述本人原命令约定的效果。人工单本地已接纳、撤单责任已登记都要显示随后实际进展，不能用一项已成推论对外已成。解除保护需核实际解除效果。

1. 先认证及核访问域、格式和原身份，查同域原操作、原业务来源和规范内容。同键同内容返回原效果并标当前变化，无需再消耗确认。内容含原目标、量价、确认依据、接受项及预期修订。同键不同内容冲突。不同键也不得重复利用同一确认或候选。
2. 仅新动作检查当前业务资格、确认及原资源。在保护中复核后以[原操作](../../database/TRADING.md#operation)记录实际效果。失败时展示哪一项未办和对旧责任的影响。过期重新预览不得把结果未明的原单当作已封闭。
3. 丢响应按 [T 原操作](QUERY.md#requests) 或 [D 原操作](RECOVERY.md#disaster) 查询。权限丢失先恢复合法访问，不能凭 404、超时或页面当前值换身份重做。旧历史已清且无可核原据时明示不可核。

<a id="calls"></a>

## 组织与交付

| Trading 做什么 | 调用与约束 |
| --- | --- |
| 核交易对象 | 向 [Strategy](../strategy/ROUND.md#candidates) 取原建议、方向及控制历史，向 [Portfolio](../portfolio/DECISION-INPUT.md#recheck) 取资源、份额和保护。Trading 不解释信号树、不写成本表 |
| 核实盘资格 | 用 [Market](../market/PRICE.md#api) 的规则与价格、[Account](../account/SOURCE.md#execution) 的当前真实依据。激活和换钥时 `prepareBindingImpact` 汇合原账户、待启动和未结束周期、可能已发、订单与独立遗留的真实成员和修订，按[原确认](../account/README.md#functions)复核。Account 不接纳订单、不核资金归属 |
| 组织原子动作 | 实盘按[顺序](../../03-DATABASE.md#locks)先核全部早序保护，同库各方只写自己的对象。实盘[整笔锁](../portfolio/POSITION.md#lock)按其入口组织，自动请求接纳、交易归并和经济交付分别按实际责任组织 |
| 虚拟运行 | 只暴露受限模拟方法。Shadow、Backtest 在自己的合法时钟和原序调用。虚拟订单和费用用固定模型，不碰 Account、实盘门、真实编号、实盘签名、实有资金和真实遗留。无账户也应能完成模拟 |
| 生命周期 | 接收准确运行资格、执行代次与截止。封闭和交接核[原责任](RECOVERY.md#closure)。独立遗留不借用活动运行的接口、控制、授权或资金 |

<a id="development"></a>

## 开发与验证

按[完整功能](../../04-DEVELOPMENT.md#split)开发。前端可先用本地样例覆盖无订单号、部分成交待费、旧响应、撤中再成和待核。后端先固定原身份、只读合同和纯计算，接纳与交出分开验证，事实归并和经济影响按同一组来源联调。不可只测正常响应或以页面样例代替实际约束。

核[联合场景](../../04-DEVELOPMENT.md#cases)、断电、跨进程排他、额度争用、时钟误差和真实传输行为。采用无真实发送能力的验证替身时明确覆盖边界。[实盘启用](../../04-DEVELOPMENT.md#real-gate)另需完整证据和本人授权。
