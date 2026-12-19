# Market｜行情

[手册索引](../../01-INDEX.md#market) · [功能目录](#functions) · [接口约定](#http) · [数据分卷](../../database/MARKET.md#ownership) · [开发与验证](#delivery)

本人从首页输入基础币，进入对应的 USDT 现货窗口。看行情不需要激活真实账户。先看本地有哪些数据，再按实际需要补齐。页面始终分开显示**光标所指的 K 线、最近真实成交及其时间、运行判断及其时间**。

Market 只负责公开市场事实和可用性。没有对其他业务模块的直接依赖，不读取私有余额、密钥或下游表。Strategy 决定指标和判断，Trading 决定委托与模拟成交，Portfolio 负责资产、成本与净值，Backtest 保管独立数据集，Shadow 控制实时模拟。页面、账户启用和交易授权各自独立。

<a id="functions"></a>

## 功能目录

| 功能 | 本人或调用方要解决的问题 |
| --- | --- |
| [MK-01 进入交易对并查看状态](#status) | 是哪个市场，当前能看什么，价格和连接是否可靠 |
| [MK-02 图表、历史拖动与实时更新](#chart) | 如何看量价、均线和缺口，如何接上新变化 |
| [MK-03 准备、重试、取消与离开](#prepare) | 哪些位置要取，如何查进度和结束本页需求 |
| [MK-04 本地历史管理](#history) | 如何清掉一个交易对的普通历史且不误删正式依据 |
| [MK-05 需求与缺段获取](SOURCE.md#demand) | 谁需要哪些字段，哪些请求可以共用 |
| [MK-06 来源限制与连接恢复](SOURCE.md#limits) | 何时可以访问，出错后如何继续 |
| [MK-07 现货规则与模拟准备](SOURCE.md#rules) | 如何核交易对，回测和模拟按什么规则预览 |
| [MK-08 K 线校验、合并与更正](INPUT.md#normalize) | 哪些值可用，重复、零成交和异值如何处理 |
| [MK-09 形成根与历史准备](INPUT.md#formation) | 中途启动、指标历史不足时怎样取数 |
| [MK-10 固定每轮输入](INPUT.md#freeze) | 怎样证明这一刻能知道什么 |
| [MK-11 回测数据取得与交接](INPUT.md#dataset) | 如何取得独立数据，执行时如何隔离未来内容 |
| [MK-12 当前成交与模拟参考](PRICE.md#trade) | 最近真实价格何时过期，模拟建单能用哪一秒 |
| [MK-13 执行盘口](PRICE.md#book) | 哪一侧报价适用，缺失时限制哪些动作 |
| [MK-14 BNB 估值及实扣费用折算](PRICE.md#bnb) | 当前储备、预计费用与迟到扣费怎样分别取价 |
| [MK-15 使用前复核与价格失效](PRICE.md#recheck) | 价格在判断后改变或失效，如何保护已发生的责任 |

<a id="http"></a>

## 页面接口约定

下文 `M` 代表 `/api/market/{symbol}`，例如 `/api/market/BTCUSDT`。`/api/market/history` 是首页固定路径。所有入口遵守[同源与会话](../../02-SYSTEM.md#access)、[请求范围](../../02-SYSTEM.md#http)和[统一返回](../../02-SYSTEM.md#operation)。禁止页面提交来源地址、任意文件名、账户、限额或授权范围。

- **只读请求。** GET、HEAD、SSE 均不创建需求、不联网补缺、不产生判断或清理。会话失效清理旧范围。已有可信部分可返回 200 并列 `reasons[]`，无数据、未启用、受限和读取失败分别表达。
- **命令。** POST 用 JSON、精确 Origin 和 CSRF。顶层含 `operationId, target, symbol, payload`，按动作另带 `expectedRevision, confirmation`。核路径与目标一致。窗口动作在 `payload` 中带 `windowId, windowGeneration`，核本人会话、进程、数据身份与当前页面实例。各命令其余业务字段也放入 `payload`。命令结果均为 `OperationView`，业务结果放 `data`。`APPLIED` 只证明已完成所述动作，例如已登记需求，不保证全部行情已取得。
- **表示。** 未标 `?` 的字段必有。`?` 仅在所述条件不适用或缺证时可缺，缺证给原因。ID、游标、修订及代次是不透明或无损字符串。带 `Us` 的时点为 UTC Unix 微秒，时长标明单位。范围 `[fromUs,toUs)`。数量、价格、笔数等按[无损表示](../../03-DATABASE.md#values)传输。开关为布尔，状态为枚举，列表可空。
- **重复及未知。** 先核读取权限、原键及规范内容，同键不同内容返回 409。原结果可证则复用，不能判定时显示待核。临时操作按[原身份与生命周期](SOURCE.md#identity)处理。404、空列表、丢响应或重启均不足以证明原命令没有发生。普通刷新与原操作查询按[有界读取](../../02-SYSTEM.md#events)分别处理。

<a id="status"></a>

## MK-01　进入交易对并查看状态

首页提交基础币后才规范化首尾空白及大小写，按支持的资产代码校验字符、长度和唯一 USDT 现货标识。`btc` 定位 BTC/USDT。拒绝路径、歧义输入、非本范围计价及杠杆、合约产品。BNBUSDT 只供适用公共用途，不开放策略交易。不逐字查询、不扫描全市场。优先唤起同币原窗口，重复窗口各有独立身份。换币回首页另开。

**GET `M/status`**　默认只需路径交易对。返回以下当前视图。查询指定临时操作时按下方说明增加原窗口和操作键。

| 字段 | 含义及页面处理 |
| --- | --- |
| `symbol, baseAsset?, quoteAsset?, marketStatus, ruleRevision?` | `UNVERIFIED / ACTIVE / SUSPENDED / DELISTED / UNSUPPORTED`。按[可靠市场依据](SOURCE.md#rules)核定资产及状态。待核显示「交易对待核」。曾经有效的停牌或下架交易对仍可查可信历史 |
| `feeds[]` | 逐项列实际相关的 15 分钟、秒线、成交、报价及适用 BNB 来源。各项含 `kind, enabled, connection, freshness, coverage[], persistence, lastValidUs?, notBefore?, reasons[]`。`kind` 按 `KLINE_15M / KLINE_1S / TRADE / BOOK / BNB` 区分，`coverage` 列实际已证的半开区间。`persistence` 为 `SAVED / PENDING / FAILED / UNKNOWN / NOT_APPLICABLE`，特指对应范围的保存情况。按[连接与等待](SOURCE.md#limits)区分未开启、连接中、断线、陈旧、限流及解除时间待核。不披露其他窗口或运行明细 |
| `lastTrade?, observedAtUs, revision, reasons[]` | 有最近可信成交才给 `lastTrade`，含 `price, earliestUs, latestUs, ageUpperUs?, validUntilUs?, availability`。价格单位 USDT/基础币。`availability` 用[字段可用性](INPUT.md#value)，过期标 `INVALID` 并给 `STALE_PRICE`，只有旧值可查时不得显示为当前有效。时间不精确显示区间。按[当前成交](PRICE.md#trade)处理有效、过期和待核 |
| `outcome?` | 指定 `operationId, windowId, windowGeneration` 时只读对应图表或模拟规则临时操作的原结果。原上下文无法证明时明确不可取，不代答为最新工作 |

进入先读本地。只开窗口、看策略、刷新或重连不下载。本人实际进入图表需接续行情时执行 [MK-03](#prepare)。交易对缺证时，由实际准备核公开身份。在核实前，已有历史、拼出的名称或一笔价格都不授予交易资格。

主价到期主动灰显最后可信值、原时间和「已过期」。根据服务端观察时间、最坏年龄与传输耗时上界保守扣减剩余有效时间。无法证明仍新鲜、页面恢复可见或时钟异常时先标待核再重读。无可信值显示「—」。浏览器计时不决定后台许可。

<a id="verify-status"></a>

**验收**　无真实账户时能看已有历史。打开策略页或重复刷新，外部获取次数为零。两个同币窗口独立，迟到响应不能覆盖换代后的窗口。停牌、无行情、价格到期和本页请求失败能分别识别。

<a id="chart"></a>

## MK-02　图表、历史拖动与实时更新

### 读取与显示

**GET `M/chart`**　首次 `mode=RECENT`。以本次可核的当前 15 分钟开盘边界 E 固定预期完成区间 `[E−1000×900000000,E)`，形成根单列。`mode=RANGE` 同传对齐的 `fromUs,toUs`，仅查询已过的完成位置。`RECENT` 不带起止。两种模式均可带 `limit`，默认 1,000，取值 1～1,000。每个查询最多 1,000 个完成位置，缺口也占位置。`limit` 限单页，不改变查询总范围。已有本页需求可带 `demandId`，必须核窗口归属。续页用 `cursor`，绑定首次查询、方向、需求、原 E、内容修订及下一准确位置，不重算 E。失效返回 409，重读原可见范围。查完本区间，继续向前拖动另按更早的 `RANGE` 读。

| 返回字段 | 读取规则 |
| --- | --- |
| `symbol, interval, fromUs, toUs, observedAtUs, revision` | `interval=15m`。同一视图固定真实范围与读取修订，时钟边界未证时不假定最近完成位置 |
| `candles[], forming?, gaps[], reasons[]` | 完成值按开盘时间升序，每个位置最多一条，查不到列 `Gap`。形成值仅最近视图且确有可用内容时返回。每根按[行情值](INPUT.md#value)给时间、OHLC、四项量额、笔数、质量及修订，缺字段不抹掉其他可信值 |
| `nextCursor?, streamCursor?` | 当前查询仍有未返回位置才给下一页游标，先取靠近右端的位置，页内按时间升序。仅能证明本次读取与原订阅的接续位置时给流游标。分页游标不作推送依据 |

读取先取相容的内存值，再按[完成根键](../../database/MARKET.md#kline)查库，联合未解问题核对应字段。固定读取修订，不能将不同版本拼成同一页。读取失败时可返回独立可信的内存子范围并列原因，完全不能可靠读取则返回 503。临时分页引用有界，结束或过期即回收。

默认跟随最新，拖动历史时保持可见时段，返回最新重新读最近区间。仅本地不足且本人实际请求新范围时准备该范围。按位置合并重叠页，版本不明重读受影响段。浏览器约 3,000 个位置为初始验证值，含均线所需最多 98 个前置位置。前置也计入单批上限，不能在开图时另下载 98 根。优先释放远离可见区的普通内容，仍保留必要的最新状态。

| 图表项 | 计算与显示 |
| --- | --- |
| 主图、成交量副图 | 共用时间轴和光标。收高于开为绿，低为红，相同中性。光标显示该根量价、时间和指标。形成值随有效替换重算 |
| 价格 MA7、25、99，量 MA5、10 | 取截至该位置连续 N 个可信收盘价或基础币成交量之和除以 N。形成根只用当前合法临时值。缺样本或字段时仅相应值显示「—」 |
| 成交量、成交额与主动买入额占比 | 用原基础币量和 USDT 额。同根同版 `100 × takerBuyQuote / quoteVolume`，分母须正。例 123/205 显示 60%。不用收盘价反算成交额 |
| 涨跌幅、振幅 | 开盘价为正且所需字段可信时，分别按 `100 × (close−open)/open`、`100 × (high−low)/open` 计算百分数 |

计算用原值，舍入仅供显示。补缺或更正时重算受影响的窗口，不回流正式策略。实盘和实时模拟的判断页签可切换或拖开并排，切换保持各自打印开关。打印由 Strategy 按运行提供，图表不产生判断、盈利记录或打印历史。

### 图表事件

沿用[窗口唯一 SSE 入口](../../02-SYSTEM.md#events)的 `chart` 事件。核会话、窗口、交易对、已登记需求、订阅与代次。公共行情无运行 `scope`。`payload` 含 `demandId, interval, change, fromUs, toUs, revision, candle?, quality, reasons[]`。单根区间起点即根位置。`change` 为 `FORMING / CLOSED / CORRECTED / QUALITY / RESET`。仅有可用内容时给 `candle`。可合并同根临时更新，完成、质量和更正至少保留准确失效范围。`quality` 沿用相应字段的 `fieldQuality[]`，整段不明时按范围标记未知。

先接收授权范围变化再读权威视图，或以可靠游标接续。只清除本次已覆盖的变化。序号跳跃、换代、慢端丢失、发布未证或重连时，按原范围合并重读图表和状态，必要时重新建立可见区基准。旧订阅消息直接丢弃。连接只通知已有需求，重读不重开下载。价格时效按真实成交独立核，不用 K 线事件替换顶部成交时点。

<a id="verify-chart"></a>

**验收**　1,000 个位置缺 3 个时显示 997 个有效位置及 3 个缺位，形成根不占名额。拖动后新根到达不跳回最新。完成根后到达旧形成值不得覆盖。读取只覆盖修订 8，期间已通知到 10，则保留剩余变化并合并一次后续读取。断线补读不发起交易或历史准备。传 `limit=2`、原范围 5 个位置且中间一个缺失，按 2、2、1 个预期位置分页，不能跳过缺失去取前一根。

<a id="prepare"></a>

## MK-03　准备、重试、取消与离开

本人首次进入图表时先看本地，再由该动作显式登记本页实际需求。只打开本币 15 分钟所需能力，不连带启动秒线、盘口、BNB 或账户读取。先接续实时更新或记录接续缺口，再固定本次 E、范围与截止，核历史和实时接缝。每页同时只跟进一项有限历史工作。

| 请求 | 业务输入 | 结果 |
| --- | --- | --- |
| POST `M/chart/prepare` | 首次 `mode=RECENT`，首次无 `demandId`。已有需求附 `demandId, demandGeneration`。新增 `RANGE` 另给与图表一致的起止 | 登记或复用实际需求，返回 [WorkView](SOURCE.md#work)。本地已足也须给出实际覆盖。不能滚动扩大原工作 |
| GET `M/chart/works/{workId}` | 查询带 `demandId, windowId, windowGeneration` | 原消费者的 `WorkView`。只读原进度。结束后重读对应图表，当前质量以实际视图为准 |
| POST `M/chart/works/{workId}/cancel` | 原需求及代次、工作修订作为 `expectedRevision` | 只取消本消费者本次历史获取，返回该工作视图。已终结则给原结果。保留实时需求 |
| POST `M/chart/demands/{demandId}/release` | 原需求代次、本人离开对应窗口 | 返回 `demandId, demandGeneration, released, sharedUseRemaining`，最后一项只表示仍有人使用。封闭本页后续工作及订阅 |

本人明确重试仍走准备入口，新操作带原 `demandId, demandGeneration, retryWorkId, expectedRevision`，不传模式或新范围。仅重核原范围缺段。工作尚在途复用原关联。限制仍有效则显示可证等待。取消或释放后不复活。初次回包丢失且没有工作号时，由 [状态查询](#status)用原操作号定位，不能换号盲发。

准备中显示实际覆盖、原因和可选操作。部分完成先给可信内容。离开时先废旧页代次的本地交付，再撤原需求。异常关闭、会话撤销或离开通知丢失按[需求回收](SOURCE.md#identity)处理，不依赖浏览器一定送达。

<a id="verify-prepare"></a>

**验收**　两页同取一个缺段，取消其中一个后另一个完成。最后一页离开后新增访问为零。第一次响应丢失、跨 15 分钟边界再查仍给原 E 和原工作。迟到的旧取消不影响新需求。

<a id="history"></a>

## MK-04　本地历史管理

首页 → 设置 → 本地行情管理。可查看各交易对已有历史并一次选一个交易对整体清理。本人核对实际范围、数量、限制和不可撤销提示，取消即退出。日后按需重取未必能恢复原覆盖。普通历史长期保留，不随运行结束、窗口关闭或内存淘汰删除。

| 请求 | 输入与返回 |
| --- | --- |
| GET `/api/market/history` | 列表模式可传 `cursor?, limit?`，按规范标识稳定分页，遵守[列表上限](../../02-SYSTEM.md#resources)。返回 `Page`，每项含 `symbol, firstOpenUs?, endExclusiveUs?, rootCount, revision, clearable, reasons[]`。`rootCount` 只计当前完成位置。起止为实际覆盖的外边界，不承诺中间连续，无完成根时起止为空 |
| 同一 GET 指定交易对 | 单币模式只传 `symbol` 及可选的 `operationId`，不带分页参数。返回 `HistoryItem`，字段同列表项，另附 `clearScope={versionCount,issueCount,retained[],rangeRevision,useGeneration}`，分别为可删版本数、可删质量记录数、须保留的类别、范围修订和使用代次。可清时给 `confirmation, expiresAtUs`，仅用于本人核对后的单次提交。GET 不加业务锁、不持久化确认、不登记使用。另带 `operationId` 可只读原清理 `outcome?` 与当前范围，不签发新确认。无可靠原结果明确标待核，清空后仍可按币对核查 |
| POST `M/history/clear` | 带 `operationId, target, symbol, expectedRevision, confirmation` 和 `payload={clearScope,confirmed:true}`。`expectedRevision` 为单币视图的 `revision`，`clearScope` 原样提交。不接受自选日期、行列表或强制参数。`data` 给实际 `symbol, clearedRange?, deletedVersions?, deletedIssues?, retained[], revision?`，未证数值不填零 |

确认上下文绑定当前进程、本人会话、数据身份、交易对、完整成员、使用代次、修订和有限期限。后端校验真实性，不接受页面自报数量作为证明。原操作有证结果优先复用。对新操作复核并原子消费本次确认。新使用、成员变化、迟到写入风险、在途获取、必要引用未清或共享依赖不明时拒绝并说明原因，不替本人停止运行。按[整清事务](../../database/MARKET.md#clear)处理全部目标。结果返回后重读原币对。中断或超时先查原操作及实际留存，不能自动再删。

<a id="verify-history"></a>

**验收**　预览后另一窗开图再关，或清后重取同一批相同内容，旧确认均失效。原数量相同但内容修订不同也不能删除。保留其他币对、有效限制、独立数据集和必要正式依据。清理失败不能报全清。

<a id="delivery"></a>

## 开发与验证

- **页面可先行。** 本地样例可先体验缺口、形成更新、过期、受限等待和不可清理。图表与取数分开，显示哪一刻、为什么受限。按[界面独立验收](../../04-DEVELOPMENT.md#frontend)逐项接入真实接口。
- **后端可分工。** 先统一行情值、版本与工作状态。图表读侧、来源适配及校验计算可分别开发。共享需求与释放、冲突与发布、清理与迟到写入须按共同边界联验。数据库归属、迁移和生成类型统一协调。
- **联调反例。** 异币、他窗、旧代次与伪造确认不能查到原工作或修改实际需求。未配对、跨源及缺防伪的写请求不得进入获取与清理。准备成功后断开通知，再次只读不引发额外下载。用真实浏览器检查返回最新、跨页均线、灰显、切换打印、重连和慢端积压。
- **交付证据。** 按各功能验收段记录具体输入、原范围、修订和时序、预期及禁止效果。查实际源调用数、数据库前后值、原键结果、各消费者收到的版本和资源回收。真实来源语义、平台并发、容量及实盘条件按[工程验证](../../04-DEVELOPMENT.md#checks)和[启用门槛](../../04-DEVELOPMENT.md#real-gate)分别取证。
