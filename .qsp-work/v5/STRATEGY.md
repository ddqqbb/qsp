# 策略工作记录

**窗口 A · 第二阶段 · 模块小结及策略导入导出已获本人认可**　[模块小结](#模块小结) · [两项校验](#使用策略时的两项校验) · [全部 59 项功能][all] · [核查进度](#核查进度) · [返回模块列表](../ROLLING-CHECKPOINT.md#进度与分工)

| 功能 | 状态 | 要点 |
| --- | --- | --- |
| [金额止损](#金额止损与每笔预算) | ✅ 已确认 | 启用时，止损金额必须小于单笔预算。等于也拒绝。 |
| [初始本金](#每笔预算与初始本金) | ✅ 已确认 | 新建时，单笔预算不得超过初始本金。等于允许。 |
| [导出和导入策略](#导出和导入策略) | ✅ 已确认 | 可将全部已保存源策略导出为 JSON，导入后独立新建，不恢复运行。 |
| [删除源策略](#删除源策略) | ✅ 已确认 | 只删源，确认一次。引用和快照数留在列表及详情。 |
| [复制源策略](#复制源策略) | ✅ 已确认 | 预填后独立新建，原策略改删不影响副本保存。 |
| [换策略预览](#换策略预览) | ✅ 已确认 | 选定后直接确认，保留后台核验，应用后不自动恢复。 |
| [EMA 初始化](#ema-初始化) | ✅ 已确认 | 首次目标 6N 根已收盘 K 线，首 N 根均值起算，随后递推。 |
| [换策略后的持仓](#换策略后的持仓) | ✅ 已确认 | 新买入用新策略，旧仓及原买单晚到份额沿用原策略。 |
| [复制历史快照](#复制历史快照) | ✅ 已确认 | 只预填新建表单，保存时不回查快照。 |
| [准备指标行情](#准备指标行情) | ✅ 已确认 | 按生效配置准备，编辑或保存时不下载。 |
| [行情不足时的判断](#行情不足时的判断) | ✅ 已确认 | 缺行情的信号记为未知，保留原权重。 |
| [人工锁定与解锁](#人工锁定与解锁) | ✅ 已确认 | 解锁后重新判断，旧峰值不能沿用，仍适用的止损价保留。 |
| [实时判断日志](#实时判断日志) | ✅ 已确认 | 实盘和模拟可并排，切换不改变各自开关。 |
| [连续买入](#持续信号和重复买入) | 沿用 | 频次、间隔与在途订单适用不同规则。 |
| [暂停与换策](#暂停与换策) | 沿用 | 关买可留卖，暂停使未完成止损触发失去后续执行资格。 |
| [止盈与止损](#止盈与止损) | 沿用 | 金额换算、回吐区间、撤中成交、挂单未成交及同轮买卖。 |
| [其余功能](#直接保留的功能) | 沿用 | 分八组核对策略库、运行控制、买卖判断、执行边界和历史。 |

## 模块小结

**原六项业务调整均已确认。** 已完成 ST-01～59 业务梳理及补充场景核查。本人已认可本阶段小结，未留待定的 Strategy 业务取舍。

- **小结后补充**　本人正式认可[导出和导入策略](#导出和导入策略)，配合主动初始化使用。
- **策略管理三项**　删源确认一次，已有运行和快照保留。复制时预填，副本独立保存。换策选定后直接准备确认单，已启动的运行须先暂停，应用后不自动恢复。新买入用新策略，旧仓和原买单晚到份额沿用原策略。
- **EMA 初始化**　首次以 6N 根已收盘的 15 分钟 K 线为目标，首 N 根求均值，随后递推。可信前态继续接算。分别处理可证的短历史和中途缺根。
- **使用策略时的两项校验**　[金额止损](#金额止损与每笔预算)与[单笔预算](#每笔预算与初始本金)在原有页面检查，确认时由后台复核。保存源策略时不绑定资金，运行中仍按真实可用本金和原保护判断。

[场景复查](#容易误解的运行边界)后保留六项可选买入限制、固定与浮动止盈、固定限价止损、同份额止损优先及原单核查。暂停、方向开关、人工锁定各自生效。沿用已有状态和日志说明实际条件及限制，不增加轮询或确认步骤。

Strategy 负责运行控制、正式判断和必要依据。Market 提供行情，Portfolio 核实资金、成本、持仓和占用，Trading 核验并执行合法候选。普通策略轮不触发私有余额读取。实盘、实时模拟和回测共用判断规则，分别固定输入、时间与状态。

以上为 V5 第二阶段业务决议。[main 正式手册][baseline]尚未修改，工程验证和独立审核均未启动。

## 使用策略时的两项校验

**本人已确认两项。** 实盘、实时模拟和历史回测共用以下适用条件。源策略仍可按原配置规则保存、复制和比较。保持原本金、预算、容量、止损换算及必要交易保护。

### 金额止损与每笔预算

**① 已确认**　新建实盘或实时模拟周期、为这两种运行换入策略，以及新建回测任务时，若已启用 USDT 金额止损，要求 **止损金额 < 单笔预算**。达到或超过预算时列出策略名、两个金额和原因，拒绝本次确认。本人可换用适配的策略，或在新建时调整拟定预算。不自动关闭止损或调小金额。

止损关闭时不适用这项限制，保留的原参数仍须合法。百分比止损沿用[源策略校验][exitcfg]。这项校验不改旧仓卖出依据或旧订单，不触发已有止损价重算。

<details>
<summary>为什么部分成交也不能放宽这个条件</summary>

设单笔预算为 B，配置止损金额为 M，当前份额完整剩余经济成本为 C，三者为正。按[换算公式][amount]，有效亏损额为 M × C / B。[建立止损计划][plan]要求有效亏损额严格小于 C，因此必须满足 M < B。

例如预算 100、止损金额 100，成本 100 时有效亏损额为 100，成本 40 时也恰好等于 40。两种情况都不能建立计划。通过这项校验后，仍须按实际数量、成本、费用、价格精度和交易规则[求解止损价][solve]，可能没有合法价格，限价单也可能不成交。

</details>

### 每笔预算与初始本金

**② 已确认**　仅在新建实盘、实时模拟周期或回测任务时，要求 **单笔预算 ≤ 初始本金**。超过时在原页面显示差额，拒绝本次确认。允许等于，不要求本金覆盖单笔预算乘目标容量。

[每笔预算固定](PORTFOLIO.md)后，空仓起步、无增资、留存盈利不复投，且[买入须足额][funds]。例如初始本金 500、预算 600，第一笔无法发生，因此不能新建。预算 500 则通过本项，即使目标容量大于一笔也不受此项限制。

运行后新买入仍须核实[可周转本金][cash]和原有全部保护。例如初始本金 500、预算 500，整笔卖完只回收本金 490，无其他可用本金时，下次买入仍差 10。显示差额，照常观察、处理订单和合法卖出。不自动减预算、借盈利、暂停或结束，也不因暂时不足拒绝恢复或换策。

<details>
<summary>两项共用的执行范围及核查点</summary>

- 复用[实盘初始化][real]、[模拟初始化][sim]、[回测预览][task]和第①项涉及的[换策确认](#换策略预览)。表单可先说明原因。换策时若已能从选定源和本周期固定预算看出冲突，可在暂停前提示。真正应用仍须核定控制状态和版本，服务端确认时按准确参数复核。金额无损比较，不按显示值取整。无需新增弹窗、单独校验接口、行情下载或账户查询。
- 预览不通过可修改后重看。多策略回测逐项指出冲突，各子运行独立使用同一组初始金额。保留[整批确认][taskconfirm]，有冲突时不跳项、不建半个任务。原确认之后不追改已固定配置、已排队任务及历史结果。已生效原操作的重送只查原结果。
- 第①项由 Strategy 维护。第②项在窗口 B 接手 Portfolio 并实际承接后改为引用，交接前以此处为准。B 后续核对 Backtest，A 后续核对 Trading 和 Shadow。Trading 已启动，其余相关模块尚未启动。
- 待验两个等号、最小可表示差值、关闭及百分比路径、换策时源变化、多策略中仅一项不适用、预算小于本金但不能覆盖全部容量、亏损后可用不足及原操作重送。正式编制时联核 TR-18、SH-03-T02、BT-11-T02、BT-12 及资金与换策相关验收。更新旧例中超额预算及运行中修改预算的口径，保留运行后资金不足、原订单预算及禁止自动缩减预算等保护。

</details>

[回到功能表](#策略工作记录)

## 策略管理与切换

### 导出和导入策略

**2026-12-17 · 本人已确认**　本人通过独立文件保存源策略。[系统初始化](../ROLLING-CHECKPOINT.md#系统初始化与数据清理)清空策略库，不强制导出，也不自动备份。

- **导出全部策略**　把策略库中已保存的源策略写入本人选择的独立 JSON 文件。包含交易对、名称、买卖条件、指标与权重、风险及控制参数、配置格式及算法版本。文件只反映导出时的配置。
- **导入策略**　核对文件格式、组件和算法版本，按[现有策略库][list]的交易对、完整配置及名称规则校验后新建。导入不应用策略、不启动运行。
- **范围**　不带入历史运行快照、订单、持仓、成绩、账户、密钥或授权。原有[复制历史快照](#复制历史快照)和单独删除源策略的规则不变。

**待验**　正式编制时更新原策略库不提供导入导出的约定。验证导出再导入的参数精度、跨交易对配置、同名冲突、损坏文件及版本不兼容，确保不引入原运行身份或权限。

### 删除源策略

**已确认**　删除时由本人明确确认一次，列出交易对、名称、唯一身份、版本和永久删除的后果。

> 删除源策略不会停止自动交易，也不会删除已有快照、持仓、订单或已固定的回测配置。

[列表和详情][list]继续显示使用情况、读取时间及快照数，未知不写成零。[删除确认][del]不再重新汇总引用或展示最新影响清单，单纯引用变化不要求重新确认。仍核会话、时限、原操作、准确源及版本。源变更拒绝旧确认，同名新策略不能替代。配置先固定则独立保留，先删源则后续不能再凭该源固定。结果未知只查原操作。

### 复制源策略

**已确认**　从本交易对可读的已保存详情取得完整参数和版本，预填独立新建表单。注明取自哪个版本。保存时取消[再次核对原策略][copy]，原策略随后改名、修改或删除均不阻止副本保存。副本可能保留较早参数。

新策略仍须校验完整配置、算法版本、名称唯一和原操作，生成新身份。不继承持仓、交易、运行状态或授权，不自动应用。实际应用、创建周期和确认回测仍须固定当次准确的已保存配置。

### 换策略预览

**已确认**　实盘和实时模拟取消[单独预览操作][preview]。选定策略后自动准备确认单，并列展示当前应用与目标源的版本、快照新建或复用、新买入生效范围、旧仓与在途单处理。本人明确确认后才应用。取消旧仓选择、改绑和相应逐份试算。

- 已启动的运行须先暂停，确认没有进行中或结果未核清的正式判断。待启动的周期仍保持待启动。
- 后台复核原运行、控制、当前应用、目标源版本和有效确认依据。必要依据变化须刷新后重新确认。整次生效或拒绝，未知查原结果。
- 不自动撤单、启动或恢复。首次创建、恢复及回测确认流程不变。

### 换策略后的持仓

**已确认**　实盘和实时模拟可以换策略。切换时不能挑选旧仓改绑卖出策略。

| 场景 | 采用的策略 |
| --- | --- |
| 切换后发起的新买入 | 新策略 |
| 切换前已有的持仓 | 原卖出策略 |
| 切换前发起、切换后才成交的买入 | 原买入对应的策略 |
| 回测 | 确认时固定的配置 |

### 复制历史快照

**已确认**　从历史快照复制时，打开预填好的普通新建表单。保存时校验新配置，不再回查原快照。同交易对的源策略复制也采用独立新建，见[复制源策略](#复制源策略)。

[回到功能表](#策略工作记录)

## 指标与买入判断

### EMA 初始化

**已确认**　EMA 首次初始化以 **6N 根已收盘的 15 分钟 K 线**为准备目标。沿用[首 N 根均值及后续递推公式][ema]。6N 只决定首次向前查多远。有可信前态时继续递推，不滚动重设起点。

| 可核实的情况 | 已确认的处理方式 |
| --- | --- |
| 历史充足 | 取目标范围，前 N 根求平均，再递推 5N 根。形成中的当前根另算。 |
| 已证上市较晚，或固定回测数据集起始较晚 | 从最早可用的完整连续根算起，标出实际起点及样本数。满 N 个合法样本才有值，不必等满 6N。 |
| 已证历史较短且不足 N 根已收盘 K 线 | 先累计可信样本，依赖信号缺证时为未知。选形成根时，N−1 根完成样本加当前可信形成值可给临时值。 |
| 本地没下载、接口暂不可用、区间中缺根或冲突 | 不能据此缩短历史。实盘和模拟按需补证，未核清时依赖信号未知。回测只读本次固定集，损坏或必要覆盖缺失仍按原资格限制。 |

<details>
<summary>EMA25 算例、历史偏移、重启与回测</summary>

- 对 EMA25，6N 为 150 根，即 37 小时 30 分钟。按递推公式忽略逐步舍入，初值差经过 125 步后约剩原差的 0.0045%，3N 取数时经过 50 步约剩 1.83%。这衡量初值影响，不能保证两条均线接近时买入结果相同。6N 增加首次取数，短历史起算可能改变临界信号。只取 N 根更省数据，首个值受起点影响更大。
- 创建周期或确认应用时可提前准备，编辑和保存源策略不下载。按该指标首次正式判断所需的目标位置固定起点，不能因取数延迟而后移。已收盘偏移 k 以其对应完成根为终点，取数向前再移 k 根，不拿较新根凑数。形成根以其前一完成根为历史终点，每次只从完成态或已证种子进度重算当前值，收盘只推进一次。N=1 按原精度取对应合法价格。SMA 只用准确 N 个位置，前收盘比较保留准确相邻根。
- 合并取数不改变每条均线的起点。来源、字段、参数、起点、版本和运行兼容才接续可信状态。暂停、断线、重启及同配置复用不滚动重取最近 6N。更正影响前态时从原可靠依据重建，不能以缺证为由重选种子。原计算精度保持，改变起点或缺数语义须区分算法版本及固定依据。
- 回测预览列明每个策略所需和实际可用历史。同一数据集可使用正式起点前已完成、当时可知的部分供指标计算。不联网补入，不借普通缓存。起点前数据不用于下单参考价、撮合、净值或收益。历史不足不移动正式起点，不追做旧轮，不用未来终值。不同起点不声称结果等同。不新增独立预热系统、配置项或指标历史库。

</details>

[回到功能表](#策略工作记录)

### 准备指标行情

**已确认**　Strategy 按实际生效的配置汇总已启用指标的需求，Market 统一补齐缺失行情。每个指标保留自己的计算范围和起点，不单独联网。

准备时点和补齐规则见 [指标历史与缺失补齐](MARKET.md#指标历史与缺失补齐) 和 [三种运行方式的当前 K 线](MARKET.md#三种运行方式的当前-k-线)。

### 行情不足时的判断

**已确认**　合法买入信号缺少必要行情时，结果为“未知”。保留该信号和原权重，不把它当作“不满足”。全部满足、任一满足和加权阈值都沿用[三态判断][signal]。

> 例如，两个信号只需任一满足。一个满足，另一个未知，组合结果仍为满足。

- **新买入**　组合结果仍未知时不买。组合满足时，还要通过买入机会限制和独立保护。
- **旧仓与订单**　无关的局部行情缺失不阻断有可靠依据的卖出、止盈、止损和必要订单处理。
- **整体异常**　配置非法或整轮判断不可信时，不能用上述规则绕过限制。

## 持仓管理与观察

### 人工锁定与解锁

锁定范围见 [Portfolio 的人工锁与解锁](PORTFOLIO.md#人工锁与解锁)。锁定一笔逻辑买入覆盖该笔后续到账。旧候选、未完触发、浮动止盈激活及峰值失效。解锁本身不下单。下一合法正式轮按原卖出策略和可信新事实判断，仍适用的固定止损价保持。不补锁中行情，不解除其他限制。

保留该份额曾进入追踪或已开始卖出的管理事实，防止迟到成交错误并入旧份额。清除旧峰值的执行效力，不抹去原订单和必要历史。普通暂停和重启仍保可信峰值。

### 实时判断日志

**已确认**　实盘与实时模拟可切换或并排查看，分别保留各自的日志开关状态。断线期间漏掉的临时日志不回放。回测不增加实时打印。

正式判断依据和交易事实仍按原要求保留。页面刷新见[行情页面与刷新](MARKET.md#行情页面与刷新)，重连见[断线及恢复](MARKET.md#断线及恢复)。

[回到功能表](#策略工作记录)

## 直接保留的功能

以下按现行功能编号导航，V5 的调整以上文确认范围为准。

| 正式手册 | 保留的业务边界 |
| --- | --- |
| [01～10 策略库][list] | 同交易对共享一个库。校验完整配置、组件版本和唯一名称。只比较已保存内容，编辑不影响运行。 |
| [11～17 应用][apply] | 同一源且完整业务配置、格式、算法版本相同才复用当前快照，保留原应用时点。异源同参或切走后再切回均新建。 |
| [18～24 运行控制][control] | 状态、份额和原结果分别可查。暂停停止正式观察。运行中同时关买和关卖，仍按原条件观察并更新峰值，关卖使未完自动止损触发失效。恢复独立确认，不撤旧单。 |
| [25～37 买入][buy] | EMA、SMA，三类信号与两层组合。双均线严格比大小，所选价格严格高于相邻前根收盘价才成立，主动买入成交额占比达标含等号。冷却、K 线间隔、桶内及滚动次数、最小价差、附近数量各自可选，启用项须全过。另核轮初足额本金、容量、风险和费用等。 |
| [38～41 止盈][profit] | 固定止盈按单目标。浮动止盈按完整净利润激活、跟踪峰值并判断回吐，低于最低盈利不触发浮动止盈。真实经济变化与普通估值变化分开。 |
| [42～45 止损][stop] | 保留固定限价、有效触发及同份额止损优先。限价不保证成交。先核替换可行性，再核清原自动止盈责任，后续新轮重判，禁止双重卖出。 |
| [46～51 正式判断][round] | 默认 15 秒，按运行或回测任务固定。实盘和实时模拟漏轮不补，候选最迟在下一计划点到期。回测按固定历史时钟推进。先处理既成事实，再判断各旧份额和唯一买入机会。必要状态、进度与候选一起提交。候选不占资，真实执行另核，不确定先查原结果。 |
| [52～59 历史与日志][history] | 有候选保整轮判断及依据，其余保必要状态、进度及关键事件。历史默认最近 100 条。临时日志按需开启，每运行最多 120 条完整日志。 |

**等价整理（C）**　并排比较、快照和确认内容可复用参数展示，分开标明源修订与快照当时版本。同轮相同输入及可信前态可复用计算，保留每个信号的独立结果和权重。六项限制共用可核事实。次数和附近数量按逻辑买入去重，本笔只计一次，冷却和价差不与本笔冲突。执行时按当前事实重新核。

## 容易误解的运行边界

**复查结论**　保留以下交易规则。在已有页面和日志中解释实际作用，不加开关、单独流程或永久记录。算例依照正式手册推导，均假定其余必要条件成立。

### 持续信号和重复买入

[双均线][repeat]比较当前值，不要求再次交叉。信号 12:00:00 和 12:00:15 都满足，若有足额本金、容量及全部资格，两轮可分别产生一笔新买入。每轮至多一个买入候选，同一候选不能重复接纳。原单只成交一部分也不自动补买。后续合法新买另算一笔。

| 想限制什么 | 现成功能和实际边界 |
| --- | --- |
| 每个固定 15 分钟时段最多一笔首成交 | [当前桶次数][bucket]设 1。按本时段首成交、其他仍有效且尚未首成交的买入及本次拟买去重。前一时段未首成交仍占位。零成交且责任已核清后可再试。 |
| 前笔首成交后等足 15 分钟再买 | [冷却][cool]设 900 秒。其他有效买入还没首成交时先等。冷却从首成交起算，后续部分成交不重计。 |
| 从上次首成交起跨过指定根数 | [K 线间隔][bars]按 15 分钟时段差判断。12:14:59 首成交，12:15:00 已跨一根。单开这一项不拦已证尚未首成交的他笔。要同时限制尚未首成交的在途买入，可并用时段上限 1。 |
| 任意连续时段限制笔数 | [滚动次数][roll]按截至判断时点往回算的时间窗计算，左端不计。跨整点不清零。 |
| 避开某个价格或限制附近仓数 | [最小价差][gap]等于边界允许，[附近数量][near]等于半径算在内。同一笔买入的实际成交加权均价与有效剩单报价都要看，同一笔占一个名额。 |

**保留六项可选限制。** 统一加“每根只买一次”会改变分批交易，而且组合信号可以引用不同的 K 线。时段上限也无法保证按信号来源只买一次。复用[首成交和在途事实][facts]，在[接纳和发送前][recheck]按同一规则重新核查。未知不当作没有在途。

### 暂停与换策

- 运行中可先看[当前应用][current]、原快照和目标源详情。比较时标明读取时点与版本。原策略仅改名而配置、身份、格式与算法版本都相同时，可以不做换策。读页面不要求暂停，也不生成应用许可。
- 运行中需要换策时，仍须本人暂停，由后台核清原正式轮，再准备确认单。[暂停][pause]停止新判断，保留可信峰值和仍适用的固定止损价，未完成的[自动止损触发][trigger]失去后续执行资格。取消换策不撤销暂停。恢复后若价格已回升且不再触发，不沿用旧触发下单。已发订单仍可能成交，结果未知沿原单核查。
- 只想停止新买入时可[关买留卖][directions]。合法观察继续，关买本身不清止损触发。关卖会清未完成触发的执行资格，运行中双关仍观察。普通暂停不清峰值，[人工锁](#人工锁定与解锁)另按已确认规则。保留各自用途，不把关买当成换策授权。

### 止盈与止损

| 场景 | 结论和取舍 |
| --- | --- |
| 固定金额与部分成交 | 预算 1,000、[金额目标][amount] 20、完整剩余经济成本 500，有效目标 10 USDT。保留按成本比例换算，防止小份额仍承担整笔目标。未结订单不逐笔改价。 |
| 浮动止盈跳过区间 | 已激活，峰值 35、有效回吐额 10、最低净盈利 5，判断区间为 5～25，包含两端。下一轮净盈利直接降到 4 不触发。原峰值仍适用且下一合法轮回到 8，收益条件又满足。保留[最低盈利][trail]，不补中间触价，不按区间外的价格强卖。 |
| 回吐区间只有一个值 | 峰值 22、有效回吐额 15、最低净盈利 10，回吐线为 10。净盈利 11、10、9 中只有恰好 10 满足。峰值升至 30 后区间扩为 10～15。提示当前区间，保留精确判断，不把页面四舍五入值当命中。 |
| 止损触发时仍挂着原止盈单 | 先证实解除原占用后可按止损价全量替换，再[核清原自动止盈单][takeover]。若原量 10、撤中成交 4，核清余 6、成本与费用后重判。零成交撤清且依据与触发仍有效，价格回升也保留触发。两者都等后续合法轮，绝不叠卖。 |
| 限价止损可能挂住 | 固定止损价 98，合法观察到 94 时满足价格条件。其余条件通过后仍按 98 [限价卖出][limit]，可能一直未成交。保留原限价和单张人工撤单，不改成市价或自动追价。仅撤单、未锁仓且自动卖出仍开时，原单核清后，后续合法轮仍可能再次触发。 |

**同轮买卖**　[止损优先][order]只管同一份额。其他旧仓和本轮唯一买入机会仍独立判断。新买只能用轮初资金和容量，不能预支卖出回款。交易执行另核反向订单、风险和占用。保留独立判断，避免单笔退出改变整套分批策略。

**等价整理（C）**　沿用现有配置说明、暂停操作提示、份额详情及临时判断日志。标清未设买入频次、暂停对止损的影响、金额换算和回吐区间。分开显示计划受限、已触发、等撤核、已挂未成交和实际成交。只用已核实且适用的记录，缺证显示待核。未留存的普通轮不补造，不加轮询或额外确认。

**后续验证（D）**　联核[跨时段与在途去重][vbuy]、控制与原发撤竞争、[止盈边界][vprofit]、[止损接管][vstop]、费用更正、迟到成交及三种运行时钟。解锁后新依据和原追踪历史分别核实，防止旧峰值复用或晚到份额误合并。核实实时漏轮不补、模拟成交不能倒用触发秒，历史执行不使用未来信息。

[回到功能表](#策略工作记录)

## 核查进度

2026-12-16 · A 已按 [main 3bcec0c][baseline] 的策略目录及八份功能正文核对 ST-01～59 和对应验收入口。本人先选择 A，认可[策略管理三项及 EMA 6N](https://github.com/ddqqbb/qsp/blob/85bbf048d832b9abfdf7078be2cd25f39be1a7b3/.qsp-work/v5/STRATEGY.md#待确认的调整)。补查实际交易场景、功能必要性及复杂度后，本人再次选择 A，认可[金额止损与初始本金两项校验](https://github.com/ddqqbb/qsp/blob/39f29d3974670146368e676c4b3a0e715bf6d70d/.qsp-work/v5/STRATEGY.md#待确认的调整)。

本人选择 A，认可[更新后的 Strategy 小结](https://github.com/ddqqbb/qsp/blob/3322ad2de2063787b9d85c7543751fecb9fbbb2b/.qsp-work/v5/STRATEGY.md#模块小结)，当时授权继续 Trading 整体业务梳理。并发与异常组合仍待验证。提交小结时复核 A `39f29d3` 的共同入口和六份有效模块记录、B `466b15a` 的 Account（Blob `3b16e2da57ee5e68cc1c1c50c80c0c613573765f`）。两项校验不增加私有余额读取。当时 Account 由 B 独写。最新分工及停点见[共同入口](../ROLLING-CHECKPOINT.md#进度与分工)。

<details>
<summary>跨模块核查与工程待验</summary>

- **Market、Backtest、Shadow**　[买入][buy]、[正式输入][eval]、[行情需求][source]、[首根与固定输入][input]、[回测数据][dataset]、[预览][task]、[历史执行][bt]、[实时模拟][sh]和[联合验收][verify]仍有不取起点前历史的旧限制。正式编制时分开行情可用范围与运行起点。首根前段按 Market 已确认方向，EMA 按[本次决议](#ema-初始化)确定独立计算起点。验证偏移、形成值、固定版本、更正与重建、断线、无未来数据及三种时钟。
- **Portfolio 与 Trading**　联核[旧仓影响读取][pf]、[锁定与解锁][lock]、[管理历史][manage]、初绑及晚到成交。清除仅供旧仓改绑的选择、试算和阶段切换，保留原归属、卖出依据、已入追踪的历史、旧订单和阶段变化证据。人工锁后重置追踪与现行“解锁不重置”按 V5 已确认范围统一。验证解锁先后、占用、部分成交、尾量与原止损价适用性。
- **Account 与 Trading**　普通轮及预览不取私有余额。真实动作准备按实际依赖取证，接纳及发送复核。核对成交、实扣 BNB 秒线历史折算、成本缺证与更正对临界卖出判断的影响。交易事实、费用和实际执行责任仍由对应模块核实。
- **记录与恢复**　联核删除确认、预填后源或快照已删、源改删与固定配置竞争、换策版本变化、原操作结果未知、控制与正式轮并发、日志断线和分运行隔离。通知与刷新按 Market 已认可范围。运行历史清理按所属模块资格，保必要责任，不因删源级联。保留[开发待验][open]、原专项风险、回测集中增量审核与实盘启用门槛。未改正式手册，未做独立审核或工程验证。

</details>

[回到功能表](#策略工作记录) · [正式手册中的策略目录][all]

[all]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/README.md#functions
[del]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONFIG.md#st-05
[copy]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONFIG.md#st-09
[preview]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/APPLICATION.md#st-12
[ema]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-25
[signal]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-30
[buy]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md
[eval]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/EVALUATION.md#st-47
[input]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/market/INPUT.md#mk-16
[verify]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#verify-strategy-signals
[open]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#open-items
[baseline]: https://github.com/ddqqbb/qsp/tree/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy
[list]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONFIG.md#st-01
[apply]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/APPLICATION.md#st-11
[control]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONTROL.md#st-18
[profit]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/TAKE-PROFIT.md#st-38
[stop]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/STOP-LOSS.md#st-42
[round]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/EVALUATION.md#st-46
[history]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/HISTORY.md#st-52
[source]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/market/SOURCE.md#mk-10
[dataset]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/backtest/DATASET.md#bt-06
[task]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/backtest/TASK.md#bt-11
[bt]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/backtest/EXECUTION.md#bt-17
[sh]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/shadow/EXECUTION.md#sh-08
[pf]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/DECISION-INPUT.md#pf-34
[lock]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/POSITION.md#pf-16
[manage]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONTROL.md#share-management-evidence
[repeat]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-27
[bucket]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-33
[pause]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONTROL.md#st-20
[trigger]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/STOP-LOSS.md#st-44
[amount]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/TAKE-PROFIT.md#thresholds
[trail]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/TAKE-PROFIT.md#st-39
[limit]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/STOP-LOSS.md#fixed-execution
[exitcfg]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONFIG.md#exit-config
[plan]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/STOP-LOSS.md#st-42
[solve]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/DECISION-INPUT.md#pf-36
[funds]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#buy-protections
[cash]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/CAPITAL.md#pf-08
[real]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-18
[sim]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/shadow/CYCLE.md#sh-03
[taskconfirm]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/backtest/TASK.md#bt-12
[cool]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-31
[bars]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-32
[roll]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-34
[gap]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-35
[near]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/BUY.md#st-36
[facts]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/DECISION-INPUT.md#opportunity-input
[recheck]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/EVALUATION.md#opportunity-recheck
[current]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/APPLICATION.md#st-11
[directions]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONTROL.md#st-23
[takeover]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/STOP-LOSS.md#takeover-closure
[order]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/EVALUATION.md#exit-orchestration
[vbuy]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#verify-strategy-opportunity
[vprofit]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#verify-strategy-profit
[vstop]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#verify-strategy-stop
