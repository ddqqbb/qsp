# Backtest / TASK — 固定任务、独立子运行及持久排队

> 原V4正式开发设计已获Human验收 `HUMAN_PASS`，正式迁移已收口；R12变更已获Human验收HUMAN_PASS（见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)）；全部工程 `NOT_EXECUTED`。实际授权、固定验收基线及原历史证据见[WORKFLOW](../../06-WORKFLOW.md#checkpoint)。 原已确认规则、安全、留存、接口及技术待验保持。

Backtest只有任务/子运行、数据集、历史槽和编排权威。Market、Strategy、Trading、Portfolio分别是行情、策略、订单事实、经济权威；任务不是资金池。无真实账户、私有API、真实发撤、Claim/Permit、发送H、REAL门或BNB。单任务单交易对，策略源统一同symbol库；不建BACKTEST专用源或应用快照，不提供网格/自动优化/基准/滚动/任务内重试/持久草稿、跨币种比较或自动晋升。

<a id="functions"></a>
## 功能目录

API前缀 /api/backtest/{symbol}，下列均相对此前缀。

| 功能 | Method / 路径或调用 |
| --- | --- |
| [BT-10 准备并读取固定模拟规则](#bt-10) | POST /task-rules/prepare；GET /task-rules/works/{workId} |
| [BT-11 任务预览](#bt-11) | POST /tasks/preview |
| [BT-12 确认任务及可靠排队](#bt-12) | POST /tasks |
| [BT-13 查询任务列表](#bt-13) | GET /tasks |
| [BT-14 查询任务及子运行](#bt-14) | GET /tasks/{taskId} |
| [BT-15 查询原任务操作结果](#bt-15) | GET /task-operations/{operationId} |

<a id="common"></a>
### 共用约定

复用[DATASET共同合同](DATASET.md#common)、[SYSTEM HTTP](../../02-SYSTEM.md#http-contract)、[安全](../../02-SYSTEM.md#security)；symbol显式准确，所有taskId/runId必须核原归属，子运行scope=(BACKTEST,businessRunId)，父taskId绝非运行ID。非运行任务及规则准备不造scope。所有命令用原OperationView、operationId及真实预期修订，原操作同键同内容先返回可靠原效果，异内容409。GET/HEAD及POST只读预览不触发下载、初始化、历史推进、核查写、交易或恢复。结构400、会话401/403、对象不可取404、冲突409、明确业务拒绝422、真实暂限429/503，未知202/RESULT_UNKNOWN按原合同，不能凭404/超时认定未成。精确十进制/整数/UTC微秒及半开区间沿SYSTEM/DATABASE；UI每资源一个GET在途，有限退避、无新增SSE，关页/退出登录不取消可靠后台任务。

<a id="fixed-task"></a>
### 固定任务及子运行对象

| 逻辑对象 | 必要字段/语义 |
| --- | --- |
| TaskIdentity | taskId、symbol/baseAsset/USDT、createOperationId、可靠createdAt、稳定queueOrder、revision；不同任务独立身份，不按名称复用。 |
| TaskFixedBasis | datasetId、实际contentIdentity/manifest及格式来源修订、固定范围[from,to)、原实际数据证据、初始USDT X、B、target、drawdownLimit、明确rb/rs、完整ModelBasis（规则/费用单位/模拟及程序版本）、原公共schedule、15m框架、原确认及实际条件身份。公共内容只保存一份，不是共享可变资金。 |
| RunFixedBasis | taskId、独立不可复用businessRunId、ordinal、准确symbol、原源ID/name/revision、实际完整不可变FixedConfig/formatVersion/algorithmVersions、公共条件引用及实际内容身份；不以源当前值、快照或单hash代实际配置。 |
| RunHead | 独立阶段QUEUED / ACTIVE / CLOSING / TERMINAL，初始化结局、实际限制/未解知识（含WAITING_CHECK）、一次执行身份、控制代次及必要实际位置/进度、活动引用、原结束/结果及revision；原阶段与实际未知分开，不凭一个RUNNING推权限。 |
| TaskHead | 可靠取消整批意图及原回执、禁止新领取边界、子运行实际聚合状态；列表可派生QUEUED/RUNNING/CANCELLING/FINISHED等展示，不作为第二运行/资格权威。全部子项可靠终结才结束，结果分量可为完整、部分失败、取消、受损/待核，未终结不填成功。 |

正常新条件：X与B均正无损USDT，不要求X≥B×target、不自动缩B；target正整数最小1（[J09 A-01](../../modules/portfolio/POSITION.md#j09-a01-capacity)）。按[PF-19及J09 A-03](../../modules/portfolio/RISK.md#j09-a03-drawdown)实际P04适用固定风险条件，本人必填总NAV回撤阈值0%＜d≤100%，一次精确转比例，不默认/禁用或增运行中编辑/恢复。费率各必填0～5%且0明示零费假设，缺值不补0/0.1%。schedule固定anchor=正式from、intervalUs正且无损可表示（新任务默认15000000），计划点from+nI<to，实际计划/版本保存；此为既有固定计划的C类具体组织，不增用户相位选项、不强制整15m起点，interval不因慢机改变。from/to为合法完整1s区间内整秒微秒边界，选择非整15m桶可合法；正式起点不预热。实际支持区间、大小、位宽和资源依真实能力明确限制，不预设60天、币种数或任务总量上限。策略勾选1～N个同symbol合法已保存源ID，每ID一次、保实际确认次序；单份/多份同一入口。原V3批准及最新[R10 Backtest](../../01-INDEX.md#joint-backtest)、[R03](../../01-INDEX.md#joint-control)、[R07](../../01-INDEX.md#joint-history)、[R08](../../01-INDEX.md#joint-source-config)优先于旧用途/全量历史规则。

---

<a id="bt-10"></a>
## BT-10 准备并读取固定模拟规则

**POST /task-rules/prepare → RuleWorkView；GET /task-rules/works/{workId}?demandId=... → RuleWorkView**

在数据集/策略配置页面明确准备本次测试的公共规则假设；已有可证适用规则直接显示，无需重复获取。POST带原临时requestId、symbol（路径）、必要sourcePolicyRevision及可选原已证工作身份；实际服务端Backtest消费上下文及有限预算，非运行scope。浏览器不提交URL、权重、真实费率、任意规则值或私有账户。GET只读原工作及规则候选，不隐式准备、重试或延长。有限明确重试须沿原工作/真实限制；临时键丢失不证明未发，不换键盲重试；用户新明确准备仍核原限制。关页可释放实际临时需求（有限工作终止/有界寿命按MK-11/12），不影响已确认任务或其他消费者。

RuleWorkView复用PrepareView状态/实际工作范围知识、修订、Reason/notBefore；本用途是准确symbol规则元数据而非K线区间，不造虚假Range/粒度。完整结果带SimulationRuleBasis：symbol/baseAsset/USDT、合法Spot及LIMIT IOC/GTC能力、原真实规则字段与适用条件、tick/step、量价范围/min/max名义金额及实际适用filters、基础资产/USDT费用记账单位、可核精度/来源映射、实际原响应内容/来源版本/核验时点/能力、规则身份/修订、模型兼容性及限制。源无历史真实规则时明确标“本次固定测试假设”，不声称还原历史交易所规则。仅固定有证本模型可执行条件；动态filter所需实际参考/窗口必须可由原固定历史合法输入获得，缺证/模型不支持不得忽略filter或编造平均价/市场规则。费用单位由实际规则/精度的有证适用映射提供，不能直接用LOT step、价格tick或默认小数位；买扣基础资产、卖扣USDT的模拟费率本人单独配置。

页面先显示实际固定规则摘要、来源时间及假设标签；不足则明确“准备测试条件”动作。预览只使用已准备或可证仍适用的固定实际内容，不发起网络；确认前原依赖实际改变/不再适用需重新预览。固定成功后的任务永远用原规则/程序版本，后续市场规则更新、重启或源暂不可用不改历史模型。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-10-T01 | 无REAL/Key，明确准备同symbol规则 | 只公开有证源、共享预算，实际规则/精度可读，标固定假设。 |
| BT-10-T02 | 源限制、未证单位/动态filter、缺合法订单类型 | 准确WAITING/受限，缺证不默认、不能确认依赖任务。 |
| BT-10-T03 | GET/预览、重复requestId及错symbol | 只读或同原键、异内容冲突；不隐式取源或跨币种。 |
| BT-10-T04 | 预览后适用规则变，任务确认后再变化 | 前者重预览，后者保持原固定版本；无真实费率/私有调用。 |

<a id="market-rules-candidate"></a>
## Market公开固定规则接缝

真实公开规则准备及原结果读取以[MarketInputApi](../market/INPUT.md#input-api)和[MK-12附属规则主定义](../market/SOURCE.md#simulation-rules)为准，不反向依赖Backtest、不新增真实账户或私有费率。

<a id="bt-11"></a>
## BT-11 任务预览

**POST /tasks/preview → TaskPreview**。直接填写/选择，预览无持久任务、源档案、运行、资金、引用或获取。

请求字段：datasetId/contentIdentity及expectedBodyRevision、range、strategySelections:[{strategyId,expectedSourceRevision}]（非空去重）、initialUsdt/budget/targetCapacity/drawdownPercent、buyFeePercent/sellFeePercent、intervalUs?（仅新任务缺省15s）、ruleWorkRef或仍可验证已准备的实际RuleBasisRef、可选原设置来源taskId/runId（仅说明/差异，不授权使用旧源或旧run）。不收客户端fixedConfig/模型可信标志、任意anchor、估值/余额、订单条件覆盖、任务调度优先级。

处理：
1. 校验准确symbol及原选择、合法数值域/时间/模型/版本，沿BT-06读实际固定正文/覆盖及所需字段；元数据改名非内容变化，预览只读实际证据/必要本地校验，不获取持久排队引用或新文件。检查原数据实际可用性、格式、无前置预热和非整桶首根限制；真实样本不足非技术失败，关键模型/过滤条件缺证拒可确认。
2. 使用原StrategyConfigApi.readConfig/validate逐准确原ID读/校验合法已保存同symbol源、实际配置/格式/组件版本；不得用前端草稿/最新同名源替代。结合原实际规则候选及可证来源版本组成完整固定ModelBasis（[TR-14](../../modules/trading/SIMULATION.md#tr-14)）、程序及量化/排序版本。实际计划anchor=from，interval精确核溢出；计算计划点数=ceil((to-from)/I)、秒数=(to-from)/1000000，每子运行相同固定区间；任务规模估计只作资源说明，不能保证实际耗时或省略合法点。初始资金各X非任务总钱包，展示N及合计N×X仅虚拟规模。
3. 返回previewRef或等价可验证完整依据（短寿命有界，不建持久草稿）、规范化TaskFixedBasis、所有实际FixedConfig预览及源版本、每子运行选择/限制、样本及首桶说明、数据集实际覆盖/可用性、实际模型/费用/规则假设、估计位置/计划点/规模、原设置变化、eligible/reasons/有效期。准确结构/必要事实不全不得eligible=true；策略本来合法UNKNOWN不阻确认。页面展示全部策略/公共条件后本人一次明确确认。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-11-T01 | 1或N合法源、同symbol READY固定数据、非整桶起点 | 同入口、显示各配置及公共条件、无预热和实际限制；无任务/本金写。 |
| BT-11-T02 | 缺费率、0费、target=0、阈值缺/0/>100、B大于X | 费0明示、非法拒、B>X不是自动缩B或要求全容量覆盖。 |
| BT-11-T03 | 数据缺行/损坏/字段不适用、仅首样本不足 | 前者依赖限制，后者合法起步；不补历史、延后起点或填0。 |
| BT-11-T04 | 源改删/错symbol/未保存参数/旧不兼容组件、规则不证 | 精确拒或重准备，不换源/默认假设，不隐式准备。 |
| BT-11-T05 | 计划微秒/边界、巨大区间/资源、重复预览 | 精确计划/合理有界估计，不缩区间或持久排队/预占。 |

---

<a id="bt-12"></a>
## BT-12 确认任务及可靠排队

**POST /tasks → OperationView + TaskCreateReceipt**。请求operationId、完整原TaskPreview规范内容及previewRef、本人明确确认；确认时重核实际源/数据/规则/版本及必要影响，变化重新预览。回执={taskId,symbol,固定basisRef及实际内容身份,子运行数量及准确稳定runId/ordinal集合（响应可有界首批及任务详情链接）,queueOrder,revision}；APPLIED仅可靠登记成功，不代表子运行已初始化、已执行或有成绩。

同一短RC事务：
- 原operation排他及真实空键保护；先核同原可靠结果，未知不新建。取得全程序原历史槽/队列稳定资源（仅短期队列登记排序，不领取执行槽），依稳定顺序核拟task/子运行身份无既有责任、准确dataset头及活动引用成员、真实固定内容/原bodyRevision及实际完整性依据。文件校验/页面确认/规则取得在门外；无证完整性或删除封闭先生效则拒，不能持DB锁等文件门。实际规则及程序兼容依据为不可变实际值，不从后来头默取不同内容。
- 在末端原源配置排他下按稳定源ID顺序调用[ST-17](../../modules/strategy/APPLICATION.md#st-17) StrategyConfigApi.fixSavedConfig(symbol,id,expectedRevision)，取得准确完整FixedConfig；重核预览实际内容/版本，任一改删/失配整体不成立。此方法无独立提交、无快照；保实际选源次序独立于锁顺序。
- 保存一个任务及原公共条件、各独立子运行稳定ID/ordinal及各自完整固定配置、每子运行BT-06准确自有持久排队引用（datasetId+contentIdentity+consumerRef，固定实际范围）、可靠登记序、初始QUEUED、初始化尚未发生的实际知识、原操作回执。任务、所有子项、引用及回执同事务成立，任何必要写失败整体不成立；不先存半个任务，不建P本金、S runtime、T订单/预占；不占用历史槽。登记规模若超过真实可支持短事务/资源则明确拒或本人缩选重新预览，不能暗截子项或分成半确认任务。
- 可靠提交后有界共享后台从原QUEUED扫描领取（EXECUTION BT-16），通知丢失不新建队列任务。源后改删不改原内容；可靠登记与实际执行/终态独立。未知取得原排他并在旧事务结束后新RC核整个原集合，不凭部分行/空列表断言未成。已证提交不重复排队；未证不得初始化或执行。
- 稳定FIFO以可靠登记序queueOrder（在原共享短资源内分配，不用墙钟漂移作先后）及ordinal为顺序，同task内按原确认次序；跨task/跨symbol共享原槽。取消先生效禁止原后续领取，不为回避等待改序/越未知槽。无手动优先级、抢占或全局任务页。进程重启按BT-20先核原终态和领取/初始化结果；仅可靠未开始且旧尝试封闭的排队项继续，已开始而未可靠结束的子项进入失败终结，不再领取同run。原已可靠取消范围不再领取。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-12-T01 | 多源确认、随后源修改/删除 | 同事务固定各全文/版本/身份及引用，排队/领取不读最新，不建快照。 |
| BT-12-T02 | 任一源或规则/正文变化、删除竞争 | 精确重核/整体拒，删除先封不能引用；登记先成真实引用阻删。 |
| BT-12-T03 | 多子项写失败/原COMMIT未知/重复原键 | 完整集合或无效果，未知保原责任，原键复用，不半任务/双引用。 |
| BT-12-T04 | 多币种任务并发登记、槽正被占用 | 可可靠排队且稳定序，登记不占槽、不披露他币种任务。 |
| BT-12-T05 | 取消排队子项，尚未初始化 | 原始QUEUED可终结而不造本金/runtime/订单，见BT-19。 |
| BT-12-T06 | 超真实资源或客户端伪原配置/资格 | 不暗截、错scope拒；仅ST-17真实同事务固定及原确认。 |

---

<a id="bt-13"></a>
## BT-13 查询任务列表

**GET /tasks → Page<TaskSummary>**。filter可选状态/创建时段（实际UTC半开）及datasetId（核同symbol），默认近创建任务，limit默认/上限100，cursor绑定实际过滤及稳定(queueOrder,taskId)降序。动态keyset，单页准确，不保证跨页固定。TaskSummary={taskId,symbol,固定数据集原显示名/身份与输入可用性知识,固定range/公共条件摘要,已登记子项数,各可靠状态计数/实际缺证,当前任务阶段/取消意图,实际进度摘要,createdAt,revision,reasons}。聚合由原BT子运行头有界等价读取或同可靠写维护实际计数；未知不填0，不能由计数单独授权结束/释放。等待全程序资源仅显示本任务等待原因，不给其他symbol名称、ID、进度/操作或全局队列。无轮询触发执行、无打印、无自动恢复；仅符合R12及现行共同删除安全条件的完整任务可独立进入[BT-26/27](RESULT.md#bt-26)，列表读取不触发删除。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-13-T01 | 多symbol排队及部分终结/未知 | 仅本symbol，准确可靠状态与未知，不冒称全成功。 |
| BT-13-T02 | 变化中的分页、旧cursor、错dataset归属 | 单页准确、游标核范围；不泄露他币种。 |
| BT-13-T03 | GET重挂/资源限制、关页 | 无业务写或历史槽动作，保最后可信显示。 |

---

历史正文实际可用性按[共同删除合同](../../02-SYSTEM.md#simulation-history-deletion)：RETAINED仍按原真实结果；DELETING不提供半份完整结果；DELETED通常排除历史列表/比较成员，直接旧ID准确不可取及原墓碑知识。原本人操作可靠回执独立可查，不据历史缺失判断原未成或复活。

<a id="bt-14"></a>
## BT-14 查询任务及子运行

**GET /tasks/{taskId} → TaskDetail**。query cursor/limit只用于子项page，默认/上限100，按原ordinal/runId，游标绑定taskId及真实读条件。TaskDetail={原TaskFixedBasis实际固定条件及原确认/来源/版本、原数据集身份及当前可用性知识、TaskHead/取消原回执及真实聚合、Page<RunSummary>,reasons/readAt}。RunSummary包含准确scope/symbol、原sourceId/name/revision/FixedConfig身份（全文见BT-22结果详情）、ordinal、初始化结局、可靠执行阶段/等待原因、原可信历史位置和已证完成范围、当前实际未完阶段摘要及按固定条件派生的下一计划点（只在实际活动且有证时给）、进度/限制、原终态及结果引用（仅实际成立）。进度可用已完成历史区间长度/原总长度及已完成计划点/总点数分别表示，不以最大秒/CPU时间/线程退出或单ACK冒称完成；未知标待核。排队未初始化无经济值而非0余额，用户可选整批或准确子项取消，实际准入由BT-19重新确认。

GET不读取/校验全部数据文件、调用Market取规则、领取槽、初始化、继续历史或计算结果。用户查看单子项时由BT-22及原P/S/T已有详情组合，错误保持原scope/条件/真实原因。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-14-T01 | 排队/活动/待核/取消/终态混合 | 可靠各阶段、实际引用和进度，不虚构本金或可执行状态。 |
| BT-14-T02 | 同任务多页、原子项终态变化、裸runId/他symbol | 确切父子关系和有界读取，不从父ID访问P/T/S。 |
| BT-14-T03 | 输入已删/源改删/当前规则变 | 显示原固定条件及实际限制，不用当前覆盖历史。 |
| BT-14-T04 | GET/浏览器关闭、原提交未知 | 只读，不触发恢复/取消、假完成或新增许可。 |

---

<a id="bt-15"></a>
## BT-15 查询原任务操作结果

**GET /task-operations/{operationId} → OperationView**。kind必填CREATE_TASK / CANCEL_TASK / CANCEL_RUN / DELETE_TASK，symbol路径；taskId条件（CREATE尚未可靠登记可空），CANCEL_RUN另必有原runId，DELETE_TASK必有taskId且不接受选定runId，已知原目标必须精确核一致。已删目标仍按原墓碑核归属；原可靠CREATE/CANCEL及删除回执不因正文删除失效，附当前视图如实表达DELETING/DELETED。返回原登记/取消实际已知阶段、终态/影响及准确回执（若有），可附独立当前Task/RunSummary，不改原历史。取消可靠登记PENDING与最终全部目标可靠终结APPLIED分开；整批保实际各原子项结果，不能以一子项成功报整批成功。统一终结的实际结果知识与经济完整性分开。原写未知按SYSTEM原排他、新RC、实际旧路径封闭及完整原效果；普通GET只读，不核查写。原同键同内容可靠复用，不因会话重配、404、响应丢失或后续状态变化换键/新任务/新取消。

| 用例 | 输入/操作 | 预期及禁止 |
| --- | --- | --- |
| BT-15-T01 | 创建ACK丢失、取消进行中及已终结、失败经济未知 | 原操作准确知识与当前状态分开，不把取消登记当全部终结。 |
| BT-15-T02 | 锁前查无、原事务待核、同键异内容 | 普通GET无写；原命令沿新RC及真实封闭，不凭404/超时重做。 |
| BT-15-T03 | 错kind/symbol/目标、关闭页面/重配会话 | 精确拒或原合法只读，不恢复任何执行资格。 |

---

历史正文实际可用性按[共同删除合同](../../02-SYSTEM.md#simulation-history-deletion)：RETAINED仍按原真实结果；DELETING不提供半份完整结果；DELETED通常排除历史列表/比较成员，直接旧ID准确不可取及原墓碑知识。原本人操作可靠回执独立可查，不据历史缺失判断原未成或复活。

<a id="task-data"></a>
## 数据与事务、保留责任

唯一[DATABASE](../../03-DATABASE.md#backtest-data)定义[task](../../03-DATABASE.md#table-backtest-task)、[run](../../03-DATABASE.md#table-backtest-run)、[operation](../../03-DATABASE.md#table-backtest-operation)及[实际原子集合](../../03-DATABASE.md#p04-atomic-sets)。实际锁序：原operation/业务原键→（适用）BT全程序槽短排他→task/run稳定资源→dataset真实引用头→S runtime/control→T原事实→P资本→S源及其他末端原资源。DATASET原文件门在DB外，任何持DB锁不得等待文件门；不需要的资源不取；任务确认仅短槽序/任务/数据集/源，不持P/T/REAL门。BT-12明确同事务所有子项及引用；原取消意图、实际执行、终态/释放在EXECUTION，查询只读。原全部验收及技术待验保持：V-01/12/13/14/17/18/19、X-09～14/17/23、F03-N01～06、F05-N07/08、P02-PRE-N06、原B/N/SEC。P04-A01方案A已HUMAN_CONFIRMED；可靠终态不自动删除，实际整体历史删除按[共同安全合同](../../02-SYSTEM.md#simulation-history-deletion)及相应RESULT功能。原必要保留责任及独立对象不变。全部工程NOT_EXECUTED。
