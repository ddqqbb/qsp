# QSP V2｜行情与正式判断合同

> **文档 ID：V2-MARKET-DECISION｜修订：r02｜状态：CONFIRMED（P1-02 Human验收通过）。**
> P1-02 联合规格；产品与架构基线 `docs/replan@0c7b3e6f94f8551b7598a4c6960db75fef9fd60e`。遵循已获 Human 验收的 [SYSTEM](../architecture/SYSTEM.md)。本文确定跨模块可观察合同，不授权开发或真实操作；当前授权及停点见 [STATE](../history/STATE.md)。
> **审核状态接续：**Human已正式接受准确提交`b7501610d49196d283b8514e52cbd4f2e3b159ca`上的P1-02独立复审结论`PASS_WITH_NOTES`并批准记录Human PASS。本次仅更新状态及验收引用，r02技术正文不变；不代表整个P1完成或实现验证通过。

<a id="overview"></a>
## 1. 一页合同概览

Market 提供有身份、时间和质量说明的固定行情；Strategy 结合固定策略版本、可靠业务事实与自身前序状态，形成全部正式判断，一致保存后才允许 Trading 取得候选。行情取得、判断成立、候选可交接、订单提交与实际成交是不同事实。

| 内容的唯一主定义 | 位置与责任 |
| --- | --- |
| 时间、可知性、行情输入及质量、正式轮外部行为、候选交接前置条件 | 本文；Market 与 Strategy 共用，不在模块文档重新定义 |
| 来源适配、获取／重试、连接、缓存、行情 API 与查看 | [MARKET](../modules/MARKET.md)；不计算信号或保存数据集目录 |
| 版本、指标／信号／组合、机会控制、逐份额止盈、正式保存算法及策略 API | [STRATEGY](../modules/STRATEGY.md)；不下单、不维护资金或成交账本 |
| 订单／成交／真实费用，资金／成本／预占，外部核对 | 分别 Trading、Portfolio、Account；P2 合同补齐完整执行与核算协议 |
| 模拟执行、数据集身份与回放调度 | Trading 共用模拟实现、Backtest 数据集与历史协调、Shadow 实时协调；P3 不另造判断语义 |

```mermaid
flowchart LR
    M["Market 固定行情与质量"] --> F["Strategy 冻结本轮依据"]
    B["调用方传执行事实<br/>Portfolio 提供经济事实"] --> F
    F --> C["纯计算：旧仓后新买"]
    C --> P["同一事务保存全部决策<br/>必要状态与候选"]
    P --> Q{"提交可证明？"}
    Q -->|是| T["Trading 查询候选并重检"]
    Q -->|否或未知| R["查原轮，保护新动作"]
```

图为数据流，Java 依赖仍为 `Strategy → Market/Portfolio`、`Trading → Strategy/Portfolio/Account/Market`；Strategy 不导入 Trading／Account 类型或订阅其专属事件。调用方把执行事实转成 Strategy 定义的输入类型；不引入通用业务编排模块。

<a id="time"></a>
## 2. 时间与可知性

### 2.1 统一时间和根身份

| 字段／约定 | 精确含义 |
| --- | --- |
| 绝对时间 | 内部以 UTC Unix 微秒整数 `epochMicros` 表达；JSON 用十进制整数字符串，数据库必须无损；页面另显示带时区 ISO 时间。不可经 JavaScript 浮点转换微秒 |
| 根区间 | `[openAt,endExclusive)`；15m 为 900,000,000 μs，1s 为 1,000,000 μs。根键为来源市场、BTCUSDT、粒度、openAt、边界口径；不以到达顺序编号 |
| 单位适配 | 根据来源协议／归档日期及显式单位解析，不能凭数字位数猜测。毫秒闭时转换为 `(closeMs+1)×1000`；微秒闭时转换为 `closeUs+1`。开时直接转换 |
| 时区 | 来源 UTC Kline 边界保持原样，业务日期和需求日期起点用 `Asia/Shanghai`。例如北京时间 2025-01-01 00:00 对应 UTC 2024-12-31 16:00；不把归档 UTC 文件日期当业务日期 |
| 发生与接收 | 分开保存 sourceEventAt（来源未提供则缺省并说明）、receivedAt、可证明的内容截止 contentThrough；receivedAt只表本机看到它的时刻；acceptedAt／acceptedSeq表完成核验并可供用的时刻／发布序号，两者不可混同，不伪造发生时间 |
| 正式截止 | evaluationAt 是本轮业务时钟，knownThrough 是本轮允许知道的上界；实时还固定已接纳高水位 acceptedSeq（含进程代次）。信息须发生／内容范围合规且在截取前已接收、完成规范化／校验并发布为可供用内容 |
| 回放 | Backtest 提供固定历史可知时钟及允许范围；完整历史终值只能在其 endExclusive 已到达时供用。历史接收时间不可得时必须标 `HISTORICAL_AVAILABLE_AT_CLOSE`，不能宣称复现真实网络延迟 |

