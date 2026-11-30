# QSP V4｜Market 公开行情与价格证据

> P02-RW01 技术设计重构稿，待 Codex 独立审核及 Human 验收；产品规则继承已确认决议，工程及真实来源验证均未执行。P01 已验收共同基础继续有效，未完成的 P03/P04 责任保持。

[返回总目录](../01-INDEX.md)

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="overview"></a>

## 1. 模块定位与功能导航

Market 是唯一公开行情及价格证据 owner，无其他业务模块依赖。单程序按准确 symbol、来源语义、用途及实际需求提供 15m/1s 行情、必要成交及报价；统一使用 Binance 公开来源，不访问私有账户或凭据。交易对须符合 [SYSTEM](../02-SYSTEM.md#lifecycle) 的 USDT Spot 范围；BNBUSDT 只作公共费用储备、预计费用及实际历史估值，不参与策略交易。

使用 Java 原生有界集合及并发工具、既有 PostgreSQL，不引入 Redis、Caffeine、独立时序库或全市场行情监控。普通行情、正式业务证据与独立 Backtest 数据集分别管理。Market 不计算正式指标、信号、订单许可、成本、NAV 或模拟成交；固定值和质量由公开接口供消费者使用，不共享可变运行状态。已有真实事实的经济应用由其原 owner 处理；价格有效不等于交易资格。

| 功能 | 设计与接口 | 数据 / 验收 |
| --- | --- | --- |
| 行情标准化 | [时间](#time) · [质量](#quality) | [完成根](../03-DATABASE.md#table-market-kline-15m) · [测试](../04-DEVELOPMENT.md#verify-market-input) |
| 需求与来源 | [准备](#api-market-prepare) · [来源控制](#api-market-source) | [来源表](../03-DATABASE.md#table-market-source-control) · [测试](../04-DEVELOPMENT.md#verify-market-source) |
| 持久化与缓存 | [存储](#storage) · [恢复](#failures) | [质量依据](../03-DATABASE.md#table-market-quality-issue) · [测试](../04-DEVELOPMENT.md#verify-market-storage) |
| 正式固定交付/数据集 | [固定输入](#fixed-input) · [Java](#java-market-input) | [测试](../04-DEVELOPMENT.md#verify-market-input) |
| 当前价格、盘口、BNB | [价格](#prices) · [BNB](#bnb-prices) · [Java](#java-market-price) | [测试](../04-DEVELOPMENT.md#verify-market-price) |
| 图表及状态 | [图表](#chart) · [REST](#api-market-chart) · [SSE](#sse-market-chart) | [测试](../04-DEVELOPMENT.md#verify-market-chart) |

[接口速查](#capabilities) · [待验](#verification) · [总目录](../01-INDEX.md)

### 内部组件

```mermaid
flowchart LR
    UI["Vue / REST / SSE"] --> D["Demand / Prepare"]
    API["业务公开 API"] --> D
    API --> F["Fixed Input / Price Evidence"]
    UI --> F
    D --> G["Source Control / Budget"]
    G --> A["Public Adapter"]
    A --> N["Normalize / Validate"]
    N --> C["Immutable Content Store"]
    C --> F
    C --> DB["Market repository"]
    G --> DB
    C --> UI
```

| 能力 | 职责 |
| --- | --- |
| Demand / Prepare | 临时实际需求及共享有界工作 |
| Source Control / Budget | 真实来源作用域、旧连接封闭、出站预算 |
| Public Adapter | 源协议、时间、分页、完成证明；不计算正式指标 |
| Normalize / Validate | 纯校验、排序、去重、覆盖、聚合 |
| Content Store | 不可变发布头、普通完成根、必要质量及引用保护 |
| Fixed Input / Price Evidence | 固定值与用途资格，不授交易许可 |
| REST/SSE adapter | 校验页面请求、只读及显式准备、已有状态通知 |

以上为普通 Java 组件职责，不要求额外服务或一能力一类。

系统共同安全、资源及恢复遵循 [SYSTEM](../02-SYSTEM.md)；候选表及原子集合见 [DATABASE](../03-DATABASE.md#market-data)。仅 Backtest 提供新数据集创建入口；本模块无独立历史查询页或直接另存数据集功能。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="time"></a>

## 2. 行情身份、时间与可知性

| 语义 | 规则 |
| --- | --- |
| 绝对时间 | UTC Unix 微秒整数；JSON用十进制整数字符串，数据库无损。显示可另转换带时区ISO，不经JavaScript Number承载微秒 |
| 根区间 | 半开 `[openAt,endExclusive)`；15m=900,000,000μs，1s=1,000,000μs。根身份含来源市场、symbol、粒度、openAt和边界政策 |
| 来源单位 | 依准确来源协议／归档格式及修订显式解析，不凭位数猜；毫秒闭时变`(closeMs+1)×1000`，微秒闭时变`closeUs+1`，开时直接归一 |
| 业务日期 | Asia/Shanghai；来源UTC根／归档日期保持原样。业务日00:00可能落前一UTC日，不按本机时区改统计 |
| 来源发生时间 | sourceEventAt缺失就缺失并说明，不能以receivedAt补成交易所发生时间 |
| 接收与可供用 | receivedAt是本机接收；acceptedAt／acceptedSeq是完成核验并发布的时刻／序号，序号含进程epoch；早收到不等于早可用 |
| 内容截止 | contentThrough描述内容实际覆盖；knownThrough描述调用方本轮允许知道上界；evaluationAt为本轮业务钟，不互相替代 |

FORMING 是截止时可信但尚无完成证明的前缀。CLOSED 必须有来源完成标记或在可靠来源时间已过根结束后重新取得的完整终值证据，同时身份、字段和覆盖均合格。WS完成标记不是免校验证书；REST有closeTime／位于末条／本机后来跨界均不证明已完成。10:44:50取到[10:30,10:45)的REST响应，10:45后再读时钟不能追认原响应为终值；须新的完成证据，发布延迟疑义则受限。

归档须核路径／日期／粒度、文件内容和校验和，再逐根检查。已知某来源格式在特定日期采用微秒，应保存该适配日期／格式规则，未知格式拒绝；不能将某次样本推成所有端点的统一单位。校验和只证文件完整，不证所有业务字段正确。

### 实时、历史及快照

实时截取固定evaluationAt、knownThrough与含epoch的acceptedSeq高水位：数据既须来源发生／内容范围合规，也须在截取前已收到、核验且发布。冻结快照是不可变值，不能是稍后“读最新缓存”的句柄；同轮组件使用同一证据版本及一致业务修订。

Backtest按固定历史可知钟使用endExclusive已到达的完整细根；没有当年接收证据标HISTORICAL_AVAILABLE_AT_CLOSE，不声称重放真实网络延迟。正式起点前不得为指标预热；12:07起点不能取12:00～12:07补第一15m前缀，首桶相应能力受限，不推迟用户正式起点。REAL／Shadow合法需求起点由运行明确提供，无指标额外N根预热。

迟到包及后来补得内容只能影响之后合法当前输入，不追改旧正式轮。Shadow的真实接收／校验／处理序和已生效控制共同决定观察资格；仅有根时间或receivedAt不够。漏轮、断线、停机不补旧交易／H；具体完整秒与观察顺序由 Trading 共同模拟模型及 P04 编排承接，不由 Market 判定成交。

默认15s可配置正式节奏、普通页面刷新和逐秒订单观察是不同职责。Market更新不自行触发另一套正式判断，当前根多次更新不让同一完成根重复推进指标历史。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="quality"></a>

## 3. 行情内容、完成性、覆盖与冲突

价格、数量和金额保无损十进制，不能按订单 tick/step 或展示位数截断。OHLC 为正，low≤open/close≤high；各量额非负，takerBuyQuote≤quoteVolume、takerBuyBase≤baseVolume，tradeCount 为非负整数。必要字段缺失不得补零或按价格容差吞掉冲突。

| 情况 | 合法含义与限制 |
| --- | --- |
| 完整有效完成根 | 用于所请求的合法CLOSED位置；不读未来根替代 |
| 可信形成前缀 | 允许FORMING的组件按当时值使用；不是整根终值或秒内完整路径 |
| 完整覆盖且来源证明零成交 | tradeCount与四项量额为0且OHLC相等等源语义必须一致；金额增量0、覆盖连续，没有新的执行价 |
| 缺行／断流 | GAP／DISCONNECTED及受影响区间；不能补零行、沿旧价生成新观察 |
| 陈旧／时钟不可信 | STALE／CLOCK_UNCERTAIN；连接仍在也不可放行依赖动作 |
| 同源／跨源冲突或字段非法 | CONFLICT／INVALID_FIELD；隔离对应依赖，不任取最后到达值 |
| 请求内覆盖完整但组件样本少 | INSUFFICIENT_RANGE；与请求范围内部缺行区别，不额外预热 |
| 只有最终15m根 | 对适用完成根信号可用；完整盘中模拟及1s执行NOT_APPLICABLE，不猜造1s |

零成交承接价在连续来源关系可证时可作为该位置规范化CARRIED_CLOSE；关系不能证时只限价格，不把已证零量／覆盖改成缺口，也不向合法起点前额外取价。承接价不是新的真实成交，不能满足模拟执行的新价条件；S08总quote为0仍UNKNOWN。

### 归一、聚合与更新算法

```text
normalize(raw, capability):
    require 已验证原市场/交易对/粒度/字段/单位/边界
    root = 无损归一开时与闭时; 校验半开长度和网格
    value = 无损解析 OHLC/四项量额/tradeCount、原时间和更新身份
    validate fields + completion proof + coverage
    return immutable value 或准确 field/range issue
aggregate(bucket, legalCut, completeSeconds):
    require 从桶首至截止完整连续、互不重叠合法 1s
    require allowedFrom/knownThrough/acceptedSeq 及可知性
    unique = 以根及内容修订去重; 冲突返回 UNKNOWN
    sums = 各量额和成交数分别求和
    traded = unique 中实际成交秒，按有证顺序
    if traded 非空:
        O=first.open; C=last.close; H=max(high); L=min(low)
    else:
        仅有证承接关系时给 CARRIED_CLOSE，非新执行价
        否则价格不可用，已证零量/覆盖仍保留
    return 实际聚合区间、值、原引用及质量
```

直接15m累计更新替换而非相加；直接根与细根聚合是替代路径，不混加或混用不同更新的分子分母。前导零秒承接价不作新成交open。

例如两个合法秒takerQuote/quote为80/100、10/20，Market交90/120，Strategy据此得75%，不能平均65%。重复第二秒或插入未可知秒都不改变原前缀。FORMING缺桶首前缀、内部缺根或字段冲突不能冒充完整CLOSED；不能用更早根替代CLOSED_OFFSET(k)指向的准确位置。

### 更新顺序和历史固定

| 原头 / 新输入 | 处理 |
| --- | --- |
| 同根同更新同内容 | 重复，复用原值，不刷新真实成交时刻 |
| FORMING / 有证累计后继 | 替换前缀，不相加 |
| FORMING / 倒退、同身份异值或先后未知 | 隔离实际影响、保必要依据 |
| FORMING / 合格完成证明 | 固定 CLOSED，持久化见 [存储](#storage) |
| CLOSED / 迟到 FORMING | 不降级 |
| CLOSED / 异终值 | 冲突；有证后继更正才发布新修订 |
| 已交付正式值 | 不覆盖原内容或原身份 |

逐 expected openAt 核缺失、重叠、越界与接缝；非连续成功页不拼完整区间，不按线程/最后到达顺序判后继。

正式证据按 [固定交付](#fixed-input) 和 [Strategy 留存](STRATEGY.md#history) 保存；普通完成根更正与历史正式引用分离。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="demands"></a>

## 4. 合法需求、历史范围及共享

每个需求具有稳定需求身份、调用者/用途、symbol、粒度、字段、明确有限 [from,to)、allowedFrom、knownThrough 及来源政策修订。运行需求固定 scope；数据集创建、图表及原费/流补证可独立存在，不先造交易运行。来源获取身份、固定内容身份、datasetId 与 businessRunId 不互代。

REAL/Shadow 无自动接续对象时从 Asia/Shanghai 业务日当日起准备；有仍需接续对象时按最早真实必要日期，已结束对象及仅锁定持仓不独立扩大范围。新 REAL 周期不继承旧计算状态；实际需求仍按自己的合法起点，历史图表不授额外预热。Backtest 采用选定正式区间；不新增 60 天总范围上限或为指标额外向前取 N 根。允许合法范围分块，资源不足明确等待或受限，不悄悄缩短范围。

| 实际用途 | 处理 |
| --- | --- |
| 程序启动 | 恢复活动 REAL、Shadow、原未清责任及其他实际合法需求，不为所有曾用交易对准备图表 |
| 仅策略配置、已结束历史查看 | 不因此建立普通持续行情需求 |
| 实际进入 Market | 当前工作区交易对 15m 图表需求，准备最近 1000 个完成根位置及当前形成根（约10.4天） |
| REAL/Shadow 初始化、运行及恢复 | 按准确运行、实际依赖及合法起点独立准备 15m/1s、必要成交/报价、估值和旧责任所需行情 |
| 新 Backtest 数据集 | 明确有界本次历史 1s 获取；保存后使用固定文件，不因执行订阅实时 |
| 公共资产显示 | 仅按实际估值需要取得价格，不为非受管资产建立完整图表/cache |

实际图表首次建立需求及必要恢复流程：读取必要系统状态、来源控制及本地已保存行情；按需求加载最近30天已有可信完成根并取得兼容实时订阅、按原合同有界缓冲；固定近期历史准备截止和区间，检查本地内容、网格、完成证明、覆盖和质量；仅获取缺段并有界保存，合并历史和实时缓冲核接缝、重复、冲突，发布实际合法行情及缺证范围。

首次实际图表需求无近期数据则通过独立受保护有界准备命令取得所需范围，完整本地范围复用；普通刷新、GET/HEAD/SSE、重挂及重连不隐式下载历史。长时间关机后不为图表自动补齐整个停机历史；正式运行恢复按实际合法需求独立准备，不受1000根限制。该范围独立于正式运行准备，不是正式计算起点。

来源等待、主动暂停、共享预算、冷启动保护及有界重试继续有效。已有可信行情可先展示，不要求近期图表完成才打开系统。图表准备失败不单独阻断独立可信业务，成功也不授正式交易资格。断线恢复遵循原连接封闭、代次、有限重连及历史实时接缝；旧数据库值或重连不刷新真实成交年龄，不补旧正式判断、止损、模拟成交或 H。

### 需求共享、释放与总预算

- 同一兼容来源、品种、周期及行情流只维持必要的共享订阅，不因多个运行或页面重复建立相同订阅。
- Market 图表自身只需要当前交易对 15m 行情，不因为图表显示而启动无关的 1s 行情、BNB 或私有账户获取需求。
- REAL、Shadow、Portfolio、Trading 等按照实际业务依赖取得必要的细粒度行情、实时报价及估值证据。
- [Strategy 组件](STRATEGY.md#components) 的按需计算原则保持。不为停用信号准备无关历史，不因图表缓存较大而扩大正式计算范围。
- 关闭图表只释放对应展示需求，不停止其他运行或已存在责任所需行情；没有合法持续需求时，可沿原连接关闭合同停止相应行情流。
- 暂停运行、关闭自动买卖、关页或登出均不停止其他消费者仍有必要的行情、估值、正式观察及旧订单处理能力。
- 所有公开获取继续遵循原实际来源作用域的共享限流预算。同一兼容缺段已在获取时复用在途工作，避免不同页面或运行重复下载。
- 全程序资源有界，计普通缓存、在用引用/修订、解压块、在途请求、订阅/连接、SSE 及打印等总量；优先保障实时必要行情、正式事实保存、安全控制、策略/风险/恢复及账户核对。普通实时展示、图表历史及 Backtest 历史负载用剩余合法资源，有界等待/降速。可释放无需求缓存，新运行资源不足不得冒称就绪，现有运行依赖失效受限；无人为固定币种数量限制、不自动暂停其他币种让路、不跳正式轮/秒、不缩历史或降精度。容量初值实测后确定。
- 来源预算不按 symbol、页面或 Key 拆分；物理 WS 合并/拆分留实施方案。行情异常按实际 symbol/用途/字段和范围传播，共享基础设施、来源或 BNB 故障按真实依赖传播，不强行全局停机或虚构隔离。

不增加独立订阅管理平台、永久普通下载任务账本或新的全局交易 READY 状态。

<a id="api-market-prepare"></a>

### 需求与历史准备接口

路径相对 `/api/market/{symbol}`；只管理当前工作窗口图表需求，内部 REAL/Shadow/Backtest/经济需求不得由客户端伪造。共同类型、错误及安全见 [SYSTEM](../02-SYSTEM.md#http-contract)。

| Method / 路径 | 请求 | 结果 |
| --- | --- | --- |
| POST /chart/prepare | PrepareChart | PrepareView；实际需求、本地覆盖优先 |
| GET /chart/works/{workId} | demandId | PrepareView；只读原工作 |
| POST /chart/works/{workId}/cancel | demandId, requestId | PrepareView；仅取消本消费者，其他需求继续 |
| POST /chart/works/{workId}/retry | demandId, requestId, expectedWorkRevision | PrepareView；核原剩余预算、退避及限制 |
| POST /chart/demands/{demandId}/release | requestId | {demandId,released}；重复安全 |

| DTO | 字段及约束 |
| --- | --- |
| PrepareChart | demandId:Id?（首次服务端分配）, requestId:Id, mode:RECENT/RANGE, from/to:TimeUs（RANGE 必填）；RECENT 固定1000完成位置及形成根；RANGE 半开15m网格、含前置样本≤1000 |
| PrepareView | demandId, workId, workRevision, state:WAITING/RUNNING/COMPLETE/PARTIAL/FAILED/CANCELLED, requested:Range, covered:Range[], gaps:Gap[], reason:Reason?, notBefore:TimeUs?；无出站时也返回有界完成结果 |

```json
{"requestId":"rq-12","mode":"RECENT"}
```
```json
{"demandId":"d-1","workId":"w-1","workRevision":"3","state":"WAITING","requested":{"from":"1795154400000000","to":"1796054400000000"},"covered":[],"gaps":[{"from":"1795154400000000","to":"1796054400000000","reason":{"code":"SOURCE_WAIT"}}],"reason":{"code":"SOURCE_WAIT"},"notBefore":"1796054460000000"}
```

临时 requestId 同键同内容复用、异内容冲突；不建永久下载回执。超时/工作已淘汰时核实际覆盖及原共享工作，不能用新键绕过限制。正常离开显式释放，异常消失按实际活动证据及有界临时寿命回收（寿命待实测）；GET/SSE 重挂不创建历史准备。

```mermaid
sequenceDiagram
    participant U as 页面/合法调用者
    participant D as Demand
    participant C as 本地内容
    participant A as 公开来源
    U->>D: 实际需求与有限范围
    D->>C: 核已有覆盖
    alt 已覆盖
        D-->>U: COMPLETE
    else 缺段且预算允许
        D->>A: 有界缺段获取/兼容实时缓冲
        A-->>D: 原响应
        D->>C: 校验/合并/必要保存
        D-->>U: 实际覆盖与状态
    else 等待或受限
        D-->>U: 原因及缺段
    end
```

[数据](../03-DATABASE.md#table-market-kline-15m) · [验收](../04-DEVELOPMENT.md#verify-market-source)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="sources"></a>

## 5. 来源适配、有限获取与恢复

候选公开来源为 Binance Spot Kline REST、公开 WS、官方归档及合格真实成交/报价来源；不是已验证端点映射。实施前必须核各端点/格式的字段、单位、精度、页边界、限制和真实能力；不支持即返回准确原因，不换第三方来源或用 Key 绕过公开限制。

每次历史获取固定有限页/文件清单、解码字节及在途内存预算、分片截止和重试政策。按实际验证页能力计算页数；逐页核验才计覆盖。满页、空页、终页、checksum 或行数相等均不单独证明完整。预算内补准确缺段，耗尽返回 PARTIAL/FAILED 及缺段；不换 requestId 无限续试。普通图表可复用本地可信内容；Backtest 新数据集必须明确新获取，不能用旧缓存冒充。

不同时间单位、闭区间转换、字段、完成证据及归档政策见 [时间](#time) 与 [质量](#quality)；不按数值位数猜时间，不按页面精度截行情，不从公开数据索取账户 Key。跨已声明来源补段保各段来源，重叠终值先比较，不静默扩大范围。

历史准备接入实时的顺序为：登记本需求的唯一兼容物理流并有界缓冲 → 固定历史准备截止并获取 → 按根／更新身份合并缓冲与历史 → 检查接缝、去重及冲突 → 公开实际覆盖和质量 → 持续维护新完成根、当前根及所需有界窗口。接收序与完成核验发布序分开。获取／接收本身不启动 Strategy 正式判断。

实时与历史相同终值冲突不能用“最新覆盖旧值”吞掉；缓冲溢出必须显式 GAP／RESOURCE_LIMIT，不能丢包后宣称连续。独立可信子范围可供用，未覆盖部分不可报完整。持续运行不每 15s 扫全历史，准备大范围可以流式遍历；资源不足等待或受限，不悄悄缩短用户范围。

### 来源控制、重试与重启

#### 来源内部组件合同

```java
interface MarketSourceAdapter {
    SourceCapabilities capabilities(SourceKey key);
    SourcePage fetchPage(SourcePageRequest request, BudgetPermit permit);
    SourceStream openStream(StreamRequest request, BudgetPermit permit);
    CloseProof close(SourceStream stream, CloseDeadline deadline);
}
interface MarketNormalizer {
    NormalizedBatch normalize(SourceEvidence evidence, NormalizationPolicy policy);
}
```

SourceCapabilities 描述已验证来源、时间单位/精度、页/文件界限、限额作用域、合法字段、完成及覆盖证明能力；SourcePageRequest 绑定来源、symbol/interval、固定半开目标、原工作/页身份和剩余预算；SourcePage 返回原响应身份、实际字节/边界、源证据、限制及终止原因。StreamRequest 核唯一兼容流、代次、订阅范围及连接预算，CloseProof 必须证旧任务、连接及回调封闭。BudgetPermit 仅为该次公开访问占用已验证预算，不是交易许可；未知响应不退额。NormalizedBatch 含规范根/成交/报价、可证覆盖、冲突及原证据引用，不从归一化自行扩大覆盖。组件名为设计逻辑合同，不要求独立服务、通用插件或额外持久账本；来源端点和精度映射仍待真实验证。

#### 分离状态与预算

历史工作区分 WAITING／RUNNING／COMPLETE／PARTIAL／FAILED／CANCELLED；连接区分 CONNECTING／CONNECTED／BACKOFF／PAUSED／STOPPED／FAULTED；来源控制区分有证 SOURCE_WAIT、期限／解除不明的 WAIT_UNCERTAIN、有限 BUDGET_WAIT 和控制存储故障。内容的形成／完成、覆盖、新鲜度与价格有效性另列，不能将 CONNECTED 或 HTTP 200 画成系统可交易。

相同 Binance/IP 等真实限流作用域共享预算，不同交易对与 BNB、不同页面／用途／requestId 不自动获得独立额度；不能换 host、Key 或 symbol 绕等待。按已验证协议分别计权重、连接、订阅和时间窗，发送前占预算，未知响应不退额。网络获取、大解码和历史分页不持真实发送门。

#### 历史有限重试

单页有明确最大尝试次数、单次超时、退避及总预算，较早遇取消、资源或来源限制即停止。沿用的待验工程初值为每页最多 3 次含首试、单次总超时 12s、两次退避至少 1s／2s、每页总预算 45s；这些不是已证来源能力，实施阶段须验证并固定修订。

普通公开只读 GET 无响应／超时不证明来源禁令，也不证明请求没计费；在原剩余次数及预算内可以重取相同合法范围，耗尽返回可见失败／缺段，等明确新有限尝试，不自动换键无限重建。普通请求不建设永久未决日志，也不要求重启找回原 HTTP 响应。

明确 429／418／Retry-After 等来源限制优先于本地退避；超出本次预算返回限制与 notBefore。只有确证限制而期限／解除依据缺失才进入 WAIT_UNCERTAIN；普通传输失败不能变成永久禁令。有效限制不能被新请求、重启、手动点击或一次成功绕过。

#### 实时持续重连

有效持续需求下，普通短断连可在旧 transport 已终止、旧回调代次失效和来源控制允许后自动重连，不设“断 N 次必须本人确认”的新产品阈值。工程退避初值 1/2/4/8/16/30s 封顶，可加 0～20% 正抖动且不早于来源等待；流恢复后可复位本次退避，不解除主动暂停或其他保护。初值须故障和压力验证。

同兼容源／流仅有必要的一份共享活动订阅；重连中复用状态，不并行再开。主动暂停跨重启保持，网络恢复不解除。旧 WS 关闭不明时，只作一次有界 close／必要 abort 和资源核查（待验初值总计 12s），须证实旧连接任务、socket及重连任务结束并使旧回调失效；单纯超时／新连接成功不是旧连接已关。不能证明则 FAULTED，不新增连接。异常接替先证旧进程退出及本机单实例互斥，不承诺远端已即时回收。

实时持续需求不被历史单页重试耗尽规则要求每次人工重连；历史失败也不能借持续连接授权无限重试。

#### 最小持久来源控制

只持久保存 sourceKey、修订、仍生效的来源等待及证据／期限、主动暂停和必要解除依据。sourceKey 依据真实来源／限流作用域，不随页面或进程变化。普通 GET、分页游标、缓存、下载进度、WS 会话不建永久任务账本。

多个生效限制取交集，不能因乱序写缩短等待；有证无期限限制不随另一项到期消失。可信时间可证期限已到或来源明确解除证据才解除相应项，普通成功／本人重试不清除其他限制。时钟无法比较时继续受限。

确证限制一经接收先停止该来源新增访问，再以 sourceKey 排他／CAS 合并可靠控制。写失败或 COMMIT 未知时，本进程继续禁新增并查原键，不能用旧正常行放行；数据库控制不可读也不出站。重启因普通额度不持久，各适用预算窗口从零可用额度起，等待完整窗口后才恢复保守额度，且仍须所有持久限制允许。

若限制响应只到内存、未持久便断电，必须承认丢失 Retry-After 的保证窗口；冷启动预算不能证明已恢复该限制或原期限已到。可恢复证据按原控制保存，缺失则按冷启动保护及当前需求受控取数，遇新限制立即停存。不得用逐 GET 永久未决账掩盖网络接收与数据库非原子性。

<a id="api-market-source"></a>

### 来源控制、状态与事务

| Method / 路径（相对 /api/market/{symbol}） | 请求 | 响应 |
| --- | --- | --- |
| GET /sources | 当前窗口 | SourceView[]，仅实际相关来源 |
| POST /sources/{sourceKey}/control | operationId, expectedRevision, action:PAUSE/RESUME, 本人确认的共享影响依据 | SourceView + OperationView |
| GET /sources/{sourceKey}/operations/{operationId} | 原身份 | OperationView；只读 |

SourceView = {sourceKey,revision,connection,activeRestrictions:[{kind,evidenceRef,notBefore?,reason}],budgetState,actualScope,lastVerifiedAt?,persistenceState}。PAUSE/RESUME 为原来源控制，显示同一真实来源的共享影响，不是全局交易控制；RESUME 只解除本人主动暂停，不清有效来源等待、未知限制或其他保护。未启用不自动取数。

| 转换 | 条件 |
| --- | --- |
| WAITING→RUNNING | 实际需求及来源/资源/预算许可 |
| RUNNING→COMPLETE/PARTIAL/FAILED | 准确完整覆盖/可用子范围/失败 |
| WAITING/RUNNING→CANCELLED | 无其余合法消费者；已取得内容按原用途保留 |
| CONNECTING→CONNECTED→BACKOFF | 有证连接/断开，非交易资格 |
| BACKOFF→CONNECTING | 旧 transport/回调/重连任务已封闭且许可 |
| 任意→PAUSED/STOPPED | 主动暂停或无需求；旧 transport 结束可证，否则 FAULTED |
| SOURCE_WAIT / WAIT_UNCERTAIN | 有证限制/期限未知；仅准确证据解除相应项 |
| BUDGET_WAIT | 本地窗口不足，非来源禁令 |

```text
fetchPage(work, sourceKey):
    while actualDemand and attempts < 3 and elapsed < 45s:
        require 原预算/取消/来源/资源允许
        reserve budget before send; unknown not refunded
        call adapter (timeout <= 12s)
        if explicit 429/418/restriction:
            stop outbound immediately
            persist intersection by original sourceKey
            return actual wait/partial
        if validated page: merge coverage; return
        wait >= 1s/2s within original deadline
    return PARTIAL or FAILED with exact gaps
```

原 sourceKey 排他合并控制，本人控制命令必要回执与控制修订同提交（可复用该 owner 既有轻量控制组织，不建普通下载账本）；未知保持禁出站并核原结果。网络、等待、批量写在短门外。数据：[来源表](../03-DATABASE.md#table-market-source-control)；[验收](../04-DEVELOPMENT.md#verify-market-source)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="storage"></a>

## 6. 普通行情持久化与内存窗口

| 数据 | 内存管理 | 持久化规则 |
| --- | --- | --- |
| 交易对已完成 15m K 线 | 最近30天已有可信完成根 | PostgreSQL 长期保存 |
| 交易对形成中 15m K 线 | 当前可信不可变版本 | 不保存普通形成更新 |
| 交易对 1s K 线 | 按实际用途有界管理 | 不建立普通长期行情表 |
| 交易对实时成交及买卖报价 | 必要当前状态 | 不保存全部实时更新 |
| BNB 当前价格 | 必要当前状态 | 正式使用依据按原合同保存 |
| BNB 历史价格 | 按实际费用或资金流需求获取 | 必要正式估值证据可靠保存 |
| 来源限流及主动暂停 | 当前控制状态 | 原最小来源控制持久化 |
| 正式判断及经济依据 | 必要运行计算状态 | 由相应业务 owner 可靠保存 |
| Backtest 1s 数据集 | 有界分块读取 | 原独立文件及数据库管理机制 |

普通行情库是可重建的历史数据存储，不是正式交易账本。普通缓存回收、数据库行情更正或重建，不得丢失、替换已经形成的正式判断、模拟观察、订单执行及经济价格依据。

### 15m 行情持久化

- 长期保存正常使用过程中实际取得、经过可靠验证的各交易对已完成 15m K 线。不主动下载全部历史年份，不设置普通历史行情自动过期、冷热分层或定期归档机制。容量和磁盘性能待验，磁盘不足不自动删除正式依据。
- 已完成根必须具有本模块要求的完成证明、准确根身份、字段合法性、时间及来源证据。不得因本机时间跨过 K 线结束时刻、REST 返回成功或记录已经存在数据库而直接认定其可靠完成。
- 当前形成根只更新内存中的合法不可变版本。直接累计更新不得重复叠加成交量及成交金额；已经可靠完成的根不被迟到形成更新降级。
- 正常实时完成根可单根保存；历史获取采用有界批量保存，不为每根历史 K 线建立单独持久操作任务。
- 同身份同内容重复取得时复用，不重复插入；同身份不同完成内容保留必要冲突依据并限制实际依赖范围，不采用最后写入覆盖、任选来源或价格容差吞掉冲突。
- 可靠来源更正应有准确原身份、旧新内容、修订及更正依据。普通行情无需永久保存全部无关更新历史，但不得丢弃仍需要的冲突、质量及正式业务证据。
- 来源、时间单位、半开区间、OHLC、量额、主动买入量额、成交笔数及真实零成交语义遵循 [时间](#time) 和 [质量](#quality)。
- REAL 结束周期时，公共 15m 行情库及兼容共享缓存不随该周期详细交易历史清除；不得影响其他用途的独立正式依据。

### 按需建立的 30 天内存窗口

每个实际需要普通 15m 缓存的交易对独立采用最近30天时间窗口，工程初值为30×24小时，对应最多2880个已完成15m时间位置；当前形成根独立管理。

时间窗口以可信当前时间所对应的该交易对最近应完成根边界确定，不以数据库最后一条记录的时间或实际存有的记录条数倒推。时钟不可信时不伪造新的有效时间边界。

- 建立实际缓存需求时优先从 PostgreSQL 加载该交易对最近30天已有可信完成根；不为填满2880根而下载历史。无合法持续需求时可释放普通缓存，在用引用及在途工作仍有界；长期可信完成根不随周期、窗口或缓存删除。
- 时间范围内有缺失时保留准确缺口，不使用更早数据凑足条数。
- 新的可信完成根进入相应窗口，超出时间范围的普通旧根移出常驻缓存，数据库继续保留。
- 30天以前的合法历史需求直接按需查询数据库或有限获取缺段，不将全部旧数据重新放入常驻缓存。
- 正在使用的固定输入及必要临时工作块继续受到原引用保护；普通窗口淘汰不能使正在使用的不可变输入发生变化或失效。
- 常驻缓存时间窗口、临时读取块、必要内容修订和在途数据均须有界。资源不足时明确等待或受限，不以永久引用或扩大普通缓存掩盖资源问题。
- REAL、Shadow、图表等兼容消费者共享只读行情内容，不为每个运行或页面复制一整份历史缓存。

30天是普通常驻缓存的技术初值，不是用户可调交易参数，不是历史查询上限，也不限制正式策略的 N、CLOSED_OFFSET(k) 或合法恢复范围。

超出常驻缓存的正式需求仍可按原合同分块读取或获取，资源不足明确受限，不暗中修改策略参数、缩短合法范围或改变指标种子。

不引入通用 LRU 平台、缓存命中率管理页面、全量周期刷新或专门缓存清理任务体系。具体 Java 数据结构及并发实现留编码前实施方案确定。

普通固定内容临时引用保护在用块，消费者已取得独立实际依据后释放临时引用，不把长期历史引用变成永久缓存锁。超预算等待或受限；普通获取游标、WS 会话及下载进度不建永久任务账本。

### 写入与缓存算法

```text
onClosed(root, value, proof):
    compare exact root/content against verified head
    if same: reuse
    if conflict without proven correction:
        isolate immediately; retain necessary issue/evidence
        publish invalid quality head; return CONFLICT
    publish immutable verified content/quality as applicable
    persist trusted closed root in bounded transaction
    # write failure: keep trustworthy bounded memory, mark DB failure
    # dependent formal evidence saved by consumer, not cache pointer
    boundary = floor(trustedNowUs / 900000000)*900000000
    evict ordinary positions before boundary - 30*24h
    protect active fixed references under total budget
```

根头、实际必要修订及质量依据按原键可靠一致保存；普通批量写及网络不占 REAL 门。发现失效先隔离，保存失败不复用已失效旧头。缓存不以存有条数凑窗口；无可信时间不推进边界。

[完成根表](../03-DATABASE.md#table-market-kline-15m) · [质量依据](../03-DATABASE.md#table-market-quality-issue) · [验收](../04-DEVELOPMENT.md#verify-market-storage)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="fixed-input"></a>

## 7. 固定交付、正式证据及用途隔离

以下为必须实现的逻辑 DTO 合同；最终 Java 组织允许兼容调整。

| 对象 | 必须说明 |
| --- | --- |
| MarketDemand | 稳定需求及消费者身份、用途、symbol／粒度／字段、有限范围、allowedFrom／knownThrough、LIVE或HISTORY方式及来源政策 |
| MarketSnapshot | 固定内容身份／schema／适配修订、实际值或受保护分块、截取时刻／接纳高水位、来源、实际覆盖、缺口／冲突、能力和质量 |
| CandleValue | 根及更新身份、区间／FORMING或CLOSED／完成证据、contentThrough、OHLC、baseVolume、quoteVolume、takerBuyBase、takerBuyQuote、tradeCount及字段可用性 |
| Coverage | 请求与实际连续子区间、缺段／冲突、合法起点前样本不足、直接根或细根聚合的证据路径；行数不代替网格 |
| PriceEvidence | symbol／单位、priceKind、真实成交或承接证据、成交时刻或已知区间、目标用途／时刻、接收／核验与来源修订、有效性／原因、政策修订 |
| InputAvailability | AVAILABLE／INSUFFICIENT_RANGE／UNKNOWN／NOT_APPLICABLE及准确reason、affectedPaths和范围；附带旧值可诊断，不可用它执行 |

CandleValue 校验统一见 [质量](#quality)。

- 同一可信原行情内容可以被多个兼容用途共享，但各消费者独立核准确 symbol、allowedFrom、knownThrough、evaluationAt、acceptedSeq/epoch、实际范围、来源能力、内容修订、覆盖、质量及可知性。非整桶合法起点不补起点前前缀。
- 最近30天常驻缓存、1000根近期准备和浏览器展示窗口不改变任何运行的合法计算起点。
- 图表取得的启动前历史不自动成为 REAL、Shadow 或 Backtest 的正式指标输入，不因缓存中已有较早内容而额外预热。
- 15m图表可以直接使用合法15m来源，不为展示强制从1s重新聚合；正式计算则继续使用原合同允许的准确输入路径。模拟所需合法1s聚合和观察规则保持。
- 不因已有15m完成根而替代必要1s行情、倒推当时形成值或模拟盘中成交。
- 正式轮取得固定实际值及必要可信前态，不持有稍后读取最新缓存的可变句柄。普通缓存更新、淘汰、历史补齐或图表加载不改变已经固定的正式输入。
- 图表最新价格、15m close 或浏览器收到更新不证明正式当前成交价格有效；低流动性交易对不自动放宽价格年龄、不造新成交；原当前价年龄、来源覆盖、真实报价及 BNB 三用途估值证据保持。
- [止损](STRATEGY.md#stop-loss)继续按正式轮及合法当前成交价格判断，不利用图表高低价、历史补齐或前端事件补触发旧止损。
- Market 只在共同真实短门内发布必要不可变价格及质量修订；网络请求、批量持久化、历史分页、图表通知及大计算不占用该门，不引入新的交易发送门。

固定快照持有实际不可变值或受保护分块；更新不能替换已交付值。引用失效返回 CONTENT_GONE，不拿新内容补原身份。正式轮由 Strategy 按 [留存规则](STRATEGY.md#history) 保存实际输入、来源、质量、版本、指标前态/结果、聚合区间及种子等必要证据；Trading 保存原模拟观察依据，Portfolio 保存经济价格证据及实际使用修订。仅 hash 或可淘汰缓存指针不足；同轮共用真实依据可一份多引用。普通无动作轮不强制保存完整判断明细，但必要状态及恢复证据可靠保存。

### 独立历史数据集边界

Backtest 继续采用独立1s历史数据集、数据库管理信息及本地固定正文文件。

- 创建新数据集仍由 Backtest 数据集管理入口发起本次明确历史获取，Market 不把已有普通缓存冒充本次新获取。
- 不将大范围 Backtest 1s 历史写入普通 Market 行情库或长期常驻内存。
- 数据集正文、来源、内容身份、完整性及质量固定，后续回测共用只读数据；不同运行的资金、策略计算状态、订单及经济结果独立。
- 不将 Market 15m数据库作为 Backtest 正式盘中输入的替代来源。
- 保留原数据集保存、READY 判定、固定条件、分块读取、活动引用保护、删除、历史检查点及可信续跑机制。
- 图表历史加载、Market 缓存更正及清理不改变已保存数据集及既有回测结果。
- 不改变原模拟成交模型、历史时钟或禁止使用未来数据的规则。

具体数据集物理文件格式、压缩及分块方式继续留相应详细设计和实施方案确定。

<a id="java-market-input"></a>

### Java 公开接口及 DTO

```java
interface MarketInputApi {
    DemandView register(MarketDemand demand);
    PrepareView prepare(PrepareRequest request);
    PrepareView readWork(DemandKey demand, WorkId id);
    void release(DemandKey demand);
    MarketSnapshot freeze(FixedInputRequest request);
    CandlePage readFixedPage(DemandKey demand, FixedContentId id, FixedPageRequest page);
    void releaseFixed(DemandKey demand, FixedContentId id);
}
interface MarketDatasetInputApi {
    PrepareView prepareNewDataset(DatasetInputRequest request);
    CandlePage readAcquiredPage(ConsumerId consumer, AcquisitionId id, FixedPageRequest page);
    void releaseAcquisition(AcquisitionId id, ConsumerId consumer);
}
```

| DTO | 字段与类型（? 为按用途可空） |
| --- | --- |
| MarketDemand | demandId:Id, consumerId:Id, scope:RunScope?, symbol, purpose, granularity:15m/1s/TRADE/QUOTE, fields:Set, range:Range?, allowedFrom:TimeUs?, knownThrough:TimeUs?, mode:LIVE/HISTORY, policyRevision；运行固定输入须明确合法起止 |
| PrepareRequest / DemandView | demand:DemandKey, requestId, range, sourcePolicy, originalWorkId? / demand, sourceRefs, coverage?, availability |
| FixedInputRequest | demand, requested:Range, fields, evaluationAt, knownThrough, allowedFrom, inputEpoch?, acceptedSeq?, granularity, requiredCapability, policyRevision；LIVE 的实际高水位由 Market 固定/校验 |
| MarketSnapshot | fixedContentId, schemaRevision, adapterRevision, sourceRefs, cutoff:{evaluationAt,knownThrough,inputEpoch?,acceptedSeq?}, coverage, availability, actualValues 或 protectedBlocks；实际不可变 |
| CandleValue | rootKey:{market,sourceSemantic,symbol,interval,openAt,boundaryPolicy}, endExclusive, contentId, contentRevision, completion:FORMING/CLOSED, completionBasis?, contentThrough, sourceEventAt?, receivedAt?, acceptedAt?, acceptedEpochSeq?, open/high/low/close:Decimal?, baseVolume/quoteVolume/takerBuyBase/takerBuyQuote:Decimal?, tradeCount:IntegerText?, fieldQuality, priceKind |
| Coverage | requested:Range, covered:Range[], gaps:Gap[], conflicts:Gap[], insufficientBeforeStart:Boolean, path:DIRECT/AGGREGATED, actualSourceEvidence |
| InputAvailability | status:AVAILABLE/INSUFFICIENT_RANGE/UNKNOWN/NOT_APPLICABLE, reasons:Reason[], affectedPaths, actualRange |
| FixedPageRequest / CandlePage | bounded limit, fixed cursor? / fixedContentId, actualValues, nextCursor?, coverage |
| DatasetInputRequest | acquisitionId, consumerId, symbol, range, granularity=1s, fields, sourcePolicy, resourceBudget；Backtest 自管 datasetId/READY |

TimeUs/Decimal/Id 按 [SYSTEM](../02-SYSTEM.md#http-contract)。HISTORY 用固定数据/获取结果按历史钟截取，不造实时 epoch/seq。固定输入读取/释放均核原需求消费者、scope/symbol、固定内容及游标，获取页也核原消费者。freeze/readFixedPage 不隐式取数；缺证显式受限，CONTENT_GONE 不回退新缓存。新数据集明确新获取，不以普通缓存替代。

| 调用方 | 业务用途 |
| --- | --- |
| Strategy | 固定合法 15m/必要1s、价格，纯组件不调用 |
| Portfolio | 独立经济、实际估值 |
| Trading | 原执行报价、模拟观察依据 |
| Backtest | 新1s获取、读取块、自己保存固定文件 |
| Shadow | 合法公开输入、实际实时栅栏 |

```text
freeze(request):
    fix actual legal demand, allowed range, capability, cutoff
    read immutable published head / fixed blocks
    validate each root/field, coverage, time, revision, purpose
    return actual values and accurate missing evidence
    consumer saves required real evidence then releases reference
```

[固定输入验收](../04-DEVELOPMENT.md#verify-market-input)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="prices"></a>

## 8. 当前价、执行报价与历史价格证据

| 用途 | 必须匹配的证据 | 不可替代 |
| --- | --- | --- |
| 交易对策略15m／1s输入 | 原快照可知范围、字段与实际FORMING/CLOSED能力 | 后来终值、未来根或别用途缓存 |
| 基础资产当前估值／止盈止损观察 | 有证真实成交close或后续新成交，适用年龄／尾部覆盖及业务截止 | 15m旧close或持续零秒承接价冒充新成交 |
| 交易对真实执行参考 | 本次所需有效best ask／bid、最新成交提醒及各自源质量 | 用Kline close满足必须盘口证据；提醒价缺失例外不放宽其他报价 |
| 模拟建单参考 | 共同模拟模型规定的合法此前已知细根证据 | 目标秒未来close、真实账户私有费率 |
| 公共BNB当前估值及预计卖费／历史费／适用外部流 | [BNB 三类用途](#bnb-prices)对应独立目标时刻的价格证据 | 一项getLatestPrice输出混供三种时点 |

连接健康、流消息新鲜、范围完整和真实价格当前性分别判断。Kline事件时间／闭时不是精确末笔成交时刻；有成交的完整1s仅证明末笔在该区间，记lastTradeInterval和年龄上界 `evaluationAt−该秒openAt`，不能伪造更精确lastTradeAt。零成交消息不更新真实成交年龄；旧完成历史根不因距离今日很远就失效。

保留并按当前交易对应用的待验工程政策为：`public-kline-r01`在1s流连续3s、15m流连续6s无合法更新时STALE（达到即陈旧）；`current-price-r01`当前成交年龄上界须小于3s且必要尾部连续，达到3s为STALE_PRICE。实时还核当前1s流，Backtest只按历史截止／覆盖而非墙钟连接。没有足够细价格则CURRENT_PRICE_UNPROVEN，适用历史信号仍可用。参数均`IMPLEMENTATION_UNVERIFIED`，不是交易所保证、Candidate统一TTL，也**不是BNB当前或历史价格政策**；来源实测后变更需版本和回归证据。

时钟跳变不能刷新年龄，无法可靠比较来源时间时CLOCK_UNCERTAIN。失效按symbol／用途／字段／目标范围传播，Market不返回全局交易READY；消费者最终合取自身必要依据。

<a id="bnb-prices"></a>

### B-03：公共 BNB 三类价格用途

BNB 只读价格支持公共实际储备当前估值、预计卖费及实际费用/必要公共外部流的历史价值。公共 BNB 不进入任一 REAL 周期实际资产 NAV；当前账户权益仅按实际资产估值展示。模拟用固定基础资产/USDT 费用模型，不使用公共或虚拟 BNB。保存每次准确用途及目标时点；不为 BNB 建完整 15m 图表或 30 天策略缓存。

| 用途 | 目标时点与owner | 缺证处理 |
| --- | --- | --- |
| 公共 BNB 当前储备估值／REAL_BNB_EXIT_FEE_CURRENT | 当前公共储备展示或预计 BNB 卖费估值时刻，使用有证当前BNBUSDT价 | 只限制公共储备估值或实际依赖该价的 P/H/退出保护价；不把 BNB 或预计费当0；无关行情与独立运行 NAV 不因此失效 |
| REAL_BNB_FEE_HISTORY | 原Fill／fee有证经济发生时刻，支持原fillRoot完整成本／净收益 | 原币扣费可先保存／应用，依赖历史价值的成本/P/H/净利待核 |
| REAL_BNB_FLOW_HISTORY | 适用公共外部流的有证实际生效边界，支持必要实际价值/来源；活动运行流锚另核其所属资产 | 真实外部流照存，必要价值或实际依赖待核，不用到账后价倒填；公共 BNB 流不直接改变运行 U/v/H_nav |

同一真实成交证据可以在分别满足目标／政策时复用，但不能因symbol相同就直接复用另一时刻的fee价或当前价。业务时间来自交易／流原事实，Market不从账户余额变化猜发生时刻。

Market只供价格及质量，预计费用数量/可靠收费依据、完整share合法卖量及P/H由 Portfolio 的完整经济接口提供（见 [Strategy 经济输入](STRATEGY.md#economics)；P03 联合细化）。预计卖费不产生实际BNB/USDT资产变化，不改写原买费历史成本；成交后按实际费用及原业务时点历史价结算，不能用预计费引用替代实际费证据。

#### 来源能力与不可变证据

只使用有证 Binance Spot 公开 BNBUSDT 真实成交来源，单位 USDT/BNB。当前方向为逐笔成交流或具有可信响应边界的公开最近成交；历史方向为原始成交历史/官方原始成交归档。aggTrades 只有在适配能力证明其内部价格、原成交范围、时间和顺序不穿越目标边界时才可作等价证据。具体端点未验，不要求私钥或 BNB 交易，也不以未经证实的第三方价格替代。

每版来源能力明确：市场/symbol、原字段/单位/时间分辨率、ID 唯一范围及有证排序、分页包含边界/上限/重叠、完整区间证明、聚合含义和归档格式。数值 ID 连续、checksum、短页或 HTTP 成功均不自行证明最近性。缺这些实际来源能力时返回 SOURCE_UNVERIFIED，不按来源名称假定通过。

每次价格使用固定实际 price、原成交/聚合身份及原值、事件可能时间区间/精度、目标与用途、source/capability/policyRevision、覆盖/接缝/顺序证据、接收核验和发布边界、有效性及原因。引用过的证据不覆盖、不依赖普通缓存；价格不按订单 tick 或 UI 位数重舍入。

#### 有限设计政策 bnb-price-r01

| 用途 | 选择及可知条件 | 时距拒绝边界 |
| --- | --- | --- |
| 当前储备估值／预计BNB卖费 | 本次截取前已收到、核验及发布，在其有证实时前缀/响应边界内最新的真实成交 | 包含源时间及可靠时钟不确定度的年龄上界严格小于5秒；达到5秒失效 |
| 历史 fee | 原手续费业务边界之前或当时的最近有证真实成交，满足本节历史最近成交规则 | 最坏年龄不超过60秒，超过不沿用 |
| 历史 flow | 原适用外部流生效边界之前或当时的最近有证真实成交；如实际依赖流前锚，须与该估值时点一致 | 同一60秒上限；价格合法不证明流本身的经济顺序 |

5秒/60秒是本版本的**有限设计政策，尚未实测**：当前保持短时输入并在实际动作重检，历史只接受一分钟邻域内可证明最近性的真实证据，超过即缺价。它们不是从 Binance 活跃度推导的保证，不承诺任何时刻有可用价格，也不复用基础资产的3秒政策。适配/延迟实测不满足时保持受限；调整须新 policyRevision、说明时距对估值及保护的影响并回归验证，不能运行中临时放大、择有利价或退回旧 close。此政策是技术设计，不增加用户可调交易策略阈值。

归一为微秒不增加源精度。源毫秒字段只有在其舍入/截断语义已证时才可确定可能发生区间；目标也保原精度和界限，不把补三个0当跨源先后证明。最坏年龄为目标最晚可能时点减成交最早可能时点，再纳入适用时钟不确定度；先证明非未来性，不把负年龄截成0。单位、区间或时钟不可证分别返回 TIME_UNPROVEN/CLOCK_UNCERTAIN。

当前流须无未解接缝/冲突；heartbeat、重复成交、读缓存和重新显示不刷新真实成交年龄。重连先取新的合格当前证据，不能凭 CONNECTED 复用旧价。当前有效期在适用估值、T-ACCEPT、风险应用和真实发送 H 最后检查时重新计算；即使没有新消息或计时任务尚未运行，年龄到5秒仍失效。重启须重建可信时钟/当前来源，不续用旧单调锚。

#### 历史最近成交与同时间证明

1. 固定原 fee/flow 事件、业务目标边界、精度/顺序和政策，不把读取/后来核清时刻改成业务时刻。
2. 有界请求覆盖目标可能区间及最早目标之前60秒；按准确端点语义包含必要等号边界。必要邻近后继只用于证明右边界完整，绝不用于估值。不能因半开请求在目标同时间处截断而漏掉需要核查的同时间成交。
3. 覆盖证明须从查询左边界到目标完整，尤其候选至目标之间、分页接缝及同时间桶。候选存在但后面缺页为 COVERAGE_UNPROVEN；时间桶饱和且无有证 ID 分页为 SATURATED_BUCKET，不跳 lastTime+1ms。
4. 在符合全部已证先后的成交中选唯一最近值，非未来性须针对实际目标可能时点证明。完整范围无候选为 NO_TRADE_IN_WINDOW，超龄为 HISTORICAL_PRICE_TOO_OLD；缺覆盖不能说“没有成交”。
5. 保留足以复核最近性的实际邻近记录、边界、顺序与完整性证据，随原经济引用在适用留存期间可靠可读，不只留 hash。

BNBUSDT 内部 tradeId 的有证顺序不证明它与其他 symbol 的 Fill 或子账户划转的跨来源顺序。同 timestamp 取最大 BNB ID，只有来源排序可信且目标已证在整个桶之后才成立；不同 symbol/端点 ID 大小不可比较。

目标与 BNB 时间桶重叠而跨源顺序未证时，不任取桶尾，也不能忽略桶内成交后声称前一桶“最近”。只有覆盖完整且**所有可行顺序中的合法最近候选均存在、均满足60秒上限，并给出同一无损价格**，才可记录 VALUE_UNIQUE_ORDER_UNPROVEN 及候选集合，供只依赖价格值的计算。只要有一种可行顺序无合格价、超龄或价格不同，就返回 ORDER_UNPROVEN/相应失败。不得以平均、最大/最小价或收到先后替代。

该价唯一证明不证明 flow 与 fee 的资产先后；B-05 仍独立核实际影响运行的流前 E/U/v。价格可唯一而所需经济先后不唯一时，相关流继续待核。

#### 原证据修订与经济差额

同源同成交身份同内容为重复，异值保留冲突。有证后继更正才记录新值、旧值、理由及 sourceRevision，跨源冲突不按更高/更近价选赢家。policyRevision 变更不是源更正，既有应用不自动按新政策重估；需要适用性和原事件证据才能形成明确修订。

已有原币费数量和归属可靠时可先应用；仅缺历史估值不反向否定实际 BNB 扣量、独立有证的 USDT 分类或当前 NAV。补价由原 fillRoot/application 应用差额：0.01BNB 价300→400使买费价值3→4，经济成本增1；新增 ΔBNB=0、真实 ΔUSDT=0。已部分退出则按原数量/成本分配更正全部必要后继，不再扣币、不再扣1USDT。公共当前估值用实际数量和有效当前价；纯 BNB 历史费值更正不改变本运行实际资产 NAV，不二次扣资产。

实际运行 NAV 不包含公共 BNB。若更正确实影响运行所属 USDT/基础资产、负担、归属或该运行估值/流锚，则沿 Portfolio 原精确闭包处理，不能把估值差当真实 USDT 收支。已结束 REAL 的冻结成绩不重算，不追补只影响旧成绩的历史费值；仍有当前公共或活动运行实际影响按原根处理。

适用 flow 历史价修订走准确原流根及适用授权根，仅在确有运行资产/流锚依赖时重核其后继闭包；不新建转账、不重加原币。缺前序时存事实和待核，不以当前价重设 U/H_nav。后来历史补证不证明 Strategy/Shadow 当时已收到，不补旧正式轮、停机模拟成交或 H；H 转换由经济合同按同 basis 证据处理。

#### 价格发布、接纳与发送 H

网络接收、解码、来源核验在 REAL 短门外；已准备的新可靠价格、冲突或失效在同一短门下发布 Market 自有 price/qualityRevision。Market 不调用 Trading/Portfolio 私有服务，不先持其他模块锁再入门。所有依赖旧修订的资格立即不再适用；资产/风险重算可在门外进行，最后提交须再核价格及资产/费/flow/pending 头。

实际依赖预计 BNB 卖费的动作，其当前价格及可靠费用依据同为 T-ACCEPT/发送 H 的必要依赖；先变更或到期则旧费用保护结论失效，H先发生保原可能已发责任。新当前价只进入新的合法观察，不回填旧正式Strategy H，不重估已证历史买费；basis变化仍按经济合同的兼容与冻结规则处理。

T-ACCEPT 和发送 H 都核原授权、适用当前价格修订/年龄、资金/经济/风险与所有影响头。更新先于 T-ACCEPT，则接纳不能用旧依据；接纳后、H前更新则原请求保留但不能沿旧风险越H；H先合法发生则保原发送责任，后续只约束未来动作。具体顺序共用 [SYSTEM](../02-SYSTEM.md#coordination)，不建立第二发送门。若要复用计算，必须证明本动作全部依赖和数值结论仍成立并发布新适用依据，不以“价格还是正数”跳过新修订。

当前价自然过期也在最后检查失败，无需等待额外修订通知。当前价失效不抹已证历史 fee 价；历史价更正只失效其依赖根。恢复价格不解除 NAV 锁存或本人自动恢复门。保证仅覆盖本机已知、核验和发布的先后，不宣称与未观察外部变化原子同步。真实源能力、并发、时钟及崩溃实现仍未验。

<a id="java-market-price"></a>

### 价格接口与判定算法

```java
interface MarketPriceApi {
    PriceResult readPrice(PriceRequest request);
    PrepareView preparePriceEvidence(PriceEvidenceDemand demand);
    PriceHead readHead(PriceDependency dependency);
}
```

| DTO | 字段与约束 |
| --- | --- |
| PriceRequest | symbol, purpose:PricePurpose, kind:TRADE/BEST_ASK/BEST_BID, target:TimeInterval, knownThrough, policyRevision, demandId?；历史 fee/flow 必有原事实身份和精度；LIVE 核实际接纳截止 |
| PriceEvidenceDemand | 原 demandId/requestId、symbol、用途、事实身份、目标区间、政策、有限预算；明确准备，不在 readPrice 隐式联网 |
| PriceResult | availability, evidence?, priceHead?, diagnosticValue?:Decimal（不可用旧值仅诊断） |
| PriceEvidence | evidenceId, symbol, unit, kind, price:Decimal, source/capability/policyRevision, sourceIdentity, sourceValue, eventInterval:{earliest,latest,precision}, target, orderProof, coverageProof, receivedAt?, acceptedAt?, epochSeq?, ageUpperUs?, validUntil?（可证时）, valueStatus, reason? |
| PriceHead | symbol/purpose/kind, priceRevision, qualityRevision, currentEvidenceRef?, reason?, applicableTimePolicy |

PricePurpose 区分 CURRENT_TRADE、EXECUTION_ASK、EXECUTION_BID、SIMULATION_REFERENCE、PUBLIC_BNB_CURRENT、REAL_BNB_EXIT_FEE_CURRENT、REAL_BNB_FEE_HISTORY、REAL_BNB_FLOW_HISTORY、实际其他估值。报价证据能力未证不得套成交年龄代替。

```text
selectPrice(request, fixedEvidence):
    require correct symbol/purpose, verified source capability, nonfuture
    if live:
        require necessary tail coverage, no unresolved conflict
        ageUpper = targetLatest - sourceEarliest + clockUncertainty
        require original purpose policy; no carried price as new trade
        return actual trade/quote evidence
    if historical BNB fee/flow:
        require full left-to-target coverage and same-time boundary
        candidates = all feasible latest predecessors
        if any order lacks candidate or age > 60s: reject
        if distinct exact prices > 1: ORDER_UNPROVEN
        return unique or VALUE_UNIQUE_ORDER_UNPROVEN proof
    return corresponding legal historical reference
```

T-ACCEPT/发送H前只读已发布不可变头并重算时间有效性，不调用 prepare/网络。历史价格修订由消费 owner 沿原根处理。详见 [验收](../04-DEVELOPMENT.md#verify-market-price)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="chart"></a>

## 9. Market 行情页面、图表与历史浏览

Market 页面以工作窗口固定交易对 15m 行情图表为主要展示区域，使用现有 Vue + ECharts 技术方向。

参考 Binance 的布局和交互体验，不要求复刻其完整图表平台或指标系统。

| 区域 | 功能 |
| --- | --- |
| 顶部行情信息 | 当前交易对、15m、最新行情价格、必要连接及质量提示 |
| K 线主图 | 15m K 线、MA7、MA25、MA99、最新价格标线 |
| 成交量副图 | 基础资产成交量柱、Vol(当前基础资产)、Vol(USDT)、成交量 MA5/10、主动买入成交额占比（轻量信息展示） |
| 光标信息 | 对应时间、OHLC、涨跌幅、振幅、成交量、主动买入成交额占比及展示指标值 |
| 图表交互 | 十字光标、主副图同步时间轴、拖动、缩放、返回最新行情 |
| 行情状态 | 来源、连接、更新时间、质量、缺口、限流及必要持久化状态，详细信息可折叠 |

图表根据实际显示宽度及缩放比例自动确定可见 K 线数量，不提供80根、160根、200根等显示数量选择器。

默认跟随最新行情；本人正在查看较早历史时保留其查看位置，不因实时更新强制跳回最新。提供轻量返回最新行情能力。

主图及成交量副图可使用简单显示开关或折叠能力，不需要通用图表布局编辑器。

不提供 DMI、ADX、额外专业指标副图、任意周期切换、工作窗口内部币种切换、跨币种图表/排行、画线工具、日期搜索页面或独立历史行情研究页面。

公共 BNB 仅获取当前储备估值、预计费、实际历史费及必要公共外部流估值证据；不进入运行 NAV，不追补只影响旧成绩的费价，不建 BNB 策略、完整图表或30天缓存。其他资产仅按实际需要估值。[B-03 当前/历史价格政策](#bnb-prices)、时间与顺序证据保留。必要 BNB 估值及其他原 Market 状态查看能力继续保留，不因简化图表而删除；未使用的数据需求可以明确显示未启用，不为填满状态栏额外获取行情。

### 图表历史浏览及有界加载

允许本人通过拖动或缩放图表查看更早的历史15m行情，不设置30天或一年的人为历史查看期限。

读取顺序为：

浏览器已有窗口 → Market 兼容内存缓存 → PostgreSQL → 按需获取 Binance 缺失历史。

首次图表读取最近1000个已完成15m时间位置及当前形成根，实际返回可信已有内容和准确缺口。1000个位置包含展示指标所需的前置历史，不另外自动下载额外98根。

图表首次建立展示需求或长时间无需求后重新进入行情页面时，可通过独立有界准备命令取得实际需要的近期内容；不因每次普通刷新、组件重挂或连接恢复重新下载同一范围。

本人拖动至当前历史窗口边界、确实需要更早内容时：

1. 优先读取已有浏览器及本地可信历史。
2. 本地缺失时，由前端发起独立的有界历史准备命令。
3. 每批新增历史范围暂定最多1000个已完成15m时间位置，必要前置计算范围计入该批及整体资源预算。
4. 校验、保存并取得实际内容后，更新图表窗口。
5. 不因一批完成自动循环下载之后所有更早历史；下一批须来自实际新增查看需求。

普通 GET、HEAD、SSE、页面刷新及恢复性补读继续保持只读，不隐式访问 Binance 获取新历史、启动正式判断或创建业务任务。

拖动触发的准备操作须使用原受保护的显式业务命令能力，不新增匿名写入口，不要求本人每次拖动再弹出确认框。

同一图表的历史加载保持有界在途工作；连续拖动、重挂及重复请求不得形成请求风暴。同区间兼容请求复用原工作及其剩余预算，不以换请求身份绕过失败退避或来源限制。

失败时保留已有可信历史及真实缺口，显示必要原因；不得以插值、前值或零值制造连续行情。关闭页面后不新增无需求的历史工作，已有在途获取按原有界取消或合法收尾规则处理。

此为对原 Market 当前行情页的有限历史浏览扩展，不恢复已取消的独立历史查询页面，不增加 Market 另存 Backtest 数据集入口。

### 浏览器工作窗口

浏览器采用有限展示工作窗口，不随历史拖动无限累积已经查看的数据。

工程初值：

| 项目 | 初值 |
| --- | --- |
| 初始近期历史 | 1000个完成根位置 |
| 单批新增历史 | 最多1000个完成根位置 |
| 浏览器工作窗口 | 最多约3000个完成根位置 |
| MA99 前置计算范围 | 最早可见计算位置之前最多98个必要位置 |
| 当前形成根 | 独立最新版本 |
| 可见数量 | 根据屏幕宽度及缩放自动确定 |

必要前置指标数据包含在窗口预算中，不因为保留均线而无限扩大浏览器工作集。缺失位置也应反映在时间窗口中，不拿更多旧记录填补时间缺口。

达到窗口容量时释放远离当前查看位置的普通历史内容，避免影响正在查看的可见范围及必要前置样本。之后向左、向右或返回最新时，重新读取相应已有内容即可。

查看较早历史时可以只维护必要最新行情状态及当前历史窗口，不要求把整个后端30天缓存或长期数据库历史传输给浏览器。

窗口参数是内部技术初值，实际资源和交互性能验证后允许合理调整，不提供专门缓存大小、图表根数或历史分块设置页面。

### 实时图表刷新

Market 实时图表采用行情驱动的增量更新，不采用普通页面固定5秒全量刷新。

复用原 REST + SSE 技术方向：

- 首次加载通过只读查询取得有限、固定的图表行情快照。
- 已发布的合法15m形成根变化通过原 SSE 能力通知或传递必要有限增量，前端更新当前根及受影响的展示指标。
- 可靠完成后固定上一根完成内容，按实际来源追加下一根形成根，同时按前述规则保存已完成根。
- 不为每次形成更新重新查询数据库、重新下载全部历史或传输整个图表窗口。
- 使用根身份、内容修订及必要快照边界协调初始读取与实时更新，避免快照和订阅接缝遗漏完成根、重复追加或旧内容覆盖。
- 慢客户端可以合并中间形成更新；遗漏必要完成根、发生来源更正或无法证明修订接续时，重新读取权威窗口或相应必要范围。
- SSE 连接、队列、消息及恢复读取保持原有界资源规则，前端显示不能阻塞 Market 接收、正式保存或业务执行。
- 普通读取失败保留最后可信画面及实际时间，显示陈旧、未核或断连状态，不因浏览器显示刷新而刷新行情本身的有效时间。

正常15m图表更新预期约2秒，实际取决于来源推送、核验、网络及渲染条件，不承诺固定端到端延迟，不新增每2秒主动访问 Binance 的轮询任务。

原正式策略评估默认15秒且可配置；其他普通业务页面默认5秒展示；原1s模拟观察和行情质量时钟均保持。图表通知不触发正式轮、止损、交易候选或 H 推进。

### 展示指标规则

图表展示指标在前端根据合法15m行情计算，不建立指标数据库表，不注册为 正式 Strategy 组件，不参与正式交易判断。

| 展示项 | 定义 |
| --- | --- |
| MA7 | 最近7个连续有效15m收盘价的算术平均值 |
| MA25 | 最近25个连续有效15m收盘价的算术平均值 |
| MA99 | 最近99个连续有效15m收盘价的算术平均值 |
| Vol(当前基础资产) | 对应K线实际 baseVolume |
| Vol(USDT) | 对应K线实际 quoteVolume |
| 主动买入成交额占比 | 同一K线同一可信版本的 takerBuyQuote / quoteVolume × 100%，分母须大于0 |
| 成交量柱状图 | 对应K线实际 基础资产成交数量 |
| 成交量 MA5 | 最近5个连续有效15m的 baseVolume 算术平均值 |
| 成交量 MA10 | 最近10个连续有效15m的 baseVolume 算术平均值 |
| 涨跌幅 | (close−open)/open×100% |
| 振幅 | (high−low)/open×100% |

K 线颜色根据本根 close 与 open 比较：上涨绿色、下跌红色、相等采用中性表现。成交量柱与对应K线颜色一致。

上述颜色定义仅用于图表展示，不替代 S03 对相邻前一根完成收盘价的原比较规则，也不构成红绿事件交易信号。

Vol(USDT) 必须直接使用实际成交额，不使用 baseVolume×close 估算。不增加 USDT 成交量独立副图或成交量单位切换器。

主动买入成交额占比在成交量副图信息栏轻量展示，默认显示最新K线（包括当前形成根）的实际合法占比，十字光标选中历史K线时显示该根对应占比。可用轻量比例条辅助观察，剩余占比为 100% 减去主动买入占比；不新增独立副图。复用已有 takerBuyQuote、quoteVolume 字段在前端计算，不增加数据库字段、行情接口或额外获取需求。两字段须同根、同版本且质量合格，分母为零、必要字段缺失或不可信时显示不可用，不填0、不估算或使用其他根的值。该比例与 S08 使用相同原始行情量额口径，但仅供人工观察；不读取策略阈值、不展示为正式信号判断结果，前端舍入值不得回流正式 S08 判断。

当前形成根使用其实际合法当前值计算相应临时展示指标。实时形成更新只改变受影响结果；完成根追加、历史补充或可靠更正时按相应必要范围重新计算。

历史不足、缺根、冲突或必要字段不可用时，相应均线或信息显示不可用，不填0、不使用前值或跳过缺根凑足样本。已有独立可信行情及指标仍可正常展示。

图表允许使用其合法展示范围内较早的15m历史计算均线，但不得将这些数据用于原正式策略的额外预热。显示数值、舍入和浏览器数值类型不回流正式经济或策略计算。

<a id="api-market-chart"></a>

### 图表 REST 及前端映射

路径相对 `/api/market/{symbol}`，只读不隐式获取。

| Method / 路径 | 请求 | 响应 |
| --- | --- | --- |
| GET /status | 无 | MarketStatus |
| GET /chart | mode:RECENT/RANGE, RANGE from,to:TimeUs, limit:1..1000（默认1000）, cursor? | ChartPage |
| GET /price | kind=TRADE | PriceDisplay（显示价非执行资格） |
| GET /events | cursor? / Last-Event-ID | [SSE](#sse-market-chart) |

ChartPage={symbol,interval:"15m",requested:Range,covered:Range[],gaps:Gap[],snapshotRevision,streamCursor,candles:ChartCandle[],forming?,nextCursor?}。RECENT 固定最近1000完成位置含前置样本，形成根独立；RANGE ≤1000位置；limit 仅约束单页返回，不缩原请求范围，游标固定原范围与内容修订，失效重读。ChartCandle={openAt,endExclusive,contentRevision,completion,open?,high?,low?,close?,baseVolume?,quoteVolume?,takerBuyBase?,takerBuyQuote?,tradeCount?,priceKind,fieldQuality}，Decimal/TimeUs/整数无损字符串。MarketStatus={symbol,revision,items:[{kind,sourceKey?,quality,connection?,lastAcceptedAt?,reason?,affectedRange?,persistenceState?}]}；PriceDisplay={symbol,price?,observedInterval?,priceKind,asOf?,quality,reason?}。

```json
{"symbol":"BTCUSDT","interval":"15m","requested":{"from":"1796054400000000","to":"1796055300000000"},"covered":[{"from":"1796054400000000","to":"1796055300000000"}],"gaps":[],"snapshotRevision":"1082","streamCursor":"epoch-A:12","candles":[{"openAt":"1796054400000000","endExclusive":"1796055300000000","contentRevision":"5","completion":"CLOSED","open":"95000","high":"95200","low":"94900","close":"95100","baseVolume":"12.52","quoteVolume":"1191020","takerBuyBase":"6.83","takerBuyQuote":"650000","tradeCount":"132","priceKind":"TRADE","fieldQuality":{"status":"AVAILABLE"}}],"forming":null}
```

页面区域自上而下为 symbol/15m/当前价格与状态、主图（OHLC、MA7/25/99、光标）、对齐的 baseVolume 副图（MA5/10、实际 Vol(USDT)、主动买入成交额占比信息）、共享时间轴及返回最新；来源状态和限制以轻量折叠区显示。无独立 USDT 副图或额外行情请求。

| 页面动作 | 接口与行为 |
| --- | --- |
| 实际进入 | GET status/chart 先展示已有；POST prepare RECENT 登记实际需求及缺段 |
| 拖动/缩放 | 浏览器→GET RANGE（内存→DB）→仅实际缺段 POST RANGE；一次有界工作 |
| 返回最新 | GET RECENT，普通读取不再下载 |
| 状态折叠/刷新 | GET status，未启用不创建需求 |
| 来源控制 | 原 sourceKey 命令，说明共享影响 |
| 离开/取消 | release/cancel；不影响其他消费者 |
| 失败/重连 | 保最后可信画面及时间，按有界读取与 SSE 恢复 |

```text
displaySeries(window):
    for each exact 15m position:
        MA_N = sum(last N consecutive valid closes)/N or null
        VolMA_N = sum(last N consecutive valid baseVolume)/N or null
        ratio = 100*takerBuyQuote/quoteVolume only same version and >0
        change = 100*(close-open)/open; amplitude = 100*(high-low)/open
        color = compare(close,open) # up green/down red/equal neutral
    # forming uses current value, no extra samples; gaps not skipped
    # correction recompute affected N-window; never feed display to Strategy
```

<a id="sse-market-chart"></a>

### SSE 事件及接缝

复用 [共同 SSE](../02-SYSTEM.md#sse-contract)。仅当前 symbol；eventId 含 epoch/sequence，业务修订独立，初始 cursor 来自固定 ChartPage。

| event type | payload | 前端 |
| --- | --- | --- |
| market.candle.forming | rootKey, contentRevision, ChartCandle | 按已证后继合并，不累加 |
| market.candle.closed | rootKey, contentRevision, ChartCandle | 准确完成根，去重；缺根重读 |
| market.quality.changed | affectedRange/fields, qualityRevision, reason | 限制显示，必要范围重读 |
| market.status.changed | sourceKey?, statusRevision, changedKinds | 有界 GET status |
| market.work.changed | demandId,workId,workRevision,state | 当前消费者查询原工作，不续取更早 |
| resetRequired | reason,currentCursor? | 重新 GET 权威窗口 |

```mermaid
sequenceDiagram
    participant V as Vue
    participant M as Market
    V->>M: GET chart
    M-->>V: fixed page + cursor
    V->>M: GET events(cursor)
    alt 可证连续
        M-->>V: 已发布增量
        V->>V: 按根/修订合并
    else 缺完成/更正或 epoch 变化
        M-->>V: resetRequired
        V->>M: 有界 GET chart/status
    end
```

不持久化 SSE 日志；慢客户端只合并可替代形成值，关键缺失重读。事件不证 DB 成功，不推进正式轮。[图表验收](../04-DEVELOPMENT.md#verify-market-chart)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="failures"></a>

## 10. 异常、价格失效与故障恢复

普通15m行情持久化失败与正式业务事实保存失败必须明确区分。

| 情况 | 处理规则 |
| --- | --- |
| 普通新完成根写入失败 | 保留实际可信有界内存内容，显示持久化受限 |
| 普通历史查询失败 | 返回可用内容及失败原因，不伪造完整覆盖 |
| 普通缓存淘汰 | 之后按合法需求重新读取或获取 |
| 普通批量保存结果未知 | 按原根身份及内容核查实际结果，不宣称已经保存 |
| 同一完成根内容冲突 | 隔离受影响内容，保留必要冲突及质量依据 |
| 行情当前性或必要覆盖失效 | 限制实际依赖动作 |
| 来源控制无法可靠保存或读取 | 保持原来源限制 |
| 正式业务依据无法可靠保存 | 沿原正式轮、经济及交易合同限制依赖动作 |

普通新增行情库写入失败本身不必使仍可信的内存行情失去可观察性，也不单独构成全局交易禁止条件。正式交易能否继续仍取决于该动作全部正式输入、持久保存、资源、账户及执行保护是否可靠。

不为普通行情缓存建立 Trading 式永久原请求账本、可靠消息队列或逐根业务审批状态机。

已经发现的来源冲突或可信性失效须及时隔离，不能因失效信息持久化失败而继续使用旧可信标记。

异常退出后若无法证明已发现失效的准确范围或失效信息已可靠保存，必须保守限制可能受影响的持久缓存作为正式输入，按实际需求重新核验。仍无法确认的内容只作明确带提示的观察，不宣称可信。不能在重启时凭旧数据库记录恢复其原有效性。

应利用现有安装及启动恢复机制和必要轻量持久状态实现上述边界；具体崩溃检测、失效标记和恢复协议在实施方案确定。不得用无法证明的正常退出标记假设所有旧数据安全，也不要求每次重启重新下载全部数据库历史。

旧库、旧备份或正式事实受损继续遵循原灾后禁写及恢复合同，不因普通行情可重建而解除保护。

质量缺失给出准确 symbol、用途、字段、范围、原因、最后可信时点及受影响路径；不以一个全局 READY 代表所有消费者。当前成交/报价过期不否定已证历史；BNB 历史价缺证仅影响实际依赖的成本/P/H 等，不否认已证原币扣费；BNB 当前价缺证不直接影响运行 NAV。已有原事实照存，恢复价格不解除独立风险、恢复授权或灾后禁写。用户关闭页面仅释放展示需求，正常退出及重启按 [SYSTEM](../02-SYSTEM.md#recovery) 恢复原需求，不补旧轮、离线 H 或模拟成交。

### 恢复流程

```mermaid
flowchart TD
    A["启动或故障"] --> B["读取必要来源控制和质量"]
    B --> C{"可信范围/控制可证?"}
    C -->|否| D["限制相关输入/新增出站"]
    C -->|是| E["只恢复实际需求"]
    D --> F["有界重核原范围"]
    F --> E
    E --> G["旧连接封闭，重建合法证据"]
    G --> H["发布实际质量/价格头"]
    H --> I["消费者独立重核，不自动恢复"]
```

[存储验收](../04-DEVELOPMENT.md#verify-market-storage)。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="capabilities"></a>

## 11. 接口速查

| 边界 | 主定义 |
| --- | --- |
| REST 历史准备/查询/取消/重试/释放 | [准备](#api-market-prepare) |
| REST 来源状态/控制 | [来源](#api-market-source) |
| REST 图表/价格/状态 | [图表](#api-market-chart) |
| SSE | [事件](#sse-market-chart) |
| Java 需求/准备/固定交付/新数据集 | [MarketInputApi](#java-market-input) |
| Java 价格证据 | [MarketPriceApi](#java-market-price) |
| 共同协议与错误 | [SYSTEM](../02-SYSTEM.md#http-contract) |

实际 reason 含准确范围/字段及来源修订；业务受限不等于 HTTP 失败。普通工作不设永久交易式请求账本。

<p>&nbsp;</p>

---

<p>&nbsp;</p>

<a id="verification"></a>

## 12. 验收与技术待验

验收主定义在 [DEVELOPMENT](../04-DEVELOPMENT.md#p02-market-verification)，全部 NOT_EXECUTED。

| 功能组 | 验收 |
| --- | --- |
| 时间、质量、固定输入/数据集 | [输入](../04-DEVELOPMENT.md#verify-market-input) |
| 需求、来源、重连 | [来源](../04-DEVELOPMENT.md#verify-market-source) |
| 持久化、缓存、恢复 | [存储](../04-DEVELOPMENT.md#verify-market-storage) |
| 当前价、BNB | [价格](../04-DEVELOPMENT.md#verify-market-price) |
| 图表、REST/SSE | [图表](../04-DEVELOPMENT.md#verify-market-chart) |

必须保留 R06、F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、B-03 及全部适用 V/X 的原技术待验（[PENDING](../05-PENDING.md#r10-verification)）。来源映射尤其实际端点时间单位、精度、同桶排序、分页/覆盖及最近性尚 CONTRACT_OPEN；需后续准确来源验证及真实资源、数据库、故障和短门竞态测试。政策初值不是 Binance 保证或实测性能。当前文档编制不启动工程或真实账户验证。

[本模块目录](#overview) · [总目录](../01-INDEX.md)
