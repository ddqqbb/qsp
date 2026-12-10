# Market / SOURCE — 行情来源、实际需求与获取控制

> P02 正式迁移稿（M04 收口） · 独立审核 PASS_WITH_NOTES（见 [WORKFLOW](../../06-WORKFLOW.md#p02-review-closeout)），待 Human 验收，未开发。原规则素材：`201a8e8773e10e83506f9b994025412e6e71b888`；收口基线：`3936b4a2e114d1ae2c84932251664516e6533574`。见 [Market README](README.md)。 P04适用接口及联合增补已正式合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；原P02/P03批准基线保持。

<a id="functions"></a>
## 功能目录

REST 路径前缀：`/api/market/{symbol}`。

| 功能 | Method / 实现入口 |
| --- | --- |
| [MK-07 查询行情状态](#mk-07) | GET `/status` |
| [MK-08 来源暂停及恢复](#mk-08) | POST `/sources/{sourceKey}/control` |
| [MK-09 查询原来源控制结果](#mk-09) | GET `/sources/{sourceKey}/operations/{operationId}` |
| [MK-10 实际需求建立、共享及释放](#mk-10) | MarketInputApi.register / release |
| [MK-11 有限历史准备及工作管理](#mk-11) | MarketInputApi.prepare / readWork / cancelWork |
| [MK-12 来源预算、连接及可靠恢复](#mk-12) | MarketSourceAdapter / 来源控制内部处理 |

### 共用约定

| 项目 | 约束 |
| --- | --- |
| 来源 | 仅有证 Binance Spot 公开能力。候选 REST Kline、公开 WS、官方归档、真实成交/报价来源尚未完成端点实测；不取私有账户/Key，不凭来源名称认定字段、页界、限额或顺序已证。 |
| 作用域 | R10 手动选择准确 USDT Spot 交易对，不监控全市场、不逐键入请求或建立币种列表。BNBUSDT 仅公共费用及估值；非受管资产仅按实际估值需求。来源故障/控制按真实依赖共享，绝非全局运行控制。 |
| HTTP | [SYSTEM 安全][security]、[共同 HTTP][http]、[CHART 共用约定](CHART.md#common)：GET/HEAD/SSE 有效同源会话，允许合法缺Origin，明确跨源拒绝；POST 精确 Host/Origin、JSON、CSRF、实际目标；仅 MK-08 等原合同要求本人确认的操作才需确认，不给拖动准备增加确认。Symbol/Id/Revision/TimeUs/Decimal/Reason 沿共同类型，无损。 |
| 只读与通知 | GET/HEAD/SSE 只读取已有状态，不建需求、出站、恢复写、正式轮或自动操作；每资源一个GET在途，有限探测/退避。原 operation 结果观察预算独立。事件复用 MK-06，不建永久消息日志。 |
| 资源及持久化 | [共同短门][coordination]、[总资源][resources]；网络/解码/等待/批量DB在 REAL 短门外。仅必要来源控制及本人控制回执持久保存；临时需求/工作/请求/预算/连接不建永久表。Market 无下游业务依赖，不访问私表。 |

所有测试为 `NOT_EXECUTED`。实际来源能力、控制事务、故障恢复及资源上界须工程验证。

---

<a id="mk-07"></a>
## MK-07 查询行情状态

**GET `/status`** — 行情页顶部最新价格及可折叠来源/质量状态。合并 RW01 的 GET /price 与 GET /sources，不再增加两个独立查询。

### 请求 / 响应

路径 symbol 必填，无业务查询参数。只返回本交易对及其实际相关公共来源/必要估值状态。

**MarketStatus**

| 字段 | 类型 / 含义 |
| --- | --- |
| symbol, revision | Symbol, Revision；本窗口实际状态及发布修订，不以GET次数递增。 |
| price | PriceDisplay；原显示价格语义见下表；没有价格仍返回真实原因。 |
| items | StatusItem[]；本symbol实际15m/1s、所需成交/报价、相关BNB估值及质量/覆盖/持久化状态，未启用的必要状态明确 NOT_ENABLED。 |
| sources | SourceView[]；实际相关的来源控制和连接/预算状态，不列全市场/全账户来源。 |
| reasons | Reason[]；本次读取的实际限制；部分视图可用时保独立可信部分。 |

<a id="price-display"></a>
**PriceDisplay**：symbol（实际展示品种）, price:Decimal?, observedInterval:TimeInterval?, priceKind?, asOf:TimeUs?, quality, reason?。priceKind 区分有证真实成交、15m最后价、CARRIED_CLOSE 或诊断旧值；quality 如实反映当前是否已核、缺证/未启用/陈旧，不等同 InputAvailability。asOf 是实际价格依据时点，仅能证区间时保 observedInterval，不伪造精确成交时刻或使用 GET 读取时刻。可显示已存在的合法真实成交或15m值，绝不把显示投影当 PriceEvidence，不为显示启动无关TRADE/QUOTE流；正式价格见 [PRICE][price]。公共BNB必要估值状态可在对应 StatusItem 附 priceDisplay（实际BNBUSDT及价值质量），公共储备数量/总价值由实际经济owner提供，不从其他运行详情推算。

**StatusItem**：kind, sourceKey?, quality, connection?, lastAcceptedAt?, affectedRange?, persistenceState?, reason?, priceDisplay?；kind 对应实际用途与能力（图表、正式行情、实际价格/估值、必要质量等），非全局 READY；时间、源健康、内容完成/覆盖、字段质量及保存状态分别表达。公共 BNB 仅必要估值状态，不附其他运行资金/消耗详情、不取无关资产行情。

<a id="source-view"></a>
**SourceView**

| 字段 | 类型 / 含义 |
| --- | --- |
| sourceKey, revision | Id, Revision；实际来源控制身份及可靠控制修订，不是symbol级副本。 |
| connection?, connections | 单一实际连接状态（可证时）及本symbol相关流的有界状态列表；无连接/不同连接状态不虚构单一 CONNECTED。关闭/退订正在核实而未得终态时保持实际过渡原因，不提前报 PAUSED/STOPPED。每流含准确流身份、状态、必要 lastVerifiedAt/原因。 |
| activeRestrictions | [{kind, evidenceRef?, notBefore?, reason}]；实际来源限制、本人暂停、未知解除、控制存储受限等，已知与未知期限区分。 |
| budgetState | 实际适用预算窗口的状态/等待原因、可证 notBefore?；多窗口同时约束，不展示伪精确可用配额。 |
| actualScope | 真实限制作用域类型、本窗口实际影响及共享影响摘要（是否影响其他需求、已证数量/类型、范围是否已知）；不含其他币种名称/运行ID/任务进度。 |
| lastVerifiedAt?, persistenceState | 实际来源核查时点；控制持久状态与普通行情保存状态独立。 |
| controls | 可用动作及本人确认依据：{action:PAUSE/RESUME, confirmable, impactSummary, confirmationBasis?, reasons[]}；见 MK-08。 |

状态值见 [MK-12](#mk-12)。sourceKey 为服务端给出的不透明原标识，不能由浏览器任填host/路径/Key来指定外部请求。

### 处理与数据

1. 核 symbol 与实际工作窗口/权限。读取当前已发布行情/质量头、源控制与实际需求/连接/预算；来源映射未证则显示具体未核原因，不把无数据画成正常。
2. 按原实际字段/来源依赖组织本窗口视图：必要公共来源限制可显示其共享影响，其他交易对业务状态在后端过滤，不先全量返回。读取时对当前性/时钟重新判适用状态；不刷新源接纳时点，不触发真实价格重取或控制解除。
3. 只读取得 [market_source_control][source-table]、必要 [质量依据][issue-table] 及 INPUT 已有值/头；不能可靠读取时保最后可信视图、实际读取时点并标当前未核，明确受影响字段。不能读到有效控制状态时不声称出站已许可，后台按 MK-12 独立限制。
4. 返回源共享影响及 MK-08 的可验证确认依据；GET 不登记持久草稿、原操作或临时业务需求。摘要可由服务器按当前实际只读快照构造并签名，过期/版本变化重新读；不新增预览HTTP。实际状态超过有界资源时明确缺证/受限，不能截去受影响来源后声称完整。

首次进入可与 MK-01 并行有界读取已有值；折叠展开、本人刷新、`market.status.changed` 通知或断线补读使用此接口，状态正常不代表正式执行资格。无会话401、错归属403、无可用权威读取503；可信子范围可200附原因。

响应示例（合成，未启用的图表没有触发取数）：

```json
{
  "symbol":"BTCUSDT","revision":"r17",
  "price":{"symbol":"BTCUSDT","price":null,"quality":"NOT_ENABLED","reason":{"code":"NOT_ENABLED"}},
  "items":[{"kind":"CHART_15M","quality":"NOT_ENABLED","reason":{"code":"NOT_ENABLED"}}],
  "sources":[],"reasons":[]
}
```

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-07-T01 · V-18/19 | 未实际启用、已有15m/部分正式源，反复GET/HEAD、展开状态、SSE重挂 | 一接口返回已有价格/质量/来源；未启用明确显示；新增获取/登记/恢复写0，不为填状态栏开启1s、BNB或私有查询。 |
| MK-07-T02 · V-18/19 / F02-N04 | 两symbol及共享源，独立故障、共享限制；错symbol/会话 | 返回本窗口与真实公共影响，其他运行详情不泄露；错范围拒，不假定独立基础设施或全局READY。 |
| MK-07-T03 · V-02/19/20 | 连接正常但价过期、零成交/重复、BNB缺证、普通保存失败或状态读取失败 | 连接/价格年龄/保存/读取分开，独立可信历史保留；读取不刷新成交年龄，不放宽PRICE政策、不恢复执行。 |

---

<a id="mk-08"></a>
## MK-08 来源暂停及恢复

**POST `/sources/{sourceKey}/control`** — 本人对真实来源的主动暂停或解除自身暂停。保留共享影响确认，不等同运行暂停/恢复，不撤单、清仓或改变其他运行用户设置。

### 请求 / 响应

| 字段 | 类型 / 约束 |
| --- | --- |
| sourceKey | Id；路径必填，MK-07 返回的真实相关来源，不接受自定义外部URL。 |
| operationId | Id；必填，原本人控制操作键，跨响应丢失/会话重配沿原身份核查。 |
| expectedRevision | Revision；必填，原 source control 修订。 |
| action | PAUSE / RESUME；只改变本人主动暂停项。 |
| confirmationBasis | 不透明有界确认依据；必填，绑定实际symbol、sourceKey、action、控制/影响修订、准确受影响集合及实际确认正文、当前会话/有效性。 |

响应复用 [共同 OperationView][http]，data 为实际 SourceView（可证时），target 为准确 sourceKey，symbol 为发起窗口，非运行操作不造 RunScope。APPLIED/NO_CHANGE 仅可靠结果；PENDING/RESULT_UNKNOWN 用202、resultKnown=false；REJECTED 仅有证明未生效/明确拒绝。成功的源控制回执与当前连接状态分别查询。

示例：

```json
{"operationId":"src-op-1","expectedRevision":"7","action":"PAUSE","confirmationBasis":"verified-impact-basis-example"}
```

### 确认与处理

本人查看 MK-07 相关源的动作影响并确认一次。若源跨币种/用途共享，明确提示实际会限制其他依赖此来源的需求；不能给出其他币种业务详情，也不能把本symbol按钮误称仅暂停本symbol。服务器核完整实际受影响集合（包括共享控制/预算作用域），页面仅显示可公开的摘要。无法证实范围则不允许按假定小范围确认。

confirmationBasis 可为服务器签名的只读摘要（绑定实际影响集合/修订、动作、原控制状态、会话和有效期限，服务器确认时重算核验），不持久草稿/额外权限；实际影响发生实质变化、过期、会话更换时409并重新读取/确认。单纯无关显示变化不要求再次确认。

| 顺序 | 后端处理 |
| --- | --- |
| 1. 原操作 | 先核访问权限、原目标及 operationId，已有可靠原回执同键同内容按 MK-09 投影原结果，不因后来源/修订变化重做；异内容409。尚无可靠原结果按原身份核查，不能重发未知。新操作核实际相关源、action、预期修订和确认依据。原操作固定内容及控制结果必须可证；不得仅凭当前暂停值恰好相同推断原操作成功。 |
| 2. 源排他及封口 | 按实际 sourceKey 原控制/操作排他或CAS，核原可靠头和影响集合。命令准入与源出站/需求关联变更协调，必要时先建立该源保守临时禁新增标记；在控制线性化点重核实质影响，变化退出重确认。已存在影响之外后来登记的需求须服从真实共享限制，不获独立许可。 |
| 3. 可靠提交 | PAUSE 加入/保留本人主动暂停项；RESUME 只移除该项，保其他有效来源等待、未知限制、预算、存储保护及原事实。原控制修订、实际影响依据及原操作结果同一短DB事务；同值有证不变为NO_CHANGE。 |
| 4. 发布 | 原暂停/待核标记期间不新增受限出站；RESUME 可靠后仍核所有限制及旧连接封闭。必要实际限制及时沿 [MK-22](PRICE.md#price-interlock) 发布；只有可靠原控制结果及必要保护发布均可证才对外报完成（MK-09 同一投影）。 |
| 5. 实际来源处理 | PAUSE 封受影响新增请求/订阅及后续页，相关已有活动流按 MK-12 有界关闭；已交接请求可能仍有响应，按原合法收尾/代次核验，不倒推未发。RESUME 仅允许仍有实际合法需求的后续来源处理，未启用不主动取数，不自动重建已终止历史工作或恢复REAL/Shadow新自动判断。 |

APPLIED 指可靠主动暂停设置生效/解除，并非所有 socket 已结束或来源已经恢复；关闭未证时连接为 FAULTED，仍禁新开。已完成历史不因来源暂停全失效，真实旧订单、经济事实及独立必要处理继续按其owner规则。不得承诺未观察的外部状态即时同步。

### 数据与事务

只写 [market_source_control][source-table] 的实际 `source_key`、`revision`、`active_restrictions`、`control_basis`、`updated_at`、必要 `control_operation_receipts`。原操作记录固定发起symbol、实际sourceKey、action、expectedRevision、本人确认的准确影响及原可靠结果；与控制效果原子一致。可复用该owner已有轻量回执组织，不新增全局操作平台或无限普通下载日志。

来源限制按 [MK-12](#source-restrictions) 合并；新限制先禁出站，不等待确认，不被本人命令覆盖。源封口、可靠控制提交和必要价格/质量头发布各有实际边界；统一 [MK-22 共同门发布](PRICE.md#price-interlock)，不持源锁反取 REAL 门，不因普通保存未完成延迟已证失效。控制提交未知期间保持保护；解除仍须实际新证据。

写失败/COMMIT未知：保持实际受影响源禁新增，按原操作及源排他等待旧事务结束，以新 READ COMMITTED 视图核原回执/修订/限制；缺证继续 RESULT_UNKNOWN。可证原未生效且封闭迟到路径才允许可靠拒绝或按原确认/当前修订重新决策；普通404、读到旧正常行或超时不是证明。临时保守禁出站不表示已可靠保存本人暂停，UI 需分别显示。MK-09 只读已存/已有核查结果，不把查询变成恢复写。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-08-T01 · V-18/19 | 两symbol共享真实sourceKey；从本symbol PAUSE/RESUME，确认摘要；影响集合或控制修订变化 | 只操作真实共享源，跨窗口影响准确说明且不泄漏他币种业务；变化409重新确认；不修改运行控制/订单。 |
| MK-08-T02 · V-18/19 | 错sourceKey、伪造确认依据、越symbol、CSRF/Origin错误、会话到期；重放已可靠操作 | 未准入不变更；原可靠同键复用、异内容冲突；新命令确认必须有效，不因重配自动提交。 |
| MK-08-T03 · V-19 / X-22 | 主动暂停与429/418/无期限等待并存；解除暂停、普通成功、程序重启 | RESUME仅清本人暂停，其他限制及预算仍生效；暂停跨重启，不恢复运行或旧历史任务；无需求不新取。 |
| MK-08-T04 · V-19 | 真PostgreSQL命令竞争、来源限制同时到达、控制写失败/ACK丢失 | 实际限制不缩短，原回执与可靠控制一致；未知禁新增、核原身份和旧事务；不据旧正常行放行。 |
| MK-08-T05 · V-05/10/19/20 / X-03/26 | PAUSE与新出站/旧流关闭/真实接纳或发送H竞态 | 封口后无新受限出站；旧请求只合法收尾，未证关闭FAULTED；实际失效按共同门发布，旧已发生责任保留，不强制撤单或清独立事实。 |

---

<a id="mk-09"></a>
## MK-09 查询原来源控制操作结果

**GET `/sources/{sourceKey}/operations/{operationId}`** — 响应丢失或处理中时查看原本人控制结果；不是查询/重试普通历史工作（后者 MK-03）。

| 请求 / 响应 | 合同 |
| --- | --- |
| 请求 | 路径 symbol、sourceKey、operationId 全部必填；核原发起窗口、实际来源及操作归属。当前不再有该来源需求也可在原准确归属下查询保留回执；会话重配不改变原身份。 |
| 响应 | [OperationView][http]；可靠 APPLIED/NO_CHANGE/REJECTED 或实际 PENDING/RESULT_UNKNOWN、resultKnown、reasons、原可靠修订及必要结果。原结果与当前源/连接状态不同，当前状态走 MK-07。 |

**处理及数据：** 仅 SELECT 原 sourceKey 的实际控制回执及已有有证核查状态，或读取原在途临时结果。原可靠控制回执与对外完成投影分开：原效果已可靠保存但必要失效头尚未证发布，返回 PENDING（原操作处理中，非 REJECTED）；提交未知为 RESULT_UNKNOWN。MK-08 首次响应、重复请求与本 GET 共用该投影，只有原结果可靠且必要发布已证（或后续有证保护已覆盖其影响）才报 APPLIED/NO_CHANGE；已可靠完成原结果不因后续正常状态变化而改写。重启先恢复实际持久控制和相应保护，不凭旧回执开源。此处不新增持久状态机，必要原控制依据仍由原控制 owner 保存；不触发写入、核查重试、解除限制、重新执行控制或新增出站。原提交未知由原控制恢复路径在有限预算内独立核查（MK-08/12），读回执不能取代排他核查。404仅表示原详情/结果不可取，不能断言操作未发生；读取异常保最后可信原状态。普通状态 GET 成功或SSE恢复不重开耗尽的原操作观察预算。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-09-T01 · V-18/19 | 控制成功ACK丢、当前源后来变化、原结果未知，重新配对后读取原键 | 返回准确原可靠回执/实际待核，不以新状态覆盖旧结果；GET写入/重做/出站0。 |
| MK-09-T02 · V-18/19 | 错symbol/源/原操作归属、404、DB读取失败、普通GET恢复 | 拒跨范围；查无不证明未生效，保持未知/限制，有限原结果观察独立于显示恢复。 |

---

<a id="mk-10"></a>
## MK-10 实际需求建立、共享及释放

**MarketInputApi.register(MarketDemand) → DemandView；release(DemandKey) → void**

需求由实际调用owner明确登记，图表由 MK-02 的受保护POST登记，不能由 GET/SSE、页面普通重挂或浏览器自称 REAL/Backtest 需求产生。历史工作管理见 MK-11，固定值交付见 INPUT/MK-16/17。

<a id="demand-contract"></a>
### 输入 / 输出

需求及工作类型在本文件主定义；固定交付的 Coverage/InputAvailability 见 [INPUT MK-16](INPUT.md#mk-16)。

| 对象 | 字段及语义 |
| --- | --- |
| ConsumerContext | consumerId:Id, scope:RunScope?, consumerSymbol:Symbol?；服务端核实际调用 owner 及原消费者，RunScope={purpose:REAL/BACKTEST/SHADOW,businessRunId:Id}。运行必有准确 scope 和固定 consumerSymbol；独立图表/数据集有固定 consumerSymbol 但不伪造scope；公共储备/独立原事实补证按实际归属，可无运行。 |
| DemandKey | demandId:Id, symbol:Symbol（证据品种）, use（实际需求用途）, ownerContext:ConsumerContext；原稳定身份，服务端核准确调用/归属；图表绑定原页面及有效session，首次服务端分配。 |
| MarketDemand | demand:DemandKey, granularity:15m/1s/TRADE/QUOTE, fields:Set, range:Range?（有实际有限历史准备须明确范围）, allowedFrom:TimeUs?, knownThrough:TimeUs?（运行固定输入必有）, mode:LIVE/HISTORY, continuous:Boolean（仅实际持续LIVE需求为true）, sourcePolicy, policyRevision；明确实际能力，不由Market读取下游私表猜需求。 |
| DemandView | demand:DemandKey、sourceRefs、coverage?、availability；另附实际登记/释放状态、必要实际原因。已登记不表示来源连通或正式输入AVAILABLE。 |
| StreamKey（内部） | 实际来源/能力与协议语义、symbol、粒度/流类别、适用兼容政策；映射到真实物理连接/订阅及其代次，不将scope或页面ID当独立流或预算。 |
| DemandEntry（临时） | 原登记内容、活动/已释放、实际共享流和工作关系、当前引用及代次；不建持久需求/订阅管理平台。 |

普通策略、图表及固定模拟行情，证据 symbol 必须与 consumerSymbol 一致；仅 [PRICE 明确用途](PRICE.md#price-dto) 所需的BNBUSDT/其他必要估值可不同。仍核实际原事实及消费scope，不能跨币种共享可变运行状态或交易资格；独立公共需求不伪造运行身份。需求、流、工作、固定内容、datasetId 与 businessRunId 不互代。readPrice/readFixedPage 等只读接口不因缺需求或释放而新登记。

### 登记与共享

| 实际调用 | 合法需求 |
| --- | --- |
| 程序启动 | 按实际owner恢复活动REAL、Shadow、未清责任及真实必要需求；先核来源控制和恢复边界，不为所有曾用symbol预取。 |
| 实际进入 Market | 仅本symbol15m，近期准备1000完成位置及当前形成根，按需加载本地30天（最多2880位置）；不自动开启1s、无关BNB/报价或私有来源。 |
| REAL / Shadow | 按准确运行、实际启用组件/旧责任及合法范围取得15m/必要1s、成交/报价、估值。合法起点沿 [INPUT 冻结合同](INPUT.md#freeze)；不额外N根预热、不因图表缓存扩大。 |
| Backtest 新数据集 | 明确本次新1s历史获取；不订阅实时、不需活动运行/真实本金/历史槽。保存后执行使用固定正文。 |
| 公共资产及费用/流估值 | 只为实际估值用途及原目标范围取必要证据，PRICE 定义真实需求；不建非受管资产完整图表缓存。 |
| 仅配置 / 已结束历史 / 无实际使用 | 不因此新建普通持续行情需求。 |

1. 核原调用owner、稳定身份、实际需求、准确范围、来源政策及允许用途。相同原键同内容复用，异内容冲突；实际持续需求范围的后续变化由owner明确新的合法请求，固定工作范围不变。禁止修改旧键内容偷扩范围或复活已释放身份。
2. 实际持续需求关联唯一兼容 StreamKey；已有连接/连接中/重连/未证关闭状态复用，不并开。物理WS可有证合并多个兼容订阅，连接/订阅及预算均按真实作用域；不因多个symbol或消费者重复建立相同订阅。非兼容能力不混用。
3. 有普通15m缓存需求时调用 INPUT.acquireWindow，优先读取本地已有可信内容；只登记必要实际流、按 MK-12 核可用预算，不能在只读API隐式开启。历史仅由实际准备命令/owner合法恢复计划进入 MK-11；实际图表首次进入顺序保持 MK-02。
4. 对每个消费者独立记录合法范围、可知截止、用途及字段；共享不可变内容/实际在途工作，不共享正式判断、状态、经济或恢复资格。共享来源受限按真实依赖影响；无关有证功能继续。全程序必要实时/正式事实及控制优先，历史展示和数据集获取受剩余资源约束（不设固定币种数上限、不缩合法范围）。

### 释放与异常

- 解除原需求时原子封闭其后续获取/订阅资格，解除自有共享工作关系（MK-11），仅释放不再需要的自有临时资源；正式固定引用由原消费者按 MK-16/17 可靠交付/明确释放；释放 demand 后禁止新 freeze/prepare，原准确受保护引用仍按原身份可读/释放直至合法收口，不能用于恢复已封闭业务资格。图表会话撤销后不可继续读取；不因普通需求删除、失效或缓存淘汰破坏仍需的正式实际证据。
- 最后一个合法持续需求解除才可关闭对应流/释放普通窗口；若物理连接仍供其他流，保持其他合法订阅，关闭/退订及旧回调的实际证明按 MK-12。已消耗预算不返还，不删除长期行情或数据集。
- 图表取消本次历史工作（MK-04）不释放实时需求；离开（MK-05）才释放该页面全部展示/历史关系。unload丢失、会话失效及异常消失按实际活动证据及有界临时寿命回收（参数待验），不依赖浏览器唯一窗口，不借GET/SSE新建需求或延长P01闲置会话。
- 暂停自动交易、关闭方向、关页、登出不停止仍有合法需求的观察、旧订单处理或其他运行。业务结束/原owner可靠封口后释放其准确需求，不删除正式依据；重启由实际owner恢复仍合法需求，不从临时对象或旧缓存推断授权。

**数据操作：** 内存原需求、共享关系、流代次和资源登记原子维护；不建立需求表、永久订阅或下载任务。通过 INPUT 复用已有可信缓存及实际固定引用；读取/释放不跨owner私表。异常释放不假定已关闭，原对象淘汰时只返回实际已知状态，未证旧路径不因换ID而复活。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-10-T01 · V-19 / F02-N01/N02 | 同symbol REAL/Shadow/两页同兼容15m，另symbol、仅策略配置和结束历史 | 同兼容流共享，实际源预算共享；scope/allowedFrom/knownThrough 独立；非活动不订阅，不监控全市场。 |
| MK-10-T02 · V-18/19 | 关图表、取消历史、登出/到期、REAL暂停/关买卖；其他需求仍在 | 仅准确关系释放，其他合法观察/旧单处理不停止；取消不关实时；无需跨币种窗口锁。 |
| MK-10-T03 · V-19 / X-22 | 最后一消费者离开、另需求同时登记，旧连接未证关闭；重复register/release | 原子关系与代次防重复，旧未证封闭不新开；同键复用/冲突，已固定内容及长期历史保留。 |
| MK-10-T04 · V-12/13/19 / X-07/10/22/23 | 启动、实际旧责任、不同起点、新数据集、图表/回测竞争 | 只恢复实际合法需求，不预热、不取无关行情；新集无实时/历史执行槽；实际总资源有界，不跳秒/轮、不缩范围。 |

---

<a id="mk-11"></a>
## MK-11 有限历史准备及工作管理

**MarketInputApi.prepare / readWork / cancelWork** — 承接 CHART MK-02～05、正式owner明确准备及 INPUT/MK-17 的本次新获取。保留只读原工作查询与明确重试；取消工作不等同释放需求。

<a id="work-contract"></a>
### Java 合同与对象

统一 [MarketInputApi](INPUT.md#input-api)，本功能实现 prepare/readWork/cancelWork，MK-10 实现 register/release；明确重试复用 prepare。HTTP 的 requestId 释放回执由 CHART 原临时命令关联负责，Java release(DemandKey) 只解除准确原需求。

| 对象 | 字段及约束 |
| --- | --- |
| PrepareRequest | demand:DemandKey, requestId:Id, range:Range（普通准备必有）, sourcePolicy；重试 originalWorkId 与 expectedWorkRevision 同时必有，range 若给出必须与原固定工作范围完全一致，sourcePolicy 不得偷换。价格原目标/事实及本次新数据集的限定条件随准确原需求/准备内容绑定，不由浏览器提供。 |
| PrepareView | demandId:Id, workId:Id, workRevision:Revision（本消费者视图）, state（见下）, requested:Range, covered:Range[], gaps:Gap[], reason:Reason?, notBefore:TimeUs?（仅有证最早可重试时点）；Java另附 demand:DemandKey 和适用 acquisitionId?。HTTP 仅投影公共字段，见 [CHART](CHART.md#prepare-view)。 |
| WorkEntry（临时） | 原固定范围、用途/兼容能力、工作/尝试身份及代次、各消费者关联、实际覆盖/缺段、有限页/块计划、已用及剩余预算、实际状态/终止原因。 |
| RequestId（临时） | 在准确消费者、symbol/用途下绑定动作、原工作/需求、固定内容。首次图表登记前亦按原会话/页面/symbol/原键去重；不是持久交易operationId。原临时身份须有可证有效期/代次，防止淘汰后的迟到重试被当新动作；实现可用会话内有界有效键与对应保留期，失效或不可核原键拒绝而非重做（具体寿命及并发D类待验）。 |

<a id="work-state"></a>
| 状态 | 实际含义 |
| --- | --- |
| WAITING | 仍有合法本次需求，等待来源/资源/预算/兼容工作；只有原计划有限预算仍适用才继续。与连接重连等待独立。 |
| RUNNING | 本次有限准备进行中；实际覆盖和修订发布，后续出站持续核原限制。 |
| COMPLETE | 原请求所需覆盖及质量可靠满足（近期形成根另按实际状态），不证明全部已入库或 Backtest 已保存READY。 |
| PARTIAL / FAILED | 原有限尝试已终止，有证可用子范围/无法完成的实际失败；保准确缺口及原因。 |
| CANCELLED | 本消费者已可靠解除尚未终止的工作关系；共享底层可继续，已明确终态不改写。 |

PrepareView 是消费者视角及原工作历史结果。workId 对应固定工作范围及实际兼容能力；完全相同的兼容工作可共用 workId，不同固定范围仅在底层复用兼容缺段，不能用另一范围的 workId/修订作为本视图结果。关联、状态/covered/gaps 及 workRevision 按准确 demandId+workId 原子维护；原取消/终态不随后续底层进度改写。covered/gaps 以请求能力及实际有证范围为准，K线字段受限见 INPUT，价格历史已证无成交的区间可有覆盖而无合法价格。Backtest 已获覆盖不同于当前仍保留的块，readAcquiredPage 只读尚有证原块；COMPLETE 不是保存或价格许可。当前内容是否仍可信另查 INPUT/PRICE。准确同键重复返回原关联/可证结果，终态保持原结果，不重算原RECENT边界。普通临时记录淘汰/重启丢失不证明未执行，不自动换键重做。新实际需求须按当前真实覆盖、来源控制和预算明确登记，禁止借重挂重置原工作。

### 对接现有 CHART / INPUT

| 调用 | 内部处理 |
| --- | --- |
| MK-02 普通 RECENT/RANGE | 先核原requestId；首次实际登记 MK-10，接入兼容实时流及有界缓冲（受限如实记录），然后固定本次可信E/1000位置与准备截止；原 RANGE≤1000（含必要前置）不随时钟移动。只补实际缺段，不复用较早GET的E冒充本次截止；重试/同键重复沿原范围。浏览器不提供正式scope、任意粒度/源URL。 |
| MK-02 明确重试 | 现有 demandId + retryWorkId + expectedWorkRevision，无mode/from/to。映射原 demand/work/revision 与准确原范围，检查原工作及实际现存缺段。 |
| MK-03 | readWork：只读已有原消费者状态、覆盖/缺口及真实修订，404不证明原未执行。 |
| MK-04 / 05 | cancelWork 只取消本次工作；release 关闭整个需求及其获取/展示关系。复用原 requestId 防重复，底层共享工作仍有需求则继续。 |
| MK-16 / 17 | 内部 owner 登记真实合法范围后 prepare；独立新数据集沿原 acquisitionId 关联DemandKey/work，readAcquiredPage/固定分页只读已准备内容；releaseFixed 只释放已复制固定块，releaseAcquisition 才封本次获取。 |

### 有限获取顺序

| 步骤 | 实现 |
| --- | --- |
| 1. 固定原工作 | 核实际已登记需求、原范围、用途/能力及版本；按源已证分页/文件能力固定有限页/文件清单或有界逐页计划、字节/解码/在途资源、时间和重试预算。原范围固定，允许有界分片，不设额外60天总上限。 |
| 2. 核覆盖及复用 | 普通准备按 [INPUT](INPUT.md#cache-window) 查兼容内存/DB，已有可信范围不取；只为实际缺段发起来源工作。相同兼容缺段在途复用原工作及剩余预算，部分重叠只复用兼容重叠段、其余实际缺段有界处理；每图表至多一个有界历史工作，不无限并发。 |
| 3. 本次新获取例外 | Backtest新数据集不得以已有普通缓存、旧已完成获取或其他数据集冒充本次新获取。复用实际在途来源时，只有本次明确需求已在该相关请求出站/获取前取得原合法关联，并能证明其为本次实际新取得值才共享；此前已取得的旧块不能算新获取。保存/读取续存仅原实际内容可证，不用新修订填旧块。 |
| 4. 来源调用 | 由 MK-12 按实际来源/页/能力申请预算及出站许可，获取原有界响应，逐页交 INPUT.normalize/merge 核实际行情范围、字段、完成、重复、冲突与接缝；TRADE/QUOTE 按 [PRICE](PRICE.md#time-proof) 的真实能力及目标边界核，不把根网格套成交页链；实际源限制先按 MK-12 禁新增/保存。满/空/短/终页、校验和及条数不是完整证明。 |
| 5. 历史/实时合并 | 有LIVE需求先登记唯一兼容流、有界缓冲，再固定本次历史准备截止；历史和实时缓冲按根/更新身份、有证后继及覆盖合并。重复不增，异终值冲突隔离；缓冲溢出报GAP/RESOURCE_LIMIT、独立可信子范围可用，不报连续。具体归一/发布/普通完成根保存见 INPUT。 |
| 6. 交付及结束 | 发布实际覆盖/工作修订，复用 market.work.changed 通知原消费者；查询和展示不推动工作。新数据集按原固定块交付，可靠复制后释放本块引用，原工作在剩余预算/容量内推进已获准计划；不要求整份文件入内存。有限计划耗尽准确 PARTIAL/FAILED；未证部分不报COMPLETE，不自动续更早范围。 |

实际源边界、同时间桶分页及目标时间价格证明由 PRICE 按适用用途核；SOURCE 不根据页长、时间戳或最大ID推断可取范围，不静默跳缺段或选赢家。历史成功不授交易资格。正式运行继续沿原各自时钟，后来补证不补旧判断、模拟成交、H/止损。

<a id="retry-cancel"></a>
### 明确重试、取消及原身份

| 场景 | 行为 |
| --- | --- |
| 重试原在途 | 核原工作/消费者视图修订，同原requestId复用；当前尝试仍在途返回原关联，不加页预算或创建并行尝试。 |
| 原来源等待 | 仍受 SOURCE_WAIT/WAIT_UNCERTAIN/BUDGET_WAIT 等限制时返回真实原因及可证期限；不因手动点重试、重新连接或换键缩短原限制。 |
| 原有限尝试已终止 | 原消费者仍有合法实际需求，原工作未被取消/释放，核当前实际覆盖；已满足则返回原/有证结果。确有缺段且原来源政策允许明确新有限尝试时，新 workId/实际关联记录原前序、固定原范围和预算，不改写原终态；旧请求必须可靠封口，不能无限自动换键。新请求不重置有效源等待或共享预算。 |
| 取消本次工作 | 原子解除该消费者的后续出站/等待关联，已终止则返回原结果；CANCELLED只属于该消费者。其他合法消费者仍需则继续，否则封下一页准入；已交接请求可能仍有结果，只按原有界合法收尾，不退已用预算。 |
| 释放需求 | 关闭本需求所有后续工作资格及不再需要资源（MK-10），不释放他者引用；旧取消/释放或迟到回调不能复活新需求。 |
| 未知/淘汰 | 有原身份只读 readWork 或同原键核原关联；首次未回demand/work只用原requestId；原结果不可证不显示已失败/已取消，先核当前覆盖与原共享工作。不能用新键盲提交或重开已封闭工作。 |

明确新有限尝试不同于同一页自动重试；自动重试预算统一在 MK-12。普通实时重连不重开已耗尽的历史尝试。后端实际恢复可按原owner已明确合法恢复范围准备必要输入；浏览器重连/刷新不是准备授权，不自动补整个断线历史。

**数据与事务：** 原 demand/work/requestId、消费者关系、尝试、预算/封口原子更新于有界临时对象；真实完成15m与必要质量交 INPUT 保存，来源限制交 MK-12；不建普通长期1s库、逐页持久回执或永久任务。数据集实际正文/保存operation由 Backtest 负责。获取过程中可可靠释放前块，后续游标仍绑定原获取及下一准确块/位置，不要求已释放块驻内存、不重新取代原内容。读取未就绪用实际等待原因，不返回伪空完成页。所有网络/大解码/批量写不占REAL短门。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-11-T01 · V-19 | 初次RECENT完整1000位置，部分缺段、超30天、长时间关机 | 有则复用，仅实际缺段获取；不为填满缓存或停机全段下载；独立正式合法范围不受1000限制。 |
| MK-11-T02 · V-18/19 / X-22 | 两页同/部分重叠缺段、同键同/异内容、RETRY旧修订、查询与重挂 | 同兼容段共享原工作/预算，异内容或旧修订拒；GET/HEAD/SSE/readWork不取数；每页有界，不循环续更早。 |
| MK-11-T03 · V-02/19 | 满/空/短/终页、重复、跨归档接缝、缓冲溢出、异终值 | 实际证据齐才报覆盖；准确缺口/冲突，缓冲溢出不报连续，不末写覆盖或伪造根。 |
| MK-11-T04 · V-18/19 / X-22 | A/B共享，A取消，B仍在；最后一消费者取消与下一页竞争、迟到响应、终态重复 | A CANCELLED/B继续；最后关系解除封新出站，原已发仅合法收尾，不退预算、不删已得内容；终态不改写。 |
| MK-11-T05 · V-12/19 / X-07/10/22/23 | 新数据集遇旧缓存/已完成获取、同时新实际请求；分块复制/释放/游标、另一任务竞争 | 只有本次有证新获取可用；旧内容不冒充，原块/游标固定，释放不重取旧块，资源有界、不替代保存READY。 |
| MK-11-T06 · V-19 / X-22 | 预算耗尽、原限制尚在、明确重试、取消后点击旧重试、响应丢失/临时记录淘汰 | 原剩余预算及限制持续，确有新有限尝试才建新工作；取消不复活，查无非未执行，不换键盲重发。 |

---

<a id="mk-12"></a>
## MK-12 来源预算、连接及可靠恢复

**MarketSourceAdapter / 内部来源控制与出站保护**

统一真实公开来源作用域的限额、来源限制、有限页获取及持续连接生命周期。为 MK-10/11 提供实际来源能力及请求/连接结果，不计算正式指标、价格用途或业务许可。

### 来源适配合同

```java
interface MarketSourceAdapter {
    SourceCapabilities capabilities(SourceKey key);
    SourcePage fetchPage(SourcePageRequest request, BudgetPermit permit);
    SourceStream openStream(StreamRequest request, BudgetPermit permit);
    CloseProof close(SourceStream stream, CloseDeadline deadline);
}
```

| 对象 | 必须表达 |
| --- | --- |
| SourceCapabilities | 实际sourceKey、市场/协议/端点或归档格式及适配修订、适用symbol/粒度/字段、显式时间单位/精度/可能区间、真实页/文件/闭开边界与顺序、完成及覆盖证明能力、实际限额作用域/权重/连接订阅/时间窗；未证能力明确SOURCE_UNVERIFIED。 |
| SourcePageRequest | 准确来源、symbol/粒度或实际价格用途、固定半开目标及准确源请求映射、原工作/尝试/页身份、适用版本与实际剩余预算/截止；不接受浏览器原URL或任意外部目标。 |
| BudgetPermit | 本次公开出站的实际占用/准入凭据，绑定真实作用域、请求/连接身份、适用限制/资源/工作代次；一次出站只消费一次，不能缓存复用或跨source。不是Trading的Claim/OneShotPermit，不授真实发送许可。 |
| SourcePage | 原响应身份、实际源时间/格式/字节/边界、SourceEvidence、真实限制证据及终止原因；返回前不凭传输成功认定覆盖，INPUT核原内容。 |
| StreamRequest / SourceStream | 准确 StreamKey、实际物理连接/订阅范围、代次、预算；原transport及连接/回调/重连任务身份，接收与发布分开。 |
| CloseDeadline / CloseProof | 同一有界关闭截止；旧transport/socket/连接任务/重连任务和旧回调不可继续发布的可靠证明（含实际失败/原因）。仅超时或新连接成功不等于证明旧连接关闭。 |

SOURCE 只解释实际端点及限额适配能力，INPUT 定义无损归一/根质量，PRICE 定义正式价格最近性/年龄/目标时点。实际端点URL、协议精确权重、连接配额、时间格式切换及排序/覆盖能力须在实施中以真实公开响应验证，不写成已证事实。

<a id="budget"></a>
### 真实来源预算与出站边界

| 维度 | 合同 |
| --- | --- |
| sourceKey | 基于真实限流/控制作用域稳定生成，跨重启/页面/币种/Key 不变；如一个请求受多个已证限额约束，必须同时通过全部适用实际作用域，不复制额度。连接/订阅身份不等于预算身份。 |
| 普通额度 | 按真实协议核请求权重、连接、订阅及时间窗，所有symbol、BNB、实际用途共同使用；无已证能力或真实来源控制不可读时不放行。不同资源有各自实际预算但不得换host/Key/symbol绕过限制。 |
| 共享资源 | 全程序总CPU、内存/解码、连接、在途工作/队列、事务、SSE、磁盘等有界；实时必要行情、正式保存、真实事实/控制/风险/恢复优先，展示历史及回测历史用余量，不能停他币种让路、暗缩N/k或跳轮/秒。 |
| 出站准入 | 在同一实际来源短资源序中原子核实际活动消费者/工作与代次、来源控制、适用全部预算、原尝试及截止；一次消费预算并交接该次出站。取消/暂停/新限制与此交接顺序可证，禁止在封口后新增交接。 |
| 已交接 | 交接先发生则该次可能已发、保原责任；未获准或已封闭未交接的任务不再发送。网络不持来源短锁/REAL门；不能承诺已交接请求物理瞬停。未知响应不退额度，不以未收到ACK当未计费。 |

实际交接应尽量贴近 transport 请求启动，不在取得permit后排无限待发队列；如实现必须排队，最终交接前重新核原限制、工作代次及许可有效性，不能拿旧permit绕过新封口；已消费额度不因未知而退。此为普通公开获取的轻量进程内保护，不引入交易式永久逐GET账本。

普通预算与来源状态为内存有界状态；来源等待与本人暂停等持久控制见下节。真实来源限制、实际依赖质量与 REAL 的新动作保护需按共同短门及时公布，不能持源锁反向进入 REAL 门；只在门内发布必要不可变自有头，不做网络/DB批量写/调用下游。

<a id="page-retry"></a>
### 历史单页有限重试

| 工程初值（待验） | 值 |
| --- | --- |
| 单页尝试次数 | 最多3次（含首试） |
| 单次总超时 | ≤12s，亦不超过实际剩余总预算 |
| 失败后退避 | 两次分别至少1s、2s |
| 每页总预算 | ≤45s（实际该页尝试计划开始后，包含执行、退避及在该页内等待） |

较早发生取消、源限制、资源不足、分片/工作截止均可提前终止或进入原有限等待；总预算不能因等待、重复查询、同键重挂或共享消费者加入重置。页/文件的实际总计划及资源等待也有界，不能因多页而无限补段。

```text
fetchPage(work, page):
    fix original page plan, deadline and allowed attempts
    while page has remaining attempt/time and work still legally required:
        check actual source controls, work generation and all resource limits
        if restricted:
            wait only within original budget if actual permission can return
            otherwise return actual wait/terminal reason and missing coverage
        atomically authorize outbound against current heads and consume budget
        call adapter with timeout <= min(12s, remaining deadline)
        if confirmed source restriction:
            fence affected source immediately; merge/persist actual restriction
            do not bypass it with local retry
        else if response:
            validate by INPUT; accept only actually proved range
            if complete required page: return actual evidence
        # no response != source ban; unknown consumption not refunded
        next attempt only within original page policy and finite remaining budget
        wait at least applicable 1s / 2s and respect real source notBefore
    return actual PARTIAL / FAILED with reasons
```

有证429/418/Retry-After 等优先于本地退避；超出本次预算明确返回实际限制和可证 notBefore。普通传输超时可在原合法剩余次数内重取同页范围，不推断永久禁令；有证限制而期限/解除条件不明才 WAIT_UNCERTAIN。预算耗尽后等待明确新有限尝试（MK-11），不自动换requestId或借持续连接授权无限重试。

<a id="source-restrictions"></a>
### 持久来源控制及未知恢复

独立表达下面三层状态：真实来源限制/本人暂停、普通预算窗口、实际连接/内容质量。不以 HTTP 200、CONNECTED、一个 READY 或缓存可读推断全部许可。

| 限制/状态 | 准入处理 |
| --- | --- |
| SOURCE_WAIT | 有证实际限制且有可靠期限/解除依据；适用范围内禁止新出站，按真实限制交集。 |
| WAIT_UNCERTAIN | 已确证来源限制但期限/解除证据不明，或该有效限制的解除时间因时钟不可信无法核实；无虚构倒计时。普通网络失败不使用此状态冒称源禁令。 |
| BUDGET_WAIT | 实际本地额度/资源不足，按真实窗口等待，不是来源永久禁令。 |
| 本人主动暂停 | 跨重启保持，只有原受保护 RESUME 清本人项；不能解除其他限制。 |
| 控制读/写失败、原提交未知 | 保守禁实际受影响源新增出站，查原控制键及实际证据。 |

处理实际429/418/限制响应：

1. 接收有证限制立即在其真实作用域封新增访问；按源范围并集确定受影响资源，未知范围保守限制实际可能依赖；原不受影响连接/已证历史及独立事实不一概停。限制响应即使原需求已解除也不能因迟到而丢弃真实来源限制。
2. 以原 sourceKey 排他/CAS 合并实际所有仍生效限制（允许条件取交集，不是最后写入覆盖）。每项保原证据、期限或未知及必要解除依据；已知多个期限不取更早，未知项不因另一项到期消失。仅可信时间可证到期或明确来源解除证据解除相应项；一次成功、本人重试/RESUME、进程重启不清其他有效项。
3. 短DB事务更新 [market_source_control][source-table] 的源键、修订、active_restrictions、control_basis、updated_at及实际必要控制回执；本人命令回执与对应效果同事务（MK-08）。写失败/COMMIT未知保临时禁出站；等待原事务可靠结束、在同原排他保护下以新READ COMMITTED核真实原控制/修订/证据，不用旧正常行、普通SELECT404或超时放行，必要迟到路径封闭后才判原未生效。数据库控制不可读不出站。
4. 对实际已证的失效或控制待核产生的实际限制，及时按 MK-08 的共同门顺序发布，不等待普通历史批量保存成功；可靠控制状态及质量变化通知 MK-06。影响真实资格的价格/质量修订遵循[共同短门][coordination]和 [INPUT](INPUT.md#storage-recovery)，T-ACCEPT/发送H最终重核实际头与自然到期。H已合法发生保原可能已发责任，不把通知/源恢复当授权。网络、解码、控制可靠写与批量持久化均不持 REAL 门；只发布自有已准备证据头。

**冷启动：** 先证原进程退出及本机单实例保护，读取可靠来源控制并保实际等待/暂停；普通额度不持久，每个适用预算窗从零可用额度开始，可信计时等待完整窗口后保守恢复，全部限制仍须允许。时钟不可信继续受限；不以本机重启时间缩短原有证期限。

限制响应只到内存、还未持久即断电时存在真实丢失 Retry-After 窗口；冷启动保护不能证明原限制已恢复/已到期。已保存/可恢复证据继续沿原控制，未存缺失如实承认，按原冷启动及当前合法实际需求受控取数，遇新限制立即停存；不能用永久逐GET未决日志假装网络与数据库原子。原控制提交未知及可恢复的操作证据按 MK-08 核，不以重启强制重送。物理故障证据和具体保守恢复方式保持 D 类待验。

<a id="connection"></a>
### 持续连接、关闭及重连

| 连接状态 | 转换条件 |
| --- | --- |
| STOPPED / CONNECTING | 实际合法持续需求、旧资源可靠封闭及来源/预算允许才创建唯一兼容流；没有需求不连。 |
| CONNECTED | 实际 transport/订阅已证建立；流新鲜度、覆盖和当前价格另核，不代表业务许可。 |
| BACKOFF | 实际断连/重连等待；旧transport/回调/任务封闭且所有来源/资源预算允许才转CONNECTING。 |
| PAUSED / STOPPED | 本人暂停或无合法需求，受影响流关闭/退订已证。实际源控制与连接状态独立。 |
| FAULTED | 旧资源结束/订阅封闭无法证明，禁止对该真实兼容资源新开；保必要原因，不拿新连接成功替代关闭证明。 |

持续需求下普通短断连可以自动有限间隔重连，不设“断N次需本人确认”。待验退避初值 1/2/4/8/16/30s 封顶，可加 0～20% 正抖动且不早于实际来源等待；流可靠恢复可复位此次退避，不清主动暂停/其他限制。每次重连共用原来源预算，不因消费者多而并行开新连接。

旧资源关闭：先禁止旧代次继续发起、发布；一次有界 close/必要 abort 及核查（待验初值总计12s），证实际旧 socket、连接任务及重连任务终止，旧回调失效。若多个流共享物理连接，释放单一流须证原订阅及其回调已封闭，不能停无关合法订阅或并行重建同流；若底层协议不能安全独立退订，保留原连接以继续其他合法流并封闭已释放流的使用/发布，记录仍占用的实际订阅资源，不承诺退订成功；若实际故障或已确认的共享控制确需关闭物理连接，按其全部真实影响处理。不能证明则 FAULTED，不新增对应连接/订阅；实际有证无关资源可继续。异常接替先证旧进程退出和单实例互斥，不承诺交易所已即时回收远端连接。

旧回调迟到不发布新的行情头或复活原任务；真实有证限制仍按原sourceKey受理，防止漏429/418。已发公开请求合法收尾、必要证据保留按实际原代次和范围核，未证内容不得恢复为当前可信。

**恢复接缝：** 可靠断连/缺流先标实际受影响范围，INPUT 隔离并保独立可信历史；重新建立合法订阅后按实际源能力重新核必要接缝和当前证据。原已明确授权的有限历史准备可在剩余预算内继续；实际业务恢复按其真实合法需求新准备，不以浏览器重连自动补历史或以实时重连复活已耗尽工作。15m图表不下载整个停机区间，正式范围不受图表窗口限制。缓冲溢出/来源冲突/无法证明接续均精确受限。

连接健康与流新鲜度分开，按 [PRICE 唯一时效政策](PRICE.md#time-proof) 的 public-kline-r01 判3s/6s流陈旧；本功能提供真实源/连接/接纳时点及质量头，心跳、重复包、重连/显示不刷新真实成交年龄或无证覆盖。

程序重启只恢复实际合法需求，按 INPUT 处理普通库未证失效、缓存重核和正式实际依据保留，不因普通库可重建解除灾后保护。不补旧正式轮、止损、停机H或Shadow模拟成交；REAL实际外部订单/Fill/费用仍由原owner可靠处理。REAL/Shadow新自动判断原独立本人恢复门保持，Backtest可信历史续跑保持；Market恢复只发布实际证据。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-12-T01 · V-19 / X-22 | 多symbol/BNB、同源多窗口、不同实际预算窗并发出站；取消/限制与准入竞态 | 同真实作用域共享额度且全部适用窗通过，发送前一次占用，封口后不新交接，未知不退；不能换Key/host绕。 |
| MK-12-T02 · V-19 / X-22 | 单页超时/失败，3次/12s/1s及2s/45s、总预算提前耗尽、429/418/Retry-After | 原剩余次数及截止生效，较早取消/源/资源优先；不换键循环；普通超时非永久禁令，期限不明且有证限制才WAIT_UNCERTAIN。 |
| MK-12-T03 · V-19 | 多项限制乱序写、已知期限与未知同存、普通成功、RESUME、时钟不可证；真实PG竞争 | 先禁后保存，允许条件取交集，不缩等待、不误清未知或本人暂停，DB不可读禁出站。 |
| MK-12-T04 · V-19 | 收到限制后控制写失败/COMMIT未知，断电前未持久Retry-After，冷启动多个预算窗 | 保限制查原身份，旧正常行不放行；各窗零可用等完整窗口，明确断电丢证边界，不能宣称恢复未存限制。 |
| MK-12-T05 · V-19 / X-22 | 重连1/2/4/8/16/30s及正抖动；close/abort总12s、旧socket/重连任务/回调未证结束，另一消费者到达 | 真实预算/限制优先；唯一兼容活动订阅，未证FAULTED不并开，旧代次不发布；无需每N次人为确认。 |
| MK-12-T06 · V-02/13/19/20 / X-07/10/22/26 | 历史实时接缝、断流/缓冲溢出、1s达3s/15m达6s无合法更新、重复/心跳及重启 | 准确缺口/陈旧及独立可信历史，后到不倒补；连接恢复不刷新真实成交年龄、不自动复活耗尽历史或正式交易资格。 |
| MK-12-T07 · V-12/13/19 / F05-N08 | 多symbol实时、历史分页、数据集解码、连接/SSE与资源竞争，真实故障注入 | 实测总资源、延迟、关闭及恢复证据；实时必要业务优先，历史受控等待/降速，不删正式依据、跳轮/秒或降低精度。 |

---

<a id="verification"></a>
## 迁移与待验（M02 自检入口）

本稿六项功能，不新增 A/B 类决议；C 类设计：合并状态视图、以只读可验证共享影响依据承接既有确认、不新增预览接口；区分来源实际作用域/流/工作/消费者，补足 cancelWork 候选 Java 方法；共享在途与新数据集真实本次获取分开；出站准入与取消/限制按真实短资源协调。保持 CHART 原六个HTTP/SSE入口和 INPUT 固定交付语义；M04 已统一 Java 签名、需求和工作 DTO。Market 至此共有候选9个HTTP入口（含SSE），MK-07～09 是本稿三项，MK-10～12 内部能力不额外HTTP。

| 原 RW01 verify-market-source | 本稿承接 |
| --- | --- |
| 第1项：满/空/短页、跨归档、部分失败 | MK-11-T03/T06、MK-12-T02 |
| 第2项：单页3次/12s/1s与2s/45s、429/418 | MK-11-T06、MK-12-T01/T02 |
| 第3项：旧连接close/abort、唯一订阅、暂停、冷启动 | MK-08-T03、MK-10-T03、MK-12-T04/T05 |
| 第4项：限制保存失败、未知、乱序及断电 | MK-08-T04、MK-12-T03/T04 |
| 第5项：REAL/Shadow/图表共享、其他symbol、非活动需求及关闭 | MK-07-T01/T02、MK-10-T01/T02/T04 |
| 第6项：两页同缺段、原键、取消释放、重挂与重试 | MK-10-T02/T03、MK-11-T02/T04/T06 |
| 第7项：来源控制确认、作用域、安全、ACK丢失 | MK-08-T01～05、MK-09-T01/T02 |

D 类开放：真实来源端点/能力、时间单位/精度、真实限额及多作用域映射、有限预算和并发准入、原控制/回执事务与未知恢复、冷启动/断电未存限制边界、旧transport/回调封闭、实时历史接缝、实际资源和延迟、共享影响确认的准确一致性与会话安全。R06全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、B-03及其他原V/X/NOTE/B/N均保留（[原待验][notes]）；工程用例未执行。原7项来源验收在本稿映射，全部用例行保留；联合覆盖见 [Market README](README.md#verification)。后续编制及授权见 [WORKFLOW](../../06-WORKFLOW.md#checkpoint)。

[PRICE](PRICE.md#functions) 主定义当前真实成交、真实执行报价、公共BNB三用途、价格失效/可靠更正及最终复核政策。MK-07 显示字段不替代正式证据，MK-12 的来源能力/准入/限制不得被价格获取另起预算池。P03/P04及共同模拟、真实账户保护责任保持，不启动后续批次。

[返回功能目录](#functions) · [CHART](CHART.md#functions) · [INPUT](INPUT.md#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[security]: ../../02-SYSTEM.md#security
[http]: ../../02-SYSTEM.md#http-contract
[coordination]: ../../02-SYSTEM.md#coordination
[resources]: ../../02-SYSTEM.md#resources
[source-table]: ../../03-DATABASE.md#table-market-source-control
[issue-table]: ../../03-DATABASE.md#table-market-quality-issue
[price]: PRICE.md#price-api
[notes]: ../../04-DEVELOPMENT.md#decision-verification

<a id="simulation-rules"></a>
## MK-12 附属｜模拟固定公开规则的实际准备及读取

公开签名及DTO由[INPUT](INPUT.md#simulation-rule-types)唯一列出。BT-10/SH-02均使用此能力，不增加Market HTTP、账户或私有费用输入。

仅受保护后端明确调用者可prepare；无独立HTTP、真实账户或私有费率依赖。复用MarketSourceAdapter.capabilities/fetchPage和BudgetPermit的公开出站边界：SourcePageRequest增加有区别的PUBLIC_SPOT_RULES用途，准确symbol/原工作尝试/源映射，非行情页时无Range，不伪造1s/15m根；实际公开规则来源（原已批准exchangeInfo等）由适配器验证真实schema、范围、返回字段、预算作用域及来源单位。门外取得实际公开响应、无损归一及核模型适用性；不足则给准确Reason，禁止填默认规则、假设任意费用单位或借私有myFilters/commission。只有真实原工作内可靠证据齐全才发布不可变RuleBasis临时结果；与来源控制/工作代次竞争按MK-12原顺序、出站一次预算，取消封后不发、旧响应不覆盖新用途结果。GET/readSimulationRules纯只读，release(DemandKey)原方法只释自有规则需求，保其他兼容工作；结果失效不自动下载。固定任务确认在原事务中核完整有证规则及实际适用性；临时引用不能代持久固定内容，Backtest保存完整原值/版本/证据后可释放，不需执行中再次读Market当前规则。临时工作不建永久表；实际sourceKey/URL/权重、精度映射、动态filter适用与真实性均D类，不凭文档宣称已验证。

| 增补验收（保MK原行） | 输入 | 预期 |
| --- | --- | --- |
| MK-12-BT-T01 | 无账户、同symbol真实公开规则/单位证据、缺证反例 | 公共原预算/来源，真实值与适用性；缺证不默认或私有取数。 |
| MK-12-BT-T02 | 临时规则工作重复/取消/来源限制/读后内容改变 | 同原工作、只读、正确封闭、固定任务保实际原规则；不造行情根或永久规则平台。 |

全部增补验收NOT_EXECUTED。

### Shadow实际需求和资源

仅真实已登记scope及实际合法消费者可读取[实时发布诊断头与CUTOFF_ONLY](INPUT.md#shadow-live-fixation)，各消费者的DemandKey、实际固定引用和游标互不授予权限；普通GET及诊断不prepare或取源。共享不可变发布内容，不共享可变运行状态、实际需求或独立资源授权；沿原有界共同预算，不创建逐轮任务/永久规则缓存。实际终结只释放目标自有需求，原必要证据及其他消费者不变。
