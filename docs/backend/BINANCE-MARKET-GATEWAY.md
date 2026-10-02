# Binance Market provider boundary（M2-W03-B01）

正式依据：QSP-03A、QSP-03B、QSP-03C、QSP-15E。本页只记录 B01 已实现的传输归一化边界。

Binance 类型全部位于 `com.qsp.market.internal.binance`；`market.api`、`market.domain`、Strategy 与 Trading 不接收 Binance DTO。配置前缀为 `qsp.market.binance`，字段为 `enabled`、`rest-base-url`、`websocket-base-url`、`connect-timeout`、`request-timeout`、`reconnect-initial-delay`、`reconnect-max-delay`、`rest-page-limit`、`symbols`、`intervals`。默认 `enabled=false`，不创建网络连接；启用时要求合法 REST/WS URL，超时和初始重连等待大于零，最大等待不小于初始等待，REST 页上限为 1–1000。配置的符号和周期必须受支持，规范化后的重复值会失败。公开行情不需要 API key 或 secret。HTTP/WS 本地 mock endpoint 可替换配置 URL；TLS 验证未调整。

`BinanceSymbolTranslator` 集中处理 QSP 与 Binance 符号，当前支持 `BTCUSDT` 双向转换；`BinanceIntervalTranslator` 支持 `1m/5m/15m/30m/1h/4h/1d` 双向转换。不支持的值显式失败，配置的 stream 列表独立于 `MarketSymbol` 的一般有效性。

WebSocket 使用 `BinanceKlineStreamEvent` 和 `BinanceKlinePayload`，REST 使用独立的 `BinanceRestKline`；REST 数组位置仅在 DTO 解析。未知 WS JSON 字段在这些 DTO 上忽略，缺失或无效的已知字段在映射时拒绝。价格与数量保持原始字符串并直接构造 `BigDecimal`，不经浮点数或舍入。Binance `E/t/T` 按明确的 epoch **毫秒**转换为 `Instant`；REST 没有来源事件时间，因此 `sourceEventTime=null`。`openTime` 校验 UTC 周期对齐，`MarketKline` 构造器继续校验时间、OHLC、成交量和交易笔数。

WS `x=true` 产生 `CLOSED` 候选，`x=false` 产生 `OPEN`。REST 映射方法 `fromConfirmedHistoricalRest` 需要调用方提供已确认完成的历史边界 `confirmedThroughExclusive`，且行的 `closeTime` 必须早于该边界，才产生 `CLOSED` 候选；本方法不读取本机时间。后续 REST Client 须证明该边界对应完成历史，不能把当前进行中的行传进来。REST/WS 的等价已完成 Kline 具有相同自然键、时间与 OHLCV；UUID 仅为 QSP 实体 ID。

无 REST/WS 网络客户端、重试、订阅或重连；映射不写数据库、不发布 Closed Event、不改变 Readiness。固定 fixture 只供无公网的测试使用。
