# Shadow / CYCLE — 单活动模拟周期、初始化与首次启动

> P04-3 DOCS_ONLY 完整候选，未正式迁移/独立审核/Human验收；全部工程 NOT_EXECUTED。固定父基线 6d725b482b9c2976f965de9910a48bde0bca3f32，P03正式验收基线1a2cf311451255a9389472aedd1f15f31aded33e保持。授权见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)；原Backtest四份候选完整保持；[EXECUTION](EXECUTION.md#functions)主定义实时/恢复/结束及实际跨owner候选，[RESULT](RESULT.md#functions)定义结果和实际页面接线。

Shadow 是薄周期owner：唯一拥有模拟周期、每symbol活动资格、生命周期原操作和终态组织；S拥有策略、应用、控制及正式轮，T唯一拥有模拟订单事实，P唯一拥有虚拟经济，M拥有合法行情。依赖方向按[R10](../../05-PENDING.md#f04)、[SYSTEM](../../02-SYSTEM.md#coordination)。不反向查Shadow私表；Shadow不依赖Backtest模块，也不重建其引擎。共用实际 M/S/T/P 能力和纯计算，隔离每个scope的状态、资金、订单、控制、授权、恢复、打印。全路径真实私有读、凭据/真实账户、真实发撤、Claim/Permit/发送H、REAL_WRITE_INTERLOCK调用为0；无需活动REAL、Key或历史槽。统一术语“模拟周期/初始化/待启动/首次启动/进行中/结束/历史周期”，不恢复旧场次双资格、STOP/ONLY_NEW、全局控制或提前创建下一周期。V3原批准[SHADOW](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/SHADOW.md)、[VERIFICATION](https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/VERIFICATION.md)全部未替代责任保持；R03/R06/R07/R08/R10及既定J04/J09优先。

<a id="functions"></a>
## 功能目录

HTTP前缀 /api/shadow/{symbol}，以下相对此前缀。原 P/S/T 命令直接使用原owner HTTP，不复制代理业务接口。

| 功能 | Method / 路径 |
| --- | --- |
| [SH-01 查询本交易对当前模拟周期](#sh-01) | GET /cycles/current |
| [SH-02 准备及读取固定模拟规则](#sh-02) | POST /cycle-rules/prepare；GET /cycle-rules/works/{workId} |
| [SH-03 初始化预览](#sh-03) | POST /cycles/preview |
| [SH-04 初始化确认及单活动资格](#sh-04) | POST /cycles |
| [SH-05 首次START预览](#sh-05) | POST /cycles/{runId}/start/preview |
| [SH-06 首次START确认](#sh-06) | POST /cycles/{runId}/start |
| [SH-07 查询原周期操作结果](#sh-07) | GET /cycle-operations/{operationId} |

<a id="common"></a>
### 共用约定

复用[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)、[资源](../../02-SYSTEM.md#resources)及[原未知核查](../../02-SYSTEM.md#operation-recovery)。同源Host、session、受保护POST精确Origin/JSON/CSRF，后端规范化准确symbol且核实际可用Spot/USDT（BNBUSDT仅原公共估值用途，不新增策略币种），路径runId核真实scope=(SHADOW,businessRunId)及原归属，绝不按当前活动周期重定向旧请求。历史准确归属可读不授新写。GET/HEAD/只读预览不取外部数据、不启动/恢复、不推进经济或生命周期、不登记打印/业务行情需求。所有命令明确本人动作及原operationId、规范内容、实际目标和适用预期修订；同原键同内容优先返回原可靠效果，异内容409。202/RESULT_UNKNOWN只表达原未决知识；404/超时/读失败不是未发生。400结构、401/403安全、409冲突/确认变化、422不适用、429/503实际资源/不可读；真实拒绝不掩盖未知。TimeUs UTC微秒、Id/Revision/IntegerText/Decimal/ExactRatio沿共同无损类型，显示舍入不回流；普通页面默认5秒同资源一个GET在途、SSE补读/手动刷新共预算，隐藏详情按需。关页/退出会话仅释放临时展示，后端已授权正常运行及原收尾独立。

<a id="cycle-contract"></a>
### 周期权威、固定条件与实际知识

| 对象 | 逻辑字段及约束 |
| --- | --- |
| ShadowActiveHead | symbol唯一稳定键、当前ownerRunId?、qualificationRevision、原取得/释放键及必要未决/实际封闭知识。每symbol同一资格；空仅在实际无owner且原可能旧路径已核时可证。即使空保稳定键及修订，不以缺行、租约/心跳或内存锁代排他。 |
| ShadowCycle | 不可复用runId/symbol/baseAsset/USDT、原CREATE operationId及可靠业务时点、初始固定条件、初始P/S回执、初始snapshotId及原来源、原固定计划、首START实际时点/操作、原资格关联、生命周期修订/实际执行代次、原结束意图/截止/终态及结果引用。 |
| ShadowFixedBasis | initialUsdt X、初始B/target、初始drawdownLimit、两个明确rb/rs、真实ModelBasis（完整规则、量价及费用单位、模型/程序/适配/量化版本、实际来源/时点、能力及固定假设）、初始原sourceStrategyId/name/revision及S不可变快照引用、计划anchor/interval/revision。S拥有完整快照，Shadow不复制配置权威；固定模型不可在周期中更换。 |
| Lifecycle | 初始化未决（原操作知识）、PENDING_START、STARTED、ENDING、ENDED（可靠终态）；受限、PAUSED、等待输入、自动恢复门、经济未知分别为原实际owner知识，不是第二生命周期。END的实际原因/结果完整性独立。 |
| Runtime view | 实际S ControlView/mainControl、独立buy/sell方向、当前应用/计划/恢复/栅栏，P实际资产/风险/调整及T实际执行/观察范围；由各owner真实读取，Shadow只组合必要原引用与实际时点。显示不能代最终准入。 |

单活动资格约束：一个symbol至多一个未可靠结束周期（CREATE原未知也保护实际可能资格）；待启动占同一资格，START不转移资格；不同symbol及同symbol REAL各自独立。只有正常/异常真实终结同原可靠集合释放准确旧owner/revision/epoch，历史留存不占资格；不得靠新建覆盖受损旧周期。

初始化X/B为正无损USDT，target正整数≥1（[J09 A-01](../../modules/portfolio/POSITION.md#j09-a01-capacity)），不要求X≥B×target、不缩B。总NAV回撤阈值本人明确填写0%＜d≤100%，沿[PF-19/J09 A-03](../../modules/portfolio/RISK.md#j09-a03-drawdown)现行三用途固定条件，无自动默认/禁用/运行中编辑。两费率分别必填0～5%，0明示零费；不默认0或0.1%。模型、规则/filters、费用记账单位、程序及计划固定，源策略只选同symbol合法已保存源。intervalUs正无损微秒（新初始化省略才默认15000000）；anchor=原可靠初始化实际业务时点，在CREATE同一事务建立且此后不变，独立firstStartAt不重设anchor；不采用REAL首次START锚或BT区间起点。实际合法计划点A+nI精确无溢出；初始化/START/恢复均不补过点、不改相位。原实际时钟不确定则准确待核，不用ACK、页面读或0替锚。[ST-46](../../modules/strategy/EVALUATION.md#schedule-anchor)为计划主定义。未START修改初始资金/B/容量/模型/计划须结束旧周期再独立初始化，策略应用及方向沿原合法待启动例外，不自动START。

---

<a id="sh-01"></a>
## SH-01 查询本交易对当前模拟周期

**GET /cycles/current → ShadowCurrentView**，无跨币种筛选或全局控制。

返回symbol、actualActiveKnowledge（KNOWN_NONE / PRESENT / UNKNOWN及Reason）、qualificationRevision及真实读取时点、准确原cycleId/生命周期/实际初始化或原未决知识、初始条件摘要（含原anchor/interval）、原START/END操作引用、已证必要状态及原P/S/T详情链接。查无行须在准确symbol稳定资源/可靠存储及原可能责任可证范围内解释为无活动，否则明确未核；读不能创造稳定键、清原操作、修复未知或释放资格。若原CREATE提交未知尚不能定位可靠run，保原键/可能范围，不造runId或假空。待启动、STARTED、ENDING和未知均不显示可再次初始化。已证历史周期与当前空资格分开，历史由SH-14/15；不得展示其他symbol、REAL或账户信息。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-01-T01 | 无真实账户，无活动或同symbol有REAL、另一币种Shadow | 准确本symbol的模拟空/原owner，不混入其它用途。 |
| SH-01-T02 | 初始化/待启动/暂停/结束中、原操作未知 | 保同一资格及真实原因，不假空、不授新CREATE。 |
| SH-01-T03 | GET重复/关页/DB暂不可读 | 只读、准确未核/最后可信显示，不补写或停止原运行。 |

---

<a id="sh-02"></a>
## SH-02 准备及读取固定模拟规则

**POST /cycle-rules/prepare → RuleWorkView；GET /cycle-rules/works/{workId}?demandId=... → RuleWorkView**

直接复用已认可Backtest [BT-10的Market实际候选](../backtest/TASK.md#market-rules-candidate)（原TASK Blob 85fb1576962fa3fe1beae3a2c21cc6a361a9ca29）。不增加Market规则方法/模型、独立下载服务或依赖Backtest；Shadow controller只组织同一MarketInputApi.prepareSimulationRules/readSimulationRules及原release。调用主体为准确Shadow初始化配置动作（未有run不造scope），symbol/consumerSymbol准确，原requestId、sourcePolicyRevision、必要原work/expectedRevision及服务端有限共享预算；浏览器不提供源URL、实际费率、任意规则或真实账户。已存在可证规则直接读取/选择；未准备由本人明确动作prepare。GET仅原工作及真实候选结果，未证不隐式发请求、续预算或换原键；实际工作按原MK-11/12有界终结/取消/释放，不建独立规则表。

RuleWorkView及SimulationRuleBasis完整沿BT-10：实际公开Spot能力、LIMIT IOC/GTC、tick/step、数量/价格/名义金额及适用filter、基础资产与USDT费用单位及来源映射、原响应可读证据、真实核验时点、规则/适配/政策身份及适用性。明确“固定模拟假设”；费用单位非LOT step或tick，买/卖假设费率本人另填；动态规则必要合法参考无法证实则实际依赖受限，不忽略过滤或借私有myFilters/commission。确认前重大实际规则变化重预览，初始化后原模型/费率/规则不变，实际能力/来源不再可信则限制依赖动作而非替换固定条件。窗口只显示本交易对实际准备结果；不因关页停止已可靠周期或别的消费者。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-02-T01 | 无真实Key/活动周期、明确准备有证规则 | 复用同一M原预算及值，不调用真实账户/另建源。 |
| SH-02-T02 | 单位/动态filter缺证、429/418、重复原键 | 真实等待/受限、原身份复用，不默认/绕来源。 |
| SH-02-T03 | GET/预览/规则更新及他symbol | 只读、原范围；确认前重预览，初始化后原固定模型不改。 |

---

<a id="sh-03"></a>
## SH-03 初始化预览

**POST /cycles/preview → ShadowCreatePreview**。不持久化草稿、预占资格、本金、快照或新规则需求。

请求：expectedQualificationRevision、sourceStrategyId/expectedSourceRevision、initialUsdt、budget、targetCapacity、drawdownPercent、buyFeePercent/sellFeePercent、intervalUs?、原ruleWorkRef/实际可核RuleBasisRef；可选历史同symbol来源runId仅说明或预填差异，不继承资金/快照/许可。路径symbol。禁止客户端指定runId、固定配置全文作为已保存源、真实账户、任意anchor/余额、价格规则覆盖或旧初始化回执。

1. 只读核准确symbol活动资格真实空/原未决、数值及精度/实际资源、原规则和模型/程序兼容；用StrategyConfigApi.readConfig/validate取得当前合法已保存准确源完整FixedConfig及实际源修订。预览不调用ST-17固定成功、不建snapshot，原源/规则变化重预览，不用同名或当前最新值冒充。可验证实际已准备规则/来源能力，不联网、不先替用户准备；输入样本不足与初始化必要条件区分。
2. 返回previewRef或等价完整可验证短寿命依据（绑定本人会话、准确symbol、真实空资格修订、原所选源全文/身份版本、全部规范参数/模型及原规则证据、实际确认影响及适用版本/有效期）、拟初始经济X/base=0/空仓与原首锚规则、原计划interval与anchor实际将在可靠初始化时建立、初始方向默认双开、实际限制/eligible/reasons。预览不填未来假anchor，不制造初始收益/订单；说明CREATE后占同一活动资格且须另本人START。
3. 页面同REAL初始化布局复用普通表单、固定规则及显式模拟标签，隐藏真实账户/公共资产/BNB/实际费率。全部条件与原影响一次确认，确认时重核；不要求用户逐个底层filter或方法审批。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-03-T01 | 正X/B、target≥1、合法同symbol源及规则 | 完整固定影响及本人确认，无资格/本金/快照写。 |
| SH-03-T02 | 缺费/阈值、0费/0容量、B>X、非法interval | 零费明示、非法拒、不缩B或预造计划锚。 |
| SH-03-T03 | 原活动/未知、源改删、规则不证或跨symbol | 明确拒/重新预览，不换源或借REAL资格。 |
| SH-03-T04 | 重复预览、无样本、历史来源预填 | 只读，合法样本不足不造数据，历史不继承任何运行状态。 |

---

<a id="sh-04"></a>
## SH-04 初始化确认及单活动资格

**POST /cycles → OperationView + ShadowCreateReceipt**。请求operationId、原previewRef及准确规范确认内容、expectedQualificationRevision及实际依赖；本人明确初始化一次。回执={runId,scope,symbol,qualificationRevision,cycleRevision,originalInitKey,createdAt/anchorAt,intervalUs,scheduleRevision,原P初始经济根/首锚引用,初始S snapshotId/固定依据,原原子结果}；APPLIED仅初始化可靠成立，不授START/交易或原规则未来适用性。

1. 先核同原operation可靠结果/实际未决，门外准备实际原确认及固定条件、真实源/规则/时钟/资源依据。服务端按原可靠登记建立不可复用runId、原initKey=准确run初始化身份；无可靠结果不得先启动M运行工作/任何交易。
2. 按[Shadow实际全序](EXECUTION.md#shadow-order)同一短RC事务：原CREATE排他→Shadow symbol稳定活动头（空键实际唯一/排他；合法无行可在稳定键保护内一次建立）→拟run的实际P早序scope保护→S早序runtime/control→P资本及必要末端→S源/固定内容。等待旧事务后新RC核原完整结果、真实symbol唯一空资格及expectedQualificationRevision、原必要来源/规则与真实确认、拟scope无旧初始化/责任，实际时钟可信。任何原已有活动/未核保护/确认变化拒新CREATE；不能跨用户等待或网络/分页/大计算持门。活动头保空修订，旧预览不能在另周期结束后复活。
3. 在同一事务通过P/S实际候选（EXECUTION）建立P初始虚拟经济与原INITIAL_BASELINE、独立资产/分类、首锚及初始配置；S以ST-17在原源锁内核准确已保存源修订/实际内容与预览一致，创建唯一初始应用快照、原runtime/计划anchor（原CREATE真实业务时点）/空可信状态及默认方向true/true，生命周期待START，主控制内部PAUSED且显示待启动。P新run原本金X、实际USDT=X、base=0、无公共资金/源认领，实际有证空仓/订单/预占/容量、E0=U=X、v=H_nav=1、DD=0；无Fill/fee、收益/流、H、旧机会或候选。S不复制旧运行状态，P不存策略正文。Shadow保存实际owner/head、cycle=PENDING_START、固定完整模型及初始P/S引用、原操作与回执；所有必要效果同一可靠COMMIT，P/S内部回执未外层成立前不授读写资格。来源改删竞争按ST-17，源固定成功后原源删改不改变快照。
4. 提交未知保原键及实际可能资格，按原排他、旧事务结束、新RC核真实Shadow头、P初始根/资本、S快照/runtime及原回执完整原子集合；不凭余额/单行/超时断未成、不重复注入本金或建另一周期。真实无效果且迟到旧执行者实际封闭、原预览仍适用方可同键合法续；否则重看真实条件，本人明确新意图才新键。
5. 可靠成立后原后台按R06/MK-10/11明确登记此scope必要公开输入需求（SH-08），在实际有证需要时准备，无真实源/订单；初始待START仅合法准备/管理/展示，禁止正式轮、自动/人工发撤及运行中资金设置。通知丢失从原可靠周期有界扫描/复用原需求身份，关页不停后台；未知旧路径不能靠新通知复活。初始化真实缺证或失败保原效果知识，不自动释放有证原资格。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-04-T01 | 同symbol并发CREATE、不同symbol及同symbol REAL | 唯一活动头/修订，独立虚拟scope，不共享资金或REAL门。 |
| SH-04-T02 | 预览后源改删/规则或资格变化 | ST-17准确竞争，整体无半初始化；已成原快照独立。 |
| SH-04-T03 | P/S任一写失败、COMMIT未知或ACK丢失 | 同库原子集合/原键恢复，不重复本金/快照、不提前START。 |
| SH-04-T04 | 初始X及B/target、初始风险 | 真实初始空经济及首锚，默认方向双开，无轮/单/H/旧授权。 |
| SH-04-T05 | 待启动新建、旧预览跨周期、关页/重启 | 同一资格占用，旧预览失效；无自动START/释放或新run。 |
| SH-04-T06 | 先初始化后源删改及初始化时钟不证 | 固定原源/anchor，时钟不证保限制，不用ACK/当前时刻补。 |

---

<a id="sh-05"></a>
## SH-05 首次START预览

**POST /cycles/{runId}/start/preview → ShadowStartPreview**。请求expectedCycleRevision及当前已知应用/控制依赖（可省以实际权威读取），仅本人准备准确本symbol PENDING_START。只读核原CREATE完整可靠、原活动头准确owner/修订、P已证初始经济及实际原配置/固定条件、S当前应用/绑定/固定计划及真实控制/旧路径、原模型/规则合法性/版本、原公开行情能力及已存在必要实际限制。若待START曾合法应用/改方向，用实际现行快照/方向，不重读原源替代；原初始条件保持。规则/模型固定且现有适用证据未失，当前样本或瞬时输入不足时可以合法START并等待输入，不假称交易准入；必要初始、资格、版本、时钟或真实旧路径不可信则不得确认。真实独立客观限制不自动解除；不以等待输入掩盖必要未知。

返回原cycle/scope、真实资格/生命周期、初始化条件及实际现行快照/计划anchor/interval/revision、方向及恢复/必要原因、实际行情准备/样本状态、拟效果“同一周期首次启动，跨过原计划点不补”、可确认性/实际依赖和本人确认previewRef。无新获取、固定正式输入F、预算、交易、控制写、长期预览或预占。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-05-T01 | 待START合法改应用/关买、源删除 | 显实际现行快照/方向及原初始化计划，不用原源重建。 |
| SH-05-T02 | 样本不足vs初始化/资格/时钟/旧路径未知 | 前者可等待合法输入，后者准确限制，不自动启动。 |
| SH-05-T03 | 已START/ENDING/历史或旧scope、重复GET/预览 | 不授第二START/恢复、无行情取证写或调度。 |

---

<a id="sh-06"></a>
## SH-06 首次START确认

**POST /cycles/{runId}/start → OperationView + ShadowStartReceipt**。原operationId、准确原previewRef/确认内容、预期资格/生命周期及必要S/P实际依赖。回执={runId,scope,originalCreateRef,firstStartAt,原anchor/interval/scheduleRevision,qualificationRevision,cycleRevision,实际S控制/应用/执行代次,实际已保留限制,原P/S分量及原操作结果}。不修改X/B/target/费率/规则/anchor/初始快照历史。

原操作排他→symbol头/原run→P早序→S早序→适用T事实（仅真实必要）→P资本→实际末端。新RC先核原同键完整效果及唯一资格、真实待START原初始化/实际现行应用、固定计划和模型/必要保护、实际方向及未决状态、本人原影响一致；变化重预览。由真实服务端取得可信START业务时点及当时实际合法新点边界，S实际start变RUNNING、保当前方向/快照/anchor/interval及原独立风险/限制，建立真实首次启动/实际错过范围及必要执行栅栏；P实际START窄保护与原已成经济保持，Shadow更新同一cycle=STARTED及活动头必要修订/原回执。同一可靠事务不转移或重复领取资格、不再fixSavedConfig/初始化本金，不触发evaluate/建单。实际成功后才允许后台从原网格新的合法点派发，待START已跨过/已被限制错过的点不补；原START点在当时合法窗口且从未被实际错过的适用性按ST-46核，不能为补旧点移动anchor。START当时合法准备不足可WAITING_INPUT，继续合法M需求而不回放漏点。START未知所有新依赖动作保限，原已成结果核原键后才继续；重复原可靠回执不重启/重设锚，另键对已START不得二次启动。不能以控制恢复、页面打开、行情恢复或重启代START。P/S/T实际首次准入需同事务保护，不依异步通知。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-06-T01 | CREATE anchor A，稍后START | 同一资格及原anchor/interval，实际firstStartAt独立，跨过点不补。 |
| SH-06-T02 | START与结束/应用/方向或其它START竞争 | 真实先后/修订、原确认重核，已成原效果不倒改。 |
| SH-06-T03 | START提交未知/响应丢失/重启 | 原键和P/S/Shadow完整集合，未知无交易、不重置计划。 |
| SH-06-T04 | 无样本但其它必要条件成立、方向关闭 | 合法START并真实等待，保方向/风险，不强制新轮或订单。 |
| SH-06-T05 | 待启动调用恢复/人工卖/调资、历史run | 拒绕START及准确用途；原合法待START应用/方向不被误禁。 |

---

<a id="sh-07"></a>
## SH-07 查询原周期操作结果

**GET /cycle-operations/{operationId} → OperationView**。kind=CREATE / START / END_NORMAL / END_ABNORMAL 必填；除CREATE真实run尚未知外runId必填，已知则核准确原目标/symbol。正常结束可靠意图PENDING不等终态APPLIED；若原正常T1实际未能正常终结而后经独立T2可靠异常结束，T1保原已成意图/实际未完成正常终态及关联T2的终止知识，不再冒称正常处理中或正常APPLIED，不改写原真实历史；异常结束操作可靠完成与经济INCOMPLETE分开；原已成回执优先于后来控制/源/资格变化，另可附独立当前ShadowCurrentView或原历史引用，不覆盖原回执。本人S/P/T独立操作按原ST-24/PF-49/TR-32查询，不转入Shadow域或扫描他owner私表。

普通GET只读取已存原结果/实际可知范围，不取得写排他或触发核查、重送、START/结束、下载、清资格、经济或打印；原后台合法未完工作独立推进。实际写未知按共同原操作排他、等待旧事务、新RC查原完整原子效果及所有实际旧写/发布路径封闭；查无仅实际读取知识，不单独证明未成。UI保存准确原operationId、kind、目标及本人规范内容，有限原结果观察与普通刷新/SSE分开，预算耗尽保原键，重配/重挂不重开；本人显式查原结果只读。原同键同内容复用，异内容冲突，不换键掩盖未知；异常T2必须独立明确授权并关联已核原T1（SH-12）。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-07-T01 | CREATE/START成功ACK丢、后来结束、正常收尾PENDING | 原结果与当前状态分开，不复活旧周期。 |
| SH-07-T02 | 锁前查无/提交未知、读失败/重挂 | 只读或实际原知识，不能换键重提/隐式恢复。 |
| SH-07-T03 | 错kind/symbol/run、异常经济仍未核 | 精确归属/真实原回执，操作完成不假经济核清。 |

---

<a id="cycle-data"></a>
## 逻辑数据及原子集合候选

原唯一[DATABASE Shadow骨架](../../03-DATABASE.md#shadow-data)为正式主定义，后续P04-4统一逐表详细设计。本批不预设最终物理表数。

| 候选对象 | 实际键/字段与关系 |
| --- | --- |
| shadow_active_head | symbol PK；owner_run_id条件、qualification_revision、原领取/释放依据及实际未决保护；空亦保稳定修订。真实同symbol排他/唯一未结束约束，不能以部分索引独立代全部原未知责任。 |
| shadow_cycle | run_id PK、symbol不可变、create_operation_id UQ、固定初始参数/完整model_basis及真实来源、init refs、initial_snapshot_id、anchor/interval/schedule_ref、first_start_at及start operation、lifecycle/revision、原epoch关联、结束意图/真实截止/终态及原结果引用；唯一活动由原头及实际可靠集合保证，不重复另建START资格。 |
| 原Shadow操作结果 | operationId原域唯一、kind/symbol/runId条件、规范内容/确认、实际预期及结果、原分量/未完/封闭依据。复用本owner操作回执模式，非全程序操作平台。 |
| 既有P/S/T实际头 | P资本实际虚拟资产及窄生命周期投影、S运行/控制/固定计划/实时栅栏、T原请求/观察及封闭；实际候选定义见EXECUTION。只存真实所需保护和原引用，不复制生命周期决策或策略/资金。 |

原CREATE可靠集合：活动头+cycle+P/S初始化及原回执；原START：同一资格核、cycle实际START、P窄资格/S真实控制与计划栅栏及回执；END由EXECUTION负责准确关闭及最终释放。规则工作/预览/显示临时资源不建永久表。候选索引按symbol+实际活动头、cycle(symbol,created_at,run_id)、operationId及实际未完原责任，实际DB锁/唯一空键/物理索引与事务传播留详细迁移和工程验证。不得级联删除旧周期/源/快照/经济或其它用途；P04-A01未确认，整体历史留存保持。

原SH-A01～13、A06-F01、A09-R01及SH-E01=B按R10单资格及R03/R07/R08现行替代准确承接；F04-N01/02/04/05/06、V-09/11/12/15/16/17/18/19及原全套验收待验不关闭。实际公开规则及费用单位、跨owner同库RC、真实时钟/锁/未知/安全和资源未工程验证。P04-4及后续不自动授权。
