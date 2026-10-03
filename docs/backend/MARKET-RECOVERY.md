# Market CLOSED 连续性检测（M2-W06-B01）

正式依据：QSP-03E、QSP-15E。本页只记录已实现的 B01 检测行为；没有实现恢复流程。

`MarketGapDetector.detect(symbol, interval, klines)` 是 Market Application 内的纯计算。调用方提供有限的 `MarketKline` 集合；检测器不读取数据库、网关或时钟，也不发布事件。它只检查同一 symbol/interval 的已知 `CLOSED` Kline 之间的内部连续性。`OPEN` 不填补 CLOSED 缺口；空集合或单根 CLOSED 不推出健康、新鲜或就绪状态。没有外部范围边界时，不猜测首根之前或末根之后的缺口。

连续性以 `openTime + MarketInterval.duration()` 计算下一根预期 openTime，不用 provider `closeTime`。时间类型为 `Instant`，区间对齐以 UTC epoch 检查，不受 JVM 本地时区影响。无法表示下一时间点时显式拒绝。缺口一次生成 `MissingRange(fromInclusive, toExclusive)`，语义为 `[fromInclusive, toExclusive)`；构造器保证 `fromInclusive < toExclusive`。例如 15m 的 CLOSED 12:00 与 13:00 之间只返回 `[12:15, 13:00)`，不逐根遍历或发请求。相邻缺失 candle 合并为一个范围；分开的缺口按起点升序返回，互不重叠。

检测器复制并按 openTime 升序排序 CLOSED 输入，不修改调用方集合。自然身份为 `symbol + interval + openTime`，不使用 UUID。相同自然键且市场 CLOSED 核心事实数值相等的重复项折叠；UUID、sourceEventTime 和 BigDecimal scale 不决定冲突。相同自然键但核心事实不同则显式拒绝，交由后续对账处理。不同 symbol/interval 的输入（包括 OPEN）、未按 interval 对齐的 CLOSED openTime 也显式拒绝。同作用域的 OPEN 可忽略。

`GapDetectionResult` 只包含 symbol、interval、不可变 missingRanges 和可空的最新 CLOSED openTime。它不设置 `stale=false`，也不计算 `expectedLatestClosed`、`generatedAt` 或允许延迟。纯检测器不直接记录指标；M2-W07 恢复编排可汇总低基数缺口指标。

- Freshness / Expected Closed Boundary：M2-W06-B02。
- Gap-fill / REST Recovery、对账及 Live boundary：M2-W07。
- MarketDataQuality 与 MarketReadiness 评估：后续对应批次。
