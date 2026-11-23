# shadow 功能讨论稿

## A. 模块简介

用途：在真实时间向前推进的市场行情上，用相同条件观察冻结候选的模拟表现，帮助个人获得历史研究之外的前向证据。

原文职责：活动与成员准入、共同观察和隔离模拟运行、执行证据；策略计算仍归strategy，交易／资金／盈亏复用trading与portfolio，行情事实归market，晋升归evolution。无私有交易接口、实盘资金或真实订单副作用；本文件不是V2架构决定。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；09A L1–6538全文已读提取，09B L1–4431全文已提取，15K L1–5641全文已核，14G界面主点COM-150。第4步本组必要关联／主归属／可讨论性已核，具体差异见C。全部具体功能未讨论，没有已确认方案、确认依据或方案修订。

## B. 功能树

### 活动定义、比较与开始

#### SHD-001 建立并冻结前向观察活动

用途：把准备观察的候选与共同条件保存为不可回改的研究定义。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §1–19/34–36，L29–549、L869–934。
- 原文归属与关联：shadow活动；STR-005/006版本与配置，EXP-009物化候选，不把研究比较当生产运行。
- 原文性质与限制：V1 Campaign含1..N候选，品种／周期／起止条件、初始虚拟资金、模拟模型及观察政策在READY冻结，成员只在CREATED/VALIDATING可改。RUNNING不得增删，迟到候选须新活动；正式证据必须准入后向前观察，不能补跑过去冒充Shadow。单品种单周期是当前限制，多品种等未来须另行定义，示例BTCUSDT/15m不视为批准默认。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §10–20/32–34/41–44，L416–606、L764–803、L896–962。成员排序可按role／业务hash／strategyVersionId再持久ordinal；§42排除UUID而§34排序末级允许versionId，业务hash与随机ID排序投影仍需统一合同，未据此改变已有稳定编号或规则。

#### SHD-002 选择并冻结同条件模拟比较对象

用途：在同一场活动中把候选与明确的参照版本公平比较。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §12–19/26–28/311–313，L368–549、L701–765、L5583–5608。
- 原文归属与关联：shadow比较成员；STR-008当前Champion身份不同于此冻结参照，COM-150展示。
- 原文性质与限制：V1可选0..1 comparator；缺省不自动取当前Champion，无参照仍能运行。显式冻结可执行CHAMPION/SHADOW版本，其后Champion变化不改本活动；参照使用与候选相同资金／模型／事件的独立模拟Run，不能借真实Live Fill替代。比较指标已见SHD-021。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §28–34/201–212，L704–803、L2794–2934。REFERENCE仅例子并声明服从09A canonical roles，不能凭该词增加新用户角色；冻结参照和缺省不替代与09A/B一致。
- 11D关联：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §117–120/206–208，L1775–1826、L2992–3035。反事实baseline须冻结并同campaign/events公平比较，不能第二次未来窗口冒充同一反事实。11D费用压力研究如何满足09A V1同模型/fee/slippage限制未明确，见RSH-018；不把界面可选研究媒介当已支持差异化成本。

#### SHD-003 检查候选与活动是否具备观察条件

用途：在开始前解释冻结版本、数据和运行假设是否可用。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §26–36，L701–934。
- 原文归属与关联：shadow Admission；STR-004/005/007版本生命周期、MKT-017就绪、TRD-028模型验证。
- 原文性质与限制：V1准入是工程就绪，不是优胜判断。候选须已SHADOW或通过公共生命周期在准入事务内CANDIDATE→SHADOW，不接受DRAFT；核对成员唯一、不可变版本／配置、预热、规则、模型、资金、终止条件及无真实交易适配器。研究来源可引用Walk-Forward证据，但09A不强制PASS，不能由AI绕过准入；未来质量门槛另明定，完成也不自动Champion。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §35–42，L804–928。§39明确Admission不默认要求Robustness PASS，开头“通过历史研究阶段”的描述不覆盖本条；未授AI override。
- 11C关联：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §93–103/225–230，L1503–1650、L3248–3321。演化默认WF ADVANCE后才申请Shadow，建议整代WF完成再freeze成员，迟到候选另活动／计划；这是EVL-021/022验证流程门槛，不把所有独立Shadow工程准入自动改成完整研究链。

