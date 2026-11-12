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

P1工程阶段验证DTO、前端编码、数据库成功证据、SSE资源与类型精度；P2沿同版本API原则扩订单／资金／账户命令、身份授权、真实未知查询及SECURITY，不把本批公共错误枚举当其完整状态机。P3补Backtest唯一数据集保存、模拟任务与检查点路径，P4做全链、慢浏览器及容量验收。来源：[SYSTEM前后端边界](SYSTEM.md#principles)、[COMMON](../../workspace/planning/COMMON.md)、[HBP阶段](../HANDBOOK-PLAN.md#phase)。具体依赖组合、实际版本兼容及端到端均未验证。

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
