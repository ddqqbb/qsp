# QSP V2｜P1 持久化与事务规格

> **文档 ID：V2-PERSISTENCE｜修订：r01｜状态：CONFIRMED（P1-03 Human验收通过）。**
> P1-03；依据已获Human验收的`docs/replan@b7501610d49196d283b8514e52cbd4f2e3b159ca`。本批落实Market／Strategy数据库设计，不创建迁移、不执行数据库测试。P2／P3领域表和跨模块事务尚未完成。
> **审核状态接续：**Human已接受准确提交`890a46f1864ede66ac8af64c0566e0740c16c039`上P1-03独立复审`PASS_WITH_NOTES`，批准记录Human PASS。本次P1-EXIT仅更新审核元数据，技术修订及正文保持；工程事项未实测，不代表整个P1已获Human EXIT PASS。

<a id="overview"></a>
## 1. 概览与责任

一个本地PostgreSQL承载模块私有事实。本文把[STRATEGY保存合同](../modules/STRATEGY.md#persistence)和[MARKET必要控制](../modules/MARKET.md#control)映射为关系、约束和事务；业务算法及正式轮语义仍由原文唯一维护。

| 保存什么 | 所有者／保证 | 不保存成业务权威 |
| --- | --- | --- |
| 已证实来源等待、暂停及解除依据 | Market；同来源串行合并，重启延续 | 普通GET、分页、预算窗口、缓存、WS消息历史 |
| 名称、业务版本、内容修订、操作及应用结果 | Strategy；唯一身份、不可变内容、业务变更与回执一致 | 浏览器未保存表单、前端成功提示 |
| 正式轮、实际依据、全部决策、必要状态和候选 | Strategy；A冻结、C整组原子提交、D完整核验 | 普通日志、SSE、仅有hash的“证据” |
| 订单／费用、经济效果、外部核对、数据集 | 后续所属模块 | 本文不建替代账本、订单表或数据集目录 |

导航：[数据库基线](#baseline) → [Market控制](#market) → [Strategy模型](#strategy) → [事务与锁](#transactions) → [生命周期](#lifecycle) → [验收与交接](#verification)。

```mermaid
flowchart LR
    A["A：冻结输入＋原轮身份"] --> B["B：纯计算，不写业务头"]
    B --> C["C：决策＋状态＋候选同事务"]
    C --> Q{"提交结果可证？"}
    Q -->|是| D["D：完整核验后公开查询"]
    Q -->|未知| R["锁原scope，查原轮"]
```

图不表示网络请求可加入数据库事务。未知时禁止依赖该结果的新动作；[RECOVERY](RECOVERY.md)定义核查结果和允许接续。

<a id="baseline"></a>
## 2. 数据库、类型与生成基线

### 2.1 私有存储及V2起点

- V2使用全新数据库及独立Flyway历史，从自己的首份迁移起步；不得对V1旧库执行baseline、复用旧V001～V023或自动导入活动状态。未来迁移旧数据须另定授权、映射及恢复证据。
- P1表置于`market`、`strategy` schema，由各自内部仓储持有；schema不是额外模块／独立服务。跨模块只用公开接口，不跨schema直接SQL或导入对方jOOQ表类型。`common/infra`只能提供连接、事务和类型转换技术，不持有这些业务事实。
- Flyway脚本是结构来源；先在全新真实PostgreSQL应用迁移，再从该结构生成jOOQ。已应用迁移不可改checksum，升级用下一版本；失败不自动clean／repair／删库。本文的表名是P1物理映射设计，本批没有SQL文件。
- Java 25、Spring Boot／Modulith、jOOQ／Flyway沿[SYSTEM](SYSTEM.md#principles)。精确依赖组合、PostgreSQL版本及Redis必要性未锁定；正式正确性不依赖Redis。

### 2.2 字段类型和精度

| 数据 | PostgreSQL／Java映射 | 约束 |
| --- | --- | --- |
| 本地生成身份 | `uuid`／UUID；API不透明字符串 | operationId在客户端提交前生成；领域身份由所属模块分配；外部来源ID用text，不强转UUID |
| versionNo、contentRevision、业务revision、roundSeq | `bigint`／long，API十进制字符串 | 已分配版本号≥1，修订单调；溢出明确拒绝不回绕；不同计数器不能互代 |
| 绝对时间／业务截止 | `bigint` epoch微秒／无损整数、Instant适配 | 单位见[共同合同](../contracts/MARKET-DECISION.md#time)；纳秒输入不可无声截成微秒，禁止double往返；业务日另按Asia/Shanghai计算 |
| OHLC、数量、金额、比率、H及计算结果 | 不声明固定scale的`numeric`／BigDecimal | 原始值无损；计算沿Strategy `decimal-r01`的34位有效数字／HALF_EVEN，数据库不另舍入。拒绝NaN／Infinity及业务不合法值；不统一套NUMERIC(38,18) |
| 内容／证据 | UTF-8规范化业务JSON的`jsonb`＋schemaRevision/hash；其中十进制、微秒仍是字符串 | 身份、状态、外键、修订、索引字段独立成列，不能全藏JSON；hash按应用层确定序列化计算，不依赖jsonb展示顺序 |
| 状态／类别 | `text`＋CHECK允许集合 | 知识状态UNRESOLVED不覆盖数据库COMMITTED；新增状态须迁移并兼容读取 |
| 名称／说明 | `text`；nameKey按字节确定性比较（C collation） | 名称码点长度1～80、说明≤2000；只按R1首尾去空白及ASCII A–Z折叠，不采用citext／ICU宽松等价或Unicode正规化 |

名称先校验原输入为单行，再去首尾空白、保留大小写／内部空格。首尾空白表`name-trim-r01`固定为U+0009～000D、0020、0085、00A0、1680、2000～200A、2028、2029、202F、205F、3000；其中换行控制U+000A～000D、0085、2028、2029出现在名称任意位置均先拒绝，不通过trim掩盖多行输入。后端按此表和ASCII折叠构造nameKey，写入检查其与名称一致，数据库UNIQUE作并发最后防线。前后端共享固定向量，不依赖各运行时默认trim或JS `length`（应按码点计数），不扩大大小写或正规化等价规则。

`recordedAt/terminalRecordedAt`是在事务中记录业务完成标记的时间，不能命名或解释为精确数据库提交瞬间；PostgreSQL事务开始时间也不等于提交时间。依赖提交成功的状态由实际提交证明给出。

<a id="market"></a>
## 3. Market最小控制模型

| 私有表 | 列与关系 | 约束／查询 |
| --- | --- | --- |
| `market.source_control` | sourceKey PK、revision、explicitPause、pauseReason、pauseEvidence、updatedAtUs | 同一真实限流作用域一个持久锁头；不随页面／requestId／进程换键。不存在限制时也可保留小型头，非GET登记 |
| `market.source_restriction` | sourceKey FK、restrictionKey、kind、ACTIVE/RELEASED、evidenceIdentity、evidenceBody、observedAtUs、notBeforeUs可空、releaseCondition、revision、lastReleaseRevision/releaseEvidence、adapterRevision | PK(sourceKey,restrictionKey)；保存当前限制及必要解除水位，非逐请求历史。确证无期限必须有原因／解除条件，不以NULL表示“没有限制” |

sourceKey由适配器按来源及实际限流范围定义；共享出口/IP的已知相关路径必须共用相应约束，不能靠改host别名绕开。restrictionKey由限制类别、适用范围及解除依据类别确定，同一责任的重复响应更新原项和必要证据，不按每次请求／响应摘要持续新建行。不同解除依据分行保留，重复同证据幂等合并；同项较晚期限取保守上界，无期限限制保留独立解除责任，不能被后来的有限期限覆盖。evidenceIdentity用于追溯实际依据，不充当普通请求持久ID。

控制事务按sourceKey串行：首建用唯一约束插入锁头，冲突后以**新语句**锁原头；合并限制／暂停／有依据解除与revision递增同事务。限制行revision直接取source_control持久单调revision，不在删除／重建时从1起算；解除只影响匹配的限制修订，旧解除不能清新限制。解除后保留该责任的RELEASED最小证据及水位，迟到重复证据只有被证明属于已解除范围才忽略；不能凭本机到达顺序推断来源先后，不可证的新限制仍保守生效。旧响应、成功响应、某一项到期不能清其他控制。若需多来源头，按sourceKey排序锁，禁止网络调用期间持锁。

收到确证限制先在进程中停止新增访问，再保存；回执未知先保留门禁，按同sourceKey排他锁核查已提交内容，原内存响应仍在则幂等补存。[RECOVERY Market矩阵](RECOVERY.md#market)规定数据库不可读、并发等待及断电缺证行为。普通GET不写此表；冷启动各适用窗口零额度及完整窗口等待只在内存，仍与持久控制共同限制出站。

不宣称来源响应接收与数据库提交原子：限制只到内存便断电时可能丢失，不能从旧正常行证明来源已解禁。禁止为掩盖此窗口恢复逐GET永久unsettled。

<a id="strategy"></a>
## 4. Strategy关系与唯一性

### 4.1 档案、业务版本与操作

所有业务写只经Strategy公开服务。下表是必要关系；历史与当前头分开，不增加独立版本管理平台。

| 私有表 | 必需列／关系 | 数据库约束与索引 |
| --- | --- | --- |
| `strategy.catalog` | strategyId PK、purpose、name/nameKey、description、managementState、revision、lastAllocatedVersionNo | nameKey全库UNIQUE，含ARCHIVED；purpose及管理状态CHECK；按purpose/managementState/strategyId分页 |
| `strategy.catalog_revision` | strategyId FK、revision、当时名称／说明／管理状态、operationId、recordedAtUs | PK(strategyId,revision)，不可变；旧name无唯一占位，不改旧名称证据 |
| `strategy.version` | versionId PK、strategyId FK、versionNo、DRAFT/FIXED/ABANDONED、revision、latestContentId、fixedContentId、sourceVersionId/sourceContentId | UNIQUE(strategyId,versionNo)；部分唯一索引strategyId WHERE state=DRAFT；source引用保留；FIXED必须有准确fixedContentId，ABANDONED不可再编辑 |
| `strategy.content` | contentId PK、versionId FK、contentRevision、schema/componentRevision、contentBody、contentHash、operationId、createdAtUs | UNIQUE(versionId,contentRevision)，不可变；版本头指向本版本内容，不能指另一策略内容 |
| `strategy.validation` | validationId PK、contentId FK、contentHash、schema/component/validator/programRevision、issues、passed、recordedAtUs | 按准确内容及全部检查依据索引；检查结果不可被后来结果覆盖，固定／应用核对应依据 |
| `strategy.operation` | operationId PK、kind、payloadHash/hashRevision、targetRefs、expectedRevisions、status、resultRefs/error、terminalRecordedAtUs、queryableUntilUs | 同键异内容冲突；可见行及领域结果同事务。按target和记录时间/operationId索引近期查询；未结结果不得到期删除 |
| `strategy.application` | applicationId PK、operationId UNIQUE FK、scopeId、versionId、previewId、impactHash/factRevisions、expectedScopeRevision、PENDING/APPLIED/REJECTED/CANCELLED、appliedRevision | PENDING不等于生效；边界切换与APPLIED回执同事务；按scopeId/status/applicationId查待应用；不以最后到达覆盖前一待处理申请 |

`version`一行就是一份业务版本：API的draftId在可编辑语境指该versionId，固定后继续使用同一版本身份和versionNo；FIXED是原行合法转态，**不新插同号“固定版本”**。contentId/contentRevision另标识同稿各次保存。复制建立新的version行／新号；跨策略新catalog首稿v1。lastAllocatedVersionNo在catalog锁下递增；号码分配、版本创建及operation回执共同提交，不以列表最大值或全库序列猜号。

档案创建／改名／归档／恢复均写catalog_revision；归档只读，改名先恢复。名称唯一冲突回滚整个新建或改名，不能保留半份首稿。活动源稿自动固定后同策略复制：原稿转FIXED、释放部分唯一索引名额、发下一号／插新稿和回执同事务，失败全回滚；固定内容与复制来源精确匹配。

Operation用于本模块命令及必要原操作核查，不是通用任务表。同步命令只在事务成功后返回SUCCEEDED／明确业务失败回执；待生效应用可有WAITING_APPLICATION，不能提前标APPLIED。正在处理但尚未提交只是一项响应知识，客户端不得据表中查无推断未执行。确定的无效果终结用CANCELLED_NO_EFFECT封住原键，详见[RECOVERY](RECOVERY.md#operations)。

### 4.2 运行、正式轮和证据

| 私有表 | 必需列／关系 | 数据库约束与索引 |
| --- | --- | --- |
| `strategy.state_scope` | scopeId PK、purpose、businessRunId、currentVersionId、applicationRevision、controlGeneration、scheduleRevision、stateRevision、nextRoundSeq、activeRoundId | UNIQUE(purpose,businessRunId)；稳定scopeId不是进程号；范围版本用途匹配；activeRoundId至多一项 |
| `strategy.evaluation_attempt` | scopeId FK、scheduleRevision、scheduledAtUs、payloadHash、expectedControlGeneration、roundId或CANCELLED_NO_ROUND、reason | PK(scopeId,scheduleRevision,scheduledAtUs)；关联round或取消二选一；迟到登记先核此行 |
| `strategy.evaluation_round` | roundId PK、scopeId FK、roundSeq、attempt键、versionId、输入／程序修订、evaluationAt/knownThroughUs、expectedSubjects、前序state/application/control revisions、PREPARED/COMMITTED/ABORTED、completionDigest、decisionCount | UNIQUE(scopeId,roundSeq)及attempt键唯一；按scopeId/roundSeq倒序索引；冻结字段不可变，状态只能按原协议转移 |
| `strategy.round_evidence` | evidenceId PK、scopeId/roundId、kind=INPUT/CALCULATION、schemaRevision、payload、hash、必要来源引用和实际值 | UNIQUE(roundId,kind)；INPUT在A插入、CALCULATION在C插入，不修改INPUT；FK保持同scope |
| `strategy.decision` | decisionId PK、scopeId/roundId、subjectKind/subjectId、CANDIDATE/HOLD/SKIP/ERROR、三态、reasonCodes、证据／状态变化引用 | UNIQUE(roundId,subjectKind,subjectId)且subject字段NOT NULL；BUY_SLOT为固定非空值，EXIT用实际shareId；按roundId/subject分页 |
| `strategy.state_head` | scopeId、stateKey、stateKind、revision、semanticRevision、lastAppliedRoundId、值／来源／basis/trackingEpoch | PK(scopeId,stateKey)；stateKind限定必要计数投影及追踪等已定义类型，不能挂入订单／资金；值的修订前提用CAS核对 |
| `strategy.state_change` | changeId PK、scopeId/stateKey、before/afterRevision、before/after值及依据、originKind、roundId/applicationId/operationId之一 | UNIQUE(scopeId,stateKey,afterRevision)；引用准确来源，轮C变化必须关联原round；应用或恢复控制变化不伪造正式轮 |
| `strategy.candidate` | candidateId PK、decisionId UNIQUE FK、scopeId/roundId、versionId、BUY/EXIT、target及事实／成本修订、有效性前提 | 同scope/round/decision复合关系；按scopeId/roundId查，BUY每轮最多一项、EXIT每份额最多一项；无已消费／订单／成交状态 |

公开API的`scope`路径值编码scopeId，后端查回purpose/businessRunId并验证调用用途，不让浏览器凭一个purpose字符串切换真实／模拟权限。版本与运行用途也核对；USER_HISTORY queryId不进入state_scope。只读不可变内容可以共享，可变state_head／round／candidate永远带scope。

外键采用必要复合唯一键/FK，例如`(scopeId,roundId)`、`(scopeId,roundId,decisionId)`；不能仅因UUID全局唯一就省略作用域匹配。latestContentId/fixedContentId与所属versionId同样复合核验。头与子表的循环引用可用可延迟FK在同事务结束时检查，仍须真实数据库验证。

全部subject集合等于expectedSubjects、candidate只对应合法决策、COMMITTED整组完整等是跨行不变量，**不是一条普通CHECK可证明**。C服务在持scope锁的同事务中验证集合／前提并写digest；D以一致数据库视图核完整性，不将独立候选行存在视为交付资格。结构约束与服务验证各负其责。

证据JSON必须保存实际使用的行情、质量、时间、来源、前态及中间计算结果，数值定义回链[共同合同](../contracts/MARKET-DECISION.md#input)。大证据允许按有界块拆到私有`strategy.evidence_chunk(evidenceId,chunkNo,payload,hash)`，PK及总块数/总体摘要核完整；全部必需块必须在所属A或C同事务提交，不异步补齐、不引用Market可回收块或外部临时文件。只保存必要依据，不强制保存每轮全历史。

<a id="transactions"></a>
## 5. 事务、锁序与结果证明

### 5.1 隔离与统一锁序

写事务默认READ COMMITTED，显式行锁＋唯一约束＋修订检查提供序列化边界；不笼统以SERIALIZABLE代替协议。禁止自动重跑提交结果未知的事务。短暂死锁／锁超时先分类：已知回滚才可按原身份及仍有效前提处理；未知进入RECOVERY。

1. 有operationId的管理／应用命令先取该完整身份映射的事务级advisory锁。哈希碰撞只额外串行，数据库唯一性仍用完整UUID；不使用连接池会话锁。后续生效／取消若推进原operation结果，也必须持原键锁；取消同时涉及取消键和原申请键时，在取scope前先映射实际advisory锁键、去重，再按锁键稳定排序一次性取得；不能按UUID排序后分别映射。跨策略复制只取本次operation锁，不嵌套他操作锁。
2. 纯管理／复制按strategyId排序锁档案，再锁版本／内容；**持这些锁的纯管理路径不得再取scope锁**。
3. 正式轮和原轮核查先锁scope，再取所属round／state；应用及需要写内部恢复operation的处理先operation锁、再scope、再目标档案／版本／application。预读申请的不可变operationId用于确定锁集合，持锁后重新验证原申请及状态。涉及scope必须走此入口，不从已持档案锁的管理回调转入。
4. 多个同类对象按稳定ID排序；Market锁域独立，不在Strategy写锁中取得Market控制锁或调用网络。A前经公开接口读取关联数据库事实时，共享同一个只读REPEATABLE READ快照／等价快照令牌，不能拼接各自独立READ COMMITTED结果；接口参加调用方只读事务不等于开放私有表。Market固定内容另带真实接收／可知边界。取得scope锁后若前序修订变化则丢弃旧采集并重新取输入，不在写锁中临时刷新一部分事实。

上述序保持原“管理先档案、正式轮／应用先scope”，补齐两者交汇处，不能反向scope→operation或catalog→scope。完整Trading／Portfolio／Account跨模块锁序留P2；本批事务不访问其私有表。

### 5.2 P1事务清单

| 事务 | 原子写集合／前置 | 提交后可宣称 |
| --- | --- | --- |
| T-M 控制合并 | source锁头、限制／暂停／解除证据、revision | 该已保存控制可跨重启延续；不证明外部无其他限制 |
| T-S 档案／草稿操作 | 原operation锁、相关档案／版本；名称／发号／内容／检查／来源／历史及回执 | 保存内容及问题可查；检查不通过的可识别草稿仍是保存成功 |
| T-P 应用登记 | 原operation→scope→档案／版本；准确预览／事实修订核查，必要自动固定＋PENDING application＋回执 | 待应用，不是当前已生效 |
| T-U 边界应用 | 无未核活动轮；原application.operationId锁→scope→版本／application；复核条件，currentVersion＋兼容state变化＋applicationRevision＋APPLIED及operation结果 | 整体切换成功，不启动交易，不改真实订单 |
| T-A 冻结 | scope锁；attempt、roundSeq/round、INPUT实际内容、expectedSubjects、activeRoundId | PREPARED，不能公开候选 |
| B 纯计算 | 只读A固定值，期间不持数据库写锁／不写业务头 | 仅内存计算结果 |
| T-C 正式提交 | 同scope锁复核原round及前态；CALCULATION、全部decisions、state变化/头、candidates、digest、COMMITTED、清活动轮共同提交 | 待D核验完整性；失败无任何半组状态效果 |
| T-R 原身份恢复 | 原operation或scope排他锁；新可见视图核结果，必要原键无效果终结／ABORTED及代次推进 | 原结果或已证明终结；不能以查无代替终结标记 |

应用登记等待已有活动轮核清，不绕过或部分切版；有未终结应用时保留原申请并返回冲突／原状态，不以新请求覆盖。预览事实变化返回IMPACT_CHANGED；取消只终结未生效申请，不能回滚已应用事实。

### 5.3 提交未知和D查询

恢复事务成功取得与原写事务相同的排他锁后，**再发一条新的READ COMMITTED SELECT**读取原结果。不得复用锁前查询结果／旧REPEATABLE READ快照；锁等待失败继续UNRESOLVED。正式轮原键查无须同事务写CANCELLED_NO_ROUND并推进controlGeneration；PREPARED的实时恢复按原协议ABORTED并封住迟到C。管理操作原键查无也须可靠无效果终结才可认为未执行，见[恢复协议](RECOVERY.md#operations)。

D需要同一一致视图读取round、全部subject、证据／状态变化和候选，可用只读REPEATABLE READ短事务（第一条读取前开始），同时从该视图核当前scope版本／代次和调度资格；它不能替代恢复锁。D返回后真正接收／发送仍可能发生竞态，Trading须依原合同重检，P2完成原意图／预占／发送栅栏。Strategy不设置“已消费”位，不以锁住数据库穿越外部发送。

<a id="lifecycle"></a>
## 6. 留存、损坏与迁移验证

| 对象 | 生命周期与删除保护 |
| --- | --- |
| 策略固定内容、正式轮／全部决策／证据／必要状态变化 | 长期保存，不自动清理、不因缓存／数据集删除受影响；外键默认RESTRICT，不级联删除业务事实 |
| 原操作回执 | 已登记近期终态至少自权威完成起30天可发现；未知／待处理持续可定位。P1不实现自动删除回执，因而不以事务开始时间误缩留存；未来清理先证明查询保证及恢复依赖结束，身份不复用 |
| 当前必要控制 | 保存暂停、仍生效限制及每种控制责任的最小解除水位；只有证实迟到输入不会重新引用旧责任才可回收解除证据，source单调修订不重置；不扩成所有网络历史仓库 |
| 缓存／输出／SSE | 进程内有界、可回收；实时输出约200行及关键摘要约8MiB按既定规则，重启清空不删上述持久事实 |
| 备份／恢复 | 备份须覆盖同一一致数据库状态及引用；恢复旧备份/发现缺损进入受限，只读核查，不把“表能打开”当业务完整 |

P1启动验证schema版本、迁移checksum及必需约束；不兼容则拒绝本模块新写。正式状态缺证不可按零、未激活或当前行情补造；只读查询准确显示缺失范围。V2备份介质、保留策略、运行级恢复编排和P2经济一致性留后续RECOVERY／OPERATIONS完善，不据本文宣称灾后实盘可恢复。

<a id="verification"></a>
## 7. 固定验收与后续交接

以下全部是未来真实PostgreSQL／Testcontainers设计，未执行迁移、构建或业务测试。

| 用例 | 固定操作／持久证据 | 必须结果 |
| --- | --- | --- |
| DB-01／R1 | 并发Alpha与alpha；80/81补充字符；归档占名；v1保存10修订、固定后v2、放弃v2后v3 | 唯一约束拒绝重名，码点正确；业务号和内容修订分离，无双活动DRAFT；复制／发号回滚不留半档案 |
| DB-02／原操作 | 同operationId同/异payload并发；成功COMMIT丢回执；原调用迟到于排他查无 | 同内容原IDs，异内容冲突；无效果终结后的迟到写拒绝；普通404不许可新建 |
| DB-03／RD-05 | 两退出subject＋BUY_SLOT；在C每一写点故障，另分支COMMIT后断链 | 任一中途错误全回滚；成功分支全体证据／决策／状态一次，scope锁后新视图核回原轮 |
| DB-04／轮竞态 | 相同调度键并发；A迟到；C迟到于恢复ABORTED／新代次 | 唯一原round；CANCELLED_NO_ROUND／代次封住迟到，不造第二轮或候选 |
| DB-05／RD-01～04、IRR-001 | 存ms/us归一输入、10/12/14/16/18均线夹具、S03相邻根、90/120 quote及未知权重 | 读回实际值、来源、输入／计算证据无损；不以hash／新配置重算替代，精度不额外舍入 |
| DB-06／RD-13输入 | 保存S=12:00:15.520及可知截止，完整后续秒[16,17)与接收高水位 | 微秒无损，正式证据不含未来终值；不在此实现撮合 |
| DB-07／R3 | A/B限制60/180秒乱序保存，C成功；无期限限制；解除后同键新限制，旧解除／旧响应迟到；控制提交未知 | 同source锁合并保留有效约束；修订不复用，旧解除不清新限制，可证已解除的重复响应不重建阻断；冷启动预算不成为持久GET表 |
| DB-08／L16隔离 | 不同scope用相同shareId/stateKey；故意跨scope FK；应用生效／取消／受控内部恢复并发及中途故障 | 可变状态不串用，跨scope拒绝；原申请／取消键按同序锁，终态与回执一致，无scope→operation倒序；版本及兼容状态整体应用，不生成第二模拟账本 |
| DB-09／L15、R2 | 清缓存／日志，独立USER_HISTORY另存原操作未知；恢复损坏证据 | 正式轮／控制仍在；queryId无运行／数据集权威；缺证保护、另存由Backtest核原操作 |
| DB-10／工程 | 从零及升级迁移、jOOQ生成、约束负例、真实锁等待／死锁／连接中断／慢查询 | 结构一致、锁后视图正确；H2/mock不作替代证据，Modulith/ArchUnit拒绝跨模块私有仓储 |

来源机制参考[PostgreSQL数值类型](https://www.postgresql.org/docs/18/datatype-numeric.html)、[约束](https://www.postgresql.org/docs/18/ddl-constraints.html)、[事务隔离](https://www.postgresql.org/docs/18/transaction-iso.html)及[显式锁](https://www.postgresql.org/docs/18/explicit-locking.html)。这些是机制资料，18不是V2已锁定版本，也不是本项目验证结果。

P1后续工程验证落实实际依赖／迁移生成、精度、锁及故障夹具；P2补Trading／Portfolio／Account表、跨模块事务／锁序、真实发送与核对／备份恢复；P3补数据集与运行检查点；P4执行正式纵向链、资源及慢订阅验收。整链必须使用实际持久Trading Fill→Portfolio成本／份额→Strategy输入→正式保存，不能手工DTO替代。本文无需要新增业务模块或改变产品决定的设计；未测事项保持未验证。
