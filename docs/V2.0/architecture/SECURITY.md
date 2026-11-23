# Security｜本机秘密与真实操作边界

文档ID：`V2-SECURITY`　修订：`r02`　状态：`CONFIRMED`（Human凭据r02文档验收通过；未改安全合同沿用r01验收，工程未验证）。

修订与历史：Human已接受`accbb37e408da87c90f42c2501e1da18b41c59f5`的P2-03独立审核PASS_WITH_NOTES并批准r01文档PASS，该事实不撤销。上一批按Human明确技术选择，用本地AES-256-GCM文件＋同机解密密钥＋完全自动解锁替代r01的GNOME Keyring／Secret Service、collection／object path／Prompt及OS解锁依赖；只替代相关凭据条款。nonce精简轮以`5d6c6b18b49f49bb46a023a8a9589cf51a687c3f`为基线，按Human进一步要求取消nonce-use永久记录，仅每次实际加密生成随机nonce；仍属r02收敛，文件格式不变。Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核`PASS_WITH_NOTES`，批准凭据r02文档设计验收；本批仅接续验收元数据，技术正文保持。原待审及编制说明按当时事实解释，文档通过不等于工程验证，P2-EXIT尚待独立阶段审核及Human验收。

P2-03文档设计，准确基线`513f43bdf7886c564d78e6cd04cf586591d1cd7f`；P2-02 Human文档PASS已接续。只规定个人本机Binance BTCUSDT现货程序所需安全机制，未创建秘密、验证实际账户或运行代码。本稿不是独立业务模块、授权中心或工程VERIFIED声明。

