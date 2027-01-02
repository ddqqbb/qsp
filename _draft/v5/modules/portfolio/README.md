# Portfolio｜资金、持仓与风险

[功能目录](#functions) · [页面协议](#http) · [实盘查询](#real) · [原操作](#receipt) · [首页资产](#public) · [实际可用量](#eligibility) · [公共 BNB](#bnb) · [数据分卷](../../database/PORTFOLIO.md#ownership) · [开发与验证](#delivery) · [全局索引](../../01-INDEX.md#portfolio)

先看首页同一账户实际有哪些资产，再看分别由谁管理、多少还能使用。进入具体交易对后，按原运行查看本金、持仓和收益。**实际有钱不代表某个周期有权使用。只要归属仍在，就不能因暂时查不到余额而从持仓中抹掉它。**

<a id="functions"></a>

## 功能目录

| 功能 | 可以做什么 | 检查 |
| --- | --- | --- |
| [PF-01 查看公共资产与可授权本金](#public) | 合并实有和归属，显示可授权上限 | [验收](#verify-public) |
| [PF-02 核实可用量与资产缺口](#eligibility) | 按真实责任去重，限制实际受影响动作 | [验收](#verify-eligibility) |
| [PF-03 查看公共 BNB 与费用保障](#bnb) | 分开公共储备、原币支付和实扣等值 | [验收](#verify-bnb) |
| [PF-04 核定授权本金与初始权益](CAPITAL.md#initial) | 固定原运行配置、实际身份和唯一初始基线 | [验收](CAPITAL.md#verify-initial) |
| [PF-05 查看运行资本与买入资格](CAPITAL.md#available) | 区分可周转本金、留存盈利和待分类款 | [验收](CAPITAL.md#verify-available) |
| [PF-06 接纳时预占资源](CAPITAL.md#reserve) | 买入占足预算，由整笔买入占一个名额。卖出保护指定持仓 | [验收](CAPITAL.md#verify-reserve) |
| [PF-07 消费和释放占用](CAPITAL.md#settle) | 核实际消耗、剩余保护及迟到实费 | [验收](CAPITAL.md#verify-settle) |
| [PF-08 核定和释放持仓容量](CAPITAL.md#capacity) | 一笔买入一个名额，逐项结清后释放 | [验收](CAPITAL.md#verify-capacity) |
| [PF-09 查看逻辑买入与成交依据](POSITION.md#buys) | 统一列表按当前、持仓、待核或全部查原笔 | [验收](POSITION.md#verify-buys) |
| [PF-10 查看整笔持仓与可卖量](POSITION.md#position) | 按原笔查详情与独立分页的分配、净余和成本 | [验收](POSITION.md#verify-position) |
| [PF-11 逐笔入账与整笔核量](POSITION.md#allocation) | 逐次接收，分判净量、经济缺项和管理资格 | [验收](POSITION.md#verify-allocation) |
| [PF-12 办理不可交易尾量](POSITION.md#tail) | 核最小合法正量和未清责任，记录一次退出效果 | [验收](POSITION.md#verify-tail) |
| [PF-13 接收经济影响与保护资源](ECONOMICS.md#pending) | 先保未清分量，再按可靠证据开放 | [验收](ECONOMICS.md#verify-pending) |
| [PF-14 应用经济事实与查回执](ECONOMICS.md#apply) | 按原根核未用部分，重读已应用结果 | [验收](ECONOMICS.md#verify-apply) |
| [PF-15 核算资产变动与买入双成本](ECONOMICS.md#cost) | 分币记实扣，区分净到账、现金和经济价值 | [验收](ECONOMICS.md#verify-cost) |
| [PF-16 结转卖出成本与回收本金](ECONOMICS.md#exit) | 运行按真实消耗分摊，分别核现金和净损益 | [验收](ECONOMICS.md#verify-exit) |
| [PF-17 分配实际费项与补齐经济价值](ECONOMICS.md#allocation) | 按原成员、已用及实际消耗补齐首次可靠等值 | [验收](ECONOMICS.md#verify-allocation) |
| [PF-18 统计运行收益与买入表现](ECONOMICS.md#results) | 随资本视图读取当前统计，按原业务日汇总并列明缺项 | [验收](ECONOMICS.md#verify-results) |
| [PF-19 固定判断所需经济输入](DECISION-INPUT.md#round) | 取得完整买入、持仓、资金和本金校验依据 | [验收](DECISION-INPUT.md#verify-round) |
| [PF-20 固定整笔退出依据](DECISION-INPUT.md#basis) | 核原买入、可卖量、费用及实际锁定 | [验收](DECISION-INPUT.md#verify-basis) |
| [PF-21 计算指定价格的预计净收益](DECISION-INPUT.md#quote) | 实盘核普通综合费率，模拟按原币一次进位 | [验收](DECISION-INPUT.md#verify-quote) |
| [PF-22 计算并复核保护价格](DECISION-INPUT.md#solve) | 实盘按公式对齐，模拟固定止损至多核两价 | [验收](DECISION-INPUT.md#verify-solve) |
| [PF-23 复核经济依据当前性](DECISION-INPUT.md#recheck) | 等待后核实际成员和修订，拒绝过时资格 | [验收](DECISION-INPUT.md#verify-recheck) |
| [PF-24 计算当前权益与收益率](RISK.md#nav) | 按本运行资产、负担和价格核算 | [验收](RISK.md#verify-nav) |
| [PF-25 统计历史回测最大回撤](RISK.md#history) | 按计划和经济变化逐点累计，正常到期核截止及可比性 | [验收](RISK.md#verify-history) |
| [PF-26 按初始本金校验本次买入](RISK.md#principal-loss) | 达到阈值放弃本次买入，下次重新判断 | [验收](RISK.md#verify-principal-loss) |
| [PF-28 锁定或解锁整笔买入](POSITION.md#lock) | 覆盖本笔已知量与后续到账，保留在途责任 | [验收](POSITION.md#verify-lock) |
| [PF-29 查看当前实盘周期](LIFECYCLE.md#cycles) | 按交易对显示实际资格 | [验收](LIFECYCLE.md#verify-cycles) |
| [PF-30 占用与释放实盘资格](LIFECYCLE.md#admission) | 核首次竞争、原活动者与空闲修订 | [验收](LIFECYCLE.md#verify-admission) |
| [PF-31 维护周期状态与实际时点](LIFECYCLE.md#lifecycle) | 核创建、首启、进入及最终生效 | [验收](LIFECYCLE.md#verify-lifecycle) |
| [PF-32 核定交接时的资产去向](LIFECYCLE.md#transfer) | 区分可交回现金、原币和待核分量 | [验收](LIFECYCLE.md#verify-transfer) |
| [PF-33 冻结交还前成绩](RESULTS.md#freeze) | 在唯一截止处理适用尾量、权益和缺项 | [验收](RESULTS.md#verify-freeze) |
| [PF-34 查看已结束周期和冻结详情](RESULTS.md#history) | 区分交还前冻结成绩、原去向和当前责任 | [验收](RESULTS.md#verify-history) |
| [PF-35 查看每日已实现收益及累计](RESULTS.md#daily) | 按上海业务日展示单周期两条序列 | [验收](RESULTS.md#verify-daily) |
| [PF-36 比较同一交易对的已结束周期](RESULTS.md#comparison) | 只取原冻结已实现净收益 | [验收](RESULTS.md#verify-comparison) |
| [PF-37 查看独立遗留资产](LEGACY.md#assets) | 按原买入逐笔列单号、毛均价和净余，含无单余仓 | [验收](LEGACY.md#verify-assets) |
| [PF-38 核定遗留资产的全量卖出数量](LEGACY.md#quantity) | 先按整笔对齐，再核两层上限 | [验收](LEGACY.md#verify-quantity) |
| [PF-39 核算遗留实际占用及负担](LEGACY.md#protection) | 核持仓、预占与实际锁定的交集 | [验收](LEGACY.md#verify-protection) |
| [PF-40 核实整笔转属、耗尽及尾量](LEGACY.md#return) | 已清余量一次归公共，责任另核 | [验收](LEGACY.md#verify-return) |
| [PF-41 接续交接后的未清分量](LEGACY.md#late) | 分清原缺项、独立返还与未清原单新增到账 | [验收](LEGACY.md#verify-late) |
| [PF-42 建立独立虚拟资本](SIMULATION.md#initialize) | 每次合法初始化只有一个期初根 | [验收](SIMULATION.md#verify-initialize) |
| [PF-43 核定模拟资金与卖出全量](SIMULATION.md#eligibility) | 本金、名额、全量和保护 | [验收](SIMULATION.md#verify-eligibility) |
| [PF-44 结算虚拟成交与尾量](SIMULATION.md#settle) | 回测统一成本、按用途核费用、回款与独立签收 | [验收](SIMULATION.md#verify-settle) |
| [PF-45 固定模拟经济结果](SIMULATION.md#result) | 适用成绩与无成绩封闭，按实际范围核期末仓与缺项 | [验收](SIMULATION.md#verify-result) |

**虚拟资本。** [回测领取](../backtest/TASK.md#claim)或[模拟创建](../shadow/CYCLE.md#create)按原授予调用 [initializeVirtualCapital](SIMULATION.md#initialize)。独立期初、名额、成本、权益及本金限制仅以本运行事实为据。固定费用回测的成本 C 同值映射到两个共用字段。仅正常到期按指标固定成绩，取消与失败不出分，已初始化仍须封闭资本。实时模拟按原周期结算。禁止分配公共资产、建立真实账户映射或进入实盘遗留。

<a id="http"></a>

## 页面协议

本目录 `P` 表示 `/api/portfolio`，`R` 表示 `/api/portfolio/runs/{purpose}/{businessRunId}`。遵守[对象与路由](../../02-SYSTEM.md#http)、[字段及操作状态](../../02-SYSTEM.md#operation)及[精度](../../03-DATABASE.md#values)。账户资产不构造运行。`R` 中 `REAL / SHADOW` 对应各自周期，`BACKTEST` 对应单个子运行。使用 `R` 时必须另给规范 `symbol`，服务端核 `scope={purpose,businessRunId}`、真实归属和本人权限。不能改币、错用任务号或把已清对象指向同币新运行。

| 约定 | 实施要求 |
| --- | --- |
| 访问 | 本机有效会话、准确目标及范围。GET 的筛选和 `symbol` 用查询参数，POST 含 `symbol,scope` 并核同源、JSON、防伪和本人权限。`public / runs` 固定段优先，`purpose` 限三种用途。运行、买入、遗留资产和原操作 ID 须是单段规范 UUID。不接受额外路径段、歧义编码或无权改投 |
| 读取 | GET、HEAD、订阅和预览只读已存依据。多方读同一业务视图时由可调用各方的入口在同一短 `REPEATABLE READ` 截面组装，内存来源另核实际版本。分次响应按各自时点展示，不能假定跨页同一截面。无权或失效时废止旧视图 |
| 共同字段 | 适用时给 `scope,symbol,readAtUs,revision,coverage,missing[],reasons[]`。`coverage` 取 `COMPLETE / PARTIAL / UNKNOWN`，按字段或分量列缺项和真实截至时点，涉及历史清理另列 `historyAvailable,removedRanges[]`。缺失、实际零和不适用分别表示 |
| 数值 | `?` 表示按条件可省略。ID、枚举、游标、整数、UTC 微秒、金额和修订传字符串。数量附币种，报价用 USDT/基础币，精确比值传 `{num,den}`，百分数指人类百分数。展示舍入不得参与计算 |
| 分页 | 列表接受 `cursor?,limit?`，默认及最多 100 项，最少 1 项。`Page<T>` 的游标绑定对象、用途、筛选、修订和最后完整排序键。实际字节上限可减少页长，失配 409 后重读。查询区间用 `[fromUs,toUs)`，同刻以稳定身份排序。分页小计只代表当前页 |
| 刷新 | 打开、恢复可见、操作后和本人刷新读取本地。每资源至多一读在途。可见实盘及实时模拟复用[窗口通知](../../02-SYSTEM.md#events)的 `positionChanged`，按准确运行重读资本及其本金限制、统一持仓列表与打开的独立详情。断线重核受影响状态。公共资产和历史页无独立推送或定时轮询 |

<a id="real"></a>

### 实盘查询与处置分工

`PR` 为 `/api/portfolio/runs/REAL/{businessRunId}`，限 R 的真实周期子域，沿用运行读取协议。`P/real/cycles`、`P/real/history` 与 `P/legacy/assets` 由本人账户域定位，不要求活动周期。`P/real/history/comparison` 要求单个规范交易对。`real / cycles / history / comparison / legacy / assets / end-snapshot / daily-results` 按完整方法及固定段匹配，最后才解析规范 UUID。单笔原币按 `legacyAssetId` 取，不能以交易对、币名、原周期或订单号替换。

[活动资格](LIFECYCLE.md#admission)、[冻结和日值](RESULTS.md#freeze)、[遗留资产及占用](LEGACY.md#assets)由 Portfolio 给出实际依据。跨模块动作由 [Trading](../trading/README.md#real) 组织。`lockRealCycleScope` 与 `lockRealCycleCapital` 分阶段取得实际保护，中间不得先写资本再反查交易。原操作与本方参与结果同成同败。只对真实共用资源核同一保护，不把交易请求、策略执行或来源获取迁入本模块。进入操作由 Trading 保存。最终交接由本方[按原键一次固定](LIFECYCLE.md#transfer)，对外提供原截止和去向。查看资产只读本方证据，页面按资产键查[独立订单](../trading/LEGACY.md#orders)，实际占用由原请求预占及当前承担证明，不能以查到的订单数代替。

**联查**　同币新周期、原冻结及独立遗留同时存在，三个入口分别定位。错误用途、把订单键给原币路径或以历史摘要要求发单均拒绝。普通重读不触发取证和处置。清明细保原去向，整删后不从当前独立资产复原旧报告。

<a id="receipt"></a>

### 原操作

有业务效果的本人命令携 `operationId,target={action,objectRef},payload,expectedRevision` 及适用的 `previewRef,confirmation={accepted:true,basisRef}`。核原身份和规范内容在前，只有新执行才消费确认及核当前资格。影子与实盘分别授权。预览无预占和写入。`GET R/operations/{operationId}` 查询本模块在该运行的原本人命令。按 `OperationView` 返回 `data={action,originalRevision,appliedParts[],pendingParts[],remainingRestrictions[],observedAt?,currentAvailability}`，必要时可带动作专有字段。

已证成功或无变化 200，待处理或待核 202，格式 400，身份/权限 401/403，当前不可查 404，原意图或版本冲突 409，不符合条件 422，限额或服务不可用 429/503。错误用 `Error`，有据才带 `outcome`。原结果丢失先沿原键查，不能仅据 404、旧回执、超时、空页或当前状态重做。[整笔锁](POSITION.md#lock)的本人命令由本模块保存整笔总结果，相关组织方同事务提供各自效果。Trading 自有的交易命令由它提供总结果，不能从 Portfolio 一项参与效果倒推全体成功。无保留依据时明示不可核。

<a id="public"></a>

## PF-01　查看公共资产与可授权本金

`GET P/public/assets` 服务端核唯一真实域，不收账户选择参数，可选 `asset,cursor,limit`，按规范币种代码升序。`projectPublicAssets` 调用 Account [readAssetBasis](../account/SOURCE.md#balance)，合并[各业务对象的实际归属](../../database/PORTFOLIO.md#attribution)、[PUBLIC_CAPITAL](../../database/PORTFOLIO.md#public-capital) 保护和实际待处理影响。本人可从同一行展开明细。无绑定或无可证身份时说明原因，不展示过期的其他账户资产。

**一行一个币种。** 从余额集合与管理责任集合取并集，含只有责任而无可信余额行的币种。先核完整成员和版本，再按币种分页。展开某币种时可传 `asset,detailCursor?,detailLimit?`，按归属类型、实际对象和分量键取得对应 `Page<ProtectionPart>`，游标与币种行修订绑定。订单状态和实际逐笔由 Trading 按引用另读，不能以其列表小计改写公共量。 `balanceRevision` 直接取 Account 返回的整组余额版本，核同一来源头、成员和时点。完整省略语义有证才将缺行作零。与公共保护、归属及影响修订分别核验。

| AssetRow | 口径 |
| --- | --- |
| `asset,free?,locked?,actualTotal?,observedAtUs?,balanceRevision?,basisStatus` | 同一账户、环境及可比时点。实有 A = free + locked。状态 `CURRENT / STALE / UNKNOWN / CONFLICT`，旧值保原时间只供查看 |
| `protected?,publicUnassigned?,shortfall?,ownershipRevision,impactRevision` | 修订取该币公共头的成员与影响版本，并核原对象版本。K 为仍须保护的实际数量。公共未分配 = max(0,A−K)，缺口 = max(0,K−A)。两项在依据充分时才出确值 |
| `additionalBurden?,authorizableUsdt?,upperBoundOnly,blockedActions[],reasons[]` | 只对 USDT 给可授权本金上限。K 以外仍要扣的独立量为 U，按 max(0,A−K−U) 再受[实际可用及独立限制](#eligibility)约束。未分配中可能有不能使用的锁定 |
| `parts?,missing[]` | `ProtectionPart={kind,holderRef,componentRef,asset,amount?,overlapRef?,evidenceRef?,state,reasons[]}`，分活动、遗留、占用、订单、费用及待核。无法归并的冲突不能显示为可自由动用 |

K 按原责任合并待启动、运行、暂停、结束中的本周期现金或原币，含留存盈利、待分类款、独立遗留、必要公共保护及未清责任。同一笔只算一次。已花本金、持仓成本或当前估值不能再作为 USDT 现金保护。外部操作只在实际余额和占用中反映，不按余额差认领订单、回填成本或改写周期收益。页面「刷新实际资产」仅调用 [Account 明确刷新](../account/SOURCE.md#balance)。取得量看实际分配和效果，活动量取已入账净余，含数量待核及未绑的已证量，独立量只取遗留已应用净量。冻结数字不参与现行归属，合法清理后不承诺完整逐币变动史。

**独立卖出。** 实量减去真实消耗，公共只接可释放的净款。公共 BNB 的实扣按费项和余额反映范围核一次，另保支付、普通回退及缺口。当前储备按当前依据估值，预计卖费不用 BNB 行情，历史折算只供尚需的经济用途。不计算遗留收益，也不以预计回款增加可用。

<a id="verify-public"></a>

**验收**　A 为 10,000 USDT，K 为 6,000，另见锁定 500。与 K 已证重合 500、200、0 时，U 为 0、300、500。公共未分配均为 4,000。无其他限制时可授权上限依次 4,000、3,700、3,500。申请 3,800 仅第一种通过金额条件。只有 BTC 责任而余额未证明为零时仍显示该行及缺证，不给虚假缺口或可用量。

<a id="eligibility"></a>

## PF-02　核实可用量与资产缺口

`prepareResourceBasis(domain,action,resourceKeys,asOfUs)` 固定真实账户域、执行对象、资产、适用时点、原责任、活动和遗留归属、外部已锁、内部预占、可能已发、已扣未反映负担、来源覆盖和各层修订。`evaluateResourceEligibility(basis,requested,ownReservation?)` 逐币返回 `owned,spendable?,safeUpperBound?,shortfall?,busy?,unproven[],affectedActions[],eligible,revisions`。只返回本次证据下的结论，最终使用前[复核](DECISION-INPUT.md#recheck)。

1. **先核本地授权。** 创建本金看公共 USDT。买入要有该运行自己的[可周转本金和容量](CAPITAL.md#available)。卖出按所选持仓的真实净余及处置权核。任何人不能调另一周期、另一买入或另一笔遗留的资产填缺。
2. **再核现实可动用量。** 从实际总量扣其他受保护归属和本次不可用分量的并集，含真实锁定、可能已发及未反映额。从 free 出发时，已经体现在 locked 的部分不再从 free 中扣一次。可比且依据完整时两种算法应一致。已有自身预占仅剔除本次有证重复保护，不能把交易所实际锁住的量当作可花。资金、数量和费用分别逐币核。
3. **只有可证明的交集才能去重。** 按原订单或原责任、分量、资产、承担者、数量范围、来源时点和修订识别。相同金额、客户号或相近时刻均不够。多个来源先归同一实际分量再取并集，不能逐对抵扣三次。只有保守界限时列已能保证的量，缺口、覆盖或界限不足以证明本次条件则受限。禁止把未知做成零负担。
4. **使用时重核。** 共享资产按同一稳定账户资本头和受影响币种排序保护。读取与接纳之间任何影响该资源的成员增删、余额、负担或占用变动，必须推进保护版本。新证据与旧经济不同步时保留受影响部分，不能把正在归属的资金算成公共余额。

| 原因 | 应限制 | 可按自身条件继续 |
| --- | --- | --- |
| USDT 实际缺口 | 依赖该资金的新授权和买入 | 合法卖出、准确单撤、接收既有事实 |
| 基础币不足 | 增加该币持仓及无法保护其他人的处置 | 确能覆盖本次合法数量和费用的独立动作 |
| 数量足但已占用 | 使用同一实际资源的冲突动作 | 不依赖该占用的其他操作 |
| 时点不齐、来源缺页、归属未明 | 能确定的实际影响范围，无法界定时扩大到可能波及对象 | 继续核原事实或独立可证的作用域 |
| 费用资产不足 | 无可靠支付或普通回退依据的动作 | 按实际原币、占用和回退另核，不因显示提示一律禁用 |

补足或证据恢复只更新当前可用判断，不解除另有原因的人工及故障保护。已发生的交易即使超出预期也要如实接收。不得撤销真实事实来使账面相等。

<a id="verify-eligibility"></a>

**验收**　活动和遗留各 0.04 BTC，实有 0.07。缺 0.01，保另一方后至多可用 0.03。活动及遗留资产均须满足整笔合法量，不得缩量卖出。不得按比例减记。再例，总额 1,000、锁定 300、另一方保护 400，其中 200 已锁且无其他影响，按总量扣 500 或按 free 700 再扣 200，同得 500。未证明重合不能直接给 500。

<a id="bnb"></a>

## PF-03　查看公共 BNB 与费用保障

`GET P/public/bnb` 按唯一实际账户核准，按需给同一账户 `symbol, businessRunId` 选定活动实盘，或按 `cursor,limit` 查看活动使用明细。`projectBnbReserve` 只读[原余额](../account/SOURCE.md#balance)、本模块真实负担、已应用费项和 Market [公共储备当前价](../market/PRICE.md#bnb)。不保存第二份储备余额。

| PublicBnbView | 含义 |
| --- | --- |
| `free?,locked?,reserveQuantity?,observedAtUs?,outstandingLiability?,paymentBasis?,reasons[]` | 实有储备是同一截面 free + locked，实际可付还须核锁定、外单、其他意图及未反映费用。已反映实扣不再减 |
| `price?,priceAtUs?,currentValue?,lowBalanceHint` | `BNB_RESERVE` 可信当前成交价乘实有数量。价格最坏年龄严格不足 5 秒。缺价价值未知。只作展示的待验提示为已证零时 `EMPTY`，正量低于 0.01 BNB 为 `LOW`，其余可信为 `NONE`，未知为 `UNKNOWN` |
| `activeUsage` | 指定时只取本周期，未指定时按交易对和周期 ID 升序给有权范围的分页。每个准确活动周期分列 `scope,symbol,actualBnb,knownFeeValueUsdt,missing[],coverage`。原币消耗和历史等值独立核证，有缺项只给已知小计。清理、换钥、结束不得抹掉尚未解决的真实费用 |

公共 BNB 不作初始本金、运行资产或权益。普通余额变化不进周期收益。无逐单硬分配、自动补币或划转。[预计卖费](DECISION-INPUT.md#quote)按普通综合费率算，不使用当前或历史 BNB 价格，实扣由 Trading 按 `BNB_ACTUAL_FEE` 核原秒证据，[按原分量应用](ECONOMICS.md#cost)。低余额提示不参与支付判定。模拟调用不得使用本入口计算本运行费用。

<a id="verify-bnb"></a>

**验收**　0、0.009、0.010 BNB 依次提示无储备、偏低、无低余额提示。余额未知单列。0.01 已全部锁定也不能按 0.01 认定可支付。当前价变化不更新已发生费用或按普通综合比例计算的预计费。只有估费需求时不读取 BNB 价格。余额已反映实扣而历史价暂缺，原币不重复扣，实际覆盖不足的经济结果保持待核。

<a id="delivery"></a>

## 开发与验证

前端先用近似样例展示冻结、缺口、缺证、旧值、部分可用和未知结果，不实现第二套资金计算。后端按[资本](CAPITAL.md#initial)、[来源分量](ECONOMICS.md#apply)、[持仓](POSITION.md#position)、[决策输入](DECISION-INPUT.md#round)及[权益和本金保护](RISK.md#nav)联调。公共字段和表变更统一协调，接纳与预占、真实事实与影响登记等同成同败的动作整体验证。见[数据验收](../../database/PORTFOLIO.md#verify)和[实盘启用条件](../../04-DEVELOPMENT.md#real-gate)。
