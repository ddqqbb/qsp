# Backtest / EXECUTION — 单历史槽、共同模拟编排及终止

> P04-2 DOCS_ONLY 候选；父基线 ef6430c251b03d221919f0391cc4e847d384ac2c；未正式迁移/独立审核/Human验收，全部工程 NOT_EXECUTED。[TASK](TASK.md#functions) / [DATASET](DATASET.md#functions) / [RESULT](RESULT.md#functions)；[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。原P01/P02/P03 HUMAN_PASS及原正文/验收、BT-01～09保持。下列M/P/S/T接缝是完整待合入候选，未假称原接口已实施。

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
| HistorySlot | 全程序一个稳定资源（候选backtest_history_slot固定singleton键），ownerRunId/taskId/symbol（空槽有可靠证据才可空）、grantRevision、executionEpoch、真实领取/释放原身份及可靠状态；未知/原执行未封闭仍占槽，不设租约超时抢占。不是线程池。 |
| ClaimBasis | 原task/run QUEUED、整批/单项取消意图、原dataset/content及活动引用、固定全部条件/版本、实际资源、原队列顺序、拟新执行代次；只由BT实际后台取得，不从客户端或S运行头反推。 |
| InitReceipt | 原run、原稳定initKey（runId对应唯一初始化身份）、实际固定条件/原scope、P初始经济根及首锚、S原runtime/固定计划/实际初始状态、原槽领取/代次及同一外层可靠结果。 |

历史槽权威只在Backtest；子运行可靠领取时初始化，排队及未初始化取消不建经济/策略行。全程序共享有界worker/DB连接/历史块；一个后台driver对实际持槽run串行推进，资源不可得在可靠边界等待并释放临时worker/连接/块引用（不释放历史资格），不为每个run/秒/轮建线程、定时任务或第二队列。沿LAB-08的普通有界资源组织：必要实时行情、事实/控制/正式保存优先，后台派发前检查实际worker/连接/队列预算，保必要资源余量；不在worker内长期等permit，不要求虚拟线程、实验固定线程数或硬实时保证。后台普通扫描原未完/QUEUED即可，唤醒合并；不补LIVE漏轮。多个任务允许排队，无人为任务总量上限，实际资源不足如实限制。

### 2. 领取与可靠初始化

1. 检查真实本机单安装执行能力（复用SYSTEM原程序启动/关闭边界；模拟不取得真实交易专用门/Claim或第二OS交易锁）。原slot空且可靠、无旧实际执行者可继续推进时，按TASK固定FIFO选择第一个合格未终结子项。队头存在未证领取/原效果则核原责任，不跳过未知槽。已证未初始化的取消项可依BT-19处理。门外核原条件、可读固定输入、版本/模型/实际资源；资源暂限不更改原选择或假失败。若可靠确认输入/版本无法合法执行，按BT-20可靠失败/待核区分，不用当前策略或重新获取数据集修复。
2. 同一短RC事务取得原领取/初始化键、singleton历史槽、task/run、dataset引用及实际S早序资源，再P本scope资本及末端资源。锁后以新RC核真实槽/旧路径、原取消/顺序、全部固定条件及自有引用，未证或不适用退出。领取与取消同门：取消先可靠封闭则不初始化；领取先可靠成立则后续取消收口已成初始化。为该run唯一initKey及稳定原grant/epoch建立S runtime和P独立经济（下方实际候选）；初始历史钟为range.from、第一计划点anchor、checkpoint为未完成首边界，不造第一轮/订单。固定源来自BT确认的原全文，不再调用fixSavedConfig。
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
| T-ECON已应用而ACK丢失 | PF-03 readEconomicReceipt原根/修订，补TR-04原ACK；同根差额0，不再扣款/加币，旧ACK不清新pending。 |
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
## 实际跨owner候选（后续正式合入正文，非本轮正式修改）

以下是现行模块缺少的真实接缝。Backtest负责外层调用，保持S→P/M、T→S/P/M/A既有方向；M/P/S/T不得依赖Backtest或其私表/目录。原P03 REAL专用接口全部保持。只使用实际同库事务、原运行头和既有业务资源，不建立通用执行token服务、第二历史槽、协调模块、通用状态写接口或新账本。下列候选逻辑方法可在实施方案有证等价合并普通类型/私有实现，不改变原作用域/真实原子效果。

<a id="strategy-seam"></a>
### S正式合入候选：模拟固定运行及窄历史资格

目标[Strategy CONTROL](../../modules/strategy/CONTROL.md#control-api)，固定Blob 076c454d2190f8d45c4caba8c9c69f4ffea6cba0，在REAL生命周期附属合同之外追加本Backtest附属节；[EVALUATION](../../modules/strategy/EVALUATION.md#schedule-contract)，固定Blob 2f983a09ae1fe691869a2ce1e6e0b42b628c8107，在ST-46 RoundTrigger、ST-47固定输入、ST-49最终资格、ST-50当前性及ST-51恢复对应段末按下列完整增补适用BT；原五组及REAL十方法、原功能/验收行不改。[Strategy README](../../modules/strategy/README.md#functions)，Blob 7e0a7da395c28eabd3e987df457f3c82b645c5e5，接口目录增加本组及5方法（候选）。

**可合入正文：StrategyBacktestLifecycleApi（五方法，无HTTP）**

```java
BacktestGateLocked lockBacktestExecution(BacktestGateCheck input);
BacktestRuntimeReceipt initializeBacktestRuntime(BacktestRuntimeInit input);
BacktestGateReceipt advanceBacktestGate(BacktestGateTransition input);
BacktestInputDemand planBacktestInput(BacktestInputDemandRequest input);
BacktestSealReceipt sealBacktestRuntime(BacktestSealCommand input);
```

| S自有公开值 | 准确字段/约束 |
| --- | --- |
| BacktestGateCheck/Locked | scope=BACKTEST/symbol、准确taskId/原grant、executionEpoch、原业务键/动作类型及position/phase、expected gateRevision/实际固定条件引用；INIT可无旧runtime但须本次原真实拟建scope。Locked为S实际取得准确原scope/control资源后新RC所核真实前态/完整适用证据及同事务绑定，不是客户端/可序列化Permit或独立业务许可。 |
| BacktestRuntimeInit/Receipt | 原同事务初始Locked、原真实BT领取/唯一initKey、实际固定完整FixedConfig/版本及TaskFixedBasis中立实际必要字段（dataset/manifest/range/ModelBasis/固定schedule）、准确原grant/epoch、实际原初始化历史起点；输出S原runtime/固定依据/plan及原分量回执，可靠成功只随外层。 |
| BacktestGateTransition/Receipt | 原Locked及实际旧/新窄grant、原checkpoint/固定位置及真实前序/控制证据、唯一合法变更类型OPEN_POSITION / COMPLETE_OBSERVE / COMPLETE_ROUND / CLOSE_POSITION / BEGIN_CLOSE / RECOVER_EPOCH，原确切作用域/epoch/实际原键和必要影响；输出准确新gate及原分量知识，非任意设置状态或第二原操作。 |
| BacktestInputDemandRequest/BacktestInputDemand | 原已合法准入scope、原RoundKey/实际历史时点、原固定完整配置/版本及已固定身份、真实gate/前态修订；返回实际ST-47原对象/输入需求及适用范围字段、合法allowedFrom/knownThrough、必要前态/样本/价格路径、原需求修订和Reason；只读/纯准备，不推进轮、创建任务或联网。 |
| BacktestSealCommand/Receipt | 原Closing Locked、准确原终结键及实际截止、已证原S轮/候选封闭、实际必要原未解范围、正常或经四条件确认的异常依据及原真实旧路径停止/封闭证明；输出原S永久封闭及实际可信前态/未解引用，非BT最终结束或放槽回执。 |

1. BT唯一slot、task/run及业务进度由BT owner持有。S只在原strategy_runtime内保存原固定依据引用、实际schedule/执行代次、必要窄backtestGrant={taskId,slotGrantRevision,epoch,fixedBasisIdentity,admittedPosition?,phase,gateRevision,closingBoundary?,sealRef?}。此为同一BT可靠外层事务产生的下游可核准入投影，不能独立领取槽、变化固定条件、批准开始或自行推进。S只允许实际Backtest后端调用init/transition/seal/plan；无任意前端或T调用改权限。实际允许的模块调用、外层同连接/事务、scope真实锁及原分量回执是权限依据，不能仅用caller字段、hash/布尔持锁声明。原固定内容由BT唯一保存，S持准确实际引用及固定内容/版本身份，执行时经允许方向传入实际完整FixedConfig并核原固定身份/真实内容（内容摘要用于一致性，不替原全文），不反向查询BT、源当前行或生成snapshot。实际S算法/必要保留证据仍由S保存。
2. lockBacktestExecution须在原操作排他后、T/P前序位置取得同一S scope/control稳定排他，实际空键按稳定scope键保护，不凭查无行。等待旧事务后以真正新RC读取当前头、原唯一资格、旧路径、准确epoch及position/phase；返回仅当本次要求实际允许。T合法模拟写在原最终事务直接调用本方法，S自身ST-49同样取原资源核实际gate，原readBasis可投影真实gate/固定条件/生命周期及实际限制但普通read不锁、不授许可。已可靠历史回执仍可只读。S/T实际必要写/发布、候选接纳/止损接管、原观察/取消/交付及ACK均最终核实际适用gate；已成事实可在合法原未完责任下续，不拒已成效果。旧epoch不能通过重读获取新epoch；不产生新业务身份。
3. initializeBacktestRuntime仅原BT领取同事务，S早序锁下确证原scope未初始化/无旧责任；写原固定子运行引用及计划anchor=from、interval/scheduleRevision，初始可信前态、实际gate尚无已准入位置，executionEpoch与真实slot grant一致。BT无current_snapshot、buy_enabled/sell_enabled、main_control业务值或REAL首次START动作；无普通正式轮、H、候选、虚构LIVE序。原S分量回执与P资本初始化/BT槽同外层可靠成立，未知不得推进。
4. advanceBacktestGate只在BT同事务与原checkpoint/slot核真实一致后更新：OPEN_POSITION只准入准确最小下一合法秒/计划/截止（已证空秒压缩后亦须实际下一位置），OBSERVE允许仅该原目标及必要原经济；COMPLETE_OBSERVE以T原完整应处理集合/必要P前序真实证据，若实际计划点则开放ROUND否则仅允许CLOSE_POSITION。若该历史位置无已完成目标（含首点A），须先证本位置原应观察集合为空及必要前序，而非造零成交。COMPLETE_ROUND以原S实际可靠整轮/必要结果开放POST（只消费该原轮可靠候选及原后序）；CLOSE_POSITION以实际完整原后序或合法已证无效果封闭该位置，下一位置须BT新准入；同时关闭准确本位置窄资格及推进BT原checkpoint，不得以单个S头证明T/P前序。BEGIN_CLOSE由可靠取消/截止/已证失败设置DRAIN：禁新位置/轮/接纳；允许已准入且原同边界规则确实合法的旧观察及已成原经济/必要ACK，不允许新交易；准确记录实际截止/未完范围。RECOVER_EPOCH只在原slot所有者不变、原实际旧执行者/事务及迟到路径已证关闭、原结果/未完阶段核清后与BT及P更新同事务，不改变原业务点或恢复已封闭候选。未知不能提升资格。此窄投影和BT进度在同一事务改变，不允许独立写成两个权威；不为每个秒/轮写永久permit/attempt，已证空秒可按原BT完整范围证据合并。
5. ST-46/47 RoundTrigger对于BT增加实际historyContext={准确原BT fixedBasisRef及完整FixedConfig/版本、原HistoryInput或有证实际不可变分块/合法聚合值及原内容/范围证明、实际原gate/plan/epoch/position、原planBacktestInput需求身份}。BT实际输入规划通过planBacktestInput按ST-47/S04真实路径、旧份额/必要经济及可信前态计算所需范围/字段，返回合法需求及修订；不获取网络、不创建永久计划。BT从BT-06有界读取原值，沿MK-16合法聚合/固定实际页块转交；S以自身消费上下文核实际值/原证据与该需求及固定输入、原合法起止/可知截止，缺页不拼后来内容。历史大范围按真实固定页/连续算法有界处理，能证的不可变实际分块/聚合可共享，不能只交文件路径/hash或读取BT私表；不增加历史输入回调服务。最终ST-49核真实原完整对象/前态/依赖及锁内gate，准确ROUND原点才允许一次统一evaluate，禁止旧epoch/超期位置、CLOSING/SEALED或后来源。ST-50 Candidate固定原BT位置/来源/版本/稳定祖先键（同份额/买来源可复现比较规则见TR-17），仅POST原点消费；不套墙钟TTL。ST-51原成功只续原后序，原未成且旧尝试封闭才同RoundKey重算；不独立推进BT游标或放槽。
6. sealBacktestRuntime仅原BT最终短事务：已BEGIN_CLOSE、真实原旧轮/计算/候选/发布及控制路径停止或永久封闭，有证原正常完整责任或异常明确未解集合；写原S永久SEALED/原实际封闭及必要未决引用。仅本次实际同连接终结事务中，T FINAL_SEAL可使用原S已锁定的Closing→SEALED真实终结上下文和原终结键核自己的封闭结果；不得把本事务内尚未提交的S分量当跨事务许可，已可靠SEALED后的任何写入口均拒（可靠原结果只读）。旧runtime不可重启/再评估/切版/复活候选；只保实际历史。原回执/封闭与最终P/T/BT外层一致。原S普通历史精简及BACKTEST打印0、所有原ST验收保持。

| 增补验收（保原ST行） | 输入 | 预期 |
| --- | --- | --- |
| ST-BT-T01 | 原BT领取同事务或部分失败/未知 | 真实固定配置/计划、无snapshot/开关，原完整集合才生效。 |
| ST-BT-T02 | 旧epoch/错误位置/关闭gate及T晚到建单 | 实际同scope锁内拒旧，不凭readBasis/caller字段授权。 |
| ST-BT-T03 | 不同历史输入窗口/前态/版本、缺页/未来值 | 按原完整需求及真实固定值，拒替代/预热/墙钟。 |
| ST-BT-T04 | 原成功轮、已证未成及恢复/取消/终止竞争 | 原键复用或合法同键续，永久封闭后不推进，未知不移游标。 |

<a id="portfolio-seam"></a>
### P正式合入候选：独立虚拟初始经济、观察与最终截面

目标[Portfolio LIFECYCLE](../../modules/portfolio/LIFECYCLE.md#pf-39)，固定Blob d068da9a8128fba4d52a939a5499bafbadd54a0a，追加本Backtest附属节；[RISK](../../modules/portfolio/RISK.md#pf-17)，Blob c713f8b4f940e3bac0a2facdec2b3b39786618a8，在PF-17观察与PF-19统计后增适用本接口；[CAPITAL](../../modules/portfolio/CAPITAL.md#pf-38)，Blob cc1d8b723e2b231ac67eda77a243b28c8e4df0ff，在PF-38适用模拟段补下列执行资格；[ECONOMICS](../../modules/portfolio/ECONOMICS.md#pf-02)，Blob e05091e43c259b69d66e9316674fc211600c125b，在PF-02/03真实模拟原效果段补终态保护；[POSITION](../../modules/portfolio/POSITION.md#pf-12)，Blob 6ec83f7964161c1a716ec3ac661dee76ef045bc8，在PF-12/14身份及同事务分配段补稳定祖先；[DECISION-INPUT](../../modules/portfolio/DECISION-INPUT.md#pf-33)，Blob 440f9363bb6334b24720eb71ef1ab9eee8ee8ef4，在PF-33/37原固定经济输入及实际核查段增固定模型/真实执行前态限定；[Portfolio README](../../modules/portfolio/README.md#functions)，Blob 8b42d358819c401c391e0d88aeddc8f72a928678，目录新增本组5方法，原REAL15方法、原各组/功能/验收保持。原PF-33～37不新增第六经济输入，不复制账本。

**可合入正文：PortfolioBacktestLifecycleApi（五方法，无HTTP）**

```java
BacktestCapitalReceipt initializeBacktestCapital(BacktestCapitalInit input);
BacktestCapitalGrantReceipt bindBacktestEpoch(BacktestCapitalGrant input);
NavObservationReceipt observeBacktestNav(BacktestNavInput input);
BacktestEndBasis readBacktestEndBasis(BacktestEndDemand input);
BacktestEconomicSealReceipt sealBacktestCapital(BacktestEconomicSeal input);
```

| P自有公开值 | 必须字段/约束 |
| --- | --- |
| BacktestCapitalInit/Receipt | scope/symbol/base/USDT、准确原initKey/slotGrant/epoch及实际本事务BT领取/S早序保护引用（中立真实证据，非S私有类型）、原固定配置/模型引用、X/B/target/drawdown及历史起点、原实际固定条件/确认；输出原INITIAL_BASELINE、实际资产分类/首锚/风险/空责任证据及原分量回执/修订。 |
| BacktestCapitalGrant/Receipt | 原同事务BT/S真实旧路径停止及原实际grant/epoch、准确原run/固定依据、expected原P头、真实新epoch；仅恢复原执行保护，不重新初始化、调资或清未知/风险。 |
| BacktestNavInput/Receipt | 原scope/symbol、真实原epoch/gate及合法历史时点/固定依据、稳定NavObservationKey、用途PLAN / REQUIRED_ACTION / FINAL（原经济观察沿T-ECON）、实际有证PriceEvidence或缺证及原P当前性；输出原PF-17/19真实E/U/v/H_nav/DD/maxDD及风险/可用性、实际修订/原回执，非交易授权。 |
| BacktestEndDemand/EndBasis | 准确原run/原固定截止或取消/异常时点、原epoch/实际P头及必要原T事实中立引用；有界只读实际截面：原资产含预占不重复、真实双成本/尾量/预占/容量、实际已应用/未知及完整成员/覆盖、NAV与风险、实际统计和原价格/观察、必要证据及当前性。正常/异常实际已知未知独立。 |
| BacktestEconomicSeal/Receipt | 原终结键/真实同事务前序S/T实际封闭与BT准确授权的中立证据、expected P原头/完整实际集合及原EndBasis/截止实际估值/确认（异常四条件）、结果性质及实际未知；返回P唯一固定经济结果/原值引用、实际未解范围及永久写封闭证据/回执；不放槽、不删历史。 |

1. P唯一资产/经济权威，不能读BT/S/T私表；B在真实同库原领取事务按早序S、T（必要）后调用initialize，P锁准确拟建虚拟scope资本及实际末端资源，原空键唯一保护，核准确真实授权/固定条件、原initKey无已成/未解。P原INITIAL_BASELINE建立一次独立虚拟资产USDT=X/base=0、cashPrincipal=X、retainedProfit=0、原B/target/risk、真实确证空原经济/责任及首锚U=E0=X、v=H_nav=1、DD=0；没有A来源、真实账户、公共资金/BNB、Fill/授权流或真实充值。不要求X≥B×target。原P资本/asset ownership/nav/risk/根及实际回执同事务，S/BT外层失败则不生效；原重复/未知先核完整原键，不补注资。保固定模型/条件的原中立引用及实际P所需不可变值，不建第二任务/固定配置权威。
2. P资本原头附实际BT执行代次及永久封闭知识（原资本/影响头上窄字段，不建第二槽/状态表）。bindBacktestEpoch只在真实原BT槽不变、S旧路径已证关闭的恢复同事务，核原P准确资本/实际已应用分量和必要原前序，更新实际epoch而不改原资产/根/历史/风险。PF-38模拟新预占、P独立NAV及其他新依赖写必须核本scope实际原资本未封、合法实际执行代次及原前序真实已持资源/有证固定输入；T按S门实际资格及本次T事务在前，P不从调用字段自造权限。PF-02/03接收/应用仅原可靠模拟事实/原责任及准确原修订，正常关闭收口可续原已成事实/ACK；不能仅因旧epoch否定真实已成原根，亦不能借旧回执创造新交易。P全部可能晚到写、异步回调及自主待交扫描在本scope实际资本/影响头下最终复核：永久封闭后不得新应用、登记、释放/更新旧账；已可靠结果只读，异常未解按原保存不自动补账。需要复用P原全序/原子集合，原REAL路径不改变。
3. observeBacktestNav只供B真实合法计划/必要动作/最终截止编排；B必须先在实际S门内锁核该次历史边界及原执行资格，P再核自己真实epoch/资本头、完整经济影响、实际合法固定估值（沿MK-18 SIMULATION_REFERENCE/原固定历史证明，不用当前价或未来秒），复用PF-17唯一算法及PF-19锁存。稳定观察键绑定scope+原真实历史边界+实际原用途/必要源身份，重复实际同输入复用，原T-ECON实际已成同语义观察可用原回执，真实不同经济边界独立；禁止每秒空NAV任务、GET重算或第二收益公式。无依价资产/负担且实际集合已证可独立算；缺价保实际可用性，不假0。买方向风险保护仍沿原PF-37/38；BT无本人运行中风险恢复。原观察与实际风险/可信状态/回执同可靠事务。
4. readBacktestEndBasis只读同一可证经济截面及实际完整成员/必要历史原值，不写、不求新价或重算账；可有界准备原固定结果及成员/真实修订，缺页不报完整。正常截止真实必要经济核清、原执行封闭且合法实际估值/未知分别固定；PF-19统计/双成本/NAV为唯一主定义，具体固定结果见BT-22候选，P只生成自身实际值与证据，不读取T私表或写BT历史槽。最终sealBacktestCapital在真实BT外层终结同事务，S/T前序已实际保护、P取得实际资本/影响及必要资源后新RC核原完整成员/原修订、真实前序/截止/原未解及原授权；保存原P固定经济截面（原实际可靠值/不可变引用及其真实时间/覆盖）、本scope永久写封闭及原P分量回执。普通结束不得清零/释放期末原GTC预占、造新经济根或把未知当0；异常经原四条件保真实未知，不要求假核清。若原证据或实际集合变化退出重新准备；所有必要原效果与S/T/BT结果/槽释放同外层，提交未知核原键。不得独立提交或先放BT资格。原固定结果不随今日市场、规则、后到显示或旧账重算。P04-A01未确认，原历史留存保持。

5. PF-12建立BT LogicalBuy时在原真实创建事务固定其稳定业务祖先={原计划scheduledAt,BUY_SLOT,原创建/接纳稳定子身份（正常一轮至多一笔买）}，同时保原logicalBuyId/requestId实际唯一关系；PF-14新share在原T-ECON实际分配事务固定{原LogicalBuyAncestor,原合法SimFill的稳定业务来源（原订单祖先+准确targetInterval）,原实际分配子身份/ordinal}，归并既有share不改其祖先，后续经济更正按原分配/修订，不另立根。原随机scope/order/share ID仍作原唯一关联，但不作为跨等价运行经济业务先后。稳定源关系缺证时不能声称完整稳定序；保真实实际原效果及待核，不拒存已成事实。PF-33/37现有ScopeIdentity、ReadBoundary、DecisionDemand/DecisionDependency的BT实际固定依据增加{原子运行固定条件身份/实际不可变ModelBasis（Market/中立实际规则、两个费率及费用单位/版本）、合法历史位置及本scope执行代次/必要原前序证据}。P核原资本固定身份和实际值、真实模型/规则/费用版本及原经济/影响头，不读当前真实费率、真实账户或BT私表；规则/收费情景/PriceEvidence继续原PF-26～31/37，固定条件不因市场规则变化而换值。适用当前性不代替S窄资格或T原事实，仍由各实际调用者合取，不增公开经济输入方法。

| 增补验收（保原PF行） | 输入 | 预期 |
| --- | --- | --- |
| PF-BT-T01 | 原领取/取消竞争、重复及初始化未知 | 唯一原根、独立本金/首锚，未初始化不造资金，原事务保护。 |
| PF-BT-T02 | 恢复换epoch、旧NAV/预占/原已成Fill待交 | 拒旧新动作，保原已成事实/正确delta，不重新初始化。 |
| PF-BT-T03 | 计划/必要观察、实际风险锁存、重复观察、无价 | PF-17/19唯一算法/原回执；无新风险恢复/真实账户。 |
| PF-BT-T04 | 正常截止缺估值、异常经济未知、迟到P写及最终提交未知 | 实际固定结果/永久封闭及真实未解，原GTC/占用不清，原槽未知不放。 |
| PF-BT-T05 | 独立等价run随机ID、新share/归并/原根重送、固定费用规则变化反例 | 原祖先在可靠实际创建/分配同事务固定，归并不改祖先，原固定模型及原根不替换，不以ID/当前费率影响结果。 |

<a id="trading-seam"></a>
### T正式合入候选：原七方法的实际BT资格与终结接缝

目标[Trading SIMULATION](../../modules/trading/SIMULATION.md#simulation-api)，固定Blob 45b30cede7d5d9cac4fc77c840c2068b80c3f49d，在TR-14接纳最终锁核、TR-15目标观察、TR-17公开编排/历史稳定序/检查点/终结对应段增下列完整限定；[EXECUTION](../../modules/trading/EXECUTION.md#tr-13)，Blob 49762bd22af78059a6ebfe4779f9f78874700f42，在TR-12/13适用模拟原责任/接管末增同一gate核查；[FACTS](../../modules/trading/FACTS.md#tr-03)，Blob a48bca858d6737dcdbf7b3e511cb07094d826067，在TR-03/04模拟待交/ACK段增同一gate保护。原TradingSimulationApi七方法及公开组/原功能验收保持，不增独立HTTP、BT取消/真实出口或第二撮合。

**可合入正文：BACKTEST实际编排依据（TR-14～17附属）**

1. SimCandidateAcceptance/SimTargetInput/SimOriginalCheck/SimEndExecutionInput增加实际BT窄资格依据{taskId,slotGrantRevision,executionEpoch,gateRevision,原固定条件/position/phase及原动作身份}（BT条件必填，Shadow原合同不变）。真实固定ModelBasis/HistoryInput实际值及证据仍原要求；不能由调用者指定成交集合/量价、虚假已核清或slot owner。原操作排他后，在T资源前实际调用StrategyBacktestLifecycleApi.lockBacktestExecution核S真实同事务窄grant及当前性：acceptCandidate只当前POST原轮已成原Candidate，observeTarget仅已准入OBSERVE准确目标或BEGIN_CLOSE时原明确允许的同边界合法旧观察；原止损接管及独立原责任关闭依实际POST/原合法原责任，reconcileOriginal仅已存在/可能原效果及合法未完范围。原已可靠原回执只读/可复用，不能授新资格。实际最终T-MERGE、T-ACCEPT、观察、取消/接管、原待交/ACK及所有迟到写/推进/发布均同一S门内最终核原epoch/phase及T实际范围、P原保护；独立T-ECON应用由P自身实际资本/封闭门保护。停止/终结不拒已经可靠发生的原事实，原合法未完交付继续至永久封闭；SEALED不新观察、补账或发送ACK写。无T→BT依赖、第二slot或新的可重放permit。
2. 稳定业务序在原请求/SimOrder/原观察实际证据中保可复现原祖先键，原稳定业务序比较按任务固定规则版本：历史buildAt、原RoundKey scheduledAt、BUY_SLOT固定或EXIT原logicalBuy创建RoundKey/BUY_SLOT与share稳定原分配祖先/子序、原接管来源/类型及必要稳定子身份；数值按无损整数、字符串规范固定字节序，不依赖locale或随机ID。T真实旧单全集及前序由自身可靠事实确定，B不能挑单；S/P生成原稳定身份证据随原业务记录（不新增排序表），同键冲突/未知待核。原SimOrder/Fill唯一业务根及原请求/固定配置引用不变。后序消费原Candidate集合的顺序同该稳定祖先规则；原H01/H02/止损优先及原共同资源保护保持。
3. readExecutionProgress保既有只读语义，增加实际最终核查模式CHECK_LOCKED（仅B同库短事务，在原S真实gate锁之后、P前），核原准确目标/范围/固定epoch、实际旧单成员/原观测/请求/取消/交付/ACK实际完整性及真实修订；在自身真实范围/成员保护内返回原可核证据，不能靠页数、最后游标、最大修订或调用者列表证明全体。门外原有界read准备，最终按真实完整成员/头复核，不做长扫描。此模式不推进、恢复、生成新观察或放槽。B推进checkpoint时只消费真实已成或合法已证封闭的必要阶段。
4. closeExecutionForEnd保持原BT截止保责任快照与Shadow收尾差异。BT输入增phase=DRAIN_ORIGINAL / FINAL_SEAL，精确原终结键/可靠取消或到期/已证失败依据、原截止/实际gate及相关范围，异常仅接受明确四条件的实际原封闭证据，不执行补账/撤清。DRAIN_ORIGINAL只处理原已成/合法同边界责任及必要交付、关闭新执行；保原期末GTC/占用及真实IOC截止知识，不强平、不造取消或提前清P责任。FINAL_SEAL仅原BT最终同库短事务：真实S gate已可靠Closing并在本事务锁核永久封闭（复用本次S早序真实锁与同一终结键、实际SEALED待提交分量，不允许已可靠结束后再写），T真实原未完集合及必要经济/运输闭包可证（异常则保完整未解影响及原四条件），保存本owner准确原执行侧终结/封闭证据、原实际截止订单/未清范围及原回执，复用原trading_sim_coverage及原事实/回执，不另建终态权威。实际可靠成功取决于外层BT/P/S/T终结集合；不得独立COMMIT、释放BT槽/引用、清经济或改原订单事实。已终结只读，旧路径永久不复活。实际闭包不完整时退出保UNKNOWN，不用后续新位置、时间/epoch或回执掩盖。
5. 原HISTORY SimOrder的MODEL/费用/观察/交付及PF原根完全保持，真实sourceEventAt/receivedAt缺省不伪造，businessAt=原合法历史观察生效边界，不以ACK/CPU/墙钟变更。原T、P、S正式验收不删、不改原历史语义。新增适用验收仅补实际BT接缝。

| 增补验收（保原TR行） | 输入 | 预期 |
| --- | --- | --- |
| TR-BT-T01 | 伪造slot字段、错epoch/position/phase及旧回调 | 实际S锁核及T/P实际成员保护，拒新非法效果。 |
| TR-BT-T02 | 不同run随机ID/分块、同目标真实多单 | 稳定原祖先顺序及全集，原量价/根/模型不变。 |
| TR-BT-T03 | 落后checkpoint/原ACK晚、最终CHECK_LOCKED | 原真实证据/覆盖，读不推进、不假完整；必要原后序继续。 |
| TR-BT-T04 | 正常截止GTC/跨截止IOC、异常未解、终结未知 | 原真实责任保留、永久封闭及真实原回执，不假撤/补账/放槽。 |

<a id="execution-data"></a>
## 候选数据、真实原子集合及保留责任

唯一DATABASE正式详细迁移留P04-4：[backtest-data](../../03-DATABASE.md#backtest-data)、[strategy_runtime](../../03-DATABASE.md#table-strategy-runtime)、[portfolio_capital](../../03-DATABASE.md#table-portfolio-capital)、[sim coverage](../../03-DATABASE.md#table-trading-sim-coverage)、[transactions](../../03-DATABASE.md#transactions)原Blob 95d98dcec40017c6a4b869b0052df7944303ce0a。候选backtest_history_slot单例键+真实owner/epoch/grant/原领取释放依据；backtest_run原checkpoint/phase/initRef、原cancel/ending/ref及不可复用终态；S runtime附窄backtestGrant及固定引用，P资本原头附BT实际执行epoch/permanentSeal（不独立业务权威），原T请求/观察及coverage实际稳定序/封闭依据，P/S必要原稳定祖先身份随原业务记录。原实际索引/唯一性、同库参与及所有原头保护在正式DATABASE统一逐表，物理DDL/位宽/真实锁能力待验，不规定每个逻辑对象一表。

| 可靠边界 | 实际同库原子集合 |
| --- | --- |
| 领取/初始化 | BT唯一槽/原run/自有引用核、S真实初始runtime/固定计划、P INITIAL_BASELINE/首锚、原回执；不前置建本金。 |
| 位置准入/进度/取消 | 原BT checkpoint/实际原task/run与S窄投影同事务；真实T/P/S阶段分别可靠，先实际效果后进度；整批取消同时封持槽项新准入。 |
| 恢复 | 原同操作排他、新RC、真实旧路径封闭，原BT slot/epoch与S gate/P资本实际epoch同事务；不重新初始化或换业务根。 |
| 正常/异常终结 | 原S封闭/T原执行证明/P经济截面和永久写封闭/BT真实终态与准确自有槽/引用释放及回执同事务；已成事实、实际未知与截止分开。 |

本批适用原V-04/06～12/13/14/17/18/19、X-01/06～14/17/19/22/23/29～31、F03-N01～06、F05-N07/08、P02-PRE-N06及原LAB-08/09技术待验全部保留。实际来源规则及费用单位、Java/PG跨owner真实共享事务、锁序/未知/旧路径、完整固定输入和稳定业务序、历史钟/风险及经济纵向闭包、文件/资源/备份/灾后、所有模拟真实私有及发撤出口零调用仍须工程证据。本稿不是独立审核或工程结果，不重跑实验。P04-A01未确认，保原整体历史留存；Shadow后批另授权。