#### SHD-004 为每个成员建立独立模拟运行

用途：让某个候选的资金使用、信号和仓位不会影响另一候选。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §20–29/87–100/136–145，L550–784、L1826–2067、L2776–2949。
- 原文归属与关联：shadow运行作用域；STR-016/020/050/062与POR-001/011/023、TRD-001/003标准链复用。
- 原文性质与限制：V1一成员一Run，所有成员相同初始虚拟资金定义、各自独立资金／预留／仓位／信号／评估／意图／订单／成交；不导入Live、Paper或其他研究仓位。评估和信号身份含SHADOW+runId，事件时间驱动经济逻辑，不以处理延迟改结果。可多仓分别SELL/HOLD并最多一BUY，资金耗尽仍管理退出；无需Live账户就绪或Live开关，仍需行情与交易规则。模型细节沿TRD-028–033，不新建Shadow交易实体。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §21–27/113–130，L607–703、L1707–1883。确认同Run作用域、虚拟资金及标准领域链；Live开关／账户不可用不阻止合法Shadow，已有仓位继续原版本退出，资金耗尽只挡新BUY。

#### SHD-005 预热所有成员并建立信号基线

用途：让正式第一根行情有充足指标输入且不会凭空产生信号边沿。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §56–63/248–251，L1228–1382、L4827–4874。
- 原文归属与关联：shadow共同预热；STR-024/052及MKT-008数据查询，不能把warm-up当正式观察。
- 原文性质与限制：V1按所有成员最大IndicatorRequirements取足历史closed输入，再由每个策略正式resolver预热，任何成员不足都不得READY/RUNNING。预热不生成Intent/Order/Fill、不计观察时长／指标；最后预热RED到首正式GREEN可形成BUY，GREEN→GREEN不得重触发。历史输入通过Market公共接口取得。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §50–56/284，L1023–1088、L3986–3997。预热只建立指标与Signal baseline，不能创建仓位、资金PnL或正式指标观察。

#### SHD-006 在共同的真实收盘事件上开始观察

用途：保留请求开始时间与实际可比较的开始时间。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §37–41/64–67，L935–1002、L1383–1458。
- 原文归属与关联：shadow激活；MKT-017与SHD-005是前提。
- 原文性质与限制：V1 READY表示已冻结就绪等待激活；所有成员READY、Market READY后，首个匹配且closeTime不早于requestedStartAt的accepted closed Kline共同建立effectiveStartAt并RUNNING。不能用处理机器时钟或过去时间回填，不把READY等待视为观察证据；延迟可审计但不改策略经济计算。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §43–49/285–286，L929–1022、L3998–4019。准入／冻结后真实事件才建立共同effectiveStart；要求Market及warm-up READY，无回填过去的开始边界。

### 公平观察与恢复

#### SHD-007 标明实时、补数及延迟观察来源

用途：让恢复过程中取得的数据不会伪装成正常实时证据。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §68–78/173–178/186，L1459–1678、L3437–3536、L3695–3714。
- 原文归属与关联：shadow观察事实；MKT-012/016负责行情恢复，SHD-023按09B计算充分性，COM-150展示。
- 原文性质与限制：V1区分REALTIME/RECOVERY_BACKFILL和HEALTHY/RECOVERED/DELAYED/INCONSISTENT。运行后临时缺口可有序补回以保持指标／信号／退出连续，不能历史重建活动。延迟阈值来自冻结policy；来源进入hash，处理时间本身不进入经济hash。累计accepted=realtime+recovery，delayed是交叉quality计数；不在09A自定覆盖好坏。03C/03E禁止把恢复数据当新Live机会，09A要求恢复观察进入本链，15K已确认补数可作正式观察，但专用投递／信号与模拟交易的隔离契约仍未补齐，不推定为实盘补买授权。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §63–69/288，L1164–1240、L4032–4047。§66明确活动正式时段内的恢复补数可成为formal observation，不只预热；§68 ON_TIME仅例子且服从09A canonical enum，不改原HEALTHY。仍未定义与03C/03E恢复不发新Live机会之间的独立公共投递契约，保留关联问题。

