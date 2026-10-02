# Binance Market provider boundary（M2-W04-B01）

正式依据：QSP-03A、QSP-03B、QSP-03C、QSP-15E。本页记录 B01 传输归一化与 B02 REST 历史单页客户端。

Binance 类型全部位于 `com.qsp.market.internal.binance`；`market.api`、`market.domain`、Strategy 与 Trading 不接收 Binance DTO。配置前缀为 `qsp.market.binance`，字段为 `enabled`、`rest-base-url`、`websocket-base-url`、`connect-timeout`、`request-timeout`、`max-history-lookback`、`reconnect-initial-delay`、`reconnect-max-delay`、`rest-page-limit`、`symbols`、`intervals`。默认 `enabled=false`，不创建网络连接；启用时要求合法 REST/WS URL，超时、历史 lookback 上限和初始重连等待大于零，最大等待不小于初始等待，REST 页上限为 1–1000。配置的符号和周期必须受支持，规范化后的重复值会失败。公开行情不需要 API key 或 secret。HTTP/WS 本地 mock endpoint 可替换配置 URL；TLS 验证未调整。

`BinanceSymbolTranslator` 集中处理 QSP 与 Binance 符号，当前支持 `BTCUSDT` 双向转换；`BinanceIntervalTranslator` 支持 `1m/5m/15m/30m/1h/4h/1d` 双向转换。不支持的值显式失败，配置的 stream 列表独立于 `MarketSymbol` 的一般有效性。

WebSocket 使用 `BinanceKlineStreamEvent` 和 `BinanceKlinePayload`，REST 使用独立的 `BinanceRestKline`；REST 数组位置仅在 DTO 解析。未知 WS JSON 字段在这些 DTO 上忽略，缺失或无效的已知字段在映射时拒绝。价格与数量保持原始字符串并直接构造 `BigDecimal`，不经浮点数或舍入。Binance `E/t/T` 按明确的 epoch **毫秒**转换为 `Instant`；REST 没有来源事件时间，因此 `sourceEventTime=null`。`openTime` 校验 UTC 周期对齐，`MarketKline` 构造器继续校验时间、OHLC、成交量和交易笔数。

WS `x=true` 产生 `CLOSED` 候选，`x=false` 产生 `OPEN`。REST 映射方法 `fromConfirmedHistoricalRest` 需要调用方提供已确认完成的历史边界 `confirmedThroughExclusive`，且行的 `closeTime` 必须早于该边界，才产生 `CLOSED` 候选；本方法不读取本机时间。REST/WS 的等价已完成 Kline 具有相同自然键、时间与 OHLCV；UUID 仅为 QSP 实体 ID。

`market.application.MarketHistoryGateway` 是 Market 内部应用端口，返回一页 `MarketKline`，不暴露 Binance DTO 或 HTTP 类型。`market.internal.binance.BinanceRestHistoryGateway` 仅在 `enabled=true` 时注册；使用 JDK `HttpClient` 请求配置的 REST base URL 下公开 `GET /api/v3/klines`，参数为经集中翻译的 `symbol`、`interval`，以及 epoch 毫秒的 `startTime`、`endTime`、`limit`。不附加 API key、secret 或签名。配置的连接超时与请求总超时均被使用，超时归类 `TIMEOUT`。

调用方必须把 `toExclusive` 作为明确确认的已完成历史边界传入。单次查询的 `Duration.between(fromInclusive,toExclusive)` 不得超过 `max-history-lookback`（默认 30 天）；等于上限合法，超出则在网络调用前拒绝，不截断边界或时间跨度。此上限只限制 W03 网关的一次 REST 查询，与未来 W07 的整轮恢复 `maxLookbackDuration`、`maxPagesPerRun` 独立。请求端把排他的结束边界换算为最后一个可用毫秒；返回端仍逐行检查 `openTime ∈ [fromInclusive,toExclusive)`，且 `closeTime < toExclusive` 才调用 B01 的 `fromConfirmedHistoricalRest`。因此处于窗口边缘但尚未完整结束的行不会变成 `CLOSED`。不能凭本机时间、请求成功或 REST 行存在推断关闭。调用方须保证该确认边界真实可靠。返回顺序为升序；乱序、重复 openTime 或超出页上限均视为协议错误。缺失 Kline 不补造。一调用只请求一页，非空或满页响应也不会触发隐藏分页。

