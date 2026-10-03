# Market Read API（M2-W08-B02）

三个端点只读取 PostgreSQL 中的 Market 事实和当前进程内的 Market 运行态；GET 不连接 Binance、不启动 Recovery、不修复数据、不发布业务事件。需要配置数据库后端点才注册。请求范围限于配置的 `(symbol, interval)` 订阅；不支持的范围返回 `400 VALIDATION_FAILED`。

| 路由 | 参数 | 成功响应 |
| --- | --- | --- |
| `GET /api/v1/market/status` | 必填 `symbol`, `interval` | `200 MarketStatusView`，`NOT_READY` 仍为 200 |
| `GET /api/v1/market/klines` | 必填 `symbol`, `interval`, `from`, `to`；可选 `limit`, `cursor` | `200 CursorPageResponse<MarketKlineView>` |
| `GET /api/v1/market/klines/latest-closed` | 必填 `symbol`, `interval` | 有数据为 `200 MarketKlineView`，无 CLOSED 为 `204 No Content` |

`from`、`to` 为 ISO-8601 UTC Instant，且 `from < to`。历史只返回持久化的 CLOSED Kline，按 `openTime ASC`，区间为 `[from,to)`。默认页大小 50，上限 200；数据库按 `limit+1` 查询，无全量 COUNT。返回 `items`（空时 `[]`）、`nextCursor`（末页为 `null`）、`hasMore` 和 `pageSize`。Cursor 是不可解析的客户端令牌，绑定版本、symbol、interval、原区间和 limit；更改任何绑定参数或传入损坏的令牌均返回 `400 INVALID_CURSOR`。跨请求不承诺数据库全局快照；按自然键向前翻页。OPEN 不出现在历史或 latest-closed 响应中。

Kline 价格和数量字段由现有 DecimalString JSON 模块输出为字符串，保留精确十进制表示；时间字段由现有 Jackson Instant 配置输出 UTC ISO-8601 字符串。公开视图不包含 jOOQ、Binance 原始 DTO 或运行态可变对象。

Status 逐订阅返回 `connectionState`、`recoveryState`、`dataQuality`、`readiness`、最新 CLOSED 的 open/close 时间、`expectedLatestClosedOpenTime`、`hasGap`、`conflict`、`lastMessageReceivedAt`、`asOf`、`reasonCodes`；兼容已有 Java 视图的 `lastCheckedAt`。每次读取先查询 PostgreSQL 最新 CLOSED，再取只读运行态快照，由 `MarketReadinessEvaluator` 使用当前 `QspClock` 和 `MarketFreshnessEvaluator` 重新评估。因此即使没有新的 WebSocket 回调，时钟推进后旧 READY 也会变成 STALE / NOT_READY。没有 CLOSED 时不合成 Kline，返回 200 和 `NO_CLOSED_DATA`。指标 `market_readiness_state` 与 `market_data_age_seconds` 也在采集时计算当前状态，仅按配置的 symbol/interval 标记。

无效 symbol/interval、时间、范围或页大小返回公共 `ApiErrorResponse` 的 `400 VALIDATION_FAILED`；无效 Cursor 返回 `400 INVALID_CURSOR`。技术故障沿用安全的 `500 INTERNAL_ERROR`，HTTP 响应不暴露 SQL、堆栈或 provider 异常。
