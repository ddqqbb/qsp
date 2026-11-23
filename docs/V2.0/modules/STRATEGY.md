# QSP V2｜Strategy 策略模块规格

> **文档 ID：V2-STRATEGY｜修订：r02｜状态：CONFIRMED（P1-02 Human验收通过）。**
> P1-02；基线 `0c7b3e6f94f8551b7598a4c6960db75fef9fd60e`，产品来源 Strategy r06。时间、固定行情、正式轮外部行为及候选接收前置合同唯一见 [MARKET-DECISION](../contracts/MARKET-DECISION.md)，架构遵循已获Human验收的 [SYSTEM](../architecture/SYSTEM.md)。本文完成策略内部实现合同；不是代码、数据库或真实账户验收。
> **审核状态接续：**Human已正式接受准确提交`b7501610d49196d283b8514e52cbd4f2e3b159ca`上的P1-02独立复审结论`PASS_WITH_NOTES`并批准记录Human PASS。本次仅更新状态及验收引用，r02技术正文不变；不代表整个P1完成或实现验证通过。

<a id="overview"></a>
## 1. 一页概览

Strategy 管理策略内容和固定版本，计算 EMA／SMA、S01／S03／S08、买入组合及六类机会，按份额判断固定／浮动止盈，可靠保存全部正式判断与自身必要状态。它不下单、不核对账户、不另算资金／持仓账本，也不建设第二模拟引擎。

