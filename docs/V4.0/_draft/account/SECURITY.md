# Account｜稳定账户、真实执行依据与本机安全

> P03 J08-1 DOCS_ONLY；父基线 [71b78261](https://github.com/ddqqbb/qsp/commit/71b78261ab3a31db47e484b09f82ba18d59e9121)。Human已认可J07-4及整体收口、J08前置PASS_WITH_NOTES、J08-PRE-N01～08和五批路线。本批只编制AC-02～03，原AC-01保持；未独立审核、未Human验收或工程执行，不提前编制AC-04～11。B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN保持。

## 功能目录

| 功能 | 实际入口 |
| --- | --- |
| [AC-02 稳定身份及有限真实资格验证](#ac-02) | Account内部 validateStaged / publishCapabilityEvidence；原本人验证操作 |
| [AC-03 真实执行依据及短期签名材料](#ac-03) | 候选公开 AccountExecutionApi（3方法）；仅Trading受保护调用 |

依据：[SYSTEM模块边界](../../02-SYSTEM.md#module-boundaries)、[共同顺序](../../02-SYSTEM.md#coordination)、[安全](../../02-SYSTEM.md#security)、[DATABASE](../../03-DATABASE.md#account-data)、[R10](../../05-PENDING.md#r10)、[原固定V3 ACCOUNT](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/ACCOUNT.md)、[ACCOUNT-RECONCILIATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md)、[ORDER-ECONOMICS](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md)、[TRADING](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md)。本文件为实际身份/能力及安全材料主定义；[AC-01](SOURCE.md#ac-01)仍唯一原观察可靠保存及待交；AC-04～05落实外部获取及持久预算，AC-06～07落实N3比较，AC-08～09落实秘密与绑定生命周期，AC-10～11落实混用和恢复。没有新增HTTP/SSE、主账户Key、第二真实写出口或新增第八业务模块。

<a id="ac-02"></a>

## AC-02 稳定身份及有限真实资格验证

### 1. 目的、入口及真实域

Account拥有准确稳定账户身份、绑定/凭据、能力来源及影响；不接管订单/经济/Strategy。单程序只使用本人确认的一个专属Binance Spot子账户及一套当前使用Key，R10下同账户不同USDT交易对独立活动REAL周期，共用公共BNB及必要共享资源。测试环境与生产不混用；模拟没有真实账户/凭据/公共BNB身份。Account首次验证和公共核对不要求已存在运行；无活动运行、已结束周期、公共资产及全部遗留责任仍有准确原账户，不能以任一活动runId替代。真实私有访问必须有原操作或已证合法服务工作，不因页面打开或知道opaque引用授予。

本人通过原受保护凭据验证操作进入内部validateStaged。AC-08/09负责创建可靠STAGED、本人确认激活/换钥、停用/解绑/删除操作；本批定义验证输入、有限权限、输出及证据提交，不凭验证通过自行激活。J10编制页面及HTTP；GET/HEAD/SSE/普通回执查询不触发获取、解密、核清、恢复或交易。浏览器入口适用SYSTEM现有session/Host/Origin/CSRF及原本人确认；后台内部调用依实际owner和用途，不接受浏览器构造的“已验证”结论。

<a id="account-identity"></a>

### 2. 身份与数据

| 类型/字段 | 必要合同 |
| --- | --- |
| StableAccountKey | exchange、environment、稳定accountIdentity（由准确有证UID和平台身份建立；外部UID无损字符串，不以浮点或显示昵称比较）。UID语义/命名空间、账户类型、专属子账户关系须证。不同exchange/environment/UID绝不等价。 |
| AccountScope | StableAccountKey + PUBLIC_ACCOUNT 或准确REAL scope/symbol；公共是原账户非运行范围选择器而非虚拟运行/新经济根。源/资格还含实际asset/symbol/原责任范围；不能把公共限定为活动symbol。 |
| BindingRef | bindingId、bindingRevision、StableAccountKey、生命周期、本人确认的预期账户/主子关系和范围证据引用。绑定修订独立于身份及凭据；同一账户连续身份可保留多次合法绑定历史，不因解绑再绑而重复领原资产。 |
| CredentialRef | opaque ref/revision、exchange/environment、storeId/installationId、stageOperationId、原可证认证记录引用、STAGED/当前可用/已停用等原生命周期和实际当前绑定关系。不存API Key、Secret或签名；具体状态/文件合同AC-08/09。 |
| VerificationDemand | 原本人operationId、准确staged ref/revision、预期环境/账户（首次可尚未知UID）、本人提供的非秘密关系/专属用途证据引用、原确认范围、若换钥则expectedBinding及原credential修订、有限验证工作引用；不接任意端点/参数或秘密路径。 |
| EvidencePart | 准确来源类别/端点与适配版本、原acquisitionId/真实requestStart及接收/源时点、processEpoch、绑定/凭据/范围、原无损值或可靠脱敏内容引用、来源修订、KNOWN/PARTIAL/UNKNOWN/CONFLICT/UNAVAILABLE与准确原因。每项独立判断，不以总体READY隐藏缺项。 |
| VerificationReceipt | 原操作/工作/准确staged引用、证据摘要及原可读引用、稳定身份候选/已证分量、READ/TRADE/关系/来源能力逐项状态、实际R/C/G和未解原因、验证修订、到期及原结果知识。仅为本人后续确认依据，不是资金或发送授权；不返回明文或可重建材料。 |

复用DATABASE稳定账户/绑定、凭据引用、原操作回执、来源/获取及影响对象；实际唯一约束保证同稳定身份归属及当前活动绑定/当前使用Key的原产品限制。未证账户仅以原STAGED操作及隔离来源引用保存，不分配已确认稳定账户经济或将其响应交旧账户；可靠归属成立后按原观察身份进入AC-01，不用新Key重新定义既成经济根。真实UID缺失、类型/主子关系冲突或环境不符不能猜等价；昵称/邮箱/Key尾号/ping/一条私有GET均不充分。本人从准确平台账户/Key页面提供非秘密可核证据，须可关联该准确UID/Key修订/环境及当次验证，不能仅凭点击“确认”把矛盾变成已证。未能建立可靠对应关系保ACCOUNT_UNVERIFIED。公开文档只描述候选能力。

<a id="staged-validation"></a>

### 3. 有限验证和原提交

1. 在原操作排他下先核本人授权、原稳定operationId与完整非秘密语义、精确STAGED引用、预期环境、该操作未终结/停用/封闭；同键同内容先查原可靠回执，不重做验证、不重新发布文件；异内容/错引用拒绝。秘密同内容核验沿原安全记录，不用客户端hash代替。结果未知按共同原操作规则查完整集合，不能换键猜成功。
2. 门外由Account受保护内部取用准确版本短期材料（AC-08文件安全及认证规则保持）；首次有限验证不循环要求已经ACTIVE或已证READ/UID。仅在本人原验证操作允许的只读候选范围内取证，不能一般私有读、任意查询、试单/试撤或调用真实交易适配。普通后台读取须已证当前身份、READ和合法原work。两种读都在原REAL门内短核准确引用/修订、未停用、来源等待及实际预算，固定原READ_HANDOFF与acquisitionId，门外网络；不创建Claim/Permit或发送H。STAGED只允许该有限验证，不能将新旧Key各自启动独立普通work；沿同一原账户/预期绑定工作和实际共享IP预算，未知UID不据此增加可用额度。AC-04～05负责持久原work实际组织；本批不另设验证调度器。
3. 核实际响应与原合法交接、准确环境/版本/实际身份及范围。身份、专属关系、Key READ、Key TRADE、account.canTrade/SPOT、禁止额外权限、适用交易/取消规则、真实来源能力、各资产free/locked等逐项记录。初始读取必要USDT、实际相关基础资产、公共BNB、外单及旧责任；未知资产/范围保G，不能只扫活动symbol。读取次数/时间/预算沿AC-04～05原V3有界限制，不要求一次验证工作证明所有历史。已证独立事实可保；身份未证隔离、不进入其他账户。
4. 门外解析/核完整原证据及可能影响，门内按SYSTEM顺序取必要Account资源，重新核原操作、实际引用、来源头、相关集合及身份；同一可靠提交保存原观察/权限能力证据或引用、实际修订、对应影响/限制及原结果/工作进度。对订单/Fill/费/无Fill流必须沿AC-01 T-PAGE原待交，不在本验证另建交付或绕ACK；能力证据可靠发布即使相关旧依据失效，范围变化重新准备。当前性不因落库延长，已失效观察可存历史。未经可靠提交不发布“通过”，COMMIT未知保对应范围限制，等旧事务/执行者结局及迟到路径可证封闭，新的READ COMMITTED核原结果，不能按单行存在或查无重放。失败/未齐返回原状态、原因、实际待办/可续范围；不隐式启动另一个work。
5. 验证摘要供后续原本人激活/换钥确认，须在实际切换事务重新核该准确摘要、原修订、关系、可用材料及当前性、全部活动REAL和必要遗留影响；AC-09唯一切换主定义。身份验证、解密、绑定、N3核清、Portfolio资金授权、逐运行首次START/恢复、真实动作许可各自独立。验证成功不转入USDT、不认领现有基础资产、不重复初始化BNB、不启动任何周期；来源不齐不造初始基线。仅有可证公共未分配USDT经PF-05/06及原资金授权成为运行本金；新周期初始受管基础资产为0；已有公共BNB不进运行NAV、不自动补充/划转。

### 4. 变化、旧响应与限制

| 情况 | 处理 |
| --- | --- |
| 同UID、同环境、主子关系可信的K1→K2 | 原本人确认及可靠原子切换当前凭据/权限相关修订；旧材料/依赖即时不适用。保原经济scope、公共资产及授权、原订单/clientOrderId/Fill/费用、预占/Claim、Strategy H、NAV/H_nav/风险及所有遗留责任；不重领旧Claim。不凭换钥解除原控制/未知/混用/灾后限制。 |
| 不同UID/环境或关系未知 | 不接管旧绑定，不以新身份认领旧余额或原单；身份隔离时真实发撤0。合法原账户的已存及晚到事实继续按原关系处理；必要新身份及旧范围退出须依原安全解绑规则，非本批自动迁移。 |
| 合法K1读取已越READ_HANDOFF，随后停用/换钥 | 核真实原身份及原交接后可可靠保存历史订单/Fill/费/来源事实；不刷新K2当前READ/TRADE、余额资格、来源时效、比较结论或覆盖当前能力修订。确实新外部事实立即推进必要影响；旧证据矛盾按实际影响保守限制/待核，不以旧成功清新限制。 |
| 当前Key/身份/环境/权限出现确证失效或原切换未知 | 可靠发布准确影响，立即限制相关新读/写；身份/客观禁写不可缩小时发撤0。失去READ仍可消费已存有证事实，不能凭无法查询判无责任；原在途H保可能已发。 |
| 自动解锁、普通重启、旧备份 | 不授交易许可；原processEpoch的单调时效不能复活，重取必要证据；灾后先禁真实发撤（含人工/取消），旧ACTIVE或余额相等不能解除。 |
| 局部可证无关/仅费价缺证 | 按实际依赖限制，不一概阻止独立有证原事实归并及经济分量；真实取消只核自身必要依据（AC-03），不把无关新单费/价要求套取消。 |

### 5. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-02-T01 · V-01/18/20 X-25/31 | 同UID不同environment/exchange、测试与生产、模拟裸ID | 原身份严格隔离，不转旧资产或凭据 |
| AC-02-T02 · V-18/20 X-25 | UID超安全整数、显示名/邮箱/Key尾号相同不同UID | UID无损；不能按显示值/浮点合并 |
| AC-02-T03 · V-18/20 X-25 | ping成功、私有GET成功但缺UID/关系/类型 | 独立证据；ACCOUNT_UNVERIFIED，发撤0 |
| AC-02-T04 · V-18/20 X-25 | SPOT/UID正确但主账户或关系冲突 | 不接管；不引入主账户Key |
| AC-02-T05 · V-01/08/11 X-25/28 | 首次无活动运行、公共BNB及外单/旧责任 | 公共准确非运行范围可验证，不要求run，不漏责任 |
| AC-02-T06 · V-08/11/20 X-25 | 首次验证已有USDT/基础资产/BNB、绑定确认 | 不自动授权、建仓、重复公共BNB基线或启动 |
| AC-02-T07 · V-06/11/17 X-25/28 | 新REAL周期、同symbol旧资产及遗留占用 | 初始受管基础资产0，保旧责任/原来源资格 |
| AC-02-T08 · V-18/20 X-25 | STAGED文件可靠但未ACTIVE、本人准确验证 | 只允许有限只读取证，不循环要求已有READ证明 |
| AC-02-T09 · V-05/18 X-03/31 | STAGED调用普通读、真实写、任意端点/错环境 | 拒绝；真实发撤/Claim/Permit/H为0 |
| AC-02-T10 · V-18/19 X-22/28 | 重复验证/重连/重启、旧work及同账户换Key | 复用原操作/有限工作与预算，不额外并行池 |
| AC-02-T11 · V-18/20 X-25 | READ真/TRADE假，canTrade真、权限字段缺失 | 各项独立，不因读取成功授交易资格 |
| AC-02-T12 · V-18/20 X-25 | Key允许提现/自动划转或额外真实操作、字段不明 | 不取得超原权限Key；缺证限制，不调用测试写验证 |
| AC-02-T13 · V-08/18/20 X-25 | 关系本人非秘密证据与实际UID冲突/不相关 | 不用本人确认覆盖矛盾，保准确未证 |
| AC-02-T14 · V-05/08/18 X-03/28 | STAGED读取交接前停用、交接后停用晚响应 | 前者新读0；后者只保原合法事实，不复活资格 |
| AC-02-T15 · V-08/20 X-25 | 同UID K1→K2可信、不同binding/credential修订 | 原稳定经济身份、H/NAV/订单/授权不重置 |
| AC-02-T16 · V-05/08/18 X-03/27 | 换钥后K1旧响应带权限真、旧费用或余额 | 真实原事实照存；新Key当前性不刷新 |
| AC-02-T17 · V-08/18/20 X-25 | 换Key不同UID、同UID关系未证、旧原单 | 不替换旧身份，不认领旧资产，真实出口受限 |
| AC-02-T18 · V-05/08/19 X-03/27 | 验证提交各写点失败或COMMIT未知 | 能力/影响/原结果可靠一致，未知查原键，不授资格 |
| AC-02-T19 · V-08/18/19 X-22/28 | 同operation同内容/异内容、旧原回执查询 | 复用原结果或拒绝；不重复外部读/写文件 |
| AC-02-T20 · V-08/20 X-25 | 新证据可靠提交、旧准备与新影响竞争 | 旧相关头即时失效；独立无关证据保留 |
| AC-02-T21 · V-08/18/19 X-03/27 | 切换COMMIT未知、重启、灾后旧ACTIVE | 不猜双活/回退、不以解密恢复真实许可 |
| AC-02-T22 · V-18/19 X-31 | GET/HEAD/SSE、伪造前端验证摘要、模拟 | 读业务写/私有读/解密0；拒假证据及真实模拟调用 |
| AC-02-T23 · V-08/11/20 X-25/28 | 验证读到跨symbol外单、无Fill流、未知归属 | AC-01保原观察/准确目标及影响，不造Fill或重复账 |
| AC-02-T24 · V-05/08/17/20 X-03/27 | 无READ但已存事实/旧H、同UID新Key可读 | 继续合法已证事实，不重发旧请求/抹旧责任 |

<a id="ac-03"></a>

## AC-03 真实执行依据及受保护短期签名材料

### 1. 最小公开合同（候选Java）

Trading经AccountExecutionApi使用下列3方法；Account不依赖Trading具体类、不反向查T/P私表、不接管实际N1出口。逻辑类型置于Account公开契约，Trading转换自身准确原身份/需求；Portfolio仍通过原AC-01及既有PF-33～37/原输入取得经济事实，不增加第六Strategy经济输入方法。以下公开仅指程序内允许依赖方向，不是浏览器、通用签名服务或远程端点。

| 方法 | 输入输出及性质 |
| --- | --- |
| readExecutionBasis(ExecutionDemand) → AccountExecutionBasis | 门外只读已可靠保存的准确账户/凭据/适用权限、真实规则/费用、资产及影响/核清引用；不解密、不联网、不写、不授许可。缺证返回分量状态；真正新获取留AC-04～05，不给此方法隐式副作用。 |
| prepareSigningMaterial(SigningDemand) → SigningPreparation | 仅TR-09受保护真实发送同一调用门外取得准确当前版本短期内存材料；不联网、不写业务、不签发Permit/Claim、不签名发送、不恢复或查询外部；准备失败返回原因/无材料。Account内部READ取用复用安全解析但不经此真实写材料入口。 |
| verifyExecutionBasis(ExecutionRecheck) → ExecutionCheck | 在Trading已持原共同保护并按Account资源顺序短核当前身份/凭据/权限/依据/实际到期；返回准确证据/不适用原因，不生成许可、不外部读、不做文件I/O。最终H前由同一原调用结合真实门保护的当前头及时钟复核；不能用先前成功结果缓存放行。 |

| 类型 | 必须字段/约束 |
| --- | --- |
| ExecutionDemand | REAL准确StableAccountKey、binding/credential期望引用修订（未知可只读查对应准确稳定账户的当前引用，不猜默认账户）、scope/symbol、动作（原新单BUY/SELL或准确单张CANCEL）、准确原责任/请求引用（准备接纳时为准确拟动作/原Candidate，不假装已存在请求）、实际side/orderType/timeInForce/条件及所需asset/symbol/规则、source/coverage/核清需求。原最终发送/撤单必须已固定准确原DispatchKey/正文。 |
| AccountExecutionBasis | 当前身份及实际绑定/凭据、能力逐项EvidencePart、余额/锁定及原观察引用、FeeEvidence、RuleEvidence、AC-01 SourceImpactBasis、N3适用结论/依赖引用（AC-06/07主定义；缺证时UNKNOWN，不伪造实现）、准确适用范围、独立当前性/未解原因/原头及最早必要期限。无秘密字段。 |
| FeeEvidence | 原符号/side、standard/special/tax及实际存在的收费类型各maker/taker/buyer/seller原无损值和单位、明确有证0/未知、实际适用条件；账户与symbol折扣开关、discountAsset、原discount字段及已验证规范语义（剩余乘数或减免率等不得猜）、真实收费币种/回退/混合、计费粒度/量化/适用版本及真实上界证据引用；公共BNB实际余额/锁定及负担依赖和Market用途证据需求，不提供预计经济权威。 |
| RuleEvidence | 当前public规则及准确账户专属filters、exchange/symbol/asset范围、交易状态/Spot允许、价格/数量/名义额及动态规则、实际订单类型/TIF、STP模式与要求、单张取消适用能力（具体条件仅原业务需要时）、必要订单计数/占用及来源引用。未知类型/适用范围不静默忽略。 |
| SigningDemand | 准确真实域、原DispatchKey及固定业务正文身份/hash辅助、动作/目标/symbol/环境、当前binding/credential及本次原调用身份；引用已有原请求/取消，不接受任意URL/任意字节签名。材料准备可在T-CLAIM前（不得要求已成功Claim形成循环）。 |
| SigningPreparation | READY仅指技术材料准备成功，或准确失败原因；成功持有短期受保护对象及非秘密关联元数据。该对象不可序列化/复制为通用DTO、不可进入持久存储/日志/浏览器/队列，不是OneShotPermit；材料仅一次固定原调用可消费，结束即废弃。 |
| ExecutionRecheck / ExecutionCheck | 准确本次实际动作、期望basis及原头/修订、真实当前processEpoch/时钟、材料非秘密绑定元数据（接纳时可无材料）、所需实际依赖；返回CURRENT或STALE/UNVERIFIED/CONFLICT/UNAVAILABLE及准确分量/原因、实际核准范围和头。CURRENT仅表示所核Account分量当时适用，不是全系统READY或H。 |

<a id="execution-evidence"></a>

### 2. 真实来源能力矩阵（官方资料候选，非实测）

2026-12-05核读官方[Spot Account REST](https://developers.binance.com/en/docs/catalog/core-trading-spot-trading/api/rest-api/account)、[Wallet Account REST](https://developers.binance.com/en/docs/catalog/core-trading-wallet/api/rest-api/account)、[Spot General REST](https://developers.binance.com/en/docs/catalog/core-trading-spot-trading/api/rest-api/general)、[Filters](https://developers.binance.com/en/docs/products/spot/filters)、[Commission FAQ](https://developers.binance.com/en/docs/products/spot/faqs/commission_faq)、[Spot Trade REST](https://developers.binance.com/en/docs/catalog/core-trading-spot-trading/api/rest-api/trade)、[Sub Account管理](https://developers.binance.com/en/docs/catalog/vip-and-institutional-sub-account/api/rest-api/account-management)、[REST安全](https://developers.binance.com/en/docs/products/spot/rest-api)。仅据公开schema定候选，不假设当前子账户已可访问或源文档无误。实际请求参数、单位、权重、数据源/时间和适用性须真实验证，J08-2统一原获取预算及来源矩阵，不在此另设请求链。

| 证据维度 | 候选来源及实际限制 |
| --- | --- |
| UID、SPOT、账户canTrade、资产free/locked、requireSelfTradePrevention | GET /api/v3/account（USER_DATA）；UID与类型是候选证据，不等主子关系；账户canWithdraw/canDeposit不是Key提款/划转权限；只返回部分资产或余额过滤时不猜未列为0。主账户管理端点不用于QSP；本人提供准确平台非秘密关系证据，未证继续B-02。 |
| Key READ/TRADE及权限范围 | GET /sapi/v1/account/apiRestrictions（USER_DATA），enableReading、enableSpotAndMarginTrading、enableWithdrawals、enableInternalTransfer、permitsUniversalTransfer等实际字段；核准确Key版本和可用性。区分组合字段与真实Spot能力，禁止借用主账户Key/提款/自动划转权限、调用其他产品写端点。若不可访问，用原V3本人准确可核非秘密证据补相应能力而非猜；证据不完整/矛盾不授资格。 |
| 当前真实费率 | GET /api/v3/account/commission（准确symbol、USER_DATA）；三类费率及折扣的真实字段及分支须证。旧account汇总commissionRates、默认VIP费率、网页费表不能证明全部收费。官方schema示例discount=0.75并描述剩余乘数，FAQ示例0.25亦按乘数演算；示例非实际优惠率，保原字段和版本，实测确认语义与量化，禁止直接假设25%减免或75%收费。折扣仅适用有证收费类别，FAQ示例仅标准费，不给特殊/税费默认同折扣。绝不以试单/试撤（含test order computeCommissionRates）取得资格。 |
| 公共与账户实际交易规则 | GET /api/v3/exchangeInfo公共规则；GET /api/v3/myFilters（准确symbol、USER_DATA）提供账户相关规则（含MAX_ASSET及exchange/symbol/asset filters）。公共filters不证明账户专属规则为空；按准确作用域取交集/全部适用规则，来源矛盾保未证，不简单覆盖或选宽值。动态价格、实际计数、共享资产占用按各owner证据核，实际规则版本与参数需证。 |
| STP及准确单撤条件 | exchangeInfo与账户STP要求、真实订单事实/权限、已验证适配语义；公开Trade说明支持某条件不代表准确账户/订单适用。R03已取消STOP/ONLY_NEW专属撤单，不因此恢复旧权限；当前R05/原合法单撤仅依自身已确认条件，不擅增默认STP、批撤/cancelReplace。 |
| HMAC/时间/端点 | SYSTEM及TR-09固定可信HTTPS、TLS、适用HMAC、准确原参数及真实时间单位；公开安全协议为候选，真实适配/代理/时钟及不可撤回边界仍待证。无备用域绕过/隐式重送。 |

费用只提供可核输入。Portfolio [PF-20](../portfolio/ECONOMICS.md#pf-20)/[PF-27](../portfolio/ECONOMICS.md#pf-27)唯一真实费项及全部可达收费情景/量化上界；Trading按TR-06/07与原PF-35/36/37核实际用途。正常买费基础资产或公共BNB，正常卖费USDT或公共BNB，混合/回退必须有证全覆盖，缺折扣/额外费/币种/支付或上界不猜零、不择最有利情景，不缩B、不另建常规USDT买费预占、BNB硬预占、自动补充/划转；实际异常费照存原事实并按PF-20处理，不将预计值变真实fee。真实成交费用历史价值使用原Market时点依据，当前BNB价格不重估历史、不进运行NAV、不双扣。Account不算P/T/S/H、收益或费用分配，不写Portfolio资金；实际支付/量价/原保护仍由原owner核。

<a id="execution-freshness"></a>

### 3. 当前性及动作合取

| 证据 | 原待验政策 |
| --- | --- |
| 余额/free/locked | 5秒 |
| 权限（实际所需READ/TRADE及账户资格） | 60秒 |
| 费率/filters | 5分钟 |

以真实外部获取requestStart的单调时钟计算年龄；候选组织为原有效期到达即失效（不延长原期限），age须可证非负且严格小于对应期限，必要最坏时间/不确定性也须在界内。原固定V3只给时限初值，严格边界为本批保守技术组织，实测前不是交易所保证。真实接收、来源业务时点、落库、刷新、重放均不重置requestStart；跨processEpoch、未知时钟、回拨映射、未来值或不可证原取证不视新鲜。新合法独立获取即使值相同可刷新对应证据身份及当前性，但不是经济实变；不能以旧Key晚响应刷新新Key。单个字段合龄不证明完整性、N3同一逻辑时点、其他分量或权限。采用独立真实取证元数据及实际最早必要到期，不新增轮询缓存平台。新鲜度到期无需等SSE/写库才禁止依赖动作。

- 新单BUY/SELL：准确REAL、活动/原动作授权、当前绑定/凭据及身份、Key实际TRADE及账户Spot能力、适用客观禁写、必要READ来源/核清/原影响、实际规则、收费/余额/锁定/公共资源的完整可信范围，及原Market/Trading/Portfolio/Strategy条件分别合取。Account结果不替代后者、N1/2/3或本人恢复；不能凭账户read成功/总RECONCILED布尔放行。
- 单张CANCEL：以原TR-11准确原单/授权/条件、真实当前取消能力、身份/凭据/客观禁写及实际必要事实为准。不得套新单Candidate TTL、买入预算、预计P或无关新单报价/收费/filters当作通用取消前提；局部未知若确实影响目标/授权/条件则保限制；身份不明/隔离/灾后/真实出口未证发撤0。已结束REAL/E05不能产生旧周期新增出口。
- 只读结果、合法外部读取、原可靠事实归并与经济应用独立；READ缺失不等TRADE或全部原责任已清，已存事实可按真实证据处理。原权限/规则/fee变化、相关新观察及未知即时失效，按实际可能影响范围限制，有证无关不连带。缺N3当前比较或AC-04实际获取接口前不得将缺口填为已证。

<a id="signing-material"></a>

### 4. 受保护材料及原唯一发送顺序

1. Trading门外准备原固定请求、AccountExecutionBasis、必要Market/经济/控制证据及真实调用资源；若缺证，只能通过后续AC-04原有界获取入口申请准确范围，不在readExecutionBasis/verifyExecutionBasis/普通GET内隐式联网。实际范围集合变化重新准备。prepareSigningMaterial只接受受保护Trading实际原调用、准确身份及原固定正文，先核当前引用/相关原状态，再门外由Account安全存储取用（AC-08原AES-256-GCM/同机master.key/认证记录、路径与权限保护）。若文件认证/路径/版本/可用性未证则不释放明文，保持相应限制；失败无降级。无通用签名URL/明文导出/第二出口，不返回给前端或Portfolio/Strategy。STAGED不得给真实写材料。
2. 实际短期材料只在同一原调用内存，绑定准确原DispatchKey、固定正文/hash辅助、账户/环境/动作/目标、binding/credential修订、真实调用上下文及适用期限/进程；仅技术取用，不生成交易许可。材料不能跨原请求、进程或调用/worker复用，不能作为可重建OneShotPermit；不持久化材料、完整签名URL、Secret、API Key或可重建签名数据。使用后/失败/过期/结束即废弃并尽力清理可变buffer，不宣称JVM物理擦除。无全局常驻明文缓存或额外秘密服务。
3. [TR-08](../trading/EXECUTION.md#tr-08)唯一OS排他/REAL_WRITE_INTERLOCK、按共同资源全序（原操作→scope/control→Account→Trading→Portfolio→原逻辑对象，门→limiter）处理。verifyExecutionBasis在Account资源位置短核准确当前身份/绑定/凭据/权限、适用来源及影响头/到期；随后按原全序核其余owner，不持后序锁倒取Account。DB写锁释放后的同一调用/共同门至H须保证相关发布不能越保护；H前最终重新检查被保护的实际当前头、材料绑定及真实当前时钟，若不能短核/证明连续边界，拒H，释放后重准备（已Claim则只能按原责任收尾，不能重新领取）。不能把预先CURRENT或材料成功缓存成令牌；无需门内网络/文件I/O、解密、等待用户/预算或大计算。若共同门无法证明与真实发布/停用先后一致，不启用真实写。
4. 只有本次原唯一Claim插入且同一调用明确知道COMMIT成功才创建原OneShotPermit；由Trading唯一适配器消费，材料不产生或恢复Permit。实际签名仅TR-09原有界CPU签名及固定已签请求，核实际HMAC/原参数、适用时钟：SYSTEM原待验60s采样、样本年龄≤60s、不确定度≤250ms、recvWindow=5000ms，不扩大期限，真实来源时效与签名时钟分别核。签名后到H仍可能到期/停用/换钥/相关新证据；最终核准与实际limiter占用/不可撤回交接真实顺序须证。不合格则废弃材料和本次Permit，明确未交接还须封闭旧迟到路径才能核原未用；不重签补发。只有H接受原固定请求后的唯一尝试在门外等待，禁止客户端/代理重试、redirect/auth replay或备用域旁路。
5. 停用/切换先生效则旧材料及旧依据不能越新READ_HANDOFF或H；原真实H先发生仍保原可能已发责任和晚响应，不能将换钥、签名失败、超时、后来的权限拒绝当作之前未受理证明。已合法读取原晚响应按AC-01保存实际历史事实，不能刷新新Key。文件外部损坏无法追溯收回已在JVM字节；新取用失败及实际可靠发布限制须阻止新不合格交接，平台真实检查竞态仍SEC待验。不以所有外部变化必能在H前被观察的假设承诺绝对实时安全。
6. 真实原回执/事实处理沿TR-09 T-RECEIPT及TR-03/04、AC-01、PF-02/03；缺证/未知按原操作、原唯一Claim及可靠迟到封闭处理，不重领/换键/盲撤。共享预算沿原SYSTEM/TR-09/AC-04～05，既不多开池也不让验证/准备绕预算，不把读交接当写H。调用身份、非秘密依据、原修订及原结果沿现有数据保存；无第二签名服务、发送任务表、资格账、永久材料记录或新恢复平台。

### 5. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-03-T01 · V-01/18/20 X-25/31 | 错REAL账户/symbol、模拟、伪造公开调用 | 拒错域；真实凭据解析/私有读/发撤/Claim/Permit/H为0 |
| AC-03-T02 · V-18/19 X-22 | readExecutionBasis、普通GET/HEAD/SSE、重复读 | 仅已存证据，网络/解密/业务写0 |
| AC-03-T03 · V-05/08/20 X-03/27 | readImpact已存、N3或新获取接缝未齐 | 返回准确缺证，不隐式联网/伪造核清或许可 |
| AC-03-T04 · V-18/20 X-25 | Key READ真TRADE假、account.canTrade真 | 权限独立，依赖真实发撤受限 |
| AC-03-T05 · V-18/20 X-25 | account.canWithdraw与Key提款字段、额外转账权限未知 | 不混同，不取得超原权限，缺证限制 |
| AC-03-T06 · V-07/20 X-24 | standard/special/tax、maker/taker及side费率缺项 | 保实际适用分量，缺证不默认0 |
| AC-03-T07 · V-07/20 X-24/26 | discount原字段0.25/0.75，语义未证/有证 | 不猜优惠方向，不对特殊/税费套标准折扣 |
| AC-03-T08 · V-06/07/20 X-24/27 | 正常/BNB/混合/回退及BNB为0、支付缺证 | PF-27全覆盖/实际支付；不缩B或自动补BNB |
| AC-03-T09 · V-07/11/20 X-24/26 | 实际费模型外、旧费价、当前公共BNB变化 | 实际原费照存，不用预计补账或重估历史/NAV |
| AC-03-T10 · V-05/20 X-03/26 | exchangeInfo合法、myFilters未知或MAX_ASSET限制更严 | 不猜账户专属空；全部适用规则核 |
| AC-03-T11 · V-05/20 X-03/27 | 未知filter类型/资产范围或公私来源冲突 | 保准确限制，不选宽值 |
| AC-03-T12 · V-05/06/20 X-03/27 | 多symbol共享计数/资产、STP要求不明 | 原公共竞争及真实STP证据；不猜默认/自动撤 |
| AC-03-T13 · V-05/20 X-03/26 | 官方支持ONLY_NEW、旧STOP规则已取消 | 不恢复STOP权限，准确当前原取消条件 |
| AC-03-T14 · V-05/20 X-03/26 | 余额4999/5000/5001ms，延迟落库/刷新 | 原5秒候选严格边界；落库/刷新不延时 |
| AC-03-T15 · V-05/20 X-03/26 | 权限59999/60000/60001ms | 当前性到期即失效，非Key存在即授权 |
| AC-03-T16 · V-05/07/20 X-03/26 | fee/filters299999/300000/300001ms及缺一项 | 各自原期限；不合格限制依赖动作 |
| AC-03-T17 · V-05/19/20 X-03/26 | requestStart未来、processEpoch变化、重放、时钟未知 | 不截负年龄或恢复旧单调时效 |
| AC-03-T18 · V-05/08/20 X-03/27 | 各项合龄但R/C/G或比较边界/影响未清 | 不用合龄代替完整性、N3或经济闭包 |
| AC-03-T19 · V-08/20 X-25 | K1旧响应到K2、新合法等值观察 | 旧不刷新新Key；新真实取证可更新对应证据而非经济实变 |
| AC-03-T20 · V-05/18/20 X-03/26 | 正确原请求门外准备材料（尚无Claim）、STAGED/错ref | 合格仅技术材料；错域拒；不循环要求已Claim |
| AC-03-T21 · V-05/18/19 X-03/08 | 文件认证/路径/版本失败、明文日志/URI/DB/前端企图 | 不放明文，不降级、不持久秘密或Permit |
| AC-03-T22 · V-05/18 X-03 | 材料跨request/hash/symbol/call/worker/进程复用 | 拒绝，不取得第二许可或通用签名 |
| AC-03-T23 · V-05/08/19 X-03/27 | 共同门前置Account短核、后序锁持有、头变化 | 按全序；不逆锁，集合变退出重取 |
| AC-03-T24 · V-05/08/20 X-03/26 | 签名前CURRENT，签名后旧依据到期/停用先于H | 最终真实核准，H为0，废材料/Permit不重领 |
| AC-03-T25 · V-05/19/20 X-03/26 | 时钟60s/越界、250ms/越界、recvWindow5000ms | 保SYSTEM/TR-09原待验时钟，不用墙钟猜 |
| AC-03-T26 · V-05/19/20 X-03/22 | 预算未知/不足、门内等待、客户端重试能力未证 | 不越H、不绕预算；无可信边界不启出口 |
| AC-03-T27 · V-05/08/18 X-03/27 | Claim COMMIT未知、材料准备成功、原Claim查回 | 不创建Permit，不重领或重签补发 |
| AC-03-T28 · V-05/08/18/20 X-03/27 | H先于停用/换钥，后续权限错/超时 | 仍原可能已发及原事实，不能倒推未受理 |
| AC-03-T29 · V-05/08/19 X-03/27 | CAS后H前崩溃、未交接/迟到路径未证 | 未知保原责任，只有实际封闭才核未用 |
| AC-03-T30 · V-05/18/20 X-03/26 | 准确合法单撤、无关新单费/报价/买预算缺 | 单撤独立核原目标/授权/客观当前能力，不套无关新单要求 |
| AC-03-T31 · V-05/17/18/20 X-03/27 | 灾后、错UID、已结束REAL/E05、仅材料解密 | 客观禁写发撤0，旧责任可靠核查继续 |
| AC-03-T32 · V-08/11/18/20 X-25/28/31 | 失READ/换钥、已存事实/无Fill流、模拟 | 原合法事实仍交付，模拟真实路径0，无资金/恢复授权 |

<a id="closure"></a>

## 本批收口及开放责任

AC-02/03新增2功能56验收（24+32）及1组3候选公开Java方法，未新增HTTP/SSE。原AC-01四方法及全部10验收、原J01～J07、P01/P02 HUMAN_PASS、原539项验收、原R01～R10、J04方案B、PF-32方案A及全部技术待验保持。实际N1真实H/PG、N2经济、N3获取比较、B-01～04/B-05、SEC、E05/F05、targetCapacity=0及P04/J09/J10均未关闭。全部验收NOT_EXECUTED。

| 原实际覆盖 | 本批承接（非替换原验收） |
| --- | --- |
| AC-01-T04、AC-01-T07、AC-01-T08、AC-01-T09、AC-01-T10；PF-05-T01、PF-05-T02、PF-05-T07、PF-05-T08 | AC-02身份/晚事实/公共范围/可靠影响，原交付、基线和旧责任保持 |
| PF-20-T04、PF-20-T07、PF-20-T08、PF-20-T09、PF-26-T11、PF-27-T05；PF-33-T01、PF-33-T07、PF-35-T05、PF-35-T06、PF-35-T07 | AC-03真实来源、当前性/全部费覆盖及作用域；不重定义经济公式、P/NAV/H |
| TR-05-T05、TR-05-T12、TR-05-T15、TR-06-T09、TR-06-T10、TR-06-T11、TR-07-T12 | 原接纳/真实量价/公共保护及依赖即时失效 |
| TR-08-T10、TR-08-T13、TR-08-T17、TR-08-T18、TR-09-T03、TR-09-T04、TR-09-T05、TR-09-T06、TR-09-T09、TR-09-T11、TR-09-T14、TR-09-T20、TR-09-T23、TR-11-T07 | AC-03公开材料与真实最终核准，唯一出口/原Claim/原时钟及准确单撤 |
| TR-12-T05、TR-12-T10、TR-12-T13、TR-12-T14、TR-12-T15、TR-12-T34 | AC-02/03不绕原work/来源获取与可靠恢复；AC-04/05补实际新获取公开调用 |
| 固定V3 AC-T01～03/12～16、SEC-A/B/C、V-18/19/20、X-25/26/27/31及N1/N2/N3 | R10实际范围和安全语义承接；原文件/DB/来源及真实联动须工程验证 |

| 编号 | 后续必须保留的实际责任 |
| --- | --- |
| J08-1-N01 | 真实稳定UID/主子关系、Key及账户权限、本人可核非秘密证据、STAGED有限READ_HANDOFF及同UID切换/旧响应/原影响；B-02保持ACCOUNT_UNVERIFIED / CONTRACT_OPEN，AC-04/05及AC-08/09落实原操作/获取/生命周期，实际真实子账户与PG故障待验。 |
| J08-1-N02 | 实际费率原字段/折扣语义/特殊税费/量化/收费情景、账户专属filters、STP及真实权限与时效；5秒/60秒/5分钟政策及到期、真实requestStart与多源边界待验，B-01/02/03、PF-27/Market和AC-06/07实际比较保持，不能以官方schema或静态夹具关闭。 |
| J08-1-N03 | AccountExecutionApi三方法实际同库owner调用、短期材料保密/文件认证、N1门内Account顺序与H前最终连续保护/时钟/预算及停用竞争，真实JVM/OS/PG/网络故障须证；AC-08/09、J09/P04及全部原技术待验保持，不新增第二出口。 |

J08-PRE-N01～08已获认可，按五批逐步落实；AC-04～05、N3公共一致本地截面、真实获取及全部后续责任仍开放。J08-1编制自检不替代独立审核/Human验收，不自动启动下一批。
