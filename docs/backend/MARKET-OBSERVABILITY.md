# Market 指标清单（M2-REWORK-B01）

正式依据：QSP-15E §14。本页记录当前 Micrometer 实现名及计数语义；运行时未配置 Prometheus registry，故以下指标的 Prometheus 暴露名均为 **NOT CONFIGURED**，不推断转换后的名称。指标只观察运行事实，不参与 MarketReadiness、恢复决策或持久化权威；进程重启后按监控后端和新进程的指标语义重新开始。

| §14 逻辑指标 | Micrometer 名 | 类型 | 标签 | 更新点／语义 | 自动测试 |
|---|---|---|---|---|---|
| `market_ws_connection_state` | `qsp.market.ws.connection.state` | 五态 one-hot Gauge | `symbol,interval,state` | Supervisor 已接受的 `MarketConnectionState`；每订阅五个固定 state，仅当前态为 1，运行时停止后按 `stopped` 事实观测为 DISCONNECTED，不改写业务状态 | `BinanceMarketRuntimeConfigurationTest` |
| `market_ws_reconnect_total` | `qsp.market.binance.websocket.reconnect_attempts` | Counter | 无 | WebSocket 同一逻辑订阅开始一次重连尝试 | `BinanceReconnectTest`（行为） |
| `market_kline_received_total` | `qsp.market.kline.received` | Counter | `symbol,interval` | 有效 `MarketKlineEnvelope` 进入 `ProcessMarketKlineUseCase` 一次即加一；重复及持久化失败仍计入，映射失败的原始帧不计入 | `ProcessMarketKlineUseCaseTest`, `BinanceWebSocketMarketStreamGatewayTest` |
| `market_kline_processed_total` | `qsp.market.kline.processed` | Counter | `policy,action` | 持久化结果映射为处理结果后加一 | `ProcessMarketKlineUseCaseTest` |
| `market_kline_duplicate_total` | `qsp.market.kline.duplicates` | Counter | 无 | 写入结果为 `DUPLICATE_OPEN/CLOSED` | `ProcessMarketKlineUseCaseTest`（行为） |
| `market_kline_closed_transition_total` | `qsp.market.kline.closed` | Counter | 无 | `INSERTED_CLOSED/CLOSED_OPEN` 首次关闭结果 | `ProcessMarketKlineUseCaseTest`（行为） |
| `market_kline_conflict_total` | `qsp.market.kline.conflicts` | Counter | 无 | `CLOSED_CONFLICT` 写入结果 | `ProcessMarketKlineUseCaseTest` |
| `market_gap_detected_total` | `qsp.market.gap.detected` | Counter | `symbol,interval` | 每次权威运行态恢复检查产生非空 `missingRanges` 加一；Live 连续性越过预期下一根时另加一。按检测事件计，不按缺失 candle 数计。只读 Status 不调用这些更新点 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` |
| `market_recovery_run_total` | `qsp.market.recovery.run` | Counter | `symbol,interval` | 同订阅单飞标记成功取得后每次运行加一；`ALREADY_RUNNING`、页、重试均不加 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` |
| `market_recovery_failure_total` | `qsp.market.recovery.failure` | Counter | `symbol,interval` | 同一运行的最终结果不为 `READY/RECONCILING` 时加一；超时、重试耗尽、页数上限、未解决缺口、对账失败均只记一次；暂态失败后成功不计 | `MarketRecoveryCoordinatorTest`, `MarketRecoveryCoordinatorIT` |
| `market_readiness_state` | `market_readiness_state` | Gauge | `symbol,interval` | 查询当前状态，READY 为 1，其余为 0 | `MarketReadMetricsTest` |
| `market_data_age_seconds` | `market_data_age_seconds` | Gauge | `symbol,interval` | 当前检查时间距最新 CLOSED 关闭时间的非负秒数；无 CLOSED 为 NaN | `MarketReadMetricsTest` |

`qsp.market.binance.websocket.messages` 只统计完整传输帧，可能包含无效帧，不作为 Kline 接收指标。`qsp.market.kline.processed` 仍是下游处理结果指标。所有新增标签仅来自配置订阅或固定状态枚举；无时间戳、自然键、UUID、恢复运行 ID、correlationId、异常消息或 REST cursor 标签。Gauge 的固定五态集合随配置订阅建立，读取当前 Slot 状态，不发起网络调用。恢复检查可能在同一次运行中多次发现仍未解决的缺口并各记一次；HTTP Status 重读不计数。
