# Market Domain 与公开契约（M2-W01）

正式依据：QSP-03A、QSP-15E。本页聚焦 M2-W01 定义的类型与接口；后续各 Work Unit 已分别实现持久化、网关、事件发布、恢复和就绪评估，见对应 Market 后端说明。

## 领域事实

- `MarketSymbol` 是规范化的 QSP symbol；`MarketInterval` 表示受支持的 UTC Kline 区间。两者不依赖 Binance DTO。
- `KlineKey = symbol + interval + openTime`，是自然身份。`MarketKline` 是不可变、精确 `BigDecimal` OHLCV 事实，带 `Instant` 的 `openTime`、`closeTime`、可空 `sourceEventTime`。
- 后端规范状态只有 `OPEN` / `CLOSED`；`CLOSED` 不得退回 `OPEN`。只有已接受的 CLOSED 事实可成为正式下游策略输入。
- `MarketSnapshot(symbol, interval, asOf, latestClosedKline)` 是不可变上下文。`asOf` 是明确的 Market/Evaluation Time，不由当前时钟代填；构造时要求 Kline 标识一致、状态为 CLOSED、`closeTime <= asOf`，且可用时 `sourceEventTime <= asOf`，防止未来市场事实进入快照。不包含完整历史。

## 独立的运行状态与处理维度

- `MarketConnectionState`：`DISCONNECTED / CONNECTING / CONNECTED / RECONNECTING / FAILED`，仅表达传输连接。
- `MarketDataQuality`：`UNKNOWN / HEALTHY / STALE / GAP_DETECTED / RECOVERING / INCONSISTENT`，表达数据质量。
- `MarketReadiness`：`NOT_READY / READY / DEGRADED`，表达正式下游可用性。`CONNECTED != READY`；M2-W08 已实现派生评估器。
- `MarketDataSource = BINANCE`、`MarketDataChannel = WEBSOCKET / REST`、`KlineProcessingPolicy = LIVE / RECOVERY / IMPORT / REPLAY` 是互不替代的维度；M2-W03/W04/W05 已实现相应网关和处理行为。

## 公开读取与事件合同

跨模块只引用 `com.qsp.market.api`。公开视图以规范化 symbol 字符串、interval 代码和 API 枚举表达 QSP 市场语义，避免消费者依赖未导出的 `market.domain`、`market.internal` 或基础设施。`MarketKlineView` 保留精确 OHLCV、成交数、状态及 Market Time，不暴露 MarketKline 本体。

`MarketQueryService` 仅定义最新 CLOSED Kline 与历史 CLOSED Kline 读取。历史查询以 Kline `openTime` 适用 `[fromInclusive, toExclusive)`，按 `openTime ASC`，每页上限 200，可携带不透明 cursor；`ClosedKlinePage` 返回可空 `nextCursor`。M2-W08 已实现查询。M1 的 `CursorToken` 是 Web/基础设施工具，公共 Market 合同只传递不透明 token，不暴露其编码。

`MarketStatusQueryService` 按明确的 symbol/interval 查询 `MarketStatusView`。视图分别携带连接、质量、就绪以及可空时间：`latestClosedKlineOpenTime/CloseTime` 是 Market Time；`lastMessageReceivedAt` 与 `lastCheckedAt` 是 Processing Time。视图不计算就绪。

`KlineClosedEvent(eventId, symbol, interval, openTime, closeTime, occurredAt, correlationId)` 表示 CLOSED Kline 已被 QSP 接受为持久事实。`closeTime` 是 Market Time；`occurredAt` 是 QSP 创建事件的 Processing Time。它不是 WebSocket 帧或提交前的 Binance `x=true`，也不复制 OHLCV。M2-W05 已实现事务发布，见 `MARKET-KLINE-PROCESSING.md`。
