# Trading｜原请求、真实执行与事实交付

> **V3-TRADING · DRAFT / HUMAN_REVIEW_PENDING**
> 产品语义为 `PRODUCT_CONFIRMED`；真实出口、数据库与交易所适配均为 `IMPLEMENTATION_UNVERIFIED`，准确账户能力为 `ACCOUNT_UNVERIFIED`。B-01/B-04的技术及工程验证责任见 VERIFICATION。

## 1. 概览

Trading 把有效 Strategy 候选或本人确认变成一个稳定原意图，与 Portfolio 同事务预占，再以唯一真实出口尝试发送；响应、私有流、REST 和 Account 回补均归并到同一订单、Fill 和费用事实，并可靠交给 Portfolio。Trading 不维护第二经济账、不重算 Strategy H、不直接读取 Account 私有仓储。

无Fill外部资金流走 Account→Portfolio 的公开交付，Trading 不建立通用资金流协调接口。订单经济来源与资源资格的共同核验顺序只在[经济合同](../contracts/ORDER-ECONOMICS.md#resource-order)定义，本文 N1 各边界均遵守。

[ORDER-ECONOMICS](../contracts/ORDER-ECONOMICS.md)唯一规定费用、现金与经济成本、P/H、经济应用和 logicalBuy 容量；[ACCOUNT-RECONCILIATION](../contracts/ACCOUNT-RECONCILIATION.md)唯一规定账户覆盖及核清；[MARKET-DATA](../contracts/MARKET-DATA.md)规定价格证据；[SIMULATION](../contracts/SIMULATION.md)规定模拟执行。本文唯一规定 N1 真实发送和真实取消。全局运行、隔离和安全见 [SYSTEM](../SYSTEM.md)。

用户查看时分别展示候选、已接纳、已预占、可能已发、交易所受理、成交余量、费用完整性、经济应用和账户核清。它们不是一个 `SUCCESS`。关闭页面不撤销原单；普通自动订单无需逐张审批。

## 2. 业务流程与身份

所有事实固定 `scope=(purpose,businessRunId)`；REAL 另固定交易所、环境、准确账户及 symbol。原 scope 不因进程重启或换 Key 重建。外部 ID 无损保存为字符串。下表的 clientOrderId、DispatchClaim、交易所身份及§3发送机制仅用于 REAL；模拟原请求和观察身份按 SIMULATION，不生成真实 Claim/Permit，也不进行真实账户核清。

| 对象 | 稳定身份与含义 |
| --- | --- |
| Intent | 来源恰为一个 Candidate 或本人操作；`(scope,candidateId)`、`(scope,manualOperationId)`各自唯一，关联原 logicalBuy/份额/预算/快照及确认摘要 |
| OriginalRequest | 每 intent 一个原 request，固定 clientOrderId、账户、LIMIT/IOC 或 GTC、价格、数量、payloadHash、reservation 和依据修订；同账户环境 clientOrderId 终身不复用 |
| DispatchClaim | 每 request/cancel 原键最多一份，绑定原执行调用、session、nonce、固定内容及依据；不得删除、续租、转移或重领 |
| ExchangeOrder | 以交易所/环境/账户/symbol/orderId 定位；保留原 clientId、别名、外部状态和明细覆盖。外部终态不等于 Fill/fee 完整 |
| Fill / fee | Fill 复合键包含交易所、环境、账户、symbol、tradeId；逐项费用绑定原根与来源修订；同键异内容为冲突，不能最后写入覆盖 |
| CancelOperation | 原 cancelOperationId、准确单张订单、授权、条件及预览修订；取消结果与订单是否仍成交分别记录 |
| EconomicDelivery | 原 fillRoot/sourceRevision、目标内容、Portfolio 回执；与对应事实同事务保存，启动及周期能发现未完成项 |

发送知识仅表达 `NOT_HANDED_OFF_PROVEN / MAY_HAVE_BEEN_SENT / ACCEPTED_PROVEN / NOT_ACCEPTED_PROVEN`。Claim 不是发送证据；重启缺少发送日志也不是未发证明。可证外部人工成交允许没有 QSP request/reservation，但必须有真实身份及有证归属，不得通过改标外部来源绕过疑似 QSP 未知请求。

### 2.1 三类订单

| 类型 | 准入、参数与后续责任 |
| --- | --- |
| AUTO_BUY | LIMIT IOC；核足额固定名义B、可周转本金、logicalBuy容量、启用机会及共同保护。当前有证最优ask作上界、价格向下tick对齐、数量按原B向下step对齐，核全部symbol/account filters及正常BTC买费/BNB支付依据；不另设常规额外USDT买费预占、不因普通费缩B。模型外收费按经济合同§3.0待核保护。零/部分成交均为原结果，B1000仅花200不补挂800、不追价。 |
| AUTO_EXIT | LIMIT GTC；固定一个合格完整share的Q、完整剩余economicCost C、原B及sellSnapshot，取其全部合法可卖量，以经济合同完整成本覆盖P及Strategy当前保护求有证最低价，向上tick对齐并与有效bid取较高者，重核动态filters。step尾量保原数量/成本，不虚构回款；不得缩退出量/按比例降C或门槛，不主动拆单/挑成本。实际partial按Fill结转且冻结H，可靠结束后才按剩余完整share再判断。GTC无任意本地到期，普通行情/信号变化、切版、重启不自动撤改。 |
| MANUAL_EXIT | 本人指定 LIMIT GTC，可部分或全部卖出、允许亏损，免 Strategy 盈利门槛；仍核实际可卖量、外部占用、费用、filters、准确账户和客观禁写。预览不占用，输入不随行情刷新覆盖；确认前提变化须重新预览确认。 |

不提供 MARKET、FOK、cancelReplace、自定义自动卖出信号或自动补单。每份额最多一项未结自动退出，预占、已交接、活动及未知都计入；独立份额只有不重叠可证才可各自退出。反向活动单先核冲突；有证支持时显式使用 `EXPIRE_TAKER`，不依赖默认 STP。能力未证或归属不明不得假设专属子账户消除冲突；STP 阻止数量不记 Fill，原 taker 设置不保证 GTC 日后作为 maker 的全部行为。

### 2.2 人工卖出与准确单张取消

人工卖出低于可信最新成交参考达到约 5% 时提醒；5% 是尚未校准的工程初值。若**仅该低价提醒参考不可用**，明确展示无法核实偏离，取得本次本人专门风险确认后可继续（TR-A05=B）。必需执行报价、数量、费用支付、filters、账户、禁写或预览修订缺证仍拒绝；不保存永久“忽略风险”开关，不放宽自动卖出。

人工优先仅能有证终结未交接的冲突自动意图，再移交可用数量；已有 Claim 而不能证明未 H 时先查。撤有效自动单须本人准确单张确认；撤中成交后按新余量重新预览、再次确认人工卖出。已有人工或外部单不被自动撤改，卖出现仓不顺带取消原买单。

删除独立紧急批量撤单 UI/API（TR-A01=B）。单张取消仍有自己的原操作、授权、预览、一次 Claim/发送及回执。取消不要求新的 Strategy Candidate、买入预算、信号或新单报价，但必须有准确目标、当前取消权限、适用条件且无客观禁写。取消成功、失败或未知都继续接纳真实成交；未知不释放原占用、不挂替代单、不自动重试。新的取消须先查清前次责任及当前授权。已发生历史取消及防重身份长期保留。

## 3. N1：唯一真实出口

N1 限定同机、单体、一个活动 REAL 范围，保证 QSP 每个原请求至多进入一次外发尝试及本地控制与发送的确定先后，不保证交易所 exactly-once、不保证受理，也不保证 STOP 后旧单不再成交。

四层防线必须同时成立：

1. **终生 OS 排他**：启用私有写适配器前独占固定数据目录 `real-egress.lock`。固定路径/inode、长期 channel，不 unlink、替换、手工释放或放网络文件系统；所有启动入口争同一锁，不随仓库/端口/Key 改变。旧 JVM 暂停、心跳丢失或 DB 断连不转移锁。拿不到锁只能诊断/只读；异常接替须证明旧进程退出，线程 interrupt/Future.cancel 不算。
2. **公平本地门**：`REAL_WRITE_INTERLOCK` 只作短互斥。影响真实发送的控制、接纳、账户、事实、经济、风险和 Market 当前性修订均在此门下发布；网络、文件 I/O、分页、大计算在门外。门不保存业务许可，不产生全局 READY，模拟状态不占此门。
3. **持久唯一 Claim**：原 request/cancel Claim 仅一次插入。原调用只有明确得知该次 COMMIT 成功才能继续；提交未知、重启或查询发现 Claim 都不授发送资格。
4. **一次调用资格**：仅该原调用生成不可序列化、不可重建的 `OneShotPermit`，绑定原 request/hash/session/nonce；适配器唯一私有写入口 CAS 消耗。禁止其他 HTTP/WS 写旁路，取消同样受控。关闭并验证客户端/代理重试、redirect、auth replay、连接失败重送；恢复不重新签名。

### 3.1 接纳到发送 H

| 边界 | 原子责任与结果 |
| --- | --- |
| Candidate | Strategy 原正式轮已经一次最终短事务完整提交；未接纳时可过期或失效，不构成订单。 |
| T-ACCEPT | 收齐原操作及所需模块锁，在本地短事务核候选/本人确认、当前事实与足额资源，原 intent/request、Portfolio 预算或份额及容量 reservation、操作回执全成或全败。相同原键返回同一结果；ACK 未知不建第二身份。 |
| T-CLAIM | 原正常执行路径持门重核接纳完整、原 Candidate 时效、确认、账户、预占、费用、价格和 filters，插入唯一 Claim 并 COMMIT；DB 写锁释放而本地门仍持有。只有明确成功原调用生成 Permit。 |
| 发送 H | 同一调用直接进入适配器、消费 Permit，再核最终当前性、已发布相关修订、时钟及来源预算。最后判定通过并接纳固定 payload 进入一次不可撤回路径的瞬间是 H。不得把预检查布尔值排入异步任务当许可。 |
| H 之后 | 释放本地门，一次传输有界等待；网络 write、交易所受理和本地持久化分别发生，不能宣称跨系统原子。此时暂停、DNS 失败、超时或响应丢失均保留可能已发责任。 |
| T-RECEIPT | 统一事实入口可靠保存原结果及待交关系；HTTP 受理不等于 Portfolio 应用或 Account 核清。保存失败/未知只查原身份，不再次发送。 |

原 price/quantity 固定后不在最终检查中偷偷改写；不再符合当前条件则原尝试结束或待核，不换 ID 改价发送。实时 Candidate 期限由 Strategy 原轮控制与下一计划时点决定，不另加统一 TTL；已可靠接纳仍保留原责任，已有有效委托不因 Candidate 后来过期而失效。恢复看到已接纳但尚无 Claim 的原请求也不自动补发，先封住迟到路径并核原身份。

若 STOP、凭据停用、风险/报价失效、资金减少或锁定先取得门并可靠生效，后到旧发送必须重核失败；若 H 在先，后续控制只能阻未来 H，不能收回准确旧请求。控制等待门时不得报“已生效”。旧 worker 持门暂停不得按超时夺锁；需要强制封闭时确认整个旧 JVM 退出，接替者仍不重领旧 Claim。H 后实际网络稍后到达可能超出原报价/期限，不能用 epoch 虚构交易所时刻原子保证。

### 3.2 未知结果与恢复

COMMIT 未知先限制依赖范围，毁弃/不创建 Permit；按原幂等根取得与原写相同排他锁、等待旧事务结束，再以新 READ COMMITTED 查询完整结果。普通 SELECT 查无、旧快照、锁超时、404 或日志缺失均不能证明未提交。仅封闭全部迟到调用并有证未交接才可终结本地未发责任及释放确定未用部分。

发送 H 后，HTTP 5xx、超时、`-1006/-1007`、一次 `-2013`、openOrders 空或查询预算耗尽都不证永未受理。只有原响应和已核适配语义确证未受理才能记录明确拒绝；后来收到权限错误不能倒推先前未发。取消限制失败/`-2011`也不证原订单未成交。原未知可长期存在，不能“查 N 次即失败”。

## 4. STOP、模式与程序重启

四用户模式由 [STRATEGY](STRATEGY.md)主定义；动作许可由每次准确来源和当前保护合取。删除独立手工“禁所有新单”和“禁所有交易所写入”开关及专门恢复原因（TR-E01=B、TR-E02=B），保留本人停买、份额锁、NAV 风险、账户隔离、数据缺证和灾后只读。

STOP 停止所有新自动买卖，事实、费用、经济应用及核清继续。仅对 QSP 自动管理、当前可靠证明零成交且 `cancelRestrictions=ONLY_NEW` 有证适用的有效单，执行原 STOP 的准确单张条件撤核（TR-A02=A）。本地 NEW 标签不足；提交时已部分成交而限制失败，不能降为无条件撤，保留原余量责任。人工明确撤部分成交单另走本人单张确认。隔离/灾后禁写时 STOP 也不得撤单。

**普通全程序重启不新增自动撤单**（TR-A03=B）。若此前 STOP 已生效且其合法单张收尾未完成，可在原授权和当前条件下接续该收尾；已发取消 Claim 不重领。原 GTC、部分成交、未知请求、份额、预占和快照不重置。

全重启保持原模式，另设新 Strategy 自动判断/交易待本人恢复限制（TR-A04=A）；Market 重连、余额读取或凭据自动解密不解除。本人尚未恢复自动动作时，有证人工卖出和单张取消可逐对象独立核验；客观账户隔离、身份不明、灾后禁写仍使发/撤均为零。

| 当前限制 | 新自动买/卖 | 合法人工卖/单张取消 | 事实与本地经济 |
| --- | --- | --- | --- |
| 普通停买/本金不足 | 新买受限；自动卖核自身条件 | 各核自身条件 | 继续 |
| 暂停/停止或重启待自动恢复 | 新自动动作受限 | 按原模式及本次对象证据独立核验；STOP 仅上述条件收尾 | 继续 |
| logicalBuy 人工锁 | 其范围新自动动作受限，锁承接后续到账份额 | 合法人工可核，旧单不自动消失 | 继续 |
| 账户隔离/灾后/出口不可信 | 均拒 | 发单与撤单均拒 | 可证读存与应用继续 |
| 局部行情/费用缺证 | 只限实际依赖范围 | 必需依据齐全才可；取消不需新单价格 | 可证分量继续 |

原买入快照永久固定；每份额当前卖出快照唯一，每真实卖单固定一个。卖出 T-ACCEPT 占用和 logicalBuy 人工锁期间暂停该范围新行情推进 Strategy H；实际成交、费用修订和 NAV 继续。卖单可靠结束、真实余量与 basis 可证后按共同经济合同完成一次必要转换，不能自动清零、补停机高点或追改旧单。锁中合格份额可受控切卖出快照而不解锁。

## 5. Fill、逐项费用与可靠交付

所有订单/成交/费用来源进入唯一 `mergeExecutionFacts`。同复合身份同经济内容复用；来源冲突留原值及双方证据，有证更正才推进 factRevision。receivedAt 不参与经济等价；原退出 A 的迟到成交永远关联 A，不挂到当前退出 B。累计量/均价不用于捏造 Fill。

经济先后来自可信业务时刻、来源顺序和原分配证据；同 timestamp 不能证顺序时仅保护依赖顺序分量，不用到达/分页/随机 ID 决定。`firstFillAt` 是可证最早真实业务成交，logicalBuy 只计一次；发现更早 Fill 可修当前统计/机会事实，不改旧正式轮。

每个费项保存原根、`feeItemKey/asset/amount/feeKind/sourceRef/sourceRevision/completeness`；总 commission 与分解项不重复相加。UNKNOWN/PARTIAL/KNOWN/CONFLICT 分开，零费也需完整来源。BTC、USDT、BNB 实际费均照来源保存；预计费率不冒充实际费用。同一订单不同 Fill 可用不同费资产。BNB 不足时有证普通费用与保护合格仍可交易，不自动购买 BNB；费率/费资产未知不能猜折扣或零费。

正常收费模型由经济合同§3.0唯一规定。实际返回模型外fee资产或异常数量时仍保原Fill/commission证据及可靠资产分量，标准确来源不一致并限制受影响新动作；不将它改写成正常额外USDT预算规则，也不为配平拒收或伪造费用。

Trading 只交真实资产向量及原关联，Market 提供相应用途历史估值，Portfolio 按 [ORDER-ECONOMICS](../contracts/ORDER-ECONOMICS.md)应用双成本、现金分类、净收益和原根差额。B01-H01=A 的现金盈利和完整交易净收益口径不能混同，BNB 历史估值不产生虚假 USDT 扣款。

T-MERGE 同事务保存事实、原 observation 接纳回执、经济待交及自身影响头，之后才 ACK Account；T-ECON 由 Portfolio 原根应用；T-ACK 可独立补回。准确修订交接不出现两方均无pending的窗口，旧ACK不清新修订。丢回执按原 application/源修订及可靠结果查回，不能重建 Fill。启动/周期扫描持久 pending，内存通知只唤醒；Account已存即使旧资金/容量资格失效，不等异步应用。实际序和失败处理见经济合同§3.2。迟到真实事实、意外超预占仍接纳；3/2不倒推撤销原L3或在其H前再索一格容量，其他自身保护仍须刷新核验。

每次上述归并还须在同一事务调用 Portfolio 公开入口登记其自有原根/准确修订的待应用影响；登记不成则归并事务不成。该登记包含直接响应/私有流，防止独立 Portfolio 流/NAV工作漏过 Trading 已知未应用的费用；没有反向 Portfolio→Trading 依赖，物理表与接口实现留给 V4。

## 6. 交互与验收

保留候选接纳、人工预览/确认、准确单张取消、模式控制、原请求有界核查及原结果只读查询。命令携原 operation、规范 payloadHash、expected revisions 和准确确认摘要；同键同内容回原结果、异内容拒绝、陈旧须重预览、结果未知查原键。GET/SSE 不查交易所、不恢复、不发撤单。原请求核查只请求 Account 有界读取，可补记已发生事实，不赋予新写许可。

下列均为 `NOT_EXECUTED`，整体验证去向见 [VERIFICATION](../VERIFICATION.md)：

- 双 JVM、旧 JVM 暂停、H 前后暂停、Claim COMMIT 未知和客户端/代理重送故障：每原请求至多一次尝试，恢复新增发送为零。
- 同 Candidate 并发 T-ACCEPT、买 1000 与减本金 500 竞争：原身份/预占/容量唯一、没有半事务；控制先则旧 H 拒绝。
- STOP 中 NEW 转部分成交：ONLY_NEW 失败不降级；普通重启不新增撤单，旧 STOP 仅接续原责任。
- 重启待本人自动恢复仍允许已核人工；隔离下人工和 STOP 发/撤均为零。仅缺低价提醒参考可本次确认，其他必要依据缺证不得放行。
- Fill/fee 迟到、更正、ACK 丢失、Account 已存未交、旧 logicalBuy 关闭后迟到 BTC：真实事实不丢、重复经济零增量、旧容量依据不能放行新买。
- 0.01 BTC 原卖占用、人工预览 0.008、撤中成交 0.004：余 0.006，旧预览拒绝并重确认；部分退出 H 转换仅在可靠边界一次完成。

真实 PostgreSQL/多进程/受控传输故障、STP/ONLY_NEW/费用和账户能力须未来独立验证；文档完整不关闭 B-01/B-04，也不授权真实试单或撤单。
