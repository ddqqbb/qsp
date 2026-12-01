# Market｜功能与接口目录

> M04 模块收口稿 · 待独立审核及 Human 验收，未开发/未执行工程验收。依据 R01～R10 中实际适用条款、已验收 P01、[RW01 素材][old] 及固定批准 V3。收口基线：`3936b4a2e114d1ae2c84932251664516e6533574`。临时编制区，不替代正式 INDEX 或原批准记录；最终迁移另获授权。

Market 是七模块唯一公开行情/价格证据 owner，无其他业务模块依赖。按真实交易对、实际需求及来源能力供给行情；不读业务私表、不取私有账户或凭据、不计算正式指标/订单/资金/NAV，不建立额外运行授权。一个模块共享兼容公开来源、不可变内容及有界资源；各运行独立计算、经济、订单和恢复状态。公共 BNB 仅实际估值/费用证据。无全市场监控、独立历史研究页或另存 Backtest 数据集入口。

<a id="functions"></a>
## 功能目录

REST 前缀：`/api/market/{symbol}`。前九项为 HTTP/SSE，其余为 Java/内部功能；Method/URL、输入输出、处理、事务及验收均以对应功能主定义为准。

| 功能 | 入口 |
| --- | --- |
| [MK-01 查询图表行情](CHART.md#mk-01) | GET `/chart` |
| [MK-02 历史准备及重试](CHART.md#mk-02) | POST `/chart/prepare` |
| [MK-03 查询准备进度](CHART.md#mk-03) | GET `/chart/works/{workId}` |
| [MK-04 取消本次获取](CHART.md#mk-04) | POST `/chart/works/{workId}/cancel` |
| [MK-05 释放图表需求](CHART.md#mk-05) | POST `/chart/demands/{demandId}/release` |
| [MK-06 实时图表更新](CHART.md#mk-06) | GET `/events`（SSE） |
| [MK-07 查询行情状态](SOURCE.md#mk-07) | GET `/status`（合并显示价、来源） |
| [MK-08 来源暂停及恢复](SOURCE.md#mk-08) | POST `/sources/{sourceKey}/control` |
| [MK-09 查询原来源操作](SOURCE.md#mk-09) | GET `/sources/{sourceKey}/operations/{operationId}` |
| [MK-10 实际需求及共享流](SOURCE.md#mk-10) | MarketInputApi.register / release |
| [MK-11 有限历史工作](SOURCE.md#mk-11) | prepare / readWork / cancelWork |
| [MK-12 来源预算、连接与恢复](SOURCE.md#mk-12) | MarketSourceAdapter |
| [MK-13 行情归一及校验](INPUT.md#mk-13) | MarketNormalizer.normalize |
| [MK-14 去重、前缀更新及聚合](INPUT.md#mk-14) | merge / aggregate15m |
| [MK-15 完成根存储及缓存](INPUT.md#mk-15) | ContentStore |
| [MK-16 固定正式行情输入](INPUT.md#mk-16) | MarketInputApi.freeze / readFixedPage / releaseFixed |
| [MK-17 Backtest 新数据集获取](INPUT.md#mk-17) | MarketDatasetInputApi |
| [MK-18 当前真实成交价](PRICE.md#mk-18) | MarketPriceApi.readPrice（CURRENT_TRADE / SIMULATION_REFERENCE） |
| [MK-19 执行买卖报价](PRICE.md#mk-19) | readPrice（EXECUTION_ASK / EXECUTION_BID） |
| [MK-20 公共BNB当前估值及预计费](PRICE.md#mk-20) | readPrice（PUBLIC_BNB_CURRENT / REAL_BNB_EXIT_FEE_CURRENT） |
| [MK-21 BNB历史费及适用外部流](PRICE.md#mk-21) | preparePriceEvidence / readPrice（REAL_BNB_FEE_HISTORY / REAL_BNB_FLOW_HISTORY） |
| [MK-22 价格失效及可靠更正](PRICE.md#mk-22) | readHead / 内部发布头 |

<a id="contracts"></a>
## 共同合同与数据入口

| 实际合同 | 唯一主定义 |
| --- | --- |
| 会话、HTTP、时间数值、SSE、资源及真实短门 | [SYSTEM][system] · [HTTP][http] · [安全][security] · [数据语义][data] |
| HTTP 图表DTO、SSE、展示指标 | [CHART](CHART.md#common) · [ChartCandle](CHART.md#chart-candle) · [MK-06](CHART.md#mk-06) |
| 实际需求/证据品种及消费scope | [ConsumerContext / DemandKey / MarketDemand](SOURCE.md#demand-contract) |
| 准备、进度、取消、重试与释放 | [PrepareRequest / PrepareView](SOURCE.md#work-contract) · [原工作边界](SOURCE.md#retry-cancel) |
| 来源适配、共享限额、主动控制 | [SOURCE](SOURCE.md#mk-12) · [控制/恢复](SOURCE.md#source-restrictions) · [控制回执](SOURCE.md#mk-09) |
| CandleValue、零成交、聚合 | [INPUT](INPUT.md#candle-value) · [质量](INPUT.md#zero-trade) · [聚合](INPUT.md#aggregate) |
| Java 公开输入与固定证据 | [MarketInputApi / LiveCutoff](INPUT.md#input-api)（8方法） · [MarketDatasetInputApi](INPUT.md#mk-17)（3方法） |
| 价格用途、时间政策、固定头及最终复核 | [MarketPriceApi](PRICE.md#price-api)（3方法） · [时效](PRICE.md#time-proof) · [共同门](PRICE.md#price-interlock) |
| 展示价格/当前来源状态 | [PriceDisplay](SOURCE.md#price-display) · [SourceView](SOURCE.md#source-view)；不替代正式价格证据 |

实现按实际功能组织普通 Java api/业务处理/来源适配及持久化，不要求每接口独立类。图表与正式 owner 的实际准备经 SOURCE→INPUT 核验/归并/发布；只读图表及固定输入读取实际值，PRICE 按用途核价格；发布影响 REAL 的必要质量/价格头及最终检查共用原短门。三个公开 Java 合同共14个方法（内部 MarketSourceAdapter/Normalizer 不计），不增后台 HTTP。

| 已有候选表 / 临时对象 | 权威与读写入口 |
| --- | --- |
| [market_kline_15m][kline] | INPUT [MK-15](INPUT.md#storage-write)：完成根唯一原身份/修订、同值复用、可靠更正；CHART/SOURCE 通过既有 Market 能力读取。 |
| [market_source_control][source-table] | SOURCE [MK-08](SOURCE.md#mk-08)、[MK-12](SOURCE.md#source-restrictions)：真实sourceKey限制、控制修订及必要原回执同事务。 |
| [market_quality_issue][issue] | INPUT [失效及恢复](INPUT.md#storage-recovery)、PRICE [MK-22](PRICE.md#mk-22)：实际范围/原内容/证据/恢复依据；原失效不能因普通保存失败而放行。 |
| 需求/工作/连接/1s/形成根/当前价/固定临时块 | 有界内存及临时内容，不新增永久任务、价格、指标或订阅表；原消费者持久保存必要实际正式依据。 |
| Backtest 1s 数据集 | INPUT [MK-17](INPUT.md#mk-17) 交本次获取原固定块，Backtest owner 保实际正文/manifest及管理责任，P04 展开；不以普通库代替。 |

<a id="verification"></a>
## 联合核查与待验

M04 编制自检（不是独立审核或工程执行）。四份稿22项功能、9个HTTP/SSE、原103项用例行不删；所有用例 NOT_EXECUTED。RW01 验收标题所述原21项及后加夹具，实际详细表合计27行；按下列真实组逐项对应，不改变原正文统计或验收状态。

| RW01 详细场景 | 新稿覆盖索引 |
| --- | --- |
| [输入7项][v-input] | [INPUT 验收映射](INPUT.md#verification) |
| [来源7项][v-source] | [SOURCE 验收映射](SOURCE.md#verification) |
| [存储3项][v-storage] | [INPUT 验收映射](INPUT.md#verification) |
| [价格6项][v-price] | [PRICE 验收映射](PRICE.md#verification) |
| [图表第1项][v-chart]：历史窗口、前置、拖动 | [MK-01](CHART.md#mk-01) T01/T02；[MK-02](CHART.md#mk-02) T01/T02；MK-05-T03 |
| 图表第2项：展示指标/颜色/形成/光标 | MK-01-T03、[MK-06](CHART.md#mk-06) T01/T04 |
| 图表第3项：快照接缝/慢客户端/历史位置 | MK-06-T01～03/T05，MK-01-T02/T04 |
| 图表第4项：REST/SSE身份、范围、精度及更正 | MK-01-T01/T04、MK-06-T01～04 |

收口后的跨文件组合断言（执行对应原用例时联测，不另计新增用例）：

| 核查点 | 对应用例与必须行为 |
| --- | --- |
| C01 单一接口与范围 | MK-02-T02、MK-11-T02/T04/T06：同准确范围工作共享；部分重叠仅底层复用，消费者修订/终态独立；取消≠释放，失效临时键不复活，GET/HEAD/SSE不取数。 |
| C02 身份及固定引用 | MK-16-T01/T04/T05、MK-20-T02、MK-21-T05：真实证据品种与消费symbol/scope分别核；仅原允许的估值依赖可异品种；释放需求不破坏在用固定值，不跨运行操作。 |
| C03 原根及截取 | MK-01-T03/T05、MK-13-T04、MK-14-T03/T04、MK-16-T02、MK-18-T02/T03：有证零量/覆盖与承接价独立；本轮同一LiveCutoff，不回填后来DB头、价格或未可知秒。 |
| C04 新获取与分块 | MK-17-T01～05、MK-11-T05：独立本次新获取、原块/游标及实际保留区分；临时聚合不污染共享实时头，释放原块不重取；READY只由Backtest可靠保存判定。 |
| C05 控制、写入及复核 | MK-08-T04/T05、MK-09-T01、MK-12-T01/T03～05、MK-15-T02～04/T06、MK-22-T01/T02/T04/T06：原控制效果与回执同事务，必要保护发布未证不报完成；真实门/源封口各自先后，旧正常头不覆盖失效，未知/到期不放行。 |
| C06 价格/经济边界 | MK-19-T02～04、MK-20-T01～05、MK-21-T01～07、MK-22-T05/T06：真实报价未证不得以成交替代；BNB三用途、同时间候选、原币及历史等值、独立NAV、R05固定S和R09完整经济保持。 |

D 类继续开放：[R06][r06] 全部技术待验、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02 与原 [B-01～05、N1/N2/N3、V/X/NOTE][notes]。R04 正式组件/合法起点、R05 固定止损及有效触发、R07 正式证据留存、R09 完整经济和 R10 公共BNB/独立scope/冻结旧成绩保持。B-03 P0 CONTRACT_OPEN（真实端点、精度、分页/覆盖、最近性/同时间证明）、独立真实盘口时效/连续性政策未证，不套成交3秒；实际限额、时钟、PG并发与未知、保护发布/连接关闭/冷启动、失效持久及崩溃、总资源/性能/备份仍须实测。缺证按实际依赖受限；无未决产品变更或新增R11。P03 负责实际经济差额/原订单及真实来源闭包，P04 负责固定数据集及共同模拟/恢复；不得以本模块收口代替后续 owner 审核或启用 REAL。

[WORKFLOW](../../06-WORKFLOW.md#checkpoint) · [正式素材][old] · [原验收][v-input]

[old]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/MARKET.md
[system]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md
[http]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#http-contract
[security]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#security
[data]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#data-semantics
[kline]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-market-kline-15m
[source-table]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-market-source-control
[issue]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-market-quality-issue
[v-input]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-market-input
[v-source]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-market-source
[v-storage]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-market-storage
[v-price]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-market-price
[v-chart]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-market-chart
[r06]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r06
[notes]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r10-verification
