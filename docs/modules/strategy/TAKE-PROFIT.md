# Strategy / TAKE-PROFIT — 完整经济止盈

> P03-MIG-5 正式定向合入：本文件原P02验收及独立审核结论仅适用于原批准基线；本次P03变化按[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)记录，P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`。原P02批次题注及当时审核/验收说明为历史记录。全部工程NOT_EXECUTED。

> P02 正式迁移稿（S05 收口） · ST-38～41 全部完成；静态编制自检 PASS_WITH_NOTES，已迁入正式目录，未独立审核或Human整体设计验收。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；S05-1 父基线 ca1d46c48ca9751bb870f847b905325aa22fc719；S05-2 父基线 c82b0739a446557cb08b34ccf320a23a3546d3b6；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按 [WORKFLOW](../../06-WORKFLOW.md#checkpoint) 及精简CHART标准，继承 [CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)。Human 已认可S04收口、自检及远端同步，并认可S05前置核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组编制安排。Human已认可S05-1编制、自检及远端同步。本批无新增A/B决议；未开发。

<a id="functions"></a>
## 功能目录

| 功能 | 调用入口 |
| --- | --- |
| [ST-38 FIXED 固定止盈](#st-38) | evaluateFixed（Strategy内部） |
| [ST-39 TRAILING 浮动止盈](#st-39) | evaluateTrailing（Strategy内部） |
| [ST-40 H 推进、独立冻结及恢复](#st-40) | advanceTracking / readTrackingBasis（内部） |
| [ST-41 经济变化及追踪阶段处理](#st-41) | prepareTrackingTransition / checkTrackingBasis（内部） |

四项共用 [完整经济输入](#economic-basis)、[有效金额换算](#thresholds)、[原经济公开接口](#economic-api)、[止盈价格保护及接纳边界](#execution-protection)。不新增HTTP、独立手工触发/提前挂单接口或计算服务。ST-40/41定义实际可信状态、独立冻结及真实经济变化的阶段处理（J04 A-01方案B）。Portfolio真实经济依据见PF-33～37。

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 身份与固定配置 | 准确scope={purpose,businessRunId}、symbol、logicalBuyId、shareId、原buySnapshotId（适用）、唯一当前sellSnapshotId或BT固定配置；核实际归属/绑定修订及版本。每个EXIT(shareId)用自身卖出依据，不能用运行现行买入配置或同logicalBuy其他份额覆盖。 |
| 运行条件 | 原 [CONTROL](CONTROL.md#control-semantics)、[固定计划](CONTROL.md#evaluation-plan)：REAL/SHADOW各运行独立，默认15s且初始化时配置固定；BT固定任务条件/历史钟。不因1s行情、图表、打印、GET/SSE或观察价格变化另触发正式轮；原运行恢复门与客观限制保持。 |
| 配置 | [CONFIG 止盈配置](CONFIG.md#exit-config) 唯一定义合法ProfitConfig；原用户Decimal及单位无损，运行仅按实际完整basis换算。R09覆盖固定V3旧双参数FIXED；不静默批改历史配置/快照/订单，不用当前版本冒充不兼容的旧依据。 |
| Owner | Strategy负责固定/浮动收益条件、必要H状态及正式候选；Portfolio负责完整经济推导、真实数量/双成本及精确保护价求解；Trading负责接纳、实际订单量价、最终精确保护、原订单责任；Market提供合法价格证据。只走允许方向的公开接口，不访问其他owner私表。 |
| 独立保护 | 买入信号缺证不连带禁止可信卖出。仅H缺证不能阻断有证独立FIXED（按原合法绑定）、R05止损或人工操作；真实共同经济/执行/客观保护仍核。止损优先及原责任接管见 [STOP-LOSS](STOP-LOSS.md#st-45)，不用本稿新增自动止损模式。 |
| 数据与异常 | 无损Decimal/IntegerText/TimeUs、原Reason及实际限制，未知不补0。原正式轮、原子事务、原操作/候选恢复及安全留存沿SYSTEM/DATABASE、S02/S03及 [Strategy/EVALUATION st-48](EVALUATION.md#st-48)、[Strategy/EVALUATION st-49](EVALUATION.md#st-49)、[Strategy/EVALUATION st-51](EVALUATION.md#st-51)；不以组件计算或预览、读接口结果当作已提交状态/订单许可。 |

所有功能验收 `NOT_EXECUTED`。以下为设计合同，非实际来源/代码/数据库/订单验证。

<a id="economic-basis"></a>
## 共用完整经济输入及有效金额

继承 [原完整经济][economics]、[Portfolio/ECONOMICS pf-26](../portfolio/ECONOMICS.md#pf-26)、[Portfolio/DECISION-INPUT pf-33](../portfolio/DECISION-INPUT.md#pf-33)、[R09][r09] 及 [R10公共BNB][r10-bnb]。此处定义Strategy需要的真实输入、计算语义和失败边界；Portfolio现行 [Portfolio/ECONOMICS pf-26](../portfolio/ECONOMICS.md#pf-26)、[Portfolio/ECONOMICS pf-29](../portfolio/ECONOMICS.md#pf-29)、[Portfolio/ECONOMICS pf-32](../portfolio/ECONOMICS.md#pf-32) 为经济公式、真实事实映射及精确求解的详细主定义，不能把本稿视作第二经济账本。

| 变量 | 必须保留的真实口径 |
| --- | --- |
| B | 原logicalBuy冻结USDT名义预算；实际partial、手续费、后续预算修改、切卖出快照、普通恢复均不改变。不是实际成交金额或当前运行预算。 |
| C | 当前合格share完整剩余economicCost，包含已证BNB买费原业务时点历史USDT价值；必须可信且正。cashCost仅用于实际现金分类，不代C。 |
| Q | 当前share完整实际净剩余基础资产数量，买费扣基础资产已反映在净Q及单位成本，不重复折价扣费。 |
| q | 对Q按适用step向下取得全部合法可卖数量；原正常收费模型卖费为USDT/BNB。尾量Q−q及其成本仍是真实资产；不能用free、占用后任意可卖子集或拟卖比例重定义Q/C。 |
| W | 同share实际买入来源成交加权均价（止损需要），不含手续费，非logicalBuy所有后来成交的VWAP；止盈不强制读取无关W。 |
| p / G | p为本次实际适用价格证据；G=q×p，预计毛款而非真实成交。 |
| u_s / V_s | 收费情景s下预计USDT卖费及预计BNB卖费的有证USDT价值/有限上界；实际价格、费用数量/资产、分支与可达性依据均须可证。 |
| P / H | P为完整成本覆盖后的预计净利润保护值，H为同追踪阶段/兼容basis的可信正式观察USDT峰值；均非实际实现利润、价格峰值、收益率峰值、发送H或NAV的H_nav。 |

对全部适用且可达收费情景s：

```text
P_s(p) = q * p - u_s(p) - V_s(p) - C
P(p)   = min_s P_s(p)
profitRate = P / C  (only when C > 0 and complete basis is proven)
```

情景的有限费用上界、合法混合分支及量化必须完整覆盖，不能选择较有利情景、相加互斥分支或以单一路径证明未来收费。未知/冲突/无可靠有限上界则P未知。实际费用原事实独立可靠处理，不因未知P丢已证分量。BNB不足/为零本身不是禁止条件；有证普通路径及全部其他实际保护成立才可继续。公共BNB由原账户/经济owner核原币实际一次扣量、历史等值及支付资格，不计入任何独立运行投资资产NAV，不虚扣USDT、不设独立币种BNB钱包/订单硬预占或自动补BNB。当前BNB市价只用于适用当前估值及预计卖费，历史买费/实际成交费按各自原时点可靠价值，不重估已实现历史。模型外收费照实保存并限制实际依赖，不能猜0、拒收Fill、改B或缩量。模拟用各自固定模型：买费扣基础资产、卖费扣USDT，不要求或虚构真实/虚拟BNB。

全部合法q必须能形成一张合法全量订单。q=0、实际交易规则/占用/支付等不允许时限制退出；不选择更小数量、拆单、缩C或阈值来促成交易。观察所需可证完整经济与实际发送资格分离：不把独立暂缺bid或纯执行限制本身当作历史H不兼容证明；若该限制使实际必要q/P或合法正式观察不能证明，则相关收益观察同样受限。原卖单自身占用下的R05接管观察按原完整经济可证范围，不因此再预占；TRAILING的原冻结规则仍适用。P使用完整C，即使q<Q，也不先扣除尾量成本；真实partial仅按实际消耗结转双成本，真实尾量保留。P不是最终已实现利润或成交保证；实际经济owner按真实Fill/fee/成本处理，不能把预测值写作真实结果。

<a id="profit-price-input"></a>
### 行情、费用证据及用途分离

| 实际阶段 | 所需证据 |
| --- | --- |
| REAL正式P/H观察 | [MK-18](../market/PRICE.md#mk-18) CURRENT_TRADE的合法当前真实成交R，年龄上界严格小于3s且实际尾部、来源、时间、可知性等满足；不拿K线high、无成交承接close、bid或事后补取当正式观察。 |
| REAL止盈实际执行 | [MK-19](../market/PRICE.md#mk-19) 有证有效BEST_BID及适用报价独立政策；最终核价格/质量头及有效期。盘口时效仍为原D待验，不套成交3s、BNB5s或15s评估间隔。 |
| 预计BNB卖费 | [MK-20](../market/PRICE.md#mk-20) 适用REAL_BNB_EXIT_FEE_CURRENT价格，年龄上界<5s及实际完整证明；有证收费情景确实不依赖BNB时不无条件要求BNB价。 |
| BNB历史实际费 | [MK-21](../market/PRICE.md#mk-21) 原业务时点前或同刻合法最近价，最坏年龄≤60s、完整覆盖/同时间规则；不以当前价或旧显示估值填缺。 |
| Shadow/BT | [MK-18](../market/PRICE.md#mk-18) SIMULATION_REFERENCE及[共同模拟](../trading/SIMULATION.md#simulation-reference) 原固定/合法已知已完成1s参考、用途及时效/可知边界；不读未来目标秒，不套REAL盘口或机器墙钟，Shadow实际接收核验处理栅栏、BT固定历史钟分别保持。 |

正式观察固定同轮实际Market内容及可知截止（[MK-16](../market/INPUT.md#freeze)）；每个实际经济/行情依赖保scope、symbol、用途、目标时间/有效期、原内容及质量/费用修订。一个兼容有证BNB输入可供多个实际需求共享不可变证据，但各运行/份额自身成本、费用覆盖、可支付性及状态独立。价格自然过期即使没有新消息也须核，不能借旧头延续资格。[MK-22](../market/PRICE.md#mk-22)更正/失效按真实影响传播；新旧观测间普通输入变化与历史经济定义实质变化区分，不凭每次市价更新就重算旧H，也不在无法证明兼容时继续使用旧H。

<a id="thresholds"></a>
### 有效USDT阈值及精度

| 原配置 | 有效值 |
| --- | --- |
| FIXED T为USDT | T_eff=T_usdt×C/B |
| FIXED T为净收益率 | T_eff=T_rate×C |
| TRAILING A/F为USDT | A_eff=A_usdt×C/B；F_eff=F_usdt×C/B |
| TRAILING A/F为净收益率 | A_eff=A_rate×C；F_eff=F_rate×C |
| TRAILING 金额回吐D | D_eff=D_usdt×C/B（A/F选收益率时仍相同） |
| TRAILING 比例回吐r | r=用户百分数/100；直接作用于USDT H，不再乘C/B |
| 后续R05 L（共用换算） | 金额L_usdt×C/B或规范化L_rate×C；S06定义止损合法性及固定S，不能套用止盈门槛。 |

有效金额使用可信C>0；涉及C/B的实际路径还须可信B>0，不能非法除法。人类百分数1表示1%，仅一次无损除100；T150%合法，不因高收益率另设上限。A/F实际同单位且0<F<A、D>0或0<r<1，保持CONFIG联合校验；非法源配置不得被运行算法悄悄修复。原B、C、真实参数、单位、规范化值及实际有效金额须可核，参数保存不预存某一份额换算结果。新完整C改变可重算有效金额，但不自动改变历史H/原订单保护。

源数值无损，精确经济派生沿 [DATABASE 数据语义][data]、[经济精度](../portfolio/ECONOMICS.md#pf-26) 的ExactRatio（整数分子/正分母约分）及decimal-r01（34位有效数字 HALF_EVEN）原适用投影；保原exact、投影值/版本及basis。实际正式比较须符合原有证精度尺度，不得通过页面四舍五入、二进制浮点、先截断中间经济金额或不相容投影改变边界；无法证明实际所用精度/比较依据则受限。Trading最终以精确值、真实tick/step和全费用情景核保护。不把指标舍入规则任意扩展为截短真实成交/费用或订单精度。

<a id="economic-api"></a>
### 公开经济调用合同

沿 [原Java经济输入][economic-input] 原五项语义，不新增公开服务、第二RoundEconomicBasis或另一个成本计算器：

```java
interface PortfolioDecisionInput {
    RoundEconomicBasis readRoundBasis(RunScope scope, DecisionDemand demand);
    ShareApplicationBasis readApplicationBasis(RunScope scope, Set<ShareId> shares);
    ExitQuote quoteExit(ShareEconomicBasis basis, PriceEvidence reference);
    ProtectionPrice solvePrice(ShareEconomicBasis basis, ProtectionTarget target);
    BasisCheck verifyCurrent(DecisionDependency dependency);
}
```

这些是P03候选公开能力，调用者按真实用途/允许方向取得；不表示已实施。Strategy复用BUY的 [CalculationContext](BUY.md#component-api) 及原RoundInput/Decision/Candidate；下列为适用经济字段的实际组织，不强制类数或存储列。

| 对象 | 必要实际字段及语义 |
| --- | --- |
| RoundEconomicBasis / DecisionDemand | 复用 [BUY](BUY.md#opportunity-api)、原正式轮实际旧share集合、轮初资金/容量/原事实及影响修订；需求含准确scope/symbol及实际旧份额退出/应用/止损所需分量，不为未启用功能强取W、BNB或保护价。 |
| ShareEconomicBasis | {scope,symbol,shareId,logicalBuyId,B,C,Q,q,W?,step,tick,filterRevision,feeScenarios/actualBounds,actualAllocations,source/economic/basisRevision,remainingLiability,applicableRestrictions}；原完整值、精确派生/投影、实际归属及必要成本/数量/费用闭包；未证字段明确受限，不能返回虚构合法全量q。 |
| ShareApplicationBasis | 复用 [APPLICATION](APPLICATION.md#application-basis) 原选择集合、实际份额/订单/占用/经济及兼容依据；[ST-40](#st-40)/[ST-41](#st-41) 定义状态/阶段；[PF-34](../portfolio/DECISION-INPUT.md#pf-34)提供真实经济变化及原责任证据。 |
| ExitQuote | {actualPrice,exactP?,ratio?,scenarioValues,projection?,quantity,basisRef,price/feeRevisions,availability,reasons[]}；原实际价格用途、每情景费用/上界和必要原证据、同完整C/q下的预计P；不可用不填0或假设完整。 |
| ProtectionTarget | {kind:PROFIT_FLOOR/STOP_PLAN,exactThreshold,basisRef}，附准确原参数/单位/保护语义及精度依据；FIXED传T_eff、TRAILING传F_eff；STOP_PLAN传−L并另核0<S<W等原规则，S06展开。 |
| ProtectionPrice | {lowestProvenTickPrice?,allApplicableScenariosProof,actualQ,rule/price/fee/basisRevisions,availability,reasons[]}；最低有证合法tick保护价及完整全情景证明，不能形成合法价/全量订单则受限；不返回猜测或把bid当净利保护价。 |
| BasisCheck / DecisionDependency | 原scope/subject/操作、准确依赖、实际修订及其适用性/原因；有证无关变化可独立，不用旧缓存或单个READY/最大revision代替。原待交未清影响按SYSTEM限制。 |

五个方法的完整实际公开主定义见[Portfolio PF-33～37](../portfolio/DECISION-INPUT.md#functions)，本节为S调用视角，不是第二接口或DTO权威。普通正式轮、实际ACTION_RECHECK及应用准备准确区分；PF-33/34实际同一短RR（或有证等价完整截面）、原全部必要成员/关系/源与经济影响，PF-35/36仅固定输入纯算，PF-37在原实际保护下核原依赖且CURRENT不等交易许可。J04不再要求历史a/b映射；P仅提供真实经济定义、前后变更及原更正闭包。独立PF-32整单保护的M0/p0/q0、实际R_done/Cr及T所证qr与原授权/分配对应，不能由普通ShareEconomicBasis/quoteExit替代或从Q推qr；不增加第六方法。正常QSP原请求、原买入快照或BT固定配置条件及已证外部/疑似未知见[DATABASE](../../03-DATABASE.md#data-semantics)及PF-01；不复制他owner事实或读私表。

调用：先门外准备实际合法Market及Portfolio固定经济输入→纯计算quoteExit及阈值/收益条件（按实际owner边界）→按实际阶段准备适用保护求解→统一正式轮/接纳及发送按 [SYSTEM 全序][coordination] 最终锁核真实basis、可知性、修订、到期及实际保护。quoteExit/solvePrice只消费原固定输入、不给订单许可，不在短门内网络/分页或大计算；必要资源集合变化先退出重新固定。真实费用/成本/来源及模拟见 [Portfolio/ECONOMICS pf-20](../portfolio/ECONOMICS.md#pf-20)、[Portfolio/ECONOMICS pf-23](../portfolio/ECONOMICS.md#pf-23)、[Portfolio/ECONOMICS pf-27](../portfolio/ECONOMICS.md#pf-27)、[Account/SOURCE ac-04](../account/SOURCE.md#ac-04)、[Trading/SIMULATION simulation-model](../trading/SIMULATION.md#simulation-model)；不重复在Strategy、Trading实现相互独立经济公式。实际owner可内部有证复用同轮不可变经济/行情及计算结果，必须核实际完整身份、用途、费用情景、价格和修订，不缓存跨份额/运行可变经济。

<a id="profit-decision"></a>
### 内部止盈输入、结果及正式事务

| 对象 | 逻辑字段 |
| --- | --- |
| ProfitInput | {context,subject:EXIT(shareId),shareBasis,actualSellFixedRef,profitConfig,exitQuote,controlBasis,applicableProtection}；准确固定sellSnapshotId或BT固定内容、绑定/原控制/应用/执行/前态、实际共同保护及S06止损优先所需依据。 |
| TrackingInput（仅TRAILING） | {trackingEpoch,activated,peakH?,peakBasis?,peakObservationRef?,activationBasis?,freezeReasons[],revision}；原可信状态和实际兼容/合法观察依据；缺证不是未激活。完整状态规则及阶段处理见 [ST-40](#st-40)/[ST-41](#st-41)。 |
| ProfitDecision | 复用Decision的EXIT适用内容：{subject,snapshotOrFixedRef,outcome:EXIT/HOLD/SKIP/UNKNOWN,actualProfitData,reasons[],nextState?}；actualProfitData含B/C/Q/q、观察价/用途、实际P/精确依据、原有效阈值、TRAILING实际激活/H/line及原适用限制。不新增独立Decision状态机。 |
| 拟提交止盈Candidate | 原CandidateView的FIXED或TRAILING、稳定candidateId/roundKey/subject、固定卖出依据、实际q/basis/观察、原T_eff或F_eff保护目标、适用量价依据、控制/应用/执行及原依赖修订/有效期；TRAILING另保真实激活、H/回吐计算依据。只在整轮可靠提交后可读作Candidate，不是订单或预占。 |

每个实际旧份额一项EXIT，先旧后新，不在本轮退出本轮新买。先按原实际冻结/兼容证据与控制确定合法观察及适用收益条件，再核原自动卖出资格及同份额止损优先；不能只以三态收益结果代替完整实际许可。S06主定义有效止损触发/接管，存在合法止损优先时不生成重叠止盈候选；仅H缺证不阻断可信独立止损，其他共同限制仍核。BUY不依赖无关卖出条件通过，旧仓处理不依赖无关买入信号。

组件只返回Decision及必要候选下一状态，统一正式轮最终核全部对象（无缺/多/重）、固定输入/原前态、原控制/应用/执行/经济/事实/影响/行情及原时效；同事务必要状态/关键事件/候选/可信进度，S07唯一主定义。普通无候选轮不保存完整普通判断或最新副本；凡有任一Candidate的轮保全实际判断及必要证据。原 [R07][r07]、[共同未知恢复][recovery]、[CONTROL 封闭](CONTROL.md#round-closure) 保留：COMMIT未证不发布新候选或可信H、不供后轮，核原排他、新READ COMMITTED及迟到路径封闭，原成功轮不重复推进/造第二Candidate。UI只读原可靠投影，不在GET/SSE补评估、恢复或发单。

<a id="execution-protection"></a>
## 共用止盈订单价格保护与原责任

[原FIXED](#st-38) 的执行保护门槛为T_eff，[原TRAILING](#st-39) 的执行保护门槛为F_eff。收益触发与实际保护报价不是同一个步骤；不在买入时提前建立止盈计划/预挂GTC，不把TRAILING line或A设成订单最低盈利目标。

1. 依据实际完整C及全部合法q、实际适用费用情景/有限上界与同basis的精确目标M，Portfolio原solvePrice求有证最低tick合法保护价 p_min，使每一适用情景的P_s(p_min)≥M；等价P(p_min)≥M。费用量化/复杂费可能破坏简单反算或单调性，不把未经证明的单调搜索/浮点近似当充分证明；实际求解算法见 [PF-29](../portfolio/ECONOMICS.md#pf-29)，最小性/资源实际工程证据仍待验。
2. Trading按原AUTO_EXIT LIMIT GTC定价，取p_min与有效当前bid的较高者，再按适用tick向上对齐；模拟取原合法已知提交参考，不要求真实bid。最终核实际固定价格下全部适用费用情景、全量q、资金/费用支付能力、精确filters及共同保护；若仍不能证合法、不能形成一张合法全量单则受限。不因行情/不成交风险降低M、缩量、拆单或选更低成本。这里不规定S06的固定止损S定价，也不将人工卖出套盈利门槛。
3. 可靠完整正式轮Candidate仍只是建议。Trading按(scope,candidateId)唯一接纳，核原策略/当前性、准确份额与实际经济/数量/占用、原应用/控制、收费、价格及事实修订；T-ACCEPT原意图/请求、预占及回执可靠一致。每份额最多一项未结自动卖出责任，Candidate尚未接纳不占用。具体接纳、Claim/发送H或模拟建单按 [CONTROL 原订单](CONTROL.md#order-boundary)、[Trading/EXECUTION acceptance-transaction](../trading/EXECUTION.md#acceptance-transaction)、[Trading/EXECUTION tr-08](../trading/EXECUTION.md#tr-08)、[Trading/SIMULATION simulation-acceptance](../trading/SIMULATION.md#simulation-acceptance)、[SYSTEM][coordination]，P03/P04主定义。
4. REAL/SHADOW候选最迟下一计划评估点前有效，漏轮不延长；必要控制/应用/事实/保护可提前失效，BT按固定历史钟不套墙钟TTL。固定原请求量价后不得在最终复核偷偷改价/量、降低盈利目标或重领Claim。失去新执行资格查原请求，只有证未交接且封旧路径后才释放确定未用责任；未知保原责任。已越发送H或已生效旧单不因候选到期、普通行情/信号变化、切版、提高新目标、暂停/重启自动撤改或重挂。
5. 实际partial、费用、经济更正照原根应用；未可靠结束不逐Fill重新定价，不把整份C或门槛机械套到剩余未成交责任，不建立重叠卖出。原订单终态、实际成交/费用、经济/占用及余量核清后，余share仍保原卖出绑定，下一合法正式轮按新完整C/Q与原B换算（TRAILING还须原ST-41真实变化及阶段处理）；全退出结束追踪。实际尾量保原量/成本。
6. 可靠经济更正确证原自动止盈保护失效时，Trading沿原独立安全撤核（[Trading/EXECUTION pf32-safety-cancel](../trading/EXECUTION.md#pf32-safety-cancel)、[Portfolio/ECONOMICS pf-32](../portfolio/ECONOMICS.md#pf-32)）核原订单授权、实际已实现部分、未成交责任、尾量/成本/费用及原门槛对应关系；R09新FIXED原保护用T的实际语义。缺证/UNKNOWN并非已证失效，普通行情或新配置变化不授撤核；原客观禁写仍适用。准确单张撤核不扩批撤、STOP/ONLY_NEW、cancelReplace、自动重试/补挂。R05合法止损接管为独立特定授权，S06定义，不以本安全撤核替代。现行 [Portfolio/ECONOMICS pf-32](../portfolio/ECONOMICS.md#pf-32)、[Trading/EXECUTION pf32-safety-cancel](../trading/EXECUTION.md#pf32-safety-cancel) 落实原保护对应关系及实际费用闭包，不能以本设计的算例证明工程实现。

不新增保护价格数据库、单独止盈订单管理表或第二执行权限。实际必要价格/依据随原正式关键轮、Candidate及原请求留存，查询只读。

---

<a id="st-38"></a>
## ST-38 FIXED 单目标固定止盈

**evaluateFixed** — Strategy 内部当前收益判断，无追踪状态。由统一正式轮调用，复用上述共用经济输入及价格保护。

### 输入 / 输出

| 对象 | 合同 |
| --- | --- |
| ProfitConfig | FIXED / unit:USDT或PERCENT / target:Decimal>0；[CONFIG](CONFIG.md#exit-config)原定义。无F、A、D/r、H或目标锁存字段；不隐式补F。 |
| 经济及控制 | ProfitInput，实际完整share Q/C、原B（金额换算适用时）、全量q、合法当前观察P及精确依据、实际控制/卖出资格及独立止损优先依据；不读取无关历史H。 |
| 输出 | ProfitDecision；若满足原条件拟FIXED Candidate，实际M=T_eff、P/经济/观察及有效期依据；不返回H/activation/追踪epoch或实际订单。 |

<a id="fixed-algorithm"></a>
### 算法

```text
verify actual fixed config, share/binding and legal formal observation
if no lawful formal observation: SKIP (preserve actual restrictions)
derive T_eff using exact current C / original B or normalized T_rate * C
if necessary economic / price / threshold evidence unknown: UNKNOWN
if P < T_eff: HOLD
if sell permission / complete execution protections or stop priority fail:
    SKIP or UNKNOWN according to actual evidence
