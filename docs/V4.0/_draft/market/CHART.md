# Market / CHART — 行情图表

> M04 收口稿 · 保持 Human 已选定的精简优化版组织；待独立审核及 Human 验收，未开发。原规则素材：`201a8e8773e10e83506f9b994025412e6e71b888`；收口基线：`3936b4a2e114d1ae2c84932251664516e6533574`。见 [Market README](README.md)。

<a id="functions"></a>
## 功能目录

API 前缀：`/api/market/{symbol}`。所有下列路径均相对此前缀。

| 功能 | Method / 路径 |
| --- | --- |
| [MK-01 查询图表行情](#mk-01) | GET `/chart` |
| [MK-02 准备历史行情及重试](#mk-02) | POST `/chart/prepare` |
| [MK-03 查询准备进度](#mk-03) | GET `/chart/works/{workId}` |
| [MK-04 取消本次获取](#mk-04) | POST `/chart/works/{workId}/cancel` |
| [MK-05 释放图表需求](#mk-05) | POST `/chart/demands/{demandId}/release` |
| [MK-06 实时图表更新](#mk-06) | GET `/events`（SSE） |

<a id="common"></a>
### 六个接口共用约定

| 项目 | 实现约束 |
| --- | --- |
| 会话与作用域 | 精确 symbol、消费者及当前有效同源会话；Host/Origin 按 [SYSTEM 安全][security]。GET/HEAD/SSE 允许正常同源缺 Origin，有跨源证据拒绝；POST 必须存在且精确同源 Origin、JSON、CSRF；无会话401、越权403。服务端隔离，不向页面推其他币种再过滤。 |
| 类型与错误 | [SYSTEM HTTP][http]：Id/Revision/Cursor 为不透明字符串；TimeUs/Decimal/IntegerText 无损字符串，Range=[from,to)，Reason/Gap 与错误体复用。缺值≠0。结构非法400，作用域冲突403，实际对象不可取404，原键/修订冲突409，暂不可用503；有证子范围可200附原因。 |
| 只读与恢复 | GET/HEAD/SSE 不创建需求、外部获取、业务写入、正式轮或恢复授权；每资源至多一 GET 在途，刷新、探测、重连补读共享有限预算/退避，重挂不重置。失败保最后可信视图及读取时点，标“当前未核”，不等于来源断连。 |
| 临时身份 | POST 的 requestId 在本会话及 symbol 下绑定动作、准确目标及内容；同键同内容复用原关联/可证结果，异内容409。demand/work 为有界进程内对象，不建普通任务表/永久 OperationView 回执。未知查原身份，404/淘汰不证明未执行；按 [SOURCE 原临时键](SOURCE.md#work-contract) 核有效期/代次，失效拒旧重试，不得换键盲提交或重开已封闭工作。 |
| 共享及隔离 | 仅实际页面 15m 需求；不启动无关1s、BNB、盘口或私有账户调用。不暂停其他合法消费者，不改变正式 allowedFrom/knownThrough、固定证据、H、止损、模拟观察或交易资格。全程序资源及真实来源预算共享，必要业务优先，不缩正式范围、不跳轮/秒、不降精度。 |

同模块依赖直达 [INPUT 质量][input-quality]、[SOURCE 来源][source-rules]、[PRICE 证据][price-rules]；正式表及共同合同仍引用固定基线真实位置。所有用例 `NOT_EXECUTED`。

---

<a id="mk-01"></a>
## MK-01 查询图表行情

**GET `/chart`** — 本页首次读取、历史拖动、返回最新和断线补读。只查已有可信行情；准备缺段由 [MK-02](#mk-02) 完成。

### 请求 / 响应

| 参数 | 类型 | 必填 / 规则 |
| --- | --- | --- |
| mode | Enum | 是：RECENT / RANGE |
| from, to | TimeUs | RANGE 必填；半开15m网格，1～1000个完成位置，不越未来；RECENT 禁传 |
| limit | Integer | 默认1000，1～1000；每页位置数，不能缩总范围 |
| cursor | Cursor? | 沿原查询、范围及固定内容修订；失效409并重读，不拼新旧 |
| demandId | Id? | 已存在本页面需求，核归属；有值时游标包含其事件范围，不登记新需求 |

`RECENT` 固定可信当前边界 `E=floor(nowUs/900000000)×900000000`，读取 `[E−1000×900000000,E)` 和独立当前形成根。按位置而非实际条数计数；翻页不移动 E。MK-02 实际准备另固定其工作E，不沿用可能已过界的GET；准备后读取工作实际范围或新的RECENT，不混作同一快照。时钟不可信仅使用可证旧边界并标陈旧，无法证明则近期读取受限，合法历史 RANGE 仍可读。

**ChartPage**

| 字段 | 类型 | 含义 |
| --- | --- | --- |
| symbol, interval | String | 当前交易对、固定15m |
| requested, pageRange | Range | 固定总范围 / 本页检查位置范围（空页亦返回） |
| covered, gaps | Range[], Gap[] | 本页已证完成覆盖 / 实际缺口或影响覆盖的冲突；未翻页非缺口；独立字段受限见 fieldQuality，零量有证而承接价缺失不变成缺行 |
| snapshotRevision, streamCursor | Revision, Cursor | 同一固定读取及发布边界；不以读时间代发布序 |
| candles, forming | ChartCandle[], ChartCandle? | 完成根按开时递增；仅 RECENT 有独立当前形成根 |
| nextCursor | Cursor? | 未检查位置的原快照游标；按位置前进，空页不循环 |
| reasons | Reason[] | 实际读取、资源、时钟及存储限制，无则空 |

<a id="chart-candle"></a>
**ChartCandle**（MK-06 同用）

| 字段 | 类型 | 含义 |
| --- | --- | --- |
| rootKey | Object | `{sourceMarket,sourceSemantic,symbol,interval,openAt,boundaryPolicy}`；openAt 为 TimeUs |
| endExclusive, contentThrough | TimeUs | 根结束=openAt+900000000，实际有证内容截止；结束边界不证明完成 |
| contentRevision, qualityRevision, completion | Revision, Revision, Enum | 实际内容及适用质量修订；FORMING/CLOSED，后者必须有完成证据；质量变化不改旧固定值 |
| open, high, low, close | Decimal? | 合法 OHLC，缺证不填旧价或插值 |
| baseVolume, quoteVolume | Decimal? | 实际基础资产量、USDT 额 |
| takerBuyBase, takerBuyQuote | Decimal? | 同根同版主动买入量额 |
| tradeCount | IntegerText? | 有证非负笔数；无记录不是零成交 |
| priceKind | String? | 实际价格语义（如 TRADE、CARRIED_CLOSE），缺价为空，非执行许可 |
| fieldQuality | Object | `{status,reasons}`，AVAILABLE/PARTIAL/UNKNOWN；Reason.fieldPath 标明不可用字段，保独立可信值 |

请求：`GET /api/market/BTCUSDT/chart?mode=RANGE&from=1796054400000000&to=1796056200000000&demandId=d-1`

```json
{
  "symbol":"BTCUSDT", "interval":"15m",
  "requested":{"from":"1796054400000000","to":"1796056200000000"},
  "pageRange":{"from":"1796054400000000","to":"1796056200000000"},
  "covered":[{"from":"1796054400000000","to":"1796055300000000"}],
  "gaps":[{"from":"1796055300000000","to":"1796056200000000","reason":{"code":"GAP"}}],
  "snapshotRevision":"r12", "streamCursor":"stream-a-12",
  "candles": [{
    "rootKey":{"sourceMarket":"BINANCE_SPOT","sourceSemantic":"KLINE_15M","symbol":"BTCUSDT","interval":"15m","openAt":"1796054400000000","boundaryPolicy":"UTC_15M"},
    "endExclusive":"1796055300000000", "contentThrough":"1796055300000000",
    "contentRevision":"5", "qualityRevision":"q-2", "completion":"CLOSED",
    "open":"100", "high":"110", "low":"90", "close":"105",
    "baseVolume":"2", "quoteVolume":"205", "takerBuyBase":"1.2", "takerBuyQuote":"123",
    "tradeCount":"6", "priceKind":"TRADE", "fieldQuality":{"status":"AVAILABLE","reasons":[]}
  }],
  "forming":null, "nextCursor":null, "reasons":[]
}
```

示例为合成测试数据，来源标识为候选名称，不表示实际端点已验证。

### 处理与数据

| 顺序 | 后端处理 |
| --- | --- |
| 1. 固定视图 | 校验范围/游标后固定查询、实际内容及发布边界；不可变头或有证有界读视图，不能证明快照与游标接缝则重读。 |
| 2. 读取 | 先兼容内存，缺段 SELECT [market_kline_15m][kline]，按准确来源语义、symbol、根及有证当前修订，结合 [market_quality_issue][quality-table] 排除失效。30天前按需读库，不扩大常驻缓存。只读事务内取必要视图，外部IO不入事务。 |
| 3. 组织结果 | 使用 [INPUT][input-quality] 核证的实际完成/覆盖及字段质量，浏览器不选择冲突赢家；缺根/影响覆盖的冲突列缺口，独立零量证据不因缺承接价被丢弃。FORMING 仅内存，更新顺序按 [MK-14](INPUT.md#mk-14)。 |
| 4. 分页与异常 | 临时固定引用有界、结束/过期释放，不建永久读快照。资源不足明确受限，不缩范围；DB失败保可信内存子范围及真实原因，全无可靠读取503。失效走 INPUT 隔离，不在读入口补取或恢复写。 |

**写入：** 无。历史表、质量依据仅 SELECT；Binance 新增调用、需求登记、正式评估及业务写入均为0。

### 页面与展示算法

Vue + ECharts：参考 Binance 的布局与交互，不复刻平台；固定 symbol、15m 顶部行情与折叠状态（MK-07～09 维护），K线主图、成交量副图共用时间轴/十字光标。默认跟随最新，查看历史时不强制回到最新，提供返回最新与轻量折叠/显示开关；可见根数随宽度/缩放自动决定。不提供窗口内换币、80/160/200根选择、额外周期、独立历史/日期搜索、另存数据集、跨币种排行、DMI/ADX、画线或布局编辑器。

- 浏览器已有窗口 → GET 已有值 → 确有新增缺段时 MK-02。首次实际进入可先显示已有，再准备 RECENT。返回最新重新 GET RECENT；普通重挂/刷新不触发准备。
- 首次/单批≤1000完成位置，浏览器约3000位置，均含缺口及 MA99 前置最多98位置；不额外下载98根。当前形成根独立，超窗释放远离可见区的普通内容，保必要前置；查看较早历史时只维护其窗口及必要最新状态。均为待验工程初值，不是历史查看期限，不提供缓存/根数/分块配置页。

| 区域 / 指标 | 计算与交互 |
| --- | --- |
| 主图 MA7/25/99 | 连续 N 个合法 close 的平均；形成根取当前合法 close，替换后重算 |
| 成交量柱 / MA5/10 | baseVolume；连续 N 个合法 baseVolume 的平均；柱与K线同色 |
| Vol(基础资产) / Vol(USDT) | 实际 baseVolume / quoteVolume，不用 baseVolume×close 估算；无额外USDT副图或单位切换 |
| 主动买入成交额占比 | 同根同版两字段可信且 quoteVolume>0：100×takerBuyQuote/quoteVolume；默认最新根，光标选历史显示该根，可加100−占比的比例条；无独立副图/接口/持久字段 |
| 涨跌幅 / 振幅 | 100×(close−open)/open；100×(high−low)/open，open>0且所需字段合法 |
| 颜色 / 光标 | close>open 绿，< 红，= 中性；主副图同步 OHLC、量额、比例、指标和时间 |
| 价格标线 / 顶部状态 | 图表取实际合法值；MK-07 已有价格/来源视图提供顶部状态，未启用准确提示。承接或图表最后价不冒充新成交或盘口 |

展示指标由前端计算，不注册为正式Strategy组件、不增加指标或占比持久字段、行情请求，不读取策略阈值或展示正式S08判断。缺根/缺样本/字段不可信仅使依赖显示不可用（—），不补0、不跳根；独立可信值继续显示。历史补充、合法更正及形成更新重算受影响窗口。原值无损、渲染舍入仅展示，不进入 S03/S08、P/H 或执行保护。

### 验收

| 用例 | 输入 / 操作 | 必须结果 |
| --- | --- | --- |
| MK-01-T01 · V-19 | 最近1000位置只存900根，30天内有洞；limit=2 分页 | requested 固定1000位置；缺口不补旧根；分页按位置，不跳空页；Binance 调用0 |
| MK-01-T02 · V-19 | 浏览器从1000逐批拖到超过3000，查看MA99、返回最新；读取30天前已有根 | 每批含前置≤1000，窗口约3000，超窗读DB不填满常驻缓存；仅实际新增缺段调用MK-02，不无限向前 |
| MK-01-T03 · V-02/19 | 99个连续 close=100，最新变105；上述样例；缺一位置或 quote=0 | MA99在含最新105时=9905/99；MA7/25及量MA5/10按连续窗口；样例比例60%、涨跌5%、振幅20%，量额205而非210；缺样本/零分母不可用，历史光标切换正确 |
| MK-01-T04 · V-18/19 | 错symbol、失效cursor、请求>1000、时间及长小数传输；DB失败 | 拒错误作用域/参数；失效重读，实际值无损；保可信子范围及原因，不启动获取、正式轮或任何真实写 |
| MK-01-T05 · V-02/04/12/13 | 图表含12:00根，正式起点12:07；缓存更正/淘汰 | 正式输入不补起点前前缀、不额外预热，已固定依据、回测数据集和历史结果不被替换 |

[返回功能目录](#functions)

---

<a id="mk-02"></a>
## MK-02 准备历史行情及明确重试

**POST `/chart/prepare`** — 实际首次进入或新增缺段才登记/复用需求，明确重试共用此入口（取消独立 `/retry` 路径）。不新增每次拖动的确认弹窗。

### 请求 / 响应

| 字段 | 类型 | 必填 / 规则 |
| --- | --- | --- |
| requestId | Id | 是，按 [共用约定](#common) 核原键，首次无 demandId 亦可去重 |
| demandId | Id? | 首次 RECENT 可空、服务端分配；已有 RANGE/RETRY 必填 |
| mode | Enum? | 普通准备 RECENT/RANGE 必填；明确重试禁传 |
| from, to | TimeUs? | 仅普通 RANGE 必填，含前置、≤1000完成位置，规则同 MK-01 |
| retryWorkId, expectedWorkRevision | Id?, Revision? | 同时传即重试；demandId 必填，不传 mode/from/to；沿原工作范围及修订 |

<a id="prepare-view"></a>
**PrepareView**（MK-02/03/04 共用，200已知结果或202处理中）

复用 [SOURCE 工作合同](SOURCE.md#work-contract) 的 HTTP 投影：`demandId,workId,workRevision,state,requested,covered,gaps,reason?,notBefore?`。工作状态及消费者终态唯一见 [MK-11](SOURCE.md#work-state)；范围是本消费者固定工作，不是单页。内部 DemandKey/acquisitionId 不外泄。COMPLETE 只表示所需覆盖/质量满足，当前形成根另报，不是全部已入库或交易资格。

首次：`{"requestId":"rq-recent-1","mode":"RECENT"}`。新增范围示例：

```json
{"requestId":"rq-range-1","demandId":"d-1","mode":"RANGE","from":"1796054400000000","to":"1796056200000000"}
```

```json
{
  "demandId":"d-1","workId":"w-1","workRevision":"3","state":"WAITING",
  "requested":{"from":"1796054400000000","to":"1796056200000000"},
  "covered":[{"from":"1796054400000000","to":"1796055300000000"}],
  "gaps":[{"from":"1796055300000000","to":"1796056200000000","reason":{"code":"SOURCE_WAIT"}}],
  "reason":{"code":"SOURCE_WAIT"},"notBefore":"1796056260000000"
}
```

明确重试：`{"requestId":"rq-retry-1","demandId":"d-1","retryWorkId":"w-1","expectedWorkRevision":"3"}`。

### 处理顺序

| 步骤 | 必须行为 |
| --- | --- |
| 1. 核原请求 | 同原键返回原关联及实际结果，不重算旧RECENT；异内容拒绝。首次建立准确会话/symbol/demand 关联；每页至多一个有界历史工作。兼容缺段复用；另范围在途未收口时等待或复用兼容部分，不并发无限开工。 |
| 2. 固定需求 | 首次按 [MK-10/11](SOURCE.md#mk-10) 登记实际需求、读来源控制及最近30天已有可信值，接入必要15m流/有界缓冲（受限如实记录）后固定本次E及准备截止；RECENT取1000完成位置及当前形成根，RANGE固定原范围。重复/重试不移动工作E；不为填满缓存或整个停机历史下载。 |
| 3. 准备缺段 | 按固定范围查已有可信覆盖，仅真实缺段交 [SOURCE][source-rules]。按实际已验证页/文件能力核网格、来源、完成、字段、范围及接缝；满页、短页、空页、行数和校验和不能单独证完整。 |
| 4. 合并并发布 | 按 [INPUT][input-quality] 合并历史/实时缓冲，去重、核冲突及可知顺序；溢出 GAP/RESOURCE_LIMIT，不报连续。经证实 CLOSED 走有界保存，FORMING 仅内存；发布实际覆盖/工作状态。MK-03/06通知，MK-01读已有；不自动续取更早范围。 |

**明确重试（同一路径）：** 按 [MK-11](SOURCE.md#retry-cancel) 核原 demand/work/revision、剩余预算、实际覆盖和限制。原尝试复用，CANCELLED 不复活，仅合法明确新有限尝试才建新工作；不换键/刷新重置预算。

**来源预算：** 统一 [MK-12 有限重试](SOURCE.md#page-retry)、[来源限制与冷启动](SOURCE.md#source-restrictions)。

### 数据与事务

| 对象 | 读写及可靠边界 |
| --- | --- |
| [market_kline_15m][kline] | SELECT覆盖；INPUT 按准确根键/内容修订写可信 CLOSED。同内容复用、异值冲突不覆盖、有证更正才更新权威头。必要根头/修订与质量依据同一有界本地事务。 |
| [market_quality_issue][quality-table] | 冲突/失效先隔离并保存必要依据；写失败不继续用旧头；异常重启保守重核实际可能范围。 |
| [market_source_control][source-table] | SOURCE 读真实 sourceKey 并可靠合并限制；不按页面、symbol 或 Key 拆池。 |
| demand/work/requestId | 内存原子登记、关联、去重和实际状态更新；无永久普通任务/逐根操作账本。 |

普通行情写入、未知及失效恢复按 [MK-15](INPUT.md#storage-write)；仅必要价格/质量头沿 [MK-22](PRICE.md#price-interlock) 发布。共享历史及正式依据不随REAL结束删除；图表成功不授执行许可。

### 异常

- 非法字段/身份、旧 workRevision、同键异内容按共用400/403/409；已释放/淘汰准确404或冲突，不复活。来源暂停、限制、预算或存储控制异常返回实际 WAITING/PARTIAL/FAILED 与原因，不猜期限。
- 响应丢失：有原身份查 MK-03 或明确同原键同内容核查；首次未返回 demand/work 时只按原 requestId 核查。原临时记录不可取，先只读实际覆盖；确有新实际需求才按原预算登记，不恢复旧工作。禁止自动换键重发。

### 验收

| 用例 | 输入 / 操作 | 必须结果 |
| --- | --- | --- |
| MK-02-T01 · V-19 | 初次 RECENT，已有全部1000位置；另测部分缺失、长时间关机 | 本地完整不发历史请求，只准备实际近期1000；按需载30天已有值，不为填满2880或停机全段下载 |
| MK-02-T02 · V-18/19/X-22 | 同symbol两页同缺段；同requestId同/异内容；GET/HEAD/SSE重挂 | 兼容缺段只取一次、预算共享；原键复用/冲突；每页有界；只读新增获取0，实际拖动准备无需逐次弹确认 |
| MK-02-T03 · V-02/19/X-22 | 满/空/短页、跨归档接缝、源限制、重试耗尽、明确重试 | 不凭页数/校验和报完整；缺段准确；3次/12s/1s及2s/45s与更早限制生效；429/418/未知不退额，不靠新键刷新预算 |
| MK-02-T04 · V-19 | 限制收到后保存失败、乱序控制、断电未存Retry-After；冷启动 | 禁新增出站，按sourceKey取有效限制交集，DB控制不可读不出站；普通预算冷启动各窗零可用恢复，不声称恢复丢失的Retry-After |
| MK-02-T05 · V-19 | 真PostgreSQL并发同根同值/异值、有证更正、逐写点失败、COMMIT ACK丢 | 同根不重复、冲突不覆盖，可信内存仍可显示；隔离/质量依据可靠，异常重启不可凭旧头放行；不丢原正式引用 |
| MK-02-T06 · V-12/13/19/X-22/23 | REAL/Shadow/图表共同订阅、多symbol、历史/回测竞争；仅配置或已结束历史页面 | 兼容流共享，正式可知性/状态独立；未使用不订阅，图表无1s/私有/无关BNB；全程序资源不足等待/受限，不影响独立保护、不跳轮/秒或降精度 |

[返回功能目录](#functions)

---

<a id="mk-03"></a>
## MK-03 查询历史准备进度

**GET `/chart/works/{workId}?demandId={demandId}`** — 只读原消费者的工作进度。

| 请求 | 类型 / 约束 |
| --- | --- |
| workId | Id，路径必填，原实际工作 |
| demandId | Id，查询必填，准确关联原工作、会话、symbol |

**响应：** [PrepareView](#prepare-view)，沿原实际修订返回，不另设进度 DTO。例：`GET /api/market/BTCUSDT/chart/works/w-1?demandId=d-1`，未变则返回 MK-02 的 WAITING、workRevision=3 及原覆盖/期限。

**处理与数据：** 读取已有内存 work/demand 关联及其实际覆盖，业务写、取数、恢复核查写均为0。原工作结果不等于当前行情仍可信，后续质量以 MK-01 为准。页面优先 MK-06 通知后有界查询；COMPLETE/PARTIAL 调 MK-01 读已有，FAILED 显示原因、明确重试走 MK-02。404（原身份已不存在/已证过期）不证明未执行；保最后可信状态，不盲重建工作。无永久历史。其他异常遵循 [共用约定](#common)。

### 验收

| 用例 | 输入 / 操作 | 必须结果 |
| --- | --- | --- |
| MK-03-T01 · V-18/19 | 同原work反复查询 WAITING→RUNNING→PARTIAL，SSE掉线 | 返回实际修订/覆盖及原因；查询次数与Binance调用、下载任务创建次数无关，均不新增 |
| MK-03-T02 · V-18/19 | A查B的work、错symbol或已淘汰work；读取失败 | 拒不准确归属；404不声称未执行；保最后可信状态，有限重读，不盲重试 |

[返回功能目录](#functions)

---

<a id="mk-04"></a>
## MK-04 取消本次历史获取需求

**POST `/chart/works/{workId}/cancel`** — 解除本消费者对这次获取的等待及后续请求资格，仍保本页实时展示需求。

| 请求 | 类型 / 约束 |
| --- | --- |
| workId | Id，路径必填 |
| demandId, requestId | Id，均必填；核原关联及临时取消键 |

请求：`{"demandId":"d-1","requestId":"cancel-1"}`。响应 [PrepareView](#prepare-view)：未结束且本需求解除成功才报 CANCELLED、新修订及实际 covered/gaps；已明确终态返回原结果。

### 处理与数据

1. 调 [cancelWork](SOURCE.md#work-contract)，按原工作保护原子解除本消费者获取引用、封闭后续发起资格并保原临时结果；不重复释放、不暂停来源。
2. 还有其他合法获取消费者则共享工作继续；否则阻止后续页新增请求，已发公开请求按原有界取消/合法收尾。不能承诺网络瞬停或退已用预算；已验证内容仍按 INPUT 保存，不回滚历史。
3. 本消费者解除后即可返回，无需等所有共享工作结束；新的实际拖动可走 MK-02，旧 CANCELLED 不因重挂复活。完整离开走 MK-05。

**异常：** 403/409/404 遵循共用规则；响应未知查 MK-03 或同原取消键核查，不换键盲提交。仅内存关联、栅栏及临时结果原子更新，无取消表，不删普通行情或其他运行事实。

### 验收

| 用例 | 输入 / 操作 | 必须结果 |
| --- | --- | --- |
| MK-04-T01 · V-18/19/X-22 | A、B共用w；A取消，B仍需 | A的工作视图CANCELLED，B继续；A仍可接收当前行情，B不被取消；取消不退已消耗额度 |
| MK-04-T02 · V-19 | 仅A持有，取消与下一页出站竞争；原响应迟到 | 原子封后续新增请求；已发只按原有界合法收尾，实际有效内容不删；不承诺网络瞬停 |
| MK-04-T03 · V-18/19 | 重复取消、取消时已完成、响应丢失 | 不重复释放；完成返回原实际结果；未知核原身份，不误取消其他工作或来源 |

[返回功能目录](#functions)

---

<a id="mk-05"></a>
## MK-05 释放图表需求

**POST `/chart/demands/{demandId}/release`** — 离开页面时释放整个展示及尚未结束的历史获取需求；区别于 MK-04 仅取消一次工作。

| 请求 | 类型 / 约束 |
| --- | --- |
| demandId | Id，路径必填，准确原需求 |
| requestId | Id，必填，原临时释放键 |

请求：`{"requestId":"release-1"}`；可靠解除本页需求后返回 `{"demandId":"d-1","released":true}`。重复且仍可证则复用，临时结果不可证不伪造成功；released 不代表共享连接或后台已停止。

### 处理与数据

1. 调 [release](SOURCE.md#mk-10) 关闭本需求后续获取/展示资格，解除自有工作关系及不再需的临时读资源；HTTP requestId 回执绑定原需求，不影响他者或正式固定证据。
2. 若无其余合法持续需求，SOURCE 按原连接关闭合同收口并可释放普通缓存；旧 transport/socket/任务/回调未证结束则 FAULTED，不能并开。已消耗预算不退，长期15m数据、Backtest 数据集及来源持久限制不删除。
3. 正常离开显式释放；unload 不保证送达。异常消失或会话失效按已存在需求的有界寿命及实际活动证据回收（参数待验），不借 GET/SSE 新登记。重新进入确有新需求才 RECENT；仅重挂/重连不重新准备。

**异常：** 同共用规则；未知仅核原身份或等待原回收，不发全局停止。内存需求/工作引用及代次原子更新，无页面需求或 WS 会话表；不修改任何运行控制、订单及正式起点。

### 验收

| 用例 | 输入 / 操作 | 必须结果 |
| --- | --- | --- |
| MK-05-T01 · V-19/F02-N02 | 图表与REAL/Shadow共享15m，关图表/登出 | 仅释放本显示及历史工作需求；必要业务订阅继续，运行控制及实际订单不变 |
| MK-05-T02 · V-19/X-22 | 最后一页释放，旧连接close/abort超时；另一新需求到达 | 按原12s待验关闭边界核旧任务/socket/回调封闭，未证FAULTED不新开；DB长期历史保留 |
| MK-05-T03 · V-18/19 | unload丢失、会话到期、重复release、另一symbol旧页迟到 | 有界回收；重复不二次解除；错归属拒；旧需求不影响新需求/其他运行，无新增私有调用 |

[返回功能目录](#functions)

---

<a id="mk-06"></a>
## MK-06 接收实时图表更新

**GET `/events`（SSE）** — 通知已有行情、质量、来源和原工作变化，不建立 Binance 订阅或准备需求。

### 请求 / 事件

| 参数 / Header | 类型 / 约束 |
| --- | --- |
| cursor | Cursor?；初次来自 MK-01 同边界 streamCursor，无可证快照则先 GET |
| Last-Event-ID | Cursor?；重连优先实际最后接收游标，URL cursor 仅初始值；仍核原范围 |
| demandId | Id?；与快照游标范围一致；无值不收特定工作通知，不新建需求 |

200 `text/event-stream`。沿 [共同 SSE][sse]：event、id、data=`{symbol,revision?,payload}`。流游标绑定 symbol、消费者过滤范围及发布 epoch；业务修订独立，不以不同过滤范围的跳号或到达时间判缺失/先后。会话撤销/过期停止通知。

| event | payload | 前端处理 |
| --- | --- | --- |
| market.candle.forming | `{rootKey,contentRevision,candle:ChartCandle}` | 有证后继替换形成值，重算，不累加 |
| market.candle.closed | 同上 | 固定完成根，依原身份去重，不让旧FORMING降级 |
| market.quality.changed | `{affectedRange,fields,qualityRevision,reason}` | 隔离受影响值，必要范围重读 |
| market.status.changed | `{sourceKey?,statusRevision,changedKinds}` | 有界 GET `/status`（MK-07 含价格/来源合并视图） |
| market.work.changed | `{demandId,workId,workRevision,state}` | 仅原消费者查 MK-03，再按需 MK-01 |
| resetRequired | `{reason,currentCursor?}` | 重新读取有关权威范围/状态及新快照游标 |

rootKey/contentRevision 与内嵌 [ChartCandle](#chart-candle) 一致；后者含适用qualityRevision及contentThrough。质量事件仅通知本symbol实际图表受影响范围；跨资产公共估值或共享源变化经本窗口相关 status 通知，不推其他symbol原值。不能将冲突版本发布成可信更新。例：

```text
event: market.work.changed
id: stream-a-13
data: {"symbol":"BTCUSDT","revision":"4","payload":{"demandId":"d-1","workId":"w-1","workRevision":"4","state":"RUNNING"}}

```

### 接缝、数据与异常

```mermaid
sequenceDiagram
    participant U as Vue
    participant M as Market
    U->>M: GET chart (fixed view)
    M-->>U: data + streamCursor
    U->>M: GET events (same cursor / demand scope)
    alt verified continuation
        M-->>U: published events
        U->>U: merge by actual root/revision
    else gap / unproven correction / new epoch
        M-->>U: resetRequired or disconnect
        U->>M: bounded GET chart/status
        M-->>U: new view + cursor
    end
```

| 场景 | 处理规则 |
| --- | --- |
| 初次 / 重连 | 无需求时先读已有值；首次实际准备后要收工作事件，按同 demandId 重读 MK-01 再建/复用流。重连已有需求不发 MK-02，GET/SSE 不启动行情源。 |
| 形成 / 完成 / 更正 | INPUT 核验后发布不可变值，MK-02 的原根持久化合同保持；形成仅内存，通知不证 DB ACK。同根同内容去重、合法后继替换，不按字符串大小判源修订。丢必要完成/更正、epoch/范围变化及不可证接缝必须有界重读；分页只合并有证同快照或合法后继，旧响应不覆盖新视图。 |
| 慢客户端 / 历史浏览 | 仅合并可替代中间形成值；每连接≤128条且≤256KiB（待验初值）及全程序总资源限制。必要变化不可保留则 resetRequired/断开；保历史查看位置、必要最新状态，不全量推窗口。无需客户端ACK，不阻塞正式保存/业务，不建持久SSE日志或永久重放。 |
| 时间与质量 | 预期约2s行情驱动增量，非2s轮询、5s全量读或固定延迟保证；不为每次形成更新查库/重传整窗。流陈旧按 [PRICE][price-rules]；心跳/重复/重连不刷新真实价格年龄。普通读恢复≠来源或执行资格恢复；来源、价格有效性依 [SOURCE][source-rules]、[PRICE][price-rules]。正式15s可配置、普通页面默认5s、模拟1s观察各自独立。 |

**数据：** 仅临时订阅/队列及已有发布头，外部获取和业务写0。无会话401/越范围403；失效游标 resetRequired 或断开后重读，释放走 MK-05。异常恢复只读，不补旧正式轮、H、止损或模拟成交。

### 验收

| 用例 | 输入 / 操作 | 必须结果 |
| --- | --- | --- |
| MK-06-T01 · V-18/19 | 初始 GET 后立即到达FORMING/完成根；旧FORMING迟到、重复、同版异值 | 无漏必要完成根、重复不增、旧形成不降级；不可证/冲突明确重读，不覆盖；接缝真实 |
| MK-06-T02 · V-18/19 | 队列溢出、慢客户端、漏完成/更正、epoch变更、分页并发 | 只合并可替代形成值；必要缺失reset/断开后有界GET；保持较早查看位置，不混快照或阻塞正式保存 |
| MK-06-T03 · V-18/19/X-22 | 恢复带Last-Event-ID、原URL cursor；错误需求游标、不同symbol、会话到期；无需求订阅 | 同范围合法接续或准确重读，错范围拒；到期停止通知；无需求不建、GET/SSE外部获取与业务写0 |
| MK-06-T04 · V-02/19/20 | 15m流6s无合法更新、重复包/心跳、DB保存失败、界面断线 | 达6s标相应陈旧（政策待验），不刷新真实年龄；可信内存可观察、持久化受限分别提示；不以展示价代执行报价/价格，不恢复许可 |
| MK-06-T05 · V-19/F05-N08 | 模拟高频更新、历史加载、多个窗口和回测竞争，记录实际延迟与资源 | 实际量化2s预期、浏览器窗口、队列/总预算；必要业务优先，超限明确降速/读恢复，不少保存正式证据、不跳正式轮/秒 |

[返回功能目录](#functions)

---

<a id="verification"></a>
## 迁移与待验

- 六个功能保留原24项验收，覆盖 [RW01 Market 验收][market-verification] 中图表及适用来源、存储、隔离场景。全量重构才迁移原69项验收其余责任，20项V、31项X、52项编号NOTE 不删；F02-N01～N05、F05-N04/N07/N08、P02-PRE-N02、B-03 及原工程待验仍开放。正式固定输入、价格/BNB 三用途、T-ACCEPT/发送H、Backtest 数据集、Shadow 观察在实际 owner 完整展开，非本文件独立验收范围。
- 已认可的候选技术细化：合并 retry；pageRange/reasons/rootKey/fieldQuality、contentThrough/qualityRevision；GET/SSE demandId 与同范围游标；消费者视角的取消及 Last-Event-ID。M04 保留六个HTTP入口，未新增数据表；具体字段/错误语义仍待独立审核，分页引用寿命、来源能力、资源、真实事务并发/恢复待实测。
- M04 已统一工作DTO、内容/质量修订及实际依赖链接；24项用例原行不变。联合覆盖、余留技术待验及正式迁移边界见 [Market README](README.md#verification)，正式正文暂不修改。

[确认规则 R06][r06] · [RW01 图表][old-chart] · [共同资源][resources] · [原验收覆盖][coverage] · [返回功能目录](#functions)

[http]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#http-contract
[sse]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#sse-contract
[security]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#security
[coordination]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#coordination
[resources]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#resources
[kline]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-market-kline-15m
[quality-table]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-market-quality-issue
[source-table]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-market-source-control
[input-quality]: INPUT.md#mk-13
[source-rules]: SOURCE.md#mk-11
[price-rules]: PRICE.md#time-proof
[old-chart]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/MARKET.md#chart
[market-verification]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#p02-market-verification
[coverage]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#acceptance
[r06]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r06
