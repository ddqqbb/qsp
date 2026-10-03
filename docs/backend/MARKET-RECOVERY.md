# Market CLOSED 连续性、恢复与运行时边界（M2-W06/W07）

正式依据：QSP-03E、QSP-15E。本页记录 W06 连续性/新鲜度和 W07 恢复/对账运行时行为。

`MarketGapDetector.detect(symbol, interval, klines)` 是 Market Application 内的纯计算。调用方提供有限的 `MarketKline` 集合；检测器不读取数据库、网关或时钟，也不发布事件。它只检查同一 symbol/interval 的已知 `CLOSED` Kline 之间的内部连续性。`OPEN` 不填补 CLOSED 缺口；空集合或单根 CLOSED 不推出健康、新鲜或就绪状态。没有外部范围边界时，不猜测首根之前或末根之后的缺口。

连续性以 `openTime + MarketInterval.duration()` 计算下一根预期 openTime，不用 provider `closeTime`。时间类型为 `Instant`，区间对齐以 UTC epoch 检查，不受 JVM 本地时区影响。无法表示下一时间点时显式拒绝。缺口一次生成 `MissingRange(fromInclusive, toExclusive)`，语义为 `[fromInclusive, toExclusive)`；构造器保证 `fromInclusive < toExclusive`。例如 15m 的 CLOSED 12:00 与 13:00 之间只返回 `[12:15, 13:00)`，不逐根遍历或发请求。相邻缺失 candle 合并为一个范围；分开的缺口按起点升序返回，互不重叠。

检测器复制并按 openTime 升序排序 CLOSED 输入，不修改调用方集合。自然身份为 `symbol + interval + openTime`，不使用 UUID。相同自然键且市场 CLOSED 核心事实数值相等的重复项折叠；UUID、sourceEventTime 和 BigDecimal scale 不决定冲突。相同自然键但核心事实不同则显式拒绝，交由后续对账处理。不同 symbol/interval 的输入（包括 OPEN）、未按 interval 对齐的 CLOSED openTime 也显式拒绝。同作用域的 OPEN 可忽略。

`GapDetectionResult` 只包含 symbol、interval、不可变 missingRanges 和可空的最新 CLOSED openTime。它不设置 `stale=false`，也不计算 `expectedLatestClosed`、`generatedAt` 或允许延迟。纯检测器不直接记录指标；M2-W07 恢复编排可汇总低基数缺口指标。

内部 Gap 与 Freshness 独立：内部连续仍可过期，有内部缺口也可能最新 CLOSED 已赶上预期。B01 `GapDetectionResult` 保留内部 missingRanges 与可空的最新 CLOSED openTime；B02 `MarketFreshnessEvaluator` 从该结果组合报告，不重复检测内部缺口。

Freshness 只使用一次 `QspClock.now()` 快照，作为 `assessedAt` 和 `MarketGapReport.generatedAt`（Processing Time）。配置 `qsp.market.freshness.allowed-close-delay` 是非空、非负的 Duration；`application.yml` 的 `PT1M` 是本项目部署默认值，正式规格没有规定数值。可以通过 `QSP_MARKET_ALLOWED_CLOSE_DELAY` 覆盖；非法值在启动时失败。评估器自身没有隐藏默认值或直接指标；运行时汇总指标留待 W07/W08。

设 `I = MarketInterval.duration()`、`G = allowedCloseDelay`、`cutoff = assessedAt - G`。按绝对 UTC epoch 对 I 向下对齐，取不晚于 cutoff 的最新 interval **关闭边界**，再减 I，得到 `expectedLatestClosedOpenTime`，即预期最新 CLOSED candle 的**开盘时间**。开盘为 O 的 candle 仅在 `O + I + G <= assessedAt` 时成为预期值；恰好到 grace 截止时生效。当前 candle 已到关闭边界但仍在 grace 窗口内，不视为缺失。计算不使用 provider closeTime、本地时区或 JVM 默认时区；Instant 越界显式报错。

