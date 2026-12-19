# QSP V5｜功能与任务索引

[项目范围](00-README.md#product) · [按问题查阅](#find) · [按模块查阅](#owners) · [Market 行情](#market) · [Strategy 策略](#strategy) · [Account 账户](#account) · [Portfolio 资金及持仓](#portfolio) · [功能编号](#ids) · [开发与交付](#delivery)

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
| [Market 行情](#market) | `MK` | [可知范围](02-SYSTEM.md#runtime) · [价格时效](03-DATABASE.md#time) · [图表](02-SYSTEM.md#events) |
| [Strategy 策略](#strategy) | `ST` | [输入与候选](02-SYSTEM.md#calls) · [判断计划](02-SYSTEM.md#runtime) · [精度](03-DATABASE.md#values) |
| [Account 账户](#account) | `AC` | [实际身份](03-DATABASE.md#keys) · [凭据](02-SYSTEM.md#access) · [观察交付](03-DATABASE.md#atomic) |
| [Portfolio 资金及持仓](#portfolio) | `PF` | [资本与资格](03-DATABASE.md#keys) · [经济分量](03-DATABASE.md#values) · [保护顺序](03-DATABASE.md#locks) |
| Trading 交易 | `TR` | [原请求](03-DATABASE.md#client-id) · [唯一交出](02-SYSTEM.md#handoff) · [冻结与交接](03-DATABASE.md#atomic) |
| Backtest 历史回测 | `BT` | [历史时钟](02-SYSTEM.md#runtime) · [数据集与任务清理](03-DATABASE.md#lifetime) · [集中验证](04-DEVELOPMENT.md#cases) |
| Shadow 实时模拟 | `SH` | [观察与运行隔离](02-SYSTEM.md#runtime) · [重启许可](02-SYSTEM.md#recovery) · [活动资格](03-DATABASE.md#keys) |

<a id="market"></a>

### Market　行情

[模块入口](modules/market/README.md#functions) · [页面接口](modules/market/README.md#http) · [取价方法](modules/market/PRICE.md#api) · [数据分卷](database/MARKET.md#ownership) · [数据验收](database/MARKET.md#verify) · [开发分工](modules/market/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [MK-01　进入交易对并查看状态](modules/market/README.md#status) | [来源限制](database/MARKET.md#control) | [验收](modules/market/README.md#verify-status) |
| [MK-02　图表、历史拖动与实时更新](modules/market/README.md#chart) | [历史存储](database/MARKET.md#kline) | [验收](modules/market/README.md#verify-chart) |
| [MK-03　准备、重试、取消与离开](modules/market/README.md#prepare) | [归并与发布](database/MARKET.md#merge) | [验收](modules/market/README.md#verify-prepare) |
| [MK-04　本地历史管理](modules/market/README.md#history) | [整清事务](database/MARKET.md#clear) | [验收](modules/market/README.md#verify-history) |
| [MK-05　按需求获取和补缺](modules/market/SOURCE.md#demand) | [需求寿命](database/MARKET.md#ownership) | [验收](modules/market/SOURCE.md#verify-demand) |
| [MK-06　来源限制、断线与恢复](modules/market/SOURCE.md#limits) | [来源控制](database/MARKET.md#control) | [验收](modules/market/SOURCE.md#verify-limits) |
| [MK-07　公开现货规则与模拟准备](modules/market/SOURCE.md#rules) | [规则留存](database/MARKET.md#ownership) | [验收](modules/market/SOURCE.md#verify-rules) |
| [MK-08　K 线校验、合并与更正](modules/market/INPUT.md#normalize) | [同根写入](database/MARKET.md#merge) | [验收](modules/market/INPUT.md#verify-normalize) |
| [MK-09　形成根与指标历史](modules/market/INPUT.md#formation) | [完成根](database/MARKET.md#kline) | [验收](modules/market/INPUT.md#verify-formation) |
| [MK-10　固定每轮输入](modules/market/INPUT.md#freeze) | [正式引用](database/MARKET.md#ownership) | [验收](modules/market/INPUT.md#verify-freeze) |
| [MK-11　独立回测数据取得与交接](modules/market/INPUT.md#dataset) | [交接责任](database/MARKET.md#ownership) | [验收](modules/market/INPUT.md#verify-dataset) |
| [MK-12　真实成交与模拟建单参考](modules/market/PRICE.md#trade) | [临时价格](database/MARKET.md#ownership) | [验收](modules/market/PRICE.md#verify-trade) |
| [MK-13　执行买卖报价](modules/market/PRICE.md#book) | [报价保留](database/MARKET.md#ownership) | [验收](modules/market/PRICE.md#verify-book) |
| [MK-14　公共 BNB、预计卖费与实扣费用](modules/market/PRICE.md#bnb) | [更正证据](database/MARKET.md#issue) | [验收](modules/market/PRICE.md#verify-bnb) |
| [MK-15　复核价格、失效与更正](modules/market/PRICE.md#recheck) | [保护顺序](database/MARKET.md#merge) | [验收](modules/market/PRICE.md#verify-recheck) |

<a id="strategy"></a>

### Strategy　策略

[模块入口](modules/strategy/README.md#functions) · [页面接口](modules/strategy/README.md#http) · [原结果](modules/strategy/README.md#receipt) · [配置示例](modules/strategy/CONFIG.md#example) · [数据分卷](database/STRATEGY.md#ownership) · [数据验收](database/STRATEGY.md#verify) · [开发与验证](modules/strategy/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [ST-01 查询策略库与详情](modules/strategy/README.md#library) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/README.md#verify-library) |
| [ST-02 新建与编辑源策略](modules/strategy/README.md#edit) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/README.md#verify-edit) |
| [ST-03 复制与并排比较](modules/strategy/README.md#copy) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/README.md#verify-copy) |
| [ST-04 永久删除源策略](modules/strategy/README.md#delete) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/README.md#verify-delete) |
| [ST-05 导出全部源策略](modules/strategy/README.md#export) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/README.md#verify-export) |
| [ST-06 整份导入策略](modules/strategy/README.md#import) | [操作回执](database/STRATEGY.md#operation) | [验收](modules/strategy/README.md#verify-import) |
| [ST-07 组件目录与配置校验](modules/strategy/CONFIG.md#validate) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/CONFIG.md#verify-validate) |
| [ST-08 编辑信号树与权重](modules/strategy/CONFIG.md#structure) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/CONFIG.md#verify-structure) |
| [ST-09 设置买入限制与退出条件](modules/strategy/CONFIG.md#conditions) | [源配置](database/STRATEGY.md#source) | [验收](modules/strategy/CONFIG.md#verify-conditions) |
| [ST-10 声明需求与准备历史](modules/strategy/INDICATORS.md#requirements) | [连续计算](database/STRATEGY.md#calc) | [验收](modules/strategy/INDICATORS.md#verify-requirements) |
| [ST-11 计算 EMA 与 SMA](modules/strategy/INDICATORS.md#averages) | [连续计算](database/STRATEGY.md#calc) | [验收](modules/strategy/INDICATORS.md#verify-averages) |
| [ST-12 判断三类信号](modules/strategy/INDICATORS.md#signals) | [连续计算](database/STRATEGY.md#calc) | [验收](modules/strategy/INDICATORS.md#verify-signals) |
| [ST-13 组合信号与处理未知](modules/strategy/INDICATORS.md#combine) | [连续计算](database/STRATEGY.md#calc) | [验收](modules/strategy/INDICATORS.md#verify-combine) |
| [ST-14 选用并固定策略](modules/strategy/APPLICATION.md#fix) | [应用与固定](database/STRATEGY.md#snapshot) | [验收](modules/strategy/APPLICATION.md#verify-fix) |
| [ST-15 查看当前应用与历史快照](modules/strategy/APPLICATION.md#snapshots) | [应用与固定](database/STRATEGY.md#snapshot) | [验收](modules/strategy/APPLICATION.md#verify-snapshots) |
| [ST-16 切换运行策略](modules/strategy/APPLICATION.md#switch) | [应用与固定](database/STRATEGY.md#snapshot) | [验收](modules/strategy/APPLICATION.md#verify-switch) |
| [ST-17 查看运行与份额状态](modules/strategy/CONTROL.md#state) | [运行控制](database/STRATEGY.md#runtime) | [验收](modules/strategy/CONTROL.md#verify-state) |
| [ST-18 暂停与调整买卖方向](modules/strategy/CONTROL.md#control) | [运行控制](database/STRATEGY.md#runtime) | [验收](modules/strategy/CONTROL.md#verify-control) |
| [ST-19 确认恢复与封闭旧执行](modules/strategy/CONTROL.md#resume) | [运行控制](database/STRATEGY.md#runtime) | [验收](modules/strategy/CONTROL.md#verify-resume) |
| [ST-20 观察实时判断日志](modules/strategy/CONTROL.md#print) | [观察与保留](database/STRATEGY.md#observation) | [验收](modules/strategy/CONTROL.md#verify-print) |

<a id="account"></a>

### Account　账户

[模块入口](modules/account/README.md#functions) · [页面接口](modules/account/README.md#http) · [原结果](modules/account/README.md#receipt) · [数据分卷](database/ACCOUNT.md#ownership) · [数据验收](database/ACCOUNT.md#verify) · [开发与验证](modules/account/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [AC-01　查看账户与密钥状态](modules/account/README.md#state) | [固定绑定](database/ACCOUNT.md#binding) | [验收](modules/account/README.md#verify-state) |
| [AC-02　首次激活与同账户换钥](modules/account/README.md#activate) | [固定绑定](database/ACCOUNT.md#binding) | [验收](modules/account/README.md#verify-activate) |
| [AC-03　停用当前和候选密钥](modules/account/README.md#disable) | [保护原因](database/ACCOUNT.md#restriction) | [验收](modules/account/README.md#verify-disable) |
| [AC-04　核原操作与恢复使用](modules/account/README.md#receipt) | [安全回执](database/ACCOUNT.md#operation) | [验收](modules/account/README.md#verify-receipt) |
| [AC-05　验证离线记录与保护秘密](modules/account/SECURITY.md#secret) | [非秘密身份](database/ACCOUNT.md#identity) | [验收](modules/account/SECURITY.md#verify-secret) |
| [AC-06　核验专属身份与操作权限](modules/account/SECURITY.md#permission) | [身份证明](database/ACCOUNT.md#identity) | [验收](modules/account/SECURITY.md#verify-permission) |
| [AC-07　控制私有读取与签名交出](modules/account/SECURITY.md#use) | [来源与影响](database/ACCOUNT.md#head) | [验收](modules/account/SECURITY.md#verify-use) |
| [AC-08　查看和刷新实际资产](modules/account/SOURCE.md#balance) | [余额截面](database/ACCOUNT.md#balance) | [验收](modules/account/SOURCE.md#verify-balance) |
| [AC-09　按需取得私有证据](modules/account/SOURCE.md#jobs) | [取证工作](database/ACCOUNT.md#jobs) | [验收](modules/account/SOURCE.md#verify-jobs) |
| [AC-10　准备并复核交易依据](modules/account/SOURCE.md#execution) | [实际时效](database/ACCOUNT.md#head) | [验收](modules/account/SOURCE.md#verify-execution) |
| [AC-11　保存来源与核算覆盖](modules/account/SOURCE.md#observe) | [不可变观察](database/ACCOUNT.md#observation) | [验收](modules/account/SOURCE.md#verify-observe) |
| [AC-12　交付并确认原观察](modules/account/SOURCE.md#handover) | [父交付](database/ACCOUNT.md#observation) | [验收](modules/account/SOURCE.md#verify-handover) |

<a id="portfolio"></a>

### Portfolio　资金及持仓

[模块入口](modules/portfolio/README.md#functions) · [页面接口](modules/portfolio/README.md#http) · [原结果](modules/portfolio/README.md#receipt) · [数据分卷](database/PORTFOLIO.md#ownership) · [数据验收](database/PORTFOLIO.md#verify) · [开发与验证](modules/portfolio/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [PF-01　查看公共资产与可授权本金](modules/portfolio/README.md#public) | [公共资本](database/PORTFOLIO.md#public) | [验收](modules/portfolio/README.md#verify-public) |
| [PF-02　核实可用量与资产缺口](modules/portfolio/README.md#eligibility) | [资产归属](database/PORTFOLIO.md#asset) | [验收](modules/portfolio/README.md#verify-eligibility) |
| [PF-03　查看公共 BNB 与费用保障](modules/portfolio/README.md#bnb) | [实际负担](database/PORTFOLIO.md#liability) | [验收](modules/portfolio/README.md#verify-bnb) |
| [PF-04　核定授权本金与初始权益](modules/portfolio/CAPITAL.md#initial) | [运行资本](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/CAPITAL.md#verify-initial) |
| [PF-05　查看运行资本与买入资格](modules/portfolio/CAPITAL.md#available) | [现金分类](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/CAPITAL.md#verify-available) |
| [PF-06　接纳时预占资源](modules/portfolio/CAPITAL.md#reserve) | [原预占](database/PORTFOLIO.md#reservation) | [验收](modules/portfolio/CAPITAL.md#verify-reserve) |
| [PF-07　消费和释放占用](modules/portfolio/CAPITAL.md#settle) | [资源分量](database/PORTFOLIO.md#component) | [验收](modules/portfolio/CAPITAL.md#verify-settle) |
| [PF-08　核定和释放持仓容量](modules/portfolio/CAPITAL.md#capacity) | [逻辑买入](database/PORTFOLIO.md#buy) | [验收](modules/portfolio/CAPITAL.md#verify-capacity) |
| [PF-09　查看逻辑买入与成交依据](modules/portfolio/POSITION.md#buys) | [买入身份](database/PORTFOLIO.md#buy) | [验收](modules/portfolio/POSITION.md#verify-buys) |
| [PF-10　查看持仓份额与可卖量](modules/portfolio/POSITION.md#shares) | [持仓份额](database/PORTFOLIO.md#share) | [验收](modules/portfolio/POSITION.md#verify-shares) |
| [PF-11　按净到账分份和更正](modules/portfolio/POSITION.md#allocation) | [分配前序](database/PORTFOLIO.md#allocation) | [验收](modules/portfolio/POSITION.md#verify-allocation) |
| [PF-12　办理不可交易尾量](modules/portfolio/POSITION.md#tail) | [退出效果](database/PORTFOLIO.md#effect) | [验收](modules/portfolio/POSITION.md#verify-tail) |
| [PF-13　接收经济影响与保护资源](modules/portfolio/ECONOMICS.md#pending) | [未清影响](database/PORTFOLIO.md#pending) | [验收](modules/portfolio/ECONOMICS.md#verify-pending) |
| [PF-14　应用经济事实与查回执](modules/portfolio/ECONOMICS.md#apply) | [经济原根](database/PORTFOLIO.md#application) | [验收](modules/portfolio/ECONOMICS.md#verify-apply) |
| [PF-15　核算资产变动与买入双成本](modules/portfolio/ECONOMICS.md#cost) | [应用分量](database/PORTFOLIO.md#value) | [验收](modules/portfolio/ECONOMICS.md#verify-cost) |
| [PF-16　结转卖出成本与回收本金](modules/portfolio/ECONOMICS.md#exit) | [成本结转](database/PORTFOLIO.md#allocation) | [验收](modules/portfolio/ECONOMICS.md#verify-exit) |
| [PF-17　分配费项与更正经济结果](modules/portfolio/ECONOMICS.md#correction) | [经济效果](database/PORTFOLIO.md#effect) | [验收](modules/portfolio/ECONOMICS.md#verify-correction) |
| [PF-18　查看经济历史与统计收益](modules/portfolio/ECONOMICS.md#results) | [每日收益](database/PORTFOLIO.md#daily) | [验收](modules/portfolio/ECONOMICS.md#verify-results) |
| [PF-19　固定判断所需经济输入](modules/portfolio/DECISION-INPUT.md#round) | [运行前序](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/DECISION-INPUT.md#verify-round) |
| [PF-20　固定单份退出依据](modules/portfolio/DECISION-INPUT.md#basis) | [份额依据](database/PORTFOLIO.md#share) | [验收](modules/portfolio/DECISION-INPUT.md#verify-basis) |
| [PF-21　计算指定价格的保守净收益](modules/portfolio/DECISION-INPUT.md#quote) | [费项与精度](database/PORTFOLIO.md#value) | [验收](modules/portfolio/DECISION-INPUT.md#verify-quote) |
| [PF-22　求最低合法保护价格](modules/portfolio/DECISION-INPUT.md#solve) | [原量与成本](database/PORTFOLIO.md#allocation) | [验收](modules/portfolio/DECISION-INPUT.md#verify-solve) |
| [PF-23　复核经济依据当前性](modules/portfolio/DECISION-INPUT.md#recheck) | [成员与锁序](database/PORTFOLIO.md#locks) | [验收](modules/portfolio/DECISION-INPUT.md#verify-recheck) |
| [PF-24　计算权益与单位净值](modules/portfolio/RISK.md#nav) | [净值头](database/PORTFOLIO.md#nav) | [验收](modules/portfolio/RISK.md#verify-nav) |
| [PF-25　维护观察序列与可靠更正](modules/portfolio/RISK.md#history) | [观察顺序](database/PORTFOLIO.md#observation) | [验收](modules/portfolio/RISK.md#verify-history) |
| [PF-26　查看风险并限制买入](modules/portfolio/RISK.md#drawdown) | [风险状态](database/PORTFOLIO.md#risk) | [验收](modules/portfolio/RISK.md#verify-drawdown) |
| [PF-27　确认解除本次回撤限制](modules/portfolio/RISK.md#recovery) | [原操作](database/PORTFOLIO.md#operation) | [验收](modules/portfolio/RISK.md#verify-recovery) |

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