#### SHD-008 按顺序接纳观察并处理重复、缺口与修订冲突

用途：避免不同成员看到不一致或被事后改写的市场历史。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §79–86/157/171–173，L1679–1825、L3170–3189、L3410–3460。
- 原文归属与关联：shadow序列接纳；MKT-005/006/015事实存储与冲突处理仍是主点。
- 原文性质与限制：V1只消费Market已持久化的closed事实，按openTime递增；同身份同revision重复幂等，不重复评估／成交。已接受内容被修订时失败且保留旧事实；迟到旧数据不倒退状态。有缺口先暂停后续推进并由Market恢复，缺N+1不处理N+2；不可恢复缺口／INCONSISTENT不得正式完成。WAITING_FOR_RECOVERY是内部等待，不添加未定义顶层状态。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §70–78/289–291，L1241–1348、L4048–4075。§72默认accepted观察不可变，提及“正式revision policy明确可无损替换且所有Run尚未处理”才可能例外；09A默认冲突失败未改，不能把条件句当已批准回写规则。

#### SHD-009 让所有成员完成同一事件后再推进

用途：保证候选比较持续使用完全相同的观察序列。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §146–156/217–220，L2950–3169、L4292–4374。
- 原文归属与关联：shadow公平编排；COM-085/087/093是通用任务、资源与恢复支撑，不替代此活动屏障。
- 原文性质与限制：V1每个run+sequence最多一个不可变处理结果，所有成员成功处理N后才claim N+1；推荐按memberOrdinal稳定执行，成员之间只共享不可变行情／定义／模型／规则。单成员有界事务，不用跨全部成员的长事务。未来并行编排需保留同序列公平性，技术并行方式不是新用户功能。SKIPPED只限明确前置不足，正常accepted事件应完成，不能隐藏成员失败。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §131–136/297–298，L1884–1967、L4126–4147。§132说成员结果terminal才闭合，§136又明确不可恢复成员失败使Campaign FAILED，因此不能把任意终态均当成功屏障；SKIPPED前置不足的正式计数／成功判定仍未完整定义。

#### SHD-010 恢复中断事件而不重复模拟交易

用途：在部分成员已完成或成交已落库时安全补完当前事件。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §158–169/218–220/287–293，L3190–3379、L4306–4374、L5314–5395。
- 原文归属与关联：shadow活动屏障恢复；TRD-012/018/030及POR-020共用幂等事实，COM-093通用重启。
- 原文性质与限制：V1崩溃后复用同一ObservationEvent，复核／跳过已完成成员，只补缺成员；Fill已commit但结果未完成时发现既有订单成交并重建同hash，不创建第二笔。提交前失败则相同冻结输入重算得同结果。模拟没有真实交易所UNKNOWN副作用歧义；业务拒绝沿标准BUY释放预留／SELL恢复原仓位，无Fill不假平仓；旧edge不产生新Intent，仅允许同ExecutionRequest技术幂等重试。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §137–142/298，L1968–2052、L4134–4147。重启核对持久成员结果，只补缺失，成交及PnL不能重复；规范hash排除处理时间和DB UUID。

### 结束、证据与追溯

#### SHD-011 按期限、观察数或手动要求结束活动

用途：明确何时停止接收新观察以及如何保留未平仓事实。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §42–55/191–194，L1003–1227、L3785–3853。
- 原文归属与关联：shadow终止；COM-150发起与观察，不能直接沿用EXP-018取消语义。
- 原文性质与限制：V1 MANUAL、END_TIME、CLOSED_OBSERVATION_COUNT；endTimeExclusive按Kline.closeTime上界排除，计数是共同accepted序列。RUNNING手动stop→STOPPING，完成已claim当前事件后COMPLETED/MANUAL_STOP，不再claim下一事件；启动前cancel→CANCELLED，无正式执行证据。默认不强制卖出，结束仓位仍OPEN并用最后accepted close估值；未来主动清算必须另明示模型，不能在本点默加。COMPLETED不可resume，继续观察新活动可留lineage。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §12–20/143–153/299–301，L472–606、L2053–2161、L4148–4174。STOPPING结束当前屏障且不强平再次明确；§20概括CANCELLED为主动取消并保留facts，未明确运行阶段限制，09A启动前cancel／运行中MANUAL_STOP→COMPLETED的详细边界仍保留，命令状态映射需一致化。

