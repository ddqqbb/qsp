# QSP V4｜Backtest 独立历史回测

> P04 正式联合迁移设计正文（P04-4B）；设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)，全部工程NOT_EXECUTED。原P01/P02/P03 HUMAN_PASS及固定设计验收基线保持；[WORKFLOW](../../06-WORKFLOW.md#checkpoint)记录原候选、确认与实际迁移。

<a id="functions"></a>
## 功能、HTTP及验收目录

27项功能、167项本owner验收、23个HTTP入口；无新增SSE或本owner跨模块公开Java组。原P/S/T/M必要公开接缝由各owner主定义；原SSE只复用真实用途。HTTP根 /api/backtest/{symbol}；内部编排不是浏览器入口。全部验收NOT_EXECUTED。

| 功能 | Method / 相对路径或实际内部入口 | 验收数 |
| --- | --- | --- |
| [BT-01 查询数据集列表](DATASET.md#bt-01) | GET /datasets | 4 |
| [BT-02 查询数据集详情](DATASET.md#bt-02) | GET /datasets/{datasetId} | 4 |
| [BT-03 明确创建及登记保存](DATASET.md#bt-03) | POST /datasets | 5 |
| [BT-04 原内容获取、可靠保存与接续](DATASET.md#bt-04) | 内部 saveOriginal / reconcileSave | 12 |
| [BT-05 修改名称和说明](DATASET.md#bt-05) | POST /datasets/{datasetId}/metadata | 4 |
| [BT-06 固定输入合法性、活动引用及读取](DATASET.md#bt-06) | 内部 checkInput / acquireReference / readHistory / releaseReference | 10 |
| [BT-07 数据集正文删除预览](DATASET.md#bt-07) | POST /datasets/{datasetId}/delete/preview | 4 |
| [BT-08 确认删除及失败部分清理](DATASET.md#bt-08) | POST /datasets/{datasetId}/delete | 10 |
| [BT-09 查询原操作结果](DATASET.md#bt-09) | GET /dataset-operations/{operationId} | 4 |
| [BT-10 准备并读取固定模拟规则](TASK.md#bt-10) | POST /task-rules/prepare；GET /task-rules/works/{workId} | 4 |
| [BT-11 任务预览](TASK.md#bt-11) | POST /tasks/preview | 5 |
| [BT-12 确认任务及可靠排队](TASK.md#bt-12) | POST /tasks | 6 |
| [BT-13 查询任务列表](TASK.md#bt-13) | GET /tasks | 3 |
| [BT-14 查询任务及子运行](TASK.md#bt-14) | GET /tasks/{taskId} | 4 |
| [BT-15 查询原任务操作结果](TASK.md#bt-15) | GET /task-operations/{operationId} | 3 |
| [BT-16 单历史槽、领取及一次初始化](EXECUTION.md#bt-16) | 内部 claimNext / initializeOriginal | 5 |
| [BT-17 固定历史钟与共同模拟推进](EXECUTION.md#bt-17) | 内部 advanceOriginal / finishPosition | 10 |
| [BT-18 可信检查点及原结果恢复](EXECUTION.md#bt-18) | 内部 reconcileOriginal / resumeOriginal | 6 |
| [BT-19 整批/单项取消](EXECUTION.md#bt-19) | POST /tasks/{taskId}/cancel/preview；POST /tasks/{taskId}/cancel | 6 |
| [BT-20 正常到期、取消及已证失败收口](EXECUTION.md#bt-20) | 内部 finalizeOriginal | 6 |
| [BT-21 受损异常终止](EXECUTION.md#bt-21) | POST /tasks/{taskId}/runs/{runId}/abnormal-end/preview；POST 同路径 /abnormal-end | 5 |
| [BT-22 单项固定结果与原事实详情](RESULT.md#bt-22) | GET /tasks/{taskId}/runs/{runId}/result；内部 prepareFinalResult | 8 |
| [BT-23 同任务可信比较](RESULT.md#bt-23) | GET /tasks/{taskId}/comparison | 5 |
| [BT-24 复现冲突识别、保留与核查](RESULT.md#bt-24) | 内部 checkReproducibility / reconcileReproducibility；详情由BT-22/23返回 | 6 |
| [BT-25 原设置独立新建及固定配置复制](RESULT.md#bt-25) | GET /tasks/{taskId}/reuse-settings；复用BT-11/12及ST-03 | 4 |
| [BT-26 完整任务历史删除预览](RESULT.md#bt-26) | POST /tasks/{taskId}/delete/preview | 10 |
| [BT-27 确认完整任务历史删除及原操作接续](RESULT.md#bt-27) | POST /tasks/{taskId}/delete | 14 |

<a id="contracts"></a>
## 共同合同与公开接缝

[共同身份/生命周期](../../02-SYSTEM.md#lifecycle) · [资源全序](../../02-SYSTEM.md#coordination) · [整体历史删除](../../02-SYSTEM.md#simulation-history-deletion) · [唯一DATABASE](../../03-DATABASE.md#backtest-data) · [实际原子集合](../../03-DATABASE.md#p04-atomic-sets)。

独立数据集、完整任务与实际子运行、全程序单历史槽及固定历史钟；不造应用快照、开关、调资或人工交易，BT-27与BT-08独立。 不依赖Account或真实出口，不与另一模拟模块建立业务依赖。

[Market规则/输入](../market/INPUT.md#input-api) · [S生命周期](../strategy/CONTROL.md#strategy-backtest-lifecycle) · [P生命周期](../portfolio/LIFECYCLE.md#portfolio-backtest-lifecycle) · [T共同模拟](../trading/SIMULATION.md#simulation-api)。原P/S/T/M负责真实事实/经济/策略/输入，Backtest负责自身原生命周期和编排，不反向查私表、无重复权威。

<a id="verification"></a>
## 联合验收及开放责任

各功能原验收正文唯一，合计167项本owner；P04全部原43及新增12跨owner增补在相应原owner正式文件，见[联合覆盖](../../04-DEVELOPMENT.md#p04-verification)及[表级覆盖](../../03-DATABASE.md#p04-data-coverage)。原69场景、52NOTE、V/X/B/N/SEC、R01～R10、H-A、N1/N2/N3、F03/F04/F05及全部原工程待验保持。LAB-08/09适用方向已正式承接，有限参考证据不是工程通过；LAB-11/12/13实施参考不重复吸纳。全部NOT_EXECUTED。P04设计阶段HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；独立审核及定点复核已完成，工程与后续另授权。
