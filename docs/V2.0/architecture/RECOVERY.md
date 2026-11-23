# QSP V2｜P1 恢复与原结果核查规格

> **分段状态：**原P1 r02及[P2-02增补](#p202-recovery) `p202-r01`均CONFIRMED；Human接受准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`的P2-02 PASS_WITH_NOTES并批准文档PASS。文末[P2-03增补](#p203-recovery)接续`p203-r02`：本地凭据定向差异`CONFIRMED`，Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核PASS_WITH_NOTES并批准文档PASS；其余沿用已确认p203-r01。p203-r01在`accbb37e408da87c90f42c2501e1da18b41c59f5`的Human文档PASS历史保持；凭据修订原起点`12a73d717b72a5db3a94c35a4bea560fa2842d05`，本批只更新验收元数据，技术正文与修订不变，P2-EXIT尚待独立阶段审核及Human验收。

> **文档 ID：V2-RECOVERY｜修订：r02｜状态：CONFIRMED（P1-03 Human验收通过）。**
> P1-03；继承Human已验收的`b7501610d49196d283b8514e52cbd4f2e3b159ca`。本批落实Market／Strategy恢复及跨层反馈；P2真实账户／经济恢复、P3模拟检查点尚未编制，本批不替代。
> 定向返工历史：`52ad0e3804d17b56d996065931684ede8a8dd025`为REWORK_REQUIRED基线；R1／R2返工收敛人工核查入口及普通显示自动恢复，当前验收见下行。
> **审核状态接续：**Human已接受准确提交`890a46f1864ede66ac8af64c0566e0740c16c039`上P1-03独立复审`PASS_WITH_NOTES`，批准记录Human PASS。本次P1-EXIT仅更新审核元数据，技术修订及正文保持；工程事项未实测，不代表整个P1已获Human EXIT PASS。

<a id="overview"></a>
## 1. 概览：恢复依据来自哪里

程序可连接不等于业务可信。恢复先识别原身份及可靠事实，核清未知，再按当前合法输入接续；缓存、日志和页面不能作为成功或解除保护的证据。

| 对象 | 核查责任 | 可以恢复／不能推断 |
| --- | --- | --- |
| Market来源控制 | Market，按sourceKey及限制证据 | 已存等待／暂停延续；普通GET不留永久未决，不宣称找回未落盘响应 |
| 策略管理命令 | Strategy，按原operationId | 原稿／原号／原内容修订／原应用结果；查无或超时不等于失败 |
| 正式评估 | Strategy，按scope＋原调度键／roundId | 排他核原轮及完整证据；不换轮、重复状态效果或重发旧候选 |
| 真实订单／资金／核对 | Trading／Portfolio／Account，P2 | 已可能发送的原意图仍由原模块负责，Strategy失效旧候选不解除其责任 |
| 历史／实时模拟 | Backtest／Shadow，P3 | 复用P1语义且隔离状态，不借真实凭据，不先发明检查点协议 |

导航：[故障分类](#boundaries) → [Market](#market) → [原操作](#operations) → [正式轮](#rounds) → [状态接续](#continuity) → [故障矩阵](#matrix) → [验证与交接](#verification)。锁、表和事务唯一映射见[PERSISTENCE](PERSISTENCE.md#transactions)，外部返回见[API](API.md#states)。

```mermaid
flowchart TD
    U["后端合格故障／恢复上下文"] --> G["限制依赖未知结果的新动作"]
    G --> L{"原锁及数据库可用？"}
    L -->|否| W["继续待核，保留原身份"]
    L -->|是| Q["新视图读取原记录"]
    Q --> C["完整已提交：返回原结果"]
    Q --> N["未生效可证且封住迟到：按原键可靠终结"]
    Q --> W
    Q --> X["记录缺损：受影响范围保护"]
```

图示只适用于下文所属模块允许的内部恢复；普通查询不进入写入流程。仍处理中／证据不足继续待核，原锁后查无仍须证明未生效并封住迟到原请求才可宣称未执行；图中的“终结”不是重做原业务。恢复不赋予实盘运行／发送许可。

<a id="boundaries"></a>
## 2. 区分退出、断线与数据受损

| 情况 | Market／Strategy立即行为 | 接续前提及界面 |
| --- | --- | --- |
| 关闭浏览器／离页 | 释放页面订阅及无使用依赖的查看需求；后台运行继续 | 重新进入只读查询当前状态，不自动启动、应用或补交易 |
| 本人停止／暂停 | 所属运行入口停新增自动动作；Strategy核当前轮并保留必要状态，Market保留明确暂停 | 普通重连不能解除；操作的当前真实状态可查询 |
| 后端正常退出 | 停新登记、收口/核查当前事务，保存必要控制；不能只靠退出钩子保存长期事实 | 保留各运行原模式，程序退出不冒充本人取消；未核完仍按未知 |
| 异常退出／断电 | 内存缓存和计算结果可能丢失 | 先加载持久控制／原操作／活动轮，禁止根据日志最后一行猜提交 |
| 普通网络中断 | Market按当前需求受控重试；页面显示断线；Strategy只用合法输入 | 历史有限尝试与持续实时连接分别处理；不扩大输入范围 |
| 数据库断连／锁超时 | 停依赖可靠保存的新动作，保留原身份；尽力接收不冒充已存 | 数据库恢复后核原事务，不能直接重新提交高风险写入 |
| 备份回滚／记录受损 | INTEGRITY_UNPROVEN，相关业务保护 | 从正式来源核缺损；真实灾后只读，不发不撤；P2定义完整恢复 |

每个模块只发布自己的能力／受限原因，不新增全局“READY即可交易”平台。Strategy可按scope／份额保护；公共输入或共同前态缺证时保护实际依赖范围，不让OR绕过。

<a id="market"></a>
## 3. Market恢复协议

### 3.1 启动及普通获取

1. 确认旧后端进程已结束及本机单实例互斥成立；打开数据库读取当前source控制。读取失败或schema不兼容停止相关出站，返回SOURCE_CONTROL_UNAVAILABLE。
2. 不重建普通GET、页游标、缓存引用或下载任务历史。当前RUN由所属运行入口重报合法范围；USER_HISTORY由用户明确新尝试提交原选择或新的合法范围，无需运行身份。旧requestId丢失返回不可查事实，不据此宣称旧网络请求从未发生。
3. 恢复已存暂停和所有确证限制。冷启动各适用限流窗口可用额度置零，分别等一个完整适用窗口；预算、并发、退避及持久控制全部允许才访问。预算窗和限额来自实际适配规则，不在本文改为固定60秒或新禁令。
4. 按当前合法需求重取，返回真实覆盖／缺段；不复原精确下载进度，也不要求完成旧下载。普通未知网络请求保守计入预算、不退款；各页最多3次等既有预算沿[MARKET §4](../modules/MARKET.md#control)，耗尽终结本次工作，等待明确新尝试。

普通GET无响应只证明传输未知；不得进入已证实来源限制的WAIT_UNCERTAIN。明确新尝试仍不能跳来源等待／暂停，不后台换ID无限续试。RUN复用用户查询缓存仍按自身起点／knownThrough核验，不补额外预热。

### 3.2 来源控制与证据缺失窗口

| 所见证据 | 能保证 | 必须采取／不能声称 |
| --- | --- | --- |
| 已可靠保存429／418及期限 | 原控制跨重启可恢复 | 到期／解除证据满足前禁止访问；成功响应或新requestId不清限制 |
| 确证限制但期限无法解释 | 存在未解除来源限制 | WAIT_UNCERTAIN，仅凭可信解除证据或协议允许的有界核查接续，不自定冷却强解 |
| 收到限制，保存失败，进程仍活 | 原响应及内存门禁仍在 | 关闭新增访问；按sourceKey锁核提交／补存，数据库不可读持续保护 |
| 控制COMMIT回执丢失 | 可能已保存 | 同sourceKey锁后新SELECT核所有活动限制；不整行覆盖并发等待，不因查到旧正常头便放行 |
| 限制仅到内存，未持久就断电 | 可能丢失该响应及期限 | 不能恢复或证明丢失的Retry-After到期；只按可靠剩余控制＋冷启动预算保守取数，遇新限制立即关闭／保存 |
| 普通GET超时／断电，无可恢复限制证据 | 原响应未知，可能已计数 | 不造永久未决；当前预算与有限尝试允许后重取，不保证来源绝无未获知限制 |

最后两种情况不能由恢复程序凭空区分出丢失响应内容。这是外部接收—本地持久之间的真实保证边界，**不是一个已实现的跨系统原子事务**。实现必须测试该窗口并如实标注证据不足；不能恢复逐GET永久unsettled或默认长禁令来掩盖，也不能把冷启动等待到期写成“交易所已解除封禁”。

同source多个限制以约束交集生效，有限notBefore取最晚仍适用期限；确证无期限限制独立保留。限制修订取source持久单调值，最小解除水位防止旧解除清除同键新限制；迟到证据只有证明属于已解除范围才忽略。控制合并／解除／暂停以[PERSISTENCE来源锁](PERSISTENCE.md#market)为准，解除一个限制不清其他项。时间无法可靠比较时继续受限，不能通过系统时钟跳跃提前重试。

### 3.3 WS资源与主动控制

普通断线：旧transport及本机连接／重连任务确认终止、旧回调代次失效，且原持续需求仍有效，按已定退避自动重连。主动暂停：可靠保留，须明确恢复；网络成功不能解除。关闭未明：一次有界close／必要abort及资源核查，沿既定总计12秒工程初值；确认旧任务／socket结束才可接续，超时本身不作证明。

不能证实资源结束则FAULTED／WS_RESOURCE_UNRESOLVED，停止该流新建，说明未释放对象。旧进程终止后再按单实例及来源预算恢复；不拿新连接成功或另一连接的订阅列表证明旧连接关闭，不承诺远端立即回收。本批不创建持久WS会话账本。

<a id="operations"></a>
## 4. Strategy原操作结果核查

### 4.1 只读查询与Strategy内部恢复分开

`GET /api/v2/strategy-operations/{operationId}`及近期操作查询只读。网络失败、404／空列表、页面刷新、观察到限均不能证明原业务未执行，也不触发恢复写入。页面沿原60秒／5次观察，结束只表示停止查询；没有独立人工核实按钮或REST终结入口。此边界继承[现行Strategy保存异常规则](../history/workspace/planning/qsp-strategy.md#23-保存异常与版本历史)及[STR-002/r10撤回记录](../history/workspace/modules/strategy.md#讨论卡-str-002--r10已登记未知操作的人工核实已撤回未采用历史候选)，不恢复其历史候选功能。

**允许的内部触发及范围：**所属Strategy原写处理捕获COMMIT结果未知／异常退出，且已停止本次业务推进时，可把可信原执行上下文交给模块内部核查；数据库由不可用转为已核可访问或原事务终结证据到达，只唤醒此前这类待核原操作。程序重启仅按已有持久operation／application引用有界接续；不能扫描浏览器未知ID，不能以“重启过”证明未登记请求已失败。仍正常执行／排队的有效原请求不因HTTP超时进入无效果终结分支。

内部上下文须来自原后端处理或完整持久引用，含operationId、kind、targetRefs、原payloadHash/hashRevision和准确修订。原处理已退出、尚未证明数据库提交结果，与“业务已失败”分开；如果上下文仅存内存而重启丢失，未登记请求可能仍无法定位，继续如实UNRESOLVED，不猜造摘要／结果或新身份。

核查流程（沿既有PERSISTENCE表、锁序及T-R，不新增任务表／恢复平台）：

1. 确认上述内部触发成立，并先取得与原执行相同的operation事务级排他锁；原事务仍持锁就等待其终结，超时保留UNRESOLVED，不取消／越过原事务。
2. 锁后发新的READ COMMITTED SELECT。完整原回执存在则核身份及结果关联，返回原结果；WAITING_APPLICATION沿原申请处理，不改成无效果，不另登记应用。记录有部分／矛盾、数据库发生回退或完整性不可证时保护原范围，不能以查无或相似当前内容推断无效果。
3. 只有可信原上下文证明原业务处理已结束／停止继续执行，且在原锁下对完整权威库的新视图确认没有原回执或原业务效果，才可依据“业务变更与回执同事务”的既有不变量，以原operationId、kind和摘要写CANCELLED_NO_EFFECT。该标记与终结证明共同可靠提交；所有原执行／重放路径在写业务前均取同锁并检查原键，封住在途旧回调／迟到旧提交，不能再保存、创建或发号。缺少任何一项证明则继续UNRESOLVED，不能因请求尚未取得锁就抢先取消它。
4. 终结COMMIT未知继续按同一原身份核查，不宣称无效果。只有可靠终态可证，查询才能返回“原提交未产生效果，已终结”；它不重做原命令，不回滚已提交事实。用户之后确需业务操作时仍按原流程和当前前置条件明确发起，不自动换键补做。

**有限执行边界：**同operationId最多一个内部核查在途；同一已知故障的一轮最多3次、总计60秒，每次事务最多10秒且锁等待最多2秒，后续至少间隔5／15秒，预算到限不新开事务。均为未实测工程初值，不把到限变成终态。核查只读取原结果或写上述有证终结，不重跑业务；预算耗尽保留待核，待新增的原事务完成证据／数据库实际恢复转换再启动有限一轮，不由GET、前端探测、心跳或普通定时循环反复重启。长于预算的原事务可继续合法提交，后续查询返回原结果。此后端预算与前端60秒／5次观察各自独立。

幂等身份及回执留存继续见[PERSISTENCE](PERSISTENCE.md#lifecycle)。后台安全核查不要求本人逐项确认，不扩大到真实订单／账户或通用修复平台。

### 4.2 管理与应用恢复

| 操作 | 原结果可证时 | 未知／冲突／缺损时 |
| --- | --- | --- |
| 创建／复制 | 返回原strategyId、versionNo、contentId；复制来源固定事实与新稿同时可查 | 不换名重建；不恢复已放弃稿，缺一半视完整性问题，不自动补另一半 |
| 同稿保存 | 返回同业务号、准确保存修订及检查结果 | 不以旧回执覆盖后来未保存表单；修订冲突保留输入，用户查看差异后选择 |
| 固定／放弃 | 固定沿原业务号，放弃只读且释放名额 | 未核前不假定活动名额空闲，不重复创建另一草稿 |
| 应用登记 | PENDING显示准确版本、确认依据及原operation | 不推断已生效；影响事实改变须重新预览，不能自动替换确认摘要 |
| 应用生效 | 同事务的currentVersion、兼容state变化及APPLIED完整才显示已生效 | 无未核活动轮才切换；数据受损保护scope，不半应用或猜恢复旧状态 |
| 取消待应用／回退 | 返回原取消／新应用结果 | 已APPLIED不能因迟到取消倒回；回退仍是当前事实下新的预览确认，不回滚成交 |

客户端未知是知识状态；不能把已保存但检查不通过写成保存失败，不能把PENDING写成FAILED。本人关闭有界观察只停止页面查询，不取消后台真实操作。

<a id="rounds"></a>
## 5. 正式轮恢复与迟到封闭

算法唯一见[STRATEGY §7](../modules/STRATEGY.md#persistence)，本节只定义持久判据对应的恢复动作。调度键固定为`(scope,scheduleRevision,scheduledAt)`；有roundId沿原roundId，不使用新进程ID或当前时间替换原身份。

| 排他核查结果 | 原子恢复／允许结果 | 不允许 |
| --- | --- | --- |
| 数据库／原scope锁不可用 | 保留UNRESOLVED、禁止依赖该轮的新轮和候选交付 | 普通SELECT查无便当回滚，换scope解锁 |
| A未登记且锁后查无attempt | 同事务写CANCELLED_NO_ROUND并推进controlGeneration，封住迟到A | 用新scheduledAt重发旧判断；未持久封闭便报未执行 |
| PREPARED、B尚未完成或进程已中断 | 实时恢复在scope锁内ABORT原轮、写中断原因及每个expected subject的SKIP/INTERRUPTED、清活动轮、推进控制代次 | 伪造CALCULATION结果、清可信H、补过去交易 |
| C已证回滚、同进程冻结结果仍在 | 仅原前提仍有效时最多一次受控原C提交；否则明确ABORTED | 未证回滚即重试、改变原输入／轮ID或循环 |
| 完整COMMITTED | 核原全部subjects、INPUT/CALCULATION、stateChange及digest，返回原IDs／结果 | 再推进状态／重算；用当前state_head已前进否定完整历史轮 |
| 已ABORTED／CANCELLED_NO_ROUND | 返回原终态；旧A/C因原键及代次拒绝 | 翻回PREPARED或使用旧候选 |
| COMMITTED但依据／subject／变化缺损 | INTEGRITY_UNPROVEN，保护实际影响scope／对象，记录缺项 | 补一行凑成功、用新行情或默认零重建依据 |

恢复读必须在原锁取得之后用新READ COMMITTED语句，原事务仍持锁就等其终结，超时继续未知。故障后未登记的缺失观察如实标注，不捏造每一个漏掉轮次的正式结果。ABORTED的中断决策有原因但不冒充计算曾完成。

D对历史轮核不可变stateChange，不要求当前头仍等于旧after状态；但候选**当前资格**另核同版本、代次、事实前提和调度边界。实时重启在开放候选查询资格前可靠推进恢复控制代次并核旧活动轮；旧未接收候选失效，当前恢复许可具备后新轮判断。已由Trading接收或可能发送的意图留给Trading核原责任，不通过Strategy“重新发候选”解决。

Backtest只有可信历史位置／检查点才可由其协调在原round继续，不能套实时ABORT后用墙钟新算；P3未完成检查点协议前，不宣称该分支实现就绪。Shadow实时观察不补停机判断／成交，保持本场固定版本。

<a id="continuity"></a>
## 6. 可信状态接续与运行保护

- 恢复先核scope、版本／语义修订、必要计数来源、激活、H、份额basis及trackingEpoch；可重建指标缓存与这些正式状态分离。缺失不是零次数或未激活。
- 可信H保留，标观察中断；恢复后的当前合法P可提高H或满足当前退出，不填停机高点／整根high。局部basis缺证限制该份额，不无故阻断独立可信份额。
- 应用变化只接续已批准的兼容状态，固定／浮动转换沿[Strategy接续表](../modules/STRATEGY.md#continuity)；名称、说明和未应用草稿不改变运行状态。应用／恢复引起的stateChange引用原application／内部恢复operation，不伪造正式轮。
- 实盘仍需Account核对、Trading执行保护与本人必要恢复确认；P1健康接口和策略恢复成功都不能授予实盘发撤单权。灾后真实只读不发不撤，完整经济核清由P2设计。
- 模拟状态和命令带独立purpose/businessRunId，不解析真实凭据；Backtest／Shadow恢复不初始化第二次虚拟资金、不继承其他运行状态。具体初值与检查点留P3，P1没有第二模拟引擎。

<a id="matrix"></a>
## 7. 可执行故障矩阵

为保持可读性，同一编号的两表分别列事实及动作、界面及测试；合起来覆盖故障位置、已存／未知、允许／禁止、核查依据、用户状态和验证落点。

| 编号／故障位置 | 已可靠保存 | 尚未证明 | 允许操作／必须阻止 |
| --- | --- | --- | --- |
| RC-01 GET超时后断电 | 可能仅旧来源控制 | 原GET响应／是否计数 | 可靠控制＋冷启动预算后当前范围重取；禁止永久GET未决及后台无限新ID |
| RC-02 429／418后重启 | 已存限制及证据 | 未到期或无解除证明 | 查询／等待；禁止提前取数、成功响应清其他限制 |
| RC-03 控制写失败／ACK丢失 | 原记录，可能已合并新限制 | 新控制是否COMMIT | 本进程门禁关闭，source锁核查补存；禁止旧正常行放行 |
| RC-04 限制响应未落盘便断电 | 仅之前可靠记录 | 丢失响应及期限 | 冷启动保守保护并如实缺证；禁止宣称原Retry-After已恢复 |
| RC-05 WS关闭未明 | 暂停／来源控制可存 | 本机旧任务／socket终止 | 一次有界close/abort核查；未证前禁止第二连接 |
| RC-06 创建／保存回执丢失 | 可能已有业务＋operation | 提交是否成功 | 原GET只读；合格内部故障触发Strategy核查；禁止页面触发终结、换键重建或重复发号 |
| RC-07 预览后事实变／应用未知 | 原preview依据、可能PENDING/APPLIED | 新事实是否仍匹配／是否切换 | 查原应用／重看影响；禁止自动确认及半状态切版 |
| RC-08 A登记未知／迟到 | 可能已有attempt／INPUT | 原A是否登记 | scope锁核原键、必要取消终结；禁止新调度键重试旧轮 |
| RC-09 C半组错误／提交ACK丢失 | INPUT；可能全组COMMITTED | C是否提交及完整性 | 原锁新视图核；已证回滚才受控一次重试；禁止部分状态和未存候选 |
| RC-10 正式记录损坏 | 可读的部分事实 | subject／证据／状态完整性 | 只读核查缺项、保护影响范围；禁止默认零和新算补证 |
| RC-11 SSE／浏览器断线 | 后端原事实不变 | 页面当前性 | 按有界低频探测自动重取、分列页面未核／后端失效；禁止通知代替提交、触发业务写或续原操作观察 |
| RC-12 恢复后旧候选／跨scope | 原轮及原候选 | 当前资格／正确用途 | 查历史及所属原意图；禁止旧未接收候选执行、状态串用 |

| 编号 | 查询／恢复依据 | 用户可见状态 | 固定故障注入及预期 |
| --- | --- | --- | --- |
| RC-01 | 当前需求、来源预算，不查永久GET账本 | PARTIAL/FAILED或BUDGET_WAIT | 仅60秒测试窗口、12:00:30重启，12:01:30前不发，之后可明确重取；3次耗尽终结 |
| RC-02 | sourceKey、各限制期限／解除证据 | SOURCE_WAIT／WAIT_UNCERTAIN | 12:00保存120秒等待、12:00:30重启，12:02前禁止；并发成功不清，180秒等待不能被60秒覆盖 |
| RC-03/04 | source锁后的新视图及仍在内存原响应 | SOURCE_CONTROL_UNAVAILABLE／证据不足说明 | 写前、写中、COMMIT后、接收未写断电分别注入；严格区分可恢复与丢失证据 |
| RC-05 | 旧任务／socket及回调代次终止证据 | FAULTED／WS_RESOURCE_UNRESOLVED | close无ACK，12秒到时仍有旧任务则不新开；主动暂停与普通断线分支不同 |
| RC-06 | operationId＋原kind/摘要，原锁和终结回执 | 提交未知／原成功／CANCELLED_NO_EFFECT | 原写先提交返回原v1；内部有证终结先完成则迟到原写不建稿；v1多保存不变业务号 |
| RC-07 | 原application和previewHash、scope／事实修订 | 待应用／已生效／IMPACT_CHANGED | C与应用并发及生效中故障，当前版本＋兼容状态全旧或全新，不自动再确认 |
| RC-08/09 | 原attempt/round、scope锁、全部subjects及digest | UNRESOLVED／原终态 | 两EXIT＋BUY；逐写点故障、锁未释放、迟到A/C，最多原轮与一次状态效果 |
| RC-10/12 | 原INPUT/CALCULATION/stateChange、控制代次及用途 | INTEGRITY_UNPROVEN／STALE／PROTECTED | 缺一decision或basis拒绝交付；后续头已前进仍可查旧完整轮；两scope同shareId不串用 |
| RC-11 | 原REST查询及服务端revision/asOf | 离线／当前未核／恢复展示 | 持续可见页3次GET失败后低频探测，REST恢复无需手动；SSE恢复但GET失败仍未核；不改变正式轮数／续操作观察，重要异常不等5秒 |

P103-R1固定回归（均为设计验收，不运行代码）：

| 编号 | 故障及依据 | 必须结果 |
| --- | --- | --- |
| P103-R1-01 | 原创建已COMMIT且ACK丢失；GET与内部核查读取同operation | 返回原strategyId／v1／contentId，效果及发号一次 |
| P103-R1-02 | 原事务持锁超过内部2秒等待，稍后合法COMMIT | 等待失败仍UNRESOLVED，无CANCELLED_NO_EFFECT；之后只读查询原成功 |
| P103-R1-03 | 后端原处理异常结束，可信原身份仍在，完整库锁后确认原原子事务未生效 | 同原键可靠终结后，注入迟到旧提交被拒绝，无第二草稿／保存修订／发号 |
| P103-R1-04 | 数据库不可用／上下文丢失／库完整性不可证三个分支 | 保留UNRESOLVED；不终结、不猜造结果、不换身份重发 |
| P103-R1-05 | 对查无且仍排队的有效原请求反复GET／近期查询，浏览器超时与刷新，观察到60秒5次 | 查询无业务写、无恢复任务副作用，不取消原请求；原请求后续仍可合法执行；到限只停止观察 |
| P103-R1-06 | 打开未知结果页面，后台完成有证核查 | 没有独立人工核实按钮／REST，不增加逐项审批；普通结果查询可读到后端原结果 |

前端普通状态读取恢复由[FRONTEND §3.2](FRONTEND.md#cadence)统一管理：SSE连接事件只提示可探测，REST可独立探测恢复；下一允许时刻、退避及滑窗限额跨重连保留。新快照只恢复页面读取资格，后端返回STALE_PRICE／DISCONNECTED／来源等待仍如实展示。普通状态探测不查询原operation或启动内部业务恢复；前端快照未核不推断后台行情流已断。固定时间夹具见FRONTEND新增P103-R2用例。

<a id="verification"></a>
## 8. 覆盖、验证及未完成边界

R1由RC-06及[PERSISTENCE DB-01/02](PERSISTENCE.md#verification)覆盖名称、版本和原操作；R2由[API验收](API.md#verification)覆盖无运行历史请求与另存未知，恢复不把queryId变成运行／数据集身份；R3由RC-01～05覆盖普通获取与已确认控制。RD-05对应RC-08/09/10；RD-01～04用原批准数值经正式存取核原结果，恢复不重算历史；RD-13输入／IRR-001核原微秒、可知截止及零成交证据，不恢复模拟撮合职责。

L15对应RC-11及缓存／日志清理；L16的固定／浮动、份额basis、只读比较、Shadow固定版本和用途隔离分别沿RC-07/10/12及模块原用例，不裁剪原覆盖。未来Testcontainers真实PostgreSQL验证锁等待、回滚、提交ACK丢失、旧请求迟到、迁移不兼容及损坏负例；浏览器测试验证P103-R1只读查询／无人工核查入口及P103-R2低频自动恢复、两类过时、原操作观察不续轮、离页和重要状态即时显示。全部尚未执行。

本批不验证Java／Spring／数据库兼容、不操作真实账户。P1工程阶段验证表／锁／SSE和Market预算适配；P2补真实订单／经济／账户灾后恢复及凭据、执行权和跨模块锁序；P3补Backtest可信检查点和Shadow运行接续；P4补一致备份、恢复演练、资源与整链。来源为[SYSTEM故障边界](SYSTEM.md#failure)、[COMMON](../history/workspace/planning/COMMON.md)、[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)及P1-02已确认合同；无额外治理平台或已确认产品规则变更。

---

<a id="p202-recovery"></a>
## 9. P2-02原请求与经济应用恢复

**增补ID：V2-RECOVERY-P202｜修订p202-r01｜CONFIRMED。** 基线`061b81ba8eefc6eb1e26b244546f79495a3e4424`；以上P1正文保持CONFIRMED。主协议为[Trading N1](../modules/TRADING.md#dispatch)、[Portfolio N2](../modules/PORTFOLIO.md#application)及[统一锁序](PERSISTENCE.md#p202-locks)。本节给Trading／Portfolio故障落点，不提前编制Account／Security全链恢复。

审核接续：上述P2-02增补按准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`接续Human文档PASS；修订及下列技术正文保持，原后续安排保留当时范围。P2-03新增仅见文末独立分段。

### 9.1 谁恢复、怎样查证

Trading所属启动／正常周期工作扫描原未结request/cancel、事实待交及回执缺口；Portfolio按原application与原经济前序完成唯一应用／差额。账户读取统一请求Account有界工作，认证／身份／来源等待不被新任务键绕过。没有通用恢复平台、第二账本或让普通GET执行修复的入口。明确本人“核查原请求”只请求有界外部读取，后续可靠结果仍经原事实归并及经济应用推进；它不终结未知、不赋予新的发撤单许可。

内部核查按原操作／candidate／request／application等准确身份取**与原写相同的排他锁集合**，成功取得锁后再发新READ COMMITTED SELECT。原连接可能还活、锁不可得、旧快照查无、数据库不可读均维持未知。P1的内部CANCELLED_NO_EFFECT不能用来证明交易所未受理；本地未交接终结须证明原permit不可再用、所有潜在迟到路径已封闭，并可靠保存终结／资源结果。外部责任未知只查，允许长期待核，不能设“查N次即失败”。

原claim不可转移、续租或重领。持OS文件锁的JVM暂停时第二进程不能取得真实出口；中断线程或取消Future不证明不会继续发送。H前原调用最终判据失败可证明未交接，H之后即使网络尚未写出也属可能已发送；后来的停止必须显示仍可能外发／成交。异常接管先证明旧JVM已终止，重新启动只查询旧claim，不能恢复旧发送资格。

### 9.2 故障矩阵

下表每行的“注入”均为未来测试，未执行。DB指真实PostgreSQL／Testcontainers；TX指可计数受控传输及双JVM进程夹具；UI指API／组件／后续浏览器。mock/H2不能替代DB排他、约束及提交未知证据。

| 故障与可靠已存 | 尚未证明／原身份查询 | 允许与禁止 | 用户状态／未来注入及预期 |
| --- | --- | --- | --- |
| 接收／预占中途失败：仅已提交前序 | intent/request/reservation是否整组成立；查原candidate或manualOperation | 原锁后新视图核整组；已证回滚可结束本尝试，不自动下原意图；禁止半预占外发 | 未接收可证或结果未明；DB逐写点失败应全回滚，无可用半关系 |
| T-ACCEPT提交ACK丢失：可能原链已全存 | 普通查无不证明回滚；原接收键和operation | 同原锁核原关联，不换ID，不提前释放；核得成功可恢复查询责任，不能把未知路径自动转成重送任务 | 接收结果未明；DB留原事务持锁／ACK丢失，唯一原映射与预占 |
| T-CLAIM COMMIT未知：原claim可能已存 | 发送占位与真实H不同；查原request/claim | 原调用不构造permit；查到claim也不重建，保留责任核查；无证不释放 | 待核，未声称未发；DB断连接／延迟提交，恢复外发0 |
| 唯一sender失效：原claim/session | 进程是否终止、旧线程能否迟到；原request | OS锁仍在则不接替写；终止旧JVM可接替查询，不重领原claim | 出口受限及原责任；TX暂停旧进程／第二启动，最多一活动出口 |
| H前旧worker暂停：原claim可存 | 最终当前性尚未决定；原request/control revisions | 恢复重核，过期拒发；持门控制只能待处理，不能超时强解锁 | 控制尚未生效；TX闸点停至截止后，外发0，原尝试终结有证 |
| H后／网络write前崩溃：原claim | 无持久H证据不证未H；查原client/order | 只查，保留可能发送及预占，不因“未记录write”断言零请求 | 可能已发；TX此点断电或暂停后恢复，旧原调用最多1，新调用0 |
| 交易所受理响应丢失／回执未存 | 可能已有O1/F1；原clientOrderId/orderId | 原查询／流／Account补查统一归并，5XX/TIMEOUT非拒绝；不得生成新client ID | 可能受理／随后原单受理可证；TX丢响应和DB回执前崩溃，订单唯一 |
| 单次not-found／空活动单／查询耗尽 | 未证明未受理或完整历史；原请求及准确来源范围 | 合并有界后续查询、遵守退避；禁止释放或自动重发 | 仍未知、缺证和下次允许条件；TX先查无后O1，责任始终存在 |
| 明确拒绝／原调用可证未H | 拒绝是否确属未受理、迟到路径是否封闭 | 保存原完整错误／终结证据，再释放确定未用部分；不自动重发 | 原尝试结束；TX真实语义拒绝与普通5XX分支，后者不走释放 |
| 部分成交、终态而明细／fee不全 | 原order/F1已存，尚缺fills/fee/归属 | 可靠分量先应用，余量责任及final分类待核；不能均价造fill或用终态关组 | 已成交＋活动／已结束余量＋fee待核并列；RD-06 DB各保存点故障，净0.001998/成本200最终一次 |
| 取消失败／未知：原cancel及授权 | 原order当前状态、撤中fill、ONLY_NEW条件 | 只查原结果、接受成交；条件失败不降级无条件取消、不发替代单 | 原余量有效／未知；RD-09及RD-12 TX NEW变部分，0.008旧预览发0，余量0.006 |
| Account已存观察、Trading已归并但接纳ACK丢失 | 原observation receipt是否已存 | 查原observationRef复用归并结果；未交部分有界重交，不另造fill | 事实已知与交接未明分列；DB丢ACK，F1只一份。已STORED但尚未进入Trading的崩溃分支按原待交引用恢复，无需重读页；Account完整发现／分页算法归P2-03 |
| Trading事实／delivery已存，Portfolio未应用 | 原application及sourceRevision | 扫未完成delivery重交同键；缺前序待核，不按到达批次分资金 | 已成交／待经济应用；DB源事实提交后崩溃，启动能找回全部待交 |
| Portfolio已应用、Trading回执丢失 | 原application/appliedRevision/resultHash | 查询原根或幂等重交，补T-ACK；不再加现金/fee/count | 经济已完成或回执待核；DB COMMIT丢ACK，重复delta0，待交最终可核 |
| 同fill重复／逆序／同键异内容 | 复合键、来源修订和可靠经济前序 | 同内容复用，冲突保存双方，缺序只阻依赖分量；不用到达序或随机ID选成本 | 部分已知／冲突待核；RD-08跨页/流/REST同F1，裸tradeId跨账户不碰撞 |
| fee迟到／原净回款／成本更正 | 原root的已应用目标、前序和新证据 | 只应用新旧目标差；原成本链闭包同事务，锁后核全部revision；不换root／虚构入金 | RD-11差额明示；DB闭包各点失败全回滚，A/B/C及分数夹具结果严格等于Portfolio固定值 |
| 更正影响已占本金／已退出盈利 | 真实已存差额，尚缺可用覆盖／分类 | 照记真实事实，限制依赖承诺；原有效单依准确授权处理，不借钱／补钱／挪利润或自动撤全部 | 可用受限和具体差额；DB预占后fee更正，原asset真实、无虚假可用量 |
| 已CLOSED原cycle迟到事实、group已复用 | 旧归属及关闭证据有效性 | 原事实回旧cycle，不挂新cycle，不删除新责任；标旧closureValidity待核并阻相关新增，照常归并真实事实 | 原关闭依据矛盾；DB旧cycle关闭→新cycle占组→旧F迟到，两个来源均保留，无第二活动cycle伪造 |
| 资金调整／锁定／切版与H并发 | 原operation/control及资源revision | 同门／锁排序；控制先则旧资格失败，H先则保原外部责任；提交未知owner不回旧绿灯 | 处理中或已生效且旧责任未清；DB/TX本金1000买1000与减500不能同时成功 |
| 正常停止／短断连／全程序重启 | 原授权、请求、份额、锁、count、U/H及原因 | 事实继续；零成交自动单条件撤核、部分默认保留；短断连按原授权接续，全重启须核摘要与本人恢复 | RD-12原状态不重置，TX重启旧claim发0，新候选仅恢复后合法形成 |
| 旧备份／缺初始授权／账户来源 | 可读本地部分证据，完整性未证 | 灾后发单0撤单0；可证事实／应用可接纳；不能余额猜本金、清H或认领外部资产 | 灾后只读、缺口可见；RD-12 DB还原旧备份，不宣称完整恢复或已验证Account/Security |

### 9.3 运行恢复与权限相分离

正常停止不是停事实接纳；费用更正、已结束order的迟到fill、外部真实活动仍归原身份。恢复扫描有界分页、稳定高水位及原责任索引，不用一条大事务／通用队列包全部历史；交易所读取由Account拥有预算／合并工作。遇认证或身份错误停止相应网络尝试并显示处理条件，数据库可得的可靠经济事实仍按自身依赖处理。

原程序重启先恢复数据库及引用、原claim／cancel、未交应用、资金／组／锁／basis／日用量／净值高点，再取得当前有效Account与Market依据并显示本人恢复摘要。不能先给出口permit再异步补核；P2-03尚未完成的核对／凭据／灾后条件不得用默认true绕过。本人确认不覆盖仍存在的禁写、未明责任或局部资源缺证。

P1 Strategy原轮／原操作恢复、Market源控制、5秒展示及操作观察预算保持；经济更正不改旧轮证据或补造停机H。P2-02工程验收包括上述DB/TX/UI设计及IRR-002～005、L15/L16相关回归，尚未执行。P2-03负责Account完整分页、真实覆盖、比较令牌、核清失效及Security恢复；实际权限／费率／filters／ONLY_NEW／STP仍需明确账户验证授权。此处不宣称真实灾后全链已验证，不启动后续批次。

---

<a id="p203-recovery"></a>
## 10. P2-03账户、凭据与核清恢复

**增补ID：V2-RECOVERY-P203｜修订p203-r02｜CONFIRMED（Human凭据文档验收通过）；其余p203-r01保持CONFIRMED，工程未验证。** 基线`513f43bdf7886c564d78e6cd04cf586591d1cd7f`；以上P1／P2-02原正文保持CONFIRMED。唯一协议见[Account N3](../modules/ACCOUNT.md#coverage)、[核清](../modules/ACCOUNT.md#comparison)、[Security](SECURITY.md#lifecycle)及[事务](PERSISTENCE.md#p203-transactions)。本节不另建恢复扫描器或repair入口。

修订与历史：p203-r01已按准确提交`accbb37e408da87c90f42c2501e1da18b41c59f5`获Human文档PASS。此次按Human明确的本地AES-256-GCM／同机主密钥／自动解锁选择，仅同步[Security r02](SECURITY.md#secrets)所需凭据字段、流程、错误与验收；Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核`PASS_WITH_NOTES`，批准凭据r02文档设计验收，包括本文件p203-r02凭据差异；其余原技术合同沿用，本批不改技术正文。旧GNOME／Secret Service技术选择已被本次明确替代；原待审核／后续文字按编制历史解释，工程及P2阶段验收不自动通过。

### 10.1 原身份故障矩阵

表中PG为未来真实PostgreSQL Testcontainers提交／锁故障，AD为离线接口／本地秘密文件／调度替身，UI为离线浏览器，OS为真实工程进程／文件锁测试；全部未执行。每行只沿原operation、range/page/acquisition、observationRef、application或原request查结果；GET只是查看，不推进恢复。

| 故障／已可靠保存 | 尚未证明与当前限制 | 允许接续／原身份与禁止结果 | 未来层级／应见结果 |
| --- | --- | --- | --- |
| 已有密文但master.key缺失／损坏／错配 | 秘密不可取，旧引用／账户责任仍在 | 保留旧文件与历史，不自动生成或覆盖；本人恢复配套来源或按Security重新配置，不重建账目 | OS＋AD：新key生成0，旧文件覆盖0，相关私有交接0 |
| 密文／nonce／AAD／tag损坏 | 完整认证或期望身份未证 | 完整doFinal和结构核验前不释放明文；相关凭据不可用，其他可靠事实继续，不猜默认Secret | AD：部分明文释放0，新H0 |
| 权限不足／不可信路径／符号链接替换 | 文件来源及安全边界未证 | 拒保存／取用，修复后重新核原身份；观察故障在原门生效后拒新H，不冒称收回已H | OS＋AD：无明文fallback，非法路径读写0 |
| temp半写／force／原子发布／目录同步失败或未知 | 候选文件不证可靠，原K1可能仍有效 | 原存储互斥核准确文件及原操作关联，不启用半文件，不truncate覆盖K1；不支持可靠原子发布的平台拒用 | OS＋AD：半文件ACTIVE0，原K1保留，既有完整密文只核验／复用 |
| 正常重启／旧备份自动解密 | 取得Secret不证明交易许可；旧备份可能缺配套key | 正常启动无需密码；缺key维持受限，配套完整也须原运行／灾后及本人恢复条件；不重发旧请求 | PG＋AD＋UI：灾后send0/cancel0，未知单／成本／H保持 |
| 身份验证请求丢响应；K2已STAGED | UID／环境／能力未证，不可激活 | 原验证operation有限重取；若验证结果保存未知先原锁新RC核，不能READ成功即换绑 | AD＋PG：K2新H0，原K1若仍可信保留 |
| K2加密文件可靠保存但DB未证／切换前崩溃 | 文件存在不表示STAGED／ACTIVE，文件与DB非原子 | 原stageOperation沿既有元数据及完整认证文件头核准确ref/revision与DB receipt；DB旧事务先原排他＋新RC，未证无引用且原操作结束不清孤儿，不换ID多建／自动激活 | AD＋PG：引用／有效头最多1，秘密普通DB0，K1不覆盖 |
| 切换COMMIT成功ACK丢／旧事务未结束 | 新旧生效未明，相关域保护 | 原operation排他后新RC核activeRef及revision；未知不双活、不猜回退；旧锁仍持不以查无结论结束 | PG：成功只复用原结果，原资金历史不重建 |
| K2验证为U2／错env／TRADE缺证 | 无权继承U1资产／原单 | 拒切并保留K1原可信来源；K1已停用不因失败复活；不试单 | AD＋UI：U2发撤0，U1历史保持 |
| Q1取K1后H前停用先生效 | 缓存／claim不等于旧Key当前资格 | 门内最后重核拒新H；无需为保密等待未清单，仍显示旧责任 | OS＋AD：恢复旧worker新H0 |
| K1私有GET准备后停用 | 缓存材料不证当前读取资格 | 原REAL门内READ_HANDOFF逐次核，停用先则拒；读交接先则原响应可回来，STAGED验证不循环要求已有READ证明 | AD＋PG：停用后新读取交接0，迟到可靠事实不丢 |
| Q1已H后停用／隔离 | 外部写可能尚未完成，不能撤回 | 保留固定原Q1可能已发；不换Key重签、不重发、不称停用已撤单 | OS＋AD：原请求最多1，新增H0 |
| 加密文件删除成功ACK丢／删除失败 | DB可能仍显示引用，文件删除／目录持久化待核 | 已证停用保持，按原delete operation核准确路径与文件身份，缺失及迟到路径已证才补结果；历史ref不删，不重建文件或恢复资格 | AD＋PG＋UI：DISABLED，外部吊销未宣称 |
| 私有流断开／重连 | 连接不证断流区间完整 | 原subscriptionGeneration、断流R／G入同有界工作；Account已存事件待交可继续，Trading直接流事实仍唯一归并 | AD：不以连接清G／用户停止，不开第二扫描器 |
| 换钥后旧页／旧流响应迟到 | 原credential／binding／身份版与当前不同 | 准确原身份可证则留原来源观察，同账户可靠fill／fee仍建pending沿原链应用；身份未证隔离，不能迁新账户或刷新新Key权限／当前新鲜度 | AD＋PG：旧来源可追溯，新身份不被污染 |
| R8中间P2失败而P3存妥 | C不连续，G仍P2 | 同原R/参数接续P2，P3及其pending继续；不maxCursor越洞，不从头扫全生涯 | AD＋PG：连续prefix止于P2，后C独立 |
| 最小时间桶1001条而limit1000 | 满页未证完整 | 时间分窗至最小桶后合法独立ID链／重叠；不能lastTime+1ms；无能力保留SATURATED_BUCKET | AD：取得1001或明确G，最多8页／12请求／30秒 |
| T-PAGE提交前／后断电或COMMIT未知 | C／内容／pending未证时限制依赖H | 原range/page锁＋新RC查原acquisition；提交前无半页，提交后整份复用，不普通查无造新ID | PG：content/C/pending三者共同可见或共同不可见 |
| 页STORED尚未交Trading即断电 | 业务归并／经济未完成 | 扫原pending索引交原observationRef，无须重查同页发现；同页重叠另属明确新采集 | PG＋AD：已存待交恢复，外部重取可为0 |
| Trading已归并Account ACK丢 | 原fill可能已唯一保存 | 查Trading原observationRef receipt，补同ACK；不新fill、不抹pending假成功 | PG：每fill1份，重复经济delta0 |
| Portfolio应用已提交Trading ACK／Account核清未完成 | 余额可相等但原应用链未证 | 查原applicationId/sourceRevision/resultHash，Trading补ACK；重新固定比较输入，不再重放全金额 | PG：净1090保持1090，补回执delta0 |
| RR输入／余额／订单查询之间新成交或费用 | 比较边界或heads已变 | 有证有限桥接／重取受影响输入，最终发布及H双检，最多2次；不以两次余额同值放行 | AD＋PG：STALE_INPUT或局部未决，旧token拒用 |
| 余额1100恰等毛额，费未知／第三费BNB价值缺失 | gross非net，分类未证 | 保存known/final masks与pending，按原实际fee应用；USDT相等不清BNB，不能填fee0或USDT−3 | AD＋PG＋UI：未知可分配增量0，A费10后1090、费5后1095 |
| 外部转账／人工成交归属未知 | 源事实可存但目标成本／份额不证 | 展示原activity及证据、按真实来源预览确认；变化409重预览，再原Trading／Portfolio链 | AD＋PG＋UI：不按余额造fill、不现价造成本、不认领BTC |
| 本笔reservation／claim推进revision | 旧token版本不匹配；本地变动未必改变外部 | 原门与完整锁证明准确本笔映射后重算新结果revision；无证明仍拒 | PG：同笔locked／reservation不双扣，新H不忽略其他变更 |
| 429／418／预算或DB不可用 | 读源等待／存储能力不证 | 立即同sourceKey收紧；原owner持久限制投影合取，按真实解除／冷启动预算恢复，DB恢复先核未知 | AD＋PG：换work／Key不重置，DB不可用新外读0 |
| 当前READ／TRADE能力不足 | 读取、写权限分项失效 | 当前准确引用重新验证；公开／本地事实仍可看，不以试单测试能力，不凭旧缓存新H | AD：相关新H0，原请求责任保留 |
| 本人停用绑定／归档，仍有现金／尾量／未知单 | 活动责任未清，不能detach | 可停用保护秘密；Portfolio原流程处理现金，事实核清后才解除；不删除历史、不开放第二绑定认领 | PG＋UI：未清detach拒，停用仍成功 |
| 隔离／灾后只读或旧备份缺来源 | 外部世界未回滚；旧ACTIVE、余额不证授权／成本／H | 原有限核对、可证补记、明确缺失及本人恢复条件；确认不能免证，可靠事实照常处理 | PG＋AD＋UI：全部禁写期间send0/cancel0，不重注本金／组／计数／H |

### 10.2 RD-08／RD-12完整接续与联合验收

RD-08继续P2-01固定`BINANCE/fixture/account-A/BTCUSDT`、R8、P1/P2/P3以及READINESS原F1/F2：**F2先推送→重叠P1得到F1/F2→P2失败、P3可靠存→重启重读→补P2→补F1费用**。在Account页／流观察保存、Trading接纳、Portfolio应用、Trading/Account ACK及Account发布结论各做提交前、提交成功回执丢失、原事务仍持锁、重复恢复分支。F1缺费／前序未证时STORED可长期UNRESOLVED；更后事实继续。最终每fill/root唯一，精确经济终值等于完整有序原fixture，G全部按证据消除，未因余额差造经济事实；原案例没有金额，不另造数值替代。历史策略动作不要求与先知完整顺序相同。

RD-12保留原授权、持仓、计数和可信H；零成交Z与部分成交P有效。**正常停止→Z查询NEW后部分成交→ONLY_NEW失败→全程序重启**，新自动动作0，P默认保留、Z不得无条件撤；正常重启不重注资金／组／计数／H、不中途补评停机行情。另用缺授权／来源旧备份验证灾后读存／可证应用继续，发单和撤单均0，旧Key或本人恢复按钮不越过缺证。补齐必要来源、核对当前事实并满足本人恢复后，只允许未来新的合格动作，不重送原请求。

RD-07原未知请求查询接Account读存而恢复新增发送0；RD-09原0.01BTC／人工0.008／撤中成交0.004后真实余0.006，旧摘要发单0；RD-11 A1100→1090→1095与B/C原分类差额保持，应用重复delta0。IRR-002为原请求／预占／Account准入，003为费用／成本／一次应用／N2-C，004为身份／权限／ONLY_NEW／STP，005为覆盖／缺口／外部边界／灾后。PLAN-015／L15的临时日志不得承担这些恢复依据，PLAN-016／L16只读比较／订单摘要不隐式重放。上述联合检查是本批设计覆盖，不等于P2-EXIT或工程验收。


<a id="p302-recovery"></a>
## 11. P3-02 Backtest 故障与原运行恢复增补

> **增补 ID：V2-RECOVERY-P302｜修订：p302-r02｜状态：CONFIRMED / P3_02_HUMAN_PASS。** 原P1/P2正文、修订及CONFIRMED保持。主规则见 [BACKTEST](../modules/BACKTEST.md#tasks)，实体／锁／原子集合见 [PERSISTENCE P3-02](PERSISTENCE.md#p302-model)；共同模拟原身份与经济效果以 [SIMULATION §6](../contracts/SIMULATION.md#persistence) 为准。本节不编制Shadow正式接续协议，所有故障验收未执行。
> 验收接续：Human 已接受准确提交 `906049703669cd6a5a242eb10dfd697c27da2867` 上的独立审核 `PASS_WITH_NOTES`，正式批准本增补 p302-r02 的 `P3_02_HUMAN_PASS`，仅限文档技术设计；本次只更新验收元数据，技术正文与修订不变，全部工程待验保持，不表示工程 VERIFIED。

### 11.1 恢复入口和可信边界

API GET原operation/run/checkpoint与SSE只查询现存事实，不能执行恢复写、下载或重新领取。Backtest内部协调者仅按原计划／run推进自己的编排，通过所属公开服务核原Strategy/Trading/Portfolio结果；各owner按自己原幂等根与锁序恢复，不建跨模块通用恢复平台。扫描按未结索引、稳定高水位有界分页，不能重启全量加载所有历史。

恢复先取得原operation／事实根排他并等待原事务结束，再用**新READ COMMITTED**读原结果；锁超时、普通404、旧快照查无、暂时无文件／块都不是未执行证明。原上下文可证且旧路径封闭后，才能原ID继续或可靠终结无效果；查不到必要上下文即WAITING_CHECK，不换ID掩盖未知。重试纯读取不能延长客户端原60秒／5次观察预算，内部工作也受资源限制。

检查点是完整事实边界的证明，不是可回滚余额快照。需同时核固定输入／策略／程序、原历史位置及阶段、逐订单观察、原正式轮和实际依据、fill/fee/delivery/application/ACK、资金组成本／预占及Strategy计数／激活／峰值。恢复原可信PREPARED历史轮可继续原冻结输入，COMMITTED只返回原结果，不套实时ABORT重算。检查点落后时先串接其后的所有已落原事实和原phase，补原交付再前移，不重放已生效秒造新成交。

### 11.2 原身份故障矩阵

| 故障／原身份 | 可证事实 | 排他／事务边界 | 允许接续 | 禁止动作／用户可见结果 |
| --- | --- | --- | --- | --- |
| 数据集保存成功回执丢失；saveOperation/inputRevision | 原READY、完整manifest/body及成功回执 | 原op＋dataset锁，新RC | 返回原dataset及固定内容 | 禁新dataset／换selection；显示原数据集已保存 |
| 保存中断、目录／内容不符；save/input/blockOrdinal | STAGING的完整块集合及原FrozenSelection；READY所声明实际块完整性 | T-BLOCK/PUBLISH原锁，逐块校验 | 原selection仍可证同内容时续缺块并发布；失效保可靠失败及已存部分；原保存已封闭且无引用后可本人确认沿原删除有界清块／保失败墓碑 | 禁最新源补旧内容或默认READY；区分未存完、原选择失效、已存内容损坏，阻使用损坏输入 |
| 策略副本准备未知；planCandidate及copy/save/fix/enable原子操作 | Strategy原档案／源稿号／SavedContent／固定版本和原回执 | 各原owner操作排他，先核前步 | 只继续预存的同一步原操作，成功制品及已确认启用状态保留 | 禁换名／新版本／直接FIXED、未齐运行；显示准备待核。已明确非法候选留issues不执行，不阻其他已固定合法项 |
| plan启动／全清单未知；originalStartOperation/plan/descriptor manifest | 原PREPARING或FIXED、确认hash、全有限描述符、输入及策略准备证明 | 原op/dataset/plan锁，新RC；有界准备 | 已FIXED返回原计划；准备中按原清单续并核完整性 | 禁列表少一页便新计划、准备未齐领取；显示准备中／原启动待核／排队 |
| 删除响应未知或原删除迟到；deleteOperation/inputRevision | DELETING封口、引用结论、剩余body、manifest及原回执 | 原op＋dataset排他，新RC，原T-DELETE各步 | 只沿原删除分批完成并发布DELETED，READY正文或可靠FAILED的部分块均核准确清单 | 禁缺块即成功、换键再次删、恢复READY后放迟到删；显示处理中／待核／已删但原证据可查 |
| 删除与新引用／排队／恢复竞争；dataset及PLAN/RUN/READ引用 | 活动引用或已seal状态 | 同dataset行锁决定先后；有界读取保护 | ref先则删除拒绝并列对象，seal先则新ref拒绝；未物化项由PLAN引用保护 | 禁无锁count后异步删；前端DATASET_IN_USE或删除中，不假成功 |
| run创建／本金初始化提交未知；attempt/run/initOperation | run→非现金角色Strategy scope/version→Portfolio原本金／组→init回执／queue完整关联 | 原op/plan/run及owner原锁，新RC | 完整返回原scope；可信原上下文证未提交时才原ID整体继续／终结 | 禁见半边补第二本金、另run当恢复；显示启动待核，半边视损坏 |
| 重复领取／重启／迟到worker；queue/run/slot/generation | 原slot归属、当前generation、phase/checkpoint、控制状态 | slot/run锁等待原事务终结，封旧generation；每个生效写重核 | slot为空或同run受控接管才登记，不覆盖其他活动run；同run核证后续接，可靠QUEUED仍排队且重核窗口阶段／前窗阻断 | 禁租约到期猜旧执行者死、新建run或复活终态；显示恢复核查／排队 |
| 建单／观察提交未知；原request、scope/simOrder/target | 原预占／order、原观察判定、前后量、fill/fee/delivery完整原子集合 | run/generation＋原P2锁，新RC | 已提交返回原事实；证原未提交且历史phase合法才原ID继续 | 禁换observation/fillRoot、跳秒、默认零成交或无证解锁；WAITING_CHECK |
| 模拟成交已存但Portfolio ACK丢；fillRoot/sourceRevision/delivery | 费用完整性、原application/resultHash、PENDING或已应用 | T-ECON原闭包；后续独立T-ACK | 原修订交付或查APPLIED/ALREADY_APPLIED，核原hash补ACK | 禁用余额猜成功、重复费／新根；已存／已应用／已确认交付分别显示 |
| 经济已应用但检查点落后；application/resultHash/run phase | 原交易、正式轮及其后历史阶段完整可串接 | 原run排他，同库公开一致证据读取 | 补原ACK、核原轮和后续已提交阶段，再发布更后可信checkpoint | 禁回滚余额、再发本金／重算COMMITTED轮；显示核查中的真实已成部分 |
| 检查点存在但依赖损坏／hash冲突；checkpoint/manifest | input/program、round内容／digest、观察／费用／应用、资金／策略状态逐项核证 | 原run锁和一致公开读取 | 仅更早点之后全部已成事实／阶段可证完整时原ID接续；否则保部分结果及保护 | 禁最后游标绕坏证据、清计数／峰值／资金默认值；显示恢复受限，需明确新运行 |
| 取消与观察／成交竞争；原cancel/run/控制代次 | 请求／生效顺序、边界前已提交观察、pending经济及partial结果 | 原op/run及P2锁；封新推进，既成事实收尾独立获准 | 沿SIM顺序核原观察与交付，原PREPARED先查C，COMMITTED保原结果，证无提交按scope控制事务ABORTED／中断subjects并封迟到C，随后保存取消终态；计划先封物化再逐项收口 | 禁用点击／ACK时间撤事实、清仓／删GTC／未核即释放；显示取消中、待核或已取消部分结果 |
| 完成／取消／失败回执丢；原finish/cancel operation与run | 可靠terminal结果、控制回执、队列／slot／ref原收口 | 原op/run锁查原事务结果 | 返回原终态；释放原slot/ref只一次 | 禁新终态／复活已取消／把未卖资产写结清；显示原结果和责任快照 |
| 输入已删、版本／程序不可用；run及准确input/content/program | 原固定字节／hash／版本可读性、删除墓碑／损坏事实 | 原run受限、核必要依赖 | 可证完全相同才原run；否则保部分结果并明确新条件新run | 禁下载最新覆盖原输入或称精确复现；活动引用期间被删属完整性异常 |
| 资源不足／DB故障／退出；原plan/run/phase/op | 当前持久边界、原事务结果、必要容量和连接 | 停新增领取／推进，保原未明；正常退出先封接收并尽力收口原检查点 | 资源恢复并核原证据后续；不足WAITING_RESOURCE，结果未明WAITING_CHECK | 禁跳轮／降精度／删正式依据换吞吐；关页不取消，异常退出不丢持久队列 |

滚动窗口选择提交未知按原plan/window选择身份查冻结记录、采用attempt及预设验证槽actualConditionsHash；同原锁新RC证选择／槽位绑定原子完整才初始化后段。已经冻结不重选，前窗不完整则后窗及baseline不领取。准备失败、全部非法无可执行项、准备中取消或全子项结束，均沿T-PLAN-TERMINAL封原准备／物化、核子操作与读取可靠收口、原子终结计划及回执并释放PLAN引用；仍未知不能释放。

### 11.3 终态、受损运行及新试验

正常取消／期末须核清已可靠提交事实并保存责任快照，封旧worker后才释放槽和活动引用；GTC／尾量／持仓仍留原账。取消计划还须列未初始化项与所有未核子项，不能单个run结束就称全部取消。经济收尾资格不等于允许新增历史观察／策略动作。

必要证据不足不能无证正常收口。受损BACKTEST只能经现有单run cancellations的明确mode=ABNORMAL_TERMINATION与[准确影响确认](API.md#p302-abnormal-cancel)，同时满足SIMULATION四前提；NORMAL取消不会因核查失败、WAITING_CHECK、超时／观察到限、资源等待或关页自动升级，原启动／计划取消确认也不授权异常。GET详情只读返回绑定目标与修订、安全证据、保留责任、准确拟释放及必须保留引用的摘要，不执行停止／修复／释放。

以下原身份恢复使用[PERSISTENCE异常原子边界](PERSISTENCE.md#p302-model)，保留受损账，不要求先修复所有经济事实；证明旧执行者已停、不能再推进、准确确认、完整摘要可靠保存及释放范围仍须全部可证。

| R2故障／原身份 | 核查与允许接续 | 禁止结果／用户可见含义 |
| --- | --- | --- |
| 普通C1无法正常核清；异常C2缺确认、旧摘要或错目标 | 普通保持保护；异常核准确plan/attempt/run/BACKTEST scope（现金观察以run/capitalScope及原角色，Strategy scope可空）、原impactHash与expectedRevisions | 缺确认422、摘要／目标变化409，无异常效果；不能后台补确认或把任意WAITING_CHECK判为不可恢复 |
| C2停止／封闭／保存前提缺失 | 核原worker完成退出／进程退出证明、原run所有入口封闭与代次、原事务确已结束；完整摘要和本人确认按原身份核 | 心跳／租约／按钮／代次独自不证明停止；旧事务可迟到或保存无法证明时423保护／503提交未知，资源不先释放 |
| C2与原普通C1／旧终结写竞态 | 预收齐两原键并沿原锁序排他后新RC；C1已正常终态则拒C2改写，仍可能迟到提交则保护；C1可证未正常完成且旧路径封闭时，C2同异常事务保存C1未正常完成及C2关联，原mode/payload／事实保留 | 不是换键重试未知；C1不冒称正常成功，任一迟到回执不能覆盖另一已证终态 |
| C2四前提齐、提交前后退出／回执丢失 | 核确认、停止／永久封闭、完整终止／未知摘要、FAILED及原回执、准确资源收口的完整同提交集合；已提交仅返回原结果，未证先核原键 | 不重做释放、不补半个终态；COMMIT未知页面保持原operation待核，不按槽暂空推成功 |
| C2已可靠完成但经济仍未核 | run/attempt=FAILED、endReason=DAMAGED_ABNORMAL_TERMINATION、resultCompleteness=INCOMPLETE、hasUnresolvedFacts按摘要实际值；该operation知识KNOWN、cancelState=COMPLETED | 显示“已异常结束，结果不完整／仍有未核事实”（未核提示按实际）；不写经济已核清，也不把完成操作永久显示未知 |
| C2准确释放与同集其他对象并存 | 只核回摘要列明且本run所有的slot／queue及无执行／在途读／受控续接需求的引用；归属改变需重看影响。他run／READ／未收口PLAN保留，数据删除仍单独确认 | 槽释放非核账、引用释放非删输入；不清本金／预占／持仓／订单及未知责任，不用单run结束宣布整计划完成 |

异常终态封闭后，原“已存事实可继续收尾”不再授权该run自动经济修复、旧轮C／候选交付、接收或历史推进；未核对象原样保留可查，不伪造轮终态或清账。异常结果不得完整排名、成为成功候选或完整现金窗，不解除本窗技术不完整对后续滚动的阻断；其他独立子项按自身事实继续／受限，PLAN仍由原T-PLAN-TERMINAL在全部子项及旧准备／未物化路径封闭后按实际需求收口。

旧终态不能自动恢复，endReason=DAMAGED_ABNORMAL_TERMINATION也不能进入原FAILED技术重试，返回NEW_PLAN_REQUIRED。本人后续试验重新固定输入／程序／策略及资金，使用独立新plan/attempt/run，保source引用和旧结果；不继承、修复或抹掉旧资产／未核责任，不称精确恢复。这不是实盘／Shadow异常终止入口，真实scope或错对象均拒绝，真实发撤／私有访问／凭据使用为0。

数据集正文、正式依据、结果／配置／来源与临时日志分开；清日志不触发业务恢复，不删原操作／防重键／经济或策略事实。数据集原删除使用同库正文块协议，本设计没有权威外部文件，不用“文件看不见”代替删除证明。

### 11.4 未来故障与资源验收

按 [BKT-T01～16](../modules/BACKTEST.md#acceptance) 的固定夹具，将本矩阵每个事务分别注入提交前退出、COMMIT成功回执丢失、原事务仍持锁、新读取旧快照、重复恢复及迟到worker；D验证真实PostgreSQL约束／锁／新RC，I验证owner交付和一次经济效果，E验证准确未知／取消／部分结果，A验证1槽与实时／控制资源优先。特别验证CHECKPOINT落后不回滚经济、恢复可信原历史轮不套实时ABORT、删输入后正式证据仍可读、原新运行明确区分。R2另以BKT-T14.a～h逐项验证本节异常链、T03同集其他引用阻删及T13原事务迟到／COMMIT未知，操作KNOWN和原经济未核分别断言。RD-13～15、IRR-006～008和L15-03／L16-05继续未验；不连接真实账户或运行模拟引擎。全部NOT_EXECUTED。

---

<a id="p303-recovery"></a>
## 12. P3-03 Shadow 实时恢复与终止矩阵

**增补 ID：V2-RECOVERY-P303｜修订：p303-r01｜状态：CONFIRMED / P3_03_HUMAN_PASS。** 基线 `cf124a2b3ca0273f92763251488ffb5d957c4494`；本节之前的 P1／P2／P3-02 正文、修订及 CONFIRMED 保持。唯一模拟算法见 [SIMULATION](../contracts/SIMULATION.md)，场次控制见 [SHADOW](../modules/SHADOW.md#controls)，物理锁／事务见 [P303模型](PERSISTENCE.md#p303-model)，命令见 [P303 API](API.md#p303-api)。所有未来故障测试 NOT_EXECUTED。

**验收接续：**Human 已接受准确提交 `cf11e7d9f980bcba1c9c33c2103d6c1c309f197e` 上的独立审核 `PASS_WITH_NOTES`，正式批准本增补 p303-r01 的 `P3_03_HUMAN_PASS`，仅限文档设计。本次仅更新验收元数据，恢复技术正文与修订不变，全部未来故障测试仍为 NOT_EXECUTED。文档验收不表示工程 VERIFIED，P3-EXIT 尚未启动。

### 12.1 恢复入口与可证边界

Shadow原owner在启动、正常有界未结扫描、写入结果未知后的可信原上下文、数据库恢复／原事务终结等新证据到达时核原场；同原operation至多一内部核查在途。沿既有有界核查初值（每轮最多3次、总60秒、每事务10秒／锁等2秒、间隔5／15秒），到限保待核，只有新增证据再开有限一轮，不靠GET／SSE／心跳无界重试，不建立通用resolve平台。正常数据驱动运行与此故障核查预算分开，所有生效写仍核原场／代次。

原operation／固定或初始化子键／run／控制／round／request／observation／fill／application逐原身份查询。取得与原写相同的排他后以新READ COMMITTED核原结果，等待原事务终结；普通404、锁前读、旧RR、心跳丢失或重启成功不证明无效果。只有可信原路径已结束、原效果和回执查无且迟到路径可靠封闭，才可终结无效果；不能取消仍合法排队的请求。恢复不换版本、run或本金。

所有正式判断／观察／订单／经济／控制写都受原run的generation、executionAdmissionState/closureRevision与executionClosed约束；SEALED仍占槽且禁止所有业务效果／自动接管，仅许原结果查询与准确终态发布；S-ACTIVATE接管先证旧执行者不再推进和原事务终结，再可靠更新代次。未知单仍保预占。程序正常重启可沿可信原模式自动接续，主动停买／暂停／停止保持；真实领域的本人恢复、账户和发送规则不因Shadow放宽。清缓存／恢复行情／查到资产均不代表整体业务恢复。

### 12.2 逐故障矩阵

表内每项均是“原身份→依据→排他／事务→允许→禁止→用户结果”；恢复只调用原owner公开合同，不直接写他模块私表。

| 故障／原身份 | 可证依据 | 排他／事务 | 允许动作 | 明确禁止动作 | 用户可见结果 |
| --- | --- | --- | --- | --- | --- |
| 创建／初始化成功回执丢失：start/initOperation、run | 原条件、run与slot、Strategy scope／固定版本、Portfolio原初始化及空仓／组、回执整组 | 原键→slot/run→owner，新RC核S-REGISTER／INIT／ACTIVATE | 查回原ID，准备未完只沿原子步骤核接续；已成不再初始化 | 新start/run再发本金、仅余额证明成功、查无就释放 | 原场准备／已激活／待输入或初始化待核，明确是哪一步 |
| 双进程同时启动：两个start、LOCAL_SHADOW | 单槽与非封闭run唯一约束、原归属及revision | 同槽排他，S-REGISTER原子 | 唯一胜者占槽；重复同键回原，另一返回已有场 | 内存布尔防重、第二独立初始化、无锁判空 | 已有活动场及占用原因 |
| 启动中断／旧准备回调：固定子operation、init、epoch | 子操作原回执／固定内容、是否已有owner效果、原路径结束 | 子键先收齐→slot/run；S-FIX原管理锁分步，S-START-FAIL收口 | 原固定成功保留；无初始化效果且封迟到可可靠失败释放；有／未知效果续原场 | 解冻固定稿、换号、半初始化当失败释放 | 准备待核／无效果失败／原场继续核查 |
| 接管／旧执行者迟到：run/generation | worker协作退出join或原进程退出、原事务终结、原未决清单 | slot/run与原epoch，S-ACTIVATE核旧代次封闭 | 同场受控接管，ACTIVE保持原模式；TERMINATING/DRAINING只续原终止收尾、不改ACTIVE；SEALED禁接管，旧代次写拒绝 | 心跳或租约到期证死亡、旧worker借新代次提交 | 恢复待核或原模式接续，缺口可见 |
| 实时K线缺行／失效／断连：原order/目标、receiverEpoch | Market完成／覆盖、真实接收质量、原处理边界；与可靠无成交区分 | run→原order，S-OBS记录缺口／受限及原占用 | IOC按SIM受限收口，GTC保责任只向未来；Market受控重连 | 旧close填洞、缺行作零、补发历史根撮合 | 输入缺口／订单观察受限、待核或未来等待 |
| 目标[16,17)在17.150合法到达、17.200快照：order/observation/round | 实际接收＋核验＋原顺序，控制未先封闭 | run序列：S-OBS→原经济交付→S-ROUND-A | 合法旧单结果进入后一快照；businessAt用原实际生效 | 仅receivedAt放行、未应用伪装可用资金 | 原成交／费／应用及快照依据可查 |
| 17.250迟到／早收但顺序不证：同原目标／A | 后续实际A已固定或原处理顺序已前进；包括无动作／UNKNOWN A | 原run及边界，核原观察键，不改A | IOC受限，GTC未来；尚未封而仍未明保待核 | 倒插成交、C失败便删除已固定A边界 | 迟到／顺序未证原因和未决范围 |
| 暂停期间旧单成交：pauseOperation、order/目标 | PAUSED生效、在线合法接收、无新正式A、原保护 | run/控制与order，S-OBS及应用 | 旧单合法全成，必要经济和估值更新；未明目标保留 | 造墙钟快照／固定超时、补正式判断／H | 暂停仍有旧单成交，峰值观察中断 |
| 停买后旧买成：STOP_BUY、原request/order | 买单在控制前已准入、合法目标，buyBlocked持久 | run→Trading→Portfolio；新接纳核控制 | 原买一次成交，退出继续，新自动买0 | 把停买当撤单、恢复输入自动解停买 | 已停买但原订单产生持仓，原原因保留 |
| 停止撤核与成交竞争：STOP_AND_SETTLE／子取消 | 自动管理范围／零成交或既有部分事实、人工来源、原未知接收 | S-CONTROL先拦新自动，再原request/order逐项；可证先后或SIM同界顺序 | 核原已成事实，撤规定零成交有效单，保留应留余量／人工责任 | 未知当零撤、整单覆盖成交、停止释放槽 | 收尾中／已停止，保留订单仍可成 |
| 正常终止仍未明：TERMINATE NORMAL／全部子键 | 所有原请求、订单、余量、成交费／application/ACK、准备子操作与旧worker | 先封新策略／人工，S-NORMAL-TERMINAL前逐原核查 | 只查／接纳原可证事实并撤核已明余量，全部核清后固定未卖仓终态 | 未核明单直接撤、强平、少页当全清、先放槽 | TERMINATING＋具体待核，无假“全部完成” |
| Portfolio APPLIED、Trading ACK丢：fillRoot/delivery/application | 原application revision/resultHash及完整经济效果 | 原run＋原application排他核查；后续run→Trading S-ACK | 补原ACK，ALREADY_APPLIED无新delta，快照明示待交 | 第二fill／application、再次扣费或加盈利、P后回取T锁 | 应用已成／交付确认待补，各自状态明确 |
| PREPARED／C提交未知：原scope/round/调度键 | 原A、C回执、完整subjects/stateChange/digest与原事务结局 | 原键→run→Strategy scope，新RC；原§5实时恢复 | 先核C；完整COMMITTED原结果只读；PREPARED按原规则ABORT及逐subject SKIP/INTERRUPTED、封迟到；已证回滚的同进程原C限定例外保持 | 无条件认PREPARED回滚、换scheduledAt重算、旧候选重发、清H | 原轮已成／中断／待核及旧候选失效 |
| COMMITTED依据缺损／固定版本或必要状态受损：run/version/round/state | 原内容与hash、全部正式依据、计数／激活／H／basis及owner事实 | run＋受影响owner原锁，INTEGRITY_UNPROVEN | 只读核原证据，局部缺证按依赖保护；不可恢复时展示异常终止影响 | 最新稿替代、余额／当前价猜成本、补默认0凑COMMITTED | 受损范围、受限动作和可查部分结果 |
| 正常全重启且曾主动控制：run/mode/control、epoch | 原固定版本、资金组／订单费／应用、可信计数／H、主动原因 | 原epoch封闭→原轮核查→S-ACTIVATE，可靠推进代次 | 清旧实时／可重建指标缓存，可信RUNNING原模式续；PAUSED／STOPPED／buyBlocked保持待本人恢复 | 重注本金、恢复停机H／旧交易、解除主动保护 | 原场与原模式、重建起点／观察空档 |
| 异常T2请求未知：T2与相关T1 | 原payload／mode／impact、完整确认、原回执／终态／槽变化 | 同时取全部原键→slot/run，新RC核整个异常原子集 | 成功查回原release结果；未知继续保槽，待新增证据有限核查 | 换键重试T2、经济未核便把已成功T2显示未知、二次释放 | 操作完成或保存待核，与经济未核分列 |
| 异常四前提缺一：T2/原epoch/summary | 退出／join或进程退出、原事务终结、SEALED／closureRevision、完整正文／manifest、本人准确确认逐项证明；PREPARING可空scope须明确未建／身份未证 | 原相关键＋slot/run；S-ABNORMAL终态核所有关键修订 | 缺证保持保护／423，变更409重新预览；全齐才同事务摘要＋FAILED＋回执＋本槽释放 | 心跳代替退出、只hash无正文、无本人确认、先释放补摘要 | 哪一前提未证及继续占用；成功则不完整终态 |
| T1普通终止与T2异常竞争：原控制集合 | T1是否已正常终态、是否可能迟到提交；T2准确影响 | 原键排序齐取→slot/run→owner，锁后新RC | 已正常则拒异常；可证T1未正常完且封路后，T2保T1原模式与关联结果 | T2覆盖正常终态、T1迟到覆异常、隐去旧请求 | 原T1未普通完成／由T2结束资格，历史回执保留 |
| 终态后旧事件／新场抢槽：旧run/epoch与新start | 旧executionClosed／terminalResult、slot当前归属与generation | 新S-REGISTER仍同槽；旧回读按原终态，新写核旧run拒绝；释放CAS只本场 | 新场独立本金／状态；旧只读原结果 | 旧观察／应用／控制补写，旧释放清新槽，继承旧资产 | 新场正常身份，旧异常结果及未核仍可见 |
| 临时日志已清／另存输入被删：原run/evidence/inputRef | owner正式判断／实际依据、原fill/fee/application、防重及控制／未知；Backtest原删除回执 | 原证据有界只读，恢复仍原键；输入删除仅原Backtest协议 | 日志清空后仍查／恢复可证业务；输入已删标不可复现 | 以日志丢失清责任、删正式证据、Shadow记录冒充完整数据集 | 原结果／未知保留、输入已删除及复现限制 |
| 同机历史压力／存储不足：run和原资源状态 | 接收／保存可用性、队列／磁盘／延迟证据、原未结结果 | 控制短事务独立于历史长循环，历史原槽在可靠边界等待 | 优先实时必要控制，限制历史负载，无法保障则明确受限／缺口 | 默漏观察／正式记录、跳轮报连续、资源到限自动异常结束 | WAITING_RESOURCE或保护范围、缺口与可继续条件 |

### 12.3 异常终止、资源释放与不可恢复终态

普通终止只在全部余量及已成事实／费用／应用可靠收口后完成，不要求卖完资产；已核未卖仓与准确估值快照固定。受损异常终止仅隔离SHADOW，四前提缺任一不得释放；用现有终止入口准确mode／impactHash／expectedRevisions／acceptIncompleteResult及原控制关联，不新建审批平台。

正常终止先DRAINING禁新请求并收尾，停止／SEALED封路由原终止意图下的受控收口建立，普通短断连／保存未知不自动放弃恢复；不由只读详情／GET触发；尚不能证明停止的异常预览标限制，不能以本人接受损失代替停止证明。最终事务必须核完整已知／未知正文（含PREPARING的initOperation及尚未创建／身份未证scope原因，不捏造ID）、真实终态、原回执和本场slot的归属／代次／修订；分块摘要未完整发布、COMMIT未知、原事务未结束时继续占位。仅本场资格释放，不释放资金／预占／持仓／费用／订单或未知责任。

可靠异常结果FAILED／DAMAGED_ABNORMAL_TERMINATION、INCOMPLETE，操作KNOWN／COMPLETED；经济未核另列。旧场永久封闭观察／正式轮／候选／经济自动应用及控制回调，新场独立；未来若需处理保留受损经济须另行设计授权，不由当前后台自发修补终态。绝不用于真实账户绑定、订单或发送保护解除。终态回读必须同一结果，旧释放只返回原事实，不能CAS新场。

未来按SHD-T01～20在真实PostgreSQL、离线owner链／API／浏览器和真实进程故障测试提交前后、锁等待、迟到旧事务、缺块、四条件缺一／全齐、旧终态与新槽竞争、日志清空、控制和资源压力。RD-12／13／15、IRR-006／007／008、L15-03／L16-02／L16-05在SHADOW验收表保留，原全部工程待验不关闭；本节所有测试NOT_EXECUTED，不声称工程VERIFIED。