`MarketFreshnessAssessment` 含 symbol、interval、可空 latestClosedOpenTime、expectedLatestClosedOpenTime、`UNKNOWN/FRESH/STALE` 与 assessedAt。空 CLOSED 历史为 `UNKNOWN`，即使预期边界可计算；有最新 CLOSED 时，`latest < expected` 为 `STALE`，`latest >= expected` 为 `FRESH`。后者允许 provider 在 grace 窗口内提前交付。这里不改变 `MarketDataQuality` 或 `MarketReadiness`，不宣称 READY。

`MarketGapReport` 含 symbol、interval、不可变 missingRanges、可空 latestClosedOpenTime、expectedLatestClosedOpenTime、freshness、由 freshness 派生的 `stale()` 和 generatedAt。若已知最新 CLOSED 落后预期，追加尾部半开范围 `[latest + I, expected + I)`，并与相邻范围合并；不逐根枚举。无最新 CLOSED 时不从 epoch 或历史起点虚构范围，初始 lookback 由 W07 决定。

- Gap-fill / Startup Recovery：M2-W07-B01，见下节。Reconnect 对账与 Live boundary：M2-W07-B02。
- MarketDataQuality 与 MarketReadiness 评估：M2-W08。

## M2-W07-B01 — 有界 Startup / Gap-Fill Recovery

`MarketRecoveryCoordinator.recover(MarketSubscription)` 是显式调用的 Market Application 入口；B01 不注册 ApplicationReady 自动启动。生产 `LiveClosedEventGate` 仍拒绝 Live Closed Event。`MarketRecoveryState` 是运行状态词汇，与 Kline 状态、连接、质量和 Readiness 分离。一次运行从 `INITIALIZING` 开始，有目标时进入 `BACKFILLING`；缺口填完且最终检查无缺口、不陈旧才进入 `RECONCILING`。这里的 RECONCILING 仅表示移交 B02，绝非 READY。任何有界失败进入 `FAILED`，不改变 MarketReadiness 或 MarketDataQuality。

恢复只使用 `MarketKlineRepository.latestClosed` 与按 openTime ASC 的有界 `closedRange` 读取 PostgreSQL CLOSED 事实。读取窗口结束于 `MarketFreshnessEvaluator` 根据 QspClock、UTC 与 close grace 推出的预期最新 CLOSED 后一边界；若数据库已有更晚 CLOSED，读取也包含该事实。窗口起点是 `end - maxLookbackDuration` 向上对齐到 interval。若最近 CLOSED 在窗口之前，从其下一根开始计算尾部缺口；缺口起点早于窗口时明确判为超出回看上限，不静默截断。`MarketGapDetector` 提供内部缺口，`MarketFreshnessEvaluator.evaluate` 合并尾部缺口。

空库从 `expectedLatestClosed + interval` 这个排他结束边界，倒推 `initialHistoryLookback` 并向上对齐起点；配置的窗口只要求完整 CLOSED。若当前尚无可查询的预期 CLOSED，则返回非 READY 结果；空响应、首根缺失或最终仍无 CLOSED 都失败。不从 epoch 或交易所创世历史拉取，也不硬编码指标 warm-up 数量。

配置 `qsp.market.recovery.*`：`page-size=20`、`max-pages-per-run=100`、`max-lookback-duration=P7D`、`overall-recovery-timeout=PT2M`、`initial-history-lookback=P1D`、`max-attempts-per-page=3`、`retry-delay=PT1S`、`max-retry-delay=PT30S`。这些是本项目部署默认值，非 QSP 正式数值。Duration 均须为正，初始回看不得超过最大回看，页数须正，页大小限 1–20；重试总尝试数须正、固定退避须正、最大重试等待不小于固定退避。现有 Binance Gateway 另外限制每次请求的 `request-timeout`、`rest-page-limit` 与请求跨度。应用将每页时间跨度限在 `pageSize × interval`，不绕过提供方限制。