主责依据：[SYSTEM](SYSTEM.md)、[Trading N1](../modules/TRADING.md#dispatch)、[Portfolio](../modules/PORTFOLIO.md)、[Account](../modules/ACCOUNT.md)、[两模块共同合同](../contracts/ACCOUNT-RECONCILIATION.md)、[交易经济合同](../contracts/ORDER-ECONOMICS.md)、[Account产品规则](../history/workspace/planning/qsp-account.md)、[COMMON](../history/workspace/planning/COMMON.md)、[PLAN-011](../history/DECISIONS.md#plan-011)／[015](../history/DECISIONS.md#plan-015)／[016](../history/DECISIONS.md#plan-016)、[HBP](../HANDBOOK-PLAN.md#inheritance)、[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)。落点：[API](API.md#p203-api)、[Frontend](FRONTEND.md#p203-frontend)、[Persistence](PERSISTENCE.md#p203-model)、[Recovery](RECOVERY.md#p203-recovery)。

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
| Account→DB／秘密来源 | DB仅引用及验证事实；API Key／Secret保存在本地加密文件，master.key同机保存。权限、完整性或准确引用不可证即拒私有取用，不退普通明文配置 |
| Trading→交易所 | 既有FileLock＋REAL_WRITE_INTERLOCK＋claim＋OneShotPermit，只有Trading真实适配器可发撤单；Account只读适配不取得写接口 |
| Market／公开来源 | 不用账户Secret；公开读取权重与私有同IP限额共享，公有行情成功不证明账户许可 |
| Shadow／Backtest | purpose隔离、不同可变资金／订单域；构造／依赖注入阶段只给模拟接口，无真实credentialRef解析或真实网络出口能力 |
| Git／日志／错误／导出／备份 | 脱敏投影白名单；正式证据必要内容保留但剔除秘密／签名。备份不是恢复交易授权；本机被完全控制仍无法靠文档隔离攻击者 |

Security只说明技术设施及必要校验。Account拥有身份、凭据引用／状态和限制；Trading拥有请求／发送责任；Portfolio拥有财务许可；会话设施不产生业务READY或替代本人运行授权。

<a id="secrets"></a>
## 2. 一个明确的本机秘密方案

本次Human明确选择**QSP本地AES-256-GCM加密文件＋本地32字节解密密钥＋程序完全自动解锁**。不依赖桌面会话、OS解锁提示或云服务，不设主密码页面、插件式秘密平台或新业务模块。密钥与密文同机：攻击者若取得两者，即可能解密Binance Secret；Human已接受较低隔离强度，文件权限是主要保护之一，不能宣称密钥分离或能抵抗root／同UID恶意进程。以下只细化该选择，尚未工程验证。

### 2.1 单一存储、初始化与文件权限

`qsp-data`是后端选定的独立用户数据目录，必须在Git仓库、源码及Docker镜像之外。秘密存储仅为`secrets/master.key`及`secrets/items/<credentialRef>.enc`；取消上一稿nonce-use文件，不设nonce表、永久记录、预留事务、历史校验、专用恢复、累计计数或管理页面。单一活动存储只使用一把master.key，storeId为该存储初始化时固定的不透明UUID，installationId为固定本机安装身份；二者随必要非秘密元数据保存，不能在普通重启时重建。credentialRef是后端生成的不透明稳定UUID，不含API Key；客户端只能提交引用，不能提交任意路径。

Linux目录0700、秘密文件0600，归当前普通用户；Windows核验等效当前用户ACL和继承结果，不以root／管理员运行。根、祖先目录及目标不得共享可写或不可信，拒绝符号链接／reparse替换、越界路径及非普通文件。创建时即设置权限；使用安全目录句柄、NOFOLLOW及已验证等效方式防止检查后替换，不能仅先检查再随意open。权限／安全路径能力无法可靠建立时，禁止保存或使用私有凭据。

初始化只在既有单机FileLock唯一进程内进行：核明目标storeId及目录是安全新空秘密存储、没有指向该存储的密文／旧凭据引用／未知初始化残留，才用Java SecureRandom生成32字节并按§2.3可靠创建master.key。master可靠发布并回读核验后才允许首次加密；中间残留按原初始化结果待核，不能当新空目录。并发或重复初始化只查原结果；已存在文件绝不截断覆盖。只允许完整32字节，keyId定义为其SHA-256摘要的64字符小写十六进制串（非秘密关联标识）。已有密文或历史引用而key缺失、错误、不可读或初始化结果未知时，报凭据不可用，保留旧文件／责任，**不自动生成替代密钥**。需要重新输入凭据时沿原准备／确认流程；如原密钥确已无法恢复，须本人明确重新配置一个新的安全空秘密存储，旧目录只保留归档，不覆盖旧master、不自动轮换，不改变资金／订单历史。

### 2.2 密码学、格式和随机nonce边界

使用Java标准密码学API：`Cipher.getInstance("AES/GCM/NoPadding")`、32字节SecureRandom密钥、每次实际加密由`SecureRandom.nextBytes`新生成12字节随机nonce，并用`GCMParameterSpec(128, nonce)`重新初始化加密Cipher，不能依赖doFinal后的自动复位重复加密。解密使用该记录随密文保存的nonce。准确JDK／密码学provider的AES-256支持及SecureRandom可用性须离线验证；不支持即失败，不降为128位、不用时间戳种子／固定nonce／ECB／自创算法。[Java Cipher](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/javax/crypto/Cipher.html)、[SecureRandom](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/security/SecureRandom.html)、[NIST GCM §8](https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication800-38d.pdf)仅为机制依据，不是本项目验证。

文件格式`qsp-credential-aesgcm-v1`是一个有界二进制记录：8字节ASCII magic `QSPCRED1`；随后按固定顺序保存formatVersion=`1`、algorithm=`AES-256-GCM`、keyId、storeId、installationId、credentialRef、credentialRevision、stageOperationId、exchange、environment；再接12字节nonce、4字节大端无符号ciphertextLength、ciphertext和16字节tag；ciphertextLength等于编码后明文字节数，不含tag，故可在加密前确定AAD。前述文本字段均以4字节大端字节长＋严格UTF-8编码，UUID为小写标准串，revision为无前导零正十进制串；整个文件工程上限64KiB。拒未知版本／算法、非法长度／编码、截断或多余字节。明文仅为同样长度前缀编码的完整API Key及Secret两个字段，无可执行配置。Java输出的ciphertext||tag明确拆出最后16字节保存，不另造校验算法。

AAD为**从magic开始到ciphertextLength结束的完整原头字节**，固定上述顺序，且须先updateAAD再处理密文。取用时把不可变storeId／installationId、credentialRef／revision、stageOperationId、exchange／env与原请求或DB期望逐项比较，并核master的keyId，不能只信文件自报值；尚未知的UID、会推进的bindingRevision及ACTIVE状态不放入不可变AAD。完整`doFinal`认证及载荷结构校验成功前，不向签名器／业务／输出流释放任何明文；tag或任一绑定不符均失败，不返回部分解密结果。

主密钥仅用于QSP个人Binance凭据的低频新增／更换，不用于行情、订单、日志或其他高频数据；正常重启、账户查询和交易签名只解密既有记录，不触发重新加密。采用NIST SP800-38D §8.2.2随机IV方式，整个96位IV都是随机字段，依赖具足够安全强度、独立初始化的随机源，不持久保存／重放随机生成器状态；准确JDK／provider、熵来源及重启行为仍待验证，SecureRandom类名不等于NIST／FIPS认证。§8.3规定同一密钥跨所有实例及IV长度的认证加密调用总量不得超过2^32，失败后再次实际加密也在此总量内，解密不计入。此为使用量边界，本方案不建立历史nonce或累计计数，不能声称自动强制该上限、证明历史唯一性或保证随机nonce绝对不碰撞。当前限定上述低频用途；未来扩展用途或大量加密调用前必须重新评估，不能直接沿用。单一master仍只供本机单一活动秘密存储使用，不复制为并行可写实例；已知备份恢复沿原灾后控制处理，不再要求nonce历史证明。

### 2.3 可靠写入与原操作接续

沿用唯一FileLock owner内仅凭据文件I/O的进程内互斥，串行处理文件创建／查原记录／删除；它始终在REAL门、limiter和业务DB锁之外，释放后才进入原Account事务，锁内不调用业务／网络。不增加nonce专用锁或第二套事务。

新凭据使用新credentialRef／revision的不可变记录，K2永不原位覆盖有效K1。同目录以CREATE_NEW和正确权限创建随机临时文件，完整写入后`FileChannel.force(true)`，校验全长／格式，再以经验证的原子发布及父目录持久化使目标可靠可见；仅此后报告文件已可靠保存并提交DB STAGED引用。禁止退为truncate／copy覆盖。master初始化只向尚不存在的目标发布，若目标出现则查原结果，不能覆盖。

`Files.move(ATOMIC_MOVE)`不等于跨平台已验证的覆盖／断电持久化；`force(true)`也不自动保证父目录持久化。准确OS／文件系统／Java实现必须证明原子发布、已有目标处理、目录同步和无链接替换；不支持或未验证时明确`SECRET_STORAGE_UNVERIFIED`，禁止保存／使用私有凭据。写满磁盘、权限拒绝、半写、同步失败或发布结果未知，保留旧有效版本及候选，不能启用半文件；原操作在存储互斥下核准确目标／临时文件及原操作关联，未知不另造身份。相关Java语义见[Files](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html)、[FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html)；本稿没有执行文件测试。

原stageOperationId沿既有操作上下文、Account原operation／receipt／凭据引用元数据及现有密文头关联稳定credentialRef／revision，不依赖独立nonce记录。首次调用固定原身份；重试先核原结果及完整认证的原文件，不再次分配身份。文件可靠而DB尚未证时，可在上述文件互斥内按既有头中的原stageOperationId定位候选，完整认证及准确store／env／原操作绑定均通过才作为原记录；损坏头或多个冲突候选不作成功证明。原映射或完整原文件无法核定则保持原操作未明，不能补造ref、提前写STAGED或新增持久预留阶段。敏感POST绕过普通“完整业务payload入库”编码器，API Key和Secret只在受保护body及短生命周期内存中出现；DB只存引用、修订和非秘密语义摘要。相同operation同内容须由受信本地适配器在门外解密准确原记录并在短期内存常数时间比较；不能用前端明文hash作证明或覆盖原文件。文件不存在且原结果未知时，先封闭原调用并核原操作；无法证明重新输入与原敏感内容相同时，不能复用原operation接收新payload。原操作可靠核定终结后，才可由本人明确发起新的准备操作，旧引用及结果保留；未知尚未封闭时不换身份。不能持久缓存明文用于重放。文件与DB不是一个事务：文件已存／DB ACK丢失，按原stageOperation及原DB排他＋新RC核完整STAGED结果；无引用且原操作可靠结束才清孤儿，不得仅因看见文件便自动激活。

### 2.4 自动解锁、明文与备份

程序启动自动读取master.key并解密当前有效引用以核秘密来源，不需要密码、桌面会话或OS提示；启动探测完成即尽力清理临时材料。每次新的私有调用在N1门外重新取准确revision的短期材料，资格仍按§4重验；不无限缓存明文或把解密成功当长期许可。自动取得Secret不恢复本人停止、资金保护、未知原单或灾后禁写，未完成原运行检查不能交接真实动作。

| 环节 | 必须保持的约束 |
| --- | --- |
| 输入与查询 | 同源、已配对、CSRF保护的原账户POST；浏览器不回显、不放URL／localStorage／表单持久恢复。已有ref只指后端管理的准确记录，不接受任意文件路径 |
| 明文生命周期 | 完整API Key、Secret及master.key只在必要短期内存使用；尽力清零可变buffer并释放引用，禁止通用toString／异常序列化／SSE。关闭含秘密堆转储／core、HTTP wire日志和body采样，不承诺JVM物理零拷贝或可靠擦除 |
| 普通记录 | Git、Docker镜像、普通配置／业务DB、日志、HTTP追踪、错误、接口响应及诊断导出均不得保存明文Secret或master.key；签名／完整已签URL同样禁止，正式事实只用opaque引用解释 |
| 敏感备份 | 普通DB备份仅引用／验证历史，不含秘密。本人若保留可自动解锁备份，master.key、对应密文及必要的原身份／业务记录作为同一敏感资产集合保护，不宣称密钥分离；本批不创建备份 |
| 缺损与恢复 | 缺key、错key、认证失败、权限不足或文件不可证时，新取用拒绝并保留历史；本人重新输入只恢复秘密来源，不重建／清空资金和订单。旧ACTIVE及解密成功不解除灾后只读，备份也不重获旧Permit |

<a id="capabilities"></a>
## 3. 身份与最小能力依据

Account按[身份规则](../modules/ACCOUNT.md#binding)验证env＋UID及准确主／子账户归属。一个Key可读不证明它属于预期账户或能TRADE；`account.canTrade`、Key权限、账户／symbol限制、有效过滤器、费率／折扣资产和所选STP／ONLY_NEW分别保存来源及修订。QSP需要必要READ及TRADE，不需要提现／转账能力，不提供设置外部权限或资产转移接口。本人在交易所收紧Key权限／可用IP限制，应用不能代改。

公开API不能可靠显示的Key权限、提现／转账关闭状态或主／子账户归属，由本人在交易所准确账户／Key设置页核验，保存非秘密的来源描述、日期、准确Key引用及确认；不能填一个“已检查”替代可见矛盾。无法证实必要能力则`CAPABILITY_UNPROVEN`；存在多余高危权限提示在交易所收紧后重新验证，不把READ成功当满足最小权限。任何矛盾以更严格当前限制生效，不做真实试单／试撤校验。

证据分层贯穿API与页面：`OFFICIAL_DOCUMENTED`表示官方机制存在；`QSP_CONFIRMED_CHOICE`表示现行产品已选择的订单、费用及保护规则；`ACCOUNT_UNVERIFIED`表示准确账户／环境未核；`IMPLEMENTATION_UNVERIFIED`表示本机实现／依赖／故障尚未验证。本次本地加密与自动解锁的技术选择已由Human明确同意；具体r02技术合同已按页首准确提交获Human文档PASS，不把文档批准写成实现验证或P2阶段验收。

<a id="interlock"></a>
## 4. 原N1门与凭据生效

完整N1以[Trading§3](../modules/TRADING.md#dispatch)及[统一锁序](PERSISTENCE.md#p202-locks)为准，正文不改。保留终生同inode OS FileLock、同一公平REAL_WRITE_INTERLOCK、原request唯一持久claim及只在已知原COMMIT成功普通调用栈内生成的不可序列化OneShotPermit；重启／查询claim不产生Permit，既定H不可撤回。

Account凭据激活／停用、身份冲突、权限失效、相关证据／限制变更在同门和既有`operation→必要Strategy scope/catalog→Account→Trading→Portfolio`顺序生效。先收齐锁集合；无需后层时不取，绝不从T/P锁回头新取Account锁；Security不增会反调业务的另一锁层。本地文件I/O／解密、网络验证和等待均在门外，门内只短本地校验／可靠修改。

| 并发时刻 | 必须发生的结果 |
| --- | --- |
| 取Secret后、尚未H，K1被停用或绑定变 | 缓存材料绑定K1/revision/account/env，最终H前重验当前头，旧worker拒新H。已claim不授旧引用特权；查询／重新取Secret也不能复活原Permit |
| 停用可靠先生效 | 之后K1新私有读提交及新H均拒；本地旧观察可继续处理。停用的作用域／结果可见，不把浏览器隐藏按钮当生效 |
| H先发生，停用后网络才写出 | 保留准确原请求可能已发责任，不能声称已撤回。只允许已经H的固定原payload按原路径完成；不得换K2重签、过期重签、重送。终止旧JVM可终止其尚未完成的本地路径，仍不能撤回已入网络／交易所的请求 |
| 停用／切换COMMIT未知 | 相关域保护保留，原operation锁后新READ COMMITTED核引用头和receipt；不猜新Key激活或旧Key仍可用，不先释放保护再核。独立可靠事实处理不被无关域牵连 |
| 身份不明／隔离／灾后 | 发单和撤单都不能新H；“人工”“紧急”“新Key”“恢复按钮”不能绕过既有限制 |

私有读取同样有短READ_HANDOFF：门外取得秘密／完成必要准备，原REAL门内按既定Account头核当前引用，再在DB锁释放后按REAL→limiter核源约束／扣预算并固定签名GET交给只读适配器，网络等待门外。停用先则新读取交接0，读已交接则原响应仍可回来；不把只读交接称写H或赋予claim／Permit，合法读取重试仍逐次核与计预算。STAGED接入验证检查本人原验证operation、准确引用／revision、预期env及未停用，不要求尚未取得的身份／READ证明；日常读检查已证身份／绑定／READ。所有结果仍按取得时来源归属，准确同账户迟到成交必须交原事实链，不刷新新Key权限。

外部文件权限改变、损坏或删除不参加REAL门，也不会收回已交给JVM的字节；新取用失败立即拒，已观察故障通过Account原门发布相关限制后阻新H／READ_HANDOFF。不能承诺外部文件刚变化便撤回尚未观测的短期材料或已H请求；本人在应用内停用仍严格按上表可靠生效边界处理。

取用Secret及本地自动解密在门外；H前用已准备的准确revision材料、当前时间证据形成准确原请求的签名／timestamp，最终本地前提核定并跨H。若等待门期间时钟或凭据失效，拒交接，不持锁等网络或文件I/O。H后不得因为recvWindow、网络错误或停用而重签重发；原超时未知按Trading原身份查询，Account仅提供读取和事实。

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
| 准备新Secret K2 | 原stageOperation关联稳定ref/revision→可靠加密文件→DB STAGED引用；文件存在不表示ACTIVE。文件未知按§2.3查原身份，DB未知按原operation锁核；可证无引用且原操作结束才清孤儿，不覆盖K1或自动激活 |
| 验证K2 | 门外限量只读核env／UID／能力；错误账户／权限不足保留原仍可信K1及其限制，K2不接管资金历史。K1已被本人停用则不因K2失败恢复它 |
| 生效切换 | 本人确认准确验证摘要及expected revisions；同原N1门及Account头原子切activeRef／credentialRevision／bindingRevision，旧引用不再获新资格。已知COMMIT成功才允许新使用；未知保持受影响域保护，原键核定，不做双活或猜回退 |
| 原请求接续 | 原request固定账户和当时credential证据，已H的K1准确请求不重签；K2用于其同账户原身份查询及未来独立合格请求，不能重发旧request。K1/K2历史引用长期保留，无秘密副本 |
| 本人停用K1/K2 | 即使仍有单也允许。先在门内可靠撤新使用资格，外单与已H责任仍显示；本地停用不是交易所吊销或撤单。失去READ则明示无法核查，等待可信同账户来源 |
| 删除秘密 | 停用已证后，先封闭该ref旧stage／重试发布路径并等待原文件I/O结束，再在门外存储互斥下删准确受控路径的加密文件，并核父目录持久化；DB历史引用保留。失败／ACK丢失维持DISABLED＋DELETE_PENDING/UNKNOWN，按原删除operation核准确ref/revision、文件身份及迟到路径；已证缺失才能补可靠结果，DISABLED／删除完成ref不得由原stage重放重建，不因查到文件复活资格 |
| 归档／解除绑定 | 沿Account无未完资金／尾量／未知责任条件；保留原引用、订单、资金、本人授权和解释，归档不是删除账目。秘密删除可独立进行，不被未清账阻挡 |
| 普通重启／旧备份 | 普通重启自动解密但仍核原Account／Trading运行条件；缺损key或密文受限，不生成新key覆盖。旧DB恢复即使K1 ACTIVE且能解密也不复活许可；灾后只读、来源补齐、准确凭据重验和本人恢复条件全部成立才恢复对应使用，停用历史不证不沿用 |

文件发布的迟到封闭仅接续原operation与DISABLED事实：删除阶段在同存储互斥内先安装该ref只收紧的禁止发布标记，等待正在执行的文件工作退出后再删；包括已获旧资格但尚未进入I/O的暂停／排队调用，均在临发布时核该标记，不能用早先快照绕过；封闭未证保持DELETE_UNKNOWN，不报告删除成功。标记不授予任何业务权限，进程重启先从可信DB恢复原操作终结／DISABLED及deleteOutcome；DB未知则不启用对应文件发布。DB读取与REAL门都在存储互斥外，不因文件删除倒取业务锁。可靠缺失必须核准确存储根、ref/revision及上述封闭，权限拒绝或错误路径不能当删除成功。

删除成功仅证明当前指定加密文件已不可再取，不承诺JVM／SSD／旧备份安全擦除，更不表示交易所吊销。master.key不因删除单个凭据而更换。用户仍自行在交易所处理外部Key权限和吊销；应用不调用外部管理接口。本批没有生成真实密钥、写秘密文件、实际停用／删除、输入Key或查询账户。

<a id="verification"></a>
## 8. 固定验收、证据和后续责任

以下测试设计均未执行。固定离线账户`U1/ENV-T`、binding B1 r1、K1 active／K2 staged、原request Q1及N1原claim；不使用实际Key。真实PostgreSQL Testcontainers用于DB唯一性、锁及COMMIT未知；本地秘密文件／交易所／浏览器／HTTP均先用离线替身和故障注入，OS行为另在获准工程环境验证。N4实际账户另需明确授权。

| 编号与固定故障顺序 | 应见结果／禁止结果／测试责任 |
| --- | --- |
| SEC-01a 初始化／重启 | 安全新空目录初始化产生唯一32字节master；并发／重复／残留不覆盖。正常重启自动解密K1且无需密码／OS提示，临时材料用后释放；文件系统／Java离线验收 |
| SEC-01b 损坏／缺失 | 分别改密文、tag、nonce、AAD身份、长度及版本，或缺master／错长度／错key；认证失败释放明文0，新key生成0，旧文件覆盖0，历史责任保持；密码学向量及文件故障 |
| SEC-01c 权限／路径 | 0700／0600或准确用户ACL、安全祖先／句柄均验；共享可写、错误ACL、符号链接／reparse及检查后替换拒保存／取用。来源故障已在原门生效后新H0；未观测外部变化不承诺撤回旧材料；OS验收 |
| SEC-01d nonce | 每次实际新增／更换凭据从SecureRandom取得新12字节输入并重新初始化Cipher，nonce随对应密文保存、解密读取同一记录值；正常重启／账户查询／签名及原成功操作查询重新加密次数0。覆盖随机源不可用／错误长度拒绝、重启后不重放随机状态；审查低频用途及2^32边界，不以采样无重复证明历史唯一性，不要求历史查重或台账恢复；离线密码学／调用契约 |
| SEC-02 准备与切换提交 | K2 temp半写／force／原子发布／目录同步各点失败，K1有效文件不覆盖，未可靠K2不STAGED；文件已存、STAGED COMMIT未知及切换前后断电均按原stageOperation和DB锁核唯一结果，K2生效头最多1，无双活；Account真实DB＋文件故障替身，含不支持原子替换平台拒用 |
| SEC-03 同账户与错账户 | K2=U1保留原资金／订单各1份；K3=U2或不同env不能切换，原B1不继承U2余额；READ成功但TRADE未知写0，无试单；K2验证失败不破坏可信K1，已停用K1不自动恢复；Account／适配契约 |
| SEC-04 停用竞态 | Q1已取K1／claim但暂停在H前，停用先可靠→恢复worker新H=0；另一分支Q1已H再停用→保留可能已发，总原请求最多1，绝不重签／重送或声称撤回；N1线程／进程／HTTP故障实测 |
| SEC-05 旧锁与门 | 暂停旧JVM仍持FileLock，新JVM不能真实出口；门内故障未完成时停用不能虚报已生效；终止旧进程后新进程只恢复原claim核查，不领旧Permit；N1-V OS测试 |
| SEC-04R 读取停用竞态 | 日常K1准备GET暂停，停用先则READ_HANDOFF=0；已交接先则迟到原响应可存，U1可靠fill仍交付而不刷新K2权限。STAGED验证无需先有READ证据，但被停用后不能继续交接；AD＋PG并发 |
| SEC-06 删除未知 | 已停用K1，加密文件删除及目录持久化成功但DB回执丢失；查原删除operation／准确路径补结果，历史ref保留，未完订单不消失。删除失败仍DISABLED，不为查询重建秘密；暂停旧stage于发布前→停用／删除→旧stage恢复，文件重建0；DB＋文件故障 |
| SEC-07 浏览器与CSRF | 恶意Host／null或跨源Origin／缺CSRF／跨域cookie／旧session／模拟带REAL均拒，业务DB效果0、外发0；有效配对只建本机会话，不自动开交易。pairing一次消费、ACK丢失通过TTY新码恢复；离线浏览器集成 |
| SEC-08 日志与导出 | 注入带假API Key／Secret／master.key／signature的请求、异常、文件错误和HTTP重定向，Git候选／普通配置与DB payload／日志／HTTP追踪／SSE／接口响应／错误／诊断导出泄漏数0；正式操作仍可通过opaque refs解释；静态与离线故障检查 |
| SEC-09 时间／HTTP | 时钟回拨／校准过期／不确定度>250ms新H=0；过H后recvWindow失效不重签；网络超时／5xx／代理断开后自动发送重试0，原查询不变ID；infra签名向量＋HTTP故障 |
| SEC-10 来源／能力 | 已持久／可恢复429/418等待跨重启保留；仅内存响应断电不能假称已恢复期限；未知解除不刷新预算，ONLY_NEW失败不变无条件撤，STP未证不静默降级；过滤器／费修订使旧前提失效；适配替身，N4另验 |
| SEC-11 灾后与身份失效 | 旧备份K1 ACTIVE，缺配套master.key时拒取用，不造替代key覆盖旧存储；配套完整能自动解密也不复活旧停用或未知原单许可。隔离／灾后send=0/cancel=0，可靠事实继续；本人恢复仍缺授权／H／成本则拒，不从余额补造；RD-07／12恢复集成 |
| SEC-12 会话期限 | GET/SSE每5秒持续12小时不能保持敏感会话无限有效；到期需TTY重新配对，后台原授权／原单不受影响，用户命令不得绕过过期；时钟替身＋浏览器 |

N1-V唯一出口／暂停／HTTP禁重送、N2-V数值／真实DB、N2-C毛额待核、N3-V分页／核清／恢复及N4准确账户能力均保持未验证；RD-07／08／12、IRR-002～005和原SEC-04／04R／05／07／09／10／12责任不减。SEC-V由旧GNOME依赖替换为Java AES-256-GCM／随机nonce／AAD、权限ACL／安全路径、文件及目录持久化、文件与DB非原子接续、自动解锁及备份恢复，并保留配对／浏览器验证。已确认技术选择不代替实测；平台不能满足则准确范围失败关闭，需要改变使用限制或交易行为时交Human。r01历史Human PASS保持，r02凭据差异已按页首准确提交获Human文档PASS；P2-EXIT尚待独立阶段审核及Human验收。
