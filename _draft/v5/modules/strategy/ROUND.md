# Strategy｜正式判断与候选交付

[功能目录](README.md#functions) · [按原计划进入正式轮](#schedule) · [固定整轮输入并逐项判断](#freeze) · [提交整轮与核清未知结果](#commit) · [交付及复核有效候选](#candidates)

一个正式轮回答在原计划点、当时可知的事实和原控制下，哪些持仓可以退出，是否还可买一笔。入口仅供[运行方](../../02-SYSTEM.md#runtime)调用。操作页面、价格变化、成交回调和准备完成通知都不能增加计划点。

<a id="schedule"></a>

## ST-21　按原计划进入正式轮

`StrategyEvaluationApi.evaluate(RoundRequest) → RoundOutcome`。输入 `scope,symbol,scheduleRevision,scheduledAtUs,executionEpoch,controlGeneration,applicationRevision,predecessor,cutoff,demands`。调用方给实际资格和前序引用，服务端以[运行头](../../database/STRATEGY.md#runtime)核对。原键 `RoundKey=(scope,scheduleRevision,scheduledAtUs)`。尝试次数、实际开始时间、工作线程和输入版本都不能另立一轮。

计划点为 `A + n × I`，n 从 0 起。I 默认 15 秒，固定为正的整微秒时长，换算和推进都检查范围。跨日、切换、暂停、恢复和重启不移动 A。实时用途须在本点至下点的左闭右开窗口内实际成立，晚开始不延长窗口。

| 运行 | A 及先后 | 遇到迟到、故障或未明 |
| --- | --- | --- |
| REAL | 服务端首次启动实际生效时刻。先核旧发撤、订单、成交、费用及其经济影响，再按实际可知截止固定 | 同周期排他。忙碌跨点不排队追做。原请求按原责任继续 |
| SHADOW | 本周期首次启动时刻。先核已成事实和经济前序。登记待截取范围，以首次实际截取 F 和发布头为准 | 仅用 F 已知输入判断并直接成交，等待补齐不改变 F，不补历史动作 |
| BACKTEST | 固定测试起点，判断点严格早于测试终点。只看截至此点的固定历史 | 机器慢不跳点。无正式点不加轮。分段保可靠进度，中断不跨进程续跑 |

核原运行可推进、买卖控制、旧执行已隔离和上一轮结果。旧先行事实缺失先交还原负责方，影响不明不得沿用上一次正常结论。实时用途按原键和实际头修订排他登记，回测在本段内按序核验，已有原结果走 [ST-23](#commit)。不得用先占一个位置越过前序。临时等准备不构成已判断。

`RoundOutcome={key,stage,evaluatedAtUs?,knownThrough?,progressRevision?,roundId?,candidateRefs?,buyClass?,reasons[]}`。`WAITING` 为仍可在原边界内准备，`INELIGIBLE` 为本次无资格，`COMMITTED` 为已证完成，`UNKNOWN` 要求查原结果。只有有候选的正式轮带整轮 ID。BACKTEST 段内计算用 `CALCULATED` 表示已有本轮内存结果，正式提交状态仅在段写入后成立。仅该用途向运行方返回 `buyClass=TRUE / FALSE / UNKNOWN / NOT_EVALUATED`，未知信号与未决提交分开。按原键复核以运行前序及已提交计数头为准，不依赖旧轮仍有详情。返回时间不能改变实际生效时间。

<a id="verify-schedule"></a>

**验收**

- 10:00:10 首启，10:00:12 才开始，10:00:25 即到期。25 秒前序未清，26 秒才核清，下一点最早 40 秒。恢复时不能改成 41 秒。
- 同一键两次唤醒至多一份生效结果。行情到达不加轮。回测终点整点不判断。

<a id="freeze"></a>

## ST-22　固定整轮输入并逐项判断

**一次固定的是整轮用过的事实和顺序。** 运行方交给 Strategy 的是已有的前序证明和用途范围。Strategy 仅向 Portfolio、Market 读取，不能回查 Trading 或 Account。不可变输入由各自持有者保真，页数不影响成员。

1. 按同一运行及应用修订固定当前应用和[旧仓各自的卖出依据](EXIT.md#binding)、控制、计划、需执行的计算身份和前态修订。按[需求声明](INDICATORS.md#requirements)合并相同合法需求，标出各依赖影响的方向和持仓。不同用途、历史范围或形成方式不可混用。
2. 经 [readRoundBasis](../portfolio/DECISION-INPUT.md#round) 取轮初可转本金、容量及占用、买入所需权益依据、有效在途、首成交、旧仓成员和每笔经济依据。核首尾、数量、唯一身份、集合版本和先后，不能把缺页当清仓。按原买入的稳定业务顺序处理，同序按买入键破平。数量待核或缺初绑列原因，不补造空仓，也不据此跳过其他独立持仓。买入执行前另核已生效前序，不因本轮卖出改写轮初可用量。
3. 按 [freeze](../market/INPUT.md#freeze) 固定当时可知输入与质量，另取所需[价格证据](../market/PRICE.md#api)。实时模拟由 Strategy 的 `recordShadowFence` 在原轮及前序保护下调用同一 `freeze`，核首次截取、可见发布代次及序号、经济前序和实际截止。分页只读同一 `fixedId`。首取前确实未取值才能继续准备。已取后缺页只补读同一截面，不能重选较晚价格。不能证明首次边界则停止该尝试。预读不构成截取。正式读取不补取外部行情。原引用失效报 `CONTENT_GONE`，不得以新页填旧轮。
4. 在短事务外计算。先逐笔[退出与实盘接管](EXIT.md#takeover)，同笔至多一项，适用止损优先。再评估[唯一买入位置](BUY.md#signal)。可同时给多笔退出和一笔买入，必须按轮初事实证明各自不靠对方释放。新买入不参与本轮退出。
5. 为每项给 `objectRef,decision,basisRefs,dependencies,reasons`，分别表达符合、不符、受限、依据不足。已证独立的缺项只限制对应动作，不得借此绕过优先级。缺完整成员、前序或影响无法划清时不成立整轮。没有合格行动也要保留合法计算及关键状态变化。

固定输入的临时引用仅在结果保真或确认不再需要后按原持有者 `releaseFixed`。仍需解释的内容保存原取值、口径和来源修订或有寿命保证的准确引用。普通缓存可淘汰，不能成为唯一历史依据。

<a id="verify-freeze"></a>

**验收**

- 旧 A、B 两笔可退，轮初已满。即使 A 卖出就能腾位也只出退出建议。轮初另有位置和可用本金时才可再出一笔买入。
- 第二页换成员、前一成交影响未清或模拟重取 F 均不得提交半套结果。某独立持仓专属费用待核不伪造零费。补来的秒线不能写进旧判断。

<a id="commit"></a>

## ST-23　提交整轮与核清未知结果

**模拟提交范围。** [回测](../backtest/EXECUTION.md#position)按独占授予在内存逐轮判断，按[四类计数](../backtest/RESULT.md#buys)累计。以下原轮完整性在段内核，段末提交必要关键轮、事件、前态、经济及统计，普通轮不逐轮写库。提交未知核整段。[实时模拟](../shadow/EXECUTION.md#inputs)按首次 F 和原前序固定，不能重选 F。运行方按本轮原候选组织直接成交。Strategy 不反向调用运行方。

提交按[同库原子边界](../../03-DATABASE.md#atomic)和[锁序](../../03-DATABASE.md#locks)。取得所属资格、控制和实际资源保护后，复读原进度与本次排他、计划及时限、执行代次、应用和算态、整套成员与相关影响头。用 `verifyCurrent` 和行情依赖修订核提交所需依据。事务内只比对已准备的有限内容，不执行下载、完整指标重算、网络或等待页面。

| 同一提交单元 | 要求 |
| --- | --- |
| 连续状态 | 核 EMA 前序与必要种子，SMA 只更新内存窗口。按旧修订写实际变化的持仓、计划、触发或冻结。实时提高可信峰值当轮可靠保存。回测按序推进，同段同阶段可合写末值，跨阶段先留旧末峰和原因，未变持仓不写 |
| 决策证据 | 关键变化随实际效果写事件。只要有建议，便同存[原轮](../../database/STRATEGY.md#round)、完整成员和全部建议。原买入位完整保留，普通未命中持仓按[分层详情](HISTORY.md#history)保结论，不能仅保存候选成员 |
| 运行进度 | 原键、实际判断与截止、前序、控制、结果范围、效果修订和完成证明。适用时同次核销准确的 `pending_round`，无建议也须保必要进度和恢复依据，不插空轮，不以最大时间替代 |

任一条件失败整组撤销。必须能证明实际生效在控制及有效窗口内，采用[共同运行边界](../../02-SYSTEM.md#runtime)，进入事务时看一次时钟不够。失去有效性不得把旧尝试当正式状态推进。提交先后不明时封住受影响的推进和交付，确认前不发布。可靠提交后才通知，打印失败不回滚已成事实。

`readOutcome(scope,symbol,key,executionEpoch)` 按原身份返回同形结果。先等旧事务真正结束且旧尝试不能再写，在原排他下以新的读已提交语句查运行进度、实际变更及整组结果，遵循[未知结果](../../03-DATABASE.md#unknown)。短时取不齐保护则退出待核。不得持有实盘共同短门长等。

- 已成只接续未完成的交付。回执较晚不推翻已证及时生效。没有候选行、没有打印或当前头走得更远均不足以单独判失败。
- 确证未生效且封闭旧尝试，实时用途从下一合法点继续。回测仅同次原执行仍合法、同一历史点未完成、前态及输入可证明时可按原键重算。
- 进度和分量不吻合、实际期限无法证明、原路径仍有可能写入，保持 UNKNOWN，按原受影响范围阻止新推进，不新建第二套身份。

<a id="verify-commit"></a>

**验收**

峰值上升但没有候选，提交丢回执。按原进度证实后保峰一次，无整轮副本。故障落在写第二份建议之前应整组撤销。控制先关、期限已过均不得留下有效新峰。原事务尚在结束时一次空读不能启动第二轮。

<a id="candidates"></a>

## ST-24　交付及复核有效候选

| 内部只读方法 | 返回及责任 |
| --- | --- |
| `readEligibleCandidates(scope,symbol,key,asOf)` | 按原轮、稳定对象序返回当前可用 `CandidateView[]`，附实际核对边界和原因。供运行方或 Trading 提取，通知遗漏可读原键 |
| `readCandidate(scope,symbol,candidateId)` | 返回单项原内容及当前 `eligible,reasons,checkedAtUs`。回测在本段内只读本次计算状态，已存历史过期仍可解释，查得原文不表示仍可用 |
| `recheckStrategyBasis(candidateRef,stage,currentBasis)` | 模拟成交前、实盘接纳及真实交出前分别核原控制历史、执行、应用、绑定、阶段、触发、用途与期限。返回 `valid,dependencyRevisions,reasons`，不写算态 |
| `recheckOpportunities(buyRef,asOf,currentBasis,ownRequestRef?)` | 买入另按[当前机会](BUY.md#price)复核时价和有效集合，仅排除准确自身冲突 |

`CandidateView` 含 `scope,symbol,roundId,candidateId,kind,objectRef,scheduledAtUs,evaluatedAtUs,validity,applicationRef,controlGeneration,executionEpoch,basis,dependencies`。种类 `BUY / FIXED_PROFIT / TRAILING_PROFIT / STOP / TAKEOVER`。买入给本轮位置、预算及机会依据，退出给原持仓、阶段、保护目标或 S，实盘接管加原自动止盈身份及替换检查。详细历史走 [ST-34](HISTORY.md#detail)。自动来源以原域、运行、候选和准确目标核意图，不因重复通知另发编号。实盘由 Trading 在同一来源保护下判定已接纳、已拒绝或仍未明。查到原候选不能使其续期，TAKEOVER 只进入原单撤单流程。

`symbol`、原计划与公共依据从同域父轮取得。`validity` 对实时给原 `[scheduledAtUs, scheduledAtUs + I)`，对回测核原授予、子运行、段界、历史位置及阶段，段内取原执行上下文。每项保对象顺序和单项依赖。父轮、先后或原期限无法证明则不可执行。通知重放只核同一来源，过期、拒绝、未明、成交均不更新原建议。

只用当前有效原建议。实时截止不含下一点，回测限本子项本历史位置。核原方向关断史、授权连续性、实际资源及当前条件，信号不重算。模拟只按[同轮参考](../trading/SIMULATION.md#direct)执行原动作一次。实盘同源至多[接纳一次](../trading/EXECUTION.md#accept)，自动新单在 H 仍须处于原窗口，核自身合法预占和冻结。[接管撤单](../trading/CANCEL.md#takeover)依自身授权，策略有效标记不代表支付、撤单或发送许可。同一持仓同轮只允许止盈、止损或接管其中一项。没有正式候选不产生拒绝行。已有建议时按原动作的可靠依据说明去向，成交行缺失不能推断被拒绝。实时模拟正式提交后逐项复核原建议，失败不改已成动作。回测在原段按原历史阶段核准，成段可靠后才可见。原控制版本和实际效果由所属运行方组织取证，不修改候选或另写策略拒绝行。

<a id="verify-candidates"></a>

**验收**

同一建议两次通知只对应同一来源。接纳前关再开、跨点未接纳、旧执行迟到均失效。已成单仍可查看原建议但不得再发。页面打开旧历史不取得候选消费权，Trading 不回写策略候选为成交。
