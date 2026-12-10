# QSP V4｜Shadow 实时模拟盘

> P04 正式联合迁移设计正文（P04-4B）；设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)，全部工程NOT_EXECUTED。原P01/P02/P03 HUMAN_PASS及固定设计验收基线保持；[WORKFLOW](../../06-WORKFLOW.md#checkpoint)记录原候选、确认与实际迁移。

<a id="functions"></a>
## 功能、HTTP及验收目录

18项功能、108项本owner验收、14个HTTP入口；无新增SSE或本owner跨模块公开Java组。原P/S/T/M必要公开接缝由各owner主定义；原SSE只复用真实用途。HTTP根 /api/shadow/{symbol}；内部编排不是浏览器入口。全部验收NOT_EXECUTED。

| 功能 | Method / 相对路径或实际内部入口 | 验收数 |
| --- | --- | --- |
| [SH-01 查询本交易对当前模拟周期](CYCLE.md#sh-01) | GET /cycles/current | 3 |
| [SH-02 准备及读取固定模拟规则](CYCLE.md#sh-02) | POST /cycle-rules/prepare；GET /cycle-rules/works/{workId} | 3 |
| [SH-03 初始化预览](CYCLE.md#sh-03) | POST /cycles/preview | 4 |
| [SH-04 初始化确认及单活动资格](CYCLE.md#sh-04) | POST /cycles | 6 |
| [SH-05 首次START预览](CYCLE.md#sh-05) | POST /cycles/{runId}/start/preview | 3 |
| [SH-06 首次START确认](CYCLE.md#sh-06) | POST /cycles/{runId}/start | 5 |
| [SH-07 查询原周期操作结果](CYCLE.md#sh-07) | GET /cycle-operations/{operationId} | 3 |
| [SH-08 合法实时需求与共享有界调度](EXECUTION.md#sh-08) | 内部 prepareCycleInputs / dispatchCycle | 5 |
| [SH-09 实时旧单观察、首次固定与正式轮](EXECUTION.md#sh-09) | 内部 processLiveBoundary / evaluateOriginal | 11 |
| [SH-10 控制、应用、资金及人工实际接线](EXECUTION.md#sh-10) | 复用原ST/PF/TR接口 | 7 |
| [SH-11 重启三许可及原未知接续](EXECUTION.md#sh-11) | 内部 reconcileCycle / recoverOriginal；本人ST-21/22 | 6 |
| [SH-12 正常/异常结束预览及确认](EXECUTION.md#sh-12) | POST /cycles/{runId}/end/preview；POST /cycles/{runId}/end | 6 |
| [SH-13 全未结收尾、固定终态及资格释放](EXECUTION.md#sh-13) | 内部 drainOriginal / finalizeOriginal | 7 |
| [SH-14 历史周期列表](RESULT.md#sh-14) | GET /cycles/history | 4 |
| [SH-15 周期详情、固定终态及实际历史](RESULT.md#sh-15) | GET /cycles/{runId}；内部 prepareFinalResult | 7 |
| [SH-16 当前及历史周期页面、权威补读及临时打印](RESULT.md#sh-16) | 复用SH-01～15及原owner HTTP/SSE | 7 |
| [SH-17 完整历史周期删除预览](RESULT.md#sh-17) | POST /cycles/{runId}/delete/preview | 9 |
| [SH-18 确认完整周期历史删除及原操作接续](RESULT.md#sh-18) | POST /cycles/{runId}/delete | 12 |

<a id="contracts"></a>
## 共同合同与公开接缝

[共同身份/生命周期](../../02-SYSTEM.md#lifecycle) · [资源全序](../../02-SYSTEM.md#coordination) · [整体历史删除](../../02-SYSTEM.md#simulation-history-deletion) · [唯一DATABASE](../../03-DATABASE.md#shadow-data) · [实际原子集合](../../03-DATABASE.md#p04-atomic-sets)。

每symbol单活动周期、独立CREATE/START、实际S初始快照及固定初始化锚、实时F/三许可、正常全未结收尾及异常四条件；SH-18与结束独立。 不依赖Account或真实出口，不与另一模拟模块建立业务依赖。

[Market规则/输入](../market/INPUT.md#input-api) · [S生命周期](../strategy/CONTROL.md#strategy-shadow-lifecycle) · [P生命周期](../portfolio/LIFECYCLE.md#portfolio-shadow-lifecycle) · [T共同模拟](../trading/SIMULATION.md#simulation-api)。原P/S/T/M负责真实事实/经济/策略/输入，Shadow负责自身原生命周期和编排，不反向查私表、无重复权威。

<a id="verification"></a>
## 联合验收及开放责任

各功能原验收正文唯一，合计108项本owner；P04全部原43及新增12跨owner增补在相应原owner正式文件，见[联合覆盖](../../04-DEVELOPMENT.md#p04-verification)及[表级覆盖](../../03-DATABASE.md#p04-data-coverage)。原69场景、52NOTE、V/X/B/N/SEC、R01～R10、H-A、N1/N2/N3、F03/F04/F05及全部原工程待验保持。LAB-08/09适用方向已正式承接，有限参考证据不是工程通过；LAB-11/12/13实施参考不重复吸纳。全部NOT_EXECUTED。P04设计阶段HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；独立审核及定点复核已完成，工程与后续另授权。