#### SHD-012 核验并冻结活动与运行的完成证据

用途：证明所有比较成员观察了同一时段并保留可核查结果。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §43–48/175–187，L1013–1127、L3473–3733。
- 原文归属与关联：shadow完成事实；SHD-015–024指标／评价，COM-153产物元数据支撑。
- 原文性质与限制：V1所有成员有效首末时点和accepted计数一致、结果齐全，才形成不可变Run及Campaign执行快照。按sequence聚合观察和结果、按memberOrdinal聚合Run hash，覆盖定义／模型／规则／最终资金仓位／终止原因；UUID、处理时间、主机、线程与重试次数不影响研究hash，来源差异会影响。COMPLETED只说明执行完整，不等于足够样本／策略优秀／晋升。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §18–19/140–153，L564–598、L2003–2161。正式完成必须无pending、冻结资金或未解决订单成交；最终资金／行情／未平仓与hash一致落库，OPEN/DEEP_HOLD不算缺失。

#### SHD-013 区分业务拒绝与使活动失效的故障

用途：保留真实失败原因，避免把不交易或亏损伪装成系统故障。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §44–48/165–169/188–190/195，L1025–1127、L3295–3379、L3734–3784、L3854–3867。
- 原文归属与关联：shadow失败终态；TRD-011已知无成交拒绝、MKT-015冲突，业务质量由SHD-022–024独立评价。
- 原文性质与限制：V1 HOLD/NO_ACTION、资金不足、模拟订单拒绝或零交易本身不使活动FAILED。成员／参照不可恢复系统错误、事件不一致、持久化或冻结定义／配置／模型hash变化则停止并FAILED；规则revision不可解析或变化不静默切换，应结束／失败后新活动。其他成员残留只作诊断，不算公平完整证据；FAILED不原地RUNNING，修复后新活动保留历史。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §19–20/135–136/151–153，L580–606、L1938–1967、L2121–2161。业务资金／仓位限制拒绝不使Run失败，成员系统故障则破坏完整活动；不得让其他成员继续生成正式可比较证据。

#### SHD-014 查询活动、观察与模拟交易证据

用途：从一个活动追到成员、逐事件结果和模拟仓位订单。

