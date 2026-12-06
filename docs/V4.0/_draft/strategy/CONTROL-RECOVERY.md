# Strategy｜J08-5 A-01 恢复流程专项临时增补

> DOCS_ONLY。Human已确认J08-5 A-01方案A及四文件白名单，父基线 [7809738e](https://github.com/ddqqbb/qsp/commit/7809738ee775d722f2f467eb5abbe93d923fab38)。仅定向承接持续混用解除所必需的ST-21/22实际接缝；原正式[CONTROL.md](../../modules/strategy/CONTROL.md)完整正文、43验收及P02 HUMAN_PASS保持。本稿与原合同按A-01准确差量结合使用，正式迁移须另获授权；不产生第二套控制/恢复主定义或R11。原未变行为、原接口、原验收及独立保护继承，新增联合验收在[AC-10](../account/RECONCILIATION.md#ac-10)，全部NOT_EXECUTED。

<a id="st-21-22-mixing-recovery"></a>

## 原ST-21/22定向增补：准确持续混用解除

### 1. A-01及原入口

原POST /control/resume-preview、POST /control/resume、StrategyControlApi原方法及原OperationView、ControlView与原operation查询保持。用户已START且RUNNING、无普通恢复门但存在实际持续混用原因时，允许为准确运行准备原恢复预览并明确确认混用解除，无需先暂停；四项原条件必须齐备。此时仅混用原因解除，不改变主控制、买卖方向、固定计划、普通恢复门、控制/执行代次（无实际控制改变不推进）、原轮、H/触发、经济/订单、NAV锁存、身份隔离、灾后禁写或其他未解保护。原ST-21“RUNNING且不需恢复”及ST-22同值NO_CHANGE原行为保持于无实际混用解除请求或无真实效果的情形；准确A-01效果是原恢复命令的明确独立效果，不能用NO_CHANGE清原因，也不把混用设为普通重启门、暂停或全局用户开关。

| 原实际状态/选择 | 本专项准确效果 |
| --- | --- |
| RUNNING且无普通恢复门，存在实际可解除混用原因 | 原预览显示准确原因及范围、四条件和保持项；本人明确确认后，仅实际该运行混用解除。 |
| 原PAUSED或普通recoveryRequired | 原ST-21/22普通恢复语义与前提不变；如同次另明确确认准确混用效果且两套实际前提分别成立，按同一可靠事务分别表达原普通恢复效果及混用解除；不能由混用效果自动清原门或改变模式。仅普通恢复合法且混用未可解除时按原合同预览/确认普通恢复，混用原因继续。 |
| 待START/结束中/已结束、作用域或原前态未知 | 不借此启动/复活；J09原生命周期责任保持。 |
| 无准确原因、未证停止或必要核清、相关原模式/其他保护不允许、确认缺失 | 不解除。RUNNING无门且无实际恢复效果时，原合法NO_CHANGE不清任何限制；有待核如实显示，不能显示全绿。 |
| 客观禁写、灾后、身份隔离或真实基础不可信 | 原保护保留；普通resume不得解除客观禁写，实际发撤0。 |
| SHADOW/BACKTEST | 不调用REAL混用读写、不解析真实秘密或取REAL门；原用途恢复保持。 |

### 2. 原预览/确认依据及实际调用

ST-21仍只读。通过[PortfolioControlRecoveryApi.readMixingRecoveryBasis](../portfolio/CAPITAL.md#mixing-recovery-participation)取得P自有固定事实，不直接导入Account/Trading类型。复用原ResumePreview/ResumeEffects/previewBasis及原Reason/actualImpactSummary/keptRestrictions，增加实际逻辑分量：准确可解除原因身份、代次/修订及受影响scope/共享范围、停止/核清及必要证据引用和缺证、原实际影响、是否仅混用效果或独立原普通恢复效果、保持项。与原session/期限/预期控制代次/原计划/原前态及完整实际依赖一起绑定；不只存hash，不建永久预览表；普通没有混用的原调用不额外制造账户请求。若无可证解除条件不提供该效果确认，允许原独立普通恢复按原合同。页面明确显示实际原因/范围与残留限制，不承诺马上新买或全部恢复。

ST-22沿原请求operationId、expectedControlGeneration、previewBasis及原有效本人POST；实际选择/效果绑定在原受保护预览确认依据，禁止后台自动确认、调用者布尔值冒充本人授权。原同键同内容的可靠OperationView优先返回；异内容或scope冲突409。旧预览若实质原因/依赖/原控制/成员/期限变化，未生效请求须重新预览确认；不借同一预览确认后来的新混用代次。实际确认不自动新取网络证据。

<a id="mixing-control-transaction"></a>

### 3. 原共同事务中的实际参与

1. 门外固定准确实际影响及资源。REAL按[共同资源全序](../../02-SYSTEM.md#coordination)和[原控制事务](../../modules/strategy/CONTROL.md#control-transaction)取得REAL_WRITE_INTERLOCK→原operation排他→准确scope/control，核真实生命周期、本人确认及原控制/必要保护、原实际轮/旧路径及普通恢复（若明确选择）的独立前提；不把混用-only变成补轮或原门解除。
2. 在取得P资源之前调用P participateMixingRecovery，由P完成A前序锁核、P实际必要事实/经济及T可证影响核验、A准确解除；没有P足够证明则保限制，不反查Account/Trading私表。整个实际新RC同一事务，P/A内部结果暂定，S只拥有原控制/确认及原回执，A拥有原因及解除；不跨用户确认持锁，不异步在S成功后补A解除，不另开事务或倒序补锁。
3. 仅混用效果：S原控制及方向、原recoveryRequired与其它保护不动；保存原CONTROL_RESUME可靠回执及必要准确关键事件/实际效果引用（原合同要求的实质事件，不复制普通轮），A原解除和影响头同提交。若同次本人明确选择并独立具备原普通恢复条件，才按原ST-22产生原控制变化、必要代次/栅栏/事件和回执，混用效果不能代替它。若实际已选混用效果但最终必要条件变化，整次实际确认不能部分冒充成功，按原原子事务回滚并重预览；原本人可另外明确选择仍合法的普通恢复。
4. 原操作回执附准确已解除原因/范围及保留限制，可靠外层COMMIT及实际保护头发布后才报成功。未知保准确受影响限制，原S operation与A同事务分量证据共同核查，旧执行者封闭后新RC，不以查无当未生效；同键已成立返回历史原结果，不再次解除。S不直接删除A原因、重置风险/追踪、释放占用、调用真实发送或重领Claim。
5. 原正式轮/接纳/H继续沿实际原依据及P原影响/当前性、A/T各自保护；旧已失效候选/触发、Claim/Permit不得因解除复活。用户退出/页面刷新/SSE不调用确认；一次运行确认不为其他symbol/旧新周期授权。原后续新合法轮、控制、实际资金与交易完整合取保持。

联合验收见AC-10-T25～36；原[ST-21](../../modules/strategy/CONTROL.md#st-21)、[ST-22](../../modules/strategy/CONTROL.md#st-22)及全43用例逐字保持。实际P/A同库事务传播、真实共同门/原操作/会话/故障回读、ArchUnit依赖无环和P02定向迁移由后续授权及工程证据验证，不声称已通过。

---

<a id="st-18-control-summary"></a>

## J10-6 原ST-18兼容控制摘要读取（DOCS_ONLY）

原[ST-18](../../modules/strategy/CONTROL.md#st-18)/[ST-19](../../modules/strategy/CONTROL.md#st-19)、ST-21/22、ST-59、原正式CONTROL完整正文与43验收及P02 HUMAN_PASS保持；不新建ST编号、HTTP/SSE或Java公开方法。UX-04要求公共首页集中显示待恢复运行，P的[PF-46](../portfolio/QUERY.md#pf-46)只确定实际活动身份及生命周期，不拥有S恢复门。实际完整页P成员接缝见[P原窄展示读取](../portfolio/QUERY.md#real-control-display)，不把P HTTP视作后端Java。

| 现有ST-18 GET /state的兼容请求 | 实际响应/边界 |
| --- | --- |
| 省略view（原默认FULL）；可明确view=FULL | 原StrategyStateView、cursor?/limit?、控制、计划、进度、份额分页及实际通知游标保持；P实际成员经原公开只读展示用途核，不另造经济权威。 |
| view=CONTROL_SUMMARY | 仅已有可证准确REAL scope/symbol及有效本人会话（公共首页可从PF-46实际活动页进入）；不接cursor/limit或shareId；返回原identity、lifecycle、control?（原ControlView的mainControl、方向、恢复门、实际头、restrictions）、必要restrictions/readAt及真实适用streamCursor?。shares/schedule/progress及未请求的大分量省略，不返回假空/假NONE；不改变FULL原类型/语义。SHADOW/BACKTEST在本次不开放新摘要用途，P04按原实际模拟owner核定。 |

S先按原[REAL生命周期只读](LIFECYCLE.md#real-runtime-participation)核准确P scope/symbol及实际归属/生命周期，仅读取自身实际控制及恢复知识；SUMMARY不读取P份额集合、不扫描S份额、历史、计划进度或触发正式轮，不调用PF-33正式经济输入或PF-34应用准备。P/S独立实际头、时点及必要缺证保持，不能从P可靠已START推S RUNNING或从S恢复门推真实生命周期；UNKNOWN不是false，待START/ENDING/ENDED不展示可普通恢复，原START/结束操作及结果独立。S无法证明当前或P/S关系缺证返回实际部分/不可用与Reason，不造默认控制/方向。完整FULL与ST-19点读沿原实际P成员页/点、同页S批读和原安全/可用性；不为显示建立P→S反向依赖或第二状态权威。

公共首页仅对已展示的真实活动周期按准确运行身份调度摘要读，按资源键复用结果、一GET在途、5s/本人刷新/SSE补读共享预算，限制并发/总量；不为每行创建独立轮询或永久订阅，不要求跨窗口绝对物理唯一；未读取的页/摘要、缺证及读取失败明确未核，不将当前页当全账户已恢复。若实际订阅ST-59准确scope，仅用于已显示所需变化提示，公共首页不为所有运行开流、不登记ST-56打印需求；REST独立有界读取即可。进入对应固定交易对窗口后按原ST-21预览及ST-22本人确认，准确普通恢复与混用独立效果按[原专项](#st-21-22-mixing-recovery)，无全局/批量恢复、无自动点击或自动START。旧页或响应不得替代新周期，原后端实际准入与P/T/A真实限制独立。

本追加为C类兼容投影，非新安全状态、审批或业务权限。实际P有界投影、S/RR关系、原游标、真实浏览器共享读/会话/资源等D待验；联合验收见[PF-51](../portfolio/QUERY.md#pf-51)，原ST-18/19及全部P02验收不改，全部NOT_EXECUTED。
