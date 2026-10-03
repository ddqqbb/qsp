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

## M2-REWORK-B02：指标故障隔离

Market 指标是尽力而为的辅助观测。`MarketMetricRecorder` 只在 counter 查找/注册与递增、gauge 注册、timer 查找/记录的窄边界捕获 `RuntimeException`；不捕获业务执行或 `Error`。计时使用单调 `System.nanoTime()`，业务操作独立执行，结束后尽力记录耗时。诊断日志按固定指标名与操作仅告警一次，只记录异常类型，不输出异常消息或行情帧。指标故障不重试、不持久化、不调度补录，允许丢失该次观测。

修改前 49 个操作调用点中，4 个已有隔离、45 个无隔离；本批已收口全部 45 个，当前未发现残留的直接业务路径指标操作。对 `register` 的 lambda 仅包含仪表注册；对 `timed` 的 `try/finally` 只捕获记录耗时的异常，不捕获业务调用异常。四个数据库 operation timer 与 REST latency timer 保持安全预注册，避免改变既有指标存在性。

指标故障不能改变 PostgreSQL Kline 事实、处理结果、事务性 Closed Event、Gap/Recovery/对账/Live 边界、WebSocket 生命周期、MarketReadiness 或 GET 响应，也不能掩盖原始业务异常。十二项 §14 指标的名称、标签、更新点和计数语义保持上表所述。确定性的 `ThrowingMarketMeterRegistry` 测试覆盖注册、counter 递增及 timer 记录故障；Processor、Recovery、WS、Readiness、Read Gauge、REST、PostgreSQL Repository 与事务性事件集成测试分别验证相关业务事实和结果仍与正常指标运行一致。

### 修改前指标操作盘点（候选 `3a1e4a5`）

Search scope: unx/src/main/java/com/qsp/market. Regex covers counter lookup/increment, Gauge/Timer register, Timer.Sample start/stop, Timer.record/recordCallable. 49 syntactic call sites across eight files: 4 SAFE, 45 UNSAFE. A single jOOQ helper register site is invoked for four timers; runtime registration count is four. No DistributionSummary, ingestion-delay, recovery retry/duration/completed metric is implemented at this HEAD.

| Class / lines | Logical / Micrometer name | Type and operation | Business position | Before | Failure effect |
|---|---|---|---|---|---|
| ProcessMarketKlineUseCase 36,41-42,46,51-53,87,91,96,98-103,112-113 | invalid/persistence rejection `qsp.market.kline.rejected`; §14 received `qsp.market.kline.received`; processing duration `qsp.market.kline.processing_duration`; event created/suppressed; §14 processed `qsp.market.kline.processed`, duplicate `qsp.market.kline.duplicates`, close `qsp.market.kline.closed`, conflict `qsp.market.kline.conflicts`; open update `qsp.market.kline.open_updates` | Counters lookup+increment, Timer.Sample start/Timer register+stop | Valid envelope ingress before persistence; after repository write and event publication inside @Transactional processor; persistence-failure catch | received SAFE; remaining 15 UNSAFE | Pre-write failure can drop valid input; post-write failure can roll back; failure-catch metric can mask original persistence exception; event semantics may change. |
| MarketRuntimeSupervisor 52-56,127-128,149-150,250,252,289 | §14 connection `qsp.market.ws.connection.state`, §14 gap `qsp.market.gap.detected`; progression suppressed, reconciliation runs/conflicts, boundary established | Gauges register; Counters lookup+increment | Construction; runtime gap; before Processor; after reconcile; after READY/boundary | connection and gap SAFE; four other sites UNSAFE | Unprotected suppression can skip Processor; reconcile/boundary metric can change recovery outcome or leave state inconsistent. |
| MarketLiveRuntimeState 79-81 | readiness assessment `qsp.market.readiness.assessments` | Counter lookup+increment | After readiness calculation before return | UNSAFE | Metric can replace readiness result / affect live gate. |
| MarketRecoveryCoordinator 332-333 | §14 gap/run/failure `qsp.market.gap.detected`, `qsp.market.recovery.run`, `qsp.market.recovery.failure` | Counter lookup+increment, one helper site | Runtime inspect, accepted single-flight, terminal outcome | SAFE | Caught RuntimeException; no change to gap, outcome, cleanup. |
| BinanceRestHistoryGateway 62-63,98,102-103,105; recordCallable at 100 | REST latency/requests/failures/rate-limited `qsp.market.binance.rest.*`, `qsp.market.binance.rate_limited` | Timer register, recordCallable; Counter lookup+increment | Constructor; before network request; catch of business/provider failure | UNSAFE (five operations including register/recordCallable) | Registry error can prevent gateway creation/request, mask provider classification, or turn success into failure. |
| BinanceWebSocketMarketStreamGateway 97-98,131,133,161,181,191,201,220,318,333,340,353,360 | active-subscriptions gauge; reconnect attempts, connection attempts/failures/states, reconnect exhausted/scheduled/successes, failures, mapping failures, raw messages, listener failures | Gauge register; Counters lookup+increment | Constructor; connect/schedule/fail/state callbacks; frame mapping/listener | 13 UNSAFE | Metric can stop connection/listener/reconnect/shutdown, alter state, misclassify a valid frame. |
| JooqMarketKlineRepository 54,69,79,185,203 | `qsp.db.operation` with four fixed operationName values | Timer register (helper called four times), Timer.record wrapping find/write/latest/range | Constructor; around authoritative SQL/transaction/read | 5 UNSAFE | Registration can prevent Repository creation; timer failure can prevent or replace SQL result, including committed write. |
| MarketReadMetrics 14-22 | §14 readiness `market_readiness_state`, age `market_data_age_seconds` | Gauge registration; callback queries MarketStatusQueryService | Constructor/metrics scrape; status/read path via callback | 2 UNSAFE for registration; callback purity not proven by injection | Registry failure can prevent app startup; scrape callback must not mutate or change status. |

§14 names: connection, reconnect, received, processed, duplicate, closed transition, conflict, gap, recovery run, recovery failure, readiness, data age all present semantically. No metric labels include openTime, KlineKey, recoveryRunId, eventId, correlationId, exception text. Existing document docs/backend/MARKET-OBSERVABILITY.md has the formal-to-Micrometer mapping. This rework must preserve names/tags/update points.
