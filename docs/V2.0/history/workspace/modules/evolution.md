# evolution 功能讨论稿

## A. 模块简介

用途：组织候选演化和晋升依据，最终管理正式版本切换与回退；09B证据聚合、10A晋升／回退、11B变更计划／引擎、11C验证循环及11D/E研究关联已提取；14H界面已对应COM-160/165，第4步本组关联／归属／可讨论性已核，全局结果见[INVENTORY](../INVENTORY.md)。

原文职责边界：09B推荐evolution通过backtest、experiment/research、shadow公共接口组装通用PromotionEvidence，Shadow指标／规则仍归shadow；旧材料条件性允许先经shadow.api提供Facade，不是已批准V2架构。个人使用方向按DIR-001，多人审批权限不继承。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；本点依据09B与15K全文，10A L1–5259全文已提取、11A/B/C全文已提取，15L L1–5223已全文对照。具体功能均未讨论，无批准方案、确认依据或方案修订。

## B. 功能树

### 跨研究阶段的证据

#### EVL-001 组装并查询不可变的晋升证据包

用途：把候选的版本身份和各阶段证据连成可核查来源链，交给后续晋升判断。

- V1 来源：[09B](../../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §99–108/134–137/140/146/155–157/163/228–233，L1880–2073、L2505–2604、L2631–2642、L2729–2745、L2869–2918、L3007–3026、L3733–3799。
- 原文归属与关联：09B推荐evolution聚合，通过SHD-012/015/024、BKT-024/031、EXP-035/044读取冻结结果；COM-150/151/153负责证据展示与产物保留。shadow只提供公共证据，不反向循环依赖。
- 原文性质与限制：V1证据包绑定StrategyVersion/definitionHash、ConfigSnapshot/hash、runtime revision及Backtest、Walk-Forward、Robustness、Shadow活动／Run／指标／评价／参照身份和hash，统一evidenceSchema和canonical hash；只组合冻结引用，不重跑、不把各域指标揉成可变总表。缺前序研究如实标missing，不造空hash；是否允许缺项进入Gate由后续policy决定。创建后append-only，新证据新snapshot且旧包保留；查询列表／详情及来源链。Shadow PASS只记录其规则通过，不设置approvedForChampion、不启Live；AI可只读解释但不可改指标、评价、hash或执行晋升。
- 证据：09B全文明确聚合用途及条件性归属，10A已关联，15L已关联，11C完整验证入口及11E受控研究关联已核。讨论：未讨论。
- 15K关联：[15K](../../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §8–9/246–259，L349–415、L3343–3540。证据hash明确含missing-evidence typed states，缺项政策仍交后续Gate；§8示例把builder放shadow.application，与09B §136/235的条件性evolution聚合安排并存。此为原文实现边界差异，本稿按功能用途保留同一主点，不宣布架构已统一。
- 10A关联：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–21/23–27，L388–451、L468–573。Gate只取既有不可变包，不临时重拼latest evidence；10A推荐政策要求完整研究链，和09B允许包表达missing并不矛盾，能建包不等于能晋升。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §17–22/27–30，L613–735、L795–858。只读取冻结身份／hash／状态，不重算研究。必需证据missing与来源损坏区分，完整来源的Shadow不可判且必需PASS未满足仍为Gate不合格。
- 11C关联：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §104–107/200–204/287，L1651–1690、L2981–3020、L4033–4050。11C验证链仅在Outcome VALIDATED且完整Shadow证据时交接构建正常包，仍受09B/10A自检；该入口比通用包可表达missing更严格。Loop不自动建PromotionRequest/Approval、不改Champion；人工请求另走EVL-004，不把证据交接当生产批准。

### 晋升门槛、请求与个人确认

#### EVL-002 定义版本化晋升门槛

用途：明确什么证据及适用条件可以进入个人批准环节。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–27/61–68/183–191，L388–573、L1182–1331、L3323–3468。
- 原文归属与关联：evolution政策；EVL-001冻结证据，SHD-024/EXP-044/BKT-031提供各自已算评价。
- 原文性质与限制：V1 Policy创建后不可改，规则变更新版本。推荐要求目标SHADOW、Backtest/WF证据、Robustness PASS、Shadow证据与PASS及hash完整；参照、证据年龄和runtime匹配等为明确配置，不重复各研究指标公式。多人请求者／审批者分离、不同审批人和未来quorum已按DIR-001排除；不能因此删掉个人显式确认、准确证据和可追溯来源。具体门槛尚未获用户采用批准。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §11–16/19，L501–612、L651–676。政策版本／hash覆盖结果相关规则，不能原地改历史；原production请求者分离属于DIR-001已排除多人分权，不新增审批人功能。

#### EVL-003 按冻结证据解释晋升资格

用途：逐项说明证据通过政策、明确不合格或无法可靠判定。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §22–37/64–68/196–211/293，L452–753、L1244–1331、L3536–3727、L4503–4698。
- 原文归属与关联：evolution Gate；与SHD-024的PASS及EVL-005个人批准分离，COM-026展示来源。
- 原文性质与限制：V1输出ELIGIBLE/INELIGIBLE/INDETERMINATE及逐check实际／期望／来源hash和理由。必需证据缺失或完整来源的Shadow未PASS为不合格；源损坏／hash错／不可解析为不可判，§200明确Shadow INDETERMINATE若仅未达PASS按INELIGIBLE，源完整性损坏则INDETERMINATE。纯评价不查当前Champion、Live开关或账户、不重跑研究；hash含证据／政策和有序结果，排除UUID／evaluatedAt。10A §293 Task2要求动态runtime输入snapshot但§35仅写Evidence+Policy；15L已补显式上下文与hash规则，见下。混合FAIL与不可判总优先级尚无完整表，不猜。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §31–39/192–198，L859–1031、L3437–3511。明确PromotionGateEvaluationContext含runtimeRevision、evidenceAgeAsOf及contextHash，只让政策实际使用的动态项进入check facts；同Evidence+Policy+resolved Context保证相同结果／hash。evaluationHash含适用contextHash与有序检查，evaluatedAt不直接入hash，时间以canonical实际检查事实进入。证据参考时间明确为包createdAt，改源事件时间须新语义；strict runtime不匹配为INELIGIBLE。此补清10A动态输入缺口，但FAIL与完整性不可判并存的总优先级仍未完整定义。

#### EVL-004 创建绑定确切证据和预期正式版本的晋升请求

用途：避免批准期间证据或当前正式版本变化后悄悄换掉目标。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–21/38–45/169，L388–451、L754–913、L3098–3118。
- 原文归属与关联：evolution请求；EVL-003资格，STR-008提供当前Champion与修订，EVL-008失效处理。
- 原文性质与限制：V1只有ELIGIBLE才创建PENDING_APPROVAL，无DRAFT请求；目标／证据／Gate／政策及hash、expected Champion identity/revision与发起来源构成不可变core，服务器从Gate反查事实而非相信客户端hash。新证据要新请求，不能改旧pointer；同target+evidenceHash+policyHash只一个active请求。首次Champion允许expected=null，版本示例不作为实际默认。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §41–52/172–174，L1066–1328、L3061–3112。冻结Gate上下文所形成的评价hash及expected Champion；首次null/revision0。客户端hash只供并发预期，服务端重载权威事实，不能客户端指定HUMAN冒充确认。
- 14H关联：[14H](../../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §125–127，L1953–1972。演化界面仅按正式capability查看／创建请求，不直接执行Promotion或Champion切换，沿COM-165，不把create Request等同批准。

#### EVL-005 由个人明确批准这一次版本变更

用途：在看到准确影响后确认精确请求，留下可以核对的批准依据。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §46–58/170/175–178/183–191，L914–1147、L3119–3132、L3184–3253、L3323–3468。
- 原文归属与关联：evolution个人确认；COM-002明确命令、COM-026版本证据、COM-047操作来源。
- 原文性质与限制：V1仅可信HUMAN actor可approve，AI、计划任务、研究完成回调或SYSTEM只能辅助评价／标失效，不能自动批准。批准绑定requestCoreHash、证据／政策／目标和expected Champion，旧批准不能用于未来请求。界面明确旧版本退役、目标成为Champion、仓位不迁移、Live不自动开启，必须显式点击；不是默认动作。推荐approve-and-execute本地事务，APPROVED可为短暂状态；原多人分权和未来多审批不继承，个人确认本身未被DIR-001排除，具体交互仍未讨论。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：本点未整体确认；关联记录时间2026-10-23 19:50:38Z，[STR-007/r01](strategy.md#str-007--r01-确认记录)第03–04项已采用切换／回退须个人确认；具体证据、检查政策和执行方案未整体批准。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §62–76/177–180，L1457–1688、L3143–3246。HUMAN必须由可信服务端ActorContext解析，不可信客户端自报；系统只可评价／探测失效。旧M9/M10生产身份接入安排只保留历史来源，不能据此在个人新方案自动要求企业SSO/RBAC或放宽确认。界面分别呈现批准事实与切换事实。
- 14H关联：[14H](../../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §108–111，L1736–1782。研究继续Human Gate是独立范围，不可转换为本点正式晋升批准；研究界面COM-164明确说明。
- 12A关联：[12A](../../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §151–158，L2510–2612。请求与批准各留真实个人快照及exact request/evidence/gate hashes；12A虽列PROMOTION_EXECUTE为Human-only，§153明确允许10A批准后内部SYSTEM执行但必须保留Human治理批准和SYSTEM实际来源。这支持现有批准后原子执行分层，不把SYSTEM称批准者；单人可自请求自批准且不虚称两人，strict多人分离按DIR-001排除。

#### EVL-006 在切换前重新核对请求与证据的适用性

用途：阻止已经过期、对象变化或研究运行代码不再适用的请求执行。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §59–69/93–94/204–210/244–247，L1148–1355、L1772–1802、L3649–3713、L4061–4114。
- 原文归属与关联：evolution最终检查；EVL-002政策、STR-009代码身份、STR-007/008生命周期，COM-058时间事实。
- 原文性质与限制：V1确认仍pending、目标同策略且SHADOW、证据可解析且hash不变、Gate／policy hash一致、expected Champion和单Champion约束可保持；不重跑Backtest/WF/Shadow。若有年龄上限，在请求时与批准时都检查，age==max合法；10A推荐以证据包createdAt作参考，未来改源事件时间须policy/schema升级。strict runtime须与当前可执行修订匹配；缺代码来源不可猜。目标／冠军变化或过期按EVL-008失效，定义／配置hash不匹配视完整性问题。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §89–93，L1849–1928。批准前在策略锁内重核身份／hash／expected状态，年龄以当前QspClock复核、strict runtime复核；变化则提交STALE事实并返回typed结果，不产生Approval或切换，也不重跑研究。

### 受控切换、终态与历史

#### EVL-007 原子执行获准的正式版本切换

用途：让一次成功批准只产生一次一致的当前版本变更。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §7–17/54–58/70–92/150–162，L199–387、L1054–1147、L1356–1771、L2803–3008。
- 原文归属与关联：evolution协调批准／执行；strategy公共生命周期命令权威修改STR-007/008，不由evolution直写私有仓库。
- 原文性质与限制：V1普通晋升只SHADOW→CHAMPION，旧Champion同时RETIRED；首次可无旧Champion，每strategy最多一位。锁策略范围并重读权威状态，同一事务保存批准／切换、pointer与revision+1、execution／审计／after-commit事件；失败整体不留半切换，失败审计在回滚外可靠记录。重复同命令或同请求返回既有成功，不重复revision／逻辑事件；并发不同目标只一个可依原expected成功。不能依赖Redis正确性或在事务调用交易所／AI／外部消息；成功事件不生成交易或自动启Live。缓存查询与已准入订单边界沿STR-008和TRD-004/009。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：本点未整体确认；关联记录时间2026-10-23 19:50:38Z，[STR-VERSION-001](../../DECISIONS.md#str-version-001--r01正式版本切换与旧仓运行边界)承接已采用的检查后切换、旧版退役且不自动实盘、当次判断不换版与旧仓不迁移；事务／并发／失败实现仍未批准或验证。 后续关联（2026-10-23 19:55:17Z）：[STR-VERSION-001/r02](../../DECISIONS.md#str-version-001--r02暂停沿用禁用不单独清空正式版)已确认暂停沿用禁用、不独立清空正式版，仅补操作边界，本点完整方案仍未确认。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §77–104/152–160，L1689–2101、L2767–2891。确认DB权威、策略范围锁及统一锁序、同事务pointer/status/revision和批准／执行／outbox；同请求重复返回既有成功，不同旧预期请求STALE。核心事务失败不可伪造成功审计，缓存失败不回滚已commit状态。
- 10F关联：[10F](../../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §88–94/176–186，L1405–1487、L2504–2648。Champion存在／晋升已执行不等于实盘上线许可；上线还核promotion lineage/hash/runtime及旧仓位来源exit可解析。LaunchAuthorization绑定Champion/revision，变化需新delta验收／授权；旧仓位继续originating策略，正式上线能力在COM-167–176。
- 12P关联：[12P](../../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §222–225/337–340，L3523–3574、L5242–5283。Champion ACTIVE不等Live enabled，切换使旧就绪context失效；已有Position保持origin，新上线完成不自动扩symbols/timeframes或再切Champion，盈利证据由原晋升链评价，不在12P重复评分。

#### EVL-008 识别失效请求并要求重新准备

用途：让旧批准对象不会覆盖用户后来已切换的正式版本。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §43–44/88–94/179，L860–893、L1681–1802、L3254–3269。
- 原文归属与关联：evolution请求失效；EVL-004冻结core和EVL-006复核，COM-026显示。
- 原文性质与限制：V1 expected Champion改变、目标生命周期改变、证据过期或strict runtime变化使请求STALE；STALE终态不可再次批准，需新GateEvaluation/Request，不能把expected偷改为最新。并发两个请求都基于V1时，先成功者V1→V3后，另一请求不应无声V3→V2；界面禁用批准并说明重建原因。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §53–55/93/175–176/181，L1329–1371、L1915–1928、L3113–3142、L3247–3259。GET不能隐式标失效；命令最终复核必做，可选后台维护只作提前检测，不能取代批准时检查。失效提交不产生批准，换commandId不能复活STALE。

#### EVL-009 拒绝或撤销尚未执行的晋升请求

用途：结束当前变更意图而保留候选继续观察和全部记录。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §95–101/171–172，L1803–1904、L3133–3156。
- 原文归属与关联：evolution请求决定；EVL-011保留审计，STR-007候选状态并不随拒绝自动改变。
- 原文性质与限制：V1个人可对PENDING请求reject或cancel，记录actor、时间、结构化原因及可选comment；请求变REJECTED/CANCELLED，目标不自动SHADOW→RETIRED。已EXECUTED不能撤销请求来抹掉已发生切换，需另走回退；comment不供确定性Gate解析。原“创建者／授权operator”分权不继承，必要的个人来源确认仍保留待讨论。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §56–60，L1372–1431。拒绝／撤销只作用pending请求，候选保持SHADOW继续采证；评论不控制状态／Gate，已执行不能用cancel擦除。

#### EVL-010 经新确认回退到曾正式使用的不可变版本

用途：在需要恢复旧策略时完成新的可审计切换并保留历史。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §102–119/173–174/182，L1905–2218、L3157–3183、L3305–3322。
- 原文归属与关联：evolution专门Rollback用例；STR-007受控RETIRED→CHAMPION例外，STR-010及POR-016旧仓位继续归属。
- 原文性质与限制：V1目标同Strategy、曾CHAMPION、当前不可变且定义／配置有效、runtime兼容，不能任意DRAFT或从未正式使用版本。独立RollbackRequest/Policy、新HUMAN批准与当前Champion修订核对，不复用旧批准、不伪造新晋升研究证据；原文允许无需重跑完整研究链，但必须保留历史、原证据如有、当前原因与兼容检查。原子当前→RETIRED、目标→CHAMPION并revision+1，失败不半切换；不强平、不迁仓、不重置资金／PnL／仓位计数，也不自动启停Live。原文对象例外不自动批准整个回退方案；本次局部产品确认见下方关联。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：本点未整体确认；关联记录时间2026-10-23 19:50:38Z，[STR-007/r01](strategy.md#str-007--r01-确认记录)第04项已采用同策略曾正式使用旧版经兼容检查及新确认回退；[STR-010/r01](strategy.md#str-010--r01-确认记录)第07项旧仓仍按原版退出。完整Rollback政策与是否重跑研究链仍未采用。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §135–151，L2522–2766。专门回退请求／新个人批准／expected修订、相同策略曾Champion与runtime兼容；同事务切换并保留全部历史，不复用批准或伪造新研究证据，不迁仓／平仓／重置资金。

#### EVL-011 追溯晋升与回退的请求、依据和实际结果

用途：知道一次正式版本变更由何人、依据何证据及为何执行。

- V1 来源：[10A](../../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §79–84/99–101/131–139/163–167/175–182/192–195，L1513–1626、L1860–1904、L2384–2555、L3009–3080、L3184–3322、L3469–3535。
- 原文归属与关联：evolution流程记录；STR-008提供当前版本／历史入口，STR-011版本来源，COM-047通用操作审计与COM-026展示。
- 原文性质与限制：V1请求／Gate／批准／执行／回退／lifecycle追加保留，可按单策略单调sequence与championRevision追到from/to、actor、reason、证据与请求。禁止硬删已引用版本及相关记录；可选previousRecordHash链检测意外改写，不冒充数字签名。成功commit后最小identity/hash事件，允许投递重复但消费者幂等；可查失败、拒绝、撤销与失效，不将日志替代业务事实。日志脱敏与低基数诊断沿共性规则。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11A–E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15L关联：[15L](../../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §96–100/123–134/167–189，L1955–2052、L2347–2521、L2995–3386。查询及typed命令沿原主点；逐策略sequence/revision、可选hash链与after-commit幂等事件保留，不把前端只读GET变工作流推进。诊断低基数与凭据脱敏沿COM-046/057。

### 从AI建议生成待验证草稿

#### EVL-012 校验AI策略提案并物化新草稿

用途：把研究建议转成有来源的DRAFT供后续验证。

- V1 来源：[11A](../../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §89–96/169/198–203，L1493–1612、L2545–2560、L2904–2964。
- 原文归属与关联：evolution候选形成主记录；ai生成产物AIR-006、research复核RSH-005，strategy STR-002/005创建／冻结，COM-160界面。
- 原文性质与限制：V1提案明确base、definition/config/indicator/signal/exit变更、理由／evidence／tradeoffs及validationPlan；校验同strategy、base存在、schema/支持calculator/参数及无越模块引用，无Live/risk/gateway修改。通过显式controlled command带artifactId/hash/review状态创建新DRAFT，base/schema变更则拒绝；不改原版本，保存artifact/session/evidenceSetHash。AI不能直接造CANDIDATE/SHADOW/CHAMPION，冻结／验证分开；Java代码建议只作文本，不自动commit应用。11B Mutation Engine详规已补EVL-013–019。
- 证据：11A全文已提取，14H界面已关联；11B/C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论，无确认方案或批准依据。
- 11B关联：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §145–170/188–193/211–220，L2247–2601、L2839–2925、L3153–3264。Plan VALID+Application APPLIED+result validators PASS+来源和review有效才经strategy公共CreateDerivedDraft；只DRAFT，不改base/旧仓/Champion，不触发Live reload。重复plan/application返回相同derived id，创建DRAFT必须带lineage和物化引用；崩溃凭idempotency/lineage关联既有DRAFT，不重建。原文推荐同事务或可靠补偿/outbox，事务不跨network。冻结、验证与生产晋升仍独立。

### 确定性策略变更

#### EVL-013 把明确变更建议登记为有来源的演化提案

用途：区分一次具体候选变更与参数空间研究。

- V1 来源：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §5–25/181–193/199–205/229–232，L273–637、L2725–2925、L3000–3077、L3371–3418。
- 原文归属与关联：evolution提案；AIR-006产物、RSH-005复核、RSH-011范围研究。
- 原文性质与限制：V1允许AI_ARTIFACT/HUMAN_RESEARCH/SYSTEM_RESEARCH同一typed流程。AI来源必须candidate proposal artifact、默认VALIDATED并满足review政策，解析后不可变，修改要新artifact/proposal；来源保留session/evidenceSetHash及每operation合法证据。SINGLE_CANDIDATE及有限STRUCTURAL_VARIANT只生成一个具体plan；range/set/grid必须走Experiment，不藏范围在单候选。每proposal独立审阅，超单session数量显式reject而非只取前N或AI排名第一；VALID仅基础schema/identity/lineage合法。允许base生命周期由policy决定，原推荐冻结版本且默认可研究DRAFT base；DRAFT可变时必须以snapshot/hash复核，不沿用“base永不变”假设。rationale/tradeoffs非运行时事实，validationPlan不自动启动研究。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-014 版本化允许的策略变更范围与限额

用途：控制研究能改变多少内容及哪些内容必须保持原样。

- V1 来源：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §26–36/59–70/97–101/234–235/263–266，L638–792、L1092–1259、L1578–1651、L3438–3455、L3850–3896。
- 原文归属与关联：evolution MutationPolicy；strategy domain validators权威，COM-101/106配置治理已有主记录。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED，ACTIVE不可改，按明确scope推荐单ACTIVE。限定typed operations/targets、indicator allowlist、参数bounds、结构操作／组件／每session proposal预算；边界不是“最优范围”或Live RiskPolicy。保护身份／状态／runtime修订／账户资金绑定／生产控制风险／执行设置及凭据，不允许generic reflection/JSON Patch。dataset/fee/slippage/初始资金/execution/rules/clock/seed等研究条件不可偷偷mutation，以保持实验对照。初始missing ACTIVE阻止物化；已冻结plan应用旧policy见EVL-017的原文差异。技术开关可分别关闭mutation和materialization，不影响Live，不据默认关闭决定取消功能。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-015 生成确切的类型化策略变更计划

用途：在应用前明确每项允许变化及其预期旧值。

- V1 来源：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §37–58/71–101/102–109，L793–1091、L1260–1651、L1652–1773。
- 原文归属与关联：evolution计划；STR-004/023等已有定义／指标／信号／退出语义。
- 原文性质与限制：V1正式操作SET_CONFIG_VALUE、UPSERT/REMOVE_INDICATOR_REQUIREMENT、SET_SIGNAL_WEIGHT/PARAMETER、SET_EXIT_MODE/PARAMETER；typed target/value与绝对目标值，decimal规范化，不相对叠乘。推荐expectedOldValue，不符则STALE_BASE；同semantic target多改或同indicator增删冲突，canonical顺序不依输入list。VALID后operations不可改；绑定base definition/config、policy/capability hash、engine/schema和有序operations。Indicator UPSERT完整显式定义不隐藏merge，REMOVE不存在默认invalid、仍被signal引用则失败，新增未用指标按policy警告或拒绝。权重不静默归一化，须明确全部受影响值；只改合法参数，不改变Signal Edge/status、退出算法或注入未定义stop-loss，既有05F未来退出功能不被本限制取消。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 11D关联：[11D](../../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §83–86/106–108，L1303–1356、L1638–1671。11D研究component增删必须路由本引擎，但11B §38正式operation无明确signal component结构增删，只有indicator增删及signal权重／参数；所需映射仍未定义，不自行增加operation或把权重0当完全移除，见RSH-017。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §94–107，L2041–2294。§102示例SET_PARAMETER/ADD_INDICATOR/REMOVE_INDICATOR/UPDATE_SIGNAL_WEIGHT/UPDATE_SIGNAL_THRESHOLD/UPDATE_EXIT_PARAMETER/ENABLE_COMPONENT/DISABLE_COMPONENT，与11B §38七类正式操作命名及能力不一致，却同时要求只实现11B正式操作。尤其enable/disable及11D成分增删不能据示例自动扩充，保留映射缺口；不另拆操作字段成功能。

#### EVL-016 检查变更计划和结果的合法性及兼容情况

用途：知道变更为何可研究、明确无效或因证据不足无法判断。

- V1 来源：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §63–81/110–115/129–137/188–198/211–215，L1149–1389、L1774–1863、L2036–2144、L2839–2999、L3153–3205。
- 原文归属与关联：evolution预校验／结果兼容；复用strategy各纯validator及指标能力元数据，BKT-005后续核数据warmup。
- 原文性质与限制：V1 pre检查base/hash、source/review、policy、typed值／bounds／budget／冲突／expected值及结构；VALID/INVALID/INDETERMINATE分开，缺capability或不可验证base为不可判。post复用Strategy/Indicator/Signal/Exit/Config validators，显示runtime支持与warmup before/after，不能伪造runtime revision。warmup重新计算，Engine不查Dataset，后续Backtest检查足量预热；兼容通过只表示可研究，不说明绩效。物化前重核review未撤销、base存在、result validators与engine受支持；旧capability不可重建则不能偷换新registry，要新Plan validation/application。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-017 确定性应用计划并保存语义差异

用途：对同一组冻结输入得到可重复的候选定义结果。

- V1 来源：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §116–144/206–215/226–232/239，L1864–2246、L3078–3205、L3331–3418、L3492–3501。
- 原文归属与关联：evolution纯MutationEngine；EVL-012才持久物化，COM-160展示结果。
- 原文性质与限制：V1 frozen base/plan/policy/capability与engine版本输入相同则status、result hashes、semantic diff、compatibility/applicationHash相同；无I/O、AI、时钟、随机或运行Strategy/Backtest。APPLIED合法有变化，NO_OP无变化，REJECTED业务非法有typed原因，FAILED仅内部异常；diff事实不打better/worse盈利分。结果semantic fields不可改，derived引用只写一次，同plan一个authoritative application；算法／ordering／canonicalization改变须新engine版本。重试使用frozen policy而非当前active，§210明确旧policy只须仍可用，不必当前ACTIVE；但§31“无ACTIVE阻物化”与§211最终物化条件是否允许retired政策未完整统一。§213缺旧capability写INDETERMINATE/cannot apply，而application status未含此态，究竟由validation层表达还是另有适配尚未明确，当前不补枚举。未来随机演化仅有独立seed/operator/population设计要求，未成为V1算法。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-018 识别无变化或语义重复的候选结果

用途：避免重复建议堆积相同版本或绕过生命周期。

- V1 来源：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §120–126/160–166/240–243，L1934–2002、L2433–2532、L3502–3555。
- 原文归属与关联：evolution去重／strategy版本查询，STR-011来源，EVL-012物化。
- 原文性质与限制：V1 definitionHash与configHash均等base为NO_OP，默认不建新版本。同strategy/definition/config语义DRAFT若生命周期允许可复用并追加来源／evidence关联；已有非DRAFT返回SEMANTIC_VERSION_ALREADY_EXISTS及链接，不能另建clone绕过其状态。AI label不成为权威human version，命名由strategy policy生成／校验。原文警示历史模型可能有例外，不轻率加语义三元组DB唯一；推荐application查找与invariant验证，跨不同plan同时产生相同结果的原子去重契约仍需后续确定。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-019 预览策略变更而不创建或保留版本

用途：先查看真实算法会产生的变化和警告再决定是否生成草稿。

- V1 来源：[11B](../../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §223–225/244–254，L3298–3330、L3556–3728。
- 原文归属与关联：evolution可选preview；COM-160展示，EVL-012正式物化。
- 原文性质与限制：V1可提供non-binding preview，用与正式apply同一Engine，不持久StrategyVersion、不reserve名称／版本、不授Candidate状态。显示typed old/new、policy bound、semantic diff、warmup和兼容；不展示伪造盈利／胜率，AI预期必须标non-measured。按钮明确Create DRAFT，只有review满足、Plan VALID和Application APPLIED才可物化，range另导Experiment DRAFT。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C已关联，11D/E及本组必要共性关联已核，具体差异见C。讨论：未讨论。

### 候选验证与有界演化循环

#### EVL-020 准备并启动有界的候选演化研究

用途：明确本次研究的初始候选、共同条件与允许的自动化范围。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §18–48/145–151/219–220/254–258/264–267，L464–939、L2215–2307、L3171–3190、L3595–3646、L3721–3795。
- 原文归属与关联：evolution活动定义；STR-005冻结，EVL-014变更政策、AIR-001模型研究、RSH-005复核。
- 原文性质与限制：V1 Campaign定义包含strategy、初始候选、验证计划、research conditions、mutation/AI policies、预算、停止及代际政策；READY后不可改，同语义定义可另建新campaign。初代来自人工DRAFT/CANDIDATE、11B或Experiment派生版本，PRIMARY参与验证、REFERENCE只作基线，稳定ordinal无WINNER角色。MANUAL_RESEARCH逐次物化显式人工；BOUNDED_AUTOMATED_RESEARCH只可按已批准policy调度研究／review／合法变更／DRAFT及允许的冻结，默认proposal仍需human review；不产生生产授权。READY表示定义／预算／候选／条件／计划合法，COMPLETED不代表找到好策略；FAILED仅活动级系统或完整性问题。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 11E关联：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §26–27/69–80/209–217/280–285，L603–648、L1212–1387、L2920–3007、L3708–3806。ResearchProgram可作为上层调度EVL验证循环，正式候选Freeze／review／预算规则仍要满足，不复制演化引擎。11E只交PromotionEvidence，不创建／批准请求；三种research autonomy与11C MANUAL/BOUNDED执行模式不是同枚举，须明确配置映射。

#### EVL-021 冻结候选验证计划及每阶段研究条件

用途：让后续评价始终针对同一候选和明确的测试条件。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §5–6/27–31/49–54/184–194，L266–304、L621–704、L940–1026、L2747–2892。
- 原文归属与关联：evolution验证定义；BKT-014/015、EXP-020/023和SHD-001各域研究条件。
- 原文性质与限制：V1默认BACKTEST→WALK_FORWARD→SHADOW三个required阶段，不允许跳过历史验证直接Shadow。每阶段固定evaluator／最低证据／预算／timeout／advance policy及condition fingerprint；精确version/definition/config身份和runtime保持一致，跨阶段类型不同也不得拼错候选或不兼容环境。运行期不改fee/dataset/capital来冒充策略改进；runtime改变默认暂停／结束并新Campaign。更换阈值或evaluator建新Plan／新评价记录，旧证据保留，可复用immutable metrics但不偷换原评价。11C要求固定候选身份，而08系通用Walk-Forward可逐窗选择不同候选；此链路如何约束候选集或证明评价归属尚未完整说明，不能把任意多候选OOS都当单候选证据。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §117–142，L2438–2818。沿已有exact candidate验证计划、BT→WF→Shadow默认全必需、stage completed与评价分离，AI无权直接freeze或覆盖进阶。仍未给出08系逐窗多候选OOS怎样归属单候选的完整桥接；VALIDATED只可建证据，不新建PromotionRequest。

#### EVL-022 按阶段运行验证并收集权威证据

用途：把已有研究工具串成可追溯验证链而不重复计算指标。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §55–64/75–103/187–199/225–234/264–270，L1027–1156、L1276–1650、L2781–2980、L3248–3366、L3721–3832。
- 原文归属与关联：evolution编排；Backtest/WF/Shadow引擎和评价分别沿BKT、EXP、SHD主记录。
- 原文性质与限制：V1通过公共命令／事件启动并读取下游终态，保存精确Run/Metric/Evaluation/hash及check的不可变阶段证据；StageRun COMPLETED只是下游终态且导入证据，不等于PASS。WF必须用其OOS／Robustness，NO_SELECTION=CASH语义不变。Shadow入场可完成CANDIDATE→SHADOW但hash不变；同代推荐待WF decisions齐全后冻结成员，同起点／序列／模型／虚拟资本，不允许late join，错过需新活动／计划。并发受resource policy及下游backpressure约束，同优先级按generation/candidate/stage稳定排序，完成速度不改变评价。阶段超时按原因不可判或执行失败，不直接FAIL。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-023 根据证据决定继续、停止或等待复核

用途：明确候选为何进入下一阶段以及为何停在当前阶段。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §59–74/78–92/100–103/196–199/205–209，L1078–1275、L1315–1502、L1593–1650、L2907–2980、L3021–3079。
- 原文归属与关联：evolution StageAdvancePolicy；各域evaluator仍权威，COM-151显示阶段。
- 原文性质与限制：V1版本化规则默认PASS→ADVANCE、FAIL→STOP、INDETERMINATE→HOLD_FOR_REVIEW。FAIL要求证据有效充分且违反必需规则；缺样本／证据／必需指标／条件不兼容单列不可判，NOT_APPLICABLE只用于计划显式optional条件。AI只能建议，不直接推进；系统执行失败独立，不表示策略差。未运行阶段NOT_RUN不能伪装FAIL。若同时存在FAIL与不可判check，本段未给完整聚合优先序；Candidate状态表无HOLD_FOR_REVIEW而部分段落如此称呼，须区分advance decision与candidate状态，仍待明确映射。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-024 处理验证等待中的个人复核

用途：对证据不足或执行故障选择明确的下一步并保留理由。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §69–74/247–252/285–286，L1196–1275、L3499–3567、L4013–4032。
- 原文归属与关联：evolution复核队列；不同于RSH-005产物review和EVL-005生产晋升批准，COM-164/165展示。
- 原文性质与限制：V1可停止候选、对系统故障有界重试、建立新验证计划或等待新证据，逐个保存actor/reason/evidence；可批量等待，不能批量抹掉个别决定。默认建议等待复核时暂停generation。普通人工override不把FAIL变PASS，改规则须新evaluator／新证据；界面无Mark PASS。HOLD的恢复／终态record关系需与EVL-023/033一起明确，不能原地篡改已终态结果。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-025 限制演化研究的代数、候选和资源消耗

用途：让一次自动研究不会无限生成版本、运行任务或调用模型。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §53–54/113–119/160–162/231–234/427–430，L996–1026、L1775–1873、L2423–2482、L3322–3366、L5042–5100。
- 原文归属与关联：evolution活动预算；AIR-007模型预算、COM-078资源准入、RSH-030整体研究预算关联。
- 原文性质与限制：V1至少maxGenerations、maxCandidatesTotal、maxCandidatesPerGeneration有限；可限制BT/WF/Shadow、AI session、mutation及墙钟时长。创建候选／run、开始AI、应用变更消费相应额度，并发用reservation或原子计数防超额。初始候选超预算拒绝定义，不启动后暗截断；下游积压暂停调度不无限enqueue。预算耗尽可正常COMPLETED，不冒充系统失败。墙钟预算是编排停止条件，不改指标；并发恢复的额度归还／失败计数细则原文未全面给出，不推定失败工作免费。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 11E关联：[11E](../../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §95–105/114–118/183–184，L1568–1710、L1826–1878、L2633–2652。上层RSH-030原子预留，未启动release、authoritative start consume、child从parent扣减且重启不重复消费；各Evolution资源计数与上层如何归属仍需资源policy，不能新建child重置预算。

#### EVL-026 按明确条件结束演化并解释停止原因

用途：允许研究在达到目标、无新候选或需要更多数据时正常结束。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §120–127/157–162/219–224，L1874–1980、L2371–2482、L3171–3247。
- 原文归属与关联：evolution停止政策；EVL-030人工控制、EVL-033结果摘要，EVL-018语义去重。
- 原文性质与限制：V1含代数／候选／预算／时间上限、无人进阶、无新语义候选、人工停止、达到VALIDATED目标；所有候选评价FAIL也可正常COMPLETED。NO_OP/duplicate/invalid无新候选时正常停，不强迫AI继续提出变更；NO_ACTION/COLLECT_MORE_DATA可作为合法研究结果，不制造synthetic Kline。是否首个VALIDATED后停止由policy规定，多通过候选仍稳定列表不自动排名。stopOnFirstValidated与同代完成屏障／完成顺序不影响结果的精确收尾优先级未完整规定，不能以最快候选隐式决定父集。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-027 依据完整上一代证据选择下一代研究来源

用途：控制哪些已研究候选可以成为下一轮变更的依据。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §32–48/128–136/225–234，L705–939、L1981–2097、L3248–3366。
- 原文归属与关联：evolution代际与父候选政策；STR-011派生lineage、EVL-028生成下一代。
- 原文性质与限制：V1默认整代完成后才形成下一代，避免fast-finisher bias；未完成规定stage的候选不能当权威父证据。父集显式规则或人工选择并记理由／evidence，可含有完整证据的STOPPED、获review的INDETERMINATE及受控细化的VALIDATED；REFERENCE不自动成为parent。可按离散验证事实筛选，不按AI自由排名或默认收益top比例做fitness选择；保留稳定ordinals与parent refs，不改父版本。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-028 复核上一代并形成受控的下一代候选

用途：把验证中的发现转成有依据的新建议再走既有变更流程。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §137–156/205–224，L2098–2370、L3021–3247。
- 原文归属与关联：evolution代际流程；AIR-001/002/006提供模型产物，RSH-005/006/011及EVL-012–018负责复核／记忆／变更。
- 原文性质与限制：V1可触发POST_RUN_ANALYSIS，冻结全代outcomes、各stage证据、lineage、memory和generation policy，明确未运行stage及真实失败原因，不看未来代证据。AI可解释失败／敏感性、提出具体变更、参数实验或NO_ACTION，不能改evaluator或选Champion。下一代须review、预算、mutation policy、semantic dedup和freeze满足，走11B新DRAFT再新CANDIDATE，不自改已测版本。记忆按11A publication policy保留失败和不可判的范围／原因，不只保留成功者；假设更新交research证据服务，AI不自封SUPPORTED。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。
- 15O关联：[15O](../../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §228–242，L4147–4339。代际输入限已完成不可变证据，保留失败，不读未完成未来阶段。跨代复用要求相同semantic/config/runtime、兼容研究条件及evaluator语义；不得把复用结果算作独立新试验。控制预算、无新语义候选可合法停止，未解决11C首个通过与整代完成屏障优先级。

#### EVL-029 暂停研究并在条件仍一致时恢复

用途：暂时停止新工作，同时保留已完成证据供继续研究。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §30–31/163–167/284，L673–704、L2483–2544、L4001–4012。
- 原文归属与关联：evolution生命周期；下游任务取消沿BKT-019/EXP-018/SHD-011，COM-165控制入口。
- 原文性质与限制：V1 Pause停止新stage/AI/mutation调度，正在运行可完成或支持时安全取消，已有证据不丢。Resume重核definition hash、runtime、conditions、预算与active policies；runtime变化默认不可恢复，需新Campaign。冻结Plan引用旧policy与恢复时active-policy检查如何协调、policy换代是阻恢复还是允许旧快照，未由本段完整规定，不能热替换已冻规则。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-030 正常停止或放弃未完成的演化活动

用途：区分保留一致结果的收尾与中止未完成工作。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §168–173/284，L2545–2635、L4001–4012。
- 原文归属与关联：evolution活动控制；各下游运行生命周期仍归原模块。
- 原文性质与限制：V1 Stop以MANUAL_STOP正常收尾，可COMPLETED；Cancel放弃未完成活动为CANCELLED，不能抹掉已完成证据。下游遵守各自cancel规则，尤其Shadow已RUNNING后stop是COMPLETED/MANUAL_STOP，最低观察证据可能仍INDETERMINATE，不把停止视作PASS。活动停止／取消与多个已发出子命令如何原子收敛的细节未全写明，保留明确最终状态与恢复要求。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-031 有界重试研究故障并保留每次尝试

用途：恢复临时故障而不反复试到得到好看的评价。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §78–84/174–186，L1315–1413、L2636–2780。
- 原文归属与关联：evolution attempt管理；AIR-008及各研究引擎本身恢复语义，EVL-032处理编排重启。
- 原文性质与限制：V1仅临时DB／worker／provider等系统失败可有界retry，递增attempt并保留历史，每stage一个authoritative accepted attempt。相同冻结输入的成功BT fingerprint须一致，不一致为DETERMINISM_VIOLATION，不能选较好结果，需research incident并至少候选执行失败。评价FAIL不重复同输入求PASS；Shadow失败后再观察为新evidence episode，不把不同未来窗口拼成一次证据。新evaluator用新Plan／新evaluation，旧结果不改。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-032 重启后核对研究工作并避免重复执行

用途：在调度器或事件中断后从权威结果恢复验证进度。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §235–246/254–263/264–270，L3367–3498、L3595–3720、L3721–3832。
- 原文归属与关联：evolution编排恢复；COM-085/086/093持久任务基础，EVL-012变更物化幂等。
- 原文性质与限制：V1扫描RUNNING阶段、pending决策／AI／Mutation／未关联草稿；稳定WorkKey区分campaign、代／候选／stage／attempt，同candidate+plan+stage不能同时两个authoritative primary run。重复tick不重复下游创建；公共事件加有界query reconciliation核对真正Run／证据，不凭scheduler本地判断宣布PASS。推荐事务outbox／可靠事件，短事务不跨provider网络；状态／预算／关联持久化，audit append-only。恢复算法和跨模块原子边界仍为实现设计，不能凭文档宣称运行恢复通过。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

#### EVL-033 查询不可变验证结果及演化来源汇总

用途：知道每个候选跑了什么、为什么结束以及每代实际消耗。

- V1 来源：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §108–112/157–162/195–199/254–264/272–289，L1691–1774、L2371–2482、L2893–2980、L3595–3755、L3843–4071。
- 原文归属与关联：evolution结果权威；COM-151/165负责阶段、谱系、摘要与钻取，EVL-001另建晋升证据。
- 原文性质与限制：V1 terminal outcome含VALIDATED/STOPPED/INDETERMINATE/FAILED_EXECUTION/CANCELLED、有序stage证据及decisions/hash，终态append-only，后续更好证据新record。代／活动汇总统计通过／停止／不可判／执行失败、预算及stop reason，不生成best/fitness。canonical execution hash按定义和有序语义证据，不把UUID、host、thread或普通completion timings算成研究结果；墙钟停止条件单列其编排影响。查询保留Mutation→Candidate→BT→WF→Shadow来源、失败与未运行阶段；SSE只是投影。可查同候选新计划的历次结果，不能用latest静默替旧验证。
- 证据：11C全文已提取，已有strategy／backtest／experiment／shadow及14G/H已关联；11D/E及15O相关关联已核，本组必要共性关联已核，具体差异见C。讨论：未讨论。

## C. 必要关联与待核实

- 10A晋升门槛／个人确认／替换和回退已提取；15L实施关联已核；14H界面已对应COM-154–165，11B候选变更已全文，11C验证循环已补EVL-020–033。15L已补Gate动态上下文的identity/hash，混合失败／不可判优先级仍未完备；不裁决新政策。
- 10A非目标的自动行情阶段切换、多Champion分配和策略组合只保留来源边界，未按其旧实施非目标裁决整个产品取消／延期。
- 11B旧政策是否可最终物化、缺capability的validation/application状态表达及跨plan语义去重并发边界见EVL-016–018；原文差异不阻断其余提取，也不自行裁决。
- 11C与08系多候选逐窗选择如何满足固定候选验证身份、混合check优先级／HOLD映射、首个通过停止与完成屏障、恢复时active-policy和冻结引用协调尚未完整，见EVL-021/023/026/029；不借提取统一这些规则。
- 第4步跨模块主位置已核：STR-002/005/007/008/011分别负责草稿／冻结／生命周期／当前版本／来源；本域协调变更、验证与批准切换，不直写别域。BKT／EXP／SHD持有其运行和指标，EVL-022只编排与引用；RSH-025–033上层研究调用本域，AIR-006/011提供不可信建议。研究产物复核RSH-005、继续Gate RSH-029、验证等待EVL-024、正式晋升EVL-005作用对象不同，保留单独讨论入口，不自动合并。
- 自动研究受COM-054真实Actor上限、RSH-028冻结profile、RSH-029确切Gate及RSH-030预算交集限制。11E具有工具并不使11A只读session扩权；策略冻结与研究继续也不批准Champion／Live。EVL-007/010变更当前版本后COM-172/177–184重新核上线context，旧仓仍用origin版本；回退不复用旧批准或重置经济事实。
- 共性界面COM-026/151/160/164/165、配置COM-101、Job与恢复COM-085/087/093、时钟COM-190、API幂等COM-193、质量／验收COM-194–206/227/228均已关联。永久业务来源与12F受控保留的适用层次沿COM-127/128/133留缺，不能据界面删除研究或晋升历史。
- 33点用途与来源齐全，按证据、变更、验证、切换形成可单独回答的题目，未给字段／内部算法添号。除上述差异，EVL-015组件操作映射、018并发语义去重、020自治模式映射、025多层预算归属、030子任务收敛仍明确待契约或产品讨论。原文模块推荐仅用于主要记录位置，未裁决新架构；后续相同证据能力复用EVL-001。

## D. 讨论位置

全局检查见[INVENTORY](../INVENTORY.md)，首卡与等待位置见[STATE](../../STATE.md)；本模块没有产品决定。