- V1 来源：[09A](../../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §221–229/230–239，L4375–4540、L4541–4710。
- 原文归属与关联：shadow业务查询；COM-150界面、COM-046/057诊断和脱敏，TRD-014/024通用交易查询。
- 原文性质与限制：V1提供活动／成员／Run／观察事件／逐Run结果／执行快照与虚拟资金、仓位、订单、成交查询；通过mode/runScope隔离标准事实。界面明确SHADOW/SIMULATED、实时与恢复来源、requested与effective start、结束未平仓，不造交易所ID。事件after-commit且消费幂等；日志／telemetry只为可追溯与运行诊断，不把每个字段新增编号。
- 证据：09A全文已核，09B相关指标／证据已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 09B查询关联：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §138–140/158–163，L2605–2642、L2919–3026。新增指标／权益曲线、评价定义与逐Run评价查询；证据包查询沿EVL-001与COM-150，规则状态和事实差异分开，N/A与∞不能改0。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §263–271，L3594–3760。明确GET不能隐式启动、推进、补算指标／评价／证据；写入请求与查询分开，SSE at-least-once／revision-aware／resync复用COM-018，不另编号。

### 指标、比较与证据评价

#### SHD-015 从完整活动事实计算并保存版本化指标

用途：使同一段观察的结果可重算、可核验且不被后来行情改变。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §6–10/47–49/97–98/109–125/138–143，L166–292、L940–1002、L1853–1879、L2074–2332、L2605–2695。
- 原文归属与关联：shadow指标；SHD-012执行快照，POR-003/023–026资金／盈亏权威事实，COM-153证据保留。
- 原文性质与限制：V1正式指标只取COMPLETED，FAILED只可诊断，不能生成正常晋升证据；先核对活动／Run hash、连续且唯一的全部观察结果、订单成交、最终资金仓位与守恒。正式完成无PENDING_ENTRY/PENDING_EXIT或冻结资金残留，OPEN/DEEP_HOLD合法。每Run按sourceHash+metricSchema幂等，新公式须新schema/MetricSet且旧证据仍引用旧版。规范decimal、单位和typed缺失／无穷，不依赖当前行情、Champion、账户、可变配置或AI；明确版本化容差，不补造缺失序列。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §157–162/194–200/243–245，L2220–2310、L2706–2793、L3304–3342。确认仅完整Campaign/Run的正式指标、typed值和新schema／新结果，不重写旧引用；诊断摘要不冒充正式证据。

#### SHD-016 量化实时、恢复与延迟观察覆盖

用途：判断证据来自怎样的采集过程而不混入策略收益评分。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §11–16/65–70，L293–397、L1288–1363。
- 原文归属与关联：shadow覆盖指标；SHD-007保存来源，SHD-023按政策判断充分性。
- 原文性质与限制：V1各来源／延迟数量除accepted得到coverage/rate，accepted=realtime+recovery，DELAYED与source交叉而非第三来源。accepted=0为UNDEFINED，不能写0%；正常完成零观察本身不合法。恢复比例反映证据／基础设施质量，不自动表示策略差，也不进入收益公式。事件时段和首末时点均可追溯。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §163–166/302–303，L2311–2367、L4175–4190。再次明确守恒与零分母UNDEFINED，恢复率是基础设施证据而非策略分数。

#### SHD-017 解释收益及结束时未平仓估值

用途：把已实现、未实现和最终权益放在同一可信资金口径下。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §17–23/116–119，L398–521、L2191–2253。
- 原文归属与关联：shadow研究结果投影；POR-003/023–026是资金和盈亏主规则，SHD-011结束不强平。
- 原文性质与限制：V1 totalPnL=realized+unrealized，回报分别除initialCapital>0；CostBasisCapital是三类资金之和，Equity再加unrealized。无外部流入时CostBasis=initial+realized，不能重复扣费。未平仓只按最后accepted closed close及匹配finalMarketReferenceHash估值，不用结束后ticker或今天价格，保留完整来源与版本化容差。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §149–153/167–170，L2107–2161、L2368–2417。与09B一致使用最后accepted close、标准成本资金和权益，不因后续涨价重算结束结果。

#### SHD-018 观察权益曲线、回撤和资金占用风险

用途：看到观察期内损失与资金受占用的程度，而非只看最终收益。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §24–31/122–127，L522–665、L2286–2376。
- 原文归属与关联：shadow研究风险摘要；POR-007资金占用定义，BKT-028历史风险相似但输入域独立。
- 原文性质与限制：V1每accepted事件完成该Run交易／资金更新后一个权益点，含完整1..N序列；用initialCapital作计算sequence-0锚点以保留首根亏损，不冒充市场观察。回撤率及金额保存负值，runningPeak后最负值为最大回撤；水下时长以事件时间到恢复前峰或effectiveEnd计。占用分母是CostBasisCapital而非Equity，统计最大／平均占用及活跃仓数。无intrabar路径重建；Sharpe/CAGR等年化及统计显著性只属未来需定义方法，不凭短窗样本伪造置信度。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §154–156/171–176/304–305，L2162–2219、L2418–2512、L4191–4219。确认initial anchor、结算后权益点、负回撤及事件时间水下时长；未平仓进入曲线，资金占用仍CostBasis分母。

#### SHD-019 统计已结束仓位的交易表现和持仓时间

用途：以完整仓位衡量盈亏，正确表达零样本和无亏损。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §32–42/120，L666–867、L2254–2265。
- 原文归属与关联：shadow交易统计；POR-011/013/023仓位与净盈亏，BKT-026同类统计但不能假定typed协议完全相同。
- 原文性质与限制：V1以logical Position而非Fill为单位，closed=win+loss+break-even，按累计realized净利符号判定；winRate=winning/closed，closed=0为UNDEFINED。grossLoss存损失绝对值；profitFactor有FINITE、POSITIVE_INFINITY（有利润无损失）、UNDEFINED（两者为零），不以大常数或NUMERIC Infinity/NaN代替。closed持仓时长用closedAt-openedAt，未平仓不混进已平仓平均，仅供行为年龄统计。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §177–189/306–307，L2513–2650、L4220–4239。确认logical Position及typed profitFactor，零closed的holding stats也undefined，不填0。

#### SHD-020 解释决定、拒绝与未平仓行为

用途：看清策略为何没有交易、占满资金或留下长期仓位。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §43–49/78–79，L868–1002、L1497–1528。
- 原文归属与关联：shadow行为摘要；STR-065、TRD-003/011及POR-006/014提供结构化事实。
- 原文性质与限制：V1从不可变Decision和Eligibility理由统计BUY/SELL/HOLD/SKIP/NO_ACTION、触发、退出类型、资金不足、利润不足与仓位限制，以及结束OPEN/DEEP_HOLD数量／最老年龄；不解析日志。noCapitalRate=资金耗尽观察数/accepted，不以任意拒绝条数混为分子。行为只是事实，不自动把deep hold等标为坏，是否约束必须显式评价规则。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §190–196/230，L2651–2744、L3124–3141。行为计数取结构化事实，noCapital以观察数为分母，零accepted则UNDEFINED。

#### SHD-021 对照冻结参照计算可解释差异

用途：区分可比较的数值差异、未定义结果和没有参照。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §50–59/80–84/151–157，L1003–1186、L1529–1615、L2809–2918。
- 原文归属与关联：shadow比较；SHD-002冻结参照，SHD-024按命名规则判断，不输出Winner。
- 原文性质与限制：V1绑定Campaign中的comparator identity/runHash/metricHash，验证同schema、时段、观察数及hash、模型、rules和初始资金；条件破坏为INDETERMINATE而非候选FAIL。回报／PnL直接差，负回撤率delta与正幅度delta方向分别说明；胜率双方defined才差，profitFactor只有FINITE双方才数值差，其余保留typed比较。无comparator为NOT_APPLICABLE，不是0或PASS，也不自动选cash/buy-and-hold/current Champion。候选可事实并列，不隐式排名。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §201–212/309–310，L2794–2934、L4246–4265。确认相同比较条件／schema及无参照NOT_APPLICABLE，mismatch不是候选FAIL，候选并列不排名。

#### SHD-022 定义不可变的 Shadow 评价政策

用途：使样本门槛、表现规则和未定义值处理都有明确版本。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §63–64/72–82/135/147–150，L1237–1287、L1381–1583、L2537–2558、L2746–2808。
- 原文归属与关联：shadow评价定义；SHD-023/024分别执行充分性与表现判断，COM-150呈现精确版本。
- 原文性质与限制：V1定义观察数／时长／closed仓位／实时恢复及可选延迟比例、必需参照、可选回报／回撤幅度／profitFactor／无资金比例与参照规则，阈值不硬编码。至少被引用后不可变，推荐创建起即冻结，修改新版本；检查数量非负、最少观察≥1、比例[0,1]与显式undefinedMetricPolicy，不把undefined转0。§149把minRealtime>1-maxRecovery称可能冲突，但两者在来源守恒下都是对realtime的下界，仅此不推出不可能；例如0.95与0.10可同时满足。原例保留为待澄清，不能直接作拒绝公式。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §217–232，L2979–3165。冻结／可配置阈值再次确认，但15K没有修正09B §149覆盖条件示例；该数学问题仍明确保留。

#### SHD-023 先判断观察证据是否充分

用途：避免将样本太少或采集质量不足误判为策略表现失败。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §60–71/85–92/195–200/209–211，L1187–1380、L1616–1755、L3418–3481、L3566–3603。
- 原文归属与关联：shadow证据充分性；SHD-016覆盖、SHD-019closed数及SHD-022政策，COM-150显示原因。
- 原文性质与限制：V1 SUFFICIENT/INSUFFICIENT/INDETERMINATE独立保存，检查accepted数、event-time时长、已平仓数、覆盖率及必需参照；opened不能代替closed，正收益不代表充分，阈值例子不是默认。证据不足总体评价INDETERMINATE，不是表现FAIL；完整性／计算不可用等也不可伪装充分。检查值、阈值和原因可追溯，不让前端按经过天数猜结果。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §213–225/236–237/311，L2935–3091、L3193–3220、L4266–4282。样本不足先产生INSUFFICIENT及总体INDETERMINATE，缺必需参照亦同；不看正收益放行。

#### SHD-024 逐候选按命名规则评价并保留重评历史

用途：解释哪项表现规则通过、失败或不可判断。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §72–98/107–108/128–129/144–148，L1381–1879、L2030–2073、L2377–2408、L2696–2779。
- 原文归属与关联：shadow评价；SHD-022政策与SHD-023充分性，EVL-001只组装证据，生产决定另在evolution。
- 原文性质与限制：V1每candidate独立PASS/FAIL/INDETERMINATE，comparator不自动生成晋升评价。充分后检查回报、回撤绝对幅度、profitFactor、无资金比例及参照规则；必需指标未定义时按显式INDETERMINATE/FAIL/IGNORE_IF_NOT_REQUIRED，正无穷可数学满足profitFactor下界但保留typed状态。保存逐check实际值／阈值／参照／证据／理由及有序hash，同输入／定义幂等，新定义生成新结果不覆盖旧版。PASS仅满足该规则，不自动Champion/Live；不隐藏综合分数。充分后若明确FAIL和required metric不可判并存的总体优先级原文未完整明确，15K仍未补明；不足总体INDETERMINATE的先行语义已明确。
- 证据：09A/B全文及14G必要界面已核，15K已对照，本组必要关联已核，具体差异见C。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §226–245/312–315/319，L3092–3342、L4283–4341、L4366–4497。默认推荐required undefined→INDETERMINATE，REQ-051保留显式兼容policy；§235/236与REQ-052仍未列出充分后FAIL和不可判并存的精确总优先级，不推定已解决。

## C. 必要关联与待核实

- 共享模拟模型、事件时价、标准订单成交、费率、滑点和预算分别补到TRD-028–033，未来复杂模型／时点沿TRD-036/038；不重复创建Shadow手续费或每个DTO／字段功能。
- 03C/03E恢复不发布新Live机会与09A恢复观察链的公共投递／准入契约在15K核对后仍未完整明确；既有MKT-016仍保留实盘边界。09A价格tick保守舍入与06B不机械舍入MARKET Fill的假设差异集中TRD-032。
- 同候选身份跨Run的hash投影、SKIPPED成员能否满足成功屏障等细节15K已关联但未完全补明，不自行填合同。09B指标、充分性、比较已提取为SHD-015–024；通用晋升证据包按09B推荐归属先落EVL-001，10A/15L资格／请求／批准已关联；EVL-001保留09B推荐evolution与15K示例shadow builder的原归属差异。
- 第4步关联：EVL-021/022对完整验证链的阶段要求，比SHD-003独立活动准入严格，不能反向规定全部Shadow都先有研究PASS；EVL-001可表达缺项的包、EVL-003资格与EVL-005个人确认也不等于本域SHD-024规则通过。RSH-014/018/023需要同条件／来源／独立证据判定，不能用另一个未来窗口当同场反事实，也不能假设V1同Campaign支持不同成本模型。
- 共性关联：COM-085/087/093任务／容量／恢复不覆盖逐观察屏障；COM-101研究冻结配置、COM-127/128留存引用、COM-150/151/153界面／验证链／产物及COM-190事件时间保持各自主位置，COM-194–206/227/228只有验证义务。结束停止不自动平仓、观测充分不等晋升与Live启用均已对照，未复制资金／指标公式为共性功能。
- 24点按活动／隔离／观察／恢复／指标／评价分别可讨论，字段和算法未增编号。保留排序hash、数据修订条件、SKIPPED屏障、停止状态适配、覆盖阈值示例、混合失败／未知优先级及证据builder边界等原文缺口；本组完成不代表项目总检查完成。
- 09A/B和15K旧任务、测试、验收和报告仅作来源，没有执行业务开发或旧命令；未来能力与非目标不等于本轮批准延期或取消。

## D. 讨论位置

本组及全局检查见[INVENTORY](../INVENTORY.md)，首卡进度与停点见[STATE](../../STATE.md)；没有产品取舍结论。
