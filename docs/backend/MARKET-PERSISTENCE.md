# Market 持久化（M2-W02-B01 / B02）

正式依据：QSP-03D、QSP-15E。PostgreSQL 是规范化 MarketKline 历史的权威；Redis 不参与本批持久化。

`V003__create_market_kline.sql` 建立 `market_kline`。应用生成的 `id UUID` 是主键，`UNIQUE(symbol, interval, open_time)` 是持久自然身份。`symbol` 为最长 32 字符的 QSP canonical symbol，`interval` 为最长 3 字符的 QSP canonical token；两者均不保存 WebSocket topic。`source` 保存规范化来源（当前为 `BINANCE`），不保存 provider DTO、原始 JSON、channel 或 LIVE/RECOVERY 等处理策略。

表包含 OHLC 四个价格、base/quote volume、taker-buy base/quote volume、`trade_count BIGINT`、`state` 和全部正式时间列。价格及数量使用无固定 `(p,s)` 的 PostgreSQL `NUMERIC`，映射 Java `BigDecimal`。QSP-03D/15E 的 `NUMERIC(38,18)` 是建议示例；现有 MarketKline 不限制 18 位小数，固定 scale 会悄然舍入有效值。本批不引入 `setScale`、全局舍入模式或交易所精度规则。测试覆盖大整数、小数、超过 18 位的小数及不同 BigDecimal scale 的数值往返。

Market Time 为 `open_time`、`close_time`、可空的 `source_event_time`；Processing Time 为 `first_received_at`、`last_received_at`、可空的 `closed_at`、`created_at`、`updated_at`。全部使用 `TIMESTAMPTZ`，Java 以 `Instant` 表达。`close_time` 是市场 Candle 边界，`closed_at` 是首次持久确认 CLOSED 的处理时刻。数据库不生成这些时间的默认值；后续写入用例负责从 QspClock 传入处理时间。

数据库 CHECK 限制 `state` 为 `OPEN`/`CLOSED`、`open_time < close_time`、正数且上下界一致的 OHLC、非负成交量和成交笔数，以及 taker-buy base volume 不超过 base volume（与现有 MarketKline 领域校验一致）。自然唯一索引支持按 symbol/interval/open_time 查找和时间区间访问；`market_kline_closed_open_time_idx(symbol, interval, state, open_time DESC)` 支持最新 CLOSED 和有界 CLOSED 历史查询。未添加分区或逐列索引。

提交的 jOOQ 源码位于 `com.qsp.infrastructure.jooq.generated`，由一次性 PostgreSQL 18.6、Flyway 和 `scripts/generate-jooq.sh` 生成，构建中的一致性测试独立重生并比对。生成类型属于 SQL 持久化边界，不进入 `market.domain` 或 `market.api`。

B02 在 `market.application.MarketKlineRepository` 定义模块内部 Port；`market.internal.persistence.JooqMarketKlineRepository` 与 `MarketKlineRecordMapper` 负责 PostgreSQL/jOOQ、领域构造和 SQL 列映射。公开 `MarketQueryService` 由 `PostgresMarketQueryService` 实现。生成表与 Record 只供内部 SQL 适配器使用，分别经基础设施的 Modulith named interface 导出，不进入 `market.api` 或 `market.domain`。基础设施异常转换为 `MarketPersistenceException`，业务重复与冲突由 `KlineWriteResult.Outcome` 表达。

写入命令为 `MarketKlineWrite(kline, source, receivedAt)`；`MarketKline` 仍只保存市场事实。`receivedAt` 是调用方提供的 QSP 接收时间，`created_at`、`updated_at` 与首次 `closed_at` 取 `QspClock`。`first_received_at` 只在插入时写入；`last_received_at` 只在被接受的事实或状态更新时取原值与本次接收时间的较大值，重复、过期及冲突不推进；`updated_at` 只在插入或有意义更新时写入。重复 CLOSED 不改变 `closed_at`。市场 `close_time` 从未由处理时钟推断。

事务内先执行自然键 `INSERT ... ON CONFLICT DO NOTHING`。首个插入者得到插入结果；其他写入者等唯一键冲突决议结束后，以 `SELECT ... FOR UPDATE` 锁住已提交行，按以下矩阵决定结果并在同一事务内执行条件 `UPDATE ... WHERE id = ? AND state = 'OPEN'`。因此缺行竞争由 PostgreSQL 唯一键处理，同键现有行由行锁串行化；不使用 JVM/Redis 锁或全局 SERIALIZABLE。Repository 事务采用 REQUIRED，参与上层事务；外层回滚会撤销本次写入。首次关闭只由 `ABSENT→CLOSED` 或 `OPEN→CLOSED` 的获胜写入报告。

| 原状态 | 输入 | 结果 |
|---|---|---|
| 无 | OPEN | 插入 OPEN |
| 无 | CLOSED | 插入 CLOSED，首次关闭 |
| OPEN | 更新的有效 OPEN | 同行更新，保留 id 与 first_received_at |
| OPEN | 相同 OPEN | DUPLICATE_OPEN，无事实覆盖 |
| OPEN | 过期或单调性回退 OPEN | STALE_OPEN，无事实覆盖 |
| OPEN | CLOSED | 同行关闭，首次关闭 |
| CLOSED | 相同 CLOSED | DUPLICATE_CLOSED，无事实覆盖 |
| CLOSED | OPEN | OPEN_AFTER_CLOSED，无状态降级 |
| CLOSED | 不同 CLOSED | CLOSED_CONFLICT，保留已关闭事实 |

OPEN 双方都有 `sourceEventTime` 时，较早输入被忽略；时间相等或任一方缺失时，只接受累计成交笔数、base/quote volume、taker-buy volume 不回退且 high 不降低、low 不升高的观察。新 OPEN 缺失来源事件时间而当前行已有时，接受的单调更新保留已存时间；不推测提供方序列号。CLOSED 相等性比较 `closeTime`、四个 OHLC、base/quote volume、`tradeCount`、两项 taker-buy volume；BigDecimal 按数值比较，不把 scale 当市场事实。来源事件时间、来源、接收/关闭/创建/更新时间及 channel 均不决定 CLOSED 冲突。

`findByKey` 精确按自然键读取；`latestClosed` 以 CLOSED 过滤、`open_time DESC LIMIT 1`。历史查询始终绑定 symbol、interval、`[fromInclusive,toExclusive)`，仅返回 CLOSED，以 `open_time ASC` 排序，最大取 201 行供公开页的 `limit + 1` 判断。公开页上限 200，游标由 M1 `CursorToken` 编码与完整性校验，绑定规范化 symbol、interval、起止时间和 limit，按唯一 openTime keyset 前进；错误或上下文不符抛 `InvalidCursorException`。公开读取没有写入、网关、恢复或事件副作用。

四种数据库操作使用固定指标名 `market.kline.write/findByKey/latestClosed/closedRange`，仅写入 `operationName` 标签，不记录 SQL、bind 或请求值。后续 M2 批次已实现 ProcessMarketKlineUseCase、Closed Event、Binance 网关、恢复、就绪评估及 HTTP Read API。
