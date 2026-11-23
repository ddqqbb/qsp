# Trading｜真实执行与原责任接续

文档ID：`V2-TRADING`　修订：`r01`　状态：`CONFIRMED`

审核接续：Human已明确接受准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`的P2-02独立审核`PASS_WITH_NOTES`并批准文档PASS；r01及技术正文保持。N1-V／N2-V与实际账户能力仍未验证；以下原编制说明保留当时事实，不代表当前待验收状态。

P2-02文档设计；来源及审核基线`061b81ba8eefc6eb1e26b244546f79495a3e4424`。Human已接受该提交P2-01独立审核PASS_WITH_NOTES；本稿落实N1、与Portfolio联合落实N2，尚待独立审核及Human批准，无业务实现或账户实测。

依据：[ORDER-ECONOMICS](../contracts/ORDER-ECONOMICS.md)、[ACCOUNT-RECONCILIATION](../contracts/ACCOUNT-RECONCILIATION.md)、[SYSTEM](../architecture/SYSTEM.md)、[MARKET-DECISION](../contracts/MARKET-DECISION.md)、[STRATEGY](STRATEGY.md)、[Trading产品规划](../history/workspace/planning/qsp-trading.md)、[Portfolio产品规划](../history/workspace/planning/qsp-portfolio.md)、[Account产品规划](../history/workspace/planning/qsp-account.md)、[COMMON](../history/workspace/planning/COMMON.md)、[产品总览](../history/workspace/planning/PRODUCT-OVERVIEW.md)、[PLAN-011](../history/DECISIONS.md#plan-011)、[PLAN-015](../history/DECISIONS.md#plan-015)／[016](../history/DECISIONS.md#plan-016)、[HBP](../HANDBOOK-PLAN.md#coverage)、[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)。

[概览](#overview) · [对象与状态](#model) · [唯一发送N1](#dispatch) · [委托及取消](#orders) · [事实与费用](#facts) · [接口](#interfaces) · [固定验收](#verification) · [覆盖与证据](#handoff)

<a id="overview"></a>
## 1. 一页概览

Trading把有效正式候选或本人确认变成一个稳定原意图，与Portfolio一起可靠预占；最终复核后仅原执行者有一次进入真实适配器的机会。其后无论响应、私有流、REST或Account回补，都归并原订单、成交及费用，再可靠交给Portfolio应用，供Account核清。自动与人工共用这条链。

```mermaid
flowchart LR
    S["Strategy正式候选／本人确认"] --> R["原意图＋原请求＋Portfolio预占同事务"]
    R --> G["唯一执行者：最终检查与一次交接"]
    G --> X["外部结果：可证或未知"]
    X --> F["原订单／fill／费用统一归并"]
    F --> P["Portfolio原应用与差额"]
    P --> A["Account有界核清交接"]
    X --> Q["查原身份；不重发"]
    Q --> F
