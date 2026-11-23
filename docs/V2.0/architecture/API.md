# QSP V2｜P1 API共同规范

> **分段状态：**原P1 r02及[P2-02增补](#p202-api) `p202-r01`均CONFIRMED；Human接受准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`的P2-02 PASS_WITH_NOTES并批准文档PASS。文末[P2-03增补](#p203-api)接续`p203-r02`：本地凭据定向差异`CONFIRMED`，Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核PASS_WITH_NOTES并批准文档PASS；其余沿用已确认p203-r01。p203-r01在`accbb37e408da87c90f42c2501e1da18b41c59f5`的Human文档PASS历史保持；凭据修订原起点`12a73d717b72a5db3a94c35a4bea560fa2842d05`，本批只更新验收元数据，技术正文与修订不变，P2-EXIT尚待独立阶段审核及Human验收。

> **文档 ID：V2-API｜修订：r02｜状态：CONFIRMED（P1-03 Human验收通过）。**
> P1-03；基线为Human已验收的`b7501610d49196d283b8514e52cbd4f2e3b159ca`。统一P1 Market／Strategy传输与恢复合同；P2订单／资金／账户、P3数据集／模拟业务API未完成。本批无接口实现或实测。
> 定向返工历史：`52ad0e3804d17b56d996065931684ede8a8dd025`为REWORK_REQUIRED基线；R1／R2返工收敛人工核查入口及普通显示自动恢复，当前验收见下行。
> **审核状态接续：**Human已接受准确提交`890a46f1864ede66ac8af64c0566e0740c16c039`上P1-03独立复审`PASS_WITH_NOTES`，批准记录Human PASS。本次P1-EXIT仅更新审核元数据，技术修订及正文保持；工程事项未实测，不代表整个P1已获Human EXIT PASS。

<a id="overview"></a>
## 1. 概览与权威

REST提交明确命令、查询所属模块权威结果；SSE仅提示已有状态发生变化。服务端的实际提交及查询证据决定成功，浏览器和通知不决定业务结果。

| 合同 | 唯一主定义／本规格职责 |
| --- | --- |
| 行情与正式判断语义 | [MARKET-DECISION](../contracts/MARKET-DECISION.md)；不重写时间／三态／正式轮或候选规则 |
| Market／Strategy具体能力 | [Market §6](../modules/MARKET.md#api)、[Strategy §9](../modules/STRATEGY.md#api)；既有路径与字段继续有效 |
| 共同传输 | 本文定义身份、封装、错误、分页、幂等及SSE；不建设全局业务操作账本 |
| 成功证据／恢复／展示 | [PERSISTENCE](PERSISTENCE.md)、[RECOVERY](RECOVERY.md)、[FRONTEND](FRONTEND.md)分别承担存储、核查和交互 |

导航：[基础与身份](#foundation) → [状态](#states) → [命令与未知](#commands) → [Market](#market) → [Strategy](#strategy) → [分页](#pagination) → [SSE](#sse) → [验收](#verification)。

```mermaid
sequenceDiagram
    participant U as 前端
    participant S as 所属模块服务
    participant D as PostgreSQL
    U->>S: 原operationId及准确请求
    S->>D: 业务变更与回执同事务
    D-->>S: 提交结果
    alt 结果可证明
        S-->>U: 原结果与修订
    else 回执未知
        S-->>U: UNRESOLVED及原身份
        U->>S: 查询原操作
        S-->>U: 已证结果或继续待核
    end
```

普通行情GET不套持久业务命令协议；正式保存未知不套普通网络下载重取。

<a id="foundation"></a>
## 2. 路径、信任边界和字段

### 2.1 基础约定

- 前后端优先同源，本机访问，路径以`/api/v2`开头；模块控制器调用本模块公开应用服务，不从HTTP层直接写仓储或协调第二套业务。
- JSON为UTF-8，接口模式修订用`apiSchemaRevision`标识。新增可选响应字段兼容读取；未知请求schema／枚举／不可解释结构明确拒绝，不能静默删除配置字段。重复JSON键拒绝，服务端重做全部必要校验。
- 命令不接受URL中的凭据；本机也须限制允许Host／Origin、默认不开放跨源，状态变更按同源请求校验及必要CSRF保护。完整会话／凭据／真实操作保护由P2 SECURITY补齐；P1不创建多人角色系统，不以“localhost”替代后端准入检查。
- REST业务响应`Cache-Control: no-store`；页面只在内存维护当前视图。GET为查询，不隐式获取大历史、应用策略或创建交易。比较／预览虽POST仍是只读请求，不能由通用拦截器当成持久命令。

### 2.2 身份不可混用

| 字段 | 作用域／来源 | 不可替代 |
| --- | --- | --- |
| traceId | 每次HTTP诊断关联，可不同于重试 | 不是requestId／operationId或成功证据 |
| demandId、USER_HISTORY.queryId | 一次明确行情需求；queryId可等于demandId | 不是运行ID／数据集ID；变化范围新需求不清来源控制 |
| requestId、attemptKey | Market一次有限取数工作及同需求尝试键 | 不是持久业务操作；同在途同键同内容复用，重启可能不可查 |
| consumerScope | RUN{purpose,businessRunId}或USER_HISTORY{queryId} | 取数mode LIVE/HISTORY不是需求来源；独立查询无businessRunId |
| strategyId、versionId/draftId | 稳定档案及业务版本身份 | versionNo只在本策略内唯一；最高号不是生效版本 |
| contentId、contentRevision | 同一业务版本的不可变保存内容 | 多次保存不发新versionNo；hash不是内容正文 |
| operationId | Strategy写操作的持久幂等身份 | 超时不能换键、换名或重建；不从traceId生成 |
| scope、roundId、调度键 | scope路径值为稳定scopeId，服务端解析purpose/businessRunId；原正式轮独立身份 | 不能用进程ID替代；浏览器不能发命令造正式轮 |
| snapshotId、selectionId | 固定内容及固定选区 | 不是长期数据集或正式持久判断证据 |

本地UUID以字符串传输并校验格式；外部ID按来源合同保留。业务revision、versionNo、contentRevision、roundSeq和epoch微秒均为十进制整数字符串，不能转JS Number。普通分页条数／显示间隔等有界小整数可用JSON number。

金额、数量、价格、比率为十进制字符串，带字段定义的单位；空值须配缺失原因，不用0代缺失。UTC绝对微秒是传输真值，页面ISO／业务时区格式是展示；源事件、接收、knownThrough、后端asOf和页面更新时间分开。[共同时间合同](../contracts/MARKET-DECISION.md#time)及[PERSISTENCE类型](PERSISTENCE.md#baseline)负责精度，不新增页面舍入参与计算。

### 2.3 响应外形

保留模块已有顶层领域字段，只附加共同`meta`，不强制将所有资源包成同一种业务状态。meta含traceId、apiSchemaRevision、generatedAtUs、backendInstanceId；generatedAtUs是响应生成时刻，不是行情时刻／COMMIT时刻。需展示当前性的资源另给asOfUs、resourceRevision、来源时间及质量证据；进程代次只用于识别临时缓存／通知失效，不改变稳定运行身份。

错误体保留`code,message`，按实际对象附`operationId/requestId/roundId/demandId`、`currentRevision`、`reasonCodes`、`affectedPaths/subjects/Range`、`retryCondition`、`notBefore`、`statusUrl`和meta。不存在的字段省略，不把Market requestId冒充HTTP traceId；正文脱敏，不返回堆栈或凭据。模块已有JSON字段notBefore保留原名，值统一为UTC微秒字符串；私有存储可用notBeforeUs标单位，不要求前端更名或返回双字段。

retryCondition使用QUERY_ORIGINAL、WAIT_UNTIL、FIX_INPUT、REFRESH_REVISION、REVIEW_IMPACT、EXPLICIT_NEW_ATTEMPT、PROTECTED等明确值；它不是自动重试命令。已知等待可附HTTP Retry-After秒数，向上取整且不早于真实notBefore；客户端不能以本地退避覆盖更长服务端等待，无期限时不编造秒数。

<a id="states"></a>
## 3. 状态与HTTP语义

| 结果 | HTTP／领域字段 | 前端可得结论／下一步 |
| --- | --- | --- |
| 同步正式保存成功 | 200/201＋operation status=SUCCEEDED、原resultRefs／revision | 已持久保存；validationIssues可非空，不能推出应用／交易成功 |
| 已受理／仍处理中 | 202＋可查询身份、state/status、statusUrl | 已受理不等于完成；Strategy的202须有可靠登记结果，不能仅内存排队报已保存 |
| 等待应用／已应用 | 原application PENDING／APPLIED及准确version/applicationRevision | 分别显示，只有当前权威查询证明APPLIED才显示生效 |
| 行情完整／部分 | 200＋COMPLETE/PARTIAL及actualCoverage/gaps | HTTP成功不等于全范围有效；PARTIAL不画成完整历史 |
| 业务不可判定 | 200＋UNKNOWN/INSUFFICIENT_RANGE及受影响字段／原因 | 已成功查询一个受限判断，不以HTTP失败丢掉正式记录，不把UNKNOWN当FALSE |
| 明确请求／校验失败 | 400结构错误；422不可固定／应用的校验失败 | 显示字段问题；可识别但不完整草稿保存成功仍200/201＋issues |
| 并发／身份／预览冲突 | 409及NAME_CONFLICT、REVISION_CONFLICT、OPERATION_KEY_CONFLICT、IMPACT_CHANGED等 | 保留输入、查当前修订／重看影响，不自动覆盖／确认 |
| 正式结果未知 | 503＋知识状态UNRESOLVED及原身份；或网络无响应 | 不覆盖数据库实际状态；只读查询原操作，不换ID重发 |
| 保护／完整性未证 | 423 STATE_UNRESOLVED/INTEGRITY_UNPROVEN | 允许查询受影响范围及恢复依据，禁止依赖它的新动作 |
| 来源／预算受限 | 429 SOURCE_WAIT/BUDGET_WAIT/RESOURCE_LIMIT；PAUSED沿409 | 显示等待、实际原因与最早条件；新requestId不绕过 |
| 来源／控制存储不可用 | 503 SOURCE_UNAVAILABLE/SOURCE_CONTROL_UNAVAILABLE | 普通传输失败、确证WAIT_UNCERTAIN、WS_RESOURCE_UNRESOLVED分列 |
| 不存在／临时内容消失 | 404／410 CONTENT_GONE | 资源当前不可查；不能推断原业务写未发生；固定选区失效不能换新内容冒充原选区 |

以上是传输映射，不创建统一领域状态机；正式轮仍只有PREPARED／COMMITTED／ABORTED，UNRESOLVED是知识状态。尚未持久的本机保护可显示“本进程已停止新增访问，保存未核”，不能标“已跨重启保存”。

<a id="commands"></a>
## 4. 命令、幂等与未知查询

### 4.1 Strategy命令信封

写请求包含原`operationId、operationKind、payloadHash/hashRevision、expectedRevision`及准确目标；涉及scope/草稿时携对应修订，不能用一个页面时间戳替代。创建无旧档案修订可明确为空；编辑／放弃／复制／应用按现行合同给足所需修订。后端先查原operation，再核新写前提，同键同内容返回原结果，同键异内容409；过期expectedRevision不能把原成功重放误报为新失败。

`payloadHash`由后端按已验证请求重算，不能信任客户端声明。P1采用`hashRevision=p1-command-json-r01`：纳入原请求operationKind、路径目标、expectedRevision及各接口实际命名的源／目标／scope修订、schema及业务字段／预览确认；不把单修订字段替换成另一复数字段。摘要投影固定为{operationKind,targetRefs,payload}：targetRefs收录路径资源的命名ID，payload保留原业务请求字段名，包含expectedRevision及实际附加修订；排除traceId、发送时间、operationId、operationKind和payloadHash本身（operationKind已在投影顶层）。对象键按Unicode码点排序，数组顺序保留、字符串不做Unicode正规化，十进制／微秒字符串原样保留，省略与null区分。编码为无空白UTF-8 JSON：字符串只转义双引号、反斜线和U+0000～001F，控制字符统一为小写十六进制六字符转义；其余标量字符原样，拒绝孤立代理项；布尔／null用JSON字面量，有界number仅允许整数、无前导零，负零编码为0。对这些字节计算小写十六进制SHA-256。前端保存原请求及摘要用于核查，不以重新编辑后的表单重算原操作。共享技术函数须以键顺序、转义、补充字符、null／省略及十进制字符串固定向量验证，不把hash当正文或授权证明。

无法得到结果时，原操作引用及输入保留在当前内存；不把未保存表单写浏览器存储。刷新后可凭页面URL中的原operationId或服务端近期操作列表找回；如果原请求未登记且身份丢失，则显示无法证明，不猜造另一个创建请求。没有自动重试业务写的通用HTTP拦截器。

### 4.2 只读查询、内部恢复与观察上限

- 原operationId查询及近期操作查询严格只读，已有结果返回准确resultRefs；NOT_REGISTERED_UNPROVEN不能等同于“未执行”。GET不得登记恢复任务、触发终结或写业务结果，查询查无、刷新页面及查询预算到限都不是取消依据。
- 不提供用户可调用的独立resolve REST操作，也不以其他名称提供人工核实／终结接口。安全核查及必要CANCELLED_NO_EFFECT仅由[Strategy受控内部恢复](RECOVERY.md#operations)完成；该内部写与GET查询分开，前端只观察原operation结果，不要求本人逐项批准普通安全恢复。
- 内部恢复保留后端原operationId、operationKind、targetRefs、payloadHash/hashRevision及原请求修订；使用原写请求的摘要和已可靠保存结果，不让客户端重新提交恢复摘要。原锁、可靠回执及迟到封闭不变；后端无可信原上下文、数据库不可用、锁不可得或结果证据不足时继续UNRESOLVED，不能凭客户端超时或普通查无自动取消。
- 原operation自动观察保持既定上限：一轮最多60秒／5次含即时首查，后续最短间隔5/10/15/20秒从前次结束计，遵守Retry-After；终态、离页、后台、离线、取消或预算到限停止。不得由普通5秒显示定时器另开一轮。到限仅停止观察，不是业务失败或未执行；本人可再次明确查询，未知时优先原引用，不提示换身份重建。
- Market的request查询／取消／显式重试仍为临时有限取数协议；同在途attemptKey幂等，不登记Strategy operation表，重启后按当前合法需求明确重取。

<a id="market"></a>
## 5. Market路径与DTO整合

以下路径沿已确认局部合同；同进程模块用公开类型化接口，不要求绕HTTP。

| 入口 | 请求要点 | 返回／边界 |
| --- | --- | --- |
| `POST /api/v2/market/history-requests` | MarketDemand＋attemptKey＋预算修订；scope为RUN或USER_HISTORY | demandId、consumerScope、requestId、state、statusUrl、实际预算；独立查询不需businessRunId |
| `GET /api/v2/market/history-requests/{id}` | 原requestId | 原范围、actualCoverage/gaps、state、原因、notBefore、budget／revision；不可查不证明网络从未发生 |
| `POST /api/v2/market/history-requests/{id}/cancel`、`.../{id}/retry` | expectedRevision、attemptKey；retry明确一次新尝试 | 取消只影响原需求；重试核来源控制和当前合法范围，不无限续接 |
| `GET /api/v2/market/candles` | demandId、from/to微秒、granularity、cursor、limit | 已有固定内容的页、snapshotId、实际覆盖／质量；不隐式下载 |
| `GET /api/v2/market/status` | 目标demandId／consumerScope过滤，可无运行查询总接入状态 | 已有需求、连接、来源控制、freshness、资源、asOf及修订；不返回统一“可交易”开关 |
| `GET /api/v2/market/events` | 当前查看需求过滤 | 只通知已有状态／内容版本，不能以订阅自动申请大范围 |
| `prepareHistory/readSnapshot/readCandles`等内部公开能力 | 原MarketDemand及固定范围／截止 | 继续沿模块合同，不开放内部仓储 |
| `freezeSelection/readSelection/releaseSelection`内部能力 | demandId、范围、contentRevision／selectionId | Backtest从Market取得固定内容；Market不命名或创建数据集 |

MarketDemand必填`market=BINANCE_SPOT,symbol=BTCUSDT,granularity,fields,from,to,allowedFrom,knownThrough,mode,sourceBoundary`及身份；from<to且不超过请求可知边界，调用方字段与来源真实能力均验证。USER_HISTORY为mode=HISTORY，由服务端确认allowedFrom=显式from；RUN的allowedFrom来自运行入口而非浏览器任意扩大。所需字段、完成证据及能力以[共同输入](../contracts/MARKET-DECISION.md#input)为准，unsupported/无权限明确报告，不裁成今天。

“另存数据集”只导航Backtest唯一流程并携demandId、选区、内容修订及已有selection引用；P3确定其HTTP保存／状态路径，不在本批虚构Market保存API。内容固定后变更行情不能替换原selection；保存未知查Backtest原操作，不分配第二数据集身份。

<a id="strategy"></a>
## 6. Strategy路径与DTO整合

| 入口（全部以`/api/v2`开头） | 关键请求／结果 | 成功的准确含义 |
| --- | --- | --- |
| `POST /strategies`；`GET /strategies`、`GET /strategies/{id}` | purpose/name/description及命令信封；查询返回档案、活动稿、当前／待应用引用 | 新建DISABLED＋首稿v1；列表不据名称猜身份 |
| `PATCH /strategies/{id}` | 元信息、原operationId、expectedRevision | 原子查重及改名回执，归档先恢复；不改变执行版本 |
| `POST /strategies/{id}/drafts`；`PUT /strategies/{id}/drafts/{draftId}` | 来源／目标修订及内容；返回versionNo、savedContentId/contentRevision/hash、validationIssues（savedContentId引用通用contentId） | POST新稿下一号；PUT同号新内容修订；检查不通过仍可保存合法结构 |
| `POST /strategies/{id}/drafts/{draftId}/abandon` | 明确放弃及修订 | ABANDONED才释放活动名额，不能用超时推断成功 |
| `POST /strategies/{id}/copies` | sourceContentRef/revision、目标同策略或新策略／用途 | 自动固定准确合法源并共同创建新稿；不复制运行状态 |
| `POST /strategies/{id}/enable`、`disable`、`archive`、`restore` | 档案修订与操作键 | 改管理状态不启动运行；归档核活动依赖，restore回DISABLED |
| `GET /strategies/{id}/versions`、`.../{id}/contents/{contentId}` | 准确身份，版本／修订游标 | 原保存内容、检查依据及来源；不以当前配置补旧历史 |
| `POST /strategy-comparisons` | left/right准确合法content引用及修订 | 只读changedPaths、old/new值／单位、语义原因；不落新策略或应用 |
| `POST /strategy-applications/preview` | scope、contentRef；服务端获取执行／经济事实修订 | previewId/contentHash/scopeRevision/factRevisions/impactHash、实际影响及受限原因 |
| `POST /strategy-applications` | 原previewId/hash、本人确认、operationId及信封 | PENDING或可证APPLIED；前提变化IMPACT_CHANGED，不重新默认确认 |
| `GET /strategy-operations/{operationId}`、`GET /strategy-operations` | 原身份或近期目标／状态过滤 | 原结果及引用，不将空列表当未执行 |
| `GET /strategy-runs/{scope}/evaluations`、`.../evaluations/{roundId}` | scope、游标／范围／结果过滤，详情subject分页 | 原轮状态、版本、全部decision及依据／缺项，不重算 |
| `GET /strategy-runs/{scope}/state` | scope、状态／份额分页 | 必要计数、激活/H/basis、中断／受限及原操作引用，无第二资金余额 |
| `GET /strategy-runs/{scope}/evaluation-events` | 当前scope运行页的必要状态提示；实时输出另按开关消费 | 已提交roundId／状态变化及重要保护提示，不推执行命令；输出默认关闭不关闭当前页必要状态提示 |

模块中尚未给独立HTTP路径的取消待应用／回退操作继续由应用服务沿原operation／application语义处理；本批统一映射：`POST /api/v2/strategy-applications/{applicationId}/cancel`携原目标修订及新的取消operationId，返回原申请当前状态；已APPLIED返回冲突，不能回滚。同步推进原申请结果时，取消键与原申请键须在scope之前按[PERSISTENCE锁序](PERSISTENCE.md#transactions)排序取得。回退不增专门捷径，选旧准确固定版本走同preview→application合同。

预览所用factRevisions必须服务端经权威公开接口取得；客户端只回传原preview引用／摘要，不提交可被当作资金或持仓真相的数字。正式evaluate/resolveRound/queryCandidates等内部能力不开放“点一下重算并交易”的HTTP接口。Trading接收／预占与真实执行合同留P2，页面不能把Candidate当订单。

<a id="pagination"></a>
## 7. 有界查询和快照

统一页外形`items,nextCursor,hasMore`，附snapshotId或resourceRevision及asOfUs。游标是不透明值，绑定资源／scope、过滤、排序、页长、固定内容修订和最后键；篡改／跨scope返回INVALID_CURSOR，内容消失返回CONTENT_GONE，不能静默改读“现在的下一页”。

| 资源 | 默认／上限 | 稳定排序与快照 |
| --- | --- | --- |
| Market根 | 100／1000 | openAt升序＋根身份，绑定snapshotId；形成内容更换不拼旧页 |
| 策略列表／版本历史 | 20／100 | strategyId或versionNo＋身份；列表绑定查询时修订视图，失效重读首页 |
| 正式轮／subject／状态 | 20／100 | roundSeq倒序＋roundId；subject/state按稳定键，固定原轮或状态修订 |
| 近期操作 | 20／20 | 记录时间倒序＋operationId，原操作至少30天查询保证不因分页减少 |

不可变正式轮可按首次查询的最大roundSeq做高水位分页；可变列表用短期有界快照标识／修订检查，失效重新查询当前首页，不长期占数据库事务。详细大证据／差异按路径或块有界读取；资源不足明确错误，不截断整轮然后称完整。HTTP页重复不得使业务状态推进。

<a id="sse"></a>
## 8. SSE通知和重连

事件外形为`event: resource-changed/protection-changed/resync-required`，data含backendInstanceId、eventSeq（字符串）、resourceType/resourceId、scope或consumerScope、resourceRevision、roundId可选、occurredAtUs、reasonCodes、statusUrl；不带密钥、订单命令或未持久候选。SSE id仅在当前连接／进程代次用于去重，不承诺跨重启重放或持久投递。

先注册监听并发起有限订阅连接尝试，再GET当前权威状态，不等待SSE open；期间事件只置dirty，高于已查修订再合并查询，旧响应按资源修订和视图代次丢弃。正常通知不迫使每条GET，普通内容按[前端显示间隔](FRONTEND.md#cadence)合并；重要保护事件立即提示，按FRONTEND当前资源读取预算合并一次当前查询；处于受限读取时仍立即提示，查询须等待下一允许探测条件，不绕过退避／预算。SSE无事件不能证明无变化或仍新鲜：当前可见资源按同一显示窗口作有界REST当前态校准，漏提示仍能收敛，不订阅／查询全部历史。原operation观察不加入此校准，仍有独立60秒5次上限。

工程初值：每连接队列最多128条小提示且总计≤256KiB，15秒心跳仅查传输存活；慢消费者溢出发送resync-required或关闭连接，客户端按同一读取预算重新GET，不阻Market接收或Strategy提交。提示可合并同资源最高修订，不能把未核保护展示成已解除；实际内存开销／连接负载须测，不是性能承诺。

断线、backendInstanceId变化、溢出或页面重新可见时，重新订阅并按FRONTEND当前资源读取预算查询当前态；SSE恢复只合并一个探测意图，不重置失败计数／退避／限额；到允许时刻作一次权威GET，即使SSE仍断也由同一低频计时器探测REST；不依赖Last-Event-ID补全所有历史。原生EventSource自动重连须受应用生命周期管理，离页显式close；输出关闭立即解绑输出消费器，若当前运行页仍需状态小提示则共享连接保留，无其他消费者才close。应用控制重连退避1/2/4/8/16/30秒并遵守服务端等待，同视图不并排开连接。连接与页面快照当前性分列，只有新权威GET才更新已读快照；重连本身不证明行情新鲜。具体退避、滚动预算、单在途及页面／Market过时区分唯一见[FRONTEND §3](FRONTEND.md#cadence)，不能把页面没新快照写成后端DISCONNECTED。重新连接不自动重做命令、不启动采集／计算，也不补印关闭期间正式输出。

<a id="verification"></a>
## 9. 联合验收与交接

以下是待实现的契约／浏览器／真实数据库验收，不能以本文检查记为测试通过。

| 用例 | 接口与持久／恢复操作 | 预期结果及禁止 |
| --- | --- | --- |
| API-01 创建到应用 | create→PUT保存→检查issues→preview→application；查原operation/application | 首稿v1、多次保存不同contentRevision；不完整可保存、不可应用；PENDING≠APPLIED，保存／应用不启动 |
| API-02／R1 | Alpha/alpha冲突、归档占名；同operation重投／ACK丢失→GET，所属后端内部核查 | 原IDs与号唯一；同键异内容409；符合内部恢复前提的无效果终结封住迟到原写，不自动后缀 |
| API-03 冲突／迟到 | 旧expectedRevision、旧preview事实、旧保存回执晚于新编辑 | 保留输入，REVISION_CONFLICT／IMPACT_CHANGED；不覆盖新表单或自动确认 |
| API-04／R2 | 无运行USER_HISTORY请求2025-01-01～02→页查询→唯一另存入口 | 不要求runId、不改当日；RUN已有3根仍EMA5不足；另存未知查Backtest原操作 |
| API-05／R3 | 来源等待／普通超时／控制存储失败→请求状态及显式retry | SOURCE_WAIT、BUDGET_WAIT、传输失败分开，重启和新ID不清可靠控制，无GET永久账本 |
| API-06 SSE与频率 | 输出关闭、漏提示、慢客户端溢出；5秒改10秒；2秒收到保存回执／保护 | 轻量状态提示保留且漏提示可经有界校准收敛；不重复业务／续原操作观察；关键状态立即，1s／3s／15s不变 |
| API-07 未知观察 | 原操作一直未终结；后台／离页／Retry-After | 最多60秒5次，停止后不被显示定时器续轮；404不证明失败 |
| API-08／RD-01～05 | 按模块固定数值建正式轮，读evaluations及证据；C中故障／提交未知 | 返回原算法结果／三态和完整subject；候选仅D可证后公开，无半组保存 |
| API-09／RD-13输入／IRR-001 | 微秒转换、零成交／缺根、完整后续秒证据经REST往返 | 数值／时间无损，不偷未来；API不另算模拟成交 |
| API-10／L15/L16 | 关闭／重开输出、版本语义比较、两scope同对象号、旧H接续 | 正式记录不增减，约200行完整块；比较不写业务，状态隔离，不补峰值 |

以下P103-R1／R2用例专指本次返工；原API-02／04中的R1／R2仍指P1-02历史返工，不替换其覆盖。

| 新增用例 | 固定输入／动作 | 预期结果 |
| --- | --- | --- |
| P103-R1-API | 对成功ACK丢失、仍持原锁、原记录查无、数据库不可读各查询一次；重复GET及近期查询 | GET和查询链不写状态、不唤醒终结；成功返回原IDs，其余准确待核；没有独立人工核实REST，内部触发／终结按RECOVERY验收 |
| P103-R2-API | 当前页3次GET失败后SSE恢复但GET仍失败；另分支SSE不恢复但REST恢复 | 两分支共用FRONTEND探测预算／单在途，前者不假报恢复，后者取得权威快照后自动恢复显示；不查原operation／列表、不发业务命令 |

P1工程阶段验证DTO、前端编码、数据库成功证据、SSE资源与类型精度；P2沿同版本API原则扩订单／资金／账户命令、身份授权、真实未知查询及SECURITY，不把本批公共错误枚举当其完整状态机。P3补Backtest唯一数据集保存、模拟任务与检查点路径，P4做全链、慢浏览器及容量验收。来源：[SYSTEM前后端边界](SYSTEM.md#principles)、[COMMON](../history/workspace/planning/COMMON.md)、[HBP阶段](../HANDBOOK-PLAN.md#phase)。具体依赖组合、实际版本兼容及端到端均未验证。

---

<a id="p202-api"></a>
## 10. P2-02 Trading／Portfolio增补

**增补ID：V2-API-P202｜修订p202-r01｜CONFIRMED。** 基线`061b81ba8eefc6eb1e26b244546f79495a3e4424`。以上P1正文及语义逐字保留；以下只扩Trading／Portfolio，完整Account／Security仍归P2-03。主定义：[TRADING](../modules/TRADING.md)、[PORTFOLIO](../modules/PORTFOLIO.md)。

审核接续：上述P2-02增补按准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`接续Human文档PASS；修订及下列技术正文保持，原后续安排保留当时范围。P2-03新增仅见文末独立分段。

### 10.1 身份、命令和表示

所有路径以`/api/v2`开头；scope由后端解析purpose/businessRunId及实际账户绑定，客户端不能用purpose字段将模拟对象改为实盘。Trading requestId是稳定原委托请求，不是P1 Market临时取数requestId，resourceType和路径始终区分。

写信封沿§4的原operation、准确kind／目标／业务payload／前提修订及hash原则，P2采用`hashRevision=p202-command-json-r01`，规范化字节规则与P1相同。准确scope／账户、预览确认和expectedRevisions进入payload；后端重算，原内容及hash可靠保存。同键同内容先返回原结果，同键异内容409，无通用自动重发写命令拦截器。所有高风险动作仍核当前本人操作来源及同源防护；P2-03安全实现未完成前不能宣称具备真实使用准入。

自动candidate接纳仅后端内部接口，无提交旧candidate或直接调用交易所的REST。服务端产生intent/request/reservation/application关联，客户端不得提供账面余额或任改关联。预览POST严格只读，返回带完整输入、权威修订及hash的有界可核引用；它不是永久授权。确认核当前相关修订，失效重取，不以缺省TTL延长业务资格。

金额、数量、价格、fee及实际cash仍为十进制字符串；派生成本／内部分类可给`exactValue:{num,den,revision:"exact-ratio-r01"}`及`displayValue/displayOnly:true`，判据由后端精确运算。ratio是同一值的表示，显示值不能回传作真实资金；微秒及revision沿P1字符串。缺值附原因和affectedComponents，不能0兜底。

### 10.2 资源与最小路径

| 路径／动作 | 身份与前提 | 返回和责任 |
| --- | --- | --- |
| `GET /trading/intents/{id}`、`.../requests/{id}` | scope及原ID | candidate/round或manualOperation、logicalBuy、reservation、claim、sendKnowledge；查无不证未发 |
| `GET /trading/orders`、`.../orders/{orderRef}`、`.../orders/{orderRef}/fills` | 账户／scope过滤，服务端不透明复合orderRef | 原order/client及别名、外部状态、累计量和明细覆盖、余量、fee／application／Account依据分列 |
| `GET /trading/fills/{fillRef}` | 原复合fillRef及必要revision | 真实base/quote/time、fee项与完整性、来源冲突／correction、application根，不另算成本 |
| `POST /trading/manual-settlements/preview` | 准确share、本人数量／限价 | 当前可用、冲突订单、有效参考／偏离、费用、预览依据与修订；不预占／取消 |
| `POST /trading/manual-settlements` | 原operation、preview/hash、本人确认；触发时有低价确认 | T-ACCEPT可证后201及原intent/request/reservation，仅表示稳定接收。变化409 IMPACT_CHANGED，不能自动改数量确认 |
| `POST /trading/cancellations/preview`、`.../cancellations` | 准确orderRef、理由／范围／条件、确认及expected revisions | 可靠登记202及cancelOperation；不等于撤成，ONLY_NEW失败不降级 |
| `POST /trading/batch-cancellations/preview`、`.../batch-cancellations` | 确切受管清单、账户、本人确认及修订 | 批操作只编排原清单，各项有稳定cancel子键和独立结果；新增订单不自动纳入，不盲撤全账户 |
| `POST /trading/original-checks` | 原request/order/cancel及既有责任 | 本人明确请求一次有界外部只读核查，合并Account工作；返回原责任及工作引用，不清责任／配平／公开resolve，不形成委托 |
| `POST /trading/runs/{scope}/controls/preview`、`.../controls` | STOP_BUY/STOP_AUTO/FORBID_NEW等准确动作、原原因及controlRevision；恢复含本人确认 | 说明旧责任，门等待仍处理中，控制与回执可靠才生效。禁写／隔离沿所属原因服务，不能任意设READY |
| `GET /trading/operations/{id}`、`.../operations` | 原operation或近期过滤 | 原结果／处理中／UNRESOLVED及关联；严格本地只读，不触发交易所查询或业务修复 |
| `GET /portfolio/scopes/{scope}`、`.../positions`、`.../positions/{logicalBuyId}` | 当前scope／revision及分页 | 本金、盈利、pending、组／cycle、share数量成本／锁、预占、权益和风险有效性，账户总余额不是可用本金 |
| `GET /portfolio/reservations/{id}`、`.../applications/{id}` | 原身份／修订 | 消耗／保护／释放与原责任；原application目标／差额／前序／known和final masks／可靠回执 |
| `POST /portfolio/scopes/{scope}/changes/preview`、`.../changes` | 准确资本／配置变更及增加或减少本金／盈利类别；operation、本人确认、preview及修订 | 原子配置／资金变更＋现金流中性记录＋回执；COMMIT未知503查原键，不重复增减；无利润转本金 |
| `POST /portfolio/positions/{id}/lock`、`.../unlock` | 原operation、expected revision、本人确认及解锁依据 | 同logicalBuy后续到账承接锁定，不取消旧单或释放组；缺解锁依据423 |
| `POST /portfolio/scopes/{scope}/risk-recoveries` | 原operation、准确原因列表、当前经济／风险／配置修订及本人确认 | 仅解除核合格的所列锁存原因，其他原因保留，不重置本金／高点 |
| `GET /portfolio/operations/{id}`、`.../operations` | 原操作／近期过滤 | 原变更与回执，GET只读，查无不等于未执行 |

candidate/request→order→fill/fee→application及reservation/group/share链接指向各自权威，不返回密钥、签名或可调用permit。同进程用公开类型化服务，不为这些API引入反向依赖。需要当前Account／Trading／Strategy证据的真实Portfolio资金确认及解锁等路径由Trading既有运行协调控制器承接：持门取各owner公开证据，再传Portfolio自有命令；纯Portfolio查询仍归Portfolio。不让Portfolio反向导入、不交root/common协调，经济计算及持久化仍归Portfolio。当前Account引用只承接已验收合同所需事实，不提前设计P2-03页面／完整查询API。

### 10.3 并列状态、失败及有界查询

按对象实际适用分别返回`commandResult、sendKnowledge、orderState、fillCoverage、feeCompleteness、economicApplication、accountEvidence`。余量标活动／未知／可证结束；取消后仍可同时有成交及fee待核。application PENDING可包含已应用可靠分量，不能一律当失败。Account引用含准确账户、范围、来源／coverage／reconciliation修订、是否仍适用及受限原因，不是永久绿灯。

| 情形 | 响应与允许动作 |
| --- | --- |
| 原子接收／配置变更可证 | 201/200及原IDs/revisions/receipt，显示接收或配置生效，不称交易完成 |
| 可靠登记但处理中 | 202及原operation/statusUrl；仅内存等门不能声称可靠受理，未知返回503并保原键 |
| 同键异内容／修订／预览变化 | 409 KEY_CONFLICT/REVISION_CONFLICT/IMPACT_CHANGED；保留输入，重看影响并确认，不后台自动确认 |
| 明确余额／范围／过滤器不足 | 422及准确原因；不缩单、改价或挪别的资金 |
| 未知／依赖缺证 | 503 UNRESOLVED或423 DEPENDENCY_UNPROVEN，原身份及queryOnly；无force-clear/retry-order/任意配平 |
| 404／观察到限 | 只表示当前本地不可查或停止自动观察，不证明外部不存在，不换键重发 |

原operation、未知request及cancel的页面观察沿独立一轮60秒／5次上限，普通5秒显示和SSE不续轮；本人可再次明确查询原状态。后台Account原责任核查与页面观察分开，GET不会启动外部读取。original-check只合并有限只读需求，不重置源预算／等待；完整分页预算留P2-03，缺实现则如实受限。

新列表默认20／上限100，近期操作20／20；fills按业务时刻及稳定复合键展示，固定sourceRevision／高水位，此显示顺序不决定经济顺序。可变持仓／预占绑定economicRevision，失效重读首页，不长持数据库事务，不静默截断后称完整。未知原责任持续可定位，正式事实不因普通摘要留存规则删除；原P1历史／操作留存保持。

SSE仍只提示resource/protection变化、scope/revision/statusUrl；fee／更正和未知保护即时提示，查询沿原有预算。漏事件、断线、离页或关闭不取消订单、释放预占、重复应用或发业务命令。临时日志不是可靠投递载体。

### 10.4 联合验收

未来API契约／组件测试固定RD-09旧0.008预览遇成交0.004，须409且外发0；RD-07未知／404只查原键，普通GET的数据库写及外部请求均0；RD-11应用ACK丢失后原回执一致、重复delta0；本金900/盈利100/预算1000明确不可买。另验证逐单批撤、隔离拒绝、同键异hash、ratio往返、60秒5次不被SSE续轮、无前端candidate执行接口。[持久化增补](PERSISTENCE.md#p202-transactions)以真实PostgreSQL证明可靠结果，本批不运行业务测试。

---

<a id="p203-api"></a>
## 11. P2-03 Account／Security接口增补

**增补ID：V2-API-P203｜修订p203-r02｜CONFIRMED（Human凭据文档验收通过）；其余p203-r01保持CONFIRMED，工程未验证。** 基线`513f43bdf7886c564d78e6cd04cf586591d1cd7f`；以上P1／P2-02正文保持CONFIRMED。主定义为[Account](../modules/ACCOUNT.md#interfaces)及[Security](SECURITY.md#local-api)，本节只落实传输及操作结果。

修订与历史：p203-r01已按准确提交`accbb37e408da87c90f42c2501e1da18b41c59f5`获Human文档PASS。此次按Human明确的本地AES-256-GCM／同机主密钥／自动解锁选择，仅同步[Security r02](SECURITY.md#secrets)所需凭据字段、流程、错误与验收；Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核`PASS_WITH_NOTES`，批准凭据r02文档设计验收，包括本文件p203-r02凭据差异；其余原技术合同沿用，本批不改技术正文。旧GNOME／Secret Service技术选择已被本次明确替代；原待审核／后续文字按编制历史解释，工程及P2阶段验收不自动通过。

### 11.1 信封、秘密与账户作用域

Account级查询／初次接入无需先有运行；信封固定exchange/environment/accountIdentity（待验证时用bindingCandidateId），涉及受管运行才强制scope/purpose。币量、费用、ExactRatio、ID及微秒时间沿原无损表示。`expectedRevisions`列binding、credential、identity、evidence、reconciliation、activity及必要T/P资源修订，不接受一个总revision掩盖依赖。`hashRevision=p203-command-json-r01`沿P1规范化字节，新增字段含准确预览／确认hash；同operation同内容返回原结果、异内容409，未知先查原身份，不通用自动重发。

敏感输入是例外编码路径：API Key／Secret仅从受保护POST body进入后端本地AES-256-GCM适配器，可靠写加密文件后保存STAGED引用；不进入普通operation payload／日志／导出。幂等记录只存原stageOperationId、opaque stagedRef/revision及非秘密摘要，同内容由受信适配器在门外完整认证解密原记录后短期常数时间比较，不能用前端明文hash作证明。响应不回完整Key／Secret／master.key／签名／已签URL；原同源会话及CSRF保持。启动与必要取用自动解密，不新增解锁接口、主密码输入或密钥管理页面；GET只读，不触发凭据准备、恢复或账户验证。

| 本机REST路径 | 必要输入／语义及输出 |
| --- | --- |
| `POST /api/v2/local-session/pair`、`.../logout` | 一次TTY配对码／原会话＋前置CSRF与精确Origin；只创建／销毁单个人本机会话，不授权运行。code与session不入URL；GET本机页面不自动配对 |
| `POST /api/v2/account/credential-stages` | 原operation、环境、受保护secret body或准确已有ref；202/200返回stagedRef及准备结果，无实际账户验证完成承诺 |
| `POST /api/v2/account/binding-previews` | 原operation、stagedRef/revision、预期账户及用途；请求有限只读身份／能力／基线验证，202返回原preview操作；结果GET只读，不在GET中再次验证 |
| `GET /api/v2/account/binding-previews/{id}` | 原验证结果／真实UID及环境、来源时间、已有资产、能力级别、缺口及影响hash；未验证身份不能确认成可交易 |
| `POST /api/v2/account/bindings` | 原operation、准确previewId/hash及前提修订、本人专用用途确认；可靠保存绑定，无注资或启用交易副作用；陈旧409重新预览 |
| `GET /api/v2/account/bindings/{id}`、`.../capabilities` | 当前身份／credentialRef状态、分项READ／TRADE／canTrade／filter／fee／ONLY_NEW／STP、OFFICIAL_DOCUMENTED等证据级别及失效原因 |
| `GET .../{id}/balances`、`.../observations`、`.../coverage` | 仅已存free/locked/total、实际费用资产／原订单观察、C/G／页及订阅代次；范围／cursor绑定结果revision，默认100上限1000，响应含实际范围和未决，不扫全历史 |
| `POST .../{id}/reconciliations` | 原operation、有限资产／订单／时间目标、expectedBindingRevision；唯一有界工作合并，不重复起扫描器，返回workId/reconciliationId、预算／notBefore、受影响范围及statusUrl。可能补记已发生本地事实，无交易所写入 |
| `GET .../{id}/reconciliations/{rid}` | 原work与slice、NOT_READ/PARTIAL/STORED、C/G、UNRESOLVED/PARTIALLY_RECONCILED/RECONCILED分别返回；结果revision、当前适用性、依赖摘要及合法继续条件，GET不续预算 |
| `GET .../{id}/activities`、`.../activities/{aid}` | 已存外部资金／人工成交／孤儿线索、相关原事实和待证归属；不把外部BTC显示为受管持仓 |
| `POST .../{id}/attribution-previews`、`.../attributions` | 原activity／fact及目标来源、份额／成本／数量证据→预览；确认绑定previewHash及全部当前修订。成功只表示归属依据可靠保存，Trading／Portfolio交付及核清状态另返回，不承诺马上可用 |
| `POST .../{id}/credential-previews`、`.../credentials/activate` | K2 preparedRef→同账户／环境／权限有限验证→准确摘要确认；切换在原N1门生效，K2错误不切，旧K1已停用不回退 |
| `POST .../{id}/credentials/{ref}/deactivate`、`.../delete-secret` | 前者可靠撤本地新使用资格，允许有未清单；后者需已停用并按准确ref/revision删除受控加密文件，保留历史引用。分别返回停用、删除、旧外部责任及查询能力，不能叫交易所“已吊销” |
| `POST .../{id}/deactivate`、`.../archive`、`.../detach` | 原operation与准确修订／影响确认；归档不删历史，detach按无受管现金／尾量／未知责任条件；资金退出仍走Portfolio原入口，不能隐式归零 |
| `GET /api/v2/account/operations/{operationId}` | 原结果纯读，包含UNKNOWN／WAITING_SOURCE／WAITING_SECRET／可靠结果和引用；404不证明未执行，不生成新业务操作 |

路径省略号均承接`/api/v2/account/bindings`；本机命令路由控制器调用模块公开服务，不持有私有repository。Trading内部协调`pendingObservationDeliveries/ack`、ComparisonInput与publish/verifyApplicable不暴露为前端可填T/P快照或自行核清的POST。API不提供forceReconcile、targetBalance、clearUnknown、直接改exchangePermission或通用repair入口。

### 11.2 结果、未知与后端限制

202仅接受有界工作／验证，不是STORED／RECONCILED；200可含部分／未决。操作效果与知识分开：`COMMIT_UNKNOWN`可能已保存；旧receipt在当前revision已变时可返回原成功及当前不适用，不能覆盖新头。未通过明确前提400／409，身份／环境／隔离／权限403并带准确reason，来源等待429或503及notBefore，本地凭据不可用503，reason区分缺／坏master、文件／认证损坏、权限／路径、存储未验证及写入未知，不泄露底层秘密或任意主机路径。文件操作结果未知与COMMIT_UNKNOWN分别保留，原operation查询，不返回“未执行”。未知不能伪装明确失败或自动提交另一operation。

后台核对触发有可靠保存的scope／预算／continuation；GET/SSE只是现有事实投影，不隐式私有GET、工作推进、确认归属或经济应用。本人核对动作提示“可补记既有成交及费用到本地”，不提示会发撤单。凭据停用、隔离、灾后禁止在后端逐动作重验；人工取消也不能绕过。源等待共用[Account预算](../modules/ACCOUNT.md#bounded)，不靠页面轮询开第二预算。

N2-C DTO逐项传grossObserved、knownAppliedComponents、known/final masks、unknownFeeLiability、pendingClassification、netAssetFinal与Portfolio可分配额；净额未证字段显式未知，不能通过空值转换为0。应用回执／覆盖／当前动作证据独立输出，不返回一个“账户已READY”。

未来接口与离线浏览器契约固定：绑定预览后UID改变→409／写0；同operation异内容→409；余额1100但费未知→可分配增量0；STORED未交付→GET返回待交而不修复；GET/SSE的DB业务写及外部查询均0；归属前提变化不应用；K1停用但旧单仍可见；API Key／Secret／master.key在响应／URL／错误／普通payload泄漏0；正常重启自动解密无需密码，缺key不重建、文件错误不启用、解密成功不解除原保护；隔离／灾后发撤0；会话到期不结束后台原单。真实DB原操作未知按Persistence验证，本批未运行测试。


<a id="p302-api"></a>
## 12. P3-02 Backtest 接口增补

> **增补 ID：V2-API-P302｜修订：p302-r02｜状态：CONFIRMED / P3_02_HUMAN_PASS。** 本节仅落实 [BACKTEST r02](../modules/BACKTEST.md)，原 P1/P2 正文、修订和 CONFIRMED 验收均不变；共同模拟算法仍以 [SIMULATION r01](../contracts/SIMULATION.md) 为准。本节接口、数据库和浏览器测试均未执行。
> 验收接续：Human 已接受准确提交 `906049703669cd6a5a242eb10dfd697c27da2867` 上的独立审核 `PASS_WITH_NOTES`，正式批准本增补 p302-r02 的 `P3_02_HUMAN_PASS`，仅限文档技术设计；本次只更新验收元数据，技术正文与修订不变，全部工程待验保持，不表示工程 VERIFIED。

### 12.1 身份、字段与命令

所有以下路径前缀为 `/api/v2/backtest`，沿既有本机会话／来源校验，不增加真实账户、秘密权限或私有下单 API。`datasetId` 为目录、`inputRevisionId` 为一次不可变输入、`planId` 为单次／参数／滚动计划；`planCandidateId` 区分于 Strategy 交易 candidateId；`windowId` 只编排窗口，`attemptId` 对应一次独立 `businessRunId` 和 BACKTEST scope。Market requestId/selectionId、Trading requestId、诊断 traceId 不能代替持久 operationId；scope 由服务端解析并核归属，不接受跨运行或真实 accountRef/credentialRef。

新命令信封为 `operationId, operationKind, hashRevision=p302-command-json-r01, payloadHash, expectedRevisions, payload`；沿 §4 同一规范字节算法，由服务端重算。准确路径目标、源修订、条件、预览／确认均入 hash；新对象尚无目标修订可显式 null，但来源仍须准确。同键先查原结果，同键同内容返回原结果、异内容409；原键保护与业务写／回执同事务。命令kind固定为DATASET_SAVE／DATASET_METADATA_UPDATE／DATASET_DELETE、PLAN_CREATE／PLAN_UPDATE／PLAN_START／PLAN_CANCEL、RUN_CANCEL、ATTEMPT_RETRY，分别绑定下表对应POST／PATCH目标；同键换kind或目标也是异内容。expectedRevisions使用准确datasetMetaRevision、planRevision、controlRevision、runRevision及源contentRevision等命名字段，不把显示时间戳当修订。客户端不自动重送未知命令。读原操作不触发恢复，后台原 owner 在相同排他范围内新 READ COMMITTED 核查才可继续。

| 字段／DTO | 类型、单位、范围与固定要求 |
| --- | --- |
| 通用 ID／修订 | UUID 或公开不透明字符串；revision、业务序号、规模 count、epochMicros 均十进制整数字符串；页长及有限 days 为 JSON 整数；金额／价格／量／费率为无损十进制字符串，精确比率沿既有 ratio DTO |
| DatasetSave | selectionRef={demandId,selectionId,contentRevision,fromUs,toUs}，from<to；name 1～80 Unicode 码点、description≤2000，可重名。纠错另带 sourceDatasetId/sourceInputRevisionId/correctionReason；固定旧输入不得 PATCH |
| DatasetRead | datasetId/inputRevisionId、metaRevision、lifecycle、source、实际／请求范围、粒度／字段／单位、coverage/gaps/applicability、manifest/hash、活动与历史引用、save/deleteOperationRef、inputAvailability；内容按有界块返回 |
| PlanDraft | name/description、planKind=SINGLE/PARAMETER/ROLLING；inputRef={datasetId,inputRevisionId}或selectionRef（互斥，后者附拟保存name/description，确认准备时走唯一保存流程）、fromUs/toUs、strategySource={strategyId,contentId,contentRevision,contentHash,versionId?}，合法已保存 BACKTEST 源；initialCapitalUsdt>0、budgetUsdt>0、targetGroupCount 正整数，Portfolio 核原合法性 |
| 固定执行条件 | schedule={anchorAtUs,intervalUs>0}，默认 intervalUs=15000000，仅间隔默认，anchor明确；buyFeePercent/sellFeePercent 必填且0～5，0标零费假设；modelRevision/programRevision/precisionRevision/filterRevision及实际tick/step/feeUnit等正值；initializationRange/scoreFromUs不得越总输入范围 |
| 有限候选 | PARAMETER/ROLLING 必有 baselineRef 和有限定义：明确源清单或 Strategy 公开 parameterKey/itemId 的 typed values/range{start,end,step>0}；逐字段单位／整数／合法性沿 Strategy，不接受任意JSON路径。保存可带语义 issues，执行不得带非法候选 |
| 滚动条件 | selectionDays=28/validationDays=7/stepDays=7为初始模板，均正整数且stepDays≥validationDays；timeZone=Asia/Shanghai、总范围业务日界半开，返回全部完整窗及间隙／未覆盖尾段 |
| Preview | previewId/previewHash、准确条件及 expectedRevisions、validationIssues[{path,code,reason,affectedRange}]、固定候选／窗口清单hash和数量、资源估计、源稿固定／副本名称数量影响；只读有界计算，不生成业务制品 |
| Confirm／取消／重试 | start携原previewId/hash、expectedRevisions、explicitConfirmation；delete同样携准确影响摘要；cancel携目标control/run修订及明确确认；技术重试携failedAttemptId、同条件hash、windowId/stage（适用时）及确认，条件改变须新计划 |

preview 可持短期只读结果缓存，分页绑定 previewId/hash；缓存失效或重启不可查返回409/410并重做预览，不把时间届满当授权，不持长期 DB 事务。start 锁下重核源修订、输入引用／适用性、有限清单和影响，不以 preview 成功代替写时检查。selectionRef方案预存唯一save子operationId，确认包含保存影响，PREPARING先取得原固定内容并按同一datasets协议发布READY，再固定run输入；不要求先手动另存，不可读则停止准备，不自动下载替换。

新建副本默认DISABLED；start预览必须列启用副本及取消后保留已启用制品的影响，预存enable子operationId，沿原enable及expectedCatalogRevision可靠成功后才准备齐全。已有直接引用的源／基线DISABLED则预览阻断并引导原enable，ARCHIVED沿原恢复约束，不静默启用或解除原run控制。Strategy 派生准备的准确协议见 [BACKTEST §3.1](../modules/BACKTEST.md#execution)：独立 BACKTEST 档案复制→保存→自动固定，每步预存稳定子 operationId；准确返回 actualStrategyRef={strategyId,versionId,versionNo,contentId,contentRevision,contentHash}。内部公开 Catalog 能力参与其原稿号／名额／回执约束，不新增人工 `/freeze` 入口，不直接制造无来源稿的 FIXED 版本。未知逐原操作核查，不换名／换键或另发本金；成功制品不随计划取消自动删除。

P3-02 明确定义内部 `StrategyCatalog.fixForBacktestStart`：operationKind=`BACKTEST_START_FIX`，参数为预存operationId/hash、准确strategyId/draftId/contentId/contentRevision/contentHash、expectedDraftRevision、原检查依据及已确认start的不可伪造内部调用上下文。只由该启动准备调用，不能从浏览器直接调用。原操作排他→档案／稿锁下先查回执，再核BACKTEST用途、活动源稿及准确检查；同事务把该已保存稿自动固定，继承创建稿时已分配的versionNo、释放活动DRAFT名额、保存Version及原回执，不再发号、不创建额外副本／pendingApplication、不改其他稿。已固定相同来源返回原准确版本；不同内容409，未知查原Strategy操作。此为原自动固定规则的P3调用细化，原copies／PUT保存的HTTP行为不变。

有限网格的 `parameterKey` 是本节公开的类型化地址，不是任意JSON路径。`GET /api/v2/backtest/candidate-parameters?strategyId=…&contentId=…` 只读返回准确源的schemaRevision/contentHash、可用key、selector、类型／单位／约束及原当前值。selector必须指原内容稳定itemId/nodeId（MA另有binding=FIRST/SECOND，权重另有childId）；未知key／不适用模式／不存在selector拒绝。以下为白名单，结构变化、增删项或模式切换使用明确保存的完整Strategy来源候选，不能由网格创造未知字段。

| parameterKey | 原内容字段／定位 | values及range合法范围 |
| --- | --- | --- |
| `S01.MA.N`、`S01.MA.TYPE`、`S01.MA.PRICE_FIELD` | S01 itemId＋FIRST/SECOND绑定的N/type/priceField | N正整数；TYPE为EMA/SMA；PRICE_FIELD为OPEN/HIGH/LOW/CLOSE；enum仅values，不对枚举给数值step |
| `SIGNAL.CLOSED_OFFSET`、`S08.THRESHOLD_PERCENT` | 原已选CLOSED_OFFSET位置的k；S08 itemId的thresholdPercent | k非负整数且仍是原位置类型；阈值十进制0～100%，网格不暗改FORMING／位置类型 |
| `WEIGHTED.WEIGHT_PERCENT`、`WEIGHTED.THRESHOLD_PERCENT` | 原WEIGHTED nodeId的childId权重w／阈值T | 活动w>0且同父组总和100%；0<T≤100%；组合逐项重检，不自动归一化权重 |
| `OPPORTUNITY.COOLDOWN_US`、`OPPORTUNITY.BARS` | 对应机会itemId的duration／bars | 冷却正整数微秒（单位准确转换到原duration）；bars≥1整数 |
| `OPPORTUNITY.PER_BAR_MAX`、`OPPORTUNITY.WINDOW_MINUTES`、`OPPORTUNITY.WINDOW_MAX` | 原每根次数max、滚动次数N/max | max≥1整数，N>0十进制分钟；原左开右闭计数算法不变 |
| `OPPORTUNITY.MIN_GAP_USDT_PER_BTC`、`OPPORTUNITY.NEAR_RADIUS_USDT_PER_BTC`、`OPPORTUNITY.NEAR_MAX` | 原U、radius、max，定位其机会itemId | U>0，radius≥0，单位USDT/BTC；max≥1整数 |
| `EXIT.T`、`EXIT.F`、`EXIT.A`、`EXIT.D`、`EXIT.GIVEBACK_PERCENT` | 原退出模式及计量类型的T/F/A/D/r | 金额为原整组USDT，收益率型为原成本基数百分比；保持源计量类型。FIXED需T≥F>0；TRAILING需0<F<A，金额D>0或比例0<r<100%，互斥模式不得混存 |

数值range包含start，按精确step递增到不超过end，start≤end；整数key要求start/end/step整数且step>0，decimal精确展开不用浮点。维度及values顺序固定，全部展开组合仍调用Strategy原合法性检查，资源不足明确等待／拒准入，不偷偷减维度或候选；完整源候选仍可表达所有已确认合法结构。本节不增加Strategy算法、参数默认或产品周期上限。

### 12.2 数据集与计划路径

表内命令全部适用12.1信封；“预览”不需operationId、没有业务写入。所有GET只查询已保存权威，不下载行情、推进回测、恢复写入或删除。

| 方法与路径 | 请求要点 | 返回／效果与限制 |
| --- | --- | --- |
| POST `/datasets` | DatasetSave＋信封 | 原操作可靠登记202/STAGING；固定内容和完整manifest可靠发布后200/201及原dataset/inputRevision。保存成功不等于本次可运行 |
| GET `/datasets`；GET `/datasets/{datasetId}` | 列表可按name/source/range/lifecycle筛选 | 有界DatasetRead；保存／删除原操作可定位；删除后目录墓碑仍200 |
| PATCH `/datasets/{datasetId}` | name/description、expectedMetaRevision、信封 | 只改目录元数据；不改输入或旧来源，冲突409 |
| GET `/datasets/{datasetId}/input-revisions/{inputRevisionId}` | 准确归属 | 固定manifest／能力／质量；错误归属拒绝，不拼另一数据集内容 |
| GET `/datasets/{datasetId}/input-revisions/{inputRevisionId}/candles` | fromUs/toUs、granularity/fields、cursor/limit | 仅固定实际值；有界读取引用保护；删除正文410 INPUT_DELETED，受损423 |
| POST `/datasets/{datasetId}/deletion-previews` | inputRevisionId、expectedRevision | 活动阻断对象、历史影响、保留证据和复现限制、preview/hash；只读 |
| POST `/datasets/{datasetId}/deletions` | 原preview/hash＋本人确认＋信封 | 锁下无活动引用才202/DELETING；完整删除可靠回执才完成，未知查原operation，不能先从页面消失 |
| POST `/plans` | PlanDraft＋信封；可带sourcePlanId/sourceRunId | 创建持久DRAFT和revision，不固定策略或发本金；合法结构但语义非法可存issues，未知schema拒绝 |
| GET `/plans`；GET `/plans/{planId}` | kind/status/来源等有界过滤 | 条件、准备／控制／执行进度、issues、原操作和准确引用 |
| PATCH `/plans/{planId}` | 完整DRAFT条件＋expectedRevision＋信封 | 仅DRAFT CAS更新；已确认固定后409 PLAN_FIXED，须新计划保来源 |
| POST `/plans/{planId}/previews` | 准确草稿revision | 只读检查及全部影响；候选／窗口分页通过下列GET带previewId/hash取得，不能只预览第一页就称完整 |
| POST `/plans/{planId}/starts` | Confirm＋信封 | 可靠登记202/PREPARING；固定全清单／输入／策略准备齐后FIXED，逐run原初始化再排队；202不是已运行或完成 |
| GET `/plans/{planId}/candidates` | cursor/limit；可携previewId/hash | 正式planRevision或准确preview的全部原项、ordinal、来源、duplicateOf、issues、actualStrategyRef；非法项仍在 |
| GET `/plans/{planId}/candidates/{planCandidateId}/attempts` | 可按windowId/stage过滤 | 原失败／取消及全部attempt、retryOf、conditionHash和runRef，不能只给赢家 |
| GET `/plans/{planId}/windows`；GET `/plans/{planId}/windows/{windowId}` | 正式planRevision或previewId/hash | 全部选择／验证／初始化半开边界、选择依据、现金／不完整原因、被选／基线runRef、尾段覆盖 |
| GET `/plans/{planId}/results` | cursor/limit、固定结果修订 | SINGLE结果引用、PARAMETER全部候选、ROLLING逐窗和明确分母汇总；部分完成不冒称整批完成 |
| POST `/plans/{planId}/cancellations` | expectedControlRevision、确认、信封 | 先封新物化／领取，再收口已运行项；202＋cancelState=PROCESSING，未核子项持续待核，不称全部取消 |
| POST `/plans/{planId}/attempts` | failedAttemptId、sameConditionsHash、expectedRevision、确认＋信封；descriptor身份由服务端从原attempt解析 | 所有角色（含现金观察）只在核清技术失败后可新attempt/run；重复返回原尝试，原失败保留。重核原candidate/window/stage，条件改变须新计划，已冻结选择不重选；endReason=DAMAGED_ABNORMAL_TERMINATION同样返回NEW_PLAN_REQUIRED，不以FAILED绕过异常终态 |

sourcePlanId/sourceRunId 的新计划用于本人明确重跑／改变条件或取消后的新试验；未知原计划不能据此绕过原责任。没有数据集正文覆盖、删除正式结果或自动晋升真实运行的 API。

### 12.3 运行、结果、证据及错误

| 方法与路径 | 返回与约束 |
| --- | --- |
| GET `/runs`；GET `/runs/{businessRunId}` | BACKTEST归属、plan/planCandidate/attempt/window、固定条件、status/knowledge/cancel各维度、原因和原操作；详情还只读提供abnormalTerminationImpact及其限制，错误scope拒绝，不因查看摘要执行停止／修复／释放 |
| GET `/runs/{businessRunId}/progress` | 已核历史位置／阶段、最后可信checkpoint、已处理／总范围、等待原因；机器耗时另列，不按墙钟猜100% |
| GET `/runs/{businessRunId}/checkpoints/{checkpointId}` | 同run的完整检查点摘要／依赖清单有界分页，沿原高水位；只读查询不核修复、不恢复推进 |
| GET `/runs/{businessRunId}/results` | 原Portfolio权益／本金／盈利／成本／精确比率／估值时点、Trading未完责任及Strategy正式证据引用；completeness、inputAvailability、reproducible/reasonCodes独立 |
| POST `/runs/{businessRunId}/cancellations` | RUN_CANCEL＋原信封，显式mode=NORMAL或ABNORMAL_TERMINATION；普通模式仍核既成效果，异常模式须下述准确影响确认及四前提。计划取消只按普通协议，不概括授权异常终止 |
| GET `/runs/{businessRunId}/evidence` | 有界原owner证据索引，沿scope提供round／decisions／intent/request/order/observation/fill/fee/delivery/application的原ID、修订及可访问链接；不是第二事实存储 |
| GET `/runs/{businessRunId}/orders`、`/fills`、`/applications` | BACKTEST scope只读投影，分别调用Trading、Trading、Portfolio公开查询，字段／身份／修订沿P2；不直JOIN私表、不重算经济 |
| GET `/runs/{businessRunId}/orders/{simOrderId}/observations`；GET `/runs/{businessRunId}/orders/{simOrderId}/observations/{observationId}` | 经Trading公开Query读取同scope原目标秒、实际可知输入／来源、处理顺序、前后状态／量、判定原因及fill/fee/delivery引用；列表有界分页。fee/delivery明细沿原order/fill详情展开，不另存第二观察 |
| GET `/operations/{operationId}`；GET `/operations` | 原数据保存／删、计划／准备／初始化／取消／重试结果及未明原因；进行中／未知持续可定位、终态至少30天可发现；绝不触发resolve写入 |
| GET `/events?planId=…` 或 `businessRunId=…` 或 `datasetId=…` | 沿共同resource-changed/protection-changed/resync-required，携准确resourceType/id/revision/statusUrl；只通知，不是成功证明 |

<a id="p302-abnormal-cancel"></a>
#### RUN_CANCEL 的受损异常模式（R2）

`mode`为必填枚举NORMAL／ABNORMAL_TERMINATION；遗漏或未知值422，不由核查失败推断异常模式。NORMAL沿原普通取消合同。ABNORMAL_TERMINATION只用于已有损坏／未核依据且不能正常核清的BACKTEST，遵循[BACKTEST §7.2](../modules/BACKTEST.md#abnormal-termination)及SIMULATION四前提；WAITING_CHECK、超时／观察到限或资源等待本身不是该结论。可信入口解析executionDomain=SIMULATED及purpose=BACKTEST，客户端不能改域、借真实或别run对象进入该路径。

| 异常请求／查询字段 | 精确绑定及语义 |
| --- | --- |
| GET详情的abnormalTerminationImpact | impactHash、target={planId,attemptId,businessRunId,purpose,capitalScopeId,strategyScopeId?}；现金观察strategyScopeId可空并有原角色依据，不免除BACKTEST及资金scope核验 |
| revisions与安全证据 | runRevision/controlRevision/executionGeneration/safetyEvidenceRevision及准确referenceRevisions集合及相关owner factRevisions；原worker／session、停止证明、封闭及原事务核查状态。没有证据时显式未知，不能补成true |
| 保留与释放摘要 | damagedObjects、confirmedObjects、unconfirmedObjects、原已处理范围、retainedResponsibilities及完整未知摘要；plannedRelease列slot归属／generation、queue资格、准确input_reference键／修订；retainedReferences列其他run／读者／未收口PLAN引用，关联原cancellationOperationIds |
| effects | 明列保留不完整结果／未核持仓订单及原资产，不补账、不清仓、不伪撤清、不删正式证据、不转移资产、不操作真实账户；旧终态不可恢复，后续独立新建。大清单有界分页但hash绑定完整内容，缺页／未完整取得不能当已完整影响 |
| POST异常payload | mode=ABNORMAL_TERMINATION、target、impactHash、expectedRevisions（上述准确修订集）、acceptIncompleteResult=true、relatedCancellationOperationIds；不是无目标修订的confirmed=true。原operationKind仍RUN_CANCEL，hashRevision及公共规范化算法不变 |

GET只读现存事实并计算摘要，不登记operation、不停止worker、不封代次或释放引用。服务端提交时以可信事实重算并比对影响／关键修订，不相信客户端提供的安全结论；mode、目标、完整确认摘要引用、必要修订及原取消关联进入原payloadHash。同operation同内容返回原结果，换模式／目标／内容409 OPERATION_KEY_CONFLICT。本人从普通取消转为新的明确异常意图时用新operation并保原关联，不是未知自动换键重试：须先按原锁序同时核相关旧取消／终结操作和迟到事务；旧正常终态不改异常，旧取消也不能迟到覆盖异常终态。

缺明确异常确认422 CONFIRMATION_REQUIRED；对象／scope／领域不匹配409 TARGET_MISMATCH（已有作用域访问拒绝规则继续适用）；摘要／关键依据变化409 IMPACT_CHANGED并返回当前只读影响，要求重新查看，不替用户刷新确认。停止／永久封闭或可靠摘要保存条件不具备423 EXECUTION_CLOSURE_UNPROVEN／TERMINATION_PERSISTENCE_UNPROVEN且不释放；持久提交结果未知503 COMMIT_UNKNOWN并带原operation。202只表示该原异常请求已可靠登记处理中，不承诺终态／资源已释放。

可靠完成200返回原terminationOperationId及结果：run/attempt.status=FAILED、endReason=DAMAGED_ABNORMAL_TERMINATION、resultCompleteness=INCOMPLETE、hasUnresolvedFacts按保留摘要实际值，原complete/partial投影为false/true；cancelState=COMPLETED、该operation.knowledgeState=KNOWN，另列准确releasedResources/retainedReferences。经济未核不把已完成终止操作永远置UNRESOLVED；响应丢失只查原operation，读回同结果不再次释放。原普通取消若未正常完成而由该异常意图结束执行资格，其回执保原mode／payload和事实、normalCancellationCompleted=false及异常operation关联，不能冒称普通取消正常成功；已知正常终态不被改写。

该入口只结束一个run，不能顺带释放仍有子项的PLAN或他run／READ引用，不删除数据集或核清旧账；异常结果不参与完整排名／成功候选／现金窗，不解除滚动技术不完整阻断。普通计划取消、旧启动确认、关页或超时均不是异常授权，无通用resolve或批量异常入口。验收沿BKT-T14.a～h，全部未执行。

正式判断正文沿原 `/api/v2/strategy-runs/{scope}/evaluations` 及其 round／subjects 查询，已给出的原 owner 路径和分页限制不变。Backtest evidence索引每项必须携scope、owner、准确原ID和revision及可用详情路径，页面可沿现有Trading／Portfolio详情取得完整原事实；不得只给不可解析hash。过滤／排序不能跨scope，查询实际完整证据有界分页，不截断后称全部。

run结果中 initialCapital/principalCash/retainedProfit/realizedPnL/unrealizedChange/equity 单位USDT，数量BTC、成本和预占分别给原owner字段及有效性；预计退出净收益独立给估计值／不可计算原因，不混已实现；未知为null＋原因，不转0。现金观察run的strategyRef/scopeId为空并标CASH_NO_ELIGIBLE，但独立capitalScope与本金回执存在，证据索引不虚构Strategy轮。rolling给planned/completedCount、coveredRanges/uncoveredTail、cash/failed/cancelled计数、sumProfitUsdt/sumIndependentInitialCapitalUsdt/segmentedReturnPercent，被选／基线分别统计及标出有效配对覆盖，不连乘复利。

| HTTP／错误 | 本节准确含义 |
| --- | --- |
| 200/201 | 已可靠取得原操作结果；对象存在或返回结果不证明整个计划全部完成 |
| 202 | 原操作已持久登记、仍准备／排队／执行／取消／删除；只在内存等待不得称已受理 |
| 409 | OPERATION_KEY_CONFLICT、REVISION_CONFLICT、IMPACT_CHANGED、DATASET_IN_USE、PLAN_FIXED、NEW_PLAN_REQUIRED、REPRODUCIBILITY_CONFLICT；不自动换键 |
| 422 | INVALID_CONDITIONS、MODEL_NOT_APPLICABLE、INPUT_GAP、INVALID_CANDIDATE；DRAFT语义问题可保存issues，执行检查不能静默修复 |
| 423 | EVIDENCE_UNPROVEN／INPUT_INTEGRITY_UNPROVEN等保护；解释受影响范围和原核查引用 |
| 429 | 读取／准入资源预算不足，附notBefore／Retry-After或明确解除条件；已可靠接受的任务用202或GET200＋WAITING_RESOURCE，不诱使重新启动 |
| 503 | COMMIT_UNKNOWN／CONTENT_WRITE_UNKNOWN或不可用；带原operation及知识状态，先查原结果；不可重建数据集／本金 |
| 404/410 | 无可读资源／预览过期／正文已删除，均不证明某原操作未执行 |

新增Backtest目录、候选、窗口、run、结果／证据页默认及上限100条，原operation列表20条；这些只是待测传输初值，不是总对象上限，原owner路径保持原分页约定。返回items/nextCursor/hasMore/snapshotId/resourceRevision/asOfUs，cursor绑定资源、scope、过滤／排序／页长、input/plan/result修订及最后稳定键。候选按ordinal＋ID、窗口按ordinal＋ID、attempt按序号＋ID；固定结果使用高水位，可变列表revision快照失效回首页，不长持DB事务。内容／manifest按有界块，无法满足预算明确RESOURCE_LIMIT，不悄截断完整内容。

SSE沿既有128条／256KiB初值及退避，重连只读校准当前态；普通显示5秒等设置不续原操作观察。原操作只读观察仍最多60秒／5次（即时首查及前次结束后5/10/15/20秒），后台／离页／离线／终态／预算到限停止，遵守Retry-After，不自动续轮。未来验证以 [BKT-T01～16](../modules/BACKTEST.md#acceptance) 的 I/D/E/A 落点覆盖准确DTO、过期预览、未知／副本准备、GET写入与下载为0、有限分页及恢复；全部NOT_EXECUTED。

---

<a id="p303-api"></a>
## 13. P3-03 Shadow 接口增补

**增补 ID：V2-API-P303｜修订：p303-r01｜状态：CONFIRMED / P3_03_HUMAN_PASS。** 编制基线 `cf124a2b3ca0273f92763251488ffb5d957c4494`。本节之前的 P1／P2／P3-02 正文、元数据及 CONFIRMED 保持；本节仅承接 [SHADOW r01](../modules/SHADOW.md)，不改变实盘或 Backtest 路径。所有设计测试 NOT_EXECUTED。

**验收接续：**Human 已接受准确提交 `cf11e7d9f980bcba1c9c33c2103d6c1c309f197e` 上的独立审核 `PASS_WITH_NOTES`，正式批准本增补 p303-r01 的 `P3_03_HUMAN_PASS`，仅限文档设计。本次仅更新验收元数据，接口技术正文与修订不变，全部工程待验保持。文档验收不表示工程 VERIFIED，P3-EXIT 尚未启动。

### 13.1 原命令、固定条件与启动

以下相对路径前缀为 `/api/v2/shadow`。`shadowRunId=businessRunId` 为同一稳定 UUID，服务端解析 `purpose=SHADOW/executionDomain=SIMULATED`、Strategy scopeId、Portfolio capitalScopeId；scope 由可信原运行确定，客户端不能选择 REAL、传真实 accountRef/credentialRef/clientOrderId／交易所身份或跨场对象。入口在访问任何私有适配器前拒绝这些字段；同源本人会话／CSRF 沿原安全合同。

新写信封为 `operationId,operationKind,hashRevision=p303-command-json-r01,payloadHash,expectedRevisions,payload`。规范化字节及 SHA-256 算法沿 §4，投影仍为 operationKind／targetRefs／payload；准确路径目标、mode、源与关键修订、preview／impact、本人确认均入 hash。原操作先查，同键同内容返回原结果，换 kind／target／mode／内容 409 OPERATION_KEY_CONFLICT，不因 expectedRevisions 已过期否认原成功。未知只能查原操作，不换新身份重试；显式新的异常意图另见 §13.3。

| DTO／字段 | 精确内容与合法性 |
| --- | --- |
| 通用类型 | ID 为 UUID／不透明字符串；revision／序号／epochMicros 为十进制整数字符串；金额、数量、价格、费率无损十进制字符串，ratio 沿原 exact-ratio-r01；不得用 JS Number 承载经济值 |
| ShadowStartConditions | strategyRef={strategyId,versionNo,versionId?,draftId?,contentId,contentRevision,contentHash,checkRevision}，FIXED／合法已保存 DRAFT 二选一；purpose 必须 SHADOW，原 managementState 生效，不静默启用；initialCapitalUsdt>0、budgetUsdt>0、targetGroupCount 正整数，交 Portfolio 原合法性检查 |
| 固定模型／输入／计划 | modelRevision/programRevision/componentRevision、buyFeePercent/sellFeePercent 必填且各0～5、precisionRevision/filterRevision与实际tick/step/feeUnit／适用过滤器；schedule={scheduleRevision,anchorAtUs,intervalUs>0}，仅 interval 默认15000000；inputPolicy含symbol=BTCUSDT、timeframe=15m、source/细粒度能力／初始化起点、已有Market需求引用及修订，不强制UTC相位 |
| 启动预览 | previewId/impactHash、完整条件hash、源自动固定影响、validationIssues[{path,code,reason,affectedObjects}]、Market能力／覆盖／样本不足、Portfolio条件、activeSlot归属与revision、资源限制及明确零费假设。preview只读，不固定稿／占槽／发本金 |
| SHADOW_START | 完整conditions、previewId/impactHash、explicitConfirmation=true；expectedRevisions列sourceDraft/strategyCatalog/content/check、slotRevision、inputPolicy及模型／条件依据修订；不存在的runRevision可null，不能省略现存依赖。后端分配原run及固定／初始化子操作ID并持久关联 |
| 运行摘要 ShadowRunRead | 原start及子operation、runRevision/controlRevision/executionGeneration、executionAdmissionState/closureRevision、slot占用、固定conditions/actualStrategyRef、runState/autoMode/buyBlocked/availability/reasons、knowledgeState、原未决对象、实际边界与状态、terminalResultRef；字段含义沿 SHADOW §2.3 |
| ShadowControl | action、previewId/impactHash、explicitConfirmation、expectedRevisions（run/control/slot/执行代次、Strategy状态及实际Trading／Portfolio事实修订）；target及准确受影响集合hash，保护性控制的写时边界见下文 |
| 原操作结果 | operationId/kind/target/payloadHash、knowledgeState、controlState/effectiveAtUs/effectiveSeq、resultRefs／原子操作、pendingObjects/reasons、releasedActiveSlot及其原revision；原操作与经济事实未知分别表达 |

`POST /start-previews` 只读已有内容，缺失当前 Market 数据时给原 Market 准备入口／demandRef，不隐式发网络请求；原有显式准备完成后重新预览。预览可短期缓存完整投影但不占资源，不长持事务；失效 409/410 重看。确认时仍锁下重算影响；同机资源不足，尚未受理可429，已可靠受理则202／GET200＋WAITING_RESOURCE，不能以新键再启动。

内部公开 `StrategyCatalog.fixForShadowStart`，kind=`SHADOW_START_FIX`，只接受可信 SHADOW_START 准备上下文、预存子operationId/hash、准确strategy/draft/content/check及expectedDraftRevision。原operation→catalog/draft锁下核合法SHADOW保存稿、原号及来源；同事务自动固定为原versionNo的Version、释放源DRAFT名额、保存原回执。已固定同来源查回原准确version，异内容冲突；不创建副本、不发新号、不启用档案、不登记pendingApplication，不开放浏览器freeze路径，也不调用BACKTEST_START_FIX。固定步骤独立于初始化，不能持catalog再回取Shadow锁；成功制品保留，原准备即使失败也不解冻。`actualStrategyRef`返回strategyId/versionId/versionNo/contentId/contentRevision/contentHash。

| 方法／路径 | kind或请求 | 可靠结果与禁止行为 |
| --- | --- | --- |
| POST `/start-previews` | ShadowStartConditions | 200只读影响／issues／当前占用；不是已通过启动 |
| POST `/runs` | SHADOW_START＋信封 | 原启动／PREPARING场次／占槽可靠登记才202；固定、初始化与激活可靠完成返回200及原run，可仍WAITING_INPUT；首次不以201暗示已运行。未知503带原operation；同键查原ID |
| GET `/current` | 无写参数 | 200＋activeRun或null、slotRevision、占用原因／原操作；null不证明未知启动未执行 |
| GET `/runs`；GET `/runs/{shadowRunId}` | 按status、时间等过滤 | 当前／历史详情、条件、控制、未核及只读异常影响；不恢复、补账或订阅行情 |
| POST `/runs/{shadowRunId}/control-previews` | action及expectedRevisions | 完整只读影响、保留订单／旧买仍可成、需要撤核对象和恢复限制，不执行控制 |
| POST `/runs/{shadowRunId}/controls` | SHADOW_CONTROL＋ShadowControl | action限下表；202可靠受理，200原已证结果；成功含义按动作，不统称全部停止 |
| POST `/runs/{shadowRunId}/termination-previews` | mode=NORMAL或ABNORMAL_TERMINATION、准确目标修订 | 普通全余量收口或异常完整影响；只读，不为生成证明停止执行者 |
| POST `/runs/{shadowRunId}/terminations` | SHADOW_TERMINATE＋显式mode、准确预览确认／信封 | 202处理中，正常终态／异常终态可靠保存后200；不借 `/backtest/runs/...` 或通用resolve |
| GET `/operations/{operationId}`；GET `/operations` | 准确原操作／近期过滤 | 只读原结果与稳定关联；进行中／未知持续可查，终态至少30天可发现，幂等身份仍按恢复需要保留 |

### 13.2 控制矩阵、人工与有界查询

| action与合法前态 | 作用及200成功含义 | 明确禁止结果 |
| --- | --- | --- |
| STOP_BUY：ACTIVE任意模式 | 本场buyBlocked本人原因可靠生效；不改自动模式 | 自动撤全部买单、宣称旧买不再成交 |
| RESUME_BUY：ACTIVE且本人停买 | 仅解除所确认本人停买原因，其他保护仍有效 | 顺带恢复暂停／停止、解除未知保护 |
| PAUSE_EVALUATION：ACTIVE/RUNNING | PAUSED，封新正式判断／自动请求及旧未接纳候选，原轮已按合同核收口 | 取消全部旧单、虚构暂停判断／峰值 |
| RESUME_EVALUATION：ACTIVE/PAUSED | 核清摘要后RUNNING，原buyBlocked保留 | 补过去轮或改版 |
| STOP_AND_SETTLE：ACTIVE/RUNNING或PAUSED | 先STOPPED；自动管理正常零成交有效订单撤核及原未知接收核查完成才COMPLETED | 撤所有人工／既有部分有效余量、释放活动资格 |
| RESUME_RUN：ACTIVE/STOPPED且停止收尾完成 | 原场当前边界恢复RUNNING，保buyBlocked与其他保护 | 重新发本金、重建已撤单、静默恢复买入 |
| SHADOW_TERMINATE NORMAL：PREPARING／ACTIVE | TERMINATING先封所有新请求，全部余量／已成事实核清且终态／资格释放可靠才COMPLETED | 人工新卖、强平、未核先释放、原终态恢复 |

同键先回原结果。已同态的新控制仅可有证返回ALREADY_EFFECTIVE；新动作违反前态409 INVALID_CONTROL_STATE。TERMINATING原操作继续查询／后台核原结果，其他原未决控制必须关联而非覆盖。保护／恢复依据不满足423，恢复类不能清除独立原因。

保护性停买／暂停／停止／普通终止的预览固定**动作语义和原场**：确认后先在原锁内重核并原子建立拦截边界，再由该边界完整枚举原责任，逐单可靠收口；确认前若相关修订已变且影响不同返回409 IMPACT_CHANGED，不沿旧列表盲撤。已受理后原单正常成交或核出原在途订单属已确认语义，保存更新后的实际结果，不要求逐单再确认，不改变控制为新意图。恢复与人工命令必须严格核最新数量／经济影响；异常终止要求完整摘要修订完全匹配。

人工卖出及原模拟订单控制由Shadow提供四个薄HTTP入口：POST `/api/v2/shadow/runs/{shadowRunId}/manual-settlements/preview`、`/manual-settlements`、`/cancellations/preview`、`/cancellations`（后三者同一run前缀）。复用Trading原公开模拟服务与DTO，携完整SHADOW scope及原share/orderRef、quantity/limitPrice、previewHash／expectedRevisions／本人确认；预览只读，正式人工接纳原链可靠后201、取消可靠受理后202。由Shadow协调先取得run及必要Strategy层，再Trading／Portfolio，消费同事务控制／代次／准入及closureRevision上下文；Trading不反向调用Shadow，不增依赖环。原Trading通用写HTTP对SHADOW返回409 USE_SHADOW_ENTRY，不可绕过；原只读查询仍可按scope访问。原Trading operationKind与p202信封保留，原回执在Trading查询，Shadow evidence给原链接，不另造第二委托／取消操作。低价提醒与必要本人确认保留，免自动盈利门槛但不免数量／费用／未核约束；尚未可靠建单的冲突自动意图沿Trading原人工优先在同资源事务结束资格，交接可证余量；已有有效单本人确认准确撤核后重新预览实际余量，建单未知先查原键；不自动重发或缩量。Trading原original-checks私有外部核查不适用于SHADOW；模拟只核原本地身份，不访问Account。

所有通用入口也核用途：Strategy application／待应用对SHADOW拒绝，Portfolio changes不能为本场改本金／预算／组或转利润，Trading通用控制不得绕过Shadow控制与终止。SEALED即拒业务推进／自动接管，仍占名额且仅许查询和准确终态发布；终态executionClosed拒一切后续业务写，查询保留。后端验证不依赖页面禁用按钮。

| GET路径（仍在`/api/v2/shadow`） | 返回原权威及完整关联 |
| --- | --- |
| `/runs/{id}/results`；`/runs/{id}/timeline` | Portfolio当前或固定终态快照／有效性、实际控制与输入时段、固定策略、模式、费用／模型假设、未卖仓与未核；不重算旧终态 |
| `/runs/{id}/evaluations`；`/runs/{id}/evaluations/{roundId}` | Strategy原round、版本、完整subject／不动作／UNKNOWN原因及原详情链接，沿原scope与完整性，不造新轮 |
| `/runs/{id}/orders`、`/fills`、`/fees`、`/applications`、`/capital`、`/positions` | 各为Trading／Portfolio公开查询投影，附scope/domain、原ID／修订／单位／known masks；费用不可用给null与原因，禁止第二余额／成交 |
| `/runs/{id}/orders/{simOrderId}/observations`；`.../observations/{observationId}` | 原目标、Market实际内容／来源、接收／核验／处理序、冻结边界、原判定／前后余量／businessAt及fill/fee/delivery引用 |
| `/runs/{id}/evidence`；`/runs/{id}/evidence/{evidenceRef}` | owner、原对象／修订、可读正文或有界分块路径及hash；完整内容仍由owner持久保留，不只返回不可解析hash |
| `/events?shadowRunId=…` | 原resource-changed/protection-changed/resync-required，scope、原revision/statusUrl；SSE只提示，丢事件后GET校准，无写副作用 |

路径中的id始终为shadowRunId，详情引用必须同场；列表／证据默认20、上限100，operation为20／20，owner原限额不变。返回items/nextCursor/hasMore/snapshotId/resourceRevision/asOfUs；cursor绑定scope、过滤、排序、页长、固定修订与最后键。轮按roundSeq＋ID、事件按boundarySeq＋ID、订单／成交按稳定原键／业务时刻；分页显示顺序不能改变经济处理序。可变快照失效重读首页，不跨页混新旧；大正文有界读取，预算不足明确RESOURCE_LIMIT而非少页冒充全部。原SSE 128条／256KiB及观察60秒／5次规则沿原章，皆为待测初值。

### 13.3 受损异常终止的准确确认

`mode`遗漏／未知422；普通mode=NORMAL要求explicitConfirmation与完整普通预览。ABNORMAL_TERMINATION只适用受损隔离Shadow，不自动从普通失败推导；详情／预览返回以下完整影响。

| 字段 | 绑定要求 |
| --- | --- |
| target | shadowRunId/businessRunId相等、purpose=SHADOW、executionDomain=SIMULATED、strategyScopeId、capitalScopeId、activeSlotKey=LOCAL_SHADOW；另列initState及initializationOperationId。PREPARING未建或身份未证的scope可null，必须给NOT_CREATED_PROVEN／IDENTITY_UNPROVEN、原已知引用及完整未知摘要；ACTIVE／可证初始化完整须双scope非空且归属一致 |
| expectedRevisions | runRevision/controlRevision/executionGeneration/slotRevision/closureRevision/safetyEvidenceRevision及准确owner factRevisions、summaryRevision；原未决控制的ID及修订完整集合 |
| impact | impactHash、damaged/confirmed/unconfirmedObjects、已处理范围／缺口、retainedAssets/retainedResponsibilities、完整未知正文、旧worker/session退出与原事务／禁止推进证据、executionAdmissionState=SEALED；plannedRelease仅本槽归属／generation／revision，不含资金等经济资源 |
| payload确认 | mode、target、impactHash、上述expectedRevisions、acceptIncompleteResult=true、relatedControlOperationIds；完整影响全部入hash。无绑定confirmed=true不足 |

后端按 [PERSISTENCE](PERSISTENCE.md#p303-terminal) 取得所有原控制键及本槽／run排他、新READ COMMITTED核旧事务与四前提。只有新的明确异常意图可分配新操作并关联未知普通终止；不能自动换键。正常终态已证则409 TERMINAL_ALREADY_KNOWN，摘要变化409 IMPACT_CHANGED；旧普通操作还可能提交则423 EXECUTION_CLOSURE_UNPROVEN。缺明确确认422 CONFIRMATION_REQUIRED，停止／封闭证据不足423，摘要可靠保存未证423 TERMINATION_PERSISTENCE_UNPROVEN，COMMIT未知503 COMMIT_UNKNOWN带原operation。202只证可靠受理，不证释放。

200可靠异常结果返回原terminationOperationId、runState=FAILED、endReason=DAMAGED_ABNORMAL_TERMINATION、executionClosed=true、resultCompleteness=INCOMPLETE、hasUnresolvedFacts按实际；该operation.controlState=COMPLETED/knowledgeState=KNOWN，releasedActiveSlot为准确原槽释放结果，retainedResponsibilities完整保留。旧普通终止若未完成，回执保原payload／mode，normalTerminationCompleted=false并关联异常operation；不假称普通成功。异常终态不可恢复，新的场次另行正常启动。重复查询与同键请求只回原结果，不第二次释放，不删旧账、不解除实盘保护。

通用200只证所返回原结果、202可靠登记、409冲突、422非法条件／确认、423保护、429资源未准入、503未知／不可用、404/410当前不可读／预览失效继续适用；404不证无效果。GET／SSE／预览不登记恢复、推进业务或执行控制。验收沿SHD-T01～20的I/D/E/A，尤其双窗口、未知原键、四控制与异常四条件，全为NOT_EXECUTED。
