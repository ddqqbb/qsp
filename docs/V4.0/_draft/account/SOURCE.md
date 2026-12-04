# Account｜原观察与可靠来源交付

> P03 J01-2 临时功能稿，DOCS_ONLY；未独立审核、未Human验收，全部工程NOT_EXECUTED。本批AC-01仅定义可靠保存及公开交付；私有读取调度、具体端点与预算、账户比较及凭据操作留J08。

## 功能目录

| 功能 | 入口 |
| --- | --- |
| [AC-01 原观察可靠保存及交付](#ac-01) | 内部 persistPage；公开 AccountSourceDeliveryApi |

依据：[SYSTEM共同顺序](../../02-SYSTEM.md#coordination)、[DATABASE原子集合](../../03-DATABASE.md#transactions)、[R10](../../05-PENDING.md#r10)、[固定V3账户核对](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[Trading事实](../trading/FACTS.md#tr-03)、[Portfolio影响](../portfolio/ECONOMICS.md#pf-02)。不新增HTTP/SSE，普通GET不执行来源获取/交付或恢复。

<a id="ac-01"></a>

## AC-01 原观察可靠保存及交付

### 1. 调用及公开合同

Account只保存实际外部观察、覆盖、来源及影响权威，不认定Trading订单或Portfolio经济。Trading消费订单/Fill/费观察；Portfolio直接消费无Fill流。Account不回调两者，不读取其私表。下列为候选公开Java接口组（逻辑签名，非实现代码），只接受REAL准确稳定账户及合法来源范围：

| 方法 | 调用者及结果 |
| --- | --- |
| readPending(DeliveryQuery) → DeliveryPage | Trading / Portfolio按各自固定目标读取已可靠保存待交；只读、有界 |
| readObservation(ObservationRef) → ObservationView | 同目标读取实际不可变原内容、覆盖及修订；不重取网络 |
| readImpact(ImpactDemand) → SourceImpactBasis | Trading / Portfolio读准确范围的来源头、未清影响及必要来源回执；最终事务可按共同顺序锁核当前值 |
| acknowledge(SourceAck) → AckReceipt | 实际目标owner于接收事务可靠完成并释放原锁后确认准确来源修订 |

内部persistPage接收原合法READ_HANDOFF/acquisitionId及实际响应或流观察。私有读材料、权限、请求预算及网络工作仍遵守原Account合同；本批不新增读取许可或实际端点。模拟拒绝调用上述真实来源能力。

### 2. 逻辑类型与身份

| 类型/字段 | 必要语义 |
| --- | --- |
| SourceScope | exchange/environment/stableAccountIdentity、sourceKind、实际asset/symbol集合或明确未知范围、能力修订；不以当前runId限外单 |
| AcquisitionKey | 准确账户及原acquisitionId；真实获取前固定；pageRangeKey为规范端点/参数/边界，不含签名、重试次数；流使用稳定epoch/原观察身份及来源可证序 |
| ObservationRef | Account自有稳定观察ID及准确sourceRevision；原获取、原响应正文或可信可读引用、原业务时间/单位、实际观察接收时间、binding/credential修订、适配版本 |
| Coverage | R必要范围、C已证明完整范围、G缺口及续接依据；均含准确来源/能力、半开时间或有证ID边界 |
| DeliveryKey | observationRef + sourceRevision + 固定目标（TRADING或PORTFOLIO）；一观察多个目标须按实际可证分量分别交付，不重复同一经济效果 |
| DeliveryItem | deliveryKey、实际原内容或可靠引用、原范围及影响；无Fill流保sourceFlowRef及有证别名；不造Fill |
| DeliveryQuery / DeliveryPage | 准确账户、目标、范围、稳定游标、limit；返回有界已存项、下一游标、实际范围；默认100、最大200为本地候选读取上限，不是来源页大小 |
| SourceImpactBasis | 准确需求、覆盖/来源/影响头、相关未清delivery及未解来源证据；不能只用READY |
| SourceAck | deliveryKey、准确接收结果身份及修订、已可靠接收范围；不含秘密、不以运输确认替经济回执 |
| AckReceipt | 原key、ACKED/ALREADY_ACKED/CONFLICT/NOT_PROVEN/RESULT_UNKNOWN、准确范围及原结果引用 |

每项原观察保持实际正文及证据可读，hash仅辅助。原获取修订不等于外部事实修订。一个来源页含多个订单/费或流时，可按实际目标/有证子范围交付，未能拆分则保其可能影响；ACK必须覆盖对应原交付完整接收，不以单个子项成功确认整页。未证账户身份隔离，不向旧运行交付。旧同UID凭据晚响应仅可保存实际历史事实，不刷新当前权限或新鲜度。

### 3. T-PAGE 有序处理

1. 门外按原获取身份准备响应、验证实际来源身份/时间/字段、计算有证覆盖增量及缺口、固定目标和可能影响范围。仅网络成功或最大游标不证明完整。空/短/满页、同时间饱和、缺中页、旧GTC按实际来源判据处理；无法证明保G，不能lastTime+1跳记录。
2. REAL短门内按SYSTEM顺序取原操作排他及实际需要的Account来源/影响资源；核原获取、来源能力、当前头和集合，变化退出重新准备。原已合法读取但随后停用的响应仍核准确账户并保实际事实，不授新读写资格。
3. 新READ COMMITTED视图核原acquisitionId及完整原结果。同键同内容返回原回执；同键异内容保存冲突/实际影响，不能覆盖；确认新的外部获取才用新acquisitionId，不将重取当新经济事实。
4. 同一T-PAGE提交原观察实际内容、可靠C增量/G及续接、固定目标pendingDelivery、来源/影响头和原获取回执。已知新事实或未解影响先可靠使依赖旧头失效；未证范围不得标完整。纯重复运输不制造业务变化，新增实际覆盖/证据仍须推进必要头。
5. 提交可靠后才允许公开读取该delivery；通知只唤醒，不作为事实。提交未知不交未知摘要、不推进完成游标；保原键及限制，按SYSTEM原排他、等待旧事务、RC视图查原结果，查无需封闭旧迟到路径。DB不可用停止新外部扫描，已在途原响应按原身份处理；不把内存通知当持久交付。

### 4. 待交与ACK

readPending按稳定原身份/游标有界读取；重复读取、崩溃及通知丢失可扫描原持久待交，无须重新访问Binance。游标只用于遍历，不表示此前全部处理；扫描不能永久跳过更早未清项。无需独立消息代理、租约平台或每来源线程。readObservation仅返回合法目标及准确修订；不存在/不可读/冲突明确表达，不能据404判无责任。

Trading可靠T-MERGE覆盖全部该delivery所需接收范围后，或Portfolio按[PF-04](../portfolio/ECONOMICS.md#pf-04)无Fill来源可靠接收/应用原流并保存自身未决影响后，释放原事务锁，再调用acknowledge。ACK核原目标、原观察修订及可靠接收回执；只结束该准确交付，不清更新修订、其他目标、G、未解归属/核清原因。旧ACK不得推进新源头为已核清。相同ACK重送返回原结果；异内容冲突；结果未知查原ACK身份。接收证明不足保pending。Account不跨owner读私表，接收回执由合法目标公开契约提供，不能由浏览器伪造。运输ACK不代表T-ECON或RECONCILED。Portfolio来源ACK须有PF-04准确可靠接收回执及完整交付范围；已可靠接收但经济未齐时自身未决影响持续，部分接收不ACK整项。T-ECON结果未知不ACK，ACK未知按原确认身份核查，不再次应用原流。

### 5. 数据及保护

复用DATABASE的外部来源/获取、可靠待交、资金流来源及核清对象；必要原获取/观察/目标修订唯一性、覆盖/缺口、影响头和回执可追溯。不强制每字段独立表；物理DDL留后续。Account影响按实际账户/asset/symbol/原责任范围，未知共享影响保守覆盖可能依赖；有证无关不冻结。源页可靠提交后旧资格即失效，不等Trading消费。已证接收且对应经济/其他依赖全部完成时，允许凭准确证据判断该项已处理，不因运输ACK延迟一概冻结；Account不自行认定经济完成。具体外部一致比较及预算沿V3原合同留J08。GET/SSE仅展示已知来源、缺口及阶段，不触发核对。

### 6. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-01-T01 · V-08/20 X-25 | P1可靠、P2失败、P3可靠及重叠回读 | C/G准确，不最大游标填洞，已存P3可交 |
| AC-01-T02 · V-08/20 | 满页同桶1001、空页/短页能力未证、旧GTC | 不跳同时间、不宣称完整，保原责任 |
| AC-01-T03 · V-08 X-27 | T-PAGE各写点失败/COMMIT未知 | 全成或无已证提交，未知查原键，不推进游标 |
| AC-01-T04 · V-05/08 | 新页先提交与T-ACCEPT/H竞争 | 旧依赖即时失效；H先保原责任 |
| AC-01-T05 · V-08 | 通知丢失、重复读取、重启 | 扫原持久待交，不重取网络或造新经济根 |
| AC-01-T06 · V-08/11 X-28 | 同页订单与无Fill流、部分子项已接收 | 准确目标及完整接收范围，不提前整页ACK |
| AC-01-T07 · V-08 | 旧ACK晚到、新修订、新目标未交 | 仅准确原交付结束，新pending/G不清 |
| AC-01-T08 · V-08/18/20 | 同UID旧Key晚响应、错UID、停用先后 | 历史归属准确，旧响应不刷新资格，错UID隔离 |
| AC-01-T09 · V-18 X-31 | 模拟/错目标/跨账户调用及普通GET | 拒真实来源越权；GET业务写0 |
| AC-01-T10 · V-08/19 | 有证无关影响、未知共享影响、ACK在途 | 按实际依赖限制；准确已处理证据可独立核，不全局READY |

本批不关闭B-02/B-04/B-05、N3、F05-N05、E05或任何原工程待验；实际端点、覆盖、预算、PG原子性、故障及源时序待证。J08仍负责完整来源取得、账户比较、权限和安全。
