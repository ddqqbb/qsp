# trading 功能讨论稿

## A. 模块简介

用途：把策略判断转换为可追踪的交易意图，检查最新执行条件，并协调资金、仓位、执行请求、订单和成交。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`。05C/D/E、10C/D/E、14D、15G/H 已全文读取，意图／准入、订单／成交／费用和 Paper 会话／模拟执行已提取并对照；Live 下单／通道／订单恢复与运行控制已提取，Live 风险已对应 portfolio POR-028–040，10B 账户已提取 ACC-001–013，14D/E及14B/I运行页面、15M/N、10F/12P/15S上线与共性关联已提取；第4步本组归属／重复／可讨论性见C，全局结果见[INVENTORY](../INVENTORY.md)。模块是讨论容器，不批准新架构。

全部具体功能未讨论，无已确认方案、确认依据或方案修订；功能编号只用于定位。account 负责交易所账户事实，portfolio 负责资金／仓位／PnL，strategy 负责原决定及退出计算，trading 不复制它们的权威计算。

## B. 功能树

### 意图、准入与执行准备

#### TRD-001 把可执行策略决定转换为稳定交易意图

用途：区分策略想做什么与真正进入执行流程的动作。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §1–9/58，L21–258、L1189–1200；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §91–96/231–237，L1851–1936、L3871–3934。
- 原文归属与关联：trading 消费 strategy STR-059/066 的已提交决定。
- 原文性质与限制：V1 明确 BUY → OPEN_POSITION、SELL → CLOSE_POSITION，HOLD／SKIP／NO_ACTION 不建意图；同决定、动作和目标只有一个逻辑意图，重复事件不能重复开仓。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：本点未整体确认；关联记录时间2026-10-23 20:16:08Z，[STR-020/r01](strategy.md#str-020--r01-确认记录)已确认单次最多一个新买入候选、逐仓位判断、可同次有买有卖但下单再检查；这里只承接评估输出与执行分开的边界，不批准完整意图转换／订单执行或资金限额。

- 本轮关联（2026-10-23 22:11:54Z，系统UTC记录时间）：[STR-066/r01](strategy.md#str-066--r01-确认记录)及[STR-RUNTIME-001/r02](../../DECISIONS.md#str-runtime-001--r02决策保存与交易交接)已确认买卖候选成功保存后才交对应交易流程检查，持有／跳过／无动作不发起交易；同批还确认矛盾结果不进交易、重复评估不重造机会。这里只承接交接边界，完整意图转换、消费／准入／执行与恢复方案仍未批准，候选不代表下单或成交。

- 当前关联（2026-10-24 03:46:16Z，系统UTC记录时间）：[STR-EXIT-001/r01](../../DECISIONS.md#str-exit-001--r01退出能力与收盘判断边界)已确认各退出方式及合格收盘边界，包括启用止损／持有时限后可亏损退出；仍仅形成退出候选，保存后交交易检查，不承诺设定价格或成交，不绕过限制。完整意图／准入／订单方案未获批准，本组新提出的组合与默认r02也尚未确认。

- 当前关联（2026-10-24 18:23:59Z，系统UTC记录时间）：[STR-EXIT-001/r02](../../DECISIONS.md#str-exit-001--r02退出组合默认与持有时长)已确认可选止损／时限任一达标不受主止盈条件阻拦；仍只交接已保存候选，实际准入／订单检查不被跳过，多条件命中不授权重复交易。前条组合／默认未确认是r01时点事实，现由r02补充；完整交易模块及故障恢复未获批准。

- strategy关联（2026-10-24 19:21:32Z）：[STR-RUNTIME-001/r03](../../DECISIONS.md#str-runtime-001--r03失败恢复与结果一致性)已确认计算失败不补跑旧交易、保存结果不明先核实及有限恢复，未恢复一致时暂停受影响开仓／退出判断。这里只承接上游完整保存后才交接、故障时可能暂停候选产生的边界；不批准订单重试，不自动撤单、强平或改变旧仓规则，完整trading恢复／准入／执行方案仍未批准。


#### TRD-002 保存意图来源与执行进度

用途：追踪拟开仓／平仓动作如何被接纳、拒绝、预留或执行。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §10–13/50–54，L262–345、L1046–1132。
- 原文归属与关联：trading；portfolio POR-011 保存准入后仓位身份。
- 原文性质与限制：V1 明确来源版本、模式、品种、动作与目标不可随意修改，状态与执行关联可推进。开仓最初无目标，准入后分配关联 Position；平仓必须目标明确。CHECKING 可省略，意图 SUBMITTED 不代表订单或成交已完成。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

#### TRD-003 根据当前事实形成可解释准入结果

用途：解释为什么某动作此时可执行或被拒绝，并保留当时证据。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §14–18/48–49/71–77/85，L350–457、L1003–1041、L1422–1535、L1658–1677。
- 原文归属与关联：trading 查询各模块公开事实；strategy 决定不可变。
- 原文性质与限制：V1 明确同一事实集得到确定结果，返回主原因、适用证据和检查时间；检查顺序稳定，推荐首个决定性拒绝即停止。旧结果不能永久授权，正常业务拒绝与系统失败分开；不通过解析人类消息做逻辑。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

- 风险关联：[10E](../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §141–154（L2177–2406）正式增加独立 Live 风险步骤；风险拒绝保留原 BUY 与意图原因，不延迟自动补买。计算／解释主记录 POR-038，非第二套策略规则。

#### TRD-004 检查新开仓的行情、账户、版本和资金条件

用途：只让满足当下开仓条件的意图继续执行准备。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §19/22–23/27–35/68，L461–479、L520–551、L614–779、L1377–1391。
- 原文归属与关联：trading；market MKT-017、portfolio POR-002/003/017、strategy STR-008，account ACC-012按动作给出完整就绪。
- 原文性质与限制：V1 明确新 Live BUY 要求行情与账户／对账就绪、启用品种和可开仓版本，并检查资金与活动仓位上限。退役版本不能新开仓，默认金额和上限可配置；真正占用在 TRD-009 原子提交。示例 DISCONNECTED/BACKFILLING 等不得当作新增 MarketReadiness 枚举。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：本点未整体确认；关联记录时间2026-10-23 19:50:38Z，[STR-009/r01](strategy.md#str-009--r01-确认记录)第05项已采用当次判断保持原版而下单仍须检查；这不准许退役版新开仓，也不整体批准本点资金／账户／风险准入方案。

- 风险上限：[10E](../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §38–74（L766–1262）明确 Live 活动仓位上限来自 ACTIVE risk policy；整体资金、待入场、品种与每日活动限制主记录 POR-030–032，pending 风险纳入投影。
- 10A关联：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §13–14/85–87/124–130，L303–335、L1627–1680、L2275–2383。退役后未准入旧BUY即便来自旧缓存／进行中评估也拒绝新OPEN；旧仓退出仍合法。Champion切换可以在无资金／Market恢复期间发生，但不解除任何实际交易准入门槛。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §109–112/121–122，L2152–2217、L2325–2346。旧BUY在退役后未准入则拒绝；无资金／行情恢复不妨碍治理切换，但新BUY仍受实际准入限制。

#### TRD-005 核验指定仓位的退出资格

用途：确保卖出对应自己的一个真实仓位和可卖数量。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §28/36–40/47，L636–650、L783–872、L981–999；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §110–112，L2181–2220。
- 原文归属与关联：trading；portfolio POR-011/013/016/018，strategy STR-010/020。
- 原文性质与限制：V1 明确检查资金范围、品种、原版本、状态和剩余量；OPEN／DEEP_HOLD 可评估，PENDING_EXIT 不重复退出，终态不可卖。旧版本退出不要求仍是当前 Champion。默认意图关闭全部剩余仓位，部分成交不等于默认主动部分止盈策略。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：本点未整体确认；关联记录时间2026-10-23 19:50:38Z，[STR-010/r01](strategy.md#str-010--r01-确认记录)第07项已采用多代旧仓按开仓版本退出、不自动迁仓或强平；实际退出资格与失败方案未整体批准，既有STR-STATE-001仍有效。

#### TRD-006 在退化或对账中按明确条件处理减仓退出

用途：行情恢复或部分事实退化时继续管理风险，同时避免猜测可卖数量。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §20–24，L483–573；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §109，L2151–2177。
- 原文归属与关联：trading 退出安全策略；account 事实与 portfolio 仓位。
- 原文性质与限制：V1 明确区分增加敞口与减少敞口，不能简单用 Market 非 READY 禁掉全部退出。足够可信的目标数量、账户持仓和执行规则仍是条件；10B/C/D/E 已补核，15M/N与TRD-050/059已补最终动作许可，不能自行放行。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

- 风险关联：[10E](../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §9–13/136–137（L301–397、L2095–2111）明确超敞口／亏损或风险快照非 READY 本身不禁止减仓；10C/D、账户可信性及目标仓位规则仍须通过，不是无条件 SELL 许可。

- 账户退出条件：[10B](../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §130–144（L2304–2547）已补核 ACC-012：可信可卖目标、无待退出歧义、新鲜账户、足额 free base、交易所许可、可用执行／规则及无影响目标的 CRITICAL finding；仍遵守 TRD-050，不能用“降低风险”绕过隔离／全停。

#### TRD-007 区分实盘开关与各模拟模式执行许可

用途：默认防止未经启用的真实交易，同时保留独立模拟运行。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §25–26/69–70/104，L577–610、L1396–1418、L1976–1987；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §105/301–304，L2047–2079、L4817–4879。
- 原文归属与关联：trading 实盘控制入口；运行安全见 TRD-049–058，风控主记录 POR-028–040。
- 原文性质与限制：V1 明确早期 Live 开关默认 false，禁用时真实 BUY／SELL 均不提交；Paper／Backtest／Shadow／Experiment 不被真实 Live 开关阻止。能力未就绪不能用生产 AlwaysReady 代替。05C 的 kill switch 是后续专项线索，10D 已明确正式能力见 TRD-051；退化退出不等于绕过 Live 开关。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §368–373（L4906–4994）另有执行适配器开关默认 false，真实动作同时要求两开关、控制、就绪、准入和发送前复检；环境与凭据绑定不匹配阻断。不是只凭一个全局开关放行。

#### TRD-008 按有来源的交易规则规范化并检查执行参数

用途：在提交前得到实际可下单数量和价格，并解释门槛拒绝。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §41–47/81–84，L876–999、L1591–1654。
- 原文归属与关联：trading／执行适配器，strategy 不处理交易所精度；portfolio 保留真实尾量。
- 原文性质与限制：V1 明确中性 SymbolTradingRules，保留来源／加载时间或修订；数量按 stepSize 规范化，按订单类型和 side 处理价格，再验 minQty／maxQty／minNotional 等。规则缺失不猜精度；规范后不可卖仍保留真实剩余量，金融值不能用浮点。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §39–42/183–186/227–229（L765–821、L2883–2924、L3495–3535）要求 Live 在 SUBMITTING 前按最新规则重检／规范，保留原值、规范值、修订和原因；超出政策允许变化须拒绝，进入可能发送阶段后经济参数不再改。Paper 固定规则引用见 TRD-028，两种环境语义不混用。

#### TRD-009 原子提交开仓准入

用途：并发买入时一起取得资金、仓位名额和执行准备身份。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §31–35/59–61/63，L685–779、L1205–1267、L1287–1302；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §47–57/117，L1184–1350、L2281–2301。
- 原文归属与关联：trading 编排，portfolio POR-004/005/017 拥有资金与仓位事实。
- 原文性质与限制：V1 明确最终重检、预留、PENDING_ENTRY、意图推进和 ExecutionRequest 协调；15G 明确同一短事务且不做网络调用。05C 允许不能同事务时显式补偿／幂等恢复，不能默留孤儿冻结；原文实现强度差异保留，本轮不选择事务架构。重复准入只产生一组结果。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

- 风险准入：[10E](../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §75–86/245–253（L1267–1432、L3588–3737）加入 POR-033 风险预算预留，和实际资金／PENDING_ENTRY／请求关联一致成功，失败无半成品，短事务不跨网络；preview 不授权。10E 推荐同一事务与原 15G 要求并列，不擅自选新事务架构。
- 10A关联：[10A](../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §128–130，L2336–2383。TradeAdmission已commit的旧版本Entry不因随后retirement自动撤销，执行／恢复继续走原事实与幂等规则；尚未准入的旧BUY按TRD-004拒绝，不能把两个时间边界混为“全部取消”。
- 15L关联：[15L](../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §112–117，L2197–2279。已commit准入的订单继续原execution/recovery；晋升不自动取消、释放reservation或重写仓位来源。

#### TRD-010 原子提交单仓退出准入

用途：避免两个退出流程同时卖同一仓位。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §55–63，L1136–1302；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §117–119，L2281–2320。
- 原文归属与关联：trading 编排；portfolio POR-013/020 保护状态与数量。
- 原文性质与限制：V1 明确最新事实检查后原子进入 PENDING_EXIT 并建立执行请求，不需新的买入资金预留；并发重复返回已退出中，不生成第二个 SELL。退出失败交 Order／Execution recovery，不能伪造新的策略决定。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

#### TRD-011 保留拒绝意图并避免延迟补买旧机会

用途：资金不足或市场恢复后仍能研究错失机会，而不自动执行过期信号。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §54–57/76–80/103，L1119–1185、L1507–1587、L1958–1972。
- 原文归属与关联：trading 保存拒绝，research 可读取原因，strategy 保留原决定。
- 原文性质与限制：V1 明确拒绝不丢失、不改写 BUY；默认拒绝的 BUY 不自动排队等待资金或恢复后补买，新边沿／新决定才建立新机会。模式差异可追踪；受控订单恢复与此不同，见 TRD-021/022，Live 细则已补核于上述主记录。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

#### TRD-012 建立带稳定外部身份的执行请求

用途：把已获准动作交给对应执行方式，并让超时或重试仍指向同一逻辑订单。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §64–69，L1306–1404；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §120–130/331，L2324–2450、L5181–5192。
- 原文归属与关联：trading；Paper 实现见 TRD-025–039，Live见TRD-040–059、Backtest见BKT-007/017、Shadow见SHD-004/010；订单事实见 TRD-015–024。
- 原文性质与限制：V1 明确请求身份、模式、BUY／SELL side、请求值与规范值分开，MARKET／LIMIT 建模；同请求稳定 clientOrderId，超时不换新 ID。外部副作用前持久化请求／订单身份。05D §7–9（L173–231）明确由稳定请求身份派生 clientOrderId，交易所长度／字符约束由 Live Adapter 校验；10C 格式建议见下述关联，不能把后台 Job 当执行权威。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §17–21（L422–497）要求稳定持久、命名空间唯一、适配当前长度字符限制的非秘密身份，格式只是建议；不能编码账户 ID／credentialRef／密钥。原文要求上线前查官方兼容性，本轮只核历史原文，未验证当前 Binance API。

- 12C 灾备关联：[12C](../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §157–160，L2321–2367。clientOrderId 须跨数据库还原抗碰撞，不能只用可回退的 DB sequence；UUID/ULID 类是建议，仍须交易所长度约束。恢复点后 ExecutionRequest 丢失须先对账，不能借生成新 ID 重发。

#### TRD-013 提交后通知执行并防止重复经济动作

用途：事件重复或进程恢复时，已接纳意图仍只有一条逻辑执行链。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §58–63/86–88，L1189–1302、L1682–1720；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §307–314，L4891–4974。
- 原文归属与关联：trading 执行准备正确性；portfolio POR-005/020 管资金／仓位效果。
- 原文性质与限制：V1 明确持久事实提交后才可消费事件，至少一次投递下消费幂等；数据库权威、缓存可重建。重复 ExecutionRequested 不造双订单。金融变更一致性已有 portfolio 主记录，订单／Fill 幂等见 TRD-015/018。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

#### TRD-014 查询意图、拒绝和执行准备的来源链

用途：从策略决定或仓位找到执行进度、模式、拒绝原因和后续请求。

- V1 来源：[05C](../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) §78–80/89–92，L1540–1587、L1724–1798；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §245–249/315–328，L4046–4124、L4979–5162。
- 原文归属与关联：trading 提供只读查询；COMMON-REVIEW COM-036–038 展示。
- 原文性质与限制：V1 明确按动作、状态、原因、品种、版本、模式、时间和关联对象查询，历史有界分页。拒绝后没有订单是正常结果；GET 不产生预留、订单、成交或交易所动作。来源链与财务值来自各模块，不由页面重建。
- 证据：本点来源及Live／模拟／共性必要关联已核；具体差异见C。讨论：未讨论。

### 订单、成交与费用

#### TRD-015 追踪稳定订单身份与合法生命周期

用途：区分本地订单、客户端幂等身份和交易所确认，以及提交、部分成交和最终状态。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §5–19/66，L126–439、L1308–1323。
- 原文归属与关联：TRD-012 的请求映射，portfolio 仓位身份独立。
- 原文性质与限制：V1 明确一个 ExecutionRequest 最多一逻辑 Order，clientOrderId 重试稳定，exchangeOrderId 可暂缺且按账户／交易所范围解释。支持 CREATED/SUBMITTING/SUBMITTED、部分／全部成交、取消中／取消、拒绝、到期、失败与 UNKNOWN；未知不等于失败，FAILED 需确认无潜在活动订单。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。

#### TRD-016 以可恢复提交过程接入不同执行方式

用途：先保留可追踪请求身份，再接收执行确认与后续成交。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §41–44/52–56/83–88，L825–900、L1034–1113、L1620–1712。
- 原文归属与关联：trading orchestration；Paper／Live／回测／Shadow 专项。
- 原文性质与限制：V1 明确提交前持久化 Order/clientOrderId 和 SUBMITTING；外部调用不锁在长数据库事务中。一次调用 ACK/REJECT/UNKNOWN 不必返回最终 Fill，后续状态异步处理。各模式产生同形事实、明确真实／模拟来源；不能按配置模拟费率覆盖 Live 实际费用。15G 旧 M4 仅建本地准备，不等于取消后续执行能力。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §8–16/22–25/46–51/65–82/153–159/210–211/230–231（L290–417、L502–565、L874–974、L1167–1450、L2465–2570、L3253–3273、L3539–3565）明确 ACCEPTED/REJECTED/AMBIGUOUS 是调用结果，AMBIGUOUS 映射订单 UNKNOWN，不新增订单枚举。发送可能发生而无法证明未建单时一律不当拒绝；重复 clientOrderId 转查询。DB 协调一个活动执行者，先短事务持久身份和 SUBMITTING；V1 自动 placement 仅一次，连明确发送前失败也不自动再下单。提交尝试追加审计，与查询恢复尝试分开；请求 COMPLETED 不等于订单 FILLED。

- 持久任务关联：[12H](../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §44–46/165–171/220–222/344/425（L961–1001、L2551–2642、L3275–3307、L4701–4703、L5556–5631）确认 submit／cancel dispatch 不通用重试或人工 requeue，补漏只补既有请求的 job、不创建第二个订单，崩溃或模糊结果转领域恢复；即使 pre-send failure 也不由 scheduler 创建第二次自动 placement。队列持久／重启规则主记录 COM-085/086/093，不重复交易执行规则。

#### TRD-017 接纳重复、延迟和乱序执行更新

用途：成交早到或状态晚到时仍恢复正确订单与成交事实。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §43–49，L862–996；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §141–145/174–175，L2601–2685、L3097–3132。
- 原文归属与关联：trading 接纳适配后事实；portfolio POR-020 只按有效 Fill 更新。
- 原文性质与限制：V1 明确记录交易所时间／可用序列，合法状态推进保护终态，旧 PARTIALLY_FILLED 不回退 FILLED。Fill 先于 Ack 仍通过已有本地订单／稳定身份关联，不能丢失；ACK 不增仓，FILLED 缺明细转 TRD-022 补查。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §83–105/131–135/200–217/233–238/366–367（L1455–1775、L2142–2211、L3099–3354、L3587–3672、L4883–4902）要求私有事件先持久 inbox 后幂等应用，去密钥并留可追溯指纹／连接代次；旧事件可能带新 Fill，先接纳唯一真实成交再推进单调状态。未知可选字段不使流崩溃，未知关键状态／缺关键字段／毒事件／处理积压降级并对账，不无限阻塞。余额事件交 account，不凭余额差造 Fill／改 Portfolio；STP prevented quantity 无成交不造 Fill。inbox／方法／字段只是此能力的支撑，不独立拆号。
- 12M时间关联：[12M](../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §27–30/35–43/107–114/197–198，L630–677、L730–861、L1713–1808、L2858–2887。Fill与订单保留交易所发生时间及本地收到时间，延迟不天然无效；同毫秒按exchange identity/sequence稳定处理，不能以时间当去重键。过度未来Fill进入隔离／对账，不能clamp timestamp或由接收时间重造事实；Position openedAt/closedAt仍分别首entry／末exit真实Fill时间。

#### TRD-018 持久保留成交事实并只应用一次经济效果

用途：多笔或重复成交通知下准确累计数量、金额、仓位和资金。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §20–26/60–63/68–69/72–75，L443–574、L1188–1252、L1355–1381、L1413–1480；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §153/163–175，L2796–2805、L2931–3132。
- 原文归属与关联：trading 拥有不可变 Fill，portfolio POR-005/020/024 拥有经济应用。
- 原文性质与限制：V1 明确一个订单有 0..N Fill，稳定执行来源键／数据库唯一性防重；quantity、price、原费和成交时间不可静默改删。按已接受 Fill 累计，来源提供的 quoteAmount 保存校验；订单、仓位、预留、结算同事务或显式可恢复协调，事件提交后可投递，不能靠日志猜是否已应用。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §191–199（L2983–3095）明确 BINANCE_LIVE，成交事实时间与接收时间分离，quote 原值优先、必要计算注明来源；同时间成交按稳定 tradeId 排序。§193 建议 Fill 键为 exchange+symbol+tradeId，§353（L4730–4733）又提同 symbol/account 防重；账户维度与交易所 ID 实际作用域仍须结合 account 绑定和兼容性证据核明，不能把建议索引当已确认的全局唯一性。

- 旧实施补核：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §169–183（L3059–3262）再次建议 exchange＋symbol＋tradeId，但 §171 明确额外 account 维度要服从经验证的官方 ID scope；订单外部 ID 也不假设全局唯一。此处补足原文条件，尚未验证当前交易所合同，不能宣称 10B/C 唯一键差异已消失。

#### TRD-019 保留费用原资产、数量和可审计折算

用途：解释真实收取的手续费及其进入统一记账币种的价值。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §27–38/87–88，L578–788、L1678–1712。
- 原文归属与关联：trading Fee 原事实与折算，portfolio POR-023–026 统一 PnL。
- 原文性质与限制：V1 明确 quote/base/第三资产费用，折算记录来源、时间、汇率及状态，尽量对应 Fill 时点；不用今日价格改昨日结果。base 资产手续费影响真实取得／减少数量，不能忽略或双扣经济价值；SELL 费用也不假定总为 quote。准确会计政策需保留源事实并核对，不由 UI 自猜。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §34–38/104–108/257–258（L690–761、L1757–1823、L3936–3955）确认实际 commission 权威，base 费减实际取得数量，quote 费进成本，第三资产不记零；安全预估费率和 Paper/Backtest 模型不能覆盖实际费用。05D fallback 最终性问题仍未由此解决。

#### TRD-020 显式补全未就绪费用并保持结算最终性

用途：费用尚不能可靠估值时保留原事实，后补时留下可追踪修订。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §21/30–33，L468–482、L628–691；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §282–284，L4523–4565。
- 原文归属与关联：trading FeeValuation/Enrichment，portfolio POR-026 控制最终盈亏状态。
- 原文性质与限制：V1 明确 DIRECT/CONVERTED/PENDING/UNAVAILABLE；不能默改原 feeAmount、feeAsset 或成交时间。05D §33 提到“完成估值或明确 fallback policy”，05F/15G 要求必要执行及费用事实完整才最终 READY；fallback 适用范围与最终性关系仍待专项核明，未擅选兜底费率。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。

- 旧实施补核：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §31–35/174–175/189（L856–916、L3132–3155、L3336–3348）保留实际 commission 和第三资产原费，quote 换算晚到走正式 enrichment／revision；安全估计费率不能替代真实费用。它没有定义 05D fallback 的最终性条件，既有未决保留。

#### TRD-021 围绕原订单恢复未知提交结果

用途：超时或崩溃后确认交易所是否已接受，避免重复真实下单。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §15–19/50–55，L322–439、L1000–1099；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §263/267，L4247–4256、L4313–4325。
- 原文归属与关联：trading 订单恢复，account 账户对账保持独立；portfolio POR-004 保留冻结。
- 原文性质与限制：V1 明确 UNKNOWN 先按原 clientOrderId／exchangeOrderId 查询和对账，不造新身份；重启可查回已被交易所接受的订单，未知时不盲释资金。恢复查询是业务动作，不由 GET 页面加载触发；自动调度、查无订单证明与禁止自动补单已由下述 10C 关联补核。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §136–152/160–172/250–256（L2216–2461、L2574–2738、L3828–3932）明确启动先拦新开仓，扫描 SUBMITTING/UNKNOWN/CANCEL_PENDING/SUBMITTED/PARTIALLY_FILLED，查询原身份补齐事实并对账后评估恢复；stale watchdog 只查询，超时 UNKNOWN 可告警，提供 RecoverLiveOrderCommand，不能手填 FILLED/CANCELLED。BUY 未知保留资金／名额／PENDING_ENTRY，SELL 未知保留 PENDING_EXIT；资金耗尽或 Champion 变更不阻止恢复／改来源。停用不伪删已有交易所订单、不默认 cancel-all；10D 的动作关系已补核：TRD-049/050/057，禁止自动策略下单与显式受管订单紧急取消分开。

#### TRD-022 核对订单汇总、完整成交与费用

用途：交易所称已成交但本地事实不全时找出缺口，而不伪造仓位或最终利润。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §49–51/89–93，L978–1030、L1717–1794；[15G](../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) §268–270，L4329–4369。
- 原文归属与关联：trading 执行对账，portfolio POR-026 与 account 的资产对账关联。
- 原文性质与限制：V1 明确订单状态与 NOT_REQUIRED/PENDING/MATCHED/MISMATCH 分开，FILLED + PENDING 合法。比对本地 Fill 总量／quote 与权威执行记录及必要费用，缺 Fill 补取历史且幂等；多出或不被承认的 Fill 属一致性事件，不能自动删除。10C 订单异常已补核，完整账户沿ACC-005–010，12O只读核对沿COM-059/141，修复经COM-143/061回原领域。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §250–256（L3828–3932）及 [10B](../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §94–100（L1707–1821）核实：找到订单并导入权威状态，或满足明确交易所语义的有界重复查询才形成 confirmed not found；一次 not found 不够。确认无订单后按显式应用规则补偿，SELL 无 Fill 才恢复全部待退状态，已知部分 Fill 永久保留。仍不自动补单；发现 QSP 孤儿订单只记严重不一致，不合成订单／仓位来认领。10B 全文后续核对见下条。

- 完整对账关联：[10B](../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §53–56/79–105/120–129（L1032–1088、L1460–1900、L2152–2299）已核实，ACC-005–010 管编排／证据／覆盖／外部活动；导入走既有订单／Fill 管线，不形成第二套恢复或资金修正规则。

- 有界确认补核：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §114–141（L2220–2646）明确版本化 UnknownOrderConfirmationPolicy：次数、最短观察跨度、间隔、成交交叉核查／账户对账要求与 not-found 时效；证据全部满足才确认不存在。超龄仅升级告警／事故／限制，不能释放未知预留或伪造终态；确认不存在也不自动补下原意图。

- 12C 灾备关联：[12C](../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §130–156，L1958–2320。本地缺失事实的灾后发现／来源记录主归 ACC-014，仓位来源主归 POR-041；与普通 10B 不自动认领的适用差异保留，不在本点复制第二套导入／补单规则。

#### TRD-023 按明确拒绝或取消结果恢复资金与仓位

用途：订单未完成时正确释放未用预留，并保留已成交数量。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §57–61，L1118–1217。
- 原文归属与关联：trading 订单编排；portfolio POR-004/012/013 执行对应变更。
- 原文性质与限制：V1 明确取消请求与确认分离；CANCEL_PENDING 不当作已取消。买入部分成交后取消只释未用资金，已有仓位保留；卖出部分成交取消后剩余仓位恢复原可管理状态。拒绝无 Fill 才取消待开仓，退出拒绝恢复持仓，全部幂等。10C 的取消能力已在下述关联核实，界面仍按后端状态和安全政策判断，文档提取不等于用户批准按钮。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §110–120/143（L1840–1990、L2324–2332）明确 CancelLiveOrder 能力：可取消已提交／部分成交及已证实存在的可恢复订单，UNKNOWN 默认先查，例外必须确切身份与显式安全政策；发送前持久 CANCEL_PENDING。取消接受也按最终订单及真实 Fill 确认；超时继续查询，已成交转 FILLED 而非 FAILED。V1 无 MARKET 按时自动取消，人工操作不等于 StrategyDecision 或直接平仓。

- 取消再次请求补核：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §195–210（L3420–3629）每次取消都需按 CANCEL_MANAGED_ORDER 的当前动作许可和最终 Guard 核对；模糊结果先查，证实仍 OPEN 后仅可由人或显式受管取消恢复流程重新请求，每次重新守卫与审计，不能用通用任务重试暗中重发。

#### TRD-024 查询订单、成交和费用并贯通审计来源

用途：从订单、仓位或意图查到请求值、实际成交、费用及执行来源。

- V1 来源：[05D](../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) §39–40/71–83/94–98，L792–821、L1398–1632、L1799–1907。
- 原文归属与关联：trading 只读事实；COMMON-REVIEW COM-039/040 与现有 COM-038 因果链。
- 原文性质与限制：V1 明确按稳定 ID、品种、side、状态、模式、版本、仓位、feeAsset 和时间等适用条件有界分页；区别成交事实时间与接收／处理时间。原费与折算来源可查，模拟成交不可冒充交易所事实；脱敏结构化错误／日志，指标不按订单 ID 无限扩张。
- 证据：05D/15G与Live、模拟、恢复必要关联已核；具体差异见C。讨论：未讨论。
- Live 关联补核：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §49–51/145–149/207–220/259–269（L912–974、L2349–2426、L3200–3399、L3962–4146）补核可查提交／恢复尝试、未决订单、原查询证据、最新交易所观察及对账链；私有原始事件可有限保留，但关键事实指纹持续可追溯且去密钥。低基数诊断与告警主关联 COM-046。

### Paper 会话与模拟执行

#### TRD-025 创建绑定固定策略与虚拟资金的 Paper 会话

用途：把一次实时模拟观察放在独立、可追踪的运行范围内。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §56–58/73–83，L1058–1100、L1359–1539；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §42–63/229–243，L1001–1302、L3532–3743。
- 原文归属与关联：trading 会话；portfolio POR-001、strategy STR-006/009/050。
- 原文性质与限制：V1 明确绑定固定冻结版本、策略快照、独立虚拟 Portfolio、执行模型和 runScope；各会话及 Live 的资金、仓位、信号、订单、盈亏隔离，可共享行情事实。15H 明确创建专属 Portfolio；候选或 Champion 等允许 Paper 的冻结版本均可，不要求必须 Champion，DRAFT 默认仅限明确开发／测试。VirtualAccountReadiness 只适配模拟，不伪造交易所账户。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。

#### TRD-026 验证并启动 Paper 会话

用途：在策略、资金、执行模型和行情范围有效时开始接收新的行情事件。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §76–77，L1417–1443；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §45–53/246–249，L1047–1163、L3777–3813。
- 原文归属与关联：trading 会话命令；STR-052/053 与 market 就绪。
- 原文性质与限制：V1 明确 CREATED→RUNNING 前验证冻结策略及配置、指标与信号、Paper 资金归属、模型、行情配置与 runScope。启动不因当前绿色自动买入，首次观察只建基线。对外创建／启动命令需幂等和修订保护，重复启动不新建资金范围；15H/14D有会话查询及后端生命周期能力，但未给完整启停表单契约；界面范围仍见COM-043，不自动添加按钮。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。

#### TRD-027 停止或标记失败并保留 Paper 历史

用途：结束模拟推进后仍可查证已有仓位和运行结果。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §78–79，L1448–1474；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §48–51/259–267，L1078–1127、L3939–4056。
- 原文归属与关联：trading 生命周期；TRD-034 负责已准入订单恢复。
- 原文性质与限制：05E 明确停止新 entry、不自动强平并要求显式定义剩余处理；15H §261 正式明确 STOPPED 停止所有新的策略评估／执行，持仓保留但不继续自动管理。FAILED 保留事实且不接新决定；两者均须收敛已准入本地执行。15H 明确不提供 Resume／删除／清空旧资金重用；重新开始建新会话。不是应用重启恢复 RUNNING 的同一概念。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。

#### TRD-028 冻结并验证模拟执行假设

用途：解释每次模拟使用了哪套费用、滑点、成交和交易规则。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §15–16/67–72，L326–357、L1255–1354；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §21–41/270–273，L668–996、L4090–4133。
- 原文归属与关联：trading ExecutionModel；STR-006 策略配置另有主记录。
- 原文性质与限制：V1 明确独立模型版本、完全解析后的配置快照与规范哈希；非法费率／滑点和未知策略创建时拒绝，不运行时偷偷修正。15H 明确新配置建新快照及会话，不热改；请求绑定规则快照／修订，不用最新规则悄改旧请求。规则变更后按原请求执行还是显式 stale 拒绝尚需固定政策，原文推荐不以新规则重算已规范数量。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §7–9/81–83，L170–226、L1395–1440。Backtest 同样冻结 modelVersion／configHash，费用／滑点／时点／Fill policy 启动前校验，变化新快照及新 run；公共模拟配置主记录仍在此，BKT-012 另记历史交易规则假设。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §110–115/125–127/188–190，L2242–2377、L2573–2621、L3734–3784。SHADOW_EXECUTION_V1同样冻结模型与规则；Campaign内不热切rules revision，发现不一致应结束／失败并新活动，不能把Paper尚未统一的stale政策直接等同Shadow。

#### TRD-029 冻结无未来数据的成交价格与业务时间依据

用途：让同一决定不因异步排队延迟而换用后来的价格。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §9–14/18/54–55，L217–322、L374–391、L1022–1053；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §64–73/268–269，L1307–1481、L4060–4085。
- 原文归属与关联：trading 价格依据；market 已接受 closed 事实，STR-017/027。
- 原文性质与限制：05E 推荐触发 closed close，15H 明确使用确切触发行情及其修订，拒绝缺失、错品种、非正价、晚于评估时点或不支持类型；不读取异步执行时的 latest 或下一根 Kline。模拟成交时间政策固定，15H §268 明确市场／事件时间，与 QspClock 处理时间分开；§72 曾允许旧实现另记 processing policy，该差异保留，不虚构已有实现。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §10–15/47–48/63/74–76，L227–319、L844–871、L1103–1120、L1289–1341。Backtest 明确 SAME_EVENT_CLOSE：决策只见已闭合 N，用 N.close 作参考，在同一回放事件成交；executedAt=N.closeTime，receivedAt=ReplayClock，不能因处理延迟使用 N+1，也不能回看 N.high/low 选择有利成交。无决策／网络延迟或 spread 的真实性承诺。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §103–109/114–115/134/143–145，L2102–2241、L2328–2377、L2743–2761、L2896–2949。CURRENT_CLOSED_BAR_CLOSE：所有成员同sequence使用同一个已接受close及时点／修订／来源，不能各查latest ticker或下一bar；Fill.executedAt=closeTime，处理延迟只诊断，不承诺真实下单可在该价成交。

#### TRD-030 以标准成交事实完成全量模拟成交

用途：在统一交易链中观察一次合格模拟订单如何形成仓位和结算。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §17–20/43–53/59–66，L361–423、L821–1018、L1104–1251；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §24–25/100–148，L713–744、L1836–2443。
- 原文归属与关联：trading；TRD-015–018、POR-020/023–026、STR-069–071 为标准事实和经济主记录。
- 原文性质与限制：05E 推荐、15H 明确正常 MARKET 使用 FULL_FILL，一次产生完整可执行量的标准 Fill，来源 PAPER_SIMULATOR；不伪造 Binance 标识或绕过准入直接改资金。只接受 PAPER，缺 Live gateway 不能回退 Paper，不访问私有交易接口／Live 凭据。全量模拟不删除公共领域的部分成交／UNKNOWN 能力；随机失败和 FORCE_REJECT 仅测试政策，不作为用户运行默认。LIMIT 完整模拟语义为 15H §80 的未来线索。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §1–6/30–32/41–51/70–72/84–95，L23–169、L576–628、L738–916、L1223–1272、L1441–1640。Backtest 复用同一交易／资金／PnL 链，标准 MARKET FULL_FILL，一订单一 Fill，明确 BACKTEST_SIMULATOR 模拟来源；只接受 BACKTEST，不碰 Live balance／凭据／资金。领域仍支持部分成交；不支持 LIMIT 则明确拒绝，不能默转 MARKET。运行内同步落账及业务键保证 crash/retry 不重复经济效果，06C 已核终态不原地 resume，重跑见 BKT-021；执行幂等与运行恢复分开。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §101–102/128–142/158–169，L2068–2101、L2622–2895、L3190–3379。Shadow只接受SHADOW且无私有交易依赖，MARKET_ONLY/FULL_FILL，一成功标准Order一Fill，source=SHADOW且无交易所ID；复用仓位／PnL，不建平行实体。拒绝恢复预留／仓位，重复请求不重复成交，活动恢复见SHD-010。

#### TRD-031 按配置生成可解释的模拟手续费

用途：知道模拟交易扣除了多少费用及其与真实交易所费用的区别。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §22–26，L448–537；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §27–28/81–85，L770–796、L1566–1626。
- 原文归属与关联：trading 模拟模型；TRD-019 原始费用结构与 portfolio 统一结算。
- 原文性质与限制：V1 明确可配置 feeRate，05E 推荐、15H 明确 quote 币费用，金额为成交 quote × feeRate，DIRECT 估值并保留费率与快照来源。零费率合法，所有费用明确模拟；不覆盖 Live 的实际费率／资产，不另算 Paper PnL。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §22–29/46/80，L452–575、L834–843、L1383–1394。Backtest 同样 FIXED_RATE quote 费、0.001=0.1%，配置且冻结，不能硬编码“当前 Binance 费率”；费用标 SIMULATED，净额统一复用 05F。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §118–120/135/203–205，L2413–2461、L2762–2775、L3996–4039。Shadow固定quote费率，零可用且不能负数，费来自模拟grossQuote×rate，SELL fee不得超gross proceeds，精度／舍入显式；费用不覆盖Live，不另造PnL公式。

#### TRD-032 按固定滑点假设模拟买卖成交价格

用途：比较明确的交易摩擦假设对模拟结果的影响。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §27–32，L541–630；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §29/74–80，L800–811、L1486–1562。
- 原文归属与关联：trading 模拟模型；TRD-008 复用精度／规范化规则。
- 原文性质与限制：V1 明确可配置非负滑点及安全上限，零合法；BUY 参考价×(1+滑点)，SELL ×(1−滑点)，价格须为正。固定滑点不代表真实盘口、价差、冲击或延迟；保留模型假设，不以负滑点暗示价格改善。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §16–19/64–66/77–79，L320–407、L1121–1178、L1342–1382。Backtest 同样先按 side 应用固定滑点再求数量，允许零且必须显式声明；拒绝导致 SELL 非正价的值。原文建议不因客户端订单 tickSize 就机械舍入 MARKET Fill 价格；交易数量／notional 仍遵守共享规则，保留模型和原始／规范后价格证据。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §116–117/204–206，L2378–2412、L4012–4058。Shadow固定非负滑点，BUY向上／SELL向下按tick保守舍入，非正价拒绝。与06B §64建议不因订单tick机械舍入MARKET Fill的模型假设不同；各模式保留版本与依据，尚未裁决统一算法。
- 15K关联：[15K](../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §79–101，L1349–1606。§89再次要求Shadow BUY不利向上／SELL不利向下舍入，未消除06B MARKET价格假设差异；模型保持模式与版本标签，费用／预算／规则主点TRD-028–033已对照本段。

#### TRD-033 按含费预算推导可执行数量并保护预留

用途：使买入模拟滑点与费用不会把实际支出推高到预留之外。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §33–42，L634–817；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §86–99/274–283，L1631–1831、L4138–4251。
- 原文归属与关联：trading 模拟数量；TRD-008/009、POR-004/005。
- 原文性质与限制：15H 正式采用 05E 推荐：requestedQuoteAmount 是含费总预算，先除以 (1+feeRate)，再按模拟成交价计算数量并用共享规则规范，最后重验 Fill+Fee≤预留，释放未用部分；不得生成零数量 Fill。SELL 用目标可卖剩余数量、费用扣 proceeds；quote 费不另扣 base 数量。准入预先可见同一费用／滑点假设。要求 exchange rules 时缺规则拒绝，非强制 fixture 不伪装真实规则。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §20–26/38–40/64–69，L408–533、L696–737、L1121–1222。Backtest 同样含费总预算除以(1+feeRate)、除以滑点后价格、stepSize 向下规范，再验 minQty/minNotional；Fill+Fee 不超过预留，释放余款。SELL 以权威可卖剩余量为准；dust 不强记零，实际 remainingQuantity=0 才 CLOSED。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §121–127/167–168/201–205，L2462–2621、L3327–3364、L3966–4039。Shadow总含费预算先除(1+费率)再除滑点后价，数量step向下且重验filters、总debit≤reserve，余款释放；SELL权威剩余量、dust不fake Fill或CLOSED，已知无成交恢复OPEN/DEEP_HOLD。

#### TRD-034 恢复中断的 Paper 执行及运行会话

用途：进程崩溃后沿原请求继续，并让已记录成交只产生一次经济效果。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §48–53/61/101，L915–1018、L1152–1172、L1847–1865；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §149–164/262–264，L2449–2647、L4012–4036。
- 原文归属与关联：trading 本地模拟恢复；TRD-013/018、POR-020，STR-053/054。
- 原文性质与限制：V1 明确扫描适用 CREATED/SUBMITTING，用原请求／订单／clientOrderId 和确定 Fill 键恢复，不重预留／重建仓位／重复结算。STOPPED/FAILED 也收敛已准入订单但不接受新决定。应用重启可恢复 RUNNING，先复核行情就绪与订阅，历史行情不重新触发买入；这不是为 STOPPED 提供 Resume。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。

#### TRD-035 查询 Paper 会话并解释历史模拟结果

用途：按会话追查策略、模型和行情依据，查看资金及每笔模拟执行。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §84–89/105，L1543–1649、L1996–1998；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §165–178/230–245/252–258/287–291，L2651–2843、L3547–3772、L3865–3935、L4292–4333。
- 原文归属与关联：trading 只读会话；标准订单／资金查询及 COM-043 展示。
- 原文性质与限制：V1 明确会话列表／详情／状态、绑定快照、资金、仓位、订单、成交和交易记录查询；复用标准事实并按模式／会话过滤，GET 无执行副作用。历史解释使用绑定快照而非当前配置，保留 RuntimeRevision、行情、费用／滑点与整条因果链，启停和模型创建可追踪。Paper 盈利不自动等于验证批准、晋升或 Live 就绪；多人 RBAC 线索按 DIR-001 排除。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。

#### TRD-036 未来扩展更复杂的模拟成交模型

用途：研究部分成交和流动性假设对模拟执行的影响。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §4/21/53，L113–135、L427–444、L1002–1018；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §26/33/80/213–214，L749–766、L857–868、L1558–1562、L3328–3348。
- 原文归属与关联：trading 模拟模型；历史回放06B与Shadow 09A已核；具体各模式边界见本点关联。
- 原文性质与限制：原文未来线索，包括固定比例、成交量约束、概率与订单簿模型、完整 LIMIT 语义；微观延迟、冲击、排队等不属于当前模型。扩展须新版本／快照；随机模型有显式种子。同属模拟保真度功能组，不把每个算法名字或私有方法另建用户功能。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §4/32–33/53–55/71–74，L114–132、L609–642、L929–986、L1243–1301。06B 的未来成交量参与率／随机滑点／概率或延迟及 LIMIT 仍属本点扩展线索，不能从 OHLC 假装知道高低价先后或排队路径；LIMIT 需 touch、gap、时点、bar path、volume 正式模型。若随机则 seed 随快照固定，比较经济序列不比较 UUID。此核对没有批准未来模型去留。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §4/112–113/128–129，L175–206、L2278–2327、L2622–2659。Shadow当前排除随机拒绝／随机滑点、盘口／流动性／部分成交／LIMIT；未来随机模型须显式种子与新版本，仍是共享未来模型候选，不按影子另建重复点。
- 15A旧实施对照：[15A](../../V1.0/QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md) §11/54，L851–936、L2587–2597。M5概览仍复用统一交易/资金与Paper gateway，但M5-W03列“Paper partial fills / fees”；05E及更专门15H当前全量模拟成交、复杂partial为扩展，15A任务名未说明如何改该边界。作为原文差异留存，不因实施任务列表自动升级部分成交为当前Paper要求；真实Live partial也不等Paper已支持。

#### TRD-037 未来模拟不同收费资产与费率政策

用途：比较 base／第三资产收费和 maker/taker 等费用假设。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §25，L506–517；[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §283，L4245–4251。
- 原文归属与关联：trading 模拟模型；TRD-019 的真实费用支持不能因 Paper 简化被删除。
- 原文性质与限制：原文明确未来能力，含 base 费用、BNB 折扣、maker/taker 和分层收费；base 费用的数量语义需另核，不能套当前 quote 费算法。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。

#### TRD-038 未来选择其他模拟价格基准

用途：研究下一根开盘、中间价、买卖报价或订单簿基准。

- V1 来源：[05E](../../V1.0/QSP-05E-Paper-Execution-v1.0.md) §13，L286–304。
- 原文归属与关联：trading 价格政策；backtest 06A/B与Shadow 09A已核，保留各自模型命名。
- 原文性质与限制：原文未来扩展，任何新增政策须明确可用时间和新快照／运行边界，不静默改既有 Paper Run；未来 NEXT_KLINE_OPEN 不等于允许当前 closed 策略使用未来数据。
- 06B 关联核对：[06B](../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §12–13，L262–291。Backtest 的未来 NEXT_BAR_OPEN 是新模型，不能静默替换 SAME_EVENT_CLOSE；06A/B与09A已核回放／观察语义，见本点下方关联。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。
- 09A关联：[09A](../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §108–109，L2199–2241。Shadow明确未来NEXT_MARKET_TICK/NEXT_BAR_OPEN_OBSERVED需要新版模型与事件契约；当前不能悄悄替换CURRENT_CLOSED_BAR_CLOSE。

#### TRD-039 未来只停止开仓并继续退出管理

用途：区分完全停止模拟与逐步退出已有虚拟仓位。

- V1 来源：[15H](../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §260–261，L3959–4008。
- 原文归属与关联：trading 会话；TRD-027 当前停止语义、strategy 退出。
- 原文性质与限制：原文未来能力，提出 ENTRY_DISABLED／DRAINING 状态线索；与 STOPPED 保留但不自动管理仓位分开，未批准增加状态或选择此方案。
- 证据：05E/15H、06B/09A及界面必要关联已核；模式差异及未来性质保留，见C。讨论：未讨论。

### Live 执行、通道与原文扩展

#### TRD-040 执行已准入的 Binance Spot 市价买卖

用途：让一个已获准实盘动作形成可追踪的真实交易所订单。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §1–7/26–30/226–229，L24–286、L570–639、L3473–3535。
- 原文归属与关联：trading gateway；TRD-012/016/018 与 account 绑定。
- 原文性质与限制：V1 明确 MARKET BUY/SELL；§29 推荐 quoteOrderQty，§227/验收正式要求 BUY 只给 quote 数额、SELL 只给目标可卖 base 数量。私有提交／独立查询／撤单通过中性接口，WSS transport 为原文推荐且必须封装变动；原文要求上线前官方 API 兼容性测试，本轮未验证当前接口也未发交易请求。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

- 兼容性边界：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §24–54（L753–1268）继续限定 MARKET 双侧数量语义和当前规则适配；实现时要验证官方请求、签名、私有事件、成交 identity、费和限流合同，冲突不得默猜。此处仅核对固定 V1 原文，未作当前 API 验证或实际交易。

#### TRD-041 为真实买入保留手续费安全余量

用途：让实际扣费不会无意超出已预留资金，同时保留真实费用结算。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §31–38，L643–761。
- 原文归属与关联：trading LiveFeeSafetyPolicy；POR-004/005、TRD-019。
- 原文性质与限制：V1 明确版本化最大费率及 quote 费预留政策；启用时 maxTradeQuote=预留/(1+maxFeeRate)，再按规则向下规范化。预估只用于发送安全，不当最终 PnL；实际 base/quote/第三资产 commission 仍是权威，不自动购买费用代币。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

#### TRD-042 发送前复核实盘资格和资源

用途：避免准入后事实变化仍发送已失效的订单。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §43–45/181–186/228–229/242–248/369–373，L825–870、L2866–2924、L3513–3535、L3712–3808、L4926–4994。
- 原文归属与关联：trading preflight；TRD-003/008/009，account 就绪与控制、portfolio 资源。
- 原文性质与限制：V1 明确重查两开关、控制、就绪、账户交易许可、品种规则、余额、请求、目标剩余量或资金预留；环境／凭据绑定一致。未发送失败有明确拒绝不标 UNKNOWN。余额不足触发 drift 对账，规则拒绝刷新规则，时间／认证失败降低通道能力；不自动重下同一经济意图。10D 动作矩阵见 TRD-049/050，10E 风险已对照 POR-028–040；交易所账户许可不等于已排除的多人角色。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

- 发送前风险：[10E](../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §155–159/209–212（L2410–2474、L3123–3170）使用当前 ACTIVE 政策、当前硬超限及运行许可重检；收紧后不再合规则不发送，确认尚无交易所副作用才按生命周期释放两类预留；已发送订单继续真实恢复，不能假装撤回。放宽仍需全条件通过，保留准入时政策来源。

- 发送竞态补核：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §90–95/300（L1826–1938、L5222–5238）在最靠近副作用处重检当前 Guard、风险／资金预留、请求／仓位、时钟／规则／通道。若限制先于最后边界核对提交则阻发；若请求可能已越过网络边界，不能用本地 Kill Switch 结果假称未建单，须按真实结果／UNKNOWN 恢复。

#### TRD-043 维护私有交易事件通道并在断线后补齐事实

用途：知道订单事实是否持续可接收，恢复后再允许新开仓。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §121–135/215–219/233–239/366–367，L1995–2211、L3311–3384、L3587–3688、L4883–4902。
- 原文归属与关联：trading/account/infrastructure；TRD-017 接纳事实，account 对账与 COM-046 观察。
- 原文性质与限制：V1 明确认证／订阅、连接代次、续期与一个账户一个逻辑监督器；断线或处理健康退化即拦新 entry，已有交易所订单可继续成交。重连必须补缺成交与账户对账，socket/heartbeat 本身不代表就绪。未知关键事件或积压降级并对账，双连接交接仍幂等；余额只更新 account 投影／漂移检测。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

#### TRD-044 按交易请求配额保护恢复与减仓通路

用途：交易所限流或故障时优先保留查证订单和降低风险的机会。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §173–180/240–241，L2743–2862、L3692–3708。
- 原文归属与关联：trading/infrastructure 通道资源；TRD-021 恢复，TRD-006 受控退出。
- 原文性质与限制：V1 明确跟踪 request weight、order count、连接／订阅限制，临近上限节流新 BUY，为恢复／减仓留预算；推荐恢复优先于 SELL、BUY、非关键刷新。采用有界退避，调度 jitter 不改变业务身份／经济值；轻量熔断是可选实现，OPEN 时退出仍取决于通道真实可调用，不伪造交易所状态。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

#### TRD-045 可选限制决定到实际发送的最长时间

用途：拒绝已经过期而尚未发送的执行请求。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §188–190，L2943–2976。
- 原文归属与关联：trading 执行安全；STR-017 新鲜行情及 TRD-042。
- 原文性质与限制：原文可选 maxDecisionToSubmitAge；不能由此引入预测滑点／复杂盘口 gate，MARKET 最终价格不保证也不伪造价格。阈值和取舍未确认。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

#### TRD-046 未来扩展实盘订单类型与执行优化

用途：评估限价、maker、交易所原生保护或分单路由等执行需求。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §4/28/377，L186–221、L594–605、L5720–5729。
- 原文归属与关联：trading 执行；strategy 退出逻辑保持独立。
- 原文性质与限制：原文 V1 非目标／未来线索，包括 LIMIT/LIMIT_MAKER/STOP/OCO 及其他组合、分单、路由／多交易所优化；每项须独立证据及讨论后才能进入新设计。10C 不含保证金／期货／做空／杠杆、自动提币／转账、外部订单认领或共享账户归因；记录原文排除不等于用户批准产品取舍，不能将这些名字直接膨胀为已要求的新功能。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

#### TRD-047 未来按显式政策安全重试发送前失败

用途：在可证明未发送的场景下研究受控重新执行。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §50/249，L936–947、L3814–3824。
- 原文归属与关联：trading execution recovery；TRD-016/021。
- 原文性质与限制：原文未来 SafePreSendRetryPolicy；当前 10C 连明确 pre-send failure 也不自动第二次 placement。不能将查询重试、Paper 确定恢复或同 clientOrderId 查询当作此权限。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

#### TRD-048 未来以专项审计流程处理无法自动裁定的订单事实

用途：保留极端恢复问题的讨论入口。

- V1 来源：[10C](../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §150–152/377，L2430–2461、L5720–5729。
- 原文归属与关联：trading/account 恢复；TRD-021 当前人工命令只查证。
- 原文性质与限制：原文未来 break-glass 专项，当前 V1 不允许人工输入 FILLED/CANCELLED 绕过交易所事实；未批准事实改写或新增操作权限，个人必要审计不等于多人权限分工。
- 证据：10B/C/D/E、15M/N及共性必要关联已核；未验证当前交易所API，设计差异见C。讨论：未讨论。

### Live 运行控制与恢复许可

#### TRD-049 明确设置实盘启用、仅退出或禁用控制

用途：决定是否允许新的策略开仓或继续管理已有仓位。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §5–9/138–145，L207–301、L2146–2271。
- 原文归属与关联：trading/operations；TRD-007 的配置开关、TRD-050 最终行动许可。
- 原文性质与限制：V1 明确 ENABLED/EXIT_ONLY/DISABLED；ENABLED 只允许进入正常检查，EXIT_ONLY 禁开仓并允许合格平仓，DISABLED 禁止新的策略自动订单提交但继续事实接收、恢复、对账、估值与告警。收紧可立即执行，放宽需环境／账户／行情／通道／Champion／对账／未决单等目标相关证据；就绪自动变好不自动启用。缺 Champion 阻开仓，旧仓位仍按原版本退出。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

- 策略关联记录时间：2026-10-23 02:25:42Z；用户已采用[strategy STR-001/r04](strategy.md)（重要边界见[STR-STATE-001](../../DECISIONS.md#str-state-001--r01策略顶层状态与旧仓管理边界)）。Strategy.DISABLED收紧该策略的新开仓并继续原版本旧仓管理，不等同于本点LiveControl.DISABLED；旧仓退出仍受TRD-050／059所有适用限制。策略禁用不自动强平／撤单，已可能发送或迟到成交仍按事实恢复；策略启用不改LiveControl／Guard或资金。仅承接该已确认接口边界，本点、TRD-050／059的完整内部方案及并发实施均未获批或验证。

- 启用预检：[10B](../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §162–173/319（L2797–2973、L4848–4852）对应 ACC-013：未过期 PASS 且来源／Champion 修订仍适用才可启用；预检、就绪、操作意图与本稿 10D 限制层保持独立。
- 14E关联：[14E](../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §74–79/94–99/171–179，L1348–1419、L1606–1693、L2508–2604。界面只列ENABLED/DISABLED/UNKNOWN不足覆盖正式EXIT_ONLY，显示适配须保留。运行页提供正式收紧动作／Go-Live导航，Enable/Arm不能绕12P流程；UNKNOWN是观察不可确认，不改域控制态。Guard DISARMED按TRD-059 canonical BLOCKED别名处理。
- 12A关联：[12A](../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §95–104/147–150/159–165，L1688–1850、L2456–2509、L2613–2687。个人启用仍需业务就绪／验收／Guard，不因认证通过放行；禁Live也是正式Human动作，AI或研究自动化连降风险理由也不直接改生产控制。纯SYSTEM安全检测器按注册能力收紧是另外路径，见COM-054/TRD-052；IdP不可达不自动停Live，离线应急旁路未提供，不私加万能密码。
- 12I接口关联：[12I](../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §111–114/353–369/424，L1893–1963、L4979–5206、L6070–6097。Live Enable/Disable/Exit-Only、Kill/ReArm必须走既有typed命令与fresh前置、revision和个人来源；API无通用手工place订单／sell-all／cancel-all／force。API key保护重复命令不替代TRD-015订单UNKNOWN及正式execution/Fill去重。原controller／架构测试是证据支撑，未实施。

#### TRD-050 按具体动作合并所有实盘限制

用途：解释某时点为何可读、可恢复、可退出或不可开仓。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §10–25/35–39/103–115/164–176，L306–589、L719–786、L1679–1842、L2525–2691。
- 原文归属与关联：trading operations 策略；account/market/portfolio 提供事实，COM-048 展示。
- 原文性质与限制：V1 明确配置、人工控制、运行限制、就绪、单意图资格及发送前检查取交集，最严格适用条件生效；限制只能收紧。ENTRY_BLOCK 可留合格退出；EXECUTION_HALT 禁自动开平仓；ACCOUNT_QUARANTINE 禁自动交易所写操作，仍可安全只读／恢复。多个原因分别持久，清一个不解除其他；EffectiveMode 仅展示投影，严重性不是许可。发送／取消前再核当前修订，已可能发送继续按真实事实恢复；Champion 晋升回退不解除限制。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。
- 14E关联：[14E](../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §3–7/80–93/270–288，L232–411、L1420–1605、L3555–3752。14E要求复用10D lattice／actions，UI EXECUTION_HALT称external effects halted不能替代10D按动作含受管应急cancel等实际许可，默认禁自动开平仓／禁止暗示cancel-all或liquidation。Risk/Clock/Market等恢复不解latch，incident存在不必自动加限制、silence不清锁；来源决定而非绿色总览。

#### TRD-051 快速触发分级实盘紧急限制

用途：出现异常时直接停止新的危险动作，不等待交易所响应。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §26–39/58–60/210/221–222，L593–786、L1045–1093、L3158–3170、L3307–3332。
- 原文归属与关联：trading operations；TRD-053 关联事故、TRD-054 恢复。
- 原文性质与限制：V1 明确 Block Entries/Halt Strategy Execution/Quarantine Account，可直接提升至强限制；不依赖行情就绪、对账成功、AI 或网络调用，短事务持久后才返回成功。旧修订的收紧命令只能保持或增强限制，重复命令幂等；按钮不是开关式解除。需要原因与适度确认但不设复杂流程拖延紧急停止；不清仓、伪取消、改 Fill 或停恢复。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

#### TRD-052 依据明确异常自动收紧实盘能力

用途：让数据或执行可信度受损时自动阻止新增危险动作。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §61–72/73–89/185–187/231–234/332，L1098–1272、L1277–1510、L2816–2862、L3437–3504、L4271–4279。
- 原文归属与关联：trading operations；MKT-017、TRD-021/043/044、account 及资金不变量。
- 原文性质与限制：V1 明确版本化 typed trip 政策，不解析人类消息或直接用告警颜色授权。默认行情未就绪／私有流断线／对账中／UNKNOWN BUY 为开仓限制；账户不一致、资产短缺、影响受管资产的未知活动、认证／交易所权限失败为隔离；UNKNOWN SELL 防重复退出、严重事实缺口／积压／资金不变量／数据库写失败可 HALT 或更严。具体品种／仓位与账户级策略按原条件保留。原因消失不自动恢复，高危保持锁定，低危可标可清候选；反复故障可升级。关闭 auto-trip 配置不能清既有限制；PnL 风险须接 10E，不能按 10D 旧非目标直接取消。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

- 直接检测补核：[15M](../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §258–266（L4118–4247）从账户、对账、时钟、凭据、风险、完整性等权威事实直接评估并持久收紧，不等待监控指标抓取；只能减少能力，不能自动清限制、arm、enable、激活风险或修复真值。

#### TRD-053 跟踪实盘事故的接手、恢复与证据解决

用途：知道异常是否已看到、处理到哪一步及哪些证据支持解决。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §40–50/61–67/182–187/192–200，L791–946、L1098–1192、L2770–2862、L2908–3012。
- 原文归属与关联：trading/operations；TRD-021、account 对账和 market 恢复提供证据。
- 原文性质与限制：V1 明确 OPEN/ACKNOWLEDGED/RECOVERY_IN_PROGRESS/RESOLVED/CLOSED；接手不等于解决，RESOLVED 不等于恢复交易，CLOSED 包含恢复决策及审计收口。同一活动 incidentKey 更新证据不每秒建事故，关闭后复发建新 episode；解决引用对账、订单恢复、行情修订、通道／时钟等事实，历史不硬删。AI 只能解释证据，不能代替确定检查标已解决。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

- 恢复层级补核：[15M](../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §263–266/349（L4180–4247、L6411–6420）区分告警恢复、事故解决、原因清除、Guard arm 和 Live enable；旧 M10 最小事故记录不取消 12D 后续完整运行事故能力。

- 通用事故关联：[12D](../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §26–38/91（L904–1314、L2790–2814）使用同一 10D 限制来源，明确直接事实先持久收紧；通用事故创建／响应／结案主要记录 COM-069–072、COM-082。本点仍维护 Live 事故控制关联，不复制通用响应功能。12D §31 和 14I 含 MITIGATING，而 10D §42 的五态表未列；已核实差异但未给正式映射，不自动合并或删状态。新鲜证据、人类敏感结案、关闭后新 episode、resolve 不 ReArm 等边界一致。

#### TRD-054 根据最新证据显式恢复目标实盘能力

用途：故障处理后按目标逐步放宽限制，而不是一键无条件恢复。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §51–59/139–145/182–186/203–204/211–214/223–224，L951–1076、L2167–2271、L2770–2844、L3045–3066、L3174–3214、L3336–3357。
- 原文归属与关联：trading operations；TRD-049/050/053，COM-002 命令保护。
- 原文性质与限制：V1 明确目标级别、原因、真实操作来源、expectedControlRevision 和所需新鲜证据；阻断事故／UNKNOWN、账户一致性、通道、行情与配置须满足目标动作。可隔离→暂停→只停开仓逐步恢复，可只恢复合格退出；旧页面修订冲突或验证后新事故出现须拒绝／复核。清除的只是符合条件的原因，不直接 set NONE，不提供 force resume。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

- 风险恢复：[10E](../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §173–186/274–277（L2645–2837、L3954–3999）复用本命令；POR-040 提供风险原因和恢复证据，跨日、政策放宽及指标恢复均不自动清除既有锁定。
- 14E关联：[14E](../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §100–113/302–308/317–322，L1694–1879、L3889–3969、L4040–4100。放宽review含cause与fresh Risk/reconciliation/clock/market/integrity/incident/UNKNOWN及exact revision，capability false解释blocker，个人确认后只改变明确restriction、Live/Guard/risk activation独立。14E要求no conflicting active cause并用成为NONE举例，10D可逐级／按原因放宽；全解除与部分降级能力如何映射仍未完整，不能让一个UI按钮抹掉其他原因。
- 12P关联：[12P](../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §125–140/385–388，L2139–2375、L5862–5928。post-incident还需事故恢复依据、clear资格与原因／减损证据，RESOLVED不等Live enabled，abort必须新readiness与新批准；仅按10D正式命令放宽，不让Go-Live自建clear路径。

#### TRD-055 显式开始与结束实盘维护限制

用途：计划维护时阻止相关交易动作，并保持异常限制独立有效。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §96–102/114/190–191/197，L1594–1674、L1832–1835、L2890–2903、L2973–2980。
- 原文归属与关联：trading/operations；TRD-050 原因聚合、TRD-054 恢复许可。
- 原文性质与限制：V1 明确维护不是事故，记录原因／计划工作和操作来源，可选择 ENTRY_BLOCK 或 EXECUTION_HALT；维护结束仍需 ReArm，不能解除同时存在的更严重事故。当前手动命令即时开始／结束，不按计划时间自行启停；排程扩展另见 TRD-058。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

#### TRD-056 启动及持久化故障时阻断实盘写操作

用途：在控制尚未恢复或无法可靠读写时防止无依据地重新下单。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §89–95/115–122/330–334，L1505–1589、L1840–1945、L4240–4300。
- 原文归属与关联：trading/infrastructure 运行保护；TRD-021 订单恢复、account 对账。
- 原文性质与限制：V1 明确持久控制权威，进程本地紧急屏障仅能补充收紧不能授权放行；控制读取失败／执行无法持久化时阻写，尽可能继续事实接收与监控。启动先阻断，加载活动限制，恢复订单、对账和通道／就绪后释放临时启动屏障，不能覆盖持久限制；DB 恢复先补持久事故／对账，不自动 Live resume。必要表／迁移缺失阻真实写操作，dev 演示不得自动启用生产。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

- 风险启动：[10E](../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §299–308（L4302–4418）先恢复政策、两类预留、日计数、HWM／breach、对账和 READY 风险快照，新开仓才可能准入；缓存丢失不改变持久权威，Live 风险不能通过技术开关绕过。

- 原文待核：[10B](../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §183–186（L3179–3244）有可选启动 reset-control-on-startup 并推荐 true，要求 SYSTEM 审计；15M §113–114（L2080–2123）已再次明确推荐可选 reset，并允许显式安全政策重置；它和不改人工意图的临时屏障分别记录，未自动选择个人本地 reset 政策，15N 启动顺序已对照，但没有新增对该可选政策的产品决定。

- 重启证据补核：[15M](../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §272–283（L4339–4490）恢复控制／限制、凭据禁止状态、风险预留／计数／HWM 和完整性 finding 后，重新取得时钟、对账、扫描与就绪证据；失败的旧 RUNNING 对账不直接续跑。按 OPEN/CLOSE 各自条件判断，不能用一项总绿色代替所有边界。

- 启动恢复补核：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §131–139（L2472–2614）先恢复 SUBMITTING／UNKNOWN／CANCEL_PENDING／PARTIALLY_FILLED／SUBMITTED，补成交、对账、校核预留／风险与完整性／就绪后才消费正常新 entry。只读查询和事实恢复继续；这不自动清锁或启用生产，也未裁决可选 reset-control-on-startup 的个人采用。

#### TRD-057 审阅并执行受管订单紧急取消计划

用途：紧急情况下明确取消已知 QSP 活动订单，逐单查证结果。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §123–137/198/205–207/225–227，L1950–2141、L2985–2992、L3071–3116、L3363–3394。
- 原文归属与关联：trading operations 编排；TRD-023 的单订单取消、COM-042 基础交互。
- 原文性质与限制：V1 明确独立于 Kill Switch：只选可信身份、QSP-owned、已知非终态订单，建立不可变清单／修订／hash／到期时间，先审阅确认确切 planHash，执行前逐单重检。UNKNOWN 先查，隔离下也须可信身份与显式流程；不能全交易所盲撤或新建 SELL／清仓。逐单有界执行记录实际结果，一单失败其余继续，部分失败有汇总；真实 Fill 永久保留，取消全成功也不解除运行限制。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

#### TRD-058 未来按计划启动维护限制

用途：研究定时维护而无需当时手动启动的需求。

- V1 来源：[10D](../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §190–191，L2890–2903。
- 原文归属与关联：trading/operations；TRD-055，通用后台调度沿COM-085/088；12H的MAINTENANCE是资源分类，不等于本点定时实盘维护已定义。
- 原文性质与限制：原文明确定时维护为未来能力，若增加仍须产生持久限制原因；不将已有手动维护当作已实现计划调度。
- 证据：10D 全文与 10C／14D 关联已核实；10E 已对应 POR-028–040；10B 已对应 ACC-001–013；15M/N、上线及共性必要关联已核；设计差异见C。讨论：未讨论。

### 最终真实副作用屏障

#### TRD-059 在实际交易所写入前核对独立执行屏障

用途：使运行许可通过后仍需在最终写入边界核对当前授权与安全事实。

- V1 来源：[15M](../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) 开头安全约束／§3/132–148，L38–48、L142–265、L2377–2663。
- 原文归属与关联：trading 最终执行边界／基础安全；TRD-007/042/050/056，正式投产授权已对应COM-172/182/184，15N 的非生产边界已对照。
- 原文性质与限制：V1 明确 ProductionSideEffectGuard canonical BLOCKED/ARMED；UI DISARMED 只能是 BLOCKED 别名。ARMED 仍须所有控制／限制／就绪／准入／风险和发送前检查通过，不等于启用 Live。重启进程有效 guard 先 BLOCKED，进程内 gate 只能收紧、不能授权；最终边界核对最新修订与各守卫，不能沿用旧许可。阻断可由人或注册 SYSTEM 安全动作执行。旧 M10 缺正式投产授权，production ARM 必须拒绝；测试／专用非生产授权 provider 禁入 production。这里只提取能力与阶段限制，未由用户确认采用投产授权流程，未把 M10 无真实下单误作产品永久禁用。
- 证据：15M 已全文，§137–148 本组已提取并与后续读到的控制／就绪／验收对照；15N 已全文对照执行／恢复边界；10F/12P/15S activation已对应COM-172–185，具体状态契约差异仍保留。讨论：未讨论，无开发或启用授权。

- 后续实施边界：[15N](../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §90–95/200/266–269/301–302（L1826–1938、L3489–3502、L4630–4671、L5243–5273）使最终 Guard 覆盖真实 placement 和 cancel，TESTNET 授权仅非生产环境，误载 production 必须启动失败。缺环境／绑定／凭据／守卫或必需健康不放行；M11 仅提供执行代码与受控 Testnet 验证，不包含正式 production ARM／Go-Live 授权，10F后续授权已有COM-172–176主记录，不沿用旧阶段尚未实施的范围作产品删减。

- 12C 灾备关联：[12C](../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §113–118/161–166/227–233，L1751–1835、L2368–2431、L3168–3256。RECOVERY_MODE 阻生产 submit/cancel，12C 的 DISARMED 与已有 canonical BLOCKED 按别名区别；PostRestoreExecutionBarrier 是还原流程屏障，VERIFIED/RELEASED 不自动 arm 或 enable。普通投产身份与状态已查10F/12P，未完整适配处见COM-172/175/182/184，灾后不自动撤单。
- 10F关联：[10F](../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §102–110/246–256/387–390，L1557–1649、L3497–3626、L4661–4721。10F正式上线授权见COM-172，Guard持久BLOCKED/ARMED与启动本地fail-safe共同保护；BLOCK立即，ARM要求当前ACTIVE授权、startup clear及无限制，所有gate为AND，缓存不确定BLOCK，不在submit网络调用验收。§255允许Stage1激活后授权CONSUMED，和后续ARM的ACTIVE要求衔接不完整；10F abort BLOCKED与EXIT_ONLY继续管理持仓的差异见COM-175，不能自行豁免。
- 12P关联：[12P](../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §98–108/304–305/406–415，L1683–1875、L4800–4824、L6118–6231。12P明确生产Guard应持久化，重启需查状态并重新核验而不自动启Live；与10F进程safe默认共同解释，不能凭持久ARMED绕启动防护。Guard变化的context失效与计划内arm衔接缺口见COM-182；10F消费授权问题仍在。

## C. 关系与待核实项

- [portfolio](portfolio.md) POR-004/005/017/020 是资金、名额与仓位权威；本稿 TRD-009/010 只保存最终准入编排的用途，不能当作另一套余额。SELL 的经济条件见 [strategy](strategy.md) STR-069–071，不在 trading 重算止盈。
- 05C §17/71–75 的轻量 Check 与未来独立 Risk Module 是工程组织线索，不新增空 risk 业务模块；10E §245–246 已将实际资金保护主记录建议归 portfolio、准入编排归 trading（POR-028–040 与本稿既有编号），不新增空 risk 模块，不把建议架构冒充批准。
- 14D §113/120–121 的 OPEN/CLOSE 与结果／原因示例应适配正式 05C。NO_CAPITAL、ALLOW/DENY/INDETERMINATE 不是此处擅自新增的正式枚举；14D 明确“按正式 model”。
- 05C §53 的创建后 target 不可改，与 §10 准入分配关联 Position 需区分意图逻辑目标和执行关联；本轮不选择字段更新方案。05C §61 的可恢复补偿与 15G §50 短事务要求已并列于 TRD-009，不擅自放宽或裁决实现。
- 05C §50–53 的表／字段／唯一约束是上述能力的工程支撑；§93–112 的测试、任务、验收与报告仅作对照，未执行旧开发指令。15G 整体已读，订单、成交、费用和 recovery 基础项已补入 TRD-015–024；15G §131–204/263/267–270/323–379/390–414/418–430 对照已建功能，Live 风险已对应 POR-028–040；10B 账户已补核，06B/09A及15I/K模拟关联已对应，不以旧 M4 范围代替产品范围。
- 10B 已全文并对应 account ACC-001–013；14D 的账户／对账／风险关联已核对，15M 已全文，对账／控制／风险／完整性／就绪关联已补核；15N及14B/I/E均已全文对照，原“下一处14B”已过时；配置／恢复／安全／验收必要关联见下方本组检查。05D §64–70/94–115 的工程结构、测试与验收已对照本组功能，未执行旧实现命令。

- 05E 与 15H 的策略、信号、三种退出、资金／仓位／结算复用已有 STR／POR 主编号；原文的测试和批次不是新用户功能或当前开发任务。15H §261 明确停止政策、§86 明确含费总预算；两者记录为原文后续明确化，不冒充用户批准。05E §67–83 的会话／快照推荐在 15H 得到明确要求。高级模拟按 TRD-036–039 保留未来性质，不以旧 M5 非目标裁决整个产品。

- 运行控制原归属：10D §208（L3121–3141）允许 trading.api 或专门 operations facade；本轮放 trading 作为实质讨论容器，跨模块 UI／审计引用 COMMON，不决定新 operations 模块或架构。10D §148–153 多人角色／分权按 DIR-001 与 COM-003 排除；个人原因、证据、真实操作来源、修订保护保留。§177–180 的 AI 只读建议与 PnL 风险专项关系保留，不能用旧非目标取消 10E 后续能力。

- 第4步覆盖／主归属：59点按意图准入、执行事实、Paper、Live通道与运行控制分组；资金／仓位／费用最终计算沿POR，真实账户与对账沿ACC。TRD-021未知订单恢复、TRD-022执行明细核对、ACC-005账户范围对账、COM-059跨域不变量扫描有不同输入和结果，不能合成万能“修复”。灾后来源主记录ACC-014/POR-041，不新增第二条认领路径。
- 复用检查：Paper、Backtest、Shadow共用TRD-028–033/036–038的模拟模型主记录，各自运行隔离／恢复／评价留本模块或BKT/SHD；模拟确定恢复不等Live第二次placement。事件持久化／补漏／资源治理沿COM-075/085–093，12H §11/24（L489–510、L678–690）稳定job目录及MAINTENANCE资源例未新增定时Live维护契约，TRD-058保留未来。
- 生产控制关联：配置开关TRD-007、人工Live意图TRD-049、限制交集TRD-050、最终Guard TRD-059分别回答不同许可问题；COM-172–185只保存验收／授权／上线编排，不复制交易或风险状态机。COM-054区分个人、研究代理与确定SYSTEM保护；COM-045/055/056/058保护密钥、凭据与时钟，不能由AI调用或UI绿色替代。12I幂等COM-193只保护命令身份，不替订单／Fill幂等。
- 已查仍未定：TRD-009事务强度、TRD-018交易所实际ID作用域、TRD-020费用fallback最终性、TRD-028旧请求rules变化、TRD-029旧处理时间选择、TRD-032各模拟tick舍入、TRD-036的15A partial简写、TRD-053事故MITIGATING映射、TRD-054全清与部分降级、TRD-056可选启动reset，及COM-172/175/182/184授权／Guard／计划内变化与abort退出接线。功能层已可讨论，不将原文未给的契约伪装成已解决；当前API兼容性属于后续实施验证，本轮未验证或交易。
- 留存、界面、验收：COM-127/128/130/133保护真实事实及恢复窗口；COM-036–048/051/052承接查询和受控命令，COM-043未定义完整Paper管理表单。COM-062测试网、COM-167–185生产验收及COM-194–206/227/228质量只引用既有交易规则，未实际运行。59点均有来源、用途／边界及未讨论状态，未来模型按功能族定位，字段／错误码／重复安全约束不增号、不自动合并取舍。

## D. 讨论位置

本组第4步复核已记录，全局结果见[INVENTORY](../INVENTORY.md)；没有产品取舍结论或业务实现；首卡与等待位置见[STATE](../../STATE.md)。

15M 本次对照：§79–136（L1588–2468）复用 ACC-001–013、TRD-007/049–056 与 COM-047/048；没有重复建对账、控制或事故状态机。§128–130 明确 ReArm 只清／降低符合条件的限制，不设置控制 ENABLED、不 arm Guard；TRD-054 的放宽目标与真正启用仍分开。§149–167 的时间安全主记录 COM-058，TRD-052 只消费原因，不能用普通告警代替确定检测。

15N 全文对照：§1–23/77–113 对应 TRD-012/015/016/021/042/049–059；§24–52 复用 TRD-008/040/041/045（规范变化不能静默改经济意图，SUBMITTING 后请求不可变）；§53–76 与 §295–302 对应 TRD-043/044、COM-044/045/058（积压／延迟降级、签名时间服从基础时钟，不设竞争阈值）；§114–210 的恢复／私有流／Fill／取消对应 TRD-017–023/043/056 与既有 POR／ACC。§211–240 的存储、API、工作台、告警和审计复用 COM-039–047；字段／表／错误分类不另拆功能。§241–269 的受控 Testnet 计划与证据主记录 COM-062；§270–339 的测试／配置／需求／验收／报告／最终约束均按上述组对照，没有执行旧命令或形成 M11 验收结论。
