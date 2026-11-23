# QSP V2｜综合验收与七模块整链

文档 ID：`V2-INTEGRATION-ACCEPTANCE-P4`　技术修订：`r01`　状态：`DRAFT / READY_FOR_INDEPENDENT_REVIEW`。

编制依据：`docs/replan@e1645b909c213f60c665f6465ae790665864d945` 上已验收的 P1／P2／P3 规格、[HANDBOOK-PLAN r11](../HANDBOOK-PLAN.md#testing)、[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)、[PLAN-015](../history/DECISIONS.md#plan-015)／[PLAN-016](../history/DECISIONS.md#plan-016)及本次 Human P4 正式授权。当前授权与最终停点见 [STATE](../history/STATE.md)。

<a id="overview"></a>
## 1. 一页概览

本文件同时承接 TEST-STRATEGY 的分层与证据、FAILURE-CASES 的故障覆盖、INTEGRATION-ACCEPTANCE 的整链验收；按 [GOV-009](../history/DECISIONS.md#gov-009) 合并载体，不创建另两份质量文件。旧 SYSTEM／HBP 交付表中的三份质量文档名称按此责任映射读取，不撤销任何测试。这里是未来测试规格，不是测试报告；所有工程案例均为 **`NOT_EXECUTED`**，没有工程 VERIFIED 或 P4 Human PASS。

| 阅读目标 | 去向与边界 |
| --- | --- |
| 接口有没有缺口 | [交接核查](#chain)：逐边核既有权威、提交／恢复及代码依赖，区分新 P4 运维交接与原技术主定义 |
| 怎么验证 | [测试层级与证据](#layers)：规则、公开契约、离散回放、真实 PostgreSQL、API／浏览器、结构、进程压力与另授权账户验证 |
| 原责任是否保留 | [RD／IRR／PLAN](#responsibilities)及[全部固定测试](#inherited-tests)：原编号／原正文不变，逐项或精确同责分组纳入 |
| 整链能证明什么 | [16 个场景](#scenarios)：真实事务连接正式事实、原请求、经济应用、核清与恢复；Mock 只证明其替身边界 |
| 运维怎么验 | [OPERATIONS 未来验收](../architecture/OPERATIONS.md#acceptance)：本机启停、备份、秘密、资源与日志，和本文共用证据，不能当另一套恢复流程 |

<a id="chain"></a>
## 2. 七模块交接核查与原合同保护

业务事实主线为 Market → Strategy → Trading → Portfolio → Account；代码依赖严格使用 [SYSTEM §3](../architecture/SYSTEM.md#modules) 的 15 条边。拓扑先后为 Market／Account → Portfolio → Strategy → Trading → Backtest／Shadow。Account 与 Market 均不导入其他业务模块；Portfolio 不回调 Trading；Strategy 不导入 Trading。返回值、调用方转换后的 owner 公开输入及原回执承接反向事实，不用私有仓储、反射或 common 中转绕过依赖。

| 真实交接 | 原权威、稳定依据与足够性证明 | P4 核查结论与未来证据 |
| --- | --- | --- |
| Market → 正式判断 | [MARKET 规范化](../modules/MARKET.md#normalization)、[MARKET-DECISION 输入／轮](../contracts/MARKET-DECISION.md#round)、[STRATEGY 保存](../modules/STRATEGY.md#persistence)：同 scope／版本／可知截止固定行情、执行及经济依据；全部 subjects、状态变化和候选一致 COMMITTED 后才交付 | 已有公开快照／候选接口足够；原 forming 响应不随墙钟变 CLOSED，缓存不补证。P4-I01／02 核真实保存及资格，未提交候选交付数 0 |
| 候选 → Trading 接纳 → Portfolio 预占 | [TRADING T-ACCEPT](../modules/TRADING.md#dispatch)、[PORTFOLIO 预占](../modules/PORTFOLIO.md#reservation)、[统一锁序](../architecture/PERSISTENCE.md#p202-locks)：Trading 查询 Strategy 已存候选，按原候选唯一接纳，同库事务经公开入口保存 intent／request／reservation／receipt；不得 REQUIRES_NEW 拆开 | 无缺失交接；人工原确认与自动原候选分别合法，争抢同一资金／BTC 仍唯一。P4-I02／03／07 验接纳、预占、原事务未知，不据 202 或页面状态发送 |
| 原请求 → 唯一真实发送 N1 | [TRADING 发送](../modules/TRADING.md#dispatch)、[SECURITY 门](../architecture/SECURITY.md#interlock)及[适配](../architecture/SECURITY.md#adapter)：终生同 inode FileLock、REAL_WRITE_INTERLOCK、原 claim、原调用已知 COMMIT 成功后的一次 OneShotPermit、最终 H；所有锁／limiter 顺序已有定义 | 无新 READY 或 Permit 服务；重启、原 claim 查询、自动解密不领旧 Permit。H 后可能已发责任保留；超时／查无不换 ID、不重发、不无证释放。P4-I07 与 N1-V 证明 |
| 成交／费用 → Portfolio application → Trading ACK | [TRADING 事实](../modules/TRADING.md#facts)保存原 fill／fee 修订与可靠 delivery；[PORTFOLIO application](../modules/PORTFOLIO.md#application)按原根一次原子应用资产／份额／成本／分类／风险及 receipt，修订按 target−applied；Trading 再保存 ACK | 两阶段持久交付已完整；应用成功而 ACK 丢失只查原 application／重交同键，新增差额 0。IOC 确定未用预算与 GTC 有效余量分别按原规则处理，不复制成本算法。P4-I04／05／08 |
| Account 外部观察 → 归并／应用 → 业务核清 N3 | [ACCOUNT 覆盖](../modules/ACCOUNT.md#coverage)的 T-PAGE 保存内容、C／G、pending；Trading 拉取后走唯一事实与经济链，再交回 receipt。[对照](../modules/ACCOUNT.md#comparison)由 Trading 同 RR 取得 T／P 公开快照，转 Account 自有 DTO，原头及依赖复核后发布 | 已有唯一有界核对足够；可靠读存 STORED 不等于业务 RECONCILED，后页成功不填前页缺口，余额相同不证费用或外部边界。Account 不改 Portfolio 账。P4-I06／08，N3-V 与 N4 |
| 停止／崩溃／旧执行者 → 原责任恢复 | [RECOVERY 原操作](../architecture/RECOVERY.md#operations)、[正式轮](../architecture/RECOVERY.md#rounds)、[P2](../architecture/RECOVERY.md#p202-recovery)、[账户](../architecture/RECOVERY.md#p203-recovery)：同原排他、等待旧事务退出、锁后新 READ COMMITTED 核原结果；原待交事实继续，不以 404／旧快照证明无效果 | 原算法足够；实时旧轮和 Backtest 历史轮按各自合同恢复，不能统一为补跑。正常关闭保存原模式，浏览器关闭不停止后台；灾后真实发／撤皆 0，恢复仍须完整依据与本人原入口确认。P4-I06～08／14 |
| Backtest／Shadow → 唯一模拟能力 | [SIMULATION 模型／身份](../contracts/SIMULATION.md#model)、[保存](../contracts/SIMULATION.md#persistence)、[P302](../architecture/PERSISTENCE.md#p302-model)／[P303](../architecture/PERSISTENCE.md#p303-model)：Trading 唯一模拟执行，Portfolio 唯一经济应用；两个模块仅组织历史／实时可知时钟与本用途控制 | executionDomain=REAL／SIMULATED；purpose／businessRunId 表用途和运行；原 sourceKind=AUTO_BUY／AUTO_EXIT／MANUAL_EXIT 表意图来源，外部事实 origin 另属原合同。三者不可互代。P4-I09～12 验 scope／资金／订单／计数／峰值隔离和四类真实出口 0 |
| 模拟异常终止／资源 | [BACKTEST 原取消](../modules/BACKTEST.md#abnormal-termination)、[SHADOW 原终止](../modules/SHADOW.md#abnormal-termination)及[固定版本](../modules/SHADOW.md#fixed-version)：本人准确确认接受不完整／未核限制，旧执行者确已停止且原运行不能再推进，完整终止／未知摘要与终态可靠保存后才有限释放；经济未知不因释放被清除 | Backtest 历史一槽及有界队列；Shadow 唯一活动资格且不占历史槽，暂停／停止仍占名额。异常路径不适用于真实资金。P4-I11／15；运维资源交接由新 OPERATIONS 承接 |

`common` 只持无业务主权的基础值类型；`infra` 只持技术接线／传输／有界观察，不导入业务 API、不裁定交易许可／核清／恢复。没有第八模块、第二账本、第二模拟引擎、第二核对流程或通用编排平台。

### 2.1 六份既有架构为何保持 Blob

| 文件与准确依据 | 原合同已足够的部分／本批落点 |
| --- | --- |
| [SYSTEM](../architecture/SYSTEM.md#modules)／[验收](../architecture/SYSTEM.md#acceptance) | 七模块矩阵、公开边界、单进程与权威已完整；本节给交接证明，P4-I16 给结构负例，无需新增依赖 |
| [API 基础](../architecture/API.md#states)及[P202](../architecture/API.md#p202-api)／[P203](../architecture/API.md#p203-api)／[P302](../architecture/API.md#p302-api)／[P303](../architecture/API.md#p303-api) | 各 owner 查询、原操作、修订、限制／未知和 SSE 已足够，运维复用已有只读查询；不新增聚合后端、强制解锁命令或运维数据库 |
| [FRONTEND 反馈](../architecture/FRONTEND.md#feedback)及[P202](../architecture/FRONTEND.md#p202-frontend)／[P203](../architecture/FRONTEND.md#p203-frontend)／[P302](../architecture/FRONTEND.md#p302-frontend)／[P303](../architecture/FRONTEND.md#p303-frontend) | 原页已区分受理、提交、成交、应用、核清和许可；准确影响预览／确认及原 ID 查结果足够；OPERATIONS 仅给诊断阅读顺序 |
| [PERSISTENCE 生命周期](../architecture/PERSISTENCE.md#lifecycle)及[P202 事务](../architecture/PERSISTENCE.md#p202-transactions)／[P203](../architecture/PERSISTENCE.md#p203-transactions)／[P302](../architecture/PERSISTENCE.md#p302-model)／[P303](../architecture/PERSISTENCE.md#p303-model) | 原子性、交付、引用与保存责任齐全；原文留给 OPERATIONS 的一致备份集合与失败检查在[备份章节](../architecture/OPERATIONS.md#backup)落实，不另设事务／账本 |
| [RECOVERY 验证](../architecture/RECOVERY.md#verification)及[P202](../architecture/RECOVERY.md#p202-recovery)／[P203](../architecture/RECOVERY.md#p203-recovery)／[P302](../architecture/RECOVERY.md#p302-recovery)／[P303](../architecture/RECOVERY.md#p303-recovery) | 原操作、原运行保护与灾后边界已完整；P4 补可重复运维／整链夹具，不重设计恢复算法 |
| [SECURITY r02](../architecture/SECURITY.md#secrets)／[生命周期](../architecture/SECURITY.md#lifecycle) | 同机 AES-256-GCM、自动解锁、随机 nonce、安全路径及真实许可交接已完整；运维按原合同处理敏感备份、诊断和故障，不引入新秘密方案 |

本次文档核查未发现必须改变已验收合同的阻断。六份原架构、七份模块、四份共同合同均保持原 Blob；不是以“不改文件”代替测试。旧导航的三质量路径及阶段措辞是非阻断历史差异，由本文件及 README r28 解释承接；白名单外文件不改。N1-V／N2-V／N2-C／N3-V／SEC-V／N4、P1 工程待验和原非阻断意见仍开放；实测若暴露需改变风险、结果、使用限制或原决定的冲突，记录原条款及最小建议，不能由测试实现静默改合同。

<a id="layers"></a>
## 3. 测试层级与证据边界

以下简称仅用于本规格映射，不重编号原 RD／IRR。原模块的 U／I／D／A／E／R 按其页内定义读取；本表的 E 合并 API 与浏览器层，A 为架构层，D 为真实 PostgreSQL 层，不能仅靠字母宣称已执行。

| 层级 | 对象、故障与必须保存的未来证据 |
| --- | --- |
| U 规则单元 | 精确十进制、三态、成本分配、模拟观察与时序；固定输入、预期／实值、边界／负例及规则修订，禁止浮点显示值回流经济计算 |
| I 模块公开契约 | 通过 owner API 串联真实模块，稳定身份、作用域、幂等及禁止返回；记录调用／回执与提交后 owner 查询。另以离散时钟、历史行情与实际接收／校验时间回放，保存输入内容及顺序；不能手工拼下游 DTO 冒充整链 |
| D PostgreSQL 事务／并发／崩溃 | 真实 PostgreSQL／Testcontainers、迁移与 jOOQ 一致性、NUMERIC、唯一键／FK、锁序／隔离、提交前后丢回执、旧事务迟到；保存版本、连接／事务轨迹、重启后原键查询与不变量。H2／Mock 不能替代 |
| E API／浏览器整链 | REST 原操作、预览／确认／冲突、SSE 断线及权威重取、慢页面、多标签、会话／CSRF；保存脱敏请求响应、准确 scope／revision 和截图／断言。浏览器操作成功不等于经济或交易已完成 |
| A 架构与出口负向依赖 | Spring Modulith／ArchUnit 检查七模块、15 边、命名接口、私仓、common／infra／根装配；加入故意反向依赖和模拟导入真实出口的反例，记录预期失败及生产图；不能只排除技术包后统计模块数 |
| R 本机进程／资源／文件恢复 | 冷启动、暂停旧进程、多实例、真实 FileLock、文件权限／断电边界、磁盘满、备份恢复、慢 I/O／CPU／内存、控制延迟和正式证据增长；保存准确 OS／FS／JDK／硬件与负载、测量时序、恢复后事实。阈值未实测不宣称达标 |
| X 真实私有账户／交易所能力 | 未来另获准确账户／环境、动作和范围授权才执行；N4 的权限／费用／过滤器／ONLY_NEW／STP／历史覆盖各自存来源与观察时间。只读授权不含试单／试撤，离线替身与公开样本不升级为真实账户验证 |

每次未来执行证据至少含：准确代码／规格版本、原测试 ID（及子场景）、环境与依赖版本、fixture 内容／hash及可重放取得方式、scope／原操作／原请求／fillRoot／application／revision、注入点及先后、预期与实值、禁止结果计数、失败原因与未覆盖范围。正式依据须可按 owner 查询，不以临时日志证明提交；全部导出脱敏，不含 Key／Secret／master.key／签名。没有真实数据夹具本体不能只凭历史 hash 声称已回放。

当前仅进行了文档与 Git 静态核查，以下全部测试和上表工程层级均 **NOT_EXECUTED**。未来出现失败，先分类是夹具／环境不满足还是实现违反合同，保留最小可复现证据；不能删除负例、降低期望、把 UNKNOWN 改成功或以“文档 PASS”关闭工程待验。

<a id="responsibilities"></a>
## 4. RD／IRR／PLAN 与开放工程责任

以下每项均为 **NOT_EXECUTED**。原输入和全部子分支同时引用 READINESS 同编号及所列正式主责；不因本表短写而减少原测试。原 IRR-009 只是历史 DOC_CLEANUP，不增列为第九组工程风险。U／I 中的时序测试必须使用离散时钟和行情回放；R 包括文件、备份和操作系统故障。

### 4.1 RD-01～15

| 原编号及原文 | 主责规格／关联模块 | 层级 | 故障、必须证明／禁止结果 | 未来专项证据 |
| --- | --- | --- | --- | --- |
| [RD-01](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-01) | [Strategy](../modules/STRATEGY.md#verification)、[行情判断](../contracts/MARKET-DECISION.md#verification)；Market／Strategy | U/I/D | 完成10/12/14/16/18、形成20→14、完成及重复；SMA3=16／SMA5=14及原 EMA 向量准确，完成推进一次；禁临时态递推或外借预热 | 实际输入、形成／完成身份、状态前后及正式轮 |
| [RD-02](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-02) | [Strategy](../modules/STRATEGY.md#verification)、[行情判断](../contracts/MARKET-DECISION.md#verification)；Market／Strategy | U/I/D | 正确前根100，当前101/100/99；删前根只留更早99则 UNKNOWN/MISSING_ADJACENT；禁跨缺口或本根 open 替代 | 相邻区间、来源、三态及原因 |
| [RD-03](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-03) | [Market](../modules/MARKET.md#verification)、[Strategy](../modules/STRATEGY.md#verification)；两模块及两模拟 | U/I/D | 80/100、10/20得90/120=75%；重复、未来秒、零分母／缺分子；禁平均65%、重复累计或偷未来 | 前缀版本、去重键、可知截止、原值 |
| [RD-04](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-04) | [Strategy](../modules/STRATEGY.md#verification)；Strategy／Trading／Portfolio | U/I/D | T60 上下界、嵌套必选未知、共同保护未知；三态按原向量；禁未知权重重归一化或 OR 绕共同限制 | 组合树、权重、原因和候选数 |
| [RD-05](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-05) | [Strategy](../modules/STRATEGY.md#verification)、[正式轮](../contracts/MARKET-DECISION.md#round)；Strategy／Trading／Portfolio | I/D/E | 两旧份额 A/B、轮初1000、轮中新回500、C各写点及 ACK 故障；全体判断原子且最多一 BUY；禁半组、查无重发、同轮新回款复买 | 持久 Fill→Portfolio→Strategy 快照→完整 C→原 candidate 接纳与唯一约束 |
| [RD-06](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-06) | [Trading](../modules/TRADING.md#verification)、[Portfolio](../modules/PORTFOLIO.md#verification)；Trading／Portfolio／Strategy | U/I/D；实际能力 X | 预算1000、0.002 BTC／quote200／BTC费0.000002；净0.001998、成本200、首次计数1；未用800只释确定责任；禁补买、重复扣费或释放整组 | 原请求、fill／fee／application、资产、成本、计数、余量与组 |
| [RD-07](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-07) | [Trading RD-07-a～f](../modules/TRADING.md#verification)、[N1](../contracts/ORDER-ECONOMICS.md#dispatch)；Trading／Portfolio／Account | I/D/R；实际能力 X | H前后、旧 worker／控制竞争、claim COMMIT 未知；未发支0、已发支总1且恢复新增0；禁换ID、查无释放或无证重送 | claim／Permit／FileLock／H、传输计数、预占、原查询及锁后新视图 |
| [RD-08](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-08) | [Account](../modules/ACCOUNT.md#verification)、[账户合同](../contracts/ACCOUNT-RECONCILIATION.md#verification)；Account／Trading／Portfolio | I/D/R | F2→重叠P1→P2失败/P3存→重启补P2→补F1费；各交接故障；C/G与核清分开，最终 V=完整有序 V*、每 fill 一次；禁余额配平或跳页，原例无金额不另造金额替代 | 页原文、C/G、pending、receipt、原根、最终精确向量 |
| [RD-09](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-09) | [Trading](../modules/TRADING.md#verification)、[Portfolio](../modules/PORTFOLIO.md#verification)；Trading／Portfolio／Account | I/D/E | 0.01全占、预览0.008、撤中成0.004后余0.006；旧发送0、未知占用保留；禁双占、静默缩量或撤请求当撤成 | 原预览／确认、预占、撤单、fill、新 revision 及 API 冲突 |
| [RD-10](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-10) | [Portfolio](../modules/PORTFOLIO.md#verification)；Portfolio／Trading | U/I/D/E | 两成本500、净550/450，逐条／合批／逆到／重复；P950/L50/R0/cash1000且预算1000拒绝；禁按批次净额重分类或复投 | 原成本分配、经济顺序、应用及准确四量 |
| [RD-11](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-11) | [Portfolio](../modules/PORTFOLIO.md#verification)、[Account N2-C](../modules/ACCOUNT.md#pending)；Portfolio／Trading／Account | U/I/D/E | 原A/B/C全部补费更正：A净1090→1095差+5；B差P100/L10/R110/cash110；C差P50/L−50/R−50/cash0；重复0；禁换 root 或重放整笔 | 原目标／前序、成本闭包、差额、ACK及旧准入失效 |
| [RD-12](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-12) | [Account](../modules/ACCOUNT.md#verification)、[恢复](../architecture/RECOVERY.md#p203-recovery)；四真实链 owner | I/D/E/R | Z/P及可信峰值、ONLY_NEW失败、重启、缺授权旧备份；新自动0、P保留、Z不降级，灾后 send/cancel0；禁重初始化、补停机峰值或自动许可 | 原来源、可靠状态、控制／锁、恢复摘要及出口计数 |
| [RD-13](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-13) | [SIM-01～14、30](../contracts/SIMULATION.md#acceptance)、[Backtest](../modules/BACKTEST.md#acceptance)、[Shadow](../modules/SHADOW.md#acceptance)；Market／Strategy／Trading／Portfolio／Backtest／Shadow | U/I/D/E | 首目标[16,17)、17.150合法与17.250封闭；零成交／缺行／暂停／取消原支全保留；禁真实部分撮合模型、旧价、500ms或迟到倒插 | 固定计划、实际接收核验、观察／控制序、fill业务时刻与日桶 |
| [RD-14](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-14) | [Backtest T06～11](../modules/BACKTEST.md#acceptance)、[SIM-25](../contracts/SIMULATION.md#acceptance)；Backtest／Strategy／Trading／Portfolio | U/I/D/E/A | 候选／窗口独立、调度不变，900/1050两窗合计−2.5%；失败／无交易保留；禁可变共享、复利或藏失败 | 全候选/attempt、逐轮对照、独立本金、完整性及汇总分母 |
| [RD-15](../history/workspace/planning/IMPLEMENTATION-READINESS.md#rd-15) | [BKT-T01/T03](../modules/BACKTEST.md#acceptance)、[SIM-26](../contracts/SIMULATION.md#acceptance)、[SHD-T19](../modules/SHADOW.md#acceptance)；Backtest／Market及证据 owner | I/D/E/R | 活动引用阻删、删除 ACK 未知；正文删后标不能精确复现、正式证据仍在；禁盲重删、级联删依据或缺输入假恢复 | 原 operation／ref／锁／墓碑与各 owner 正式记录全文 |

### 4.2 IRR 与 PLAN 补充

每行在原测试上增加交接证据，状态逐项 **NOT_EXECUTED**；原 IRR 定义完整保留于 [READINESS 风险表](../history/workspace/planning/IMPLEMENTATION-READINESS.md)与 [HBP 附录B](../HANDBOOK-PLAN.md#testing)。

| 原编号 | 主责／关联模块、层级 | 故障、必须／禁止与证据 |
| --- | --- | --- |
| IRR-001 | [Market](../modules/MARKET.md#verification)、[行情判断](../contracts/MARKET-DECISION.md#verification)；Market／Strategy／两模拟，U/I/D | P01～P08来源样本、ms/us、零秒／首成交、重复乱序／删行；保样本来源、归一值和覆盖；禁假完成、carry价作新成交，历史公开样本不等于未来适配已验 |
| IRR-002 | [Trading N1](../modules/TRADING.md#dispatch)、[Portfolio预占](../modules/PORTFOLIO.md#reservation)；Trading／Strategy／Portfolio／Account，I/D/R | RD-05～09逐持久／H边界、控制和资金竞争；证明原请求全链、一次预占及出口数；禁未知再发／双占 |
| IRR-003 | [Portfolio](../modules/PORTFOLIO.md#verification)、[Trading事实](../modules/TRADING.md#facts)；Portfolio／Trading／Account，U/I/D/E | RD-06/08/10/11及所有 P202-P 精确夹具；数量金额／成本闭包／差额守恒证据；禁显示舍入放行、重复现金或缺费当0 |
| IRR-004 | [Security适配](../architecture/SECURITY.md#adapter)、[Trading](../modules/TRADING.md#orders)、[Account](../modules/ACCOUNT.md#binding)；Trading／Account／Market，U/I/D/R/X | filters、实际权限／费、ONLY_NEW／STP、时钟与等待；能力版本及拒绝证据；禁能力未证放行或条件失败降级，账户验证另授权 |
| IRR-005 | [Account](../modules/ACCOUNT.md#verification)、[账户合同](../contracts/ACCOUNT-RECONCILIATION.md#verification)、[恢复](../architecture/RECOVERY.md#p203-recovery)；Account牵头各owner，I/D/E/R/X | 分页、C/G、非原子比较、ACK、旧备份；保存来源／覆盖／V*，禁游标等核清或余额配平 |
| IRR-006 | [共同模拟](../contracts/SIMULATION.md#acceptance)、[Backtest](../modules/BACKTEST.md#acceptance)、[Shadow](../modules/SHADOW.md#acceptance)；Trading模拟及两编排，U/I/D/E | RD-13全部控制／迟到，固定历史钟和原实时生效分开；存顺序与未知；禁未来泄漏、补离线成交 |
| IRR-007 | [Backtest](../modules/BACKTEST.md#acceptance)、[Strategy](../modules/STRATEGY.md#persistence)、[持久化](../architecture/PERSISTENCE.md#lifecycle)；各证据owner，I/D/E/R | RD-14/15、共享输入／删除／保存未知；实际内容／引用及正式全文可读；禁缓存指针冒充证据或删输入连删经济事实 |
| IRR-008 | [运维](../architecture/OPERATIONS.md#resources)、[BKT-T15](../modules/BACKTEST.md#acceptance)、[SHD-T17](../modules/SHADOW.md#acceptance)；Backtest／Market／Trading／Shadow，I/D/E/R | 一历史槽、64MiB块等初值、大任务／慢盘／慢前端；测控制延迟、CPU／内存／I/O／磁盘／队列／证据增长；先限历史负载，禁跳轮／少存假连续，阈值待验 |
| L15-01 | [Strategy](../modules/STRATEGY.md#verification)、[Frontend](../architecture/FRONTEND.md#verification)、[运维](../architecture/OPERATIONS.md#evidence)；Strategy／前端，I/E/R | 默认关、最新合法轮、约200行完整块、关页释放；订阅／文本内存／正式行数证明，禁重算或漏正式判断 |
| L15-02 | [PLAN-015](../history/DECISIONS.md#plan-015)、[Trading P202-T-P1](../modules/TRADING.md#verification)、[运维](../architecture/OPERATIONS.md#evidence)；关键事件owner／前端，I/E/R | 约8MiB全进程缓存、合并与慢前端；测对象全部开销、分类、积压及关键处理；禁不同订单／fill／经济结果误并或阻塞交易 |
| L15-03 | [SEC-08](../architecture/SECURITY.md#verification)、[持久化](../architecture/PERSISTENCE.md#lifecycle)、[恢复](../architecture/RECOVERY.md#verification)；全部owner，I/D/E/R | 重启清两类临时日志，正式／未决仍在，泄漏0；原普通独立已结束摘要期限及无引用等条件不变，禁统一套新清理周期 |
| L16-01 | [Strategy](../modules/STRATEGY.md#verification)、[交易经济](../contracts/ORDER-ECONOMICS.md#economics)；Strategy／Trading／Portfolio，U/I/D/E | 固定／浮动二选一，原门槛、峰值、部分份额basis和保护价；原向量／拒绝证据；禁自定义卖出组或缺证缩放 |
| L16-02 | [SHD-T02/T11/T13/T14](../modules/SHADOW.md#acceptance)、[SIM-22/29](../contracts/SIMULATION.md#acceptance)；Shadow及各模拟owner，I/D/E/R | 暂停／停止／重启仍V1，换场明确新建；四前提异常与旧未知保留；禁热切、继承资金／峰值／计数或旧回调污染 |
| L16-03 | [Strategy比较](../modules/STRATEGY.md#versions)、[API](../architecture/API.md#verification)、[Frontend](../architecture/FRONTEND.md#verification)；Strategy／前端，U/I/E | 两合法已存版本、跨策略及语义排序；保比较结果／版本头、业务写0；禁比较即应用或按JSON排列误报 |
| L16-04 | [P202-T-UI](../modules/TRADING.md#verification)、[Portfolio](../modules/PORTFOLIO.md#verification)、[Frontend](../architecture/FRONTEND.md#p202-frontend)；Trading／Portfolio，I/D/E | 真实IOC部分／待费／GTC余量并列，fill/root独立；摘要与原明细证据；禁订单完成冒充经济已清或合并结算单位 |
| L16-05 | [BKT-T06/T16及a～d](../modules/BACKTEST.md#acceptance)、[SIM-25/28](../contracts/SIMULATION.md#acceptance)、[SHD-T16/18](../modules/SHADOW.md#acceptance)；两模拟及owner，U/I/D/E/A | 单次／参数／滚动／Shadow共用原模型与一次经济链；执行域／来源分开，跨域拒绝；调用／FK／出口0证明；禁第二引擎或账本 |

### 4.3 P1／P2 已有工程待验

| 开放责任 | 主责／关联、层级 | 必须证明、禁止结果及证据 |
| --- | --- | --- |
| N1-V | [Trading](../modules/TRADING.md#verification)、[Security门](../architecture/SECURITY.md#interlock)；Trading／Account，D/R/I | 同inode排他、唯一执行者、H前后与一次Permit、HTTP／代理禁重送；双JVM与确定闸点／传输计数；禁仅心跳／租约证明死亡 |
| N2-V | [Portfolio](../modules/PORTFOLIO.md#verification)、[P202事务](../architecture/PERSISTENCE.md#p202-transactions)；Portfolio／Trading，U/D/I | ExactRatio／BigDecimal／NUMERIC、分配／成本闭包／COMMIT未知；准确数值和全事务证据，禁浮点容差掩盖或重复应用 |
| N2-C | [Account毛额待核](../modules/ACCOUNT.md#pending)、[API](../architecture/API.md#p203-api)、[Frontend](../architecture/FRONTEND.md#p203-frontend)；Account／Portfolio／Trading，U/I/D/E | grossObserved、knownAppliedComponents、known/final masks、unknownFeeLiability、pendingClassification、netAssetFinal分列；1100待费不增可分配现金；禁未知填0或毛净混同；原DTO／应用／页面证明 |
| N3-V | [Account](../modules/ACCOUNT.md#verification)、[账户合同](../contracts/ACCOUNT-RECONCILIATION.md#verification)；Account牵头，I/D/R | 1001同桶、C/G、唯一有界work、比较／发布／消费竞态、pending发现与恢复；分页／真实DB证据；禁第二核对器或全账户假READY |
| SEC-V | [Security r02](../architecture/SECURITY.md#verification)；Account及技术秘密能力，U/I/D/E/R | AES-256-GCM、随机新96位nonce、AAD、权限／可信路径、文件／目录持久化、文件-DB接续、自动解锁／会话／泄漏；平台向量和故障证据；禁旧Keyring依赖、永久nonce台账或解锁等许可 |
| N4 | [Security能力](../architecture/SECURITY.md#capabilities)、[Account](../modules/ACCOUNT.md#verification)、[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)；Trading／Account，X | 准确UID／环境／权限、实际费用及第三资产、filters、ONLY_NEW、STP、历史覆盖；精确授权及真实来源证据；私有只读不证明真实交易，本批未执行 |
| P1工程待验 | [SYSTEM](../architecture/SYSTEM.md#acceptance)、[DB-10](../architecture/PERSISTENCE.md#verification)、[Market](../modules/MARKET.md#verification)、[Frontend](../architecture/FRONTEND.md#verification)；七模块及跨层，A/D/I/E/R | Java／Spring／Modulith／jOOQ／Flyway、Vue／Node兼容与重复构建、Redis必要性、迁移／生成、预算／冷启动／限制未持久断电、SSE／低频恢复／显示；保依赖和真实运行证据，禁文档自检冒充通过 |

以上逐项 **NOT_EXECUTED**。既有非阻断意见仍保留：安装／存储身份优先复用必要非秘密元数据，重启和恢复稳定性待验；外部覆盖、第三资产费用、归属或分类缺证保持原准确范围限制；账户证据新鲜度、核对预算及个人本机环境实际可用性须测量。不能把这些开放责任标为已解决，也不把尚无新证据的能力风险虚构为本批合同阻断。

<a id="inherited-tests"></a>
## 5. 全部原固定测试的逐项承接

“原表逐项纳入”是规范性引用：下面指定编号或精确范围内**每一行**的原输入、步骤、故障分支、必须结果、禁止结果及原层级全部继续有效；无编号项沿原行标题识别，不新增伪编号。原表已有证据逐项继承，缺少独立证据列时按下表补足。分组只减少排版，不合并测试，不能以一例成功代表全组；未来每个原测试及子分支均须独立结果。当前每项 **NOT_EXECUTED**。

### 5.1 P1／P2 及跨层原验收

| 原规格与完整原项 | 责任模块／未来层级 | 逐项证据补充（原故障、必须／禁止全文继承） |
| --- | --- | --- |
| [Market §7](../modules/MARKET.md#verification)：R2独立历史／RUN隔离／唯一另存；IRR-001单位／零成交／前导零秒；完成契约；RD-03前缀；公开样本固定值；顺序／冲突；R3普通GET／429／418／并发等待／控制存储／WS资源；陈旧边界；RD-13输入；缓存与证据；另存交接，全部20行 | Market主责，Strategy／Backtest接入；U/I/D/E/R | 每行 source/query/selection/区间、实际字段、预算／控制revision、请求数，正式依据全文及另存回执；3秒与预算仅按原用途验证 |
| [Strategy §10](../modules/STRATEGY.md#verification)：R1名称／历史／编号内容修订／原操作恢复；RD-01两行及RD-02～04；六机会端点、次数与自身占位、双参考／附近、L16-01固定／浮动、份额转换；RD-05顺序／原子性／并发未知／接收重投；登记迟到、恢复状态、L16-03、L15-01/03、L16-02/05，全部24行 | Strategy主责，Market／Portfolio／Trading；U/I/D/E/A | 原 operation/version、码点／唯一约束、算法精确值、全部 subjects／峰值／basis、迟到拒写、订阅／业务写数；持久 Fill 纵向链与负依赖另保留 |
| [MARKET-DECISION §5](../contracts/MARKET-DECISION.md#verification)：R2两项、RD-01～05、RD-13输入、IRR-001，全部9行 | Market／Strategy、Trading接纳；U/I/D/E | 同一可信边界、合法前缀、全轮 C、原候选关联；各模块单测不能代替交接 |
| [Trading §7](../modules/TRADING.md#verification)：RD-06；RD-07-a/b/c/d/e/f；RD-09、RD-08、RD-10/11、RD-12；P202-T-UI、P202-T-P1，全部原行／子支 | Trading主责，Portfolio／Account／Strategy；U/I/D/E/R/A | 原I1/Q1/Rsv1、claim/H、唯一传输、取消／费用／delivery/ACK；UI摘要及比较／日志零副作用；RD07六支分别记录 |
| [Portfolio §9](../modules/PORTFOLIO.md#verification)：RD-06/09/10、RD-11-A/B/C；P202-P-FRACTION、P202-P-LINEAGE、P202-P-ALLOCATION、P202-P-THIRD、P202-P-NAV、P202-P-DAY、P202-P-CAPITAL；RD-08/12及IRR-005、P202-P-P1，全部原行／子支 | Portfolio主责，Trading／Account／Strategy；U/I/D/E/A | 精确1/3、单位余数、原根差额／成本闭包、第三资产未知、现金流中性回撤20%、上海跨日、资本并发、P1投影不放行；各资产／本金／盈利／损益／计数／basis分别断言 |
| [ORDER-ECONOMICS §9](../contracts/ORDER-ECONOMICS.md#verification)：RD-05前置、RD-06～12、IRR-004补充和PLAN补充，原联合表及其全部固定段 | Strategy／Trading／Portfolio／Account；U/I/D/E/R/X | 判断→意图→预占→订单/fill/fee→application→核清完整关联；原数值和影响范围不因整合改变 |
| [Account §11](../modules/ACCOUNT.md#verification)：RD-08七步及每步提交前／提交后丢回执／旧事务持锁／重复四支；RD-12 Z/P及灾后、RD-07、RD-09、RD-11/N2-C、第三币费用、满桶／中间G、外部非原子／本地竞态、locked去重／本笔桥接、绑定／归属／范围、预算／源等待，全部原行 | Account主责，Trading／Portfolio／Strategy；U/I/D/E/R，实际能力X | R8/P1/P2/P3、F1/F2、C/G/pending/receipt/V*；1001同桶收全或SATURATED_BUCKET，8页／12请求／30秒预算及2次重取，原token和H拒绝；不捏造RD08金额 |
| [ACCOUNT-RECONCILIATION §7](../contracts/ACCOUNT-RECONCILIATION.md#verification)：RD-08全序列；IRR-005非原子比较、同毫秒分页、跨账户／品种同tradeId和receivedAt变化、free0.004+locked0.006=0.01BTC与成本1000、BTC短缺／无关差异、外部活动归属、RD12 Z/P灾后；IRR-002/003/004及日志衔接全部保留 | Account牵头，Trading／Portfolio／Strategy；I/D/E/R/X | 页／覆盖／缺口、非原子桥、差异范围、经济回执、灾后发撤0、未核与已知分量并列 |
| [API §9](../architecture/API.md#verification)：API-01～10、P103-R1-API、P103-R2-API | Market／Strategy及接入owner；I/D/E | 请求响应、语义错误、数值／时间／版本、GET/SSE业务写0，有界操作观察与恢复／显示预算独立 |
| [FRONTEND §8](../architecture/FRONTEND.md#verification)：UI-01～10、P103-R1-UI、P103-R2-01～08 | Market／Strategy及前端；I/E/R | 原8个探测时间向量逐项、单在途／300秒≤5探测、显示到期／即时保护、订阅释放、原操作60秒／5次不续轮、旧回执不覆盖输入／版本 |
| [PERSISTENCE §7](../architecture/PERSISTENCE.md#verification)：DB-01～10 | Market／Strategy及owner；D/I/A | 唯一／FK／锁序／新RC／COMMIT未知、全subjects、source控制revision、跨scope负例、迁移／生成与正式内容 |
| [RECOVERY §7](../architecture/RECOVERY.md#matrix)：RC-01～12、后接联合检查、P103-R1-01～06 | Market／Strategy及owner；I/D/E/R | 原操作／轮／控制代次、原锁／迟到、完整证据、GET不唤醒恢复、查无不终结、合法内部核回、页面有限自动恢复 |
| [SYSTEM §7](../architecture/SYSTEM.md#acceptance)：全部12行约束 | 七模块及common/infra；A/I/D/E/R | 每条负例、生产依赖图、PG纵向链、恢复／出口／资源、干净构建和故障分类；结构不替代行为 |
| [API P202](../architecture/API.md#p202-api)／[P203](../architecture/API.md#p203-api)、[前端 P202](../architecture/FRONTEND.md#p202-frontend)／[P203](../architecture/FRONTEND.md#p203-frontend)、[持久化 P202](../architecture/PERSISTENCE.md#p202-transactions)／[P203](../architecture/PERSISTENCE.md#p203-transactions)、[恢复 P202](../architecture/RECOVERY.md#p202-recovery)／[P203](../architecture/RECOVERY.md#p203-recovery)：全部固定验收／故障矩阵 | Trading／Portfolio／Account／Strategy及秘密能力；U/I/D/E/R | RD06～12、毛净DTO、5%阈值等号、准确批撤、K1/K2文件-DB交接、原请求／灾后恢复，各原故障点分别保留 |
| [API P302](../architecture/API.md#p302-api)／[P303](../architecture/API.md#p303-api)、[前端 P302](../architecture/FRONTEND.md#p302-frontend)／[P303](../architecture/FRONTEND.md#p303-frontend)、[持久化 P302](../architecture/PERSISTENCE.md#p302-model)／[P303](../architecture/PERSISTENCE.md#p303-model)、[恢复 P302](../architecture/RECOVERY.md#p302-recovery)／[P303](../architecture/RECOVERY.md#p303-recovery)：全部验收／故障矩阵 | Backtest／Shadow及模拟owner；U/I/D/E/A/R | 原SIM/BKT/SHD逐项接入、物理约束、原操作、完整摘要／限定释放、旧代次、新RC、分页及真实出口0；不减少12个BKT子场景 |

### 5.2 SIM-01～30

每个编号主责原表为 [SIMULATION §8](../contracts/SIMULATION.md#acceptance)：Trading 拥有唯一模拟执行，Market 供输入、Strategy 判断、Portfolio 应用，Backtest／Shadow 分别编排。每项原故障、必须／禁止及层级纳入；下表补充专项证据，状态每项 **NOT_EXECUTED**。全部模拟项均需断言真实发单、撤单、私有账户 API、凭据访问为 0，不只隔离专例。

| 原编号（分组中逐项独立） | 层级／主关联 | 每项专项证据 |
| --- | --- | --- |
| SIM-01 | U/I；两模拟／Trading | 原 S 与唯一[16,17)目标 |
| SIM-02、SIM-03、SIM-04、SIM-05 | 各U/I；Trading／Portfolio | 原限价／代理close、目标判定、全成／零成／等待、fill及禁止后秒补IOC计数 |
| SIM-06 | U/I；Market／Trading | 真无成交覆盖、quote增量0、旧close不作新价 |
| SIM-07 | I；Market／Trading／两模拟 | 缺失／失效／冲突各支、受限／缺口及原占用 |
| SIM-08、SIM-09 | 各I/D；Shadow／Trading／Portfolio／Strategy | 17.150/17.250核验及A边界、原顺序、已应用快照／迟到fill0 |
| SIM-10 | I/D；Shadow／Trading | 暂停无快照墙钟、在线合法观察、确认断连各支 |
| SIM-11 | U/I；两模拟／Market | 目标未结束与接收早核验迟的资格依据 |
| SIM-12、SIM-13、SIM-14 | 各I/D；两模拟／Trading | 控制先／先后不可证／顺序越界的原记录、观察一次与迟到拒绝 |
| SIM-15 | U/I；Market／Strategy | 90/120、实际interval/anchor及前缀 |
| SIM-16 | I/E；两模拟／Market／Strategy | 仅15m、样本不足、缺根的准确状态 |
| SIM-17、SIM-18 | 各U/I；Trading／Portfolio／Strategy | 各费率、精度单位、保守量化、原净资产和精确保护比较 |
| SIM-19 | I/D；Trading／Portfolio | fill/fee/root、目标差额、重复delta0、ACK核回 |
| SIM-20 | D；两模拟及owner | 初始化／订单／观察／应用／控制各原子集合、旧锁／新RC、唯一init |
| SIM-21 | I/D；Strategy／Trading／Portfolio | 全C、原快照、唯一BUY及同轮资金边界 |
| SIM-22、SIM-23 | 各I/D/E；Shadow及模拟owner | V1／新场版本、四控制／原请求、PREPARED/COMMITTED、占槽与恢复 |
| SIM-24 | I/D；Backtest及模拟owner | 可信检查点／缺证、终态未卖仓／尾量／挂单和引用 |
| SIM-25 | U/I/D；两模拟／Strategy／Trading／Portfolio | 候选／窗口／scope逐轮对照，独立本金／峰值／计数、跨域拒绝 |
| SIM-26 | I/D/E/R；Backtest／Market及证据owner | 活动ref、原删除operation、墓碑及删后正式全文 |
| SIM-27 | I/D/E/R；模拟owner | 清临时日志前后正式记录与未知责任 |
| SIM-28 | A/I/D/E；两模拟／Trading／Account | 逐入口恶意引用、真实claim/permit0及四类调用数 |
| SIM-29 | I/D/E/R；Shadow及模拟owner | 异常四条件逐缺／全齐、摘要／终态／槽归属、旧执行拒写 |
| SIM-30 | U/I/D；两模拟／Trading／Portfolio | 历史或原实时businessAt、上海业务日／桶、重启重复计次0 |

### 5.3 Backtest 与 Shadow

[BKT-T01～16及12子场景](../modules/BACKTEST.md#acceptance)、[SHD-T01～20](../modules/SHADOW.md#acceptance)原表已逐项给出输入、故障、必须／禁止、层级及证据，全文逐行纳入。Backtest 主责每个 BKT 项，Shadow 主责每个 SHD 项；各关联 owner 保持唯一语义。下表给精确去向，不重写原表，全部 **NOT_EXECUTED**。

| 原编号 | 层级／联合owner | 原证据主线及补充 |
| --- | --- | --- |
| BKT-T01、BKT-T03 | 各I/D/E；Market及证据owner | 固定selection/inputRevision、保存／删除原操作、manifest/ref/墓碑及正式全文 |
| BKT-T02、BKT-T04 | 各U/I/D/E；Market／Strategy／Trading／Portfolio | 适用性、完成秒、源内容、businessAt／计数、快慢运行一致 |
| BKT-T05 | I/D/E；Strategy／Portfolio | source/actualStrategyRef、子operation、版本准备、一次本金初始化 |
| BKT-T06 | U/I/D/A；Strategy／Trading／Portfolio | A/B各1000，逐轮／状态／fill/application调度对照；隔离并行夹具不改变产品一槽初值 |
| BKT-T07、BKT-T09、BKT-T11 | 各U/I/E；Strategy／Portfolio | 全候选／alias／窗口、选择序、失败与现金窗、−2.5%分母／覆盖 |
| BKT-T08 | I/D/E；Strategy／Portfolio | attempt/retryOf、首可信成功、技术失败和冲突保护 |
| BKT-T10 | U/I/D；Market／Strategy／Trading／Portfolio | 同准备／计分边界、各scope冷初始化、未来读取0 |
| BKT-T12 | I/D/E；Trading／Portfolio | GTC／预占／未卖仓／尾量、估值完整性、终态／slot/ref |
| BKT-T13 | I/D/A/R；模拟owner | 各领取／观察／应用／ACK/C/checkpoint故障，generation及依赖digest |
| BKT-T14、BKT-T14.a、BKT-T14.b、BKT-T14.e、BKT-T14.f、BKT-T14.g | 各I/D/E；模拟owner | 普通取消、确认绑定、双键未知／迟到、其他引用保护、终态保留／新计划，原子收口／限定释放 |
| BKT-T14.c、BKT-T14.d、BKT-T14.h | 各I/D/E/A/R；模拟owner | 四前提逐缺／全齐、FAILED/INCOMPLETE、真实／错scope拒绝、四类出口0 |
| BKT-T15 | A/I/D/E/R；Market／Shadow／Trading | 实时控制、一槽／有界队列、块解压、慢盘／慢页、内存／磁盘／证据增长，未承诺达标 |
| BKT-T16 | I/D/E/A/R；owner及前端 | 关页／日志／重启、共用调用链、GET业务写／下载／恢复0、秘密占位串泄漏0 |
| BKT-T16.a、BKT-T16.b、BKT-T16.c、BKT-T16.d | 各I/D/A；Trading／Portfolio／Strategy | executionDomain与sourceKind、自动／人工四组合、复合FK、真实引用／来源互斥、原幂等 |
| SHD-T01 | D/I/E；Strategy／Portfolio | 双窗口／进程slot唯一、run/init回执、一次本金 |
| SHD-T02 | I/D/E；Strategy／Portfolio | V1固定、新V2独立scope／本金、旧结果 |
| SHD-T03、SHD-T04 | 各U/I/D；Market／Trading／Portfolio | 目标／实际接收核验／顺序、判定、businessAt／业务日／计数、占用 |
| SHD-T05 | I/D；Market／Strategy／Trading | HOLD/UNKNOWN A及C成败均封边界、迟到fill0 |
| SHD-T06、SHD-T07、SHD-T08、SHD-T09、SHD-T10 | 各I/D/E；Strategy／Trading／Portfolio | 停买／暂停／停止／终止各目标与实际效果、人工竞争、原请求／余量／ACK/slot |
| SHD-T11 | I/D/R；模拟owner | 恢复代次、原轮完整性、资产／峰值／计数／cache epoch，离线补造0 |
| SHD-T12 | D/I/E；模拟owner | 原锁新RC、回执／revision、一次应用、旧代次拒写 |
| SHD-T13 | D/I/E/R；Shadow及owner | 四条件、PREPARING身份不足、join／退出、完整manifest、T1/T2及槽CAS |
| SHD-T14 | D/I/E；Shadow／Trading／Portfolio | 操作KNOWN/COMPLETED与经济未核分列，旧终态／新槽／旧回调拒绝 |
| SHD-T15 | I/E；Portfolio | 原估值／未卖仓／浮亏／尾量／费用、终态固定及图断点 |
| SHD-T16 | U/I/D/A；两模拟及owner | 双用途原sourceKind、完整FK、独立时间／余额／计数、跨scope拒绝 |
| SHD-T17 | R/D/I；Backtest／Market／Trading | 同机实时控制延迟、队列／内存／磁盘／证据完整性 |
| SHD-T18 | A/I/D/E；Trading／Account | 所有模拟入口越界拒绝、四类调用0、真实claim/permit0 |
| SHD-T19 | I/D/E/R；Backtest／Market及证据owner | 原ID全文、另存／删除回执、输入删除不可复现提示 |
| SHD-T20 | D/I/E；owner及前端 | GET业务写0、多页完整结果、原操作／准备失败回执、游标 |

### 5.4 Security r02

以下每项主责为 [SECURITY r02 §8](../architecture/SECURITY.md#verification)，Account 负责绑定／凭据元数据，Trading 负责原 N1 出口，infra 仅提供技术能力。原16行故障及必须／禁止逐项纳入，均 **NOT_EXECUTED**；不得继承已替代的 Keyring 或永久 nonce 台账验收。

| 原编号 | 层级 | 逐项证据重点 |
| --- | --- | --- |
| SEC-01a | U/I/R | 新空存储32字节master唯一、并发／残留不覆盖、重启自动解密，已有存储重建次数0 |
| SEC-01b | U/I/R | 密文/tag/nonce/AAD/长度/版本/错key每支认证失败；明文释放0、新key0、覆盖0 |
| SEC-01c | R/I | 0700/0600或准确ACL、安全祖先／句柄、链接及检查后替换；平台拒绝／新H0 |
| SEC-01d | U/I/R | 每次加密新12字节随机输入、Cipher初始化／随密文取用、随机源失败／重启不重放、只读重加密0；不以无重复样本证明历史唯一 |
| SEC-02 | R/D/I | temp/force/发布／目录同步失败、STAGED COMMIT未知、切换operation、有效K1不覆盖／K2头唯一 |
| SEC-03 | U/I/D | K2同U1/K3错U2/env、READ与TRADE分离、验证失败不毁K1且不复活停用 |
| SEC-04 | I/D/R | H前停用与H后停用两支，原传输最多1、不重签重送 |
| SEC-05 | R/D/I | 旧JVM持FileLock、新JVM拒绝、门内未完不假报停用，接管只查原claim |
| SEC-04R | I/D/R | READ_HANDOFF先后、迟到可靠响应可存、不刷新K2权限、STAGED验证／停用边界 |
| SEC-06 | R/D/I | 删除／目录持久化后丢回执、原路径／operation、旧stage迟到重建0、历史ref保留 |
| SEC-07 | E/I/D | Host/Origin/CSRF/cookie/session/REAL负例，DB效果0／外发0；pairing一次消费／TTY新码 |
| SEC-08 | A/I/E/R | 假Key/Secret/master/signature在配置／DB／日志／HTTP／SSE／API／导出泄漏0，opaque引用可解释 |
| SEC-09 | U/I/R | 回拨／校准过期／不确定度>250ms，新H0；recvWindow／HTTP／代理超时，自动重试0 |
| SEC-10 | I/D/R；实际X | 429/418跨重启，未持久限制的真实缺证、ONLY_NEW/STP/filter/fee修订使旧前提失效 |
| SEC-11 | R/D/I | 旧ACTIVE＋缺key或配套完整两支、自动解密与灾后send/cancel0、本人恢复不越缺证 |
| SEC-12 | E/I | GET/SSE每5秒持续12小时仍到期，TTY重新配对，后台原授权不因页面会话失效 |

<a id="scenarios"></a>
## 6. 十六项整链验收场景

P4-I01～16 是本规格内部稳定标签，不占用 RD／IRR。每项均 **NOT_EXECUTED**。各夹具为独立离线分支，真实形状的订单／账户使用受控出口替身；涉及数据库结论必须用真实 PostgreSQL。“真实形状”不表示连接实际账户。全部模拟分支统一断言真实发单、撤单、私有账户调用、凭据访问为 0。

### P4-I01｜行情缺口、真实无成交与正式判断

- **输入与夹具：**沿 [Market 验收](../modules/MARKET.md#verification)、[Strategy RD-01～04](../modules/STRATEGY.md#verification)。同根两秒 takerQuote/quote 为80/100、10/20；另一支可靠零成交秒 n／量额0，另一支删该秒；前根100／当前101并删正确前根；均线用10/12/14/16/18。
- **故障点：**重复／乱序更新、未来终值、ms/us闭时转换、冲突／断连；输入冻结后 C 提交前失败，保留实际冻结内容。
- **预期／禁止：**合法前缀90/120=75%；零成交保持覆盖且增量0，缺行 GAP/UNKNOWN；相邻缺失不跨根；全subject三态／原因完整。禁 carry close作新价、缺行补零、平均65%、借其他用途预热、后来行情覆盖旧依据或 C 未证公开候选。
- **未来层级与证据：**U/I/D/E；源区间／单位／前缀revision、coverage、输入全文、均线状态／三态、C原结果及API原值；证明公开调用链使用同一可信边界抵达正式保存。状态：NOT_EXECUTED。

### P4-I02｜正式轮整体提交与唯一候选接纳

- **输入与夹具：**沿 [RD-05](../modules/STRATEGY.md#verification)及[正式轮交接](../contracts/MARKET-DECISION.md#round)。A/B旧份额可退出，轮初本金／预算1000，两个买分支为真，轮中另回500。先用持久 Trading fill 经 Portfolio 应用建立实际持仓／成本，再给 Strategy 公开快照。
- **故障点：**C写A后而B/BUY/状态前失败；C提交成功丢ACK、原事务仍持scope锁；Trading接candidate成功丢ACK；同调度键并发及迟到旧A/C。
- **预期／禁止：**失败C无半组，完整C后A/B各一判断且最多一BUY；只用轮初1000，新500及新买份额留后轮。重复接纳返回原intent，未证完整C接纳0。禁拼DTO冒充持久纵向链、半组保存、换键复活旧候选、同轮循环买卖或Strategy反向依赖Trading。
- **未来层级与证据：**I/D/A/E；fill→application→持久成本／份额→Strategy输入→全subjects C→candidate→intent 的ID/revision，锁等待／新RC、回滚及接纳数。状态：NOT_EXECUTED。

### P4-I03｜原请求、预占与自动／人工竞争

- **输入与夹具：**沿 [Trading RD-07-e/RD-09](../modules/TRADING.md#verification)、[Portfolio 验收](../modules/PORTFOLIO.md#verification)。本金1000，并发自动买1000与减少授权500；另一支0.01BTC全被自动卖占用，人工预览0.008。
- **故障点：**接纳／预占事务中断或COMMIT未知；旧预览确认；本人明确撤核后自动成交0.004，取消未知／成功两支；独立share和重叠share分别并发。
- **预期／禁止：**买1000和减少500不能凭旧预览同时成功；一candidate一原请求／预占。撤中成交一次应用，实际余0.006，旧0.008发送0；未知保责任、独立share可合法并存。禁双占、静默缩量、自动确认新0.006，或将外部locked和本地同笔预占重复扣除。
- **未来层级与证据：**I/D/E；candidate/manualOperation/request/reservation、确认内容／expectedRevision、锁序、撤单／fill回执、新预览／API冲突及双方持久结果。状态：NOT_EXECUTED。

### P4-I04｜真实 IOC 部分成交、BTC 买费与未用预算

- **输入与夹具：**沿 [RD-06](../modules/TRADING.md#verification)。预算1000、LIMIT IOC限价100000、量0.01；替身返回F1量0.002、quote200、BTC费0.000002，再明确结束未成交余量。另用GTC部分成交和有效余量对照。
- **故障点：**订单／fill／fee保存与应用提交前后断连、重复F1、费用迟到、ACK丢失及重启。
- **预期／禁止：**净BTC0.001998、成本200，逻辑买入与首次成交计数各1；核清无责任的未用800释放，原组因持仓仍占；GTC有效余量继续占。禁模拟全成规则套真实IOC、补800、BTC费再扣USDT、订单终态即组空闲或缺费填0。
- **未来层级与证据：**U/I/D/E；原order/fill/fee/application、资产／成本／计数、预占前后与订单摘要。实际费用和IOC能力另留X，不能声称本例已验证真实账户成交。状态：NOT_EXECUTED。

### P4-I05｜本金盈利、成本闭包与原更正差额

- **输入与夹具：**沿 [Portfolio RD-10/11及分配测试](../modules/PORTFOLIO.md#verification)。两成本500、净550/450；独立A成本1000／毛1100费未知→10→5；B净900→1010；C净1100不变、成本1000→1050，均用原root与可证前序。
- **故障点：**逐条／合批／逆到／重复；成本闭包各资产／成本／分类／回执写点失败；提交成功丢ACK，Account旧token并发消费。
- **预期／禁止：**RD10为P950/L50/R0/cash1000且买1000拒；A最终1095，10→5只差cash/L/R各+5、P0；B差P100/L10/R110/cash110；C差P50/L−50/R−50/cash0。重复0，闭包全提交或全无，旧token失效。禁按批次净额分类、复投、换root、虚构入金、改旧正式理由或只比现金。
- **未来层级与证据：**U/I/D/E；目标／前序／revision、精确分配、受影响root、四量差额、ACK、Account比较输入及旧判断不变。分数和第三资产仍逐项执行原例。状态：NOT_EXECUTED。

同场景按 [Portfolio 原风险规则](../modules/PORTFOLIO.md#risk)、[risk-recoveries](../architecture/API.md#p202-api)和[前端风险恢复](../architecture/FRONTEND.md#p202-frontend)增加参数化分支：日已实现净亏损用当日原结算 R 代数和的负部；总浮亏默认关闭，启用后用全部受管未实现盈亏代数和的负部，含盈亏抵消、阈值相等、缺行情／成本／费用、迟到更正及多原因并存。按原阈值等号触发并保存原因／证据，缺证保持受限；价格回升、跨日、加钱、换策略或放宽配置不自动解锁，当前依据合格且本人恢复仅解除所选合格原因，其他原因仍在。禁止逐亏损仓绝对值相加、缺证当零、一次恢复清全部原因或阻断无关可靠经济事实。D/I/E 保留 riskRevision、触发依据、锁存原因、本人确认及恢复回执，分别断言新买拒绝、其他合法事实接纳和多原因恢复结果；全部 NOT_EXECUTED。

### P4-I06｜Account 分页、外部事实、核清与灾后只读

- **输入与夹具：**沿 [Account RD-08](../modules/ACCOUNT.md#verification)及[账户合同](../contracts/ACCOUNT-RECONCILIATION.md#verification)。固定测试账户／环境／BTCUSDT、R8/P1/P2/P3、F1/F2，F1先缺费；另支同最小时间桶1001成交、limit1000，以及BTC/USDT/BNB和交易所人工活动。
- **故障点：**F2先流→重叠P1→P2失败/P3存→重启补P2→补F1费；页存、Trading接纳、Portfolio应用、各ACK、发布逐点做提交前／已提交丢回执／旧锁／重复；比较两次读取间外部变化、旧备份缺授权来源。
- **预期／禁止：**C/G与业务核清分开，可长期STORED＋UNRESOLVED而更后可靠事实继续；最终V=完整有序V*、每fill/root一次。1001收全或SATURATED_BUCKET；无桥证据不核清，外部资产不自动认领，灾后send/cancel0，本人不能越缺证。禁lastTime+1ms跳桶、余额配平、最大游标伪连续或第二核对流程。
- **未来层级与证据：**I/D/E/R；页原文／参数、C/G/pending/receipt、预算、比较heads/token、归属预览及原应用／V*。原例没有金额不造新金额；实际分页能力另留X。状态：NOT_EXECUTED。

### P4-I07｜N1 发送前后崩溃、旧执行者与原查询

- **输入与夹具：**沿 [Trading RD-07-a～f](../modules/TRADING.md#verification)、[SEC-04/05/09](../architecture/SECURITY.md#verification)。C1→I1→Q1→Rsv1与client身份固定，双JVM争同一出口锁，受控HTTP／代理记录原调用。
- **故障点：**H前可证未发并封旧路径；H后响应丢；受理但T-RECEIPT前断电；claim COMMIT未知；W1暂停W2竞争；停止／停用／切版与H先后；初查not-found／活动单空，后返O1/F1。
- **预期／禁止：**可证未发原尝试结束、外发0；已发支总1、恢复新增0；未知保预占。旧进程未证退出不接管，已H责任不因停止消失。禁重领Permit、HTTP／代理重试、重签／换client身份、查无即失败、租约证明死亡或重送原意图。
- **未来层级与证据：**I/D/R；同inode锁／JVM退出、claim/H/Permit、传输闸点／计数、原查询、锁后新RC及可靠终结；真实账户动作仍留X。状态：NOT_EXECUTED。

### P4-I08｜应用成功、Trading ACK 丢失与重启重交

- **输入与夹具：**沿[一次经济应用](../contracts/ORDER-ECONOMICS.md#economics)、[Portfolio应用](../modules/PORTFOLIO.md#application)、[SIM-19/20](../contracts/SIMULATION.md#acceptance)。原fill/fee、application根、targetHash、Trading待交已存，Portfolio已APPLIED。
- **故障点：**Portfolio提交成功但Trading ACK丢，Account交付ACK再丢；原事务持锁、重启先查原application再重交；另投同键异hash和可靠新fee revision。
- **预期／禁止：**查原application/resultHash补原ACK；重复目标delta0，可靠新目标只差额一次；未知不释占用。禁ACK缺失建新fill/root、回滚余额重算、暂时404当未应用或先于可靠结果补ACK。
- **未来层级与证据：**I/D/E；Trading待交索引、原receipt、各资产／成本／分类前后、ACK、Account依赖、唯一约束和故障序；REAL／BACKTEST／SHADOW分别隔离参数化。状态：NOT_EXECUTED。

### P4-I09｜Backtest 历史钟、候选窗口与输入删除

- **输入与夹具：**沿[BKT-T01～14](../modules/BACKTEST.md#acceptance)、[SIM-24～26/30](../contracts/SIMULATION.md#acceptance)。固定D/inputRevision、S=15.520或16.000；A/B各1000空仓；两独立窗期末900/1050，另含完整无交易／现金、失败／取消。
- **故障点：**A→B/B→A及隔离并行对照，快跑／慢写／重启、未来后段输入；保存／复制／启动／checkpoint ACK丢；D有PLAN/RUN/READ引用时删，收口后确认删除丢回执。
- **预期／禁止：**历史businessAt与各轮业务结果不随机器速度变；B仍自身1000，准备不交易，后段不反馈选参；两窗−50/2000=−2.5%，失败不填0，全候选在。活动引用阻删；正文删后正式依据在、标不可精确复现。禁共享可变、复利、只留赢家、期末强平、无证恢复、扩大预热或删经济证据。
- **未来层级与证据：**U/I/D/E/A；完整条件／manifest、逐轮fill/application、scope/attempt/window、分母、ref／墓碑／删除原操作及正式全文；并行只是隔离试验，不更改产品一历史槽。状态：NOT_EXECUTED。

### P4-I10｜Shadow 迟到、暂停旧单与固定版本名额

- **输入与夹具：**沿[SHD-T01～11](../modules/SHADOW.md#acceptance)、[SIM-01～14/22/23/30](../contracts/SIMULATION.md#acceptance)。V1唯一场、目标[16,17)、后快照17.200；17.150合法核验与17.250迟到两支；暂停时已有买IOC／卖GTC，期间另保存V2。
- **故障点：**接收早核验迟、HOLD/UNKNOWN A及C成功／失败、无快照跨墙钟计划点、断连积压；双窗启动，暂停／停止／全重启，取消与观察先后不可证。
- **预期／禁止：**合法早到先旧单后快照；迟到IOC受限／GTC仅向未来；无动作A也封过去，目标未完不提前判缺。暂停无新正式轮，在线合法旧单可成；无实际边界不凭墙钟超时。始终V1，停止仍占名额，合规终止后新V2独立初始化。禁热切、第二场、继承资金／峰值／计数、补离线成交或按盈利挑控制顺序。
- **未来层级与证据：**U/I/D/E/R；接收／核验／控制／快照顺序、业务时刻／计数、slot/run/init、版本、各原订单／应用／ACK和页面状态，四类真实调用0。状态：NOT_EXECUTED。

### P4-I11｜模拟受损异常终止与迟到旧执行者

- **输入与夹具：**沿[BKT-T14.a～h](../modules/BACKTEST.md#acceptance)、[SHD-T13/14](../modules/SHADOW.md#acceptance)。分别损坏固定输入／版本／状态，保留资金、GTC、未核application；Backtest有其他RUN/READ/PLAN引用；Shadow覆盖PREPARING scope未建／身份未证及ACTIVE完整scope。
- **故障点：**本人准确确认、旧执行者停止、不能再推进、完整可靠摘要四前提逐一缺失；impact过期／缺块、T1普通取消未明与T2异常并发、提交丢ACK、迟到A/C／观察／应用／控制、新run抢槽、仅心跳超时。
- **预期／禁止：**缺一不释放；Shadow 的 SEALED 仍占活动槽并保留原责任。全齐才原子终态＋完整不完整／未知摘要＋回执＋准确自有资格释放。操作KNOWN/COMPLETED与经济未核分列；旧执行永久拒写，他引用／新槽不受影响。禁假核清、清账、先部分释放、旧T1覆T2、普通取消自动升级、旧场复活或超时证明退出。
- **未来层级与证据：**I/D/E/A/R；确认、impactHash/expectedRevisions、join／退出／原锁新RC、manifest、T1/T2、generation/slot CAS、精确释放集合、旧新经济对照、出口0。状态：NOT_EXECUTED。

### P4-I12｜三用途并行的资金、状态与出口隔离

- **输入与夹具：**沿[SIM-25/28](../contracts/SIMULATION.md#acceptance)、[BKT-T16.a～d](../modules/BACKTEST.md#acceptance)、[SHD-T16/18](../modules/SHADOW.md#acceptance)。REAL替身、一个BACKTEST、一个SHADOW使用相同局部order/share/state编号；自动candidate与确认manualOperation分别合法。
- **故障点：**交错计算／观察／应用／恢复；domain和purpose错配、request/fill/application跨scope；模拟注入真实account/credential/clientOrderId/claim；来源双有／双空／自动仅manual等非法组合。
- **预期／禁止：**executionDomain与sourceKind分别保留，合法自动／人工可用，资金／订单／计数／峰值／时间／应用独立；跨域入口和复合FK拒绝、无半链。模拟真实发／撤／私有API／凭据访问0，真实claim/permit0。禁SIMULATED硬编码BACKTEST、真实fallback、共享资产或另建模拟账本。
- **未来层级与证据：**U/I/D/A/E；各组合原字段／scope／来源、复合FK与服务负例、余额／状态对照、适配器／凭据调用数、依赖图。状态：NOT_EXECUTED。

### P4-I13｜本地秘密、临时日志与正式证据

- **输入与夹具：**沿[Security 16行](../architecture/SECURITY.md#verification)、[PLAN-015](../history/DECISIONS.md#plan-015)、[SIM-27](../contracts/SIMULATION.md#acceptance)。假Key/Secret/master/signature占位串、K1 active/K2 staged，正式判断、未核订单／费用／应用／恢复证据，实时展示默认关。
- **故障点：**密文/tag/nonce/AAD坏、随机源失败、权限／链接替换、半写／发布／目录同步／DB未知、停用与H/READ_HANDOFF竞态；开关／关页、200行整块淘汰、8MiB压力／慢订阅、清临时日志／重启。
- **预期／禁止：**合法重启自动解密但不恢复许可；每次加密新96位随机nonce；失败不覆盖有效K1；日志／HTTP／SSE／诊断／配置／DB泄漏0。临时缓存按生命周期可清、正式／未知保留，独立普通摘要原期限不变。禁主密码／Keyring／nonce台账、日志作恢复依据、不同经济结果误并、普通重启／查询无故重新加密或自动解保护。
- **未来层级与证据：**U/I/D/E/A/R；密码学／随机源调用、真实权限／文件故障、凭据operation、门／出口数、对象实际内存、正式行／全文前后、秘密占位串零命中。OS能力不满足则准确受限。状态：NOT_EXECUTED。

### P4-I14｜冷启动、旧备份、数据库损坏与恢复许可

- **输入与夹具：**沿[运维备份](../architecture/OPERATIONS.md#backup)、[原恢复矩阵](../architecture/RECOVERY.md#matrix)、[P203](../architecture/RECOVERY.md#p203-recovery)、[SEC-11](../architecture/SECURITY.md#verification)。一致数据库及必要正式文件／秘密记录、原operation/order/application/授权／峰值；另用缺件、缺key、旧ACTIVE、损坏数据库各支。
- **故障点：**冷启DB不可达、正常关闭未决、崩溃／COMMIT未知、备份中断／旧恢复点／校验失败；秘密能解但业务来源不全；本人从既有入口请求恢复。
- **预期／禁止：**服务、正式可读、行情、模拟、账户可信、真实许可分别表达；缺证保持只读／准确保护，灾后发撤0。可靠原事实／应用可续，不二次初始化本金；各owner条件和本人确认全齐才允许未来新合格动作。禁旧Key／缓存／查询成功／解密复活交易、重送原单、按余额补峰值／本金或假称备份已验。
- **未来层级与证据：**I/D/E/R；清单／校验／准确恢复点、实际数据库恢复与文件匹配、原ID全文／未知、原锁新RC、权限／出口0、本人恢复拒绝或准入依据。状态：NOT_EXECUTED。

### P4-I15｜资源压力、慢前端、磁盘不足与实时控制

- **输入与夹具：**沿[BKT-T15](../modules/BACKTEST.md#acceptance)、[SHD-T17](../modules/SHADOW.md#acceptance)、[Frontend](../architecture/FRONTEND.md#verification)、[运维资源](../architecture/OPERATIONS.md#resources)。REAL替身、一个Shadow、一历史槽长回测和有界候选队列；64MiB读取、约200行／8MiB日志均设计初值。
- **故障点：**解压膨胀、慢DB／磁盘、写满／备份失败、内存压力、SSE慢消费／溢出、重复dirty／重连，同时暂停／停止／查原操作，关浏览器再全进程退出。
- **预期／禁止：**实时行情、必要正式存取／控制不排长历史循环之后；先降历史负载、明确等待／影响。无法可靠存证则保护／缺口；关浏览器不停止合法后台，全退出不伪造成交。禁偷减正式记录、跳模拟观察、假连续、无界队列、显示频率代评估频率或备份失败清未知。
- **未来层级与证据：**I/D/E/R；CPU／堆峰值／磁盘／I/O、控制与处理延迟、队列／在途／slot=1、证据增长／完整性、前端有界请求、退出／原结果恢复。先实测分布及失败边界，再评估初值，不发明达标阈值。状态：NOT_EXECUTED。

### P4-I16｜无环依赖、公开 API 与私有仓储负例

- **输入与夹具：**沿[SYSTEM矩阵](../architecture/SYSTEM.md#modules)及[12项架构验收](../architecture/SYSTEM.md#acceptance)。实际七模块生产包图、合法公开命名接口、common/infra、真实／模拟出口，以已验收矩阵为准。
- **故障点：**分别加入Strategy→Trading、Account直接写Portfolio私仓、跨模块jOOQ表／私有实体、common/infra导入业务API／持业务权威、反射／字符串事件绕边界、Backtest/Shadow导真实命名接口；合法路径作对照。
- **预期／禁止：**Modulith／ArchUnit每个非法例失败、合法图通过；业务事实主线不改代码方向。Trading唯一订单、Portfolio唯一经济、Account唯一有界核对、唯一模拟模型保持。禁第八模块／通用编排器、根装配藏业务、第二账本或开放整个包以修测试。
- **未来层级与证据：**A/I/D；生产图、允许依赖／公开接口、各负例失败和合法对照，并联P4-I02／05／06／12的持久链与调用数；结构通过不能单独证明经济／恢复／出口通过。状态：NOT_EXECUTED。

<a id="coverage"></a>
## 7. 70项能力的去向及完成边界

[HBP 附录A](../HANDBOOK-PLAN.md#coverage)仍是70项能力唯一计划对照，不复制70行台账。Market 6项、Strategy 11项、Portfolio 16项、Trading 14项、Account 10项、Backtest 7项、Shadow 6项，分别通过各模块现有覆盖与第5节原验收进入本文；总数70不是已测试数。

重点保留 POR-11～16 的上海业务日、日净亏损／回撤／可选浮亏、资金调整竞争、锁定和后续到账，去向为 P202-P-DAY/NAV/CAPITAL、P4-I05 原风险参数化分支及份额／原组场景；TRD-12～14 的5%提醒、精确逐单批撤及分级禁写，去向为 P202-T-UI、RD-07/09/12与Security门；ACC-08～10 的换钥、外部资产归属、停用／解绑尾量和未知，去向为 SEC-02～06、Account绑定／归属／范围及灾后场景。所有能力关联原产品来源见 [planning 当前七模块](../history/workspace/planning/README.md#v2编制的有效输入边界)。本次未发现无测试去向的能力遗漏，不重新建树或恢复排除项。

未来工程结论须针对原编号及每个故障分支给实际证据；环境不支持、夹具错误、实现缺项、规格冲突、真实账户能力不足分别报告。不通过跳过、降低断言或只留成功样本制造通过；N4仍需准确另授权，公开样本／Mock不能关闭。本文及 [OPS-01～11](../architecture/OPERATIONS.md#acceptance)的全部工程责任继续 **NOT_EXECUTED**。

本批只完成 P4 候选编制与文档静态核查，安全同步和准确 SHA 全文回读后按 STATE 停于 `P4_READY_FOR_INDEPENDENT_REVIEW`。等待 ChatGPT 独立审核及 Human 后续决定，不自行批准 P4 Human PASS，不启动 P5、V3、开发／工程测试、实际账户／交易或 main 集成。
