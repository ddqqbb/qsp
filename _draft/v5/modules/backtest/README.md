# Backtest｜独立历史回测

[功能目录](#functions) · [页面协议](#http) · [原结果](#receipt) · [数据分卷](../../database/BACKTEST.md#ownership) · [开发与验证](#delivery) · [全局索引](../../01-INDEX.md#backtest)

在交易对窗口先保存独立数据集。选一批策略、一次确认公共条件，每份策略领取时独立建立本金，分别判断和终结。仅正常到期按有据指标给成绩。全程序按可靠登记顺序一次执行一个历史子项。任务与原文件分别保留、分别清理。

**边界。** 本模块组织原获取、文件、队列、历史时钟、统计与任务终结。只经普通 Java 方法使用 Market 的公开值、Strategy 的配置与判断、Trading 的[模拟直接成交](../trading/SIMULATION.md#model)、Portfolio 的[虚拟资本](../portfolio/SIMULATION.md#initialize)。沿[允许依赖](../../02-SYSTEM.md#modules)执行。不调用 Shadow 或 Account，不经间接路径取密钥、私有余额、签名、真实发撤资格、公共资金或遗留。无真实账户也可用。

<a id="functions"></a>

## 功能目录

| 功能 | 查阅重点 | 验收 |
| --- | --- | --- |
| [BT-01 查看数据集](DATASET.md#list) | 区分保存结果与当前文件可用性 | [验收](DATASET.md#verify-list) |
| [BT-02 创建独立历史数据集](DATASET.md#create) | 按明确秒区间登记一次原获取 | [验收](DATASET.md#verify-create) |
| [BT-03 核验并发布完整数据集](DATASET.md#publish) | 分块落盘、完整清单及断电处理 | [验收](DATASET.md#verify-publish) |
| [BT-04 整理数据集名称和说明](DATASET.md#metadata) | 只变显示信息 | [验收](DATASET.md#verify-metadata) |
| [BT-05 取得固定历史输入](DATASET.md#access) | 一份任务引用、逐项读权与逐块检查 | [验收](DATASET.md#verify-access) |
| [BT-06 选择测试范围和策略](TASK.md#select) | 默认整段、固定顺序与共同设置 | [验收](TASK.md#verify-select) |
| [BT-07 确认并登记多策略任务](TASK.md#register) | 全批验证、任务引用与一次登记回执 | [验收](TASK.md#verify-register) |
| [BT-08 查看任务与子运行进度](TASK.md#progress) | 任务详情默认原序，同一入口可比较 | [验收](TASK.md#verify-progress) |
| [BT-09 领取并初始化子运行](TASK.md#claim) | 全程序一个历史槽、每项独立本金 | [验收](TASK.md#verify-claim) |
| [BT-10 取消单项或整批任务](TASK.md#cancel) | 登记意图与实际停止分开，取消无成绩 | [验收](TASK.md#verify-cancel) |
| [BT-11 推进历史时间](EXECUTION.md#clock) | 秒边界、计划点与允许输入 | [验收](EXECUTION.md#verify-clock) |
| [BT-12 完成历史位置与正式轮](EXECUTION.md#position) | 内存 EMA、直接结算与完整轮分段提交 | [验收](EXECUTION.md#verify-position) |
| [BT-13 处理资源让出与执行中断](EXECUTION.md#failure) | 同次执行和进程重启分别处理 | [验收](EXECUTION.md#verify-failure) |
| [BT-14 终结子运行](EXECUTION.md#finish) | 核真实封闭，区分正常出分与取消、失败 | [验收](EXECUTION.md#verify-finish) |
| [BT-15 查看单项成绩](RESULT.md#detail) | 判断结果可信范围与期末资产 | [验收](RESULT.md#verify-detail) |
| [BT-16 统计买入信号与实际买入](RESULT.md#buys) | 一轮一类、首成交去重 | [验收](RESULT.md#verify-buys) |
| [BT-17 统计卖出表现和剩余持仓](RESULT.md#sells) | 按原用途核净损益与剩余持仓 | [验收](RESULT.md#verify-sells) |
| [BT-18 比较同一任务的策略](RESULT.md#compare) | 在任务详情按有据指标精确排序后分页 | [验收](RESULT.md#verify-compare) |
| [BT-19 复用原测试设置](RESULT.md#reuse) | 独立预填并重新校验 | [验收](RESULT.md#verify-reuse) |
| [BT-20 删除完整回测任务](CLEANUP.md#task) | 全体核准后父子整行清除，保独立数据集及必要原回执 | [验收](CLEANUP.md#verify-task) |
| [BT-21 删除数据集正文](CLEANUP.md#body) | 保护实际读者及已独立保存的结果 | [验收](CLEANUP.md#verify-body) |

<a id="http"></a>

## 页面协议

`D` 表示 `/api/backtest/{symbol}/datasets`，`J` 表示 `/api/backtest/{symbol}/tasks`。`datasetId,taskId,runId` 分别定位原集、整批和原任务下的子运行。子项须属于路径任务。`scope={purpose:BACKTEST,businessRunId:runId}`，不能用任务号建立运行。固定段 `datasets,tasks,operations,preview,runs,result,reuse-settings,metadata,cancel,delete` 按完整路径优先。

- 路径仅规范交易对、合法域和不透明 UUID。拒绝二次解码、保留字冲突、跨币跨用途、错父项和正文与路径不符。找不到、过期或无权不改投。按[本机访问](../../02-SYSTEM.md#access)核 Host、精确来源、本人会话、窗口和对象权限，全部 POST 含预览按 JSON、防伪和字段约束处理。
- 按[无损协议](../../03-DATABASE.md#values)传整数、修订、精确金额及 UTC 微秒字符串。区间左闭右开，布尔严格取值。GET、HEAD 和预览仅读本地已知及必要依赖，不隐式外查、推进、修复或清理。预览可作有界只读核实，无永久业务效果。
- 复合读取用同一只读 REPEATABLE READ 截面或准确可核修订。`Page<T>` 的 `limit` 默认及上限 100、最少 1，`cursor` 绑定作用域、筛选、排序、读取修订及完整末键。失效 409 后重新定位。显示原业务时点、读取时间、覆盖及缺项。打开、恢复可见、本人刷新或操作后按需读取，一资源至多一笔在途。保留上次可信值及时间，旧响应不覆盖新值。不订阅回测流。无普通定时轮询。

**任务详情。** GET `J/{taskId}` 的 `readTask` 同时支持 [BT-08 进度](TASK.md#progress)和 [BT-18 比较](RESULT.md#compare)。同一修订中保各项原序，按选定指标全体排序再分页。展开[单项](RESULT.md#detail)和[复用设置](RESULT.md#reuse)各按原范围另读。
- [数据集名称与说明](DATASET.md#metadata)核可写状态及元数据修订，直接返回保存视图，无原操作号。失败按[页面读取](../../system/UPDATES.md#read)处理。

<a id="receipt"></a>

## 原结果

GET `/api/backtest/{symbol}/operations/{domain}/{operationId}`，`domain` 只取 DATASET 或 TASK，两域各按原键定位。DATASET 只查创建及正文删除，TASK 查登记、取消及整批删除。创建前即有原操作号，响应丢失无需先知道新对象 ID。

1. 命令含 `operationId,symbol,target={action,objectRef},payload`。创建指向本窗口的新集或所选原集上的新任务，取消、删除按原对象。确认任务用原正文修订，取消和整删用任务成员及影响修订，删正文核正文及引用修订。`expectedRevision` 对应主对象，其他原版本与目标集合绑定 `impactRef`。预览返回 `previewRef,expiresAtUs,impactRef,canConfirm,reasons[]` 及依据与实际影响，绑定会话、窗口、实际数据集、任务或创建目标、执行代次、完整范围和参数。确认带原字段及 `previewRef,confirmation={accepted:true,basisRef:previewRef}` 和必要接受项。后端重核真实影响，过期或实变重看。
2. 核读取权后先查原键、目标、规范内容与效果，同键同内容返回原结果或未决，异内容冲突。新意图才核当前准入，另核业务来源和修订。遵循[原结果](../../02-SYSTEM.md#operation)。`OperationView.data` 按功能列实际对象、`appliedParts[],pendingParts[],observedAt`。登记任务和执行完成分开，取消意图和实际停止分开。原结果与当前对象另读。
3. `APPLIED / NO_CHANGE / REJECTED` 对应 `resultKnown=true`，`PENDING / RESULT_UNKNOWN` 为 false。200 仍看实际状态，202 处理中或待核，409 冲突，422 明确不合格，429/503 仅给有据等待。按原域有界观察，断线、超时、404 和 5xx 不证明未成。重挂不重置期限。[核原提交](../../03-DATABASE.md#unknown)由后端在旧路径封住后执行，页面查询不触发恢复。

**原操作存放。** DATASET 域仅创建及删正文，TASK 域仅登记、取消及整删。`expectedRevision`、影响和必要确认并入 `command`，`target_key` 保准确创建前目标或原对象。按 `parts` 取已办、待核及清理分片，删除另核 `delete_plan` 和 `delete_phase`。`observed_at` 与操作修订仅随实际效果变化。普通整理、后台领取、段提交、成交及自然终结不新增本人命令，读原操作不得触发下载或修复。

TASK 整删与 DATASET 正文删除均按[本人继续删除](../../02-SYSTEM.md#continue-deletion)返回 `deletePhase?,operationRevision,canContinue`、已证及待核范围。原操作查询不要求任务行仍在。重启只核原结果，允许继续才在原清理位置显示按钮。本人点击后沿该域原删除 POST 携 `?intent=CONTINUE`、原操作号、原交易对、原目标及 `payload={operationRevision}`。无执行子项作用域，不换目标或重办原确认。任务核原成员及连续进度，文件独立核原计划、文件实际删除、目录同步及记账。

任务已删后，重放原创建只给登记效果及原成员，取消只给本次实际作用，删除只给本人确认与整批核准和删留结果，不提供逐项结局、成绩及配置。

<a id="delivery"></a>

## 开发与验证

任务详情的 Mock 和页面用同一份混合状态样例。下表按原序，金额与比值到显示时才舍入。当前全批未完，前 3 项均可比较。「—」表示没有正式成绩，笔数只列已证范围。

| 策略 | 状态 | 收益率 | 最大回撤 | 实买笔数 |
| --- | --- | ---: | ---: | ---: |
| A | 完成 | 18.36% | 8.20% | 126 |
| B | 完成 | 12.81% | 5.16% | 89 |
| C | 完成 | 0.00% | 0.00% | 0 |
| D | 取消 | — | — | 已证 23 |
| E | 失败 | — | — | 未知 |
| F | 执行中 | — | — | 已证 16 |

前端可先用同名数据集、部分损坏、混合终态、整删中断、文件删除后目录同步未证、末验回包丢失与精确同分样例走选区、整批确认、比较、复制和两种清理。后端沿文件发布与读者、槽与领取、原位置、比较、封闭顺序分别验收。按[回测集中增量审核](../../04-DEVELOPMENT.md#cases)复跑同一完整输入、程序、算法、规则、费用和计划，更换分块、队列、随机身份和速度，逐项对原序、时点、参考价、成交量价、经济分量和统计。不能只看余额或摘要。 [历史位置](../../database/BACKTEST.md#backtest-slot)由 Backtest 管理。按持有人、原授予及统一执行代次核推进权，排队持有任务引用但不占执行位置。

按[工程验收](../../04-DEVELOPMENT.md#checks)验证实际接口、精度、权限、并发、资源与故障。验证共存时任务身份隔离、共用资源受限和独立故障处理。模拟结果不放行[实盘启用](../../04-DEVELOPMENT.md#real-gate)。
