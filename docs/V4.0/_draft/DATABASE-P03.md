# QSP V4｜P03 详细数据设计候选稿

> 当前接续：P03-MIG-1已获Human认可；MIG-2 Portfolio逐表候选见[第7节](#portfolio-candidates)、[关系](#portfolio-relationships)、[事务](#portfolio-transactions)、[逐功能覆盖](#portfolio-data-coverage)、[开放责任](#mig2-closure)。下方原MIG-1题注及第1～6节保留原批次正文，当前停点以WORKFLOW为准。MIG-2待Human认可，MIG-3～5未启动。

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


---

<a id="portfolio-candidates"></a>

## 7. Portfolio 逐表详细候选（P03-MIG-2）

> DOCS_ONLY · 固定父基线 [8fd80487](https://github.com/ddqqbb/qsp/commit/8fd80487ae444c0dc6e3f1fcf8fcf88083c99398)，Tree 6979ac1acef526f76f76237e86548c6731b1ca52。Human已认可MIG-1及MIG-1-N01～03，正式认可MIG-2前置PASS_WITH_NOTES、MIG-2-PRE-N01～08、八组数据责任、C类轻量化及两文件白名单。Portfolio 51功能770验收、27HTTP含2SSE、6组28方法，见[实际目录](portfolio/README.md#functions)。P03原109功能2194验收84HTTP含5SSE/12组71方法及P01/P02保持。本节仅后续正式DATABASE合入准备，不覆盖原业务合同，不执行DDL/代码/真实账户；MIG-3/4/5、Codex、P04/P05另授权。

### 7.1 共用表示及组织

继承[共同语义](#p03-common-data)、[正式候选格式](../03-DATABASE.md#table-design)。scope=(purpose,business_run_id)，symbol为原核对条件；真实稳定账户沿A有证域，公共不造run，模拟不引用真实账户/公共BNB/真实Claim。P04模拟生命周期及整体历史删除另议。字段必填/条件/可空及类型沿1.2；Integer为精确整数候选（计数、ordinal、容量、微秒时长依实际允许0/正值；不是Rev或UTC时点），物理位宽D待验。键中的scope及类型化Ref须提取真实必要可检索列，不以任意JSON/hash充唯一性。已知零、未证、不适用独立；不以字段简化拒真实异常。

当前实际资产/归属和原已应用分量同事务，A观察独立；P不反查T/S/A私表。历史原receipt/effect只保存实际必要可靠结果、原前序及差额，不另加到账。以下是C类物理候选，合并/拆分须有证保全部键/条件/完整集合/原子及留存，不预设最终表数。

| 候选表 | 中文含义 | 真实用途 |
| --- | --- | --- |
| [real_active_key](#table-real-active-key) | REAL稳定活动资格 | 稳定账户与symbol的唯一活动资格及空闲边界，不另建资格历史平台。 |
| [real_cycle](#table-real-cycle) | REAL周期及原可靠生命周期 | P唯一REAL周期权威；S主控制、T真实出口独立。 |
| [portfolio_public_capital](#table-portfolio-public-capital) | 稳定账户公共资本头 | 共享P资本资源及实际局部头，资产数量由归属分量表达，不复制第二钱包。 |
| [portfolio_capital](#table-portfolio-capital) | 独立运行资本、现金分类及未来设置 | 每准确scope的资本资源；M/Q由ownership表达，名义本金与现金分类分别。 |
| [portfolio_asset_ownership](#table-portfolio-asset-ownership) | 实际资产归属分量 | P已应用数量与A真实观察独立；公共未分配/公共BNB/运行/未证归属分别。 |
| [portfolio_funding_source](#table-portfolio-funding-source) | 原来源及实际资格 | 真实USDT来源、原类别及剩余资格，不另立资金额度账。 |
| [portfolio_funding_allocation](#table-portfolio-funding-allocation) | 原认领、释放及来源承接关系 | 实际多来源/部分认领的原关系，不是第二资金流。 |
| [portfolio_reservation](#table-portfolio-reservation) | 原请求唯一预占 | 一笔原request一份原责任，跨公共交接不换ID。 |
| [portfolio_reservation_component](#table-portfolio-reservation-component) | 实际资源分量及独立固定R | 多asset/用途实际分量，真实消费与E05固定控制独立。 |
| [portfolio_liability](#table-portfolio-liability) | 独立实际未反映负担 | 有证尚未反映的真实负担，独立D只计未被L/R覆盖部分。 |
| [portfolio_application](#table-portfolio-application) | 五类原经济根及应用头 | 真实唯一原根，不复制T事实或依当前scope生成。 |
| [portfolio_application_component](#table-portfolio-application-component) | 当前可信目标与原已应用分量 | 稳定ComponentKey下的原目标及应用；纯计算功能仅取已有依据，不产生新持久分量。 |
| [portfolio_economic_receipt](#table-portfolio-economic-receipt) | 准确原接收、应用及消费回执 | 按准确原交付/原操作和实际依赖查询；根未定位时仍可承接真实未解责任。 |
| [portfolio_application_effect](#table-portfolio-application-effect) | 原回执必要实际效果及前序 | 必要历史前后值/更正依据；不保存每次重送或全量版本。 |
| [portfolio_pending_impact](#table-portfolio-pending-impact) | 原待应用影响及依赖范围 | 原T事实先登记P影响，可未定位root，非全局READY。 |
| [portfolio_logical_buy](#table-portfolio-logical-buy) | 原逻辑买入、冻结B及容量 | 每原logicalBuy唯一容量及人工锁权威。 |
| [portfolio_share](#table-portfolio-share) | 实际份额与精确经济basis | 原份额Q/双成本/W，S唯一当前绑定、H及止损。 |
| [portfolio_share_allocation](#table-portfolio-share-allocation) | 实际原买入/退出分配及前序 | 真实分配子身份及守恒关系，实际数量金额复用原经济分量。 |
| [portfolio_funding_flow](#table-portfolio-funding-flow) | 运行合法资金流及流前锚 | 原合法AUTHORIZATION_FLOW，外部流/初始基线/END交接不重复作F。 |
| [portfolio_nav_state](#table-portfolio-nav-state) | 独立NAV当前状态 | 实际独立NAV和可信峰值/回撤依据，非S追踪H或完整净收益。 |
| [portfolio_nav_observation](#table-portfolio-nav-observation) | 必要实际NAV观察及可靠替代依据 | 原实际观察/流边界、必要更正前序，不强制每轮曲线或全行情快照。 |
| [portfolio_risk_state](#table-portfolio-risk-state) | 总NAV回撤配置及独立锁存 | 仅原NAV回撤风险，不复活四项已取消风控。 |
| [portfolio_operation](#table-portfolio-operation) | P原操作及真实参与分量回执 | P自有原命令及真实跨owner参与，不另建全局操作平台。 |
| [portfolio_end_snapshot](#table-portfolio-end-snapshot) | 不可变交还前E04摘要 | 真实一次冻结；不复制逐份额全量，不作当前公共账。 |
| [portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 期初/期末账户真实观察参考 | R01/E04多资产观察摘要，不是P运行经济或A全响应镜像。 |

选表依据：稳定键与周期历史独立，公共/运行资本为实际共享保护资源，归属用单一资产分量；来源/认领多对多；原reservation头与多asset分量；独立实际负担与未定位影响区别；根/当前分量/精确原回执/必要效果支持真实前序与安全留存；logicalBuy/share/allocation身份不同，分配金额复用原component；NAV当前、真实观察、合法流锚及风险独立；原操作参与和不可变摘要/多资产参考有各自生命周期。无按接口、纯计算或展示对象建表。

<a id="table-real-active-key"></a>

### real_active_key — REAL稳定活动资格

稳定账户与symbol的唯一活动资格及空闲边界，不另建资格历史平台。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必；有证 | A稳定账户，不随Key变化 |
| symbol | TEXT | 必 | 实际固定symbol |
| owner_run_id | ID | 条件 | 真实活动REAL scope；确证空闲可空 |
| admission_revision | Rev | 必 | 实际活动资格/空闲边界代次 |
| owner_evidence | Evidence | 必 | 真实原CREATE/END回执、资格前后及旧路径证据 |
| affected_ref | Ref | 条件 | 原未知/保护引用，不替代T原操作 |
| changed_at | TimeUs | 必 | 可靠资格业务边界 |

**键、关联及索引：** PK(account_id,symbol)，条件UQ(owner_run_id)，实际账户/symbol与real_cycle一致；索引owner_run_id。无行时须原共同门、实际稳定键及真实DB约束，NULL不证明旧操作未成。

**生命周期、可靠效果及安全保留：** 真实CREATE同事务取得owner，ENDING仍持，可靠END_FINALIZE才释放并推进实际边界。稳定键/必要原空闲及未知证据保留，不因停用、重启、清理或窗口关闭释放。

**主定义与验收定位：** [PF-39](portfolio/LIFECYCLE.md#pf-39)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-41](portfolio/LIFECYCLE.md#pf-41)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-46](portfolio/QUERY.md#pf-46)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-real-cycle"></a>

### real_cycle — REAL周期及原可靠生命周期

P唯一REAL周期权威；S主控制、T真实出口独立。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id | ID | 必；不可复用 | REAL scope固定purpose |
| account_id | ID | 必 | A稳定账户及真实环境域 |
| symbol | TEXT | 必 | 原固定交易对 |
| create_operation_ref | Ref | 必 | T原CREATE及P实际分量回执 |
| created_at | TimeUs | 必 | 实际可靠初始化边界 |
| initial_root_id | ID | 必 | 原INITIAL_BASELINE身份 |
| initial_strategy_ref | Ref | 必 | 原S固定初始结果 |
| initial_parameters | Parts | 必 | 原本人初始本金/B/target/风险阈值/计划条件 |
| lifecycle | Enum | 必 | 已可靠待START/已START/ENDING/ENDED；未知另保原责任 |
| lifecycle_revision | Rev | 必 | 真实P生命周期及保护修订 |
| start_operation_ref | Ref | 条件 | 首次START原可靠结果 |
| first_started_at | TimeUs | 条件 | 仅可靠START才有 |
| start_plan_ref | Ref | 条件 | S原anchor/interval/固定计划 |
| end_entry_operation_ref | Ref | 条件 | 原本人END_ENTRY |
| end_entered_at | TimeUs | 条件 | 实际ENDING进入时点 |
| final_operation_ref | Ref | 条件 | 唯一可靠最终END原操作 |
| ended_at | TimeUs | 条件 | 实际唯一最终交接截止 |
| frozen_snapshot_id | ID | 条件 | 曾生成的snapshotId，删除后仍保 |
| handover_evidence | Evidence | 条件 | 原真实交接、S终止、T责任及资格释放 |
| summary_presence | Enum | 条件 | PRESENT/DELETED_PROVEN/UNAVAILABLE_OR_UNPROVEN |
| cleanup_evidence | Evidence | 条件 | 明细实际清理效果/保留依据 |
| impact_ref | Ref | 条件 | 本P原生命周期影响 |

**键、关联及索引：** PK(business_run_id)，UQ原CREATE规范身份；真实(account_id,symbol)对应稳定活动键。索引(account_id,symbol,created_at DESC,business_run_id)、(account_id,lifecycle,ended_at DESC,business_run_id)；可靠START及最终结束各仅一次，时间顺序按PF-42真实证明。

**生命周期、可靠效果及安全保留：** 无完整CREATE无正常周期。ENDING单向不可撤回，未START亦可合法结束；真实终态、曾冻结/删除事实、清理与当前公共责任独立。即使旧capital或摘要删除也保必要终态、原回执及不可复用证据。

**主定义与验收定位：** [PF-39](portfolio/LIFECYCLE.md#pf-39)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-41](portfolio/LIFECYCLE.md#pf-41)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-46](portfolio/QUERY.md#pf-46)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-public-capital"></a>

### portfolio_public_capital — 稳定账户公共资本头

共享P资本资源及实际局部头，资产数量由归属分量表达，不复制第二钱包。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| account_id | ID | 必 | 准确真实稳定账户域 |
| baseline_root_id | ID | 条件 | 原首次可信公共INITIAL_BASELINE |
| baseline_evidence | Evidence | 必 | 真实首次及可靠范围或实际未知 |
| capital_revision | Rev | 必 | 实际资产/归属修订 |
| membership_revision | Rev | 必 | 实际相关成员及共享责任头 |
| funding_revision | Rev | 必 | 来源/认领修订 |
| impact_revision | Rev | 必 | P实际相关影响头 |
| asset_coverage | Evidence | 必 | 实际已应用/归属范围及未知 |
| source_dependency | Ref | 条件 | A源及P实际应用依赖 |
| updated_at | TimeUs | 必 | 本P实际变动时点 |

**键、关联及索引：** PK(account_id)，有证A引用；公共及运行资本同层稳定排序；无行保护须真实共同门及稳定原键，成员头须覆盖所有实际相关写者。

**生命周期、可靠效果及安全保留：** 原公共基线仅一次，换Key/CREATE/灾后不重建；实际资本/成员/来源/影响变化同原事务更新相关头，不为GET/ACK更新。旧周期清理不删公共头或原防重。

**主定义与验收定位：** [PF-01](portfolio/ECONOMICS.md#pf-01)、[PF-02](portfolio/ECONOMICS.md#pf-02)、[PF-05](portfolio/CAPITAL.md#pf-05)、[PF-06](portfolio/CAPITAL.md#pf-06)、[PF-07](portfolio/CAPITAL.md#pf-07)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-10](portfolio/CAPITAL.md#pf-10)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-39](portfolio/LIFECYCLE.md#pf-39)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-50](portfolio/ECONOMICS.md#pf-50)、[PF-51](portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-capital"></a>

### portfolio_capital — 独立运行资本、现金分类及未来设置

每准确scope的资本资源；M/Q由ownership表达，名义本金与现金分类分别。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | REAL/SHADOW/BACKTEST |
| business_run_id | ID | 必 | 准确scope，BT为子运行 |
| symbol | TEXT | 必 | 原固定symbol |
| account_id | ID | REAL必；模拟无 | 真实A账户 |
| fixed_config_ref | Ref | 条件 | 原固定初始化/模拟配置 |
| initial_root_id | ID | 必 | 唯一初始化经济根 |
| initial_principal | Decimal | 必 | 原初始化本金 |
| principal_net_flow | Decimal | 条件 | 原合法后续本金净流及覆盖 |
| principal_cash | Decimal | 条件 | 实际已分类现金本金 |
| retained_profit_cash | Decimal | 条件 | 实际留存现金盈利 |
| pending_classification | Decimal | 条件 | 真实待分类现金 |
| classification_evidence | Evidence | 必 | 分类/已应用/实际资产与未知的对应 |
| initial_budget | Decimal | 必 | 原固定初始B |
| initial_target_capacity | Integer | 必 | 原初始target；历史值保原样 |
| future_budget | Decimal | 条件；新配置>0 | 未来买入预算 |
| target_capacity | Integer | 条件；新配置≥1 | J09 A-01；无产品固定最大值 |
| settings_revision | Rev | 必 | 实际设置版本 |
| capacity_revision | Rev | 必 | 原logicalBuy责任集合修订 |
| economic_revision | Rev | 必 | 本scope实际经济/数量/成本修订 |
| impact_revision | Rev | 必 | 实际影响头 |
| membership_revision | Rev | 必 | 相关归属/来源/份额/责任成员头 |
| capital_evidence | Evidence | 必 | 真实前序、范围及未解依据 |
| stats_basis_ref | Ref | 条件 | 需要时实际可证统计聚合原依据 |
| updated_at | TimeUs | 必 | 真实P可靠变化边界 |

**键、关联及索引：** PK(purpose,business_run_id)，REAL准确关联real_cycle；模拟仅合法独立scope。索引(account_id,symbol,purpose,business_run_id)。Integer为精确整数候选，位宽待验；不设occupied<=target/所有经济值非负约束拒真实事实。聚合如持久化须同实际原分量事务。

**生命周期、可靠效果及安全保留：** 合法初始化才建；原调资/设置/经济效果各走真实原事务，ENDING保责任。END后旧资本不作活动投影，不清零造新NAV锚；必要安全证据保留，已证旧纯展示明细可清。

**主定义与验收定位：** [PF-05](portfolio/CAPITAL.md#pf-05)、[PF-08](portfolio/CAPITAL.md#pf-08)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-10](portfolio/CAPITAL.md#pf-10)、[PF-11](portfolio/POSITION.md#pf-11)、[PF-12](portfolio/POSITION.md#pf-12)、[PF-13](portfolio/POSITION.md#pf-13)、[PF-17](portfolio/RISK.md#pf-17)、[PF-19](portfolio/RISK.md#pf-19)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-34](portfolio/DECISION-INPUT.md#pf-34)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-41](portfolio/LIFECYCLE.md#pf-41)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-46](portfolio/QUERY.md#pf-46)、[PF-49](portfolio/QUERY.md#pf-49)、[PF-51](portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-asset-ownership"></a>

### portfolio_asset_ownership — 实际资产归属分量

P已应用数量与A真实观察独立；公共未分配/公共BNB/运行/未证归属分别。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| ownership_id | ID | 必 | 原实际归属分量 |
| ownership_kind | Enum | 必 | PUBLIC_UNALLOCATED/PUBLIC_BNB/RUN/UNRESOLVED逻辑类别 |
| account_id | ID | REAL相关必；模拟无 | 原真实账户域 |
| purpose | Enum | RUN必 | 实际运行用途，公共不造scope |
| business_run_id | ID | RUN必 | 准确运行 |
| asset | TEXT | 必 | 真实币种 |
| applied_quantity | Decimal | 条件 | 可靠已应用原币值，保有符号异常 |
| quantity_knowledge | Evidence | 必 | 实际范围/已知小计/未证归属 |
| observed_balance_ref | Ref | 条件 | A实际同边界free/locked观察及原时点 |
| origin_relation | Ref | 条件 | 原归属/交接/分配必要原引用 |
| effect_revision | Rev | 必 | 实际归属/数量修订 |
| last_application_ref | Ref | 条件 | 真实原根分量及消费依据 |
| updated_at | TimeUs | 必 | 实际经济效果边界 |

**键、关联及索引：** PK(ownership_id)，公共条件UQ(account_id,asset,ownership_kind)，RUN UQ(scope,asset)；未证归属仅可证汇总，具体原根/影响留原对象；PUBLIC_BNB仅真实BNB。索引(account_id,asset,ownership_kind)、(scope,asset)。M/Q取实际归属，A观察不直接覆盖P。

**生命周期、可靠效果及安全保留：** 基线、T-ECON、原合法调资/END同事务维护。归属变化不增加实际总量，异常及未知不配平。旧退出管理历史不计当前资产，实际原根及必要历史依据按安全责任保。

**主定义与验收定位：** [PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-04](portfolio/ECONOMICS.md#pf-04)、[PF-05](portfolio/CAPITAL.md#pf-05)、[PF-07](portfolio/CAPITAL.md#pf-07)、[PF-08](portfolio/CAPITAL.md#pf-08)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-10](portfolio/CAPITAL.md#pf-10)、[PF-17](portfolio/RISK.md#pf-17)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-funding-source"></a>

### portfolio_funding_source — 原来源及实际资格

真实USDT来源、原类别及剩余资格，不另立资金额度账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| funding_source_id | ID | 必 | 稳定原来源子身份 |
| account_id | ID | 必 | REAL稳定账户 |
| origin_root_id | ID | 必；有证 | 原外部流/基线/释放等原实际经济根 |
| origin_component_key | TEXT | 必 | 真实来源或释放分量规范键 |
| origin_scope_ref | Ref | 条件 | 原释放/受限盈利/旧周期关联 |
| origin_evidence | Evidence | 必 | 原身份、类别、归属及真实证据 |
| source_category | Enum | 必 | PF-06原资格类别或待核知识 |
| business_boundary | Evidence | 必 | 真实生效/顺序/可知性 |
| source_quantity | Decimal | 条件 | 有证原来源量 |
| remaining_claimable | Decimal | 条件 | 尚未认领且真实存在量或可证小计 |
| remaining_evidence | Evidence | 必 | 真实认领/释放/消耗/占用及类别完整性 |
| source_revision | Rev | 必 | 原来源/资格修订 |
| dependency_refs | Evidence | 必 | A源/P应用/认领及真实影响 |
| impact_ref | Ref | 条件 | 原归属、承诺缺口或其它限制 |

**键、关联及索引：** PK(funding_source_id)，UQ(account_id,origin_root_id,origin_component_key)；END/释放须真实原根及原操作关系，类别变化不立新来源；索引(account_id,source_category,funding_source_id)、实际origin_scope键。

**生命周期、可靠效果及安全保留：** 外部USDT先公共来源；合法认领/释放同原事务。已结束盈利/旧卖净回款仅新初始化，待START仍活动；旧买释放按原类别。后继更正保真实原承诺及缺口，不追回、配平或绕道复投。剩余0不自动删除防重证据。

**主定义与验收定位：** [PF-05](portfolio/CAPITAL.md#pf-05)、[PF-06](portfolio/CAPITAL.md#pf-06)、[PF-08](portfolio/CAPITAL.md#pf-08)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-funding-allocation"></a>

### portfolio_funding_allocation — 原认领、释放及来源承接关系

实际多来源/部分认领的原关系，不是第二资金流。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| allocation_id | ID | 必 | 原来源效果子身份 |
| funding_source_id | ID | 必 | 准确原来源 |
| effect_root_id | ID | 条件 | 实际授权/初始化/外部根；纯交接不造流 |
| effect_operation_ref | Ref | 必 | 原真实动作/交接及可靠结果 |
| effect_component_key | TEXT | 必 | 稳定认领/释放/消耗子身份 |
| effect_kind | Enum | 必 | 原实际认领、释放、消耗、类别承接语义 |
| purpose | Enum | 条件 | 实际运行用途 |
| business_run_id | ID | 条件 | 原准确scope |
| asset | TEXT | 必；资格USDT | 实际资产 |
| applied_quantity | Decimal | 条件 | 真实来源效果，不额外加减资产 |
| source_category_evidence | Evidence | 必 | 原类别、实际限制/前后及真实前序 |
| successor_source_id | ID | 条件 | 合法释放等真实后继 |
| allocation_revision | Rev | 必 | 实际关系修订 |
| receipt_ref | Ref | 必 | 原可靠经济/操作效果 |

**键、关联及索引：** PK(allocation_id)，UQ(funding_source_id,原effect_operation规范键,effect_component_key)；kind/root为核对条件，不换键重认领。索引(funding_source_id,allocation_id)、(scope,allocation_id)、(effect_root_id,allocation_id)。

**生命周期、可靠效果及安全保留：** 与原来源剩余、实际归属、适用NAV/原回执同事务；结束/固定保留调整不造外部流/F。保已发生认领及实际必要后继证据，未知不删或释放。

**主定义与验收定位：** [PF-06](portfolio/CAPITAL.md#pf-06)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-reservation"></a>

### portfolio_reservation — 原请求唯一预占

一笔原request一份原责任，跨公共交接不换ID。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| reservation_id | ID | 必；不可复用 | 原预占身份 |
| purpose | Enum | 必 | 原运行用途 |
| business_run_id | ID | 必 | 原scope非当前归属 |
| symbol | TEXT | 必 | 原symbol |
| account_id | ID | REAL必；模拟无 | 真实账户域 |
| request_ref | Ref | 必 | T原唯一request及intent |
| acceptance_ref | Ref | 必 | 原AcceptanceKey及可靠原接纳 |
| logical_buy_id | ID | 条件 | 原适用logicalBuy，卖出按真实分配 |
| original_demand | Evidence | 必 | 原完整B或固定卖量及实际必要费用责任 |
| ownership_kind | Enum | 必 | 原运行或已证公共交接 |
| handover_ref | Ref | 条件 | 原结束及T遗留/实际P交接证据 |
| responsibility_revision | Rev | 必 | 实际责任/消费修订 |
| closure_evidence | Evidence | 条件 | 全部实际关闭及旧路径封闭 |
| effect_receipt_ref | Ref | 条件 | 真实原接纳/应用/交接回执 |
| created_at | TimeUs | 必 | 原可靠接纳边界 |

**键、关联及索引：** PK(reservation_id)，UQ原执行域+准确原request规范键；scope、AcceptanceKey为核对条件。索引(account_id,ownership_kind,reservation_id)、(scope,logical_buy_id)，T物理键MIG-3联核。

**生命周期、可靠效果及安全保留：** T-ACCEPT同事务创建；T-ECON/原可靠关闭更新；Candidate/Claim/取消不建第二预占。END仅同一ID转公共，清理须保原消费、固定R及防重。

**主定义与验收定位：** [PF-10](portfolio/CAPITAL.md#pf-10)、[PF-12](portfolio/POSITION.md#pf-12)、[PF-13](portfolio/POSITION.md#pf-13)、[PF-14](portfolio/POSITION.md#pf-14)、[PF-16](portfolio/POSITION.md#pf-16)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-41](portfolio/LIFECYCLE.md#pf-41)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-47](portfolio/QUERY.md#pf-47)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-reservation-component"></a>

### portfolio_reservation_component — 实际资源分量及独立固定R

多asset/用途实际分量，真实消费与E05固定控制独立。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| reservation_id | ID | 必 | 原reservation |
| component_key | TEXT | 必 | 稳定资产/用途/子身份 |
| asset | TEXT | 必 | 实际责任币种 |
| resource_role | Enum | 必 | 原预算、数量或实际费用负担 |
| original_amount | Decimal | 条件 | 原固定需求 |
| consumed_amount | Decimal | 条件 | 原已可靠实际消费 |
| remaining_possible | Decimal | 条件 | 真实未清/可能消耗量或小计 |
| released_amount | Decimal | 条件 | 原可靠解除分量，非返款 |
| responsibility_evidence | Evidence | 必 | 实际余责/费/可能H/关闭及归属 |
| locked_overlap_evidence | Evidence | 条件 | 实际L与同责I映射、原观察时点 |
| funding_relation_ref | Ref | 条件 | 原来源/现金分类关系 |
| legacy_fixed_amount | Decimal | 条件 | 原可靠交接固定R，未知非0 |
| legacy_fixed_evidence | Evidence | 条件 | 原交接值及ADJUST/COMPLETE真实效果 |
| legacy_fixed_revision | Rev | 条件 | 固定控制独立修订 |
| component_revision | Rev | 必 | 实际责任/消费修订 |
| last_effect_ref | Ref | 条件 | 原目标与可靠回执 |

**键、关联及索引：** PK(reservation_id,component_key)，键包含实际asset/role/子身份；索引(asset,reservation_id,component_key)及真实归属连接。同边界L/R/I/D去重需证据；无逐单BNB硬预占。

**生命周期、可靠效果及安全保留：** T-ECON实际消费不自动改已交接固定R；仅END初设及本人ADJUST/COMPLETE更新固定控制。终态/ACK/已消费不等解除；超额真实事实及独立D另保，R释放非返款。

**主定义与验收定位：** [PF-10](portfolio/CAPITAL.md#pf-10)、[PF-13](portfolio/POSITION.md#pf-13)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-23](portfolio/ECONOMICS.md#pf-23)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-liability"></a>

### portfolio_liability — 独立实际未反映负担

有证尚未反映的真实负担，独立D只计未被L/R覆盖部分。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| liability_id | ID | 必 | 原责任子身份 |
| responsibility_key | TEXT | 必 | 实际原根/请求/未定位影响规范键 |
| asset | TEXT | 条件 | 已证币种或实际未知范围 |
| account_id | ID | REAL必 | 原账户 |
| scope_ref | Ref | 条件 | 有证所属scope或公共/待核 |
| origin_ref | Ref | 必 | 真实事实/原责任及业务边界 |
| known_amount | Decimal | 条件 | 实际未反映负担值/已知小计 |
| coverage_evidence | Evidence | 必 | 与已反映资产及L/R覆盖、可能范围 |
| linked_reservation_ref | Ref | 条件 | 真实原占用关联，不虚造 |
| liability_revision | Rev | 必 | 实际负担修订 |
| application_ref | Ref | 条件 | 原已反映/解除实际效果 |
| impact_ref | Ref | 必 | 实际原未决影响 |

**键、关联及索引：** PK(liability_id)，UQ原执行域（REAL稳定账户或准确模拟scope）+responsibility_key+实际资产/分量语义；未知asset用原真实范围身份而非NULL绕键。索引(account_id,asset,liability_id)及原scope。NAV的L是所属未反映真实负担，与占用并集D/L概念不同。

**生命周期、可靠效果及安全保留：** 原事实/应用实际证据可靠维护；不能数值化的责任仅pending/范围。后继实际反映同原应用更新，END交接及安全清理不得丢未清负担。

**主定义与验收定位：** [PF-02](portfolio/ECONOMICS.md#pf-02)、[PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-05](portfolio/CAPITAL.md#pf-05)、[PF-07](portfolio/CAPITAL.md#pf-07)、[PF-08](portfolio/CAPITAL.md#pf-08)、[PF-10](portfolio/CAPITAL.md#pf-10)、[PF-17](portfolio/RISK.md#pf-17)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-application"></a>

### portfolio_application — 五类原经济根及应用头

真实唯一原根，不复制T事实或依当前scope生成。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| root_id | ID | 必；不可复用 | P稳定定位非业务键替代 |
| root_kind | Enum | 必 | 五类互斥根 |
| origin_key | TEXT | 必 | 无损规范原复合身份 |
| account_id | ID | 真实根适用必 | A稳定账户，模拟无 |
| symbol | TEXT | 条件 | 实际Fill/模拟/运行symbol |
| trade_id | TEXT | REAL_FILL必 | 实际tradeId |
| order_ref | Ref | 条件 | 实际orderId核对关系，同根冲突保证据 |
| origin_purpose | Enum | 条件 | 真实有证原scope |
| origin_run_id | ID | 条件 | 原运行非当前归属 |
| sim_order_ref | Ref | SIM_FILL必 | 原模拟订单及成交观察 |
| source_flow_ref | ID | EXTERNAL_FLOW必 | A原sourceFlowRef |
| origin_operation_ref | Ref | 条件 | 原授权/初始化操作 |
| baseline_kind | Enum | INITIAL_BASELINE必 | 公共或运行初始化 |
| original_request_ref | Ref | 条件 | 正常原请求，有证外部不适用/疑似缺证区分 |
| original_buy_basis | Ref | 条件 | 原买入快照或BT固定依据 |
| origin_evidence | Evidence | 必 | 真实来源/事实/归属及冲突证据 |
| business_at | TimeUs | 条件 | 真实业务时间 |
| business_boundary | Evidence | 必 | 原先后、可知及范围 |
| target_revision | Rev | 必 | P原目标版本 |
| dependency_refs | Evidence | 必 | 实际source/fact/target及前序 |
| application_knowledge | Evidence | 必 | 已知/最终/未解实际范围 |
| last_receipt_ref | Ref | 条件 | 原实际回执指针，不代指定修订 |
| root_revision | Rev | 必 | 实际根及关系修订 |

**键、关联及索引：** PK(root_id)，UQ(root_kind,origin_key)；REAL_FILL=(exchange,environment,StableAccountKey,symbol,tradeId)，orderId核对非唯一键；SIM_FILL=(scope,simOrderId,原成交观察身份)；EXTERNAL_FLOW=(稳定账户域,sourceFlowRef)；AUTHORIZATION_FLOW=(scope,operationId)；INITIAL_BASELINE为公共稳定账户基线或准确运行初始化。校验规范编码及组成值，索引(account_id,symbol,trade_id)、source_flow_ref、(origin_scope,business_at DESC,root_id)。

**生命周期、可靠效果及安全保留：** 未证根只保观察/影响及实际接收；已证原根不因费用/后继/归属/清理重立。实际正常QSP原request与买入依据可追溯；外部不造、疑似缺证保限制。END后旧纯历史可安全清理，原当前公共/防重必要身份和已应用值保。

**主定义与验收定位：** [PF-01](portfolio/ECONOMICS.md#pf-01)、[PF-02](portfolio/ECONOMICS.md#pf-02)、[PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-04](portfolio/ECONOMICS.md#pf-04)、[PF-05](portfolio/CAPITAL.md#pf-05)、[PF-06](portfolio/CAPITAL.md#pf-06)、[PF-07](portfolio/CAPITAL.md#pf-07)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-21](portfolio/ECONOMICS.md#pf-21)、[PF-22](portfolio/ECONOMICS.md#pf-22)、[PF-23](portfolio/ECONOMICS.md#pf-23)、[PF-24](portfolio/ECONOMICS.md#pf-24)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-32](portfolio/ECONOMICS.md#pf-32)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-application-component"></a>

### portfolio_application_component — 当前可信目标与原已应用分量

稳定ComponentKey下的原目标及应用；纯计算功能仅取已有依据，不产生新持久分量。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| root_id | ID | 必 | 原application |
| component_key | TEXT | 必 | 经济语义+实际原对象/asset/分配子身份 |
| component_kind | Enum | 必 | 资产、费、双成本、分类、消费、统计、流锚/非加法语义 |
| asset | TEXT | 条件 | 实际原币/计价单位 |
| original_object_ref | Ref | 必 | 原作用对象及真实子身份 |
| purpose | Enum | 条件 | 实际原运行用途 |
| business_run_id | ID | 条件 | 准确原scope |
| logical_buy_id | ID | 条件 | 真实关系 |
| share_id | ID | 条件 | 准确份额 |
| allocation_id | ID | 条件 | 真实分配子身份 |
| current_ownership_ref | Ref | 条件 | 实际当前公共/运行/待核归属 |
| target_decimal | Decimal | 条件 | 可信十进制目标 |
| target_ratio | Ratio | 条件 | 可信精确派生目标 |
| target_state | Parts | 条件 | 非加法目标及前序 |
| known | Bool | 必 | 当前目标可信，未知不填0 |
| final | Bool | 必 | 当前实际最终性，final蕴含known |
| applied_decimal | Decimal | 条件 | 原可靠已应用十进制 |
| applied_ratio | Ratio | 条件 | 原可靠已应用精确值 |
| applied_state | Parts | 条件 | 原可靠非加法投影 |
| applied_evidence | Evidence | 必 | 确无应用/已应用/证据受损区分 |
| source_fact_dependency | Evidence | 必 | 准确原source/fact及实际前序 |
| target_revision | Rev | 必 | P原目标版本 |
| consumed_dependency | Evidence | 条件 | 实际接收/处理依赖及真实范围 |
| unresolved_ref | Ref | 条件 | 实际未证/冲突及影响 |
| component_revision | Rev | 必 | 原可靠分量修订 |
| receipt_id | ID | 条件 | 准确实际应用回执 |

**键、关联及索引：** PK(root_id,component_key)，按实际语义择Decimal/Ratio/Parts，known须有真实值/证据；final⇒known。索引(scope,root_id,component_key)、(scope,logical_buy_id,root_id)、(scope,share_id,root_id)、(allocation_id,root_id)。原scope与当前归属独立；未知不覆盖历史applied。

**生命周期、可靠效果及安全保留：** 同T-ECON实际投影、消费、未解及回执可靠提交。新可信目标减原已应用值；非加法核前序。旧值被质疑保历史应用，不撤0；同修订或有证旧祖先不重复应用；交接/清理不丢防重。

**主定义与验收定位：** [PF-01](portfolio/ECONOMICS.md#pf-01)、[PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-04](portfolio/ECONOMICS.md#pf-04)、[PF-05](portfolio/CAPITAL.md#pf-05)、[PF-06](portfolio/CAPITAL.md#pf-06)、[PF-07](portfolio/CAPITAL.md#pf-07)、[PF-08](portfolio/CAPITAL.md#pf-08)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-10](portfolio/CAPITAL.md#pf-10)、[PF-12](portfolio/POSITION.md#pf-12)、[PF-13](portfolio/POSITION.md#pf-13)、[PF-14](portfolio/POSITION.md#pf-14)、[PF-15](portfolio/POSITION.md#pf-15)、[PF-17](portfolio/RISK.md#pf-17)、[PF-18](portfolio/RISK.md#pf-18)、[PF-19](portfolio/RISK.md#pf-19)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-21](portfolio/ECONOMICS.md#pf-21)、[PF-22](portfolio/ECONOMICS.md#pf-22)、[PF-23](portfolio/ECONOMICS.md#pf-23)、[PF-24](portfolio/ECONOMICS.md#pf-24)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-26](portfolio/ECONOMICS.md#pf-26)、[PF-27](portfolio/ECONOMICS.md#pf-27)、[PF-28](portfolio/ECONOMICS.md#pf-28)、[PF-29](portfolio/ECONOMICS.md#pf-29)、[PF-30](portfolio/ECONOMICS.md#pf-30)、[PF-31](portfolio/ECONOMICS.md#pf-31)、[PF-32](portfolio/ECONOMICS.md#pf-32)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-34](portfolio/DECISION-INPUT.md#pf-34)、[PF-35](portfolio/DECISION-INPUT.md#pf-35)、[PF-36](portfolio/DECISION-INPUT.md#pf-36)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-economic-receipt"></a>

### portfolio_economic_receipt — 准确原接收、应用及消费回执

按准确原交付/原操作和实际依赖查询；根未定位时仍可承接真实未解责任。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| receipt_id | ID | 必；不可复用 | 实际可靠原回执 |
| receipt_key | TEXT | 必 | 原交付/实际原处理身份及准确依赖组合 |
| root_id | ID | 条件 | 有证真实root |
| responsibility_ref | Ref | 条件 | 根未证时原观察/责任 |
| original_delivery_ref | Ref | 条件 | A固定目标或T原待交 |
| operation_ref | Ref | 条件 | 真实原操作/合法内部处理 |
| dependency_refs | Evidence | 必 | 真实source/fact/target、完整原规范内容及前序 |
| target_revision | Rev | 条件 | 实际原目标版本 |
| accepted_scope | Range | 必 | 可靠接收真实范围 |
| applied_scope | Range | 必 | 实际应用真实范围及分量关联 |
| unresolved_scope | Range | 必 | 真实未解及保护范围 |
| result_kind | Enum | 必 | 原可靠结果知识 |
| business_boundary | Evidence | 必 | 原事实及应用/可知边界 |
| effect_at | TimeUs | 必 | 本可靠效果时点 |
| impact_evidence | Evidence | 必 | 实际影响及准确消费/保护 |
| receipt_revision | Rev | 必 | 真实回执知识版本，不改已成效果 |

**键、关联及索引：** PK(receipt_id)，UQ(receipt_key)，真实原域/原交付及完整准确依赖组合；同一原调用须稳定定位，禁止用临时targetRevision换键逃冲突。仅有证真实后继才形成不同处理结果。root空须真实responsibility_ref；索引(root_id,target_revision,receipt_id)、准确原delivery/源事实可检索键。

**生命周期、可靠效果及安全保留：** 只保存可靠实际接收/应用结果，PENDING_EVIDENCE可承接未决，部分接收不整项ACK。COMMIT未知沿原键/真实封闭及新RC查结果；旧回执不代新状态。必要回执及实际防重保留。

**主定义与验收定位：** [PF-02](portfolio/ECONOMICS.md#pf-02)、[PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-04](portfolio/ECONOMICS.md#pf-04)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-application-effect"></a>

### portfolio_application_effect — 原回执必要实际效果及前序

必要历史前后值/更正依据；不保存每次重送或全量版本。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| receipt_id | ID | 必 | 准确原经济回执 |
| root_id | ID | 必 | 真实原根 |
| component_key | TEXT | 必 | 稳定原分量 |
| effect_kind | Enum | 必 | 加法差额/非加法更新/真实知识变化 |
| before_value | Parts | 条件 | 原已应用精确值/状态及前序 |
| after_value | Parts | 条件 | 可靠实际新目标及已应用值 |
| delta_value | Ratio | 条件 | 加法精确差额，非加法不作差 |
| value_asset | TEXT | 条件 | 实际原币/计价 |
| original_scope_ref | Ref | 条件 | 真实历史原scope/归属 |
| logical_buy_id | ID | 条件 | 实际原关系 |
| share_id | ID | 条件 | 真实份额 |
| allocation_id | ID | 条件 | 原分配子身份 |
| business_at | TimeUs | 条件 | 原真实业务时点 |
| dependency_evidence | Evidence | 必 | 原值、依赖、真实先后及知识 |
| retained_basis_ref | Ref | 条件 | 实际不可变依据/更正引用 |

**键、关联及索引：** PK(receipt_id,root_id,component_key)，准确原回执/根/分量关联；索引(root_id,component_key,receipt_id)、真实scope及business_at/稳定键、logicalBuy/share。Parts仅真实必要精确值或可靠引用。

**生命周期、可靠效果及安全保留：** 仅在可靠实际效果有原安全/查询用途时保存；等价引用可代复制。当前权威为application_component，历史值不可再次加到账；旧实际结果独立，安全清理不丢必要前序。

**主定义与验收定位：** [PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-04](portfolio/ECONOMICS.md#pf-04)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-21](portfolio/ECONOMICS.md#pf-21)、[PF-22](portfolio/ECONOMICS.md#pf-22)、[PF-23](portfolio/ECONOMICS.md#pf-23)、[PF-24](portfolio/ECONOMICS.md#pf-24)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-32](portfolio/ECONOMICS.md#pf-32)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-pending-impact"></a>

### portfolio_pending_impact — 原待应用影响及依赖范围

原T事实先登记P影响，可未定位root，非全局READY。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| impact_id | ID | 必 | 可靠原影响身份 |
| impact_key | TEXT | 必 | 原执行域+根/真实责任及准确依赖/影响身份 |
| root_id | ID | 条件 | 已证原经济根 |
| responsibility_ref | Ref | 必 | 实际原责任/源/事实 |
| account_id | ID | REAL相关必 | 稳定账户 |
| scope_ref | Ref | 条件 | 真实scope或公共/待核 |
| affected_range | Range | 必 | 实际可能依赖资产/范围及成员 |
| dependency_refs | Evidence | 必 | 原source/fact及实际登记内容 |
| pending_parts | Parts | 必 | 未解分量和原因 |
| resolved_parts | Parts | 条件 | 准确已核分量及依据 |
| successor_ref | Ref | 条件 | 真实原后继或根关联 |
| impact_revision | Rev | 必 | 实际影响修订 |
| registration_receipt | Ref | 必 | 可靠原登记结果 |
| resolution_receipt | Ref | 条件 | 实际处理回执 |
| business_boundary | Evidence | 必 | 原事实/可靠登记及可知边界 |

**键、关联及索引：** PK(impact_id)，UQ(impact_key)核原内容；索引(account_id,实际未解范围键,impact_id)、(root_id,impact_id)、准确scope/asset及未清条件索引；大集合按实际子身份分行。

**生命周期、可靠效果及安全保留：** T-MERGE与影响同事务，未定位转根同事务无空窗；仅清实际准确分量，旧ACK不清新影响/其它根。无法可靠保护停依赖新增动作；清理不丢实际迟到责任。

**主定义与验收定位：** [PF-02](portfolio/ECONOMICS.md#pf-02)、[PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-04](portfolio/ECONOMICS.md#pf-04)、[PF-05](portfolio/CAPITAL.md#pf-05)、[PF-06](portfolio/CAPITAL.md#pf-06)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-10](portfolio/CAPITAL.md#pf-10)、[PF-13](portfolio/POSITION.md#pf-13)、[PF-17](portfolio/RISK.md#pf-17)、[PF-18](portfolio/RISK.md#pf-18)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-26](portfolio/ECONOMICS.md#pf-26)、[PF-27](portfolio/ECONOMICS.md#pf-27)、[PF-28](portfolio/ECONOMICS.md#pf-28)、[PF-29](portfolio/ECONOMICS.md#pf-29)、[PF-30](portfolio/ECONOMICS.md#pf-30)、[PF-31](portfolio/ECONOMICS.md#pf-31)、[PF-32](portfolio/ECONOMICS.md#pf-32)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-34](portfolio/DECISION-INPUT.md#pf-34)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-39](portfolio/LIFECYCLE.md#pf-39)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-50](portfolio/ECONOMICS.md#pf-50)、[PF-51](portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-logical-buy"></a>

### portfolio_logical_buy — 原逻辑买入、冻结B及容量

每原logicalBuy唯一容量及人工锁权威。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 原运行用途 |
| business_run_id | ID | 必 | 准确scope |
| logical_buy_id | ID | 必；不可复用 | 原logicalBuy |
| symbol | TEXT | 必 | 固定symbol |
| original_request_ref | Ref | 必；正常接纳 | 原买入request |
| acceptance_ref | Ref | 必 | 真实原AcceptanceKey映射 |
| original_budget | Decimal | 必 | 原冻结B |
| buy_snapshot_ref | Ref | REAL/SHADOW正常必 | 不可变原买入快照 |
| bt_config_ref | Ref | BT必 | 固定子运行配置，非虚假snapshot |
| reservation_id | ID | 条件 | 原买入唯一预占 |
| created_at | TimeUs | 必 | 原可靠接纳 |
| capacity_state | Evidence | 必 | 原未清/关闭/迟到及完整责任证据 |
| closed_at | TimeUs | 条件 | 实际可靠关闭 |
| first_fill_at | TimeUs | 条件 | 最早可信真实正成交 |
| first_fill_evidence | Evidence | 必 | 实际首成覆盖、未首成/未知 |
| gross_buy_quantity | Decimal | 条件 | 实际毛量和 |
| weighted_buy_numerator | Ratio | 条件 | Σ(p×g)精确分子 |
| manual_locked | Bool | 条件 | 有效原人工锁，未知非false |
| manual_lock_revision | Rev | 必 | 真实锁修订 |
| manual_lock_ref | Ref | 条件 | 原本人操作/实际影响 |
| logical_buy_revision | Rev | 必 | 实际经济/责任修订 |
| impact_ref | Ref | 条件 | 原未清及依赖 |

**键、关联及索引：** PK(scope,logical_buy_id)，UQ原scope+真实AcceptanceKey/买入request映射；索引(scope,first_fill_at,logical_buy_id)、(scope,实际容量责任条件,logical_buy_id)。聚合可证同事务维护或有界派生；不建机会/firstFill/计时器表。

**生命周期、可靠效果及安全保留：** T-ACCEPT同reservation建原B/容量；首成不重复计数，有证更早迟到修正；完整责任关闭才释放，有证迟到恢复同原容量。人工锁后到share继承，不阻真实经济；目标降低不取消原责任。

**主定义与验收定位：** [PF-11](portfolio/POSITION.md#pf-11)、[PF-12](portfolio/POSITION.md#pf-12)、[PF-13](portfolio/POSITION.md#pf-13)、[PF-14](portfolio/POSITION.md#pf-14)、[PF-15](portfolio/POSITION.md#pf-15)、[PF-16](portfolio/POSITION.md#pf-16)、[PF-22](portfolio/ECONOMICS.md#pf-22)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-26](portfolio/ECONOMICS.md#pf-26)、[PF-28](portfolio/ECONOMICS.md#pf-28)、[PF-31](portfolio/ECONOMICS.md#pf-31)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-34](portfolio/DECISION-INPUT.md#pf-34)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-47](portfolio/QUERY.md#pf-47)、[PF-48](portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-share"></a>

### portfolio_share — 实际份额与精确经济basis

原份额Q/双成本/W，S唯一当前绑定、H及止损。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 真实scope |
| business_run_id | ID | 必 | 准确运行 |
| share_id | ID | 必；不可复用 | 原份额 |
| logical_buy_id | ID | 必 | 原logicalBuy |
| symbol | TEXT | 必 | 固定symbol |
| creation_allocation_ref | Ref | 必 | 原实际建立分配 |
| original_buy_basis | Ref | 必；正常份额 | 原买入快照或BT固定配置 |
| management_evidence | Evidence | 必 | 真实归并/独立边界及可信原管理历史 |
| remaining_quantity | Decimal | 条件 | 真实净余Q含尾量，异常如实保 |
| cash_cost | Ratio | 条件 | 精确剩余现金成本 |
| economic_cost | Ratio | 条件 | 精确剩余完整经济成本 |
| gross_buy_quantity | Decimal | 条件 | 原share实际毛量 |
| weighted_buy_numerator | Ratio | 条件 | 原share Σ(p×g)，W取精确比 |
| quantity_cost_evidence | Evidence | 必 | 数量/双成本/费/归属知识及原前序 |
| ownership_ref | Ref | 条件 | 当前管理归属/END映射 |
| economic_revision | Rev | 必 | 实际经济basis修订 |
| quantity_revision | Rev | 必 | 数量/分配修订 |
| created_at | TimeUs | 必 | 实际建立边界 |
| impact_ref | Ref | 条件 | 未解归属/费/保护 |

**键、关联及索引：** PK(scope,share_id)，同scope真实logicalBuy关系；原creation_allocation规范身份唯一映射实际首次建立。索引(scope,logical_buy_id,share_id)、(scope,created_at DESC,share_id)。不复制人工锁/当前snapshot/epoch/H；Q=0不自动关闭容量。

**生命周期、可靠效果及安全保留：** T-ECON按真实管理前序建立/归并。曾trackingEpoch（含未激活）或开始卖出后新到账独立share；未知不能猜。原Q/双成本/分配/回执同事务，真实资产独立已证分量不丢。结束后旧明细按PF-45安全清理。

**主定义与验收定位：** [PF-14](portfolio/POSITION.md#pf-14)、[PF-15](portfolio/POSITION.md#pf-15)、[PF-16](portfolio/POSITION.md#pf-16)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-21](portfolio/ECONOMICS.md#pf-21)、[PF-22](portfolio/ECONOMICS.md#pf-22)、[PF-23](portfolio/ECONOMICS.md#pf-23)、[PF-24](portfolio/ECONOMICS.md#pf-24)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-26](portfolio/ECONOMICS.md#pf-26)、[PF-27](portfolio/ECONOMICS.md#pf-27)、[PF-28](portfolio/ECONOMICS.md#pf-28)、[PF-29](portfolio/ECONOMICS.md#pf-29)、[PF-30](portfolio/ECONOMICS.md#pf-30)、[PF-31](portfolio/ECONOMICS.md#pf-31)、[PF-32](portfolio/ECONOMICS.md#pf-32)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-34](portfolio/DECISION-INPUT.md#pf-34)、[PF-35](portfolio/DECISION-INPUT.md#pf-35)、[PF-36](portfolio/DECISION-INPUT.md#pf-36)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-47](portfolio/QUERY.md#pf-47)、[PF-48](portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-share-allocation"></a>

### portfolio_share_allocation — 实际原买入/退出分配及前序

真实分配子身份及守恒关系，实际数量金额复用原经济分量。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| allocation_id | ID | 必；不可复用 | 原分配稳定身份 |
| root_id | ID | 必 | 原成交经济根 |
| allocation_key | TEXT | 必 | 原分配子身份/实际ordinal规范键 |
| purpose | Enum | 必 | 原scope用途 |
| business_run_id | ID | 必 | 原运行 |
| logical_buy_id | ID | 必 | 真实逻辑买入 |
| share_id | ID | 条件 | 有证实际份额，未证不选 |
| allocation_role | Enum | 必 | BUY到账/EXIT实际分配 |
| ordinal | Integer | 条件 | 实际合法固定顺序，非消息到达 |
| request_ref | Ref | 条件 | 实际原买入/退出请求及原单范围 |
| fixed_basis_ref | Ref | 条件 | 原买入依据/原固定卖出授权 |
| weight_evidence | Evidence | 必 | 实际权重、原币单位/余数守恒及毛量/价格证据 |
| predecessor_ref | Ref | 条件 | 原真实经济前序/结转成本及后继 |
| management_ref | Ref | 条件 | 原真实管理边界证据 |
| dependency_refs | Evidence | 必 | 事实/逐费/分配/前序版本 |
| allocation_revision | Rev | 必 | 实际分配修订 |
| knowledge | Evidence | 必 | 真实守恒/完整性及未解 |

**键、关联及索引：** PK(allocation_id)，UQ(root_id,allocation_key)，同scope真实logicalBuy/share关系；索引(scope,share_id,root_id,allocation_id)、(scope,logical_buy_id,root_id)、真实request键。原毛量、quote、逐fee、成本及差额由allocation_id关联真实component；后继不任意换键。

**生命周期、可靠效果及安全保留：** 原T-ECON保存真实分配与Q/双成本/消费。按PF-22实际原币单位和固定ordinal量化守恒，缺证不猜。实际更正从最早受影响basis核完整后继，独立新仓不混；留真实必要前序及防重。

**主定义与验收定位：** [PF-14](portfolio/POSITION.md#pf-14)、[PF-15](portfolio/POSITION.md#pf-15)、[PF-20](portfolio/ECONOMICS.md#pf-20)、[PF-21](portfolio/ECONOMICS.md#pf-21)、[PF-22](portfolio/ECONOMICS.md#pf-22)、[PF-23](portfolio/ECONOMICS.md#pf-23)、[PF-24](portfolio/ECONOMICS.md#pf-24)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-26](portfolio/ECONOMICS.md#pf-26)、[PF-32](portfolio/ECONOMICS.md#pf-32)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-34](portfolio/DECISION-INPUT.md#pf-34)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-47](portfolio/QUERY.md#pf-47)、[PF-48](portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-funding-flow"></a>

### portfolio_funding_flow — 运行合法资金流及流前锚

原合法AUTHORIZATION_FLOW，外部流/初始基线/END交接不重复作F。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| flow_id | ID | 必 | 真实合法流定位 |
| root_id | ID | 必 | 原授权流根 |
| purpose | Enum | 必 | 准确scope用途 |
| business_run_id | ID | 必 | 原运行 |
| operation_ref | Ref | 必 | 原本人资金命令及可靠结果 |
| flow_kind | Enum | 必 | 原本金增加/减少或留存盈利减少、合法模拟用途 |
| flow_amount | Decimal | 必 | 真实已发生有符号F，不因更正改写 |
| business_at | TimeUs | 条件 | 真实生效时点 |
| boundary_evidence | Evidence | 必 | 原业务顺序/价格及可知 |
| source_allocation_ref | Ref | 条件 | 实际认领/释放集合引用 |
| pre_nav_ref | Ref | 条件 | 原真实流前锚/实际替代投影 |
| e_before | Ratio | 条件 | 流前E |
| u_before | Ratio | 条件 | 流前U |
| v_before | Ratio | 条件 | 正v或合法零规模原锚 |
| h_before | Ratio | 条件 | 原可信高点 |
| e_after | Ratio | 条件 | 后E |
| u_after | Ratio | 条件 | 后U |
| v_after | Ratio | 条件 | 后v，零规模不算0/0 |
| h_after | Ratio | 条件 | 后高点 |
| zero_anchor_ref | Ref | 条件 | 真实合法零规模证明 |
| anchor_knowledge | Evidence | 必 | 原当时依据、替代范围及可信/未知 |
| flow_revision | Rev | 必 | 实际锚/替代投影修订 |
| receipt_ref | Ref | 必 | 实际原操作/经济回执 |

**键、关联及索引：** PK(flow_id)，UQ(root_id)及scope+operationId一致；索引(scope,business_at DESC,flow_id)。原F及实际授权不可因锚修正而改；原当时知识保真实原回执或必要观察引用。

**生命周期、可靠效果及安全保留：** PF-09同真实来源、归属、NAV及回执提交；后继只在原完整有序闭包更新锚。非正/缺证停止可信派生、保原已发生操作；不造负U或重设1。

**主定义与验收定位：** [PF-09](portfolio/CAPITAL.md#pf-09)、[PF-17](portfolio/RISK.md#pf-17)、[PF-18](portfolio/RISK.md#pf-18)、[PF-19](portfolio/RISK.md#pf-19)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-nav-state"></a>

### portfolio_nav_state — 独立NAV当前状态

实际独立NAV和可信峰值/回撤依据，非S追踪H或完整净收益。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 原用途 |
| business_run_id | ID | 必 | 原scope |
| initial_root_id | ID | 必 | 唯一可信初始化根 |
| initial_nav_ref | Ref | 必 | 真实首锚/E0>0证据 |
| equity | Ratio | 条件 | 当前实际E，可非正 |
| units | Ratio | 条件 | 精确U，合法零规模0 |
| unit_nav | Ratio | 条件 | 当前v，U=0不造0/0 |
| high_nav | Ratio | 条件 | 可信H_nav |
| drawdown | Ratio | 条件 | 真实DD，可≥100% |
| max_drawdown | Ratio | 条件 | 最大可信DD |
| max_drawdown_ref | Ref | 条件 | 原真实观察/合法流前锚 |
| zero_scale_anchor | Evidence | 条件 | 严格全清原正v/H_nav及接续证据 |
| current_observation_ref | Ref | 条件 | 真实原观察/流锚及版本 |
| last_trusted_ref | Ref | 条件 | 最后可信历史非当前 |
| nav_knowledge | Evidence | 必 | 实际资产、价格、负担、前序及未证 |
| nav_revision | Rev | 必 | 实际值/知识/依赖修订 |
| impact_ref | Ref | 条件 | 原闭包待核范围 |

**键、关联及索引：** PK(scope)，准确capital；点读及实际观察/流引用索引；初始可靠才U=E0,v=H_nav=1。真实非正保值，不限制DD≤1；风险独立。

**生命周期、可靠效果及安全保留：** 合法初始化、实际观察/经济变化/调资/必要发单前核及真实更正更新必要值；不因行情tick/GET造正式轮。零规模保原锚；缺证不更新可信峰值；交还不造F，旧明细安全清理。

**主定义与验收定位：** [PF-17](portfolio/RISK.md#pf-17)、[PF-18](portfolio/RISK.md#pf-18)、[PF-19](portfolio/RISK.md#pf-19)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)、[PF-51](portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-nav-observation"></a>

### portfolio_nav_observation — 必要实际NAV观察及可靠替代依据

原实际观察/流边界、必要更正前序，不强制每轮曲线或全行情快照。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| observation_id | ID | 必；不可复用 | 实际已保存原观察/替代记录 |
| purpose | Enum | 必 | 准确用途 |
| business_run_id | ID | 必 | 原scope |
| observation_key | TEXT | 必 | 真实原观察/计划或事实/流边界身份 |
| trigger_kind | Enum | 必 | 初始/合法观察/经济/流边界/最终实际用途 |
| business_at | TimeUs | 条件 | 真实原业务时间 |
| knowledge_boundary | Evidence | 必 | 当时可知、真实先后及实际时点 |
| m_cash | Decimal | 条件 | 实际M |
| q_base | Decimal | 条件 | 真实Q含尾量 |
| price_evidence | Evidence | 条件 | 合法p、实际时点/质量/版本 |
| liability_value | Ratio | 条件 | 实际所属未反映负担估值L |
| equity | Ratio | 条件 | 真实E |
| units | Ratio | 条件 | 真实U |
| unit_nav | Ratio | 条件 | 真实v |
| high_nav | Ratio | 条件 | 真实H_nav |
| drawdown | Ratio | 条件 | 真实DD |
| max_drawdown | Ratio | 条件 | 实际最大DD及依据 |
| flow_ref | Ref | 条件 | 原合法流/首锚/终态关系 |
| predecessor_ref | Ref | 条件 | 真实原先后，非recordId排序 |
| basis_evidence | Evidence | 必 | 原资产/价格/负担/分量/覆盖及未解 |
| projection_revision | Rev | 必 | 实际原观察或替代投影版本 |
| original_basis_ref | Ref | 条件 | 原当时判断/原值或可靠引用 |
| correction_ref | Ref | 条件 | 实际更正根及完整闭包 |
| zero_anchor_ref | Ref | 条件 | 合法零规模原锚 |

**键、关联及索引：** PK(observation_id)，原逻辑身份(scope,observation_key)唯一归一；以原observation_id固定原观察身份，替代投影通过实际原引用及版本区分。如需独立物理历史行，采用(scope,observation_key,projection_revision)与原观察身份关联，不能让替代记录成为第二观察或改变原recordId；等价原行+原可靠效果亦可。索引(scope,business_at DESC,observation_id)、前序/flow引用。未知时点单列，不填now。

**生命周期、可靠效果及安全保留：** 合法观察/完整后继同状态、实际风险、影响及回执保存；等价无变化可复用必要值和原边界，未保存轮不补历史。更正保当时判断与替代区分，活动期不删仍需前序/流锚/峰值；结束不重算摘要。

**主定义与验收定位：** [PF-17](portfolio/RISK.md#pf-17)、[PF-18](portfolio/RISK.md#pf-18)、[PF-19](portfolio/RISK.md#pf-19)、[PF-25](portfolio/ECONOMICS.md#pf-25)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-48](portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-risk-state"></a>

### portfolio_risk_state — 总NAV回撤配置及独立锁存

仅原NAV回撤风险，不复活四项已取消风控。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| purpose | Enum | 必 | 准确用途 |
| business_run_id | ID | 必 | 原scope |
| drawdown_limit | Ratio | REAL初始必 | 本人阈值0<值≤1；模拟依P04 |
| config_revision | Rev | 条件 | 实际配置版本 |
| config_ref | Ref | 条件 | 原本人CREATE/合法配置依据 |
| latch_state | Evidence | 必 | 真实独立锁存/知识 |
| latch_generation | Rev | 条件 | 实际原原因代次 |
| latch_revision | Rev | 必 | 实际锁存修订 |
| trigger_ref | Ref | 条件 | 原触发观察/阈值/时点 |
| recovery_operation_ref | Ref | 条件 | 原本人恢复回执及原因 |
| current_basis_ref | Ref | 条件 | 真实NAV/风险适用性依据 |
| impact_ref | Ref | 条件 | 实际待核范围 |

**键、关联及索引：** PK(scope)，初始阈值无默认/禁用，实际DD不限≤1；不扩大运行中修改权限。原恢复准确scope/operation/当次原因；历史原回执独立。

**生命周期、可靠效果及安全保留：** 真实触发同经济/NAV及保护可靠保存；仅原本人合法恢复解除，不因NAV恢复自动清锁；不清S主控制/A混用/T灾后。

**主定义与验收定位：** [PF-17](portfolio/RISK.md#pf-17)、[PF-18](portfolio/RISK.md#pf-18)、[PF-19](portfolio/RISK.md#pf-19)、[PF-33](portfolio/DECISION-INPUT.md#pf-33)、[PF-37](portfolio/DECISION-INPUT.md#pf-37)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-46](portfolio/QUERY.md#pf-46)、[PF-49](portfolio/QUERY.md#pf-49)、[PF-51](portfolio/QUERY.md#pf-51)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-operation"></a>

### portfolio_operation — P原操作及真实参与分量回执

P自有原命令及真实跨owner参与，不另建全局操作平台。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| operation_record_id | ID | 必 | 本P原结果定位 |
| operation_domain | TEXT | 必 | 真实原操作域 |
| operation_id | TEXT | 必 | 原不可复用operationId/实际合法原处理身份 |
| participant_key | TEXT | 必 | 准确P实际参与效果键 |
| purpose | Enum | 条件 | 实际运行用途 |
| business_run_id | ID | 条件 | 原scope |
| account_id | ID | 条件 | 真实账户；公共不造run |
| operation_kind | Enum | 必 | 原PF-49四类或已确定原参与用途 |
| original_target | Evidence | 必 | 真实目标、完整规范内容/原授权 |
| dependency_refs | Evidence | 必 | 实际影响及原依赖 |
| result_knowledge | Enum | 必 | 原可靠结果知识 |
| effect_ref | Ref | 条件 | 真实资金/设置/锁/风险/生命周期/清理效果 |
| receipt_content | Evidence | 条件 | 实际前后/必要依据及原未解 |
| outer_operation_ref | Ref | 条件 | 真实T/S/A外层操作关联 |
| effect_at | TimeUs | 条件 | 可靠实际效果边界 |
| revision | Rev | 必 | 实际原结果知识修订 |

**键、关联及索引：** PK(operation_record_id)，UQ(operation_domain,operation_id,participant_key)；自有命令participant_key固定，kind/目标是核对条件；外层仅实际原稳定分量，不独立成功。索引(scope,operation_id)、真实outer_operation键。

**生命周期、可靠效果及安全保留：** PF-49只FUNDING/BUY_SETTINGS/MANUAL_LOCK/RISK_RECOVERY；CREATE/START/END/遗留/清理归T，ST-22归S，E03原解释归A。P实际参与同外层事务；同键可靠历史优先，未知核原键/封闭/新RC，不换键。

**主定义与验收定位：** [PF-02](portfolio/ECONOMICS.md#pf-02)、[PF-03](portfolio/ECONOMICS.md#pf-03)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-11](portfolio/POSITION.md#pf-11)、[PF-16](portfolio/POSITION.md#pf-16)、[PF-19](portfolio/RISK.md#pf-19)、[PF-38](portfolio/CAPITAL.md#pf-38)、[PF-39](portfolio/LIFECYCLE.md#pf-39)、[PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-41](portfolio/LIFECYCLE.md#pf-41)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-49](portfolio/QUERY.md#pf-49)、[PF-50](portfolio/ECONOMICS.md#pf-50)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-end-snapshot"></a>

### portfolio_end_snapshot — 不可变交还前E04摘要

真实一次冻结；不复制逐份额全量，不作当前公共账。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| snapshot_id | ID | 必；不可复用 | 原摘要身份 |
| business_run_id | ID | 必 | 原REAL scope |
| account_id | ID | 必 | 原真实账户 |
| symbol | TEXT | 必 | 原symbol |
| create_at | TimeUs | 必 | 实际创建 |
| first_started_at | TimeUs | 条件 | 首次START，未START不适用 |
| end_entered_at | TimeUs | 必 | 真实进入ENDING |
| ended_at | TimeUs | 必 | 实际唯一最终截止 |
| duration_us | Integer | 条件 | 已START时真实经过微秒，非UTC时点 |
| final_operation_ref | Ref | 必 | 原最终可靠操作 |
| initial_principal | Decimal | 条件 | 原初始化本金 |
| funding_totals | Parts | 必 | 真实合法资金增减分类及覆盖 |
| owned_asset_summary | Parts | 必 | 交还前M/Q/其它实际所属及负担，必要大集合用可靠引用 |
| cash_principal | Decimal | 条件 | 交还前现金本金 |
| retained_profit_cash | Decimal | 条件 | 实际现金盈利 |
| pending_classification | Decimal | 条件 | 实际待分类 |
| realized_net_profit | Ratio | 条件 | 完整实际已实现净收益 |
| remaining_buy_count | Integer | 条件 | 有余量logicalBuy去重笔数，可0 |
| remaining_quantity | Decimal | 条件 | 真实总Q含尾量 |
| remaining_cash_cost | Ratio | 条件 | 真实剩余现金成本 |
| remaining_economic_cost | Ratio | 条件 | 完整剩余经济成本 |
| valuation_price_ref | Ref | 条件 | 截止适用真实价格及可知/质量依据 |
| market_value | Ratio | 条件 | 真实Q×p |
| unrealized_profit | Ratio | 条件 | 市值−剩余economicCost，不扣未来费 |
| outstanding_summary | Parts | 必 | 实际未清买/卖单、可能H无号请求、占用、费及未证范围 |
| equity | Ratio | 条件 | 交还前E |
| units | Ratio | 条件 | 交还前U |
| unit_nav | Ratio | 条件 | 实际v，零规模锚独立 |
| high_nav | Ratio | 条件 | 实际H_nav |
| nav_return | Ratio | 条件 | 可信v−1；未START绩效N/A |
| max_drawdown | Ratio | 条件 | 真实最大DD及依据 |
| bnb_fee_quantity | Decimal | 条件 | 该周期已证BNB原币实耗 |
| bnb_fee_historical_value | Ratio | 条件 | 实际历史费USDT值及独立覆盖 |
| account_reference_ref | Ref | 必 | 原INITIAL/FINAL账户观察参考及覆盖 |
| completeness | Evidence | 必 | 各字段值/小计/UNKNOWN/N/A及原应用/未解证据 |

**键、关联及索引：** PK(snapshot_id)，UQ(business_run_id)、UQ原最终operation规范键；原real_cycle关系。时长及计数精确非负整数，实际时序可证才计算；冻结内容不可UPDATE。

**生命周期、可靠效果及安全保留：** 仅END_FINALIZE同原子集合保存真实截止交还前值；未START不造绩效，晚事实不改。独立本人SUMMARY_DELETE，不自动30日删或级联公共责任；必要安全依据同事务最小承接。

**主定义与验收定位：** [PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-46](portfolio/QUERY.md#pf-46)、[PF-48](portfolio/QUERY.md#pf-48)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="table-portfolio-cycle-asset-reference"></a>

### portfolio_cycle_asset_reference — 期初/期末账户真实观察参考

R01/E04多资产观察摘要，不是P运行经济或A全响应镜像。

| 字段 | 建议类型 | 必填 / 条件 / 约束 | 业务含义 |
| --- | --- | --- | --- |
| business_run_id | ID | 必 | 原REAL周期 |
| reference_phase | Enum | 必 | INITIAL/FINAL |
| asset | TEXT | 必 | 实际原资产 |
| snapshot_id | ID | FINAL必；INITIAL不适用 | 原结束摘要 |
| observed_total | Decimal | 条件 | 同边界真实总量 |
| observed_free | Decimal | 条件 | 真实可用 |
| observed_locked | Decimal | 条件 | 真实冻结 |
| observation_ref | Ref | 条件 | A原观察/准确修订 |
| observed_boundary | Evidence | 必 | 各真实时点/范围/可知性 |
| coverage | Evidence | 必 | 实际已证/未知及原摘要范围 |

**键、关联及索引：** PK(business_run_id,reference_phase,asset)，FINAL真实snapshot_id关系；INITIAL原CREATE参考。索引(snapshot_id,asset)、(business_run_id,reference_phase,asset)，原整体覆盖独立于成员，不以空表判全账户空。

**生命周期、可靠效果及安全保留：** CREATE保存INITIAL，END保存FINAL，实际可信或缺证，不事后回填。摘要删除仅删无其它用途专属参考，独立明细清理不破坏未删摘要所需依据。

**主定义与验收定位：** [PF-40](portfolio/LIFECYCLE.md#pf-40)、[PF-42](portfolio/LIFECYCLE.md#pf-42)、[PF-45](portfolio/LIFECYCLE.md#pf-45)、[PF-46](portfolio/QUERY.md#pf-46)；原功能实际验收完整保留，纯计算/只读仅依赖已有依据，见[逐功能覆盖](#portfolio-data-coverage)。

<a id="portfolio-relationships"></a>

## 8. Portfolio 局部ER、精确分量及跨owner接缝

```mermaid
erDiagram
    real_active_key o|--o{ real_cycle : protects
    real_cycle o|--o| portfolio_capital : original_scope
    real_cycle ||--o| portfolio_end_snapshot : freezes
    real_cycle ||--o{ portfolio_cycle_asset_reference : references
    portfolio_public_capital o|--o{ portfolio_asset_ownership : real_account
    portfolio_capital o|--o{ portfolio_asset_ownership : run
    portfolio_capital o|--o{ portfolio_logical_buy : original_scope
    portfolio_logical_buy ||--o{ portfolio_share : original_buy
    portfolio_application ||--o{ portfolio_application_component : components
    portfolio_application o|--o{ portfolio_economic_receipt : receipt
    portfolio_economic_receipt ||--o{ portfolio_application_effect : effects
    portfolio_application o|--o{ portfolio_pending_impact : responsibility
    portfolio_application ||--o{ portfolio_share_allocation : allocation
    portfolio_share o|--o{ portfolio_share_allocation : original_share
    portfolio_reservation ||--o{ portfolio_reservation_component : resources
    portfolio_application ||--o{ portfolio_funding_source : source
    portfolio_funding_source ||--o{ portfolio_funding_allocation : claim_release
    portfolio_application ||--o| portfolio_funding_flow : managed_flow
    portfolio_capital o|--o| portfolio_nav_state : actual_nav
    portfolio_nav_state o|--o{ portfolio_nav_observation : necessary_basis
    portfolio_capital o|--o| portfolio_risk_state : independent_latch
```

ER表示实际逻辑关联，不是物理FK/级联指令；稳定活动键可有多个历史周期但当前owner至多一个。无可靠CREATE不造正常周期；真实未知保原责任。旧capital/share可安全删除而原经济根、公共责任、来源、防重仍保。模拟无真实公共资源。根未证时receipt/impact按实际原责任，allocation缺份额时保缺证。原来源释放或交接沿真实原根/原操作关系，不生成第二外部流。各引用必须按实际完整成员、原版本及原作用域核验；不授权跨owner读写私表。

### 8.1 原真实身份及公开接缝

| 原接缝 | P实际落点及责任 |
| --- | --- |
| A [account_identity](#table-account-identity) | real_active_key/real_cycle/public_capital及REAL归属；原accountRef指实际exchange/environment/UID命名空间及有证稳定身份，不用Key、昵称、当前run。 |
| A [account_external_flow](#table-account-external-flow)、[account_flow_alias](#table-account-flow-alias) | EXTERNAL_FLOW唯一原账户域/sourceFlowRef；别名归一权威在A，未证原流不凭金额/时间建root。 |
| A [account_observation](#table-account-observation)、[account_delivery](#table-account-delivery) | ObservationRef+sourceRevision+固定目标及实际子范围；P原接收/应用/消费/未解独立。原目标实际接收及必要责任可靠承接才独立ACK，不以旧ACK清后继。 |
| A [account_reconciliation_result](#table-account-reconciliation-result)、[account_restriction](#table-account-restriction)、[account_mixing_release](#table-account-mixing-release) | 原核清、差异、实际原因及代次引用；P提供实际公共截面及原经济/占用/来源/消费证据。ST-22真实A/P/S原事务，逐scope原混用效果独立于P风险、S主控制。 |
| [TR-01](trading/FACTS.md#tr-01)、[TR-03](trading/FACTS.md#tr-03)、[TR-04](trading/FACTS.md#tr-04) | 原RealFillRoot、orderId核对及T事实修订；P原根/分量/影响/回执；T待交及P经济应用分开，P不复制T订单/Fill账。 |
| [TR-05](trading/EXECUTION.md#tr-05)、[TR-12](trading/EXECUTION.md#tr-12) | 原AcceptanceKey→唯一intent/request→同一reservation/分量→适用logicalBuy；Claim、Permit、取消及真实出口归T，P不重领，只核实际原资源/责任及原消费关闭。 |
| [TR-18](trading/LIFECYCLE.md#tr-18)、[TR-19](trading/LIFECYCLE.md#tr-19)、[TR-20](trading/LIFECYCLE.md#tr-20)、[TR-22](trading/LIFECYCLE.md#tr-22)、[TR-23](trading/LEGACY.md#tr-23) | 原T编排，P稳定活动键/生命周期/资本/来源/首锚/冻结/交接，同真实S初始/终止及T原结果/必要待办事务；无半周期。 |
| [TR-25](trading/LEGACY.md#tr-25)、[TR-26](trading/LIFECYCLE.md#tr-26)、[TR-27](trading/LIFECYCLE.md#tr-27) | 原本人ADJUST/COMPLETE及DETAIL_CLEANUP/SUMMARY_DELETE，P实际固定R、来源/消费、真实安全范围及原P分量回执；T原待办/外层结果独立，不凭查无或R=0判断原结果。 |
| [TR-35](trading/EXECUTION.md#tr-35)、[PF-50](portfolio/ECONOMICS.md#pf-50) | 实际订单/Fill/fee及疑似QSP归T；真正有证无Fill流归P，A原解释后继/待交/影响先成，P不预先应用/授权，不反查T。 |
| [TR-36](trading/EXECUTION.md#tr-36)、[P早序](portfolio/LIFECYCLE.md#disaster-cycle-check) | P实际必要周期成员（待START/ENDING/原创建或结束未知及确证空），稳定键/资本/末端真实保护；P提供实际证据不写第二灾后解除，保T唯一出口。 |
| [J04](strategy/H-TRACKING.md#j04-a01)、[PF-32](portfolio/ECONOMICS.md#pf-32)、[PF-33～37](portfolio/DECISION-INPUT.md#pf-33) | P真实经济定义、前后实变及更正闭包，S唯一绑定/H/epoch/固定S/止损权威。无历史H转换/a,b/第二S状态。原整单M0/p0/q0来自T真实固定授权，P原单R_done/Cr来自真实分配及精确经济，qr由T实际事实证明。 |

P只使用已确定公开入口及真实中立类型；无P→T/S反向调用。P可按原合法用途读取/锁核A公开事实。MIG-3逐项核T表候选、原唯一键/原关系及A/T/P/S联合原子集合，当前不定T物理字段。

### 8.2 经济分量、原依据与精确计算定位

| 原语义 | 实际数据要求 |
| --- | --- |
| PF-01～04 | 五类真实互斥根；source/fact/target/consumed精确组合，实际已接收/已应用/未解分别。加法delta=新可信目标−原可靠已应用值；首次须证无既有效果；未知不撤0；非加法按实际前序/目标。 |
| PF-20/21 | gross、逐费原币、实际历史价值独立；基础资产买费减少净到账，现金成本/完整成本分别。公共BNB只原币一次实际应用，不虚扣USDT、不入运行NAV。模型外及超承诺真实事实照存并限制。 |
| PF-22/23 | 真实原分配子身份/ordinal、原币单位及权重守恒；原实际消耗d和可信前序精确结转双成本，保真实尾量。多份额仅有证固定原分配；不按当前比例猜。 |
| PF-24/25 | 现金本金回收、现金盈利、完整净收益、待分类独立。未证净款不授权；真实后继依最早受影响basis及全部必要实际退出闭包，独立后续新仓不混成本；原已发生承诺及缺口保护。 |
| PF-26～31 | 完整Q/B/W/C、实际尾量、全部可信可达费情景及有限上界、精确价格/filters/固定S等真实依据；quoteExit/solvePrice纯计算，实际原固定授权由真正owner保存，不存每次报价或任意估计fee。 |
| PF-32 | R_done仅原单真实已实现完整收益；Cr含原保护范围真实未结转完整成本/尾量；qr为真实未成交名义量，不从Q推。原固定M0/p0/q0、收费情景可比上界，实际更正及独立数量保护；不重选价格/量、重复计已发生费用或自动取消。 |
| PF-15/19 | 首成最早真实业务时间及覆盖，VWAP/W=Σ(p×g)/Σg（毛量），费用/普通卖出不改；实际原未成固定报价及可能到账责任由真实原关系。统计业务日Asia/Shanghai，原firstFill/真实Fill quote/净收益按根及实际业务日修正，不按ACK归日，不恢复四项已取消风控。 |
| PF-17/18 | E=M+Q×p−L（L为运行所属未反映真实负担，非外部locked）；F为原合法调资，U_after=U_before+F/v_before；首次E0>0则U=E0,v=H_nav=1。合法零规模保原正锚，非正及DD≥100%如实，未知不填0、不用后来价格重建；更正保真实时序和原当时知识。 |
| PF-42 | 原真实截止的交还前E04不可变摘要；晚事实不改原绩效，未START不造收益/时长；实际期初末A观察参考与P归属分开。 |

ExactRatio及decimal-r01沿原精确约定（34位HALF_EVEN仅规定边界一次投影），显示值不回流。原费用/成本/P/NAV公式以实际功能主定义为准，本稿不另写第二算法。

### 8.3 资金来源与占用条件

依据[PF-06](portfolio/CAPITAL.md#pf-06)、[PF-09](portfolio/CAPITAL.md#pf-09)、[PF-10](portfolio/CAPITAL.md#pf-10)、[PF-43](portfolio/LIFECYCLE.md#pf-43)、[PF-44](portfolio/LIFECYCLE.md#pf-44)：新合格外部/可信未分配初始USDT、可靠释放本金可核活动追加及新初始化；已结束留存盈利、退出管理旧持仓出售/旧卖净回款仅新初始化，待START仍属活动。活动盈利（包括转出未分配）禁止绕道，旧买释放按原类别，未知/未清/非USDT估值不可授权。按实际有证同类来源归并、稳定原关系认领，不以任意FIFO/按比例猜混合来源。已认领或真实消耗、释放、实际仍存在的剩余量各自可核。

同一asset/实际逻辑边界的占用并集O=L+R−I+D（L实际locked、R原本地责任含适用固定R、I真实同责重合、D独立未反映负担），0≤I≤min(L,R)只是数学必要条件不是证据。已反映资产消费不再次扣；运行及公共为同一责任的两个不同资格投影，不相加扣两次。原本笔复核只用有证同原映射及真实未清需求，不能无条件加回原B或已消费。真实超额负担保实际有符号缺口；可用上界max(0,total−O)不等来源可授权量。缺完整成员或重合/来源映射证据保未知。正常模型不建逐单BNB硬预占。

已交接原固定R与实际消费独立；普通晚事实仅改实际经济/真实余责及必要D/影响，原本人ADJUST只在仍有必要责任且真实目标有证时调整，整体清零须COMPLETE的真实完整终结条件，不能借ADJUST绕过。无正固定R但有真实D/UNKNOWN不造正值。COMPLETE不返已耗金额、不新授权本金，释放实际资格按原来源规则另核。

<a id="portfolio-transactions"></a>

## 9. Portfolio 实际原子集合、资源与留存

继承[共同全序](../02-SYSTEM.md#coordination)和[原事务骨架](../03-DATABASE.md#transactions)。门外固定真实同库短只读RR必要值/引用、原本人确认及完整真实成员，关闭RR后计算；最终REAL共同短门→原operation排他→实际P稳定资格/scope与S control（同键P先S，跨键原稳定序）→A→T→P公共及运行资本（同层稳定身份排序）→实际末端logicalBuy/share/application/flow及S源/应用原全序。P资本位置不可提前取后序flow或反取A/T/S前序。模拟原scope等价顺序，不取REAL门。真实无行保护须原稳定键、真实门及DB约束，锁空不证空；集合/范围变化退出重取。门内不联网、文件I/O、分页、用户确认或大算，表排列不是新锁序。

| 原功能/边界 | 真实锁核及同一可靠写集合 |
| --- | --- |
| PF-05/07 公共首次基线 | 原稳定账户、真实首次/实际A及必要T证据、公共资本及原基线键；public_capital、ownership、必要来源、application/component及原回执/影响同事务，换Key/CREATE/灾后不重建。 |
| PF-02 T-MERGE | T原事实/待交前序、P原根或实际责任、相关影响；P pending/真实登记回执及头同T归并事务，失败整体不成；未定位影响转根无空窗。 |
| PF-03 T-ECON | 真实完整目标、前序/分配/消费/来源/影响；同一可靠application/component、receipt/effect及适用ownership/capital、share、reservation、liability、分类/统计/NAV/risk、准确pending/头。独立已证分量可先行，未齐同一闭包不能半改后放行。 |
| PF-04 直接无Fill | A原观察/固定目标及真实流身份先核，再P资本/源/根/影响；同原P接收/应用及回执/未解，释放后独立A ACK。未证根只真实接收和影响。 |
| PF-50 E03 | 同RR A原差异候选、观察/影响及P实际完整必要经济/来源；新RC A→P及末端核；A原解释后继、固定目标、影响及原回执可靠先成，P此次只核保护，不预改余额/授权，后续PF-04。 |
| PF-09 资金调整 | 原本人operation、合格实际来源/真实可用/分类及合法流前锚；operation、AUTHORIZATION_FLOW/component、funding_source/allocation、ownership/capital、funding_flow/NAV及影响/回执同提交。跨运行减/增为独立两次。 |
| PF-11 设置 | 原scope实际生命周期/设置/确认依赖，P资本及必要责任；实际未来B/target设置修订、原影响/operation同提交；NO_CHANGE不造修订，不改原B/责任。 |
| PF-38/TR-05 T-ACCEPT | T原AcceptanceKey/固定request，A/T前序→P两层真实资源及容量→末端；T唯一intent/request、P唯一reservation/component、适用logicalBuy/原B/容量与原分量回执同外层。Candidate/preview无预占。 |
| PF-10/13 消费及可靠关闭 | 真实未清/可能H、取消/终态及实际Fill/fee/旧路径；原T-ECON或原可靠关闭中更新同原消费/余责/解除及logicalBuy容量、影响/回执；有证迟到恢复原责任，公共固定R独立。 |
| PF-14/22 分配及后继 | 原FillRoot、真实子身份/ordinal、管理前序及实际完整分配；原T-ECON同事务原allocation、logicalBuy/share、数量/双成本及原应用/影响/回执；S初始绑定/阶段衔接未证不发新动作。 |
| PF-16 人工锁 | 原logicalBuy、实际全部影响及相关S/T真实保护；同一P操作可靠更新原锁/修订/影响及回执，后到继承，不复制锁或改H。 |
| PF-17/18 观察/更正 | 实际资产/负担/价格/真实观察/流及完整有序闭包；原合法观察或T-ECON/资金流事务保存实际必要nav_observation、nav_state/flow锚、risk及影响/回执；缺证不造峰值/负U/重设1。 |
| PF-19 锁存/恢复 | 真实阈值及触发证据随实际经济/NAV及头；本人恢复核当次原因代次/真实当前依据，risk_state与原operation同事务，不清S/A/T独立保护。 |
| PF-39/40 CREATE | 原稳定活动键（含空闲/未知保护）、P/S早序、A/T、公共/拟运行资本及末端；S真实初始结果与active_key/real_cycle、capital/ownership、一次认领、INITIAL_BASELINE/NAV首锚/风险配置/期初参考、P分量及T原结果同一外层。无半周期。 |
| PF-40 START | 原待START及真实必要当前性；S实际首次启动与P周期、唯一firstStartedAt/原计划引用/回执同外层，不再认领、不重设NAV或清风险。 |
| PF-41 END_ENTRY/核对 | 原资格、本人操作/S封闭、必要A/T/P保护；原S栅栏、T禁止及P ENDING/保护修订与回执同外层，仍占资格；有限核对沿原合法work，不提前交还/冻结。 |
| PF-42/43 END_FINALIZE | 实际完整经济成员/真实截止/本人最终确认、S最终终止、T真实责任；同外层一次snapshot及期末参考、原真实资产/来源交接、同一reservation固定R/独立D、原已应用/未解/实际交接、T必要legacy、P ENDED/活动键释放及P/T原回执。不得先freeze/释放后补。 |
| PF-44 遗留ADJUST/COMPLETE | 原T当次待办、A/T前序及P固定R/真实消费/来源/影响完整集合；同外层P实际固定控制/资格投影/回执，T对应待办调整或安全删除与原结果；不重新应用Fill、不返已耗。 |
| PF-45 DETAIL_CLEANUP | 原可靠ENDED、曾冻结/交接、旧路径封闭、真实DeleteSet/ProtectedSet及原各owner锁核；仅删已证安全旧专属、承接必要原值、原清理回执同外层，不动当前公共原责任。 |
| PF-45 SUMMARY_DELETE | 独立本人原操作及真实原摘要/曾生成证明，必要安全依据承接；同外层独立删摘要及纯展示附属、real_cycle可用性及原回执；不附带明细清理或级联。 |
| 原公共截面/ST-22混用解除 | 实际同RR必要账户成员/经济/来源/占用/应用及A/T证据，新RC早序及A→P真实锁核。ST-22同A逐scope解除及S本人结果，P只实际参与，不另写解除或清P风险。 |
| TR-36灾后 | P原稳定键/必要scope及S早序→A/T→P资本/末端，实际完整成员、旧路径/来源/应用及安全保留；P仅真实证据不写第二解除/生命周期/经济，T唯一真实守卫及决定。 |
| PF-33～37、46～49、50 GET、51 SSE | 实际同RR必要范围/原scope/权限/版本；prepare/quote/solve只读或纯计算，verifyCurrent原真实保护核依赖。GET/HEAD/SSE/预览业务写0，不造work、观察、应用、预占、恢复、清理或交易。 |

COMMIT未知沿原键及真实同一资源排他，真实旧事务/执行者/迟到路径封闭，再用新RC完整结果读取；取锁等待与读取不得依旧语句快照。查无/空行/旧ACK/同余额不证明未成；可靠提交与实际门内保护发布独立，不能可靠发布时停依赖新动作。保J10-5 B01方案A，不建第二防回退账本，不声称静默旧库回退可被任意检测。

### 9.1 有界查询及安全留存

PF-33/34/37真实完整必要集合与同RR/新RC锁核，不以展示页或最大revision作全集。PF-46按稳定账户/symbol、实际ACTIVE/HISTORY及原scope；PF-47按实际logicalBuy/share关系。PF-48按kind、scope、实际businessAt DESC/recordId ASC，时间半开[from,to)，未知时点单列覆盖；ECONOMIC_APPLICATION按原真实分配筛选logicalBuy/share取交集，同根多share仅实际对应分量；原稳定recordId，不把每次修订当新交易；组件按ComponentKey及必要子身份升序。原资金流/应用/NAV展示为独立视图，不相加。PF-49仅原四类操作，准确原结果；PF-50 DIFFERENCE/SOURCE/ROOT沿真实A/T交付与P自有引用，不猜整页对应全部根。普通页面默认/上限100及原接口实际边界保持，动态keyset单页真实、跨页不保证固定快照；有界批量读防N+1，隐藏详情按需。readLegacyProtectionViews最多100准确T主体同RR批读P分量，不逐笔全账户核清。

普通5s刷新每资源一GET在途，SSE共享预算/退避，单连接≤128条且≤256KiB与全局资源保持，不持久SSE；通知缺口/不可证接续后有界权威重读。NAV观察沿原固定计划及经济/资金变化、必要发单前检查，不建独立高频线程、GET触发观察或强制每轮保存。实际统计从原firstFill及精确经济分量按真实业务日派生或有证同事务聚合，不存永久统计流水账。

PF-45及E05-N04：仍需当前公共/活动责任、原来源、迟到事实、已应用/消费、原回执及不可复用/旧路径证明的记录不删。可在原可靠清理事务承接必要最小真实值/引用，不以hash/最大号/冻结摘要/余额代原安全依据。合法已删、不可读、未曾有证分别；不重建旧成绩，不套REAL清理给模拟整体历史。真实保留资源无法证安全等价时不借C类改变原正确性/留存，另请Human确认。

<a id="portfolio-data-coverage"></a>

## 10. 51项实际功能表级导航

只定位原业务数据，原770项功能验收及全部V/X、NOTE保持；纯计算/只读列的表是原依据，不表示新增写入。接口保持[原目录](portfolio/README.md#java-api)。

| 功能 | 实际候选数据位置（原关联） | 原责任 |
| --- | --- | --- |
| [PF-01](portfolio/ECONOMICS.md#pf-01) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component) | 五类原根与条件字段 |
| [PF-02](portfolio/ECONOMICS.md#pf-02) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 准确待应用影响及原责任转接 |
| [PF-03](portfolio/ECONOMICS.md#pf-03) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 新旧目标差额、消费与回执 |
| [PF-04](portfolio/ECONOMICS.md#pf-04) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact) | A直接无Fill及独立ACK |
| [PF-05](portfolio/CAPITAL.md#pf-05) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact) | 公共实际资产与基线/归属 |
| [PF-06](portfolio/CAPITAL.md#pf-06) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact) | 原来源资格及多次部分认领 |
| [PF-07](portfolio/CAPITAL.md#pf-07) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component) | 公共BNB原币/历史值独立 |
| [PF-08](portfolio/CAPITAL.md#pf-08) | [portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application_component](#table-portfolio-application-component) | 运行现金分类及真实可周转 |
| [PF-09](portfolio/CAPITAL.md#pf-09) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_operation](#table-portfolio-operation) | 合法调资与来源/归属/NAV |
| [PF-10](portfolio/CAPITAL.md#pf-10) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact) | 同一原预占及两层实际并集 |
| [PF-11](portfolio/POSITION.md#pf-11) | [portfolio_capital](#table-portfolio-capital)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_operation](#table-portfolio-operation) | 未来B与合法目标容量 |
| [PF-12](portfolio/POSITION.md#pf-12) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_logical_buy](#table-portfolio-logical-buy) | 原请求、冻结B及容量 |
| [PF-13](portfolio/POSITION.md#pf-13) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy) | 完整责任关闭及迟到恢复 |
| [PF-14](portfolio/POSITION.md#pf-14) | [portfolio_reservation](#table-portfolio-reservation)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 真实分配、管理前序及份额 |
| [PF-15](portfolio/POSITION.md#pf-15) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 首成、毛量VWAP/W及在途 |
| [PF-16](portfolio/POSITION.md#pf-16) | [portfolio_reservation](#table-portfolio-reservation)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_operation](#table-portfolio-operation) | 唯一logicalBuy人工锁 |
| [PF-17](portfolio/RISK.md#pf-17) | [portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state) | 独立E/U/v/H_nav及合法F |
| [PF-18](portfolio/RISK.md#pf-18) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state) | 实际前序、零规模/非正及更正 |
| [PF-19](portfolio/RISK.md#pf-19) | [portfolio_capital](#table-portfolio-capital)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation) | 独立风险与实际统计 |
| [PF-20](portfolio/ECONOMICS.md#pf-20) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 实际原币资产向量及费用 |
| [PF-21](portfolio/ECONOMICS.md#pf-21) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 净到账与精确双成本 |
| [PF-22](portfolio/ECONOMICS.md#pf-22) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 原分配及费用量化守恒 |
| [PF-23](portfolio/ECONOMICS.md#pf-23) | [portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 实际消耗及双成本结转 |
| [PF-24](portfolio/ECONOMICS.md#pf-24) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 本金回收/现金盈利/完整净收益 |
| [PF-25](portfolio/ECONOMICS.md#pf-25) | [portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation) | 原前序与完整后继闭包 |
| [PF-26](portfolio/ECONOMICS.md#pf-26) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 真实Q/C/B及尾量 |
| [PF-27](portfolio/ECONOMICS.md#pf-27) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share) | 收费情景及有限上界，纯准备 |
| [PF-28](portfolio/ECONOMICS.md#pf-28) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share) | 有效阈值与统一ExitQuote，纯计算 |
| [PF-29](portfolio/ECONOMICS.md#pf-29) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share) | 精确价格及最低性，纯计算 |
| [PF-30](portfolio/ECONOMICS.md#pf-30) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share) | FIXED/TRAILING保护及原复核 |
| [PF-31](portfolio/ECONOMICS.md#pf-31) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share) | R05固定S/filters/H01 |
| [PF-32](portfolio/ECONOMICS.md#pf-32) | [portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 原整单保护R_done/Cr及真实qr |
| [PF-33](portfolio/DECISION-INPUT.md#pf-33) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_risk_state](#table-portfolio-risk-state) | 正式轮完整实际经济依据 |
| [PF-34](portfolio/DECISION-INPUT.md#pf-34) | [portfolio_capital](#table-portfolio-capital)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | 选中份额应用依据 |
| [PF-35](portfolio/DECISION-INPUT.md#pf-35) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_share](#table-portfolio-share) | 给定价格纯计算 |
| [PF-36](portfolio/DECISION-INPUT.md#pf-36) | [portfolio_application_component](#table-portfolio-application-component)、[portfolio_share](#table-portfolio-share) | 最低保护价纯计算 |
| [PF-37](portfolio/DECISION-INPUT.md#pf-37) | [portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_risk_state](#table-portfolio-risk-state) | 实际依赖/完整成员及原本笔 |
| [PF-38](portfolio/CAPITAL.md#pf-38) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_operation](#table-portfolio-operation) | 原T-ACCEPT最小事务参与 |
| [PF-39](portfolio/LIFECYCLE.md#pf-39) | [real_active_key](#table-real-active-key)、[real_cycle](#table-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 唯一活动资格/原周期 |
| [PF-40](portfolio/LIFECYCLE.md#pf-40) | [real_active_key](#table-real-active-key)、[real_cycle](#table-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 初始经济、来源、首锚与首次START |
| [PF-41](portfolio/LIFECYCLE.md#pf-41) | [real_active_key](#table-real-active-key)、[real_cycle](#table-real-cycle)、[portfolio_capital](#table-portfolio-capital)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_operation](#table-portfolio-operation) | ENDING单向且保资格 |
| [PF-42](portfolio/LIFECYCLE.md#pf-42) | [real_cycle](#table-real-cycle)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_share](#table-portfolio-share)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 交还前不可变摘要 |
| [PF-43](portfolio/LIFECYCLE.md#pf-43) | [real_active_key](#table-real-active-key)、[real_cycle](#table-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_operation](#table-portfolio-operation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot) | 公共交接及同一原责任 |
| [PF-44](portfolio/LIFECYCLE.md#pf-44) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | 固定R独立本人ADJUST/COMPLETE |
| [PF-45](portfolio/LIFECYCLE.md#pf-45) | [real_active_key](#table-real-active-key)、[real_cycle](#table-real-cycle)、[portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 原明细/摘要独立安全清理 |
| [PF-46](portfolio/QUERY.md#pf-46) | [real_active_key](#table-real-active-key)、[real_cycle](#table-real-cycle)、[portfolio_capital](#table-portfolio-capital)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_end_snapshot](#table-portfolio-end-snapshot)、[portfolio_cycle_asset_reference](#table-portfolio-cycle-asset-reference) | 原周期及冻结摘要只读 |
| [PF-47](portfolio/QUERY.md#pf-47) | [portfolio_reservation](#table-portfolio-reservation)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation) | logicalBuy/share真实详情 |
| [PF-48](portfolio/QUERY.md#pf-48) | [portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_logical_buy](#table-portfolio-logical-buy)、[portfolio_share](#table-portfolio-share)、[portfolio_share_allocation](#table-portfolio-share-allocation)、[portfolio_funding_flow](#table-portfolio-funding-flow)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_nav_observation](#table-portfolio-nav-observation)、[portfolio_end_snapshot](#table-portfolio-end-snapshot) | 原经济、资金流、NAV历史 |
| [PF-49](portfolio/QUERY.md#pf-49) | [portfolio_capital](#table-portfolio-capital)、[portfolio_risk_state](#table-portfolio-risk-state)、[portfolio_operation](#table-portfolio-operation) | P原本人操作结果 |
| [PF-50](portfolio/ECONOMICS.md#pf-50) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_asset_ownership](#table-portfolio-asset-ownership)、[portfolio_funding_source](#table-portfolio-funding-source)、[portfolio_funding_allocation](#table-portfolio-funding-allocation)、[portfolio_reservation](#table-portfolio-reservation)、[portfolio_reservation_component](#table-portfolio-reservation-component)、[portfolio_liability](#table-portfolio-liability)、[portfolio_application](#table-portfolio-application)、[portfolio_application_component](#table-portfolio-application-component)、[portfolio_economic_receipt](#table-portfolio-economic-receipt)、[portfolio_application_effect](#table-portfolio-application-effect)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_operation](#table-portfolio-operation) | E03无Fill及P实际经济效果 |
| [PF-51](portfolio/QUERY.md#pf-51) | [portfolio_public_capital](#table-portfolio-public-capital)、[portfolio_capital](#table-portfolio-capital)、[portfolio_pending_impact](#table-portfolio-pending-impact)、[portfolio_nav_state](#table-portfolio-nav-state)、[portfolio_risk_state](#table-portfolio-risk-state) | 权威变化通知，不建持久SSE |

<a id="mig2-closure"></a>

## 11. 主动轻量化、自检及开放责任

本批C类组织不预设最终表数，无新增A/B实质选择。避免第二钱包/账本、独立币种门、每份额复制人工锁、额外容量/机会计数平台、每次quote/solve历史、历史H转换版本库、第二订单保护权威、全量经济事件溯源、额外结束总账、永久SSE/预览/恢复/审批/统计流水平台。真实投影与已应用分量同事务，历史只保实际安全/原查询所需值及真实原前序。任何改变原正确性、留存或安全取舍须独立Human确认。

| 已认可前置NOTE | 本批落点与后续责任 |
| --- | --- |
| MIG-2-PRE-N01 | 固定父基线，MIG-1共同/A原文及原业务文件保护，补记Human认可，仅两文件。 |
| MIG-2-PRE-N02 | application/component/receipt/effect/pending及原分配，五类根、条件字段、精确差额/消费及更正；MIG-3联核T真实键。 |
| MIG-2-PRE-N03 | 公共/运行资本、ownership、来源及认领、同一reservation/分量、liability，公共BNB独立。 |
| MIG-2-PRE-N04 | logicalBuy/share/allocation及真实原B/容量、管理前序、尾量/双成本及原整单保护。 |
| MIG-2-PRE-N05 | nav_state/observation、funding_flow、risk_state、E04摘要，真实顺序、零规模/非正及独立风险。 |
| MIG-2-PRE-N06 | real_active_key/real_cycle及同一原责任交接、固定R、独立清理及安全证据，E05-N04未证不删。 |
| MIG-2-PRE-N07 | 第8/9节A/T/P/S真实原引用、公开参与/完整成员及共同全序、未知恢复；MIG-3联合T及全局ER。 |
| MIG-2-PRE-N08 | 51功能导航及770原验收，真实查询/轻量化及后续MIG-4/5和独立审核。 |

| 新NOTE | 继续开放的真实责任 |
| --- | --- |
| MIG-2-N01 | 原经济根/精确分量、真实费/成本/分配/后继及NAV顺序、来源与原占用并集的实际精度、PG约束、来源及故障证据；候选字段/算例不是工程通过。 |
| MIG-2-N02 | 稳定活动资格空键与未知、真实同库事务/成员/保护发布、原回执及交接固定R、安全保留；MIG-3对齐T实际表键、A/T/P/S完整原子集合及MIG-1-N02，E05-N04与B01原责任开放。 |
| MIG-2-N03 | 候选字段/索引/ER非物理DDL；有界集合/实际SQL及资源、最小安全保留、原全验收语义/实际链接/正式合入及独立审核、P04模拟责任按相应授权与实际证据。 |

原109功能2194验收84HTTP含5SSE/12组71方法、P01/P02 HUMAN_PASS及539验收/69场景/52NOTE、R01～R10、MIG-PRE-N01～08、MIG-1-N01～03、J01～J10原全部前置和NOTE、J10-6-N01～03/J10-N01～02/P03-N01～02、UX/PERF/SEAM/OPT、B/N/V/X/SEC、E05/F05、J04方案B/固定S/H01/H02/PF-32方案A、J09 A-01～03/J09-4 A-01、J10-5 B01方案A、targetCapacity表示/历史兼容、J06-5-N02、ACCOUNT_UNVERIFIED / CONTRACT_OPEN、SECRET_STORAGE_UNVERIFIED、E05-N04及全部原技术待验保持。全部工程NOT_EXECUTED，P03尚非HUMAN_PASS。实际自检记录见[WORKFLOW](../06-WORKFLOW.md#checkpoint)。本批停止待Human认可，不启动MIG-3～5、正式迁移、Codex、P04/P05、代码或真实账户操作。
