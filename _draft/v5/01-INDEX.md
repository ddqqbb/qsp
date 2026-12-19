# QSP V5｜功能与任务索引

[项目范围](00-README.md#product) · [按问题查阅](#find) · [按模块查阅](#owners) · [功能编号](#ids) · [开发与交付](#delivery)

先找负责这项事实的模块，再读对应的调用、数据和验收。这里集中导航，规则以链接指向的正文为准。

<a id="find"></a>

## 1　按问题查阅

| 要回答的问题 | 设计入口 | 继续核对 |
| --- | --- | --- |
| 代码放在哪个仓库，怎样组合运行 | [三仓库职责](00-README.md#repos) | [技术栈](02-SYSTEM.md#stack) · [构建与联调](04-DEVELOPMENT.md#build) |
| 哪个模块可以直接调用另一个模块 | [允许依赖](02-SYSTEM.md#modules) | [交接责任](02-SYSTEM.md#calls) · [同一事务](03-DATABASE.md#atomic) |
| 同一交易对的实盘、模拟和回测如何隔离 | [运行与时钟](02-SYSTEM.md#runtime) | [真实作用域](03-DATABASE.md#keys) · [锁顺序](03-DATABASE.md#locks) |
| 浏览器从哪里取得操作权 | [本机访问与凭据](02-SYSTEM.md#access) | [路径、权限与确认](02-SYSTEM.md#http) |
| 为什么显示已接纳却尚未成交 | [操作结果](02-SYSTEM.md#operation) | [真实交出](02-SYSTEM.md#handoff) · [经济应用](03-DATABASE.md#atomic) |
| 提交后断线，能否再点一次 | [原结果查询](02-SYSTEM.md#operation) | [提交未知](03-DATABASE.md#unknown) · [恢复](02-SYSTEM.md#recovery) |
| 窗口重连、价格过期或临时打印缺口如何显示 | [读取与四类通知](02-SYSTEM.md#events) | [有效期](03-DATABASE.md#time) · [资源限制](02-SYSTEM.md#resources) |
| 新单撞号、旧单迟到或交给遗留怎么办 | [客户订单号](03-DATABASE.md#client-id) | [业务唯一键](03-DATABASE.md#keys) · [交接事务](03-DATABASE.md#atomic) |
| 如何验证分摊、补费和有效时点 | [精确表示与算例](03-DATABASE.md#values) | [时间与来源](03-DATABASE.md#time) · [联合场景](04-DEVELOPMENT.md#cases) |
| 数据库改动、文件引用和历史清理如何处理 | [结构与迁移](03-DATABASE.md#schema) | [文件与清理](03-DATABASE.md#lifetime) · [提交未知](03-DATABASE.md#unknown) |
| 正常退出、故障恢复和主动初始化有什么区别 | [中断与恢复](02-SYSTEM.md#recovery) | [安装和数据身份](03-DATABASE.md#identity) · [清空及部分失败](03-DATABASE.md#reset) |

<a id="owners"></a>

## 2　按模块查阅共同边界

| 范围 | 编号前缀 | 从此处定位 |
| --- | --- | --- |
| 系统共同能力 | `SYS` | [进程及会话](02-SYSTEM.md#access) · [共同协议](02-SYSTEM.md#http) · [调度](02-SYSTEM.md#resources) |
| Market 行情 | `MK` | [可知范围](02-SYSTEM.md#runtime) · [价格时效](03-DATABASE.md#time) · [图表](02-SYSTEM.md#events) |
| Strategy 策略 | `ST` | [输入与候选](02-SYSTEM.md#calls) · [判断计划](02-SYSTEM.md#runtime) · [精度](03-DATABASE.md#values) |
| Account 账户 | `AC` | [实际身份](03-DATABASE.md#keys) · [凭据](02-SYSTEM.md#access) · [观察交付](03-DATABASE.md#atomic) |
| Portfolio 资金及持仓 | `PF` | [资本与资格](03-DATABASE.md#keys) · [经济分量](03-DATABASE.md#values) · [保护顺序](03-DATABASE.md#locks) |
| Trading 交易 | `TR` | [原请求](03-DATABASE.md#client-id) · [唯一交出](02-SYSTEM.md#handoff) · [冻结与交接](03-DATABASE.md#atomic) |
| Backtest 历史回测 | `BT` | [历史时钟](02-SYSTEM.md#runtime) · [数据集与任务清理](03-DATABASE.md#lifetime) · [集中验证](04-DEVELOPMENT.md#cases) |
| Shadow 实时模拟 | `SH` | [观察与运行隔离](02-SYSTEM.md#runtime) · [重启许可](02-SYSTEM.md#recovery) · [活动资格](03-DATABASE.md#keys) |

<a id="ids"></a>

## 3　功能编号与定位规则

- 前缀后接连字符和模块内独立递增的十进制序号，至少两位。功能实际编制时分配，编号不随排序、拆文件或分支变化而重排。
- 一个完整功能一个稳定编号。查询、确认和原结果等紧密相关操作可归在同一功能下。前端页面、后端实现、联调及验收引用同一编号，加文字说明本次范围。按钮、字段和私有方法不另编号。
- 跨模块功能由主要动作负责方写完整流程，参加方定义自己的公开能力和数据。索引从功能指向正文、实际数据定义和验收位置。联合验收引用参与功能，避免多份互相覆盖的规则。
- 功能使用稳定语义锚点。拆分正文或调整文件时同时校验入口、反向导航和已存在的引用。只链接确实存在的内容。

<a id="delivery"></a>

## 4　按开发及交付任务查阅

| 正在处理 | 阅读顺序 |
| --- | --- |
| 选择下一批独立任务 | [工程路线](04-DEVELOPMENT.md#roadmap) → [拆分和并行条件](04-DEVELOPMENT.md#split) → [任务指令](06-WORKFLOW.md#task) |
| 先体验页面，再接后端 | [界面进度与验收](04-DEVELOPMENT.md#frontend) → [配对构建](04-DEVELOPMENT.md#build) → [真实接口结果](02-SYSTEM.md#operation) |
| 修改设计或发现需求冲突 | [决策与授权](06-WORKFLOW.md#decision) → [设计维护](06-WORKFLOW.md#manual) → [同步与回读](06-WORKFLOW.md#sync) |
| 审核交付和验证风险 | [验证方法](04-DEVELOPMENT.md#checks) → [跨模块场景](04-DEVELOPMENT.md#cases) → [回执与结论](06-WORKFLOW.md#receipt) |
| 合并及继续工作 | [版本与合并](06-WORKFLOW.md#merge) → [远端核对](06-WORKFLOW.md#sync) → [进度与衔接](06-WORKFLOW.md#resume) |
| 判断能否实际启用 | [实盘门槛](04-DEVELOPMENT.md#real-gate) → [当前操作权限](00-README.md#authority) → [运行时交出条件](02-SYSTEM.md#handoff) |