else:
    EXIT advice(kind=FIXED, protectionTarget=T_eff, q, actualBasis)
```

P≥T_eff时收益条件成立，等号满足。必要保护不齐不生成新候选；不是成交保证。不锁存曾达到目标，后续P低于目标时不根据上一轮补发。目标变更须原合法快照/改绑，不能修改既成原订单。无固定止盈状态表、独立目标计划或新触发HTTP；FIXED→FIXED不造H，TRAILING→FIXED合法切换沿APPLICATION及 [ST-41](#st-41) 并保原历史。实际执行按 [价格保护](#execution-protection) 以T_eff求保护价，不能偷偷用更低F。

### 数据及页面

必要实际T/单位、T_eff、当前P、全量basis及原收益/限制、候选依据随原统一正式轮保留规则；不为每个普通轮写一个固定止盈历史或保存动态阈值副本。配置界面仅显示目标单位及T；持仓/订单只读展示实际使用目标、有效金额、可证预计P、实际限价/原责任及受限原因，实际收益由Portfolio。GET不重新计算正式P或补触发；原普通结果未保存则如实未保留，不以旧值冒充当前。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-38-T01 · V-10 | B=C1000/T10USDT，P9.99/10/10.01；B1000/C1003/T10USDT或1%，P9.99/10.029/10.03/10.50，T2% | T_eff10/10.03/20.06，等值满足；真实边界准确，不以原百分数直接与USDT比较。 |
| ST-38-T02 · V-01/10 / X-24 | T150%、T0/负数、FIXED含F/activation、百分比往返、旧双参数固定依据 | 合法正数无新增上限，非法拒；只保存T、不设隐藏F/锁存；1%一次规范化，历史原语义不静默批改。 |
| ST-38-T03 · V-10 / X-24 | Q0.00999/C1000/p101000/普通卖费率0.001；C1003/G1010/V3；P6/4混合覆盖全/缺上界 | P7.98101非8.99；P4非现金10；完整情景取min4，不叠互斥费、不择6；缺可靠上界UNKNOWN。 |
| ST-38-T04 · V-10 / X-24 | Q0.010009/step0.00001/C1003/B1000、T10、p101400/101500、费率0.001 | q0.01000，尾量0.000009，P9.986/10.985对10.03否/是；不缩C/拆单；真实Fill仅结转实际成本。 |
| ST-38-T05 · V-10 | B/C/必要fee/basis/实际q缺证或非法，P20.059显示20.06/T_eff20.06，q=0 | 不除零、填0或用显示舍入；必要证据缺失UNKNOWN/受限，确证低于目标不满足；独立事实继续。 |
| ST-38-T06 · V-02/05/10/20 / X-03/24/26 | 合法R/独立bid缺证或过期；p_min、bid较高者、向上tick、量化混合费导致简单反算不足 | 独立行情用途与执行资格，不猜盘口TTL；T_eff同一目标，最后全情景精确核；不能证最小保护价/合法全量单不发，不能提前挂单。 |
| ST-38-T07 · V-09/10/15 | RUN关卖、PAUSED、重启恢复门、此前达到T但当前P不足、无关买入UNKNOWN | 不造新单/锁存/高频补轮；有证独立退出不被无关买入或H缺证连带；原事实/订单继续。 |
| ST-38-T08 · V-05/10 / X-03/24 | Candidate到期、T-ACCEPT/Claim/H前后、控制/经济变动、切版提高T、原请求已固定 | 当前性及精确保护复核；H前不合格不发送/仅证未用释放；H后原责任，不改量价/重挂/重领。 |
| ST-38-T09 · V-07/10 / X-04/24/30 | 原GTC部分成交/终态费用未知、可靠结束后余份额、经济更正确证/未证保护失效 | 原单保留，非逐Fill重设；核清后新完整C/原B换算；仅有证原保护对应关系及独立授权才撤核，不自动补卖。 |
| ST-38-T10 · V-09/10/12/13 | 合法同份额止损触发、人工/原安全撤核，REAL/Shadow/BT固定条件 | 止损优先且不重叠；不把T门槛套S或人工；三用途同语义独立事实，模拟不触真实账户/BNB/发送H。 |

---

<a id="st-39"></a>
## ST-39 TRAILING 浮动止盈

**evaluateTrailing** — Strategy内部基于可信实际追踪阶段与合法正式观察的激活、峰值和回吐收益判断。完整推进/冻结/阶段合同见 [ST-40](#st-40)/[ST-41](#st-41)，本节给已确认算法的输入/输出。

### 输入 / 输出

| 对象 | 合同 |
| --- | --- |
| ProfitConfig | TRAILING / unit:USDT或PERCENT / activation:A / floor:F / drawdown:{kind:AMOUNT或RATE,value}；同单位0<F<A，AMOUNT为D>0 USDT（独立于A/F单位），RATE为人类百分数0<value<100；二选一。 |
| 经济及合法观察 | ProfitInput，实际完整C/Q/q/原B、同basis可信P、原固定配置/控制、必要独立冻结及实际兼容证据；只依赖合法当前正式观察。 |
| 原追踪状态 | TrackingInput；准确share/trackingEpoch及原激活、可信H、原实际峰值/激活/冻结及兼容依据、revision；未激活无H，不用0或缺行补状态。 |
| 输出 | ProfitDecision，实际A_eff/F_eff/D_eff或r、激活、实际H/line及原因、必要候选下一状态；满足完整资格时拟TRAILING Candidate，保护目标M=F_eff，非line/A_eff。 |

<a id="trailing-algorithm"></a>
### 算法及实际回吐边界

```text
trailing(config, shareBasis, priorTracking, currentQuote, controls):
    verify actual legal fixed config, share/binding and formal observation
    if not lawful RUN/eligible historical observation or recovery gate:
        return SKIP, preserve prior
    if actual H observation frozen or compatibility unproven:
        return restricted, preserve prior evidence
    if necessary P / threshold / actual prior state unknown:
        return UNKNOWN, preserve prior evidence
    derive A_eff, F_eff and D_eff or r on the same actual basis
    next = prior
    if not next.activated and P >= A_eff:
        next.activated = true
        next.H = P, record actual activation and peak evidence
    else if next.activated and P > next.H:
        next.H = P, record actual peak evidence
    if not next.activated:
        return HOLD, next
    line = max(next.H - D_eff, F_eff)            # AMOUNT
           or max(next.H * (1-r), F_eff)        # RATE
    if F_eff <= P <= line:
        if actual sell permission and protection permit
           and no applicable stop priority:
            return TRAILING advice(q, F_eff, actualBasis), next
        return SKIP/UNKNOWN with actual reasons, next
    return HOLD, next
