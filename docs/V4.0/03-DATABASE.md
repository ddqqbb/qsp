# QSP V4｜数据库设计

> 原 P01 集中逻辑模型基础 HUMAN_PASS 历史保留；本次 R01～R10 定向更新的核心身份、关系及原子集合已获 Human 验收 `HUMAN_PASS`，独立审核及收口记录见 [README](00-README.md#current-work)。本次 P02 正式编制已详细展开 Market、Strategy 候选数据，待 Codex 独立审核及 Human 验收；P03/P04 其他 owner 骨架及原技术责任保持。当前不是完整物理表清单、DDL 或已迁移 schema。全部技术待验保持。

[返回总目录](01-INDEX.md)

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 1. 设计原则

PostgreSQL 保存正式业务事实及可靠事务；独立数据集正文、秘密文件等需要可靠保存的文件与数据库引用共同构成持久化集合。每一业务对象归属唯一 owner，集中设计不产生第八个模块，也不开放跨 owner 仓储、生成表或 SQL。

- 核心身份、关系、业务含义、必要唯一性与原子性在本文件集中维护。
- 公式、资格和状态变化的详细语义由实际业务 owner 定义；页面展示、接口普通 DTO、临时变量不作为集中数据库字段字典。
- 一个逻辑对象不一定对应一张表。技术字段、完整物理关系、索引、DDL 与 Flyway 迁移由对应实施方案提出并审核。
- [共同资源顺序和未知处理](02-SYSTEM.md#coordination) 是本文件事务设计的前提；不以全局锁或数据库状态字段代替业务许可。

<a id="table-design"></a>

### 候选表设计格式

按实际模块功能逐步维护：

| 内容 | 设计深度 |
| --- | --- |
| 表清单 | 候选英文表名、中文含义和主要用途。 |
| 核心字段 | 字段名、建议类型、业务含义；标明重要必填/可空语义与逻辑主键、业务唯一键。 |
| 关系图 | 局部 Mermaid ER 图，标明基数、必要引用及 owner；核心表逐步明确后补全局核心 ER 总图。 |
| 关键约束 | 唯一性、不变量、可靠事务、未知与恢复所需证据。 |

表名、拆分/合并、物理主键、精确字段类型、索引及完整 DDL 尚可在后续设计和编码前实施方案中调整；业务身份、必要唯一性、精度及原子性必须保持。无需为每个对象强制建独立表，不把普通缓存或展示字段全部持久化。候选设计直接维护最新正文，不保留过时结构。

Portfolio 章节保留 P01 候选表示例及公共/运行经济关系；Market、Strategy 在 P02 展开候选表、字段及局部 ER；Backtest、Shadow 及其他 owner 保留必要候选骨架。其他模块在相应阶段展开，不为每币种复制表或预建无用对象。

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

本节展开 P02 的候选逻辑组织；功能及算法唯一主定义见 [Strategy](modules/STRATEGY.md)。scope 的运行生命周期仍由相应 owner 管理，以下只存 Strategy 自有控制、配置、判断及状态。候选表拆分/合并、物理 FK/索引、状态编码、JSONB 结构及 SQL 留编码前实施方案，不以改变物理形态降低原身份/精度/原子性。

#### 候选表清单

| 候选表 | 中文含义 | 用途 |
| --- | --- | --- |
| strategy_config | 源策略 | 交易对内独立可编辑完整配置 |
| strategy_snapshot | 应用快照 | REAL/Shadow 不可变实际应用配置 |
| strategy_runtime | 策略运行头 | 当前应用、控制、计划、可靠前态/进度及未决轮 |
| strategy_share_state | 份额策略状态 | 当前卖出绑定、追踪、止损计划及有效触发 |
| strategy_calc_state | 必要连续计算状态 | 指标实际前态、种子、位置与计算代次 |
| strategy_key_round | 关键正式轮 | 产生 Candidate 的完整原轮判断及共用实际依据 |
| strategy_candidate | 正式候选 | 已可靠正式提交的单项交易建议及依据 |
| strategy_key_event | 关键业务事件 | 必要激活/冻结/转换、计划/触发、控制、恢复及实质限制变化 |
| strategy_operation | 业务操作回执 | 保存/删除/应用/控制等必要原操作身份和结果（可复用共同回执组织） |

不设置独立普通全量轮、最新普通判断、机会事实、单指标专表、FIXED 目标锁存或打印持久表。实际共享证据可规范化为可靠关联对象，不只存 hash；普通已可靠封闭轮不要求永久一轮一回执。持仓、原订单、firstFill/在途、VWAP、经济与来源权威仍归原 owner。

#### strategy_config / strategy_snapshot — 源配置及快照

| 候选字段 | 建议类型 | 业务含义 |
| --- | --- | --- |
| strategy_id | ID | 源策略稳定唯一身份；删除后不复用 |
| symbol | VARCHAR | 创建时固定准确规范化交易对，不可变 |
| name / name_key | TEXT | 原显示名及确定性 trim/ASCII 折叠比较键 |
| description | TEXT，可空 | 说明，按合法性限制 |
| config / format_version | JSONB / VARCHAR | 完整已保存合法结构、信号 itemId/树/机会、参数及单位、组件算法版本；不存运行状态 |
| revision | BIGINT 或稳定修订 | 当前源修订；保存/改名/删除竞争核准确预期修订 |
| snapshot_id | ID | 独立不可变应用身份，REAL/Shadow 实际新应用才生成 |
| purpose / business_run_id / symbol | VARCHAR / ID / VARCHAR | 快照固定准确运行与交易对；Backtest 不建应用快照 |
| source_strategy_id / source_name / source_revision | ID / TEXT / 修订 | 原来源身份及当时名称/修订，即使源已删仍保存，不强制物理 FK 阻删 |
| fixed_config / format_version / algorithm_versions | JSONB / VARCHAR / JSONB | 实际完整不可变配置及计算语义，不能回读最新源配置替代 |
| apply_operation_id / applied_at / applied_basis | ID / UTC 微秒 / 结构化依据 | 可靠应用事实、适用范围及原回执引用 |

逻辑键：源 strategy_id 唯一，(symbol,name_key) 原子唯一；快照 (scope,snapshot_id) 唯一且 symbol 匹配，实际新应用与准确原 operation 关联唯一，无变化/重复或只改绑至已有快照不造新 ID。源删除/同名重建不改快照、原订单、Backtest 固定配置；历史源身份不作为当前源存在条件。固定配置合法版本与状态存储格式分离。配置 JSONB 可按实际需要调整，精确小数以无损表示，不能经 JavaScript Number 回流正式依据。名称比较口径见 [策略库](modules/STRATEGY.md#strategy-library)。

#### strategy_runtime / strategy_calc_state — 控制、可信进度及连续状态

| 候选字段 | 建议类型 | 业务含义 |
| --- | --- | --- |
| purpose / business_run_id / symbol | VARCHAR / ID / VARCHAR | 运行逻辑键 scope，固定准确 symbol |
| current_snapshot_id | ID，可空 | REAL/Shadow 实际当前应用；未建立或 Backtest 不伪造应用快照 |
| fixed_config_ref | ID/结构化引用，可空 | Backtest 指向原子运行固定配置的真实依据，不复制一份配置权威 |
| main_control / buy_enabled / sell_enabled | ENUM / BOOLEAN | REAL/Shadow 原主控制及方向开关；Backtest 不赋运行中双开关 |
| control_generation / application_revision / execution_epoch | 修订/ID | 控制、应用、执行代次，拦旧计算及旧候选 |
| schedule_anchor / schedule_interval / schedule_revision | UTC 微秒 / 时长 / 修订 | 原计划，不以实际接收时间替代计划身份 |
| trusted_progress / closed_boundary / pending_round | 结构化字段或关联 | 已证推进、原轮键、必要提交结局、未完阶段、可证封闭栅栏及恢复引用；未知未封闭不得被后续轮覆盖 |
| realtime_fence / accepted_epoch_seq | 结构化证据，可空 | 实际固定/控制/处理边界及输入接纳顺序；Shadow 不能仅最大墙钟/轮次冒充已封闭 |
| recovery_basis / revision | 结构化依据 / 修订 | 原恢复授权、当前限制及实际依赖；逐运行独立 |
| component_id / algorithm_version / state_format | VARCHAR | 连续状态组件及实际算法、存储格式版本 |
| parameter_identity / input_sequence / allowed_from | 固定内容身份 / 结构化引用 / UTC 微秒 | 实际完整参数、字段/序列/合法起点，不能仅名称和 N 判同 |
| calculation_epoch / completed_position / input_revision | ID / UTC 微秒或根键 / 修订 | 计算代次、可靠完成态位置/内容身份，重复完成不推进 |
| seed_state / completed_state / evidence_ref | 结构化精确值/引用 | 实际种子、样本及前态、必要来源/投影；临时形成值不污染完成态 |

运行头逻辑键 (purpose,business_run_id)，symbol 必须与原运行一致。组件连续状态键为 scope、symbol、实际 component/algorithmVersion、完整参数、输入序列/字段、合法起点和 calculationEpoch；必要当前态可只维护一份可信值，不能靠最大时间推断旧未知全部成功。临时同轮去重另核评估位置、FORMING/CLOSED_OFFSET、可知截止、内容修订和前态。状态与正式轮提交原子一致；普通无动作/UNKNOWN 成功仍保存必要进度及封闭证据。Backtest 队列/历史槽/检查点编排及 Shadow 周期资格在 P04 主定义；本节字段只表达 Strategy 实际依赖的状态及引用，不另建编排权威。

#### strategy_share_state — 份额绑定、H 及止损计划

| 候选字段 | 建议类型 | 业务含义 |
| --- | --- | --- |
| purpose / business_run_id / symbol / share_id | VARCHAR / ID / VARCHAR / ID | 精确所属运行与份额身份；Portfolio 拥有真实份额 |
| sell_snapshot_id / binding_revision | ID / 修订，可按用途区分 | REAL/Shadow 唯一当前卖出绑定；Backtest 使用本子运行固定配置，不造应用快照 |
| tracking_epoch / activated | ID / BOOLEAN，可空 | TRAILING 追踪阶段及实际激活；FIXED 不造独立激活/H |
| peak_h / peak_basis / peak_observation_ref | ExactRatio/无损 decimal-r01 / 依据 / 引用，可空 | 实际 USDT 峰值及原投影、经济 basis、合法观察和当前证据 |
| activation_basis / freeze_reasons / conversion_basis | 结构化引用 | 激活事实、独立冻结原因、一次兼容转换及回执；不得以 H 空值清除责任 |
| stop_plan_id / stop_plan_revision | ID / 修订，可空 | 已建立适用止损价格计划身份，未建立/关闭不虚造 |
| stop_price_s / effective_loss_l / stop_basis | NUMERIC / ExactRatio / 结构化证据，可空 | 固定 S、实际 L 及准确 B/C/Q/q/W、收费情景、价格规则、快照及来源/经济修订 |
| trigger_id / trigger_round_ref / trigger_basis | ID / 引用 / 结构化依据，可空 | 可靠有效触发、实际行情 R、计划及授权、失效边界和原请求关系 |
| revision / state_reason | 修订 / VARCHAR 或依据 | 当前可信策略状态、真实受限及原状态变更 |

逻辑键 (scope,share_id)，symbol 一致；一个当前卖出绑定，原买入快照/订单当时依据不可改写。计划/触发历史及 H 转换证据按实际关键责任可靠保存，不要求每次普通 H 观察永久留档。已选不合格改绑整体拒绝；锁中合格改绑不清人工锁。触发不是 Candidate 或订单，不重复预占；失效不可复活。买入快照的条件必填/可空、经济根键及实际 partial/费用更正后 H 转换仍按 P03 责任细化，不在此处给没有 QSP 请求的已证事实虚造快照。实际份额/成本、锁定、占用、订单状态均经 owner 公开事实取得。

#### strategy_key_round / strategy_candidate / strategy_key_event / strategy_operation

| 对象/候选字段 | 建议类型 | 业务含义及约束 |
| --- | --- | --- |
| key_round: round_id / scope / symbol / schedule_revision / scheduled_at | ID / 运行键 / VARCHAR / 修订 / UTC 微秒 | 原正式轮身份；(scope,scheduleRevision,scheduledAt) 原逻辑键唯一，完整正式输入与前态固定 |
| key_round: evaluation_at / known_through / input_epoch_seq / control_generation | 时间/序/修订 | 实际可知截止、发布高水位、控制代次，不能以后来缓存替换 |
| key_round: subjects / fixed_input / decisions / state_basis | 结构化实际内容或可靠引用 | 产生 Candidate 时完整 BUY_SLOT、各 EXIT、原快照、指标/信号/机会、经济/执行依据和状态；同轮依据允许一份多引用 |
| candidate: candidate_id / round_id / scope / symbol / subject | ID/引用/运行键/VARCHAR/对象键 | 唯一原候选及完整可靠轮，准确买入或份额；每轮至多一项新买，同份额互斥退出 |
| candidate: kind / snapshot_or_fixed_ref / basis / expiry / control_revision | 枚举/引用/精确依据/适用计划边界/修订 | 实际判断、原量价/目标/止损计划等候选所需依据；不是订单、预占或已成交，Trading 唯一接纳 |
| key_event: event_id / scope / symbol / subject / kind / basis | ID/运行键/VARCHAR/对象/枚举/实际依据 | 激活、冻结、转换、计划/触发、重要限制建立/变化/解除、应用/控制/恢复等必要关键事实；可关联原轮或原操作；不强制复制无关整轮 |
| operation: operation_id / target / symbol / scope / expected_revision / content_identity / receipt | ID/对象/VARCHAR/适用运行/修订/实际依据/结果 | 稳定原业务键、固定内容及可查询可靠回执；源策略操作不强制有 scope，结果未知查原键，不用新键绕过 |

关键轮由实际产生 Candidate 的条件决定，不为普通 HOLD/SKIP/重复 UNKNOWN 写完整判断。普通轮成功以可靠运行头/封闭进度、实际必要状态、未完责任及关键事实证明；历史详情已不保留时只返回可证原结论，不凭最大轮号宣称所有旧轮成功。原未决 Candidate/原操作/模拟观察及恢复引用必须保留，不能因普通判断释放丢失。原子提交与未知核查见 [关键原子集合](#transactions)、[正式轮](modules/STRATEGY.md#evaluation)。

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

本节详细展开普通完成根、来源控制及必要质量证据；语义见 [Market](modules/MARKET.md)，无其他业务 owner 依赖。

#### 候选表清单

| 候选表 | 中文含义 | 用途 |
| --- | --- | --- |
| market_kline_15m | 15m 完成根及可信修订 | 普通长期可信完成行情、准确根与内容身份 |
| market_source_control | 来源控制 | 按真实限流作用域持久等待/暂停及必要证据 |
| market_quality_issue | 必要质量/更正依据 | 有实际依赖的冲突、失效、覆盖/更正与恢复证明；可并入核心根或轻量关联对象 |

普通需求、在途获取、连接、1s、形成根、实时成交/报价、当前 BNB 值、展示 MA 为有界临时对象；不建普通长期细行情/逐 GET 任务/下载进度/WS 会话表。被业务正式引用的实际价格和固定行情由消费 owner 按其留存合同可靠保存，普通缓存失效不破坏该内容。Backtest 独立数据集正文和管理信息由 Backtest 保存。

#### market_kline_15m — 可信完成根

| 候选字段 | 建议类型 | 业务含义 |
| --- | --- | --- |
| source_market / source_semantic / boundary_policy | VARCHAR | 准确市场、来源语义及根区间政策 |
| symbol / granularity | VARCHAR | 规范化交易对，粒度为15m，不混其他源或1s |
| open_at / end_exclusive | BIGINT | 无损 UTC 微秒半开根，15m=900000000μs |
| open_price / high_price / low_price / close_price | NUMERIC | 原无损 OHLC 正值及字段合法性 |
| base_volume / quote_volume | NUMERIC | 实际基础资产成交量、USDT 成交额 |
| taker_buy_base / taker_buy_quote | NUMERIC | 实际主动买入量额，分子分母同根同版 |
| trade_count | BIGINT 或无损整数 | 实际成交笔数非负，真实零成交需完整证明 |
| source_adapter_revision / source_time_unit / source_precision | VARCHAR/结构化证据 | 原协议/归档格式、时间单位、实际精度/原边界，不能按位数猜 |
| content_id / content_revision / source_revision | ID/修订 | 实际内容身份、准确修订及来源后继证据 |
| completion_basis / coverage_basis / content_through | 结构化依据 / UTC 微秒 | 有证完成、覆盖/接缝及真实可知范围，不能仅靠closeTime或本机过界 |
| accepted_at / accepted_epoch_seq | UTC 微秒 / 结构化序 | 可靠核验发布边界；接收/事件时点和源原精度按实际必要依据保存 |
| quality / current_revision / issue_ref | 枚举/修订/可空引用 | 当前可信头、冲突/失效及更正关系；不靠最大修订或最后到达选择赢家 |

逻辑根键 (source_market,source_semantic,symbol,granularity,open_at,boundary_policy)，endExclusive 须匹配；内容/修订身份另区分。根内同内容重复复用，异内容不得末写覆盖；有证后继才发布新可靠修订，必要旧值、冲突/影响及实际正式依据保留。候选结构可为根头+修订或一表分行，须能保证准确当前头、原身份唯一及质量失效可靠；不要求永久保留无依赖普通旧修订。形成根不写入完成根表。按准确源字段合法性验证；缺必要字段不能以0冒充完整行。普通历史保存允许有界批量，不为每根建独立持久业务操作；结果未知按原根和内容核查。

#### market_source_control / market_quality_issue — 来源控制与质量

| 候选字段 | 建议类型 | 业务含义 |
| --- | --- | --- |
| source_key / revision | VARCHAR / 修订 | 真实来源/限流作用域稳定键，不按 symbol、Key、页面分拆 |
| active_restrictions | 结构化集合 | 生效等待、证据、期限/notBefore 或期限未知、主动暂停及实际解除依据；多限制取交集 |
| control_basis / updated_at | 结构化证据 / UTC 微秒 | 原限制来源、时钟可信依据、排他/CAS 合并及必要保存/未知核查 |
| issue_id / affected_scope | ID / 结构化范围 | 实际 symbol、来源、字段、根/区间/用途影响与原身份 |
| old_new_content / source_revision / evidence | 可靠实际值或引用/修订/证据 | 冲突与有证更正、原完成/覆盖/时序，缺证不猜后继 |
| invalidity / resolution / recovery_basis | 结构化状态与证据 | 失效及真实解除、异常重启后无法确认失效范围的保护；不让旧正常标志恢复许可 |

来源控制按 sourceKey 唯一可靠合并，乱序不能缩短等待；数据库不可读、COMMIT 未知保本进程限制。普通额度不持久，冷启动各窗口从零可用预算恢复；网络接收与持久化非原子，断电丢限制证据窗口不伪称已证明期限。质量保护发现即隔离，持久化失败不继续用旧可信标志；异常退出按实际可能范围重核必要内容。候选 quality_issue 仅保存实际必要依据，不是普通根完整审计/永久逐包日志。

#### Market 局部逻辑 ER

```mermaid
erDiagram
    market_kline_15m o|--o{ market_quality_issue : root_or_range_issue
    market_source_control o|--o{ market_quality_issue : applicable_source
```

图表示候选关系，质量可覆盖多根/字段/范围，未必有根行或强制 FK。普通缓存按 source/symbol/粒度/根/内容修订保不可变值、引用与全程序资源上界。实际需求、固定交付、PriceEvidence 的原始值、目标用途/时点、源能力、原精度/可能区间、覆盖/顺序、核验发布、有效性及 policyRevision 通过 [公开能力](modules/MARKET.md#capabilities) 返回；正式 owner 保存实际值及证据，不创建永久 Market 缓存锁或将 datasetId 等同固定内容 ID。B-03 来源能力及工程仍待证。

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

此处规定原子集合，不要求把所有模块写成跨网络大事务。Account ACK、经济待交 ACK 按准确原修订可靠接续；提交未知沿 [SYSTEM §4](02-SYSTEM.md#coordination) 核原结果。P02～P04 补齐各模块具体边界（包括初始化/源删除/应用、模拟观察、流锚更正闭包、来源覆盖、遗留责任与安全清理、数据集文件和结束），不能用此基础表替代完整合同。网络、大计算及文件 I/O 不进入共同短门；预先有界核对/可靠封闭与最后短提交按准确修订衔接。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

## 6. 物理实施与文件持久化

实施方案必须将业务唯一性、约束、事务及锁序落实到相关 PostgreSQL DDL/迁移、SQL 和程序实现，使用真实 PostgreSQL 测约束、原子性、精度、并发和 COMMIT/ACK 故障。不必提前穷举辅助表、索引和技术字段；也不能在后续实现中各自定义同一逻辑对象。

Flyway 是 schema 迁移权威；jOOQ 从迁移后的实际结构生成。V1 的表、迁移编号或历史运行不是 V4 新库的自动基线，升级及数据迁移另行授权。已有正式事实不因改 schema 删除。

文件正文、manifest、可靠发布、密文及数据库引用需要明确原身份、未知回执和故障证据；不能把跨文件/数据库写冒充单一 ACID 事务。Account 和 Backtest 分别细化自身协议。共同留存及一致备份见 [SYSTEM §8](02-SYSTEM.md)。
