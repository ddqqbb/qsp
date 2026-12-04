# Trading｜原请求、接纳及真实执行

> P03 J06-1 DOCS_ONLY；父基线 [296bdac2](https://github.com/ddqqbb/qsp/commit/296bdac21ef0915069b969e614610e76953937d2)。Human已认可J05整体及J05-3-N01～03、J06前置PASS_WITH_NOTES、J06-PRE-N01～08及五批路线；本批仅TR-05及Portfolio PF-38原接纳事务合同。非正式迁移、独立审核、工程通过或真实交易授权。

<a id="functions"></a>

## 功能目录

| 功能 | 实际入口 |
| --- | --- |
| [TR-05 原意图、原请求及T-ACCEPT](#tr-05) | Trading内部 acceptOriginalRequest / readAcceptanceOutcome（原接纳及原结果读取职责） |
| [PF-38 原接纳事务参与](../portfolio/CAPITAL.md#pf-38) | PortfolioOrderAcceptanceApi.reserveForAcceptance（同库原事务唯一参与；Portfolio主定义） |

无新增HTTP/SSE或Trading公开Java组；后续TR-06～12按授权逐批展开，不预造空接口/功能。原[FACTS TR-01～04](FACTS.md#tr-01)唯一事实、费用、归并与待交主定义，不改写。原[PortfolioDecisionInput PF-33～37](../portfolio/DECISION-INPUT.md#functions)一组五方法保持；本批仅在Portfolio增加原资金写入参与一组一方法，不是第六个经济输入方法。

依据：[SYSTEM](../../02-SYSTEM.md#coordination)、[DATABASE](../../03-DATABASE.md#trading-data)、[原N1固定V3](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)、[R03](../../05-PENDING.md#r03)、[R05](../../05-PENDING.md#r05)、[R09](../../05-PENDING.md#r09)、[R10](../../05-PENDING.md#r10)、[J04](../strategy/H-TRACKING.md#j04-a01)。V3单活动REAL改为R10每symbol独立活动周期，全程序真实出口和共同门仍唯一；STOP/ONLY_NEW专属撤单已取消，原安全撤核、本人单撤及R05接管独立。原N1四层防线保持，实际Claim/Permit/发送H由J06-3主定义，不在本批制造真实发送资格。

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

原Candidate实际内容按[ST-48/50](../../modules/strategy/EVALUATION.md#evaluation-api-contract)固定，不能从最新配置重新造同名候选。真实订单/Fill/fee后续沿TR-01～04归入原身份，外部人工事实无QSP关联时不虚造原intent；疑似QSP原请求未知不冒充外单。

**稳定原业务正文**用版本化规范无损序列化及payloadHash（辅助完整性核查），保存实际字段或可靠不可变引用；不靠hash单独证明身份或等价。原真实语义包含数量、价格、订单类型、有效期类型、实际STP条件、账户/环境/symbol及原授权关联；clientOrderId固定一次，满足实际来源约束及同账户环境终身不复用。候选实现以原request稳定身份的合法编码或有证不可复用原分配配合DB唯一性为基础，碰撞/格式未证则受限，不截短猜唯一。生成拟ID不代表已接纳；真实旧已提交或可能已发送身份不得换ID；旧周期删除仍需原不可复用和迟到辨认证据（E05/J09）。真实字段长度/字符集、DB唯一约束及历史安全释放仍待工程，不先写死未经验证的交易所限制。签名时间、短期凭据/传输材料不是可改变原业务正文或重领发送的理由；实际原签名/适配留J06-3/J08，秘密不保存到原请求、日志、回执或前端。

幂等分两层：同AcceptanceKey同原不可变来源/确认内容查原结果，不重新定价或预占；原来源内容冲突、已经固定的原请求被要求改量价/授权，拒CONFLICT，不覆盖。两个正常自动消费者在接纳前独立准备不同实际合法报价，不代表两个新原意图；原键排他下只允许第一个可靠原结果固定业务正文，另一路返回该原结果（若源不一致则冲突），不能把失败竞争的临时拟价当已经固定请求。本人明确确认的量价/选择是原来源内容，变化须按原预览/确认规则处理，不借同键改确认。接纳成功回执与后续发送/订单状态分开；原成功结果重读即使候选后来过期、订单已终结也不产生新许可。

<a id="acceptance-input"></a>

### 2. 实际输入输出与当前性

| AcceptanceInput逻辑字段 | 必要语义 |
| --- | --- |
| source / identity | 原AcceptanceKey及可靠原CandidateView或真实本人确认、准确scope/symbol/实际动作/业务时钟、原不可变内容与版本/原关联。自动路径不接受前端任填交易信号；本人实际预览确认留J06-4。 |
| preparedRequest | 门外准备的原合法kind、side、完整精确量价/网格/规则、拟稳定原请求身份及原授权/实际保护证明；真实合法报价/全量计算细节J06-2，不得传未证值作为合格准备。 |
| strategyBasis | 原固定配置、策略原可靠结果及实际时效/控制/执行/应用/绑定/状态，自动BUY原六机会复核的当前事实/原本笔映射；实际owner公开核查，不读取Strategy私表。人工不套自动门槛但独立客观保护及原锁/授权适用。 |
| economicBasis | PF-33/34所需实际经济及完整责任/资源、PF-35/36适用纯计算结果及原目标、原轮初本金、两层资金与容量/费用/原占用、PF-37准确DecisionDependency及已准备证据。 |
| accountMarketBasis | REAL实际Account身份/绑定/credential/来源/权限/fee/filters/实际影响，Market实际用途/时效/质量、原交易规则及反向单/STP；不在门内取网。具体公开来源及适配留J06-2/3/J08，缺证限制。模拟只固定自身合法条件，不传真实账户/密钥/BNB。 |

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
| Strategy | [StrategyEvaluationApi](../../modules/strategy/EVALUATION.md#evaluation-api-contract) readCandidate/readEligibleCandidates只读可靠候选；recheckStrategyBasis核原固定策略依据、recheckOpportunities核原BUY六机会实际当前结果；不重跑正式轮、补H或生成新信号，不增加候选消费写方法。 |
| Portfolio读取 | [PF-33](../portfolio/DECISION-INPUT.md#pf-33) ACTION_RECHECK准确原动作/完整必要资源；PF-34仅原应用真实选择相关语义，非所有订单强制另读。 |
| Portfolio纯计算 | [PF-35/36](../portfolio/DECISION-INPUT.md#pure-calculation)按真实退出用途复用，固定目标/实际量价、全部情景及精确比较；不是接纳/发送许可。 |
| Portfolio当前性 | [PF-37](../portfolio/DECISION-INPUT.md#pf-37)核真实经济依赖、完整资源、影响及实际时效；CURRENT仅证依据/真实限制仍适用，正向接纳必要分量还须全部可信且实际资格满足。 |
| Portfolio写入参与 | [PF-38](../portfolio/CAPITAL.md#pf-38)在同一T-ACCEPT事务内按原PF-10/12确定唯一预占及适用logicalBuy/容量，保存P自身修订/证据；不独立提交、反查Trading或改原请求。 |
| Account / Market | Account原[readImpact](../account/SOURCE.md#ac-01)及后续实际合法来源/权限（J08）；Market[价格/质量短门](../../modules/market/PRICE.md#price-interlock)；Trading核自身原请求/事实、适用真实filters/STP与客观禁写，不把经济读取成功当账户可写。 |

原T-PAGE、T-MERGE/PF-02、T-ECON及准确ACK无放行空窗；新接纳本身产生实际占用/容量/原责任及相关依赖头，应在T-ACCEPT可靠成立时立即可证，不能靠后续通知或另一个T-ECON补预占。真实Fill/fee仍走原TR-03/PF-03，不将接纳虚构成经济Fill或成交应用。Strategy通过原公开经济/责任投影获卖出冻结依据；占用先成立而Strategy尚未更新状态时，依旧basis的新H观察/新候选必须受限，不要求Portfolio写Strategy表。当前性、阶段及状态由Strategy沿原ST-49/ST-13处理，不等SSE通知，不把接纳作H清零/新阶段依据。

### 4. 实际订单及授权界限（后续分批展开量价/人工细节）

| 原种类 | T-ACCEPT必须承接的原合同 |
| --- | --- |
| AUTO_BUY | LIMIT IOC，固定原足额B、原买配置/轮初资金、新容量及当前六机会；真实合法ask向下tick、数量按B/价向下step，实际量价/filters/支付全部满足。不得缩B、借盈利、另设常规USDT买费预占或BNB硬预占。J06-2详细。 |
| AUTO_EXIT · FIXED/TRAILING | LIMIT GTC、单合格完整share的全量q、完整C含尾量、原T_eff/F_eff；PF-36求有证最低价与合法bid/模拟参考取高、向上tick，PF-35实际最终价全情景精确复核。不可缩量、拆单、取A/line或降门槛；不等于真实成交。J06-2详细。 |
| AUTO_EXIT · STOP_LOSS | LIMIT GTC、原真实固定S及完整q、有效计划/trigger，H01不以普通估值超L单独拒绝，不取高bid；共同费用/支付/量价/执行条件必须证。原止盈仍有未清责任不得新建重叠止损；R05接管是另一个原取消/本地封闭操作，可靠清结后新合法轮。J06-2/J07详细。 |
| MANUAL_EXIT | 本人确认LIMIT GTC、允许亏损、实际合法选定量/归属及原费用/占用/客观保护；低价提醒与仅提醒参考缺证本次专门确认沿V3，不能替代实际必需保护。实际预览/确认/人工优先留J06-4，不提前启用。 |
| CANCEL / 接管建议 | 不按新订单T-ACCEPT预占：原CancelOperation单独登记、本人/独立安全撤核/R05各自原授权；不建替代订单或新卖出预占。J06-4/J07明确原取消登记。 |

原同份额至多一项未结自动退出，已接纳、可能发送、活动、撤中和未知均计入。不同实际份额的独立退出仍需资源不重叠有证；人工量价不能覆盖他单占用。原R03 RUN/PAUSED+独立方向/逐运行恢复，暂停/关卖/关买及实际客观限制按各自原动作核；不恢复STOP/ONLY_NEW、四项已删风险限额或全局用户开关。普通重启不新发/撤；结束REAL E05不新增旧周期发撤。模拟共用原接纳原子性但只虚拟资金及实际固定模型/历史钟，不调用真实账户、OS锁/REAL门、真实Claim/Permit/H；模拟建单/观察在J07/P04。

<a id="acceptance-transaction"></a>

### 5. 原T-ACCEPT处理及事务全序

1. 在门外按实际后端原合法触发有界取得原可靠候选或本人合法确认；先辨认原AcceptanceKey、是否已有可靠原结果或未决。原列表是只读建议，不领取租约、不标记Strategy已消费。准备原实际动作/合法时钟、精确量价及真实授权、依赖集合/前态、原资金和资源、适用机会/原费用/保护及各owner当前证据；使用PF-33等按需批读，必要纯计算门外。原实际必需缺证、整体未知或资源不足不准备虚构合法请求。对原已可靠接纳先读原回执而非按后来价格重做，禁止因重读触发发送。
2. 真正新接纳按[SYSTEM](../../02-SYSTEM.md#coordination)原全序：REAL_WRITE_INTERLOCK→原操作排他→scope/control→Account来源/影响→Trading原请求/事实→Portfolio公共及运行资本（稳定身份全序）→logicalBuy/share/application/flow。模拟自身原操作/控制/事实/虚拟资源同向等价，不取REAL门。Trading为外层事务编排者，各owner只持自身资源/写自身数据；缺前序、集合变化或无法短时取得必要保护退出重取，不持后序锁补前序、不持共同门长时间等事务或网络。实际同库事务传播及DB锁留工程验证。
3. 在适用新READ COMMITTED视图及原排他下核原唯一来源及完整原子结果；同原键可靠已成直接复用，异内容冲突、原未决不做新效果。仅确知尚无可靠接纳且当前原合法路径可执行、必要旧竞争路径受实际栅栏保护才继续。最终复核Strategy原候选/实际控制/执行/绑定/时效与原机会（按实际需要）、Account/Trading原事实/待交/来源、Market实际头及自然到期、PF-37真实经济/资源依赖、PF-10两层足额、PF-12真正新买容量与原轮初B、实际完整量价/费用/filters/STP及所有必要授权。准备好的结论失效退出原操作门外重取；不在门内重新求价、分页、重新计算机会或修改原候选。REAL/Shadow最迟下一原评估点严格前，漏轮不延长；BT按固定历史位置。已表达局部缺证不授相应新接纳。
4. 原同一短事务写入Trading原intent/OriginalRequest、准确原来源唯一映射、固定业务正文及原保护/依赖引用；经PF-38以原request及实际资源需求参加同事务，建立唯一reservation、适用新logicalBuy及冻结B/容量、P自身真实责任与相关修订/影响和必要P参与结果；保存Trading原接纳回执及自身原责任修订。实际FK/插入顺序可按原约束实现，不改变原子集合；任何一步失败或PF-38非成功都不得发布/提交半个接纳，标记整个外层回滚。PF-38返回仅事务内暂定结果，不得直接通知成功或启动真实出口。没有独立Candidate消费事务；Trading原唯一映射就是接纳防重权威。
5. 仅原外层T-ACCEPT可靠成立后，发布原回执及真实原占用/容量/责任；后续真实发送仍须原N1完整保护，接纳没有Claim/Permit、外部调用及实际成交。P自身原头同提交，不能出现Trading可靠已占而经济读仍有证无占。适用新失效/控制先可靠成立时拒旧接纳；接纳先可靠成立后原量价、快照及授权保留但新发送独立复核，不回滚真实接纳；H若未发生仅有证封闭/未交接才释放确定未用。时钟/短门/COMMIT真实线性化必须工程验证，不能只用事务开始时间证明时效。未证原结果按下一节。
6. 本批不执行T-CLAIM/实际发送H、不建自动补发或等待新行情的任务平台。J06-3继续原OS排他、共同门、唯一Claim及同一明确成功调用的OneShotPermit、实际不可撤回路径和T-RECEIPT；原请求在此之前已固定，后续不得重新取价或生成第二身份。后续已接纳的本笔按PF-37有证ownReservationIncluded及原容量规则重核（不是第二接纳）；相关变化仍核自身保护。读取/失败/重启无自动补发许可。

<a id="acceptance-recovery"></a>

### 6. 原接纳未知及可靠责任

- 同原AcceptanceKey同源内容复用原实际结果，异内容冲突。外层提交未知、P参与已返回但T回执未证、DB不可读时保准确原键和可能占用/容量/相关影响；不生成第二intent/request、预占、Claim或发单。不能可靠保存新保护时拒依赖新增动作，真实已成事实继续。
- 依[共同未知](../../02-SYSTEM.md#operation-recovery)取得与原写相同原操作/实际资源排他，等待旧事务可靠结束（不得长占全程序门），新RC核完整原intent/request/P唯一预占、适用logicalBuy/容量、原回执及原事实。若已可靠成功返回原结果，不根据后来已消费/释放否定原接纳；同一实际原结果需可追溯历史依据。发现原子集合不一致属于重要异常，保可能责任/证据，不能补半个预占以假造成功。
- 仅可靠证明原未生效且封闭全部旧迟到写/发送路径时，才沿原合法边界收口；若仍属当前同一合法原接纳且具备有效原授权，可按原键继续原事务，不借未知重开旧失效Candidate、不续原时效、不自动恢复发送。普通重启看到已接纳无Claim也不自动补发；N1已可能发送的原责任绝不另键。未交接、明确未受理、可能已发、已受理须有各自可靠证明；查无/404/空活动单/超时/日志缺失不证明未发生。
- 实际已经发生的订单/Fill/费用/迟到经济继续TR-01～04/PF-03按原根交付，旧ACK不清新pending。可靠未用释放沿PF-10/13原实际闭包及J06-5（必要事实与经济同原责任处理），不暴露任意releaseReservation，不先释放再补证；订单终态不等费用/容量核清。J04卖出占用冻结/实际闭包及独立锁保持。E05旧周期保真实公共影响和不可复用身份，不复活原出口。

数据复用DATABASE原Intent/OriginalRequest/Reservation/LogicalBuy及原回执/修订；不增独立接纳任务、消费队列、Claim租约、第二预占或表。普通候选预筛/只读查询不扩大持久化、网络或恢复；原必要不可变快照、关键轮、实际量价/授权/费用证明与回执可可靠引用，不每订单复制完整策略配置，不仅存hash。原clientOrderId永久不复用的物理组织、唯一约束/关系、真实旧库/清理与故障验证留J06-3/J09/P05和实施。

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

<a id="closure"></a>

## 本批自检与开放责任

J06-1仅完成TR-05及[PF-38](../portfolio/CAPITAL.md#pf-38)，2功能38项验收（TR-05 20项、PF-38 18项），P03累计44功能566验收/14候选HTTP/4组13已编制候选公开Java方法。原PortfolioDecisionInput五方法不变；新增一组一方法为原T-ACCEPT跨owner同事务参与，不是独立用户功能、HTTP或第六经济输入。原528项P03及539项P02验收保持、工程均NOT_EXECUTED。

| 非阻断注意事项 | 后续实际责任 |
| --- | --- |
| J06-1-N01 | 原身份/不可复用clientOrderId、规范化真实正文/同键回执、物理唯一约束及原事务/PG隔离、真实短门/时效/COMMIT未知及多JVM待J06-3/5、J09与工程；原N1/N2/B-04保持。 |
| J06-1-N02 | PF-38真实事务传播及资源全序、唯一预占/容量、卖出占用即时影响/Strategy阶段衔接、原本笔例外、公共与运行两层资格、真实来源与并发需J06-2/3/5、J08、P04及工程；targetCapacity=0开放。 |
| J06-1-N03 | 实际量价/费用/filters/STP、真实账户公开能力、人工/取消/PF-32及R05执行、原Claim/Permit/H、未用释放及安全清理仍按J06-2～5/J07～10/P04和工程，未证路径不放行、不增第二出口。 |

J06-PRE-N01～08已获Human认可；本批静态自检PASS_WITH_NOTES，J06-1成果及上述三项待Human认可。未执行Java/PG/真实账户/订单/故障/性能/模拟测试。全部R01～R10、P01/P02 HUMAN_PASS、52NOTE/69场景、J01～J05、UX/PERF/SEAM/OPT/B/N/V/X/SEC、E05/F05及原技术待验保持。无新增A/B事项、R11或表；不自动启动J06-2、Codex、正式迁移、P04、代码或真实账户操作。

[WORKFLOW](../../06-WORKFLOW.md#checkpoint) · [返回功能目录](#functions)