```

合法观察先推进激活/H再判断回吐，已激活后P跌回A_eff以下不取消激活；H只在同一兼容basis下合法提高，普通P降低不降低H。等于A激活，等于回吐线及最低F满足相应比较；低于F不产生新TRAILING Candidate（不是止损），不因原H很高或曾达到回吐线而补发。新激活和已有状态均执行同一正式公式；不能以实际阈值或历史P伪造新激活。金额D_eff按C/B，比例r直接作用USDT H不再折算；保实际精确阈值/观察/峰值及原适用投影，不按显示舍入比较。

| 已证算例（金额USDT，原共同保护仍需核） | 正确预期 |
| --- | --- |
| B=C，A20/F5/D10，P19→20→35→25 | 19未激活；20激活H20；35提高H35；25满足line25且≥F；比例r20%时H35的line28。 |
| B=C1000，A2%/F1%/D15，已激活H22，P6/10/11 | A_eff20/F_eff10/D_eff15；line10；否/是/否。 |
| B1000/C500，A2%/F1%/D15 | A_eff10/F_eff5/D_eff7.5；H11 line5，P4否/P5是；H20 line12.5，P12满足。 |
| 同B/C，r20%、H11/P8.8 | line8.8，等值满足；r不乘C/B；后续预算改500不改原B。 |

<a id="tracking-boundary"></a>
### H观察、原责任及可靠状态边界（继承）

RUNNING下关闭任一/两个方向仍保持合格合法观察及激活/峰值推进；关闭卖出只禁新自动卖Candidate，不补错过的退出。PAUSED、全程序重启待本人恢复、原断线/实际不可信观察不推进新行情H；BT固定历史钟按原可信接续。实际合法观察与卖出发送资格分别表达，不以独立执行bid不明一概删除/冻结已证合法P/H；若P本身、实际经济或其他必要观察资格缺证，则不推进。卖出T-ACCEPT可靠占用立即冻结该份额新行情H，非等订单号；人工logicalBuy锁（含后续份额）独立冻结，两者并存，全部相关原因解除且兼容可证才继续。旧订单/真实经济/NAV的独立合法处理不停止。各冻结原因和实际H的权威数据归[原份额状态][share-state]，由 [ST-40](#st-40) 完整定义。

未可靠结束原卖单期间保原可信H及basis，不逐Fill建阶段或推进行情H；真实经济、原订单、NAV独立处理。可靠结清后按[ST-41](#st-41)：有证无实变KEEP，真实经济实变或可靠更正确切影响旧追踪、且相关责任与新basis可信时，有余TRAILING建立未激活且无H的新阶段，已证全退出END；影响/状态/责任未证RESTRICTED，保旧证据与实际限制。取消共同正仿射历史H转换，不算a/b或H_new，不从当前P、旧H、预览或停机行情播种。普通行情/BNB估值、零成交且无实变、兼容参数变化、源保存/删除、NO_CHANGE、暂停、重启、解锁不重置。兼容TRAILING改A不取消激活，F/D/r可使下一合法轮退出；原合法FIXED↔TRAILING切换依[APPLICATION](APPLICATION.md#tracking-switch)。新阶段不自动解除原锁、占用、控制或恢复，建立阶段的同一轮不激活新阶段；只由建立后合法正式观察激活。R07不恢复完整逐轮P/H。原B、真实成本、容量、买入快照、原PF-32订单保护、R05固定S/H01/H02及NAV不变。

next仅在统一正式轮原子提交后成为可信状态。当前峰值/激活及必要观察/冻结/阶段变化、被实际Candidate/原订单/未知责任依赖的旧证据须保存；普通H更新不生成永久峰值曲线，不逐轮保存完整P/H。原提交未知查原键，不能让临时next污染下一轮或生成第二个候选；具体状态推进/冻结及兼容见 [ST-40](#st-40)/[ST-41](#st-41)，完整正式轮事务见 [EVALUATION](EVALUATION.md#atomic-set)。UI仅展示实际可信H、激活、有效阈值及冻结/受限原因；未激活/未知分开，FIXED不显示虚构H，普通读不推进。

实际退出使用 [共用价格保护](#execution-protection) 的F_eff，line只决定当时收益回吐条件；不要求以line成交、不降低F、不把H当成交/收益保证。原候选失效后只由新的合法正式轮判断，已发生原单继续。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-39-T01 · V-01/10 / X-24 | A=F、F0、A/F混单位、D0、r0/100%、D/r同时传；合法百分比 | 原联合校验准确，0<F<A、D>0或0<r<1互斥；r20%一次规范化，不设额外A/F上限或默认回吐。 |
| ST-39-T02 · V-10 | A20/F5/D10（B=C），P19→20→35→25→4（各次均为合法同basis观察，前候选未T-ACCEPT）；已激活后P低于A | 19未激活无H；20激活；35峰值；25满足line25；4低于F不退出，已激活不取消。 |
| ST-39-T03 · V-10 | H35、r20%、F5；P28/28.0001/5/4.999 | line28，等值28/5满足；28.0001/4.999不满足；r非币价回撤，不乘C/B。 |
| ST-39-T04 · V-10 | B=C1000、A2%/F1%/D15、H22，P6/10/11 | A_eff20/F_eff10/D_eff15，line10，否/是/否；最低F不是1USDT，D仍USDT回吐。 |
| ST-39-T05 · V-10 / X-24 | B1000/C500、A2%/F1%/D15、H11/P4/5，H20/P12；r20%/H11/P8.8；后续B配置改500 | A_eff10/F_eff5/D_eff7.5；line5和12.5、r线8.8及边界正确；原B不变，不把H存比例。 |
| ST-39-T06 · V-10 | 真实line17.6但P17.604显示17.60，F10但P9.999显示10，必要B/C/fee/basis/原H缺证 | 实际比较均不满足相应门槛；缺证UNKNOWN/受限，保原证据、不清零/猜未激活。 |
| ST-39-T07 · V-09/10 / X-05/18 | RUN关卖或双关、合法P激活/抬H；重新开卖、暂停/断线/重启，漏轮峰值 | 合格观察仍推进但关卖无新候选；PAUSE/恢复门不推进；新合法轮可立即退出，不补漏轮或复活旧Candidate。 |
| ST-39-T08 · V-07/10 / X-04/30 | T-ACCEPT后partial、人工锁同时存在、释放其一、经济/fee修订、实际H不兼容 | 独立冻结原因、未清不推进；原事实/NAV继续；相关原责任可靠结束后，实变且新basis可信建新阶段、无实变接续、缺证受限；独立锁保留，不按比例/当前P播种H。ST-40/41保完整状态验证。 |
| ST-39-T09 · V-01/10 / X-02/30 | 兼容TRAILING改A、FIXED→TRAILING、TRAILING→FIXED；A-01无变化、旧源删除、晚到独立share | 不取消真实激活或继承他份额H；生效后新阶段、结束保历史；无变化不重置，原改绑/锁/订单边界，ST-40/41后续承接。 |
| ST-39-T10 · V-05/10 / X-03/24 | line25/F5收益条件成立，合法最低保护价/bid、收费情景缺证；原固定量价/候选到期 | 实际订单保护只用F_eff=5（同basis），不套line或A；全量精确核，缺证受限，旧原请求不改价/补挂。 |
| ST-39-T11 · V-04/19 / X-01/08 | 真实next H、关键轮/Candidate/可信进度逐写失败、ACK丢、原轮重复/迟到、GET/SSE | 同一正式事务，未知不发布/供后轮，原身份查证及防重；有Candidate轮保真实依据，普通轮不全轨迹；GET不写。 |
| ST-39-T12 · V-09/10/12/13 | 同份额合法止损优先、无关H缺证、真实P合法而独立bid受限、模拟历史参考 | 不重叠或以F限制独立止损/人工；实际观察和发送限制分开，缺必要P则不推进；三用途同算法隔离，P04不取真实门/BNB。 |

---

<a id="st-40"></a>
## ST-40 可信 H 推进、独立冻结及恢复

**advanceTracking / readTrackingBasis（Strategy内部）** — 同一实际TRAILING阶段的合法观察、必要状态及适用限制。ST-39消费本合同并返回临时next；不二次推进、不新增正式轮或单独提交。复用 [CONTROL](CONTROL.md#control-semantics)、[APPLICATION](APPLICATION.md#tracking-switch)、[原追踪][trailing]、[R03][r03] 与 [R07][r07]。逻辑入口名称为C类内部组织，不要求新公开服务/DTO权威。没有H编辑、重置、单独激活或手工补观察HTTP；状态查询复用CONTROL ST-18/19。

<a id="tracking-state"></a>
### 最小可信追踪状态

实际权威为 [strategy_share_state][share-state]，PK(scope,share_id)，symbol和Portfolio原身份严格匹配。FIXED无当前追踪阶段；TRAILING阶段的存在与是否激活分开，不由是否有H猜测。下列为原字段及必要证据的逻辑投影，不加物理表/通用状态机。

| 原字段或逻辑投影 | 内容及边界 |
| --- | --- |
| scope/symbol/shareId、bindingRevision、sellSnapshotId或fixedConfigRef | 实际份额及唯一当前卖出依据；原买入快照由原owner保持，BT使用任务固定配置。不能以logicalBuyId作为所有份额共用H键。 |
| tracking_epoch / activated | 原真实阶段身份及已证激活事实；阶段开始为未激活false、无H。缺行、损坏、旧格式不兼容或原提交未知不是未激活。FIXED不创建epoch。 |
| peak_h / peak_basis | 激活且可信时，H为USDT的原exact与适用decimal-r01投影，保适用完整经济定义及真实修订；不存百分比、币价high或发送H/H_nav。若当前不兼容，旧H只作有据历史诊断，不充当前H。 |
| peak_observation_ref / activation_basis | 实际激活及实际峰值的原正式轮身份、当时固定配置、实际观察时点/可知截止、真实价格/量价/完整经济和费用情景、阈值/版本/精度；直接保存必要实际内容或仍可靠可用引用。旧阶段峰值保原实际观察及必要旧证据，不作为新阶段峰值，不造新观察。 |
| freeze_reasons / state_reason | 独立实际冻结及其他必要观察限制，原因类型、准确原责任/影响范围、依据修订、可靠生效/解除边界或可证引用；未知原因不能以空数组清责任。主控制/恢复/方向和源质量由各原owner权威头派生，不复制第二套控制。 |
| 阶段basis及生效边界 | 即使未激活也须有证准确原阶段经济定义及实际生效边界；复用原basis载荷或原可靠关键事件引用，见ST-41；不要求专用转换字段。实际旧转换历史如确有仍保必要原事实/引用，非新业务转换要求。 |
| revision / 最近可靠观察与中断 | 同份额可信修订、必要最近实际观察身份/时点和适用中断依据，复用原状态payload或可信进度/关键事件可核引用，不强制新列或另存每轮完整P。最近观察不等于峰值观察；无法证实不可用最新轮时刻冒充。 |

复用 ST-39 TrackingInput/ProfitDecision.nextState；实际读取必须区分有证未激活、可信已激活、冻结/暂不可观察、经济不兼容/状态待核与已结束阶段。上述为正交事实与原因组合，不新增互斥状态枚举或每原因独立任务表。原必要权威事实发生时立即限制相关资格；读时派生展示不能成为第二个授权头。

实际新share的初始绑定及TRAILING首次阶段建立由[ST-13可靠初绑](APPLICATION.md#initial-share-binding)在P可靠创建之后完成，ST-40不以正式观察/缺行代替该原效果。真实初始、改绑、epoch建立/结束及曾管理边界按[ST-19管理历史证据](CONTROL.md#share-management-evidence)同S原状态/事件及实际管理头可靠保存；当前FIXED、旧epoch结束或后来阶段不清历史首建事实。未证原适用阶段basis保限制，不以虚构未激活替代；真实已完成初绑后的后继改绑/J04/H推进仍沿各原合同。

<a id="tracking-lifecycle"></a>
### 阶段建立、合法观察与推进

1. 原Portfolio可靠形成/归并实际份额时沿 [APPLICATION ST-13迟到规则](APPLICATION.md#late-fill) 及真实管理边界建立当前绑定与适用追踪阶段：原买入快照固定，原买入晚到份额初始卖出依据取原买入快照（BT固定配置）。原已建立trackingEpoch（包括未激活）或已开始卖出后来的必要到账形成独立share/basis，不继承旧H，不重复占逻辑容量/首次数。尚未建立追踪且未开始卖出的原合法归并只能由原事实owner证实；不为了复用H人工拆合份额。
2. 合法FIXED→TRAILING改绑在实际生效时建立新epoch、activated=false、无H；不得从预览P、旧FIXED利润或此前阶段观察种H。兼容TRAILING→TRAILING保阶段与真实激活，TRAILING→FIXED结束阶段并保必要历史，原独立冻结/订单责任不因模式切换消失。具体改绑资格/兼容由ST-41及APPLICATION主定义。普通源保存/删除、NO_CHANGE、暂停或重启不建立新epoch。
3. 统一正式轮固定准确EXIT(shareId)、原状态修订、合法控制/历史执行位置、当前绑定、实际完整经济basis及合法观察P。按 [CONTROL 固定计划](CONTROL.md#evaluation-plan) 与 [共用经济](#economic-basis)，LIVE仅实际正式轮可知截止内合法观察；BT固定历史钟，Shadow实际合法处理边界；不使用图表high、逐秒模拟观察、后补行情或当前墙钟推算漏轮H。
4. 在门外纯计算沿 [ST-39](#trailing-algorithm)：先核实际观察资格、状态可信性及ST-41真实适用阶段；未激活且P≥A_eff首次激活并令H=P；已激活仅在合法P>H时提高H，保实际峰值证据；P下降/等于H不降低H、不取消激活，也不以同值后到覆盖原观察证据来伪造峰值时间或精确依据。保原exact与一次适用投影、实际所需精确及观察依据；不得以显示舍入或同值后到改变实际峰值证据。然后计算回吐及退出资格，不为更新H再次执行ST-39。
5. 独立新卖单资格不齐仍按实际观察保护判断next；RUN关卖/双关时合法H照常推进，不产生新卖Candidate。若只是执行bid暂缺且原完整P/合法观察可证，不将该原因自动扩成经济不兼容；缺必要P、费用、归属、有效q或阶段依据时限制实际观察。ST-41 NEW_STAGE在本轮可靠成立时，本轮该share仅提交阶段效果，后续合法轮才观察，不使用本轮旧P/更正或预览激活。此前合法路径已可靠建立的新阶段可于下一实际合法轮观察。
6. 同一正式轮返回必要next与Decision/Candidate，统一最终锁核scope、share/绑定、原追踪状态/经济/控制/执行、真实输入/事实/影响头及原时效后同事务提交。无新Candidate但实际合法H激活/推进仍须可靠保存；原成功轮不能重复推进，未证提交不把next提供给下一轮。原全退出（准确实际无剩余且应结束追踪，非单次显示0）或原周期可靠结束封闭后不再推进；未清事实及历史责任独立处理，不能为结束追踪猜资金释放。

<a id="freeze-recovery"></a>
### 冻结、限制与恢复

| 原原因 | 真实边界及处理 |
| --- | --- |
| 原卖出T-ACCEPT占用（包含实际适用原卖出责任） | 可靠占用成立即冻结整受影响share的行情H，不等订单号或首Fill；未T-ACCEPT的Candidate本身不占量、不冻结。可能已发/原取消未知/费用经济未清均保实际责任及限制；有证原责任结束、确定不再承担相关占用且余量/经济核清后才解除对应原因。 |
| 人工logicalBuy锁 | 锁的实际生效立即限制该logicalBuy现有及后续份额的新行情H与适用新自动动作；准确原锁解除才消除此原因。锁中合格改绑不解除锁，人工操作独立按原授权、真实量及保护。 |
| 经济/历史H依据受限 | 必要数量/成本/费用/原观察或兼容缺证时保旧证据，限制依赖的观察/退出；仅补齐当前P不证明旧H可接续。若原定义实变须ST-41判断。 |
| 行情、时钟、原来源或当前观察缺证 | 本轮实际必要P不可证则不推进；有证恢复且原历史依据及经济兼容仍成立时仅从新合法观察继续。不能把所有瞬时质量失效写成永久H不兼容。历史更正确切影响另核。 |
| 主PAUSED、重启恢复门、运行终止 | 原控制权威停止新观察或结束阶段，保可信历史及原责任；REAL/Shadow普通重启逐运行本人恢复，BT按可信历史接续。短暂原未知按原排他及有界核查，不能绕本人恢复门。 |
| 方向开关、仅执行保护缺证 | 关卖不是H冻结；不因关买/双关或独立发送资格受限自动取消激活。实际共同原因影响观察时仍限制。无关份额/用途/币种不得被连带冻结。 |

原冻结原因可并存；解除其中一个不解除其他实际原因。实际事实/风险及来源限制按准确原owner的可靠生效顺序进入保护。T-ACCEPT、人工锁及事实影响先成立时，迟到计算不得越过该事实推进H/形成旧资格；正式轮先可靠成立则其原实际观察/候选保留，后续冻结禁止新的观察，原未接纳候选仍重核。不能仅等异步通知更新freeze_reasons或UI刷新才阻止；采用原共同资源全序、可信修订及可靠待交影响保护，实际owner事务参与/无空窗见 [Portfolio/DECISION-INPUT current-transaction](../portfolio/DECISION-INPUT.md#current-transaction)、[Trading/EXECUTION acceptance-transaction](../trading/EXECUTION.md#acceptance-transaction)、[02-SYSTEM coordination](../../02-SYSTEM.md#coordination)。Strategy保自身必要状态及冻结依据，但Portfolio/Trading不反向依赖Strategy私表，不在多个模块复制占用/人工锁的第二权威。

卖单未结期间实际partial、费用及经济更正沿原身份可靠处理，H保持原冻结basis，不逐Fill建阶段或跟行情更新。实际可靠结束后，已证全退出结束旧阶段；真实余量依ST-41判断KEEP/NEW_STAGE/RESTRICTED，缺证不得用终态/查无或显示0提前解除。若人工锁仍在，不能因卖单结束或阶段效果而推进新行情；合法阶段效果不授予自动运行/发送许可。暂停/恢复及实际改绑不代替原真实责任核清。冻结期间NAV、真实经济及独立事实继续；R05独立止损在自身合法范围核原触发/接管，不借接管推进H。

<a id="tracking-commit"></a>
### 持久化、原事务与留存

复用 [DATABASE事务][transactions]、[SYSTEM全序][coordination]、[CONTROL原轮封闭](CONTROL.md#round-closure)、[APPLICATION事务](APPLICATION.md#application-transaction)。实际权威变更与其原必要证据可靠一致；普通轮的H状态、实际关键行为、Candidate、可信进度同原轮原子提交，应用的必要H变化与原绑定/回执同原应用事务。真实冻结/解除的原责任事实按所属原事务可靠发布，相关Strategy状态变更按实际合法路径及当前性复核；S07/P03/P04明确真实锁语句/回执/时序，不能把先行内存状态当可靠结果。不存在另起H事务抢先提交后再补正式轮或每次tick写H。

| 保留对象 | 规则 |
| --- | --- |
| 当前可信激活/H及最近必要观察 | 可靠保存真实值、实际激活/峰值/兼容及中断证据；不要求保每个普通P。当前可信H引用的实际内容不能随临时Market缓存淘汰而丢失。 |
| 关键行为与原候选 | 复用strategy_key_event、strategy_key_round及原Candidate/订单引用；保实际激活、必要冻结/解除/真实阶段变化、重要受限及其证据。实际产生任一Candidate的整轮保全实际判断及实际依据；原候选未成单也保必要关键轮。 |
| 普通H提高/重复受限 | 只可靠更新必要当前状态/可信进度；按原S08打印可临时显示，不为每峰值、每重复UNKNOWN、每未变状态存永久事件或全轨迹。 |
| 旧证据释放 | 旧峰值/普通观察仅当不再被当前可信解释、实际交易/经济更正/未决原恢复责任依赖时可舍弃。R07/J04不要求全历史或历史转换证明；更正可能触及已删记录仍须判断实际影响，不能凭查无证明无影响。 |

原写提交未知，保原轮/原操作/原事实及实际受限范围；依[共同未知][recovery]同排他等待旧事务、重新READ COMMITTED核原子集合及必要防迟到证据；未证不发布或用新键重复推进，不以最新H或最大轮号证明全部原轮成功。UI复用 [ST-19](CONTROL.md#share-state-view)：实际可信激活/H、适用basis、冻结/限制及最近可靠观察；历史诊断值明确非当前可信、FIXED不造H/epoch，显示/GET/SSE业务写0。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-40-T01 · V-01/10 / X-02/30 | 合法新TRAILING、未激活epoch、原买晚到、已追踪或已开始卖出的原share、错scope | 原阶段/归并依实际owner规则，独立新份额无旧H；不跨份额/用途复用，不重计容量/首次成交。 |
| ST-40-T02 · V-10 | 合法P达到A、提高/相等/降低、投影并列但exact有别、缺原可信状态 | 按ST-39只合法激活/提高，真实峰值/原激活保留；同值不伪造时间/证明，缺证不猜未激活或清H。 |
| ST-40-T03 · V-09/10 / X-05/18 | RUN关买/关卖/双关、独立bid不可用、必要P缺证、同份额合法止损优先 | 合法H继续且关卖无新卖；必要观察缺证不推进；独立执行限制不一概冻结H；止损不借冻结H推进或重叠卖出。 |
| ST-40-T04 · V-09/10/15 | PAUSED、断线、漏轮高点、全程序重启及逐运行恢复；BT可信历史钟 | 保原可信状态；不补中间峰值/触发，恢复后仅新合法轮可提高或立即满足退出；BT不跳点、不套墙钟。 |
| ST-40-T05 · V-05/07/10 / X-03/04 | Candidate未接纳、卖T-ACCEPT先于/晚于正式轮提交、Claim/H/订单状态未知 | 未接纳不冻结；原占用成立即冻结整份；实际先后、原候选及责任保持，旧计算不越事实/控制代次。 |
| ST-40-T06 · V-07/10 / X-04/30 | 卖占用与人工锁并存、后续份额、只解除一个、锁中合法改绑 | 分别保真实原因；剩余原因存在不得新行情推进；锁中改绑不解除锁，不影响无关份额。 |
| ST-40-T07 · V-07/10 / X-04 | 未结卖单多次partial/fee修订、末次取消待核、已证终结/无余量或余量待核 | 经济/NAV/原单独立；不逐Fill建阶段、不据终态/查无提前解除；实际全退出结束，余量先按ST-41核；实际实变且可靠结清建未激活无H阶段，无实变接续，未知受限，独立冻结不清。 |
| ST-40-T08 · V-04/05/19 / X-01/03/08 | 普通轮新H、关键轮及原进度逐写故障、ACK丢、重复同原键、暂停/改绑后迟到 | 原子全有或全无；未知保原身份、实际限制、新RC及封迟到；不提前发布/重做，不造独立H提交。 |
| ST-40-T09 · V-10/19 / X-08/22 | 普通峰值/重复UNKNOWN、Candidate过期或未成单、旧证据仍有引用、缓存淘汰 | 普通无永久全轨迹；当前/激活及必要旧依据保持，有Candidate轮完整留存；有证无依赖才释放。 |
| ST-40-T10 · V-02/10/20 / X-24/26 | 历史行情/费更正可能影响已删普通观察、仅普通BNB市价变化、合法价格恢复 | 不凭删记录断无影响；按实际定义/影响限制或ST-41核；同可信basis普通观察不重置；已证实变及新basis/闭包可信才新阶段，影响不明保限制。 |
| ST-40-T11 · V-15/18/19 | 新旧阶段、真实历史H不兼容、FIXED、错symbol/旧周期、多窗GET/SSE与打印 | 只读真实状态和原因，未知不填0/false，历史不冒当前；展示不重算、恢复或授交易许可，写0。 |

---

<a id="st-41"></a>
## ST-41 真实经济变化与追踪阶段处理（J04 A-01方案B）

**prepareTrackingTransition / checkTrackingBasis（Strategy内部）** — 复用原合法正式轮、应用或状态恢复路径，原内部命名可有证等价简化。不新增HTTP、公开方法、状态表、重置按钮或独立任务。继承[原TRAILING][trailing]、[Portfolio/DECISION-INPUT tracking-evidence](../portfolio/DECISION-INPUT.md#tracking-evidence)、[Portfolio/DECISION-INPUT pf-37](../portfolio/DECISION-INPUT.md#pf-37)、[R07][r07]、[R09][r09]及[APPLICATION改绑](APPLICATION.md#tracking-switch)。

Human已确认J04 A-01方案B：保持日常合法激活/峰值/回吐/冻结/恢复及兼容参数切换。仅真实经济basis实变或可靠更正确切影响旧追踪且相关原责任核清、新basis可信时结束原阶段，有余TRAILING从未激活、无H新阶段继续；已证全退出END。无实变KEEP，实际影响/身份/状态/责任或新basis未证RESTRICTED。取消共同正仿射历史转换、a/b及H_new，不从当前P/预览/旧高点播种。Human接受可能错过旧H对应退出机会的产品代价。J03-5 A-01 PF-32方案A独立保持，不新增R11。

<a id="compatibility-input"></a>

### 输入、输出与真实经济变化判定

**prepareTrackingTransition / checkTrackingBasis（Strategy内部，复用ST-41原路径）**：通过既有readRoundBasis/readApplicationBasis、原经济/订单/价格及控制依据准备。不读其他owner私表，不在短门联网；实际公开输入由[PF-33～37](../portfolio/DECISION-INPUT.md#functions)定版。

| 逻辑输入（非新增公开DTO） | 实际必要语义 |
| --- | --- |
| 原身份与前态 | scope、symbol、shareId、logicalBuyId、当前卖出固定依据/绑定修订、oldEpoch、原状态修订/可信性、旧阶段basis及必要H/激活/观察/冻结证据或明确缺失；BT用固定配置 |
| 新经济依据 | 原冻结B、真实C/Q/q、费用/量价/尾量/适用完整P定义、真实变更根/修订、实际前序和可靠已应用经济/影响头；必要Market历史更正及影响、计算/精度版本 |
| 原责任与控制 | 相关请求/订单/取消/占用、已证未交接封闭、Fill/fee/分配/经济闭包、控制/执行/恢复代次、独立人工锁及真实缺证范围 |
| 逻辑结果 | KEEP / NEW_STAGE / END / RESTRICTED；原前态、新basis、实际原因及原责任证据、限制范围、所属事务与必要回执。不新增持久枚举，预览不分配实际epoch。 |

先核准确身份、原状态及真实依赖。判断阶段经济定义及实际影响，而非每轮观察价格/估值修订；不比较单个hash、revision、C、P或峰值就下结论。

| 情形 | 必须处理 |
| --- | --- |
| 有证无实质变化、原阶段适用 | KEEP，同epoch及真实激活/H、原峰值/激活证据保持；只更新实际必要依赖/修订。不为等价补证、普通行情/当前BNB、零成交且basis未变、源改名/NO_CHANGE、兼容A/F/D/r变化建阶段。 |
| 确证经济basis实变或可靠更正确切影响原追踪 | 实际数量、相关成本/归属、可退出范围/尾量、适用完整P定义或收费规则等发生真实实质变化，或可靠历史更正已证影响原激活/峰值/追踪依据；核准确受影响share、原阶段、相关原责任。已结清且新basis可信、当前TRAILING有实际余量则NEW_STAGE；已证全退出END。无须证明全部旧P如何换算。 |
| 影响、身份、状态、责任或新basis UNKNOWN | RESTRICTED，保旧状态/证据及实际限制，禁止依赖旧依据的新H观察/自动止盈；不以缺行、损坏、仅当前P可信、查无原记录推断新阶段。独立可信FIXED/人工/R05及真实经济按原保护。 |

收费变化区分PF-27定义/覆盖/真实历史费修订与正常可信观察输入；正常BNB估值、价格引起的预计费用变化、原定义内情景的正常变化不自动重建H。可靠更正确证影响原追踪且新basis/责任可靠时，无须重建旧历史峰值序列；影响不明仍保限制。即使存在实变，也不能借新阶段丢失未清提交、原身份或必要证据；不得从状态损坏本身推定变化成立。

<a id="compatibility-algorithm"></a>

### 原阶段与独立冻结

| 实际事件 | 必须结果 |
| --- | --- |
| 原TRAILING份额有证初建 | 原ST-40真实管理边界建立未激活阶段、无H；FIXED无当前阶段；原买依据固定 |
| 卖出T-ACCEPT | 占用成立即冻结整受影响share；Candidate未接纳不冻结。partial、撤中Fill、费用更正沿PF-03/20～25实际应用，不逐Fill换epoch |
| 原卖单终态但成交/费用/经济/占用或未知责任未清 | 保原责任及限制；终态字符串、404或取消ACK不等于可靠结清 |
| 原相关责任可靠结束且新basis可信 | 全退出结束旧阶段；余仓真实实变新阶段；零成交且无实变保同阶段；不确定受限。真实尾量和成本仍归原share，显示0不是全退出 |
| 可靠经济/历史更正 | 原影响、新basis与相关责任可信才按第1节处理；原卖单未清继续冻结，最终结清后按真实最终basis；不因无关旧订单全局阻断 |
| 人工锁、主暂停、恢复门等仍在 | 适用合法状态更新路径可记录有证阶段效果，但不产生新行情观察/激活或自动发送许可；若无合法更新路径保限制至原路径可处理。不自动恢复或增任务 |
| 原周期可靠结束 | 封闭旧阶段，不因迟到更正重开旧周期或重算冻结成绩；E05独立 |

原freeze_reasons和各owner权威事实正交；可靠占用解除仅消除该原因，其他人工锁、控制/恢复、源、经济及客观保护不变。RUN关卖/双关不是H冻结，合格观察仍推进但关闭方向不产生新自动Candidate；仅执行bid缺证且完整合法P可证不自动冻结H。PAUSED/恢复门关闭不补轮、不补峰值、不复活旧失效触发。新阶段不得把建立阶段的同一轮旧观察、更正值或预览利润作为激活依据；若阶段在合法正式轮中建立，本轮该share仅提交阶段效果，后续合法轮才观察；若阶段在此前合法路径已可靠建立，下一实际合法正式轮即可观察。独立可信业务按原顺序继续，无第二正式轮。

新epoch不改原share/logicalBuy、原B、买入快照、实际成本或容量。曾建立过epoch（含未激活、后来结束）或曾开始卖出的管理边界仍有效；后续原买晚到按[PF-14](../portfolio/POSITION.md#pf-14)及[ST-13](APPLICATION.md#st-13)准确独立到账，不因当前epoch空值或新epoch恢复归并。

<a id="transition-boundaries"></a>

### 改绑影响及合法参数切换

沿ST-12/13原完整选中集合、实际PAUSED/原轮封闭、真实源/绑定修订、原操作确认及订单保护。预览只读显示KEEP/NEW_STAGE/END/RESTRICTED、原因、旧H诊断及新阶段未激活，不预测转换值、不分配epoch。实际必要影响变化重预览，确认全有全无。

| 原合格切换 | 阶段效果 |
| --- | --- |
| FIXED→FIXED | 无H/epoch，仅实际绑定变化 |
| FIXED→TRAILING | 原合法新阶段未激活、无H；生效后合法观察 |
| TRAILING→兼容TRAILING | 无实质经济变化且状态可信时保原epoch/激活/H；改A不取消激活，F/D/r可使下一合法轮立即退出 |
| TRAILING→TRAILING确证经济实变 | 仅满足原改绑准入、新basis可信且相关责任核清才建新阶段；不是普通参数改动的重置许可 |
| TRAILING→TRAILING原影响/状态/合法性未证 | 整体拒绝或重预览，不半切、不暗剔除、不借缺证重置 |
| TRAILING→FIXED | 合格受控结束阶段、保必要旧证据；旧H不可恢复但独立数量/成本/订单等必要依据可信时保原合法路径 |

S02 A-01 NO_CHANGE、未选份额、源保存/删除不推进阶段；锁中合格改绑不解除锁。真实sellSnapshotId变化仍按R05 H02原失效规则，计划适用性、后续合法计划建立和原单固定S不变。预览/确认不发单，不覆盖原买入、原订单或授权。


<a id="conversion-receipt"></a>

### 阶段原回执、跨owner事务及恰好一次

| Owner | 唯一实际职责 |
| --- | --- |
| Account / Trading | AC-01 T-PAGE、TR-03 T-MERGE、TR-04可靠交接、原根/修订/准确影响；Trading核原请求、订单、撤中成交/未知及实际责任闭包、原保护 |
| Portfolio | PF-02同事务可靠影响、PF-03 T-ECON真实差额/回执与PF-25完整后继闭包；提供真实旧新经济/实际范围，保资金、容量和人工锁权威，不写Strategy私表/反向依赖Strategy |
| Market | MK-21/22原价格/质量、可靠更正及实际影响、自然到期；不决定H阶段、不扫描下游历史或补旧观察 |
| Strategy | 唯一share追踪状态及阶段效果；原合法轮/应用/状态恢复路径消费原公开证据、复核当前性并可靠提交，不复制经济、订单或锁权威 |

实际事实/限制先可靠成立即限制依赖旧basis的H观察、旧Candidate及新执行资格；真实经济不能因阶段未处理而不应用。沿原待交、影响头、Market依赖及共同短门无空窗；不能等SSE通知或Strategy状态写入才阻旧资格。经济与Strategy阶段效果可分属原事务，但旧资格失效和未清影响可靠衔接。不增消息平台、独立事务或反向依赖。实际公开证据、当前性及短门沿PF-33～38、TR-03～12及AC-01/03/05～07，真实留存、结束及查询沿PF-42～51/TR-22～37；P04核各模拟时序。

### 原路径处理步骤

1. 门外固定实际scope/share/oldEpoch、原状态/绑定/控制修订、真实变更身份（原经济根/可靠修订或完整闭包，原操作/轮）、旧新basis、实际影响与相关原责任闭包。非任意调用者指定新H/epoch；缺原身份、影响或必要证据按实际范围受限。
2. 同一未清卖出期间多次真实变化，以原责任可靠结清时实际最终余basis决定一次必要效果；两次各自已核清的独立后继实变分别核前态，不以较大revision吞并不同事实。复用原轮/应用operation或真实变更与原状态逻辑身份（scope/share/oldEpoch、实际变更/闭包、目标basis/修订）及原回执/关键事件，普通C类组织，不另设全局transitionId。
3. 依[SYSTEM资源全序](../../02-SYSTEM.md#coordination)、[DATABASE事务](../../03-DATABASE.md#transactions)及ST-49，在实际锁序下最终核前态、原依赖/影响/闭包、控制、实际必要来源。变化退出重取；旧修订/已消费变化不得再建epoch。真实同原内容可靠回执优先，异内容冲突不覆盖，迟到旧事件不得作用于新epoch。门内仅核准备好的证据，不联网/扫描历史。
4. 在所属原合法事务一次记录阶段效果、新state revision、真实新basis及必要旧新阶段事件/回执；原轮路径与必要状态/Candidate/可信进度同提交，应用路径与原绑定/operation同提交；同一行H/计划/trigger真实变化合并，避免旧整行覆盖。旧H/激活仅为必要历史，不继承给新阶段。阶段建立不自动授予观察/交易许可或改变冻结权威。
5. COMMIT/ACK未知沿所属原键/排他核查，旧事务结束后新READ COMMITTED核完整原效果、回执/可信进度及防迟到。可靠已建恰一次返回原结果，即使后来epoch已激活或再次合法变化；不能从当前H为空/epoch较新/查无记录推断已建或未建。确证未生效且迟到封闭才沿原键续，未知不换键、不发布未证next、不清保护。原真实经济/订单继续。
6. 后续新合法观察复核真实P、有效A/F/D/r、阶段、独立冻结/控制/恢复及当前性；未激活合法P≥A_eff才激活H=P，已激活仅合法P>H提高H；保原exact及适用投影、最低F/回吐线、止损优先和执行保护。GET/SSE、打印或恢复查询不得推进H。

### 最小状态与证据

仍以[原strategy_share_state](../../03-DATABASE.md#table-strategy-share-state)为权威，PK(scope,share_id)。复用tracking_epoch、activated、peak_h、peak_basis、peak_observation_ref、activation_basis、freeze_reasons、revision、state_reason及原绑定/止损字段；FIXED无当前epoch，未激活无峰值。新未激活epoch也须可证定位实际阶段经济basis及生效边界（候选复用原basis载荷或原关键事件可靠引用，stage_basis字段或有证等价原载荷，见DATABASE；不增表/第二basis权威）。原关键事件/原轮进度/应用回执保存实际旧新epoch/basis、生效边界、原变化/闭包、前态修订、必要旧激活/H证据及原可靠结果；无实变不造阶段事件。

正式候选字段不再要求专用conversion_basis、a/b及转换约束，实际历史/兼容仍依赖的原证据须保必要实际值或可靠引用；不授权实际数据库删字段或数据。真实历史旧转换若存在按其原事实保留，不伪造新阶段，不为尚未开发的旧设计预造兼容平台。保当前激活/峰值/原精度、关键事件、任何Candidate轮完整依据、原请求/订单/未知/更正依赖；仅实际不再依赖且防重、恢复、安全清理条件成立才释放。旧H标历史诊断；新未激活与UNKNOWN明确区分，缺证不填0/false。普通GET/SSE、历史及打印业务写0。不恢复完整P/H轨迹或通用证明平台。

<a id="independent-protection"></a>

### 独立保护及轻量化边界

- PF-32 J03-5 A-01方案A完整保持：原M0/固定量价、同一原单实际完整收益加准确未成交预计贡献、独立数量、可比可靠更正、UNKNOWN及H01；新epoch不改原保护、不授新撤单资格。独立安全撤核、R05接管、本人单撤及E05各自独立；未清不释放。
- R05固定S及有效触发按真实basis、计划、控制、H01/H02各自核；H阶段变化本身不重算S、不失效或复活触发、不重发。无关H缺证不阻独立可信止损，共同经济/执行缺证仍保护。
- PF-17～19 NAV/H_nav/DD、实际资金、真实现金及完整经济不因H停止或重算；原B、成本、订单、容量不改，J09 A-01已确认合法新targetCapacity为正整数最小1，实际表示/历史兼容及原真实容量责任保持。
- REAL/Shadow/Backtest共用业务语义，保持准确scope、symbol、固定计划、合法可知截止及独立恢复；模拟不调用REAL私有账户、公共BNB或真实门。原全成/零成模型、固定数据集、检查点、Shadow栅栏及历史删除规则不变。
- 删除历史H数学转换证明，不删完整P/费用/精确保护及原责任核查；不增独立表、线程、队列、重置按钮、公开接口、全历史扫描或恢复平台。普通类/纯函数和原事务复用，性能收益待实测。


### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-41-T01 · V-07/10 / X-04/30 | 真实零成交卖单可靠结束、原basis未变；仅普通新行情/BNB估值及兼容TRAILING参数变化 | 同epoch及原真实激活/H保持；不因普通revision重置，不清其他冻结；改A不取消激活。 |
| ST-41-T02 · V-07/10 / X-04/30 | C400/H16卖半、真实余C200；数量/step尾量/费量化/混合情景及真实闭包已证与缺证对照 | 真实实变、余量/新basis与相关责任可靠时新epoch未激活无H，不算H8，原B及真实成本归属不改；实变/余量/闭包缺证保旧证据及限制。 |
| ST-41-T03 · V-07/10 / X-04/30 | 真实成本1003→1005、旧H20；原收入和预计费变化与普通估值对照；实际partial后费用差额 | 可靠成本更正确切影响原追踪、新basis及责任可信时新阶段未激活无H而非H18；partial后只按余量真实成本差额，已实现更正按真实闭包，不虚改历史；普通估值不重置。 |
| ST-41-T04 · V-10 / X-24/30 | 原P16/15、新P8/9（原非保序反例）；各原观察实际费用/估值/数量影响；仅峰值/当前P证据 | 确证经济实变或可靠更正确切影响且新basis/相关责任可靠才新阶段；不需映射、不取当前9播种；仅峰值/当前P或影响不明保旧证据及限制。 |
| ST-41-T05 · V-10 / X-24/30 | 原投影并列峰值、二次舍入与一次投影不同、exact或旧普通观察已删且影响不明 | 缺证不猜exact/不补历史峰值、不凭查无证明实变或无影响；独立证实真实变化、新basis和相关责任才新阶段，无需历史转换证明；日常原精度/一次适用投影不减。 |
| ST-41-T06 · V-07/10 / X-04 | 卖单未结多partial/fee更正、撤中成交/未知，随后可靠结束、余量核清或完全退出；人工锁仍在 | 未结冻结原H，经济照实；可靠结清且真实余量实变恰一次新阶段，全退出END，零成交无实变KEEP；原锁保留，不以显示0/终态提前释放。 |
| ST-41-T07 · V-01/10 / X-02/30 | FIXED→FIXED、FIXED→TRAILING、兼容TRAILING→TRAILING、TRAILING→FIXED、再次合法进入TRAILING | FIXED无H；实际新阶段未激活无H、只生效后观察；兼容保阶段/激活，结束保历史，不复用旧阶段H；非自动重置入口。 |
| ST-41-T08 · V-01/10 / X-02/30 | 目标不合法或影响/旧状态未证；混选合格与不合格share；原订单/预览变化；合法FIXED或人工 | 原完整选择整体拒绝或重预览，不半切、不暗剔除；实际实变且原准入及新basis/闭包齐才新阶段。独立合法固定/人工/R05保持，原责任不消除。 |
| ST-41-T09 · V-01/04/10 / X-02/30 | S02 A-01 NO_CHANGE、源改名/删除、未选份额、晚到独立share、锁中合格改绑 | 不无故重置，不从源revision推断实变；准确绑定及原阶段，锁、原买快照及旧订单不变；曾有epoch不能重新归并。 |
| ST-41-T10 · V-04/05/19 / X-01/02/03 | 阶段状态/事件/应用回执或轮进度逐写失败、ACK丢、同原变化重放/异内容、迟到旧basis | 原事务全有全无、恰一次；原键排他及新RC核实际结果/封迟到，未知不供后轮，不换键；后来epoch已激活或再次变更也不重复建。 |
| ST-41-T11 · V-07/10/20 / X-04/24/30 | 已发布真实费用/行情更正但影响未知、准备后再次更正 | 待交影响无旧资格放行空窗，锁核真实最新闭包及前态，未知不建阶段/不清保护；真实原事实不丢，无关可信路径继续。 |
| ST-41-T12 · V-10/19 / X-08/22/30 | 旧峰值、普通历史缺失、实际旧转换证据或原单仍依赖、GET/SSE | 保真实原观察时点、阶段事件/可靠原回执及必要原引用；旧历史与当前资格独立，不造新峰值/全历史，GET写0。 |

<a id="j04-verification"></a>

### 代表性场景补强（纳入原ID，不重复计数）

| 场景 / 映射 | 预期 |
| --- | --- |
| ST-41-T02/T06 + ST-39-T02：B400/C400、A金额16/F金额4/D金额10，旧H16；可靠卖半后C200 | 新阶段A_eff8/F_eff2/D_eff5，无H。后续合法P7.99不激活，P8激活，P14提高，P9满足line9（其他条件仍核）。不算旧H8、不从终结或预览利润播种；即便可能错过原退出机会亦按已确认取舍。 |
| ST-41-T01/T03/T05/T11：相同C、普通revision变化、历史记录丢失，对照真实费/成本实变与UNKNOWN | 无实变KEEP、确证实变且原责任和新basis可靠NEW_STAGE、影响不明RESTRICTED；正常BNB变化不重置，不能由相同C断言无影响。 |
| ST-41-T06/T10/T11 + ST-48-T10/ST-49-T06/T10：T-ECON先提交、ACK延迟、同原事件重送/旧epoch迟到、新变化竞争 | 旧资格立即受限，真实事实不丢；原阶段与实际事件/回执同事务，旧事件不重复建；新未清变化不放行，未知不解锁/换键。 |
| ST-41-T06/T07/T08、ST-45-T13、PF-16-T03/T04：卖单结清仍锁、PAUSED/恢复门，之后仅解除一个 | 有证新阶段可在原合法路径建立但仍未激活；独立冻结保持，无关可信R05继续核原条件；PF-32原授权不重定价、不新增取消。 |
| ST-41-T09、ST-13-T04、PF-14-T04：旧阶段结束/新阶段后原买迟到 | 原share/logicalBuy/B/买入依据/真实成本和容量不变，曾追踪或已卖后到账独立share，不重复计首次数/容量。 |
| ST-41-T07/T10/T12、ST-40-T04/T11：REAL/Shadow重启、BT可信历史钟、旧普通历史被舍弃 | 各自合法时钟/栅栏/恢复门保持；未证旧阶段不是初始状态，新阶段生效后合法观察才激活，不补停机峰值/模拟成交；GET/SSE写0。 |

---

<a id="verification"></a>
## S05 整体编制收口、自检及待验

原S05四功能45验收、0HTTP及原日常经济/算法/精度/独立冻结/原保护保持。J04 A-01方案B定向替换ST-41历史转换及相应旧验收预期；保原ID/V/X及真实必要证据。原阶段效果复用strategy_share_state、strategy_key_event、strategy_key_round、原轮/应用回执及既有经济接口，无第二权威；不增加H状态表、完整P/H轨迹、证明平台或重置入口。原S05历史验收及确认见固定P02基线，J04当前合同取代的算法不再实施；全部工程NOT_EXECUTED。

<a id="coverage-map"></a>
### 原详细验收映射

| 原 RW01 verify-strategy-profit 8条详细场景 | 本稿覆盖及后续责任 |
| --- | --- |
| 第1项 V-10：FIXED有效T、等值与精度 | ST-38-T01/T05/T06；R09 NOTE-01实际精度/反算一致性P03。 |
| 第2项 V-10：两模式参数合法及规范化 | ST-38-T02、ST-39-T01、原CONFIG，旧固定版本保护。 |
| 第3项 V-10 / X-24：完整P、费用及尾量 | 共用经济及ST-38-T03/T04/T06；P03/P04真实经济、收费情景/量化/来源。 |
| 第4项 V-10：激活/回吐及最低F | ST-39-T02～04、ST-40-T02；实际合法推进/完整提交S07。 |
| 第5项 V-10：C/B部分成本及比例r | ST-39-T05、ST-41-T02/T03/T06；真实partial与原B/真实余量及阶段依据一致性。 |
| 第6项 V-10：必要依据、非法及显示舍入 | ST-38-T05、ST-39-T06、ST-40-T02/T10/T11、ST-41-T05/T11；保原exact/适用投影及真实缺证。 |
| 第7项 V-07/10 / X-04/30：冻结/partial/费用及实际阶段 | ST-38-T09、ST-39-T08/T09、ST-40-T05～08/T10、ST-41-T01～06/T10/T11；保原真实算例、精度及原单保护，可靠实变/闭包新阶段未激活无H、无实变接续、缺证受限，不计算H8/H18。 |
| 第8项 V-10 / X-24/30：固定精简、浮动互斥/关卖及兼容缺证 | ST-38-T02/T07、ST-39-T01/T07～09/T11、ST-40-T03/T06/T09、ST-41-T04/T05/T07～12；原配置/冻结/阶段效果及留存保持。 |

| 其他原详细验收分组（不替代原完整验收） | S05适用覆盖及原后续owner |
| --- | --- |
| [应用、份额改绑][verify-application] 6条 | 原份额/原买快照/晚到及选中全有全无、真实兼容/预览、锁中改绑、原操作/未知：ST-40-T01、ST-41-T07～10；S02已定义原应用/快照读取、确认事务/历史及删除，不改。 |
| [运行、暂停及独立恢复][verify-control] 3条 | 合法观察与方向许可、旧控制/候选时效、重启及GET：ST-38-T07/T08、ST-39-T07/T11、ST-40-T03～06/T08/T11；原S03控制事务及恢复门保持。 |
| [固定止损、触发及接管][verify-stop] 5条 | ST-38-T10、ST-39-T12、ST-40-T03/T06/T07、ST-41-T08/T09/T11；固定S/独立触发/接管由S06主定义，不把止盈F/T、H冻结或安全撤核套到止损。 |
| [正式轮、Candidate及防重][verify-round] 5条 | ST-39-T11、ST-40-T05/T08/T09/T11、ST-41-T10～12、共用[正式事务](#profit-decision)；先旧后新、完整对象/真实依据及同提交、旧责任留存、独立卖出及原轮未知；S07保完整联合验收、S08只读历史、P03/P04实际执行。 |

原[止盈验收][verify-profit]8条已完整映射，其他分组仅S05实际适用部分，不宣称各模块工程验收完成；原69详细场景、52原编号NOTE、V/X、B/N均不删减。

<a id="s05-closure"></a>
### 交叉收口与保留责任

| 已完成设计及合同 | 实际收口 |
| --- | --- |
| CONFIG / R09 | FIXED只T、TRAILING A/F/D或r与单位互斥/正数合法性保持，不增加配置或自动重置。 |
| APPLICATION / R08 / S02 A-01 | 准确旧绑定、原买入快照、合法选中改绑及实际兼容，源保存/删源/NO_CHANGE不改阶段，晚到独立份额不继承H。 |
| CONTROL / R03 / S03 A-01 | 实际固定评估计划、RUN合法观察与方向开关、暂停/恢复/原订单及冻结分开；无第二高频H线程、旧资格不复活。 |
| BUY / S07 / R07 | 每旧share一EXIT、先旧后新、独立无关输入，原轮必要H/进度/关键依据同提交；普通历史精简、任何Candidate轮完整证据，原不确定事务保留。 |
| Market / R06 / R10 | 实际成交观察/执行bid/BNB当前与历史价格用途、有效性及更正分离，H兼容按真实定义/依赖；模拟独立固定历史/合法可知证据。 |
| R05 / P03/P04 | 同份额止损优先/原接管独立，实际数量/双成本/收费/价格最小性、实际阶段变化及原单保护、原订单/模拟建单与恢复责任不提前关闭。 |

三项已接受非阻断编制注意事项继续开放：①完整经济、预计P与实际盈利严格分离、共用求解；②H合法观察/卖出资格/独立冻结/兼容分别表达；③不恢复全历史或复杂证明平台，J04取消历史转换已确认，实际阶段/原保护对应及工程待验继续开放。R07 NOTE-01～04、R09 NOTE-01～04、R08 NOTE-01～04、R03/R05/R06/R10及全部原R01～R10适用技术待验、S02/S03 A-01、S03及S04原三项注意事项、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及 [原工程待验][notes] 完整保留。重点是实际完整经济/收费情景、历史及当前价格/独立盘口时效、ExactRatio/decimal-r01适用精度、保护价最小性/filters，真实部分成交及原保护对应、真实阶段依据、原激活/投影及缺证保护、待交影响无空窗、并发/未知提交/恢复、资源及模拟/真实隔离。J04已确认取舍不再待选，也不因算例结果宣称实际阶段工程通过；全部功能验收 NOT_EXECUTED，未测试实际Java、PG、真实行情、账户、订单、费用或并发恢复。

原批次已收口并迁入正式目录；相关后续功能已完成，见 [STOP-LOSS](STOP-LOSS.md)、[EVALUATION](EVALUATION.md)、[HISTORY](HISTORY.md) 与 [Strategy README](README.md)。P03/P04、独立审核及Human验收另获授权，原工程待验保持。

[返回功能目录](#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[economics]: TAKE-PROFIT.md#economic-basis
[economic-input]: TAKE-PROFIT.md#economic-api
[data]: ../../03-DATABASE.md#data-semantics
[share-state]: ../../03-DATABASE.md#table-strategy-share-state
[coordination]: ../../02-SYSTEM.md#coordination
[recovery]: ../../02-SYSTEM.md#operation-recovery
[r03]: ../../01-INDEX.md#joint-control
[r05]: ../../01-INDEX.md#joint-stop-loss
[r07]: ../../01-INDEX.md#joint-history
[r08]: ../../01-INDEX.md#joint-source-config
[r09]: ../../01-INDEX.md#joint-profit
[r10]: ../../01-INDEX.md#joint-contract-navigation
[r10-bnb]: ../../01-INDEX.md#joint-fees
[notes]: ../../04-DEVELOPMENT.md#open-items
<!-- 原引用 [v3-economics] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/ORDER-ECONOMICS.md#profit-basis（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-trading] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-safety-cancel] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/modules/TRADING.md#L52（仅追溯，非现行执行依赖） -->
<!-- 原引用 [v3-simulation] 历史出处：ddqqbb/qsp@d6932fe28e0678db858b5ad14aea20b545ca5d7e:docs/V3.0/contracts/SIMULATION.md（仅追溯，非现行执行依赖） -->
[trailing]: TAKE-PROFIT.md#st-39
[transactions]: ../../03-DATABASE.md#transactions
[verify-profit]: ../../04-DEVELOPMENT.md#verify-strategy-profit
[verify-application]: ../../04-DEVELOPMENT.md#verify-strategy-application
[verify-control]: ../../04-DEVELOPMENT.md#verify-strategy-control
[verify-stop]: ../../04-DEVELOPMENT.md#verify-strategy-stop
[verify-round]: ../../04-DEVELOPMENT.md#verify-strategy-round
