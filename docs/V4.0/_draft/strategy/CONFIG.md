# Strategy / CONFIG — 策略库与统一配置

> S01 功能级重编稿 · 未开发、未独立审核/Human 验收。正式素材：`201a8e8773e10e83506f9b994025412e6e71b888`；本批基线：`eac0f34a763c8aab607a249aaa88f871f7f1ec44`。继承 R02/R04/R05/R08/R09/R10、P01 及 [WORKFLOW] 中已确认 IND/SIG 命名，不改变业务决议。

<a id="functions"></a>
## 功能目录

REST 前缀：`/api/strategy/{symbol}`。

| 功能 | Method / 入口 |
| --- | --- |
| [ST-01 查询策略列表](#st-01) | GET `/configs` |
| [ST-02 查询策略详情](#st-02) | GET `/configs/{strategyId}` |
| [ST-03 创建策略](#st-03) | POST `/configs/create` |
| [ST-04 保存策略](#st-04) | POST `/configs/{strategyId}/save` |
| [ST-05 删除影响预览](#st-05) | POST `/configs/{strategyId}/delete-preview` |
| [ST-06 确认永久删除](#st-06) | POST `/configs/{strategyId}/delete` |
| [ST-07 查询组件定义](#st-07) | GET `/components` |
| [ST-08 查询原源配置操作结果](#st-08) | GET `/operations/{operationId}` |
| [ST-09 复制为新策略](#st-09) | ST-02 / ST-03；固定配置按其owner详情读取 |
| [ST-10 并排比较](#st-10) | 两次 ST-02，前端只读比较 |

八个HTTP入口，另两项为复用现有入口的完整用户功能，不增加 copy/compare/validate HTTP。统一配置与校验由 [ST-03](#validation) 定义，组件描述及内部注册由 [ST-07](#component-registry) 定义，实际计算由后续 BUY/TAKE-PROFIT/STOP-LOSS 承接。

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 策略归属 | 一个 Strategy 模块和统一源表；每个规范化 symbol 独立策略库，REAL/BACKTEST/SHADOW 共用同币种源配置，不为用途建档案。工作窗口固定交易对，不再选择币种/用途。核 [R10-A01][a01] 的实际 Binance Spot USDT 交易对身份，排除BNBUSDT策略、杠杆/合约；不逐键请求、不建币种平台。既有下架/暂停币种的原配置仍可管理，实际新运行及交易另核准入。 |
| 访问 | [SYSTEM 安全][security]、[HTTP][http]；GET/HEAD允许合法缺Origin，明确跨源拒；POST精确Host/Origin、JSON、CSRF及有效本人会话。源操作无 RunScope；固定配置/运行对象仍按实际symbol+purpose+businessRunId校验，不能借复制/列表跨币种。 |
| 类型与错误 | Id/Revision/Cursor不透明；Decimal/IntegerText无损字符串；Page、Reason、OperationView、错误体复用共同协议。400结构错误、401/403安全/归属拒绝、404当前对象不可取、409原键/修订/名称/预览冲突、422参数及联合约束拒绝、429/503实际资源/存储受限。传输失败不证明业务失败。 |
| 编辑边界 | 创建/保存/复制/删除仅管理源配置；不需要活动REAL、资金、私有Key或行情就绪。不建持久草稿、档案启禁用、归档/恢复、回收站、版本树、导入导出、标签/评级/晋升平台。取消编辑只丢本地未保存输入。 |
| 读取及依赖 | GET/HEAD只读，无行情/私有外部获取、业务写、自动判断或操作恢复写；每资源一个GET在途、有限探测/退避，保最后可信结果及读取时点。Strategy仅按允许方向使用 Market/Portfolio 公开能力；不查询 Trading/Backtest/Shadow/Account 私表，不增加反向依赖。 |
| 运行隔离 | 已应用/固定内容独立于源；普通编辑不暂停运行，不改快照、持仓绑定、Candidate、原请求/订单、经济、连续状态、H、止损、机会计数、自动许可。只有原明确运行应用及确认/恢复合同才能改变适用配置。 |
| 数据与资源 | [DATABASE][db-config] 为表结构唯一主定义；源-only操作只取原操作及必要源/名称/复制固定内容资源（[资源顺序][source-order]），不进入REAL_WRITE_INTERLOCK、不持源锁反取运行资源、不在事务内联网/等待用户/大计算。配置解析、列表、描述及引用视图均有界；资源不足不暗减合法参数/树结构。 |

所有用例 `NOT_EXECUTED`。以下为设计级字段与签名，真实 PostgreSQL、Unicode/SQL、并发/恢复、组件与UI精度仍待验。

---

<a id="st-01"></a>
## ST-01 查询策略列表

**GET `/configs`** — 当前交易对的策略管理区域、策略选择器及应用前的已有源配置查询。

### 请求 / 响应

| 参数 | 类型 / 规则 |
| --- | --- |
| q | String?；可选名称搜索，按实际有限资源执行；仅过滤本symbol现存源，空值无筛选。 |
| cursor | Cursor?；绑定symbol、筛选、排序及实际读边界；失效409重读，不拼不一致页面。 |
| limit | Integer，默认100，1～100（共同初值待验）；不以返回数量推断总数/引用数。 |

**Page<ConfigSummary>**：items、nextCursor?、revision?（按共同 Page）。默认以确定性 nameKey、strategyId 作稳定排序；q 可按名称确定性子串匹配，使用与名称比较相同的 trim/ASCII折叠口径，不构建模糊搜索平台；查询条件超实际资源明确受限，不截断后换义。

<a id="config-summary"></a>
| ConfigSummary 字段 | 含义 |
| --- | --- |
| strategyId, symbol, revision | 原源身份、不可变归属、已保存修订。 |
| readAt:TimeUs | 本次实际可信读取时点；不代表各owner引用同时刻一致，未核范围仍显式标识。 |
| name, description? | 已保存显示名/说明；不返回持久草稿。 |
| compatible:Boolean?, compatibilityReasons:Reason[] | 当前程序是否支持原已保存配置语义；未知为空并附实际原因，不把存储故障当算法不支持，不授运行资格。 |
| actualUse:UseView | 已知实际引用与完整性，不保存独立“使用中”状态。 |
| snapshotCount:IntegerText?, snapshotCountReason?:Reason | 按准确symbol+sourceStrategyId统计实际现存 REAL/Shadow 应用快照，含仅历史使用；未知为空附原因，不含Backtest固定配置、不按名称累计。 |

<a id="use-view"></a>
**UseView**：{known:Boolean, applicableRefs:UseRef[], reason?:Reason}。UseRef={symbol,scope:RunScope?,kind:CURRENT_APPLICATION/OLD_SHARE/OPEN_RESPONSIBILITY/FIXED_TASK/HISTORY,objectId?:Id,count?:IntegerText,state?,basisRevision?:Revision}；按实际owner证据表达准确引用或有证同类汇总，不强制每个历史对象逐条返回，不伪造scope或计数。reason 标实际未核范围（可用共同affectedPaths），已知项保实际身份及必要状态/来源修订。known 表示本次需说明的实际引用覆盖完整且可证；false 可以保已证部分，并明确未核范围。无已知引用不能推断无实际引用。数组有界，必要大范围统计采用准确聚合摘要、原查询入口；不截取少量后声称完整。未编制的 P03/P04 入口不视为已存在。

### 处理与数据

1. 校验本symbol及当前会话，SELECT [strategy_config][db-config] 准确现存行（仅所需字段及必要兼容检查），按原页稳定排序；不将应用快照或已删除源并入策略库。
2. 读取原配置格式/实际组件版本判断兼容性，复用 [统一校验](#validation) 的纯验证及版本解析；合法但暂不支持的已保存配置正常可列，不自动删/迁移。没有可靠兼容读取则如实限制。
3. 对本页源身份，按 [strategy_snapshot][db-snapshot] 的 (symbol,source_strategy_id) 统计实际现存快照；结合 Strategy 自有 runtime/share 等原实际关联，及允许方向的必要公开事实读取，组织 actualUse。可按本页ID有界批查，避免每行全历史扫描。不读其他owner私表。
4. 外部用途的引用通过其owner公开只读视图或页面组合补足（P03/P04），无法可靠取全则 known=false；页面组合不得改变服务器权威原结果或跨币种。只作影响说明，不授删除/应用许可。列表快照计数只使用自身可靠实际数据，不因外部引用未知虚构0。
5. DB读取失败保最后可信画面及实际时点、标当前未核；无法取得权威源列表则503，独立已知部分可用时按实际字段附原因。查询不登记业务操作。

**页面：** 策略管理列表仅现存源，显示名称、说明、兼容性、实际使用及现存快照数；点击数量进入对应源身份的快照只读范围（后续 APPLICATION；不按名称合并）。应用快照另一个轻量区域，不在本批新增查询实现。没有策略可直接创建，不因当前运行不存在拒空列表。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-01-T01 · V-01/18 / X-13 | BTCUSDT/ETHUSDT同名源、三用途引用、无活动REAL、筛选/分页 | 本币种一份共享库；跨用途无独立档案；准确页边界，错归属拒；读写/外部取数新增0。 |
| ST-01-T02 · V-01/13/15 / X-13 | 两个同名不同历史来源ID、现存2份应用快照及3个回测固定配置、源已删除 | 列表现存源，快照数按源ID为2，Backtest不计；删除源不出现在列表，历史快照仍按其owner可读。 |
| ST-01-T03 · V-01/18 | 实际引用部分未知、快照统计读取失败、旧算法不支持、cursor失效 | 明确known=false/原因及未知计数，不显示无引用或0；旧配置可见但不兼容；有界重读不触发恢复写。 |

---

<a id="st-02"></a>
## ST-02 查询策略详情

**GET `/configs/{strategyId}`** — 打开已保存配置、准备编辑、复制、比较及合法应用前源详情。

| 请求 / 响应 | 合同 |
| --- | --- |
| 请求 | strategyId 路径必填；核准确symbol、原ID，不接受名称代ID。 |
| ConfigDetail | ConfigSummary + {config:StrategyConfig, formatVersion, algorithmVersions}；实际已保存完整配置及版本。formatVersion 与内嵌格式一致；algorithmVersions 为从实际配置递归提取的 {componentId,algorithmVersion}[] 去重版本对（支持同一组件不同版本实例，不用单值map覆盖旧版本）。 |

**处理及数据：** 在可靠只读源视图读取原 `strategy_config` 行、revision、完整 config；与 ST-01 同法检查实际兼容/引用状态。读取原已保存的配置内容，不返回最新算法自动改写后的内容。失去支持的旧配置保实际原字段、版本与准确原因，可打开供本人调整或删除；损坏/缺失明确受限，不假造默认合法配置。404 不存在的源不得从历史快照反向构造为可编辑源。已可靠存在的固定配置详情由对应owner提供，本接口不代替 APPLICATION 或 Backtest 详情。

页面编辑器持有读取 revision 和独立本地表单。刷新/选择另一源不自动覆盖未保存编辑；本人明确取消/重新加载后采用对应新读值。比较必须用已保存详情，不能用本地草稿。无外部调用、运行状态改变、快照创建或持久写入。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-02-T01 · V-01/18 / X-13 | 读取准确源、跨symbol ID、原ID已删同名重建、编辑期间新修订 | 返回原实际ID/revision/config；错归属拒；删除404不替换成同名新ID；保未保存表单。 |
| ST-02-T02 · V-01/02 | 原合法不支持版本，同一组件多版本实例、内容损坏或读取失败 | 保原实际内容和版本，不自动改/重算；准确兼容原因及独立版本对，不让不可信配置冒充合法。 |

---

<a id="st-03"></a>
## ST-03 创建策略

**POST `/configs/create`** — 新建独立源策略，也用于普通复制和从固定配置复制的最终保存。一次提交完整合法配置，不先建空记录或持久草稿。

### 请求 / 响应

| 字段 | 类型 / 约束 |
| --- | --- |
| operationId | Id，必填，稳定原命令键；同键同内容按原结果，异内容冲突。 |
| name | String，必填，按 [名称规则](#name-key)。 |
| description | String?；省略/空为无说明，≤2000 Unicode码点。 |
| config | StrategyConfig，必填，按 [统一结构](#strategy-config)。 |
| copySource | CopySource?；普通新建不传，明确从源/应用快照复制时绑定实际身份，见 [ST-09](#st-09)。 |

<a id="write-result"></a>
响应复用 OperationView：data 为本次实际 ConfigWriteResult={strategyId,symbol,revision,detail?:ConfigDetail,detailUnavailableReason?:Reason}。可靠创建/保存后初次可返回原修订实际详情（detail中的引用/兼容状态按其实际读取时点标明；读后并发改变不影响原结果）；已知原结果的查询/重复请求若该修订已被改写或删除，仍返回准确原ID、修订及原结果，detail省略并给 DETAIL_UNAVAILABLE 等实际原因，不伪造旧完整详情、不拿当前源详情充原回执。沿共同 OperationView 的 APPLIED/NO_CHANGE/REJECTED/PENDING/RESULT_UNKNOWN 和 resultKnown；202待核。该结果是源配置保存，不是应用许可。只保存必要可靠回执，不因响应格式建立永久源配置版本库。

### 处理与事务

1. 核共用访问、请求结构与原 operationId。先查准确原结果/内容（[ST-08](#operation-recovery)）；可靠同键复用，不因源后来删除、当前组件变化或重名而把原成功变失败。仅新命令执行后续校验。
2. 规范化 name/nameKey、完整解析 config、执行唯一权威校验；普通新建不取行情/资金/账户。copySource 按 ST-09 核实际同symbol、固定身份/修订及本次内容；复制后允许本人明确修改参数，按当前合法性保存，不能复制运行状态。
3. 在短本地事务中按原操作及必要源/名称资源保护，重核当前注册/格式及准确原复制源、原内容/修订，原子检查唯一 `(symbol,name_key)`。若需源引用与目标资源集合变化，先退出重取；不持源锁获取前序运行资源。创建新稳定 strategyId、初始 revision=1（候选技术初值），INSERT 实际合法完整内容。名称竞争由真实唯一约束裁决，不用预查询代原子性。
4. 同事务写必要 [strategy_operation][db-operation] 原内容身份及可靠回执。只有可靠提交后返回 APPLIED；失败/未知按 ST-08 处理。已证未生效才返回拒绝，保原输入。不新增草稿、快照、运行、交易、普通行情需求或私有调用。

**数据：** INSERT strategy_config 的 strategy_id、symbol、name、name_key、description、config、format_version、revision；operation 表按准确原键、target、symbol、expected_revision（copySource 等适用）、content_identity、receipt。purpose/business_run_id 对源操作为空；原复制来源身份在实际命令依据内，不创建新策略的持续来源关系。事务中不调用其他模块写入。

<a id="validation"></a>
### 唯一配置合法性校验

ST-03/04 共用纯校验能力，ST-07 提供相同注册描述供前端提示，未来 S02 固定源配置、Backtest/Shadow 固定创建复用同一校验。取消原独立 POST /configs/validate，但不取消权威检查。以下不包含运行适用性判断。

<a id="name-key"></a>
**名称规范化**

原输入先核有效Unicode字符串、单行（拒 CR/LF/VT/FF/NEL/LS/PS），再 trim，禁止通过 trim 隐藏多行。trim 只使用 Unicode White_Space 集合：U+0009～000D、0020、0085、00A0、1680、2000～200A、2028、2029、202F、205F、3000。对 trim 后有效Unicode码点计数1～80，说明0～2000码点（不擅自将名称单行限制套说明）。实际数据库/编码不能无损表示的内容明确报表示受限（如 PostgreSQL text 无法保存 U+0000 的实际边界待实施核验），不静默替换字符或扩张名称等价规则。保留显示大小写和内部空格，nameKey 只把 ASCII A～Z 折叠为 a～z，不做全局casefold、NFC/NFKC、内部空格合并或数据库默认locale等价。名称唯一按同symbol+确定性nameKey；不同symbol可同名；改名/删除释放旧名称但原ID不复用。真实Unicode/SQL比较和原子约束待验。

```text
nameKey(raw):
    reject invalid Unicode or any newline before trim
    name = trim_exact_White_Space(raw)
    require 1 <= codePointCount(name) <= 80
    key = fold_ASCII_A_Z_only(name)
    return name, key
```

<a id="strategy-config"></a>
**StrategyConfig（源、应用快照、Backtest固定配置共用）**

| 字段 | 类型 / 约束 |
| --- | --- |
| formatVersion | Revision，当前候选 strategy-config-r01；与实际 schema 一致。仅以新命名作为本次未开发稿的初始正式候选，不为原试编旧编号实现兼容别名。真实既有数据若发现则按R04核兼容。 |
| signalGroup | SignalGroup，必填；根组及最多一层子组。 |
| opportunities | OpportunityRule[]，必填，可空；六类每类最多一条。 |
| takeProfit | ProfitConfig，必填，FIXED/TRAILING互斥。 |
| stopLoss | StopConfig，必填，新建默认关闭。 |

上述只含业务配置，不含 symbol/purpose/runId、name、sourceId、应用快照、实时控制、H、资金、真实成交/计数、账户信息或运行时算法状态。源/固定 owner 外层持身份与版本。新建/编辑拒未知业务字段、重复JSON键、非法类型及互斥分支混用；配置序列化不得因JS Number/JSONB默认数值、物理整数溢出而丢精度。formatVersion 变化与算法语义版本分开。

<a id="signal-config"></a>
**信号组与五组件参数**

| 对象 / 字段 | 必填及规则 |
| --- | --- |
| SignalGroup | groupId:Id, operator:AND/OR/WEIGHTED, thresholdPercent:Decimal?（WEIGHTED必有）, members:(SignalItem/ChildGroup)[]；根无 enabled/父权重。 |
| ChildGroup | groupId, operator, thresholdPercent?, members:SignalItem[], enabled:Boolean, weightPercent:Decimal?（作为活动WEIGHTED父成员必有）；只允许根直接子组。 |
| SignalItem | itemId:Id, enabled:Boolean, weightPercent:Decimal?（活动WEIGHTED父成员必有）, componentId, algorithmVersion, position:Position, params。 |
| Position | kind:FORMING/CLOSED_OFFSET；FORMING不传k，CLOSED_OFFSET 必有 k:IntegerText≥0；按准确15m时间网格，不以实际行数偏移。 |
| SIG-01 MA_ABOVE | algorithmVersion=ma-above-r01；params={short:MAConfig,long:MAConfig}；两条独立MA，可四种EMA/SMA组合，同一信号位置。 |
| MAConfig | kind:EMA/SMA（即IND-01/02的 componentId）, algorithmVersion 对应实际指标，n:IntegerText≥1，field:OPEN/HIGH/LOW/CLOSE，缺省CLOSE。 |
| SIG-02 PRICE_ABOVE_PREV_CLOSE | algorithmVersion=price-above-prev-close-r01；params={}，准确前一完成根，无额外阈值。 |
| SIG-03 TAKER_BUY_QUOTE_RATIO | algorithmVersion=taker-buy-quote-ratio-r01；params={thresholdPercent:Decimal}，0≤值≤100。 |

code/displayName 由 ST-07 注册描述提供，不作为策略业务字段。EMA/SMA 参数继续使用原 kind 语义，解析至同注册标识，不建第二种指标ID；同一组件多次实例使用独立 itemId/参数/位置/权重。itemId 和 groupId 在该配置树内分别唯一且不可共享可变节点；路径按真实节点身份定位。根与任一活动子组必须有至少一个活动成员；最多两层条件组，不限制合法并列子组/叶数，不把机会限制、叶节点算成第三层。禁第三层、环形/复用对象、重复身份、NOT/反向信号、自定义表达式。

活动成员为 enabled=true 且祖先活动；WEIGHTED 对该组每个直接活动成员权重>0，精确合计100，thresholdPercent 在 (0,100]。子组先计算三态，再以本组作为父成员贡献其自身权重；不按子组叶权重替代父权重。停用项不参加有效权重合计和实际计算；原结构、字段、已提供参数及组件/版本仍严格校验。非活动子组不要求活动成员总权重合计或非空；其内部结构仍限层数，若重新启用必须重新校验整树。非WEIGHTED组自身不使用thresholdPercent，其直接成员不使用weightPercent（该组作为父WEIGHTED成员的自身weightPercent仍按父规则）。切换组逻辑的编辑器提交对应逻辑字段；WEIGHTED父的停用成员可保合法未参与权重，重新启用重新验证。无适用意义的互斥字段拒绝，不自动重配/归一化、裁剪节点或合并重复实例。必要默认仅在原确认允许的字段填入（如field=CLOSE），不得自动替换未知版本或错误值。

<a id="opportunity-config"></a>
**六项买入机会**

| kind / 中文名 | params |
| --- | --- |
| COOLDOWN 冷却 | durationSeconds:Decimal>0 |
| BAR_INTERVAL K线间隔 | bars:IntegerText≥1 |
| CURRENT_BUCKET_MAX 当前桶次数 | max:IntegerText≥1 |
| ROLLING_MAX 滚动时间次数 | minutes:Decimal>0, max:IntegerText≥1 |
| MIN_PRICE_GAP 最小价格间隔 | gap:Decimal>0（USDT/当前基础资产） |
| NEARBY_MAX 附近数量 | radius:Decimal≥0（USDT/当前基础资产）, max:IntegerText≥1 |

OpportunityRule={kind,enabled:Boolean,params}；每类至多一项，未配置或未启用不参加；已配置规则的字段、类型及合法参数仍校验，空数组仅表示无额外机会门槛，所有共同保护保持。时间量转换为UTC微秒须准确可表示（seconds×1000000、minutes×60000000），不隐式取整。真实资源或表示上限导致不能处理时返回准确受限，不修改合法 N/k/周期/数值。具体六机会算法、原事实去重及全部启用项 AND 见 [原机会设计][opportunities]，S04展开；不在保存时查询实际 pending、VWAP、资金或判断次数。

<a id="exit-config"></a>
**止盈与止损配置**

| 分支 | 必填字段及合法性 |
| --- | --- |
| FIXED | {mode:FIXED,unit:USDT/PERCENT,target:Decimal>0}；R09只保留 T，无独立F、激活、回吐或H参数；百分比无新增上限。 |
| TRAILING | {mode:TRAILING,unit:USDT/PERCENT,activation:Decimal,floor:Decimal,drawdown:{kind:AMOUNT/RATE,value:Decimal}}；同unit，0<floor<activation；AMOUNT为USDT正金额（与A/F单位独立），RATE 为人类百分数0<value<100。两种回吐二选一；不得混用。 |
| StopConfig | {enabled:Boolean,unit?:USDT/PERCENT,loss?:Decimal}；新建默认false；开启时 unit/loss 必有、loss>0，PERCENT 还须loss<100。不以负数表达亏损；关闭不参与判断或生成计划。关闭时允许不传unit/loss；若保留原已填合法阈值供日后启用，二者同时提供且仍核合法，不视为已启用；不新增隐藏默认阈值。 |

金额/百分比只保存原用户值和明确单位，不预存当前持仓换算结果。人类百分数 1 表示1%，运行算法对需要比例的字段精确除100一次；权重和 SIG-03 thresholdPercent 直接0..100比较，不再除100；读取不往返重复转换。C/B、完整经济、T/A/F/D/L/S/H、价格反算及真实费用由后续功能与Portfolio/Trading承接。不能因为某个实际份额成本太低、动态filters、无合格价格等运行条件而拒绝合法源配置，不将 R05 的执行保护当隐藏固定止盈 F。不把默认评估间隔、资本B、目标组数等实际运行设置混入 StrategyConfig。

<a id="validation-api"></a>
**校验输出与顺序**

ValidationView={valid:Boolean,issues:[{fieldPath,itemId?,groupId?,code,message?}],reasons?:Reason[]}；具体错误复用共同 Reason 口径，可返回实际已识别多项问题、有界错误明细和明确剩余受限原因。fieldPath 指原提交路径，节点ID仅当合法可识别；无错误才 valid=true。名称及说明检查由同一源写入服务调用；validate(StrategyConfig) 纯配置校验也供固定调用。资源不足、解析/注册不可读等未证合法应返回明确限制/错误，不将未完成检查标valid或存入非法记录。

```text
validateConfig(raw):
    parse exact typed JSON; verify format, fields, ids, allowed variants
    resolve every componentId+algorithmVersion (also disabled structural/version)
    validate position + component parameters using registered pure validators
    check tree depth/identity + active groups and exact weighted constraints
    check six opportunity kinds/params, then exit variants and units
    return actual validated immutable config + version pairs, or exact issues
```

兼容性与本次合法性同源但不同用途：读旧源时保原实际值/版本，不支持的原合法配置标不兼容；新建/保存必须通过当前合法性，允许本人修改原配置后保存或直接删除，不自动换新版、删失效项或伪造兼容。若只有名称改动但原完整配置已不兼容，也须先通过同一保存校验；不是重新授权该旧算法。实际运行依赖失效只限制依赖动作，旧历史保真实语义，不因买入不兼容一律阻断独立可信旧仓退出。S02/P04 固定原合法配置必须在原实际确认事务中核准确源修订，不能因只读校验成功就冒称已固定。

示例请求（合成；使用已确认新命名，7/25仅示例）：

```json
{
  "operationId":"op-create-1",
  "name":"趋势策略 A",
  "description":"",
  "config":{
    "formatVersion":"strategy-config-r01",
    "signalGroup":{"groupId":"g1","operator":"AND","members":[
      {"itemId":"i1","enabled":true,"componentId":"MA_ABOVE",
       "algorithmVersion":"ma-above-r01","position":{"kind":"FORMING"},
       "params":{"short":{"kind":"EMA","algorithmVersion":"ema-r01","n":"7","field":"CLOSE"},
                 "long":{"kind":"SMA","algorithmVersion":"sma-r01","n":"25","field":"CLOSE"}}}
    ]},
    "opportunities":[],
    "takeProfit":{"mode":"FIXED","unit":"USDT","target":"10"},
    "stopLoss":{"enabled":false}
  }
}
```

422时返回精确字段/节点及原因（如 INVALID_PARAMETER、UNSUPPORTED_COMPONENT_VERSION、WEIGHT_SUM_INVALID），保未保存输入及原已存内容；409名称冲突不自动加后缀。前端基于描述做即时提示，不另请求 validate HTTP；服务端仍是最终权威。创建成功后刷新列表或进入原ID详情，不能自动应用或开始运行。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-03-T01 · V-01 / X-13 | trim后1/80/81码点（含补充平面字符）、说明2000/2001、空白、多行含首尾CR/NEL/LS、无效Unicode | 准确码点边界，先拒换行再trim；说明按原长度；非法拒、字段定位、保输入，快照0。 |
| ST-03-T02 · V-01 / X-13 | 同symbol Alpha/alpha、Ä/ä、é与e+组合音标、内部一/两空格、跨symbol同名；真实PG并发INSERT | ASCII折叠同名冲突，其余不擅合并；跨symbol同名可；真实原子唯一，不自动后缀。 |
| ST-03-T03 · V-01/02/04 | 示例配置，EMA/SMA四组合、未知信号/版本、未启用非法组件、负N/k、字段错误、旧S01作为新标识 | 只有实际已注册语义及合法完整结构可存；不静默迁移、不改参数、停用不绕结构/版本。 |
| ST-03-T04 · V-01/03 / X-06 | 根/多个子组、第三层、重复ID、活动空组、重复实例独立、活动WEIGHTED 60+40/99.99/100.01、阈值0/100、停用权重 | 两层/独立节点、活动组精确权重及阈值核对；不自动调权或合并，不以停用节点凑100；无固定产品叶数上限。 |
| ST-03-T05 · V-01/03 / X-13 | 六类参数边界、重复kind、滚动/冷却不可无损转换微秒、gap=0、radius=0、空机会 | 原合法边界保持，重复/错误拒，不隐式取整，空机会不解除共同保护；不查运行事实。 |
| ST-03-T06 · V-01/10 / R09 NOTE-04 | FIXED T>0/旧F/混入TRAILING字段；TRAILING F=A/0/F<A，回吐RATE 0/100、AMOUNT正值；止损loss负/0/100% | 只接受相应合法分支，FIXED无F、不限正收益率上界，保TRAILING独立回吐及止损默认关闭；单位明确不重复除100。 |
| ST-03-T07 · V-01/18 | 资金/账户/行情均未就绪；重复原键、ACK丢失、事务写回执失败 | 合法配置仍可可靠存；原效果及回执同事务，原同键复用/异内容冲突；未知核原操作；不应用/创建运行/下单。 |
| ST-03-T08 · V-01/02/04 | 长Decimal、N/k大整数、JSON重复键/未知业务字段、解析/资源不足 | 无损合法表示，真实资源受限明确拒/等待，不截断/舍入、不把未完验证当合法；不接收运行状态或描述编号作配置主键。 |

---

<a id="st-04"></a>
## ST-04 保存策略

**POST `/configs/{strategyId}/save`** — 保存现有源的完整合法名称、说明及业务配置。当前 REAL/Shadow 使用该源时仍可直接编辑。

| 请求 / 响应 | 合同 |
| --- | --- |
| 请求 | strategyId 路径；operationId、expectedRevision、name、config 必填；description?（省略为空说明）；完整替换不是PATCH。copySource不用于保存。 |
| 响应 | [ConfigWriteResult](#write-result) 经 OperationView；APPLIED 可靠变更或 NO_CHANGE 同值且原身份/修订有效，未知202。 |

处理复用 ST-03 名称与配置校验、ST-08 原操作保护。先核原可靠回执，再在门外校验新提交；原操作及准确源/名称资源排他下，以新 READ COMMITTED 核真实存在、symbol、expectedRevision 与实际合法性/注册版本。只 UPDATE 原ID+symbol+revision，零更新行需核真实冲突/删除，不用 upsert；同名并发检查用唯一约束。规范化后的实际名称/说明/完整配置相同才可靠 NO_CHANGE，不产生新revision；任一实际保存字段改变（含名称、说明）推进源 revision（C类技术口径，不改变运行内容）。配置语义比较用精确类型/值及实际树结构，不能因hash碰撞或名称相同误判；不擅改用户节点顺序。源 revision 是保存并发依据，算法版本不是它；仅名称/说明变化是否构成后续应用效果由 S02 按 R08 原应用语义核定，不由 save 自动生成快照。

同事务写 `strategy_config` 的 name/name_key/description/config/format_version/revision 与原 `strategy_operation` 必要可靠结果，NO_CHANGE 也须核原可靠结果。失败保原已保存行与未保存输入；旧修订409，非法422，准确源不存在拒；响应丢失不使用新键盲提交。已保存旧不兼容配置按 ST-03 处理，不绕过校验做部分保存。

**运行及并发：** 修改源不取REAL门、不改当前应用；与新应用、固定任务/Shadow创建、复制及删除同准确源资源竞争（[共同源顺序][source-order]）。已可靠固定内容不读最新源替代；固定前源修订发生变化，原确认需重新核查。后续 S02 的 [原快照设计][snapshots]、P04 的实际创建固定合同负责原事务，不能先 readConfig 再晚些时候无锁保存固定依据。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-04-T01 · V-01/04/13/15 / X-02/13 | 活动REAL/Shadow源保存改名及参数、Backtest已排队、旧仓/未结单 | 只改源revision/配置，快照新增0；原运行、固定条件、订单、H、控制、计数均不变，不暂停或发撤。 |
| ST-04-T02 · V-01 / X-13 | 同值保存、仅说明/名称变更、旧revision、同名并发改名 | 可靠无变化不推进；实际源变更推进，旧修订拒，名称唯一；不据名称判断运行身份。 |
| ST-04-T03 · V-01/15 / X-13 | 删除先完成后迟到保存；应用先固定或保存先改变修订；原提交ACK丢失 | 不upsert复活，固定先行独立、旧确认需重核；查原键真实结果不因后来目标变化误报失败。 |
| ST-04-T04 · V-01/02/18 | 非法配置、旧版本无法支持、本人编辑中冲突/读取失败 | 拒保存，保持旧行及输入、准确原因；不自动换版、合并覆盖或恢复业务。 |

---

<a id="st-05"></a>
## ST-05 删除影响预览

**POST `/configs/{strategyId}/delete-preview`** — 本人选择删除源策略时获取准确影响及本次确认依据；不是删除或暂停操作。

| 字段 | 类型 / 约束 |
| --- | --- |
| expectedRevision | Revision，必填，当前已读源修订；路径strategyId及symbol准确。 |
| DeletePreview | {strategyId,symbol,name,revision,actualUse:UseView,snapshotCount?:IntegerText,snapshotCountReason?:Reason,previewBasis,confirmable:Boolean,warning,restrictions:Reason[]}；原准确来源及实际影响，warning 必须明确“删除源策略不停止正在进行的自动交易”。 |

### 处理

1. 核同源会话/POST保护及准确源、实际revision；读取源详情、[ST-01](#use-view) 真实引用及快照数。引用包含现存应用、旧仓/未结责任、已固定模拟任务等实际已证范围；引用未知明确显示部分已知与未核范围，不把未知列为无引用或0。
2. 生成有界只读确认依据 previewBasis（服务器临时不可变引用或可验证摘要，绑定动作、symbol、strategyId、revision、有效会话/期限、实际影响集合及已知/未知证明状态、准确确认正文）。不持数据库锁等待本人，不建持久预览表。
3. 活动引用或无法可靠取全引用**不是独立阻断条件**。能核准确源、修订、本人确认依据及可靠操作条件时，仍可 confirmable=true，明确显示实际未核影响；不能以虚假无引用作确认。源/预览本身不可靠或必要操作保护无法满足才不可确认。
4. 返回一次明确确认所需内容。本人取消不写任何配置；过期、丢失、实际源或影响实质变化重新预览。源-only删除不需要获得当前运行暂停授权、不进行外部订单查询或写入。原其他运行/固定对象不受删除动作影响。

**跨owner影响组织：** 本模块只权威说明自身可靠关联及允许方向的公开事实；其他owner通过原只读页面组合补充（P03/P04）。不可证明完整性时按未知确认，不把浏览器提供的引用列表当权威。确认时以同一服务器可核依据重新判实际影响；如某外部引用不能可靠纳入确认重核，预览必须明确该范围未知，不能伪称已完整核对。此边界不引入跨owner引用注册或全局锁。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-05-T01 · V-01/13/15 / X-13 | 源被活动REAL/Shadow、旧仓、订单、回测固定引用；另一来源范围无法查全 | 显示已证引用、未知范围、不会停自动交易警告；活动/未知不独立禁删；无运行、订单或源写入。 |
| ST-05-T02 · V-01/18 | 错symbol/revision/session，预览过期/丢失、伪造影响列表、本人取消 | 未授权拒，准确原确认依据可核，取消不持久化草稿或执行删除；无反向私表访问。 |

---

<a id="st-06"></a>
## ST-06 确认永久删除

**POST `/configs/{strategyId}/delete`** — 本人完成 ST-05 一次明确确认后永久移除准确源配置。保留活动运行及原固定历史。

### 请求 / 响应

| 字段 | 类型 / 约束 |
| --- | --- |
| operationId | Id，必填；原删除命令稳定身份。 |
| expectedRevision | Revision，必填，与已确认源修订一致。 |
| previewBasis | 必填，ST-05 的准确已确认影响依据，绑定原对象、会话、修订及实际影响。 |
| OperationView.data | {strategyId,symbol,deletedRevision,deleted:Boolean}（可靠原成功时）；原回执不是当前名称占用或运行状态。 |

### 处理顺序及事务

| 顺序 | 处理 |
| --- | --- |
| 1. 原操作 | 先核安全/原归属及 operationId、固定内容。原已可靠成功时返回原回执，即使旧源已不在或预览已过期；同键异内容409。未知沿 ST-08，不新建删除动作。 |
| 2. 新确认 | 验原previewBasis、有效会话及期限、准确symbol/源/修订、实际影响及确认正文。以 ST-05 的真实已知/未知语义重核；原影响实质变化（含新可靠引用、已知与未知状态变化）409重新预览；未知本身不禁删。 |
| 3. 资源 | 门外准备必要影响依据；取原操作排他，再同准确源/名称资源保护，等待原竞争事务结束，用新 READ COMMITTED 核存在/修订及适用确认依据。新固定配置与源删除用同一源排他；对自身引用及可核的实际影响修订重核，外部不可可靠重核范围必须在预览中真实未知。资源集合变化退出重取；不持源锁再取前序运行/经济锁。 |
| 4. 可靠删除 | 同事务 DELETE 准确 `strategy_config` 的原ID+symbol+revision（受影响行须为1）及写原 `strategy_operation` 回执。若原命令未可靠成立且源已删/旧revision/预览变化，拒而不虚构成功；不根据名称找替代。 |
| 5. 回读 | 仅可靠提交后 APPLIED；未知保持原身份待核，不重复DELETE新对象。成功移除列表源并提示原运行不因此停止；名称可复用，新建新ID。 |

**禁止级联：** 不删 `strategy_snapshot`、固定Backtest配置、runtime/share/calc_state、原 Candidate/请求/订单/Fill/fee、H/止损/机会计数、资金或经济历史。快照以原 source_strategy_id/source_name/source_revision/fixed_config 自身可靠表达历史来源，不能设置强制源存在FK阻止合法删除或 ON DELETE CASCADE；不保完整已删源供恢复。原 `strategy_operation` 必要回执独立于源；其留存/封闭按共同合同，不建回收站。后续已有快照可复制（源删除不阻止读取仍存在的准确固定快照）；所属运行按原清理合同已删的固定内容不提供恢复。

**真实顺序：** 应用/任务/周期固定先可靠成立 → 删除不改变已经固定内容及原有资格；删除先可靠成立 → 尚未成立且以该源为依据的应用/复制/新任务/新周期创建拒绝，原预览失效。保存/改名先成功且原预览过期则重预览；删除先行的迟到保存不复活旧ID。正常运行及其已固定判断不应依赖源行存在，不必等正式轮结束才删除。源配置与真实执行无因果许可：原命令未知只限制实际源相关新操作，不能借此全局停运，原独立合法运行继续按自身保护。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-06-T01 · V-01/13/15 / X-02/13 | 删除活动引用源、原有效自动买卖/未结责任；包含未知引用的已确认预览 | 可靠删除仅源，不撤单/平仓/停运/改绑定或资金；原快照仍可读，未知不虚报无引用。 |
| ST-06-T02 · V-01/15/18 / X-13 | 真实PG并发源删除/保存/复制/应用/回测任务/Shadow固定创建，两种提交先后 | 同源资源序；固定先成立保原内容，删先则未成立操作拒；迟到保存不upsert；实际变化需重预览。 |
| ST-06-T03 · V-01/18 / X-13 | 同键重送、异内容、ACK丢失、回执写失败、同名新建后旧delete迟到 | 原结果按键核；删除与回执原子，未知不重发；新ID不被旧命令删除，不冒称原未生效。 |
| ST-06-T04 · V-01/13/15 | 源删后旧快照/Backtest配置、历史查询、当前REAL结束清理及其他用途 | 原固定值、原名称、归属/留存保持；仅各自owner合法清理，无独立快照删除或完整源归档。 |

---

<a id="st-07"></a>
## ST-07 查询组件定义

**GET `/components`** — 编辑器读取程序当前支持的指标和信号参数描述，不管理组件档案。返回实际注册元数据，不执行算法、行情准备或交易适用性检查。

### 响应

ComponentCatalog={configFormatVersion,components:ComponentDescriptor[]}；当前交付以下五类组件/初始版本，后续程序确有新增版本才返回其实际支持描述。路径symbol仅核本窗口归属，不为每币种复制注册或自动修改指标参数。

<a id="component-registry"></a>
| code | kind | displayName | componentId | algorithmVersion |
| --- | --- | --- | --- | --- |
| IND-01 | INDICATOR | 指数移动平均线 | EMA | ema-r01 |
| IND-02 | INDICATOR | 简单移动平均线 | SMA | sma-r01 |
| SIG-01 | SIGNAL | 双均线多头 | MA_ABOVE | ma-above-r01 |
| SIG-02 | SIGNAL | 前收盘价比较 | PRICE_ABOVE_PREV_CLOSE | price-above-prev-close-r01 |
| SIG-03 | SIGNAL | 主动买入成交额占比 | TAKER_BUY_QUOTE_RATIO | taker-buy-quote-ratio-r01 |

**ComponentDescriptor** 共用 {code,kind,componentId,displayName,algorithmVersion,parameters:ParameterDescriptor[],requiredInputCapabilities,outputs?,stateRequirement?,compatible,description?}。ParameterDescriptor={fieldPath,type,unit?,required,defaultValue?,bounds?,options?,description}；type只表达现有基础字段和必要嵌套结构（整数/十进制/枚举/开关/对象），bounds明确开闭边界，options准确组件/版本、枚举或字段值，数值文本沿共同精度。复杂组件可用专用编辑器，不构建动态schema/低代码平台。outputs 表达指标具名数值及实际有效性，信号为TRUE/FALSE/UNKNOWN；stateRequirement 描述实际连续样本/初始化/前态，不保存运行状态本身。

| 组件 | 参数、输入/输出及状态描述（算法主定义后续 BUY） |
| --- | --- |
| IND-01 EMA | n≥1、field默认CLOSE；固定连续15m所选价格，首N个合法样本均值为种子，后续递推；输出 value 及有效性，需准确完成前态/种子及计算代次；FORMING临时计算不推进完成态。 |
| IND-02 SMA | 同周期/字段；准确连续N个合法位置，精确和后求平均；输出 value 及有效性，必要连续样本/可核状态；不以缺根补0。 |
| SIG-01 | short/long 两条MAConfig，独立参数/指标版本，同一position；依赖两合法MA结果，short>long真、相等假、缺证UNKNOWN；非金叉/斜率事件。 |
| SIG-02 | 空params；所选FORMING合法当前值或CLOSED close 与准确时间相邻前一完成根close严格比较；前根缺证UNKNOWN；不比较本根open或15秒前值。 |
| SIG-03 | thresholdPercent 0..100；同根同版本 takerBuyQuote、quoteVolume，分母>0，精确100×takerBuyQuote≥quoteVolume×阈值；缺证/零分母UNKNOWN，不取笔数/基础资产量或平均比例。 |

真实行情需求与固定输入沿 [Market INPUT](../market/INPUT.md#input-api) / [PRICE](../market/PRICE.md#price-api)。ST-07 只提供必要能力描述，实际各组件的连续样本、合法序列、计算代次、前态、Decimal及三态细节由 S04 BUY 按 [原算法][algorithms] 定义；不把页面MA/颜色或显示舍入作为正式信号。未启用不计算不取无关行情；两个不同运行不共享可变状态。

### 注册及兼容

- 编号按已确认 IND/SIG 独立递增，新增IND-03、SIG-04起；完整code唯一、与kind/componentId一致，编号不改变/复用，超过99自然延展。相同组件多算法版本共享code；注册键 (componentId,algorithmVersion) 唯一，冲突拒绝，不按注册顺序分配编号。
- 原EMA/SMA技术ID及算法版本不变。公式、种子、缺数、舍入或结果语义实质变化才新algorithmVersion；仅中文显示/编号或有证等价性能优化不改变算法。状态格式版本独立，有证兼容/合法重建方能继续，不自动改旧状态。旧原合法配置不受支持时准确标记，不要求永久维护所有历史算法。
- 普通 Java 内部注册表达算法、参数校验、需求、输出、必要状态/初始化及测试；当前仅五类，不提前实现RSI/MACD、通用依赖图、动态JAR、用户脚本、插件表或新模块。新增兼容组件只增实际算法/参数/依赖/注册/前端描述/测试/文档；需要新的行情或业务能力才扩展真实合同。注册校验失败不选择任意冲突赢家；独立可证组件按实际范围显示，无法可靠取得目录503。
- 复用原组件接口，内部 descriptor、validate、requirements、evaluate 的纯计算语义不变（见 [R04][r04] 与 [原组件][components]）。S04 定义实际 IndicatorInput/Result、SignalInput/Result、OpportunityInput/Result；S01 的统一配置校验调用纯组件validate，不执行 evaluate 或提交状态。

<a id="config-api"></a>
### Java 公开配置接口

```java
interface StrategyConfigApi {
    ConfigDetail readConfig(Symbol symbol, StrategyId id);
    ValidationView validate(StrategyConfig config);
    FixedConfig fixSavedConfig(Symbol symbol, StrategyId id, Revision expected);
    List<ComponentDescriptor> descriptors();
}
```

readConfig/descriptors 只读，validate纯配置；新建/保存/删除仍是Strategy自有业务入口，不向他模块暴露仓储或通用写接口。FixedConfig={sourceStrategyId,sourceName,sourceRevision,symbol,config,formatVersion,algorithmVersions}，含原实际完整内容和版本对，不用当前源引用或hash替代。fixSavedConfig 为 ST-17 后续 APPLICATION 的原实际固定入口，S02 定义确认事务内实现；调用方必须已持原操作及实际业务资源、同一可靠固定事务中取得并核准确源修订与当前适用合法性，和源保存/删除竞争，不能在预览或任务排队时仅拿返回对象当已成立。Backtest固定配置由Backtest owner 保存；REAL/Shadow实际应用快照由Strategy保存，普通创建/保存不调用此固定入口产生快照。

**数据与页面：** 只读当前代码注册及描述，不建立组件/指标/信号编号表，不保存任意程序文件。编辑区可展示“SIG-01 · 双均线多头”，指标选择显示“IND-01 · EMA”“IND-02 · SMA”；参数在信号内部，复杂组件专用表单。组件技术标识和版本用于真实配置，code/displayName非可编辑参数，不作为第二业务主键。用户自己创建的策略名称不受组件编号规则限制。原旧编号仅用于正式迁移追溯：S01→SIG-01/MA_ABOVE、S03→SIG-02/PRICE_ABOVE_PREV_CLOSE、S08→SIG-03/TAKER_BUY_QUOTE_RATIO；禁止按数字直接替换，原V3/批准记录不改。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-07-T01 · V-01/02 | 五种组件目录、两类前缀、多版本注册、冲突code/componentId/算法键、未来独立新增的注册测试夹具 | 准确五映射，编号固定、独立顺延、同组件多版本同code，冲突拒绝；测试夹具不构成新增交付组件。 |
| ST-07-T02 · V-01/02/04 | 指标四组合、同组件不同位置/参数、参数描述及默认值、多值输出描述能力 | 前端复用实际描述/必要专用组件，指标嵌入信号、独立实例；描述与后端校验一致、不增加全局指标配置。 |
| ST-07-T03 · V-01/02/04 | 旧合法算法不支持、显示名称变化、实质公式变更、状态格式变化 | 不兼容如实标记，实质算法新版本、编号不变；旧快照不静默升级、不用新状态冒充旧状态；数学及实际计算验收留S04。 |
| ST-07-T04 · V-01/18 | 重复GET components/描述失败、无行情/无活动运行、纯validate | 只读/纯校验，新增外部I/O、私表/持久写、正式轮及发单0；实际缺证不假造组件，合法配置不依赖运行。 |

---

<a id="st-08"></a>
## ST-08 查询原源配置操作结果

**GET `/operations/{operationId}`** — 创建/保存/删除响应丢失或处理中时查看原结果。仅源操作，无scope；运行应用及控制的合并回执另走准确运行路径，不以本入口替代。

| 请求 / 响应 | 合同 |
| --- | --- |
| 请求 | symbol、operationId 路径必填；核原操作真实归属/动作类别，不以当前源存在性决定查询权限；重新配对不改变原身份。 |
| 响应 | OperationView，原target、实际结果、原修订、reasons/resultKnown；创建/保存 data 见 [ConfigWriteResult](#write-result)，删除 data 见 ST-06。可靠原结果不随后来源改名、删除、同名重建或运行状态变化。 |

<a id="operation-recovery"></a>
### 原操作身份、事务及未知

源命令在既有 `strategy_operation` 上绑定稳定 operationId、symbol、准确动作/目标/原修订、完整固定请求内容的可靠身份及预览/复制依据。同键同实际内容复用，异内容409；原可靠回执优先于后来的目标状态。原操作请求的确定性结构/数值比较须覆盖全部有意义字段，不以仅名称、时间或一个未核hash证明同内容。实际内容身份与必要回执可靠保存；只保原结果核查及封闭需要，不形成源配置历史版本/永久归档平台。原结果详情失去保留依据时只报可靠原结果及详情不可取，不虚构原值。操作记录何时可释放沿共同留存、旧路径封闭责任；不允许淘汰后迟到同键复活，具体持久原键/保留实现待验。

```text
sourceCommand(command):
    authenticate and verify original symbol/action ownership
    acquire original operation exclusion
    resolve reliable receipt before checking current source/preview
    same proved content -> return original result
    different content -> conflict
    for new admitted operation:
        pure validation + prepare actual basis outside business locks
        short transaction with necessary exact source/name resources
        recheck current original identities, revisions and basis
        insert / update exact existing row / delete exact row (or proved no-change)
        save necessary original receipt in same transaction
    return reliable result only; otherwise original unknown recovery
```

上述为共同语义，不要求跨大计算一直持数据库写锁；若门外校验需释放原操作资源，真正写入前重取原操作及全部必要资源、重新查原结果/版本/依据；禁止并发第二次提交。未知处理沿 [SYSTEM 原操作恢复][operation-recovery]：

| 情况 | 原owner处理 |
| --- | --- |
| 确证原成功/无变化/拒绝 | 返回原可靠结果；当前源详情单独 ST-02，不能用当前行猜原结果。 |
| COMMIT/ACK未知 | 保原operationId及实际影响范围，取得与原写相同排他及实际资源，等待旧事务结束，新READ COMMITTED核原回执和实际原效果。 |
| 无原行/回执 | 只有证明原未生效且全部旧迟到路径已封闭才可可靠拒绝或按原内容重新准入；普通SELECT/404/超时/旧正常行不够。 |
| 核查受限 | 维持RESULT_UNKNOWN及原依赖限制，不换键；独立可信运行与其他源不连带。 |

本 GET 只读取已有可靠回执/已有核查状态，不执行上述恢复写、重新保存/删除或创建操作。真实恢复由原owner已授权的有限核查路径处理；读取失败保最后可信状态和读取时点；404不证明原未生效。原操作查询有独立有界观察预算，不因普通列表/详情/SSE恢复、刷新或会话重配重置。未知期间UI不再次提交该原动作；不能凭客户端断网、窗口关闭或当前名称状态推断成功/失败。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-08-T01 · V-01/18 / X-13 | 创建/保存可靠成功后改名、删除、同名新建；读原键和同键重送 | 原结果/原ID/修订保持，旧详情无证不伪造，当前新源独立；GET新增业务写0。 |
| ST-08-T02 · V-01/18 | 错symbol、运行operationId、重配、404及DB读取失败 | 拒错归属/类别；有权原键可查；404非未生效，保待核及有限预算，不自动重提。 |
| ST-08-T03 · V-01/15/18 / X-13 | 原事务未结束、ACK丢失、旧快照SELECT、迟到命令、回执淘汰 | 真实排他等待、新READ COMMITTED、可靠封闭才判无效果；原键不复活，不换键重做，不全局停运。 |

---

<a id="st-09"></a>
## ST-09 复制为新策略

**复用 ST-02 / ST-03，及原固定配置只读入口** — 本人从同交易对现存源或固定配置复制完整业务配置，编辑后以普通创建保存。不是运行复制、策略导入导出或恢复已删除源。

<a id="copy-source"></a>
| CopySource.kind | 原身份及处理 |
| --- | --- |
| SOURCE | {kind:SOURCE,strategyId,revision}；ST-02读取准确现存源，预填独立表单；最终create时在同一源排他及目标名保护下核原ID、symbol、原revision及存在。 |
| SNAPSHOT | {kind:SNAPSHOT,purpose:REAL/SHADOW,businessRunId,snapshotId,revisionOrFixedIdentity}；从后续 APPLICATION 的准确现存快照只读详情取得实际内容；create时核原scope/symbol/快照实际固定身份及留存可用性。原源已删不阻止复制仍在的快照；不得用同名新源替代。 |
| Backtest 固定配置 | 原任务/子运行详情由Backtest owner 提供准确同symbol现存固定配置，页面预填普通create（不向Strategy传可越权查询的Backtest ID，不建反向依赖）。P04 负责准确原详情、已删除内容不可读取、复制同币种范围；新策略仍经本配置校验。此入口不声称Strategy已验证Backtest原事实或保存来源关系。 |

正常页面只在同symbol源/固定内容详情提供复制入口；禁止跨symbol复制、归属转换或将另一币种固定配置作为本窗口合法来源。本人的普通新建手动填写相同参数仍合法，不将任意JSON当有证跨币种源复制。Backtest 的原详情到本symbol普通新建的跨页面归属核验及来源展示由 P04 原 owner 接口完成；Strategy不信任浏览器自报的来源身份，不因预填普通create附带原运行权限。

### 处理

1. 获取原已保存完整 config、版本及适用源身份/修订，建立独立本地可编辑表单。仅复制配置参数、节点结构及原实际版本；新策略ID在创建可靠成功时分配。可复用原局部节点ID值或分配新节点ID（限新配置内唯一），不得与原对象共享可变实例，不继承H/计数/资金/订单/持仓/应用快照、历史及授权。
2. 本人修改名称及必要参数后按ST-03完整校验。旧组件不支持则显示实际原因、允许本人改成当前合法配置；不能静默升级、删除未知参数或把原旧配置保存为合法。说明可编辑，名称必须同symbol唯一，不自动加后缀。
3. 对 SOURCE/SNAPSHOT 明确复制，原来源是本次操作依据，create事务中核准确来源及原修订。原源先删除或修改使其原预填依据失效，拒绝该未成立复制；已有固定快照先可靠成立且仍存在可按其实际独立身份复制；所属运行已依法清理的快照不得恢复。复制 SNAPSHOT 时最终创建事务取得原快照的准确末端资源（与源/目标名称资源按共同稳定全序），与所属运行的原清理/删除按同一快照资源竞争；不持其后序锁反取运行锁，不要求停止运行。S02/P04 核完整原清理合同，不从已清理源补一份归档。
4. 可靠创建仅产生新源及原回执，不持久保持父子策略关系，不自动使用新源。若原复制依据失效，本人可重新选现存来源或明确作为普通手动新建；不能在未知/冲突时由客户端自动移除 copySource 重提。原固定来源保留不等于允许新应用，仍走运行owner原确认。

**数据：** 源/快照原内容只读，最终同ST-03事务；既有源操作回执保准确原复制依据的必要身份，不维护持续父子关系或第二份旧正文。Backtest只读复制的精确入口和原结果留存待P04，不提前编造其API。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-09-T01 · V-01/15 / X-13 | 同symbol普通复制、旧不兼容配置、手动修正、同名冲突、跨symbol来源 | 独立新ID及合法配置；原不变，旧版不自动升级；冲突/跨币种拒，不复制运行授权。 |
| ST-09-T02 · V-01/13/15 / X-13 | 源预填后先删/改，当前源已删但应用快照仍在；快照清理竞争 | 未成立原源复制拒，原固定快照仍在可复制；已清理来源不可取；不复活/自动去掉来源重试。 |
| ST-09-T03 · V-01/12/13 | 从同symbol Backtest 子运行固定配置预填、其他币种详情、原源已改、重复create | 使用原固定内容而非当前源，普通create校验及原键防重复；无Strategy反向依赖或新回测/应用；P04实际跨owner入口待验。 |

---

<a id="st-10"></a>
## ST-10 同交易对并排比较

**复用两次 GET `/configs/{strategyId}`** — 比较两份已保存源策略，取消独立 GET /configs/compare，不增比较数据表或业务操作。

1. 左右分别选择当前symbol准确策略ID，从 ST-02 读取两份实际已保存 ConfigDetail，记录各自revision/实际读取时点。同一资源至多一个GET在途，重复选择复用合法已有视图。比较对象不含未保存表单、其他symbol或已删源；左/右同ID可作为同值显示，不产生业务效果。
2. 前端复用只读配置展示组件，按同一参数名称、单位及实际配置结构并排显示信号树（层次、节点、版本、位置、权重）、六机会、止盈/止损和原启用状态；指标与信号显示相应 IND/SIG 及名称，仍以实际技术ID/版本理解语义。缺字段/不同分支明确不适用或不兼容，不换算出虚假可比值，不自动排序改变树语义、合并、排名、优化或生成策略。
3. 两次读取不是一个同时刻跨源原子快照；界面标各自已保存修订，任一后来变化/删除或读取失败标当前未核、重新选择/刷新，不把新详情与旧未标数据混淆，不要求为比较锁住两个源。原比较结果不授应用或修改权限，后续新命令仍须准确当前修订及本人实际确认。
4. 比较只读，不写比较记录、请求真实行情/经济/订单，也不把回测收益加入跨用途评分。合法复制/编辑仍走对应操作。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-10-T01 · V-01/18 / X-13 | 同symbol两份已保存配置、不同组件/版本、FIXED/TRAILING单位差异、未保存编辑 | 按同字段/原单位和两原修订展示，不把草稿当已保存；不合并/排名/优化、不写库。 |
| ST-10-T02 · V-01/18 | 跨symbol选择、其一删除或后来改名/保存、两次GET失败/延迟 | 精确归属，标实际原修订与当前未核，有限重读；不以同名替代，不声称原子同刻读取或恢复权限。 |

---

<a id="verification"></a>
## 迁移与待验（S01 自检入口）

本稿 ST-01～10，八个HTTP入口。复用详情/创建实现复制和并排比较，取消独立 validate/compare HTTP；原必要预览、确认、回执及防重不减。无新 A/B 决议；C 类细化：统一确定性列表检索、名称码点/键实现、实际引用完整性、ConfigWriteResult 与原详情留存分离、原源修订随实际保存字段变化、统一完整配置校验、非活动组与已提供参数校验、关闭止损时可保合法原阈值、IND/SIG 共用注册、组件版本对不被单值map覆盖。无新组件、业务表、运行授权或反向依赖。原未确定的仅名称/说明变化是否构成新应用效果到 S02 按实际 R08 语义核定，不由本批扩大应用规则。

| 原 RW01 验收场景 | 本稿对应 |
| --- | --- |
| [verify-strategy-library][verify-library] 第1项：名称、Unicode、唯一并发、跨symbol | ST-03-T01/T02、ST-04-T02、ST-09-T01、ST-10-T02 |
| 第2项：保存合法性与运行适用性、原不兼容 | ST-02-T02、ST-03-T03～08、ST-04-T04、ST-07-T03 |
| 第3项：活动源修改删除、并发及未知、固定配置独立 | ST-04-T01/T03、ST-05-T01、ST-06-T01～04、ST-09-T02/T03、ST-08-T03 |
| 第4项：查询/创建/保存/验证/删除预览/确认、原operation及引用 | ST-01-T01～03、ST-02-T01、ST-03-T07、ST-05-T01/T02、ST-06-T02/T03、ST-08-T01～03、ST-10-T01/T02 |
| [verify-strategy-signals][verify-signals] 第4/5项的配置及组件边界 | ST-03-T03/T04/T08、ST-07-T01～04；实际三态/EMA/SMA等算法及状态提交由 S04/S07 完整承接，不以本批校验替代。 |
| 原机会、止盈、止损及固定配置联合验收 | ST-03-T05/T06、ST-04-T01、ST-06-T04、ST-09；实际运行、算法和原经济/执行/模拟合同留后续owner，不关闭原联合验收。 |

D 类保留：R02/R04/R05/R08/R09/R10 全部适用技术待验；R08 NOTE-01～04、R09 NOTE-04、F05-N07/N08、P02-PRE-N01/N04/N06、原 B/N/V/X/NOTE 等。[原待验][notes]、[原联合验收][verify-library] 继续有效。重点 Unicode/SQL确定性比较、真实PG原子唯一与原操作/源固定竞争、删除事务ACK丢失/迟到路径、原回执留存和不复活、源独立及跨owner真实引用/未知提示、组件注册/版本/精度及实际参数校验、UI无损传输/资源限制。新配置数据格式、算法、状态及真实兼容实现尚未验证；所有用例 NOT_EXECUTED。

S02 APPLICATION 必须使用 [StrategyConfig](#strategy-config)、[StrategyConfigApi](#config-api) 及原版本对；固定源的准确同事务竞争、实际新应用/无变化、原 sourceName/revision、可选份额、快照查询及复制按原 R08/R03/R07。核名称/说明变化与实际应用效果的边界，保持源删除允许活动引用、原固定内容独立及没有反向依赖。S04 BUY 只实现五组件实际算法/参数、状态、精度、输入及验收，不重复定义配置结构或改已确认编号。P03/P04承接实际经济/订单引用和Backtest固定配置详情、创建/恢复及跨owner复制，未完成接口不作已存在。正式迁移时统一旧信号引用及真实相对链接；本批不改 Market、旧正式正文、PENDING。

[返回功能目录](#functions) · [WORKFLOW] · [Market README](../market/README.md)

[WORKFLOW]: ../../06-WORKFLOW.md#checkpoint
[security]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#security
[http]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#http-contract
[source-order]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#source-application-order
[operation-recovery]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#operation-recovery
[db-config]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-config
[db-operation]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-operation
[db-snapshot]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-snapshot
[a01]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#a01
[r04]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r04
[snapshots]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#snapshots
[components]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#components
[algorithms]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#algorithms
[opportunities]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#opportunities
[verify-library]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-library
[verify-signals]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-signals
[notes]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r10-verification
