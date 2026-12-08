# Shadow / RESULT — 当前周期页面、固定结果及历史

> P04-3 DOCS_ONLY 候选，父基线6d725b482b9c2976f965de9910a48bde0bca3f32。全部工程NOT_EXECUTED，未正式迁移/独立审核/Human验收。[CYCLE](CYCLE.md#functions)、[EXECUTION](EXECUTION.md#functions)及[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。原P01/P02/P03 HUMAN_PASS、Backtest四份候选及全部原责任保持。本稿不决定P04-A01整体模拟历史删除。

<a id="functions"></a>
## 功能目录

HTTP前缀 /api/shadow/{symbol}；运行查询、控制、资金及订单仍走原P/S/T/M接口。

| 功能 | 入口 |
| --- | --- |
| [SH-14 历史周期列表](#sh-14) | GET /cycles/history |
| [SH-15 周期详情、固定终态及实际历史](#sh-15) | GET /cycles/{runId}；内部 prepareFinalResult |
| [SH-16 当前及历史周期页面、权威补读及临时打印](#sh-16) | 复用SH-01～15及原owner HTTP/SSE |

遵循[CYCLE共同约定](CYCLE.md#common)、[SYSTEM工作窗口](../../02-SYSTEM.md#workspaces)、原无损类型及真实只读边界。准确symbol、purpose=SHADOW及businessRunId（周期ID）核原真实归属；不同交易对、REAL及Backtest不可互代，无真实accountRef/凭据，历史有权读取不授任何新执行。各owner独立实际读切面，不拼伪全局原子快照。普通GET/HEAD不取源、补数据/经济/NAV、执行/恢复或终止，不生成打印。无跨用途专门比较、评分、实盘认证、自动晋升、第二收益账、跨币种排行或自动生成Backtest数据集。

<a id="sh-14"></a>
## SH-14 历史周期列表

**GET /cycles/history → Page<ShadowHistoryItem>**。只返回本symbol可靠ENDED（正常或受损异常）的真实原周期；ENDING/结束未知不得伪历史完成，仍由SH-01/15实际生命周期及原操作表达。历史保留不占活动资格。query from?/to? 按原可靠结束业务时点半开，resultKind?=NORMAL/ABNORMAL（准确原终态类别），limit默认/上限100、cursor绑定真实symbol/过滤/排序，稳定(endedAt,runId)降序。单页实际准确，动态后续页不保证固定快照；结束时点缺证的真实原历史按实际原因/覆盖表达（无时间过滤时在有证时间组之后按稳定runId独立展示，带真实原因；时间过滤时标实际未覆盖范围），不填0时间或拿创建时间替。无全局页、隐藏式归档、自动清理或历史删除入口。

ShadowHistoryItem={runId,scope,symbol,createdAt,firstStartAt?,endedAt,原固定模型及初始/最后应用实际摘要与原版本,原X/B/target/risk/费率/interval摘要,终态原因/完整性,固定结果Ref及实际可用性,有限已存P经济展示分量（期末权益、完整已实现净收益、单位净值收益率、最大可信回撤及各自覆盖）,原未解Reason}。未START正常结束明确标未启动，不造策略表现/运行时间；异常仍保实际已知值、不填未知0。列表仅实际固定结果/必要投影，不全量读历史、重算经济或按当前价格排序。无可靠原结果时保真实未核范围，已证空才返回空；准确权限与数据缺证分别处理。旧历史点击进入同runId固定详情，不能自动转到当前新周期。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-14-T01 | 本symbol正常/异常/ENDING混合，另币种与REAL | 仅可靠本symbol历史，结束未知不提前归档或释放资格。 |
| SH-14-T02 | 未START结束、异常经济未知及原已存固定值 | 准确类别/已知分量，不造0收益或认证。 |
| SH-14-T03 | 并发新历史、错cursor/范围、读失败 | 单页准确、有界、归属严格；不猜空或重算。 |
| SH-14-T04 | 已结束旧周期与新活动周期/GET重挂 | 独立原结果及可读性，无恢复/删除/重新开始。 |

---

<a id="sh-15"></a>
## SH-15 周期详情、固定终态及实际历史

**GET /cycles/{runId} → ShadowCycleView**。返回原cycle身份与原可靠生命周期、原初始化固定条件及准确初始snapshotRef、firstStartAt?/原固定anchor/interval/revision、原可靠END/截止及实际资格/原回执、实际P/S/T原分量引用和历史可用性；非终态只显示真实当前周期及NOT_FINAL，原终态未知单列实际知识，不从S控制、P资产或T空集合推已结束。当前应用/方向/未来B/容量/资金与原初始固定值分开，按实际P/S权威GET读取，不缓存成第二权威。

### 1. 真实固定终态

prepareFinalResult供SH-13实际终结，复用BT-22的原经济截面/真实覆盖组织（[Backtest RESULT](../backtest/RESULT.md#bt-22)，Blob f233c5ac3aec0db2ea37c9926a750c2e71d5cc9f），但不使用BT期末挂单保留、固定本金收益公式或跨策略比较。P实际readShadowBasis(END_BASIS)门外准备真实经济截面，T实际原结束范围/事实及S原封闭/快照/控制引用由实际owner提供。正常真实截止估值及实际原经济闭包按SH-13；异常仅真实已知/未知、不补观察/撤清。最终同一真实外层S/T/P永久封闭及Shadow原终态、回执/自有资格释放事务固定以下实际对象：

| 原结果分量 | 实际内容及来源 |
| --- | --- |
| CycleResultIdentity | 原scope/symbol、原CREATE/START/END、真实createdAt/firstStartAt?/停止推进截止/可靠endedAt、原固定条件及原初始快照/实际末次应用引用、终态类型/原因/实际封闭及完整性。时间分别保存，不把ACK或提交时点伪作估值时点。 |
| P finalEconomic | 唯一原P不可变经济截面：初始USDT及真实后续虚拟流/类别、实际USDT（含占用）、基础资产Q及尾量、完整双成本、实际未反映负担、合法估值及真实PriceEvidence/时点、期末E、U/v/H_nav/DD/maxDD及观察覆盖、风险、原实际已实现完整净收益/未实现估值、实际已有合法预计退出收益（若适用）、原实际统计/原应用/未解及实际固定修订。P唯一计算，不由Shadow再做经济账。 |
| T finalExecution | 原执行侧截止/所有正常未结可靠收尾及实际原订单/观察/Fill/fee/取消/交付/必要ACK的真实范围、原已成事实和可核稳定引用；异常实际未解订单/占用/费用/责任单列，不能冒称全撤/经济核清。原委托终态和历史发生值保持。 |
| S finalStrategy | 原初始/末次及实际历史应用快照、原各份额绑定/必要状态与关键轮/事件/候选/原控制/真实栅栏可核引用；普通完整轮未留存和真实缺证区分；不复制完整策略或H流水。 |
| ResultKnowledge | 正常/受损异常的独立原回执、FINALISED/NOT_FINAL及原结果实际可用性、完整/受限/INCOMPLETE、真实输入/观察覆盖缺口及经济未解、实际已知部分、原确认/封闭证据。正常缺合法估值可结束但相关值未知；异常操作完成不等经济完整；若原正常T1不能正常终结，历史明确原已成意图/未正常完成及关联T2，不重写为正常结束。 |

P transitionShadowCapital(SEAL)固定原经济截面及实际原值/不可变引用；T、S保存各自可靠终结分量，Shadow保存原结果身份、原各owner结果引用及必要有限展示投影、真实原截止/终态及原回执。不得用只hash/普通缓存路径替必要实际值；可靠外层提交前不发布固定结果或释放资格。提交未知先原键核，不重算原账。可靠ENDED之后当前市价/源策略/规则及新周期不改变该固定结果或原历史。旧明细只读仍保留，缺证不重建，无旧动态估值、继续管理、自动补账或新交易入口。

### 2. 精确经济及展示口径

复用PF-17/18/19及PF-20～26唯一P算法：[RISK](../../modules/portfolio/RISK.md#pf-17)、[ECONOMICS](../../modules/portfolio/ECONOMICS.md#pf-20)。期末E=M+Q×p−L，M含已占用USDT，Q含尾量，L仅真实未反映所属负担；不再扣占用/双成本/已反映费/未发生预计费。实际无依价分量且真实有证才可不取p；缺估值不以旧值充当前。

| 指标 | 原口径及限制 |
| --- | --- |
| 资金、权益与净值 | 初始X、原各合法有符号F/类别、P真实当前资产/E、U、v=E/U及原高点，合法流中性；收益率（实际可证时）=v−1，不能用(E−X)/X把增减资当收益。U=0合法零规模不除0，原正锚仅历史接续，不当当前v；非正/未知如实标原因。 |
| 实际损益 | 完整已实现净盈利按P实际退出/双成本/实际费用分量，未实现估值=实际剩余Q×合法p−完整剩余经济成本，预计退出收益P为独立原可证结果，缺证不为页面重新求解；留存现金盈利不等累计利润，不虚扣未来费用。虚拟资金调整非交易利润；不把NAV说成完整已实现收益。 |
| 回撤 | PF-17/19原v/H_nav/DD及实际可信最大回撤，按真实合法观察/经济/风险边界（适用合法最终观察）计算，未观测断线/停机峰不补、不插值；真实非正DD≥100%不裁剪。只显示已证点/实际覆盖，部分值不冒完整。 |
| 交易/干预统计 | P原实际firstFill logicalBuy去重及真实成交/完整收益、真实虚拟流；T原实际订单/Fill/fee/本人卖出/单撤、实际观察及覆盖，S原实际应用/控制/关键事件。原原币费用分列，已证0和缺项分开；统计业务日Asia/Shanghai、原businessAt，不按ACK或墙钟重分。实际完整计数可用原可靠聚合/有证等价派生，不以列表页小计充全体。 |

示例（仅设计口径）：X=1000、交易后E=900、U=1000、v=.9、H_nav=1；合法F=+500后E=1400，U=1000+500/.9，v仍.9，单位净值收益率−10%，已发生交易亏100不变，原高点/锁存不重设。无后续流的结果才可在实际权益/锚均可信时用简单本金收益率等价表示。期末Q>0而p缺证，E/收益率/未实现估值相应未知；完整无交易且确证无负担可独立得到实际现金权益，不造未启动时期策略成绩。无按切版v1/v2分摊旧持仓收益、无“排除人工”的反事实自动绩效、无跨用途排名或实盘达标建议。

### 3. 实际明细与原操作

已结束按各owner原准确历史接口展开：原ST-14/15快照、ST-18/19只读及ST-52～55关键记录，PF-08/19及PF-47/48资本/风险/份额/经济历史，TR-28～30原请求/订单、实际模拟观察、Fill及fee，原本人操作回执分别SH-07/ST-24/PF-49/TR-32。普通完整轮未留存不等未执行，不补HOLD/UNKNOWN、不恢复旧打印；原关键依据与实际订单/目标观察覆盖真实可读，未存或缺证明确。历史配置仍可经ST-15/16与ST-03同symbol普通独立复制，源改删不改原快照；不继承旧资金/许可/状态，不自动应用。历史不得独立修改资金、份额、控制、订单、模型或重新START；后端核原准确scope，不能按现行新周期执行旧请求。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-15-T01 | 正常结束剩余仓/尾量/实际费用 | 真实固定P/T/S原结果，权益不双扣，无强平/当前重估。 |
| SH-15-T02 | X1000亏100再增500及无交易/零规模 | E1400/v.9、流中性，未启动不造表现，U0不除0。 |
| SH-15-T03 | 缺合法估值/必要应用未知、异常经济未核 | 真正结果/独立分量及限制，不假正常完整或补0。 |
| SH-15-T04 | 旧结束COMMIT未知、新周期、源/市场变化 | 原结果知识和历史固定值保持，不复活/重算。 |
| SH-15-T05 | 切版及人工卖/撤、虚拟流 | 单一经济结果，原快照/行为/资金流可追溯，无反事实收益。 |
| SH-15-T06 | 普通轮未存、实际观察/Fill/费用及P应用、跨scope | 原真实关键/实际证据及有界读取，缺证不补，不重复根。 |
| SH-15-T07 | 历史复制同symbol策略、源已删或旧版本不支持 | 仅现存准确固定内容普通新建校验，原结果不改，不继承授权。 |

---

<a id="sh-16"></a>
## SH-16 当前及历史周期页面、权威补读及临时打印

### 1. 实际页面及owner调用

工作窗口 /workspaces/{symbol}/shadow（候选本机路由）与REAL页面复用布局、表单、持仓/订单表、控制/应用/确认及原状态组件，按purpose和准确原runId参数化，不共享业务store中的可变权限/余额或操作键。没有币种切换或全局Shadow控制；公共首页不混入虚拟资产/订单。始终明确“模拟盘/虚拟USDT/固定模拟费率”，不显示真实账户、公共BNB、真实私有状态或E05。无活动时SH-01准确当前视图+初始化表单；待START显示固定条件及原应用/方向允许入口，首次启动独立确认；STARTED显示原控制/资产/持仓/订单/应用/风险及操作；ENDING显示原结束意图/进度及实际未解，禁新业务；历史只读独立子页或面板。同symbol新旧周期换页不复用旧可执行按钮/预览/游标。

| 页面资源 | 实际入口与用途 |
| --- | --- |
| 周期身份、条件、结束/历史 | SH-01、SH-15；SH-03/04初始化、SH-05/06 START、SH-12结束、SH-07原结果；历史SH-14。 |
| 策略/控制 | ST-11～15原应用/快照、ST-18/19状态、ST-20～24暂停/恢复/方向/原回执。ST-17内部固定源；真实实际成员/所选集合分开。 |
| 资金/风险 | PF-08资本、PF-11配置、PF-19风险及原恢复；PF-09增减、PF-16人工锁、PF-49原回执。 |
| 持仓/经济/订单 | PF-47/48、TR-28/29/30真实有界明细；TR-10/11本人预览确认、TR-32原结果。观察页沿下节实际TR-28。 |
| 行情与历史 | MK-06原图表合法展示需求及ST-52～55真实关键历史，历史NAV曲线仅真实已存可信点/缺口；不为图表补正式状态或交易。 |
| 临时判断打印 | ST-56/57显式登记/释放，ST-58当前剩余完整块，ST-59实际通知；默认关。 |

普通5秒读取及共享退避、每资源最多一个GET在途、详情按需展开；数据按实际owner修订/读取边界/Reason，失败保最后可信并标实际时间及当前未核，不能以UI状态开放命令。真实当前周期变化（另一窗口创建/结束等）通过SH-01权威补读确定，不以PF或ST的某个状态事件直接切换；原旧页面保历史或要求本人进入新周期。无已可靠run不订阅虚假scope；当前头正常REST读取足够，无新增Shadow专用SSE。旧原操作只在实际原有限观察或本人查原结果时读，不扫描所有回执/续耗尽预算。重新登录、窗口复用、SSE恢复无自动写或恢复资格。

### 2. SSE实际接线

复用PF-51、TR-37、ST-59原运行流（purpose=SHADOW，无accountRef，准确symbol/run），仅可见当前实际周期按需订阅；图表独立MK-06原合法展示需求，历史不要求持续流。既有事件仅提示真实已有权威变化，生命周期原owner仍SH-01/15，不从通知决定原START/END结果。

| 真实原通知 | 实际补读 |
| --- | --- |
| portfolio.run.changed (CAPITAL/BUY_SETTINGS/POSITION/RISK) | PF-08/11/47/19对应已打开资源；真实原影响未知也标待核。 |
| portfolio.history.changed (ECONOMIC_HISTORY/POSITION/CYCLE) | PF-48/47，CYCLE在SHADOW用途指实际SH-15/SH-01，非PF-46 REAL周期。 |
| portfolio.cycles.changed 的准确RUN/CYCLE用途 | 仅实际P原窄生命周期投影变化提示本SHADOW scope，补读SH-01/15；不发布公共REAL_CYCLES或他币种信息。 |
| trading.orders.changed / trading.requests.changed | TR-28/29/30实际订单/观察/请求/Fill/费用，不把事件当P已应用；无公共legacy/账户/真实发送事件。 |
| strategy.application/control/state/history.changed | ST-11/18/19/52～55实际已打开资源；应用/控制变化与真实生命周期独立，必要SH-01/15重读。 |
| strategy.print.block / print.gap / resetRequired | 仅有效原需求的完整块/缺口或原范围实际受影响权威资源重读，不重新登记需求、不补旧打印或恢复业务。 |

按PF-51共同客户端接缝与ST-59：实际同范围有证游标可接续，否则先建立通知接收边界再有界权威读；读取中后到变化保dirty，不让旧响应清新失效；scope/会话/页面代次换立即弃旧响应，资源共享实际预算。游标不可跨purpose/symbol/run/需求/epoch，缺失/reset/断连按原有界重读，不持锁等客户端，不追每条通知；每连接≤128条且≤256KiB待验初值及全程序总资源同时满足。慢客户端可合并实际影响范围，必要失效丢失则reset或断开；业务提交/保护先于效果发布，未证不发APPLIED，SSE失败不回滚经济/交易或自动解除限制。GET/HEAD/SSE无业务写/私有出站/观察/经济应用/恢复/新授权。

### 3. 120个完整PrintBlock

原[R07](../../05-PENDING.md#r07)和[ST-56～59](../../modules/strategy/HISTORY.md#st-56)主定义保持。每个准确可观察当前Shadow scope默认关；本人开启用原受保护POST /print/demands（精确symbol/purpose/run、requestId及真实会话），同scope共享一份有限进程内内容，独立页面需求身份/有效期，非共享控制状态。仅实际有效需求及展示资源下，对真实可靠正式判断和相关实际业务事件按原语义格式化，不因关闭而省正式计算/事实/保护；待START/PAUSED仅实际已有合法事件/状态，无虚构轮或F。最多120条完整PrintBlock（每条可多行，整块FIFO淘汰），单块/窗口字节/总内存及在途资源共同限制，浏览器也最多120完整块。超大块按原有证摘要/缺口，不截断伪完整判断，原关键事实可通过owner详情读取；普通淘汰/重启/无需求期间不补印，不持久化。颜色及实际文字标签只作显示，不代表成交/许可。跟随最新、向上看保位置及回最新，淘汰正在查看块提示。关页/会话到期原ST-57释放，结束后真实S永久门及需求代次阻迟到回调，新周期不混内容；打印/订阅失效不结束运行。全进程关键临时事件约8MiB仅原待验初值，不为每symbol分配独立额度。

| 验收 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| SH-16-T01 | 多交易对、同symbol REAL与Shadow、无Key | 组件可复用、虚拟与真实域完全隔离，无全局页面或私有调用。 |
| SH-16-T02 | 待START/进行中/ENDING/历史及旧窗口请求 | 真实状态及适用原入口；后端准确原scope/修订拒旧写，不由UI授权。 |
| SH-16-T03 | P/S真实份额页、缺S行/未核责任、多页选中 | 保真实成员及缺证，显示与PF-34选择/最终准入分开。 |
| SH-16-T04 | SSE先订阅后读、旧响应/epoch丢失/慢客户端 | 有界权威补读、真实范围/dirty，0恢复写/反压业务。 |
| SH-16-T05 | 打印默认关、121多行块/字节压力、多个页面 | 仅真实需求，120完整块FIFO及全局预算，不少算或丢必要可靠证据。 |
| SH-16-T06 | PAUSED/结束/关页/重启及迟到打印 | 真实合法事件而非伪轮，旧内容不复活，关页不停止运行。 |
| SH-16-T07 | 原本人操作未知、会话重配/通知恢复 | 准确各owner原键只读，不复发、重开耗尽预算或解除保护。 |

---

<a id="result-seams"></a>
## 原查询及通知的正式合入候选

原实际正式文件及Blob下列固定；原P04-2 [查询候选](../backtest/RESULT.md#result-seams)保持，共用实际模拟类型/只读实现及原TR-28观察分页，不重复独立新HTTP、SSE、Java组或新正式功能ID。

**P实际目标：** [QUERY](../../modules/portfolio/QUERY.md#query-common) Blob 06dc458a12d7a68e739d311e04da965b58e42069（共同读/PF-47～49及PF-51、REAL控制/应用附属页后），[CAPITAL](../../modules/portfolio/CAPITAL.md#pf-08) Blob cc1d8b723e2b231ac67eda77a243b28c8e4df0ff，[RISK](../../modules/portfolio/RISK.md#pf-19) Blob c713f8b4f940e3bac0a2facdec2b3b39786618a8。增加以下用途限定/真实页合同，REAL原15方法、P04-2 BT候选及PF-46/REAL原用途保持。

**可合入正文：** PF-08/19及PF-47/48/49适用于实际SHADOW原虚拟scope（symbol准确、不带accountRef），按P自有真实窄生命周期投影及实际固定依据/原成员校验，P不反查Shadow/S/T私表。待START只显示实际已有初始经济/配置；已START按原P事实，ENDING/未知真实限制；SEALED仅历史已存事实/原固定EndBasis，不能把读结果当可交易或回到当前价格；原操作历史有权可读独立于当前阶段。写类PF-09/11/16/19沿EXECUTION实际早序门及独立本人前提，PF-49原查询不触发写。PF-46仍REAL，Shadow周期由SH-01/14/15。
PortfolioShadowLifecycleApi.readShadowBasis使用：
- LIFECYCLE只读准确原身份/生命周期投影/原固定依据与适用epoch及Reason，不扫份额。
- CONTROL_PAGE/POINT沿原PF-47 POSITION或历史实际可读成员，默认/最大100，PAGE稳定(logicalBuyId,shareId)，POINT准确shareId，返回DisplayShareIdentity（scope/symbol/shareId/logicalBuyId/成员关系修订、实际可用性）；仅ST-18 FULL与ST-19点读，不用于正式全集。CONTROL_SUMMARY不读成员。
- APPLICATION_PAGE仅ST-11实际入口，返回原同形ApplicationShareFacts Page：准确原成员身份、实际Q含尾量、managed、原buyBasis、人工锁及真实责任分量unclosedBuy/unclosedSell/unsettledFee/unresolvedOwnership/unclearedReservation/pendingEconomicImpact，各为原FactPart，有证false才无责任；不读取/求解完整P/C/W或费率、不扫S私表。原各页真实RR/等价边界、覆盖及独立Reason，游标绑定scope/symbol/use/范围/真实键（CONTROL、APPLICATION及PF-47浏览器游标不可互换）。缺S行不删P成员，不因未核责任伪空或永久UNKNOWN；S在其owner补实际绑定/控制，显示与PF-34原所选集合严格分开。
- END_BASIS仅真实原Shadow终结准备/有权历史读取，按SH-13/15准确截止/原P实际截面、成员/修订及实际固定证据或已存不可变原结果；有界必要成员/范围，缺证不重算或报完整。真实终结后固定经济原值及可用性，不以现在价格或其它scope替。
PF-51原runs/{purpose}/{businessRunId}/events启用实际SHADOW虚拟scope，不带真实账户。原portfolio.run.changed、history.changed和准确RUN/CYCLE的cycles.changed仅真实P已提交/保护变化，CYCLE补读SH-01/15而非PF-46；公共事件不向虚拟域传播。沿原客户端有界补读，无新事件名、可靠重放、业务写或独立订阅表。

**S实际目标：** [APPLICATION](../../modules/strategy/APPLICATION.md#st-11) Blob 370f003f98f2934f06eedcceab24d2e23847eb84，[CONTROL](../../modules/strategy/CONTROL.md#st-18) Blob 076c454d2190f8d45c4caba8c9c69f4ffea6cba0，[HISTORY](../../modules/strategy/HISTORY.md#st-59) Blob 1b9a0b0cf1d52f9316c4a4a65df3218e3b7f7b3c。

**可合入正文：** ST-11/18/19通过P readShadowBasis的APPLICATION_PAGE/CONTROL_PAGE/CONTROL_POINT取得准确虚拟scope、真实P成员及所需P原基础事实；S仅同scope批读实际S快照/绑定/H/计划/控制，缺S行保P成员及独立值，S缺证无默认。P/S同库一致性有证才声明同切面，独立实际readAt/revision/coverage分列。ST-11按原基础资格真实ELIGIBLE/INELIGIBLE/UNKNOWN；历史或不满足实际条件不合格、证据齐全按原合同给正常功能，不以显示代最终确认。ST-18 CONTROL_SUMMARY适用真实Shadow LIFECYCLE只读取原控制/实际限制，不扫成员；原BT/REAL用途及原FULL/POINT语义保持。ST-12/13实际写沿EXECUTION真实P/S保护与PF-34明确选中，不能用本页集合替。ST-14/15原独立快照/复制、ST-24原回执、ST-52～55真实关键历史保原作用域。ST-56～59启用实际Shadow同scope临时需求、120完整PrintBlock、真实S生命周期/epoch/需求最终发布核，结束后不复活，原SSE事件及原REST补读、业务隔离保持。BACKTEST打印仍0，不增加SSE。

**T实际目标：** [QUERY](../../modules/trading/QUERY.md#execution-parts) Blob 97bb731393407ca3875cc32de61fdab41981ab2a，TR-28～30/32、TR-37及原共用读。原[SIMULATION](../../modules/trading/SIMULATION.md#tr-15) Blob 45b30cede7d5d9cac4fc77c840c2068b80c3f49d。

**可合入正文：** TR-28～30及TR-32允许准确真实Shadow scope/symbol、不带accountRef；T经原P readShadowBasis(LIFECYCLE)或原S ControlBasis的真实独立投影及T自身真实原关系核归属/历史，不读取Shadow私表。原正常未结束、ENDING/未知、历史准确显示各原请求/订单/观察/Fill/fee/取消及实际应用/运输知识，不以空单推已ENDED，不用当前真实账户/真实H或模拟原建单称真实发送。历史RETAINED只读实际固定截止和原真实事实，正常全部未结收尾与异常保未解分别表达。TR-28订单详情共用P04-2实际SimObservationView及observationCursor/Limit（默认/上限100、显式展开），真实targetRange/原1s值/来源、实际完成/覆盖/质量、真实接收核验发布及处理/控制/固定边界、原观察结果/业务时点/前后余量、原Fill/fee/交付及实际经济/ACK引用；保原有证范围压缩，不造不存在逐秒记录，不用当前值填旧证据。TR-32保原MANUAL_EXIT/MANUAL_CANCEL及真实原本人键，可靠接纳/取消登记与实际建单/成交/撤核/经济独立，无真Claim/发送H，不把终止内部全未结收尾当普通本人批撤。原TR-31及公共账户/安装真实出口仍不适用。TR-37原准确runs/events启用本scope真实T原订单/请求/实际事实提示，仅TR-28～30补读，0真实账户/遗留/出站及恢复写，不新增事件/流。原BT查询候选及真实域不变。

| 增补验收（原正式行保持） | 输入 | 预期 |
| --- | --- | --- |
| PF-QUERY-SH-T01 | 待START/进行中/ENDING/终态及错scope | 实际虚拟原值及固定历史，原P读0写，拒真实账户或其他周期。 |
| PF-QUERY-SH-T02 | CONTROL/APP页/点、缺证责任、游标错用途 | 实际P原成员及FactPart，显示不作资格/选择。 |
| ST-QUERY-SH-T01 | P成员存在缺S行、同页时点/真实可改绑 | 保成员/真实限制，合法正常可用，不默认或永久UNKNOWN。 |
| ST-QUERY-SH-T02 | 临时需求121完整块、epoch/关页/终态 | 有界整块、实际最终发布核、普通历史不补印。 |
| TR-QUERY-SH-T01 | 真实观察/订单/费用及原本人回执、正常/异常终态 | 原事实与原结果知识分开，保实际完整性，真实私有/写0。 |
| TR-QUERY-SH-T02 | P/T/S准确运行流、错scope/重连/旧响应 | 原通知仅实际范围、REST权威，不恢复或污染其它用途。 |

<a id="result-data"></a>
## 数据、原验收覆盖及开放责任

原唯一[DATABASE Shadow](../../03-DATABASE.md#shadow-data)后续P04-4正式逐表设计。shadow_cycle终态附真实final_result_ref、原P/T/S不可变结果引用及实际截止/endedAt/原因/确认/原封闭/完整影响及必要固定显示分量；P实际固定经济结果复用原资本/NAV/经济及真实原值引用，T/S原可靠事实/快照/原必要历史保持。原结果仅一次真实终结固定、不作为新周期初始化资金来源；不建第二账、逐轮输出表、打印/通知永久表或历史清理平台。历史索引(symbol,ended_at,run_id)，实际有界读/分页、结果关系与物理DDL待验。

| 原范围 | 本批实际承接 |
| --- | --- |
| V3 SH-A01～13、A06-F01、A09-R01、SH-B01～08、C01～07、D01～05、E01=B（原36项映射） | CYCLE单活动资格/CREATE/START/固定计划，EXECUTION实际实时/原控制/人工/资金/恢复/结束及四条件，RESULT固定结果/历史/复用页面。R10替代双资格及单币种、R03替代四模式/STOP、R07替代全量普通轮留存；原其它承诺完整保持。 |
| F04-N01～06、F05-N07/08、V-09/11/12/15/16/17/18/19及全部原V/X/B/N/SEC | 单资格并发/固定经济、实时顺序/真实输入、模拟精度/费用/原闭包、控制与三许可、正常/异常终结及隔离、真实UI/120完整块和真实出口0全部保工程验收。 |
| LAB-08/09及原P01/P02/P03、Backtest | 已落实两种模拟的适用候选及轻量原组织；全程序联合资源及正式数据/接线P04-4/P05，原真实工程证据与全部待验不关闭；不重复实验。 |

P04-A01未确认，保原模拟历史留存（R07普通判断精简继续有效），不设整体删除、TTL、回收站或隐藏式归档。原全部正式业务正文及190功能2733验收、Backtest累计25功能143本owner验收21HTTP及19增补验收不改。本批Shadow候选独立统计。真实公开输入/实际发布截取、PG/Java/文件/真实安全隔离、资源和故障恢复、浏览器/SSE等未工程执行。P04-4、P05/P06、Codex、代码、实验室或真实账户另授权。