每个 `MarketGapReport.missingRanges` 从 `fromInclusive` 开始，以 `[cursor, pageEnd)`、固定正数 limit 请求一页。每次尝试计入 `maxPagesPerRun`；非空页先校验订阅、CLOSED、时间范围，再按 openTime ASC 经 `ProcessMarketKlineUseCase(..., RECOVERY)` 持久化，下一 cursor 为最新返回 openTime 加 interval。重复行交给处理器和 PostgreSQL 自然键幂等；矛盾 CLOSED 被拒绝，原事实不覆盖。空页停止该范围，重读数据库后若缺口仍在则失败。总超时由 QspClock 在页前、网关调用后、最终检查前判定；单请求由 Gateway 的 request timeout 约束。恢复不直接执行 SQL，也不发布新鲜 Live KlineClosedEvent。一个 run UUID 用于本次所有 envelope 的 correlationId，仅作诊断，不作自然键、持久表或指标标签。

现有 Market 自有 `MarketHistoryException` 已区分 TIMEOUT、RATE_LIMIT、TEMPORARY_TRANSPORT、SERVER_ERROR 与 CLIENT_REQUEST_ERROR、PROTOCOL_ERROR、MAPPING_ERROR；Binance 内部异常不进入 Coordinator。前四种暂态分类按同一逻辑页的原 cursor、结束边界和 limit 有界重试；后三种永久分类只请求一次。`maxAttemptsPerPage` 包含首次请求，每一页重新计数；每次失败后的固定退避为 `retryDelay`，429 取固定退避与 Market-owned `retryAfter` 提示的较大值，再限于 `maxRetryDelay`。QspClock 整轮截止时间优先：若等待后已到期，或等待无法在截止前完成，就不再请求。生产 `TimedRecoveryRetryWaiter` 使用可中断的定时等待，不建立调度线程或任务队列；测试注入推进 QspClock 的等待器，不真实等待，也不使用 `Thread.sleep`。

结果分别计 `pagesRequested`（至少实际尝试一次的逻辑页）、`networkAttempts`（每次网关调用）和 `retryCount = networkAttempts - pagesRequested`；同页重试不消耗新的逻辑页预算，但每页最多 `maxAttemptsPerPage` 次，因此总网络尝试受 `maxPagesPerRun × maxAttemptsPerPage` 约束。暂态耗尽返回 `HISTORY_RETRY_EXHAUSTED`，永久网关错误返回 `HISTORY_GATEWAY_FAILED`，同时保留 Market-owned 失败分类；超时返回 `OVERALL_TIMEOUT`。部分成功页保留为已提交事实，失败后的显式运行从 PostgreSQL 重新计算缺口，不依赖内存 cursor。每个 `(symbol, interval)` 用进程内活动 run 标记单飞；并发同键返回 `ALREADY_RUNNING`，不同订阅独立，终态释放标记。

B01 单独调用仍只到 RECONCILING；B02 通过同一单飞 episode 的 continuation 完成对账和边界。W08 负责最终 MarketReadinessEvaluator、MarketDataQuality/Readiness 权威与状态 API。

## M2-W07-B02 — Stream-first 对账与 Live boundary

仅在 `qsp.market.binance.enabled=true` 且持久化/Market Gateway 已装配时，ApplicationReady 启动订阅配置的 symbol × interval 逻辑集合。网关先建流；CONNECTED 回调只更新短状态并提交有界后台任务，不在 WebSocket 回调线程执行 REST。运行时每订阅一个锁、连接状态、恢复状态、对账结果、最终 GapReport、边界和代次。恢复线程池最多 4 个 worker，等待队列容量等于配置订阅数；提交失败保持 FAILED/非 Live。关闭先撤销所有边界与 Gate，停止并取消后台任务，再退订并关闭网关；迟到任务的代次校验先于结果写回，防止旧连接结果污染新连接或重启 Live。默认 `enabled=false`，普通测试不访问 Binance。

