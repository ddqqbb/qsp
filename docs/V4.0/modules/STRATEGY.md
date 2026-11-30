# QSP V4｜Strategy 策略、正式判断与控制

> P02-RW01 技术设计重构稿，待 Codex 独立审核及 Human 验收；继承 Human 已确认 R01～R10 及 P01 已验收共同基础；工程与真实账户验证均未执行。

[返回总目录](../01-INDEX.md)

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="overview"></a>

## 1. 模块定位与功能导航

Strategy 是同交易对源策略配置、REAL/Shadow 不可变应用快照、正式轮、指标/信号/机会、份额追踪与自动控制的唯一 owner。它只依赖 Market、Portfolio 的公开能力；Trading 消费正式 Candidate 并独立复核执行。Backtest 持有自己的固定子运行配置，Strategy 供算法与合法性能力；Shadow 持有模拟周期及编排，使用 Strategy 各独立应用快照。

运行以准确 scope=(purpose,businessRunId) 与不可变 symbol 隔离，交易对符合 [SYSTEM](../02-SYSTEM.md#lifecycle)；同一运行一套统一正式评估，不因旧份额卖出快照不同启动并行评估链。跨交易对与跨用途可复用算法、合法不可变输入，不共享可变计算状态、资金、订单、H 或恢复许可。配置与公开行情不依赖活动 REAL、真实资金或私有账户。

Strategy 不请求真实发/撤单、不建立第二订单/资金/成交/模拟账本，不反向依赖 Trading、Account、Backtest 或 Shadow 私有实现。统一使用 Market 合法固定输入及 Portfolio 原经济事实；不从账户余额、图表或普通判断历史猜造资金及持仓。三个 H 含义分离：Strategy 峰值 H、Portfolio 净值高点 H_nav、Trading 不可撤回发送 H。

| 功能 | 技术设计与接口 | 数据 / 验收 |
| --- | --- | --- |
| 源策略创建、编辑、复制、比较、删除 | [策略库](#strategy-library) · [REST](#api-strategy-library) | [配置表](../03-DATABASE.md#table-strategy-config) · [验收](../04-DEVELOPMENT.md#verify-strategy-library) |
| 应用、改绑、快照与固定配置 | [快照](#snapshots) · [应用 REST/Java](#api-strategy-application) | [快照表](../03-DATABASE.md#table-strategy-snapshot) · [份额状态](../03-DATABASE.md#table-strategy-share-state) · [验收](../04-DEVELOPMENT.md#verify-strategy-application) |
| 运行、暂停、方向与恢复 | [控制](#control) · [REST/Java](#api-strategy-control) | [运行头](../03-DATABASE.md#table-strategy-runtime) · [验收](../04-DEVELOPMENT.md#verify-strategy-control) |
| 指标、信号及机会 | [组件/配置](#components) · [算法](#algorithms) · [两层组合](#signal-groups) · [六机会](#opportunities) | [计算状态](../03-DATABASE.md#table-strategy-calc-state) · [验收](../04-DEVELOPMENT.md#verify-strategy-signals) |
| 完整经济及止盈 | [经济](#economics) · [FIXED](#fixed-profit) · [TRAILING](#trailing-profit) | [份额状态](../03-DATABASE.md#table-strategy-share-state) · [验收](../04-DEVELOPMENT.md#verify-strategy-profit) |
| 独立止损 | [计划/触发/接管](#stop-loss) | [份额状态](../03-DATABASE.md#table-strategy-share-state) · [验收](../04-DEVELOPMENT.md#verify-strategy-stop) |
| 正式轮与候选 | [正式提交](#evaluation) · [Java](#java-strategy-round) | [关键轮](../03-DATABASE.md#table-strategy-key-round) · [Candidate](../03-DATABASE.md#table-strategy-candidate) · [验收](../04-DEVELOPMENT.md#verify-strategy-round) |
| 历史、必要状态及打印 | [留存](#history) · [REST/SSE](#api-strategy-history) | [关键事件](../03-DATABASE.md#table-strategy-key-event) · [验收](../04-DEVELOPMENT.md#verify-strategy-history) |

[接口速查](#capabilities) · [验收与待验](#verification) · [返回总目录](../01-INDEX.md)

### 内部组件及模块边界

```mermaid
flowchart LR
    UI["Vue / REST/SSE"] --> C["Config / Application / Control"]
    P["Portfolio 公开事实/经济"] --> E["Evaluation"]
    M["Market 固定输入"] --> E
    C --> E
    E --> I["Indicator / Signal"]
    I --> G["Group / Opportunity"]
    E --> X["Exit policies"]
    G --> R["Reliable round commit"]
    X --> R
    C --> DB["Strategy repository"]
    R --> DB
    DB --> View["Committed read / print"]
    View --> UI
    R --> T["Trading 消费 Candidate"]
```

箭头表示数据/处理流，不改变 [允许 Java 依赖](../02-SYSTEM.md#module-boundaries)。Trading 调用 Strategy 的公开读取/复核能力，Strategy 不调用 Trading 私有或公开业务服务。Backtest/Shadow 按自己的编排调用同一算法及公开能力；禁止公共/模拟跨运行状态共享。

| 组件 | 主责 |
| --- | --- |
| Config / Application | 源配置、合法性、固定配置、应用/改绑、原操作 |
| Control / Schedule | 每运行控制及实际调度边界 |
| Indicator / Signal / Group / Opportunity | 纯计算与实际依据 |
| Exit policies | FIXED/TRAILING、止损计划/触发、追踪兼容 |
| Evaluation / Commit | 固定输入、全对象评估、当前性及原子提交 |
| Read / Print | 可靠事实查询、有界临时打印，不启动评估 |

普通 Java 接口/组件，不新增服务、通用插件平台或独立状态权威。

共同协议、身份及原子集合见 [SYSTEM](../02-SYSTEM.md)、[DATABASE](../03-DATABASE.md#strategy-data)。本阶段定义完整 Strategy 判断与跨 owner 所需合同，P03/P04 分别完成经济/执行及模拟编排详细设计。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="strategy-library"></a>

## 2. 统一策略库、保存、比较与永久删除

- Strategy 一个模块及统一数据表，每交易对独立源策略库，同交易对 REAL、Backtest、Shadow 共用，不按用途建立独立档案，不为每币种复制模块/表，不增加币种注册或管理平台。
- 创建时固定规范化交易对（symbol、基础资产及 USDT），归属不可修改，不依赖活动 REAL、真实本金或账户权限。工作窗口固定交易对，不再要求选择币种或用途。合法已保存策略仅由同交易对三个用途按各自原准入及确认流程选择使用。
- 保留同交易对策略创建、编辑、保存、普通复制、并排比较、永久删除及明确应用能力。禁止跨交易对复制、应用、比较、切换归属，包括从历史快照或回测固定配置复制；本人可以在不同工作区分别手动填写相同参数，算法及普通组件代码统一复用。全部查询、详情、复制、比较、删除及应用按当前工作区 symbol 及准确对象核验。
- 取消跨用途专用复制、用途归属转换及用途专属名称空间。
- 普通策略复制仅复制实际配置，创建独立策略身份，不继承运行状态、应用快照、订单、资产、持仓、H、机会计数或运行授权。
- 不新增导入导出、策略草稿、档案启禁用、回收站、版本树、跨币种转换、自动晋升、评级、归档、标签平台或通用版本管理系统。

策略配置统一不改变运行用途隔离。REAL、Backtest、Shadow 的 scope、资金、订单、计算状态、经济结果、控制及恢复资格继续独立。

回测或实时模拟的成功结果不自动取得 REAL 应用或真实交易资格。

### 名称及保存合法性

策略名称采用同一交易对策略库内名称唯一规则（symbol,nameKey），不再按 purpose 分别判断唯一性。

名称原输入必须单行，trim 后为 1～80 Unicode 码点；说明可空、至多 2000 码点。比较键仅 trim、ASCII A～Z 折叠为 a～z，不做 Unicode 正规化、全局大小写折叠或内部空格合并。保留显示大小写及内部空格。V4 的 trim 技术口径采用 Unicode White_Space：U+0009～000D、0020、0085、00A0、1680、2000～200A、2028、2029、202F、205F、3000；名称先拒绝 CR/LF/VT/FF/NEL/LS/PS 换行，再 trim，不能靠去首尾空白掩盖多行输入。以确定性码点序列作 nameKey，不依赖数据库默认字符等价。该口径为技术组织，编码前以实际 Unicode/SQL 正反例核实。不同交易对可同名；保存合法性、原子并发检查保持。

删除策略后允许复用名称，但新策略使用全新身份。

原历史快照及 Backtest 固定配置保留实际来源身份和当时名称，不因同名重建、重命名或源策略删除而改变归属。

不通过名称判断策略身份或运行引用关系。

### 源配置与运行配置隔离

已保存策略属于可编辑源配置，不是正在运行的直接计算依据。

REAL 或 Shadow 正在使用某个策略时，允许本人直接编辑和保存该源策略，不要求先暂停对应运行，不要求先复制策略。

| 源配置保存的效果 | 必须不改变的对象 |
| --- | --- |
| 源名称/说明/合法完整配置及修订 | 应用快照、持仓绑定、原 Candidate/请求/订单 |
| 允许运行中直接编辑保存 | 连续状态、H、止损计划、机会计数、运行控制、自动授权 |
| 新任务尚未固定时可选新修订 | 已创建 Backtest 任务及固定子运行配置 |

运行始终使用其实际已经固定的合法配置。不得在正式评估、订单执行或恢复时临时读取源策略最新参数替代原运行依据。

本人真正希望改变正在运行的策略时，仍须执行原明确应用、影响预览、确认及恢复流程。

源配置编辑不需要暂停，不因此取消应用新配置的控制及安全边界。

用户直接创建、编辑、手动保存或取消未保存编辑；无独立持久 Draft。配置结构、参数、节点、联合单位或组件合法性失败即拒存，返回准确字段/节点及原因，保留页面未保存输入和原已保存配置；行情/资金/账户不就绪是运行适用性，不是合法配置的保存错误。当前已保存合法策略因程序版本不再支持的处理见 [组件版本](#components)。

同交易对两份已保存策略按同字段/单位并排比较，只读，不合并、排名、优化或生成复杂差异平台。普通保存/改名/删除命令核准确 symbol、strategyId、expectedRevision 与稳定 operationId；同键同内容复用，异内容冲突，冲突不自动加后缀。合法改名后旧名可再用；删除后重建必须新 ID。后端原子保证 (symbol,nameKey) 唯一，不能仅前端预查。

### 永久删除

允许本人永久删除当前交易对独立策略库中的已保存源策略，包括正在被 REAL、Shadow、活动持仓、未结订单或已经创建的 Backtest 任务引用的策略。

删除仅作用于可编辑源配置，不属于暂停、停用、结束运行、撤单或平仓操作。

已可靠建立的应用快照、Backtest 固定配置及原运行责任不依赖源策略继续存在。

| 删除源配置 | 不改变 |
| --- | --- |
| 永久移除可编辑源 | 当前 REAL/Shadow 运行、买卖开关、有效快照与持仓绑定 |
| 删除已有活动引用的源 | 原 Candidate/请求/有效订单本来具备的资格；H/止损/机会/资金/经济 |
| 源不再可选 | 已可靠创建的 Backtest/待启动 Shadow 固定配置 |

上述行为仍须满足各运行原有独立控制及客观保护条件。删除不会授予原本不存在的运行或交易许可。

删除前提供一次明确确认，展示准确策略及当前实际引用情况，重点说明删除不会停止正在进行的自动交易。

活动引用用于影响说明，不再作为禁止删除源策略的条件。不要求先暂停运行、解除全部快照引用或处理完所有订单。

引用信息无法可靠取得时如实说明未知，不显示为无引用；删除仍须满足准确源策略身份、当前修订及必要可靠操作条件。

删除与新应用、任务创建、模拟周期创建、编辑、重命名和复制之间须核准确 symbol、源身份、修订及可靠生效顺序。

新应用或新运行固定配置先可靠成立时，后续删除不影响该已固定依据。

删除先可靠生效时，尚未成立的新源策略应用、复制或创建操作不得继续使用已经删除的源配置；原预览失效，按实际对象重新处理。

已经可靠成立的原操作，仍按原身份及回执核查，不因源配置后来删除而冒称原操作失败。

不允许迟到保存复活已经删除的旧策略身份。删除结果未知时沿原操作核查，不换键盲目重复操作。

不级联删除应用快照、Backtest 固定配置、判断依据、交易事实、资金或其他运行记录。

原源策略身份及当时名称作为快照或固定配置自身的历史来源信息可靠保存，不要求保留已删除的完整源配置或维护回收站。

### 策略管理页面

当前固定 symbol 的策略列表、创建/编辑、保存、普通复制、同币种两份并排比较及删除；列表仅存在的源配置，显示实际应用/引用情况、现存应用快照数。引用无法核实时明确未知。一次删除确认必须提示正在进行的自动交易不会因删除停止。当前已有固定配置始终可按所属运行读取，源已删除标记准确，不建设回收站或历史恢复入口。

<a id="api-strategy-library"></a>

### 源策略 REST、配置保存及删除

路径相对 `/api/strategy/{symbol}`；共同类型、错误、会话及受保护 POST 规则见 [SYSTEM](../02-SYSTEM.md#http-contract)。查询仅返回本交易对；没有活动运行也能创建合法配置。核心 StrategyConfig 结构见 [组件配置](#strategy-config-contract)。

| Method / 路径 | 请求 | 响应 |
| --- | --- | --- |
| GET /configs | q?, cursor?, limit | Page<ConfigSummary> |
| GET /configs/{strategyId} | 精确源 ID | ConfigDetail |
| GET /configs/compare | leftId,rightId | {left:ConfigDetail,right:ConfigDetail}；同交易对两份已保存配置 |
| POST /configs/create | operationId, name, description?, config:StrategyConfig, copySource? | OperationView + ConfigDetail |
| POST /configs/{strategyId}/save | operationId, expectedRevision, name, description?, config | OperationView + ConfigDetail |
| POST /configs/{strategyId}/delete-preview | expectedRevision | DeletePreview |
| POST /configs/{strategyId}/delete | operationId,expectedRevision,previewBasis | OperationView |
| GET /operations/{operationId} | 原源策略操作身份 | OperationView；只读 |
| GET /components | 无 | ComponentDescriptor[]、configFormatVersion |
| POST /configs/validate | config, name?,description? | ValidationView；不保存 |

ConfigSummary={strategyId,symbol,name,description?,revision,compatible,compatibilityReasons[],actualUse:UseView,snapshotCount?:IntegerText}；UseView={known:Boolean,applicableRefs[],reason?}，未知不显示无引用或0。ConfigDetail=ConfigSummary+{config:StrategyConfig,formatVersion,algorithmVersions}。ValidationView={valid,issues:[{fieldPath,itemId?,code,message}]}。DeletePreview={strategyId,symbol,revision,actualUse,snapshotCount?,previewBasis,confirmable,warning:"删除源策略不停止自动交易",restrictions[]}。实际已知引用及未知准确呈现，引用本身不禁止删除；确认绑定源修订与影响，影响发生实质变化重预览。无需为每份历史引用建独立业务状态。

copySource 可空：普通新建时为空；明确复制源时含 {kind:SOURCE,strategyId,revision}；复制现存应用快照时 {kind:SNAPSHOT,purpose,businessRunId,snapshotId,revisionOrFixedIdentity}；回测固定配置由 Backtest 自己公开只读准确内容，页面预填普通新建（不允许 Strategy 反向调用 Backtest）。普通复制流程只复制实际完整配置，允许修订名称和不兼容参数后走正常创建；如确认动作仍以源/快照存在为前提，则确认时核准确原身份、内容/修订，源先删除则拒绝未成立的源复制。用户手动填写新策略不依赖历史源。新身份不得从名称或旧 ID 推断。

```json
{"operationId":"op-save-1","expectedRevision":"7","name":"趋势策略 A","description":"","config":{"formatVersion":"strategy-config-r01","signalGroup":{"groupId":"g1","operator":"AND","members":[{"itemId":"s1","enabled":true,"componentId":"S01","algorithmVersion":"s01-r01","position":{"kind":"FORMING"},"params":{"short":{"kind":"EMA","algorithmVersion":"ema-r01","n":"7","field":"CLOSE"},"long":{"kind":"SMA","algorithmVersion":"sma-r01","n":"25","field":"CLOSE"}}}]},"opportunities":[],"takeProfit":{"mode":"FIXED","unit":"USDT","target":"10"},"stopLoss":{"enabled":false}}}
```

示例版本标签为本轮候选技术标识，实际注册须与现行精确算法匹配。空 opportunities 表示六项均未启用；不取消共同保护。

页面结构（同一交易对）：策略库列表（查询、创建、复制、删除、实际使用）→ 编辑/双项比较；编辑区按信号树、六项机会、卖出配置分区，保存与取消保留清晰状态；应用快照为同页另一只读区域，点击运行分组或策略引用进入详情。具体组件名称与布局比例留实施方案。

| 前端操作 | 实现映射 |
| --- | --- |
| 列表/搜索/详情 | GET configs/ID；本币种，有界分页，明确实际引用未知 |
| 编辑/新建/复制 | GET components、源详情或现存固定内容；表单仅临时，validate 可用，最终 create/save 后端复核 |
| 并排比较 | GET compare；同字段/单位对齐，不排名/优化 |
| 删除 | POST delete-preview，明确一次影响确认，POST delete；不自动暂停/撤单 |
| 不合法/并发冲突 | 显示字段原因，保未保存输入及原配置，刷新后由本人决定 |
| 结果未知 | 禁重复提交，查原 operationId；已证原成功优先于当前源是否还存在 |

```text
saveOrDelete(command):
    check session + exact symbol + request shape
    take original operation exclusion; resolve prior result before target check
    same reliable content -> return original receipt
    different content -> OPERATION_CONFLICT
    verify name/config (save) or confirmed impact (delete)
    in same DB transaction: lock exact source/revision and name uniqueness
        recheck existence, sourceRevision, applicable preview
        create new id / update expected existing id / delete exact source
        persist original reliable receipt
    commit; publish reliable result only
    unknown -> original operation recovery; no resurrection of deleted id
```

源操作与新固定配置、应用/复制的竞争使用同一准确源资源排他及新 READ COMMITTED 核验；不持后序锁再取 SYSTEM 前序锁。首次创建在原操作及唯一名称约束下生成新 ID；不使用 upsert 让迟到保存复活。删除先可靠生效则未成立的新固定拒绝；固定先可靠成立则不改原历史。配置表及操作表：[配置](../03-DATABASE.md#table-strategy-config)、[操作](../03-DATABASE.md#table-strategy-operation)；[验收](../04-DEVELOPMENT.md#verify-strategy-library)。

### Java 源配置公开接口

```java
interface StrategyConfigApi {
    ConfigDetail readConfig(Symbol symbol, StrategyId id);
    ValidationView validate(StrategyConfig config);
    // 仅合法创建/应用确认在其原事务中固定准确已保存修订
    FixedConfig fixSavedConfig(Symbol symbol, StrategyId id, Revision expected);
    List<ComponentDescriptor> descriptors();
}
```

FixedConfig={sourceStrategyId,sourceName,sourceRevision,symbol,config,formatVersion,algorithmVersions}，实际不可变内容；调用者在原可靠确认时固定，不延迟到运行或队列领取。源查询/校验可由允许方向调用；fixSavedConfig 必须与调用方原固定操作可靠竞争，不能把预览返回对象当作已可靠建立。REST 保存/删除由 Strategy 自有操作处理，不对其他模块导出仓储。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="snapshots"></a>

## 3. 不可变应用快照、份额绑定与固定运行配置

REAL 按独立实盘周期管理应用快照；Shadow 按独立模拟周期管理应用快照。

应用快照属于准确 scope=(purpose,businessRunId) 及 symbol，不属于全局可编辑策略版本。

每份快照至少可靠保存：

| 内容 | 业务含义 |
| --- | --- |
| 快照身份 | 稳定、不可复用的原 snapshotId |
| 所属运行 | purpose、businessRunId、symbol |
| 来源策略 | 原策略身份、当时名称及适用配置修订 |
| 固定配置 | 实际完整买入、卖出、机会及组件参数 |
| 计算语义 | 必要组件、算法及配置格式版本 |
| 应用事实 | 实际应用操作、时间、适用范围及原回执 |

每次真正产生新应用效果并可靠成功时，按原合同生成不可变应用快照。

创建或保存源策略不生成快照。重复提交同一原应用操作不重复生成快照。完全相同现行应用状态且无实际变化时不生成空快照。

仅将合格旧份额绑定至已经存在的现行快照时，直接引用该快照。

实际发生 X→Y→X 的重新应用，不因配置内容与早期快照相同而合并应用历史。

每份快照完整配置只保存一份，允许同一运行内多个合法业务对象共同引用。

REAL 与 Shadow 不跨运行共享应用快照，不建立跨运行快照去重、合并或复用平台。

### 原持仓、判断与订单引用

原逻辑买入的买入快照身份保持固定；每个持仓份额继续拥有唯一当前卖出快照绑定。

应用新策略时，旧份额默认继续原卖出快照。仅本人明确选择且符合原条件的份额才允许切换。

原未结订单、未知发送责任、预占、迟到买入及其他原保护规则保持。应用新配置不自动撤改原订单，不恢复旧失效 Candidate、不借此清 H；实际接纳/发送资格按原控制及证据复核。

已经生成的正式 Candidate、交易请求及自动订单，固定实际使用的原策略依据，不随源配置保存、删除或后续应用变化而改写。

订单可通过原意图、原请求或相应可靠关联取得原快照，不要求在每张订单及其所有相关表中重复保存完整策略配置。

仍须可靠保存订单自身实际量价、授权、必要经济保护及其他原执行依据。

人工订单保留真实人工操作、确认及适用业务依据，不伪造自动策略判断。

Backtest 订单关联本子运行的实际固定配置，不创建 REAL 或 Shadow 应用快照。

[关键判断及实际计算依据](#history)须按留存规则保存。不可变策略配置不能替代实际行情、指标值、信号结果、费用依据、H 或其他必要正式证据。

### 应用及改绑的精确准入

每个 logicalBuyId 的 buySnapshotId 终身固定；每份额某一时刻只有一个当前 sellSnapshotId。历史上可以先后使用多个卖出快照，但每张卖单只固定一个。原 v1 买入后按 v2 卖 0.02 BTC、可靠终结后剩余 0.03 BTC 再切 v3 是合法历史；不能保存不断增长的“当前卖出快照数组”，也不为快照数量人为拆仓。

新快照默认只用于后续新意图；旧份额默认保持当前卖出快照。本人明确勾选的合格份额才切换。有效卖单、发送结果未知或相关占用未清的份额整份不能切换，不单独换未占用部分。明确选中不合格份额时拒绝此次整体应用，不能悄悄略过。卖单部分成交可靠结束后剩余份额仍保留旧快照，后续由本人再切换，不创建订单结束自动补切换队列。

原买单仍可能成交或后续成交/费用/归属未清，受影响份额不得切卖出快照，其他合格份额不受此禁令连带。原买单在新应用后到账，buySnapshotId 与新份额初始 sellSnapshotId 均为原买入快照，不能根据到账时间套新快照。原单多次成交仍是同一 logicalBuy；经济归属可证且尚未建立 trackingEpoch、未开始卖出时可归并，已建立 trackingEpoch（含尚未激活）或已开始卖出后的必要到账形成独立新份额，不继承旧 H，不增加首次买入次数或重复容量。

应用在暂停或无活动正式轮边界发生；已 START 正在自动评估的 REAL/Shadow 按原流程先暂停新正式判断，再预览、确认、可靠应用，之后本人独立恢复。源策略编辑保存本身不要求暂停。成功也不自动恢复。一次可靠本地原子提交包含新快照（若必要）、当前应用指针、被选合格份额卖出绑定与必要兼容状态变更、operation 回执。预览须含准确配置、scope/control/application 修订、选中份额、订单/经济/费用 basis 及影响摘要。确认前影响事实变化则旧摘要失效、重新预览确认，不能半切换。提交未知查原 operationId，不换键盲重试。

Strategy 页面采用两个轻量功能区域：

| 区域 | 主要功能 |
| --- | --- |
| 策略管理 | 创建、编辑、保存、复制、比较、删除及实际使用情况 |
| 应用快照 | 查询、分组、只读详情、复制为新策略 |

策略管理列表只展示当前交易对仍然存在的源策略配置，并显示实际应用情况及当前保留的应用快照数量。

点击快照数量进入对应源策略的快照查看范围。

快照数量按准确源策略身份及实际现存快照统计，不维护独立历史累计应用计数。

Backtest 固定运行配置不计入 REAL、Shadow 应用快照数量。

应用快照区域可以独立查看当前交易对全部现存 REAL、Shadow 应用快照，包括源策略已经删除的快照。

按所属实盘周期或 Shadow 模拟周期分组，支持必要用途筛选及原策略名称查询，并保持有界分页。

相同名称的不同来源身份不得合并统计或混淆展示。

快照详情展示原策略名称、所属运行、实际应用时间、完整固定参数、必要组件版本及实际使用情况。

当前应用、旧仓使用、仅历史引用、所属模拟周期结束、源配置已删除等信息根据实际业务关系取得，不建立独立快照状态机。

可采用所属运行内的轻量版本展示标识，但不能以显示编号替代稳定快照身份。

源配置删除后，运行页面仍正常显示实际原策略名称及快照，并明确标明源配置已删除。

Portfolio、Trading、Shadow 等页面可按实际运行、持仓和订单关联打开相应快照详情。

各入口复用只读配置展示组件，不建设独立快照管理模块。

### 从固定配置复制为新策略

允许本人从同交易对仍然存在的 REAL 或 Shadow 应用快照复制完整配置，进入普通新策略创建流程。

允许从同交易对现存 Backtest 子运行或结果详情中的固定策略配置复制为新策略。

复制仅使用该固定配置的实际内容，不复制所属运行资金、订单、状态、授权、历史应用关系或经济结果。

新策略必须具有新身份、同交易对内合法唯一名称，并通过当前正常配置合法性检查。

原组件版本不再支持或配置无法合法兼容时，应明确显示原因，允许本人调整后按普通创建流程保存；不得静默替换算法、伪造参数或将非法配置作为可运行策略保存。

不为此新增独立持久草稿、已删除策略恢复、历史版本回滚或快照直接应用机制。

快照及回测固定配置本身始终不可修改。

### 快照生命周期

应用快照随所属运行创建、留存及清理，不建立独立过期时间、垃圾回收、引用计数清理平台或自动归档机制。

快照被新应用替代后，仍按所属运行保留其实际配置及必要历史引用。

即使某份快照没有产生交易，也不新增单独删除入口。

REAL 应用快照按 REAL 周期规则在对应实盘周期可靠结束后，依独立安全清理条件处理，不影响其他交易对、模拟用途及源配置；不保留无必要旧策略供遗留责任继续计算。

当前实盘周期内的应用快照不因源配置删除、暂停、程序重启或策略切换自动清除。

Shadow 应用快照继续随所属模拟周期按现行历史留存合同保存；模拟周期结束本身不自动删除快照。

Backtest 固定配置随对应子运行及结果按现行留存合同保存。

已按获准运行清理规则删除的配置，不再提供查询或复制，不为此额外保存第二份归档配置。

需要继续利用某份历史配置时，本人可以在所属运行清理前复制为新策略。

未来是否允许整体删除已可靠结束的 Shadow 模拟周期及 Backtest 任务，留 P04 专项讨论及 Human 确认；在 P04 另获确认前不新增上述删除权限，维持现行留存。

### Backtest 固定配置边界

Backtest 不使用 REAL、Shadow 的应用快照管理体系。

新建回测任务时固定一个交易对，从本交易对独立策略库选择一份或多份合法已保存策略。任务及数据集的完整独有规则见 [后续模拟责任](../05-PENDING.md#f03)。

一次任务确认可靠固定：

- 准确数据集身份、实际内容及回测区间。
- 公共测试条件、模拟模型及必要程序依据。
- 各子运行独立身份。
- 各自实际选定策略的完整不可变配置。
- 必要组件、算法版本、原来源身份及名称。
- 原任务登记、队列及恢复责任。

配置在任务确认可靠成立时固定，不延迟至排队结束、领取执行资格或真正初始化时才读取源策略。

源策略在任务确认前发生影响预览的变化，须重新核查及确认；任务已经可靠建立后，源配置修改或删除不改变其固定配置。

Backtest 子运行仅使用其实际固定配置，不允许运行中切换策略。

任务公共测试条件可以统一保存一份，由所属子运行准确引用；各子运行实际资金、持仓、订单、计算状态及结果仍然独立。

数据集采用固定 1s 正文文件及数据库管理信息，多次回测共享合法只读输入，不为每个任务复制完整行情文件。

固定配置继续满足历史检查点、可信续跑、取消、异常终止及复现冲突核查需要。

不为每个回测子运行建立 REAL 或 Shadow 应用快照，不建设跨任务共享配置快照或回测配置版本树。

保留原“使用原设置新建回测”能力及独立新任务原则。

原运行的固定策略配置及公共条件是预填与核对依据，不能将当前源策略最新内容冒充原配置。

若原策略仍存在且配置符合原实际条件，可以正常选择。

若原策略已删除或已发生变化，可以从现存固定配置复制为新策略，并在新任务中选择实际需要的配置。

此过程仍遵循普通配置合法性校验及新任务预览确认，不恢复已删除旧策略身份，不重用原子运行资金、订单、检查点或结果。

输入、策略、程序或模拟模型发生变化时如实说明，不宣称精确复现。

不新增原任务内重试、自动复制晋升或专用历史恢复平台。

Backtest 固定配置由 Backtest owner 可靠保存；Strategy 提供本次准确合法配置与普通创建能力，调用方在原任务确认时固定。引用提示、现存快照统计和从回测固定配置复制可经原允许方向公开接口或页面组合，不新增反向后端依赖或全局引用服务。

<a id="api-strategy-application"></a>

### 应用及份额改绑 REST / Java

适用 REAL/SHADOW，路径相对 `/api/strategy/{symbol}/runs/{purpose}/{businessRunId}`。Backtest 固定配置不调用。Portfolio/Shadow 页面直接调用 Strategy HTTP；Portfolio 后端不反向依赖。当前周期初始化/首次 START 的原 owner 保持，不新增第二生命周期。

| Method / 路径 | 请求 | 响应 |
| --- | --- | --- |
| GET /application | 可选 cursor/limit（份额有界） | ApplicationView |
| POST /application/preview | ApplyRequest | ApplicationPreview |
| POST /application/confirm | ApplyRequest+operationId+previewBasis | OperationView+ApplicationResult |
| GET /application/operations/{operationId} | 原 scope/操作 | OperationView |
| GET /api/strategy/{symbol}/snapshots | purpose?,businessRunId?,sourceStrategyId?,sourceName?,cursor?,limit | Page<SnapshotSummary>（按运行分组） |
| GET /snapshots/{snapshotId} | 当前准确 run 路径 | SnapshotDetail |

| DTO | 字段 / 必填及含义 |
| --- | --- |
| ApplyRequest | targetType:SOURCE/CURRENT, strategyId:Id? 与 expectedSourceRevision:Revision?（SOURCE 必填）, selectedShareIds:Id[]（空为不改绑，唯一集合） |
| ApplicationView | scope, symbol,currentSnapshot:SnapshotSummary?,control:ControlView,applicationRevision, shares:Page<ShareApplicationView>, restrictions[] |
| ShareApplicationView | shareId,logicalBuyId,quantity:Decimal?,sellSnapshotId,bindingRevision,baselineEligibility:ELIGIBLE/INELIGIBLE/UNKNOWN,reasons[],tracking/stop 摘要，人工锁如实显示；份额实际依据来自 Portfolio |
| ApplicationPreview | scope,symbol,currentSnapshotId?,target:{type:SOURCE/CURRENT,fixed:FixedConfig,snapshotId?（CURRENT 必填）},createSnapshot:Boolean,confirmable:Boolean,previewBasis?,effects:{rebindShareIds,unchangedShareCount,trackingEffects[],stopEffects[],cancelOrders:false,resumeAutomatically:false},restrictions[] |
| ApplicationResult | previousSnapshotId?,currentSnapshotId,applicationRevision,reboundShareIds,mainControl,resumed:false；无变化原结果 NO_CHANGE |
| SnapshotSummary/Detail | snapshotId,scope,symbol,sourceStrategyId,sourceName,sourceRevision,sourcePresence:PRESENT/DELETED/UNKNOWN,appliedAt,actualUse,compatible,compatibilityReasons；详情加完整 fixedConfig/formatVersion/algorithmVersions，原实际引用及依据 |

CURRENT 仅表示现行实际快照，不提供任意旧快照直接应用。没有当前快照时拒绝 CURRENT。sourcePresence 或引用无法核实时返回明确 UNKNOWN 而非虚假不存在。ShareApplicationView 的 baselineEligibility 是当前份额基础资格，目标相关兼容性与最终资格以对应预览及确认复核为准。previewBasis 为有界、绑定准确会话/作用域、目标真实配置/来源修订、控制/应用修订、所选份额身份、实际订单/经济/费用 basis 与影响摘要的不可伪造依据（可临时引用或等价有证内容）。不是持久草稿、预占或许可；丢失/过期重预览，不增加永久预览表。确认须复核全部实际依赖，不能只校验摘要 hash。

```json
{"targetType":"SOURCE","strategyId":"STR002","expectedSourceRevision":"8","selectedShareIds":["S001"]}
```
```json
{
  "scope": {
    "purpose": "REAL",
    "businessRunId": "RUN001"
  },
  "symbol": "BTCUSDT",
  "currentSnapshotId": "SNAP003",
  "target": {
    "type": "SOURCE",
    "fixed": {
      "sourceStrategyId": "STR002",
      "sourceName": "趋势策略 B",
      "sourceRevision": "8",
      "symbol": "BTCUSDT",
      "config": {
        "formatVersion": "strategy-config-r01",
        "signalGroup": {
          "groupId": "g1",
          "operator": "AND",
          "members": [
            {
              "itemId": "s1",
              "enabled": true,
              "componentId": "S01",
              "algorithmVersion": "s01-r01",
              "position": {
                "kind": "FORMING"
              },
              "params": {
                "short": {
                  "kind": "EMA",
                  "algorithmVersion": "ema-r01",
                  "n": "7",
                  "field": "CLOSE"
                },
                "long": {
                  "kind": "SMA",
                  "algorithmVersion": "sma-r01",
                  "n": "25",
                  "field": "CLOSE"
                }
              }
            }
          ]
        },
        "opportunities": [],
        "takeProfit": {
          "mode": "FIXED",
          "unit": "USDT",
          "target": "10"
        },
        "stopLoss": {
          "enabled": false
        }
      },
      "formatVersion": "strategy-config-r01",
      "algorithmVersions": {
        "S01": "s01-r01",
        "EMA": "ema-r01",
        "SMA": "sma-r01"
      }
    }
  },
  "createSnapshot": true,
  "confirmable": true,
  "previewBasis": "preview-example",
  "effects": {
    "rebindShareIds": [
      "S001"
    ],
    "unchangedShareCount": 2,
    "trackingEffects": [],
    "stopEffects": [],
    "cancelOrders": false,
    "resumeAutomatically": false
  },
  "restrictions": []
}
```

确认请求与成功原回执示例（所有 ID/版本均为示意；实际按准确作用域和已确认修订生成）：

```json
{
  "targetType": "SOURCE",
  "strategyId": "STR002",
  "expectedSourceRevision": "8",
  "selectedShareIds": [
    "S001"
  ],
  "operationId": "OP001",
  "previewBasis": "preview-example"
}
```

```json
{
  "operationId": "OP001",
  "symbol": "BTCUSDT",
  "scope": {
    "purpose": "REAL",
    "businessRunId": "RUN001"
  },
  "target": "APPLICATION_CONFIRM",
  "status": "APPLIED",
  "data": {
    "previousSnapshotId": "SNAP003",
    "currentSnapshotId": "SNAP004",
    "applicationRevision": "4",
    "reboundShareIds": [
      "S001"
    ],
    "mainControl": "PAUSED",
    "resumed": false
  },
  "reasons": [],
  "revision": "4",
  "resultKnown": true
}
```

| 决策条件 | 快照/绑定处理 |
| --- | --- |
| 原键已可靠成立且内容相同 | 返回原回执，不依赖源仍存在 |
| 目标与现行实际应用完全相同且无实际变化 | NO_CHANGE，不造快照；核同源身份及实际固定规则/版本，不以名称相同或 JSON 相同单独推断 |
| 实际新应用，包括不同源同参数、X→Y→X | 创建新不可变快照、更新指针 |
| 仅改绑至现行快照 | 复用现行；不新增快照 |
| 选中任一份额有未清买/卖/占用/费用或必要依据未知 | 整体拒绝，不只切未占用部分 |
| 选中锁中但其余资格可信 | 可改绑，人工锁保留 |
| TRAILING 不兼容 | 按 [H 兼容](#trailing-profit) 处理，预览提示；不能清 H 强行切换；不选该份额不连带其他 |
| 控制/实际影响/目标源修订变化 | PREVIEW_STALE，重新预览 |
| 源删除先成立 | SOURCE_NOT_FOUND，新源应用拒绝 |
| 已可靠固定后源删除 | 原快照及原回执独立 |

```mermaid
sequenceDiagram
    participant U as Vue
    participant S as Strategy
    participant P as Portfolio 公开事实
    participant D as PostgreSQL
    U->>S: preview(target,selected shares)
    S->>P: exact scope/share/economic basis
    P-->>S: immutable facts/revisions
    S-->>U: impacts/previewBasis
    U->>S: confirm(original op + basis)
    Note over S,P: 门外准备，按共同全序取得实际必要资源
    S->>P: 保护边界内复核准确实际依据
    alt 变化/不合格
        S-->>U: 整体拒绝/重预览
    else 全部成立
        S->>D: 同事务快照/指针/绑定/状态/回执
        D-->>S: reliable commit
        S-->>U: 原结果，不恢复运行
    end
```

```java
interface StrategyApplicationApi {
    ApplicationView getCurrent(RunScope scope, PageRequest page);
    ApplicationPreview preview(RunScope scope, ApplyRequest request);
    OperationView confirm(RunScope scope, ConfirmApplication request);
    OperationView readOperation(RunScope scope, OperationId id);
    SnapshotDetail readSnapshot(RunScope scope, SnapshotId id);
}
```

Strategy 经 Portfolio 公开读取精确份额、原逻辑买入、占用、订单/经济待应用影响、费用及 basis 修订，必要 Market 固定证据见 [经济输入](#economics)。Portfolio 不反向调用 Strategy，Strategy 不读 Trading 私表；P03 必须实现这些已确定的输入/当前性合同，物理事实映射仍待展开。

```text
confirm(scope, request):
    check session/scope; inspect original operation under exact protection
    if reliable same result: return it
    if content conflict: reject
    if original unknown: reconcile, no new op
    outside short gate prepare target/selected share compatibility impacts
    acquire necessary resources in SYSTEM order, source exclusion aligned
    in transaction recheck original op + control/round boundary + source/revisions
        recheck all selected shares and actual basis/preview
        if any not eligible or changed: reject all
        if actual new application: insert immutable snapshot, move current pointer
        if exact same application and no rebinding/state change: persist NO_CHANGE receipt only
        if rebind only: use current snapshot
        update only explicitly selected shares; keep buySnapshot and old orders
        handle tracking epoch/compatible H and invalidate affected stop plan/trigger
        advance application/binding revisions and necessary old eligibility fences
        save original operation receipt + necessary key events
    commit; only reliably committed state published
    unknown -> limit affected scope, recover original op; no new snapshot
```

无实际变化时不推进应用、绑定代次或造空快照；原回执按需要可靠保存。已运行先暂停并确认无活动正式轮；合法未启动/无活动边界按原生命周期，不用瞬时 RUN 空闲绕暂停。原买晚到仍按原买入快照、初始卖出快照及份额归并规则。必要新 H/止损变化不能先于可靠事务生效；兼容证明不足不重新造峰值。

| 数据对象 | 本事务 |
| --- | --- |
| [strategy_config](../03-DATABASE.md#table-strategy-config) | 源目标读取/锁核原修订，不能修改源 |
| [strategy_snapshot](../03-DATABASE.md#table-strategy-snapshot) | 实际新应用时插入完整固定值 |
| [strategy_runtime](../03-DATABASE.md#table-strategy-runtime) | 核运行/控制/应用头，更新实际指针与必要代次 |
| [strategy_share_state](../03-DATABASE.md#table-strategy-share-state) | 锁核并更新所选份额绑定及必要追踪/止损状态 |
| [strategy_key_event](../03-DATABASE.md#table-strategy-key-event) | 保存需要的实际应用/兼容变化依据 |
| [strategy_operation](../03-DATABASE.md#table-strategy-operation) | 原键、固定请求及可靠结果 |
| Portfolio 公开依据 | 原事实/修订锁核，不修改经济/订单或新增预占 |

### 前端应用界面

| 区域 | 内容及动作 |
| --- | --- |
| 运行头 | 当前准确 scope/symbol、当前快照、主控制；运行时先走暂停接口 |
| 目标选择 | 当前币种已保存源配置或仅改绑现行；不得选择任意历史快照直接应用 |
| 份额选择 | 默认空；每份量、原卖出快照、可切换/受限及原因；明确勾选，不能将不合格静默剔除 |
| 影响确认 | 新快照或无变化、选中/保留份额、H/止损兼容及可能即时退出提示；无撤单/恢复 |
| 结果 | 可靠成功后重读，保暂停；拒绝重预览，未知仅查原操作 |
| 快照页面 | 有界分组/筛选，原来源已删可见；详情只读，复制进普通创建 |

UI 局部状态 SELECT→PREVIEW→CONFIRM→SUBMITTING→APPLIED/REJECTED/RESULT_UNKNOWN；预览变更回 PREVIEW，未知不新提交；GET/SSE 只重读可靠状态。[控制](#api-strategy-control) · [验收](../04-DEVELOPMENT.md#verify-strategy-application)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="control"></a>

## 4. 运行、暂停、双开关与恢复

| 主控制 | 自动买入开关 | 自动卖出开关 | 效果 |
| --- | --- | --- | --- |
| 运行 | 开 | 开 | 自动买卖 |
| 运行 | 关 | 开 | 仅自动卖出 |
| 运行 | 开 | 关 | 仅自动买入 |
| 运行 | 关 | 关 | 继续正式观察，不产生新自动订单 |
| 暂停 | 任意 | 任意 | 不产生新正式评估或新自动买卖 |

实际许可按准确交易对、purpose、businessRunId、控制及依据修订独立核验。无全局启动/暂停、买卖开关或批量结束；共享客观限制按实际依赖传播，参见 [SYSTEM](../02-SYSTEM.md#lifecycle)。主控制是运行/暂停切换；两个独立方向开关在新运行初始化时默认开启，放在 Portfolio 页面。改变开关不自动解除暂停，不变更策略配置、应用快照或资金。暂停、恢复、切版和普通重启不自动改变开关设置。

取消原 STOP 模式及其专属自动撤单行为；不为替代 STOP 额外建立一键批撤功能。保留人工卖出、单张人工撤单及原自动卖单保护确证失效的独立安全撤核，不把暂停或方向开关当作人工或安全撤核的授权，也不因此绕过客观禁写。已可靠发生的事实、成交、费用、经济应用、账户核对及原订单处理继续。

### H 及正式评估

- 主控制为运行时，关闭任一或两个方向开关仍继续合法正式观察，合格 TRAILING 份额按原正式轮节奏推进激活及 H；关闭卖出只阻止新自动卖出 Candidate，不补发关闭期间错过的订单。关闭买入阻止新自动买入 Candidate；重新开启时按当前行情和全部条件重新判断。
- 主控制暂停时停止新的正式评估和新行情 H 推进，保留原可信激活/H，不补中间峰值。断线及普通重启仍保留可信状态，不补停机判断或 H。
- 原卖出 T-ACCEPT 占用、人工 logicalBuy 锁、输入/经济 basis 缺证等独立 H 冻结与限制规则保留；全部适用冻结原因解除且有证兼容时才继续，必要转换仍按原经济合同，不机械缩放或清零。Portfolio NAV 与经济处理独立，不因方向开关或主暂停停止合法观察。
- 重新开启时当前可信 P 可以抬高 H，也可按原保留 H 与 F/A/D/r 等有效阈值立即满足退出，但必须来自新的合法正式判断，不恢复旧失效候选。结束 REAL 周期时可靠封闭旧 H 推进；详细状态按安全清理条件处理。

### 执行及恢复边界

- 正式轮、T-ACCEPT、REAL Claim 与发送 H 前复核准确运行、控制及依据修订。暂停或关闭对应方向先生效时，旧计算和未接纳候选不能越过新限制，已接纳未越发送 H 的对应原请求也失去新发送资格；仅在封闭迟到路径并有证未交接后清理确定未用责任及预占。
- 已越发送 H 的请求及已经生效的真实订单不能倒推未发送，不自动撤改、不重领 Claim、不换身份重发；已有订单即使控制关闭也可能成交。恢复方向许可不复活失效候选。独立安全撤核依旧执行准确原身份及客观条件核验。
- REAL 与 Shadow 使用相同控制语义，但各自运行状态独立。Shadow 在可靠建立新模拟订单前核控制，已合法建立的旧单按原模拟观察许可继续。取消 STOP 不取消 Shadow 正常结束的本模拟周期全部未结订单收尾或异常终止保护。Backtest 固定运行条件不增加运行中双开关。
- 关闭浏览器或退出登录只影响界面与会话，后端自动交易、回测、模拟及事实处理不因此停止。退出 QSP 后端由部署环境负责，正常退出保留当前周期及原责任，不自动撤单、平仓或结束周期；交易所已有订单仍可能成交。普通重启保持原控制设置，REAL/Shadow 新自动判断仍待本人按各准确运行独立恢复确认；不影响原合法独立人工、旧订单处理及 Backtest 可信续跑。结束 REAL 周期按 [SYSTEM](../02-SYSTEM.md#real-lifecycle) 独立执行。

| 状态边界 | 处理 |
| --- | --- |
| 未接纳 Candidate | 目标事实/控制/应用变更可使其失效，不越旧代次 |
| 已 T-ACCEPT 未越发送 H | 原请求量价/快照/预占固定，仍核当前适用控制、资金、行情等；缺证查原责任 |
| 已越发送 H/已建合法模拟订单 | 不因策略保存、暂停、关闭方向倒推未发生；原订单继续独立合法处理 |
| 已知终态及经济应用 | 按原根、适用修订及原责任处理，不由 Strategy 判定成交或释放 |

自动控制为本模块公开权威；Portfolio 页面直接调用控制能力，不使 Portfolio 后端反向依赖 Strategy。Shadow 编排复用同语义，Backtest 固定条件不新增双开关。普通未知单进程可按原身份自动有界核查，在原授权内且保护通过后按当前时点续评估，不要求逐轮人工审批；全程序重启仍须每个 REAL/Shadow 本人独立恢复。控制成功不清除风险锁存、未知责任、账户隔离或灾后禁写。

<a id="api-strategy-control"></a>

### 控制 REST、状态转换与事务

路径相对 `/api/strategy/{symbol}/runs/{purpose}/{businessRunId}`；REAL/SHADOW 独立。主控制 RUNNING/PAUSED 与运行生命周期、恢复资格、方向开关分别表达，不能以一个枚举覆盖全部事实。

| Method / 路径 | 请求 | 响应 |
| --- | --- | --- |
| GET /control | 准确 scope | ControlView |
| POST /control/pause | operationId,expectedControlGeneration | OperationView+ControlView |
| POST /control/resume-preview | expectedControlGeneration | {scope,symbol,previewBasis?,confirmable,restrictions[],effects} |
| POST /control/resume | operationId,expectedControlGeneration,previewBasis | OperationView+ControlView |
| POST /control/directions | operationId,expectedControlGeneration,buyEnabled,sellEnabled | OperationView+ControlView |
| GET /control/operations/{operationId} | 原操作 | OperationView |

ControlView={scope,symbol,lifecycle,mainControl,buyEnabled,sellEnabled,controlGeneration,applicationRevision,executionEpoch,recoveryRequired,restrictions[],revision}。首次 START 由各运行 owner 调用共同 Strategy 控制能力；恢复只针对本运行，新资格仍核原独立保护，不给前端全局操作。方向命令携两实际值并核当前代次，避免并发覆盖；重复无变化不新授资格。暂停/关卖的止损触发失效与必要旧候选封闭/控制代次、原回执同事务；原真实责任不被删除。

```java
interface StrategyControlApi {
    ControlView read(RunScope scope);
    OperationView pause(PauseCommand command);
    ResumePreview previewResume(RunScope scope, Revision generation);
    OperationView resume(ResumeCommand command);
    OperationView changeDirections(DirectionCommand command);
    ControlBasis readBasis(RunScope scope);
}
```

| 原状态 / 动作 | 结果 |
| --- | --- |
| 运行→暂停 | 封新轮和新自动资格；保持原订单/经济；H 不推进；有效未完止损触发失效 |
| 暂停→运行 | 本人确认及恢复/实际资格通过；保持方向开关；仅新合法轮 |
| 任意→方向修改 | 主控制不变；关卖失效未完触发；原已生效责任保留 |
| 进程重启 | 保实际主控制/开关、可信 H/计划；恢复门未过禁止新自动动作；旧触发/候选不能复活 |
| 结束/灾后禁写/原未知 | 仍按生命周期/独立限制；不能通过 resume 清掉 |

前端 Portfolio/Shadow 页面展示本运行开关、主控制、恢复提示及实际限制；提交中禁同操作重复，失败保最后可信显示；未知查原操作。SSE 使用 [Strategy 事件](#api-strategy-history)，不因通知变更授权。数据：[运行头](../03-DATABASE.md#table-strategy-runtime)、[操作](../03-DATABASE.md#table-strategy-operation)；[验收](../04-DEVELOPMENT.md#verify-strategy-control)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="components"></a>

## 5. 指标与信号的轻量组件化

- 指标、信号、组合引擎、六项机会、独立止盈及正式评估在 Strategy 内分离，保持七业务模块。Market 提供固定、合法、可信行情；Trading 消费正式 Candidate 并独立执行复核，不访问算法内部实现。卖出判断不依赖无关买入指标或信号有效。
- 指标在代码层独立，在用户配置层将指标参数内嵌于信号实例；不设置独立指标管理页面或全局可变指标配置。各信号实例拥有独立 itemId、参数、输入位置及权重等配置，策略复制及不可变快照保存准确完整内容，不共享可变配置对象。
- 按组件集中维护自身算法、参数类型及校验、输入/依赖、输出定义、必要状态及测试；不强制每组件相同文件数。使用普通 Java 接口及轻量内部注册，按稳定组件标识和算法版本查找实现、拒绝冲突及不合法依赖。不引入动态 JAR、用户脚本、独立插件数据库或通用低代码平台。
- 指标接口表达合法输入需求、必要初始化/前态及计算结果和下一状态；允许单值或多个具名值及各值有效性。信号声明行情/指标依赖，按自身参数返回 TRUE/FALSE/UNKNOWN 和必要实际依据。未来可支持必要指标组合依赖及前序输入，但应明确依赖身份、序列、种子和循环检查；不提前开发当前不使用的复杂图调度或状态型信号平台。
- 组件纯计算不自行请求 Binance、访问数据库、启动后台线程、提交状态或发单。Strategy 统一正式评估、持久提交及控制，计算组件不得绕过原信号三态组合、机会及共同保护。

### 计算状态与复用

- 区分组件定义、各运行的连续计算状态、可重建缓存与当前正式轮的临时结果。统一按需解析实际启用信号的依赖，避免无关计算；相同计算条件在同轮复用，保留准确实际依据。组件返回下一状态，由 Strategy 统一核当前性并与正式轮可靠提交；未证提交成功的状态不得污染后轮。
- 连续状态身份需区分准确交易对、purpose、businessRunId、指标及算法版本、实际参数、输入序列与字段、合法历史起点和计算代次；同轮结果还区分评估位置、FORMING/CLOSED_OFFSET(k)、行情内容修订、可知截止及可信前态。相同周期和名称不足以证明可复用；不同运行不共享可变递推、计算、机会或 H 状态。可合法共享的不可变行情内容仍遵循 Market 的用途、覆盖、可知性及质量合同。
- EMA/SMA 现有公式、种子、decimal-r01 及精确比较不变。形成中 EMA 每次从前一可靠完成态重新计算，可靠完成只推进一次；缺历史、缺根和冲突不能借重 seed 或返回零伪装连续。无额外预热、无未来数据、原合法偏移及计算 epoch 规则保持。正式判断所需实际数值、状态、版本和依据可靠保存，不以仅 hash 或可丢缓存代替；不要求把所有临时计算写库。
- REAL、Backtest、Shadow 复用组件算法，但分别遵循自己的时钟、合法输入及运行状态；结束 REAL 周期时封闭其计算，安全清理仅作用于该周期；不影响其他交易对及用途。运行开关不改组件参数或算法版本。

### 版本兼容、前端与数据库

- 每组件稳定身份及实际算法版本进入适用配置/快照、固定运行条件和计算依据。公式、种子、缺数、舍入或结果语义发生实质变化时形成新算法版本；仅界面说明或有证等价性能调整不必新增算法版本。状态存储格式与算法语义版本区分，有证兼容转换或合法重建才可继续，不能用旧状态冒充新算法状态。
- 不静默替换活动快照或旧回测固定算法。不要求永久维护所有版本；已保存的原合法策略因程序升级失去组件支持时如实显示不兼容，允许修正或删除，不视为新的可运行合法配置；新建/编辑仍严格验证，非法提交拒绝。活动快照只限制实际依赖的不可信动作，旧结果保留真实版本；不能保证精确复现时明确说明。
- 后端提供轻量组件参数描述（类型、名称、单位、范围、可选值及说明等），前端复用数字/枚举/开关等基础控件、指标配置、信号实例及信号组；复杂组件按需专用界面。后端是参数和联合合法性验证的权威，不信任任意 JSON 或前端数值舍入。不得为了零前端代码扩展而建设复杂表单平台。
- DATABASE 采用统一策略配置及必要运行状态组织，不为每个指标或信号建立专属表；嵌套参数及信号树可考虑 JSONB，核心身份、约束及必要检索字段清晰结构化。此为已确认的组织原则，候选物理表/字段、状态格式、Java 签名和缓存机制仍按 [开发指南](../04-DEVELOPMENT.md#implementation-plan) 的分工在详细设计及编码前实施方案确定。

### 当前交付及扩展原则

当前仅交付 EMA、SMA、S01、S03、S08，原两层 AND/OR/WEIGHTED 组合、六项机会和固定/浮动止盈不变。六项机会为冷却、K 线间隔、当前桶次数、滚动时间次数、最小价格间隔、附近数量；按运行复用 logicalBuy、firstFill、有效在途、真实 VWAP、必要计数和计算，不建立六套独立事实账本/状态机。价格间隔单位为 USDT/当前基础资产，不自动换算跨币种参数。技术待验见 [验收](#verification)。未来增加使用现有输入、状态及信号语义的组件，原则上增加独立算法、参数/依赖定义、注册、前端描述、测试和文档即可，不改既有算法或 Trading 主流程；如果需要新行情能力或新业务语义，应明确扩展对应合同。RSI/MACD 等不在本次交付范围。

| 能力 | 必须表达的语义 |
| --- | --- |
| 指标定义 | 稳定 componentId/algorithmVersion、参数、字段/位置/合法序列需求、必要前态及初始化；纯计算输出具名值、质量、实际依据与下一状态 |
| 信号定义 | itemId 对应参数、行情与指标依赖、三态及原因；声明实际输出及依赖，不自行取行情或提交 |
| 组合引擎 | 按两层树及启用项实际依赖求三态，复用同轮等价计算，不改用户节点身份 |
| 机会引擎 | 固定原逻辑买入及必要经济事实集合，六项独立规则、合取和原因；不建立第二事实权威 |
| 正式编排 | 固定完整对象与输入、管理状态提交、控制代次、版本核验和 Candidate；组件不得绕开原保护 |

前端由轻量参数描述复用编辑控件，配置中的指标参数嵌入信号实例，无独立指标管理页面。组件版本不兼容如实展示并限制实际依赖，旧历史保实际语义，不静默升级或用当前版本重算旧事实。

<a id="strategy-config-contract"></a>

### 统一配置数据合同与组件注册

StrategyConfig 是源配置、REAL/Shadow 固定快照及 Backtest 固定配置共用的业务结构；外层来源身份、revision、name 等由相应对象持有。下列为设计级可实现结构，不要求运行中动态 schema 平台。Decimal 为无损十进制文本；任意合法正/非负整数使用 IntegerText，不能因物理整数溢出静默截断，超实际资源明确限制。

| DTO / 字段 | 类型、必填及校验 |
| --- | --- |
| StrategyConfig | formatVersion:Revision, signalGroup:SignalGroup, opportunities:OpportunityRule[], takeProfit:ProfitConfig, stopLoss:StopConfig；均必填 |
| SignalGroup | groupId:Id, operator:AND/OR/WEIGHTED, thresholdPercent:Decimal（WEIGHTED必填）, members:(SignalItem/ChildGroup)[] |
| ChildGroup | 上述 group 结构 + enabled:Boolean, weightPercent:Decimal（活动 WEIGHTED 父成员必填）；只能是根的直接子组，不再含组 |
| SignalItem | itemId:Id, enabled:Boolean, weightPercent:Decimal?（活动 WEIGHTED父必填）, componentId:S01/S03/S08, algorithmVersion, position:Position, params（按组件）；节点身份独立 |
| Position | kind:FORMING/CLOSED_OFFSET, k:IntegerText（后者必填，≥0） |
| S01 params | short:MAConfig, long:MAConfig；同信号位置，各自算法/周期/字段 |
| MAConfig | kind:EMA/SMA, algorithmVersion, n:IntegerText≥1, field:OPEN/HIGH/LOW/CLOSE（默认CLOSE） |
| S03 params | 空对象，所选位置及准确相邻前根按算法；无附加阈值 |
| S08 params | thresholdPercent:Decimal，0..100 |
| OpportunityRule | kind:COOLDOWN/BAR_INTERVAL/CURRENT_BUCKET_MAX/ROLLING_MAX/MIN_PRICE_GAP/NEARBY_MAX, enabled:Boolean, params；每类最多一条；未配置或未启用不参加 |
| COOLDOWN / BAR_INTERVAL | durationSeconds:Decimal>0 / bars:IntegerText≥1；时间换算须精确且符合本机业务时间精度，不能隐式取整 |
| CURRENT_BUCKET_MAX / ROLLING_MAX | max:IntegerText≥1 / minutes:Decimal>0 与 max:IntegerText≥1 |
| MIN_PRICE_GAP / NEARBY_MAX | gap:Decimal>0 / radius:Decimal≥0 与 max:IntegerText≥1；单位USDT/当前基础资产 |
| ProfitConfig(FIXED) | mode:FIXED, unit:USDT/PERCENT, target:Decimal>0；无 F/H |
| ProfitConfig(TRAILING) | mode:TRAILING, unit:USDT/PERCENT, activation:Decimal, floor:Decimal (0<F<A), drawdown:{kind:AMOUNT/RATE,value:Decimal}；AMOUNT为USDT正值按C/B，RATE 为输入百分比 0<value<100 |
| StopConfig | enabled:Boolean（新建默认false），开启时 unit:USDT/PERCENT, loss:Decimal>0（PERCENT<100）；关闭时不参与计算，不生成计划 |

百分比传输为人类百分数（1 表示1%，不是已规范化0.01），服务端明确规范化一次，固定配置及算法依据标明原单位和实际规范化值，不往返重复除100。权重和 S08 thresholdPercent 直接用0..100口径；精确比较见 [算法](#algorithms)。实际存储可以保存已规范化值及原单位，读取契约保持一致。未启用项不参与计算，结构/版本仍按原合法性合同校验；旧版不兼容不能静默迁移。新配置禁止未知业务字段或互斥参数混用；后端对整棵树、节点身份、组件注册及联合约束作权威校验。

ComponentDescriptor={componentId,algorithmVersion,kind:INDICATOR/SIGNAL,displayName,parameters:[{fieldPath,type,unit?,required,defaultValue?,bounds?,options?,description}],requiredInputCapabilities,compatible}。只提供现有组件的轻量描述；前端通用控件与必要专用表单结合，不建立低代码平台。策略编辑页面按信号树、六项机会、卖出设置分组；组件参数在信号实例内，实时本地提示不能代替服务端校验。

```java
interface IndicatorAlgorithm {
    ComponentDescriptor descriptor();
    ValidationView validate(IndicatorParams params);
    InputRequirement requirements(IndicatorParams params, Position position);
    IndicatorResult evaluate(IndicatorInput immutableInput, IndicatorState prior);
}
interface SignalAlgorithm {
    ComponentDescriptor descriptor();
    ValidationView validate(SignalParams params);
    InputRequirement requirements(SignalParams params, Position position);
    SignalResult evaluate(SignalInput immutableInput);
}
interface OpportunityRuleAlgorithm {
    OpportunityResult evaluate(OpportunityInput immutableInput);
}
```

| 类型 | 关键内容 |
| --- | --- |
| InputRequirement | granularity/field/position、合法连续范围、样本/种子/前态需求；不得自主扩大 allowedFrom |
| IndicatorInput | scope,symbol,componentVersion,params,position,实际固定 Market 值、cutoff、calculationEpoch、原可信前态身份 |
| IndicatorResult | values:具名精确值及各自 availability、actualBasis、nextCompletedState?；形成值不提交完成前态 |
| SignalInput/Result | 实际固定值、具名指标、params/position / triState:TRUE/FALSE/UNKNOWN, reason?,actualBasis |
| OpportunityInput/Result | 实际固定逻辑买入、原候选映射/报价/时钟及规则参数 / triState、actualBasis及原因 |

组件注册按 componentId+algorithmVersion 唯一；重复或未支持依赖拒绝。不作组件自身 IO/线程/持久化，组件下一状态只能由正式轮统一可靠提交。

[计算状态](../03-DATABASE.md#table-strategy-calc-state) · [配置验收](../04-DEVELOPMENT.md#verify-strategy-library) · [算法验收](../04-DEVELOPMENT.md#verify-strategy-signals)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="algorithms"></a>

## 6. 正式行情位置、EMA/SMA 与三项信号

正式输入固定 scope、purpose、业务运行 ID、evaluationAt、knownThrough、实时 acceptedSeq/进程代次、行情快照、所用策略快照、事实/经济/状态修订。一个 immutable snapshot 不能只是稍后读最新缓存的句柄；同轮同信号分子分母必须取同根同版本。行情时间与可知性唯一遵循 [Market](MARKET.md#fixed-input)；时间沿 UTC Unix 微秒无损表达、根为半开区间，15m 桶 900 秒，业务日期 Asia/Shanghai。FORMING 只用实际可知合法前缀；CLOSED 需要独立完成证据，不能把末条 REST 或本机过界当完成。合法连续零成交位置不等于缺根，但承接价不冒充新成交执行价。

输入位置为 FORMING 或 CLOSED_OFFSET(k)，k 为任意合法非负整数，0 为最近应完成根，按时间网格找根。缺历史、缺根、字段/质量不可信时 UNKNOWN；不缩 k、不跳缺口、不借更早缓存额外预热。只计算启用信号实际所需依赖；无关买入输入不足不连带阻断可信旧仓退出。Backtest 从选定正式起点累积，起点落在15m桶内部时不得借起点前秒补完整前缀；Shadow 不为指标额外预热。

### 指标公式及状态

| 指标 | 精确公式 | 初始化 |
| --- | --- | --- |
| SMA | sum(x[t−N+1..t])/N | N个连续合法所选价格 |
| EMA | α=2/(N+1)；EMA_t=αx_t+(1−α)EMA_(t−1) | 首N个连续合法位置的精确均值 |

两条均线独立 N≥1、字段 OPEN/HIGH/LOW/CLOSE（默认 CLOSE），S01 的 EMA/SMA 四种组合均可。合法任意 N/k，资源不足明确受限，不改参数。样本不足 INSUFFICIENT_RANGE，内部缺根 GAP。

| 输入/状态 | 处理 |
| --- | --- |
| 完成根、尚不足N样本 | 保存必要合法种子状态；结果 INSUFFICIENT_RANGE |
| 完成根、首次满N | 生成种子，完成位置仅推进一次 |
| 合格连续新完成根 | 从前一可信完成态计算，候选下一状态在正式轮可靠提交 |
| 同一已完成根同值重复 | 不推进；若异值冲突则受限 |
| FORMING | 从前一可靠完成态重算；N−1完成根+形成值可得临时种子，但不污染完成态 |
| GAP、非法字段、不兼容版本或前态 | UNKNOWN，不跳样、不借零/当前值重 seed |
| 原合法起点/计算代次改变 | 明确 calculationEpoch，按原证据合法重建；不假设不同种子一致 |

普通可重建缓存与正式实际前态/种子/结果、H/计数/basis 分开，后者按可靠状态合同保存。

派生指标继承 decimal-r01：原始十进制不经 double，34 位有效数字 HALF_EVEN；有限加减乘精确，SMA/种子精确和后一次除法；EMA α 先按该精度固定，两乘积与和精确后最终一次舍入。显示舍入不参与比较。Portfolio ExactRatio 经济值经有证投影给 Strategy；两种精度不能混成统一舍入账本。溢出/非法数为 CALCULATION_ERROR，不返回 0。

| 信号 | TRUE 条件 | 必要 UNKNOWN 边界 |
|---|---|---|
| S01 | 同位置两条合法均线 short>long；相等 FALSE | 任一均线不足/无效即 UNKNOWN；不是金叉、斜率、连续上涨 |
| S03 | 所选根形成 current price 或完成 close > 时间相邻前一完成根 close | 前根必须 selected.open−900秒；缺它不能用更早一条替代，也不用本根 open/15秒前价 |
| S08 | 同根同版本 takerBuyQuote×100 ≥ quoteVolume×thresholdPercent，0≤阈值≤100 | 分母0、缺字段或质量不足 UNKNOWN；是主动买入成交额比，不是基础资产量或笔数；细秒先合量额不平均比例 |

信号为当前状态，不需要颜色/绿红事件或专用前次事件状态。持续 TRUE 可在后续机会和保护通过时再买，不要求先 FALSE 再 TRUE。不扩入 RSI/MACD、九类暂缓指标、十四项参考信号、颜色事件、NOT/反向信号或自定义脚本。

### 正式计算伪代码

```text
position = FORMING ? current bucket : expectedClosedBucket(evaluationAt)-k*15m
require exact position within allowedFrom and knownThrough
# missing/invalid position -> UNKNOWN; never move k backward
indicator(params, position, prior):
    use only exact consecutive legal sequence for that position
    if insufficient or gap: return corresponding UNKNOWN
    if SMA: v = round34(exact sum / N)
    if EMA and no seeded predecessor:
        v = round34(exact first N sum / N)
    if EMA and seeded:
        alpha = round34(2/(N+1))
        v = round34(exact(alpha*x + (1-alpha)*prior.ema))
    if FORMING: return value, no completed state change
    if CLOSED and proven new successor: return value + next completed state
    if duplicate completed: return existing exact-position result, no advance
    # CLOSED_OFFSET(k) reads/reconstructs actual valid value at requested position,
    # not the latest EMA state; never rewind or contaminate current completed head
signal:
    S01 = compare(short.value,long.value) > 0 if both valid else UNKNOWN
    S03 = selected legal price > close(exact preceding complete root) else UNKNOWN
    S08 = takerBuyQuote*100 >= quoteVolume*thresholdPercent
          if both same-version valid and denominator>0 else UNKNOWN
```

round34 为 decimal-r01 34有效数字 HALF_EVEN；α先一次投影，有限乘加精确后一次舍入，不逐乘中途投影。实际完成序列的递推/重建必须保原前态、连续范围、版本及合法起点，不能以本轮所需偏移改写当前完成状态。代表性输入/预期集中见 [算法验收](../04-DEVELOPMENT.md#verify-strategy-signals)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="signal-groups"></a>

## 7. 两层买入信号组合

根条件组算第一层、子条件组算第二层，不允许第三层条件组；叶信号不计层数。AND/OR/WEIGHTED 均可作为合法组；固定 SignalGroup/机会/共同保护分层不计这两层。允许同组件多个独立 itemId、参数、偏移、权重实例，相同计算可复用而配置节点不得共享可变对象。例如 `(S01 AND S03) OR (S08 AND S01_2) OR (S03 AND S01_3)` 合法，子组并列数不因“两层”被误限成两个。

| 组逻辑 | TRUE | FALSE | UNKNOWN |
| --- | --- | --- | --- |
| AND | 全TRUE | 任FALSE | 其他 |
| OR | 任TRUE | 全FALSE | 其他 |
| WEIGHTED | L≥T | U<T | 其他（含U=T且L<T） |

L=TRUE活动权重和，U=L+UNKNOWN活动权重和。子组先得三态再贡献父权重；未知不重新归一化，权重不是胜率或资金比例。必选使用明确AND作用域，不另建状态机；重复实例可提示不自动合并/改权重；空活动组不合法。



信号组合法性在保存时完整验证：每个活动组非空，活动 WEIGHTED 成员权重合计 100%、每项 >0、阈值 (0,100]；根及一层子组可分别选择三种逻辑。停用项不参加活动组合；不自动调整权重或把 UNKNOWN 当 FALSE。配置比较及固定快照保存独立 itemId、结构、参数、启用与权重。只计算实际启用依赖。

```text
evaluateGroup(group):
    states = evaluate all enabled members (child groups recursively)
    AND: FALSE if any FALSE else TRUE if all TRUE else UNKNOWN
    OR: TRUE if any TRUE else FALSE if all FALSE else UNKNOWN
    WEIGHTED: L=sum(weight for TRUE); U=L+sum(weight for UNKNOWN)
        if L>=threshold: TRUE
        else if U<threshold: FALSE
        else UNKNOWN
```

计算可短路结论，但正式 Candidate 轮须保留实际启用项的必要完整判断依据，不能省略应评估对象或伪造未计算值。组合合法性以保存校验为准，不在运行中修复配置。[验收](../04-DEVELOPMENT.md#verify-strategy-signals)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="opportunities"></a>

## 8. 六项买入机会及原事实复用

六项机会每类最多一次、平铺独立启用，所有启用项 AND。全部关闭仅不加机会门槛，任何资金、订单、账户、容量、保存与执行保护仍有效。最终买入关系为 `SignalGroup AND enabledOpportunityRules AND CommonProtection`；每正式轮最多一个新逻辑买入 Candidate。

定义 now=本轮 evaluationAt；firstFillAt 为原逻辑买入首次实际成交的业务时刻，REAL 使用原成交业务时间，模拟使用 共同模拟合同定义的原 businessAt，均不是 ACK/恢复时间；pending 为其他有效未首成交逻辑买入。历史按 logicalBuyId 去重，不按 fill 数；后续 partial 不重启冷却/不重复计数。拟买参考 REAL 为当前合法 best ask，模拟为已知合法提交代理，不能预读未来目标秒 close。

| 规则/参数 | TRUE 条件 |
|---|---|
| 冷却 duration>0 | 无其他 pending，且无历史首成交或 now−最近 firstFillAt≥duration；有 pending 为 FALSE/WAIT_FIRST_FILL |
| K线间隔 bars≥1整数 | 无历史首成交或 bucket(now)−bucket(last firstFillAt)≥bars；12:14:59→12:15:00可差一桶，只过1秒也合法 |
| 当前桶次数 max≥1整数 | 当前桶首成交 logicalBuy 集合 ∪ 有效未首成交占位 ∪ 本笔身份 的去重基数≤max |
| 滚动 N分钟，N>0、max≥1 | 首成交发生在(now−N分钟,now]的逻辑买入 ∪ 有效未首成交占位 ∪ 本笔 的去重基数≤max；左开右闭，不整点归零 |
| 最小价格间隔 U>0 USDT/当前基础资产 | 对全部相关参考 abs(p−reference)≥U；仍持仓逻辑买入真实 VWAP 与有效未成交部分报价分别检查 |
| 附近数量 radius≥0、max≥1 | 任参考 abs(p−reference)≤radius则此 logicalBuy 属附近；附近有持仓/有效在途逻辑买入∪本笔 的去重数≤max |

真实 VWAP=Σ(price×qty)/Σqty，不是扣费成本均价；部分卖出不改原买入 VWAP，后续买入 fill 可更新。部分成交同时有 VWAP 和未成交报价，最小间隔两者都需过；附近逻辑买入只算一。当前数量已空但原买单在途仍有保护责任。缺必要时间、参考、覆盖/数量为 UNKNOWN。

初检与 Trading 复核用 candidateId→logicalBuyId 的可信映射，本笔始终计一次，不计0也不计2；冷却不把本笔当其他 pending，价差不自撞本笔价格。用户不能伪造相同 ID 绕过保护。冷却关闭时不新增隐藏“所有未完买单禁止买入”；冷却开启则其 pending 限制是全部启用机会的必要条件。四项 Portfolio 日/浮亏限制删除不删上述任何机会规则或真实统计。

机会规则为纯判断，Portfolio 公开提供准确 scope/symbol 的原 logicalBuy、首次成交、未清在途和报价、实际 VWAP、数量、原事实修订/覆盖及必要限制；Trading 复核本候选到原逻辑买入映射及自身执行事实，不由 Strategy 读取 Trading 私表。必要历史/计数可按原事实可靠查询或保必要派生状态，均须可追溯且防重复，不能按普通判断日志重算。无其他币种、其他用途或新旧周期混入。原始业务时间缺证不由接收时点补造；同轮候选未接纳不实际占位，后续复核本笔计一次。

### 机会事实与计算合同

Portfolio 提供 OpportunityFacts={scope,symbol,factRevision,coverage,firstFills:[{logicalBuyId,firstFillAt}],activeRefs:[{logicalBuyId,remainingQty?,actualBuyVwap?,pendingQuote?,hasEffectivePending,firstFillAt?}],pendingLogicalBuyIds（有效未首成交）,affectedReasons[]}。历史按实际启用规则所需区间或必要可靠聚合/最近时点提供，不全量扫描；报价与 VWAP 保无损及可信性，不用成本均价。必要的首次成交/在途不明为 UNKNOWN，不以空集合代替；派生计数必须能证明准确集合及本笔去重。Trading 提供自身准确 Candidate→logicalBuy 映射后调用同语义复核，Strategy 不反向读取 Trading。

```text
opportunities(facts, cfg, ownKey, now, proposedPrice):
    verify scope/symbol/coverage and legal now/price for dependent rules
    others = effective pending with no first fill excluding ownKey
    first = deduplicate firstFills by logicalBuyId
    refs = active logical buys with remaining holdings OR effective pending
           excluding ownKey; each keep proven VWAP and pendingQuote separately
    for each enabled rule:
        cooldown: others empty AND (no first OR now-lastFirst>=duration)
        bar interval: no first OR bucket(now)-bucket(lastFirst)>=bars
        bucket max: count(first in current bucket UNION others UNION ownKey)<=max
        rolling max: count(first in (now-N,now] UNION others UNION ownKey)<=max
        gap: every applicable ref price has abs(p-ref)>=U
        nearby: count(distinct ids with any abs(p-ref)<=radius UNION ownKey)<=max
        missing necessary evidence -> UNKNOWN for dependent rule
    return AND of enabled results (empty TRUE), individual actual bases
```

ownKey 在尚未接纳时为本候选逻辑身份，复核时与实际 logicalBuy 映射等价；不因预占重复计数或自撞；partial 不重算首次。BUY 的资金、容量、执行保护独立合取。数据归 [Portfolio 原事实](../03-DATABASE.md#portfolio-data)，不建 Strategy 机会专表。[六机会验收](../04-DEVELOPMENT.md#verify-strategy-opportunity)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="economics"></a>

## 9. 完整经济输入及精确保护

Portfolio 通过公开经济接口给出完整合格 share 的净剩余 Q、完整剩余 economicCost C、原 logicalBuy 冻结预算 B、准确原买入来源真实成交均价 W（止损）、全部合法可卖 q、适用 tick/step/filters、必要收费情景/有限上界、精确预计 ExitQuote 与 basis、经济/控制/事实修订及受限原因。Strategy 消费该有证输出，不从余额重算成本、费用、P 或容量；Trading 最终按同一 basis 及当前来源/规则精确复核。P03 是经济公式与价格反算、实际执行的详细 owner，不因 P02 编制改变经济合同。

| 符号 | 语义 |
| --- | --- |
| B | 原冻结 USDT 名义预算，部分成交、切版、后续新预算不改 |
| C | 完整剩余经济成本，含已证 BNB 买费原时点历史价值；基础资产买费已反映净数量，不重复计值 |
| Q/q | 完整实际剩余数量 / 按适用 step 向下取得的全部合法可卖数量，尾量及成本仍保留 |
| W | 当前 share 对应真实买入来源的成交量加权均价，不含手续费，不是 logicalBuy 全部后续成交均价 |
| P | 全量合法退出预计净回款覆盖完整 C 后的 USDT 净利润保护值 |
| H | 同 trackingEpoch/兼容 basis 的可信正式观察 USDT 峰值，不是收益率或价格峰值 |

完整经济接口须满足 P_s(p)=q×p−u_s(p)−V_s(p)−C，P(p)=min_s P_s(p)，其中 u 为预计 USDT 卖费，V 为预计 BNB 卖费有证当前价值；收益率 P/C 仅在 C>0 可信时。全部合法可达收费情景（包括混合收费、费用量化和有证有限上界）均须覆盖，不相加互斥路径、不择有利情景。普通买费扣基础资产、卖费扣 USDT，或实际公共 BNB；BNB 不足不是单独禁止条件，但可信普通路径及所有适用保护须成立。模型外真实费用照存并保护，不伪造零费、改 B 或缩量。模拟仅用本运行固定模型的基础资产/USDT 费用，不使用真实或虚拟 BNB。

全部合法可卖 q 必须形成一张合法全量订单；q=0 或 filters/占用等不允许时受限，不为自动退出任意选择部分数量、拆单或先缩 C/目标。P 使用完整剩余 C，不能将尾量成本视为已实现损失；实际 partial 只按真实减少量精确结转双成本。cashCost 解释现金本金/现金盈利，不是 P。公共 BNB 原币扣量仅一次、历史等值仅完整经济、不虚扣 USDT、不直接进入独立运行 NAV。费用/历史价缺证只限依赖，已证分量继续。

金额配置 T/A/F/D 按 C/B 换算，收益率 T/A/F 规范化后乘 C，r 直接作用于 USDT H；止损 L 按同一金额/比例原则。原 B>0（金额换算）、C>0 与必要精确依据须可靠；缺证或非法不除零、不填0。百分比仅规范化一次。精确经济派生用 ExactRatio，Strategy 使用 [DATABASE](../03-DATABASE.md#data-semantics) 的 decimal-r01 适用投影（34 位 HALF_EVEN），保原 exact 值、basis、实际投影、参数单位与版本；Trading 最终精确复核，显示舍入不参与判断。

代表性共同接口预期（NOT_EXECUTED）：净 Q=0.00999、C=1000、p=101000、卖费率0.001，P=7.98101（不是毛量得8.99）；C=1003/B=1000、G=1010、预计BNB费值3，P=4 而不是现金盈余10，T=10USDT 的有效值10.03；情景 P6/4 且合法混合上界完整时统一 P4；Q=0.010009、step0.00001、C=1003、p=101400，P=9.986 不过10.03，p=101500 得10.985 通过，尾量0.000009及相应成本保留。真实成交经济和精确价格反算的唯一主定义留 Portfolio/Trading P03 展开，不能用该预计值冒充实际成交或净收益。

<a id="java-strategy-economic-input"></a>

### 对 P03 的公开接口输入合同

以下为 Strategy 需要的最小业务类型与交互，不提前指定 Portfolio/Trading 内部实现或真实来源已证。Portfolio 拥有经济推导和精确求解，Strategy 仅用有证结果判断；Trading 仍有独立最终保护。

```java
interface PortfolioDecisionInput {
    RoundEconomicBasis readRoundBasis(RunScope scope, DecisionDemand demand);
    ShareApplicationBasis readApplicationBasis(RunScope scope, Set<ShareId> shares);
    ExitQuote quoteExit(ShareEconomicBasis basis, PriceEvidence reference);
    ProtectionPrice solvePrice(ShareEconomicBasis basis, ProtectionTarget target);
    BasisCheck verifyCurrent(DecisionDependency dependency);
}
```

以上为 P03 owner 的候选公开能力名（不是 Strategy 中导入 Portfolio 私有类型的反向接口）。输入/输出：

| DTO | 必须包含 |
| --- | --- |
| RoundEconomicBasis | scope,symbol,actualExpectedShares,roundInitialCapital/availableBudget,capacity,account/asset applicability,opportunityFacts,actualFact/economic/impact revisions,affectedPaths；独立可信子范围 |
| ShareApplicationBasis | 准确 selectedShareIds、logicalBuyId、实际剩余及份额修订、未清买/卖/费用/占用/归属及人工锁、原事实/经济/影响头、资格原因；不提供虚构可切换 |
| ShareEconomicBasis | shareId,logicalBuyId,B,C,Q,q,W,step,tick,filterRevision,feeScenarios/actual bounds,actual allocations,source/economic/basisRevision,remainingLiability,applicableRestrictions |
| ExitQuote | actualPrice,exactP/ratio,applicable scenario values,decimal-r01 projection,quantity q,basisRef,price/fee revisions,availability；预计非实际净收益 |
| ProtectionTarget | kind:PROFIT_FLOOR/STOP_PLAN, exact threshold (T_eff/F_eff or −L), basisRef；STOP_PLAN 另核0<S<W及静态filters，不按minNotional抬S |
| ProtectionPrice | lowestProvenTickPrice?,all applicable scenarios proof,actual q,rule/price/fee/basis revisions,availability/reasons；无法证明不返回猜值 |
| BasisCheck | 当前修订、适用性、限制、实际 dependency；只有有证等价才允许重用 |

调用时序：先按真实需求固定经济事实、Market 价格→门外纯计算/求解→正式提交按原资源保护复核准确 basis 与影响头→Trading T-ACCEPT/发送 H 最终核原资格。自动接管可观察本份额完整经济（含自身原占用），不重新预占；实际执行准入由 Trading 独立核原订单责任。Portfolio/Trading 在 P03 对条件必填、原根、费用、求解、实际 source/fact 映射展开；不能把未证的公开 basis 当实现已通过。P04 模拟只用各自固定条件，不访问 Account/真实费用。

[完整经济验收](../04-DEVELOPMENT.md#verify-strategy-profit) · [P03 数据责任](../04-DEVELOPMENT.md#p03-data-detail)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="fixed-profit"></a>

## 10. FIXED 单目标固定止盈

固定止盈 FIXED 仅保留一个业务参数：目标净盈利 T。

本人选择以下一种配置单位：

- USDT 金额。
- 净收益率百分比。

T 必须为合法有效正数，不允许零、负数或非法数值，不新增任意净收益率上限。

取消 FIXED 独立最低净盈利 F 的输入、保存要求、默认值、参数校验及对应配置分支。

取消原 FIXED 的 T≥F>0 及 T/F 同单位约束，改为 T>0。

不设置隐藏 F，不通过默认比例、系统常量或其他隐式参数保留第二个固定止盈保护门槛。

固定止盈不新增激活状态、峰值 H、目标锁存或独立追踪阶段。

### 目标换算

T 进入正式判断前，必须按当前完整经济基准换算为有效 USDT 金额。

USDT 金额配置：

`T_eff = T_usdt × C / B`

净收益率配置：

`T_eff = T_rate × C`

百分数只规范化一次，例如 1% 转换为 0.01。

原 B 不随买入部分成交、卖出部分成交、费用、后续买入预算调整或卖出快照切换而改变。

保留原 ExactRatio、decimal-r01 及有证精度投影规则。

必要成本、费用、数量、换算输入或经济依据未知、无效或冲突时，显示准确 UNKNOWN／受限原因，不填造零值、不进行非法除法、不凭不完整门槛生成自动退出建议。

独立可信的其他业务处理继续。

### 正式判断

固定止盈收益条件统一为：

`P ≥ T_eff`

等于目标时属于满足止盈收益条件。

P 低于 T_eff 时，不产生新的固定止盈 Candidate。

不锁存历史正式轮曾经达到目标的事实，不根据过去最高价、最高利润或错过的正式观察补发止盈。

收益条件满足不等于完整自动卖出资格成立。仍须核准确份额、卖出快照、合法行情、控制权限、当前经济依据及其他共同保护。

沿原统一正式评估节奏执行，不新增独立高频止盈判断线程。

暂停、自动卖出关闭、人工锁、恢复限制及原未结订单保护继续有效。

### 卖出价格保护

FIXED 的 T_eff 同时作为新自动止盈订单的预计净盈利价格保护门槛。

Trading 使用原完整经济成本 C、全部合法可卖数量 q、实际适用费用情景及 Strategy 提供的目标依据，取得满足以下条件的合法最低保护价格：

`P(p) ≥ T_eff`

沿原 LIMIT GTC 自动止盈定价方式：

- 根据完整经济基准求有证最低保护价。
- 与有效当前 bid 取较高者，按适用 tick 向上对齐。
- 最终准确复核全部适用费用情景、价格及数量精度、实际支付能力、交易规则和其他共同保护。

若费用量化或精度规则导致简单反算不能充分证明保护成立，必须使用可证的合法价格求解及最终精确复核。

不以显示舍入、近似浮点数、单一有利收费情景或未经证明的价格单调性替代最终保护。

不能形成满足目标及交易规则的合法全量订单时，限制相应自动退出并显示原因。

不得为了促成成交而降低 T_eff、缩减退出量、拆单、选择更低成本或忽略预计费用。

不新增固定止盈提前挂单功能，不在尚未达到收益条件时预先建立自动卖单。

固定止盈价格在当前合法 Candidate 及原订单建立流程中确定，不在买入时预先固定一份未来止盈价格计划。

独立止损采用预定价格 S，不套上述止盈定价方式。

### 订单接纳、发送及原责任

固定止盈 Candidate 继续遵循原有效期、正式轮、控制、应用快照、经济依据及当前性要求。

Trading 在原接纳、Claim、真实发送 H 或可靠模拟建单边界按原合同复核准确资格及价格保护。

原请求量价可靠固定后，不在后续复核中擅自修改价格或数量。

若当前必要条件变化导致原请求不再具备发送资格，沿原请求终结、待核及可靠释放机制处理。

不以降低盈利目标、偷偷改价、重领 Claim、换身份发送或恢复过期 Candidate 解决。

已越不可撤回发送边界的请求及已经生效的订单，继续固定原卖出配置、目标参数、原量价及实际保护依据。

后续源策略编辑、删除、切换或目标提高，不改写原请求及历史订单，不因此自动撤单、改单或重挂。

### 部分成交与经济更正

固定止盈继续使用合格 share 的全部合法可卖范围，不增加任意比例自动部分卖出功能。

实际部分成交按原 Fill、费用及双成本经济合同处理。

原卖单未可靠结束时：

- 保留原订单及其未成交责任。
- 不逐笔 Fill 重新设定原订单价格。
- 不把原整份成本及盈利目标机械套用至未成交余量。
- 不自动补卖或建立重叠卖出责任。

原卖单可靠结束、剩余份额经济依据核清后，如仍具备合法退出条件，则按剩余完整 C、Q、原 B 及适用卖出配置重新换算 T_eff，并在新的合法正式轮中判断。

原成本、数量、真实费用或经济依据发生可靠更正时，仍按照 Trading 原经济保护失效合同处理。

对于单目标 T 规则下建立的固定止盈订单，原授权盈利保护采用 T 的实际语义及有证对应关系。

核对原限价下准确未成交责任是否仍满足原保护时，保留已实现部分、剩余成本、实际尾量及必要费用的区别。

只有依据充分且确证原保护失效时，才允许沿原独立安全撤核授权处理准确原订单。

普通市场价格波动、目标配置变化或缺少必要证据，不自动等同于原保护已确证失效。

安全撤核不新增自动重挂、追价、补偿卖出或原请求重试。

固定止盈配置页面仅展示单位与目标 T，说明达到目标后才考虑新自动退出，目标也是预计净盈利价格保护，不保证成交或最终实际收益。持仓/订单详情展示原目标及有效金额、当前预计 P、实际限价、受限原因和真实执行阶段，实际收益仍由原经济 owner 提供。保存/复制/比较/固定配置均保实际版本；若历史存在旧双参数语义保留其原配置及订单授权，不静默批量改写。旧版本不兼容沿普通创建/编辑验证。

### 固定止盈算法与输出

```text
fixed(config, shareBasis, exitQuote, controls):
    require actual legal share/sell snapshot, C>0, B>0 if USDT
    T_eff = exact(T_usdt*C/B) or exact(T_rate*C)
    if necessary input missing: UNKNOWN(reason)
    if P < T_eff: HOLD   # compare actual precise basis, not display
    if sell not permitted or independent restrictions: SKIP(reason)
    return FIXED exit advice with T_eff, actual q/basis/observation
```

Trading 按 [价格保护](#fixed-profit) 以此门槛求最低保护价并取有效bid较高者向上对齐；再次精确核全情景。没有固定止盈状态表；配置及关键轮记录实际 T/T_eff、P、basis 与原 Candidate。REST 的 FIXED 参数和份额视图统一见 [配置](#strategy-config-contract)、[历史/状态](#api-strategy-history)，无独立自动触发 HTTP 接口。[验收](../04-DEVELOPMENT.md#verify-strategy-profit)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="trailing-profit"></a>

## 11. TRAILING 浮动止盈、追踪与兼容转换

TRAILING 原配置、数学语义及状态机制完整保留。

| 参数 | 保留规则 |
| --- | --- |
| A | 激活净盈利，支持 USDT 或净收益率 |
| F | 最低净盈利，与 A 同单位 |
| D | 金额回吐，D>0 |
| r | 峰值回吐比例，0<r<1 |
| H | 可信 USDT 预计净利润峰值 |

A 与 F 保持 0<F<A；D 与 r 二选一。

原有效金额换算保持：

- 金额 A、F、D 按 C/B 换算。
- 净收益率 A、F 按 C 换算。
- r 直接作用于 USDT 峰值 H，不再乘 C/B。

原正式轮激活、推进及回吐判断保持：

`P ≥ A_eff` 时合法激活，并令 H=P。

已激活后，仅按合法正式观察提高可信 H。

金额回吐：

`line = max(H − D_eff, F_eff)`

比例回吐：

`line = max(H × (1−r), F_eff)`

原退出条件：

`已激活 AND F_eff ≤ P ≤ line`

实际执行保护以同 basis 下的适用 F_eff 为最低净盈利门槛；Trading 对完整合法可卖 q 求有证最低保护价，与有效 bid（模拟为合法已知参考）取较高者向上对齐 tick 并最终逐情景精确复核。不能满足则受限，不改原请求、缩量或降低门槛。H 的冻结、恢复及转换见下文。

不新增 H 强制重置、机械同比换算、停机峰值补算或从当前利润重新追踪入口。

必要 H 状态、原激活事实、当前峰值、关键判断及必要转换证据按本节留存。

H 转换进一步轻量化留 P03 专项讨论。

```text
trailing(config, shareBasis, previous, currentQuote, controls):
    verify legal formal observation and actual complete share basis
    if not RUN or recovery restricted: return SKIP, preserve previous
    if frozen or H/basis incompatible: return restricted, preserve previous evidence
    if necessary P/threshold evidence unknown: return UNKNOWN, preserve previous
    derive A_eff, F_eff and D_eff or r on actual basis
    if not activated and P >= A_eff: activated=true; H=P
    else if activated and P > H: H=P
    if not activated: return HOLD with required state changes
    line = max(H - D_eff, F_eff) or max(H*(1-r), F_eff)
    if F_eff <= P <= line and autoSell and protection permits:
        return TRAILING advice(q,F_eff,actualBasis), required H state
    return HOLD or SKIP with required H state
    # no separate high-frequency observer; next state commits with formal round
```

仅卖出方向关闭不等于 H 冻结：RUN 且合法观察可推进可信 H，但不生成自动卖出候选。冻结/不兼容仅阻断依赖该 H 的自动退出；独立止损等仍按自身条件。

### 追踪阶段、切换及冻结

H始终保存为USDT净利润峰值，原配置使用收益率不把H改存百分比。H只随统一正式评估节奏更新，默认15秒可配置；无第二高频线程。它只代表正式轮实际观察到的最高预计净利润，不是整根 high、两轮间或停机最高价。保留最小可信当前状态：share、trackingEpoch、激活、H、economicBasisRevision/语义、最近可靠观察和中断说明；保留必要激活、当前峰值及其实际依据、冻结/转换/关键引用，不承诺逐轮 P/H 历史，不建独立峰值仓库。

份额切换、真实partial可靠结束或成本更正后，有效USDT阈值可按新完整C及原冻结B重算；这不授权重建历史H。H转换仍须经济合同的共同正仿射映射、原观察和精度投影均可证，不用当前P重造峰值、不补停机行情，不兼容时保留原证据及必要限制。

暂停、断连、重启保留可信激活/H，不补中间峰值。恢复后当前合法 P 可抬高 H，也可据已保留 H 立即满足退出。TRAILING→兼容 TRAILING 仅在数量、P/H经济定义和历史状态可证或可证转换时继承激活/H，改 A 不取消已激活；新参数可能即时退出须预览提示。FIXED→TRAILING 建立新 trackingEpoch，从生效后合法观察开始；TRAILING→FIXED 结束原阶段且保留历史。

新快照不兼容但旧状态可信，可不选切换，旧份额继续旧快照；其余合格份额可以应用。旧 H/basis 不可信则先核查，仅限制受影响自动退出；无法恢复而数量、订单、成本等其他必要依据仍可信时，可本人按标准流程受控切到固定，或走 Trading 合法人工卖出（允许亏损）。不增“强制清 H 从当前 P 重追”入口，不自动清零/猜补，也不无限锁死全部合法处理。

卖出 T-ACCEPT 可靠占用成立即冻结整受影响份额新行情 H，不等交易所订单号。人工 logicalBuy 锁也冻结其现有和后续份额行情 H，两种冻结原因独立，全部适用原因解除才恢复。冻结期间 Trading/Portfolio/Account 持续归并成交、费用、成本和核对，该运行实际资产 NAV 在其自身证据可信时仍正常观察；不因暂停 H 停止事实处理。

卖单未结期间保留原可信 H/basis，不随每次 partial 反复转换、不跟行情推进。可靠结束且剩余数量及经济依据核清后只做一次必要转换；完全卖完不再追踪，无成交且 basis未变可直接接续。同尺度转换须按 Portfolio 完整经济接口的原 basis、数量、费用与观察证据证明；不能仅有两成本数字便按比例机械套用，BNB 买费补证改变成本也不能自动比例缩放 Strategy H。不能证明时留原证据、限制该份额并提供上述恢复/固定/人工路径。剩余份额保持原卖出快照，不能为恢复 H 自动撤改单或补切版。

原兼容转换必须证明全部相关原正式观察的共同正仿射映射 P_new=a×P_old+b（a>0），且原激活语义、decimal-r01 及实际观察证据均适用，才允许 H_new=a×H_old+b；二次舍入不等于一次投影，舍入并列峰值/缺原 exact 值导致不唯一则不兼容。转换保存原 share/trackingEpoch、冻结边界、旧新 basis、证据及唯一回执。例：C400/H16 卖半且真实共同同比才 C200/H8；仅成本1003→1005、收入/费用定义均不变且证据充分才 H20→18；不是机械 C 比例。锁中合格份额可受控改绑，人工锁不消失。暂停或自动卖出关闭的 H 行为见 [控制](#control)；仅运行且满足独立保护才推进合法 H。

### H 的必要留存

保留上述完整原算法及必要证据。

必须可靠保存：

- 原激活事实、适用快照及实际激活依据。
- 当前可信 H、实际峰值观察、适用经济 basis、量价、费用情景、必要精确计算及投影依据。
- 影响 H 合法性的必要冻结、恢复及经济修订。
- 已发生的兼容转换、转换依据和原回执。
- 被交易候选、原订单、经济更正及未决恢复责任依赖的旧 H 证据。

普通 H 更新可以作为实时判断打印的一部分，但不为每次新峰值建立独立永久历史记录。

旧峰值及普通 P 观察在不再被实际业务责任依赖、且不影响当前可信状态的必要解释时可以舍弃。

不再承诺保留完整逐轮 P 历史、全部历史峰值变化或完整 H 曲线。

发生部分成交、费用更正、份额经济 basis 实质变化或卖出快照切换时，继续遵循原兼容判断及共同正仿射转换合同。

仅保存当前峰值不能单独证明全部原观察在新 basis 下具有共同兼容关系。

须依据保留的实际观察、费用及经济定义、共同映射和精度证据判断。不能仅凭峰值、成本比例或单个价格证明合法转换。

不要求为了未来所有可能的 H 转换维持全部 P 历史，也不建设复杂历史摘要或通用转换证明平台。

若保留证据不足以证明原 H 的适用性或合法转换，按原不兼容规则保留原证据，限制实际依赖 H 的自动止盈。

可靠经济或行情更正可能影响已经舍弃的历史观察时，不能因原记录不存在便断言当前 H 不受影响。无法证明其不影响当前峰值、激活或必要转换时，保守限制实际依赖范围。

其他必要条件可信时，仍可按原流程受控切换为固定止盈或合法人工卖出。独立可信止损不因无关 H 缺证而一概受限。

不新增强制重置 H、从当前 P 自动重新追踪、机械按成本比例缩放或补算历史峰值入口。

Human 已接受因历史证据减少而可能失去部分原本能够证明的 H 转换能力，实际发生频率尚待验证。

TRAILING 界面仅 A、F（同单位 0<F<A）、D>0 或 0<r<1 二选一；显示实际激活/H/冻结及受限原因、适用有效金额、basis 和最近合法观察。进一步轻量化 H 兼容转换仍留 P03 专项讨论，未确认前保持现有共同映射和缺证保护。

### 追踪状态转换及持久化

| 原状态/事件 | 新状态及依据 |
| --- | --- |
| FIXED→TRAILING（合法改绑） | 新 trackingEpoch，生效后新观察；不借旧利润 |
| 未激活、合法 P≥A_eff | 激活并保存原实际依据/H |
| 已激活、合法 P>H | 更新可信峰值及实际依据；无逐轮历史 |
| T-ACCEPT/人工锁 | 独立 freezeReason，立即冻结整受影响份额 |
| 暂停/断连/重启 | 保可信激活/H；不补过去观察 |
| 未结卖单 partial | 不反复转换，不推进行情 H |
| 原责任可靠结束、basis核清 | 有证同尺度接续或一次转换；全退出终止 |
| TRAILING→兼容TRAILING | 继承可信激活/H，参数改变可即时退出，预览提示 |
| 不兼容或证据不足 | 保旧证据，限制 H 依赖；不强制清零 |
| TRAILING→FIXED | 结束原追踪阶段，保必要历史及独立人工锁 |

转换保存旧新 basis、epoch、实际共同正仿射及精度证明、原冻结边界和唯一回执；证据不足不算 H_new，实际简化留 P03。数据：[份额状态](../03-DATABASE.md#table-strategy-share-state) · [关键事件](../03-DATABASE.md#table-strategy-key-event)；状态展示及配置接口见 [历史](#api-strategy-history)、[配置](#strategy-config-contract)。[验收](../04-DEVELOPMENT.md#verify-strategy-profit)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="stop-loss"></a>

## 12. 独立预定价格止损

- 在现有策略卖出设置中增加独立可选的止损功能，默认关闭。FIXED 配置、触发及价格保护见 [固定止盈](#fixed-profit)；浮动止盈 TRAILING 的原配置、算法、激活、最低盈利及峰值 H 规则保持不变。
- 止损不构成第三种止盈模式，不引入反向买入信号、K 线颜色判断、自定义卖出信号树或独立高频判断线程。
- 开启止损时，由本人明确选择 USDT 金额或净亏损百分比，填写有效正数阈值；百分比为大于零且小于 100% 的亏损比例，不使用负数表达亏损。后端负责准确参数及单位校验。
- 止损配置属于策略及不可变运行配置的一部分，支持原创建、编辑、保存、复制、比较及应用机制。普通保存不改变当前运行中的止损配置。
- 每个持仓份额 share 遵循其当前绑定的卖出快照。旧份额默认继续原卖出快照；本人按原规则明确切换合格份额时，才采用新快照的止损配置。
- REAL、Backtest、Shadow 共用止损业务语义及计算规则，各自使用独立运行状态、合法行情、费用模型及控制资格。

### 经济基准与有效亏损阈值

止损复用原完整份额经济基准，不新增成本或利润账本。

| 符号 | 含义 |
| --- | --- |
| B | 原 logicalBuy 冻结的名义买入预算 |
| C | 当前 share 的完整剩余 economicCost |
| Q | 当前 share 的完整剩余基础资产数量 |
| q | Q 按适用 step 向下对齐的全部合法可卖数量 |
| W | 当前 share 对应实际买入来源的真实成交加权均价 |
| L | 当前份额有效预计净亏损阈值，单位 USDT |
| S | 已计算并保存的合法预定止损价格 |
| R | 本次正式评估采用的可信当前基础资产成交价格 |

有效亏损阈值：

- USDT 金额配置：`L = L_usdt × C / B`。
- 百分比配置：`L = L_rate × C`，本人输入的百分数只规范化一次，例如 0.5% 转换为 0.005。
- 原 B 不随买入部分成交、卖出部分成交、手续费、后续预算调整或卖出快照切换而改变。
- W 采用该份额对应真实买入成交数量与成交价格的加权均价，不采用原委托报价，不使用含手续费成本均价。后续形成独立份额的成交不改变旧独立份额的买入来源均价。
- 真实费用继续按原双成本合同计入经济成本；基础资产买费已反映于实际净数量，不重复折价扣费。BNB 买费采用原业务时点可靠历史价值。
- 使用完整 C 和全部合法可卖量 q，不因 step 尾量、订单限制或占用而人为缩减成本、亏损阈值或另选更小退出数量。

当必要经济身份、B、C、Q、W、费用或计算依据不可信时，明确相应止损计划受限，不以零值、账户余额、显示值或其他份额的均价替代。

### 预定止损价格

实际买入成交并取得可信份额经济依据后，为启用止损的份额建立并保存预定止损价格。

Strategy 在首次具备可靠输入的合法正式轮内建立价格计划。Portfolio 提供完整经济基准及精确价格反算能力；Strategy 负责计划及判断的可靠保存，Trading 负责原请求与最终执行复核。不引入 Portfolio 对 Strategy 的反向代码依赖。

对于每个合法预计收费情景 s，复用原完整经济公式：

`P_s(p) = q × p − u_s(p) − V_s(p) − C`

`P(p) = min_s P_s(p)`

其中 u 为预计 USDT 卖费，V 为预计 BNB 卖费的可靠 USDT 估值。收费情景集合、混合费用、量化及有限上界遵循 [完整经济输入](#economics) 与公共 BNB 规则；模拟用途采用本运行固定的模拟费用模型。

S 取满足下列价格条件的最低 tick 合法价格：

- `P(S) ≥ −L`。
- `0 < S < W`。
- 满足适用价格精度。

理论价格不能直接挂单时，向上对齐 tick，并精确复核全部适用收费情景。费用量化导致简单反算不足时，以可证的合法价格求解为准，不使用显示舍入、浮点近似或未经证明的单调假设作为最终依据。

反算后的静态 filters 只作合法性校验；除正常 tick 向上对齐外，不得为了满足最小成交金额等限制而擅自抬高止损触发价格。不能形成合法全量订单则明确受限；动态 filters 在实际执行时复核。

最终合法 S 同时作为触发价格和卖出限价。向上对齐可能使触发略早于原理论亏损边界，但不得因价格取整主动降低卖出价格保护。

无法形成有意义的正价格，例如有效亏损金额不小于完整经济成本、必要手续费及尾量成本过大而不能同时满足 S 低于 W、全部合法可卖数量为零或无法形成合法全量订单时，显示该份额止损计划不可用及准确原因。不暗改参数、扩大允许亏损、缩量拆单或直接卖出。其他独立可信的止盈及人工操作不受无关限制连带。

价格计划建立并保存后，尚未触发期间不因 基础资产普通价格波动、BNB 普通价格波动或原计划已覆盖的收费情景变化持续重新定价。

保存实际 B、C、Q、q、W、L、S、经济及份额修订、卖出快照、收费情景与估值依据、精度规则及计算语义版本。计划不等于订单、不预占资产、不取得真实发送资格。

### 止损触发与固定价格执行

止损沿用原统一正式评估节奏，默认 15 秒且可配置。使用 Market 合法可信当前成交价格 R，不使用无成交承接价、过期行情、未来行情或不可信输入。

当前份额止损已开启且价格计划有效时，触发条件为：

`R ≤ S AND R < W`

不需要价格先在 S 上方再向下穿越，不需要买入信号失效，也不受买入当根 K 线限制。首次建立可信计划的正式轮可以判断已有份额是否满足触发条件；仍不在同一正式轮对该轮新产生的买入份额进行卖出。

不补停机、暂停或正式轮之间未实际观察到的止损触价，不增加逐秒正式判断。价格计划失效或缺证时不以旧计划强行触发。

主控制为运行、自动卖出开启、份额未受人工锁及相关恢复限制，且实际止损判断依据有效时，可以可靠记录止损触发。关闭自动卖出期间允许原合法观察及必要展示，但不登记能够在恢复后自动执行的有效止损触发。

止损使用 LIMIT GTC，按预定 S 提交该份额全部合法可卖数量。即使发现触发时价格已远低于 S，或触发后市场价格回升，均不以最新价重新报价，不采用原止盈的保护价与当前 bid 取较高者的定价方式。

止损单不适用固定或浮动止盈最低盈利门槛；数量、实际费用支付能力、交易权限、账户身份、交易所 filters、资源预占、客观禁写及其他独立共同保护仍须满足。

真实成交价可以优于合法卖出限价，不能低于该限价。价格一直低于限价时，订单可能长期无法成交，浮动亏损可能继续扩大。止损触发及挂单均不表示已经完成退出，也不承诺最大亏损。

### 手续费变化与价格保护

H01 采用固定价格优先。

- 建立价格计划时使用可靠费用情景及原完整经济口径，证明预定价格对应的预计净亏损符合计算目标。
- 普通 BNB 市价变化、原计划覆盖的收费方式变化等不改变已经建立的 S，也不因为重新估值后预计净亏损超过最初 L 就单独禁止按原价执行。
- 发送前仍核必要费用来源、数量及资产支付能力、收费情景适用性和全部执行保护。必要费用依据缺失、超出可证收费模型或实际支付能力不足时，限制相关新动作，不以固定价格优先为由绕过保护。
- 原买入成本、数量、费用归属、实际买入来源或收费规则发生实质变化时，核原价格计划是否仍适用。尚未形成可靠卖出责任且原计划已失效的，依据新可信条件重新计算，并由新的正式判断决定是否触发。
- 临时动态 filters 限制不作为降低原止损价格的理由。若价格或数量精度规则实质改变、使原计划不再合法，则原失效计划不能继续发送。
- 已生效止损单保留原数量、价格、快照及计划授权，普通费用估值变化不产生自动改单或安全取消授权。
- 独立经济更正安全撤核继续有效。原真实成本、数量、费用或归属发生可靠更正后，应按原授权保护、可证剩余责任及兼容计算依据核对是否确证原保护失效；不能只因最新 BNB 估值使预计亏损超过原 L，就判定保护失效。
- 对部分成交后的原保护核查，区分已实现部分、未成交责任及不可卖尾量，不把原整份成本及原亏损金额机械套到剩余订单，也不因普通部分成交自动判为原保护失效。
- 必要对应关系仍未知时保留未决风险，不猜测失效或据此自动撤单。确证失效时沿原独立安全撤核授权执行，不自动追价、改单或重挂原单。

L 是建立价格计划时的预计经济亏损目标；S 是实际固定卖出限价。两者不混同为最终实际净亏损保证。

### 有效止损触发的保留与失效

H02 采用按明确失效边界保留有效止损触发。

止损触发须与对应正式轮、实际行情依据、份额、价格计划及自动卖出授权可靠保存。触发记录不是订单、Candidate、资产预占、Claim 或发送许可。

有效触发可以在原依据及授权仍适用时跨正式轮保留：

| 情况 | 处理 |
| --- | --- |
| 普通行情继续下跌或回升 | 保留有效触发 |
| 自动买入开关关闭 | 不影响止损触发 |
| Candidate 正常过期 | 保留有效触发，不复活原 Candidate |
| 等待原自动止盈单可靠撤核 | 保留有效触发 |
| 临时执行限制或暂时无法接纳 | 保留有效触发，禁止不合格发送 |
| 普通预计费用估值变化 | 按 H01 保留 |
| 暂停或关闭自动卖出 | 原未完成触发失去自动执行资格 |
| 人工锁定相关 logicalBuy | 原未完成触发失效 |
| 当前份额卖出快照切换 | 原触发失效 |
| 份额经济依据或价格计划实质变化 | 原触发失效，按新计划判断 |
| REAL/Shadow 全程序重启 | 原未完成触发失效，待本人恢复后重新判断 |
| 止损订单可靠建立 | 后续责任由原订单承担，不重复触发新单 |
| 原止损订单可靠拒绝或结束 | 原触发结束，不直接复用原触发发单 |
| 结束运行或 REAL 周期 | 按所属运行终止及清理规则处理 |

临时缺证期间不得利用保留触发绕过限制；重新取得证据后必须核明原计划及实际授权仍适用。证明其已发生实质变化时，按失效处理。

每次新接纳均须来自新的合法正式轮和当前有效 Candidate。不得延长已过期 Candidate、不重领原 Claim/Permit、不恢复失效授权、不以新身份重发原未知请求。

已经进入原请求或撤单责任的操作，须先沿其原身份可靠查询及收口。确证未交接且全部迟到路径封闭后，才能按原规则释放确定未用的责任。明确拒绝后须核原拒绝原因、当前可执行条件及原有界预算，再由当前正式轮重新判断；不得因同一条件持续成立而无界重复发送。

### 与原自动止盈订单的接管关系

止损优先于同一份额新产生的自动止盈建议。每个份额同一时刻最多承担一项未结自动卖出责任，不允许止盈、止损同时占用相同资产。

对已触发止损但存在本份额原自动止盈请求或订单的情况，增加独立、限定范围的止损接管授权：

1. 检查原止盈请求、真实发送知识、订单归属、剩余责任、数量和经济依据。
2. 在现有资料可以核查的范围内预先判断：原责任可靠解除后，按 S 建立止损单是否具备合法可行性；已知不能形成合法替换单时，不为此盲目撤销原止盈单。该检查不是新订单预占或发送许可。
3. 原止盈请求若可靠证明尚未进入不可撤回发送边界，先封闭全部旧迟到路径，终结该原请求及确定未用占用；不发送不必要的交易所撤单。
4. 原止盈请求可能已发送时，先核原请求，不凭查无、超时或旧状态释放占用。
5. 原自动止盈单已生效时，仅对准确的本份额 QSP 自动止盈订单启动受控单张撤核；允许处理其未成交余量，包括已部分成交的自动止盈单。
6. 撤单与后续止损卖出使用各自稳定原操作身份，遵循原资源全序、N1、N2、N3 及可靠交付；不使用 cancelReplace、不同时发送重叠卖单。
7. 撤单过程中发生的实际成交、费用及经济更正照常处理。原订单终态、实际成交、必要费用、经济应用及剩余责任可信后，才释放确定不再承担责任的占用。
8. 原份额已全部退出时，结束止损接管。若原计划依据没有实质变化且原触发仍有效，通过新的合法正式轮按原 S 建立止损单，普通行情回升不取消该有效决定。
9. 若撤中成交或其他事实造成原经济依据实质变化，则原触发失效；依据剩余份额重新计算 S，并按当前合法行情和控制重新判断。不沿用失效数量、成本、价格计划或 Candidate。

原撤单结果未知时保留原责任及占用，不发送替代止损单，不换操作键重复撤单。明确撤单失败后核当前实际订单状态及失败原因，不无界自动重试。

止损接管仅适用于同一份额的 QSP 自动止盈责任，不自动撤销人工卖单、第三方订单、其他份额订单、已有止损单或原买入订单。

止损接管撤单属于新自动卖出流程的特定授权，受主运行、自动卖出开关、人工锁、恢复限制和客观真实写保护约束；不恢复 R03 已取消的 STOP 模式及其专属自动撤单，不替代原独立经济保护失效撤核。

控制失效发生在原撤单发送前时，不再获得新发送资格；已越发送边界的取消继续沿原身份核查。即使其后原单可靠取消，也不得利用已经失效的旧触发自动生成止损单。

### 部分成交与价格计划生命周期

- 买入 IOC 部分成交时，以实际可信成交形成的 share、数量和成本计算止损计划，不按未成交预算虚构持仓。
- 原买入后续成交遵循已有份额归并及独立新份额规则。合法归并改变原份额经济依据时，更新该份额尚未形成有效卖出责任的计划；形成独立新份额时单独计算自己的计划。
- 同一份额存在自身自动止盈占用时，可以按可靠完整持仓观察止损接管条件；不能把当前 free 数量视为完整持仓，也不能据此再次预占相同基础资产。
- 止损订单部分成交时，实际 Fill 按原双成本和费用机制结算，未成交余量继续按原限价挂单；不逐 Fill 重算原订单限价，不产生自动补卖。
- 原卖出责任可靠结束且仍有剩余持仓时，按新的完整剩余 C、Q、原 B 及适用快照重新建立价格计划。不能仅因原单结束就自动挂出另一张卖单，仍需新的合法正式判断。
- 人工部分卖出、可靠经济更正或合格份额主动切换卖出快照后的价格计划，均依实际剩余经济依据处理。
- 全部合法资产退出后结束对应计划；不可卖尾量、残余成本、未知费用及其他未清责任按原规则保留，不自动核销或释放仍有责任的 logicalBuy 容量。

实际卖出产生的盈亏继续按原经济合同结算。亏损只回收实际可靠回款对应的本金，不自动以其他留存盈利补足损失，不建立止损补偿账本。

### H、控制、人工处理及恢复

固定止盈按 [固定止盈](#fixed-profit) 的单参数规则执行；原浮动止盈及 Strategy H 的全部合法推进、冻结和转换规则保持。

止损不依赖 H 激活，也不依赖无关买入指标、信号或机会规则。原卖单占用造成 H 冻结时，可以独立观察本份额止损接管条件，但不恢复或推进被冻结的 H。

仅 H 状态不可信而止损所需独立数量、成本、计划和其他保护均可信时，不因无关 H 缺证一概限制止损；共同经济或执行依据缺证时仍限制相应动作。止损不作为修复、清零或重建 H 的入口。

主控制暂停、自动卖出关闭、人工 logicalBuy 锁定、程序退出或尚未通过全程序重启恢复门时，禁止相关新的自动止损发单及接管撤单。原有效订单、已越发送边界的请求及既成事实继续原处理，不自动撤销、改单或平仓。

普通浏览器关闭、会话退出不改变后端自动交易授权，不清除止损计划或触发。普通重启保留可信价格计划、历史触发依据、原订单和未结责任；原未完成自动触发失去发送资格，恢复后使用当前合法行情重新判断。

Backtest 的可信历史接续不套用 REAL/Shadow 全程序重启后的重新触发规则；按原固定历史条件、可靠检查点及原操作状态接续，禁止重复成交或应用。

保留已有人工锁定、单张撤单和人工卖出。本人仅手动撤销止损单而未锁定相关 logicalBuy 或关闭自动卖出时，原单可靠结束后，新的正式轮仍可能按当前条件触发新止损。界面应提示此行为，不恢复原失效触发，不增加专属人工接管状态机。

### 用途隔离、模拟执行与记录

REAL、Backtest、Shadow 使用相同止损语义但各自独立保存价格计划、触发、原请求及执行事实。

Backtest/Shadow 使用原固定模拟费用、规则及合法当前输入，不取真实 BNB 费率或私有账户能力。

止损模拟 GTC 在可靠建立后按原共同模拟合同观察后续合法完成的 1 秒行情；有效 close 大于或等于 S 且其他适用保护成立时，按原限价 S 形成模拟成交。

触发止损时的行情不用于倒推尚未建立订单的成交。不得读取未来秒、利用 high/low 推断盘中成交、补停机成交或改变原模拟全成/零成假设。模拟止盈撤核与新止损建单按固定可证处理顺序执行，不重叠占用。

REAL 周期结束按 [REAL 生命周期](../02-SYSTEM.md#real-lifecycle) 可靠封闭原止损执行路径、交接必要订单责任；详细计划、触发及运行记录按独立安全清理条件处理，保留冻结摘要及必要公共安全、来源与隔离信息；不自动撤销交易所遗留止损单。新周期不继承旧价格计划、触发或旧订单资格。

Backtest、Shadow 的独立历史留存、正常终止、异常终止和恢复规则保持。

策略删除遵循 [策略库](#strategy-library)。止损参数进入不可变快照或固定运行配置，不依赖源策略继续存在；活动引用不再阻止源配置删除，原运行、持仓及未结交易责任保护保持，不级联删除历史结果。

### 页面及必要数据

策略卖出设置提供独立止损开关、单位和阈值；说明 USDT 金额按原 C/B 换算，明确固定限价不保证成交或最大亏损。原止盈页面、买入信号及机会配置不因本功能改变。

持仓详情展示实际买入均价、预定止损价、配置阈值及适用有效金额、当前预计盈亏、止损计划状态、必要受限原因、触发及订单状态。

区分已建立计划、已触发、等待撤核、执行受限、已挂单、部分成交及实际结束等业务含义，不以显示状态代替交易许可，不将触发或挂单冒充实际完成止损。

订单历史和适用统计区分固定止盈、浮动止盈、止损及人工卖出；实际收益仍来自唯一经济权威，不另算一套止损收益。

核心计划/触发数据、身份、关系及原子集合见 [DATABASE](../03-DATABASE.md#strategy-data)。Portfolio 提供 W、完整经济基准与精确反算；Trading 保存实际原请求、订单、取消及执行事实。本模块不复制其账本或实际撤核状态。

### 止损计划、触发及接管实现顺序

```text
stopLoss(share, config, priorPlan, priorTrigger, fixedFacts, controls):
    if not enabled: return NO_STOP (old plan/trigger invalidation per H02)
    if substantive basis/plan/sell binding change: invalidate old trigger
    if plan missing or invalid AND legal formal round + trusted basis:
        L = exact(L_usdt*C/B) or exact(L_rate*C)
        require meaningful L, complete Q/q/C/W and fee/filters
        S = solve lowest tick where P(S)>=-L and 0<S<W
        validate static filters without raising S for minNotional
        if calculation or filters fail: return restricted, do not trigger
        save actual plan + evidence in round
    if no valid plan: return restricted
    if prior valid trigger and any H02 invalidity: invalidate, retain evidence
    if permitted run/sell and no lock/recovery restriction
       and trusted current trade R and valid plan and R<=S and R<W:
        establish reliable trigger if none
    if no valid trigger: HOLD / UNKNOWN / SKIP
    if own unresolved automatic take-profit liability:
        return bounded takeover advice only if replacement feasibility proven
    if other unresolved responsibility: return restricted
    if valid trigger and actual current protection: return STOP_LOSS advice(q, S)
    return restricted (retain valid trigger only within H02 boundaries)
    # no order/reservation here; Trading unique accepts current candidate
```

L≥C 等无意义正价格范围不生成计划；普通已覆盖费用/BNB价格变化不使固定 S 自行重算，也不单凭超 L 禁止，但实际必要支付/来源/filters/共同保护仍核。已建立原订单不改 S。触发跨轮保留/失效以本章 H02 表为唯一主定义，新的接纳仍使用新合法轮 Candidate。

```mermaid
flowchart TD
    A["有效止损触发"] --> B{"本份额原自动止盈责任?"}
    B -->|无| F["当前合法轮与共同保护"]
    B -->|有| C{"替换可行且准确原责任可证?"}
    C -->|否/未知| W["保原责任，受限核查"]
    C -->|是| D{"发送知识"}
    D -->|确定未交接且封旧路径| E["终结原请求/确定未用占用"]
    D -->|可能发送| W
    D -->|已有效| K["Trading 单张原止盈撤核"]
    K --> L{"原终态/Fill/费/经济均核清?"}
    L -->|否| W
    L -->|是| M{"份额/计划 basis 变化?"}
    E --> M
    M -->|已完全退出| N["结束接管"]
    M -->|实质变化| O["失效旧触发，新计划及当前观察"]
    M -->|无实质变化且触发有效| F
    O --> J{"新计划按当前可信观察成立新触发?"}
    J -->|是| F
    J -->|否| W
    F --> Q["新的合法 Candidate 按 S 全量限价"]
```

图中的 W 不表示一定再撤单；按原请求/取消身份核查，未知绝不换键，不 cancelReplace。接管授权与独立安全撤核不同；已越发送的取消继续核原责任，控制失效不能由已撤结果恢复旧触发。接管/发单的实际操作由 Trading P03 实现，不新增用户止损手动接口或在 Strategy 保存第二订单状态。

| 页面状态 | 权威依据及映射 |
| --- | --- |
| 未开启/待计划/计划可用/受限 | 当前卖出快照及 Strategy 计划、actual basis |
| 已触发/触发失效 | 可靠 trigger、正式依据与 H02 失效条件 |
| 等待撤核/原单未知/已挂/partial/终态 | Trading 原请求/订单实际事实，前端组合公开查询；不得由 Strategy 推测 |
| 价格、阈值、当前 P | S/W/L/原单位、实际 Market/Portfolio 证据；固定限价警告，不承诺最大亏损 |

[份额状态](../03-DATABASE.md#table-strategy-share-state) · [验收](../04-DEVELOPMENT.md#verify-strategy-stop) · [经济输入](#java-strategy-economic-input)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="evaluation"></a>

## 13. 正式评估、Candidate 与原子提交

统一 15m 策略框架，正式计划保存 schedule anchor、interval、revision；默认 15s 可配置，不强制固定墙钟相位，不因逐秒行情、图表或打印推进另一轮。REAL/Shadow 以各自当前合法节奏不重叠、不补漏轮；Backtest 按固定历史钟推进，不跳秒或评估点。原调度逻辑键例如 (scope,scheduleRevision,scheduledAt)，另核 symbol、执行代次、前态及控制修订；同一原键不可重做成功轮。

先处理可证既成事实与必要经济前序（模拟先合法旧订单观察及已成经济），固定全部应评估旧份额及 BUY_SLOT、每份额自身卖出快照、当前买入应用快照、Market 不可变实际值、Portfolio 公开事实/经济/容量/资金/影响头、原前态及所有适用控制/版本。Strategy 不读取 Trading 私表，实际执行头与原事实由既有允许方向和 Portfolio 自有待应用影响合同衔接。轮初可信可周转本金限制当轮买入；先旧仓后新买，每轮最多一个新 logicalBuy Candidate，不消费轮中新回款，不卖本轮新买份额。

### 原子集合及失败边界

| 同一可靠提交 | 必须一致 |
| --- | --- |
| 原轮身份 / 完整对象 | expectedSubjects 精确无缺多重，固定真实输入、前态及当前性证据 |
| 必要当前状态 | 指标完成态、H、止损、实际关键变化 |
| 关键行为与 Candidate | 产生 Candidate 时完整轮及必要真实证据；其他关键事件保存自身依据 |
| 可信进度 / 原轮防重 | 实际提交结局、未完阶段、调度及封闭栅栏 |
| 适用修订 | 控制、应用、经济、执行、行情及必要前态，封闭旧迟到路径 |

普通正式轮不产生关键业务历史时，仍须可靠提交其必要状态、可信进度及实际恢复证据，不要求写入完整判断正文。

提交失败时，原可信状态保持；不得提前推进指标、H、止损、正式进度或生成可执行候选。

未可靠证实提交成功前，不将计算结果作为成功正式轮发布，不交付 Candidate 供 Trading 接纳。

普通打印内容在可靠提交成功后按实际结果生成。提交未知或失败时，可以展示准确的异常及待核状态，但不能将尚未证实的判断、状态变化或候选冒充已生效事实。

不增加 PREPARED 中间正式轮、完整 EvaluationAttempt 生命周期、普通判断日志库或第二套事件溯源系统。

上述为必要业务原子集合，不预先锁定物理表数、具体 SQL、Java 类或状态字段组织。

### 原轮身份、未知结果与恢复证据

正式轮继续使用稳定原调度身份及准确 scope、控制、应用和必要执行代次。

必要可靠进度应能识别原轮、适用状态修订、实际提交结局及尚未完成的处理责任。

在原提交结果尚未可靠确定时，限制实际依赖的新轮及动作，不允许后续正常推进覆盖唯一未决证据。

沿原操作排他保护等待原事务结束，在新的 READ COMMITTED 视图中核查准确原结果及必要原子集合。

已可靠成功的原轮不得重复执行、重新推进 H 或生成第二个 Candidate；原完整普通判断详情已经不保留时，可以返回可证原结果状态及“判断详情未保留”。

已证未生效时，先可靠封闭旧迟到路径，再按各用途原合同处理后续评估。仍未知则保持限制。

旧普通轮可以不保留独立永久完整回执，但须通过可靠调度进度、状态修订及永久封闭边界防止旧轮重新执行或晚到覆盖。

仅凭最大轮次编号、最新评估时间、超时或查无记录，不能宣称过去所有轮均已成功，亦不能认定原轮未生效。

已可靠封闭的旧普通轮不要求永久区分每个历史时点的完整结果；查询时如实表达实际可证结论及详情未留存的边界，不伪造成功、失败或无动作历史。

尚未完成的 Candidate、原操作、经济、模拟观察及恢复引用不得随普通判断释放而丢失。

运行进度、状态及必要正式证据之间须可靠一致。不能因为打印成功、前端收到 SSE 或界面显示某结果而认定数据库提交成功。

最终复核 expectedSubjects 精确集合（无缺、多、重），真实短门及必要资源顺序依 [SYSTEM](../02-SYSTEM.md#coordination)，纯计算/取数在门外。候选仅建议，不是订单或容量占位；Trading 按 (scope,candidateId) 唯一接纳。REAL/Shadow 最迟下一计划评估点前有效，漏轮不延长；方向关闭、暂停、切版、事实/保护变更可提前失效。Backtest 按历史时钟/检查点，不套墙钟 TTL。旧未接纳候选在全程序重启失去新执行资格，原已接纳/可能已发责任查原身份。Candidate 未成订单也保完整原正式判断，不在 Strategy 复制已消费/成交状态。重要异常真实保存；失败计算、漏轮不造已成功轮或每时点伪 ABORTED 判断。

<a id="java-strategy-round"></a>

### 正式轮公开接口与内部编排

```java
interface StrategyEvaluationApi {
    RoundOutcome evaluate(RoundTrigger trigger);
    RoundStatus readOutcome(RoundKey key);
    CandidateView readCandidate(RunScope scope, CandidateId id);
    Page<CandidateView> readEligibleCandidates(RunScope scope, CandidateRead request);
    CandidateBasisCheck recheckStrategyBasis(CandidateCheck request);
    OpportunitySetResult recheckOpportunities(OpportunitySetInput actualFacts);
}
```

evaluate 仅后端正式编排（Strategy 自有 REAL 调度、允许的 Backtest/Shadow 编排），不导出 HTTP 手工触发评估。readEligibleCandidates 仅返回已可靠提交且按当时可核资格仍适用者，不宣称 T-ACCEPT 或交易许可；Trading 自有准确接纳/发送记录仍是唯一权威。recheckStrategyBasis 检查原控制/应用、策略依据、候选到期及必要当前性；Trading 核自己及 Portfolio/Account/Market 最终保护，不依靠此方法免除。

| DTO | 逻辑字段及条件 |
| --- | --- |
| RoundTrigger | scope,symbol,scheduledAt,scheduleRevision,evaluationAt,knownThrough,actualProcessingFence?,executionEpoch,controlGeneration；BT 原固定条件/历史位置，SH实际处理栅栏，REAL原合法计划 |
| RoundKey | scope,scheduleRevision,scheduledAt；symbol及实际执行代次核对 |
| RoundInput | roundKey,expectedSubjects={BUY_SLOT,EXIT(shareId)...}, currentBuyFixedRef, perShareSellFixedRef, MarketSnapshot refs/actual values, Portfolio RoundEconomicBasis, control/app/price/economic/fact/previousState revisions, roundInitialCapital |
| Decision | subject, snapshotOrFixedRef, outcome:BUY/EXIT/HOLD/SKIP/UNKNOWN, actual signal/group/opportunity/protection/exit data as applicable, reasons[], nextState?；明确无动作原因 |
| CandidateView | scope,symbol,candidateId,roundKey,subject,kind:BUY/FIXED/TRAILING/STOP_LOSS, actual snapshot/fixed config, quantity/price reference and economic basis, threshold/stopPlan/trigger evidence as applicable, control/application/actual fact revisions, expiresBeforeScheduledAt?（REAL/SH）或原历史位置（BT）；止损接管为该候选特定原责任处理依据，不是独立卖出模式或许可 |
| RoundOutcome / RoundStatus | reliable status:COMMITTED/REJECTED/RESULT_UNKNOWN/CLOSED_DETAIL_NOT_RETAINED（仅可证封闭，不冒称成功），roundKey,actual candidate IDs if retained, revision, reasons/phase; ordinary details may not be retained |
| OpportunitySetInput / OpportunitySetResult | 实际 scope/symbol、固定六项配置、原候选映射、OpportunityFacts、实际 now/referencePrice / 逐项结果与合取三态、原依据和事实修订；复核不改变原候选 |
| CandidateRead / CandidateCheck | 有界 scope 原候选读取 / exact candidateId、实际 scope/执行代次、原映射及当前依赖；CandidateBasisCheck 返回适用性、依据/原因，不写订单 |

```text
runRound(trigger):
    check exact scope/control/clock/schedule; no overlap/no realtime replay
    resolve original RoundKey or unknown predecessor; do not recompute success
    require prior facts processed by their owning modules in required order;
    consume only reliable published facts (simulation orchestrator closes prior observations first)
    freeze exact expectedSubjects (all old shares + BUY_SLOT)
    freeze immutable inputs, per-share sell config, buy config, initial capital
    outside gate:
        for old share: evaluate eligible exit/stop takeover first; preserve full result
        evaluate BUY_SLOT: actual components/group/6 opportunities + protections
        if buy allowed: at most one logical-buy candidate using initial capital only
        # no round new returns or new share exit
    acquire necessary resources in SYSTEM order; one reliable transaction:
        verify exact subjects, original key, all actual revisions/currentness
        save required state/progress/fences, key events
        if candidates: save complete round and actual evidence + unique candidates
        no ordinary full history or latest complete copy
        commit
    if reliable success: publish Candidate and optional bounded print
    if unknown: restrict dependent path; reconcile original transaction/fence
    if known no effect: seal all late paths then apply purpose-specific next rule
    release temporary input refs when actual required evidence protected
```

```mermaid
sequenceDiagram
    participant E as 正式编排
    participant M as Market
    participant P as Portfolio
    participant D as Strategy DB
    participant T as Trading
    E->>P: 读取准确既成事实/轮初basis
    E->>M: freeze合法实际输入
    E->>E: 门外纯计算全部subjects，旧仓优先
    Note over E,D: 同一必要资源保护及原子提交
    E->>P: 最终核事实/经济/影响头
    E->>D: 核原键/前态/控制/应用，保存必要集合
    alt 可靠成功
        D-->>E: actual commit
        T->>E: 读取可靠Candidate/复核原策略依据
        Note over T: 独立T-ACCEPT及发送保护
    else 失败或未知
        D-->>E: reject/unknown
        E->>E: 限制依赖，核原轮及封闭迟到
    end
```

P04 核旧模拟观察→经济→正式轮→候选/后续模拟步骤→可信检查点的完整顺序，不能通过本接口跳过未完责任；SH 实际处理栅栏不等于计划墙钟。持久化：[运行头](../03-DATABASE.md#table-strategy-runtime)、[关键轮](../03-DATABASE.md#table-strategy-key-round)、[Candidate](../03-DATABASE.md#table-strategy-candidate)、[原子集合](../03-DATABASE.md#transactions)。[验收](../04-DEVELOPMENT.md#verify-strategy-round)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="history"></a>

## 14. 关键判断历史、必要状态与实时打印

普通正式轮仍完整计算所需行情、指标、信号、买入机会、共同保护及各相关份额的退出条件。

普通判断结果完成必要可靠提交后，可以作为 REAL 或 Shadow 的临时展示内容，但不因展示需要建立独立数据库记录。

| 判断或事件 | 持久化规则 |
| --- | --- |
| 普通指标计算及信号判断 | 不保存完整普通判断历史；必要连续计算状态可靠保存 |
| 普通买入条件未满足 | 不保存独立历史 |
| 普通机会条件未满足 | 不保存独立历史 |
| 普通 HOLD、SKIP、未触发 | 不保存独立历史 |
| 重复出现且无实质变化的普通 UNKNOWN | 不保存逐轮历史 |
| 普通 H 观察及峰值推进 | 保存必要当前状态及峰值依据，不保存完整历史轨迹 |
| 浮动止盈激活、冻结及兼容转换 | 保存关键状态变化及必要依据 |
| 产生买入、止盈或止损 Candidate | 保留原正式轮完整判断及实际依据 |
| 止损计划建立、实质变化及有效触发 | 按 [止损](#stop-loss) 保存必要正式依据 |
| 实际订单、成交、费用及取消 | 按相应 owner 原合同完整保存 |
| 策略应用、控制及恢复操作 | 保存原业务变化、授权及必要回执 |
| 重要业务异常、未知责任及可靠解除 | 保存实际影响及必要证据 |

普通判断没有产生需要可靠记录的业务行为时，不为其建立永久判断日志、完整评估记录或独立最新判断副本。

本条不免除必要运行状态、正式调度进度、当前可信计算状态及恢复证据的可靠提交责任。

### 关键判断与实际业务事实

凡成功产生 Candidate 的正式轮，保留该轮完整判断及实际依据，即使候选随后过期、失效、被拒绝或者没有形成订单。

必要范围包括原轮及 Candidate 身份、适用快照、实际合法行情、经济依据、指标、信号、机会、止盈或止损判断、控制及必要共同保护。

同轮多个 Candidate 可以共享可靠保存的实际正式输入及判断依据，不重复复制整轮数据。

其他关键业务事件原则上只保存自身实际必要依据，不因单项状态变化强制保留整轮无关判断。

普通信号成立不等于产生 Candidate；产生 Candidate 不等于 Trading 已接纳；原请求建立不等于已经发送；发送不等于交易所受理；订单受理不等于实际成交。

各阶段的实际事实由相应 owner 保存。Strategy 不复制 Trading 的订单及成交账本，不复制 Portfolio 的经济结果或 Account 的核清记录。

保留原候选历史不表示取得当前执行资格。原候选有效期、控制失效、当前性复核、唯一接纳及真实出口保护保持。

不得通过历史查询、重启、打印重放或新建原身份恢复已经失效的候选资格。

对影响真实交易、模拟推进、恢复及数据完整性的重要业务限制，保存其建立、实质变化及解除依据；持续相同原因不强制每轮重复记录。

普通样本不足、信号未满足及其他正常观察结果不建立独立异常生命周期。

不得通过抑制合法 Candidate、减少正式评估或合并不同实际业务责任来减少记录数量。

### 可靠当前运行状态

必须可靠保存下一次合法评估、执行或恢复所需的实际当前状态，包括：

- 当前应用快照、份额卖出绑定及适用配置。
- 组件所需的指标种子、完成态、连续计算状态、合法输入位置、历史起点、计算代次及算法版本。
- 浮动止盈激活状态、可信 H、当前峰值实际依据、trackingEpoch、经济 basis、冻结及转换状态。
- 止损价格计划、有效触发、实质修订、失效及原执行责任。
- 当前运行控制、自动买卖开关、正式调度身份、控制代次及可信处理进度。
- 原轮提交结果核查、尚未解除的 Candidate、未决操作及必要恢复引用。

允许直接维护最新可信状态，不要求保存每次普通观察的完整状态副本。

普通可重建计算缓存不强制持久化。必要正式状态及恢复证据不因其在实现中表现为内存对象而失去可靠保存责任。

计算状态无法可靠接续时，只能按原合法起点、实际输入、算法版本及可证兼容性重建。后来补齐或更正的行情不能冒充原正式轮当时已知内容。

缺证时限制实际依赖计算，不猜测指标种子、不补旧正式轮、旧交易或旧 H。

六项机会继续使用原逻辑买入、实际 firstFill、有效在途责任、真实 VWAP 及必要时间和价格依据，不依赖普通判断日志重新统计。

### REAL/Shadow 实时打印

仅 REAL、Shadow 提供实时滚动判断打印区域，显示各自准确运行中的实际判断及必要相关业务事件。

打印属于临时观察功能，不是业务权威、交易账本或恢复来源。

普通正式判断可显示：

- 实际评估时间、运行及策略信息。
- 必要当前行情、指标及信号结果。
- 买入组合、机会及必要共同保护。
- 各相关持仓的止盈、止损及必要 H 信息。
- 本轮结果及主要无动作、缺证或受限原因。

只展示实际已经执行的合法判断，不为界面补算停用指标、补做历史正式轮或生成虚假状态。

关键业务行为使用醒目颜色及明确文字标签，建议采用以下轻量颜色分类：

| 类型 | 展示颜色 | 典型内容 |
| --- | --- | --- |
| 普通判断 | 灰白色或中性色 | 普通信号、未达到条件、继续持有 |
| 买入行为 | 绿色 | 买入 Candidate、订单建立、实际买入成交 |
| 卖出行为 | 红色 | 卖出 Candidate、订单建立、实际卖出成交 |
| 重要状态及风险 | 橙黄色 | 浮动止盈激活、止损触发、重要异常、未知及受限 |
| 控制与配置 | 蓝色 | 策略应用、运行、暂停、开关及恢复 |

普通 H 峰值推进不要求形成独立醒目业务事件；其必要当前状态继续可靠保存。

颜色用于区分行为类别，不表示盈利、亏损、交易成功或业务许可。必须同时保留明确状态文字，不能只靠颜色表达关键结果。

实际订单、成交、撤单、费用及其他相关业务事件可以在正式轮之间异步显示，依据各 owner 已可靠发布的实际事实，不将其伪造成某次正式评估的结果。

显示实际业务发生或确认时点，必要时区分观察、保存及接收时点。事件迟到不改写旧正式判断，不伪造历史业务先后。

同一已证事件可按原身份及适用修订去重展示，不因此改变原业务处理。

具体颜色值及排版不构成固定物理实现要求。

### 临时打印缓存与页面行为

采用 Java 原生有界内存机制及项目现有 REST＋SSE 技术方向，不增加专用日志服务、Redis、消息平台或独立打印数据库。

打印区域工程初值约200行，按完整判断块或事件块有界管理，并设必要内容大小及在途资源限制。

新内容追加后，超过容量的旧内容从较早端淘汰。普通判断与关键彩色事件均可从临时打印区淘汰；关键业务实际记录仍按相应合同可靠保存。

不要求永久固定醒目事件在打印窗口内。

超大评估块允许采用明确摘要，不为保留全部普通打印无限扩大缓存。关键事件详情可关联实际可靠业务记录；已淘汰的普通判断不承诺重新取得完整详情。

页面默认跟随最新内容。本人向上查看较早打印时不强制拉回底部，可通过轻量操作返回最新。

沿用原打印默认关闭设计，开启后订阅合法当前及后续打印。当前进程如仍有兼容临时内容，可先展示有限已有内容；不存在时等待下一次合法正式判断或业务事件。

不开启打印、没有实际展示需求时，不持续构造及格式化无用普通打印文本。

关闭打印或离开页面只释放相应展示需求和临时资源，不暂停后台交易、正式评估、模拟观察或其他业务。

程序重启后临时打印清空。普通判断不从数据库重建，不补印关机、关闭打印、断连或缓存淘汰期间的全部内容。

断连、慢客户端、队列溢出或消息丢失时，可明确提示打印缺口，并读取当前仍可用的有限临时内容。实际业务结果通过相应 owner 权威查询取得。

不保证打印消息完整可靠交付，不建设专门的打印重放、永久消息待交或逐条确认机制。显示缺口不等于业务事实丢失。

打印缓存、文本格式化、通知及浏览器渲染不得阻塞正式计算、可靠提交、真实事实处理或交易执行。资源不足时优先舍弃普通展示内容。

GET、HEAD、SSE、查看历史及页面刷新继续只读，不触发正式评估、行情补取、重建旧判断、恢复交易许可或重试原业务操作。

普通打印文本不保存为长期数据库记录，不另行持续写入业务日志文件或通用应用日志。

必要安全、故障及系统诊断日志仍按原合同处理，不借打印精简取消真实异常责任。

### 各用途历史及查询

REAL 活动周期保留必要当前状态、关键判断、原业务事实及恢复依据。

不要求持久保存最近一次完整普通正式判断。

全程序重启后保留可信计算状态、原订单、经济事实及未结责任，按原恢复门等待本人确认新自动运行。

重启后普通打印可以为空；不得为恢复界面而重跑旧轮、补旧交易、补旧 H 或恢复失效 Candidate。

结束 REAL 周期时，按 [REAL 生命周期](../02-SYSTEM.md#real-lifecycle) 可靠封闭对应运行、完成未清责任交接并释放该周期临时打印内容；详细状态及历史按独立安全清理条件删除，保留冻结摘要、必要公共责任、来源授权、防重复与其他运行依据。

N1 唯一真实发送、N2 一次经济应用、N3 来源核清、未决责任及灾后禁写保持。

### Backtest 留存与恢复

Backtest 各独立子运行按原历史时钟、固定配置及独立1s数据集完整执行全部合法正式评估点。

不建立判断打印区域，不生成普通判断或关键事件打印文本，不为其建立打印缓存、专用打印 SSE 消息或普通最新完整判断副本。

仍保留原运行进度、任务状态、取消控制、重要异常、结果、关键正式判断、实际订单、模拟观察、成交、费用及经济依据。

正式轮提交、可信历史进度和检查点须可靠衔接。检查点不能领先于已证明完整的事实集合。

原正式轮成功不代表其 Candidate、订单处理、模拟观察或经济应用已经完成。仍存在实际后续处理责任时，保留原阶段、准确身份及必要依据，不凭最新正式轮成功跳过未完步骤。

检查点落后时，通过可靠历史进度及实际已成事实核对原位置，不能回滚经济账本、重复正式轮、重复模拟成交或经济应用。

重启只在原固定条件、当前状态、实际进度、未完责任及旧执行路径均可信时按原运行接续。

可证未提交且原迟到路径封闭的原历史轮，才允许按原合法历史输入和可信前态重新计算。

证据不足保持原等待核查或受损异常终止合同，不以换运行身份、跳过历史点、重复初始化或重撮合解决。

不因普通判断不保存或不打印而读取未来行情、改变指标起点、减少必要历史计算或改变模拟订单规则。

可靠完成或终结后，仍保存原固定经济结果、必要关键判断及业务历史，不要求保存结束前最后一次完整普通判断。

原回测结果比较及复现冲突规则保持。相同固定条件出现无法解释的不同可信结果时，仍保存原运行、实际结果、固定条件及现有必要差异依据，并限制受影响的比较。

接受普通历史精简后，部分复现冲突不能再逐轮定位最初差异。

重新创建回测任务可在数据及算法仍可用时重新研究策略，但新计算不冒充原历史事实，不构成原任务内重试。

### Shadow 留存、实时顺序与恢复

Shadow 模拟周期独立保存必要当前状态、关键业务历史、原模拟事实及可信实时处理顺序。

普通打印和判断详情释放后，仍须通过可靠时序栅栏及必要实际证据防止已经封闭的历史观察被迟到行情突破。

时序栅栏表达实际合法发生的输入固定、控制或处理边界，不以计划墙钟时间、最大轮次编号或前端打印顺序伪造过去已经封闭。

原成功 HOLD、UNKNOWN、无动作正式轮即使没有形成永久完整判断记录，其已经可靠生效的历史封闭责任仍保留。

失败计算不构造成功轮；原可靠控制或处理事实已经封闭过去时，继续保护该边界。缺证时保持相应受限，不补插旧模拟成交。

全程序重启后的新自动判断、旧订单处理、合法人工操作、正常终止及受损异常终止遵循原合同。

可靠终结后，保留原固定模拟周期结果、配置及应用历史、资金调整、关键判断、重要异常、控制及终态依据。

不要求永久保存模拟周期最后一次完整普通判断，不恢复旧模拟周期临时打印。

### 历史查询与结果展示

原策略管理、不可变应用快照、份额绑定、当前实际状态及必要运行结果查看能力保持。

正式历史查询以已可靠保存的 Candidate、关键业务事件及相关实际依据为主，采用原有界分页及准确对象关联。

不再承诺：

- 任意历史时点的完整普通判断查询。
- 数据库中每个运行的最新完整普通判断副本。
- 全量逐轮指标、信号、机会、P 或 H 历史导出。
- 重启前普通打印的恢复。
- Backtest 或已结束 Shadow 的最后完整普通评估查询。

当前运行状态应从实际 owner 取得。打印区显示旧内容时，保留其原时间和适用运行身份，不冒充当前有效状态。

实际订单、成交、费用、资金、收益及其他经济结果仍由其原权威模块提供。

不为打印或关键事件历史新增第二套业务账本，不建设全局通用历史审计平台。

### 不属于本次精简范围

本节只规定 Strategy 的必要判断留存及临时打印；REAL 已结束周期的安全清理例外遵循 [SYSTEM](../02-SYSTEM.md#retention) 与 P03 交接/清理责任，不能扩展到活动运行或模拟历史。

以下原合同继续保持：

- 真实及模拟订单、实际 Fill、逐项费用、取消及未决责任。
- 实际资产、本金、留存现金盈利、完整交易净收益、双成本、预占及容量。
- Portfolio NAV、净值高点、回撤、真实统计、资金流及原根经济应用。
- Trading 逐秒模拟观察、固定限价、实际执行顺序及必要成交依据。
- Backtest 独立数据集正文、来源、质量、活动引用及删除保护。
- Account 实际来源、覆盖、可靠交付、核清及历史价格证据。
- 全部仍适用的精确计算、安全、原子性、唯一身份、备份及灾后恢复责任。

普通正式判断不持久化，不表示全部逐秒观察记录或其他模块的普通历史也可以删除。

全进程关键临时事件缓存沿 [SYSTEM 留存](../02-SYSTEM.md#retention) 原约 8MiB 待验初值，非每 symbol 独立额度。必要系统诊断不因普通打印精简取消；实际业务查询取 owner 事实。

<a id="api-strategy-history"></a>

### 当前状态、关键历史与打印 REST

路径相对 `/api/strategy/{symbol}/runs/{purpose}/{businessRunId}`。历史查询适用准确保留运行；打印仅 REAL/SHADOW、默认关闭。Backtest 不生成打印文本/缓存/专属 SSE。

| Method / 路径 | 请求 | 响应 |
| --- | --- | --- |
| GET /state | cursor?,limit（份额有界） | StrategyStateView |
| GET /shares/{shareId}/state | 原份额 | ShareStateView |
| GET /history | from?,to?,kind?,shareId?,cursor?,limit | Page<KeyHistorySummary> |
| GET /history/rounds/{roundId} | 原保留轮 | KeyRoundDetail 或实际详情未保留/不可证/清理状态 |
| GET /history/events/{eventId} | 原关键行为 | KeyEventDetail |
| GET /candidates/{candidateId} | 原候选 | CandidateView（历史非许可） |
| POST /print/demands | requestId | PrintDemandView（仅登记临时显示需求） |
| POST /print/demands/{demandId}/release | requestId | {demandId,released} |
| GET /print | demandId,cursor?,limit（有界块） | PrintPage |
| GET /events | cursor?/Last-Event-ID, printDemandId? | [SSE](#sse-strategy)；仅已有需求可取打印 |

StrategyStateView={scope,symbol,control:ControlView,currentSnapshotId?或 fixedConfigRef,progress:{lastProvenBoundary,phase,revision},restrictions[],shares:Page<ShareStateView>,streamCursor}。ShareStateView={shareId,logicalBuyId,sellSnapshotId?或fixedConfigRef,bindingRevision,tracking:{epoch?,activated?,peakH?,basisRef?,freezeReasons[],lastObservation?},stop:{enabled,planId?,S?,W?,L?,planRevision?,triggerId?,validTrigger?,reasons[]},actualBasisRef?,stateReasons[]}；当前 P 若已证、实际时点及原因可读，不持久化普通最新完整判断，不靠显示重算。数量/成本/实际订单/收益由 Portfolio、Trading 页面公开查询组合，不复制为 Strategy 权威。KeyHistorySummary={kind,actualId,scope,symbol,businessAt,roundId?,shareId?,snapshotOrFixedRef?,reason?,revision}；KeyRoundDetail 包含可靠 RoundInput 实际必要证据、完整 decisions、candidateIds 和实际提交依据；KeyEventDetail 包含原实际事件、修订、必要依据及相关身份（无整轮时明确不提供）。不承诺任意普通历史详情；404 不能证明未提交。

PrintDemandView={demandId,scope,symbol,cursor?,active}，仅临时有界、会话及 scope 归属；客户端不能通过 GET/SSE 建立新需求。异常离开按实际活动证据和临时寿命回收，参数工程待验。PrintPage={scope,symbol,blocks:PrintBlock[],nextCursor?,gap:Boolean,streamCursor}；PrintBlock={eventId,revision,category:NEUTRAL/BUY/SELL/RISK/CONTROL,stageLabel,businessAt,observedAt?,lines:String[],actualRef?,summary:Boolean}。完整块淘汰，不作永久打印重放；没有打印需求不持续格式化普通文本。

<a id="sse-strategy"></a>

### SSE 事件与前端状态映射

统一 [SYSTEM SSE](../02-SYSTEM.md#sse-contract)，仅准确 scope/symbol；控制、应用、状态/历史变化只通知已可靠事实，不使用通知作为许可。

| event type | payload | 前端 |
| --- | --- | --- |
| strategy.application.changed | applicationRevision,currentSnapshotId,reboundShareIds（有界，必要时摘要） | GET application/state |
| strategy.control.changed | controlGeneration,revision,changedDirections | GET control |
| strategy.state.changed | stateRevision,affectedShareIds?/scope,reason? | 按需有界读必要状态 |
| strategy.history.changed | round/event/candidate IDs（有界）,revision | GET 原保留详情 |
| strategy.print.block | PrintBlock | 仅已启用 REAL/SHADOW 打印，按原ID/修订去重 |
| strategy.print.gap | reason,availableCursor? | 提示缺口，只读仍在内存块 |
| resetRequired | reason,currentCursor? | 有界 GET 权威状态/当前临时块 |

```text
afterReliableCommit(outcome):
    publish actual revision notifications; no client ACK dependency
    if purpose in REAL/SHADOW and actual print demand:
        format real result/event into bounded complete block
        if oversized: accurate summary + actual retained reference
        append within per-window ~200 lines + global budget
        evict oldest whole blocks; slow consumer -> gap
    else: no ordinary formatting; Backtest no print text/cache/events
```

页面区分原判断/Candidate/订单建立/发送/成交/经济结果标签；异步事件保原时点，不按展示次序改写事实。上翻不强制回底；关闭只释放显示。SSE 断开不启动评估/下载或恢复业务操作；普通打印无持久日志。数据及验收：[关键事件](../03-DATABASE.md#table-strategy-key-event)、[历史验收](../04-DEVELOPMENT.md#verify-strategy-history)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="capabilities"></a>

## 15. 接口速查与共同异常

各功能的接口定义、DTO、调用及事务只在所属章节维护。

| 能力 | 主定义 |
| --- | --- |
| 源配置、复制/比较/删除、组件校验 | [REST/Java](#api-strategy-library) · [配置 DTO](#strategy-config-contract) |
| 应用、改绑及快照 | [REST/Java](#api-strategy-application) |
| 运行/暂停、方向及恢复 | [REST/Java](#api-strategy-control) |
| 组件、算法、机会 | [内部接口](#strategy-config-contract) · [机会](#opportunities) |
| P03 经济/事实依赖 | [输入合同](#java-strategy-economic-input) |
| 正式轮与 Candidate 复核 | [Java](#java-strategy-round) |
| 状态/关键历史/临时打印 | [REST](#api-strategy-history) · [SSE](#sse-strategy) |

| 业务原因 | 处理 |
| --- | --- |
| INVALID_CONFIG / UNSUPPORTED_COMPONENT / NAME_CONFLICT | 字段/节点/版本准确；保编辑及原配置 |
| SCOPE_MISMATCH / RUN_NOT_APPLICABLE / SOURCE_NOT_FOUND | 拒不准确对象或未成立原操作；不越新旧周期 |
| PREVIEW_STALE / REVISION_CONFLICT / SHARE_NOT_ELIGIBLE | 整体拒，重预览/明确确认，不半切 |
| OPERATION_CONFLICT / RESULT_UNKNOWN | 原身份核查，不换键重提 |
| INSUFFICIENT_RANGE / GAP / CALCULATION_ERROR / RESOURCE_LIMIT | 准确 UNKNOWN/受限；不暗缩N/k、降精度、少算对象 |
| ECONOMIC_BASIS_UNPROVEN / H_INCOMPATIBLE | 只限制实际依赖；独立可信 FIXED/止损/人工继续 |
| 可信状态损坏/恢复限制 | 不凭零种子、当前价或旧缓存猜补；封原路径 |
| 会话/显示失败 | 保最后可信时间；不恢复交易许可或触发业务写 |

共同 HTTP 状态、错误格式及会话规则见 [SYSTEM](../02-SYSTEM.md#http-contract)。核心候选数据仅在 [DATABASE](../03-DATABASE.md#strategy-data)；不建独立指标/机会事实、FIXED 锁存、普通全量/最新完整轮、打印数据库或协调服务。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="verification"></a>

## 16. 验收及待验

主定义集中 [DEVELOPMENT](../04-DEVELOPMENT.md#p02-strategy-verification)，全部 NOT_EXECUTED，不重复测试表。

| 功能 | 精确验收 |
| --- | --- |
| 源配置/删除/并发 | [策略库](../04-DEVELOPMENT.md#verify-strategy-library) |
| 快照/改绑/固定配置 | [应用](../04-DEVELOPMENT.md#verify-strategy-application) |
| 控制与恢复 | [控制](../04-DEVELOPMENT.md#verify-strategy-control) |
| 组件/指标/信号/组合 | [信号](../04-DEVELOPMENT.md#verify-strategy-signals) |
| 六机会 | [机会](../04-DEVELOPMENT.md#verify-strategy-opportunity) |
| FIXED/TRAILING/完整经济 | [止盈](../04-DEVELOPMENT.md#verify-strategy-profit) |
| 固定 S/接管 | [止损](../04-DEVELOPMENT.md#verify-strategy-stop) |
| 正式轮/原键/未知 | [正式轮](../04-DEVELOPMENT.md#verify-strategy-round) |
| 留存、打印、模拟隔离 | [历史](../04-DEVELOPMENT.md#verify-strategy-history) |

保留原 P01 NOTE、R01～R10 全部适用技术待验、原52项编号 NOTE、V-01～V-20、X-01～X-31，尤其 R04/R05/R07/R08/R09、F01、F02、F05-N04/N07/N08、P02-PRE-N01～N06。P03 完整经济、执行、原 H 转换、条件字段及原根，P04 固定配置/时钟/可信恢复及模拟整体留存责任不关闭。真实 PostgreSQL 原子性/并发、新 RC 视图、逐写点/COMMIT/进程故障、真实来源、资源和精确整链均未验证；不以手拼 DTO、H2/Mock 或文档算例冒称整链通过。

[本模块目录](#overview) · [总目录](../01-INDEX.md)
