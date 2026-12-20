# Account｜身份、操作和私有来源数据

[归属](#ownership) · [身份](#identity) · [绑定](#binding) · [操作](#operation) · [来源头](#head) · [余额](#balance) · [读取](#jobs) · [观察交付](#observation) · [限制](#restriction) · [清理](#cleanup) · [数据验收](#verify)

<a id="ownership"></a>

## 1　数据归属与字段通则

Account 只写本卷八表。数据限于非秘密的身份与资格依据、实际资产证据、必要事实和交付进度。[密钥及候选](../modules/account/SECURITY.md#secret)只在当前进程的受控位置。任何表均不保存 Key、Secret、密码、加密输入、派生值、签名、可用令牌、秘密摘要或含这些内容的请求响应。原始事实按允许字段取无损内容，不能把私有传输整体当作证据包。

| 需要回答的问题 | 权威位置 | 不可由它证明 |
| --- | --- | --- |
| 本套数据允许哪个账户 | `account_identity, account_binding` | 当前内存密钥可用 |
| 本次本人操作发生了什么 | `account_operation` | 另一代次已启用或交易已成交 |
| 余额、版本和缺口 | `account_source_head, account_asset_balance` | 业务归属、预算、订单和费用 |
| 剩余工作、来源事实和接收情况 | `account_read_job, account_observation` | 资金已应用、所有责任已清 |
| 哪一项能力受限 | `account_restriction` | 其他保护已经解除 |

- [共同定义](../03-DATABASE.md#values)适用。未标 `?` 必填。`id` 为 UUID，`rev` 为正 BIGINT，自 1 开始，`seq` 为非负 BIGINT，计数自 0 开始，实变受检递增，禁止环回。`us` 为 UTC Unix 微秒 BIGINT。`amount` 为无损 NUMERIC，保原币种和精度。枚举用受约束 TEXT。`key` 为有边界、确定性精确比较的规范 TEXT 身份，实际外部标识保原串。复合键逐分量准确比较，不能靠可碰撞拼接或散列认定相等。
- `evidence` 为按版本严格校验的有界 JSONB 对象，含 `formatVersion` 及列明的实际成员或可靠不可变引用。精确数值用字符串，保单位、来源时间精度、误差、可判次序及缺项。引用在全部使用期内可还原，不能只指向会替换的最新行。关键身份、修订、范围和检索字段单列。可选字段只在明确不适用或列明缺失时为空。
- 默认限[本安装、本套数据](../03-DATABASE.md#identity)，每次入口重核。实际账户域含交易所、环境、外部命名范围和稳定 UID。相同寿命的内部子项用真实外键，跨模块不反查私表、不以级联破坏独立责任。唯一键已能覆盖的读取不重复建索引。全卷服从[真实写序](../03-DATABASE.md#locks)，其他模块通过公开方法参与同一实际连接和外层事务。

<a id="identity"></a>

## 2　account_identity　稳定账户

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `account_id` | id | 主键，首次确认建立。不能用候选、密钥或周期 ID 代替 |
| `exchange, environment, uid_namespace, uid` | key | 四列唯一，均由[真实证明](../modules/account/SECURITY.md#permission)确定。准确环境和稳定 UID 原值不可改写 |
| `relationship_basis, verified_at_us, revision` | evidence、us、rev | 专属关系、核验来源、对象、时点和资格范围。新依据不得抹掉已有授权对旧证明的实际依赖 |

验证前只在候选及非秘密操作中保存必要范围，未确认不得建立可用身份。换钥不新建账户。身份冲突或必要身份缺失时限制实际使用，不以空表证明首次启动。

<a id="binding"></a>

## 3　account_binding　唯一绑定位置

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `slot, data_id` | SMALLINT、id | `slot=1` 为唯一主键，`data_id` 必须等于当前数据身份。整套数据仅一个位置 |
| `account_id, first_operation, bound_at_us` | id、id、us | 引用稳定身份及首次确认操作，`first_operation` 对应本套数据的 `account_operation.operation_id`。首次绑定后均不可改。该账户可供多个交易对 |
| `binding_revision, disable_sequence, security_revision` | rev、seq、rev | 关系依据、已登记停用次序与安全影响分别推进。候选尚未绑定时停用仍由内存和原操作负责 |
| `proof, latest_operation` | evidence、id | 本次资格、本人确认、完整影响及对应关系操作。`latest_operation` 引用本套数据的 `account_operation.operation_id`。只保留不可复用的证明 |

[确认绑定](../modules/account/README.md#activate)时锁实际唯一位置。尚无行则由稳定数据身份和唯一键裁决首次写，不能靠锁空查询。身份、关系、相关参与方必要效果及原操作关系分量同成同败。唯一冲突后重新核真实对象，不能把竞争失败变成换绑。数据存续期间不释放位置。

<a id="publication"></a>

### 关系和内存发布的先后

| 已经发生 | 允许的下一步 | 失败及恢复 |
| --- | --- | --- |
| 关系未提交 | 仅原关系事务处理。已有绑定只核同一稳定账户，换钥前须已停用 | 失败保持未启用，未知查原操作，不还原旧密钥 |
| 关系可靠提交 | 原调用连续持门与排他，在候选有效期内确认旧准入已封闭，安装本次密钥并保持禁交出 | 实际安装失败仍保绑定，关闭不明能力。不能重新执行旧发布 |
| 实际安装完成 | 原关系事务已结束，以独立短事务按原操作和 Account 次序登记真实安装事实、槽修订、关联关系结果及回执 | 失败或未知先禁用，查数据库和实际槽，不得回装旧密钥 |
| 登记可靠且终检通过 | 才能在释放门前实际开放该新槽 | 后来停用或进程已退出仍可查历史安装，不能从历史行再开放 |

停用先封闭实际准入，随后登记安全操作、停用修订和受限范围。不能保存时继续禁止。换钥分别使用停用和激活的原操作。停用结果未明不得启动后续激活，激活失败保持停用。受损且可能回退时按[连续性要求](../02-SYSTEM.md#recovery)限制。登记与进程槽无跨介质原子性。

<a id="operation"></a>

## 4　account_operation　原操作和非秘密回执

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `operation_id, data_id, target_key, action` | id、id、key、TEXT | 主键 `operation_id` 在本套数据内唯一，复用先核原域和授权。`ACTIVATE / DISABLE / REFRESH_ASSETS` |
| `account_id?, phase, expected_basis, request_basis` | id?、TEXT、evidence、evidence | 首绑尚无身份或未绑定即停用可空。其余核实际账户。固定原非秘密输入、成员和预期修订。激活只有一个原键，阶段另记实际输入、确认或取消依据 |
| `execution_id, boot_id, activation_id?, cancel_sequence?, phase_basis?` | id、id、id?、seq?、evidence? | 真实执行、进程、需要时的唯一激活代次及取消顺序。激活代次有值时唯一。阶段保非秘密验证及实际确认，不存可用候选材料 |
| `job_id?, registered_at_us, finished_at_us?` | id?、us、us? | 读取关联只在登记实际工作时有值。可靠结束才有结束时间 |
| `status, result_known, parts, revision` | TEXT、BOOLEAN、evidence、rev | 对应[五种结果](../02-SYSTEM.md#operation)，前三种已证终态为真，待处理及未知为假。保存关系、发布、关闭、余额版本、影响及各自未清范围、原因和真实时点 |

`operation_id` 和[绑定](#binding)中的两处直接引用均存 UUID。接口统一传规范小写 UUID 字符串。`phase` 按动作限定，激活用 `INPUT / CONFIRM / CANCEL`，停用用 `DISABLE`，刷新按[刷新阶段](../modules/account/SOURCE.md#balance)取值。结果在 `parts` 保存，已关闭但回执未知不标可靠成功。

**普通刷新。** 按本套数据及实际账户查。仅对 `action = 'REFRESH_ASSETS' AND finished_at_us IS NULL` 的行按 `account_id` 设条件唯一索引。进行中和结果未知都占这一位置。只对已绑定账户登记，账户不能为空。

1. 核本人权限及原操作键。新请求在同一事务锁该账户的余额来源头，重查在途、激活代次及 `expectedRevision`。`refreshRevision` 是服务端对本套数据、账户、当前激活及来源头 `revision` 的版本引用。无可信头时不发资格。首次激活在受保护的写入中建立或核实余额头，未读时不填余额及其时点。
2. 空闲且版本相符才登记操作和读取需求，同时推进来源头修订。此处不改 `balance_revision` 或 `impact_revision`。提交不明先核原事务。原键同内容返回原状态，其他请求遇未结项不入队。旧请求沿用原版本，禁止换配新版本。即使旧详情已清，原版本也不能再登记。登记不会推进余额时点。
3. 在同一账户保护下核原操作、实际工作和发布结果。可靠结束时同次写终态与结束时间，用本次替换上一份已结束结果。成功才[整体发布余额](#balance)，失败保留可信余额及其时点。未明保留本项和前一份结果，不启动下一次普通刷新。未获登记的冲突或受限请求不替换最近结果。重启后先核原执行和发布，不续发未完成的刷新。无须按回包时间排序。

<a id="head"></a>

## 5　account_source_head　覆盖、当前性和预算

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `head_id, domain_key, source_kind, range_key` | id、key、TEXT、key | 主键 `head_id`，后三列唯一。按真实来源、账户、能力及过滤区分。共享限额按实际 IP、UID、端点及时间窗归并，不复制权威余额 |
| `account_id?, execution_id?, revision, impact_revision` | id?、id?、rev、rev | 实际账户已知时必须匹配。候选验证或非账户共享维度可无账户外键。工作执行时有代次。实际影响变化推进影响修订 |
| `basis?, coverage, limits` | evidence?、evidence、evidence | 资格、费率、静态规则、时效、已证 C 与缺口 G、续点、适用限制及来源计量引用。无证据须显式缺项。共用限制只有一个实际计量位置 |
| `balance_revision?, request_start_us?, observed_at_us?, balance_basis?` | rev?、us?、us?、evidence? | 仅账户余额头已有可信截面时同有。保来源时间、接收时间、完整成员依据、发布代次及失效原因。空资产集也能区分未读 |

来源类型限身份及权限、账户余额、账户规则、费率、订单、成交与费用、私有事件及真实读取控制。适用的真实来源维度和 Market、Trading 共享[全程序预算](../02-SYSTEM.md#resources)，按原权威限制引用，不在不同表维护可分别花用的余额。实际未决项按稳定域、影响修订和原范围索引，不能对每一时间点新建一套头。

<a id="balance"></a>

## 6　account_asset_balance　当前完整余额集合

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `account_id, asset` | id、key | 联合主键，非空真实账户及原币种。每个币种一行 |
| `free, locked, source_precision` | amount、amount、evidence | 正常截面均非负，保原单位和精度。异常或冲突不能截平发布 |
| `head_id, balance_revision, observed_at_us` | id、rev、us | 必须属于同一账户同一余额头、同一截面和时点。不得混用头的普通修订 |

同一次外层事务锁原工作和来源头、复核代次和实际先后，替换全部行、头、覆盖、进度和适用回执。任何一项失败回滚全部。读者以同一短一致截面读头和成员。未知或较新失败保留旧集合及原时点。原业务已使用的不可变证据由使用方保存或持有可靠引用，不能随当前集合替换失去。无余额历史流水表。

<a id="jobs"></a>

## 7　account_read_job　有限取证工作

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `job_id, exclusion_key, work_key, account_id?` | id、key、key、id? | 主键及稳定工作唯一键。同一实际排他域只准一个未封闭的活动工作。初次验证用本安装实际槽排他，不能按不同候选绕开 |
| `demand_basis, required_ranges, progress, budget` | evidence | 原责任、兼容需求及截止、规范页、R/C/G、稳定续点、剩余、尝试及实际计量，受[轮预算](../modules/account/SOURCE.md#jobs)限制 |
| `state, execution_id, acquisition_id?, in_flight?, not_before_us?` | TEXT、id、id?、evidence?、us? | `READY / READING / WAITING / UNCERTAIN / CLOSED`。可能在途时必须有尝试 ID 和原页、开始时点、代次及交接状态。已知等待才给截止 |
| `opened_at_us, closed_at_us?, revision` | us、us?、rev | 只有旧调用和迟到执行可封闭时才关闭资格，保存未解决范围及实际承接方 |

工作按真实域、状态、最早未结位置及稳定 ID 查。活动资格受同一来源头及活动唯一范围保护，不能因换钥或改过滤转移。`work_key` 唯一，`exclusion_key` 对占有执行资格的工作唯一。当前 `acquisition_id` 有值时唯一，已结束尝试按原工作有界保存其事实和已耗，旧键不能再获取交出权。不同消费者保留各自原操作和使用范围，一次尝试只计一次实际成本。超限保存原进度，禁止把无限历史装入单行。

<a id="observation"></a>

## 8　account_observation　原观察与父交付

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `observation_id, account_id, source_key, source_revision` | id、id、key、rev | 主键及后三列唯一。来源键含来源种类、实际范围及原页或原事件身份。同来源修订不可覆盖 |
| `origin, observed_at_us?, received_at_us, coverage, impact` | evidence、us?、us、evidence、evidence | 原请求或事件、授权代次、实际内容及子项键、源时间精度、关联范围、缺口及影响。原时点不明显式待核 |
| `delivery_id?, target?, delivery_revision?, delivery_state` | id?、TEXT?、rev?、TEXT | `NOT_REQUIRED` 无交付三字段。`PENDING / PARTIAL / CONFIRMED` 三字段齐全，目标仅 `TRADING`，父键非空唯一 |
| `receipt_basis?, confirmed_at_us?` | evidence?、us? | 部分接收可保存有证子范围。完整确认须带匹配的原目标、全部必要子范围及可靠回执和确认时点。未确认无该时点 |

按账户、未交状态、接收时点及稳定主键扫描。保存[来源原页](../modules/account/SOURCE.md#observe)与来源头、缺口、进度及必要保护同次提交。父交付原目标和内容不可变，推进只改接收证明与交付修订。无交付只用于确无交易接收责任的必要来源证据，余额不按币种造观察。新来源更正另存有据修订，不以收到更晚判定更正。释放归并锁后再按[实际接收](../modules/account/SOURCE.md#handover)确认。旧父键不能结清新修订。

<a id="restriction"></a>

## 9　account_restriction　独立保护

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `restriction_id, domain_key, cause_key, affected_key` | id、key、key、key | 主键。其余三项联合唯一，含原原因发生身份与受影响的真实能力及范围 |
| `trigger_basis, started_at_us, state, revision` | evidence、us、TEXT、rev | `BLOCKED / CHECKING / RELEASED`。待核仍限制。时效或新证据使旧资格失效时同次更新相应影响头 |
| `release_basis?, released_at_us?, operation_id?` | evidence?、us?、key? | 可靠解除才记前两项。本人操作按真实组织方保完整原操作引用，沿用 `key`，不限定为本模块操作号。核原原因和修订，禁止清除后来新触发 |

按真实域、当前生效、受影响范围索引。来源暂时失败按原限额头管理。涉及能力停用、身份、权限和无法可靠使用的独立原因分别保持。跨模块严重故障由 Trading 汇合实际证据，Account 只处理所属分量。库不可写时先在出口禁用，重启不从空缺推定安全。

<a id="cleanup"></a>

## 10　保留与恢复

- 身份、绑定和必要安全回执随本套数据保留，日常清理不开放改绑。普通刷新仅保留当前未结项和最近一份已结束结果。替换时清理失效的旧刷新详情，仍有依赖的来源、计量和交付证据按各自原责任保存。已清原号只答不可查。查询不触发清理。
- 工作结束不消除仍有效的等待、来源影响或交付责任。观察有多个使用方时，先核真实原单、费用、未决影响、授权隔离、原操作、周期与独立接手方。可证明拆分的只清无用专属内容，不能更改仍保留的原证据。不可安全拆分时保留必要整体并说明依赖。最后依赖消失才清无用专属项。
- 提交未知按[原排他及新读取](../03-DATABASE.md#unknown)逐项核实际效果。不凭删除、旧回执或余额推定许可。全卷纳入[主动初始化](../03-DATABASE.md#reset)，成功后不另存旧 UID 或旧限制。普通重启、换钥及故障恢复不清原保护。

<a id="verify"></a>

## 11　数据验收

| 注入点 | 应见结果 |
| --- | --- |
| 首次激活、停用后同账户激活、刷新与旧号重放 | 主键及绑定的两处直接引用均为 UUID。首次引用不变，最近引用只随关系操作更新。普通刷新不改变绑定。旧刷新详情已清，重放不再登记。独立保护按原组织方定位 |
| 两会话首次确认不同 UID，或关系提交后断电 | 至多一份可靠关系。下次不从绑定行恢复密钥。旧候选不可发布 |
| 停用已关闭实际槽，记录提交未知 | 当前新交出为零，原回执仍待核。迟到成功不开放 |
| 两窗刷新，同一账户首次结果未明，随后失败 | 新增普通刷新只有一笔，待核不排队。核清失败后可再申请，失败结果与上次可信余额分列。旧请求迟到不重启刷新 |
| 完整余额替换中断、同一币种重复、旧代次更晚到达 | 无混合截面，无错误删行或假零。重新读取不扩大原资格 |
| 同一页计量已登记，交出或保存结果不明 | 旧工作未封闭不得重领，预算不返还。已交旧事实按原版本核，不移植当前资格 |
| 多项观察仅部分接收、新版本与旧确认竞争 | 保未清责任，旧确认不消新影响。接收完成也不能据此推断已入账 |
| 删除原周期时仍有独立订单使用同页证据 | 保留真实依赖，旧周期权限不得重启。最后使用者解除后按实际范围清理 |

还须以[工程证据](../04-DEVELOPMENT.md#checks)验证实际约束、并发等待、进程和凭据隔离、资源、故障和真实来源能力。