启动、断线与重连均从非 Live 开始。实际 CONNECTED 才进入 B01 有界补数；补数到对账、最终检查和 READY 的 continuation 处于同一次 `MarketRecoveryCoordinator` 单飞占用期。重复 CONNECTED 不并发创建同订阅运行；不同订阅可并行。断线立即清除边界并进入 DISCONNECTED/RECONNECTING/FAILED 相应状态。连接恢复仅重新启动恢复流程，绝不直接 READY。

REST 与 WebSocket 的竞态窗口采用**即时非 Live 持久化**：恢复中的 WebSocket CLOSED/OPEN 直接经 `ProcessMarketKlineUseCase(RECOVERY)` 到 PostgreSQL，不设置专用 Kline 缓冲。REST 补数同样经处理器；因此流帧在 REST 请求期间到达也不会丢失或产生正式事件。帧处理保留既有短 DB 事务；后台恢复执行器不承载每帧队列。处理异常立即关闭 Live 并请求恢复，后台任务队列拒绝显式 FAILED，均不得静默保持 READY。

`qsp.market.recovery.reconciliation-bars=4` 是项目默认值，非正式规格常数；配置限制 2–20，窗口长度按订阅 interval 计算，且不得超过 REST 单页条数、网关或恢复回看时长。对账在最终预期 CLOSED 边界与当前 PostgreSQL 最新 CLOSED 中较晚者之后取 4 根重叠窗口，单独最多请求一个逻辑 REST 页，暂态分类沿用 B01 的每页最多 3 次尝试、退避和整轮截止时间。REST 响应须匹配订阅、CLOSED、范围、interval 对齐与合法 closeTime，且自然键无重复。Repository 的有界 CLOSED 范围与 REST 双向核对：相同事实 CONSISTENT；本地缺失经 RECOVERY 处理后重读；本地已有而 REST 缺失为 INCOMPLETE；不同事实为 CONFLICT，不覆盖、不开 Live。运行时保留有限冲突自然键与固定原因，日志只记录安全键/原因；W08 可读取该结果映射质量。每轮完成还保留 `MarketRuntimeRecoveryResult`，把 B01 的 runId、时间、页数、最终 GapReport 与 B02 对账状态、所建边界关联；当前边界另由订阅状态读取。

共用 `ClosedKlineFacts` 规定相等性：自然键、closeTime、OHLC、base/quote volume、tradeCount、taker-buy base/quote volume；Decimal 用数值比较。UUID、sourceEventTime、来源/通道、receivedAt、入库/关闭处理时间、policy 与 correlationId 不决定事实冲突。对账期间若有新的 WebSocket CLOSED，代次/观察计数使该次最终安装失败并重新对账，最多连续重启 3 次；持续变化后保持非 Live，等待下一连接 episode。

对账一致后，在订阅锁内用一个 QspClock 快照重读 PostgreSQL、复查内部/尾部缺口与 freshness、确认连接仍 CONNECTED、最新事实仍在已核对窗口，再把最新 durable CLOSED 的 `KlineKey(symbol, interval, openTime)` 原子安装为边界并设置 `MarketRecoveryState.READY`。锁内不做 REST。进程重启不从内存或 Redis 恢复边界，而是重新订阅、恢复、对账、建立新边界。这里的 `MarketRecoveryState.READY` **不是** `MarketReadiness.READY`；W08 才实现后者。

