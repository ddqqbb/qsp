# Strategy｜策略数据与事务

[模块目录](../modules/strategy/README.md#functions) · [源](#source) · [快照](#snapshot) · [操作](#operation) · [运行](#runtime) · [计算](#calc) · [份额](#share) · [正式轮](#round) · [候选](#candidate) · [关键事件](#event) · [并发](#transitions) · [清理](#observation) · [验收](#verify)

<a id="ownership"></a>

## 1　谁持有实际内容

Strategy 独占下列数据的读写实现。其他模块经[允许的 Java 调用](../02-SYSTEM.md#modules)参与同一动作，不访问私表。使用[业务 Schema 与约束规范](../03-DATABASE.md#schema)。这里定义配置、应用、控制、连续计算和正式判断的数据，正式交易事实、资金账及任务生命周期仍由各自业务负责。

| 数据 | 真实关系与用途 | 生命周期 |
| --- | --- | --- |
| `strategy_config` | 一个源 ID 对应一份当前配置。按交易对共享 | 独立改删，原 ID 不转给同名新源 |
| `strategy_snapshot` | 每个实盘或模拟周期可有多份不可变应用。源只提供来源信息 | 与实际使用者及原运行共同核清，不能随删源消失 |
| `strategy_operation` | 原命令、实际目标、原内容与效果 | 保留核原结果和阻挡迟到请求的必要依据 |
| `strategy_runtime` | 每个运行至多一个策略头，指向本运行应用或回测固定项 | 跟随准确周期或子运行，旧执行必须可靠封闭 |
| `strategy_calc_state` | 每个可信计算身份一份必要连续进度 | 重建和清理按原依据、代次、真实引用处理 |
| `strategy_share_state` | 每个实际份额的原绑定、阶段、计划与触发 | 保管理事实和实际未清依赖，按原归属释放 |
| `strategy_key_round` | 产生过候选的完整一轮 | 原建议过期不单独清 |
| `strategy_candidate` | 按本轮唯一买入位置或实际份额给不可变建议 | 随准确原轮及真实引用管理 |
| `strategy_key_event` | 必要关键变化与前后依据 | 与原控制、原操作或原轮共同解释 |

### 字段通则

- 未标 `?` 非空，`?` 只在所述场景可为 NULL。`id` 为 UUID，`rev` 为正 BIGINT，初值 1，实变单调递增，禁止环回。`us` 为 UTC Unix 微秒 BIGINT，时长另注明。枚举为受约束 TEXT，布尔为 BOOLEAN。`scope` 展开为 `purpose TEXT, business_run_id id`，用途为 REAL、SHADOW 或 BACKTEST。另核固定 `symbol TEXT`。见[键与唯一范围](../03-DATABASE.md#keys)。
- `config` 指按[策略配置](../modules/strategy/CONFIG.md#validate)严格验证的 JSONB 对象，含文本格式版本。`evidence` 为有结构的 JSONB，带 `formatVersion` 及逐项列明的事实、范围、修订、版本或仍可准确取得的引用。数值和整数保无损字符串，金额附单位。忽略对象键次序，保留数组次序及业务身份。先核重复键、字段和资源，再转为 JSONB。内容不可由摘要、展示名或可变对象的当前值替代。
- 索引与约束采用确定性精确比较。主键或唯一约束能覆盖的读取不再重复建索引。相同寿命的从属行用准确复合外键或等效强约束。独立保留的来源、回执和跨模块引用不建会误删历史的级联。每次提交核真实成员和版本。未经证实的身份、状态或时间不填正常默认值。

<a id="source"></a>

## 2　strategy_config　源策略

对应[策略库和编辑](../modules/strategy/README.md#library)。草稿保存在页面，参数结构集中存一份。

| 字段 | 类型 | 约束 |
| --- | --- | --- |
| `strategy_id` | id | 主键，新建生成，不复用 |
| `symbol` | TEXT | 固定已核规范交易对，不能通过编辑换币 |
| `name, name_key` | TEXT | [显示名和规范键](../modules/strategy/CONFIG.md#name)，后端从原输入生成，写入复核 |
| `description` | TEXT? | 未填可空，清空输入允许空串，保持实际存值 |
| `config, format_version` | config、TEXT | 完整且与内层版本相同，算法和参数都在节点中，不能只存策略摘要 |
| `revision` | rev | 源修订，真实变更才增加 |
| `created_at_us, saved_at_us` | us | 实际创建及最近一次生效保存的时间，初次相同。无变化不重写 |

**唯一与查询。** 唯一 `(symbol,name_key)`，按确定性字节语义比较，不能用数据库默认忽略大小写或去音符排序。按交易对、规范键、ID 稳定列示，名称子串检索不套通配语义。主键读详情时复核交易对。没有独立启用标记、使用计数或每次编辑的历史正文。

**保存。** 锁外取得校验依据。写入时核本币确切源、权限及修订。新建或改名由唯一约束裁决规范名竞争，空查询不算占用。检查版本后再比值。实变一次写完，等值不改修订和时间。

- [BASIC](../modules/strategy/README.md#edit) 直接锁源核预期版本，仅更新名称、规范键、说明及相应修订与保存时间。保留原配置、格式和算法版本。不创建 `strategy_operation`，未明由本人按原 ID 重读现状。
- 新建及 FULL 先取得原操作排他，涉及现存源再锁源。完整校验配置，源与原效果同次提交。混合修改失败全回滚，不留下仅改名的部分结果。

**删除。** 核[一次本人确认](../modules/strategy/README.md#delete)、准确对象和修订，删除一行并记录原结果。与固定配置争用同一源保护。源先删则旧固定请求失败，固定先成则独立内容仍可读。不能反向锁运行、清应用、改订单或误删同名新源。仅整理源或导入无需进入真实写门。

<a id="snapshot"></a>

## 3　strategy_snapshot　独立应用

见[首次固定](../modules/strategy/APPLICATION.md#fix)和[切换](../modules/strategy/APPLICATION.md#switch)。仅 REAL、SHADOW。每次首次创建或实际新应用写一份。回测由 Backtest 保存固定内容，Strategy 不另存第二份。

| 字段 | 类型 | 约束 |
| --- | --- | --- |
| `snapshot_id` | id | 主键，外层的应用 ID 定位该记录 |
| `scope, symbol` | 运行键、TEXT | 跟对应策略头固定归属一致 |
| `source_strategy_id, source_revision` | id、rev | 源身份和固定时的修订。删除源后仍有意义 |
| `source_name, source_description` | TEXT、TEXT? | 固定时的准确名称及可选说明，不跟随改名 |
| `fixed_config, format_version` | config、TEXT | 完整配置、字段及实际算法语义。版本与配置一致 |
| `operation_domain, operation_id` | TEXT、id | 初始创建的原外层动作或实际切换动作，核准确域、作用域与内容 |
| `applied_at_us, application_revision` | us、rev | 真实生效时刻和本运行应用序号，创建从 1 起 |
| `application_basis` | evidence | 核准用途、原应用（首次无）、实际控制及来源版本、首次或换入、适用性条件和原确认依据 |

唯一 `(scope,application_revision)` 和 `(scope,operation_domain,operation_id)`。核当前指针按 `scope, symbol, snapshot_id` 精确关联，跨运行一律失败。按 `(symbol,source_strategy_id,applied_at_us,snapshot_id)` 查来源计数和列表，按 `(scope,applied_at_us,snapshot_id)` 查本运行历史。列表按真实筛选范围分页。按源名检索时用原 `source_name` 规范化，不能连接当前源行做必要过滤。

首次创建和切换时在同一事务内建立有效的头与快照关系。相互引用用事务末验证或等效的完整性检查，不留已提交的空当前指针。只追加独立快照，复用当前时不追加、不更新原名与时点。不作跨源、跨周期或跨历史内容去重。仅保留原来源 ID，快照读取不依赖现存源行。

<a id="operation"></a>

## 4　strategy_operation　命令与回执

[查询原结果](../modules/strategy/README.md#receipt)按实际命令入口办理。`(operation_domain,operation_id)` 为主键。策略库跨币文件、单币源、运行命令分别使用 `LIBRARY / SOURCE / RUN` 固定域。SOURCE 的 SAVE 只含 FULL。域内不以动作、币种、运行或目标变化绕过原键。外层命令的 Strategy 分量沿用原外层域及键，独立于上述三域，保原模块结果引用。多项分量同一次外层操作按真实成员记录，不能把一次登记拆成若干本人命令。

| 字段 | 类型 | 约束 |
| --- | --- | --- |
| `operation_domain, operation_id` | TEXT、id | 原域、稳定操作号。同键异内容拒绝 |
| `action, target` | TEXT、evidence | [命令动作](../modules/strategy/README.md#receipt)、准确对象或创建范围。外层参与另核原动作及固定成员 |
| `symbol, purpose, business_run_id` | TEXT?、TEXT?、id? | SOURCE 只填币种。LIBRARY 三项均空，成员各有币种。RUN 三项必有。外层按实际范围，不给多子项虚构单个运行 |
| `expected_revision` | evidence? | 适用的源、控制、应用、资格等修订，需比较时必给。首次创建不捏造旧源版本 |
| `content_identity` | evidence | 准确动作、规范请求内容、对象、全部有效参数及顺序、预期版本、原确认范围与实际依据。保必要可比内容或可靠不可变引用 |
| `status, result_known` | TEXT、BOOLEAN | 按[共同结果](../02-SYSTEM.md#operation)，APPLIED、NO_CHANGE、REJECTED 为真，PENDING、RESULT_UNKNOWN 为假 |
| `receipt` | evidence? | 可靠结局必有。含实际效果、身份、适用前后修订、原因、原作用范围和分量。未决只保已证部分 |
| `recorded_at_us, revision` | us、rev | 原登记时点及本条结论修订，可靠结局不能被后来的对象状态改写 |

原键优先读取。按稳定键核原归属，任何跨币、跨运行冲突都不得向错误对象返还原内容。按 `(purpose,business_run_id,recorded_at_us,operation_id)` 定位原运行相关责任。键查不到不能借当前状态判成败。重复点击还要按源预期修订、名称唯一、每次应用序号或同一控制变更等业务条件排除重复。未持久化的格式错误与明确提交的业务拒绝要区分。事务冲突按受保护的失败路径处理，不能宣称回滚已保存结果。

<a id="import"></a>

### 跨交易对导入怎样保持完整

1. [文件解析](../modules/strategy/README.md#import)和全量校验放在锁外。固定本次完整规范成员、实际顺序、字段与版本，含原文件结构及名称键。错误标原位置。预估整个事务及返回内容占用，超出能力则在写入前明确限制。
2. 在 LIBRARY 原键排他下核相同内容。对真实新请求，按 `symbol, name_key` 稳定顺序复核交易对、解析版本与名称。取用必要保护，首次插入由同一唯一约束最终裁决。每项新 ID、源行及包含 `index, symbol, strategyId, name, revision` 的整份结果一起提交，结果顺序按文件还原。
3. 末项冲突也撤销整批业务改变。可证拒绝才报零新增。成功后若有源被改删，原回执仍给当时结果，详情不足单列。未明结果先核原键及全部成员，不按当下名称重新插入。没有逐项提交、导入暂存表或永久原文件副本。
4. 导出用同一稳定只读视图覆盖全部源。一次读取或同一只读快照内分块，保持版本、排序及完整性，受限则明确失败。读取、比较、预填、取消和导出不建命令行。

**未知与保留。** 按[提交结果未知](../03-DATABASE.md#unknown)先阻止重复，等旧事务确定结束，在原排他下以取得保护后的新语句查原结果及真实效果。核不清则保持待核。不能自动重做导入、删除、换策或恢复。仍有原回执查询、冲突、恢复、引用、未交付或旧请求可能再生效的责任时保留必要身份及证据。仅在原义务已核清、旧路径可靠封闭且保留规则允许时收束。原详情清理后仍按剩余可靠结论作答，无证明时明确不可判。不能为比较操作保留整套历史库。

<a id="runtime"></a>

## 5　strategy_runtime　应用指向与执行进度

`(purpose,business_run_id)` 为主键。交易对、运行与原生命周期一经固定不得转给新周期。仅保存实际使用的生命周期依据和执行限制。实盘资格与资本归 Portfolio，实盘动作由 Trading 组织，模拟周期归 Shadow，任务与子项归 Backtest。

| 字段 | 类型 | 语义与条件 |
| --- | --- | --- |
| `scope, symbol` | 运行键、TEXT | 按固定交易对和原运行关联 |
| `current_snapshot_id, fixed_config_ref` | id?、evidence? | 正常保留时二选一。实盘和实时模拟必须指向本运行当前快照。回测必须给任务、子项、固定版本与可核原内容的引用 |
| `main_control, buy_enabled, sell_enabled` | TEXT?、BOOLEAN?、BOOLEAN? | 实盘和实时模拟必有。主控 RUNNING 或 PAUSED。待启动初值 PAUSED 仅表示尚未自动推进，页面显示待启动，首次启动才设 RUNNING。默认双开，可在待启动时改，首次启动不重置。回测三项均空 |
| `control_generation, application_revision, revision` | rev、rev、rev | 分别核控制、当前应用或固定依据、实际头部。控制代次在有实际控制影响时推进。回测使用内部执行保护，不创建本人控制 |
| `execution_epoch` | id | Strategy 原执行身份。模拟资格投影同时绑定外层执行代次及本运行唯一执行身份，两者按原映射核对，不能把外层递增数当 UUID。原回调只认可登记时的代次，封闭后不再使用 |
| `last_buy_close, last_sell_close` | rev?、rev? | 各方向最近一次实际收紧的控制代次，尚无则空。主暂停封两向，开回不抹去关断。独立的执行失效另核原依据 |
| `schedule_interval_us, schedule_anchor_us, schedule_revision` | 正 BIGINT 时长、us?、rev | 新建默认 15,000,000 微秒。实盘和实时模拟首启前锚点空，首次可靠启动才固定。回测为固定测试起点。已有计划不能因换策、暂停、重启等变更 |
| `lifecycle_ref, recovery_basis` | evidence、evidence? | 真实所属模块及资格、计划、原动作及修订。实盘可靠首启及每次确认恢复随本周期保存当次 `activation_id` 和原操作，区分首启与恢复。适用时给恢复要求、原因、仍有效限制、原封闭与本人确认依据。适用却缺证不能当作已解除 |
| `trusted_progress, pending_round` | evidence?、evidence? | 已有推进时保存准确原轮、计划点、实际结果与前序。未完成或未知时保原轮、阶段、作用范围、版本及恢复引用。不能靠最大时间判定全部已完成 |
| `realtime_fence, accepted_epoch_seq` | evidence?、evidence? | 实时用途有截取或发布依赖时保实际时点、已接受范围、来源、发布代次、序号、质量与版本。模拟含原待截取范围、实际 F、前序处理及参考可知边界。回测不伪造实时序 |
| `closed_boundary` | evidence? | 发生封闭时必有。原执行、关断代次、范围、未决、闭合效果及依据。结束另核进入键、最终截止和旧路径不可再写证明 |
| `simulation_gate, history_body_state, history_delete_ref` | evidence?、TEXT?、evidence? | 模拟任务或周期保所属模块真实资格投影、进度保护和正文状态 RETAINED、DELETING、DELETED。进入删除即存原外层删除身份、修订和封闭依据。实盘不用这组字段 |

- 按主键查运行。按 `(symbol,purpose,business_run_id)` 定位本币状态，按当前快照查真实应用。待核只查 `pending_round` 有值的范围，索引按实际恢复工作量验证。资格唯一由实际生命周期负责方保证，不在此另造活动头。
- 已运行实盘激活证据缺失或不匹配即待本人逐周期恢复。按原周期及当次激活核恢复依据，独立验证控制、执行代次和方向。创建待启动不写恢复同意。停用不批改运行，模拟和回测不引用实际账户。
- [回测位置](../modules/backtest/EXECUTION.md#position)在 `simulation_gate` 核原授予、执行代次和段界。段内许可、普通原轮与中间前态只在内存推进。`trusted_progress`、必要关键轮、经济结果及四类计数按同一段末前序提交。不作跨进程续算依据。未领取无头。
- [实时模拟](../modules/shadow/EXECUTION.md#inputs)在 `pending_round` 先可靠保待截取键、诊断发布位置、已核前序及可能受影响范围。实际 F 与 `accepted_epoch_seq`、输入引用、质量及封闭范围同次固定。截取未知时保原保护，不能清字段重取。只需当前必要依据，无逐轮准备表。
- 头部到当前快照核完整运行、交易对、快照身份及应用修订。回测引用固定子项，不能跨兄弟运行借用。未决原轮用 `(scope,scheduleRevision,scheduledAtUs)` 识别。提交前同时核控制、原执行和未决前序。回测取消与实时模拟成交均以原外层事实为准。
- **模拟正文清除例外。** 由所属模块证实整体删除、可靠终止、执行永久封闭且依赖已清。正常结局全部必要影响已交付。可靠失败的回测或可靠异常结束的实时模拟允许清除不完整专属虚拟事实，仍须核[保留与分离](../03-DATABASE.md#lifetime)。若头行还承担防旧执行责任，保留准确身份、交易对、执行代次、封闭证明、真实生命周期及删除引用、DELETED 与头修订。此时可释放应用指向、控制及方向、计划、进度、输入和普通恢复正文。对这类行按条件约束允许相应列为空，禁止据此再建运行。保留正文时仍须满足上表全部要求。

<a id="calc"></a>

## 6　strategy_calc_state　连续计算依据

由[指标算法](../modules/strategy/INDICATORS.md#averages)提供拟推进值。以下仅保不可直接丢弃的必要进度和恢复依据。临时形成值、能可靠重建的窗口缓存和同轮重复计算不逐次写库。

| 字段 | 类型 | 含义与不变量 |
| --- | --- | --- |
| `state_id, scope, symbol` | id、运行键、TEXT | 主键为 `state_id`，强关联同一运行和交易对 |
| `component_id, algorithm_version, state_format` | TEXT | 实际 EMA 或 SMA、计算语义版本、独立的状态格式。不能只核公式名称 |
| `n, price_field` | 正整数值 NUMERIC、TEXT | 真实周期与字段 OPEN、HIGH、LOW、CLOSE。拒绝小数周期和隐式取整 |
| `parameter_identity, input_sequence` | evidence、evidence | 完整规范参数、位置模式与偏移、市场、15 分钟网格、字段、来源语义、数据集或实时输入身份、真实边界与版本 |
| `allowed_from_us, first_target_us, origin_us` | us | 允许的历史下界、首次正式目标和实际计算起点。短历史须有真实起点证据 |
| `calculation_epoch, revision` | id、rev | 本组计算代次及前态修订，隔离不相容应用、重建及迟到结果 |
| `completed_position_us, input_revision` | us?、TEXT? | 有完成样本时两项均必有，给最后连续已处理完成根的开盘微秒及原修订。种子未满也可有完成进度 |
| `seed_state` | evidence? | 需要时保样本数、实际起点、未舍入和、种子、固定系数、有效连续样本依据。未满不伪造已完成 EMA |
| `completed_value, completed_state` | NUMERIC?、evidence? | 有可信完成值时成对出现。原规定精度的价格，USDT/基础币。保实际前序、算法与位置，必要 SMA 窗口和精确和或可靠重建引用 |
| `evidence_ref` | evidence | 已用字段、来源与质量修订、精确位置、前态、起点及完整值或可可靠读取的引用。指向临时缓存的句柄不够 |

**身份与写入。** 以 `scope, symbol, component_id, algorithm_version, n, price_field, parameter_identity, input_sequence, allowed_from_us, first_target_us, origin_us, calculation_epoch` 核完整身份。只将稳定输入序列身份计入，逐次来源修订归前态证据。运行保护内按稳定身份检索、比较实际参数及版本并排除重复创建。对相同身份分配同一代次内稳定状态 ID，主键约束首次占用。按 `(scope,calculation_epoch,component_id,n,price_field)` 取有限候选后逐项精确比较。先锁本运行头，再以新读取语句核相同计算身份。已有则复用，首建才分配 ID。未知或冲突不能改用另一 ID 绕过。不能只靠摘要，也不能将两个起点共享为一个状态。

**正式推进。** 回测段内按序计算，只随段末保存必要前态与关键依据。实时计算在事务外。按同一运行保护重核原输入、状态版本、控制、应用、原轮及真实更正，再与可靠轮次进度同次提交。只推进连续完成位置及必要种子，同格相同输入不重复累加。缺口不跳格。更早查询不回退头部，形成值不覆盖完成值。更正时保留原有判断的当时证据，受影响的新计算沿原起点可靠重建或限制使用。原事务待核时不第二次推进。

<a id="share"></a>

## 7　strategy_share_state　份额管理与卖出阶段

主键 `(scope,share_id)`。按 `(scope,buy_id,share_id)` 查同笔全体，按原应用查使用者。管理前核 [Portfolio 份额](PORTFOLIO.md#share) 的实际归属和完整成员，不能以这里已有的行数决定全部份额。按[初绑与阶段](../modules/strategy/EXIT.md#binding)维护。

| 字段 | 类型 | 内容与限制 |
| --- | --- | --- |
| `scope,symbol,buy_id,share_id` | 运行键、TEXT、id、id | 非空且固定，`buy_id` 对应原整笔和接口 `logicalBuyId`。不能借用同名交易对其他用途的买入 |
| `snapshot_id,fixed_config_ref` | id?、evidence? | 实盘和模拟用原买入快照，回测用原固定子项。二选一，不跟随当前指向 |
| `binding_ref,bound_at_us,management_history` | evidence、us、evidence | 实盘原请求或模拟买入成交、原应用版本、真实分配与经济回执、初绑修订、后续阶段和整笔锁影响的可查顺序。初绑内容不可覆盖 |
| `stage_id,tracking_state,tracking_basis` | id、TEXT、evidence | INACTIVE、ACTIVE、ENDED。原数量、成本及归属版本、冻结前后依据、控制代次与实际前序。阶段重开另取 ID |
| `peak_num,peak_den,peak_basis` | NUMERIC?、NUMERIC?、evidence? | 当前激活时成组三项必有，可信经济净利润峰值的精确比值，记录原轮、观察证据、费用情景及状态前序。旧峰失效仅保管理依据 |
| `freeze_causes` | evidence | 独立原因集合，含实盘准确占用请求、锁定代次、未清范围及解除证据。无冻结用已核空集。本人暂停保原适用状态 |
| `plan_id,stop_price,plan_basis` | id?、NUMERIC?、evidence? | 已建固定计划三项同有，正价，核网格、W、L、q、原情景、最低性证明、静态限制、适用与失效。未能建立的原因随状态保留 |
| `trigger_id,trigger_basis` | id?、evidence? | 成对。含原计划、原轮键、观察与时点、控制、阶段、有效性、原处置及失效依据。有效触发必须有适用计划。模拟只记录当轮触发依据，不延续触发资格 |
| `last_change,revision` | evidence、rev | 原效果及前后修订，按期望值更新。重放不覆盖后续状态 |

正式轮改峰、计划或触发先核实际阶段和完整前态。仅实盘接纳卖出同次登记冻结，实际原单终结按[真实后果](../modules/trading/RECOVERY.md#closure)核解除，冻结中不丢原止损接管所需依据。整笔锁与到账竞争先取共同原买入保护，再取本表实际成员。未具备可靠绑定时保护原分配，不能当作无管理范围。 [份额](PORTFOLIO.md#share)保最小取得、管理经历和绑定依据，本表保实际追踪、止损和控制阶段。已建追踪即使未激活也要可证。原买入与准确分配相同的初绑重放只核原结果，不回退现状。进入结束后不再补建管理。

<a id="round"></a>

## 8　strategy_key_round　有候选的正式轮

`round_id` 为主键，唯一 `(scope,schedule_revision,scheduled_at_us)`。按 `(scope,evaluated_at_us,round_id)` 稳定检索。按份额查询用实际成员关系，先筛再分页，必要时为已验证的成员查询加索引。没有候选的轮不建本行，按[可信进度](#runtime)及关键变化核实。

| 字段 | 类型 | 内容与限制 |
| --- | --- | --- |
| `round_id,scope,symbol` | id、运行键、TEXT | 原轮不可变。对下游关联同时校验运行和交易对 |
| `schedule_revision,scheduled_at_us,evaluated_at_us` | rev、us、us | 原计划、点和实际判断，回测取历史时钟。不得由插入时刻回填 |
| `execution_epoch,control_generation,application_revision` | id、rev、rev | 成立时实际执行、控制及应用，旧仓各自绑定另列 |
| `known_boundary,input_basis` | evidence、evidence | 前序处理、可知截止、固定需求、精确输入及质量。实时含发布头和实际先后，模拟含首次截取，回测含数据集版本、历史位置和阶段 |
| `member_basis,decision_basis` | evidence、evidence | 完整有序旧仓及修订、轮初资本和限制、逐份观察与结果、唯一买入位、组合及机会、未命中和未知原因 |
| `state_transition,result_basis` | evidence、evidence | 算态及份额必要前后依据、建议身份集合、关键变化、实际生效与期限依据及对应进度版本 |

与进度、全部实际状态和建议在[一次提交](../modules/strategy/ROUND.md#commit)内成立。逐项核集合无缺、无多、无重。内容大时在准备阶段落实有保留保证的不可变原引用，事务内只核及挂接准确版本。不能只留当前可变快照名、过期缓存键或摘要。

<a id="candidate"></a>

## 9　strategy_candidate　原建议

主键 `(scope,candidate_id)`。按 `(scope,round_id)` 及原对象查。约束每个原轮只有一个买入位置，每份至多一个退出或实盘接管。用买入行的原轮条件唯一与非买入行的原轮加份额条件唯一实现，不利用空值互异绕过。父轮同域、同代次、同交易对。

| 字段 | 类型 | 内容与限制 |
| --- | --- | --- |
| `scope,symbol,candidate_id,round_id` | 运行键、TEXT、id、id | 只关联完整已成轮，不能跨域替换 |
| `kind,share_id` | TEXT、id? | BUY 时无份额。FIXED_PROFIT、TRAILING_PROFIT、STOP、TAKEOVER 必给实际份额，TAKEOVER 仅 REAL |
| `application_ref,object_basis,decision` | evidence、evidence、evidence | 原应用或绑定、阶段、控制、买入预算与机会或退出精确目标，止损含原计划、S 与触发，实盘接管另含原请求及替换假设 |
| `valid_before_us,historical_phase` | us?、evidence? | 实时用途给下一点排他截止，回测给同次执行、位置及阶段，按用途二选一 |
| `dependency_revisions` | evidence | 原控制、方向关断历史、输入、成本、占用及影响范围，供当前性检查 |

无交易状态副本，不靠修改截止续期。实盘[原请求](TRADING.md#request)按准确来源防再次接纳。模拟[成交](TRADING.md#fill)按原动作去重，只在当轮执行。候选失效以实际控制、执行、阶段和期限判断。原建议的历史读取与当前资格分别返回。

<a id="event"></a>

## 10　strategy_key_event　关键业务变化

| 字段 | 类型 | 内容与限制 |
| --- | --- | --- |
| `event_id,scope,symbol` | id、运行键、TEXT | 主键 event_id，核原归属 |
| `category,change_kind,subject_key` | TEXT、TEXT、TEXT | [关键事件类别](../modules/strategy/HISTORY.md#history)及具体变化，稳定对象为原运行、整笔作用域或份额 |
| `origin_key,business_at_us,effect_revision` | TEXT、us、rev | 原操作、真实效果或原轮键，业务时点及原对象生效修订。无整轮行仍能核原键 |
| `before_basis,after_basis` | evidence?、evidence | 初建才可无前值。动作、影响成员、应用和控制依据、实际前后阶段、原因和关联 |

唯一 `(scope,subject_key,origin_key,change_kind,effect_revision)`。按 `(scope,business_at_us,event_id)` 及对象检索。与所述变化同写，控制关闭后重开保留中间事实。普通无变化观察和临时打印不建行。

<a id="transitions"></a>

## 11　控制、应用和并发

同一操作由有权组织各参与模块的业务入口办理。遵循[锁序](../03-DATABASE.md#locks)，原查询后等待过保护要用新语句重读。跨模块通过同一连接完成，禁止将需要一起提交的效果分发给其他线程。

| 动作 | 同次核验和改变 | 未知或失败 |
| --- | --- | --- |
| 创建或首次启动 | 实盘或实时模拟创建同时固定已选源、应用、运行保护、间隔及外层资格和资本。回测登记仅由 Backtest 固定源内容，领取初始化时才建立运行头并关联原固定子项。首次启动固定实际应用、方向、服务端可靠锚点、必要执行代次、实盘当次激活依据及结果 | 创建未知不能再次占资格，首启未知不能重新取锚点或重复分配本金 |
| 换策 | 原操作 → 资格与控制 → 实际依赖 → 末端应用和源。核待启动或本人暂停、原轮核清及确认。实变写新快照、应用指针和修订、相关代次失效、依据变化及回执 | 不能以新名称判断已换入。复用当前时不改指针、时点和代次 |
| 暂停、方向和恢复 | 核本人目标、控制代次、生命周期及适用预览。修改对应设置及代次，记录收紧边界、必要触发失效、影响、事件和回执 | 旧计算、未执行建议、模拟成交和实盘已接纳请求分别核。关后再开不能覆盖关断历史 |
| 原轮与封闭竞争 | 正式提交前重核原控制、旧执行、计划、固定输入、原状态及前序。封闭先成则禁止旧写。原轮先成则保留原效果 | 不能只查候选是否存在。未知阻止受影响后继，按原轮恢复 |
| 结束及清理 | 由所属模块核原成员、闭合和必要交付。Strategy 只收束自己的执行及实际依赖 | 封闭不足、引用不清、必要交接未成或原终态提交未知均不能报告全部结束或可删 |

原应用或方向改变时，控制代次与头修订分别反映实际变更。重新开放不会更新原请求的依据。核某方向已接纳未交出请求时，若原控制代次早于该方向的关断记录，不再授予新交出资格。还须按[实际先后](../modules/strategy/CONTROL.md#boundary)核原执行、独立保护、当前事实及真实交出。不能从当前开关反推旧资格。

<a id="observation"></a>

## 12　观察、依赖与清理

- [临时打印](../modules/strategy/CONTROL.md#print)只用有界内存。需求归本人会话、窗口代次、准确运行和订阅。后端只保有效需求与当前发送所需内容。浏览器每页每运行最多 120 条，不落日志表。释放、短断与超限均不能改变正式状态。
- 原买入绑定、正式判断、关键事件及订单所需的应用和计算依据须可独立核实。源删除后不因失去源行而删除快照或原结果。已有快照不单独删除。实盘冻结、旧单及遗留继续需要的依据先由实际承接方完整接收，不能仅留必须回查旧周期的 ID。
- [按生命周期清理](../03-DATABASE.md#lifetime)前核原执行封闭、待核命令、份额、原订单、迟到事实、关键历史、数据集和行情引用。先保留或交接仍有用途的证据，再按依赖解除使用关系、释放无用状态及指向、删除可清快照及正文。每个持有方在安全交付后通过 `releaseFixed` 释放自己的引用，最后一个引用释放后 Market 才能回收相应内容。普通清理不清源库、其他用途或必要回执。
- 主动初始化单独按[统一清空规则](../03-DATABASE.md#reset)办理，含本模块全部业务数据、运行引用及临时内容。上述日常清理条件不构成初始化准入。本人已保存的独立策略文件不随之清除。

<a id="verify"></a>

## 13　数据验收

| 输入或时序 | 必须观察到 | 禁止结果 |
| --- | --- | --- |
| 两窗改成同一规范名，随后旧保存回调到达 | 同币一个成功，旧修订冲突，异币可同名。BASIC 不产生回执 | 部分保存、重复源或复活已删源 |
| 最后一项导入发生重名，或提交成功后断线 | 前者新增零，后者原操作只对应一次完整结果 | 留下前几项或换键重建 |
| 固定源与删除交错、甲换乙再换甲 | 先成效果独立，回甲用新快照，旧仓仍核原甲 | 级联删除、改绑或拿当前版本替换 |
| 待启动调方向、首启结果未知、换策后恢复 | 锚点唯一，方向保留，恢复不平移计划，激活代次变化只确认所选周期 | 重建计划、自动恢复或重复分配 |
| 形成根多次到达、收盘重复、更正跨重启 | 临时不推进，收盘一次，按原真实起点核重建 | 临时值入完成态或重取种子 |
| 关断与旧计算、接纳、交出、原单成交交错 | 分别核先后、旧权限与原事实 | 旧请求复活、漏记已成交或用回包推断未发 |
| 清理与引用迟到、旧窗口重连 | 依赖完整才释放。旧运行不能再写或混入新日志 | 以空缓存证明无引用或从打印恢复正式事实 |

工程验证须覆盖实际 PostgreSQL 的字符比较、JSONB 及数值往返、唯一性竞争、同一连接、事务未知、锁等待与执行计划。另核跨进程隔离、时钟及来源、真实资源、故障恢复和[实盘启用条件](../04-DEVELOPMENT.md#real-gate)。
- 同一原轮并发提交、跨点、原响应丢失分别核进度、算态、整轮及事件的一致性。无候选已成不能因无整轮行再次加峰。
- 同份止盈及接管竞争只能保一个建议。跨域关联、同轮两行空份额买入、缺父轮或缺成员均拒绝。原建议过期仍可查。
- 锁与新份额到账竞争后无遗漏。冻结期间部分成交、计划实变、解锁及迟到初绑均不得恢复失效峰值。清理后旧回调不能重新建立份额状态。