```

| 唯一权威 | Trading如何使用 |
| --- | --- |
| Strategy：正式轮、状态、候选 | 公开服务核完整COMMITTED、当前资格及固定／浮动保护；不写候选已消费位 |
| Trading：意图、请求、发送证据、订单、成交、实际费用 | 本规格主定义；不同来源共用归并，不能按页面／恢复入口重造 |
| Portfolio：资金、预占、持仓、成本、份额、经济应用 | 调用[PORTFOLIO](PORTFOLIO.md)，不自己算本金盈利或直接写其schema |
| Account：外部观察、覆盖、核清 | 消费准确账户／环境／范围的证据及限制；Trading负责组合本次动作，不把核清引用当永久许可 |
| Market：行情及有效性 | 当前执行报价／参考价和质量；不替代真实成交价 |

用户先看原请求是否可能已发、订单余量是否仍有效、成交费用是否齐全、经济应用及账户核清到哪里。候选形成、接收、预占、准备、可能已发、受理、成交、费用完整、经济应用、账户核清是独立事实，不压成一个SUCCESS。普通自动交易无需逐单审批；人工从持仓详情预览并确认。关闭页面不取消订单。

依赖仅Trading→Strategy／Portfolio／Account／Market。Account／Portfolio不导入Trading；技术互斥设施不持有业务判断。真实、Shadow、Backtest可变事实分别带`scope=(purpose,businessRunId)`，模拟适配器不能取得真实出口对象或真实一次资格。P3模拟模型仍由Backtest主定义，不在本稿新建撮合器。

<a id="model"></a>
## 2. 具体对象、唯一性及状态

所有真实对象固定`exchange/environment/accountIdentity/symbol`；凭据／绑定修订是依据，不能替代稳定账户身份。`scopeId`查回稳定purpose/businessRunId，不能以进程ID、HTTP trace或日志序号替代。外部数字ID按字符串无损保存。

| 对象 | 核心字段／唯一约束 | 状态与原身份查询 |
| --- | --- | --- |
| Intent | intentId、scope、AUTO_BUY/AUTO_EXIT/MANUAL_EXIT、candidateId或manualOperationId、round/decision/version、logicalBuyId、目标share、原预算、确认/预览hash、revision | `(scope,candidateId)`和`(scope,manualOperationId)`各唯一；两种来源恰有一种。RECEIVED→RESERVED→RESPONSIBILITY_OPEN→CLOSED；受限原因另列，不随候选过期关闭外部责任 |
| OriginalRequest | requestId、intentId UNIQUE、clientOrderId、原账户、LIMIT/IOC或GTC、side、准确quantity/price、fee/filter/quote/protection证据、reservationId、payloadHash、revision | PREPARED、CLAIMED、ATTEMPT_CLOSED；发送知识另列。clientOrderId同账户环境终身不复用，不能换ID重送intent |
| DispatchClaim | requestId UNIQUE、executorSessionId、随机claimNonce、固定请求hash、guard/control/fact revisions、claimRecordedAt、outcomeRefs | 只插入一次，不可删除／续租／重领。可靠claim不是发送证明；接管者只能查询 |
| ExchangeOrder | 复合order键、原client及取消别名、requestId（有证QSP来源时）、side/type、原量、累计量、外部状态、来源修订、明细覆盖 | UNKNOWN/NEW/PARTIALLY_FILLED/FILLED/CANCELED/EXPIRED/REJECTED等按适配语义保存；终态与fillsComplete独立，迟到事实不被终态丢弃 |
| Fill及FeeRevision | 复合fill键、order键、实际base/price/quote、businessAt、sourceSequence及依据、receivedAt、fee项及状态、factRevision、correctionRef | fill键=`exchange+environment+account+symbol+tradeId`；同键不同经济内容CONFLICT。fee UNKNOWN/PARTIAL/KNOWN/CONFLICT；明确零也需证据 |
| CancelOperation | cancelOperationId、原order、授权类型/准确清单/本人确认、ONLY_NEW或明确无此条件、expected revisions、原取消请求hash、发送证据 | PREPARED→CLAIMED→OUTCOME_KNOWN或UNRESOLVED；目标终态不自动证明该取消成功；原身份查回 |
| EconomicDelivery | 原fill/application根、sourceRevision、待交内容hash、前序/分配引用、Portfolio回执引用、revision | PENDING、WAITING_EVIDENCE、ACKNOWLEDGED、CONFLICT；必须与对应事实修订同事务保存，启动及周期扫描未完成项 |
| TradingOperation | operationId、kind、完整payload及hashRevision/hash、targetRefs、expectedRevisions、resultRefs、resultRevision | 本模块人工确认／控制／取消命令的可靠回执，不作通用任务平台；同键异内容冲突，同键同内容查原结果 |

`sendKnowledge`只表示`NOT_HANDED_OFF_PROVEN / MAY_HAVE_BEEN_SENT / ACCEPTED_PROVEN / NOT_ACCEPTED_PROVEN`。响应未返回时默认不能确定，内存仍在且可证适配器尚未进入也须先撤销唯一资格并可靠终结才可宣称第一种。CLAIMED只代表可靠占位，重启看不到交接证据也不能倒推没交接。订单／费用／经济／Account状态不能互相替代。

EXTERNAL_ORIGIN事实可无QSP intent/request/reservation，使用复合order/fill、Account有证归属及必要本人确认、Portfolio原份额／成本。没有发送资格；疑似QSP漏记不得改标外部来源绕过未知。原退出A的迟到成交永远关联A，不绑当前退出B。具体物理关系及FK见[PERSISTENCE增补](../architecture/PERSISTENCE.md#p202-model)。

<a id="dispatch"></a>
## 3. N1：单机唯一出口与最终交接

### 3.1 作用范围与四层防线

本方案限定SYSTEM的单机、单体、一个活动实盘资金范围。它保证QSP对每个原请求至多进入一次外发尝试，并使本地控制生效与交接有确定先后；不保证交易所Exactly Once、一定受理、停止后绝无旧单成交。

1. **进程全生命周期排他。** 实盘进程在启用任何私有写适配器之前，独占固定本机数据目录中的单一`real-egress.lock`文件锁，路径与运行安装绑定，不随repo/worktree、端口、scope、数据库连接或凭据修订变化。固定本地文件、唯一长期channel、不unlink／替换inode、不手工release、不使用网络文件系统；全部合规启动入口必须争同一锁。拿不到锁只能诊断／只读，不加载可调用写出口。旧JVM暂停、心跳失联、数据库断连均不释放或过期接管；正常退出关闭所有外发入口并等待工作结束，最终随JVM终止释放。异常接替须证明旧进程终止；仅interrupt/Future.cancel/连接关闭不足。更换机器、并行安装或实际出口无法排他的部署不具备本设计前提，应禁止实盘写入，另行设计而非靠epoch假装隔离。
2. **本地交接互斥。** 单个公平`REAL_WRITE_INTERLOCK`只作短临界区互斥，不存资金、许可或全局READY。所有会改变真实发送前提的所属模块本地生效路径，在任何数据库锁之前取得它：Strategy真实轮A／C及生效应用／控制代次，Trading接收／最终发送／停止／取消／事实修订，Portfolio资金、预占、锁定、经济及风险修订，Account身份／限制／核对依据修订；Market影响执行的报价质量／来源禁用发布也在该互斥下作短发布。网络获取、纯计算、分页和普通GET在门外。模拟可变状态不占真实门。通过`infra`无业务类型的互斥句柄接入，所有判据仍由所属公开服务负责，无模块反向导入。
3. **持久唯一占位。** 每个原request/cancel键的claim唯一，记录拥有者session、nonce、请求hash和当时依据。数据库是持久事实，不把session自增或过期租约当作真实出口栅栏。正常调用只有收到确定COMMIT成功才能继续；重启／重查查到claim也不能获得资格。
4. **一次资格及唯一适配路径。** 仅创建该claim且明确知道成功的原执行调用栈，构造不可序列化、不可重建的`OneShotPermit`，绑定request/hash/session/nonce和线程所属调用。适配器唯一私有写入口验证当前独占进程、原调用、门持有及permit，以原子CAS把FRESH变为SPENT；不接受裸请求DTO。没有第二个HTTP／WS／测试下单入口；取消同样走受控出口。HTTP库的重试、重定向、认证重放、代理重送和异常自动再提交必须关闭／验证，未锁定能证明这一点的客户端配置不得启用真实写。签名和时效参数只为此一次调用生成，恢复不重新签名提交。

进程文件锁隔离不同JVM，本地门隔离本进程控制变化，claim阻止持久身份重领，permit阻止同进程重复入口；四者缺一不能宣称N1成立。文件锁是所有QSP启动者遵守的本地协议，不能阻止交易所网页、其他软件或恶意绕开进程；这些属于外部活动和账户核对，不能由本稿宣称排除。

### 3.2 接收、占位、交接、回执的准确步骤

下表按action/origin取适用判据：自动新单核正式candidate／截止／策略保护；人工新单核原本人预览确认及数量／参考／费用，免策略候选与盈利门槛；取消核确切原order、当前准确取消授权／条件、账户及禁写前提，不要求新的candidate、买入预算、信号或新单报价。共同的原身份、可靠保存、唯一资格和出口保护不得省略。

| 步骤 | 原子边界、判据及结果 |
| --- | --- |
| T-ACCEPT：稳定接收 | 门外经公开接口取一致经济／执行快照及候选。门内按[统一锁序](../architecture/PERSISTENCE.md#p202-locks)取得全部原操作锁、Strategy scope／必要catalog、Account证据头、Trading原键、Portfolio资源。先查同键，再核完整正式轮、截止、控制／事实修订、人工确认、全部足额／数量条件；Trading原intent/request与Portfolio reservation/group占用及操作回执同事务。任一失败全回滚，没有半预占；不能靠早先D查询永久放行 |
| T-CLAIM：最终占位 | 排队只能保存原request引用，不能带发送许可。唯一dispatcher取门后重新读取当前依据，锁原身份，证明接收／预占完整、candidate有效且未过下一计划评估时点、本人确认未失效、当前资金／份额／Account／价格／费用／filters合格、无原claim；插入唯一claim并COMMIT。数据库写锁至此释放，仍持本地门 |
| 一次资格形成 | 仅本次明确成功返回的T-CLAIM调用取得permit。COMMIT未知直接进入受限核查，即使随后查到成功也不恢复发送。失败／锁超时没有permit，不重领。进程在这里崩溃，恢复看到claim只能查询原责任 |
| 最终适配交接H | 同一调用持门直接进入一次适配入口，无executor队列、事件回调或可重试任务。先CAS消费permit；在此入口重新核候选截止、当前执行报价及其质量、最终已知限制、时钟可靠性和同门保护的全部修订。最后一项当前性判定成功、适配器接受准确请求进入不可撤回一次路径的瞬间定义H；此后不得再回到普通队列等待资格。失败则本次资格作废并走确定未交接终结；成功即承担MAY_HAVE_BEEN_SENT，不以网络字节计数替代H |
| 网络与外部结果 | H之后释放本地门，调用一次传输并有界等待；不持数据库写锁。H之后的暂停、DNS／连接失败、超时或响应丢失都可能只剩查询责任。网络实际write、交易所接受／拒绝分别是更晚事件，不能声称与H或数据库COMMIT原子；可信完整拒绝按适配语义保存，普通5XX／TIMEOUT不作为未受理证明 |
| T-RECEIPT：可靠保存 | 收到结果经同一事实入口归并原请求／订单／fill／费用和待交关系；订单受理回执只证明受理，Portfolio应用和Account核清另列。响应已收但保存失败／未知，不重新发送；恢复按原身份查询并幂等归并 |

H属于一次适配调用中的最终当前性判定，不能把预检查的布尔值缓存到另一个异步任务再称当时通过。确定性测试分别在该判定之前／之后暂停：之前恢复必须重新检查，之后即为已交接旧责任。操作系统可在H后任何指令暂停进程，本地无法保证报文实际到达时仍在候选期限内或仍是同一报价；这不是可用超时／epoch消除的窗口，按P2-01的交接语义保留，不虚构外部时刻原子保证。

本地门覆盖的是短数据库及交接步骤，不跨交易所等待；数据库锁等待有界。预取网络资料不能在门里等。死锁／锁超时先证明事务回滚；COMMIT未知时原调用立即毁弃permit或不创建，由所属owner安装准确范围的提交未明保护，禁止依赖它的新外部交接H，再释放门。内部核查、有证独立事实归并与经济应用可按原锁序继续；数据库不可用不能保存时如实待恢复，不把这一技术原因当成全业务READY。不得通过finally释放门后把出口默认为开放。所属内部恢复取原排他锁后新READ COMMITTED读取；原事务结束、结果与控制证据核清后才清此故障原因，其他限制各自保留。进程崩溃丢内存原因时，启动默认不授予真实写，必须恢复原未决和本人确认。普通费用待核只保护依赖资源，不借技术门制造一项万能业务开关。T-ACCEPT之后只有明确知道接收成功的正常路径可把原request引用交给当前dispatcher一次；启动恢复看到PREPARED且无claim也不自动补发，先封住迟到路径并核原身份。已可靠固定的请求price/quantity不在最终检查时改写；若当前报价或过滤器使原请求不再合格，原尝试结束或待核，不在同意图改价重发。

### 3.3 控制顺序、暂停与迟到执行者

| 竞态 | 确定先后与可见结果 |
| --- | --- |
| 停止／禁买／资金减少／份额锁定先取得门并可靠生效 | 控制修订及原operation回执一同提交。发送者随后取得门，重核失败；原自动意图确定未交接后结束，不自动换ID；减少只用真正无占用资源，不能侵占已接收reservation |
| 发送者持门，控制等待 | 控制不能先回“已生效”；显示处理中／等待交接，尚未证明结果时只查原operation。发送者若已H，控制接着生效并列出旧责任；若未H且最终判据失败，按确定未发结束。控制接收时可先设置收紧意图使后续排队者拒入，但这不冒充持久生效，不能绕门给旧发送者新许可 |
| 切版／下一轮／风险修订先发生 | 旧候选代次或事实前提失效。切版仍由Strategy P1公开服务生效，旧可保留订单不被当候选撤销；不另留旧策略后台 |
| 原worker在门外暂停 | 恢复后必须重新取门／锁原键；已存在claim、当前修订变化或截止到期即拒发。没有重领资格 |
| 原worker持门但未H暂停 | 不以锁超时强行释放／接管。控制报告尚待生效，后续外发受阻；要强行消除迟到能力必须终止整个旧JVM并确认OS退出，重启只查旧claim。线程interrupt不是证据 |
| 原worker在H后暂停 | 已进入不可撤回路径；后续停止不能撤回，摘要明确可能稍后写出／受理／成交。重启仍不再发送；查询单次not-found无法解除责任 |
| 数据库不可用／提交未知 | 新发送无资格；占位未知只能核原键。原SELECT查无、旧RR视图及404不能证明无效；同原锁下新视图核查且封住迟到调用后才可终结本地未交接分支 |

控制完成的含义是此后不再接受不合格的新H，不是“外部再无成交”。冻结线程时不能同时承诺立即完成控制、立即接管且绝无迟到外发；本设计选择保留待处理并停止新交接，必要时终止旧进程。此为N1明确的可用性代价，不引入分布式协调平台。

<a id="orders"></a>
## 4. 三类委托、取消与动作许可

| 意图 | 固定执行规则 | 后续责任 |
| --- | --- | --- |
| AUTO_BUY | LIMIT IOC；完整固定预算足额预占；当前有效最优ask为价格上界，价格向下合法对齐，quantity按预算／限价向下取step；同时满足所有适用symbol／account过滤器，不硬编码tick／minNotional | 零／部分成交是正常结果；BTC费减净到账，不重复扣USDT。预算1000实际支出200仍一笔logicalBuy，不续发800、不补满、不追价 |
| AUTO_EXIT | LIMIT GTC；已有管理份额全部合法可卖余量；Portfolio给同范围精确成本，Strategy给当前固定／浮动保护及原参数／预算／basis引用；当前预计净利仍须合格，求覆盖可证费用上界的最低价，向上tick对齐，与有效bid取较高者，再核动态过滤器 | GTC无任意本地到期；余量长期占用。普通条件变化不撤／改价；确证原成本／数量／费用保护失效才按原授权撤核，不自动重挂 |
| MANUAL_EXIT | 本人指定LIMIT GTC；允许亏损，免策略盈利条件；仍核数量、费用支付、账户、冲突及filters。低于有效最新成交参考价的偏离达到或超过配置值提醒，初始5%未校准；无有效参考不提交 | 输入不会随行情刷新覆盖；预览不占用。确认后条件变化返回IMPACT_CHANGED；撤中成交必须重算余量、重预览、再确认 |

保护证据固定原配置参数、originalBudget、精确basis及其修订、P1实际保存的H／trackingEpoch、P1投影版本与当前候选。Trading通过公开保护合同及Portfolio精确经济值求实际下界，不能只用已舍入保护金额称精确核查；浮动H仍是P1当时保存的decimal，不逆造另一套历史H。价格／数量规范化不能侵蚀保护，不能把余量改成主动分批或挑成本；精确保护运算沿[Portfolio精度](PORTFOLIO.md#precision)。新的数量／目标变化先由Strategy重新核候选，Trading不自行改信号。同份额最多一项未结自动退出，含预占、已交接、活动及未知；独立份额可证不重叠才分别退出，聚合账户覆盖仍需通过。无MARKET、FOK、cancelReplace、自定义自动卖出信号或主动拆单。

反向活动单先本地检查；当前品种／环境能力有证支持时明确设置EXPIRE_TAKER，不依赖默认STP。能力未证时，相交或归属不明阻新冲突单，不假装专用账户消除外部竞态。触发前与第三方的真实成交保留；STP失效数量不伪造成交，新GTC日后为maker的行为不由原taker设置保证。

取消固定原cancelOperationId、确切订单、本人或既定安全授权及条件，通过§3同一出口。正常停止／重启只撤核自动管理零成交有效单，要求实际验证的ONLY_NEW；期间变部分成交即条件失败并核查，不能降级无条件撤单。本人明确取消部分成交单或确证原保护失效的取消按各自授权；两者不能从ONLY_NEW失败自动推导。取消成功、失败或未知都继续归并成交，未知不释放、不发替代单。新一次取消须先查清前次责任及当前授权，不循环重试。

人工优先只替代未交接冲突自动意图：持同门及同资源锁可靠撤销其资格、结束原尝试及移交可证余量，再建立人工预占；已claim无法证明未H则先查。有效自动单须本人确认所列撤单，撤核后另作当前人工预览和确认。已有人工／外部单不被自动撤改；卖出现有数量不顺带撤原买单。紧急批撤先固定受管订单清单、账户、余量、排除理由和本人确认，再逐单复核及报告；不盲撤全账户。

| 控制原因 | 新买／自动退出／人工新单／取消／事实 |
| --- | --- |
| 普通停买或本金不足 | 仅新买受限；其他动作分别检查。本人停买及资金风险锁存不能自动解除 |
| 人工锁定 | 相应范围新自动动作受限；合法人工可用；原单继续，后续同logicalBuy到账承接锁定 |
| 正常停止全部自动动作 | 不再自动买卖；核查未知，零成交自动单ONLY_NEW撤核，部分成交默认保留；人工按自身许可，事实继续 |
| 禁全部新单 | 自动／人工新单都禁止，取消仅在具体原因允许且准确授权时执行 |
| 禁交易所写入／账户隔离／灾后只读 | 发单、撤单全部禁止，包括人工／紧急入口；允许可靠读存、归并和本地经济应用，不由它们授予外部写 |

直接切版按P1评估边界、核清未知及承诺后应用，可保留的旧单不必自然结束；先停止则遵守停止处置。短断连在原授权未撤、必要依据恢复后可接续；全程序重启先恢复原责任并由本人看摘要确认，不重放旧候选。维护解除只解除自己的原因，不清其他保护。

<a id="facts"></a>
## 5. 统一事实、费用及可靠交付

私有流、原请求响应、REST查询和Account已可靠读存引用全部进入`mergeExecutionFacts(envelope)`：校验账户／环境／symbol、原身份及别名，比较经济内容，锁原请求／订单／fill后保存来源、事实修订和经济待交关系。receivedAt不入经济等价；同键同内容复用，同键冲突留原值及冲突证据。可信更正才产生新factRevision，禁止last-write-wins。订单累计量作对照，不能按均价造fill；终态、明细覆盖、费用完整各自推进。

经济先后使用可靠业务时刻、来源保证的同序关系及原分配证据，不按到达、分页或随机ID决定。时间相同且不能证明先后，仅阻依赖顺序的分量；顺序无关的已知事实可存。`firstFillAt`为可证最早业务成交时刻，logicalBuy只计一次；后来发现更早fill修正当前日计数／机会事实，不改旧Strategy正式依据。

实际费用逐项保留`feeItemKey/asset/amount/feeKind/sourceRef/factRevision/completeness`。无独立feeId时用原fill＋来源定义的费项语义（标准／特殊／税费等可证范围）识别，不能把流中的总commission再与其分解重复相加。预计费率单列quote/protection证据，不能当最终fee；KNOWN必须有适用范围完整性依据，0不是缺省。买入正常BTC扣费、卖出正常USDT扣费；maker/taker、税费、特殊费率及折扣适用事实分别记录。本人核验无BNB折扣不等于QSP可指定扣费币种。

非预期／第三资产费照收真实资产变化，保留历史价值证据与缺项；不使用当前价格代历史费，不购买费用币或自动改变外部配置。买费偏离A保护相关新自动买入并提示核账户，相关数量成本未可靠前不自动退出；其他独立可靠对象可继续。Trading仅交付实际事实及修订，不计算Portfolio成本、本金或盈利。

`EconomicEnvelope`是Portfolio公开接口自有DTO，Trading将自有fill／fee适配到它，Portfolio不导入Trading类型。其内容含scope、复合fill/order、origin、原request／reservation（可合法缺省）、logicalBuy／share分配及依据、base/quote/fee资产向量、业务顺序、sourceRevision、correctionId、原前序引用与内容hash。Portfolio公开入口返回原application及APPLIED／ALREADY_APPLIED／PENDING_EVIDENCE／CONFLICT；Trading可靠保存回执关联。通知丢失由持久待交项恢复，不能只依赖Spring内存事件；同键旧修订不覆盖新修订。Account观察已存但Trading接纳回执丢失时，按原observationRef核回归并结果，再交同一回执，不能重新建立成交。

更正保持原fill、fee和application根，原分配的可靠修订不换根；影响已占本金／已退出盈利时照实交付并保护相关新承诺，不自动补钱、撤销真实成交或清占用。外部真实数量超过原预占仍保存，差额及责任冲突显式交Portfolio／Account处理。

<a id="interfaces"></a>
## 6. 最小公开接口与故障合同

| 接口／所属模块 | 输入及版本前提 | 可证结果／未知与禁止 |
| --- | --- | --- |
| Trading.acceptCandidate（内部） | candidateId、scope；Strategy公开当前资格、完整轮及事实修订 | T-ACCEPT原intent/request/reservation；重复原映射，过期不新建；未知查原键，不重放候选 |
| Trading.previewManual / confirmManual | 服务端预览的准确份额、数量、限价、参考、冲突、费用／账户／经济修订；confirm有原operation和本人确认 | 预览只读；确认同事务保存原链。变化409，处理中不等于发送；提交未知只查原操作 |
| Trading.requestCancel / requestBatchCancel | 原操作键、准确目标／授权／条件、preview及expected revisions | 可靠登记后202；逐单结果，未交接可证拒绝；交接后未知查原单，不自动重试取消 |
| Trading.changeRunControl | 原operation、scope/controlRevision、动作及当前影响确认 | 控制修订／回执同事务；等待门未生效、未知不能回成功；恢复须核全部原因，不发旧请求 |
| Trading.requestOriginalCheck | 原request/order/cancel范围及已有责任 | 仅请求Account合并有界查询，返回原责任及工作引用；请求登记本身不直接改经济／发送状态，后续可靠结果照常归并／应用，不赋予外部写资格，不提供强制终结 |
| Strategy.publicEligibility / executionProtection | 原candidate及当前scope、目标／basis | P1三态及同笔机会口径，非已消费标记；不能从Trading回写Strategy私有状态 |
| Portfolio.reserve / verifyReservation / applyEconomicRevision / receipt | 原intent/request、准确资源和修订；原fill/application修订及前序 | 参加调用方本地事务或独立唯一应用；返回可靠关联、明确待核／冲突，不能直接SQL代写 |
| Account.readEvidence / requestBoundedCheck / acceptComparisonReceipt | 准确账户、动作、资产／订单范围、来源／coverage／reconciliation及本地事实修订 | 有证当前适用、缺证或失效原因；无完整实现时不fallback true。Account自有DTO由Trading适配，无反向依赖 |
| Market.executionQuote / reference | symbol、用途、当前性要求及来源 | bid/ask或成交参考、来源时间／接收时间／质量；缺证不拿close代替，执行值不成为成交事实 |

全部高风险命令沿[API增补](../architecture/API.md#p202-api)的稳定信封、只读状态查询、有界观察和持久成功证据；必要安全恢复由内部工作完成。GET不触发交易所补查或业务修复；本人明确核查入口是有界读任务请求，不是公开resolve／清未知。真实账户完整接入／凭据／核清算法留P2-03，当前消费者只认准确适用证据。

<a id="verification"></a>
## 7. 固定验收设计（尚未执行）

每例使用固定scope `REAL/R1`、账户`A1/PROD/BTCUSDT`、稳定候选C1→意图I1→请求Q1→预占Rsv1；原client ID不变。独立分支重建隔离夹具，不能拿真实账户试错。数据库项必须真实PostgreSQL／Testcontainers；出口项用可计数受控传输桩、双JVM进程夹具和确定性闸点，后续合法实际适配仍须另授权，H2/mock不能代替事务／进程证据。

| 用例 | 固定顺序／注入点 | 必存及精确结果／禁止 |
| --- | --- | --- |
| RD-06／IRR-002 | budget1000、limit100000、quantity0.01；IOC fill F1=0.002、quote200、BTCfee0.000002。分别在接收／claim／订单／fee／应用保存前后中断 | 原I1/Q1/Rsv1和唯一F1；Portfolio净0.001998 BTC、成本200，逻辑买入次数1；核清后未用800释放但组有持仓，自动补单0 |
| RD-07-a：可证未发 | T-ACCEPT完成，H前候选失效；原调用明确撤销permit并可靠终结 | 外部调用0；原尝试结束且确定余量释放；不自动重发，即使后来条件恢复 |
| RD-07-b/c：未知 | H后丢响应；另分支交易所受理、T-RECEIPT前断电；首次查询not-found随后返回order O1/F1 | 原意图全生命周期外发最多1；恢复外发0，未知保留预占；返回事实只归原键，not-found不终结 |
| RD-07-d：迟到worker | W1门外暂停，W2尝试同Q1；另分支W1持门未H暂停／新JVM争同锁；在H前、H后各暂停一次 | 同候选唯一映射；未H恢复重核，持门时控制不假报成功，新JVM不得写；旧JVM确认死亡后接管只查。H后暂停列可能已发送责任 |
| RD-07-e：控制竞争 | 停止／锁定／切版／账户禁写先提交；另分支发送先H；本金1000时并发买1000与减少500 | 控制先则原旧资格发0；H先则控制生效但保留原单。减少先则买入足额失败；预占先则减少因占用失败。两份旧预览不能同时成功 |
| RD-07-f：COMMIT未知 | 接收或claim COMMIT成功丢ACK，原连接仍持锁分支；恢复锁等待及锁后新SELECT | 接收未知无半预占；claim未知没有permit且恢复外发0；锁不可得继续未知，不用旧查无释放；同键异hash冲突 |
| RD-09 | 自动退出占0.01；人工预览0.008，明确撤单后fill0.004，取消未知／成功两分支 | 剩余0.006；旧0.008确认无效且发送0；未知先查，新预览0.006再确认才可。并发人工/自动不会双占，同logicalBuy独立share可分别合格 |
| RD-08／IRR-005部分 | F2先到、重叠F1/F2、Account已存回执丢失、Trading事实／待交保存后崩溃、Portfolio已应用ACK丢失 | 两复合fill键各一次，顺序依赖待证，待交可发现；原application查询／重交增量0。Account完整分页、比较令牌留P2-03 |
| RD-10/11／IRR-003 | 各500成本、净550及450，不同传输批次；费用迟到、更正及成本前序修订 | [Portfolio固定向量](PORTFOLIO.md#verification)逐一相等；不按订单净额结算、不同源不新造fill；更正重复增量0 |
| RD-12／IRR-004 | Z零成交、P部分成交；停止时Z查询NEW后转部分，ONLY_NEW失败；全程序重启及旧备份缺原来源 | Z不得降级无条件取消；P默认保留；原授权／组／份额／计数／高点不重置，待本人恢复；灾后新单0、取消0，已有可靠事实仍可应用 |
| P202-T-UI／L16-04 | 手工参考100、填95阈值5%、94.99及95.01；缺参考；批撤清单中一项变部分、一项未知、一项隔离 | 等号提醒，缺参考禁提交，编辑不被刷新覆盖；逐单回执，不能全账户撤；摘要并列成交／有效余量／待费／应用状态 |
| P202-T-P1／L15／L16 | P1正式轮C未知、候选过期、下一轮／scope切换；日志清空；只读比较；模拟提交真实出口 | 未完整COMMITTED无接收；旧候选不重放；正式事实不受日志清空影响；比较不改执行，模拟出口拒绝。无第二撮合器 |

<a id="handoff"></a>
## 8. 覆盖、证据等级与停点

| HBP计划项（非新功能编号） | 本文主位置／联合验收 |
| --- | --- |
| TRD-01、03 | §§2–3、6；RD-07、IRR-002，原身份／唯一交接／未知 |
| TRD-02、04、05 | §4；RD-06/09/12、IRR-004，三类委托／份额／条件取消／STP |
| TRD-06、07、08 | §§2、5；RD-08/11、IRR-003/005，成交／费用／更正 |
| TRD-09、14 | §§3.3、4及[RECOVERY](../architecture/RECOVERY.md#p202-recovery)；RD-12，分级控制和灾后 |
| TRD-10、12、13 | §§1、4、6及[FRONTEND](../architecture/FRONTEND.md#p202-frontend)；P202-T-UI，摘要／人工／紧急批撤 |
| TRD-11 | §§1、7；RD-13输入边界，P3完成唯一模拟合同，不提前建空稿 |

`QSP_CONFIRMED_CHOICE`为三类委托、原意图不重发、仅准确授权取消及经济分类等已确认选择；本稿协议是其`IMPLEMENTATION_UNVERIFIED`实现设计。`OFFICIAL_DOCUMENTED`仅表示公开资料描述能力；`ACCOUNT_UNVERIFIED`仍覆盖具体账户、环境、身份、权限、费率、过滤器、ONLY_NEW、STP、历史覆盖。N3完整有界核对／读存与核清／恢复归P2-03；N4实际验证须后续明确授权，未证能力不开放相应动作。

公开机制依据：[Java 25 FileLock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileLock.html)说明锁的JVM作用域、生命周期及平台限制；[HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html)取消不保证停止已提交请求，因此本稿不以线程取消证明未发。所选HTTP实现及禁重送配置仍待工程锁定／验证，不据API名称认定安全。

交易能力依据：[Binance官方REST原文](https://github.com/binance/binance-spot-api-docs/blob/master/rest-api.md)、[用户流](https://github.com/binance/binance-spot-api-docs/blob/master/user-data-stream.md)、[过滤器](https://github.com/binance/binance-spot-api-docs/blob/master/filters.md)、[费用](https://github.com/binance/binance-spot-api-docs/blob/master/faqs/commission_faq.md)、[STP](https://github.com/binance/binance-spot-api-docs/blob/master/faqs/stp_faq.md)。公开查询不等于真实账户能力实测；没有调用任何私有或试单接口。

本稿与[PORTFOLIO](PORTFOLIO.md)及四份跨层P2-02增补联合送审；P1既定15条依赖和技术正文、P2-01已验收合同正文保持。N1物理出口／线程暂停／客户端行为、N2精度及数据库故障、P1依赖兼容／Redis必要性／Market预算／前端性能均未实测。完成本批文档后停止于独立审核，不启动P2-03、代码、main或真实交易。
