# Strategy｜正式历史与候选追溯

[功能目录](README.md#functions) · [查看正式轮与关键事件](#history) · [追溯候选及清理判断依据](#detail)

[运行协议 R](README.md#http) · [当前状态](CONTROL.md#state) · [临时打印](CONTROL.md#print) · [交易结果](../trading/QUERY.md#requests)

<a id="history"></a>

## ST-33　查看正式轮与关键事件

从运行打开「判断历史」，默认读最近 100 条关键记录。先看当时计划、方向、适用策略和结果，再按原轮或持仓展开。页面明确当前保留范围、缺项和读取时间。普通无变化轮没有可还原的完整正文，不能用现价、当前开关或今天的配置补成历史。

**实时模拟查询。** [当前状态](CONTROL.md#state)区分本进程正常完成、正在计算、最后可靠判断和实际未决。历史只读留存事实，不用可靠点之间的间隔计算漏轮数。`COMPLETED_IN_MEMORY` 无整轮 ID。只有原范围已证无未决且无可查明细，`NOT_RETAINED` 才表示未留存，不能据此断言做过、没做、失败或可补做。必需证据缺失或提交未明列待核，先查真实状态和影响。

| 读取 | 参数 | 数据 |
| --- | --- | --- |
| GET `R/history` | `fromUs?,toUs?,category?,logicalBuyId?,cursor?,limit?` | `Page<HistoryItem>`。按业务时间、记录类和记录 ID 稳定倒序，时间左闭右开。类别为 ROUND、BINDING、CONTROL、TRACKING、PLAN、TRIGGER。未给取全部 |
| GET `R/history/rounds/{roundId}` | 原轮 ID，长成员可续读 `cursor?,limit?` | `RoundDetail`，固定头、唯一买入位置、`Page<PositionDecision>`、总成员覆盖及各自建议引用 |
| GET `R/history/events/{eventId}` | 原事件 ID | `EventDetail`，该关键变化的原对象、真实原因与前后依据 |

`HistoryItem={kind,id,category,businessAtUs,scope,symbol,objectRef,summary,readAtUs,coverage,reasons[]}`。`kind=ROUND / EVENT` 决定详情路径。按持仓先筛原轮真实成员和事件作用范围，再按稳定顺序分页。没有该笔候选也可命中，整轮只返回一次，详情仍可查全部。事件按本笔或准确包含本笔的作用范围命中。禁止先限前 100 条再过滤。跨页核同一稳定范围及修订，内容已合法清理要标明，不能改查同号别域。

- `RoundDetail` 给 `roundId,key,evaluatedAtUs,knownThrough,inputRefs,applicationRef,executionEpoch,control,initialResources,previousProgress,signal,opportunities,buyDecision,positions,coverage,readAtUs,reasons`。显示信号成员、未知、权重、首成与价差证据，方向、预算、容量、[本次本金校验](../portfolio/RISK.md#principal-loss)和不成立原因分别展示。核对原 X、T、可证 E、价格与经济前序引用或缺证范围，只保留实际使用过的输入，不用当前权益替换原证据。
- `PositionDecision` 保留 `logicalBuyId,bindingRef?,decision,reasons` 及原成员、整笔修订。待核和未绑可查原因，不伪造绑定。普通未命中且无关键实变、异常或额外恢复及防重责任的持仓，按原轮共用依据和该笔实际保留范围展示。`stageRef,basis,observation,profit,tracking,stop,candidateId` 按原契约给出可证部分，缺少中间值的必填结构说明覆盖及原因，不以假值补齐。候选、关键变化和待核对象须保所用前态、冻结、价格、建价及观察各自费率、预计净额和适用的模拟进位依据、精确量和成本、阶段、门槛、计划、触发及必要后继。应有证据缺失不能解释为普通未留。
- `EventDetail` 给 `eventId,category,objectRef,businessAtUs,origin,prior,current,revision,relatedRefs,reasons,readAtUs`。由控制、绑定、激活、冻结及解除、阶段中止、计划、触发及失效等关键变化产生。无整轮详情时仍可有准确的原轮键或原操作。建立追踪、阶段结束或整笔锁的影响可逐笔核，旧峰从事件前值取。普通峰值维护保必要来源及前序，不逐报价建事件。

列表只读本地已保留内容。详情缺页不报完整。一次提交有多个候选也只列一个整轮。无权限、原对象不在此域、游标已失效、所需内容不可取按原协议分别处理。缺证据不等于没有执行过。 `coverage` 与 `reasons` 区分按规则未留完整中间值、实际未命中、当前失效、已清理、应有依据缺失。展示不从现价补算旧利润。

<a id="verify-history"></a>

**验收**

同一轮两笔退出、一笔买入未达标，列表一行整轮，展开可解释三项。一次无候选激活仍查得事件，普通无变化轮不增加整轮正文。只选一笔时不串入同币另一周期。第 101 条能续读，读失败不覆盖上次有效时点。第 101 条仅包含该笔的普通未命中结论，按笔筛选仍命中一次，不能虚构逐项手续费。

只升峰无建议，查可靠状态，不造普通事件或整轮。普通判断后重启无明细，不能报账损坏。已有原建议但成交未明仍显示原建议及动作待核。

<a id="detail"></a>

## ST-34　追溯候选及清理判断依据

GET `R/candidates/{candidateId}` 只读原运行内单项，按同域原轮还原公共输入、原交易对、实时排他截止或历史阶段。父轮不可核则说明限制，不用当前计划重算。返回 [CandidateView](ROUND.md#candidates) 的原文、`originalDecision,roundRef,relatedEvents,availability,checkedAtUs,coverage,reasons`。`availability` 为当前判断依据仍适用、已失效或不可核，说明实际时点。历史端不能触发新计算、续期或消费。后续由模拟按原轮及候选查[成交](../trading/QUERY.md#fills)，列参考、实际量价、费用及签收。未成交由子运行或周期详情按[原效果](../trading/SIMULATION.md#close)分别列已证限制、正式拒绝或仍待核，定位原控制、动作或必要原回执。不能从交易列表为空把未知标成拒绝。实盘页面以同一范围和 `candidateId` 查 [Trading 原请求](../trading/QUERY.md#requests)，有权才展开，Strategy 不反向取订单。

### 沿事实解释

| 问题 | 可用证据和限制 |
| --- | --- |
| 为什么没有判断 | 看计划、运行控制、实际前序、等待和进度。缺少保留依据时只陈述能证明的部分 |
| 实盘判断后为什么没发 | 看原候选、实际限制、接纳回执及是否已取得交出证据。没有订单行不能证明没发 |
| 为什么当时能卖、现在不能 | 比较当时阶段、q、尾量、利润、原费率、保护价、实扣与估算偏差和当前占用、锁、缺口。不可用当前估值改写原轮 |
| 迟到事实、原缺项或冲突 | 原轮可知依据、实际补齐及当前限制分别展示。真实分配由 [Portfolio](../portfolio/ECONOMICS.md#allocation) 提供。冲突不改已证值，不重演旧判断，不能用当时预计利润入账 |

### 保存与清理

- 有任一正式建议即保存[原轮完整覆盖、买入位、各笔分层结论及全部建议](../../database/STRATEGY.md#round)，即使后续过期、拒绝或未成交。实时模拟普通无实变不写进度或空历史。无建议但有保存责任仍保必要进度、连续状态、关键变化和原结果核查依据。打印开关、断线和刷新不影响留存。
- 按所属周期或任务的真实清理范围，先核未清原单、成交、费用、经济、管理和历史使用者。需承接的原文先具备独立有效的承接证据，不能依赖将删除的原快照或原轮。原建议与父轮的保留期衔接，先核最后使用者，再按依赖次序清专属内容。
- 清明细不删仍应保留的冻结结果和图。模拟放弃成绩只封执行及打印，仍可按原范围核实有记录。虚拟历史[整删](../../03-DATABASE.md#virtual-erasure)封闭后立即拒绝新读取、复制、控制及打印。核同寿命成交去向与最后依赖后清专属状态、快照、关键轮、建议及事件，不留逐子项失败档案。必要独立执行限制按[运行头](../../database/STRATEGY.md#runtime)处理，不能靠已删行或新周期恢复。无独立删单个事件、改候选、重新绑定旧持仓或补买入口。清理原轮前核未成交去向和仍在使用的依据，同寿命引用随整任务或周期清理，不留下指向已删依据的可执行建议。

<a id="verify-detail"></a>

**验收**

实盘原候选过期未接纳、已接纳待核、已成未成交及成交待费用，必须能分别说明各自可证状态。已删源仍可看原应用。已清历史缺正文时不能把缺失写成没有信号。登录失效、只读查询、临时打印中断均不得改变实际候选和原订单。

<a id="real-history"></a>

### 已结束实盘的独立读取与清理

[最终交接](../trading/HANDOVER.md#confirm)保留原应用快照、控制和计划依据、真实正式轮、关键事件、按笔结论及候选去向的实际可查范围。读取核原周期、使用时版本与截止，已独立接手的现状按独立引用查，不用新状态覆盖当时结果。临时打印不存为正式历史。只有仍能完整读取的快照才可[预填](APPLICATION.md#snapshots)，已完整预填的独立表单保存不再要求原快照存活。

1. `inspectRuntimeHistory(scope,endedAtUs,mode)` 在[清理预览](../trading/CLEANUP.md#inspect)同一截面列出本方原控制、计划、绑定、追踪、快照、候选、轮及子项、原操作、真实前后继、内容修订、存续用途和原清理范围。实际交易、未决交付及资金使用由组织方对照，Strategy 不反查 Trading。
2. 先证永久封闭，原判断、绑定、旧候选、迟到计算和日志均不能重新取得执行资格。仍需的原授权内容、候选身份或原持仓前序要能独立核证。只保摘要或散列不足以承接。DETAILS 预先排除不确定范围，ENTIRE 任一周期专属依赖不能迁属则全停。
3. `eraseRuntimeHistory` 仅在组织方取得全序保护、锁后重核真实引用和本人选择后，按强关系先删无依赖子项，再删允许的原轮等专属项。与其他模块及结果一起提交。原保存策略、其他运行和授权范围外引用不跟删。`checkLastUse` 只核本次实际解除且已获准清理的部分。

**联查**　清明细后已清轮与原未留轮提示不同，冻结成绩可独立读。原周期整删后未清卖单仍能证明原授权，不能回找被删快照。保留的源策略和已预填新表单可用，迟到旧候选不能重新接纳。末项失败所有原历史仍可读。
