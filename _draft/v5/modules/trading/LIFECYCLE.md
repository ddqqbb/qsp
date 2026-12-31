# Trading｜实盘准入、创建和首次启动

[功能目录](README.md#functions) · [查看实盘资格与当前动作](#admission) · [为创建或首次启动准备依据](#prepare) · [确认创建实盘周期](#create) · [首次启动实盘判断](#start)

[当前周期](../portfolio/LIFECYCLE.md#cycles) · [初始资本](../portfolio/CAPITAL.md#initial) · [原操作查询](QUERY.md#original) · [进入结束](ENDING.md#entry)

从首页选交易对，先看实盘资格。**创建固定本人授权和策略应用，首次启动才开始按计划判断。** 两次分别预览和确认，创建请求不能携带启动指令。本人提交首次启动前应已决定是否允许自动买卖。

<a id="admission"></a>

## TR-27　查看实盘资格与当前动作

GET `T0/real/{symbol}/admission` 走[实盘协议](README.md#real)。交易对取路径规范值，账户、环境和实际权限由后端确定。`readRealAdmission(accountDomain,symbol)` 在同一短只读截面取 Portfolio 的 `REAL_ACTIVE` 资格和原周期、Strategy 控制摘要、Trading 创建及结束的原操作、可能影响和缺项。读取不会抢占资格、激活密钥、取余额或创建周期。

`RealAdmission={symbol,admissionRevision?,state,cycleId?,lifecycleRevision?,control?,operationRefs,availableActions,restrictions,readAtUs,coverage,missing,reasons}`。账户来源由服务端核准，不接收账户选择。已绑定而当前未激活仍能按本地读取权查已有状态。没有真实身份或无法证明空闲不返回可执行的空闲资格。

| 状态 | 页面动作 | 约束 |
| --- | --- | --- |
| FREE | 新建周期，缺准备列具体原因 | 核唯一资格和必要前序。再次空闲仍有新修订 |
| CREATED | 查创建回执、资金、应用，调整允许的方向与策略，首次启动或进入结束 | 资金已归本周期，无正式轮。不能再建或修改初始授权 |
| STARTED | 按[控制](../strategy/CONTROL.md#control)分别显示运行、暂停、方向、待恢复和限制 | 暂停、关闭买入、待恢复均占资格。查看历史另走[历史](../portfolio/RESULTS.md#history) |
| ENDING | 查[原结束进度](ENDING.md#review)、阻断及自动交接结果 | 不恢复、不启动、不新建，不自动撤单 |
| UNKNOWN | 查原操作、待核原因和有据部分 | 资格、成员或原结果不明不能按空位办理。没有周期号也能查本人原创建 |

返回可办理动作仅供展示。资格可用与交易实际可执行分开。旧周期已结束或存在独立遗留不单独禁止新建，仍须逐项核共享资金、可能发单和实际限制。按准确交易对读取已有活动周期，不以历史列表第一行代替。

<a id="verify-admission"></a>

**验收**

同一账户两个窗口，一方已创建，另一方即使列表还未刷新也不能再建。同一币种旧历史在前，当前为空时显示当前资格和可查历史。断线后只见空表、来源失证、原操作未清均不能主动创建。GET 不做私有读取。

<a id="prepare"></a>

## TR-28　为创建或首次启动准备依据

POST `T0/real/{symbol}/prepare` 用于本人确要创建或首次启动、而已有证据不足的场景。按[操作协议](README.md#real)传 `action=PREPARE_REAL`、原操作及预期资格修订。`payload={purpose,requiredParts,cycleId?,proposal?}`。这里 `purpose=CREATE / START` 仅指准备目的，运行用途恒为 REAL。CREATE 绑定拟建输入和交易对，START 绑定当前 CREATED 周期及原创建，不接受两套目标。服务端核必要范围，禁止客户端指定原始私有端点、账户或读取预算。

`prepareRealBasis` 先核现有本地资格及可排除条件，明确需要的账户、资产、权限、原订单影响与行情能力。只由 Trading 经 [Account 取证](../account/SOURCE.md#jobs)及 [Market 需求](../market/SOURCE.md#demand)补实际缺项。市场工作按原授权继续，Account 复用相容有效证据或进程内在途。普通耗用不跨进程恢复，超出部分另核许可。无缺项不为打开页面重复获取。

- 核已固定账户、当前有效激活和适用权限。实际余额和锁量从请求发起到使用的最坏年龄严格不足 5 秒。确需的费率和静态规则严格不足 300 秒，真实来源先变即失效。不能为创建预取未来每单的执行报价。
- 余额过期仅在本动作已有明确许可、范围和期限内至多核验一次，可复用同域、同激活且仍有效的创建或其他余额。新证据真实影响变化须重看。核验不重置等待或延长原确认。
- 返回 `OperationView.data` 的 `purpose,workRefs,requestedParts,coveredParts,missing,asOfUs,restrictions` 及适用等待原因。`workRefs` 只列适用 Market 工作，无则空。Account 临时需求不返回、不作跨进程恢复依据。以本次原操作查实际效果、在途和缺口。需求已受理、资料已到齐和当前能否执行分别表达。按原键查进展，拒绝或失败不造资格、周期、预占或启动计划。

<a id="verify-prepare"></a>

**验收**

用户仅打开表单和预览，私有读取为零。创建前余额发起后第 4 秒返回，第 5 秒使用不可用。两窗口需求能合并时不重复取数。准备时别人已占位，旧结果不能用于另一周期。停用后准备不启动新的私有调用。

<a id="create"></a>

## TR-29　确认创建实盘周期

### 新建表单与明确授权

| [T0 入口](README.md#real) | 请求 | 返回 |
| --- | --- | --- |
| POST `T0/real/{symbol}/create/preview` | `symbol,expectedRevision,proposal`，预期值指所见空闲资格 | `CreatePreview`，仅本地试算，不建快照或业务行 |
| POST `T0/real/{symbol}/create` | `action=CREATE_REAL,objectRef=symbol,payload={proposal}`，带原资格、预览及本人确认 | `OperationView`。可靠成功给 `cycleId,createdAtUs,admissionRevision,initialEquity,applicationRef,capitalEffects,restrictions,lifecycle=CREATED` |

`proposal={strategyId,sourceRevision,initialUsdt,buyBudget,capacity,principalLossPct,intervalUs?}`。取本币[已保存策略](../strategy/APPLICATION.md#fix)，核版本、整份内容及算法支持。X、B、N、金额止损、初始权益及本金亏损阈值 T 按 [PF-04](../portfolio/CAPITAL.md#initial)。本金亏损百分数本人必填，0 < 值 ≤ 100，无默认关闭。间隔只在省略时用 15,000,000 微秒，明确填写须可精确表示为合法正整微秒。空串、零、负数、超界或截位拒绝。

`previewCreate` 返回共同预览和 `admissionRevision,accountLabel,symbol,proposal,source,applicationBasis,capitalBefore,capitalAfter,proposedE0,control,dependencies,risks`。本人能看到授权本金、每次预算、最多同时管理的买入笔数、真实上限、其他用途保护、本金亏损阈值和触线仅放弃本次买入的规则、间隔、初始双开及待启动后果。展示真实缺口和数据时点。由 Portfolio 的 `evaluateInitialCapital` 先证明能够授予 X，不要求备齐 B×N。未确认不得占位或改变源。

### 一次创建事务

1. `confirmCreate` 先查[原操作](QUERY.md#original)。只对新意图核会话、预览及来源唯一性，门外准备完整成员和证据。[同一连接](../../03-DATABASE.md#atomic)内按[锁序](../../03-DATABASE.md#locks)取实盘共同门、原键、`lockRealCycleScope`、拟建策略控制，再经 [`verifyAccountEvidence`](../account/SOURCE.md#real-evidence) 核绑定、权限及所有必要来源。
2. Trading 核实际请求、未明发撤、挂单、外单、独立遗留和待交影响。Portfolio 以 `lockRealCycleCapital` 保护公共、运行及独立资产，按[实际可授权量](../portfolio/README.md#eligibility)复核资本。末端核真实源、应用和期初根。等待后新读实际成员与修订。原确认的资本或应用影响改变，退出重看。
3. Strategy [initializeRealRuntime](../strategy/CONTROL.md#real-lifecycle) 固定新应用、默认双开、间隔与未启动前态。Portfolio [commitRealCreate](../portfolio/LIFECYCLE.md#lifecycle) 同时写原资格、待启动、X 的转属和唯一初始根。Trading 写本人原意图、双方效果、实际创建时间及回执。任一必要部分失败整次不成立。仅在该次创建固定 `initial_admission_revision`。期初应用沿运行唯一根查，首启计划沿周期和原首启查。双方原据足以独立核实时不强制另写 Portfolio 参与记录。首次策略应用修订为 1。Strategy 的普通参与仅在[原结果完整承接](../../database/STRATEGY.md#operation)时免写重复行，不能免去运行头、独立快照及必要责任。
4. 可靠提交后按实际应用登记行情需求。后续准备失败显示限制，不逆转已成授权。关闭页面、不启动或重启均不退还本金。待启动可在允许范围换策及调方向，不产生正式轮、交易候选、人工发撤、预占或止盈峰值。不能追加、提取、改预算、改容量、改本金亏损阈值或重设间隔。无需继续时走结束。

<a id="verify-create"></a>

**验收**

X=1,000、B=400、N=5，其他条件具备时允许创建，实际再买仍逐次核现金和名额。金额止损 400 不合法。源先改版，原预览不能确认。创建先成，后来删除源不影响已固定内容。最后一项写入失败不能留下孤立资格或扣款。未获周期号先查原操作，不二次授权。

<a id="start"></a>

## TR-30　首次启动实盘判断

| [TR 入口](README.md#real) | 请求与返回 |
| --- | --- |
| POST `TR/start/preview` | `symbol,scope,expectedRevision`，核原创建及当前资格。`previewFirstStart` 返回应用、实际方向、本金亏损阈值、原 E0、间隔、未清、必要能力、可启动条件和启动后仍受限事项 |
| POST `TR/start` | `action=FIRST_START,objectRef=cycleId,payload={admissionRevision,controlGeneration,applicationRevision}`，带生命周期预期修订及确认。结果给 `firstStartedAtUs,intervalUs,scheduleRevision,control,nextPointUs?,waitingFor,restrictions` |

本人确认前查看原账户、交易对、策略版本、已授权本金、买卖开关、本金亏损阈值及当前限制。提示成功后无需等待浏览器响应即可开始后台判断。仅准确 CREATED、原创建全部成立、旧启动和进入结束均无未决、无旧计划或迟到执行时可办理。

- 按准确运行及应用修订取唯一当前快照，核交易对、固定内容、方向、账户、权限、资金归属、固定 X 与 T、原 E0、合法行情路径、时钟、真实出口和[实盘启用条件](../../04-DEVELOPMENT.md#real-gate)。不重新选最新源。路径可用但个别指标样本不足可标等待，依赖未齐不能据此买入。方向关闭、资本和容量限制独立生效。启动不预先授予买入许可，每次买入重核当时权益。
- `confirmFirstStart` 按创建相同保护顺序重核当前对象和确认。Portfolio 的 `markFirstStarted` 与 Strategy 的 `startRealRuntime` 用同一受保护实际时刻 A。Strategy 按当次本人首启保存 `recovery_basis` 中的 `activation_id`，控制与执行代次另核。Trading 在同一事务保存结果，可靠提交和相应保护生效后才开放。不得重分 X、重设初始权益或擅自开回方向。双关不能规避启动条件。锚点只记首次可靠生效的实际时刻，按原微秒间隔推计划。恢复核所选周期的当次激活，不改锚点。
- 首点 A，后续按[正式轮](../strategy/ROUND.md#schedule)推进。首段错过不补。关买、关卖或双关仍保允许的正式观察。暂停、换策和恢复用[原控制](../strategy/CONTROL.md#resume)，不新建第二个时间表。停用、[换钥](../account/README.md#activate)或重启后，重新激活原账户，核原责任，由本人逐周期恢复。仅关闭页面或同进程短断未停用且连续性可证时，不另增逐周期确认。旧响应只能证明原事实。
- 方向关闭不会关闭主判断，重开不复活旧触发。暂停后先核原轮再换策，换入仍暂停。旧仓保原绑定、锁、可信追踪与适用止损。恢复只走原计划下一个合法点。原库回退、执行排他或身份失证按[严重故障](../../system/RECOVERY.md#fault)立即停全部实盘发撤，不能借强制结束或删除消除。
- 提交未知按原创建、首启操作、双方时点、计划、控制及实际发布核对。原进入结束先成则禁止再启动。首启先成则旧的未启动结束确认不能沿用。

<a id="verify-start"></a>

**验收**

创建两天后双关首启，以真实首启时刻定计划，双关保持。两个窗口同时启动只有一个有效锚点。首启已成而响应迟到不按响应重算。重启时待启动不变，已暂停仍暂停，结束中不恢复交易。未启动直接结束不伪造运行时长。10:00:10 首启、间隔 15 秒，10:00:25 前轮未清，10:00:26 才清，则最早 10:00:40 再判。
