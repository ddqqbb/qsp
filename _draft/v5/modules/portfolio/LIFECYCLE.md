# Portfolio｜活动资格、实盘周期及资产交接

[功能目录](README.md#functions) · [查看当前实盘周期](#cycles) · [占用与释放实盘资格](#admission) · [维护周期状态与实际时点](#lifecycle) · [核定交接时的资产去向](#transfer)

从[首页公共资产](README.md#public)进入交易对。Portfolio 决定谁持有这个活动位置、已分配什么和哪些资金仍受保护。跨模块写入由 [Trading](../trading/LIFECYCLE.md#admission) 组织。一个稳定账户域和交易对最多一个未结束的实盘周期。

<a id="cycles"></a>

## PF-29　查看当前实盘周期

GET `P/real/cycles` 读本人有权查看的当前实盘，参数 `symbol?,cursor?,limit?`。首页可不筛，交易对窗口限定原交易对。按[页面协议](README.md#real)返回 `Page<RealCycleItem>`，按规范交易对、周期 ID 稳定升序。核整页真实覆盖、原活动者和生命周期修订。已结束转[历史](RESULTS.md#history)，未获周期号时走[原操作](../trading/QUERY.md#original)。

`RealCycleItem` 给 `symbol,scope,lifecycle,admissionRevision,lifecycleRevision,createdAtUs,firstStartedAtUs?,enteredAtUs?,initialUsdt,capitalRef,coverage,missing,reasons,readAtUs`。账户域只由服务端核实，首页按各周期本次激活依据和控制摘要显示恢复要求。按域和阶段决定可用字段。发现活动头与周期矛盾，保留可证项、受影响范围和限制，不把该币当空闲。实际状态不明时返回缺口，不伪造新 scope。页面按原身份分别取[控制摘要](../strategy/CONTROL.md#state)、[资金及可买资格](CAPITAL.md#available)和必要原操作。

| 页面读到 | 含义 |
| --- | --- |
| 待启动 | 当前本金已分配。方向可设，尚无正式计划点 |
| 已启动 | 另看暂停、方向、买入条件、待恢复。未有新成交不改变生命周期 |
| 结束中 | 资格仍归原周期。按原授权自动续办，本人可查[结束进度](../trading/ENDING.md#review)及阻断原因，不能另建 |
| 无当前行 | 只能说明本次列表的读取结果。确切空闲从[准入](../trading/LIFECYCLE.md#admission)核，不能凭空页授予资格 |

查看不联网、不重算、不抢占。多页间发生切换则原游标按修订失效。首页不按周期高频刷新，不为列表建立新的推送。已进入历史页仍按原周期号查，勿按账户当前周期重定向。

<a id="verify-cycles"></a>

**验收**

已暂停周期、待启动周期和结束中周期均能在当前列表定位。停用密钥不隐藏本地已证状态。BTCUSDT 原周期结束后同币新建，旧响应不得覆盖新行。两个用途具有相同裸号时，实盘列表不能包含虚拟记录。

<a id="admission"></a>

## PF-30　占用与释放实盘资格

[活动头](../../database/PORTFOLIO.md#real-active)按 `(REAL_ACTIVE, 规范交易对)` 定位，`accountDomain` 仅用于核真实环境及稳定 UID。`lockRealCycleScope(accountDomain,symbol,expectedAdmission,expectedHolder,action)` 只在已有外层事务的资格顺序调用。返回 `currentHolder?,admissionRevision,lifecycle?,lifecycleRevision?,ownerEvidence,eligible,reasons`。用于锁核本次目标，不单独提交。创建核空位，已有周期的动作核当前准确持有者。历史清理只核原来已释放的事实，不能要求今天空闲。

1. 无头须先证明首次合法使用，按稳定父资源或完整唯一键竞争建头，禁止把缺行当作锁。首用尚无修订的预览给有初始依据的首用条件，不能由客户端自定修订。已有头后来失踪、旧写未封闭、实际占用不明时保护核实。
2. 等待后用新语句读当前行、原操作和完整成员。持有位置与传入目标、原修订和实际状态均须吻合。不得用旧页面值、相同币种、同一把密钥或原周期已删除推断空闲。
3. 创建生效写准确持有者并推进资格修订。首启、控制和进入结束分别核原活动者及实际状态修订，不能释放。最终交接成功同时清空该活动指向并推进资格修订，保必要释放依据。失败不留下空档。空闲行保留稳定防旧资格，不能存成旧周期历史副本。
4. 旧操作重复仍按原键读结果。一次新创建同时还要争用[实际共享资源](README.md#eligibility)。不同交易对虽有不同资格，不能重复授权同一笔 USDT。独立遗留不靠本活动头获得新的处置许可。

<a id="verify-admission"></a>

**验收**

两页拿到空闲修订 8。甲创建后为 9，结束释放后为 10。乙使用 8 提交仍拒绝。首次同时创建只有一个有效持有者。第一次事务已回滚也不能用第二次写入推定第一次成功。换钥、历史整删和密钥停用都不得恢复旧修订。

<a id="lifecycle"></a>

## PF-31　维护周期状态与实际时点

`lockRealCycleCapital(scope,accountDomain,affected,expected)` 在 Trading 取得全部必要早序保护后核公共与运行资本、独立资产、归属、预占、应用和成员头。末端按[共同顺序](../../03-DATABASE.md#locks)锁实际买入、份额、原分配、应用及所需来源。返回稳定的 `protectedKeys,versions,memberProof,unresolved`。若影响新增或缺早序保护，退出重新准备，不反查交易私表。

| 参与方法 | 原状态 → 目标 | 该次实际效果 |
| --- | --- | --- |
| `commitRealCreate` | 已证空闲 → CREATED | 依[初始资本](CAPITAL.md#initial)核 X、B、N、本金亏损阈值 T、初始根 E0 和应用依据。占资格，固定原创建时刻和实际本金转属。只建立一个 `INITIAL_BASELINE`。持仓、订单、已用名额及本周期基础币从空开始。无首启时间 |
| `markFirstStarted` | CREATED → STARTED | 固定第一次启动操作与时间，和 Strategy 计划锚点完全相同，同事务核本次激活及本人首启依据。原现金、方向、本金及阈值不重置 |
| `enterRealEnd` | CREATED 或 STARTED → ENDING | 固定进入操作及不可撤回时点，保留首启是否发生、实际控制前态、成员和未清。继续持有资格 |
| `commitRealEnd` | ENDING → ENDED | 沿原进入键自动按[唯一截止](RESULTS.md#freeze)办理本次允许的尾量及冻结，依 PF-32 转属并释放活动资格。进入和交接沿同一原操作、不同参与键，交接与独立订单和各方回执统一提交 |

共同输入为原稳定域、周期、准确原操作、确认依据、预期修订、受保护实际时点和所需分量。各自返回原前后状态、真实时点、影响成员、资产或冻结引用、效果及修订，写 `portfolio_operation` 参与分量。总结果由组织方保存。不得在内部另开事务、新增异步关键补写或让返回的事务中间值提前使资格可用。

**状态与控制分开。** 暂停、待恢复、方向关闭和本次买入受限均不另建周期。未启动可直接结束，首启字段始终为空。已结束不再进入活动。初始权益按本周期取得的本金及适用负担核定。账户余额用于[核实可授权量](README.md#eligibility)，账户其他资产不计入。未决交易的真实影响继续保护，不因周期状态变化重新当作可分配资金。

<a id="verify-lifecycle"></a>

**验收**

实有 10,000，已保护 6,000，另有独立锁定 500，可授权至多 3,500。本人授权 2,000 后账户总量仍为 10,000，公共未分配 2,000，可授权至多 1,500。另币并发申请 2,000 重新核后失败。首启不再划 2,000。待启动直接结束无运行时长和零收益记录。最终订单落地失败不能只释放活动头。

<a id="transfer"></a>

## PF-32　核定交接时的资产去向

`prepareRealEndHandover(scope,entryKey,orderEvidence,applicationHeads,expected)` 只准备当前分量、可信前序、截止估值需求和去向。原单及交出证据由 Trading 给出，原锁和管理经历由 Strategy 参加核实。返回 `cashParts,shareParts,orderReservations,tailCandidates,applied,unresolved,dependencies,blockingReasons`。每项给原根、分量、版本、币种、数量或缺失状态、已用与未用、保护交集、接收方及成立依据。

| 原对象 | 最终同次处理 |
| --- | --- |
| 已证可交回的 USDT | 可周转本金、留存等按原实际归属转公共。未分类、可能已花、真实未反映负担、预占和待交另列，不把同一量既交回又算成可再花 |
| 剩余受管原币 | 按稳定账户、原周期、原买入和份额逐一转为[独立遗留份额](LEGACY.md#assets)，带原请求、买入单号依据及真实分配。无挂单余仓也移交。只去重同一实际分量，不会合并同币或同笔买入的不同份 |
| 未清买入 | 保护真实未清 USDT 及各自费用，预定未来净到账的确切接收方。预计买到的币不先入账 |
| 未清卖出 | 仍在原币中的数量保留一次，对应卖单的保护落到对应份额。已真实出售的量不能归还。可靠净款按实际可释放范围转公共 |
| 其他分量 | 实际占用、消费、锁定、费用、待交和更正沿原键及后继移交。未清事实不能靠当前余额相等消除，外单只保实际影响 |

**逐币核实。** 对同一截止与同一计量单位，转出前实际受管量逐项对到本次已证退出、公共转属和独立接手，三者互不重叠。尚不能确定的影响另列覆盖、依据和实际保护，不用差额硬配平。账户缺口不靠削减本地归属抹平。已交接的预占、承担者与已用目标沿用原分量，不能复制新预占或产生第二次消费。

`commitRealEnd` 仅使用本次保护内核准的成员、[Trading 预定的订单责任](../trading/HANDOVER.md#orders)、真实截止和冻结结果。给每一分量明确新承担者和去向修订。双向检查订单关联及资产独立可读，原授权、当前处置权和实际存储归属分别列示。旧周期删除后仍需的原值须可独立取得。全部成立才允许[最终提交](../trading/HANDOVER.md#confirm)。

<a id="verify-transfer"></a>

**验收**

原币 0.05 中 0.02 在卖单内，独立归属仍为 0.05，单内占用未清时不能另卖 0.03 或归还该份。无挂单的 0.05 仍须交接。仅买单可能到账不能预增币。最后一项保护对不到明确接收方，整个交接不成立。交易所余额不因本地交还或迁属改变。