`MarketHistoryException` 保持错误分类：`TEMPORARY_TRANSPORT`、`TIMEOUT`、`RATE_LIMIT`、`CLIENT_REQUEST_ERROR`、`SERVER_ERROR`、`PROTOCOL_ERROR`、`MAPPING_ERROR`。成功的空数组返回空列表，不能与失败混淆。429 解析 `Retry-After` 秒数或 RFC 1123 日期，使用 `QspClock` 计算日期相对等待，最多暴露一天的等待提示；无效值为 `null`。B02 不自动重试，也不等待，因此 429 不会形成紧密重试循环；后续调用方须遵守限流。无通用重试框架。

Micrometer 记录 `qsp.market.binance.rest.requests`、`qsp.market.binance.rest.failures`、`qsp.market.binance.rate_limited` 和单调计时的 `qsp.market.binance.rest.latency`。标签只使用固定 operation 或错误分类，日志只含安全分类与 HTTP 状态，不记录原始响应体、URL 查询、密钥或高基数标识。REST 自动测试仅连接本机 JDK HTTP mock，不访问 Binance 公网。

## WebSocket B01 连接与订阅

WebSocket 是主要实时通道；REST 仍用于历史、初始化、恢复及对账，不作为实时轮询后备。Market Application 拥有 `MarketStreamGateway`、`MarketStreamListener`、`MarketSubscription(symbol, interval)` 和唯一的 `MarketKlineEnvelope`，端口不暴露 Binance 或 JDK 网络类型。Binance 内部 `BinanceWebSocketMarketStreamGateway` 使用 JDK `HttpClient` WebSocket；每个逻辑订阅建立一条公开 `/ws/<topic>` 连接。`BinanceKlineTopic` 集中使用已有 symbol/interval translator 生成 `btcusdt@kline_15m`；不支持的标识在连接前失败。base URL 来自 `qsp.market.binance.websocket-base-url`，支持 WSS，未关闭 TLS 校验；无需密钥或签名。默认 `enabled=false`，不会自动连接。

订阅通知初始 `DISCONNECTED → CONNECTING`，握手完成后才通知 `CONNECTED`。初始连接错误通知 `FAILED`，意外远端关闭通知 `DISCONNECTED`；B01 不使用 `RECONNECTING`。重复订阅明确拒绝，缺席退订幂等；显式退订发送关闭帧并终止物理连接、移除注册和通知 `DISCONNECTED`。Gateway `close()` 停用全部订阅并禁止新订阅。连接状态不改变 MarketReadiness。

接收边界用 `QspClock` 捕获处理时间 `receivedAt`，随后由已有 `BinanceKlineStreamEvent` 与 `BinanceMarketMapper` 归一化。`x=false` 与 `x=true` 分别交付 OPEN/CLOSED；不按墙钟推断。Envelope 带 `MarketKline`、`BINANCE` 来源、`WEBSOCKET` 通道、`receivedAt` 与入口新生成的 UUID correlationId；不覆盖 Kline Market Time。传输回调只作解析、映射、轻量同步监听交接，无额外无界队列；下游必须保持监听处理轻量。重复及乱序有效帧仍交付，后续 W05 负责权威幂等。畸形 JSON、字段、decimal、标识和领域 invariant 拒绝整个帧，不保存、不发布事件；每连接只记录首条安全分类警告，低基数指标逐帧计数，不记录原始帧。消息、连接尝试/状态、映射失败、监听失败和活动订阅均有低基数指标。自动测试使用本机 mock WebSocket，无真实 Binance 网络。

自动 reconnect、退避、jitter 和 resubscribe **尚未实现**，留待 M2-W04-B02。恢复编排、持久化、Closed Event 与 Readiness 仍属后续批次。
