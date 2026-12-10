# Account｜稳定账户、真实执行依据与本机安全

> P03-MIG-5 正式迁入：本文为Account正式设计正文。原J01～J10批次题注、当时授权状态、自检和NOTE为历史记录，不是当前授权；已确认的J04 A-01、J09 A-01等现行规则及原安全、留存、技术待验保持，以实际功能条款、[共同设计](../../02-SYSTEM.md)、[唯一DATABASE](../../03-DATABASE.md)及[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)为准。P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`；全部工程NOT_EXECUTED。

> P03 J08-1 DOCS_ONLY；父基线 71b78261（历史出处：`ddqqbb/qsp@71b78261ab3a31db47e484b09f82ba18d59e9121`）。Human已认可J07-4及整体收口、J08前置PASS_WITH_NOTES、J08-PRE-N01～08和五批路线。本批只编制AC-02～03，原AC-01保持；未独立审核、未Human验收或工程执行，不提前编制AC-04～11。B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN保持。

> J08-4新增AC-08/09；J08-3成果、实际同步及J08-3-N01～03已获Human认可。AC-02/03原历史说明、完整功能正文及56项验收保持；本稿全部工程NOT_EXECUTED。

## 功能目录

| 功能 | 实际入口 |
| --- | --- |
| [AC-02 稳定身份及有限真实资格验证](#ac-02) | Account内部 validateStaged / publishCapabilityEvidence；原本人验证操作 |
| [AC-03 真实执行依据及短期签名材料](#ac-03) | 候选公开 AccountExecutionApi（3方法）；仅Trading受保护调用 |
| [AC-08 本机认证密文及可靠文件操作](#ac-08) | Account内部秘密存储与原stage/delete文件协议 |
| [AC-09 绑定与凭据生命周期及安全解绑](#ac-09) | 候选AccountBindingApi三方法；Account内部停用/删除 |
| [AC-12 安全状态、准确身份及原本人操作结果](#ac-12) | GET /api/account/security；GET /api/account/security/operations/{operationId} |
| [AC-13 本人凭据暂存](#ac-13) | POST /api/account/credentials/stage |
| [AC-14 本人有限验证](#ac-14) | POST /api/account/credentials/{credentialRef}/verify |
| [AC-15 本人停用](#ac-15) | POST /api/account/bindings/{bindingRef}/disable；POST /api/account/credentials/{credentialRef}/disable |
| [AC-16 本人删除本地密文](#ac-16) | POST /api/account/credentials/{credentialRef}/delete |

依据：[SYSTEM模块边界](../../02-SYSTEM.md#module-boundaries)、[共同顺序](../../02-SYSTEM.md#coordination)、[安全](../../02-SYSTEM.md#security)、[DATABASE](../../03-DATABASE.md#account-data)、[R10](../../01-INDEX.md#joint-contract-navigation)、原固定V3 ACCOUNT（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/ACCOUNT.md`；现行：[Account/SECURITY account-identity](#account-identity)、[Account/SECURITY execution-evidence](#execution-evidence)）、ACCOUNT-RECONCILIATION（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ACCOUNT-RECONCILIATION.md`；现行：[Account/SOURCE ac-04](SOURCE.md#ac-04)、[Account/RECONCILIATION ac-06](RECONCILIATION.md#ac-06)）、ORDER-ECONOMICS（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ORDER-ECONOMICS.md`；现行：[Portfolio/ECONOMICS pf-20](../portfolio/ECONOMICS.md#pf-20)、[Portfolio/ECONOMICS pf-27](../portfolio/ECONOMICS.md#pf-27)）、TRADING（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md`；现行：[Trading/EXECUTION tr-08](../trading/EXECUTION.md#tr-08)、[Trading/EXECUTION tr-09](../trading/EXECUTION.md#tr-09)）。本文件为实际身份/能力及安全材料主定义；[AC-01](SOURCE.md#ac-01)仍唯一原观察可靠保存及待交；AC-04～05落实外部获取及持久预算，AC-06～07落实N3比较，AC-08～09落实秘密与绑定生命周期，AC-10～11落实混用和恢复。没有新增HTTP/SSE、主账户Key、第二真实写出口或新增第八业务模块。

<a id="ac-02"></a>

## AC-02 稳定身份及有限真实资格验证

### 1. 目的、入口及真实域

Account拥有准确稳定账户身份、绑定/凭据、能力来源及影响；不接管订单/经济/Strategy。单程序只使用本人确认的一个专属Binance Spot子账户及一套当前使用Key，R10下同账户不同USDT交易对独立活动REAL周期，共用公共BNB及必要共享资源。测试环境与生产不混用；模拟没有真实账户/凭据/公共BNB身份。Account首次验证和公共核对不要求已存在运行；无活动运行、已结束周期、公共资产及全部遗留责任仍有准确原账户，不能以任一活动runId替代。真实私有访问必须有原操作或已证合法服务工作，不因页面打开或知道opaque引用授予。

本人通过原受保护凭据验证操作进入内部validateStaged。AC-08/09负责创建可靠STAGED、本人确认激活/换钥、停用/解绑/删除操作；本批定义验证输入、有限权限、输出及证据提交，不凭验证通过自行激活。本人页面及HTTP见 [AC-12～16本人安全入口](#security-personal-http)；GET/HEAD/SSE/普通回执查询不触发获取、解密、核清、恢复或交易。浏览器入口适用SYSTEM现有session/Host/Origin/CSRF及原本人确认；后台内部调用依实际owner和用途，不接受浏览器构造的“已验证”结论。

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

1. Trading门外准备原固定请求、AccountExecutionBasis、必要Market/经济/控制证据及真实调用资源；若缺证，只能按[AC-04实际来源范围及覆盖](SOURCE.md#ac-04)通过[AC-05原有界获取入口](SOURCE.md#ac-05)申请准确范围，不在readExecutionBasis/verifyExecutionBasis/普通GET内隐式联网。实际范围集合变化重新准备。prepareSigningMaterial只接受受保护Trading实际原调用、准确身份及原固定正文，先核当前引用/相关原状态，再门外由Account安全存储取用（AC-08原AES-256-GCM/同机master.key/认证记录、路径与权限保护）。若文件认证/路径/版本/可用性未证则不释放明文，保持相应限制；失败无降级。无通用签名URL/明文导出/第二出口，不返回给前端或Portfolio/Strategy。STAGED不得给真实写材料。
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

<a id="ac-08"></a>

## AC-08 本机认证密文、自动解锁及可靠文件操作

> J08-4 DOCS_ONLY；父基线 3054a60e（历史出处：`ddqqbb/qsp@3054a60e5086b7b8a2a7b2356a77b26f0c7ec63d`）。Human已认可J08-3成果及J08-3-N01～03并授权AC-08/09及WORKFLOW两文件。AC-02/03正文与原56验收完整保持；以下不改变原安全取舍。

依据：固定V3 ACCOUNT §3～5（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/ACCOUNT.md`；现行：[Account/SECURITY secret-store](#secret-store)、[Account/SECURITY file-publication](#file-publication)、[Account/SECURITY secret-recovery](#secret-recovery)、[Account/SECURITY binding-lifecycle](#binding-lifecycle)）、固定V3 SYSTEM（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/SYSTEM.md`；现行：[02-SYSTEM security](../../02-SYSTEM.md#security)、[02-SYSTEM retention](../../02-SYSTEM.md#retention)、[Trading/EXECUTION os-egress-lock](../trading/EXECUTION.md#os-egress-lock)）、固定V3 VERIFICATION/SEC（历史出处：`ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/VERIFICATION.md`；现行：[04-DEVELOPMENT engineering-checks](../../04-DEVELOPMENT.md#engineering-checks)、[04-DEVELOPMENT real-gate](../../04-DEVELOPMENT.md#real-gate)）、[V4 SYSTEM安全](../../02-SYSTEM.md#security)、[共同全序](../../02-SYSTEM.md#coordination)、[留存与备份](../../02-SYSTEM.md#retention)、[DATABASE Account](../../03-DATABASE.md#account-data)、[TR-08终生排他](../trading/EXECUTION.md#os-egress-lock)、[AC-02](#ac-02)/[AC-03](#ac-03)、[AC-05 READ_HANDOFF](SOURCE.md#read-handoff)、[AC-06/07](RECONCILIATION.md#ac-06)。AC-08仅定义秘密技术存储、原STAGED建立、短期取用与删除文件边界；AC-09负责本人绑定/停用/删除/安全解绑的业务生命周期。原AC-08未新增HTTP/SSE；本人命令及页面已由 [AC-12～16](#security-personal-http) 及 [TR-33/34](../trading/ACCOUNT-BINDING.md#binding-common) 落实。所有模拟真实凭据解析/秘密文件访问/Account私有读/发撤/Claim/Permit/H均0；普通GET/HEAD/SSE及原结果查询不解密、不创建主密钥、不做文件清理、业务写或取网。

<a id="secret-store"></a>

### 1. 威胁模型、实际存储及启动

原本机AES-256-GCM、同机32字节master.key、自动解锁不变。目标为本机普通用户权限范围内防意外暴露、密文篡改/错身份、文件与DB不一致及并发/崩溃。取得master和密文的root或同UID恶意进程可解密；文件权限为主要边界，不声称硬件密钥隔离、同UID完全可信或防主机完全失陷。无Keyring、云KMS、主密码、每次口令、主账户Key、自动划转/提现权限、逐nonce持久账本或第二秘密治理平台。

| 逻辑对象 | 必须表达 |
| --- | --- |
| SecretStoreIdentity | 安装installationId、稳定storeId、准确本机数据/秘密根及实际文件系统身份、格式/算法、keyId（master的SHA-256非秘密关联摘要）、当前存储可用/未知/不兼容及真实保护证据；不是稳定交易所账户。 |
| CredentialFileRef | 后端分配不可复用opaque credentialRef/revision、原stageOperationId、storeId/installationId、keyId、exchange/environment、实际认证格式/文件可靠发布引用；无Key/Secret/签名/明文hash。 |
| StageOperation | 原本人operationId及非秘密规范内容、准确新ref/revision和预期旧绑定/存储、原文件发布/DB结果知识、执行代次及封闭证据；准备中的操作引用不等STAGED凭据，不进入当前可用集合。 |
| SecretUseContext | REAL准确原用途（AC-02有限验证、AC-05普通READ、AC-03实际Trading原调用）、准确ref/修订/预期身份、实际材料关联/进程及期限；仅真实后端，短期内存，不序列化或进入持久任务。 |
| FileOutcome | 可靠发布/已认证原记录、确定未发布（须封旧路径）、PUBLISH_UNKNOWN、CORRUPT/UNAVAILABLE/SECRET_STORAGE_UNVERIFIED等实际原因，删除知识单独表达；均不是业务资格。 |

秘密独立用户数据目录在Git/源码/镜像、普通配置/日志/公开静态资源之外。固定后端路径secrets/master.key和secrets/items/<credentialRef>.enc；ref为后端生成规范单路径段（候选ASCII不可复用随机标识，允许字母数字和连字符/下划线，拒点段/分隔符/绝对路径/编码绕过），客户端只传opaque引用，不接受任意文件路径或导出秘密。当前普通用户拥有秘密目录0700及文件0600（Linux），其他系统须证明等效ACL和实际文件身份；创建时即限制，不先开放再chmod。不以root/管理员运行。根及实际祖先目录不能共享可写；可信目录句柄相对路径访问，拒symlink、reparse/目录替换、越界、设备/FIFO/非普通文件、可造成外部别名的硬链接及不可靠路径身份。文件权限/类型/归属及实际访问对象关联须在操作边界有证，不只检查字符串/normalize或先exists后普通打开；检测外部身份/权限变化拒新取用/发布并在共同保护内发布限制。平台无法提供等价安全机制则不启秘密存储。

文件操作共享唯一实际进程级终生FileLock（复用TR-08同机实际数据身份及real-egress.lock，不新建可替换锁目标）及一个有界进程内秘密存储互斥；实际主锁唯一、固定身份、旧JVM退出/旧路径封闭需证。竞争/只读诊断进程不得生成密钥、解密、写文件/业务或新私有交接。所有文件I/O、随机源等待、加解密/完整文件认证与存储互斥等待均在REAL门、limiter、业务数据库写锁之外；不能持文件互斥再申请REAL门/DB写锁，也不持门等待文件操作。短门仅核固定非秘密材料证据、原引用/修订及实际发布栅栏。
共同锁身份、唯一专用通道、别名打开/关闭反例及实际OS排他失效处理以[TR-08终生OS排他](../trading/EXECUTION.md#os-egress-lock)为唯一主定义；不能单凭FileLock.isValid()开放秘密使用或文件发布，不另设秘密锁文件。

启动核原安装/数据身份、DB schema/原活动及未清责任可解释性、主密钥/引用/秘密格式和当前路径/平台安全。单一活动秘密存储一把master；只在唯一合法FileLock进程已证真实新建安全空存储、无原引用/密文/未知残留、可靠原初始化身份及原授权路径时生成32字节安全随机master，可靠无覆盖发布及回读后才允许首次实际加密；初次真实配置可在首次本人暂存时完成，普通诊断/GET不创建。首次初始化以原安装/storeId及原初始化operationId固定安全根/目标及预期无旧密文/引用的证据；唯一合法执行者在门外生成候选master及keyId，释放文件互斥后在原短事务可靠登记该次预期keyId/身份/执行代次（尚不是可用master），再以准确原授权/文件准入在门外CREATE_NEW、同步、不覆盖发布、目录持久化及回读实际32字节与预期keyId，最后短事务可靠登记该原master技术可用及回执。不得持文件互斥进入DB写事务。任何阶段未知先查该原身份；已可靠登记预期keyId但未可靠发布且候选字节已丢失，不生成另一master冒充原操作；仅在真实空存储、无任何原可用/密文引用、无未知残留及旧路径可靠封闭时，明确原失败后按原首次初始化条件重新开始。若已经有主密钥（包括首次发布成功但回执未知），核该原真实文件/存储身份及原结果，不能重新生成覆盖；首次master发布、目录持久化及其身份记录未知同原操作核文件和DB，不以文件存在直接宣布初始化成功。已有旧引用/密文或未知残留且master缺失、错长度、身份不符、不可读/损坏时不自动重建或清空。确实无法恢复，仅本人明确重新配置独立新的安全空存储（旧使用/发布路径可靠封闭、仍保旧历史引用和原责任；同一时刻仅一活动存储），不得覆盖旧master/密文或重置交易经济，不能藉此换UID接管旧范围。旧备份/数据身份不明先灾后禁写，不按空库处理。自动解锁只为真实后端按需技术取用，普通重启不重复加密/轮换、不恢复本人控制或真实许可。

<a id="credential-record"></a>

### 2. 密码学及认证记录

2026-12-05核读[NIST SP 800-38D](https://csrc.nist.gov/pubs/sp/800/38/d/final)及[2026修订征询](https://csrc.nist.gov/pubs/sp/800/38/d/r1/2prd)、[Java 25 Cipher](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/javax/crypto/Cipher.html)。原正式GCM方案保持；征询不是新正式规范，不声称QSP已获FIPS认证。每次实际加密用AES/GCM/NoPadding、32字节master、全新安全随机12字节nonce、128位tag、独立重新初始化Cipher。AAD先于密文/明文输入，实际认证失败不释放任何明文。随机源/provider/算法/长度未证或失败则拒绝，不降级算法、固定/计数/时钟nonce，不自动换master。原随机IV每key实际认证加密调用总数保持2^32边界（含失败后真实重加密；解密不计，备份/复制不能创造新额度）；原低频凭据新增/换钥用途，不用于行情、订单或日志，不设逐nonce账本/计数器，不声称绝对无碰撞或自动计量历史调用。实际部署须证明原低频使用和调用量可控、熵源/提供者及复制隔离，扩用途或无法证明使用边界须先报告A/B实质取舍，不能无证继续加密。成功原操作、重启、正常读取/签名不再加密；原发布已可靠时优先原记录。

原QSPCRED1有界版本化认证记录。C类候选二进制编码如下，固定v1格式并在实施验证真实跨版本夹具；不预设已有真实文件，不用隐式平台默认字符集/对象序列化。

| 按顺序字段 | 候选精确表达 |
| --- | --- |
| magic / format / algorithm | 8字节ASCII QSPCRED1；无符号大端u16 format=1、algorithm=1（唯一AES-256-GCM配置） |
| keyId | 32原字节SHA-256(master)，仅非秘密关联，不作认证替代 |
| storeId / installationId / credentialRef | 各u16大端长度+规范严格UTF-8原字节（ref符合上述后端路径段），非空、逐项匹配可信原期望 |
| credentialRevision | 大端u64，候选支持正整数≤2^63−1，越界/非规范拒绝，不作浮点 |
| stageOperationId / exchange / environment | 各u16长度+规范严格UTF-8原字节；准确后端身份/枚举，不由文件自报决定真实域 |
| nonce / ciphertextLength | 固定12字节；大端u32字节长度，先以总记录64KiB上限和安全算术核实际边界 |
| ciphertext / tag | 恰好ciphertextLength字节，再固定16字节tag，无尾随、填充或其他内容；GCM不压缩，不允许未知格式降级解析 |

整个文件（头、密文、tag）原工程上限64KiB=65536字节；先通过有界读取检查上限、严格长度/实际总长、各字段合法性及版本，不按不可信声明分配巨型内存，不读无界流/解压。AAD为从magic到ciphertextLength末尾的原始连续字节，不以重序列化/规范化后的等价值替换；尚未知UID、可变bindingRevision/ACTIVE不入不可变AAD，取用时仍按AC-02/09实际关系/修订重核。明文只含完整API Key与Secret（各u32大端长度+原始精确UTF-8字节，无其他字段，非空且符合实际适配允许格式；不trim、大小写折叠或隐式改编码）；长度总和和记录上限验证，解密后严格解析无尾随。实际字符串/内存最小暴露，错误不回显字段内容。

解密先取得安全路径/实际文件与后端可信原引用，核完整头及预期store/keyId/installation/ref/revision/operation/环境与格式；在私有有界缓冲内完成GCM认证（候选单次doFinal，ciphertext与tag按实际provider约定合入，任何update可能产出的数据也不得外泄），仅在完整tag、全部格式及身份/内容合法后给原合法调用短期材料。错tag/AAD、截断/多余、版本错、身份错、超限/整数溢出、主密钥错均失败；不能用旧成功解密或文件名/摘要覆盖验证，不能释放任何部分明文。加密后回读独立完整认证及真实原非秘密字段；原待验长度/字节格式、provider/随机源、文件和真实平台故障测试保留。

<a id="file-publication"></a>

### 3. 文件可靠发布与原STAGED提交

Java 25 [Files.move](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html)、[SecureDirectoryStream](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/SecureDirectoryStream.html)、[FileChannel](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/channels/FileChannel.html)、Linux [fsync](https://man7.org/linux/man-pages/man2/fsync.2.html)/[rename](https://man7.org/linux/man-pages/man2/rename.2.html)核读：ATOMIC_MOVE的目标已存在行为由实现决定；文件force不替代父目录同步；安全相对目录操作取决于实际provider。候选采用有证本机目录句柄、CREATE_NEW、正确创建属性、实际可靠不覆盖原子发布（Linux可评估受支持的RENAME_NOREPLACE等价原语）及真实目录持久化/回读。只规定能力而非提前锁第三方依赖或native实现；未证不得退化为检查存在后普通move、跨卷copy、覆盖/半发布、先提交引用再补文件；真实文件系统/设备/OS/JDK故障待验。

LAB-10在当前Java25/Linux/overlay provider实测Files.move(ATOMIC_MOVE)与SecureDirectoryStream.move均可覆盖既有目标，因此二者的名称/原子属性不能证明无覆盖；排除该不合格用法。小型Linux JNI基于有证RENAME_NOREPLACE等实际原语的候选取得有限正例（独立JVM同名发布仅一胜者、既有目标字节保持、文件及目录同步并认证回读）；只保留能力条件，不锁定JNI、FFM或平台最终实现。部署路径/对象及句柄、设备持久性、密码学兼容和每key调用边界须验证；不扩大原同UID/root威胁模型。

1. 受保护本人stage命令（仅原SYSTEM Host/Origin/session/JSON/CSRF及实际本人确认），输入原stageOperationId、准确预期存储/绑定/环境、Key/Secret仅短期内存及必要非秘密关系证据。门内短事务/原操作排他及A资源核原操作结果/原非秘密规范内容、原使用/存储/文件发布权限，可靠预留本次不可复用新ref/revision及原stageOperationId和执行代次；不先提交STAGED或切当前Key。敏感正文不进入通用operation payload/hash、日志、DB、追踪或持久重放。原键已存结果先按第4节核，不能为重复点击重分配ref。原预留提交未知查原键并封旧路径，未证不得开始文件发布。
2. 释放门/DB锁后在唯一存储互斥内核合法本次文件执行者/原ref/存储身份及实际发布栅栏（第5节），取原master，在安全同目录以CREATE_NEW创建受控临时记录（临时名绑定原操作/ref/实际尝试，不接受客户端路径）；加密为新记录，完整写入并核所有实际写入、同步文件数据/必要元数据、完整认证及权限/路径、可靠不覆盖原子发布至准确目标、同步实际父目录及涉及新建目录的必要祖先发布边界，再回读目标实际身份/权限和完整认证内容。临时与正式均密文（master初始文件为原唯一例外，权限同样严格）。不可将暂存目标当active；K2新不可变文件，绝不修改K1。任何实际失败/未知保原记录与K1，不自动删除可疑文件或宣称发布；成功结果为准确原文件证据，不持锁进入DB。
3. 门外关闭文件句柄/释放存储互斥；新的短门/原操作排他/A资源、新RC核原stage操作、原ref/revision、存储/执行代次、文件证据及实际发布/删除栅栏、未停用/封闭及实际当前保护。只有完整安全发布有证且原执行路径仍合法才同一可靠DB提交STAGED引用、原认证记录引用、原stage回执及必要影响/状态；旧引用/关闭路径不得因迟到提交复活。文件与DB非同一ACID，文件存在不等STAGED/绑定成功；原STAGED不授普通READ/TRADE。验证AC-02是原独立合法操作，非GET触发，不重复stage。
4. 外层COMMIT明确成功才发布原stage回执；文件已可靠但DB失败/未知、原调用丢失按第4节处理。若暂存失败或关闭旧执行，真实旧K1合法资格仅按其原证据判断，不因K2失败默认改K1或重置全账户；无法缩小存储/身份/切换未知影响则保相应限制。DB不可用不开始新stage/新秘密发布或新私有交接。实际文件认证失败及时限制相关新取用及后续交接；已合法观察和原未清责任继续处理。

<a id="secret-recovery"></a>

### 4. 原敏感操作幂等、未知及孤儿

| 真实情况 | 处理 |
| --- | --- |
| 同原operation/非秘密内容与已认证原记录匹配 | 仅显式原命令在可信后端短期内存核完整原Key/Secret等价（候选有界常量时间比较实际字节，失败/内容不符拒），使用原回执/原文件；不重复加密或写。 |
| 同键异内容、错ref/环境/存储 | 冲突，不覆盖原文件/引用；不显示真实秘密或原差值。 |
| 原operation有可靠成功回执，但密文随后删除/损坏 | 普通结果查询仍可显示当时可靠结果及当前删除/不可用状态；带敏感payload重提不能证明同内容则NOT_PROVEN/UNKNOWN，不宣称新提交等价、不重建。 |
| 已预留原操作，文件未可靠发布 | 先封/查原文件及执行路径。只有同一合法原调用仍持准确原输入或实际原内容有证，且原未发布/迟到路径及预算有证，才按原操作合法续办；无原敏感内容证明不得接收任意新payload冒充原操作。可证原无效果且旧路径封闭后明确终结该原失败，再由本人新合法stage；不以换键逃未知。 |
| 目标文件已存在或发布未知 | 在安全原路径/真实身份下查准确认证记录及目录持久化，必要同步/回读，不能再move覆盖或再加密猜成功；未证保PUBLISH_UNKNOWN/冲突。目标认证且原操作一致才能成为原文件证据。 |
| 文件可靠，STAGED COMMIT未知 | 原操作排他、旧事务结束及新RC完整查询，核原预留/准确认证文件/引用/回执/封闭证据；可靠已成返回原结果，确定尚未成且原路径可合法接续时只登记原文件/原键，不重复加密；否则保未知，不能自行激活。 |
| 原暂存文件孤儿、缺master/错文件 | 不扫描并自动领用/重建。只在准确文件/受控路径及可靠原操作终结、无活/历史需保密文引用且全部迟到发布/DB路径已证封闭后才在原合法清理/删除流程处理；未知或无法证安全保现场。旧仍有效文件、原记录不得为腾空间删除。 |

普通结果查询只读DB原可靠回执/已知文件状态，不现场重解密、修复目录、删除孤儿或触发网络；不能用普通读取失败推断原文件消失。必要恢复属于原受保护命令/合法后端启动核定，按固定原身份有限执行，原密码学/路径未证则保SECRET_STORAGE_UNVERIFIED。原operation幂等不依赖持久明文digest/前端hash；只存必要非秘密原内容、认证记录身份/结果及安全封闭证据。原敏感内容无法再证明时，不牺牲既定不保存明文换便利。

<a id="secret-fence"></a>

### 5. 存储栅栏、短期取用与删除

复用原stage/credential实际修订、原操作结果及终生进程排他；候选为由可靠DB状态派生的进程内有界不可变文件准入头（仅在用ref/未决原操作及实际代次，终结后释放非必要内存，原不可复用身份和关闭证据可靠保留），非新持久任务/租约平台。唯一权威为该头的实际原子发布位置，发布者沿原共同短门串行；文件worker不取共同门，在原存储互斥内核实际当前头及准确原准入/代次，再执行有限文件I/O。拒绝跨锁序：短门不取得、不等待存储互斥；存储互斥中不取REAL/业务DB锁。实际JVM并发及故障证据待验。
**INC-01：先失效，再精确发布。** 文件执行路径不取共同业务门。启用任何相关文件执行路径前，必须建立上述原子发布位置及预先构造、长期保有的拒绝状态，启动/缺头默认拒绝；证明基础失效原语在受支持的正常执行故障模型内是实际无分配、非阻塞、无可失败的业务准备或回调的原子替换。轻量候选是原准入头的单一原子引用，直接以预置拒绝对象替换当前头（如等价的有证原子交换）；不是独立第二锁、第二准入账本或新的持久代次。具体JVM原语及可见性须D类证明，不能仅凭API名宣称可靠。未证该基础能力不得启动相关文件执行；运行中基础能力受损，实际执行域必须失效安全停止，不能在不能证明已失效时继续调度或以捕获异常、仅拒停用调用、仅持共同门或超时冒称旧路径已关闭。基础失效不能完成而旧worker仍可能继续的可恢复失败形态不合格；进程故障须以实际停止/原终生锁及旧路径封闭证据处理，不以发出停止请求证明新I/O为0，不因此授另一进程写资格。

- **写侧实际顺序**：原授权停用/删除关联停用的准确身份与适用保护核定后，在原共同短门内，先实际原子失效受影响旧OPEN，早于任何可能失败的精确DENY构造、成员枚举/发布及停用COMMIT尝试。已能无分配可靠使用适合当前头的准确范围拒绝替换值时优先该值；不能可靠取得准确范围、完整成员或当前头匹配时，直接使用预置的整个实际秘密存储拒绝状态作为保守退路（不临时构造另一失败路径）。不能先构造新头、失败后只报告拒绝而让旧OPEN仍有效。保守扩大仅限制实际文件执行准入，不撤无证相关K1持久资格、不变更其绑定、原业务控制或原责任；有证无关分量按原合法边界继续或在精确限制可靠发布后恢复。成功失效后才能准备/发布有证精确禁止头，继而尝试原停用COMMIT；精确头构造、替换、提交、回滚或结果未知均不能自动撤销该已建立的拒绝。无可靠失效不得走依赖封口的后续成功路径。拒绝头不是停用可靠成立或删除许可，不假报停用成功，沿原键核实际结果及封闭依据。
- **读侧实际准入**：所有秘密文件执行入口（master初始化/取用、stage、验证材料读取、认证回读、恢复和清理/删除的实际文件阶段）共用该位置及原存储互斥。持互斥核准确原操作/用途、store/ref/revision、预先固定执行代次、实际允许的文件阶段及原安全条件；在任何新的有保护文件工作前，以对同一权威位置的最后原子读取作为成功准入的线性化点：该读取必须仍为本次核过的合法、不可变、未失效当前头，且其准确条目匹配原调用固定资格；缺失、拒绝、未知、旧头、用途/身份/代次不匹配均拒绝。候选先读并核不可变内容，再最后原子确认同一当前有效头；旧OPEN对象绝不重新装回，不能用缓存头、仅持互斥或读另一个普通标志替代。成功路径按这一读取与原子失效的实际先后区分：失效在先则尚未准入worker的新秘密读取、加密、发布等I/O为0；成功准入在先且持续持同一互斥的原有界操作可完成（即使暂停至失效后才实际进入文件调用），这属于已准入在途而非新准入，不跨互斥释放、其他阶段、重试或另一个worker复用该次准入。互斥持至该实际文件阶段结束，才能证明排空。启动核查、受控恢复或删除若须进行文件操作，只能依据原独立合法阶段发布相应准确用途的受限准入，仍过同一读侧检查，不能以维护/恢复名义绕过拒绝或恢复旧普通OPEN。
- **禁止旧路径复活**：所有实际头发布、恢复、迟到工作/回调均按原共同短门核当前实际原操作、身份、授权、影响范围、未决封口和持久执行代次。已失效的OPEN对象及受影响/未证旧条目、旧执行资格不得回装、重用或通过刷新token复活；不能仅因预置拒绝对象相同（重复拒绝）或DB回滚仍见旧状态就将之前准备的OPEN重新发布。精确限制或恢复以当时实际可靠依据重建新有效头，保已证无关合法资格，不以全存储临时拒绝自动变更K1；涉及旧路径续办须原合法授权、可靠封闭及可证新资格，仍沿原身份，禁止旧worker自行获取新代次。重启从拒绝开始，核实际原操作/未知及原封闭证据后才发布允许，不以缺内存头恢复开放。已准入I/O可能完成，但最终STAGED登记在原新RC短事务中除原准确身份、持久栅栏/代次及认证证据外，还必须核同一权威头的当前限制与本次原资格；停用失败/未知即使DB仍为旧值也不能以旧代次通过受影响或未证路径。文件完成不能授STAGED；合法续登记依原恢复合同，不重复加密、换ref或恢复旧token。
- **删除独立证明**：拒绝/失效状态不等可靠停用，不授删除。删除单独核可靠停用、原删除身份、全部实际旧路径封闭、真实在途I/O排空及同一存储互斥内不可重新发布的证明；另按原合法删除用途准入，不开放旧stage/普通取用。可靠文件缺失、真实目录同步及原删除回执分别核，不以exists=false或Future.cancel/超时宣称完成。LAB-10负控：省略最终DB栅栏可在停用后产生STAGED；未排空可在查无/登记DELETED后由旧worker重新发布同ref。INC-01另加精确DENY构造或替换失败且原OPEN未被精确替换的负控，必须由先行基础失效挡住未准入旧worker；不是原LAB-10已实测该失败路径。复用原准入头、原操作/凭据记录与回执，不新增文件任务平台、锁、公开接口或持久字段。

- 原正常取用仅真实合法调用门外，在安全实际文件对象上认证准确ref/revision，绑定原调用/用途/进程及实际修订，释放文件互斥后按AC-02/05或AC-03交接前重新短核当前资格、权限、身份、来源/时钟/预算及原保护。STAGED只本人有限READ；普通READ须已证当前引用及READ，真实写材料仅AC-03原Trading调用；材料READY不等Claim/Permit/H。不设常驻明文缓存、远程签名或通用明文接口；实际使用/失败/过期/结束尽力清理可变buffer，不跨调用复用。模拟在解析任何真实秘密路径/引用前拒绝真实分支。
- 停用/删除原前置在共同短门可靠封对应使用及后续stage/文件发布（包括未提交的预留ref）；同一受保护提交关联准确原新修订/原操作与实际影响，可靠生效时在门释放前使旧准入头不可用；COMMIT未知或发布头不可靠先保禁止相关新增路径，重启从可靠状态及未知/关闭原操作恢复（不得用缺内存头默认开放）。已在文件互斥内获准的旧I/O可能继续完成，不能宣称瞬时取消；后续DB STAGED登记仍须核新可靠封口，旧执行者不得复活引用。尚未获得互斥或暂停后恢复的旧执行者必须在真实互斥内核新头/代次，旧许可不能重领。
- 删除只能在可靠停用及上述所有旧文件发布路径封闭、真实在途I/O结束的有证边界后进行。门外等待/有限恢复，不以Future.cancel、超时/旧心跳当封闭。取得同一存储互斥后再核准确原删除操作/禁止重新发布的代次、可信实际目录及目标文件身份；按原受控ref删除准确记录（不可任意路径、跟随符号链接或递归删除目录/master），同步实际父目录并在同一安全路径核可靠缺失。权限错误、错误路径、exists返回false但未证可访问、unlink/同步未知不等删除成功；保DISABLED及DELETE_PENDING/UNKNOWN。损坏文件若能证明准确受控目录内原目标及安全对象可按原本人删除，否则不猜删除其它文件。不得因tag失败自动覆盖/重建。删除不承诺SSD、JVM、旧备份安全擦除，不调用远端吊销。释放文件互斥后短门/原排他新RC核准确删除及封闭证据，保存原删除回执、历史引用及可靠缺失状态；DB结果未知查原键，不能重新stage相同ref。master不因删单凭据轮换。
- 真实先后：停用先于READ_HANDOFF/H，则旧引用/旧材料新交接0；H或合法READ_HANDOFF先发生，原责任与真实晚响应保持；不能用文件删除/Key轮换收回已交接网络或已经在JVM的字节。实际外部文件损坏无法保证每次都在H前被发现，已知故障及可靠发布限制须阻止新不合格交接；平台能力和真实门连续性未证不启真实出口。原已存事实、同账户合法晚响应照AC-01/T/P处理，不刷新新Key当前权限或新资格。

<a id="secret-exposure"></a>

### 6. 最小暴露、备份及故障

Key/Secret/master、签名及完整签名URL不进Git、镜像、普通配置/DB/operation/hash日志、HTTP trace/错误/诊断、SSE/打印、前端持久表单、URL/localStorage或任何可导出普通业务载荷；公开引用/脱敏安全原因及必要非秘密状态不回显秘密。本人输入只在原同源受保护实际命令短期内存，不自动重提敏感操作，不从响应回填；关闭包含秘密的wire/body日志和heap/core转储，实际provider/异常/HTTP客户端/监控及JVM复制边界D类实测，不能宣称物理擦除或无任何内存副本。浏览器退出/会话到期只撤浏览器资格，原合法后台事实/控制独立；新本人命令仍须有效会话与确认，不因重配自动重发原未知。

原SYSTEM维护窗口一致备份：实际后端终止、所有文件及写路径封闭、原DB/存储身份核证后，以匹配PG版本工具一致备份并收齐对应master/密文及正式文件、原引用/历史责任/安全封闭及manifest/版本/摘要/缺损，整体敏感集合受等效权限/介质保护；失败不覆盖唯一旧备份，不以缺密文备份宣称完整。备份不作在线可并发启用的第二秘密存储；克隆/恢复不得绕原FileLock/数据身份、原随机IV使用边界或灾后禁写。恢复不自动修复/clean/删库/重建主密钥，原缺文件/格式/身份/schema不兼容继续限制，合法可读诊断及已证事实保留。恢复实际可用性、权限、介质独立性及断电/文件/PG故障需实证，AC-10/11分层恢复继续落实。此节不是扩展备份功能或真实操作授权。

### 7. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-08-T01 · V-18/19 X-08/31 | 模拟携真实ref、GET/SSE/普通结果查询 | 真实秘密解析/文件访问/私有调用/业务写0 |
| AC-08-T02 · V-18/19 X-03/08 | 双JVM、竞争只读进程、锁别名/替换；同inode另通道关闭、原isValid仍true/原JVM存活而第二JVM获OS锁 | 唯一实际FileLock，竞争者无秘密写/解密/私有交接；依TR-08唯一专用通道和实际OS排他证明，受损/未知禁止新增秘密及真实出口 |
| AC-08-T03 · V-18/19 X-08 | Linux权限0700/0600、错owner/祖先共享可写 | 创建即安全、错误拒，不先开放后修 |
| AC-08-T04 · V-18/19 X-08 | 路径穿越、绝对路径、symlink/reparse、非普通/硬链接 | 可信句柄/对象核，不跟随或误删其它文件 |
| AC-08-T05 · V-18/19 X-08 | 查路径后替换目录/文件、平台无等价能力 | 拒不安全实际访问，SECRET_STORAGE_UNVERIFIED |
| AC-08-T06 · V-18/19 X-08 | 新安全空存储、有唯一锁、主密钥初次发布 | 32字节安全随机，可靠发布回读，单一master |
| AC-08-T07 · V-18/19 X-08 | 已有引用/密文、缺/错长master或残留未知 | 不自动生成或覆盖，不重建账户 |
| AC-08-T08 · V-18/19 X-08 | 初次master文件可靠但身份/回执未知 | 查原真实文件/DB，不覆盖或第二主密钥 |
| AC-08-T09 · V-18/19 X-08 | 本人新空存储、旧store历史/旧责任 | 旧路径可靠封闭，历史保留，不换账户接管 |
| AC-08-T10 · V-18/19 X-08 | 正常重启、原成功stage查询、签名取用 | 重新加密0、不自动轮换/恢复许可 |
| AC-08-T11 · V-18 X-08 | AES-256-GCM/12字节nonce/16字节tag、provider/随机失败 | 每实际加密全新随机及Cipher初始化，失败不降级 |
| AC-08-T12 · V-18/19 X-08 | 同key低频调用边界、失败重加密、备份复制 | 原2^32边界，解密不计，不声称绝对无碰撞/自动计数 |
| AC-08-T13 · V-18 X-08 | QSPCRED1合法记录、AAD精确头及各身份 | 完整认证后才释放准确材料 |
| AC-08-T14 · V-18 X-08 | 错magic/version/算法/截断/tag/尾随 | 拒绝，明文输出0 |
| AC-08-T15 · V-18 X-08 | 头ref/revision/store/install/env/stage/keyId错 | 不信文件自报，认证及期望不符拒 |
| AC-08-T16 · V-18/19 X-08 | 65536/65537字节、恶意长度/整数溢出/非法编码 | 先有界严格核长度，不巨量分配或接受截断 |
| AC-08-T17 · V-18 X-08 | provider部分输出、tag最后失败、错误明文格式 | 私有缓冲，完整认证/格式前输出0 |
| AC-08-T18 · V-18/19 X-08 | UID未知、bindingRevision/ACTIVE变化、同文件 | 不改不可变AAD，不凭解密授当前身份/权限 |
| AC-08-T19 · V-18/19 X-08 | 本人stage/原预留提交失败或未知 | 未证不发文件，不先STAGED，原键核 |
| AC-08-T20 · V-18/19 X-08 | K1有效，新K2半写/磁盘满/force失败 | 保K1，不启半文件/覆盖 |
| AC-08-T21 · V-18/19 X-08 | 目标已存在、ATOMIC_MOVE替换行为、跨卷copy；当前provider的SecureDirectoryStream.move亦替换目标、双JVM同名发布 | 仅已证不覆盖原子发布，不退化；只有实际无覆盖原子发布可用；保既有目标字节、胜者完整文件、目录同步及认证回读 |
| AC-08-T22 · V-18/19 X-08 | 文件同步成功、父目录同步/回读失败或断电 | 发布未证，不提交STAGED |
| AC-08-T23 · V-18/19 X-08 | 文件可靠后DB失败/COMMIT未知/回执丢失 | 查原文件/原ref/原操作，不自动激活/再加密 |
| AC-08-T24 · V-18/19 X-08 | 原stage同键同/异秘密、前端hash | 认证原记录短期比较；异/未证拒，不持久明文hash |
| AC-08-T25 · V-18/19 X-08 | 原成功后密文删除/损坏，重复POST及普通查询 | 历史回执可读，不能证敏感等价不重建 |
| AC-08-T26 · V-18/19 X-08 | 半写无可认证原输入、调用结束 | 不接新payload冒充旧操作；确定封闭后新本人操作 |
| AC-08-T27 · V-18/19 X-08 | 孤儿文件、旧stage执行未知/仍需引用 | 不清未证，准确终结/封闭才处理 |
| AC-08-T28 · V-05/18/19 X-03/08 | 文件互斥与REAL门/DB/limiter竞争 | 文件门外，不持互斥反取业务锁，不死锁等待 |
| AC-08-T29 · V-05/18/19 X-03/08 | 旧发布已获互斥/暂停未获，停用可靠在先；在途已准入文件完成与停用提交、故意省最终持久栅栏 | 已准入完成路径受控；旧DB登记拒，后获拒；文件完成不授STAGED，迟到DB登记必须拒旧身份/代次 |
| AC-08-T30 · V-05/18/19 X-03/08 | 禁止头发布未知/重启旧准入缓存；尝试停用COMMIT前禁止头、实际回滚/未知；旧OPEN可见、旧worker固定token但未取得最终准入；分别注入精确DENY构造失败、替换失败、停用回滚/未知后放行；对照最后原子准入读取在失效前/后、缺头及旧OPEN迟到回装 | 保拒绝并从原可靠状态恢复，不默认OPEN；禁止头先关闭且不默认重开；不冒称可靠停用、不授删除许可；失效先于可失败准备/发布；所有未准入受影响或未证旧worker新增秘密文件I/O为0，禁止恢复旧OPEN/刷新旧token；准入在先且互斥连续的有界在途可完成但最终登记仍核当前拒绝及持久栅栏；未证基础能力不启用，可靠停用和删除证据独立 |
| AC-08-T31 · V-18/19 X-08 | 先停用但旧I/O/DB路径未封闭，删除；故意省真实排空，删除后旧worker重新发布 | 不先unlink，不以超时/取消线程证封闭；反例必须检出；旧路径实际封闭且相关I/O排空才删 |
| AC-08-T32 · V-18/19 X-08 | 删除权限失败/错路径/不可确定exists/目录同步失败；可靠缺失与目录同步分别失败或未知 | DISABLED及DELETE_PENDING/UNKNOWN，不假成功；禁止头/exists=false不足；无完整可靠证据不登记删除完成 |
| AC-08-T33 · V-18/19 X-08 | 删除可靠、DB回执未知、旧stage晚到；旧stage已完成文件但最终DB栅栏拒，unlink同步后回执COMMIT未知 | 原键查完整，旧ref不重建，历史引用保；按原准确键及真实文件/目录证据核回执，禁止旧ref复活 |
| AC-08-T34 · V-18/19 X-08 | 删一个密文、SSD/旧备份/JVM副本 | 不轮换master、不宣称物理擦除/远端吊销 |
| AC-08-T35 · V-05/18/20 X-03/26 | 门外材料READY，实际停用/换钥/损坏影响先后 | 先限制则新交接0，旧合法H/读保原责任 |
| AC-08-T36 · V-18/19 X-08/31 | 日志、URL、HTTP追踪、SSE/诊断、浏览器回填、heap/core | 禁止秘密暴露；真实工具链/内存限制待验 |
| AC-08-T37 · V-18/19 X-08 | 维护备份缺master/文件/旧身份、后端未封闭 | 不宣称一致、失败不覆盖旧备份 |
| AC-08-T38 · V-05/18/19 X-03/08 | 旧备份/克隆、主密钥可解密、旧未决责任 | 先灾后禁写，不自动重建/恢复/重发 |

<a id="ac-09"></a>

## AC-09 凭据暂存/激活/换钥、停用删除及安全解绑

<a id="binding-lifecycle"></a>

### 1. 实际入口、状态及原身份

沿原固定V3 AC-A01=B，Account无独立归档状态/按钮/列表/归档命令；Strategy归档不受影响。准确稳定账户、绑定、凭据及秘密技术可用性、N3、Portfolio资金授权、逐REAL生命周期及真实动作许可各自独立。R10单公共专属Spot子账户、单当前使用Key、多交易对独立REAL，测试/生产/模拟不混。仅本人有效受保护命令确认准确目标及影响；内部仅合法后端协作，本AC-09不新增HTTP/SSE，实际页面/原操作访问按 [本人安全入口](#security-personal-http)、[AC-12～16](#ac-12) 及 [TR-33/34](../trading/ACCOUNT-BINDING.md#tr-33)。普通GET/HEAD/SSE及结果查询严格只读；不自动下单、撤单、清仓、自动划转/提现或新交易许可。

| 生命周期/知识 | 语义 |
| --- | --- |
| 原Stage准备 / STAGED | AC-08原文件已可靠及DB STAGED成立才有有限验证；验证通过不自动激活，不是当前Key。 |
| Binding ACTIVE / DISABLED / DETACHED | 当前准确绑定关系可用/已撤使用资格/已可靠安全退出；绑定状态不是资金/核清/运行控制。原历史身份及必要责任保持。 |
| Credential STAGED / CURRENT / DISABLED | CURRENT是准确当前使用指针，不保证秘密可用、READ/TRADE或任一真实动作合法。K1被替换后DISABLED，旧引用不变，不再获新交接。 |
| 文件结果 PRESENT_PROVEN / UNKNOWN / DELETE_PENDING / DELETED_PROVEN | 原准确存储结果与是否允许使用分开；删除先可靠停用，未知保持拒使用，历史ref及原安全依据仍保。 |
| 原操作结果 | APPLIED/ALREADY_APPLIED/REJECTED/STALE_INPUT/CONFLICT/RESULT_UNKNOWN等原结果知识；未知不是成功/失败，不以当前单一指针猜双活或回退。 |

候选逻辑状态/Reason复用原模型，不强制独立状态表/归档平台或任务系统。DB约束保证单一当前绑定和准确唯一使用凭据，原稳定账户身份/历史不被换Key、停用/解绑删除。原ref/revision、bindingId/revision、原operationId、原使用/文件栅栏、能力/影响及历史关系可追溯；所有原实际提交同键同完整非秘密语义复用，异内容冲突（敏感stage按AC-08特殊规则）。本人选择范围不得通过裸ID/名称/Key尾号/当前窗口替代稳定账户。绑定/凭据原历史显示与当前实际状态分开，不保存秘密。

<a id="binding-change-api"></a>

### 2. 最小正向绑定变更跨owner接缝

Account不依赖T/P/Strategy。阶段前置需要A/T/P真实公共及运行/遗留依据时由Trading原[N3内部编排](../trading/EXECUTION.md#n3-local-orchestration)组织，同库RR固定内容、锁外准备、新RC原共同资源顺序；Portfolio使用[原公共投影](../portfolio/CAPITAL.md#n3-public-basis)两方法，Account复用AC-06/07真实证据、AC-02/03身份及能力。AC-09本节主定义具体绑定命令的调用边界，Trading内部沿该接缝执行原编排（原AC-09非新增Trading公开接口/文件；现行受保护命令路由见 [Trading/ACCOUNT-BINDING tr-33](../trading/ACCOUNT-BINDING.md#tr-33)、[Trading/ACCOUNT-BINDING tr-34](../trading/ACCOUNT-BINDING.md#tr-34)），不把仅有比较方法冒充实际绑定事务。撤销使用资格的停用/删除前置不依赖成功N3，Account内部直接可靠发布客观限制。

候选单组AccountBindingApi三方法，仅Trading作为合法正向绑定/同UID换钥/解绑组织者，类型归A；不公开秘密材料给T/P/浏览器，不新增通用预览/事务平台。

| 方法 | 输入输出及约束 |
| --- | --- |
| prepareBindingChange(BindingChangeDemand) → PreparedBindingChange | 实际受保护本人变更命令门外准备准确A依据、原真实验证摘要/原文件完整认证技术证据及所需N3/原依赖（解绑不需重新取得已停用秘密），明确范围及未证原因；只用于显式命令，不由GET/普通预览/查询触发秘密取用，不联网/写业务/授许可。原已有事实可只读预览，真实缺证走AC-05独立合法work。 |
| lockBindingChange(BindingChangeRecheck) → BindingWriteCheck | T已持原共同门及原操作/scope资源，在A资源位置取得准确原账户/绑定/凭据/来源/影响及原结果保护，核当前真实原准备/验证及实际证据；同一真实新RC事务内有效，不可跨事务缓存，不取后序资源、不做文件I/O。 |
| commitBindingChange(BindingChangeCommand) → BindingChangeReceipt | T组织原共同保护、A/T/P完整实际必要锁核后在同一新RC事务提交A原绑定变更、权限/影响/执行栅栏及原操作回执；A仅写自有数据，原业务成功须外层可靠COMMIT；不再次倒取前序、不改P/T/S经济/控制/原责任。 |

| 类型 | 必须字段/约束 |
| --- | --- |
| BindingChangeDemand | 原本人operationId、动作 INITIAL_BIND / SAME_ACCOUNT_SWITCH / DETACH（已停用同账户恢复使用也是准确原验证/确认切换，不新增绕过入口）、准确原binding/credential及expected修订、拟STAGED引用/验证回执（适用时）、当前/预期稳定身份及环境、原确认摘要/实际范围、必要完整性及本人合法上下文。不同UID替换旧绑定非法。 |
| PreparedBindingChange | 固定非秘密原内容/引用、A实际身份/验证/READ/TRADE/能力/来源与影响及必要时效、实际文件认证/存储/原调用及修订证明、当前原绑定/指针/工作及需要T/P核的完整成员/实际范围；不含秘密或通用许可。 |
| BindingChangeRecheck / BindingWriteCheck | 准确原operation/expected heads/实际scope、已准备A证据及实际真实事务/前序保护；结果CURRENT/STALE_INPUT/UNKNOWN/REJECTED及真实原因，实际保护仅同一调用事务。 |
| BindingChangeCommand | 原实际准备及原本人确认、实际A锁核及T/P原完整成员/依赖短核的可证中立内容、原当前性/资源及必要终结证明；不能传浏览器“已核清=true”、任意UID/余额/释放量。 |
| BindingChangeReceipt | 原操作及准确旧/新身份/绑定与凭据修订、验证/影响范围/实际新头及保留原责任、必要文件结果/后续限制、实际回执及结果知识。内部暂定返回非可靠COMMIT，历史回执不能证明现在仍可用。 |

共用正向事务：门外固定实际确认、准确原证据及完整账户范围（所有活动REAL，含待启动/暂停/受限/结束未知，公共资产、所有必要遗留/外单及未知）；T同库只读RR以原A来源、T事实及P公共经济固定实际内容/修订和集合证据，A准备自身技术/资格和实际需要的N3结论，不在RR中解密/联网或持锁跨确认。首次STAGED取得有证稳定身份后可按准确该身份的PUBLIC_ACCOUNT固定T/P实际证据（确证空集合也是结果），不要求先存在CURRENT指针、运行或已应用公共基线；A只交已存STAGED验证/隔离证据，不冒称普通当前资格。对绑定首次/可信同UID换钥核实际身份、能力、文件技术证据、原确认及全部原影响/保留责任，允许旧订单/费用/来源未清存在，不要求先获得完整RECONCILED才能以合法新Key恢复读取（否则丢失K1造成循环）。必要本地集合/保护无法证则限制正向变更；明确源缺口作为真实限制保存，不虚构通过。DETACH须第5节额外完整清结证明。最终新RC按REAL门→原操作排他→必要scope/control→A lockBindingChange→T原责任→P verifyAccountReconciliationBasis及同层稳定资源→必要末端，核实际完整集合、头、当前性和原结果，变化退出重准备；A commitBindingChange只写A，已取得A前序资源不再倒锁。实际A/T/P持续保护及同一事务传播未证不启正向路径，不能借新接口绕旧控制。成功真实切换/解绑与原A引用/状态、相关修订/影响、原work限制/代次封口及原操作回执可靠一致；外层COMMIT后在共同保护释放前使旧材料/工作准入失效（AC-08栅栏），未知立即限制相关新交接并按原键恢复。无文件、网络、等待预算或大计算入门。

<a id="binding-switch"></a>

### 3. 暂存、首次绑定及可信同UID换钥

1. 本人stage原K2（AC-08），可靠STAGED后通过AC-02原本人验证操作有限取证（只读，准确ref/revision及环境），复用AC-05单账户work及全部共享预算。STAGED失败/身份冲突/未证主子关系保隔离及原缺口，不自动切换K1，不用主Key、提现、自动划转或test order/试撤验证；不因两Key各自启动普通私有池。验证摘要固定真实身份/关系/能力、真实获取及原当前性、原作用域及公共/运行/遗留影响。实际首次绑定及切换依据门外AC-08认证准确文件，取得当前有限证据而非旧缓存/先前成功；无明文离开A的受保护实际取用。初始未分配资产与既有占用照实展示，本人明确原绑定确认。
2. INITIAL_BIND只在没有尚需保持的原未解绑绑定（含DISABLED/未知）且准确新稳定身份/预期关系、真实必要能力有证时成立。若是曾可靠解绑的同一稳定身份，仍复用原安全历史/来源/防重，不因新bindingId把旧余额/事实重新认领；有可靠新当前基线需求按原PF-05/01、AC-06/J09，不假设首次或重复初始化。绑定确认只关联原账户和当前凭据；不从A写Portfolio基线/USDT授权、运行初始资金/策略或START。新周期初始受管base0；公共BNB不重领、不进运行NAV。
3. SAME_ACCOUNT_SWITCH仅原实际稳定exchange/environment/UID及专属关系均可信、原K1（可为已停用/删密文的历史准确引用）/原绑定及原K2验证/文件修订、真实适用权限/本人确认成立。允许同UID可信新Key为旧订单/费用/缺口恢复合法读，不要求旧Key仍可解密或旧原责任已清；新TRADE未证则不能真实发撤（按AC-02实际独立READ/TRADE和原权限限制）。同一可靠原子提交切当前指针及相关binding/credential使用/能力修订、撤旧K1使用资格并失效旧材料/旧权限及新当前性依赖、必要work/订阅实际代次及原影响和原回执。原稳定账户/公共经济/来源授权、原订单/clientOrderId/Fill/fee、全部未清责任、Claim/预占/容量/H/NAV/H_nav/风险和原控制保持；不是第二经济scope、不清G/旧work已耗或退避、不为换钥新生成交易/恢复许可。已可靠同账户历史事实及有证适用历史覆盖保留，不以旧权限/当前响应覆盖新Key。
4. 若本人欲换成不同UID/环境/实际关系冲突，拒接管旧绑定；必须先沿实际旧账户安全解绑（不能通过停用或删除秘密代替），再独立本人新绑定及原合法初始化。若旧Key已丢/停用可先STAGED验证同账户新Key恢复合法核查；缺真实能力保持B-02，不借新账户证明旧账户。新K2仍STAGED或原切换COMMIT未知不默认激活/回退；当前确实K1或K2只以原完整可靠结果为准，未知期间相关新读写受限，已合法旧观察继续。
5. 当前能力/真实许可分别按AC-03/07及原owner复核。换钥后的首次新读取/发送仍需准确当前Key、实际合法权限/工作、真实源/影响/核清及原动作全部保护；重启、自动解密、验证或切换成功均不自动恢复Strategy、NAV风险、持续混用、原未知/灾后门。旧已Claim不重领，旧H不重新签名或发送，历史及原经济锚不重置。本人恢复及J09/P04生命周期另行执行原操作。

<a id="credential-disable-delete"></a>

### 4. 停用、删除及读写竞争

本人可以停用准确绑定或准确凭据（包括STAGED及当前K1），即使有尾量、真实GTC、费用、未清遗留/未知或无法读取交易所。预览可展示各活动/公共/旧责任及真实缺证，不能以缺证阻止撤销使用资格。Account内部disableBinding/disableCredential及deleteCredential原命令，非独立归档或远端撤/吊销。

1. 可靠停用：共同REAL短门、原操作排他及必要scope/control/A资源、新RC核原准确引用/状态/原结果；原绑定停用则覆盖其当前及所有尚可使用的关联凭据/工作、待确认旧路径；单凭据停用只撤准确ref及其实际影响（当前凭据则实际普通新READ/真实发撤受限）。可靠撤销使用资格、封口相关STAGED/文件发布路径及原执行代次、发布实际账户/凭据/来源/影响新头和原回执；未知范围保护全部可能依赖REAL（包含公共及全部遗留），即使T/P清单不可得也能可靠撤销，不要求先取远端余额/完成N3/等待全部旧单。原已接纳/可能H/费用/资金/风险及原用户控制设置不删除、不自动批量暂停或结束。状态变化及影响由原A公开头让T/P/S相应最终检查拒不合格依赖，不反向改他们的状态；明确不能可靠保存停用/禁止头时先阻新相关交接并核原操作，不能给本人假成功。
   所有本节停用路径（含删除关联停用）统一先按[AC-08存储栅栏](#secret-fence)的INC-01失效顺序，先于精确禁止头构造/发布及停用COMMIT；原文件准入、恢复及最终登记不得绕过。保守文件执行拒绝与实际可靠停用、原READ_HANDOFF/H交接保护及删除许可分别核证。
2. 同一保护内线性化停用/切换与真实READ_HANDOFF/H：停用先生效旧新交接0，含人工/自动单撤；真实读先合法交接或H先发生保原责任，门外晚响应仍沿准确历史身份/旧凭据/原acquisition/原请求归并，不刷新新权限/当前性；旧私有流订阅按AC-04/05封新交接/继续接收路径，断线、未存及已合法接收事实真实处理，不以停用删除G或经济pending。原工作不能借新Key清计量；旧已Claim/已H不重领、不补发，查询失败不证未受理。实际门/limiter/文件损坏及真实平台时序必须工程验证。
3. 删除本地密文：本人准确原deleteOperationId、目标ref/revision/期望停用及原确认；如果尚未停用，先按原停用阶段可靠提交并保该原删除关联，未知先查停用结果，不跨未证停用直接unlink。停用成功并不宣称删除完成；按AC-08第5节原封口、门外等待真实在途I/O结局、准确受控文件删除、目录持久化及核缺失、新短事务保存原删除回执。仅一个原删除操作/阶段关系，不因文件失败反启旧Key；同键重读原结果，异目标拒绝；DB/文件未知分别查原完整结果。删除可独立于未清账完成，保历史ref、稳定账户/绑定历史、原订单/Fill/费/来源/授权与所有遗留；失去READ展示实际不能外查，已存有证事实照处理。删除不远端吊销/撤单、不退出资金/解绑、不安全擦除。master不随删除单凭据重建；新合法替换凭据按原新ref。
4. 停用后的同账户恢复使用须本人原合法有限验证及可信当前Key选择/确认，沿第2/3节实际正向变更；原已封/已删/待删引用绝不由旧stage或旧操作恢复，需新合法STAGED不可复用引用（即便本人重新输入相同Key材料）。在旧绑定仍DISABLED时，本人新stage及独立AC-02有限验证可按准确同账户/原预期绑定、全新操作/ref和准入代次获得仅该阶段的有限许可；不得解除旧禁用头或允许普通READ/TRADE，旧在途/预算及退避仍按AC-05核，正向切换可靠成立后才改变当前关系。不要求删除前清旧单，不允许删除后新UID接管旧责任；不把安全停用、技术恢复和真实动作权限合成READY。

<a id="safe-detach"></a>

### 5. 安全解绑（与周期结束、停用、删密文严格分离）

保固定V3原受管USDT/BTC/BNB及全部必要责任有证清结，按R10实际公共账户及多运行扩展，不重新选择业务范围。不是全账户所有无关币种清空，不因专属标签/已退出管理就忽略真实相关锁定与旧责任；已证独立非受管且不影响原受管退出/实际责任的资产不要求强制出售/转出。原公共BNB是真实共享储备，必须按原真实退出范围并核清，不能仅把其改标未分配、余额设零、停用或删除Key代替。无新增dust阈值/舍入核零/自动扫尾机制。实际退场资产/资金归属及解除由原P业务操作办理，QSP不代本人操作交易所。

| 必要证明分量 | 真实要求 |
| --- | --- |
| 身份与范围 | 准确原稳定账户/环境/绑定、全部实际相关asset/symbol、原活动/待启动/结束中/未知及公共遗留；原身份冲突/未知范围不能解绑或换新UID。 |
| 运行及原路径 | 所有依赖该绑定的活动REAL及原发送/计算/恢复/迟到写资格按R01/R10/J09可靠结束或已证无继续相关责任/出口，不能留可继续真实运行的绑定依赖；不由解绑自动结束运行、删除明细或释放生命周期资格。结束本身不证明全清，不能以无活动run或已清理摘要代替。 |
| 受管资产/资金 | 原运行所属USDT/各真实基础资产、尾量、实际未反映负担及资金分类/来源/占用真实清结；本金/盈利按PF-09合法减少（或原R10可靠结束交接并实际后续退出原受管范围），涉及原应退出资产按真实合法来源/归属核，不用内部重分类假装实际已退出。公共BNB实际退出范围、原币余额/锁定及实际未清费/负担有证；不能设无证零值。原公共未分配/非受管实际资产及来源资格仍须解释、有证不承担受管及必要责任方可独立保留，不用清空无关资产扩大产品要求。 |
| 外部及本地责任 | 原请求/Claim/H知识、活动/撤中/未知订单/取消、实际成交/费用及占用并集、跨symbol外单及遗留、原E05本人处理完成及可靠解除/安全删除条件；终态/查无、零余额、预算耗尽或未读页不证全清。尚有影响该范围的实际在途读取/未存响应或工作比较/归并迟到路径不能证明已封闭或责任已纳入时保未证；不要求等待已证无关的历史运输ACK。 |
| 来源、交付、经济与当前性 | 原AC-04/05真实R/C/G、外部同一逻辑边界、AC-06/07真实适用解绑结论、全部实际必要归属/已应用分量/原回执、未存/未知保护、必要原源/能力及真实期限；旧ACK不清新项，有证独立已应用允许原准确回执，不因无关旧历史成本/BNB等值缺证要求重算冻结成绩。 |
| 本人确认 | 准确预期作用域、原可靠核清证据/版本、实际资产退出/旧路径封闭及实际风险预览，确认后原操作可靠重核，不能用本人选择或接受全部差异消灭未知。 |

流程：本人先沿原合法各运行操作处理资产/资金、原遗留核对和必要真实手工退出；A只按AC-05合法work取得真实来源，不新增撤单/转账。T按AC-06/07原N3和公共P投影组织完整一致本地及外部同边界证据，输出准确未清责任及可否准备解绑；若无当前可用READ且必要新来源缺证，则保持DISABLED/待核，必要时同账户可信新Key恢复合法核查。停用前取得的历史证据只在实际同一身份/所需当前性、全部相关头及真实边界仍能证明适用于解绑时使用，不能凭旧Key旧时间刷新、越过原限制或推测远端未变。解绑不要求先删除密文，也不以TRADE成功作为只读退出证明；若实际来源仍不足保未证。

最终按第2节新RC同一共同资源全序，A先锁、T事实及P公共/运行完整成员/原消费及适用全部资源短核，原本人确认/实际解绑结论、实际时效、原终结/封闭、所有必要影响和原结果有证，才A commitBindingChange(DETACH)可靠保存DETACHED、撤全部该绑定新的读写使用及相关stage/工作/订阅/材料准入、原关系/修订/影响与原操作回执。不得在短门联网/再算全账户或自动执行原资金/结束/释放/删除；任何必要集合/头/未决变化先退出重新核，缺证不解绑。原历史身份及同一源/授权根、防重、Claim/订单/经济安全证据及冻结摘要不删，不因解绑建空白账户重复认领。之后可独立删除准确停用密文；无新真实写许可。实际交易所可能在核对之后变化，不宣称跨系统原子或以后永不发生新事实；迟到合法历史事实仍按原稳定账户/原责任处理，必要新影响先保护，不路由到其他UID或当前新周期。后续同账户再绑定必须核原真实遗留及来源资格，不重置身份/经济根。解绑结果未知保原可能绑定/影响及客观禁用，按原operation排他、旧事务/迟到路径封闭、新RC核完整集合，不从查无/页面刷新断言成功或允许新UID。实际恢复/生命周期及页面合同见 [Account/RECONCILIATION ac-10](RECONCILIATION.md#ac-10)、[Account/RECONCILIATION ac-11](RECONCILIATION.md#ac-11)、[Trading/LIFECYCLE tr-18](../trading/LIFECYCLE.md#tr-18)、[Trading/ACCOUNT-BINDING tr-34](../trading/ACCOUNT-BINDING.md#tr-34)；模拟隔离及工程待验保持。

### 6. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 输入/操作 | 必须结果及禁止结果 |
| --- | --- | --- |
| AC-09-T01 · V-18/20 X-25/31 | Account归档/模拟/错UID或环境、GET/SSE | 无归档，拒跨域，真实秘密/写/私有调用0 |
| AC-09-T02 · V-18/20 X-25 | 文件存在、STAGED、验证通过、CURRENT分别对照 | 独立状态，不自动激活/资金授权/许可 |
| AC-09-T03 · V-18/20 X-25 | STAGED本人验证、错原引用/无授权/重复点击 | 原AC-02有限READ及原work，不循环ACTIVE或普通读 |
| AC-09-T04 · V-18/20 X-25 | 同UID但关系/Key真实权限缺或冲突 | 缺证限制，不以成功GET/本人确认猜 |
| AC-09-T05 · V-08/20 X-25 | 首次无活动运行、已有资产和外单 | 准确公共范围及本人确认，不造run或自动授权 |
| AC-09-T06 · V-08/11/20 X-25 | 首次绑定后P基线/新周期 | 仅原PF/J09操作，受管base0，公共BNB一次 |
| AC-09-T07 · V-08/20 X-25 | 同UID可信K1→K2，旧订单/费用/风险未知 | 可保原责任切换恢复合法读，不循环要求全RECONCILED |
| AC-09-T08 · V-05/08/20 X-03/27 | 换钥原经济、Claim、订单、H/NAV/授权 | 只实际使用/权限/影响修订，不重置/重领 |
| AC-09-T09 · V-08/18/20 X-25 | 不同UID/环境新Key，旧绑定仅停用/删密文 | 拒接管，旧解绑先独立核，保历史 |
| AC-09-T10 · V-08/19 X-27 | 绑定/切换原A/T/P RR及新RC保护 | 同库、完整成员/实际锁核，无逆依赖 |
| AC-09-T11 · V-08/19 X-27 | 前序读时成员完整，后增另一REAL/遗留 | 集合变退出，不只核旧行revision |
| AC-09-T12 · V-18/20 X-25 | 原确认后验证摘要/文件/权限/真实期限失效 | 正向变更拒，重新证据/确认 |
| AC-09-T13 · V-08/19 X-27 | 切换各写点故障、外层回滚/COMMIT未知 | 原指针/影响/栅栏/回执可靠一致，未知保护 |
| AC-09-T14 · V-05/08/20 X-03/27 | K1晚读响应带真权限，K2当前 | 历史事实保存，不刷新K2资格 |
| AC-09-T15 · V-08/19/20 X-22/25 | 同账户两Key/订阅、换钥后旧G及预算 | 原共享work/已耗/退避保持，不双开池 |
| AC-09-T16 · V-05/18/20 X-03/26 | 停用先于READ_HANDOFF/H及旧材料READY | 新交接0，含人工取消 |
| AC-09-T17 · V-05/08/18 X-03/27 | H/合法读先于停用，超时或晚事实 | 原可能责任/事实保持，不重发或倒推未发 |
| AC-09-T18 · V-05/08/20 X-03/27 | 停用有GTC、尾量、遗留、来源/费用未知 | 允许撤使用资格，不要求清结或新撤单 |
| AC-09-T19 · V-05/08/19 X-03/27 | 全部活动范围清单不全、停用当前绑定 | 可靠保守限制全部可能依赖，不因缺证拒停止 |
| AC-09-T20 · V-05/18/19 X-03/27 | 停用STAGED、旧文件发布及旧DB登记竞争 | 封旧路径、迟到不得复活、原AC-08顺序 |
| AC-09-T21 · V-05/08/19 X-03/27 | 停用COMMIT未知、无法保存影响、普通查询 | 先限制、查原键，GET不恢复，不假已停用 |
| AC-09-T22 · V-18/19 X-08 | 本地删除尚有旧未清账/尾量 | 先可靠停用、封路径，允许删秘密但保责任 |
| AC-09-T23 · V-18/19 X-08 | 停用后删除I/O未知/原删除回执未知 | DISABLED及删除待核，原身份查，不复活 |
| AC-09-T24 · V-18/20 X-25 | 本地密文已删、外部Key未吊销 | 不宣称远端吊销/订单已撤/资产退出 |
| AC-09-T25 · V-05/18/20 X-03/25 | 旧已封ref/同Key重输入、本人恢复使用 | 新合法STAGED及原可信确认，不重启旧ref |
| AC-09-T26 · V-05/08/18/20 X-03/27 | 解密/换钥/重新核清、旧风险/混用/灾后 | 不自动解除独立保护或恢复真实许可 |
| AC-09-T27 · V-08/11/17/20 X-25/28 | 多交易对活动/待启动/结束未知、仅当前窗口空 | 全部实际绑定依赖核，不用一scope判解绑 |
| AC-09-T28 · V-08/11/17 X-25/28 | 所属USDT/本金/盈利、实际base尾量/未反映负担 | 原合法减少/退出及责任核清，不用改分类或舍入零 |
| AC-09-T29 · V-07/08/11/20 X-25/31 | 公共BNB非零/锁定/费未知、无活动运行 | 原真实储备退出及核清，不因结束/标未分配放行 |
| AC-09-T30 · V-08/20 X-25 | 有证无关其他资产与未知共享外单 | 独立无关不要求清空，相关/未知范围阻解绑 |
| AC-09-T31 · V-05/08/17/20 X-03/27 | 无orderId未知H、撤中Fill、终态费用未齐 | 不以查无/终态/停用证明全部清结 |
| AC-09-T32 · V-08/17/20 X-25/27 | E05遗留终态、未本人确认或未可靠解除 | 不借N3/解绑自动删待办或释放额度 |
| AC-09-T33 · V-08/20 X-25/27 | C全但逻辑边界未证/新pending/旧ACK | 不能发布解绑资格，原真实证据保留 |
| AC-09-T34 · V-08/20 X-25/26 | 停用后无READ、旧结论到期、同UID新Key | 缺证不解绑；合法恢复读取不授写 |
| AC-09-T35 · V-08/17/19 X-27 | 真实全部必要清结、本人确认、新RC核 | 可靠DETACHED及封口，不自动删文件/结束/移资 |
| AC-09-T36 · V-08/17/19 X-27 | 解绑COMMIT未知、新UID绑定企图 | 保相关禁用/原结果未知，查原键不并行绑定 |
| AC-09-T37 · V-08/11/17/20 X-25/28 | 解绑后迟到旧事实、同UID再绑/不同UID新绑定 | 原身份与历史、防重及来源保持，不重复认领/混归 |
| AC-09-T38 · V-05/08/18/19 X-03/31 | 本人停用/删除/解绑、重启、会话退出、模拟 | 不自动发撤/划转/恢复，已证合法事实继续，模拟真实调用0 |

<a id="j08-4-closure"></a>

## J08-4 本批收口及开放责任

AC-08/09新增2功能76验收（38+38），新增AccountBindingApi一组3候选公开Java方法；无新HTTP/SSE、Trading/Portfolio新增组或第六Strategy输入方法。原AC-02/03全部正文、56验收/AccountExecutionApi三方法保持，原AC-01/04～07及全部其它功能/验收保持。P03累计64功能1188验收/18候选HTTP/9组38候选公开Java方法；Account 9功能288验收。全部NOT_EXECUTED。

| 原实际覆盖（保持不替换） | 本批承接 |
| --- | --- |
| AC-02-T01、AC-02-T04、AC-02-T05、AC-02-T08、AC-02-T09、AC-02-T10、AC-02-T12、AC-02-T14、AC-02-T15、AC-02-T16、AC-02-T17、AC-02-T18、AC-02-T19、AC-02-T21、AC-02-T22、AC-02-T24 | 真实身份/有限验证/可信同UID、原操作与未知、隔离及晚事实 |
| AC-03-T01、AC-03-T02、AC-03-T17、AC-03-T19、AC-03-T20、AC-03-T21、AC-03-T22、AC-03-T23、AC-03-T24、AC-03-T27、AC-03-T28、AC-03-T31、AC-03-T32 | 原真实执行、短期材料/权限/时效及唯一H保护 |
| AC-01-T08、AC-01-T09、AC-04-T01、AC-04-T05、AC-04-T27、AC-05-T17、AC-05-T22、AC-05-T23、AC-05-T25、AC-05-T26、AC-05-T32、AC-05-T33、AC-05-T35、AC-05-T36 | 原观察/流缺口、读取交接/旧work/预算及原恢复 |
| AC-06-T01、AC-06-T02、AC-06-T11、AC-06-T12、AC-06-T33、AC-06-T34、AC-07-T02、AC-07-T03、AC-07-T07、AC-07-T35、AC-07-T37、AC-07-T40 | 一致公共截面、原成员/可靠当前性、E05及解绑实际依据 |
| TR-05-T05、TR-08-T01、TR-08-T02、TR-08-T08、TR-08-T10、TR-08-T17、TR-08-T21、TR-09-T03、TR-12-T05、TR-12-T14、TR-01-T07、TR-03-T04、TR-14-T01 | 终生FileLock、原Claim/发送知识、原责任及模拟真实路径0 |
| PF-05-T02、PF-05-T07、PF-07-T01、PF-10-T09、PF-10-T11、PF-09-T01、PF-17-T03、PF-18-T02、PF-01-T03、PF-04-T09、PF-37-T01 | 经济基线不重建、公共BNB、原占用/来源授权及真实退场责任 |
| 固定V3 AC-A01=B、AC-T01～03/12～16、SEC-A/B/C、SEC-V、V-05/08/11/17/18/19/20、X-03/08/25/26/27/28/31 | 原本机安全、低频GCM、路径/文件DB/真实竞态及所有真实验证保留 |

| 编号 | 后续实际责任 |
| --- | --- |
| J08-4-N01 | 实际Java25/provider/安全随机及原低频调用界、认证格式/AAD/长度、文件路径/权限/唯一FileLock、真实不覆盖原子发布和目录同步/断电/主密钥未知、存储身份/备份及不泄密；不以文档证明SECRET_STORAGE_UNVERIFIED解除。 |
| J08-4-N02 | 原stage预留/认证记录与STAGED引用、敏感幂等、文件互斥与短门禁止头/真实迟到封闭、停用/删除两阶段与未知、真实READ_HANDOFF/H竞态及JVM/OS/PG故障；原N1/2/3/SEC继续待验。 |
| J08-4-N03 | AccountBindingApi及实际T内部N3同库RR/新RC、绑定切换/全部活动及公共遗留/原受管资产真实退出/公共BNB及E05安全解绑、同UID恢复/旧响应及不可重复认领；J09/J10/P04、AC-10/11混用/灾后恢复与实际来源/工程继续开放。 |

原J08-PRE-N01～08、J08-1/2各NOTE、J08-3-PRE-N01～06及J08-3-N01～03、R01～R10、P01/P02 HUMAN_PASS、J01～J07、全部原52NOTE/69场景、UX/PERF/SEAM/OPT/B/N/V/X/SEC、B-01～04及B-05、N1/N2/N3、J04方案B/固定S/H01/H02、PF-32方案A、E05/F05及targetCapacity=0保留。无新增A/B决议或R11；不以静态检查关闭真实工程或B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN，不自动启动AC-10/11、J09/J10、Codex、正式迁移、P04、代码或真实账户操作。


<a id="security-personal-http"></a>

## J10-3｜本人安全入口共同合同

> DOCS_ONLY，Human已确认J10-3前置PASS_WITH_NOTES、八项NOTE、AC-12～16/TR-33～34及四文件白名单；原AC-02/03/08/09及132项验收逐字保留。本追加段只把既有安全合同落实为实际同源本人入口及唯一必要非秘密只读接缝。J10-3共11候选HTTP（Account 2 GET/5 POST；[Trading](../trading/ACCOUNT-BINDING.md)4 POST）。所有工程NOT_EXECUTED。

依据[稳定账户](#account-identity)、[原安全文件](#secret-store)、[原有限验证](#staged-validation)、[原绑定及停用/解绑](#binding-lifecycle)、[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)/[安全](../../02-SYSTEM.md#security)/[共同全序](../../02-SYSTEM.md#coordination)/[未知](../../02-SYSTEM.md#operation-recovery)、[DATABASE](../../03-DATABASE.md#account-data)、[AC-05](SOURCE.md#ac-05)、[AC-07](RECONCILIATION.md#ac-07)、[R10](../../01-INDEX.md#joint-contract-navigation)。原固定V3批准d6932fe28e0678db858b5ad14aea20b545ca5d7e及全部已确认替代范围保持。不重新选择密码学、权限、存储恢复、解绑或生命周期产品规则。

### 1. 公共非运行目标及原结果表示

| 类型 | 实际字段及约束 |
| --- | --- |
| SecurityTarget | 后端受控exchange/environment、准确原installation/store（浏览器仅opaque storeRef）、真实accountRef?、bindingRef?、credentialRef?及实际预期修订；按具体原动作确定必要字段，禁止任意文件路径、主账户Key、任意URL、未验证UID作为已绑定身份。accountRef与原StableAccountKey可核对应，不能用binding/credential修订或显示名替代。 |
| 原首次身份未知 | Stage及实际有限验证可以没有可信accountRef；以原operationId、合法存储、原预期环境及准确STAGED引用/修订定位，真实UID候选/缺证与已证身份分开。不得生成虚拟账号、符号或run以绕隔离。 |
| 原OperationView | 复用SYSTEM的operationId,target,status,data?,reasons[],revision?,resultKnown。此公共非运行入口target带实际安全动作及准确原目标；symbol与scope不适用，省略（不填空字符串、伪symbol或PUBLIC_ACCOUNT运行）。运行类原接口不改；共同类型目录J10-6统一登记。本节不是新回执状态机。 |
| 原结果域 | STAGE/VERIFY/DISABLE_BINDING/DISABLE_CREDENTIAL/DELETE_CREDENTIAL/INITIAL_BIND/SAME_ACCOUNT_SWITCH/DETACH。动作及目标用于查原规范内容、实际关系及原键，不另造可重送命名空间，不将同键异内容变成合法新操作。 |
| EvidencePart / QueryMeta | 复用AC-02、AC-07及J10-1共同只读字段；已知原值/范围、来源证据引用、观察/可知时点、真实适用期限、实际修订及未知/不适用/不可读分别返回。已证0/false/空与UNKNOWN独立。读取时点不是来源获取时点。Id/Revision/UID/TimeUs无损字符串，精确金额同原Decimal规则。 |

命令APPLIED仅对应本次原可靠业务效果：stage的STAGED引用、verify的实际有限验证记录（不是身份/能力必然通过）、disable的撤使用资格、delete的可靠文件缺失及原回执、bind/switch/detach的原可靠绑定变更。已可靠保存但部分验证证据不足的有限验证结果仍准确列出实际结论；未结束或提交未知按PENDING/RESULT_UNKNOWN及resultKnown=false，不能将登记/耗用尝试、HTTP成功、文件存在或A内部返回标最终已成。REJECTED只在原明确拒绝/有证未生效时；ALREADY_APPLIED等原内部同结果映射原可靠结果，不改写旧回执。当前状态及回执详情可用性独立。

### 2. 请求、浏览器与秘密边界

1. 所有业务GET/HEAD及预览/命令适用SYSTEM精确Host、合法同源Origin及有效session；GET/HEAD可无Origin但拒明确跨源/null，所有POST含预览须精确存在的Origin、JSON及CSRF，实际对象访问权及原本人确认。配对、诊断或历史回执不是操作授权。公共安全入口REAL专用，模拟在解析真实存储/凭据/引用之前拒绝。不得允许浏览器直连交易所、传任意交易所调用参数或申请真实试单试撤。
2. 仅AC-13实际stage输入允许完整API Key/Secret。严格有界JSON、精确UTF-8、无隐式trim/大小写转换、未知字段/重复字段/超限及畸形编码拒绝，解析前限制真实请求总量和解码资源；候选HTTP body 512KiB上限（含最坏合法JSON转义及有界非秘密字段；实际单认证记录仍严格64KiB，原源格式/字段边界优先；实际编码/解码资源及原合法表示兼容待验，不增产品秘密长度许可）。只在受保护同源命令短期内存传入，不进URL、响应、SSE、打印、诊断、一般operation正文/hash、HTTP body/wire/异常日志、持久表单、localStorage或自动重放。安全入口及秘密响应错误统一Cache-Control: no-store，实际反向代理/框架/监控/浏览器缓存、表单自动填充及转储保护待验；不声称可完全控制浏览器或物理擦除内存。非秘密证据采用固定必要字段及原可靠引用，不接受包含Key/Secret、完整认证URL、任意文件或通用代理参数的证据载荷。
3. 前端敏感输入只在当前明确本人提交中使用，提交后清理实际可控buffer/表单，不从错误、旧回执、重配会话或页面恢复回填或自动重发；保非秘密原操作号/目标和结果知识。网络超时或会话过期先查询原键，不能换键逃未知。需要再次显式输入原秘密，仅按AC-08原敏感内容可证明等价及旧路径条件处理；不是一般命令自动retry。无secret GET、导出、明文回显或通用测试连接接口。
4. 预览只读已存非秘密事实及实际有权影响范围，业务写、文件I/O、解密、网络、获取/比较登记、签名、Claim/Permit、真实发撤均0。不保存持久草稿，不持事务/锁跨用户交互。采用SYSTEM原可验证摘要及真实内容/有界临时引用，绑定原本人会话、目标、实际影响、证据及修订，确认重新核实；摘要不含秘密/明文hash，不是许可。关键变化或过期导致实际确认内容不再适用须重预览/本人确认，无关更新不机械拒绝。对于直接撤销使用资格的AC-15/16，本人确认准确目标和明确撤销/文件删除影响，来源缺证不作为阻止可靠停用的正向准入条件。
5. 公共普通读取维持5秒、每实际资源至多一GET在途、SSE补读/本人刷新/重挂同预算及退避；隐藏详情按需、动态keyset及真实单页、保最后可信内容及时间而非把失败显示为未绑定/无秘密/无责任。SSE仅变化提示，具体目录J10-6；无GET/HEAD/会话恢复触发解密、文件校验/修复、初始化、取证、核清、写恢复、真实交易、清理或解绑。原本人操作有限结果观察独立于普通读；预算耗尽保原键及真实未知，不由刷新/重配/换窗重开。原结果显式查询只读既有结果，无自动POST。
6. 响应沿SYSTEM 200/202/400/401/403/404/409/422/429/503/5xx规则。读到真实局部可正常返回并标覆盖/Reason；查无仅表示当前不可取，不能证明原操作未成、文件不存在、无未清责任或可新绑。非法目标/冲突/越权不泄露原账号或凭据存在。只有真实可证才给notBefore；旧Key失去READ/预算耗尽时已存可靠事实仍按原owner继续，不触发新获取。原真实后端执行必须由原合法工作/命令负责，不能因HTTP读取失败删除责任或恢复旧权限。

<a id="ac-12"></a>

## AC-12 安全状态、准确身份及原本人操作结果

### 1. 查询入口

| Method / URL | 请求 | 响应 |
| --- | --- | --- |
| GET /api/account/security | view=OVERVIEW/CREDENTIALS/CREDENTIAL/BINDING（默认OVERVIEW）；按下表准确条件 | AccountSecurityView或CredentialPage/安全单对象View；真实非秘密信息及实际可用性 |
| GET /api/account/security/operations/{operationId} | kind必填；原目标字段按下表 | 原OperationView及实际仍保留的原非秘密Receipt；独立当前状态/可用性 |

| 查询 | 准确范围及字段 |
| --- | --- |
| OVERVIEW | 安装当前实际允许的公共安全范围。返回受控存储ref及已存技术状态/实际限制、当前绑定/凭据关系的真实知识、实际稳定身份及子账户关系证据、适用能力、已存验证/实际影响摘要及相关原引用；准确未绑定须有证，缺证不能补空。允许无可信UID、无活动运行或没有CURRENT。 |
| CREDENTIALS | 当前安装及准确受控环境（由实际服务器允许环境确定，存在多个可访问历史环境时请求environment并严格校验）的实际安全管理相关凭据（当前、STAGED及仍需处理/有权查看的原停用/删除状态）；accountRef?仅筛已证准确历史/当前归属，不能将未证STAGED归入当前账号。cursor?/limit?默认及上限100，按稳定credentialRef升序。实际原状态/覆盖及必要原因；不建归档/永久已处理秘密历史列表。 |
| CREDENTIAL / BINDING | 对应credentialRef或bindingRef必填，另一类引用/游标不接受；如有accountRef须核实际原关联。准确原历史对象有权且仍可读时返回非秘密原值、修订、实际可用性。未知stage引用只按原操作及真实环境/存储定位。 |
| CredentialView / BindingView | 原opaque ref/revision、实际关联/生命周期/当前指针知识、实际已存文件PRESENT_PROVEN/UNKNOWN/DELETE_PENDING/DELETED_PROVEN及最后可靠边界（不是现场检查），验证结果/真实期限及限制，原操作引用。仅后端必需的安全非秘密证据/引用，勿返回Key尾号代身份、master原字节、非必要keyId、实际文件路径、密文、签名、内部锁或完整诊断。 |
| Capability / Protection | 分列稳定UID/环境/专属关系、READ、Key TRADE、account.canTrade/SPOT及必要真实能力/禁止额外权限证据；各自来源/覆盖/时点/期限/原因。绑定ACTIVE、CURRENT、文件技术可用、验证通过、N3、原独立恢复/混用/风险及实际许可不合成READY。T/P/S实际责任、资金及运行由原owner查询；Account只显示自身真实已存保护/引用及范围，不独立汇总他方权威。 |

原结果GET按实际域核：STAGE要求原storeRef及环境（原ref尚未生成可省），VERIFY/DELETE_CREDENTIAL/DISABLE_CREDENTIAL要求原credentialRef/revision，DISABLE_BINDING/DETACH要求原bindingRef及实际原稳定accountRef，INITIAL_BIND/SAME_ACCOUNT_SWITCH要求原已证目标accountRef、原新STAGED ref/revision及适用原绑定引用。若原结果本身缺可证目标（例如初始化未知/原绑定创建未知）用原已知本人operation上下文及准确预期目标验证，不要求未来生成的bindingRef；不能放宽实际原授权或搜其它域。若某键实际属于不同域/原目标，拒不相容请求，不扫描其它对象试探成功。回执原历史身份及实际原授权必须可靠可核，当前没有READ/TRADE/绑定不自动取消有权历史访问。

### 2. 原绑定非秘密只读接缝

在原AccountBindingApi三方法之后仅追加：
```java
BindingChangeReadView readBindingChangeBasis(BindingChangeRead input);
```
4个方法，同一组；原[prepare/lock/commit](#binding-change-api)签名及全部前提不改。只允许Trading准确[TR-33/34](../trading/ACCOUNT-BINDING.md#binding-common)预览及原结果/命令重复性核验，不成为通用密钥查询服务。AC-12浏览器GET由A自己读同一自有底层事实，不调用Trading。

| 类型 | 约束 |
| --- | --- |
| BindingChangeRead | mode=PREVIEW/ORIGINAL_RESULT；固定action=INITIAL_BIND/SAME_ACCOUNT_SWITCH/DETACH；真实后端调用上下文、准确预期/原StableAccountKey/environment、实际原binding/新STAGED及修订（适用时）；ORIGINAL_RESULT带原operationId及原目标；仅显式本人确认的重复性核验另带实际完整规范非秘密命令内容/可靠不可变原确认引用，结果只读与同内容证明独立（普通结果读不要求提供命令正文）；PREVIEW不伪造命令或核清work。首次没有可靠身份可返回真实缺证，不能为取T/P全集而构造假UID。 |
| BindingChangeReadView | 实际原绑定/指针及目标STAGED、可靠已存VerificationReceipt及非秘密证据/适用时效、A侧身份/能力/限制/实际影响和修订、真实文件最后已存知识、已有适用原核清结论及其范围/真实当前性/需他owner核的部分、准确原结果知识及安全原回执（仅原结果模式）。不返回文件认证材料、明文、锁、应锁集合、新work、候选资金效果或确认许可。 |

T在实际同库短read-only RR中组织A/T/P准备；A参加caller同一实际只读事务读取原事实，不另开事务、缓存拼页或现场解密。A结果只证明自身实际已存范围；非DB未存响应/保护发布未知不能由SELECT宣称不存在。真实文件认证只在本人最终变更命令按原prepareBindingChange门外进行；预览不能调用它假装非秘密读。ORIGINAL_RESULT优先查原规范目标及完整可靠原回执、原外层结果/保护发布实际证据；显式重复确认还须比较实际原完整规范内容/真实引用，不以摘要或目标相同单独证明等价。原可靠结果不依赖当前预览缓存/期限；若不能核原内容则不得声称同内容重提成功，保实际NOT_PROVEN/CONFLICT及可独立读取的原结果。无可靠原结果时仍保未知。原A BindingChangeReceipt是原实际同库外层可靠提交后的绑定效果权威，T不再建立第二持久回执；实际发布未知按原保护处理，不能以内层暂定结果冒充外层成功。

### 3. 实际读取、失败及数据

1. 服务端先核合法同源身份、实际存储/账户/原目标和授权，在A短只读RR或有证等价截面批读原身份/绑定/凭据、原可靠回执、实际能力/影响头和必要证据引用。列表有界，游标绑定实际账户/安装/环境/筛选及最后原键，不因安全删除末行而强制无效；实际排序键不决定业务因果。没有可信完整覆盖则给UNKNOWN/PARTIAL，不凭单行、裸ID或旧缓存确认无当前关系。
2. 原结果由实际安全动作与原operation读取；敏感stage历史成功不因密文随后删除/损坏改写，GET不尝试核验明文内容。原验证结果与当前引用/权限/期限分开；原停用、删除、绑定/换钥/解绑回执与后继状态分开。可靠已知但原显示详情合法不可取则标实际可用性，不能重建；无原可靠提交/真实封闭证据的查无保持调用者未知。
3. 原绑定跨owner结果读只读同一原A回执及真实外层效果知识，T/P当前状态另由原owner；不通过GET核查旧执行者封闭或写保护恢复。适用结果未知依原同键排他、新RC、真实迟到路径封闭，非查询执行。A状态页不反向查T/P/S私表或方法；真实显示需要前端组合PF-05/46、TR-31及现行 [Account/SOURCE ac-18](SOURCE.md#ac-18)、[Account/RECONCILIATION ac-19](RECONCILIATION.md#ac-19) 原核清查询。
4. 数据复用原Account对象及原回执/安全引用/影响头；不另建状态镜像、秘密档案、操作查询表或任务。真实访问控制、可用性、非秘密字段边界、RR、分页/索引、保留及浏览器安全D类待验。

### 4. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| AC-12-T01 · V-18/20 X-25/31 | 无session、跨源/null、错误Host或模拟 | 拒绝，无真实秘密/外部取证，不泄露对象。 |
| AC-12-T02 · V-18/20 X-25 | 无UID/无当前绑定、确证无关系与无法读取 | 原store/ref定位，可信空与UNKNOWN独立。 |
| AC-12-T03 · V-18/20 X-25/31 | 同UID不同环境及旧Key/当前Key | 原稳定域与引用校验，不串当前关系。 |
| AC-12-T04 · V-18/19 X-22 | 列表分页、末行合法删除、错账户/筛选游标 | 有界动态keyset及真实单页，不建归档列表。 |
| AC-12-T05 · V-18/20 X-25 | CURRENT但文件/权限缺证或ACTIVE但N3未知 | 分量独立，不输出全局READY。 |
| AC-12-T06 · V-18/19 X-08 | 文件状态最后已知、现场文件后损坏/删除 | 只读已存知识及实际时点，不GET认证/扫描。 |
| AC-12-T07 · V-18/20 X-25 | 证据UID超安全整数、原修订及时间 | 无损传输，不用展示名、尾号或浮点匹配。 |
| AC-12-T08 · V-05/18 X-03/25 | 原STAGE成功后密文删除、原回执查询 | 历史成功与现在不可用独立，不解密。 |
| AC-12-T09 · V-18/20 X-25 | VERIFY原回执已过期、后来新验证 | 原结论及当前性分别显示，不自动激活。 |
| AC-12-T10 · V-05/18 X-03/25 | 绑定/换钥/解绑原回执、当前目标已变 | 按有权原域查可靠原结果，不复制T回执。 |
| AC-12-T11 · V-05/19 X-03/22 | A内部暂定结果/外层COMMIT或保护发布未知 | 真实原结果待核，不报APPLIED。 |
| AC-12-T12 · V-18/19 X-22 | 原操作查无、读取失败、历史详情不可用、仅同目标重提 | 不推原未成/无绑定/可新绑或同内容等价；原结果和详情独立。 |
| AC-12-T13 · V-18/20 X-25 | 错kind/原目标、非运行操作缺symbol/run | 拒错域，不造symbol/run，不查其它对象。 |
| AC-12-T14 · V-18/19 X-22 | PREVIEW调用窄A读接口、目标STAGED | 仅已存非秘密证据，同RR，不调用文件认证。 |
| AC-12-T15 · V-08/19 X-25/27 | T/P成员当前性不证、A已存结论 | 仅A真实分量，不宣称他owner当前核准。 |
| AC-12-T16 · V-18/19 X-08/22 | GET/HEAD/SSE、诊断/错误及缓存 | 无密钥/路径/密文/签名输出，无业务副作用。 |
| AC-12-T17 · V-18/19 X-18/22 | 原结果观察耗尽后5秒刷新/重配/重挂 | 不重开原观察预算，不重提POST。 |
| AC-12-T18 · V-18/19 X-22 | 共享预算、隐藏详情、陈旧响应 | 真实资源一GET、保最后可靠与当前未核，不回退已知变化。 |

<a id="ac-13"></a>

## AC-13 本人凭据暂存及可靠STAGED入口

### 1. 请求及原效果

| Method / URL | 输入 | 输出 |
| --- | --- | --- |
| POST /api/account/credentials/stage | StageCredentialCommand | OperationView + StageReceipt（安全非秘密） |

StageCredentialCommand：唯一客户端operationId（服务端映射原stageOperationId，不允许另一独立stage键）、准确storeRef/实际预期存储身份与状态修订、exchange/environment、expectedBindingRef/revision?及expectedAccountRef?（首次无）、原明确暂存本人确认及完整API Key/Secret；可附原必要专属关系非秘密证据引用。实际服务器生成不可复用credentialRef/revision，不让浏览器指定文件、主密钥或目标CURRENT。准确格式/字节限制按AC-08及真实适配；不因为字段看似合法证明账户/权限。

StageReceipt：原操作/实际安全ref/revision及原环境、原预留/文件发布/数据库STAGED各实际结果知识及Reason、可靠原引用/适用文件状态、当前绑定是否改变（本动作不改）及原安全限制；不回显任何秘密、明文hash、文件名/路径、签名、master或可重建内容。准备中的ref若确有可靠原预留，仅为原操作引用而非可使用凭据；STAGED只在可靠文件与DB完整结果成立。重复原结果时保持原知识，当前可用性独立AC-12。

### 2. 处理顺序、错误及未知

1. 通过共同安全检查和有界敏感解析；按原[AC-08文件发布](#file-publication)/[敏感幂等](#secret-recovery)核准确存储/实际原授权和原操作结果。先查已有原可靠回执及非秘密规范内容，显式同键重提时才在可信短期内存依据认证原记录核完整原秘密等价；密文已删/损坏/无法证明原内容时不假等价、不重加密，GET只能查原非秘密结果。错原环境/引用/内容拒绝并保旧状态。
2. 原存储首次初始化仅真实新建安全空存储、无旧引用/密文/未知残留、有证原唯一FileLock和原初始化身份时，按AC-08原初始化operationId及本次合法stage关联，原预期keyId登记→门外可靠不覆盖发布/同步及完整回读→新短事务登记实际master技术结果。原初始化预留/发布未知或候选字节丢失按原AC-08同键查证，不生成不同master冒充原操作。已有master缺失/不符/损坏、历史或未知残留拒普通暂存，不覆盖/重建、不自动删旧记录。原AC-08本人明确重新配置独立安全空存储保持独立原维护授权及原操作，不是本POST的隐式修复分支；本批不新增重配master/存储的独立HTTP。新存储原可靠建立及全部旧使用/发布路径封闭后才可独立合法暂存；不改稳定账户、订单或资金。
3. 在REAL短门→原operation→必要scope/control→A资源的新RC核原准确预期状态、原保护、可靠预留唯一新ref/revision及实际执行代次，存非秘密原stage身份/回执知识；不先提交STAGED、不切原Key。预留COMMIT未知保原键/实际限制，先核原结果及旧路径，未证不得发布文件。
4. 释放共同门/DB锁，唯一真实FileLock进程的原秘密存储互斥内核准确准入/栅栏、真实受控目录、master及目标身份；按原AC-08认证记录QSPCRED1、AES-256-GCM、全新安全随机nonce及原2^32边界、AAD/长度/权限、CREATE_NEW、完整文件同步、可靠无覆盖原子发布、目录持久化及完整认证回读。不得在门内等待文件互斥、I/O或随机源；不因候选K2失败改写K1。实际原适配/文件系统能力未证时保持SECRET_STORAGE_UNVERIFIED，不退化安全操作。
5. 门外释放文件互斥，新短门/原排他/A资源及新RC锁核原stage、ref/修订、执行代次、实际可靠文件证据和最新发布/停用栅栏；仅合法完整结果可靠同一DB提交STAGED/原回执及实际影响。旧发布路径已封闭不得迟到提交；外层COMMIT或发布保护未知保原可能范围，不宣称已暂存。原文件I/O与DB非同一ACID，真实停用/删除可与原stage竞争：停用先可靠封口，旧文件即使已在途也不能据此重新取得STAGED/验证许可；保原孤儿/待核证据，原安全删除另行有证执行。
   按AC-08存储栅栏INC-01最终登记约束：当前权威准入限制及原资格亦须复核，不能因停用未提交/回滚后持久代次未变而绕过已实际失效的旧路径。
6. 原发布失败、目录同步未知、可靠文件已成但DB回执未知等按AC-08原身份处理：有证同一实际认证文件与原操作才可合法续登记，不再加密/换ref；必须查原排他、真实旧执行者结局、旧发布/DB路径封闭及新RC。已可靠未成且全部可能路径封闭才允许本人新合法stage。原敏感内容不证不得以重新输入任意内容续办；不扫描、领用或自动删未知孤儿。
7. 真实受保护命令返回APPLIED仅可靠STAGED成立，不自动发起AC-14验证、普通READ、绑定、资金、START或恢复；仍需独立本人有限验证。必要后端原初始化/文件处理用既有stage操作与阶段，无第二持久任务；真实处理中/未知按原结果返回，浏览器关闭不取消已经可靠原操作或释放责任。数据只复用AC-08原对象、引用与安全记录；任何真实秘密/账户验证或工程执行均非本批。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| AC-13-T01 · V-18/20 X-25/31 | 错误Host/Origin/session/CSRF及模拟stage | 拒，秘密解析/存储/私有调用无越权效果。 |
| AC-13-T02 · V-18/19 X-08 | 畸形JSON、重复字段、超请求/记录字节 | 有界拒绝，无巨额分配/隐式trim/实际秘密泄漏。 |
| AC-13-T03 · V-18/19 X-08/22 | 秘密输入、超时/错误、会话恢复 | 不入URL/缓存/日志/operation hash，不自动重放。 |
| AC-13-T04 · V-18/19 X-08 | 真实新空存储原master初始化 | 原预期keyId→可靠发布→回读/DB技术结果，不覆盖。 |
| AC-13-T05 · V-18/19 X-08 | 旧引用/密文存在、master缺失/不符、未知残留 | 拒普通stage，不重建或自动领用/删除；原独立维护保留。 |
| AC-13-T06 · V-18/19 X-08 | FileLock/真实权限/路径安全或provider未证 | SECRET_STORAGE_UNVERIFIED，不降级。 |
| AC-13-T07 · V-05/18/19 X-03/08 | 原预留COMMIT未知 | 未证不发布文件，查原键/旧路径。 |
| AC-13-T08 · V-18/19 X-08 | K2加密/写入/同步/原子发布/回读失败 | 保K1、原实际失败/未知，不提交STAGED半状态。 |
| AC-13-T09 · V-18/19 X-08 | 目标存在/文件发布未知、认证证据冲突 | 核同一原文件，禁止覆盖/重加密猜成功。 |
| AC-13-T10 · V-18/19 X-08 | 真实nonce/认证记录/2^32界及原长度 | 继承原AC-08安全准入，失败不降级。 |
| AC-13-T11 · V-05/18/19 X-03/08 | 文件可靠、STAGED DB失败/COMMIT未知 | 原同键核完整结果，合法仅续登记原文件。 |
| AC-13-T12 · V-18/19 X-08 | 同键完整原秘密有证等价 | 仅显式后端短期比较，返回原回执，0重复加密。 |
| AC-13-T13 · V-18/19 X-08 | 同键不同秘密/原环境/存储 | 冲突，不覆盖或回显。 |
| AC-13-T14 · V-18/19 X-08 | 原成功但文件已删除/损坏，显式重提 | 结果仍可查；内容不证不得宣称等价或重建。 |
| AC-13-T15 · V-18/19 X-08 | 原预留无可靠发布且原输入丢失 | 不任填新payload续旧操作，确证无效果且封旧路径才新合法操作。 |
| AC-13-T16 · V-05/18/19 X-03/08 | 停用/删除先于stage最终DB登记 | 可靠准入封口，迟到不产生可用STAGED。 |
| AC-13-T17 · V-18/19 X-08 | 孤儿文件与旧未知执行路径 | 保必要现场，普通stage/GET不自动清理。 |
| AC-13-T18 · V-18/20 X-25/31 | STAGED可靠完成、旧K1及原公共资产 | 不自动验证/激活、资金、START或真实发撤。 |
| AC-13-T19 · V-18/19 X-22 | 真实处理中/结果未知、关闭窗口 | 原键结果独立，202待核非成功/失败，不新任务或重试。 |

<a id="ac-14"></a>

## AC-14 本人有限验证及原验证结果

### 1. 入口及实际范围

| Method / URL | 输入 | 输出 |
| --- | --- | --- |
| POST /api/account/credentials/{credentialRef}/verify | VerificationCommand | OperationView + VerificationReceipt/原合法work及已知进度引用 |

VerificationCommand：原operationId、准确STAGED credentialRef/revision、storeRef/原exchange/environment、expectedAccountRef?及expectedBindingRef/revision?（首次未知不强填UID）、原本人确认有限只读验证、必要非秘密证据（准确平台/环境、原对象关联、可证UID/主子关系/权限事实及证据时点/原可靠引用）。不接受自由端点、URL、原始秘密、伪造权限布尔覆盖、任意测试订单或账户全历史扫取。本人提供的非秘密声明与真实来源证明分列；须核可关联准确原UID/Key修订/环境及当次真实验证，冲突/不可证仍ACCOUNT_UNVERIFIED。

原VerificationReceipt复用AC-02：原操作、准确STAGED及验证修订、原work/实际观察与R/C/G引用、稳定身份候选/已证分量、关系及READ/TRADE/禁止额外权限、实际适用能力/来源/缺口、真实时间及到期、结果知识。只为后续原本人确认及实际能力依据；不返回秘密、任意认证材料或全局许可。读进度/原回执用AC-12原VERIFY域：原可靠回执原值、当前实际work进度/预算及真实可读性分别返回；更新进度不改可靠原验证结论，不新开验证GET轮询器或工作系统。

### 2. 实际处理

1. 先核原同源本人操作、准确历史目标身份/授权及原键，比较原完整规范非秘密内容。原可靠同键同内容结果优先于后来STAGED/文件/权限变化，不重复外部取证；异内容冲突，内容或原结果未定保真实未证，不从当前状态否定原结果。仅新合法操作再核目标真实STAGED、原存储/环境/未停用准入；未定沿原work/原操作保护观察，不因新键、页面重挂、同UID新Key或重启增加原预算。旧原STAGED已封闭不能复活。首次验证不循环要求CURRENT/已证READ/活动run；仅这次本人原限定取证合法。
2. Account通过原[AC-05工作](SOURCE.md#acquisition-work)登记或共享合法原验证范围、原实际slice/需求引用及共享协调资源，不为K1/K2建独立私有池。身份未证按预期绑定/原验证隔离并共享实际可能账户/IP资源，可靠稳定身份后关联原已耗与原范围，不清计量。沿原预算[AC-05](SOURCE.md#acquisition-budget)、单账户一个active work/一个请求在途、原固定有限端点/时间范围、实际等待与旧G/退避；合法不兼容需求真实DEFERRED/待核，不无限扩work或同步等网络占锁。
3. 原合法AC-08秘密取用/认证、短期材料及签名准备在门外；以原REAL短门/原operation/必要scope及A资源→limiter顺序，核原验证用途、准确ref/修订/环境、准入栅栏、实际时钟、计量/期限及唯一合法执行代次，可靠登记实际acquisitionId及预算/可能在途再按原READ_HANDOFF边界一次合法读取。不是发送H，不创建Claim/Permit；不得借有限验证取得普通READ/TRADE、试单/试撤、主账户Key、提现或划转能力。响应/等待在门外；停用先生效新读0；合法旧读先交接时真实晚事实按原关系保存，不刷新新Key或恢复验证资格。
4. 按原AC-02/04真实来源证据核环境、稳定UID/专属Spot子账户及主子关系、READ、Key TRADE、account.canTrade/SPOT、禁止额外权限、来源能力及必要公共资产/外单/遗留覆盖；读成功不证明全部权限或身份。新账户/未知UID数据先隔离，不能归当前账号，真实有证稳定身份后才按原AC-01实际目标可靠归并交付，不造经济初始化/订单或根。合法已知独立事实照存、未知G/冲突不猜零。
5. 门外固定实际证据与必要影响，新短门/原操作/A资源新RC核原引用/执行代次/原响应、真实来源/影响及原工作；按AC-02/AC-01原可靠原子边界保存原观察/覆盖、能力/影响/待交、实际验证修订及原回执，原工作预算/真实结果知识相符。订单/Fill/fee及无Fill流各自按原目标交付，A不自行核T/P经济或宣称N3完成；新事实及时保护原依赖。真实未完成/预算受限/提交未知按原实际阶段返回，原可靠完成的有限验证可能仅部分/不通过，不能将APPLIED当验证通过或自动激活。
6. 同UID换钥仍需独立TR-33确认及真实当前性；TRADE未证不授真实发撤；不符合原身份/关系/必要安全权限或冲突保持限制。真实观察时间来自实际requestStart及原源证据，读取、落库、重复回执不延长时效。原未知沿原键真实排他、新RC及旧工作/迟到路径封闭核查；不通过GET恢复、再解密、取证或新开预算。数据复用原VerificationReceipt、原work/观察及影响，不新增专属验证队列/表或新的外部调用通道。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| AC-14-T01 · V-18/20 X-25/31 | 无CURRENT/READ的合法首次STAGED本人验证 | 仅原有限验证，允许无活动run/UID未知。 |
| AC-14-T02 · V-18/20 X-25 | 错ref/修订/环境/无本人确认/已停用 | 拒实际不合法验证，不取秘密或网络。 |
| AC-14-T03 · V-18/20 X-25 | 输入伪造权限、关系证据含秘密/任意URL | 拒越范围，不用自报布尔覆盖实际证据。 |
| AC-14-T04 · V-18/20 X-25 | ping/私有读成功但UID/主子关系缺证 | 保ACCOUNT_UNVERIFIED，不授实际权限。 |
| AC-14-T05 · V-18/20 X-25 | READ真、TRADE假或canTrade/禁止额外权限未知 | 独立分量，真实动作不获许可。 |
| AC-14-T06 · V-18/20 X-25/31 | 主账户Key、提现/划转或真实试单试撤 | 禁止超原范围，不验证真实写。 |
| AC-14-T07 · V-18/19 X-22/25 | 同原VERIFY重复、后来目标停用/删除或STAGED改变、重启/刷新 | 有权同内容原可靠结果优先，原工作复用，0额外预算或隐式重试；异内容不复用。 |
| AC-14-T08 · V-08/19 X-22/25 | K1/K2、未知UID可能同账户、不同需求 | 共享同账户/实际IP资源，原已耗/退避不清。 |
| AC-14-T09 · V-08/19 X-22 | work不兼容/固定范围满/预算耗尽 | 原真实DEFERRED/待核，不并行无限工作。 |
| AC-14-T10 · V-05/18 X-03/25 | 真实READ_HANDOFF前停用或原登记未知 | 新读0，保真实限制/可能在途。 |
| AC-14-T11 · V-05/08 X-03/27 | 合法读先交接，换钥/停用后晚响应 | 原真实事实可保存，不刷新新Key资格。 |
| AC-14-T12 · V-08/20 X-25/27 | 未知UID隔离来源与当前绑定不相符 | 隔离，后证按真实原身份交付，不猜当前归属。 |
| AC-14-T13 · V-08/20 X-25/27 | 真实跨symbol外单/逐费/无Fill事实 | 按AC-01原目标及影响交付，不造经济或订单。 |
| AC-14-T14 · V-05/08/19 X-03/27 | 能力/影响/验证回执提交各写点失败/未知 | 原可靠原子边界，未证不宣称完成或资格。 |
| AC-14-T15 · V-18/20 X-25 | 验证可靠完成但部分缺证或明确不通过 | 原验证结果与资格独立，非自动绑定。 |
| AC-14-T16 · V-18/19 X-22 | 真实来源时效到期/epoch不符、回执重读 | 不延长有效期，真实待核不虚构当前。 |
| AC-14-T17 · V-05/18 X-03/25 | VERIFY结束/未知后重复查询或重配会话 | 只读原键，0解密/新取证/恢复。 |
| AC-14-T18 · V-18/20 X-25/31 | 有限验证后实际新普通READ或发撤 | 须原独立绑定/权限/真实动作保护，无Claim/Permit/H。 |

<a id="ac-15"></a>

## AC-15 本人停用绑定或准确凭据

### 1. 入口及确认

| Method / URL | 输入 | 输出 |
| --- | --- | --- |
| POST /api/account/bindings/{bindingRef}/disable | DisableBindingCommand | OperationView + DisableReceipt |
| POST /api/account/credentials/{credentialRef}/disable | DisableCredentialCommand | OperationView + DisableReceipt |

原operationId、准确ref/revision、实际原环境/绑定及accountRef（已证身份时核其对应）、本人明确撤销该准确目标新的使用资格及实际影响。允许准确STAGED尚无可信UID；不按昵称/Key尾号或当前窗口替代目标。页面以AC-12真实状态及前端原owner已有事实展示：停用后新普通READ/发撤限制、可能仍有订单/尾量/遗留、失去READ不能继续外查、历史责任继续。独立本人确认，未清账/不可读取T/P列表/远端缺证不阻止可靠撤使用资格，不强制新核清预览。原目标/真实确认实质变化（例如原绑定指针变更，目标已不是本人确认的关系）按原键保护/重新确认；单纯相关责任/来源变化不将停用错误改为需正向RECONCILED。不能借陈旧目标停用另一个账户或新Key。

DisableReceipt：原本人操作及准确目标/原范围、原使用资格前后和实际限制/栅栏修订、受影响公共及活动/遗留范围（可能范围未知则明确）、原已存可能在途责任/工作/文件路径实际知识及Reason、真实结果知识及原回执。APPLIED只可靠撤新的使用资格；可靠已停用同目标可按原实际NO_CHANGE或原重复回执，不声称清理/远端吊销/资产释放/周期结束。

### 2. 实际顺序与保护

1. 同源本人确认后先读原可靠结果及实际原身份；原同键同规范内容优先，异内容拒。不得将旧原停用操作套新ref或自动回退原切换。门外准备准确目标及必要影响范围，无法准确缩小相关范围时保守保护所有可能依赖REAL（公共、全部相关活动及遗留）。A执行原内部disableBinding/disableCredential，不读T/P/S私表或依赖其核清成功。
2. 原唯一合法进程的共同REAL短门→原操作排他→实际必要scope/control→A资源、新RC核实际引用/修订及原目标关系，在同一可靠DB事务撤销使用资格、推进实际账户/凭据/来源/影响头和实际工作/执行/文件发布准入代次、原回执。绑定停用覆盖其当前及所有尚可使用的关联凭据/工作/待确认旧路径；单凭据仅准确ref及实际依赖，停用非当前STAGED不无证扩大到独立可信K1；当前指针不可用与绑定原关系仍在分别显示。不删除原身份、原当前指针历史或原责任。
   按[AC-08存储栅栏](#secret-fence)的INC-01唯一顺序，对不取得共同门的文件执行路径须在尝试上述停用COMMIT及可能失败的精确禁止头准备/发布前，先完成原准入头的可靠原子失效。读侧最终核同一权威位置；旧OPEN不得复活。禁止头不等于可靠停用、不授删除许可。失败、未知或发布不可靠不默认重开，沿原键核结果；已准入在途文件I/O及最终登记仍分别受原实际互斥、准确身份、当前拒绝状态和持久栅栏保护。
3. 真实共同门内在可靠COMMIT及保护发布前不报成功；旧材料/新交接准入必须在释放门前实际失效，原DB或保护发布未知立即保守拒新相关交接并沿原键查结果，实际不能可靠保存限制时仍停依赖新增动作，不假成功。所有必要相关写者及真实READ_HANDOFF/H最终核实A头；停用先可靠成立则相关新普通读取及真实发/撤（含人工取消）0，旧材料READY/已Claim不例外；已合法交接在先则保原可能责任、已合法响应/晚事实及原预算。不得用停用追回已交接网络、重领Claim或清G/源/经济pending。
4. 文件I/O、实际等待旧文件执行者或订阅收尾在门外；先可靠发布准入禁止，不在短门内等网络/文件互斥。不要求文件立即消失、不调用远端撤销。旧STAGED发布/DB提交路径须实际封闭，迟到不能复活原引用，未证原文件结果继续待核。A原影响头供T/P/S实际最终核拒依赖，不反向写其控制、资金、风险、混用或生命周期，不自动暂停/结束全部运行或发单撤单。
5. 合法同账户恢复使用只能新合法STAGED引用、独立验证及TR-33可信切换，不能重新启用已封闭旧ref，即使重新输入相同Key。原旧工作/预算/退避及未清责任保持。查询和会话恢复不恢复停用，原不完整/未知结果依原同键排他与新RC/真实旧路径核查，不能换操作键。数据沿原绑定/凭据、使用栅栏及实际影响和回执；真实门连续性/事务/成员及平台故障待验。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| AC-15-T01 · V-18/20 X-25/31 | 错目标/旧ref误套新Key/错账户或模拟 | 拒，准确本人原确认，不改无关关系。 |
| AC-15-T02 · V-05/18 X-03/25 | 同键可靠结果、异规范内容或已可靠停用 | 原结果优先/冲突；有证NO_CHANGE，不重写历史。 |
| AC-15-T03 · V-05/08 X-03/27 | 有GTC、尾量、费用/经济未知 | 允许可靠撤销使用资格，原责任完整。 |
| AC-15-T04 · V-05/08/19 X-03/27 | T/P名单不可读或影响范围不明 | 保全部可能依赖，不能以未核清阻止安全停用。 |
| AC-15-T05 · V-18/20 X-25 | 停用非当前STAGED，独立K1可信 | 仅准确原影响，不自动停用无关K1。 |
| AC-15-T06 · V-18/20 X-25 | 绑定停用、关联CURRENT/STAGED及工作/旧准备 | 实际相关新使用全部封闭，原关系及历史保留。 |
| AC-15-T07 · V-05/18 X-03 | 停用先于合法READ_HANDOFF | 新普通/相关有限读0，旧材料非许可。 |
| AC-15-T08 · V-05/18 X-03/18 | 停用先于真实H，已Claim/人工取消 | 新发撤0，不重领/恢复Claim。 |
| AC-15-T09 · V-05/08 X-03/27 | 合法H或读取先交接 | 保可能责任及合法晚事实，不追回或猜未发。 |
| AC-15-T10 · V-05/08/19 X-03/27 | 停用各写点失败/COMMIT未知/头发布失败；COMMIT前关闭不取门的文件准入、回滚后尝试旧token；精确DENY构造/替换失败时停用未成、旧OPEN对象仍在且旧worker尚未准入；原子失效先行对照，旧stage试最终DB登记而原持久代次未变；精准拒绝与无法准确缩小范围的预置退路 | 先保守限制，按原键核，不报可靠成功。；不默认重开，禁止头不等可靠停用亦不授删除；读侧同一权威位置实际拒未准入旧worker，相关新增文件I/O为0；精确头失败及COMMIT回滚/未知不恢复旧资格，旧登记不凭未变持久代次放行；保守扩大仅文件准入限制，独立可信K1持久资格不被无证改动，不假报可靠停用/删除 |
| AC-15-T11 · V-05/18/19 X-03/08 | STAGED文件在途/旧DB提交与停用竞争；已准入I/O可完成，故意省最终数据库栅栏 | 禁止旧ref复活，实际文件未知保留。；原身份和持久栅栏核验须拒迟到STAGED；文件结果保真实知识 |
| AC-15-T12 · V-08/19 X-22/27 | 停用时原work已耗、旧G及真实交付 | 不清计量/经济pending，不丢已存事实。 |
| AC-15-T13 · V-18/20 X-25 | 停用完成与外部Key/资产/订单 | 不远端吊销、撤单、解除占用、结束或解绑。 |
| AC-15-T14 · V-05/18 X-03/18 | 新A保护头与后续T/P/S动作竞争 | 各原最终保护拒不合格依赖，不A反写控制。 |
| AC-15-T15 · V-18/20 X-25 | 旧已封ref重新输入相同Key | 仅新合法STAGED/验证及可信切换。 |
| AC-15-T16 · V-18/19 X-22 | GET/HEAD/SSE、页面刷新或旧成功回执 | 不恢复使用、不新写/取证，不把原结果当当前许可。 |

<a id="ac-16"></a>

## AC-16 本人删除本地密文

### 1. 入口与实际阶段

| Method / URL | 输入 | 输出 |
| --- | --- | --- |
| POST /api/account/credentials/{credentialRef}/delete | DeleteCredentialCommand | OperationView + DeleteCredentialReceipt |

唯一客户端operationId（服务端映射原deleteOperationId）、准确credentialRef/revision、真实storeRef/environment及适用原稳定身份/绑定引用、expected停用/文件状态及本人明确删除该准确本地密文确认；不接路径、master、目录、任意引用列表或远端吊销参数。页面说明：尚未停用时先可靠停用本目标、失去该引用的新读取及真实动作资格；删除不能撤销已经交接的网络，不等远端Key吊销、订单取消、资产退出、解绑、安全擦除或旧备份删除。允许有真实未清账/遗留/尾量；不把安全解绑前提套本地删密文。

DeleteCredentialReceipt：原deleteOperationId及准确目标/原停用阶段及回执、实际旧发布/取用/DB路径封闭知识、实际文件状态/删除证据及原可靠结果、当前仍适用限制及Reason。沿原AC-08/09单删除操作及其真实停用阶段关系，不建第二删除任务、额外永久状态机或强制清理。DELETE_PENDING/UNKNOWN可与已可靠DISABLED并存；只有原目标实际可靠缺失、目录持久化/安全证据和DB原回执均有证才APPLIED/DELETED_PROVEN，文件已缺失但路径/访问/旧执行未知不声称删除。已可靠原结果优先；当前关系另读。

### 2. 实际顺序、失败及未知

1. 门外核本人准确原目标与原操作可靠结果、实际规范内容；同键异目标/环境/存储拒，不用新键或新的删除请求逃旧未知。若尚未停用，沿AC-15及原AC-09在共同短门/原操作/A资源中新RC可靠提交该次原删除关联的停用阶段、准确使用/文件发布禁止和原回执；不是第二次本人确认或未授权批量停用，不附带解绑。若停用提交/实际保护未知必须先沿原阶段核结果，禁止先unlink；不把停用成功当删除完成。
   AC-08保守禁止头仅限制新增准入；未证可靠停用、准确删除身份、实际旧路径封闭及真实I/O排空均不得unlink，不以禁止头或停用COMMIT开始证明删除资格。
   该删除关联停用的前置失效及后续实际删除文件阶段均遵AC-08 INC-01唯一准入合同；精确禁止头失败时保基础拒绝，未取得原可靠停用/封闭/排空及专属合法删除阶段的准确准入不得进入删除I/O，不由关闭状态恢复旧普通文件资格。
2. 释放门/DB锁，沿AC-08[存储栅栏](#secret-fence)真实封闭全部该ref旧stage/重试/发布及迟到DB提交路径，等待实际相关在途文件I/O结局在门外有界进行。不能用超时、Future.cancel、旧心跳/进程内标志代真实封闭；实际不能证明则保DISABLED及DELETE_PENDING/UNKNOWN，不假完成，也不恢复旧引用。已合法交接网络仍保原事实/责任，不要求为了删除等待全部远端核清。
3. 唯一合法FileLock进程及原存储互斥内复核准确原删除操作/不可重新发布的代次、实际可信目录/目标文件身份与访问权；按原受控ref删除准确目标（不得跟随symlink或任意路径/递归目录/master），同步真实父目录并在同一安全路径核有证缺失。损坏密文若可证准确原受控文件身份仍可合法删除；不能证明路径/对象则不猜删其它文件。已缺失只在实际可访问可靠边界、原路径封闭及必要目录持久化有证才作为可靠结果；exists=false/权限错误/同步未知不充分。门外文件互斥不反取共同门/DB锁。
4. 释放文件互斥，在新的短门/原operation/A资源及新RC核原停用与封闭、原准确删除证据/代次及必要保护，可靠登记真实文件结果和原删除回执。文件与DB非同一ACID；删除I/O/提交未知按原准确键查实际文件/DB完整结果和旧路径，不盲目重复unlink或stage同ref。旧阶段的成功不能证明后阶段，失败不恢复使用资格；原已可靠完整删除回执仍可查，后续新STAGED不同ref。
5. 保原不可复用ref、稳定账户/绑定历史、原操作及真实订单/Fill/费/源/授权/遗留与全部必要防重。master不随单凭据删而重建，旧备份及内存不承诺物理擦除；QSP不远端吊销、不发撤、不转账/清账或自动安全解绑。原结果GET只读已存知识，不现场删文件/修复/解密/恢复或外部取证。数据复用AC-08原操作/文件证据及原安全引用，未证旧路径/文件能力继续工程待验。

### 3. 验收（全部 NOT_EXECUTED）

| 编号及原映射 | 场景 | 必须结果及禁止 |
| --- | --- | --- |
| AC-16-T01 · V-18/20 X-25/31 | 错credential/store/环境、任意路径/主密钥/列表 | 拒；准确原本人单目标，模拟0真实操作。 |
| AC-16-T02 · V-18/19 X-08 | 未停用且有未清账/尾量/旧订单 | 原停用阶段可靠后方删，未清账不阻撤使用资格。 |
| AC-16-T03 · V-05/18/19 X-03/08 | 停用COMMIT或准入发布未知；保守禁止头已关但停用回滚或未知 | 先查原停用，禁止unlink，不假成功。；禁unlink，禁止头不授删除许可，沿原身份查可靠停用 |
| AC-16-T04 · V-18/19 X-08 | 停用成功但旧发布/DB路径未证封闭；原删除身份或旧执行代次封闭不证 | DELETE_PENDING/UNKNOWN，保持DISABLED。；未证保待删/未知，不用停用状态代替实际封闭 |
| AC-16-T05 · V-18/19 X-08 | 旧在途文件I/O、Future.cancel/超时；未排空即查无/记DELETED、随后旧worker发布 | 需真实结束/封闭，门外有界等待。；必须检出反例；实际相关I/O排空及同互斥内准确不可重发证明后才删 |
| AC-16-T06 · V-18/19 X-08 | 晚到旧stage写与真实删除竞争；实际文件缺失、目录同步及删除回执提交各自未知 | 实际准入封闭及同存储互斥，不重建旧ref。；分别核证原删除身份及结果，旧STAGED不复活，不以exists=false证明可靠删除 |
| AC-16-T07 · V-18/19 X-08 | 损坏密文、真实目标/目录身份有证或不证 | 有证准确受控对象可删；否则不猜删。 |
| AC-16-T08 · V-18/19 X-08 | 权限/路径错误、exists=false但不可证访问 | 不认可靠缺失，不删其它路径。 |
| AC-16-T09 · V-18/19 X-08 | unlink成功但父目录同步/回读未知 | 保真实文件未知，不能宣称DELETED_PROVEN。 |
| AC-16-T10 · V-18/19 X-08 | 文件可靠缺失后DB回执提交失败/未知 | 原键核完整阶段，不复活、不盲重删。 |
| AC-16-T11 · V-18/19 X-08 | 原已可靠删除，同键重复/异目标 | 原回执优先、冲突拒，0额外I/O。 |
| AC-16-T12 · V-18/20 X-25 | 密文已删、当前READ不可用/旧责任未清 | 历史/未清/来源/原键保持，不推无责任。 |
| AC-16-T13 · V-18/19 X-08 | 删除与master、备份、内存副本 | 不删除master/旧备份，不承诺物理擦除。 |
| AC-16-T14 · V-18/20 X-25 | 删本地密文与远端吊销/解绑/清仓 | 效果独立，无真实发撤/转账/解绑。 |
| AC-16-T15 · V-05/08 X-03/27 | 已合法网络交接晚事实，删除已可靠 | 继续原身份事实处理，不刷新新Key。 |
| AC-16-T16 · V-18/19 X-08/22 | 结果GET/会话恢复/重挂、后继新STAGED | 只读原结果，0删除/解密/修复，新ref不复用。 |

<a id="j10-3-security-closure"></a>

## 本批安全联合承接

AC-12～16只落实原安全本人HTTP及AC-12一项非秘密只读接缝；原AC-02/03/08/09完整合同（含独立空存储重配的本人原授权及原技术恢复路径，不新增独立重配HTTP）、132验收及AC-05原单账户工作保持。[TR-33/34](../trading/ACCOUNT-BINDING.md#binding-common)组织原本人绑定/换钥/解绑，P原两方法实际绑定用途见[附属合同](../portfolio/CAPITAL.md#binding-public-cut)。不新增A→T/P/S依赖、第二秘密系统或经济权威、接口组/表/服务/真实出口/全局READY；J10-3-N01～03及全部前置/原工程开放责任见[本批联合收口](../trading/ACCOUNT-BINDING.md#closure)。全部NOT_EXECUTED，J10-4/5/6、P04/P05及实际代码/真实账户未授权。
