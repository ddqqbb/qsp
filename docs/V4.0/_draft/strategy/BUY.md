# Strategy / BUY — 买入指标、信号及机会

> S04-1/S04-2 部分临时编制稿 · ST-25～34 完成，ST-35～37 尚未编制；S04 未整体收口。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S04-1 父基线 d59e4111ee097c18f7f4ab4e035c9216720a7830；S04-2 父基线 512cf5da60ff733b5cf8abc12346beb91fccda24；固定批准 V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按 [WORKFLOW](../../06-WORKFLOW.md#checkpoint) 及精简 CHART 标准，继承 R04/R06/R07/R08/R09/R10、[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)。Human 已认可 S04 前置核查 PASS_WITH_NOTES、三项非阻断编制注意事项及三组安排；本批未新增 A/B 决议。仅静态设计自检，未开发、未独立审核或 Human 整体验收。

<a id="functions"></a>
## 功能目录

功能主体为 Strategy 内部纯算法入口；机会复用原后端公开复核语义，不新增 REST/SSE 或独立手动评估入口。参数及注册由 CONFIG ST-03/04/07 唯一定义；正式轮统一编排、提交及 Candidate 由后续 S07 主定义。

| 功能 | 调用入口 |
| --- | --- |
| [ST-25 IND-01 指数移动平均线](#st-25) | IndicatorAlgorithm.evaluate，EMA / ema-r01 |
| [ST-26 IND-02 简单移动平均线](#st-26) | IndicatorAlgorithm.evaluate，SMA / sma-r01 |
| [ST-27 SIG-01 双均线多头](#st-27) | SignalAlgorithm.evaluate，MA_ABOVE / ma-above-r01 |
| [ST-28 SIG-02 前收盘价比较](#st-28) | SignalAlgorithm.evaluate，PRICE_ABOVE_PREV_CLOSE / price-above-prev-close-r01 |
| [ST-29 SIG-03 主动买入成交额占比](#st-29) | SignalAlgorithm.evaluate，TAKER_BUY_QUOTE_RATIO / taker-buy-quote-ratio-r01 |
| [ST-30 两层买入信号组合](#st-30) | evaluateGroup（内部） |
| [ST-31 冷却](#st-31) | OpportunityRuleAlgorithm.evaluate，COOLDOWN |
| [ST-32 K线间隔](#st-32) | OpportunityRuleAlgorithm.evaluate，BAR_INTERVAL |
| [ST-33 当前桶次数](#st-33) | OpportunityRuleAlgorithm.evaluate，CURRENT_BUCKET_MAX |
| [ST-34 滚动时间次数](#st-34) | OpportunityRuleAlgorithm.evaluate，ROLLING_MAX |

已完成 S04-1/2；[机会共用合同](#opportunity-contract) 定义统一原事实/输入及复核语义。后续 S04-3 为 ST-35～37 最小价差/附近数量/完整买入判断及整体收口，尚未编制，不预建空章节或假链接。

<a id="common"></a>
### 组件功能共用约定

| 项目 | 约束 |
| --- | --- |
| 原参数/版本 | 复用 [CONFIG 配置](CONFIG.md#signal-config) 与 [组件注册](CONFIG.md#component-registry)；按 componentId+algorithmVersion 查真实实现，固定 code/displayName 仅展示，保独立 itemId/权重/position。原素材 S01/S03/S08 仅用于追溯，分别映射 SIG-01/02/03；不按旧数字直接换名、不增运行时别名。 |
| 固定配置 | REAL/SHADOW 用准确运行当前买入快照；BT 用实际已固定子运行配置及版本；不读最新源代替。源保存/删除、无变化应用不重建计算态。实际应用兼容见 [APPLICATION](APPLICATION.md#application-transaction)，运行计划/开关见 [CONTROL](CONTROL.md#evaluation-plan)。 |
| 纯计算 | 组件 descriptor/validate/requirements/evaluate 只处理传入参数、固定输入及前态；无网络、DB、文件I/O、线程、控制改变、授权或订单写入。不读取 UI 图表、不获取最新价或系统墙钟替代实际时钟；返回候选下一状态，不自行提交。 |
| 精确身份 | scope={purpose,businessRunId}、symbol、原固定配置引用、实际轮及控制/应用/执行修订；REAL/SHADOW/BACKTEST 独立状态。共享合法不可变 Market 内容不等于共享可变递推。 |
| 可用性 | Market 的 [InputAvailability](../market/INPUT.md#availability)、Reason/Gap 继续有效；不足/缺根/冲突/字段失效/不兼容/资源受限均显式，必要无值不填0、不读旧诊断值当作当前值。信号 TRUE/FALSE/UNKNOWN 独立于交易许可。 |
| 运行/资源 | 按 [R04][r04] 只解析实际启用且祖先活动的信号；停用仍按CONFIG校验结构/版本。RUNNING 双关仍按合法正式观察、PAUSED/原恢复门不新增正式轮。统一固定节奏（默认15s）不因行情/页面/逐秒模拟观察另启正式轮。全程序有界资源、实时必要业务优先；合法 N/k 不暗减，不新增产品上限。 |
| 卖出独立 | 缺少无关买入指标/信号不能连带禁止可信旧仓退出、止损、人工及原合法事实；其他实际共同保护保持。买入信号只是条件，不生成 Candidate、预占、订单、Fill 或盈利结果。 |

所有验收 `NOT_EXECUTED`。设计级 DTO/签名可在实施方案有证等价调整，业务语义、原精度、身份和可靠提交不变。

<a id="component-api"></a>
### 共用 Java 内部算法合同

继承原 [组件 DTO/Java][old-components]，S01 的 validate/descriptor 及配置对象不重复定义；此处给实际运行输入、结果和必要状态。不是向 Trading/Portfolio 暴露指标实现。

```java
interface IndicatorAlgorithm {
    ComponentDescriptor descriptor();
    ValidationView validate(IndicatorParams params);
    InputRequirement requirements(IndicatorParams params, Position position);
    IndicatorResult evaluate(IndicatorInput immutableInput, IndicatorState prior);
}
interface SignalAlgorithm {
    ComponentDescriptor descriptor();
    ValidationView validate(SignalParams params);
    InputRequirement requirements(SignalParams params, Position position);
    SignalResult evaluate(SignalInput immutableInput);
}
```

| DTO | 逻辑字段及条件 |
| --- | --- |
| CalculationContext | {scope,symbol,roundKey,executionEpoch,controlGeneration,applicationRevision,fixedConfigRef,evaluationAt,knownThrough,cutoff,allowedFrom}；fixedConfigRef 为准确 snapshotId 或 BT 固定内容；LIVE cutoff 为实际 LiveCutoff，HISTORY 为固定历史正文/实际可知位置，不造接纳序。roundKey 沿 [原正式轮][evaluation]。 |
| ComponentVersion | {componentId,algorithmVersion}，与已确认 CONFIG 注册一致；IndicatorParams 为原 MAConfig 语义，SignalParams 为对应固定 SignalItem.params。 |
| InputRequirement | {granularity:15m,position,requiredFields,adjacentPredecessor?,indicatorDependencies[],consecutiveSamples?,stateRequirement?}；合法连续范围/种子/前态需求；不是外部取数命令。含MA依赖时声明其版本、独立参数及同 position；实际请求区间由编排结合合法起点、可信状态及必要缺段计算，不得由组件扩大 allowedFrom。 |
| ResolvedPosition | {requested:Position,openAt,endExclusive,completion,contentId,contentRevision,qualityBasis,actualRange}；只有所选根及必要能力已证时给可用实际值；缺证仍保应选网格及原因，不改 k。 |
| IndicatorInput | {context,componentVersion,params,position:ResolvedPosition,actualInput:MarketSnapshot 或其实际固定页/值,sequenceIdentity,calculationEpoch,priorStateRef?}；原可信完成前态另作 prior，必须与引用一致；无前态仅在原合法初始/重建可证时为空。 |
| IndicatorState | {stateKey,stateFormat,completedPosition?,inputRevision?,seedState?,completedState?,evidenceRef?,revision?}；新合法空前态须有实际起点/epoch证据，不把读失败当空。见 [连续状态](#state-contract)。 |
| IndicatorResult | {values:NamedValue[],actualBasis,nextCompletedState?,reasons[]}；NamedValue={name,value?:Decimal,availability}，当前两指标均仅输出 value，保实际 decimal-r01 数值；无效不输出可比较值。nextCompletedState 仅来自已证完成序列的合法推进/重建，不包含形成值；重复/历史只读可无下一状态。 |
| SignalInput | {context,itemId,componentVersion,params,position,actualInput?,indicatorResults?}；只传真实依赖；SIG-01 传准确 short/long 具名指标结果及依据，SIG-02/03 传所选固定根和实际必要前根/字段。 |
| SignalResult | {itemId,componentVersion,position,triState:TRUE/FALSE/UNKNOWN,reasons[],actualBasis}；正常 false 不是计算异常；缺证原因指向真实字段、位置/依赖；实际依据保原输入、参数、版本及结果，节点身份独立。 |
| ActualBasis | 复用实际 Market 内容及可信状态引用，含原 scope/轮/固定配置、实际所选位置、字段/参数/版本、真实输入值/内容修订/覆盖/质量/可知边界、实际前态、种子及样本数（适用时）、实际数值或比较操作数及三态、原因；可引用同轮共享且可靠保存的实际内容，hash 或缓存指针单独不够。 |

类型名为设计级。已有配置字段用无损 Decimal/IntegerText/Id/Revision/TimeUs 文本，实际内部 BigDecimal/BigInteger 或等价无损类型；不把前端 Number 用作正式输入。InputRequirement/ResolvedPosition 缺证分支可用带原因的结果类型，不返回伪造完整对象。不创建第二 ComponentDescriptor、StrategyConfig 或 MarketSnapshot 模型。

<a id="input-position"></a>
### 正式行情位置与合法输入

复用 [MK-16 固定输入](../market/INPUT.md#freeze)、[CandleValue](../market/INPUT.md#candle-value)、[SOURCE 需求](../market/SOURCE.md#demand-contract)、[固定V3 Market][v3-market]；15m 网格 UTC Unix 微秒半开区间。业务日 Asia/Shanghai，不用用户机器时区/界面刷新时刻。设 stepUs=900000000，bucketOpen(t)=floorDiv(t,stepUs)×stepUs（按原合法15m边界政策核；不以已到行数、可用根数代替网格）。

| position | 应选位置及验证 |
| --- | --- |
| FORMING | openAt=bucketOpen(evaluationAt)；使用该根在实际截止内合法已知前缀，保 contentThrough/quality/版本；不得使用未来终值、上一根或缺前缀拼接。 |
| CLOSED_OFFSET(k) | openAt=bucketOpen(evaluationAt)−(k+1)×stepUs，k≥0；0为最近应完成根而非最近实际已到根。核 endExclusive≤evaluationAt 且处于实际可知截止、有独立完成/覆盖证明；同网格缺根、晚到、冲突不能跳过或缩 k。 |

实际所有计算还须核 knownThrough、LIVE acceptedEpochSeq/实际接收核验发布、HISTORY 固定历史钟；若到达时间边界但最近应完成根尚未证明完成，CLOSED_OFFSET(0) 为 UNKNOWN，不使用旧一根；FORMING 如当前合法前缀尚无亦缺证。不同字段的独立合法性分别核，不以同一根“可用”替代特定字段合法性。所选前一根或指标前序必须在原 allowedFrom 及同一允许输入序列；位置计算、k/N 乘法用无损整数，越界/不可表示/资源不足报准确受限。

**合法起点：** REAL/Shadow 按原 owner 实际需求，无自动接续对象从业务时区当日起准备，有仍需接续对象按最早真实必要日期，已结束对象及仅锁定持仓不独立扩大范围；不从当前运行 ID 猜起点。Backtest 从实际固定正式区间开始，不额外预热，不将开始时点推迟到满样本。非整桶起点不补起点前部分，例如12:07开始不能用12:00～12:07补首桶；缺前缀受影响能力准确不可用。实际可用连续样本不足为 INSUFFICIENT_RANGE；已应有的必要区间中缺行/冲突为 GAP/CONFLICT 等，不能将内缺改报样本不足并从缺口后任意重种子。Market 30天窗口/1000根展示准备/已有较早缓存不能扩大正式许可范围；合法长范围不人为套60天上限，不为满足 N/k 取起点前行情。

**零成交与价格：** [MK-13/14](../market/INPUT.md#zero-trade) 的完整合法零成交覆盖与缺根分开。有证 CARRIED_CLOSE 且所需规范化价格字段有效时，按原 CandleValue 合法字段用于指标/适用信号价格比较；承接关系未证则只限实际价格，不能补0/沿用无证价。不冒充新成交或可执行报价。SIG-03 必须使用真实同根量额，总成交额0为UNKNOWN。直接15m和合法1s聚合是可选实际证据路径，禁止把累计前缀相加、混用不同内容版本或把最终15m倒推历史形成值；模拟必要1s用途另核。

<a id="input-demand"></a>
### 按需固定与同轮复用

1. 正式编排按原 scope、轮身份、固定配置及实际启用树收集依赖；不取停用节点行情。声明每个实际 position/fields、连续样本、已证种子/前态及相邻根；SIG-01 两MA各自声明，SIG-02 要所选价格和准确前根，SIG-03 只要两量额及其覆盖/合法性。不因求一种信号无条件取得所有指标/所有价格；卖出和其他保护真实独立需求仍保留。
2. 对实际兼容需求合并范围/字段或复用原不可变分块，保各原需求边界与真实证据；按 INPUT/SOURCE 原公开 API 建立有界实际需求、准备及固定。freeze/readFixedPage 只读原固定内容，不隐式取新历史；所有同轮 LIVE 固定值共用一次实际 LiveCutoff，历史按准确固定 dataset/历史可知钟。同轮后续读取取不到原版本即缺证，不能重新 freeze 最新内容拼入旧轮。市场源/能力、字段质量、合法序列和时效由 Market 核。
3. 使用准确依赖键求值；可以先在内存按有效相同指标需求共享计算，多个不同 position 可共享同一合法序列扫描及必要中间值，但每个结果仍绑定自己位置和证据。实际启用 SignalItem 保独立 itemId、参数/权重/结果，不因相同计算删除配置实例或合并权重；后续 Candidate 轮保完整实际启用项依据，不能短路省掉必要证据。
4. 大范围使用有界固定页/块，按准确网格/位置与实际前态推进；跨页校验接缝、缺口、版本、重复，不按分页成功/行数证明覆盖。持有原固定引用到必要实际证据可可靠保存或原路径可靠封闭；释放沿 INPUT 原 owner 能力。内存压力不降精度、暗减 N/k、缩范围后报完整或混入其他 scope。
5. 只返回临时结果、必要下一完成状态及实际依据；原正式轮最终核原身份/控制/应用/执行代次、实际输入及前态/质量修订、完整对象集合，再按 [正式提交][evaluation] 一次可靠写入（S07 主定义）。普通行情、GET/SSE、控制命令、图表及配置预览不推进计算态；后补合法历史可用于之后的合法当前计算，不补旧正式判断、旧 Candidate 或 H。

<a id="reuse-identity"></a>
| 复用层 | 必须核准确身份 |
| --- | --- |
| 组件定义 | componentId+algorithmVersion；只共享无状态代码、不可变描述。 |
| 配置节点 | 固定配置身份、itemId、原 params/position、实际启用/父权重；节点可独立，不能共享可变对象。 |
| StateKey（连续状态） | {scope,symbol,componentId,algorithmVersion,parameterIdentity,inputSequence,field,allowedFrom,calculationEpoch}；parameterIdentity 为完整实际 MA 参数（包括N/field及适用版本），inputSequence 为实际15m来源语义、网格/序列及兼容性身份；不以任意新 contentId 造新epoch。具体已完成内容修订、前态/状态格式/revision另核，不能只凭同周期或hash。 |
| 同轮临时结果键 | StateKey+实际固定输入内容及质量修订、requested position与实际 openAt/完成性质、原可知截止、可信前态身份/修订及适用算法；同轮/固定配置关系由编排核。不同 itemId 可引用相同不可变指标结果；结果需有证等价，不跨轮沿用形成值。 |
| 读取历史偏移 | 准确同序列/epoch/算法/参数/实际历史位置及可知内容；读取或重建旧位置不回退/污染当前完成头。 |

当前仅两指标、三信号，采用普通 Java 内部注册、依赖收集及轮内有界映射；不引入通用 DAG/动态插件/每币种线程池或跨运行指标仓库。相同连续状态一轮可供多个实际位置使用：编排从有证前态按必要完成序列顺序计算并共享中间不可变值，仅合并同StateKey的相容下一状态，保实际最远可靠推进及其证明；重复同位置仅一次，历史读取不覆盖较新前态。相互不一致的下一状态不得选“最后完成者”提交，按真实冲突限制/核查。配置或轮中存在多版本实例按各自实际版本，不混算。

<a id="precision"></a>
### 数值及失败口径

继承 [DATABASE 精度][data] 与 [固定V3算法][v3-strategy] 的 decimal-r01：原始有限十进制无损读取，不经 double；34 位有效数字 HALF_EVEN（不是固定34位小数）。有限加减乘精确，不向每步套 MathContext；SMA 和种子用精确和后一次除法；EMA α先一次按34位投影，两个乘积及其和精确，最终一次舍入。递推保存该规则下实际前态值，不用无限精度的替代EMA冒充同版本结果。若实际资源/表示不足，明确受限；非法数、精度/运算溢出为 CALCULATION_ERROR，不得返回0。比较使用该算法规定实际数值，不用页面舍入值；SIG-03 直接精确交叉乘，不需先舍入比例。Portfolio ExactRatio 与此投影区分，不产生第二经济舍入账本。

例：N=5，α为 round34(1/3)，是34位有效数字十进制近似；后续计算使用该实际固定α，不能假设数学上精确1/3或将乘积分别先投影。整数 N/k 先无损校验，秒/微秒及数量单位不隐式转换。人类百分数75表示75%，SIG-03 使用0..100直接比较，不再除100。

| 失败/状态 | 算法处理 |
| --- | --- |
| INSUFFICIENT_RANGE | 原合法范围内确实尚不足必要样本；指标值不可用，信号依赖为UNKNOWN；可返回已证完成种子进度。 |
| GAP / CONFLICT / INVALID_FIELD / CLOCK_UNCERTAIN | 必要根、连续性、版本、字段或可知性缺证；实际依赖UNKNOWN，不跳根、不补0、不将无证前态当初始。 |
| 不兼容 / CONTENT_GONE / RESOURCE_LIMIT | 如实保原身份和限制；可证无关路径继续，等待/恢复依原owner；不擅改参数、用新算法或当前头冒充原内容。 |
| CALCULATION_ERROR | 精确数值/表示失败，不以显示舍入或无效默认值替代；不提交失败的下一状态。 |

<a id="state-contract"></a>
### 可信连续状态与提交

复用 [strategy_calc_state][calc-state]，不新增指标/信号专表。区别算法状态格式与算法语义版本；原可信完成状态的解释、来源与前态必须可证。下列 payload 为现有 seed_state/completed_state/evidence_ref 的逻辑内容，不预定物理列或新表。

| 原字段/对象 | 必要内容 |
| --- | --- |
| stateKey / state_format | 上述实际连续身份，实际实现能解释的存储格式；仅有证兼容转换可复用。 |
| completed_position / input_revision | 已可靠推进的最后实际完成位置及对应真实内容/序列依据。未形成种子时可已有已证完成样本进度；无任何完成进度才空。 |
| seed_state | EMA首N合法样本的实际起点、已证连续样本数、精确和、已用样本/真实证据引用及末位置；SMA 未满窗口的合法样本/窗口证据（适用）。不能仅保计数/总和而无必要可追溯前态。 |
| completed_state | EMA：实际round34 EMA值、固定α、合法种子及完成链必要依据；SMA：实际N个连续窗口的值/可证引用、精确总和及本位置value，或足以准确重建同窗口的必要状态；不强制所有可重建缓存写库。 |
| evidence_ref / revision | 实际起点、序列/字段、适用内容/质量修订、已用原前态/种子/必要值及可信轮推进依据；旧结果需实际revision匹配，hash/最后时间不足以证明。 |

**创建、变更、恢复：** 初始真实状态仅由合法运行/固定配置及准确起点确定，不为查询建立。实际应用不一律清空或继承，按 [APPLICATION](APPLICATION.md#application-transaction) 兼容规则及 StateKey/可信前态核；同源同内容 NO_CHANGE 不推进计算代次，不重建指标。停用时不为其推进无关计算；重新启用或应用需要时，仅从有证兼容完成态按合法连续输入接续或从原合法起点重建；不可把当前值作为EMA种子。合法起点/序列语义/计算代次确有变化须明确 calculationEpoch 并保必要原依据，不声称不同种子起点相等，不用新epoch绕开原缺口或旧轮未知。原可靠行情更正影响已用样本/种子/前态时，不将旧状态继续冒充有效；核真实影响并按原合法证据重建/限制实际依赖，原旧正式结果不追改，不补过去 Candidate/H。SMA 只依赖实际所选连续窗口，必要窗口可可靠重建则不依赖无关更早样本；不以此宣布缺失旧轮均成功或给EMA跳根许可。

**事务：** 组件 evaluate 无业务写；Strategy 正式编排持同一轮固定值、原可信状态修订，在门外纯计算。按 [SYSTEM 资源全序][coordination]、[DATABASE 事务][transactions] 及 [原评估][evaluation] 最终核当前性，必要完成状态/种子、可信进度/原轮防重复、实际关键行为及完整 Candidate 依据同一可靠提交。R07 普通无动作轮不保存完整普通判断或最新完整副本，但必要状态及原轮进度仍可靠；产生任一 Candidate 的轮保存全部应评估对象及实际依据。COMMIT/ACK未知不发布新结果、不让未证状态进入后轮，保原待核，沿 [共同未知][recovery]、[CONTROL 封闭](CONTROL.md#round-closure) 查原身份、新 READ COMMITTED、封闭迟到路径，不能换键重做成功轮。暂停/应用/重启/旧运行结束后旧计算不能越原代次。普通缓存可有界淘汰；真实必要状态和依赖证据不因缓存淘汰丢失，按所属运行原安全清理/恢复合同处理。S07 统一实际事务和原键，不在BUY复制状态提交服务。

---

<a id="st-25"></a>
## ST-25 IND-01 指数移动平均线（EMA）

**IndicatorAlgorithm.evaluate** — componentId=EMA、algorithmVersion=ema-r01。用于 SIG-01 的任一独立MA，不提供独立用户管理或查询接口。

### 输入 / 输出

| 参数/依赖 | 合同 |
| --- | --- |
| MAConfig | kind=EMA, algorithmVersion=ema-r01, n:IntegerText≥1, field:OPEN/HIGH/LOW/CLOSE（缺省CLOSE由CONFIG校验固定）；不重复定义参数或另设周期上限。 |
| position / context | [正式位置](#input-position)；准确15m时间位置、原合法序列/起点、固定值及必要连续完成前态。 |
| prior | 同StateKey的实际可靠 EMA/种子状态；原前态位置须与所需后继序列对应。历史位置不可拿较新完成头当其前态；缺证沿共用恢复。 |
| 输出 | [IndicatorResult](#component-api)，具名 value、实际固定α/样本/种子/完成依据和适用 nextCompletedState；临时形成结果自身不推进完成位置。 |

<a id="ema-algorithm"></a>
### 精确算法

设 N=n，x_t 为所选位置的合法所选价格字段。首N个连续合法位置的算术平均为种子，后续递推。round34 见 [共同精度](#precision)。

```text
alpha = round34(2 / (N + 1))
seed  = round34(exact_sum(first N legal consecutive x) / N)
ema   = round34(exact(alpha * x + (1 - alpha) * previous_ema))
```

alpha先固定；1−alpha、两乘积及和精确，最终一次 round34。N=1 时α=1，种子等于按规定精度投影的首合法样本，后续按原公式；不因此放宽原连续位置/可知/前态要求。不得把上一轮临时EMA、显示值、最后任意价格或本机当前时刻当正式前态。

### 处理与状态

| 场景 | 处理 |
| --- | --- |
| 首次合法完成序列不足N | 逐准确连续完成根累计必要种子样本/精确和、完成进度；value不可用，返回INSUFFICIENT_RANGE及可证下一种子状态。 |
| 首次满N个合法完成根 | 用精确首N和一次除法得到种子；实际完成位置仅推进一次，候选下一状态待可靠轮提交。 |
| 已有种子及后续连续完成根 | 从真实前一可靠完成态或同轮按序得到的合法中间态逐根递推；即使隔过多个正式评估点，也须补齐合法的完成根序列，不补旧正式轮。 |
| 同根完成重复 / 终值冲突 | 同一实际完成位置同可信内容不再推进；不同内容先按 Market冲突/可靠更正及真实影响核，不能按最后到达覆盖或追加一个样本。 |
| FORMING | 用该根之前真实完成态加当前合法形成值临时计算；若恰为N−1个完成种子样本+形成值，给临时种子；不足则不可用。每次形成更新均从前一完成态/完成种子重算，不以上一次形成EMA递推。可同时返回本轮已证新完成前缀的候选下一状态，但不含当前形成根。 |
| CLOSED_OFFSET(k) 读取旧位置 | 取有证的原实际位置结果，或按同版本、同起点及原合法当前可知输入从该位置之前可信前态合法重建；不能用最新EMA倒推，不回退当前完成头。 |
| 缺口、前态/版本缺证 | 限制实际依赖；可按原合法起点与真实证据重建，不能缺根后任意重新 seed 或改参数。 |

正常运行优先复用连续完成态，只处理实际需要的新完成根及当前形成值；历史偏移共享必要的合法序列扫描或可靠中间值，不要求保存全量EMA曲线，不对每次正式轮全历史重算。没有可靠前态且原合法完整输入不能取得时保持 UNKNOWN/受限，而非从近N根任意重种。组件下一状态写入及异常沿 [共用状态](#state-contract)。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-25-T01 · V-02 / X-07/10 | 完成10/12/14/16/18；N3/N5；N1、四个价格字段、默认CLOSE | 前两实际完成值16/14；N1按原公式；独立合法字段及版本，默认仅CONFIG允许字段，不串参数。 |
| ST-25-T02 · V-02/04 / X-07 | 前一完成16/14；形成20→14→合法完成14→重复完成 | 形成18/16→15/14；完成仅一次推进至15/14；不从18/16再次递推。 |
| ST-25-T03 · V-02/04 / X-07/10 | N3完成10/12，形成14→20，最后完成16；不足N、N1首形成 | 临时种子12→14，实际完成种子38/3按round34；两完成样本不污染；N1临时值不当完成。 |
| ST-25-T04 · V-02/04 / X-07/10 | 起点前缓存、非整桶BT起点、缺相邻完成根、跨页冲突、晚到补齐 | 不预热/补前缀/跳根重seed；不足/内部缺口分开；有证补齐仅当前合法重建，不补旧轮。 |
| ST-25-T05 · V-02/04 / X-07 | 完成头位置较新，CLOSED_OFFSET(k)请求更旧位置；多位置、多实例、不同版本/字段 | 只用准确旧位置及其实际前态；不回退当前头；同条件复用有证，版本/序列/位置不串。 |
| ST-25-T06 · V-02/04 | N5 α、34位HALF_EVEN中点、精确乘加再舍入、极大N/k、非法数 | 符合decimal-r01而非double/固定scale/逐乘舍入；资源不足明确受限，不减N/k或填0。 |
| ST-25-T07 · V-01/02/04 / X-01/08 | 保存/删源、同内容应用NO_CHANGE、真实换版、关闭再启用、重启/更正 | 固定依据不改；仅有证兼容接续/合法重建；不清状态换种子，不把旧版本冒充新。 |
| ST-25-T08 · V-04/05 / X-01/03 | 下一状态写失败、COMMIT未知、pause/切版后晚到及重复原轮 | 未证状态不供后轮；成功原轮不重复推进；同事务及可靠封闭；组件自身I/O、业务写/发单0。 |

---

<a id="st-26"></a>
## ST-26 IND-02 简单移动平均线（SMA）

**IndicatorAlgorithm.evaluate** — componentId=SMA、algorithmVersion=sma-r01。SIG-01 可独立选用，不设另一个均线管理入口。

### 输入 / 输出与算法

MAConfig kind=SMA、algorithmVersion=sma-r01，n≥1、field同 ST-25；准确 position 与前N−1个连续合法所选价格，沿 [输入](#input-position)。SMA只需所选窗口实际合法数据，不要求从整个EMA历史递推。输出具名value与实际窗口及必要下一完成状态。

```text
window = exact N legal consecutive positions ending at selected position
S = exact sum(x in window)
value = round34(S / N)
```

普通可重建窗口可采用有界滑动精确总和：在真实新连续位置追加时精确减去离窗原值、加新合法值，再对完整和一次除法；必须能核准确窗口内容、字段、位置/版本，不能用前次已经舍入的SMA乘N当精确和。缓存失效时用实际合法窗口重建；不改变数学公式或算法版本。N1取单合法值按decimal-r01投影。

| 场景 | 处理 |
| --- | --- |
| 完成样本不足N | 原合法连续样本不足，保适用完成窗口/进度，value不可用。 |
| 完成根 | 真实完整连续N窗方有值；同根重复不重复增加；冲突按实际证据保护。 |
| FORMING | 前N−1个实际合法完成值+本根当前合法形成值；临时求和/结果不推进完成窗口，不将同一形成更新重复入窗。 |
| 历史偏移 | 准确目标窗实际值或有证可复用结果，不用最新窗口替换；不回写较旧完成头。 |
| 必要窗口缺口/字段缺失 | UNKNOWN/GAP等；不跳缺根凑N。缺口已不在当前所需窗口且该窗口完整可证时，按实际SMA窗口计算，不声称旧轮/旧窗口已补；EMA仍遵循其独立前态规则。 |

数据及事务沿 [连续状态](#state-contract)，SMA 可保必要窗口或足以可靠重建的实际证据，不新增永久逐根指标历史。合法零成交价格字段、形成/完成、N/k及独立作用域沿共用合同。滑动总和为C类等价优化，待实际精度/性能验证。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-26-T01 · V-02 / X-07/10 | 完成10/12/14/16/18；N3/N5/N1 | 实际值16/14/18；使用精确和一次除法，独立参数及真实字段。 |
| ST-26-T02 · V-02/04 | 上述完成后形成20→14→完成14→重复；N3/N5 | 临时18/16→16/14.8；完成仅一次推进至16/14.8；不重复纳入形成样本。 |
| ST-26-T03 · V-02/04 / X-07/10 | N3合法样本不足、窗内缺根、旧缺根移出新合法窗口、非整桶首段 | 不足/缺证区分；窗内不跳根补样；新完整可证窗可计算，不补旧轮或起点前前缀。 |
| ST-26-T04 · V-02/04 | 滑动与独立精确和、舍入边界、窗口更正、偏移重建 | 数值等价且实际窗口身份一致；不从舍入均值恢复和；旧偏移不污染当前态。 |
| ST-26-T05 · V-01/02/04 / X-01/07 | 不同scope/字段/版本/起点，同轮复用、cache淘汰、提交失败 | 仅准确等价结果可复用；必要前态可靠保存/重建；未证状态不得继续，组件业务写0。 |

---

<a id="st-27"></a>
## ST-27 SIG-01 双均线多头

**SignalAlgorithm.evaluate** — componentId=MA_ABOVE、algorithmVersion=ma-above-r01。原V3 S01 的严格状态比较，不是金叉。

### 输入 / 输出

| 输入 | 合同 |
| --- | --- |
| params | {short:MAConfig,long:MAConfig}，各自独立EMA/SMA/版本/N/价格字段；四种组合均合法，原合同未增 short.n<long.n 约束，本批不新设。 |
| position | 本 SignalItem 的同一合法位置，传给两MA；实际序列/输入截止均准确。 |
| indicatorResults | 由编排按 ST-25/26 提供实际 short.value/long.value、各自 availability/实际前态/版本/位置/证据；同轮相同条件可引用一个不可变值，不共享可变配置。 |
| 输出 | SignalResult，含两实际操作数、各自依据/原因及严格比较结果；不写前次信号状态。 |

```text
if either required MA value is unavailable/incompatible:
    return UNKNOWN with actual dependency reasons
return TRUE if short.value > long.value else FALSE
```

两条MA使用规定的实际算法值作比较；相等FALSE，不用界面舍入或容差修改不等号，不要求上一轮FALSE、金叉、斜率或持续上涨。持续TRUE只是当前信号状态，可在后续合法轮全部机会/保护通过时再买；本组件不产生交易许可。任何一条必要均线无效时UNKNOWN，不用另一条或历史旧值替代。真实 short/long 对应角色保留，不自动交换参数。独立 itemId、父权重、启用及组合结构由后续 ST-30 沿 CONFIG 承接。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-27-T01 · V-02 / X-07 | short/long=11/10、10/10、9/10、UNKNOWN/10 | TRUE/FALSE/FALSE/UNKNOWN，严格比较。 |
| ST-27-T02 · V-01/02 | EMA/EMA、EMA/SMA、SMA/EMA、SMA/SMA；同N同字段、不同字段、不同N | 四组合合法；同位置独立参数准确；同值等于FALSE，不自动改短长顺序或版本。 |
| ST-27-T03 · V-02/04 | 三实例复用EMA7/EMA25/SMA99；不同position/epoch/固定内容 | 仅准确相同需求去重；保三个独立itemId及依据；不同输入不能误共享。 |
| ST-27-T04 · V-02/03 / X-07 | 显示两值相等但实际算法值有严格大小；连续TRUE、无前次FALSE | 按实际算法值判断，不以图表颜色/金叉事件或显示值为准；不另建前次状态。 |
| ST-27-T05 · V-02/04 / X-01/07 | 同轮缺一条实际前态、错scope、缺证输入与独立可信卖出 | 实际信号UNKNOWN，不伪造值或跨scope；无关合法卖出不被连带禁止，组件发单0。 |

---

<a id="st-28"></a>
## ST-28 SIG-02 前收盘价比较

**SignalAlgorithm.evaluate** — componentId=PRICE_ABOVE_PREV_CLOSE、algorithmVersion=price-above-prev-close-r01。原V3 S03 的准确相邻完成根比较。

### 输入 / 输出及处理

params={}；沿原配置 Position，不增阈值。所选根若FORMING，取其实际合法当前价格字段（合法当前前缀close）；若CLOSED_OFFSET，取准确完成根close。前根始终是 selected.openAt−900000000 微秒的15m完成根，必须有独立合法完成、实际覆盖、可知及价格证据；准确同symbol/适用序列、原起点和同轮固定截止。不能只取数据库上一条，不能跨缺根找更早根。

```text
p = selected legal current price (FORMING) or close (CLOSED)
q = legal close of exact preceding completed root
if p or q unavailable: UNKNOWN
else if p > q: TRUE
else: FALSE
```

输入均为实际无损合法价格；原严格比较不引入显示舍入、百分比或额外容差。合法承接价格字段按 Market 原合同核实际适用性，不当作新的执行成交或 best ask。比较不是本根open、15秒前值、图表红绿颜色或跨轮事件。无须独立连续信号状态；actualBasis 保两个真实根及 close/版本、前一根完成证明、实际比较结果或缺证原因。S04-1 仅此信号，不据TRUE直接买入。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-28-T01 · V-02 / X-07 | 前完成close100；所选合法101/100/99 | TRUE/FALSE/FALSE；不与本根open/15秒前价比较。 |
| ST-28-T02 · V-02 / X-07/10 | FORMING、CLOSED_OFFSET(0/2)；准确前根缺、晚到、未完成或更早根存在 | 按时间网格准确前根；缺证UNKNOWN，不缩k、替代前根或事后追认旧终值。 |
| ST-28-T03 · V-02 / X-07/10 | 首合法根无前一合法完成根、起点前缓存、合法承接价及无证承接 | 无前根UNKNOWN；不预热；仅有证适用价格可比较，不产生新执行价。 |
| ST-28-T04 · V-02/04 | 图表K线颜色与前根比较不同、相同根不同修订、后补数据 | 颜色非信号，实际同轮截止与证据准确；旧轮不追改，组件无状态写。 |

---

<a id="st-29"></a>
## ST-29 SIG-03 主动买入成交额占比

**SignalAlgorithm.evaluate** — componentId=TAKER_BUY_QUOTE_RATIO、algorithmVersion=taker-buy-quote-ratio-r01。原V3 S08 的实际成交额比例。

### 输入 / 输出及处理

| 输入 | 合同 |
| --- | --- |
| params.thresholdPercent | Decimal 0..100，两端可等；75表示75%，不再除100。 |
| position | 原合法FORMING前缀或准确CLOSED_OFFSET完成位置；不使用未来终值。 |
| actualInput | 同一根、同一个内容版本的实际 takerBuyQuote、quoteVolume（USDT），字段/覆盖/质量可证，0≤takerBuyQuote≤quoteVolume、quoteVolume>0；非法值不能截断为合法比例。 |
| 输出 | SignalResult 及实际两量额、阈值、比较操作数、根/内容/质量/可知依据；展示比例可派生，不作为正式判断值。 |

```text
if required actual fields/coverage invalid or unknown: UNKNOWN
if quoteVolume == 0: UNKNOWN
return TRUE if exact(takerBuyQuote * 100) >=
               exact(quoteVolume * thresholdPercent) else FALSE
```

不用先除法或舍入比例后比较；等于阈值TRUE，阈值0且总额>0时合法零主动买入可TRUE，阈值100仅实际比例100%通过。总额0即使阈值0也UNKNOWN。Market 先按 [MK-14](../market/INPUT.md#aggregate) 实际去重并分别合量额，不平均各细根比例、不相加同根累计更新、不混用baseVolume、成交笔数或base×close估算。直接合法15m或合法1s聚合按实际证据路径选择，不混加；同根两量额不得取不同修订。无独立信号状态、比例表或额外行情接口；原展示比例和颜色留图表，不回流正式比较。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-29-T01 · V-02 / X-07 | 合法细根80/100、10/20，阈值75及75以上；重复细根/累计更新 | 合量90/120=75%，等值TRUE，超过75阈值FALSE；不平均65%、不重复累加。 |
| ST-29-T02 · V-01/02 / X-07 | 阈值0/100、总量0、主动额0/总额正、主动额=总额 | 合法端点严格判断；分母0永远UNKNOWN，不填0%；非法参数拒绝。 |
| ST-29-T03 · V-02 / X-07/10 | 字段缺失/不同contentRevision、冲突、负数、主动额>总额、缺前缀 | 真实缺证UNKNOWN，不能剪裁、估算或用其他根/未来完整值。 |
| ST-29-T04 · V-01/02/04 | 精确阈值75.00000000000000000001与75%、浏览器显示舍入、重复百分比转换 | 交叉乘准确；前者FALSE、75等值TRUE，不经浮点或二次除100。 |
| ST-29-T05 · V-02/04 / X-01/07 | FORMING更新及CLOSED偏移，合法零成交、图表补历史、固定内容释放 | 保实际版本与位置；图表不触发/补算正式信号；组件无状态写、发单0；必要正式依据由统一轮可靠保存。 |

---

<a id="st-30"></a>
## ST-30 两层买入信号组合

**evaluateGroup** — Strategy 内部纯组合入口，复用 [CONFIG 信号树](CONFIG.md#signal-config) 与 [SignalResult](#component-api)。不增 HTTP、通用表达式语言或独立组合状态服务。

### 输入 / 输出

| 对象 | 实际内容 |
| --- | --- |
| GroupInput | {context:CalculationContext,signalGroup:SignalGroup,signalResults:SignalResult[]}；精确固定配置、同轮实际启用叶及其必要依据。配置/参数校验沿 CONFIG ST-03/04/07，不在运行中自动修复。 |
| GroupResult | {groupId,operator,triState,members:MemberResult[],thresholdPercent?,lowerTrueWeight?,upperTrueWeight?,reasons[],actualBasis}；WEIGHTED 才有实际阈值及L/U；members保活动直接成员与真实依据引用，子组先求值后贡献自身父权重。 |
| MemberResult | {nodeKind:ITEM/GROUP,nodeId,triState,weightPercent?,resultRef}；itemId/groupId及原路径准确，weightPercent 只在适用父WEIGHTED语义出现。 |
| SignalGroupResult | 根 GroupResult 及实际活动节点/子组/叶结果的可靠引用或实际值；必要配置、输入、控制/应用、实际轮依据沿CalculationContext/ActualBasis，不存独立组合快照。 |

### 合法结构及活动成员

根组为第1层，子组为第2层，叶不算层。根可同时有叶及多个并列子组，子组只能直接含叶。AND/OR/WEIGHTED 均可作为根或子组。根始终活动；成员 enabled=true 且所有祖先活动才实际参与。活动组不得空；停用子组不求值、不取其下行情，原字段/版本/层数仍依CONFIG校验，重新启用整树复核。原配置节点各自独立，重复信号实例不合并为一个父成员，即便实际算法结果可共享。禁止第三层、空活动组、重复身份、环、共享可变节点、NOT/反向或任意表达式。真正必选使用明确 AND 作用域，不增必选标志状态机。

固定配置结构/活动成员校验失败时限制实际依赖买入，不能删除非法成员或将整树非法配置仅当一个普通UNKNOWN叶再用OR绕过；已合法配置的活动叶因实际行情/前态不足返回UNKNOWN，按原三态算法参与。实际版本不兼容依CONFIG/R04按实际依赖表达，不静默切换。结构错误、缺失/错轮的活动结果与真实已执行的UNKNOWN不同：编排必须提供准确活动节点集合及每项实际结果/缺证依据，不能伪造已计算或自动移除未计算项，S07最终核完整性。无关合法旧仓退出不受此买入配置失败一刀切。

<a id="group-algorithm"></a>
### 三态及权重算法

| 逻辑 | TRUE | FALSE | UNKNOWN |
| --- | --- | --- | --- |
| AND | 全活动成员 TRUE | 至少一项 FALSE | 其余 |
| OR | 至少一项 TRUE | 全活动成员 FALSE | 其余 |
| WEIGHTED | L ≥ T | U < T | 其余（含 U=T 且 L<T） |

WEIGHTED 权重直接使用人类百分数0..100，活动直接成员各自 w>0，精确合计100；T在(0,100]。非WEIGHTED 不使用本组阈值或其直接成员权重；本组自身作为父WEIGHTED成员的权重独立，不能用子组内部叶权重替代。停用项不计总和，不按UNKNOWN处理；启用后必须按CONFIG重验。L 为 TRUE 权重精确和，U=L+UNKNOWN权重精确和；FALSE权重不进入L/U。使用无损十进制精确加法和比较（非按百分比再除100，不经double/显示舍入），不重新归一化、不从权重推导胜率、资金比例或成交概率。

```text
evaluateGroup(group, fixedActualResults):
    require valid fixed tree and exact active direct member set
    states = each active member's actual triState
             (child group first evaluated using its own operator)
    AND: if any FALSE -> FALSE
         else if all TRUE -> TRUE
         else UNKNOWN
    OR:  if any TRUE -> TRUE
         else if all FALSE -> FALSE
         else UNKNOWN
    WEIGHTED:
         L = exact sum(w of TRUE members)
         U = L + exact sum(w of UNKNOWN members)
         if L >= T -> TRUE
         else if U < T -> FALSE
         else UNKNOWN
    return actual result and required complete member bases
```

例：父WEIGHTED T=60，子组A自身权重60、内部AND(TRUE,UNKNOWN)→UNKNOWN；叶B权重40且TRUE，则父 L=40、U=100→UNKNOWN。不能把A内部已真叶的部分权重直接分摊给父。若A变TRUE，父贡献完整60；若A变FALSE，仅40→FALSE。另 T=60，L=40且UNKNOWN权重20，U=60仍UNKNOWN，不能当FALSE。

### 处理及数据

复用 S04-1 [按需输入](#input-demand)、[复用身份](#reuse-identity)，只解析实际活动依赖，先计算真实叶/子组再求根。普通组遍历即可，不为树建立DAG/规则平台。三态结论可逻辑短路，但不得因此跳过原正式轮实际必需的计算状态或应评估依据；尤其任一 Candidate（包括独立卖出Candidate）所在完整正式轮保原实际启用项必要判断，不能省略或将未计算伪作FALSE/UNKNOWN。实际缺证由相应算法返回理由，不要求伪造值。

组结果为同轮临时派生值，不新增组状态、组合历史表、前次TRUE事件、评分或权重数据库。需可靠保留的实际依据沿 [可信状态](#state-contract) 与 R07/S07；普通无动作轮不恢复全量/最新完整普通判断持久化。组合 TRUE 只是买入一个必要条件，不能绕过六机会和共同保护；此批不提前编制完整 BUY_SLOT。页面配置/显示沿 CONFIG，普通 GET/SSE 不求值或写状态。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-30-T01 · V-03 / X-06 | AND/OR 对 TRUE/FALSE/UNKNOWN 所有两成员组合及多成员 | 原三态准确：AND任FALSE即FALSE，OR任TRUE即TRUE，其余按全真/全假/未知，不把UNKNOWN当FALSE。 |
| ST-30-T02 · V-03 / X-06 | WEIGHTED T60，L/UNKNOWN权重70/30、40/30、40/20、40/10、60/20 | TRUE/UNKNOWN/UNKNOWN/FALSE/TRUE；U=T且L<T为UNKNOWN；不重归一化。 |
| ST-30-T03 · V-03 / X-06 | 父WEIGHTED T60；子A权重60且AND(T,U/F/T)，叶B权重40且TRUE；多个并列子组 | 子先求三态，再完整贡献父权重；分别UNKNOWN/FALSE/TRUE（A为UNKNOWN/FALSE/TRUE）；合法并列数不限为2，不跨层摊权。 |
| ST-30-T04 · V-01/03 / X-06 | 停用叶/子组、重启用、精确权重合计100及微小偏差、阈值0/100、无意义字段 | 停用不参与、不取依赖，结构版本仍验；重新启用重验；合法端点/权重准确，不自动归一化。 |
| ST-30-T05 · V-01/03/04 | 第三层、环/重复ID、空活动组、无效固定配置、错轮/缺活动结果 | 原非法结构拒绝或实际买入受限，不修复、不借OR绕非法配置；真实计算缺证按三态，未计算不冒充已计算。 |
| ST-30-T06 · V-02/03/04 / X-06 | 三个独立itemId复用同一实际指标结果、不同父权重/位置 | 复用计算不合并成员，不重复计算等价实际依赖；权重及各自依据保持，错位置不复用。 |
| ST-30-T07 · V-03/04/19 / X-01/06/08 | OR已真、其他叶未知、产生买或卖Candidate、普通无动作轮及GET | Candidate轮完整必要依据，普通轮不新增全历史，GET业务写0；组合真不等于交易许可或绕六机会。 |

---

<a id="opportunity-contract"></a>
## 六项买入机会共用合同

本批统一 OpportunityFacts、OpportunityInput/Result 及时间/次数事实消费；ST-35/36 的真实价格比较算法、ST-37 完整买入编排及联合验收留 S04-3。继承 [原机会设计][old-opportunities]、[固定V3 Strategy][v3-strategy]、[经济输入][economic-input] 与 [CONFIG 六机会](CONFIG.md#opportunity-config)。每类最多一项、平铺独立启用，全部启用项 AND；空启用集合仅表示无额外机会门槛（TRUE），所有共同保护保持。不得将未实现/未编制规则当作关闭或通过。此处为部分设计，不是允许运行只支持四项的程序。已配置但停用仍按原字段规则校验。

<a id="opportunity-api"></a>
### 调用与数据对象

保原内部纯函数及既有公开复核语义，不为每个机会单设HTTP、DB查询接口、线程或 owner。以下是设计级候选签名与最小合同；P03落实实际经济公开事实及事务参与，S07统一公开 EvaluationApi 及完整轮，S09核接口清单。

```java
interface OpportunityRuleAlgorithm {
    OpportunityResult evaluate(OpportunityInput immutableInput);
}
// 原 StrategyEvaluationApi 的一项，非新服务：
// OpportunitySetResult recheckOpportunities(OpportunitySetInput actualFacts);
```

| 对象 | 必须内容 |
| --- | --- |
| OpportunityDemand | scope/symbol、准确原动作及固定配置引用、所需事实种类、原 now/适用区间、必要本笔身份映射；实际启用项合并查询需求，不直接访问私表。此为原DecisionDemand的适用部分，不新设Portfolio公开入口。 |
| OpportunitySetInput | {scope,symbol,fixedConfigRef,opportunities:OpportunityRule[],ownKey,now,clockBasis,facts:OpportunityFacts,referencePrice?:PriceEvidence}；初检随原RoundInput，复核绑定原可靠Candidate及当前真实依赖/映射。价格仅按实际启用价格规则及原交易要求提供，ST-35/36细化，非四时间规则前提。 |
| OpportunityInput | 上述不可变共用输入及单条实际已启用OpportunityRule；可复用一次已核的实际集合视图、时间及必要公共派生量。不能任由组件自行读取更新后的事实。 |
| OpportunityResult | {kind,triState,reasons[],actualBasis}；记录实际参数、now、适用事实修订/覆盖、原本笔映射、实际比较值及必要身份集合或可证聚合依据；缺值/缺覆盖明确原因，不猜结果。 |
| OpportunitySetResult | {scope,symbol,ownKey,now,results:OpportunityResult[],triState,factRevision,actualBasis,reasons[]}；全部启用项 AND，任一可证FALSE→FALSE、全TRUE或空启用集合→TRUE、其余UNKNOWN。输出原实际证据，不修改原Candidate，不是接纳/发送许可；部分实现不可伪造全通过。 |

OpportunityFacts 为 Portfolio 的原经济/责任公开事实投影，由既有 PortfolioDecisionInput.readRoundBasis 的 RoundEconomicBasis 或适用等价公开事实读取合同携带；不增加第二机会事实 owner 或独立全局计数服务。Trading 从自己原事实及必要 Portfolio 公开能力取得当前复核输入，Strategy 不反向查询 Trading/Account/Backtest/Shadow 私表。实际公开类型组织及原锁核由P03/P04定版，以下逻辑字段不要求一张物理表或一条全量SQL。

<a id="opportunity-facts"></a>
| OpportunityFacts 字段 | 实际含义 |
| --- | --- |
| scope,symbol,factRevision | 准确运行及当前实际事实修订，关联原经济/影响/来源修订；不能只凭一个最大ID/时间戳证明当前性。 |
| coverage | 分实际依赖的覆盖、原范围及截止、可证完整性/未知/冲突、原来源/待交影响与必要修订；至少可区分最新首成交证据、指定历史区间首成交、有效未首成交集合、实际持仓/有效在途价格引用等。已证空集合与不可取分开。 |
| firstFills | 实际 {logicalBuyId,firstFillAt,actualBasis} 按原身份去重；仅需实际启用范围，可包含可证最近firstFill的独立摘要或原等价有证聚合。首成交时间和覆盖真实可证。 |
| pendingLogicalBuyIds | 有效未首成交原逻辑买入集合；包含实际已T-ACCEPT且未首成交、仍有新发送/可能到账等原责任的适用身份，不以交易所可见订单为唯一条件。不能因超时/查无/页面关闭猜无在途。无法证明首成交/原责任有效性时标相应UNKNOWN。 |
| activeRefs | 按原逻辑买入提供 {logicalBuyId,remainingQty?,actualBuyVwap?,pendingQuote?,hasEffectivePending,firstFillAt?,actualBasis} 及各字段可信性；适用真实持仓或有效在途，部分成交仍保VWAP和未成交报价两类实际参考。多实际适用引用不丢弃，精确价/数量/来源证据由原owner提供。此处仅固定原字段契约，ST-35/36定义具体比较。 |
| affectedReasons | 真实未知/受限原因及作用范围，含尚未应用的事实/经济影响；缺证的分量不能用空列表、0、false或最后正常投影当当前已知。 |

所有对象/值只代表当时实际原scope/symbol 及固定证据，不为任一币种建立第二份资产、订单或成交账本。不同 REAL 周期、不同 Shadow、Backtest 子运行及不同symbol不混入；旧周期遗留/外部订单/公共账户影响仍按原共同保护核，不虚构为本周期 logicalBuy 或把它们漏作资金安全无影响。实际原买入来源必须可靠，外部事实不伪造 QSP Candidate/Request/firstFill。数据权威为 [Portfolio原事实][portfolio-data]、Trading原成交/请求及 [SYSTEM共同交接][coordination]；Strategy 不根据余额、打印或快照数倒推出历史。

<a id="opportunity-time"></a>
### 业务时间、覆盖及真实首次成交

now 在正式初检为本轮 evaluationAt；原 Trading 复核使用相应接纳/执行边界的实际合法业务时钟与当前固定事实（沿原 OpportunitySetInput.now），不以旧轮结果代替当前资格，不改变原轮的 evaluationAt。REAL 为真实适用时钟/来源证据，Shadow 为实际合法处理时序与业务时点，Backtest 为固定历史钟，不用机器墙钟或任务处理耗时。原候选时效、控制/应用及实际依赖仍独立复核，复核不生成新正式轮、不延长旧候选，不借较晚 now 重写原判断或复活原已失效请求。

firstFillAt 是准确原 logicalBuy 的**最早可证实际成交业务时点**，不是创建/下单、ACK、经济应用、最后部分成交、接收或重启时间。REAL 沿原成交 businessAt；BT 为固定历史合法观察生效边界，Shadow 为 Trading 实际合法处理并形成事实的生效时刻（[共同模拟][v3-simulation]）。后续同笔 partial、多个share及卖出均不重复首次数或重启冷却。迟到的更早有证Fill按原 Trading 事实归并/Portfolio 经济应用更新当前 firstFillAt/事实修订，可使未来合法判断重新归入真实时间窗；不修改旧正式轮、旧成交时点或从后来事实补过去交易（[V3 Trading 原事实][v3-first-fill]）。已可靠结束的本运行逻辑买入仍是实际首成交历史，不能只扫描当前持仓。新的周期不继承旧机会历史。

所有绝对时间使用原无损 UTC 微秒、15m网格 stepUs=900000000，bucket(t)=floorDiv(t,stepUs)；业务日 Asia/Shanghai，只用于原统计归属，不对机会新增每日重置。时间量精确换算（seconds×1000000、minutes×60000000），不四舍五入；计算使用无损整数及可证原时间精度，超实际表示/资源能力明确受限。收到未来时点、时间冲突或必要源顺序不能证实时，不把异常时间强行钳制到 now，不当作无历史或无在途；覆盖/归桶/比较结论不能证实的依赖为UNKNOWN。若时间只证实范围，只有该实际范围全部给出相同必要结论才可用，不能捏造精确微秒。

按实际启用规则读取真实覆盖，不以查询成功/分页末页、历史缓存、普通判断日志或最新一条DB记录代替全范围证明：

| 依赖 | 所需证据 |
| --- | --- |
| COOLDOWN / BAR_INTERVAL | 本运行截至now的可证最近真实firstFillAt（或有证无首成交）；不必读取全量历史，但必须能证明最近性、原身份及实际覆盖。 |
| CURRENT_BUCKET_MAX | 当前桶内截至now的实际首成交集合及覆盖（桶起点包含，未来部分不计）。 |
| ROLLING_MAX | (now−minutes×60000000,now] 实际首成交集合及覆盖；不按自然分钟/业务日清零。 |
| COOLDOWN / CURRENT_BUCKET_MAX / ROLLING_MAX | 当前有效未首成交完整集合及原责任修订，非只看所需历史窗；不因未首成交占位发生在之前桶/窗而丢弃。 |
| MIN_PRICE_GAP / NEARBY_MAX | 实际相关持仓及有效在途引用、真实价格/数量与覆盖；不为未启用价格规则提前查VWAP或价格分布（另有真实交易需求时依原保护读取）。 |

实际查询区间可合并并共用可证最近值、历史身份集合、pending集合；不得把左开右闭与当前桶起点包含混为同一过滤条件。对足以有证等价的原聚合/计数可避免全量扫描，但必须保能证明精确集合基数、原本笔去重及实际覆盖的证据；单个无依据累计数不够。资源不足或分页/事实修订不一致按影响范围受限，不能把截断页当全集。时间和价格依赖分别核，无关缺价不禁止独立可信时间规则；真实买入仍需要实际执行报价及共同保护。

<a id="opportunity-own-key"></a>
### 本笔身份及原事实去重

| 阶段 | ownKey 的实际含义与处理 |
| --- | --- |
| 正式 BUY_SLOT 初检，尚未 T-ACCEPT | 本轮拟新逻辑买入的唯一候选逻辑身份；可由原RoundKey+BUY_SLOT或候选稳定身份有证映射，仅用于计算本笔1次，不预占、不创建Portfolio逻辑买入，不假称已有订单。不得与任何真实现存身份碰撞。 |
| 原 Candidate 接纳/复核 | Trading 按原(scope,candidateId)唯一接纳映射核实际 logicalBuyId/requestId；尚未可靠接纳使用原候选身份，已接纳后使用准确同一原logicalBuyId。不可由前端或任意参数自报他笔ID排除他笔。 |
| 原接纳结果/映射未知 | 保原身份和可能责任，查原操作/事实，依赖新接纳/发送受限；不能换新 ownKey、猜未占位或以已接纳为已发。 |
| 已合法产生原成交/已越发送责任 | 按原请求/订单/Fill及经济责任处理，不以机会复核另发一笔；仍如实保真实事实及其计数。 |

定义 First=按准确 logicalBuyId 去重后的可证首次成交事实；OtherPending=有效未首成交集合排除**有证同一** ownKey；Own={本笔逻辑身份}。本笔在次数及附近数量的集合运算恰计一次，冷却不把本笔当其他pending，价格间隔不与本笔自撞。只排除有证本笔，不能排除所有 pending、所有同策略/同价或同symbol对象。不同原身份同时间仍是不同笔；同身份重复记录按实际内容/修订核真相，冲突不任选最后记录。部分成交后该 logicalBuy 已有首次成交，不再属“未首成交”集合；其尚有有效余单仍是原真实在途价格/经济责任，不能因退出时间计数集合释放占用。原已首成交且时间不在计数窗的逻辑买入不因剩余买单而重新当未首成交占位；共同订单/容量保护仍核真实责任。

若相关原影响/覆盖未知，不得从部分集合推出正向资格。某项已存在足以**独立证明不满足**的证据（例如确证他笔未首成交阻冷却、完整可证去重下界已超次数上限）可返回FALSE及该实际原因；否则必要证据缺失为UNKNOWN，不以缺证当TRUE或伪造确定FALSE。不得借已知局部结果掩盖整体未清影响、减少Candidate完整依据或解除共同保护。全启用机会AND，不再保留隐含全部未结单禁止买入、每日次数/金额或浮亏限制（原已删除四项Portfolio门槛）；原真实统计、资金、容量、账户/订单及风险保护保持。

<a id="opportunity-recheck"></a>
### 共享读取、复核及持久化边界

1. Strategy 正式轮从准确固定买入配置取实际启用机会需求，组合相关时间范围/字段；按既有 PortfolioDecisionInput.readRoundBasis 固定原 OpportunityFacts、必要事实/经济/影响修订及真实范围，和本轮实际时钟、原Market固定值及控制/应用一致。空机会不产生额外机会查询；不因此停止原必要事实归并、经济及保护。
2. 门外按纯函数使用同一固定事实，生成逐项结果及实际比较依据；本笔初检仅逻辑身份，最多一个新买由S04-3/S07落实。不得在机会内查询最新DB、更新计数、预占、发单或重新触发正式评估。必要时间/集合只计算一次并共享；各实际规则参数及结果仍独立。
3. 正式轮最终在原必要资源保护下核实际scope、控制/应用/执行/事实/经济/影响修订及原真实截止；真实事实已发布待交而本地投影未消费时，不能使用旧正常投影放行。变更影响实际依赖则退出旧资格，按原合法新轮处理；不修改已固定历史证据。R07普通轮仅保必要状态/进度，Candidate轮保实际完整判断及必要机会依据；不为每次计数或冷却状态建立永久日志。
4. Trading 原 T-ACCEPT、后续原真实发送或可靠模拟建单的适用边界，通过同一语义 recheckOpportunities 用原已固定配置、准确候选/本笔映射、当前实际原事实/合法时钟及适用报价复核；新事实/时间/报价变化时不得仅复用旧布尔值。必要完整依据在门外准备，最后核当前修订/时效及可证结果，遵守 [SYSTEM 全序][coordination]、[CONTROL 原订单边界](CONTROL.md#order-boundary)、[V3 Trading][v3-first-fill] 的短门/原身份。门内不得联网、长查询、分页或大计算；所需资源集合变化退出重取，P03落实实际事务/当前性与同原占用核查。机会复核不改原Candidate/固定请求量价、不延长时效、不取得新Claim或重发、不假设资金/容量已核。模拟复核只使用自身合法历史/实时处理钟及模拟事实，不取真实门/账户。
5. 原事实/计数/首次成交统计由 Portfolio/Trading 可靠维护，使用可证等价查询/必要派生状态即可，不新增 Strategy 机会专表、独立冷却计时器、计数缓存权威或第二经济应用。原未知/提交恢复及旧原请求责任沿各 owner；GET、SSE、普通显示/打印不推进机会。结束及清理按所属周期原责任及留存规则，不能删去仍需证明真实资格/防重的事实。

本批仅定义共用消费合同和四项时间次数计算；真实公开字段来源映射、交易所/费用/资金、原事实投影原子性、精确当前报价及价格规则、完整正式 Candidate 提交与模拟恢复由 S04-3/S07/P03/P04 对应阶段承接，不声称这些工程能力已实现。所有规则仍按 [R04][r04]/[R07][r07] 及固定V3 原算法，不新增 A/B 决议。

---

<a id="st-31"></a>
## ST-31 冷却（COOLDOWN）

**OpportunityRuleAlgorithm.evaluate** — 使用 [共用事实](#opportunity-facts)、[业务时间](#opportunity-time) 及 [本笔映射](#opportunity-own-key)，无独立时钟、冷却计数器或定时任务。

| 输入 / 输出 | 合同 |
| --- | --- |
| params | durationSeconds:Decimal>0；精确转换 durationUs=seconds×1000000，CONFIG唯一校验。 |
| facts | 可证最近首次成交/无历史首成交、当前 OtherPending 及本笔实际映射、原覆盖/影响头。 |
| now | 实际业务时间，初检为evaluationAt；必要复核使用原当前合法时间边界。 |
| 结果 | OpportunityResult，实际最新首成交时点或有证空、durationUs、elapsedUs（适用）、OtherPending依据、WAIT_FIRST_FILL或真实不满足/缺证原因。 |

```text
if proven any other effective not-yet-first-filled buy:
    return FALSE / WAIT_FIRST_FILL
if required pending coverage / own identity / latest firstFill / time unproven:
    return UNKNOWN with actual reasons
if proven no firstFill: return TRUE
elapsedUs = now - lastFirstFillAt
return TRUE if elapsedUs >= durationUs else FALSE
```

有其他有效未首成交即使原时间冷却已结束也FALSE；本笔映射准确时排除本笔，不重新计算首次数。无首成交必须有真实全相关范围证据，不从空持仓/空页推断。已证非法未来时点/时间不明按共用UNKNOWN，不算负时间等待。等于时长满足，后续partial不重启。已可靠取消且原未首成交责任确定关闭后才从pending移除；未知订单不当作已结束。本规则关闭不执行该门槛，不增加任何隐藏“只要有未结买单就拒新买”逻辑。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-31-T01 · V-03 / X-06 | firstFill12:00:10，30s冷却，12:00:25同单partial，now12:00:39/40/41 | FALSE/TRUE/TRUE（其他条件通过），原首次不重置，等值满足。 |
| ST-31-T02 · V-03 / X-06 | 无历史首成交且覆盖证实/历史缺证；有其他有效未首成交/仅本笔映射 | 已证无历史且无他pending TRUE；缺证UNKNOWN；他pending FALSE/WAIT_FIRST_FILL；仅本笔不自阻。 |
| ST-31-T03 · V-03/05 / X-06 | 原T-ACCEPT未发、可能已发查无、未首成交可靠结束、其他pending首成交 | 真实适用责任保留/失效按原证据；未知不当无；实际首成交后按新事实判断，不重复计数。 |
| ST-31-T04 · V-03 / X-06 | 冷却停用、切版/暂停/重启、迟到更早Fill、跨日 | 停用不造隐藏pending门槛；原真实firstFill不清零，迟到更正仅影响当前/后续，旧轮不改。 |
| ST-31-T05 · V-03/04 / X-06 | 0.000001秒边界、原时间精度不足、未来/冲突、错scope/原身份未知 | 精确1微秒换算，不隐式取整；必要时间/身份缺证受限，不猜0；纯算法业务写0。 |

---

<a id="st-32"></a>
## ST-32 K线间隔（BAR_INTERVAL）

**OpportunityRuleAlgorithm.evaluate** — 按15m时间桶差判断，不用自然秒数、行情条数、正式轮次数或距离上次订单创建时间。

| 输入 / 输出 | 合同 |
| --- | --- |
| params | bars:IntegerText≥1。 |
| facts | 本运行截至now的真实最近firstFillAt/已证无首成交及最近性/时间覆盖；本项不额外要求其他pending为空。 |
| now / 结果 | 原业务时间；OpportunityResult保实际首成交时点、两个原桶、bucketDiff及参数/依据、真实缺证原因。 |

```text
if latest firstFill / required clock or bucket evidence unknown: UNKNOWN
if proven no firstFill: TRUE
delta = floorDiv(now, 900000000) -
        floorDiv(lastFirstFillAt, 900000000)
return TRUE if delta >= bars else FALSE
```

15m桶网格来自 [正式位置](#input-position)，所需为准确业务时间归桶而非读取行情行；跨桶即可差1，即使相隔1秒。缺无关K线行不改变已证时间桶编号；其他信号/执行所需行情仍独立限制。部分成交不重置起点，跨日/切版/普通恢复不清真实首成交；时间不确定跨桶且无法证结果时UNKNOWN。不另建桶计数器或要求达到 bars×900秒。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-32-T01 · V-03 / X-06 | firstFill12:14:59，now12:15:00，bars1/2 | 桶差1；TRUE/FALSE，不要求已满15分钟。 |
| ST-32-T02 · V-03 / X-06 | 同桶首成交及后续partial，跨多个桶、跨日 | 同桶差0；准确网格差计算，partial/日期不重置，不用行数或正式轮次数。 |
| ST-32-T03 · V-03 / X-06 | 已证无历史/缺最近性证据；存在其他pending、冷却未启用 | 已证无历史TRUE；缺证UNKNOWN；他pending不自动阻本项，其他机会/共同保护独立。 |
| ST-32-T04 · V-03/04 / X-06/07 | 迟到更早实际firstFill更正、边界精度未知、极大bars、错运行 | 当前事实/桶差重新核，旧轮不改；无证归桶受限、不缩bars或跨scope；不读取无关历史行情。 |

---

<a id="st-33"></a>
## ST-33 当前桶次数（CURRENT_BUCKET_MAX）

**OpportunityRuleAlgorithm.evaluate** — 以真实首次成交及仍有效未首成交的逻辑买入身份计算，包含本次拟买；不统计Fill数、share数、Candidate条数或总订单数。

| 输入 / 输出 | 合同 |
| --- | --- |
| params | max:IntegerText≥1。 |
| facts | 当前15m桶内截至now的实际firstFill集合、有证完整覆盖、当前有效未首成交集合及ownKey。已结束的同桶真实首成交仍计。 |
| 结果 | OpportunityResult，实际桶起止与now、去重集合/有证等价基数、原本笔映射、count/max及实际覆盖/原因。 |

```text
bucketStart = floorDiv(now, 900000000) * 900000000
bucketEnd = bucketStart + 900000000
F = logicalBuyIds of proven firstFills with
    bucketStart <= firstFillAt <= now and firstFillAt < bucketEnd
P = OtherPending
A = distinct union(F, P, Own)
if proven count(A) > max: FALSE
else if all necessary coverage / identity / time proven:
    TRUE
else: UNKNOWN
```

全量可证时 count(A)≤max TRUE，等于上限仍允许本笔（已计本笔）。当前桶前的有效未首成交原责任仍进入P；真实首次成交在之前桶的partial或余买单不重复进入本桶首次数/未首成交集合。未首成交到首成交的真实迁移按同一logicalBuy事实去重，不因投影交付先后双计或短暂无占位。缺源事实时不能用计数表默认0。跨桶自然改变查询范围，不建归零任务、不影响原资金/容量及其他窗口。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-33-T01 · V-03 / X-06 | 当前桶首成交1、他pending1、本笔1，max2/3 | 去重3，FALSE/TRUE；本笔不能不计或重复计。 |
| ST-33-T02 · V-03/05 / X-06 | 初检candidate身份、接纳后本笔logicalBuy进入pending、重复原键/映射未知 | 初检和复核本笔恰1；原未知不换键、不猜映射，不排除他笔。 |
| ST-33-T03 · V-03 / X-06 | 前桶pending跨界，前桶已首成交有余单，本桶首成交含已结束及多个partial/share | 前桶未首成交仍计；前桶已首成交不重复计本桶；本桶每真实logicalBuy一次，保独立容量保护。 |
| ST-33-T04 · V-03 / X-06 | firstFill恰桶起点、恰now、下一桶开始、晚到更早Fill跨桶更正 | 采用真实半开桶、截至now且起点包含；下桶归下桶，迟到更正当前事实不改旧判断。 |
| ST-33-T05 · V-03/04/05 / X-06 | 部分页/覆盖未知、待交影响、同身份冲突、真实已证下界超max | 缺必要证据不得TRUE；有证下界超限FALSE保未知原因；不以空页/缓存0放行，不把不同修订拼全集。 |

---

<a id="st-34"></a>
## ST-34 滚动时间次数（ROLLING_MAX）

**OpportunityRuleAlgorithm.evaluate** — 与当前桶次数共用原 firstFill/pending/ownKey，但历史范围使用真实滚动时间窗，不整点/跨日归零。

| 输入 / 输出 | 合同 |
| --- | --- |
| params | minutes:Decimal>0，max:IntegerText≥1；windowUs=minutes×60000000 精确可表示。 |
| facts | (now−windowUs,now] 内真实首成交身份及完整覆盖、当前有效未首成交集合及ownKey。 |
| 结果 | OpportunityResult，实际窗口左右边界及开闭语义、去重集合/有证等价基数、原本笔映射、count/max与缺证原因。 |

```text
left = now - windowUs
F = logicalBuyIds of proven firstFills with left < firstFillAt <= now
A = distinct union(F, OtherPending, Own)
if proven count(A) > max: FALSE
else if all necessary coverage / identity / time proven:
    TRUE
else: UNKNOWN
```

左边界相等不计、右边界相等计；窗口可跨15m桶和业务日，保实际原业务时间。当前有效未首成交占位不受历史窗左边界裁剪；同笔partial仍由原firstFillAt决定是否在窗，不能用后续成交刷新窗口。逻辑买入已经可靠关闭也不删除其仍在窗口内的首成交。查询可按真实所需窗口及可证等价聚合优化；不增固定保留期限使合法长窗口不可复核，不隐式缩N分钟、max或截断实际范围。真实资源不足按共同原因限制，S07/P03验实际来源、资源及事务。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-34-T01 · V-03 / X-06 | now12:05:00，N5分钟；firstFill12:00:00/12:00:00.000001/12:05:00，身份各异，另计本笔，max2/3 | 左边界排除，其余2+本笔1=3；FALSE/TRUE；不按整点清零。 |
| ST-34-T02 · V-03 / X-06 | 窗跨业务日/15m桶，旧逻辑买入partial在窗内但firstFill在窗外，早期pending仍有效 | 按原首成交/窗口判断；老pending仍计；partial不重新首计，跨日不归零。 |
| ST-34-T03 · V-03/05 / X-06 | 与ST-33共用重叠历史集合，初检本笔/已接纳ownKey，重复逻辑身份 | 各自准确区间过滤、去重，本笔1次；不能复用另一窗口的裸总数或合并规则参数。 |
| ST-34-T04 · V-03/04 / X-06 | 长窗口、0.000001分钟（60微秒）、不可无损换算参数、必要历史缺段/真实修订变化 | 合法精确时间不取整，参数非法拒；资源/缺段/旧依据限制实际资格，不缩窗口填0。 |
| ST-34-T05 · V-03/05 / X-06 | 迟到更早Fill移出/移入窗、相同时间不同logicalBuy、原执行复核事实变化 | 真实当前首成交/去重及依赖复核；不改旧轮，不复制事实、重复接纳或将失效候选复活。 |

---

<a id="verification"></a>
## S04-1/2 批次自检与未完成范围

本稿完成 ST-25～34 十项功能（0个新增HTTP）；S04-1 原五个算法章节及27项验收逐字保留，S04-2 新增两层组合、统一OpportunityFacts及四项时间次数机会。两原指标/信号接口八方法语义保持，新增原OpportunityRuleAlgorithm.evaluate语义及内部组合入口；复用原StrategyEvaluationApi.recheckOpportunities公开能力，不新建服务。配置/固定快照/控制/Market/原owner事实及原精度均保持。C类细化：沿原真实活动节点三态组合/完整依据、按需共享原事实及覆盖、真实首成交/时间网格、原本笔去重及当前事实复核；无独立机会计数器/计时任务/状态表。未新增 A/B 阻断，不提前编制 ST-35～37，不是 S04 整体收口。

| 原 RW01 verify-strategy-signals 实际详细场景 | 本稿落实与后续责任 |
| --- | --- |
| 第1项 V-02 / X-07/10：完成/形成/种子/重复/缺根/版本 | ST-25-T01～08、ST-26-T01～05，可信状态/原子提交由S07联合验证。 |
| 第2项 V-02 / X-07：旧S01/S03/S08三信号边界 | ST-27-T01～05、ST-28-T01～04、ST-29-T01～05，准确新编号映射。 |
| 第3项 V-02/04：N/k、位置、状态隔离/复用、迟到 | 共用输入/复用/状态、ST-25-T04～08、ST-26-T03～05、ST-27-T03/T05、ST-28-T02、ST-29-T03/T05、ST-30-T06；S07最终复核保持。 |
| 第4项 V-03 / X-06：AND/OR/WEIGHTED、未知权重及层数 | ST-30-T01～07，原CONFIG结构校验及实际组合均承接；机会/共同保护及完整BUY_SLOT仍由ST-37收口。 |
| 第5项 V-01/02/04：无损配置、版本、第三层/权重、纯计算与状态保存故障 | ST-25-T06～08、ST-26-T05、ST-27-T02/T05、ST-29-T02/T04/T05、ST-30-T04/T05/T07及共用合同；S07真实原子提交继续。 |

| 原 RW01 verify-strategy-opportunity 实际详细场景 | 本稿落实与后续责任 |
| --- | --- |
| 第1项 V-03 / X-06：首成交/冷却/partial/他pending/跨桶 | ST-31-T01～05、ST-32-T01～04；真实业务时钟、冷却关闭不造隐藏门槛。 |
| 第2项 V-03 / X-06：当前桶/滚动/真实VWAP/在途/附近及本笔 | ST-33-T01～05、ST-34-T01～05及共用原事实/ownKey；实际价格间隔/附近算法及其验收待ST-35/36，原价例105/120/122与U10及同logicalBuy附近去重不丢。 |
| 第3项 V-03/05 / X-06：公开真实事实、映射、部分成交、覆盖缺证及执行复核 | [机会事实](#opportunity-facts)、[本笔身份](#opportunity-own-key)、[复核边界](#opportunity-recheck)，ST-31-T02/T03、ST-33-T02/T03/T05、ST-34-T03/T05；ST-35～37继续落实真实价/完整保护，P03/P04实际纵向链及S07事务待验。 |

[原信号验收][verify-signals] 5条均已映射；[原六机会验收][verify-opportunity] 3条中时间次数及共用部分已落实，价格和完整判断未收口。原正式轮5条适用场景仍由ST-37/S07、P03/P04继续承接。所有功能用例 NOT_EXECUTED，静态算例/结构自检不证明实际Java、PG、来源、锁/原事务或经济纵向链。

保留 Human 已接受的三项非阻断编制注意事项：①实际指标状态/偏移/同轮复用身份及等价性，②六机会原事实、精确比较、本笔去重及 P03公开事实/纵向验证（本批定义共用事实与时间次数，价格比较和完整买入仍待编制），③大N/k、资源、固定内容、实际精度与可靠提交工程证据。原 [R04][r04]、[R06][r06]、[R07][r07]、[R08][r08]、[R09][r09]、[R10][r10] 及全部适用 R01～R10、S02/S03 A-01、S03三项NOTE、B-01～05/N1/N2/N3、V/X、52项NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及 [原待验][notes] 保持。实际decimal-r01/前端无损、同轮复用等价、连续种子/更正/偏移/资源、真实时间/来源、PG原子性/并发/ACK丢/旧轮封闭、OpportunityFacts真实覆盖/原首成交/在途及映射、防重与真实源待交影响、P03经济/执行及P04历史/模拟状态隔离均待实测。不得用手拼DTO或静态算例替代真实Fill→Portfolio经济应用→Strategy→Trading接纳的纵向工程验证。不提前关闭真实报价时效B-03或其他合同。

下批仅另获授权后继续S04-3 ST-35～37及整体收口；不回写 CONFIG/APPLICATION/CONTROL/Market、原正式正文或PENDING，不启动S05、Codex、正式迁移、P03或代码开发。

[返回功能目录](#functions) · [CONFIG](CONFIG.md#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[old-components]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#strategy-config-contract
[evaluation]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#evaluation
[data]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#data-semantics
[calc-state]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-calc-state
[transactions]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#transactions
[coordination]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#coordination
[recovery]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#operation-recovery
[r04]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r04
[r06]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r06
[r07]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r07
[r08]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r08
[r09]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r09
[r10]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r10
[verify-opportunity]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-opportunity
[notes]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#open-items
[v3-market]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/MARKET.md
[v3-strategy]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/STRATEGY.md#L65
[old-opportunities]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#opportunities
[economic-input]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#java-strategy-economic-input
[portfolio-data]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#portfolio-data
[verify-signals]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-signals
[v3-simulation]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md
[v3-first-fill]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md#L122
