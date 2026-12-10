# Market / INPUT — 行情处理与固定输入

> P02 正式迁移稿（M04 收口） · 独立审核 PASS_WITH_NOTES（见 [WORKFLOW](../../06-WORKFLOW.md#p02-review-closeout)），待 Human 验收，未开发。原规则素材：`201a8e8773e10e83506f9b994025412e6e71b888`；收口基线：`3936b4a2e114d1ae2c84932251664516e6533574`。见 [Market README](README.md)。 P04适用接口及联合增补已正式合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；原P02/P03批准基线保持。

<a id="functions"></a>
## 功能目录

| 功能 | Java / 内部入口 |
| --- | --- |
| [MK-13 行情归一及合法性校验](#mk-13) | MarketNormalizer.normalize |
| [MK-14 行情去重、前缀更新及1s聚合](#mk-14) | merge / aggregate15m |
| [MK-15 15m完成根持久化及缓存](#mk-15) | ContentStore.publish / readRange / acquireWindow / releaseWindow |
| [MK-16 固定正式行情输入](#mk-16) | MarketInputApi.freeze / readFixedPage / releaseFixed |
| [MK-17 Backtest独立数据集获取](#mk-17) | MarketDatasetInputApi.prepareNewDataset / readAcquiredPage / releaseAcquisition |

### 共用约定

五项功能均为 Market 后端能力，**不新增 HTTP 接口**；内部方法名为设计级入口，不要求一方法一类。图表使用 [CHART](CHART.md#functions) 六个实际接口；真实获取、来源控制、需求生命周期见 [SOURCE][source]，价格用途及有效性见 [PRICE][price]。

| 项目 | 约束 |
| --- | --- |
| 作用域 | 准确市场、symbol、来源语义、粒度及实际用途；策略、图表及模拟输入限定 R10 允许的 USDT Spot 交易对；BNBUSDT 仅公共费用及估值，其他非受管资产仅按实际必要估值取证（PRICE），均不因估值建立完整策略行情需求。Market 不依赖其他业务模块、账户凭据或私表。 |
| 数值 | [共同数据语义][data]：价格/量额 BigDecimal 无损解析和运算，整数无损，JSON 边界用 Decimal/TimeUs/IntegerText 字符串；不按 tick/step、double 或 UI 位数截断；资源/表示不足明确受限。 |
| 身份 | Id、Revision、Cursor 不是显示编号；原逻辑根、源更新身份、实际内容ID/修订、发布序、需求/获取/运行身份各自独立。同一身份异值不作重复；兼容政策须有证。 |
| 资格 | 行情合法性、覆盖、完成、当前性、各用途可知性及实际执行资格独立。AVAILABLE 只对请求的行情能力成立，不授交易许可。缺字段不填0，缺值不冒充未发生。 |
| 资源与事务 | [共同资源及短门][resources]；网络、解码、批量读写、大计算不占 REAL 短门，不持下游私锁。临时对象/不可变值/引用有全程序总预算；普通需求、1s、形成根、分页游标及展示指标不建永久表。 |

除明确的准备/获取或写入功能外，读取、冻结及归一化不隐式联网、不新增正式轮。所有验收用例均 `NOT_EXECUTED`；源适配、真实 PostgreSQL、进程故障及性能待工程证据。

---

<a id="mk-13"></a>
## MK-13 行情归一及合法性校验

**MarketNormalizer.normalize(SourceEvidence evidence, NormalizationPolicy policy) → NormalizedBatch**

调用方为来源适配或已获准固定历史输入的纯处理路径；统一把原公开行情转成无损、有证的不可变候选值及准确质量。只处理输入的实际内容，不选择来源赢家，不对来源请求或交易作决定。

### 输入 / 输出

| 对象 | 字段与约束 |
| --- | --- |
| SourceEvidence | 实际 sourceKey、sourceMarket、sourceSemantic、symbol、粒度、适配/原格式修订、原字段及单位/精度、原更新身份/有证顺序、原请求/页或流范围、实际来源发生/接收时点（如有）、完成/覆盖/接缝证明。归档含路径、日期、完整性校验及实际页/块证据。原值或可复核实际内容，不只有摘要。 |
| NormalizationPolicy | 已验证能力和版本、允许市场/symbol/粒度/字段、边界政策、来源单位及精度映射、允许路径与实际目标范围。不接收前端自称来源可信。 |
| NormalizedBatch | 按实际根/更新身份分组的 CandleValue 候选、实际有证覆盖及缺口、必要冲突/字段问题、原证据引用；成交/报价内容按 PRICE 的原能力合同交付。候选不表示已发布或已保存。 |

<a id="candle-value"></a>
**CandleValue（内部逻辑值）**

| 字段 | 类型 / 含义 |
| --- | --- |
| rootKey | {sourceMarket,sourceSemantic,symbol,interval,openAt,boundaryPolicy}；interval=15m/1s，openAt:TimeUs。与 CHART 的 rootKey 同义；RW01 的 market 字段为同一 sourceMarket 语义，不另建根。 |
| endExclusive, contentThrough | TimeUs；根结束与实际有证内容覆盖截止分别保存。 |
| sourceUpdateIdentity, sourceRevision? | 原更新身份、可证后继/更正修订；源缺修订不以到达时间伪造。 |
| contentId, contentRevision | 实际发布不可变内容身份/修订（候选待 MK-14/15 合法归并时分配或复用）；不能直接取来源最大ID作权威头。 |
| completion, completionBasis? | FORMING/CLOSED，CLOSED 有实际完成证明；根时间到达不是证明。完成和字段质量分别表达：有证零成交根可完成且价格不可用，不得将无证明的根报CLOSED。 |
| sourceEventAt?, receivedAt?, acceptedAt?, acceptedEpochSeq? | 原来源发生、实际本机接收、核验发布时点及含 epoch 的接纳序；源缺就缺，发布字段仅在实际发布后填写。历史不伪造实时接收/序。 |
| open/high/low/close | Decimal?；实际有证价格。 |
| baseVolume, quoteVolume, takerBuyBase, takerBuyQuote | Decimal?；四项独立实际量额，同根同版本。 |
| tradeCount | IntegerText?；有证非负整数。 |
| priceKind, fieldQuality | TRADE/CARRIED_CLOSE 或明确缺证；{status:AVAILABLE/PARTIAL/UNKNOWN,reasons:Reason[]}，Reason 指向实际字段/范围。承接价不是新成交。质量头独立 qualityRevision（发布视图带适用修订，不因质量变动覆盖已固定 CandleValue）。 |
| evidence | 原来源语义、适配/边界政策、时间单位/精度/可能区间、实际内容与完成/覆盖/顺序证据。保留足以核查原值的内容或仍可靠实际引用。 |

ChartCandle 只是以上合法值的展示投影（[MK-01](CHART.md#chart-candle)），不是新的权威数据模型。覆盖与字段质量独立：时间区间完整有证但独立字段缺证时保已证覆盖及实际可用字段；所需字段或完成证据不齐不得报该能力 AVAILABLE。冲突按受影响字段/区间隔离，无整根可信覆盖时列缺口；无价有证零量仍不是缺行。显示格式与正式输入精度独立。

### 处理顺序

| 步骤 | 处理 |
| --- | --- |
| 1. 能力核对 | 先核原市场、准确 symbol、来源协议/归档格式与修订、实际字段、单位、页/文件边界能力；未知格式/单位/来源能力拒绝对应路径（SOURCE_UNVERIFIED 等）。只用有证 Binance Spot 公开来源，不换第三方或调用私有账户。 |
| 2. 时间归一 | UTC Unix 微秒、半开 [openAt,endExclusive)。15m=900000000μs，1s=1000000μs。毫秒闭时转 (closeMs+1)×1000，微秒闭时转 closeUs+1；开时按明确单位转换。核无溢出、网格与区间长度。保原精度/可能区间，不凭位数猜，不以补零制造更细精度、跨源顺序。 |
| 3. 时间证据 | sourceEventAt 缺失不拿 receivedAt 补；实际接收、核验发布、contentThrough、调用者 knownThrough/evaluationAt 独立。来源UTC根/归档日期不按机器时区改写，业务日 Asia/Shanghai。 |
| 4. 内容核验 | 可信 OHLC 为正，low≤open/close≤high；四量额非负，takerBuyBase≤baseVolume、takerBuyQuote≤quoteVolume，tradeCount 为非负整数。必要字段缺失/非法明确隔离；不填0、取前值、插值或用价格容差消除冲突。不可表示的值不截断。 |
| 5. 完成与覆盖 | 有证来源完成标记，或可靠来源时间已越结束后重新取得的完整终值证据，结合根身份、字段与覆盖核验；WS 标记/REST 200/closeTime/行数/短页/checksum 单独均不够。归档逐根验日期、路径、格式及内容，逐 expected openAt 查缺、重叠、越界与接缝。 |
| 6. 输出 | 给出可核证候选内容、实际覆盖、缺证字段和范围，由 MK-14/15 归并及发布。部分独立已证字段可保留；未证整根不得报全字段 AVAILABLE。 |

10:44:50 取得 [10:30,10:45) REST 形成内容，后来本机到10:45，不追认为终值。必须取得新的合格完成证据。未证完成但有合法前缀时只报 FORMING；前缀不完整不得冒充完整形成输入。

<a id="zero-trade"></a>
### 零成交与质量

| 情况 | 返回 |
| --- | --- |
| 完整覆盖、来源证明零成交，笔数及四量额均0，OHLC相等等源语义一致 | 已证零量/覆盖；连续承接关系可证才给 CARRIED_CLOSE，不产生新执行价或新真实成交时点。 |
| 零量覆盖可靠，承接价关系未证 | 保零量/覆盖，价格字段不可用；不向合法起点前额外取价。 |
| 无记录、缺页、断流 | GAP/DISCONNECTED，不能生成零成交根。 |
| 非法字段、同根冲突或不明先后 | INVALID_FIELD/CONFLICT，实际依赖字段/范围受限；保必要证据，不影响已证无关内容。 |
| 已有可信历史，当前流/时钟不可信 | 历史独立合法；当前性另报 STALE/CLOCK_UNCERTAIN。年龄政策由 PRICE 展开，不以旧根重读刷新年龄。 |

SIG-03 分母 quote=0 仍 UNKNOWN；Market 不执行 SIG-03。仅有终值15m 不能构造1s、盘中路径或模拟成交。

**数据操作：** 纯校验不写表、不发布头、不联网；必要质量依据交 MK-15，来源/适配能力仍待真实验证。原合同见 [R06][r06]、[原时间/质量][quality]。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-13-T01 · V-02 / X-07 | B=1796054400000000；同1s根，ms闭时1796054400999或us闭时1796054400999999；15m同类转换、归档格式切换 | 1s统一结束 B+1000000，15m统一结束 B+900000000；保原单位/精度。未知格式、越界拒，不按位数猜。 |
| MK-13-T02 · V-02 / X-07 | 源无eventAt，接收核验时点各异；10:44:50 REST取得未完根，时钟跨界；WS完成但字段冲突 | 不拿接收补源事件，不追认终值；新完成证据且内容合格才可用；独立缺证如实返回。 |
| MK-13-T03 · V-02 / X-07 | OHLC负值/low>close、主动量额>总量额、负笔数、必要字段缺失、超表示精度、错误symbol/区间 | 精确原因及受影响字段，合法无损值保留；非法不变0、不截断、不误判完整，不跨币种。 |
| MK-13-T04 · V-02 / X-07/10 | 满页/空页/重复/跨归档缺段；checksum正确但缺根；真实完整零成交与缺行；零量但缺承接关系 | 逐网格和实际证据核覆盖；零成交仅在有证条件成立，缺行不补零；无承接价只限价格，不丢已证零量。 |

---

<a id="mk-14"></a>
## MK-14 行情去重、前缀更新及1s聚合

**内部 merge(currentHead, normalizedCandidate) → MergeResult；aggregate15m(AggregateRequest, fixedSeconds) → AggregateResult**

同根内容只接受有证后继，不以最后到达覆盖。直接15m和1s聚合是两条替代证据路径，不混合累计值。调用来自实际来源处理或 MK-16 的固定细根计算；不得自己创建需求/取数。

### 同根归并

MergeResult 含实际动作（REUSE/ADVANCE/IGNORE_OLD/CONFLICT/CORRECT）、候选不可变新值、原期望头修订、实际质量变化及必要旧新证据。以下比较必须基于准确根身份和源能力；不同来源语义不能仅因时间相同而合并，跨源兼容/重叠终值亦须核对。

| 原头 / 新证据 | 处理 |
| --- | --- |
| 同根同更新且规范化内容相同 | REUSE；保原内容身份，不重加量额、不刷新真实成交时点。 |
| FORMING / 有证累计后继 | ADVANCE；整份累计 OHLC/四量额/笔数以新不可变值替换，绝不与旧累计值相加。 |
| FORMING / 倒退、同更新异值、无法证先后 | CONFLICT；隔离实际影响，不按线程、收到先后或本地最大修订选赢家。 |
| FORMING / 合格完成证据 | ADVANCE 到 CLOSED；完成根由 MK-15 保存；已固定原前缀不被替换。 |
| CLOSED / 迟到 FORMING | IGNORE_OLD；不降级，不重复推进完成根。 |
| CLOSED / 同终值 | REUSE；复用原内容；新来源依据如有实际必要可可靠补充，不能把后到当早已知。 |
| CLOSED / 不同终值 | CONFLICT；有证原身份及真实后继更正时才 CORRECT，保必要旧新实际值、源修订及更正理由，已固定正式证据不改写。 |

原证据重复不改变实际接纳序所证明的可知时刻；重启或确需重新核验发布时，可复用原实际内容身份，但须记录新实际发布代次/序和核验证据，不拿旧epoch冒充本次可知、不刷新真实成交时点。合法新头/失效修订发布及 CAS/事务在 MK-15；归并计算在短门外完成，竞争后按实际新头重核，不按计算结束顺序覆盖。

<a id="aggregate"></a>
### 1s → 15m 聚合

| 输入 | 约束 |
| --- | --- |
| AggregateRequest | symbol, bucketOpenAt:TimeUs（15m网格）, cutoff:TimeUs（所需有证前缀截止）, allowedFrom, knownThrough, evaluationAt, mode:LIVE/HISTORY, inputEpoch/acceptedSeq（LIVE）, requiredFields, 实际适配/政策修订。 |
| fixedSeconds | 已固定真实同symbol 1s 完成值及来源、覆盖、质量和可知边界；不能传浏览器估算序列、后到内容或将完整15m拆为秒。 |

AggregateResult 返回实际根/前缀范围、合法 CandleValue（如可证）、原秒引用/来源与实际计算证据、覆盖、字段限制及 InputAvailability（[MK-16](#availability)）。直接根与聚合路径分别保原来源语义，不混用。正式组件位置由 Strategy 提出，Market 只核实际所需位置。

```text
aggregate15m(B, cutoff, fixedSeconds, policy):
    require legal 15m root, B <= cutoff <= B+900000000
    require allowedFrom <= B and cutoff <= knownThrough
    select only completed 1s within [B, cutoff), end <= cutoff
    validate exact symbol/source/capability, quality and actual knowability
    unique = deduplicate by root + proved content/update identity
    verify every expected 1s from B to last required completed second
    if missing prefix/gap/overlap/conflict:
        return unavailable affected paths/range (no fake complete value)
    if no required completed second available: return actual insufficient/unknown
    for each supported field: exact sum of unique seconds' four volumes/count
    # trade/non-trade classification must be proved for each required second
    traded = seconds proved to contain actual trades, ordered by root
    if all classifications proved and traded not empty
       and all required traded price fields proved:
        O = first traded.open; C = last traded.close
        H = max(traded.high); L = min(traded.low)
    else if all seconds proved zero-trade and valid carry relation:
        O = H = L = C = proved carried close; priceKind = CARRIED_CLOSE
    else:
        do not fabricate prices; return actual field restrictions
    return actual prefix, proofs and quality
    # CLOSED only if whole bucket proved complete; partial seconds excluded
```

若 cutoff 非整秒，仅纳入到截止实际已完成的连续秒，contentThrough 为真实证明截止，不宣称覆盖未完成秒。缺证字段不能通过剔除其所在秒凑合法样本；无法证明某秒是否有成交，不能仅对已知成交秒取极值冒充完整价格。分别返回可证量额/覆盖、价格限制。零成交承接关系须有证，不用起点前前缀。对无真实成交的完整覆盖，按 MK-13 的零成交合同处理。

示例：首秒已证零成交、承接99；随后两秒真实成交价均100，takerBuyQuote/quoteVolume 分别80/100、10/20。去重后本前缀实际 quote=120、takerBuyQuote=90，O=H=L=C=100；SIG-03 使用实际比例75%，不是(80%+50%)/2。重复第二成交秒不增加量额；前导承接99不成为开盘价。

实际正式起点12:07时，12:00桶缺前7分钟；不可用缓存中的12:00～12:07补前缀，不移动起点，不用早一个完成根替换准确 CLOSED_OFFSET(k)；第一不完整桶对应能力明确受限。图表独立合法数据不因此被删除。

**数据操作：** 归并/聚合计算本身不写库；普通 Market 真实来源实际取得且合格的15m完成根与必要质量交 MK-15。由正式消费者的固定1s输入产生的临时聚合（包括 Backtest 固定数据集和历史钟）不是普通实时/历史库更新，不向共享普通行情头写入或触发交易。普通1s、形成值及正式临时聚合不建独立长期表；同轮固定实际值及必要聚合/种子证据由消费者可靠保存。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-14-T01 · V-02 / X-07/10 | 累计quote从100变120，同合法后继再到一次；同更新异值、后到旧前缀 | 120而非220/240；重复不变时点；倒退/不明先后隔离，不末写覆盖。 |
| MK-14-T02 · V-02 / X-07 | 合法完成后迟到形成，终值重复、异终值、具真实后继更正证据 | 不降级/重复保存；冲突先隔离，合法更正仅影响新权威头；固定旧实际值不变。 |
| MK-14-T03 · V-02 / X-07/10 | 上述前导零秒及80/100、10/20，重复、乱序与未可知秒；另测完整全零与无承接 | quote120/taker90、75%、open100，重复不增，未可知不入；全零有证承接非新成交，缺承接价格不可用。 |
| MK-14-T04 · V-02 / X-07/10 | 缺中间秒/桶首、起点12:07、CLOSED_OFFSET(k)根缺失，部分字段冲突、仅15m终值 | 不补起点前7分钟、不跳缺根、不伪造完整前缀或1s，不混合两路径分子分母；相应能力受限。 |

---

<a id="mk-15"></a>
## MK-15 15m完成根持久化及缓存

**ContentStore.publish(CheckedMerge) / readRange(RangeRead) / acquireWindow(DemandKey) / releaseWindow(DemandKey)**

为图表、正式输入及实际兼容消费者维护唯一合法普通内容头、有界常驻内存与长期15m库。普通库可重建，不是正式交易账本。入口为内部能力，数据库结构唯一主定义在 [DATABASE][db-market]。

### 输入 / 输出与存储范围

| 入口 | 必要输入 / 结果 |
| --- | --- |
| publish | 已核归并/质量变化、期望原头、实际证据 → 实际发布修订、可用范围及持久化状态（独立于内容有效性）。旧封闭回调代次不得发布当前头；已授权在途普通历史收尾仅在原代次/范围仍可证且不破坏当前质量时保存合格内容，不能复活工作或当前资格。 |
| readRange | 准确symbol、兼容来源、粒度、范围、字段/能力、必要固定读边界 → 实际不可变值/有证临时块、覆盖、原因；只读，不建新需求/出站。 |
| acquireWindow / releaseWindow | 已登记实际需求身份；建立/释放兼容普通窗口的实际使用关系（SOURCE 持有需求生命周期）；无需求可回收，固定在用引用仍保护。 |

| 保存位置 | 内容及生命周期 |
| --- | --- |
| market_kline_15m | 长期保存实际取得、合格完成根及必要内容修订，按完整逻辑根唯一当前头；不主动补全部历史，不按天过期/冷热归档，不随 REAL 结束删除。 |
| market_quality_issue | 必要冲突、失效、更正及恢复范围证据；可用真实轻量关联，非永久逐包审计。 |
| market_source_control | 实际来源等待/暂停、控制修订及必要回执由 SOURCE 保存。本功能只核实际状态，不改源控制授权。 |
| 普通内存 | 每个实际需要普通15m缓存的symbol，最近30×24h已有可信完成根（最多2880时间位置），独立当前形成根、必要临时块/1s/引用及价格头。Java原生有界集合，不引入Redis/Caffeine/时序库或独立缓存服务。 |
| 正式证据 / 数据集 | 消费者 owner 保存实际正式依据；Backtest 独立正文文件及清单。不能依赖普通库的当前修订或可淘汰内存地址。 |

<a id="storage-write"></a>
### 发布及持久化

| 顺序 | 处理及数据操作 |
| --- | --- |
| 1. 准备 | 在短门外完成 MK-13/14 归一、比较、必要更正依据和有界批次；核原连接/工作代次、范围及合法需求或原已授权在途合法收尾范围，不让已封闭回调复活。 |
| 2. 发布 | 比较实际当前头与期望修订，原值或有证后继才发布不可变头；发现失效先隔离实际范围。影响REAL实际执行的价格/质量新头按 [MK-22 共同短门](PRICE.md#price-interlock) 发布；普通历史批量IO和大计算留门外。 |
| 3. 写完成根 | 正常实时单根、有界历史批量，以 [完成根表][kline] 的准确逻辑根/内容修订唯一约束和实际持久原头/质量的CAS或排他核查。在短数据库事务内写合法完成内容、必要头及质量/更正依据；同内容复用不增，异终值不覆盖；原期望持久头不再成立则退出重核。内存发布与数据库写的可见先后不得恢复已隔离内容；只读查询从实际适用内存/持久质量头合取，不因当前DB写入成功清较新的内存限制。 |
| 4. 持久状态 | 原根及实际内容/修订核实可靠提交后才报已保存；失败保实际可信有界内存并显示持久化受限。提交未知按原根、内容及必要质量证据重查，不能凭存在一行认定该写成功。原失效限制不因失败/旧DB行解除。 |
| 5. 通知与回收 | 仅已实际发布状态通知 [MK-06](CHART.md#mk-06)，不把SSE/HTTP成功当DB回执。保在用固定引用，释放不再需要的普通值/修订；历史正式依据由原owner保存。 |

实际字段读写：

- 逻辑根按 `source_market,source_semantic,symbol,granularity,open_at,boundary_policy` 查/锁核；读 `current_revision` 及实际证据，不用最大时间或最大修订代替权威。
- 合格完成值写 `end_exclusive`、OHLC、四量额、`trade_count`、原适配修订/单位/精度、`content_id/content_revision`、实际源修订、完成/覆盖证明、`content_through`、原时间/接纳序及质量字段。来源缺事件时间可空，不填本机时间。
- 发现冲突/更正/失效时核 [质量表][issue] 的实际 scope、old_new_content、evidence、invalidity、resolution、recovery_basis 等；与实际持久权威头一致保存。不为每根/每请求新增业务回执表。具体物理键、唯一索引及 PostgreSQL 并发实现留工程待验。

内存先发布的可信普通内容与已可靠持久化分开：普通新完成根写失败本身不全局禁交易；正式动作仍独立要求实际输入、其自身必要证据可靠保存及全部账户/经济/执行保护。已发现失效则不得继续使用旧可信头。数据库写入落后或乱序不能恢复已失效内容；遇内存头超前、旧写未知或缺前序持久版本，按实际发布头与持久原根/质量证据重新核对，不能把内存修订当成已提交DB版本。旧任务重试须核原修订，不能冲掉更正。

<a id="cache-window"></a>
### 窗口建立、读取及回收

```text
E = floor(trustedNowUs / 900000000) * 900000000
residentRange = [E - 30*24*3600*1000000, E)
# 2880 completed positions; forming stored separately
```

1. 仅实际合法需求建立窗口，按symbol读取最近30天本地已有可信完成根，核根头、覆盖及质量；不为凑2880行下载，不以库末行倒推窗口。时钟不可证，不推进虚假边界。
2. 实际首次进入图表，近期准备另由 MK-02 限1000个完成位置及当前形成根；不下载整个停机历史，不额外取98根。正式需求范围不受图表1000或缓存2880限制；超出按合法范围有界分块处理。
3. 普通查询优先兼容内存，缺段按实际symbol/来源/网格及必要修订 SELECT PostgreSQL 可信头与质量范围。30天前按需读取临时块，不把整个旧区间装回常驻窗口；数据库查询失败保独立可信内容与准确原因，无可靠内容受限。GET/HEAD/SSE/freeze 不补取外部数据。
4. 窗口按可信当前边界移动，旧普通根移出常驻内存，数据库继续保留；无需求可释放普通窗口。不可变固定引用有实际必要时保其原值，消费者复制必要实际证据后释放，不让旧历史引用永久锁缓存。
5. 全程序计普通缓存、在用块/修订、解压、连接、在途、SSE、磁盘及计算资源，优先实时必要行情、正式保存、风险/控制、真实事实和恢复；图表及回测历史用剩余合法资源，有界等待/降速。无人工固定币种数量上限，不自动暂停他币种、不缩合法N/k/区间、不跳轮/秒、不降精度。不建通用LRU平台、缓存管理页、全量周期刷新。

<a id="storage-recovery"></a>
### 异常与恢复

| 情况 | 必须处理 |
| --- | --- |
| 普通保存失败 / COMMIT未知 | 可信内存可观察；持久状态受限或未知，核原根/内容修订及实际质量，不能假定成功或覆盖新头。 |
| 同根冲突或质量失效保存失败 | 立即隔离实际依赖，保必要证据；不可凭旧正常行继续正式使用。 |
| 异常退出后无法证明失效范围/是否保存 | 对可能受影响的持久内容保守限制，按实际需求重新核验；仍不明只作明确未核观察，不宣称可信。利用已有启动/恢复及必要轻量持久状态，不能用无证正常退出标记承诺安全；崩溃检测和失效持久机制 D 类待验证。 |
| 来源控制不可读 / 保存未知 | 继续原限制，不新增出站；仅 SOURCE 按原控制/实际证据解除。 |
| 已证正式依据保存失败 / 旧库旧备份受损 | 按实际消费者正式合同限制动作、灾后禁写；普通库可重建不解除保护。 |
| 资源不足 | 精确实际影响，释放无需求缓存或有界等待/拒绝；不自动删正式证据、不要求每次重启重下载全部历史。 |

质量修订按实际symbol、字段、用途及范围传播；共享来源/公共 BNB 故障按真实依赖传播。T-ACCEPT/发送H前核适用最新头及自然到期；H已合法发生保原责任，市场恢复不解除风险、恢复门或灾后禁写。未观察/核验/发布的外部变化不声称同步。具体价格/有效期政策见 [PRICE][price]。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-15-T01 · V-19 | 可信E，30天有缺口且更早DB有根，完整/缺段1000位置，30天前查询 | 2880时间位置，不凑旧数据；首次仅1000及形成根，有则复用，超窗按需读；不限制合法N/k或隐式出站。 |
| MK-15-T02 · V-19 | 正常完成、同值并发、异终值、合法更正；真实 PostgreSQL 同原根事务竞争 | 唯一准确头，同值不增、异值不覆盖；更正保原实际依据，形成/1s不进普通表；已固定内容仍可读。 |
| MK-15-T03 · V-19 | 普通单根/批量保存失败、COMMIT ACK丢、旧写迟到 | 保可信有界内存及实际状态；按原根/内容/质量核未知，旧写不覆盖新修订，不把读到行当保存证明。 |
| MK-15-T04 · V-19 / X-22 | 质量/头写入失败，冲突后异常重启、旧缓存/旧备份、无证正常退出 | 失效先隔离；重核可能范围，旧可信标记不恢复正式资格，保正式实际证据及灾后保护。 |
| MK-15-T05 · V-12/13/19 / X-07/10/22/23 | 多symbol及REAL/Shadow/图表竞争，30天前读取、在用固定引用、回测解压及历史批量负载 | 兼容值共享、正式状态独立，释放普通缓存不破坏固定证据；总资源有界，必要业务优先，不跳轮/秒；真实内存、DB/磁盘、备份及延迟实测。 |
| MK-15-T06 · V-05/10/20 / X-03/26 | 新质量失效发布与T-ACCEPT、H竞态；自然过期无通知、价格恢复 | 发布在先则旧依据不可用，H先保原责任；门内不做外部IO/批量写；不把恢复行情当恢复交易。PRICE 承接数值年龄专项。 |

---

<a id="mk-16"></a>
## MK-16 固定正式行情输入

**MarketInputApi** — 各业务 owner 通过公开类型化能力取得实际合法行情；Market 不读下游运行私表猜范围或决定候选/模拟成交。

<a id="input-api"></a>
### Java 合同

```java
interface MarketInputApi {
    DemandView register(MarketDemand demand);
    PrepareView prepare(PrepareRequest request);
    PrepareView readWork(DemandKey demand, WorkId id);
    PrepareView cancelWork(DemandKey demand, WorkId id, RequestId requestId);
    void release(DemandKey demand);
    MarketSnapshot freeze(FixedInputRequest request);
    CandlePage readFixedPage(DemandKey demand, FixedContentId id, FixedPageRequest page);
    void releaseFixed(DemandKey demand, FixedContentId id);
    RuleWorkView prepareSimulationRules(SimulationRuleDemand demand);
    RuleWorkView readSimulationRules(DemandKey demand, WorkId workId);
    LivePublicationHead readLivePublicationHead(LivePublicationDemand demand);
}
```

前五个入口分别由 [SOURCE MK-10](SOURCE.md#demand-contract) 和 [MK-11](SOURCE.md#work-contract) 主定义登记/释放、明确准备/重试、原工作查询及取消。cancelWork 仅取消单次获取，release 关闭需求。此处唯一列出完整 MarketInputApi 签名，freeze 不变成隐式 prepare。

| 对象 | 必须字段与约束 |
| --- | --- |
| 需求/工作 DTO | ConsumerContext、DemandKey、MarketDemand、DemandView 见 [SOURCE 需求合同](SOURCE.md#demand-contract)；PrepareRequest/PrepareView 见 [SOURCE 工作合同](SOURCE.md#work-contract)。普通K线固定输入证据symbol必须与实际consumerSymbol一致；BNB等独立价格依赖由PRICE核。 |
| LiveCutoff | {evaluationAt,knownThrough,capturedAt,inputEpoch,acceptedSeq}；Market 实际核证的不可变发布边界；同一正式轮复用，旧截取只在能证明原值/头时使用。 |
| FixedInputRequest | demand, requested:Range, fields, evaluationAt, knownThrough, allowedFrom, cutoff:LiveCutoff?（LIVE初次截取可空，复用旧截取须给完整有证边界且 evaluationAt/knownThrough 一致）, granularity, requiredCapability, policyRevision；HISTORY 另含 HistoryInput，使用准确固定历史输入的实际内容身份及边界。 |
| HistoryInput | 原固定历史内容身份（Backtest实际datasetId及固定正文/块身份）、symbol、原合法范围、适用schema/来源修订、经owner核证的实际不可变1s值/有界块及其manifest/覆盖/质量证明；按本次固定历史钟截取，不接受前端随意输入或可变缓存句柄。 |
| MarketSnapshot | fixedContentId, schemaRevision, 实际 adapterRevision/sourceRefs, demand/symbol, allowedFrom, cutoff（LIVE 为 LiveCutoff；HISTORY 为实际 evaluationAt/knownThrough，不伪造实时序）, coverage, availability, actualValues 或 protectedBlocks、qualityBasis（对应各值/块的实际适用质量修订及范围）；原值和实际版本固定，附能力及实际证据。 |
| FixedPageRequest | limit:正整数（≤实际固定读取政策的单页上界，按块/资源约束；最终容量待验）、cursor?；仅原固定身份、原范围及读位置，不能借游标扩大范围或改版本。 |
| CandlePage | fixedContentId, actualValues, pageRange, coverage, nextCursor?, availability；pageRange 是本页检查范围，未读后页不是缺口；原分块证据和内容修订随值。acquisition 路径见 MK-17。 |
| Coverage | requested, covered:Range[], gaps:Gap[], conflicts:Gap[], insufficientBeforeStart:Boolean, path:DIRECT/AGGREGATED, actualSourceEvidence；按实际字段/能力/范围说明，不以条数证覆盖。 |
| InputAvailability | status, reasons:Reason[], affectedPaths, actualRange（实际有证范围；缺证另列）；各依赖分别表达，不把部分可用说成全部可用。 |

<a id="availability"></a>
| InputAvailability.status | 语义 |
| --- | --- |
| AVAILABLE | 对准确所需路径/字段/位置、时间及覆盖已证可用；不是执行授权。 |
| INSUFFICIENT_RANGE | 在合法起点及实际连续范围内尚不足所需样本，例如未满N根；与请求区间内缺行/冲突不同，不为凑样本向前预热。 |
| UNKNOWN | 所需字段/覆盖/时序/质量无法证实、资源不足或内容已失效；具体 Reason 指明范围，诊断旧值不可用于执行。 |
| NOT_APPLICABLE | 已有输入能力不适用所需用途，例如只有最终15m而需要完整1s模拟观察；不造替代路径。 |

精确失败原因复用 [SYSTEM HTTP/类型][http] 的 Reason/Gap（例如 GAP、INVALID_FIELD、CONFLICT、CLOCK_UNCERTAIN、RESOURCE_LIMIT、CONTENT_GONE、SOURCE_UNVERIFIED）；不新增全局 READY 状态。内部拒绝/失败不必为每种原因映射新HTTP。 Java 查询/命令的结构、身份或作用域非法时按准确原因拒绝；CandlePage 只表示已取得的实际固定页，原页暂未准备或不可取得时返回类型化读取失败（Reason[]、必要原工作身份/状态；可实现为带原因的异常或等价结果类型），不伪造空完成页。获取 WAITING 是 PrepareView 工作状态，不是 InputAvailability.status。

### 调用边界

| 调用者 | 合法用途 |
| --- | --- |
| Strategy | 固定实际15m/必要1s、独立价格证据，组件纯算法不调用网络/库；EMA/SMA、种子、状态和 CLOSED_OFFSET(k) 位置由 Strategy 决定。 |
| Trading | 执行报价、模拟所需实际1s观察依据；Trading 唯一定义合法订单观察/成交及执行许可。 |
| Portfolio | 实际经济/估值价格依据；价格用途由 PRICE 提供，不让 Market 查询资本账或算 NAV。 |
| Backtest / Shadow | Backtest 固定历史钟与独立文件输入；Shadow 实际接收、核验和处理栅栏，按准确 scope 及控制使用。 |

Account 不反向调用 Market；沿现有允许方向由实际 owner 转交必要价格依据。所有模拟不取真实私有账户、凭据、Claim/Permit 或发送H，不因共享行情扩大交易权限。

<a id="simulation-rule-types"></a>
### 模拟规则实际DTO（MK-12附属）

两方法属于原MarketInputApi。SimulationRuleDemand={demandId,requestId,consumerContext（Backtest原临时配置动作或后续独立获准Shadow初始化；consumerSymbol必有，尚无run时scope缺省）,symbol,sourcePolicyRevision,requiredCapability=SIMULATED_SPOT_LIMIT_RULES,resourceBudget,originalWorkId?,expectedWorkRevision?}；后两字段同时出现且同原内容才是合法原有限重试。DemandKey新增同一实际来源控制下的明确规则用途；规则工作使用原DemandEntry/WorkEntry、requestId有效期/代次和实际sourceKey/预算，不用伪行情Range/粒度。RuleWorkView={demand,workId,workRevision,state:原WAITING/RUNNING/COMPLETE/PARTIAL/FAILED/CANCELLED,actualRuleBasis?,reasons,notBefore?}，COMPLETE仅表示本次所需规则证据及适用模型映射可证，并非运行许可。实际规则/证据结构及字段见本节下表：

| 字段 | 原实际含义 |
| --- | --- |
| market / symbol / assets / capability | Binance Spot，准确symbol/base/USDT，实际交易规则/订单类型/时效语义、来源能力及模型适用性。 |
| ruleValues | 无损tick/step、量价/名义金额条件及适用filters，原规则实际数值、范围/比较/适用条件/必要参考定义，禁止选取有利子集。 |
| feeUnits | baseUnit/quoteUnit为正精确记账单位，原来源字段及经验证映射/量化版本；不是账户commission实际费率，不从LOT step猜精度。 |
| evidence / identity | 原公开响应实际可读字段及来源语义、适配/能力/规则修订、取得/核验时点、适用性及内容身份；保实际值而非只hash。 |

实际准备、来源适配、预算及原工作结果主定义见[SOURCE](SOURCE.md#simulation-rules)。

<a id="shadow-live-fixation"></a>
### Shadow 实时发布头与首次截取（MK-16附属）

LivePublicationDemand={原DemandKey/真实SHADOW运行的合法Shadow或Strategy消费者上下文,准确symbol,适用原需要1s目标/相关合法范围/fields/capability及实际预期政策}；LivePublicationHead={真实inputEpoch/acceptedSeq,实际发布时间/可读时间及相关头、真实已完成目标/覆盖/质量和原相关范围修订、实际适用证据/Reason}。仅M既有不可变发布头/原有界范围信息的只读诊断，不首次固定F、不准备/取源、不锁定交易资格；缺证保真实范围。普通大范围实际页查询门外，头不得用最大seq代真实必要成员。原FixedInputRequest增加可选mode=CUTOFF_ONLY（仅S经真实原Shadow正式首次固定后台路径、原cutoff为空），expectedRelevantPublication（实际准备的相关头/必要目标与覆盖依据）及exactRequiredRanges（原真实需求的有界描述）。原普通freeze不传则保持。

1. M实际发布按原真实source epoch及不可变内容/质量头单调有效顺序，使用普通自有短发布保护：在同一实际发布原子边界读取/更新实际相关头、核验发布序、覆盖及真正已知时钟；REAL相关自有头仍按原REAL门后取M短保护发布；独立Shadow消费者只短取M本地保护（不取REAL门），禁止持M保护再取REAL门或等待S/T/P/DB。M无反向依赖/业务准入；真实必要失效必须进入实际可核发布头，若头发布失败/未知，最终读侧不复用已知旧正常头；真实旧发布者封闭及epoch按原MK-12/15/22。
2. CUTOFF_ONLY在原实际Shadow scope保护下被调用，M仅在真实短发布保护中比较相关头/范围/完成/质量及可知时钟，若真正所需头变化或不能证明原适用，则返回STALE_INPUT/UNKNOWN，明确本次未捕获F；无关更新只有实际可证不影响相关前序/固定需求才可继续。成立则以实际时钟及原evaluationAt/knownThrough合法边界捕获真实LiveCutoff及有界受保护原固定内容/版本索引引用（非大复制/大计算/联网），返回MarketSnapshot含actual cutoff、真实范围/覆盖及必要可读证据；实际捕获后即有F，若后来前序不齐也不能改F。M不自行证明T旧单或P经济已成；Shadow按原真实F及S/T/P实际前序核。后续门外原freeze/readFixedPage/readPrice须携相同真实F、按原合法需求及实际可读版本核，缺引用CONTENT_GONE不换最新；releaseFixed只释自有引用，不删实际正式依据。正式首次截取由S自身合法消费者在recordShadowFence内捕获；Shadow诊断、T观察、P合法估值各用自己的实际ConsumerContext/DemandKey。原固定F的真实身份、作用域及发布版本可供同scope合法兼容需求复核/固定（M核各消费者实际权限及相同F/原值，不能把一个消费者的fixedContentId及游标当另一消费者的读取权），或沿允许方向交付实际不可变值及原证据。原固定引用保持到所需可靠证据保全，释放仅自身，普通共享M内容不共享权限。CUTOFF_ONLY不放宽实际字段/完成/质量、不会以header冒充正式输入全文。实际临时引用/头的资源约束沿R06，有界失败不假成功。
3. M真实捕获与S可靠登记之间由SH-09原待固定窗口保护，不要求M写S表/持M锁跨COMMIT、不另建永久freeze账；实际时间/发布/保护及故障原顺序留工程。原其他freeze/readPrice首次捕获语义保持；对同一Shadow正式轮，非正式诊断/观察调用不得冒充正式F，后续正式需求不能另捕新F。

| 增补验收（保原MK行） | 输入 | 预期 |
| --- | --- | --- |
| MK-SH-T01 | 诊断头变化、合法无关更新、实际捕获后更新 | 区分未捕获/真实F，固定值/覆盖可核，绝不移F。 |
| MK-SH-T02 | 真实发布失效/epoch及故障，独立Shadow与REAL | M短保护单向、实际失效/未知限制，不取REAL门或假最新值。 |
| MK-SH-T03 | CUTOFF_ONLY后缺实际页/资源不足、错误scope | 真实截取与实际完整正文分开，缺证/释放准确，不反向取owner。 |

全部增补验收NOT_EXECUTED；实际Shadow首次F窗口见[SH-09](../shadow/EXECUTION.md#sh-09)，S自身可靠登记见[Strategy](../strategy/CONTROL.md#strategy-shadow-lifecycle)。

<a id="freeze"></a>
### 冻结、读取及释放

1. 核原需求、symbol、scope/用途、粒度、字段、来源能力/政策、明确请求范围。REAL/Shadow 无自动接续对象从 Asia/Shanghai 业务日当日起准备；有仍需接续对象按最早真实必要日期，已结束对象及仅锁定持仓不独立扩大范围。实际合法起点由原 owner 提供并核准；新REAL周期不继承旧计算状态。Backtest 按所选正式区间，不套当日起点或额外60天总上限，不增加指标预热。
2. 固定实际输入边界：LIVE 由 Market 捕获/校验有证发布 epoch+acceptedSeq 高水位、实际截取及 knownThrough/evaluationAt；数据源发生/内容范围必须合规，且在实际截取前已收到、核验、发布。不得让后来内容、源时间早但接收/核验迟到的值进入旧截取；不根据 receivedAt 单独决定先后。一个正式轮共用同一 LiveCutoff 及一致业务修订：首次 Market freeze 或合法 readPrice 实际固定并返回该边界，后续同轮读取须核原完整截取及实际对应版本（无法再取得时返回缺证，不切到最新头）；不同品种的必要BNB价格也按同一实际可知边界读取其自身证据。跨模块实际经济/控制核对与最终提交由消费者编排。
3. HISTORY 从准确固定历史内容按合法历史钟取已经完成的细根（endExclusive 到达），没有历史真实接收证据标 HISTORICAL_AVAILABLE_AT_CLOSE，不伪造网络延迟或实时序。Backtest owner 核数据集身份、正文/manifest及实际固定分块后，将相应不可变值和证据经公开类型交 Market 纯处理/固定能力；不反向访问 Backtest 私表、目录或读取最新普通行情代替。具体文件格式及原历史推进见[DATASET](../backtest/DATASET.md#dataset-data)、[EXECUTION](../backtest/EXECUTION.md#bt-17)及唯一DATABASE。
4. 读取 MK-15 兼容不可变头/有证固定块或上述合法固定历史值；根、字段、完成/前缀、覆盖、可知、质量、修订及路径逐项核对。FORMING 仅用当时已证前缀，需1s聚合按 MK-14，直接15m与聚合不混加；起点前不读、不补前缀、不延后正式起点、不拿更早根替代缺失准确位置。已有15m完成根不能倒推当时FORMING/模拟盘中秒。正式读取不能仅用页面K线/显示价证明当前真实成交有效。
5. 返回实际不可变值或按原边界受保护的分块引用。范围可大，使用有界分块和总资源约束；全部实际所需输入无法固定时按真实范围返回受限/等待，不暗缩请求、降低精度或宣称完整。大范围覆盖/实际引用按有界块表达，不因元数据截断误报完整。已固定值与后来头更新/更正分离；本轮固定结果含实际适用质量/内容修订，不能以截取后写入或更正的DB当前头回填旧截取；既有持久历史根也须有证可供用及其原版本。需要重新判断资格时读当前适用质量/价格头并按原owner复核，不改原证据。
6. readFixedPage 核需求/消费者、scope/symbol、固定内容及原游标，沿原固定块读取，不延长许可、不触发外部准备、不切换最新内容。原引用失效 CONTENT_GONE；有证仍在的独立固定值可读，不能将丢失块用新版本补齐。需求释放封新 freeze/prepare，不使仍需的准确固定引用失去原身份；仅实际原owner可读/解除其引用，已封闭业务不得借此复活。releaseFixed 仅解除本需求持有的相应固定引用，重复安全；不得释放其他消费者或已由业务 owner 持久保存的实际证据。

**正式证据交接：** Strategy 保存实际原输入、来源/质量/版本、必要聚合、指标前态/结果/种子与样本数、正式连续状态及关键依据；按 R07 不强制保存普通逐轮完整明细，但保原轮防重复、可信进度及未完阶段。Trading 保存实际模拟观察依据，Portfolio 保存经济价格证据及实际使用修订。同轮共享实际依据可一份多引用，不能只保存 hash、snapshotId 或缓存地址。消费者在自身可靠保存必要证据后释放临时引用，不引入永久 Market freeze/ACK 账本。普通读取失败、引用失效或正式保存未知沿实际 owner 原恢复保护，不由 Market 补发正式轮。

**时间与隔离：** 后来补得历史只用于之后合法输入；REAL/Shadow 不补漏轮、停机H/止损或离线模拟成交。Shadow 的完整秒是否可观察还须由 Trading/Shadow 按实际核验、处理序、控制与可靠栅栏判断；收到1s不推进第二正式轮。Backtest 不跳秒或评估点。默认正式15秒可配置、普通5秒及图表行情驱动更新相互独立。

**数据操作：** 只读原固定内容及 MK-15 权威视图，不创建正式轮/资产/订单或写新行情；固定引用为有界临时资源，释放不删DB和正式依据。详细留存见 [Strategy 原留存][history]、[R07][r07]，模拟模型仍由 [R10 Shadow/Backtest][r10] 和原共同合同承接。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-16-T01 · V-02/04/12/13 / X-07/10 | 同symbol REAL/Shadow 不同 allowedFrom/knownThrough，另一个symbol及已结束/锁定对象，业务日跨UTC日期 | 合法兼容值可共享，起点/截取/运行状态隔离；准确日期，旧对象不扩大范围，不跨scope/symbol，不额外预热。 |
| MK-16-T02 · V-02/19 | LIVE 源早接收、截取后才核验；新根/更正于冻结后发布；另一epoch序 | 按实际 evaluationAt/knownThrough/epoch+acceptedSeq 及接纳边界，固定原值不变，迟到仅进后续合法输入。 |
| MK-16-T03 · V-02 / X-07/10 | 12:07起点、库有12:00前缀；CLOSED_OFFSET(k)缺根，N样本不足；仅15m要求1s | 不补前7分钟、跳根或改起点/N/k；区分 INSUFFICIENT_RANGE、UNKNOWN、NOT_APPLICABLE；独立合法展示不受影响。 |
| MK-16-T04 · V-02/04/12/13 / X-07/10 | freeze 后新值/缓存淘汰；原cursor、错误consumer/symbol/范围、原引用失效 | 原引用有效只读原内容，失效CONTENT_GONE；拒跨作用域及新修订补旧；freeze/readFixedPage 新增外部取数0。 |
| MK-16-T05 · V-04/12/13/19 / X-07/10/23 | 消费者保存实际证据后释放；另一引用仍在；普通无动作轮及正式保存未知 | 证据仍可核原值、版本、状态；不以缓存指针代替正式依据，不重复正式轮；仅释放本需求，不删他者。 |
| MK-16-T06 · V-12/13 / X-07/10 | Backtest固定历史钟、Shadow迟到秒/断线/恢复；旧已封闭控制边界 | 无未来数据或伪造历史接收；不补旧成交/H/止损，不跳历史秒/正式点；不访问真实私有接口，具体17.150/17.200/17.250观察顺序留共同模拟合同。 |

---

<a id="mk-17"></a>
## MK-17 Backtest独立数据集获取

**MarketDatasetInputApi** — 仅为 Backtest 数据集管理的明确创建需求提供本次新1s历史获取及固定分块，不是 Market 另存入口，不要求先存在回测运行，也不取得历史推进槽。

```java
interface MarketDatasetInputApi {
    PrepareView prepareNewDataset(DatasetInputRequest request);
    CandlePage readAcquiredPage(ConsumerId consumer, AcquisitionId id, FixedPageRequest page);
    void releaseAcquisition(AcquisitionId id, ConsumerId consumer);
}
```

### 输入 / 输出

| 对象 | 字段及边界 |
| --- | --- |
| DatasetInputRequest | acquisitionId（本次明确新获取稳定身份）, consumerId（Backtest实际创建/保存责任，服务端核 ConsumerContext 无运行scope）, symbol（同时为consumerSymbol及证据品种）, range（有限半开实际1s区间）, granularity=1s, fields（共同模拟所需字段）, sourcePolicy, resourceBudget（实际有限计划、页/文件/字节、分块及时间/重试预算）。不强造 businessRunId。 |
| 获取响应 | PrepareView 复用 [SOURCE 工作合同](SOURCE.md#work-contract)，含准确 demand:DemandKey 与 acquisitionId。原状态查询 readWork(demand,workId)，不另建HTTP。COMPLETE 仅表示原获取覆盖合格，不是数据集已保存；已获覆盖与当前保留块独立。 |
| readAcquiredPage | 原 consumer/acquisition、固定页游标及有界 limit → CandlePage（本次已核验不可变1s值、原固定内容ID、实际来源/覆盖/质量及 nextCursor）；不得返回其他 acquisition 或普通缓存中的值。未取得下一块明确 WAITING/受限，已失效且不可证 CONTENT_GONE，不用新内容充原块。 |

原 acquisition 同键同内容复用原关联及可证进度，异内容拒绝；新数据集有独立新获取身份，不用旧已完成工作、旧缓存或图表数据冒充。本次获取内允许兼容分块/重叠去重；真实共享在途来源须满足各自本次新获取证据及原预算，不把已有旧内容当本次取得；物理共享及明确重试细节由 SOURCE 核原语义。数据集身份与 Market 固定内容/获取身份不同。

### 处理及交接

| 顺序 | 处理 |
| --- | --- |
| 1. 明确准备 | Backtest 数据集管理入口提出实际新获取及固定范围；核调用者、准确symbol/1s/字段/来源政策、资源预算，独立于运行存在。没有活动REAL/Shadow、凭据、真实本金或历史推进槽也可准备；禁止浏览器直接构造此内部需求。 |
| 2. 有界获取 | 由 SOURCE 执行固定有限页/文件、解码、时间及原重试预算；按实际源能力算分页，不以单页上限当总范围上限，不设额外60天总范围上限，不用Key或其他symbol绕限流。逐页 MK-13 校验、MK-14 去重/冲突、核实际网格与接缝；仅完整已证部分计覆盖。普通15m或已有1s缓存不替代本次新获取。 |
| 3. 逐块交付 | 本次已证1s内容按原获取/实际内容修订固定，有界分块读取，不要求整份数据集装内存。readAcquiredPage 只读已准备块；未就绪观察原状态，不因读取启动新获取。消费者可靠复制本固定块全部实际正文/清单证据后（同一块分页时须复制完整块），可用 MK-16 releaseFixed(原获取关联的DemandKey, fixedContentId) 释放本块临时引用（设计级复用，不另建永久ACK）；原获取工作按实际剩余预算和空出的容量继续已授权计划，不能因重复查询扩展范围。每个已交付块的实际身份、范围和覆盖可核，nextCursor 绑定原获取及下一准确块/位置；后续计划尚未完成，即使下一块暂未准备也保原续读位置（按实际等待原因读取，不能报完整末页），继续读取不要求已合法释放的前块仍驻内存；不因释放前块而重取新值或重置预算。缺段不拼成完整；无资源等待或受限。 |
| 4. 保存责任 | Backtest 自行保存固定正文、来源/格式/原精度、请求与实际范围、内容身份、完成/覆盖、缺口/质量及校验清单；只有正文、块边界、manifest及管理信息可靠一致才由其发布 READY（准确保存，不保证任意策略/区间适用）。Market COMPLETE/返回hash/HTTP成功不证明可靠保存，不建数据集目录或第二份持久回执。 |
| 5. 释放与失败 | releaseAcquisition 仅释放准确获取自有临时需求/工作/块引用，原已消耗来源预算不退，其他合法消费者/独立数据集及正式证据不受影响；旧任务/回调按 SOURCE 原封闭规则处理。若部分缺段或获取失败，返回实际范围及原因，原范围内有限补取，耗尽 PARTIAL/FAILED；不自动换键循环下载。 |

长范围获取按真实块及实际总资源分配，先保障实时必要业务；不得因内存/磁盘压力静默删样本或让原获取无界等待。释放已复制块不影响 Backtest 已独立保存的正文，亦不让 Market 假装仍持有可读原块；实际保留范围与原已获覆盖应区分。若需续存原保存操作，只有能证明原选区**原实际内容**才可接续缺块。

### 异常及用途边界

| 情况 | 处理 |
| --- | --- |
| 来源等待/429/418、原页预算耗尽、缺页/冲突、字段不适用 | 保有证子范围、具体缺口及来源限制，遵循 [SOURCE 原有限预算](SOURCE.md#page-retry)；不以换键重试或短页证明完整。 |
| 原获取引用丢失、源内容已变化或保存中断 | 原内容可证才按原 Backtest 保存 operation 续存；不可证或原来源失效，明确 CONTENT_GONE/实际失败，由 Backtest 可靠记录保存失败及部分正文，不能重新下载当前版本冒充原内容。 |
| 保存提交/响应未知，或已存正文损坏 | Backtest 查原保存 operation/实际可靠内容及清单，不由 Market 代判失败或READY；未完成、来源失效、正文损坏分开。 |
| 后续改名/更正/换区间/删除 | 名称说明由 Backtest 管；保存后的正文/身份固定，纠错或补来源新建数据集，不建修订链。活动引用保护、失败部分安全清理、墓碑及可靠回执按 [BT-06活动引用](../backtest/DATASET.md#bt-06)、[BT-07/08删除及清理](../backtest/DATASET.md#bt-08)、[BT-09原结果](../backtest/DATASET.md#bt-09)；历史任务的正式依据不随正文删除，原结果不能被新内容重写。 |

已保存数据集可离线重复使用，各回测运行独立资金、状态、订单和经济结果；无需重新订阅或下载。只有合法已知完成1s按历史钟参与共同模拟；不读真实私有账户，不用公共/虚拟BNB，不以前置预热改变起点，不用终值15m代盘中输入。Shadow 不自动生成数据集，图表不提供另存入口，REAL周期清理不删除 Backtest 文件。

**数据操作：** Market 普通15m库不保存本次大范围1s数据集正文，不建普通长期1s表或永久获取任务账本；本次获取临时块受有界资源和原引用保护。Backtest 管理信息及固定文件按 [Backtest 数据集合同](../backtest/DATASET.md#dataset-contract)、[R10 Backtest][bt] 已由[BT-03/04](../backtest/DATASET.md#bt-03)及[唯一DATABASE](../../03-DATABASE.md#backtest-data)正式定义，Market不新增保存表或重复定义其事务。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| MK-17-T01 · V-12/19 / X-07/10 | 普通缓存已有同区间，创建新数据集；同acquisition重复/异内容、另一symbol；无运行 | 必须本次明确新1s获取，原同键复用/异内容拒，不跨币种；不伪造运行/历史槽、不启动私有调用，不使用旧缓存或15m冒充。 |
| MK-17-T02 · V-02/12/19 / X-07/22 | 多页/归档，满/空/短页、重复、缺段、冲突、429/418及原预算耗尽 | 实际网格、来源/完成/覆盖齐才完整，原工作有限补段，准确PARTIAL/FAILED/等待；不换键无限续试、不跳页或造1s。 |
| MK-17-T03 · V-12/19 / X-22/23 | 大范围获取，分块交付、原页重复读取、消费者可靠复制后释放块、其他实时任务竞争 | 已有块只读，不隐式发起新获取；原块原身份，释放仅自有引用，原计划有界推进；不把全文件入普通缓存，优先必要实时业务。 |
| MK-17-T04 · V-12/13/19 / X-07/10 | 本次固定块取得后普通缓存更正/淘汰、另一个数据集、源失效；保存中断/未知 | 独立原值不被替换，原内容可证才续存；丢失明确CONTENT_GONE，Backtest 查原保存操作，失败/部分/损坏不冒称READY。 |
| MK-17-T05 · V-12/13/19 / X-07/10/22/23 | 已保存数据集多任务复用，旧结果、图表加载、Shadow观察、REAL结束及正文清理 | 固定内容不随普通库/周期变化；独立模拟状态、不补离线秒、不用未来值；P04核安全删除、活动引用、墓碑及可信续跑，正式依据不删。 |

---

<a id="verification"></a>
## 迁移与待验（M01 自检入口）

本文件按精简 CHART 格式展开五项内部功能；没有新的 A/B 类决议。C 类技术细化：统一 rootKey 字段语义，区别归一候选、原内容身份、发布代次和持久状态；保留原 Java 公开入口，补充固定历史输入的实际有证分块参数、固定块读取/释放复用和新数据集获取关联原 demand/work；状态/覆盖按实际路径表达。上述选择不新增持久对象或 HTTP，不改变原业务范围。物理接口实现、容量、来源端点及故障方案尚未验证。

| 原 RW01 详细验收组 | 本稿承接 |
| --- | --- |
| verify-market-input 第1、2项：ms/us、完成证明与冲突 | MK-13-T01～02、MK-14-T02 |
| 第3项：真实零成交、前导零秒、90/120及累计去重 | MK-13-T04、MK-14-T01/T03 |
| 第4项：12:07起点、CLOSED_OFFSET(k) | MK-14-T04、MK-16-T03 |
| 第5项：接收/核验、冻结及迟到/更正 | MK-16-T02 |
| 第6项：新数据集/Shadow晚到、缓存淘汰/多symbol及资源/备份 | MK-15-T05、MK-16-T05～06、MK-17-T01/T03～05 |
| 第7项：跨用途freeze、固定游标/失效、新获取 | MK-16-T01/T04～05、MK-17-T01/T04 |
| verify-market-storage 3项：窗口、正常/冲突/失败恢复、真实PG并发 | MK-15-T01～05 |
| 其余来源/价格/图表及联合覆盖 | [Market README](README.md#verification) 汇总原 [Market验收][verify] 映射；原全部用例行保留。 |

D 类开放事项：R06 全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、R04实际组件输入/状态隔离、原 B-03 来源能力及全部适用 V/X、NOTE、B/N 继续保留（[待验原文][notes]）。重点真实来源端点/单位/精度/格式切换/完成与覆盖、PostgreSQL并发及ACK丢失、失效持久失败/崩溃后保守重核、全程序内存/引用/解压/历史负载和真实门竞态、正式证据及固定数据集恢复。所有工程用例 NOT_EXECUTED；静态示例不证明 Binance 实际能力、吞吐、可靠恢复或模拟成交率。

M04 已统一需求/工作、固定截取、cancelWork 和实际证据品种/消费scope 合同；[SOURCE][source] 主定义获取、[PRICE][price] 主定义价格及共同门内发布/复核。P03/P04 原责任保持；本次正式迁移已统一正式文档入口/外部锚点，PENDING 有效决议及原待验保持。

[返回功能目录](#functions) · [CHART](CHART.md#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[data]: ../../03-DATABASE.md#data-semantics
[db-market]: ../../03-DATABASE.md#market-data
[kline]: ../../03-DATABASE.md#table-market-kline-15m
[issue]: ../../03-DATABASE.md#table-market-quality-issue
[resources]: ../../02-SYSTEM.md#resources
[http]: ../../02-SYSTEM.md#http-contract
[quality]: INPUT.md#mk-13
[source]: SOURCE.md#mk-11
[price]: PRICE.md#price-api
[history]: ../strategy/HISTORY.md#retention-contract
[r06]: ../../01-INDEX.md#joint-market
[r07]: ../../01-INDEX.md#joint-history
[r10]: ../../01-INDEX.md#joint-contract-navigation
[bt]: ../../01-INDEX.md#joint-backtest
<!-- 原引用 [bt-v3] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/BACKTEST.md（仅追溯，非现行执行依赖） -->
[verify]: ../../04-DEVELOPMENT.md#p02-market-verification
[notes]: ../../04-DEVELOPMENT.md#decision-verification
