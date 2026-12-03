# QSP V4｜数据库设计

> 原 P01 集中逻辑模型基础 HUMAN_PASS 历史保留；本次 R01～R10 定向更新的核心身份、关系及原子集合已获 Human 验收 `HUMAN_PASS`，独立审核及收口记录见 [README](00-README.md#current-work)。本次 P02 正式迁移已按获准技术设计标准对齐 Market、Strategy 逐表候选设计，Codex独立审核PASS_WITH_NOTES、三项P2收口及ChatGPT最终定点复核PASS，Human正式验收HUMAN_PASS；P03/P04 其他 owner 骨架及原技术责任保持。当前不是完整物理表清单、DDL 或已迁移 schema。全部技术待验保持。

[返回总目录](01-INDEX.md)

| 数据专题 | 导航 |
| --- | --- |
| 共同身份、精确数值及时间 | [数据语义](#data-semantics) · [核心关系](#relationships) |
| Market | [表清单](#market-data) · [15m完成根](#table-market-kline-15m) · [来源控制](#table-market-source-control) · [质量依据](#table-market-quality-issue) |
| Strategy | [表清单](#strategy-data) · [源配置](#table-strategy-config) · [快照](#table-strategy-snapshot) · [运行头](#table-strategy-runtime) · [份额](#table-strategy-share-state) · [计算状态](#table-strategy-calc-state) · [关键轮](#table-strategy-key-round) · [候选](#table-strategy-candidate) · [关键事件](#table-strategy-key-event) · [原操作](#table-strategy-operation) |
| 后续模块骨架 | [Portfolio](#portfolio-data) · [Trading](#trading-data) · [Account](#account-data) · [Backtest](#backtest-data) · [Shadow](#shadow-data) · [遗留订单](#legacy-data) |
| 事务与物理实施 | [原子集合](#transactions) · [P02 数据操作](#p02-data-operations) |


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

Portfolio 章节保留 P01 候选表示例及公共/运行经济关系；Market、Strategy 在 P02 展开独立表级字段、约束、索引、生命周期及局部 ER；Backtest、Shadow 及其他 owner 保留必要候选骨架。其他模块在相应阶段展开，不为每币种复制表或预建无用对象。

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
| REAL 身份 | 交易所、环境、稳定账户及准确 symbol；绑定及凭据各有自己的修订。换 Key 不换原经济身份。订单含 orderId，成交含 tradeId 及准确原订单关联；原 clientOrderId 同账户环境终身不复用，外部 ID 无损字符串存取。 |
| 公共与运行资本 | 公共归属按稳定账户/环境及实际资产，运行归属按准确 scope/symbol；真实资产一份，公共 BNB 与未分配资产及运行所属资产区分，预占按原责任唯一。资金授权来源及资格不得随周期删除丢失。 |
| 原业务根及后续修订 | 不以进程号、时间戳、新 runId 或新随机 ID 替换既有根；迟到事实、合法更正、公共责任交接和原回执仍关联原身份。历史清理不重置原根/已消费修订或安全隔离证据。 |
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

本图是核心对象与事实流总览，不是最终全局 ER 图；候选表及其关系逐步明确后补充跨模块核心 ER 图。箭头不代表物理外键或 Java 依赖。Account 到经济应用的直接路径仅限无 Fill 外部流。人工来源、外部已证成交也必须有准确原身份和证据，并非所有订单必有 Strategy Candidate。公共资本箭头只适用于 REAL；模拟自身虚拟经济不消费公共来源、资金或 BNB。交接不是第二笔经济应用或第二预占；图中关系不要求相应对象一一独立建表。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 4. 按 owner 组织核心数据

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
| [strategy_key_event](#table-strategy-key-event) | 关键业务事件 | 必要激活/冻结/转换、计划/触发、控制、恢复及实质限制变化 |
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
| current_snapshot_id | UUID（内部稳定ID候选） | 条件可空 | REAL/SHADOW已建立时实际指针；Backtest为空 |
| fixed_config_ref | JSONB（无损实际依据/可靠引用） | Backtest条件必有 | 原子运行固定配置，非第二配置权威 |
| main_control | VARCHAR | REAL/SHADOW条件必有 | RUNNING/PAUSED，生命周期归原owner |
| buy_enabled | BOOLEAN | REAL/SHADOW新初始化默认true；BT不赋开关 | 实际自动买入 |
| sell_enabled | BOOLEAN | REAL/SHADOW新初始化默认true；BT不赋开关 | 实际自动卖出 |
| control_generation | BIGINT（本地修订） | NOT NULL（适用控制） | 控制代次，拦旧路径 |
| application_revision | BIGINT（本地修订） | 按用途必有 | 当前应用/固定依据修订 |
| execution_epoch | UUID（内部稳定ID候选） | NOT NULL（实际执行代次） | 重启/可靠封闭的准确代次 |
| schedule_anchor | BIGINT（UTC微秒） | 按计划必有 | 真实调度锚，不以接收时间代替 |
| schedule_interval | BIGINT（微秒时长） | 正；新初始化默认15s，实际合法配置固定 | 原计划间隔；REAL初始化可靠成立时固定，Shadow/BT按原初始化/任务确认固定；运行内不改，缺旧真实计划不填默认 |
| schedule_revision | BIGINT（本地修订） | NOT NULL（有计划） | 计划修订 |
| trusted_progress | JSONB（无损实际依据/可靠引用） | 按已发生责任保存 | 准确原轮身份、实际结局及可信推进 |
| closed_boundary | JSONB（无损实际依据/可靠引用） | 可空；有封闭责任必有 | 可靠旧路径栅栏，非最大轮号证明所有成功 |
| pending_round | JSONB（无损实际依据/可靠引用） | 可空；未完/未知必有 | 未完阶段、原轮、必要恢复引用 |
| realtime_fence | JSONB（无损实际依据/可靠引用） | 实时用途按责任必有 | 实际固定/控制/处理边界，不以计划墙钟替代 |
| accepted_epoch_seq | JSONB（无损实际依据/可靠引用） | LIVE按实际依据 | 原接纳高水位 |
| recovery_basis | JSONB（无损实际依据/可靠引用） | 按原授权及限制必有 | 逐运行实际恢复资格和必要限制 |
| revision | BIGINT（本地修订） | NOT NULL | 当前可信头 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(purpose,business_run_id)；symbol与原运行一致；当前应用必须属于同scope；Backtest固定配置不造应用快照。 |
| 关系与必要索引 | 按精确scope主键；必要(symbol,purpose,business_run_id)查询索引；pending_round为实际恢复引用，不建普通轮全量表。 |
| 创建、更新及清理 | 实际初始化建立；控制/应用/正式轮与必要状态/原回执同事务推进。仅写真实必要变化（含完成位置/证据/修订），可信进度及原子集合仍同事务；未知保原未决，不被后轮覆盖，pending_round为空、最大轮号或旧线程结束均不证明无未知；冷启动按ST-51核原键/实际可能范围及封闭。结束按所属owner可靠清理，不改变其他运行。 |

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
| tracking_epoch | UUID（内部稳定ID候选） | TRAILING时条件必有 | 实际追踪阶段，FIXED不造 |
| activated | BOOLEAN | TRAILING时必有；未激活false | 实际激活 |
| peak_h | JSONB（ExactRatio及适用投影） | 激活且可信时必有；其他条件可空 | USDT峰值、原exact与投影 |
| peak_basis | JSONB（无损实际依据/可靠引用） | 可信H时必有 | 原经济basis、定义及依赖 |
| peak_observation_ref | JSONB（无损实际依据/可靠引用） | 可信H时必有 | 实际峰值观察/投影证据 |
| activation_basis | JSONB（无损实际依据/可靠引用） | 已激活必有 | 原实际激活事实 |
| freeze_reasons | JSONB（无损实际依据/可靠引用） | 按实际原因；无原因空集合 | 原占用、人工锁等独立冻结，不空值清责任 |
| conversion_basis | JSONB（无损实际依据/可靠引用） | 实际转换时保存 | 旧新basis、共同映射、精度、唯一回执 |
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

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(scope,share_id)；同symbol、一个当前卖出绑定；实际买入快照不可改；同追踪epoch和实际转换依据防重复。 |
| 关系与必要索引 | (scope,sell_snapshot_id) 查看实际绑定；(scope,share_id)原事务锁核；计划/触发按实际身份引用，必要关键历史见 key_event。Portfolio/Trading原份额/占用/订单不复制。 |
| 创建、更新及清理 | 份额合法产生/归并时按原买入依据建立，晚到独立新份额不继承H；改绑及正式轮原子更新；冻结/转换/失效保必要证据，不保存普通H全轨迹。REAL结束安全清理、模拟留存分别处理。 |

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
| kind | VARCHAR | NOT NULL | 激活/冻结/转换、计划/触发、控制/恢复、重要限制变化等 |
| business_at | BIGINT（UTC微秒） | 按实际事件必有 | 真实业务/可靠确认时点 |
| round_ref | JSONB（无损实际依据/可靠引用） | 可空 | 有实际相关轮时引用；普通轮未保整轮仍保存自身必要依据 |
| operation_ref | JSONB（无损实际依据/可靠引用） | 可空 | 实际相关原操作 |
| basis | JSONB（无损实际依据/可靠引用） | NOT NULL | 真实状态变化、实际依据、修订和必要关联 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | event_id；按实际原逻辑键/状态转换/修订防重复，不以展示时间作键。 |
| 关系与必要索引 | (scope,business_at,event_id)分页；(scope,subject,kind)按需要；关联原round/operation不要求所有事件都有整轮。 |
| 创建、更新及清理 | 仅必要实际关键事实或实质限制变化；普通重复UNKNOWN/H推进不逐轮写；不能用打印缓存替代，安全留存按用途及责任。 |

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
| receipt | JSONB（无损实际依据/可靠引用） | 已可靠结果必有 | 原效果/无变化/明确结局、实际相关身份和修订；未知不伪造 |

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

<a id="backtest-data"></a>

### Backtest

| 核心对象 | 关键数据及约束 |
| --- | --- |
| 数据集（候选 backtest_dataset） | datasetId、固定 symbol、原保存操作、固定来源/区间/内容身份、正文块及 manifest、质量、完成证明及校验、状态和墓碑；名称/说明可变，交易对、正文及来源固定；变更内容/范围/交易对新建独立数据集。 |
| 任务与子运行（候选 backtest_task / backtest_run） | 原 taskId 固定一个 symbol、准确 READY 数据集/区间及固定公共条件；任务确认可靠成立时固定各 businessRunId、同 symbol 原来源策略身份/名称/修订及完整不可变配置/版本、队列责任。每 run 独立初始虚拟资金/结果，公共模型/规则/程序/评估计划、B、目标容量、量价/费用单位及两个必填模拟费率可随任务保存一份；任务不是资金池，不建回测应用快照。 |
| 队列与历史槽 | 多 symbol 任务统一持久队列，全程序至多一个子运行历史推进资格；准确原 owner、控制及执行代次、领取/封闭/释放依据；不得用进程心跳替代持久资格，旧执行未证封闭或结果未知不提前放槽。 |
| 活动引用及检查点 | 正文活动引用、可信位置、下一计划点、处理阶段及 owner 事实身份/修订；不复制账本或全部正式判断。 |
| 取消/终止/结果 | 原操作及作用对象、可靠终态、未知影响及封闭证据、回执；旧失败不因新建任务覆盖。 |

数据集、任务、子运行、源配置及订单 symbol 必须一致；合法只读正文共享，不复制文件。正文删除、活动引用与迟到保存封闭必须串行核查；合法删除仅删除输入正文，墓碑及正式结果依据保留。可靠结束且不再需要正文的历史引用不永久阻删；整体任务历史删除留 P04。具体 [Backtest 规则](05-PENDING.md#f03) 在 P04 展开。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="shadow-data"></a>

### Shadow

| 核心对象 | 关键数据及约束 |
| --- | --- |
| 模拟周期 | 独立 scope/symbol、原 CREATE、固定初始虚拟 USDT/B/目标容量、模型、两个必填 0～5% 费率、量价/费用单位与 filters、程序及评估计划、初始应用快照、空持仓/订单及初始化回执；不建正式轮或订单。 |
| 单活动资格 | 每 symbol 至多一个未可靠结束模拟周期；原 owner/scope、代次及修订。CREATE 即取得该资格，START 推进同一周期而非转移资格；结束未知不释放。历史周期不占资格。 |
| 运行及控制 | 原 START 独立确认、当前运行/暂停及双开关、正式计划/可信实时栅栏、必要修订、原恢复授权及回执；自动判断恢复与旧单观察/人工许可分离。 |
| 周期内调整 | 仅已 START 未结束周期；原操作、当前与原初始值区别、关联 Portfolio 原虚拟流/未来 B/容量及回执；旧 B/订单和固定模型/费率/filters/评估计划不改。 |
| 结束及结果 | 可靠截止、正常未结模拟订单收尾或异常四条件及未知影响、确认、封闭及释放证据，终态固定；不交接真实资产或建立遗留待办，整体历史删除留 P04。 |

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="portfolio-data"></a>

### Portfolio

#### 候选表清单与局部 ER 示例

以下表名及关系仅为初步组织方案，尚非最终物理结构。REAL 周期/冻结摘要可按 Portfolio 候选逻辑归属组织，最终生命周期编排及跨 owner 事务入口由 P03 联合确认，不增业务 owner 或反向依赖；其余核心对象仍在 P03 展开。

| 候选表名 | 中文名称 | 主要用途 |
| --- | --- | --- |
| portfolio_capital | 运行资金表 | 各 scope/symbol 实际所属 USDT/基础资产、资金分类及必要修订；公共 BNB 不属运行。 |
| 公共资产归属（逻辑对象，表名/拆分待定） | 公共资金与资产归属 | 稳定账户/环境/asset，未分配、公共 BNB、来源授权、实际占用及影响。 |
| REAL 周期及冻结摘要（逻辑对象，表名待定） | 周期身份与结束结果 | 每交易对唯一活动资格、初始化/启动/结束回执、不可变交还前结果及独立清理状态。 |
| portfolio_logical_buy | 逻辑买入表 | 原买入预算及容量责任。 |
| portfolio_share | 持仓份额表 | 当前基础资产实际剩余数量与双成本。 |
| portfolio_reservation | 预占表 | 原请求唯一未清责任及资源占用，可靠结束时同原责任转公共占用，不建第二预占。 |
| portfolio_application | 经济应用表 | 原根经济应用及更正。 |
| portfolio_nav | 净值记录表 | 权益、净值及回撤依据。 |

```mermaid
erDiagram
    account_identity ||--o{ public_asset_ownership : scopes
    account_identity ||--o{ real_cycle : identifies
    real_cycle ||--o| portfolio_capital : owns
    real_cycle ||--o| cycle_end_snapshot : freezes
    portfolio_capital ||--o{ portfolio_logical_buy : contains
    portfolio_logical_buy ||--o{ portfolio_share : contains
    portfolio_capital o|--o{ portfolio_reservation : active_scope
    public_asset_ownership o|--o{ portfolio_reservation : legacy_scope
```

图中仅表示 REAL 候选逻辑关系及基数，未给出物理表/外键；示意名称 account_identity/public_asset_ownership/real_cycle/cycle_end_snapshot 不锁表名。预占按原请求与实际资产及适用 logicalBuy/share 表达，一份原责任可含多个必要资源分量；活动归属与公共交接归属不得重复，同一责任允许按实际范围保护多项资产，不把关系线当作每分量重复预占或按单个 asset 限制整个请求。可靠初始化须有完整初始经济；未初始化成功的候选周期不虚造资金/摘要，已可靠结束后符合安全条件可删除旧经济明细，不能因 ER 关系强制永久保留旧 capitalScope。摘要独立删除不级联公共责任。未绘出的费用、经济应用、影响头、流锚和回执仍为必要对象，不能因示意图简化而省略。跨模块引用不授权访问私表，也不预设物理 FK。

#### portfolio_logical_buy — 逻辑买入表

| 候选字段 | 建议类型 | 业务含义 |
| --- | --- | --- |
| purpose | VARCHAR | 运行用途。 |
| business_run_id | ID | 所属运行，与 purpose 组成 scope。 |
| logical_buy_id | ID | 原逻辑买入身份；迟到事实仍归原根。 |
| original_budget | NUMERIC | 原冻结 USDT 名义预算 B，不因部分成交、配置改变或切版改写。 |
| buy_snapshot_id | ID | 原买入快照，适用时按原事实固定。 |
| request_id | ID | 原接纳请求关联；不能为没有 QSP 请求的已证事实伪造请求。 |
| status | VARCHAR | 当前责任状态，不能以单一状态替代完整关闭证据。 |
| created_at | 时间 | 原创建时刻。 |
| closed_at | 时间（可空） | 可靠关闭时刻；尚未可靠关闭不填造时点。 |

**逻辑业务键：** (purpose, business_run_id, logical_buy_id)。必须保证原身份唯一；是否直接用作物理主键、ID 的具体类型及字段拆分由后续实施方案确定。

**必要关联与证据：** 原接纳、买入快照和预占依据；原未结订单、可能到账、份额、尾量、费及未知责任；可靠关闭完整依据、影响修订及回执。迟到事实可恢复原未清责任。上述证据可由准确关联对象表达，不强制全部塞进这一张表。

每个有未清责任的原逻辑买入只占一项容量；多个 Fill/share/Claim 不重复占用。占用可以高于目标（如迟到导致 3/2），禁止用 occupied<=target 物理约束拒绝真实事实。目标变化不撤旧责任；原已接纳请求不重新申请一格。

#### 其他核心对象

| 对象 | 关键数据及约束 |
| --- | --- |
| capitalScope 与运行实际资产 | scope/symbol、实际所属 USDT 与基础资产（REAL 含 free/locked，模拟独立虚拟资产）、尚未反映负担、本金/留存现金盈利/待分类、可周转及影响修订；名义本金与直接余额、真实资产与经济分类不混用。 |
| 公共实际资产及归属 | 稳定账户/环境、asset、实际数量/free/locked、公共未分配或运行归属、来源与修订、必要未解影响。公共 BNB 首次可信基线及其实际原币费用、外部流、必要负担，独立于运行；实际数量与同一已反映费用不重复扣。未分配基础资产/其他非受管资产不建投资成本账。 |
| 来源与资金授权 | 实际来源根及修订、原认领/释放操作、真实归属、可授权类别和剩余资格、公共/运行流及准确回执。新外部合格 USDT/可靠释放原本金可依证授权；活动盈利禁止绕道复投；已结束留存盈利、旧持仓出售/旧卖单净回款仅新周期初始化本金。待启动也是活动周期；旧买单撤销余额保原来源。未知归属或占用待核，不造本金、跨币种直接划转或重复认领。 |
| REAL 周期及资格 | 稳定周期 scope/symbol/account/environment、原初始化/首次启动/结束操作、活动 owner/代次/修订及固定参数/初始授权；旧路径封闭、交接截止点、结束回执、独立清理状态。已可靠结束历史不占活动资格。 |
| 冻结结束摘要 | 准确周期/账户/交易对、初始化/首次启动/结束时点与时长（未启动不虚构成绩），交还前本金/现金及权益、已实现完整收益/现金盈利/资金增减、剩余 logicalBuy 笔数/数量/双成本/可信估值与时间、估值盈亏、未处理买卖单/占用、NAV/最大回撤、累计 BNB 实耗/历史值、期初期末 Spot 全资产观察摘要（总量、可用、冻结、实际观察时间）及覆盖/未知。以当时可信状态固定交还前结果，未核分量明确未知；不使用后来的价格替代，估值盈亏扣完整剩余成本但不扣未来卖费；清理/核对状态独立，后续事实不改摘要，摘要独立删除不级联公共责任。 |
| 预占 | 原请求及实际资产分量、已证消耗、可能余量、未定费与未知责任、当前归属及必要修订，可靠解除依据。每笔原责任唯一，交易所 locked 与同原占用按可证并集；运行/公共两层资格使用同一事实。交接仅改变原责任所属范围，不重复冻结，不将固定遗留保留额度冒充实际冻结/返款；公共 BNB 不设订单硬预占。 |
| share 与双成本 | 原 logicalBuy、准确净余量、cashCost/economicCost 及快照/跟踪关联；真实尾量保留，成本不由显示舍入抹零。 |
| 原根经济应用 | fillRoot/application 或原流根、源/目标修订、已应用精确分量、差额、未决掩码、回执；同根同修订不重复应用。公共 BNB 原币数量与历史等值分量区分，原币仅扣一次，历史等值仅计完整经济，不虚扣 USDT。交接/清理及迟到更正按同根处理公共实际影响，不重放已结束运行收益。 |
| 待应用影响头 | 原根、准确修订、实际公共/运行依赖范围、已消费依据；不复制 Trading 成交账，不以全局 READY 清除其他 pending。 |
| 资金流与 NAV | 原来源流、授权/应用关联、各运行合法流前锚、实际资产权益/份数/净值/高点、回撤、适用证据及风险锁存。公共 BNB 余额/价格/代付不直接计运行 NAV，实际 USDT/基础资产及真实未反映负担才属运行权益。外部流、授权流、完整收益及现金盈利区分；原精确非正/零规模及更正闭包保留。 |

P03 完整定义 B、C、P/费用、部分结算、N2、容量关闭、现金盈利与净收益、公共资产/授权、资金流锚和 NAV、结束交接及安全清理。原候选 buy_snapshot_id/request_id 的条件必填/可空及经济原根业务键仍待 P03 详化，见 [P03 数据责任](04-DEVELOPMENT.md#p03-data-detail)。数据对象不得擅自补造业务公式。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="trading-data"></a>

### Trading

| 对象 | 关键身份及必要数据 |
| --- | --- |
| Intent | scope/symbol + 原 Candidate 或本人原操作分别唯一，关联 logicalBuy/share、预算、快照及确认依据。 |
| OriginalRequest | 每 intent 一个原请求、固定 scope/symbol、类型/量价、依据、预占；REAL 另有交易所/环境/稳定账户、clientOrderId、payloadHash，同账户环境 clientOrderId 终身不复用；未知请求保原身份及可能责任。 |
| DispatchClaim | 仅 REAL；每原 request/cancel 至多一份，绑定原调用/session/nonce/固定内容及依据，不能删除、续租或重领；Permit 不可序列化或重建。 |
| ExchangeOrder | 交易所、环境、账户、symbol、orderId；原 clientId、外部状态、别名及明细覆盖。外部终态不证明 Fill/fee 齐全。 |
| SimOrder / Observation | 模拟 scope、原请求、固定模型/条件、建单时点、唯一首目标及原观察/处理顺序；不生成真实 Claim 或 Permit。 |
| Fill / fee | REAL 原事实含交易所、环境、稳定账户、symbol、orderId 与 tradeId 的准确复合身份和订单关联；同可证原成交身份若订单/内容冲突须待核，不新造根；逐费项原根、资产/数量、业务时点、来源及修订。模拟保存准确原观察及成交身份。不同内容冲突不后写覆盖。实际来源映射及最终业务键在 P03 确定。 |
| CancelOperation | 原 cancelOperationId、准确 scope/symbol/单张目标、独立人工/安全撤核或 R05 接管授权、适用触发/条件及预览修订；取消结果与成交事实分别保存。 |
| EconomicDelivery | 原根/准确修订、实际公共/运行影响范围、目标及 Portfolio 回执；与源事实可靠同存，可扫描原待交。 |
| 遗留订单待办（候选 legacy_pending_order） | 独立遗留 ID、交易所/环境/稳定账户/symbol、原周期来源、orderId（未知发送可暂缺）、原 clientOrderId/请求、方向/委托及已知成交、保留资产及数量（关联唯一原占用）、必要已应用分量/修订、交接时间、待核依据及原操作结果关联。 |

允许有证外部人工事实没有 QSP request，但不能据此改标疑似 QSP 未知请求。发送知识与外部订单状态分开；N1 和模拟模型完整定义归 Trading。

<a id="legacy-data"></a>

#### 遗留订单待办及清理关系

Trading 持有必要原订单/未知请求责任；Portfolio 仍唯一维护实际资产归属及占用。原 orderId 后来有证时补同一遗留记录，不建第二条；每笔原责任唯一，待办独立于旧周期明细及摘要，不作级联删除，不保存旧策略或完整成本供继续计算旧收益。原身份、实际已证分量及必要修订须能在明细清理后可靠辨认；仅 hash、时间戳或最大 ID 不足。不可安全丢弃的原事实/来源/授权或去重证据继续保留，不提前断言一张待办表足以清除全部旧安全信息。

本人按需核对原单，确证实际公共影响、资金资格及责任解除后才删除待办；不维持已完成逐笔遗留历史、不建立第二账本或专属轮询。固定保留额度可以保守多限制未分配资金，但不能虚构实际余额、侵占他运行或将已消费资金返还。非订单公共差异仍归 Account/Portfolio 原机制。具体字段、外部查询覆盖、部分成交/费用、原根去重与删除验证由 P03/P05 展开，见 [E05](05-PENDING.md#e05)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="account-data"></a>

### Account

| 对象 | 关键数据及约束 |
| --- | --- |
| 稳定账户与绑定 | 交易所/environment/accountIdentity，bindingId/revision、credentialRef/revision 独立；换 Key 不初始化原经济。 |
| 凭据引用 | 版本化认证密文、存储身份、原 stage/停用/删除操作及回执；不存明文 Key/Secret。 |
| 外部来源与获取 | acquisitionId、稳定账户/环境、实际相关 symbol/asset/外单及未知请求范围、来源/能力修订、实际原观察、必要 R/C/G、预算、缺口/续接、证据及公共/运行影响头；不只核活动交易对。 |
| 可靠待交与 ACK | 源 observation 或外部流原根、目标与准确修订；旧 ACK 不清新待交。 |
| 资金流来源 | sourceFlowRef、实际资产/数量/业务时点、来源顺序、归属及可认领依据，关联 Portfolio managedFlowId 与原经济根；外部流先核公共归属，Account 不直接分配本金或建经济账。 |
| 核清结论 | 稳定账户/环境、实际 symbol/asset/scope 与公共范围、适用动作、双方依据及修订、差异/待核归属及限制；受控修正须有实际来源/原根及回执，换钥/停用/解绑核全部活动 REAL 与必要遗留责任；不能只用单一 RECONCILED 布尔值。 |

实际账户身份与双向来源仍未证；B-02/B-05 缺证约束见 [DEVELOPMENT](04-DEVELOPMENT.md#open-items)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="market-data"></a>

### Market

本节详细展开普通完成根、来源控制及必要质量证据；语义见 [Market](modules/market/README.md)，无其他业务 owner 依赖。

#### 候选表清单

| 候选表 | 中文含义 | 用途 |
| --- | --- | --- |
| [market_kline_15m](#table-market-kline-15m) | 15m 完成根及可信修订 | 普通长期可信完成行情、准确根与内容身份 |
| [market_source_control](#table-market-source-control) | 来源控制 | 按真实限流作用域持久等待/暂停及必要证据 |
| [market_quality_issue](#table-market-quality-issue) | 必要质量/更正依据 | 有实际依赖的冲突、失效、覆盖/更正与恢复证明；可并入核心根或轻量关联对象 |

普通需求、在途获取、连接、1s、形成根、实时成交/报价、当前 BNB 值、展示 MA 为有界临时对象；不建普通长期细行情/逐 GET 任务/下载进度/WS 会话表。被业务正式引用的实际价格和固定行情由消费 owner 按其留存合同可靠保存，普通缓存失效不破坏该内容。Backtest 独立数据集正文和管理信息由 Backtest 保存。

<a id="table-market-kline-15m"></a>

#### market_kline_15m — 可信完成根及必要修订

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
    market_kline_15m o|--o{ market_quality_issue : root_or_range_issue
    market_source_control o|--o{ market_quality_issue : applicable_source
```

图表示候选关系，质量可覆盖多根/字段/范围，未必有根行或强制 FK。普通缓存按 source/symbol/粒度/根/内容修订保不可变值、引用与全程序资源上界。实际需求、固定交付、PriceEvidence 的原始值、目标用途/时点、源能力、原精度/可能区间、覆盖/顺序、核验发布、有效性及 policyRevision 通过 [公开能力](modules/market/README.md#functions) 返回；正式 owner 保存实际值及证据，不创建永久 Market 缓存锁或将 datasetId 等同固定内容 ID。B-03 来源能力及工程仍待证。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="transactions"></a>

## 5. 关键原子集合

| 边界 | 同一次可靠提交必须包含 |
| --- | --- |
| REAL 初始化与首次启动 | 初始化：原操作、准确周期及 symbol 唯一活动资格、公共实际来源认领、独立初始经济/必要固定依据与回执可靠一致；不重复初始化公共 BNB。首次启动独立重核资格/修订及保护，仅推进同一周期。 |
| 源策略保存/删除与固定配置 | 同 symbol 名称唯一、准确源身份/修订、普通保存或永久删除与应用/复制/任务及周期创建竞争；先可靠固定的依据不被源删破坏，删除后迟到保存不得复活旧身份；原回执。 |
| Strategy 正式轮 | 原轮身份/实际依据、必要可信状态、关键行为、Candidate、可信进度及未完阶段；完整 expectedSubjects/固定一致输入、控制/应用/经济/执行/行情/前态修订复核，必要状态与进度同提交。产生 Candidate 保存完整判断；普通轮只保存必要状态与可靠封闭，不减原原子性；未知先核原排他与新 RC 视图，封闭旧迟到路径后才可续进。 |
| 策略应用 | 必要新不可变快照、当前应用指针、全部明确所选合格份额绑定和必要兼容状态、原回执；预览变化重确认，不合格选中整体拒绝，原买入/已固定订单依据不改写。 |
| Strategy 控制/恢复 | 准确运行控制、方向及适用代次、恢复授权与必要失效/封闭依据、原回执；暂停/关卖等止损触发失效不丢原已生效责任。 |
| Market 完成根及来源控制 | 同根/内容重复复用、冲突/有证更正及必要质量证据按准确根及修订保存；sourceKey 原限制、证据及有效控制可靠合并。普通批量写与网络在短门外，未知核原根/源键；真实动作依赖失效须先隔离，短门内只发布自身不可变价格/质量头。 |
| T-ACCEPT | 原意图/请求，Portfolio 足额预算或准确份额的一份原预占、新买 logicalBuy/容量及回执；原键唯一。REAL 同时核运行与公共资金/来源/占用及适用执行资格；真实发送前依 SYSTEM 重核，不重复预占。 |
| T-CLAIM | 唯一 REAL 原 request/cancel Claim；仅明确知道该次 COMMIT 成功的原调用可生成一次 Permit。 |
| T-PAGE | Account 原观察、C 增量/G、pendingDelivery、来源/影响头及原获取回执。 |
| T-MERGE | Trading 原观察接纳、事实/费项修订、经济待交及自身头，经 Portfolio 公开入口登记自身原根/修订待应用影响；登记失败整体不提交。 |
| T-ECON | Portfolio 原根可靠分量及差额、实际公共与各运行相关经济影响、未解责任、投影/consumedRevision 与准确回执；归属交接不重立经济根。 |
| 资金授权/减少及容量变更/关闭 | 共用公共及运行资本资源；来源资格/认领、原操作、实际资金分类、适用独立 NAV 流锚、影响头及回执一致。关闭的完整有证责任集合、当前依赖、投影及释放/回执不能拆成两个放行步骤。跨运行重分配是两次独立授权操作。 |
| REAL 可靠结束交接 | 先可靠封闭旧路径并固定必要证据；原截止点、交还前不可变摘要、公共资产归属/原占用转移及必要遗留待办/影响、准确活动资格释放与原回执可靠一致。不得先释放资格或删除旧依据再交接，未知保原责任。 |
| 遗留核对并确认 | 准确原身份及证据核清，公共原根尚未应用影响/来源资格、确定无剩余责任的占用解除、待办删除及原回执可靠衔接，无重复应用或释放空窗。仍有效/缺证不强制解除。 |
| 旧 REAL 明细/摘要清理 | 独立原清理操作、可靠结束/摘要保存与全部必要交接证据、待删范围及安全引用/防重检查、迟到路径封闭、保留集合与结果回执；不能删除现有公共/活动依赖。清理未知查原操作，失败不恢复旧周期；摘要独立删除不级联待办及安全依据。 |
| Backtest 任务及历史槽 | 原任务确认固定 symbol/数据集/公共条件及各独立子运行配置、引用/队列及回执；领取/取消/可靠结束按准确原执行资格、旧路径与必要事实核查，全程序只一历史推进者，未知不提前放槽。 |
| Backtest 数据集正文删除 | 准确原文件身份、无活动引用、原保存终结/迟到封闭、必要墓碑及可靠回执；文件发布/删除与数据库引用可靠衔接，不冒称跨文件 ACID。 |
| Shadow CREATE / START / 结束 | CREATE 可靠取得本 symbol 单活动资格，保存初始条件/虚拟本金/快照及回执；START 重核并推进同一周期及控制，资格不转移；正常收尾或满足异常四条件、冻结终态与原回执后才释放准确资格，未知不提前放。 |

<a id="p02-data-operations"></a>

### P02 事务操作定位

| 业务功能 | 读取/锁核 | 可靠写入集合 | 具体流程 |
| --- | --- | --- | --- |
| 源保存/删除 | 准确源、名称唯一及原操作 | 源配置和原回执；不改固定依据 | [源策略](modules/strategy/CONFIG.md#functions) |
| 应用/改绑 | 原源/现行快照、运行头、选中份额、Portfolio公开实际影响 | 必要新快照、当前指针、绑定/兼容状态、必要事件与回执 | [应用](modules/strategy/APPLICATION.md#functions) |
| 控制 | 原运行/控制及授权、受影响旧路径 | 真实控制代次、必要触发失效/封闭、回执 | [控制](modules/strategy/CONTROL.md#functions) |
| 正式轮 | 原键、完整subject、全部依赖头、前态 | 运行进度及必要计算/份额状态、关键事件；有候选才关键轮+Candidate | [正式轮](modules/strategy/EVALUATION.md#evaluation-api-contract) |
| Market普通根/质量 | 准确根/内容/修订与来源证据 | 有界根批次及必要质量/更正；失效先隔离 | [存储](modules/market/INPUT.md#mk-15) |
| Market来源控制 | 原sourceKey/限制/操作 | 原限制交集、修订、必要本人控制回执 | [来源](modules/market/SOURCE.md#mk-08) |

各模块各自的业务事务主定义见以上链接；本表仅定位数据操作。未知沿 [共同原操作核查](02-SYSTEM.md#operation-recovery)，同库公开入口参与，不跨owner私表读写。

此处规定原子集合，不要求把所有模块写成跨网络大事务。Account ACK、经济待交 ACK 按准确原修订可靠接续；提交未知沿 [SYSTEM §4](02-SYSTEM.md#coordination) 核原结果。P02～P04 补齐各模块具体边界（包括初始化/源删除/应用、模拟观察、流锚更正闭包、来源覆盖、遗留责任与安全清理、数据集文件和结束），不能用此基础表替代完整合同。网络、大计算及文件 I/O 不进入共同短门；预先有界核对/可靠封闭与最后短提交按准确修订衔接。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 6. 物理实施与文件持久化

实施方案必须将业务唯一性、约束、事务及锁序落实到相关 PostgreSQL DDL/迁移、SQL 和程序实现，使用真实 PostgreSQL 测约束、原子性、精度、并发和 COMMIT/ACK 故障。不必提前穷举辅助表、索引和技术字段；也不能在后续实现中各自定义同一逻辑对象。

Flyway 是 schema 迁移权威；jOOQ 从迁移后的实际结构生成。V1 的表、迁移编号或历史运行不是 V4 新库的自动基线，升级及数据迁移另行授权。已有正式事实不因改 schema 删除。

文件正文、manifest、可靠发布、密文及数据库引用需要明确原身份、未知回执和故障证据；不能把跨文件/数据库写冒充单一 ACID 事务。Account 和 Backtest 分别细化自身协议。共同留存及一致备份见 [SYSTEM §8](02-SYSTEM.md)。
