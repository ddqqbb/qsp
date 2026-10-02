# Binance Market provider boundary（M2-W04-B02）

正式依据：QSP-03A、QSP-03B、QSP-03C、QSP-15E。本页记录 B01 传输归一化与 B02 REST 历史单页客户端。

Binance 类型全部位于 `com.qsp.market.internal.binance`；`market.api`、`market.domain`、Strategy 与 Trading 不接收 Binance DTO。配置前缀为 `qsp.market.binance`，字段为 `enabled`、`rest-base-url`、`websocket-base-url`、`connect-timeout`、`request-timeout`、`max-history-lookback`、`reconnect-initial-delay`、`reconnect-max-delay`、`reconnect-max-attempts`、`reconnect-jitter-ratio`、`rest-page-limit`、`symbols`、`intervals`。默认 `enabled=false`，不创建网络连接；启用时要求合法 REST/WS URL，超时、历史 lookback 上限和初始重连等待大于零，最大等待不小于初始等待，REST 页上限为 1–1000。配置的符号和周期必须受支持，规范化后的重复值会失败。公开行情不需要 API key 或 secret。HTTP/WS 本地 mock endpoint 可替换配置 URL；TLS 验证未调整。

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

## WebSocket B02 重连

意外远端关闭、连接重置、I/O 错误与超时触发同一逻辑订阅的 `CONNECTED → RECONNECTING`。重连成功时由真实 WebSocket `onOpen` 通知 `CONNECTED`；每次仅建立一条替代物理流，复用同一 `MarketSubscription`、BinanceKlineTopic 和集中符号/周期翻译。协议错误关闭、非法配置/订阅、TLS 错误和非临时握手错误进入 `FAILED`，不自动重试。初次握手失败仍按 B01 合同进入 `FAILED`。异常分类是固定的诊断标签，不以异常文本决定机器行为。

配置仍在 `qsp.market.binance`：`reconnect-initial-delay=1s`、`reconnect-max-delay=30s`、`reconnect-max-attempts=5`、`reconnect-jitter-ratio=0.1`。第 1 次重连从初始延迟开始，随后指数翻倍，基础延迟不超过最大值；对基础延迟加 ±10% 抖动，最终夹在初始与最大延迟之间。抖动比例可设为 0 以做确定性本地测试，生产默认仍为 10%，合法范围 0–25%。重连次数预算用尽后进入 `FAILED`，不继续排队。重连握手成功会通知 `CONNECTED`，但连续快速断线仍消耗同一预算；只有该连接收到首条有效 Kline 后才重置计数。调用方可在终态后显式重新订阅，形成新的逻辑会话。

每个逻辑订阅仅保存一个当前物理代次、至多一个待执行重连任务和一个重连预算。失效代次的关闭、错误、连接完成及消息回调均不能改变当前会话或交付数据。显式退订先停用逻辑会话、取消排队和在途连接并通知 `DISCONNECTED`，随后移除注册；全局 `close()` 同时阻止新连接、停用所有会话、取消重连、关闭物理连接与独占的单线程调度器，重复关闭安全。调度器取消任务时从队列移除，不创建每次尝试的新线程。无 `Thread.sleep` 或无界重试。

Micrometer 使用固定的重连调度、尝试、成功、失败、预算耗尽计数器，以及原有连接状态与活动逻辑订阅指标。失败指标只带固定分类，不使用 endpoint、correlationId、异常文本或连接对象作为标签。本地测试使用 mock WebSocket 和可控调度器、连接器与确定性抖动源；默认测试配置 `enabled=false`，不连接 Binance 公网。

`CONNECTED` 仅表示传输恢复，不设置 `MarketReadiness.READY`。连接状态通知是后续 W07 gap 检查、REST 恢复及对账的交接边界；本批不执行这些步骤，不添加 REST 实时轮询、Kline 持久化或 Closed Event。
