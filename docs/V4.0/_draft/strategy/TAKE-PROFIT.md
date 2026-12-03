# Strategy / TAKE-PROFIT — 完整经济止盈

> S05-1 部分临时编制稿 · ST-38～39 完成，ST-40～41 尚未编制；S05 未整体收口。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；本批父基线 ca1d46c48ca9751bb870f847b905325aa22fc719；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按 [WORKFLOW](../../06-WORKFLOW.md#checkpoint) 及精简CHART标准，继承 [CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)。Human 已认可S04收口、自检及远端同步，并认可S05前置核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组编制安排。本批无新增A/B决议；未开发、未独立审核或Human整体验收。

<a id="functions"></a>
## 功能目录

| 功能 | 调用入口 |
| --- | --- |
| [ST-38 FIXED 固定止盈](#st-38) | evaluateFixed（Strategy内部） |
| [ST-39 TRAILING 浮动止盈](#st-39) | evaluateTrailing（Strategy内部） |

两项共用 [完整经济输入](#economic-basis)、[有效金额换算](#thresholds)、[原经济公开接口](#economic-api)、[止盈价格保护及接纳边界](#execution-protection)。不新增HTTP、独立手工触发/提前挂单接口或计算服务。ST-40 H推进/冻结的完整状态合同、ST-41 兼容转换及S05整体收口另获授权；此处仅继承必需既有约束，不预建空章节、不提前规定P03实际转换算法。

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 身份与固定配置 | 准确scope={purpose,businessRunId}、symbol、logicalBuyId、shareId、原buySnapshotId（适用）、唯一当前sellSnapshotId或BT固定配置；核实际归属/绑定修订及版本。每个EXIT(shareId)用自身卖出依据，不能用运行现行买入配置或同logicalBuy其他份额覆盖。 |
| 运行条件 | 原 [CONTROL](CONTROL.md#control-semantics)、[固定计划](CONTROL.md#evaluation-plan)：REAL/SHADOW各运行独立，默认15s且初始化时配置固定；BT固定任务条件/历史钟。不因1s行情、图表、打印、GET/SSE或观察价格变化另触发正式轮；原运行恢复门与客观限制保持。 |
| 配置 | [CONFIG 止盈配置](CONFIG.md#exit-config) 唯一定义合法ProfitConfig；原用户Decimal及单位无损，运行仅按实际完整basis换算。R09覆盖固定V3旧双参数FIXED；不静默批改历史配置/快照/订单，不用当前版本冒充不兼容的旧依据。 |
| Owner | Strategy负责固定/浮动收益条件、必要H状态及正式候选；Portfolio负责完整经济推导、真实数量/双成本及精确保护价求解；Trading负责接纳、实际订单量价、最终精确保护、原订单责任；Market提供合法价格证据。只走允许方向的公开接口，不访问其他owner私表。 |
| 独立保护 | 买入信号缺证不连带禁止可信卖出。仅H缺证不能阻断有证独立FIXED（按原合法绑定）、R05止损或人工操作；真实共同经济/执行/客观保护仍核。止损优先及原责任接管留S06，不用本稿新增自动止损模式。 |
| 数据与异常 | 无损Decimal/IntegerText/TimeUs、原Reason及实际限制，未知不补0。原正式轮、原子事务、原操作/候选恢复及安全留存沿SYSTEM/DATABASE、S02/S03及后续S07；不以组件计算或预览、读接口结果当作已提交状态/订单许可。 |

所有功能验收 `NOT_EXECUTED`。以下为设计合同，非实际来源/代码/数据库/订单验证。

<a id="economic-basis"></a>
## 共用完整经济输入及有效金额

继承 [原完整经济][economics]、[固定V3经济合同][v3-economics]、[R09][r09] 及 [R10公共BNB][r10-bnb]。此处定义Strategy需要的真实输入、计算语义和失败边界；P03为经济公式、真实事实映射及精确求解的详细主定义，不能把本稿视作第二经济账本。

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
| Shadow/BT | [MK-18](../market/PRICE.md#mk-18) SIMULATION_REFERENCE及[共同模拟][v3-simulation] 原固定/合法已知已完成1s参考、用途及时效/可知边界；不读未来目标秒，不套REAL盘口或机器墙钟，Shadow实际接收核验处理栅栏、BT固定历史钟分别保持。 |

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

源数值无损，精确经济派生沿 [DATABASE 数据语义][data]、[V3经济精度][v3-economics] 的ExactRatio（整数分子/正分母约分）及decimal-r01（34位有效数字 HALF_EVEN）原适用投影；保原exact、投影值/版本及basis。实际正式比较须符合原有证精度尺度，不得通过页面四舍五入、二进制浮点、先截断中间经济金额或不相容投影改变边界；无法证明实际所用精度/比较依据则受限。Trading最终以精确值、真实tick/step和全费用情景核保护。不把指标舍入规则任意扩展为截短真实成交/费用或订单精度。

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
| ShareApplicationBasis | 复用 [APPLICATION](APPLICATION.md#application-basis) 原选择集合、实际份额/订单/占用/经济及兼容依据；S05-2承接状态/转换，P03实际数学证明。 |
| ExitQuote | {actualPrice,exactP?,ratio?,scenarioValues,projection?,quantity,basisRef,price/feeRevisions,availability,reasons[]}；原实际价格用途、每情景费用/上界和必要原证据、同完整C/q下的预计P；不可用不填0或假设完整。 |
| ProtectionTarget | {kind:PROFIT_FLOOR/STOP_PLAN,exactThreshold,basisRef}，附准确原参数/单位/保护语义及精度依据；FIXED传T_eff、TRAILING传F_eff；STOP_PLAN传−L并另核0<S<W等原规则，S06展开。 |
| ProtectionPrice | {lowestProvenTickPrice?,allApplicableScenariosProof,actualQ,rule/price/fee/basisRevisions,availability,reasons[]}；最低有证合法tick保护价及完整全情景证明，不能形成合法价/全量订单则受限；不返回猜测或把bid当净利保护价。 |
| BasisCheck / DecisionDependency | 原scope/subject/操作、准确依赖、实际修订及其适用性/原因；有证无关变化可独立，不用旧缓存或单个READY/最大revision代替。原待交未清影响按SYSTEM限制。 |

调用：先门外准备实际合法Market及Portfolio固定经济输入→纯计算quoteExit及阈值/收益条件（按实际owner边界）→按实际阶段准备适用保护求解→统一正式轮/接纳及发送按 [SYSTEM 全序][coordination] 最终锁核真实basis、可知性、修订、到期及实际保护。quoteExit/solvePrice只消费原固定输入、不给订单许可，不在短门内网络/分页或大计算；必要资源集合变化先退出重新固定。真实费用/成本/来源由P03展开，模拟P04；不重复在Strategy、Trading实现相互独立经济公式。实际owner可内部有证复用同轮不可变经济/行情及计算结果，必须核实际完整身份、用途、费用情景、价格和修订，不缓存跨份额/运行可变经济。

<a id="profit-decision"></a>
### 内部止盈输入、结果及正式事务

| 对象 | 逻辑字段 |
| --- | --- |
| ProfitInput | {context,subject:EXIT(shareId),shareBasis,actualSellFixedRef,profitConfig,exitQuote,controlBasis,applicableProtection}；准确固定sellSnapshotId或BT固定内容、绑定/原控制/应用/执行/前态、实际共同保护及S06止损优先所需依据。 |
| TrackingInput（仅TRAILING） | {trackingEpoch,activated,peakH?,peakBasis?,peakObservationRef?,activationBasis?,freezeReasons[],revision}；原可信状态和实际兼容/合法观察依据；缺证不是未激活。完整状态规则及转换见后续ST-40/41；本批只定义算法实际消费及返回语义。 |
| ProfitDecision | 复用Decision的EXIT适用内容：{subject,snapshotOrFixedRef,outcome:EXIT/HOLD/SKIP/UNKNOWN,actualProfitData,reasons[],nextState?}；actualProfitData含B/C/Q/q、观察价/用途、实际P/精确依据、原有效阈值、TRAILING实际激活/H/line及原适用限制。不新增独立Decision状态机。 |
| 拟提交止盈Candidate | 原CandidateView的FIXED或TRAILING、稳定candidateId/roundKey/subject、固定卖出依据、实际q/basis/观察、原T_eff或F_eff保护目标、适用量价依据、控制/应用/执行及原依赖修订/有效期；TRAILING另保真实激活、H/回吐计算依据。只在整轮可靠提交后可读作Candidate，不是订单或预占。 |

每个实际旧份额一项EXIT，先旧后新，不在本轮退出本轮新买。先按原实际冻结/兼容证据与控制确定合法观察及适用收益条件，再核原自动卖出资格及同份额止损优先；不能只以三态收益结果代替完整实际许可。S06主定义有效止损触发/接管，存在合法止损优先时不生成重叠止盈候选；仅H缺证不阻断可信独立止损，其他共同限制仍核。BUY不依赖无关卖出条件通过，旧仓处理不依赖无关买入信号。

组件只返回Decision及必要候选下一状态，统一正式轮最终核全部对象（无缺/多/重）、固定输入/原前态、原控制/应用/执行/经济/事实/影响/行情及原时效；同事务必要状态/关键事件/候选/可信进度，S07唯一主定义。普通无候选轮不保存完整普通判断或最新副本；凡有任一Candidate的轮保全实际判断及必要证据。原 [R07][r07]、[共同未知恢复][recovery]、[CONTROL 封闭](CONTROL.md#round-closure) 保留：COMMIT未证不发布新候选或可信H、不供后轮，核原排他、新READ COMMITTED及迟到路径封闭，原成功轮不重复推进/造第二Candidate。UI只读原可靠投影，不在GET/SSE补评估、恢复或发单。

<a id="execution-protection"></a>
## 共用止盈订单价格保护与原责任

[原FIXED](#st-38) 的执行保护门槛为T_eff，[原TRAILING](#st-39) 的执行保护门槛为F_eff。收益触发与实际保护报价不是同一个步骤；不在买入时提前建立止盈计划/预挂GTC，不把TRAILING line或A设成订单最低盈利目标。

1. 依据实际完整C及全部合法q、实际适用费用情景/有限上界与同basis的精确目标M，Portfolio原solvePrice求有证最低tick合法保护价 p_min，使每一适用情景的P_s(p_min)≥M；等价P(p_min)≥M。费用量化/复杂费可能破坏简单反算或单调性，不把未经证明的单调搜索/浮点近似当充分证明；实际求解算法和最小性/资源证据由P03验证。
2. Trading按原AUTO_EXIT LIMIT GTC定价，取p_min与有效当前bid的较高者，再按适用tick向上对齐；模拟取原合法已知提交参考，不要求真实bid。最终核实际固定价格下全部适用费用情景、全量q、资金/费用支付能力、精确filters及共同保护；若仍不能证合法、不能形成一张合法全量单则受限。不因行情/不成交风险降低M、缩量、拆单或选更低成本。这里不规定S06的固定止损S定价，也不将人工卖出套盈利门槛。
3. 可靠完整正式轮Candidate仍只是建议。Trading按(scope,candidateId)唯一接纳，核原策略/当前性、准确份额与实际经济/数量/占用、原应用/控制、收费、价格及事实修订；T-ACCEPT原意图/请求、预占及回执可靠一致。每份额最多一项未结自动卖出责任，Candidate尚未接纳不占用。具体接纳、Claim/发送H或模拟建单按 [CONTROL 原订单](CONTROL.md#order-boundary)、[V3 Trading][v3-trading]、[SYSTEM][coordination]，P03/P04主定义。
4. REAL/SHADOW候选最迟下一计划评估点前有效，漏轮不延长；必要控制/应用/事实/保护可提前失效，BT按固定历史钟不套墙钟TTL。固定原请求量价后不得在最终复核偷偷改价/量、降低盈利目标或重领Claim。失去新执行资格查原请求，只有证未交接且封旧路径后才释放确定未用责任；未知保原责任。已越发送H或已生效旧单不因候选到期、普通行情/信号变化、切版、提高新目标、暂停/重启自动撤改或重挂。
5. 实际partial、费用、经济更正照原根应用；未可靠结束不逐Fill重新定价，不把整份C或门槛机械套到剩余未成交责任，不建立重叠卖出。原订单终态、实际成交/费用、经济/占用及余量核清后，余share仍保原卖出绑定，下一合法正式轮按新完整C/Q与原B换算（TRAILING还须原H兼容/必要一次转换）；全退出结束追踪。实际尾量保原量/成本。
6. 可靠经济更正确证原自动止盈保护失效时，Trading沿原独立安全撤核（[固定V3 §2.3][v3-safety-cancel]）核原订单授权、实际已实现部分、未成交责任、尾量/成本/费用及原门槛对应关系；R09新FIXED原保护用T的实际语义。缺证/UNKNOWN并非已证失效，普通行情或新配置变化不授撤核；原客观禁写仍适用。准确单张撤核不扩批撤、STOP/ONLY_NEW、cancelReplace、自动重试/补挂。R05合法止损接管为独立特定授权，S06定义，不以本安全撤核替代。P03落实原保护对应关系及实际费用闭包，不能以本设计的算例证明工程实现。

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

P≥T_eff时收益条件成立，等号满足。必要保护不齐不生成新候选；不是成交保证。不锁存曾达到目标，后续P低于目标时不根据上一轮补发。目标变更须原合法快照/改绑，不能修改既成原订单。无固定止盈状态表、独立目标计划或新触发HTTP；FIXED→FIXED不造H，TRAILING→FIXED合法切换沿APPLICATION并保原历史，S05-2承接。实际执行按 [价格保护](#execution-protection) 以T_eff求保护价，不能偷偷用更低F。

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

**evaluateTrailing** — Strategy内部基于可信实际追踪阶段与合法正式观察的激活、峰值和回吐收益判断。ST-40/41另编完整推进/冻结/转换的持久状态合同，本节给已确认算法的输入/输出和必须继承的约束。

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

RUNNING下关闭任一/两个方向仍保持合格合法观察及激活/峰值推进；关闭卖出只禁新自动卖Candidate，不补错过的退出。PAUSED、全程序重启待本人恢复、原断线/实际不可信观察不推进新行情H；BT固定历史钟按原可信接续。实际合法观察与卖出发送资格分别表达，不以独立执行bid不明一概删除/冻结已证合法P/H；若P本身、实际经济或其他必要观察资格缺证，则不推进。卖出T-ACCEPT可靠占用立即冻结该份额新行情H，非等订单号；人工logicalBuy锁（含后续份额）独立冻结，两者并存，全部相关原因解除且兼容可证才继续。旧订单/真实经济/NAV的独立合法处理不停止。各冻结原因和实际H的权威数据归[原份额状态][share-state]，S05-2完整定义，而非本节新建状态机。

未可靠结束原卖单期间保原可信H及basis，不逐Fill反复转换；核清后只做必要一次有证转换或原basis直接接续。共同正仿射P_new=a×P_old+b（a>0）、原观察/激活与精度证据均成立方可转换，不能机械按成本比例缩放、从当前P重置、补算停机/历史最高价。证据不足保原诊断及限制，不能因普通历史已删就宣布无影响。R07不恢复完整逐轮P/H曲线。具体冻结、恢复、转换及原唯一回执由ST-40/41，P03保实际经济证明及进一步轻量化讨论；本批不增转换算法/重置入口或改变已确认产品选择。合法改绑沿 [APPLICATION](APPLICATION.md#tracking-switch)，原买入依据、旧订单和人工锁不改。源保存或A-01无实际应用/改绑不重置；兼容改A不取消激活，实际新参数可能即时退出须原预览确认。FIXED→TRAILING新epoch由生效后的合法观察激活，TRAILING→FIXED结束原阶段且保必要历史，不在本节另设模式切换API。

next仅在统一正式轮原子提交后成为可信状态。当前峰值/激活及必要观察/冻结/转换、被实际Candidate/原订单/未知责任依赖的旧证据须保存；普通H更新不生成永久峰值曲线，不逐轮保存完整P/H。原提交未知查原键，不能让临时next污染下一轮或生成第二个候选；具体状态推进/冻结和兼容细节留S05-2、完整事务留S07。UI仅展示实际可信H、激活、有效阈值及冻结/受限原因；未激活/未知分开，FIXED不显示虚构H，普通读不推进。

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
| ST-39-T08 · V-07/10 / X-04/30 | T-ACCEPT后partial、人工锁同时存在、释放其一、经济/fee修订、实际H不兼容 | 独立冻结原因、未清不推进；原事实/NAV继续；全部解除且兼容可证才接续，不按比例/当前P清H；ST-40/41/P03保完整状态验证。 |
| ST-39-T09 · V-01/10 / X-02/30 | 兼容TRAILING改A、FIXED→TRAILING、TRAILING→FIXED；A-01无变化、旧源删除、晚到独立share | 不取消真实激活或继承他份额H；生效后新阶段、结束保历史；无变化不重置，原改绑/锁/订单边界，ST-40/41后续承接。 |
| ST-39-T10 · V-05/10 / X-03/24 | line25/F5收益条件成立，合法最低保护价/bid、收费情景缺证；原固定量价/候选到期 | 实际订单保护只用F_eff=5（同basis），不套line或A；全量精确核，缺证受限，旧原请求不改价/补挂。 |
| ST-39-T11 · V-04/19 / X-01/08 | 真实next H、关键轮/Candidate/可信进度逐写失败、ACK丢、原轮重复/迟到、GET/SSE | 同一正式事务，未知不发布/供后轮，原身份查证及防重；有Candidate轮保真实依据，普通轮不全轨迹；GET不写。 |
| ST-39-T12 · V-09/10/12/13 | 同份额合法止损优先、无关H缺证、真实P合法而独立bid受限、模拟历史参考 | 不重叠或以F限制独立止损/人工；实际观察和发送限制分开，缺必要P则不推进；三用途同算法隔离，P04不取真实门/BNB。 |

---

<a id="verification"></a>
## S05-1 批次自检及未完成范围

本稿只完成ST-38/39及共用完整经济/有效阈值/价格保护；0个新增HTTP。复用原五项PortfolioDecisionInput、原Decision/Candidate、CONTROL/APPLICATION、Market及既有数据，不新增服务、止盈状态表、费用账本、保护价历史或高频线程。C类细化为共享经济消费、实际用途、阈值/状态输入输出及收益判断与执行保护分离；不改变R09 FIXED单T、TRAILING数学、控制、H兼容或原责任。无新增A/B阻断，未整体收口。

| 原 RW01 verify-strategy-profit 8条详细场景 | 本批覆盖及后续责任 |
| --- | --- |
| 第1项 V-10：FIXED有效T、等值与精度 | ST-38-T01/T05；实际同basis精度/反算一致性P03。 |
| 第2项 V-10：两模式参数合法及规范化 | ST-38-T02、ST-39-T01、原CONFIG。 |
| 第3项 V-10 / X-24：完整P、费用及尾量 | 共用经济及ST-38-T03/T04/T06；P03/P04实际经济与费用证据。 |
| 第4项 V-10：激活/回吐及最低F | ST-39-T02～04。 |
| 第5项 V-10：C/B部分成本及比例r | ST-39-T05；真实partial后basis/兼容另由ST-40/41/P03。 |
| 第6项 V-10：必要依据、非法及显示舍入 | ST-38-T05、ST-39-T06。 |
| 第7项 V-07/10 / X-04/30：冻结/partial/费用/H8或18 | ST-38-T09、ST-39-T08/T09及继承边界；实际H推进/冻结/共同映射验收留ST-40/41及P03，不宣称此项整体完成。 |
| 第8项 V-10 / X-24/30：固定精简、浮动互斥/关卖及兼容缺证 | ST-38-T02/T07、ST-39-T01/T07～09/T11；H完整状态和转换待ST-40/41。 |

原应用、控制、止损及正式轮的联合验收保留，S05-2完成整体映射；S06/S07/P03/P04真实责任未关闭。Human接受的三项非阻断编制注意事项继续开放：①完整经济/预计与实际盈利严格分离、共用求解；②H合法观察、自动卖出资格、独立冻结及兼容分别表达；③不恢复完整历史/复杂证明平台，P03真实转换与原订单保护对应关系及进一步轻量化仍待专项讨论。原 [R03][r03]、[R05][r05]、[R07][r07]、[R08][r08]、[R09][r09]、[R10][r10] 及其全部适用待验、R07 NOTE-01～04/R09 NOTE-01～04、R08 NOTE-01～04、S02/S03 A-01、S03三项NOTE、S04三项注意事项、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F05-N04/N07/N08、P02-PRE-N01～06、Market D类及 [原工程待验][notes] 完整保留。真实费用情景/上界/来源、精确投影/价格最小性/filters、原事实影响头、经济闭包、状态/原事务及故障、同源多窗口/真实资源仍未验证；所有用例 NOT_EXECUTED，不以静态算术代替真实工程。

下一批仅另获明确授权后编制ST-40/41及S05整体收口；不提前启动S06、Codex、正式迁移、P03/P04或代码开发，不回写其他文档。

[返回功能目录](#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[economics]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#economics
[economic-input]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#java-strategy-economic-input
[data]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#data-semantics
[share-state]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-share-state
[coordination]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#coordination
[recovery]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#operation-recovery
[r03]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r03
[r05]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r05
[r07]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r07
[r08]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r08
[r09]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r09
[r10]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r10
[r10-bnb]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r10-bnb
[notes]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#open-items
[v3-economics]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/ORDER-ECONOMICS.md#profit-basis
[v3-trading]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md
[v3-safety-cancel]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/modules/TRADING.md#L52
[v3-simulation]: https://github.com/ddqqbb/qsp/blob/d6932fe28e0678db858b5ad14aea20b545ca5d7e/docs/V3.0/contracts/SIMULATION.md