**完成证明独立于字段名。** `FORMING` 为截止时尚无可信完成证据的可知前缀；`CLOSED` 需要来源完成标记或在可靠来源时间已过根结束后重新取得的完整终值证据。WS `x=true` 仍须校验身份／时间／内容；REST 无 `closed` 字段，不能把末条、有 closeTime 或本地时间后来跨界当完成证明。取数前形成响应不得被后来的时钟查询追认为终值。可靠来源时钟下界不能证明已经过结束、来源仍可能返回旧前缀或内容冲突时，结果受限，重新取数核验；不承诺交易所无发布延迟。已完成归档须核文件范围和校验和。完成状态、覆盖与数值有效性分别表达。

### 2.2 调度、快照和迟到

正式评估默认间隔 15 秒，可配置为正的有限时长；运行入口在启动／应用边界记录 `scheduleRevision、anchorAt、interval`。下一轮从该运行的节奏产生，不强制 UTC 对齐，也不加 500ms 相位。接收、核对、页面刷新不受此节奏驱动。改间隔保留计数／激活／峰值，不能补错过的实时观察；回测按每个约定历史时点顺序执行，机器慢不跳点。

截取一轮时固定 `evaluationAt、knownThrough、acceptedSeq、marketSnapshotId、strategyVersionId` 及业务事实修订和策略前序状态修订。Snapshot 是不可变值，不是“稍后读取最新缓存”的句柄；同轮各组件必须引用同一已冻结版本。迟到包只能影响后续合法轮，不能原地改旧正式依据、补旧买卖或补停机峰值。一个根可以有多轮快照；根完成只能推进一次历史，详见 [指标推进](../modules/STRATEGY.md#indicators)。

需要形成中历史输入时，只能使用同一 15m 根内可知的完整 1s 前缀；不把当前尚未结束秒的最终 OHLC／quote 提前拿来。实时直接 15m 更新可按实际接收并完成核验的前缀供用，不把累计更新误当互不重叠增量。一次快照为每个输入选择并记录一条证据路径，不能混搭不同更新的分子分母或为凑完整而拼入未来终值。

<a id="input"></a>
## 3. Market → Strategy 类型化输入

### 3.1 请求与返回模型

以下是公开值类型的必需语义字段，未来 Java/REST 名称可映射，不能丢失含义。金额、价格和 BTC 数量均为十进制字符串／BigDecimal；来源精度保留，不按订单 tick／step 或页面位数截断。

| 对象 | 必需内容 |
| --- | --- |
| `MarketDemand` | demandId、consumerScope（RUN或USER_HISTORY，见下文）、market=BINANCE_SPOT、symbol=BTCUSDT、granularity（15m／必要1s）、fields、`[from,to)`、allowedFrom（按来源确定）、knownThrough、取数模式 LIVE/HISTORY、来源边界口径；禁止无起点查询 |
| `MarketSnapshot` | snapshotId、规范化内容摘要 hash、schema/adapterRevision、上述请求、capturedAt、acceptedAt/acceptedSeq（实时，含进程代次）、sources、actualCoverage、gaps/conflicts、获取状态、能力列表及 freshness 证据；含实际数据值或本次读取期间固定的分块内容，不仅缓存地址 |
| `CandleValue` | rootKey、updateIdentity、open/endExclusive、FORMING/CLOSED、completionEvidence、contentThrough、OHLC、baseVolume(BTC)、quoteVolume(USDT)、takerBuyBase、takerBuyQuote、tradeCount；每字段可用性、来源事件／接收时间、质量理由 |
| `PriceEvidence` | value、单位 USDT/BTC、对应根／前缀、priceKind（TRADE_CLOSE/CARRIED_CLOSE）、真实成交存在证据、最新可证成交区间／年龄上界、适用时点、freshness、原因；旧 close 不冒充新成交 |
| `Coverage` | 请求区间、已验证连续子区间、缺失子区间、冲突根、范围外不足说明、生成方式（直接根／完整秒前缀）；不以行数相等代替网格连续 |
| `InputAvailability` | AVAILABLE／INSUFFICIENT_RANGE／UNKNOWN／NOT_APPLICABLE，及 reasonCodes、affectedPaths、expected/actual 范围。可用数值与有效性同时返回，UNKNOWN 的附带旧值仅供诊断 |

`consumerScope`只采用两种带标签的值：`RUN {purpose,businessRunId}`表示有稳定运行身份的正式需求；`USER_HISTORY {queryId}`表示用户独立历史请求，不要求businessRunId，也不要求任何实盘／Shadow／Backtest已启动。queryId可直接复用demandId，同一需求的分页、有限重试、读取和固定选区沿用该身份；变更范围创建新需求，不能清除来源等待。稳定请求身份不要求持久保存普通查询生命周期。LIVE/HISTORY表示取数方式，RUN准备也可用HISTORY；USER_HISTORY只用HISTORY，不生成运行许可或数据集身份。

没有 `AVAILABLE=true` 的统一交易开关。Market 证明实际输入能力；Strategy 决定哪些组件／份额可判断，Trading 独立重检执行。`NOT_APPLICABLE` 表该能力不适用于所请求用途（如仅最终15m不能支持秒级观察），不等于正常 FALSE；`INSUFFICIENT_RANGE` 只用于合法起点之前缺少组件样本，不能覆盖请求范围内部的缺行。

### 3.2 有效性与作用范围

| 情况 | 返回及允许用途 | 禁止 |
| --- | --- | --- |
| 完整有效完成根 | CLOSED，明确来源与覆盖；可作所声明历史位置、均线和 S03 前根 | 用未来形成根替代 |
| 可信形成前缀 | FORMING，记录截至边界；可作允许形成输入的信号与当前观察 | 冒充整根终值／完整盘中路径 |
| 来源证明零成交 | 可靠来源完成、tradeCount=0且四项量额为0、OHLC相等；quote增量0、覆盖仍连续。承接价格是否可用独立核验，不额外向允许起点前取数 | 将承接 close 当该秒新执行价，或把该行删成缺口 |
| 缺行／断流 | UNKNOWN，GAP／DISCONNECTED，标受影响范围；独立可信历史或其他份额输入可继续 | 补零、沿旧值假装新观察 |
| 陈旧／时钟不明 | UNKNOWN，STALE／CLOCK_UNCERTAIN；保存所用新鲜度策略及测量值 | 仅因TCP连接尚存就有效 |
| 冲突／字段不合法 | UNKNOWN，CONFLICT／INVALID_FIELD；隔离对应根／字段依赖 | 按到达先后任选一个宣称真值、用容差吞异常 |
| 请求范围完整但样本数不足 | 覆盖完整，组件据自身 N 返回 INSUFFICIENT_RANGE | 额外预热／谎报来源故障 |
| 本场只有15m终值 | 完成根规则可用；盘中路径 NOT_APPLICABLE | 猜造1s、秒级峰值或成交 |

零成交承接价格在已验证连续Kline序列中可作为该位置的规范化价格字段；承接关系不可证时仅价格受限，不把真实零金额／连续覆盖改成缺口；S08 的零分母仍未知。当前估值／退出需额外满足[Market当前报价判据](../modules/MARKET.md#normalization)及Portfolio所需有效输入条件；执行需要新成交证据时不能用承接价满足。Market 不决定模拟是否成交。

基本约束：OHLC 正且 `low≤open/close≤high`；量额非负；`takerBuyQuote≤quoteVolume`、`takerBuyBase≤baseVolume`、成交数非负整数。n=0与非零成交量额或OHLC不相等冲突；字段缺失不补0。合法起点首秒无前价证据时，可确认零成交／覆盖但不能猜价格承接关系。不同来源的相同已完成根经规范化应一致；已交付内容不可覆盖，新的冲突只限制后续输入并留原因。形成更新允许变化，但同来源累计量／成交数倒退、完成态倒退或同更新身份异值不能当正常更新。

### 3.3 有界输入与正式证据

RUN的allowedFrom由运行入口按现行用途规则提供：实盘／实时Shadow无需自动接续对象时从业务时区当日起，否则从仍需接续对象的最早实际需要日期起；已结束对象和仅锁定持仓不独立扩大范围。Backtest按用户已选固定历史输入范围准备，不套实盘当日起点。各运行均不加60天上限，不为指标额外向前预热。

USER_HISTORY的合法起止由用户显式指定，服务端以请求from确定allowedFrom并核验`[from,to)`，不强制改成当日或已有运行起点；来源不支持／无权限／覆盖或资源不足时返回实际原因及覆盖，不静默改范围。用户可查看并将固定选区送入Backtest唯一数据集另存流程，无需启动回测。获取总范围、内存驻留、正式保存内容分开；两类需求都遵守来源能力、有限范围、预算及安全重试约束。

独立查询的快照不直接取得正式运行输入资格。RUN复用相同缓存时须重新核对自身allowedFrom、范围和knownThrough，不因用户查询到更早数据就扩大自动准备／增加预热；下文EvaluationInput的运行scope保持不变。

每次请求有明确有限结束、分页和资源预算。首次准备可流式遍历合法范围建立计算起点；持续运行只处理新完成根、当前形成根及所需有界窗口。计数按索引时间窗或可靠聚合读取，不能每15秒全表／全历史扫描。资源不足如实 PARTIAL/RESOURCE_LIMIT，未遍历部分不算完整，不能静默缩短范围；具体请求与缓存控制见 [MARKET](../modules/MARKET.md#acquisition)。

Strategy 持久保存实际用于判断的原始值、时间／质量／来源、指标前序与结果、聚合区间／种子／样本数及状态修订。完整大窗口不必永久保存，但不能只保 hash、缓存ID或事后重算的结果。共享持久依据可供同轮所有决策引用；与 Backtest 用户数据集相互独立。

<a id="round"></a>
## 4. 正式轮与可靠交接

### 4.1 输入、结果和顺序

`EvaluationInput` 包含稳定 `scope=(purpose,businessRunId)`、roundId/roundSeq、scheduleRevision、固定 versionId/contentHash/componentRevision/programRevision、时间及 MarketSnapshot、执行事实版本、Portfolio 经济快照／预计净利报价、stateRevision。实盘 businessRunId 是可恢复业务作用域，不能用进程ID／新技术任务号代替；换方案不清事实。Backtest／Shadow 各场独立 scope，同名对象号也不可混用。

调用方先接纳当时可知且可靠的成交／核对与经济应用事实，传入一致的来源版本；未应用、费用未知、来源覆盖不明分别标受限，不能只传余额。执行 DTO 包含逻辑买入／首次成交／在途／引用价格／保护状态，经济 DTO 包含份额、成本基准、锁定／占用、预算和预计净利。两者由权威模块提供，Strategy 只留本轮证据，不成为第二账本。具体最小字段见 [STRATEGY 外部输入](../modules/STRATEGY.md#facts)。

一轮不重叠，按固定输入执行：

1. 固定版本、业务事实、行情、旧状态及时间，列出本轮需判断的旧份额与买入项。
2. 计算启用依赖的指标／信号及状态变更，各实例只推进一次；组合只读结果，短路不漏必要状态或理由。
3. 对旧份额分别推进合法激活／峰值并判断退出，持有／受限也记录。
4. 分层判断新买入，最多一项新逻辑买入候选；使用轮初已可用本金。本轮卖回款即使随后入账也留给后续轮，新买入份额不在本轮卖出。
5. 将全体判断（含无动作／失败）、依据、必要状态及候选同事务提交；提交可证后才交接。

`Decision` 必含 decisionId、roundId、对象（BUY_SLOT 或管理份额）、结果（CANDIDATE/HOLD/SKIP/ERROR）、各条件三态、原因、持久依据引用、stateBefore/stateAfter 引用；`Candidate` 必含 candidateId、decisionId、scope、versionId、BUY/EXIT、target、事实／成本口径修订、有效性前提和产生时间。候选是判断建议，不是订单事实；不以候选创建增加成交次数。某组件未知只限制其依赖分支，公共输入／状态保存不可证仍保护整项相关动作。

### 4.2 正式保存及恢复合同

唯一实现定义在 [STRATEGY 正式保存](../modules/STRATEGY.md#persistence)：稳定 scope＋单调 roundSeq；先登记并持久冻结依据，纯计算后在同一数据库事务中校验前序修订并写全体决策、必要策略状态和候选。成功查询必须证明轮已 COMMITTED 且整组内容完整，不能根据内存返回、SSE或单独一行候选下交。未完成轮的冻结依据允许先保存，但不代表正式成功。

重复同一轮返回原结果；同身份异内容报冲突。确定计算失败完整记录受影响决策，不补跑过去交易。提交未知必须取得与原写事务相同的排他锁并核查原轮，不能一次普通 SELECT 查无就认定回滚；数据库不可读则继续保护。状态损坏／不兼容不能用未激活、零次数或当前行情猜补。恢复保留可信激活／峰值并标观察中断，不回填停机高点；已知峰值可由恢复后的当前合法观察继续推进。

### 4.3 Strategy → Trading 最小接收协议

采用**提交后同步查询**，不引入可靠事件平台。Trading／模拟协调者通过 Strategy 公开接口查询指定 scope 的已提交候选；普通内存完成通知仅作唤醒提示，丢通知后仍可查询，不能携带绕过数据库确认的“可直接下单”载荷。

| 边界 | 必须承担的责任 |
| --- | --- |
| Strategy 发布资格 | 查询 COMMITTED 原轮及完整依据；candidateId 固定关联 decisionId，数据库唯一。检查版本、scope、控制代次与当前轮／调度资格，返回 VALID/STALE/PROTECTED 及原因 |
| Trading 接收一次 | 在自身持久事务中按 `(scope,candidateId)` 唯一创建或查回同一原逻辑意图；相同键不同内容拒绝。仅调用方重试／通知重复不能建立第二意图；不能先把 Strategy 标“已消费”再尝试落 Trading 记录 |
| 接收结果未知 | 查 Trading 的原 candidateId 关联；候选不可重新命名以补发。Strategy 不维护另一套“已提交订单”状态，界面通过关联读取 Trading 原事实 |
| 尚未可能发送 | Trading 在接收及真正提交前再次核当前版本、目标数量／成本、占用、行情、规则保护、运行许可与候选时效；已失效等待当前判断，不把旧通知变新授权 |
| 已经可能发送 | 查询原请求／原单，不当作普通陈旧候选重发或解除占用；已有效委托不因下一轮、信号不成立或切版自动撤销 |

本批明确候选时效的可实现判据：同运行当前控制代次、同生效版本、同目标事实前提；实时候选只在该轮至下一计划评估时点前有效，下一轮开始、停／暂停、切版或接收保护变化也立即失效。不新增统一固定 TTL；间隔来自该轮 scheduleRevision。错过下一时点不因调度未启动继续延长旧候选。实时进程重启取消旧未接收候选资格，核清后作当前新判断；已进入 Trading 责任的原意图只按其状态核查。Backtest 由历史时钟和可信检查点决定当前轮，不使用墙钟 TTL，不重放已接收效果。

接收端唯一键、候选检查与原意图建立的不可分离责任是本合同的 P1 前置要求；P2 `ORDER-ECONOMICS` 再定义同预占事务、提交前竞态栅栏、外部发送与未知请求状态机。不能据本合同宣称外部下单原子性已完成。受控传入事实与候选查询都不形成 Strategy → Trading Java 反向依赖。

<a id="verification"></a>
## 5. 联合验收合同（设计，尚未执行）

固定夹具只定义输入和预期，数值不是交易默认参数。RD 原编号保持；各算法数值向量唯一列于 [STRATEGY 验收](../modules/STRATEGY.md#verification)，适配与单位夹具列于 [MARKET 验收](../modules/MARKET.md#verification)。

| 原验收 | 联合操作与必须证据 | 禁止结果 |
| --- | --- | --- |
| R2 无运行查询 | 实盘／Shadow／Backtest均未启动，USER_HISTORY明确请求业务时区2025-01-01至01-02；按来源夹具返回实际覆盖，固定选区后走Backtest原保存操作查询 | 强制businessRunId、改为今天、另存未知时新建第二数据集身份 |
| R2 输入隔离 | RUN从当日开始、仅3根完成价，EMA5不足；独立查询缓存另有前日数据 | 借查询缓存补两根预热或扩大正式输入；Backtest自身已选历史范围也不能被改成今天 |
| RD-01 | 同一允许范围价10/12/14/16/18，N3/N5四种均线绑定；形成20→14→完成→重复完成；核每轮前后状态 | 临时值反复递推、完成推进两次、缺样本额外预热 |
| RD-02 | 前根100、当前101；删除正确前根仅留更早99 | 跨缺根判真，拿本根open／15秒前价格替代 |
| RD-03 | 同根两秒 takerQuote/quote=80/100、10/20，重复第二秒、插入未可知未来秒 | 得75%；不得平均成65%、重复累计或偷未来 |
| RD-04 | 按策略表测试 T=60%、上下界等值、嵌套必选及局部缺失，再令共同事实未知 | 重新归一化活动权重；OR绕过共同保护 |
| RD-05 | 两旧份额＋一个买入槽；注入冻结前后、决策事务中、COMMIT后回执前、候选接收前后故障；并发同轮 | 半组保存、重复状态推进／意图、新回款本轮复买、查无便重发 |
| RD-13 输入部分 | 提交时刻 S=12:00:15.520 或16.000；候选后完整秒首个 start≥S 为16.000，结束17.000前不可提供其终值；零成交／缺行分别返回 | 选择15秒那根、加500ms相位、把零成交close当新成交、晚到补已越过时点 |
| IRR-001 | P01/P03/P05同秒 ms/us 转相同半开区间，删行／乱序／冲突／零成交首秒及来源完成判定 | 位数猜单位、缺口补零、用承接价作15m首成交open |

RD-13 中哪一秒实际参与撮合、IOC/GTC结算及控制排序由 P3 `SIMULATION` 主定义；本批只保证可知输入与价格证据，不定义第二执行引擎。接收迟到不会重写旧快照，输入限制不得伪报成一次正常未成交。

<a id="handoff"></a>
## 6. 来源、后续归属与完成尺度

来源为 [Market r05](../history/workspace/planning/qsp-market.md)、[Strategy r06](../history/workspace/planning/qsp-strategy.md)、[COMMON](../history/workspace/planning/COMMON.md)、[总览](../history/workspace/planning/PRODUCT-OVERVIEW.md)、[READINESS 样本及 RD/IRR](../history/workspace/planning/IMPLEMENTATION-READINESS.md)；PLAN-012 由 [PLAN-013](../history/DECISIONS.md#plan-013)替代的模拟相位及 [PLAN-016](../history/DECISIONS.md#plan-016)替代的 Shadow 场内切版不可恢复。公开样本只证明该次观察，不证明全历史／V2适配已通过。

| 后续文档 | 本批已定／以后具体补齐 |
| --- | --- |
| `architecture/API.md`、`FRONTEND.md` | 本批模块请求／响应／错误与页面状态已定；以后统一跨模块路径、分页封装、SSE重连和组件布局，不重选时间／三态语义 |
| `PERSISTENCE.md`、`RECOVERY.md` | Strategy 实体约束、事务、原身份恢复已定；以后落 Flyway/jOOQ、数据库备份／迁移、全局锁序及各领域恢复联动 |
| P2 `ORDER-ECONOMICS`、`ACCOUNT-RECONCILIATION`、`SECURITY` | 权威事实读取的一致修订、候选接收到原意图／预占／发送竞态、真实费用与成本转换、账户核对及凭据保护；本批不取代这些合同 |
| P3 `SIMULATION`／Backtest／Shadow | 数据集固定与删除协议、历史调度／恢复、实时接收迟到和单一执行模型；复用本合同输入和正式判断 |
| P4 quality／OPERATIONS | 将本文夹具映射至单元、契约、真实 PostgreSQL 故障及整链测试，测有界资源与慢订阅者；本批未运行 |

本合同连同两个模块给出 P1-02 所需可编码语义和验收设计；具体依赖版本、Modulith／ArchUnit、PostgreSQL锁／故障、性能及交易所适配均尚未实施验证。工具链锁定和 Redis 是否必要按后续授权处理。三文P1-02已获上述Human验收；不据文档验收宣称整个P1完成或实现验证通过。