| 用户流程 | 对应实现 |
| --- | --- |
| 新建／复制 → 编辑 → 手动保存及检查 | [版本与操作](#versions)，新建禁用、无关键交易默认值 |
| 查看实际影响 → 本人确认应用 | 固定内容、评估边界整体生效；保存不应用，应用不启动 |
| 自动正式评估 | [算法](#indicators)、[组合](#groups)、[机会](#opportunity)、[逐份额退出](#exits) |
| 查看当时判断／状态与异常 | [API及页面](#api)，查询既有记录，不以新配置重算历史 |
| 停止／重启后接续 | [保存及恢复](#persistence)、[状态接续](#continuity)，保留可信事实，不补旧交易 |

只允许业务代码依赖 Market、Portfolio 的公开接口。Trading／Backtest／Shadow 调用 Strategy 提供的接口并传入执行事实 DTO；Strategy 不导入 Trading／Account 类型，不读取其私有仓储。配置可复用计算语义，实盘、Shadow、各Backtest运行使用独立稳定scope；跨用途复制规则形成独立策略，不复制经济状态或授权。

```mermaid
flowchart TD
    V["固定策略版本与本轮输入"] --> I["必要指标／信号计算一次"]
    I --> E["各旧份额推进峰值及退出判断"]
    E --> B["买入信号 → 机会 → 共同保护"]
    B --> S["全体决策＋状态＋候选原子保存"]
    S --> Q{"原提交已核实？"}
    Q -->|是| R["只读查询／交接候选"]
    Q -->|否| U["原轮核查，保护新动作"]
```

<a id="versions"></a>
## 2. 策略、草稿和版本操作

### 2.1 内容与状态

`Strategy` 有稳定strategyId、purpose、name、description、managementState和revision。名称必填、单行，去首尾空白后为1～80个Unicode码点；说明可空、最多2000个Unicode码点。保存／展示保留填写的大小写和内部空格；查重键只去首尾空白并将英文字母A–Z映射为a–z，内部空格不折叠，不增加Unicode全局大小写折叠、正规化或其他等价规则。本地所有保留策略的当前名称唯一，归档仍占名，历史旧名称不单独占名；后端以同事务查重及数据库唯一约束处理并发，冲突明确返回NAME_CONFLICT，不自动追加后缀或改名。

新建为DISABLED且不运行，无资金分配。ENABLED只允许方案参与新买入条件，仍需运行和执行许可；DISABLED限制新增买入，不停止旧仓和既有订单处理。ARCHIVED须无活动依赖，恢复为DISABLED；归档只读，改名须先恢复。历史版本无总量配额、不自动删除，固定版本无手动删除入口。

每策略最多一个可编辑DRAFT。未保存表单只在会话内存，离开提示未保存；不自动落浏览器存储、不承诺崩溃恢复。合法结构但配置不完整／语义错误可手动保存并返回检查问题，不能应用；未知schema、未知类型、无法解释字段结构拒绝保存并保留原内容，不静默删字段／补默认。已放弃稿为ABANDONED只读，放弃成功才释放名额，不恢复编辑或作为复制源。

strategyId是档案身份；`versionNo`是草稿创建时分配的业务版本号：首稿v1，此后每次新建／克隆新草稿按该策略上次已分配号码递增。反复保存同稿、内容校验、固定及放弃均不重新编号；已分配号不复用、不重排，允许失败／放弃造成缺号。复制为新策略使用新strategyId及独立编号空间，首稿仍为v1。最新号不代表当前生效。

每次保存形成不可变 `SavedContent(contentId,contentRevision)`，草稿指针引用最新内容修订；同一业务版本可有多次保存修订。固定版本继承源稿的versionNo并引用准确SavedContent；自动固定成功后源稿不再可编辑，释放活动DRAFT名额，后续编辑须新建下一编号的草稿。放弃稿保留原号及内容，不占活动名额；不会因此恢复手动冻结入口。校验记录绑定 contentHash、schemaRevision、componentRevision、程序校验依据修订；内容或依据变化必须重检，检查通过不证明行情足够、可交易或盈利。

### 2.2 配置结构及合法性

| 配置对象 | 必需字段与检查 |
| --- | --- |
| 策略内容 | schemaRevision、purpose、signalTree、opportunityMode（明确ENABLED/DISABLED）、opportunityTree、exitMode（FIXED/TRAILING二选一）、对应参数；不预选关键模式、周期、权重或阈值 |
| S01项 | itemId、enabled、两条MA绑定（type=EMA/SMA、N正整数、priceField=OPEN/HIGH/LOW/CLOSE，默认CLOSE）、位置；不硬编码相同算法，保留四种搭配 |
| S03项 | itemId、enabled、所选15m根位置；不配置ROC、涨幅、穿越或额外阈值 |
| S08项 | itemId、enabled、位置、thresholdPercent（十进制，0≤值≤100，用户填写）；0阈值也不使零分母有效 |
| 位置 | FORMING当前根、CLOSED_OFFSET(k)，k为非负整数、0为最近应完成根；按时间网格定位，不按“第k条可用数据”跳缺口。当前根无合法前缀即未知 |
| 信号树 | AND/OR/WEIGHTED节点、稳定节点ID、活动子成员；按§4检查权重／必选作用域；无环、无悬空引用；空活动信号组检查不通过 |
| 机会树 | ENABLED时非空，仅六类叶及AND/OR嵌套；DISABLED必须明确；每项参数按§5，不以空树暗示关闭 |
| 止盈参数 | §6规定金额／收益率单位及关系；FIXED不能残留活动TRAILING或自定义卖出树，反之亦然；未知退出类型结构拒绝 |

S01的“短／长”是用户两条绑定的位置名称，首版不新增实验周期默认或来源未规定的周期上限／类型同一限制；N至少1。资源不能满足某大N时明确资源不足，不暗减周期。两条必须同品种、15m和对应位置，各自允许已确认OHLC字段。运行评估间隔、固定买入预算和组容量由相应运行／Portfolio设置提供，策略不复制配置中心。只计算活动依赖；停用内容保留可读但不参与权重，不允许通过临时忽略未知活动项放行。

### 2.3 保存、复制与应用协议

所有写操作携 `operationId（客户端提交前生成）+operationKind+payloadHash+expectedRevision`。同键同内容返回原操作，异内容409；先在所属档案／草稿锁下查原操作及未结结果，再核修订、活动名额和发号。每策略持久维护lastAllocatedVersionNo，分配、草稿登记与操作回执同事务保护；重放／未知恢复只查原稿原号，不再次发号。禁止业务成功却缺可查询结果。新建／跨策略复制的档案＋首稿v1整体成功；同稿保存的内容修订＋草稿指针＋检查结果整体成功且versionNo不变；放弃＋释放活动草稿唯一约束整体成功。唯一约束同时保护当前名称、策略内业务号及最多一个活动DRAFT；未提交事务中仅计算而未持久分配的候选号不算已分配，已持久分配号即使操作后来失败也不得回收。

固定源复制支持：固定可读可操作版本，或准确保存且检查通过的草稿修订。后一种在同一操作中先自动固定源稿及原业务号，再建同策略下一编号新稿或跨策略新禁用档案＋首稿v1；源修订必须匹配，不自动拿随后修改的稿。同策略复制该活动源稿时，固定源稿释放名额与新稿创建原子完成；目标另有活动稿则返回ACTIVE_DRAFT_EXISTS，不能隐式丢弃它。跨用途只复制规则并验证目标用途，不复制订单、资金、持仓、计数、峰值、运行开关或测试资格。

应用由运行入口组织：取得准确内容检查及实际持仓／保留委托影响摘要 → 本人确认该摘要及版本 → Strategy登记待应用版本 → 在无活动正式轮的边界，以scope行锁整体切换版本及兼容状态。预览携 `previewId、contentHash、scopeRevision、factRevisions、impactHash`；确认时依据变化返回IMPACT_CHANGED并重看摘要，不逐字段弹窗。Strategy不直接调用Trading，运行入口负责传入其公开事实并实施执行侧保护。未来P2补齐应用与真正发送之间的并发栅栏；本批的Strategy切换不得留下半份新规则／新峰值状态。

固定版本、pendingApplication、operation回执同事务登记；边界应用的currentVersion、applicationRevision、状态转换及APPLIED回执同事务成功。遇到未核正式轮先查原轮，不越过它切版；真正切换前重新核兼容依据，失效保留旧版本并明确失败／待处理。等待期间不声称已生效。取消未生效应用只改变尚未应用的请求，不能回滚已经生效的事实；回退旧版本也走检查与确认，不撤销真实成交。

实盘允许在上述边界切换，应用不启动或解除停止；Shadow本场固定版本，拒绝场内应用／待应用；Backtest、比较、滚动批次固定启动内容，编辑只作用后续任务。档案名称／说明变化不触发规则应用或撤单，禁用不等于归档。

### 2.4 操作未知与只读比较

超时先查原operationId，不能当失败换键创建。后端同档案／草稿写锁和持久未结操作阻止第二个替代写入；数据库不可用时显示待核，保留页面提交时内容。恢复取得同一行锁并等待原事务终结后才判断结果；新建操作没有既有档案行时，用operationId的事务级串行锁及唯一约束防止并发重复，业务与回执仍原子。迟到旧回执只关联原操作，不覆盖后来未保存表单。未登记、引用丢失／过期或读取不到不等于没执行；不能猜成功或换名重建。

已登记近期操作终态自权威完成时刻至少30天可发现，进行中／未知持续可定位，较长恢复窗口同步延长查询保证；幂等身份不能在操作仍可能恢复时复用。列表游标默认／上限20条。一轮只读自动观察最多60秒／5次含即时首查，后续最短间隔5/10/15/20秒从前次请求结束计；仅一个观察对象／一个在途请求。终态、离页、后台、离线、取消或预算到限停止，遵守Retry-After，不自动续轮／补写。原操作查询不是正式判断删除政策；固定内容和正式记录长期保留。

比较输入是同／跨策略两份**合法已保存修订**（含合法已保存草稿），绑定准确contentId/hash，不接受未保存或已放弃稿。输出changedPaths、old/new值及单位、语义变动原因，先列变化项再按需展开完整树。按组类型、父子关系、活动成员、必选作用域、参数／权重比较；JSON键排序、无语义的AND/OR成员排列、节点重命名不误报算法变化，权重与成员绑定不能排序丢失。比较不应用、不合并、不排名；无自动优化、冲突解决工作台或复杂可视化编辑器。

<a id="indicators"></a>
## 3. EMA／SMA与三个信号

### 3.1 数值与初始化

输入原始十进制不经double；派生除法／递推采用固定 `decimal-r01=34位有效数字、HALF_EVEN`，运算顺序写入componentRevision，持久保存实际计算值。页面舍入不参与比较，无额外容差。有限十进制加减乘精确执行；SMA和seed先精确求和再一次按34位除法；EMA的α先按34位除法固定，1−α精确，两乘积及和精确后最终一次34位舍入。S08门槛强制以`takerQuote×100≥quote×thresholdPercent`精确交叉相乘，显示比例另作上述除法。溢出／无法表示是CALCULATION_ERROR，不返回0。此为本批普通数值实现选择，尚须边界向量验证，不声称与所有软件逐位相同。

EMA：`α=2/(N+1)`；合法起点后的首N个**连续有效位置**所选价格均值为种子，之后 `EMA_t=α*x_t+(1−α)*EMA_(t−1)`。SMA：所选位置及前N−1根的算术均值。少于N个为UNKNOWN/INSUFFICIENT_RANGE；范围内缺根／字段无效是UNKNOWN/GAP等，不跳过缺根凑N。根数N为配置，无额外预热。

初始化起点、源序列范围、价格字段、N、已完成根位置、种子样本数和值都是可解释状态。第一次可形成临时种子时，使用N−1个连续完成根＋当前合法形成值；该临时种子不写入完成历史，只有完成后才正式推进。无足够前序输入时不把当前临时值当已初始化。

### 3.2 一根只推进一次

指标实例键含scope、算法／参数／字段／位置语义；同轮相同语义可复用，跨scope不共享可变状态。区分 `completedAccumulator(lastClosedRoot,seedCount,EMA或SMA尾窗摘要)` 与当前根临时结果。每次形成值从对应完成态重新算；绝不以上次形成结果作历史。CLOSED输入按相邻根顺序推进，已处理根的重复完成只核内容一致，不再递推；相同已完成身份异内容产生冲突，不改历史正式结果。

SMA保存当前所需尾部窗口／和与位置；EMA连续运行保存完成递推缓存并按新增根增量更新。所有本轮实际使用的前态、后态、算法和最后推进根写入正式依据；可重建累计缓存不另变成永久指标事实仓库。全程序重启清可重建缓存，按当前合法需求重建并记录新calculationEpoch／实际起点；不能清浮动追踪、真实事实计数或正式依据。连续运行跨日不重新seed；不同重建起点不承诺逐点相同。已有历史归档不完整时限制受影响计算，不绕缺口重置seed假装连续。

### 3.3 信号定义

| 信号 | 计算与判定 | 未知及禁止 |
| --- | --- | --- |
| S01 | 同位置两条合法EMA/SMA值，`short>long`为TRUE，相等FALSE；四种类型组合保留 | 任必要均线未知则UNKNOWN；不加金叉、趋势、距离、连续N根、每根触发一次 |
| S03 | 所选根形成中有效current price或已完成final close，严格大于**时间相邻前根CLOSED close** | 前根键必须 `selected.open−900秒`；缺失UNKNOWN/MISSING_ADJACENT，不跨缺口、不用本根open／15秒前值／ROC |
| S08 | 同根同版本 `takerBuyQuote/quoteVolume≥thresholdPercent/100` | 分母0、字段缺失或质量无效UNKNOWN；不用BTC量／笔数比，不跨根、不平均细秒比例、不沿用旧值 |

S08形成中采用可知累计前缀，完成态采用终值；累计内容与秒聚合由Market按共同合同提供，Strategy只算比值。三信号都是当前状态，不需要专用前次事件状态；持续TRUE可在后续机会通过时复买，不要求先FALSE再TRUE。无关买入信号不足不阻可信旧仓退出，公共输入失效也不能OR绕过。

<a id="groups"></a>
## 4. 买入组合与解释

总关系固定为 `SignalGroup AND OpportunityGroup AND CommonProtection`。信号树支持AND/OR/WEIGHTED及必要嵌套，机会树仅AND/OR，不能任意混排两层。必选用所属全局／分支AND表达，不在同作用域同时计权；父组不能通过子组排序改变作用域。

| 组 | 唯一计算语义 |
| --- | --- |
| AND | 任一FALSE→FALSE；全部TRUE→TRUE；其余UNKNOWN |
| OR | 任一TRUE→TRUE；全部FALSE→FALSE；其余UNKNOWN |
| WEIGHTED | 活动w>0且合计100%，0<T≤100%；L=TRUE权重和，U=L+UNKNOWN权重；L≥T→TRUE，U<T→FALSE，其余UNKNOWN |

子组先算三态，再贡献父组分配的完整权重，不跨层混加；FALSE贡献0，无负权重／部分成立。删除、停用、移动后重检；不得因未知删活动项或把其余放大为100%。空买入组检查不通过，明确关闭机会层才返回该层NOT_APPLICABLE并按配置不施加机会门槛，不能关闭共同保护。

先计算必要有状态依赖一次，再只读组合，允许无状态求值优化但每个活动项的结果／未求值理由可解释且不漏必要推进。业务三态与diagnostics分开：UNKNOWN可因不足、无效、计算失败；FALSE不是异常替代。保存每节点输入引用、结果、L/U/T（适用时）、必选作用域及原因；无跨层“总胜率”，权重不决定买入预算。

<a id="facts"></a>
## 5. 机会控制与外部事实

### 5.1 输入身份和一致性

调用者在同一业务截取边界取得已提交公开快照，传入下列Strategy自有值类型。需要跨模块数据库一致读取时由已有运行调用方在同一PostgreSQL REPEATABLE READ只读事务快照（或等价共同快照令牌）中调用公开API，不能绕接口JOIN私表。快照附可靠覆盖和经济应用关联；无法证明执行事实已对应经济应用时标UNKNOWN/APPLICATION_PENDING，限制相关判断，而不是根据余额推断成功。P2细化读事务、修订对照与费用转换，但以下字段和缺证结果是本批接口要求。

| DTO | 必需事实；权威提供者 |
| --- | --- |
| `ExecutionFacts` | scope、factsRevision、asOf、coverage/unknownReasons；逻辑买入ID、firstFillAt、firstFillId、累计实际成交数量与price×qty和／VWAP、在途状态、剩余参考价及有效性、candidateId关联、人工冲突／原意图未知；Trading提供，调用者转换传入 |
| `ProposedBuyReference` | p（USDT/BTC）、kind、source、observedAt、acceptedAt、quoteRevision、validity/reasons及scope；LIVE用BEST_ASK，Backtest/Shadow用SIMULATION_SUBMISSION_REFERENCE（现行共同模拟模型的此前合法已知完成细根提交代理，附细根身份／模型修订／可知截止，不能预读后续目标秒close）。Trading真实／模拟公开准备能力由调用方转交；只作本轮机会参考，缺失UNKNOWN。真正提交前按各用途取当前合法参考再重核，不要求模拟有真实盘口 |
| `PositionFacts` | Portfolio快照ID/revision、逐管理份额ID、逻辑买入ID、实际可用/锁定/占用数量、剩余成本、原买入预算、economicBasisRevision、费用清晰度及来源关联；Portfolio公开读取 |
| `CapitalFacts` | 已核可周转本金、预算金额、可用预算组、预占关联、保护状态及修订；Portfolio提供，不含预期未到账回款 |
| `ExitQuote` | shareId、同一目标数量／成本口径、当前有效PriceEvidence、预计费用／净收入／P、收益率基数、validity、经济修订及前后basis可换算说明；Portfolio计算，Strategy不重算经济账本 |
| `ControlFacts` | 运行用途／稳定scope、控制代次、允许评估／新增动作、当前版本、锁定／账户及订单共同保护结果及理由；实际运行者转交，Strategy不代替Account核对 |

执行输入是**供判断引用的只读证据**。Strategy必要计数投影仅有scope、已接纳事实身份／修订及对应时间窗计数，不保存第二套成交、持仓或资金事实。首次成交根据真实发生时间归属，后续partial不再计；事实更正依权威新修订修正派生状态，不能靠再次消费消息加一。跨日／重启／换方案／技术任务ID变化仍关联同一实盘scope；模拟各场独立。

<a id="opportunity"></a>
### 5.2 六类规则与端点

以下端点是本批普通实施细化，保证一致和可测试；参数由用户填写，不沿用研究默认。`now`取本轮业务evaluationAt；拟买价必须为当前有效参考，资金预算由Portfolio固定。`pending`是有效且尚未首次成交的其他逻辑买入；未知结果另触发共同保护。每轮至多一个拟新增逻辑买入。

| 控制／参数 | TRUE条件与必要事实 |
| --- | --- |
| 冷却 duration>0 | 无其他pending，且无历史首次成交或 `now−最近firstFillAt≥duration`；存在pending则FALSE/WAIT_FIRST_FILL，包含待提交／待确认。核实无成交结束不造起点；部分成交不重启冷却 |
| K线间隔 bars≥1整数 | 无历史首次成交或 `bucket(now)−bucket(最近firstFillAt)≥bars`，bucket由15m根网格求得；不是等待bars×15分钟 |
| 每根次数 max≥1整数 | 取“当前桶首次成交logicalBuyId集合 ∪ 有效未首成交占位集合 ∪ 本笔稳定身份”的基数≤max；本笔尚无logicalBuyId用candidateId，已有绑定映射到同一身份，始终恰计一次。占位不是已成交历史 |
| 滚动N分钟次数 N>0、max≥1 | 取“首次成交位于 `(now−N分钟,now]` 的logicalBuyId集合 ∪ 有效未首成交占位 ∪ 本笔”的去重基数≤max；身份映射同上，左端排除、右端包含，不整点归零 |
| 最小价格间隔 U>0，单位USDT/BTC | 拟买价p对所有相关参考分别满足 `abs(p−reference)≥U`；相关为尚有持仓的逻辑买入VWAP及有效未成交部分参考。部分成交有两个参考必须都过 |
| 附近持仓数 radius≥0，max≥1整数 | 任参考满足 `abs(p−reference)≤radius` 即该逻辑买入在附近；取附近“有持仓／有效在途logicalBuyId集合 ∪ 本笔”的去重基数≤max，本笔绑定已有占位只计一次。单位是逻辑买入位置数，不是BTC量；数量／占用事实用来判断位置是否仍存在 |

未知必要时间、数量、参考价或覆盖返回UNKNOWN并具体定位。价差用累计实际成交的 `Σ(price×qty)/Σqty`，不是扣费成本或账户均价；Portfolio提供真实剩余量判断是否仍有持仓。部分卖出不改原VWAP，新增买入fill更新它；持仓已卖完但买单仍在途继续保护。价格两个参考同时检查，附近数同逻辑买入只算一次。

初检为新候选计一笔；提交前复核必须携原candidateId和真实已预占logicalBuyId关联，复用本笔占位：计数／附近集合中本笔始终计1而非0或2，冷却不把自己当“其他pending”，价格也不自撞；其他逻辑买入和共同保护全部检查。不得由客户端伪造同ID绕过。Strategy提供纯规则重检能力，实际预占和数量排他归Trading/Portfolio，P2定义原子接收及复核时序。

机会可明确停用，机会内OR仍合法；pending造成冷却FALSE不等于新增隐含全局未完单禁买。但账户／订单未知、资源不足、必要依据保存不明是共同保护，任何OR不能绕过。买入预算不足不自动缩小金额，信号权重不分配资金。

<a id="exits"></a>
## 6. 固定／浮动止盈及份额状态

### 6.1 统一经济输入

每套策略只选FIXED或TRAILING，自动退出必须净盈利，人工结算另由Trading/Portfolio处理。`P`是Portfolio提供的同一目标范围预计净收入扣剩余成本后的净利润，已计必要费用；未知费用不能假0。收益率基数为该份额对应实际成本，金额和收益率参数先转到同一范围再比较，转换依据随ExitQuote保存。

金额参数按 `配置的原整组金额×当前份额实际成本/原买入预算` 换算，T/A/D/F同口径；原预算不因新配置买入预算改变。收益率参数保持比例，乘当前对应成本得到金额；金额折算先精确乘、再按decimal-r01除一次，所有比较用计算值而非显示舍入；回吐r是净利润比例。Strategy记录所用转换参数／结果，Portfolio仍唯一成本／预计净利润权威。

### 6.2 两个模式

| 模式 | 计算与状态 |
| --- | --- |
| FIXED | `P≥T`，配置必须`T≥F>0`。未提交时不锁存“过去到过目标”；每轮重按当前P判断 |
| TRAILING 激活 | `0<F<A`；未激活且P≥A时激活并令H=P；随后同口径有效P更高才提高H，跌回A以下不取消激活 |
| 金额回撤 | D>0，line=`max(H−D,F)` |
| 比例回撤 | 0<r<100%，line=`max(H×(1−r),F)`；r是净利润回吐，不是币价跌幅或收益率差 |
| 浮动退出 | 先推进本轮激活／H，再算line；已激活且`F≤P≤line`为退出条件。P<F禁止自动退出，即使已跌穿line |

浮动回撤方式金额／比例二选一，不能将两套线混用。H仅随正式评估推进，默认15秒可配置，无独立高频观察；改变间隔不清激活／峰值。当前P无效、状态口径不明或不能保存时保护该份额，其他可信旧份额仍可判断。两次轮之间高点、整根high、停机期间历史均不能补入H；回测必须按相同历史评估点推进。

### 6.3 份额、部分成交与旧单

逐管理份额判断，不能混合成本、利润或锁定。旧仓候选只针对未被占用／锁定且经济事实可信的实际已有数量；未成交BTC不是持仓。已有自动退出／人工／未知数量由Trading/Portfolio保持排他，Strategy不能把相同剩余量再造有效卖出意图。同逻辑买入必要独立份额可分别判断，不为了多下单主动拆份额。

部分卖出后，Portfolio给出剩余成本／数量及可信basis转换。只有在单位成本、费用和报价定义可证明同比兼容时，H及金额参数按剩余范围换算；不得半份P对整份H。费用更正若不能给出可靠转换，标BASIS_UNPROVEN并限制该份额，不任意缩放／清零；能可靠换算则记录旧basis、新basis、转换证据与状态变化一次。已实现盈利不能为剩余份额自动亏损兜底。

同笔后续买入在尚未追踪／卖出前可按经济规则归并；已追踪／卖出后形成的新必要份额拥有新trackingEpoch，不继承形成前H。该划分不增加预算组或首次成交次数。普通策略改动不追改旧有效GTC，旧买单成交仍归原逻辑买入，新份额按当前适用规则接续。原委托保护真正失效后的受控撤单／核查由Trading负责，不因当前市价下降或新目标提高就自动撤改单。

<a id="persistence"></a>
## 7. 正式保存、唯一约束与提交未知

### 7.1 必需逻辑实体

下表为可实现的数据模型和约束，不创建SQL迁移。实体只属Strategy；以后PERSISTENCE可合并物理表但必须保持约束与事务。ID为不透明字符串／UUID，微秒／十进制遵循共同合同；hash只校验内容，不能替代正文。

| 实体 | 关键字段／关系／唯一约束 |
| --- | --- |
| Strategy／Draft／SavedContent／Version | strategyId稳定；当前nameKey在全部保留档案唯一（含归档），历史名称无独立占位；lastAllocatedVersionNo与草稿发号受同档案锁保护。`(strategyId,versionNo)`唯一标识一份草稿业务版本，固定Version继承同一号、不是第二次分配；每strategy最多一个活动draft的条件唯一约束。SavedContent的contentId／contentRevision标识不可变保存修订；固定Version引用准确内容、检查及来源。档案＋首稿v1原子创建 |
| Operation／Application | operationId唯一、kind/payloadHash、target、expectedRevision、结果引用／终结时间；待应用关联scope、固定版本、确认依据；结果与领域变更同事务 |
| StateScope | `(purpose,businessRunId)`唯一；currentVersion、applicationRevision、controlGeneration、scheduleRevision、stateRevision、nextRoundSeq、activeRoundId。是策略状态头，不是账户运行授权库 |
| EvaluationAttempt | `(scope,scheduleRevision,scheduledAt)`唯一、payloadHash、expectedControlGeneration、roundId或CANCELLED_NO_ROUND；登记及排他查无终结同用scope锁，迟到登记必须先检查此键 |
| EvaluationRound | roundId；`(scope,roundSeq)`唯一；固定时间、调度、版本、前序stateRevision、控制代次、expectedSubjects、inputEvidenceId、status、completionDigest、程序身份；同轮不能因改版本／重启产生另一身份 |
| RoundEvidence | `(roundId,evidenceKind)`唯一；INPUT部分在A保存不可变行情／质量／时间、源事实ID及已用数值、必要旧状态和指标种子／输入位置；CALCULATION部分在C新建不可变实际中间值／结果。两部分分别有摘要，C不修改A。大窗口只要求必要依据，不仅缓存引用 |
| Decision | `(roundId,subjectKind,subjectId)`唯一；subjectKind/subjectId均NOT NULL，BUY_SLOT用固定非空哨兵`BUY_SLOT`一项，每旧管理份额EXIT一项；CANDIDATE/HOLD/SKIP/ERROR、三态、原因、证据及stateDelta引用；轮内共享依据只存一份 |
| StrategyState／StateChange | scope＋stateKey唯一当前头、revision、semanticRevision、lastAppliedRound；状态变更不可变关联轮次。追踪带shareId、economicBasisRevision、trackingEpoch、active/H/observedAt/interruption；必要事实计数投影带来源修订／身份 |
| Candidate | candidateId与decisionId一对一唯一，引用COMMITTED轮；BUY每轮最多1，EXIT每份额最多1；保存输入前提，无订单／资金／已成交字段 |

正式轮状态：`PREPARED`（冻结已保存、未完成），`COMMITTED`（全部判断及允许状态变化已原子提交），`ABORTED`（明确未完成及原因）。未知提交是服务端／客户端**知识状态**UNRESOLVED，不能在不知道COMMIT结果时覆盖数据库轮状态。COMMITTED可包含局部ERROR／UNKNOWN而非全通过；没有候选的完整轮也必须保留。ABORTED保留原冻结依据及中断原因，逐subject记SKIP/INTERRUPTED，不冒充完成过计算。

### 7.2 保存顺序与锁

统一锁序：管理操作先档案／草稿行；正式轮及应用先StateScope行、再所属轮／状态。各流程不反向取锁；不得持scope写锁等待行情网络或调用外部交易所。跨模块完整锁序以后P2收口，本批Strategy写事务不修改Portfolio/Trading仓储。

**A：登记和冻结。** 调用者提供稳定调度请求键 `(scope,scheduleRevision,scheduledAt)`，数据库对该键唯一；同一实时实际轮采用同一个键重查，不能超时后更换scheduledAt当新轮。取得StateScope行锁，先查EvaluationAttempt：已关联轮返回原轮、CANCELLED_NO_ROUND拒绝；核请求expectedControlGeneration仍有效及无未解决activeRound、控制／版本修订和可用状态；同事务登记Attempt并关联所分配单调roundSeq与roundId，保存本轮不可变实际输入、期望subject集合和前序状态，设置activeRoundId，在同一事务提交。行情大窗口可先在内存固定，事务只落必要依据；若锁下前序修订已变则重新取得当前输入后再正式登记，不混旧输入新状态。登记本身的COMMIT回执未知也必须按原调度键／scope锁核查。

**B：纯计算。** 读取A已冻结内容及前态，产生所有subject决策、必要指标／计数／峰值delta和候选；不改数据库业务头，不下单，不消费消息。启用依赖一次计算，组合只读。确定局部错误生成对应ERROR及原因、依赖分支受限；无关状态可正常形成delta。共同前态不可证则整轮保护，无候选；不能把错误重新算成旧交易。

**C：一次提交。** 再取得同一StateScope行锁，核 `activeRoundId=原轮`、round=PREPARED、expected state/application/control revisions一致。逐项验证实际subject集合与expectedSubjects精确相等（无缺失、多余或重复）、输入引用完整、候选与合法决策一致、变化前提匹配；在**同一事务**写CALCULATION依据、所有Decision、StateChange及当前状态头、Candidate，写completionDigest/计数并置COMMITTED，推进stateRevision及清activeRoundId。最后提交；中途任一步失败整笔回滚，绝不先持久峰值后补决策、也不先通知候选。

不同调用者并发同调度键只能得到同round；相同身份异payload报ROUND_CONFLICT。完成后重查原结果，不重新计算或推进。前序／控制变化时C不可写半份结果，锁内终结原轮ABORTED＋受限原因；控制／应用变更本身在scope锁下使旧写前提失效。实时下一轮只在原轮提交或明确终结后按当前时点建立，不补错过时点。轮初scope只有一项activeRound，因此同运行无重叠轮。

**D：查询与交付。** 数据库确认COMMITTED、subject集合及digest、依据引用和对应状态变更完整后才公开候选；通知／SSE仅提示可查询。没有“内存算完直接发单”通道。候选身份、Trading接收唯一键和有效性严格执行 [共同合同 §4.3](../contracts/MARKET-DECISION.md#round)，Strategy不维护第二份消费／订单状态。

### 7.3 失败、未知与恢复判据

| 故障点 | 核查与恢复 |
| --- | --- |
| A之前未登记／登记未知 | 无持久轮不得计算后交付；按原调度键取得scope排他锁核查。查无则在同一恢复事务写Attempt=CANCELLED_NO_ROUND并推进控制代次，迟到A必须拒绝；见原轮则按其状态处理。数据库或锁不可用继续UNRESOLVED；不能保证故障期间记录本身已写，界面如实未核 |
| A成功、B异常 | 已知局部错误按全体决策协议记录；无法完成整轮则ABORTED留中断范围。确定计算错误不自动重跑旧评估补交易 |
| C写一半失败且已证回滚 | A仍PREPARED，当前峰值／计数未推进，候选不可见；同进程短暂保存错误可对原冻结结果最多一次受控提交重试，先证原事务终结且原前提仍有效，超界终结原轮，不换ID循环 |
| C可能COMMIT但回执丢失 | UNRESOLVED，禁止新依赖轮／候选交付；恢复事务取得**同一scope行锁**等待原事务结束，再读取原round、全部subject、证据与stateChange完整性；普通SELECT查无不算回滚证据 |
| 排他核查见完整COMMITTED | 返回原IDs／结果，状态不再推进。若已经过候选资格边界仅作历史查询；实时重启不重新发放旧未接收候选 |
| 排他核查只见PREPARED | 证明原最终事务未提交后，实时在恢复事务内将原轮ABORTED并提升控制代次，封住迟到旧C；当前恢复许可具备后新轮重新判断。可信历史回放可由Backtest要求在原位置按原输入继续同round，不重复经济效果，完整检查点协议归P3 |
| 见缺损／不一致COMMITTED | INTEGRITY_UNPROVEN，限制受影响scope，不“修补一行”或默认零状态；查正式来源，不能证明则保留问题，人工结算能力不由Strategy抹除 |
| 进程中断／数据库一直不可用 | 停止新动作，仍允许外层接收既成事实与展示保护；无法保存不伪称完整记录。恢复查原身份，持久PREPARED证明有未完成轮，未登记时只能标故障／观察缺段，不捏造所有缺失判断 |

核查读必须在成功取得排他锁之后获得新可见视图；锁等待超时仍UNRESOLVED，不能主动释放未知占用或换scope解锁。已ABORTED、CANCELLED_NO_ROUND或新controlGeneration使迟到旧请求CAS失败。这里用PostgreSQL锁与唯一约束建立原事务已终结判据，仍需真实数据库故障测试，不能用mock证明。

### 7.4 正式证据与临时状态

全部正式轮及全部subject决策含无动作／失败长期保存，不抽样、不仅留成交、不自动清理。原结果不可变，更正记录来源及关联，不用今天算法覆盖过去。已参与判断的指标／信号／组合及必要原始值完整保留，同轮共享内容允许一份多引用；hash／来源ID不能代替实际用值。未另存数据集仍须保存这些依据；不要求永久保存每次完整行情窗口以支持任意重算。

可回收指标缓存与正式delta证据分开：缓存是快速计算手段，正式记录解释当时结果；可信计数投影、激活、H、原预算basis不能当缓存删。正式记录写失败保护新动作，但不得阻断Trading接收已发生事实或把日志当交易依据。

<a id="continuity"></a>
## 8. 启停、变更与观察中断

| 场景 | 策略状态责任 |
| --- | --- |
| 禁用／停买 | 不新买；旧仓仍按可信状态管理，订单回报继续，不能清计数／峰值 |
| 主动暂停／停止 | 由运行入口暂停新增自动动作，Strategy结束／核查活动轮并保留状态；普通重连不解除控制。撤单／保留单规则属Trading，Strategy不执行 |
| 重启未改规则 | 清可重建指标缓存并按当前需求重建；接续可靠首成交计数、激活、H和basis，标观察中断。实盘核清及本人恢复确认由运行入口组织 |
| 当前观察中断 | 已知H保留，恢复后有效当前P可提高H或满足当前退出；不补停机历史／整根high。观察中断不是永久禁用浮动止盈 |
| 状态缺失／basis不明 | 限制对应自动动作，不能当“未激活”或从当前P重建；无关可信份额不必一起失效 |
| 名称／说明／未应用草稿 | 不改变执行版本、追踪或旧委托 |
| 改买入／机会 | 真实历史继续使用，旧仓退出状态不重置 |
| 兼容浮动参数 | 保留激活和同口径H，提高A不取消已激活；修改评估间隔也不清H |
| 固定→浮动 | 确认应用边界建立新trackingEpoch，从生效后合法观察激活，不导入旧高点 |
| 浮动→固定 | 原追踪阶段明确结束并保留，不因跌价自动切模式 |
| 解锁／部分卖出／补费 | 先取得可靠数量／费用／basis转换，可信兼容才接续；旧budget不随新买入配置变化，新份额不继承旧峰值 |
| Shadow／Backtest | Shadow本场始终固定版本，可信原状态按其运行控制恢复；Backtest回到可信历史位置，不能按墙钟续算，不可信需明确新运行重跑 |

切版只调整Strategy自身可证明兼容状态，不能回滚真实成交或成功撤单；原有效委托仍由Trading管理，新规则只判断未占用份额。仍需核查的真实请求不能因为旧候选失效而变成可重发。自动亏损止损、超时亏损退出、自定义卖出信号组、任意输入峰值的修复入口均不提供。

<a id="api"></a>
## 9. 公开接口、页面与实时输出

### 9.1 应用服务和HTTP

同进程公开接口为 `StrategyCatalog`（内容／版本操作）、`StrategyEvaluation`（冻结、计算提交、原轮查询、纯规则复核）、`StrategyQuery`（记录与状态）。DTO归Strategy，控制器不能直接操作私有仓储。真实／模拟入口按scope及purpose校验；用户可见查询不能通过传另一个scope读出并覆盖当前状态。

每个写请求带operationId、expectedRevision和明确目标，响应含operationId、status、resultRefs、currentRevision、statusUrl及validationIssues。202只代表待处理／待应用，200/201成功必须实际持久可证；unknown返回原引用和QUERY_ORIGINAL指引，不在错误体鼓励新键重发。十进制与微秒为字符串，NULL必须带缺失原因，不能0代替。

| REST／公开能力 | 必需请求与结果 |
| --- | --- |
| `POST /api/v2/strategies` | purpose/name/description＋操作键；返回strategyId、draftId、versionNo=1、已保存初始内容及其contentRevision、DISABLED |
| `GET /api/v2/strategies`、`GET /{id}` | 用途／管理状态过滤、游标；名称／修订／草稿／生效与待应用引用；列表默认20、上限100，不扫描所有历史 |
| `PATCH /api/v2/strategies/{id}` | name/description、operationId、expectedRevision；归档档案先恢复；按§2.1规则原子查重、编辑当前名称与回执，释放旧当前名但保留历史；不应用规则、不撤单、不改变追踪 |
| `POST /{id}/drafts`、`PUT /{id}/drafts/{draftId}` | 来源固定版本或新内容、准确源／目标修订；POST创建新稿分配下一versionNo，PUT保存同稿保持versionNo、增加不可变内容修订；返回draftId、versionNo、savedContentId、contentRevision、hash、合法性和逐路径问题 |
| `POST /{id}/drafts/{draftId}/abandon` | 本人明确放弃＋expectedRevision；返回ABANDONED及原操作，不删除历史 |
| `POST /{id}/copies` | sourceContentRef/revision、目标同策略或新档案及用途；自动固定合法源后整体复制；无活动草稿名额则明确冲突 |
| `POST /{id}/enable`、`disable`、`archive`、`restore` | 档案修订及操作键；归档返回活动依赖阻断，restore只回DISABLED |
| `GET /{id}/versions`、`GET /{id}/contents/{contentId}` | 固定版本／已保存修订的versionNo、contentRevision、内容、来源、程序／检查依据、时间线；业务号与保存修订分列，不能把当前配置补旧缺失 |
| `POST /api/v2/strategy-comparisons` | left/right准确合法保存修订；只读返回changes，完整详情分页／按路径展开；无应用副作用 |
| `POST /api/v2/strategy-applications/preview` | scope、准确内容ref、当前事实修订（由运行入口服务端取得）；返回previewId、影响、兼容结果、待核及摘要hash |
| `POST /api/v2/strategy-applications` | previewId/hash、本人确认、operationId；返回PENDING/APPLIED/REJECTED和准确版本；Shadow场内返回FIXED_RUN_VERSION |
| `GET /api/v2/strategy-operations/{operationId}`、`GET /strategy-operations` | 原操作状态／精确结果，近期查询按§2.4，不以404/空列表推断失败 |
| `GET /api/v2/strategy-runs/{scope}/evaluations`、`.../{roundId}` | 游标默认20／上限100、时间范围和结果过滤；返回当时版本、输入、全部decision及原因，详情按subject有界分页 |
| `GET /api/v2/strategy-runs/{scope}/state` | 当前策略修订、必要计数、每份额激活/H/basis/观察中断、受限及原操作引用；分页不漏未知项 |
| 内部 `evaluate/resolveRound/queryCandidates/checkCandidate/recheckOpportunity` | 仅被授权运行调用方使用；请求含稳定scope／调度键／事实修订，返回原round及候选资格；不为用户提供“点一下重算旧轮并交易”的HTTP入口 |

错误至少有：400 UNKNOWN_SCHEMA/INVALID_STRUCTURE；422 VALIDATION_FAILED（阻固定／应用，不阻可识别草稿保存）；409 NAME_CONFLICT/REVISION_CONFLICT/OPERATION_KEY_CONFLICT/ACTIVE_DRAFT_EXISTS/IMPACT_CHANGED/ROUND_CONFLICT/STALE_CANDIDATE；423 STATE_UNRESOLVED/INTEGRITY_UNPROVEN；503 STORAGE_UNAVAILABLE/INPUT_UNAVAILABLE。正文含affectedPaths/subjects、原操作／轮引用、可核查恢复条件；字段局部UNKNOWN记录在合法正式结果内，不用HTTP失败丢弃全轮。

### 9.2 页面操作语义

策略列表显示用途、启禁用／归档、当前生效和待应用版本；新建／复制进入单草稿编辑。编辑器只提供首版三个信号、两种均线、完整买入树、六类机会及固定／浮动；必填关键选择显式留空，CLOSE和15秒等已有默认保留。未保存、保存中、已保存但检查不通过、检查通过、固定、生效、待应用、冲突及待核分开显示；保留用户输入，不自动覆盖／合并冲突。

应用摘要展示实际配置变化、规则对旧仓的影响、保留委托、锁定与状态兼容限制和运行状态，本人确认一次整体应用。保存／启用／查看不会发起实盘运行。历史查询与比较只读，错误和状态取自原正式记录；执行拒绝、委托、成交关联由Trading查询，不能把候选或条件TRUE标为“已买入”。

当前运行页能查看逐份额旧basis／新basis、激活、H、观察时间、中断与受限原因；策略不提供另一个人工下单入口。提交未知时优先原操作查询与已确认的有界观察，恢复当前事实后按原流程继续，不能把“再次确认”做成盲重发。

### 9.3 实时判断输出与SSE

`GET /api/v2/strategy-runs/{scope}/evaluation-events` 只推已合法COMMITTED的roundId／版本提示及必要保护状态，不推未保存候选作为执行命令。默认关闭展示；开启先查本运行最新合法正式轮，再接新完成提示读取原记录；无合法记录如实显示。事件以roundId去重，先订阅有界提示再查最新，处理竞态时只追加尚未展示的当前合法轮；重连重新取当前态，不要求补印所有漏掉轮次。

展示按完整评估块：时间／scope／版本、已启用S01/S03/S08及指标、组合上下界、六类机会、逐份额退出、最终结果及原因。不开启不持续格式化／缓存文本；开启不触发计算、计数或H变化，不计算未启用组件。最近约200行，按完整块淘汰；单块超过预算时显示有界摘要＋原轮详情链接，不截断一条判断制造半结果。慢消费者队列有界，溢出丢临时提示并读取最新，不能拖慢接收／正式提交。

关闭立即解绑展示订阅、停止追加，关页释放缓存，重开从当前最新合法判断继续；关闭期间不补印。进程重启清两类临时日志不清正式记录／未决；独立关键事件沿COMMON约8MiB进程预算，非30天保留。保存失败／待核保护可展示状态提示，但不能伪装成已完成合法轮或证明候选可交付。

<a id="verification"></a>
## 10. 数值夹具、故障设计与覆盖

以下数值仅是可重复测试输入，不是产品默认，均未执行代码测试。测试需分别验证计算值、状态前后、正式记录及禁止副作用。

| 用例／级别 | 固定输入、操作及准确预期 |
| --- | --- |
| R1 名称／并发 | 保留Alpha后创建alpha或` Alpha `均NAME_CONFLICT；保存Alpha大小写不变。`Al pha`与`Al  pha`不同；纯空白／含换行拒绝；80个补充平面字符按80码点接受、81个拒绝；说明2000／2001码点分别接受／拒绝。不额外合并非英文大小写或Unicode等价形式；并发相同nameKey最多一个成功 |
| R1 名称历史 | Alpha归档后仍占名且不可直接改名；恢复DISABLED后将当前名改为Beta，Alpha可被新策略使用，历史Alpha记录保留且不独立占名；不会自动变成Alpha-2 |
| R1 编号／内容修订 | 新策略v1连续保存10次仍v1、保存修订各自可定位；分别固定或放弃v1后新稿v2；放弃v2后新稿v3；固定／放弃／校验不另发号。跨策略复制首稿为新策略v1；同策略自动固定活动v1并复制原子得到固定v1＋唯一活动v2 |
| R1 编号／原操作恢复 | 两个并发新稿最多一个活动DRAFT；同operationId同内容重放返回原draftId／versionNo，异内容冲突。提交成功丢回执及原事务尚持锁两分支均按原操作排他核查，不能以普通查无再发号／建第二稿；已持久分配号即使失败也不复用，缺号不重排 |
| RD-01 单元 | 允许起点后完成价10/12/14/16/18，N3/N5：SMA3=(14+16+18)/3=16，SMA5=14；EMA3种子12→14→16，EMA5种子14；四种绑定S01均TRUE。仅10/12为UNKNOWN；五个10相等FALSE |
| RD-01 形成／完成 | 从上述完成态，同形成20：EMA3=0.5×20+0.5×16=18，EMA5=(1/3)×20+(2/3)×14=16；改14则15/14；14完成只推进一次，重复不变；下一17得16/15。不得在20临时值上继续算14 |
| RD-02 单元 | 前根 `[10:00,10:15)` close100，当前101/100/99→TRUE/FALSE/FALSE；删正确前根只留09:45 close99→UNKNOWN/MISSING_ADJACENT，不额外预热或跨缺口 |
| RD-03 契约 | 两秒takerQuote/quote=80/100、10/20；总90/120=75%，阈值75%为TRUE；重复第二秒不变；不能平均(80%+50%)/2=65%。零分母／缺分子UNKNOWN，未来秒不参与 |
| RD-04 单元 | T60%，(L,未知权重)=(70,30)/(40,30)/(40,20)/(40,10)/(60,20)→TRUE/UNKNOWN/UNKNOWN/FALSE/TRUE；U=T仍未知。TRUE子组AND未知必选→UNKNOWN；局部OR通过但共同订单未知仍不得候选 |
| 六机会端点 | 最后首成交12:00:10，冷却30s：12:00:39 FALSE、40 TRUE；12:00:25同单partial不重启。12:14:59首成交、12:15:00桶差1满足bars1；不能要求再等15分钟 |
| 次数与自身占位 | max2、当前桶1个已首成交＋1个他单未首成交占位，拟新增1→3为FALSE；max1且仅本笔pending复核为1；max1且他笔已首成交＋本笔pending为2，拒绝，不能漏掉自己。滚动10分钟在12:10时，12:00:00首成交在左端排除，12:00:00.000001包含 |
| 双参考／附近 | fills100×1BTC、110×1BTC→VWAP105，剩余在途价120；拟价122、U10，对105差17通过、对120差2失败。radius20/max2时该逻辑买入只计1，加新笔为2；缺在途参考为UNKNOWN |
| L16-01 固定 | 同范围T10/F2 USDT，P10候选；未提交下一轮P9不再合格，不能锁存前轮条件；P<0禁止自动卖 |
| L16-01 浮动 | A20/F5/D10 USDT，P19→20→35→25：未激活→H20→H35→line25且P25可退出。H35、r20%→line28，P28可、P29不可；P4低于F禁止 |
| 份额转换 | 原预算1000，金额参数T20/A30/D10/F5，成本400→8/12/4/2；H16的份额可靠同比卖半，成本200→4/6/2/1且H8。没有可靠basis转换不得机械缩放，新份额不得继承H16 |
| RD-05 顺序 | 旧份额A/B均可退出，轮初本金1000、预算1000，两个信号分支TRUE，轮中另回款500：A/B各一决策＋一个BUY，BUY只依据原1000；新500后轮才用，新买份额本轮不退出 |
| RD-05 原子性 | 在C写A后、B／BUY／状态前注入数据库错误：所有C写回滚，H和计数不变、无公开候选；PREPARED证据仍可定位，不能部分成功 |
| RD-05 并发／未知 | 同调度键两调用；C提交成功丢回执；另分支原事务仍持scope锁：最终一轮／原IDs／状态推进一次，待核期间不交付；锁等待期间普通查无不得当回滚 |
| 登记迟到故障 | A请求尚未取得锁，恢复排他查无后写CANCELLED_NO_ROUND并推进代次，随后原A到达：不得登记旧轮。多次原键查询返回同终结结果，不新增候选 |
| RD-05 接收重投 | Trading已用candidateId建立原意图但回执丢失，重新查询／接收：同键只得原意图；切版／暂停／目标量变更后未提交候选失效，原记录不改。外部发单故障另由P2验收 |
| 恢复状态 | 可信激活H120，中断后当前P115：保留H120、标中断，按当前规则判断；另分支丢H依据则受限，不从115或未激活重建。重启不补历史高点 |
| L16-03 比较／管理 | 合法已保存草稿与跨策略固定版本比较；只换JSON键／无语义成员顺序无变化，改变必选父级／权重必须报告；比较不改应用版本。复制源保存后被改、保存回执丢失、并发新稿均核准确旧身份 |
| L15-01/03 输出 | 默认关、打开、200行完整块淘汰、关闭／重开、慢订阅及重启：正式轮与全部decisions数量不变；只读展示不推进状态，不丢未决，不补印关闭期间文本 |
| L16-02/05 相关隔离 | 两scope复用不可变规则／行情，交错计算后各自H/计数不变；Shadow场内应用拒绝、重启仍同版本；模拟拟买参考只用已知细根代理，不请求真实best ask或未来目标close；P3再验完整回放／模拟执行 |

真实PostgreSQL故障测试落点：Testcontainers执行唯一约束、真实锁等待、READ COMMITTED可见性、事务回滚、COMMIT回执丢失、进程中断及原轮核查；H2/mock不能替代。未来整链须通过真实持久Trading Fill→Portfolio已应用成本／份额→本轮快照→正式保存，验证缺证受限与一次效果，不手工拼DTO冒充整链。Modulith/ArchUnit核Strategy仅依赖Market/Portfolio公开边界，禁internal／仓储和反向事件类型。

| HBP能力 | 设计与验收位置 |
| --- | --- |
| STR-01／02 | §2、§9管理与只读比较，操作未知／并发／L16-03 |
| STR-03／04 | §3与共同合同，RD-01～03初始化、形成完成、相邻／quote及缺口 |
| STR-05 | §4完整嵌套与三态，RD-04 |
| STR-06 | §5六类、事实归属、自身预占复核，端点及双参考夹具 |
| STR-07 | 共同合同轮序、§7全体subject约束，RD-05 |
| STR-08 | §6两止盈／份额与费用口径，L16-01；P2补RD-11实际更正 |
| STR-09 | §7及共同合同时间／交付，RD-05真实数据库故障 |
| STR-10 | §8可信接续与保护，观察中断／状态损坏；P2补RD-12外部订单恢复 |
| STR-11 | §9.3，L15-01/03，L15-02只承接本模块关键事件预算／不阻塞 |

<a id="handoff"></a>
## 11. 来源、排除项及后续合同

主来源：[Strategy r06](../history/workspace/planning/qsp-strategy.md)、[PRODUCT-OVERVIEW](../history/workspace/planning/PRODUCT-OVERVIEW.md)、[COMMON](../history/workspace/planning/COMMON.md)、[Portfolio净利润与份额](../history/workspace/planning/qsp-portfolio.md#returns)、[Trading执行边界](../history/workspace/planning/qsp-trading.md#execution)。名称与草稿业务编号恢复[STR-001/r03已确认规则](../history/workspace/modules/strategy.md#str-001--r03-确认记录)；PLAN-006／007改变操作步骤和自动固定复制，不替代上述规则。EMA/SMA算法及OHLC沿[旧Strategy已确认独立算法](../history/workspace/modules/strategy.md#指标计算口径-r01-确认与接续)，操作查询沿[原STR-002/r09](../history/workspace/modules/strategy.md#str-002--r09-确认记录)，不继承旧评分或开发安排。数值及故障基线见[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)、[HBP RD/IRR/L15/L16](../HANDBOOK-PLAN.md#testing)。

本批只读核对[PostgreSQL事务隔离](https://www.postgresql.org/docs/18/transaction-iso.html)及[显式锁](https://www.postgresql.org/docs/18/explicit-locking.html)，作为原事务排他核查的机制依据；链接版本不等于V2数据库版本锁定或故障已测。V1 E05/E06的正式记录与恢复防返工要求按[HBP经验](../HANDBOOK-PLAN.md#lessons)定向采用，不复制旧引擎。

首版不实现九类暂缓指标、14项参考信号、旧评分／颜色／专用过滤、通用穿越／区间／任意字段平台、NOT及反向信号、自定义卖出组／卖出AND/OR、自动亏损止损／超时亏损退出、AI／脚本、自动优化／合并／晋升、Shadow场内切版、额外预热或第二账本。保存历史来源不等于恢复这些功能。

| 后续归属 | 必须继续完成的准确内容 |
| --- | --- |
| API／FRONTEND | 统一本规格局部路径、响应封装、跨模块订单关联与组件布局／SSE恢复；本模块操作与页面状态已有定义 |
| PERSISTENCE／RECOVERY | 将§7实体／约束／锁／恢复落成实际数据库设计，统一备份、迁移、保留与运行恢复；不能另改正式轮原子性 |
| P2 ORDER-ECONOMICS／Account／Security | 执行—经济修订一致读取、真实费用更正／basis转换、候选接收＋预占原子性、提交前竞态／发送未知及本人真实操作保护；不反向依赖Strategy内部 |
| P3 SIMULATION／Backtest／Shadow | 同一模拟执行模型、数据能力、可信历史检查点／回放与控制顺序；复用本规格计算和状态，不重写止盈／组合 |
| 后续工程验证及P4 quality | 实际依赖锁定、数值库／jOOQ约束、Modulith／ArchUnit、真实PostgreSQL故障及纵向链、长历史资源／慢前端实测 |

当前未发现必须改变已确认功能、资金风险或系统依赖的产品冲突。接口和保存设计已经在本批收口；真实工程兼容、故障、数值边界、资源与交易所能力仍待授权后的实现验证，不能用文档自检替代。P1-02已获上述Human验收；后续批次授权及审核范围以STATE和相应提交为准。
