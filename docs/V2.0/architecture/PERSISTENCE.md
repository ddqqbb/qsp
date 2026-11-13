# QSP V2｜P1 持久化与事务规格

> **分段状态：**原P1 r01及[P2-02增补](#p202-model) `p202-r01`均CONFIRMED；Human接受准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`的P2-02 PASS_WITH_NOTES并批准文档PASS。文末[P2-03增补](#p203-model)接续`p203-r02`：本地凭据定向差异`CONFIRMED`，Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核PASS_WITH_NOTES并批准文档PASS；其余沿用已确认p203-r01。p203-r01在`accbb37e408da87c90f42c2501e1da18b41c59f5`的Human文档PASS历史保持；凭据修订原起点`12a73d717b72a5db3a94c35a4bea560fa2842d05`，本批只更新验收元数据，技术正文与修订不变，P2-EXIT尚待独立阶段审核及Human验收。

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

---

<a id="p202-model"></a>
## 8. P2-02 Trading／Portfolio物理映射

**增补ID：V2-PERSISTENCE-P202｜修订p202-r01｜CONFIRMED。** 基线`061b81ba8eefc6eb1e26b244546f79495a3e4424`；以上P1 r01已确认正文保持。下列是未来V2新库私有schema／关系设计，无SQL迁移或数据库运行。主定义：[TRADING](../modules/TRADING.md#model)、[PORTFOLIO](../modules/PORTFOLIO.md#model)。

审核接续：上述P2-02增补按准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`接续Human文档PASS；修订及下列技术正文保持，原后续安排保留当时范围。P2-03新增仅见文末独立分段。

所有本地业务身份UUID，外部ID用text；真实账户键含exchange/environment/accountIdentity，scope为稳定purpose/businessRunId；记录时间微秒UTC、业务日另存Asia/Shanghai结果及来源。完整复合键而非裸UUID用于作用域FK／唯一校验。技术schema边界不能被同库绕过：各模块公开应用服务参加同一事务，仓储／jOOQ表类型私有。

| Trading私有表 | 必需列及关系 | 约束／索引 |
| --- | --- | --- |
| `trading.operation` | operationId、scope、kind、payload/hashRevision/hash、expectedRevisions、targetRefs、result/refs、recordedAtUs | 原operation唯一，同键异payload冲突；近期按recordedAt/id，未明持续可查 |
| `trading.intent` | intentId、scope、sourceKind、candidate/round/decision/version或manualOperation、logicalBuyId、目标share、originalBudget、preview/confirmation、revision | 两来源互斥CHECK；UNIQUE(scope,candidateId)／(scope,manualOperationId)按非空分支；request仅一个；自动候选有效性由Strategy公开服务验证 |
| `trading.request` | requestId、intentId、account/env/symbol、clientOrderId、side/type/tif/quantity/price、reservationRef、requestHash、protection/quote/fee/filter refs、state、sendKnowledge、revision | UNIQUE(intentId)，UNIQUE(exchange,environment,accountIdentity,clientOrderId)长期保留；固定请求不可覆盖；按未结责任索引 |
| `trading.executor_session` | sessionId、processGeneration、安装／固定锁路径标识、startedAt、终止证据可空 | 只存诊断／claim关联，不是可续租许可；不保存可恢复permit或凭据 |
| `trading.dispatch_claim` | requestId或cancelOperationId、sessionId、claimNonce、requestHash、依据revisions、claimRecordedAt、可靠结果引用 | 新单／取消目标恰一，目标UNIQUE且永不重领；无leaseUntil；H未持久不意味着未H |
| `trading.order` / `order_evidence` | 复合order键、client原值及别名、requestRef可空、origin、原量／累计量／状态／明细覆盖、来源引用／revision | order键唯一；QSP request最多一个order，多个order事实冲突不能静默替换；原client别名独立唯一关联并校验账户环境 |
| `trading.fill` / `fact_revision` | 复合fill键、复合order、side/base/price/quote/businessAt、sourceSequence及证据、origin、factRevision、内容hash/实际内容 | fill键唯一；同源重复不新建；revision不可变，修订指向前序及可靠cause，receivedAt不入经济等价 |
| `trading.fee_item` / `fee_revision` | fill键、feeItemKey、asset/amount、标准／特殊／税费等可证语义、completeState、历史价值ref、sourceRevision/correction | UNIQUE(fillKey,feeItemKey,revision)；总额与分解是同一负担的不同表示，不累加两次；明确零须证据 |
| `trading.correction` / `fact_conflict` | correctionId、sourceCorrectionKey、原对象／前后修订／证据；冲突双方来源及受影响范围 | 同来源更正身份唯一；无独立外部ID则原对象＋费项／修订依据规范键；不是每次到达随机新增 |
| `trading.cancel_operation` / `cancel_batch_item` | cancelOperationId、原order、准确授权／条件、expected revisions、原请求／结果；batchId、ordinal、childCancelId | 原cancel键唯一；批清单固定，child键稳定；不能新增订单进入旧确认或自动重试未知项 |
| `trading.economic_delivery` | fill根／sourceRevision、Portfolio输入hash/内容、applicationRef、前序／分配引用、PENDING/WAITING_EVIDENCE/ACKNOWLEDGED/CONFLICT、receipt | UNIQUE(scope,fillKey,sourceRevision,allocationRevision)；与源事实修订同事务，按未完成状态/稳定键扫描 |
| `trading.observation_receipt` | Account observationRef/revision、内容hash、对应原事实及冲突／接纳结果 | 原观察唯一幂等；与归并同事务，Account回执丢失可按原键读回，不建第二外部观察权威 |

外部有证来源允许request/reservation引用为空，同时必须有原order/fill及归属证据；疑似QSP漏记不能用空值伪装EXTERNAL_ORIGIN。适用关系有CHECK／复合FK／服务一致性验证，不以一个nullable字段自动放行。

| Portfolio私有表 | 必需列及关系 | 约束／索引 |
| --- | --- | --- |
| `portfolio.operation` / `capital_scope` | 原operation内容／回执；scope、account、initialAuthorizationRef、budget/targetCapacity、config/economic/controlRevision | 活动真实账户资金范围部分UNIQUE；初始化operation唯一；模拟scope独立，资金配置变更留原修订 |
| `portfolio.asset_state` / `cash_classification` | scope/asset、实际amount及来源revision；principal/profit/pending精确值、不可用原因、revision | PK(scope,asset)；actual source decimal，派生ratio；允许可证负差额事实，不能统一CHECK余额≥0使真实费被拒 |
| `portfolio.group` / `group_cycle` | groupId、cycleId、logicalBuyId、originalBudget、责任集合／状态、closureValidity、revision | 每group至多一非CLOSED cycle的部分UNIQUE；logicalBuy唯一cycle，复用组不复用cycle |
| `portfolio.reservation` / `reservation_component` | reservationId、scope/intent/request、resourceKind、原量、consumed/protected/released、resource refs、revision | 原intent/request/用途唯一；每原量分解精确相等；超额真实负担另有差额，不能强截原量 |
| `portfolio.lock_mapping` | 原reservation/order、asset、可证对应量、外部evidence/revision、匹配状态 | 保存并集的重叠依据，不能凭相同数量猜映射；未知外部冻结不作可用 |
| `portfolio.logical_position` / `share` / `basis_revision` | logicalBuy/cycle、firstFill/业务日、原预算／来源、logicalLock；share量/成本、原allocation ordinal及管理阶段引用；basis前后／cause | share不得跨logicalBuy；basis不可变修订，当前头单调；锁定跟logicalBuy不跟未来cycle；活动自动退出原share约束由reservation关系验证 |
| `portfolio.application` / `application_revision` | applicationId、scope/fillRoot、origin、已应用修订／目标/masks；source hash、allocationRevision、expectedAppliedRevision、前序、target/delta、closureDigest、resultHash | 根UNIQUE(scope,fillRoot)；UNIQUE(root,revision)及源更正身份；child分配稳定不随hash换根；原结果可查 |
| `portfolio.application_allocation` / `economic_predecessor` | root/childId/ordinal、share、原数量／费分配／记账单位证据、target/masks；精确前序root/basis修订 | 原child唯一；前序图及范围服务验证，不按修订数字大小自动覆盖；迟到修订检查整个受影响闭包 |
| `portfolio.capital_flow` / `config_revision` | 原operation、增加／减少本金或盈利、外部来源及归属、E/U/v/H前后与依据；固定配置内容 | operation唯一，资金流不是交易所转账；不建利润转本金种类，历史配置不覆盖 |
| `portfolio.risk_state` / `risk_evidence` / `risk_reason` | riskRevision、经济／价格／配置修订、E/U/v/H及高点／流锚、日用量来源、有效性；原因／触发／本人恢复引用 | 头与必要证据同事务；各原因独立ACTIVE/RELEASED，解除核原修订；不因重启初始化 |
| `portfolio.day_usage` | scope/businessDay、真实买入金额、首次成交集合依据、当前未完预留投影、日R、revision | PK(scope,day)，投影可按原事实复核，不能仅累加推送；旧日修订不改旧Strategy轮 |

源decimal仍用无固定scale NUMERIC；精确派生ratio的num/den分别为整数NUMERIC并验证den>0／约分／0=0/1，Java单一ExactRatio codec计算。数据库不隐式除法舍入，前端不负责经济算法。同份额未结自动退出在reservation_component保存owner_kind及auto_exit_open标记，以(scope,shareId) WHERE auto_exit_open的部分UNIQUE保证一个占位，标记与原reservation及责任同步转态；未知／有效余量不清标记。人工和外部占用仍在share锁及聚合数量核验中排他，不能靠这一自动唯一索引替代总量检查。

已关闭cycle迟到事实仍归原cycle，保CLOSED历史并标closureValidity和未清责任，限制group新增；不新开第二活动cycle或移到已复用的新cycle，唯一约束不能拒记迟到事实。实际非有限值、非法精度、容量超限明确阻断本次派生应用并保源事实，不降精度。适用范围与成本分配唯一见[Portfolio N2](../modules/PORTFOLIO.md#precision)，P1 Strategy `decimal-r01`未被替换。

<a id="p202-locks"></a>
## 9. P2-02统一锁序与出口排他

以下扩充P1 operation→scope→catalog规则，顺序唯一；只取本次需要的层但不能返回前层。请求／更正闭包的不可变引用可先预读决定集合，取得锁后重新验证，不能信预读当前状态。

1. 真实进程先持生命周期OS FileLock，所有相关真实生效写在**任何数据库锁之前**取得单一REAL_WRITE_INTERLOCK。它只是技术mutex，业务状态在原owner；普通GET／网络获取／纯算在外，模拟不取真实门。门等待超时不强制unlock，不新建替代mutex。
2. 全部本次operation及幂等根的**实际事务advisory键**先算齐、映射、去重并按实际键排序取得，不能先按UUID排再映射。命名域区分模块／operation／候选接收／application恢复，碰撞只增串行，唯一约束仍按完整业务键。取消若推进原operation，二者全在此层；无用户operation的原candidate／fill应用使用原幂等根锁，不因此建立通用operation表。
3. Strategy scope按稳定ID排序，随后必要catalog→version/application→round/state；原纯catalog管理路径不再取scope。正式轮A/C、应用及相关控制在真实scope参加门；不改A/B/C/D内容及正式结果语义。
4. Account适用证据／限制头按稳定账户／范围键，再Trading request→order→fill/fee/correction→delivery/observation receipt，各类内部按完整稳定键排序；取消原目标先列入集合。不在锁中请求交易所。Account完整私有表名／核清算法留P2-03，但其公开证据服务须能按此层参加当前事务或返回不适用，不能沿旧绿灯降级。
5. Portfolio capitalScope→group/cycle→reservation及mapping→logicalBuy/share/basis→application及子修订→risk/day投影；多对象各类稳定排序。金额／日额度共享资金头，qty互斥还核share；先列全更正闭包再锁，不能从已持share的回调临时取前层Trading或Strategy锁。
6. 提交并释放所有DB写锁后，若是唯一发送路径仍持本地门到最终H；H之后释放门才等待交易所网络。其他生效写保持门至结果可证或owner已安装准确提交未明保护。没有DB事务／写锁跨网络，不将模块公开同库事务扩成外部原子事务。

Trading协调模块公开服务，服务可验证锁上下文及事务参与要求，不能自行REQUIRES_NEW留下半份预占。`EconomicEnvelope`由Portfolio公开接口自有，Trading适配自有fill/fee；Account比较DTO由Account自有，Trading适配Portfolio结果，保留15条边。真实Portfolio人工资金／解锁等需上游当前证据的命令由Trading已有运行协调入口组合；URL可仍为portfolio，控制器实际调用Trading公开协调服务，再调用Portfolio自有命令，不让Portfolio依赖Account/Strategy或root/infra协调业务。Portfolio应用后不能同事务首次回取Trading回执锁：要么在前层已锁原delivery，要么Portfolio提交后Trading另事务保存receipt。本稿采用后者，丢回执靠原application查询闭合。

Market的sourceKey锁域仍独立。最终交接读已发布不可变执行快照，价格、时间、quality/source revision同批，不在Strategy／Trading写锁中再取Market source_control锁。Market收到429等确证限制仍立即在本进程阻对应来源新增读取，再可靠保存；不能等真实发送门才停止取数。source控制事务不得持sourceKey锁后等真实门：先按门→sourceKey独立路径，或先结束独立事务再在门内短发布失效引用。即时收紧读取与执行快照发布各有时点，最终H核当时已发布适用证据及可见限制，不把异步尚未可知事实承诺为瞬时全系统一致。普通Market网络／计算不在真实门内；无需Market导入Trading。

任何路径发现还需较前层锁时，回滚已知尚未提交事务，重新收集集合后按原身份进入；不能递归回调倒序取锁。死锁／超时不自动重放未知写。内部恢复取得与原操作相同排他范围后，必须新READ COMMITTED语句读取结果，旧RR／锁前SELECT不能证明查无。COMMIT未知各owner保存本范围未明原因，真实发送必须重新核这些头及依据，mutex释放不是许可恢复；缺DB／锁／可靠结果不给permit。

OS排他、claim、不可恢复permit、H和网络各自语义唯一见[Trading N1](../modules/TRADING.md#dispatch)。OS锁不随DB epoch／心跳到期，业务表没有“到期即重发”字段；旧JVM退出才允许新JVM接管实际出口，旧claim永远只查。

<a id="p202-transactions"></a>
## 10. P2-02事务、留存和固定故障落点

| 事务 | 同一原子写集合／成功证据 | 失败保护与恢复 |
| --- | --- | --- |
| T-ACCEPT | 完整候选或人工确认当前校验、Trading intent/request/operation＋Portfolio reservation/group责任 | 任一步失败全回滚；提交未知查原接收键及一致关联，无半份可发送预占 |
| T-CLAIM | 原request唯一claim、session/nonce、请求和最终依据修订 | 只有原调用明确COMMIT成功能形成一次permit；查到旧claim不重建资格 |
| T-MERGE | 原order/fill/fee/correction事实修订、source/observation接纳回执＋economic_delivery | 已存未交启动／周期可发现；同键冲突不覆盖，终态不吞迟到fill |
| T-ECON | 原application修订／分量目标／delta／前序、资产、share/basis、预占／组、分类／损益／日用量、风险有效性和可靠结果 | 受影响闭包全部或全无；提交未知按原根及原锁新视图核，重复原修订0效果 |
| T-ACK | Trading原delivery关联Portfolio准确applicationRevision/resultHash | 不能靠内存通知删待交；ACK未知查询原结果，Portfolio不再入账 |
| T-CONTROL／T-FUND | owner控制／资金／配置／锁／风险原因及本人确认、现金流中性流（适用时）、operation回执 | 与H按门排序；结果未知不宣称生效／释放，资金和旧请求责任按证据保留 |
| T-CANCEL | 原cancel身份、确切目标／清单／授权／条件与claim及后续结果各可靠保存 | 登记、交接、交易所取消、回执分步；未知不清BTC或发替代单 |

正式原请求防重键、订单、成交、费用／更正、经济应用／前序／必要成本、授权／资金流／组cycle／风险高点依据长期保存；RESTRICT关系，不级联删正式责任。普通已结束摘要可沿既定独立条件清理，不能删仍有引用／未知责任的防重证据。L15进程内约200行输出和8MiB摘要重启清空，不承载上述持久业务。备份须覆盖一致数据库及引用，旧备份不因此获得真实写许可。

未来真实PostgreSQL／Testcontainers验证：RD-06在每原子写点断开，确认无半份资产／预占；RD-07两相同候选并发、claim唯一及COMMIT成功ACK丢失、原事务未结束／锁后新视图、控制与资金竞争；RD-08/11同fill多源／同更正并发、待交可恢复、整成本闭包任一写点失败全回滚及重送0；RD-09同share数量互斥与独立share合法并存；RD-10跨传输批次金额精确一致；RD-12重启保存原状态、灾后无外部写。数值固定向量见[Portfolio验收](../modules/PORTFOLIO.md#verification)，出口双JVM／H前后闸点见[Trading验收](../modules/TRADING.md#verification)。

结构检查必须拒私有仓储跨写、Portfolio导入Trading/Account及门→DB与DB→门倒序；验证15条依赖仍无环。H2/mock不代替真实锁／约束／未知提交，传输桩不替代准确账户能力。P2-03补Account私有模型、Security及完整灾后核清；P1依赖解析、版本兼容、Redis必要性等仍未验。本批没有Flyway SQL、代码或测试执行。

---

<a id="p203-model"></a>
## 11. P2-03 Account／Security物理映射

**增补ID：V2-PERSISTENCE-P203｜修订p203-r02｜CONFIRMED（Human凭据文档验收通过）；其余p203-r01保持CONFIRMED，工程未验证。** 基线`513f43bdf7886c564d78e6cd04cf586591d1cd7f`；以上P1／P2-02正文与锁序保持CONFIRMED。以下为未来V2独立Flyway历史设计，无SQL文件、迁移执行或数据库测试。业务主定义：[Account](../modules/ACCOUNT.md#model)、[Security](SECURITY.md#secrets)。

修订与历史：p203-r01已按准确提交`accbb37e408da87c90f42c2501e1da18b41c59f5`获Human文档PASS。此次按Human明确的本地AES-256-GCM／同机主密钥／自动解锁选择，仅同步[Security r02](SECURITY.md#secrets)所需凭据字段、流程、错误与验收；Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核`PASS_WITH_NOTES`，批准凭据r02文档设计验收，包括本文件p203-r02凭据差异；其余原技术合同沿用，本批不改技术正文。旧GNOME／Secret Service技术选择已被本次明确替代；原待审核／后续文字按编制历史解释，工程及P2阶段验收不自动通过。

所有Account关系私有，公开接口由Account自有DTO表达。使用准确exchange/env/accountIdentity复合范围；首次接入candidate和独立账户查询不要求运行scope，引用受管运行／动作才必须完整scope。金额无损NUMERIC，派生ExactRatio沿Portfolio，外部ID文本；不可变revision与当前head分开。跨模块逻辑引用通过owner公开校验及保存固定receipt/hash，不跨schema直接写私表；本模块内部用准确复合FK避免跨账户引用。

| 私有关系 | 主键／唯一性与最小字段、恢复索引 |
| --- | --- |
| `account.binding`／`binding_revision` | bindingId PK；exchange/env/UID、scope可空、activeCredentialRef/revision、identityEvidenceRef、state/revision；活动真实资金scope部分UNIQUE，准确账户／环境身份关联不可迁移；历史revision不可变，归档不删 |
| `account.credential_reference`／`validation` | credentialRef+revision PK、binding候选或已证身份、local-aesgcm-v1／storeId／keyId／fileFormatVersion及由ref导出的受控文件引用、stageOperationId UNIQUE、STAGED/ACTIVE/DISABLED、deleteOutcome；validation固定身份／权限／费用／能力证据与hash／时刻，ACTIVE头最多一个；无API Key／Secret／master.key明文、签名或敏感原payload |
| `account.operation` | operationId PK、kind、准确非秘密目标／payloadHash/hashRevision、expectedRevisions、resultRefs／知识状态；原结果同业务写事务。敏感准备仅stagedRef及安全摘要，不能复用完整body通用序列化 |
| `account.evidence_head`／`restriction` | 准确账户／资源范围PK、evidenceRevision/restrictionRevision、当前引用；restriction按原因／范围／原责任及解除依据唯一，普通局部限制不冒充全禁，COMMIT_UNKNOWN单独保留，不随成功查询删除 |
| `account.observation`／`observation_content` | observationId+revision PK，account/env、sourceKind／实际范围、原内容或不可变content FK、credential/binding/identity revisions、源事件／订阅代次／业务时刻／实际acquisition时刻、完整性／冲突／hash及receipt；正式引用内容不被当前头替换 |
| `account.read_range`／`coverage_segment`／`coverage_gap` | rangeId PK及固定R规范hash，端点／能力版／终止谓词；C/G子段复合FK到同账户R，保存区间／ID边界、实际覆盖证明／原因／revision／下一合法参数；不能只有maxCursor字段 |
| `account.page_acquisition` | acquisitionId PK，pageRangeKey、rangeId FK、规范合法参数、采集credential/identity/binding版、PREPARED/存储receipt、实际响应及覆盖增量引用；pageRangeKey可有多个明确取得修订，原acquisition未知不得换ID；按range及原身份查询 |
| `account.observation_delivery` | `(account/env,observationRef)` UNIQUE/FK，PENDING/ACCEPTED、Trading receiptId/hash/factRefs、ACK修订；按PENDING及稳定ID索引，页STORED而未交付可不查外部直接发现 |
| `account.reconciliation`／`reconciliation_result` | reconciliationId PK、有限scope及当前head，结果(reconciliationId,revision) UNIQUE；固定inputHash、外部边界proof、C/G及T/P依赖、精确比较向量／差异、状态和currentApplicability；未决／部分／核清分别存，不直接以读取游标派生 |
| `account.result_dependency` | result复合FK、owner/type/object/revision/hash、准确manifest、必要fee/predecessor/application及无待交证明；按被引用对象查影响。owner heads由Trading协调公开接口重核，不把foreign hash视为权限 |
| `account.external_activity`／`attribution` | 外部复合事实键唯一、实际资产／订单／fill引用，归属版本、证据内容、previewHash、目标份额／成本来源、原确认operation FK；无Account自算成本／盈亏列，变更前提使预览失效 |
| `account.reconciliation_work` | workId、有限R集合／slice、预算消耗／sourceKey/notBefore、触发／原operation、continuation；每账户活动work部分UNIQUE，重叠请求绑定原work且不重置预算；不建通用任务系统 |
| `account.source_restriction`／`recovery_evidence` | 仅本模块确证来源限制及原sourceKey／解除revision、旧备份标识／缺失来源／恢复确认依据；与infra共享投影，Market原source控制不迁移、不由Account读写。没有逐普通私有GET永久未决账本 |

可将同生命周期的小型内容嵌入对应关系，逻辑约束不减少；表名不是新业务平台。Account原引用／已存来源长期解释订单、资金、核清与灾后时不得级联删除。普通未引用重复观察可以替换／回收，但必须先排除正式、未决、当前恢复和待交引用；不得先删后发现receipt无法解释。保护存储不足限制新可靠动作，不能删除旧责任凑空间。

API Key／Secret只存Security r02定义的本地加密文件，master.key位于仓库外独立受保护数据目录，业务DB仅非秘密引用／修订／验证结果；不存文件密钥或完整敏感body。普通DB备份排除秘密、master.key、配对码和session；本人另存可自动解锁备份时把key＋密文及必要原身份／业务记录作为同一敏感集合保护，无密钥分离保证。缺配套key不自动生成覆盖，旧ACTIVE不解除灾后控制。进程内REAL门／Permit／FileLock句柄、会话和CSRF不持久化，持久claim仍在Trading原表，恢复不重造Permit。 文件创建／替换／删除与DB不构成原子事务：先可靠新文件再STAGED，原stageOperation关联ref/revision；文件未知按原身份核完整目标，DB未知原operation排他＋新RC核回执，不能靠文件存在激活。停用已证后门外删准确文件，目录持久化／删除回执未知保持DISABLED与历史ref；孤儿仅原操作终结且无引用才清。仅原文件I/O互斥在REAL／业务DB锁外，不设nonce预留／计数事务或持久记录，不改变§9／12锁序；细节唯一见Security §2／7。

<a id="p203-transactions"></a>
## 12. P2-03事务、锁与提交未知

统一锁序仍为§9，**真实门先于任何业务DB锁**，再全部幂等／operation实际advisory键排序→必要Strategy scope/catalog→Account范围头→Trading→Portfolio。Account内部头顺序固定`binding→credential/identity→evidence/restriction→range/page/observation→delivery→reconciliation/result→activity/attribution`，各类按完整稳定键排序；先收齐本次集合，无需的层可跳过，发现需要较前层则回滚未提交工作后按原身份重入。Security只使用对应Account头，不增倒序权限锁。

| 事务／调用阶段 | 同事务保存及原结果证明 | 故障恢复与限制 |
| --- | --- | --- |
| T-PREPARE-READ | 原range/acquisition、准确合法参数及采集依据，准备成功才进入Security READ_HANDOFF：原REAL门内按Account头复核，DB锁释后按REAL→limiter固定签名GET交接，网络等待门外；STAGED验证与日常READ前提区分 | 准备COMMIT未知核原acquisition，不换ID；DB不可用停止新外读 |
| T-PAGE／T-STREAM-OBS | 门＋原幂等根＋Account相关头，实际内容／观察、C/G、pendingDelivery、evidenceRevision／结论失效及receipt原子提交；单流事件不涂满时间C | 提交未知释放门前安装受影响COMMIT_UNKNOWN保护，禁止依赖范围新H；原range/page排他且旧事务结束后新READ COMMITTED核整份receipt，查无须封迟到才同acquisition再取，旧SELECT不作证 |
| T-MERGE | 原Trading协议保存订单／fill／fee、observationRef receipt及待经济交付；Account工作先提交自己的页再调用，不能跨Account锁等他方事务或网络 | 已存页独立扫描pending索引发现；Trading接纳ACK丢失查原observationRef，重复同源不新fill；Account ACK另事务，不能从Trading较后层首次取Account锁 |
| T-ECON／T-ACK | 沿原Portfolio application target−applied及Trading另事务ACK，不改N2 | 原应用已提交ACK未知查原application/sourceRevision/resultHash，重复delta0；Account不能因余额相等越过未证receipt |
| T-COMPARE-READ | Trading同一本地只读RR通过各owner公开接口读取T/P固定快照／manifest，Account自有DTO记录内容及不可变引用；无网络或写锁跨RR | 不把snapshot编号当可重开快照；pure比较在锁外，相关变化由最终发布复核发现 |
| T-RECONCILE-PUBLISH | 预收集全依赖，在原门及完整顺序提前持Account再T/P头，新RC重验Account／T／P heads、manifest、边界proof，匹配才Account保存结果／依赖／原operation receipt | 后层调用Account保存只复用预持句柄，不新取前层锁；任一变返回STALE_INPUT，不发布当前核清。COMMIT未知按原result/operation核，当前使用不猜成功 |
| T-APPLICABILITY-REFRESH | 本笔准确request/reservation纯本地变化在同门／完整锁中证明未改外部资产，Account新结果revision记录ownReservationIncluded及本地桥接 | 不忽略resourceRevision；其他fill／fee／未知占用变化须重核，不挪旧token到新请求；最终H仍核当前全部依赖 |
| T-CREDENTIAL／T-ATTRIBUTION／T-DETACH | 加密文件可靠准备／自动解密／网络验证门外，文件I/O互斥先释放；确认在原门与Account头原子保存引用切换／归属证据／合法解绑及receipt，需T/P证明时由Trading预收齐后层锁 | DB未知原operation锁后新视图核；停用资格已证后才门外删秘密；归属保存不直接改资金，解绑不能遗留受管现金／尾量 |

T-PAGE的证据失效、T-MERGE事实变化、T-ECON经济变更均参加既定真实门；异步交付之间存在可见中间态，必须明确pending／COMMIT_UNKNOWN而不是假装四模块一个外部原子事务。持久receipt找到但缺预期内容／待交关系属于数据损坏或不完整证据，保持限制，不补猜半事务成功。

**来源锁独立：**infra对sourceKey即时原子扣预算／收紧限制，不持有业务DB锁；每个owner独立保存自身已证来源控制，再以不可变projection和revision发布给同一技术门。所有适用owner限制合取，初始化未加载齐不访问源，普通成功不能清别人限制；冷启动各窗口零预算／未知请求不退款沿P1。source_control锁不夹在Account→Trading→Portfolio序列中，禁止持sourceKey锁等待REAL门；必要动作证据失效在独立源事务结束后门内短发布。Trading收到真实写限流先收紧同门，再经Account公开入口保存原来源限制；Account不导入Trading或Market／访问其私表，Market既有持久主定义不改；infra不持久另算一套业务核清或READY。最终H在REAL门内且全部DB锁释放后，依Security短取limiter锁核即时收紧、全部owner投影并扣预算到H；唯一顺序REAL→limiter，limiter内不回调业务／取DB／等REAL。源owner发布必须退出DB/sourceKey锁，启动投影未齐或加载失败不当空限制。

### 12.1 未来数据库与隔离验收

真实PostgreSQL Testcontainers分别验证：活动绑定／credential头／work唯一；跨账户FK拒绝；同页未知时旧锁未释不能查无；T-PAGE内容＋C/G＋pending原子；pending索引发现STORED未交页；原receipt重放fill/application数均1；RR固定输入与发布heads竞争；Account较前锁无反向获取；ownReservation正确重算；K1停用／K2切换COMMIT未知和H竞争；外部归属前提变化及detach仍有尾量拒绝；restore旧ACTIVE不复活；新文件已存但STAGED COMMIT未知、半写／发布／目录同步失败、删除成功回执丢失均沿原身份恢复且有效K1不覆盖，秘密普通DB0。Account RD-08的R8/P1/P2/P3及RD-12的Z/P/H逐边界运行，最终精确经济向量等于完整原夹具，不用内存DB或mock成功冒充。本批仅设计，没有SQL、构建、迁移或业务测试。


<a id="p302-model"></a>
## 13. P3-02 Backtest 物理模型与事务增补

> **增补 ID：V2-PERSISTENCE-P302｜修订：p302-r02｜状态：CONFIRMED / P3_02_HUMAN_PASS。** 只新增 [BACKTEST](../modules/BACKTEST.md) 所需设计；旧P1/P2正文、元数据和CONFIRMED保持。PostgreSQL类型、精确NUMERIC／ExactRatio、epoch微秒、模块私有schema及公开同库事务沿原合同。本批不创建SQL、迁移或测试文件，不运行数据库。
> 验收接续：Human 已接受准确提交 `906049703669cd6a5a242eb10dfd697c27da2867` 上的独立审核 `PASS_WITH_NOTES`，正式批准本增补 p302-r02 的 `P3_02_HUMAN_PASS`，仅限文档技术设计；本次只更新验收元数据，技术正文与修订不变，全部工程待验保持，不表示工程 VERIFIED。

### 13.1 数据集、计划与运行的物理映射

下表列最少物理落点与约束。ID采用原UUID规则，修订／序号为bigint、时刻为UTC epoch微秒bigint，金额与原字段十进制为无损NUMERIC，派生比率num/den沿P2；JSONB中精确数／时间用规范字符串，禁止double往返。FK所指业务身份不可复用，正式事实RESTRICT，不级联删结果。公开跨模块服务拥有其写入，Backtest表只存typed refs、不可变条件／编排依据和展示快照，不复制经济账本。

| 私有实体 | 必需内容、主外键／唯一性 | 必要索引与约束 |
| --- | --- | --- |
| `backtest.operation` | operationId PK，kind/hashRevision/payloadHash、expectedRevisions、target refs、原请求／结果／knowledge、terminalAt；原业务成功与可查回执共同保存 | 原ID同内容幂等、异内容冲突；按未结state/updatedAt/id有界扫描，终态近期查询索引；身份不因30天发现窗口而复用 |
| `backtest.dataset` | datasetId PK，inputRevisionId UNIQUE FK，name/description/metaRevision、createOperationId UNIQUE FK、lifecycle、save/deleteOperationRef、sourceDatasetId/sourceInputRevisionId及纠错原因 | lifecycle/source/范围／name查询索引；READY只允许元数据改名说明；名称不全局唯一 |
| `backtest.input_revision` | inputRevisionId PK、datasetId UNIQUE FK；sourceSelection/contentRevision、symbol/granularities/fieldSchema/timeUnit、请求／实际半开范围、coverage/gaps/applicability、schema/encoding、row/block/byteCount、contentHash/manifestHash | input_revision另有UNIQUE(datasetId,inputRevisionId)，dataset以(datasetId,inputRevisionId)复合DEFERRABLE FK指此键，revision.datasetId仍FK dataset；同一登记事务核互相同一配对，不能只靠两个独立UNIQUE；发布后内容元数据不可覆盖。纠错新dataset／revision，原来源FK只指保留元数据 |
| `backtest.input_block_manifest` | PK(inputRevisionId,blockOrdinal)，FK revision；seriesKind、范围、rowCount/byteCount/hash、编码及行schema | 按revision/seriesKind/rangeStartUs索引，验证顺序、边界、无重复和完整声明；真实来源缺口另存，不与缺块混同 |
| `backtest.input_block` | 同复合PK/FK manifest，实际body采用带明确schema/encoding版本的bytea；行格式固定字段顺序、UTF-8十进制／整数时间字符串、null与缺行语义，可无损解码 | 不只有hash或路径。READY正文不可改；每块解码值、行数、范围与hash核验；正文可删但manifest长期保留，不跨dataset隐式去重共享删除 |
| `backtest.input_reference` | PK(inputRevisionId,ownerKind,ownerId)，FK revision；ownerKind=PLAN/RUN/READ，ACTIVE/RELEASED、原acquire/release身份及修订；typed planId/businessRunId/readerOperationId以CHECK恰一且kind一致，PLAN/RUN分别用(inputRevisionId,planId)/(inputRevisionId,businessRunId)复合FK到owner对应UNIQUE键，READ关联原内部operation FK | 按revision/state索引；获得／释放与dataset lifecycle同一行锁串行，不能用无锁count决定删除。PLAN保护未物化的有限子项，RUN保护排队／执行／待核，READ保护有界内容读取 |
| `backtest.plan` | planId PK、planKind、draftRevision、originalStartOperationId UNIQUE、inputRevisionId FK（选区准备期间可空，保原selectionRef与唯一save子operationId，准备完成必填）、公共条件／程序模型、有限descriptorCount/hash、preview/confirmationHash、preparation/control/status修订 | DRAFT可CAS改；确认后条件固定；分块准备未完整不得发布FIXED。按kind/status/id索引；sourcePlanId/sourceRunId保来源 |
| `backtest.plan_candidate` | planCandidateId PK、planId FK、UNIQUE(planId,ordinal)；原定义／来源／issues、canonical/duplicateOf、actual strategyId/versionId/contentId/revision/hash | 同plan复合FK约束duplicateOf归属；copy/save/fix/enable子operationId各自预先固定并唯一映射，重复候选指canonical；非法保留行不创建经济run |
| `backtest.rolling_window` | windowId PK、planId FK、UNIQUE(planId,ordinal)；选择／验证／初始化半开区间、scoreFrom、选择修订、winnerCandidate/attempt、现金或不完整原因、baseline refs | 同plan复合FK限制候选／尝试归属；整有限清单锁下检查验证不重叠，不能以单行CHECK冒充跨行证明 |
| `backtest.execution_descriptor` | descriptorId PK、planId FK、UNIQUE(planId,ordinal)；candidate/window/role、固定条件hash、初始initOperationId、预分配attemptId/businessRunId；role=SINGLE/PARAMETER/SELECTION/VALIDATION/BASELINE/CASH_OBSERVATION | 显式非空descriptorId避免nullable复合UNIQUE漏重；按plan/ordinal/状态索引分块100读取。后段验证槽位预定，固定选择规则及所有可能候选引用；选择后只填本窗winner或CASH_NO_ELIGIBLE及实际条件hash，不改变清单。现金是该槽的执行模式，不新增描述符 |
| `backtest.attempt` | attemptId PK、descriptorId FK、UNIQUE(descriptorId,attemptOrdinal)、retryOfAttemptId FK、businessRunId UNIQUE、originalInitOperationId UNIQUE、固定conditionsHash、状态／理由 | plan/candidate/window复合归属核验；attempt另有UNIQUE(attemptId,businessRunId)，run以(attemptId,businessRunId)复合DEFERRABLE FK指此键，attempt.businessRunId仍FK run；原子初始化核同一配对。新技术重试新attempt/run但同原条件，先前尝试永久保留。现金观察描述符保留预设验证槽位与无合格选择依据，不创建虚构策略／成交，由独立Portfolio初始资金结果与无交易完整性形成结果 |
| `backtest.run` / `backtest.run_queue` | run以businessRunId PK、attemptId UNIQUE FK、purpose=BACKTEST、scopeId/capitalScopeId各UNIQUE、固定引用、phase/history boundary、executionGeneration/controlRevision、latestCheckpointId；queue以run FK/PK、stableQueueOrdinal UNIQUE、state/blockedReason | PLANNED可无经济scope；初始化成功后本金回执与capitalScope必须齐全，非现金角色还须Strategy scope；现金观察scopeId为空并有CASH_NO_ELIGIBLE判别约束，才QUEUED；按queue(state,eligibleAt,ordinal)有界取，按run(plan,status,id)查询，不把半初始化标RUNNING |
| `backtest.worker_slot` | slotNo PK且当前初值唯一1、currentRunId FK、generation、原领取结果 | 持久唯一占用；没有“租约到期即可续跑旧未知事务”的语义，不是可恢复真实OneShotPermit |
| `backtest.checkpoint` / `backtest.checkpoint_dependency` | checkpointId PK、businessRunId FK、UNIQUE(run,checkpointSeq)，原条件／输入／程序hash、可靠历史位置与phase、完整性digest；dependency以(run,checkpointId,kind,ordinal)复合PK记录原round/观察/订单/交付/application/状态修订 | 复合FK绑定同run；依赖明细有界读取，不只maxCursor／余额；最新指针与完整checkpoint同事务，不能先发布后补依赖 |
| `backtest.run_result` | businessRunId PK/FK、resultRevision、complete/partial/valuationCoverage、实际范围、原Portfolio快照及经济修订、Trading未完责任、Strategy最后可信轮、inputAvailability/reproducible及原因 | 只是原权威查询快照／证据引用，不能作为第二application或余额恢复源；原owner正式依据含实际内容，不FK可删除正文块 |

三种用途共用run／queue／checkpoint；选择与验证、baseline使用独立attempt/run/scope。窗口自身没有经济scope。现金观察仍有独立run和原本金初始化，不创建Strategy scope／版本或调用策略交易推进，验证完整输入／覆盖后引用Portfolio未交易权益；不以在Backtest表手填一份余额代替资金owner。计划／窗口结果为有版本的查询聚合，依据原run结果和固定选择记录，不另建参数资金账。

R2复用原实体承接异常终止，不新增恢复表：`backtest.operation`的原payload／result保存RUN_CANCEL的mode、准确target、impactHash、expectedRevisions、acceptIncompleteResult、relatedCancellationOperationIds及原普通取消的关联结果；同键换mode仍冲突。`backtest.run`保存terminationOperationId FK、endReason、executionClosed、safetyEvidenceRevision及原worker／停止／封闭证据引用；`attempt`与run同事务记录FAILED及endReason=DAMAGED_ABNORMAL_TERMINATION。`run_result`保存resultCompleteness=INCOMPLETE、按实际摘要取值的hasUnresolvedFacts、完整终止／未知摘要及releasedResources/retainedReferences（实际内容或不可变有界分块正文＋hash，不只有日志或hash）。原完整性投影与这些字段一致；异常operation成功回执knowledgeState=KNOWN、cancelState=COMPLETED，不把保留经济未核改写为请求未知或假核清。

### 13.2 模拟事实接入原 Trading／Portfolio 权威

本节为现有P2实体增加独立的 `executionDomain=REAL|SIMULATED` 执行领域，**不改变REAL分支的原账户／环境／交易所身份和唯一约束**。原intent/request/order/fill/fee/delivery及Portfolio reservation/application/asset/share/basis继续为唯一事实。R1修正仅限本节原错误判别表述，不复用、重命名或重新解释P2 `trading.intent.sourceKind`。

| 独立维度 | 含义与不可替代关系 |
| --- | --- |
| executionDomain | 真实执行或隔离模拟；由可信运行及后端入口确定，不由客户端选择真实出口 |
| scope.purpose/businessRunId | 所属用途及稳定运行身份；本节SIMULATED实现范围为BACKTEST，不能与REAL或另一run混接，不提前编制Shadow |
| 原sourceKind及来源引用 | 意图来自原AUTO_BUY／AUTO_EXIT候选或MANUAL_EXIT本人确认；原candidate/round/decision/version与manualOperation互斥及接纳幂等保持，executionDomain合法不代表来源合法 |

外部事实origin、账户身份及Account来源字段均保持原含义，不合并成一个“来源类型”。`trading.intent`、`trading.request`、`trading.order`、`portfolio.capital_scope`直接保存不可变且NOT NULL的executionDomain；其余对象由下述不可变完整关联唯一取得领域，不重复发明来源字段。根实体CHECK领域取值及与purpose的一致性：REAL不得指BACKTEST／其他模拟用途；本节SIMULATED必须为BACKTEST、有稳定businessRunId及各自适用的模拟身份，真实accountRef/credentialRef/clientOrderId/交易所orderId或tradeId均为空且不能关联真实claim/permit。后端从可信run、固定入口和owner引用核域，拒绝客户端注入REAL、真实引用或跨run对象，不能fallback真实通路。

request增加(scope,executionDomain,intentId)复合FK到intent对应UNIQUE键，仍保原UNIQUE(intentId)；SIMULATED order必须有原request，以(scope,executionDomain,requestId)复合FK到request对应UNIQUE键。模拟分支关联列须非空，不能利用空值绕过复合FK；REAL的EXTERNAL_ORIGIN等可无request的原有证事实分支不变。原来源两分支CHECK、UNIQUE(scope,candidateId)／UNIQUE(scope,manualOperationId)及有效性检查完整保留，自动／人工来源同时存在、全缺或与sourceKind不符均拒绝。

| 所属物理落点 | 模拟分支与约束 |
| --- | --- |
| `trading.intent/request/order` 原实体 | 模拟分支UNIQUE(scope,intentId)、UNIQUE(scope,requestId)、UNIQUE(scope,simOrderId)，与原candidate／request接纳唯一性一致；同scope复合FK联原请求／预占，不能跨run引用经济对象 |
| `trading.simulation_order_detail` | 原order一对一扩展，PK/FK(scope,simOrderId)；S、首目标、固定模型／费率／filters、原限价／量与输入依据。状态、余量及责任仍在原order，不建第二订单头 |
| `trading.simulation_observation` | observationId PK，UNIQUE(scope,simOrderId,targetIntervalStartUs)；合法区间、实际行情内容与修订、可知／控制边界、原处理顺序、前后状态／余量、判定理由 |
| `trading.fill/fee_item/economic_delivery` 原实体 | 模拟fillRoot由(scope,simOrderId,observationId)唯一确定；fill/fee与处理观察同事务，businessAt保存原历史生效边界。原delivery唯一(scope,fillRoot,sourceRevision,allocationRevision)；同观察可供别单，各单独立 |
| `portfolio.capital_scope/application` 及原经济实体 | 初始化原operation唯一；模拟账户以独立capitalScope而非伪造真实账户，原application根UNIQUE(scope,fillRoot)、修订／分配／精确成本／target−applied规则不变，scope复合FK限制订单／份额／组责任 |

fill由其必需的原order完整键取得唯一executionDomain，模拟observation以(scope,simOrderId)复合FK归属该模拟单，fillRoot绑定该单的原observation；fee/fact_revision/delivery经原fill完整键继承领域。reservation/application/share/basis通过同scope的capital_scope及原实体完整关联取得领域，引用需要的(scope,executionDomain,id)唯一键／复合FK不得跨域。跨owner交付携原fillRoot的typed scope/domain，Portfolio公开服务核其与目标capital_scope一致，不跨模块读私表，不改变原application根唯一性或target−applied。真实身份唯一性不被这些补充关联取代，模拟不伪造交易所身份。

simulation_observation不是Account外部observation_receipt，Backtest不创建自己的fill、fee、cash ledger或直接写Portfolio私表。正式判断沿原strategy evaluation_attempt/round/evidence/decision/state_change/candidate与(scope,id)复合FK；完整decision实际输入和模拟观察的实际判定依据由各owner保留，删除dataset正文后仍能解释既有决定／经济效果。

### 13.3 锁序、事务及可靠发布

BACKTEST相关写事务先列齐完整原幂等键并按实际映射advisory键排序取得，继而 **dataset／input引用（稳定ID）→plan（稳定ID）→rolling_window（稳定ID，涉及时）→worker_slot（涉及时）→run（稳定ID）→原P2 Strategy scope/catalog/version/round → Trading request/order/fill/fee/delivery → Portfolio capitalScope/group/reservation/share/application/risk**。只取本次需要的层，不回取较前层；原纯P1/P2事务及真实门顺序不改，模拟不取REAL_WRITE_INTERLOCK或真实发送资格。Market取固定内容在其独立公开流程完成，不持业务写锁跨网络／源锁。

每个历史生效事务、旧事实收尾及checkpoint写均在原run行排他下核其当前generation／phase与executionClosed；已异常终态禁止再接收／推进、自动经济修复或候选交付，原未核责任只保留；公开owner服务消费已验证的事务上下文／期望代次，不反向导入Backtest或自行REQUIRES_NEW。纯计算和读取准备在锁外，提交前重核。需要前层锁时只能可靠回滚尚未提交事务后重新收集原集合，不倒序回调。COMMIT未知先取原排他并等待迟到原事务终结，再用新READ COMMITTED查询；普通404／旧RR／锁前SELECT不能证无效果。

| 事务边界 | 必须共同可靠保存／验证 | 未明与故障边界 |
| --- | --- | --- |
| T-STAGE／T-BLOCK | 原save操作＋dataset/input元数据；每块以原(operation,inputRevision,ordinal)核hash幂等写manifest/body | 原selection仍可证同内容才续缺块；不换当前源填旧块；不可读则保失败／部分块，未明先核原操作 |
| T-PUBLISH | 原op/dataset锁下核全部manifest、实际块行数／范围／hash和真实缺口说明，原子READY＋成功回执 | READY缺块是损坏，阻新引用；真实来源缺口不等于尚未存完 |
| T-REFERENCE | 同dataset锁核READY后登记PLAN/RUN/READ引用；释放核原任务／读者已封闭 | 内容GET只在有界读事务内持保护；无业务写GET的实现可用该dataset共享行锁代替持久READ行，删除需排他锁。持久READ仅后台保存／执行使用；不因页面离开释放后台引用 |
| T-DELETE-SEAL | 原delete操作＋dataset锁核准确确认hash/revision、活动引用为0；原子DELETING并封新引用；READY或可靠FAILED且保存原路径已封闭才可删，失败部分块也需本人确认 | 未seal不得删；seal后迟到保存／引用拒绝。原操作查无还须封闭迟到路径后可靠证无效果 |
| T-DELETE-BLOCK／FINAL | 原删除身份有界删body；最终核全部正文消失、元数据／manifest／正式证据仍在，原子DELETED＋回执 | 缺块不能单独证整体成功；历史结果的不可复现标志由不可变结果关联的inputAvailability权威投影，不能先更改结果后未删成功 |
| T-PLAN-PREPARE／ACCEPT | 原start固定条件及已有输入PLAN引用；若选择Market选区，先持久save子操作并沿T-STAGE/BLOCK/PUBLISH完成原内容固定，再取得PLAN引用；按100项持久完整有限清单及Strategy子操作映射；准确原copy/save/fix/enable完成，新副本启用影响已在确认内，既有源不静默启用，全部清单hash／数量／确认一致才原子FIXED＋准备成功回执 | 非法项保issues不执行；合法项准备未知阻发布；成功Strategy制品保留。后段选择只绑定预设验证槽位，不动态扩清单 |
| T-WINDOW-SELECT | 原plan/window及必要run锁下核前段全部需要的采用attempt完整可信、原权益／回撤／成交资格和候选序；原子冻结选择记录、winner或CASH、预设验证槽绑定及actualConditionsHash | 只一次冻结，不因后段结果改赢家；缺证／技术失败留窗口不完整，阻后续自动滚动（含baseline） |
| T-INIT | 原init/plan/run及各owner锁下核计划可执行、未取消、输入READY及本窗阶段／绑定修订、前窗无未完成阻断；非现金验证须已冻结winner，现金须已冻结无合格依据；run关联、非现金角色的Strategy原scope／固定版本、Portfolio原USDT／空仓／组、init回执＋queue可执行同事务 | 可信完整返回原IDs；不能见半边便补第二本金。大批次逐run初始化，不巨事务发全部资金 |
| T-CLAIM | slot＋queue/run排他核原状态和窗口阶段／前窗阻断；仅slot为空或同一run受控接管可领取，不覆盖另一非终态run；slot/run generation同事务登记；接管须等待原事务结束并封旧generation | 每次后续生效写核代次，迟到计算不能提交；不是靠租约过期猜旧worker死亡，不新建run |
| T-ORDER／T-OBS | 原订单建立及预占沿SIM原子集；观察判定／前后余量、目标、fill/fee/businessAt及economic_delivery同事务 | 未可靠建单不撮合，未可靠观察不消费游标；同目标原键重查，不用新fill补未知 |
| T-ECON／T-ACK | Portfolio原application完整经济效果同事务；Trading在独立后续事务核原resultHash记ACK | 不能P锁后首次回取T锁；已存事实的收尾可继续，停止未来历史推进不删除pending交付 |
| T-ROUND／T-CHECKPOINT | Strategy沿A冻结、C完整提交、D一致读；run排他下核边界前全部相关轮、观察／fill/fee、原application及ACK完整，再原子checkpoint＋run指针 | PREPARED不发候选；检查点落后先核原已成事实／原阶段并补交付，不回滚账本重放；缺依赖不发布成功 |
| T-CANCEL／T-TERMINAL（NORMAL） | 先可靠登记控制意图封新物化／领取，在原run一致边界核已可靠事实，保存partial/terminal结果、原控制回执、封旧worker及queue/slot/ref收口 | 同边界顺序沿SIM；单run与整计划分开，计划先封再逐项收口，未明子项保引用。原PREPARED轮先核C：COMMITTED保原结果，证无提交则同scope控制事务保存ABORTED／中断subjects并封迟到C，不为取消计算新候选。既成经济收尾仍允许；不清GTC／预占／尾量伪结清 |

**T-ABNORMAL-TERMINAL（原RUN_CANCEL的显式异常分支）：**按前述实际advisory键排序一次取得异常operation及仍关联的普通取消／终结operation锁，再沿dataset／引用→plan/window→slot→run及必要owner原锁序核查；不能持run锁后补取旧operation锁，发现遗漏则可靠回滚未提交事务并重收集合。原锁后新READ COMMITTED等待相关原事务结束，核准确target、run/control/安全依据及owner事实修订、完整影响与引用键／修订集合仍与确认相符；摘要变化拒旧确认，不由后台更新。

旧执行者停止证明须为原worker协作退出且已完成／join，或原进程确已退出等可检查依据；结合所有run推进、领取、旧回调／收尾和受控接续入口的持久封闭、代次失效及无可迟到提交的原事务，才能证停止与禁推进。只有心跳丢失、租约到期、发出取消／interrupt或generation递增不够。停止／封路可由已有普通取消或受控内部保护形成，GET不能为生成摘要写这些事实；证明不足继续保护，不释放。停止证明失效、还有在途读取或旧原事务未终结时不能假设可收口。

四前提齐全后，**同一可靠提交**保存准确本人确认、终止原因、完整已知／未知摘要与保留责任、不完整结果、run/attempt异常FAILED、executionClosed及封旧代次、原operation成功回执、准确queue资格／slot／可释放自有引用收口；不要求先修复受损经济事实，不伪造轮ABORTED／撤清／application成功凑终态。摘要若分块须全部正文／manifest先完整受保护并在该提交原子发布与回执关联，缺块或保存不可证不得释放，不能分批先放资源后补摘要。COMMIT未知先按原键核整个原子集合，页面不先显示释放，半份结果视损坏保护，不补第二次释放。

资源更新以原归属与revision/generation作CAS：slot只在currentRunId=本run且代次匹配时释放，queue只封本run资格，自有RUN／后台READ引用只释放摘要明确列出且已无执行、在途读取或受控接续需求的准确键。只读GET持有的共享读锁须确已结束；不能替别的读者释放。其他run、READ及仍有未收口子项的PLAN引用保留；单run异常事务不顺带释放PLAN。资金本金／预占／持仓／尾量／订单／成交费用和未核经济对象不清零、不转移，输入正文不删除；槽释放不是经济核清，输入删除仍沿独立确认协议。

普通取消C1未明时，异常C2即使为新本人意图也须关联C1并在上述原锁新RC下核关系：C1已可靠正常终态则拒C2倒改；C1仍可能迟到提交则保持保护；只有证C1未正常完成且旧路径已封时，C2异常提交可将C1的原结果记录为normalCancellationCompleted=false及由C2结束执行资格的关联，保原mode/payload／事实，不改称C1异常成功。双方迟到写／回执均按原修订、代次及终态关联拒绝覆盖；C2重复同键只回原释放结果。

计划级T-PLAN-TERMINAL在原op→dataset→plan及所需子项锁下封原准备／物化入口，核所有子操作／子项终结且无读取／恢复需要，原子保存计划终结状态／回执并释放PLAN引用；覆盖PREPARATION_FAILED、全部非法无执行项、准备中取消和全部run结束，未知仍保引用。单run异常操作KNOWN不等于整计划完成；其他子项未收口或读取／接续仍需要输入时PLAN引用保持。允许可靠异常终态保留经济未核摘要，不以修复其旧账为释放该run资格前提；但计划最终收口必须封全部未物化项／旧准备路径，滚动不完整阻断不解除。失败STAGING的原保存先可靠终结并封迟到写，随后本人可沿原删除流程清已存块并留失败来源墓碑。

排队描述符／计划引用从确认准备即可靠保护输入，恢复扫描使用未结状态索引、稳定高水位和有界分页，不能每次全库装入。一个工作槽初值、64MiB读取块及100描述符／结果页均待测；内容解码／依赖证据还须有界，不把块压缩大小当内存上限。资源不足在可信边界等待，不跳轮或少存证据。已终态保留的GTC责任快照不占历史执行槽；终态封闭可靠前不得释放。

### 13.4 留存与未来数据库验收

input正文可按本人确认删除，目录／manifest／来源／固定条件／全部attempt／正式判断及实际依据／订单成交费用／application与防重身份／控制未决及恢复证据保留。普通日志清理／重启不得影响这些对象；不新增正式结果删除入口。实体依赖的FK和读取查询不能要求已删body才能展示正式事实，不能dataset DELETE CASCADE到run或其他owner。

未来D/I/A按 [BKT-T01～16](../modules/BACKTEST.md#acceptance) 在真实PostgreSQL验证：一对一／复合FK及模拟身份判别、跨run拒绝、同键冲突／重复初始化、每事务提交前／后丢回执与迟到锁、新RC查证、块与manifest发布、引用／删除并发、100项清单完整发布、slot代次旧worker拒写、观察→application→ACK→checkpoint故障、终态与引用释放、删输入后正式证据。新增schema/encoding、约束／索引及读写版本兼容需未来Flyway前向迁移／旧数据兼容验证；不得自动改旧已验收记录或用内存DB代替真实事务结论。R1另执行BKT-T16.a～d的真实／模拟×自动／人工组合、错域／scope／真实引用及原来源冲突约束；R2沿BKT-T14.a～h、T03／T13验证四前提、精确确认、双原键迟到与异常原子终态／限定释放，真实发送／撤单／私有访问／凭据使用全0。全部NOT_EXECUTED。

---

<a id="p303-model"></a>
## 14. P3-03 Shadow 物理映射与事务

**增补 ID：V2-PERSISTENCE-P303｜修订：p303-r01｜状态：CONFIRMED / P3_03_HUMAN_PASS。** 基线 `cf124a2b3ca0273f92763251488ffb5d957c4494`。此前 P1／P2／P3-02 全部正文、修订与验收元数据逐字保持；本节定义 [SHADOW](../modules/SHADOW.md) 的独立场次，不创建第二账本、成交根、真实发撤资格或通用恢复平台。以下是物理设计，未编写或运行 SQL／迁移／数据库测试。

**验收接续：**Human 已接受准确提交 `cf11e7d9f980bcba1c9c33c2103d6c1c309f197e` 上的独立审核 `PASS_WITH_NOTES`，正式批准本增补 p303-r01 的 `P3_03_HUMAN_PASS`，仅限文档设计。本次仅更新验收元数据，物理模型正文与修订不变，SQL／迁移／数据库测试均未执行。文档验收不表示工程 VERIFIED，P3-EXIT 尚未启动。

### 14.1 场次、资格与必要证据

沿原 PostgreSQL、无损 NUMERIC／十进制字符串、原时间单位与微秒、不可变正文／修订及owner私表规则。shadowRunId与businessRunId为同一UUID，只存一个businessRunId主键，API别名不得形成第二标识。`scope=(purpose=SHADOW,businessRunId)`；真实账户列不伪填虚拟账户号。

| 物理对象／所有者 | 主键、字段与必要关系 | 唯一性／检查与读取 |
| --- | --- | --- |
| `shadow.operation` | operationId PK、kind/hashRevision/payloadHash、完整payload／expectedRevisions／target、knowledge/controlState、原result／子操作映射、requestedAt、relatedControlOperationIds | 全局原键唯一，同内容查回、异内容冲突；kind限定START/CONTROL/TERMINATE对应API全名；原target不可变。子键预存且UNIQUE，原run FK可延后同事务绑定；按未结状态和完成时间有界读 |
| `shadow.run` | businessRunId PK、purpose=SHADOW、executionDomain=SIMULATED、startOperationId UNIQUE FK、conditionsRef、strategyScopeId/capitalScopeId各UNIQUE、initializationOperationId UNIQUE、initState、runRevision/controlRevision、autoMode/buyBlocked及原因、runState/availability、executionGeneration、executionAdmissionState、closureRevision/safetyEvidenceRevision、executionClosed、terminalResultRef | start与run双向归属同事务检查；PREPARING可无owner scope，T-INIT完成后两个scope及原初始化回执必须齐全且一对一；ACTIVE须init COMPLETE。终态必须executionClosed＋完整结果／回执，旧终态不可逆，不以UNRESOLVED作领域终态 |
| `shadow.active_slot` | 固定单行PK `slotKey=LOCAL_SHADOW`、currentRunId UNIQUE FK、slotRevision、generation、原占用／释放operationRef | 数据库CHECK只许该常量，槽空闲currentRunId为null；占用、接管、释放均锁本行并CAS旧修订／归属。另在run对executionClosed=false建常量唯一部分索引，防无槽第二活动run；run非终态与槽一致由同事务约束触发器核验 |
| `shadow.run_conditions` | businessRunId PK/FK，确认conditionsHash及完整正文、准确strategyId/versionId/versionNo/contentId/contentRevision/contentHash/checkRevision、model/program/component/precision/filterRevision、实际费率／tick／step／feeUnit、scheduleRevision/anchorAtUs/intervalUs、初始USDT／预算／组、inputPolicy／初始化范围／Market原引用 | 确认条件正文不可变；准备期versionId可待固定且绑定唯一fix子操作／原content；只有一次填实际versionId及其hash核验，T-INIT前须齐全。不得更新条件以修复旧场；固定内容长期保留，不只hash |
| `shadow.control_event` | PK(businessRunId,controlRevision)、operationId FK、action/mode、requestedAt/requestedSeq、acceptedBoundarySeq、effectiveAt/effectiveSeq、前后mode/buyBlocked、完整目标manifest／逐原子操作和未决、resultHash | operation与action目标一致；请求≠生效，逐单结果沿原Trading引用；未核不以完成替代，终态不允许普通旧回执覆盖；按run/revision有界取 |
| `shadow.processing_boundary` | PK(businessRunId,boundarySeq)、kind=INGRESS/SNAPSHOT/CONTROL/GAP/RECOVERY、executionGeneration、receiverEpoch、acceptedSeq/receivedAt/validatedAt、原处理序及knownThrough、实际区间／质量、Market内容／owner证据引用、roundId或controlRevision（适用时） | 边界序在run锁下单调可靠分配；SNAPSHOT唯一(run,roundId)，同scope复合FK到Strategy原round，控制同runFK；每次实际冻结A及封闭／缺口可核，不仅maxCursor。实际使用内容在原owner永久保留，不建全量行情仓库 |
| `shadow.executor_epoch` | PK(businessRunId,generation)、原workerSession/process身份、claimOperationId、运行／退出状态、stopEvidence及完整引用、closureRevision、安全核查修订／原事务终结依据 | 与slot/run代次一致；所有写入口核原代次、executionAdmissionState/closureRevision及executionClosed，失效worker不能续租或借当前代次写。心跳／超时／generation单独不证已停 |
| `shadow.run_result` | PK(businessRunId,resultRevision)、snapshotKind=CURRENT/TERMINAL、实际截止／观察范围／控制时段、conditions引用、Portfolio原快照及估值证据／有效性、Trading责任／Strategy最后可信状态、resultCompleteness/hasUnresolvedFacts/endReason、终止摘要完整正文／manifest | run.terminalResultRef复合FK绑定同run且TERMINAL；终态不可变，其他当前投影以原owner修订读取，不作恢复余额或第二application。摘要大正文分块键(run,resultRevision,ordinal)唯一，manifest/hash／块数完整后才发布 |

slot行在未来迁移可靠创建；缺失、重复／不一致视完整性损坏，不能应用层临时认为空槽。slot与run的约束允许同事务先插run再占slot，在提交时核一致，禁止靠“没有查到行”跳排他；部分索引与槽共同保证双进程／窗口最多一个非封闭场。暂停、停买、停止、准备、恢复待核和终止处理中均executionClosed=false。所有正式证据FK禁止CASCADE删除；不提供删除run／结果入口。

`executionAdmissionState`是独立持久准入状态：OPEN按autoMode／buyBlocked和其他保护处理；正常终止进入DRAINING，禁全部新策略／人工请求但允许已成事实交付及原余量撤核；原终止意图下受控收口可在证旧worker／子操作及原事务结束后原子SEALED、推进closureRevision并保存安全证据，禁止所有观察／A/C／候选／经济交付／控制回调／自动接管。SEALED时executionClosed仍false且占槽，仅允许原结果只读核查和最终准确终态发布；终态事务才设executionClosed=true及释放。常规短断连、资源等待或保存未知不自动SEALED，不能丢弃可恢复场。新普通控制不能逆转SEALED，终态与无效果收口的专用事务按准确原意图核证执行，不以后台换代次绕过。

Strategy原evaluation_attempt/round/evidence/decision/state_change/candidate、Trading原intent/request/order/observation/fill/fee/delivery和Portfolio原经济表仍唯一；run_result只保存原查询快照及引用。control目标和证据依赖用有界manifest／稳定ID读取，不把完整正文藏在临时日志或丢弃后仍报完成。源接收记录为Market证据，原每单模拟观察判定仍在Trading，Shadow边界不维护第二执行判定。

### 14.2 对 P3-02 executionDomain 的合法增量

§13.2“本节SIMULATED必须BACKTEST”描述 P3-02 当批实现范围，既有BACKTEST约束与验收不变。本节从共同物理模型增量加入独立 **SIMULATED＋SHADOW** 分支，替实现层的总判别列出以下完整谓词；不得把旧局部范围硬编码成所有模拟永远只能BACKTEST，也不把SIMULATED放入原sourceKind。

| 合法领域／用途 | 可信运行与身份依据 | 保持／禁止 |
| --- | --- | --- |
| REAL＋原真实用途 | 原账户／环境、原策略／真实运行、原交易所事实身份与原N1/N2/N3约束 | 所有P2真实唯一性、外部原生事实分支不变；禁止引用模拟run/capitalScope或以模拟终止解除真实责任 |
| SIMULATED＋BACKTEST | `backtest.run`原businessRunId及原attempt／scope／capitalScope，沿§13.2 | 原历史钟、fillRoot、sourceKind与原约束完整保留；不强制关联shadow.run／active_slot |
| SIMULATED＋SHADOW | 本节`shadow.run`原businessRunId、固定条件、Strategy scope／Portfolio capitalScope及准入状态／代次上下文 | 原实际接收／处理businessAt；真实account/credential/clientOrderId/交易所orderId/tradeId均空，无真实claim/permit；禁止关联backtest.run或别场 |

原`trading.intent/request/order`及`portfolio.capital_scope`根实体不可变NOT NULL executionDomain保持；purpose与businessRunId完整非空、合法组合CHECK。为落实按用途FK，为这些根增补可空 `backtestRunId/shadowRunId` 判别关联列，精确定义两条独立外键：`(purpose,backtestRunId) → backtest.run(purpose,businessRunId)`、`(purpose,shadowRunId) → shadow.run(purpose,businessRunId)`，两个目标各有对应UNIQUE键。CHECK要求SIMULATED/BACKTEST时backtestRunId非空且等于businessRunId、shadowRunId为空；SIMULATED/SHADOW时shadowRunId非空且等于businessRunId、backtestRunId为空；REAL时两列均空。外键MATCH SIMPLE只跳过不适用的空分支，适用分支由CHECK强制非空，不能以NULL逃逸或同时归两用途。run与owner scope的初始化循环FK可DEFERRABLE INITIALLY DEFERRED，但S-INIT提交时必须完整配对。新增列及约束为未来前向迁移设计，不在本批修改既有数据库或正文。

request→intent、order→request、simulation_order_detail／simulation_observation→原order，以及reservation/application/share/basis到原capital_scope保持非空完整(scope,executionDomain,id)关系；需要的目标UNIQUE键／复合FK沿§13.2扩充SHADOW用途，不减少REAL原身份唯一性。自动来源仍有准确COMMITTED candidate/round/decision/version，人工仍有manualOperation；两来源互斥与UNIQUE(scope,candidateId)／UNIQUE(scope,manualOperationId)保持，错来源不能因域合法而放行。

fill从原order／observation完整关联取得唯一域及用途，fee/fact_revision/delivery沿原fill继承；经济application仍唯一(scope,fillRoot)，sourceRevision／allocationRevision及target−applied不变。Shadow使用原`trading.simulation_order_detail`与`simulation_observation`；fillRoot仍由(scope,simOrderId,observationId)唯一确定，不另造shadow.fill或shadow.cash表。`businessAt`按用途分支：BACKTEST固定历史生效边界保持，SHADOW存原实际合法处理生效时刻＋processingSeq。不同用途不得互用时钟；重复回读／ACK不改值。

后端从可信入口／owner公开接口核完整domain＋purpose＋run引用，模拟参数拒真实身份／私有凭据和跨scope对象；所有模拟写都经过各自run上下文，不回退真实门。未来兼容性验证须分别插入合法REAL、BACKTEST、SHADOW及自动／人工组合，并负测两个模拟引用同时有值／都空／不等run／错purpose、空值逃逸、跨域FK和旧BACKTEST数据读取；旧REAL／BACKTEST正确记录不能因SHADOW扩展失效，真实发撤／私有调用始终0。

### 14.3 锁序、原子边界与实际顺序

SHADOW生效事务先收齐本次原operation、子操作、候选接纳、原application等完整幂等根，映射并去重后按实际advisory键排序取得；继而 **shadow.active_slot（涉资格时）→shadow.run→原Strategy scope/catalog/version/round→Trading request/order/fill/fee/delivery→Portfolio capitalScope/group/cycle/reservation/share/basis/application/risk**。每层稳定ID排序，只取需要的层；需要较前层锁必须可靠回滚未提交工作后重收集合，禁止持后层锁反取run／slot／原操作。纯P1/P2事务和Backtest原锁序不变，Shadow不取历史worker_slot、数据集或REAL_WRITE_INTERLOCK／真实permit。

全链包含Shadow人工薄入口、控制／取消、原事实交付／ACK、轮A/C、内部恢复：由可信运行入口在owner前取得run序列化／代次／准入状态及closureRevision上下文，owner公开服务消费同事务已验证上下文，不反向依赖Shadow私仓、不REQUIRES_NEW躲过fence。不以无锁布尔proof替代原事务核验。旧执行者纯计算可在锁外，提交必须重核当前generation、executionAdmissionState/closureRevision、executionClosed、原控制和不可变条件；SEALED拒业务效果及接管，DRAINING只许已确认范围收尾。正常终态后只读，异常终态亦禁止自动经济补修；之前所有仍可提交的原事务须在终态前排除。

Market源锁、网络等待和大计算在业务写锁之外；取入的不可变内容按实际接收／核验序进入当前run序列。正式A先在锁外同一REPEATABLE READ只读快照（或等价共同快照令牌）经公开API采集执行／经济／Strategy事实与固定Market内容；再按run→Strategy scope取得写锁，核全部源修订、当前接收／处理边界及控制未变，变化则回滚重采，不能拼新旧视图。核合后同事务固定原A及SNAPSHOT boundary，不持业务写锁取Market源锁、网络或大窗口；锁前快照未经此重核不能直接发布。策略纯B计算不阻长事务，C和候选交接仍核原轮／代次。多个合法旧单沿SIM稳定原订单身份顺序；同边界无法证控制先后固定旧合法观察先、控制后，receivedAt本身不排序授权。

| 事务／步骤 | 同一可靠保存边界 | 未明与限制 |
| --- | --- | --- |
| S-REGISTER | 原START操作与完整条件／确认、预存固定与初始化子键、PREPARING run、LOCAL_SHADOW占用及slotRevision | 所有前提锁下重核，竞争另一场409；COMMIT未知先查原operation及槽，不能换run初始化 |
| S-FIX | 独立Strategy子操作，原operation→catalog/draft锁下固定准确SavedContent／原versionNo并保存回执；run准备只记录返回关联 | 不持catalog回取run；终止收口须先锁核该子操作已结束或可靠无效果封闭。成功版本保留，不解冻、发新号或改原内容 |
| S-INIT | 原init键→slot/run→Strategy／Portfolio原锁，核准确固定版本／条件／未终止；同事务创建原Strategy scope/currentVersion、Portfolio独立USDT／组／空仓及初始化回执、run同scope关联／init COMPLETE | 没有第二本金；半边视损坏；PREPARING不发布候选，init成功本身不是已激活，父start仍可PROCESSING |
| S-ACTIVATE／TAKEOVER | slot/run排他核原初始化／活动轮／事实／控制及旧epoch停止／事务封闭；首次ACTIVATE仅PREPARING＋init COMPLETE＋OPEN→ACTIVE并存原start成功回执；普通接管仅ACTIVE＋OPEN保持原mode，登记新epoch／generation／恢复记录；TERMINATING＋DRAINING只接管原终止收尾，保持该状态，SEALED／终态禁接管 | 同场接管不新建run；主动PAUSED／STOPPED／buyBlocked保持。无当前输入可WAITING_INPUT，无资源WAITING_RESOURCE，不能补旧计划点 |
| S-ORDER | 原候选或人工operation→run→必要Strategy scope/catalog/round→Trading→Portfolio；自动来源经Strategy公开能力同锁核原COMMITTED及当前候选／managementState资格，按SIM共同原子集保存request/order/S/首目标/条件及reservation | 没有可靠建单不撮合；不取真实门或真实身份，当前mode／保护再次核验 |
| S-OBS | run序列化核接收／核验／边界／控制，原每单观察判定及前后余量、实际businessAt／序；有成交时同存原fill/fee与delivery待交责任 | 观察游标不先行，原目标重复只查原结果；缺失／失效／迟到单独保留，不因恢复补历史成交 |
| S-ECON／S-ACK | 原run上下文＋Portfolio application及完整经济效果同事务；后续独立run→Trading事务核原application结果hash记ACK | 不在P后层首次回取T锁；APPLIED响应丢失只补原ACK，不产生新delta；终态封闭前核这些原事务 |
| S-ROUND-A／C | A固定原一致输入＋SNAPSHOT boundary；C沿原完整subject、stateChange、候选及COMMITTED原子集，分别核run代次 | HOLD／UNKNOWN同样有边界；PREPARED无候选，原A不因C失败消失；原未知先核C，禁止二次推进 |
| S-CONTROL | 原控制、slot（必要时）／run及owner锁下可靠登记实际拦截／前后模式、accepted/effective边界、完整目标manifest与稳定子键 | 接收≠生效；先拦新请求再有界枚举所有旧责任，停止只撤规定范围。逐子结果可多事务，父未完成仍占槽 |
| S-RESUME | 核原停止／暂停已收口、原轮／事实／固定版本、当前输入及本人准确确认，原子保存恢复效果／回执／控制代次 | 只恢复原场，buyBlocked与其他保护不顺带解除，不重建旧订单／计数／H |
| S-NORMAL-TERMINAL | 收齐所有相关原操作／子键排他→slot/run→owner；核准备与旧执行路径封闭、全部余量／未明请求／费用与应用ACK收口、未卖仓快照及准确结果完整保存（无有效估值明确受限，不伪造估值）；同事务TERMINATED＋executionClosed＋回执＋本槽CAS释放 | 不强平、不清尾量／组；任未知不发布正常终态。COMMIT未知查完整原子集合；不得只见槽空就报告成功 |
| S-START-FAIL | 核原固定／初始化子操作及迟到路径，只有可证未初始化经济／策略运行效果，才能同事务FAILED/START_FAILED_NO_EFFECT、原因／回执、executionClosed及本槽释放 | 成功固定制品保留；已初始化或结果未知不走此分支，沿原场正常／受损终止 |

每个生效提交后回执与效果须可对应；跨步骤可持久处理中，不用一个外层长事务覆盖行情获取和全部收尾。COMMIT结果未知时先取与原写相同排他、等待迟到原事务终结，再以**新READ COMMITTED**核原键／效果／回执；锁前SELECT、旧RR或普通404不能证未执行。查无还须可信原处理已经结束和封迟到原路径的可靠无效果终结，才可解除相应限制；仍在合法排队原请求不能被查询超时取消。

<a id="p303-terminal"></a>
### 14.4 受损异常终态与仅本场资格释放

沿SIMULATION四前提和SHADOW §6.3，在原TERMINATE显式异常模式内完成，不复用backtest业务身份。异常T2及相关普通终止／控制T1、启动／固定／初始化子键必须预先收齐并按原advisory键排序，继而slot→run→必要owner；遗漏前层键先可靠回滚重收。锁后新RC核正常终态、原事务、worker停止、禁止推进与准确影响；旧正常终态不改异常，旧T1仍可迟到提交则保持保护。

停止／封路证据存原epoch及run安全修订，由已登记原终止意图下的普通终止／受控故障收口形成；GET绝不写这些证明。异常提交前须取得真正退出／join或原进程退出及事务终结证明，未具备则423并保留原限制，不以接受不完整代替停止。准备子操作也须终结且封迟到固定／初始化，不能仅关闭主调度器。异常确认前必须已有原run.executionAdmissionState=SEALED和准确closureRevision；所有后续入口拒业务推进／自动接管，仅允许查询与准确终态发布，不从新slot持有人借许可。

完整影响确认绑定target、run/control/slot/generation/closure/safety/owner修订、旧控制集合、已知／未知／损坏对象、完整保留资产和责任、拟释放本槽。PREPARING异常目标另含initState和initializationOperationId；尚未创建或身份未证的scope允许null且附NOT_CREATED_PROVEN／IDENTITY_UNPROVEN与原已知引用，不能伪造FK对象或省未知责任；ACTIVE及可证init COMPLETE仍强制双scope一致。原初始化效果未知不要求先修复经济，但其原事务及迟到路径必须已终结／封闭。后端重算，变化409 IMPACT_CHANGED；本人接受不完整不能代替执行已停或可靠保存。摘要已经变化的拒绝结果可靠保存后，本人才可基于新预览确认新的明确意图并关联原操作；原请求结果仍未知时只核原键，不能自动换键或后台改原确认hash。

满足四前提后，同一事务原子发布：完整终止／未知摘要（分块正文已齐、manifest核合且全部受保护）、固定未卖仓／不完整结果、准确本人确认和原停止／封闭证据、run FAILED/endReason=DAMAGED_ABNORMAL_TERMINATION/executionClosed=true、原T2成功回执、T1等关联结果，以及以currentRunId=本run＋原generation／slotRevision条件释放LOCAL_SHADOW。slotRevision推进，旧generation永久失效；不得释放别场或他用途资源。

T2操作为KNOWN/COMPLETED，结果INCOMPLETE且hasUnresolvedFacts按摘要实际值；T1若未普通完成，记录normalTerminationCompleted=false及T2关联，保原kind/mode/payload／事实。不伪造轮ABORTED、order已撤、application成功或零余额以凑终态。释放只涉及本槽活动资格；Portfolio资金／预占／持仓／成本／尾量／组责任、Trading订单／费用和未核对象原样保留，不转移、不删证据，旧run不自动恢复或补修经济。

COMMIT未知核原T2及整组发布／slot原归属变化，仍未证时展示原资格待核；如果新场已合法取得槽，原T2回读只返回旧release结果，不再对当前槽执行释放。半份摘要、终态缺回执或槽／run不一致均视损坏保护，不补写第二释放。旧执行者迟到、旧控制ACK或原观察投递在任何owner入口都因原run closure被拒，不能影响新场。

### 14.5 留存与工程待验

Shadow原启动／控制、固定版本和模型、正式轮实际输入／决策、观察／成交费／经济应用、原目标与处理边界、未核责任、终态摘要及防重身份可靠保留；两类临时日志、实时缓存和可重建指标不承担恢复权威。输入另存／删除沿Backtest原流程，正式证据不能FK可删正文块后被连带删去；不可重现如实说明。无Shadow正式结果删除、虚拟资金转实盘或新账本入口。

未来D/I/A沿SHD-T01～20验证单行与部分唯一约束、启动全部逐事务失败点、双进程并发、不同用途／来源组合、复合FK空值负例、原businessAt与跨日、每目标一次应用、控制原集合／迟到封闭、四条件缺一／全齐、分块摘要原子发布、原T1/T2竞态、终态旧请求对新槽零影响以及日志清空后的正式恢复；迁移以真实PostgreSQL／Flyway前向兼容验证，禁止用内存DB或文档检查替代。所有 NOT_EXECUTED，原P1/P2/P3-02工程待验继续开放。
