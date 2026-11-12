# Security｜本机秘密与真实操作边界

文档ID：`V2-SECURITY`　修订：`r01`　状态：`CONFIRMED`

审核接续：Human已明确接受准确提交`accbb37e408da87c90f42c2501e1da18b41c59f5`的P2-03独立审核`PASS_WITH_NOTES`并批准文档PASS；本稿r01及技术正文保持。以下原编制／待验收及后续安排保留当时事实，当前状态以本元数据及STATE为准。文档验收不代表工程、实际账户验证或P2 Human EXIT PASS。

P2-03文档设计，准确基线`513f43bdf7886c564d78e6cd04cf586591d1cd7f`；P2-02 Human文档PASS已接续。只规定个人本机Binance BTCUSDT现货程序所需安全机制，未创建秘密、验证实际账户或运行代码。本稿不是独立业务模块、授权中心或工程VERIFIED声明。

主责依据：[SYSTEM](SYSTEM.md)、[Trading N1](../modules/TRADING.md#dispatch)、[Portfolio](../modules/PORTFOLIO.md)、[Account](../modules/ACCOUNT.md)、[两模块共同合同](../contracts/ACCOUNT-RECONCILIATION.md)、[交易经济合同](../contracts/ORDER-ECONOMICS.md)、[Account产品规则](../../workspace/planning/qsp-account.md)、[COMMON](../../workspace/planning/COMMON.md)、[PLAN-011](../../DECISIONS.md#plan-011)／[015](../../DECISIONS.md#plan-015)／[016](../../DECISIONS.md#plan-016)、[HBP](../HANDBOOK-PLAN.md#inheritance)、[READINESS](../../workspace/planning/IMPLEMENTATION-READINESS.md)。落点：[API](API.md#p203-api)、[Frontend](FRONTEND.md#p203-frontend)、[Persistence](PERSISTENCE.md#p203-model)、[Recovery](RECOVERY.md#p203-recovery)。

[概览](#overview) · [秘密持有](#secrets) · [身份与能力](#capabilities) · [N1交接](#interlock) · [接口适配](#adapter) · [本机访问](#local-api) · [生命周期](#lifecycle) · [验收与交接](#verification)

<a id="overview"></a>
## 1. 一页概览与威胁范围

本机本人从可信终端配对浏览器，在账户页准备受保护凭据；后端验证准确账户／环境和必要能力，原业务前提仍由各模块核验。Account保存引用与依据；Trading唯一真实出口在原N1门内核当前修订。模拟执行无法取得真实秘密或出口。无多人账号、RBAC、OIDC、外部IAM、独立审批或凭据治理平台。

```mermaid
flowchart LR
    T["本人可信终端"] --> S["一次本机会话配对"]
    S --> B["同源浏览器：准确操作确认"]
    B --> A["后端校验：原操作／scope／修订"]
    K["已验证本机秘密来源"] --> V["准确credentialRef取用"]
    A --> G["Account业务依据＋Trading原N1门"]
    V --> G
    G --> H["一次H：固定原请求"]
    H --> X["TLS／准确环境Binance"]
    M["Shadow／Backtest"] --> O["仅模拟适配器"]
```

| 边界／唯一主责 | 防护及实际限制 |
| --- | --- |
| 本人／本机进程 | 防误配置、他站CSRF、误打真实环境、重复提交和普通记录泄密；不能保证root或同UID恶意进程、浏览器恶意扩展、完整主机入侵后的秘密安全 |
| 浏览器→后端 | 固定loopback、同源、Host／Origin、会话／CSRF及后端原业务校验；前端禁按钮不构成权限，配对不授权运行／下单 |
| Account→DB／秘密来源 | DB仅引用及验证事实，受保护provider持有secret；失联、锁定、解锁失败或引用冲突拒私有取用，不退明文 |
| Trading→交易所 | 既有FileLock＋REAL_WRITE_INTERLOCK＋claim＋OneShotPermit，只有Trading真实适配器可发撤单；Account只读适配不取得写接口 |
| Market／公开来源 | 不用账户Secret；公开读取权重与私有同IP限额共享，公有行情成功不证明账户许可 |
| Shadow／Backtest | purpose隔离、不同可变资金／订单域；构造／依赖注入阶段只给模拟接口，无真实credentialRef解析或真实网络出口能力 |
| Git／日志／错误／导出／备份 | 脱敏投影白名单；正式证据必要内容保留但剔除秘密／签名。备份不是恢复交易授权；本机被完全控制仍无法靠文档隔离攻击者 |

Security只说明技术设施及必要校验。Account拥有身份、凭据引用／状态和限制；Trading拥有请求／发送责任；Portfolio拥有财务许可；会话设施不产生业务READY或替代本人运行授权。

<a id="secrets"></a>
## 2. 一个明确的本机秘密方案

当前推荐实现目标为**Linux用户会话内，已验证版本的GNOME Keyring，经Secret Service访问一个非空密码保护、加密保存的QSP collection**。QSP不另写加密算法、vault或主密钥文件；root key由provider和本人OS解锁机制持有。不是“任何Secret Service都算安全”：规范没有统一强制主密码／at-rest算法／访问控制，实际provider版本、collection配置、锁定行为、JVM绑定依赖及同UID边界必须离线验证，缺证即`SECRET_PROVIDER_UNVERIFIED`，禁止私有使用。[Secret Service规范](https://specifications.freedesktop.org/secret-service/latest-single/)、[GNOME受密码保护keyring](https://help.gnome.org/seahorse/keyring-create.html)、[锁定](https://help.gnome.org/seahorse/keyring-lock.html)／[解锁](https://help.gnome.org/seahorse/keyring-unlock.html)。

不把`Locked=false`当加密／非空密码证明；固定允许provider及配置验证记录，空密码collection、未知实现或缺少实际绑定支持均失败关闭，不临时换明文配置。上述是一套实现推荐，操作系统／依赖未验证均`IMPLEMENTATION_UNVERIFIED`；本批未检查用户现有keyring、更未读取任何秘密。

| 环节 | 实施合同 |
| --- | --- |
| 输入 | 已配对、同源、CSRF保护的账户页一次POST secret body，密码型输入不回显；浏览器不放URL、localStorage、表单持久恢复或诊断。也可选择既有准确受保护引用，但不允许任意文件路径／shell读取 |
| 保存 | 完整API key和Secret都在provider的Secret value；label／lookup attributes只含随机installationId、credentialRef、credentialRevision、stageOperationId和环境等非秘密。普通DB只存opaque引用、验证结果和安全摘要，不存原敏感payload／签名／完整API key |
| 稳定定位 | 在指定collection按上述准确attrs查找，0项视缺失、>1项视冲突，均拒用；object path只当本次句柄，不作为永久身份。创建／解锁／删除的Prompt须等完成或原标记核查，超时不假定未发生 |
| 解锁与取用 | 本人通过provider原OS界面解锁，QSP不获取或记录主密码；在N1门外取得指定revision短生命周期内存材料。每次新私有调用在门外重新取用准确Secret并检查当前引用资格；新取用遇锁定／失联即拒，观察到的provider失效清理缓存并经原门发布Account当前限制，不靠无限缓存绕解锁 |
| 进程／文件 | 普通本人UID运行，不以root启动；应用数据目录0700、普通敏感元数据文件0600，provider文件使用已验证的本人权限；拒绝共享可写目录／符号链接替换。关闭含秘密堆转储／core、HTTP wire日志与自动body采样，受控诊断只给脱敏值；JVM内存不能承诺零拷贝或可靠物理擦除 |
| 内存 | 只在短请求处理对象保留必要字节，尽力清零可变buffer并释放引用；不把签名器／Secret DTO放通用日志、equals/toString、序列化或SSE。不能声称其他同UID恶意进程读不到已解锁keyring |
| 业务备份 | QSP普通DB／配置备份、导出和Git不含秘密、root key、pairing code、session/CSRF。换机恢复需本人重新提供受保护来源并验证准确身份；独立OS备份若含加密keyring，需其原解锁条件，删除当前item不证明旧备份已擦除 |
| 故障 | provider锁定／缺项／重复／权限改变／读失败，相关新取用立即拒、应用已观测限制在原门生效后新H拒，公开行情、本地历史及已可靠事实处理继续。删除失败保留DISABLED，不为了查询未完单强制继续使用受损秘密 |

敏感POST绕过普通“完整业务payload入库”编码器：先生成原operation对应的opaque stagedRef，只把引用／修订／非敏感语义hash存幂等记录。相同operation先查原引用／结果，不持久重放敏感内容；确需等值判断时由受信秘密适配器在门外读取准确原item、用短生命周期内存作常数时间比较，Secret Service本身不提供CompareSecret。无法证明同一内容时拒绝重用，不能把第二内容覆盖原item。已保存对象而DB ACK丢失按原stageOperationId查原对象和DB结果，不换身份批量造秘密。

<a id="capabilities"></a>
## 3. 身份与最小能力依据

Account按[身份规则](../modules/ACCOUNT.md#binding)验证env＋UID及准确主／子账户归属。一个Key可读不证明它属于预期账户或能TRADE；`account.canTrade`、Key权限、账户／symbol限制、有效过滤器、费率／折扣资产和所选STP／ONLY_NEW分别保存来源及修订。QSP需要必要READ及TRADE，不需要提现／转账能力，不提供设置外部权限或资产转移接口。本人在交易所收紧Key权限／可用IP限制，应用不能代改。

公开API不能可靠显示的Key权限、提现／转账关闭状态或主／子账户归属，由本人在交易所准确账户／Key设置页核验，保存非秘密的来源描述、日期、准确Key引用及确认；不能填一个“已检查”替代可见矛盾。无法证实必要能力则`CAPABILITY_UNPROVEN`；存在多余高危权限提示在交易所收紧后重新验证，不把READ成功当满足最小权限。任何矛盾以更严格当前限制生效，不做真实试单／试撤校验。

证据分层贯穿API与页面：`OFFICIAL_DOCUMENTED`表示官方机制存在；`QSP_CONFIRMED_CHOICE`表示现行产品已选择的订单、费用及保护规则；`ACCOUNT_UNVERIFIED`表示准确账户／环境未核；`IMPLEMENTATION_UNVERIFIED`表示本机实现／依赖／故障尚未验证。新安全技术方案是本稿DRAFT建议，不能冒称已属Human确认产品选择。

<a id="interlock"></a>
## 4. 原N1门与凭据生效

完整N1以[Trading§3](../modules/TRADING.md#dispatch)及[统一锁序](PERSISTENCE.md#p202-locks)为准，正文不改。保留终生同inode OS FileLock、同一公平REAL_WRITE_INTERLOCK、原request唯一持久claim及只在已知原COMMIT成功普通调用栈内生成的不可序列化OneShotPermit；重启／查询claim不产生Permit，既定H不可撤回。

Account凭据激活／停用、身份冲突、权限失效、相关证据／限制变更在同门和既有`operation→必要Strategy scope/catalog→Account→Trading→Portfolio`顺序生效。先收齐锁集合；无需后层时不取，绝不从T/P锁回头新取Account锁；Security不增会反调业务的另一锁层。OS prompt、网络验证和等待均在门外，门内只短本地校验／可靠修改。

| 并发时刻 | 必须发生的结果 |
| --- | --- |
| 取Secret后、尚未H，K1被停用或绑定变 | 缓存材料绑定K1/revision/account/env，最终H前重验当前头，旧worker拒新H。已claim不授旧引用特权；查询／重新取Secret也不能复活原Permit |
| 停用可靠先生效 | 之后K1新私有读提交及新H均拒；本地旧观察可继续处理。停用的作用域／结果可见，不把浏览器隐藏按钮当生效 |
| H先发生，停用后网络才写出 | 保留准确原请求可能已发责任，不能声称已撤回。只允许已经H的固定原payload按原路径完成；不得换K2重签、过期重签、重送。终止旧JVM可终止其尚未完成的本地路径，仍不能撤回已入网络／交易所的请求 |
| 停用／切换COMMIT未知 | 相关域保护保留，原operation锁后新READ COMMITTED核引用头和receipt；不猜新Key激活或旧Key仍可用，不先释放保护再核。独立可靠事实处理不被无关域牵连 |
| 身份不明／隔离／灾后 | 发单和撤单都不能新H；“人工”“紧急”“新Key”“恢复按钮”不能绕过既有限制 |

私有读取同样有短READ_HANDOFF：门外取得秘密／完成必要准备，原REAL门内按既定Account头核当前引用，再在DB锁释放后按REAL→limiter核源约束／扣预算并固定签名GET交给只读适配器，网络等待门外。停用先则新读取交接0，读已交接则原响应仍可回来；不把只读交接称写H或赋予claim／Permit，合法读取重试仍逐次核与计预算。STAGED接入验证检查本人原验证operation、准确引用／revision、预期env及未停用，不要求尚未取得的身份／READ证明；日常读检查已证身份／绑定／READ。所有结果仍按取得时来源归属，准确同账户迟到成交必须交原事实链，不刷新新Key权限。

OS锁定是外部异步动作，不参加REAL门，也不会收回已GetSecret交给JVM的字节；新取用失败即时拒，已观察到的锁定／失联通过Account限制在原门生效后阻新H。不能承诺OS刚锁定便撤回尚未观测的短期材料或已H请求；本人在应用内停用则严格按上表可靠生效边界处理。

取用Secret和provider解锁在门外；H前用已准备的准确revision材料、当前时间证据形成准确原请求的签名／timestamp，最终本地前提核定并跨H。若等待门期间时钟或凭据失效，拒交接，不持锁等网络或OS提示。H后不得因为recvWindow、网络错误或停用而重签重发；原超时未知按Trading原身份查询，Account仅提供读取和事实。

<a id="adapter"></a>
## 5. Binance签名、环境、限流与结果分类

适配器绑定明确的生产／测试HTTPS／WSS允许端点表及purpose，不接用户任意baseURL，不自动跨环境fallback；TLS证书／hostname验证不得关闭，不跟随私有或写请求redirect到其他主机，代理配置不得转发秘密到未核域。环境改变产生新绑定验证，不沿旧身份发撤单。

依据[官方请求安全／时效](https://developers.binance.com/en/docs/binance-spot-api-docs/rest-api/request-security)，SIGNED请求用对应Key类型与精确规范参数签名，并带timestamp／recvWindow。本稿最小适配优先支持已验证HMAC Key；其他Key类型在实现前仍不声称支持。签名前固定字节编码／参数排序及body-query分界，禁止签名后中间层改值。精确价格／量和原clientOrderId仍来自Trading，不由安全层生成新业务身份。

本机时钟校准采用公开server time与单调时钟测RTT、保存offset及不确定区间；工程初值每60秒更新、最大可接受不确定度250ms、采样年龄≤60秒，异常或回拨即拒新私有发送并重新校准，均IMPLEMENTATION_UNVERIFIED。recvWindow工程初值5000ms，不能把放大至接口上限当重试方案；官方接受窗口是服务器校验条件，不是保证成交或超时未发的证据。H后延迟导致失效仍查原结果，不重签重送。

出站Binance私有GET按官方协议可能含签名query；**本机API的URL／查询串、页面、日志、错误、HTTP追踪和导出禁止出现凭据、签名及完整已签名URL**。适配日志只保留endpoint模板、原requestId／credentialRef、脱敏错误分类及时间，不把原始请求对象交给异常格式化器。

| 能力／错误 | 处理与证据级别 |
| --- | --- |
| 查询身份、权限、佣金、过滤器 | 官方字段／机制可公开核；当前账户、BNB折扣、费资产、MAX_ASSET等实际适用性ACCOUNT_UNVERIFIED。Market提供公开filter，Account提供账户能力，Trading按当前全部规则定参数；缺证拒相应动作 |
| ONLY_NEW／STP | 保持已确认零成交自动取消ONLY_NEW、明确支持的EXPIRE_TAKER选择及自成交保护；不支持／缺证不降级为无条件撤或无STP。官方接口存在不等于账户／symbol允许；来源见[交易端点](https://developers.binance.com/en/docs/binance-spot-api-docs/rest-api/trading-endpoints)、[STP](https://developers.binance.com/en/docs/binance-spot-api-docs/faqs/stp_faq)、[过滤器](https://developers.binance.com/en/docs/binance-spot-api-docs/filters) |
| 429／418、Retry-After | 同IP／来源权重和已知封禁等待共享，Account按有界预算持久接续；已持久／可恢复限制按原等待恢复；仅内存收到便断电的响应可能丢失，沿P1执行冷启动各窗口零预算，不声称已恢复丢失Retry-After或它已到期。不得换Key避限制；见[官方限额](https://developers.binance.com/en/docs/binance-spot-api-docs/rest-api/limits) |
| 网络超时／连接断开／5xx／执行状态未知 | 已过H的写结果保持未知，查询原身份，不能自动HTTP重试／redirect／代理重送／认证重放；官方-1006／-1007等执行未知不得标未发 |
| 明确校验／权限拒绝 | 只有准确原响应、endpoint／错误语义证明该请求未受理时才能记录明确拒绝；如-1021时效／-1022签名、-2015身份权限需分别记录原证据。仍不重发原意图；超时后单独看到权限错不能倒推此前请求未受理 |
| -2013暂查无／openOrders空 | 查询未见不是原请求永不受理证明，不释放未知占用，不生成新clientID |
| -2011取消拒绝／ONLY_NEW条件失败／部分成功响应 | 只描述准确取消结果，不能说原订单未成交／已撤；逐项核原订单及fill，不用整体HTTP码替代子项事实 |
| 其他未知码／能力变化 | 保存脱敏原码、有限安全描述及来源，严格未决／限制，不能按4xx统一“从未发送”；[官方错误码](https://developers.binance.com/en/docs/binance-spot-api-docs/errors)须实现时固定适配版本 |

真实写HTTP客户端只允许原N1单次调用，无自动重试、重定向、连接池失败重送、auth challenge replay或代理层重试；配置存在仍须N1-V离线线缆／代理／暂停故障证明实际发送次数。只读GET可按Account／Market有限预算重试，禁止共享拦截器把读策略套到POST／DELETE真实写。签名正确、HTTP200、权重有余都不代替本人授权／资源准入／核清证据。


共享限额落实为各owner持久证据＋infra单一易失合成门。Market原source控制不挪；Account保存自身私有读取及Trading经其公开接口交付的真实写限制证据，不直接访问Market私表。按来源／环境／可证出口IP／适用窗口定义RateScope，不能按Key、域名别名、公开／私有或caller分池；IP不明保守合并。所有已配置owner启动时发布已知空或当前限制投影，读失败不算空，Account无活动凭据也须加载历史限制。infra只合取owner约束和原子扣预算，不自行解除或持久另算业务状态；未知响应不退款、冷启动各适用窗口置零，不能约束同公网IP其他程序而忽略真实429/418。

限制接收线程只用极短limiter技术锁立即收紧；owner退出DB／sourceKey锁后发布单调revision投影，解除只影响自身准确责任。**最终H路径在REAL门内、全部DB写锁释放后，短暂取得同一limiter锁，核即时收紧latch／完整owner投影、扣适用预算并完成N1最后检查与H；只有REAL→limiter顺序。** limiter锁内不得网络、数据库、业务回调或等待REAL门；这是原出口的技术原子检查，不是第二Permit／READY。先收紧则后H拒，H先发生则不能倒撤准确原请求；普通读取同门扣预算。权重不足不能把原意图持久排队待过期后重送，仍按Trading原尝试终结规则。

<a id="local-api"></a>
## 6. 最小本机会话与危险操作校验

默认仅监听固定`127.0.0.1`端口，同一后端提供前端；不默认`0.0.0.0`、LAN或远程反代。只允许配置中的精确Host（含端口），拒不符／重复／异常Host和未经信任Forwarded头；精确Origin含scheme、host、port，拒null及未知来源，不开跨源CORS。生产实际地址／端口须一致生成，不能从任意请求Host生成回调或信任名单。

本机HTTP loopback是当前最小实现目标，不宣称TLS／Secure cookie已跨平台实测；监听暴露若改到非loopback必须另审HTTPS及身份边界，不能直接沿用。会话cookie采用host-only、HttpOnly、SameSite=Strict、固定Path；Secure属性按实际loopback浏览器验证配置，不以“加了Secure”虚报HTTP安全。防他站请求仍依赖服务器Host、Origin及CSRF，而非cookie单一属性。

**单个人本机会话，无用户表：**每进程启动可在可信交互TTY直接显示一个256bit随机一次配对码，10分钟有效；不进入普通stdout日志、URL、命令参数、环境变量或持久文件。本人在同源页POST该码建立会话；网页GET不授会话，网页也不能匿名申请新码。可信终端能向现存JVM重新签发码，无需重启运行程序；新码废旧待用码，成功配对原子消费并换唯一浏览器sessionId／CSRF。换会话不会撤原订单／改变已授权后台运行。配对ACK未知可由可信终端重发新码，不重试任何业务动作。

工程初值：每进程最多一个待用码；失败交换滚动60秒最多5次、超限等待60秒；会话闲置60分钟／绝对12小时到期，均IMPLEMENTATION_UNVERIFIED。普通5秒GET／SSE不续闲置期；明确前台用户活动或命令可续，提前提示重新配对。退出／到期撤浏览器操作权限而非后台运行授权，不自动停单、撤单或丢事实。

所有状态变更含配对、凭据、核对请求均要求精确Origin、JSON Content-Type、自定义CSRF头；配对前先发短生命周期pre-session CSRF并绑定一次交换上下文，登录后rotate session与CSRF，旧值失效，登录本身不能豁免CSRF。已登录CSRF token只在同源页面内存持有，session仅cookie，不入localStorage／URL。GET、HEAD和SSE严格只读，无自动补账／排工作／外部私有查询。[Spring CSRF](https://docs.spring.io/spring-security/reference/7.0/servlet/exploits/csrf.html)、[会话管理](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html)。

所有真实操作后端核scope／purpose、准确账户／env、原operationId、规范payloadHash、expectedRevisions及确认摘要。人工卖出／取消、Portfolio资金调整、绑定／凭据切换、归属与灾后恢复复用各主规格原预览和确认；不增加自动每单审批。相同原操作只返回已存结果，异内容409，陈旧前提409重新预览，结果未知查原operation。前端传“confirmed=true”不能取代后端原事实和确认hash。模拟端点拒真实scope／credentialRef；既有普通GET／SSE频率及60秒5次观察预算不变。

<a id="lifecycle"></a>
## 7. 轮换、停用、删除与备份恢复

| 阶段／原身份 | 正常可靠结果与故障处理 |
| --- | --- |
| 准备新Secret K2 | 原stageOperation→provider精确item→DB STAGED引用；对象准备不激活。provider结果未知按原标记查，DB未知按原operation锁核；孤儿item只在可证无引用且原操作已结束时清理，不自动激活 |
| 验证K2 | 门外限量只读核env／UID／能力；错误账户／权限不足保留原仍可信K1及其限制，K2不接管资金历史。K1已被本人停用则不因K2失败恢复它 |
| 生效切换 | 本人确认准确验证摘要及expected revisions；同原N1门及Account头原子切activeRef／credentialRevision／bindingRevision，旧引用不再获新资格。已知COMMIT成功才允许新使用；未知保持受影响域保护，原键核定，不做双活或猜回退 |
| 原请求接续 | 原request固定账户和当时credential证据，已H的K1准确请求不重签；K2用于其同账户原身份查询及未来独立合格请求，不能重发旧request。K1/K2历史引用长期保留，无秘密副本 |
| 本人停用K1/K2 | 即使仍有单也允许。先在门内可靠撤新使用资格，外单与已H责任仍显示；本地停用不是交易所吊销或撤单。失去READ则明示无法核查，等待可信同账户来源 |
| 删除秘密 | 停用已证后门外删准确provider对象；删除失败／ACK丢失维持DISABLED＋DELETE_PENDING/UNKNOWN，查原item／prompt结果。provider缺项且原范围可证可补可靠删除结果；DB有ref秘密缺失只限制，不重新启用 |
| 归档／解除绑定 | 沿Account无未完资金／尾量／未知责任条件；保留原引用、订单、资金、本人授权和解释，归档不是删除账目。秘密删除可独立进行，不被未清账阻挡 |
| 普通重启／旧备份 | 普通重启仍需当前provider可用及原Account/Trading运行检查；旧DB恢复即使K1 ACTIVE且provider还存在也不得复活许可。灾后只读、当前凭据重新核、原来源补齐与本人恢复条件全部成立后方可恢复对应使用，无法证实旧引用停用历史则不沿用 |

删除成功仅证明当前指定provider对象不可再取，不承诺JVM／SSD／OS备份安全擦除，更不表示交易所吊销。用户应到交易所自行处理外部Key权限和吊销；应用不调用这类外部管理接口。本批没有实施任何真实停用、删除、解锁、Key输入或账户查询。

<a id="verification"></a>
## 8. 固定验收、证据和后续责任

以下测试设计均未执行。固定离线账户`U1/ENV-T`、binding B1 r1、K1 active／K2 staged、原request Q1及N1原claim；不使用实际Key。真实PostgreSQL Testcontainers用于DB唯一性、锁及COMMIT未知；秘密provider／交易所／浏览器／HTTP均先用离线替身和故障注入，OS行为另在获准工程环境验证。N4实际账户另需明确授权。

| 编号与固定故障顺序 | 应见结果／禁止结果／测试责任 |
| --- | --- |
| SEC-01 provider边界 | 受保护provider可取精确K1；锁定、空密码配置未证、0／2个匹配项、权限变更各分支新秘密取用0；应用已观察限制在原门生效后新H0，另验证OS锁定不撤回此前已交材料；公开行情／本地历史仍读。不生成明文fallback；infra OS替身＋实际provider依赖验证 |
| SEC-02 准备与切换提交 | K2 item创建前后／DB STAGED前后／验证后／切换COMMIT前后断电；按同stageOperation和原DB锁找唯一结果，K2生效头最多1，未知无K1/K2双活；Account真实DB＋provider Prompt替身 |
| SEC-03 同账户与错账户 | K2=U1保留原资金／订单各1份；K3=U2或不同env不能切换，原B1不继承U2余额；READ成功但TRADE未知写0，无试单；Account／适配契约 |
| SEC-04 停用竞态 | Q1已取K1／claim但暂停在H前，停用先可靠→恢复worker新H=0；另一分支Q1已H再停用→保留可能已发，总原请求最多1，绝不重签／重送或声称撤回；N1线程／进程／HTTP故障实测 |
| SEC-05 旧锁与门 | 暂停旧JVM仍持FileLock，新JVM不能真实出口；门内故障未完成时停用不能虚报已生效；终止旧进程后新进程只恢复原claim核查，不领旧Permit；N1-V OS测试 |
| SEC-04R 读取停用竞态 | 日常K1准备GET暂停，停用先则READ_HANDOFF=0；已交接先则迟到原响应可存，U1可靠fill仍交付而不刷新K2权限。STAGED验证无需先有READ证据，但被停用后不能继续交接；AD＋PG并发 |
| SEC-06 删除未知 | 已停用K1，provider删成功ACK丢失；DB仍引用但读不到secret，查原对象补删除结果，引用历史保留，未完订单不消失；删除失败仍DISABLED，不为查询重启秘密；DB＋provider故障 |
| SEC-07 浏览器与CSRF | 恶意Host／null或跨源Origin／缺CSRF／跨域cookie／旧session／模拟带REAL均拒，业务DB效果0、外发0；有效配对只建本机会话，不自动开交易。pairing一次消费、ACK丢失通过TTY新码恢复；离线浏览器集成 |
| SEC-08 日志与导出 | 注入带假key／secret／signature的请求、异常、provider错误和HTTP重定向，Git候选／DB普通payload／日志／SSE／错误／导出均匹配泄漏数0；正式操作仍可通过opaque refs解释；静态与离线故障检查 |
| SEC-09 时间／HTTP | 时钟回拨／校准过期／不确定度>250ms新H=0；过H后recvWindow失效不重签；网络超时／5xx／代理断开后自动发送重试0，原查询不变ID；infra签名向量＋HTTP故障 |
| SEC-10 来源／能力 | 已持久／可恢复429/418等待跨重启保留；仅内存响应断电不能假称已恢复期限；未知解除不刷新预算，ONLY_NEW失败不变无条件撤，STP未证不静默降级；过滤器／费修订使旧前提失效；适配替身，N4另验 |
| SEC-11 灾后与身份失效 | 旧备份K1 ACTIVE但当前已停用，恢复不取其旧许可；隔离／灾后send=0/cancel=0，可靠事实处理继续；本人点恢复仍缺授权／H／成本时拒，不从余额补造；RD-12恢复集成 |
| SEC-12 会话期限 | GET/SSE每5秒持续12小时不能保持敏感会话无限有效；到期需TTY重新配对，后台原授权／原单不受影响，用户命令不得绕过过期；时钟替身＋浏览器 |

N1-V唯一出口／暂停／HTTP重送和N2-V数值／真实DB验证仍未完成；本稿将N4权限、身份、费率／BNB设置、过滤器、ONLY_NEW／STP和历史能力分为官方存在、产品选择、准确账户待验及工程待验。Account N3／N2-C按其固定夹具验证，不能因安全机制落文就宣布工程可真实使用。若实际provider或账户能力不满足，依上述范围失败关闭，说明准确来源和影响；需要改变现行使用限制／交易行为时交Human集中裁决。本稿与P2-03增补保持DRAFT，P2-EXIT未启动。
