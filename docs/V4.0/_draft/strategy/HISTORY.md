# Strategy / HISTORY — 关键历史及临时观察

> S08-1 部分临时编制稿 · ST-52～55完成，ST-56～59尚未编制；S08未整体收口。素材基线 201a8e8773e10e83506f9b994025412e6e71b888；本批父基线 2d18e8fc7973da6486f6970e8e3a0d69ce6ae492；固定批准V3 d6932fe28e0678db858b5ad14aea20b545ca5d7e。按[WORKFLOW](../../06-WORKFLOW.md#checkpoint)及精简CHART标准，继承[CONFIG](CONFIG.md)、[APPLICATION](APPLICATION.md)、[CONTROL](CONTROL.md)、[BUY](BUY.md)、[TAKE-PROFIT](TAKE-PROFIT.md)、[STOP-LOSS](STOP-LOSS.md)、[EVALUATION](EVALUATION.md)与[Market](../market/README.md)。Human已认可S07整体收口、自检及远端同步，认可S08编制前核查PASS_WITH_NOTES、三项非阻断编制注意事项及两组安排。继承[R07][r07] HUMAN_CONFIRMED，保原R01/R10安全清理及全部原技术待验。无新增A/B决议，未开发、未独立审核或Human整体设计验收。

<a id="functions"></a>
## 功能目录

运行 REST 前缀：`/api/strategy/{symbol}/runs/{purpose}/{businessRunId}`。

| 功能 | Method / 相对路径 |
| --- | --- |
| [ST-52 关键历史列表](#st-52) | GET /history |
| [ST-53 正式轮详情](#st-53) | GET /history/rounds/{roundId} |
| [ST-54 关键事件详情](#st-54) | GET /history/events/{eventId} |
| [ST-55 候选历史](#st-55) | GET /candidates/{candidateId} |

本批四个原HTTP入口；ST-56～59临时打印登记、释放、读取及SSE由S08-2另获授权，保实际必要留存/通知接缝，不预建空章节。不恢复独立GET /control、全量普通判断、最新完整普通轮或历史导出/重算、历史删除、候选重放等入口。原[历史REST][history-api]、[共同SSE][sse]与[CONTROL ST-18/19](CONTROL.md#st-18)、[EVALUATION原Java查询](EVALUATION.md#evaluation-api-contract)保持唯一相应业务语义；本稿只定义实际历史读取及显示边界。

<a id="common"></a>
## 共用查询合同

| 项目 | 规则 |
| --- | --- |
| 安全与作用域 | [共同HTTP][http]、[浏览器与会话][security]。生产本机精确同源Host，有效session；GET/HEAD可合法缺Origin，明确跨源/非法Origin拒绝。路径symbol必须与准确RunScope={purpose,businessRunId}及原owner实际归属一致。REAL旧/新周期、Shadow、Backtest各独立；BT用子运行ID而非批任务ID；原合法保留的已结束运行可查询，不因当前无活动周期拒绝历史。不得按当前窗口/币种猜scope，或先跨范围读取再前端筛选。 |
| 身份与数值 | [共同数据语义][data]：Id/Revision/Cursor无损不透明字符串；TimeUs/IntegerText为UTC微秒/无损整数字符串，Range半开[from,to)；业务日Asia/Shanghai，页面显示可本地化但不改变实际边界；Decimal/ExactRatio按原单位、精度及算法版本保存/传输。原历史值不用当前精度、默认参数或JS Number回流重算。 |
| 正式权威 | [EVALUATION原子集合](EVALUATION.md#atomic-set)、[原轮结局](EVALUATION.md#round-status)。历史只取已有可靠保存的实际事实、原引用及实际状态；待核/未提交临时结果不报可靠历史。原历史事实、原处理阶段、详情留存、当前资格及其他owner实际结果分别表达。 |
| 只读 | 四接口及HEAD均业务写0、正式轮0、取数出站0、恢复写0、预占/发撤0；不登记打印/行情需求、不推进H/S/指标、修补旧轮或续原核查预算。只读必要公开视图/原实际值，普通读取不获取真实发送门/长时业务排他。 |
| 分页与资源 | [SYSTEM资源][resources]、共同Page/Reason/Gap；列表limit默认及待验上限100，具体实际资源有界。页、单项内容、必要引用、序列化/浏览器内存均计入总资源；无穷扫描、全量常驻副本或长跨HTTP事务禁止。优先正式计算/保存/事实/控制与恢复，历史用剩余能力。 |
| owner与页面 | Strategy仅保存自己的关键判断/事件/候选及实际引用；Portfolio/Trading/Account与模拟owner提供实际资产、订单、Fill、费用、收益、核清/结果。只读页面组合独立真实视图并保各自时点/修订，不复制第二权威、不反查私表或外部实时补证。安全输出实际业务必要字段，不能泄露密钥、会话/签名秘密及他scope内容。 |

所有功能验收 `NOT_EXECUTED`。当前文档为设计合同，实际SQL、索引、资源大小、读一致性及跨owner证据读取P03/P04及工程阶段待验。

<a id="retention-contract"></a>
### 原R07统一留存及各用途边界

复用[正式提交及留存矩阵](EVALUATION.md#retention-matrix)、[原关键历史][history]及[R07][r07]，本节只确定哪些真实内容可供读取及保持的依赖，不再实现S07写入或其他owner清理算法。

| 原真实内容 | 必要保存 / 查询含义 |
| --- | --- |
| 普通指标/信号/机会、HOLD/SKIP/未触发、重复且无实质变化的UNKNOWN | 仍完整执行合法正式判断，保必要连续状态、可信进度/防重/封闭；无完整逐轮普通历史或最后一次完整普通判断副本。样本不足及正常条件不满足不建异常生命周期。 |
| 普通H观察及峰值推进 | 当前可信H、真实峰值/激活及必要原basis/观察/中断证据；不保全量P/H曲线。原历史更正涉及已舍弃观察时不凭查无断无影响；按[ST-40/41](TAKE-PROFIT.md#tracking-commit)实际兼容和限制，P03进一步简化专项保持。 |
| 产生任一Candidate的可靠正式轮 | [strategy_key_round][key-round]保存完整实际输入、准确全部对象、所有Decision及实际必要依据、真实提交证明；[strategy_candidate][candidate]每原subject至多一项。多候选共享同轮实际依据；过期、失效、拒绝、未成单不删原历史。 |
| 其他关键行为 | [strategy_key_event][key-event]保存实际原事件及自身必要证据（H激活/必要冻结解除/兼容转换、止损计划建立/实变/有效触发/真实失效、重要限制/未知及可靠解除、实际应用/控制/恢复等）。无Candidate可有事件而无整轮；重复相同原因不逐轮写，原操作回执仍由原[APPLICATION](APPLICATION.md#application-transaction)/[CONTROL](CONTROL.md#st-24)保存及引用。 |
| 原实际业务事实 | 各owner保存订单/原请求/取消/Fill/费及经济/来源、原资金流和NAV/高点/回撤、模拟逐秒观察/成交、数据集及防重/待交/未决；R07不授权删其他模块事实。Strategy不复制账本或将信号/Candidate当成交。 |
| 必要当前状态及恢复 | 原固定快照及绑定、指标种子/完成态/序列、H、S/L/plan/trigger、调度及执行/控制代次、原可信进度/未完阶段/封闭栅栏等沿S01～07。历史精简不减少这些内容的可靠提交；当前状态从ST-18/19读，不从打印或过去历史猜取当前资格。 |

原实际完整值可通过可靠保存的共用不可变内容及真实引用去重；仅hash、显示文本或可能被淘汰的普通Market缓存指针不足。必要实际值/版本/前态及引用按[ST-47](EVALUATION.md#input-currentness)和[原恢复留存](EVALUATION.md#recovery-retention)保护。源策略删除/改名、应用变更、后来算法不兼容不修改原历史固定内容；原配置依据取[APPLICATION快照](APPLICATION.md#snapshot-contract)或BT任务固定内容，历史不要求用当前程序重新执行才可读。不得为了少留历史抑制合法Candidate、缩小真实对象集合、减少正式计算或合并不同实际责任。

| 用途 | 留存、读取及安全清理 |
| --- | --- |
| REAL活动周期 | 保必要可信状态、关键历史、原业务事实及恢复依据；全程序重启不丢可靠原事实，逐运行本人恢复不由历史/打印触发。 |
| REAL可靠结束周期 | [R01][r01]、[R10][r10]及[SYSTEM生命周期][lifecycle]/[留存][retention]：可靠结束、交接及旧路径封闭后，只有本人按原安全清理条件且实际公共/活动依赖、遗留/来源授权、防重、待交及必要引用均已保护时才删除可删明细。冻结摘要独立、以后旧单成交/更正不改历史成绩；未清遗留订单无需先全部处理但不能删实际必要责任。安全清理后按可证结果返回详情不可取；缺证保留/暂缓，不以读取触发清理，不为区分每个被删对象建立新永久墓碑账本。P03主定义原实际交接、删除条件、摘要及查询证据。 |
| Backtest | 固定配置、历史点/数据集及完整历史推进、关键历史、模拟订单/观察/经济及必要检查点、任务结果/异常仍保；普通完整轮不持久、普通最新副本及打印文本/缓存/专属事件0。原复现冲突保两个实际结果、固定条件及现有差异依据，精简后可能不能定位首个普通差异；独立新任务仅新研究，不补原历史或原任务重试。 |
| Shadow | 真实模拟独立scope、已成事实、固定/应用历史、资金调整、关键行为、原控制/栅栏、终态及必要结果保存；已结束不恢复打印/最后完整普通轮。实时旧处理边界不依赖打印/普通历史；缺证不补旧成交。 |

R07明确替代固定批准V3 Strategy §9～12、SYSTEM §8、Backtest §3.3/§5、Shadow §3.2/§6、SIMULATION §2/§5～6的全部成功普通轮长期完整留存及旧打印部分，并定向调整原H观察留存；其他适用经济、订单、模拟、恢复、备份及灾后隔离保持。独立普通已结束摘要30×24h默认可配置的原条件性清理规则不扩展至REAL冻结摘要/关键正式事实、遗留责任、模拟历史或防重依据。S08不新增删除操作，P03/P04实际清理、模拟终止及比较/复现责任不提前完成。

<a id="history-availability"></a>
### 原结局、详情可用性及错误

复用[EVALUATION ST-51](EVALUATION.md#round-status)的COMMITTED/REJECTED/RESULT_UNKNOWN/CLOSED_DETAIL_NOT_RETAINED原语义，不新增另一套正式轮状态。以下为只读响应的实际原因及可用性表达，非新的业务状态机。

| 实际证据 | 查询响应及禁止 |
| --- | --- |
| 完整原详情可读且有可靠完整性证据 | 200原DTO；允许合法真实UNKNOWN子判断，不表示整轮未提交。历史原值与读取时点/当前支持情况分开。 |
| 已证原成功但未留完整普通详情 | 若有准确原身份/映射及可信证据，按实际可用性/Reason返回已证COMMITTED及详情未留存，不返回伪造空Decision/空Candidate或重算值。 |
| 原点已证最终封闭但精确结局未保留 | 仅在原准确RoundKey及封闭依据可证时使用CLOSED_DETAIL_NOT_RETAINED；不是成功、拒绝或无动作。 |
| 原未生效/未知 | 有证原拒绝或未生效沿REJECTED；实际结局/完整性未证沿RESULT_UNKNOWN及真实范围。原后序待核不倒推已证原轮失败。 |
| 已安全清理 | 仅由已有原清理/结束及准确范围证据说明实际详情不可取，不推断所有记录原结局；未证清理不得标已清理。 |
| 有权范围内查不到指定详情但原因未证 | 404原错误/实际Reason，只表示详情不可取得，不证明未执行/已删除/无候选/无责任；不能从roundId任意猜scheduledAt或用最大轮号推过去。 |
| 读取/资源/权限错误 | 400结构/范围非法；401/403会话/安全拒绝（不暴露他scope目标存在性）；409游标/准确身份/读修订冲突后有界重读；429/503实际暂限/读取不可用及可证notBefore，不能用传输失败填空或判原事务失败。 |

有证原身份及已知不完整内容可按共同HTTP正常DTO携实际availability/reasons或404附准确原因；不建立新持久枚举。若原完整关键轮或应保留事件/候选证据缺失/冲突且没有合法清理证明，明确原详情不可证及实际缺证范围（必要时503），不将损坏伪装成R07合法普通精简；可展示确证部分并标非完整，不能声称已返回完整KeyRoundDetail。失败时保最后可信视图的原scope/实际时点及失效提示；普通重读沿实际有界预算，不触发核清或修复。

---

<a id="st-52"></a>
## ST-52 查询关键历史列表

**GET `/history`** — REAL、Shadow及Backtest准确保留运行的关键历史摘要。使用三种原Strategy历史对象提供入口，不恢复全量评估/日志查询。

### 请求 / 响应

| 参数 | 类型 / 约束 |
| --- | --- |
| from?, to? | TimeUs；按真实businessAt筛选，半开[from,to)，各端可选，from<to（同时给出时）；无端点不展开无界结果，仍按有界游标查询。 |
| kind? | 原历史实际类别筛选。C类组织采用可区分ROUND、EVENT及CANDIDATE对象族，细类沿原实际event.kind或Candidate.kind（可用EVENT:原kind、CANDIDATE:原kind表达），不新增业务事件或状态。未知类别拒绝，不能以显示颜色作为kind。 |
| shareId? | Id，准确本scope份额身份；按原历史关联筛选，不要求当前仍是活动份额。 |
| cursor?, limit | Cursor?；正整数limit默认/待验上限100，非法拒绝；绑定原路径scope/symbol、from/to/kind/shareId、排序和实际读取修订；改变筛选须重新读取。 |

响应 `Page<KeyHistorySummary>`，复用共同items/nextCursor/revision及实际缺证/覆盖Reason。KeyHistorySummary={kind,actualId,scope,symbol,businessAt,roundId?,shareId?,snapshotOrFixedRef?,reason?,revision}。kind同时能区分对象族及原实际细类；actualId分别为roundId/eventId/candidateId，需联同scope及kind识别，不以裸ID跨表去重。时间为原业务/观察或可靠确认时点，不是页面到达时间。对多个份额的轮不填虚假单一shareId或快照；逐对象依据在ST-53。只有实际有证的引用/修订可返回，不造原对象缺失字段。

示例（无损微秒时间；字段取实际来源）：

```json
{
  "items":[
    {"kind":"CANDIDATE:STOP_LOSS","actualId":"c-1","scope":{"purpose":"REAL","businessRunId":"r-1"},"symbol":"BTCUSDT","businessAt":"1796270415000000","roundId":"round-1","shareId":"share-1","snapshotOrFixedRef":{"snapshotId":"snap-3"},"revision":"rev-21"},
    {"kind":"ROUND","actualId":"round-1","scope":{"purpose":"REAL","businessRunId":"r-1"},"symbol":"BTCUSDT","businessAt":"1796270415000000","roundId":"round-1","revision":"rev-21"}
  ],
  "revision":"read-r21"
}
```

此例仅为传输组织，不宣称原具体版本、身份或记录已存在；排序沿下述稳定规则，示例仅示对象关联。revision为原真实读取边界/修订，不要求新增全局历史修订账本。

<a id="history-pagination"></a>
### 处理、精确关联及有界分页

1. 核有效会话、规范symbol、purpose及businessRunId与原归属；所有表/引用先限准确scope。旧份额的实际历史关系可由保留记录证明，不能因当前份额不存在就取消历史读取，也不能用另一运行同裸ID匹配。源/份额已删除且原关联不可证时按实际可用性，不虚造归属。
2. 复用[strategy_key_round][key-round]、[strategy_key_event][key-event]、[strategy_candidate][candidate]原表及实际关系。可用普通同库有界联合查询或等价有界归并，不新增统一history表。ROUND取原实际evaluation_at，CANDIDATE取其原可靠轮的实际evaluation_at（保存/发单时点另属实际阶段），EVENT取原business_at（发生/可靠确认的实际语义）。各行的原时间及精度保持，不按scheduledAt/UUID/通知抵达推真实先后。若原必要时间/关联不可信，不填0或猜测；真实缺证范围须表达。
3. 筛选shareId时，ROUND只匹配原完整subjects中实际EXIT(shareId)及其有证关系，仍返回整轮入口，不裁剪整轮；CANDIDATE只匹配自己准确EXIT身份，BUY_SLOT不冒称后来产生的share。EVENT按原实际subject或可靠保存的明确影响/关联范围匹配，不凭同logicalBuy、同symbol、当前绑定或后来状态推所有份额受影响。一个全局/运行事件无明确份额关系时不因该筛选虚构命中，仍可在运行未筛选历史查看。
4. C类采用businessAt降序，同值以固定对象族顺序（CANDIDATE、EVENT、ROUND）及actualId升序稳定排序；同时间 tie-break仅为展示/分页，不证明业务因果，真实阶段/先后仍取原证据。原实际时间与scope/kind/id是准确稳定定位，具体SQL、比较规则和索引在工程验证。用keyset游标及共同读修订，单页在同一有证只读边界组织摘要及必要引用；每次请求有界，不跨HTTP持事务、全量预加载或冻结永久历史快照。
5. 下一页只沿原查询条件与有证读边界继续。新可靠事实可能带较早businessAt，排序稳定本身不能证明跨页完整；若能证明原读取范围仍适用则继续，否则游标失效/有实际缺口，按409或共同可用性原因有界重读。不得把迟到插入/清理造成的缺页称为全部结果；不强制将无关变化视作失效。实际如何利用现有原修订/有界读取证明一致性、索引是否须定向调整留工程D，不能借此新增永久逐页快照/全局历史代次表。
6. 只读真实可靠记录。短页/空页须区分实际已穷尽、资源预算/不可证覆盖；有真实后续可核游标才提供nextCursor。查不到普通轮不是该次未执行；真实关键记录缺失须按实际原因显示，不合成HOLD/UNKNOWN历史。候选、关键轮、事件是不同实际对象，不把同轮三候选当三次成交或同原事件重复记录。
7. 页面默认最新关键历史，可用真实筛选及有界下一页，读实际detail入口；刷新或原history通知时按真实修订/范围更新或重读。原可靠历史排序不等SSE序；保留当前浏览位置及明确新变化，不自动打开打印、恢复业务或查询外部。状态与实际交易/经济结果由原owner公开查询组合，未证不填0。

**数据及异常：** GET只读上述实际表及必要可信引用/运行归属，业务写0；跨owner详情按实际公开证据或页面组合。分页及单页响应、关系筛选、较大subjects/键引用读取及并发清理按原总资源有界；不在REAL_WRITE_INTERLOCK内扫描或长查询，不为读历史阻塞业务。异常沿[共用可用性](#history-availability)。ST-59实际history.changed通知留S08-2，不为查询产生新事件。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-52-T01 · V-18/19 | 同symbol REAL新旧周期、Shadow、BT子运行/任务ID、同裸ID跨表/跨scope、错symbol | 准确原作用域及对象族，历史可读不授活动资格；拒错归属，不泄露跨scope记录。 |
| ST-52-T02 · V-04/19 / X-08 | 普通HOLD/SKIP/重复UNKNOWN、普通H提高、关键事件无候选、Candidate轮 | 仅真实保留摘要；必要当前状态仍独立，未留存普通判断不合成记录。 |
| ST-52-T03 · V-04/19 / X-08/22 | 一轮三Candidate及同轮独立关键事件，重复读取 | 一整轮、三原候选及实际独立事件，按scope/族/id识别，无复制完整依据或统计为成交。 |
| ST-52-T04 · V-18/19 | from/to边界、微秒同值、EVENT迟到、CANDIDATE及ROUND时间、非法kind/范围 | 半开筛选、真实时间语义及稳定排序；同值不推因果、非法拒，不按到达时间伪造。 |
| ST-52-T05 · V-18/19 | 两旧份额不同快照、一轮有A/B EXIT，BUY_SLOT、仅A候选、B关键事件、已结束份额 | 精确原关系；ROUND匹配相应旧EXIT，候选只匹配自身，事件按有证关联；不从后买入/当前绑定推关系。 |
| ST-52-T06 · V-18/19 / X-22 | 同边界有界分页、游标换kind/share/scope/修订、同时间多行 | 真正稳定准确接续或失效重读，不混条件/重复ID、无全量快照。 |
| ST-52-T07 · V-04/19 / X-08/22 | 分页间晚到旧时间事件、必要历史清理、读边界变化/无关变化 | 可证才继续，实际缺口/冲突重读；不凭keyset声称无遗漏，已证无关变化不一概拒绝。 |
| ST-52-T08 · V-18/19 | limit超界、资源受限/读失败、已证空、短页且后续可能存在 | 准确错误/覆盖，空列表须真实已证；不无限扫描或用部分页报已穷尽。 |
| ST-52-T09 · V-01/04/13/15/18 | 源删除/改名、旧算法不兼容、结束REAL安全清理、模拟结束 | 原固定历史仍按实际保留可读；只按有证清理结果显示，不扩展REAL例外或重建配置。 |
| ST-52-T10 · V-18/19 / X-22 | 刷新/HEAD/反复翻页、SSE历史提示、读失败、其他运行真实评估 | 业务写0/正式轮0/出站0/恢复写0/打印需求0；历史资源不反压实际保存，保真实读取时点。 |

---

<a id="st-53"></a>
## ST-53 查询原可靠正式轮详情

**GET `/history/rounds/{roundId}`** — 读取准确保留的完整关键轮及其实际全部依据；不承诺按任意普通时点查询完整判断，不新增按scheduledAt补算或最新完整普通轮接口。

### 请求 / 响应

路径roundId必填Id，结合运行前缀核同scope/symbol的原round_id及原稳定RoundKey。正常完整响应为KeyRoundDetail，按[原RoundInput/结果](EVALUATION.md#round-result)、[原子集合](EVALUATION.md#atomic-set)及[key-round][key-round]复用真实类型：

| 字段/分量 | 内容 |
| --- | --- |
| scope,symbol,roundId,roundKey,原计划及时间 | 真实原逻辑身份、scheduleRevision/scheduledAt、evaluationAt/knownThrough及实际固定/接纳边界、用途和原适用执行/控制/应用代次。BT不造LIVE序/实际接收时点。 |
| fixedInput / actualBasis | 原实际Market值/可靠引用、真实价格用途及覆盖/质量、实际经济/费用/轮初本金、原配置/算法/格式、各对象绑定及原前态/依赖；可共享真实不可变证据，不用最新值填充。 |
| expectedSubjects,decisions | 精确原BUY_SLOT及所有实际旧EXIT（无缺多重）；完整实际各对象判断、指标/信号/组/机会、共同保护、H/止盈/止损/接管等适用内容及原真实原因/必要状态变化。实际停用/未适用字段不补算；原UNKNOWN保真实原因。 |
| candidateIds | 原可靠同轮全部候选ID及适用subject/kind关联；实际可证原列表。未知/损坏不填空，详情由ST-55，非当前资格。 |
| commitBasis / revision | 原真实可靠提交及必要状态/可信进度的对应依据、适用版本/修订；原后序实际未知不改轮已证成功。 |
| availability / reasons（适用） | 原完整性、实际保留/不可取状态及原因；已有准确原身份时可附原RoundStatus及实际详情可用性，不能冒充完整正文。 |

字段名为原DTO逻辑展开，不新建第二份RoundInput或重定义原Decision、状态枚举。正常完整详情需要实际完整保存的必要输入和全部Decision，不以只含摘要或候选触发者返回完整KeyRoundDetail；若原必要内容过大/不可读，按有界资源明确受限，不静默截断、删对象或创建新的全量下载接口。

<a id="round-detail"></a>
### 处理、完整性与原详情缺失

1. 先核scope、symbol、原roundId及真实归属。不能把不知归属的UUID用全局查找泄露；同scope原候选/事件引用精确核原身份后才关联。读取原真实key_round及同scope实际候选集合、必要不可变配置/经济/行情证据与提交依据。以实际可信原子结果及必要引用证明完整性；普通读不执行ST-51恢复或取得执行资格。
2. 原完整轮包含所有应评估对象，不仅产生候选的对象。页面可展开各份额、实际信号/条件、原保护及真实原因；服务端不按当前开关/当前持仓过滤或使用新版本改写。原输入值可一份多引用，浏览器按实际原对象展示；不反查私有账户/订单表、实时取数或为缺失历史重算。原图表缓存/数据集正文释放不意味着必要已保存正式证据也可删除；若外部引用不再可证且无已保存必要值，显示实际缺证并按原异常合同处理，不以hash或后来值替代。
3. 原查询按roundId，不是所有普通点都有持久roundId。如果有可靠原映射可得到准确RoundKey及已有可信原结局，复用ST-51只读语义及[共用可用性](#history-availability)区分：原成功但普通详情未留存、原点已最终封闭且精确结局不足、原已证未生效或未知、实际已安全清理。不能仅由key_round查无、最大轮号、普通打印或当前状态猜原逻辑键/原结果。若准确roundId到原键映射也无证，只返回有权范围内详情不可取及真实原因；不新建逐轮映射/墓碑表。
4. 原已可靠关键轮若缺必要证据而非已证安全清理，按真实不可证范围及错误处理，不当正常普通轮未留存。即使原COMMITTED已证，也可存在详情读取失败或后序未知；分别表达，不倒推轮失败或候选已下单。普通已证COMMITTED可无完整详情；CLOSED_DETAIL_NOT_RETAINED不是证明成功。
5. 历史只显示原实际业务时间、配置、阈值及证据；必要当前状态/资格请读ST-18/19及原执行owner。读取不补旧P/H、止损S、信号或后续状态，不重新应用原快照。数据释放/删除与读竞争时用原有证一致读取边界，不能混合清理前后内容；不持跨请求长期锁。实际大详情的读取/引用及序列化在有界资源内验证，必要时可证受限后重读，不靠页读取改变原执行。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-53-T01 · V-04/19 / X-08 | 两旧EXIT及BUY_SLOT仅一Candidate，其他HOLD/UNKNOWN，后续拒绝/到期 | 返回实际完整原轮、全部Decision及共用真实证据，原结局保持，不只返回触发对象。 |
| ST-53-T02 · V-01/04/10 | 原各份额固定配置X/Y、现行Z、源改名/删、旧算法不支持 | 展示原固定版本和实际值，不用当前配置或新算法重算。 |
| ST-53-T03 · V-04/19 / X-08 | 普通原成功且准确RoundKey映射/结局已证，无完整详情；原点最终封闭但精确结局缺 | 区分COMMITTED+未留存和CLOSED_DETAIL_NOT_RETAINED，不补普通Decision或伪Candidate空。 |
| ST-53-T04 · V-04/05/19 / X-01/03/08 | 原结果未知、仅孤立事件/查无、旧轮号小于最新、无roundId映射 | 如实未知/详情不可取，不猜未执行/已封闭；GET不做恢复写或重新评估。 |
| ST-53-T05 · V-04/19 / X-08/22 | 应有关键轮实际引用缺失/冲突、原证据仅hash或普通缓存丢失 | 不标正常普通精简、不用新值补全；实际缺证及非完整可用性，原独立保护不由读取改变。 |
| ST-53-T06 · V-12/13/15/18 | BT固定历史数据及原已证结果、Shadow原LIVE栅栏、REAL结束合法清理/未证清理 | 三用途时间/身份及实际留存真实；清理须有证，不扩大例外、不从后取数据补旧事实。 |
| ST-53-T07 · V-04/05/19 | 原轮COMMITTED、后续接纳/成交/经济未知、候选ID部分不可证 | 原轮结局与详情/后序分别表达，不填未知为空，不从原轮成功认实际交易。 |
| ST-53-T08 · V-18/19 / X-22 | 错scope/原roundId、读清理竞争、大详情/资源限、刷新 | 准确归属、可靠一致或明确不可取，原大详情不静默截断，不做业务写/出站/补轮。 |

---

<a id="st-54"></a>
## ST-54 查询原关键事件详情

**GET `/history/events/{eventId}`** — 查询原实际关键业务行为及自身必要依据。普通无候选轮发生真实关键行为也可以有独立事件；不要求存在完整key_round。

### 请求 / 响应

eventId为原稳定Id；核原(scope,symbol,eventId)、subject/actual kind及原实际revision。KeyEventDetail复用[原事件表][key-event]与[原必要留存](#retention-contract)：

| 字段/分量 | 内容 |
| --- | --- |
| scope,symbol,eventId,subject,kind | 原实际事件身份、准确实际运行/份额/计划/原操作等对象、原事件类别，不从显示颜色生成业务类型。 |
| businessAt, observedAt? / actual time basis | 原实际发生或可靠确认时点，必要原观察/接收/保存证据依实际已有内容，不填虚构精确时点或从事件序推真实因果。 |
| revision,basis,reason? | 原业务变化及实际前后状态、必要精确数值/配置/观察/经济或授权证据、实际影响/解除依据；原值为权威历史，不是当前状态。 |
| roundRef?,operationRef?,actualRefs | 原准确相关轮/逻辑键、原操作、share/plan/trigger/snapshot及必要实际事实引用。无完整轮时标明实际详情可用性，仍可读取事件自身充分证据。 |
| availability/reasons（适用） | 实际自身证据、相关详情可用性及必要读取原因；引用缺证不猜原事件失败/已解除责任。 |

<a id="event-detail"></a>
### 处理及实际关键行为边界

事件由原合法业务路径可靠保存，本GET不产生事件。实际H激活/必要冻结及解除/有证一次转换取[ST-40](TAKE-PROFIT.md#freeze-recovery)/[ST-41](TAKE-PROFIT.md#conversion-receipt)原依据；止损计划建立/实质变化/有效trigger及实际必要失效取[STOP-LOSS](STOP-LOSS.md#round-commit)及原H01/H02证据；控制/应用/恢复及实际重要限制、未知责任建立/实变/解除取原可靠操作或事件，原回执独立。普通H提高、持续相同UNKNOWN或普通未满足条件不造逐轮事件；事件实际种类由已有业务事实决定，不因打印开关创建/删除事件。必要当前状态仍由S01～07权威保存。

1. 核准确原归属及稳定eventId、实际事件状态/修订、原必要basis及真实相关身份；按原可靠事件及自身必要依据返回。事件可有原RoundKey/roundRef但无完整轮（例如激活或止损触发而无Candidate）；无需生成新的roundId或补写整轮。确实有完整轮且实际同scope关联可信才给ST-53入口；无完整轮时如实不可取，不因此抹掉事件。
2. 原操作关联只在实际有证时提供ST-24或相应owner公开入口；同操作多事件按原实际变化保存，不以时间/名称合并不同责任。原Candidate、订单建立、取消、实际Fill、费项及经济应用分别按原真实身份、时间及阶段展示；Strategy事件引用不是交易事实权威。原订单/经济仍可能未知，不能把控制或触发事件当已成交/已释放。
3. 原后续更正、冻结解除、计划失效、旧实际H不兼容均显示为真实新事实/原因或适用原修订，不覆盖原历史峰值/触发依据；保留实际阶段和引用。旧历史可诊断，但不显示当前有效true，当前状态读ST-18/19。只有实际事件自身可证内容返回，不为补足旧普通观察重放/计算。
4. 已可靠结束REAL、原事件引用被安全清理、源删及其他用途终态按共用留存；事件自身可读与整轮/其他owner详情是否仍可取得独立。若实际必要事件依据未证，明确范围及可用性，不伪造空basis或误称R07允许删必要证据。不得因为只为显示就提前删除未清原引用或补建历史记录。

**异常及数据：** 原key_event及真实相关可靠引用只读；有权范围内404/实际可用性、未知及读取限制沿共用合同。无新事件、数据库写、SSE发布、外部获取或恢复。页面根据真实kind/阶段文字、原时点/修订展示及可用详情链接，不以颜色表示盈亏/许可；ST-56～59打印分类另编。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-54-T01 · V-04/10/19 / X-08/30 | 原H首次激活、无Candidate且无完整关键轮 | 事件自身真实原观察/激活/依据可读，原轮详情未留存如实，不强制保存/补算整轮。 |
| ST-54-T02 · V-07/10 / X-04/30 | 原冻结/兼容转换/解除及真实H历史值，后来basis不兼容 | 真实原前后依据/回执及当前性分开，不把旧H显示为当前可信、不在GET转换或清锁。 |
| ST-54-T03 · V-09/10/19 | 止损计划/触发但无Candidate、H02保留/失效、原取消未知 | 保存及读取原真实事件/引用，原触发非订单或许可；不补旧触发或猜原责任结束。 |
| ST-54-T04 · V-01/09/18 | 实际应用/控制/恢复操作及同原操作多个关键变化、同时间异身份、未知结局 | 按原实际事件/操作引用，不合并责任或猜成功，准确时点/修订及可读回执。 |
| ST-54-T05 · V-04/19 / X-08/22 | 普通H提高、重复UNKNOWN、重要限制建立/实变/解除；开关打印 | 只实际必要关键事件，普通不造历史，打印开关不改变业务留存。 |
| ST-54-T06 · V-05/07/18/19 | 候选、订单、Fill/fee、经济待核原关联，其他owner不可读或原引用缺证 | 区分真实阶段及owner，已证部分/未知真实表达，不复制订单/损益账本或填0。 |
| ST-54-T07 · V-18/19 / X-22 | 错scope/eventId、原安全清理/未证、无完整轮与事件basis损坏、GET/SSE | 准确归属/缺证区分，实际自身依据仍可独立读；不虚造清理/原结果，不触发补轮/修复/写。 |

---

<a id="st-55"></a>
## ST-55 查询原候选历史

**GET `/candidates/{candidateId}`** — 复用[EVALUATION ST-50 readCandidate](EVALUATION.md#candidate-read)，返回原可靠不可变CandidateView；不等readEligibleCandidates或recheckStrategyBasis，不提供浏览器执行复核/接纳/重放接口。

### 请求 / 响应

candidateId为原Id，核准确(scope,candidateId)、固定symbol、round_id及原subject/kind、原可靠完整轮。响应复用[原CandidateView](EVALUATION.md#round-result)、[原六项Java](EVALUATION.md#evaluation-api-contract)及[candidate表][candidate]：

| 内容 | 实际依据 |
| --- | --- |
| scope,symbol,candidateId,roundKey/roundId,subject,kind | 原可靠建议身份，BUY_SLOT只能BUY，EXIT只能FIXED/TRAILING/STOP_LOSS（接管依据不是独立CANCEL候选）。 |
| snapshotOrFixedRef, actual basis及量价/条件 | 原实际固定配置/算法版本、原决策价格/完整经济及共同保护、指标/机会结果引用、退出阈值、H/plan/trigger及同share实际接管依据（按适用）；同轮共用依据引用ST-53，不复制整个原轮或改写原建议。 |
| expiry, control/actual revisions | REAL/Shadow原下一计划点前及必要原实际代次、BT原固定历史位置/阶段；实际时效/绑定等只保原真实依据，不用当前墙钟改BT历史或延长旧候选。 |
| 原提交/历史可用性 | 原完整可靠提交及原证据、可证详情/相关引用；有证当前失效原因可分开只读展示并标实际读取时点，不能将其当当前许可。 |

<a id="candidate-history"></a>
### 处理及页面

1. 直接复用原readCandidate，核已有原可靠原子集合及准确候选关联；未知原提交、临时建议、孤立行/通知或缺必要依据不能声称原完整候选可用。实际已证原历史即使到期、未接纳、拒绝或无订单也照读；原实际新资格须ST-50及Trading独立保护，不由历史读取评估或恢复。
2. 原候选内容不因后来的策略、经济更正、控制/方向、H02保留或订单变化而改写。实际当前资格的查询/复核是后端原合法执行入口（不在本REST运行重核/六机会计算）；页面可按已有真实期限/状态说明已证到期/限制，不凭显示钟、历史资料或缺证显示“可立即执行”。H02有效触发可跨轮但旧候选不延期，已可靠取消操作、T-ACCEPT及原订单责任仍沿自身原身份处理。
3. 页面以实际阶段区分“候选已生成”“原请求已接纳”“已发送”“订单已受理”“实际Fill”“经济已核清”。后几项取Trading/Portfolio/Account或模拟owner实际公开查询，带准确原身份/时点及修订，非Strategy的consumed/ordered/filled字段；未找到订单不推未发/未受理，实际部分成交/费用及经济不凭候选预测值展示为已实现。止损接管候选不显示已撤或止损已成交。
4. 不重复原轮全文，按真实roundId关联ST-53；原候选及原轮必要依据不能因过期/拒绝/未成单或临时显示淘汰被删除；原可靠REAL结束清理按独立条件，其他用途历史保持。原引用/读取未知按共用原因，不补原建议、生成替代候选、改量价或重领Claim/Permit。

**数据及异常：** 只读原候选、同scope原关键轮及可靠必要依据，使用S07已有查询能力；无新增Java公开方法、第二候选历史服务、消费状态副本或永久查询回执。404/未知/清理/资源受限沿[共用可用性](#history-availability)。原候选恢复、唯一接纳、实际发送及N1/N2/N3仍归原P03/P04，不在历史接口实现。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 必须结果 / 禁止 |
| --- | --- | --- |
| ST-55-T01 · V-04/19 / X-08 | BUY/FIXED/TRAILING/STOP_LOSS原候选，含接管、多个候选共一轮 | 准确原身份/subject/kind/真实依据，同轮引用，不造CANCEL候选或复制全文。 |
| ST-55-T02 · V-04/05/19 / X-03/08 | 原候选过期、拒绝、未成单、实际原订单结束、策略切换 | 真实不可变历史仍可读（保留范围内）；不延期、恢复资格、覆盖原固定内容。 |
| ST-55-T03 · V-04/05/19 / X-01/03/08 | 原COMMIT未知、临时候选/孤立行、缺关键轮/真实原basis | 未证不报完整可靠候选，不为读取修原事务/回填或重做候选。 |
| ST-55-T04 · V-05/09/10 / X-03/04 | H02有效触发与过期Candidate、接管取消未决、T-ACCEPT/发送结局未知 | 历史非许可，原触发/取消/请求责任独立；不以查无订单判未发/释放或再发。 |
| ST-55-T05 · V-07/18/19 | 原预测收益、真实Fill/fee/经济待核、已证部分成交、未知其他owner状态 | 独立真实阶段/经济只读，不以预测利润为实际盈利，不复制消费/成交账本。 |
| ST-55-T06 · V-12/13/15/18 | BT历史位置、Shadow重启、REAL旧周期清理、错scope/裸ID | 真实用途与归属，BT不套墙钟TTL，已清理有证表达，不复活旧资格。 |
| ST-55-T07 · V-18/19 / X-22 | 普通GET/HEAD、打印/历史重挂、候选引用及读失败 | 业务写0、正式轮0、外部获取0、恢复/预占/发送0；只读原依据，不调用可执行机会复核。 |

---

<a id="verification"></a>
## S08-1 批次自检及未完成范围

ST-52～55四项功能完成，原四GET入口，复用原Strategy可靠三表、原S07查询及各owner实际事实；C类细化历史摘要对象族及原kind、稳定keyset排序/准确share关系、真实可用性与原轮结局分开、共用读取保护。未增加历史表、独立日志/审计服务、每轮映射/删除墓碑或持久化分页快照；没有新历史导出、重算、删除、控制或执行接口。ST-56～59打印/通知正文尚未编制，S08未整体收口，无新增A/B阻断。

| 原RW01 verify-strategy-history 3条详细场景 | 本批适用覆盖及后续责任 |
| --- | --- |
| 第1项 V-04/19 / X-08：打印开关、约200行整块/超大块、慢客户端、重启、BT无打印 | ST-52-T02/T10、ST-54-T05、ST-55-T07保真实历史与展示隔离；ST-56～59完整打印需求/缓存/事件处理与资源验收未编。 |
| 第2项 V-12/13/14/15/18：三用途scope、固定配置、BT检查点、Shadow栅栏及REAL旧路径 | ST-52-T01/T09、ST-53-T02/T06、ST-54-T07、ST-55-T06；S07原控制/提交/未知及P03/P04实际生命周期/隔离继续保持。 |
| 第3项 V-04/18/19 / X-08/22：GET各历史、POST打印登记/释放、SSE跨scope/gap及只读 | ST-52-T01～10、ST-53-T01～08、ST-54-T01～07、ST-55-T01～07；历史四GET已编，打印及SSE部分留ST-56～59，不提前关闭原联合验收。 |

原[历史验收][verify-history]3条已映射实际适用部分；[正式轮验收][verify-round]五条及应用/控制/买入/止盈/止损各原验收继续保留，本批只读不重新定义各算法/原子写。Human接受三项非阻断编制注意事项：①历史真实性与必要证据、原责任不随展示释放；②同scope共享临时打印、独立需求/整块/字节/全程序总资源，ST-56～58待编；③SSE原范围/epoch/游标/缺口及执行隔离，ST-59待编。保持原约200行窗口、全进程关键临时事件约8MiB、每连接≤128条且≤256KiB待验初值及全程序总量、REAL/Shadow默认关、Backtest打印文本/缓存/专属通知0；不提前定义打印接口或增加需求平台。原独立普通诊断及安全日志保留。

原R07 NOTE-01～04及全部技术待验、R01～R10、S02/S03 A-01、S03-A01-NOTE-01～03、S04/S05/S06/S07原注意事项、R08/R09 NOTE-01～04、B-01～05/N1/N2/N3、V/X、52 NOTE、69详细场景、F02-N01～05、F05-N04/N07/N08、P02-PRE-N01～06、Market D类、P03 H进一步简化专项及[原工程待验][notes]完整保留。特别保真实scope及完整原证据/引用、SQL分页/并发读取及实际修订、真实原子写及恢复/封闭、跨owner经济/事实、BT检查点与Shadow栅栏、历史清理/复现冲突、实际总资源/存储/备份/回测性能、打印及SSE丢失隔离。静态算例/规则夹具不等实际Java/PG/浏览器/SSE/经济/模拟测试，全部功能验收NOT_EXECUTED。

下一批仅获明确授权后编制ST-56～59及S08整体收口，保本批四GET及实际验收。不自动启动S08-2、S09、Codex、正式迁移、P03/P04或代码开发，不回写其他文件。

[返回功能目录](#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[r07]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r07
[r01]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r01
[r10]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/05-PENDING.md#r10
[history]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#history
[history-api]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/modules/STRATEGY.md#api-strategy-history
[http]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#http-contract
[security]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#security
[sse]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#sse-contract
[resources]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#resources
[lifecycle]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#real-lifecycle
[retention]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/02-SYSTEM.md#retention
[data]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#data-semantics
[key-round]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-key-round
[key-event]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-key-event
[candidate]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/03-DATABASE.md#table-strategy-candidate
[verify-history]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-history
[verify-round]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#verify-strategy-round
[notes]: https://github.com/ddqqbb/qsp/blob/201a8e8773e10e83506f9b994025412e6e71b888/docs/V4.0/04-DEVELOPMENT.md#open-items
