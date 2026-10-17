# evolution 功能讨论稿

## A. 模块简介

用途：组织候选演化和晋升依据，最终管理正式版本切换与回退；当前已保存09B证据聚合与10A晋升／回退；11B变更计划／引擎已全文，11C验证循环仍待全文，14H界面已对应COM-160/165，不把本稿当模块全量完成。

原文职责边界：09B推荐evolution通过backtest、experiment/research、shadow公共接口组装通用PromotionEvidence，Shadow指标／规则仍归shadow；旧材料条件性允许先经shadow.api提供Facade，不是已批准V2架构。个人使用方向按DIR-001，多人审批权限不继承。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；本点依据09B与15K全文，10A L1–5259全文已提取、11B/C仅INVENTORY所列部分，15L L1–5223已全文对照。具体功能均未讨论，无批准方案、确认依据或方案修订。

## B. 功能树

### 跨研究阶段的证据

#### EVL-001 组装并查询不可变的晋升证据包

用途：把候选的版本身份和各阶段证据连成可核查来源链，交给后续晋升判断。

- V1 来源：[09B](../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §99–108/134–137/140/146/155–157/163/228–233，L1880–2073、L2505–2604、L2631–2642、L2729–2745、L2869–2918、L3007–3026、L3733–3799。
- 原文归属与关联：09B推荐evolution聚合，通过SHD-012/015/024、BKT-024/031、EXP-035/044读取冻结结果；COM-150/151/153负责证据展示与产物保留。shadow只提供公共证据，不反向循环依赖。
- 原文性质与限制：V1证据包绑定StrategyVersion/definitionHash、ConfigSnapshot/hash、runtime revision及Backtest、Walk-Forward、Robustness、Shadow活动／Run／指标／评价／参照身份和hash，统一evidenceSchema和canonical hash；只组合冻结引用，不重跑、不把各域指标揉成可变总表。缺前序研究如实标missing，不造空hash；是否允许缺项进入Gate由后续policy决定。创建后append-only，新证据新snapshot且旧包保留；查询列表／详情及来源链。Shadow PASS只记录其规则通过，不设置approvedForChampion、不启Live；AI可只读解释但不可改指标、评价、hash或执行晋升。
- 证据：09B全文明确聚合用途及条件性归属，10A已关联，15L已关联，11系尚缺。讨论：未讨论。
- 15K关联：[15K](../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §8–9/246–259，L349–415、L3343–3540。证据hash明确含missing-evidence typed states，缺项政策仍交后续Gate；§8示例把builder放shadow.application，与09B §136/235的条件性evolution聚合安排并存。此为原文实现边界差异，本稿按功能用途保留同一主点，不宣布架构已统一。
- 10A关联：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–21/23–27，L388–451、L468–573。Gate只取既有不可变包，不临时重拼latest evidence；10A推荐政策要求完整研究链，和09B允许包表达missing并不矛盾，能建包不等于能晋升。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §17–22/27–30，L613–735、L795–858。只读取冻结身份／hash／状态，不重算研究。必需证据missing与来源损坏区分，完整来源的Shadow不可判且必需PASS未满足仍为Gate不合格。

### 晋升门槛、请求与个人确认

#### EVL-002 定义版本化晋升门槛

用途：明确什么证据及适用条件可以进入个人批准环节。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–27/61–68/183–191，L388–573、L1182–1331、L3323–3468。
- 原文归属与关联：evolution政策；EVL-001冻结证据，SHD-024/EXP-044/BKT-031提供各自已算评价。
- 原文性质与限制：V1 Policy创建后不可改，规则变更新版本。推荐要求目标SHADOW、Backtest/WF证据、Robustness PASS、Shadow证据与PASS及hash完整；参照、证据年龄和runtime匹配等为明确配置，不重复各研究指标公式。多人请求者／审批者分离、不同审批人和未来quorum已按DIR-001排除；不能因此删掉个人显式确认、准确证据和可追溯来源。具体门槛尚未获用户采用批准。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §11–16/19，L501–612、L651–676。政策版本／hash覆盖结果相关规则，不能原地改历史；原production请求者分离属于DIR-001已排除多人分权，不新增审批人功能。

#### EVL-003 按冻结证据解释晋升资格

用途：逐项说明证据通过政策、明确不合格或无法可靠判定。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §22–37/64–68/196–211/293，L452–753、L1244–1331、L3536–3727、L4503–4698。
- 原文归属与关联：evolution Gate；与SHD-024的PASS及EVL-005个人批准分离，COM-026展示来源。
- 原文性质与限制：V1输出ELIGIBLE/INELIGIBLE/INDETERMINATE及逐check实际／期望／来源hash和理由。必需证据缺失或完整来源的Shadow未PASS为不合格；源损坏／hash错／不可解析为不可判，§200明确Shadow INDETERMINATE若仅未达PASS按INELIGIBLE，源完整性损坏则INDETERMINATE。纯评价不查当前Champion、Live开关或账户、不重跑研究；hash含证据／政策和有序结果，排除UUID／evaluatedAt。10A §293 Task2要求动态runtime输入snapshot但§35仅写Evidence+Policy；15L已补显式上下文与hash规则，见下。混合FAIL与不可判总优先级尚无完整表，不猜。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §31–39/192–198，L859–1031、L3437–3511。明确PromotionGateEvaluationContext含runtimeRevision、evidenceAgeAsOf及contextHash，只让政策实际使用的动态项进入check facts；同Evidence+Policy+resolved Context保证相同结果／hash。evaluationHash含适用contextHash与有序检查，evaluatedAt不直接入hash，时间以canonical实际检查事实进入。证据参考时间明确为包createdAt，改源事件时间须新语义；strict runtime不匹配为INELIGIBLE。此补清10A动态输入缺口，但FAIL与完整性不可判并存的总优先级仍未完整定义。

#### EVL-004 创建绑定确切证据和预期正式版本的晋升请求

用途：避免批准期间证据或当前正式版本变化后悄悄换掉目标。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–21/38–45/169，L388–451、L754–913、L3098–3118。
- 原文归属与关联：evolution请求；EVL-003资格，STR-008提供当前Champion与修订，EVL-008失效处理。
- 原文性质与限制：V1只有ELIGIBLE才创建PENDING_APPROVAL，无DRAFT请求；目标／证据／Gate／政策及hash、expected Champion identity/revision与发起来源构成不可变core，服务器从Gate反查事实而非相信客户端hash。新证据要新请求，不能改旧pointer；同target+evidenceHash+policyHash只一个active请求。首次Champion允许expected=null，版本示例不作为实际默认。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §41–52/172–174，L1066–1328、L3061–3112。冻结Gate上下文所形成的评价hash及expected Champion；首次null/revision0。客户端hash只供并发预期，服务端重载权威事实，不能客户端指定HUMAN冒充确认。
- 14H关联：[14H](../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §125–127，L1953–1972。演化界面仅按正式capability查看／创建请求，不直接执行Promotion或Champion切换，沿COM-165，不把create Request等同批准。

#### EVL-005 由个人明确批准这一次版本变更

用途：在看到准确影响后确认精确请求，留下可以核对的批准依据。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §46–58/170/175–178/183–191，L914–1147、L3119–3132、L3184–3253、L3323–3468。
- 原文归属与关联：evolution个人确认；COM-002明确命令、COM-026版本证据、COM-047操作来源。
- 原文性质与限制：V1仅可信HUMAN actor可approve，AI、计划任务、研究完成回调或SYSTEM只能辅助评价／标失效，不能自动批准。批准绑定requestCoreHash、证据／政策／目标和expected Champion，旧批准不能用于未来请求。界面明确旧版本退役、目标成为Champion、仓位不迁移、Live不自动开启，必须显式点击；不是默认动作。推荐approve-and-execute本地事务，APPROVED可为短暂状态；原多人分权和未来多审批不继承，个人确认本身未被DIR-001排除，具体交互仍未讨论。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §62–76/177–180，L1457–1688、L3143–3246。HUMAN必须由可信服务端ActorContext解析，不可信客户端自报；系统只可评价／探测失效。旧M9/M10生产身份接入安排只保留历史来源，不能据此在个人新方案自动要求企业SSO/RBAC或放宽确认。界面分别呈现批准事实与切换事实。
- 14H关联：[14H](../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §108–111，L1736–1782。研究继续Human Gate是独立范围，不可转换为本点正式晋升批准；研究界面COM-164明确说明。

#### EVL-006 在切换前重新核对请求与证据的适用性

用途：阻止已经过期、对象变化或研究运行代码不再适用的请求执行。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §59–69/93–94/204–210/244–247，L1148–1355、L1772–1802、L3649–3713、L4061–4114。
- 原文归属与关联：evolution最终检查；EVL-002政策、STR-009代码身份、STR-007/008生命周期，COM-058时间事实。
- 原文性质与限制：V1确认仍pending、目标同策略且SHADOW、证据可解析且hash不变、Gate／policy hash一致、expected Champion和单Champion约束可保持；不重跑Backtest/WF/Shadow。若有年龄上限，在请求时与批准时都检查，age==max合法；10A推荐以证据包createdAt作参考，未来改源事件时间须policy/schema升级。strict runtime须与当前可执行修订匹配；缺代码来源不可猜。目标／冠军变化或过期按EVL-008失效，定义／配置hash不匹配视完整性问题。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §89–93，L1849–1928。批准前在策略锁内重核身份／hash／expected状态，年龄以当前QspClock复核、strict runtime复核；变化则提交STALE事实并返回typed结果，不产生Approval或切换，也不重跑研究。

### 受控切换、终态与历史

#### EVL-007 原子执行获准的正式版本切换

用途：让一次成功批准只产生一次一致的当前版本变更。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §7–17/54–58/70–92/150–162，L199–387、L1054–1147、L1356–1771、L2803–3008。
- 原文归属与关联：evolution协调批准／执行；strategy公共生命周期命令权威修改STR-007/008，不由evolution直写私有仓库。
- 原文性质与限制：V1普通晋升只SHADOW→CHAMPION，旧Champion同时RETIRED；首次可无旧Champion，每strategy最多一位。锁策略范围并重读权威状态，同一事务保存批准／切换、pointer与revision+1、execution／审计／after-commit事件；失败整体不留半切换，失败审计在回滚外可靠记录。重复同命令或同请求返回既有成功，不重复revision／逻辑事件；并发不同目标只一个可依原expected成功。不能依赖Redis正确性或在事务调用交易所／AI／外部消息；成功事件不生成交易或自动启Live。缓存查询与已准入订单边界沿STR-008和TRD-004/009。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §77–104/152–160，L1689–2101、L2767–2891。确认DB权威、策略范围锁及统一锁序、同事务pointer/status/revision和批准／执行／outbox；同请求重复返回既有成功，不同旧预期请求STALE。核心事务失败不可伪造成功审计，缓存失败不回滚已commit状态。

#### EVL-008 识别失效请求并要求重新准备

用途：让旧批准对象不会覆盖用户后来已切换的正式版本。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §43–44/88–94/179，L860–893、L1681–1802、L3254–3269。
- 原文归属与关联：evolution请求失效；EVL-004冻结core和EVL-006复核，COM-026显示。
- 原文性质与限制：V1 expected Champion改变、目标生命周期改变、证据过期或strict runtime变化使请求STALE；STALE终态不可再次批准，需新GateEvaluation/Request，不能把expected偷改为最新。并发两个请求都基于V1时，先成功者V1→V3后，另一请求不应无声V3→V2；界面禁用批准并说明重建原因。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §53–55/93/175–176/181，L1329–1371、L1915–1928、L3113–3142、L3247–3259。GET不能隐式标失效；命令最终复核必做，可选后台维护只作提前检测，不能取代批准时检查。失效提交不产生批准，换commandId不能复活STALE。

#### EVL-009 拒绝或撤销尚未执行的晋升请求

用途：结束当前变更意图而保留候选继续观察和全部记录。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §95–101/171–172，L1803–1904、L3133–3156。
- 原文归属与关联：evolution请求决定；EVL-011保留审计，STR-007候选状态并不随拒绝自动改变。
- 原文性质与限制：V1个人可对PENDING请求reject或cancel，记录actor、时间、结构化原因及可选comment；请求变REJECTED/CANCELLED，目标不自动SHADOW→RETIRED。已EXECUTED不能撤销请求来抹掉已发生切换，需另走回退；comment不供确定性Gate解析。原“创建者／授权operator”分权不继承，必要的个人来源确认仍保留待讨论。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §56–60，L1372–1431。拒绝／撤销只作用pending请求，候选保持SHADOW继续采证；评论不控制状态／Gate，已执行不能用cancel擦除。

#### EVL-010 经新确认回退到曾正式使用的不可变版本

用途：在需要恢复旧策略时完成新的可审计切换并保留历史。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §102–119/173–174/182，L1905–2218、L3157–3183、L3305–3322。
- 原文归属与关联：evolution专门Rollback用例；STR-007受控RETIRED→CHAMPION例外，STR-010及POR-016旧仓位继续归属。
- 原文性质与限制：V1目标同Strategy、曾CHAMPION、当前不可变且定义／配置有效、runtime兼容，不能任意DRAFT或从未正式使用版本。独立RollbackRequest/Policy、新HUMAN批准与当前Champion修订核对，不复用旧批准、不伪造新晋升研究证据；原文允许无需重跑完整研究链，但必须保留历史、原证据如有、当前原因与兼容检查。原子当前→RETIRED、目标→CHAMPION并revision+1，失败不半切换；不强平、不迁仓、不重置资金／PnL／仓位计数，也不自动启停Live。原文对象例外不代表本轮用户已采用回退方案。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §135–151，L2522–2766。专门回退请求／新个人批准／expected修订、相同策略曾Champion与runtime兼容；同事务切换并保留全部历史，不复用批准或伪造新研究证据，不迁仓／平仓／重置资金。

#### EVL-011 追溯晋升与回退的请求、依据和实际结果

用途：知道一次正式版本变更由何人、依据何证据及为何执行。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §79–84/99–101/131–139/163–167/175–182/192–195，L1513–1626、L1860–1904、L2384–2555、L3009–3080、L3184–3322、L3469–3535。
- 原文归属与关联：evolution流程记录；STR-008提供当前版本／历史入口，STR-011版本来源，COM-047通用操作审计与COM-026展示。
- 原文性质与限制：V1请求／Gate／批准／执行／回退／lifecycle追加保留，可按单策略单调sequence与championRevision追到from/to、actor、reason、证据与请求。禁止硬删已引用版本及相关记录；可选previousRecordHash链检测意外改写，不冒充数字签名。成功commit后最小identity/hash事件，允许投递重复但消费者幂等；可查失败、拒绝、撤销与失效，不将日志替代业务事实。日志脱敏与低基数诊断沿共性规则。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L已核，14H界面已核，11系和全局关联尚缺。讨论：未讨论。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §96–100/123–134/167–189，L1955–2052、L2347–2521、L2995–3386。查询及typed命令沿原主点；逐策略sequence/revision、可选hash链与after-commit幂等事件保留，不把前端只读GET变工作流推进。诊断低基数与凭据脱敏沿COM-046/057。

### 从AI建议生成待验证草稿

#### EVL-012 校验AI策略提案并物化新草稿

用途：把研究建议转成有来源的DRAFT供后续验证。

- V1 来源：[11A](../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §89–96/169/198–203，L1493–1612、L2545–2560、L2904–2964。
- 原文归属与关联：evolution候选形成主记录；ai生成产物AIR-006、research复核RSH-005，strategy STR-002/005创建／冻结，COM-160界面。
- 原文性质与限制：V1提案明确base、definition/config/indicator/signal/exit变更、理由／evidence／tradeoffs及validationPlan；校验同strategy、base存在、schema/支持calculator/参数及无越模块引用，无Live/risk/gateway修改。通过显式controlled command带artifactId/hash/review状态创建新DRAFT，base/schema变更则拒绝；不改原版本，保存artifact/session/evidenceSetHash。AI不能直接造CANDIDATE/SHADOW/CHAMPION，冻结／验证分开；Java代码建议只作文本，不自动commit应用。11B Mutation Engine详规已补EVL-013–019。
- 证据：11A全文已提取，14H界面已关联；11B–E及全局关联待核。讨论：未讨论，无确认方案或批准依据。
- 11B关联：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §145–170/188–193/211–220，L2247–2601、L2839–2925、L3153–3264。Plan VALID+Application APPLIED+result validators PASS+来源和review有效才经strategy公共CreateDerivedDraft；只DRAFT，不改base/旧仓/Champion，不触发Live reload。重复plan/application返回相同derived id，创建DRAFT必须带lineage和物化引用；崩溃凭idempotency/lineage关联既有DRAFT，不重建。原文推荐同事务或可靠补偿/outbox，事务不跨network。冻结、验证与生产晋升仍独立。

### 确定性策略变更

#### EVL-013 把明确变更建议登记为有来源的演化提案

用途：区分一次具体候选变更与参数空间研究。

- V1 来源：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §5–25/181–193/199–205/229–232，L273–637、L2725–2925、L3000–3077、L3371–3418。
- 原文归属与关联：evolution提案；AIR-006产物、RSH-005复核、RSH-011范围研究。
- 原文性质与限制：V1允许AI_ARTIFACT/HUMAN_RESEARCH/SYSTEM_RESEARCH同一typed流程。AI来源必须candidate proposal artifact、默认VALIDATED并满足review政策，解析后不可变，修改要新artifact/proposal；来源保留session/evidenceSetHash及每operation合法证据。SINGLE_CANDIDATE及有限STRUCTURAL_VARIANT只生成一个具体plan；range/set/grid必须走Experiment，不藏范围在单候选。每proposal独立审阅，超单session数量显式reject而非只取前N或AI排名第一；VALID仅基础schema/identity/lineage合法。允许base生命周期由policy决定，原推荐冻结版本且默认可研究DRAFT base；DRAFT可变时必须以snapshot/hash复核，不沿用“base永不变”假设。rationale/tradeoffs非运行时事实，validationPlan不自动启动研究。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C–E及全局仍缺。讨论：未讨论。

#### EVL-014 版本化允许的策略变更范围与限额

用途：控制研究能改变多少内容及哪些内容必须保持原样。

- V1 来源：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §26–36/59–70/97–101/234–235/263–266，L638–792、L1092–1259、L1578–1651、L3438–3455、L3850–3896。
- 原文归属与关联：evolution MutationPolicy；strategy domain validators权威，COM-101/106配置治理已有主记录。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED，ACTIVE不可改，按明确scope推荐单ACTIVE。限定typed operations/targets、indicator allowlist、参数bounds、结构操作／组件／每session proposal预算；边界不是“最优范围”或Live RiskPolicy。保护身份／状态／runtime修订／账户资金绑定／生产控制风险／执行设置及凭据，不允许generic reflection/JSON Patch。dataset/fee/slippage/初始资金/execution/rules/clock/seed等研究条件不可偷偷mutation，以保持实验对照。初始missing ACTIVE阻止物化；已冻结plan应用旧policy见EVL-017的原文差异。技术开关可分别关闭mutation和materialization，不影响Live，不据默认关闭决定取消功能。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C–E及全局仍缺。讨论：未讨论。

#### EVL-015 生成确切的类型化策略变更计划

用途：在应用前明确每项允许变化及其预期旧值。

- V1 来源：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §37–58/71–101/102–109，L793–1091、L1260–1651、L1652–1773。
- 原文归属与关联：evolution计划；STR-004/023等已有定义／指标／信号／退出语义。
- 原文性质与限制：V1正式操作SET_CONFIG_VALUE、UPSERT/REMOVE_INDICATOR_REQUIREMENT、SET_SIGNAL_WEIGHT/PARAMETER、SET_EXIT_MODE/PARAMETER；typed target/value与绝对目标值，decimal规范化，不相对叠乘。推荐expectedOldValue，不符则STALE_BASE；同semantic target多改或同indicator增删冲突，canonical顺序不依输入list。VALID后operations不可改；绑定base definition/config、policy/capability hash、engine/schema和有序operations。Indicator UPSERT完整显式定义不隐藏merge，REMOVE不存在默认invalid、仍被signal引用则失败，新增未用指标按policy警告或拒绝。权重不静默归一化，须明确全部受影响值；只改合法参数，不改变Signal Edge/status、退出算法或注入未定义stop-loss，既有05F未来退出功能不被本限制取消。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C–E及全局仍缺。讨论：未讨论。

#### EVL-016 检查变更计划和结果的合法性及兼容情况

用途：知道变更为何可研究、明确无效或因证据不足无法判断。

- V1 来源：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §63–81/110–115/129–137/188–198/211–215，L1149–1389、L1774–1863、L2036–2144、L2839–2999、L3153–3205。
- 原文归属与关联：evolution预校验／结果兼容；复用strategy各纯validator及指标能力元数据，BKT-005后续核数据warmup。
- 原文性质与限制：V1 pre检查base/hash、source/review、policy、typed值／bounds／budget／冲突／expected值及结构；VALID/INVALID/INDETERMINATE分开，缺capability或不可验证base为不可判。post复用Strategy/Indicator/Signal/Exit/Config validators，显示runtime支持与warmup before/after，不能伪造runtime revision。warmup重新计算，Engine不查Dataset，后续Backtest检查足量预热；兼容通过只表示可研究，不说明绩效。物化前重核review未撤销、base存在、result validators与engine受支持；旧capability不可重建则不能偷换新registry，要新Plan validation/application。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C–E及全局仍缺。讨论：未讨论。

#### EVL-017 确定性应用计划并保存语义差异

用途：对同一组冻结输入得到可重复的候选定义结果。

- V1 来源：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §116–144/206–215/226–232/239，L1864–2246、L3078–3205、L3331–3418、L3492–3501。
- 原文归属与关联：evolution纯MutationEngine；EVL-012才持久物化，COM-160展示结果。
- 原文性质与限制：V1 frozen base/plan/policy/capability与engine版本输入相同则status、result hashes、semantic diff、compatibility/applicationHash相同；无I/O、AI、时钟、随机或运行Strategy/Backtest。APPLIED合法有变化，NO_OP无变化，REJECTED业务非法有typed原因，FAILED仅内部异常；diff事实不打better/worse盈利分。结果semantic fields不可改，derived引用只写一次，同plan一个authoritative application；算法／ordering／canonicalization改变须新engine版本。重试使用frozen policy而非当前active，§210明确旧policy只须仍可用，不必当前ACTIVE；但§31“无ACTIVE阻物化”与§211最终物化条件是否允许retired政策未完整统一。§213缺旧capability写INDETERMINATE/cannot apply，而application status未含此态，究竟由validation层表达还是另有适配尚未明确，当前不补枚举。未来随机演化仅有独立seed/operator/population设计要求，未成为V1算法。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C–E及全局仍缺。讨论：未讨论。

#### EVL-018 识别无变化或语义重复的候选结果

用途：避免重复建议堆积相同版本或绕过生命周期。

- V1 来源：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §120–126/160–166/240–243，L1934–2002、L2433–2532、L3502–3555。
- 原文归属与关联：evolution去重／strategy版本查询，STR-011来源，EVL-012物化。
- 原文性质与限制：V1 definitionHash与configHash均等base为NO_OP，默认不建新版本。同strategy/definition/config语义DRAFT若生命周期允许可复用并追加来源／evidence关联；已有非DRAFT返回SEMANTIC_VERSION_ALREADY_EXISTS及链接，不能另建clone绕过其状态。AI label不成为权威human version，命名由strategy policy生成／校验。原文警示历史模型可能有例外，不轻率加语义三元组DB唯一；推荐application查找与invariant验证，跨不同plan同时产生相同结果的原子去重契约仍需后续确定。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C–E及全局仍缺。讨论：未讨论。

#### EVL-019 预览策略变更而不创建或保留版本

用途：先查看真实算法会产生的变化和警告再决定是否生成草稿。

- V1 来源：[11B](../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §223–225/244–254，L3298–3330、L3556–3728。
- 原文归属与关联：evolution可选preview；COM-160展示，EVL-012正式物化。
- 原文性质与限制：V1可提供non-binding preview，用与正式apply同一Engine，不持久StrategyVersion、不reserve名称／版本、不授Candidate状态。显示typed old/new、policy bound、semantic diff、warmup和兼容；不展示伪造盈利／胜率，AI预期必须标non-measured。按钮明确Create DRAFT，只有review满足、Plan VALID和Application APPLIED才可物化，range另导Experiment DRAFT。
- 证据：11B全文已提取，11A/14H及既有strategy／experiment主记录已关联；11C–E及全局仍缺。讨论：未讨论。

## C. 必要关联与待核实

- 10A晋升门槛／个人确认／替换和回退已提取；15L实施关联已核；14H界面已对应COM-154–165，11B候选变更已全文，11C验证循环仍缺。15L已补Gate动态上下文的identity/hash，混合失败／不可判优先级仍未完备；不裁决新政策。
- 10A非目标的自动行情阶段切换、多Champion分配和策略组合只保留来源边界，未按其旧实施非目标裁决整个产品取消／延期。
- 11B旧政策是否可最终物化、缺capability的validation/application状态表达及跨plan语义去重并发边界见EVL-016–018；原文差异不阻断其余提取，也不自行裁决。
- 原文模块推荐仅用于功能讨论主记录，未裁决新架构。后续相同证据能力复用EVL-001，不再新号。

## D. 讨论位置

前四步仍未全部完成，尚未准备首卡或开始产品决定。