边界及更早的迟到帧始终用 RECOVERY；边界之后的 OPEN 不产生事件；恰好下一根 CLOSED 才可用 LIVE。生产 `LiveClosedEventGate` 还要求当前 CONNECTED、恢复 READY、有边界、键严格晚于边界；W05 处理器仍要求 LIVE 和首次 durable close。处理器返回且事务提交后，边界才单调推进；重复 CLOSED 没有第二事件。若 CLOSED 跳过下一根，先关闭 Live，当前帧可按 RECOVERY 持久化并重入有界恢复；绝不合成缺失 OHLCV 或为跳根产生新鲜事件。断线与帧竞争由同一订阅锁排序：断线先赢则后续帧不能 LIVE，已先完成的 durable 事件保留。

W08 仍负责 `MarketReadinessEvaluator`、最终 `MarketDataQuality` 映射、公开状态/读取 API。本批未设置 MarketReadiness READY，未新增 schema、Strategy 或 Trading 调用。

## M2-W08-B01 — Market Readiness 判定

`MarketReadinessEvaluator.assess(MarketReadinessInput)` 对单个 `(symbol, interval)` 的不可变运行事实作确定性评估。输入包含连接状态、恢复状态、最新 durable CLOSED 自然键、GapReport、W07 对账结果、Live boundary 和停止标记；构造时拒绝其他订阅的键或报告。评估器不访问 PostgreSQL、Binance、WebSocket，不发布事件，也不修改边界。每次调用只从 `QspClock` 读取一次 Processing Time，复用 W06 `MarketFreshnessEvaluator` 计算该时刻的 expected latest CLOSED，不复用过时报告的 freshness。相同事实可随时间从 READY 转为 STALE/NOT_READY；不保留全局 ready 布尔权威。

`CONNECTED` 和 `MarketRecoveryState.READY` 各自都不能推出 `MarketReadiness.READY`。READY 要求连接 CONNECTED、恢复 READY、当前最新 CLOSED 存在且 FRESH、GapReport 存在且无未解决范围、对账 CONSISTENT、边界存在且不晚于最新 CLOSED、运行时未停止。质量还须 HEALTHY。缺任一条件为 NOT_READY。V1 保留 `DEGRADED` 枚举，但不派生该值；所有硬阻断均为 NOT_READY，正式 Live 不能继续。空 CLOSED 历史为 UNKNOWN（若同时明确处于恢复中，则 RECOVERING）；已连接但 CLOSED 过期为 STALE；无内部缺口也不能替代 freshness。连接断开本身不把既有数据改判为 GAP/INCONSISTENT。

质量优先级固定为 `INCONSISTENT > GAP_DETECTED > STALE > RECOVERING > UNKNOWN > HEALTHY`。CONFLICT 为 INCONSISTENT；未解决 MissingRange 为 GAP_DETECTED；最新 CLOSED 过期为 STALE；恢复中、对账未完成或缺少 GapReport 为 RECOVERING；无 CLOSED 且无更强原因时为 UNKNOWN。数据事实健康但缺 Live boundary 时质量仍可为 HEALTHY，readiness 则是 NOT_READY。原因码为 Market-owned `MarketReadinessReasonCode`，按枚举声明顺序稳定排序、去重并保留多个同时成立的阻断：启动/连接各阶段、恢复与对账、无 CLOSED、过期、缺口、冲突、对账不完整、缺 GapReport、边界缺失或越过最新 CLOSED；只有完整 READY 才返回 HEALTHY 原因。

`MarketLiveRuntimeState` 从每订阅 W07 Slot 构造输入；Gate 对当前已写入的 CLOSED 候选使用其自然键和当前时钟重新评估，仍要求连续下一根、LIVE policy 和首次 durable close（后两项由 W05 处理器保持）。Supervisor 在过期候选进入处理器前撤销 Live 并重入恢复；Gate 本身不执行数据库或网络调用。观测计数 `qsp.market.readiness.assessments` 仅使用配置的 symbol、interval 和固定枚举 readiness/quality 标签。Market 不依赖 Trading。

M2-W08-B02 才实现公开 Market Status 服务、HTTP controller、只读 REST endpoint、JSON 表示和 endpoint 副作用测试；本批不宣称这些 API 已完成。
