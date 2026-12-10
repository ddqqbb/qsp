# Backtest / EXECUTION — 单历史槽、共同模拟编排及终止

> P04 正式联合迁移设计正文（P04-4B）；设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)，全部工程NOT_EXECUTED。原P01/P02/P03 HUMAN_PASS及固定设计验收基线保持；[WORKFLOW](../../06-WORKFLOW.md#checkpoint)记录原候选、确认与实际迁移。

<a id="functions"></a>
## 功能目录

HTTP前缀 /api/backtest/{symbol}；后台功能不开放浏览器触发历史推进或恢复。

| 功能 | Method / 路径或调用 |
| --- | --- |
| [BT-16 单历史槽、领取及一次初始化](#bt-16) | 内部 claimNext / initializeOriginal |
| [BT-17 固定历史钟与共同模拟推进](#bt-17) | 内部 advanceOriginal / finishPosition |
| [BT-18 可信检查点及原结果恢复](#bt-18) | 内部 reconcileOriginal / resumeOriginal |
| [BT-19 整批/单项取消](#bt-19) | POST /tasks/{taskId}/cancel/preview；POST /tasks/{taskId}/cancel |
| [BT-20 正常到期、取消及已证失败收口](#bt-20) | 内部 finalizeOriginal |
| [BT-21 受损异常终止](#bt-21) | POST /tasks/{taskId}/runs/{runId}/abnormal-end/preview；POST 同路径 /abnormal-end |

### 共用执行约定

固定原任务/子运行及条件见[TASK](TASK.md#fixed-task)；实际文件与引用见[BT-06](DATASET.md#bt-06)。后台只能消费已可靠登记的原任务，不依赖浏览器、当前源策略、REAL/Shadow/账户状态。所有模拟只用scope=(BACKTEST,businessRunId)、准确symbol及原实际模型；不取REAL_WRITE_INTERLOCK、真实账户/凭据/Claim/Permit/发送H，不用真实费率或公共/虚拟BNB。Strategy H与发送H不混淆。取消是终止历史推进而非用户交易命令，不提供暂停/恢复按钮、方向开关、调资、手动买卖/单张撤单、人工锁、回撤锁存人工解除或任务内重试。原自动止损接管及原整单经济保护安全撤核仍合法，非本人交易入口。

共同时间/精确数值、原操作及错误沿[TASK](TASK.md#common)、[SYSTEM全序](../../02-SYSTEM.md#coordination)、[未知恢复](../../02-SYSTEM.md#operation-recovery)。BT业务时间为固定历史钟，与createdAt/receivedAt/实际执行耗时/COMMIT/ACK独立。按原操作排他和实际资源取得新RC；源获取/历史文件I/O/分页/大计算/等待用户/资源在短事务外，不跨整个历史步长事务。原已成效果独立可靠，后序失败不回滚历史经济。历史槽、原子运行、实际门及原操作均非恢复许可的单独替代。

<a id="bt-16"></a>
## BT-16 单历史槽、领取及一次初始化

### 1. 唯一资格与执行组织

| 对象 | 必须表达 |
| --- | --- |
| HistorySlot | 全程序一个稳定资源（backtest_history_slot固定singleton键），ownerRunId/taskId/symbol（空槽有可靠证据才可空）、grantRevision、executionEpoch、真实领取/释放原身份及可靠状态；未知/原执行未封闭仍占槽，不设租约超时抢占。不是线程池。 |
| ClaimBasis | 原task/run QUEUED、整批/单项取消意图、原dataset/content及活动引用、固定全部条件/版本、实际资源、原队列顺序、拟新执行代次；只由BT实际后台取得，不从客户端或S运行头反推。 |
| InitReceipt | 原run、原稳定initKey（runId对应唯一初始化身份）、实际固定条件/原scope、P初始经济根及首锚、S原runtime/固定计划/实际初始状态、原槽领取/代次及同一外层可靠结果。 |

历史槽权威只在Backtest；子运行可靠领取时初始化，排队及未初始化取消不建经济/策略行。全程序共享有界worker/DB连接/历史块；一个后台driver对实际持槽run串行推进，资源不可得在可靠边界等待并释放临时worker/连接/块引用（不释放历史资格），不为每个run/秒/轮建线程、定时任务或第二队列。沿LAB-08的普通有界资源组织：必要实时行情、事实/控制/正式保存优先，后台派发前检查实际worker/连接/队列预算，保必要资源余量；不在worker内长期等permit，不要求虚拟线程、实验固定线程数或硬实时保证。后台普通扫描原未完/QUEUED即可，唤醒合并；不补LIVE漏轮。多个任务允许排队，无人为任务总量上限，实际资源不足如实限制。

### 2. 领取与可靠初始化

1. 检查真实本机单安装执行能力（复用SYSTEM原程序启动/关闭边界；模拟不取得真实交易专用门/Claim或第二OS交易锁）。原slot空且可靠、无旧实际执行者可继续推进时，按TASK固定FIFO选择第一个合格未终结子项。队头存在未证领取/原效果则核原责任，不跳过未知槽。已证未初始化的取消项可依BT-19处理。门外核原条件、可读固定输入、版本/模型/实际资源；资源暂限不更改原选择或假失败。若可靠确认输入/版本无法合法执行，按BT-20可靠失败/待核区分，不用当前策略或重新获取数据集修复。
2. 同一短RC事务取得原领取/初始化键、singleton历史槽、task/run、dataset引用及实际S早序资源，再P本scope资本及末端资源。锁后以新RC核真实槽/旧路径、原取消/顺序、全部固定条件及自有引用，未证或不适用退出。领取与取消同门：取消先可靠封闭则不初始化；领取先可靠成立则后续取消收口已成初始化。为该run唯一initKey及稳定原grant/epoch建立S runtime和P独立经济（[S](../strategy/CONTROL.md#strategy-backtest-lifecycle)、[P](../portfolio/LIFECYCLE.md#portfolio-backtest-lifecycle)实际接口）；初始历史钟为range.from、第一计划点anchor、checkpoint为未完成首边界，不造第一轮/订单。固定源来自BT确认的原全文，不再调用fixSavedConfig。
3. P一次建立独立虚拟本金X、USDT=X/base=0、初始B/target/risk、确证空资产负担/订单/预占/logicalBuy/share及容量=0、首锚E0=U=X、v=H_nav=1、DD=0；PF-01 INITIAL_BASELINE原根唯一，非充值/收益/Fill/公共资金认领。无价依赖时不取价格。S无snapshot、无真实方向开关，固定实际配置/计划/可信头及合法初始空状态，不预造指标/H/计数或触发交易。P/S原分量回执与BT ACTIVE/slot owner/init receipt、原初始检查点及原数据引用同库同事务可靠成立。
4. 未证初始化提交不调用Trading/Strategy正式轮；核相同原键与全体P/S/BT实际原子效果，不凭P行、runtime或空slot单独确认。已可靠成功复用原本金/锚、固定条件及身份；原未成且全部旧路径封闭才同原键续办，不产生第二原初始化或新run。独立可靠失败若有真实部分/冲突，保实际未知而非直接释放。
5. 槽释放仅BT-20/21的可靠终结及准确原封闭集合；正常重启原槽仍指原run，按BT-18恢复原执行代次/当前位置，不重新领取/初始化另一run。独立普通失败只有真实原槽及必要责任可靠终结才下一项；不把槽释放等同数据引用/历史删除。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-16-T01 | 多symbol/task两个后台同时领取 | 真实短排他只一槽owner，稳定序，其他排队，无全局详情泄露。 |
| BT-16-T02 | 领取前/后整批或单项取消 | 先取消无初始化；领取先成只收口原run，不重复本金。 |
| BT-16-T03 | 初始化中任一owner写失败、COMMIT未知 | P/S/BT原子集合，未知保槽/引用，查原键，绝不先推进。 |
| BT-16-T04 | 独立子项各X，源已改删、同数据集 | 固定原配置，独立首锚/资金/状态，不造公共钱包/快照。 |
| BT-16-T05 | 资源竞争/后台worker停止、原槽结局未知 | 可靠边界等待，必要实时优先，不抢占/提前放槽或跳历史点。 |

---

<a id="bt-17"></a>
## BT-17 固定历史钟与共同模拟推进

### 1. 时间、位置及实际阶段

设A=from，I=固定intervalUs，E=to，D=1000000微秒。合法正式点为A+nI（n≥0且点<E）；合法目标秒为[a,a+D)完整位于[A,E)。已完成秒在endExclusive≤当前固定历史钟才可消费。初始A可做首正式轮但无更早输入；最后E可完成[a=E-D,E)的原合法旧观察及其经济，E本身不是新正式点/新建单时点。对唯一首目标跨截止的IOC保真实未观察/受限截止责任，不改目标或记普通零成；GTC保截止原有效余量。计划及所有秒按精确整数无溢出合并，不要求I整秒，非整15m桶不补前缀。无真实历史接收记录标HISTORICAL_AVAILABLE_AT_CLOSE。

| Checkpoint实际分量 | 语义 |
| --- | --- |
| scope/fixedBasisRef | 实际原子运行、symbol、固定数据集及真实配置/模型/程序/计划，原初始化根与回执。 |
| completedThrough / nextSecondEnd / nextRoundAt | 可证前序及下一实际边界，半开完成范围与当前尚未完成位置分开；不是最大时间。 |
| position / phase | 当前准入逻辑时点及OBSERVE、ECON、ROUND、POST、CHECKPOINT或CLOSING实际未完阶段；不造逐点PREPARED或永久attempt。 |
| gate / epoch / references | 原槽grant/执行代次、原控制及S实际资格投影修订、实际待核原Observation/Fill/fee/交付/回执/原RoundKey/Candidate/接纳或取消及范围；只保最小真实原引用/证据。 |

原计划、历史位置和每个业务根独立于执行代次；代次只封旧路径。每次打开一个准确下一边界，BT将原checkpoint待做位置及同一S runtime窄执行投影在同一短事务可靠登记；已成阶段可用原owner实际证据派生，尽量只在必要边界提交进度。S投影不是第二历史槽或第二独立检查点，不允许其独立超前/换位置。可将一段实际完整读取且已证无待观察旧单、正式点、NAV义务及未清影响的连续空秒在有界循环内逐秒验证/必要输入积累后一次可靠压缩进度，不造逐秒空订单或正式历史；不能凭最大秒/数量、普通零成交、批量近似或空页跳过应处理秒，计划点不得压缩遗漏。任何非空真实需要先逐原阶段处理。

### 2. 共用顺序（TR-14～17 / ST-46～51）

```text
while exact slot owner and fixed epoch are valid:
    if original cancellation is recorded: finish permitted original work, enter closing
    reconcile unfinished original position before opening another
    t = min(nextSecondEnd, nextRoundAt, E)  # only actual remaining points
    admit exact position t in original BT + S short transaction
    if a completed target ends at t:
        bounded BT-06 readHistory of original [t-D,t)
        Trading.observeTarget(exact target, original HistoryInput)
        verify complete original eligible old order set + actual economic predecessor
        resume original delivery/application/ACK as required, no re-match
    prove the old-observation phase complete (including a proven empty phase)
    if t is a formal plan point and t < E and still authorized:
        prepare legal input and original NAV observation at t
        Strategy.evaluate(original RoundTrigger)
        only committed original RoundKey: read full original committed Candidate set
        for each original candidate in stable business order:
            ensure required original risk observation and actual currentness
            Trading.acceptCandidate (including internal TR-13 takeover when applicable)
        resolve actual post phases and required economics, no new round
    verify actual predecessor/coverage and original outcomes in short transaction
    update checkpoint + close/advance narrow grant together
    if t == E: enter closing; no next round/order
```

- 同一时点先处理合法旧单观察及可靠经济，再固定NAV/正式轮全部真实旧份额、轮初资金和输入，Strategy按原完整判断提交，后序T-ACCEPT使用原Candidate；逐秒观察不推进S指标/H或机会计数，Fill的firstFill/VWAP/统计原businessAt仍按T/P一次可靠处理。原已可靠回款可在固定前按P真实可周转本金使用，固定后回款/新仓不能加入同轮。不得改变H01/H02及J04真实阶段、R05固定S/接管、R09精确净利保护或原六机会。无交易、亏损、合法样本不足/UNKNOWN是正常业务，不是技术失败。
- 历史输入仅原BT-06有活动引用的固定内容。B使用M现有register/freeze/readFixedPage/releaseFixed等能力建立准确自身HISTORY需求，continuous=false，不为执行重新获取/订阅。S根据自身实际固定配置/可信前态/旧对象返回精确所需范围字段（下方planBacktestInput），B按该实际需求从文件有界读取合法页，明确转交实际不可变值及原证据；接收S/T以自己的合法消费者复核/固定，不使用B私有文件路径或越权DemandKey。M固定历史聚合仍MK-13/14/16，允许有界逐块聚合/流式连续计算，实际已完成输入与固定范围/覆盖逐段核对；需要大范围不要求一次载入所有原1s，按必要状态/完整桶和原组件增量/有界页组织，不改样本或起点。实际资源不足保原位置等待，不能偷用缓存15m或缩窗口。已有必要不可变实际值/证据在合法传递后可释放本消费者临时引用，必要正式依据独立可靠保全；不将hash、可淘汰引用或旧需求当实际正文。
- 原T建单和观察完全由TR-14/15/16主定义：LIMIT IOC买及GTC卖，close代理、全成/零成、原限价、固定0～5%两费率及实际精确资产费单位；正常Fee根/原reservation/逻辑容量和经济分量沿PF-01～03/38，BT不直接生成成交或应用账。只有确切有证无新成交价的完整零成交与缺失/未知分别表达。新单建单时刻S=合法历史建单生效点（非CPU/提交时间），首目标ceil(S/D)D；目标在建单后唯一正确完整秒。历史[16,17)的close不能在16.5使用；S=15.520或16.000秒均首目标[16,17)，到17.000完整结束后才判。实际合法非整秒计划点16.5不能读取[16,17)终值。
- 同一目标原旧订单全集由T确定（含原未决），不得由B筛选盈利单。稳定业务顺序：原建单历史位置、原正式RoundKey的scheduledAt及subject的可复现祖先键；BUY_SLOT固定标记，EXIT用原logicalBuy的创建RoundKey/BUY_SLOT及原share分配稳定原根/子序，接管沿同一原share及原合法触发/取消关联；同一逻辑来源及类型内原稳定子身份。规范固定字节序/数值比较、版本随任务条件保存；随机runId/orderId/shareId、DB插入/线程顺序或盈亏不作业务择序。必要稳定子序由S/P/T在原创建/分配/接纳事实中固定，不建排序账/队列，不改变原同份额止损优先及唯一退出。相同键异内容或无法证明全集/顺序待核，不退回UUID择序。Strategy旧EXIT可采用同一稳定祖先排序，BUY仍用固定轮初资金及唯一BUY_SLOT；不借候选顺序增加本轮本金。BT正常模拟不允许人工部分流动性成交。
- 每个阶段仅消费其真实已成原身份及必要原子集合，部分结果/未完页继续准确范围；交易运输ACK晚与实际P已应用区分。原正式轮若可靠COMMITTED，不因后序失败降格成HOLD/重算；从原RoundOutcome/readOutcome取得实际完整原Candidate身份集合，以readCandidate取实际依据，readEligibleCandidates仅筛当前可用，不能以筛后空集证明原后序已完成。逐原Candidate确认可靠接纳/原接管、已证拒绝或真实失效及实际必要影响，不能跳过未见候选；集合未证则待核。STOP_LOSS有旧责任时仍由原acceptCandidate的内部TR-13路径处置（接管取消/封闭的真实结果不冒称新单已成，接管后只允许新合法正式轮另判新止损），不得另开BT取消/接管API。只续原Candidate/接纳/接管/原未完后序。合法已证无新动作的业务拒绝/失效可封原后序；未知不当拒绝或普通零成；不能跳过应完成点。R07不保存普通完整轮/最新完整普通轮，不打印/缓存/专属打印SSE，保实际关键判断/原依据、防重/可信状态、实际观察/订单/经济及必要缺口。
- PF-17实际独立NAV在固定正式节奏、原成交/费用经济及必要接纳前风险检查处按原合法价格证据处理（BT在实际POST前序按原实际风险需求调用P observeBacktestNav REQUIRED_ACTION，已证同一观察可复用；T仍核PF-37/38原最终风险/经济），不增加1s全量NAV采样线程。观察与正式轮不是同一计算；同实际原键只一次，T-ECON已证原NAV效果不重复写。回撤锁存达阈值禁止新自动买入，保持原合法旧单、退出/止损及风险保护，不强平；BT固定条件无交互恢复，不因反弹/重启自动解锁。正常终态额外按可靠实际截止估值固定实际最终结果，未知不给0、不造峰值。

### 3. 最终进度与前序实际证明

BT推进checkpoint前在原操作/槽及task/run、实际S门、T必要范围及P资本实际保护下，以新RC核精确本位置所有必要原阶段：T真实旧单集合/观察及未解，P实际必要应用/回执/风险，S原RoundKey完整效果和应处理Candidate集合，T原接纳/接管及关闭原路径。只读分页/最大游标/旧display结果不能作最终证明，实际范围超预算分块准备再短锁核成员/修订；条件变化退出，不在锁内读文件/大扫。T/P独立尚在途的真实运输ACK不单独使已证经济无效，但必须有准确原待交/ACK责任，最终结束前核其必要闭包。每个实际原阶段已经可靠成立或有证无效果且允许封闭才可关闭其路径；不跳过未完必须执行的阶段。若未知，保当前位置及所有实际可能原键，不发布新授权。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-17-T01 | I=15s及非整秒I、起止边界 | 合并所有合法点/秒，E只结束旧观察，不在E新轮/订单。 |
| BT-17-T02 | 选区非整15m起点、源含更早/未来细根 | 不预热、不补首桶、不窥未来；合法样本不足按UNKNOWN。 |
| BT-17-T03 | 15.520/16.000建单、目标[16,17)，close99/101 | 唯一原目标、完成后代理判价、原限价及全成/零成，不能读未完成秒。 |
| BT-17-T04 | 无成交、缺行、冲突、实际空秒压缩 | 准确区别，逐秒合法证明，禁止跳必要目标/轮或填0价。 |
| BT-17-T05 | 同目标多单/随机IDs、不同分块与执行速度 | 固定原稳定业务顺序/完整成员，经济及原业务时间一致。 |
| BT-17-T06 | 旧卖回款在正式固定前/后、后序新仓 | 固定轮初真实本金及旧集合，后到不供同轮，新单不消费前秒。 |
| BT-17-T07 | 回撤锁存、恢复/方向/调资按钮或真实账户字段 | 仅原合法风险/旧单/退出，拒BT交互写及所有真实出口。 |
| BT-17-T08 | P应用已证而ACK晚、原必要经济未知 | 已证可用性与未交分开，未知不放依赖动作，保原责任。 |
| BT-17-T09 | 多子项相同固定条件、源规则更新、机器慢 | 独立状态、原模型和历史钟不变；R07无普通完整轮/打印。 |
| BT-17-T10 | 当前真实S/T/P阶段未知、晚到旧worker | 最终实际门内核原资格/成员，不能先推进checkpoint或补写历史。 |

---

<a id="bt-18"></a>
## BT-18 可信检查点及原结果恢复

启动/普通异常由BT有界核原实际未完槽及原run，原已可靠取消意图优先收口；普通后端退出可靠停止推进不结束任务。全程序重启仅BT在真实原条件、固定输入及程序兼容、旧执行者/原事务/迟到路径确证封闭、实际原状态及未完阶段可证后自动按原run接续；不要求本人每次重启恢复，不套REAL/Shadow许可。旧版本不可证、文件损坏/原条件丢失不换源/任务/重建本金。未知影响保WAITING_CHECK及实际原槽/引用；不把心跳、Future.cancel、线程停止、旧SELECT、404、普通空pending或最大revision当未成/闭合。

| 原故障/位置 | 核查及续办 |
| --- | --- |
| 原领取/初始化提交未知 | 原slot/task/run/S/P实际完整原子集合；已成不再初始化；无法证明确认前不推进。 |
| 已保存T-ACCEPT而回执丢 | readAcceptanceOutcome原AcceptanceKey及实际SimOrder/原预占/首目标，复用原成功；异常未建单沿原TR-12/14封旧未用，不补建新目标。 |
| 已可靠T-MERGE观察/Fill，游标落后 | readObservationOutcome/readExecutionProgress原观察与实际范围及原待交；不再撮合，只reconcileOriginal原未完效果。 |
| T-ECON已应用而ACK丢失 | PF-03 readEconomicReceipt原根/修订，补TR-04原ACK；同根差额0，不再扣款/加币，旧ACK不清新pending。真实新share另核原初绑键及管理接续，不能凭经济ACK确认初绑完成。 |
| 正式轮已可靠提交，后序/进度未完 | ST-51 readOutcome原RoundKey/原Candidate及T实际后序，原成功不重算；普通完整详情未留存不代表没成功。 |
| 原阶段确证无效果且旧尝试实际封闭 | 原历史位置尚未完成、原固定合法输入及真实前态可证，按同业务键/真实新执行资格合法继续；不新run/新轮/新订单身份。 |
| 仅更大游标/后续头/封闭但无准确成功证据 | 不据此证明旧阶段成功或跳跃；核完整原效果及仍未解范围，无法证实维持待核。 |

实际恢复先限制受影响新动作，取得与原写相同排他及实际资源，待原事务真正结束后另发新READ COMMITTED语句核原结果/真实原子集合；查无与迟到封闭独立，封闭自身未知同样保原键。实际旧执行者停止/失去推进能力和所有写/推进/发布/回调最终门内校验均须证明，不能只换epoch。真实已成事实保留；原未完合法交付可按已存原根接续（不因旧执行代次拒绝其既成事实）。同一可靠恢复事务在原槽/BT头、S窄投影及P原资本执行代次更新为新的合法epoch（原业务键、原固定条件、initKey及真实历史位置保持），旧grant永久无新动作资格。已到历史截止亦先核实际旧责任/必要ACK，再最终结束；不因墙钟时间前进或源重挂启动新任务。没有独立恢复服务、全量历史回放、逐轮永久attempt或自动修账；普通GET/HEAD/SSE不得调用原核查命令。

LAB-09固定报告的实际Java/PG有限证据（原观察COMMIT请求/响应丢失、落后游标、旧worker及ACK晚、稳定原业务序）支持原效果优先和少量进度。原实验不等完整生产S/P/M、全部控制、文件、生命周期、灾后或资源通过，全部原技术待验保持。LAB-08共享有界调度与单历史槽只作组织方向，非产品容量参数。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-18-T01 | 领取COMMIT未知、冷启动 | 核完整原集合，保槽，原成功不重复初始化。 |
| BT-18-T02 | T-ACCEPT/T-MERGE/T-ECON后故障及ACK晚 | 原身份/实际效果复用，不再建单、撮合或扣加资产。 |
| BT-18-T03 | 原成功轮、原已证未提交、仅旧封闭证据 | 分别只续后序、同原键合法重算、待核；不伪造普通成功。 |
| BT-18-T04 | 先推进游标的错误候选、查无/空pending | 拒领先及误判，原事实完整才推进，不回滚账本。 |
| BT-18-T05 | 旧执行者晚写/封闭提交未知/同代复活 | 实际旧路径封闭及门内拒旧，新epoch不改变业务键，未知保保护。 |
| BT-18-T06 | 固定文件/版本丢失、截止后ACK待交、取消已登记 | 不换输入/新任务；原合法后序仍核，取消优先且不造新交易。 |

---

P06-F01：原BT合法历史推进/reconcileOriginal按[TR-04管理证据及初绑](../trading/FACTS.md#share-handoff)和TR-17实际进度，核原真实管理前序及P新share创建后S初绑，使用原固定子run配置和稳定业务序，保独立历史槽/S gate，不新增观察、撮合、正式轮或跳历史位置。必要接续未核不得令检查点领先；已成经济/绑定各自原键复用，旧worker封闭后才合法续办。正常终结核原真实闭包与接续不再适用证据，异常仍四条件、真实未解及永久封闭；原P04-A01未清依赖/受损未解阻删，不因ACK或封闭字样提前放槽/删历史。

<a id="bt-19"></a>
## BT-19 整批及单项取消

**POST /tasks/{taskId}/cancel/preview → CancelPreview；POST /tasks/{taskId}/cancel → OperationView + BacktestCancelReceipt**。共同请求targetKind=TASK或RUN，RUN必有准确runId，TASK禁止runId；核symbol/父子实际归属。预览只读，返回实际受影响run集合/准确可核引用、各实际阶段及已知进度、原已发生事实保持、期末/取消实际截止及未卖仓/未完成GTC可能性、独立保留/未知、可确认性和真实影响依据。本人一次明确确认取消意图，不宣称预览时点就是最终截止；实际执行可在原合法边界前继续，已经完成的项不倒改。确认请求operationId、准确目标、expectedTaskRevision或expectedRunControlRevision（实际控制/目标集合而非每次普通进度数值）、previewRef及明确本人确认。重大目标/资格变化须重预览；单纯已终结子项范围缩小按原说明NO_CHANGE/实际结果表达，不扩大目标或隐藏未决。明确本人取消不是强制正常终结、异常接受、删除、卖仓或改策略。

### 1. 原意图与实际生效

- 原operation排他→必要槽/task/run及实际S门，短RC核真实目标/原取消/领取/终态及原可靠结果。整批先可靠保存task取消意图、禁止后续领取/初始化，准确绑定确认时原全部子项，保原回执；单项只封该run，其他子项仍按合法队列。原可靠意图与当前活动run的新动作封闭投影在同一事务成立；队列项无需S/P行。若整批原持槽子项属于该task，必须在同一事务核并更新其S实际gate，不能留异步禁新空窗。未知不因UI点击假称已封。
- 取消意图先生效时不得打开新历史位置、生成新正式轮或新候选接纳。对于已准入同一实际历史边界，合法旧观察与控制先后遵TR-17：能证明控制先于原观察则不观察；同一边界实际先后不能分清时只允许已准入的原合法旧观察先、控制后（先核其本来合法），先处理原已成经济，不因新取消选择价格；不再准入下一秒或新增轮/接纳。已有可靠轮/建单/Fill/fee照存，未接纳的候选失去新建单资格，不假改原判断或释放已成占用。原在途事务及未知按实际原键核。取消实际生效截止是可靠可证停止历史推进的位置和边界知识，不是UI点击/墙钟或事后有利价格。
- 已排队且可证未初始化/无迟到领取的原子项，在原task/run与dataset引用资源下可靠终结CANCELLED、init=NOT_OCCURRED、无经济结果，释放仅自身持久引用及排队责任，保原固定条件/结果及原回执；不造初始本金/NAV/零收益交易结果，不取其他run的槽或取消其读pin。整批可有界逐项收口，未可靠全部完成仍PENDING；完成子项保持原成功/失败事实。取消目标已可靠终结且无新效果可NO_CHANGE。
- 活动/未知子项进入BT-20准确CLOSING；未完原责任不强制正常失败或清零。重复取消同原键原结果，其他原合法同时取消/正常到期/异常终止的竞争以原真实生效先后及实际终态为准；不重复收口或覆盖已成终态。提交未知查原操作，不换键。重启继续原取消意图和收尾，不生成新交易。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-19-T01 | 多子项整批取消vs领取 | 先封后续领取，已成初始化依原收口，未初始化项不建资金。 |
| BT-19-T02 | 单项取消、另一子项/读pin | 只释该项真实自有引用，不取消其它任务/槽。 |
| BT-19-T03 | 同边界合法观察与取消、取消先生效 | 按真实先后/固定合法观察优先规则；不按价格择序、不补下一秒。 |
| BT-19-T04 | 正式轮/建单已成、候选未接纳 | 保既成事实，旧候选无新资格，不假撤/改判断。 |
| BT-19-T05 | 意图提交未知、重启、整批部分终结 | 原键核查/续收口，未全终结PENDING，不造新交易。 |
| BT-19-T06 | 已完成项、目标变化或他symbol/错误run | 不倒改原结果/扩大范围，准确拒或重预览。 |

---

<a id="bt-20"></a>
## BT-20 正常到期、取消及已证失败收口

后台 finalizeOriginal 只消费原正常到期、本人可靠取消或实际有证技术失败的原范围；正常到期不是新的本人确认。终结原键由准确run+原终结意图（到期固定计划、原cancel或实际失败原责任）稳定定位，同一run只一次可靠终态，正常/异常不得覆盖。真实区间完成、已证失败/原因与未核分别表达。

1. BT按真实历史截止和原实际先后进入CLOSING，同一原短事务封新历史位置、正式评估和Candidate/新建单；适用T实际执行侧关闭[TR-17 closeExecutionForEnd](../../modules/trading/SIMULATION.md#simulation-restart-and-end)，核合法旧观察、已成经济、原待交/回执、原请求及真实范围。期末未卖仓/尾量、未完成GTC及其原预占/容量/原截止订单责任保真实快照（截至期末仍有效，测试已结束），不强平、不假撤清、改价、再撮合或消费未来秒；不套Shadow全部撤核及REAL E05公共资产/遗留。IOC首目标越截止真实标原截止/受限，不作普通价格不符零成。已成事实即使ACK晚于截止仍按原businessAt保全/核清，不能先放槽。
2. P按原PF-17/19固定准确截止实际可证资产/估值及统计（BT-22），无必要价时可独立得可信现金权益，有依价资产而无合法估值则准确缺证。实际结束时不以当前市价重算、插值造NAV峰值；最后可信值标历史。S原成功轮/关键事实/固定依据及真实结束封闭；T原执行事实及未完成GTC截止集合有证，P原必要实际经济/占用/未解范围核清。普通缺估值不等经济根未知，若其余真实责任及执行路径可靠闭合可正常终结但结果限制/不可可信排序；实际必要事实/原未知未核则保持待核，不能借“失败”提前放槽。
3. 门外准备准确终态结果/原实际证据、所有必要成员及版本、实际文件引用依赖/读者封闭。原短事务取得原终结键、slot/task/run、dataset头/原活动引用、S原gate及T实际执行资源→P资本及末端。实际最终核锁定旧写路径已停止/封闭、原完整阶段及必要经济闭包（T/P权威）、实际截止/结果依据、仍依赖数据集正文的必要证据已由各owner可靠独立保存或保准确独立引用、真实自有范围及原修订；在同一事务S永久封闭、T执行侧原封闭证据、P最终可靠经济截面/本scope写封闭、BT不可变结果/终态/原回执及只释放本run准确槽和不再需要的自有活动引用。独立读pin及仍需正文的证据引用必须保留，其他排队/活动项不动；未可靠终结不得放槽。终态不等自动历史删除。已证未初始化排队取消/技术失败用真实无初始经济的终态路径，不强行调用P/S/T初始化；原是否初始化未知先核。
4. 终态COMMIT未知不提前释放实际执行能力给新run；取得原同排他及新RC核实际整体结果、槽owner/代次、原P/S/T效果和引用。若已可靠原终结则复用，不重开执行/再次应用经济；若未知保原可能责任，不以显示结束当可领取。实际槽已可靠空且旧路径确证封闭方可下一个。task聚合全部原子项已可靠终结才FINISHED，可显示部分失败/取消；各子项结果独立，不因亏损/无交易判失败。独立有证失败不阻其他可信项，共同输入/模型/DB故障限制真实受影响范围，不无条件全局冻结无关实时。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-20-T01 | E截止有留仓/尾量/未完成GTC及跨截止IOC | 保真实截止责任，禁止强平、假撤、未来成交或零成伪报。 |
| BT-20-T02 | 原Fill已应用、截止后ACK未完 | 续原必要ACK/闭包，不重撮合；必要未知不提前放槽。 |
| BT-20-T03 | 费用/应用未知与仅估值缺证 | 区分正常终结依赖；未解经济待核，缺估值标限制不填0。 |
| BT-20-T04 | 终结与旧worker/回调竞争、COMMIT未知 | 全部原门封闭与结果/槽/自有引用同可靠集合，未知不重领。 |
| BT-20-T05 | 独立子项技术失败/共同数据损坏 | 已证独立失败可继续其他项，实际共同影响限制，不掩盖未知。 |
| BT-20-T06 | 未初始化可靠取消/失败及task部分结束 | 不造本金/零收益，全部可靠终结才整批结束，历史不删。 |

---

<a id="bt-21"></a>
## BT-21 受损异常终止

**POST /tasks/{taskId}/runs/{runId}/abnormal-end/preview → AbnormalEndPreview；POST 同路径 /abnormal-end → OperationView + AbnormalEndReceipt**。

仅准确已受损/必要事实未核且无法正常恢复或取消的原run。普通超时、资源等待、关页或WAITING_CHECK本身不是条件。预览只读实际可证失败、原操作/槽/任务及事实修订、原正常终止T1的实际结局/未知、完整已知/未知影响正文（原资产、成本、订单、预占、费用、应用、未决、数据引用、实际停止/永久封闭证据及不完整结果影响）、原将释放的准确自身资格及保留责任；给原影响引用/有效依据及eligibility/reasons。不得用“接受不完整”替实际停止/永久封闭证明。若真实旧路径尚不能证实停止和永久封闭的实际条件，则不能给可确认资格；原受损运行的合法后端保护/核查可独立按原责任先封新推进并建立实际停止及可封闭证据，普通预览/GET不触发该写。预览不得假称已完成终止；尚须最终永久封闭的实际入口必须在原异常确认的同一事务内真实封闭并重核完整影响，不能等释放槽后再补保护。未获本人异常影响确认前不借准备擅自完成异常终结。本人明确确认绑定准确run/scope/资格/事实修订及完整真实已知未知影响，原operationId、expected revisions、原预览依据；变化需重看影响。原正常终止T1未知先核原T1，T2是独立明确新意图并关联T1，T1成功拒覆盖。

**四项同时成立**：①旧实际执行者与原事务可靠停止；②所有推进、恢复、观察、成交、原经济交付/ACK、控制回调及迟到写/发布永久封闭（并非只增epoch/interrupt）；③完整已知及未知影响真实正文可靠保存；④Human对准确影响明确接受不完整结果。原短事务按BT-20相同全序取得原操作、slot/task/run/dataset、S/T/P真实必要资源，核实际四条件及完整成员/实际修订，保存FAILED / DAMAGED_ABNORMAL_TERMINATION / INCOMPLETE、准确unresolved及影响正文、原确认/实际封闭及回执，并在同一可靠集合永久封闭旧路径及只释放该run准确自有历史槽/队列和不再需要的自有活动引用。经济未知明确保留，不补账、不清余额/订单/费用/占用/尾量，不改其他run、数据集、REAL/E05；仍需正文的实际证据及独立读者引用不动。提交未知查原键，不提前放槽；旧终态永久不再推进/恢复/观察/自动补账，不入可信比较。操作可靠完成与经济仍未核分开显示；不自动删历史、不新建重试任务。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-21-T01 | 四条件任缺一、仅超时/线程退出/代次改变 | 不异常终结/放槽，保实际未知，不能用本人确认代证据。 |
| BT-21-T02 | 四条件齐备、实际未知经济/原未清占用 | 原可靠不完整终态+真实影响+准确自有释放，保未知及原事实。 |
| BT-21-T03 | 原T1未知/成功，T2异常确认 | 先核T1；成功不覆盖，合法T2独立意图，未知不换键。 |
| BT-21-T04 | 异常提交未知/旧回调、其他run/读者 | 永久封闭有证后只释自身，未知不提前放槽或清其他引用。 |
| BT-21-T05 | 异常终态查看/重启/原设置新建 | 不复活/自动补账或排序，独立新任务另预览确认。 |

---

<a id="simulation-seams"></a>
## 实际跨owner主定义导航

以下为正式owner接缝。Backtest负责外层调用，保持S→P/M、T→S/P/M/A既有方向；M/P/S/T不得依赖Backtest或其私表/目录。原P03 REAL专用接口全部保持。只使用实际同库事务、原运行头和既有业务资源，不建立通用执行token服务、第二历史槽、协调模块、通用状态写接口或新账本。各owner公开逻辑方法可在实施方案有证等价合并普通类型/私有实现，不改变原作用域/真实原子效果。

<a id="strategy-seam"></a>
- [Strategy原历史资格](../strategy/CONTROL.md#strategy-backtest-lifecycle)。
<a id="portfolio-seam"></a>
- [Portfolio原虚拟经济](../portfolio/LIFECYCLE.md#portfolio-backtest-lifecycle)。
<a id="trading-seam"></a>
- [Trading原历史执行](../trading/SIMULATION.md#trading-backtest-execution)。

<a id="execution-data"></a>
## 数据、原子集合及保留责任

唯一[DATABASE](../../03-DATABASE.md#backtest-data)及[真实原子集合](../../03-DATABASE.md#p04-atomic-sets)为详细数据主定义。

| 可靠边界 | 实际同库原子集合 |
| --- | --- |
| 领取/初始化 | BT唯一槽/原run/自有引用核、S真实初始runtime/固定计划、P INITIAL_BASELINE/首锚、原回执；不前置建本金。 |
| 位置准入/进度/取消 | 原BT checkpoint/实际原task/run与S窄投影同事务；真实T/P/S阶段分别可靠，先实际效果后进度；整批取消同时封持槽项新准入。 |
| 恢复 | 原同操作排他、新RC、真实旧路径封闭，原BT slot/epoch与S gate/P资本实际epoch同事务；不重新初始化或换业务根。 |
| 正常/异常终结 | 原S封闭/T原执行证明/P经济截面和永久写封闭/BT真实终态与准确自有槽/引用释放及回执同事务；已成事实、实际未知与截止分开。 |


本批适用原V-04/06～12/13/14/17/18/19、X-01/06～14/17/19/22/23/29～31、F03-N01～06、F05-N07/08、P02-PRE-N06及原LAB-08/09技术待验全部保留。实际来源规则及费用单位、Java/PG跨owner真实共享事务、锁序/未知/旧路径、完整固定输入和稳定业务序、历史钟/风险及经济纵向闭包、文件/资源/备份/灾后、所有模拟真实私有及发撤出口零调用仍须工程证据。本稿不是独立审核或工程结果，不重跑实验。P04-A01方案A已HUMAN_CONFIRMED；可靠终态不自动删除，实际整体历史删除按[共同安全合同](../../02-SYSTEM.md#simulation-history-deletion)及相应RESULT功能。原必要保留责任及独立对象不变。
