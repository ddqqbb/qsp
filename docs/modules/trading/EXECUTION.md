# Trading｜原请求、接纳及真实执行

> P03-MIG-5 正式迁入：本文为trading正式设计正文。原J01～J10批次题注、当时授权状态、自检和NOTE为历史记录，不是当前授权；J04 A-01方案B及J09 A-01（新targetCapacity正整数最小1、旧值不静默改写）等已确认规则不因历史待核措辞重新开启。原实际字段表示、历史兼容、全部安全、留存、责任及技术待验保持，以实际功能条款、[共同设计](../../02-SYSTEM.md)、[唯一DATABASE](../../03-DATABASE.md)及[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)为准。P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`；全部工程NOT_EXECUTED。 P04适用合同及增补已正式合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；原P01～P03批准基线保持。

> P03 J07-1 DOCS_ONLY；父基线 5bb5d3ac（历史出处：`ddqqbb/qsp@5bb5d3acf67f217c5960c43d35df09c91c55f32b`）。Human已认可J01～J06整体、J06各批NOTE、J07前置PASS_WITH_NOTES、J07-PRE-N01～08及四批路线；本批仅TR-13 R05止损接管实际执行。保J08真实来源获取公开接缝及全部技术待验。非正式迁移、独立审核、工程通过或真实交易授权。

<a id="functions"></a>

## 功能目录

| 功能 | 实际入口 |
| --- | --- |
| [TR-05 原意图、原请求及T-ACCEPT](#tr-05) | Trading内部 acceptOriginalRequest / readAcceptanceOutcome（原接纳及原结果读取职责） |
| [PF-38 原接纳事务参与](../portfolio/CAPITAL.md#pf-38) | PortfolioOrderAcceptanceApi.reserveForAcceptance（同库原事务唯一参与；Portfolio主定义） |
| [TR-06 自动买入LIMIT IOC](#tr-06) | Trading内部 prepareAutoBuy / recheckFixedBuy |
| [TR-07 自动退出LIMIT GTC](#tr-07) | Trading内部 prepareAutoExit / recheckFixedExit |
| [TR-08 唯一真实出口与Claim/Permit](#tr-08) | Trading内部 executeOriginalOnce / claimOriginal / handoffOnce |
| [TR-09 真实传输、结果及T-RECEIPT](#tr-09) | Trading内部 prepareTransmission / receiveOriginalResult（同TR-08唯一出口） |
| [TR-10 人工卖出预览与确认](#tr-10) | POST /api/trading/runs/{purpose}/{businessRunId}/manual-exit/preview；POST 同前缀/manual-exit |
| [TR-11 准确单张取消与独立安全撤核](#tr-11) | POST /api/trading/runs/{purpose}/{businessRunId}/orders/{orderRef}/cancel/preview；POST 同订单/cancel；内部 registerOriginalCancel / prepareOriginalSafetyCancel |
| [TR-12 原责任关闭及有界核查](#tr-12) | Trading内部 recoverOriginalOutcome / prepareResponsibilityClosure / closeOriginalResponsibility（原事实及经济交付语义） |
| [TR-13 R05止损接管实际执行](#tr-13) | Trading内部 prepareTakeover / executeOriginalTakeover / recheckRegisteredTakeover（复用原取消与关闭） |

J06-1～3无新增HTTP/SSE或Trading公开Java组；J06-4 TR-10～11已完成四个候选本人预览/确认HTTP（原已确认操作的实际入口），J06-5 TR-12及J06整体收口已认可；J07-1 TR-13不新增HTTP/SSE或公开Java组，后续TR-14～17共同模拟已按J07独立授权编制，现行见 [共同模拟](SIMULATION.md#functions)。原[FACTS TR-01～04](FACTS.md#tr-01)唯一事实、费用、归并与待交主定义，不改写。原[PortfolioDecisionInput PF-33～37](../portfolio/DECISION-INPUT.md#functions)一组五方法保持；J06-1已完成Portfolio原资金写入参与一组一方法，不是第六个经济输入方法；J06-2～5及J07-1不增公开Java方法。

依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、原N1固定V3（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md`；现行：[Trading/EXECUTION n1-boundary](#n1-boundary)、[Trading/EXECUTION tr-08](#tr-08)、[Trading/EXECUTION tr-09](#tr-09)）、[R03](../../01-INDEX.md#joint-control)、[R05](../../01-INDEX.md#joint-stop-loss)、[R09](../../01-INDEX.md#joint-profit)、[R10](../../01-INDEX.md#joint-contract-navigation)、[J04](../strategy/TAKE-PROFIT.md#st-41)。V3单活动REAL改为R10每symbol独立活动周期，全程序真实出口和共同门仍唯一；STOP/ONLY_NEW专属撤单已取消，原安全撤核、本人单撤及R05接管独立。原N1四层防线保持，实际Claim/Permit/发送H由TR-08/09主定义；文档不制造真实发送资格。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-05"></a>

## TR-05 原意图、原请求及T-ACCEPT

**acceptOriginalRequest(AcceptanceInput) → AcceptanceReceipt（Trading内部逻辑入口）**：将原可靠Candidate或本人原合法确认，按准确实际用途一次固定原意图/请求，并与[PF-38](../portfolio/CAPITAL.md#pf-38)唯一经济资源参与同一可靠事务。读取原结果为内部readAcceptanceOutcome；不是新公开API、订单队列、领取租约或Strategy候选消费写接口。

### 1. 稳定身份及固定原内容

| 对象 | 必须保存的实际身份/条件 |
| --- | --- |
| AcceptanceKey | scope=(purpose,businessRunId)，来源恰一：原candidateId或本人manualOperationId；两类键分别唯一，来源类型不可互换；symbol、原业务域及REAL稳定账户/交易所/环境必须一致。BT准确子运行，不以父任务代替。 |
| Intent | intentId、AcceptanceKey、准确原source/round/subject或本人操作/确认、原scope/symbol、实际kind、固定授权/必要原经济及原关联；同原来源只能有一个接纳意图。 |
| OriginalRequest | requestId、唯一intentId、原scope/symbol、实际side/kind、LIMIT与IOC/GTC、精确price/quantity、真实网格/规则、原固定业务正文及payloadHash/版本、原授权/原配置、原资源关联与实际依赖。REAL额外固定exchange/environment/stableAccountIdentity/clientOrderId；模拟只用自身固定模型/合法原请求身份，无真实凭据及Claim。 |
| OriginalBuyRef | 新自动买入原Candidate→唯一logicalBuyId、冻结B、原买入快照或BT固定子运行内容、原轮初本金及真实机会依据、原一份reservation。原冻结B不等于actualQuote，接纳不产生Fill。 |
| OriginalSellRef | 自动退出准确单share/logicalBuy、原买入依据及本次固定卖出快照/BT固定配置、完整Q/C/q及原B、实际固定价/数量/原T_eff或F_eff或固定S、适用H/计划/有效trigger及必要原证明。人工仅实际本人选定的合法份额/数量归属与原确认，不虚造自动Candidate或盈利门槛；实际选择粒度及确认合同J06-4。 |
| AcceptanceReceipt | 原AcceptanceKey、原不可变来源内容/确认摘要、intentId/requestId、原量价/授权/原预占引用、适用logicalBuyId、真实原提交结果/证据及原依赖修订；已成原结果不随后来状态改写。 |

原Candidate实际内容按[ST-48/50](../strategy/EVALUATION.md#evaluation-api-contract)固定，不能从最新配置重新造同名候选。真实订单/Fill/fee后续沿TR-01～04归入原身份，外部人工事实无QSP关联时不虚造原intent；疑似QSP原请求未知不冒充外单。

**稳定原业务正文**用版本化规范无损序列化及payloadHash（辅助完整性核查），保存实际字段或可靠不可变引用；不靠hash单独证明身份或等价。原真实语义包含数量、价格、订单类型、有效期类型、实际STP条件、账户/环境/symbol及原授权关联；clientOrderId固定一次，满足实际来源约束及同账户环境终身不复用。候选实现以原request稳定身份的合法编码或有证不可复用原分配配合DB唯一性为基础，碰撞/格式未证则受限，不截短猜唯一。生成拟ID不代表已接纳；真实旧已提交或可能已发送身份不得换ID；旧周期删除仍需原不可复用和迟到辨认证据（E05/J09）。真实字段长度/字符集、DB唯一约束及历史安全释放仍待工程，不先写死未经验证的交易所限制。签名时间、短期凭据/传输材料不是可改变原业务正文或重领发送的理由；原签名/适配设计按 [AC-03受保护材料](../account/SECURITY.md#signing-material)、[TR-08](#tr-08)、[TR-09](#tr-09)，实际适配及真实来源能力仍待工程验证，秘密不保存到原请求、日志、回执或前端。

幂等分两层：同AcceptanceKey同原不可变来源/确认内容查原结果，不重新定价或预占；原来源内容冲突、已经固定的原请求被要求改量价/授权，拒CONFLICT，不覆盖。两个正常自动消费者在接纳前独立准备不同实际合法报价，不代表两个新原意图；原键排他下只允许第一个可靠原结果固定业务正文，另一路返回该原结果（若源不一致则冲突），不能把失败竞争的临时拟价当已经固定请求。本人明确确认的量价/选择是原来源内容，变化须按原预览/确认规则处理，不借同键改确认。接纳成功回执与后续发送/订单状态分开；原成功结果重读即使候选后来过期、订单已终结也不产生新许可。

<a id="acceptance-input"></a>

### 2. 实际输入输出与当前性

| AcceptanceInput逻辑字段 | 必要语义 |
| --- | --- |
| source / identity | 原AcceptanceKey及可靠原CandidateView或真实本人确认、准确scope/symbol/实际动作/业务时钟、原不可变内容与版本/原关联。自动路径不接受前端任填交易信号；本人实际预览确认见 [TR-10](#tr-10)。 |
| preparedRequest | 门外准备的原合法kind、side、完整精确量价/网格/规则、拟稳定原请求身份及原授权/实际保护证明；真实合法报价/全量计算细节J06-2，不得传未证值作为合格准备。 |
| strategyBasis | 原固定配置、策略原可靠结果及实际时效/控制/执行/应用/绑定/状态，自动BUY原六机会复核的当前事实/原本笔映射；实际owner公开核查，不读取Strategy私表。人工不套自动门槛但独立客观保护及原锁/授权适用。 |
| economicBasis | PF-33/34所需实际经济及完整责任/资源、PF-35/36适用纯计算结果及原目标、原轮初本金、两层资金与容量/费用/原占用、PF-37准确DecisionDependency及已准备证据。 |
| accountMarketBasis | REAL实际Account身份/绑定/credential/来源/权限/fee/filters/实际影响，Market实际用途/时效/质量、原交易规则及反向单/STP；不在门内取网。具体公开来源及适配设计见 [Account/SECURITY ac-03](../account/SECURITY.md#ac-03)、[Account/SOURCE ac-04](../account/SOURCE.md#ac-04)、[Account/SOURCE ac-05](../account/SOURCE.md#ac-05)、[Trading/EXECUTION tr-08](#tr-08)、[Trading/EXECUTION tr-09](#tr-09)；实际来源或适配缺证限制。模拟只固定自身合法条件，不传真实账户/密钥/BNB。 |

| AcceptanceReceipt逻辑结果 | 含义 |
| --- | --- |
| ACCEPTED / ALREADY_ACCEPTED | 原T-ACCEPT可靠已成；后者返回同一原映射/原固定内容/回执，不增加预占或容量。无发送事实承诺。 |
| REJECTED / STALE_INPUT / CONFLICT | 实际已证准入不合格、必要依赖变化或原内容冲突；准确原因/范围。仅当可靠证明原接纳未成立才以未接纳表述；无原业务预占半成。 |
| RESULT_UNKNOWN / 依赖受限 | 原提交/映射/证据未知，保原身份、可能责任及受影响范围；不是已失败或可换键重做。若仅准备缺证且可靠未有接纳，则按实际UNKNOWN原因拒新动作，不虚构提交未知。 |

沿SYSTEM共同HTTP/Reason语义组织，不为内部结果新建持久状态机。原回执以实际可靠原事务为权威，不以调用内PF-38返回、SSE、缓存、单个intent行或HTTP200冒充完整提交。只读原结果无外部获取、发撤、经济修补、预占及恢复写。

<a id="acceptance-owners"></a>

### 3. 原五项经济输入及各owner闭环

| 实际职责 | 原公开调用与保护 |
| --- | --- |
| Strategy | [StrategyEvaluationApi](../strategy/EVALUATION.md#evaluation-api-contract) readCandidate/readEligibleCandidates只读可靠候选；recheckStrategyBasis核原固定策略依据、recheckOpportunities核原BUY六机会实际当前结果；不重跑正式轮、补H或生成新信号，不增加候选消费写方法。 |
| Portfolio读取 | [PF-33](../portfolio/DECISION-INPUT.md#pf-33) ACTION_RECHECK准确原动作/完整必要资源；PF-34仅原应用真实选择相关语义，非所有订单强制另读。 |
| Portfolio纯计算 | [PF-35/36](../portfolio/DECISION-INPUT.md#pure-calculation)按真实退出用途复用，固定目标/实际量价、全部情景及精确比较；不是接纳/发送许可。 |
| Portfolio当前性 | [PF-37](../portfolio/DECISION-INPUT.md#pf-37)核真实经济依赖、完整资源、影响及实际时效；CURRENT仅证依据/真实限制仍适用，正向接纳必要分量还须全部可信且实际资格满足。 |
| Portfolio写入参与 | [PF-38](../portfolio/CAPITAL.md#pf-38)在同一T-ACCEPT事务内按原PF-10/12确定唯一预占及适用logicalBuy/容量，保存P自身修订/证据；不独立提交、反查Trading或改原请求。 |
| Account / Market | Account原[readImpact](../account/SOURCE.md#ac-01)及 [Account/SOURCE ac-04](../account/SOURCE.md#ac-04)、[Account/SOURCE ac-05](../account/SOURCE.md#ac-05)、[Account/SECURITY ac-03](../account/SECURITY.md#ac-03) 实际合法来源/权限；Market[价格/质量短门](../market/PRICE.md#price-interlock)；Trading核自身原请求/事实、适用真实filters/STP与客观禁写，不把经济读取成功当账户可写。 |

原T-PAGE、T-MERGE/PF-02、T-ECON及准确ACK无放行空窗；新接纳本身产生实际占用/容量/原责任及相关依赖头，应在T-ACCEPT可靠成立时立即可证，不能靠后续通知或另一个T-ECON补预占。真实Fill/fee仍走原TR-03/PF-03，不将接纳虚构成经济Fill或成交应用。Strategy通过原公开经济/责任投影获卖出冻结依据；占用先成立而Strategy尚未更新状态时，依旧basis的新H观察/新候选必须受限，不要求Portfolio写Strategy表。当前性、阶段及状态由Strategy沿原ST-49/ST-13处理，不等SSE通知，不把接纳作H清零/新阶段依据。

### 4. 实际订单及授权界限（后续分批展开量价/人工细节）

| 原种类 | T-ACCEPT必须承接的原合同 |
| --- | --- |
| AUTO_BUY | LIMIT IOC，固定原足额B、原买配置/轮初资金、新容量及当前六机会；真实合法ask向下tick、数量按B/价向下step，实际量价/filters/支付全部满足。不得缩B、借盈利、另设常规USDT买费预占或BNB硬预占。J06-2详细。 |
| AUTO_EXIT · FIXED/TRAILING | LIMIT GTC、单合格完整share的全量q、完整C含尾量、原T_eff/F_eff；PF-36求有证最低价与合法bid/模拟参考取高、向上tick，PF-35实际最终价全情景精确复核。不可缩量、拆单、取A/line或降门槛；不等于真实成交。J06-2详细。 |
| AUTO_EXIT · STOP_LOSS | LIMIT GTC、原真实固定S及完整q、有效计划/trigger，H01不以普通估值超L单独拒绝，不取高bid；共同费用/支付/量价/执行条件必须证。原止盈仍有未清责任不得新建重叠止损；R05接管是另一个原取消/本地封闭操作，可靠清结后新合法轮。J06-2/J07详细。 |
| MANUAL_EXIT | 本人确认LIMIT GTC、允许亏损、实际合法选定量/归属及原费用/占用/客观保护；低价提醒与仅提醒参考缺证本次专门确认沿 [现行本人提醒合同](#manual-warning)，不能替代实际必需保护。实际预览/确认/人工优先见 [Trading/EXECUTION tr-10](#tr-10)、[Trading/EXECUTION manual-conflict](#manual-conflict)，不因此提前启用。 |
| CANCEL / 接管建议 | 不按新订单T-ACCEPT预占：原CancelOperation单独登记、本人/独立安全撤核/R05各自原授权；不建替代订单或新卖出预占。J06-4/J07明确原取消登记。 |

原同份额至多一项未结自动退出，已接纳、可能发送、活动、撤中和未知均计入。不同实际份额的独立退出仍需资源不重叠有证；人工量价不能覆盖他单占用。原R03 RUN/PAUSED+独立方向/逐运行恢复，暂停/关卖/关买及实际客观限制按各自原动作核；不恢复STOP/ONLY_NEW、四项已删风险限额或全局用户开关。普通重启不新发/撤；结束REAL E05不新增旧周期发撤。模拟共用原接纳原子性但只虚拟资金及实际固定模型/历史钟，不调用真实账户、OS锁/REAL门、真实Claim/Permit/H；模拟建单/观察在J07/P04。

<a id="acceptance-transaction"></a>

### 5. 原T-ACCEPT处理及事务全序

1. 在门外按实际后端原合法触发有界取得原可靠候选或本人合法确认；先辨认原AcceptanceKey、是否已有可靠原结果或未决。原列表是只读建议，不领取租约、不标记Strategy已消费。准备原实际动作/合法时钟、精确量价及真实授权、依赖集合/前态、原资金和资源、适用机会/原费用/保护及各owner当前证据；使用PF-33等按需批读，必要纯计算门外。原实际必需缺证、整体未知或资源不足不准备虚构合法请求。对原已可靠接纳先读原回执而非按后来价格重做，禁止因重读触发发送。
2. 真正新接纳按[SYSTEM](../../02-SYSTEM.md#coordination)原全序：REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account来源/影响→Trading原请求/事实→Portfolio公共及运行资本（稳定身份全序）→logicalBuy/share/application/flow。模拟自身原操作/控制/事实/虚拟资源同向等价，不取REAL门。Trading为外层事务编排者，各owner只持自身资源/写自身数据；缺前序、集合变化或无法短时取得必要保护退出重取，不持后序锁补前序、不持共同门长时间等事务或网络。实际同库事务传播及DB锁留工程验证。
3. 在适用新READ COMMITTED视图及原排他下核原唯一来源及完整原子结果；同原键可靠已成直接复用，异内容冲突、原未决不做新效果。仅确知尚无可靠接纳且当前原合法路径可执行、必要旧竞争路径受实际栅栏保护才继续。最终复核Strategy原候选/实际控制/执行/绑定/时效与原机会（按实际需要）、Account/Trading原事实/待交/来源、Market实际头及自然到期、PF-37真实经济/资源依赖、PF-10两层足额、PF-12真正新买容量与原轮初B、实际完整量价/费用/filters/STP及所有必要授权。准备好的结论失效退出原操作门外重取；不在门内重新求价、分页、重新计算机会或修改原候选。REAL/Shadow最迟下一原评估点严格前，漏轮不延长；BT按固定历史位置。已表达局部缺证不授相应新接纳。
4. 原同一短事务写入Trading原intent/OriginalRequest、准确原来源唯一映射、固定业务正文及原保护/依赖引用；经PF-38以原request及实际资源需求参加同事务，建立唯一reservation、适用新logicalBuy及冻结B/容量、P自身真实责任与相关修订/影响和必要P参与结果；保存Trading原接纳回执及自身原责任修订。实际FK/插入顺序可按原约束实现，不改变原子集合；任何一步失败或PF-38非成功都不得发布/提交半个接纳，标记整个外层回滚。PF-38返回仅事务内暂定结果，不得直接通知成功或启动真实出口。没有独立Candidate消费事务；Trading原唯一映射就是接纳防重权威。
5. 仅原外层T-ACCEPT可靠成立后，发布原回执及真实原占用/容量/责任；后续真实发送仍须原N1完整保护，接纳没有Claim/Permit、外部调用及实际成交。P自身原头同提交，不能出现Trading可靠已占而经济读仍有证无占。适用新失效/控制先可靠成立时拒旧接纳；接纳先可靠成立后原量价、快照及授权保留但新发送独立复核，不回滚真实接纳；H若未发生仅有证封闭/未交接才释放确定未用。时钟/短门/COMMIT真实线性化必须工程验证，不能只用事务开始时间证明时效。未证原结果按下一节。
6. T-ACCEPT本节不执行T-CLAIM/实际发送H、不建自动补发或等待新行情的任务平台。现行 [Trading/EXECUTION tr-08](#tr-08)、[Trading/EXECUTION tr-09](#tr-09) 继续原OS排他、共同门、唯一Claim及同一明确成功调用的OneShotPermit、实际不可撤回路径和T-RECEIPT；原请求在此之前已固定，后续不得重新取价或生成第二身份。后续已接纳的本笔按PF-37有证ownReservationIncluded及原容量规则重核（不是第二接纳）；相关变化仍核自身保护。读取/失败/重启无自动补发许可。

<a id="acceptance-recovery"></a>

### 6. 原接纳未知及可靠责任

- 同原AcceptanceKey同源内容复用原实际结果，异内容冲突。外层提交未知、P参与已返回但T回执未证、DB不可读时保准确原键和可能占用/容量/相关影响；不生成第二intent/request、预占、Claim或发单。不能可靠保存新保护时拒依赖新增动作，真实已成事实继续。
- 依[共同未知](../../02-SYSTEM.md#operation-recovery)取得与原写相同原操作/实际资源排他，等待旧事务可靠结束（不得长占全程序门），新RC核完整原intent/request/P唯一预占、适用logicalBuy/容量、原回执及原事实。若已可靠成功返回原结果，不根据后来已消费/释放否定原接纳；同一实际原结果需可追溯历史依据。发现原子集合不一致属于重要异常，保可能责任/证据，不能补半个预占以假造成功。
- 仅可靠证明原未生效且封闭全部旧迟到写/发送路径时，才沿原合法边界收口；若仍属当前同一合法原接纳且具备有效原授权，可按原键继续原事务，不借未知重开旧失效Candidate、不续原时效、不自动恢复发送。普通重启看到已接纳无Claim也不自动补发；N1已可能发送的原责任绝不另键。未交接、明确未受理、可能已发、已受理须有各自可靠证明；查无/404/空活动单/超时/日志缺失不证明未发生。
- 实际已经发生的订单/Fill/费用/迟到经济继续TR-01～04/PF-03按原根交付，旧ACK不清新pending。可靠未用释放沿PF-10/13原实际闭包及J06-5（必要事实与经济同原责任处理），不暴露任意releaseReservation，不先释放再补证；订单终态不等费用/容量核清。J04卖出占用冻结/实际闭包及独立锁保持。E05旧周期保真实公共影响和不可复用身份，不复活原出口。

数据复用DATABASE原Intent/OriginalRequest/Reservation/LogicalBuy及原回执/修订；不增独立接纳任务、消费队列、Claim租约、第二预占或表。普通候选预筛/只读查询不扩大持久化、网络或恢复；原必要不可变快照、关键轮、实际量价/授权/费用证明与回执可可靠引用，不每订单复制完整策略配置，不仅存hash。原clientOrderId永久不复用按 [DATABASE原请求](../../03-DATABASE.md#table-trading-request)、[TR-08](#tr-08)、[TR-26清理](LIFECYCLE.md#tr-26)；物理组织、唯一约束/关系、真实旧库/清理与故障验证仍待实施及实际工程证据。

P06-F01：实际卖出原接纳（含后来零成交、撤销）在原T-ACCEPT同一可靠提交保真实原subject/实际生效边界及必要回执，按[TR-04](FACTS.md#share-handoff)为PF-14提供原时刻历史证据；同S scope/control早序及原T实际成员保护，相关实际管理证据未闭合不发依赖新动作。必要历史不得被当前终态、清理或活动单列表覆盖；原独立许可、N1及接纳/预占合同不变。

### 7. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-05-T01 · V-01/04/18 X-01/02 | 错scope/symbol/account、同裸ID、旧REAL、BT父任务 | 准确原身份/条件字段，不跨scope/伪造原关联，不启旧出口 |
| TR-05-T02 · V-04/05 X-01/03 | 未可靠正式轮、候选预筛/多消费者读取 | 无预占/订单/容量/消费写；只可靠原建议可准备接纳 |
| TR-05-T03 · V-04/05/06 X-03/27 | 同Candidate并发、拟量价不同、原源同内容 | 一原接纳映射/固定量价，失败竞争返回可靠原结果，无第二预占 |
| TR-05-T04 · V-01/05/18 X-02/03 | 同manualOperation异确认、原Candidate同键异内容/请求改价 | CONFLICT不覆盖；实际新确认依原规则，不换键绕未知 |
| TR-05-T05 · V-05/18/19 X-03/08 | 同账户环境clientOrderId碰撞、换Key、结束清理、拟ID | 原终身不复用，碰撞/证据不齐限制，拟ID非已接纳，真实约束待验 |
| TR-05-T06 · V-04/05/08 X-01/03 | intent/request/P参与/回执逐写点异常、外层回滚 | 全部原子，无孤儿预占/容量/请求，未证不发布成功 |
| TR-05-T07 · V-05/06/08 X-03/27 | 原T-ACCEPT成功ACK丢、后来消费/释放、同键重读 | 返回原固定回执，不二次占用/重价或发单 |
| TR-05-T08 · V-04/05/19 X-01/03 | COMMIT未知、锁超时、旧worker迟到、普通SELECT查无 | 原排他/新RC/封迟到核完整集合；未知保责任，不造第二键 |
| TR-05-T09 · V-04/06/08 X-01/27 | 原轮初不足后来回款、并发减资、空机会 | 不借后来资金、原两层资格及原容量；空机会非许可 |
| TR-05-T10 · V-03/05/06 X-03/06 | 实际机会变化、已接纳本笔及同价他笔 | 复用原六机会及真实映射；未接纳不预占、已接纳不重索容量 |
| TR-05-T11 · V-06/08/10 X-24/27 | 买IOC足额B、真实费未知、卖全量含尾量、模拟固定费 | 不缩B/q、不给不合格拟价接纳，不造真实模拟账户 |
| TR-05-T12 · V-05/10/20 X-03/24/26 | 止盈实际取高后精确不满足、错误价格用途、缺filters/STP | 不回低价/追价或猜默认，当前精确保护与真实规则必证 |
| TR-05-T13 · V-09/10/20 X-04/26/30 | 固定S普通估值超L、H02有效、支付缺证、接管建议 | 保原S/适用触发，必要当前保护限制；接管不预占新卖出 |
| TR-05-T14 · V-07/09/10 X-04/30 | 同share原卖接纳、未更新Strategy状态、第二卖候选 | 原占用可靠即冻结/限制旧依赖，不重叠预占，不写H或另建阶段 |
| TR-05-T15 · V-05/08/11 X-03/27 | T-PAGE/T-MERGE/P影响在先，T-ECON/ACK晚，真实无关影响 | 旧资格即时受限，准确已应用可证继续，原相关待交不丢 |
| TR-05-T16 · V-04/05/09 X-03/05 | 暂停/关方向/恢复、原应用变、接纳先后、过期等值 | 必要失效不越边界，已成原责任保留，不复活/改原请求或自动撤 |
| TR-05-T17 · V-04/05/08/19 X-03/27 | 两symbol争公共资源、集合变化、前序资源未取 | 统一真实门及全序，退出重取，不逆锁/门内大计算 |
| TR-05-T18 · V-05/07/09 X-03/04 | 本人/安全撤核/R05取消、人工预览部分量、客观禁写 | 独立授权、取消无新预占；未交接/未知原责任不被覆盖；无STOP |
| TR-05-T19 · V-05/08/17/19 X-03/08 | 接纳后无Claim重启、已可能H、未知取消/迟到Fill | 不自动补发、换键、猜释放；真实事实照归原根，E05不新增出口 |
| TR-05-T20 · V-12/13/15/18 X-07/31 | REAL/Shadow/BT接纳、普通GET/SSE/回执读取 | 模拟独立同语义原事务，真实私有调用/Claim/Permit/H为0；读无业务写/恢复/发送 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="execution-basis"></a>

## 共用自动订单准备及实际执行保护（TR-06/07）

Trading唯一组织可执行原量价、请求及实际执行保护；Strategy唯一拥有原正式判断/控制/H/计划/触发，Portfolio唯一拥有经济/资源及原完整P和最低价证明。复用[TR-05](#tr-05)、[PF-26～31](../portfolio/ECONOMICS.md#pf-26)、[PF-33～37](../portfolio/DECISION-INPUT.md#functions)及[PF-38](../portfolio/CAPITAL.md#pf-38)，不重新实现经济/机会/止损算法。以下内部职责名称不是新增公开接口或真实订单端点。

| 共用逻辑输入 | 必须实际内容 |
| --- | --- |
| AutoOrderInput | 原可靠CandidateView、准确scope/symbol/原round/subject/kind、固定买/卖配置与适用原授权、真实动作（新接纳或已接纳固定请求复核）、原业务时钟及截止；REAL稳定账户/环境，模拟真实子运行及固定模型。 |
| OrderRuleBasis | 实际symbol/base/quote、市场/交易状态、允许order type/timeInForce、真实价格/数量网格（原点及单位）与静态/动态filters、账户级限制、STP能力和原规则/来源/覆盖/修订/时效；每项明确适用/有证不适用/UNKNOWN，不设全交易对默认值。 |
| CurrentExecutionBasis | PF-33真实经济/资源/责任/费用覆盖，原PF-37实际依赖、必要Market真实用途证据、Account/Trading原事实/权限/影响、Strategy原控制/绑定/前态与候选有效性。按实际动作取字段，不把历史观察当当前执行。 |
| PreparedAutoOrder | 原准确身份、真实合法拟LIMIT及IOC/GTC、精确price/quantity/notional、原冻结B或完整q及保护目标/固定S、适用实际价格来源、完整收费/支付/规则/资源证明、真实依赖及Reason；仅门外准备结果，不含新接纳回执/Claim/Permit。 |
| FixedRequestCheck | 已可靠T-ACCEPT的原request/固定内容及原预占映射、实际新边界的必要证据/保护结果及当前性；不重新生成量价、改原授权、重建预占或授发送。 |

无损金额/时间及外部身份沿[DATABASE](../../03-DATABASE.md#data-semantics)。共用普通内部精确网格工具：实际价格网格 p=o+k×tick（tick>0、有证原点o）；向下/向上分别用精确floor/ceil求整数k，恰整tick不多移一格。原数量step向下语义以真实已证合法step倍数网格为前提；若来源不能证明该定义适用，不猜offset、不自行替换原PF-26数量合同。数量/价格序列化保持原合法无损值，不用double、展示小数位数或四舍五入代替tick/step。可证明静态不合格时准确拒绝，不用猜测补全价格域、费单位或平台能力。

<a id="execution-common-protection"></a>

### 共同真实执行条件

| 分量 | 真实检查及失败语义 |
| --- | --- |
| 账户、来源及原授权 | 实际稳定账户/环境、binding/credential及适用READ/TRADE、account.canTrade、symbol/交易状态与客观禁写；来源/权限独立有证。能读、曾成功或专属子账户不证明可写；模拟无真实凭据/Account。 |
| 数量/价格/金额及账户限制 | 实际适用静态价格范围/tick、数量范围/step、最小/最大notional、LIMIT IOC/GTC及实际动态价格/名义金额/账户订单数量等适用限制；仅采用真实规则证明（不是宣称所有交易对存在同一filter或已核平台端点）。动态参考及有效期独立核，不用真实成交R、BNB估值或旧close冒充必需规则参考。 |
| 原责任及STP | Trading核同准确账户/交易对的相关反向订单及未清/可能发送责任（含外单、遗留及其他实际来源），并核共享公共资产实际占用。实际冲突按原规则先限制，不自动撤改反向单；有证支持时显式EXPIRE_TAKER并核实际适用范围。能力/归属/反向单覆盖未证不假设默认STP或专属账户隔离可绕保护；STP仅为原保护，不能担保未来GTC作为maker的全部行为。STP阻止/过期数量不是Fill，不提前释放或计收益。 |
| 费用覆盖及支付 | 复用PF-27真实可达普通/BNB/混合及实际量化、额外费和有限上界。覆盖完整与可支付是不同结论；原规则/价格域/费资产/转换不明则限制，不能用理论费率、预计BNB价值或余额正值作支付证明。 |
| 两层资源与原事实 | PF-10真实运行/公共层、原归属/来源及L+R−I+D占用并集；不得重复扣本笔，也不能借其他运行/盈利/未分配或漏外单/遗留；T-PAGE、T-MERGE/PF-02、T-ECON实际影响及准确回执无空窗。新接纳用PF-38唯一预占，已接纳复核不用PF-38。 |
| 策略与风险 | 原Strategy recheckStrategyBasis及适用recheckOpportunities、当前控制/恢复/应用/绑定/状态/候选时效；独立NAV风险及人工锁按实际范围。不可借行情恢复、空机会或CURRENT恢复权限；不能用无关买入/H缺证一概阻独立可信退出。 |

原fees/filters/STP真实来源、精度、时序及能力为B-01/B-02/B-03与J08工程责任，未获得真实证明不启REAL。上表为实际需要的语义分量，不新增一组Account接口或来源端点，不通过试单、试撤验证。禁止MARKET/FOK/cancelReplace、自动追价/拆量/补单、批撤及STOP/ONLY_NEW旧专属撤单。真实适配、签名、限流及N1实际出口合同见 [Trading/EXECUTION tr-08](#tr-08)、[Trading/EXECUTION tr-09](#tr-09)；此处只组织业务所需固定值及证据。

### 原接纳及发送前复核共用路径

1. 门外取得准确原可靠候选、实际原需求及当前必要经济/市场/来源事实；已经接纳先取原回执及固定请求，不走新订单拟量价路径。Strategy实际原六机会及策略依据复核沿原[EvaluationApi](../strategy/EVALUATION.md#evaluation-api-contract)，不重跑正式轮、不补旧信号或H。按实际动作选择PF-33必要集合及PF-35/36纯计算；PF-34仍仅应用真实选择所需，不强制每笔订单调用全部五项。
2. 原T-ACCEPT只接受全部适用必要分量有证满足的PreparedAutoOrder。最终按TR-05原全序及PF-37真实依赖、各owner实际保护、原控制及实际时效短核，PF-38与原请求/唯一预占/容量及原回执同事务成立；CURRENT不代表实际资格TRUE。集合/必要依赖变化退出重取，门内不联网/分页/求解/重算大闭包。必要的失败/未知按真实Reason，不构造猜测价量。
3. 已接纳未H时只核固定请求原量价/授权/实际原经济及当前适用条件，重新取得当前必需实际事实、机会及费用/规则/支付依据；不再调用prepareAutoBuy/Exit生成新量价，不再占位或重复预占。本笔原已消费与未清责任、真实唯一映射、仅本笔预占变化例外沿PF-37；相关其他变化重新证明，不能用旧布尔值或改价绕过。新的风险/控制/授权/事实失效先成立则旧资格不能越H；已可靠失效的原候选/请求不因行情恢复或开关重开复活。
4. 原真实执行阶段继续J06-3唯一OS排他/REAL_WRITE_INTERLOCK/Claim/Permit/H，最终实际当前性及预算在原不可撤回边界合取。此处复核不是发送回执、不授第二次机会；真实H先发生保原可能已发责任。原H前有证未交接且全部迟到路径封闭后才处理确定未用，未知沿原键，J06-5完善关闭。已发生Fill及实际超预占照TR-01～04/PF-20～25真实应用，不因预计或保护不符而拒收。
5. 门外仅一次必要取数/批读和实际有证纯计算，可共享同用途/真实域/版本相同不可变规则/价格/收费证明；每笔实际原资源及经济独立。沿PF-29原4096工作单位候选及实际资源/时限，不重复调用绕预算或在门内求解。保真实原量价、目标、精确值/证明、原来源/修订/必要前态及回执随原关键轮/请求保存；不新增缓存平台、预定止盈价表、逐tick轨迹、发送任务表或自动重试队列。模拟独立固定模型、合法此前已知已完成1s参考及业务钟，原LIMIT量价/真实全成零成观察见 [Trading/SIMULATION tr-14](SIMULATION.md#tr-14)、[Trading/SIMULATION tr-15](SIMULATION.md#tr-15)，不取真实盘口/BNB/账户/Claim/Permit/H，不读未来秒。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-06"></a>

## TR-06 自动买入 LIMIT IOC 实际量价

**prepareAutoBuy(AutoOrderInput) → PreparedAutoOrder；recheckFixedBuy(OriginalRequest, CurrentExecutionBasis) → FixedRequestCheck**（Trading内部）。依据[BUY原接纳](../strategy/BUY.md#buy-acceptance-boundary)、[六机会复核](../strategy/EVALUATION.md#opportunity-recheck)、[PF-12/15](../portfolio/POSITION.md#pf-12)、[MK-19](../market/PRICE.md#mk-19)及原批准V3 Trading（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md`；现行：[Strategy/BUY buy-acceptance-boundary](../strategy/BUY.md#buy-acceptance-boundary)、[Portfolio/POSITION pf-12](../portfolio/POSITION.md#pf-12)、[Portfolio/CAPITAL pf-38-transaction](../portfolio/CAPITAL.md#pf-38-transaction)）。唯一新逻辑买入来源为原正式BUY_SLOT可靠Candidate；不为信号叶/机会单独建单。

### 1. 输入输出与实际价格

| 必要输入 | 实际含义 |
| --- | --- |
| originalBuyBasis | 原Candidate及原固定买入依据、原B>0、原轮初可信可周转本金/容量、原BUY_SLOT及真实机会和时效；后来的futureBudget不能替原B。 |
| actualReference | REAL有证EXECUTION_ASK正best ask a、真实市场/作用域、质量/时效及原适用政策；模拟真实SIMULATION_REFERENCE且只此前合法已知完成1s。正式R、旧close、bid不能替REAL ask；盘口时效独立待验，不套成交3s/BNB5s。 |
| resource/fee/rules | PF-33真实当前两层可用本金、来源/占用、完整容量集合、机会事实、实际费路径/支付与规则、适用风险/限制；复用共用输入。 |

输出固定拟BUY LIMIT IOC的价格p、毛数量n、名义金额N=p×n、原完整B及差额B−N、真实对齐/价格来源、实际费用/支付/原资格、原依赖；该差额只是拟订单未使用名义空间，不是已释放本金或实际回款。原T-ACCEPT必须预占完整B而非N。

<a id="buy-price-quantity"></a>

### 2. 精确量价及固定预算

1. 对真实有证参考a按原合法价格网格向下tick：p=o+floor((a−o)/tick)×tick，须0<p≤a，恰合法tick保持。使用实际正step计算毛买量 n=floor((B/p)/step)×step（精确整数商，避免先对B/p舍入），N=p×n≤B。n>0且全部实际必要合法量价及精度规则成立才继续。原B不因N略低于B、普通费用、最小/最大数量或资金不足而改变。
2. 如果p/n无法满足实际min/max价格、数量、notional或动态filters，准确受限；不把n向上对齐越B、不为minNotional提高p/n、为maxQty/maxNotional截小n、不另换价、拆单或自动缩B。真实可证合法新候选按原合法路径另判断，不增加本次自动寻找其它可下单量价的重试策略。对齐是原量价算法本身，不是资金不足时的缩单例外。
3. 原策略MIN_PRICE_GAP/NEARBY_MAX等实际价格机会仍使用[BUY原参考](../strategy/BUY.md#price-reference) 的真实best ask或合法模拟提交参考（不是对齐后的p、预计成交价、经济成本均价）；Trading把同一适用真实参考及当前OpportunityFacts交原recheckOpportunities，原本笔映射和实际时间窗按ST-50。未启用项不取独有事实。原接纳前尚无真实本笔容量/预占；本笔在原集合中按原身份恰计一次。
4. 原轮初资金须可信覆盖完整B，当前运行可周转本金及公共实际资源/归属独立覆盖完整B及实际原模型需要，真实新容量满足PF-12的count(A)<targetCapacity，其他原风险/控制/机会条件均满足；不要求本金≥B×target、不借轮中后来回款或盈利。J09 A-01合法新目标容量正整数≥1，拒0；原历史不静默改写，原已接纳/迟到责任及本笔保护独立。
5. 费用支付：按PF-27同一真实收费族及有证上界核实际买入毛数量和可能成交价/量、IOC可能partial/多Fill、正常基础资产扣费与公共BNB支付及有证混合。买费原币扣到账基础资产时核有证净到账/计费适用性；BNB支付核真实原币需求及公共实际能力，真实转换规则不能用预计USDT估值代替。普通路径有证且全部实际可达情景/支付保护齐全时BNB不足本身不单独拒绝；无证普通回退/费率/费币/混合或有限上界不放行。正常不另扣USDT买费、不从B预减费、不为BNB硬预占；若来源显示原正常模型外收费可能或适用性未证，限制新动作，已经发生的真实模型外费照存。模拟只原固定买费率/计费单位及全成零成模型，非真实费证明。
6. 示例（合成非真实交易规则）：B=1000、a=100.037、原点0、tick=0.01、step=0.001，则p=100.03，n=9.997，N=999.99991，差额0.00009；PF-38仍预占完整1000，不能按999.99991创建较小预占或把差额预先释放。若适用maxQty=9.9或minNotional=1000，原拟单不合格，不改n/p求另单。实际成交量/价/费用独立于该预计，不宣称IOC一定成交。

### 3. 可靠接纳后及实际成交

按共用路径交TR-05，PF-38在同一外层事务创建唯一logicalBuy、冻结B、唯一reservation/容量及回执。接纳前临时准备不占位；接纳后精确p/n、原B/配置、原请求及clientOrderId固定。发送前原六机会的合法当前now/实际必要参考及原事实重新核，已有原映射排除准确本笔，不排同价他笔；新的ask只是实际复核所需证据，不重做定价、不上调价格追成交、不重新按B/新价取数量。若原固定量价在当前实际必要保护下不合法则受限/按原尝试收口，不改原payload或重领。真实未清L3后续3/2或目标降低不单独撤销原接纳、不再申请容量；其它实际新事实仍核。

IOC零成/partial为原单真实结局，原价为限价不是实际必然成交价。只有实际Fill、费项/归属及可靠终结/未清责任完整证据才确定消费/释放；真实成交可能低于原限价，actualQuote按原真实事实，不用原名义N或预算B虚构成本/净量。原B1000只实际消费200且余责费用核清后释放确定未用800，不补买、不追价或自动开启下一笔。迟到更早firstFill修正当前真实机会而不改旧Candidate，真实超预占/异常费照存并保护实际影响。模拟实际成交按固定原限价及合法目标观察，不按更好价结算，不补观察或读未来秒；J07/P04定共同模型。

### 4. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-06-T01 · V-04/05/18 X-01/03 | 原可靠BUY_SLOT、错scope/未提交候选/源信号叶 | 仅合法原候选，未接纳无占位或订单 |
| TR-06-T02 · V-02/05/20 X-03/26 | ask有效、仅R/bid/旧close、错symbol、报价年龄未知 | 实际合法ask才准备REAL，不猜统一TTL |
| TR-06-T03 · V-06/10 X-24 | B1000 ask100.037 tick0.01 step0.001 | p100.03 n9.997 N999.99991，完整B1000预占 |
| TR-06-T04 · V-06/10 X-24 | 恰整tick/step、实际网格原点、极小或未证单位 | 精确floor/整数索引，不多减一格、猜offset或double |
| TR-06-T05 · V-06/10/20 X-24/26 | p/n=0、minNotional1000、maxQty9.9、动态限制 | 原拟单受限，不上调/缩量/另价/拆单 |
| TR-06-T06 · V-04/06/08 X-01/27 | 轮初不足后回款、当前两层不足、留存盈利 | 原足额B及两层独立核，不缩B或借后来资金 |
| TR-06-T07 · V-03/06 X-06 | ask与对齐p不同、价格机会边界 | 机会仍真实ask，复用原六机会算法，不用p替参考 |
| TR-06-T08 · V-03/05/06 X-03/06 | 已接纳映射与他笔同价、窗口/now变化 | 本笔准确一次，实际机会重核，不改旧Candidate |
| TR-06-T09 · V-06/07/20 X-24/26 | 普通买费/BNB及混合、真实量化/有限上界 | 全覆盖及原币支付，正常不另预占USDT费或BNB |
| TR-06-T10 · V-06/07/20 X-24/27 | BNB为0、普通回退已证/未证，模型外费 | 仅实际全覆盖可用，不猜0；真实异常费照存 |
| TR-06-T11 · V-05/06/08/20 X-03/27 | 同账户反向活动/未知原单、STP不明、外单 | 原共同保护，实际能力有证才显式STP，不自动撤改 |
| TR-06-T12 · V-05/06/08 X-03/27 | 同候选并发、PF-38失败、接纳与减资竞争 | 原T-ACCEPT原子及足额B/容量一次，不半成 |
| TR-06-T13 · V-05/06/08 X-03/27 | 已接纳B1000余400、目标2迟到3/2、新配置目标0 | 原本笔不重扣/申请，不因满撤L3；新配置最小1拒0，旧值历史兼容/实际表示待验 |
| TR-06-T14 · V-05/10/20 X-03/26 | 已固定p/n后ask变化、规则/费到期、当前机会失效 | 原量价不改，必要保护重核失败限制，不追价/重领 |
| TR-06-T15 · V-04/05/09/15 X-03/05 | 关买/暂停/恢复、下一计划点等值、H先 | 失效不复活；H先保责任，不倒推未发 |
| TR-06-T16 · V-06/07/08 X-04/27 | B1000：可靠零成交/零费且全部余责及旧路径核清；实际消费200且余责/费用核清；费用或余责未证；迟到/超预占/异常费 | 前两分支分别释放确定未用1000/800，已消费200不返还；未证只按实际已证未用范围及原关闭条件处理，不猜金额；迟到/异常真实事实及原差额/保护保持，不补买、不拒实际事实、不虚构净量或提前关闭容量 |
| TR-06-T17 · V-05/08/19 X-03/08 | Claim未成/未知、重启、响应丢失 | 不补发/另键，按原责任核；N1留J06-3 |
| TR-06-T18 · V-12/13/18/19 X-07/31 | Shadow/BT合法参考、未来秒/真实账户企图、GET | 固定独立模型与合法钟，真实调用/Claim/Permit/H为0，读取无写 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-07"></a>

## TR-07 自动退出 LIMIT GTC 实际量价及固定S

**prepareAutoExit(AutoOrderInput) → PreparedAutoOrder；recheckFixedExit(OriginalRequest, CurrentExecutionBasis) → FixedRequestCheck**（Trading内部）。实际一个合格完整旧share，依据[TAKE-PROFIT](../strategy/TAKE-PROFIT.md#execution-protection)、[ST-42～45](../strategy/STOP-LOSS.md#st-42)、[PF-26～31](../portfolio/ECONOMICS.md#pf-26)；Strategy原合法正式轮先判同share止损优先、实际止盈条件/控制，Trading不重新算H/触发。人工卖出及原取消见 [Trading/EXECUTION tr-10](#tr-10)、[Trading/EXECUTION tr-11](#tr-11)、[Trading/EXECUTION tr-13](#tr-13)，不套本自动全量规则。

### 1. 输入输出

| 必要输入 | 实际语义 |
| --- | --- |
| originalExitBasis | 原可靠EXIT(shareId)及实际exitKind（FIXED/TRAILING/STOP_LOSS）、原绑定/原买依据/完整原经济与原实际授权、适用原控制/时效、H/激活及回吐依据仅TRAILING、原止损优先/计划及有效trigger按实际需要。 |
| shareBasis | PF-33真实完整Q/C/q/尾量、原B（金额/原必要身份）、实际规则/费用/来源/占用/闭包及真实依赖，W仅实际STOP_PLAN等需要，非logicalBuy VWAP。 |
| protectionBasis | FIXED原T_eff、TRAILING原F_eff及同一实际basis的最低价证明；合法bid/模拟参考及实际固定价quoteExit证明；STOP_LOSS真实原固定S、L、W及完整原建立/当前适用证明，不把−L作为每次普通估值重核门槛。 |

输出原SELL LIMIT GTC、完整q及固定价p_order或S、原M0（T_eff/F_eff/−L）、原量价/原实际保护证明和各真实资源/限制/依赖；q=0或不满足一张完整合法单明确不可接纳，不以P可算冒执行资格。保原T/F或−L的精确目标、原固定量价及PF-32未来必要原范围依据，不为已生效原单使用当前新目标。

<a id="exit-profit-price"></a>

### 2. FIXED/TRAILING 自动止盈

1. 原合法Candidate须具有Strategy实际收益判断、控制及同份额止损优先结果。FIXED只原T，不要求H/A/F；TRAILING原合法激活/H/回吐及最低F，执行最低目标M=F_eff而非A_eff、回吐线或H。有效止损优先时不新接纳重叠止盈。H01/H02、原绑定及真实前态由Strategy原公开核查，Trading不以当前P重新生成信号。旧候选失效按原规则结束，不以最新行情复活。
2. 原PF-26：q=floor(Q/step)×step，尾量Q−q真实保留，P扣完整剩余C含尾量；使用原完整q，不按free/盈利不足/最大合法数量缩量，不拆单或提前结转尾量。原真实归属/必要费用未知或q=0受限；独立可证P与真实执行资格分开。原T-ACCEPT卖出占用即限制旧H依赖，Strategy依J04真实冻结/恢复，不由Trading或Portfolio写H。
3. 复用[PF-36 solvePrice](../portfolio/DECISION-INPUT.md#pf-36) 原同basis PROFIT_FLOOR目标及真实静态域，取有证最低p_min和真实合法EXECUTION_BID（模拟SIMULATION_REFERENCE）较高者：p_order=ceilGrid(max(p_min,bid))；实际tick原点/开闭、全部真实情景及精确最低性均证。当前正式R与执行bid分离；无合法bid不以R/close补。未证最低性或预算耗尽UNPROVEN而非无解，不用猜价。
4. 必须调用[PF-35 quoteExit](../portfolio/DECISION-INPUT.md#pf-35) 的真实FIXED_PRICE_CHECK，以同basis绑定实际p_order及原取高/对齐推导、必要原参考，完整全情景精确P_s(p_order)≥M才合格；不得只比较p_order≥p_min、显示利润或decimal-r01投影。所有实际全量静态/动态filters、真实费用/支付及原共同保护亦须齐全。非单调费反例（PF-29）：p_min100.00、bid100.01，P=0.81<M0.9，拒绝本次接纳，不回低价100、不另求更高价、不缩q或降低M。此原算法复用不增加第二保护价求解器。
5. 原真实费用正常卖费USDT或公共BNB，复用PF-27完整可达普通/混合/BNB及量化、同情景有限上界，P=min_s(q×p−u_s−V_s−C)。预计BNB费值使用MK-20真实适用当前价严格<5s；历史买费/实际费按MK-21历史原目标，不重估原历史费；有证无BNB依赖不强取。支付能力另核（包括真实原币费数量/转换），不能以有证P或BNB估值推出可支付。模型外真实事实照存；费用/来源不可信不猜0或放行。
6. 真正新接纳前使用PF-33真实所需完整份额及资源、PF-37当前性、TR-05/PF-38唯一预占；不重复当前已有卖出责任，多个独立share须不重叠可证。已接纳、尚未越H时复核原固定p_order/q及原M0，当前必要费用情景/精确保护在该固定价重核，不再solvePrice或按新bid取高、换T/F或重写量价。若旧请求实际必要依据已失效/费用或规则不满足，限制原发送，沿原未发/未知责任收口，后续新合法正式轮再判断；不按后来新目标给原请求补授权。

<a id="exit-fixed-stop"></a>

### 3. R05 固定S止损及有效触发

1. Strategy拥有原合法正式轮可靠提交的止损计划（PF-31最低经济S、静态校验、真实B/C/Q/q/W/L/原固定配置及证据）及原有效触发。原0<S<W、0<L<C及原价格精度成立；触发为当时合法R≤S且R<W，不要求必须从上穿越。H02有效触发可跨轮，仍须新合法原Candidate、实际控制/原时效/授权；原触发历史R的自然老化或当前价格回升不单独使触发失效。不得把旧Candidate有效期延长为触发期限。
2. Trading实际提交p=S、数量原完整q，LIMIT GTC，不取max(S,bid)、不跟随市价、无需为该固定S虚构独立bid参考；实际动态规则/执行保护若真实需要其他价格证据仍必须有证。固定S不得为了minNotional/最大价格/数量或动态条件移动、缩量或改市价。PF-31已在原建计划时先求经济最低S后核其他静态filters（非止盈静态搜索域）；当前静态/动态/真实资源暂不合格明确受限，核真实适用性，不强制重新定价。只有原basis实质失效且合法新建条件满足时由Strategy后续合法轮求新S；Trading不得自行建/改plan或重算L。
3. H01：普通基础资产/当前BNB估值变化、原已覆盖收费路径变化，保持原S及原建立证明，不因当前P(S)<−L单独禁止按原S执行；不得拿过去已合法建计划的BNB价冒充当前实际需要的支付/估值证据，也不要求旧历史建立价现在仍<5s。当前实际必要收费规则/适用路径、原币支付、完整量价、原责任、权限及真实filters/STP仍核；实质费用规则/原数量/成本/归属/精度等变化核原计划/授权是否失效。PF-35固定价用途可按需要提供数学诊断及真实依据，但不把新估值超L作为自动止损门槛。无关H/买入缺证不阻独立可信止损，真实共同缺证仍限制。
4. H02按原ST-44的准确失效边界：主暂停、关卖、原人工锁、全程序重启、实际绑定/计划实质失效、原有效触发/执行责任真正失效等按原具体规则核；关买本身不单独清触发。原止损候选普通受限或未接纳不等于原触发已失效；已成原卖出责任及事实不因触发后来失效自动撤改。有效触发不等交易许可，不以当前未再次触价拒原有效新候选，亦不补停机触发。所有新接纳及H前实际原控制/当前性/原执行资格仍核。
5. 同share原自动止盈仍占用时仅按R05原接管候选准备真实条件性替换可行性（假设准确同一原责任可可靠解除），不执行新STOP_LOSS T-ACCEPT、不再次占位。实际原固定S及完整q在真实条件下不可形成合法替换不盲撤。零成交可靠撤清且basis/授权仍适用可在后续合法新轮使用原S/触发；撤中partial真实经济实变先处理，原触发/计划适用性由Strategy核，不自动生成替代单。实际接管、取消与闭包见 [TR-13](#tr-13)，PF-32安全撤核及本人单撤独立。
6. 合成原夹具：B=C1000、Q=q10、W100、L20、费率0.001、tick0.01，原经济最低S98.10、P=-19.981；若minNotional990则q×S=981受限，不抬到99。已合法建立S之后，当前普通估值超L不单独失效；市场低于S可能长期不成交，不能改市价或追价以实现实际最大亏损保证。

### 4. 原生效订单及事实衔接

已可靠原T-ACCEPT固定原M0/p0/q0/原授权及经济范围，真实H后的普通行情、信号/H变化、切版、重启、部分成交不自动改单、撤单或另起保护价；真实GTC无任意本地到期（Candidate有效期只约束新接纳/发送，不取消已生效订单）。真实partial/fee按原Fill根结算，不逐Fill重算原限价或重启H阶段。实际原订单、占用及剩余责任可靠结束后，J04新经济basis及原合法正式轮决定新退出；不自动补卖或复用旧收益抵扣新目标。

PF-32仅可靠经济更正确切影响原授权时通过PF-33显式原责任投影按原整单M0、R_done/qr/Cr及可比费用/独立数量，PF-37核实际准备证据，Trading另核原单及取消权限；普通quoteExit当前全份额P不冒旧整单、solvePrice不重价旧订单。仅缺证/普通估值超L不是确证失效。实际独立安全撤核J06-4、R05接管J07，E05旧周期无自动出口。人工、外部订单不从此获得取消授权。真实回执/成交/费及影响沿TR-03/PF-03；已证未用释放与容量关闭依PF-10/13、J06-5，不因终态或取消ACK先释放。模拟固定原GTC、合法后续完成秒及原限价结算，J07/P04，不使用high/low推断或补停机成交。

### 5. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-07-T01 · V-04/10/18 X-01/24 | 错scope/份额/原绑定、未可靠EXIT、H缺证 | 准确原候选与授权，独立可信路径按需，不补信号 |
| TR-07-T02 · V-07/10 X-24 | Q0.010009 step0.00001 C1003、free不足/尾量 | q0.01000、tail0.000009，完整C，不缩量或核销 |
| TR-07-T03 · V-07/10 X-24 | q0、归属/C未知、maxQty/maxNotional不足 | 实际全量受限，不拆量/挑成本或造P |
| TR-07-T04 · V-10 X-24 | FIXED T10.03、TRAILING F5/A20/line25 | M分别T/F，原合法收益判断，非H/A/line最低价 |
| TR-07-T05 · V-09/10 X-04/30 | 同share有效止损优先、无关H/买入缺证 | 不生成重叠止盈；独立可信止损保持 |
| TR-07-T06 · V-02/05/20 X-03/26 | 有效bid、仅R/旧close、盘口时效未证 | 实际bid用途独立，不用R替代或猜TTL |
| TR-07-T07 · V-05/10 X-24 | p_min与bid低/等/高及非整tick/原点 | 精确max后ceil，保持q/M，重核最终实际价 |
| TR-07-T08 · V-10/19 X-24 | 低价UNKNOWN、最低性未证/预算不足 | UNPROVEN受限，不猜最低价或伪造无解 |
| TR-07-T09 · V-05/10 X-03/24 | p_min100、bid100.01、P0.81低于0.9 | 精确拒绝，不退价/追价/另求高价 |
| TR-07-T10 · V-05/10 X-24 | 34位投影/显示相等但精确P<M | 原精确比较失败不接纳/发单 |
| TR-07-T11 · V-07/10/20 X-24/26 | 普通/BNB/混合、5秒到期、历史费价值 | 完整实际覆盖，互斥不相加，历史不重估 |
| TR-07-T12 · V-06/07/08/20 X-24/27 | P通过、实际支付/占用/STP/filters不满足 | 独立执行限制，不借预计P或默认STP放行 |
| TR-07-T13 · V-05/07/10 X-03/04 | 同share已接纳/未知卖责任、独立share及H冻结 | 唯一预占、无重叠，原冻结即时生效，不写H |
| TR-07-T14 · V-05/08/10 X-03/27 | 已接纳后bid/规则/费变化、原目标变 | 固定原价q/M0，当前保护重核，不重新取高或改请求 |
| TR-07-T15 · V-09/10 X-24 | STOP S98.10 q10 minNotional990、W等号 | 原静态受限，不抬S99/缩量、不取bid |
| TR-07-T16 · V-09/10 X-04/30 | 跳空低于S、回升、有效触发及新合法Candidate | 固定S，可能长期不成交，不要求再触价或追价 |
| TR-07-T17 · V-09/10/20 X-04/26 | H01普通估值超L、历史建计划价已久、支付未知 | 保原S/历史证明；当前必要保护未证限制，不单凭超L否决 |
| TR-07-T18 · V-04/09/10/15 X-03/05/30 | H02暂停/关卖/锁/实质失效、关买、重启、候选过期 | 实际触发失效边界，关买不单独清；不复活候选/旧授权 |
| TR-07-T19 · V-07/09/10 X-04/30 | R05自身止盈占用、条件性替换可行/不可行 | 仅假设同一责任解除，不重复预占、不可行不盲撤 |
| TR-07-T20 · V-07/09/10 X-04/30 | 零成撤清不变、撤中partial、取消未知 | 真实闭包及适用触发/新轮；未知保责任，不自动替代 |
| TR-07-T21 · V-05/07/10 X-03/04/24 | 已成GTC普通波动/切版/partial、可靠更正 | 原量价/M0保；PF-32独立同原单，未知不授撤核 |
| TR-07-T22 · V-07/08/17 X-04/27 | 原单qr0、费用未知、尾量、E05旧周期 | 不取消无对象、不先释放，原真实事实/容量保护、无旧出口 |
| TR-07-T23 · V-04/05/08/19 X-03/27 | 依赖集合变、门内求解、当前性与发送竞争 | 门外准备、原短核、失效退出、H先保原责任 |
| TR-07-T24 · V-12/13/15/18/19 X-07/31 | 模拟固定GTC、未来/旧秒、真实盘口/BNB、普通GET | 合法此前参考及后续观察/原限价，模拟真实私有调用0，普通GET业务写0 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="n1-boundary"></a>

## N1共同安全边界（TR-08/09）

唯一主定义承接固定批准V3 Trading §3（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md`；现行：[Trading/EXECUTION n1-claim-h](#n1-claim-h)、[Trading/EXECUTION n1-races](#n1-races)、[02-SYSTEM coordination](../../02-SYSTEM.md#coordination)）、[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#transactions)、[R03](../../01-INDEX.md#joint-control)、[R10](../../01-INDEX.md#joint-contract-navigation)及[N1原责任](../../04-DEVELOPMENT.md#decision-verification)。同机、单体、固定实际数据身份，全程序唯一真实私有写出口；R10多symbol独立活动REAL周期不拆OS锁/共同门/适配出口。保证范围为每个准确原request或cancelOperation**至多一次QSP外发尝试**及本地相关控制和实际H的可证先后；不保证交易所exactly-once、受理、成交、远端行情/权限同步或控制后旧单不再成交。不为无法证明的传输失败重新取得一次资格。

四层均必须成立：终生OS排他；统一公平短门；每原键持久唯一Claim；仅明确知道该次Claim COMMIT成功的同一原调用持有不可重建、不可序列化的OneShotPermit。任何一层或底层能力未证均不开放真实写。拒绝新写不等于终止既成事实、经济及合法独立核查；共享保护无法缩小范围时保守限制，已证无关局部继续。REAL仅活动、实际有证授权的运行/对象，E05旧周期只公共事实核对、无新增发撤。模拟全路径不取真实OS锁/门/Claim/Permit/凭据/私有接口；共享纯业务准备及原事实语义，J07/P04具体模型。

区分Strategy利润峰值H、Portfolio H_nav与真实发送H（下称发送H）。发送H为固定请求进入一次不可撤回真实传输路径的实际线性化点，非签名、Claim、Permit创建/消费本身、线程排队、HTTP成功、交易所受理或数据库回执。本文没有新增HTTP/SSE、公开Java组、持久状态机、锁表/队列表/令牌表；实际Java内部类/方法为候选职责命名，尚无实际传输或账户能力证明。

<a id="tr-08"></a>

## TR-08 终生排他、唯一Claim/Permit及实际发送H

**executeOriginalOnce(FixedDispatchInput) → DispatchOutcome**；内部claimOriginal、handoffOnce。仅从原可靠T-ACCEPT后的原合法正常执行调用，或已可靠登记且实际适用的单张CancelOperation原合法调用进入；不是通用发送服务/外部API或可从任意查询调用的执行入口。新单遵[TR-05](#tr-05)、[TR-06/07](#execution-basis)，取消的实际授权/登记见 [Trading/EXECUTION tr-11](#tr-11)、[Trading/EXECUTION tr-13](#tr-13)。本功能共用原一次真实出口，不提前创建取消许可。

<a id="os-egress-lock"></a>

### 1. 终生OS排他及启动/关闭

- 真实私有写适配器可用之前，所有安装/运行入口（正常启动、后台服务、手工启动、异常接替、诊断入口）必须竞争实际固定数据目录的real-egress.lock。以经过核验的安装/数据身份、规范路径及真实文件身份/inode保证同一保护目标；不能靠不同仓库、端口、Key、symbol、进程号或相对路径得到不同锁。原锁文件不unlink、不替换、不手工解锁、不迁移到网络文件系统；符号链接、目录别名、备份/复制、权限/文件身份改变或底层排他语义未证均不能作为新出口资格。
- 实际候选Java实现为本机文件锁（如长期FileChannel及独占FileLock），由唯一进程级持有对象强引用、禁止任意业务关闭；只要该JVM仍可能执行真实写，保持原文件及排他。取得锁本身不授权交易；还须核schema/数据及秘密身份、原N1/适配能力、灾后禁写与各owner实际保护。故障接替须确证旧JVM退出及旧出口不可能继续，旧线程暂停、心跳超时、数据库断连、interrupt、Future.cancel均不足；即使锁可重新取得也不能自动复活任何旧请求/Claim。
- LAB-10实际双JVM反例：原JVM保持存活，另开并关闭同一锁inode的第二个FileChannel后原FileLock.isValid()仍为true，竞争JVM已取得实际OS锁。FileChannel/FileLock候选须固定实际锁身份、唯一专用锁通道及完整句柄生命周期；禁止业务、诊断、维护、第三方组件对该inode另行打开/关闭通道（含别名），禁止替换锁文件，不把isValid()单独当持续OS排他证明。锁句柄不得逸出到可任意关闭的路径。检测真实排他受损或未知即封相关新增秘密使用及真实出口，保原可能责任；替代锁原语亦须证明等价终生排他。此为当前平台实测反例，完整进程及部署平台的实际句柄/第三方路径仍待验。
- 无锁、锁未知或检测到身份不一致时真实发/撤0；该竞争进程仅安全诊断/只读，不成为第二业务写执行者或通过代理转交发送。原活进程的正常独立业务不被第二只读进程冒认权限。已运行时排他/安全基础受损先封新增出口，保旧可能责任，按原恢复核查，不运行另一写适配器。正常退出先封新的执行调用，确认所有仍可能进入H的路径已关闭；持锁直到进程退出（不把运行中release作为交接机制）。H后传输/回执未证仍留原责任，退出不自动撤单或结束周期。文件锁实际操作系统语义、路径/inode安全、异常进程与双JVM故障必须B-04/SEC工程验证，不仅凭API名或测试单进程判断。

<a id="n1-types"></a>

### 2. 固定输入、Claim和Permit

| 类型/字段 | 实际必要内容 |
| --- | --- |
| DispatchKey | REAL准确scope/symbol及稳定账户/环境/交易所；原动作类型ORDER或CANCEL及其原requestId/cancelOperationId，原可靠唯一身份与业务正文引用。区分两类命名空间，不能换ID、使用进程号/时间或payloadHash代原原键。 |
| FixedDispatchInput | 可靠原T-ACCEPT回执/唯一原request与reservation、固定完整业务正文及原payloadHash/版本、适用原Candidate/本人确认与当前性依赖；取消为原可靠CancelOperation、准确单张目标/原授权条件、原取消正文/引用、实际原单及原操作结果，无新订单预占或新Candidate通用前提；原执行调用的真实session/nonce及门外准备实际证据/材料。 |
| DispatchClaim | 原DispatchKey唯一持久记录，绑定本次执行调用身份、进程执行session（非浏览器session）、nonce、原固定内容/版本/hash、原准确账户/凭据修订、所核实际依赖和原创建依据；与原身份关联、同键唯一插入，不删除、续租、转移、覆盖或重领。唯一约束不仅在内存。 |
| OneShotPermit | 私有进程内不可序列化/不可重建对象，只由明确得知自己唯一Claim COMMIT成功的同一调用创建；绑定原DispatchKey、实际原正文/hash、session/nonce、真实凭据/环境及本次原调用上下文。无DB/HTTP/日志/消息队列表示，不是可恢复token、不返回前端/其他owner。唯一适配入口CAS消耗；失败亦终止该对象，不续期/回填/重新生成。 |
| DispatchOutcome | 实际原身份、已证Claim及实际调用结局/原因、发送知识、真实H是否可证、原请求/回执与未清范围；返回的诊断不含Permit或新发送许可。可证未交接、可能已发、已证受理、确证未受理与本地提交未知分别表达；外部订单状态/成交/经济与账户核清独立。 |

原发送知识保持四语义 NOT_HANDED_OFF_PROVEN / MAY_HAVE_BEEN_SENT / ACCEPTED_PROVEN / NOT_ACCEPTED_PROVEN，详TR-09；Claim存在不是H发生证明，也不是未发证明。已证未发需准确原调用未交接及全部可能迟到路径封闭，普通缺日志/当前进程无对象不足。持久原请求和唯一Claim保原可能责任；不要求另建发送H持久事务与网络原子化（两者无法共同ACID），不以一个事后sentAt为N1权威。

<a id="n1-interlock"></a>

### 3. 全程序统一REAL_WRITE_INTERLOCK

沿SYSTEM共同公平短门及全序：REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account来源/影响→Trading原请求/事实→Portfolio公共及运行资本（稳定身份全序）→logicalBuy/share/application/flow必要资源。所有真实资格相关的可靠控制、接纳、账户、事实、经济、风险与Market适用头发布遵同一门及原资源顺序；不能由另一个真实出口、绕门更新、后序锁反取门或limiter回调夺门。公共共享影响按实际资源传播，独立运行不等于独立出口锁。门不是全局用户控制或持久许可。

门外准备实际必要数据、原机会/价格/保护及费计算、实际传输容量、准确短期秘密材料与时钟/来源证据；门内只读必要已发布头、真实有限锁/事务、精确短比较、必要短签名/最终交接，网络/文件I/O、分页、时钟联网同步、连接等待、大计算和历史扫描在门外。门→limiter短锁单向顺序，不能等预算恢复而持门。获取不到必要资源、集合变更或实际超短操作预算则退出保原责任；旧worker持门暂停不得按超时夺门。实际锁等待/DB COMMIT耗时、时钟线性化、JVM调度及故障是D类待验，不以超时当已回滚。控制等待门或未证可靠栅栏不报已生效；已证收紧但旧责任未清独立显示。

<a id="n1-claim-h"></a>

### 4. T-CLAIM→发送H（同一原调用）

1. **门外准备**：确认原接纳/取消可靠结果及当前合法原正常执行路径；重复读取原回执、进程恢复或查询到未Claim请求不构成正常新执行调用。按TR-06/07实际固定请求复核（原价量不改、不调用PF-38第二次、不重复求解）、PF-33/37、原Strategy实际策略/机会、Account实际权限与源、Market实际头及时间、原本笔/资源、必要真实规则和支付；取消按自身授权/准确目标/条件与客观禁写，不能套新单价格/预算/候选TTL或以取消绕安全。原固定业务正文及传输准备TR-09；获取原短期材料不等真实资格。固定实际依赖及必要全序集合。
2. **门内最终前置及原排他**：按第3节全序取得适用资源，新READ COMMITTED核原可靠原子结果、原键/内容、原请求尚有合法唯一执行资格、无原未决冲突及无已有Claim；核PF-37实际依赖且所有正向必要分量有证、各owner适用控制/应用/绑定/执行/时效、费用/支付、公共与运行资源、原订单事实、实际权限/来源与Market自然到期、当前来源预算可行。不能将T-ACCEPT、CURRENT、旧报价或旧候选单独当许可。原取消的实际授权与替换可行性独立检查；E05无新出口。若需重新准备尚未Claim的原正常调用可先退出门、按同一合法路径重新核（不跨原时效、不改变固定请求），非自动重试真实发送。
3. **T-CLAIM**：仅正常原执行调用插入原唯一DispatchClaim并COMMIT，不使用upsert替换、租约或恢复领取；原request/cancel可靠内容及必要原责任引用、实际Claim依赖同原事务。不新建经济事实、不生成Fill、不释放预占/容量。Claim使该原键后续任何恢复路径不得重领；为实际可能责任保护所需的P自有影响/原责任引用，沿原PF-02及TR-03已有登记语义同事务衔接（仅实际影响分量，不造经济根或重复预占），确保Claim后即便崩溃也不被旧正常投影解释为已证未发/可释放。若相关保护不能可靠衔接不提交Claim。其余只影响发送防重且有证不改变P资源的Claim信息留Trading；实际P投影/锁参与待纵向工程验证。
4. **明确COMMIT成功是唯一分岔**：只在本次插入实际成功且原调用明确知道其COMMIT成功时继续。冲突、失败、ACK未知/超时、原调用已结束/重启、仅查询发现已存在Claim均不生成Permit；未知须先限制实际依赖并退出核原结果。不能把查询证实已提交升级为原调用明确成功。明确未成也不自动重试/换键；仍可能合法的原正常调用必须有原未成与迟到封闭证据且从原边界核，J06-5细化，不为失败创建新Claim机会。
5. **DB写锁释放、共同门不释放**：成功后保持同一调用栈和共同门至H或明确退出，原Claim及本次所核事实可证仍在保护内。只为真实本次Claim自身导致的可证头变化关联已提交原Claim及相应实际证据、必要短核；不将其混入ownReservationIncluded（该例外仅本笔预占），不覆盖其它新事实/影响。实际相关发布必须受共同门约束，若无法证明DB锁释放后至H的必要保护/发布边界连续，拒绝真实H；不可假设内存锁自动证明所有DB写同序。创建一次Permit，直接进入唯一私有写适配器，不入异步业务队列，不交另一个worker。适配器核原固定身份/内容及实际调用上下文，CAS消费一次；最终再核实际原时钟/期限、实际已发布相关头及控制、适用秘密/账户、原责任和来源预算、真实传输边界能力。必要证据失效、不可短核、签名/预算/交接前条件失败即终止本次，废弃Permit，禁止再次生成；有证未交接也须封闭旧路径才处理未用责任。
6. **H点**：在同一共同门及适用limiter短保护下，最后实际时效及必要依据核准、一次预算占用与固定实际已签请求不可撤回交接的确定先后必须可证；H是实际适配器唯一一次传输尝试的不可撤回接受点，而非CAS、签名、排队标记或事后日志。候选实现为预备唯一一次传输调用/资源，门内将固定正文及本次材料交给其不可再次领取的直接执行路径，门外才进行网络等待；不得把预检查true、未绑定业务命令或可重试任务放队列后再选worker/重新定价/签名。该具体传输原语、H精确定义、预算扣记与失效/时间竞争须J06-3实施验证；若选用客户端无法证明这一边界或有隐藏重送，不能启用真实适配。签名可在同一原调用的有界短CPU操作完成，签名材料门外准备；实际H前复核时间，无网络或文件IO。不能用超时、事务开始时间、预计签名耗时假设H仍合法。
   **H-A（Human已独立确认）**：保持上述原严格时效及真实不可撤回条件接受语义。实际适配器对该唯一固定传输尝试作出真实不可撤回接受的线性化点即H；在该点所有原适用期限、控制、账户、凭据、来源、经济保护、固定请求及实际预算仍须合法，并由共同短门及limiter按原全序连续保护。共同门只排序相关发布，不停止自然时间。LAB-03 H06实际在最后时钟检查通过后暂停、越过单调deadline才接受并外发，否定“先检查时间、稍后独立接受”作为严格时效证明；再次读时间或预计签名耗时仍不能自动消除此间隙。可在工程中探索私有acceptIfValid或有证等价的轻量条件接受原语，但须证明它在真实不可撤回接受点同时满足时效、预算及全部原保护；普通时钟读取、CAS、签名、计数、入队、sendAsync返回或事后记录均不是H。未证则真实出口禁用，不能为设计验收放宽时效或提前宣称实现。若H未发生且全部旧路径可靠封闭，沿原规则核确定未用；已发生或不能排除H时保可能责任，不重签、重领、重送或因本地失败退款。H后仍仅一次固定有界传输，真实受理、四种发送知识及原取消授权不变。条件接受原语、实际时钟线性化及预算共同保护继续D类待验；不改变READ_HANDOFF的时效合同。
7. **H后**：释放共同门及limiter短锁，唯一既定尝试按TR-09在门外执行有界传输/等待，不再持DB写锁。H后任何DNS/连接错误、超时、程序退出、控制改变、Key停用或响应丢失皆保原可能已发责任；不因“还没写socket”自报未发，不再签名/改价/重送。外部实际受理/成交与本地H不同步。已知原响应才经T-RECEIPT原事实合并；未可靠保存也不重发。若在消费Permit至H期间崩溃/无法证明未交接，保持MAY_HAVE_BEEN_SENT或原未知范围，Claim不可重领。

<a id="n1-races"></a>

### 5. 真实竞争、客观禁写及恢复

| 实际先后/故障 | 结果 |
| --- | --- |
| 原控制/停用/风险/事实/报价/资金限制先可靠成立 | 对确实依赖的原新接纳/Claim/H失败，不按旧许可；关对应方向再开不复活原已失效候选。取消仍核其独立授权，不把停买/无买资金当普遍取消禁令。 |
| Claim已成功、尚未H，自然到期或最终条件失效 | 消费/废弃Permit并封原执行路径，不重领；原请求/预占保持至可靠未交接与实际未用核清；Claim不能凭到期删除。 |
| H先、暂停/停Key/实际保护后 | 保可能已发责任及固定正文，后续仅阻未来H；不撤回、重签或重发，事实仍接纳。 |
| 灾后旧库/备份、OS锁/实际出口不可信、身份隔离 | 新发/撤0，原责任/已证事实独立继续；旧ACTIVE/余额/日志不能恢复真实出口。 |
| 全程序重启（含已接纳但无Claim） | 原控制/方向及历史保留，各REAL自动恢复门独立；旧原请求不自动补发、不因有Claim重建Permit，无新增自动撤；合法人工及原独立操作按实际原授权另核，不复活未决原操作。 |

取消共用同一Claim/Permit/发送H/真实传输/回执，不另设cancel专用旁路。本人单撤、原保护确证失效安全撤核、R05接管原授权各自独立，原实际授权/单张目标/条件及客观禁写必须齐全；取消不借原新单Candidate的通用TTL、B或报价，R05实际有效触发/控制/替换可行性仍核（J06-4/J07）。无STOP/ONLY_NEW专属撤单、批撤或cancelReplace。取消成功不表示无成交或可释放，不以新授权标签绕原未决取消。

COMMIT/实际交接未知按[SYSTEM](../../02-SYSTEM.md#operation-recovery)原排他等待旧事务结束、新RC视图核原接纳/Claim/原操作结果及真实迟到路径，不能把新读的Claim用于恢复发送。无法短时锁核则释放全程序门并保限制；证据不足不宣称未发生。真正已证未交接须证明旧调用不能进入H（必要时确证整个旧JVM退出/唯一出口封闭），并核原持久/实际事实；此证据只用于原未用责任可靠收口，不删除Claim。真实H后即使本地确认失败也不重新发；原关闭/经济可靠释放和原请求核查见 [TR-12](#tr-12)。若实际无法保存保护，停依赖新动作，不以本地回滚消除外部事实。

### 6. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-08-T01 · V-05/18 X-03 | 两JVM同实际数据目录、不同端口/Key/symbol | 唯一OS持有者，竞争者发撤0、仅诊断/只读 |
| TR-08-T02 · V-05/18/19 X-03/08 | 锁路径别名/替换inode/网络FS/数据身份未证；持锁原JVM仍活、另开关同inode通道、isValid仍true且第二JVM获实际锁 | 拒真实出口，不以换路径、删锁或不同安装绕过；唯一专用通道和完整句柄生命周期有证；isValid不足，实际排他受损/未知封新增秘密使用和发撤，保旧可能责任 |
| TR-08-T03 · V-05/19 X-03/08 | 旧JVM暂停/心跳断/DB断连、interrupt/Future.cancel | 不夺锁或启动第二写者，旧进程退出须证 |
| TR-08-T04 · V-05/09/18 X-03/05 | 正常退出、旧路径未封、H后未决及异常接替 | 排他至实际退出；不补发/撤单/释放未知 |
| TR-08-T05 · V-04/05/08 X-03/27 | 多symbol共同资金/来源/控制变更 | 全程序统一门及真实全序，不分账户币种锁绕保护 |
| TR-08-T06 · V-05/18 X-03 | 同原键并发Claim、不同动作命名空间/异内容 | 唯一持久插入；冲突/非本调用不获Permit |
| TR-08-T07 · V-05/19 X-03/08 | T-CLAIM逐写故障/回滚、登记影响失败 | 原同事务、不半成；无已证成功不创建Permit |
| TR-08-T08 · V-05/08/19 X-03/08 | COMMIT真实成功但ACK丢、查回Claim | 不授Permit，限制并查原键；恢复新增发送0 |
| TR-08-T09 · V-05/18 X-03 | 本调用明确成功，对象序列化/日志/转交/重建企图 | 唯一私有对象、原调用绑定，不可转移/恢复 |
| TR-08-T10 · V-05/18 X-03 | CAS两次、错request/hash/session/nonce/账户 | 至多消费一次，错身份拒绝，无第二出口 |
| TR-08-T11 · V-05/09 X-03/05 | Claim后释放DB锁，尝试释放共同门/异步true排队 | 原调用门连续至H或退出，不排许可队列 |
| TR-08-T12 · V-05/08/20 X-03/26/27 | Claim自身头变化、同时实际其他影响先行 | 准确原Claim关联短核，不借ownReservationIncluded忽略其它变化 |
| TR-08-T13 · V-05/20 X-03/26 | Claim后自然到期/最终时钟不明、无新消息；最后时间检查后暂停至实际不可撤回接受超过deadline（H06） | 不越H、Permit终止，原未知/确定未用按证据；H点本身仍须满足原严格期限，共同门不停止自然时间；未证条件接受禁真实H |
| TR-08-T14 · V-05/08/19 X-03/27 | 锁集合变/后序反取/门内网络等待或求解 | 退出重取；不逆锁、长占共同门或超时夺门 |
| TR-08-T15 · V-05/09/15 X-03/05 | 暂停/方向关闭/恢复/风险先行与H先行 | 先限制则后H拒；H先保责任，开关重开不复活 |
| TR-08-T16 · V-05/10/20 X-03/26 | 价格质量/费用/来源失效先行、历史S仍适用 | 核真正依赖、H01不单凭超L拒，必要失效不放行 |
| TR-08-T17 · V-05/18/20 X-03/26 | Key停用/换Key/身份隔离、灾后旧库 | 客观禁写发撤0，H先原责任不重签/重发 |
| TR-08-T18 · V-05/19 X-03/08 | CAS后H前崩溃/记录缺失、旧路径可能迟到 | 不猜未交接，保原可能责任，不重领Claim |
| TR-08-T19 · V-05/09/18 X-03/04 | 取消无新单报价/B、本人/安全/R05不同授权 | 同唯一N1、独立真实准入，不借权、不恢复STOP |
| TR-08-T20 · V-05/08/19 X-03/08 | 已接纳无Claim重启、旧Claim存在、确证未成 | 不自动补发/重领；原合法路径及封迟到核，不复活旧资格 |
| TR-08-T21 · V-12/13/15/18 X-07/31 | 模拟进入真实出口/凭据/Claim、普通GET | 真实调用0；读不触发执行，模拟自身原事务 |
| TR-08-T22 · V-05/18/19 X-03/08 | 适配器H点未证、控制等待、COMMIT耗时越期限；早时钟读/CAS/计数/入队/sendAsync与实际接受分离，预算窗口在间隙变化 | 未证真实出口禁用；不以事务起点/日志证明资格或已生效；H-A保真实条件接受点与全部原资格，不以较早事件或重读时间冒充；原连续门/limiter、唯一Claim/Permit及可能责任保持 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-09"></a>

## TR-09 固定真实传输、结果分类及T-RECEIPT可靠交付

**prepareTransmission / transmitOnce / receiveOriginalResult（Trading内部）**。transmitOnce只是TR-08唯一适配入口内实际一次传输职责，不是另一个可独立调用写入口。继承[SYSTEM安全与恢复](../../02-SYSTEM.md#recovery)、[TR-01～04](FACTS.md#tr-01)、[AC-01](../account/SOURCE.md#ac-01)、[PF-02/03](../portfolio/ECONOMICS.md#pf-02)。真实Account凭据/来源/预算能力主定义见[AC-03](../account/SECURITY.md#ac-03)、[AC-04](../account/SOURCE.md#ac-04)、[AC-05](../account/SOURCE.md#ac-05)及[获取预算](../account/SOURCE.md#acquisition-budget)，实际客户端/代理/端点及响应映射为技术待验，不凭文档宣称任何真实账户已可写。

<a id="real-transmission"></a>

### 1. 固定业务正文、真实适配与签名

| 逻辑分量 | 约束 |
| --- | --- |
| PreparedTransmission | 原DispatchKey、实际固定原业务正文及规范序列化版本/hash、准确目标操作/环境/账户/symbol/原clientOrderId或准确单张取消目标、真实适配版本及实际身份绑定、必要来源证据及一次传输可用资源。只做门外准备，不签发Permit或取得H。 |
| TransportMaterial | Account按准确原binding/credential修订提供的本次短期合法材料及实际时钟证据，私有值仅真实必要内存；不保存密钥、明文/签名/请求完整敏感URI或可重建认证材料于数据库、日志、SSE、诊断、浏览器或Git。 |
| SingleAttempt | 原调用唯一已签固定payload、真实请求目标、准确预算/适用时效及唯一实际交接；不构造多个fallback请求，不在接收失败后重新组包。真实网络阶段不持门或DB写锁。 |
| TransportObservation | 实际原传输/响应身份、原真实业务内容/脱敏可核依据及实际来源、HTTP/业务响应原值/时间与已证覆盖、错误/超时及未知范围；与原请求/取消准确关联，未观察的内容不猜。 |
| ReceiptResult | 原T-RECEIPT可靠归并回执/原事实及影响修订、准确发送知识、未清范围、原经济待交与真实限制；本地提交、交易所受理、成交、经济应用及核清分别表达。 |

1. 只允许固定可信HTTPS目标、实际适用TLS及准确环境/账户/原操作；不让任意调用者传URL、客户端/代理配置或自定义下单参数绕主定义。真实LIMIT IOC/GTC或单张取消正文沿原合同固定；传输适配不改变业务参数、授权、clientOrderId、取消目标、精度、数量或类型。没有通用私有写HTTP/WS出口、浏览器直连写、诊断发单、备用域发送或SDK隐式旁路。原密钥仅Account实际合法能力提供，Trading不读其私表/密钥文件；未获真实写授权/能力拒发撤。
2. 实际签名遵原有证账户HMAC方案、原固定正文及合法请求规范；实际时间/recvWindow等传输字段与业务payloadHash区分但绑定本次原唯一调用。签名时钟候选初值（SYSTEM原待验）：60s采样、样本年龄≤60s、不确定度≤250ms、recvWindow=5000ms；时钟单位、时区、单调映射、网络不确定度、服务端偏移及真实适用边界都须证。墙钟回拨/前跳、休眠/重启、采样过期或不确定性未证则限制；同步网络在门外，不凭当前机器时间猜服务端。签名操作为同一原调用一次有界本地处理，必要H前再次核实际时间/凭据/真实来源；签名成功不意味着可发送。超过时效/Key变化废弃实际材料和本次Permit，未交接须按TR-08证据收口，H后不得重签。
3. **关闭并实测所有应用层自动重送**：客户端/SDK retry、redirect、认证挑战重放/auth replay、连接失败重试/切备用地址、代理/网关重试、HTTP/WS自动重发、超时fallback及由应用重新签名等一律不允许；一次H对应一次固定真实请求尝试。不能仅凭retryCount=0、HTTP方法性质或某一层关闭就宣称整个传输路径无重送。必须以可控客户端/代理/服务端故障夹具计数原实际应用请求（非TCP层正常分段/重传、非交易所内部exactly-once），验证重定向、认证、连接断开、响应丢失、复用连接等实际行为；无法证明禁重送则不启真实写。网络正常连接/协议实现的技术细节由实施证明，不增加备用真实出口。
   LAB-03在固定Temurin Java 25/Linux、本地HTTP故障夹具实测默认缓冲HttpURLConnection完整POST后EOF/RST、复用连接响应丢失及307重定向，一次API调用却有两份完整应用层请求（独立服务端读取完整正文计数，独立代理复验）。排除该已证不合格默认用法；一次客户端API调用、Future返回、零完整请求或仅本地计数均不足以证明唯一外发或确定未发。受限JDK HttpClient在当前有限配置/故障集连接与完整请求均不超过1，仅为轻量实施候选，不预定具体JVM属性、最终客户端、版本或部署选型；真实TLS、代理、HTTP/2、DNS多地址、连接池及版本升级的全部实际路径仍待验。未证禁真实写，不推广为所有Java客户端必然不安全。
4. 真实传输等待、TLS/网络IO及解码在共同门外，H后一次尝试遵原实际有限连接/请求/响应体资源及deadline（原具体私有预算初值和真实端点映射J08/工程确定，不能用公共历史页的3次重试策略或12s/45s直接套真实写）。超时/取消本地等待不等远端请求撤回；不能通过重建请求、线程interrupt或Future.cancel判定未受理。实际响应即使晚到、Key已停用或周期结束，仍按原稳定账户/原操作/真实根保存；不刷新新凭据的权限/新鲜度，不把旧请求交当前symbol的新周期。

<a id="write-budget"></a>

### 2. 来源预算及真实最后交接

沿SYSTEM原共享IP/账户预算和门→limiter顺序、[Market来源资源](../market/SOURCE.md#mk-11)适用共享范围及J08 Account原私有资源。真实源适用的IP/request weight、账户/订单数等实际计量维度/窗口/权重、真实限制与等待/可用性由实际证据决定；不为各symbol、Key、域名、页面或不同读写客户端拆新池，不凭公开成功猜私有可用量。公共/私有在真实共享维度合计保护，独立可证维度不误伤；不新增资金或全局许可平台。

门外准备实际需要的传输及预算证据；原H前同一门下取适用limiter短锁，按真实当前窗口/等待/预算核本次唯一实际占用，真实预算与H接受的顺序须可证，不能先取可缓存令牌再延时发送。预算不足/等待未核/权重不明则不H，不在门内等待或启动重试。H已发生或实际预算占用结果不明不得退款或借失败重置；只有独立已证未占用的情况按原来源合同处理，不以“本地未拿到结果”恢复额度。冷启动各窗从零可用预算保守恢复，429/418及实际Retry-After/限制先收紧，真实期限/解除条件不明保相应等待；旧真实限制响应按原来源身份照实处理，不因Key切换、页面刷新、旧调用结束或普通成功清除新限制。读取可有界重试仅属于READ_HANDOFF原合法读预算，不获Claim/Permit，不借查单重新发送；读写竞争的真实计量、适配、时间及具体上限须J08/工程验证。

<a id="send-knowledge"></a>

### 3. 发送知识与响应分类

| 真实证据 | 原发送知识及处理 |
| --- | --- |
| 原调用确证未交接、全部迟到H路径已封 | NOT_HANDED_OFF_PROVEN；保原请求/Claim和可靠封闭证据，实际未用资源由原关闭路径核；不能重领或以新键补发。 |
| H已发生或无法排除已交接 | MAY_HAVE_BEEN_SENT；H后本地连接/DNS/TLS/超时、HTTP5xx、原-1006/-1007等未确证响应、结果/日志丢失均保原责任，不重送。Claim未知与发送知识分别保存，不能以Claim存在推已发或未发。 |
| 原响应/实际事实可靠证实交易所受理该原请求 | ACCEPTED_PROVEN；核真实复合身份、原clientOrderId/目标、原事实与完整性；不等成交或全部费用/经济核清。取消受理证据不等原订单已经无余责。 |
| 原对应响应及已核真实适配语义确证该次新单未受理 | NOT_ACCEPTED_PROVEN；只以准确原请求/原调用及真实有证拒绝语义成立，不凭HTTP状态类/未知错误码或后来权限错误推原未受理。取消明确失败只证明该原取消的实际结局，不证明目标未成交或已终结。 |

不把一次-2013、404、openOrders空、取消-2011、未发现本地行、一次查询或有限预算耗尽当作永未受理/无成交；错误码仅为原待验证异常例，不建立未经验证的“安全拒绝码白名单”。响应实际来源/关联冲突、部分字段、覆盖不足按真实UNKNOWN/CONFLICT保原值和影响，实际真实Fill/费用可以独立可证；不由后一条低质量消息回退已证原结局。权威的可靠更正按TR-01/02原后继证据，不用到达时间覆盖。T-ACCEPT/Claim/COMMIT结果未知与交易所状态、实际成交、费用、经济应用、账户核清分别表达，不用统一SUCCESS/FAILED掩盖。

<a id="t-receipt"></a>

### 4. T-RECEIPT及TR-03可靠交付

1. 唯一传输的原响应、实际错误/交接知识，连同准确原身份和来源/覆盖，在门外按TR-01/02归一准备；原响应中订单/Fill/逐费项可有部分或缺证，保原可核证据/原复合身份/实际业务时间。仅可靠实际外部身份才补orderId/原关联，不从累计量或均价造Fill。原取消结果与目标原订单实际成交独立；真实负担和可能影响即使没有Fill仍须准确表达，不制造假经济成交。
2. T-RECEIPT是TR-03统一事实归并T-MERGE的原发撤响应/本地真实结局来源特化，不建立先提交原响应成功、再异步补影响的独立事务。按原真实资源全序短核原操作/原输入身份、原证据和必要范围，采用新RC及原输入幂等。同一次可靠事务保存实际发送知识/原结果引用、必要事实/修订及原观察接收范围、Trading原影响头、实际经济待交及原回执；凡影响经济/资源/原责任的实际变化，经既有PF-02 registerPendingImpact同事务登记Portfolio自有影响，登记不成整个T-RECEIPT/T-MERGE不成。纯重复不造新经济根或多一笔待交；只有真实责任变化时登记必要影响。没有可靠外部事实时可据实保存原未交接证明或未清/未知原责任，而非伪造交易所拒绝/终态。必要真实影响不得等待页面或异步通知。
3. 可靠T-RECEIPT后才能发布原有证回执/事实；真实HTTP受理/订单状态并非经济应用或Account核清。直接响应无Account来源ACK；后续合法私有流及Account回补均按TR-03统一原事实、准确原身份及适用原来源ACK（不能重复计同Fill或以旧ACK清新pending）。PF-03/TR-04原T-ECON可靠差额及消费回执后才能证明相应经济分量已应用，运输ACK晚不一概冻结；原未清分量、真实尾量及费用继续保护。不会因为当前原动作已失去交易资格拒真实迟到事实，也不会因原响应到达就立即释放预占/容量或新建替代单。
4. 原响应收到但归并失败/COMMIT未知，保原Claim/可能责任及实际影响，原直接输入留必要可核内容或有证未解缺口；不能可靠保存限制时停止依赖新增动作。依原输入/操作排他、旧事务结束、新RC核完整归并/原回执及P登记，可靠已成返回原结果；未成且封闭旧迟到路径才可重新交付**同一事实输入**，这与重复交易发送不同。旧响应晚到仍接纳原事实，不以旧回执覆盖当前头。真实网络与数据库无法共同原子化，故障前丢失内存响应不得用查无认定未受理，继续按原可能责任及有界核查。实际原请求核查/来源覆盖设计按 [TR-12](#tr-12)、[AC-04](../account/SOURCE.md#ac-04)、[AC-05](../account/SOURCE.md#ac-05)，实际来源与工程待验。
5. 原保护失效安全撤核、本人单撤及R05实际接管仅在各自原授权及准确当前责任充分时使用本N1，不从原发/撤失败、普通估值、partial或未知创造新取消授权。PF-32原整单及独立数量、实际可靠经济更正与最终取消资格在J06-4；R05有效触发及替换/闭包见 [Strategy/STOP-LOSS st-43](../strategy/STOP-LOSS.md#st-43)、[Trading/EXECUTION tr-13](#tr-13)。真实旧周期结束/遗留转公共按E05/J09原责任，晚到事实不丢、冻结成绩不重算、QSP不新增遗留发撤。只在真实终态及必要责任/经济/费用闭包可靠后处理确定未用释放，容量按PF-13独立核，非T-RECEIPT自动释放。

<a id="n1-minimal-data"></a>

### 5. 最小数据与失败边界

沿原DATABASE交易对象和R07/E05留原唯一Claim、原请求/取消实际正文/授权、原调用必要session/nonce/依赖及真实结果、原关联/回执/事实/未清范围、原不可复用/迟到识别证据；只存实际必要非秘密证据和可靠引用，不存Permit、可重建签名材料、全量wire日志、逐tick/逐请求传输轨迹、第二发送状态表或专门恢复队列。H的真实不可撤回证明与持久原可能责任不是同一数据库事件；实测需要的有界脱敏故障计数/时间证据服务工程验收，不将日志当权威许可。历史安全删除须保原Claim唯一性/原clientOrderId不复用及未清原责任防重（J09/J10/P05），不因明细清理使原键可领。常规GET/HEAD/SSE只读有证阶段/原因、非秘密原回执，不发起查单、写修复、生成签名/Claim/Permit、开启新核查预算或发撤。恢复不重领Claim、无新真实出口；真实账户只读、试单/试撤及实际REAL启用另行授权。

### 6. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-09-T01 · V-05/18 X-03 | 非可信域/环境/TLS失败、任意URL或私有WS旁路 | 拒发撤/不fallback，唯一可信真实出口 |
| TR-09-T02 · V-05/18 X-03 | 原固定price/quantity/clientOrderId、适配序列化变形 | 原正文无损、原身份绑定，不暗改量价/类型 |
| TR-09-T03 · V-05/18/20 X-03/26 | 凭据短期材料、错账户/Key修订、停用先行 | 准确原身份与最终权限，未证不H，不读私表 |
| TR-09-T04 · V-05/18/19 X-03/08 | 明文/签名/URI进入日志、诊断、DB、前端企图 | 秘密泄露0，不持久Permit/可重建材料 |
| TR-09-T05 · V-05/20 X-03/26 | 时钟60s采样/年龄等值与越界、250ms不确定度、回拨 | 原待验政策及真实H前时钟，未证受限，不用墙钟猜 |
| TR-09-T06 · V-05/20 X-03/26 | 签名后recvWindow/原候选或来源到期、H先 | H前实际复核，失败废Permit；H先保责任不重签 |
| TR-09-T07 · V-05/18/19 X-03/08 | SDK/client自动retry、连接失败/重定向/auth replay；默认缓冲HttpURLConnection完整POST后EOF/RST、复用响应丢失及307，一次API调用 | 应用层外发计数≤1，禁止所有真实重送；独立服务端完整正文计数能检出两次应用层请求并拒该默认用法；零完整请求不证零已发字节 |
| TR-09-T08 · V-05/18/19 X-03/08 | 代理重试/备用域、HTTP/WS重发、隐藏传输行为；受限JDK候选对照、真实TLS/代理/HTTP2/DNS多地址和升级路径 | 实际路径禁重送证据必需，未证真实写0；有限夹具不推广至生产，实际所有路径禁重送未证继续禁写 |
| TR-09-T09 · V-05/19/20 X-03/22 | 多Key/symbol/IP共享窗口、冷启动、预算不足 | 共享真实维度、冷启动零可用、门内不等预算 |
| TR-09-T10 · V-05/19 X-03/22 | 429/418/Retry-After、未知等待、旧限流晚到 | 收紧真实范围，旧成功不清新限制，未知不退款 |
| TR-09-T11 · V-05/19 X-03/22 | limiter锁逆序/旧许可缓存、预算占用未知 | 门→limiter，最终真实占用与H顺序，不缓存许可/猜退款 |
| TR-09-T12 · V-05/08/19 X-03/08 | H后DNS/TLS/连接失败、超时、HTTP5xx/-1006/-1007 | MAY_HAVE_BEEN_SENT，保原责任、重送0 |
| TR-09-T13 · V-05/08 X-03/27 | 单次-2013/404/空活动单、预算耗尽 | 不证明永未受理/无成交，不释放或另键 |
| TR-09-T14 · V-05/08/20 X-03/27 | 原明确拒绝有证、未证码/后来权限错误 | 仅准确已核语义证明未受理，不倒推或猜 |
| TR-09-T15 · V-05/07/09 X-03/04 | 取消成功/拒绝/-2011、撤中Fill及费用 | 原取消与原单实际结果分开，不先释放/挂替代 |
| TR-09-T16 · V-05/07/08 X-03/27 | HTTP受理、订单部分字段、累积量/均价 | 实际受理与Fill/经济分离，不造Fill/猜费用 |
| TR-09-T17 · V-07/08 X-27 | T-RECEIPT逐写点失败、PF-02登记失败 | 同T-MERGE整体原子，原影响无放行空窗 |
| TR-09-T18 · V-05/08/19 X-03/08 | 响应已收未可靠落库、COMMIT ACK丢、进程重启 | 查原归并/结果，同事实交付可复用，交易重送0 |
| TR-09-T19 · V-07/08/11 X-27/28 | 原响应、私有流及Account回补重复/后继、旧ACK晚 | 原根唯一/后继差额，准确ACK不清新pending |
| TR-09-T20 · V-05/08/17/20 X-03/27 | 换Key/旧周期结束后晚响应、真实归属未证 | 原账户/原根实际事实，非新权限，不污染新周期/E05无新增出口 |
| TR-09-T21 · V-07/09/10 X-04/24 | 可靠更正与普通估值/缺证、PF-32/接管/本人取消 | 独立原授权，普通变化/未知不生新撤单许可 |
| TR-09-T22 · V-06/07/08/17 X-04/27 | 原终态、费用/尾量或可能责任未清、T-ECON已成ACK晚 | 精确已应用分量独立，原未清保留，关闭不由HTTP完成 |
| TR-09-T23 · V-12/13/18/19 X-07/31 | 模拟/普通GET/SSE企图取真实凭据/查单/发撤 | 真实私有调用0、读业务写0，不启新预算 |
| TR-09-T24 · V-05/18/19 X-03/08 | 旧备份、原Claim证据清理、客户端代理真实能力未证 | 真实写禁用，原防重/证据保护；不删Claim/重领，不以文档通过代工程 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="manual-operation"></a>

## 人工操作及准确单张取消共用合同（TR-10/11）

承接固定V3 Trading §2.2/2.3（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md`；现行：[Trading/EXECUTION tr-10](#tr-10)、[Trading/EXECUTION tr-11](#tr-11)）、固定V3 Shadow §3.3（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/SHADOW.md`；现行：[Shadow/EXECUTION sh-10](../shadow/EXECUTION.md#sh-10)）、[R03/R05](../../01-INDEX.md#joint-control)、[PF-32](../portfolio/ECONOMICS.md#pf-32)、[原控制](../strategy/CONTROL.md#order-boundary)及[E05](../../01-INDEX.md#joint-legacy)。原TR-A01=B（无批撤）、TR-A04=A（自动恢复与人工许可分离）、TR-A05=B（仅提醒参考缺证的本人本次专门风险确认）保持；旧STOP/ONLY_NEW专属撤单已按R03取消，不复活。人工、自动、外部真实事实按原权威独立；不为外部/遗留订单新增QSP交易授权，不在旧REAL周期发撤。本人在Binance处理E05遗留单。本人准确单撤仅限原允许管理/操作的真实对象，不因看到任意账户订单、同symbol或外部clientId取得新权限；外部/人工订单绝不由自动安全撤核或R05接管擅自取消。

### 共同HTTP、身份与确认

四个候选HTTP均属原已确认的本人操作，不新增通用交易命令、人工买入、批量/任意外部取消、配置或预览服务。沿[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)及[安全](../../02-SYSTEM.md#security)；统一前缀 /api/trading/runs/{purpose}/{businessRunId}（下表简称 run）。symbol必填并核原实际归属，准确share或orderRef使用无损不透明原身份，不以页面/数组索引/裸运行ID或前端订单状态作依据。REAL核实际稳定账户/环境；SHADOW仅其已START未结束的合法自身模拟对象；BACKTEST固定任务不接受本人运行中卖出/撤单命令（共同自动及模拟内部合法取消语义另见J07/P04）。待启动、结束中/已结束、灾后禁写、未知实际对象及客观限制各按自身原条件；暂停、关方向、人工logicalBuy锁或自动恢复门并不单独授予或拒绝独立本人许可，不自动解除该门或锁。模拟终止原合法内部收尾不经本人操作HTTP，详见[TR-17实际两用途](SIMULATION.md#trading-shadow-execution)。

| 入口 | 输入 → 结果 |
| --- | --- |
| POST run/manual-exit/preview | ManualExitPreviewRequest → ManualExitPreview |
| POST run/manual-exit | ManualExitCommand → OperationView + AcceptanceReceipt |
| POST run/orders/{orderRef}/cancel/preview | ManualCancelPreviewRequest → ManualCancelPreview |
| POST run/orders/{orderRef}/cancel | ManualCancelCommand → OperationView + CancelReceipt |

全部POST（含预览）要求精确Host/Origin、同源本人有效session、JSON/CSRF及准确归属。预览只读取已有可信原公开证据、有界计算/核必要范围，业务持久写/预占/容量/Claim/发撤/恢复写0，不持业务锁跨用户交互；不隐式联网或重启来源预算。若必要外部证据不足如实显示受限，由原合法owner独立的有界来源工作处理，不以刷新按钮绕保护。普通GET/HEAD/SSE及 [TR-32原结果查询](QUERY.md#tr-32) 只读；不新增未定义的查询入口。

确认绑定原operationId、完整规范内容（原对象、实际量价或目标、影响、明确风险选择）、真实必要依赖/修订及确认摘要，后端重核实际原证据/有效条件，摘要/hash仅辅助，不是许可或可转让令牌；不另建持久预览表，不信前端自报确认过的事实。预览应带真实asOf/适用时间边界、必要值/证据引用及预期修订；不新增任意统一TTL或锁定市场。必要前提变化、实际影响/提醒依据变化或预览失效则STALE_INPUT/409，重新预览确认；用户编辑量价/阈值也须新预览。实际有证无关变化不机械拒绝；不能因显示值不变而忽略真实关键变化。已可靠成功原键先返回原实际结果（后续变化不覆盖历史），同键异内容CONFLICT，未知202/RESULT_UNKNOWN查原键、不换键。APPLIED仅指接纳或取消登记可靠成立，不表示已发/已撤/成交/经济应用；REJECTED只在确证本次未成或原明确拒绝时表达。沿原OperationView/Reason/400/401/403/404/409/422/429/503及5xx未知约定。实际历史/原结果只读查询见 [TR-28～30](QUERY.md#tr-28)、[TR-32](QUERY.md#tr-32) 及 [TR-37](QUERY.md#tr-37)，不为本功能重复建查询接口或SSE。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-10"></a>

## TR-10 人工LIMIT GTC卖出、低价提醒及原责任竞争

**P04正式用途补充：** SH仅真实STARTED及本人准确人工许可、P早序scope guard、S实际门、T/P真实原资源内最终核；新自动恢复门不单独授/拒合法人工。BT无本人卖出。已结束或删除封闭旧scope拒新写，原本人可靠回执可读。见[实时执行](SIMULATION.md#trading-shadow-execution)。

内部prepareManualExit / confirmManualExit / recheckFixedManualExit，HTTP见[共用合同](#manual-operation)。本人真实选择可独立归属的经济已核份额、部分或全部合法可卖数量及准确限价；允许亏损，免T/F/H/−L自动目标、不要求新Strategy Candidate。原买入logicalBuy/share及实际经济事实不改变。只按原有证管理及合法分配范围操作：原单share直接关联为通常入口；原已有多share合法责任且实际选择、归属、固定分配全集有证才可沿PF-22表达，不据此新增跨share打包卖出、FIFO/挑低成本、按比例自动分配、拆合仓或批量命令。未证合法分配不接纳。

### 1. 输入、预览及输出

| 类型 | 必要字段及实际语义 |
| --- | --- |
| ManualExitPreviewRequest | 准确scope/symbol/shareId及原logicalBuy/选择关联、本人输入精确limitPrice L>0、quantity n>0（本人全量选择须明确其本次真实数量），实际本人配置的低价提醒阈值theta（人类百分数，无损非负，初始建议5，非实测）；准确期望原对象/必要修订。 |
| ManualExitPreview | 真实原身份、本人原输入量价及阈值（不随刷新改变），完整Q及可独立占用的实际合法数量/尾量、相关订单/原占用/未决、实际费用规则/支付、必要真实量价/filters/来源/规则及客观保护，原低价提醒结果与证据、必要确认/限制/影响、asOf/原依赖/确认摘要。可证金额L×n及真实适用费用证据不是保证成交或已实现收益。 |
| ManualExitCommand | 原manualOperationId、原准确选择与L/n/theta、expectedDependencies、确认摘要及本人明确确认；低价提醒成立时明确接受本次低价风险，仅提醒参考不可用时须专门确认本次偏离无法核实；两种确认不互相替代，不由客户端默认true。 |
| AcceptanceReceipt | 复用TR-05原可靠结果、原manualOperationId→intent/request、固定MANUAL_EXIT SELL LIMIT GTC及原量价、实际份额分配及唯一reservation、实际原确认/警示证据/修订；非自动策略判断、实际成交或释放回执。 |

阈值为本人可配置原提醒参数，本批C类最小组织为人工卖出表单的明确输入（可用本人已有合法偏好作初值；无该偏好时建议5）；随本次预览/确认固定真实值，不另建全局设置API/持久化表，不新增“永久忽略”状态或擅定新的产品最大阈值。theta=0仍按原精确公式对所有L<R提醒，不能把0/空解释为关闭提醒；缺/非法值拒相应输入或由本人选定，不自动跳过风险。实际偏好持久组织若后续确需，按原权威与最小接口在J10核，不将该参数当策略配置或强制交易禁令。用户自行修改阈值不影响自动策略、不改本人限价；已确认实际内容不随之后偏好变化被重写。

<a id="manual-warning"></a>

### 2. 低价提醒的唯一精确计算

REAL采用[MK-18/19](../market/PRICE.md#mk-19)合法可信最新真实成交R>0及原用途、时效/覆盖（CURRENT_TRADE实际年龄上界严格<3s）；不是bid/ask、旧close、账户成本、最高H或模拟参考。theta为人类百分数，比较用精确整数/有理数：

- L<R 且 100×(R−L)≥theta×R → LOW_PRICE_WARNING，需要本人本次明确确认。
- L≥R 或上述严格差值未达阈值 → NO_WARNING（仅该提醒不触发，其它全部保护继续）。
- 本项R不可用 → REFERENCE_UNAVAILABLE，明确显示无法核实偏离，**只有其它所有实际必要保护均可证满足且本人本次专门风险确认**才可按原TR-A05=B继续。

等号提醒，不使用显示舍入、除法截断或再除100；R=100/theta=5，L=95.01不提醒，95及94.99提醒；L=100或更高不提醒；theta改为4时L=95.01也提醒。只比较偏离，不自动抬价/降价，不当最大亏损止损价。无R时不猜0或NO_WARNING；任何独立必需执行报价/动态filter参考、账户/来源/实际数量/费用支付、实际必要经济或占用证据缺失仍限制，若同一R还被其他必要规则使用，不能用本例外绕该规则。低价提醒缺证例外不适用于自动卖出、原保护或取消。

SHADOW按原人工许可使用自身合法此前已知适用完成1s参考及固定模拟条件，真实价格用途/时效不移植；低价提示若使用模拟参考必须明确其代理语义，不称真实成交R，不读取未来/停机补秒。不因模拟参考缺证绕原共同模型实际执行必需输入；本次真实提醒参考专门确认不授真实账户或未来观察权限。P04核模拟确认的实际时钟/展示与原规则；不新增人工BT。

### 3. 实际数量、费用及确认前后

1. 门外按PF-33 ACTION_RECHECK真实需求取得经济已核原share、完整实际Q/C、合法step及真实归属/实际未清责任；选择的n为本人精确合法量，n≤可证实际独立可用且本次范围足额。全量意图指其明确确认的合法可卖量（按原step核真实尾量），不把全部实际资产/整个logicalBuy或账户free强改为本次量；尾量仍保。本人输入L/n不合法则提示精确原因及可选合法范围，由本人重新选择确认，不静默tick/step对齐或缩量。原全量自动q算法不用于限制合法人工部分卖出；PF-35完整份额quoteExit不能拿n替q伪算部分经济P，也不调用solvePrice为人工求盈利门槛。预览仅表达可证原量价/毛额、实际适用收费/支付及原影响；实际双成本/利润由PF-22～25按真实Fill及d/Q结转，不另算一套预计部分盈利账。
2. 同[共用执行保护](#execution-common-protection)核真实规则/完整费用及实际范围（原正常卖费扣USDT或公共BNB，真实模型外提示按原规则限制），全部可信可达收费情景/原币支付及实际需要的估值/有限上界、实际适用filters/反向订单/STP、实际来源及两层占用/归属、身份、权限和客观禁写。已证经济及实际执行必要分量独立；无关H、自动信号/买入风险或纯提醒R缺证不一概禁止独立人工，但实际必需分量不满足则拒。本笔没有新买B或新容量，不为BNB逐单硬预占。
3. 预览揭示本次实际可用、冲突/未知原责任和风险选择，不取得资源。确认时按[TR-05原事务](#acceptance-transaction)全序、新RC及PF-37核同一原确认、实际完整选择/量价/提醒条件、当前必要经济/责任/规则/源及客观保护；前提变化则重新预览确认，不自动改变L/n/选择/theta或以旧提醒确认冒新的风险选择。所有必需条件通过才在T-ACCEPT中创建唯一原MANUAL_EXIT意图/请求、调用[PF-38](../portfolio/CAPITAL.md#pf-38)唯一实际份额预占/影响与原回执；不造新logicalBuy/容量、自动卖出快照或第二预占。原卖占用即时限制旧H/自动候选依赖，Strategy自行核冻结与实际阶段，不改变本人锁。
4. 已接纳后按原[TR-08/09](#n1-boundary)同一固定请求、唯一原调用Claim/Permit及最终H核必要当前性和实际原本人授权；不重新生成请求、不调用PF-38二次占位。新实际风险/确认必要条件改变或原依赖失效，限制未越H的原尝试、按可靠未交接与封旧路径处理，不重新提示后把新确认附到已固定原请求上复活发送；真正新意图须前次责任可靠收口后新预览确认。H先保原固定责任，不以行情刷新改量价/取消。合法SHADOW按自身可靠建单及原固定模型继续J07/P04，不走真实N1。

<a id="manual-conflict"></a>

### 4. 人工优先与原冲突责任

| 实际情况 | 必须处理 |
| --- | --- |
| 原自动Candidate尚未接纳 | 不存在预占或订单，不发取消；本人实际确认接纳与自动接纳争同一原资源排他/控制及实际影响，合法人工优先在有证原竞争路径封闭的范围成立。已接纳人工占用即限制冲突旧自动资格，不增加Strategy消费标记/全局暂停。预览不阻其它真实动作。 |
| 冲突自动请求已可靠接纳且确证未交接 | 仅在真实原操作及资源排他、全部迟到H/模拟建单路径封闭后，沿原有证未用关闭及释放（TR-12后续）解除准确资源；不发交易所取消、不删除Claim、不以无Claim日志猜未发。新的人工实际量价/影响须核真实闭包后的预览确认，不跨用户确认持锁或先重叠占位。 |
| 原请求可能已发/Claim或实际结局未知 | 保准确原身份及可能占用，先查原键，不能用人工优先猜释放、重领、补发或盲撤；本人只可操作实际有证独立不重叠量，必要共享影响仍核。 |
| 原有效自动卖单（可含部分成交） | 人工接管需本人另行预览确认准确单张取消，走TR-11原取消；禁止把人工卖出确认自动扩张为撤单授权。原取消/终态/真实Fill/费用/经济/余责可靠闭包后才按真实剩余量重新预览、再次确认人工卖出。 |
| 已有人工/第三方单、原买单或他share占用 | 不自动撤改；出售现仓不顺带撤原买单，不借他份额量。实际原允许的独立本人单撤仍逐对象核权限；E05不新增出口。 |
| 撤中新增Fill/费用/更正、终态但未核清 | 真实原事实继续TR-03/PF-03，原预览及实际依赖重新核；未知不等可用，不能静默缩量/重用旧确认。 |

例原share净量0.010，原自动卖占用0.010，本人拟卖0.008。若原单撤中实际卖0.004且剩余责任及费用全部可靠核清，现真实余量0.006（夹具正常非基础资产卖费、无其它变化）；旧0.008确认拒，需新合法数量及重新预览确认，不能自动卖0.006。取消ACK先到不代表余量已证；若最终全部成交无可卖量，不建新卖单。人工选择部分量与单张实际partial是两回事；模拟选定委托量仍按原共同全成/零成模型，不新增流动性部分成交。

已可靠人工订单保持原量价/GTC责任，真实成交/费/经济照实，原H冻结、J04真实basis实变及R05计划适用性在原责任可靠结束后由Strategy处理；本人卖出/取消不自动人工锁、暂停、关卖或清H。提示仅撤止损而未锁/关卖时，新合法正式轮仍可能按当前条件触发新止损；不自动永久屏蔽该share或复活旧触发。无强制平仓或自动补偿单。

### 5. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-10-T01 · V-01/18 X-02/22 | 错scope/symbol/share、无session/Origin/CSRF、BT运行中命令 | 准确归属/用途/安全，拒非法无写 |
| TR-10-T02 · V-09/10 X-04/24 | 本人合法部分量/全量、亏损、无关H/买入缺证 | 允许独立合法路径，不套自动目标或新容量 |
| TR-10-T03 · V-06/07/10 X-24/27 | 输入n超真实独立量、非tick/step、真实尾量 | 拒并真实说明，不静默缩量/改价或核销尾量 |
| TR-10-T04 · V-07/10 X-24 | 原完整share与多share分配、错原归属/成本未知 | 原准确选择/有证分配、未证受限，无新增打包/FIFO |
| TR-10-T05 · V-09/20 X-26 | R100、theta5、L95.01/95/94.99/100 | 不提醒/提醒/提醒/不提醒，等号触发 |
| TR-10-T06 · V-09/10 X-24 | theta4、L95.01；theta0与L<R；输入编辑 | 精确比较、重新预览确认；0不是关闭，原限价不改 |
| TR-10-T07 · V-09/20 X-26 | 仅提醒R缺证、明确本次专门确认或未确认 | 显示无法核实，只有明确确认且其余保护齐全可继续 |
| TR-10-T08 · V-05/09/20 X-03/26 | 提醒R与必需动态参考同时缺、支付/身份/禁写缺证 | 提醒例外不能放宽任何必需保护 |
| TR-10-T09 · V-01/04/18 X-01/02 | 预览重复/刷新、原输入/阈值变、伪造摘要/必要revision变 | 预览业务写及出站0；变化重新确认，不自动换值 |
| TR-10-T10 · V-05/08 X-03/27 | 同manualOperation并发/ACK丢、同键异确认 | 原接纳一次，同内容复用、异内容冲突，未知查原键 |
| TR-10-T11 · V-05/06/08 X-03/27 | 人工确认与自动未接纳候选同资源竞争 | 原全序/实际影响、唯一预占，不凭预览占位 |
| TR-10-T12 · V-05/09 X-03/04 | 冲突自动已接纳且证未H、已有Claim或未知 | 有证封路径才解除确定未用，不删除Claim或猜未发 |
| TR-10-T13 · V-05/07/09 X-04/27 | 原有效自动卖、本人仅确认卖出 | 不自动撤，须准确单撤确认及闭包后新卖出确认 |
| TR-10-T14 · V-07/09/10 X-04/30 | 0.010占用、拟0.008、撤中成0.004余0.006 | 旧确认拒，真实余量重预览确认，不自动缩为0.006 |
| TR-10-T15 · V-06/08/09 X-04/27 | 人工/外单/他份额占用、原买单、E05遗留 | 不越实际归属或自动撤改/顺带撤买单，旧周期无新增出口 |
| TR-10-T16 · V-07/10/20 X-24/26 | 真实收费/支付/filters/STP、仅预计可盈利 | 逐项必要保护，人工免盈利不免实际保护 |
| TR-10-T17 · V-05/08/09/15 X-03/05 | 暂停/关卖/锁/自动恢复门、客观禁写 | 独立本人许可、不解锁/恢复；禁写仍发撤0 |
| TR-10-T18 · V-04/05/08 X-03/27 | PF-38暂定成功外层失败、卖占用及旧H | 同事务全成全败，原占用即时限制旧资格，不写H |
| TR-10-T19 · V-05/09/20 X-03/26 | 接纳后本人输入/必要确认依赖变化、H前后 | 原固定请求不改，不借新确认复活；H先保责任 |
| TR-10-T20 · V-07/10 X-04/24 | 实际人工partial/尾量及双成本、H/计划 | PF-22～25真实结转，原责任清后J04/R05适用，不另算账 |
| TR-10-T21 · V-09/10 X-04/30 | 本人单撤止损未锁/关卖，新合法正式轮 | 明确提示可重新触发，不自动补单/永久屏蔽 |
| TR-10-T22 · V-12/13/15/18 X-07/31 | SHADOW合法人工部分委托、未来/旧秒或真实账户、普通GET | 模拟合法原参考及全成零成，真实私有调用0，读业务写0 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-11"></a>

## TR-11 准确单张取消、PF-32原保护失效及共用N1

**P04正式用途补充：** SH单张本人取消按实际早序/同一原操作及实际订单真实责任；正常END原内部全未结收尾仅真实原结束授权，经原closeExecutionForEnd，不开日常批撤。BT截止GTC/跨截止IOC不虚构取消。

本人previewManualCancel / confirmManualCancel，后端共用registerOriginalCancel / prepareOriginalSafetyCancel / recheckOriginalCancel（Trading内部）。本人HTTP沿[共用合同](#manual-operation)，安全撤核与R05实际授权从后端原合法责任进入，不向前端公开选择任意取消授权类别的命令。不增加批撤、cancelReplace、自动重挂、第二取消执行器或独立状态机。

<a id="cancel-authorities"></a>

### 1. 三类授权及原对象

| 原授权（逻辑分类） | 必要特有前提 |
| --- | --- |
| MANUAL_SINGLE | 本人准确单张原对象、合法可操作范围、实际目标/余责预览及明确确认；原实际自动买/卖或人工卖单按原允许范围。不得借单撤确认授新卖出/接管，非任意账户/遗留订单。 |
| ORIGINAL_PROTECTION_SAFETY | 仍有未成交有效责任的原QSP自动卖单、可靠经济更正确切影响原授权；PF-32原整单或独立实际数量保护有证失效、实际原安全授权/原目标，见下节。不需新Candidate、替换可行性或再次逐单本人审批。 |
| STOP_TAKEOVER | R05实际有效止损触发/计划、同share原自动止盈准确责任、原有效接管Candidate登记依据及真实条件性替换可行性；主运行/关卖/原锁/恢复门与H02均适用。实际完整接管编排见 [TR-13](#tr-13)；本功能只定共用取消接口/原授权必要字段及真实N1边界。 |

三类均核准确账户/环境/作用域、原目标/真实覆盖、当前取消权限、实际条件/原依赖及客观禁写。本人单撤与PF-32安全撤核不因普通停买/本金不足、暂停、关卖或人工锁本身而取得或丧失独立资格；R05属于自动接管仍受原自动卖出控制/锁/恢复/H02约束。三者都不要求通用新买B、自动盈利门槛、新单报价或信号；若特有前提本身需要实际证据（如R05替换的必要规则/费用/支付，PF-32可比费及原保护），必须具备该必要证据，不能借“取消不需报价”绕其授权。客观隔离、灾后、账户身份/实际真实出口不可信发撤0。安全撤核与R05不自动取消人工/外部订单，不从另一类失败转换授权。E05本人在Binance处理旧周期，QSP只核对，不新增遗留发撤。

### 2. 本人预览、原CancelOperation及回执

| 类型 | 实际必要语义 |
| --- | --- |
| ManualCancelPreviewRequest | 准确scope/symbol/orderRef及实际期望原状态/事实修订；orderRef为原可访问单张订单身份，REAL后端解准确exchange/environment/stableAccountIdentity/symbol/orderId及可证原clientOrderId/request关联，SHADOW原simOrder；不得传列表、模糊symbol或目标裸ID。 |
| ManualCancelPreview | 实际原目标/原量价、方向/订单状态/已证成交及准确未成交责任、原占用/费用/经济未解及适用限制、已有未决取消、实际影响/必要确认及依赖/摘要/时点；显示原单可能继续成交，取消不保证释放资产、不自动卖出/重挂；本人单撤止损后新合法正式轮仍可能触发。 |
| ManualCancelCommand | 原operationId、准确单张目标、原预览摘要/expectedDependencies、本人明确确认原取消必要未成交责任；不能修改量价或将取消变成新订单，变更实际确认前提须重新预览。 |
| CancelOperation | 唯一原cancelOperationId（本人原operationId唯一映射；自动沿实际原授权/原动作稳定映射），准确scope及真实/模拟域、原单固定复合身份/原request、授权类别及真实原授权/实际证据、原取消内容/hash/版本、实际必要未成交责任及当前性引用、原登记结果/回执、与原Claim/发送知识/事实结果的关联；无新卖出预占。 |
| CancelReceipt | 原操作身份/原目标/授权、可靠登记或已核无取消对象/明确拒绝/未知及原回执、实际取消发送知识与目标订单事实/余责/经济完整性分别表达，准确未解范围及Reason；APPLIED指原操作登记可靠而非已撤。 |

若原单仅有未接纳Candidate，无交易所取消对象；若确证未越H的原已接纳请求，按原有证未交接关闭处理，不伪造ExchangeOrder/外部取消（TR-12完善）；已可能发且原订单身份/实际覆盖未证先核原请求，不盲取消。qr=0且无有效未成交对象，不新增取消H；有证已无对象可返回原实际NO_CHANGE/准确原因，保必要原结果及未清经济，未知则不假NO_CHANGE。

本人确认先查原可靠操作结果，再核当前真实目标/预览和实际必要确认条件。目标实际余量/责任或其它确认前提变化先重新预览，不在确认时自动改目标或偷偷更换取消授权。登记后原固定取消目标及原正文不变；H前若新Fill/事实改变实际必要依据，依各原授权重新短核已准备适用证据，不以新情况改原确认。实际变化使原授权/确认不再适用则限制旧尝试；对尚有真实目标且原确切确认仍可证适用的事实，不凭仅无关变化拒绝，也不承诺阻止撤中成交。取消的原操作许可不是永久授权，不把自动Candidate TTL机械作为已可靠登记取消的结果或责任到期时间；R05登记时必须有当时合法接管Candidate，此后仍核实际H02及替换条件，失效不复活。

<a id="pf32-safety-cancel"></a>

### 3. PF-32原整单及独立数量保护的实际调用

严格继承J03-5 A-01方案A及[PF-32原主定义](../portfolio/ECONOMICS.md#pf-32)、[PF-37原保护接缝](../portfolio/DECISION-INPUT.md#protection-currentness)。不重新选择方案B、不按剩余独立分配M0、不新增Portfolio第六方法或第二利润账。

1. 唯一触发源为真实可靠经济更正确切影响原自动卖单的原授权/经济或数量保护（PF-25原后继闭包、PF-03实际应用/回执及实际影响范围）；正常partial、普通价格/BNB估值变化、暂缺证、切版/新T/F/H、普通重启本身不触发。以原真实受影响根/原单引用作有界后端查核，复用原事实/影响/经济应用的可靠发现与必要原请求核查，不新增每单独立持续监控线程、保护扫描表、消息平台；实际缺可靠经济闭包时保待核与原限制，不先宣布原保护失效。
2. Trading门外从原可靠OriginalRequest/ExchangeOrder及实际原授权取OriginalProtection：准确scope/稳定账户/原request/orderId/share/logicalBuy、原固定p0/q0/M0、原B/Q0/C0、原卖出快照或BT固定条件、原授权/计划/原收费及精确版本。核真实逐Fill覆盖、实际原名义未成交qr、原可靠更正/事实修订及实际原责任，不从当前Q/step/free或消耗d反推qr。原M0为原T_eff/F_eff/−L，不用当前T/F/H或新固定S重算；原已可能发但无可靠订单身份不得直接发安全取消。
3. 实际调用既有PortfolioDecisionInput.readRoundBasis(scope, DecisionDemand{use=ACTION_RECHECK, responsibilityDemand=本原OriginalProtection+原订单及逐Fill覆盖/qr证据+原更正根/必要保护需求})，只请求该准确原单/保护范围和适用必要资源，不扫全部历史/所有share。Portfolio固定一致事实及准确经济闭包、复用PF-32内部prepareOriginalProtectionBasis/evaluateOriginalProtection，返回responsibilityFacts中真实FactPart&lt;ProtectionAssessment&gt;、原同单R_done/Cr/全情景和独立数量、真实可比归因、实际依赖/未解范围；不得以任意调用者数字充真实原证据。若现有原投影不能可靠核实原对象/范围/可比上界则UNKNOWN，保护实际范围、报告工程接缝，不伪造公开方法或借quoteExit/solvePrice取代整单。
4. 经济核查直接复用PF-32：
   P_order = R_done + min_s(qr×p0 − u_r,s − V_r,s − Cr)。
   R_done只同原单真实已实现完整收益（含可靠更正），Cr为原保护范围未结转完整成本含真实尾量，不能混其它订单收益或重复成本/费用；原qr不是新订单step对齐q。全部真实可达余量收费情景及跨Fill/整单量化适用上界、前后可比/真实更正归因必须有证。P_order≥M0（含等号）保持经济保护；确证可靠更正使P_order<M0才提供经济失效证据。独立数量/归属保护另核真实资产能否承担准确未成交qr；经济达标不能掩盖确证数量失效，缺证/未知不当确证。只在相应失效证明本身完整可证且实际取消前提充分时可使用原独立安全授权，不为其要求无关另一保护的新盈利条件。qr=0且无有效未成交对象不发取消。
5. H01普通BNB估值超L或原已覆盖收费路径普通变化不是新撤核依据；采用原授权可比口径，真实历史费/成本/数量更正依原闭包；无法分离估值普通变化与实质更正时待核。普通quoteExit的当前完整份额P、重求最低价、较保守上界的变动都不能代整单确证失效。结果保真实原值/证据及各必要修订，不只存hash。只有真实原授权与独立失效证据适用才进入原安全取消登记；原失效结论不是取消许可。
6. 门内按[PF-37 verifyCurrent](../portfolio/DECISION-INPUT.md#pf-37)核已准备的准确原依赖、真正实际最新原订单/未成交责任、真实原授权/失效及可比归因、当前取消权限/客观禁写。新实际Fill/更正、集合/必要证据改变退出重取，不能在门内重新分页/计算闭包。若原失效不再有证、变为保持/待核或无实际取消对象，未越H的原取消不放行（原责任按事实保留），不转R05或本人授权；H先实际原取消责任继续。实际共用registerOriginalCancel及原N1见下一节。

原精确静态夹具（非真实费用实测）直接沿PF-32：原C更正1020、q0=10、p0=101、M0=10，已成5得525（零费有证），R_done=15、Cr=510、余贡献=−5，整单=10等号保持；原p0=102/q0=10/M0=10，已成4得408、成本400、实际费4→8，余贡献6，则整单10→6，可靠更正和可比依据全证才有失效。即使前例整单达标，若原准确qr=5而真实可承担量经可靠更正确证仅4且其它必要证据充分，独立数量失效仍可进入原安全撤核核准；若只是free显示4或真实占用未核，则不能推出失效。此处不重复实现PF-32算法，不改变原确认方案。

<a id="cancel-transaction"></a>

### 4. 原取消登记、同一目标竞争与实际一次出口

1. 门外按实际授权准备原目标/实际未成交责任与真实证据；本人用原确认，PF-32用原实际ProtectionAssessment，R05用实际接管及条件性替换依据（仅假设同一原责任可靠解除，不占新资源）。CancelOperation自动原键按实际稳定原单及原授权动作/原证据关联；不因扫描次数、刷新、时间戳、失败、不同原因标签生成新键。具体物理幂等键与有界索引沿原DATABASE及J06-5/J09待验，必须能准确辨认同一未决原动作，不把新修订直接当新许可。
2. 按SYSTEM全序：REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account→Trading原请求/原目标订单及相关原取消→Portfolio实际公共/运行资源→末端实际份额等。所有三类取消竞争同一准确目标订单责任排他（非另设租约/锁表），先核原同键及全部相关未决取消/实际目标覆盖；对同一目标已登记未成/已Claim/可能发/提交未知/原结局未明的原取消，不登记或发送重叠第二取消，即使不同授权或后来的更正更严重；复用/查原可靠结果，不将旧取消改授权标签或更新payload。若先前原取消已可靠核清，实际目标仍有可取消责任且当前独立原授权充分，才允许真正新的合法原操作；本人须新预览确认，自动须当前原实际授权/必要新合法轮或真实保护核查，不自动重试、无界重发或用新ID绕一次性。
3. 在同一原登记短事务核原可靠结果、实际目标/原授权/条件、原当前性与原事实/影响；保存唯一CancelOperation、原固定取消正文及实际授权证据/必要依赖、原回执与Trading自有实际责任影响，凡影响经济资格/未清责任的真实变化按既有PF-02同事务登记准确P影响（不为无经济变化造虚假根）；不独立先释放旧占用、不调用PF-38、不建立新卖单或新容量。登记失败/未知不发布成功或进入发送，保原可能取消责任。可靠登记不是目标订单已经取消。
4. REAL仅从原可靠登记及合法同一正常执行路径进入[TR-08](#n1-claim-h)原T-CLAIM/同一明确COMMIT原调用OneShotPermit/最终H。固定原cancelOperationId、实际原单/业务正文及实际签名/来源预算；门外准备、门内各owner合取及实际短核，不套新单报价/买入预算/Candidate通用TTL；按三类授权各自必要证据。新事实影响或客观禁写在H前成立则旧取消不得越H；R05额外主控/关卖/锁/H02失效在先同样拒，安全/本人独立另核，不借相互权限。H已发生保实际原取消责任，后续不重签/重领或换操作键。原单仍可能继续撮合；不使用部分取消改单/批量取消/ONLY_NEW降级。模拟仅准确原simOrder及同样原排他/原操作与自身合法历史/实时处理顺序，原可靠本地取消/观察竞争按 [共同模拟顺序](SIMULATION.md#simulation-common-order)、[TR-17](SIMULATION.md#tr-17) 仍须实际工程验证；不取真实门/Account/Claim/Permit/H。
5. 原取消登记、Claim或回执COMMIT未知，按TR-05/TR-08原排他、旧事务结束后新RC核完整结果并封迟到路径；查询发现Claim不授恢复。可能已H只查原身份/真实覆盖，404/-2011/空活动单/超时/明确拒绝不等目标终态或无Fill；普通重启不产生新撤单，仅已登记原责任核查，不能自动重新发送。前次有证未交接且封闭，或原取消真实结局/相关责任可靠核清后按真实剩余条件收尾；真正新取消仍需上述独立授权，不自动循环重试。
6. T-RECEIPT按[TR-09](#t-receipt)进入原T-MERGE，实际取消结局与原单成交、费及经济分别归原根；先来Fill、后到取消ACK及迟到Fill一律接纳真实事实，不把取消当无成交或回滚实际收益。原真实T-PAGE/T-MERGE/PF-02/T-ECON无空窗，取消ACK不清后继pending。只有原单终态、实际成交/费用/经济及实际余责有证闭包后，才沿PF-10/13、TR-12可靠解除确定未用原占用；尚有持仓、尾量或未清责任不关闭logicalBuy容量。H冻结及R05触发/计划按实际basis与J04原状态路径，可靠结束后新合法轮才可能形成新自动退出；人工接管重预览确认。取消成功不自动重挂、追价、补卖、解锁或恢复旧Candidate。R05实际完整替换及共同模拟模型仍J07，不在本批新增接管任务/自动建单。

### 5. 最小数据及资源

复用原request/order、CancelOperation、DispatchClaim、原操作回执、TR-03实际事实及P自有影响/经济回执、原授权/更正可复核引用；不存第二成本/原利润账、专属安全撤核表、接管任务表或新发送状态表。原取消实际必要非秘密证据及原防重身份按R07/E05及J09/10/P05安全保留，不因取消结束/旧明细清理重领旧Claim。普通GET/SSE不触发安全核查、预览或发撤；有界后端原保护核查依实际相关可靠更正/待交与原责任发现，不重算历史H或扫描全部原订单。门外批读实际必要集合及同原有证经济内核，按PF-29等实际资源预算，不在共同短门大算或等待网络。若真实当前性/作用范围/来源或取消原语未证，保护实际依赖并报告，不以文档通过启真实操作。真实权限、适配、来源及本地事务/并发/故障验证保J08和工程。

### 6. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-11-T01 · V-01/18 X-02/22 | 错scope/裸orderId/错账户/批量/跨源/BT人工 | 拒非法、精确原单及权限，非批撤 |
| TR-11-T02 · V-09/18 X-04/22 | 本人原自动买/卖/人工单预览，刷新或确认缺失 | 预览无业务写/发撤；准确本人确认，不顺带其它单 |
| TR-11-T03 · V-05/09 X-03/04 | 原目标/必要余责/确认修订变化、同键异确认 | STALE_INPUT重预览/CONFLICT，不改原正文/授权 |
| TR-11-T04 · V-05/08 X-03/27 | 同operation并发、登记ACK丢、后续目标终态 | 原结果复用，未知查原键，APPLIED非已撤 |
| TR-11-T05 · V-05/09 X-03/04 | 三类授权各自输入、不满足特有授权、错标签 | 原授权独立，拒相互借用或失败降级 |
| TR-11-T06 · V-05/09/15 X-03/05 | 暂停/关卖/锁/普通停买，独立本人/安全/R05 | 前两各核独立合法性；R05受自动卖控制，不解除其它保护 |
| TR-11-T07 · V-05/18/20 X-03/26 | 账户隔离/灾后/真实出口未证、当前取消权限缺 | 发撤0，原真实事实/未清责任保留 |
| TR-11-T08 · V-05/09 X-03/04 | 未接纳Candidate、证未H原请求、可能发但目标未证 | 无假外部取消；原封闭/查键，不猜释放或盲撤 |
| TR-11-T09 · V-07/10 X-24 | PF-32 R_done15+余−5=M0=10 | 等号保持，不套余量独立目标/他单收益 |
| TR-11-T10 · V-07/10 X-24 | 原费用4→8、R_done4→0、余6、整单10→6 | 可靠可比更正确证失效才有安全撤核依据 |
| TR-11-T11 · V-06/07/10 X-24/27 | 整单达标，qr5实际可承担4确证/仅free4 | 独立数量保护，缺证非失效，不缩qr |
| TR-11-T12 · V-07/10 X-24 | 原C/尾量、qr与d不同、他单收益、已发生费 | PF-32准确原范围与余量情景，不重复结转/舍弃尾量 |
| TR-11-T13 · V-09/10/20 X-04/26 | H01普通BNB超L、真实历史费更正、口径不明 | 普通变化不授撤，真实可比更正核，未证UNKNOWN |
| TR-11-T14 · V-05/07/10 X-03/24 | 普通partial、行情/新T/F/H、切版、重启、费未知 | 新独立安全撤核0，原量价/M0/责任保留 |
| TR-11-T15 · V-04/07/10/19 X-01/24/27 | PF-33 ACTION_RECHECK原责任投影、错原M0/qr/范围或预算不足 | 复用唯一内核及准确证据，UNKNOWN不绕第六方法/普通quote |
| TR-11-T16 · V-05/08/10 X-03/27 | 确证失效后新Fill/更正、原必要依赖变化 | PF-37真实当前性及独立授权重核，门外重取，不越旧依据 |
| TR-11-T17 · V-05/09/10 X-04/30 | R05有效触发/同share止盈、替换不可行、旧Candidate | 真实条件性替换，未证不撤、不新预占；登记时原候选合法 |
| TR-11-T18 · V-05/08/09 X-03/27 | 同目标本人/安全/R05同时登记、不同键/授权、旧取消未决 | 原目标排他与唯一未决责任，不重复取消/换标签 |
| TR-11-T19 · V-05/08 X-03/27 | 原登记/影响/回执任一失败、Claim未知 | 同事务可靠或待核，无半成/发送，无第二预占 |
| TR-11-T20 · V-05/09/18 X-03/04 | 单张取消N1、无需新买B/信号、客户端重送企图 | 共用四防线/一次H，实际授权仍核，重送0 |
| TR-11-T21 · V-05/09/10 X-03/05/30 | R05控制/H02失效先于H或H先，关买 | 失效不越H，H先保责任；关买不单独失效触发 |
| TR-11-T22 · V-05/08/19 X-03/08 | -2011/404/超时/Claim查询/重启、原取消未知 | 不证明目标终态/未成交、不重领、不换键重试 |
| TR-11-T23 · V-07/08/10 X-04/27 | 取消ACK与撤中Fill/迟到费/T-ECON竞争 | 真事实原根、无空窗、旧ACK不清新pending，不先释放 |
| TR-11-T24 · V-06/07/10/17 X-04/27 | qr0无取消对象、原单终态尾量/未清费用、仍有share | 不多发取消；有证未用才释放，容量独立，不自动重挂 |
| TR-11-T25 · V-05/07/17/18 X-03/04 | 人工/外单无自动授权、E05旧周期/冻结成绩、普通GET | 不新增外部授权/旧出口，不重算旧成绩或读触发撤 |
| TR-11-T26 · V-12/13/15/18/19 X-07/31 | SHADOW准确本地取消/观察竞争，BT内部原路径，真实调用企图 | 原独立模型/有证本地顺序；真实门/私有调用0，P04验证 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-12"></a>

## TR-12 原责任可靠关闭、确定未用释放及有界核查

**P04正式用途补充：** 模拟原确定未用、取消/观察与真实旧责任按[BT](SIMULATION.md#trading-backtest-execution)、[SH](SIMULATION.md#trading-shadow-execution)实际门内当前性及原效果核查；不能因原终态或删除清除未清经济/占用，已成原事实独立。

**recoverOriginalOutcome / prepareResponsibilityClosure / closeOriginalResponsibility**（Trading内部职责，非独立释放/补发/核对HTTP或新公开Java接口）。承接[原T-ACCEPT](#acceptance-transaction)、[N1](#n1-boundary)、[T-RECEIPT](#t-receipt)、[原取消](#cancel-transaction)、[PF-02/03](../portfolio/ECONOMICS.md#pf-02)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[PF-13](../portfolio/POSITION.md#pf-13)、[SYSTEM原未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE原子集合](../../03-DATABASE.md#transactions)及固定批准V3账户核对（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md`；现行：[Account/SOURCE ac-04](../account/SOURCE.md#ac-04)、[Account/SOURCE ac-05](../account/SOURCE.md#ac-05)、[Account/RECONCILIATION ac-06](../account/RECONCILIATION.md#ac-06)、[Account/RECONCILIATION ac-07](../account/RECONCILIATION.md#ac-07)）。本功能只组织准确原责任、原实际闭包/回执及原owner调用，复用原事实归并、经济目标差额及内部容量算法；不新增结算表、关闭状态机、独立释放事务、第二占用或恢复队列。

<a id="closure-evidence"></a>

### 1. 实际输入输出及完整责任范围

| 逻辑分量 | 必须表达 |
| --- | --- |
| OriginalRecoveryKey | 准确原scope/symbol/执行域；REAL稳定账户/环境/交易所及原AcceptanceKey、intent/request、固定clientOrderId、适用复合orderId、原cancelOperationId及原根/交付/操作身份；未证orderId如实待核。模拟准确原run、原request/simOrder/原观察；不凭当前同symbol运行替代。 |
| OriginalOutcomeEvidence | 原T-ACCEPT完整可靠集合/回执、原Claim插入与原结果知识、原发送H或有证未交接及全部迟到路径封闭证据、实际发送知识、准确原订单/各取消可靠结果、真实未成交/成交范围及实际冲突；互相独立，不以某一成功状态包办。 |
| ClosureDemand | 本次实际原责任影响身份及关闭用途、实际资源/原请求/订单/取消、所需资产责任分量、原logicalBuy及全部相关share/尾量/费用/未清来源范围（按实际动作）；区分只终结原未用订单责任与整个logicalBuy关闭。不得由调用者指定任意释放量或清除未知范围。 |
| ClosureEvidence | 原实际终结/未交接/未受理依据及适用范围、真实Fill/fee原根/覆盖/归属、实际已消费/未消费/可能新增负担及真实并集、原Account R/C/G与实际当前源头、T-MERGE/PF-02影响回执、PF-03经济已应用/未解范围与consumedRevision、各原结果、实际闭包/资源及真实时点。所有必要零量、无Fill及无费均须证。 |
| ClosureResult | 原实际请求/取消/责任及适用依赖、逐分量可靠已消费/确定未用已解除/仍未清或不适用、原有效资源/影响及对应P回执、logicalBuy实际容量（仍占/可靠关闭/待核/不适用）、实际H阶段所需闭包证据及Reason；返回的准备/读结果不当可靠应用回执。 |

逻辑结论按原事实及Reason组织：已可靠未发生/已可靠成立、实际未清/有证关闭、证据不足/冲突、提交结果未知。非新增持久枚举。原单终态、取消结局、发送知识、原经济应用、资金可用性、容量及Strategy状态各有独立证据。未证部分不得填0、NONE、CLOSED或用其它分量成功推导。实际关闭的最小安全范围为有证不再消耗且确已处理所需事实/费用及原前序的具体责任；有证独立分量允许原合同的精确应用，不能把未解整体说成完整关闭。

### 2. 原责任结局及实际关闭前提

| 实际原状态 | 原核查/关闭边界 |
| --- | --- |
| 原Candidate未接纳 | 无实际原reservation/logicalBuy新增效果；原历史仍可读，失效不复活。若原接纳结果不明不归本分支，查完整原T-ACCEPT。 |
| T-ACCEPT未成或结果未知 | 原排他及新RC查intent/request、P唯一预占、适用logicalBuy/容量、原回执及真实后继；只有确证未成且旧迟到写封闭才无新增效果。不能把P单行/旧查无当原结果或补半个接纳。 |
| 已接纳且有证未交接 | 即使原Claim存在亦可能属此类；证明原执行不能再越H（模拟不能再可靠建单）、准确原事实/原调用结局及无其它可能消费，再按原责任变化可靠交付P核确定未用。无需虚构交易所订单/外部取消；已Claim保唯一Claim。 |
| Claim提交未知或已存在但H不明 | 不创建或重建Permit、不猜未交接；保原可能责任。查回Claim只能证明其持久记录，不授真实发送。旧执行者退出仅封后续调用，不排除之前H。 |
| MAY_HAVE_BEEN_SENT | 按原准确clientOrderId/原复合身份及来源覆盖查；超时、-1006/-1007、5xx、一次-2013/404、空活动单或预算耗尽不证未受理。没有确证终结则长期保责任/实际限制，不补发或盲撤。 |
| NOT_ACCEPTED_PROVEN | 仅原有证真实响应及实际适配语义确证该次未受理，并核全部其它原可能责任及事实/费用覆盖，方按准确范围关闭未用。后来权限错误、另一请求拒绝不证明该原请求未受理。 |
| ACCEPTED_PROVEN且实际仍有效/撤中 | 保实际未成交可能责任、已成交/费及原占用；不以原IOC预期、GTC年龄、候选过期、当前控制/策略或取消已登记/ACK强制结束。 |
| 原订单终态（全成、零成结束、部分成后结束等） | 有证终态及实际无可能继续原撮合的范围，并核真实Fill/逐费项、实际消耗/归属/必要经济/影响及相关取消未决、来源覆盖。交易所状态字样不单独证明全部已知；可确证独立未用分量按PF-10，其余待核。 |
| 原取消失败、已受理或结局未知 | 取消自身结局与目标原订单独立；失败不证未成交，受理不证余量为0，未知不重复取消/替换。即使独立目标终态已证，仍分别核原取消及其可能实际影响/迟到路径，不把任意ACK当关闭回执。 |

原真实已发生事实无论来源到达顺序、原控制、目标容量或旧授权失效均按TR-01～04/PF-03接纳。确证关闭不是宣称未来不会发现历史迟到更正；只按当时可靠证据及适用范围成立，后来真实事实依N2/N3原根与作用范围重新限制及应用，不以人工确认代替真实证据。

<a id="bounded-original-check"></a>

### 3. 原请求有界核查：先已有事实，再必要来源

1. 触发限于原可靠持久未决请求/取消/交付/影响、原正常后端有界处理、原合法恢复或已授权的实际核对工作；不由GET/HEAD/SSE、前端列表刷新、轮询或重复点击触发外部读取或写恢复。原Trading工作先以准确原身份及实际索引有界读取已有回执/事实/交付，使用稳定原键扫描真实未决集合，复用TR-04原待交；不为每单创建专属线程、轮询器、定时重试或永久待办表。固定一个候选本地批上限100个原责任键（C类待验初值），受实际资源/时限约束，保真实续接位置、不能永久跳过早期未清项；批量截断、无结果或本次预算结束不表示已穷尽。
2. 通过现有AC-01 Account公开readImpact/readPending/readObservation读取已可靠保存的实际覆盖、来源/影响及不可变证据，按原TR-03合并实际需要的已存事实；AC-01 ACK只在相应接收可靠且完整后独立提交。通过PortfolioEconomicDeliveryApi.readEconomicReceipt查准确原交付/根/修订，必要readRoundBasis(ACTION_RECHECK)固定相关原责任及闭包分量；不反读S/P/A私表、不用最大revision/最新正常值替旧结果。已存事实本地可靠处理不消耗新外部读预算，但有实际本地批次/资源限制。
3. 仅必要证据仍不足时，按固定V3来源核对§2～5（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md`；现行：[Account/SOURCE required-coverage](../account/SOURCE.md#required-coverage)、[Account/SOURCE coverage-algorithm](../account/SOURCE.md#coverage-algorithm)、[Account/SOURCE ac-05](../account/SOURCE.md#ac-05)）确定实际R：稳定账户/环境、symbol、原orderId或origClientOrderId、真实订单状态与成交/费及必要外单、相关共享资产/锁定、实际原时间/ID及先后、未知范围/旧G缺口。实际查询能力、ID唯一域、历史保留/边界、分页、完整性和比对语义须有真实证明；不把单端点成功、时间相近、最大ID、短页/空页或余额相等当覆盖。不为精简漏仍有效的久远GTC、原有未决根或其他symbol相关占用；也不请求无关全部账户生涯。
4. **公开来源接缝（现行已定义，真实工程仍待验）**：AC-01四个公开方法只读/确认已存观察、影响及待交，内部persistPage处理已有合法READ_HANDOFF。[AccountSourceDeliveryApi原AC-05](../account/SOURCE.md#ac-05) 已补充 `requestAcquisition(AcquisitionDemand)` 与 `readAcquisition(AcquisitionRead)` 两个明确方法，原J06-5-N02设计接缝已落实。TR-12先读自身原事实/原回执、AC-01已存观察/待交/影响及P公开回执（必要PF-33/37）；只有实际证据不足才在门外以准确原责任及实际R需求短提交requestAcquisition，可靠登记或共享原work/续接后返回，不持门等待网络，不生成事实、资金或写许可。后续合法有界后台消费readAcquisition/readPending/readObservation/readImpact，按TR-03/04及P原接收链处理；readAcquisition及readObservation均只读，不隐式取网、调度、解密、重试、恢复、经济写或发撤。原R/C/G、实际范围、来源能力、预算、原工作与回执按 [Account/SOURCE required-coverage](../account/SOURCE.md#required-coverage)、[Account/SOURCE coverage-algorithm](../account/SOURCE.md#coverage-algorithm)、[Account/SOURCE acquisition-work](../account/SOURCE.md#acquisition-work)、[Account/SOURCE acquisition-budget](../account/SOURCE.md#acquisition-budget)、[Account/SOURCE acquisition-status](../account/SOURCE.md#acquisition-status)；不通过Trading私有读适配/凭据绕Account，不通过P反向取证。登记未知按原键核实际结果，不以work状态或已存页替实际核清；真实来源端点/能力、事务或调用边界缺证即保原责任待核，不能释放或放行；独立已存有证事实仍按原合同应用。原来源获取不等本人新交易或撤单授权，不新增方法、HTTP或第二权威。
5. J08外部获取继承原工程初值（非已验证）：每账户一项active work、最多一个网络请求在途；slice最多8数据页、12次全部私有读、30s，单次≤5s；work最多16个端点范围，每范围≤24h，最早旧G至少保留2数据页预算；常规30s周期、循环最小间隔1s、近期120s重叠仅回读策略非迟到上限；占已知剩余IP预算至多20%并核共享维度；同slice原页最多再试1次，跨slice退避1/2/4/8/16/32/60s，429/418按可证Retry-After与退避较晚者、未知等待不猜解除；同slice比较最多2次一致输入重取/发布尝试。更严真实来源/权限/资源限制优先，所有计数/耗时真实累计，不因目标请求数、页面、Key、重启或重建work重置。保存原R/C/G、续接、真实已耗预算/原因及notBefore；slice结束、work完成、当前实际RECONCILED三层分开。预算不足保未决，不无限递归、不用查询次数证明未受理。现行具体预算定义见 [AC-05预算](../account/SOURCE.md#acquisition-budget)；实际数字仍待真实来源及工程核验，不套公共行情预算或N1写重试。
6. 私有读仅原Account授权、实际READ_HANDOFF（与发送H严格不同），门外准备、REAL短门内核真实binding/credential/READ、时钟/等待及来源预算、固定准确acquisitionId及规范pageRangeKey后释放门，网络等待门外；未证不取。每次真实读取前原获取身份固定；原存储未知先查此原ID及旧迟到路径，合法重新读取才用新acquisitionId，仍是同实际范围/外部事实原根。无Claim/Permit/发撤或重新签名发旧交易请求。DB不可用停止新外部扫描，已有响应真实处理。真实Key/权限变更后旧合法读的晚响应可保存原事实，不刷新新权限/时效。
7. 来源先AC-01 T-PAGE可靠保存真实R/C/G/观察/待交及影响，Trading TR-03 T-MERGE同事务登记P影响，再按TR-04/PF-03交付与应用；直收原真实响应仍走T-RECEIPT，不另造Account观察。只消费有证完整原关联；不能从外部查无或接收失败生成虚构拒绝/终态。实际查到原单、Fill、费用及其它事实都归原身份，补原orderId映射不立新根。真实来源和当前性不能由原结果查询按钮自行恢复；不以读预算为写许可。

<a id="closure-transaction"></a>

### 4. 原责任关闭与确定未用释放的实际调用闭环

本批明确已有公开合同的充分语义与边界：PF-02接受准确原责任影响身份（非必须Fill根），PF-03 EconomicApplyCommand接受原责任影响身份及已可靠事实/原证据，ComponentKey包含原预占消耗/释放、容量。故原无Fill关闭可沿该既有交付办理，不新增虚构Fill、AUTHORIZATION_FLOW或第二经济应用根；不使用PF-38反向负预占或以verifyCurrent写释放。Trading不自行计算/提交目标余额或应释放金额。原PF-03实际接受该原责任事实及物理映射、回执对齐须工程验证；若实际不充分则保限制并报告缺口，不能用空经济命令/虚假目标或扩接口绕过。

1. 门外由Trading固定准确原T-ACCEPT/Claim/取消/实际发送知识与原可靠后继、原订单及真实Fill/fee覆盖、实际资源和关闭范围。未交接本地路径必须确证全部原迟到写/发送/建单/取消路径封闭（原同一操作排他及实际栅栏；必要时旧JVM确证退出，不用interrupt/Future.cancel/心跳超时夺门），并核是否已有H/实际外部责任；不能仅凭程序已退出推断未发送。封闭的是原操作后续效果/发送机会，不拒收已发生事实的迟到交付。原真实外部有效单不靠本地封闭变为终态。需重准备退出门；不长占共同门等旧事务、网络或批量历史。
2. 在原[共同全序](../../02-SYSTEM.md#coordination)的原短事务内取得REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account来源/影响→Trading原请求/事实（含同目标取消）→Portfolio公共/运行资本→实际logicalBuy/share等必要资源；模拟自身scope等价顺序。用新RC核原操作/完整实际集合、真实封闭/原终结/覆盖、当前必要原源与影响、原已应用事实/回执、实际原已知结局及有证范围。集合/相关依赖变先退出重取，不能在后序补前序锁。无真实原保护不得提交本地终结或可靠责任结论。
3. Trading经TR-03/T-RECEIPT原可靠事实入口保存实际原责任变化（包含确证未交接/未受理、真实终态、原取消结局及实际覆盖/必要封闭证据），以准确原request/原责任影响身份+真实factRevision/来源域固定EconomicDelivery，及原事实/关闭候选结论、真实未解与原回执、Trading实际影响头；同事务调用PortfolioEconomicDeliveryApi.registerPendingImpact，准确记录P自身实际责任/资源影响。该事务仅证明原Trading事实/关闭前提可靠，不宣称已释放；登记失败整体不成。无实际变化的纯重复复用原结果，不造新根/修订/重复扣。原结局存在真实后继时按原后继有证修订，不覆盖历史。关闭前后无新资格空窗，不能先清Trading pending再补P影响。
4. 可靠T-MERGE后释放原锁，TR-04交同原可靠事实及原PF-02影响回执给PortfolioEconomicDeliveryApi.applyEconomicFacts；实际原责任证据由Trading提供，P按PF-03/10/13唯一权威推导实际已消费、未消费、未清及可证解除分量；若依赖原Fill/fee后继闭包，先按PF-20～25真实应用及准确消费顺序核完整依赖，不能把关闭结论当消费事实。只有独立有证分量可先行，其余保影响；普通未清原费、原归属/真实余量或实际后继缺证不能先放相关未用。REAL同源/影响的真实当前性按P实际允许依赖路径和原共同全序核，独立P工作通过Account公开证据及自身已登记影响，不反向读取Trading或Strategy私表。PF-37只核实际依赖及范围，不作关闭/释放授权。实际T-ECON需新完整集合/计算时退出短门重取。
5. PF-03同一T-ECON事务保存实际经济目标与已应用目标差额、原reservation对应实际消费/剩余未清及确定未用目标、必要实际资产/归属/分类、原影响及真实消费修订、适用PF-13容量投影及关闭证据/closedAt、原经济回执。原解除只改变内部原占用/可用限制，不虚造资产入账、利润、NAV流、返还已消费本金或第二预占。源事实与原释放目标可分属T-MERGE/T-ECON，但P影响始终保至相应实际应用且余责充分，原可靠容量关闭与其证据/适用释放同提交。后继更正按同原分量差额处理，不重复退旧额度，不用订单终态/旧ACK清整个根。若未获可靠P回执，Trading只标原事实已可靠/释放待核，不能从T-MERGE成功推P完成。
6. 按PF-03 readEconomicReceipt查准确原交付/依赖及实际已接收/已应用/未解范围，原TR-04经济ACK仅核对应P可靠回执并在释放原P锁后独立提交。已可靠应用且实际影响已清不因ACK运输延迟重复占用或一概冻结；新修订及实际其它根仍保护。若原交付全部接收且P可靠承接未解，仅结束该运输待交，不冒充原责任关闭。后续Trading只据真实P回执及自身事实表达关闭相关阶段；不另设强制T-CLOSE写事务或从Trading更新P私有投影。真实责任/容量关闭的权威为P实际同事务目标及回执；原关闭准备/查询不另建可靠许可。实际原回执缺失或提交未知按第7节查，不补偿写/换键。

<a id="release-capacity"></a>

### 5. 一份预占的实际消费、解除与容量独立关闭

沿PF-10同一asset/归属/实际逻辑边界占用并集O=L+R−I+D（此处L为外部locked、R为原未消费未解除本地预占、I为有证同责任重叠、D为独立未反映负担），公共层/运行层分别按同一事实投影核。交易所解锁与本地解除是两项实际证据，不相加返款；不能从free重复扣locked。实际消耗及余额变动照真实事实及PF-03应用；解除只改变相应原责任分量约束，不直接使本金分类/盈利/资金来源合法可授权。原费用估值与实物支付独立，BNB不建逐单硬预占，不以当前历史估值差额虚增可用资产。

| 原责任类型 | 必须保留及解除 |
| --- | --- |
| 新买冻结B，IOC未交接或确证零成交终结 | 仅有证无实际消费/未清原费/可能发送等必要责任后，解除确定未用完整原B；不是从0新增B、取消另一个订单或自动补买。 |
| B1000真实消耗200，余责及费用已可靠核清 | 原已消费200保持，确定未用800解除；实际余额按已成事实，不把800当返款/新增本金流，不自动补买。若费用仍影响该责任、实际余额/占用或来源缺证则相关分量待核。 |
| 原卖出固定q，部分成交 | 以真实毛卖量及实际基础资产费/归属确定真实消耗d，按PF-23双成本结转；原未成交名义量qr与实际d/Q独立。原合法终结且实际费用/经济/未清闭包可靠后，解除仅不再承担责任的原未消费数量。尾量和成本留原share，不能按原计划q或成交百分比猜实际消耗。 |
| 真实超预占、后续费/数量更正或迟到事实 | 如实存实际差额、实际负担及影响，不裁为预算/原量、不从负差额造新订单或重复恢复占用。已解除旧分量历史保留，后继真实必要责任按同原身份和可靠目标差额/非加法投影处理。 |
| 原取消登记、Claim、取消ACK | 不新预占、不开新逻辑买入；未证明原真实消费/不再可能承担责任时不解除。单张取消失败/成功/未知与目标真实Fill/终态分别核。 |

合成例（原正常模型、无额外费用、其它依赖全部可信）：B1000，已真实成交消耗200，终态且可靠核清后同一预占解除800；若同一已证后继再次交付，解除差额0。原卖份额Q=10.5、合法q=10、成本1050、先成交4、正常无基础资产卖费且余6可靠终结，原实际Q_after=6.5、结转成本400、余成本650（含0.5尾量成本50），原未用6才可解除；实际仍有份额及尾量，logicalBuy不得关闭。若余量在撤中又实际成交，按新真实证据重核实际消费及未用，不沿旧6自动释放。上述仅静态夹具，非真实账户验证。

PF-13独立核整个原logicalBuy实际买入/全部退出、所有真实share/尾量、原预占及可能负担、实际原发送/取消/到账/费及经济影响/覆盖，全部实际所需关闭责任可靠结束才原子关闭。已可靠解除某张单预占不等全部退出；显示0/q=0、低于最小交易量、原买单结束、资金回收或已知收益均不证明容量关闭。历史费用价值补正只有证不影响关闭的实际分量不无限占位；真实影响当前未清责任的分量仍保护。保原firstFill、创建身份、B及原历史关闭证据，不删除原logicalBuy来释放容量。

原PF-13迟到例：目标2，L1/L2占2；L1可靠关闭后L3合法接纳；L1真实迟到Fill恢复未清责任，原集合{L1,L2,L3}占3/2。T-MERGE/PF-02先限制旧容量依据，T-ECON按同一原L1恢复占用及实际影响/回执；保原关闭历史、不另造L1、不因目标降低撤L3或拒收真实事实，实际新买受限，已接纳L3不重复申请容量且仍核自身其它保护。合法新targetCapacity按J09 A-01正整数≥1，原迟到/真实关闭及历史兼容不改。

<a id="closure-stage-legacy"></a>

### 6. 撤中事实、J04阶段、固定S及E05

- 原撤中/迟到Fill、费用及实质更正经同一根真实消费，不以本地原取消成功回滚已实现收益、补偿卖出或自动替代挂单。原PF-32真实整单/独立数量保护仍核实际原授权；旧P/H或普通估值超L非撤核依据。已越H原责任保留，未越H必要事实变化按原授权/当前性限制；原取消结果不能授新卖出。
- 原卖出T-ACCEPT可靠占用使旧H依据即时受限，原实际订单/费用/经济/占用或未知相关责任未清期间继续冻结。Portfolio提供实际可靠经济变化、原责任关闭及准确影响/回执；Strategy用原PF-33/34及PF-37与自身原状态/绑定/旧epoch在合法ST-49/ST-13路径按[J04](../strategy/TAKE-PROFIT.md#st-41)完成一次必要阶段效果。实质basis变化且相关责任可靠核清、余basis可信，当前适用TRAILING才新未激活阶段无H；全退出结束，零成交且basis/授权未变保持原阶段，缺证保旧证据/限制。新阶段建立轮不播种H，后续合法正式观察才可激活；独立人工锁/暂停/恢复/风险不解除。经济应用不等阶段已变，不由Trading/P直接写Strategy状态，也不等待Strategy写入才让实际旧资格失效。
- H01固定S历史依据保持，普通行情/已覆盖收费估值超L不重价或单独否决。H02真实失效边界独立于取消回执：R05同share接管及条件性替换须原合法有效触发，真实撤中partial/basis实变、控制/锁/重启等按原ST-42～45判；原单可靠闭包后才由后续合法正式轮重新判断，零成交且原basis/授权/触发适用可保原S/trigger，不自动重挂或复活过期Candidate。本人接管需新余量预览确认。实际完整接管见[TR-13](#tr-13)，共同模拟见[TR-14～17](SIMULATION.md#tr-14)。
- [E05](../../01-INDEX.md#joint-legacy)已结束REAL的原请求/订单/未核费用等必要责任依法在J09原结束事务交接公共范围；可靠未交接且迟到封闭者按原未用解除，不虚构遗留订单。真实尚未清者保原clientOrderId及后续可靠orderId同一记录、原预占/必要已应用分量及影响；不是新订单、第二预占或新逻辑买入。结束/冻结摘要、原责任交接及活动资格释放同原事务的具体定义见[PF-42/43](../portfolio/LIFECYCLE.md#pf-42)、[TR-22](LIFECYCLE.md#tr-22)与[TR-23](LEGACY.md#tr-23)，不以本地关闭某单代表结束周期；已有原遗留表只沿原设计，TR-12不新建数据表。
- 已结束旧周期只处理实际尚未反映的公共原根/资产/费用及实际新影响，保旧根防重、不加入新同symbol运行容量、不回写冻结收益/NAV/H。E05固定保留额度按原已认可人工按需核对调整/解除（不是实际余额或远端冻结）；不为每遗留单持续定时核查/自动发撤，公共常规账户核对及实际执行资格仍核共享影响。本人在Binance处理，后续E05核对及独立调整/完成确认见[TR-24/25](LEGACY.md#tr-24)、[PF-44](../portfolio/LIFECYCLE.md#pf-44)，必要E03协助见[AC-19](../account/RECONCILIATION.md#ac-19)、[TR-35](#tr-35)、[PF-50](../portfolio/ECONOMICS.md#pf-50)，安全清理见[TR-26/27](LIFECYCLE.md#tr-26)，不能用原活动关闭自动解除遗留额度；无关旧成本/历史BNB等值不强求重算，实际公共责任、原已应用量及真实影响充分才可靠解除。冻结摘要删除不级联原待办/安全依据。
- SHADOW/BT只核自身原模拟事实/可靠观察、固定历史/合法处理钟及虚拟资源；原可靠建单/取消/全成零成、正常终止或异常四条件与可信检查点见[TR-14～17](SIMULATION.md#tr-14)、[BT-18～21](../backtest/EXECUTION.md#bt-18)、[SH-11～13](../shadow/EXECUTION.md#sh-11)，未证不补模拟成交/清场。不走真实Account、OS门、Claim/Permit/H或E05公共交接。

<a id="original-unknown-recovery"></a>

### 7. 提交未知、旧路径封闭及原结果只读

1. 未知首先保原操作、真实可能预占/容量/事实/影响和实际未清范围；既成事实独立继续。不能可靠保存新保护则拒依赖新增动作。对T-ACCEPT、Claim、原本地封闭、取消登记、T-RECEIPT/T-MERGE、PF-03 T-ECON/关闭及TR-04/AC-01 ACK分别查原真实身份及完整原子集合，不用一个SUCCESS覆盖。
2. 按原写相同操作/实际资源排他，等待旧事务确证结束（无法短时核则退出REAL共同门并保限制），新READ COMMITTED视图核原完整结果/影响/回执、相关后继及实际封闭。可靠同键同内容复用，异内容冲突，旧SELECT/空行/404/锁超时/日志缺失不足；不能凭后来资源数量相等推原已释放。原已可靠提交的历史不因当前已消费/后来更正而被覆盖。
3. 仅已证原未生效且全部可能旧迟到写/执行路径封闭时，才在原合法条件下沿原操作重新准备实际未成的本地可靠事务或原同一事实交付；不换键、不重做已成效果。**恢复本地事务不恢复交易发送资格**：Claim提交未知不创建Permit，查询发现原Claim不重领；已接纳无Claim的普通重启也不自动补发。H后或无法排除H不重复发送/签名或发替代单；同一取消未决不换授权标签。确证未用只用于原关闭，不使原失效候选/请求重获资格。
4. 恢复时先原持久未决/待交及原当前保护，兼容数据与安全基础未证、灾后旧库/备份、实际唯一出口不可信时真实发撤0；不通过重新初始化余额、重置H、清除订单/Claim、人工解锁或新Key绕保护。各运行新自动判断待本人准确恢复确认，独立合法人工与原事实处理另核。普通重启本身不产生新自动撤单、不补旧秒/轮/H。
5. 复用原对象/原回执及必要安全保留引用；不增原关闭表、清空队列、租约、恢复令牌、第二预占账或关闭HTTP。可按原request/cancel/交付/应用与真实未清范围的稳定索引批读；只存实际必要证据，不存无界核查日志。原Claim唯一性、clientOrderId终身不复用、防重与真实迟到归属/旧路径封闭的必要信息不能被清理破坏，J09/10/P05定安全保留及删除，原工作/领取状态不是交易许可。任何GET/HEAD/SSE/原结果查询不触发私有抓取、核查重试、释放、关闭、回填或发送；真实结果与读取失败分开，未取到旧详情不等原操作未发生。

### 8. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-12-T01 · V-04/05/18 X-01/03 | Candidate未接纳、原接纳未知、错scope/account/symbol | 前者无占，未知查原完整结果；准确域与原身份不混 |
| TR-12-T02 · V-04/05/08 X-01/03/27 | T-ACCEPT部分行/回执ACK丢、P行单独可见、旧查无 | 原排他新RC查全集合，不补半个接纳或二次占位 |
| TR-12-T03 · V-05/08/19 X-03/08 | 已Claim但确证未交接/旧路径仍可能H、重启 | 仅封闭且有证未用可关闭；Claim保留，不重领 |
| TR-12-T04 · V-05/19 X-03/08 | Claim COMMIT未知、查询已成、旧JVM退出但过去H不明 | 不创建Permit、不猜未发，原责任待核 |
| TR-12-T05 · V-05/08/19 X-03/27 | H后超时/5xx/-1006/-1007/-2013/空活动单、预算耗尽 | MAY_HAVE_BEEN_SENT保原占，禁止重签/换键/盲撤 |
| TR-12-T06 · V-05/08/20 X-03/27 | 原确证未受理、后来权限错误、另一原请求拒绝 | 仅真实原语义与其它必要责任齐全才解除，不倒推 |
| TR-12-T07 · V-05/07/08/10 X-04/27 | 有效GTC、候选过期、控制改变、取消登记/ACK | 不强制终结、真实责任/Fill/费独立 |
| TR-12-T08 · V-07/08 X-27 | 终态/全成/零成/partial、实际费用未知与独立可证分量 | 真实终态非全部核清；仅有证独立分量应用，原相关限制 |
| TR-12-T09 · V-05/07/09 X-03/04 | 取消明确失败/受理/-2011、目标另有终态或撤中Fill | 取消与订单结果独立，不凭ACK释放/重挂或重复撤 |
| TR-12-T10 · V-08/19 X-22/28 | 先读已有AC-01观察/原交付/回执、重复GET/SSE/重启扫描 | 只读无抓取/释放；有界后端复用原待交、不每单线程 |
| TR-12-T11 · V-08/11/20 X-27/28 | 原clientOrderId未知orderId、久远GTC、跨symbol共享占用/旧G | 实际R/C/G及精确原关联，缺覆盖不猜无责任 |
| TR-12-T12 · V-08/19/20 X-22/28 | AC-01已有证据不足、readObservation联网企图/无获取契约 | 报J08实际公开获取接缝，保待核，不擅扩接口或私有读取 |
| TR-12-T13 · V-08/19/20 X-22/28 | slice 8页/12读/30s、5s单次、旧G预算/共享20% | 原初值及较严限制，真实累计，slice结束非核清 |
| TR-12-T14 · V-08/19 X-22/28 | 16范围/24h、比较2次、原页一次重试、重启/点击/Key切换 | 原续接/预算与退避保留，不无限重试/换work重置 |
| TR-12-T15 · V-08/18/20 X-03/28 | READ_HANDOFF、停用先与后、DB不可用/存页未知 | 真实读授权、原acquisitionId及晚事实，读不授Claim/写 |
| TR-12-T16 · V-07/08 X-27/28 | T-PAGE已存未MERGE、T-MERGE登记失败及ACK先后 | 原同事务无空窗；不以运输ACK当经济完成 |
| TR-12-T17 · V-05/08/19 X-03/27 | 原本地封闭/关闭候选提交未知、旧worker迟到、资源集合变化 | 原排他/封迟到/新RC，退出重取，不持门长等 |
| TR-12-T18 · V-06/07/08 X-27 | 无Fill确证未交接/拒绝，原责任影响身份及可靠交付 | PF-02/03按原责任语义，非虚构Fill/流/独立释放 |
| TR-12-T19 · V-06/08 X-27 | Trading传任意释放目标、PF-38负预占、P事务失败 | 只原真实事实由P派生，失败保原保护、不增入口 |
| TR-12-T20 · V-06/07 X-24/27 | B1000实际成200、可靠余责清与原重复交付 | 解除800、消费200不返还，重复差额0，不补买 |
| TR-12-T21 · V-07/10 X-24/27 | Q10.5/q10/C1050先成4后余6可靠结束 | Q6.5/C650含尾量，解除未用6，容量不关 |
| TR-12-T22 · V-06/07/08 X-24/27 | 额外基础资产费、超预占、撤中新增Fill/费、重叠未知 | 实际d及真实负担照存，必要闭包重核，不裁量/重复释放 |
| TR-12-T23 · V-06/08/11 X-27 | 交易所解锁、本地R/I及D、公共/运行两层/资金分类 | 同原并集，解除非资产流或可授权保证 |
| TR-12-T24 · V-07/08/19 X-27 | T-ECON实际应用ACK晚、后继新修订及原未知回执 | 精确已应用独立、旧ACK不清新pending；查回执不重用增量 |
| TR-12-T25 · V-06/07/08 X-27 | 一单已释放，仍有其它share/尾量/到账或费用责任 | PF-13完整集合关闭，显示0/q0不等清 |
| TR-12-T26 · V-06/07/08 X-27 | 目标2、L1关闭/L3接纳/L1迟到恢复占3/2 | 原L1同身份，先影响后原子恢复，不撤L3/拒事实 |
| TR-12-T27 · V-06/08/17 X-27 | 只历史价值更正不影响关闭、真实新增责任及新配置targetCapacity=0 | 前者不无理由占位；后者按原真实责任；新配置拒0，旧历史原值不改，实际表示待验 |
| TR-12-T28 · V-07/09/10 X-04/30 | 终态未清、零成无实变、partial闭包后余仓/全退出 | J04旧冻结/同阶段/未激活新阶段/结束分别；不写H或播种 |
| TR-12-T29 · V-09/10 X-04/30 | 固定S普通估值、R05零成/partial、H02失效、人工重新确认 | 原S/触发真实适用，后续合法轮或人工新确认，不自动替代 |
| TR-12-T30 · V-06/07/08/17 X-27 | E05交接未清原request/fee/外部orderId晚补、旧余额相等 | 同原公共责任及证据，不双冻/释放或加新周期容量 |
| TR-12-T31 · V-08/17/19 X-08/27 | E05固定额度、本人按需核对、遗留未清/冻结摘要清理 | 不持续监控/发撤、无关旧成本不重算，安全留存独立 |
| TR-12-T32 · V-05/08/15/19 X-03/05/08 | 普通重启已接纳无Claim、恢复门/灾后旧库、取消未决 | 不补发/新增自动撤、真实禁写保护，原事实继续 |
| TR-12-T33 · V-04/05/08/19 X-01/03/27 | 原关闭各写点/COMMIT未知、同键异内容、后继与原重复 | 原完整结果/实际分量目标差额，同键复用/冲突，不盲补写 |
| TR-12-T34 · V-12/13/15/17/18 X-07/31 | 模拟原本地责任/终止四前提、错REAL来源、普通结果查询 | 模拟自身原证据及续跑、不补旧秒/真实调用0；读无写 |
| TR-12-T35 · V-05/08/17/18/19 X-03/08 | 安全清理原Claim/clientOrderId/经济回执、未知责任尚依赖 | 保唯一性与原证据，不删关键防重、不复活旧操作 |
| TR-12-T36 · V-04/05/08/19 X-01/03/27 | T-ACCEPT→Claim/H→T-RECEIPT→T-ECON→原释放/容量联合故障 | 各可靠边界/原事实及原回执分开，未知不重复效果/发撤，闭包充分才结束 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="j06-joint-closure"></a>

## J06 整体联合收口

### 纵向原合同与唯一权威

| 实际路径 | J06落实与原前序/后续 |
| --- | --- |
| 新自动买入/退出 | 原可靠ST-49 Candidate→TR-06/07门外真实量价（PF-33/35/36、原策略/机会）→TR-05/PF-37各owner短核→PF-38同T-ACCEPT唯一请求/预占/适用新容量。原轮初B、真实全量q、原T/F、固定S/H01/H02均保持。 |
| 已接纳真实固定请求 | TR-05原回执→TR-06/07/10固定请求实际复核及有证本笔（无新PF-38）→TR-08唯一真实出口四防线及T-CLAIM明确成功→同调用Permit CAS与最终实际H→TR-09一次有界传输。原N1不重领，不保证交易所exactly-once。 |
| 本人操作 | TR-10/11准确本人预览/确认及实际原对象/量价、提醒唯一缺证例外；原冲突可靠未交接封闭或准确单撤后真实余量重确认；不改量价、不自动解锁/恢复或触发旧候选。 |
| 独立安全撤核/R05接管 | PF-33实际原责任显式投影PF-32、PF-37核原真实依赖；TR-11三类授权及同目标排他，原N1共用。PF-32原整单/独立数量、R05实际有效触发/条件性替换分别，J07完整接管及模拟留后续。 |
| 真实事实、消费与释放 | TR-09原T-RECEIPT特化TR-03 T-MERGE；Account AC-01原可靠观察亦进TR-03；PF-02影响同事务，TR-04交PF-03真实目标差额；TR-12使用既有原责任影响身份及事实，P内部PF-10/13实际确定未用与容量/回执同T-ECON。释放不是交易所终态、运输ACK或Trading写私表。 |
| 真实未知/迟到/恢复 | TR-05/08/09/11/12各实际原操作、新RC及旧路径封闭；原同键事实可交付，真实发送不重领、不补发；来源有界核查及真实新获取公开接缝J08，旧原责任/E05及清理J09/10。 |
| J04阶段及模拟 | 实际变化先可靠限制旧依据，真实相关责任闭包后Strategy合法原事务处理阶段，不P/T写H；固定S/触发独立。SHADOW/BT自身原事务/虚拟资源/历史钟，真实出口调用0，J07/P04实际模型。 |

J06-1～5共9功能（TR-05～12八项及PF-38一项）、210项候选验收（38+42+46+48+36），新增四个原本人预览/确认HTTP及一组一方法原T-ACCEPT事务参与能力。原五项经济输入、原三项经济交付、原四项Account已存事实接口均保持，未增第六经济输入/独立释放/第二出口或表。P03累计51功能738验收/18候选HTTP/4组13已编制候选公开Java方法；原702及P02 539验收保持，均NOT_EXECUTED。J06设计级原路径联合闭环不表示已实现或真实可启；原J06收口时J08实际来源获取公开调用尚未编制，后续已由AC-05正式定义，真实底层N1/费用/资源/事务能力仍未证，相关执行及关闭必须受限。若既有事实责任投影/应用无法承接实际证据，报告真实技术缺口，不伪造签名或新增接口绕过。

### 原责任覆盖与联合检查

| 已确认前置/责任 | 本阶段实际落点 |
| --- | --- |
| J06-PRE-N01/02、J06-1-N01～03 | TR-05/PF-38稳定原身份及原子接纳、两层唯一预占与容量；TR-12原完整原子集合/原结果及实际关闭 |
| J06-PRE-N03、J06-2-N01～03 | TR-06/07原IOC、完整经济及精确保护、原S/H01/H02、实际固定请求/费用/filters/STP，TR-10/11独立人工及原整单保护；实际能力仍J08/工程 |
| J06-PRE-N04/05、J06-3-N01～03 | TR-08/09终生OS排他、共同门、唯一Claim/同一调用Permit、实际H/禁重送/真实回执，TR-12恢复不重领 |
| J06-PRE-N06/07、J06-4-N01～03 | TR-10/11原本人确认、三类取消/原PF-32及真实撤中事实；TR-12原关闭、真实旧路径、独立释放与容量、原实际来源 |
| J06-PRE-N08、J05-3及J04全部责任 | TR-12有界来源/原影响无空窗、真实依赖、H阶段/固定S及模拟隔离；J07～10/P04/P05及全部原技术验证保持 |
| N1/N2/N3、R01～R10、V-01～20/X-01～31、B-01～05/SEC/E05/F05 | 原保护及故障/来源/经济/实际数据与控制责任不关闭，不能将接口验收文本计作工程通过 |

联合定点映射保原TR-03-T03（同事务影响）、TR-04-T03（经济ACK）、PF-10-T06/T11（实际未用及未知）、PF-13原迟到/容量责任、PF-37-T18/T26（原未知及各边界）及TR-08-T08/TR-09-T18（Claim/回执未知）；原用例实际语义以对应主定义为准，不修改旧行。J06-1～4原174项验收（含PF-38 18项）、EXECUTION原TR-05～09及TR-10/11功能正文与156项验收逐字保持，J06-5仅新增36项。实际公开调用不足及工程待验见本批开放责任。无新增A/B产品事项或R11；等待Human认可J06整体后才另行授权J07编制前只读核查。 上述是原J06-5当批历史停点；原J07及后续设计已完成并获验收，当前不得自动启动新工作。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="tr-13"></a>

## TR-13 R05止损接管实际执行

**P04正式用途补充：** 模拟止损接管复用原真实同一份额/旧责任和原门；实际历史/实时资格及真实时钟核查，不重用已失效候选/触发；接管核清后仅新合法正式轮再判，删除不执行接管。

**prepareTakeover / executeOriginalTakeover / recheckRegisteredTakeover**（Trading内部职责，沿原可靠STOP_LOSS Candidate及原请求/取消/事实入口；不是新交易类型、独立取消Candidate、后台接管任务或公开接口）。主定义承接[ST-42～45](../strategy/STOP-LOSS.md#st-42)、[ST-45条件性替换](../strategy/STOP-LOSS.md#takeover-feasibility)、[H02](../strategy/STOP-LOSS.md#st-44)、[ST-50原策略复核](../strategy/EVALUATION.md#candidate-execution-boundary)、[R05](../../01-INDEX.md#joint-stop-loss)、[J04已确认方案B](../strategy/TAKE-PROFIT.md#st-41)、[PF-31](../portfolio/ECONOMICS.md#pf-31)、[PF-32已确认方案A](../portfolio/ECONOMICS.md#pf-32)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[PF-33～37](../portfolio/DECISION-INPUT.md#functions)、[TR-05～12](#functions)。只接管准确同一share的原QSP FIXED/TRAILING自动止盈责任；真实、模拟同原业务语义而各自原执行边界。先核替换可行，再依法封闭未交接原请求或取消准确有效原单，可靠核清原责任，后续新合法正式轮才可判断新止损。无第二占用、第二取消出口、自动换单或同一跨网络ACID事务。

<a id="takeover-contract"></a>

### 1. 实际输入、原身份与输出

| 逻辑分量 | 必须实际内容 |
| --- | --- |
| TakeoverInput | 原可靠EXIT(shareId) STOP_LOSS Candidate及其ST-45 TakeoverBasis、准确scope/symbol/share/logicalBuy、原RoundKey/candidateId、原planId/triggerId、原实际固定卖出依据/配置/有效控制/执行代次及实际时钟/原时效。REAL实际稳定账户/环境/交易所；模拟准确子运行/固定模型及本地合法业务时钟。不是调用者自由填写触发或订单号。 |
| OriginalExitBasis | PF-33原OriginalResponsibilityRef/ResponsibilityEvidence及Trading自身有证原唯一映射：原自动止盈Candidate（若实际尚未接纳）、原intent/request、准确kind、原固定量价/保护及原买卖依据、reservationRef及同责任实际分量、发送知识、真实ExchangeOrder或SimOrder（仅已证成立才有）、实际未成交/已成量、费/经济及影响、已有原CancelOperation及原回执/关闭证据；原历史快照与本次有效止损plan各自保存，不用当前策略mode推断旧单kind。 |
| ReplacementCheck | 沿ST-45原字段 applicablePlanRef/triggerRef/oldResponsibilityRef、conditionalQ/conditionalS、economicBasisRef、ownReleaseBasis、dependencyRefs、verdict/reasons；补足有证实际作用范围、两层资源各自的真实并集与条件并集、原必要规则/费用/支付/适用时点及实际证据引用。PROVEN_FEASIBLE、PROVEN_INFEASIBLE、UNKNOWN是原条件性逻辑结论，非持久状态或未来交易许可。 |
| TakeoverAction | 本次真实原动作边界（尚无原责任直接正常止损；原未交接封闭；原身份核查；准确原取消登记/已登记原取消H前核；仅查原闭包），原真实操作/原关联、既有原回执及适用授权/依赖；不接受前端指定处置分支或跳过当前性。 |
| TakeoverOutcome | 实际原建议/原操作及原责任、真实原可行性、已可靠原封闭/登记/取消/事实及经济回执或原待核/拒绝及原因，后续尚需的原闭包/新合法轮；不返回新STOP_LOSS已接纳/已成交、替代订单或Permit，除无旧未清责任的正常止损路径真实T-ACCEPT另可靠成立外。 |

TakeoverBasis是原可靠Candidate的一部分，不再持久化一份可变副本。以准确同scope/share/原plan/trigger及原止盈责任、原实际操作标识关联原结果；真实原候选可跨轮有多个不同candidateId但同一未决原止盈/取消只承担一次处置责任。仅同一原候选的重读、不同消费者、后来轮/修订、时间戳或授权标签不得产生重复原处置；原CancelOperation与下一新止损request有独立原身份。原仅未接纳旧候选时无原intent/预占/订单，不为防重补造这些对象。旧未接纳止盈在实际有效止损优先成立后按ST-45/ST-50真实作用范围失去冲突新接纳资格，非Strategy“消费”写或永久禁该share。

<a id="takeover-public-seams"></a>

### 2. 原公开调用及唯一权威

| owner / 既有能力 | 本次实际用法 |
| --- | --- |
| StrategyEvaluationApi | readEligibleCandidates/readCandidate只读可靠原STOP_LOSS及TakeoverBasis；recheckStrategyBasis(CandidateCheck)核准确实际接管登记/封闭或已登记原取消的边界、原plan/trigger、原控制/状态/原关联和当前依赖。新操作核原Candidate有效期，已登记原取消按自身原授权及H02；不借已过期候选获得新接管。Strategy不反查Trading、不重跑正式轮或补H/触发。 |
| PortfolioDecisionInput PF-33 | Strategy正式轮按FORMAL_ROUND的完整对象及实际接管所需责任；Trading按ACTION_RECHECK准确同share/原责任/实际接管用途，DecisionDemand.responsibilityDemand固定原OriginalResponsibilityRef、必要真实授权/实际责任与资源分量、实际来源/影响及同责任重叠证据。取RoundEconomicBasis.shares/责任事实ResourceBasis/ClosureEvidence、真实读取依赖与独立可信性；不读P私表或扩大到不相关份额历史。 |
| PF-34/35/36 | PF-34仅真实应用/改绑时适用，本路径不强制额外读；PF-36原STOP_PLAN最低价证明用于Strategy原合法建计划，不在接管重新solve；PF-35可按实际需要对固定S提供同basis、完整收费及诊断精确值，不将当前P(S)≥−L设为H01新门槛。真实原固定S及历史证明、当前必要保护分开。 |
| PF-37 | verifyCurrent原实际经济/资源依赖、原相关作用范围及真实限制当前性，须与Strategy、Trading、Account/Market适用真实保护合取；CURRENT不表示ReplacementCheck通过、不表示真实资源已释放或发撤许可。已证原同责任假设不能遮蔽真实新费用/Fill/归属或其它影响。 |
| PF-38 | **接管建议、封闭旧请求、取消登记及取消H均不调用** reserveForAcceptance。只有原责任可靠结束后新合法正式轮独立新STOP_LOSS正常T-ACCEPT（或确无旧未清责任的普通止损）才经TR-05/PF-38创建真实唯一新预占。 |
| Account/Market、Trading事实及关闭 | AC-01 readImpact/已存观察，Market原价格/规则用途及MK-22实际有效头；Trading自身原事实/目标/取消/权限/依赖。原有界核查按TR-12，实际新来源获取及有界公开工作按[AC-04/05](../account/SOURCE.md#ac-04)、[AC-06/07](../account/RECONCILIATION.md#ac-06)；不绕Account或调用真实私有接口补缺。PF-02/03、TR-03/04/12原责任交付与解除、readEconomicReceipt准确回执仍为真实闭包。 |

实际条件性计算所需的完整分量/有证同原责任关联必须由PF-33现有ResourceBasis/ResponsibilityEvidence的真实范围及原证据提供，不以余额或聚合总量反推同一责任。建议Portfolio按既有responsibilityDemand显式提供PF-10原计算使用的不可变实际占用分量、可证重叠及本原责任可解除范围（原逻辑字段细化，不另增方法/表）；可以复用同一原只读值类型及PF-10唯一集合算术，在门外对限定假设派生ReplacementCheck，Strategy/Trading不重写经济账、预占状态或另创完整资格算法。原公共层与运行层/来源完整性、实际归属及实际负担的判断仍归Portfolio。实际源投影若只返回聚合数、无法区分目标与他笔或不能证明交集/完整性，返回UNKNOWN保原责任并报告具体公开接缝，不以第六个经济输入方法、反向依赖或临时修改预占绕过；实际Java组织及来源/锁证据留实施。本次不宣称现有实现已具备完整明细或真实来源能力。

<a id="conditional-replacement"></a>

### 3. 固定S的条件性占用并集与替换核查

1. 先证明原合法有效STOP_LOSS plan/trigger、实际完整Q/C/q、原B、W、L/原定义、固定S及实际适用性，原同share/原责任的真实归属、真实已发生Fill及必要经济。原qty为当前完整合法q（含完整C对应尾量），不把原止盈委托量或名义未成交qr当新q。H冻结不阻独立可信止损观察；实际需要的费用、数量、价格精度等缺证仍受限。普通价格回升或原观察R自然老化不抹有效触发；实际候选与触发的时间、控制代次分别核。
2. 固定同一有证逻辑边界实际total/free/locked、原运行及公共资源的完整实际占用L/R/I/D、原归属/资金类别、待交影响、实际已消费及同一原责任未消费范围，保真实值与相关修订。此处占用L指locked，止损L为有效亏损阈值，分别用实际字段/单位表达。原PF-10并集O=L+R−I+D，D仅未反映且与L/R无重叠的实际负担。任何假设都不修改实际total、余额、原已消费、真实Q/C、历史费/收益、容量、其它独立责任或来源资格。
3. 条件假设为：**仅准确同一原自动止盈责任在没有新增成交或其它实际basis变化的限定下依法可靠解除**；从原实际占用集合剔除有证属于该责任且在该假设下确定可解除的分量，不能剔除已消费、未清费用/独立负担、他单/遗留/他运行或未知归属。按PF-10原集合关系重新核剩余L_c/R_c/I_c/D_c及O_c=L_c+R_c−I_c+D_c（重新求有证重叠，而非直接减名义原qty、分别把locked和reservation加回free）。条件资源上界max(0,total−O_c)，实际资源上界max(0,total−O)；两层分别按真实归属、来源和实际分量核，不相加、不仅以min余额作为充分资格。实际模拟只自身虚拟资产与原独立占用语义，不造外部locked/Account。
4. 条件结论须证明剔除范围的全部必要原对应、余责任及支付、实际固定S/全量q在当前可信假设下全部合法（实际静态/动态filters、精度/真实规则、适用账户/执行/来源、反向单及STP、客观保护及其它相关依赖）。不把可能未来成交当必然不发生；无新增成交是有边界的假设，实际变化必退出重核。不得因当前free=0误判原同责任完全释放后的可行性，也不能因假设余额足额直接认为实际可卖。已证必要条件不满足PROVEN_INFEASIBLE，必要集合/重叠/实际保护不全UNKNOWN；均不为R05盲撤。可证保守界限仅用来证明实际能证明的结论，不能猜I、D或用缺证端点放行。
5. 原S保持固定，按0<S<W、0<L<C及真实建立依据核适用性，不重新求最低S、不取bid较高值、不抬S/缩q满足filters。原合法建立计划时预计亏损目标−L与当前实际支付/规则独立；普通BNB/已覆盖收费估值使P(S)<−L不是独立不可行或撤旧保护失效，真正必要当前费证据/原币支付/动态参考仍必须满足。止损本身不需要为固定S虚造bid，实际必要动态规则/来源若需报价则照实核。真实实质basis/规则变化核旧计划/trigger失效，不能通过条件解除恢复旧授权。
6. 所有实际输入证据及限定假设、真实/条件并集、当前q/S与原plan/trigger/原止盈关系、可行性及限制按原TakeoverBasis/ReplacementCheck表达，必要原固定证据随实际关键候选/原取消保存。**条件性可行不构成释放证据、新请求、预占、容量或成交保证**；ownReservationIncluded仅实际已接纳本笔的有证例外，本次新止损尚不存在原reservation，不适用本笔例外，也不把旧止盈预占转为新止损。即使将来真实释放，必须取得实际闭包后新合法轮和正常接纳。

原合成夹具（非真实账户或交易规则验证）：
- Q=q=10、total=10、free=0、同一原止盈L=10/R=10/I=10/D=0，真实O=10、条件O_c=0，可证条件上界10而不是20。其它必要保护通过才PROVEN_FEASIBLE，当前实际新预占0。
- 同一资产total=20，实际L=9/R=10/I=7/D=2；目标原责任有证对应L=6/R=6/I=6，D均为独立负担，剩余L_c=3/R_c=4/I_c=1/D_c=2，则O=14、O_c=8，真实可用上界6、条件上界12（差6不是12）；两层及实际来源另核。目标对应或其余集合未证则不能用这组数套实际订单。
- S98.10×q10=981而实际minNotional990，不具合法替换，不因接管抬S到99或自动缩量。若旧止盈仍有效，保原责任；独立本人单撤/PF-32安全撤核各自核原条件，不因接管失败获得权限。

<a id="takeover-execution"></a>

### 4. 实际接管分支、登记和真实边界

| 真实原阶段 | 实际执行 |
| --- | --- |
| 未接纳冲突FIXED/TRAILING Candidate且可证无其它未结卖出 | 止损优先；按TR-05/07原正常STOP_LOSS接纳核真实q/S及适用保护，原操作全序下再次证明无未结责任；不发取消、不造旧请求。竞争的原止盈接纳若先可靠成立，转实际已接纳分支，不将候选优先倒推旧订单未成。 |
| 已可靠接纳且确证未H/模拟未可靠建单 | 在新接管Candidate、实际触发和条件可行性仍适用时，按TR-12原请求排他及全部迟到执行路径封闭，原未交接可靠证据经T-MERGE/PF-02登记及PF-03真实未用关闭；无需外部取消，无第二预占。已Claim仅在有证未交接且封闭时可收口，不删除Claim。后续新合法轮才可替代。 |
| T-ACCEPT/Claim/H或订单身份未知、可能已发 | TR-12查原request/clientOrderId/原确切身份及覆盖，保可能责任；不能用无Claim、查无/404、超时、进程退出猜未发，不盲撤、不换键、无新卖出。可靠确认已受理才转有证实际有效单；确证未受理或未交接则按原可靠结果关闭。 |
| 已证同share原自动止盈有效单（含实际partial） | 原授权、当前Candidate/trigger、真实条件可行性及必要客观保护充分，且无同目标未决取消，按TR-11可靠登记STOP_TAKEOVER原CancelOperation。只准确单张实际未成交责任；无ONLY_NEW、STOP、批撤、cancelReplace。已发生partial先真实应用并核当前plan/trigger，不能用旧basis假设。 |
| 同目标已有任何原未决取消（本人/PF-32/R05） | 沿原操作/自身授权和结果核查；不新增重叠取消、改payload、换授权标签或借同一trigger新轮绕原操作。取消结局未明继续原占用，当前H02失效不抹原取消责任。 |
| 原目标为已有止损、人工、外部、原买入或其它share/scope | 不适用R05，不自动撤改；独立有证权限各核自身条件。实际共同资源未清仍限制相关新动作。 |
| 原责任已可靠结束 | 不再取消，按第6节核原真实经济及闭包；已执行过的接管Candidate不得变成新卖出Candidate。 |

具体原接管登记/封闭边界：
1. 门外读取原可靠Candidate及实际原责任、原当前策略/实际ReplacementCheck、真正必要依赖与完整实际资源；原同键可靠结果优先复用（非新执行许可）。不能将一个已接纳旧止盈改写为STOP_LOSS，也不能把接管候选同时送PF-38建立替代单。实际接管建议仅一个EXIT原结果，不独立新判断。
2. 最终沿[SYSTEM全序](../../02-SYSTEM.md#coordination)：REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account来源/影响→Trading原请求/原目标订单/相关取消→Portfolio公共及运行资本→实际logicalBuy/share/application等末端资源。模拟自身原操作/控制/订单及虚拟资源等价全序，无REAL门/Account。新RC核准确原映射、同一未决责任/取消全集合、原结果、当前Candidate时效（REAL/Shadow严格下一计划点前；BT固定历史位置）、控制/绑定/计划及trigger、实际源/费用/规则/原条件及PF-37必要头、实际真实取消权限与客观保护。无可靠原候选、原适用性或条件证明不登记/封闭；集合/必要依赖变化先退出门外重取，不在共同门联网/分页/求解或长等旧事务。实际已证有利报价不能豁免前序/原依赖。
3. 未交接原封闭按TR-12实际原操作及源事实可靠提交，保原request及必要真实迟到封闭/结果证据、原P影响和经济交付；不是“接管成功”即释放，不创建外部CancelOperation模拟已撤。有效单按[TR-11](#cancel-transaction)原准确目标排他登记唯一CancelOperation、原scope/share、旧request/order、固定原取消正文、原plan/trigger/candidate及真实条件证据/原实际修订、原授权STOP_TAKEOVER、原回执和真实影响；需要的P自有影响与原可靠登记同事务，无新预占。不预先提交替换意图或待发新止损。
4. 可靠原操作登记/封闭才发布准确结果，未知按第5节。原登记后只以原固定取消正文及真实原授权核当前实际条件；已成立CancelOperation不是新Candidate，原候选自然到期本身不等于取消终止，不延长/改写旧Candidate或用后来新Candidate恢复原已失效取消资格。recheckStrategyBasis按已登记原取消实际边界核原H02/授权/相关控制与原关系，而非机械按新接纳TTL；其他必要实际依赖、替换可行性证据失效须重新核同一原假设、原plan/trigger及原目标，不能将新实变/新计划作为旧授权。若既有公开复核在实际实现无法区别此边界，限制路径并报告，不新设Strategy授权服务。
5. REAL原取消使用[TR-08/09唯一N1](#n1-claim-h)：同程序终生OS排他、统一公平共同门、唯一持久Claim且仅原调用明确COMMIT成功生成一次Permit，同调用消费、最后实际H及来源预算；固定原取消payload、禁止任何应用层重送。适用真实取消授权、真实原关系/未成交对象、替换依赖、H02、实际控制、时间、客观保护在H前仍核，取消不套新买预算或普遍要求新单报价，但R05自身必要的替换证明不能省。若原实际失效、必要缺证或预算失败，未越H时限制原尝试，不重领Claim或换新操作。已越H保取消实际责任、真实原单仍可撮合，不倒推未发/恢复Permit。原候选正常过期与原已登记取消的当前有效条件区分，不以此授跨重启续发。模拟共用原授权/排他及可靠本地取消/原观察处理顺序（J07-2～4具体定义），不取真实Claim/Permit/发送H，不把本地取消当远端响应。

<a id="takeover-unknown"></a>

### 5. 三类授权及竞态、原未知

R05为自动接管，须原有效触发、同share原止盈、实际替换可行及RUN/自动卖出开启、无相关人工锁/自动恢复限制、原计划/绑定适用和客观保护。本人准确单撤须原本人确认；PF-32安全撤核须实际可靠更正确证原整单经济或独立数量失效，沿TR-11原真实投影/实际授权（无新Candidate/替换可行要求）。后二者不因主暂停/关卖/锁本身授或丧失独立资格。三者均必须准确原目标、实际取消权限及客观保护、同目标唯一未决取消和N1；不能在R05不可行、H02失效、UNKNOWN或失败时自动降级为其它授权，不能以PF-32失效/人工确认代R05的替换证明。无旧周期E05新出口。无实际未成交取消对象qr=0时不发取消；先核实际剩余责任及关闭，不虚构取消成功。

主暂停、关卖、相关人工锁、真实改绑/计划实质失效、REAL/Shadow全程序重启等H02真实边界使原未完成自动触发失去新执行资格；关买本身不单独清触发但实际原代次/候选及依赖仍核。实际失效/客观禁写先生效，则后到新接管或原未越H的取消不得取得新执行资格；合法H先保原取消及可能成交责任，后续成功不复活失效触发。已确认普通行情回升、临时限制或正常候选过期保原仍有效触发，不代表当前一定可接纳。真实止损订单可靠建立、可靠拒绝/结束依H02终结相应触发用途；普通接管候选被拒/取消失败不是原止损订单可靠拒绝。旧止盈取消登记/成功不会直接消费或完成原有效止损触发，也不创建新止损单。

原接管封闭/取消登记/Claim/T-RECEIPT/T-ECON提交未知分别依[TR-12](#original-unknown-recovery)原操作排他、旧事务结束、新RC查完整原结果及迟到路径封闭。无法短时核清退出共同门保保护；同键同内容复用，异内容冲突；旧查无/超时/日志缺失非未成，发现原Claim不授Permit，普通重启不补发/新增自动撤。明确取消拒绝不证明原单终态；只有前次操作结果及可能责任可靠核清、实际尚有合法准确目标、原有界预算与当前有效独立授权均充分，才可从新合法正式轮的R05候选登记真正新操作，不以旧trigger不断重试、换标签/键或延长期限。取消已经可能H或结局未知只查原操作，不重复撤或提前替代；已发生事实继续原根。

<a id="takeover-next-round"></a>

### 6. 原闭包与后续新合法轮

实际撤中Fill、逐费项、后继经济更正及真实账户影响按[TR-09](#t-receipt)、TR-03/PF-02同事务登记、TR-04/PF-03唯一原经济应用及[TR-12](#closure-transaction)核准确未用解除；源T-PAGE已可靠但尚未归并、T-MERGE待应用或真实作用范围未证时禁止沿旧依据。取消ACK/订单终态不等真实未成交量、费用及经济核清；准确已应用且运输ACK迟到不一概冻结，旧ACK不能清新pending。PF-10只解除确证不再承担责任的原未用占用，已消费不返还；PF-13独立核全部真实持仓/尾量及其它责任，不因取消释放逻辑容量。未解证据保实际限制；J08真实新来源获取接缝不隐式解决。

| 原闭包后的真实状态 | 下一合法轮 |
| --- | --- |
| 真实全部退出且相关责任可靠清 | 对应计划/触发结束，无新止损；实际尾量/成本/未清事实不以q=0或显示0冒充全退出。 |
| 零成交或无实质basis变化且原计划、trigger及授权仍有效 | 保原S/plan/trigger和原观察；后续新合法正式轮当前Candidate才可按TR-07固定S正常接纳，不要求再次触价或用当前估值重算。 |
| 撤中实际partial/其它真实实质变化导致原计划或basis失效 | 旧trigger失效，按真实余Q/C/q、原B/W及配置/费用，由Strategy在后续合法轮核适用新计划并用合法新R重新触发；不从旧条件q/S或旧Candidate直接构造请求。 |
| H02控制/绑定/重启等失效 | 即使零成交且S仍适用，原触发不复活；新授权及合法正式观察才可重新触发。 |
| 任何必要原闭包或新经济/授权未知 | 保相应原责任及限制，不建重叠或猜可卖量；有证独立无关路径各自核，不扩大成全局用户开关。 |

原示例Q=10/C=1000，旧止盈撤中成4且真实双成本按同成本、无额外基础资产费的简化条件结转400，则余Q=6、C=600；原条件性10不能作为实际6的订单量，也不能默认原S仍有效。真实尾量另保。原买入B及原身份不变；后续合法计划是否建立及S、触发由ST-42～44决定，不在Trading计算新S或发送替代单。

H按已确认[J04](../strategy/TAKE-PROFIT.md#st-41)定向替代旧S05复杂仿射转换：原占用与未清责任期间保旧可信H/basis、冻结且不逐Fill推进/转换。可靠闭包后，确证真实经济实变或可靠更正确切影响追踪、余basis可信且适用TRAILING时结束旧阶段并建立未激活新阶段无H；建立阶段轮不播种，之后合法正式观察才可激活。零成无实变保原阶段；缺证保旧证据及限制；全退出结束，独立锁/恢复/风险不清。Trading/P不写Strategy状态，实际影响先可靠限制旧资格，不等待H写入才生效；无关H缺证不阻独立可信止损，真实共同经济仍核。后续新轮须在实际处理/可知顺序上先证原接管相关可靠事实及经济闭包、再固定该新轮完整输入（不以单一时间戳相等或大小代替实际先后），不能把旧轮固定输入中的假设替换结果当真实闭包，不能在取消回调直接evaluate或循环同轮建单；BT按固定后续合法历史评估点，Shadow不补过去。真正新STOP_LOSS Candidate走原完整ST-49、TR-05/07/PF-38及真实N1或合法模拟建单。

### 7. 轻量化及实际待验

仅保存原Candidate/原关键依据、原请求/取消原授权及实际条件证据、真实原操作/事实/经济回执、实际影响及必要封闭依据；同一实际条件证据可一份多引用，不能只留hash或true。等待撤核/替换受限/原责任待核由各owner原事实组合只读显示，不建TakeoverTask、接管生命周期表、定时重试任务、条件预占表、第二取消器或仿射H轨迹。原合法后端有界消费及TR-12原未决核查，GET/HEAD/SSE/打印只读，不发撤、补计划/触发、重启来源预算或释放。真实接管/取消/关闭需有证原实际端点/资源/锁序/时间和故障，J08及工程未证不得启真实路径。模拟仅各自scope、固定模型/合法历史或处理钟及同库原事务，原单本地取消与观察竞争按 [Trading/SIMULATION simulation-common-order](SIMULATION.md#simulation-common-order)、[Trading/SIMULATION simulation-control-order](SIMULATION.md#simulation-control-order)；TR-14～17/模拟公开接口及P04生命周期现行设计已完成，不新增独立模拟取消器或运行owner反向依赖。R10多symbol、E05旧周期及全部原N1/N2/N3保护保持。

### 8. 验收（全部NOT_EXECUTED）

| 编号及原覆盖 | 输入/操作 | 必须结果及禁止 |
| --- | --- | --- |
| TR-13-T01 · V-01/04/09/18 X-01/02/04 | 错scope/symbol/share/account、原kind不明、同logicalBuy其它份额 | 只准确原同share自动止盈，不猜身份/扩授权 |
| TR-13-T02 · V-04/09/10 X-01/04 | 原trigger与多个轮Candidate、未可靠整轮/过期/伪造建议 | 仅可靠当前候选新登记，trigger不直接发撤，无新消费状态 |
| TR-13-T03 · V-04/05/09 X-03/04 | 同share旧未接纳止盈，止损优先；原止盈接纳竞争在先 | 无旧责任时普通止损；先成则转实际接纳分支，不造取消 |
| TR-13-T04 · V-06/09/10 X-04/27 | Q=q10、L/R/I均10、free0 | O10/O_c0，条件10非20，真实新预占0 |
| TR-13-T05 · V-06/08/11 X-27 | total20 L9 R10 I7 D2，目标L/R/I均6 | O14/O_c8，上界6/12，独立D及其它资源保持 |
| TR-13-T06 · V-06/08/09 X-04/27 | 同责任分量/重叠未知、仅聚合数、跨symbol及遗留/他单 | UNKNOWN/实际独立限制，不猜I或借他笔，不新增公开方法 |
| TR-13-T07 · V-06/09/10 X-04/24 | 已消费部分、实际q与原qr不同、尾量及原C | 条件只剔除有证可解除分量，完整当前q/C及尾量不裁 |
| TR-13-T08 · V-05/06/08 X-03/27 | 假设释放与实际PF-38、ownReservationIncluded企图 | 无预占/容量/真实释放，无本笔例外、条件非许可 |
| TR-13-T09 · V-09/10/20 X-24/26 | S98.10/q10/minNotional990、动态规则缺证 | 不可行/未知不撤，不抬S、缩量、改T/F或市价 |
| TR-13-T10 · V-09/10/20 X-04/26 | H01普通BNB估值超L、实际支付/必要报价缺 | 普通超L不独立否决，当前必要保护仍核，不重新solve |
| TR-13-T11 · V-04/09/10 X-01/04 | PF-33原责任及PF-37 CURRENT、旧实际计划/新依赖 | 当前性非条件通过；不改旧候选，不普通quote代PF-32 |
| TR-13-T12 · V-05/09 X-03/04 | 已接纳有证未H、Claim存在且旧路径封闭 | 原封闭及PF-02/03未用关闭，不外部取消/重领，下一新轮 |
| TR-13-T13 · V-05/08/19 X-03/08 | 已接纳/Claim未知、进程退出、查无/超时 | 不猜未交接/释放、查原完整结果，无替代单 |
| TR-13-T14 · V-05/09 X-03/04 | MAY_HAVE_BEEN_SENT后证已受理/确证未受理 | 原事实分支处理，身份未知不盲撤/换键 |
| TR-13-T15 · V-05/07/09 X-04/30 | 原有效止盈partial、真实新basis及旧trigger | 先事实/实际授权核；合法时仅准确单张余责取消，不ONLY_NEW |
| TR-13-T16 · V-05/08/09 X-03/27 | 同目标本人/安全/R05并发、原未决取消、同trigger新轮 | 同目标原排他、原操作核查，无重复取消/换标签 |
| TR-13-T17 · V-05/09/10 X-03/04 | R05不可行、PF-32确证/UNKNOWN、本人单撤 | 三授权独立，不降级或借授权，无旧周期自动出口 |
| TR-13-T18 · V-05/09/15 X-03/05 | 新登记前Candidate到期、原登记后正常到期 | 前者拒新登记；后者按真实原授权/H02复核，不机械TTL/延时 |
| TR-13-T19 · V-05/09/15/20 X-03/05/26 | 暂停/关卖/锁/改绑/客观禁写先于H、H先、关买 | 实际先后；H先保责任，关买不单独清触发，实际候选仍核 |
| TR-13-T20 · V-05/08/19 X-03/08 | 原封闭/取消登记/Claim COMMIT未知、同键异内容 | 原排他新RC、封迟到，复用或冲突，不重领/重发 |
| TR-13-T21 · V-05/09/18 X-03/04 | 真实取消Claim/Permit、客户端重送/第二出口企图 | N1四防线及一次H，固定正文、重送0 |
| TR-13-T22 · V-05/08/09 X-03/27 | 取消拒绝、目标仍有效、预算耗尽、旧未知 | 不等终结/不无界重试，真新授权/新轮及原结果核清才新操作 |
| TR-13-T23 · V-07/08/09 X-04/27 | T-PAGE、T-MERGE/PF-02、T-ECON/ACK、撤中Fill | 原真实事实及影响无空窗，准确应用独立，ACK不先释放 |
| TR-13-T24 · V-06/07/09 X-04/27 | 取消成功、费用/经济/余责未知、容量/尾量 | 保原责任，仅确定未用可靠解除，容量不自动关 |
| TR-13-T25 · V-09/10 X-04/30 | 零成可靠撤清basis不变、价格回升/H01普通变价 | 保适用S/trigger；后续新轮，不要求再触价、不自动建单 |
| TR-13-T26 · V-07/09/10 X-04/30 | Q10/C1000撤中成4余6/C600、真实费/计划实变 | 旧触发失效、新可信计划/合法R，原B不改、不用旧S/q |
| TR-13-T27 · V-07/09/10 X-04/30 | 原H冻结、多Fill及闭包、零成无变化、实变/全退出/缺证 | J04 KEEP/未激活新阶段/END/RESTRICTED，不仿射或播种、不清锁 |
| TR-13-T28 · V-04/09/10 X-01/04 | 取消ACK回调、同轮旧固定输入、后续真实新轮 | 不回调补轮/直接替代，实际闭包可知后新合法轮/ST-49 |
| TR-13-T29 · V-05/09/15/19 X-03/05/08 | REAL/Shadow重启、旧trigger、已登记未决取消、旧worker | 不复活/补发，原事实及责任核查；BT历史恢复区别 |
| TR-13-T30 · V-08/17/19/20 X-08/27/28 | J08来源获取未编制、E05旧原责任、GET/SSE、清理 | 依现有证据受限、报告缺口，无旧出口/读写恢复，保防重 |
| TR-13-T31 · V-12/13/15/18 X-07/31 | 模拟原取消与合法观察竞争、固定模型/历史钟、真实凭据企图 | 自身原顺序/事实/未知保护，真实调用0，J07后批验证 |
| TR-13-T32 · V-04/05/08/09/19 X-01/03/04/27 | 全链候选→条件计算→原封闭/取消→闭包→后续新轮/接纳逐边界故障 | 原责任真实无重叠、准确回执/原身份，未知保原保护，无自动替代/新表 |

<a id="closure"></a>

## 本批自检与开放责任

J06-1已完成TR-05及[PF-38](../portfolio/CAPITAL.md#pf-38)，2功能38项验收（20+18），累计44功能566验收/14候选HTTP/4组13已编制候选公开Java方法，Human认可（实际远端7b324f9bd74b407036d134c4cc9f226bf4dca819）。J06-2 TR-06/07已完成2功能42项验收（18+24），累计46功能608验收/14候选HTTP/4组13已编制候选公开Java方法，Human认可（实际远端c45fdc88e24b147b0a6a0bf80b05a1260abfeb58）。J06-3 TR-08/09已完成2功能46项验收（22+24），累计48功能654验收/14候选HTTP/4组13已编制候选公开Java方法，Human认可（实际远端c5f29398a4b4612ce8ac263fc8a03de96103d514）。J06-4 TR-10/11已完成2功能48项验收（22+26），累计50功能702验收/18候选HTTP/4组13已编制候选公开Java方法，Human认可（实际远端c64121975001fb8d041f5c4c0e9d136f206b44a8）。J06-5 TR-12已完成1功能36项验收及J06整体9功能210项验收，累计51功能738验收/18候选HTTP/4组13已编制候选公开Java方法，Human已认可本批、J06整体及J06-5-N01～03（实际远端5bb5d3acf67f217c5960c43d35df09c91c55f32b）。J07-1 TR-13新增1功能32项验收，P03累计52功能770验收/18候选HTTP/4组13已编制候选公开Java方法，无新增HTTP/公开Java/SSE/表；原TR-05～12与J06联合收口正文、原192项EXECUTION验收及原PF-38全部保持，原738项P03及539项P02验收保持、工程均NOT_EXECUTED。

| 非阻断注意事项 | 后续实际责任 |
| --- | --- |
| J06-1-N01 | 原身份/不可复用clientOrderId、规范化真实正文/同键回执、物理唯一约束及原事务/PG隔离、真实短门/时效/COMMIT未知及多JVM待J06-3/5、J09与工程；原N1/N2/B-04保持。 |
| J06-1-N02 | PF-38真实事务传播及资源全序、唯一预占/容量、卖出占用即时影响/Strategy阶段衔接、原本笔例外、公共与运行两层资格、真实来源与并发需J06-2/3/5、J08、P04及工程；targetCapacity=0开放。 |
| J06-1-N03 | 实际量价/费用/filters/STP、真实账户公开能力、人工/取消/PF-32及R05执行、原Claim/Permit/H、未用释放及安全清理仍按J06-2～5/J07～10/P04和工程，未证路径不放行、不增第二出口。 |
| J06-2-N01 | 真实ask/bid、实际网格/step/filters、真实账户订单类型/反向订单/STP及原来源能力，完整B与毛量、适用当前性/机会复核及实际固定请求需J06-3/J08/P04与工程；B-01～03开放。 |
| J06-2-N02 | 完整买/卖收费路径/原币支付、PF-26～31精确全量/最低性/取高复核、固定S/H01/H02及原保护、真实量化/资源及J04状态衔接待J06-3/4/5、J07/08、P04及工程。 |
| J06-2-N03 | 实际PF-38唯一预占/原接纳与N1/原事实交付、原本笔/容量/原未知与真实短门，PF-32实际撤核/R05接管、原关闭/安全留存待J06-3～5/J07～10/P04及工程；targetCapacity=0开放。 |
| J06-3-N01 | 固定实际锁文件/数据身份、终生OS排他、双JVM及实际退出、持久唯一Claim/明确COMMIT、私有Permit/CAS与实际H不可撤回原语、DB锁释放后共同门连续保护及时间线性化均须工程证明；B-04/N1/SEC不关闭。 |
| J06-3-N02 | 真实固定适配/TLS/账户/Key修订及原签名时钟、共享真实预算/门→limiter、客户端代理所有自动重送关闭、实际H计数与有限传输/响应语义仍J08及工程验证；未证真实写禁用，B-01～03/N1/N3/SEC不关闭。 |
| J06-3-N03 | T-CLAIM实际必要责任影响同事务、T-RECEIPT作为TR-03来源特化、直收失败/未知原保护、原事实/经济交付、取消实际授权及原关闭/未用释放/安全留存仍J06-4/5、J07～10/P04/P05及工程；不重领、不新增真实出口，targetCapacity=0开放。 |
| J06-4-N01 | 人工准确原选择/合法分配、本人确认/提醒参数与价格真实用途、实际量价/费用/占用、同资源竞争与旧路径封闭、HTTP安全及实际回执/源规则待J06-5/J08/J10/P04及工程；无扩大人工/外单授权。 |
| J06-4-N02 | PF-33原责任显式投影及PF-32整单/独立数量/可比归因、实际真实更正闭包及PF-37最终适用、同目标原取消排他/登记/唯一N1与全部真实能力待J06-5/J07/J08/P04及工程；未证不放行。 |
| J06-4-N03 | 撤中事实、原取消/发送未知、原关闭/确定未用释放及J04/H01/H02、R05真实接管和共同模拟、E05安全留存/原查询及后续工程仍J06-5/J07～10/P04/P05；原targetCapacity=0及全部原待验保持。 |
| J06-5-N01 | 原责任影响及无Fill关闭事实经现有PF-02/03实际调用、原同库事务及真实资源/消费/释放/容量/回执、前后无空窗与原未知/迟到实际证据待工程；若原事实投影/应用不足保限制并报告，不增独立释放/第六方法。 |
| J06-5-N02 | AC-01当前仅已存观察/待交/影响及ACK，Trading所需Account实际新来源获取公开工作尚未编制；J08落实准确R/C/G、原请求/范围、READ_HANDOFF/真实端点及共享有界预算、比较/权限/实际覆盖，未证不核清释放，N1/N2/N3/B-01～05及SEC保持。 |
| J06-5-N03 | J04真实阶段/固定S/H02与原责任闭包、三类取消及R05完整接管/共同模拟、E05结束交接/遗留核对/安全删除/原查询与真实N1/PG/故障、性能及正式迁移仍J07～10/P04/P05及工程；targetCapacity=0和全部原待验开放。 |
| J07-1-N01 | PF-33同原责任实际分量/完整性及PF-10条件并集/两层来源、真实替换规则/支付/固定S及PF-37当前性和Strategy原Candidate/已登记取消边界须实际公开投影、J08及工程证明；实际接口证据不足保护并报告，不增第六方法。 |
| J07-1-N02 | TR-11/12原登记/未交接封闭、同目标排他/真实N1、原取消及经济回执/占用闭包、H02真实竞态、未知/撤中事实与后续新合法轮的原子性/时间/并发仍J08/09/P04及工程验证；无第二出口/条件预占。 |
| J07-1-N03 | J04原实变/零成/冻结及阶段原子性、模拟合法本地取消/观察顺序及共同模型仍J07-2～4/P04，E05/J08实际来源获取接缝、J09/10留存/查询、正式迁移与全部原待验保持；targetCapacity=0开放。 |

J06-5-N02为原批次注意事项，J08实际公开来源工作及核清合同已由[AC-04/05](../account/SOURCE.md#ac-04)、[AC-06/07](../account/RECONCILIATION.md#ac-06)正式承接并纳入P03设计验收，真实端点、覆盖、权限、预算、事务及N1/N2/N3/B/SEC技术待验全部保持。


J06-PRE-N01～08、J06-1～5及J06整体和各批N01～03均已获Human认可，J07前置PASS_WITH_NOTES、J07-PRE-N01～08及四批路线已获Human认可；全部技术待验保留。J07-1静态自检PASS_WITH_NOTES、J07-1-N01～03待Human认可，非独立审核。未执行Java/PG/真实账户/订单/故障/性能/模拟测试。全部R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景、J01～J05、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及原技术待验保持。无新增A/B事项、R11或表；不自动启动J07-2、Codex、正式迁移、P04、代码或真实账户操作。 原J06-1～5及J07-1的编制待认可/后续接缝/容量待核均为当时历史状态；AC-05真实获取及TR-12调用、J09 A-01新配置最小1、TR-13接管与共同模拟均已正式定义（[Account/SOURCE ac-05](../account/SOURCE.md#ac-05)、[Trading/EXECUTION bounded-original-check](#bounded-original-check)、[Portfolio/POSITION j09-a01-capacity](../portfolio/POSITION.md#j09-a01-capacity)、[Trading/SIMULATION functions](SIMULATION.md#functions)），原技术待验及全部验收原文保持，不把已完成的设计接缝视为未定义或工程已验。

[WORKFLOW](../../06-WORKFLOW.md#checkpoint) · [返回功能目录](#functions)

<a id="n3-local-orchestration"></a>

## J08-3 附属合同｜N3跨owner本地截面及可靠发布编排

> 经Human四文件授权定向增补；原TR-05～13及224验收、N1/原请求及取消/关闭合同保持。本节实际内部职责不新增TR功能编号、Trading公开Java组或HTTP。Account AC-06/07及Portfolio公共投影见[主合同](../account/RECONCILIATION.md#ac-06)、[公共经济](../portfolio/CAPITAL.md#n3-public-basis)。TR-12/J06-5-N02旧文中的获取未编制是历史停点，实际AC-05已编制同组requestAcquisition/readAcquisition；原真实工程未关闭。

### 1. 实际入口和范围

内部 reconcileAccountWork / readLocalReconciliationCut / publishAccountComparison（职责名）承接固定V3 N3。Trading是跨owner编排者，Account唯一真实核清权威，P唯一经济权威；不创建额外协调模块/核对调度器。触发为原AC-05合法work的必要比较、实际原责任查核、日常/首次/本人合法核对/重连/恢复，原Account内部产生work可用AC-06 readComparisonWork只读发现；不等Trading先发新demand才有工作。必要新增外部读取先依TR-12已有事实与原回执，证据不足才原requestAcquisition；不持T/P私锁调用请求/同步等待网络。Account不回调T；复用原共享有界后端、按稳定work键公平发现，不新增每订单/遗留单线程或专属轮询。普通GET/HEAD/SSE、结果查询无任何执行/取网/修复/恢复副作用。仅准确REAL稳定账户/环境，PUBLIC_ACCOUNT无活动运行亦合法；模拟真实Account/门/凭据/Claim/Permit/H为0。

### 2. 一致本地截面实际组织

| TradingLocalPart | 必须固定 |
| --- | --- |
| identity / coverage | 准确原账户/环境、实际公共及相关scope/symbol/asset/原责任范围、原真实成员及完整性证明、事实/影响/原结果头；未知集合显式。 |
| requests / claims | 所有相关原intent/request、固定clientOrderId、Claim及原调用/实际可能H、真实未交接/未受理/已受理知识及原回执；无orderId未知发送也保，不只按活动运行/近期创建时间取。 |
| orders / fills / fees / cancels | 原复合orderId与原关联、已证状态/实际数量/余量/真实逐费项及必要覆盖、所有相关未决取消与准确原目标、外单/原外部锁定证据、原事实版本、已证与未证字段。已证终态不等经济已清，疑似QSP未知请求不改标外部。 |
| delivery / closure / legacy | 原T-MERGE/直接输入/未存影响、原经济待交及可靠消费回执、真实未清责任/旧路径封闭、E05原遗留身份/必要安全留存及同一原预占关联。保清理后仍需的实际责任，非订单差异不造遗留单，不用已结束摘要当当前事实。 |
| dependency | 全部实际所需成员/原根/证据范围及准确原事实/影响头、原准备边界和实际非DB在途/未存限制的可证栅栏；缺证/未知不当空。 |

1. 通过AccountReconciliationApi.readComparisonWork或原已登记work确定实际合法范围，先beginComparisonAttempt可靠消耗原work/slice次数；同键重读非重领，不额外新开slice/重置预算。原真实外部读取/覆盖沿AC-05；比较不联网。必要新取证/变化导致旧attempt不能继续，保真实失败原因和已耗。
2. 组织同一个真实read-only REPEATABLE READ事务（隔离级别在首查询前定，实际同库同事务传播，非各owner独立事务）：自身批量读取TradingLocalPart，经PortfolioAccountReconciliationApi.readAccountReconciliationBasis读取实际P公共截面，经AccountReconciliationApi.readComparisonBasis固定实际A已存来源/头/影响/覆盖及原工作；三个实际内容及原消费回执/完整成员/必要资源证据固定，不能以事务外缓存替换。Account公开类型仅其自己的中立DTO；T将T/P实际内容/修订转换为A LocalReconciliationCut，保实际原引用，不传私有实体或自报true。资源集合按原动作/共享资产实际依赖确定，完整性包括零成员、无活动运行及必要遗留/未知；一个局部分页/最大revision不证明全集。
3. 本地批量读使用原稳定索引/实际键集及原有界资源，候选100责任键/128对象键分批仅事务内遍历，不作业务最大量。实际时限/资源不足保范围未证，结束读事务，不能跨用户、网络等待或跨多个RR拼页，不在共同短门长持读。固定内容或可靠不可变引用及实际完整性证据后关闭读取事务。实际非DB未存响应/在途责任等必须通过原真实保护/栅栏可证，数据库快照不能抹掉未存风险。
4. 调Account evaluateComparison在锁外纯计算并返回PreparedComparison；真实边界/差异/可选归属主定义归A，T/P各自权威不变。仅准确原请求/取消及真实相关责任可核，不能把比较结果当未受理证明或P释放命令。已可靠事实补证仍原T-MERGE/PF-03/04，N3编排不代替原接收。

### 3. 最终可靠发布及动作复核

门外固定原attempt及实际PreparedComparison、完整必要依赖及资源集合；新READ COMMITTED外层短事务先REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account lockComparisonForPublish(COMPARISON)取得并保持实际A资源及原结果/工作保护→T实际原请求/事实资源→P verifyAccountReconciliationBasis及其实际公共/运行资本→必要末端资源。新成员、头变、原时间/覆盖/边界/影响缺证或集合改变即退出；不能持后序锁再取得A或在门内重跑RR/分页/联网/大计算。核真实当前性和原共同门连续性，明确所有有关写者及成员变化的保护。固定T自己的实际核准分量及P公开核准结果，转A拥有的实际证据类型（实际同一事务/调用及原保护上下文，非浏览器可伪造布尔），调用A publishComparison，不再次倒取前序资源；同一外层可靠提交原结论/差异/影响/原attempt计量及回执后才返回成功。仅自己结果修订推进的真实后继须保实际关联，不能掩盖新影响。失败退出释放资源，按AC-07 FAILURE_ONLY原尝试短提交保实际原因/未完/消耗，不让旧失败覆盖更新核清；两次耗尽保原work续接。COMMIT未知按原排他、新RC和旧迟到路径封闭核完整结果，不重领旧attempt/新发撤。

T-ACCEPT/H及实际原取消仍按原TR-05～11各自原前提，从AC-03 readExecutionBasis、AC-07 readReconciliationResult/AC-01 readImpact读取适用N3分量及真实期限，最终在A资源位置核A侧，在T/P资源位置核实际自身及P所需依赖（现有PF-37及本批P真实公共投影的实际头证据）。N3是实际动作必要证据之一，不能用旧RECONCILED、原全账户比较标签或一次余额相等绕原许可。只本笔预占例外PF-10/37仍核真实同原映射/未消费足额/唯一变化；Claim自己的实际影响后继独立按TR-08核，不混为ownReservationIncluded。相关T事实/原责任变化及直接未存输入必须按原TR-03/T-RECEIPT、T-ACCEPT、T-CLAIM、原关闭/后续E05交接和PF-02/PF-38保证P经济实际影响及时且同事务可靠覆盖；无关T-only防重不机械影响P，但若实际P依赖无法证明充分映射则相关P动作受限。实际保护不能可靠保存时停依赖新增动作。P独立动作只走A/P，不允许反向T查询。实际H仍原唯一出口、最终时间/权限/实际传输保护；本编排不产生或恢复Claim/Permit/H。

### 4. 订单及费用归属修正实际接缝

内部 resolveExecutionAttribution 只处理真实订单/Fill/fee及疑似原QSP责任，依AC-07准确唯一证据或原本人合法候选确认。门外固定原观察/实际直接输入、原请求/订单/Fill/费用稳定根、原来源/事实/已应用分量及候选/修订、实际影响及所需资源；准确新RC原共同门→原操作→scope/control→A lockComparisonForPublish(ATTRIBUTION)→T→P→原末端资源短核全部必要当前证据与原选择。本人不能任填归属成本/强制释放；未知QSP原关联未证不改标外部，候选变化重预览/待核。调用A resolveAttribution：

- 对已有Account原观察：可靠保存同原ObservationRef有证解释后继、原固定目标待交及影响；后续经原AC-01读取准确sourceRevision、TR-03/T-MERGE原事实/修订及P自有影响登记、TR-04/PF-03经济应用及ACK，保持原事实身份和原物理证据不变；解释修订虽可能与原始数量/hash相同，仍须核有证后继关联、原消费范围及实际影响，不按纯运输重复忽略。非真实经济变化不造第二根。
- 对直接T原事实且无A观察：原Account解释与原TR-03/T-RECEIPT现有归并入口在本次外层事务可靠保存准确原实际证据/后继关联、原事实/经济待交/头及PF-02原P影响；不得伪造A观察/ACK，A确认若T归并/登记失败整体不提交。预先固定并锁核实际集合；原TR-03参加同一实际事务，不另开事务、不跨外层提交返回可靠成功；只有同事务确证接纳才能结束该准确归属选择未决原因，真实经济/责任待交仍由T/P原可靠保护，不能留下依赖虚构A ACK的第二待交。若实际原归并不能可靠承接该证据则保原限制/报告技术缺口，不新增任意写表或第二经济入口。
- 无Fill来源仍由P直接消费A，不经T修正中转；任何实际消费按原根/真实后继及已应用分量差额，未知原确认/归并/应用/ACK分别查原键，不把运输/证据确认当经济结束。

结束冻结摘要不改，E05原遗留人工处理完成/可靠解除/删除的实际操作仍J09，不由本比较自动完成、不增旧周期真实出口。原J04阶段、固定S/H01/H02、原保护及真实迟到经济责任保持。本节验收并入[AC-06/07](../account/RECONCILIATION.md#ac-06)，实际事务传播/成员/共同门/时效、真实端点和故障全部NOT_EXECUTED。


<a id="tr-35"></a>

## TR-35 订单、Fill及费用的E03受控归属与原归并结果

> J10-4 DOCS_ONLY。继承[TR-01～04](FACTS.md#tr-01)、[原N3及订单归属实际编排](#n3-local-orchestration)、[TR-12](#tr-12)、[AC-07原归属](../account/RECONCILIATION.md#attribution-resolution)、[AC-19共同归属HTTP](../account/RECONCILIATION.md#ac-19)、[AC-17/18](../account/SOURCE.md#ac-17)、[PF-02/03/25](../portfolio/ECONOMICS.md#pf-02)、E03/E05（历史出处：`ddqqbb/qsp@6d8178073b3fa7a51794b3bd5ffc76ad9fa756e9:docs/V4.0/05-PENDING.md#e03`；现行：[Account/SOURCE public-reconciliation-http](../account/SOURCE.md#public-reconciliation-http)、[Account/RECONCILIATION ac-19](../account/RECONCILIATION.md#ac-19)、[Trading/EXECUTION tr-35](#tr-35)、[Portfolio/ECONOMICS pf-50](../portfolio/ECONOMICS.md#pf-50)、[Trading/LEGACY tr-23](LEGACY.md#tr-23)、[Trading/LEGACY tr-25](LEGACY.md#tr-25)、[Portfolio/LIFECYCLE pf-44](../portfolio/LIFECYCLE.md#pf-44)、[Portfolio/LIFECYCLE pf-45](../portfolio/LIFECYCLE.md#pf-45)、[Trading/LIFECYCLE tr-26](LIFECYCLE.md#tr-26)、[Account/RECONCILIATION real-reconciliation-cleanup](../account/RECONCILIATION.md#real-reconciliation-cleanup)）。本节只追加本人受控入口及公共原事实效果读取；原TR-05～13全部正文224验收及原公开接口保持。0新增公开Java方法/组、数据表、服务、SSE或真实写出口。所有工程NOT_EXECUTED。

### 1. 实际HTTP及原目标

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| POST /api/trading/account-attribution/preview | AttributionTarget（AC-19，固定真实TRADING目标） | AttributionPreview（只读） |
| POST /api/trading/account-attribution/confirm | AttributionConfirm（原operationId，固定HUMAN_CONFIRMED） | OperationView + 原AttributionReceipt |
| GET /api/trading/reconciliation/effects | EffectReadTarget（DIFFERENCE/SOURCE/FACT，准确原账户及引用/修订）；part=SUMMARY/FACTS（默认SUMMARY），cursor?/limit?仅FACTS | TradingEffectView或QueryPage<TradingFactPart> |

真实PUBLIC_ACCOUNT本人入口，无活动运行、旧周期明细安全清理或Key已更换仍可按准确有权原对象读取。稳定账户/environment、原symbol（实际事实适用才有）、原scope/归属、原request/clientOrderId/真实复合orderId、RealFillRoot及实际费用原分量分别核；不以现symbol活动周期、裸ID、近似时间/金额或当前Key替代。未知H无orderId只保原请求/责任及真实候选，不能制造外单或Fill。只有原证据实际允许的TRADING候选可由本入口预览/确认；真实无Fill外部流使用PF-50，不转T伪造订单、Fee或第二经济根。一个真实疑似归属尚不能确定目标owner时保UNKNOWN，不以客户端路由决定owner或强制标外部。

共用AC-19、AC-17/18及SYSTEM/AC-12原安全、公共非运行OperationView/真实未知和有界资源。所有POST含预览须合法同源Host/Origin/session/JSON/CSRF；确认绑定实际本人目标和内容。普通GET/HEAD及预览不解密、签名、联网/取证、登记work/attempt、执行T-MERGE/T-ECON、核清/释放/清理或恢复；模拟拒真实操作。

### 2. 证据及影响预览

1. T在短read-only RR按准确原账户及原候选实际归属，调用原AccountReconciliationApi.readReconciliationResult实际E03 PREVIEW用途（见AC-19，不新增Java方法或伪造attempt），必要AC-01 readObservation/readImpact仅实际合法原目标，取得原差异/候选真实固定内容及原观察修订、解释/实际影响、真实来源当前性及待核依赖；T读取自身真实直接事实/订单、原请求及Claim/H、原取消、Fill/fee、实际归并/待交/原回执与E05原关系，P原readAccountReconciliationBasis用于该真实归属用途取得同RR必要公共/运行原成员、来源、实际占用/已应用及影响。T/P不反向依赖，A不读T/P私表。无原A观察的直接T事实明确N/A，不为预览制造ObservationRef/acquisitionId。若真实所需原成员、候选全集/身份、已存原事实或同RR/实际非DB保护不证，保具体缺证，不能宣称可确认。
2. 锁外按原AC-07、TR-01～04及实际原经济依赖确定真实选中解释、受影响的原请求/事实/原根及可能实际经济范围；P唯一经济权威，T只消费P原公开实际已存经济分量及可证中立引用（readAccountReconciliationBasis、readEconomicReceipt及原PF-02/03事实链），不自行派生新成本/NAV/本金、可卖或可授权金额。已存真实比较/候选的影响可证者显示原实际范围及修订；需后续真实闭包才能确定的金额/费/成本/前序明确待核，不能假设所有未来经济值已知。若这些未知使本次合法归属/必要确认影响不能证明，则不予确认。原独立经济未知若不影响本次实际合法解释可保真实限制及后续责任，不要求无关旧成绩完整。不能为预览调用任何经济写、原事实归并或外部读取方法。
3. 区分可证原QSP请求、准确外部独立责任/真实公共归属、原有证别名和真实原归属解释；查无本地或无orderId不等外单/未受理，不能由本人把可能原QSP未知责任标外部绕保护。唯一事实/候选真实可证且其他可能排除时依原AUTO_PROVEN事实链自动处理，不新增本人审批；只有原证据允许多个真实候选且实际需要本人选择才提供HUMAN_CONFIRMED预览。候选集合截断或未证不能当唯一。确认不允许任填真实数量、费率/费、余额、成本、归属金额、释放量、全接受/忽略未知、改旧原授权。实际候选/成员/解释、来源及影响修订与所选真实原对象绑定；预览实质变化重新本人确认，旧原事实经济影响不能被新选择覆盖。
4. Preview按AC-19给原状态/实际候选前后关系、可证原证据及原影响分量/必要未知、独立T/P当前性、原确认实际范围及期限；清楚说明确认仅可靠解释/原路径必要原子效果，经济后续独立。原实际直接T输入、实际A观察、外部同边界/源时效各自语义，不能将普通预览变成核清或发送许可；不持锁/事务跨用户。无新独立预览表。

### 3. 本人确认的真实新RC事务

1. 先在实际合法原身份/原目标下使用readReconciliationResult(ORIGINAL_RESULT)核原operationId、原规范非秘密命令内容或真实原确认引用及可靠回执；同键同完整内容原结果优先，即使后来候选/工作过期、旧明细删除、当前绑定/状态变化；异内容冲突，等价不证不能从同目标/hash猜。普通原结果读取AC-19不执行此确认/恢复。新的合法确认才核当前真实预览、原证据/原候选及实际必要影响，重新固定实际同RR及完整必要成员，结束事务锁外准备真实解释后继、所需原TR-03归并输入（直接T路径）及PF-02必要影响，不能从客户端传来的值构造新事实或经济目标。实际所需资源/时间超限或原证明不完整退出，缺证不确认。
2. 原实际全序REAL_WRITE_INTERLOCK→原operation排他→必要scope/control→Account lockComparisonForPublish(ATTRIBUTION)→T原事实/请求/原责任→P公共及运行资本（原verifyAccountReconciliationBasis及PF-02实际原保护）→必要root/application/flow/share等末端；实际A/T/P同一新READ COMMITTED外层事务；仅实际需要的原资源及原影响范围，不能把全部账户一律写锁。原相关成员新增/移除、旧路径/未存影响及发布竞争必须真实受共同门/原资源及实际头保护，不能只核旧行revision或认为RC自动同快照。若必要早序/同库传播未证、成员/实际影响变化、时效到达、原新事实/后继或实际候选冲突，则退出重取/重预览，不能逆序补锁、持门联网/分页/长计算。T核真实原请求/Claim/H及原复合事实/归属、当次E05、真实消费与未解影响，P核真实经济/原根/来源及必要依赖；A实际核原证据及候选，不由调用方自报true。A在前序取全部实际必要资源，后续只在原保护内提交，不持P锁后补A。
3. 调原resolveAttribution(AttributionCommand, HUMAN_CONFIRMED)仅登记已核选中解释及原影响/回执。下列两条实际路径必须严格区分：

| 路径 | 原子集合及后续 |
| --- | --- |
| A已有原观察（目标TRADING） | A同一已保护事务保存原ObservationRef实际有证sourceRevision解释后继、不可变原获取正文/业务时间/acquisitionId的可靠引用、固定TRADING目标及准确待交/来源影响/原归属回执。原获取回执不改，不能以persistPage同acquisitionId异内容重存、伪造新网络获取或增加C/刷新时效。后续原AC-01读取该真实解释后继→TR-03 T-MERGE与PF-02原P待应用影响同事务可靠保存→TR-04/PF-03/PF-25实际应用；真实ACK只在完整接收可靠后释放锁按AC-01，实际经济待核独立。后继即使原字节/hash/数量相同仍按真实证据/修订及原分量核，不能仅运输去重忽略。 |
| T直接原事实且无A原观察 | A保存真实归属解释/原直接事实引用及实际影响/原回执，T调用既有TR-03/T-RECEIPT内部真实归并参与同一个外层事务，可靠保存准确原事实/真实后继关系、经济待交/事实头及PF-02原P待应用影响。全部必要资源在前序已核并实际保持；不另开事务、不发异步消息当成功、不持后序补锁。A解释、T归并、P影响登记及原回执全有全无；任何必要分量失败则整体回滚/保真实未证限制。只关闭该已可靠被T接纳的原解释未决原因，真实经济/其它责任仍保；不新增虚构A observation、delivery/ACK或等待该假ACK才清的第二运输责任。后续T-ECON按原真实root/后继及已应用分量，原确认不重复应用。 |

4. 外层可靠COMMIT及实际保护发布才返回原可靠解释回执；真实直接T路径未可靠全成不得报APPLIED。原提交/头发布未知，保原操作及实际可能影响；沿原操作排他、真实旧执行者/事务结局、旧迟到路径封闭、新RC核完整原A回执、原T事实/必要PF-02真实原子集合。查无/当前值相等/旧ACK/后来相同候选不证未成，不能换键重做或仅重交A解释。已发生事实的原合法处理独立；可靠原解释后续真实T-MERGE/T-ECON/ACK未知按各自真实原键和实际原修订核，不重复应用或回退原解释。
5. 真实旧周期已结束的订单/费用仅处理当前公共或实际受影响活动运行，原冻结成绩、旧H/旧成本不重算；原同一经济根/原不可复用身份及已应用分量、实际源资格/占用、旧Claim及原历史保持。原E05固定保留不因归属确认、终态、真实消耗或N3核清自动调整/解除，独立TR-24/25本人ADJUST/COMPLETE及PF-44原权威；只有真实必要后继才按TR-25原规则形成当次待办，不复活原已清责任、不恢复旧额度、不造非订单遗留。无真实发撤/补发/授权/恢复、重算冻结、余额配平或清理。实际原结果GET为AC-19，不另建T本人结果路由。

### 4. 公共原归并效果只读（TR-35第三入口）

| 类型 | 真实字段 |
| --- | --- |
| TradingEffectView | 原EffectReadTarget及实际关联/安全可用性、准确原T事实/受影响范围及原source/factRevision（有证才给）、真实原T-MERGE回执/实际归并知识及实际未证影响、原经济待交/原P影响登记与实际原回执引用、T所知的P可靠消费/运输ACK范围及其依赖（不充P当前经济）；原关联合同、原真实后继及历史/当前可用性、独立QueryMeta与实际证据时点。若原身份/范围未证仅返回真实缺口，不从当前订单状态或A ACK推T已归并。 |
| TradingFactPart | 真实原事实族（REQUEST/ORDER/FILL/FEE等实际适用）、原稳定ref/root/必要子身份、原业务/可知时点、事实修订/可靠后继、已证实际值/状态/覆盖、原对应观察/解释/直接事实、T实际归并/原影响及交付/未解证据；具体原已存T→P应用引用。不得返回秘密/原始签名请求/内部锁，不以读取该页声称所有实际订单/Fee齐全。 |

1. 准确公共账号及AC-19 EffectReadTarget：DIFFERENCE经A原readReconciliationResult只读核实际差异、合法TRADING原目标/原直接事实或观察关联；SOURCE按实际固定TRADING目标及原DeliveryKey/子范围，经合法readObservation核原修订与实际可证T关系；FACT核T自有准确真实原事实及修订/归属。不可由原差额猜root、以原source最大revision代真实所选修订或只凭当前同symbol归属。无实际关联或未知发送保实际原范围/原因，不进行全账户无界反查。A源中目标混合时只取本T实际范围；无T适用目标返回有证不适用/缺证而非造事实。旧原清理仅有安全残余时按真实保留可用性，不能重建旧订单历史。
2. 以实际短read-only RR或有证等价截面读T自有原事实/实际引用、原归并/原解释/交付与原回执；A合法公开非秘密分量可参加同RR，独立P已存回执证据只表达原准确消费范围与实际所知时点，P当前效果通过PF-50原GET（前端按真实根/引用组合）。禁止在本GET发起TR-03/T-ECON/ACK/恢复、计算新经济、外部获取、发布核清或补待办。旧的已归并/已可靠交付及后续新修订未交独立；原可靠回执与当前原业务状态不同，真实P回执缺证不填“已应用”。原FACT没有经济根时如实未解。
3. FACTS按事实族及原稳定身份/子键/实际修订升序；cursor绑定实际selector、账户、原修订及真实范围，分页默认及最大100、实际资源缩页及真实覆盖/Reason，同页必要关联批读，无每订单/原根N+1或全历史扫描。点读指定原实际可用修订不偷换当前，真实新后继单独标其已证范围。前端5秒共享预算/一资源一GET/隐藏按需、不逐条轮询；读到当前事实不保证与A/P其它GET原子一致，按实际头/时点及真实修订展示。无永久公共订单历史/第二事实投影，数据复用T原可靠事实、归并/交付/保护及原操作引用，实际SQL、资源、原安全保留与源/后继识别均待验。

### 5. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-35-T01 · V-18/20 X-25/31 | 错账户/环境/原目标、无session/CSRF、模拟 | 拒不合法原域，无真实取证/写或凭据访问。 |
| TR-35-T02 · V-08/20 X-25/27 | 未知H无orderId或未匹配本地、用户欲标外部 | 保实际未知责任，不以查无造外单/候选。 |
| TR-35-T03 · V-08/20 X-25/27 | 真实跨symbol/旧scope事实、当前另有新周期 | 按原稳定身份及归属，不串当前运行。 |
| TR-35-T04 · V-08/20 X-25/27 | 唯一可证遗漏/重复/后继及多个真实候选 | 唯一原自动链，多合法候选本人确认，缺证保待核。 |
| TR-35-T05 · V-08/19 X-22/27 | 候选全集未证/预览缺真实影响或原身份 | 不发布可确认目标，不凭单页判唯一。 |
| TR-35-T06 · V-18/19 X-18/22 | 真实非秘密预览、无新work或attempt | 只读已有证据，无取证/归并/应用或比较计量。 |
| TR-35-T07 · V-08/19 X-25/27 | A/T/P独立事务或跨RR拼成员 | 实际同RR或可证独立范围，未证必要截面不确认。 |
| TR-35-T08 · V-08/11 X-25/28 | 候选经济后续尚未证、旧成本或费价缺证 | 真实原P范围/待核分开，T不计算第二成本或填0。 |
| TR-35-T09 · V-18/19 X-25/27 | 原确认实际候选/成员/影响变、时效到期 | 重取/重预览，不能旧确认覆盖新事实。 |
| TR-35-T10 · V-05/19 X-03/27 | 必要原前序资源/共同门或事务传播不证 | 退出UNKNOWN，不倒锁或独立提交A。 |
| TR-35-T11 · V-08/19 X-25/27 | 真实A观察解释后继、原正文/hash相同 | 同一原观察及有证新解释、固定待交；不当纯重复或改原获取。 |
| TR-35-T12 · V-08/19 X-25/27 | 解释后继、旧ACK/原覆盖C及时效 | 不增C、不刷新时效，旧ACK不清新解释。 |
| TR-35-T13 · V-05/08 X-03/27 | 直接T事实无A观察，原A解释/T归并/P影响 | 同一外层真实原子集合，0虚构观察/ACK。 |
| TR-35-T14 · V-05/08/19 X-03/27 | 直接路径T归并或P登记失败 | 全部回滚/保限制，不单独可靠A成功。 |
| TR-35-T15 · V-05/08/19 X-03/27 | 外层COMMIT或保护发布未知 | 查原键/完整集合与旧路径，不换键重提。 |
| TR-35-T16 · V-08/11 X-25/28 | 原解释可靠、后续T-ECON待交/未知 | 解释与应用分离，原根/分量差额，未证不称核清。 |
| TR-35-T17 · V-05/18 X-03/25 | 同键可靠结果、同目标异规范内容、旧预览 | 有证同内容优先；异/缺证不猜等价。 |
| TR-35-T18 · V-08/17 X-25/27 | 旧周期实际fee后继及E05固定保留 | 只当前实际公共影响，不改冻结、不自动调整/完成。 |
| TR-35-T19 · V-08/17 X-25/27 | 旧重复与真正新必要后继 | 同原身份及实际新当次范围，不复活旧额度或重复消费。 |
| TR-35-T20 · V-18/20 X-25/31 | effects错selector/源目标/历史修订及裸ID | 准确实际合法关联；不跨账户、造root或任意查全史。 |
| TR-35-T21 · V-08/19 X-25/27 | 旧T归并已证、P新修订未应用或ACK在途 | 分别读实际修订/回执，非当前经济完整或许可。 |
| TR-35-T22 · V-17/19 X-08/22 | 旧原事实清理、当前公共保护或无关联 | 真实可用性/缺证，不重建旧投资历史或判无责任。 |
| TR-35-T23 · V-18/19 X-22 | 大分量页、末键删、错范围游标/迟到 | 有界动态keyset、真实单页及实际覆盖，不无限扫。 |
| TR-35-T24 · V-18/19 X-18/22 | GET/HEAD/SSE、重挂/旧响应、隐藏详情 | 共预算/独立头，0取证、归并、应用、核清、恢复、清理。 |

本批原开放责任见[AC-19联合收口](../account/RECONCILIATION.md#j10-4-closure)。保J10-1～3、R01～R10、E05-N04及全部原工程待验，无R11。所有验收NOT_EXECUTED。


<a id="tr-36"></a>

## TR-36 灾后客观禁写的独立查询、预览、本人解除及原结果

> J10-5 DOCS_ONLY。Human已认可前置PASS_WITH_NOTES及J10-5-PRE-N01～08，独立确认J10-5-B01方案A（保守证据闭包），并授权本批六文件范围完整编制。只落实原[AC-11灾后保护](../account/RECONCILIATION.md#disaster-recovery)的真实独立本人解除及唯一出口保护，不改变[TR-08/09](#tr-08)、[TR-12](#tr-12)、[TR-35](#tr-35)及原EXECUTION完整正文248项验收。0新增Trading公开Java方法/组、表、服务、SSE、真实交易出口或第八模块。所有工程NOT_EXECUTED，非真实账户验证、启用、迁移或独立审核。

依据[SYSTEM恢复](../../02-SYSTEM.md#recovery)/[备份留存](../../02-SYSTEM.md#retention)/[共同全序](../../02-SYSTEM.md#coordination)/[原结果未知](../../02-SYSTEM.md#operation-recovery)/[HTTP](../../02-SYSTEM.md#http-contract)、[原DATABASE](../../03-DATABASE.md#trading-data)、[原N1 OS排他](#os-egress-lock)/[真实H](#n1-claim-h)、[AC-20](../account/RECONCILIATION.md#ac-20)、[P灾后公共截面](../portfolio/CAPITAL.md#disaster-public-cut)/[早序资格](../portfolio/LIFECYCLE.md#disaster-cycle-check)、[S旧执行封闭](../strategy/CONTROL.md#real-recovery-closure)、[原ST-21/22](../strategy/CONTROL.md#recovery-boundary)、[AC-10混用](../account/RECONCILIATION.md#mixing-release)、[PF-19风险](../portfolio/RISK.md#pf-19)、[R10 E05](../../01-INDEX.md#joint-legacy)。固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及已确认替代范围保持。不新增R11，不以本功能替代工程安全证据。

<a id="disaster-protection-identity"></a>

### 1. 原灾后保护身份、触发及唯一权威

Trading作为原真实发送、共同门及跨owner编排者，落实原SYSTEM/AC-11已定义的灾后客观禁写原因及其准确解除回执；不是全局用户运行开关。实际安装/数据/OS/文件技术事实由原启动/受控维护及真实技术边界提供，A/T/P/S各自事实权威及独立限制保持。本功能不在T重存A权限、P经济、S控制，不产生第二安全权威、独立防回退账本、许可服务、恢复工作表或常驻监督任务。复用原灾后保护/影响头与原operation持久化组织，以下为必须可核的逻辑内容，不新增物理表、持久全景快照或第二结果记录；原结构实际容纳方式及可靠约束须工程验证。若确需扩大原持久化或安全架构，先独立A/B授权。

| 原逻辑分量 | 必须真实表达 |
| --- | --- |
| DisasterProtectionRef / revision | 实际灾后原因的稳定原身份及其准确修订、真实触发/生效范围、原恢复或故障上下文（实际安装/数据/存储身份及本次恢复边界、必要可信原证据引用）、实际已知发生/发现/可靠记录时点、原未解证据/原因、原解除决定及回执引用（如有）。原对象不得因刷新、重启、当前Key、读成功或重复用户请求重建。原身份可采用既有原保护/operation稳定opaque键及可核的实际恢复关联；随机新ID、时钟、数据库自报版本或hash单独不能证明本次是真实新原因、旧数据连续性或跨回退不复用。 |
| 真实范围 | 安装/真实出口共享基础受损，或已证准确稳定账户/environment及实际相关公共/原scope、asset/symbol/责任范围。共享基础/账户身份/影响无法缩小时保全部可能受影响REAL（所有发撤）；只有独立真实证据足以隔离才按原准确依赖缩小，不按当前窗口或币种拆真实出口。没有可证稳定账户、没有活动run或原范围不可读时，先展示实际安装级/未知限制；不造accountRef或run。 |
| 原保护状态与知识 | 原原因有效/原解除决定可靠记录/原有效解除已证，或真实结果未知/不可读（逻辑投影，不是新业务状态机）；实际启动/出口守卫、OS锁/数据安全、原实际头发布及其它保护分开。数据库不可用或未能可靠登记原因时，实际守卫先保持禁写，查询应显示未证及真实范围，不伪造已成原因ref或可确认目标。原查无原因不证客观基础可靠。 |
| RecoveryEvidence | 真实数据及安装/存储身份、受控维护/备份/恢复范围及连续性、真实旧出口/进程/迟到路径、实际原不可复用身份及缺失区间、A/T/P/S原权威证据及实际完整成员/保护/头、真实时点与有效条件、未证范围。后端实际原值/可核不可变引用而非仅摘要、证据自报布尔或用户上传任意日志即采信。 |
| ReleaseReceipt | 原operationId、原准确保护ref/revision及实际规范本人确认、真实原解除决定及依赖范围、原保护头的实际有证前后关系、可靠外层提交与实际发布知识、保持原因/原责任、原结果及真实证据引用。原历史可靠解除和现在出口/新原因/实际许可独立。原内部返回不是可靠成功或新许可。 |

实际触发及保护遵原AC-11、SYSTEM §7/8：已知旧库/旧备份恢复、关键正式事实/来源损坏、安装/数据/秘密/Schema/约束/安全基础不可信、旧真实出口未可靠封闭或原必要连续性无法证明，均在真实私有写适配器可能可用之前先客观禁写。普通重启与合法短断线不自动当灾后；只有确证原连续性及原实际条件才走原普通恢复。不能可靠判断本次数据及安全基础时不得把它分类为普通启动放行。正常全程序重启仍可靠保各实际运行本人恢复门与原旧路径封闭；旧备份不是新空库初始化。

1. 启动/受控维护进入真实写路径之前，原实际进程先处于拒新真实发撤状态（尚无可核实际原因记录也必须拒）；竞争原真实固定data目录的real-egress.lock、核实际规范路径/文件身份/inode及唯一合法执行者、真实旧进程退出和旧出口永久封闭、数据/安装/存储与兼容/约束、实际原业务可解释性。未持有可信终生FileLock的进程只能安全诊断/只读，不以代理转交发撤，不解密或写业务/文件；持锁本身不解除灾后、不授真实读写或发送。锁操作及文件/备份核验在共同短门之外，原唯一持有对象不运行中主动释放/替换、不删锁inode，不因心跳/超时接管。
2. 实际恢复/损坏/安全变化一经发现即依原真实共同门及安全基础拒新交接，原已有H保可能责任；相关保护不可可靠保存时仍不开放真实写，不等待数据库、HTTP/SSE、页面或本人确认才生效。按原共同顺序可靠登记实际原因、真实范围及修订/必要证据与影响（使用原保护及原操作记录），与实际守卫连续保护衔接；此为原启动/安全触发的内部职责，不是普通GET或前端创建/关闭保护命令。原已可靠原因与新证据/新原因不合并抹除：同真实原因的有证后继保原ref及准确修订，新的真实恢复/故障事件按原真实关联固定新的原因身份；身份/旧原回执可用性未证时保真实未知，不以新UUID逃避旧责任。
3. 原TR-05新接纳、TR-08原Claim/Permit/H及TR-09唯一实际适配器均在各自真实边界合取本次实际有效的客观禁写、启动连续性、终生OS排他、实际保护头/发布及原全部独立条件。真实受影响新交易请求/取消不得从旧可用头获得新执行资格；实际H前仍按原统一短门和时钟核有效保护，无旁路。灾后有效或实际保护/发布/安全基础未知时，相关发/撤均0（含自动、人工卖、单撤、R05接管及PF-32安全撤核），也不得从旧固定请求/旧Claim或已准备材料生成Permit或新调用。安全收紧先于H则后者拒，H已在先保原可能已发与实际晚事实，不能倒推未发或尝试撤回。解除操作本身0 Claim/Permit/H、0真实发撤，不直接构造具体动作授权。
4. 合法安全只读、真实已存事实接收/经济处理及原证据恢复独立按原身份/能力/真实保护及有界资源办理。原未存真实响应、实际已发生事实、未知发送、旧取消或可能有后继费用，仍沿原AC-01/TR-03/04/PF-03/04及TR-12；禁止为了恢复禁写而补签、自动试单试撤、任意查询全史、自动清仓/划转或清除原未知。普通重启或原解除成功均不创建旧恢复执行者、不重领旧Claim或复活旧候选。

<a id="disaster-continuity-proof"></a>

### 2. B01方案A：保守证据闭包与不可复用身份

原受控维护备份须实际后端可靠终止、全部相关文件/写路径封闭、匹配PG版本的事务一致DB及对应秘密master/密文、安装/存储及全部实际正式文件/manifest/必要引用、公共归属/来源/原活动与遗留责任、防重与安全隔离证据；清单真实版本、摘要、缺损。恢复期间保原现场、真实恢复来源/边界、实际介质/文件及原执行者闭合证据，不在本功能执行备份导入/恢复/修库、不auto clean/repair、删库或覆盖唯一旧备份。原系统受控恢复/技术核验独立于本人解除，实际依赖证据只能经真实既有合法维护、来源获取及各owner原事实链提供；浏览器不能提交任意路径、数据库文件、主密钥、任意新账户或“已验证”布尔绕过。

本次维护恢复须由实际受控启动/恢复上下文及可靠可核证据识别（真实原备份/恢复范围、身份、实际旧路径、确知或可能丢失区间），不能依赖恢复库中旧状态自证未发生回退。旧数据库的一条已解除记录、与旧manifest相同的摘要、最新时间戳、同installationId/storeId、旧日志或操作人仅声明“这是最新库”，均不是完整连续性证据。B01方案A不新增数据库回退域之外的独立安全账本、外部计数锚或防回退平台，不承诺自动识别任意未被观察的静默回滚，不以本限制降低N1/N2/N3。对已知/疑似回退或实际连续性不证的范围，维持客观禁写；若原受控维护及现有可核证据始终不足，可以长期不能解除，不能转入强制接受或重置路径。若后续需要独立防回退机制，须另行Human A/B选择。

| 必要证据族 | 本次必须核真实原值/范围（不能只看结余） |
| --- | --- |
| 数据基础及实际缺失区间 | 安装/数据/存储的真实对应、实际PG/schema/迁移checksum及必要约束、可信备份及相关文件真实完整性、已实际恢复的可信前锚与真实缺失/可能覆盖范围、原事实可解释性。已恢复某快照不证其后没有业务；原身份、区间起止或完整成员不证保持缺口，不能把恢复时刻当业务起点或重新初始化。 |
| 原真实不可复用身份 | 准确稳定账户/environment/symbol及原request/clientOrderId/intent、原cancelOperationId/实际单张目标、原DispatchKey/Claim、实际发送知识与原H可能责任、原订单/Fill/fee原复合身份、原操作及必要防重/迟到映射；须证明备份及缺失区间的实际完整原身份/非复用边界、旧执行路径不可再用、所有可能的实际交接/原结果有真实可核保护。仅当前库无Claim、查无订单/客户端ID或交易所活动订单为空不能证明旧键未使用/旧路径已封。不能用新UUID、进程session、随机前缀、Key切换或重新编号消除历史缺证；不得为恢复重新生成Permit或重领旧Claim。 |
| 来源及原责任恢复 | 真实稳定账户/合法当前权限/秘密技术证据、实际完整必要R/C/G、真实同逻辑边界/有证事件桥、外部事件及真实本地原请求/原责任闭包、原待交/影响、可靠归属；原T-PAGE/MERGE/ECON/ACK及原T-ACCEPT/CLAIM/未知分别可核。已证新观察不自动证明原丢失的内部本人授权/已发生本地操作、未H请求/Claim或已应用分量；必要原值缺证保禁写。 |
| 原P经济及公共/活动/遗留 | 原实际USDT/相关base/公共BNB、归属/源认领与资金授权、真实占用/已消费、已应用分量及原前序/后继、真实必要风险/NAV/容量及可靠影响，E05原固定保留及真实后继，不以新余额或重新认领重建。实际必要原经济链与A/T证明同范围可靠对齐；旧冻结摘要不是当前经济。 |
| 原S路径及状态 | 准确真实P活动资格/实际旧scope、原控制/执行/应用/计划及可信状态、旧正式轮/候选/触发/实际可能迟到写路径及终止证据、原逐运行本人恢复门。原旧执行路径永久不可再推进，原有效已发生责任照保，不补漏轮、重做H或清全部freezeReasons。S不替代T证明真实H或P经济。 |
| 当前出口及真实安全 | 实际旧JVM/传输和所有可能进入H的原执行路径永久封闭、当前唯一真实OS排他及真实共同门/适配器无隐藏重送、实际安全基础与保护发布持续可证，实际B-01～05/N1/N2/N3/SEC及真实启用所需工程证据依原DEVELOPMENT核验，不把DOCS_ONLY或参考断言当运行证据。未持锁、实际路径身份/排他不明或仅有旧锁文件/旧心跳不足。实际旧H后可能远端受理的原责任仍需原证据，不将旧JVM退出当远端无效果。 |

有证当前存续订单/GTC及未完成遗留待办，可在准确真实原身份、必要已应用及原剩余责任、实际占用/保护及必要来源/经济闭包均可证时保留；不要求所有订单终态、资产清零、所有E05已完成或所有历史轮成功。未证原身份/可能H/原资金或影响不能当正常已知存续。独立已证无关的旧成绩/历史费等值缺证不机械扩大当前依赖；实际本原因所需原不可复用身份、完整成员/缺失区间、来源、原经济、安全及旧路径有任何未证，则不得确认解除。唯一可证新事实沿原AC-07/TR-35/PF-50，多个真实合法归属候选须原E03本人确认；不以本确认代替其确认或释放。

### 3. 候选HTTP及准确本人目标

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| GET /api/trading/disaster-protection | view=SUMMARY/CAUSES/CAUSE/EVIDENCE（默认SUMMARY）；真实installationRef/dataRef由当前合法安装解析，必要accountRef仅展示筛选；CAUSE/EVIDENCE要求准确原protectionRef/revision；cursor?/limit?仅CAUSES/EVIDENCE | DisasterProtectionView或Page<ProtectionPart/EvidencePart>；实际当前客观禁写及原可读历史/证据，保真实未知与独立原因 |
| POST /api/trading/disaster-protection/release-preview | DisasterReleaseTarget（恰一实际保护原因） | DisasterReleasePreview（只读、无新工作） |
| POST /api/trading/disaster-protection/release | DisasterReleaseConfirm | OperationView + DisasterReleaseReceipt（准确原结果及实际发布知识） |
| GET /api/trading/disaster-protection/operations/{operationId} | 原kind=DISASTER_RELEASE（固定原域）、准确原protectionRef/revision、原installationRef/dataRef及原实际范围/accountRef（适用） | 原OperationView + 原非秘密Receipt、独立当前保护及原可用性 |

沿[AC-12](../account/SECURITY.md#ac-12)、[AC-17/18](../account/SOURCE.md#public-reconciliation-http)及SYSTEM公共非运行共同HTTP，精确Host、合法同源Origin、有效session及真实本人/原安装与实际目标权限；GET/HEAD正常同源可无Origin、跨源/null拒，所有POST含只读预览须存在且精确Origin、JSON/CSRF及实际原授权，确认须本人明确选择。不以浏览器会话替后端真实进程身份；竞争/只读诊断进程不接受写命令。模拟在解析真实账户/秘密/文件前拒绝该REAL独立操作。公共原OperationView以实际非运行target定位（operationId/status/data/reasons/revision/resultKnown），symbol/scope不适用时省略，不虚构公共run；实际相关原scope列表/证据不表示本命令是运行操作。

| DTO | 必须实际语义 |
| --- | --- |
| DisasterReleaseTarget | 后端真实protectionRef/revision，原installationRef/dataRef（非秘密opaque原身份）、实际原恢复关联及作用范围（实际稳定accountRef/environment及必要原scope仅有证才给）。服务器固定原真实原因范围，不接收客户端任意缩小名单、排除未清责任、填入目标状态/权限、任意文件路径/证据布尔、批量全部解除。无可靠原因身份/范围或实际记录不可读，只有安全诊断，不生成可确认目标。 |
| DisasterProtectionView / ProtectionPart | 实际原保护原因、修订、原触发/记录及当前可用性，真实启动/出口守卫、实际OS排他、身份/数据/安全基础及真实有效禁写的可证范围和UNKNOWN；独立A/T/P/S实际限制或其安全引用、已证解除原结果及当前是否有新原因分开。可读旧解除不意味着当前安全；实际原因列表无行但启动证据/范围不明仍显示保护有效或未证，不能填无禁写。 |
| DisasterReleasePreview | 准确目标及现状、真实RecoveryEvidence必要分量（原证据/可核引用、修订、范围、已证/缺证及真正时效）、原完整必要成员与实际作用范围、实际confirmable及Reason、将解除的唯一准确灾后原因、实际仍保独立限制/真实旧责任（包括正常仍有效订单、未清待办等）及预期效果、原本人确认摘要/previewBasis/期限。真实必要证据缺失、当前守卫不能证或不是可解除准确灾后原因时不提供可确认依据；不承诺新单/撤单立即合法。 |
| DisasterReleaseConfirm | 唯一原operationId、准确原目标/预期保护修订、原previewBasis、完整规范非秘密确认内容或可核原确认引用、本人明确选择准确原因及实际影响/保持项。原同键同内容优先查真实原结果，异内容冲突；不得传force、接受全部未知、reset、clearAll、resume或指定新Key/余额/经济目标。 |
| DisasterReleaseReceipt | 见第1节。原解除决定的可靠DB效果、真实有效发布/当前守卫知识与后续实际限制分开。APPLIED仅该原原因可靠提交并实际保护发布成立；NO_CHANGE仅有证同一准确已解决原因且本次无需新效果（不清新原因，不作为新的开放动作），PENDING/RESULT_UNKNOWN准确表达未定。REJECTED仅有证未生效/明确拒绝；可靠原结果与当前状态及详情可用性分开。 |

HTTP采用SYSTEM 200/202/400/401/403/404/409/422/429/503及真实5xx未知：无可证原身份/真实权限拒泄露；已存原部分缺证正常读如实表达；实际前提不成立422，真实实质目标/内容/修订冲突409，原提交/发布待核202/resultKnown=false。404只表示有权范围内当前查找结果，不能证明原未解除、无责任、数据连续或可另键提交。原有界本人结果观察与普通GET独立；耗尽保原键，不因重启/重挂/会话恢复重提或重开观察预算。

普通GET/HEAD/SSE和预览严格只读已有真实非秘密事实，不现场扫描/读备份文件、解密、试签、外部取证、登记work/attempt、修复/核清发布、归并/应用、交易、清理、创建或解除保护；不返回密钥、完整签名URL、锁对象/真实文件路径或可重建材料。无备份上传/恢复/诊断写服务、全局按钮或账户任意编辑。Cache-Control:no-store沿原安全入口；实际错误/日志/会话/前端字段边界待验。必要缺证下一合法入口指向原维护安全步骤、AC-14、AC-17～19、TR-24/25、TR-35/PF-50及各owner原合法责任处理，不自动调用。

### 4. 非秘密预览及实际准备

1. T从原真实启动/保护及实际安全证据识别准确原原因、真实安装/数据/恢复身份及本次实际完整必要范围；可安全读取的诊断在真实未知时仍显示原因和证据缺口，不能用旧库自报“无原因”或历史成功冒称当前出口可用。仅真实合法已有保护及可核范围可尝试预览，不为预览建立原operation/work/attempt或可执行新作用域。缺证提示原独立合法取证/维护；预览/确认都不执行外部读取、现场文件修复或解密。
2. 在同一实际短read-only REPEATABLE READ（首查询前确定真实隔离、各owner同库同事务传播）内，T固定自有灾后原因及真实原请求/Claim/H、取消/实际订单/Fill/fee/待交/回执、原不可复用及安全保留、实际E05责任与相关原生命周期/控制关系、实际完整必要成员及未存/旧路径证据。调用AC-20原readReconciliationResult(DISASTER_RELEASE_PREPARE)、P原readAccountReconciliationBasis固定灾后用途及实际readRealCycleBasis、S新增readRealRecoveryClosure按实际必要真实scope读取真实原资格、完整必要经济、身份/来源/核清、旧控制/计划/执行路径及原保护。A/P/S按各自权威提供内容或真实可核引用，T不读其私表。S只核真实存在/必要历史scope，P真实无活动成员有证则不调用S虚拟对象；共享基础影响不能缩小时必须覆盖全部可能相关真实范围。各owner的实际本地截面一致不证明外部同逻辑边界、非DB未存响应、实际OS/文件或真实回退连续性；这些另核原权威已形成的真实可核证据，不能用本地时间相等冒称跨系统原子。
3. 按实际必要原对象稳定键批量读取，候选每批100责任键/128对象键仅原内部资源初值，完整必要集合或可靠等价完整性证明必须同一RR；资源不足返回准确UNKNOWN/范围，不跨多个RR或多页拼全集、不持数据库视图跨用户、网络或文件等待。门外固定实际完整内容、真实证据引用及依赖/原资源集合、原保护范围、原必要安全及证据时效/同边界判断；只做纯判断/必要已存事实的准确影响说明，不计算第二经济目标、不触发比较或真实取证。原A/T/P/S实际必要权威不证则confirmable=false。独立已证正常未结束订单及已知固定遗留保护可保留，独立无关旧成绩缺证不强制补齐；实际关键基础/范围无法缩小则整实际共享原因保持。
4. 预览使用SYSTEM既有有界临时引用或等价完整可验证摘要，绑定实际有效session、原protectionRef/revision/恢复关联/准确目标及范围、本人实际影响及保持项、真实必要证据/成员/修订及其有效条件、原确认期限；不能只存hash代原实际内容、持锁跨用户或保存持久草稿。真实必要证据时效不因预览、GET、确认或解除而延长。原AC-03/07时效（余额/锁定<5s、权限60s、费率/filters5min按实际适用）自原requestStart/真实epoch及最坏不确定度核，过去业务事件证据按原用途。预览自身可能到期，不保证一定能在用户响应期间继续确认；独立合法原新证据已经取得时，只在真实可证与原确认的实际必要范围/内容/条件完全兼容、且原确认仍适用时采用实际新的当前证据，须记录实际关联及版本，不把刷新当旧证据延长。涉及原具体证据、保护/成员或影响实质变化/原确认到期，重预览及本人确认，不悄悄替换所确认原因。

<a id="disaster-release-transaction"></a>

### 5. 本人确认及真实同库新RC

实际确认先以真实原合法目标及原operationId核原原始规范非秘密内容/可靠原确认引用和实际可靠原回执，原同键同完整内容已可靠成立优先返回真实历史原结果（即使后续原因变化/旧预览过期/明细合法不可读）；原当前安装/数据连续性及该回执自身来源/原身份仍必须可证，旧恢复库中的成功记录不作为当前安全或未证历史实际效果证明。仅相同目标/hash、同一客户端键或原详情缺失不足以证内容相同；异内容409，等价/原结果未证保持真实未知或缺证，可独立只读原结果，不重新开新operation。新合法确认才重新读取真实必要准备及原实际预览内容、真正当前性和完整资源集合；不通过确认隐式调用AC-05、AC-08文件认证、实际核清/恢复写或交易材料。实际缺证按原已授权独立路径完成后重新准备/确认。

| 实际全序 | 真实最终核验及效果 |
| --- | --- |
| REAL_WRITE_INTERLOCK→原operation排他 | 当前唯一合法真实进程/终生OS排他、实际守卫及原恢复/安全基础连续性；固定原本人operation和完整规范内容、实际真实protectionRef/revision/当前保护原因及实际范围、原结果知识。真实锁/文件/维护及外部证据已门外由原合法边界形成；短门内核已发布真实可信头及实际持续保护，不取网络/文件锁/解密/等用户。原保护先在，所有受影响H仍拒；核原操作不把准备转成正常执行调用。 |
| 必要P/S scope/control | 根据门外实际必要成员，以[原P早序](../portfolio/LIFECYCLE.md#disaster-cycle-check)lockRealCycleScope(DISASTER_RELEASE_CHECK)及[原S早序](../strategy/CONTROL.md#real-recovery-closure)lockRealLifecycleControl(DISASTER_RELEASE_CHECK)取得真实资格/控制/旧执行路径保护。同一真实稳定键P实际资格先于对应S控制，跨键按原同层稳定全序及实际原锁约束；空集合/必要空闲稳定键真实证明、不造scope/结束操作。原S逐运行恢复门/固定计划及旧路径有证保持，不写S/P生命周期、恢复门或方向。 |
| Account | 原lockComparisonForPublish(DISASTER_RELEASE_CHECK)，核真实原账户/存储/凭据与必要权限、真实来源/缺失区间、原覆盖/影响/核清及当前性，全部所需A资源在此位置保护；A只返回本事务自身证据，不调用publishComparison、resolveAttribution、releaseMixing或绑定切换。 |
| Trading | 真实当前灾后ref/revision及实际原恢复关联、原N1旧出口/实际调用与原不可复用边界、真实原请求/取消/Claim/H及实际原订单/费用/未存及原交付、全部必要真实责任和旧路径封闭、原E05及源关联、实际保护及当前头；同一真实新RC锁核原实际必要对象/完整成员。旧路径关闭不推外部未成。 |
| Portfolio资本→必要末端 | 原verifyAccountReconciliationBasis本次DISASTER_RELEASE_CHECK，实际P自有公共/活动经济、原来源/资金授权/同一原占用/实际经济应用及消费/影响、原完整成员和实际前序、必要风险/容量等；实际末端按原稳定资源全序保护。所有必要前序/末端实际保护须真实取得、能证明相关成员插入/删除/旧路径及发布竞争；缺集合或需要后序反取前序时退出重准备，不伪造已锁凭证、不在短门重算/分页。 |
| 可靠解除决定及实际发布 | 全部本原因所需A/T/P/S及实际技术证据、真实边界/当前性、身份连续性/不可复用、原保护/范围、原本人确认可靠成立，才在同一外层新RC写原T准确灾后原因的解除决定、原保护/影响头及原规范操作回执/真实已核分量和证据引用。不得写A/P/S事实、解除其独立原因或伪造其它owner已清；不改变原资金/授权、模式/方向/生命周期、S恢复门、固定S/H/NAV或原责任。真实外层COMMIT及实际守卫发布有证才报APPLIED。 |

该事务须保持全部必要真实保护直到可靠外层COMMIT及实际新头发布；RC多语句不自动同一快照，必须证明原相关写者及成员变化受实际共同门/原资源及真实约束连续保护。新相关来源/未存/责任/旧路径不证、必要证据到期或实质影响/原确认内容变化即退出不解除；不能靠锁名称、框架注解、已读行revision、最大号或caller true。真实相关共享安全基础不能缩小则不得只解除当前symbol；有证无关独立原因保持其原范围。

### 6. 可靠发布、未知及后续真实许可

1. 提交与生效知识分开：同一原事务可靠保存准确解除决定、真实保护头及原回执；实际守卫仍默认拒，直到持同一原共同保护确认外层COMMIT可靠、实际原保护头确已同步且所有实际必要条件在该有效边界成立。原持久决定/内层返回/HTTP成功不是实际发布证明，不要求把DB与OS/外部传输做虚构原子事务；真实发布是原守卫对已提交权威头的可证同步，不建立第二许可记录/服务。不得先开放出口再补DB/回执，不能以异步消息或SSE到达作为唯一发布证明。实际发布未知、失败或有效时效已不证先保实际禁写/相关依赖限制；可以显示已知DB决定与未证有效解除分量，不能仅由旧决定输出APPLIED。实际已可靠同步解除准确原因仍可能因其它原原因/新事实保持发撤禁止。
2. COMMIT/回执/发布未知依SYSTEM同原operation及实际受影响资源排他、等待旧事务/执行者结局、封闭旧迟到写/发布路径，新RC核原完整决定/原原因修订/原回执及实际保护。可靠原已成且实际发布可证返回原历史结果；未证不得用普通查无、单一行、旧内存或后继相似原因判成败。若仅已证可靠决定而发布未定，保持禁写；仅原合法同键恢复/确认路径在真实旧执行者已封闭、原授权及准确原因/范围仍适用、当前必要证据与保护重新可靠核准时，才可续核该原决定的实际守卫同步，不重复写解除/不调用交易或新授权。若真实上下文/原因或原确认实质条件变化，旧决定不能开放新环境，保原已知/未知分量，须针对实际当前原因独立预览确认；不得盲换键绕原未知。普通GET/HEAD/SSE/预览不执行上述恢复排他、同步发布或写。原可靠决定/实际发布证据若合法详情清理后仅部分可证，如实返回可证原结果分量，不能重建历史或冒称原执行成功。
3. 之后普通重启仍从实际启动守卫、唯一真实排他和真实安全/数据连续性检查开始。原确证连续的普通重启且无新灾后原因可以沿既有普通恢复，不强制每次重启新灾后审批；不能只凭旧库原解除记录绕过本次实际恢复/连续性核证。恢复旧备份、原未知、再次故障或新保护后继时按实际当前原因重新保护，旧解除回执绝不清新原因或新修订。实际保护变化与发送H按原共同门/实际发布先后裁决；本次解除不是持久Permit、签名材料或可缓存资格。
4. 仅解除准确已确认灾后原因。原账户隔离/凭据/权限、AC-10混用、PF-19风险、原未清责任、真实生命周期/资格及ST-21/22逐运行本人恢复、所有实际动作的原控制/行情/费用/容量/资金/事实及安全保护分别核实；不修改其它原因、主模式/方向、原固定S、H/NAV/高点、原候选/计划或原资金。本人恢复不得反向清灾后保护，解除也不等于ST-22/START或自动运行。若原自动恢复门仍在，合法人工及准确单撤仅各自完整独立条件且无其它客观禁写时按原合同办理；原灾后解除本身新发/撤0。真实后续新动作仍经原实际合法新调用、T-ACCEPT、唯一DispatchClaim及不可重建Permit、最终实际H；不自动发送旧已接纳无Claim请求、重领旧Claim、补发/补签、重挂或复活旧候选，不恢复STOP/ONLY_NEW或E05旧出口。
5. 本次仅可靠处理原保护及本人确认，正常仍有效原订单/遗留保原责任、实际经济及冻结摘要；E05固定保留ADJUST/COMPLETE、安全清理、原经济修正等保持独立。原已证事实可合法迟到，真新影响按原范围可靠保护；不能为了显示解除成功拒收真实晚事实，不能令旧执行者迟到覆盖当前头/资格。原故障原因需保完整实际证据及真实必要安全引用，原安全清理规则未证不能删除防重/不可复用信息；不建设永久灾后全量副本或日志平台。

### 7. 实际状态/原结果读取与资源

状态读取实际合法原安装/数据及准确原因范围，使用真实短read-only RR或有证等价读取T自有原记录/实际守卫及已存非秘密证据引用。实际非DB守卫、真实保护发布、A/P/S和技术基础的独立可知边界/真实头分别表达；不可读或旧数据可信性未证时保实际UNKNOWN/禁写，不将过期结果或空列表解释为无保护。SUMMARY只返回实际必要有界摘要；CAUSES按真实保护稳定ref升序，EVIDENCE按原证据族、实际原引用/修订及稳定子身份升序，CAUSE/EVIDENCE固定实际保护ref/revision及真实原范围，旧详情不可用不转最新。cursor绑定实际合法安装/数据/账户范围、view/part、原引用/修订及稳定最后键，默认/上限100；动态keyset真实单页，资源不足缩页及Reason，不以截断页证明完整证据。原实际共享安全未知不能靠展示accountRef筛选隐藏公共禁写。

页面复用原AC-12、AC-18/19、PF-46～50、TR-28～35及ST-18原查询，仅在实际需要时读取真实相关证据；各owner独立asOf/头及真实依赖不拼为全局原子或授权，不另建状态聚合服务。普通5秒、每实际资源一GET在途、自动/手动/SSE补读/重挂共享预算及退避，隐藏详情按需；慢页/读取失败保最后可信内容与真实读取时点并显示实际当前未核，不因HTTP200/成功GET解除限制，不逐责任轮询、不重开本人结果观察。SSE仅变化提示，实际目录J10-6，本批无新增SSE。

原结果GET按实际原operation域、真实原保护/修订及原installation/data/实际范围、原本人权限和可信原身份核查，原结果与实际当前保护独立；即使后来同账户Key/绑定或原因变化、旧详情依法不可读，真实有权已证回执可读。不能以当前Key、当前symbol或最新原因替代原准确目标；旧库可信性未证的回执如实标原结果证据未核。GET不调用原未知恢复排他、不核实文件/旧执行路径、不重提本人确认。原只读权限不足/诊断状态不能取得实际业务锁或秘密。真实源/数据库/文件、OS排他及实际恢复连续性、真实A/T/P/S同库事务和实际发布、原引用与安全清理/性能全部D类。

### 8. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| TR-36-T01 · V-05/18/19 X-03/31 | 已知旧备份恢复，DB仍有旧成功解除/ACTIVE | 先客观禁写；旧记录不自证连续性，发撤0。 |
| TR-36-T02 · V-05/19 X-03/27 | 启动实际数据/兼容/原原因记录不可读或DB不可写 | 真实守卫先拒，不能等可靠记录或UI后才禁。 |
| TR-36-T03 · V-05/18 X-03/31 | 双JVM/不同路径别名/锁inode替换/心跳消失 | 仅实际可信唯一终生锁及真实旧路径封闭可核；竞争进程无真实写/秘密操作。 |
| TR-36-T04 · V-05/18/19 X-03/27 | 实际FileLock可取得但旧JVM/真实传输路径未证结束 | 不开放出口，不按API/超时夺锁或替换inode。 |
| TR-36-T05 · V-18/19 X-08/31 | 普通重启连续性可证，与已知/疑似旧库或连续性未证对照 | 前者原普通恢复，后者保持灾后保护；不承诺任意静默回滚识别。 |
| TR-36-T06 · V-18/19 X-08/31 | 备份清单/摘要匹配但关联文件、原历史或实际恢复边界缺证 | 不把旧manifest或库自报当完整连续性，不新增独立防回退账本。 |
| TR-36-T07 · V-05/08/19 X-03/27 | T0备份、T1原request/Claim/H或取消、T2恢复，当前余额相等/空活动单 | 缺失区间与原不可复用及可能责任待证；不凭余额/查无解除。 |
| TR-36-T08 · V-05/18/19 X-03/27 | 旧clientOrderId/Claim原防重证据不完整，拟换新UUID/Key/进程号 | 不认安全非复用或新发送机会，保持禁写。 |
| TR-36-T09 · V-05/08 X-03/27 | 旧执行路径实际封闭但H已可能发生/响应未知 | 保原远端可能责任，不倒推未发或重领。 |
| TR-36-T10 · V-05/08 X-03/27 | 客观禁写先生效与原H/取消竞争；H先情形 | 前者相关发撤0，后者真实原责任及事实保留，不重送。 |
| TR-36-T11 · V-05/09/18 X-03/18 | 人工卖、单撤、R05、PF-32且灾后禁写 | 全部真实发撤0，安全目的不绕保护。 |
| TR-36-T12 · V-08/18/20 X-25/31 | AC-12/14成功或旧Key晚响应，当前身份/权限未证 | 技术/原事实独立，不自动解除或刷新资格。 |
| TR-36-T13 · V-08/20 X-25/27 | 缺失源区间及全部R/C/G未证、历史核清/余额相等 | 本原因必要真实证据未齐不确认。 |
| TR-36-T14 · V-08/11/17 X-25/28 | 原公共BNB、来源认领、已应用fee及缺失区间授权 | 不重建初始基线、资金或经济根；缺证继续保护。 |
| TR-36-T15 · V-08/17 X-25/27 | 现有正常GTC/遗留固定保留，实际身份及必要保护完整 | 可保实际有证存续责任，不强制清仓/删全部遗留。 |
| TR-36-T16 · V-08/17 X-25/27 | 未知H/未解原应用影响本原因必要闭包，拟当正常存续 | 不冒称已解释/已核清或释放原占用。 |
| TR-36-T17 · V-08/17 X-08/27 | 仅冻结旧成绩/有证无关费等值缺失 | 不机械追补，当前实际必要证据和冻结保持。 |
| TR-36-T18 · V-08/11 X-25/28 | 真实P已应用确证但运输ACK在途；旧ACK对应新修订 | 真实同依赖闭包可证不一概阻断；旧ACK不清新pending。 |
| TR-36-T19 · V-08/20 X-25/27 | 共享安装/真实身份影响不能缩小、当前单symbol可读 | 全部可能受影响REAL禁写，不按窗口缩小。 |
| TR-36-T20 · V-18/19 X-08/31 | 无稳定账户或实际原因身份不可读，GET无原因行 | 显示实际守卫/未知及诊断，0可确认目标，不造accountRef/run。 |
| TR-36-T21 · V-08/19 X-25/27 | 实际公共账户无活动run且原完整范围有证 | 不造scope；保原全部公共/历史必要责任。 |
| TR-36-T22 · V-08/19 X-25/27 | 当前待START/ENDING/未知资格、必要旧scope及空活动列表 | 真实P成员及原资格边界核，不能假空/结束。 |
| TR-36-T23 · V-09/18/19 X-05/18 | S旧运行恢复/未完轮/旧候选及执行代次缺证 | 真实S旧路径及必要原状态不证不解除，不补轮或假结束。 |
| TR-36-T24 · V-09/17/19 X-08/18 | 旧已可靠ENDED/合法清理且必要原封闭/防重证据仍有 | 只核真实旧证据，不恢复旧runtime/H/候选。 |
| TR-36-T25 · V-18/19 X-18/22 | 合法预览、无新operation/work/attempt、本人尚未确认 | 只读实际已存非秘密证据，0取证/写/恢复/交易。 |
| TR-36-T26 · V-18/19 X-25/31 | 错Host/Origin/session/CSRF/原原因/账户或模拟 | 拒错域、不泄露、不解密或产生真实工作。 |
| TR-36-T27 · V-08/19 X-22/27 | A/T/P/S同RR与独立缓存/跨页截面，实际集合超资源 | 真实短RR/完整范围可证；缺证保持，不拼页。 |
| TR-36-T28 · V-08/19 X-25/27 | 确认前实际成员/原原因/必要证据实质变化或期限到期 | 重准备/重预览及确认，不用旧摘要覆盖新原因。 |
| TR-36-T29 · V-05/08/19 X-03/27 | 实际P/S早序未持、A/T/P末端集合变、真实事务传播未证 | 退出UNKNOWN，不倒锁/伪造CREATE/END/比较或锁凭证。 |
| TR-36-T30 · V-05/08/19 X-03/27 | 全部必要证据实际成立且本人准确确认 | 同一真实新RC可靠解除该原原因并同步原保护头，无他owner写。 |
| TR-36-T31 · V-05/08/19 X-03/27 | 任一实际必要锁核/写失败、外层COMMIT未知 | 保禁写与原完整操作，未证不报APPLIED。 |
| TR-36-T32 · V-05/18/19 X-03/27 | 解除DB决定可靠但实际保护发布失败/未知 | 实际守卫拒；原决定与发布独立，不凭库记录开放。 |
| TR-36-T33 · V-05/18/19 X-03/27 | 原发布未知后旧执行者未封/当前依赖不证或真实新原因 | 不盲重提/自动同步；原合法同键核查，新原因独立确认。 |
| TR-36-T34 · V-05/18 X-03/25 | 同键同内容原可靠结果、过期旧预览与异内容/等价缺证 | 有权可信原结果优先；异/缺证不猜等价，不重写。 |
| TR-36-T35 · V-05/18/19 X-03/27 | 原已解除后新灾后原因/修订、旧库再恢复 | 旧回执/旧头不清新原因；实际新安全保护先行。 |
| TR-36-T36 · V-09/18/19 X-05/18 | ST-22、风险恢复、AC-10解除或普通核清试图代灾后解除 | 原独立保护保持，未获准确灾后确认仍禁发撤。 |
| TR-36-T37 · V-09/11/18 X-05/18 | 灾后准确原因解除，原混用/风险/逐运行恢复门/方向仍受限 | 不清他原因或模式/方向/计划/H/NAV/原生命周期，实际解除本身发撤0。 |
| TR-36-T38 · V-05/09 X-03/18 | 解除后旧Candidate/旧已接纳无Claim或已有Claim | 旧调用不复活、不重领/补发/重建Permit；真正新动作独立原N1。 |
| TR-36-T39 · V-08/17 X-25/27 | 实际合法晚事实、E03修正或遗留新后继在解除之后 | 仍按原真实身份/根/差额及实际新影响；不改冻结、不自动释放/删待办。 |
| TR-36-T40 · V-18/19 X-18/22 | GET/HEAD/SSE、原结果404/读取失败、隐藏详情/重挂 | 只读实际范围及独立知识，原共享预算，不恢复/写/重试/补证。 |


<a id="j10-5-closure"></a>

## J10-5联合承接与开放责任

| 原前置责任 | 实际落点 |
| --- | --- |
| J10-5-PRE-N01 | TR-36真实原因/修订/触发、实际启动守卫及唯一出口客观禁写。 |
| J10-5-PRE-N02及B01方案A（HUMAN_CONFIRMED） | 原受控维护、可信连续性及缺失区间、原非复用证据，不能证明则禁写；不新增独立防回退账本或承诺任意静默回退识别。 |
| J10-5-PRE-N03 | TR-08真实OS排他、原共同门、实际旧路径封闭及独立H原责任。 |
| J10-5-PRE-N04 | AC-20实际身份/权限/秘密/来源及真实R/C/G/缺失边界，原工作及预算。 |
| J10-5-PRE-N05 | P原公共截面及全部必要经济、真实占用/原已应用/源资格、原T及E05责任，保真实存续保护。 |
| J10-5-PRE-N06 | P/S实际早序及新增S窄只读、A/T/P/S原同库RR及新RC真实全序，保持原独立恢复门。 |
| J10-5-PRE-N07 | 本人独立准确解除、原决定及实际保护发布、真实未知、旧回执与新原因。 |
| J10-5-PRE-N08 | 普通读无副作用、原独立保护、全部104功能2063验收及P01/P02保持；后续J10-6/P04/P05。 |

- J10-5-N01：B01方案A实际受控维护/可信备份与安装/数据/存储/Schema安全、真实连续性及缺失区间、原不可复用身份、真实终生OS排他/旧执行者及实际传输/文件路径永久封闭、守卫先禁及真实发布，须真实Java/PG/OS/文件及故障验证。无独立防回退账本，不能证明必要边界则保持客观禁写，不承诺检测任意静默回退。SECRET_STORAGE_UNVERIFIED、B-04、N1、SEC及原备份责任保持。
- J10-5-N02：真实账户权限/来源能力与R/C/G/必要外部逻辑边界、真实原work/计量及旧路径、实际T/P原责任/不可复用、原经济根/来源/应用/真实存续占用、E05及P/S成员/原恢复门/旧执行封闭，A/T/P/S真实RR/new RC传播、完整成员/实际保护及本人确认/COMMIT未知、实际原因发布与新H先后，均待真实源/Java/PG/并发故障证明。ACCOUNT_UNVERIFIED / CONTRACT_OPEN、B-02、N2/N3、J06-5-N02及E05-N04保持。
- J10-5-N03：非秘密原保护及本人结果/真实当前性、有界精确查询及安全/资源/前端预算、真实启动守卫知识及维护/原解除结果可用性、J10-6页面/SSE/联合收口、P02定向差量正式迁移、P04/P05及独立审核待验。原ST-21/22、AC-10、PF-19、真实具体动作许可独立，所有工程NOT_EXECUTED。

保全部J10-PRE-N01～08、J10-1～4全部已认可NOTE及J10-5-PRE-N01～08、J01～J09全部NOTE、J09-4 A-01、R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景/539验收、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、targetCapacity实际表示/历史兼容及全部原工程开放责任。J10-5-B01方案A已独立Human确认，不新增R11。未获明确授权不启动J10-6、Codex、正式迁移、P04/P05、代码或真实账户操作，不操作演示分支。
