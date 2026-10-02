# Market 持久化（M2-W02-B01）

正式依据：QSP-03D、QSP-15E。PostgreSQL 是规范化 MarketKline 历史的权威；Redis 不参与本批持久化。

`V003__create_market_kline.sql` 建立 `market_kline`。应用生成的 `id UUID` 是主键，`UNIQUE(symbol, interval, open_time)` 是持久自然身份。`symbol` 为最长 32 字符的 QSP canonical symbol，`interval` 为最长 3 字符的 QSP canonical token；两者均不保存 WebSocket topic。`source` 保存规范化来源（当前为 `BINANCE`），不保存 provider DTO、原始 JSON、channel 或 LIVE/RECOVERY 等处理策略。

表包含 OHLC 四个价格、base/quote volume、taker-buy base/quote volume、`trade_count BIGINT`、`state` 和全部正式时间列。价格及数量使用无固定 `(p,s)` 的 PostgreSQL `NUMERIC`，映射 Java `BigDecimal`。QSP-03D/15E 的 `NUMERIC(38,18)` 是建议示例；现有 MarketKline 不限制 18 位小数，固定 scale 会悄然舍入有效值。本批不引入 `setScale`、全局舍入模式或交易所精度规则。测试覆盖大整数、小数、超过 18 位的小数及不同 BigDecimal scale 的数值往返。

Market Time 为 `open_time`、`close_time`、可空的 `source_event_time`；Processing Time 为 `first_received_at`、`last_received_at`、可空的 `closed_at`、`created_at`、`updated_at`。全部使用 `TIMESTAMPTZ`，Java 以 `Instant` 表达。`close_time` 是市场 Candle 边界，`closed_at` 是首次持久确认 CLOSED 的处理时刻。数据库不生成这些时间的默认值；后续写入用例负责从 QspClock 传入处理时间。

数据库 CHECK 限制 `state` 为 `OPEN`/`CLOSED`、`open_time < close_time`、正数且上下界一致的 OHLC、非负成交量和成交笔数，以及 taker-buy base volume 不超过 base volume（与现有 MarketKline 领域校验一致）。自然唯一索引支持按 symbol/interval/open_time 查找和时间区间访问；`market_kline_closed_open_time_idx(symbol, interval, state, open_time DESC)` 支持最新 CLOSED 和有界 CLOSED 历史查询。未添加分区或逐列索引。

提交的 jOOQ 源码位于 `com.qsp.infrastructure.jooq.generated`，由一次性 PostgreSQL 18.6、Flyway 和 `scripts/generate-jooq.sh` 生成，构建中的一致性测试独立重生并比对。生成类型属于 SQL 持久化边界，不进入 `market.domain` 或 `market.api`。

本批只有 schema 和测试。原子写入、首次 CLOSED 竞争、生产 Repository、MarketQueryService 实现及事件发布留给后续批次。
