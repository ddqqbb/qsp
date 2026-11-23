# Portfolio｜唯一经济状态与资源保护

文档ID：`V2-PORTFOLIO`　修订：`r01`　状态：`CONFIRMED`

审核接续：Human已明确接受准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`的P2-02独立审核`PASS_WITH_NOTES`并批准文档PASS；r01及技术正文保持。N1-V／N2-V与实际账户能力仍未验证；以下原编制说明保留当时事实，不代表当前待验收状态。

P2-02文档设计；来源及审核基线`061b81ba8eefc6eb1e26b244546f79495a3e4424`。P2-01 Human文档PASS已接续；本稿落实N2并参加Trading的N1交接。尚未独立审核、Human批准或实现验证。

依据：[ORDER-ECONOMICS](../contracts/ORDER-ECONOMICS.md)、[ACCOUNT-RECONCILIATION](../contracts/ACCOUNT-RECONCILIATION.md)、[Portfolio r03](../history/workspace/planning/qsp-portfolio.md)、[Trading r02](../history/workspace/planning/qsp-trading.md)、[总览](../history/workspace/planning/PRODUCT-OVERVIEW.md)、[COMMON](../history/workspace/planning/COMMON.md)、[PLAN-009](../history/DECISIONS.md#plan-009)／[010](../history/DECISIONS.md#plan-010)／[011](../history/DECISIONS.md#plan-011)／[015](../history/DECISIONS.md#plan-015)／[016](../history/DECISIONS.md#plan-016)、[STRATEGY](STRATEGY.md)、[HBP](../HANDBOOK-PLAN.md#coverage)、[READINESS](../history/workspace/planning/IMPLEMENTATION-READINESS.md)。

[概览](#overview) · [对象](#model) · [资金与预占](#reservation) · [精度与分配N2](#precision) · [唯一应用](#application) · [费用更正](#corrections) · [风险与接续](#risk) · [接口](#interfaces) · [验收](#verification) · [覆盖](#handoff)

<a id="overview"></a>
## 1. 一页概览

Portfolio只管理经本人授权的受管资金，以及可靠真实成交产生的资产、成本和经济效果。固定预算新买须同时有足额本金、空闲组和有效保护；本金可周转，盈利留存不投入。每笔真实成交按原份额结转成本，后补费用和更正只更新原应用的差额。订单仍可能成交、费用未清或仍有尾量时，回款可用也不等于原组空闲。

```mermaid
flowchart LR
    C["授权资金／容量／保护"] --> R["原意图：一次预占"]
    R --> F["Trading真实成交及费用"]
    F --> E["原application：可靠分量与差额"]
    E --> S["份额数量／成本／尾量"]
    E --> M["本金／留存盈利／累计损益"]
    S --> G["全部原责任核清才空闲组"]
    M --> V["权益及现金流中性风险"]
