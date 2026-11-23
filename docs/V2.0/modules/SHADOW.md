# QSP V2｜Shadow 实时模拟模块规格

> **文档 ID：V2-SHADOW-P303｜修订：r01｜状态：CONFIRMED / P3_03_HUMAN_PASS。**
> DOCS_ONLY / P3-03；编制起点 `docs/replan@cf124a2b3ca0273f92763251488ffb5d957c4494`。Human 已接受准确提交 `cf11e7d9f980bcba1c9c33c2103d6c1c309f197e` 上的独立审核 `PASS_WITH_NOTES`，正式批准 Shadow r01 及四份 p303-r01 文档技术设计 `P3_03_HUMAN_PASS`。本次仅记录文档设计验收，技术正文和修订不变；工程测试仍未执行，未来测试全部 NOT_EXECUTED，P3-EXIT 尚未启动。当前授权与停点见 [STATE](../history/STATE.md)。

[概览](#overview) · [使用与启动](#start) · [判断和观察](#observe) · [模拟经济](#execution) · [四类控制](#controls) · [恢复与固定版本](#recovery) · [异常终止](#abnormal-termination) · [结果历史](#results) · [跨层交接](#handoff) · [未来验收](#acceptance)

<a id="overview"></a>
## 1. 用途、能力与边界

Shadow 用实际接收的公开实时行情，观察一份固定策略如何作正式判断、管理本人指定的虚拟资金。它可以无真实账户独立使用，也可与一个实盘并行；本地同时最多一个活动 Shadow。流程是选择合法策略与虚拟条件，检查和预览，本人确认启动，观察判断／订单／经济结果，按需要停买、暂停、停止或终止，再恢复同场或明确新建。

| 能力 | 本稿主定义 | 用户获得的结果 |
| --- | --- | --- |
| SHD-01 创建及单活动资格 | [§2](#start) | 准确版本与条件、原启动身份和可靠唯一名额，不重复本金 |
| SHD-02 实时正式判断及观察 | [§3](#observe) | 实际接收、可知与处理顺序、正式无动作原因、迟到和中断可解释 |
| SHD-03 模拟执行与独立经济 | [§4](#execution) | 同一模拟模型、原订单／成交／费用及一次核算；与真实出口隔离 |
| SHD-04 四类控制与恢复 | [§5～6](#controls) | 明确哪些新动作停止、哪些旧单仍可成交、何时可恢复或释放名额 |
| SHD-05 固定版本及新场替代 | [§6.2](#fixed-version) | 同场不切版；换规则先收口，再独立起步，旧结果保留 |
| SHD-06 结果与历史 | [§7](#results) | 盈亏、未卖仓、输入质量和未核责任并列，不伪造连续性 |

**依赖：**Market 提供实际内容、来源、完成／覆盖与接收证据；Strategy 唯一管理版本、指标、三态信号、机会、退出和可信峰值；Trading 唯一实现隔离模拟执行；Portfolio 唯一维护虚拟资金、预占、成本及经济应用。Shadow 仅组织场次、实际边界、控制与结果，沿 [SYSTEM](../architecture/SYSTEM.md#modules) 的公开接口，不直接写其他模块私表、不导入 Backtest 内部执行器、不增加第八业务模块或恢复平台。Account 私有事实、真实密钥与真实发送许可不是模拟前提。

**风险与限制：**执行采用 [SIMULATION r01](../contracts/SIMULATION.md#overview) 的完整后续秒 close 代理及全成／零成近似，不能证明盘口流动性、实盘成交率或盈利；迟到、断连及暂停使本场观察不连续。异常终止可结束执行资格但保留不完整结果和经济未核。旧 Paper 评分平台、Campaign、热切版、容量池／滑点／流动性分次撮合均不进入本稿。

现行产品来源为 [Shadow r04](../history/workspace/planning/qsp-shadow.md)、[Backtest r03](../history/workspace/planning/qsp-backtest.md)、[COMMON](../history/workspace/planning/COMMON.md)、[总览](../history/workspace/planning/PRODUCT-OVERVIEW.md)。[PLAN-013](../history/DECISIONS.md#plan-013) 固定最终观察规则；[PLAN-016](../history/DECISIONS.md#plan-016) 精确替代 PLAN-012／013 的 Shadow 场内切版／暂停待应用部分，其他既有确认保持。[HANDBOOK-PLAN r11](../HANDBOOK-PLAN.md#coverage) A.7 的 SHD-01～06 与 [测试责任](../HANDBOOK-PLAN.md#testing) 在 §9 对应，不重编号 RD。

<a id="start"></a>
## 2. 使用与可靠启动（SHD-01）

### 2.1 选择、检查、预览与本人确认

1. 在 Shadow 入口选择 `purpose=SHADOW` 的合法已保存内容；其他用途先由 Strategy 原复制流程形成独立 SHADOW 策略。准确引用 `strategyId/versionNo/contentId/contentRevision/contentHash`，已有 FIXED 再含 `versionId`。未保存、已放弃、非法或 ARCHIVED 内容不能启动；DISABLED 按原含义限制新买入，预览明确且不静默启用，使用者需要启用时走原 Strategy 操作后重新预览。
2. 本人填写初始虚拟 USDT、固定预算及目标组数；Portfolio 核本金、完整预算、组容量和风险条件，留存盈利／浮盈不能补新买预算。从空持仓开始，不读真实 free／locked。整场不提供充值、提款、利润转本金或改预算／组数入口。
3. 固定模型／程序／组件修订、两个必填测试费率、精度／tick／step／最小量额／费用单位、输入来源规则与初始化需求、15 分钟框架及实际 `scheduleRevision/anchorAt/interval`。默认间隔 15 秒，可配置且不强制 UTC 相位；费率和量化合法性全部调用 SIMULATION，不复制公式。
4. Market 按原需求准备当前适用内容：无恢复对象沿现行当日起点，不统一补 N 根预热；恢复对象需要的更早完整根与细片段按实际需求取。能力不支持、缺口／失效、指标样本不足分别列明；检查／预览只读取已有需求和内容，不因 GET 隐式下载。需要取数时显式沿 Market 原有界准备流程。
5. 只读预览列准确版本、源稿自动固定影响、本金和组、固定条件、实际输入起点／能力／缺口、当前活动名额及原操作、代理价格风险和运行限制。本人确认完整摘要后提交一个原 `SHADOW_START`；预览不是占位或授权永久有效，写时重新核修订及影响。

已保存合法 DRAFT 可沿 Strategy 自动固定规则，在原启动子操作下固定准确 SavedContent，继承已有 versionNo、释放该稿 DRAFT 名额；成功后修改须创建下一号稿。不存在手动 freeze、无来源固定版本或 pendingApplication。准备未知查原子操作，已经成功固定的版本保留，启动失败不回滚其历史。固定版本和正式运行条件只允许一次绑定，不能用最新稿补未知。

### 2.2 身份、初始化与活动资格

`shadowRunId` 与 `businessRunId` 是**同一个稳定 UUID 的两种字段名称**；两者同时返回时必须相等。`scope=(SHADOW,businessRunId)`，另有 Strategy `scopeId` 与 Portfolio `capitalScopeId`，均唯一归本场。服务端固定 `executionDomain=SIMULATED`，客户端不能选择真实执行域。`startOperationId`、固定／初始化子操作、控制修订、执行者代次与 `activeSlotKey=LOCAL_SHADOW` 形成可靠关联。

[持久化 §14](../architecture/PERSISTENCE.md#p303-model) 的单行活动资格及同库事务是唯一性权威：确认受理时原子登记原启动、PREPARING 场次和占槽，后续固定与初始化均沿原键；Portfolio 本金／组／空仓回执、Strategy 原 scope／固定版本及 run 关联在 S-INIT 同事务保存；随后 S-ACTIVATE 核齐原结果和执行代次，再可靠发布 ACTIVE 与原启动成功回执。未齐全不进入 ACTIVE。进程内锁、页面状态、租约或心跳只能辅助，不能证明活动名额空闲。

双进程／双窗口创建时只一个启动取得名额；同原操作查原场，其他操作返回已有活动场及占用原因。PREPARING、停买、暂停、停止、TERMINATING、恢复待核、保存未知、尚未收尾全部占名额。当前为空的普通查询不证明另一未明启动失败；后端仍需同锁检查，浏览器不换新 operation 重试未知动作。

启动准备失败时先核原固定／初始化子操作。只有原路径封闭、初始化可证没有业务效果，才同事务保存 `FAILED / START_FAILED_NO_EFFECT`、完整原因及原回执并释放本场资格；固定成功制品仍保留。初始化已成功或未知不得按此释放，沿原场核查／终止。启动完成是原初始化与执行代次可靠成立，可能处于 WAITING_INPUT／WAITING_RESOURCE，不承诺已经产生第一轮。关闭页面不撤回启动或停止后台。

### 2.3 分开表达运行和结果知识

| 维度 | 字段与含义 |
| --- | --- |
| 场次生命周期 | `runState=PREPARING/ACTIVE/TERMINATING/TERMINATED/FAILED`；FAILED 只有可靠封闭终态才使用，并带 endReason，不把暂时故障直接终态化 |
| 自动模式 | `autoMode=RUNNING/PAUSED/STOPPED`，保留 `buyBlocked` 及独立原因；暂停／停止不等于终态 |
| 许可与保护 | `availability=READY/WAITING_INPUT/WAITING_RESOURCE/WAITING_CHECK/PROTECTED`、affectedObjects/reasonCodes；按依赖限制，不抹独立可信结果 |
| 控制结果 | `controlState=REGISTERED/PROCESSING/COMPLETED/REJECTED`，另有请求序／生效序及实际 effect；COMPLETED 只证明该动作承诺的范围 |
| 结果知识 | `knowledgeState=KNOWN/UNRESOLVED`；提交未知带原 operation／owner 引用，不能伪造领域失败 |
| 执行准入与终态 | `executionAdmissionState=OPEN/DRAINING/SEALED`、closureRevision、executionClosed、terminalResultRef、slotRevision／generation；DRAINING禁新请求但可收尾，SEALED禁全部业务推进且仍占槽，只有可靠终态事务才executionClosed=true并释放；经济未核另列hasUnresolvedFacts |

<a id="observe"></a>
## 3. 实时判断和合法观察（SHD-02）

### 3.1 实际输入及正式顺序

时间、完成、细根聚合和可知性唯一沿 [MARKET-DECISION](../contracts/MARKET-DECISION.md#overview) 与 [SIMULATION §3／§5](../contracts/SIMULATION.md#input)。保存源时间单位、半开范围、实际值、source／received／validated 时间、接收 epoch／序号和原处理序；一张 hash 或 receivedAt 不足以证明当时可用。当前未完成秒的最终值和未来 15 分钟终值不可提前读取。可靠真实无成交、缺行、失效／冲突、样本不足各有原因及受影响范围，不以零或旧 close 兜底。

每场单路排序：先处理合法旧观察／委托及可证经济交付，再以一致业务快照固定本轮 Market、Trading、Portfolio、Strategy、版本、调度和控制依据；Strategy 沿 A 冻结、C 全组提交、D 完整查询推进正式判断，最后 Trading 复核当前资格接纳候选。快照前已核回款可用；本轮新请求回款／新仓只供后轮；每轮最多一新逻辑买入。执行秒观察不产生另一套策略判断或峰值。

实际快照冻结边界本身须可靠保存，包括后续 HOLD／UNKNOWN／无动作轮；C 失败也不能让已可靠固定 A 的历史边界消失。尚未结束目标不被此前快照提前判缺失；目标完成后首个实际固定快照、已生效控制或已推进处理顺序可封闭旧观察。暂停／停止无正式快照时不能造墙钟截止或空正式轮。

### 3.2 RD-13 的实时迟到固定算例

共同夹具为原订单首目标 `[16,17)`，后续实际正式快照在 **17.200** 固定；同一分钟内秒数，不是另设延迟参数。

| 实际事实 | 本场处理 | 禁止解释 |
| --- | --- | --- |
| 17.150 收到、完成核验且原顺序可证合法 | 旧单先观察、Trading 保存原结果／费用，Portfolio 可证应用进入后续快照 | 仅比较收到时间，忽略控制、校验或未完成应用 |
| 17.250 才收到，17.200 已固定快照，包括无动作／UNKNOWN | 不补旧成交；IOC 受限，GTC 留责任，只处理未来合法观察 | 倒插 fill、重写旧资金／判断、因无买卖便延后截止 |
| receivedAt 为 17.150，但校验／处理顺序不能证明 | 按尚未明或已失资格分别待核／受限，保持原责任 | 把“早收到”当原处理已经完成 |
| 暂停，无实际快照且无其他顺序封闭 | 在线合法旧观察仍可处理；未判明目标继续待核，可靠缺失／断连依共同合同收口 | 用原计划 17.200 或任意超时虚构快照 |
| 断连后补历史拿到完整目标 | 可按合法需求重建当前基础，旧目标不再补成交 | 把现在下载成功写成当时实时接收成功 |

同边界控制和观察先后不可证时，沿 SIMULATION 固定**合法旧单观察先、控制后**；已可证取消先于观察则不再成交。首先判断观察资格，不能借“观察先”使迟到输入合法。保存 `boundarySeq/processedSeq/effectiveSeq` 与原依据，序号不能由线程到达或盈利结果重新排序。

Shadow 成交 `businessAt` 为 Trading 在原顺序实际合法处理观察并形成事实的生效时刻，随原事实可靠保存；不是目标名义结束、仅接收时间或重启／ACK 时刻。Strategy 首次成交、冷却／桶／计数与 Portfolio 业务日共用原值，业务日仍沿 Asia/Shanghai；读回不重新归桶。

<a id="execution"></a>
## 4. 模拟委托、经济与真实隔离（SHD-03）

算法与经济公式仅引用 [SIMULATION §4](../contracts/SIMULATION.md#orders)、[ORDER-ECONOMICS](../contracts/ORDER-ECONOMICS.md#overview) 及 [Portfolio](PORTFOLIO.md#application)。本场只交接原意图／请求／预占、原模拟单与固定首目标、观察、原 fillRoot／费用、delivery、application／ACK；Trading 是唯一成交根，Portfolio 是唯一账本。

| 交接要求 | Shadow 落实 |
| --- | --- |
| 来源与执行域 | 自动 `sourceKind=AUTO_BUY/AUTO_EXIT` 引原 COMMITTED candidate／round／decision；人工 `MANUAL_EXIT` 引本人原确认，互斥且唯一。executionDomain 与来源是独立维度，所有分支核 SIMULATED＋SHADOW＋同 businessRunId |
| 条件与订单 | 模型、费率、过滤器／精度及本场计划固定；IOC／GTC、全成／零成／观察受限、首目标及以后合法秒处理全部沿共同合同；close 只是限价判定代理，原限价记账 |
| 费用与核算 | 买费 BTC、卖费 USDT，测试费率与零费假设明示；原费用量化后固定，不重复舍入。预占、成本、本金／盈利、尾量与原组责任沿原 Portfolio 精确合同，不另算余额 |
| 人工部分持仓卖出 | 本人指定当前 share 的合法数量和限价；该模拟 GTC 委托仍全成／零成，可亏损。普通停买／暂停／停止可用，终止或禁全部新单保护不可用；不套自动利润门槛 |
| 数量互斥 | 同份 BTC／资金的自动、人工和未知责任排他；尚未可靠建单的自动意图按Trading原人工优先在同资源事务结束资格并交接可证余量；已建有效单须本人确认准确撤核，再读实际余量重新预览确认；建单未知先核原键。不得自动缩量、确认旧数或同时成功预占 |
| 一次效果 | 原 request/order/observation/fill/fee/delivery/application 身份不变；重启／重复接收只返回原结果或交付原待交结果。应用已成 ACK 丢失只补原 ACK，原更正按有据修订差额一次生效 |

真实、Backtest 和不同 Shadow 不共享本金、组、预占、持仓、成本、盈利、计数、峰值、订单或控制；仅可共享兼容只读 Market 内容与同一计算／执行代码。所有模拟路径（含恢复、人工、撤核和异常终止）拒绝真实 accountRef／credentialRef、真实订单身份、私有账户事实与跨场引用。真实发单、真实撤单、私有 API 与密钥访问次数必须全部为零；不创建真实 OneShotPermit／claim／发送 H。Strategy 的可信峰值 H 仍是原策略术语，不是发送资格。

无虚拟资产转实盘、第二资金账本／成交根、自动改价补挂／补预算或旧 Paper 部分撮合引擎。历史实际部分成交能力及订单余量责任仍保留，其存在不授权本模型新造部分流动性成交。

<a id="controls"></a>
## 5. 四类运行控制（SHD-04）

所有动作对准确原场次预览影响，由本人确认，绑定原 operation、expectedRevisions 和目标；后端核合法前态及当前事实。请求到达、可靠受理、拦截生效、撤核中及完成分别返回。已受理限制尽早在可靠控制边界拦新动作；存储不可用时本进程保守停止相关新动作，但不能称跨重启已保存或已撤清。

| 命令／合法前态 | 可靠生效及成功含义 | 旧单、人工及名额 |
| --- | --- | --- |
| STOP_BUY：ACTIVE 任意自动模式，未终止 | `buyBlocked=true`；RUNNING 时退出／必要峰值仍正常，拦所有新自动买候选接纳 | 原已建买单仍可后来成交，不自动撤单；人工仍按保护；占名额 |
| RESUME_BUY：ACTIVE 且主动停买 | 准确摘要本人确认，仅清本人该项停买原因；其他保护不解除，不改变 PAUSED／STOPPED | 不能因重连或别原因恢复顺带恢复买入；占名额 |
| PAUSE_EVALUATION：ACTIVE＋RUNNING | `autoMode=PAUSED`，不产生新正式判断或新自动请求，封旧未接纳候选；原轮先核后收口 | 旧单合法观察仍可成交，人工可用；不补峰值／机会；占名额 |
| RESUME_EVALUATION：ACTIVE＋PAUSED | 核原轮、版本、状态、输入、已成经济及保护后，确认接续 RUNNING；原 buyBlocked 保留 | 从当前合法边界恢复，不补暂停轮；占名额 |
| STOP_AND_SETTLE：ACTIVE＋RUNNING／PAUSED；STOPPED 原处理中可查询接续 | 先令 STOPPED 拦新自动动作，再核原请求，撤核自动管理范围的正常零成交有效订单；规定范围收口才 COMPLETED | 既有部分成交有效余量默认保留，人工订单不一概撤；保留单仍可能成交。正常人工结算可用；仍可恢复且占名额 |
| RESUME_RUN：ACTIVE＋STOPPED，停止收尾已核且无冲突未决 | 本人确认原场中断／已成事实／保留订单后 RUNNING；仅恢复同场，不自动清 buyBlocked 或其他保护 | 不重建已撤单或本金；保留责任继续；占名额 |
| TERMINATE（NORMAL）：PREPARING／ACTIVE，或原 TERMINATING 核查 | 先禁全部新策略与人工请求，可靠进入 TERMINATING；撤核本场**全部**未成交余量，含人工与保留历史部分余量；原成交、费与应用核清才 TERMINATED | 不强制平仓；保存未卖仓及准确终态结果，永久封原执行，原子释放本场名额；不可恢复 |

重复同键返回原控制结果；同模式已经生效的新操作只能有证返回 ALREADY_EFFECTIVE，不重复撤核／计数。恢复类动作在 PREPARING、TERMINATING、终态或相关保护未核时拒绝，不能按按钮覆盖状态。STOP_AND_SETTLE 中尚有未知撤核时不能恢复新自动动作；TERMINATE 与未决控制关联，同锁核原结果，不抹原 payload／回执。

停止撤核先固定当前自动责任集合及子操作身份，包含已接纳但建单未知的自动请求；新自动请求先被可靠拦截，不能遗漏在途原责任。正常零成交判据必须可证，查无不能按零撤；既有部分成交的保留规则不妨碍保护确失效时按原规则受控撤核。终止先封全部新请求，再枚举全部原未结请求与订单逐项收口；页间新发现原责任须纳入，不能只处理第一页。没有真实交易所 ONLY_NEW、真实撤单或 Account 私有补查调用。

撤核与成交竞态沿 §3.2。操作 COMPLETED 不把持仓、尾量或原组责任清零；停止完成不等于全部执行停止。保存未知、旧执行者未封、成交／费用／应用未明时保留对应限制和活动资格，查询原操作，不用新键重做。完整恢复及异常例外见下节。

<a id="recovery"></a>
## 6. 恢复、同版本接续与受损终止

### 6.1 三类正常恢复

| 场景 | 核验与允许接续 | 不允许 |
| --- | --- | --- |
| 短断连／同进程输入恢复 | Market 原预算重连，核原单目标／已存观察、成交／取消、应用、Strategy 必要状态及当前合法接收边界；按原获准模式自动接续 | 用历史补取撮合断连目标、把行情恢复当账目已核或解除主动保护 |
| 全程序正常重启 | 先封旧执行代次，原锁后新 READ COMMITTED 核场次／固定版本／控制／资金组／订单费／应用 ACK／计数激活 H；清旧实时行情及可重建指标缓存，按原需求重建。可信 RUNNING 可沿原模式接续 | 第二本金／组，换最新版本，重发旧候选，补停机轮／成交／峰值／连续曲线 |
| 主动停买／暂停／停止后的恢复 | 原主动状态跨重启保留；本人明确恢复相应动作，摘要列中断、旧单成交和保留单、当前输入及原版本，后端重新核相关依赖 | 自动解停买、暂停即放名额、停止后暗恢复买入或改条件 |

[RECOVERY 原正式轮](../architecture/RECOVERY.md#rounds) 全部继续有效：先核 C 是否实际提交；完整 COMMITTED 返回原 IDs，不重算；PREPARED 在实时恢复按原规则 ABORTED，逐 expected subject 留 SKIP/INTERRUPTED 并推进控制代次，封迟到 A/C；同进程 C 已证回滚且原冻结结果／前提仍合法的限定原 C 提交例外保持。旧未接纳候选失效，Trading 已接纳的继续核原订单责任。缺正式依据或固定内容则保护受影响对象，不拼默认零凑成功。

可信峰值与计数保留并标中断；当前合法判断可更新原可信状态，不填断连高点或整根 high。必要业务状态损坏／保存未知时先只读核查，不发新模拟单，不撤未核明单；可证原待交事实依相同代次保护继续一次交付，不能用余额猜成本、抹未知或重建本金。后台有限核查由原启动／控制／写失败及新证据触发，不由 GET／SSE 唤醒通用恢复。

<a id="fixed-version"></a>
### 6.2 固定版本与新场替代（SHD-05）

本场只用创建时准确固定版本。编辑或保存其他版本不改变本场，暂停、停止、重连和重启都不登记“恢复时应用”。Shadow 的场内应用／待应用入口后端拒绝；实盘 Strategy 应用／切换合同保持原样。

采用新策略、模型、费率、精度／过滤条件、评估计划或初始条件时，先依法收口旧场并确认名额可靠释放，再预览和确认独立新场。普通停止仍可恢复且占名额，不能作为新建依据；正常终止或满足四条件的受损异常终止才可结束原执行资格。新场新 businessRunId／scope／资本初始化，资金、仓、组、订单、计数、峰值、控制状态均不继承。可复制只读条件及 sourceRunId 溯源；旧正式判断、结果和未卖仓保留，不用新版本重算旧结果。

<a id="abnormal-termination"></a>
### 6.3 受损异常终止：完成操作不等于核清经济

复用 Shadow 的 TERMINATE 入口，`mode=NORMAL|ABNORMAL_TERMINATION` 必填；仅已存在受损／未核依据且不能正常核清的 SIMULATED＋SHADOW 场次可选异常模式。短断连、初次超时、资源等待、普通终止未完成、原启动确认或关页不自动构成异常授权，不建独立恢复中心。

必须同时证明：**旧执行者确已停止；原场不能再接收／推进任何模拟事件；准确终止及完整未知摘要可靠保存；本人明确接受不完整结果和未核限制。** 退出证据为协作执行者完成退出／join 或原进程确已退出，并核原事务全部终结；心跳消失、租约过期、发 interrupt 或只增 generation 均不足。所有观察、正式轮 A/C、候选接纳、经济交付／ACK、旧控制回调及自动恢复入口均须持久封闭，不能留下终态后补账路径。正常终止先DRAINING收尾；在原终止意图下的受控收口证停止后可SEALED并保closureRevision，此时仍占名额，仅可查原结果及发布准确终态。普通短断连／保存未知不能自动SEALED放弃可恢复场；四前提未齐不以封闭状态代替终止完成。

现有详情或只读终止预览返回准确 `abnormalTerminationImpact`：场次／scope／域／用途、原控制关联、run/control/slot/执行代次／安全与 owner 事实修订、旧执行者及停止／封路证据、已知／未知／受损对象、未核经济与保留资产、完整终止影响，以及仅拟释放的 LOCAL_SHADOW 资格与其归属／修订。PREPARING受损时尚未创建或身份未证的owner scope可为null，但必须列initState、initializationOperationId及NOT_CREATED_PROVEN或IDENTITY_UNPROVEN原因；已知原引用如实保留，完整未知进入摘要，ACTIVE／已证初始化完整必须有匹配双scope。正文可有界分块但完整 hash 绑定全部内容；缺项明确未知，不以摘要标题或 hash 代替内容。GET 不能为生成摘要停止执行、写封闭或释放。

本人提交原操作身份、准确目标、impactHash、expectedRevisions、`acceptIncompleteResult=true` 及 `relatedControlOperationIds`。后端同原锁复核，不接受客户端自报“执行已停”；摘要变化拒旧确认并重看影响。普通终止 T1 未知后，只有新的明确异常意图才用 T2，关联 T1，不是换键重试：先取得两原键及相关未决操作的排他、新视图核迟到；T1 已正常终态则拒 T2，T1 尚可提交则不释放。

四前提齐全后的**同一可靠提交**保存本人确认、停止／永久封闭证据、完整已知／未知正文、历史未卖仓及不完整结果、`runState=FAILED/endReason=DAMAGED_ABNORMAL_TERMINATION/executionClosed=true`、原 T2 成功回执，并 CAS 释放准确本场资格。T1 若未正常完成，保其原模式／事实，记录 `normalTerminationCompleted=false` 与 T2 关联；不把它改称普通终止成功。正文分块须先完整受保护，最终事务原子发布，不能先释放后补摘要。COMMIT 未知只核 T2 全部原子结果，期间继续显示占用／待核。

可靠完成后 `controlState=COMPLETED/knowledgeState=KNOWN`，`resultCompleteness=INCOMPLETE/hasUnresolvedFacts` 按实际摘要分列。仅释放活动资格，不清资金、持仓、预占、订单、费用、组或未知责任，不伪称已撤清／零余额。旧场永久不再接收／推进、自动恢复或修补经济；本人可独立新建，不继承或修复旧受损状态。证明不足或摘要保存未知继续占名额；本路径绝不能解除真实账户、真实订单、真实发送或任何其他运行的保护。

<a id="results"></a>
## 7. 结果与历史（SHD-06）

当前和历史详情由原 owner 查询组成，必要终态快照可靠固定，不能成为第二资金账本或恢复余额来源。

| 展示组 | 必需内容及有效性 |
| --- | --- |
| 场次与条件 | shadowRunId/businessRunId、SIMULATED／SHADOW、原准确策略版本及内容修订、程序／模型、费率（含零费假设）、精度／过滤器／代理价、初始本金、实际评估计划 |
| 实际观察 | 请求起点与实际覆盖、来源／接收质量、缺口、迟到／无法证顺序、正常／停买／暂停／停止／断连／终止时段；时间线不把暂停绘成连续正式判断 |
| 决策与执行 | 原正式轮、全部 subject 和无动作原因、三态／峰值中断、自动／人工来源、请求／订单目标／观察、成交／费用、delivery／application／ACK、限制与未知原引用 |
| 资金与责任 | 初始及可周转本金、留存盈利、实际现金／pending 分类、持仓数量／成本、预占、尾量、原组／cycle 责任；金额精确值与展示值分开 |
| 盈亏与估值 | 已实现净盈亏、未实现变化、预计退出净收益和权益分开；均给 Portfolio 原修订、估值时点／PriceEvidence、有效范围及不能计算原因；未知 null＋原因，不补 0 |
| 终态 | 截止时未卖仓、成本、预占／尾量／费用及原未核责任固定快照；缺有效估值则受限，后续行情不能重算旧终态。正常终止也不要求持仓为零 |

曲线仅展示可证估值点并标覆盖与中断；暂停、断连、输入缺失期间不得插值成连续收益或补历史高点，必要当前估值可单点显示且注明非正式策略观察。保留浮亏、未知费用、未完成订单和受损状态，不把异常结果放入完整表现结论。与实盘／Backtest 比较时列输入接收、范围／计划、执行代理、测试费用、资金条件、人工行为与缺口差异，收益差不能直接证明策略优劣或模拟精度。

可从现有 Market 选区进入 [Backtest 已验收另存流程](BACKTEST.md#datasets)，携准确 selection／内容修订，保存未知查 Backtest 原操作；不自动把 Shadow 正式证据组装成完整历史可回放数据集。RD-15 的输入删除与正式证据保留继续沿该流程。没有删除正式 Shadow 结果／成交／结算依据入口。PLAN-015 两类进程临时日志重启清空，约 200 行／全进程约 8 MiB 预算不影响正式记录与未核责任；普通独立已结束摘要仍按原条件，不能套用于这些证据。

<a id="handoff"></a>
## 8. 跨层交接及资源

| 落点 | 本稿要求的可实施交付 |
| --- | --- |
| [API p303-r01](../architecture/API.md#p303-api) | `/api/v2/shadow` 的预览、原启动／控制／终止、原操作查询和有界证据；人工卖出／撤核只转交 Trading 原能力 |
| [FRONTEND p303-r01](../architecture/FRONTEND.md#p303-frontend) | 单活动入口、准确启动摘要、四控制差别、正常／异常终止确认、旧单与未知、结果历史 |
| [PERSISTENCE p303-r01](../architecture/PERSISTENCE.md#p303-model) | 场次／资格／条件、控制／原顺序、执行代次、原 owner 关联和终态原子保存；合法扩展 SIMULATED＋SHADOW |
| [RECOVERY p303-r01](../architecture/RECOVERY.md#p303-recovery) | 原身份、原锁后新视图、迟到封闭、四条件和逐故障允许／禁止／用户结果 |

实时控制与必要行情／正式存取沿现有有界执行资源，不能排在长回测历史循环之后；Shadow 不占 Backtest 的单历史工作槽。共用公共行情预算但各自保存合法边界，同机压力先降低／暂停历史负载；不可保障接收／保存时明确资源受限及缺口，不能跳轮或少存证据后宣称连续。原 Backtest 单槽、64 MiB 块与有界分页为未实测初值，不新增性能承诺；IRR-008 将测同机控制延迟、内存／磁盘与证据增长。资源不足不授权第二场或调整固定模型。

<a id="acceptance"></a>
## 9. Shadow 专属未来验收（全部 NOT_EXECUTED）

以下是可重复测试设计，不创建代码／框架、不代表实测。共同夹具使用独立合法 SHADOW 版本 V1、明确虚拟 USDT／预算／组、固定模型与两个测试费率、合法 tick／step／feeUnit 和实际 schedule；涉及行情用可注入的原接收及处理顺序。U＝规则单元，I＝owner 纵向集成，D＝真实 PostgreSQL 并发／事务故障，E＝API／离线浏览器，A＝依赖及出口检测，R＝同机进程／资源压力。所有场景均断言真实发单、撤单、私有 API 与密钥访问为零。

| 用例／能力与原责任 | 输入、步骤或故障点 | 预期状态及明确禁止结果 | 未来层级与可核证据 | 状态 |
| --- | --- | --- | --- | --- |
| SHD-T01／01 | 无真实账户；两个进程／窗口以不同 start 键同时确认；另支同键重送；初始化 COMMIT 后丢回执 | 恰一个活动场和本金初始化；另一显示原占用，重复返回原 run；禁止第二本金／仅 UI 防重／真实资格前提 | D＋I＋E：slot/run/init 回执与唯一冲突、实际 owner 资产和访问计数 | NOT_EXECUTED |
| SHD-T02／01、05／L16-02 | V1 启动；保存 V2，暂停／停止再重启；正常终止后明确新建 V2 | 原场始终 V1，停止仍占槽；新场独立空仓／本金，旧结果留存；禁止待应用／热切／继承计数或经济 | I＋D＋E：version/content、scope、控制及初始结果对照 | NOT_EXECUTED |
| SHD-T03／02／RD-13、IRR-006 | 原首目标 [16,17)，后快照17.200；分别17.150合法核验处理、17.250接收；跨日界另支 | 前支合法原单可成且应用进快照，后支 IOC 受限／GTC未来；businessAt 原实际生效；禁止倒填目标结束或重启时间 | U＋I＋D：接收／核验／顺序、冻结 A、fill/businessAt、业务日／计数 | NOT_EXECUTED |
| SHD-T04／02、03／RD-13 | 固定目标分别真实无成交、价不符、缺行、失效、收到早但处理序不可证；IOC／GTC参数化 | 正常零成／等待与受限／待核各正确；禁止旧 close 撮合、缺行当零、仅 receivedAt 放行 | U＋I＋D：原观察内容／判定／目标唯一键及占用 | NOT_EXECUTED |
| SHD-T05／02／RD-13 | 无动作和 UNKNOWN 正式 A 于17.200可靠固定，C成功／失败两支；目标17.250到达；目标未完成前 A 另支 | 前两支均封过去，未完成目标不提前缺失；禁止因无交易或 C 失败删除已固定边界 | I＋D：原 A/round/边界／subject 与无新增迟到 fill | NOT_EXECUTED |
| SHD-T06／04 | 已建买单后 STOP_BUY，后合法目标符合；随后正式评估及重连 | 旧买单可成，新自动买请求0，退出／必要 H 可继续；禁止停买冒充撤单或重连清停买 | I＋D＋E：控制生效序、原订单、新意图计数、退出正式轮 | NOT_EXECUTED |
| SHD-T07／02、04／IRR-006 | PAUSE 后在线合法目标；另支目标未明跨多个计划墙钟点，之后确认断连；恢复 | 无新正式轮／自动请求，旧单合法成；无快照不造超时，断连受限；禁止补机会／H或连续曲线 | I＋D＋E：实际边界、判断数、观察判定及中断展示 | NOT_EXECUTED |
| SHD-T08／04／RD-12 | 零成交自动单、可信历史部分有效余量、人工单及建单未知同时存在；STOP_AND_SETTLE，撤核时注入成交 | 先封新自动，原责任核清后仅规定范围撤；应保留者继续且占槽；禁止撤全场／未知当零／停止即释放 | I＋D＋E：固定控制目标集、逐原 request 结果／余量、slot | NOT_EXECUTED |
| SHD-T09／04／RD-13 | NORMAL TERMINATE 含人工单；分别取消先、观察先、同界不可证；成交费用／应用待核 | 全余量核清前 TERMINATING；同界合法观察先控制后；已成一次核算，终态未卖仓固定；禁止强平／先释放 | I＋D＋E：控制序、每单取消／fill、应用 ACK、终态事务 | NOT_EXECUTED |
| SHD-T10／03 | 同一 share 人工部分卖与自动退出同时预占；自动意图尚未建单／有效单／建单未知三支；旧预览后数量变化／撤核未知 | 仅合法一方取得重叠量；409后重看实际余量，人工单自身全成／零成；禁止双占、静默缩量／换真实出口 | I＋D＋E：reservation、manualOperation/candidate及冲突新预览 | NOT_EXECUTED |
| SHD-T11／04、05／RD-12 | 短断连与全重启，H／计数／资金已存，原 PREPARED／COMMITTED 分支，补到离线细根 | 原锁核 C，实时原轮按既有规则收口，原可信状态保留，当前模式恢复；禁止新本金、旧候选重发、补离线成交／峰值 | I＋D＋R：恢复控制代次、原 round 完整性、资产、缓存 epoch | NOT_EXECUTED |
| SHD-T12／01、03、04 | 启动、四类控制及恢复在登记／生效／COMMIT前后退出或丢 ACK；旧执行者延迟；Portfolio APPLIED后 Trading ACK丢 | 同原键新RC核原子集合，未明保占用；原应用delta0且补原ACK；禁止404判失败、未知换键、旧代次迟到写 | D＋I＋E：锁等待、回执／修订、owner effects及界面知识状态 | NOT_EXECUTED |
| SHD-T13／04 | 固定版本／必要状态受损；PREPARING的scope未建／身份未证和ACTIVE完整scope分支；异常四前提缺一／全齐；impact变化／正文缺块；T1未明与T2并发 | 缺一不释放，SEALED仍占槽且拒旧推进，变化拒旧确认；初始化未知如实保留，不伪造scope；全齐原子FAILED＋完整摘要＋回执＋本槽释放；禁止心跳判死亡、改T1正常成功／省略摘要 | D＋I＋E＋R：join/退出／原事务证据、双键排他、完整manifest及CAS | NOT_EXECUTED |
| SHD-T14／01、04、05／L16-02 | 异常完成但旧经济仍未核；迟到 A/C／观察／application／控制回调；新场抢槽 | 旧执行永久拒写，操作KNOWN/COMPLETED与经济未核分列；新场独立；禁止自动恢复旧场、旧回调释放新槽／污染新资金 | D＋I＋E：终态引用、旧代次拒绝、slot归属及旧／新经济对照 | NOT_EXECUTED |
| SHD-T15／06 | 有浮亏／未卖仓／尾量／未知费用，暂停／输入缺口；正常或异常结束无有效估值；日后价格变化、与实盘／回测比较 | 原真实受限值及终态固定，展示时点／差异；禁止零估值、隐藏亏损／缺口、连线伪连续或以差值证优劣 | I＋E：原Portfolio快照／证据链接、历史结果修订及图表断点 | NOT_EXECUTED |
| SHD-T16／03／L16-05 | Shadow与Backtest共用模拟代码，局部订单／share号相同，交错观察／人工与自动来源，恶意跨scope交付 | 两用途分别合法、完整FK／sourceKind约束拒跨域；时钟、资金、订单和经济独立；禁止SIMULATED硬编码BACKTEST或建第二账 | U＋I＋D＋A：双用途约束、原owner根、原时间／余额／计数对照 | NOT_EXECUTED |
| SHD-T17／02、04／IRR-008 | 实盘离线替身＋一个Shadow＋历史单槽长回测，内存／磁盘／慢读和慢前端压力 | 实时控制独立获服务，先限制历史负载；不能保存则明确保护／缺口；禁止控制排长历史任务后、漏正式记录报连续 | R＋D＋I：控制响应／处理延迟、队列／内存／磁盘及正式证据完整性，未预设达标数值 | NOT_EXECUTED |
| SHD-T18／全部 | 全部启动／控制／恢复／人工／终止入口注入REAL、account/credential、跨场／真实订单引用；仅公有Market可用 | 后端逐入口及交接拒绝越界；真实发送0、撤单0、私有API0、密钥访问0；禁止fallback或异常释放真实保护 | A＋I＋D＋E：负向依赖和适配器调用计数、零真实claim/permit | NOT_EXECUTED |
| SHD-T19／06／RD-15、IRR-007、L15-03 | 清空两类临时日志后重启；保留未核订单；从行情选区另存后按原协议删输入正文 | 原正式判断／观察／费用／成本／应用与未知仍可查，删正文只标不可复现；禁止删正式证据／把Shadow证据称完整数据集 | I＋D＋E：原ID全文读取、Backtest保存／删除原回执及不可复现提示 | NOT_EXECUTED |
| SHD-T20／01、04、06 | 连续GET/SSE、预览过期、多页证据／控制对象、操作观察到限；prepare失败前后固定／初始化不同边界 | 查询业务写0／控制0，完整分页及原操作可定位；无效果释放须封旧路径；禁止GET恢复、到限取消／第二启动／只第一页冒称完整 | D＋I＋E：请求计数、只读事务、原子启动／失败回执及游标边界 | NOT_EXECUTED |

RD-13／IRR-006 的共用执行夹具仍以 SIM-01～14 为权威，本文接入实时编排；RD-12 只承接 Shadow 的控制／重启责任，不替代真实 ONLY_NEW、灾后账户核清。RD-15／IRR-007 的数据集生命周期仍由 Backtest 主责，Shadow 保留来源及正式证据；L16-05 主责仍在 Backtest，共同执行和隔离在 T16 接续。IRR-008 的资源实测、L15-03／L16-02及全部工程待验继续开放，不将文档自检标工程 VERIFIED。

本稿 r01 的文档技术设计已获 `P3_03_HUMAN_PASS`，20 项未来测试仍未执行，不表示工程 VERIFIED。本批验收记录、安全同步及准确 SHA 全文回读后停于 `P3_03_HUMAN_PASS_RECORDED_READY_FOR_STATE_VERIFICATION`，等待 ChatGPT 对实际 GitHub 状态独立只读核验，无需 Human 再次批准 P3-03。P0～P2、P3-01／02 Human 文档验收保持；P3-EXIT、P4／P5、V3、代码／测试环境、实际测试、真实账户或 main 均未启动。
