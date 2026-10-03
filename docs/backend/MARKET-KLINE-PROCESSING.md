# Market Kline Processing（M2-W05-B01 / B02）

正式依据：QSP-03A/03C/03D、QSP-15E。B01 建立 Market Application 的统一写入边界；B02 加入正式 Closed Event 资格判断与事务发布。

入口为 `ProcessMarketKlineUseCase.process(MarketKlineEnvelope, KlineProcessingPolicy)`。调用方必须显式传入 `LIVE`、`RECOVERY`、`IMPORT` 或 `REPLAY`；来源和通道不是策略。四种策略使用同一个 `MarketKlineRepository.write` 原子转换路径。`MarketKlineWrite` 仅使用 envelope 中的 Kline、source、receivedAt；channel、policy 和 correlationId 保留在处理结果及安全日志中，不加入持久自然键。Market Time（openTime、closeTime、sourceEventTime）原样保留；receivedAt 是 Processing Time，不用 `QspClock` 推断市场事实。

Repository 的 `KlineWriteResult` 是前态、终态、是否更改、首次关闭的唯一权威。处理器不做写前查询或写后推断。映射如下：

| Repository Outcome | Action | Reason Code | changed | firstCloseTransition |
|---|---|---|---|---|
| INSERTED_OPEN | INSERTED | NEW_OPEN_KLINE | true | false |
| UPDATED_OPEN | UPDATED | OPEN_KLINE_UPDATED | true | false |
| DUPLICATE_OPEN | IGNORED | DUPLICATE_OPEN | false | false |
| STALE_OPEN | IGNORED | OUTDATED_OPEN_UPDATE | false | false |
| INSERTED_CLOSED | CLOSED | NEW_CLOSED_KLINE | true | true |
| CLOSED_OPEN | CLOSED | OPEN_TO_CLOSED | true | true |
| DUPLICATE_CLOSED | IGNORED | DUPLICATE_CLOSED | false | false |
| OPEN_AFTER_CLOSED | IGNORED | STALE_OPEN_AFTER_CLOSED | false | false |
| CLOSED_CONFLICT | REJECTED | CLOSED_DATA_CONFLICT | false | false |

`persisted=true` 表示 Repository 已成功完成原子操作，且数据库中的权威事实与返回的转换结果一致；它不表示本次修改了行，具体变更看 `changed`。重复 CLOSED、过时 OPEN、CLOSED 冲突时原有行仍在，`persisted=true`、`changed=false`。冲突与重复不同：现有 CLOSED 不被覆盖，也不自动修复。`firstCloseTransition` 仅复制 Repository 的首次关闭事实，并发同键最多一方为 true。

Envelope 构造器和 MarketKline 领域构造器校验非空、UUID 关联 ID 及 OHLCV 不变量。处理器对空 envelope 或空 policy 抛 `KlineProcessingException(INVALID_KLINE)`，不调用 Repository；由于不存在可靠 KlineKey，不伪造 `KlineProcessingResult`。Repository 抛异常时处理器抛 `KlineProcessingException(PERSISTENCE_FAILED)`，保留原因并让事务回滚，不返回成功结果，也不补偿已持久事实。应用方法持有 Spring `@Transactional` 边界，Repository 的事务参与其中；不跨网络调用。

`RECOVERY` 的历史 CLOSED 可以被持久化且 `firstCloseTransition=true`，但不会变成新鲜 Live 机会。`IMPORT` 和 `REPLAY` 同样没有生产事件。B02 只在 Repository 报告 `firstCloseTransition=true`、显式 policy 为 `LIVE`、Market Application 的 `LiveClosedEventGate` 放行时创建 `market.api.KlineClosedEvent`。仅有输入状态 CLOSED 或 action CLOSED 不足以发布。生产 Gate 在 W07 实现恢复、对账与 Live boundary 前安全拒绝；不能用 WebSocket 连通、来源/通道或墙上时间推定资格。重复/冲突 CLOSED、CLOSED 后 OPEN、OPEN 与持久化失败均无事件。

事件仅含 `eventId`、规范 symbol/interval、Kline Market Time 的 `openTime/closeTime`、由 `QspClock` 获取的 Processing Time `occurredAt`，以及从入口 UUID 字符串无损解析的 `correlationId`。随机 `eventId` 不是业务幂等键；同一事实的稳定身份仍是 `symbol + interval + openTime`。事件不复制 OHLCV，也不携带 Binance、jOOQ 或仓库类型。

处理器在 `@Transactional` 中完成原子写入、资格判断和 `ApplicationEventPublisher.publishEvent`。项目使用 Spring Modulith 2.1.1 的 JDBC Event Publication Registry：针对事务监听器的发布记录与 Market 行在同一 PostgreSQL 事务写入；提交后可交付，回滚则两者均撤销。`local` 数据库环境由 Modulith 初始化自身 `EVENT_PUBLICATION` 框架表；默认无数据库启动关闭该初始化。没有 Market 自制 outbox。M2-W07/W08 已实现运行态 Live Gate；尚无生产消费者。测试监听器验证提交、回滚和消费者失败。未来消费者须使用事务事件监听器以纳入 Registry；跨模块交付按**至少一次**设计，不承诺传输恰好一次。消费者失败时 Registry 保留未完成记录供后续恢复，已提交 Market CLOSED 事实不会删除或补偿。

`closedEventCreated=true` 表示该处理调用已创建事件并交给事务发布机制；它不是外层事务最终提交证明，也不表示消费者处理成功。外层事务可随后回滚。OPEN、非 LIVE 首次关闭、Gate 拒绝、重复与冲突的结果均为 false。

Micrometer 记录 `qsp.market.kline.processed`、`open_updates`、`closed`、`duplicates`、`rejected`、`conflicts`、`closed_events.created`、`closed_events.suppressed` 计数及 `processing_duration`。事件抑制原因限 `NOT_FIRST_CLOSE`、`POLICY_NOT_LIVE`、`LIVE_GATE_DENIED`。标签只用固定 policy、action、reason；不使用 openTime、correlationId 或 UUID。冲突和持久化失败记录分类日志；不记录 OHLCV 原始帧或 SQL 异常文本。指标描述已完成的处理尝试；若外层事务随后回滚，指标不会充当持久事实证明。
