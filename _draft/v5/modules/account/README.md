# Account｜账户与密钥

[功能目录](#functions) · [页面协议](#http) · [原结果](#receipt) · [实际资产](SOURCE.md#balance) · [数据分卷](../../database/ACCOUNT.md#ownership) · [开发与验证](#delivery) · [全局索引](../../01-INDEX.md#account)

首页打开「账户与密钥」，可以在尚无实盘周期时激活，已有周期也可从该周期回到同一入口。**一套业务数据只绑定本人一个 Binance 现货专属子账户，多个交易对共用。** 本人先确认真实账户，再在具体交易对另行决定本金和运行。历史回测与实时模拟均可无密钥使用。

<a id="functions"></a>

## 功能目录

| 功能 | 可以做什么 | 检查 |
| --- | --- | --- |
| [AC-01 查看账户与密钥状态](#state) | 区分已绑定、实际启用和当前可用范围 | [验收](#verify-state) |
| [AC-02 首次激活与停用后换钥](#activate) | 首次固定账户，换钥先停用再激活同一账户 | [验收](#verify-activate) |
| [AC-03 停用当前和候选密钥](#disable) | 立即封闭新的私有读取和真实发撤 | [验收](#verify-disable) |
| [AC-04 核原操作与恢复使用](#receipt) | 查原次效果，区分短断、停用、重启和严重故障 | [验收](#verify-receipt) |
| [AC-05 验证离线记录与保护秘密](SECURITY.md#secret) | 限定输入、认证格式及内存寿命 | [验收](SECURITY.md#verify-secret) |
| [AC-06 核验专属身份与操作权限](SECURITY.md#permission) | 逐项确认可读、现货交易及禁止权限 | [验收](SECURITY.md#verify-permission) |
| [AC-07 控制私有读取与签名交出](SECURITY.md#use) | 核实际代次、原动作、限制及生效先后 | [验收](SECURITY.md#verify-use) |
| [AC-08 查看和刷新实际资产](SOURCE.md#balance) | 看最后可信余额、当前刷新和最近结束结果 | [验收](SOURCE.md#verify-balance) |
| [AC-09 按需取得私有证据](SOURCE.md#jobs) | 共用在途读取和限额，按缺口接续 | [验收](SOURCE.md#verify-jobs) |
| [AC-10 准备并复核交易依据](SOURCE.md#execution) | 区分判断准备、行动前核验和准确单撤 | [验收](SOURCE.md#verify-execution) |
| [AC-11 保存来源与核算覆盖](SOURCE.md#observe) | 记录完整范围、缺页、修订和待交影响 | [验收](SOURCE.md#verify-observe) |
| [AC-12 交付并确认原观察](SOURCE.md#handover) | 按完整子范围确认，复用原接收回执 | [验收](SOURCE.md#verify-handover) |

<a id="http"></a>

## 页面协议

本目录用 `A` 表示 `/api/account`。均按[同源与本人会话](../../02-SYSTEM.md#access)、[请求范围](../../02-SYSTEM.md#http)和[统一结果](../../02-SYSTEM.md#operation)执行。后台 Java 调用使用服务端核实的实际身份，不从浏览器接收访问凭据代次作为权限。

- GET、HEAD 只查现有依据。打开、恢复可见、手动刷新页面和操作完成按需重读。一个资源只保留一个在途读取，核会话、窗口、当次资源及修订，旧响应不覆盖。普通查看不触发私有请求。账户无独立推送、固定轮询或自动续期。
- POST 限有效本人会话、准确 Host、Origin、JSON、防伪和对象权限。除[秘密输入](SECURITY.md#secret)的特定字段，命令使用 `operationId, target, payload, expectedRevision`。`target={action,exchange,environment}`，首次指本套数据在准许环境的唯一绑定位置，已绑定由服务端按修订、原操作和绑定证据核实际 UID，不接收账户选择。动作 `ACTIVATE / DISABLE / REFRESH_ASSETS`。不接收虚构运行、客户端声明的余额或权限。不同动作使用各自修订。
- `?` 为按条件省略。标识、版本、修订、代次、金额和 UTC 微秒时点按[无损表示](../../03-DATABASE.md#values)传字符串。布尔与枚举按原类型。不可知字段省略并列 `reasons[]`，不能把尚未核实解释为否、零或可用。`confirmation={accepted:true,basisRef}` 绑定真实目标、会话、原内容、影响和截止。只确认当前显示的范围。
- 写入返回 `OperationView`。业务分量放 `data`。已证结果 200，仍处理或未知 202，格式 400，身份或权限 401/403，当前不可取 404，修订、原键或候选冲突 409，条件不成立 422，限额或服务受限 429/503。错误体 `Error` 可带可靠的 `outcome`。安全输入统一给非秘密原因。响应及页面禁止缓存秘密，处理见[输入保护](SECURITY.md#secret)。
- `{operationId}` 只接受本系统规定的[规范小写 UUID](../../database/ACCOUNT.md#operation)，单段精确匹配。安全操作与资产刷新分别核本套数据、原域、实际账户、类型和本人权限。无法定位不能改投另一个入口。首次操作绑定位置在后续已绑定时仍可按原键核原授权结果，无权时不泄露目标。

<a id="state"></a>

## AC-01　查看账户与密钥状态

`GET A/security` 仅取当前唯一账户域，无账户参数。`readSecurity` 将实际进程头与[绑定及安全依据](../../database/ACCOUNT.md#account-binding)核到一个可说明的时点。跨读取发生切换时有界重读，不一致显示受限，禁止把两个代次拼成可用状态。

| SecurityView | 来源及显示 |
| --- | --- |
| `exchange, environment, uid?, binding, bindingRevision` | `UNBOUND / BOUND / UNPROVEN`。仅已核实全局未绑定行才显示未绑定，缺行或冲突显示无法确认并限制。标明实盘环境和可核 UID，绝不展示 Key、密码或可恢复片段 |
| `activation, activationRef?, securityRevision, readAllowed, tradeAllowed, verifiedAtUs?, reasons[]` | `OFF / ACTIVE / RESTRICTED / UNKNOWN` 分开表达实际槽及限制。读、现货交易分别核实，不推导具体单据可发。历史绑定可与未激活同时成立 |
| `pendingSecurityOperations[], candidate?, disableBasis?, recoveryRequired, restrictions[], readAtUs` | 原会话可见 `candidate={operationId,phase,candidateRef,securityRevision,expiresAtUs,confirmable}`。其他获准视图仅提示验证占用和可停用范围。`disableBasis` 给 `activeRef?` 或 `candidateRef?`、安全修订、确认引用及期限，按实际目标二选一，不含秘密 |
| `balanceRevision?, balanceObservedAtUs?, refreshRevision?, currentRefresh?, lastRefresh?` | [资产刷新](SOURCE.md#balance)与余额时点分列。可发起新刷新时给 `refreshRevision`。进行中或待核时 `currentRefresh` 给 `operationId, status, stage, reasons[]`，`lastRefresh` 给最近已结束的 `operationId, status, finishedAtUs, reasons[]`。无可信余额不能推定零资产 |

`securityRevision` 是服务端对进程、绑定、启用槽、候选、取消和限制版本的联合引用。未绑定时也可定位稳定的初次写入位置。`readAllowed`、`tradeAllowed` 只说明当前账户这一层的资格。判断账户是否可用、某周期是否可执行和这笔动作是否允许分别显示。本人仅查看可用权限时不重新验证密钥。

**账户页不统计全部周期。** Account 只给当前激活、权限、已证恢复要求和必要未清提示。首页实盘列表及具体周期按本周期依据显示待恢复、控制、方向和限制。原回执只说明当次效果。换钥后提示原运行周期须分别确认，不能凭激活断言全部恢复。无全周期扫描、额外统计字段或后台任务。`pendingSecurityOperations` 仅给获准的未清原号、动作和原因。无执行队列或完整回执列表。

<a id="verify-state"></a>

**验收**　首次正常安装、已有绑定重启、密钥撤权、源证明缺失四种情况分别显示。只读许可可信时可按获准范围核原单，不能发单或撤单。两个标签页的返回乱序，较旧的激活结果不得盖过停用。反复进入页面，新增私有读取、运行和交易均为零。

<a id="activate"></a>

## AC-02　首次激活与停用后换钥

首次使用或已停用时选「激活」。有在用密钥时选「换钥」，页面依次使用[停用](#disable)和本节的激活入口。保留本套数据期间不提供解绑、改绑或单独重置账户。

**换钥时先确认停用。** 说明对已运行实盘的影响、原挂单仍可能成交、私有查询及实盘发撤暂停、需要本人逐周期恢复。确认前取消保持原状态。确认后先提交 `DISABLE`。关闭或登记结果未明先[核原操作](#receipt)，不得接收新秘密。已确认停用且旧执行不能再使用旧钥，才用新的 `ACTIVATE` 操作输入离线记录和密码。已明确停用且无未结切换时可直接激活。两个动作各用自己的修订和操作号，不另建换钥命令。

**停用后放弃或失败。** 验证未通过、取消或超时均保持停用，不回装旧钥。重新办理仍核同一账户。激活期间只有候选验证所需的受限读取，不能借此恢复普通私有查询或交易。

| `POST A/security/activate` | 本次 `payload` 与顶层条件 | 结果 |
| --- | --- | --- |
| `INPUT` | `phase, relationshipEvidence?`，顶层另传专用 `secretInput={record,password}`。`expectedRevision` 取当前 `securityRevision` | 本地核验后在首次私有验证前登记。已绑定且权限未扩大时可直接完成。可返回 `PENDING`。已可确认时从 `data.candidate` 读取以下确认单 |
| `CONFIRM` | `phase, candidateRef`，顶层 `previewRef, confirmation, expectedRevision` 用该确认单的引用及安全修订 | 同一原键确认实际绑定和启用。返回绑定、实际安装及当前可用情况 |
| `CANCEL` | `phase, candidateRef` 和当次候选安全修订，不传新秘密 | 只取消仍有效的原候选，关闭未用能力。已发生的绑定和启用不可由取消反转 |

`phase` 取左列值，三阶段共用一个 `operationId` 和原 `target`。`relationshipEvidence` 只能包含验证实际主子关系所需的非秘密事实、来源、对象及时间。禁止上传主账户凭据。候选尚未得到确认时，通过[原安全操作](#receipt)读取实际进度，候选建立后原有效会话即可读到取消所需的 `candidateRef,securityRevision`。具备确认条件才给 `previewRef`，`confirmation={accepted:true,basisRef}` 中 `basisRef` 对应该确认单。重复输入按[敏感命令](SECURITY.md#secret)处理。

### 从输入到本进程可用

1. `beginActivation` 先核本人和原键。仅新操作核真实域、会话、首次使用或已停用的实际状态、当前资格及有限读取预算，争用唯一候选。仍有在用密钥或旧准入未证封闭时返回 409，提示先停用或核原结果。原输入只由当次执行处理，自分配候选开始计时。[认证解密](SECURITY.md#secret)和[核验专属资格](SECURITY.md#permission)均在门外完成。旧钥失效也能停用，无须先用它查清挂单。 总期限 120 秒，候选、原输入及唯一解密执行限当前进程。纯本地格式、解密失败或无安全和持久效果的出站前退出不登记，不承诺跨重启可查。真正需要私有核验前先可靠登记，未知不出站。
2. Account 自行核交易所、环境、UID 命名域及稳定 UID、专属关系和实际权限。首次、由只读升为交易或原同意范围不明须本人确认。已绑定同户且本次权限在有证同意范围内可沿原输入直接激活。异户、危险权限或身份冲突拒绝，不能靠确认放宽。已有订单、费用、占用和保护由原方接续，激活及确认均不扫描全体运行或资产。
3. 需要本人确认时提供确认单 `candidateRef, previewRef, securityRevision, expiresAtUs, exchange, environment, uid, relationship, permissions[], effects[], missing[], confirmable, reasons[]`。列账户权限变化、可能仍在挂单及逐周期恢复要求，不声称已盘清交易。首次明确提示「保留本套数据期间只能换密钥，不能换账户」。本人核 UID、环境、专属关系和真实权限后确认。等待期间不持业务锁。实质变化重新展示，超出原总期限关闭候选。
4. Account 在实际短门及原操作排他内按[共同锁序](../../03-DATABASE.md#locks)执行 `confirmBinding`。重核本人、原候选、停用代次、绑定实况、实际权限、适用同意依据及期限。只写[唯一绑定](../../database/ACCOUNT.md#account-binding)及原操作，核验通过可直接激活时也沿用该步骤。已绑定同户不改首次证明。关系事务可靠提交前不能安装新密钥。
5. 原调用明确知道关系提交成功并连续持有短门及原排他，才可执行一次 `publishActivation`。再核原进程、候选、版本、会话、期限、停用代次和取消条件。确认无其他在用密钥后安装本次候选，暂禁交出。原关系事务结束后以独立短事务登记安装事实、关联修订和回执，登记可靠并再次核实际头后才开放。参见[发布及失败](../../database/ACCOUNT.md#publication)。不在门内联网或等待本人。
6. 页面分别列 `bindingEffect, installationEffect, currentAccess, appliedParts, pendingParts`。关系成功而安装失败显示「已固定该账户，密钥未启用」。历史安装已证而当前关闭也应明确显示。未证先限制，查原键，禁止重放发布。同一账户重新激活后先接续原发撤、成交、费用及资金责任，原运行、方向、本金、仓位和限额不重置。已运行实盘由本人[逐周期恢复](#receipt)。

<a id="verify-activate"></a>

**验收**

| 场景 | 预期及禁止结果 |
| --- | --- |
| 两窗在首次绑定位置分别提交甲和乙 | 只有当前候选及唯一绑定可生效。甲绑定已成、内存启用失败，乙仍不能绑定。身份失证不能当成空位 |
| 同户换钥，取消、密码错误或身份不符 | 停用确认前取消无影响。停用后取消、验证失败或 UID 不符均不启用。新安装结果未明先限制并核原结果，旧钥不再使用 |
| 仅输入后取消、候选超期或会话失效 | 未成的绑定不产生，原调用迟到不发布。已确认后丢响应按原操作核实，不重复解密或启用 |
| 旧挂单仍待核或同币已有新运行 | 激活无需盘点所有原单，未清责任独立可查。换钥不让旧单变成新周期单，不自动恢复暂停、重设初始本金或更改亏损阈值 |

<a id="disable"></a>

## AC-03　停用当前和候选密钥

从密钥状态选「停用」，或从「换钥」进入同一确认。关闭当前密钥或正在验证的候选。只想放弃验证可选[取消候选](#activate)。`POST A/security/disable` 使用 `DISABLE`，`expectedRevision` 及 `confirmation.basisRef` 取当前 `disableBasis` 的安全修订和确认引用。`payload={activeRef?,candidateRef?}` 只带确认单列出的一个目标。验证中尚未绑定也能停用。确认页说明挂单仍可成交、私有查询与实盘发撤暂停、恢复要求及已知影响。

1. `disableNow` 核本人、原操作、当前实际目标和确认。旧按钮不得停用后来启用的另一个代次。已确知同一目标已关闭不重复产生效果。无法判断实际安全范围时先保守禁止可能受影响的交出，不声称本人已确认其他代次。
2. 在[实际交接保护](SECURITY.md#use)下首先关闭当前及候选新准入、阻断旧代次新读取与计算发布、递增取消代次、废止未用能力。停用不等完整影响清单、数据库写成或远端返回。已经交出的原动作仍有责任。门外停止不再需要的任务、收回引用并尽力清除材料。停用不吊销交易所密钥，不撤单、不平仓、不改变已有本金和持仓。
3. 保存本次原范围及结果，`data={accessClosed,receiptRecorded,recoveryRequired,remainingResponsibilities[],reasons[]}`。名单暂不全须注明范围。实际已关闭而登记未知时，明确显示停止使用、回执待核。查询受阻也不得偷偷恢复。已运行实盘的自动执行须封闭，按当次激活依据逐运行判断待恢复，不批改周期。不能写库时由进程禁用及重启默认禁止共同兜住。

<a id="verify-disable"></a>

**验收**　停用先于读取交出或实际发撤接受点时新增交出为零，含本人单撤和止损接管撤单。交出在先或顺序未明保留原责任。停用遇数据库不可写、迟到验证成功、旧回执或浏览器重新配对均维持关闭。普通刷新和换钥不能消除已生效的逐周期恢复要求。 普通停用按实际封闭、激活代次失效和原回执验，不要求另建独立限制。独立安全异常仍按原因处理。

<a id="receipt"></a>

## AC-04　核原操作与恢复使用

`GET A/operations/{operationId}?action=…` 为唯一原结果查询。必填 `action` 只取 `ACTIVATE / DISABLE / REFRESH_ASSETS`。服务端核真实来源、原域、环境、目标、动作和本人读取权。错域、错类、无权或查无不改投。返回该次命令的 `OperationView`。刷新见[结果分量](SOURCE.md#balance)。安全操作 `data` 按阶段给 `phase, candidate?, bindingEffect?, installationEffect?, currentAccess?, accessClosed?, receiptRecorded?, recoveryRequired, appliedParts[], pendingParts[], remainingResponsibilities[]`，列明实际已证和待核范围。仅原有效会话持有可用的候选确认引用。历史结果不返回密码、记录、签名或可复用授权。

**已知结果直接使用。** `APPLIED / NO_CHANGE / REJECTED` 有确证就地显示，不再查同一回执。影响范围已知且当前资料充分时免重复加载。等待本人确认时暂停自动查询。`PENDING / RESULT_UNKNOWN`、断线或丢响应只核原操作。看业务状态和已证分量，单凭 HTTP 状态、超时、查无或旧详情已清不能判定未生效、换号或重发。

**有限自动查询。** 沿用系统原结果观察，按实际来源、用途、对象及操作键至多一查在途，遵守等待、失败数、总次数、单次及总时长限制。隐藏时停止无用查询，耗尽后本人可在原处按限制选择「查看结果」。刷新、重挂、换窗、重配及重启均不重给旧预算，无从证明余量不自动重开。具体初值待工程联调。普通页面无固定轮询，停止观察不停止后台必要责任。

**就地显示。** 程序管理编号，原入口显示结果和待核原因。重开页面时由账户状态按权限提供必要未清安全操作引用，可靠定位后查原号。不能定位则明示，不能用最近一笔替代。无需本人记号，不建操作历史中心、列表搜索、删除回执或清理页面，不加 Account 专用 SSE 或回执后台定时服务。

**操作回执与现状分判。** 只有当前有效会话、实际来源相符、目标吻合、相应安全或余额及业务修订仍适用、无已知较新变化且资料完整时才用响应更新现状。其他情形只按需补读受影响的本地状态。甲窗激活成功回包晚于乙窗停用，原成功可查，当前仍停用或待核。刷新缺下一次 `refreshRevision` 时补读账户状态，不沿用已消费版本。

按[原结果恢复](../../03-DATABASE.md#unknown)核原执行、原事务、内存头及取消代次。关系、安装或关闭分别查实。不能用成功的数据库行恢复内存凭据。超时、404、断线或查无一行都不授予再次执行的资格。已证终结后需要重新激活时由本人用新意图办理。

| 情形 | 可以继续的范围 | 仍要本人处理 |
| --- | --- | --- |
| 关闭浏览器、退出会话 | 已获准的后台按原资格继续，失效会话不能确认候选 | 重新配对只恢复页面访问 |
| 同进程短断且未停用 | 原授权、控制、来源和连续性仍可靠，先接续原事实，再从后续合法点继续 | 原暂停及独立本金校验、权限和故障限制分别处理 |
| 主动停用、换钥、程序退出或重启 | 激活同一账户后才可新增获准的私有取证，先核原发撤、成交、费用、资产及未清责任 | 原已运行实盘由本人[逐个恢复，只更新所选周期的 `strategy_runtime.recovery_basis`](../strategy/CONTROL.md#resume)。待启动走首次启动，原暂停保持，结束中仅续结束，已结束不重开 |
| 进程排他、真实身份、数据连续性或外发控制严重失证 | 全部实盘发撤立即停止，含人工、自动、接管及遗留。仅在安全范围取证并承接原事实 | 本人处理并重启后端，核清前继续禁止，各周期仍需分别恢复 |

按[严重故障停发撤与重启核查](../../system/RECOVERY.md#fault)检查实际环境、旧执行、原订单、成交、余额与资金。余额只按[原有权限](SOURCE.md#balance-check)取得。普通刷新、激活或换钥不能代替后端重启和核查。账户自身的安全限制仍按各自原因和修订核实。

只有[主动初始化完整成功](../../03-DATABASE.md#reset)后才按首次使用，可选择原账户或其他合格专属账户。旧外部责任由本人处理。普通重装、丢库、绑定缺失或回退不得自动解释为首次使用。不以余额相符证明历史连续。

<a id="verify-receipt"></a>

**验收**　三个周期分别为运行、暂停和待启动。重启重新激活后没有一个自动开始。本人仅恢复原运行周期时，其余状态、已关方向、人工锁和独立限制保持。恢复后新买入仍按原本金和本次权益核验。交易所原单在停用期间已成交时核原单及经济影响，不补做旧指令。严重故障仅查到空挂单和当前余额时继续禁止发撤。

<a id="delivery"></a>

## 开发与验证

前端可用近似数据覆盖首次、候选、已绑定未启用、停用回执待核和限制提示。演示不接收真实秘密。后端把身份及内存验证、来源工作和观察交付分开验证。实际来源、激活后逐周期恢复和停用先后须连同 Trading、Portfolio 与运行控制联合验证。[数据验收](../../database/ACCOUNT.md#verify)与[实盘条件](../../04-DEVELOPMENT.md#real-gate)分别取证。
