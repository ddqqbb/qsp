# evolution 功能讨论稿

## A. 模块简介

用途：组织候选演化和晋升依据，最终管理正式版本切换与回退；当前已保存09B证据聚合与10A晋升／回退；11B/C候选演化及15L、14H等关联仍待全文，不把本稿当模块全量完成。

原文职责边界：09B推荐evolution通过backtest、experiment/research、shadow公共接口组装通用PromotionEvidence，Shadow指标／规则仍归shadow；旧材料条件性允许先经shadow.api提供Facade，不是已批准V2架构。个人使用方向按DIR-001，多人审批权限不继承。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；本点依据09B与15K全文，10A L1–5259全文已提取、11B/C仅INVENTORY所列部分，15L等尚未读。具体功能均未讨论，无批准方案、确认依据或方案修订。

## B. 功能树

### 跨研究阶段的证据

#### EVL-001 组装并查询不可变的晋升证据包

用途：把候选的版本身份和各阶段证据连成可核查来源链，交给后续晋升判断。

- V1 来源：[09B](../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §99–108/134–137/140/146/155–157/163/228–233，L1880–2073、L2505–2604、L2631–2642、L2729–2745、L2869–2918、L3007–3026、L3733–3799。
- 原文归属与关联：09B推荐evolution聚合，通过SHD-012/015/024、BKT-024/031、EXP-035/044读取冻结结果；COM-150/151/153负责证据展示与产物保留。shadow只提供公共证据，不反向循环依赖。
- 原文性质与限制：V1证据包绑定StrategyVersion/definitionHash、ConfigSnapshot/hash、runtime revision及Backtest、Walk-Forward、Robustness、Shadow活动／Run／指标／评价／参照身份和hash，统一evidenceSchema和canonical hash；只组合冻结引用，不重跑、不把各域指标揉成可变总表。缺前序研究如实标missing，不造空hash；是否允许缺项进入Gate由后续policy决定。创建后append-only，新证据新snapshot且旧包保留；查询列表／详情及来源链。Shadow PASS只记录其规则通过，不设置approvedForChampion、不启Live；AI可只读解释但不可改指标、评价、hash或执行晋升。
- 证据：09B全文明确聚合用途及条件性归属，10A已关联，15L和11系尚缺。讨论：未讨论。
- 15K关联：[15K](../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §8–9/246–259，L349–415、L3343–3540。证据hash明确含missing-evidence typed states，缺项政策仍交后续Gate；§8示例把builder放shadow.application，与09B §136/235的条件性evolution聚合安排并存。此为原文实现边界差异，本稿按功能用途保留同一主点，不宣布架构已统一。
- 10A关联：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–21/23–27，L388–451、L468–573。Gate只取既有不可变包，不临时重拼latest evidence；10A推荐政策要求完整研究链，和09B允许包表达missing并不矛盾，能建包不等于能晋升。

### 晋升门槛、请求与个人确认

#### EVL-002 定义版本化晋升门槛

用途：明确什么证据及适用条件可以进入个人批准环节。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–27/61–68/183–191，L388–573、L1182–1331、L3323–3468。
- 原文归属与关联：evolution政策；EVL-001冻结证据，SHD-024/EXP-044/BKT-031提供各自已算评价。
- 原文性质与限制：V1 Policy创建后不可改，规则变更新版本。推荐要求目标SHADOW、Backtest/WF证据、Robustness PASS、Shadow证据与PASS及hash完整；参照、证据年龄和runtime匹配等为明确配置，不重复各研究指标公式。多人请求者／审批者分离、不同审批人和未来quorum已按DIR-001排除；不能因此删掉个人显式确认、准确证据和可追溯来源。具体门槛尚未获用户采用批准。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-003 按冻结证据解释晋升资格

用途：逐项说明证据通过政策、明确不合格或无法可靠判定。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §22–37/64–68/196–211/293，L452–753、L1244–1331、L3536–3727、L4503–4698。
- 原文归属与关联：evolution Gate；与SHD-024的PASS及EVL-005个人批准分离，COM-026展示来源。
- 原文性质与限制：V1输出ELIGIBLE/INELIGIBLE/INDETERMINATE及逐check实际／期望／来源hash和理由。必需证据缺失或完整来源的Shadow未PASS为不合格；源损坏／hash错／不可解析为不可判，§200明确Shadow INDETERMINATE若仅未达PASS按INELIGIBLE，源完整性损坏则INDETERMINATE。纯评价不查当前Champion、Live开关或账户、不重跑研究；hash含证据／政策和有序结果，排除UUID／evaluatedAt。§293 Task2要求Application把动态runtime形成输入snapshot，但§35仍只写Evidence+Policy决定结果；时间／runtime适用性快照如何进入identity/hash尚待15L明确，混合FAIL与不可判总优先级同样不猜。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-004 创建绑定确切证据和预期正式版本的晋升请求

用途：避免批准期间证据或当前正式版本变化后悄悄换掉目标。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §18–21/38–45/169，L388–451、L754–913、L3098–3118。
- 原文归属与关联：evolution请求；EVL-003资格，STR-008提供当前Champion与修订，EVL-008失效处理。
- 原文性质与限制：V1只有ELIGIBLE才创建PENDING_APPROVAL，无DRAFT请求；目标／证据／Gate／政策及hash、expected Champion identity/revision与发起来源构成不可变core，服务器从Gate反查事实而非相信客户端hash。新证据要新请求，不能改旧pointer；同target+evidenceHash+policyHash只一个active请求。首次Champion允许expected=null，版本示例不作为实际默认。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-005 由个人明确批准这一次版本变更

用途：在看到准确影响后确认精确请求，留下可以核对的批准依据。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §46–58/170/175–178/183–191，L914–1147、L3119–3132、L3184–3253、L3323–3468。
- 原文归属与关联：evolution个人确认；COM-002明确命令、COM-026版本证据、COM-047操作来源。
- 原文性质与限制：V1仅可信HUMAN actor可approve，AI、计划任务、研究完成回调或SYSTEM只能辅助评价／标失效，不能自动批准。批准绑定requestCoreHash、证据／政策／目标和expected Champion，旧批准不能用于未来请求。界面明确旧版本退役、目标成为Champion、仓位不迁移、Live不自动开启，必须显式点击；不是默认动作。推荐approve-and-execute本地事务，APPROVED可为短暂状态；原多人分权和未来多审批不继承，个人确认本身未被DIR-001排除，具体交互仍未讨论。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-006 在切换前重新核对请求与证据的适用性

用途：阻止已经过期、对象变化或研究运行代码不再适用的请求执行。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §59–69/93–94/204–210/244–247，L1148–1355、L1772–1802、L3649–3713、L4061–4114。
- 原文归属与关联：evolution最终检查；EVL-002政策、STR-009代码身份、STR-007/008生命周期，COM-058时间事实。
- 原文性质与限制：V1确认仍pending、目标同策略且SHADOW、证据可解析且hash不变、Gate／policy hash一致、expected Champion和单Champion约束可保持；不重跑Backtest/WF/Shadow。若有年龄上限，在请求时与批准时都检查，age==max合法；10A推荐以证据包createdAt作参考，未来改源事件时间须policy/schema升级。strict runtime须与当前可执行修订匹配；缺代码来源不可猜。目标／冠军变化或过期按EVL-008失效，定义／配置hash不匹配视完整性问题。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

### 受控切换、终态与历史

#### EVL-007 原子执行获准的正式版本切换

用途：让一次成功批准只产生一次一致的当前版本变更。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §7–17/54–58/70–92/150–162，L199–387、L1054–1147、L1356–1771、L2803–3008。
- 原文归属与关联：evolution协调批准／执行；strategy公共生命周期命令权威修改STR-007/008，不由evolution直写私有仓库。
- 原文性质与限制：V1普通晋升只SHADOW→CHAMPION，旧Champion同时RETIRED；首次可无旧Champion，每strategy最多一位。锁策略范围并重读权威状态，同一事务保存批准／切换、pointer与revision+1、execution／审计／after-commit事件；失败整体不留半切换，失败审计在回滚外可靠记录。重复同命令或同请求返回既有成功，不重复revision／逻辑事件；并发不同目标只一个可依原expected成功。不能依赖Redis正确性或在事务调用交易所／AI／外部消息；成功事件不生成交易或自动启Live。缓存查询与已准入订单边界沿STR-008和TRD-004/009。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-008 识别失效请求并要求重新准备

用途：让旧批准对象不会覆盖用户后来已切换的正式版本。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §43–44/88–94/179，L860–893、L1681–1802、L3254–3269。
- 原文归属与关联：evolution请求失效；EVL-004冻结core和EVL-006复核，COM-026显示。
- 原文性质与限制：V1 expected Champion改变、目标生命周期改变、证据过期或strict runtime变化使请求STALE；STALE终态不可再次批准，需新GateEvaluation/Request，不能把expected偷改为最新。并发两个请求都基于V1时，先成功者V1→V3后，另一请求不应无声V3→V2；界面禁用批准并说明重建原因。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-009 拒绝或撤销尚未执行的晋升请求

用途：结束当前变更意图而保留候选继续观察和全部记录。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §95–101/171–172，L1803–1904、L3133–3156。
- 原文归属与关联：evolution请求决定；EVL-011保留审计，STR-007候选状态并不随拒绝自动改变。
- 原文性质与限制：V1个人可对PENDING请求reject或cancel，记录actor、时间、结构化原因及可选comment；请求变REJECTED/CANCELLED，目标不自动SHADOW→RETIRED。已EXECUTED不能撤销请求来抹掉已发生切换，需另走回退；comment不供确定性Gate解析。原“创建者／授权operator”分权不继承，必要的个人来源确认仍保留待讨论。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-010 经新确认回退到曾正式使用的不可变版本

用途：在需要恢复旧策略时完成新的可审计切换并保留历史。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §102–119/173–174/182，L1905–2218、L3157–3183、L3305–3322。
- 原文归属与关联：evolution专门Rollback用例；STR-007受控RETIRED→CHAMPION例外，STR-010及POR-016旧仓位继续归属。
- 原文性质与限制：V1目标同Strategy、曾CHAMPION、当前不可变且定义／配置有效、runtime兼容，不能任意DRAFT或从未正式使用版本。独立RollbackRequest/Policy、新HUMAN批准与当前Champion修订核对，不复用旧批准、不伪造新晋升研究证据；原文允许无需重跑完整研究链，但必须保留历史、原证据如有、当前原因与兼容检查。原子当前→RETIRED、目标→CHAMPION并revision+1，失败不半切换；不强平、不迁仓、不重置资金／PnL／仓位计数，也不自动启停Live。原文对象例外不代表本轮用户已采用回退方案。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

#### EVL-011 追溯晋升与回退的请求、依据和实际结果

用途：知道一次正式版本变更由何人、依据何证据及为何执行。

- V1 来源：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §79–84/99–101/131–139/163–167/175–182/192–195，L1513–1626、L1860–1904、L2384–2555、L3009–3080、L3184–3322、L3469–3535。
- 原文归属与关联：evolution流程记录；STR-008提供当前版本／历史入口，STR-011版本来源，COM-047通用操作审计与COM-026展示。
- 原文性质与限制：V1请求／Gate／批准／执行／回退／lifecycle追加保留，可按单策略单调sequence与championRevision追到from/to、actor、reason、证据与请求。禁止硬删已引用版本及相关记录；可选previousRecordHash链检测意外改写，不冒充数字签名。成功commit后最小identity/hash事件，允许投递重复但消费者幂等；可查失败、拒绝、撤销与失效，不将日志替代业务事实。日志脱敏与低基数诊断沿共性规则。
- 证据：10A全文已提取，09B/15K及已读策略／交易主点已对照，15L／14H／11系和全局关联尚缺。讨论：未讨论。

## C. 必要关联与待核实

- 10A晋升门槛／个人确认／替换和回退已提取；15L实施关联、14H完整界面与11B/C候选生成／验证循环仍缺。10A Gate动态适用性快照的identity/hash及混合状态优先级待15L；不裁决新政策。
- 10A非目标的自动行情阶段切换、多Champion分配和策略组合只保留来源边界，未按其旧实施非目标裁决整个产品取消／延期。
- 原文模块推荐仅用于功能讨论主记录，未裁决新架构。后续相同证据能力复用EVL-001，不再新号。

## D. 讨论位置

前四步仍未全部完成，尚未准备首卡或开始产品决定。
