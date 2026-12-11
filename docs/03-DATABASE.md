# QSP V4｜数据库设计

> V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](06-WORKFLOW.md#checkpoint)。 本文件是唯一DATABASE，定义现行详细数据合同，不是完整物理表清单、DDL 或已迁移 schema；全部数据身份、精度、关系、约束、事务及技术待验保持。

[返回总目录](01-INDEX.md)

| 数据专题 | 导航 |
| --- | --- |
| 共同身份、精确数值及时间 | [数据语义](#data-semantics) · [核心关系](#relationships) |
| Market | [表清单](#market-data) · [15m完成根](#table-market-kline) · [来源控制](#table-market-source-control) · [质量依据](#table-market-quality-issue) |
| Strategy | [表清单](#strategy-data) · [源配置](#table-strategy-config) · [快照](#table-strategy-snapshot) · [运行头](#table-strategy-runtime) · [份额](#table-strategy-share-state) · [计算状态](#table-strategy-calc-state) · [关键轮](#table-strategy-key-round) · [候选](#table-strategy-candidate) · [关键事件](#table-strategy-key-event) · [原操作](#table-strategy-operation) |
| P03 详细数据 | [共同表示](#p03-common-data) · [Account](#account-data) · [Portfolio](#portfolio-data) · [Trading](#trading-data) · [遗留订单](#legacy-data) · [联合键](#joint-data-keys) · [全局ER](#joint-core-er) |
| P04 详细数据 | [Backtest](#backtest-data) · [Shadow](#shadow-data) · [固定值与文件](#p04-data-shapes) · [联合数据](#p04-relationships) · [原子集合](#p04-atomic-sets) · [功能覆盖](#p04-data-coverage) |
| 事务与物理实施 | [原子集合总览](#transactions) · [P02 数据操作](#p02-data-operations) · [31项联合原子集合](#joint-atomic-sets) |


<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 1. 设计原则

PostgreSQL 保存正式业务事实及可靠事务；独立数据集正文、秘密文件等需要可靠保存的文件与数据库引用共同构成持久化集合。每一业务对象归属唯一 owner，集中设计不产生第八个模块，也不开放跨 owner 仓储、生成表或 SQL。

- 核心身份、关系、业务含义、必要唯一性与原子性在本文件集中维护。
- 公式、资格和状态变化的详细语义由实际业务 owner 定义；页面展示、接口普通 DTO、临时变量不作为集中数据库字段字典。
- 一个逻辑对象不一定对应一张表。正式设计给出候选主键/业务唯一键、字段必填/条件、必要关系、索引建议及生命周期；最终物理字段、索引SQL、DDL与Flyway迁移由实施方案核实，不得自行修改业务约束。
- [共同资源顺序和未知处理](02-SYSTEM.md#coordination) 是本文件事务设计的前提；不以全局锁或数据库状态字段代替业务许可。

<a id="table-design"></a>

### 候选表设计格式

按实际模块功能逐步维护：

| 内容 | 设计深度 |
| --- | --- |
| 表清单 | 候选英文表名、中文含义和主要用途。 |
| 核心字段 | 每张核心表独立锚点与逐字段表（字段、建议类型、必填/条件/默认、业务含义），明确逻辑主键及业务唯一键。 |
| 查询与生命周期 | 相关索引建议、真实关系、创建/更新/清理及关联功能、验收链接。 |
| 关系图 | 局部 Mermaid ER 图，标明基数、必要引用及 owner；核心表逐步明确后补全局核心 ER 总图。 |
| 关键约束 | 唯一性、不变量、可靠事务、未知与恢复所需证据。 |

表名、拆分/合并、物理主键、精确字段类型、索引及完整 DDL 尚可在后续设计和编码前实施方案中调整；业务身份、必要唯一性、精度及原子性必须保持。无需为每个对象强制建独立表，不把普通缓存或展示字段全部持久化。候选设计直接维护最新正文，不保留过时结构。

Market、Strategy 原P02表级字段及局部ER保持并按P03实际专项定向更新；Account、Portfolio、Trading 展开共同身份、真实逐表及联合数据、全局核心ER。Backtest、Shadow按P04-4B实际逐表及既有S/P/T精确增补正式展开，不为每币种复制表或预建无用对象。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="data-semantics"></a>

## 2. 共同身份与精确数据语义

### 身份与修订

| 概念 | 持久化语义 |
| --- | --- |
| purpose / scope | REAL、BACKTEST、SHADOW；运行可变事实按 purpose 与 businessRunId 归属，运行固定规范化 symbol、baseAsset、USDT quoteAsset；引用须保持同一实际 symbol。独立源策略库、账户接入、数据集及共享行情不需先有运行。 |
| 运行资格 | REAL 按稳定账户/环境/symbol 最多一个活动周期；Shadow 按 symbol 最多一个活动模拟周期；Backtest 全程序单历史推进槽。持久原 owner、代次、修订及可靠释放，不以 UI、进程锁、租约或心跳代替。初始化/待启动/暂停/受限/结束未知均不释放周期资格。 |
| 源策略与固定配置 | strategyId 固定 symbol；同 symbol/nameKey 唯一，删除后新建用新身份；应用 snapshotId 固定 scope/symbol，Backtest 每 run 固定配置而非应用快照。源删除不级联破坏固定依据。 |
| 原操作与回执 | 稳定原逻辑键、目标、固定内容、适用修订及可靠结果。原键同内容复用、异内容冲突；回执与对应业务提交原子一致。 |
| REAL 身份 | 交易所、环境、稳定账户及准确 symbol；绑定及凭据各有自己的修订。换 Key 不换原经济身份。真实OrderKey=(实际稳定账户环境域,symbol,orderId)，RealFillRoot=(同域,symbol,tradeId)，orderId为关联核对条件非Fill唯一键，同根不同orderId保实际冲突证据；模拟按准确scope/原simOrder及原合法成交观察键，互不混域；原 clientOrderId 同账户环境终身不复用，外部 ID 无损字符串存取。 |
| 公共与运行资本 | 公共归属按稳定账户/环境及实际资产，运行归属按准确 scope/symbol；真实资产一份，公共 BNB 与未分配资产及运行所属资产区分，预占按原责任唯一。资金授权来源及资格不得随周期删除丢失。 |
| 原业务根及后续修订 | 不以进程号、时间戳、新 runId 或新随机 ID 替换既有根；迟到事实、合法更正、公共责任交接和原回执仍关联原身份。历史清理不重置原根/已消费修订或安全隔离证据。 经济根仅REAL_FILL、SIM_FILL、EXTERNAL_FLOW（真实A sourceFlowRef）、AUTHORIZATION_FLOW（scope+原operationId）、INITIAL_BASELINE（公共稳定域或独立原scope）；归属/修订不重立根。无Fill责任变化以真实原责任键及稳定ComponentKey承载，不是第六经济根。源/事实/目标/已消费版本及实际回执独立。正常QSP原request及REAL/SHADOW原买入快照真实条件必有，BT原固定子运行配置不造快照；已证外部不造QSP键，疑似未证保真实责任。 |
| 不可变证据 | 保存实际内容、来源、可知边界、修订、影响及必要引用；不能只保存 hash 或可淘汰缓存指针。 |
| 缺证与未知 | 真实零、未发生、未知、部分已证分别表达。保留未决范围和证据，不以后写覆盖冲突或未知责任。 |

### 数值

源数量、价格、quote、原币费用及资产向量使用无损十进制和必要原字符串，Java BigDecimal / PostgreSQL NUMERIC 不得静默截断。资源/表示不足明确失败待核，不降精度继续。

派生成本分摊、现金分类及 NAV 份数/净值采用精确有理数 ExactRatio(BigInteger num, den)：分母为正、约分、零为 0/1，有限十进制可精确转换。使用精确算术及比较，不用 double、JavaScript Number 或固定 scale 替代。Strategy 的 decimal-r01 为 34 位 HALF_EVEN 的一次适用投影，保存原 exact 值、投影版本与 basis 引用；Trading 最终按精确值、真实 tick/step 和费用复核。显示值标 displayOnly，不回流决策。

例如原 Q=3、C=1，连续实际退出 1 单位时每次精确结转 1/3，最后量和成本均归零；不能用显示的 0.33/0.33/0.34 决定利润。实际成本、费用及止盈公式在 Portfolio / Strategy 编制，精确分摊不等于任意比例自动退出。

### 时间

绝对时刻无损归一为 UTC Unix 微秒，保留源单位、原精度及有证可能时间区间；补三个零不产生微秒精度或跨源先后证明。区间半开 [from,to)，分别表达原业务时点、源事件、区间起止、接收、核验/接受、实际处理顺序和 knownThrough；不以读取或 ACK 时点替代业务时点。实际行情能力、完成/覆盖及历史价格证据由 Market 细化。业务日及调度见 [SYSTEM](02-SYSTEM.md#http)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="relationships"></a>

## 3. 核心关系总览

```mermaid
flowchart TD
    S["Strategy：symbol 源配置 / scope 快照"] --> J["关键判断 / Candidate / 必要状态"]
    J --> I["Trading：原意图 / 请求"]
    I --> O["订单 / 模拟订单"]
    O --> F["Fill / 费用"]
    I --> L["Portfolio：原预占 / logicalBuy"]
    F --> E["原根经济应用 / 修订"]
    E --> P["独立运行资产 / 份额 / 成本 / NAV"]
    E -->|REAL 公共影响| C["Portfolio：公共归属 / 来源授权 / BNB"]
    A["Account：公共外部观察"] --> O
    A -->|无 Fill 流| E
    C -->|合法授权| P
    P -->|可靠结束交接| C
    O -->|未清原责任| LEG["Trading：遗留订单待办"]
    L -->|同一原占用转归属| C
    LEG -->|关联原责任及核清| C
    P -->|冻结交还前结果| SUM["REAL 周期摘要"]
    M["Market：symbol 行情及价格证据"] --> J
    M --> E
    BT["Backtest：固定 symbol 数据集 / 子运行 / 单历史槽"] --> J
    SH["Shadow：symbol 模拟周期 / 单活动资格"] --> J
```

本图是核心对象与事实流总览；详细表级关系见[全局核心ER](#joint-core-er)及各owner局部ER。本图不另定义表、外键或第二事实权威。箭头不代表物理外键或 Java 依赖。Account 到经济应用的直接路径仅限无 Fill 外部流。人工来源、外部已证成交也必须有准确原身份和证据，并非所有订单必有 Strategy Candidate。公共资本箭头只适用于 REAL；模拟自身虚拟经济不消费公共来源、资金或 BNB。交接不是第二笔经济应用或第二预占；图中关系不要求相应对象一一独立建表。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 4. Market、Strategy、Backtest、Shadow 详细数据

下列为 P01 已识别的必要对象范围及共同身份合同。模块编制时在所属章节补充准确字段、必要关系和生命周期；不会另建一份重复数据规格。

<a id="strategy-data"></a>

### Strategy

本节展开 P02 的候选逻辑组织；功能及算法唯一主定义见 [Strategy](modules/strategy/README.md)。scope 的运行生命周期仍由相应 owner 管理，以下只存 Strategy 自有控制、配置、判断及状态。以下给出逐表候选类型、约束、索引及生命周期；物理拆分/合并、最终SQL/Flyway仍在实施方案核实，不以改变物理形态降低原身份/精度/原子性。

#### 候选表清单

| 候选表 | 中文含义 | 用途 |
| --- | --- | --- |
| [strategy_config](#table-strategy-config) | 源策略 | 交易对内独立可编辑完整配置 |
| [strategy_snapshot](#table-strategy-snapshot) | 应用快照 | REAL/Shadow 不可变实际应用配置 |
| [strategy_runtime](#table-strategy-runtime) | 策略运行头 | 当前应用、控制、计划、可靠前态/进度及未决轮 |
| [strategy_share_state](#table-strategy-share-state) | 份额策略状态 | 当前卖出绑定、追踪、止损计划及有效触发 |
| [strategy_calc_state](#table-strategy-calc-state) | 必要连续计算状态 | 指标实际前态、种子、位置与计算代次 |
| [strategy_key_round](#table-strategy-key-round) | 关键正式轮 | 产生 Candidate 的完整原轮判断及共用实际依据 |
| [strategy_candidate](#table-strategy-candidate) | 正式候选 | 已可靠正式提交的单项交易建议及依据 |
| [strategy_key_event](#table-strategy-key-event) | 关键业务事件 | 必要激活/冻结/阶段变化、计划/触发、控制、恢复及实质限制变化 |
| [strategy_operation](#table-strategy-operation) | 业务操作回执 | 保存/删除/应用/控制等必要原操作身份和结果（可复用共同回执组织） |

不设置独立普通全量轮、最新普通判断、机会事实、单指标专表、FIXED 目标锁存或打印持久表。实际共享证据可规范化为可靠关联对象，不只存 hash；普通已可靠封闭轮不要求永久一轮一回执。持仓、原订单、firstFill/在途、VWAP、经济与来源权威仍归原 owner。

<a id="table-strategy-config"></a>

#### strategy_config — 源策略配置

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| strategy_id | UUID（内部稳定ID候选） | PK；不可复用 | 实际源身份，删除后新建新ID |
| symbol | VARCHAR | NOT NULL；不可变 | 创建固定交易对 |
| name | TEXT | NOT NULL；trim后1～80码点，单行 | 显示名及原大小写、内部空格 |
| name_key | TEXT（确定性比较） | NOT NULL；与symbol唯一 | 仅确认的trim/ASCII折叠，不能用默认locale额外等价 |
| description | TEXT | 可空；≤2000码点 | 策略说明 |
| config | JSONB | NOT NULL；完整合法结构 | 组件/信号树、六机会、卖出配置及实际版本；无运行状态 |
| format_version | VARCHAR | NOT NULL | 实际配置格式 |
| revision | BIGINT（本地修订） | NOT NULL；候选初始1，合法改变推进 | 并发保存/改名/删除的预期修订 |

**P04模拟用途/关系及安全保留补充：** 原symbol唯一源、完整配置及版本；不增加BT源表/旧任务外键。整体删除：共享源及ST-03已独立复制的新策略禁止由整体模拟删除操作。普通历史来源说明非持续活动引用。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | strategy_id；UNIQUE(symbol,name_key)；源固定归属，不允许迟到保存upsert复活。 |
| 关系与必要索引 | (symbol,name_key)唯一索引同时支持列表；按(symbol,strategy_id)核实际源；name_key 使用可证确定性比较而非默认字符等价；实际实现用正反例核查。 |
| 创建、更新及清理 | create/save/delete 在原操作及准确源资源保护下可靠提交，回执同事务；删除不级联快照/固定回测配置/订单/历史。源不维护草稿或回收站。 |

[配置 REST/Java](modules/strategy/CONFIG.md#functions) · [配置 JSON 合同](modules/strategy/CONFIG.md#strategy-config) · [验收](04-DEVELOPMENT.md#verify-strategy-library)


<a id="table-strategy-snapshot"></a>

#### strategy_snapshot — 不可变应用快照

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| snapshot_id | UUID（内部稳定ID候选） | PK；不可复用 | REAL/Shadow 实际新应用身份 |
| purpose | VARCHAR | NOT NULL；REAL/SHADOW | 不为Backtest创建 |
| business_run_id | UUID（内部稳定ID候选） | NOT NULL | 原运行身份 |
| symbol | VARCHAR | NOT NULL；不可变 | 准确规范交易对，与原 scope 一致 |
| source_strategy_id | UUID（内部稳定ID候选） | NOT NULL；历史身份 | 原源ID，即使源已删除 |
| source_name | TEXT | NOT NULL | 实际应用时名称 |
| source_revision | BIGINT（本地修订） | NOT NULL | 准确原源修订 |
| fixed_config | JSONB | NOT NULL；不可变 | 完整实际固定配置，不能回读最新源 |
| format_version | VARCHAR | NOT NULL | 实际配置格式 |
| algorithm_versions | JSONB | NOT NULL | 稳定组件算法语义 |
| apply_operation_id | UUID（内部稳定ID候选） | NOT NULL；准确原固定/应用操作 | 原可靠回执引用，初始化也用其原确认身份 |
| applied_at | BIGINT（UTC微秒） | NOT NULL | 实际可靠应用业务时点 |
| applied_basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 所属运行、原确认、适用范围及必要依据 |

**P04模拟用途/关系及安全保留补充：** REAL/SHADOW原scope；SH初始及实际应用快照不变，BT禁止snapshot；原source身份/全文不可变。整体删除：SH目标专属快照按真实绑定/请求/原回执/共享证据确定，先安全解除专属引用再删除，无独立快照删除；源及他scope保。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | snapshot_id；UNIQUE(scope,snapshot_id)，同scope/apply_operation_id 对真正新应用至多一快照；symbol一致；不按JSON相等跨身份去重。 |
| 关系与必要索引 | (purpose,business_run_id,applied_at,snapshot_id) 查询运行历史；(symbol,source_strategy_id) 统计现存快照；原source无强制FK阻删；真实所属运行/引用核一致。 |
| 创建、更新及清理 | 仅真实新应用及实际初始固定创建；S02 A-01同源同完整业务配置/格式/算法版本复用现行，源名称/说明或未应用编辑导致修订变化不单独新建，原快照名称/来源修订保持；不同源或真实X→Y→X新建。保存/同键重送/无变化/仅改绑现行不新建。随所属运行保留，当前运行即使无交易也不独删；REAL安全清理及模拟原历史规则保留。 |

[应用及快照接口](modules/strategy/APPLICATION.md#functions) · [生命周期](modules/strategy/APPLICATION.md#snapshot-contract) · [验收](04-DEVELOPMENT.md#verify-strategy-application)


<a id="table-strategy-runtime"></a>

#### strategy_runtime — 运行策略头、控制及可信进度

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | VARCHAR | NOT NULL；运行用途 | REAL / BACKTEST / SHADOW |
| business_run_id | UUID（内部稳定ID候选） | NOT NULL | 原运行身份 |
| symbol | VARCHAR | NOT NULL；不可变 | 准确规范交易对，与原 scope 一致 |
| current_snapshot_id | UUID（内部稳定ID候选） |条件可空；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | REAL/SHADOW已建立时实际指针；Backtest为空 |
| fixed_config_ref | JSONB（无损实际依据/可靠引用） |Backtest条件必有；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原子运行固定配置，非第二配置权威 |
| main_control | VARCHAR |REAL/SHADOW条件必有；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） |RUNNING/PAUSED，生命周期唯一归原P（REAL），待START内部无推进控制值（候选PAUSED）不显示已启动暂停；首次START同外层可靠建立RUNNING，保持真实已有方向；SH生命周期归Shadow，PENDING_START内部PAUSED不显示已启动暂停；BT无主控及双开关，BT窄gate非业务主控 |
| buy_enabled | BOOLEAN |REAL/SHADOW新初始化默认true；BT不赋开关；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 实际自动买入 |
| sell_enabled | BOOLEAN |REAL/SHADOW新初始化默认true；BT不赋开关；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 实际自动卖出 |
| control_generation | BIGINT（本地修订） |NOT NULL（适用控制）；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 控制代次，拦旧路径 |
| application_revision | BIGINT（本地修订） |按用途必有；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 当前应用/固定依据修订 |
| execution_epoch | UUID（内部稳定ID候选） | NOT NULL（实际执行代次） | 重启/可靠封闭的准确代次 |
| schedule_anchor | BIGINT（UTC微秒） |REAL待START未成立可空、首次START可靠成立后必有；SHADOW可靠初始化时固定并必有；BACKTEST按原固定合法计划必有；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | REAL唯一原START实际UTC微秒anchor，未成立UNESTABLISHED非0/CREATE/ACK；SHADOW首次START不重设初始化anchor，跨过点不补；BACKTEST沿实际已固定子运行计划和历史时钟，不补默认或虚造新锚。旧未知保真实限制。 |
| schedule_interval | BIGINT（微秒时长） |正；新初始化默认15s，实际合法配置固定；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原计划间隔；REAL初始化可靠成立时固定，Shadow/BT按原初始化/任务确认固定；运行内不改，缺旧真实计划不填默认 |
| schedule_revision | BIGINT（本地修订） |NOT NULL（有计划）；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 计划修订 |
| trusted_progress | JSONB（无损实际依据/可靠引用） |按已发生责任保存；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 准确原轮身份、实际结局及可信推进 |
| closed_boundary | JSONB（无损实际依据/可靠引用） | 可空；有封闭责任必有 | 可靠旧路径栅栏，非最大轮号证明所有成功；REAL END_ENTRY及最终终止/实际截止/原operation、必要成员及不可复活证据，安全清理后保实际必要原引用 |
| pending_round | JSONB（无损实际依据/可靠引用） |可空；未完/未知必有；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 未完阶段、原轮、必要恢复引用 |
| realtime_fence | JSONB（无损实际依据/可靠引用） |实时用途按责任必有；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 实际固定/控制/处理边界，不以计划墙钟替代 |
| accepted_epoch_seq | JSONB（无损实际依据/可靠引用） |LIVE按实际依据；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原接纳高水位 |
| recovery_basis | JSONB（无损实际依据/可靠引用） |按原授权及限制必有；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 逐运行普通恢复门及必要限制；混用原因及解除归A，S原确认/分量回执引用，不复制原因权威；灾后T决定，S只提供实际旧路径证据 |
| revision | BIGINT（本地修订） | NOT NULL | 当前可信头 |
| simulation_lifecycle_ref | Ref | BACKTEST/SHADOW实际初始化且正文保留时条件 | 原BT/SH真实固定条件/原外层init/资格及真实封闭依据，非第二权威 |
| simulation_gate | Evidence | 模拟实际运行头正文保留时必；已可靠删除封闭后依法清除可空 | BT窄gate或SH窄阶段/真实资格/epoch，见下 |
| history_delete_ref | Ref | 模拟DELETING/DELETED必 | 原准确外层整体删除身份、可靠封闭及必要原修订 |
| history_body_state | Enum | 模拟实际头；RETAINED/DELETING/DELETED | 原真实历史可用性窄投影，仅同原BT/SH删除事务改变 |

**P04实际窄资格及结构：**


| 用途 | 实际字段及条件 |
| --- | --- |
| BT | originalTaskId/原slotGrantRevision/epoch、固定run及inputRef、position/phase（OPEN_POSITION实际OBSERVE/ROUND/POST等、DRAIN/SEALED）、真实checkpointRevision及实际原前序证据、真实原取消/关闭/终结依据；只在BT原同库事务随原可信checkpoint推进或封闭，不能独立授slot/新位置。 |
| SH | qualificationRevision/原cycleRevision、stage=PENDING_START/STARTED/ENDING/SEALED、epoch、原init/START/END/永久封闭及实际恢复门；实际P早序guard后取S门，仅真实Shadow外层生命周期事务改变阶段；实际S控制/应用/轮仍S权威。 |
| SH pending_round | 原RoundKey、原epoch/control/application/schedule revision、实际准入位置、最近已证处理/封闭范围、M诊断publication head及真实可能目标范围、原固定尝试知识/原FRef（若实际已取得）、真实未解；只当前必要原窗口。 |
| SH realtime_fence/closed_boundary | 原scope/epoch、实际F（M真实fixedRef、inputEpoch、acceptedSeq、实际捕获时点/范围、实际合法需求、前序T/P refs及真实修订）、控制/处理/断连/结束实际边界、真实覆盖/缺口及原未解；不同用途观察引用独立；未知不填推测F，不以max序证完整。 |
| trusted_progress/recovery_basis | BT精确原RoundKey/阶段及已成效果；SH原实际可信轮及实际栅栏，重启三许可中S只持自身新自动门/真实恢复依据，旧T单和本人独立许可由原owner合取；不复活旧Candidate/H/止损。 |

原PK(scope)、symbol、索引及真实固定应用引用保持；模拟历史可用性/实际head范围扫描索引按真实需要；不建新gate表。删除保留同一实际已存在runtime的最小永久封闭头：scope/symbol、revision/必要旧execution_epoch、closed_boundary（真实原永久封闭）、history_delete_ref/body_state及真正必要原操作引用；可靠DELETING已全部目标封闭后仅在原授权清理事务内逐片清、DELETED可清current_snapshot_id/fixed_config_ref、main_control、开关、非必要control/application/schedule revisions、anchor/interval、trusted_progress/pending_round/realtime_fence/accepted_epoch_seq/recovery_basis及simulation_lifecycle_ref/gate历史正文（如封闭需要原代次或精确旧事实引用保实际必要值）。原这些列的正常NOT NULL/条件必填只对有正文真实适用运行头；删除态不再适用合法运行字段，不造0/假快照。DELETING只准原删除，实际未完/依赖未核不先SEAL。所有新写入口检查真实永久封闭，不因原正文缺失补建；已证未初始化无runtime不造。原REAL END/DETAIL_CLEANUP及SUMMARY_DELETE不改变。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(purpose,business_run_id)；symbol与原运行一致；当前应用必须属于同scope；Backtest固定配置不造应用快照。 |
| 关系与必要索引 | 按精确scope主键；必要(symbol,purpose,business_run_id)查询索引；pending_round为实际恢复引用，不建普通轮全量表。 |
| 创建、更新及清理 | 实际初始化建立；控制/应用/正式轮与必要状态/原回执同事务推进。仅写真实必要变化（含完成位置/证据/修订），可信进度及原子集合仍同事务；未知保原未决，不被后轮覆盖，pending_round为空、最大轮号或旧线程结束均不证明无未知；冷启动按ST-51核原键/实际可能范围及封闭。REAL CREATE/START、END_ENTRY/END_FINALIZE及独立DETAIL_CLEANUP按原T外层同库参与；实际终止/不可复活及全部旧路径证据保留，清理不重建旧runtime。SUMMARY_DELETE不附带S写；灾后只读/早序核证不改本行。模拟P04独立，不改变其他运行。 |

[控制](modules/strategy/CONTROL.md#functions) · [正式轮](modules/strategy/EVALUATION.md#evaluation-api-contract) · [验收](04-DEVELOPMENT.md#verify-strategy-control) · [验收](04-DEVELOPMENT.md#verify-strategy-round)


<a id="table-strategy-calc-state"></a>

#### strategy_calc_state — 必要连续计算状态

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | VARCHAR | NOT NULL；运行用途 | REAL / BACKTEST / SHADOW |
| business_run_id | UUID（内部稳定ID候选） | NOT NULL | 原运行身份 |
| symbol | VARCHAR | NOT NULL；不可变 | 准确规范交易对，与原 scope 一致 |
| state_id | UUID（内部稳定ID候选） | 候选PK | 稳定实际状态引用（也可复合键） |
| component_id | VARCHAR | NOT NULL | 实际指标身份 |
| algorithm_version | VARCHAR | NOT NULL | 算法语义版本 |
| state_format | VARCHAR | NOT NULL | 存储格式，独立算法版本 |
| parameter_identity | JSONB（无损实际依据/可靠引用） | NOT NULL | 实际完整参数及可核内容；哈希不能单独证明 |
| input_sequence | JSONB（无损实际依据/可靠引用） | NOT NULL | 字段/序列及真实内容身份 |
| allowed_from | BIGINT（UTC微秒） | NOT NULL | 合法历史起点 |
| calculation_epoch | UUID（内部稳定ID候选） | NOT NULL | 合法计算代次 |
| completed_position | BIGINT（UTC微秒） | 仅尚无任何有证完成样本进度时可空 | 准确已处理完成位置；未形成指标种子仍可已有完成样本进度 |
| input_revision | TEXT | 按实际前态必有 | 已完成值实际内容修订 |
| seed_state | JSONB（无损实际依据/可靠引用） | 未种子/需要接续时必有 | 样本、精确种子及前态 |
| completed_state | JSONB（无损实际依据/可靠引用） | 有可信完成态时必有 | 实际SMA/EMA必要状态、精确投影及最近可信前态 |
| evidence_ref | JSONB（无损实际依据/可靠引用） | 按状态必有 | 实际来源/前态/版本等必要依据 |
| revision | BIGINT（本地修订） | NOT NULL | 状态当前修订，拒迟到计算 |

**P04模拟用途/关系及安全保留补充：** 原scope、固定配置/应用及连续状态、completed_position；BT严格原起点无预热，SH原F连续状态。整体删除：删除已封目标专属连续状态，无逐普通轮副本。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | 同scope/symbol/component/algorithmVersion/完整参数/input sequence/字段/allowedFrom/calculationEpoch 唯一可信状态；实际内容相等须可证。 |
| 关系与必要索引 | (purpose,business_run_id,component_id,algorithm_version)及实际状态键；不为每指标专表。临时同轮复用另核位置/内容/可知截止/前态，不持久化普通形成缓存。 |
| 创建、更新及清理 | 仅可靠轮提交更新必要完成态/seed；重复完成不推进；缺口不重新种子；合法新epoch/兼容重建按原依据；无依赖旧状态随运行安全清理。 |

[指标算法](modules/strategy/BUY.md#component-api) · [组件接口](modules/strategy/CONFIG.md#strategy-config) · [验收](04-DEVELOPMENT.md#verify-strategy-signals)


<a id="table-strategy-share-state"></a>

#### strategy_share_state — 当前卖出绑定、追踪及止损

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | VARCHAR | NOT NULL；运行用途 | REAL / BACKTEST / SHADOW |
| business_run_id | UUID（内部稳定ID候选） | NOT NULL | 原运行身份 |
| symbol | VARCHAR | NOT NULL；不可变 | 准确规范交易对，与原 scope 一致 |
| share_id | UUID（内部稳定ID候选） | NOT NULL | Portfolio实际份额引用 |
| sell_snapshot_id | UUID（内部稳定ID候选） | REAL/SHADOW按真实绑定必有；BT空 | 唯一当前卖出绑定，原买入依据另由原owner保持 |
| binding_revision | BIGINT（本地修订） | 适用绑定必有 | 真实绑定修订 |
| initial_binding_ref | JSONB（真实原键及可靠事件引用） | 已可靠初绑必有；历史未证为空，不代表未成 | (scope,shareId,creationAllocationRef)、原P创建回执/固定买入依据、S初绑原效果及实际边界；不随改绑/后继epoch改变 |
| management_history_head | JSONB（无损实际历史覆盖及引用） | 有证管理历史时必有；旧缺证不默认完整 | 真实初始及后继绑定/epoch首建与结束等实际管理头、连续性/业务先后及适用证据；曾建立事实不由现行空epoch清除 |
| tracking_epoch | UUID（内部稳定ID候选） | TRAILING时条件必有 | 实际追踪阶段，FIXED不造 |
| activated | BOOLEAN | TRAILING真实可信阶段时必有；未激活false，缺证不填false | 实际激活，NEW_STAGE未激活无H，FIXED不造epoch/H |
| peak_h | JSONB（ExactRatio及适用投影） | 激活且可信时必有；其他条件可空 | USDT峰值、原exact与投影 |
| peak_basis | JSONB（无损实际依据/可靠引用） | 可信H时必有 | 原经济basis、定义及依赖 |
| peak_observation_ref | JSONB（无损实际依据/可靠引用） | 可信H时必有 | 实际峰值观察/投影证据 |
| activation_basis | JSONB（无损实际依据/可靠引用） | 已激活必有 | 原实际激活事实 |
| freeze_reasons | JSONB（无损实际依据/可靠引用） | 按实际原因；无原因空集合 | 原占用、人工锁等独立冻结，不空值清责任 |
| stage_basis | JSONB（无损实际依据/可靠引用；候选复用原basis载荷/关键事件） | TRAILING可信阶段（含未激活）必有 | 原真实阶段经济定义及实际生效边界、原变化/闭包/旧前态与必要可靠回执引用；原peak_basis保实际峰值依据，不以旧H为新阶段。 |
| stop_plan_id | UUID（内部稳定ID候选） | 有效/实际已建计划有；关闭或未建空 | 预定S计划身份 |
| stop_plan_revision | BIGINT（本地修订） | 有计划时必有 | 真实计划修订 |
| stop_price_s | NUMERIC | 有有效计划时 0<S<W | 预定固定合法价格（0<S<W） |
| effective_loss_l | JSONB（ExactRatio及适用投影） | 有计划时必有 | 有效预计净亏损阈值 |
| stop_basis | JSONB（无损实际依据/可靠引用） | 有计划时必有 | 完整B/C/Q/q/W、L/S、费用、规则、快照及必要修订 |
| trigger_id | UUID（内部稳定ID候选） | 实际有效/必要未清触发时有 | 触发不是Candidate、订单或预占 |
| trigger_round_ref | JSONB（无损实际依据/可靠引用） | 有触发时必有 | 实际正式轮/行情与可知依据；无整轮时仍保必要真实内容 |
| trigger_basis | JSONB（无损实际依据/可靠引用） | 有触发时必有 | 适用计划、授权、失效/原请求关系 |
| revision | BIGINT（本地修订） | NOT NULL | 当前可信修订 |
| state_reason | JSONB（无损实际依据/可靠引用） | 可空；受限/不兼容有实际原因 | 状态限制及原实质变化 |

**P04模拟用途/关系及安全保留补充：** 原scope+share实际绑定/状态/H/固定S/触发，BT用固定配置而非snapshot。整体删除：仅旧目标份额真实专属状态，未核责任阻删；不改变原H01/H02/J04。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(scope,share_id)；同symbol、一个当前卖出绑定；实际买入快照不可改；同原scope/share/oldEpoch、真实变化/闭包及原前态/目标basis和原轮/操作防重复；新阶段不改变share/logicalBuy/归并资格。 |
| 关系与必要索引 | (scope,sell_snapshot_id) 查看实际绑定；(scope,share_id)原事务锁核；计划/触发按实际身份引用，必要关键历史见 key_event。Portfolio/Trading原份额/占用/订单不复制。 |
| 创建、更新及清理 | 份额合法产生/归并时按原买入依据建立，晚到独立新份额不继承H；改绑及正式轮原子更新；冻结/阶段效果/失效保必要证据；新阶段不需要a/b或历史转换字段，旧实际历史若确有且仍需引用则安全承接真实原值，不授权实际DDL删除，不保存普通H全轨迹。REAL结束安全清理、模拟留存分别处理。 |

**P06-F01可靠历史及初绑补充：** 初绑键与P实际创建身份一一对应，S原稳定键排他、同库短事务固定initial_binding_ref、适用epoch/真实basis及management_history_head、原关键事件。FIXED不造epoch；TRAILING未激活无H；原事件原逻辑键按(scope,shareId,creationAllocationRef)唯一，已有结果优先查回，异内容拒，后续改绑不覆盖原结果；不能仅以PK冲突/空行证明初绑已成或未成。绑定/epoch实际实变与原历史头/关键事件同事务；仅保必要历史、覆盖及最早真实建立边界，不写全H轨迹。没有完整适用证据不推出从未追踪；终结、安全清理及原必要迟到分配依赖保留。真实同scope/原配置/原业务先后见[ST-19](modules/strategy/CONTROL.md#share-management-evidence)及[ST-13](modules/strategy/APPLICATION.md#initial-share-binding)。原创建/初绑未证的老数据不可按当前快照自动回填。

[改绑](modules/strategy/APPLICATION.md#functions) · [H](modules/strategy/TAKE-PROFIT.md#st-39) · [止损](modules/strategy/STOP-LOSS.md#st-42) · [验收](04-DEVELOPMENT.md#verify-strategy-profit) · [验收](04-DEVELOPMENT.md#verify-strategy-stop)


<a id="table-strategy-key-round"></a>

#### strategy_key_round — 产生候选的完整关键轮

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | VARCHAR | NOT NULL；运行用途 | REAL / BACKTEST / SHADOW |
| business_run_id | UUID（内部稳定ID候选） | NOT NULL | 原运行身份 |
| symbol | VARCHAR | NOT NULL；不可变 | 准确规范交易对，与原 scope 一致 |
| round_id | UUID（内部稳定ID候选） | PK | 实际可靠正式轮身份 |
| schedule_revision | BIGINT（本地修订） | NOT NULL | 原计划修订 |
| scheduled_at | BIGINT（UTC微秒） | NOT NULL | 原计划评估点 |
| evaluation_at | BIGINT（UTC微秒） | NOT NULL | 原实际业务评估时刻 |
| known_through | BIGINT（UTC微秒） | NOT NULL | 实际可知截止 |
| input_epoch_seq | JSONB（无损实际依据/可靠引用） | LIVE按实际证据；历史不伪造 | 发布高水位与合法固定依据 |
| control_generation | BIGINT（本地修订） | 按用途必有 | 适用控制/执行代次，原完整依据关联 |
| subjects | JSONB | NOT NULL；准确完整集合 | BUY_SLOT及所有应评估EXIT，不缺多重 |
| fixed_input | JSONB（无损实际依据/可靠引用） | NOT NULL | 实际固定行情、配置、经济/执行、轮初资本及版本 |
| decisions | JSONB（无损实际依据/可靠引用） | NOT NULL | 各对象完整真实指标、信号、机会、出口及共同保护 |
| state_basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 原前态、实际计算和必要可靠提交/修订 |

P04原fixed_input/state_basis承载对应真实祖先/固定位置、实际SH原F及原前序；不可由随机ID或当前值替代。

**P04模拟用途/关系及安全保留补充：** 原完整产生Candidate轮、实际固定输入/原时钟及原依据；必要BT祖先/SH真实F引用须可读。整体删除：专属关键轮可随整体删除，实际仍必要真实引用保原证据或阻删，不补普通轮。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | round_id；UNIQUE(scope,schedule_revision,scheduled_at)（原轮逻辑键）；实际只在产生Candidate时保存完整轮。 |
| 关系与必要索引 | (scope,evaluation_at,round_id)实际业务时间历史分页；保原计划键及实际必要scheduled_at索引，准确候选关联；不以查询不到普通轮记录证明失败。 |
| 创建、更新及清理 | 完整实际依据与Candidate、必要状态/进度同事务；即使Candidate失效/未成订单也保留；普通轮不建完整/最新副本。按实际所属运行留存及未决保护清理。 |

[正式提交](modules/strategy/EVALUATION.md#evaluation-api-contract) · [关键留存](modules/strategy/HISTORY.md#retention-contract) · [验收](04-DEVELOPMENT.md#verify-strategy-round)


<a id="table-strategy-candidate"></a>

#### strategy_candidate — 正式交易建议

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | VARCHAR | NOT NULL；运行用途 | REAL / BACKTEST / SHADOW |
| business_run_id | UUID（内部稳定ID候选） | NOT NULL | 原运行身份 |
| symbol | VARCHAR | NOT NULL；不可变 | 准确规范交易对，与原 scope 一致 |
| candidate_id | UUID（内部稳定ID候选） | PK或与scope复合唯一 | 原候选身份 |
| round_id | UUID（内部稳定ID候选） | NOT NULL；同scope | 可靠完整关键轮 |
| subject | TEXT/结构化键 | NOT NULL | BUY_SLOT或准确EXIT份额 |
| kind | VARCHAR | NOT NULL | BUY/FIXED/TRAILING/STOP_LOSS |
| snapshot_or_fixed_ref | JSONB（无损实际依据/可靠引用） | NOT NULL | 真实使用的应用快照或回测固定配置 |
| basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 实际量/价参考、经济/目标/止损计划/触发及必要修订；接管依据非订单 |
| expiry | JSONB（无损实际依据/可靠引用） | NOT NULL | REAL/SH下一计划点前及实际代次，BT历史位置 |
| control_revision | JSONB（无损实际依据/可靠引用） | NOT NULL | 原控制/应用/执行及实际依赖 |

P04 BT原subject/basis保存准确原稳定业务祖先、固定历史位置及原必要前序，不另建祖先映射表；原S/P/T业务根不因排序改变。

**P04模拟用途/关系及安全保留补充：** 原scope、RoundKey、真实固定配置/SH应用、稳定业务祖先及实际控制/epoch/前序引用；BT原历史顺序。整体删除：目标专属候选，关联T真实接纳及原操作核清后按安全集合删；旧Candidate不可重新发布/接纳。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | UNIQUE(scope,candidate_id)；UNIQUE(round_id,subject)保证一BUY_SLOT/每EXIT互斥；Trading按原键唯一接纳，不由Strategy复制订单消费状态。 |
| 关系与必要索引 | (scope,round_id)及(scope,实际候选身份)；历史/有效期查询按实际需要索引，资格由原事实/控制复核而非索引结果。 |
| 创建、更新及清理 | 仅可靠轮产生；不可变原依据；到期/失效不复活，不删除尚需实际依据；未成订单也保原关键轮，安全清理遵原合同。 |

[候选公开接口](modules/strategy/EVALUATION.md#evaluation-api-contract) · [验收](04-DEVELOPMENT.md#verify-strategy-round)


<a id="table-strategy-key-event"></a>

#### strategy_key_event — 关键业务行为及依据

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | VARCHAR | NOT NULL；运行用途 | REAL / BACKTEST / SHADOW |
| business_run_id | UUID（内部稳定ID候选） | NOT NULL | 原运行身份 |
| symbol | VARCHAR | NOT NULL；不可变 | 准确规范交易对，与原 scope 一致 |
| event_id | UUID（内部稳定ID候选） | PK；实际稳定身份 | 必要关键事件 |
| subject | TEXT/结构化键 | 按实际对象必有 | 运行、份额、计划、原控制或应用 |
| kind | VARCHAR | NOT NULL | 激活/冻结/阶段建立或结束、计划/触发、控制/恢复、重要限制变化等 |
| business_at | BIGINT（UTC微秒） | 按实际事件必有 | 真实业务/可靠确认时点 |
| round_ref | JSONB（无损实际依据/可靠引用） | 可空 | 有实际相关轮时引用；普通轮未保整轮仍保存自身必要依据 |
| operation_ref | JSONB（无损实际依据/可靠引用） | 可空 | 实际相关原操作 |
| basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 真实状态变化、实际依据、修订和必要关联；J04旧新epoch/basis/生效边界、实际变化/闭包及前态、原回执、必要旧H证据；S实际终止/栅栏及原操作必要依据 |

**P04模拟用途/关系及安全保留补充：** 原真实行为/实际时间/依据、原scope。整体删除：专属历史事件清，原必要原回执/共享值保留；打印不持久化。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | event_id；按实际原逻辑键/状态转换/修订防重复，不以展示时间作键。 |
| 关系与必要索引 | (scope,business_at,event_id)分页；(scope,subject,kind)按需要；关联原round/operation不要求所有事件都有整轮。 |
| 创建、更新及清理 | 仅必要实际关键事实或实质限制变化；普通重复UNKNOWN/H推进不逐轮写；不能用打印缓存替代，安全留存按用途及责任。 |

P06-F01复用basis/原逻辑键及scope/subject/kind等现有字段：初绑关键事件保存原创建键、固定输入、可靠原效果及真实生效边界；实际后继绑定、epoch首建/结束事件保前后实际引用、业务先后及连续性，与S历史头同事务。原初绑键唯一约束及真实原事件可查；有证等价历史摘要可替代非必要明细，不能丢原结果、适用边界或必要迟到/清理证据。见[ST-19](modules/strategy/CONTROL.md#share-management-evidence)。

[留存及打印](modules/strategy/HISTORY.md#retention-contract) · [历史 API](modules/strategy/HISTORY.md#functions) · [验收](04-DEVELOPMENT.md#verify-strategy-history)


<a id="table-strategy-operation"></a>

#### strategy_operation — 原业务操作与可靠结果

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_id | UUID（内部稳定ID候选） | 稳定原键；不可复用 | 源/应用/控制等原命令 |
| target | JSONB（无损实际依据/可靠引用） | NOT NULL | 准确目标和动作 |
| symbol | VARCHAR | NOT NULL | 实际归属 |
| purpose | VARCHAR | 运行相关必有；源操作空 | scope组成 |
| business_run_id | UUID（内部稳定ID候选） | 运行相关必有；源操作空 | 原运行 |
| expected_revision | JSONB（无损实际依据/可靠引用） | 按操作必有 | 原确认及适用修订 |
| content_identity | JSONB（无损实际依据/可靠引用） | NOT NULL | 固定请求实际内容/身份及必要确认依据，同键异内容拒绝 |
| receipt | JSONB（无损实际依据/可靠引用） | 已可靠结果必有 | 原效果/无变化/明确结局、实际相关身份和修订；未知不伪造；S真实CREATE/START/END/清理分量与原T外层operation、P原资格/同一真实截止准确关联；ST-22仅混用原确认效果、A分量及保持原因同外层，不能另COMMIT或造第二解除/灾后回执 |

原实际BT/SH参与引用本owner外层操作，必须在原同库可靠事务形成，不套REAL T外层；真实本人回执及准确原内容保，已经合法删除的内部历史事实明确不可取，不认定未成。

**P04模拟用途/关系及安全保留补充：** 原原域operation_id及规范内容；S真实BT/SH初始化、gate、结束或整体删除分量引用实际BT/SH外层原operation（原REAL引用T不改），原结果同外层提交。整体删除：原可靠用户/参与操作、准确原规范内容/原效果及必要防重保，非必要历史展示副本清，不需要原snapshot/runtime全文存在才查可靠原回执。

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | 原业务操作身份唯一；同键同实际内容复用、异内容冲突；源操作不强造scope。 |
| 关系与必要索引 | operation_id唯一及适用(scope,target)核查；源策略删除不级联原必要回执。可复用既有轻量原操作组织，不另建全局协调服务。 |
| 创建、更新及清理 | 业务效果/必要回执同事务；结果未知按共同核查原键；仅在符合原留存及封闭要求后释放无必要历史，不为普通正式轮、普通打印/下载建立永久回执。 |

[源操作](modules/strategy/CONFIG.md#functions) · [应用](modules/strategy/APPLICATION.md#functions) · [控制](modules/strategy/CONTROL.md#functions) · [共同未知](02-SYSTEM.md#operation-recovery)
#### Strategy 局部逻辑 ER

```mermaid
erDiagram
    strategy_config o|--o{ strategy_snapshot : historical_source
    strategy_runtime ||--o{ strategy_snapshot : same_run
    strategy_runtime ||--o{ strategy_calc_state : trusted_state
    strategy_runtime ||--o{ strategy_share_state : share_strategy_state
    strategy_runtime ||--o{ strategy_key_round : key_rounds
    strategy_key_round ||--|{ strategy_candidate : produces
    strategy_runtime ||--o{ strategy_key_event : key_events
    strategy_snapshot o|--o{ strategy_share_state : current_sell_binding
    strategy_key_round o|--o{ strategy_key_event : actual_round
```

图为候选逻辑关系，不预设强制物理 FK。源删除后快照仍独立，Backtest 固定配置来自 backtest_run，原操作及 owner 实际证据引用未全部绘出；Strategy 运行头及份额状态的生命周期依实际运行和安全清理，不可因旧周期明细删而破坏公共、其他运行或仍需引用。完整原买入/订单及经济关系由 P03/P04 展开。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="p04-data-shapes"></a>
### P04 共用实际值类型与外部文件边界

#### 2.1 固定条件、精度和结果事实

| 实际值 / 原owner | 必须保存的真实内容及关系 |
| --- | --- |
| SimulationModelBasis（BT task / SH cycle原固定条件） | symbol/baseAsset/USDT，实际合法Spot LIMIT IOC/GTC、原filter字段和适用条件/范围（tick、step、量价/min/max名义额、动态合法参考要求）、买费基础资产单位ub/卖费USDT单位uu及各自真实来源/精度映射、本人rb/rs、规则实际响应/来源版本/核验时点/能力及固定假设、规则/模型/程序/适配/量化/排序版本、实际规则身份/修订及可读原值。不以LOT step或price tick代费单位，不自动默认费。M合法RuleWork临时结果在确认时真实固定；不建永久工作/规则缓存表，不以最新规则改旧任务。 |
| FixedConfig（BT run） | 原同symbol sourceId/name/revision，完整实际StrategyConfig/格式/算法版本、适用节点身份、确认时ST-17固定；无应用snapshotId。独立新策略不依赖原固定值。 |
| InitialSnapshot（SH） | 初始source实际ID/name/revision及S不可变snapshotId，固定原S全文/算法版本在strategy_snapshot；后续合法应用由S唯一权威，不重复存全文在cycle/P。 |
| ScheduleBasis | BT公共anchor=from；SH=实际可靠初始化createdAt（START不改），I正精确微秒，默认仅新合法省略15s，实际版本/计划修订，整数无溢出，真实业务时点与COMMIT/ACK分开。BT正式点A+nI<to；SH仅原网格合法未来点不补过去。 |
| 原业务序/祖先 | BT稳定相对序由原历史位置/round/实际原建单和逻辑祖先（原ordinal/真实业务子序）构成；S/T/P保存必要原祖先/关系，不能用随机run/UUID、接收墙钟、DB物理行序作业务排序。SH真实源事件/接收/核验(inputEpoch,acceptedSeq)/处理/F/控制实际序独立。 |
| P固定经济结果 | 唯一P实际原截面，采用[原capital头](#table-portfolio-capital)的同scope一次冻结字段及必要实际引用；BT固定本金收益口径、SH单位净值流中性；原M/Q/L、双成本、E/U/v/H_nav/DD/maxDD、真实估值/覆盖/实际原费用及交易统计、前序/未解。无值按FactPart/Reason。BT/SH只保存原结果引用及必要P原投影，不另建账本，不套REAL E04摘要。 |
| 最小原操作内容 | 原operation域/键、实际目标、规范原内容/授权、真实原可靠效果及必要分量、实际终态/不可复活、原删除确认及可靠结果。删除后仅保真正必要实际值及可核引用，不复制旧完整成绩/快照，原同键比较必须保准确原请求所需实际内容。 |

#### 2.2 数据集文件真实边界

受控数据根按服务器稳定datasetId、块身份和manifest文件身份，固定1s正文含原MK-13 CandleValue/MK-17实际证据：rootKey、openAt/endExclusive、contentThrough、真实完成/覆盖/质量、OHLC（无价真实零成交可缺价）、baseVolume/quoteVolume/takerBuyBase/takerBuyQuote、tradeCount、priceKind、fieldQuality/qualityRevision、原contentId/contentRevision、真实来源/单位/精度及实际可读原值/修订。固定历史标HISTORICAL_AVAILABLE_AT_CLOSE；不造真实LIVE接收/发布时点。不在普通Market 15m、逐秒DB表或任务复制正文。

真实文件执行资格与数据库短锁不同：同dataset实际文件执行互斥→原operation→dataset短门（等待文件互斥在DB外），原固定预期先可靠登记；写同文件系统暂存、实际校验/同步、不可覆盖发布及必要目录同步后短事务原块PERSISTED/进度。文件门持续至实际句柄/IO结束及原登记尝试，DB不跨文件/网络IO；真实旧路径必须封闭，epoch/interrupt不独立证明。已有同内容仅真实字节/身份/证据一致才复用；不覆盖不同内容，防路径逃逸/替换/符号链接。完整manifest实际文件先可靠保存，最终锁后新RC核完整块顺序/成员/每秒证据、原完成/覆盖和原获取结局，才READY/AVAILABLE及原结果同事务。READY不承诺所有策略/范围均可用。

原块文件已发布但DB未知先核原登记及旧实际路径；原预期与实际同内容文件有证才补原可靠登记，不能换源/改内容。失败保实际部分及原未知；BT-08准入须同一文件门及真实读/写封闭、无必要活动引用，先可靠DELETING及原完整计划，再有界真实文件清理/同步、原片进度，最终DELETED/原墓碑及回执。ENOENT或DB空行不单独证明文件清除。BT-27不调用BT-08、不删除文件/manifest/数据集原操作。所有正式关键依据必须能从实际独立可读原值或可靠必要引用取得；仍依赖正文者保活动引用，禁止提前删正文。

#### 2.3 Backtest可信检查点及Shadow首次F保护实际字段结构

- BT checkpoint_basis={scope,symbol,fixedBasisRef,originalInitKey,grantRevision,epoch,position,phase,originalRoundKey?,actualTargetRange,actualExpectedMemberRef,originalTObservation/Fill/fee/Delivery/ACKRefs,actualPApplicationReceipt/impact,actualSOutcome/CandidateSet,originalAcceptance/cancelRefs,actualCompletionOrUnresolvedEvidence}。位置/下一秒/下一点及revision为显式列；原未完stage及相关原键不被更大位置覆盖。S窄gate同BT原推进事务；原效果先于可信进度，已有原效果先读原回执、只续必要ACK。连续无实际任务的空秒仅逐实际合法位置核完整前序/无正式点、旧单、NAV、未清影响并保必要输入后有证有界压缩，不建逐秒空任务。
- SH S runtime pending_round/realtime_fence/closed_boundary/trusted_progress原结构增补见[原Strategy运行头](#table-strategy-runtime)；原可能首次固定窗口需持久定位实际原RoundKey/epoch/计划、实际诊断头、已证前序及真实可能影响范围。可靠登记可能窗口后才可捕获F；实际F为M合法首次freeze/截取在真实短发布保护内返回（不是计划点/诊断头/ACK），与原实际固定引用、真实前序/封闭/未解在S实际保护下可靠记录。捕获后登记失败/未知须保原可能范围及旧路径；确证无F且旧尝试已封才解除窗口，不能伪造F/补过往。实际F已发生不因正式轮失败回退，后续同轮不移动F。实际已成事实独立保全。M不持锁等待下游或DB，Shadow不取REAL门。S原未完字段仅保当前必要责任，不新增逐轮永久attempt或发布账。

<a id="backtest-data"></a>
### Backtest 详细数据
<a id="table-backtest-dataset"></a>

#### backtest_dataset — 独立固定历史数据集头

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| dataset_id | ID | PK；不可复用 | 服务器稳定身份，非scope |
| symbol | TEXT | 必；不可变 | 准确规范Spot交易对 |
| base_asset / quote_asset | TEXT / TEXT | 必；quote=USDT | 原资产单位 |
| save_operation_ref / acquisition_id | Ref / ID | 必；原登记唯一 | BT-03原保存与MK-17本次独立获取 |
| created_at | TimeUs | 必 | 可靠原登记业务时点 |
| name / description | TEXT / TEXT | 名称非空；说明可空 | 仅管理信息，无名称唯一性 |
| metadata_revision | Rev | 必 | 名称说明独立版本 |
| requested_from / requested_to | TimeUs / TimeUs | 必；整秒且from<to | 固定请求半开范围 |
| requested_fields / source_plan | Evidence / Evidence | 必；不可变 | 字段/真实来源政策、适配/格式及原有限获取条件/预算 |
| format_version / source_policy_revision | TEXT / Ref | 必 | 实际原schema/规范值、来源政策版本 |
| save_state | Enum | 必；SAVING/READY/FAILED | 原保存事实，READY/FAILED不因后来正文删除损坏改写 |
| body_state | Enum | 必；STAGING/AVAILABLE/PARTIAL/UNVERIFIED/DAMAGED/DELETING/DELETED | 当前正文真实知识，独立于保存事实 |
| body_revision / execution_epoch | Rev / ID | 必 | 正文实际成员、发布/清理状态；真实旧执行代次不作内容ID |
| source_progress | Evidence | 条件 | 原MK-17工作/覆盖、实际预算已耗、真实下一块/未完、原取得/释放知识 |
| next_block_no / completed_through | Integer / TimeUs | 条件；有证原前序才推进 | 真实可靠保存进度，不以max块号或最大秒证明完整 |
| coverage / field_quality / save_outcome | Evidence / Evidence / Evidence | 按原实际；READY必有完成覆盖 | 原完整零成交与缺行/冲突分别表达，可靠失败原因及实际部分 |
| content_identity | TEXT | READY必；未完成不伪造 | 固定实际全体内容身份，索引线索非单hash证据 |
| manifest_file_ref / manifest_evidence | Ref / Evidence | READY必；删除后保最小原身份及必要证据 | 服务器受控清单实际文件身份/真实固定成员、格式、来源、区间、校验及同步；不让裸路径授读取 |
| integrity_evidence / writer_closure_evidence | Evidence / Evidence | 按当前实际；允许缺证但不准入 | 实际可读/损坏及旧路径停止、原时点/代次、完整真实封闭 |
| reference_revision | Rev | 必 | 实际活动引用成员头，新增/解除/实际pin变动须受同一dataset门，非单计数 |
| delete_operation_ref | Ref | DELETING/DELETED必 | BT-08独立原正文删除，不是BT-27 |
| delete_plan / delete_progress | Evidence / Evidence | DELETING按实际必要 | 准确原清理成员/文件身份、已有可靠效果及仍未解范围；原操作可承载同一原值引用，不重复整份计划 |
| deleted_at / tombstone_evidence | TimeUs / Evidence | DELETED必 | 原保存事实、原内容/来源及实际可靠删除，保必要原回执/历史依据 |

**键、关系及索引：** PK(dataset_id)，UQ(acquisition_id)、原CREATE稳定operation关联；索引(symbol,created_at DESC,dataset_id)、(save_state,body_state,稳定扫描键)、实际content_identity候选查找（非等价性证明）。同owner block/ref 仅RESTRICT/明确顺序，task/run固定历史引用不因数据集正文删除断原身份；dataset不接受真实账户/路径客户端输入。name修改只更新metadata_revision。

**生命周期、实际原子集合及安全保留：** BT-03头+原获取登记+原回执；BT-04真实文件预期/实际发布/可靠登记先后见[共同数据文件边界](#p04-data-shapes)。READY只在真实全体清单及原获取可靠完成后同事务发布。BT-05仅管理修订；BT-06真实引用门；BT-08文件互斥在DB外→原operation→dataset；可靠先DELETING后有界原正文清理，最终DELETED及原墓碑/回执同事务。保原独立数据集，不受BT-27目标清理；普通历史引用不永久阻正文删除。

**功能及验收：** BT-01～09，BT-12/16/18/20/21，BT-26/27，原BT-A01～04、V-17。全部NOT_EXECUTED。


<a id="table-backtest-dataset-block"></a>

#### backtest_dataset_block — 实际固定块及清单登记

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| dataset_id / block_no | ID / Integer | 复合PK；block_no稳定非负 | 同原数据集固定成员序 |
| symbol / acquisition_id | TEXT / ID | 必；准确核父头 | 不能换来源/任务复用 |
| fixed_content_id / content_revision | TEXT / Ref | 真实预期登记必 | 实际MK-17原固定内容及修订 |
| from_us / to_us | TimeUs / TimeUs | 必；整秒半开且位于请求范围 | 实际固定块范围 |
| record_count / byte_length | Integer / Integer | 有证预期/发布必；无损非负 | 真实位置数量及规范字节长度；不是完整证明 |
| format_version / checksum | TEXT / TEXT | 原预期必 | 实际规范编码版本和真实校验；checksum不代实际内容 |
| relative_file_id / staging_file_ref | TEXT / Ref | 服务器受控稳定身份；后者按实际 | 原预期与同文件系统暂存，不接受裸路径；不覆盖不同内容 |
| source_basis / completion_coverage / quality_evidence | Evidence / Evidence / Evidence | 原预期及实际登记必 | 实际原来源/字段/每秒完成覆盖及质量、必要可读原值引用 |
| block_knowledge | Enum | 必；EXPECTED/PERSISTED；实际异常另证据 | 固定预期与可靠文件登记分离 |
| publication_evidence | Evidence | PERSISTED必 | 真实文件字节、校验、同步及目录发布、实际原身份/代次证明 |
| cleanup_evidence | Evidence | BT-08时条件 | 原成员实际清理及可靠缺失/未知，不以ENOENT独立认定 |
| block_revision | Rev | 必 | 实际可靠登记/清理知识修订 |

**键、关系及索引：** PK(dataset_id,block_no)，实际relative_file_id在受控根内唯一；索引(dataset_id,from_us,to_us,block_no)、原fixed_content_id及实际未完/待清范围。同dataset同实际区间合法固定块不重叠，完整范围/次序实际逐成员核证；不得以固定块粒度推定完整。

**生命周期、实际原子集合及安全保留：** 写文件前固定真实预期，文件可靠发布后登记PERSISTED及可信进度；原异内容拒绝，已发布未登记须真实原预期和全字节证据。READY后不再改内容。BT-08实际清除块正文及不再需要的登记细节，仅保必要manifest身份/原清理证据；必要共享依据仍保。BT-27不操作本表或文件。

**功能及验收：** BT-04/06/08，V-17，F03-N01～06。全部NOT_EXECUTED。


<a id="table-backtest-dataset-reference"></a>

#### backtest_dataset_reference — 原活动数据引用及必要实际读者责任

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| dataset_id / content_identity | ID / TEXT | 必 | 真实原固定dataset及内容身份 |
| consumer_kind / consumer_key | Enum / TEXT | 必；原规范身份 | RUN_QUEUE_OR_EXECUTION / REQUIRED_EVIDENCE / READER_PIN（仅需要持久化时），按实际原run或真实读者/证据原键，不造任意计数 |
| symbol | TEXT | 必 | 核父与消费者原symbol |
| consumer_run_id / consumer_task_id | ID / ID | 原子运行适用必 | 准确原BT子scope及父task，非公共任务钱包 |
| owner_ref / required_range / required_fields | Ref / Range / Evidence | 必 | 真实实际原责任及固定所需范围/字段 |
| acquire_ref / acquired_at | Ref / TimeUs | 必 | 同原登记/合法读者准入及实际效果 |
| reference_state | Enum | 必；ACTIVE/RELEASED | 有证实际解除才RELEASED；未知附原责任/封闭证据仍阻删 |
| read_execution_ref | Ref | READER_PIN按实际必 | 真实读者安装/代次/句柄范围，不能靠心跳证明结束 |
| release_ref / release_evidence | Ref / Evidence | RELEASED必 | 真实原解除及读者/旧路径封闭 |
| reference_revision | Rev | 必 | 实际该成员版本 |

**键、关系及索引：** PK(dataset_id,content_identity,consumer_kind,consumer_key)，索引(dataset_id,reference_state,consumer_key)、(consumer_run_id,reference_state)、实际required evidence原关系；无跨owner级联。内存读pin仅在真实单安装、实际读者全集及停止/进程封闭可证明时复用本dataset受控登记；否则以该表真实持久责任承载，非通用引用平台。

**生命周期、实际原子集合及安全保留：** BT-12全部子项排队引用同task确认；实际读取先经BT-06同一dataset准入门，已在途实际句柄关闭才解除。BT-20/21仅释放本run不再需要的准确活动引用，独立读者及真正必要证据不动；可靠历史来源关系不等ACTIVE。删除先封则拒新增，引用先成阻BT-08。BT-27仅可清已经核无必要的本目标引用/已解除成员；有真实未解/必要正文依赖则整个任务拒删，禁止释放其他run/读者。无需为每秒写引用。

**功能及验收：** BT-06～08/12/16/18～21/26/27。全部NOT_EXECUTED。


<a id="table-backtest-operation"></a>

#### backtest_operation — 原数据集/任务操作及必要接续结果

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_record_id | ID | PK；不可复用 | 原操作稳定定位 |
| operation_domain / operation_id | TEXT / TEXT | 必；原域+键唯一 | DATASET或TASK原用户操作域，不以kind/目标换键 |
| operation_kind | Enum | 必 | DATASET: CREATE_DATASET/UPDATE_DATASET_METADATA/DELETE_DATASET_BODY；TASK: CREATE_TASK/CANCEL_TASK/CANCEL_RUN/ABNORMAL_END/DELETE_TASK |
| symbol | TEXT | 必 | 原准确归属 |
| dataset_id / task_id / run_id | ID / ID / ID | 按原域/实际目标条件；CREATE未证目标可空 | DATASET不造task/run；CANCEL_RUN/ABNORMAL_END准确run；DELETE_TASK不得选run |
| original_command / expected_basis / confirmation | Evidence / Evidence / Evidence | 原规范实际内容必；其余按原动作 | 实际原目标、同键内容比较/修订、本人确认，不仅hash |
| effect_knowledge / original_receipt | Evidence / Evidence | 可靠原结果必有实际值或引用 | 原登记/取消意图/完整终态/失败/未知、原实际效果及必要分量；原历史与当前正文独立 |
| prepared_target_ref | Ref | 实际需稳定拟目标时条件 | 原拟dataset/task/run稳定身份，不表示可靠已成 |
| delete_scope / delete_preserve_basis | Range / Evidence | DELETE_DATASET_BODY/DELETE_TASK按实际必要 | 真实完整确认范围、原真实成员/所有子项、实际可删保留类别及依赖、可靠封闭；大集合引用原关系/成员，不塞无界JSON |
| delete_phase / delete_progress | Enum / Evidence | 删除原操作处理中必 | SEAL/ERASE/FINAL_CHECK或原BT-08文件阶段；实际前序、分组/下一稳定键、原完成覆盖、最后可靠slice键/真实效果/剩余/未知；无逐行任务 |
| closure_evidence / participant_refs | Evidence / Parts | 实际责任条件 | 原旧路径/实际同库P/S/T原分量，或BT-08真实文件证据；保原未知 |
| effect_at / completed_at | TimeUs / TimeUs | 真实可靠时条件 | 登记与实际完整完成时点独立 |
| revision | Rev | 必 | 原操作知识修订 |

**键、关系及索引：** PK(operation_record_id)，UQ(operation_domain,operation_id)；索引(symbol,operation_domain,operation_id)、dataset_id、task_id及run_id、实际未完原操作稳定扫描。原规范内容及目标为核对条件，不按新kind绕键；内部init/终结原键及可靠效果随run/slot及原P/S/T回执保存，不为每秒/片建额外用户operation。

**生命周期、实际原子集合及安全保留：** 原效果及对应可靠集合同事务；BT-09/15只读，不随对象删除/源改覆盖原效果。CREATE登记APPLIED不代表保存/运行完成；取消/删除原可靠意图PENDING与最终效果分开。必要接续保持同原operation，可靠片清除/原证据及可信进度同事务，未知新RC核实际原键。最终最小保留原规范命令、真实效果/终态/必要防重及删除回执；非必要原显示副本实际清，原回执内仍必需实际值不以hash替。

**功能及验收：** BT-03/05/08/09/12/15/19/21/27。全部NOT_EXECUTED。


<a id="table-backtest-task"></a>

#### backtest_task — 固定公共条件及完整任务

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| task_id | ID | PK；不可复用 | 单symbol原任务，不是run或资金池 |
| symbol / base_asset / quote_asset | TEXT / TEXT / TEXT | 必；固定；quote=USDT | 原准确用途 |
| create_operation_ref / queue_order | Ref / Integer | 必；各自唯一 | 可靠登记原操作及单历史队列序 |
| created_at | TimeUs | 必 | 可靠登记业务时点 |
| dataset_id / content_identity / manifest_ref | ID / TEXT / Ref | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；固定 | 原准确历史输入身份、清单实际证据引用 |
| dataset_body_revision_at_fix / input_basis | Rev / Evidence | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空 | 原实际内容头、合法覆盖/字段/质量/来源及确认，不以今日可用性代历史 |
| from_us / to_us | TimeUs / TimeUs | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；整秒from<to | 固定半开历史范围，无前置预热 |
| initial_usdt / initial_budget | Decimal / Decimal | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；均>0 | 每子项独立X/B，不要求X≥B×target |
| target_capacity | Integer | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；≥1 | 原固定目标容量 |
| drawdown_limit / buy_fee_rate / sell_fee_rate | Ratio / Ratio / Ratio | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；0<d≤1、0≤r≤5/100 | 本人百分数精确转比例；0费明示，不补默认 |
| model_basis / model_identity | Evidence / TEXT | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；不可变 | 完整固定模型/规则/费单位/程序/来源证据，见[共同固定条件](#p04-data-shapes) |
| schedule_anchor / schedule_interval / schedule_revision | TimeUs / Integer / Rev | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；anchor=from，I>0 | 固定计划、默认仅新任务省略15s；无运行中改 |
| config_format_context / confirmation_basis | Evidence / Evidence | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空 | 实际公共版本、原确认及固定条件身份 |
| child_membership_revision / task_revision | Rev / Rev | 必 | 真实全部子项稳定成员及实际任务影响头 |
| cancel_operation_ref / cancel_effect | Ref / Evidence | 原整批取消存在时 | 准确原意图/禁止领取边界/真实全部原目标结果，不造第二取消 |
| finished_at / terminal_evidence | TimeUs / Evidence | 全部子项可靠终结后必 | 由实际原子项终态及必要封闭得出，非另一运行权威；在全部可靠终结成立时保存实际业务完成时点，不以最大墙钟时间推实际提交先后 |
| history_state / delete_operation_ref | Enum / Ref | 必；RETAINED/DELETING/DELETED；后两者原delete必 | 独立历史可用性，不改真实业务终态 |
| deleted_at / history_tombstone | TimeUs / Evidence | DELETED必 | 最小原task/原成员身份、可靠终态、不可复活及必要原保留证据 |

**键、关系及索引：** PK(task_id)，UQ(create_operation_ref实际规范键)、UQ(queue_order)；索引(symbol,history_state,queue_order DESC,task_id)、原取消/未终结任务、dataset_id仅实际历史查询；单槽短资源可靠分配稳定队列序，不以墙钟或MAX+1无保护分配，序耗尽明确限制。子项FK同owner RESTRICT，任务完整终态墓碑不删除子项身份。

**生命周期、实际原子集合及安全保留：** BT-12可靠登记固定公共条件、所有run及自有引用和原回执同事务；不建经济或slot。任务显示状态由实际子项/原取消知识派生，finished_at非另一推进权威。正常固定条件不UPDATE。BT-27完整目标可靠封闭后才清专属公共条件及无必要历史正文；DELETING期间不返回半份结果，DELETED时上述正文列可空、原不可复用身份、原登记序/实际原操作必要值、终态与删除墓碑保留；不得复用序或taskId。无独立历史任务分组/草稿/优化平台。

**功能及验收：** BT-10～15/16/19～27，原BT-B/C/D/E、V-12/13/14/17。全部NOT_EXECUTED。


<a id="table-backtest-run"></a>

#### backtest_run — 独立子运行、原可信位置及固定终态

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id / task_id | ID / ID | PK(run)；task必 | 准确BACKTEST scope及原父task |
| ordinal / symbol | Integer / TEXT | 必；ordinal为原确认稳定次序，symbol固定 | 原实际选择顺序，非随机ID业务序 |
| source_strategy_id / source_name / source_revision | ID / TEXT / Ref | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；固定 | 实际选源历史身份，不FK级联当前源 |
| fixed_config / config_format / algorithm_versions | Evidence / TEXT / Evidence | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；不可变 | 原实际完整配置及版本，非应用snapshot |
| fixed_basis_identity / comparison_index_key | TEXT / TEXT | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；后者为候选筛选 | 实际固定条件身份/规范等价条件索引；命中仍核全文 |
| phase | Enum | 必；QUEUED/ACTIVE/CLOSING/TERMINAL | 实际子运行阶段，不混WAITING_CHECK知识 |
| init_key / init_knowledge / init_receipt | TEXT / Evidence / Evidence | key稳定唯一；实际知识必；回执按原可靠效果 | 已证未初始化与未知/已成区别，P初始根及S原runtime关联 |
| execution_epoch / slot_grant_revision | ID / Rev | 实际领取后条件 | 当前真实资格关联；不独立授slot |
| input_reference_ref | Ref | 未可靠释放的实际引用必 | BT-06原准确自有数据集/content/consumer |
| completed_through / next_second_end / next_round_at | TimeUs / TimeUs / TimeUs | 实际checkpoint按适用条件 | 已证前序、下一真实目标及计划点；无下一点可空并有证 |
| current_position / position_phase | TimeUs / Enum | 已准入原位置条件；OBSERVE/ECON/ROUND/POST/CHECKPOINT/CLOSING | 真实未完成位置及阶段，非墙钟 |
| checkpoint_basis / checkpoint_revision | Evidence / Rev | 领取后条件 | 真实原slot/epoch、固定依据、实际T/P/S完整前序/未完键及覆盖；[真实检查点及F结构](#p04-data-shapes) |
| cancel_intent_ref / closing_basis | Ref / Evidence | 实际取消/关闭条件 | 原整批/单项取消意图、真实截止及必要合法旧责任 |
| execution_knowledge | Evidence | 必 | 真实未解及WAITING_CHECK、原阶段限制，不假成功 |
| terminal_kind / terminal_reason | Enum / Evidence | TERMINAL必；COMPLETED/CANCELLED/FAILED | 真实终态及NORMAL/取消/技术失败/DAMAGED_ABNORMAL_TERMINATION等原原因 |
| cutoff_at / terminal_at | TimeUs / TimeUs | 实际可靠适用；TERMINAL必terminal_at | 历史停止推进截止与可靠终结时点独立；未初始化无虚假业务截止 |
| terminal_operation_ref / closure_evidence | Ref / Evidence | TERMINAL必 | 原唯一终结身份、实际旧路径封闭/释放、异常四条件及影响 |
| final_result_id / final_owner_refs | ID / Evidence | 实际固定结果条件 | 一次固定P/T/S真实截面/执行及策略封闭；未初始化真实NOT_INITIALIZED，不造P值 |
| result_coverage / unresolved_effects | Evidence / Parts | 实际终态必 | FINALISED/不完整、缺估值/真实未知分量及完成范围 |
| comparison_knowledge / comparison_revision | Evidence / Rev | 有可比较结果条件 | 实际等价/检查/冲突限制独立固定成绩 |
| comparison_return / comparison_max_drawdown | Ratio / Ratio | 原P可信值实际存在时 | 只读P可靠原值的必要索引/排序投影，保原精确值/原修订 |
| comparison_basis_ref | Ref | 有投影必 | 唯一原P固定结果及真实覆盖/修订 |
| run_revision | Rev | 必 | 实际子项/成员/执行保护修订 |
| history_state / delete_operation_ref | Enum / Ref | RETAINED/DELETING/DELETED；后两者必有delete | 仅原整体task删除改变，不是子项独立删除 |
| deleted_at / history_tombstone | TimeUs / Evidence | DELETED必 | 稳定原run/ordinal/task/symbol、可靠init及终态、必要原操作/永久封闭及原删除回执 |

**键、关系及索引：** PK(business_run_id)，UQ(task_id,ordinal)、UQ(init_key)，原final_result_id若存在唯一；索引(task_id,ordinal)、(phase,task_id,ordinal)供与task.queue_order有界队列选择、(symbol,comparison_index_key,history_state,business_run_id)、(task_id,实际可比分类,ordinal)；原收益率/DD按精确Ratio比较，不能用num/den字典序或显示decimal排序。若无可证精确索引，用有界流式精确比较/按cursor取top-K，完整候选扫描可证后才返回正确页，资源不足真实限，不返假排名。

**生命周期、实际原子集合及安全保留：** BT-12固定源全文及引用；BT-16原slot/初始化/P/S实际效果；BT-17/18实际checkpoint落后可核，不能领先；BT-20/21真实终结一次固定原result/ref、真实可能影响及封闭/自有释放同事务；真实最后子项可靠终结时同一事务更新task.finished_at/terminal_evidence/task_revision及适用整批取消最终回执，不以显示聚合或异步写提前/推迟原结果。普通结果/配置不改写，比较知识独立可依法核查。DELETED仅BT-27完整task原事务：清原配置、结果、checkpoint/比较投影和无必要正文；保最小原身份/真实终态及旧路径/必要原回执（包括真实init知识），不造P/S/T原头。终态不可复活，必要冲突成员不得删除。

**功能及验收：** BT-12～27，原TR-17/ST-46～51/PF-17/19及原V/X。全部NOT_EXECUTED。


<a id="table-backtest-history-slot"></a>

#### backtest_history_slot — 全程序单历史槽及稳定登记资源

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| slot_key | TEXT | PK；固定单例 | 本安装全程序历史槽，不是worker |
| owner_run_id / owner_task_id / symbol | ID / ID / TEXT | 同组条件；真实占有必 | 准确当前历史资格；空必须实际有证 |
| grant_revision / execution_epoch | Rev / ID | revision必；占有或必要原封闭条件 | 实际原授予/恢复代次，不是业务根 |
| grant_ref / grant_at | Ref / TimeUs | 原取得可靠条件 | 真实init/领取原键及效果 |
| release_ref / closure_evidence | Ref / Evidence | 实际释放/原未知条件 | 真实旧执行者及原责任封闭、准确自有释放及原结果 |
| qualification_knowledge | Evidence | 必 | 原占有/空/未知，未知不授新资格 |
| last_queue_order | Integer | 可靠已分配序或确证初始时条件 | 稳定登记顺序短资源内分配，不因删除旧任务回退 |
| resource_revision | Rev | 必 | 原短登记/资格资源修订 |

**键、关系及索引：** PK固定slot_key，真实空键排他（初始化稳定键或实际唯一约束+同序锁）；占有时owner和task真实关系一致；不能靠缺行/心跳/租约抢占。队列登记、实际比较成员登记及删除封闭使用该稳定短资源串行必要BT成员关系，绝不以读写短资源等于领取slot。

**生命周期、实际原子集合及安全保留：** BT-12可靠登记分配队列序，不占slot；BT-16一次真实领取+init；BT-18原slot不变换epoch及旧路径封闭；BT-20/21真实终结同事务准确自有释放。保当前实际owner和必要旧释放证明；旧任务/子项永久身份及原回执独立，不删slot/序或修改他run。比较及删除短准备门不占历史执行资格，不持长锁。

**功能及验收：** BT-12/16～21/24/26/27，LAB-08/09。全部NOT_EXECUTED。


<a id="table-backtest-reproduction-case"></a>

#### backtest_reproduction_case — 真实复现检查/冲突及处理证据

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| case_id | ID | PK；不可复用 | 真实原核查/冲突身份，非每次GET/每对等值结果 |
| symbol / comparison_index_key | TEXT / TEXT | 必 | 准确symbol及候选等价条件索引 |
| actual_condition_basis | Evidence | 真实待核/冲突必 | 实际完整固定条件或可靠原值引用，命中hash不等于等价 |
| case_knowledge | Enum | 必；CHECK_PENDING/CONFLICT/RESOLVED/NOT_EQUIVALENT/NO_CONFLICT（后两者仅实际需要） | 真实原比较及处理知识；不直接改原成绩 |
| difference_evidence / investigation_ref | Evidence / Ref | 实际差异/待核条件 | 真实原差异/实际受影响范围、原稳定祖先及经济/输入依据 |
| resolution_evidence / resolution_at | Evidence / TimeUs | 真实处理条件 | 原证据核明或口径纠正/实际原因及影响；本人接受差异非核清 |
| required_retention | Evidence | 必 | 真实需要保留的冲突原值/成员/处理依据，不以状态RESOLVED自动解除原保护 |
| case_revision / membership_revision | Rev / Rev | 必 | 真实条件/原成员及处理修订 |
| registered_at | TimeUs | 必 | 真实原核查登记时点 |

**键、关系及索引：** PK(case_id)，索引(symbol,comparison_index_key,case_knowledge,case_id)、实际待核稳定扫描；不把condition hash作唯一真实等价组；同一实际条件/原差异的必要冲突不重复，按稳定短资源核实际原成员及证据。成员表RESTRICT；无跨task cascade。

**生命周期、实际原子集合及安全保留：** BT-24真实需要比较的成员先可靠登记CHECK_PENDING实际依赖，原值准备在门外；实际冲突及所有受影响成员限制/原可靠结果同真实事务；新结果尚未可靠固定时，成员只引用实际拟结果/原依赖，锁后新RC重新核真实P/T结果及修订才登记有证差异，不能凭旧准备值认定冲突。普通未核完诊断不阻已闭合slot释放。已证普通无冲突/无依赖可解除不必要临时关系；真实冲突及原处理证据和必要原结果保留。删除先封后拒新增依赖；不得删一方消除冲突或重排。

**功能及验收：** BT-23/24/26/27。全部NOT_EXECUTED。


<a id="table-backtest-reproduction-member"></a>

#### backtest_reproduction_member — 实际比较依赖及原结果成员

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| case_id / business_run_id | ID / ID | 复合PK | 真实原case及准确run（可跨task同symbol） |
| task_id / symbol / result_id | ID / TEXT / ID | task_id/symbol必；result_id在实际可靠固定时必 | 完整实际历史关联；待核尚未最终固定时result_id仅在有证时保存、其余真实原拟结果引用独立 |
| member_basis_ref | Ref | 必 | 真实原固定条件/原值/拟可靠结果证据及实际影响 |
| member_role / dependency_knowledge | Enum / Evidence | 必 | 真实候选/受影响/原冲突证据及读取/闭包/保护状态 |
| retention_evidence | Evidence | 必 | 实际需保原结果/处理证据、或已证普通依赖可解除，不用布尔猜 |
| reader_closure_ref | Ref | 实际准备读取存在时条件 | 实际有证读者及原核查路径封闭/原未完 |
| member_revision | Rev | 必 | 实际关系/依赖知识修订 |

**键、关系及索引：** PK(case_id,business_run_id)，索引(business_run_id,case_id)、(task_id,case_id)、case及原result检索键；同owner实际引用RESTRICT至原run稳定身份；run结果删除前检查所有case反向成员、真实条件登记资源及实际原读者，不能只看目标task。result_id待可靠发布时条件必，不造假值。

**生命周期、实际原子集合及安全保留：** 普通真实准备关系登记后才读原值；成员/原依赖与结果比较知识在同一BT保护事务维护，已证解除才清不必要普通关系。必须保留原冲突及原结果不允许删除；原未完/关系未知阻整task。最终确知无必要成员时按实际安全集合清目标普通关系，不改变其他run。

**功能及验收：** BT-24/26/27，原BT-24-T01～06。全部NOT_EXECUTED。

<a id="shadow-data"></a>
### Shadow 详细数据

<a id="table-shadow-active-head"></a>

#### shadow_active_head — 每symbol唯一稳定活动资格

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| symbol | TEXT | PK；固定规范交易对 | 真实稳定资源，空时仍存在修订 |
| owner_run_id | ID | 条件；真实占有必 | 准确当前SHADOW run；不指REAL/BT |
| qualification_revision | Rev | 必 | 实际资格取得/释放的稳定修订 |
| grant_ref / release_ref | Ref / Ref | 按真实原责任 | 原CREATE取得及原终结释放的实际结果 |
| qualification_knowledge / closure_evidence | Evidence / Evidence | 真实空/占有/未知必；封闭按实际 | 空须有证、原可能CREATE/END未知保保护 |
| updated_at | TimeUs | 必 | 真实可靠变化 |

**键、关系及索引：** PK(symbol)，实际原稳定空键排他及同owner唯一未结束资格，owner_run_id有值核相同symbol/cycle；不能仅条件唯一索引替真实原未知。无当前活动owner时也保稳定资源/修订。

**生命周期、实际原子集合及安全保留：** SH-04同事务取得活动头、cycle及P/S初始化，START不转移资格。SH-13正常或异常真实终结同事务准确释放旧owner并改revision；未知保原可能资格。SH-18只核已可靠释放旧run，不改当前活动头/owner/revision（即使另有新周期），不删稳定键。

**功能及验收：** SH-01/03～07/11～13/17/18。全部NOT_EXECUTED。


<a id="table-shadow-cycle"></a>

#### shadow_cycle — 独立固定周期及原可靠终态

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id | ID | PK；不可复用 | 准确SHADOW scope |
| symbol / base_asset / quote_asset | TEXT / TEXT / TEXT | 必；固定；quote=USDT | 真实交易对 |
| create_operation_ref / init_key | Ref / TEXT | 必；各原规范键唯一 | 准确原CREATE/一次初始化身份 |
| created_at | TimeUs | 必 | 实际可靠初始化业务时点 |
| initial_usdt / initial_budget | Decimal / Decimal | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；均>0 | 固定原初始X/B，不是当前资金/未来B |
| initial_target_capacity | Integer | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；≥1 | 原初始目标 |
| drawdown_limit / buy_fee_rate / sell_fee_rate | Ratio / Ratio / Ratio | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；0<d≤1，0≤r≤5/100 | 固定风险及本人模拟费率，不默认0 |
| model_basis / model_identity | Evidence / TEXT | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；不可变 | 共同固定条件实际完整固定规则/来源/版本及精度 |
| initial_source_ref / initial_snapshot_id | Ref / ID | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空 | 原source ID/name/revision及S唯一不可变快照；不复制S配置全文 |
| schedule_anchor / schedule_interval / schedule_revision | TimeUs / Integer / Rev | RETAINED及尚需保留正文时必；已可靠整体删除封闭后依法清除的该正文列可空；anchor=created_at，I>0 | 初始化同事务固定，独立START不改；省略才默认15s |
| initial_p_receipt / initial_s_receipt | Ref / Ref | 实际可靠初始化必 | 真实初始P根/首锚及S快照/runtime原分量 |
| qualification_ref / execution_epoch | Ref / ID | 可靠创建必 | 实际原资格修订和真实执行代次；原Shadow唯一权威 |
| lifecycle | Enum | 必；PENDING_START/STARTED/ENDING/ENDED | 可靠周期阶段；CREATE未决由原操作保护，PAUSED/受限非第二状态 |
| first_start_at / start_operation_ref | TimeUs / Ref | 可靠START时必；未启动可空 | 真实独立启动业务时点/原回执 |
| end_intent_ref / end_mode / end_entry_at | Ref / Enum / TimeUs | 实际正常/异常责任条件 | NORMAL/ABNORMAL原意图及真实开始封闭；异常可无正常ENDING，不伪造 |
| cutoff_at / cutoff_evidence | TimeUs / Evidence | 实际适用条件 | 真实停止推进与合法截止估值/观察边界；未知如实 |
| terminal_at / terminal_kind / terminal_reason | TimeUs / Enum / Evidence | ENDED必 | 可靠终结时点、NORMAL或FAILED/DAMAGED_ABNORMAL_TERMINATION及真实原因 |
| terminal_operation_ref / closure_evidence | Ref / Evidence | ENDED必 | 实际S/T/P永久封闭、正常闭包或异常四条件、原准确资格释放 |
| final_result_id / final_owner_refs | ID / Evidence | 真实可靠终态必 | P原不可变经济、T/S实际执行/快照及原分量引用；不复制第二账 |
| result_coverage / unresolved_effects | Evidence / Parts | 真实终态必 | 原完整/受限/INCOMPLETE、已知未知影响及观察/经济证据 |
| cycle_revision | Rev | 必 | 实际生命周期/固定结果及删除影响头 |
| history_state / delete_operation_ref | Enum / Ref | RETAINED/DELETING/DELETED；后两者原delete必 | 独立历史正文知识 |
| deleted_at / history_tombstone | TimeUs / Evidence | DELETED必 | 原身份/可靠CREATE/START/END/终态/永久封闭、必要原操作及删除回执 |

**键、关系及索引：** PK(business_run_id)，UQ(create_operation_ref规范键)、UQ(init_key)、原final_result_id实际唯一；索引(symbol,history_state,terminal_at DESC,business_run_id)、(symbol,lifecycle,created_at,business_run_id)、实际未完原操作。active_head唯一实际资格，不能以cycle索引替未知；同symbol新周期独立。

**生命周期、实际原子集合及安全保留：** SH-04原固定条件+P/S初始化+active_head原可靠取得；SH-06原START/真实计划不改锚；SH-11重启三许可及换epoch；SH-12/13原END及永久封闭/真实终态/释放同事务；固定模型/初值不可UPDATE，当前P/S值各自权威。正常/异常原事实不随当前市场改。SH-18整体历史删除后正文专属条件/结果/快照引用实际清除，DELETED保原稳定身份/可靠原终态、原init/START/END及必要封闭/原回执；不改当前活动头、新周期或共享策略。

**功能及验收：** SH-01～18，原F04、R03/R07/R08/R10及V/X。全部NOT_EXECUTED。


<a id="table-shadow-operation"></a>

#### shadow_operation — 原周期操作、真实未完及删除接续

| 字段 | 类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_record_id / operation_id | ID / TEXT | PK / UQ原Shadow域 | 真实原不可复用操作键 |
| operation_kind | Enum | 必；CREATE/START/END_NORMAL/END_ABNORMAL/DELETE_CYCLE | 不以kind绕同键 |
| symbol / business_run_id | TEXT / ID | symbol必；CREATE未证run可空，其他必 | 精确原scope，非当前活动周期 |
| prepared_scope_ref | Ref | 真实拟CREATE身份条件 | 不表示可靠成功 |
| original_command / expected_basis / confirmation | Evidence / Evidence / Evidence | 原规范内容必；按适用修订/确认 | 精确原意图/目标和实际影响；T2准确关联原T1 |
| effect_knowledge / original_receipt | Evidence / Evidence | 原可靠效果必实际值或引用 | PENDING意图与APPLIED终态、真实未成/未知、原实际分量 |
| related_end_operation_ref / related_end_knowledge | Ref / Evidence | 存在T1/T2关系条件 | 原已成意图与未正常完成/实际异常终结分别保，不冒称T1正常APPLIED |
| participant_refs / closure_evidence | Parts / Evidence | 实际责任条件 | 真实S/T/P分量/旧路径及原资格 |
| delete_scope / delete_preserve_basis | Range / Evidence | DELETE_CYCLE条件 | 完整已确认旧scope及真实成员/保留闭包 |
| delete_phase / delete_progress | Enum / Evidence | 删除处理中必 | SEAL/ERASE/FINAL_CHECK及真实前序、准确下一稳定键/last_slice、实际可靠片结果/未解，不另建任务 |
| effect_at / completed_at | TimeUs / TimeUs | 实际可靠边界条件 | 可靠登记与实际最终完成独立 |
| revision | Rev | 必 | 原结果知识 |

**键、关系及索引：** PK(operation_record_id)，UQ(operation_id)，索引(symbol,operation_id)、(business_run_id,operation_id)、实际未完责任稳定扫描；同键核kind/目标/规范内容，不扫描他owner操作。真实跨owner参与引用非第二回执权威。

**生命周期、实际原子集合及安全保留：** SH-04/06/12/13及SH-18真实原外层同库提交；SH-07只读。T1未知先核，T2真实独立本人确认，不覆盖原T1事实。DELETE同一原操作接续，可靠片清除/进度同事务，最终可靠墓碑与回执才APPLIED。保原操作精确必要身份/规范内容/结果，不复制完整可删历史。

**功能及验收：** SH-04/06/07/11～13/18。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="market-data"></a>

### Market

本节详细展开普通完成根、来源控制及必要质量证据；语义见 [Market](modules/market/README.md)，无其他业务 owner 依赖。

#### 候选表清单

| 候选表 | 中文含义 | 用途 |
| --- | --- | --- |
| [market_kline](#table-market-kline) | 15m 完成根及可信修订 | 普通长期可信完成行情、准确根与内容身份 |
| [market_source_control](#table-market-source-control) | 来源控制 | 按真实限流作用域持久等待/暂停及必要证据 |
| [market_quality_issue](#table-market-quality-issue) | 必要质量/更正依据 | 有实际依赖的冲突、失效、覆盖/更正与恢复证明；可并入核心根或轻量关联对象 |

普通需求、在途获取、连接、1s、形成根、实时成交/报价、当前 BNB 值、展示 MA 为有界临时对象；不建普通长期细行情/逐 GET 任务/下载进度/WS 会话表。被业务正式引用的实际价格和固定行情由消费 owner 按其留存合同可靠保存，普通缓存失效不破坏该内容。Backtest 独立数据集正文和管理信息由 Backtest 保存。

<a id="table-market-kline"></a>

#### market_kline — 可信完成根及必要修订

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| source_market | VARCHAR | NOT NULL | 准确市场 |
| source_semantic | VARCHAR | NOT NULL | 来源语义/兼容能力 |
| boundary_policy | VARCHAR | NOT NULL | 原根区间政策 |
| symbol | VARCHAR | NOT NULL | 规范交易对 |
| granularity | VARCHAR | NOT NULL；15m | 不混普通1s |
| open_at | BIGINT（UTC微秒） | NOT NULL；15m网格 | 原开时 |
| end_exclusive | BIGINT（UTC微秒） | NOT NULL；open+900000000 | 半开结束 |
| open_price | NUMERIC | 可信价格必有且>0；缺价明确质量 | 实际open；真实零量无证承接不得伪造价格 |
| high_price | NUMERIC | 可信价格必有且>0；缺价明确质量 | 实际high；真实零量无证承接不得伪造价格 |
| low_price | NUMERIC | 可信价格必有且>0；缺价明确质量 | 实际low；真实零量无证承接不得伪造价格 |
| close_price | NUMERIC | 可信价格必有且>0；缺价明确质量 | 实际close；真实零量无证承接不得伪造价格 |
| base_volume | NUMERIC | 可信量额必有且≥0 | 实际基础资产量 |
| quote_volume | NUMERIC | 可信量额必有且≥0 | 实际成交额 |
| taker_buy_base | NUMERIC | 可信字段必有；0≤值≤base | 实际主动买入量 |
| taker_buy_quote | NUMERIC | 可信字段必有；0≤值≤quote | 实际主动买入额 |
| trade_count | BIGINT/无损整数 | 可信字段必有且≥0 | 实际笔数，真实零成交需完整证明 |
| source_adapter_revision | TEXT | NOT NULL | 原协议/归档格式修订 |
| source_time_unit | VARCHAR | NOT NULL | 显式原时间单位 |
| source_precision | JSONB（无损实际依据/可靠引用） | NOT NULL | 原精度及区间证明 |
| content_id | UUID（内部稳定ID候选） | NOT NULL | 实际固定内容身份 |
| content_revision | BIGINT（本地修订） | NOT NULL | 实际内容修订 |
| source_revision | TEXT | 有证时必有 | 原后继/更正修订，不能按最大数猜 |
| completion_basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 有证完成 |
| coverage_basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 覆盖及接缝 |
| content_through | BIGINT（UTC微秒） | NOT NULL | 实际内容覆盖截止 |
| source_event_at | BIGINT（UTC微秒） | 可空，源缺即缺 | 源事件时间，不用接收补 |
| received_at | BIGINT（UTC微秒） | 按实际收到证据 | 本机接收 |
| accepted_at | BIGINT（UTC微秒） | 按实际发布必有 | 完成核验发布时刻 |
| accepted_epoch_seq | JSONB（无损实际依据/可靠引用） | LIVE按实际依据，历史不伪造 | 发布代次/序 |
| quality | JSONB（无损实际依据/可靠引用） | NOT NULL | 实际字段、覆盖、冲突或失效质量 |
| current_revision | BIGINT（本地修订） | NOT NULL（权威头） | 准确有证当前头，不取最大替代 |
| issue_ref | JSONB（无损实际依据/可靠引用） | 有必要冲突/失效时必有 | 必要质量/更正依据 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | 逻辑根(source_market,source_semantic,symbol,granularity,open_at,boundary_policy)唯一当前头；根+内容修订唯一，endExclusive匹配；OHLC/四量额原规则，缺值不得报完整。 |
| 关系与必要索引 | 按(symbol,source_market,source_semantic,open_at)范围及实际兼容政策索引；必要根内容ID/修订索引；质量关系按原实际范围，不强制无根issue FK。 |
| 创建、更新及清理 | 正常可信完成根单根/有限批量长期保存；同内容复用，异值冲突，有证更正才更新权威头并保实际依赖；无必要旧修订可释放，形成/普通1s不入表；不随REAL结束删除共享数据。 |

[质量算法](modules/market/INPUT.md#mk-13) · [存储](modules/market/INPUT.md#mk-15) · [验收](04-DEVELOPMENT.md#verify-market-storage)


<a id="table-market-source-control"></a>

#### market_source_control — 实际来源控制

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| source_key | TEXT | PK；真实限流作用域 | 不按symbol/Key/页面拆分 |
| revision | BIGINT（本地修订） | NOT NULL | 控制修订，可靠排他/CAS |
| active_restrictions | JSONB（无损实际依据/可靠引用） | NOT NULL；无有效项空集合 | 实际来源等待/证据/期限或未知、本人暂停及实际解除；取交集 |
| control_basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 原限制/时间证据、合并及必要结果核查 |
| updated_at | BIGINT（UTC微秒） | NOT NULL | 实际可靠控制修订时点 |
| control_operation_receipts | JSONB（无损实际依据/可靠引用） | 按本人实际控制命令及必要原核查 | 原operation身份/固定内容/结果及封闭；可用owner现有轻量回执逻辑关联，不要求内嵌无限日志 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(source_key)；原限制和控制修订可靠合并；本人原控制命令必要回执与效果同事务。 |
| 关系与必要索引 | 按真实sourceKey读取；必要原控制操作身份唯一核查；不按symbol拆出独立预算池。 |
| 创建、更新及清理 | 新限制接收先禁出站再保存；时钟/证据未明不缩等待；本人暂停跨重启；普通额度/GET游标/WS会话不持久。COMMIT未知保持限制；冷启动恢复原预算，不证明未存Retry-After。 |

[来源控制 API及状态](modules/market/SOURCE.md#mk-08) · [验收](04-DEVELOPMENT.md#verify-market-source)


<a id="table-market-quality-issue"></a>

#### market_quality_issue — 必要质量、冲突与更正

| 字段 | 建议 PostgreSQL 类型 | 必填 / 默认 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| issue_id | UUID（内部稳定ID候选） | PK | 实际必要质量/更正身份 |
| affected_scope | JSONB（无损实际依据/可靠引用） | NOT NULL | 来源、symbol、字段、根或区间及真实用途影响 |
| old_new_content | JSONB（无损实际依据/可靠引用） | 有冲突/更正时必有 | 旧新实际值或仍可靠的实际引用 |
| source_revision | TEXT | 按原有证修订 | 准确后继来源 |
| evidence | JSONB（无损实际依据/可靠引用） | NOT NULL | 完成/覆盖/冲突/时序与必要保护 |
| invalidity | JSONB（无损实际依据/可靠引用） | NOT NULL | 真实失效原因/范围 |
| resolution | JSONB（无损实际依据/可靠引用） | 可空；解除时证据必有 | 实际有证解除 |
| recovery_basis | JSONB（无损实际依据/可靠引用） | 有异常重启核验责任时必有 | 无法确认失效范围时保守重核实际范围 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | issue_id；按实际原质量/更正逻辑身份和修订防重复；根/范围缺行也可有issue。 |
| 关系与必要索引 | 实际(source/symbol/range/field)影响查询，准确原根引用可空；必要查询索引按实际范围，能与同根可靠头核查。 |
| 创建、更新及清理 | 发现失效即隔离；必要持久化与真实头一致，写失败不继续用旧可信标志；异常启动重核可能范围；仅保实际必要依据，不永久逐包审计；可并入完成根/轻量关系。 |

[失效恢复](modules/market/SOURCE.md#mk-12) · [质量](modules/market/INPUT.md#mk-13) · [验收](04-DEVELOPMENT.md#verify-market-storage)
#### Market 局部逻辑 ER

```mermaid
erDiagram
    market_kline o|--o{ market_quality_issue : root_or_range_issue
    market_source_control o|--o{ market_quality_issue : applicable_source
```

图表示候选关系，质量可覆盖多根/字段/范围，未必有根行或强制 FK。普通缓存按 source/symbol/粒度/根/内容修订保不可变值、引用与全程序资源上界。实际需求、固定交付、PriceEvidence 的原始值、目标用途/时点、源能力、原精度/可能区间、覆盖/顺序、核验发布、有效性及 policyRevision 通过 [公开能力](modules/market/README.md#functions) 返回；正式 owner 保存实际值及证据，不创建永久 Market 缓存锁或将 datasetId 等同固定内容 ID。B-03 来源能力及工程仍待证。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 5. P03 详细数据及跨 owner 收口

本节为 Account/Portfolio/Trading 正式逐表主定义及真实跨 owner 关系、原子集合。65张详细候选表、1118个字段（A 21/313、P 25/441、T 19/364）与Market三表、Strategy九表共同组成77张详细候选表，不是最终物理表数量。子节保留原候选P03 §1～19编号供历史NOTE追溯；本节与上文同一DATABASE，不并列维护原P01的三owner字段骨架。P04实际详细表及原S/P/T定向增补见本唯一DATABASE各实际主定义；原77张是P01～P03固定设计历史统计，不含P04新增。

**原P01骨架的实质保护落点（不是额外表规格）：**

| 原逻辑责任 | 本文件唯一实际落点及必须保持的原约束 |
| --- | --- |
| 稳定账户、绑定、凭据、外部观察及核清 | [Account](#account-candidates)、[关系](#account-relationships)、[数据操作](#account-transactions)：原稳定真实身份不随Key/运行变化，真实源范围/外单/未知及公共影响不只核活动symbol，旧ACK不清后继；来源归一与经济应用独立，非订单公共差异不造遗留单。 |
| 公共与运行实际资产、原授权来源、公共BNB | [公共资本](#table-portfolio-public-capital)、[资产归属](#table-portfolio-asset-ownership)、[来源](#table-portfolio-funding-source)、[认领](#table-portfolio-funding-allocation)、[资金流](#table-portfolio-funding-flow)：活动盈利不绕道复投，结束盈利及旧持仓出售/旧卖单可信净回款仅新周期初始化；旧买单撤销保真实原来源；已初始化待启动属于活动，未证归属不造本金，不为未分配非受管资产建投资成本账。 |
| 原逻辑买入、原请求/快照条件与容量 | [logicalBuy](#table-portfolio-logical-buy)、[共同语义](#p03-common-data)、[份额](#table-portfolio-share)：原冻结B、真实买入依据与原请求关联，不因部分成交、配置改变或切版改写；每笔未清logicalBuy仅占一格，可因迟到高于目标，不能以occupied≤target拒事实；新配置正整数最小1，历史原值不静默改。 |
| 预占、负担与经济根 | [reservation](#table-portfolio-reservation)、[分量](#table-portfolio-reservation-component)、[liability](#table-portfolio-liability)、[联合键](#joint-data-keys)：同一原责任/多实际资产分量，运行与公共按真实占用并集；原已消费分量/迟到更正不因交接复用或重立根；固定R非实际冻结/返款，公共BNB不设订单硬预占。 |
| 独立NAV及风险、冻结摘要 | [NAV](#table-portfolio-nav-state)、[风险](#table-portfolio-risk-state)、[冻结摘要](#table-portfolio-end-snapshot)、[实际观察](#table-portfolio-cycle-asset-reference)：实际资金流前锚、零规模/非正保护；公共BNB不入运行NAV；冻结交还前真实时点与可信估值、剩余双成本及必要原证据，不扣未来卖费、不以后来价格替代；未启动不虚构成绩，已结束摘要不被后续事实改写。 |
| 周期资格、交接及明细/摘要独立删除 | [活动资格](#table-portfolio-real-active-head)、[周期](#table-portfolio-real-cycle)、[联合安全保留](#joint-atomic-sets)：未知不释放、无可信初始化不虚造资本/摘要；实际清理后不强制永久保留旧capitalScope，安全证据未承接不删；摘要删除不级联公共责任。 |
| Trading原事实、Claim及遗留责任 | [请求](#table-trading-request)、[Claim](#table-trading-dispatch-claim)、[Fill](#table-trading-fill)、[遗留待办](#table-trading-legacy-pending-order)：原请求/取消唯一Claim，Permit仅原调用内存；已证外部事实可无QSP请求、疑似未证不可改标；外部终态不证明Fill/fee齐全，后证orderId补同一原遗留，不建第二待办或永久完成历史；安全留存不能仅靠hash/时间/最大ID，保原事实与必要已应用分量和证据。 |

<a id="p03-common-data"></a>

### P03 §1. P03 共同数据语义与实际跨 owner 身份

继承[正式身份、数值及时间](#data-semantics)、[候选表格式](#table-design)、[资源全序](02-SYSTEM.md#coordination)、[未知结果](02-SYSTEM.md#operation-recovery)、[P03数据责任](04-DEVELOPMENT.md#p03-data-detail)。下列仅具体展开已经确定的逻辑合同，物理类型/索引表达/SQL在实施方案核实；实际表的合并拆分需保全部身份、关联、完整成员、约束及原子性，不能借表名改变业务规则。当前P/T/A详细表及原S专项已在本文件收口；最终物理结构按实施方案核实，不改变业务原键或批准范围。

#### 1.1 身份、来源和精确值

| 逻辑身份 | 候选持久表达及唯一性 | 禁止替代 |
| --- | --- | --- |
| StableAccountKey / accountRef | Account拥有的稳定不透明内部ID，唯一关联实际exchange/environment/UID命名空间/有证平台稳定账户身份；真实专属Spot子账户、关系及实际权限证据独立；accountRef不随Key、绑定或交易对变化。历史合法同身份复用；未证UID仅隔离STAGED原操作/实际环境。 | 昵称、Key尾号、裸UID跨环境、当前binding或runId；未知不分配已确认账户、不自动领资产。 |
| REAL scope / active key | (purpose=REAL,businessRunId)，原symbol及实际accountRef/environment；唯一活动资格键(StableAccountKey,symbol)，Portfolio负责原可靠占用、代次及释放。新CREATE未知先保准确稳定键及原操作。 | 不以无行、暂停、重启、窗口关闭或结束未知释放；旧账户/周期不路由当前新周期。 |
| 模拟scope | (SHADOW或BACKTEST,businessRunId)，原固定symbol/模型/固定配置引用；BT准确子运行，不是父任务。无真实账户/Key/Claim/公共BNB。 | 不为统一表填虚构REAL身份；P04真实生命周期及整体删除见本库[详细关系](#p04-relationships)、[实际原子集合](#p04-atomic-sets)。 |
| REAL Order / Fill | TR-01：RealOrderKey=(真实交易所/environment/稳定账户,symbol,orderId)；RealFillRoot=(同真实账户域,symbol,tradeId)，核实际orderId；同根不同orderId为冲突。clientOrderId在原同账户环境终生不可复用，原请求无orderId仍保责任。 | 不将orderId追加到Fill唯一键制造第二成交；不以接收/页/Key或新run作事实根。 |
| 模拟成交 | SimFillRoot=(scope,simOrderId,原合法成交观察身份)；原全成/零成且不造真实tradeId。 | 不混真实根或消费公共资金。 |
| 无Fill外部流 | 原A sourceFlowRef唯一归一实际稳定账户域和真实源事件身份；经已证别名关联多端点原观察。PROCESS→SUCCESS及可靠更正同根后继。 | 不能靠金额/时间、余额差、不同来源ID大小或新观察ID推断同一事实；未证原流不生成可应用root。 |
| P经济根 | PF-01原 REAL_FILL/SIM_FILL/EXTERNAL_FLOW/AUTHORIZATION_FLOW/INITIAL_BASELINE 五类互斥。真实Fill/流身份跨原scope与公共交接不变；授权流按原准确scope+operationId；公共稳定账户首次可信基线与运行初始化各自原身份。 | 不以(scope,root)重复应用整根，不把真实USDT转入当运行本金；公共BNB不重复认领、不入运行NAV。 |
| 应用及分量 | 实际经济根下ComponentKey为稳定经济语义+准确原对象/资产/分配子身份；源/事实/目标/已消费修订、已应用精确分量独立。只对新可信目标减旧已应用分量；未知不先撤0。 | 运输ACK、最大revision、历史删除或归属转移不产生新经济根。 |
| 原请求与原买入依据 | PF-01条件表及TR-01/05：正常REAL/SHADOW QSP自动买入保实际request与不可变buy_snapshot；BT保实际模拟request及固定子运行配置，不造snapshot；后续卖出仍保原买入关联，原卖出request独立；有证外部事实可不适用；疑似QSP未知为缺证。 | 不因缺字段拒存已发生原事实，不填当前配置、裸ID、默认B或伪造外部归属。 |
| 原接纳、Claim、占用 | 原候选或本人操作恰一唯一AcceptanceKey、原intent/request、唯一REAL request/cancel Claim、同一原reservation跨公共交接。Claim不可重领，Permit只同原调用内存。 | 不建通用资源授权令牌或第二占用；不把occupied≤target作为约束拒真实迟到。 |
| 源观察/交付/原结果 | 原获取尝试acquisitionId、实际非网络流接收身份、ObservationRef+sourceRevision、DeliveryKey=(原观察,准确修订,固定目标)。原操作按真实原域及稳定键，原目标/内容为核对条件而非换键逃冲突。 | 同一原观察解释后继不造网络调用，不凭单子项ACK整页，HTTP/ACK/SSE不证明实际结果。 |

实际主定义：[PF-01～04](modules/portfolio/ECONOMICS.md#pf-01)、[PF-39](modules/portfolio/LIFECYCLE.md#pf-39)、[TR-01](modules/trading/FACTS.md#tr-01)、[TR-05/08](modules/trading/EXECUTION.md#tr-05)、[AC-01](modules/account/SOURCE.md#ac-01)、[AC-02](modules/account/SECURITY.md#ac-02)。P/T实际原身份引用及原关系见[联合数据键](#joint-data-keys)，不能把候选内部ID当事实原键。

#### 1.2 共用字段表示（本稿统一词典）

| 类型/记号 | 候选PostgreSQL表达与约束 |
| --- | --- |
| ID | UUID候选用于程序自分配不透明稳定ID；已确认的字符串外部ID/原operationId、opaqueRef、原源键用TEXT，完整无损、规范编码、不得复用。不得将外部ID转浮点。 |
| Rev | BIGINT正的本owner局部修订候选，达到可支持范围上限须停依赖推进而非溢出/循环；跨owner/跨source/epoch不可数值互比。外部原revision保实际无损类型。 |
| Enum / Bool | VARCHAR受控逻辑词汇 / BOOLEAN；只在真实已知状态适用时非空，不把未知编码成false、0、空集或合法状态。状态名不增加第二权威。 |
| Decimal | NUMERIC无损有限十进制或有证等价表达；原字符串/单位/精度必要时保留。禁止固定scale静默截断及JS Number回流；有证负外部异常保事实/冲突，不用正值CHECK拒原事实。 |
| Ratio | JSONB结构化{num:整数字符串,den:整数字符串}候选，正分母、约分、零0/1；可分列NUMERIC整数，实际精确比较；P/S decimal-r01适用34位HALF_EVEN仅一次投影，原精确值与版本保持。 |
| TimeUs | BIGINT UTC Unix微秒候选，源原值/单位/可能区间独立保留；UTC不证明跨源因果；绝不将缺证时间填0或默认now。 |
| Mono | BIGINT单调刻度+真实processEpoch、明确原单位；仅同实际epoch有证可比，跨重启/未知不复活期限。业务UTC与接收/获取/发布/ACK时点分开。 |
| Ref / Evidence | JSONB带类型、原owner/实际对象族/准确原身份与修订、范围、实际完整内容或可靠可读引用及Reason；必要检索/唯一键/关系提取为显式列。只放实际业务必要内容，不能仅hash、最大ID或可淘汰缓存指针；禁止跨owner私表读写。 |
| Range / Parts | JSONB结构化实际scope/资产/symbol/源边界及准确可证分量；时间区间半开[from,to)，ID区间仅有证同域使用；未知集合/顺序/边界单列Reason，不用空数组冒充完整。需要大集合的按实际子身份分行、有界读；不把无界历史塞单行。 |
| 保密边界 | Key/Secret/master、明文或敏感hash、签名URL、签名、短期材料、Permit、内部锁对象均不进DB/普通结果/日志；文件认证用原非秘密身份及实际证据，非任意可恢复秘密材料。 |

以下逐字段表使用“必”=适用该行实际存在时必填，“条件”=原用途/真实证据成立时才必填，“可空”=真实不适用或缺证（须附准确知识/Reason），默认无业务值除非明确原合同。不通过SQL默认时间、空集合或零替代真实证据。复用词典不重复精度、所有键的业务含义；具体PK列候选为ID或复合键，外部身份不使用随机ID代唯一语义。

#### 1.3 共同可靠数据约束

- 候选FK仅在同owner实际保留语义允许时采用RESTRICT/明确删除顺序；跨owner为实际类型化原引用及同库公开事务/真实完整集合保护，不能因FK让旧周期、历史源删除破坏当前公共责任。若确有安全保留所需数据，保原记录或在原可靠清理事务承接真实必要内容；未知不删。不建立跨owner cascade或复制第二账本。
- REAL门→原operation排他→必要scope/control→A来源/影响→T原请求/事实→P公共及运行资本→末端真实原对象；同层按实际稳定身份全序；门→limiter，文件互斥不反取门。所有参与同库写事务真实共享连接/事务，不在门内联网/文件I/O/分页/长算/跨用户确认。读取固定同一短read-only RR或实际等价证明，最终新RC重新核原操作与完整必要资源。已读行版本一致不能证明无新增成员。实际PG约束、空键竞争、发布边界均待验。
- 不为跨owner共同资源新建全局revision/全局操作状态机。原各owner保护实际失效先于新动作；原可靠DB提交与实际门内头发布独立。不能可靠保存/发布已知限制时先禁止依赖新增路径。COMMIT未知保持原键/责任；取同一排他、真实封闭旧事务/执行者/迟到路径后以新的RC查询完整结果（获取等待与读结果不得依旧语句快照）。仅查无、超时、404、锁空、心跳、旧备份或恢复当前余额不证未成。
- T-PAGE保存原观察/覆盖/固定待交/影响/获取回执；T-MERGE归并事实/待交同事务P影响登记；T-ECON应用准确差额及原回执；目标可靠接收后释放锁再原ACK。原经济权威在P、事实在T、外部观察/身份/来源在A；A不反查T/P/S，不在本批建立额外数据库或事务协调模块。
- J10共同GET/HEAD/SSE只读，普通5s刷新不补取证、登记需求、解密、恢复或清理；现有动态keyset、各默认/上限及只读RR保真实页面范围。不能把显示分页、缓存/局部证据用作最终完整集合。普通源时效不因读取/落库/ACK/换钥刷新；后台原责任独立。临时传输数据不持久化。
- 灾后沿J10-5 B01方案A：真实数据/旧路径/连续性/不可复用及全部必要责任和唯一出口不能证即保客观禁写，A仅给自身证据；T拥有真实出口和独立解除原结果。无独立防回退账本，不许以本稿数据库约束宣称任意静默回退可检测。实际真实账户及秘密状态仍ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED。

<a id="account-data"></a>
<a id="account-candidates"></a>

### P03 §2. Account 候选核心表

下列为C类候选物理组织，数量由实际原身份、可检索关系、独立生命周期及可靠恢复必要性导出，非要求一逻辑对象一表。优先利用原操作、原观察、原获取、原工作及实际结果，不建二次操作日志、验证任务、通用事件、永久预览或第二安全权威。表只属于Account；跨owner所需事实为原公开合同引用。实际P/T候选键、关联资源及完整原子集合MIG-2/3再联核；现不改正式DATABASE。

| 候选表 | 中文含义 | 真实用途 |
| --- | --- | --- |
| [account_identity](#table-account-identity) | 稳定账户身份 | AC-02唯一真实账户；与绑定、Key、安装及工作分离。 |
| [account_secret_store](#table-account-secret-store) | 本机存储非秘密身份 | AC-08原真实安装/数据/存储及master技术结果，关联密文文件而非保存密钥。 |
| [account_binding](#table-account-binding) | 稳定账户绑定关系 | AC-09唯一原未解绑关系及当前使用指针；DISABLED仍占原关系。 |
| [account_credential](#table-account-credential) | 不可复用凭据引用及文件状态 | AC-08/09实际文件引用、STAGED/CURRENT/DISABLED及删除知识；无密文或明文列。 |
| [account_operation](#table-account-operation) | Account原操作与可靠分量回执 | 复用A原操作/内部准确原结果，承载stage、verify、binding、disable/delete、核对登记、比较尝试、E03、混用分量、A清理参与等；不另建通用日志/验证表。 |
| [account_source_head](#table-account-source-head) | 原来源分区、影响与等待头 | A原实际来源、能力、范围、影响修订及持久私有等待；非全局READY/独立limiter。 |
| [account_source_coverage](#table-account-source-coverage) | R/C/G原范围及续接证据 | AC-04原分区范围、完整覆盖、缺口及撤回；精确实际子区间分行。 |
| [account_acquisition_demand](#table-account-acquisition-demand) | 原合法有限需求与登记 | 原requestAcquisition及内部/本人合法需求，原operation关联及登记结果；不为每次点击建独立任务。 |
| [account_acquisition_work](#table-account-acquisition-work) | 单账户有限原work | AC-05实际工作及当前范围/执行代次/续接；同一真实账户单active work。 |
| [account_acquisition_slice](#table-account-acquisition-slice) | 原有限执行片及持久计量 | 复用AC-05计量、原比较计数及真实共享边界；不建每GET预算日志。 |
| [account_acquisition_attempt](#table-account-acquisition-attempt) | 原私有获取尝试与T-PAGE原结果 | 可靠READ_HANDOFF原尝试、真实时点、预算及可能在途、原获取回执。 |
| [account_observation](#table-account-observation) | 原不可变观察及解释修订 | 原外部响应/流事件/实际证据，保持安全可复核原值，不是Trading事实或经济账。 |
| [account_delivery](#table-account-delivery) | 原固定目标可靠待交与ACK | AC-01跨提交实际原交付；原接收与运输确认，不是经济应用。 |
| [account_external_flow](#table-account-external-flow) | 真实无Fill来源身份 | A原来源归一及原证据后继，P唯一经济应用及授权。 |
| [account_flow_alias](#table-account-flow-alias) | 真实流别名关联 | 同原真实流多端点/实际身份域的唯一映射，防不同原观察形成重复根；非第二流账。 |
| [account_reconciliation_result](#table-account-reconciliation-result) | 原可靠核清结果 | AC-06/07原比较固定内容/结果及适用性，历史结论非当前许可。 |
| [account_reconciliation_difference](#table-account-reconciliation-difference) | 真实差异及原值 | 原结果内准确差异/已证相等、部分、冲突及归属候选范围。 |
| [account_attribution_candidate](#table-account-attribution-candidate) | 实际可证归属候选 | 原差异内实际允许选择及证据，非任意金额编辑或审批。 |
| [account_reconciliation_evidence](#table-account-reconciliation-evidence) | 核清原证据有界关联 | 原结果/差异/候选需要的实际不可变值或可靠引用；仅必要关联，避免大集合复制/无限单行JSON。 |
| [account_restriction](#table-account-restriction) | 原Account独立原因与影响 | 原来源/身份/秘密/持续混用等真实保护及实际影响；不代T灾后守卫或P风险/S控制。 |
| [account_mixing_release](#table-account-mixing-release) | 原逐运行混用解除证明 | AC-10/ST-22原逐运行实际解除、原因生效代次及可证作用范围；复用A原操作分量回执。 |

表级选择说明：独立表是必要不同原身份/多值关系/可独立恢复或有界分页的候选承载；验证/比较尝试/敏感操作阶段复用原operation；source能力和真实等待复用source_head及原观察；覆盖按实际分区子范围；work/demand/slice/acquisition因原身份、真实计量与终结独立而分开；flow_alias与原流为多对一已证身份关系；difference/candidate/evidence仅实际原比较必要分量，不要求永久留全部历史；mixing_release因每个scope/原因代次独立而不是全账户布尔值。所有表拆并可有证等价优化，不增第二权威或放宽任何原业务约束。没有新外部获取/接口或安全规则。

<a id="table-account-identity"></a>

#### account_identity — 稳定账户身份

AC-02唯一真实账户；与绑定、Key、安装及工作分离。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必；不可复用 | 内部稳定accountRef，非凭据/运行 |
| exchange | TEXT | 必 | 真实交易所原命名空间 |
| environment | TEXT | 必 | 实际生产/测试等真实环境，永不混用 |
| uid_namespace | TEXT | 必；有证 | 实际源身份命名空间 |
| external_uid | TEXT | 必；有证 | 原外部UID无损字符串 |
| identity_evidence | Evidence | 必 | 专属Spot子账户、真实主子关系及平台身份依据；原证据时点/版本、可知缺口 |
| identity_revision | Rev | 必 | 准确身份/关系及实际相关修订 |
| created_by_operation | Ref | 条件 | 首次真实身份建立的原验证/可靠操作 |
| created_at | TimeUs | 必 | 原可靠建立业务边界 |
| current_impact_ref | Ref | 条件 | 实际A安全/来源影响资源引用，不是当前交易许可 |
| identity_restrictions | Ref | 条件 | 原有身份受限原因引用，不复制核清或绑定状态 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(account_id)；UQ(exchange,environment,uid_namespace,external_uid)，仅有证稳定身份入本表；未知STAGED保原操作/观察隔离。UQ域需源能力实证，真实冲突不能自动归并。 |
| 关系与必要索引 | 按真实域唯一查及accountRef查；历史绑定/流/源/work引用本ID；新身份解析及单work保护使用已有稳定身份资源；不跨owner私表。 |
| 创建、更新及清理 | 稳定身份首次有证后建立；换钥/解绑/再绑定不重建或重置经济；身份证据后继按原revision及影响发布；有必要历史及原防重责任继续保留。 |

功能与验收：[AC-02](modules/account/SECURITY.md#ac-02) · [AC-09](modules/account/SECURITY.md#ac-09) · [AC-14](modules/account/SECURITY.md#ac-14) · [PF-01](modules/portfolio/ECONOMICS.md#pf-01)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-secret-store"></a>

#### account_secret_store — 本机存储非秘密身份

AC-08原真实安装/数据/存储及master技术结果，关联密文文件而非保存密钥。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| store_id | ID | 必；不可复用 | 稳定storeRef |
| installation_id | ID | 必 | 实际安装身份 |
| data_identity | Ref | 必 | 实际数据身份/受控秘密根及文件系统身份的安全后端引用 |
| store_revision | Rev | 必 | 真实存储及技术保护修订 |
| active_relation | Enum | 必 | 原活动存储、原可靠封闭/未知；未知不得开第二存储 |
| format_version | INTEGER | 必；原v1 | QSPCRED1认证格式标识 |
| algorithm_id | INTEGER | 必；原1 | AES-256-GCM唯一原配置 |
| key_id | BYTEA | 条件；32字节 | 原SHA-256(master)非秘密关联；仅原已登记预期或实际认证值，非明文hash |
| master_init_operation | Ref | 条件 | 原初始化操作及其准确预期keyId/实际阶段 |
| master_outcome | Enum | 必 | 原技术知识：预期/已证可靠/UNKNOWN/不可用；不造可用master |
| file_identity_evidence | Evidence | 条件 | 可靠无覆盖发布、同步/权限/原实际文件身份及回读依据；不外泄路径 |
| publication_generation | Rev | 必 | 原文件发布/取用栅栏实际代次 |
| closure_evidence | Evidence | 条件 | 旧存储/旧执行路径封闭与实际不确定边界 |
| updated_at | TimeUs | 必 | 实际可靠状态边界 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(store_id)；原安装/data实际同域最多一个活动/未证封闭存储占资格（候选条件唯一），未知仍阻新；不可用不等空。初始化原操作唯一关联预期keyId；新keyId不得覆写已成立原master。 |
| 关系与必要索引 | 索引(installation_id,active_relation)、master_init_operation；原credential引用store。实际OS终生FileLock及原数据身份独立，不由DB唯一代替。 |
| 创建、更新及清理 | 仅原可信空存储首次初始化或本人明确独立新存储授权；预期→文件可靠发布→DB技术结果各阶段；旧不可用不重建；非秘密引用及原操作安全保留，实际文件独立管理。 |

功能与验收：[AC-08](modules/account/SECURITY.md#ac-08) · [AC-13](modules/account/SECURITY.md#ac-13) · [AC-20](modules/account/RECONCILIATION.md#ac-20)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-binding"></a>

#### account_binding — 稳定账户绑定关系

AC-09唯一原未解绑关系及当前使用指针；DISABLED仍占原关系。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| binding_id | ID | 必；不可复用 | 原bindingRef |
| installation_id | ID | 必 | 实际本程序安装域 |
| account_id | ID | 必 | 有证稳定身份 |
| binding_revision | Rev | 必 | 实际绑定关系修订 |
| lifecycle | Enum | 必 | ACTIVE/DISABLED/DETACHED；原结果未知以实际保护独立表达 |
| current_credential_ref | TEXT | 条件 | 真实当前使用指针或原保留停用指针，允许不适用；非当前可用布尔 |
| current_credential_revision | Rev | 条件 | 准确原凭据版本/关系依据 |
| expected_relation_evidence | Evidence | 必 | 实际专属关系、环境与本人原确认引用 |
| usage_generation | Rev | 必 | 原当前使用/工作/材料准入栅栏 |
| initial_bind_operation | Ref | 必 | 本原绑定建立确认 |
| last_change_operation | Ref | 条件 | 原可靠变更/停用/解绑回执 |
| detached_at | TimeUs | 条件 | 仅可靠安全解绑后真实边界 |
| closure_evidence | Evidence | 条件 | 实际终结、真实范围及未决保护/核清证据引用 |
| updated_at | TimeUs | 必 | 可靠关系变更时点 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(binding_id)；同实际程序域至多一尚未可靠DETACHED的绑定（含DISABLED及未知占用）；同账户可有历史多次绑定；current指针必须核准确store、account、credential及真实修订；不得仅按ACTIVE唯一。 |
| 关系与必要索引 | 索引(installation_id,lifecycle)、(account_id,binding_id)、current_credential_ref；FK本A稳定身份，原credential关系不允许无证跨环境；初次无绑定的竞争在原安装/身份稳定资源及共同门保护。 |
| 创建、更新及清理 | INITIAL_BIND建立；可信同UID换钥同一事务切指针/撤旧资格/原影响与回执；停用不等解绑；DETACHED仅原完整退出确认可靠成立；保历史身份及必要旧指针/回执。 |

功能与验收：[AC-09](modules/account/SECURITY.md#ac-09) · [TR-33/34](modules/trading/ACCOUNT-BINDING.md#tr-33) · [AC-12/15](modules/account/SECURITY.md#ac-12)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-credential"></a>

#### account_credential — 不可复用凭据引用及文件状态

AC-08/09实际文件引用、STAGED/CURRENT/DISABLED及删除知识；无密文或明文列。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| credential_ref | TEXT | 必；不可复用后端路径段 | 原opaque ref；固定原文件名规则，前端不传路径 |
| credential_revision | Rev | 必 | 原认证文件不可变版本；不得为停用改写AAD原版本 |
| store_id | ID | 必 | 真实原存储 |
| installation_id | ID | 必 | 准确原安装 |
| exchange | TEXT | 必 | 原认证域 |
| environment | TEXT | 必 | 原认证域 |
| key_id | BYTEA | 必；32字节 | 原实际认证记录关联摘要 |
| stage_operation_id | TEXT | 必 | 唯一原stage键关联 |
| account_id | ID | 条件 | 仅原可靠有证归属，尚未证可空 |
| binding_id | ID | 条件 | 真实原关系；历史不得迁到另一账户 |
| lifecycle | Enum | 必 | STAGED/CURRENT/DISABLED；预留未成仅operation内，不以虚构STAGED占位 |
| relationship_revision | Rev | 必 | 可变关联/使用/状态修订，与不可变文件revision分离 |
| use_fence | Rev | 必 | 实际文件发布/材料使用准入代次 |
| file_state | Enum | 必 | PRESENT_PROVEN/UNKNOWN/DELETE_PENDING/DELETED_PROVEN |
| authenticated_file_ref | Evidence | 条件 | 原认证格式、实际文件身份/可靠发布与回读证据；非可重放认证材料 |
| last_verification_ref | Ref | 条件 | 原验证回执及真实适用性，不等当前授权 |
| disabled_operation_ref | Ref | 条件 | 原撤使用资格与对应真实栅栏 |
| delete_operation_ref | Ref | 条件 | 原唯一删除操作/停用阶段与真实缺失证据 |
| file_evidence_at | TimeUs | 条件 | 最后已存技术知识时点，不作现场检查 |
| closure_evidence | Evidence | 条件 | 旧发布、取用、迟到DB路径实际封闭或缺证 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(credential_ref)；UQ(stage_operation_id在实际A原本人操作域)；精确(file ref,原revision,store,installation,environment,keyId)固定。原当前指针+实际CURRENT集合在同事务核唯一（候选同实际程序域条件UQ）；不可恢复旧DISABLED引用。 |
| 关系与必要索引 | 索引(store_id,credential_ref)、(account_id,binding_id,lifecycle)、(binding_id,lifecycle)；与绑定当前指针互核，真实必要FK非循环级联。预留ref由原操作的唯一约束保不复用，不能因未生成credential行就重分配。 |
| 创建、更新及清理 | 可靠发布文件且新RC原STAGED提交才建立；验证不自动激活；停用可靠封口后独立文件删除、目录同步及短事务记录DELETED_PROVEN；历史ref与原安全责任保留。 |

功能与验收：[AC-08](modules/account/SECURITY.md#ac-08) · [AC-13～16](modules/account/SECURITY.md#ac-13)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-operation"></a>

#### account_operation — Account原操作与可靠分量回执

复用A原操作/内部准确原结果，承载stage、verify、binding、disable/delete、核对登记、比较尝试、E03、混用分量、A清理参与等；不另建通用日志/验证表。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_domain | Enum | 必 | 原实际操作域；本人安全/核对原键共享既有冲突语义，内部获取/比较等原身份不可由客户端选择逃冲突 |
| operation_id | TEXT | 必 | 真实原逻辑操作键（本人原operationId或合法内部原键） |
| kind | Enum | 必；不可变 | 原动作类型，不参加本人同键异内容规避唯一 |
| account_id | ID | 条件 | 原可靠账户；无UID安全/有限验证可空 |
| installation_id | ID | 条件 | 安装/存储动作真实域 |
| environment | TEXT | 必 | 原真实环境 |
| target_identity | Ref | 必 | 准确原store/binding/credential/work/差异候选/原因/原scope等目标及原修订；非运行不造scope |
| canonical_nonsecret_content | Evidence | 必 | 真实完整规范非秘密内容/可靠确认引用；stage禁止明文及明文hash |
| reserved_credential_ref | TEXT | 条件；唯一 | stage原可靠预留不可复用ref；非STAGED行 |
| reserved_credential_revision | Rev | 条件 | 预留原不可变文件版本 |
| execution_generation | Ref | 条件 | 实际原执行代次及适用原准入/封闭 |
| phase_evidence | Evidence | 条件 | 原master预期/发布、stage预留/可靠发布/DB、delete停用/封闭/文件/DB或实际原阶段，分量实际结果非新业务状态机 |
| result_knowledge | Enum | 必 | 原可靠已成/明确拒绝/未定/未知；实际外层提交与发布条件独立 |
| receipt | Evidence | 条件 | 原安全/VerificationReceipt/BindingChangeReceipt/AttributionReceipt等实际原非秘密内容或准确分量引用 |
| work_ref | Ref | 条件 | 原需求/work/attempt真实引用（如适用），不造新工作 |
| attempt_id | ID | 条件；唯一 | 实际已计量比较尝试原身份，原work/slice与序关联 |
| observed_at | TimeUs | 条件 | 原验证/确认实际证据或业务时点；不作为源新鲜度 |
| committed_effect_ref | Ref | 条件 | 本owner实际原可靠分量与外层原子集合依据/实际发布知识 |
| closure_evidence | Evidence | 条件 | 旧执行者/文件/DB/获取迟到路径封闭与必要防重 |
| revision | Rev | 必 | 原操作实际结果/阶段修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(原operation_domain,operation_id)；本人键按原共同实际域唯一，不把kind、target或当前Key加为另键；UQ(reserved_credential_ref)适用stage，UQ(attempt_id)适用比较；跨owner原同一操作分量关联准确原外层域，不重复建立本人回执权威。 |
| 关系与必要索引 | 按原本人operationId+实际域查询，(account_id,kind,operation_id)、(installation_id,kind,operation_id)、work/attempt必要索引；绑定/E03由T/P编排但A原分量/原A回执仍唯一；ST-22混用分量关联原S operation，TR-36独立解除回执T唯一。 |
| 创建、更新及清理 | 原合法命令在实际事务登记/完成；敏感stage同键等价仅显式原命令安全认证内存核实际秘密，密文失效时不能证等价；已知历史原回执独立当前目标；不为GET复原已删显示，不删未清/防重必需记录。 |

功能与验收：[AC-08/09](modules/account/SECURITY.md#ac-08) · [AC-12](modules/account/SECURITY.md#ac-12) · [AC-17](modules/account/SOURCE.md#ac-17) · [AC-06/07](modules/account/RECONCILIATION.md#ac-06) · [AC-10](modules/account/RECONCILIATION.md#ac-10)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-source-head"></a>

#### account_source_head — 原来源分区、影响与等待头

A原实际来源、能力、范围、影响修订及持久私有等待；非全局READY/独立limiter。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| source_head_id | ID | 必 | 实际稳定分区/保护资源键内部引用 |
| owner_domain | Enum | 必 | 真实账户来源、隔离验证来源、实际A私有来源等待维度；互斥，不造UID |
| account_id | ID | 条件 | 有证账户来源必有；隔离域非必 |
| isolation_ref | Ref | 条件 | 未知STAGED/原预期绑定及合法验证域，独立于已证账户 |
| source_partition_key | TEXT | 必 | 规范真实sourceKind、实际过滤/asset/symbol/方向、源能力语义及环境；等待域真实共享sourceKey/维度，不以账户/Key分池 |
| environment | TEXT | 条件 | 实际适用环境；等待共享实际域证据独立 |
| scope_range | Range | 必 | 真实准确范围/不可缩小未知范围；不以当前run限外单 |
| capability_revision | Rev | 条件 | 实际来源能力/适配语义修订 |
| capability_evidence_ref | Evidence | 条件 | 原证据引用含端点/过滤/保留期、排序/字段/单位、原逻辑边界能力、权重/权限 |
| current_observation_refs | Ref | 条件 | 仅实际当前合法分量引用，旧Key晚响应不得更新当前资格 |
| source_revision | Rev | 必 | 实际已发布来源头 |
| coverage_revision | Rev | 必 | 实际R/C/G影响修订 |
| impact_revision | Rev | 必 | 真实来源/未存/影响及必要完整成员变化头 |
| impact_evidence | Evidence | 条件 | 实际受影响范围、未证范围及原保护原因/责任引用，不猜0 |
| stream_epoch_ref | Ref | 条件 | 实际私有流订阅/连接代次及旧路径知识；订阅ID不跨连接全局使用 |
| failure_level | INTEGER | 条件；非负 | 原连续失败与对应实际维度，非普通显示失败 |
| wait_evidence | Evidence | 条件 | 429/418/Retry-After、实际源预算限制、未知等待/原封闭依据，保真实原因 |
| not_before | TimeUs | 条件 | 仅真实可证等待边界；未知不填时间 |
| updated_at | TimeUs | 必 | 实际可靠发布边界，不刷新原requestStart |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(source_head_id)；UQ(实际owner_domain+规范完整分区身份)；分区键不得仅hash，原源语义与真实授权域核准。实际相关成员新增/撤回与头同保护；等待域跨work/Key持续，不能为每Key创建独立共享额度。 |
| 关系与必要索引 | 索引(account_id,source_partition_key)、实际源等待维度、当前待核范围；引用真实观察/coverage/restriction；实际Market/私有/写共享sourceKey与原limiter合取，A只持自身实际等待证据，不另立全局计量权威。 |
| 创建、更新及清理 | 来源证据与可靠失效同事务推进，必要头发布先于新交接；能力更正撤错误C保原观察；源/等待未知保限制；无实际使用可释放临时连接，不删未清缺口/必要安全证据。 |

功能与验收：[AC-01/04/05](modules/account/SOURCE.md#ac-01) · [AC-03](modules/account/SECURITY.md#ac-03) · [AC-06/07](modules/account/RECONCILIATION.md#ac-06)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-source-coverage"></a>

#### account_source_coverage — R/C/G原范围及续接证据

AC-04原分区范围、完整覆盖、缺口及撤回；精确实际子区间分行。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| coverage_id | ID | 必；稳定 | 原实际范围/证据子身份 |
| source_head_id | ID | 必 | 准确真实分区 |
| work_id | ID | 条件 | R或原续接实际固定work；C可按已证适用范围复用，不绑当前work |
| role | Enum | 必 | REQUIRED/PROVEN/GAP原R/C/G语义 |
| coverage_revision | Rev | 必 | 本准确范围/证据修订 |
| required_ref | Ref | 条件 | 真实原R及其固定动作/范围/证明目标关联 |
| range_kind | Enum | 必 | TIME/ID/POINT/SNAPSHOT/UNKNOWN_SET等适用边界形态 |
| from_us | TimeUs | 条件 | TIME明确半开下界 |
| to_us | TimeUs | 条件 | TIME明确半开上界 |
| id_or_point_boundary | Evidence | 条件 | 有证ID域/实际点或快照；无同域排序不造范围 |
| scope_filter | Range | 必 | 实际asset/symbol/方向/源/完整性语义 |
| capability_revision | Rev | 条件；已证C必有 | 实际可证源能力/适配版本；未知版本保原范围和Reason，不能作C |
| evidence_refs | Evidence | 条件 | 真实原获取/观察/覆盖依据及包含判据 |
| continuation | Ref | 条件 | 真实可证下一步/原父分区未完，未知原因保留 |
| reason | Evidence | 条件 | G或撤回必须有实际原因/未知非区间维度 |
| old_gap_order | Ref | 条件 | 真实最早旧G边界/身份，排序不虚构外部先后 |
| supersession_ref | Ref | 条件 | 有证C撤回/合法后继及原依据，不删已存事实 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(coverage_id)；同实际分区、role、固定原范围/原证据身份唯一（正常合并/分割按原关系，不允许伪造完整前缀）；TIME为from<to，ID/点/未知互斥；PROVEN必须真实证据，G不强行数值化；不要求C单调。 |
| 关系与必要索引 | 索引(source_head_id,role,from_us,coverage_id)、(work_id,role,coverage_id)、旧G真实稳定排序；按分区同真实语义合并/撤回，原C/G关系保准确证据，不靠最大游标。 |
| 创建、更新及清理 | T-PAGE原内容与可靠C/G/续接及影响同事务；能力更正只撤错证据；有界计划分割保父R及未处理范围，实际已证独立区间保留；清理仅真正不再需要且证据依赖完整证明。 |

功能与验收：[AC-04](modules/account/SOURCE.md#ac-04) · [AC-05](modules/account/SOURCE.md#ac-05) · [AC-18](modules/account/SOURCE.md#ac-18)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition-demand"></a>

#### account_acquisition_demand — 原合法有限需求与登记

原requestAcquisition及内部/本人合法需求，原operation关联及登记结果；不为每次点击建独立任务。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| demand_id | ID | 必 | 原稳定需求ID |
| account_id | ID | 条件 | 已证真实账户；未知验证仅隔离域 |
| isolation_ref | Ref | 条件 | 真实STAGED/预期关系/原有限验证 |
| caller_owner | Enum | 必 | 实际合法A内部或T原后端，不允许模拟/P私有取证 |
| purpose | Enum | 必 | 实际原合法用途 |
| original_ref | Ref | 必 | 原operation/请求/取消/核对/验证实际身份及原确认 |
| canonical_content | Evidence | 必 | 固定原规范非秘密需求内容、实际范围/原依赖 |
| required_scope | Range | 必 | 准确固定R及原因/能力；不由前端缩全集 |
| expected_basis | Ref | 条件 | 原绑定/凭据/能力/头/原必要修订 |
| work_id | ID | 条件 | 实际共享/已登记原work，尚无work不填 |
| satisfied_ref | Evidence | 条件 | 真实原已有满足证据或后继续接；不等许可 |
| registration_result | Enum | 必 | 原可靠登记/共享/已有/DEFERRED/拒绝/冲突/未知的真实知识 |
| registration_receipt_ref | Ref | 条件 | 原登记及可靠结果；本人AC-17与原A operation同提交 |
| revision | Rev | 必 | 实际登记修订 |
| created_at | TimeUs | 必 | 原真实登记边界 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(demand_id)；同真实caller原需求键/完整内容复用，异内容冲突；本人AC-17原operation唯一关联准确合法需求（必要T补范围为原稳定父需求+固定实际范围关联，不另立用户任务）。 |
| 关系与必要索引 | 索引(account_id,work_id,demand_id)、真实原operation/责任、未满足/续接；原需求关联work必须真实兼容，不把不存在/未可靠登记work填值。 |
| 创建、更新及清理 | 仅合法原显式入口/实际后台触发登记；兼容JOIN复用已耗计量，不因关闭页或重复登记新起；真实未成保原责任，安全保留必要登记与原后继。 |

功能与验收：[AC-05](modules/account/SOURCE.md#ac-05) · [AC-14](modules/account/SECURITY.md#ac-14) · [AC-17/18](modules/account/SOURCE.md#ac-17)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition-work"></a>

#### account_acquisition_work — 单账户有限原work

AC-05实际工作及当前范围/执行代次/续接；同一真实账户单active work。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| work_id | ID | 必；不可复用 | 原有界工作 |
| account_id | ID | 条件 | 准确已证稳定账户 |
| isolation_ref | Ref | 条件 | 原未证STAGED有限验证及预期同账户关联 |
| execution_generation | Ref | 必 | 真实原执行者/代次及合法当前路径 |
| work_revision | Rev | 必 | 实际工作/范围/结果修订 |
| holds_active_slot | Bool | 必；实际资格 | 原尚未实际封闭的active work/可能在途责任仍占；不得由时间自动释放 |
| fixed_plan | Range | 必 | 最多16实际有限端点范围及真实24h或更严限制/点和有证ID停止边界 |
| remaining_scope | Range | 必 | 实际尚需范围/续接及缺证，不猜空 |
| coverage_refs | Ref | 条件 | 实际R/C/G和已存观察/待交/原责任引用 |
| current_slice_id | ID | 条件 | 真实当前原slice；不造新时限 |
| status | Enum | 必 | 原继续/等待/真实终止及实际失败/未知知识 |
| comparison_need | Evidence | 条件 | 真实需T补范围/比较的实际原范围和触发；只读发现不占次数 |
| termination_evidence | Evidence | 条件 | 真实终结及原路径/计量/未清责任保留，未知不能释放 |
| successor_ref | Ref | 条件 | 真实合法后继原work或续接关联 |
| updated_at | TimeUs | 必 | 真实可靠进度时点 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(work_id)；有证账户候选部分UQ(account_id WHERE holds_active_slot)，持久保护包含未封闭未知。未证验证域通过原安装/预期绑定/实际可能账户共享稳定资源防重；无法缩小可能同账户时不并开普通work/请求。确认稳定身份只关联原工作及原已耗，不清计量或复制工作。 |
| 关系与必要索引 | 索引(account_id,holds_active_slot)、(account_id,work_id)、真实需比较/续接可查；FK demand/work/slice采用实际先后不级联；原绑定/工作代次及真实完整集合在A资源位置核。 |
| 创建、更新及清理 | 原合法固定范围首次登记/共享，真实slice推进；原工作可靠终止/失败保G与未决，且旧路径封闭才可释放；不因换Key、时间、会话或预算耗尽直接生成新并行worker。 |

功能与验收：[AC-05](modules/account/SOURCE.md#ac-05) · [AC-06](modules/account/RECONCILIATION.md#ac-06) · [AC-11](modules/account/RECONCILIATION.md#ac-11)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition-slice"></a>

#### account_acquisition_slice — 原有限执行片及持久计量

复用AC-05计量、原比较计数及真实共享边界；不建每GET预算日志。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| slice_id | ID | 必 | 原slice身份 |
| work_id | ID | 必 | 准确原work |
| execution_generation | Ref | 必 | 真实原执行代次 |
| process_epoch | ID | 必 | 原单调时钟域 |
| started_mono | Mono | 必 | 真实slice开始 |
| deadline_mono | Mono | 必 | 原真实单调期限，≤30s；旧epoch未知不恢复 |
| page_attempts | INTEGER | 必；0..8 | 实际获准数据页尝试计，失败/重试/未知保已耗 |
| private_read_attempts | INTEGER | 必；0..12 | 全部实际私有读尝试计，页包含其中 |
| comparison_attempts | INTEGER | 必；0..2 | 实际beginComparisonAttempt可靠登记前计 |
| elapsed_evidence | Evidence | 条件 | 实际累计时间/时限知识，不从重启now补 |
| shared_budget_basis | Evidence | 必；实际新出站需证 | 原真实各共享维度，slice开始已证剩余量及20%下取整累计上界 |
| shared_budget_used | Parts | 必；按原真实维度 | 实际已占及可能占用，未知不退款 |
| old_gap_reservation | Evidence | 条件 | 最早旧G预留至少2页及实际可用/原因 |
| failure_wait_ref | Ref | 条件 | 原实际失败/持久等待头引用，非slice可重置状态 |
| end_evidence | Evidence | 条件 | 原真实到限/等待/终止与未完/旧路径封闭 |
| revision | Rev | 必 | 实际计量与进度修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(slice_id)，同work实际唯一当前执行片由原work指针/代次保护；page_attempts≤private_read_attempts；计量原尝试可靠记录与原页/acquisition关联；≤8/12/2为原候选实际准入计量上限，不能凭异常超限拒存真实已经发生的获取/计量证据。真实违反上限或实际已耗不可证时，在原shared_budget_used、elapsed_evidence、end_evidence及相关原尝试保存真实异常/可能耗用，禁止新出站；不能把已耗截成上限后冒称正常剩余额度。实际物理CHECK须保证合法新登记且不妨碍异常原事实保存，待工程验证。 |
| 关系与必要索引 | 索引(work_id,slice_id)、原当前/代次；页原重试次数按同slice+规范pageRangeKey的实际acquisition唯一尝试核，不复制无限计数历史。等待属于原source head，不随slice终止删除。 |
| 创建、更新及清理 | 新合法slice由原work实际允许时建立，真实期限、预算/计量与原尝试同提交；旧epoch不新出站，不退款未知；终结不等工作/核清完成，原计量/等待/旧G必要证据保留。 |

功能与验收：[AC-05预算](modules/account/SOURCE.md#acquisition-budget) · [AC-06尝试](modules/account/RECONCILIATION.md#comparison-work) · [AC-11](modules/account/RECONCILIATION.md#ac-11)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition-attempt"></a>

#### account_acquisition_attempt — 原私有获取尝试与T-PAGE原结果

可靠READ_HANDOFF原尝试、真实时点、预算及可能在途、原获取回执。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| acquisition_id | ID | 必；不可复用 | 实际获准尝试前固定原身份 |
| work_id | ID | 必 | 准确原合法工作 |
| slice_id | ID | 必 | 本次实际计量片 |
| account_id | ID | 条件 | 真实已证稳定域，未知验证隔离 |
| isolation_ref | Ref | 条件 | 原真实验证隔离域 |
| page_range_key | TEXT | 必 | 完整规范端点/参数/范围/能力语义，不含签名/重试次数/Key尾号 |
| attempt_no | INTEGER | 必；1或2适用页 | 原同slice同页首试/唯一再试 |
| source_head_id | ID | 条件 | 实际来源分区或等待/能力依据 |
| authorization_context | Evidence | 必 | 实际合法原用途、绑定/credential与代次、实际权限/范围、完整原非秘密依据 |
| budget_charge | Evidence | 必 | 真实获准尝试计量、各共享维度及原计量身份 |
| holds_inflight | Bool | 必 | 原已占或可能在途；未知不并开 |
| handoff_knowledge | Enum | 必 | 真实已交接/有证未交接/UNKNOWN分量，非H/Claim |
| request_start_mono | Mono | 条件 | 真实外部获取开始才有，含processEpoch |
| source_request_time | TimeUs | 条件 | 可证真实UTC映射/源请求边界，不代Mono |
| response_evidence | Evidence | 条件 | 实际响应/失败原引用及接收时间；尚无不造空页 |
| save_receipt | Evidence | 条件 | 原T-PAGE可靠观察/覆盖/待交/回执引用或真实失败/未知 |
| closure_evidence | Evidence | 条件 | 实际旧调用/网络/回调/DB路径封闭，晚事实安全接收依据 |
| revision | Rev | 必 | 真实原尝试及结果修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(acquisition_id)；同(slice_id,page_range_key,attempt_no)唯一，页首试+一次再试；同已证真实账户最多一仍占在途（候选条件UQ）；未证STAGED以真实可能共享账户及原资源保护，不把隔离key当第二池。旧未知未封不释放，原acquisition不重出站。 |
| 关系与必要索引 | 索引(work_id,slice_id,acquisition_id)、(slice_id,page_range_key,attempt_no)、(account_id,holds_inflight)；原观察引用真实获取；实际stream接收不计为网络请求，但订阅控制实际获准尝试仍本原工作计量。 |
| 创建、更新及清理 | 原预算及可能在途可靠登记后同调用连续保护才一次READ_HANDOFF；网络门外；T-PAGE原内容与工作进度原子更新，不再扣同一预算；失败/未知/晚响应保原身份，旧代次不推进当前work。安全保留必要获取结果及封闭证据。 |

功能与验收：[AC-01](modules/account/SOURCE.md#ac-01) · [AC-05交接](modules/account/SOURCE.md#read-handoff) · [AC-14](modules/account/SECURITY.md#ac-14) · [AC-18](modules/account/SOURCE.md#ac-18)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-observation"></a>

#### account_observation — 原不可变观察及解释修订

原外部响应/流事件/实际证据，保持安全可复核原值，不是Trading事实或经济账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| observation_id | ID | 必；稳定 | 原ObservationRef身份 |
| source_revision | Rev | 必 | 准确该原观察修订；解释后继不改原原始内容 |
| account_id | ID | 条件 | 有证原稳定账户；未证阶段隔离 |
| isolation_ref | Ref | 条件 | 原STAGED验证/未证来源域 |
| source_head_id | ID | 必 | 真实原来源/能力分区 |
| acquisition_id | ID | 条件 | 实际原网络获取（解释后继引用同原获取），流接收无假acquisition |
| stream_origin | Ref | 条件 | 原流epoch/实际原接收身份及有证源序，和获取互斥原来源形态 |
| original_part_key | TEXT | 必 | 真实原输入内稳定观察/子范围身份；重送不造新事实 |
| raw_content | Evidence | 条件 | 原安全可复核不可变业务正文或真实可读引用；剔除认证材料但保必要无损值、原单位、实际覆盖 |
| raw_revision_ref | Ref | 条件 | 解释后继引用原不可变原始内容/准确修订，不复制/覆盖 |
| source_scope | Range | 必 | 原准确asset/symbol/实际边界及未知分量 |
| source_time_evidence | Evidence | 必 | 实际原业务时间/单位/可能区间及可知时点，缺证有Reason |
| received_at | TimeUs | 条件 | 实际接收时点 |
| request_start_ref | Ref | 条件 | 真实原获取Mono/epoch；解释/落库/ACK不刷新 |
| binding_credential_ref | Ref | 条件 | 原合法交接实际凭据/绑定/能力/适配版本 |
| attribution_operation_ref | Ref | 条件 | 真实解释后继原确认/有证自动归属及实际后继依据 |
| knowledge | Enum | 必 | 真实值/部分/未知/冲突/不可用分量 |
| coverage_impact_ref | Evidence | 条件 | 原已证C/G及实际影响/固定交付子范围 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(observation_id,source_revision)；同一原获取+真实part原始内容身份、或原流epoch+实际接收身份唯一原观察；解释后继按原operation+原观察后继修订唯一，不以同acquisition异内容覆盖。缺原稳定事件身份仅保真实观察与未知，不据此认重复经济。 |
| 关系与必要索引 | 索引(acquisition_id,original_part_key)、(source_head_id,observation_id,source_revision)、(account_id,received_at,observation_id)、真实流域与原解释操作；必要原内容/实际范围不可只存hash。原始业务字段及证据保后端，不暴露敏感报文。 |
| 创建、更新及清理 | T-PAGE原可靠保存/影响/待交；已合法旧Key晚事实可存历史，不刷新新资格；有证隔离身份归属后按同原观察真实后继进入合法交付。原必要观察/源防重及共享引用不随旧周期清理。 |

功能与验收：[AC-01/04](modules/account/SOURCE.md#ac-01) · [AC-07归属](modules/account/RECONCILIATION.md#attribution-resolution) · [AC-19](modules/account/RECONCILIATION.md#ac-19)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-delivery"></a>

#### account_delivery — 原固定目标可靠待交与ACK

AC-01跨提交实际原交付；原接收与运输确认，不是经济应用。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| observation_id | ID | 必 | 准确原观察 |
| source_revision | Rev | 必 | 准确原观察修订 |
| target_owner | Enum | 必 | TRADING或PORTFOLIO，真实固定目标 |
| account_id | ID | 必；有证 | 实际原稳定账户，未知身份隔离不交付 |
| delivery_range | Range | 必 | 实际固定目标完整所需子范围及有证映射 |
| source_flow_ref | ID | 条件 | 真实无Fill原流；不得为未证关联造流 |
| impact_ref | Ref | 必 | 原来源/实际未清影响与相关头 |
| delivery_state | Enum | 必 | 原可靠待交/实际已证接收/ACK及未知分开；不表示核清 |
| accepted_receipt | Evidence | 条件 | 目标实际可靠接收回执、准确范围/修订，不接受客户端声明 |
| ack_receipt | Evidence | 条件 | 原DeliveryKey准确接收/ACK结果知识 |
| ack_at | TimeUs | 条件 | 可靠原ACK实际提交边界，不改源时效 |
| revision | Rev | 必 | 本原交付/ACK修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(observation_id,source_revision,target_owner)，同目标固定实际完整交付范围，不按刷新新立交付。多个真实目标各自分量，ACK仅核完整所需接收范围；旧revision ACK不得更新新revision。 |
| 关系与必要索引 | FK原观察复合键（保实际必要原记录，限制删除）；索引(account_id,target_owner,delivery_state,observation_id,source_revision)及真实未清扫描顺序。目标跨owner原回执安全引用，不读T/P私表。 |
| 创建、更新及清理 | 与原T-PAGE同提交建立；可靠接收后释放锁再原ACK；ACK未知查原key、旧ACK保后继，未证不得结束责任。已确认历史可按真实安全保留范围精简，不删必要防重/引用或重立待交。 |

功能与验收：[AC-01](modules/account/SOURCE.md#ac-01) · [AC-11](modules/account/RECONCILIATION.md#ac-11) · [TR-03/04](modules/trading/FACTS.md#tr-03) · [PF-04](modules/portfolio/ECONOMICS.md#pf-04)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-external-flow"></a>

#### account_external_flow — 真实无Fill来源身份

A原来源归一及原证据后继，P唯一经济应用及授权。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| source_flow_ref | ID | 必；不可复用 | 原真实流稳定内部引用 |
| account_id | ID | 必 | 有证原稳定域 |
| event_namespace | TEXT | 必；有证 | 实际可证规范事件身份域，含必要原命名空间与方向/分区语义 |
| event_identity | TEXT | 必；有证 | 真实无损规范原事件键；完整实际身份与证据可复核，不以hash、金额时间匹配 |
| asset | TEXT | 条件 | 实际原币，未证保Reason |
| signed_quantity | Decimal | 条件 | 真实原币有符号数量，缺证不填0 |
| direction_state | Evidence | 必 | 实际转入/转出、状态PROCESS/SUCCESS/FAILURE及有证后继、Spot实际影响范围 |
| business_boundary | Evidence | 条件 | 真实实际生效时点/顺序、原源单位与证据，不把time当到账证明 |
| source_revision_ref | Ref | 必 | 当前真实原来源/解释修订及准确原观察 |
| relation_evidence | Evidence | 条件 | 真实来源、别名及实际归属证据或未解影响 |
| revision | Rev | 必 | 本原流有证后继修订 |
| impact_ref | Ref | 条件 | 原待交/已存影响；P实际应用回执仅引用 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(source_flow_ref)；UQ(account_id,event_namespace,event_identity)；规范事件键含真实必要身份分量而不含观察/修订/当前归属；多端点别名经下表真实证据归一。未知无完整原身份仅保存观察/G，不产生伪sourceFlowRef。 |
| 关系与必要索引 | 索引(account_id,asset,source_flow_ref)、原源身份；与原观察/交付/后继引用真实关联；不保存P本金/余额/成本第二权威。 |
| 创建、更新及清理 | 真实有证来源建立原ref；PROCESS→SUCCESS/实际更正保持同根；可靠原归属后继与原待交/影响同原事务；不因解绑、交接或旧周期删除重立根，必要防重及来源资格证据继续保留。 |

功能与验收：[AC-04](modules/account/SOURCE.md#private-stream) · [AC-07](modules/account/RECONCILIATION.md#attribution-resolution) · [PF-01/04](modules/portfolio/ECONOMICS.md#pf-01)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-flow-alias"></a>

#### account_flow_alias — 真实流别名关联

同原真实流多端点/实际身份域的唯一映射，防不同原观察形成重复根；非第二流账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必 | 有证稳定账户 |
| alias_namespace | TEXT | 必 | 准确真实端点/事件实际ID域及语义 |
| alias_identity | TEXT | 必 | 实际无损原外部身份；不凭时间金额生成 |
| source_flow_ref | ID | 必 | 准确已证同原真实流 |
| evidence_ref | Evidence | 必 | 实际证明等价的原观察/真实解释引用 |
| revision | Rev | 必 | 真实别名证据/状态修订 |
| conflict_ref | Evidence | 条件 | 实际后继冲突/不适用依据，保原已证历史 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(account_id,alias_namespace,alias_identity)；真实别名一原关联，冲突不后写覆盖；同账户/身份域实际证明才建立或合法更正，旧实际关系保可追溯。 |
| 关系与必要索引 | FK原流（同真实账户复合关系），索引(source_flow_ref)；真实外部源身份命名空间D待验，不能假设不同端点ID等价。 |
| 创建、更新及清理 | 仅实际等价证据充分时保存，随原解释/观察和必要影响可靠提交；未知保原冲突/G，避免双应用；安全保留原不可复用映射及必要更正依据。 |

功能与验收：[AC-04](modules/account/SOURCE.md#ac-04) · [AC-07](modules/account/RECONCILIATION.md#ac-07) · [PF-04](modules/portfolio/ECONOMICS.md#pf-04)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-reconciliation-result"></a>

#### account_reconciliation_result — 原可靠核清结果

AC-06/07原比较固定内容/结果及适用性，历史结论非当前许可。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| result_id | ID | 必；稳定 | 原resultRef |
| result_revision | Rev | 必 | 原可靠结果修订 |
| account_id | ID | 必 | 真实稳定账户 |
| work_id | ID | 条件 | 真实原工作引用 |
| slice_id | ID | 条件 | 原比较计量片 |
| attempt_id | ID | 条件 | 真实原已计量比较尝试；肯定比较必有，不为读/归属/灾后造attempt |
| original_operation_ref | Ref | 条件 | 真实原比较/原发布操作及回执关联 |
| comparison_scope | Range | 必 | 实际PUBLIC_ACCOUNT或准确REAL原scope/symbol、asset/责任、动作、必要集合及未知 |
| local_cut | Evidence | 必；可缺证 | 真实同RR固定本地内容/可靠不可变引用、完整成员及owner依赖；诊断快照不是令牌 |
| external_boundary | Evidence | 必；可缺证 | 原生同边界或可信锚/完整事件桥、实际R/C/G、真实顺序/单位及外部原观察 |
| comparison_version | TEXT | 必 | 实际原比较逻辑版本 |
| dependency_refs | Evidence | 必 | 实际A源/影响/能力、T事实及P经济/消费/资源/成员引用，不能仅hash |
| result_conclusion | Enum | 必 | UNRESOLVED/PARTIALLY_RECONCILED/RECONCILED，准确实际范围 |
| applicability | Parts | 必 | 实际已核准范围/动作、独立缺证/Reason及原保持项；非当前READY |
| checked_at | TimeUs | 条件 | 真实原核查时点 |
| result_effect_at | TimeUs | 条件 | 原结果真实可证业务边界；不以事务开始/查询时点冒充COMMIT或保护发布 |
| freshness_basis | Evidence | 条件 | 原真实requestStart/epoch及最早必要到期，非新读取刷新 |
| receipt_ref | Ref | 条件 | 原比较attempt可靠结果/发布及实际后继引用 |
| currentness_basis | Ref | 条件 | 原发布实际前后影响头及原完整依赖，读时重新核 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(result_id,result_revision)；实际原attempt可靠完成结果唯一（同键复用）；只在原必要证据及同外层可靠发布下肯定。FAILURE_ONLY记录原尝试失败/续接，不用旧输入覆盖新肯定结果。 |
| 关系与必要索引 | 索引(account_id,result_id,result_revision)、(work_id,attempt_id)、真实适用范围/动作及实际必要头引用；按原真实范围匹配，不以最新时间/最大revision证明全账户当前。原差异、候选及证据子关系按准确结果修订。 |
| 创建、更新及清理 | 同一原比较新RC可靠发布或原失败记录；普通读不生成结果；后继保原固定内容/原历史结论及必要依据，真实当前性独立。只为必要当前/引用/原回执及合法保留存储，不建永久全量比较历史。 |

功能与验收：[AC-06/07](modules/account/RECONCILIATION.md#ac-06) · [AC-18/19/20](modules/account/RECONCILIATION.md#ac-19)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-reconciliation-difference"></a>

#### account_reconciliation_difference — 真实差异及原值

原结果内准确差异/已证相等、部分、冲突及归属候选范围。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| difference_id | ID | 必；稳定 | 原differenceRef |
| difference_revision | Rev | 必 | 准确原差异修订 |
| result_id | ID | 必 | 所属原结果 |
| result_revision | Rev | 必 | 实际原结果修订 |
| account_id | ID | 必 | 与原结果同稳定域 |
| subject_ref | Ref | 必 | 真实asset/symbol/责任/原观察/原事实/原经济根或实际未知范围 |
| unit | TEXT | 条件 | 实际原币/数量/责任单位，未证不猜 |
| local_part | Parts | 必 | 真实固定本地实际原值、已应用分量、覆盖/修订/证据 |
| external_part | Parts | 必 | 真实外部原值、同边界/覆盖/证据 |
| difference_value | Decimal | 条件 | 两值及同边界同单位可靠才外部−本地；否则UNKNOWN |
| classification | Enum | 必 | 原MATCHED/EXPLAINED/DIFFERENCE/UNPROVEN/CONFLICT实际知识 |
| candidate_coverage | Evidence | 条件 | 真实可证候选集合及完整性，不能用当前页数量证明唯一 |
| impact_and_reasons | Evidence | 必 | 实际未证范围、限制及原头 |
| explanation_ref | Ref | 条件 | 真实归属确认后继及原效果引用，不改原历史值 |
| availability | Evidence | 条件 | 实际原可读性及合法安全保留/删除知识，不造展示档案 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(difference_id,difference_revision)；原结果内准确原subject/实际差异身份唯一且同账户；不得将每次读的差值当新事实或任填目标。 |
| 关系与必要索引 | FK(result_id,result_revision)，索引(result_id,result_revision,difference_id)、(account_id,difference_id)、实际asset/symbol筛选；原候选/证据按实际修订关联，不默认级联删除当前依赖。 |
| 创建、更新及清理 | 原比较可靠发布时保存准确原差异及实际候选范围；真实有证解释后继保原差异历史/原回执及当前影响，不宣称经济完成；安全删除仅确证旧scope专属无必要引用。 |

功能与验收：[AC-07](modules/account/RECONCILIATION.md#ac-07) · [AC-19](modules/account/RECONCILIATION.md#ac-19)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-attribution-candidate"></a>

#### account_attribution_candidate — 实际可证归属候选

原差异内实际允许选择及证据，非任意金额编辑或审批。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| candidate_id | ID | 必；稳定 | 原candidateRef |
| candidate_revision | Rev | 必 | 原真实候选/证据修订 |
| difference_id | ID | 必 | 原差异 |
| difference_revision | Rev | 必 | 准确原差异修订 |
| account_id | ID | 必 | 同原稳定域 |
| target_owner | Enum | 必 | TRADING或PORTFOLIO |
| actual_target | Ref | 必 | 原真实请求/外部责任/公共未分配/原有流等可支持对象；不造历史授权 |
| original_evidence | Evidence | 必 | 实际可证原事件、允许解释和禁止替代范围 |
| impact_basis | Evidence | 必 | 实际原经济/来源/责任范围与已应用/后继依赖，非填值命令 |
| dependency_refs | Ref | 必 | 实际原头/范围/当前性与原真实候选依据 |
| selection_receipt_ref | Ref | 条件 | 真实已可靠解释的原操作/后继引用（原A operation保存回执） |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(candidate_id,candidate_revision)；同差异修订内真实实际候选身份唯一，不允许只按前端可见候选选任意目标。AUTO_PROVEN实际唯一性/其它合法可能排除，HUMAN_CONFIRMED实际多个合法候选及明确原确认，缺证不开选择。 |
| 关系与必要索引 | FK原差异复合身份；索引(difference_id,difference_revision,candidate_id)、真实原目标及原回执引用；最终锁核差异/候选/原完整集合及真实头，防同时选择冲突。 |
| 创建、更新及清理 | 仅原合法比较/真实证据路径产生；GET/预览不写；最终原归属解释/后继/原影响与原操作同事务。历史候选/详情按必要原引用保留，真实已选证据和后继不能被安全删除误删。 |

功能与验收：[AC-07归属](modules/account/RECONCILIATION.md#attribution-resolution) · [AC-19](modules/account/RECONCILIATION.md#ac-19) · [TR-35](modules/trading/EXECUTION.md#tr-35) · [PF-50](modules/portfolio/ECONOMICS.md#pf-50)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-reconciliation-evidence"></a>

#### account_reconciliation_evidence — 核清原证据有界关联

原结果/差异/候选需要的实际不可变值或可靠引用；仅必要关联，避免大集合复制/无限单行JSON。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| evidence_link_id | ID | 必；稳定 | 实际证据子关系身份 |
| result_id | ID | 必 | 准确原结果 |
| result_revision | Rev | 必 | 原结果修订 |
| difference_ref | Ref | 条件 | 准确原差异复合身份 |
| candidate_ref | Ref | 条件 | 真实候选复合身份（有则核原差异） |
| evidence_kind | Enum | 必 | 真实锚/观察/源范围/原事实/原已应用或实际成员/保护等必要证据类别 |
| original_ref | Ref | 必 | 原owner、实际源/事实/应用/操作身份及修订，或真实原中立证据身份 |
| fixed_part | Evidence | 条件 | 若原引用可变/不可保证保留，保存实际必要不可变原比较内容；不复制原全账 |
| scope_and_boundary | Evidence | 必 | 实际范围、原时点、单位、完整性和缺证 |
| required_retention | Evidence | 条件 | 实际当前/恢复/归属/原防重引用或真实未知保留原因 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(evidence_link_id)；UQ(准确结果修订+原实际差异/候选条件身份+原证据实际子身份)；不可用NULL绕重复，同级关联仅实际归属；固定原内容或可信可读引用必有。 |
| 关系与必要索引 | 按(result_id,result_revision,evidence_link_id)、原差异/候选子关系和original_ref稳定检索；AC-19 evidence分页按真实稳定证据身份；保必要跨owner原引用校验，非跨owner FK/私表访问。 |
| 创建、更新及清理 | 原比较可靠发布/归属后继时保存必要证据关系；有界独立分页不重新计算；原旧scope清理仅实际不再需且无其它责任；不为每次读取、预览或普通比较建立永久证据档案。 |

功能与验收：[AC-06](modules/account/RECONCILIATION.md#ac-06) · [AC-19](modules/account/RECONCILIATION.md#ac-19) · [旧专属清理](modules/account/RECONCILIATION.md#real-reconciliation-cleanup)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-restriction"></a>

#### account_restriction — 原Account独立原因与影响

原来源/身份/秘密/持续混用等真实保护及实际影响；不代T灾后守卫或P风险/S控制。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| reason_id | ID | 必；稳定 | 原准确原因身份 |
| account_id | ID | 条件 | 实际稳定账户；安装/未证验证保护允许无UID |
| installation_or_isolation_ref | Ref | 条件 | 实际安装/数据/隔离域 |
| reason_kind | Enum | 必 | 实际原安全/源/权限/身份/混用等原因，不设全局READY |
| generation | Rev | 必 | 真实原因生效代次；不同于普通证据修订 |
| reason_revision | Rev | 必 | 实际证据/原因范围后继修订 |
| affected_scope | Range | 必 | 真实公共/asset/symbol/原责任/运行可能影响及未知边界 |
| action_effect | Parts | 必 | 准确限制动作；持续混用仅相关新自动BUY，其他保护独立 |
| evidence_ref | Evidence | 必 | 真实原观察/事实/关系/缺证及实际判据 |
| first_proven_at | TimeUs | 条件 | 原首次有证事实边界 |
| last_proven_at | TimeUs | 条件 | 最近实际有证事实边界，不用刷新延长 |
| stop_evidence | Evidence | 条件 | 实际混用停止/其它原因自身真实解除依据，停止非自动解除 |
| current_impact_ref | Ref | 必 | 实际发布/影响头及真实缺证 |
| original_effect_ref | Ref | 条件 | 原可靠原因生效/真实后继及独立解除回执引用 |
| knowledge | Enum | 必 | 真实有证/未证范围或已证解决（仅自身实际允许路径） |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(reason_id)；准确原原因身份和真实作用域/代次唯一，不能因Key/来源/窗口新造同原因逃限制；实际后继证据及真实新代次独立。持续混用原因即使停止仍保公共及其他运行未确认，不用单行resolved清全账户。 |
| 关系与必要索引 | 索引(account_id,reason_kind,reason_id)、真实安装/隔离范围、实际受影响资源头；混用按下表准确scope+代次核解除；N3仅真实比较/保护发布，原其他owner原因仅引用。 |
| 创建、更新及清理 | 原可靠实际来源/核清/保护事务建立或更新、真实发布即时限制依赖；仅其原真实解除条件及本人确认（适用）更新，不因ACK、读成功、换钥、结束/清理自动清原因；未知范围保守。 |

功能与验收：[AC-10](modules/account/RECONCILIATION.md#ac-10) · [AC-11](modules/account/RECONCILIATION.md#ac-11) · [AC-20](modules/account/RECONCILIATION.md#ac-20)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-mixing-release"></a>

#### account_mixing_release — 原逐运行混用解除证明

AC-10/ST-22原逐运行实际解除、原因生效代次及可证作用范围；复用A原操作分量回执。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| release_id | ID | 必 | 真实原解除分量稳定身份 |
| account_id | ID | 必 | 原稳定账户及实际环境 |
| purpose | Enum | 必；REAL | 仅实际REAL |
| business_run_id | ID | 必 | 准确原实际运行 |
| symbol | TEXT | 必 | 真实原scope对应symbol |
| reason_id | ID | 必 | 原持续混用原因 |
| reason_generation | Rev | 必 | 准确原原因生效代次 |
| reason_revision | Rev | 必 | 当次真实锁核的证据修订 |
| confirmed_range | Range | 必 | 实际已确认且可证的准确作用范围，不覆盖其他运行 |
| stop_and_reconciliation_refs | Evidence | 必 | 原可靠停止、相关核清及真实当前性依据 |
| control_confirmation_ref | Evidence | 必 | 原ST-22准确本人确认及独立控制/其它保护真实核验引用 |
| owner_dependency_refs | Evidence | 必 | 原P经济/影响/消费及真实T影响证明和实际完整成员 |
| operation_ref | Ref | 必 | 原S CONTROL_RESUME操作及A可靠分量回执 |
| impact_revision_ref | Ref | 必 | 原实际影响前后修订及发布证据 |
| effect_at | TimeUs | 条件 | 原解除真实可证业务边界；外层提交与实际发布知识独立，不能在提交前伪造完成时点 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(release_id)；UQ(准确稳定账户,REAL scope,symbol,reason_id,reason_generation,规范实际确认范围)；相同真实原解除作用只一次；同一原因代次/范围如后继证据使旧确认不适用，只有原四条件及新的准确本人确认实际成立才可靠更新同一作用域的原解除证明，原operation及其真实历史回执保留。新原因代次为独立键，不能凭旧回执或另键扩大/重清。 |
| 关系与必要索引 | 索引(account_id,business_run_id,reason_id,reason_generation)、(reason_id,reason_generation)、operation_ref；FK原A原因实际身份，跨P/S原scope用真实公开证据。无活动运行不造解除行。 |
| 创建、更新及清理 | 仅原ST-22经P实际同库事务已核四条件，在已持A前序保护下写原解除分量与影响/原回执，外层可靠提交及实际发布前内部暂定。混用-only不改S主控制、普通门或P风险；新原因/新run不继承旧解除；保历史必要证明。 |

功能与验收：[AC-10解除](modules/account/RECONCILIATION.md#mixing-release) · [P参与](modules/portfolio/CAPITAL.md#mixing-recovery-participation) · [ST-22实际增补](modules/strategy/CONTROL.md#st-21-22-mixing-recovery)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---


<a id="account-relationships"></a>

### P03 §3. Account 局部关系及文件边界

```mermaid
erDiagram
  account_identity ||--o{ account_binding : identifies
  account_secret_store ||--o{ account_credential : holds_ref
  account_identity o|--o{ account_credential : proved_owner
  account_binding o|--o{ account_credential : actual_relation
  account_identity o|--o{ account_operation : original_domain
  account_identity o|--o{ account_source_head : source_scope
  account_source_head ||--o{ account_source_coverage : R_C_G
  account_identity o|--o{ account_acquisition_work : actual_owner
  account_acquisition_work o|--o{ account_acquisition_demand : joins
  account_acquisition_work ||--o{ account_acquisition_slice : slices
  account_acquisition_slice ||--o{ account_acquisition_attempt : attempts
  account_source_head ||--o{ account_observation : source
  account_acquisition_attempt o|--o{ account_observation : observed
  account_observation ||--o{ account_delivery : fixed_target
  account_identity ||--o{ account_external_flow : source_identity
  account_external_flow ||--o{ account_flow_alias : proved_alias
  account_identity ||--o{ account_reconciliation_result : scopes
  account_reconciliation_result ||--o{ account_reconciliation_difference : differences
  account_reconciliation_difference ||--o{ account_attribution_candidate : candidates
  account_reconciliation_result ||--o{ account_reconciliation_evidence : evidence
  account_identity o|--o{ account_restriction : affects
  account_restriction ||--o{ account_mixing_release : exact_scope
```

图为实际逻辑关系（观察及结果/差异/候选引用均含准确修订），非物理FK/删除级联。未知STAGED关联用原隔离域（未证账户没有identity行）；源等待可有实际无账户共享维度，待交必须有证真实稳定身份。候选原operation是实际阶段/回执关联，并非根表；所有原引用在对应表逐项核。同owner准确复合引用优先，跨owner只经实际公开契约和可靠原引用；原外部流→P原EXTERNAL_FLOW、A交付→T归并→P经济应用、原混用解除→S本人原回执均不造新owner或反向依赖。T/P的实际表和全局核心ER由MIG-2/3另行核定。

#### 秘密文件与DB的独立可靠边界

[AC-08](modules/account/SECURITY.md#ac-08)为唯一协议，数据设计只承接非秘密引用与原阶段。固定后端受控 `secrets/master.key` 与 `secrets/items/<credentialRef>.enc`；真实安装/store/data身份、原预期keyId、认证格式版本/算法、ref/不可变credentialRevision/stageOperationId及exchange/environment与实际文件一致。master实际32字节；QSPCRED1版本1/算法1、全新安全随机12字节nonce、128位tag、完整64KiB上限及原真实GCM每key认证加密调用2^32边界；文件头/AAD/密文/原秘密内容按原格式，不把nonce/ciphertext/tag或Key/Secret/明文hash复制到PG。候选表内key_id为master非秘密关联摘要，不替代文件认证，不向浏览器暴露。实际文件安全引用只能在受控后端使用；真实路径/权限/权限等价性、安全目录句柄、CREATE_NEW、可靠无覆盖发布、文件及父目录同步、认证回读须工程验证。无新增随机IV持久账本/计量方案、自动换主密钥或秘密平台。

| 原阶段 | 持久事实 / 实际保护 |
| --- | --- |
| 首次master | 原可信空存储及唯一FileLock；门外生成实际候选master及keyId，释放文件互斥后以短事务可靠登记A操作+store的预期keyId/执行代次（尚非可用master）；再按原固定候选与真实准入在门外受控无覆盖发布/同步/回读；新短事务存真实master技术结果。候选字节丢失不得以新master冒充原操作；仅原明确失败、真实空及旧路径封闭才可合法重启原首次流程。 |
| STAGE | 原operation可靠预留唯一ref/revision与文件准入；门外按原格式安全密文发布、同步及认证回读；新RC原credential STAGED、原认证引用、影响和原回执同提交。未成不创建STAGED、CURRENT或普通READ；文件可靠但DB未知只核原键/原文件，不重复加密。 |
| 停用与删除 | 原可靠撤使用/发布资格及相关栅栏/影响/原停用阶段先成；门外真实旧发布/迟到DB路径封闭及在途I/O结束，准确文件删除/目录同步/实际可访问缺失证据；新RC原删除结果及历史ref/原回执。原deleteOperationId唯一，停用阶段非第二次本人操作，不要求先清旧单。 |
| 未知与备份 | 文件与DB不声称跨系统ACID；未证实际路径/文件或旧执行者则保未知、拒新取用。维护停机一致备份按SYSTEM及AC-08原manifest/权限，恢复不自动重建master、旧身份或授权；灾后先禁发撤。 |

<a id="account-transactions"></a>

### P03 §4. Account 数据操作与联合原子集合

以下是对[原DATABASE事务骨架](#transactions)的MIG-1新增定位。各功能真实业务步骤仍为唯一主定义。门外准备（含必要全量准确集合的有界读取）→真实共同全序新RC→可靠提交及实际保护发布→门外后续工作；网络及文件在门外。没有额外协调服务/异步补提交来替代原子性。表名为本稿候选，原操作回执及相关成员/头按真实必要范围写入，未发生字段不机械重写。P/T/S参与事务以原功能证据为准，MIG-3联合数据最终对齐。

| 原功能/边界 | 真实读取/锁核 | 同一实际可靠写入集合及独立后续 |
| --- | --- | --- |
| AC-08/13 master/STAGE各阶段 | 原operation、实际store/绑定/准入、真实执行代次/原ref；门外文件互斥实际认证/发布 | 预期/预留原operation/store独立可靠阶段；文件非DB；最终STAGED=credential+原操作/影响/必要头。阶段未知保原键/关闭证据，不将文件存在当成功。 |
| AC-02/14有限验证 | 原STAGED、真实授权/原身份/来源/共享预算及工作代次 | 原demand/work/slice/acquisition按AC-05；原可靠观察/C/G/能力/影响/待交与实际VerificationReceipt及原验证修订/工作结果相符；未证身份隔离。可靠部分验证不是通过。 |
| AC-03实际只读/材料/锁核 | 当前实际identity/binding/credential、source_head/真实观察、适用N3及原因/实际时效 | A无普通材料写、无签名/Permit记录；T-CLAIM及H由T；材料门外短期内存，本次最终短核A头及真实时钟。 |
| AC-09/TR-33/34绑定/换钥/解绑 | T实际同RR门外准备→原操作/scope→A锁身份/存储/绑定/credential/来源/完整影响→T/P原完整实际集合 | 同一外层新RC A原绑定/指针、旧准入/相关修订/工作封口/影响、原可靠回执；不写P/S/T经济/控制。解绑仅实际完整退出有证，停用/缺READ不等解绑。 |
| AC-15停用 | 原本人准确目标/关系/实际范围或保守未知；A原使用/发布及工作准入 | 同一A可靠事务撤资格、原binding/credential/相关work/执行栅栏、影响头及原回执；不要求T/P全清。真实发布先于新READ_HANDOFF/H，合法旧交接在先保责任。 |
| AC-16删除 | 原deleteOperationId、已可靠停用阶段/全部旧文件路径真实封闭 | 原停用阶段先可靠，门外真实文件删除/目录同步/核缺失，新RC原credential文件知识及原操作回执；不删历史身份/原责任/master。 |
| AC-05/17需求登记 | 原demand/operation完整规范内容、实际合法域、原work/真实R/C/G及相容性 | 同一原A事务需求登记/实际共享关联/固定有限work与原回执（本人AC-17同原operation）；尚未可靠登记不报APPLIED。 |
| AC-05 READ_HANDOFF | 真实原work/slice/代次、原授权、源头、期限、单在途、实际页/读/共享预算及等待；共同门→limiter | 实际原acquisition唯一尝试、slice计量及可能在途/原工作保护同事务；可靠连续同调用才交接一次。旧epoch/未知预算、未封旧路径不另出站。 |
| AC-01/04/05 T-PAGE | 原获取/流身份/合法晚响应、原规范内容/实际源能力/真实范围与头 | 原观察及实际可靠内容、C增量/G/续接、固定目标delivery、source/impact头、必要有证流/别名及原获取回执、work/slice进度同提交；失败不造空页，计量不重复扣。旧执行代次晚事实不推进当前资格。 |
| AC-01 ACK | 目标可靠接收回执、实际原观察/修订/目标完整范围 | 只更新准确delivery原ACK及原回执/必要影响；释放目标事务后独立ACK，不能清后继/其他目标/G或经济pending。 |
| AC-06比较attempt | 已有真实合法work/slice、原比较operation/实际计量/代次/期限 | 原attempt唯一身份及原operation登记/回执、slice实际计数+1同事务；只读readComparisonWork不计，不为补范围/预览造attempt。 |
| AC-06/07比较发布 | 真实同RR本地截面及实际外部同逻辑边界，锁外纯比较；最终原全序A→T→P短核真实完整成员及头/期限 | A原result/difference/candidate/evidence/必要restriction及影响、原attempt结局/计量/续接/回执同外层可靠提交。FAILURE_ONLY只记原失败/续接不覆盖肯定结论。 |
| AC-07/19 E03原A观察/无Fill归属 | 原实际候选完整性/原目标与证据、原操作、A→适用T/P及末端原root | A原归属解释/后继sourceRevision、固定目标delivery及实际影响、原操作/回执；引用原真实获取及原始内容，不能造新acquisitionId/原流/Fill或C增量。实际应用与ACK后续独立。 |
| AC-07/19 E03直接T事实 | 真实无A观察的原T可靠事实、A原解释与实际目标及当前性 | A真实解释/影响与原回执+T原归并/事实待交+P实际影响登记同一外层事务；无假观察/ACK，无第二运输责任；不能独立成功。 |
| AC-10/ST-22混用解除 | 原S本人操作/scope/control→A原因/代次/停止/核清及真实范围锁→P真实经济/消费及可证T影响、四条件 | A逐scope解除证明及实际影响、A原分量回执+S原可靠控制/必要事件/原回执同事务；仅混用效果不改控制代次、方向、普通门或P风险，其他运行/新代次仍受限。 |
| AC-11/20恢复与灾后 | 各owner原持久证据/同RR准备/新RC短核真实必要集合、源与文件及旧路径；真实外部边界独立 | A仅已有真实证据/准确原合法工作或保护续接；AC-20 DISASTER_RELEASE_PREPARE/CHECK不写独立A解除回执或清原原因。T真实守卫及TR-36原解除决定/发布独立；未证保持禁写。 |
| TR-26/PF-45的A旧专属清理 | 原可靠ENDED、准确旧scope专属可删集合，A前序锁及全部当前原共享引用/待交/来源/安全实际保护，再T/P短核 | 同一外层可靠事务只删确证可删旧专属核对明细/必要安全承接与A分量回执；源/账户/工作/覆盖/混用/实际防重保留，未知保原记录，禁止cascade破坏公共责任。 |
| AC-12/18/19/21 GET/HEAD/SSE | 实际准确目标、访问及只读短RR或有证等价，分页/实际来源与历史可用性分开 | A业务写0，取证/解密/恢复/新work/清理0。SSE临时游标/队列无持久表；原可靠结果读取不重开观察预算。 |

#### 4.1 实际稳定资源及有界读取

A资源位置按实际稳定安装/存储、稳定账户、绑定/credential、source分区及工作/原观察、实际影响/核清/原因等本次完整必要资源确定稳定顺序；不能把本表排列当全程序新的业务全序。原操作排他和前序scope/control在A之前；同层稳定键排序须按本次所有实际资源可证固定，涉及新成员/范围、未证身份或需补前序则退出重取。对于无现存原identity/绑定/工作行，依实际原安装/稳定源资源、共同门及必要DB唯一/封闭证据序列化，不以查无/SELECT FOR UPDATE空行提供保护。实际未知阶段保资格占用/可能在途；条件唯一仅约束持久结构，不证明网络路径已封闭或对外实际效果。

AC-01/05/06内部分页默认100/最大200；AC-12/18/19 HTTP默认/上限100，原AC-21/共同SSE每连接≤128条且≤256KiB及全局总量。按实际原稳定ID/复合键、真实scope/修订/筛选keyset，单页真实一致；未知非区间G单列；不靠分页全集证明最终安全。能力/余额/费用/原观察读取批量取实际必要引用，无N+1；普通概览不加载全原观察或历史比较。原获取8页/12读/30s、单次≤min(5s,剩余)、16端点范围/24h、旧G预留2页、实际已知IP剩余20%每slice累计及每次复核、同页一次再试、1/2/4/8/16/32/60s真实等待及每slice最多2比较尝试不改。持久表不会自动证明真实时限、共享限流或出站线性化；源/身份/实际保护不足时禁止依赖新动作。

<a id="account-data-coverage"></a>

### P03 §5. 21项实际功能数据落点与验收导航

下表只做真实表级导航，不重复写2,194项或新增功能验收。Account 21/559全部原用例与实际V/X引用保留，原P/T/S及P02联合验收独立。正式合入时按实际表锚点建立反向链接，并按MIG-2/3跨owner原关系定向核实，当前不修改原模块正文。

| 功能 | 实际候选表/原数据落点 | 原责任 |
| --- | --- | --- |
| [AC-01](modules/account/SOURCE.md#ac-01) | [account_source_head](#table-account-source-head)、[account_observation](#table-account-observation)、[account_source_coverage](#table-account-source-coverage)、[account_acquisition_attempt](#table-account-acquisition-attempt)、[account_delivery](#table-account-delivery) | T-PAGE、固定目标和原ACK；旧修订不清新 |
| [AC-02](modules/account/SECURITY.md#ac-02) | [account_identity](#table-account-identity)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation)、[account_observation](#table-account-observation)、[account_source_head](#table-account-source-head) | 稳定身份、验证原结果、原能力/影响独立 |
| [AC-03](modules/account/SECURITY.md#ac-03) | [account_identity](#table-account-identity)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_source_head](#table-account-source-head)、[account_observation](#table-account-observation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction) | 精确真实执行依据；无材料表/许可写 |
| [AC-04](modules/account/SOURCE.md#ac-04) | [account_source_head](#table-account-source-head)、[account_source_coverage](#table-account-source-coverage)、[account_observation](#table-account-observation)、[account_external_flow](#table-account-external-flow)、[account_flow_alias](#table-account-flow-alias)、[account_delivery](#table-account-delivery) | 实际来源能力、R/C/G及真实流身份 |
| [AC-05](modules/account/SOURCE.md#ac-05) | [account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_acquisition_attempt](#table-account-acquisition-attempt)、[account_source_head](#table-account-source-head)、[account_source_coverage](#table-account-source-coverage)、[account_operation](#table-account-operation) | 原单work/单在途/计量/读取交接 |
| [AC-06](modules/account/RECONCILIATION.md#ac-06) | [account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_operation](#table-account-operation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_reconciliation_evidence](#table-account-reconciliation-evidence)、[account_observation](#table-account-observation) | 比较尝试、同RR本地及外部边界、锁外纯比较 |
| [AC-07](modules/account/RECONCILIATION.md#ac-07) | [account_reconciliation_result](#table-account-reconciliation-result)、[account_reconciliation_difference](#table-account-reconciliation-difference)、[account_attribution_candidate](#table-account-attribution-candidate)、[account_reconciliation_evidence](#table-account-reconciliation-evidence)、[account_operation](#table-account-operation)、[account_restriction](#table-account-restriction)、[account_observation](#table-account-observation)、[account_delivery](#table-account-delivery) | 可靠发布/原解释、同根后继及原回执 |
| [AC-08](modules/account/SECURITY.md#ac-08) | [account_secret_store](#table-account-secret-store)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation) | 认证文件和DB独立可靠阶段、原栅栏与不可复用ref |
| [AC-09](modules/account/SECURITY.md#ac-09) | [account_binding](#table-account-binding)、[account_identity](#table-account-identity)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation)、[account_source_head](#table-account-source-head)、[account_acquisition_work](#table-account-acquisition-work)、[account_restriction](#table-account-restriction) | 可信绑定/换钥/停用/解绑及独立原安全结果 |
| [AC-10](modules/account/RECONCILIATION.md#ac-10) | [account_restriction](#table-account-restriction)、[account_mixing_release](#table-account-mixing-release)、[account_operation](#table-account-operation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_source_head](#table-account-source-head) | 原因/代次/逐scope真实解除及四条件 |
| [AC-11](modules/account/RECONCILIATION.md#ac-11) | [account_operation](#table-account-operation)、[account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_delivery](#table-account-delivery)、[account_source_head](#table-account-source-head)、[account_restriction](#table-account-restriction)、[account_secret_store](#table-account-secret-store)、[account_reconciliation_result](#table-account-reconciliation-result) | 复用各实际原对象恢复，无第二恢复平台 |
| [AC-12](modules/account/SECURITY.md#ac-12) | [account_operation](#table-account-operation)、[account_secret_store](#table-account-secret-store)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_identity](#table-account-identity) | 原安全非秘密查询及原结果 |
| [AC-13](modules/account/SECURITY.md#ac-13) | [account_operation](#table-account-operation)、[account_secret_store](#table-account-secret-store)、[account_credential](#table-account-credential) | 唯一原stage键、预留、文件及STAGED |
| [AC-14](modules/account/SECURITY.md#ac-14) | [account_operation](#table-account-operation)、[account_credential](#table-account-credential)、[account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work)、[account_observation](#table-account-observation)、[account_source_head](#table-account-source-head)、[account_identity](#table-account-identity) | 有限验证登记、隔离/实际证据及原验证回执 |
| [AC-15](modules/account/SECURITY.md#ac-15) | [account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation)、[account_source_head](#table-account-source-head)、[account_acquisition_work](#table-account-acquisition-work)、[account_restriction](#table-account-restriction) | 可靠撤资格与实际发布、保原责任 |
| [AC-16](modules/account/SECURITY.md#ac-16) | [account_operation](#table-account-operation)、[account_credential](#table-account-credential)、[account_secret_store](#table-account-secret-store) | 同一删除操作与原停用阶段、真实文件缺失知识 |
| [AC-17](modules/account/SOURCE.md#ac-17) | [account_operation](#table-account-operation)、[account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work) | 本人原需求登记/共享及可靠回执 |
| [AC-18](modules/account/SOURCE.md#ac-18) | [account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_acquisition_attempt](#table-account-acquisition-attempt)、[account_source_coverage](#table-account-source-coverage)、[account_delivery](#table-account-delivery)、[account_reconciliation_result](#table-account-reconciliation-result) | 概览/实际进度与真实原结果独立 |
| [AC-19](modules/account/RECONCILIATION.md#ac-19) | [account_reconciliation_difference](#table-account-reconciliation-difference)、[account_attribution_candidate](#table-account-attribution-candidate)、[account_reconciliation_evidence](#table-account-reconciliation-evidence)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_operation](#table-account-operation)、[account_observation](#table-account-observation)、[account_delivery](#table-account-delivery) | 原差异/证据/候选/确认回执与原后继 |
| [AC-20](modules/account/RECONCILIATION.md#ac-20) | [account_identity](#table-account-identity)、[account_secret_store](#table-account-secret-store)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_source_head](#table-account-source-head)、[account_source_coverage](#table-account-source-coverage)、[account_acquisition_attempt](#table-account-acquisition-attempt)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction) | 真实已有A证据及保护；无A第二灾后决定 |
| [AC-21](modules/account/SOURCE.md#ac-21) | [account_source_head](#table-account-source-head)、[account_operation](#table-account-operation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction)、[account_binding](#table-account-binding)、[account_acquisition_work](#table-account-acquisition-work) | 既有owner变化提示，无持久SSE或新业务写 |

<a id="mig1-closure"></a>

### P03 §6. Account 轻量化约束及开放责任

> 以下原NOTE及轻量化、数据约束继续有效；其中已完成的批次编制、候选和授权停点为历史。工程责任仍开放，实际状态见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

#### 6.1 C类组织及真实边界

本批不预设最终表数。表级候选取实际原逻辑需要，允许同owner等价物理合并/拆分，只要原身份/精度/唯一/原子集合/有界访问/必要保留及防重不减。避免新验证表、比较尝试表、原阶段任务表、全账户统一状态镜像、每GET永久预算账、每事件全量历史、永久SSE账本、独立防回退账本、重复资金账/全局操作日志、预览/临时锁表、第二签名/恢复平台。显式字段只提取实际查找、键约束、关系及可靠状态；复用原固定不可变值/可靠引用，原证据未能可靠复用时保实际必要内容，不以hash代替。

本批选择的Account内部表名、字段及候选类型、同owner索引/原键表达属C类；对真实同账户/未知STAGED、原操作同键异内容、原文件不可复用、原精确键及实际边界只落实已确认规则，不变更安全/经济或产品选择。实际需要改变原单绑定/单work、保留或安全设计时须另获A/B授权。无新增实质A/B选择。本稿不宣称物理DDL一定等价实现，实际来源能力及稳定外部ID域、PG同库传播/唯一约束/锁核/故障及OS/文件/真实资源仍D待验。B-01～05、B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、J06-5-N02、E05-N04和所有旧NOTE不关闭。

#### 6.2 本批保护范围与前置落点

MIG-PRE-N01～08全部继承：本稿共同身份/精度/原键及A逐表和实际事务覆盖N01～03；N04 J04方案B（原H转换的已确认替换）、N05 J08～J10正式Strategy公开及共同接缝、N06页面及DTO/SSE资源、N07正式路径/导航、N08原验收及后续审核边界均保为后续相应批责任，不提前修改已验收P02或正式DATABASE。P03原109功能2194验收、84HTTP、12组71方法；Account21功能559验收14HTTP/4组26方法；原P02 81功能539验收、69详细场景/52NOTE、V-01～20、X-01～31、R01～R10、B/N/SEC、UX/PERF/SEAM/OPT、J01～J10全部已认可合同及J10-6-N01～03/J10-N01～02/P03-N01～02保持；原H方案B、固定S/H01/H02/PF-32方案A、J09 A-01～03及J09-4 A-01、J10-5 B01方案A、targetCapacity实际表示/历史兼容保持。全部工程NOT_EXECUTED。MIG-2/3需以本稿共同键和候选A关系对齐P/T及联合原子集合，MIG-4/5及Codex另授权。

| 新NOTE | 必须保留的实际责任 |
| --- | --- |
| MIG-1-N01 | 稳定账户/未证隔离、单绑定/单当前Key、原stage/文件技术身份、原获取/work/单在途与实际PG约束和门内连续发布须实证；原文件/OS/秘密、来源与真实权限仍D待验，不改既定安全选择。 |
| MIG-1-N02 | 原SourceScope/R/C/G、真实流别名、原观察修订/固定目标ACK、核清真实边界与原解释/作用范围/安全保留、混用逐运行原原因代次及实际原回执；MIG-2/3核实际P/T表及跨owner复合身份、完整原子集合和无反向依赖。未证保责任/E05-N04，不建第二权威。 |
| MIG-1-N03 | 候选表和字段/索引不等物理DDL、接口/来源/资源性能验证或正式迁移；MIG-2～5按独立授权完成真实合入、原验收语义及完整路径自检，独立Codex审核及Human设计验收另获授权。 |

原编制、自检与历史授权记录见[固定历史](https://github.com/ddqqbb/qsp/blob/c514e3177955b9b0c743d89d83672e7038ea97ee/docs/03-DATABASE.md#L1947-L1967)；现行状态见[WORKFLOW](06-WORKFLOW.md#checkpoint)。


---

<a id="portfolio-data"></a>
<a id="portfolio-candidates"></a>

### P03 §7. Portfolio 逐表详细设计

> 原MIG-2历史编制题注（当时DOCS_ONLY；现行DATABASE已正式合入并获整体设计验收，物理DDL及工程仍NOT_EXECUTED） · 固定父基线 8fd80487（历史出处：`ddqqbb/qsp@8fd80487ae444c0dc6e3f1fcf8fcf88083c99398`），Tree 6979ac1acef526f76f76237e86548c6731b1ca52。Human已认可MIG-1及MIG-1-N01～03，正式认可MIG-2前置PASS_WITH_NOTES、MIG-2-PRE-N01～08、八组数据责任、C类轻量化及两文件白名单。Portfolio 51功能770验收、27HTTP含2SSE、6组28方法，见[实际目录](modules/portfolio/README.md#functions)。P03原109功能2194验收84HTTP含5SSE/12组71方法及P01/P02保持。本节仅后续正式DATABASE合入准备，不覆盖原业务合同，不执行DDL/代码/真实账户；MIG-3/4/5、Codex、P04/P05另授权。

#### 7.1 共用表示及组织

继承[共同语义](#p03-common-data)、[正式候选格式](#table-design)。scope=(purpose,business_run_id)，symbol为原核对条件；真实稳定账户沿A有证域，公共不造run，模拟不引用真实账户/公共BNB/真实Claim。P04模拟生命周期及整体历史删除按本库P04详细主定义与P04-A01实际安全保留。字段必填/条件/可空及类型沿1.2；Integer为精确整数候选（计数、ordinal、容量、微秒时长依实际允许0/正值；不是Rev或UTC时点），物理位宽D待验。键中的scope及类型化Ref须提取真实必要可检索列，不以任意JSON/hash充唯一性。已知零、未证、不适用独立；不以字段简化拒真实异常。

当前实际资产/归属和原已应用分量同事务，A观察独立；P不反查T/S/A私表。历史原receipt/effect只保存实际必要可靠结果、原前序及差额，不另加到账。以下是C类物理候选，合并/拆分须有证保全部键/条件/完整集合/原子及留存，不预设最终表数。

| 候选表 | 中文含义 | 真实用途 |
| --- | --- | --- |
| [portfolio_real_active_head](#table-portfolio-real-active-head) | REAL稳定活动资格 | 稳定账户与symbol的唯一活动资格及空闲边界，不另建资格历史平台。 |
| [portfolio_real_cycle](#table-portfolio-real-cycle) | REAL周期及原可靠生命周期 | P唯一REAL周期权威；S主控制、T真实出口独立。 |
| [portfolio_public_capital](#table-portfolio-public-capital) | 稳定账户公共资本头 | 共享P资本资源及实际局部头，资产数量由归属分量表达，不复制第二钱包。 |
| [portfolio_capital](#table-portfolio-capital) | 独立运行资本、现金分类及未来设置 | 每准确scope的资本资源；M/Q由ownership表达，名义本金与现金分类分别。 |
| [portfolio_asset_ownership](#table-portfolio-asset-ownership) | 实际资产归属分量 | P已应用数量与A真实观察独立；公共未分配/公共BNB/运行/未证归属分别。 |
| [portfolio_funding_source](#table-portfolio-funding-source) | 原来源及实际资格 | 真实USDT来源、原类别及剩余资格，不另立资金额度账。 |
| [portfolio_funding_allocation](#table-portfolio-funding-allocation) | 原认领、释放及来源承接关系 | 实际多来源/部分认领的原关系，不是第二资金流。 |
| [portfolio_reservation](#table-portfolio-reservation) | 原请求唯一预占 | 一笔原request一份原责任，跨公共交接不换ID。 |
| [portfolio_reservation_component](#table-portfolio-reservation-component) | 实际资源分量及独立固定R | 多asset/用途实际分量，真实消费与E05固定控制独立。 |
| [portfolio_liability](#table-portfolio-liability) | 独立实际未反映负担 | 有证尚未反映的真实负担，独立D只计未被L/R覆盖部分。 |
| [portfolio_application](#table-portfolio-application) | 五类原经济根及应用头 | 真实唯一原根，不复制T事实或依当前scope生成。 |
| [portfolio_application_component](#table-portfolio-application-component) | 当前可信目标与原已应用分量 | 稳定ComponentKey下的原目标及应用；纯计算功能仅取已有依据，不产生新持久分量。 |
| [portfolio_economic_receipt](#table-portfolio-economic-receipt) | 准确原接收、应用及消费回执 | 按准确原交付/原操作和实际依赖查询；根未定位时仍可承接真实未解责任。 |
| [portfolio_application_effect](#table-portfolio-application-effect) | 原回执必要实际效果及前序 | 必要历史前后值/更正依据；不保存每次重送或全量版本。 |
| [portfolio_pending_impact](#table-portfolio-pending-impact) | 原待应用影响及依赖范围 | 原T事实先登记P影响，可未定位root，非全局READY。 |
| [portfolio_logical_buy](#table-portfolio-logical-buy) | 原逻辑买入、冻结B及容量 | 每原logicalBuy唯一容量及人工锁权威。 |
| [portfolio_share](#table-portfolio-share) | 实际份额与精确经济basis | 原份额Q/双成本/W，S唯一当前绑定、H及止损。 |
| [portfolio_share_allocation](#table-portfolio-share-allocation) | 实际原买入/退出分配及前序 | 真实分配子身份及守恒关系，实际数量金额复用原经济分量。 |
| [portfolio_funding_flow](#table-portfolio-funding-flow) | 运行合法资金流及流前锚 | 原合法AUTHORIZATION_FLOW，外部流/初始基线/END交接不重复作F。 |
| [portfolio_nav_state](#table-portfolio-nav-state) | 独立NAV当前状态 | 实际独立NAV和可信峰值/回撤依据，非S追踪H或完整净收益。 |
| [portfolio_nav_observation](#table-portfolio-nav-observation) | 必要实际NAV观察及可靠替代依据 | 原实际观察/流边界、必要更正前序，不强制每轮曲线或全行情快照。 |
| [portfolio_risk_state](#table-portfolio-risk-state) | 总NAV回撤配置及独立锁存 | 仅原NAV回撤风险，不复活四项已取消风控。 |
| [portfolio_operation](#table-portfolio-operation) | P原操作及真实参与分量回执 | P自有原命令及真实跨owner参与，不另建全局操作平台。 |
| [portfolio_end_snapshot](#table-portfolio-end-snapshot) | 不可变交还前E04摘要 | 真实一次冻结；不复制逐份额全量，不作当前公共账。 |
| [portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 期初/期末账户真实观察参考 | R01/E04多资产观察摘要，不是P运行经济或A全响应镜像。 |

选表依据：稳定键与周期历史独立，公共/运行资本为实际共享保护资源，归属用单一资产分量；来源/认领多对多；原reservation头与多asset分量；独立实际负担与未定位影响区别；根/当前分量/精确原回执/必要效果支持真实前序与安全留存；logicalBuy/share/allocation身份不同，分配金额复用原component；NAV当前、真实观察、合法流锚及风险独立；原操作参与和不可变摘要/多资产参考有各自生命周期。无按接口、纯计算或展示对象建表。

<a id="table-portfolio-real-active-head"></a>

#### portfolio_real_active_head — REAL稳定活动资格

稳定账户与symbol的唯一活动资格及空闲边界，不另建资格历史平台。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必；有证 | A稳定账户，不随Key变化 |
| symbol | TEXT | 必 | 实际固定symbol |
| owner_run_id | ID | 条件 | 真实活动REAL scope；确证空闲可空 |
| admission_revision | Rev | 必 | 实际活动资格/空闲边界代次 |
| owner_evidence | Evidence | 必 | 真实原CREATE/END回执、资格前后及旧路径证据 |
| affected_ref | Ref | 条件 | 原未知/保护引用，不替代T原操作 |
| changed_at | TimeUs | 必 | 可靠资格业务边界 |

**P04模拟用途/关系及安全保留补充：** 原真实E04/账户观察/公共与REAL资格，不用于模拟。整体删除：全部排除，不能经模拟删除访问修改。

**键、关联及索引：** PK(account_id,symbol)，条件UQ(owner_run_id)，实际账户/symbol与portfolio_real_cycle一致；索引owner_run_id。无行时须原共同门、实际稳定键及真实DB约束，NULL不证明旧操作未成。

**生命周期、可靠效果及安全保留：** 真实CREATE同事务取得owner，ENDING仍持，可靠END_FINALIZE才释放并推进实际边界。稳定键/必要原空闲及未知证据保留，不因停用、重启、清理或窗口关闭释放。

**主定义与验收定位：** [PF-39](modules/portfolio/LIFECYCLE.md#pf-39)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-41](modules/portfolio/LIFECYCLE.md#pf-41)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-46](modules/portfolio/QUERY.md#pf-46)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-real-cycle"></a>

#### portfolio_real_cycle — REAL周期及原可靠生命周期

P唯一REAL周期权威；S主控制、T真实出口独立。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id | ID | 必；不可复用 | REAL scope固定purpose |
| account_id | ID | 必 | A稳定账户及真实环境域 |
| symbol | TEXT | 必 | 原固定交易对 |
| create_operation_ref | Ref | 必 | T原CREATE及P实际分量回执 |
| created_at | TimeUs | 必 | 实际可靠初始化边界 |
| initial_root_id | ID | 必 | 原INITIAL_BASELINE身份 |
| initial_strategy_ref | Ref | 必 | 原S固定初始结果 |
| initial_parameters | Parts | 必 | 原本人初始本金/B/target/风险阈值/计划条件 |
| lifecycle | Enum | 必 | 已可靠待START/已START/ENDING/ENDED；未知另保原责任 |
| lifecycle_revision | Rev | 必 | 真实P生命周期及保护修订 |
| start_operation_ref | Ref | 条件 | 首次START原可靠结果 |
| first_started_at | TimeUs | 条件 | 仅可靠START才有 |
| start_plan_ref | Ref | 条件 | S原anchor/interval/固定计划 |
| end_entry_operation_ref | Ref | 条件 | 原本人END_ENTRY |
| end_entered_at | TimeUs | 条件 | 实际ENDING进入时点 |
| final_operation_ref | Ref | 条件 | 唯一可靠最终END原操作 |
| ended_at | TimeUs | 条件 | 实际唯一最终交接截止 |
| frozen_snapshot_id | ID | 条件 | 曾生成的snapshotId，删除后仍保 |
| handover_evidence | Evidence | 条件 | 原真实交接、S终止、T责任及资格释放 |
| summary_presence | Enum | 条件 | PRESENT/DELETED_PROVEN/UNAVAILABLE_OR_UNPROVEN |
| cleanup_evidence | Evidence | 条件 | 明细实际清理效果/保留依据 |
| impact_ref | Ref | 条件 | 本P原生命周期影响 |

**P04模拟用途/关系及安全保留补充：** 原真实E04/账户观察/公共与REAL资格，不用于模拟。整体删除：全部排除，不能经模拟删除访问修改。

**键、关联及索引：** PK(business_run_id)，UQ原CREATE规范身份；真实(account_id,symbol)对应稳定活动键。索引(account_id,symbol,created_at DESC,business_run_id)、(account_id,lifecycle,ended_at DESC,business_run_id)；可靠START及最终结束各仅一次，时间顺序按PF-42真实证明。

**生命周期、可靠效果及安全保留：** 无完整CREATE无正常周期。ENDING单向不可撤回，未START亦可合法结束；真实终态、曾冻结/删除事实、清理与当前公共责任独立。即使旧capital或摘要删除也保必要终态、原回执及不可复用证据。

**主定义与验收定位：** [PF-39](modules/portfolio/LIFECYCLE.md#pf-39)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-41](modules/portfolio/LIFECYCLE.md#pf-41)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-46](modules/portfolio/QUERY.md#pf-46)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-public-capital"></a>

#### portfolio_public_capital — 稳定账户公共资本头

共享P资本资源及实际局部头，资产数量由归属分量表达，不复制第二钱包。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必 | 准确真实稳定账户域 |
| baseline_root_id | ID | 条件 | 原首次可信公共INITIAL_BASELINE |
| baseline_evidence | Evidence | 必 | 真实首次及可靠范围或实际未知 |
| capital_revision | Rev | 必 | 实际资产/归属修订 |
| membership_revision | Rev | 必 | 实际相关成员及共享责任头 |
| funding_revision | Rev | 必 | 来源/认领修订 |
| impact_revision | Rev | 必 | P实际相关影响头 |
| asset_coverage | Evidence | 必 | 实际已应用/归属范围及未知 |
| source_dependency | Ref | 条件 | A源及P实际应用依赖 |
| updated_at | TimeUs | 必 | 本P实际变动时点 |

**P04模拟用途/关系及安全保留补充：** 原真实E04/账户观察/公共与REAL资格，不用于模拟。整体删除：全部排除，不能经模拟删除访问修改。

**键、关联及索引：** PK(account_id)，有证A引用；公共及运行资本同层稳定排序；无行保护须真实共同门及稳定原键，成员头须覆盖所有实际相关写者。

**生命周期、可靠效果及安全保留：** 原公共基线仅一次，换Key/CREATE/灾后不重建；实际资本/成员/来源/影响变化同原事务更新相关头，不为GET/ACK更新。旧周期清理不删公共头或原防重。

**主定义与验收定位：** [PF-01](modules/portfolio/ECONOMICS.md#pf-01)、[PF-02](modules/portfolio/ECONOMICS.md#pf-02)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-06](modules/portfolio/CAPITAL.md#pf-06)、[PF-07](modules/portfolio/CAPITAL.md#pf-07)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-39](modules/portfolio/LIFECYCLE.md#pf-39)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)、[PF-51](modules/portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-capital"></a>

#### portfolio_capital — 独立运行资本、现金分类及未来设置

每准确scope的资本资源；M/Q由ownership表达，名义本金与现金分类分别。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | REAL/SHADOW/BACKTEST |
| business_run_id | ID | 必 | 准确scope，BT为子运行 |
| symbol | TEXT | 必 | 原固定symbol |
| account_id | ID | REAL必；模拟无 | 真实A账户 |
| fixed_config_ref | Ref |条件；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原固定初始化/模拟配置 |
| initial_root_id | ID |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 唯一初始化经济根 |
| initial_principal | Decimal |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原初始化本金 |
| principal_net_flow | Decimal |条件；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原合法后续本金净流及覆盖 |
| principal_cash | Decimal |条件；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 实际已分类现金本金 |
| retained_profit_cash | Decimal |条件；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 实际留存现金盈利 |
| pending_classification | Decimal |条件；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 真实待分类现金 |
| classification_evidence | Evidence |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 分类/已应用/实际资产与未知的对应 |
| initial_budget | Decimal |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原固定初始B |
| initial_target_capacity | Integer |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原初始target；历史值保原样 |
| future_budget | Decimal |条件；新配置>0；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 未来买入预算 |
| target_capacity | Integer |条件；新配置≥1；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | J09 A-01；无产品固定最大值 |
| settings_revision | Rev |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 实际设置版本 |
| capacity_revision | Rev |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 原logicalBuy责任集合修订 |
| economic_revision | Rev |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 本scope实际经济/数量/成本修订 |
| impact_revision | Rev | 必 | 实际影响头 |
| membership_revision | Rev | 必 | 相关归属/来源/份额/责任成员头 |
| capital_evidence | Evidence |必；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 真实前序、范围及未解依据 |
| stats_basis_ref | Ref |条件；仅实际模拟scope已可靠整体删除封闭、该正文列已依法清除时可空（REAL及正常保留正文约束不变） | 需要时实际可证统计聚合原依据 |
| updated_at | TimeUs | 必 | 真实P可靠变化边界 |
| simulation_model_ref | Ref | 模拟真实初始化后、正文保留必 | 原固定模型真实值/可靠引用，P不复制策略或规则权威 |
| simulation_lifecycle_ref | Ref | 模拟实际初始化及正文保留时条件 | 原BT slot/SH cycle真实init及实际外层保护 |
| simulation_execution_epoch | ID | 模拟真实领取/初始化后条件 | 实际原epoch，恢复同外层更新，不重立经济根 |
| simulation_gate_basis | Evidence | 模拟有正文实际资本必 | BT原scope/slot关联及实际epoch/permanentSeal；SH stage/qualificationRevision/cycleRevision、真实START/END及原保护，不独立生命周期 |
| simulation_seal_evidence | Evidence | 模拟实际永久封闭必 | 正常闭包或异常真实影响及原终结/准确永久写封闭 |
| sim_final_result_id | ID | 实际已初始化可靠终态且保结果条件 | P原一次固定经济结果身份，UQ，非E04摘要 |
| sim_final_cutoff_at | TimeUs | 可靠终态正文保留实际适用；缺证须Reason | 真实停止推进/估值截止与实际固定时点独立 |
| sim_finalized_at | TimeUs | 真实已初始化最终固定结果保留时必；依法删除清除可空 | 真实停止推进/估值截止与实际固定时点独立 |
| sim_final_basis | Evidence | 真实已初始化最终固定结果保留时必；依法删除清除可空 | 下列无损原经济截面及可读原值引用、原实际覆盖/未解 |
| sim_final_basis_revision | Rev | 真实最终固定结果保留时必；依法删除清除可空 | 原不可变固定版本及真实BT/SH外层结束原键 |
| sim_final_operation_ref | Ref | 真实最终固定结果保留时必；依法删除清除可空 | 原不可变固定版本及真实BT/SH外层结束原键 |
| history_delete_ref | Ref | 模拟DELETING/DELETED必 | 原准确删除封闭及原操作 |
| history_body_state | Enum | 已有模拟头必；RETAINED/DELETING/DELETED | 原正文可用性仅原删除事务改变 |

**sim_final_basis 结构（原P唯一实际值，不是第二账本）**：

| 实际字段 | 类型 / 条件 | 真实语义 |
| --- | --- | --- |
| scope、symbol、initialRootRef、actualInitKnowledge | 原Scope/Ref/Evidence；实际适用 | 原独立初始化，未初始化无P结果；已初始化异常保真实未知 |
| initialPrincipal、fundingTotals、M/Q/assetParts、principalCash、retainedProfitCash、pendingClassification | Decimal/Parts，实际可证 | 原初始/合法后续资金类别、实际USDT含占用、Q含尾量；取唯一P归属及实际分类，不复制全量逐份额 |
| outstandingAndLiabilityParts、cashCost、economicCost | Parts/Ratio/Ratio，实际可证 | 原真实期末责任/未反映负担及实际双成本，必要真实原T/P引用；BT固定GTC保历史预占，SH正常已全未结收尾 |
| valuationPriceRef、valuationAt、marketValue、valuationKnowledge | Ref/TimeUs/Ratio/Evidence，合法有证时 | 原截止合法PriceEvidence及真实可知边界，缺估值不填旧值/0；无依价分量实际有证可不用价 |
| equityE、unitsU、unitNavV、highNav、drawdown、maxDrawdown | Ratio各自实际可证 | E=M+Q×p−L；原真实U/v/H_nav/DD及覆盖，非正/零规模原保护，不重估旧值 |
| realizedNetProfit、unrealizedProfit、exitEstimate | Ratio各自实际可证 | 完整原实际净利/双成本，预计退出仅原已有合法依据，不页面重算，不重复扣费 |
| returnValue、returnBasis、stats | Ratio/Evidence/Parts | BT真实固定本金收益（E−X）/X，SH实际v−1（合法资金流中性）；未START真实不适用绩效/原现金权益；实际logicalBuy去重、成交/费用及覆盖、原事实引用，已证0与缺证分开 |
| observationCoverage、riskKnowledge、originalApplicationRefs、unresolvedEffects、componentCompleteness | Evidence/Parts | 真实风险锁存、必要实际原NAV观察/完整原经济应用、实际已知未知；不造过去峰/插值或假正常闭包 |

原P资本/归属/应用/NAV唯一经济；固定结果字段只在真实BT-20/21或SH-13最终P SEAL同原外层事务形成一次，不更新旧结果、不复制逐笔全量、不从当前价格重算。BT/SH存sim_final_result_id及可靠修订/必要比较投影；P读原真实唯一截面。该1:1结果与原capital同寿命，复用现有头即可；原portfolio_end_snapshot及portfolio_cycle_asset_reference仍严格REAL E04/真实账户，不扩模拟、不造空账户引用。原PK(scope)，UQ(sim_final_result_id)实际非空条件；索引原scope、模拟实际历史/原operation，真实精确Ratio保持。

模拟P早序guard：SH复用实际事务级稳定scope排他（或有证原稳定行锁），无需新表；在S/T前取得，P实际资本/经济及末端仍在T后。BT按原gate/epoch及P实际资本保护。P原直接HTTP、S/T影响路径及自主待交/回调共同使用实际前序；不从S/T/SH/BT私表取权限。真实初始X/B/target和风险、P原唯一INITIAL_BASELINE、独立资产及E0=U=X,v=H_nav=1,DD=0同原外层初始化事务。BT排队/未初始化取消不造行；SH初始待START禁运行中资金调整。真实END封闭不清零或重算旧账。

删除仅当原所有实际责任/依赖可靠闭合。保已有capital最小永久封闭头(scope,symbol,必要旧epoch、revision/impact或membership实际必要修订、simulation_seal_evidence、history_delete_ref/body_state及必要原回执)；可靠DELETING已全部目标封闭后仅原授权清理事务可逐片清除；DELETED时初始根/本金、初始B/target、分类/当前设置、原固定配置/模型引用、stats、原经济/容量历史值、sim_final_result_id及正文等无必要字段实际清，原正常必填约束在此明确删除分支不适用（原身份/必要封闭及可靠证据仍必）。不得清实际需要的原操作内容；未初始化不造P墓碑行。原风险/经济/资金写门内先核scope永久封闭，查无不重建资本。原REAL约束不变。

**键、关联及索引：** PK(purpose,business_run_id)，REAL准确关联portfolio_real_cycle；模拟仅合法独立scope。索引(account_id,symbol,purpose,business_run_id)。Integer为精确整数候选，位宽待验；不设occupied<=target/所有经济值非负约束拒真实事实。聚合如持久化须同实际原分量事务。

**生命周期、可靠效果及安全保留：** 合法初始化才建；原调资/设置/经济效果各走真实原事务，ENDING保责任。END后旧资本不作活动投影，不清零造新NAV锚；必要安全证据保留，已证旧纯展示明细可清。

**主定义与验收定位：** [PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-08](modules/portfolio/CAPITAL.md#pf-08)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-11](modules/portfolio/POSITION.md#pf-11)、[PF-12](modules/portfolio/POSITION.md#pf-12)、[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-17](modules/portfolio/RISK.md#pf-17)、[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-34](modules/portfolio/DECISION-INPUT.md#pf-34)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-41](modules/portfolio/LIFECYCLE.md#pf-41)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-46](modules/portfolio/QUERY.md#pf-46)、[PF-49](modules/portfolio/QUERY.md#pf-49)、[PF-51](modules/portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-asset-ownership"></a>

#### portfolio_asset_ownership — 实际资产归属分量

P已应用数量与A真实观察独立；公共未分配/公共BNB/运行/未证归属分别。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| ownership_id | ID | 必 | 原实际归属分量 |
| ownership_kind | Enum | 必 | PUBLIC_UNALLOCATED/PUBLIC_BNB/RUN/UNRESOLVED逻辑类别 |
| account_id | ID | REAL相关必；模拟无 | 原真实账户域 |
| purpose | Enum | RUN必 | 实际运行用途，公共不造scope |
| business_run_id | ID | RUN必 | 准确运行 |
| asset | TEXT | 必 | 真实币种 |
| applied_quantity | Decimal | 条件 | 可靠已应用原币值，保有符号异常 |
| quantity_knowledge | Evidence | 必 | 实际范围/已知小计/未证归属 |
| observed_balance_ref | Ref | 条件 | A实际同边界free/locked观察及原时点 |
| origin_relation | Ref | 条件 | 原归属/交接/分配必要原引用 |
| effect_revision | Rev | 必 | 实际归属/数量修订 |
| last_application_ref | Ref | 条件 | 真实原根分量及消费依据 |
| updated_at | TimeUs | 必 | 实际经济效果边界 |

**P04模拟用途/关系及安全保留补充：** RUN(scope,asset)唯一；模拟account_id为空，独立USDT/base，实际applied_quantity/knowledge；不造PUBLIC_BNB。整体删除：目标专属真实资产历史清，不清零、不迁公共；真实共享/未知阻删。

**键、关联及索引：** PK(ownership_id)，公共条件UQ(account_id,asset,ownership_kind)，RUN UQ(scope,asset)；未证归属仅可证汇总，具体原根/影响留原对象；PUBLIC_BNB仅真实BNB。索引(account_id,asset,ownership_kind)、(scope,asset)。M/Q取实际归属，A观察不直接覆盖P。

**生命周期、可靠效果及安全保留：** 基线、T-ECON、原合法调资/END同事务维护。归属变化不增加实际总量，异常及未知不配平。旧退出管理历史不计当前资产，实际原根及必要历史依据按安全责任保。

**主定义与验收定位：** [PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-07](modules/portfolio/CAPITAL.md#pf-07)、[PF-08](modules/portfolio/CAPITAL.md#pf-08)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-17](modules/portfolio/RISK.md#pf-17)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-funding-source"></a>

#### portfolio_funding_source — 原来源及实际资格

真实USDT来源、原类别及剩余资格，不另立资金额度账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| funding_source_id | ID | 必 | 稳定原来源子身份 |
| account_id | ID | 必 | REAL稳定账户 |
| origin_root_id | ID | 必；有证 | 原外部流/基线/释放等原实际经济根 |
| origin_component_key | TEXT | 必 | 真实来源或释放分量规范键 |
| origin_scope_ref | Ref | 条件 | 原释放/受限盈利/旧周期关联 |
| origin_evidence | Evidence | 必 | 原身份、类别、归属及真实证据 |
| source_category | Enum | 必 | PF-06原资格类别或待核知识 |
| business_boundary | Evidence | 必 | 真实生效/顺序/可知性 |
| source_quantity | Decimal | 条件 | 有证原来源量 |
| remaining_claimable | Decimal | 条件 | 尚未认领且真实存在量或可证小计 |
| remaining_evidence | Evidence | 必 | 真实认领/释放/消耗/占用及类别完整性 |
| source_revision | Rev | 必 | 原来源/资格修订 |
| dependency_refs | Evidence | 必 | A源/P应用/认领及真实影响 |
| impact_ref | Ref | 条件 | 原归属、承诺缺口或其它限制 |

**P04模拟用途/关系及安全保留补充：** 真实稳定账户来源及授权资格，模拟不认领。整体删除：不纳入删除。

**键、关联及索引：** PK(funding_source_id)，UQ(account_id,origin_root_id,origin_component_key)；END/释放须真实原根及原操作关系，类别变化不立新来源；索引(account_id,source_category,funding_source_id)、实际origin_scope键。

**生命周期、可靠效果及安全保留：** 外部USDT先公共来源；合法认领/释放同原事务。已结束盈利/旧卖净回款仅新初始化，待START仍活动；旧买释放按原类别。后继更正保真实原承诺及缺口，不追回、配平或绕道复投。剩余0不自动删除防重证据。

**主定义与验收定位：** [PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-06](modules/portfolio/CAPITAL.md#pf-06)、[PF-08](modules/portfolio/CAPITAL.md#pf-08)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-funding-allocation"></a>

#### portfolio_funding_allocation — 原认领、释放及来源承接关系

实际多来源/部分认领的原关系，不是第二资金流。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| allocation_id | ID | 必 | 原来源效果子身份 |
| funding_source_id | ID | 必 | 准确原来源 |
| effect_root_id | ID | 条件 | 实际授权/初始化/外部根；纯交接不造流 |
| effect_operation_ref | Ref | 必 | 原真实动作/交接及可靠结果 |
| effect_component_key | TEXT | 必 | 稳定认领/释放/消耗子身份 |
| effect_kind | Enum | 必 | 原实际认领、释放、消耗、类别承接语义 |
| purpose | Enum | 条件 | 实际运行用途 |
| business_run_id | ID | 条件 | 原准确scope |
| asset | TEXT | 必；资格USDT | 实际资产 |
| applied_quantity | Decimal | 条件 | 真实来源效果，不额外加减资产 |
| source_category_evidence | Evidence | 必 | 原类别、实际限制/前后及真实前序 |
| successor_source_id | ID | 条件 | 合法释放等真实后继 |
| allocation_revision | Rev | 必 | 实际关系修订 |
| receipt_ref | Ref | 必 | 原可靠经济/操作效果 |

**P04模拟用途/关系及安全保留补充：** 原真实来源/认领及承接关系，模拟不造真实账户分配。整体删除：不删除真实分配；若发现模拟异常关联真实来源，实际隔离未证阻删，不自动解绑。

**键、关联及索引：** PK(allocation_id)，UQ(funding_source_id,原effect_operation规范键,effect_component_key)；kind/root为核对条件，不换键重认领。索引(funding_source_id,allocation_id)、(scope,allocation_id)、(effect_root_id,allocation_id)。

**生命周期、可靠效果及安全保留：** 与原来源剩余、实际归属、适用NAV/原回执同事务；结束/固定保留调整不造外部流/F。保已发生认领及实际必要后继证据，未知不删或释放。

**主定义与验收定位：** [PF-06](modules/portfolio/CAPITAL.md#pf-06)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-reservation"></a>

#### portfolio_reservation — 原请求唯一预占

一笔原request一份原责任，跨公共交接不换ID。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| reservation_id | ID | 必；不可复用 | 原预占身份 |
| purpose | Enum | 必 | 原运行用途 |
| business_run_id | ID | 必 | 原scope非当前归属 |
| symbol | TEXT | 必 | 原symbol |
| account_id | ID | REAL必；模拟无 | 真实账户域 |
| request_ref | Ref | 必 | T原唯一request及intent |
| acceptance_ref | Ref | 必 | 原AcceptanceKey及可靠原接纳 |
| logical_buy_id | ID | 条件 | 原适用logicalBuy，卖出按真实分配 |
| original_demand | Evidence | 必 | 原完整B或固定卖量及实际必要费用责任 |
| ownership_kind | Enum | 必 | 原运行或已证公共交接 |
| handover_ref | Ref | 条件 | 原结束及T遗留/实际P交接证据 |
| responsibility_revision | Rev | 必 | 实际责任/消费修订 |
| closure_evidence | Evidence | 条件 | 全部实际关闭及旧路径封闭 |
| effect_receipt_ref | Ref | 条件 | 真实原接纳/应用/交接回执 |
| created_at | TimeUs | 必 | 原可靠接纳边界 |

**P04模拟用途/关系及安全保留补充：** 原request唯一预占，scope准确；模型引用及真实原责任/执行/关闭；BT正常固定GTC仍保历史R。整体删除：可靠永久封闭的旧专属R可清，未清原责任阻；不释放为活动资本。

**键、关联及索引：** PK(reservation_id)，UQ原执行域+准确原request规范键；scope、AcceptanceKey为核对条件。索引(account_id,ownership_kind,reservation_id)、(scope,logical_buy_id)，T物理键MIG-3联核。

**生命周期、可靠效果及安全保留：** T-ACCEPT同事务创建；T-ECON/原可靠关闭更新；Candidate/Claim/取消不建第二预占。END仅同一ID转公共，清理须保原消费、固定R及防重。

**主定义与验收定位：** [PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-12](modules/portfolio/POSITION.md#pf-12)、[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-14](modules/portfolio/POSITION.md#pf-14)、[PF-16](modules/portfolio/POSITION.md#pf-16)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-41](modules/portfolio/LIFECYCLE.md#pf-41)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-47](modules/portfolio/QUERY.md#pf-47)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-reservation-component"></a>

#### portfolio_reservation_component — 实际资源分量及独立固定R

多asset/用途实际分量，真实消费与E05固定控制独立。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| reservation_id | ID | 必 | 原reservation |
| component_key | TEXT | 必 | 稳定资产/用途/子身份 |
| asset | TEXT | 必 | 实际责任币种 |
| resource_role | Enum | 必 | 原预算、数量或实际费用负担 |
| original_amount | Decimal | 条件 | 原固定需求 |
| consumed_amount | Decimal | 条件 | 原已可靠实际消费 |
| remaining_possible | Decimal | 条件 | 真实未清/可能消耗量或小计 |
| released_amount | Decimal | 条件 | 原可靠解除分量，非返款 |
| responsibility_evidence | Evidence | 必 | 实际余责/费/可能H/关闭及归属 |
| locked_overlap_evidence | Evidence | 条件 | 实际L与同责I映射、原观察时点 |
| funding_relation_ref | Ref | 条件 | 原来源/现金分类关系 |
| legacy_fixed_amount | Decimal | 条件 | 原可靠交接固定R，未知非0 |
| legacy_fixed_evidence | Evidence | 条件 | 原交接值及ADJUST/COMPLETE真实效果 |
| legacy_fixed_revision | Rev | 条件 | 固定控制独立修订 |
| component_revision | Rev | 必 | 实际责任/消费修订 |
| last_effect_ref | Ref | 条件 | 原目标与可靠回执 |

**P04模拟用途/关系及安全保留补充：** PK(reservation_id,component_key)，由真实父reservation核scope；原实际consumed/released/remaining/coverage不重复。整体删除：子项先按真实父键清，原必要真实责任保；不扫asset/symbol误删。

**键、关联及索引：** PK(reservation_id,component_key)，键包含实际asset/role/子身份；索引(asset,reservation_id,component_key)及真实归属连接。同边界L/R/I/D去重需证据；无逐单BNB硬预占。

**生命周期、可靠效果及安全保留：** T-ECON实际消费不自动改已交接固定R；仅END初设及本人ADJUST/COMPLETE更新固定控制。终态/ACK/已消费不等解除；超额真实事实及独立D另保，R释放非返款。

**主定义与验收定位：** [PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-23](modules/portfolio/ECONOMICS.md#pf-23)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-liability"></a>

#### portfolio_liability — 独立实际未反映负担

有证尚未反映的真实负担，独立D只计未被L/R覆盖部分。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| liability_id | ID | 必 | 原责任子身份 |
| responsibility_key | TEXT | 必 | 实际原根/请求/未定位影响规范键 |
| asset | TEXT | 条件 | 已证币种或实际未知范围 |
| account_id | ID | REAL必 | 原账户 |
| scope_ref | Ref | 条件 | 有证所属scope或公共/待核 |
| origin_ref | Ref | 必 | 真实事实/原责任及业务边界 |
| known_amount | Decimal | 条件 | 实际未反映负担值/已知小计 |
| coverage_evidence | Evidence | 必 | 与已反映资产及L/R覆盖、可能范围 |
| linked_reservation_ref | Ref | 条件 | 真实原占用关联，不虚造 |
| liability_revision | Rev | 必 | 实际负担修订 |
| application_ref | Ref | 条件 | 原已反映/解除实际效果 |
| impact_ref | Ref | 必 | 实际原未决影响 |

**P04模拟用途/关系及安全保留补充：** 原真实执行域+responsibility_key+实际资产/范围UQ；模拟scope_ref准确可检索、account_id无；未知L与预占独立。整体删除：实际未解负担不删；可靠专属历史清，无假0/重复负担。

**键、关联及索引：** PK(liability_id)，UQ原执行域（REAL稳定账户或准确模拟scope）+responsibility_key+实际资产/分量语义；未知asset用原真实范围身份而非NULL绕键。索引(account_id,asset,liability_id)及原scope。NAV的L是所属未反映真实负担，与占用并集D/L概念不同。

**生命周期、可靠效果及安全保留：** 原事实/应用实际证据可靠维护；不能数值化的责任仅pending/范围。后继实际反映同原应用更新，END交接及安全清理不得丢未清负担。

**主定义与验收定位：** [PF-02](modules/portfolio/ECONOMICS.md#pf-02)、[PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-07](modules/portfolio/CAPITAL.md#pf-07)、[PF-08](modules/portfolio/CAPITAL.md#pf-08)、[PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-17](modules/portfolio/RISK.md#pf-17)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-application"></a>

#### portfolio_application — 五类原经济根及应用头

真实唯一原根，不复制T事实或依当前scope生成。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| root_id | ID | 必；不可复用 | P稳定定位非业务键替代 |
| root_kind | Enum | 必 | 五类互斥根 |
| origin_key | TEXT | 必 | 无损规范原复合身份 |
| account_id | ID | 真实根适用必 | A稳定账户，模拟无 |
| symbol | TEXT | 条件 | 实际Fill/模拟/运行symbol |
| trade_id | TEXT | REAL_FILL必 | 实际tradeId |
| order_ref | Ref | 条件 | 实际orderId核对关系，同根冲突保证据 |
| origin_purpose | Enum | 条件 | 真实有证原scope |
| origin_run_id | ID | 条件 | 原运行非当前归属 |
| sim_order_ref | Ref | SIM_FILL必 | 原模拟订单及成交观察 |
| source_flow_ref | ID | EXTERNAL_FLOW必 | A原sourceFlowRef |
| origin_operation_ref | Ref | 条件 | 原授权/初始化操作 |
| baseline_kind | Enum | INITIAL_BASELINE必 | 公共或运行初始化 |
| original_request_ref | Ref | 条件 | 正常原请求，有证外部不适用/疑似缺证区分 |
| original_buy_basis | Ref | 条件 | 原买入快照或BT固定依据 |
| origin_evidence | Evidence | 必 | 真实来源/事实/归属及冲突证据 |
| business_at | TimeUs | 条件 | 真实业务时间 |
| business_boundary | Evidence | 必 | 原先后、可知及范围 |
| target_revision | Rev | 必 | P原目标版本 |
| dependency_refs | Evidence | 必 | 实际source/fact/target及前序 |
| application_knowledge | Evidence | 必 | 已知/最终/未解实际范围 |
| last_receipt_ref | Ref | 条件 | 原实际回执指针，不代指定修订 |
| root_revision | Rev | 必 | 实际根及关系修订 |

**P04模拟用途/关系及安全保留补充：** SIM_FILL=(scope,simOrderId,原成交观察身份)；AUTHORIZATION_FLOW=(scope,operationId)仅SH合法调整，INITIAL_BASELINE=准确原运行scope（initKey为原初始化操作及关联核对条件，不参与重新立根）；BT无运行中AUTHORIZATION_FLOW，模拟无REAL_FILL/EXTERNAL_FLOW。整体删除：仅真实独占已核根及必要已应用证据；仍有他scope/原必要共享依赖或未核阻删，不改根/修订或重立。

**键、关联及索引：** PK(root_id)，UQ(root_kind,origin_key)；REAL_FILL=(exchange,environment,StableAccountKey,symbol,tradeId)，orderId核对非唯一键；SIM_FILL=(scope,simOrderId,原成交观察身份)；EXTERNAL_FLOW=(稳定账户域,sourceFlowRef)；AUTHORIZATION_FLOW=(scope,operationId)；INITIAL_BASELINE为公共稳定账户基线或准确运行初始化。校验规范编码及组成值，索引(account_id,symbol,trade_id)、source_flow_ref、(origin_scope,business_at DESC,root_id)。

**生命周期、可靠效果及安全保留：** 未证根只保观察/影响及实际接收；已证原根不因费用/后继/归属/清理重立。实际正常QSP原request与买入依据可追溯；外部不造、疑似缺证保限制。END后旧纯历史可安全清理，原当前公共/防重必要身份和已应用值保。

**主定义与验收定位：** [PF-01](modules/portfolio/ECONOMICS.md#pf-01)、[PF-02](modules/portfolio/ECONOMICS.md#pf-02)、[PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-06](modules/portfolio/CAPITAL.md#pf-06)、[PF-07](modules/portfolio/CAPITAL.md#pf-07)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-21](modules/portfolio/ECONOMICS.md#pf-21)、[PF-22](modules/portfolio/ECONOMICS.md#pf-22)、[PF-23](modules/portfolio/ECONOMICS.md#pf-23)、[PF-24](modules/portfolio/ECONOMICS.md#pf-24)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-application-component"></a>

#### portfolio_application_component — 当前可信目标与原已应用分量

稳定ComponentKey下的原目标及应用；纯计算功能仅取已有依据，不产生新持久分量。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| effect_parent_kind | Enum | 必；ROOT/RESPONSIBILITY恰一 | 实际承载父分支，不是新增经济根或业务状态 |
| root_id | ID | ROOT必；RESPONSIBILITY不适用 | 原五类application之一 |
| responsibility_key | TEXT | RESPONSIBILITY必；ROOT无 | 准确原执行域及原稳定责任规范身份，不含接收批/归属/版本 |
| component_key | TEXT | 必 | 经济语义+实际原对象/asset/分配子身份 |
| component_kind | Enum | 必 | 资产、费、双成本、分类、消费、统计、流锚/非加法语义 |
| asset | TEXT | 条件 | 实际原币/计价单位 |
| original_object_ref | Ref | 必 | 原作用对象及真实子身份 |
| purpose | Enum | 条件 | 实际原运行用途 |
| business_run_id | ID | 条件 | 准确原scope |
| logical_buy_id | ID | 条件 | 真实关系 |
| share_id | ID | 条件 | 准确份额 |
| allocation_id | ID | 条件 | 真实分配子身份 |
| current_ownership_ref | Ref | 条件 | 实际当前公共/运行/待核归属 |
| target_decimal | Decimal | 条件 | 可信十进制目标 |
| target_ratio | Ratio | 条件 | 可信精确派生目标 |
| target_state | Parts | 条件 | 非加法目标及前序 |
| known | Bool | 必 | 当前目标可信，未知不填0 |
| final | Bool | 必 | 当前实际最终性，final蕴含known |
| applied_decimal | Decimal | 条件 | 原可靠已应用十进制 |
| applied_ratio | Ratio | 条件 | 原可靠已应用精确值 |
| applied_state | Parts | 条件 | 原可靠非加法投影 |
| applied_evidence | Evidence | 必 | 确无应用/已应用/证据受损区分 |
| source_fact_dependency | Evidence | 必 | 准确原source/fact及实际前序 |
| target_revision | Rev | 必 | P原目标版本 |
| consumed_dependency | Evidence | 条件 | 实际接收/处理依赖及真实范围 |
| unresolved_ref | Ref | 条件 | 实际未证/冲突及影响 |
| component_revision | Rev | 必 | 原可靠分量修订 |
| receipt_id | ID | 条件 | 准确实际应用回执 |

**P04模拟用途/关系及安全保留补充：** ROOT/RESPONSIBILITY真实互斥原键、scope/对象及原实际已应用分量；无Fill真实责任原responsibility_key不造第六根。整体删除：由真实root/责任、scope及完整成员核专属；原已应用和共享依赖不丢，必要最小原实际值保，不按root ID猜。

**键、关联及索引：** ROOT分支UQ(root_id,component_key)并关联原application；RESPONSIBILITY分支UQ(responsibility_key,component_key)，准确原责任域/对象与真实证据核对。物理候选非空类型化parent_key+component_key PK或内部稳定ID及两分支条件UQ、互斥CHECK；NULL不得绕键。按语义择Decimal/Ratio/Parts，known须真实值/证据，final⇒known。原ROOT索引(scope,root_id,component_key)、(scope,logical_buy_id,root_id)、(scope,share_id,root_id)、(allocation_id,root_id)保留，责任分支准确responsibility_key及相关scope/原对象索引。原scope与当前归属独立，未知不覆盖历史applied。

**生命周期、可靠效果及安全保留：** 同T-ECON实际投影、消费、未解及回执可靠提交。新可信目标减原已应用值；非加法核前序。旧值被质疑保历史应用，不撤0；同修订或有证旧祖先不重复应用；交接/清理不丢防重。 RESPONSIBILITY仅已证无Fill原责任效果（适用占用、责任、容量），不造资产流、成本/收益/NAV流或第六经济根；原已应用真实ROOT消费不得重复作为责任分支效果。真实后继保已应用/原映射，换父键不重置0；未证根仅receipt/impact，后证根可靠转接无空窗；E05固定R不随普通责任闭包改变。

**主定义与验收定位：** [PF-01](modules/portfolio/ECONOMICS.md#pf-01)、[PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-06](modules/portfolio/CAPITAL.md#pf-06)、[PF-07](modules/portfolio/CAPITAL.md#pf-07)、[PF-08](modules/portfolio/CAPITAL.md#pf-08)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-12](modules/portfolio/POSITION.md#pf-12)、[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-14](modules/portfolio/POSITION.md#pf-14)、[PF-15](modules/portfolio/POSITION.md#pf-15)、[PF-17](modules/portfolio/RISK.md#pf-17)、[PF-18](modules/portfolio/RISK.md#pf-18)、[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-21](modules/portfolio/ECONOMICS.md#pf-21)、[PF-22](modules/portfolio/ECONOMICS.md#pf-22)、[PF-23](modules/portfolio/ECONOMICS.md#pf-23)、[PF-24](modules/portfolio/ECONOMICS.md#pf-24)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-26](modules/portfolio/ECONOMICS.md#pf-26)、[PF-27](modules/portfolio/ECONOMICS.md#pf-27)、[PF-28](modules/portfolio/ECONOMICS.md#pf-28)、[PF-29](modules/portfolio/ECONOMICS.md#pf-29)、[PF-30](modules/portfolio/ECONOMICS.md#pf-30)、[PF-31](modules/portfolio/ECONOMICS.md#pf-31)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-34](modules/portfolio/DECISION-INPUT.md#pf-34)、[PF-35](modules/portfolio/DECISION-INPUT.md#pf-35)、[PF-36](modules/portfolio/DECISION-INPUT.md#pf-36)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-economic-receipt"></a>

#### portfolio_economic_receipt — 准确原接收、应用及消费回执

按准确原交付/原操作和实际依赖查询；根未定位时仍可承接真实未解责任。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| receipt_id | ID | 必；不可复用 | 实际可靠原回执 |
| receipt_key | TEXT | 必 | 原交付/实际原处理身份及准确依赖组合 |
| root_id | ID | 条件 | 有证真实root |
| responsibility_ref | Ref | 条件 | 根未证时原观察/责任 |
| original_delivery_ref | Ref | 条件 | A固定目标或T原待交 |
| operation_ref | Ref | 条件 | 真实原操作/合法内部处理 |
| dependency_refs | Evidence | 必 | 真实source/fact/target、完整原规范内容及前序 |
| target_revision | Rev | 条件 | 实际原目标版本 |
| accepted_scope | Range | 必 | 可靠接收真实范围 |
| applied_scope | Range | 必 | 实际应用真实范围及分量关联 |
| created_share_refs | JSONB（完整实际新建引用/覆盖） | 涉及新建判定的可靠回执必给；历史缺证显式UNKNOWN，空集合仅确证无新建 | 本原回执每个首次可靠创建的scope/symbol/shareId/logicalBuy/creationAllocationRef及原根/依赖、固定买入依据；非本次创建的既有份额不列，非S初绑完成证明 |
| unresolved_scope | Range | 必 | 真实未解及保护范围 |
| result_kind | Enum | 必 | 原可靠结果知识 |
| business_boundary | Evidence | 必 | 原事实及应用/可知边界 |
| effect_at | TimeUs | 必 | 本可靠效果时点 |
| impact_evidence | Evidence | 必 | 实际影响及准确消费/保护 |
| receipt_revision | Rev | 必 | 真实回执知识版本，不改已成效果 |

**P04模拟用途/关系及安全保留补充：** receipt_key真实原交付/操作及完整依赖，root或responsibility_ref；实际accepted/applied/unresolved_scope，原delivery可检索。整体删除：原本人及必要经济可靠回执保最小实际值及准确关联；全部原责任永久封闭且无后继依赖后，不需要为每个已依法删除的内部事实保完整回执，内部查询只可如实返回历史不可取/原封闭，不证明未成；无必要专属历史效果可清，真实未清ACK/依赖阻删。

**键、关联及索引：** PK(receipt_id)，UQ(receipt_key)，真实原域/原交付及完整准确依赖组合；同一原调用须稳定定位，禁止用临时targetRevision换键逃冲突。仅有证真实后继才形成不同处理结果。root空须真实responsibility_ref；索引(root_id,target_revision,receipt_id)、准确原delivery/源事实可检索键。

**生命周期、可靠效果及安全保留：** 只保存可靠实际接收/应用结果，PENDING_EVIDENCE可承接未决，部分接收不整项ACK。COMMIT未知沿原键/真实封闭及新RC查结果；旧回执不代新状态。必要回执及实际防重保留。

P06-F01：created_share_refs与实际share/首次分配、原应用影响及回执同一T-ECON可靠提交；后继回执不改原创建引用，完整创建集合/原未解管理影响准确保留供T原键查回。不确定实际归并证据时仍保原实际已证经济及portfolio_pending_impact的真实原根/交付/依赖及作用范围；P独立补证可产生原待管理影响，供原交付扫描，原ACK不清后继。必要原创建/管理证据或恢复依赖未消不得清原回执/关联。见[PF-03](modules/portfolio/ECONOMICS.md#share-allocation-work)。

**主定义与验收定位：** [PF-02](modules/portfolio/ECONOMICS.md#pf-02)、[PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-application-effect"></a>

#### portfolio_application_effect — 原回执必要实际效果及前序

必要历史前后值/更正依据；不保存每次重送或全量版本。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| receipt_id | ID | 必 | 准确原经济回执 |
| effect_parent_kind | Enum | 必；ROOT/RESPONSIBILITY恰一 | 对应原component真实父分支 |
| root_id | ID | ROOT必；RESPONSIBILITY不适用 | 真实原经济根 |
| responsibility_key | TEXT | RESPONSIBILITY必；ROOT无 | 同原component的准确原责任键，核原receipt责任引用 |
| component_key | TEXT | 必 | 稳定原分量 |
| effect_kind | Enum | 必 | 加法差额/非加法更新/真实知识变化 |
| before_value | Parts | 条件 | 原已应用精确值/状态及前序 |
| after_value | Parts | 条件 | 可靠实际新目标及已应用值 |
| delta_value | Ratio | 条件 | 加法精确差额，非加法不作差 |
| value_asset | TEXT | 条件 | 实际原币/计价 |
| original_scope_ref | Ref | 条件 | 真实历史原scope/归属 |
| logical_buy_id | ID | 条件 | 实际原关系 |
| share_id | ID | 条件 | 真实份额 |
| allocation_id | ID | 条件 | 原分配子身份 |
| business_at | TimeUs | 条件 | 原真实业务时点 |
| dependency_evidence | Evidence | 必 | 原值、依赖、真实先后及知识 |
| retained_basis_ref | Ref | 条件 | 实际不可变依据/更正引用 |

**P04模拟用途/关系及安全保留补充：** 原receipt+ROOT/RESPONSIBILITY+component_key；实际before/after/delta及原真实关系。整体删除：按原父、成员、引用及必要原效果保留/清除，不丢安全前序；不建重复差额。

**键、关联及索引：** ROOT分支UQ(receipt_id,root_id,component_key)，RESPONSIBILITY分支UQ(receipt_id,responsibility_key,component_key)；实际非空类型化父键复合PK或内部ID+两分支条件UQ及互斥CHECK，不以NULL绕键。准确原回执/原父/分量关联；索引(root_id,component_key,receipt_id)、(responsibility_key,component_key,receipt_id)、真实scope及business_at/稳定键、logicalBuy/share。Parts仅实际必要精确值/可靠引用。

**生命周期、可靠效果及安全保留：** 仅在可靠实际效果有原安全/查询用途时保存；等价引用可代复制。当前权威为application_component，历史值不可再次加到账；旧实际结果独立，安全清理不丢必要前序。 仅原准确父分支真实可靠效果，责任与经济原根分量不双计；必要真实承接保原值及原关系，未证不换父键重做。

**主定义与验收定位：** [PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-21](modules/portfolio/ECONOMICS.md#pf-21)、[PF-22](modules/portfolio/ECONOMICS.md#pf-22)、[PF-23](modules/portfolio/ECONOMICS.md#pf-23)、[PF-24](modules/portfolio/ECONOMICS.md#pf-24)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-pending-impact"></a>

#### portfolio_pending_impact — 原待应用影响及依赖范围

原T事实先登记P影响，可未定位root，非全局READY。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| impact_id | ID | 必 | 可靠原影响身份 |
| impact_key | TEXT | 必 | 原执行域+根/真实责任及准确依赖/影响身份 |
| root_id | ID | 条件 | 已证原经济根 |
| responsibility_ref | Ref | 必 | 实际原责任/源/事实 |
| account_id | ID | REAL相关必 | 稳定账户 |
| scope_ref | Ref | 条件 | 真实scope或公共/待核 |
| affected_range | Range | 必 | 实际可能依赖资产/范围及成员 |
| dependency_refs | Evidence | 必 | 原source/fact及实际登记内容 |
| pending_parts | Parts | 必 | 未解分量和原因 |
| resolved_parts | Parts | 条件 | 准确已核分量及依据 |
| successor_ref | Ref | 条件 | 真实原后继或根关联 |
| impact_revision | Rev | 必 | 实际影响修订 |
| registration_receipt | Ref | 必 | 可靠原登记结果 |
| resolution_receipt | Ref | 条件 | 实际处理回执 |
| business_boundary | Evidence | 必 | 原事实/可靠登记及可知边界 |

**P04模拟用途/关系及安全保留补充：** 原impact_key、root/responsibility、scope_ref、真实受影响范围/后继/原登记解决回执。整体删除：未解或未知阻删，已核且无必要专属历史可清；不以删除处理pending。

**键、关联及索引：** PK(impact_id)，UQ(impact_key)核原内容；索引(account_id,实际未解范围键,impact_id)、(root_id,impact_id)、准确scope/asset及未清条件索引；大集合按实际子身份分行。

**生命周期、可靠效果及安全保留：** T-MERGE与影响同事务，未定位转根同事务无空窗；仅清实际准确分量，旧ACK不清新影响/其它根。无法可靠保护停依赖新增动作；清理不丢实际迟到责任。

**主定义与验收定位：** [PF-02](modules/portfolio/ECONOMICS.md#pf-02)、[PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-04](modules/portfolio/ECONOMICS.md#pf-04)、[PF-05](modules/portfolio/CAPITAL.md#pf-05)、[PF-06](modules/portfolio/CAPITAL.md#pf-06)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-17](modules/portfolio/RISK.md#pf-17)、[PF-18](modules/portfolio/RISK.md#pf-18)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-26](modules/portfolio/ECONOMICS.md#pf-26)、[PF-27](modules/portfolio/ECONOMICS.md#pf-27)、[PF-28](modules/portfolio/ECONOMICS.md#pf-28)、[PF-29](modules/portfolio/ECONOMICS.md#pf-29)、[PF-30](modules/portfolio/ECONOMICS.md#pf-30)、[PF-31](modules/portfolio/ECONOMICS.md#pf-31)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-34](modules/portfolio/DECISION-INPUT.md#pf-34)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-39](modules/portfolio/LIFECYCLE.md#pf-39)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)、[PF-51](modules/portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-logical-buy"></a>

#### portfolio_logical_buy — 原逻辑买入、冻结B及容量

每原logicalBuy唯一容量及人工锁权威。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 原运行用途 |
| business_run_id | ID | 必 | 准确scope |
| logical_buy_id | ID | 必；不可复用 | 原logicalBuy |
| symbol | TEXT | 必 | 固定symbol |
| original_request_ref | Ref | 必；正常接纳 | 原买入request |
| acceptance_ref | Ref | 必 | 真实原AcceptanceKey映射 |
| original_budget | Decimal | 必 | 原冻结B |
| buy_snapshot_ref | Ref | REAL/SHADOW正常必 | 不可变原买入快照 |
| bt_config_ref | Ref | BT必 | 固定子运行配置，非虚假snapshot |
| reservation_id | ID | 条件 | 原买入唯一预占 |
| created_at | TimeUs | 必 | 原可靠接纳 |
| capacity_state | Evidence | 必 | 原未清/关闭/迟到及完整责任证据 |
| closed_at | TimeUs | 条件 | 实际可靠关闭 |
| first_fill_at | TimeUs | 条件 | 最早可信真实正成交 |
| first_fill_evidence | Evidence | 必 | 实际首成覆盖、未首成/未知 |
| gross_buy_quantity | Decimal | 条件 | 实际毛量和 |
| weighted_buy_numerator | Ratio | 条件 | Σ(p×g)精确分子 |
| manual_locked | Bool | 条件 | 有效原人工锁，未知非false |
| manual_lock_revision | Rev | 必 | 真实锁修订 |
| manual_lock_ref | Ref | 条件 | 原本人操作/实际影响 |
| logical_buy_revision | Rev | 必 | 实际经济/责任修订 |
| impact_ref | Ref | 条件 | 原未清及依赖 |
| stable_sim_origin | Evidence | BACKTEST真实业务祖先存在必；SHADOW实际适用时 | 真实固定历史位置/计划点、BUY来源及稳定业务子序/排序版本，原随机ID只作唯一关联 |

**P04模拟用途/关系及安全保留补充：** 原scope及原真实firstFill/逻辑祖先、冻结B/容量/人工锁；BT稳定业务相对序。整体删除：专属历史按原成员及必要原事实清，不改变他scope容量。

**键、关联及索引：** PK(scope,logical_buy_id)，UQ原scope+真实AcceptanceKey/买入request映射；索引(scope,first_fill_at,logical_buy_id)、(scope,实际容量责任条件,logical_buy_id)。聚合可证同事务维护或有界派生；不建机会/firstFill/计时器表。

**生命周期、可靠效果及安全保留：** T-ACCEPT同reservation建原B/容量；首成不重复计数，有证更早迟到修正；完整责任关闭才释放，有证迟到恢复同原容量。人工锁后到share继承，不阻真实经济；目标降低不取消原责任。

**主定义与验收定位：** [PF-11](modules/portfolio/POSITION.md#pf-11)、[PF-12](modules/portfolio/POSITION.md#pf-12)、[PF-13](modules/portfolio/POSITION.md#pf-13)、[PF-14](modules/portfolio/POSITION.md#pf-14)、[PF-15](modules/portfolio/POSITION.md#pf-15)、[PF-16](modules/portfolio/POSITION.md#pf-16)、[PF-22](modules/portfolio/ECONOMICS.md#pf-22)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-26](modules/portfolio/ECONOMICS.md#pf-26)、[PF-28](modules/portfolio/ECONOMICS.md#pf-28)、[PF-31](modules/portfolio/ECONOMICS.md#pf-31)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-34](modules/portfolio/DECISION-INPUT.md#pf-34)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-47](modules/portfolio/QUERY.md#pf-47)、[PF-48](modules/portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-share"></a>

#### portfolio_share — 实际份额与精确经济basis

原份额Q/双成本/W，S唯一当前绑定、H及止损。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 真实scope |
| business_run_id | ID | 必 | 准确运行 |
| share_id | ID | 必；不可复用 | 原份额 |
| logical_buy_id | ID | 必 | 原logicalBuy |
| symbol | TEXT | 必 | 固定symbol |
| creation_allocation_ref | Ref | 必 | 原实际建立分配 |
| original_buy_basis | Ref | 必；正常份额 | 原买入快照或BT固定配置 |
| management_evidence | Evidence | 必 | 真实归并/独立边界及可信原管理历史 |
| remaining_quantity | Decimal | 条件 | 真实净余Q含尾量，异常如实保 |
| cash_cost | Ratio | 条件 | 精确剩余现金成本 |
| economic_cost | Ratio | 条件 | 精确剩余完整经济成本 |
| gross_buy_quantity | Decimal | 条件 | 原share实际毛量 |
| weighted_buy_numerator | Ratio | 条件 | 原share Σ(p×g)，W取精确比 |
| quantity_cost_evidence | Evidence | 必 | 数量/双成本/费/归属知识及原前序 |
| ownership_ref | Ref | 条件 | 当前管理归属/END映射 |
| economic_revision | Rev | 必 | 实际经济basis修订 |
| quantity_revision | Rev | 必 | 数量/分配修订 |
| created_at | TimeUs | 必 | 实际建立边界 |
| impact_ref | Ref | 条件 | 未解归属/费/保护 |
| stable_sim_origin | Evidence | BACKTEST真实业务祖先存在必；SHADOW实际适用时 | 真实原logicalBuy稳定祖先、成交观察业务序、实际分配子身份/稳定份额序及版本，原随机ID只作唯一关联 |

**P04模拟用途/关系及安全保留补充：** 原scope及logicalBuy真实关系、份额Q/双成本/W、原稳定业务祖先/分配；SH买入实际快照，BT固定配置。整体删除：专属历史按真实关系清，不强平/卖尾量、不删除共享必要原输入。

**键、关联及索引：** PK(scope,share_id)，同scope真实logicalBuy关系；原creation_allocation规范身份唯一映射实际首次建立。索引(scope,logical_buy_id,share_id)、(scope,created_at DESC,share_id)。不复制人工锁/当前snapshot/epoch/H；Q=0不自动关闭容量。

**生命周期、可靠效果及安全保留：** T-ECON按真实管理前序建立/归并。曾trackingEpoch（含未激活）或开始卖出后新到账独立share；未知不能猜。原Q/双成本/分配/回执同事务，真实资产独立已证分量不丢。结束后旧明细按PF-45安全清理。

**主定义与验收定位：** [PF-14](modules/portfolio/POSITION.md#pf-14)、[PF-15](modules/portfolio/POSITION.md#pf-15)、[PF-16](modules/portfolio/POSITION.md#pf-16)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-21](modules/portfolio/ECONOMICS.md#pf-21)、[PF-22](modules/portfolio/ECONOMICS.md#pf-22)、[PF-23](modules/portfolio/ECONOMICS.md#pf-23)、[PF-24](modules/portfolio/ECONOMICS.md#pf-24)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-26](modules/portfolio/ECONOMICS.md#pf-26)、[PF-27](modules/portfolio/ECONOMICS.md#pf-27)、[PF-28](modules/portfolio/ECONOMICS.md#pf-28)、[PF-29](modules/portfolio/ECONOMICS.md#pf-29)、[PF-30](modules/portfolio/ECONOMICS.md#pf-30)、[PF-31](modules/portfolio/ECONOMICS.md#pf-31)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-34](modules/portfolio/DECISION-INPUT.md#pf-34)、[PF-35](modules/portfolio/DECISION-INPUT.md#pf-35)、[PF-36](modules/portfolio/DECISION-INPUT.md#pf-36)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-47](modules/portfolio/QUERY.md#pf-47)、[PF-48](modules/portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-share-allocation"></a>

#### portfolio_share_allocation — 实际原买入/退出分配及前序

真实分配子身份及守恒关系，实际数量金额复用原经济分量。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| allocation_id | ID | 必；不可复用 | 原分配稳定身份 |
| root_id | ID | 必 | 原成交经济根 |
| allocation_key | TEXT | 必 | 原分配子身份/实际ordinal规范键 |
| purpose | Enum | 必 | 原scope用途 |
| business_run_id | ID | 必 | 原运行 |
| logical_buy_id | ID | 必 | 真实逻辑买入 |
| share_id | ID | 条件 | 有证实际份额，未证不选 |
| allocation_role | Enum | 必 | BUY到账/EXIT实际分配 |
| ordinal | Integer | 条件 | 实际合法固定顺序，非消息到达 |
| request_ref | Ref | 条件 | 实际原买入/退出请求及原单范围 |
| fixed_basis_ref | Ref | 条件 | 原买入依据/原固定卖出授权 |
| weight_evidence | Evidence | 必 | 实际权重、原币单位/余数守恒及毛量/价格证据 |
| predecessor_ref | Ref | 条件 | 原真实经济前序/结转成本及后继 |
| management_ref | Ref | 条件 | 原真实管理边界证据 |
| dependency_refs | Evidence | 必 | 事实/逐费/分配/前序版本 |
| allocation_revision | Rev | 必 | 实际分配修订 |
| knowledge | Evidence | 必 | 真实守恒/完整性及未解 |

P04稳定祖先复用原allocation_key、ordinal、predecessor_ref、dependency_refs及父键；dependency_refs保原实际稳定祖先引用及业务相对序，不增重复字段。

**P04模拟用途/关系及安全保留补充：** 真实原买入/退出分配父键、scope、精确守恒关系及原经济分量。整体删除：按实际分量/原根和父键顺序清专属；不扫随机ID或source推归属。

**键、关联及索引：** PK(allocation_id)，UQ(root_id,allocation_key)，同scope真实logicalBuy/share关系；索引(scope,share_id,root_id,allocation_id)、(scope,logical_buy_id,root_id)、真实request键。原毛量、quote、逐fee、成本及差额由allocation_id关联真实component；后继不任意换键。

**生命周期、可靠效果及安全保留：** 原T-ECON保存真实分配与Q/双成本/消费。按PF-22实际原币单位和固定ordinal量化守恒，缺证不猜。实际更正从最早受影响basis核完整后继，独立新仓不混；留真实必要前序及防重。

**主定义与验收定位：** [PF-14](modules/portfolio/POSITION.md#pf-14)、[PF-15](modules/portfolio/POSITION.md#pf-15)、[PF-20](modules/portfolio/ECONOMICS.md#pf-20)、[PF-21](modules/portfolio/ECONOMICS.md#pf-21)、[PF-22](modules/portfolio/ECONOMICS.md#pf-22)、[PF-23](modules/portfolio/ECONOMICS.md#pf-23)、[PF-24](modules/portfolio/ECONOMICS.md#pf-24)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-26](modules/portfolio/ECONOMICS.md#pf-26)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-34](modules/portfolio/DECISION-INPUT.md#pf-34)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-47](modules/portfolio/QUERY.md#pf-47)、[PF-48](modules/portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-funding-flow"></a>

#### portfolio_funding_flow — 运行合法资金流及流前锚

原合法AUTHORIZATION_FLOW，外部流/初始基线/END交接不重复作F。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| flow_id | ID | 必 | 真实合法流定位 |
| root_id | ID | 必 | 原授权流根 |
| purpose | Enum | 必 | 准确scope用途 |
| business_run_id | ID | 必 | 原运行 |
| operation_ref | Ref | 必 | 原本人资金命令及可靠结果 |
| flow_kind | Enum | 必 | 原本金增加/减少或留存盈利减少、合法模拟用途 |
| flow_amount | Decimal | 必 | 真实已发生有符号F，不因更正改写 |
| business_at | TimeUs | 条件 | 真实生效时点 |
| boundary_evidence | Evidence | 必 | 原业务顺序/价格及可知 |
| source_allocation_ref | Ref | 条件 | 实际认领/释放集合引用 |
| pre_nav_ref | Ref | 条件 | 原真实流前锚/实际替代投影 |
| e_before | Ratio | 条件 | 流前E |
| u_before | Ratio | 条件 | 流前U |
| v_before | Ratio | 条件 | 正v或合法零规模原锚 |
| h_before | Ratio | 条件 | 原可信高点 |
| e_after | Ratio | 条件 | 后E |
| u_after | Ratio | 条件 | 后U |
| v_after | Ratio | 条件 | 后v，零规模不算0/0 |
| h_after | Ratio | 条件 | 后高点 |
| zero_anchor_ref | Ref | 条件 | 真实合法零规模证明 |
| anchor_knowledge | Evidence | 必 | 原当时依据、替代范围及可信/未知 |
| flow_revision | Rev | 必 | 实际锚/替代投影修订 |
| receipt_ref | Ref | 必 | 实际原操作/经济回执 |

**P04模拟用途/关系及安全保留补充：** SH合法原AUTHORIZATION_FLOW+operation唯一，原流前NAV/零锚及实际类别；BT无此流，不造虚拟公共来源。整体删除：仅旧SH专属流历史可清，原真实操作及必要证据保，不以流抵销或给新周期资金。

**键、关联及索引：** PK(flow_id)，UQ(root_id)及scope+operationId一致；索引(scope,business_at DESC,flow_id)。原F及实际授权不可因锚修正而改；原当时知识保真实原回执或必要观察引用。

**生命周期、可靠效果及安全保留：** PF-09同真实来源、归属、NAV及回执提交；后继只在原完整有序闭包更新锚。非正/缺证停止可信派生、保原已发生操作；不造负U或重设1。

**主定义与验收定位：** [PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-17](modules/portfolio/RISK.md#pf-17)、[PF-18](modules/portfolio/RISK.md#pf-18)、[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-nav-state"></a>

#### portfolio_nav_state — 独立NAV当前状态

实际独立NAV和可信峰值/回撤依据，非S追踪H或完整净收益。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 原用途 |
| business_run_id | ID | 必 | 原scope |
| initial_root_id | ID | 必 | 唯一可信初始化根 |
| initial_nav_ref | Ref | 必 | 真实首锚/E0>0证据 |
| equity | Ratio | 条件 | 当前实际E，可非正 |
| units | Ratio | 条件 | 精确U，合法零规模0 |
| unit_nav | Ratio | 条件 | 当前v，U=0不造0/0 |
| high_nav | Ratio | 条件 | 可信H_nav |
| drawdown | Ratio | 条件 | 真实DD，可≥100% |
| max_drawdown | Ratio | 条件 | 最大可信DD |
| max_drawdown_ref | Ref | 条件 | 原真实观察/合法流前锚 |
| zero_scale_anchor | Evidence | 条件 | 严格全清原正v/H_nav及接续证据 |
| current_observation_ref | Ref | 条件 | 真实原观察/流锚及版本 |
| last_trusted_ref | Ref | 条件 | 最后可信历史非当前 |
| nav_knowledge | Evidence | 必 | 实际资产、价格、负担、前序及未证 |
| nav_revision | Rev | 必 | 实际值/知识/依赖修订 |
| impact_ref | Ref | 条件 | 原闭包待核范围 |

**P04模拟用途/关系及安全保留补充：** 精确U/v/H_nav/DD及真实观察/零锚/实际原修订；三用途独立。整体删除：专属当前/历史状态清，必要固定结果同原P头实际保留或依法删除，不补估值。

**键、关联及索引：** PK(scope)，准确capital；点读及实际观察/流引用索引；初始可靠才U=E0,v=H_nav=1。真实非正保值，不限制DD≤1；风险独立。

**生命周期、可靠效果及安全保留：** 合法初始化、实际观察/经济变化/调资/必要发单前核及真实更正更新必要值；不因行情tick/GET造正式轮。零规模保原锚；缺证不更新可信峰值；交还不造F，旧明细安全清理。

**主定义与验收定位：** [PF-17](modules/portfolio/RISK.md#pf-17)、[PF-18](modules/portfolio/RISK.md#pf-18)、[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)、[PF-51](modules/portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-nav-observation"></a>

#### portfolio_nav_observation — 必要实际NAV观察及可靠替代依据

原实际观察/流边界、必要更正前序，不强制每轮曲线或全行情快照。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| observation_id | ID | 必；不可复用 | 实际已保存原观察/替代记录 |
| purpose | Enum | 必 | 准确用途 |
| business_run_id | ID | 必 | 原scope |
| observation_key | TEXT | 必 | 真实原观察/计划或事实/流边界身份 |
| trigger_kind | Enum | 必 | 初始/合法观察/经济/流边界/最终实际用途 |
| business_at | TimeUs | 条件 | 真实原业务时间 |
| knowledge_boundary | Evidence | 必 | 当时可知、真实先后及实际时点 |
| m_cash | Decimal | 条件 | 实际M |
| q_base | Decimal | 条件 | 真实Q含尾量 |
| price_evidence | Evidence | 条件 | 合法p、实际时点/质量/版本 |
| liability_value | Ratio | 条件 | 实际所属未反映负担估值L |
| equity | Ratio | 条件 | 真实E |
| units | Ratio | 条件 | 真实U |
| unit_nav | Ratio | 条件 | 真实v |
| high_nav | Ratio | 条件 | 真实H_nav |
| drawdown | Ratio | 条件 | 真实DD |
| max_drawdown | Ratio | 条件 | 实际最大DD及依据 |
| flow_ref | Ref | 条件 | 原合法流/首锚/终态关系 |
| predecessor_ref | Ref | 条件 | 真实原先后，非recordId排序 |
| basis_evidence | Evidence | 必 | 原资产/价格/负担/分量/覆盖及未解 |
| projection_revision | Rev | 必 | 实际原观察或替代投影版本 |
| original_basis_ref | Ref | 条件 | 原当时判断/原值或可靠引用 |
| correction_ref | Ref | 条件 | 实际更正根及完整闭包 |
| zero_anchor_ref | Ref | 条件 | 合法零规模原锚 |

**P04模拟用途/关系及安全保留补充：** 原NavObservationKey、真实业务边界/实际经济/估值证据；BT历史位置，SH真实时序/合法PLAN/REQUIRED_ACTION/FINAL。整体删除：专属原实际观察清；原必要依赖/证据不丢；不补未观察峰。

**键、关联及索引：** PK(observation_id)，原逻辑身份(scope,observation_key)唯一归一；以原observation_id固定原观察身份，替代投影通过实际原引用及版本区分。如需独立物理历史行，采用(scope,observation_key,projection_revision)与原观察身份关联，不能让替代记录成为第二观察或改变原recordId；等价原行+原可靠效果亦可。索引(scope,business_at DESC,observation_id)、前序/flow引用。未知时点单列，不填now。

**生命周期、可靠效果及安全保留：** 合法观察/完整后继同状态、实际风险、影响及回执保存；等价无变化可复用必要值和原边界，未保存轮不补历史。更正保当时判断与替代区分，活动期不删仍需前序/流锚/峰值；结束不重算摘要。

**主定义与验收定位：** [PF-17](modules/portfolio/RISK.md#pf-17)、[PF-18](modules/portfolio/RISK.md#pf-18)、[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-25](modules/portfolio/ECONOMICS.md#pf-25)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-48](modules/portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-risk-state"></a>

#### portfolio_risk_state — 总NAV回撤配置及独立锁存

仅原NAV回撤风险，不复活四项已取消风控。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 准确用途 |
| business_run_id | ID | 必 | 原scope |
| drawdown_limit | Ratio | REAL初始必 | 本人阈值0<值≤1；模拟依P04 |
| config_revision | Rev | 条件 | 实际配置版本 |
| config_ref | Ref | 条件 | 原本人CREATE/合法配置依据 |
| latch_state | Evidence | 必 | 真实独立锁存/知识 |
| latch_generation | Rev | 条件 | 实际原原因代次 |
| latch_revision | Rev | 必 | 实际锁存修订 |
| trigger_ref | Ref | 条件 | 原触发观察/阈值/时点 |
| recovery_operation_ref | Ref | 条件 | 原本人恢复回执及原因 |
| current_basis_ref | Ref | 条件 | 真实NAV/风险适用性依据 |
| impact_ref | Ref | 条件 | 实际待核范围 |

**P04模拟用途/关系及安全保留补充：** 固定总NAV风险、真实独立锁存；BT固定不新增恢复，SH原本人恢复及独立约束。整体删除：专属历史清，不解除新运行风险、不改公共状态。

**键、关联及索引：** PK(scope)，初始阈值无默认/禁用，实际DD不限≤1；不扩大运行中修改权限。原恢复准确scope/operation/当次原因；历史原回执独立。

**生命周期、可靠效果及安全保留：** 真实触发同经济/NAV及保护可靠保存；仅原本人合法恢复解除，不因NAV恢复自动清锁；不清S主控制/A混用/T灾后。

**主定义与验收定位：** [PF-17](modules/portfolio/RISK.md#pf-17)、[PF-18](modules/portfolio/RISK.md#pf-18)、[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-33](modules/portfolio/DECISION-INPUT.md#pf-33)、[PF-37](modules/portfolio/DECISION-INPUT.md#pf-37)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-46](modules/portfolio/QUERY.md#pf-46)、[PF-49](modules/portfolio/QUERY.md#pf-49)、[PF-51](modules/portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-operation"></a>

#### portfolio_operation — P原操作及真实参与分量回执

P自有原命令及真实跨owner参与，不另建全局操作平台。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_record_id | ID | 必 | 本P原结果定位 |
| operation_domain | TEXT | 必 | 真实原操作域 |
| operation_id | TEXT | 必 | 原不可复用operationId/实际合法原处理身份 |
| participant_key | TEXT | 必 | 准确P实际参与效果键 |
| purpose | Enum | 条件 | 实际运行用途 |
| business_run_id | ID | 条件 | 原scope |
| account_id | ID | 条件 | 真实账户；公共不造run |
| operation_kind | Enum | 必 | 原PF-49四类或已确定原参与用途 |
| original_target | Evidence | 必 | 真实目标、完整规范内容/原授权 |
| dependency_refs | Evidence | 必 | 实际影响及原依赖 |
| result_knowledge | Enum | 必 | 原可靠结果知识 |
| effect_ref | Ref | 条件 | 真实资金/设置/锁/风险/生命周期/清理效果 |
| receipt_content | Evidence | 条件 | 实际前后/必要依据及原未解 |
| outer_operation_ref | Ref | 条件 | 真实T/S/A外层操作关联 |
| effect_at | TimeUs | 条件 | 可靠实际效果边界 |
| revision | Rev | 必 | 实际原结果知识修订 |

原模拟外层CREATE/START/END及删除由BT/SH拥有，原P自有及必要参与回执保最小实际原值/关联及可靠结果；原REAL T外层保持。

**P04模拟用途/关系及安全保留补充：** 原operation_domain+operation_id+participant_key；BT/SH CREATE/START/END/删除实际外层权威归BT/SH，不套原REAL T；PF-49真实原四类仅合法SH/REAL用途。整体删除：保必要可靠原操作实际值/确认/分量，不要求旧经济/份额行仍可读；不复制结果正文。

**键、关联及索引：** PK(operation_record_id)，UQ(operation_domain,operation_id,participant_key)；自有命令participant_key固定，kind/目标是核对条件；外层仅实际原稳定分量，不独立成功。索引(scope,operation_id)、真实outer_operation键。

**生命周期、可靠效果及安全保留：** PF-49只FUNDING/BUY_SETTINGS/MANUAL_LOCK/RISK_RECOVERY；CREATE/START/END/遗留/清理归T，ST-22归S，E03原解释归A。P实际参与同外层事务；同键可靠历史优先，未知核原键/封闭/新RC，不换键。

**主定义与验收定位：** [PF-02](modules/portfolio/ECONOMICS.md#pf-02)、[PF-03](modules/portfolio/ECONOMICS.md#pf-03)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-11](modules/portfolio/POSITION.md#pf-11)、[PF-16](modules/portfolio/POSITION.md#pf-16)、[PF-19](modules/portfolio/RISK.md#pf-19)、[PF-38](modules/portfolio/CAPITAL.md#pf-38)、[PF-39](modules/portfolio/LIFECYCLE.md#pf-39)、[PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-41](modules/portfolio/LIFECYCLE.md#pf-41)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-49](modules/portfolio/QUERY.md#pf-49)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-end-snapshot"></a>

#### portfolio_end_snapshot — 不可变交还前E04摘要

真实一次冻结；不复制逐份额全量，不作当前公共账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| snapshot_id | ID | 必；不可复用 | 原摘要身份 |
| business_run_id | ID | 必 | 原REAL scope |
| account_id | ID | 必 | 原真实账户 |
| symbol | TEXT | 必 | 原symbol |
| create_at | TimeUs | 必 | 实际创建 |
| first_started_at | TimeUs | 条件 | 首次START，未START不适用 |
| end_entered_at | TimeUs | 必 | 真实进入ENDING |
| ended_at | TimeUs | 必 | 实际唯一最终截止 |
| duration_us | Integer | 条件 | 已START时真实经过微秒，非UTC时点 |
| final_operation_ref | Ref | 必 | 原最终可靠操作 |
| initial_principal | Decimal | 条件 | 原初始化本金 |
| funding_totals | Parts | 必 | 真实合法资金增减分类及覆盖 |
| owned_asset_summary | Parts | 必 | 交还前M/Q/其它实际所属及负担，必要大集合用可靠引用 |
| cash_principal | Decimal | 条件 | 交还前现金本金 |
| retained_profit_cash | Decimal | 条件 | 实际现金盈利 |
| pending_classification | Decimal | 条件 | 实际待分类 |
| realized_net_profit | Ratio | 条件 | 完整实际已实现净收益 |
| remaining_buy_count | Integer | 条件 | 有余量logicalBuy去重笔数，可0 |
| remaining_quantity | Decimal | 条件 | 真实总Q含尾量 |
| remaining_cash_cost | Ratio | 条件 | 真实剩余现金成本 |
| remaining_economic_cost | Ratio | 条件 | 完整剩余经济成本 |
| valuation_price_ref | Ref | 条件 | 截止适用真实价格及可知/质量依据 |
| market_value | Ratio | 条件 | 真实Q×p |
| unrealized_profit | Ratio | 条件 | 市值−剩余economicCost，不扣未来费 |
| outstanding_summary | Parts | 必 | 实际未清买/卖单、可能H无号请求、占用、费及未证范围 |
| equity | Ratio | 条件 | 交还前E |
| units | Ratio | 条件 | 交还前U |
| unit_nav | Ratio | 条件 | 实际v，零规模锚独立 |
| high_nav | Ratio | 条件 | 实际H_nav |
| nav_return | Ratio | 条件 | 可信v−1；未START绩效N/A |
| max_drawdown | Ratio | 条件 | 真实最大DD及依据 |
| bnb_fee_quantity | Decimal | 条件 | 该周期已证BNB原币实耗 |
| bnb_fee_historical_value | Ratio | 条件 | 实际历史费USDT值及独立覆盖 |
| account_reference_ref | Ref | 必 | 原INITIAL/FINAL账户观察参考及覆盖 |
| completeness | Evidence | 必 | 各字段值/小计/UNKNOWN/N/A及原应用/未解证据 |

**P04模拟用途/关系及安全保留补充：** 原真实E04/账户观察/公共与REAL资格，不用于模拟。整体删除：全部排除，不能经模拟删除访问修改。

**键、关联及索引：** PK(snapshot_id)，UQ(business_run_id)、UQ原最终operation规范键；原portfolio_real_cycle关系。时长及计数精确非负整数，实际时序可证才计算；冻结内容不可UPDATE。

**生命周期、可靠效果及安全保留：** 仅END_FINALIZE同原子集合保存真实截止交还前值；未START不造绩效，晚事实不改。独立本人SUMMARY_DELETE，不自动30日删或级联公共责任；必要安全依据同事务最小承接。

**主定义与验收定位：** [PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-46](modules/portfolio/QUERY.md#pf-46)、[PF-48](modules/portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-cycle-asset-reference"></a>

#### portfolio_cycle_asset_reference — 期初/期末账户真实观察参考

R01/E04多资产观察摘要，不是P运行经济或A全响应镜像。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id | ID | 必 | 原REAL周期 |
| reference_phase | Enum | 必 | INITIAL/FINAL |
| asset | TEXT | 必 | 实际原资产 |
| snapshot_id | ID | FINAL必；INITIAL不适用 | 原结束摘要 |
| observed_total | Decimal | 条件 | 同边界真实总量 |
| observed_free | Decimal | 条件 | 真实可用 |
| observed_locked | Decimal | 条件 | 真实冻结 |
| observation_ref | Ref | 条件 | A原观察/准确修订 |
| observed_boundary | Evidence | 必 | 各真实时点/范围/可知性 |
| coverage | Evidence | 必 | 实际已证/未知及原摘要范围 |

**P04模拟用途/关系及安全保留补充：** 原真实E04/账户观察/公共与REAL资格，不用于模拟。整体删除：全部排除，不能经模拟删除访问修改。

**键、关联及索引：** PK(business_run_id,reference_phase,asset)，FINAL真实snapshot_id关系；INITIAL原CREATE参考。索引(snapshot_id,asset)、(business_run_id,reference_phase,asset)，原整体覆盖独立于成员，不以空表判全账户空。

**生命周期、可靠效果及安全保留：** CREATE保存INITIAL，END保存FINAL，实际可信或缺证，不事后回填。摘要删除仅删无其它用途专属参考，独立明细清理不破坏未删摘要所需依据。

**主定义与验收定位：** [PF-40](modules/portfolio/LIFECYCLE.md#pf-40)、[PF-42](modules/portfolio/LIFECYCLE.md#pf-42)、[PF-45](modules/portfolio/LIFECYCLE.md#pf-45)、[PF-46](modules/portfolio/QUERY.md#pf-46)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="portfolio-relationships"></a>

### P03 §8. Portfolio 局部ER、精确分量及跨owner接缝

```mermaid
erDiagram
    portfolio_real_active_head o|--o{ portfolio_real_cycle : protects
    portfolio_real_cycle o|--o| portfolio_capital : original_scope
    portfolio_real_cycle ||--o| portfolio_end_snapshot : freezes
    portfolio_real_cycle ||--o{ portfolio_cycle_asset_reference : references
    portfolio_public_capital o|--o{ portfolio_asset_ownership : real_account
    portfolio_capital o|--o{ portfolio_asset_ownership : run
    portfolio_capital o|--o{ portfolio_logical_buy : original_scope
    portfolio_logical_buy ||--o{ portfolio_share : original_buy
    portfolio_application ||--o{ portfolio_application_component : components
    portfolio_application o|--o{ portfolio_economic_receipt : receipt
    portfolio_economic_receipt ||--o{ portfolio_application_effect : effects
    portfolio_application o|--o{ portfolio_pending_impact : responsibility
    portfolio_application ||--o{ portfolio_share_allocation : allocation
    portfolio_share o|--o{ portfolio_share_allocation : original_share
    portfolio_reservation ||--o{ portfolio_reservation_component : resources
    portfolio_application ||--o{ portfolio_funding_source : source
    portfolio_funding_source ||--o{ portfolio_funding_allocation : claim_release
    portfolio_application ||--o| portfolio_funding_flow : managed_flow
    portfolio_capital o|--o| portfolio_nav_state : actual_nav
    portfolio_nav_state o|--o{ portfolio_nav_observation : necessary_basis
    portfolio_capital o|--o| portfolio_risk_state : independent_latch
```

ER表示实际逻辑关联，不是物理FK/级联指令；稳定活动键可有多个历史周期但当前owner至多一个。无可靠CREATE不造正常周期；真实未知保原责任。旧capital/share可安全删除而原经济根、公共责任、来源、防重仍保。模拟无真实公共资源。根未证时receipt/impact按实际原责任，allocation缺份额时保缺证。原来源释放或交接沿真实原根/原操作关系，不生成第二外部流。各引用必须按实际完整成员、原版本及原作用域核验；不授权跨owner读写私表。

#### 8.1 原真实身份及公开接缝

| 原接缝 | P实际落点及责任 |
| --- | --- |
| A [account_identity](#table-account-identity) | portfolio_real_active_head/portfolio_real_cycle/public_capital及REAL归属；原accountRef指实际exchange/environment/UID命名空间及有证稳定身份，不用Key、昵称、当前run。 |
| A [account_external_flow](#table-account-external-flow)、[account_flow_alias](#table-account-flow-alias) | EXTERNAL_FLOW唯一原账户域/sourceFlowRef；别名归一权威在A，未证原流不凭金额/时间建root。 |
| A [account_observation](#table-account-observation)、[account_delivery](#table-account-delivery) | ObservationRef+sourceRevision+固定目标及实际子范围；P原接收/应用/消费/未解独立。原目标实际接收及必要责任可靠承接才独立ACK，不以旧ACK清后继。 |
| A [account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction)、[account_mixing_release](#table-account-mixing-release) | 原核清、差异、实际原因及代次引用；P提供实际公共截面及原经济/占用/来源/消费证据。ST-22真实A/P/S原事务，逐scope原混用效果独立于P风险、S主控制。 |
| [TR-01](modules/trading/FACTS.md#tr-01)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04) | 原RealFillRoot、orderId核对及T事实修订；P原根/分量/影响/回执；T待交及P经济应用分开，P不复制T订单/Fill账。 |
| [TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-12](modules/trading/EXECUTION.md#tr-12) | 原AcceptanceKey→唯一intent/request→同一reservation/分量→适用logicalBuy；Claim、Permit、取消及真实出口归T，P不重领，只核实际原资源/责任及原消费关闭。 |
| [TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-19](modules/trading/LIFECYCLE.md#tr-19)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23) | 原T编排，P稳定活动键/生命周期/资本/来源/首锚/冻结/交接，同真实S初始/终止及T原结果/必要待办事务；无半周期。 |
| [TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-27](modules/trading/LIFECYCLE.md#tr-27) | 原本人ADJUST/COMPLETE及DETAIL_CLEANUP/SUMMARY_DELETE，P实际固定R、来源/消费、真实安全范围及原P分量回执；T原待办/外层结果独立，不凭查无或R=0判断原结果。 |
| [TR-35](modules/trading/EXECUTION.md#tr-35)、[PF-50](modules/portfolio/ECONOMICS.md#pf-50) | 实际订单/Fill/fee及疑似QSP归T；真正有证无Fill流归P，A原解释后继/待交/影响先成，P不预先应用/授权，不反查T。 |
| [TR-36](modules/trading/EXECUTION.md#tr-36)、[P早序](modules/portfolio/LIFECYCLE.md#disaster-cycle-check) | P实际必要周期成员（待START/ENDING/原创建或结束未知及确证空），稳定键/资本/末端真实保护；P提供实际证据不写第二灾后解除，保T唯一出口。 |
| [J04](modules/strategy/TAKE-PROFIT.md#st-41)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32)、[PF-33～37](modules/portfolio/DECISION-INPUT.md#pf-33) | P真实经济定义、前后实变及更正闭包，S唯一绑定/H/epoch/固定S/止损权威。无历史H转换/a,b/第二S状态。原整单M0/p0/q0来自T真实固定授权，P原单R_done/Cr来自真实分配及精确经济，qr由T实际事实证明。 |

P只使用已确定公开入口及真实中立类型；无P→T/S反向调用。P可按原合法用途读取/锁核A公开事实。MIG-3逐项核T表候选、原唯一键/原关系及A/T/P/S联合原子集合，当前不定T物理字段。

#### 8.2 经济分量、原依据与精确计算定位

| 原语义 | 实际数据要求 |
| --- | --- |
| PF-01～04 | 五类真实互斥根；source/fact/target/consumed精确组合，实际已接收/已应用/未解分别。加法delta=新可信目标−原可靠已应用值；首次须证无既有效果；未知不撤0；非加法按实际前序/目标。 |
| PF-20/21 | gross、逐费原币、实际历史价值独立；基础资产买费减少净到账，现金成本/完整成本分别。公共BNB只原币一次实际应用，不虚扣USDT、不入运行NAV。模型外及超承诺真实事实照存并限制。 |
| PF-22/23 | 真实原分配子身份/ordinal、原币单位及权重守恒；原实际消耗d和可信前序精确结转双成本，保真实尾量。多份额仅有证固定原分配；不按当前比例猜。 |
| PF-24/25 | 现金本金回收、现金盈利、完整净收益、待分类独立。未证净款不授权；真实后继依最早受影响basis及全部必要实际退出闭包，独立后续新仓不混成本；原已发生承诺及缺口保护。 |
| PF-26～31 | 完整Q/B/W/C、实际尾量、全部可信可达费情景及有限上界、精确价格/filters/固定S等真实依据；quoteExit/solvePrice纯计算，实际原固定授权由真正owner保存，不存每次报价或任意估计fee。 |
| PF-32 | R_done仅原单真实已实现完整收益；Cr含原保护范围真实未结转完整成本/尾量；qr为真实未成交名义量，不从Q推。原固定M0/p0/q0、收费情景可比上界，实际更正及独立数量保护；不重选价格/量、重复计已发生费用或自动取消。 |
| PF-15/19 | 首成最早真实业务时间及覆盖，VWAP/W=Σ(p×g)/Σg（毛量），费用/普通卖出不改；实际原未成固定报价及可能到账责任由真实原关系。统计业务日Asia/Shanghai，原firstFill/真实Fill quote/净收益按根及实际业务日修正，不按ACK归日，不恢复四项已取消风控。 |
| PF-17/18 | E=M+Q×p−L（L为运行所属未反映真实负担，非外部locked）；F为原合法调资，U_after=U_before+F/v_before；首次E0>0则U=E0,v=H_nav=1。合法零规模保原正锚，非正及DD≥100%如实，未知不填0、不用后来价格重建；更正保真实时序和原当时知识。 |
| PF-42 | 原真实截止的交还前E04不可变摘要；晚事实不改原绩效，未START不造收益/时长；实际期初末A观察参考与P归属分开。 |

ExactRatio及decimal-r01沿原精确约定（34位HALF_EVEN仅规定边界一次投影），显示值不回流。原费用/成本/P/NAV公式以实际功能主定义为准，本稿不另写第二算法。

#### 8.3 资金来源与占用条件

依据[PF-06](modules/portfolio/CAPITAL.md#pf-06)、[PF-09](modules/portfolio/CAPITAL.md#pf-09)、[PF-10](modules/portfolio/CAPITAL.md#pf-10)、[PF-43](modules/portfolio/LIFECYCLE.md#pf-43)、[PF-44](modules/portfolio/LIFECYCLE.md#pf-44)：新合格外部/可信未分配初始USDT、可靠释放本金可核活动追加及新初始化；已结束留存盈利、退出管理旧持仓出售/旧卖净回款仅新初始化，待START仍属活动。活动盈利（包括转出未分配）禁止绕道，旧买释放按原类别，未知/未清/非USDT估值不可授权。按实际有证同类来源归并、稳定原关系认领，不以任意FIFO/按比例猜混合来源。已认领或真实消耗、释放、实际仍存在的剩余量各自可核。

同一asset/实际逻辑边界的占用并集O=L+R−I+D（L实际locked、R原本地责任含适用固定R、I真实同责重合、D独立未反映负担），0≤I≤min(L,R)只是数学必要条件不是证据。已反映资产消费不再次扣；运行及公共为同一责任的两个不同资格投影，不相加扣两次。原本笔复核只用有证同原映射及真实未清需求，不能无条件加回原B或已消费。真实超额负担保实际有符号缺口；可用上界max(0,total−O)不等来源可授权量。缺完整成员或重合/来源映射证据保未知。正常模型不建逐单BNB硬预占。

已交接原固定R与实际消费独立；普通晚事实仅改实际经济/真实余责及必要D/影响，原本人ADJUST只在仍有必要责任且真实目标有证时调整，整体清零须COMPLETE的真实完整终结条件，不能借ADJUST绕过。无正固定R但有真实D/UNKNOWN不造正值。COMPLETE不返已耗金额、不新授权本金，释放实际资格按原来源规则另核。

<a id="portfolio-transactions"></a>

### P03 §9. Portfolio 实际原子集合、资源与留存

继承[共同全序](02-SYSTEM.md#coordination)和[原事务骨架](#transactions)。门外固定真实同库短只读RR必要值/引用、原本人确认及完整真实成员，关闭RR后计算；最终REAL共同短门→原operation排他→实际P稳定资格/scope与S control（同键P先S，跨键原稳定序）→A→T→P公共及运行资本（同层稳定身份排序）→实际末端logicalBuy/share/application/flow及S源/应用原全序。P资本位置不可提前取后序flow或反取A/T/S前序。模拟原scope等价顺序，不取REAL门。真实无行保护须原稳定键、真实门及DB约束，锁空不证空；集合/范围变化退出重取。门内不联网、文件I/O、分页、用户确认或大算，表排列不是新锁序。

| 原功能/边界 | 真实锁核及同一可靠写集合 |
| --- | --- |
| PF-05/07 公共首次基线 | 原稳定账户、真实首次/实际A及必要T证据、公共资本及原基线键；public_capital、ownership、必要来源、application/component及原回执/影响同事务，换Key/CREATE/灾后不重建。 |
| PF-02 T-MERGE | T原事实/待交前序、P原根或实际责任、相关影响；P pending/真实登记回执及头同T归并事务，失败整体不成；未定位影响转根无空窗。 |
| PF-03 T-ECON | 真实完整目标、前序/分配/消费/来源/影响；同一可靠application/component、receipt/effect及适用ownership/capital、share、reservation、liability、分类/统计/NAV/risk、准确pending/头。独立已证分量可先行，未齐同一闭包不能半改后放行。 |
| PF-04 直接无Fill | A原观察/固定目标及真实流身份先核，再P资本/源/根/影响；同原P接收/应用及回执/未解，释放后独立A ACK。未证根只真实接收和影响。 |
| PF-50 E03 | 同RR A原差异候选、观察/影响及P实际完整必要经济/来源；新RC A→P及末端核；A原解释后继、固定目标、影响及原回执可靠先成，P此次只核保护，不预改余额/授权，后续PF-04。 |
| PF-09 资金调整 | 原本人operation、合格实际来源/真实可用/分类及合法流前锚；operation、AUTHORIZATION_FLOW/component、funding_source/allocation、ownership/capital、funding_flow/NAV及影响/回执同提交。跨运行减/增为独立两次。 |
| PF-11 设置 | 原scope实际生命周期/设置/确认依赖，P资本及必要责任；实际未来B/target设置修订、原影响/operation同提交；NO_CHANGE不造修订，不改原B/责任。 |
| PF-38/TR-05 T-ACCEPT | T原AcceptanceKey/固定request，A/T前序→P两层真实资源及容量→末端；T唯一intent/request、P唯一reservation/component、适用logicalBuy/原B/容量与原分量回执同外层。Candidate/preview无预占。 |
| PF-10/13 消费及可靠关闭 | 真实未清/可能H、取消/终态及实际Fill/fee/旧路径；原T-ECON或原可靠关闭中更新同原消费/余责/解除及logicalBuy容量、影响/回执；有证迟到恢复原责任，公共固定R独立。 |
| PF-14/22 分配及后继 | 原FillRoot、真实子身份/ordinal、管理前序及实际完整分配；原T-ECON同事务原allocation、logicalBuy/share、数量/双成本及原应用/影响/回执；S初始绑定/阶段衔接未证不发新动作。 |
| PF-16 人工锁 | 原logicalBuy、实际全部影响及相关S/T真实保护；同一P操作可靠更新原锁/修订/影响及回执，后到继承，不复制锁或改H。 |
| PF-17/18 观察/更正 | 实际资产/负担/价格/真实观察/流及完整有序闭包；原合法观察或T-ECON/资金流事务保存实际必要nav_observation、nav_state/flow锚、risk及影响/回执；缺证不造峰值/负U/重设1。 |
| PF-19 锁存/恢复 | 真实阈值及触发证据随实际经济/NAV及头；本人恢复核当次原因代次/真实当前依据，risk_state与原operation同事务，不清S/A/T独立保护。 |
| PF-39/40 CREATE | 原稳定活动键（含空闲/未知保护）、P/S早序、A/T、公共/拟运行资本及末端；S真实初始结果与active_key/portfolio_real_cycle、capital/ownership、一次认领、INITIAL_BASELINE/NAV首锚/风险配置/期初参考、P分量及T原结果同一外层。无半周期。 |
| PF-40 START | 原待START及真实必要当前性；S实际首次启动与P周期、唯一firstStartedAt/原计划引用/回执同外层，不再认领、不重设NAV或清风险。 |
| PF-41 END_ENTRY/核对 | 原资格、本人操作/S封闭、必要A/T/P保护；原S栅栏、T禁止及P ENDING/保护修订与回执同外层，仍占资格；有限核对沿原合法work，不提前交还/冻结。 |
| PF-42/43 END_FINALIZE | 实际完整经济成员/真实截止/本人最终确认、S最终终止、T真实责任；同外层一次snapshot及期末参考、原真实资产/来源交接、同一reservation固定R/独立D、原已应用/未解/实际交接、T必要legacy、P ENDED/活动键释放及P/T原回执。不得先freeze/释放后补。 |
| PF-44 遗留ADJUST/COMPLETE | 原T当次待办、A/T前序及P固定R/真实消费/来源/影响完整集合；同外层P实际固定控制/资格投影/回执，T对应待办调整或安全删除与原结果；不重新应用Fill、不返已耗。 |
| PF-45 DETAIL_CLEANUP | 原可靠ENDED、曾冻结/交接、旧路径封闭、真实DeleteSet/ProtectedSet及原各owner锁核；仅删已证安全旧专属、承接必要原值、原清理回执同外层，不动当前公共原责任。 |
| PF-45 SUMMARY_DELETE | 独立本人原操作及真实原摘要/曾生成证明，必要安全依据承接；同外层独立删摘要及纯展示附属、portfolio_real_cycle可用性及原回执；不附带明细清理或级联。 |
| 原公共截面/ST-22混用解除 | 实际同RR必要账户成员/经济/来源/占用/应用及A/T证据，新RC早序及A→P真实锁核。ST-22同A逐scope解除及S本人结果，P只实际参与，不另写解除或清P风险。 |
| TR-36灾后 | P原稳定键/必要scope及S早序→A/T→P资本/末端，实际完整成员、旧路径/来源/应用及安全保留；P仅真实证据不写第二解除/生命周期/经济，T唯一真实守卫及决定。 |
| PF-33～37、46～49、50 GET、51 SSE | 实际同RR必要范围/原scope/权限/版本；prepare/quote/solve只读或纯计算，verifyCurrent原真实保护核依赖。GET/HEAD/SSE/预览业务写0，不造work、观察、应用、预占、恢复、清理或交易。 |

COMMIT未知沿原键及真实同一资源排他，真实旧事务/执行者/迟到路径封闭，再用新RC完整结果读取；取锁等待与读取不得依旧语句快照。查无/空行/旧ACK/同余额不证明未成；可靠提交与实际门内保护发布独立，不能可靠发布时停依赖新动作。保J10-5 B01方案A，不建第二防回退账本，不声称静默旧库回退可被任意检测。

#### 9.1 有界查询及安全留存

PF-33/34/37真实完整必要集合与同RR/新RC锁核，不以展示页或最大revision作全集。PF-46按稳定账户/symbol、实际ACTIVE/HISTORY及原scope；PF-47按实际logicalBuy/share关系。PF-48按kind、scope、实际businessAt DESC/recordId ASC，时间半开[from,to)，未知时点单列覆盖；ECONOMIC_APPLICATION按原真实分配筛选logicalBuy/share取交集，同根多share仅实际对应分量；原稳定recordId，不把每次修订当新交易；组件按ComponentKey及必要子身份升序。原资金流/应用/NAV展示为独立视图，不相加。PF-49仅原四类操作，准确原结果；PF-50 DIFFERENCE/SOURCE/ROOT沿真实A/T交付与P自有引用，不猜整页对应全部根。普通页面默认/上限100及原接口实际边界保持，动态keyset单页真实、跨页不保证固定快照；有界批量读防N+1，隐藏详情按需。readLegacyProtectionViews最多100准确T主体同RR批读P分量，不逐笔全账户核清。

普通5s刷新每资源一GET在途，SSE共享预算/退避，单连接≤128条且≤256KiB与全局资源保持，不持久SSE；通知缺口/不可证接续后有界权威重读。NAV观察沿原固定计划及经济/资金变化、必要发单前检查，不建独立高频线程、GET触发观察或强制每轮保存。实际统计从原firstFill及精确经济分量按真实业务日派生或有证同事务聚合，不存永久统计流水账。

PF-45及E05-N04：仍需当前公共/活动责任、原来源、迟到事实、已应用/消费、原回执及不可复用/旧路径证明的记录不删。可在原可靠清理事务承接必要最小真实值/引用，不以hash/最大号/冻结摘要/余额代原安全依据。合法已删、不可读、未曾有证分别；不重建旧成绩，不套REAL清理给模拟整体历史。真实保留资源无法证安全等价时不借C类改变原正确性/留存，另请Human确认。

<a id="portfolio-data-coverage"></a>

### P03 §10. 51项实际功能表级导航

只定位原业务数据，原770项功能验收及全部V/X、NOTE保持；纯计算/只读列的表是原依据，不表示新增写入。接口保持[原目录](modules/portfolio/README.md#java-api)。

| 功能 | 实际候选数据位置（原关联） | 原责任 |
| --- | --- | --- |
| [PF-01](modules/portfolio/ECONOMICS.md#pf-01) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component) | 五类原根与条件字段 |
| [PF-02](modules/portfolio/ECONOMICS.md#pf-02) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 准确待应用影响及原责任转接 |
| [PF-03](modules/portfolio/ECONOMICS.md#pf-03) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 新旧目标差额、消费与回执 |
| [PF-04](modules/portfolio/ECONOMICS.md#pf-04) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact) | A直接无Fill及独立ACK |
| [PF-05](modules/portfolio/CAPITAL.md#pf-05) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact) | 公共实际资产与基线/归属 |
| [PF-06](modules/portfolio/CAPITAL.md#pf-06) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact) | 原来源资格及多次部分认领 |
| [PF-07](modules/portfolio/CAPITAL.md#pf-07) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component) | 公共BNB原币/历史值独立 |
| [PF-08](modules/portfolio/CAPITAL.md#pf-08) | [portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application_component](#table-portfolio-application-component) | 运行现金分类及真实可周转 |
| [PF-09](modules/portfolio/CAPITAL.md#pf-09) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_operation](#table-portfolio-operation) | 合法调资与来源/归属/NAV |
| [PF-10](modules/portfolio/CAPITAL.md#pf-10) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact) | 同一原预占及两层实际并集 |
| [PF-11](modules/portfolio/POSITION.md#pf-11) | [portfolio_capital](#table-portfolio-capital)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_operation](#table-portfolio-operation) | 未来B与合法目标容量 |
| [PF-12](modules/portfolio/POSITION.md#pf-12) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_logical_buy](#table-portfolio-logical-buy) | 原请求、冻结B及容量 |
| [PF-13](modules/portfolio/POSITION.md#pf-13) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy) | 完整责任关闭及迟到恢复 |
| [PF-14](modules/portfolio/POSITION.md#pf-14) | [portfolio_reservation](#table-portfolio-reservation)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 真实分配、管理前序及份额 |
| [PF-15](modules/portfolio/POSITION.md#pf-15) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 首成、毛量VWAP/W及在途 |
| [PF-16](modules/portfolio/POSITION.md#pf-16) | [portfolio_reservation](#table-portfolio-reservation)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_operation](#table-portfolio-operation) | 唯一logicalBuy人工锁 |
| [PF-17](modules/portfolio/RISK.md#pf-17) | [portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state) | 独立E/U/v/H_nav及合法F |
| [PF-18](modules/portfolio/RISK.md#pf-18) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state) | 实际前序、零规模/非正及更正 |
| [PF-19](modules/portfolio/RISK.md#pf-19) | [portfolio_capital](#table-portfolio-capital)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation) | 独立风险与实际统计 |
| [PF-20](modules/portfolio/ECONOMICS.md#pf-20) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 实际原币资产向量及费用 |
| [PF-21](modules/portfolio/ECONOMICS.md#pf-21) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 净到账与精确双成本 |
| [PF-22](modules/portfolio/ECONOMICS.md#pf-22) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 原分配及费用量化守恒 |
| [PF-23](modules/portfolio/ECONOMICS.md#pf-23) | [portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 实际消耗及双成本结转 |
| [PF-24](modules/portfolio/ECONOMICS.md#pf-24) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 本金回收/现金盈利/完整净收益 |
| [PF-25](modules/portfolio/ECONOMICS.md#pf-25) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation) | 原前序与完整后继闭包 |
| [PF-26](modules/portfolio/ECONOMICS.md#pf-26) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 真实Q/C/B及尾量 |
| [PF-27](modules/portfolio/ECONOMICS.md#pf-27) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share) | 收费情景及有限上界，纯准备 |
| [PF-28](modules/portfolio/ECONOMICS.md#pf-28) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share) | 有效阈值与统一ExitQuote，纯计算 |
| [PF-29](modules/portfolio/ECONOMICS.md#pf-29) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share) | 精确价格及最低性，纯计算 |
| [PF-30](modules/portfolio/ECONOMICS.md#pf-30) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share) | FIXED/TRAILING保护及原复核 |
| [PF-31](modules/portfolio/ECONOMICS.md#pf-31) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share) | R05固定S/filters/H01 |
| [PF-32](modules/portfolio/ECONOMICS.md#pf-32) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 原整单保护R_done/Cr及真实qr |
| [PF-33](modules/portfolio/DECISION-INPUT.md#pf-33) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_risk_state](#table-portfolio-risk-state) | 正式轮完整实际经济依据 |
| [PF-34](modules/portfolio/DECISION-INPUT.md#pf-34) | [portfolio_capital](#table-portfolio-capital)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 选中份额应用依据 |
| [PF-35](modules/portfolio/DECISION-INPUT.md#pf-35) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_share](#table-portfolio-share) | 给定价格纯计算 |
| [PF-36](modules/portfolio/DECISION-INPUT.md#pf-36) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_share](#table-portfolio-share) | 最低保护价纯计算 |
| [PF-37](modules/portfolio/DECISION-INPUT.md#pf-37) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_risk_state](#table-portfolio-risk-state) | 实际依赖/完整成员及原本笔 |
| [PF-38](modules/portfolio/CAPITAL.md#pf-38) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_operation](#table-portfolio-operation) | 原T-ACCEPT最小事务参与 |
| [PF-39](modules/portfolio/LIFECYCLE.md#pf-39) | [portfolio_real_active_head](#table-portfolio-real-active-head)、[portfolio_real_cycle](#table-portfolio-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 唯一活动资格/原周期 |
| [PF-40](modules/portfolio/LIFECYCLE.md#pf-40) | [portfolio_real_active_head](#table-portfolio-real-active-head)、[portfolio_real_cycle](#table-portfolio-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 初始经济、来源、首锚与首次START |
| [PF-41](modules/portfolio/LIFECYCLE.md#pf-41) | [portfolio_real_active_head](#table-portfolio-real-active-head)、[portfolio_real_cycle](#table-portfolio-real-cycle)、[portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_operation](#table-portfolio-operation) | ENDING单向且保资格 |
| [PF-42](modules/portfolio/LIFECYCLE.md#pf-42) | [portfolio_real_cycle](#table-portfolio-real-cycle)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_share](#table-portfolio-share)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 交还前不可变摘要 |
| [PF-43](modules/portfolio/LIFECYCLE.md#pf-43) | [portfolio_real_active_head](#table-portfolio-real-active-head)、[portfolio_real_cycle](#table-portfolio-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_operation](#table-portfolio-operation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot) | 公共交接及同一原责任 |
| [PF-44](modules/portfolio/LIFECYCLE.md#pf-44) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 固定R独立本人ADJUST/COMPLETE |
| [PF-45](modules/portfolio/LIFECYCLE.md#pf-45) | [portfolio_real_active_head](#table-portfolio-real-active-head)、[portfolio_real_cycle](#table-portfolio-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 原明细/摘要独立安全清理 |
| [PF-46](modules/portfolio/QUERY.md#pf-46) | [portfolio_real_active_head](#table-portfolio-real-active-head)、[portfolio_real_cycle](#table-portfolio-real-cycle)、[portfolio_capital](#table-portfolio-capital)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_end_snapshot](#table-portfolio-end-snapshot)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 原周期及冻结摘要只读 |
| [PF-47](modules/portfolio/QUERY.md#pf-47) | [portfolio_reservation](#table-portfolio-reservation)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | logicalBuy/share真实详情 |
| [PF-48](modules/portfolio/QUERY.md#pf-48) | [portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot) | 原经济、资金流、NAV历史 |
| [PF-49](modules/portfolio/QUERY.md#pf-49) | [portfolio_capital](#table-portfolio-capital)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation) | P原本人操作结果 |
| [PF-50](modules/portfolio/ECONOMICS.md#pf-50) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | E03无Fill及P实际经济效果 |
| [PF-51](modules/portfolio/QUERY.md#pf-51) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_risk_state](#table-portfolio-risk-state) | 权威变化通知，不建持久SSE |

<a id="mig2-closure"></a>

### P03 §11. Portfolio 轻量化约束及开放责任

> 以下原NOTE及轻量化、数据约束继续有效；其中已完成的批次编制、候选和授权停点为历史。工程责任仍开放，实际状态见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

本批C类组织不预设最终表数，无新增A/B实质选择。避免第二钱包/账本、独立币种门、每份额复制人工锁、额外容量/机会计数平台、每次quote/solve历史、历史H转换版本库、第二订单保护权威、全量经济事件溯源、额外结束总账、永久SSE/预览/恢复/审批/统计流水平台。真实投影与已应用分量同事务，历史只保实际安全/原查询所需值及真实原前序。任何改变原正确性、留存或安全取舍须独立Human确认。

| 已认可前置NOTE | 本批落点与后续责任 |
| --- | --- |
| MIG-2-PRE-N01 | 固定父基线，MIG-1共同/A原文及原业务文件保护，补记Human认可，仅两文件。 |
| MIG-2-PRE-N02 | application/component/receipt/effect/pending及原分配，五类根、条件字段、精确差额/消费及更正；MIG-3联核T真实键。 |
| MIG-2-PRE-N03 | 公共/运行资本、ownership、来源及认领、同一reservation/分量、liability，公共BNB独立。 |
| MIG-2-PRE-N04 | logicalBuy/share/allocation及真实原B/容量、管理前序、尾量/双成本及原整单保护。 |
| MIG-2-PRE-N05 | nav_state/observation、funding_flow、risk_state、E04摘要，真实顺序、零规模/非正及独立风险。 |
| MIG-2-PRE-N06 | real_active_key/real_cycle及同一原责任交接、固定R、独立清理及安全证据，E05-N04未证不删。 |
| MIG-2-PRE-N07 | 第8/9节A/T/P/S真实原引用、公开参与/完整成员及共同全序、未知恢复；MIG-3联合T及全局ER。 |
| MIG-2-PRE-N08 | 51功能导航及770原验收，真实查询/轻量化及后续MIG-4/5和独立审核。 |

| 新NOTE | 继续开放的真实责任 |
| --- | --- |
| MIG-2-N01 | 原经济根/精确分量、真实费/成本/分配/后继及NAV顺序、来源与原占用并集的实际精度、PG约束、来源及故障证据；候选字段/算例不是工程通过。 |
| MIG-2-N02 | 稳定活动资格空键与未知、真实同库事务/成员/保护发布、原回执及交接固定R、安全保留；MIG-3对齐T实际表键、A/T/P/S完整原子集合及MIG-1-N02，E05-N04与B01原责任开放。 |
| MIG-2-N03 | 候选字段/索引/ER非物理DDL；有界集合/实际SQL及资源、最小安全保留、原全验收语义/实际链接/正式合入及独立审核、P04模拟责任按相应授权与实际证据。 |

原109功能2194验收84HTTP含5SSE/12组71方法、P01/P02 HUMAN_PASS及539验收/69场景/52NOTE、R01～R10、MIG-PRE-N01～08、MIG-1-N01～03、J01～J10原全部前置和NOTE、J10-6-N01～03/J10-N01～02/P03-N01～02、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09 A-01～03/J09-4 A-01、J10-5 B01方案A、targetCapacity表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原技术待验保持。全部工程NOT_EXECUTED；P03设计阶段已HUMAN_PASS。原编制及授权记录见[固定历史](https://github.com/ddqqbb/qsp/blob/c514e3177955b9b0c743d89d83672e7038ea97ee/docs/03-DATABASE.md#L3120)，当前实际状态见[WORKFLOW](06-WORKFLOW.md#checkpoint)。


---

<a id="trading-data"></a>
<a id="trading-candidates"></a>

### P03 §12. Trading 逐表详细设计

> 原MIG-3历史编制题注（当时DOCS_ONLY；现行DATABASE已正式合入并获整体设计验收，物理DDL及工程仍NOT_EXECUTED） · 固定父基线 c8c7a2d6（历史出处：`ddqqbb/qsp@c8c7a2d6e5e376506bc48d8a64074c56319752a9`），Tree d594bd9cd365cd1f74f1d095116935b3b5aa076f。Human正式认可MIG-2及MIG-2-N01～03、MIG-3前置PASS_WITH_NOTES/MIG-3-PRE-N01～08、九组数据责任、C类轻量化、A/T/P/S/Market实际接缝、全局ER方向及两文件白名单。Trading原37功能865验收、43HTTP含2SSE、1组7方法见[原目录](modules/trading/README.md#functions)；P03原109/2194/84HTTP含5SSE/12组71方法及P01/P02保持。仅本候选稿及WORKFLOW，MIG-4/5、正式迁移、Codex、P04/P05另授权，不执行DDL/代码/账户操作，全部工程NOT_EXECUTED。

#### 12.1 共用表示及候选组织

继承[共同词典](#p03-common-data)、[Portfolio表示](#portfolio-candidates)、[正式候选格式](#table-design)。scope=(purpose,business_run_id)，symbol为原核对条件；真实account_id为A稳定账户，完整exchange/environment/UID命名空间及真实证据不可被裸ID、绑定/Key、当前run替代。外部ID为无损TEXT，Decimal/Ratio/Integer/TimeUs/Rev/Ref/Evidence/Parts/Range按实际原条件；规范复合键提取真实索引列，带类型及无歧义编码，不能靠任意JSON/hash。REAL与模拟互斥，公共/未证原scope不造run；已经发生的模型外异常/部分真实观察须保实际证据及限制，不能因正常约束拒存。未证零与可信零独立。

T唯一原request/order/Fill/fee、真实执行责任及原待交权威；A原身份、来源/权限/核清，P原经济、占用/资产/周期，S原控制/策略/阶段各自独立；T只经现有公开入口，不反向读取他owner私表。候选字段/PK/UQ/索引并非物理DDL；同owner等价合并/拆分可优化，不预设最终表数。下表为本轮实际候选承载，而非新业务对象或表数承诺。

| 候选表 | 中文含义 | 组织依据 |
| --- | --- | --- |
| [trading_request](#table-trading-request) | 原Intent及OriginalRequest | Intent与原请求严格一对一且同一T-ACCEPT可靠成立；同一候选物理行承载两个独立原身份及接纳回执，不能独立提交半个Intent。 |
| [trading_request_subject](#table-trading-request-subject) | 原请求的真实份额及固定授权关联 | 需要检索原单的准确逻辑买入/份额关系、原固定授权范围及实际多值关联（仅原合同实际适用）；不保存P实际成本分配第二权威。 |
| [trading_dispatch_claim](#table-trading-dispatch-claim) | 真实原唯一持久Claim | REAL一request或cancel一份不可重领Claim；原OS终生排他、内存Permit和实际H是独立真实技术边界，不是持久许可。 |
| [trading_exchange_order](#table-trading-exchange-order) | 真实交易所订单事实 | 只有真实orderId可靠成立才有订单对象；未知发送保原request而非虚假单号。原scope及公共交接与真实订单身份独立。 |
| [trading_order_alias](#table-trading-order-alias) | 实际有证原订单别名及关联 | 真实多别名和后继关系需可核；原QSP唯一clientOrderId归request，外部clientId的可复用/作用域不能假设等同QSP。 |
| [trading_fill](#table-trading-fill) | 真实或模拟原成交事实 | 同一原真实/模拟Fill根唯一；交易事实在T，实际经济应用在P。 |
| [trading_fee_item](#table-trading-fee-item) | 原Fill逐项费用事实 | 原币逐费项及实际覆盖/后继；P负责完整经济、历史估值和实际差额。 |
| [trading_fact_revision](#table-trading-fact-revision) | 原事实可靠修订与必要历史依据 | 准确指定旧交付所需实际事实版本；只存实际变化/冲突/必要证据，不建全量事件溯源或逐tick传输史。 |
| [trading_merge_receipt](#table-trading-merge-receipt) | T-MERGE原输入与可靠接收结果 | 统一原接收包括A固定目标、直接响应/流、模拟及真实原责任变化；不另建T-RECEIPT发送历史或伪A观察。 |
| [trading_merge_part](#table-trading-merge-part) | 原输入实际子范围与真实事实版本关联 | 一原输入可能含多个订单/Fill/费用/责任；只保存实际可靠必要多值关系，便于完整覆盖及E03效果定位。 |
| [trading_economic_delivery](#table-trading-economic-delivery) | T至P原经济待交及准确ACK | T持久原交付与P可靠应用独立；可扫描实际待交，原事实或无Fill责任变化均可交付。 |
| [trading_cancel_operation](#table-trading-cancel-operation) | 原单张取消及真实授权 | 三类原取消授权及同一目标竞争；模拟合法生命周期收尾复用原授权，不增第四种日常取消或新订单。 |
| [trading_sim_order](#table-trading-sim-order) | 模拟原订单及真实建单边界 | 模拟与真实订单分表以保障无真实字段及独立合法时钟；原T-ACCEPT与建单同一集合。 |
| [trading_sim_observation](#table-trading-sim-observation) | 模拟唯一目标观察及实际结果 | 固定原SimObservationKey，实际可靠目标结局及可知/处理边界；不为未完成等待或每秒准备建任务。 |
| [trading_sim_coverage](#table-trading-sim-coverage) | 模拟真实观察处理范围及必要封闭依据 | 仅需要的真实有证范围及目标成员/前序完整证明；原订单观察记录及所属编排检查点不重复。 |
| [trading_legacy_pending_order](#table-trading-legacy-pending-order) | 当前E05遗留订单原责任 | 当前必要遗留待办，原request或已证外部订单责任唯一；P拥有真实原固定保留。 |
| [trading_operation](#table-trading-operation) | T原本人操作及可靠外层编排回执 | T原操作域及真实外层结果，不复制A安全/核清、P经济或S控制结果；原实际参与回执引用。 |
| [trading_impact_head](#table-trading-impact-head) | T实际事实、成员与保护资源头 | 真实账户/模拟scope实际局部保护位置及成员/事实版本，不是全系统revision、独立锁租约或全局许可。 |
| [trading_protection](#table-trading-protection) | T原影响及客观保护原因 | 复用原T保护/影响资源及operation，含真实未存、未清/旧路径及灾后原原因；不为TR-36另建专用表或防回退平台。 |

选表依据：Intent与request一对一可靠建立可合表保两个原ID；真实原授权多值关系可有证同表或实际子行；Claim唯一不可重领，与原结果分离；真实订单/模拟订单作用域及字段差别大，Fill/fee共享同原规范事实语义；真实别名、必要事实版本及原接收多事实映射是真实多值关系；经济待交与原事实/ACK不同提交；取消和当前遗留的真实责任不同生命周期；模拟观察及真实覆盖仅保原必要证据，不新建目标队列或检查点平台；T原操作、实际资源头/保护原因复用原责任与灾后合同。无专用灾后恢复表、第二发送状态表、Permit表、永久完成遗留史、通用事件溯源、每单轮询平台或P经济镜像。实际同owner等价组织以原真实键、完整性、原子性和安全保留为前提。

<a id="table-trading-request"></a>

#### trading_request — 原Intent及OriginalRequest

Intent与原请求严格一对一且同一T-ACCEPT可靠成立；同一候选物理行承载两个独立原身份及接纳回执，不能独立提交半个Intent。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| request_id | ID | 必；不可复用 | 原唯一OriginalRequest身份 |
| intent_id | ID | 必；不可复用 | 原Intent身份，一对一 |
| purpose | Enum | 必 | REAL/SHADOW/BACKTEST |
| business_run_id | ID | 必 | 准确scope，BT准确子运行 |
| symbol | TEXT | 必；不可变 | 原固定交易对 |
| account_id | ID | REAL必；模拟无 | A真实稳定账户域，环境/exchange由有证身份核 |
| source_kind | Enum | 必 | 原CANDIDATE或MANUAL，执行域另核 |
| candidate_id | ID | 条件；与manual_operation_id恰一 | 原可靠S Candidate |
| manual_operation_id | TEXT | 条件；与candidate_id恰一 | 本人原操作身份 |
| source_content | Evidence | 必 | 实际原Candidate/本人确认的完整规范内容或可靠不可变引用 |
| round_subject_ref | Ref | 自动适用必 | 原RoundKey、BUY_SLOT或准确EXIT share及原事实 |
| request_kind | Enum | 必 | 实际BUY/FIXED/TRAILING/STOP_LOSS或合法人工原kind |
| side | Enum | 必 | 原固定BUY/SELL |
| order_type | Enum | 必 | 原合同LIMIT |
| time_in_force | Enum | 必 | 原合法IOC/GTC；不是订单状态 |
| limit_price | Decimal | 必 | 精确固定量价之一 |
| quantity | Decimal | 必 | 原精确名义数量，不因当前资金/价格缩量 |
| client_order_id | TEXT | REAL必；模拟无 | 原真实同账户环境终生不复用ID |
| canonical_payload | Evidence | 必 | 完整非秘密规范业务正文含真实目标、STP、量价及原关联 |
| payload_version | TEXT | 必 | 规范序列化/实际适配业务版本 |
| payload_hash | TEXT | 必 | 原非秘密业务正文完整性辅助，非身份/等价证明 |
| rule_basis | Evidence | 必 | 真实tick/step、filters、合法参考/时钟及原固定证据 |
| authorization_basis | Evidence | 必 | 原本人确认或原策略固定授权、真实必要保护 |
| original_buy_ref | Ref | 适用时必 | 原logicalBuy/冻结B/原买入快照或BT固定配置 |
| sell_basis_ref | Ref | 自动卖出必；人工不造 | 原固定卖出依据、原Q/C/q/B、T_eff/F_eff或固定S及计划触发 |
| model_basis_ref | Ref | 模拟必；REAL不适用 | 原固定模拟条件/版本，无真实账户权限 |
| reservation_ref | Ref | 可靠接纳必 | P同一原reservation，适用logicalBuy及真实P参与回执 |
| initial_dependency_refs | Evidence | 必 | 原接纳真实各owner依赖、原本笔及当时完整保护 |
| acceptance_receipt | Evidence | 必 | 原实际固定接纳结果/完整映射、原P分量及可靠边界 |
| accepted_at | TimeUs | 必 | 真实可靠接纳业务时点，非候选时间 |
| sending_knowledge | Evidence | REAL适用 | 真实未Claim/可能H/受理等独立知识及原证据 |
| actual_order_ref | Ref | 条件 | 可靠真实order或simOrder关系；无orderId不造单 |
| responsibility_knowledge | Evidence | 必 | 实际原未清/确证未用/后继及事实/消费范围，非P释放权威 |
| responsibility_revision | Rev | 必 | 实际T责任及成员依赖修订 |
| closure_ref | Ref | 条件 | 真实原关闭、实际旧路径及P对应回执 |
| impact_ref | Ref | 条件 | 本T原未清影响 |

**P04模拟用途/关系及安全保留补充：** scope必；原candidate或manual恰一，BT仅原自动合法候选、SH人工按TR-10/11真实许可；模型引用固定、BT原配置/SH原买入snapshot条件；原acceptance_receipt、首目标及真实epoch/业务序。整体删除：按完整原请求/原事实闭包清专属；必须保留的同键操作仍可核必要原回执；已安全删除的内部历史事实明确不可取及原封闭，不能据此认定未成或造新request；REAL clientOrderId/原H责任不碰。

P04原source_content/round_subject_ref/authorization_basis承载真实BT原位置/业务子序及P实际稳定祖先引用；原scope/原固定配置与SH买入实际快照条件严格核，不增每轮ID表。

**键、关联及索引：** PK(request_id)，UQ(intent_id)。条件UQ(scope,candidate_id)或(scope,manual_operation_id)，来源恰一、类型不可互换；原kind/目标/symbol及真实账户为核对条件，不能通过换kind或重新拟价改原接纳。REAL条件UQ(account_id,client_order_id)，account_id无损指代已证真实exchange/environment/UID域；实际QSP clientOrderId不可复用，即使详情清理仍保必要原键/规范关联。索引(scope,accepted_at DESC,request_id)、(scope,实际未清责任,request_id)、(account_id,实际原责任,request_id)、实际原logicalBuy/share关联列。真实订单映射须可靠一对一；原拟ID不表示已成。依原真实源长度字符/DB约束D待验。

**生命周期、可靠效果及安全保留：** 仅原T-ACCEPT同T/P完整原子集合创建；竞争中第一可靠结果固定业务正文，后来同原源返回原结果而非重新定价/重复预占。原接纳回执与后续真实发送及订单独立；原固定内容/源不可改。真实发撤响应只沿统一T-MERGE更新实际知识；未Claim/未知不自动补发。SIM正常建单与本行同事务。保原不可复用、实际未清和可靠原结果；安全清理只去无必要展示值，不能删原键让第二接纳或Claim成立。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-06](modules/trading/EXECUTION.md#tr-06)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-32](modules/trading/QUERY.md#tr-32)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-request-subject"></a>

#### trading_request_subject — 原请求的真实份额及固定授权关联

需要检索原单的准确逻辑买入/份额关系、原固定授权范围及实际多值关联（仅原合同实际适用）；不保存P实际成本分配第二权威。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| request_id | ID | 必 | 原request |
| subject_key | TEXT | 必 | 原授权子身份，稳定且可核 |
| purpose | Enum | 必 | 原运行用途 |
| business_run_id | ID | 必 | 原准确scope |
| logical_buy_id | ID | 条件 | 适用真实原logicalBuy |
| share_id | ID | 条件 | 准确原份额，BUY新建时无share |
| original_role | Enum | 必 | 原新买/原退出/合法本人选择实际用途 |
| allocation_ordinal | Integer | 条件 | 原固定子顺序，不按到达/当前盈利改变 |
| fixed_quantity | Decimal | 条件 | 原本人/自动实际授权数量或可证范围，非实际成交分配 |
| original_buy_basis | Ref | 条件 | 原买入快照或BT固定依据 |
| fixed_exit_basis | Ref | 自动退出适用 | 原固定卖出授权及范围，人工不造自动快照 |
| original_protection | Evidence | 条件 | 真实M0/p0/q0/Q0/C0/B、尾量、费情景及精确原版本 |
| relationship_evidence | Evidence | 必 | 真实原subject及完整授权成员关系 |

**P04模拟用途/关系及安全保留补充：** 原request父键与scope/实际份额固定授权；不跨scope。整体删除：按真实父及专属成员清，保真实必要引用。

**键、关联及索引：** PK(request_id,subject_key)，准确原scope和request一致；同scope真实P logicalBuy/share引用，跨owner非私表FK。索引(scope,logical_buy_id,request_id)、(scope,share_id,request_id)及原固定授权/subject。单一常见subject可与request同表有证合并；多值行只限实际存在的原授权成员，不新增跨share或自动部分卖出功能。原实际经济分配归P。

**生命周期、可靠效果及安全保留：** T-ACCEPT同原请求可靠固定；真实历史前序与后继关系按事实保留，不能重写原授权或以新份额替旧范围。普通退出复核、PF-32/R05及查询读原关系；结束及清理保仍需实际归属、同原保护、防重的最小证据。

**主定义与验收定位：** [TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-35](modules/trading/EXECUTION.md#tr-35)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-dispatch-claim"></a>

#### trading_dispatch_claim — 真实原唯一持久Claim

REAL一request或cancel一份不可重领Claim；原OS终生排他、内存Permit和实际H是独立真实技术边界，不是持久许可。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| dispatch_key | TEXT | 必；不可复用 | 规范原REAL执行域及ORDER或CANCEL原键 |
| dispatch_kind | Enum | 必 | ORDER/CANCEL |
| request_id | ID | ORDER必；与cancel_operation_id恰一 | 原请求 |
| cancel_operation_id | ID | CANCEL必；与request_id恰一 | 原取消 |
| purpose | Enum | 必；固定REAL | 真实原scope |
| business_run_id | ID | 必 | 原运行 |
| symbol | TEXT | 必 | 原固定交易对 |
| account_id | ID | 必 | 真实稳定账户环境 |
| call_identity | TEXT | 必 | 本次合法原执行调用标识 |
| execution_session | TEXT | 必 | 进程执行session，非浏览器会话 |
| execution_nonce | TEXT | 必 | 本次实际nonce，仅非秘密防重证据，非许可材料 |
| fixed_content_ref | Ref | 必 | 原固定request/cancel完整规范正文 |
| payload_version | TEXT | 必 | 原规范版本 |
| payload_hash | TEXT | 必 | 辅助核内容，不代原键 |
| credential_ref | Ref | 必 | A原非秘密凭据及绑定/使用修订引用 |
| claim_dependencies | Evidence | 必 | 原真实核准各owner当前依据及实际责任 |
| impact_registration_ref | Ref | 条件 | 实际必要P影响登记/原责任保护；有证T-only无经济影响不造 |
| claim_evidence | Evidence | 必 | 原插入可靠效果及真实调用关系 |
| claimed_at | TimeUs | 必 | 原可靠Claim业务边界，非实际H |

**P04模拟用途/关系及安全保留补充：** 真实账户/REAL/E05原权威及安全留存。整体删除：模拟删除不读写清理；原Claim不删、真实clientOrderId不可复用。

**键、关联及索引：** PK(dispatch_key)，条件UQ(request_id)/UQ(cancel_operation_id)（两互斥分支，核完整原域/原对象）；同层稳定原资源排他。只插入，不upsert替换，不设置lease/expiry/reclaim，不删除原Claim或允许再次领取。索引(account_id,dispatch_key)、实际原request/cancel键。不得从查到行、可靠回读或commit历史推出原调用明确知道自己COMMIT成功。

**生命周期、可靠效果及安全保留：** 仅合法原正常调用在REAL门及真实前序保护内T-CLAIM，实际必要P影响同事务；明确COMMIT成功且仍同一调用，才在内存创建唯一OneShotPermit；DB锁释放但共同门保护连续至真实H或退出。Permit不序列化/重建，CAS不是H；签名、密钥、签名URL、短期材料不入库。失败/未知/重启只核原键，不能重领；H后任何传输异常保可能已发，原事实仍接纳。Claim本行不写可重领状态，实际结果在request/cancel及真实T-RECEIPT。

**主定义与验收定位：** [TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-32](modules/trading/QUERY.md#tr-32)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-exchange-order"></a>

#### trading_exchange_order — 真实交易所订单事实

只有真实orderId可靠成立才有订单对象；未知发送保原request而非虚假单号。原scope及公共交接与真实订单身份独立。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必；有证 | 真实稳定账户域 |
| symbol | TEXT | 必 | 真实交易对 |
| order_id | TEXT | 必 | 原真实orderId无损 |
| request_id | ID | 条件 | 有证QSP原request；外部无QSP不造 |
| association_knowledge | Evidence | 必 | QSP已证/外部已证/疑似未证及真实原关系 |
| original_scope_ref | Ref | 条件 | 有证原管理scope，未知不选当前run |
| ownership_context | Ref | 条件 | 原公共/运行/遗留真实关系及后继 |
| original_client_id | TEXT | 条件 | 有证外部原clientOrderId |
| side | Enum | 条件 | 实际真实方向 |
| order_type | TEXT | 条件 | 真实外部原类型，不因模型外丢事实 |
| time_in_force | TEXT | 条件 | 真实外部实际类型 |
| original_price | Decimal | 条件 | 外部实际委托价格，不覆盖原request固定值 |
| original_quantity | Decimal | 条件 | 真实外部委托量 |
| exchange_status | TEXT | 条件 | 实际外部状态，未知独立 |
| executed_quantity | Decimal | 条件 | 有证外部累计名义成交量，不造逐Fill |
| remaining_quantity | Decimal | 条件 | 有证实际名义未成交量/范围 |
| cumulative_quote | Decimal | 条件 | 有证订单累计quote，不替单Fill quote |
| business_at | TimeUs | 条件 | 原真实订单业务时间 |
| update_time_evidence | Evidence | 必 | 原源更新/观察/接收/可知时点及顺序 |
| fact_coverage | Evidence | 必 | 真实订单/Fill/逐费/字段的独立知识及范围 |
| fact_revision | Rev | 必 | T本地原订单事实修订 |
| current_revision_ref | Ref | 必 | 实际可靠事实版本及原证据 |
| responsibility_knowledge | Evidence | 必 | 实际真实未清、取消/原余责与经济独立 |
| impact_ref | Ref | 条件 | 原实际可能影响 |
| legacy_ref | Ref | 条件 | 真实公共遗留原关系，删除后保必要原引用 |

**P04模拟用途/关系及安全保留补充：** 真实账户/REAL/E05原权威及安全留存。整体删除：模拟删除不读写清理；原Claim不删、真实clientOrderId不可复用。

**键、关联及索引：** PK(account_id,symbol,order_id)即RealOrderKey，account_id指准确exchange/environment/StableAccountKey；条件UQ(request_id)只在有证同一QSP原请求对应单成立时执行，冲突原观察保留，不能因UQ拒已发生事实证据或选任意原单。索引(account_id,symbol,实际未清责任,order_id)、原scope及business_at/稳定键、request_id、legacy原关系。已证外部无QSP与疑似未证不同；源真实ID域D待验。

**生命周期、可靠效果及安全保留：** 真实原订单观察统一TR-03写。可靠新后继补原映射、不覆盖固定请求/旧原授权；同根冲突保双方及真实限制。状态终态不是Fill/fee/经济/全部取消终结。普通旧Key晚事实仍归原稳定账户，不刷新当前资格。E05交接仅改实际管理关系，不改变原order key；清理保必要真实身份、迟到映射、不可复用及未清。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-order-alias"></a>

#### trading_order_alias — 实际有证原订单别名及关联

真实多别名和后继关系需可核；原QSP唯一clientOrderId归request，外部clientId的可复用/作用域不能假设等同QSP。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| alias_id | ID | 必 | 实际有证别名关联稳定身份 |
| account_id | ID | 必 | 原真实账户域 |
| symbol | TEXT | 必 | 真实交易对 |
| alias_kind | Enum | 必 | 原有证clientId/真实别名语义及命名空间 |
| alias_value | TEXT | 必 | 源实际无损别名 |
| alias_domain | Evidence | 必 | 真实唯一作用范围、原别名事件/关联证明 |
| request_id | ID | 条件 | 有证QSP原request |
| order_id | TEXT | 条件 | 有证真实orderId；未定位仅有证原request关系 |
| alias_identity_key | TEXT | 必 | 原有证别名事实规范键，不以接收批次生成 |
| evidence_ref | Evidence | 必 | 实际原源、原事实关系及真实后继 |
| relation_revision | Rev | 必 | 准确关系修订 |
| conflict_ref | Ref | 条件 | 原不相容关系及受影响范围 |

**P04模拟用途/关系及安全保留补充：** 真实账户/REAL/E05原权威及安全留存。整体删除：模拟删除不读写清理；原Claim不删、真实clientOrderId不可复用。

**键、关联及索引：** PK(alias_id)，UQ(account_id,symbol,alias_identity_key)核实际alias_domain；QSP clientOrderId唯一权威仍trading_request(account_id,client_order_id)，不能另造可复用QSP ID。外部alias_value仅在真实唯一域获证才可作唯一关系，否则按真实事件/真实order限定索引(alias_kind,alias_value,account_id,symbol)并核歧义。准确orderId后证补同原关系，不凭近似金额/时间/查无猜归属。

**生命周期、可靠效果及安全保留：** 仅有证原别名归并同T-MERGE；原冲突/未知保实际原观察和影响，不末写改绑；未知原request→真实order后证仍同原责任。E05及清理保原迟到定位所需别名/原关系，不要求全部无安全用途外部别名永久留存。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-fill"></a>

#### trading_fill — 真实或模拟原成交事实

同一原真实/模拟Fill根唯一；交易事实在T，实际经济应用在P。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| fill_id | ID | 必；不可复用 | T稳定内部定位，非原业务根替代 |
| execution_domain | Enum | 必 | REAL/SIMULATED |
| origin_key | TEXT | 必 | 无损规范RealFillRoot或SimFillRoot |
| account_id | ID | REAL必；模拟无 | 原真实稳定账户 |
| symbol | TEXT | 必 | 原交易对 |
| trade_id | TEXT | REAL必；模拟无 | 原真实tradeId |
| real_order_id | TEXT | REAL有证时必 | 同根原真实orderId核对，冲突保原值 |
| purpose | Enum | 模拟必；REAL有证时 | 原运行用途 |
| business_run_id | ID | 模拟必；REAL有证时 | 原scope，非真实根组成 |
| sim_order_id | ID | 模拟必；REAL无 | 原simOrder |
| sim_observation_ref | Ref | 模拟必；REAL无 | 原唯一合法成交观察身份 |
| request_ref | Ref | 条件 | 真实原QSP请求及原关联知识 |
| association_evidence | Evidence | 必 | 原scope/公共/待核、原买入依据及实际关系 |
| side | Enum | 条件 | 真实方向及覆盖 |
| gross_quantity | Decimal | 条件 | 实际名义毛基础资产成交量 |
| execution_price | Decimal | 条件 | 真实成交价或合法模拟原限价 |
| actual_quote | Decimal | 条件 | 可靠原实际quote，非展示近似乘积 |
| business_at | TimeUs | 条件 | 真实原业务时点 |
| business_order_evidence | Evidence | 必 | 源精度/实际顺序/观察接收及可知性 |
| fact_knowledge | Evidence | 必 | 逐字段覆盖、冲突/真实后继及缺证 |
| fee_coverage | Evidence | 必 | 逐费完整性/最终性、TOTAL与COMPONENT关系 |
| fact_revision | Rev | 必 | 原T事实版本 |
| current_revision_ref | Ref | 必 | 真实不可变原事实/版本依据 |
| impact_ref | Ref | 条件 | 实际未解及原归属影响 |

**P04模拟用途/关系及安全保留补充：** SIMULATED原(scope,sim_order_id,原成交观察身份)唯一；全成/零成、原限价及实际费用单位；异常真实原事实不被正常约束丢弃。整体删除：按实际scope及原根/应用后继核；仅独占已核历史清，必要原安全证据保。

**键、关联及索引：** PK(fill_id)，UQ(execution_domain,origin_key)及条件UQ(account_id,symbol,trade_id) / UQ(scope,sim_order_id,原sim_observation_identity)；REAL orderId不是Fill唯一键，同根不同orderId为冲突。模拟正常全成原order至多一个有证合法成交观察；旧异常真实事实不因正常模型CHECK丢证据。索引(account_id,symbol,real_order_id,business_at DESC,fill_id)、(scope,sim_order_id,business_at DESC,fill_id)、原request键。已发生但部分身份缺证用实际原观察/责任及影响，未证真实根不立行。

**生命周期、可靠效果及安全保留：** 原T-MERGE同事实版本、待交及P影响原子保存；同根真实补全/后继/冲突不另立根，实际异常/超预占照存及限制。不可用0替缺值；业务时间与接收/ACK分开。已可靠终止旧管理不拒真实晚事实；E05保原根、原消费必要引用及真实后继。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-fee-item"></a>

#### trading_fee_item — 原Fill逐项费用事实

原币逐费项及实际覆盖/后继；P负责完整经济、历史估值和实际差额。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| fill_id | ID | 必 | 准确原Fill |
| fee_item_key | TEXT | 必 | 原真实稳定费用语义子身份 |
| fee_kind | TEXT | 条件 | 实际源类别，未知保原值 |
| asset | TEXT | 条件 | 实际费币，未证不猜 |
| amount | Decimal | 条件 | 无损有符号原币数量，负费/退款依真实证据 |
| business_at | TimeUs | 条件 | 原费用真实业务时间 |
| source_ref | Ref | 必 | 真实原观察/直接T输入或模拟合法事实 |
| source_revision | Ref | 必 | 准确实际来源修订/覆盖，不跨源比较 |
| coverage_kind | Enum | 必 | TOTAL/COMPONENT/有证其它覆盖 |
| coverage_relation | Evidence | 必 | 实际总项/子项重叠或互斥证明 |
| knowledge | Evidence | 必 | UNKNOWN/PARTIAL/KNOWN/CONFLICT及独立最终性 |
| revision_evidence | Evidence | 必 | 实际原值/后继/覆盖/冲突证据 |
| fact_revision | Rev | 必 | 本原Fill费项事实版本关联 |
| component_revision | Rev | 必 | 实际费项本地修订 |

**P04模拟用途/关系及安全保留补充：** PK(fill_id,fee_item_key)，原逐费项实际资产/amount/coverage/revision；由真实父核模拟scope，买扣base、卖扣USDT。整体删除：专属已核子项按父/真实原费用应用清，未知/共享阻删；不以删除重算费用。

**键、关联及索引：** PK(fill_id,fee_item_key)，原FillRoot间接真实唯一；不能以来源端点、费币改变或后继revision重立同原费。无可靠费项ID仅有证稳定语义键；未定位保原观察/影响。索引(fill_id,fee_item_key)、适用asset及实际受影响范围。零费须完整覆盖证据，总/分项重叠不重复计算。

**生命周期、可靠效果及安全保留：** 逐项补全/更正经TR-03事实/修订/待交/P影响同事务。真实负费、模型外收费保原值；不猜0、不把历史BNB价格当实际fee。已知原值被质疑保原值及当前限制，可靠后继按原身份。旧必要逐费及实际消费映射保留，不能只存汇总手续费。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-fact-revision"></a>

#### trading_fact_revision — 原事实可靠修订与必要历史依据

准确指定旧交付所需实际事实版本；只存实际变化/冲突/必要证据，不建全量事件溯源或逐tick传输史。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| fact_revision_id | ID | 必 | 实际可靠版本定位 |
| execution_domain | Enum | 必 | REAL/SIMULATED |
| fact_family | Enum | 必 | 原order/Fill/fee/请求或取消责任/实际模拟观察等真实对象族 |
| fact_key | TEXT | 必 | 准确原复合根或实际原责任规范键 |
| fact_revision | Rev | 必 | 本T对象真实局部修订 |
| account_id | ID | REAL适用必 | 真实稳定账户 |
| scope_ref | Ref | 条件 | 准确实际scope/归属 |
| merge_receipt_ref | Ref | 必 | 原可靠T接收或实际原责任效果 |
| source_dependency | Evidence | 必 | 实际sourceRevision/直接输入/真实模拟原观察及其范围 |
| classification | Enum | 必 | 原完成/更正/冲突等实际分类；纯重复不无意义推进 |
| immutable_fact_parts | Parts | 必 | 本实际版本所需无损值、覆盖、原关联及知识，或等价可靠原引用 |
| predecessor_ref | Ref | 条件 | 有证原祖先/真实替代关系 |
| conflict_evidence | Evidence | 条件 | 双方原实际值、关系及未知范围 |
| business_boundary | Evidence | 必 | 真实业务/源/接收可知时点及实际先后 |
| effect_ref | Ref | 条件 | 原待交/实际P影响或无经济变化证明 |
| revision_at | TimeUs | 必 | 本可靠归并实际边界 |

**P04模拟用途/关系及安全保留补充：** 原执行域+family+fact_key+revision唯一、scope_ref及真实merge receipt/前序。整体删除：真实原scope/版本/后继完整核；无必要专属修订清，真实共享/原未决保。

**键、关联及索引：** PK(fact_revision_id)，UQ(execution_domain,fact_family,fact_key,fact_revision)；实际对象family与key一致，跨源revision不数值互比。索引(fact_key,fact_revision)、真实账户/范围及原source依赖可检索列、merge_receipt_ref。只保原真实版本/安全必要证据，固定待交内容不能由最新值覆盖。

**生命周期、可靠效果及安全保留：** T-MERGE真实补全/更正/覆盖变化及冲突可靠保存；旧祖先不回退；纯重复只需原接收映射。实际未清交付、原事实归属、费用后继、E05或防重依赖时保该原版本；可用准确不可变值/可靠等价引用减重复，不以hash/最大revision替代。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-merge-receipt"></a>

#### trading_merge_receipt — T-MERGE原输入与可靠接收结果

统一原接收包括A固定目标、直接响应/流、模拟及真实原责任变化；不另建T-RECEIPT发送历史或伪A观察。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| merge_receipt_id | ID | 必；不可复用 | 原可靠归并结果身份 |
| input_key | TEXT | 必 | 原真实输入规范键，重送不变 |
| source_kind | Enum | 必 | A_DELIVERY/直接响应/直接流/合法模拟/实际原责任效果等既有原入口 |
| execution_domain | Enum | 必 | 真实或模拟 |
| account_id | ID | REAL适用必 | 原真实稳定账户 |
| scope_ref | Ref | 条件 | 真实原scope或公共/待核 |
| source_delivery_ref | Ref | A固定目标时必 | 原ObservationRef/sourceRevision/targetOwner及范围 |
| direct_origin_ref | Ref | 直接事实时必 | 实际原request/cancel响应或合法流epoch/原接收身份 |
| sim_observation_ref | Ref | 模拟适用必 | 原实际合法观察/原操作身份 |
| attribution_ref | Ref | 条件 | 真实E03原解释后继及准确原归属操作 |
| original_input | Evidence | 必 | 有界原非秘密不可变内容或可靠可读引用，hash只辅助 |
| requested_range | Range | 必 | 原实际固定输入所需完整范围 |
| accepted_range | Range | 必 | 本次真实可靠接收范围/已证空与未知分开 |
| merge_knowledge | Enum | 必 | 原MERGED/ALREADY_MERGED/CONFLICT/PENDING_EVIDENCE等可靠结果知识 |
| unresolved_scope | Range | 必 | 真实未证及承接责任范围 |
| impact_evidence | Evidence | 必 | 准确T/P原影响、实际登记与依赖关系 |
| business_boundary | Evidence | 必 | 源业务/观察/接收/可靠归并分别 |
| effect_at | TimeUs | 必 | 本次可靠归并边界 |
| receipt_revision | Rev | 必 | 原结果知识版本，已成效果不覆盖 |

**P04模拟用途/关系及安全保留补充：** 原input_key唯一，模拟scope_ref及sim_observation_ref真实必；不造A固定T-PAGE。整体删除：保实际必要原接收/防重复及原操作原值，非必要历史输入副本清；真实未清影响阻删。

**键、关联及索引：** PK(merge_receipt_id)，UQ(input_key)核真实原域/实际原输入完整内容；A固定DeliveryKey为接收身份主线；完整接收用原固定目标键，原合同允许实际部分接收时，子输入键仅由同一父DeliveryKey+实际规范不可变子范围/子身份确定，父交付始终同一，重送不以页号/次数换键；直接响应按原调用及真实原内容，直接流按有证原接收上下文，不用本地重送时钟。索引实际A delivery规范键（提取observation_id/source_revision/target_owner）、原直接origin、实际scope及原输入。真实同键异内容保冲突或退出不覆盖；原有证解释后继不同于重复运输。

**生命周期、可靠效果及安全保留：** 同T-MERGE写真实接收/事实/待交/影响及原回执；TR-09 T-RECEIPT仅此原入口特化，失败/未知不报可靠接收。可靠提交后释放锁再A ACK，直接/模拟无A ACK。部分接收/后继另核实际固定原范围；不以返回枚举或最新根值证明整项接收。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-32](modules/trading/QUERY.md#tr-32)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-merge-part"></a>

#### trading_merge_part — 原输入实际子范围与真实事实版本关联

一原输入可能含多个订单/Fill/费用/责任；只保存实际可靠必要多值关系，便于完整覆盖及E03效果定位。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| merge_receipt_id | ID | 必 | 原输入接收回执 |
| part_key | TEXT | 必 | 实际源子身份或有证原范围规范键 |
| source_part_ref | Ref | 必 | 实际原观察/响应/模拟子范围，不凭金额猜 |
| part_range | Range | 必 | 固定目标所需的实际子范围及覆盖 |
| fact_revision_ref | Ref | 条件 | 准确原事实族/根/本地事实修订 |
| responsibility_ref | Ref | 条件 | 无根/未定位实际原责任 |
| merge_classification | Enum | 必 | 原可靠重复/补全/更正/冲突/待核 |
| accepted_knowledge | Evidence | 必 | 实际接收及必要承接证明 |
| economic_delivery_ref | Ref | 条件 | 对应实际P待交/影响；有证无经济变化不造 |
| part_evidence | Evidence | 必 | 实际关系、原版本及完整性 |

**P04模拟用途/关系及安全保留补充：** PK(merge_receipt_id,part_key)，实际原源子身份及fact/责任/经济交付关联。整体删除：按真实父、原事实及交付完整成员清无必要专属；不以计数假完整。

**键、关联及索引：** PK(merge_receipt_id,part_key)，实际源子身份与目标范围准确核对；若一个子范围对应多个事实，用真实事实/责任子身份作为实际规范part_key的必要组成而非新输入。索引(actual source_part_key,merge_receipt_id)、准确fact_revision/责任/交付引用。完整性必须核固定目标所需全集及实际去重覆盖，不能COUNT相等即成功。

**生命周期、可靠效果及安全保留：** 原接收同事务保存实际必要映射；可证同内容重复引用原版本。根未证保真实未解关系，不造虚拟订单/Fill；后继有证转接无影响空窗。仅在无当前/安全/查询用途时精简，不删整项目标ACK/迟到防重需要的原范围。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-economic-delivery"></a>

#### trading_economic_delivery — T至P原经济待交及准确ACK

T持久原交付与P可靠应用独立；可扫描实际待交，原事实或无Fill责任变化均可交付。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| delivery_id | ID | 必；不可复用 | 本原交付稳定定位 |
| delivery_key | TEXT | 必 | 原实际事实根/责任及准确版本、固定目标 |
| execution_domain | Enum | 必 | REAL/SIMULATED |
| account_id | ID | REAL适用必 | 原真实稳定账户 |
| scope_ref | Ref | 条件 | 真实原运行/公共/待核 |
| target_owner | Enum | 必；固定PORTFOLIO | 不按retry改目标 |
| fact_family | Enum | 必 | 实际原事实族或无Fill原责任 |
| fact_key | TEXT | 必 | 准确原事实根或稳定责任键，非虚假Fill |
| fact_revision | Rev | 必 | T准确实际版本 |
| fact_version_ref | Ref | 必 | 真实不可变固定事实/必要责任证据 |
| source_dependency | Evidence | 必 | 准确源/事实组合、真实后继及原范围 |
| affected_range | Range | 必 | 实际公共/运行/资产及原责任影响 |
| portfolio_impact_ref | Ref | 必 | PF-02同原事务登记准确回执 |
| delivery_range | Range | 必 | 实际固定交付完整必要范围 |
| transport_knowledge | Evidence | 必 | 真实待交/已证接收/ACK/未知，与经济独立 |
| share_handoff | JSONB（真实原管理及创建接续知识） | 原需管理判断/新建接续时必有；无关原责任可空，历史空不证明已成 | 原管理待核/准确P应用键及依赖、实际新建集合及各初绑原键/可靠结果/待证或真实封闭；与transport_knowledge/ACK分开，非S权威 |
| portfolio_receipt_ref | Ref | 条件 | 准确PF-03可靠回执，不用最新版本替旧 |
| accepted_scope | Range | 条件 | 实际P已可靠接收范围及证据 |
| applied_scope | Range | 条件 | P所证实际应用范围及准确版本 |
| unresolved_scope | Range | 条件 | P可靠承接未解及实际作用范围 |
| ack_receipt | Evidence | 条件 | 该原交付准确ACK及真实对应P回执 |
| ack_at | TimeUs | 条件 | 原ACK可靠业务边界 |
| revision | Rev | 必 | 本T运输知识修订 |

**P04模拟用途/关系及安全保留补充：** 原delivery_key/固定实际factRevision和P目标范围，scope_ref可检索；真实P-ECON/ACK/未解独立。整体删除：原未完/未知或真实依赖阻删；已核必要原回执保，无必要历史清。

**键、关联及索引：** PK(delivery_id)，UQ(delivery_key)按实际原执行域+fact_family/fact_key+准确factRevision/真实必要源依赖+固定P目标规范化，真实多分量仍原固定范围；不以targetRevision、发送次数、随机ID制造第二交付。索引(实际未交条件,稳定扫描键,delivery_id)、(fact_key,fact_revision,delivery_id)、原account/scope/range。原P receipt引用核原交付及依赖完整；不能以最大revision或原ACK清后继。

**生命周期、可靠效果及安全保留：** 与T-MERGE事实、原PF-02登记及头同事务；T-CLAIM实际需P保护按原合同登记（不虚构Fill或无变化待交）。后续TR-04锁外准备、调用PF-03，准确接收及责任承接证实后释放P锁独立T ACK；应用未知先查原回执，未证保原待交。ACK不释放资源或改变事实/P pending。仅原交付已确证且无安全/恢复/后继用途时精简。

P06-F01：T-MERGE真实适用管理交付同事务登记待核；每次原应用调用前可靠登记准确原键/依赖/范围，保仍需核查的旧尝试。按(scope,实际share_handoff未完条件,稳定原扫描键,delivery_id)必要索引独立扫描，ACK已成不能排除；从P原未解影响发现真实后继补证接续仍沿原根/交付/实际依赖，非新任务表。S初绑和T对应进度可在后续同库外层事务原子提交，不重做P经济；未知按原键及真实封闭核完整原效果。实际历史T-ACCEPT卖出原subject/回执及实际生效边界复用原trading_request/subject/可靠接纳证据，保存仍被迟到/归并判断依赖的真实历史；后来零成撤单不清曾接纳事实。所有管理/创建成员确证完成或真实终结封闭才结束对应接续；未证影响/恢复/后继用途不得清。见[TR-04](modules/trading/FACTS.md#share-handoff)。

**主定义与验收定位：** [TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-cancel-operation"></a>

#### trading_cancel_operation — 原单张取消及真实授权

三类原取消授权及同一目标竞争；模拟合法生命周期收尾复用原授权，不增第四种日常取消或新订单。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| cancel_operation_id | ID | 必；不可复用 | 原取消唯一身份 |
| cancel_key | TEXT | 必 | 真实本人原操作或自动原授权/目标稳定动作键 |
| execution_domain | Enum | 必 | REAL/SIMULATED |
| purpose | Enum | 必 | 准确原scope |
| business_run_id | ID | 必 | 原运行 |
| symbol | TEXT | 必 | 原固定symbol |
| account_id | ID | REAL必；模拟无 | 原真实稳定账户域 |
| target_order_key | TEXT | 必 | 已证真实RealOrderKey或SimOrderKey |
| target_request_ref | Ref | 条件 | 有证原请求关系；非虚构未知单 |
| authorization_kind | Enum | 必 | 本人单撤/PF-32/R05，模拟原生命周期合法收尾上下文 |
| manual_operation_ref | Ref | 本人适用必 | 原本人操作及准确确认 |
| protection_basis_ref | Ref | PF-32适用必 | 真实原整单/独立数量保护证据 |
| takeover_basis_ref | Ref | R05适用必 | 原Candidate/plan/trigger及条件性替换依据 |
| authorization_evidence | Evidence | 必 | 真实原授权固定内容/当前性及实际影响 |
| fixed_cancel_content | Evidence | 必 | 准确原单张目标及原固定规范正文 |
| payload_version | TEXT | 必 | 原实际规范版本 |
| payload_hash | TEXT | 必 | 非秘密业务正文完整性辅助 |
| dependency_refs | Evidence | 必 | 登记时准确原事实/资源/原授权依赖 |
| registration_receipt | Evidence | 必 | 原可靠登记及原实际效果 |
| registered_at | TimeUs | 必 | 真实登记业务边界 |
| sending_knowledge | Evidence | REAL适用 | 实际Claim/H/响应知识，非目标终态 |
| target_fact_ref | Ref | 条件 | 实际目标原事实及后继 |
| closure_evidence | Evidence | 必 | 原未决/已证取消责任关闭及真实旧路径 |
| responsibility_revision | Rev | 必 | 原取消真实责任修订 |
| impact_ref | Ref | 条件 | 实际未清影响 |

**P04模拟用途/关系及安全保留补充：** scope及准确原单取消/本人或内部结束授权，BT截止非虚构取消，SH原全收尾真实取消。整体删除：原本人/必要可靠原操作保，专属显示清；不重新执行取消。

**键、关联及索引：** PK(cancel_operation_id)，UQ(cancel_key)按原本人operation或实际自动原授权稳定动作/原目标规范域；真实目标order key锁核完整所有未决取消（含未知/可能H/未清），同一目标最多一项相竞未清原取消；条件唯一及目标稳定排他以实际可靠状态/未知保护证明，不把不同授权标签/revision作为绕键。索引(target_order_key,实际未清条件,cancel_operation_id)、scope及真实业务时点/原操作。尚无可证真实取消对象不造单；未H确证封闭原request走原关闭。

**生命周期、可靠效果及安全保留：** 原可靠登记及实际必要P影响同事务，登记非已撤，不调用PF-38、不建新reservation。REAL唯一Claim/H；模拟原本地合法观察/取消竞争不取真实门。后继必须实际原授权充分且前次可靠关闭才允许真正新取消；取消ACK不撤销已成Fill、不释放资产、不复活Candidate。旧原取消及实际不可复用键保留，清理不打开第二次领取。

**主定义与验收定位：** [TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-32](modules/trading/QUERY.md#tr-32)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-sim-order"></a>

#### trading_sim_order — 模拟原订单及真实建单边界

模拟与真实订单分表以保障无真实字段及独立合法时钟；原T-ACCEPT与建单同一集合。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必；BACKTEST/SHADOW | 准确模拟用途 |
| business_run_id | ID | 必 | BT子运行或Shadow原scope |
| sim_order_id | ID | 必；不可复用 | 模拟订单身份 |
| request_id | ID | 必 | 唯一原模拟request |
| symbol | TEXT | 必 | 原固定symbol/base/USDT |
| model_basis_ref | Ref | 必 | 固定规则、模型版本、精确rb/rs及ub/uu、tick/step及条件真实引用 |
| submission_reference | Evidence | 必 | 合法原提交参考及原量价准备证据 |
| fixed_order_terms | Evidence | 必 | 原固定price/quantity/side/LIMIT/IOC或GTC及原授权引用（与request一致） |
| build_at_us | TimeUs | 必 | 实际合法可靠建单边界，非预览/点击/接收 |
| first_target_from | TimeUs | 必 | 原ceil到1s网格起点 |
| first_target_to | TimeUs | 必 | 原起点+1_000_000微秒 |
| build_order_evidence | Evidence | 必 | 真实原历史/实时生效顺序及执行代次、可靠建单 |
| stable_order_key | TEXT | 必 | 实际可复现相对序依据，BT不可用随机run/UUID择序 |
| stable_order_evidence | Evidence | 必 | 原建单位置/round/subject及稳定祖先关系和规则版本 |
| remaining_quantity | Decimal | 条件 | 实际可靠名义余量，异常真实保 |
| order_knowledge | Evidence | 必 | 真实可靠当前订单/封闭/可能责任 |
| observation_frontier_ref | Ref | 条件 | 有证已处理/封闭原目标范围及实际未决引用 |
| order_revision | Rev | 必 | 本T实际订单/责任版本 |
| progress_revision | Rev | 必 | 真实观察进度独立于经济影响头 |
| build_receipt | Evidence | 必 | 原可靠建单及接纳/资源完整结果引用 |
| last_observation_ref | Ref | 条件 | 实际已成原观察及证据 |
| impact_ref | Ref | 条件 | 真实原保护及待核范围 |

实际stable_order_key/evidence保BT稳定原位置/业务子序/原祖先，原请求及观察真实scope/键不变。

**P04模拟用途/关系及安全保留补充：** PK(scope,sim_order_id)、UQ(request_id)；原固定model、build_at/first_target、stable_order_key及原稳定祖先；BT真实历史位置，SH真实实时顺序。整体删除：可靠BT截止GTC/IOC真实历史与SH全收尾的原固定证据，专属历史可清；不撤单/撮合或改状态。

**键、关联及索引：** PK(scope,sim_order_id)，UQ(request_id)核原scope；first_target_from=ceilGrid(buildAtUs,1s)（整数安全、负时钟数学floorDiv及溢出核），to=from+1_000_000，真实已可靠后不改。索引(scope,实际有效责任,stable_order_key,sim_order_id)、(scope,first_target_from,stable_order_key)、request_id。真实订单/账户/Claim字段不适用；原request固定量价为权威，此处fixed_order_terms可直接用可靠引用避免重复。BT稳定序不能依随机ID或机器locale。

**生命周期、可靠效果及安全保留：** 正常模拟T-ACCEPT同一原子集合建立，初始余量仅可靠未观察有证时等于原quantity；异常已接纳未建单不自动补建/改首目标，原合法关闭或查原结果。IOC只唯一首目标，GTC未来合法秒；不改价、不partial或模拟滑点。原可靠观察/取消及经济影响同真实原事实链；重启保原单，P04负责整体生命周期/最终资格。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-06](modules/trading/EXECUTION.md#tr-06)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-32](modules/trading/QUERY.md#tr-32)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-sim-observation"></a>

#### trading_sim_observation — 模拟唯一目标观察及实际结果

固定原SimObservationKey，实际可靠目标结局及可知/处理边界；不为未完成等待或每秒准备建任务。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必；模拟 | 准确用途 |
| business_run_id | ID | 必 | 原scope |
| sim_order_id | ID | 必 | 原模拟订单 |
| target_from_us | TimeUs | 必 | 合法目标1s半开起点 |
| target_to_us | TimeUs | 必 | 原起点+1s |
| observation_id | ID | 必；不可复用 | 原稳定观察定位，非新目标 |
| fixed_market_evidence | Evidence | 必 | 真实固定内容/质量/覆盖/close或独立完整零成交/原引用 |
| clock_evidence | Evidence | 必 | BT历史可知截止或Shadow实际接收/核验/发布/处理 |
| execution_basis | Evidence | 必 | 原order/授权、控制及执行代次、原合法观察先后/真实前序 |
| membership_order_ref | Ref | 必 | 实际完整目标成员/稳定处理序及必要原前序 |
| before_remaining | Decimal | 条件 | 原真实前态余量 |
| after_remaining | Decimal | 条件 | 原可靠后态余量 |
| outcome_knowledge | Evidence | 必 | 全成/正常零成或GTC保持/有证受限/待核等真实结果、缺证和原因 |
| business_boundary | Evidence | 必 | 实际结果业务时间/生效序及原时钟，不用ACK |
| fill_ref | Ref | 条件 | 仅实际合法全成的原SimFillRoot |
| fee_basis_ref | Ref | 条件 | 适用固定模型及原量化费证据 |
| economic_delivery_ref | Ref | 条件 | 实际责任/成交变化的原待交，不造每秒经济写 |
| merge_receipt_ref | Ref | 条件 | 实际可靠原观察归并结果 |
| closure_evidence | Evidence | 条件 | 真实目标效果/旧路径封闭及未决 |
| observation_revision | Rev | 必 | 原观察知识修订，不覆盖已可靠效果 |

原clock_evidence/fixed_market_evidence及业务序、coverage引用增精确SH实际F、实际控制/处理时序及原可能影响；原真实值可读，BT不伪造LIVE接收。

**P04模拟用途/关系及安全保留补充：** 原稳定观察键(scope,simOrderId,原合法目标/责任)、真实目标范围、完整合法输入/实际close/真实质量、实际可知/处理/control/fixation依据；BT历史无实时接收、SH实际F。整体删除：专属真实观察及原结果清；未核效果、必要前序/真实依赖阻删，不补过去。

**键、关联及索引：** PK(scope,sim_order_id,target_from_us)，UQ(observation_id)及target_to_us=from+1s、网格/合法首目标核对；SimObservationKey含完整区间，target_to_us确定，不能换sourceRevision/当前close重撮。条件正常全成唯一关联原simOrder（实际异常旧事实仍保证据）；索引(scope,target_from_us,sim_order_id)、(scope,sim_order_id,target_from_us)，同目标以sim_order原stable_order_key及真实成员证据批量确定固定顺序、实际Fill/原回执。真实未完成等待不需要持久准备；真实待核须可靠保限制。

**生命周期、可靠效果及安全保留：** 仅合法原观察同T-MERGE可靠保存实际结果及适用Fill/fee/待交/影响，可靠普通GTC不符/零成交保存原观察/进度但无经济变化不造待交。已可靠结论重送原结果；仅原待核且未封闭、实际时序仍允许且确证无效果，才按同键续核。Shadow不补旧封闭秒，BT不跳；合法零成与受限结束不同，实际未用由PF-03。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-32](modules/trading/QUERY.md#tr-32)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-sim-coverage"></a>

#### trading_sim_coverage — 模拟真实观察处理范围及必要封闭依据

仅需要的真实有证范围及目标成员/前序完整证明；原订单观察记录及所属编排检查点不重复。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| coverage_id | ID | 必 | 实际必要范围证据身份 |
| purpose | Enum | 必；模拟 | 原用途 |
| business_run_id | ID | 必 | 原scope |
| coverage_kind | Enum | 必 | 原订单目标范围、完整目标成员/稳定序或已证封闭缺口的实际语义 |
| coverage_key | TEXT | 必 | 稳定原范围/目标/责任规范键 |
| sim_order_id | ID | 条件 | 实际每单范围；目标全集不造虚假订单 |
| from_us | TimeUs | 必 | 实际半开范围起点 |
| to_us | TimeUs | 必 | 真实范围终点 |
| membership_evidence | Evidence | 必 | 真实应观察集合/范围/固定排序、完整性及实际未决 |
| result_refs | Range | 必 | 实际已观察/已封闭/未处理及原回执覆盖 |
| predecessor_ref | Ref | 条件 | 可信原前序及原执行代次 |
| closure_reason | Evidence | 条件 | 实际缺口/永久封闭/不可补过去原因及依据 |
| coverage_revision | Rev | 必 | 实际范围及进度知识修订 |

原scope_ref及实际原成员、覆盖和封闭依据必须真实可检索；原F证据独立于S权威，不新增副本权威。

**P04模拟用途/关系及安全保留补充：** scope及实际coverage_kind/key、真实半开范围/应观察成员/已成未解及原前序；只在实际有证后推进，不造逐秒表。整体删除：原实际必要终结封闭由真实最小头/原回执保；无必要专属观察范围清，未知不删。

**键、关联及索引：** PK(coverage_id)，UQ(scope,coverage_kind,coverage_key)，实际范围成员/重叠及可信前序核证；索引(scope,coverage_kind,from_us,to_us)、(scope,sim_order_id,from_us)。只保存实际需要的范围/封闭证明（可复用原sim_order/observation/可靠回执等价承载），不强制每目标一行或另造全局游标/任务。大集合用原实际观察键和证据，不把单行无限集合/最大时间当完整。

**生命周期、可靠效果及安全保留：** 在原观察可靠效果或真实原封闭事务内/有证结果后才推进本T范围，不能领先；普通GTC无变化仅实际进度。对未知缺口不跳过、不可用0或新目标补；合法实际后继沿原范围核证。所属BT/Shadow/S检查点由原owner推进，T不建第二历史槽、执行者租约或最终终止。P04留存及整体删除见[P04真实安全保留](#p04-relationships)；不影响原事实应用。

**主定义与验收定位：** [TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="legacy-data"></a>
<a id="table-trading-legacy-pending-order"></a>

#### trading_legacy_pending_order — 当前E05遗留订单原责任

当前必要遗留待办，原request或已证外部订单责任唯一；P拥有真实原固定保留。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| legacy_id | ID | 必；不可复用 | 原遗留待办稳定身份 |
| account_id | ID | 必 | 原真实稳定账户域 |
| symbol | TEXT | 必 | 原交易对 |
| responsibility_key | TEXT | 必 | 实际原订单责任稳定键，QSP原request为先，外部有证order为准 |
| original_scope_ref | Ref | 必 | 原可靠结束周期来源 |
| request_id | ID | 条件 | 真实原QSP request，外部不造 |
| original_client_order_id | TEXT | 条件 | 原实际clientOrderId，未证orderId仍保 |
| order_id | TEXT | 条件 | 真实有证orderId，后证补同一责任 |
| original_order_terms | Evidence | 必 | 实际已证原方向/量价/类型及缺证 |
| claim_sending_ref | Ref | 条件 | 真实原Claim/发送知识及可能责任 |
| cancel_refs | Range | 条件 | 真实原取消关系/未决及必要证据，不复制订单 |
| fact_basis_ref | Evidence | 必 | 原已知实际成交/余量/费/状态及原版本/覆盖 |
| portfolio_protection_ref | Evidence | 必 | 原P reservation/component或实际D/UNKNOWN影响及准确引用 |
| initial_handover_protection | Evidence | 必 | 原交接时实际固定保留值/范围或UNKNOWN、来源及回执，只读历史 |
| end_entry_operation_ref | Ref | 必 | 原END_ENTRY |
| final_operation_ref | Ref | 必 | 原END_FINALIZE及原完整交接 |
| ended_at | TimeUs | 必 | 同原唯一真实截止 |
| handover_evidence | Evidence | 必 | 实际原成员/交接/已应用及未清真实关系 |
| responsibility_revision | Rev | 必 | 实际当前待办及原事实关系修订 |
| pending_range | Range | 必 | 真实尚需核对范围/影响及必要后继 |
| latest_operation_ref | Ref | 条件 | 原本人reconcile/ADJUST真实结果引用 |

**P04模拟用途/关系及安全保留补充：** 真实账户/REAL/E05原权威及安全留存。整体删除：模拟删除不读写清理；原Claim不删、真实clientOrderId不可复用。

**键、关联及索引：** PK(legacy_id)，UQ(account_id,symbol,responsibility_key)，有证QSP条件UQ(request_id)，有证order条件UQ(account_id,symbol,order_id)；须实际原责任映射/锁核所有别名及竞争，未证保限制，不能因填后证order_id新建另一legacy。若真实复合身份冲突，保原观察和未解，不靠UQ强行合并。索引(account_id,symbol,legacy_id)、request/order/client实际关系、真实原scope。P固定R/消费/当前资格读原P公开方法；T原交接值为历史引用非第二权威。

**生命周期、可靠效果及安全保留：** TR-22同真实最终交接原子集合建立必要待办，后续真实晚事实更新同一原责任，不自动解除/缩R或删待办。TR-24原显式核对/预览不改R；TR-25本人ADJUST同P实际固定控制及原T回执，COMPLETE有证全清安全删除，不维持完成逐笔遗留史。已删除后仍需的原request/Claim/订单根/别名、P已应用/来源/真实原回执保其原对象或同事务安全承接；不复活旧出口。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-operation"></a>

#### trading_operation — T原本人操作及可靠外层编排回执

T原操作域及真实外层结果，不复制A安全/核清、P经济或S控制结果；原实际参与回执引用。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_record_id | ID | 必 | T原结果稳定定位 |
| operation_domain | TEXT | 必 | 真实原域（准确运行/REAL初始化公共/LEGACY/灾后等原域） |
| operation_id | TEXT | 必；不可复用 | 原本人或合法实际原操作身份 |
| operation_kind | Enum | 必 | 已确定原用途，非绕同键维度 |
| account_id | ID | REAL适用条件 | 真实稳定账户；安装级可无 |
| purpose | Enum | 条件 | 实际运行用途 |
| business_run_id | ID | 条件 | 准确原scope，CREATE未成/公共不造 |
| symbol | TEXT | 条件 | 原实际symbol，不适用省略 |
| original_target | Evidence | 必 | 完整规范非秘密目标/本人确认及必要实际期望修订 |
| dependency_refs | Evidence | 必 | 原真实确认影响、固定实际前序/成员/范围 |
| result_knowledge | Evidence | 必 | 可靠原结果及实际未证/拒绝区别 |
| effect_receipt | Evidence | 条件 | 实际T原效果、原前后及真正分量/实际结果 |
| participant_refs | Range | 条件 | 实际A/P/S可靠分量或原真实外层关系，非复制结果 |
| execution_generation_ref | Ref | 条件 | 原合法执行代次/真实封闭证据 |
| prepared_scope_ref | Ref | 条件 | 同原CREATE拟scope关联，仅真需要稳定原键；不表示成功 |
| resource_effect_ref | Ref | 条件 | 原请求/取消/legacy/生命周期/清理/保护实际引用 |
| business_at | TimeUs | 条件 | 可靠实际业务时点 |
| publication_knowledge | Evidence | 条件 | 实际保护/结果发布知识，不伪造DB与非DB原子 |
| closure_evidence | Evidence | 条件 | 实际旧事务/执行者/迟到路径封闭，真实原未知 |
| revision | Rev | 必 | 原结果知识版本 |

原BT/SH终结、删除实际参与关联准确外层原操作，非REAL操作域；本人可靠回执保持，已封合法删内部原事实不可取不重放。

**P04模拟用途/关系及安全保留补充：** 原域/键/准确scope、本人MANUAL_EXIT/MANUAL_CANCEL及实际BT/SH结束/删除参与引用（外层归BT/SH），原真实结果同提交。整体删除：原本人及参与可靠效果最小原值保，实际历史不可取不改原效果。

**键、关联及索引：** PK(operation_record_id)，UQ(operation_domain,operation_id)，domain按各原主定义的真实身份规范（REAL_CREATE公共原域不依赖新run，后成scope为核对/关联；LEGACY保原域及原目标；灾后原installation/data及真实保护域）；kind/目标/期望版本为核对条件而非换键。索引(scope,operation_id)、实际公共原账户/legacy/原protection稳定关联键；不把当前Key/当前run替原历史。真实T接收可用原merge_receipt，无重复通用原操作记录。

**生命周期、可靠效果及安全保留：** 原TR-32仅MANUAL_EXIT/MANUAL_CANCEL；TR-18原周期/准备/LEGACY域及独立清理，TR-36原灾后域。TR-33/34绑定原A安全operation权威，TR-35 E03原A归属operation权威；T只核真实必要原参与/归并引用，不存第二本人结果。预览0持久写。原T操作可靠结果同外层实际各owner集合提交，未知保持原键/旧路径封闭/新RC；实际发布独立。删除显示不改原可靠效果。

**主定义与验收定位：** [TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-19](modules/trading/LIFECYCLE.md#tr-19)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-32](modules/trading/QUERY.md#tr-32)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-impact-head"></a>

#### trading_impact_head — T实际事实、成员与保护资源头

真实账户/模拟scope实际局部保护位置及成员/事实版本，不是全系统revision、独立锁租约或全局许可。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| head_key | TEXT | 必 | 真实T资源范围稳定规范键 |
| execution_domain | Enum | 必 | REAL/SIMULATED；安装级保护仍为REAL范围，不新增执行域 |
| account_id | ID | REAL账户域条件必 | 真实A账户，未证安装级无 |
| purpose | Enum | 条件 | 准确真实运行用途 |
| business_run_id | ID | 条件 | scope范围才有 |
| symbol | TEXT | 条件 | 实际资源范围适用 |
| installation_data_ref | Ref | 条件 | 真实安装/数据非秘密身份，非虚构账户 |
| range_evidence | Evidence | 必 | 真实可能依赖范围、成员完整性及实际写者 |
| fact_revision | Rev | 必 | 本范围实际T事实头 |
| membership_revision | Rev | 必 | 必要成员插入/删除及关系变化头 |
| impact_revision | Rev | 必 | 实际T相关影响/保护头 |
| execution_revision | Rev | 必 | 原真实责任/执行侧保护及必要封闭 |
| progress_revision | Rev | 条件 | 模拟实际进度，独立于经济影响 |
| published_basis_ref | Ref | 条件 | 真实权威已提交头及实际发布证据引用，非许可 |
| updated_at | TimeUs | 必 | 真实本owner可靠变化时点 |
| simulation_seal_ref | Ref | 已有模拟T头且实际可靠永久封闭必 | 原准确scope、真实BT截止或SH全未结/异常封闭、原外层终结及实际原责任证据 |
| history_delete_ref | Ref | 已有模拟头DELETING/DELETED必 | 原准确外层删除封闭及原operation |
| history_body_state | Enum | 已有模拟头必；RETAINED/DELETING/DELETED | 原实际历史可用性 |

原head_key及实际purpose/scope/symbol、fact/membership/impact/execution/progress revision和真实range_evidence保持权威，原实际请求/订单/观察/交付/保护所有写者受同一资源；真实S/P资格门及原T最终锁核为真实合取，不用单头充授权。删除保实际已有最小原T头与simulation_seal_ref、原实际必要范围/修订及history_delete_ref/body_state；原不必要published_basis_ref/范围显示正文依法清，保真实永久封闭与原回执。没有实际T头且确证无任何T责任者不造新头。原REAL/账户/安装head不改。

**键、关联及索引：** PK(head_key)，按真实scope/账户/安装必要资源规范且条件列可核；各Rev本头独立，不能跨owner、scope比较。索引(account_id,实际相关范围键)、(scope,head_key)、实际安装保护引用。完整性须实际写者受原资源/共同门保护，不能用最大head证明无新成员；无行也须真实稳定键/门及约束。

**生命周期、可靠效果及安全保留：** 仅实际相关变化同原T事实/接纳/Claim保护/交接/原影响更新对应头；有证纯进度不推进经济影响，普通读取不刷新。非DB真实守卫、未存响应和实际发布独立核证，不能用DB头存在证明实际有效。未知保限制，清理不丢实际防重及保护。

**主定义与验收定位：** [TR-01](modules/trading/FACTS.md#tr-01)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-06](modules/trading/EXECUTION.md#tr-06)、[TR-07](modules/trading/EXECUTION.md#tr-07)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-14](modules/trading/SIMULATION.md#tr-14)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-19](modules/trading/LIFECYCLE.md#tr-19)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="table-trading-protection"></a>

#### trading_protection — T原影响及客观保护原因

复用原T保护/影响资源及operation，含真实未存、未清/旧路径及灾后原原因；不为TR-36另建专用表或防回退平台。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| protection_ref | ID | 必 | 实际原保护/影响稳定身份 |
| protection_key | TEXT | 必 | 真实原原因/原责任/实际恢复关联规范键 |
| protection_kind | Enum | 必 | 既有实际T原影响/未知执行/真实灾后客观保护用途 |
| head_key | TEXT | 必 | 准确T实际范围资源 |
| account_id | ID | 条件 | 真实A账户有证才有 |
| scope_ref | Ref | 条件 | 真实相关scope/公共/待核，不造虚拟run |
| installation_ref | Ref | 灾后实际适用必 | 真实非秘密安装身份 |
| data_ref | Ref | 灾后实际适用必 | 真实非秘密数据及存储身份引用 |
| original_trigger_ref | Ref | 必 | 实际原恢复/故障/输入责任及真实稳定关联 |
| affected_range | Range | 必 | 真实可能受影响REAL/模拟范围；不可缩小保实际全集 |
| origin_evidence | Evidence | 必 | 真实触发/原已知或缺证、实际时点及范围 |
| necessary_evidence | Evidence | 必 | 原实际必要可核证据及不可变引用/缺失区间/旧路径 |
| protection_revision | Rev | 必 | 原原因真实修订 |
| protection_knowledge | Evidence | 必 | 实际有效/可靠决定/实际发布已证或UNKNOWN独立 |
| effect_operation_ref | Ref | 条件 | 原可靠准确解除/原处理操作 |
| successor_ref | Ref | 条件 | 真实同原因后继或独立真实新原因关联 |
| impact_registration_ref | Ref | 条件 | 实际需P保护的原准确影响及登记 |
| recorded_at | TimeUs | 条件 | 可靠记录时点，不等真实触发 |

**P04模拟用途/关系及安全保留补充：** 真实head_key及scope_ref、原触发/范围/必要证据及原影响，实际未解明确。整体删除：实际未解阻删，必要永久封闭/防重保真实原证据；已证无必要旧专属保护可清。

**键、关联及索引：** PK(protection_ref)，UQ(protection_key)核真实原域及恢复/责任内容；真实新原因需实际原证据，后继保同ref；索引(head_key,实际有效/未解,protection_ref)、真实installation/data、account/原责任关系。灾后原因/证据可复用原真实保护/operation；若多值证据确需分行仅原实际有证子关系，不造专用恢复表或独立外部锚。原因行查无/不可读不证安全。

**生命周期、可靠效果及安全保留：** 实际守卫在可靠原因保存前即拒新真实发撤；H在先保真实可能责任。未存直接输入/真实保护无法可靠保存时先停依赖新增动作；真实原后继按实际保护登记/归并。TR-36仅准确本人原因可靠决定/回执及实际守卫发布才有效解除；其它原因、S恢复门、A混用、P风险与原责任保持；不重领Claim、自动交易、修库/防任意静默回退。必要原证据和实际保护/防重安全保留。

**主定义与验收定位：** [TR-02](modules/trading/FACTS.md#tr-02)、[TR-03](modules/trading/FACTS.md#tr-03)、[TR-04](modules/trading/FACTS.md#tr-04)、[TR-05](modules/trading/EXECUTION.md#tr-05)、[TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09)、[TR-11](modules/trading/EXECUTION.md#tr-11)、[TR-12](modules/trading/EXECUTION.md#tr-12)、[TR-13](modules/trading/EXECUTION.md#tr-13)、[TR-15](modules/trading/SIMULATION.md#tr-15)、[TR-16](modules/trading/SIMULATION.md#tr-16)、[TR-17](modules/trading/SIMULATION.md#tr-17)、[TR-18](modules/trading/LIFECYCLE.md#tr-18)、[TR-20](modules/trading/LIFECYCLE.md#tr-20)、[TR-21](modules/trading/LIFECYCLE.md#tr-21)、[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23)、[TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-27](modules/trading/LIFECYCLE.md#tr-27)、[TR-28](modules/trading/QUERY.md#tr-28)、[TR-29](modules/trading/QUERY.md#tr-29)、[TR-30](modules/trading/QUERY.md#tr-30)、[TR-31](modules/trading/QUERY.md#tr-31)、[TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34)、[TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36)、[TR-37](modules/trading/QUERY.md#tr-37)；对应原功能及全部实际验收保持；只读/纯计算/编排关联不意味着新增本表业务写，见[37功能导航](#trading-data-coverage)。

<a id="trading-relationships"></a>

### P03 §13. Trading 局部逻辑ER、原关系及精确证据

```mermaid
erDiagram
    trading_request ||--o{ trading_request_subject : fixed_subject
    trading_request o|--o| trading_exchange_order : proven_order
    trading_request ||--o| trading_sim_order : simulated_only
    trading_request o|--o| trading_dispatch_claim : order_claim
    trading_cancel_operation o|--o| trading_dispatch_claim : cancel_claim
    trading_exchange_order o|--o{ trading_order_alias : proven_alias
    trading_request o|--o{ trading_order_alias : original_request
    trading_exchange_order o|--o{ trading_fill : real_order
    trading_sim_order o|--o{ trading_fill : sim_order
    trading_sim_order ||--o{ trading_sim_observation : target
    trading_sim_observation o|--o| trading_fill : proven_full_fill
    trading_fill ||--o{ trading_fee_item : original_fee
    trading_merge_receipt ||--o{ trading_merge_part : source_parts
    trading_merge_receipt ||--o{ trading_fact_revision : actual_changes
    trading_fact_revision o|--o{ trading_merge_part : exact_version
    trading_fact_revision ||--o{ trading_economic_delivery : fixed_delivery
    trading_exchange_order o|--o{ trading_cancel_operation : real_target
    trading_sim_order o|--o{ trading_cancel_operation : sim_target
    trading_request o|--o| trading_legacy_pending_order : original_responsibility
    trading_exchange_order o|--o| trading_legacy_pending_order : proven_order
    trading_sim_order o|--o{ trading_sim_coverage : actual_ranges
    trading_impact_head ||--o{ trading_protection : actual_causes
    trading_operation o|--o{ trading_protection : actual_result
```

条件基数为实际逻辑关系而非物理FK。ORDER/CANCEL Claim恰一，真实/模拟order与Fill分支互斥；未证订单或根时保原观察/责任/影响，不造虚拟行。正常模拟必须原T-ACCEPT同时可靠建立SimOrder（图中可空仅不同执行域、已知异常或安全保留后关系）；已发生事实有关系冲突保实际证据及限制，不因约束拒存。原各关系准确scope、symbol、稳定账户、原业务键及修订核对，历史清理不能级联Claim、不可复用键、未交及遗留责任。原operation与request/cancel/外层回执按实际原域引用，不要求全部物理FK。直接T事实无A observation，不造假A delivery/ACK。

#### 13.1 真实执行与经济依据

| 原合同 | 数据承载及边界 |
| --- | --- |
| [TR-01](modules/trading/FACTS.md#tr-01)、[TR-05](modules/trading/EXECUTION.md#tr-05) | AcceptanceKey来源恰一、intentId/requestId一对一，原完整业务正文及实际接纳回执固定。REAL clientOrderId同有证账户环境终生不复用。真实Order/Fill不含当前run、Key或revision；同根不同orderId为冲突。 |
| [TR-02](modules/trading/FACTS.md#tr-02) | 逐费项稳定语义键、原币、有证总/分项关系、原sourceRevision及本地factRevision分开；未知非0，同值真实覆盖变化可推进事实。P/M负责历史估值及经济，T不建第二成本。 |
| [TR-03/04](modules/trading/FACTS.md#tr-03) | 原固定输入及实际子范围、准确版本、待交与P可靠登记同事务；准确可靠接收、应用、未解及ACK独立。不以最新版重构旧待交。 |
| [TR-06](modules/trading/EXECUTION.md#tr-06)、[TR-07](modules/trading/EXECUTION.md#tr-07) | 自动BUY LIMIT IOC原完整B、固定精确量价/规则；退出LIMIT GTC固定完整合法量及T_eff/F_eff或R05固定S、实际费用保护。门外准备/原接纳/最终当前性独立；不重价或重复预占，不另写算法。 |
| [TR-08](modules/trading/EXECUTION.md#tr-08)、[TR-09](modules/trading/EXECUTION.md#tr-09) | 终生OS FileLock、全程序共同门、唯一持久Claim、同调用明确COMMIT成功才内存Permit/CAS及真实不可撤回H。非秘密固定业务正文与签名材料分开；Permit/密钥/签名不入库。T-RECEIPT仅T-MERGE原特化。 |
| [TR-10](modules/trading/EXECUTION.md#tr-10)、[TR-11](modules/trading/EXECUTION.md#tr-11) | 本人实际份额/量价、低价提醒及原确认；本人/PF-32/R05独立取消授权竞争同一目标排他，未可靠orderId先查原request。原取消不建新reservation。 |
| [TR-12](modules/trading/EXECUTION.md#tr-12) | 可靠未交接/未受理、实际终态、完整Fill/fee覆盖、真实旧路径及原经济回执；原无Fill责任交付由P派生确定未用及容量，不造Fill/新根或直接释放命令。 |
| [TR-13](modules/trading/EXECUTION.md#tr-13)、[PF-32](modules/portfolio/ECONOMICS.md#pf-32) | 原整单M0/p0/q0/Q0/C0/B及原固定卖出/费用/保护范围。qr由T真实名义未成交事实、R_done/Cr由P原分配/经济；不以Q/step、普通BNB现价、partial或当前H重定。条件性替换仅原真实同责范围及假设，不新预占；原闭包后新合法轮/接纳才新止损。 |
| [TR-14](modules/trading/SIMULATION.md#tr-14)～[TR-17](modules/trading/SIMULATION.md#tr-17) | 固定模型及合法参考、真实buildAtUs/唯一首目标、原观察/全成或零成、模拟费用及合法业务时序；无真实账户/Claim，P04独立编排与终态保持。 |
| [TR-18](modules/trading/LIFECYCLE.md#tr-18)～[TR-22](modules/trading/LIFECYCLE.md#tr-22)、[TR-23](modules/trading/LEGACY.md#tr-23) | T原外层本人operation、实际P/S分量回执及同一真实截止/原责任映射；P唯一周期/经济/摘要，S真实栅栏。未知保原键/资格；后证orderId仍同一遗留。 |
| [TR-24](modules/trading/LEGACY.md#tr-24)、[TR-25](modules/trading/LEGACY.md#tr-25)、[TR-26](modules/trading/LIFECYCLE.md#tr-26)、[TR-27](modules/trading/LIFECYCLE.md#tr-27) | 本人按需核对及ADJUST/COMPLETE、独立清理，P固定R与实际消费独立，T保真实原引用及安全防重，不留额外完成遗留史。 |
| [TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34) | T实际编排同RR/新RC完整相关责任，A原绑定、凭据及原回执权威；不复制A安全或因换Key重立经济。 |
| [TR-35](modules/trading/EXECUTION.md#tr-35)、[TR-36](modules/trading/EXECUTION.md#tr-36) | E03真实解释后继及归并/P影响；灾后复用原保护/operation，真实连续性、原不可复用及实际决定/守卫发布独立，B01方案A不新增防回退账本。 |

真实H后DNS/TLS/超时/HTTP5xx及原-1006/-1007等不确证响应保可能已发，不重新签名/发送；确证未交接须实际封闭全部旧路径，确证未受理须真实来源充分证据。禁retry/redirect/auth replay/fallback/代理重送，网络门外；真实时钟候选60s采样、样本年龄≤60s、不确定度≤250ms、recvWindow=5000ms均为原待验初值。只有本次原调用明确COMMIT成功才创建Permit，DB锁释放但共同门连续至H或退出；CAS/签名/入队/日志非H。A READ_HANDOFF不是H，真实取证走A已认可J08公开工作及实际预算；旧TR-12/J07的“后续J08”按已编制实际原合同解释。旧Key晚事实不刷新当前资格。

#### 13.2 共同模拟精确时间、量化与原责任

TR-14～17：buildAtUs为真实受保护合法生效时点，整数微秒ceil到1s网格，首目标[a,a+1_000_000)固定，整秒不跳。IOC只该目标，GTC后续合法未封闭秒；不以最大时间跳未决。BT固定历史钟（HISTORICAL_AVAILABLE_AT_CLOSE不伪造LIVE接收），Shadow实际接收/核验/发布/处理序分别保。完整合法新TRADE close作代理，BUY X≤price、SELL X≥price且原保护充分才按原限价全成；完整有证零成交可无close，CARRIED_CLOSE、高低价不作新价。未完成/缺证不判普通零成；有证受限封闭独立。普通GTC不符/零成保实际观察/进度、不制造经济待交或影响修订。原合法模拟全成单不再第二成交。实际rb/rs各必填0～5%精确比例，ub/uu为实际正记账单位非LOT step；BUY feeBase=ceil(q×rb/ub)×ub、netBase=q−feeBase须正，SELL feeQuote=ceil(quote×rs/uu)×uu、netQuote=quote−feeQuote不得负，仍须原全部保护。买仅基础资产费，卖仅USDT，无真实公共BNB。实际原业务时点BT为合法历史生效边界（通常endExclusive），Shadow为真实处理生效时刻，不用ACK。真实同一目标完整旧单按有证固定稳定序，BT不能用新run随机UUID排序；只有确系同一业务边界且实际先后不能证，沿原合法旧观察先控制；不把未知冒充同边界。检查点可落后不领先原可靠T/P/S结果，P04拥有槽、最终生命周期及整体历史删除，本批不复制。

<a id="trading-transactions"></a>

### P03 §14. Trading 实际数据操作及原子集合

继承[SYSTEM共同全序](02-SYSTEM.md#coordination)、[原事务骨架](#transactions)。门外固定真实内容/必要全集/原确认及依赖，最终真实同库新RC按原全序取得原资源与实际当前性；预览、纯准备及普通GET不持久写。真实原子集合不得拆成半提交。

| 原边界 | 真实可靠写入集合及独立后续 |
| --- | --- |
| TR-01/02 | 门外归一与费项比较，实际事实保存只经T-MERGE。 |
| TR-03 T-MERGE | T merge_receipt/part、实际order/alias/Fill/fee/版本/经济待交、T头及P PF-02准确影响登记同事务，失败整体不提交。 |
| TR-03 A ACK | T实际固定目标完整接收及责任承接有证后释放原锁，独立A ACK；直接/模拟无A ACK。 |
| TR-04 经济交付 | 固定原待交版本、P原影响及真实必要范围；P独立T-ECON实际前序/差额/投影/未解及回执。 |
| TR-04 经济ACK | 释放P事务后T按准确delivery/依赖/真实P回执核完整接收及未解承接，独立ACK，非经济或释放写。 |
| TR-05 T-ACCEPT | 原AcceptanceKey与固定请求/实际授权，T request/subject/回执、P唯一reservation及适用logicalBuy/容量/影响同外层。 |
| TR-06/07 | 门外精确量价准备及真实当前性短核，不重复预占/重定价。 |
| TR-08 T-CLAIM | REAL唯一原Claim及实际必要PF-02保护同提交；同调用明确COMMIT成功才Permit。 |
| TR-08/09 H | DB事务释放、共同门连续保护至真实H/退出，门→limiter，门外唯一传输；未知保可能责任，不重领或重送。 |
| TR-09 T-RECEIPT | 原响应/真实本地结局进入同T-MERGE，发送知识/实际事实/待交/P影响与原回执。 |
| TR-10 | 原本人量价/选择/确认、原T-ACCEPT及唯一预占；可靠登记非成交。 |
| TR-11 | 同目标全部未清排他、原授权/固定取消/回执及必要P影响同事务；REAL独立Claim/H，模拟有序本地效果。 |
| TR-12 责任事实 | 实际终结/未交接/未受理、真实覆盖/旧路径，T-MERGE实际责任版本及原待交/P影响，不造Fill。 |
| TR-12/PF-03/10/13 | P同事务推导实际消费/确定未用解除/容量闭包、影响及回执，T后续原ACK，T不直接释放。 |
| TR-13 | 原条件性替换/同责假设及实际合法旧封闭或取消，不建新预占/订单；真实闭包后独立新轮。 |
| TR-14 | 模拟T-ACCEPT同sim_order/真实buildAtUs/首目标/原固定条件及P资源/回执；异常半集合不补造。 |
| TR-15/16 | 原合法目标/完整有序成员，T-MERGE实际observation、余量、适用Fill/fee/待交及P影响；正常无实变GTC仅观察/进度。 |
| TR-17 | 原执行代次、真实已成阶段及范围/封闭，T只自身事实及必要范围；所属编排检查点不领先，不替P04释放槽/资格。 |
| TR-18 evidence | 原真实本人需求及A有界work/合法Market原需求登记结果，非核清、资金授权或START；预览不取证。 |
| TR-18 CREATE | P稳定资格/初始经济/一次认领/NAV首锚、S真实固定初始快照/计划及T外层结果同事务。 |
| TR-19 START | P同周期唯一首次时点、S真实首次anchor/原控制及T原回执；不重新认领或清风险。 |
| TR-20 END_ENTRY | 原本人确认、P ENDING及S真实栅栏/T禁止旧推进、回执同事务，仍占资格。 |
| TR-21 | 原有限核对，真实同RR固定实际完整T/P/S/A，最终预览不冻结/交接。 |
| TR-22/23 END_FINALIZE | 唯一真实截止、S终止、P冻结/归属来源/同一预占转公共及活动释放、T必要遗留/原回执同事务；T在P暂定结果后用已持T资源写，不反取。 |
| TR-24 | 本人原显式核对及合法A需求，真实后续原链；预览不调整R。 |
| TR-25 | P实际固定R/来源资格/回执，T同一待办调整或安全删及原结果同外层，不重跑Fill/返已耗。 |
| TR-26 | 真实ENDED/曾冻结/交接/旧路径，A/T/P/S真实DeleteSet/ProtectedSet、必要安全承接及原回执同外层。Claim/不可复用/当前公共依赖不删。 |
| TR-27 | 独立本人SUMMARY_DELETE，P实际原摘要及专属展示安全删除、原存在性/回执，T原外层结果；不附带明细或级联。 |
| TR-33/34 | 门外真实同RR及技术文件准备，A→T→P新RC实际完整成员；只A关系/栅栏/回执及实际发布为权威，不复制A。 |
| AC-06/07 N3 | A原attempt/计量，T同RR本地完整截面+P公开截面+A源/工作，锁外比较，新RC A→T→P实核后A发布/差异/候选/回执；失败按FAILURE_ONLY。 |
| TR-35 E03 | 有A原观察：A解释后继/固定目标/影响先成；直接T事实：A解释、T归并及P原影响同外层，无假A observation/ACK；无Fill走P。 |
| TR-36 | 真实灾后原原因/本人操作，P/S早序→A→T→P，实际完整证据及旧路径，T原决定/头/回执同外层，实际守卫发布独立，其他owner只给证据。 |
| TR-28～32/35/36 GET及37 SSE | 原准确目标及有界同RR/真实原结果，0获取、恢复、Claim/H、经济应用、清理或交易。 |

#### 14.1 实际有界查询及原资源

原本地100责任键/128对象键批为C类技术候选非业务上限；真正完整成员在短RR固定、锁外计算，新RC真实保护，不跨RR拼页，不能永久跳过久远GTC/未清。A原每账户单work/单网络在途、8页/12读/30s、单次≤5s且剩余、16端点范围/24h、旧G预留2页、已知剩余IP20%、真实退避及每slice最多2比较尝试保持，由A实际计量，不复制T预算。仅合法需求取证，READ_HANDOFF与真实H独立。

TR-28真实orderRef为准确复合RealOrderKey/SimOrderKey，TR-29原requestId核scope及实际源，TR-30 fillRef为真实FillRoot并核实际orderRef；未证orderId只能原请求/责任，不能用clientId/legacyId冒充。原OPEN_RESPONSIBILITY/RETAINED与UNRESOLVED/RETAINED分别筛选，logicalBuy/share按实际关联，原businessAt半开及稳定键，不用当前symbol或接收/ACK时间替代；fee/cancel按实际原稳定子身份有界。TR-31当前遗留按真实账户/原legacyId，原P readLegacyProtectionViews同RR至多100主体批读，不逐单扫全账户；原交接R与当前R、真实消费/D/未知独立。TR-32原本人操作结果及公共TR-18、AC-12/19、TR-36准确原域，不改原目标。TR-35 DIFFERENCE/SOURCE/FACT沿真实A/T映射及原版本，P目标不伪T事实。TR-36 SUMMARY/CAUSES/CAUSE/EVIDENCE按原installation/data/protectionRef/revision及真实证据族/原引用/子身份有界读原证据，不装无限JSON或另建恢复平台。

HTTP默认/上限100及各实际用途保持，动态keyset单页真实、跨页不承诺同快照；未知时点单列，显示tie-break非原经济顺序。普通5s/每资源一GET在途，SSE临时每连接≤128条且≤256KiB及全局预算，缺口促有界重读，无持久通知表，无GET/SSE/预览隐式恢复。实际源时效不因普通读取/ACK刷新。

<a id="trading-data-coverage"></a>

### P03 §15. 37项实际Trading功能数据导航

只定位原37功能的数据责任，不新增接口/验收；原865项验收按主定义完整保留，纯计算/只读/编排关联不意味着本表业务写。原[公开方法](modules/trading/README.md#java-api)与全部HTTP/SSE保持。

| 功能 | 实际数据位置（原关联） | 原责任 |
| --- | --- | --- |
| [TR-01](modules/trading/FACTS.md#tr-01) | [trading_request](#table-trading-request)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_impact_head](#table-trading-impact-head) | 真实复合根、原请求及别名 |
| [TR-02](modules/trading/FACTS.md#tr-02) | [trading_exchange_order](#table-trading-exchange-order)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_protection](#table-trading-protection) | 逐费项、覆盖及可靠后继 |
| [TR-03](modules/trading/FACTS.md#tr-03) | [trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 统一归并/原接收/影响及待交 |
| [TR-04](modules/trading/FACTS.md#tr-04) | [trading_exchange_order](#table-trading-exchange-order)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 准确P回执及独立经济ACK |
| [TR-05](modules/trading/EXECUTION.md#tr-05) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_sim_order](#table-trading-sim-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 原AcceptanceKey/固定请求及P同事务 |
| [TR-06](modules/trading/EXECUTION.md#tr-06) | [trading_request](#table-trading-request)、[trading_sim_order](#table-trading-sim-order)、[trading_impact_head](#table-trading-impact-head) | 自动买入固定精确量价/B |
| [TR-07](modules/trading/EXECUTION.md#tr-07) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_exchange_order](#table-trading-exchange-order)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_sim_order](#table-trading-sim-order)、[trading_impact_head](#table-trading-impact-head) | 自动退出固定S及原整单保护 |
| [TR-08](modules/trading/EXECUTION.md#tr-08) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 唯一Claim、同调用Permit/H |
| [TR-09](modules/trading/EXECUTION.md#tr-09) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 真实一次传输及T-RECEIPT |
| [TR-10](modules/trading/EXECUTION.md#tr-10) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_exchange_order](#table-trading-exchange-order)、[trading_fill](#table-trading-fill)、[trading_sim_order](#table-trading-sim-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head) | 本人退出原确认 |
| [TR-11](modules/trading/EXECUTION.md#tr-11) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 单张取消及同目标竞争 |
| [TR-12](modules/trading/EXECUTION.md#tr-12) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 原责任关闭、无Fill交付及确定未用 |
| [TR-13](modules/trading/EXECUTION.md#tr-13) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | R05条件性替换及原闭包 |
| [TR-14](modules/trading/SIMULATION.md#tr-14) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head) | 模拟接纳/建单及唯一首目标 |
| [TR-15](modules/trading/SIMULATION.md#tr-15) | [trading_request](#table-trading-request)、[trading_fill](#table-trading-fill)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 唯一合法目标及实际结果 |
| [TR-16](modules/trading/SIMULATION.md#tr-16) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 原模拟全成/零成、费用及交付 |
| [TR-17](modules/trading/SIMULATION.md#tr-17) | [trading_request](#table-trading-request)、[trading_fill](#table-trading-fill)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 真实顺序、范围/恢复及P04执行侧 |
| [TR-18](modules/trading/LIFECYCLE.md#tr-18) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | REAL准备/CREATE及原结果 |
| [TR-19](modules/trading/LIFECYCLE.md#tr-19) | [trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head) | 原独立START |
| [TR-20](modules/trading/LIFECYCLE.md#tr-20) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 单向ENDING及旧路径栅栏 |
| [TR-21](modules/trading/LIFECYCLE.md#tr-21) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 有限核对/最终只读准备 |
| [TR-22](modules/trading/LIFECYCLE.md#tr-22) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 本人最终结束及原子交接 |
| [TR-23](modules/trading/LEGACY.md#tr-23) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | E05同一原责任初始待办 |
| [TR-24](modules/trading/LEGACY.md#tr-24) | [trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 遗留显式核对/预览 |
| [TR-25](modules/trading/LEGACY.md#tr-25) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | ADJUST/COMPLETE及安全删除 |
| [TR-26](modules/trading/LIFECYCLE.md#tr-26) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 原旧明细安全清理 |
| [TR-27](modules/trading/LIFECYCLE.md#tr-27) | [trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 独立冻结摘要删除 |
| [TR-28](modules/trading/QUERY.md#tr-28) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 真实订单列表/详情 |
| [TR-29](modules/trading/QUERY.md#tr-29) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 原请求与执行知识 |
| [TR-30](modules/trading/QUERY.md#tr-30) | [trading_request_subject](#table-trading-request-subject)、[trading_exchange_order](#table-trading-exchange-order)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 真实Fill/逐项fee |
| [TR-31](modules/trading/QUERY.md#tr-31) | [trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 当前遗留及P同责读取 |
| [TR-32](modules/trading/QUERY.md#tr-32) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_operation](#table-trading-operation) | 原本人操作结果 |
| [TR-33](modules/trading/ACCOUNT-BINDING.md#tr-33) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 绑定/可信同账户换钥 |
| [TR-34](modules/trading/ACCOUNT-BINDING.md#tr-34) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 安全解绑 |
| [TR-35](modules/trading/EXECUTION.md#tr-35) | [trading_request](#table-trading-request)、[trading_request_subject](#table-trading-request-subject)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | E03真实归属及原归并效果 |
| [TR-36](modules/trading/EXECUTION.md#tr-36) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_order_alias](#table-trading-order-alias)、[trading_fill](#table-trading-fill)、[trading_fee_item](#table-trading-fee-item)、[trading_fact_revision](#table-trading-fact-revision)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_merge_part](#table-trading-merge-part)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 灾后原原因/决定及真实发布 |
| [TR-37](modules/trading/QUERY.md#tr-37) | [trading_request](#table-trading-request)、[trading_dispatch_claim](#table-trading-dispatch-claim)、[trading_exchange_order](#table-trading-exchange-order)、[trading_fill](#table-trading-fill)、[trading_merge_receipt](#table-trading-merge-receipt)、[trading_economic_delivery](#table-trading-economic-delivery)、[trading_cancel_operation](#table-trading-cancel-operation)、[trading_sim_order](#table-trading-sim-order)、[trading_sim_observation](#table-trading-sim-observation)、[trading_sim_coverage](#table-trading-sim-coverage)、[trading_legacy_pending_order](#table-trading-legacy-pending-order)、[trading_operation](#table-trading-operation)、[trading_impact_head](#table-trading-impact-head)、[trading_protection](#table-trading-protection) | 临时权威通知 |

<a id="joint-data-keys"></a>

### P03 §16. A/T/P/S 联合数据键及实际承载收口

本节为MIG-3授权内共同引用及有证等价接缝澄清。MIG-1/2原题注及第1～11节逐字保留，原五类经济根、已应用/来源资格/责任、功能/接口及安全不变量保持。正式P02对象仅引用[实际DATABASE](#strategy-data)，J04与J08～J10专项的正式定向合入归MIG-4/5。新细化字段/键仍为候选，不执行DDL，实际关系/约束及工程D待验。

#### 16.1 跨owner原键及可检索关系

| 原身份/关联 | 联合规范及权威 |
| --- | --- |
| StableAccountKey | [account_identity](#table-account-identity)唯一有证exchange/environment/UID命名空间及稳定身份，account_id无损指代完整域；binding/credential独立。T真实request/Order/Fill/Claim及P公共/周期核同域。未证身份隔离，公共不造run。 |
| scope及活动资格 | scope=(purpose,business_run_id)，symbol为不可变核对条件，REAL原稳定账户；[portfolio_real_active_head](#table-portfolio-real-active-head)=(account_id,symbol)，[portfolio_real_cycle](#table-portfolio-real-cycle)独有可靠生命周期，T/S引用；未知/空闲真实保护独立于有无行；模拟P04独立。 |
| S源/应用/轮/候选 | [strategy_config](#table-strategy-config)源与revision、[strategy_snapshot](#table-strategy-snapshot)实际固定快照、[strategy_candidate](#table-strategy-candidate)准确(scope,candidateId)及round/subject；T AcceptanceKey(scope,sourceKind,真实candidateId或manualOperationId)恰一，同一原源唯一intent/request，不回写S消费状态。 |
| 原接纳及P占用 | [trading_request](#table-trading-request)保intentId/requestId及原接纳结果；[portfolio_reservation](#table-portfolio-reservation)按准确执行域/request规范键唯一，reservationId只P权威。原request_ref不随交接/取消/Claim重建；[portfolio_logical_buy](#table-portfolio-logical-buy)按(scope,logicalBuyId)与原买入request/AcceptanceKey映射，冻结B不等当前B。 |
| 份额及授权 | [portfolio_share](#table-portfolio-share)=(scope,shareId)、原logicalBuy/买入依据；[trading_request_subject](#table-trading-request-subject)仅真实原授权成员，[portfolio_share_allocation](#table-portfolio-share-allocation)拥有实际成交分配；[strategy_share_state](#table-strategy-share-state)拥有当前绑定/epoch/H/固定S/trigger。原买入依据与本次卖出固定依据独立，人工不造自动快照，BT固定子运行内容不造REAL/SHADOW快照。 |
| 真实请求/取消/Claim | QSP clientOrderId原真实稳定账户环境终生不复用，RealOrderKey=account域+symbol+orderId；[trading_cancel_operation](#table-trading-cancel-operation)原键及同目标全部未清排他；[trading_dispatch_claim](#table-trading-dispatch-claim)仅REAL原request/cancel恰一。原payload、调用及可能H与原Claim真实证据保，Permit无持久表示。 |
| 真实订单/Fill/fee | [trading_exchange_order](#table-trading-exchange-order)真实订单键，[trading_fill](#table-trading-fill) RealFillRoot=account域+symbol+tradeId，核orderId不并入根；[trading_fee_item](#table-trading-fee-item)原Fill根+真实feeItemKey。P [portfolio_application](#table-portfolio-application) REAL_FILL origin_key必须同T真实根语义编码；T内部fill_id/P内部root_id不强行同UUID，实际原根关系可核。 |
| 模拟订单/Fill | [trading_sim_order](#table-trading-sim-order) scope+simOrderId及唯一原request，[trading_sim_observation](#table-trading-sim-observation) scope+simOrderId+1s target；SimFillRoot=scope+simOrderId+原合法成交观察身份，P SIM_FILL同键语义。无真实账户/clientOrderId/Claim/BNB，BT子run不能代父任务。 |
| A无Fill流 | [account_external_flow](#table-account-external-flow)、[account_flow_alias](#table-account-flow-alias)真实归一sourceFlowRef；P EXTERNAL_FLOW直接A目标，不经T，不造订单。P AUTHORIZATION_FLOW(scope,operationId)、INITIAL_BASELINE公共/运行各自原键；结束/固定R解除不造新F。 |
| P应用及消费 | [portfolio_application_component](#table-portfolio-application-component)原稳定ComponentKey/实际子身份、准确source/fact/target/consumed；[portfolio_economic_receipt](#table-portfolio-economic-receipt)准确原交付/操作与依赖、接收/应用/未解范围，T仅真实P回执引用。无Fill责任效果见16.3。 |
| 来源及交接 | [portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)真实来源根/子身份及实际认领/释放/交接。END仅沿原真实来源及原操作/实际子关系承接类别，不为纯交接造外部根或F；多来源按真实有证关系，未知限制。 |
| 原遗留 | [trading_legacy_pending_order](#table-trading-legacy-pending-order)原责任键，QSP原request/clientOrderId或已证外部真实order，后证orderId只补关系；[portfolio_reservation_component](#table-portfolio-reservation-component)固定R与真实消费独立，T原交接值只历史。删除待办后保原不可复用身份/迟到关系及必要防重。 |
| 操作域及分量 | A [account_operation](#table-account-operation)、P [portfolio_operation](#table-portfolio-operation)、T [trading_operation](#table-trading-operation)、S [strategy_operation](#table-strategy-operation)各自原域+operationId，kind/目标核对，真实外层与参与回执对应；不新增全局操作表。 |
| Market原证据 | [market_kline](#table-market-kline)、[market_source_control](#table-market-source-control)、[market_quality_issue](#table-market-quality-issue)原根/源/质量。T/P/S只保实际用途所需PriceEvidence/FixedInput、真实可知性/时点及原值/可靠引用；临时fixedContentId与正式datasetId/事实根不同，不建永久行情镜像。 |

#### 16.2 两级固定交付、原成员与回执

依据[AC-01](modules/account/SOURCE.md#ac-01)、[TR-03/04](modules/trading/FACTS.md#tr-03)、[PF-02/03](modules/portfolio/ECONOMICS.md#pf-02)，以下仅规范原身份及真实数据承载，不新增接口/协议。

| 层级 | 原键、内容及完整性 |
| --- | --- |
| A观察及固定目标 | [account_observation](#table-account-observation)=(observation_id,source_revision)，[account_delivery](#table-account-delivery)=(observation_id,source_revision,target_owner)固定所需真实范围D；A解释后继不造新acquisitionId，TRADING/PORTFOLIO固定目标独立。 |
| T原接收 | [trading_merge_receipt](#table-trading-merge-receipt)引用原A DeliveryKey及固定D；完整接收用原目标，原允许的部分接收用同父键+真实不可变子范围/子身份规范键，重送不按页号/次数换键。直接响应/流走真实原接收上下文，不伪A。 |
| T实际子范围映射 | [trading_merge_part](#table-trading-merge-part)稳定part_key对应真实源子范围、实际fact_family/fact_key/revision或原责任键及必要P登记/交付。同源子项可映射多个根，一个根可有多输入；去重实际源范围与真实事实关系，不能COUNT/最大revision证完整。重叠子范围按实际有证并集，已接收未定位者须保真实未解/必要保护。 |
| A准确ACK | 同固定D全部必要子范围真实可靠接收、未解责任承接有证，才结束该原目标；实际部分保原待交，回执引用真实T可靠子范围集合及完整性证明，不新增ACK日志。释放T/P锁后A独立ACK，后继source_revision或另一target不清。 |
| T事实与P影响 | [trading_fact_revision](#table-trading-fact-revision)局部factRevision及真实source_dependency；同T-MERGE [portfolio_pending_impact](#table-portfolio-pending-impact)原根/责任+准确版本/域，T [trading_economic_delivery](#table-trading-economic-delivery)固定真实版本/范围及P登记回执。delivery键不含P targetRevision或运输次数。 |
| P应用/接收 | P真实root或原责任、原delivery/operation、实际准确依赖固定receipt_key；真实后继可有目标新版本但不改变旧T delivery身份，最新回执不代原结果。实际已接收、已应用、未解范围独立；目标未知保旧应用值。 |
| T经济ACK | 固定T delivery全部必要事实可靠接收及P可靠承接未解才独立ACK；PENDING_EVIDENCE或CONFLICT须证实际范围，STALE_INPUT/RESULT_UNKNOWN不凭枚举结束。真实已应用但ACK晚不一概冻结；不清其他根/后继。 |

例如同A原观察所需R1/R2两事实，R1已可靠T-MERGE和P应用并不证明R2已接收；缺R2不得整项A ACK。如果R2真实尚未定位但其完整原观察已接收且必要原未解责任可靠承接，允许准确运输结束，经济未清仍受保护。T直接事实E03原解释及T归并/P影响同外层，无A原观察就无A delivery/ACK。A/T/P原源、事实、目标、已消费与实际头独立，不以统一max取代真实版本或覆盖。必要规范列可检索，不开放跨owner私表读写。

#### 16.3 无Fill原责任闭包的最小等价数据澄清

实际[TR-12 §4](modules/trading/EXECUTION.md#closure-transaction)与[PF-03](modules/portfolio/ECONOMICS.md#pf-03)明确：原已接纳但确证未交接/未受理、真实无成交终结、原取消或其它无Fill责任变化，可按原准确责任影响交付，由P推导实际未用解除及容量等效果；不得造虚构Fill、AUTHORIZATION_FLOW或第六类经济根。原MIG-3 §16.3的四字段及条件键已收敛至[portfolio_application_component](#table-portfolio-application-component)与[portfolio_application_effect](#table-portfolio-application-effect)的唯一字段/键定义。本节仅解释实际语义与收敛依据，不另设第二字段规格；原根分支、全部原字段值/语义保持，不增表、功能、owner、接口。

责任键无损规范真实原执行域（REAL稳定账户或模拟scope）和原request/实际reservation责任或真实无根影响身份，不含接收批、当前归属、版本；original_object_ref核原对象/证据，effect的dependency_evidence核原receipt真实responsibility_ref。真实父分支恰一，ROOT关联原application，NULL不得绕条件唯一。receipt既有root_id可空且无根必有真实responsibility_ref，实际原delivery/依赖及接收/应用/未解范围保持；pending_impact继续准确原根或责任+版本登记。

无Fill责任效果仅有证占用/实际责任/容量等原合同适用分量，不造资产流、成本/收益或NAV流。P据原真实消费/已应用及完整前序独立推导，T不传任意释放量。原Fill特有实际资产/双成本仍真实ROOT分支；同一原reservation实际消费及释放由同一权威在真实事务处理，已在原根可靠应用的分量不能在责任分支重做；需要真实后继时保实际已应用值及原关联、独立分量或有证原效果承接，不因换父键从0重算。未证等价/前序保限制。仅接收未证根的事实只保receipt/impact，不造可应用效果；后证根时可靠转接原未解及准确登记，无空窗，不能再次释放已应用责任。真实迟到仍可恢复同原logicalBuy原容量，普通原闭包不自动改E05固定R，仍须原ADJUST/COMPLETE。此为C类等价澄清，仅两既有表各补两字段（4个候选字段）、原root_id条件及唯一性分支，不新增表或安全决策。实际PF-03承载/完整原子集合若不能证明则保限制并报告，不能扩接口或伪造原根。

#### 16.4 原条件关系及安全删除

正常REAL/SHADOW原QSP自动买入必有原request/不可变买入快照，BT原固定子运行配置，不造快照；已证外部订单/Fill可无原QSP请求，疑似原QSP缺证不当外部，不能因正常必填规则拒保存已发生的异常观察。原卖出独立request及固定授权，不覆盖原买入。跨owner以准确类型化原引用及真实同库公开事务/完整成员保护，不建立级联，不因旧展示行删而失防重。仍需原不可复用、实际未清及后继、原已应用/消费/来源、真实原操作/旧路径证据保原记录或在原可靠清理事务最小安全承接。不能用hash、最大号、摘要、当前余额代原值/真实关系。Claim不删/重领，原clientOrderId终生不可复用。P04物理结构/完整删除及P02专项正式合入均留相应授权。

<a id="joint-core-er"></a>

### P03 §17. 全局核心逻辑ER

以下拆成三组核心图避免全部候选表堆叠；A/P/T完整局部ER见[Account](#account-relationships)、[Portfolio](#portfolio-relationships)、[Trading](#trading-relationships)。[Market](#market-data)三表及[Strategy](#strategy-data)九表与本节同属唯一DATABASE；保原合同及获准专项变化。图为真实逻辑关系及原引用，非强制FK或调用方向；P04模拟实际ER及键关系见[P04联合数据](#p04-relationships)。

#### 17.1 真实身份、原周期及原接纳

```mermaid
erDiagram
    account_identity ||--o{ account_binding : actual_account
    account_binding o|--o{ account_credential : actual_credentials
    account_secret_store ||--o{ account_credential : nonsecret_store
    account_identity ||--o{ portfolio_real_active_head : actual_scope_key
    portfolio_real_active_head o|--o{ portfolio_real_cycle : history
    account_identity o|--o{ trading_request : real_domain
    portfolio_real_cycle o|--o{ trading_request : original_run
    portfolio_real_cycle o|--o| portfolio_capital : actual_capital
    account_identity ||--o| portfolio_public_capital : public_scope
    portfolio_public_capital o|--o{ portfolio_asset_ownership : real_asset_scope
    portfolio_capital o|--o{ portfolio_asset_ownership : actual_ownership
    strategy_config o|--o{ strategy_snapshot : original_source
    strategy_runtime o|--o{ strategy_snapshot : fixed_run_config
    portfolio_real_cycle o|--o| strategy_runtime : real_control
    strategy_runtime ||--o{ strategy_calc_state : trusted_calc
    strategy_runtime ||--o{ strategy_key_round : actual_key_round
    strategy_key_round ||--|{ strategy_candidate : actual_subjects
    strategy_runtime ||--o{ strategy_key_event : necessary_events
    strategy_runtime o|--o{ strategy_operation : original_result
    strategy_candidate o|--o| trading_request : exact_acceptance
    trading_request ||--o| portfolio_reservation : same_request
    trading_request o|--o| portfolio_logical_buy : original_buy
    portfolio_logical_buy ||--o{ portfolio_share : original_buy
    portfolio_share o|--o| strategy_share_state : actual_binding
    strategy_snapshot o|--o{ strategy_share_state : current_sell_basis
    trading_request ||--o{ trading_request_subject : fixed_subject
    portfolio_share o|--o{ trading_request_subject : actual_share_ref
```

仅REAL关联A/portfolio_real_cycle；模拟各原scope关联真实P04编排owner。一个实际活动键当前至多一owner、历史可多；未知CREATE无正常周期但保原键。STAGED可未绑定，原绑定/凭据历史按MIG-1。正常可靠T-ACCEPT必同一P reservation；可空关系仅不同分支/真实异常或安全保留，不允许正常半接纳。S源删除不破坏真实固定快照；J04方案B不建立历史H转换。旧cap/share/runtime可安全清理时保必要原关系，不因ER强留无用展示或删公共。

#### 17.2 来源、原事实及经济应用

```mermaid
erDiagram
    account_identity ||--o{ account_source_head : source_scope
    account_source_head ||--o{ account_source_coverage : ranges
    account_identity o|--o{ account_observation : observation
    account_observation ||--o{ account_delivery : fixed_target
    account_external_flow ||--o{ account_flow_alias : proven_alias
    account_external_flow o|--o{ account_delivery : direct_flow
    account_delivery o|--o{ trading_merge_receipt : trading_target
    trading_merge_receipt ||--o{ trading_merge_part : accepted_ranges
    trading_merge_receipt ||--o{ trading_fact_revision : actual_revision
    trading_exchange_order o|--o{ trading_fill : real_order
    trading_sim_order o|--o{ trading_fill : sim_order
    trading_fill ||--o{ trading_fee_item : fee_items
    trading_fact_revision ||--o{ trading_economic_delivery : exact_delivery
    trading_economic_delivery o|--o{ portfolio_economic_receipt : exact_receipts
    trading_economic_delivery o|--o{ portfolio_pending_impact : actual_impact
    account_delivery o|--o{ portfolio_economic_receipt : direct_p_target
    trading_fill o|--o| portfolio_application : same_fill_root
    account_external_flow o|--o| portfolio_application : same_flow_root
    portfolio_application o|--o{ portfolio_application_component : root_branch
    portfolio_reservation o|--o{ portfolio_application_component : responsibility_effect
    portfolio_economic_receipt ||--o{ portfolio_application_effect : actual_effects
    portfolio_share o|--o{ portfolio_share_allocation : actual_allocation
    portfolio_application o|--o{ portfolio_share_allocation : fill_allocation
    portfolio_funding_source ||--o{ portfolio_funding_allocation : actual_claim
    portfolio_application o|--o{ portfolio_funding_source : source_effect
```

A固定目标→T真实子范围及原T→P回执关系依16.2/16.3；未定位根以实际责任/影响保存。P RESPONSIBILITY分支无经济root，reservation只适用实际原责任一类。T事实、P资产/成本、A外部观察权威独立。不同owner内部ID不替共同原复合键。

#### 17.3 行情、模拟、经济及结束保护

```mermaid
erDiagram
    market_source_control o|--o{ market_quality_issue : actual_source
    market_kline o|--o{ market_quality_issue : root_or_range
    market_kline o|--o{ strategy_key_round : necessary_input
    market_quality_issue o|--o{ trading_fact_revision : actual_basis_ref
    market_source_control o|--o{ trading_sim_observation : fixed_evidence
    trading_request ||--o| trading_sim_order : sim_request
    trading_sim_order ||--o{ trading_sim_observation : original_target
    trading_sim_order o|--o{ trading_sim_coverage : proven_ranges
    trading_request o|--o| trading_dispatch_claim : order_claim
    trading_cancel_operation o|--o| trading_dispatch_claim : cancel_claim
    portfolio_capital o|--o{ portfolio_funding_flow : actual_flow
    portfolio_capital o|--o| portfolio_nav_state : independent_nav
    portfolio_nav_state o|--o{ portfolio_nav_observation : necessary_basis
    portfolio_capital o|--o| portfolio_risk_state : separate_latch
    portfolio_real_cycle ||--o| portfolio_end_snapshot : freezes
    portfolio_real_cycle ||--o{ portfolio_cycle_asset_reference : initial_final_ref
    portfolio_real_cycle o|--o{ trading_legacy_pending_order : original_scope
    trading_legacy_pending_order o|--o| portfolio_reservation : same_reservation
    portfolio_reservation ||--o{ portfolio_reservation_component : resources
    trading_impact_head ||--o{ trading_protection : actual_causes
    trading_operation o|--o{ trading_protection : original_decision
```

Market关系仅真实原用途证据（合法临时细根/成交价、源/质量及可知性亦可），不要求每次有15m物理行或每模拟秒持久Market表；不能新建永久缓存锁。真实/模拟互斥，无真实Claim/遗留/公共BNB的模拟路径。E05无原reservation的实际D/UNKNOWN仍由P原影响保护，图只关联真实有证reservation；固定R、实际消费、冻结摘要、当前待办独立。原A/P/S参与回执及证据参见局部ER/第18节。

| P04已正式展开的实际关系 | 原数据接缝及边界 |
| --- | --- |
| [Backtest](#backtest-data) | 原backtest_dataset/task/run及固定范围/文件/manifest、独立子scope/固定策略及模型、原历史槽/可信检查点。T SimOrder/Observation/Fill、P虚拟经济、S状态引用真实子run；兼容不可变输入可共享，不共资金/许可/计数；不编制物理表/队列/历史整体删除。 |
| [Shadow](#shadow-data) | 原周期/每symbol单活动资格、独立CREATE/START/控制/恢复、固定模型及双费率；T共同执行与P/S实际scope，已START合法调资及未来B按原规则。正常结束/异常四条件及最终终态/释放归P04，无真实公共交接/遗留。 |

<a id="joint-atomic-sets"></a>

### P03 §18. 联合原子集合、完整成员及真实未知

继承[原SYSTEM](02-SYSTEM.md#coordination)、[原未知恢复](02-SYSTEM.md#operation-recovery)、[原事务骨架](#transactions)、[A事务](#account-transactions)、[P事务](#portfolio-transactions)、[T事务](#trading-transactions)。本节统一定位实际跨owner事务，不要求全流程长事务或共享私表。门外真实同库短只读RR固定必要内容/完整成员，关闭RR后计算/确认；最终新RC原全序。可靠DB效果、OS/文件/保护发布/H各自真实证据，不虚构跨文件/网络ACID。

| 原边界 | 同一真实可靠集合及独立后续 |
| --- | --- |
| M完成根/源/质量 | M原根/真实内容版本、冲突/更正及质量、原来源控制/回执；普通有界写和网络门外，失效先保护，门内只M真实价格/质量头发布，不回调下游。 |
| S源保存/删除/固定配置 | 原sourceKey/名称唯一、原操作及源修订/固定依据竞争；先可靠固定的快照/BT配置保真实内容，源删/迟到保存不复活原身份。 |
| S正式轮/Candidate | 实际原expectedSubjects/原轮/固定输入及全部依赖、可信前态，S calc/share/runtime/关键事件及进度；有Candidate才完整关键轮及候选同事务，普通封闭不强制一轮一回执；无T消费副本。 |
| S应用/改绑/控制 | S实际源/固定快照/准确所选份额、P必要公开经济及实际控制/绑定/执行代次、原回执；原已固定T请求/B/阶段历史不改。J04 KEEP/NEW_STAGE/END/RESTRICTED原规则见[ST-41](modules/strategy/TAKE-PROFIT.md#st-41)，按已确认方案B合入。 |
| A master/STAGE文件 | 原预留/非秘密store/credential及操作可靠阶段→门外文件互斥认证/发布→STAGED及原回执。文件非DB，未知保原键及旧路径。 |
| A验证/停用/删除 | STAGED原有限取证及实际身份/权限/范围；停用先可靠撤资格/工作栅栏及真实发布，删除门外文件及独立原知识回执；不删历史身份/责任，不要求停用先T/P全清。 |
| TR-33/34 绑定/换钥/解绑 | T同RR准备、新RC A→T→P实际完整成员，A关系/指针/栅栏/影响及可靠回执、实际发布，T/P/S仅证据；换Key不重建经济，解绑真实全部必要闭合。 |
| A需求/READ_HANDOFF | A原work/demand/slice/计量、原稳定账户/单在途，原获取身份及可能责任可靠，门→limiter实际预算；网络门外，不是T Claim/H。 |
| T-PAGE | A真实原观察、R/C/G/续接/固定目标待交、真实影响/获取回执及原进度同提交。失败不造空页；旧Key晚事实不刷新权限。 |
| T-MERGE/T-RECEIPT | T原接收/实际子范围、order/Fill/fee/版本、待交、T头及P PF-02同事务登记原影响；响应/真实本地结局同入口，不半提交。 |
| A ACK | 固定目标真实完整接收及未解责任可靠承接，释放接收方锁后A独立ACK；P直收无Fill同理，不以ACK证经济。 |
| T-ECON/无Fill | P真实根或原责任目标/已应用差额、真实归属/来源/份额/占用/容量/NAV风险及必要闭包、消费/未解及回执同事务；原责任分支不造根，A无Fill流不经T。 |
| T经济ACK | 释放P后T准确原delivery/依赖/可靠回执、完整接收及未解承接后独立ACK，不清业务pending或其它根/后继。 |
| P首次基线/资金授权 | 原真实基线/来源、公共与运行归属/认领、合法F/前锚、实际经济/回执同事务，公共BNB不重复初始化，跨运行减→增两次独立授权。 |
| P设置/人工锁/风险 | 原准确本人operation/真实当前性、实际设置/唯一logicalBuy锁/风险及影响/回执，不改已接纳B或S控制/其它原因。 |
| T-ACCEPT | 原T request/固定来源、P唯一reservation/适用logicalBuy容量及回执同外层；模拟同时simOrder/原首目标，无Claim或Fill；S原候选不另消费。 |
| T-CLAIM/H | 唯一Claim及必要P保护同库；同调用明确COMMIT成功才内存Permit，真实共同门连续至H/退出、门→limiter，门外唯一传输。H非可恢复持久令牌。 |
| 原取消/R05/无Fill关闭 | 同一目标全部相竞未清/真实授权、原取消及必要P影响同事务；REAL唯一Claim/H或模拟本地有序；真实关闭证据T-MERGE，P原责任效果/释放/容量同T-ECON，T独立ACK；接管不新预占。 |
| 模拟观察/进度 | 固定真实目标、执行代次/完整有序旧单，T观察/适用Fill/fee/待交及P影响同事务，P经济/S正式轮各自可靠；编排检查点只在真实前序后推进，不跳/重撮。 |
| REAL CREATE | T原本人operation、P/S早序、A/T、P资本与末端；P唯一活动资格/初始经济/来源/首锚、S真实固定初始快照/计划、T原回执同外层。 |
| REAL START | 独立本人operation、P同原周期首次时点、S首次anchor/控制及T原结果同外层，不重复认领/清风险。 |
| END_ENTRY | 原确认/真实早序，P ENDING、S实际栅栏、T禁止旧推进及回执同事务；仍占原资格，保实际晚事实。 |
| END_FINALIZE | 本人最终确认/唯一真实截止，S终止、P冻结/全部归属来源及同一占用交接/活动释放、T必要遗留及回执同外层；P暂定真实效果传T已持资源，不先释放后补。 |
| E05 ADJUST/COMPLETE | 原当次真实责任、固定R/消费/来源及完整实际A/T/P集合，P实际固定控制/资格及回执、T调整/安全删待办及原结果同事务；不重跑Fill/返已耗。 |
| 独立清理 | DETAIL_CLEANUP与SUMMARY_DELETE各原本人操作，实际ENDED/曾冻结/交接/旧路径、各owner真实DeleteSet/ProtectedSet、必要安全承接及回执同外层；不动当前公共/活动依赖。 |
| N3比较 | A原attempt/实际计量，真实同RR T本地完整截面+P实际公共+A源/工作，锁外比较，新RC A→T→P核实际完整成员/依赖/期限后A结果/差异/候选/证据/影响/attempt回执同提交；失败FAILURE_ONLY。 |
| E03归属 | 有A原观察：A解释后继/固定目标/影响/回执，后续T/P消费；直接T事实：A解释+T原归并/待交+P影响同外层，无伪A observation/ACK；无Fill直接P。 |
| ST-22混用解除 | 原S本人operation/scope/control→A实际原因/代次/停止/核清→P必要经济/消费及有证T影响，A逐scope真实解除/S原结果同事务，原普通恢复门及其它独立限制按原实际效果，不清P风险或灾后。 |
| TR-36灾后解除 | P/S早序及真实A/T/P完整成员、旧路径/连续性/不可复用；T唯一原准确原因决定/头及回执同库，实际守卫发布有证才有效。A/P/S只证据，未知拒新H，B01不承诺任意静默回退检测。 |
| P04边界 | BT任务/子run/唯一历史槽/文件及可信检查点、Shadow单活动资格/正常或异常结束/终态及资格释放由原owner，T/P/S只共同执行/经济/控制接缝。 |
| 普通GET/HEAD/SSE/预览 | 准确合法原对象/短RR或有证等价，业务写0，不领工作/Claim、生成观察、取证、核清、应用、恢复、清理或发撤。 |

#### 18.1 实际稳定资源及完整成员

REAL共同全序：REAL_WRITE_INTERLOCK→原operation排他→scope/control（实际P稳定资格键及S同键控制，P先S、跨键稳定原序）→A来源/影响（实际身份/绑定/工作/观察/核清）→T原request/事实/取消/Claim/遗留/原影响→P公共及运行资本（同层稳定身份）→实际logicalBuy/share/application/flow及S源/应用原末端全序。门→limiter，文件互斥不反取门，Market仅发布自有头。实际资源按原用途，非每动作锁全表；不后序补前序，集合变化退出重取。模拟scope/控制/事实/虚拟资本本地等价顺序，不取REAL门/A。

| 实际集合 | 完整性及空边界必须证明 |
| --- | --- |
| 稳定账户及活动资格 | A真实域、P实际活动键（待START/ENDING/原创建或结束未知/确证空）、共享资产及必要旧责任；无行不能SELECT FOR UPDATE空结果认空，须真实稳定键/门/DB约束和旧路径。 |
| T接纳、Claim及未存 | 原AcceptanceKey竞争、原request/Claim/可能H、实际未存响应/旧调用及不可复用clientOrderId；已读版本一致不能证明无新插入。 |
| 订单/取消/遗留 | 真正全部原责任、别名/同目标未清取消、久远GTC/未知发送/费/待交及共享asset外单/必要其它symbol；不能按当前run/近期截断。 |
| A源及两级交付 | 实际R/C/G、源版本及固定范围、非DB在途/未存影响、T接收/P影响及消费、准确ACK；旧ACK不清后继，接收不等应用。 |
| P资本及末端 | 实际公共/运行归属/来源/认领、同一reservation多分量及D、完整logicalBuy/share/allocation、原应用/消费/flow前序/风险；未知不以余额/聚合/显示页补。 |
| S阶段/轮/控制 | 真实expectedSubjects/完整选择、实际应用/控制/执行代次、受影响份额/原未清订单；原J04变化证据，不能重置H或复活Candidate。 |
| 清理及灾后 | 原不可复用/真实全部必要旧迟到路径、实际安装/数据/文件/备份/连续性、各owner必保全集；可证无关范围独立，否则保可能全域，旧快照/查无不能证安全。 |

成员头只本资源内比较，实际全部相关写者须受共同保护，真实未存及非DB守卫独立。门外真实同RR，最终真实同库新RC与全部必要原资源、成员新增/删除/空键条件连续保护；内部Locked证据仅本事务，不可客户端序列化许可。COMMIT未知按原键和真实资源排他等待旧事务结束、真实封闭旧执行者/迟到路径，新RC完整核原结果；取锁等待与查询不得依旧语句快照，普通查无/超时/锁空/旧库/心跳/同余额不足。可靠已成优先复用，未知不换键；封闭旧推进不拒真迟到事实。可靠DB提交与真实发布/外部受理独立，未证保持实际限制。原Claim不可重领，不能补偿性改资产/容量/冻结或原结果。实际PG连接/锁/唯一/发布/真实故障D待验。

#### 18.2 联合安全保留及资源

依原R07/E05-N04，真实仍需原身份不可复用、防重、迟到/未决、实际公共/活动经济与来源、实际已消费/原回执、旧路径及必要前序的记录不得删；仅已证无安全用途的旧展示可删。必要最小真实值/不可变引用在原可靠清理事务承接；不以hash/最大号/冻结摘要/余额代。Claim不删，clientOrderId终生不可复用；已完成遗留不建永久逐笔史，仍需原回执/安全证据保原对象。晚真事实仍接收，不重算旧冻结。物理FK仅真实同owner且安全保留允许时RESTRICT/明确顺序，跨owner不得cascade破坏真实引用；P04整体历史删除及文件引用按[独立数据与保留闭包](#p04-relationships)，不套REAL E05。

候选字段和索引不证明实际精度、源权限/覆盖/时效、真实短门/共享调度、SQL性能或故障通过。100/128批次、页上限、最大ID、单一头非业务最大或完整证明；普通GET/预览/SSE不触发工作，缺口按有界权威重读。真实安全不证不放行，不增防回退平台。

<a id="mig3-closure"></a>

### P03 §19. 联合数据设计及开放责任

> 以下原NOTE及轻量化、数据约束继续有效；其中已完成的批次编制、候选和授权停点为历史。工程责任仍开放，实际状态见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

Trading 19候选表364逐表字段；Account 21表313字段；Portfolio 25表441字段（MIG-2原437字段及MIG-3联合补充4字段，MIG-4已收敛于两表唯一字段与条件键）。三owner累计65表1118字段定义，不增物理表数承诺。109功能2194原验收及84HTTP含5SSE/12组71方法保持；原P02 Market三表/Strategy九表仅引用，未计P03统计。全部工程NOT_EXECUTED。

| 已认可前置NOTE | 实际落点 |
| --- | --- |
| MIG-3-PRE-N01 | 固定父基线、MIG-1/2及原功能/正式文件保护，WORKFLOW补记MIG-2 Human认可。 |
| MIG-3-PRE-N02 | 原双ID一对一、复合Order/Fill、clientOrderId不可复用、别名/逐费/真实版本。 |
| MIG-3-PRE-N03 | 唯一Claim/内存Permit/真实H/T-RECEIPT、同目标取消/R05、灾后B01。 |
| MIG-3-PRE-N04 | 原接收/子范围、固定待交及P准确回执，16.2范围/版本及16.3无Fill原责任效果，无空窗。 |
| MIG-3-PRE-N05 | 模拟原订单/首目标/观察/真实范围/Fill及费/可信进度，P04边界。 |
| MIG-3-PRE-N06 | REAL原operation/参与、E05原同责及后继/固定R引用、独立安全清理。 |
| MIG-3-PRE-N07 | 第16～18节联合键、全局ER、原原子集合/真实成员及未知。 |
| MIG-3-PRE-N08 | 37项T导航、原A/P/T 109功能2194验收及查询/轻量化、MIG-4/5及独立审核责任。 |

| 新NOTE | 继续开放的实际责任 |
| --- | --- |
| MIG-3-N01 | T真实复合根/别名/fee/覆盖、原唯一请求/Claim/H/不可复用、OS/实际传输禁重送及故障、P精确经济及无Fill责任效果条件唯一、真实源后继/回执/安全留存实证；不关闭N1/N2/N3、B/N、J06-5-N02、E05-N04或MIG-1/2待验。 |
| MIG-3-N02 | A/T/P/S真实同库连接/传播、完整成员/无行/插入竞争、实际发布/旧路径/灾后连续性、固定范围准确接收/消费/ACK、资源/精度/索引及安全删除实证；MIG-1-N02/MIG-2-N02联合候选数据已展开，不等工程通过。 |
| MIG-3-N03 | 全局ER、候选字段/索引非物理DDL；MIG-4实际J04方案B、J08～J10/P02公开接缝及原验收替换映射，MIG-5唯一正式DATABASE/完整Tree/链接/原合同及验收保护；Codex独立审核、Human设计验收、P04模拟编排/终态/整体删除及P05均另授权。 |

C类轻量化：Intent/OriginalRequest同表双原身份；保真实必要接收/版本/待交关系，非通用事件平台；不设第二发送状态/Permit/Claim租约、每单监控/恢复任务、独立接管或第二经济/绑定、专属灾后恢复/防回退账本、永久完成遗留史、每秒任务/总检查点、持久SSE/预览。等价组织及16.3原无Fill承载澄清仅候选，不改正式DATABASE或业务正文；实质业务/安全/留存取舍须A/B另确认。

原109功能2194验收84HTTP含5SSE/12组71方法、P01/P02 HUMAN_PASS及539验收/69场景/52NOTE、R01～R10、MIG-PRE-N01～08、MIG-1-N01～03、MIG-2-PRE-N01～08/MIG-2-N01～03、J01～J10原全部前置和NOTE、J10-6-N01～03/J10-N01～02/P03-N01～02、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09 A-01～03/J09-4 A-01、J10-5 B01方案A、targetCapacity实际表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原技术待验保持。全部工程NOT_EXECUTED；P03设计阶段已HUMAN_PASS。原编制及授权记录见[固定历史](https://github.com/ddqqbb/qsp/blob/c514e3177955b9b0c743d89d83672e7038ea97ee/docs/03-DATABASE.md#L4269)，当前实际状态见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="p04-market-fields"></a>
### Market、Account及跨用途保护

Market原三表及公开输入权威保持；不新增逐秒普通行情表、规则work表、发布日志表或删除引用账。MK-12实际公开规则准备原临时有界工作；M的LIVE诊断头/实际F固定引用是真实不可变发布证据，S runtime只保当前必要引用/原值及原范围。原market_kline/market_source_control/market_quality_issue的共享实际输入及质量不受模拟删除；必要正式实际依据保独立可读原值/可靠引用，不以普通缓存或数据文件裸路径承担长期必要安全证据。M自己的实际消费者/固定页释放沿MK-10/11/16原合法责任，旧scope已封不新登记，不删除其他需求。Account全部原表不改、不参与模拟实际写或删除，模拟真实私有/凭据/真实发撤/REAL门为0。

<a id="p04-relationships"></a>
## P04 真实核心关系、数据成员及删除保留

以下ER为逻辑关系，跨owner线表示实际公开事务/类型化引用，不表示物理级联FK或反向私表读取。原DATABASE全局REAL关系图保持；以下为全局核心ER的模拟局部图，原REAL关系图保持。

```mermaid
erDiagram
    backtest_dataset ||--o{ backtest_dataset_block : contains
    backtest_dataset ||--o{ backtest_dataset_reference : guards
    backtest_dataset ||--o{ backtest_task : fixed_input
    backtest_task ||--|{ backtest_run : exact_children
    backtest_history_slot o|--o| backtest_run : current_grant
    backtest_run ||--o{ backtest_reproduction_member : original_result
    backtest_reproduction_case ||--|{ backtest_reproduction_member : protected_members
    backtest_operation }o--o| backtest_dataset : original_target
    backtest_operation }o--o| backtest_task : original_target
    shadow_active_head o|--o| shadow_cycle : current_grant
    shadow_operation }o--o| shadow_cycle : original_target
    backtest_run ||--o| strategy_runtime : fixed_scope
    shadow_cycle ||--o| strategy_runtime : live_scope
    shadow_cycle ||--o{ strategy_snapshot : original_application
    backtest_run ||--o| portfolio_capital : isolated_economy
    shadow_cycle ||--o| portfolio_capital : isolated_economy
    strategy_runtime ||--o{ strategy_candidate : original_round
    strategy_candidate ||--o| trading_request : original_accept
    trading_request ||--o| trading_sim_order : original_build
    trading_sim_order ||--o{ trading_sim_observation : actual_target
    trading_sim_observation ||--o| trading_fill : original_fill
    trading_fill ||--o{ trading_fee_item : actual_fees
    trading_request ||--o| portfolio_reservation : original_resource
    portfolio_capital ||--o{ portfolio_share : exact_scope
    portfolio_application ||--o{ portfolio_application_component : exact_effect
```

真实联系不由ER基数独立证明：BT未初始化无S/P/T行，SH可靠CREATE建立P/S，异常实际原缺证须真实保留；SH旧周期可无当前资格；S/P/T实际未知不能用“无行”当真实无效果。自动候选与人工原请求区别；本图省略原交付/真实公共/原父键细分，完整原表关系保持。

### 5.1 实际键和反向依赖闭包

| 关系 | 必须保护的真实键与取证 |
| --- | --- |
| 任务→子项→数据引用 | task_id+ordinal稳定全集、准确run scope/symbol、dataset_id+content_identity+consumer_kind/key。任务确认同库实际成员；真实引用头保护新增/解除/删除，非计数。 |
| 比较→原任务/结果 | case_id+run_id、真实完整条件索引候选、原P/T结果实际值及实际处理/差异证据。真实跨任务反向成员与真实读者依赖，待核/冲突阻目标整task。 |
| 周期→资格 | SH symbol稳定活动头/owner_run_id/qualification revision；BT单slot/原grant及run；旧终态最小墓碑独立于当前资格，删除不得释放别的owner。 |
| S原快照/配置→T请求→P | BT固定配置无快照；SH原买入/应用snapshot准确scope；原candidate/本人operation、request/reservation及实际份额/逻辑根、真实原祖先。 |
| T事实→P应用 | 真实模拟原scope+simOrderId+原观察成交身份、Fill/fee、fact revision/merge/part/delivery/ACK、P root/responsibility及component/receipt/effect。父键/原scope/类型化引用完整查询，不按symbol或缺scope猜。 |
| 原回执→删除墓碑 | 各owner原operation键、原规范内容/真实效果及实际原scope/目标；删除保最小可靠结果与必要值，旧历史正文不可取不使原回执失真。必要仍引用正文的回执在删除事务承接实际必需值/原引用，否则拒删。 |
| 共享输入/源/独立复制 | 共享原实际值/源配置独立；必要依赖真实保存，不以普通来源说明阻删；实际复制已经独立成功后原历史不再授权/依赖，新源不被删除。 |

### 5.2 删除成员的实际处理矩阵

| 对象族 | 专属无必要保留责任 | 最小必须保留 / 不可删除边界 |
| --- | --- | --- |
| BT task/run | 公共/子项固定配置、历史输入及模型正文、检查点/结果、比较投影、无必要普通关系 | task/run/ordinal/symbol/purpose稳定身份、真实可靠init/终态及原不可复活/原操作/删除回执；必须保留的复现原结果/处理证据阻整个任务。 |
| SH cycle | 初始条件/结果、快照历史引用、原控制/资金/执行展示正文 | 原准确周期身份/可靠CREATE/START/END、终态/真实封闭及回执；当前活动头及其他周期不动。 |
| BT dataset及block/manifest | BT-27无可删成员 | 独立数据集、正文/原保存/BT-08回执保持；仅本目标真实已核无必要引用可清，必要活动依赖/读者阻删。 |
| S | 已封目标专属连续状态/份额状态/关键轮/候选/事件/应用快照及历史正文 | 已有runtime最小封闭、原真实操作及必要共享原值；源、新复制策略/其他scope不动。 |
| P | 已封专属虚拟归属、预占/组件、根/应用/回执非必要副本、份额/分配、合法流、NAV/风险及固定截面 | 已有capital最小封闭、原可靠操作和真正必要原经济/防重依据；真实未核/共享依赖阻删；REAL/public/来源/E04不动。 |
| T | 已封专属请求/模拟单/观察/coverage/成交费/事实修订/归并及已闭交付/保护的无必要历史正文 | 已有T头最小封闭、原可靠本人操作/实际必要原事实与防重证据；未清可能责任阻删；真实订单/Claim/E05不动。 |
| M/A、其他scope | 无 | 共享实际输入、质量/来源、其他需求及全部真实账户、公共资产/秘密不动。 |

**删除顺序的真实安全语义：** 先可靠证实并锁定完整目标/实际各owner成员及保留集合、原永久封闭和真实依赖；必要原值/引用的安全承接先于移除对应正文，同一外层事务内消除目标专属关联，再按真实同owner父子关系清子后父（S状态/候选/快照、P component/effect/receipt及allocation/parent、T fee/part/交付及事实/请求等依实际真实关系和约束）；禁止通用cascade、删除他owner私表或持后序资源再取前序。跨owner旧可靠引用必须变成真实必要保留值/类型化墓碑引用或随专属正文清除，不留悬空仍声称可读的必要证据。原操作所需精确实际内容保留一次；不能证明安全承接/实际依赖解除即不删。所有实际owner成员由自己公开方法提供，同库参与。DELETING/DELETED原可靠终态不改，完整历史读取不可用；合法已完成读可依实际一致性截面返回，不能混读半份。普通只读可用同一短RR/有证等价读取；跨请求/实际可产生后继依赖的读取必须先取得真实目标合法边界、原引用/实际读者保护，删除确认前证其封闭或阻删，不建通用持久读pin平台。用户已经取到的独立普通配置值若按ST-03合法独立新建，不依赖旧对象；不得从已删对象再次取配置。删除不要求关闭浏览器页面，只核真实服务端读者及原可能责任。

<a id="p04-atomic-sets"></a>
## P04 可靠事务、实际资源及恢复导航

### 6.1 真实全序

BT：原operation/业务原键 → 实际必要单历史槽短资源（队列/资格/实际比较成员及删除封闭） → task/run稳定顺序 → dataset真实引用头（文件门仅BT文件操作在DB外先取，持DB锁不等文件） → S scope/gate → T真实请求/事实 → P资本/影响 → 实际末端logicalBuy/share/application/flow/源等稳定全序。SH：原operation/round/原事实键 →（生命周期owner实际必要）symbol活动头/cycle → P早序scope guard → S scope/control → T真实请求/事实 → P资本/影响 → 实际末端。跨run集合每层按准确稳定身份全序，实际必要集合变化退出重备；P直接SH写同早序guard但不取无关S/T资源，不反查原生命周期owner。M短发布锁只核实际不可变头/捕获，不等DB或调用下游。无REAL门/Account。真实空键须实际排他；等待旧事务后另发新RC核原完整效果及真实成员，不能在等待锁的同一旧SQL快照读结果（LAB-07原保护）。外部IO/文件/长计算/用户确认/大分页在短锁外；有界读与最终锁内实际成员保护不同。删除准备锁不跨页面/确认。

| 原可靠集合 | 实际原子成员及效果 |
| --- | --- |
| BT-DATASET-REGISTER | 原op、dataset头及固定原获取责任/回执；未证不取源。 |
| BT-BLOCK-READY | 文件真实固定预期；门外可靠发布；短事务PERSISTED及原进度；最终真实清单/完整范围证据和READY/AVAILABLE/保存结局。 |
| BT-DATASET-DELETE | 真实文件互斥与原引用门、无必要依赖/实际旧路径封闭→原DELETING/操作；有界文件清理可靠结果；最终墓碑DELETED/原回执；与BT-27严格独立。 |
| BT-TASK-CREATE | 原CREATE_TASK排他、稳定登记序、准确task全部run及固定公共/各自实际配置（ST-17末端源锁核）、BT-06原所有自有排队引用、原回执同事务，不提前初始化。 |
| BT-CLAIM-INIT | 原slot/准确task/run/自有引用、S runtime/无快照/计划、P独立INITIAL_BASELINE及E0/U/v/H_nav/DD和真实初始资产、init receipt及真实ACTIVE/slot同事务。取消先可靠封则不建。 |
| BT-POSITION / CHECKPOINT | 原BT位置准入及S窄gate同事务；T旧目标原完整成员/实际观察、P原经济/ACK、S可靠整轮及全部应处理Candidate、T接纳/后序分别可靠，完整实际结果才advance；进度不可领先，允许原效果已成进度落后，恢复优先原键。 |
| BT-RECOVER / CANCEL | 原旧实际停止/完整结果及固定输入可证，原slot不换owner，BT/S/P新epoch同事务；整批/单项取消原意图与禁止新领取/位置同事务，先核已成初始化及实际旧责任。 |
| BT-END | 原真实到期/取消/可靠失败或本人异常四条件；真实S/T/P永久封闭、P固定结果及T截止原GTC/IOC真实知识、BT终态/原回执、自有slot及不再需正文自有引用释放同事务；全部子项可靠终结时同集合固定task.finished_at/terminal_evidence及适用整批最终回执；未初始化真实无P/S/T不造。 |
| BT-REPRO | 原实际条件/成员短保护下真实比较依赖先登记；实际差异/限制及可靠新结果/受影响旧项同真实事务，真实必要比较结果/处理证据保持；普通待核诊断不阻已经真实闭合的slot释放；与DELETE_TASK串行。 |
| SH-CREATE | 原symbol资格、准确cycle、P/S初始化及初始源快照、真实初始化anchor、原分量/回执同事务；不造正式轮/订单。 |
| SH-START | 同一资格、P早序/S实际控制、原真实firstStartAt/计划不改锚、原START效果同事务。 |
| SH-FIXATION | 真实原可能F窗口先可靠登记；原实际P/S及必要T/P前序/M短保护内捕获真实F及实际引用，S可靠原F/封闭/未解；F失败/未知保原可能窗口，不移F；正式轮随后独立原ST-49事务，F不因轮失败撤销。 |
| SH-CONTROL / FACTS | SH合法P早序保护，各原直接owner命令独立真实操作；T-MERGE+P pending同事务；P-ECON真实原根/分量及原receipt，实际ACK独立；合法S轮/候选/原可信状态原子提交。 |
| SH-RECOVERY | 原真实旧路径及原事实/未完核，原周期/epoch、P窄投影/S原恢复门同事务；三许可分别实际核，旧单合法未来秒可继续，不补停机轮/H/止损/成交。 |
| SH-BEGIN_END | 原正常END意图及真实截止/P/S封新动作，T真实门内即见；原已成责任合法收尾，不提前固定终态。 |
| SH-FINAL_SEAL | 正常全部未结可靠收尾、实际经济/必要ACK核清或异常真实四条件；S/T/P永久封闭及固定截面、原cycle可靠终态/原T1/T2知识、准确自有资格释放与原回执同事务。异常可直接封闭不伪造正常ENDING。 |
| HISTORY-DELETE ordinary | 原本人一次确认/原delete键、完整实际目标/依赖/保留核证、所有目标历史封闭、S/T/P及owner专属清除/必要安全承接、原墓碑和回执同一个真实外层COMMIT，终态不变。 |
| HISTORY-DELETE bounded | 仅真实资源必要：第一可靠事务核完整确认/成员/必要证据、全部目标DELETING及原删除封闭，后续原同键实际有界slice在准确原全序/新RC下可靠清除和原片效果/进度同事务，最后真实完整清除及保留可读、各owner最小封闭、原DELETED及最终回执同事务。未知保原责任，不以查无/max/片数推完成。 |

### 6.2 删除接续实际持久结构（不新增通用状态平台）

BT backtest_operation / SH shadow_operation原DELETE记录的delete_scope/plan保存真实完整确认目标、实际所有子项身份及真实成员修订/原可核关系、各owner真实已确认可清/必保类别和范围/依赖、原封闭效果引用；必要大集合沿原task/run及各owner真实受保护关系，不复制整个历史行集。原delete_progress结构={phase,participantOwner,actualGroup,originalScope,exactSliceKey/实际成员范围,lastCommittedSliceKey,lastReliableSliceEffectRef,actualCompletedCoverage,actualRemainingRange,unresolvedReasons,revision}，按真实稳定组/原键序，可靠片先效果后进度，必要实际片证明由原operation/owner原参与结果承载（可以有证压缩真实连续完整范围，不能仅最大键/空列表）。原所有已证完成范围、真实剩余和必要保留可读证据是最终核查条件，不以progress代实际成员。原精确同键/实际片核查等待旧事务、新RC；查无还须证实际旧路径封闭，不以COMMIT/ACK未知启动第二清理。最终可靠清除后可收缩无必要片细节，仅保原可靠实际删除效果/必要原证据。原S/P/T公开delete参与见[共同删除合同](02-SYSTEM.md#simulation-history-deletion)及各owner正式验收§4，五个现有候选/正式接口组各增读准备及参与方法各一，共10候选方法，不增独立接口组。原22候选方法不改，原T七执行方法不用于删除。各owner仅原实际数据、真实同库事务，不独立COMMIT。

<a id="p04-data-coverage"></a>
## P04 实际功能数据覆盖及原验收导航

表名使用本库真实主定义及原既有表；每项功能不等于新增持久表或写权限。只读、预览、纯计算/临时工作仅依赖实际既有数据或合法原临时资源，GET/HEAD/SSE无隐式写。原P04-1～3全部230本owner验收及43跨owner原增补保持；新增45本owner、12跨owner验收见各正式功能与[联合覆盖](04-DEVELOPMENT.md#p04-verification)。原正式2733项、全部69场景/52NOTE/V/X/B/N/SEC/原决议、P03固定设计验收基线不动。

| 功能 | 真实主要数据 / 原子集合 |
| --- | --- |
| BT-01 | dataset真实管理头列表/索引，正文可用性独立 |
| BT-02 | dataset/实际block/manifest及真实覆盖、引用摘要 |
| BT-03 | dataset+backtest_operation+原获取登记，BT-DATASET-REGISTER |
| BT-04 | dataset/block/原操作实际文件预期/发布/进度，BT-BLOCK-READY |
| BT-05 | dataset.metadata_revision+原操作，正文不改 |
| BT-06 | dataset/reference/真实读者、合法历史范围及原输入证据 |
| BT-07 | dataset/完整原引用及文件实际原范围，只读影响 |
| BT-08 | dataset/block/reference/原操作及实际文件清理，BT-DATASET-DELETE |
| BT-09 | backtest_operation DATASET域真实结果，只读 |
| BT-10 | MK-12原临时规则work及固定SimulationModelBasis实际值，不建新表 |
| BT-11 | dataset/原源配置/实际规则条件，预览无任务 |
| BT-12 | task/run/reference/原操作/稳定登记序，BT-TASK-CREATE |
| BT-13 | task列表及真实run聚合/可用性 |
| BT-14 | task/run实际固定条件/终态及实际结果引用 |
| BT-15 | backtest_operation TASK域含DELETE_TASK，原可靠回执只读 |
| BT-16 | slot/run/reference/S runtime/P capital与初始化根，BT-CLAIM-INIT |
| BT-17 | run checkpoint/S gate/T模拟事实/P经济、真实固定历史输入，BT-POSITION/CHECKPOINT |
| BT-18 | 原slot/run及原P/S/T效果/回执，BT-RECOVER |
| BT-19 | task/run原取消意图及关闭边界/operation |
| BT-20 | run终态/slot/reference/P固定经济/S/T封闭及回执，BT-END |
| BT-21 | 原真实异常影响/四条件、原T1/T2及终态/自有释放 |
| BT-22 | run真实固定结果及原P/T/S准确引用/覆盖 |
| BT-23 | task/run原精确排序投影/真实比较知识、case/member |
| BT-24 | reproduction_case/member及原固定条件/真实原结果，BT-REPRO |
| BT-25 | 仍可读原固定配置及原源/数据合法性，只读独立新建预填 |
| BT-26 | 完整task/run及case/member、reference、P/S/T实际依赖与保留，只读 |
| BT-27 | task/run/operation、准确本目标reference及P/S/T真实安全集合，HISTORY-DELETE |
| SH-01 | shadow_active_head/实际cycle及P/S/T真实投影 |
| SH-02 | MK-12原临时规则及固定实际模型 |
| SH-03 | 原资格、源/真实模型及原预览，只读 |
| SH-04 | active_head/cycle/operation+S初始snapshot/runtime+P capital及初始根，SH-CREATE |
| SH-05 | 原cycle/资格及真实P/S前序，只读 |
| SH-06 | 原START/实际firstStartAt、P早序/S控制，SH-START |
| SH-07 | shadow_operation原可靠结果含DELETE_CYCLE |
| SH-08 | 真实M需求、原P/S/T头及有界共享资源，不建调度表 |
| SH-09 | S runtime真实F/原窗口、T模拟观察/P经济及原轮，SH-FIXATION |
| SH-10 | 原P/S/T直接命令、真实P早序/原操作/份额/经济，SH-CONTROL |
| SH-11 | cycle/epoch/S恢复门/T真实旧单/P原事实，SH-RECOVERY |
| SH-12 | 真实END原意图、准确影响及原操作，SH-BEGIN_END/异常条件 |
| SH-13 | cycle终态/active_head/P固定结果/S/T永久封闭及回执，SH-FINAL_SEAL |
| SH-14 | 历史cycle列表及真实可用性/终态 |
| SH-15 | 原cycle可靠终态及P/T/S固定实际结果/必要历史 |
| SH-16 | 原P/S/T页面及SSE准确scope、临时120块，无持久打印 |
| SH-17 | 旧cycle与真实P/S/T闭包、原依赖/资格释放，只读 |
| SH-18 | cycle/operation及P/S/T实际安全集合，HISTORY-DELETE |

### 7.1 原跨owner验收真实落点

| 原候选验收族 | 真实主定义/数据接缝 |
| --- | --- |
| MK-12-BT-T01～02、MK-SH-T01～03 | Market SOURCE/INPUT/PRICE实际规则/发布头，task/cycle固定ModelBasis，S原F窗口 |
| PF-BT-T01～05、PF-QUERY-BT-T01 | P原资本/经济/祖先/NAV/固定结果/准确查询 |
| PF-SH-T01～05、PF-QUERY-SH-T01～02 | P早序scope guard、原虚拟流/原经济/封闭及实际页 |
| ST-BT-T01～04、ST-QUERY-BT-T01 | S runtime窄历史资格/固定配置/可信轮、原只读 |
| ST-SH-T01～05、ST-QUERY-SH-T01～02 | S初始snapshot/实际控制/F窗口/恢复封闭及页/打印 |
| TR-BT-T01～04、TR-QUERY-BT-T01～02 | T原七方法/事实、稳定业务序、实际观察/经济/截止 |
| TR-SH-T01～05、TR-QUERY-SH-T01～02 | T真实门/观察/人工/原收尾、准确查询与通知 |
| ST-DELETE-T01～04、PF-DELETE-T01～04、TR-DELETE-T01～04 | 各owner真实专属/保留/回执、同库锁核/删除封闭及不可复活 |

原43项跨owner验收及新增12项必须已按实际原ID/原行语义迁入各owner正文，仅统计不能替代保护；BT-08-T09、BT-20-T06、BT-24-T01～06、ST-52-T09等原语义映射见[P04实际验收映射](04-DEVELOPMENT.md#p04-acceptance-mapping)。原D类不关闭。


<a id="p04-data-open"></a>
## P04 开放工程责任

原有表字段/主键真正可复用才复用：不建立第二资金、模拟撮合/生命周期、统一清理/恢复平台、每秒任务/逐轮持久attempt、永久普通打印、历史文件副本或独立规则缓存。P资本原头承载同scope唯一固定经济截面而非扩REAL E04；三owner已存在的永久封闭头可收缩最小不可复活表示。原正常有正文的约束不为删除态/未知放松；保实际原身份和必要真实安全证据。精确类型、条件唯一性、稳定空键、事务级锁及成员变动、SQL索引/精确Ratio排序/真实物理DDL、真实文件同步及目录封闭、实际公开来源及费单位、所有模拟零真实出口、真实M/F/旧回调/ACK/故障、精度及完整经济纵向闭包、共享资源和大规模删除/恢复/备份灾后、页面/SSE/打印待实际工程证据。LAB-08固定0f9338a93e3e08ba72aabd51148127f85d52cd21与LAB-09固定d88a1e492ae80a0623cfaba01f9d2c02a636ef64原有限方向仅适用承接：共享有界worker/连接/队列/历史块、实际实时优先/资源保留，不硬编码实验限额；原效果优先、稳定业务序、实际进度/栅栏及原ACK，不以缩减夹具证明生产。原F03/F04/F05/P02-PRE-N06、P04-1/2/3全部NOTE及历史审核和D类保持。LAB-11/12/13实施参考独立，不改正式合同/不重复吸纳或实验。

P04已完成正式数据主定义合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](06-WORKFLOW.md#p04-human-pass)，全部工程NOT_EXECUTED。原已认可历史及定向差异见[WORKFLOW](06-WORKFLOW.md#checkpoint)。

<a id="p06-share-handoff-data"></a>

### P06-F01 原事务定点接缝

| 实际边界 | 同事务可靠效果与跨提交保护 |
| --- | --- |
| T-MERGE原事实 | 原事实/归并/影响及原经济待交合同不变；实际适用管理的交付增加独立待核接续知识 |
| T-ECON原应用 | P实际成员/归属/原事实与原业务边界，S真实管理历史及T实际卖出接纳证据均在同一实际全序保护下复核；P原经济应用、实际分配及首次新建引用、原回执/未解影响同原提交；不得在此事务预写S状态 |
| 经济后自动初绑 | T从准确原P可靠创建回执续原键；原合法scope/实际生命周期、原固定配置及阶段basis、同事务P当前性及S历史/原键锁核；S可靠原绑定/必要阶段、初绑关键事件及历史头、T对应原接续效果同后续短事务，不重做T-ECON |
| 原经济ACK与重启 | 准确原经济ACK原条件及事务不变；ACK与初绑独立。原应用/初绑各自原键、新RC查结果及实际旧路径封闭；P仍有待管理影响时沿原交付续办，不能凭ACK或当前行无记录补建 |
| 结束/删除 | 真实原END/FINAL_SEAL先后与初绑、历史写及未完接续同早序竞争；保原E05和模拟异常四条件、正常闭包/检查点/安全删除；永久封闭不再创建，真实未清及必要旧证据不被误删 |

主定义见[TR-04](modules/trading/FACTS.md#share-handoff)、[ST-19](modules/strategy/CONTROL.md#share-management-evidence)、[ST-13](modules/strategy/APPLICATION.md#initial-share-binding)、[PF-03](modules/portfolio/ECONOMICS.md#share-allocation-work)。原89详细表不增，仅三个原表增四逻辑字段；真实物理类型、唯一性、索引、事务/锁等待及故障注入均待工程验证。

<a id="transactions"></a>

## 6. 关键原子集合及事务导航

本表为原共同合同和快速事务索引；P03各真实原子集合的详细参与者、数据及资源边界见[联合原子集合](#joint-atomic-sets)、[Account](#account-transactions)、[Portfolio](#portfolio-transactions)、[Trading](#trading-transactions)。两处表达须同一实际原事务，不增加事务或第二定义；P04下列原边界继续有效。

| 边界 | 同一次可靠提交必须包含 |
| --- | --- |
| REAL 初始化与首次启动 | 初始化：原操作、准确周期及 symbol 唯一活动资格、公共实际来源认领、独立初始经济/必要固定依据与回执可靠一致；不重复初始化公共 BNB。首次启动独立重核资格/修订及保护，仅推进同一周期。 P原稳定活动键、初始经济/NAV、S初始固定snapshot/interval/未START锚及T原CREATE回执同外层；首次START独立本人操作，P实际首次时点、S唯一anchor/控制及T回执同提交，不重新认领/固定源或清其它保护。 |
| 源策略保存/删除与固定配置 | 同 symbol 名称唯一、准确源身份/修订、普通保存或永久删除与应用/复制/任务及周期创建竞争；先可靠固定的依据不被源删破坏，删除后迟到保存不得复活旧身份；原回执。 |
| Strategy 正式轮 | 原轮身份/实际依据、必要可信状态、真实阶段/关键行为、Candidate、可信进度及未完阶段；完整 expectedSubjects/固定一致输入、控制/应用/经济/执行/行情/前态修订复核，必要状态与进度同提交。产生 Candidate 保存完整判断；普通轮只保存必要状态与可靠封闭，不减原原子性；未知先核原排他与新 RC 视图，封闭旧迟到路径后才可续进。 |
| 策略应用 | 必要新不可变快照、当前应用指针、全部明确所选合格份额绑定和实际KEEP/NEW_STAGE/END/RESTRICTED阶段效果及必要状态、原回执；预览变化重确认，不合格选中整体拒绝，原买入/已固定订单依据不改写。 |
| Strategy 控制/恢复 | 准确运行控制、方向及适用代次、恢复授权与必要失效/封闭依据、原回执；暂停/关卖等止损触发失效不丢原已生效责任。 ST-22混用-only为独立实际效果，A准确原因/运行解除、P真实核证、S原确认与回执同事务；不要求先暂停，不改普通控制/执行代次；独立普通恢复另按明确选择与全部前提。 |
| Market 完成根及来源控制 | 同根/内容重复复用、冲突/有证更正及必要质量证据按准确根及修订保存；sourceKey 原限制、证据及有效控制可靠合并。普通批量写与网络在短门外，未知核原根/源键；真实动作依赖失效须先隔离，短门内只发布自身不可变价格/质量头。 |
| T-ACCEPT | 原意图/请求，Portfolio 足额预算或准确份额的一份原预占、新买 logicalBuy/容量及回执；原键唯一。REAL 同时核运行与公共资金/来源/占用及适用执行资格；真实发送前依 SYSTEM 重核，不重复预占。 模拟同原接纳可靠建立SimOrder及固定首目标；REAL不造虚假ExchangeOrder/Fill，接纳不生成Claim。 |
| T-CLAIM | 唯一 REAL 原 request/cancel Claim；仅明确知道该次 COMMIT 成功的原调用可生成一次 Permit。 实际必要P影响同事务，Permit仅内存且不可重领；DB事务释放后共同门连续至真实H/退出，实际传输门外唯一尝试，不以Claim/回读证明H。 |
| T-PAGE | Account 原观察、C 增量/G、pendingDelivery、来源/影响头及原获取回执。 固定实际DeliveryKey/范围及真实覆盖，旧ACK不清后继。 |
| T-MERGE | Trading 原观察接纳、事实/费项修订、经济待交及自身头，经 Portfolio 公开入口登记自身原根/修订待应用影响；登记失败整体不提交。 统一T-RECEIPT、真实子范围/准确事实或原责任版本及完整固定待交；直接T事实E03的A原解释及T/P效果同外层，不伪A观察/ACK。 |
| T-ECON | Portfolio 原根可靠分量及差额、实际公共与各运行相关经济影响、未解责任、投影/consumedRevision 与准确回执；归属交接不重立经济根。 五类经济根保持，真实无Fill原责任闭包采用RESPONSIBILITY分支准确原责任+ComponentKey，P原已应用效果/消费及回执同事务，不造新根或F。真实接收/应用/未解独立，两个运输ACK分别独立核完整范围。 |
| 资金授权/减少及容量变更/关闭 | 共用公共及运行资本资源；来源资格/认领、原操作、实际资金分类、适用独立 NAV 流锚、影响头及回执一致。关闭的完整有证责任集合、当前依赖、投影及释放/回执不能拆成两个放行步骤。跨运行重分配是两次独立授权操作。 |
| REAL 可靠结束交接 | 先可靠封闭旧路径并固定必要证据；原截止点、交还前不可变摘要、公共资产归属/原占用转移及必要遗留待办/影响、准确活动资格释放与原回执可靠一致。不得先释放资格或删除旧依据再交接，未知保原责任。 END_ENTRY同外层P ENDING、S原栅栏、T禁旧推进及回执，仍占资格；END_FINALIZE同一真实截止，S终止/P冻结及同一资产/来源/占用交接/释放资格/T必要遗留及原结果全成全败。 |
| 遗留核对并确认 | 准确原身份及证据核清，公共原根尚未应用影响/来源资格、确定无剩余责任的占用解除、待办删除及原回执可靠衔接，无重复应用或释放空窗。仍有效/缺证不强制解除。 普通事实/核对不自动变已交接固定R；ADJUST与COMPLETE独立本人明确确认，P固定控制及消费/来源独立，T同一待办更新/安全删及原回执同外层，不退已耗资产。 |
| 旧 REAL 明细/摘要清理 | 独立原清理操作、可靠结束/摘要保存与全部必要交接证据、待删范围及安全引用/防重检查、迟到路径封闭、保留集合与结果回执；不能删除现有公共/活动依赖。清理未知查原操作，失败不恢复旧周期；摘要独立删除不级联待办及安全依据。 S实际DETAIL_CLEANUP仅安全DeleteSet/ProtectedSet及原分量，SUMMARY_DELETE不附带S写，必要只读锁核；禁止级联当前公共、共享快照及真实Claim/不可复用键。 |
| Backtest 任务及历史槽 | 原任务确认固定 symbol/数据集/公共条件及各独立子运行配置、引用/队列及回执；领取/取消/可靠结束按准确原执行资格、旧路径与必要事实核查，全程序只一历史推进者，未知不提前放槽。 |
| Backtest 数据集正文删除 | 准确原文件身份、无活动引用、原保存终结/迟到封闭、必要墓碑及可靠回执；文件发布/删除与数据库引用可靠衔接，不冒称跨文件 ACID。 |
| Shadow CREATE / START / 结束 | CREATE 可靠取得本 symbol 单活动资格，保存初始条件/虚拟本金/快照及回执；START 重核并推进同一周期及控制，资格不转移；正常收尾或满足异常四条件、冻结终态与原回执后才释放准确资格，未知不提前放。 |
| 真实灾后解除 | TR-36原本人操作/真实原因、P/S实际早序及A/T/P必要全集、旧路径/连续性证据，T唯一原决定及可靠回执同外层；S只读/早序、P/A证据，不改其独立控制/经济/原因；实际守卫发布独立，B01方案A不建防回退平台。 |
| J04阶段及真实影响 | T-MERGE/PF-02及T-ECON准确原事实/经济先可靠，旧资格无空窗；S合法原轮/应用/恢复路径以原前态及真实闭包、KEEP/NEW_STAGE/END/RESTRICTED、必要事件/回执/进度同原事务，不从同轮旧观察激活、不重复建阶段。 |

<a id="p02-data-operations"></a>

### P02 事务操作定位

| 业务功能 | 读取/锁核 | 可靠写入集合 | 具体流程 |
| --- | --- | --- | --- |
| 源保存/删除 | 准确源、名称唯一及原操作 | 源配置和原回执；不改固定依据 | [源策略](modules/strategy/CONFIG.md#functions) |
| 应用/改绑 | 原源/现行快照、运行头、选中份额、Portfolio公开实际影响 | 必要新快照、当前指针、绑定/真实阶段状态、必要事件与回执 | [应用](modules/strategy/APPLICATION.md#functions) |
| 控制 | 原运行/控制及授权、受影响旧路径 | 真实控制代次（仅实际变化）、必要触发失效/封闭、原回执；混用-only的A/P/S同外层 | [控制](modules/strategy/CONTROL.md#functions) |
| 正式轮 | 原键、完整subject、全部依赖头、前态 | 运行进度及必要计算/份额状态、关键事件；有候选才关键轮+Candidate | [正式轮](modules/strategy/EVALUATION.md#evaluation-api-contract) |
| Market普通根/质量 | 准确根/内容/修订与来源证据 | 有界根批次及必要质量/更正；失效先隔离 | [存储](modules/market/INPUT.md#mk-15) |
| Market来源控制 | 原sourceKey/限制/操作 | 原限制交集、修订、必要本人控制回执 | [来源](modules/market/SOURCE.md#mk-08) |

各模块各自的业务事务主定义见以上链接；本表仅定位数据操作。未知沿 [共同原操作核查](02-SYSTEM.md#operation-recovery)，同库公开入口参与，不跨owner私表读写。

此处规定原子集合，不要求把所有模块写成跨网络大事务。Account ACK、经济待交 ACK 按准确原修订可靠接续；提交未知沿 [SYSTEM §4](02-SYSTEM.md#coordination) 核原结果。P02～P04 补齐各模块具体边界（包括初始化/源删除/应用、模拟观察、流锚更正闭包、来源覆盖、遗留责任与安全清理、数据集文件和结束），不能用此基础表替代完整合同。网络、大计算及文件 I/O 不进入共同短门；预先有界核对/可靠封闭与最后短提交按准确修订衔接。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 7. 物理实施与文件持久化

实施方案必须将业务唯一性、约束、事务及锁序落实到相关 PostgreSQL DDL/迁移、SQL 和程序实现，使用真实 PostgreSQL 测约束、原子性、精度、并发和 COMMIT/ACK 故障。不必提前穷举辅助表、索引和技术字段；也不能在后续实现中各自定义同一逻辑对象。

Flyway 是 schema 迁移权威；jOOQ 从迁移后的实际结构生成。V1 的表、迁移编号或历史运行不是 V4 新库的自动基线，升级及数据迁移另行授权。已有正式事实不因改 schema 删除。

文件正文、manifest、可靠发布、密文及数据库引用需要明确原身份、未知回执和故障证据；不能把跨文件/数据库写冒充单一 ACID 事务。Account 和 Backtest 分别细化自身协议。共同留存及一致备份见 [SYSTEM §8](02-SYSTEM.md)。