```

| 唯一权威 | 本模块边界 |
| --- | --- |
| Portfolio：授权、预占、资金分类、份额成本、经济应用、资金风险 | 本文主定义，页面和其他模块引用；无每组钱包／第二账本 |
| Trading：原意图、订单、fill、实际费用与更正 | 经公开经济入口交付；Portfolio不写订单主事实、不请求交易所私有API |
| Strategy：判断、机会、浮动激活与H | Portfolio提供准确basis／首次成交／占用事实，不重算策略信号或旧正式轮 |
| Account：外部观察、覆盖与核清 | Trading适配Account证据与Portfolio公开对照；Portfolio不导入Account或建立核对器 |
| Market：当前价格和质量 | Portfolio→Market保持唯一业务依赖；持久化经济事实和必要风险依据，不建逐仓行情历史平台 |

本人授权额度、可周转本金、留存盈利、现金总量、组容量、预占、持仓成本、累计已实现净盈亏、浮动盈亏和权益各有含义。成本不是另一份现金，组不是资金，盈利不是新买本金，预计回款不是可用量。实盘一账户一个活动资金范围；模拟各scope独立，不共享实盘余额或权限。

<a id="model"></a>
## 2. 领域对象及不变量

| 对象 | 核心字段／状态 | 唯一性与责任 |
| --- | --- | --- |
| CapitalScope | capitalScopeId、purpose/businessRunId、真实accountRef或模拟来源、初始授权、当前资金配置、budget、targetCapacity、economic/control/configRevision | 真实账户环境活动范围唯一；首次初始化操作唯一，重启不再次入金；修改原记录只能有据修订 |
| CashState | asset、actualAmount、principalCash、retainedProfit、pendingClassification、unavailableReasons、revision | 实际资产变化原值与分类分开；正常已核USDT满足cash=principal+profit+pending，预占不再次减cash。短缺可为有来源的有符号差额，不能数据库非负约束拒记事实 |
| BudgetGroup / GroupCycle | groupId、cycleId、logicalBuyId、originalBudget、ACTIVE/CLOSING/CLOSED、责任集合／revision | 每组至多一未闭cycle；一个logicalBuy只占一cycle；复用group产生新cycle，不把旧锁定／原预算传给新买 |
| Reservation | reservationId、scope、intent/request、BUY_BUDGET或SELL_QUANTITY、原资源集合、原量、consumed/protected/released、exchangeLockMapping、revision | 原intent/request/resource用途唯一；同笔复用；原量=消耗+仍保护+释放，额外真实负担另标而非截断；未知仍保护 |
| LogicalPosition | logicalBuyId、cycleId、原预算、原来源／版本、firstFill及证据、logicalLock、revision | 多fill不多次买入；后续到账仍同逻辑归属和锁定；不跨logicalBuy平均成本 |
| ManagedShare / CostBasis | shareId、logicalBuyId、creationBasisRef、原分配ordinal、netQuantity、remainingCost、basisRevision、lock、管理阶段引用 | 数量与成本匹配，真实小尾量不归零；Strategy的activation/trackingEpoch/H仍在Strategy；已建立追踪（含未激活trackingEpoch）或开始退出后新到账另份额不继旧H |
| EconomicApplication | applicationId、复合fillRoot、origin、sourceRevision/hash、allocationRevision、前序列表、known/final masks、appliedTarget、revision/resultHash | `(scope,fillRoot)`唯一；费用／更正／可靠分配修订仍原根，ALREADY_APPLIED不再增量 |
| ApplicationRevision / Allocation | 原root/revision、childId、share/source/quantity映射、predecessor basis/application修订、target/delta、correctionRef、结果 | `(root,revision)`及原更正来源唯一；childId不由可变分配hash产生；前序未齐PENDING，冲突不覆盖 |
| RiskState / CapitalOperation | 当前可信经济／价格／配置修订、当日用量、净值份数／高点／依据、各原因；operation原payload/hash/preview/result | 触发原因独立锁存，调整/恢复准确幂等；风险结果不替代真实经济状态，未知不补0 |

完整物理映射见[PERSISTENCE](../architecture/PERSISTENCE.md#p202-model)。当前头与不可变来源／修订／应用结果关联，所有跨scope关系复合检查。公开只读查询可分页，不靠日志复原权威。

<a id="reservation"></a>
## 3. 资金预算、组和本地原子预占

### 3.1 固定预算与容量

新买校验`可证未占用本金≥固定预算`，且有可用组、当日额度和所有适用保护；不足拒绝，不能用留存盈利／浮盈／预计回款补齐或缩单。追加授权不自动加组／改预算；减少targetCapacity保留已占组，超目标时阻新增，待真实责任结束后收敛，不强卖或假释放。新预算只影响之后新意图，旧logicalBuy.originalBudget不可追改。

组cycle闭合必须有：原买单无剩余可能执行责任、原请求无未知、全部对应share真实数量与成本归零、相关卖单无未完余量、费用及更正必要依赖核清。单个订单终态或已收到部分本金均不足。已CLOSED旧cycle在group复用后收到可靠迟到fill／fee时，保留原关闭和新cycle历史，事实仍归旧logicalBuy/cycle；标旧cycle的closureValidity=UNPROVEN及未清责任，使该group新增资格受限，不将旧cycle改成第二个活动周期、不挂新cycle，也不能被唯一活动周期约束拒记真实事实。低于filters的BTC仍占原责任，不自动补买／合仓／删尾量；无成交且全部责任可靠结束才可无持仓释放组。

### 3.2 同事务预占与序列化

Trading协调[TRADING §3](TRADING.md#dispatch)的T-ACCEPT，经Portfolio公开`reserve`参加同一个本地数据库事务。真实生效入口先本地交接门，再按[跨模块锁序](../architecture/PERSISTENCE.md#p202-locks)取所有原操作键、必要上游头，最后Portfolio资金范围→组／cycle→reservation→份额／basis→application。不存在的头通过唯一键插入并在新语句锁原头；不能以“尚未有行”绕并发排他。

资金范围锁序列化共享USDT及额度，份额锁核精确BTC范围。自动、人工、未知及外部已知占用都纳入；同份额默认至多一个未结自动退出，同logicalBuy独立share若数量成本及账户覆盖可证独立，不因另share挂GTC就拒绝。短数据库串行不等于业务上禁止并存。复核本笔时返回`ownReservationIncluded=true`和明确剩余范围，把自己只计一次。

公开外部证据是Trading从Account适配的不可变引用与已核范围，不让Portfolio调用Account。有效性检查包括真实账户／环境、资产／订单范围、coverage/reconciliationRevision、Trading事实修订、Portfolio前序修订和限制原因；它不是一个布尔READY。过期、修订不匹配或未提供时相关资源不可用，不能猜成零占用。

本地reservation与交易所locked按原request/order、资产和未成交余量关联：资源占用是已证重叠只扣一次的并集。本地未发预占、可能已发、已证外部locked与未归属外部冻结分列；无法证明重叠时不假定可用。Account核总量／free/locked，Portfolio不把持仓USDT成本当作现金冻结；本地principalCash仍包含被预占的现金，计算available时扣相应并集，不能账面余额先减又再减。

`consumeReservation`仅消费已证真实成交对应部分；`releaseReservation`必须携Trading原未交接终结且迟到路径已封闭，或准确外部终态／完整成交／费用及覆盖证明，按范围释放确定余量。未知、not-found、页面超时和候选失效不是释放证据。源真实负担超过预占时完整记事实及差额、保护资源，不截成预占值；组也不能因此伪关闭。

### 3.3 人工操作与资金竞争

调整预览仅只读。本人确认资金增加、减少（明确本金或盈利）、预算或目标组变化时，以原operation、preview hash及经济／配置／Account证据修订重新核查，调整、现金流中性变换与回执共同提交；无须先停止任务。增加只能是已核实、未分配、本人授权的USDT，不能认领已有BTC或把受管盈利退出再伪装外部本金；减少只能用已结算未占部分，不自动强卖、撤单或清未知。盈利退出不改累计交易损益。现金流依据不完整时调整不先行生效。

资金1000同时请求买1000及减少500：同门／同资金锁决定先后；减少先生效买入拒绝，预占先生效减少因无足额未占部分拒绝。不存在两份旧预览同时成功。锁定logicalBuy后，旧有效单仍可能成交，同一买入后续share继锁；不释放组，也不锁未来复用组的新买。解锁须核当前数量、委托、费用及Strategy兼容basis，不补停机峰值；普通停买／锁定不阻合法人工结算，禁全部新单／灾后规则由Trading执行。

<a id="precision"></a>
## 4. N2：精度、分配与成本

### 4.1 `exact-ratio-r01`的有限用途

源数量、价格、quote金额、fee金额及实际资产总变动用原十进制字符串→BigDecimal→不指定固定scale的PostgreSQL NUMERIC无损保存；禁止double、JS Number或NUMERIC(38,18)无声舍入。比较数值用compareTo，不以BigDecimal.equals的scale差区分经济事实；保存原source字符串用于解释。数据库／Java表示或资源容量不足是明确失败／待核，不能降精度继续或丢源事实。

部分成本例如1/3不能有限十进制精确表达。本稿仅对派生成本、分配金额、内部本金／盈利分类及净值归一化使用一个不可变`ExactRatio(num,den)`值类型：整数BigInteger，den>0，按gcd约分，0统一0/1；持久化两列整数NUMERIC，有限decimal按unscaledValue和10的scale精确转换。加减乘除交叉约分，比较交叉乘；不在SQL做隐式有限精度除法。它是同一经济状态的数值表示，不建立第二账本或通用代数平台。

实际root级BTC／USDT／其他资产变化始终是源有限decimal；成本分类可为分数，但和必须精确等于相应现金分量。API提供精确num/den及带`displayOnly=true`的显示十进制，客户端不重新计算。下单价／量最终按真实tick／step，以整数除法向合法方向取整，再用原精确basis及费用复核，不把显示值或四舍五入利润用作放行。

P1 Strategy纯计算仍用`decimal-r01`。Portfolio对同一范围先用精确成本计算所需预计净利／比例，再只投影一次34位HALF_EVEN；公开P2 basis证据携原ratio、投影版本、经济修订及准确来源。Strategy记录实际使用的投影及引用，不改P1算法或旧轮；Trading最终以原精确值核金额／正净利／保护价，投影临界值不能放宽执行保护。真实资产数值不为此降成34位源事实。

### 4.2 买入与必要份额

正常买fill grossBase=b、quote=c、BTCfee=f，则真实净BTC=b−f，成本c；同一BTC费已减数量，不另加USDT费用。费用未全知时可存gross资产分量，但不能把净量／成本basis标最终可自动卖出。多个fill沿原logicalBuy，首次真实成交只计一次；原share尚未建立追踪且未开始卖出时按可证当前管理状态合并，已建立trackingEpoch（含未激活）或开始卖出后新到账另建share及新basis，不继旧H。

份额归属由原成交和当时管理边界证据固定。Trading在门内经Strategy公开快照取得trackingEpoch／activation／退出阶段引用并交Portfolio；Portfolio不反向导入Strategy。不确定某迟到fill当时能否合并时保存事实、待证归属，不拿当前是否追踪／激活重写历史。更正沿原分配关系，不重新分仓。

### 4.3 部分退出与确定分配

对一份额退出前真实剩余数量Q、剩余成本C，本次准确实际减少q：若0<q<Q，结转`C_exit=C×q/Q`，余成本`C−C_exit`；若q=Q，直接结转全部C，数量／成本同时精确归零，不积累无限小假残差。q>Q或成本来源冲突保留真实asset事实并保护，不能截q或以非负CHECK拒收。q包含该份额实际负担的BTC费时只减一次，不能先按成交q扣量、再在同一向量重复扣费。

结算单位为原真实fill及其有证share子分配，不按消息、数据库事务、order摘要或收款批次合并。已有多share原分配优先使用来源明确的quantity/quote/fee分量；只有原固定分配集合和数量关系可证时，quote／USDT费等按真实匹配量比例精确分为ratio，最后一子分量取总额减前面之和，合计严格等于源总额。childId及ordinal首次固定，不按成本高低或到达顺序挑份额。

BTC等资产费若要分到各有限decimal share数量，须有来源明确分配，或有证资产最小记账单位u及原分配数量：把源费换成整数单位，按精确比例取各整数下界，剩余单位按精确余数降序、并列按原ordinal分配；结果及u证据随allocationRevision保存，合计等于实际源费。交易LOT step不能代替扣费资产记账单位；原fee非u整数倍、精度／归属未证时分配待核，不猜精度。此规则仅落实已有分配，不授权主动拆单、手动拆仓、合仓或跨logicalBuy摊成本。

经济顺序使用可证业务前序。相同时间且顺序不明不靠UUID排序改变成本分类；相关目标待核，独立不依赖顺序的分量继续。小于可交易步长／名义金额仍保留实际q和C，不设“可忽略尾差”资金阈值。

### 4.4 正常卖出守恒

普通USDT扣费且可证净回款N≥0时，原结算成本C、毛回款G、实际USDT费F，`N=G−F`；回收本金`P=min(C,N)`，留存盈利`L=max(N−C,0)`，已实现净盈亏`R=N−C`，现金增量`N=P+L`。C、P、L、R可为精确ratio；G/F/N源总额无损。累计R不是额外现金。非预期负净收入／异币或分类不明不能硬套本式，实际资产照存，依赖分类待核。

同份额两fill成本各500、净550与450：分别P500/L50/R50和P450/L0/R−50，合计本金950、盈利50、R0、现金1000。不能按整order净额改成P1000；固定预算1000仍本金不足。可周转本金不会因有盈利就补足，真实亏损只恢复实际可回收量；无利润转本金／手动复投入口。

<a id="application"></a>
## 5. 原application与可靠差额

### 5.1 一个根、分量目标和前序

application根由`scope＋复合fillRoot`永久唯一，Portfolio首接纳时分配ID。费用补充、可靠correction及share分配修订都推进此根，不因payload hash变化另建应用。每个目标包含：实际各资产变化、share净数量／成本、reservation消耗／释放、principal/profit/pending分类、累计及日损益、firstFill／计数事实、组责任和风险有效性；`knownMask/finalMask`说明哪些分量可证、哪些不能用于新动作。

原修订记录`sourceFactRevision/hash、allocationRevision、economicPredecessors、expectedAppliedRevision、targetVector、appliedTargetVector、correctionId、causeRef、affectedShareSet、closureDigest、resultHash`。新目标必须是同原事实的可证后继，不能仅凭数字更大覆盖；已知旧祖先重送返回原回执，新增效果0；同键异内容CONFLICT，缺前序PENDING_EVIDENCE。

当前可应用差额逐分量为`delta=T_new−T_applied`，只对已可靠确定分量求差。旧final被新证据推翻但新target尚不可信时，不把旧target删除归零；保存失效原因，受影响可用量保护，等待能证明的新目标。毛收入已应用而fee未知时，现金进原root的pendingClassification；不能预先全部分成本金／盈利。后来费用到达，资产差额与pending转分类一起原子应用，不能再记一次毛收入。

### 5.2 事务及结果

| 阶段 | 必做工作／可靠边界 |
| --- | --- |
| 准备 | 经公开接口读取原事实及成本前序一致视图，纯算固定目标或相关更正闭包；保存/携完整来源修订，不在写锁内查询网络 |
| T-ECON | 真实门→完整operation锁集合→所需上游锁→Portfolio资源／application。核原root与当前前序，原子写应用修订与delta、实际资产、份额数量／成本及basis、预占／组责任、资金分类／累计与日损益、firstFill与额度投影、风险失效／触发和可靠结果。全部成功或全部回滚 |
| 提交成功 | APPLIED附applicationId/appliedRevision/resultHash/component masks；未决分量可返回PENDING_EVIDENCE及已应用范围，不能暗称全部结算完成 |
| 重复 | 相同原键／修订／内容返回ALREADY_APPLIED及原结果，delta0，不重新记费用或次数 |
| 提交未知 | RESULT_UNKNOWN只属于调用者知识；取同根及相关原资源排他锁后新READ COMMITTED核原修订／结果，锁不可得继续待核。查无不能先重建新root或把余额重算一遍 |
| 回执丢失 | Trading保留原待交项，查询Portfolio原root或重交原修订；可靠原结果返回后另事务记Trading回执，Portfolio不反向写Trading表 |

外部有证成交可没有QSP reservation；校验Account归属引用及Portfolio原share/cost，仍同一入口。来源未足时真实Trading事实保留，不能补造预占／初始成本。实际负担超过资源时允许真实有符号差额，available为受限且非可花负余额，禁止任意资金配平。

<a id="corrections"></a>
## 6. 费用迟到、真实更正与第三资产

| 固定情形 | 原目标→新目标与差额（USDT） |
| --- | --- |
| A：C1000，G1100，fee未知 | 可证实际毛现金+1100进入pending，不虚报最终利润；成本／BTC减少等独立可证分量沿原root。fee10可信后：净现金1090、P1000、L90、R90，资产差−10；从pending转最终分类而非再加1090 |
| A续：fee10可靠修为5 | 新净1095、P1000、L95、R95；只加现金5、L5、R5，P差0；同correction重复全0 |
| B：C1000，原N900修正1010 | 原P900/L0/R−100/现金900→P1000/L10/R10/现金1010；差P+100/L+10/R+110/现金+110，不把110全算盈利 |
| C：N1100不变，C1000修正1050 | 原P1000/L100/R100→P1050/L50/R50；差P+50/L−50/R−50/现金0。分类更正不伪装外部再次入金 |

更正保存旧事实及新证据，原root/child身份不变。发生历史成本／数量／分配修订时，从最早受影响basis沿已存可证经济前序计算受影响退出及剩余成本的新目标，形成确切闭包；不重新运行历史Strategy、不重新决定历史share合并，也不重放交易所请求。锁外纯算，门内锁完整受影响资源集合，核全部源／前序／头修订后在一次T-ECON提交闭包全部差额与当前头；中途失败全回滚，不逐页提交一半却放行资源。集合变化就废弃计划重算；无法有界完成则保留待核及保护，不截断依赖。后续用回收本金买的另一独立logicalBuy不是原成本链，不回改它的真实买入成本。

已占用本金或已退出盈利因更正短缺时，事实仍入账，展示差额、原已退出／已承诺责任及当前不可分配范围。尚未H的依赖动作失效，经证明后撤回预占；可能已H先查原责任。不会自动借其他盈利／资产、追回提现、要求补钱、撤所有旧单或强制清仓。已有取消只有原准确授权成立才执行。

第三资产费用采用实际资产向量及可靠历史价值两个维度。例如卖出成本1000、毛USDT1100，真实另扣0.01 BNB，历史价值3 USDT：实际变化是USDT+1100、BNB−0.01，绝不是USDT+1097。价值3仅是已发生经济费用的衡量，不能额外虚扣现金；若BTC费已经体现在数量减少／成本结转，也不能再重复计同一经济负担。历史价值缺证不拿当前行情猜；已发生负担只计一次。

**需具体事实才能裁决的分类边界：**上述BNB若来自未授权个人余额，或已退出盈利修正后需用另一资金来源补足，现有选择未定义资产来源与本金／盈利怎样承接。记录实际例子、缺失的来源／分类、影响范围；推荐保留原真实asset和待核分类、限制依赖资金，取得可核历史凭证并由Human另行确认所需分类。未有实际案例不启动新审批，不默定借贷、补偿、自动认领或转本金政策；不阻无关可靠事实及既有正常USDT结算。本批未发现必须改P2-01正文的已证错误。

<a id="risk"></a>
## 7. 资金保护、净值及恢复

### 7.1 日额度、亏损和锁存原因

业务日固定Asia/Shanghai，绝对记录UTC；按真实成交时刻归日，补查发现时间不替代。当日买入金额为该日真实买入USDT支出加当前可能继续成交的未用买入承诺；同一承诺只计一次，未知保留，原自身预占复核不双加。首次真实成交产生该logicalBuy的一次买入计数，零成交不计；可选日次数默认关闭。未首次成交但仍可能形成一次买入的承诺占一次预留次数，跨日仍计当前新动作准入的在途责任，不能借换日重用；已有首次成交的同logicalBuy后续fill不再加次数。金额按各日真实fill分归，未知业务日的潜在影响不能视作零。

可靠更早fill或修订更新当前日／历史日派生用量和firstFill依据，不改旧Strategy轮。日金额用尽只拒新买，次日核当日真实用量和未完承诺再判断；不自动升级事故。日已实现净亏损按当日原结算R代数和的负部比较已生效阈值，迟到费用／更正回原业务日并重核当前相关保护；缺费不伪造无亏损。现有当日之外损失仍影响权益和总回撤。

当日已实现净亏损、资金回撤和已启用总浮亏达到原配置条件时，各自保存原因、阈值／事实修订／触发证据，停止新买；总浮亏默认关闭；启用时对全部受管持仓未实现盈亏先作代数和，再取其负部核阈值，不把每个亏损仓绝对值相加；所需行情／成本缺证保持受限。亏损／回撤等保护须当前条件可靠合格且本人明确恢复，价格回升、跨日、加钱、换策略或放宽配置均不自动清锁存。主动停买另有本人恢复原因。普通本金不足只是本次不可买，不凭空新增比例、闲置额、BTC敞口或待买数量四项配置；提醒阈值不新增默认。

### 7.2 权益与现金流中性

权益`E=受管现金＋全部真实持仓当前参考市值−尚未计入余额的已发生负债`。锁定、尾量、留存盈利仍在资产内；成本不再相加，预占／locked只表示可用性不减第二次，未发生退出费不提前扣。缺价格／费／来源标相关风险快照无效，不能填0更新高点或放新买。预计退出净利另扣预计退出费并对应同份额成本，不能与E混用。

沿现有正式评估默认15秒可配置节奏，以及成交、费用、资金变化和发送前必要检查更新；不建立新高频权益采样配置。价格、经济、配置修订和真实使用值构成riskRevision证据，复用P1正式输入或必要事件依据；不保存每仓每根曲线，缺历史证据不能以现在价格重造过去高点。

内部计量份数U、单位净值v及历史高点H使用精确ratio，均为Portfolio风险表示，与Strategy浮动H分开。首次且仅首次可信E0>0时`U=E0，v=H=1`；普通观测U不变，`v=E/U，H=max(H,v)，drawdown=max(0,(H−v)/H)`，按实际已选阈值精确比较，不用显示百分比。E≤0仍保存真实亏损，U>0/H>0时数学回撤可≥100%，不截断掩盖。

授权外部资金流F（增加正、减少负）要求同一当前经济及行情依据下E−可信、U>0、v−>0且资源合法：`U+=U+F/v−，E+=E−+F`，故`v+=v−`，H不变。现金／分类、flowRef、E前后/U前后、v/H及依据、风险修订和operation回执共同提交。调整前后成交／费用或价格依据变化使预览失效，重取当前预览，不用两次不同价格把资金流算成收益。

例：初始10000，U10000/H1；亏至8000，v=4/5、回撤1/5；加4000后E12000/U15000/v4/5，回撤仍20%；再合法减4000恢复E8000/U10000，仍20%。调整不解停买锁、不增加组或重置本金历史。完全合法退出且全部资产／负债／责任已零时可U=0，保存退出前v和H为零规模锚；以后合格新增资金按`U=F/v_anchor`接续原v/H，不重置为1。v≤0或所需锚缺证时无法证明中性调整，该调整不生效，真实损失仍接纳；负债／责任全部清零的要求仅用于完全退出归零／零规模再启用分支。普通U>0、v>0且E可信时，有持仓或有效委托不一概禁止调整，仍按可用现金、已核负债及原授权处理。不能借此发明补资修复政策。

仅成本标签更正而资产不变时E/U/H不因分类改变。真实资产更正可能使旧资金流锚或高点依据失效：保留旧观察和当时判断，沿原保存的价格及事实修订计算可证派生修正，不补停机行情／猜新高点。只有受影响历史及竞争高点依据完整才更新当前可信净值；不足则标NAV/H待核，保护依赖的新买／调整，不以当前余额重设起点。已触发保护不会因派生修正自动解除；涉及尚未定义的重大分类仍按§6交Human。

### 7.3 重启、basis与灾后

重启恢复原初始授权及调整、实际资产、本金／盈利、组cycle、预占、成本、份额锁定、firstFill／计数、风险高点／原因；缺证不初始化0。Strategy取得当前经济basis及原兼容关系，原share部分退出只按同范围比例接续，新增独立share不用旧H；Portfolio不代定峰值转换。费用修订不改旧正式判断。

灾后只读允许可证事实接纳与本地经济应用，外部发单／撤单仍0；真实旧单可能继续成交。Account完整核对及Security恢复在P2-03设计，本稿不假定旧备份能自动恢复完整来源或实际账户绿灯。只有关键依据核清及本人恢复，后续新候选才可能进入执行；原claim永不重发。

<a id="interfaces"></a>
## 8. 公开应用与查询合同

真实资金确认／解锁等需要当前Trading、Account或Strategy证据时，由Trading已有运行协调入口持门调用各owner公开服务，再传Portfolio自有命令／证据DTO；Portfolio不反向导入这些模块，也不信前端旧引用自证当前性。可保留`/portfolio`用户路径，控制器归属该协调入口并显式标识；纯Portfolio查询／不需外部依据的本地能力仍由本模块完成，全部经济运算及写入仍属Portfolio，不设root/common业务协调器。

| 能力 | 身份、前提与结果 |
| --- | --- |
| reserve / verifyOwnReservation | scope＋intent/request＋expected资源／配置修订＋准确Account证据；同事务取得原reservation或拒因，同原键同内容复用，异内容冲突；未知查原键 |
| consume / release | 原reservation及revision、原fill或可靠责任终结引用；只变相应消耗／余量，原组责任另核；无证拒释放，真实超额依旧接纳 |
| applyEconomicRevision / queryApplication | 原root/sourceRevision/前序/分量目标；T-ECON结果及完整回执，重送0、缺证待核、同键矛盾冲突；GET无修复副作用 |
| economicSnapshot / strategyBasis | 同一只读RR或等价固定令牌下的本金／组／份额／风险／basis、来源及修订；精确值及P1投影证据，不能拼接跨时点头 |
| previewCapitalChange / confirmCapitalChange | 只读影响预览；确认原operation、本人确认及完整事实修订，原子调整＋中性流＋回执；未知不重复增减 |
| lock / unlock / resumeRisk | 原operation、对象／原因、expected revisions及必要本人确认；只能清本次核合格的原因，不取消旧订单，不重新初始化H |
| comparisonSnapshot | Portfolio自有资金／资产／占用并集及应用结果、scope/economicRevision、必要证明；由Trading适配给Account，不在Portfolio反向查询Account |

HTTP及页面详见[API](../architecture/API.md#p202-api)、[FRONTEND](../architecture/FRONTEND.md#p202-frontend)。查询分可用／受限、实际／预计、已知／缺失及证据时间；不提供填目标余额、清尾量、重置未知或利润转本金命令。

<a id="verification"></a>
## 9. 固定验收设计（未执行）

沿Trading固定I1/Q1/Rsv1和复合fill身份，每分支保持原application根。纯算用例可未来做确定性单元性质检查；唯一性、锁、同事务、COMMIT未知及全部差额原子性必须用真实PostgreSQL／Testcontainers，结构验证拒跨模块私有仓储；页面用未来契约／组件／浏览器验收。本批不创建或运行这些业务测试。

| 用例 | 固定数据、操作及注入 | 精确应存结果／绝对禁止 |
| --- | --- | --- |
| RD-06 | 1000预算、IOC fill0.002 BTC/quote200/fee0.000002 BTC；分别在fee和应用提交前后断链 | 净0.001998、成本200、买入次数1；未用800无自动补单，持仓仍占组；原application重复delta0 |
| RD-09 | 自动预占0.01，人工预览0.008，撤中成交0.004；取消未知及资金锁竞争 | 当前余0.006；旧确认不得发0.008；未知占用不释放，独立share可并存，原share数量排他 |
| RD-10 | 成本500/500、净550/450，F1/F2逐条／合批／重复／逆序到达，顺序证据相同 | P950/L50/R0/cash1000；预算1000拒绝本金不足；组是否空闲独立核责任，不按order净额变P1000 |
| RD-11-A/B/C | §6三个固定向量；每次在资产、成本、分类、回执写点故障及COMMIT丢ACK | A先pending，fee10→5差cash+5/L+5/R+5/P0；B差100/10/110/110；C差50/−50/−50/0；全部原根，重复全0，任一失败无半分类 |
| P202-P-FRACTION | Q3/C1，三次各减1，净0.4/0.3/0.3且fee齐，原业务序固定 | 每次C_exit=1/3；最终P14/15、L1/15、R0、cash1、Q/C精确0；预算1仍不足。不能0.33/0.33/0.34让分类漂移 |
| P202-P-LINEAGE | Q2/C1000，两次各卖1，净550/450；原C可靠改1100，逐处故障／ACK丢失 | 原各成本500改550，最终P1000/L0/R−100/cash1000；差P+50/L−50/R−100/cash0。两原root及剩余链一次提交，重复0，不改后续独立新仓成本 |
| P202-P-ALLOCATION | 一fill两个原share分配量1和2，quote1；另支BTC fee为3个有证记账单位；重复、修订及同时间顺序缺证 | quote成本精确1/3与2/3，fee单位1和2；另测fee1u→子0u/1u，修2u→1u/1u，子差+1u/0u、root差+1u、重复0；权1/1且fee1u由较小原ordinal得1u，逆到达不变。不明顺序／精度不猜 |
| P202-P-THIRD | C1000/G1100/fee0.01BNB，历史价值3；缺值／缺BNB来源／已退出盈利三分支 | 实际USDT+1100/BNB−0.01，仅一次；分类待核范围可见，不虚扣USDT3、不借款／认领／补钱；可靠事实不因超预占被拒 |
| P202-P-NAV | E10000→8000→授权+4000→−4000，原operation重复；合法全退出再增加；fee仅改C及改资产两支 | v4/5及回撤20%不变、U10000→15000→10000；重复流0。零规模锚保留；仅C不改E，资产更正重核锚，缺证不重设H |
| P202-P-DAY | 测试限额1000（非默认）、原预算1000，上海D日23:59:59 fill200余800；D+1 fill300余500后有证终结；另零成交未知跨日、费用后补及次数开关 | D日金额用量200+800=1000，D+1用量300+500=800，可靠终结后300；logicalBuy次数只归D日1次。零成交未知跨日预留1000和1次；保护不因跨日／放宽自解 |
| P202-P-CAPITAL | 本金1000并发买1000／减少500；已占组数高于新target；锁logicalBuy后新到账及组复用 | 二者不能按旧预览同成功；不强平超目标组；同逻辑新share继锁，新cycle不继锁；预算/容量变化不改变cash或旧预算 |
| RD-08/12、IRR-005 | Trading事实／待交保存后重启，Portfolio已提交回执丢失；未知订单、fee缺失、旧备份缺本地授权 | 原应用可查且重复0；本金／组／成本／锁／计数／H不重置；缺证不由外部余额猜；灾后发单0撤单0，Account全核对留P2-03 |
| P202-P-P1／L15／L16 | 预算1、C=1/3、预计净收入1，精确P=2/3，原金额目标T0=2+10^-35，精确T=T0/3；另旧轮后fee更正、两scope同shareId、清日志／比较 | P1 34位投影可能形成通过候选，但精确P<T，Trading外发0；原精确／P1实际H证据可追。旧轮不改，可变状态隔离，日志／比较不动经济事实 |

<a id="handoff"></a>
## 10. 覆盖与后续责任

| HBP计划项 | 主定义及验收 |
| --- | --- |
| POR-01、14 | §§2–3、7–8；运行中资金／容量竞争、NAV向量 |
| POR-02、05、16 | §§2–3、5；RD-06/08/09/12，预占／份额／原组责任 |
| POR-03、12、13 | §7；NAV／日损失／浮亏保护、重启及本人恢复 |
| POR-04、06、07 | §§4–6；RD-06/10/11、精确分数／成本链／第三资产 |
| POR-08、09、15 | §§3.3、8及[前端增补](../architecture/FRONTEND.md#p202-frontend)；人工／锁定／可用性 |
| POR-10、11 | §§7、9及[恢复增补](../architecture/RECOVERY.md#p202-recovery)；日界／未完额度／恢复 |

IRR-002由预占及Trading唯一发送联合覆盖，IRR-003由精度／费用／成本及差额覆盖，IRR-004保持准确适配未证保护，IRR-005由持久待交／回执／Account交接覆盖；适用PLAN-015/L15临时日志不成为经济来源，PLAN-016/L16订单摘要和退出／basis主线保持，L16-03比较只读。

已确认产品口径标`QSP_CONFIRMED_CHOICE`，本批具体类型／锁／事务／算法及故障夹具为`IMPLEMENTATION_UNVERIFIED`。机制资料为`OFFICIAL_DOCUMENTED`：[Java BigDecimal](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/math/BigDecimal.html)的精确有限小数及非终止除法限制、[BigInteger](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/math/BigInteger.html)的整数／gcd能力、[PostgreSQL NUMERIC](https://www.postgresql.org/docs/18/datatype-numeric.html)的无约束scale及实际容量限制支持本数值设计，不等于本项目验证或版本锁定。实际账户／费用／资产精度／过滤器仍`ACCOUNT_UNVERIFIED`。

N2设计在本稿闭合正常路径、原分配及可靠更正；特定第三资产分类缺决定仍按§6保护并具体提请Human，不伪造正常结算。N3完整Account有界核对、比较令牌及恢复和N4实际能力验证留后续授权；P1工程未验保持。本批与Trading及四份跨层增补联合送独立审核，不自动进入P2-03、开发、main或真实账户操作。
