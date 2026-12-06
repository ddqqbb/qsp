# QSP V4｜P03 详细数据设计候选稿

> DOCS_ONLY · P03-MIG-1，共同数据语义与 Account 逐表详细设计。固定父基线 [7f4335c0](https://github.com/ddqqbb/qsp/commit/7f4335c098d8514e37683fc4334b3386bc82392a)，Tree 6a2dad26d11d840f487f2c644164b8e1bf40d9b3。Human已认可J10-6、J10及P03临时稿联合收口、MIG-PRE-N01～08和五批路线，明确授权本文件及[WORKFLOW](../06-WORKFLOW.md#checkpoint)两文件编制。原P01/P02 HUMAN_PASS及P03 109功能/2194验收/84HTTP含5SSE/12组71方法不变。Account 21功能559验收14HTTP/4组26方法实际正文为[Account](account/README.md#functions)。本文件仅为后续正式DATABASE合入准备的新增详细设计，不覆盖[03-DATABASE](../03-DATABASE.md#table-design)、[SYSTEM](../02-SYSTEM.md#coordination)或原业务功能；MIG-2/3补P/T并联合核定，MIG-4/5另获授权。不是第二数据库规范，不执行物理DDL/代码/账户取证，全部工程NOT_EXECUTED。

[共同语义](#p03-common-data) · [Account表清单](#account-candidates) · [关系](#account-relationships) · [事务](#account-transactions) · [逐功能覆盖](#account-data-coverage) · [自检及开放责任](#mig1-closure)

<a id="p03-common-data"></a>

## 1. P03 共同数据语义与实际跨 owner 身份

继承[正式身份、数值及时间](../03-DATABASE.md#data-semantics)、[候选表格式](../03-DATABASE.md#table-design)、[资源全序](../02-SYSTEM.md#coordination)、[未知结果](../02-SYSTEM.md#operation-recovery)、[P03数据责任](../04-DEVELOPMENT.md#p03-data-detail)。下列仅具体展开已经确定的逻辑合同，物理类型/索引表达/SQL在实施方案核实；实际表的合并拆分需保全部身份、关联、完整成员、约束及原子性，不能借表名改变业务规则。暂不改变P/T/S正式或临时正文，不在MIG-1定版P/T物理候选表。

### 1.1 身份、来源和精确值

| 逻辑身份 | 候选持久表达及唯一性 | 禁止替代 |
| --- | --- | --- |
| StableAccountKey / accountRef | Account拥有的稳定不透明内部ID，唯一关联实际exchange/environment/UID命名空间/有证平台稳定账户身份；真实专属Spot子账户、关系及实际权限证据独立；accountRef不随Key、绑定或交易对变化。历史合法同身份复用；未证UID仅隔离STAGED原操作/实际环境。 | 昵称、Key尾号、裸UID跨环境、当前binding或runId；未知不分配已确认账户、不自动领资产。 |
| REAL scope / active key | (purpose=REAL,businessRunId)，原symbol及实际accountRef/environment；唯一活动资格键(StableAccountKey,symbol)，Portfolio负责原可靠占用、代次及释放。新CREATE未知先保准确稳定键及原操作。 | 不以无行、暂停、重启、窗口关闭或结束未知释放；旧账户/周期不路由当前新周期。 |
| 模拟scope | (SHADOW或BACKTEST,businessRunId)，原固定symbol/模型/固定配置引用；BT准确子运行，不是父任务。无真实账户/Key/Claim/公共BNB。 | 不为统一表填虚构REAL身份；P04真实生命周期及删除后续。 |
| REAL Order / Fill | TR-01：RealOrderKey=(真实交易所/environment/稳定账户,symbol,orderId)；RealFillRoot=(同真实账户域,symbol,tradeId)，核实际orderId；同根不同orderId为冲突。clientOrderId在原同账户环境终生不可复用，原请求无orderId仍保责任。 | 不将orderId追加到Fill唯一键制造第二成交；不以接收/页/Key或新run作事实根。 |
| 模拟成交 | SimFillRoot=(scope,simOrderId,原合法成交观察身份)；原全成/零成且不造真实tradeId。 | 不混真实根或消费公共资金。 |
| 无Fill外部流 | 原A sourceFlowRef唯一归一实际稳定账户域和真实源事件身份；经已证别名关联多端点原观察。PROCESS→SUCCESS及可靠更正同根后继。 | 不能靠金额/时间、余额差、不同来源ID大小或新观察ID推断同一事实；未证原流不生成可应用root。 |
| P经济根 | PF-01原 REAL_FILL/SIM_FILL/EXTERNAL_FLOW/AUTHORIZATION_FLOW/INITIAL_BASELINE 五类互斥。真实Fill/流身份跨原scope与公共交接不变；授权流按原准确scope+operationId；公共稳定账户首次可信基线与运行初始化各自原身份。 | 不以(scope,root)重复应用整根，不把真实USDT转入当运行本金；公共BNB不重复认领、不入运行NAV。 |
| 应用及分量 | 实际经济根下ComponentKey为稳定经济语义+准确原对象/资产/分配子身份；源/事实/目标/已消费修订、已应用精确分量独立。只对新可信目标减旧已应用分量；未知不先撤0。 | 运输ACK、最大revision、历史删除或归属转移不产生新经济根。 |
| 原请求与原买入依据 | PF-01条件表及TR-01/05：正常REAL/SHADOW QSP自动买入保实际request与不可变buy_snapshot；BT保实际模拟request及固定子运行配置，不造snapshot；后续卖出仍保原买入关联，原卖出request独立；有证外部事实可不适用；疑似QSP未知为缺证。 | 不因缺字段拒存已发生原事实，不填当前配置、裸ID、默认B或伪造外部归属。 |
| 原接纳、Claim、占用 | 原候选或本人操作恰一唯一AcceptanceKey、原intent/request、唯一REAL request/cancel Claim、同一原reservation跨公共交接。Claim不可重领，Permit只同原调用内存。 | 不建通用资源授权令牌或第二占用；不把occupied≤target作为约束拒真实迟到。 |
| 源观察/交付/原结果 | 原获取尝试acquisitionId、实际非网络流接收身份、ObservationRef+sourceRevision、DeliveryKey=(原观察,准确修订,固定目标)。原操作按真实原域及稳定键，原目标/内容为核对条件而非换键逃冲突。 | 同一原观察解释后继不造网络调用，不凭单子项ACK整页，HTTP/ACK/SSE不证明实际结果。 |

实际主定义：[PF-01～04](portfolio/ECONOMICS.md#pf-01)、[PF-39](portfolio/LIFECYCLE.md#pf-39)、[TR-01](trading/FACTS.md#tr-01)、[TR-05/08](trading/EXECUTION.md#tr-05)、[AC-01](account/SOURCE.md#ac-01)、[AC-02](account/SECURITY.md#ac-02)。MIG-2/3必须逐一落实P/T同一原身份引用及原关系，不能把候选内部ID当事实原键。

### 1.2 共用字段表示（本稿统一词典）

| 类型/记号 | 候选PostgreSQL表达与约束 |
| --- | --- |
| ID | UUID候选用于程序自分配不透明稳定ID；已确认的字符串外部ID/原operationId、opaqueRef、原源键用TEXT，完整无损、规范编码、不得复用。不得将外部ID转浮点。 |
| Rev | BIGINT正的本owner局部修订候选，达到可支持范围上限须停依赖推进而非溢出/循环；跨owner/跨source/epoch不可数值互比。外部原revision保实际无损类型。 |
| Enum / Bool | VARCHAR受控逻辑词汇 / BOOLEAN；只在真实已知状态适用时非空，不把未知编码成false、0、空集或合法状态。状态名不增加第二权威。 |
| Decimal | NUMERIC无损有限十进制或有证等价表达；原字符串/单位/精度必要时保留。禁止固定scale静默截断及JS Number回流；有证负外部异常保事实/冲突，不用正值CHECK拒原事实。 |
| Ratio | JSONB结构化{num:整数字符串,den:整数字符串}候选，正分母、约分、零0/1；可分列NUMERIC整数，实际精确比较；P/S decimal-r01适用34位HALF_EVEN仅一次投影，原精确值与版本保持。 |
| TimeUs | BIGINT UTC Unix微秒候选，源原值/单位/可能区间独立保留；UTC不证明跨源因果；绝不将缺证时间填0或默认now。 |
| Mono | BIGINT单调刻度+真实processEpoch、明确原单位；仅同实际epoch有证可比，跨重启/未知不复活期限。业务UTC与接收/获取/发布/ACK时点分开。 |
| Ref / Evidence | JSONB带类型、原owner/实际对象族/准确原身份与修订、范围、实际完整内容或可靠可读引用及Reason；必要检索/唯一键/关系提取为显式列。只放实际业务必要内容，不能仅hash、最大ID或可淘汰缓存指针；禁止跨owner私表读写。 |
| Range / Parts | JSONB结构化实际scope/资产/symbol/源边界及准确可证分量；时间区间半开[from,to)，ID区间仅有证同域使用；未知集合/顺序/边界单列Reason，不用空数组冒充完整。需要大集合的按实际子身份分行、有界读；不把无界历史塞单行。 |
| 保密边界 | Key/Secret/master、明文或敏感hash、签名URL、签名、短期材料、Permit、内部锁对象均不进DB/普通结果/日志；文件认证用原非秘密身份及实际证据，非任意可恢复秘密材料。 |

以下逐字段表使用“必”=适用该行实际存在时必填，“条件”=原用途/真实证据成立时才必填，“可空”=真实不适用或缺证（须附准确知识/Reason），默认无业务值除非明确原合同。不通过SQL默认时间、空集合或零替代真实证据。复用词典不重复精度、所有键的业务含义；具体PK列候选为ID或复合键，外部身份不使用随机ID代唯一语义。

### 1.3 共同可靠数据约束

- 候选FK仅在同owner实际保留语义允许时采用RESTRICT/明确删除顺序；跨owner为实际类型化原引用及同库公开事务/真实完整集合保护，不能因FK让旧周期、历史源删除破坏当前公共责任。若确有安全保留所需数据，保原记录或在原可靠清理事务承接真实必要内容；未知不删。不建立跨owner cascade或复制第二账本。
- REAL门→原operation排他→必要scope/control→A来源/影响→T原请求/事实→P公共及运行资本→末端真实原对象；同层按实际稳定身份全序；门→limiter，文件互斥不反取门。所有参与同库写事务真实共享连接/事务，不在门内联网/文件I/O/分页/长算/跨用户确认。读取固定同一短read-only RR或实际等价证明，最终新RC重新核原操作与完整必要资源。已读行版本一致不能证明无新增成员。实际PG约束、空键竞争、发布边界均待验。
- 不为跨owner共同资源新建全局revision/全局操作状态机。原各owner保护实际失效先于新动作；原可靠DB提交与实际门内头发布独立。不能可靠保存/发布已知限制时先禁止依赖新增路径。COMMIT未知保持原键/责任；取同一排他、真实封闭旧事务/执行者/迟到路径后以新的RC查询完整结果（获取等待与读结果不得依旧语句快照）。仅查无、超时、404、锁空、心跳、旧备份或恢复当前余额不证未成。
- T-PAGE保存原观察/覆盖/固定待交/影响/获取回执；T-MERGE归并事实/待交同事务P影响登记；T-ECON应用准确差额及原回执；目标可靠接收后释放锁再原ACK。原经济权威在P、事实在T、外部观察/身份/来源在A；A不反查T/P/S，不在本批建立额外数据库或事务协调模块。
- J10共同GET/HEAD/SSE只读，普通5s刷新不补取证、登记需求、解密、恢复或清理；现有动态keyset、各默认/上限及只读RR保真实页面范围。不能把显示分页、缓存/局部证据用作最终完整集合。普通源时效不因读取/落库/ACK/换钥刷新；后台原责任独立。临时传输数据不持久化。
- 灾后沿J10-5 B01方案A：真实数据/旧路径/连续性/不可复用及全部必要责任和唯一出口不能证即保客观禁写，A仅给自身证据；T拥有真实出口和独立解除原结果。无独立防回退账本，不许以本稿数据库约束宣称任意静默回退可检测。实际真实账户及秘密状态仍ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED。

<a id="account-candidates"></a>

## 2. Account 候选核心表

下列为C类候选物理组织，数量由实际原身份、可检索关系、独立生命周期及可靠恢复必要性导出，非要求一逻辑对象一表。优先利用原操作、原观察、原获取、原工作及实际结果，不建二次操作日志、验证任务、通用事件、永久预览或第二安全权威。表只属于Account；跨owner所需事实为原公开合同引用。实际P/T候选键、关联资源及完整原子集合MIG-2/3再联核；现不改正式DATABASE。

| 候选表 | 中文含义 | 真实用途 |
| --- | --- | --- |
| [account_identity](#table-account-identity) | 稳定账户身份 | AC-02唯一真实账户；与绑定、Key、安装及工作分离。 |
| [account_secret_store](#table-account-secret-store) | 本机存储非秘密身份 | AC-08原真实安装/数据/存储及master技术结果，关联密文文件而非保存密钥。 |
| [account_binding](#table-account-binding) | 稳定账户绑定关系 | AC-09唯一原未解绑关系及当前使用指针；DISABLED仍占原关系。 |
| [account_credential](#table-account-credential) | 不可复用凭据引用及文件状态 | AC-08/09实际文件引用、STAGED/CURRENT/DISABLED及删除知识；无密文或明文列。 |
| [account_operation](#table-account-operation) | Account原操作与可靠分量回执 | 复用A原操作/内部准确原结果，承载stage、verify、binding、disable/delete、核对登记、比较尝试、E03、混用分量、A清理参与等；不另建通用日志/验证表。 |
| [account_source_head](#table-account-source-head) | 原来源分区、影响与等待头 | A原实际来源、能力、范围、影响修订及持久私有等待；非全局READY/独立limiter。 |
| [account_source_coverage](#table-account-source-coverage) | R/C/G原范围及续接证据 | AC-04原分区范围、完整覆盖、缺口及撤回；精确实际子区间分行。 |
| [account_acquisition_demand](#table-account-acquisition-demand) | 原合法有限需求与登记 | 原requestAcquisition及内部/本人合法需求，原operation关联及登记结果；不为每次点击建独立任务。 |
| [account_acquisition_work](#table-account-acquisition-work) | 单账户有限原work | AC-05实际工作及当前范围/执行代次/续接；同一真实账户单active work。 |
| [account_acquisition_slice](#table-account-acquisition-slice) | 原有限执行片及持久计量 | 复用AC-05计量、原比较计数及真实共享边界；不建每GET预算日志。 |
| [account_acquisition](#table-account-acquisition) | 原私有获取尝试与T-PAGE原结果 | 可靠READ_HANDOFF原尝试、真实时点、预算及可能在途、原获取回执。 |
| [account_observation](#table-account-observation) | 原不可变观察及解释修订 | 原外部响应/流事件/实际证据，保持安全可复核原值，不是Trading事实或经济账。 |
| [account_delivery](#table-account-delivery) | 原固定目标可靠待交与ACK | AC-01跨提交实际原交付；原接收与运输确认，不是经济应用。 |
| [account_external_flow](#table-account-external-flow) | 真实无Fill来源身份 | A原来源归一及原证据后继，P唯一经济应用及授权。 |
| [account_flow_alias](#table-account-flow-alias) | 真实流别名关联 | 同原真实流多端点/实际身份域的唯一映射，防不同原观察形成重复根；非第二流账。 |
| [account_reconciliation_result](#table-account-reconciliation-result) | 原可靠核清结果 | AC-06/07原比较固定内容/结果及适用性，历史结论非当前许可。 |
| [account_reconciliation_difference](#table-account-reconciliation-difference) | 真实差异及原值 | 原结果内准确差异/已证相等、部分、冲突及归属候选范围。 |
| [account_attribution_candidate](#table-account-attribution-candidate) | 实际可证归属候选 | 原差异内实际允许选择及证据，非任意金额编辑或审批。 |
| [account_reconciliation_evidence](#table-account-reconciliation-evidence) | 核清原证据有界关联 | 原结果/差异/候选需要的实际不可变值或可靠引用；仅必要关联，避免大集合复制/无限单行JSON。 |
| [account_restriction](#table-account-restriction) | 原Account独立原因与影响 | 原来源/身份/秘密/持续混用等真实保护及实际影响；不代T灾后守卫或P风险/S控制。 |
| [account_mixing_release](#table-account-mixing-release) | 原逐运行混用解除证明 | AC-10/ST-22原逐运行实际解除、原因生效代次及可证作用范围；复用A原操作分量回执。 |

表级选择说明：独立表是必要不同原身份/多值关系/可独立恢复或有界分页的候选承载；验证/比较尝试/敏感操作阶段复用原operation；source能力和真实等待复用source_head及原观察；覆盖按实际分区子范围；work/demand/slice/acquisition因原身份、真实计量与终结独立而分开；flow_alias与原流为多对一已证身份关系；difference/candidate/evidence仅实际原比较必要分量，不要求永久留全部历史；mixing_release因每个scope/原因代次独立而不是全账户布尔值。所有表拆并可有证等价优化，不增第二权威或放宽任何原业务约束。没有新外部获取/接口或安全规则。

<a id="table-account-identity"></a>

### account_identity — 稳定账户身份

AC-02唯一真实账户；与绑定、Key、安装及工作分离。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必；不可复用 | 内部稳定accountRef，非凭据/运行 |
| exchange | TEXT | 必 | 真实交易所原命名空间 |
| environment | TEXT | 必 | 实际生产/测试等真实环境，永不混用 |
| uid_namespace | TEXT | 必；有证 | 实际源身份命名空间 |
| external_uid | TEXT | 必；有证 | 原外部UID无损字符串 |
| identity_evidence | Evidence | 必 | 专属Spot子账户、真实主子关系及平台身份依据；原证据时点/版本、可知缺口 |
| identity_revision | Rev | 必 | 准确身份/关系及实际相关修订 |
| created_by_operation | Ref | 条件 | 首次真实身份建立的原验证/可靠操作 |
| created_at | TimeUs | 必 | 原可靠建立业务边界 |
| current_impact_ref | Ref | 条件 | 实际A安全/来源影响资源引用，不是当前交易许可 |
| identity_restrictions | Ref | 条件 | 原有身份受限原因引用，不复制核清或绑定状态 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(account_id)；UQ(exchange,environment,uid_namespace,external_uid)，仅有证稳定身份入本表；未知STAGED保原操作/观察隔离。UQ域需源能力实证，真实冲突不能自动归并。 |
| 关系与必要索引 | 按真实域唯一查及accountRef查；历史绑定/流/源/work引用本ID；新身份解析及单work保护使用已有稳定身份资源；不跨owner私表。 |
| 创建、更新及清理 | 稳定身份首次有证后建立；换钥/解绑/再绑定不重建或重置经济；身份证据后继按原revision及影响发布；有必要历史及原防重责任继续保留。 |

功能与验收：[AC-02](account/SECURITY.md#ac-02) · [AC-09](account/SECURITY.md#ac-09) · [AC-14](account/SECURITY.md#ac-14) · [PF-01](portfolio/ECONOMICS.md#pf-01)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-secret-store"></a>

### account_secret_store — 本机存储非秘密身份

AC-08原真实安装/数据/存储及master技术结果，关联密文文件而非保存密钥。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| store_id | ID | 必；不可复用 | 稳定storeRef |
| installation_id | ID | 必 | 实际安装身份 |
| data_identity | Ref | 必 | 实际数据身份/受控秘密根及文件系统身份的安全后端引用 |
| store_revision | Rev | 必 | 真实存储及技术保护修订 |
| active_relation | Enum | 必 | 原活动存储、原可靠封闭/未知；未知不得开第二存储 |
| format_version | INTEGER | 必；原v1 | QSPCRED1认证格式标识 |
| algorithm_id | INTEGER | 必；原1 | AES-256-GCM唯一原配置 |
| key_id | BYTEA | 条件；32字节 | 原SHA-256(master)非秘密关联；仅原已登记预期或实际认证值，非明文hash |
| master_init_operation | Ref | 条件 | 原初始化操作及其准确预期keyId/实际阶段 |
| master_outcome | Enum | 必 | 原技术知识：预期/已证可靠/UNKNOWN/不可用；不造可用master |
| file_identity_evidence | Evidence | 条件 | 可靠无覆盖发布、同步/权限/原实际文件身份及回读依据；不外泄路径 |
| publication_generation | Rev | 必 | 原文件发布/取用栅栏实际代次 |
| closure_evidence | Evidence | 条件 | 旧存储/旧执行路径封闭与实际不确定边界 |
| updated_at | TimeUs | 必 | 实际可靠状态边界 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(store_id)；原安装/data实际同域最多一个活动/未证封闭存储占资格（候选条件唯一），未知仍阻新；不可用不等空。初始化原操作唯一关联预期keyId；新keyId不得覆写已成立原master。 |
| 关系与必要索引 | 索引(installation_id,active_relation)、master_init_operation；原credential引用store。实际OS终生FileLock及原数据身份独立，不由DB唯一代替。 |
| 创建、更新及清理 | 仅原可信空存储首次初始化或本人明确独立新存储授权；预期→文件可靠发布→DB技术结果各阶段；旧不可用不重建；非秘密引用及原操作安全保留，实际文件独立管理。 |

功能与验收：[AC-08](account/SECURITY.md#ac-08) · [AC-13](account/SECURITY.md#ac-13) · [AC-20](account/RECONCILIATION.md#ac-20)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-binding"></a>

### account_binding — 稳定账户绑定关系

AC-09唯一原未解绑关系及当前使用指针；DISABLED仍占原关系。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| binding_id | ID | 必；不可复用 | 原bindingRef |
| installation_id | ID | 必 | 实际本程序安装域 |
| account_id | ID | 必 | 有证稳定身份 |
| binding_revision | Rev | 必 | 实际绑定关系修订 |
| lifecycle | Enum | 必 | ACTIVE/DISABLED/DETACHED；原结果未知以实际保护独立表达 |
| current_credential_ref | TEXT | 条件 | 真实当前使用指针或原保留停用指针，允许不适用；非当前可用布尔 |
| current_credential_revision | Rev | 条件 | 准确原凭据版本/关系依据 |
| expected_relation_evidence | Evidence | 必 | 实际专属关系、环境与本人原确认引用 |
| usage_generation | Rev | 必 | 原当前使用/工作/材料准入栅栏 |
| initial_bind_operation | Ref | 必 | 本原绑定建立确认 |
| last_change_operation | Ref | 条件 | 原可靠变更/停用/解绑回执 |
| detached_at | TimeUs | 条件 | 仅可靠安全解绑后真实边界 |
| closure_evidence | Evidence | 条件 | 实际终结、真实范围及未决保护/核清证据引用 |
| updated_at | TimeUs | 必 | 可靠关系变更时点 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(binding_id)；同实际程序域至多一尚未可靠DETACHED的绑定（含DISABLED及未知占用）；同账户可有历史多次绑定；current指针必须核准确store、account、credential及真实修订；不得仅按ACTIVE唯一。 |
| 关系与必要索引 | 索引(installation_id,lifecycle)、(account_id,binding_id)、current_credential_ref；FK本A稳定身份，原credential关系不允许无证跨环境；初次无绑定的竞争在原安装/身份稳定资源及共同门保护。 |
| 创建、更新及清理 | INITIAL_BIND建立；可信同UID换钥同一事务切指针/撤旧资格/原影响与回执；停用不等解绑；DETACHED仅原完整退出确认可靠成立；保历史身份及必要旧指针/回执。 |

功能与验收：[AC-09](account/SECURITY.md#ac-09) · [TR-33/34](trading/ACCOUNT-BINDING.md#tr-33) · [AC-12/15](account/SECURITY.md#ac-12)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-credential"></a>

### account_credential — 不可复用凭据引用及文件状态

AC-08/09实际文件引用、STAGED/CURRENT/DISABLED及删除知识；无密文或明文列。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| credential_ref | TEXT | 必；不可复用后端路径段 | 原opaque ref；固定原文件名规则，前端不传路径 |
| credential_revision | Rev | 必 | 原认证文件不可变版本；不得为停用改写AAD原版本 |
| store_id | ID | 必 | 真实原存储 |
| installation_id | ID | 必 | 准确原安装 |
| exchange | TEXT | 必 | 原认证域 |
| environment | TEXT | 必 | 原认证域 |
| key_id | BYTEA | 必；32字节 | 原实际认证记录关联摘要 |
| stage_operation_id | TEXT | 必 | 唯一原stage键关联 |
| account_id | ID | 条件 | 仅原可靠有证归属，尚未证可空 |
| binding_id | ID | 条件 | 真实原关系；历史不得迁到另一账户 |
| lifecycle | Enum | 必 | STAGED/CURRENT/DISABLED；预留未成仅operation内，不以虚构STAGED占位 |
| relationship_revision | Rev | 必 | 可变关联/使用/状态修订，与不可变文件revision分离 |
| use_fence | Rev | 必 | 实际文件发布/材料使用准入代次 |
| file_state | Enum | 必 | PRESENT_PROVEN/UNKNOWN/DELETE_PENDING/DELETED_PROVEN |
| authenticated_file_ref | Evidence | 条件 | 原认证格式、实际文件身份/可靠发布与回读证据；非可重放认证材料 |
| last_verification_ref | Ref | 条件 | 原验证回执及真实适用性，不等当前授权 |
| disabled_operation_ref | Ref | 条件 | 原撤使用资格与对应真实栅栏 |
| delete_operation_ref | Ref | 条件 | 原唯一删除操作/停用阶段与真实缺失证据 |
| file_evidence_at | TimeUs | 条件 | 最后已存技术知识时点，不作现场检查 |
| closure_evidence | Evidence | 条件 | 旧发布、取用、迟到DB路径实际封闭或缺证 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(credential_ref)；UQ(stage_operation_id在实际A原本人操作域)；精确(file ref,原revision,store,installation,environment,keyId)固定。原当前指针+实际CURRENT集合在同事务核唯一（候选同实际程序域条件UQ）；不可恢复旧DISABLED引用。 |
| 关系与必要索引 | 索引(store_id,credential_ref)、(account_id,binding_id,lifecycle)、(binding_id,lifecycle)；与绑定当前指针互核，真实必要FK非循环级联。预留ref由原操作的唯一约束保不复用，不能因未生成credential行就重分配。 |
| 创建、更新及清理 | 可靠发布文件且新RC原STAGED提交才建立；验证不自动激活；停用可靠封口后独立文件删除、目录同步及短事务记录DELETED_PROVEN；历史ref与原安全责任保留。 |

功能与验收：[AC-08](account/SECURITY.md#ac-08) · [AC-13～16](account/SECURITY.md#ac-13)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-operation"></a>

### account_operation — Account原操作与可靠分量回执

复用A原操作/内部准确原结果，承载stage、verify、binding、disable/delete、核对登记、比较尝试、E03、混用分量、A清理参与等；不另建通用日志/验证表。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_domain | Enum | 必 | 原实际操作域；本人安全/核对原键共享既有冲突语义，内部获取/比较等原身份不可由客户端选择逃冲突 |
| operation_id | TEXT | 必 | 真实原逻辑操作键（本人原operationId或合法内部原键） |
| kind | Enum | 必；不可变 | 原动作类型，不参加本人同键异内容规避唯一 |
| account_id | ID | 条件 | 原可靠账户；无UID安全/有限验证可空 |
| installation_id | ID | 条件 | 安装/存储动作真实域 |
| environment | TEXT | 必 | 原真实环境 |
| target_identity | Ref | 必 | 准确原store/binding/credential/work/差异候选/原因/原scope等目标及原修订；非运行不造scope |
| canonical_nonsecret_content | Evidence | 必 | 真实完整规范非秘密内容/可靠确认引用；stage禁止明文及明文hash |
| reserved_credential_ref | TEXT | 条件；唯一 | stage原可靠预留不可复用ref；非STAGED行 |
| reserved_credential_revision | Rev | 条件 | 预留原不可变文件版本 |
| execution_generation | Ref | 条件 | 实际原执行代次及适用原准入/封闭 |
| phase_evidence | Evidence | 条件 | 原master预期/发布、stage预留/可靠发布/DB、delete停用/封闭/文件/DB或实际原阶段，分量实际结果非新业务状态机 |
| result_knowledge | Enum | 必 | 原可靠已成/明确拒绝/未定/未知；实际外层提交与发布条件独立 |
| receipt | Evidence | 条件 | 原安全/VerificationReceipt/BindingChangeReceipt/AttributionReceipt等实际原非秘密内容或准确分量引用 |
| work_ref | Ref | 条件 | 原需求/work/attempt真实引用（如适用），不造新工作 |
| attempt_id | ID | 条件；唯一 | 实际已计量比较尝试原身份，原work/slice与序关联 |
| observed_at | TimeUs | 条件 | 原验证/确认实际证据或业务时点；不作为源新鲜度 |
| committed_effect_ref | Ref | 条件 | 本owner实际原可靠分量与外层原子集合依据/实际发布知识 |
| closure_evidence | Evidence | 条件 | 旧执行者/文件/DB/获取迟到路径封闭与必要防重 |
| revision | Rev | 必 | 原操作实际结果/阶段修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(原operation_domain,operation_id)；本人键按原共同实际域唯一，不把kind、target或当前Key加为另键；UQ(reserved_credential_ref)适用stage，UQ(attempt_id)适用比较；跨owner原同一操作分量关联准确原外层域，不重复建立本人回执权威。 |
| 关系与必要索引 | 按原本人operationId+实际域查询，(account_id,kind,operation_id)、(installation_id,kind,operation_id)、work/attempt必要索引；绑定/E03由T/P编排但A原分量/原A回执仍唯一；ST-22混用分量关联原S operation，TR-36独立解除回执T唯一。 |
| 创建、更新及清理 | 原合法命令在实际事务登记/完成；敏感stage同键等价仅显式原命令安全认证内存核实际秘密，密文失效时不能证等价；已知历史原回执独立当前目标；不为GET复原已删显示，不删未清/防重必需记录。 |

功能与验收：[AC-08/09](account/SECURITY.md#ac-08) · [AC-12](account/SECURITY.md#ac-12) · [AC-17](account/SOURCE.md#ac-17) · [AC-06/07](account/RECONCILIATION.md#ac-06) · [AC-10](account/RECONCILIATION.md#ac-10)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-source-head"></a>

### account_source_head — 原来源分区、影响与等待头

A原实际来源、能力、范围、影响修订及持久私有等待；非全局READY/独立limiter。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| source_head_id | ID | 必 | 实际稳定分区/保护资源键内部引用 |
| owner_domain | Enum | 必 | 真实账户来源、隔离验证来源、实际A私有来源等待维度；互斥，不造UID |
| account_id | ID | 条件 | 有证账户来源必有；隔离域非必 |
| isolation_ref | Ref | 条件 | 未知STAGED/原预期绑定及合法验证域，独立于已证账户 |
| source_partition_key | TEXT | 必 | 规范真实sourceKind、实际过滤/asset/symbol/方向、源能力语义及环境；等待域真实共享sourceKey/维度，不以账户/Key分池 |
| environment | TEXT | 条件 | 实际适用环境；等待共享实际域证据独立 |
| scope_range | Range | 必 | 真实准确范围/不可缩小未知范围；不以当前run限外单 |
| capability_revision | Rev | 条件 | 实际来源能力/适配语义修订 |
| capability_evidence_ref | Evidence | 条件 | 原证据引用含端点/过滤/保留期、排序/字段/单位、原逻辑边界能力、权重/权限 |
| current_observation_refs | Ref | 条件 | 仅实际当前合法分量引用，旧Key晚响应不得更新当前资格 |
| source_revision | Rev | 必 | 实际已发布来源头 |
| coverage_revision | Rev | 必 | 实际R/C/G影响修订 |
| impact_revision | Rev | 必 | 真实来源/未存/影响及必要完整成员变化头 |
| impact_evidence | Evidence | 条件 | 实际受影响范围、未证范围及原保护原因/责任引用，不猜0 |
| stream_epoch_ref | Ref | 条件 | 实际私有流订阅/连接代次及旧路径知识；订阅ID不跨连接全局使用 |
| failure_level | INTEGER | 条件；非负 | 原连续失败与对应实际维度，非普通显示失败 |
| wait_evidence | Evidence | 条件 | 429/418/Retry-After、实际源预算限制、未知等待/原封闭依据，保真实原因 |
| not_before | TimeUs | 条件 | 仅真实可证等待边界；未知不填时间 |
| updated_at | TimeUs | 必 | 实际可靠发布边界，不刷新原requestStart |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(source_head_id)；UQ(实际owner_domain+规范完整分区身份)；分区键不得仅hash，原源语义与真实授权域核准。实际相关成员新增/撤回与头同保护；等待域跨work/Key持续，不能为每Key创建独立共享额度。 |
| 关系与必要索引 | 索引(account_id,source_partition_key)、实际源等待维度、当前待核范围；引用真实观察/coverage/restriction；实际Market/私有/写共享sourceKey与原limiter合取，A只持自身实际等待证据，不另立全局计量权威。 |
| 创建、更新及清理 | 来源证据与可靠失效同事务推进，必要头发布先于新交接；能力更正撤错误C保原观察；源/等待未知保限制；无实际使用可释放临时连接，不删未清缺口/必要安全证据。 |

功能与验收：[AC-01/04/05](account/SOURCE.md#ac-01) · [AC-03](account/SECURITY.md#ac-03) · [AC-06/07](account/RECONCILIATION.md#ac-06)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-source-coverage"></a>

### account_source_coverage — R/C/G原范围及续接证据

AC-04原分区范围、完整覆盖、缺口及撤回；精确实际子区间分行。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| coverage_id | ID | 必；稳定 | 原实际范围/证据子身份 |
| source_head_id | ID | 必 | 准确真实分区 |
| work_id | ID | 条件 | R或原续接实际固定work；C可按已证适用范围复用，不绑当前work |
| role | Enum | 必 | REQUIRED/PROVEN/GAP原R/C/G语义 |
| coverage_revision | Rev | 必 | 本准确范围/证据修订 |
| required_ref | Ref | 条件 | 真实原R及其固定动作/范围/证明目标关联 |
| range_kind | Enum | 必 | TIME/ID/POINT/SNAPSHOT/UNKNOWN_SET等适用边界形态 |
| from_us | TimeUs | 条件 | TIME明确半开下界 |
| to_us | TimeUs | 条件 | TIME明确半开上界 |
| id_or_point_boundary | Evidence | 条件 | 有证ID域/实际点或快照；无同域排序不造范围 |
| scope_filter | Range | 必 | 实际asset/symbol/方向/源/完整性语义 |
| capability_revision | Rev | 条件；已证C必有 | 实际可证源能力/适配版本；未知版本保原范围和Reason，不能作C |
| evidence_refs | Evidence | 条件 | 真实原获取/观察/覆盖依据及包含判据 |
| continuation | Ref | 条件 | 真实可证下一步/原父分区未完，未知原因保留 |
| reason | Evidence | 条件 | G或撤回必须有实际原因/未知非区间维度 |
| old_gap_order | Ref | 条件 | 真实最早旧G边界/身份，排序不虚构外部先后 |
| supersession_ref | Ref | 条件 | 有证C撤回/合法后继及原依据，不删已存事实 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(coverage_id)；同实际分区、role、固定原范围/原证据身份唯一（正常合并/分割按原关系，不允许伪造完整前缀）；TIME为from<to，ID/点/未知互斥；PROVEN必须真实证据，G不强行数值化；不要求C单调。 |
| 关系与必要索引 | 索引(source_head_id,role,from_us,coverage_id)、(work_id,role,coverage_id)、旧G真实稳定排序；按分区同真实语义合并/撤回，原C/G关系保准确证据，不靠最大游标。 |
| 创建、更新及清理 | T-PAGE原内容与可靠C/G/续接及影响同事务；能力更正只撤错证据；有界计划分割保父R及未处理范围，实际已证独立区间保留；清理仅真正不再需要且证据依赖完整证明。 |

功能与验收：[AC-04](account/SOURCE.md#ac-04) · [AC-05](account/SOURCE.md#ac-05) · [AC-18](account/SOURCE.md#ac-18)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition-demand"></a>

### account_acquisition_demand — 原合法有限需求与登记

原requestAcquisition及内部/本人合法需求，原operation关联及登记结果；不为每次点击建独立任务。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| demand_id | ID | 必 | 原稳定需求ID |
| account_id | ID | 条件 | 已证真实账户；未知验证仅隔离域 |
| isolation_ref | Ref | 条件 | 真实STAGED/预期关系/原有限验证 |
| caller_owner | Enum | 必 | 实际合法A内部或T原后端，不允许模拟/P私有取证 |
| purpose | Enum | 必 | 实际原合法用途 |
| original_ref | Ref | 必 | 原operation/请求/取消/核对/验证实际身份及原确认 |
| canonical_content | Evidence | 必 | 固定原规范非秘密需求内容、实际范围/原依赖 |
| required_scope | Range | 必 | 准确固定R及原因/能力；不由前端缩全集 |
| expected_basis | Ref | 条件 | 原绑定/凭据/能力/头/原必要修订 |
| work_id | ID | 条件 | 实际共享/已登记原work，尚无work不填 |
| satisfied_ref | Evidence | 条件 | 真实原已有满足证据或后继续接；不等许可 |
| registration_result | Enum | 必 | 原可靠登记/共享/已有/DEFERRED/拒绝/冲突/未知的真实知识 |
| registration_receipt_ref | Ref | 条件 | 原登记及可靠结果；本人AC-17与原A operation同提交 |
| revision | Rev | 必 | 实际登记修订 |
| created_at | TimeUs | 必 | 原真实登记边界 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(demand_id)；同真实caller原需求键/完整内容复用，异内容冲突；本人AC-17原operation唯一关联准确合法需求（必要T补范围为原稳定父需求+固定实际范围关联，不另立用户任务）。 |
| 关系与必要索引 | 索引(account_id,work_id,demand_id)、真实原operation/责任、未满足/续接；原需求关联work必须真实兼容，不把不存在/未可靠登记work填值。 |
| 创建、更新及清理 | 仅合法原显式入口/实际后台触发登记；兼容JOIN复用已耗计量，不因关闭页或重复登记新起；真实未成保原责任，安全保留必要登记与原后继。 |

功能与验收：[AC-05](account/SOURCE.md#ac-05) · [AC-14](account/SECURITY.md#ac-14) · [AC-17/18](account/SOURCE.md#ac-17)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition-work"></a>

### account_acquisition_work — 单账户有限原work

AC-05实际工作及当前范围/执行代次/续接；同一真实账户单active work。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| work_id | ID | 必；不可复用 | 原有界工作 |
| account_id | ID | 条件 | 准确已证稳定账户 |
| isolation_ref | Ref | 条件 | 原未证STAGED有限验证及预期同账户关联 |
| execution_generation | Ref | 必 | 真实原执行者/代次及合法当前路径 |
| work_revision | Rev | 必 | 实际工作/范围/结果修订 |
| holds_active_slot | Bool | 必；实际资格 | 原尚未实际封闭的active work/可能在途责任仍占；不得由时间自动释放 |
| fixed_plan | Range | 必 | 最多16实际有限端点范围及真实24h或更严限制/点和有证ID停止边界 |
| remaining_scope | Range | 必 | 实际尚需范围/续接及缺证，不猜空 |
| coverage_refs | Ref | 条件 | 实际R/C/G和已存观察/待交/原责任引用 |
| current_slice_id | ID | 条件 | 真实当前原slice；不造新时限 |
| status | Enum | 必 | 原继续/等待/真实终止及实际失败/未知知识 |
| comparison_need | Evidence | 条件 | 真实需T补范围/比较的实际原范围和触发；只读发现不占次数 |
| termination_evidence | Evidence | 条件 | 真实终结及原路径/计量/未清责任保留，未知不能释放 |
| successor_ref | Ref | 条件 | 真实合法后继原work或续接关联 |
| updated_at | TimeUs | 必 | 真实可靠进度时点 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(work_id)；有证账户候选部分UQ(account_id WHERE holds_active_slot)，持久保护包含未封闭未知。未证验证域通过原安装/预期绑定/实际可能账户共享稳定资源防重；无法缩小可能同账户时不并开普通work/请求。确认稳定身份只关联原工作及原已耗，不清计量或复制工作。 |
| 关系与必要索引 | 索引(account_id,holds_active_slot)、(account_id,work_id)、真实需比较/续接可查；FK demand/work/slice采用实际先后不级联；原绑定/工作代次及真实完整集合在A资源位置核。 |
| 创建、更新及清理 | 原合法固定范围首次登记/共享，真实slice推进；原工作可靠终止/失败保G与未决，且旧路径封闭才可释放；不因换Key、时间、会话或预算耗尽直接生成新并行worker。 |

功能与验收：[AC-05](account/SOURCE.md#ac-05) · [AC-06](account/RECONCILIATION.md#ac-06) · [AC-11](account/RECONCILIATION.md#ac-11)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition-slice"></a>

### account_acquisition_slice — 原有限执行片及持久计量

复用AC-05计量、原比较计数及真实共享边界；不建每GET预算日志。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| slice_id | ID | 必 | 原slice身份 |
| work_id | ID | 必 | 准确原work |
| execution_generation | Ref | 必 | 真实原执行代次 |
| process_epoch | ID | 必 | 原单调时钟域 |
| started_mono | Mono | 必 | 真实slice开始 |
| deadline_mono | Mono | 必 | 原真实单调期限，≤30s；旧epoch未知不恢复 |
| page_attempts | INTEGER | 必；0..8 | 实际获准数据页尝试计，失败/重试/未知保已耗 |
| private_read_attempts | INTEGER | 必；0..12 | 全部实际私有读尝试计，页包含其中 |
| comparison_attempts | INTEGER | 必；0..2 | 实际beginComparisonAttempt可靠登记前计 |
| elapsed_evidence | Evidence | 条件 | 实际累计时间/时限知识，不从重启now补 |
| shared_budget_basis | Evidence | 必；实际新出站需证 | 原真实各共享维度，slice开始已证剩余量及20%下取整累计上界 |
| shared_budget_used | Parts | 必；按原真实维度 | 实际已占及可能占用，未知不退款 |
| old_gap_reservation | Evidence | 条件 | 最早旧G预留至少2页及实际可用/原因 |
| failure_wait_ref | Ref | 条件 | 原实际失败/持久等待头引用，非slice可重置状态 |
| end_evidence | Evidence | 条件 | 原真实到限/等待/终止与未完/旧路径封闭 |
| revision | Rev | 必 | 实际计量与进度修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(slice_id)，同work实际唯一当前执行片由原work指针/代次保护；page_attempts≤private_read_attempts；计量原尝试可靠记录与原页/acquisition关联；≤8/12/2为原候选实际准入计量上限，不能凭异常超限拒存真实已经发生的获取/计量证据。真实违反上限或实际已耗不可证时，在原shared_budget_used、elapsed_evidence、end_evidence及相关原尝试保存真实异常/可能耗用，禁止新出站；不能把已耗截成上限后冒称正常剩余额度。实际物理CHECK须保证合法新登记且不妨碍异常原事实保存，待工程验证。 |
| 关系与必要索引 | 索引(work_id,slice_id)、原当前/代次；页原重试次数按同slice+规范pageRangeKey的实际acquisition唯一尝试核，不复制无限计数历史。等待属于原source head，不随slice终止删除。 |
| 创建、更新及清理 | 新合法slice由原work实际允许时建立，真实期限、预算/计量与原尝试同提交；旧epoch不新出站，不退款未知；终结不等工作/核清完成，原计量/等待/旧G必要证据保留。 |

功能与验收：[AC-05预算](account/SOURCE.md#acquisition-budget) · [AC-06尝试](account/RECONCILIATION.md#comparison-work) · [AC-11](account/RECONCILIATION.md#ac-11)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-acquisition"></a>

### account_acquisition — 原私有获取尝试与T-PAGE原结果

可靠READ_HANDOFF原尝试、真实时点、预算及可能在途、原获取回执。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| acquisition_id | ID | 必；不可复用 | 实际获准尝试前固定原身份 |
| work_id | ID | 必 | 准确原合法工作 |
| slice_id | ID | 必 | 本次实际计量片 |
| account_id | ID | 条件 | 真实已证稳定域，未知验证隔离 |
| isolation_ref | Ref | 条件 | 原真实验证隔离域 |
| page_range_key | TEXT | 必 | 完整规范端点/参数/范围/能力语义，不含签名/重试次数/Key尾号 |
| attempt_no | INTEGER | 必；1或2适用页 | 原同slice同页首试/唯一再试 |
| source_head_id | ID | 条件 | 实际来源分区或等待/能力依据 |
| authorization_context | Evidence | 必 | 实际合法原用途、绑定/credential与代次、实际权限/范围、完整原非秘密依据 |
| budget_charge | Evidence | 必 | 真实获准尝试计量、各共享维度及原计量身份 |
| holds_inflight | Bool | 必 | 原已占或可能在途；未知不并开 |
| handoff_knowledge | Enum | 必 | 真实已交接/有证未交接/UNKNOWN分量，非H/Claim |
| request_start_mono | Mono | 条件 | 真实外部获取开始才有，含processEpoch |
| source_request_time | TimeUs | 条件 | 可证真实UTC映射/源请求边界，不代Mono |
| response_evidence | Evidence | 条件 | 实际响应/失败原引用及接收时间；尚无不造空页 |
| save_receipt | Evidence | 条件 | 原T-PAGE可靠观察/覆盖/待交/回执引用或真实失败/未知 |
| closure_evidence | Evidence | 条件 | 实际旧调用/网络/回调/DB路径封闭，晚事实安全接收依据 |
| revision | Rev | 必 | 真实原尝试及结果修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(acquisition_id)；同(slice_id,page_range_key,attempt_no)唯一，页首试+一次再试；同已证真实账户最多一仍占在途（候选条件UQ）；未证STAGED以真实可能共享账户及原资源保护，不把隔离key当第二池。旧未知未封不释放，原acquisition不重出站。 |
| 关系与必要索引 | 索引(work_id,slice_id,acquisition_id)、(slice_id,page_range_key,attempt_no)、(account_id,holds_inflight)；原观察引用真实获取；实际stream接收不计为网络请求，但订阅控制实际获准尝试仍本原工作计量。 |
| 创建、更新及清理 | 原预算及可能在途可靠登记后同调用连续保护才一次READ_HANDOFF；网络门外；T-PAGE原内容与工作进度原子更新，不再扣同一预算；失败/未知/晚响应保原身份，旧代次不推进当前work。安全保留必要获取结果及封闭证据。 |

功能与验收：[AC-01](account/SOURCE.md#ac-01) · [AC-05交接](account/SOURCE.md#read-handoff) · [AC-14](account/SECURITY.md#ac-14) · [AC-18](account/SOURCE.md#ac-18)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-observation"></a>

### account_observation — 原不可变观察及解释修订

原外部响应/流事件/实际证据，保持安全可复核原值，不是Trading事实或经济账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| observation_id | ID | 必；稳定 | 原ObservationRef身份 |
| source_revision | Rev | 必 | 准确该原观察修订；解释后继不改原原始内容 |
| account_id | ID | 条件 | 有证原稳定账户；未证阶段隔离 |
| isolation_ref | Ref | 条件 | 原STAGED验证/未证来源域 |
| source_head_id | ID | 必 | 真实原来源/能力分区 |
| acquisition_id | ID | 条件 | 实际原网络获取（解释后继引用同原获取），流接收无假acquisition |
| stream_origin | Ref | 条件 | 原流epoch/实际原接收身份及有证源序，和获取互斥原来源形态 |
| original_part_key | TEXT | 必 | 真实原输入内稳定观察/子范围身份；重送不造新事实 |
| raw_content | Evidence | 条件 | 原安全可复核不可变业务正文或真实可读引用；剔除认证材料但保必要无损值、原单位、实际覆盖 |
| raw_revision_ref | Ref | 条件 | 解释后继引用原不可变原始内容/准确修订，不复制/覆盖 |
| source_scope | Range | 必 | 原准确asset/symbol/实际边界及未知分量 |
| source_time_evidence | Evidence | 必 | 实际原业务时间/单位/可能区间及可知时点，缺证有Reason |
| received_at | TimeUs | 条件 | 实际接收时点 |
| request_start_ref | Ref | 条件 | 真实原获取Mono/epoch；解释/落库/ACK不刷新 |
| binding_credential_ref | Ref | 条件 | 原合法交接实际凭据/绑定/能力/适配版本 |
| attribution_operation_ref | Ref | 条件 | 真实解释后继原确认/有证自动归属及实际后继依据 |
| knowledge | Enum | 必 | 真实值/部分/未知/冲突/不可用分量 |
| coverage_impact_ref | Evidence | 条件 | 原已证C/G及实际影响/固定交付子范围 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(observation_id,source_revision)；同一原获取+真实part原始内容身份、或原流epoch+实际接收身份唯一原观察；解释后继按原operation+原观察后继修订唯一，不以同acquisition异内容覆盖。缺原稳定事件身份仅保真实观察与未知，不据此认重复经济。 |
| 关系与必要索引 | 索引(acquisition_id,original_part_key)、(source_head_id,observation_id,source_revision)、(account_id,received_at,observation_id)、真实流域与原解释操作；必要原内容/实际范围不可只存hash。原始业务字段及证据保后端，不暴露敏感报文。 |
| 创建、更新及清理 | T-PAGE原可靠保存/影响/待交；已合法旧Key晚事实可存历史，不刷新新资格；有证隔离身份归属后按同原观察真实后继进入合法交付。原必要观察/源防重及共享引用不随旧周期清理。 |

功能与验收：[AC-01/04](account/SOURCE.md#ac-01) · [AC-07归属](account/RECONCILIATION.md#attribution-resolution) · [AC-19](account/RECONCILIATION.md#ac-19)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-delivery"></a>

### account_delivery — 原固定目标可靠待交与ACK

AC-01跨提交实际原交付；原接收与运输确认，不是经济应用。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| observation_id | ID | 必 | 准确原观察 |
| source_revision | Rev | 必 | 准确原观察修订 |
| target_owner | Enum | 必 | TRADING或PORTFOLIO，真实固定目标 |
| account_id | ID | 必；有证 | 实际原稳定账户，未知身份隔离不交付 |
| delivery_range | Range | 必 | 实际固定目标完整所需子范围及有证映射 |
| source_flow_ref | ID | 条件 | 真实无Fill原流；不得为未证关联造流 |
| impact_ref | Ref | 必 | 原来源/实际未清影响与相关头 |
| delivery_state | Enum | 必 | 原可靠待交/实际已证接收/ACK及未知分开；不表示核清 |
| accepted_receipt | Evidence | 条件 | 目标实际可靠接收回执、准确范围/修订，不接受客户端声明 |
| ack_receipt | Evidence | 条件 | 原DeliveryKey准确接收/ACK结果知识 |
| ack_at | TimeUs | 条件 | 可靠原ACK实际提交边界，不改源时效 |
| revision | Rev | 必 | 本原交付/ACK修订 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(observation_id,source_revision,target_owner)，同目标固定实际完整交付范围，不按刷新新立交付。多个真实目标各自分量，ACK仅核完整所需接收范围；旧revision ACK不得更新新revision。 |
| 关系与必要索引 | FK原观察复合键（保实际必要原记录，限制删除）；索引(account_id,target_owner,delivery_state,observation_id,source_revision)及真实未清扫描顺序。目标跨owner原回执安全引用，不读T/P私表。 |
| 创建、更新及清理 | 与原T-PAGE同提交建立；可靠接收后释放锁再原ACK；ACK未知查原key、旧ACK保后继，未证不得结束责任。已确认历史可按真实安全保留范围精简，不删必要防重/引用或重立待交。 |

功能与验收：[AC-01](account/SOURCE.md#ac-01) · [AC-11](account/RECONCILIATION.md#ac-11) · [TR-03/04](trading/FACTS.md#tr-03) · [PF-04](portfolio/ECONOMICS.md#pf-04)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-external-flow"></a>

### account_external_flow — 真实无Fill来源身份

A原来源归一及原证据后继，P唯一经济应用及授权。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| source_flow_ref | ID | 必；不可复用 | 原真实流稳定内部引用 |
| account_id | ID | 必 | 有证原稳定域 |
| event_namespace | TEXT | 必；有证 | 实际可证规范事件身份域，含必要原命名空间与方向/分区语义 |
| event_identity | TEXT | 必；有证 | 真实无损规范原事件键；完整实际身份与证据可复核，不以hash、金额时间匹配 |
| asset | TEXT | 条件 | 实际原币，未证保Reason |
| signed_quantity | Decimal | 条件 | 真实原币有符号数量，缺证不填0 |
| direction_state | Evidence | 必 | 实际转入/转出、状态PROCESS/SUCCESS/FAILURE及有证后继、Spot实际影响范围 |
| business_boundary | Evidence | 条件 | 真实实际生效时点/顺序、原源单位与证据，不把time当到账证明 |
| source_revision_ref | Ref | 必 | 当前真实原来源/解释修订及准确原观察 |
| relation_evidence | Evidence | 条件 | 真实来源、别名及实际归属证据或未解影响 |
| revision | Rev | 必 | 本原流有证后继修订 |
| impact_ref | Ref | 条件 | 原待交/已存影响；P实际应用回执仅引用 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(source_flow_ref)；UQ(account_id,event_namespace,event_identity)；规范事件键含真实必要身份分量而不含观察/修订/当前归属；多端点别名经下表真实证据归一。未知无完整原身份仅保存观察/G，不产生伪sourceFlowRef。 |
| 关系与必要索引 | 索引(account_id,asset,source_flow_ref)、原源身份；与原观察/交付/后继引用真实关联；不保存P本金/余额/成本第二权威。 |
| 创建、更新及清理 | 真实有证来源建立原ref；PROCESS→SUCCESS/实际更正保持同根；可靠原归属后继与原待交/影响同原事务；不因解绑、交接或旧周期删除重立根，必要防重及来源资格证据继续保留。 |

功能与验收：[AC-04](account/SOURCE.md#private-stream) · [AC-07](account/RECONCILIATION.md#attribution-resolution) · [PF-01/04](portfolio/ECONOMICS.md#pf-01)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-flow-alias"></a>

### account_flow_alias — 真实流别名关联

同原真实流多端点/实际身份域的唯一映射，防不同原观察形成重复根；非第二流账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必 | 有证稳定账户 |
| alias_namespace | TEXT | 必 | 准确真实端点/事件实际ID域及语义 |
| alias_identity | TEXT | 必 | 实际无损原外部身份；不凭时间金额生成 |
| source_flow_ref | ID | 必 | 准确已证同原真实流 |
| evidence_ref | Evidence | 必 | 实际证明等价的原观察/真实解释引用 |
| revision | Rev | 必 | 真实别名证据/状态修订 |
| conflict_ref | Evidence | 条件 | 实际后继冲突/不适用依据，保原已证历史 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(account_id,alias_namespace,alias_identity)；真实别名一原关联，冲突不后写覆盖；同账户/身份域实际证明才建立或合法更正，旧实际关系保可追溯。 |
| 关系与必要索引 | FK原流（同真实账户复合关系），索引(source_flow_ref)；真实外部源身份命名空间D待验，不能假设不同端点ID等价。 |
| 创建、更新及清理 | 仅实际等价证据充分时保存，随原解释/观察和必要影响可靠提交；未知保原冲突/G，避免双应用；安全保留原不可复用映射及必要更正依据。 |

功能与验收：[AC-04](account/SOURCE.md#ac-04) · [AC-07](account/RECONCILIATION.md#ac-07) · [PF-04](portfolio/ECONOMICS.md#pf-04)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-reconciliation-result"></a>

### account_reconciliation_result — 原可靠核清结果

AC-06/07原比较固定内容/结果及适用性，历史结论非当前许可。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| result_id | ID | 必；稳定 | 原resultRef |
| result_revision | Rev | 必 | 原可靠结果修订 |
| account_id | ID | 必 | 真实稳定账户 |
| work_id | ID | 条件 | 真实原工作引用 |
| slice_id | ID | 条件 | 原比较计量片 |
| attempt_id | ID | 条件 | 真实原已计量比较尝试；肯定比较必有，不为读/归属/灾后造attempt |
| original_operation_ref | Ref | 条件 | 真实原比较/原发布操作及回执关联 |
| comparison_scope | Range | 必 | 实际PUBLIC_ACCOUNT或准确REAL原scope/symbol、asset/责任、动作、必要集合及未知 |
| local_cut | Evidence | 必；可缺证 | 真实同RR固定本地内容/可靠不可变引用、完整成员及owner依赖；诊断快照不是令牌 |
| external_boundary | Evidence | 必；可缺证 | 原生同边界或可信锚/完整事件桥、实际R/C/G、真实顺序/单位及外部原观察 |
| comparison_version | TEXT | 必 | 实际原比较逻辑版本 |
| dependency_refs | Evidence | 必 | 实际A源/影响/能力、T事实及P经济/消费/资源/成员引用，不能仅hash |
| result_conclusion | Enum | 必 | UNRESOLVED/PARTIALLY_RECONCILED/RECONCILED，准确实际范围 |
| applicability | Parts | 必 | 实际已核准范围/动作、独立缺证/Reason及原保持项；非当前READY |
| checked_at | TimeUs | 条件 | 真实原核查时点 |
| result_effect_at | TimeUs | 条件 | 原结果真实可证业务边界；不以事务开始/查询时点冒充COMMIT或保护发布 |
| freshness_basis | Evidence | 条件 | 原真实requestStart/epoch及最早必要到期，非新读取刷新 |
| receipt_ref | Ref | 条件 | 原比较attempt可靠结果/发布及实际后继引用 |
| currentness_basis | Ref | 条件 | 原发布实际前后影响头及原完整依赖，读时重新核 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(result_id,result_revision)；实际原attempt可靠完成结果唯一（同键复用）；只在原必要证据及同外层可靠发布下肯定。FAILURE_ONLY记录原尝试失败/续接，不用旧输入覆盖新肯定结果。 |
| 关系与必要索引 | 索引(account_id,result_id,result_revision)、(work_id,attempt_id)、真实适用范围/动作及实际必要头引用；按原真实范围匹配，不以最新时间/最大revision证明全账户当前。原差异、候选及证据子关系按准确结果修订。 |
| 创建、更新及清理 | 同一原比较新RC可靠发布或原失败记录；普通读不生成结果；后继保原固定内容/原历史结论及必要依据，真实当前性独立。只为必要当前/引用/原回执及合法保留存储，不建永久全量比较历史。 |

功能与验收：[AC-06/07](account/RECONCILIATION.md#ac-06) · [AC-18/19/20](account/RECONCILIATION.md#ac-19)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-reconciliation-difference"></a>

### account_reconciliation_difference — 真实差异及原值

原结果内准确差异/已证相等、部分、冲突及归属候选范围。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| difference_id | ID | 必；稳定 | 原differenceRef |
| difference_revision | Rev | 必 | 准确原差异修订 |
| result_id | ID | 必 | 所属原结果 |
| result_revision | Rev | 必 | 实际原结果修订 |
| account_id | ID | 必 | 与原结果同稳定域 |
| subject_ref | Ref | 必 | 真实asset/symbol/责任/原观察/原事实/原经济根或实际未知范围 |
| unit | TEXT | 条件 | 实际原币/数量/责任单位，未证不猜 |
| local_part | Parts | 必 | 真实固定本地实际原值、已应用分量、覆盖/修订/证据 |
| external_part | Parts | 必 | 真实外部原值、同边界/覆盖/证据 |
| difference_value | Decimal | 条件 | 两值及同边界同单位可靠才外部−本地；否则UNKNOWN |
| classification | Enum | 必 | 原MATCHED/EXPLAINED/DIFFERENCE/UNPROVEN/CONFLICT实际知识 |
| candidate_coverage | Evidence | 条件 | 真实可证候选集合及完整性，不能用当前页数量证明唯一 |
| impact_and_reasons | Evidence | 必 | 实际未证范围、限制及原头 |
| explanation_ref | Ref | 条件 | 真实归属确认后继及原效果引用，不改原历史值 |
| availability | Evidence | 条件 | 实际原可读性及合法安全保留/删除知识，不造展示档案 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(difference_id,difference_revision)；原结果内准确原subject/实际差异身份唯一且同账户；不得将每次读的差值当新事实或任填目标。 |
| 关系与必要索引 | FK(result_id,result_revision)，索引(result_id,result_revision,difference_id)、(account_id,difference_id)、实际asset/symbol筛选；原候选/证据按实际修订关联，不默认级联删除当前依赖。 |
| 创建、更新及清理 | 原比较可靠发布时保存准确原差异及实际候选范围；真实有证解释后继保原差异历史/原回执及当前影响，不宣称经济完成；安全删除仅确证旧scope专属无必要引用。 |

功能与验收：[AC-07](account/RECONCILIATION.md#ac-07) · [AC-19](account/RECONCILIATION.md#ac-19)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-attribution-candidate"></a>

### account_attribution_candidate — 实际可证归属候选

原差异内实际允许选择及证据，非任意金额编辑或审批。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| candidate_id | ID | 必；稳定 | 原candidateRef |
| candidate_revision | Rev | 必 | 原真实候选/证据修订 |
| difference_id | ID | 必 | 原差异 |
| difference_revision | Rev | 必 | 准确原差异修订 |
| account_id | ID | 必 | 同原稳定域 |
| target_owner | Enum | 必 | TRADING或PORTFOLIO |
| actual_target | Ref | 必 | 原真实请求/外部责任/公共未分配/原有流等可支持对象；不造历史授权 |
| original_evidence | Evidence | 必 | 实际可证原事件、允许解释和禁止替代范围 |
| impact_basis | Evidence | 必 | 实际原经济/来源/责任范围与已应用/后继依赖，非填值命令 |
| dependency_refs | Ref | 必 | 实际原头/范围/当前性与原真实候选依据 |
| selection_receipt_ref | Ref | 条件 | 真实已可靠解释的原操作/后继引用（原A operation保存回执） |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(candidate_id,candidate_revision)；同差异修订内真实实际候选身份唯一，不允许只按前端可见候选选任意目标。AUTO_PROVEN实际唯一性/其它合法可能排除，HUMAN_CONFIRMED实际多个合法候选及明确原确认，缺证不开选择。 |
| 关系与必要索引 | FK原差异复合身份；索引(difference_id,difference_revision,candidate_id)、真实原目标及原回执引用；最终锁核差异/候选/原完整集合及真实头，防同时选择冲突。 |
| 创建、更新及清理 | 仅原合法比较/真实证据路径产生；GET/预览不写；最终原归属解释/后继/原影响与原操作同事务。历史候选/详情按必要原引用保留，真实已选证据和后继不能被安全删除误删。 |

功能与验收：[AC-07归属](account/RECONCILIATION.md#attribution-resolution) · [AC-19](account/RECONCILIATION.md#ac-19) · [TR-35](trading/EXECUTION.md#tr-35) · [PF-50](portfolio/ECONOMICS.md#pf-50)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-reconciliation-evidence"></a>

### account_reconciliation_evidence — 核清原证据有界关联

原结果/差异/候选需要的实际不可变值或可靠引用；仅必要关联，避免大集合复制/无限单行JSON。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| evidence_link_id | ID | 必；稳定 | 实际证据子关系身份 |
| result_id | ID | 必 | 准确原结果 |
| result_revision | Rev | 必 | 原结果修订 |
| difference_ref | Ref | 条件 | 准确原差异复合身份 |
| candidate_ref | Ref | 条件 | 真实候选复合身份（有则核原差异） |
| evidence_kind | Enum | 必 | 真实锚/观察/源范围/原事实/原已应用或实际成员/保护等必要证据类别 |
| original_ref | Ref | 必 | 原owner、实际源/事实/应用/操作身份及修订，或真实原中立证据身份 |
| fixed_part | Evidence | 条件 | 若原引用可变/不可保证保留，保存实际必要不可变原比较内容；不复制原全账 |
| scope_and_boundary | Evidence | 必 | 实际范围、原时点、单位、完整性和缺证 |
| required_retention | Evidence | 条件 | 实际当前/恢复/归属/原防重引用或真实未知保留原因 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(evidence_link_id)；UQ(准确结果修订+原实际差异/候选条件身份+原证据实际子身份)；不可用NULL绕重复，同级关联仅实际归属；固定原内容或可信可读引用必有。 |
| 关系与必要索引 | 按(result_id,result_revision,evidence_link_id)、原差异/候选子关系和original_ref稳定检索；AC-19 evidence分页按真实稳定证据身份；保必要跨owner原引用校验，非跨owner FK/私表访问。 |
| 创建、更新及清理 | 原比较可靠发布/归属后继时保存必要证据关系；有界独立分页不重新计算；原旧scope清理仅实际不再需且无其它责任；不为每次读取、预览或普通比较建立永久证据档案。 |

功能与验收：[AC-06](account/RECONCILIATION.md#ac-06) · [AC-19](account/RECONCILIATION.md#ac-19) · [旧专属清理](account/RECONCILIATION.md#real-reconciliation-cleanup)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-restriction"></a>

### account_restriction — 原Account独立原因与影响

原来源/身份/秘密/持续混用等真实保护及实际影响；不代T灾后守卫或P风险/S控制。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| reason_id | ID | 必；稳定 | 原准确原因身份 |
| account_id | ID | 条件 | 实际稳定账户；安装/未证验证保护允许无UID |
| installation_or_isolation_ref | Ref | 条件 | 实际安装/数据/隔离域 |
| reason_kind | Enum | 必 | 实际原安全/源/权限/身份/混用等原因，不设全局READY |
| generation | Rev | 必 | 真实原因生效代次；不同于普通证据修订 |
| reason_revision | Rev | 必 | 实际证据/原因范围后继修订 |
| affected_scope | Range | 必 | 真实公共/asset/symbol/原责任/运行可能影响及未知边界 |
| action_effect | Parts | 必 | 准确限制动作；持续混用仅相关新自动BUY，其他保护独立 |
| evidence_ref | Evidence | 必 | 真实原观察/事实/关系/缺证及实际判据 |
| first_proven_at | TimeUs | 条件 | 原首次有证事实边界 |
| last_proven_at | TimeUs | 条件 | 最近实际有证事实边界，不用刷新延长 |
| stop_evidence | Evidence | 条件 | 实际混用停止/其它原因自身真实解除依据，停止非自动解除 |
| current_impact_ref | Ref | 必 | 实际发布/影响头及真实缺证 |
| original_effect_ref | Ref | 条件 | 原可靠原因生效/真实后继及独立解除回执引用 |
| knowledge | Enum | 必 | 真实有证/未证范围或已证解决（仅自身实际允许路径） |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(reason_id)；准确原原因身份和真实作用域/代次唯一，不能因Key/来源/窗口新造同原因逃限制；实际后继证据及真实新代次独立。持续混用原因即使停止仍保公共及其他运行未确认，不用单行resolved清全账户。 |
| 关系与必要索引 | 索引(account_id,reason_kind,reason_id)、真实安装/隔离范围、实际受影响资源头；混用按下表准确scope+代次核解除；N3仅真实比较/保护发布，原其他owner原因仅引用。 |
| 创建、更新及清理 | 原可靠实际来源/核清/保护事务建立或更新、真实发布即时限制依赖；仅其原真实解除条件及本人确认（适用）更新，不因ACK、读成功、换钥、结束/清理自动清原因；未知范围保守。 |

功能与验收：[AC-10](account/RECONCILIATION.md#ac-10) · [AC-11](account/RECONCILIATION.md#ac-11) · [AC-20](account/RECONCILIATION.md#ac-20)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---

<a id="table-account-mixing-release"></a>

### account_mixing_release — 原逐运行混用解除证明

AC-10/ST-22原逐运行实际解除、原因生效代次及可证作用范围；复用A原操作分量回执。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| release_id | ID | 必 | 真实原解除分量稳定身份 |
| account_id | ID | 必 | 原稳定账户及实际环境 |
| purpose | Enum | 必；REAL | 仅实际REAL |
| business_run_id | ID | 必 | 准确原实际运行 |
| symbol | TEXT | 必 | 真实原scope对应symbol |
| reason_id | ID | 必 | 原持续混用原因 |
| reason_generation | Rev | 必 | 准确原原因生效代次 |
| reason_revision | Rev | 必 | 当次真实锁核的证据修订 |
| confirmed_range | Range | 必 | 实际已确认且可证的准确作用范围，不覆盖其他运行 |
| stop_and_reconciliation_refs | Evidence | 必 | 原可靠停止、相关核清及真实当前性依据 |
| control_confirmation_ref | Evidence | 必 | 原ST-22准确本人确认及独立控制/其它保护真实核验引用 |
| owner_dependency_refs | Evidence | 必 | 原P经济/影响/消费及真实T影响证明和实际完整成员 |
| operation_ref | Ref | 必 | 原S CONTROL_RESUME操作及A可靠分量回执 |
| impact_revision_ref | Ref | 必 | 原实际影响前后修订及发布证据 |
| effect_at | TimeUs | 条件 | 原解除真实可证业务边界；外层提交与实际发布知识独立，不能在提交前伪造完成时点 |

| 设计项 | 定义 |
| --- | --- |
| 主键及唯一性 | PK(release_id)；UQ(准确稳定账户,REAL scope,symbol,reason_id,reason_generation,规范实际确认范围)；相同真实原解除作用只一次；同一原因代次/范围如后继证据使旧确认不适用，只有原四条件及新的准确本人确认实际成立才可靠更新同一作用域的原解除证明，原operation及其真实历史回执保留。新原因代次为独立键，不能凭旧回执或另键扩大/重清。 |
| 关系与必要索引 | 索引(account_id,business_run_id,reason_id,reason_generation)、(reason_id,reason_generation)、operation_ref；FK原A原因实际身份，跨P/S原scope用真实公开证据。无活动运行不造解除行。 |
| 创建、更新及清理 | 仅原ST-22经P实际同库事务已核四条件，在已持A前序保护下写原解除分量与影响/原回执，外层可靠提交及实际发布前内部暂定。混用-only不改S主控制、普通门或P风险；新原因/新run不继承旧解除；保历史必要证明。 |

功能与验收：[AC-10解除](account/RECONCILIATION.md#mixing-release) · [P参与](portfolio/CAPITAL.md#mixing-recovery-participation) · [ST-22实际增补](strategy/CONTROL-RECOVERY.md#st-21-22-mixing-recovery)。全部NOT_EXECUTED。

<p>&nbsp;</p>

---


<a id="account-relationships"></a>

## 3. Account 局部关系及文件边界

```mermaid
erDiagram
  account_identity ||--o{ account_binding : identifies
  account_secret_store ||--o{ account_credential : holds_ref
  account_identity o|--o{ account_credential : proved_owner
  account_binding o|--o{ account_credential : actual_relation
  account_identity o|--o{ account_operation : original_domain
  account_identity o|--o{ account_source_head : source_scope
  account_source_head ||--o{ account_source_coverage : R_C_G
  account_identity o|--o{ account_acquisition_work : actual_owner
  account_acquisition_work o|--o{ account_acquisition_demand : joins
  account_acquisition_work ||--o{ account_acquisition_slice : slices
  account_acquisition_slice ||--o{ account_acquisition : attempts
  account_source_head ||--o{ account_observation : source
  account_acquisition o|--o{ account_observation : observed
  account_observation ||--o{ account_delivery : fixed_target
  account_identity ||--o{ account_external_flow : source_identity
  account_external_flow ||--o{ account_flow_alias : proved_alias
  account_identity ||--o{ account_reconciliation_result : scopes
  account_reconciliation_result ||--o{ account_reconciliation_difference : differences
  account_reconciliation_difference ||--o{ account_attribution_candidate : candidates
  account_reconciliation_result ||--o{ account_reconciliation_evidence : evidence
  account_identity o|--o{ account_restriction : affects
  account_restriction ||--o{ account_mixing_release : exact_scope
```

图为实际逻辑关系（观察及结果/差异/候选引用均含准确修订），非物理FK/删除级联。未知STAGED关联用原隔离域（未证账户没有identity行）；源等待可有实际无账户共享维度，待交必须有证真实稳定身份。候选原operation是实际阶段/回执关联，并非根表；所有原引用在对应表逐项核。同owner准确复合引用优先，跨owner只经实际公开契约和可靠原引用；原外部流→P原EXTERNAL_FLOW、A交付→T归并→P经济应用、原混用解除→S本人原回执均不造新owner或反向依赖。T/P的实际表和全局核心ER由MIG-2/3另行核定。

### 秘密文件与DB的独立可靠边界

[AC-08](account/SECURITY.md#ac-08)为唯一协议，数据设计只承接非秘密引用与原阶段。固定后端受控 `secrets/master.key` 与 `secrets/items/<credentialRef>.enc`；真实安装/store/data身份、原预期keyId、认证格式版本/算法、ref/不可变credentialRevision/stageOperationId及exchange/environment与实际文件一致。master实际32字节；QSPCRED1版本1/算法1、全新安全随机12字节nonce、128位tag、完整64KiB上限及原真实GCM每key认证加密调用2^32边界；文件头/AAD/密文/原秘密内容按原格式，不把nonce/ciphertext/tag或Key/Secret/明文hash复制到PG。候选表内key_id为master非秘密关联摘要，不替代文件认证，不向浏览器暴露。实际文件安全引用只能在受控后端使用；真实路径/权限/权限等价性、安全目录句柄、CREATE_NEW、可靠无覆盖发布、文件及父目录同步、认证回读须工程验证。无新增随机IV持久账本/计量方案、自动换主密钥或秘密平台。

| 原阶段 | 持久事实 / 实际保护 |
| --- | --- |
| 首次master | 原可信空存储及唯一FileLock；门外生成实际候选master及keyId，释放文件互斥后以短事务可靠登记A操作+store的预期keyId/执行代次（尚非可用master）；再按原固定候选与真实准入在门外受控无覆盖发布/同步/回读；新短事务存真实master技术结果。候选字节丢失不得以新master冒充原操作；仅原明确失败、真实空及旧路径封闭才可合法重启原首次流程。 |
| STAGE | 原operation可靠预留唯一ref/revision与文件准入；门外按原格式安全密文发布、同步及认证回读；新RC原credential STAGED、原认证引用、影响和原回执同提交。未成不创建STAGED、CURRENT或普通READ；文件可靠但DB未知只核原键/原文件，不重复加密。 |
| 停用与删除 | 原可靠撤使用/发布资格及相关栅栏/影响/原停用阶段先成；门外真实旧发布/迟到DB路径封闭及在途I/O结束，准确文件删除/目录同步/实际可访问缺失证据；新RC原删除结果及历史ref/原回执。原deleteOperationId唯一，停用阶段非第二次本人操作，不要求先清旧单。 |
| 未知与备份 | 文件与DB不声称跨系统ACID；未证实际路径/文件或旧执行者则保未知、拒新取用。维护停机一致备份按SYSTEM及AC-08原manifest/权限，恢复不自动重建master、旧身份或授权；灾后先禁发撤。 |

<a id="account-transactions"></a>

## 4. Account 数据操作与联合原子集合

以下是对[原DATABASE事务骨架](../03-DATABASE.md#transactions)的MIG-1新增定位。各功能真实业务步骤仍为唯一主定义。门外准备（含必要全量准确集合的有界读取）→真实共同全序新RC→可靠提交及实际保护发布→门外后续工作；网络及文件在门外。没有额外协调服务/异步补提交来替代原子性。表名为本稿候选，原操作回执及相关成员/头按真实必要范围写入，未发生字段不机械重写。P/T/S参与事务以原功能证据为准，MIG-3联合数据最终对齐。

| 原功能/边界 | 真实读取/锁核 | 同一实际可靠写入集合及独立后续 |
| --- | --- | --- |
| AC-08/13 master/STAGE各阶段 | 原operation、实际store/绑定/准入、真实执行代次/原ref；门外文件互斥实际认证/发布 | 预期/预留原operation/store独立可靠阶段；文件非DB；最终STAGED=credential+原操作/影响/必要头。阶段未知保原键/关闭证据，不将文件存在当成功。 |
| AC-02/14有限验证 | 原STAGED、真实授权/原身份/来源/共享预算及工作代次 | 原demand/work/slice/acquisition按AC-05；原可靠观察/C/G/能力/影响/待交与实际VerificationReceipt及原验证修订/工作结果相符；未证身份隔离。可靠部分验证不是通过。 |
| AC-03实际只读/材料/锁核 | 当前实际identity/binding/credential、source_head/真实观察、适用N3及原因/实际时效 | A无普通材料写、无签名/Permit记录；T-CLAIM及H由T；材料门外短期内存，本次最终短核A头及真实时钟。 |
| AC-09/TR-33/34绑定/换钥/解绑 | T实际同RR门外准备→原操作/scope→A锁身份/存储/绑定/credential/来源/完整影响→T/P原完整实际集合 | 同一外层新RC A原绑定/指针、旧准入/相关修订/工作封口/影响、原可靠回执；不写P/S/T经济/控制。解绑仅实际完整退出有证，停用/缺READ不等解绑。 |
| AC-15停用 | 原本人准确目标/关系/实际范围或保守未知；A原使用/发布及工作准入 | 同一A可靠事务撤资格、原binding/credential/相关work/执行栅栏、影响头及原回执；不要求T/P全清。真实发布先于新READ_HANDOFF/H，合法旧交接在先保责任。 |
| AC-16删除 | 原deleteOperationId、已可靠停用阶段/全部旧文件路径真实封闭 | 原停用阶段先可靠，门外真实文件删除/目录同步/核缺失，新RC原credential文件知识及原操作回执；不删历史身份/原责任/master。 |
| AC-05/17需求登记 | 原demand/operation完整规范内容、实际合法域、原work/真实R/C/G及相容性 | 同一原A事务需求登记/实际共享关联/固定有限work与原回执（本人AC-17同原operation）；尚未可靠登记不报APPLIED。 |
| AC-05 READ_HANDOFF | 真实原work/slice/代次、原授权、源头、期限、单在途、实际页/读/共享预算及等待；共同门→limiter | 实际原acquisition唯一尝试、slice计量及可能在途/原工作保护同事务；可靠连续同调用才交接一次。旧epoch/未知预算、未封旧路径不另出站。 |
| AC-01/04/05 T-PAGE | 原获取/流身份/合法晚响应、原规范内容/实际源能力/真实范围与头 | 原观察及实际可靠内容、C增量/G/续接、固定目标delivery、source/impact头、必要有证流/别名及原获取回执、work/slice进度同提交；失败不造空页，计量不重复扣。旧执行代次晚事实不推进当前资格。 |
| AC-01 ACK | 目标可靠接收回执、实际原观察/修订/目标完整范围 | 只更新准确delivery原ACK及原回执/必要影响；释放目标事务后独立ACK，不能清后继/其他目标/G或经济pending。 |
| AC-06比较attempt | 已有真实合法work/slice、原比较operation/实际计量/代次/期限 | 原attempt唯一身份及原operation登记/回执、slice实际计数+1同事务；只读readComparisonWork不计，不为补范围/预览造attempt。 |
| AC-06/07比较发布 | 真实同RR本地截面及实际外部同逻辑边界，锁外纯比较；最终原全序A→T→P短核真实完整成员及头/期限 | A原result/difference/candidate/evidence/必要restriction及影响、原attempt结局/计量/续接/回执同外层可靠提交。FAILURE_ONLY只记原失败/续接不覆盖肯定结论。 |
| AC-07/19 E03原A观察/无Fill归属 | 原实际候选完整性/原目标与证据、原操作、A→适用T/P及末端原root | A原归属解释/后继sourceRevision、固定目标delivery及实际影响、原操作/回执；引用原真实获取及原始内容，不能造新acquisitionId/原流/Fill或C增量。实际应用与ACK后续独立。 |
| AC-07/19 E03直接T事实 | 真实无A观察的原T可靠事实、A原解释与实际目标及当前性 | A真实解释/影响与原回执+T原归并/事实待交+P实际影响登记同一外层事务；无假观察/ACK，无第二运输责任；不能独立成功。 |
| AC-10/ST-22混用解除 | 原S本人操作/scope/control→A原因/代次/停止/核清及真实范围锁→P真实经济/消费及可证T影响、四条件 | A逐scope解除证明及实际影响、A原分量回执+S原可靠控制/必要事件/原回执同事务；仅混用效果不改控制代次、方向、普通门或P风险，其他运行/新代次仍受限。 |
| AC-11/20恢复与灾后 | 各owner原持久证据/同RR准备/新RC短核真实必要集合、源与文件及旧路径；真实外部边界独立 | A仅已有真实证据/准确原合法工作或保护续接；AC-20 DISASTER_RELEASE_PREPARE/CHECK不写独立A解除回执或清原原因。T真实守卫及TR-36原解除决定/发布独立；未证保持禁写。 |
| TR-26/PF-45的A旧专属清理 | 原可靠ENDED、准确旧scope专属可删集合，A前序锁及全部当前原共享引用/待交/来源/安全实际保护，再T/P短核 | 同一外层可靠事务只删确证可删旧专属核对明细/必要安全承接与A分量回执；源/账户/工作/覆盖/混用/实际防重保留，未知保原记录，禁止cascade破坏公共责任。 |
| AC-12/18/19/21 GET/HEAD/SSE | 实际准确目标、访问及只读短RR或有证等价，分页/实际来源与历史可用性分开 | A业务写0，取证/解密/恢复/新work/清理0。SSE临时游标/队列无持久表；原可靠结果读取不重开观察预算。 |

### 4.1 实际稳定资源及有界读取

A资源位置按实际稳定安装/存储、稳定账户、绑定/credential、source分区及工作/原观察、实际影响/核清/原因等本次完整必要资源确定稳定顺序；不能把本表排列当全程序新的业务全序。原操作排他和前序scope/control在A之前；同层稳定键排序须按本次所有实际资源可证固定，涉及新成员/范围、未证身份或需补前序则退出重取。对于无现存原identity/绑定/工作行，依实际原安装/稳定源资源、共同门及必要DB唯一/封闭证据序列化，不以查无/SELECT FOR UPDATE空行提供保护。实际未知阶段保资格占用/可能在途；条件唯一仅约束持久结构，不证明网络路径已封闭或对外实际效果。

AC-01/05/06内部分页默认100/最大200；AC-12/18/19 HTTP默认/上限100，原AC-21/共同SSE每连接≤128条且≤256KiB及全局总量。按实际原稳定ID/复合键、真实scope/修订/筛选keyset，单页真实一致；未知非区间G单列；不靠分页全集证明最终安全。能力/余额/费用/原观察读取批量取实际必要引用，无N+1；普通概览不加载全原观察或历史比较。原获取8页/12读/30s、单次≤min(5s,剩余)、16端点范围/24h、旧G预留2页、实际已知IP剩余20%每slice累计及每次复核、同页一次再试、1/2/4/8/16/32/60s真实等待及每slice最多2比较尝试不改。持久表不会自动证明真实时限、共享限流或出站线性化；源/身份/实际保护不足时禁止依赖新动作。

<a id="account-data-coverage"></a>

## 5. 21项实际功能数据落点与验收导航

下表只做真实表级导航，不重复写2,194项或新增功能验收。Account 21/559全部原用例与实际V/X引用保留，原P/T/S及P02联合验收独立。正式合入时按实际表锚点建立反向链接，并按MIG-2/3跨owner原关系定向核实，当前不修改原模块正文。

| 功能 | 实际候选表/原数据落点 | 原责任 |
| --- | --- | --- |
| [AC-01](account/SOURCE.md#ac-01) | [account_source_head](#table-account-source-head)、[account_observation](#table-account-observation)、[account_source_coverage](#table-account-source-coverage)、[account_acquisition](#table-account-acquisition)、[account_delivery](#table-account-delivery) | T-PAGE、固定目标和原ACK；旧修订不清新 |
| [AC-02](account/SECURITY.md#ac-02) | [account_identity](#table-account-identity)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation)、[account_observation](#table-account-observation)、[account_source_head](#table-account-source-head) | 稳定身份、验证原结果、原能力/影响独立 |
| [AC-03](account/SECURITY.md#ac-03) | [account_identity](#table-account-identity)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_source_head](#table-account-source-head)、[account_observation](#table-account-observation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction) | 精确真实执行依据；无材料表/许可写 |
| [AC-04](account/SOURCE.md#ac-04) | [account_source_head](#table-account-source-head)、[account_source_coverage](#table-account-source-coverage)、[account_observation](#table-account-observation)、[account_external_flow](#table-account-external-flow)、[account_flow_alias](#table-account-flow-alias)、[account_delivery](#table-account-delivery) | 实际来源能力、R/C/G及真实流身份 |
| [AC-05](account/SOURCE.md#ac-05) | [account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_acquisition](#table-account-acquisition)、[account_source_head](#table-account-source-head)、[account_source_coverage](#table-account-source-coverage)、[account_operation](#table-account-operation) | 原单work/单在途/计量/读取交接 |
| [AC-06](account/RECONCILIATION.md#ac-06) | [account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_operation](#table-account-operation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_reconciliation_evidence](#table-account-reconciliation-evidence)、[account_observation](#table-account-observation) | 比较尝试、同RR本地及外部边界、锁外纯比较 |
| [AC-07](account/RECONCILIATION.md#ac-07) | [account_reconciliation_result](#table-account-reconciliation-result)、[account_reconciliation_difference](#table-account-reconciliation-difference)、[account_attribution_candidate](#table-account-attribution-candidate)、[account_reconciliation_evidence](#table-account-reconciliation-evidence)、[account_operation](#table-account-operation)、[account_restriction](#table-account-restriction)、[account_observation](#table-account-observation)、[account_delivery](#table-account-delivery) | 可靠发布/原解释、同根后继及原回执 |
| [AC-08](account/SECURITY.md#ac-08) | [account_secret_store](#table-account-secret-store)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation) | 认证文件和DB独立可靠阶段、原栅栏与不可复用ref |
| [AC-09](account/SECURITY.md#ac-09) | [account_binding](#table-account-binding)、[account_identity](#table-account-identity)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation)、[account_source_head](#table-account-source-head)、[account_acquisition_work](#table-account-acquisition-work)、[account_restriction](#table-account-restriction) | 可信绑定/换钥/停用/解绑及独立原安全结果 |
| [AC-10](account/RECONCILIATION.md#ac-10) | [account_restriction](#table-account-restriction)、[account_mixing_release](#table-account-mixing-release)、[account_operation](#table-account-operation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_source_head](#table-account-source-head) | 原因/代次/逐scope真实解除及四条件 |
| [AC-11](account/RECONCILIATION.md#ac-11) | [account_operation](#table-account-operation)、[account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_delivery](#table-account-delivery)、[account_source_head](#table-account-source-head)、[account_restriction](#table-account-restriction)、[account_secret_store](#table-account-secret-store)、[account_reconciliation_result](#table-account-reconciliation-result) | 复用各实际原对象恢复，无第二恢复平台 |
| [AC-12](account/SECURITY.md#ac-12) | [account_operation](#table-account-operation)、[account_secret_store](#table-account-secret-store)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_identity](#table-account-identity) | 原安全非秘密查询及原结果 |
| [AC-13](account/SECURITY.md#ac-13) | [account_operation](#table-account-operation)、[account_secret_store](#table-account-secret-store)、[account_credential](#table-account-credential) | 唯一原stage键、预留、文件及STAGED |
| [AC-14](account/SECURITY.md#ac-14) | [account_operation](#table-account-operation)、[account_credential](#table-account-credential)、[account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work)、[account_observation](#table-account-observation)、[account_source_head](#table-account-source-head)、[account_identity](#table-account-identity) | 有限验证登记、隔离/实际证据及原验证回执 |
| [AC-15](account/SECURITY.md#ac-15) | [account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_operation](#table-account-operation)、[account_source_head](#table-account-source-head)、[account_acquisition_work](#table-account-acquisition-work)、[account_restriction](#table-account-restriction) | 可靠撤资格与实际发布、保原责任 |
| [AC-16](account/SECURITY.md#ac-16) | [account_operation](#table-account-operation)、[account_credential](#table-account-credential)、[account_secret_store](#table-account-secret-store) | 同一删除操作与原停用阶段、真实文件缺失知识 |
| [AC-17](account/SOURCE.md#ac-17) | [account_operation](#table-account-operation)、[account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work) | 本人原需求登记/共享及可靠回执 |
| [AC-18](account/SOURCE.md#ac-18) | [account_acquisition_demand](#table-account-acquisition-demand)、[account_acquisition_work](#table-account-acquisition-work)、[account_acquisition_slice](#table-account-acquisition-slice)、[account_acquisition](#table-account-acquisition)、[account_source_coverage](#table-account-source-coverage)、[account_delivery](#table-account-delivery)、[account_reconciliation_result](#table-account-reconciliation-result) | 概览/实际进度与真实原结果独立 |
| [AC-19](account/RECONCILIATION.md#ac-19) | [account_reconciliation_difference](#table-account-reconciliation-difference)、[account_attribution_candidate](#table-account-attribution-candidate)、[account_reconciliation_evidence](#table-account-reconciliation-evidence)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_operation](#table-account-operation)、[account_observation](#table-account-observation)、[account_delivery](#table-account-delivery) | 原差异/证据/候选/确认回执与原后继 |
| [AC-20](account/RECONCILIATION.md#ac-20) | [account_identity](#table-account-identity)、[account_secret_store](#table-account-secret-store)、[account_binding](#table-account-binding)、[account_credential](#table-account-credential)、[account_source_head](#table-account-source-head)、[account_source_coverage](#table-account-source-coverage)、[account_acquisition](#table-account-acquisition)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction) | 真实已有A证据及保护；无A第二灾后决定 |
| [AC-21](account/SOURCE.md#ac-21) | [account_source_head](#table-account-source-head)、[account_operation](#table-account-operation)、[account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction)、[account_binding](#table-account-binding)、[account_acquisition_work](#table-account-acquisition-work) | 既有owner变化提示，无持久SSE或新业务写 |

<a id="mig1-closure"></a>

## 6. 主动轻量化、静态自检及后续开放责任

### 6.1 C类组织及真实边界

本批不预设最终表数。表级候选取实际原逻辑需要，允许同owner等价物理合并/拆分，只要原身份/精度/唯一/原子集合/有界访问/必要保留及防重不减。避免新验证表、比较尝试表、原阶段任务表、全账户统一状态镜像、每GET永久预算账、每事件全量历史、永久SSE账本、独立防回退账本、重复资金账/全局操作日志、预览/临时锁表、第二签名/恢复平台。显式字段只提取实际查找、键约束、关系及可靠状态；复用原固定不可变值/可靠引用，原证据未能可靠复用时保实际必要内容，不以hash代替。

本批选择的Account内部表名、字段及候选类型、同owner索引/原键表达属C类；对真实同账户/未知STAGED、原操作同键异内容、原文件不可复用、原精确键及实际边界只落实已确认规则，不变更安全/经济或产品选择。实际需要改变原单绑定/单work、保留或安全设计时须另获A/B授权。无新增实质A/B选择。本稿不宣称物理DDL一定等价实现，实际来源能力及稳定外部ID域、PG同库传播/唯一约束/锁核/故障及OS/文件/真实资源仍D待验。B-01～05、B-02 ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、J06-5-N02、E05-N04和所有旧NOTE不关闭。

### 6.2 本批保护范围与前置落点

MIG-PRE-N01～08全部继承：本稿共同身份/精度/原键及A逐表和实际事务覆盖N01～03；N04 J04方案B（原H转换的已确认替换）、N05 J08～J10正式Strategy公开及共同接缝、N06页面及DTO/SSE资源、N07正式路径/导航、N08原验收及后续审核边界均保为后续相应批责任，不提前修改已验收P02或正式DATABASE。P03原109功能2194验收、84HTTP、12组71方法；Account21功能559验收14HTTP/4组26方法；原P02 81功能539验收、69详细场景/52NOTE、V-01～20、X-01～31、R01～R10、B/N/SEC、UX/PERF/SEAM/OPT、J01～J10全部已认可合同及J10-6-N01～03/J10-N01～02/P03-N01～02保持；原H方案B、固定S/H01/H02/PF-32方案A、J09 A-01～03及J09-4 A-01、J10-5 B01方案A、targetCapacity实际表示/历史兼容保持。全部工程NOT_EXECUTED。MIG-2/3需以本稿共同键和候选A关系对齐P/T及联合原子集合，MIG-4/5及Codex另授权。

| 新NOTE | 必须保留的实际责任 |
| --- | --- |
| MIG-1-N01 | 稳定账户/未证隔离、单绑定/单当前Key、原stage/文件技术身份、原获取/work/单在途与实际PG约束和门内连续发布须实证；原文件/OS/秘密、来源与真实权限仍D待验，不改既定安全选择。 |
| MIG-1-N02 | 原SourceScope/R/C/G、真实流别名、原观察修订/固定目标ACK、核清真实边界与原解释/作用范围/安全保留、混用逐运行原原因代次及实际原回执；MIG-2/3核实际P/T表及跨owner复合身份、完整原子集合和无反向依赖。未证保责任/E05-N04，不建第二权威。 |
| MIG-1-N03 | 候选表和字段/索引不等物理DDL、接口/来源/资源性能验证或正式迁移；MIG-2～5按独立授权完成真实合入、原验收语义及完整路径自检，独立Codex审核及Human设计验收另获授权。 |

实际编制与检查证据以[WORKFLOW迁移停点](../06-WORKFLOW.md#checkpoint)为准。本批仅数据库详细候选稿及协作记录，不修改原正式文档/模块业务正文，不启动后批、Codex、正式迁移、P04/P05、代码、工程验收或真实账户操作。
