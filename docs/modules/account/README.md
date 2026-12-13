# Account｜功能与接口目录

> 原V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；R12变更已获Human验收HUMAN_PASS（见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)）；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。 适用[共同设计](../../02-SYSTEM.md)及[唯一DATABASE](../../03-DATABASE.md)；J04 A-01方案B、J09 A-01及原历史兼容规则不因历史措辞重新开启。

<a id="functions"></a>

## 功能与HTTP/SSE目录

| 主定义 | 实际候选HTTP Method / URL 或内部/公开调用 | 主定义验收 |
| --- | --- | --- |
| [AC-01 原观察可靠保存及交付](SOURCE.md#ac-01) | readPending / readObservation / readImpact / acknowledge | 10（AC-01-T01～T10） |
| [AC-02 稳定身份及有限真实资格验证](SECURITY.md#ac-02) | AC-13内部有限验证 / publishCapabilityEvidence | 24（AC-02-T01～T24） |
| [AC-03 真实执行依据及受保护短期签名材料](SECURITY.md#ac-03) | readExecutionBasis / prepareSigningMaterial / verifyExecutionBasis | 32（AC-03-T01～T32） |
| [AC-04 真实来源能力、必要覆盖及原观察接入](SOURCE.md#ac-04) | 原真实来源/覆盖/观察接入 | 32（AC-04-T01～T32） |
| [AC-05 新外部获取公开入口及持久有界工作](SOURCE.md#ac-05) | requestAcquisition / readAcquisition | 38（AC-05-T01～T38） |
| [AC-08 内存凭据与认证解密安全](SECURITY.md#ac-08) | Account内部内存槽及准入 | 27（AC-08-T01～T02、T10～T20、T23～T26、T28～T31、T33～T38） |
| [AC-09 持久绑定与内存激活生命周期](SECURITY.md#ac-09) | AccountBindingApi及停用保护 | 38（AC-09-T01～T38） |
| [AC-11 分层恢复](RECOVERY.md#ac-11) | 独立真实保护、原未知及分层恢复 | 38（AC-11-T01～T38） |
| [AC-12 安全状态、准确身份及原本人操作结果](SECURITY.md#ac-12) | `GET /api/account/security`；`GET /api/account/security/operations/{operationId}` | 18（AC-12-T01～T18） |
| [AC-13 本人激活或更新密钥](SECURITY.md#ac-13) | `POST /api/account/security/activate` | 25（AC-13-T01～T03、T06～T08、T10～T16、T18～T29） |
| [AC-15 本人停用](SECURITY.md#ac-15) | `POST /api/account/security/disable` | 16（AC-15-T01～T16） |
| [AC-17 本人明确刷新实际资产](SOURCE.md#ac-17) | `POST /api/account/assets/refresh` | 20（AC-17-T01～T20） |
| [AC-18 查询准确原刷新结果](SOURCE.md#ac-18) | `GET /api/account/assets/refresh/operations/{operationId}` | 20（AC-18-T01～T20） |
| [AC-20 灾后Account真实证据及保护参与](RECOVERY.md#ac-20) | readAccountEvidence / verifyAccountEvidence（实际灾后用途） | 24（AC-20-T01～T24） |
| [AC-21 Account权威变化通知（SSE）](SOURCE.md#ac-21) | `GET /api/account/events`（SSE） | 22（AC-21-T01～T22） |
| [AC-22 可靠当前实际资产截面及窄证据核验](RECOVERY.md#ac-22) | AccountEvidenceApi；真实资产按需读取及最终核验 | 24（AC-22-T01～T24） |

同一路由原用途复用不重复计数，HEAD/共同会话配对入口、交易所来源端点、内部算法不计。方法、字段、准入、错误、原身份、状态、事务及验收以各功能原主定义为准。原各批历史计数/“后续”按最新实际主定义及[WORKFLOW](../../06-WORKFLOW.md#checkpoint)解释，不把已编制接缝视为未编制，也不宣称实际工程实现。

<a id="java-api"></a>

## 公开Java合同

| 现有公开组及主定义 | 实际公开方法（完整签名见主定义） |
| --- | --- |
| [AccountSourceDeliveryApi](SOURCE.md#ac-01)（6） | `readPending`；`readObservation`；`readImpact`；`acknowledge`；`requestAcquisition`；`readAcquisition` |
| [AccountExecutionApi](SECURITY.md#ac-03)（3） | `readExecutionBasis`；`prepareSigningMaterial`；`verifyExecutionBasis` |
| [AccountBindingApi](SECURITY.md#binding-change-api)（7） | `beginActivation`；`cancelActivation`；`prepareBindingChange`；`lockBindingChange`；`commitBindingChange`；`completeBindingPublication`；`readBindingChangeBasis` |
| [AccountEvidenceApi](RECOVERY.md#account-evidence-api)（5） | `readAccountEvidence`；`verifyAccountEvidence`；`readRealSourceCleanupBasis`；`lockRealSourceCleanup`；`commitRealSourceCleanup` |

源获取两方法见[AC-05](SOURCE.md#ac-05)，原绑定只读方法见[AC-12](SECURITY.md#ac-12)，实际资产证据、[必要来源清理](RECOVERY.md#real-source-cleanup)及[AC-20](RECOVERY.md#ac-20)实际灾后用途见RECOVERY。A无业务模块依赖，不反向调用P/T/S或读取其私表；不保留原全面比较、普通外部归属或混用接口。

<a id="common-contracts"></a>

## 共同边界

[SYSTEM](../../02-SYSTEM.md)、[DATABASE](../../03-DATABASE.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)为共同安全、资源、事务/全序、未知及待验的正式主定义；[联合导航](../../01-INDEX.md#joint-contract-navigation)仅定位实际owner。公共非运行OperationView不适用symbol/scope时省略，不造run；运行类真实symbol/scope必核。原状态/target/resultKnown及原规范内容、原操作回执保持；错误、真实未知、局部已知、合法删除、无适用事实及可信空独立。预览不取证、不写、不预占；本人确认绑定原身份、原修订/影响与实际期限。HTTP/SSE/ACK不授许可，不从显示舍入、JS Number、当前状态或查无反推原结果。P01/P02 HUMAN_PASS、R01～R10及全部继承责任保持，P04正式设计已获Human验收；P05设计阶段已获Human正式验收HUMAN_PASS，见[P05正式验收记录](../../06-WORKFLOW.md#p05-human-pass)，P06独立首审及P06-FIX见[WORKFLOW](../../06-WORKFLOW.md#p06-review-fix)，P06独立定点复核及覆盖收口已完成，P06 HUMAN_PASS、V4整体设计HUMAN_PASS，见[正式验收记录](../../06-WORKFLOW.md#p06-v4-human-pass)；实际工程另行授权。

<a id="pages"></a>

## 公共首页与固定交易对窗口（前端组合）

公共首页是既有Vue页面组织，不是Account后端聚合业务服务。Account仅拥有真实账户身份、当前实际资产及必要自身来源证据；P拥有实际归属、占用及缺口。前端分别调用各实际owner，以真实读边界、修订、证据及可用性组合，不把多个成功GET拼成全局原子事实。

| 首页区域 | 实际入口及必要显示 |
| --- | --- |
| 本机本人会话及安全 | 原SYSTEM精确同源配对、会话/退出/TTY码；无session只引导。AC-12真实绑定、当前内存激活、权限/证据、原结果独立；未激活显示激活，已激活显示更新与停用，解绑为次要入口且保TR-34实际影响确认。AC-13完整加密记录及密码输入，同一流程内必要真实身份/影响确认，秘密不回显、不保存；停用即时撤使用资格，重启须完整重新输入。浏览器关闭不影响有效槽。不以激活表示REAL启用。 |
| 公共资产、未分配、BNB | PF-05～07真实观察/实际归属/未分配/未知/原负担及可授权资格；公共BNB原量、可信现估值、简单低余额提示及各活动周期实际消耗/历史费值。提示只读不作交易许可。实际已知储备量为0明确“无BNB储备”；正量按纯显示工程初值0.01 BNB作低余额提示（0＜量＜0.01，等于阈值不标低，精确十进制）；真实未知/冲突不填0、不显示正常。该C类候选展示阈值不进入资金资格、支付能力、费用或后端风控，不新增持久配置/业务状态；实际显示以PF-07原lowBalanceHint的非许可含义，真实支付仍原owner。超真实响应预算显示部分/未核，不称全量；旧周期从原冻结摘要取费用，不新增跨周期报表、趋势或预计剩余时长。 |
| 实际资产、明确刷新及原结果 | PF-05/07显示最近可靠实际资产、受管归属、已证缺口、实际占用及未证范围；AC-17本人明确刷新实际资产、AC-18准确原刷新结果。普通GET/SSE/5秒显示不触发私有网读；不显示普通外部变化流水、人工变化确认、差异归属候选或全面核对进度。真实自身事实沿AC-01→TR-03→PF-02/03，ACK与经济应用独立，相关未证依赖受限。 |
| 活动周期及待恢复 | PF-46公共活动列表可多symbol，分列实际生命周期与独立控制；仅可见准确活动运行按[ST-18 CONTROL_SUMMARY](../strategy/CONTROL.md#st-18-control-summary)有界读取真实恢复门及控制摘要；未读/读取失败/未知不猜false，待START/ENDING不误作恢复。进入对应固定窗口依ST-21/22原预览与本人确认；不为每行开独立轮询/连接，不新增全局启动/批量恢复。 |
| 历史及遗留 | PF-46原HISTORY/冻结摘要、TR-31原当前遗留、TR-24/25显式核对及独立处理，明细清理/独立摘要删除沿TR-26/27。已ENDED不等无独立遗留资产/订单或公共责任；旧成绩不随晚事实或当前价格改写。 |

独立遗留页面：资产仅卖出、归还（无单独核查），订单按真实状态显示撤单、取消、核查、处理完成；适用ADJUST仅详情按有证条件及本人独立确认。原Account只提供必要真实来源/权限材料；T负责本人操作编排、P负责实际归属及经济，不建立反向模块依赖；见[TR-24/25](../trading/LEGACY.md)。
| 客观保护/灾后 | TR-36准确安装/数据身份、原因/证据、独立解除及原结果；无可信账户也可核合法安装范围。真实必要证据缺失继续客观禁写，真实发撤0；解除不自动清其他限制/风险或恢复运行。 |

<a id="workspace-entry"></a>

### 手动交易对入口

R10 A01/A02保持。本人提交基础资产代码，规范化为准确USDT Spot symbol；拒BNBUSDT策略、非USDT、合约、杠杆及非法格式；不做逐字符请求、全市场枚举、币种搜索、白名单、自动发现或持久币种平台。路由壳与实际合法身份独立；已证原身份/历史可按原用途使用。首次实际进入Market按[MK-02](../market/CHART.md#mk-02)显式有界准备及原MK-10/INPUT实际公开来源能力核准确Spot/base/quote及适用交易对证据（候选公开身份/规则证据须真实可证，只核本symbol，不凭K线或拼接字符串代身份）；真正REAL初始化/START另沿TR-18显式evidence和AC-02/03/05原许可。不在普通GET/HEAD/SSE、输入字符、策略库浏览或路由复用时登记需求或外部取证。纯策略配置不建持续行情/REAL需求；新symbol若无可用原证据如实未核，不允许依赖该身份的正向动作，不假造图表需求或借真实账户取证。本人实际进入Market正常使用可按原有限准备核必要公开证据，不另增交易对校验API；实际公开来源身份映射及无REAL情况下首次使用路径仍D待验，缺证保持限制。暂停/下架的原配置及历史按原合法用途管理，不自动删或换symbol。

公共首页可同时打开不同固定交易对的窗口/标签，正常同一交易对尽可能复用/激活，关闭可重新进入，不保证跨浏览器绝对物理唯一或新建复杂窗口锁。固定symbol窗口无其他币种详情/菜单/操作。Market/Strategy保持P02原正式页面；[Portfolio](../portfolio/README.md#pages)、[Trading](../trading/README.md#pages)按各自组织；[Backtest](../backtest/README.md#functions)和[Shadow](../shadow/README.md#functions)按各自正式独立责任，历史槽等待不泄漏其他任务名称/进度/控制。策略、行情与两类模拟不要求活动REAL或真实本金/密钥。共同前端采用类型化client、同源会话与准确资源键，后端原身份/操作原子性才是真实防重复，不依赖窗口唯一。公共页操作不传其他交易对实际业务给固定窗口再过滤。

### 公共只读与原结果

AC-12原安全/凭据/绑定操作域，AC-18原实际资产刷新操作域。TR-33/34虽由T编排，A原可靠回执仍由AC-12查。其余原域见[Trading操作导航](../trading/README.md#operation-routing)。无统一回执日志或聚合端点。AC-21按实际安装/账户域订阅，P/T公共流按实际合法范围订阅；待恢复摘要有界读取，不为所有运行开流。普通5s显示/SSE补读/本人显示重读共享预算/退避，同一资源一GET在途、隐藏详情按需；只有AC-17显式POST请求一次实际资产读取。原操作观察耗尽不续、不重发，显式只读原结果可查。显示恢复保独立保护及真实事实年龄，不把读取失败当来源断连。原会话、真实当前性、财务归属、控制及具体发撤许可分别核验。没有全局READY、全局批量启停、强制解除、自动转账或第二资金/控制权威。

<a id="verification"></a>

## 验收与联合导航

| 功能正文 | 功能 | 主定义验收 |
| --- | --- | --- |
| [RECOVERY](RECOVERY.md) | 3 | 86 |
| [SECURITY](SECURITY.md) | 7 | 180 |
| [SOURCE](SOURCE.md) | 6 | 142 |
| 合计 | 16 | 408 |

按实际当前主定义统计；AC-22新增24项实际证据验收，AC-06/07/10/19原136项在固定历史中保留，逐项退役及适用安全责任承接见[原验收处置](../../04-DEVELOPMENT.md#r13-2-acceptance-disposition)。真实身份/权限/必要来源覆盖、共享预算、实际资产证据、同库事务、秘密、独立恢复和灾后待工程证据；全部NOT_EXECUTED。

<a id="java-joint"></a>

## P03 联合公开接口统计（固定历史，不是R13-2现行统计）

| owner | 功能 | 验收 | 候选HTTP（含SSE） | Java公开组/方法 |
| --- | --- | --- | --- | --- |
| [Portfolio](../portfolio/README.md#functions) | 51 | 770 | 27（2） | 6 / 28 |
| [Trading](../trading/README.md#functions) | 37 | 865 | 41（2） | 1 / 7 |
| Account | 19 | 520 | 11（1） | 4 / 29 |
| Strategy P03必要附属接缝 | 不重复计功能 | 不重复计验收 | 0新增 | 1 / 10 |
| 合计 | 107 | 2155 | 79（5） | 12 / 74 |

R13-2 Account现行目录：16功能、408个主定义验收、7个HTTP/SSE（1 SSE）、4组21方法；全系统现行统计由[INDEX](../../01-INDEX.md#joint-contract-navigation)与DEVELOPMENT实际核算。历史P03统计不作为现行数量。

原P02 Market/Strategy 81功能、37HTTP含2 SSE、8组37公开方法及539验收独立保持，不重复计入P03。J10-6新增PF-51/TR-37/AC-21三功能67验收、五SSE；ST-18/19最小只读接缝不增ST号、HTTP、Java公开方法/组、表、服务或第二业务权威。前述P/T/A实际方法见各README主定义；Strategy P03的独立附属组见[原实际合同](../strategy/CONTROL.md#real-runtime-participation)：

| 原公开组 | 实际公开方法（原完整签名见主定义） |
| --- | --- |
| StrategyRealLifecycleApi（10） | lockRealLifecycleControl；initializeRealRuntime；startRealRuntime；sealRealRuntimeForEnd；readRealEndClosure；finalizeRealRuntimeEnd；readRealRuntimeCleanupBasis；lockRealRuntimeCleanupEvidence；commitRealRuntimeCleanup；readRealRecoveryClosure |

后续实际扩展：[原结束进入](../strategy/CONTROL.md#real-end-runtime-participation)、[安全清理](../strategy/CONTROL.md#real-runtime-cleanup)、[灾后只读](../strategy/CONTROL.md#real-recovery-closure)。原签名、调用方向及实际锁位置保持。共同安全、OperationView非运行字段及原结果域只在实际主定义处解释，不另立跨owner协议/聚合服务。

<a id="joint-closure"></a>

## P03 跨owner联合静态收口

以下原J01～J10链条按R13-2现行有效主定义定位；已退出业务及旧数量只作固定历史追溯，不恢复旧设计。各批静态自检不是独立Codex审核或真实工程验证。

| 纵向链 | 实际主定义与不变量 / 后续验收 |
| --- | --- |
| J01 原事实→原根→可靠应用 | [AC-01](SOURCE.md#ac-01)→[TR-01～04](../trading/FACTS.md#tr-01)→[PF-01～03](../portfolio/ECONOMICS.md#pf-01)。真实自身事实可靠保存及待交，T-MERGE同事务P影响，T-ECON原根目标差额，ACK只清准确运输分量。普通外部资产只当前证据，不造经济根、Fill或第二账本。实际PG未知、防重、迟到、N2及实际证据待验。 |
| J02 公共资本与独立经济 | [PF-05～10](../portfolio/CAPITAL.md#pf-05)、[PF-11～16](../portfolio/POSITION.md#pf-11)、[PF-17～19](../portfolio/RISK.md#pf-17)。公共实际可用及一次初始化、O=L+R−I+D同一责任并集、冻结B/容量、真实份额、独立NAV排除公共BNB、固定初始权益及非正/未知保护，J09 A-01/A-03原取值及权限保持；并发授权、真实精度/前序及迟到待验。 |
| J03/J04 完整经济与H/S | [PF-20～32](../portfolio/ECONOMICS.md#pf-20)、[J04实际H](../strategy/TAKE-PROFIT.md#st-41)、[P02止盈](../strategy/TAKE-PROFIT.md#economic-basis)、[止损](../strategy/STOP-LOSS.md#st-42)。完整B/C/Q/q及尾量、真实混合费/历史值、双成本/P最低情景、精确解、固定S/H01/H02，J04方案B真实阶段、PF-32方案A原订单保护。显示/舍入不回流；实际精度及真实来源待验。 |
| J05/J06 正式轮到真实唯一出口 | [PF-33～37](../portfolio/DECISION-INPUT.md#pf-33)、[PF-38](../portfolio/CAPITAL.md#pf-38)、[TR-05～12](../trading/EXECUTION.md#tr-05)、[ST-47～51](../strategy/EVALUATION.md#st-47)。同轮完整对象、轮初本金、原固定Candidate、原接纳原子预占、唯一Claim/不可重建Permit/H及后继、已证确定未用才释放。原共同锁序/旧执行者/未知守卫不减；J06-5-N02设计接缝AC-05已落实，真实工程仍开放。 |
| J07 R05及唯一模拟 | [TR-13](../trading/EXECUTION.md#tr-13)、[TR-14～17](../trading/SIMULATION.md#tr-14)。原止盈责任可靠解除后才发不重叠固定S；模拟原目标秒/原限价、全成或零成、费用/执行进度/旧路径和独立虚拟经济，REAL出口/秘密0。BT实际编排与统一终结、Shadow终止/恢复及各自历史删除见[Backtest](../backtest/README.md#functions)、[Shadow](../shadow/README.md#functions)，全部工程待验。 |
| J08 原安全及现行实际证据 | [AC-02/03](SECURITY.md#ac-02)、[AC-04/05](SOURCE.md#ac-04)、[AC-08/09](SECURITY.md#ac-08)、[AC-22](RECOVERY.md#ac-22)、[AC-11](RECOVERY.md#ac-11)、[普通恢复](../strategy/CONTROL.md#ordinary-recovery-boundary)。原稳定身份、秘密、必要R/C/G、共享预算、同库RR/新RC及完整实际依赖、未知和实际缺口保护；ACCOUNT_UNVERIFIED / CONTRACT_OPEN及CREDENTIAL_MEMORY_UNVERIFIED、真实能力/文件/OS/事务待验不关闭。 |
| J09 CREATE/START→END→E05→清理 | [PF-39～45](../portfolio/LIFECYCLE.md#pf-39)、[TR-18～22/26/27](../trading/LIFECYCLE.md#tr-18)、[TR-23～25](../trading/LEGACY.md#tr-23)、[S参与](../strategy/CONTROL.md#real-runtime-participation)。唯一活动键、独立START、单向结束/真实截止、不可变交还前摘要、可靠释放现金/独立遗留资产及订单、同一原占用和必要真实原行/应用迁属、原根已应用及后继不依赖旧专属详情、真实终态与安全保留后独立清理。E05-N04不关闭、不保证清空旧历史。 |
| J10 权威读/本人操作/灾后/展示 | [P功能](../portfolio/README.md#functions)、[T功能](../trading/README.md#functions)、[A功能](#functions)。准确稳定身份、实际可知范围及原结果；独立owner事实/外部边界与当前性不互证。真实灾后守卫先禁、实际证据闭包及发布独立；REST权威、SSE提示、原控制摘要、5s及全局资源。界面不隐式业务写/取证/恢复。 |
| 原共同安全及工程 | [SYSTEM](../../02-SYSTEM.md#security)、[开发验收](../../04-DEVELOPMENT.md)、[联合导航](../../01-INDEX.md#joint-contract-navigation)。真实Java/PG/FK/RR/RC/全序/发布未知、来源/权限/精度/OS/秘密/文件/恢复、会话/SSE/实时资源/备份均未执行；P01/P02原设计验收保持。 |

### 原决议及开放责任

| 原责任 | 实际承接及剩余边界 |
| --- | --- |
| R01/R03 | J09生命周期/结束及独立清理，原ST-18～24普通恢复，不新增全局控制。 |
| R02/R04/R06/R07 | 原P02 Market/Strategy正文及[联合入口](../strategy/README.md#verification)，P03实际输入/交付/保护/资源/查询，普通历史/打印不改；P04模拟及P05整体。 |
| R05/R09 | PF-26～32、J04、TR-13及原止盈/止损，实际全部适用情景、支付/filters、保护/精度待验。 |
| R08 | 原策略库/应用及固定快照，J09 CREATE固定、后续原应用、源删除及跨scope隔离；P04固定数据集和任务。 |
| R10 A～E | 真实账户/固定窗口及独立周期、公共资本/BNB/独立NAV、结束/E05，按实际链。R01～R10现行主定义与联合验收见[联合导航](../../01-INDEX.md#joint-contract-navigation)及[DEVELOPMENT](../../04-DEVELOPMENT.md#decision-verification)；P05设计阶段已获Human正式验收HUMAN_PASS，见[P05正式验收记录](../../06-WORKFLOW.md#p05-human-pass)，原PENDING已按获准条件移除，原有效责任及全部技术待验保持。 |
| UX-01～04/PERF-01～03/SEAM-01～07/OPT-01～09 | 原P02注意事项、J01～J10实际承接、三个README和原展示接缝；真实共享资源/批读/精确等价性、浏览器及事务待验。 |
| B-01～05、N1/N2/N3、V-01～20/X-01～31、SEC、E05/F05、原52NOTE/69场景/539验收及J00～J10全部前置/批次NOTE | 继承[WORKFLOW](../../06-WORKFLOW.md)、[DEVELOPMENT](../../04-DEVELOPMENT.md)、[联合导航](../../01-INDEX.md#joint-contract-navigation)、[Market](../market/README.md#verification)、[Strategy](../strategy/README.md#verification)及各实际主定义。不删原合同/验收、不关闭D；P04正式设计已获Human验收，P05联合验收见[DEVELOPMENT](../../04-DEVELOPMENT.md#p05-joint-verification)，实际技术及整体独立审核仍待。 |

<a id="joint-notes"></a>

### J10-6 / J10 / P03 开放责任

| 编号 | 保留至后续正式迁移/独立审核及工程阶段的实际责任 |
| --- | --- |
| J10-6-N01 | 真实同源页面、固定窗口与准确域、无绑定及新symbol公开身份核验、P04独立使用；ST-18 SUMMARY/FULL及P真实有界成员投影、ST-19点读、实际游标/读一致性/旧scope。禁止反向依赖、聚合业务权威或借展示放宽资格。 |
| J10-6-N02 | 五SSE实际发布/epoch/cursor/接缝、慢连接/漏通知/会话/全局资源，5s共预算/一GET在途/真实失败与原操作观察分离；MK-06关键根及ST-56～59打印保持；Java/PG/浏览器/性能D待验。 |
| J10-6-N03 | 实际接口、前端原结果域、导航、合法清理及继承的工程责任；真实来源、安全/读存/原保留与全部旧NOTE保持。 |
| J10-N01 | 原纵向权威查询/本人操作、真实事实、安全与经济/原结果、灾后、SSE实际实施及故障/资源待验；原E03业务已退役，实际适用安全责任按R13-2处置映射。 |
| J10-N02 | 正式目录/共同DTO/数据候选定向合入、独立审核、Human设计验收须另获授权；P01/P02原有效合同保护，P04/P05接续。 |
| P03-N01 | 原J01～J10跨owner完整事实/经济/执行/生命周期/安全不变量、原子事务/真实发布、实际来源/OS/秘密/资源及模拟隔离尚无工程证据。 |
| P03-N02 | P03临时稿自检不等正式迁移、Codex独立审核、P03 HUMAN_PASS或P04/P05完成；原V/X、69详细场景、52NOTE、539验收、R01～R10及全部技术待验保持；正式表字段/索引/FK/DDL及全系统联合覆盖按原阶段授权。 |

<a id="vx-coverage"></a>

### V/X 实际验收索引（P03固定历史；R13-2处置见DEVELOPMENT）

原V-01～20/X-01～31以DEVELOPMENT为主定义，以下按实际主定义验收首列提取，完整输入、预期及禁止结果仍在原功能正文，不以统计取代语义。原69详细场景（Market27/Strategy42）及539项验收不迁移或重写，52NOTE及原V/X全量保持；P02/P04/P05责任继续。

| 原ID | P/T/A实际验收行数 | 实际代表功能（各模块最多2个）；未完成范围 |
| --- | --- | --- |
| V-01 | 30 / 14 / 6 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[PF-40](../portfolio/LIFECYCLE.md#pf-40)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-10](../trading/EXECUTION.md#tr-10)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-02](SECURITY.md#ac-02) |
| V-02 | 7 / 10 / 0 | [PF-35](../portfolio/DECISION-INPUT.md#pf-35)、[PF-37](../portfolio/DECISION-INPUT.md#pf-37)、[TR-06](../trading/EXECUTION.md#tr-06)、[TR-07](../trading/EXECUTION.md#tr-07) |
| V-03 | 27 / 10 / 0 | [PF-08](../portfolio/CAPITAL.md#pf-08)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| V-04 | 54 / 65 / 1 | [PF-08](../portfolio/CAPITAL.md#pf-08)、[PF-38](../portfolio/CAPITAL.md#pf-38)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06)、[AC-21](SOURCE.md#ac-21) |
| V-05 | 102 / 279 / 127 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[PF-07](../portfolio/CAPITAL.md#pf-07)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-06 | 167 / 87 / 10 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-07 | 179 / 123 / 16 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[PF-07](../portfolio/CAPITAL.md#pf-07)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[TR-05](../trading/EXECUTION.md#tr-05)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-08 | 269 / 360 / 331 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-09 | 56 / 113 / 18 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07)、[AC-10](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-10) |
| V-10 | 184 / 80 / 0 | [PF-07](../portfolio/CAPITAL.md#pf-07)、[PF-10](../portfolio/CAPITAL.md#pf-10)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| V-11 | 166 / 28 / 46 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[TR-05](../trading/EXECUTION.md#tr-05)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-12 | 17 / 144 / 0 | [PF-10](../portfolio/CAPITAL.md#pf-10)、[PF-38](../portfolio/CAPITAL.md#pf-38)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| V-13 | 7 / 27 / 0 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-34](../portfolio/DECISION-INPUT.md#pf-34)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| V-14 | 0 / 21 / 1 | [TR-01](../trading/FACTS.md#tr-01)、[TR-14](../trading/SIMULATION.md#tr-14)、[AC-11](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-11) |
| V-15 | 8 / 53 / 9 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-34](../portfolio/DECISION-INPUT.md#pf-34)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06)、[AC-10](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-10)、[AC-11](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-11) |
| V-16 | 3 / 3 / 0 | [PF-40](../portfolio/LIFECYCLE.md#pf-40)、[PF-11](../portfolio/POSITION.md#pf-11)、[TR-14](../trading/SIMULATION.md#tr-14)、[TR-15](../trading/SIMULATION.md#tr-15) |
| V-17 | 198 / 272 / 24 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[TR-05](../trading/EXECUTION.md#tr-05)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-18 | 126 / 185 / 193 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-19 | 132 / 261 / 203 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| V-20 | 60 / 114 / 222 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-01 | 25 / 36 / 0 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| X-02 | 17 / 8 / 0 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-10](../trading/EXECUTION.md#tr-10) |
| X-03 | 82 / 291 / 125 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-04 | 25 / 74 / 0 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| X-05 | 4 / 27 / 14 | [PF-34](../portfolio/DECISION-INPUT.md#pf-34)、[PF-37](../portfolio/DECISION-INPUT.md#pf-37)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06)、[AC-10](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-10)、[AC-11](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-11) |
| X-06 | 12 / 11 / 0 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| X-07 | 7 / 33 / 0 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-35](../portfolio/DECISION-INPUT.md#pf-35)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06) |
| X-08 | 40 / 104 / 49 | [PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[PF-34](../portfolio/DECISION-INPUT.md#pf-34)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-19](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-19)、[AC-20](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-20) |
| X-09 | 0 / 0 / 0 | 本阶段无直接编号映射；保原DEVELOPMENT对应P02/P04/P05责任 |
| X-10 | 0 / 4 / 0 | [TR-19](../trading/LIFECYCLE.md#tr-19)、[TR-14](../trading/SIMULATION.md#tr-14) |
| X-11 | 0 / 26 / 0 | [TR-14](../trading/SIMULATION.md#tr-14)、[TR-15](../trading/SIMULATION.md#tr-15) |
| X-12 | 0 / 7 / 0 | [TR-17](../trading/SIMULATION.md#tr-17) |
| X-13 | 10 / 10 / 0 | [PF-40](../portfolio/LIFECYCLE.md#pf-40)、[PF-46](../portfolio/QUERY.md#pf-46)、[TR-18](../trading/LIFECYCLE.md#tr-18)、[TR-19](../trading/LIFECYCLE.md#tr-19) |
| X-14 | 0 / 11 / 0 | [TR-14](../trading/SIMULATION.md#tr-14)、[TR-15](../trading/SIMULATION.md#tr-15) |
| X-15 | 0 / 2 / 0 | [TR-17](../trading/SIMULATION.md#tr-17) |
| X-16 | 0 / 0 / 0 | 本阶段无直接编号映射；保原DEVELOPMENT对应P02/P04/P05责任 |
| X-17 | 0 / 51 / 0 | [TR-01](../trading/FACTS.md#tr-01)、[TR-29](../trading/QUERY.md#tr-29) |
| X-18 | 35 / 88 / 20 | [PF-37](../portfolio/DECISION-INPUT.md#pf-37)、[PF-50（历史）](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/portfolio/ECONOMICS.md#pf-50)、[TR-35（历史）](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/trading/EXECUTION.md#tr-35)、[TR-36](../trading/EXECUTION.md#tr-36)、[AC-10](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-10)、[AC-11](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-11) |
| X-19 | 0 / 5 / 0 | [TR-17](../trading/SIMULATION.md#tr-17) |
| X-20 | 0 / 0 / 0 | 本阶段无直接编号映射；保原DEVELOPMENT对应P02/P04/P05责任 |
| X-21 | 0 / 2 / 0 | [TR-17](../trading/SIMULATION.md#tr-17) |
| X-22 | 53 / 110 / 87 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-23 | 0 / 1 / 0 | [TR-17](../trading/SIMULATION.md#tr-17) |
| X-24 | 77 / 99 / 14 | [PF-07](../portfolio/CAPITAL.md#pf-07)、[PF-08](../portfolio/CAPITAL.md#pf-08)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[TR-05](../trading/EXECUTION.md#tr-05)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-25 | 140 / 171 / 233 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-26 | 23 / 36 / 38 | [PF-07](../portfolio/CAPITAL.md#pf-07)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-06](../trading/EXECUTION.md#tr-06)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-27 | 134 / 290 / 150 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-28 | 81 / 38 / 44 | [PF-05](../portfolio/CAPITAL.md#pf-05)、[PF-01](../portfolio/ECONOMICS.md#pf-01)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[TR-09](../trading/EXECUTION.md#tr-09)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |
| X-29 | 7 / 2 / 0 | [PF-24](../portfolio/ECONOMICS.md#pf-24)、[PF-41](../portfolio/LIFECYCLE.md#pf-41)、[TR-16](../trading/SIMULATION.md#tr-16)、[TR-17](../trading/SIMULATION.md#tr-17) |
| X-30 | 29 / 25 / 0 | [PF-38](../portfolio/CAPITAL.md#pf-38)、[PF-33](../portfolio/DECISION-INPUT.md#pf-33)、[TR-05](../trading/EXECUTION.md#tr-05)、[TR-07](../trading/EXECUTION.md#tr-07) |
| X-31 | 16 / 71 / 45 | [PF-10](../portfolio/CAPITAL.md#pf-10)、[PF-38](../portfolio/CAPITAL.md#pf-38)、[TR-33](../trading/ACCOUNT-BINDING.md#tr-33)、[TR-34](../trading/ACCOUNT-BINDING.md#tr-34)、[AC-06](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-06)、[AC-07](https://github.com/ddqqbb/qsp/blob/d544f6fa961fa77d11ba0f0e59c9daffb98da539/docs/modules/account/RECONCILIATION.md#ac-07) |

以上是实际首列直接映射，非去除未编号场景的覆盖结论；相同验收可映射多个ID，故各列行数不可相加作为验收总数。原P03临时稿联合编制完成后已另获Human授权完成正式迁移及独立审核，现行P03 HUMAN_PASS见[正式验收记录](../../06-WORKFLOW.md#p03-human-pass)；P04～P06设计验收已完成，全部工程继续NOT_EXECUTED。
