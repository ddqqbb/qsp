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

- Gap-fill / Startup / Reconnect Recovery、对账及 Live boundary：M2-W07。
- MarketDataQuality 与 MarketReadiness 评估：M2-W08。
