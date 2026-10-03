# Market CLOSED 连续性与新鲜度评估（M2-W06）

正式依据：QSP-03E、QSP-15E。本页记录 W06-B01 内部缺口检测与 W06-B02 确定性新鲜度评估；没有实现恢复流程。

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

B02 负责 REST/WS 竞态窗口、重叠对账、WebSocket 缓冲协调、Live boundary、Gate 放行与首个边界后新鲜 Live close。W08 负责最终 MarketReadinessEvaluator、MarketDataQuality/Readiness 权威与状态 API。B01 没有覆盖生产启动的 REST/WS 盲区，因此启动恢复尚不能宣称完整安全或 READY。
