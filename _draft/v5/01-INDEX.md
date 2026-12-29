# QSP V5｜功能与任务索引

[项目范围](00-README.md#product) · [按问题查阅](#find) · [按模块查阅](#owners) · [系统运行](#system) · [Market 行情](#market) · [Strategy 策略](#strategy) · [Account 账户](#account) · [Portfolio 资金及持仓](#portfolio) · [Trading 交易](#trading) · [Backtest 历史回测](#backtest) · [Shadow 实时模拟](#shadow) · [功能编号](#ids) · [开发与交付](#delivery)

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
| 实盘如何创建、启动和结束 | [资格和创建](modules/trading/LIFECYCLE.md#admission) | [进入结束](modules/trading/ENDING.md#entry) · [最终交接](modules/trading/HANDOVER.md#confirm) · [成绩](modules/portfolio/RESULTS.md#freeze) |
| 处理独立订单、原币与历史 | [遗留订单](modules/trading/LEGACY.md#orders) · [原币](modules/portfolio/LEGACY.md#assets) | [迟到事实](modules/trading/LATE-FACTS.md#route) · [两端清理](modules/trading/CLEANUP.md#inspect) · [查原结果](modules/trading/QUERY.md#original) |
| 数据库改动、文件引用和历史清理如何处理 | [结构与迁移](03-DATABASE.md#schema) | [文件与清理](03-DATABASE.md#lifetime) · [提交未知](03-DATABASE.md#unknown) |
| 正常退出、故障恢复和主动初始化有什么区别 | [中断与恢复](02-SYSTEM.md#recovery) | [实际环境与执行代次](03-DATABASE.md#identity) · [清空及部分失败](03-DATABASE.md#reset) |

<a id="owners"></a>

## 2　按模块查阅共同边界

| 范围 | 编号前缀 | 从此处定位 |
| --- | --- | --- |
| [系统共同能力](#system) | `SYS` | [进程及会话](02-SYSTEM.md#access) · [共同协议](02-SYSTEM.md#http) · [调度](02-SYSTEM.md#resources) |
| [Market 行情](#market) | `MK` | [可知范围](02-SYSTEM.md#runtime) · [价格时效](03-DATABASE.md#time) · [图表](02-SYSTEM.md#events) |
| [Strategy 策略](#strategy) | `ST` | [输入与候选](02-SYSTEM.md#calls) · [判断计划](02-SYSTEM.md#runtime) · [精度](03-DATABASE.md#values) |
| [Account 账户](#account) | `AC` | [实际身份](03-DATABASE.md#keys) · [凭据](02-SYSTEM.md#access) · [观察交付](03-DATABASE.md#atomic) |
| [Portfolio 资金及持仓](#portfolio) | `PF` | [资本与资格](03-DATABASE.md#keys) · [经济分量](03-DATABASE.md#values) · [保护顺序](03-DATABASE.md#locks) |
| [Trading 交易](#trading) | `TR` | [原请求](03-DATABASE.md#client-id) · [唯一交出](02-SYSTEM.md#handoff) · [冻结与交接](03-DATABASE.md#atomic) |
| [Backtest 历史回测](#backtest) | `BT` | [历史时钟](02-SYSTEM.md#runtime) · [数据集与任务清理](03-DATABASE.md#lifetime) · [集中验证](04-DEVELOPMENT.md#cases) |
| [Shadow 实时模拟](#shadow) | `SH` | [判断与运行隔离](02-SYSTEM.md#runtime) · [重启许可](02-SYSTEM.md#recovery) · [活动资格](03-DATABASE.md#keys) |

<a id="system"></a>

### 系统　共同运行能力

[系统目录及入口](02-SYSTEM.md#functions) · [数据边界](03-DATABASE.md#volumes) · [联合场景](04-DEVELOPMENT.md#cases) · [执行证据](verification/ENGINEERING.md#evidence)

| 功能与正文 | 共同依据 | 就地验收 |
| --- | --- | --- |
| [SYS-01　程序启动与环境识别](system/STARTUP.md#start) | [实际环境及必要公用行](03-DATABASE.md#identity) | [验收](system/STARTUP.md#verify-start) |
| [SYS-02　本机配对及本人会话](system/WORKSPACE.md#session) | [会话与权限](02-SYSTEM.md#access) | [验收](system/WORKSPACE.md#verify-session) |
| [SYS-03　公共首页与系统状态](system/WORKSPACE.md#home) | [业务归属](02-SYSTEM.md#modules) | [验收](system/WORKSPACE.md#verify-home) |
| [SYS-04　固定交易对工作窗口](system/WORKSPACE.md#window) | [运行原键](03-DATABASE.md#keys) | [验收](system/WORKSPACE.md#verify-window) |
| [SYS-05　页面按需更新与操作结果](system/UPDATES.md#read) | [普通保存](02-SYSTEM.md#edit) · [原结果](02-SYSTEM.md#operation) | [验收](system/UPDATES.md#verify-read) |
| [SYS-06　实时通知与断流处理](system/UPDATES.md#stream) | [窗口事件](02-SYSTEM.md#events) | [验收](system/UPDATES.md#verify-stream) |
| [SYS-07　后台任务调度](system/RESOURCES.md#schedule) | [业务调用](02-SYSTEM.md#calls) | [验收](system/RESOURCES.md#verify-schedule) |
| [SYS-08　固定资源上限与来源限制](system/RESOURCES.md#capacity) | [并发及来源上限](02-SYSTEM.md#resources) | [验收](system/RESOURCES.md#verify-capacity) |
| [SYS-09　正常退出与执行封闭](system/RECOVERY.md#stop) | [交出时点](02-SYSTEM.md#handoff) | [验收](system/RECOVERY.md#verify-stop) |
| [SYS-10　重启与业务责任接续](system/RECOVERY.md#restart) | [原提交](03-DATABASE.md#unknown) | [验收](system/RECOVERY.md#verify-restart) |
| [SYS-11　严重故障限制及解除](system/RECOVERY.md#fault) | [故障边界](02-SYSTEM.md#recovery) | [验收](system/RECOVERY.md#verify-fault) |
| [SYS-12　系统初始化与重新使用](system/RESET.md#reset) | [清空事务](03-DATABASE.md#reset) | [验收](system/RESET.md#verify-reset) |

<a id="market"></a>

### Market　行情

[模块入口](modules/market/README.md#functions) · [页面接口](modules/market/README.md#http) · [取价方法](modules/market/PRICE.md#api) · [数据分卷](database/MARKET.md#ownership) · [数据验收](database/MARKET.md#verify) · [开发分工](modules/market/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [MK-01　进入交易对并查看状态](modules/market/README.md#status) | [来源限制](database/MARKET.md#market-limit) | [验收](modules/market/README.md#verify-status) |
| [MK-02　图表、历史拖动与实时更新](modules/market/README.md#chart) | [历史存储](database/MARKET.md#kline) | [验收](modules/market/README.md#verify-chart) |
| [MK-03　按当前范围补缺与手动重试](modules/market/README.md#prepare) | [归并与发布](database/MARKET.md#merge) | [验收](modules/market/README.md#verify-prepare) |
| [MK-04　本地历史管理](modules/market/README.md#history) | [整清事务](database/MARKET.md#clear) | [验收](modules/market/README.md#verify-history) |
| [MK-05　按需求获取和补缺](modules/market/SOURCE.md#demand) | [需求寿命](database/MARKET.md#ownership) | [验收](modules/market/SOURCE.md#verify-demand) |
| [MK-06　来源限制、断线与恢复](modules/market/SOURCE.md#limits) | [来源控制](database/MARKET.md#market-limit) | [验收](modules/market/SOURCE.md#verify-limits) |
| [MK-07　公开现货规则与模拟准备](modules/market/SOURCE.md#rules) | [规则留存](database/MARKET.md#ownership) | [验收](modules/market/SOURCE.md#verify-rules) |
| [MK-08　K 线校验、合并与更正](modules/market/INPUT.md#normalize) | [同根写入](database/MARKET.md#merge) · [问题范围](database/MARKET.md#issue) | [验收](modules/market/INPUT.md#verify-normalize) |
| [MK-09　形成根与指标历史](modules/market/INPUT.md#formation) | [完成根](database/MARKET.md#kline) | [验收](modules/market/INPUT.md#verify-formation) |
| [MK-10　固定每轮输入](modules/market/INPUT.md#freeze) | [发布与正式引用](database/MARKET.md#ownership) | [验收](modules/market/INPUT.md#verify-freeze) |
| [MK-11　独立回测数据取得与交接](modules/market/INPUT.md#dataset) | [交接责任](database/MARKET.md#ownership) | [验收](modules/market/INPUT.md#verify-dataset) |
| [MK-12　真实成交与模拟判断参考](modules/market/PRICE.md#trade) | [临时价格](database/MARKET.md#ownership) | [验收](modules/market/PRICE.md#verify-trade) |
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
| [ST-11 计算 EMA 与 SMA](modules/strategy/INDICATORS.md#averages) | [EMA 前态与 SMA 窗口](database/STRATEGY.md#calc) | [验收](modules/strategy/INDICATORS.md#verify-averages) |
| [ST-12 判断三类信号](modules/strategy/INDICATORS.md#signals) | [连续计算](database/STRATEGY.md#calc) | [验收](modules/strategy/INDICATORS.md#verify-signals) |
| [ST-13 组合信号与处理未知](modules/strategy/INDICATORS.md#combine) | [连续计算](database/STRATEGY.md#calc) | [验收](modules/strategy/INDICATORS.md#verify-combine) |
| [ST-14 选用并固定策略](modules/strategy/APPLICATION.md#fix) | [应用与固定](database/STRATEGY.md#snapshot) | [验收](modules/strategy/APPLICATION.md#verify-fix) |
| [ST-15 查看当前应用与历史快照](modules/strategy/APPLICATION.md#snapshots) | [应用与固定](database/STRATEGY.md#snapshot) | [验收](modules/strategy/APPLICATION.md#verify-snapshots) |
| [ST-16 切换运行策略](modules/strategy/APPLICATION.md#switch) | [应用与固定](database/STRATEGY.md#snapshot) | [验收](modules/strategy/APPLICATION.md#verify-switch) |
| [ST-17 查看运行与份额状态](modules/strategy/CONTROL.md#state) | [运行控制](database/STRATEGY.md#runtime) · [原买入绑定](database/STRATEGY.md#share) | [验收](modules/strategy/CONTROL.md#verify-state) |
| [ST-18 暂停与调整买卖方向](modules/strategy/CONTROL.md#control) | [运行控制](database/STRATEGY.md#runtime) | [验收](modules/strategy/CONTROL.md#verify-control) |
| [ST-19 确认恢复与封闭旧执行](modules/strategy/CONTROL.md#resume) | [运行控制](database/STRATEGY.md#runtime) | [验收](modules/strategy/CONTROL.md#verify-resume) |
| [ST-20 观察实时判断日志](modules/strategy/CONTROL.md#print) | [观察与保留](database/STRATEGY.md#observation) | [验收](modules/strategy/CONTROL.md#verify-print) |
| [ST-21 按原计划进入正式轮](modules/strategy/ROUND.md#schedule) | [原计划](database/STRATEGY.md#runtime) | [验收](modules/strategy/ROUND.md#verify-schedule) |
| [ST-22 固定整轮输入并逐项判断](modules/strategy/ROUND.md#freeze) | [整轮依据](database/STRATEGY.md#round) | [验收](modules/strategy/ROUND.md#verify-freeze) |
| [ST-23 提交整轮与核清未知结果](modules/strategy/ROUND.md#commit) | [连续进度](database/STRATEGY.md#runtime) · [分层留证](database/STRATEGY.md#round) | [验收](modules/strategy/ROUND.md#verify-commit) |
| [ST-24 交付及复核有效候选](modules/strategy/ROUND.md#candidates) | [原建议及期限](database/STRATEGY.md#candidate) | [验收](modules/strategy/ROUND.md#verify-candidates) |
| [ST-25 判断本轮买入信号](modules/strategy/BUY.md#signal) | [判断依据](database/STRATEGY.md#round) | [验收](modules/strategy/BUY.md#verify-signal) |
| [ST-26 限制买入间隔与次数](modules/strategy/BUY.md#time) | [机会依据](database/STRATEGY.md#candidate) | [验收](modules/strategy/BUY.md#verify-time) |
| [ST-27 核买入价差与附近数量](modules/strategy/BUY.md#price) | [机会依据](database/STRATEGY.md#candidate) | [验收](modules/strategy/BUY.md#verify-price) |
| [ST-28 绑定份额和维护追踪阶段](modules/strategy/EXIT.md#binding) | [份额状态](database/STRATEGY.md#share) | [验收](modules/strategy/EXIT.md#verify-binding) |
| [ST-29 判断固定止盈](modules/strategy/EXIT.md#fixed) | [原绑定](database/STRATEGY.md#share) | [验收](modules/strategy/EXIT.md#verify-fixed) |
| [ST-30 判断浮动止盈](modules/strategy/EXIT.md#trailing) | [追踪状态](database/STRATEGY.md#share) | [验收](modules/strategy/EXIT.md#verify-trailing) |
| [ST-31 建立限价止损计划与触发](modules/strategy/EXIT.md#stop) | [计划与触发](database/STRATEGY.md#share) | [验收](modules/strategy/EXIT.md#verify-stop) |
| [ST-32 判断止损能否接管](modules/strategy/EXIT.md#takeover) | [接管依据](database/STRATEGY.md#candidate) | [验收](modules/strategy/EXIT.md#verify-takeover) |
| [ST-33 查看正式轮与关键事件](modules/strategy/HISTORY.md#history) | [成员覆盖](database/STRATEGY.md#round) · [事件](database/STRATEGY.md#event) | [验收](modules/strategy/HISTORY.md#verify-history) |
| [ST-34 追溯候选及清理判断依据](modules/strategy/HISTORY.md#detail) | [保留范围](database/STRATEGY.md#round) | [验收](modules/strategy/HISTORY.md#verify-detail) |

<a id="account"></a>

### Account　账户

[模块入口](modules/account/README.md#functions) · [页面接口](modules/account/README.md#http) · [原结果](modules/account/README.md#receipt) · [数据分卷](database/ACCOUNT.md#ownership) · [数据验收](database/ACCOUNT.md#verify) · [开发与验证](modules/account/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [AC-01　查看账户与密钥状态](modules/account/README.md#state) | [固定绑定](database/ACCOUNT.md#account-binding) | [验收](modules/account/README.md#verify-state) |
| [AC-02　首次激活与停用后换钥](modules/account/README.md#activate) | [固定绑定](database/ACCOUNT.md#account-binding) | [验收](modules/account/README.md#verify-activate) |
| [AC-03　停用当前和候选密钥](modules/account/README.md#disable) | [保护原因](database/ACCOUNT.md#restriction) | [验收](modules/account/README.md#verify-disable) |
| [AC-04　核原操作与恢复使用](modules/account/README.md#receipt) | [安全回执](database/ACCOUNT.md#operation) | [验收](modules/account/README.md#verify-receipt) |
| [AC-05　验证离线记录与保护秘密](modules/account/SECURITY.md#secret) | [非秘密身份](database/ACCOUNT.md#account-binding) | [验收](modules/account/SECURITY.md#verify-secret) |
| [AC-06　核验专属身份与操作权限](modules/account/SECURITY.md#permission) | [身份证明](database/ACCOUNT.md#account-binding) | [验收](modules/account/SECURITY.md#verify-permission) |
| [AC-07　控制私有读取与签名交出](modules/account/SECURITY.md#use) | [来源与影响](database/ACCOUNT.md#head) | [验收](modules/account/SECURITY.md#verify-use) |
| [AC-08　查看和刷新实际资产](modules/account/SOURCE.md#balance) | [account_balance 截面](database/ACCOUNT.md#balance) · [刷新结果](database/ACCOUNT.md#operation) | [验收](modules/account/SOURCE.md#verify-balance) |
| [AC-09　按需取得私有证据](modules/account/SOURCE.md#jobs) | [来源覆盖与缺口](database/ACCOUNT.md#head) | [验收](modules/account/SOURCE.md#verify-jobs) |
| [AC-10　准备并复核交易依据](modules/account/SOURCE.md#execution) | [实际时效](database/ACCOUNT.md#head) | [验收](modules/account/SOURCE.md#verify-execution) |
| [AC-11　保存来源与核算覆盖](modules/account/SOURCE.md#observe) | [不可变观察](database/ACCOUNT.md#observation) | [验收](modules/account/SOURCE.md#verify-observe) |
| [AC-12　交付并确认原观察](modules/account/SOURCE.md#handover) | [父交付](database/ACCOUNT.md#observation) | [验收](modules/account/SOURCE.md#verify-handover) |

<a id="portfolio"></a>

### Portfolio　资金及持仓

[模块入口](modules/portfolio/README.md#functions) · [页面接口](modules/portfolio/README.md#http) · [原结果](modules/portfolio/README.md#receipt) · [数据分卷](database/PORTFOLIO.md#ownership) · [数据验收](database/PORTFOLIO.md#verify) · [开发与验证](modules/portfolio/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [PF-01　查看公共资产与可授权本金](modules/portfolio/README.md#public) | [公共资本](database/PORTFOLIO.md#public-capital) | [验收](modules/portfolio/README.md#verify-public) |
| [PF-02　核实可用量与资产缺口](modules/portfolio/README.md#eligibility) | [资产归属](database/PORTFOLIO.md#attribution) | [验收](modules/portfolio/README.md#verify-eligibility) |
| [PF-03　查看公共 BNB 与费用保障](modules/portfolio/README.md#bnb) | [实际负担](database/PORTFOLIO.md#liability) | [验收](modules/portfolio/README.md#verify-bnb) |
| [PF-04　核定授权本金与初始权益](modules/portfolio/CAPITAL.md#initial) | [运行资本](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/CAPITAL.md#verify-initial) |
| [PF-05　查看运行资本与买入资格](modules/portfolio/CAPITAL.md#available) | [现金分类](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/CAPITAL.md#verify-available) |
| [PF-06　接纳时预占资源](modules/portfolio/CAPITAL.md#reserve) | [原预占](database/PORTFOLIO.md#reservation) | [验收](modules/portfolio/CAPITAL.md#verify-reserve) |
| [PF-07　消费和释放占用](modules/portfolio/CAPITAL.md#settle) | [主预占及用量](database/PORTFOLIO.md#reservation) | [验收](modules/portfolio/CAPITAL.md#verify-settle) |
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
| [PF-18　统计运行收益与买入表现](modules/portfolio/ECONOMICS.md#results) | [每日收益](database/PORTFOLIO.md#daily) | [验收](modules/portfolio/ECONOMICS.md#verify-results) |
| [PF-19　固定判断所需经济输入](modules/portfolio/DECISION-INPUT.md#round) | [运行前序](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/DECISION-INPUT.md#verify-round) |
| [PF-20　固定单份退出依据](modules/portfolio/DECISION-INPUT.md#basis) | [份额依据](database/PORTFOLIO.md#share) | [验收](modules/portfolio/DECISION-INPUT.md#verify-basis) |
| [PF-21　计算指定价格的保守净收益](modules/portfolio/DECISION-INPUT.md#quote) | [费项与精度](database/PORTFOLIO.md#value) | [验收](modules/portfolio/DECISION-INPUT.md#verify-quote) |
| [PF-22　求最低合法保护价格](modules/portfolio/DECISION-INPUT.md#solve) | [原量与成本](database/PORTFOLIO.md#allocation) | [验收](modules/portfolio/DECISION-INPUT.md#verify-solve) |
| [PF-23　复核经济依据当前性](modules/portfolio/DECISION-INPUT.md#recheck) | [成员与锁序](database/PORTFOLIO.md#locks) | [验收](modules/portfolio/DECISION-INPUT.md#verify-recheck) |
| [PF-24　计算当前权益与收益率](modules/portfolio/RISK.md#nav) | [运行资本](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/RISK.md#verify-nav) |
| [PF-25　统计历史回测最大回撤](modules/portfolio/RISK.md#history) | [子运行结果](database/BACKTEST.md#run) | [验收](modules/portfolio/RISK.md#verify-history) |
| [PF-26　按初始本金校验本次买入](modules/portfolio/RISK.md#principal-loss) | [运行资本](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/RISK.md#verify-principal-loss) |
| [PF-28 锁定或解锁整笔买入](modules/portfolio/POSITION.md#lock) | [整笔控制](database/PORTFOLIO.md#buy) | [验收](modules/portfolio/POSITION.md#verify-lock) |
| [PF-29 查看当前实盘周期](modules/portfolio/LIFECYCLE.md#cycles) | [活动资格](database/PORTFOLIO.md#real-active) | [验收](modules/portfolio/LIFECYCLE.md#verify-cycles) |
| [PF-30 占用与释放实盘资格](modules/portfolio/LIFECYCLE.md#admission) | [唯一头](database/PORTFOLIO.md#real-active) | [验收](modules/portfolio/LIFECYCLE.md#verify-admission) |
| [PF-31 维护周期状态与实际时点](modules/portfolio/LIFECYCLE.md#lifecycle) | [原周期](database/PORTFOLIO.md#real-cycle) | [验收](modules/portfolio/LIFECYCLE.md#verify-lifecycle) |
| [PF-32 核定交接时的资产去向](modules/portfolio/LIFECYCLE.md#transfer) | [资产承接](database/PORTFOLIO.md#legacy-asset) | [验收](modules/portfolio/LIFECYCLE.md#verify-transfer) |
| [PF-33 冻结交还前成绩](modules/portfolio/RESULTS.md#freeze) | [冻结摘要](database/PORTFOLIO.md#snapshot) | [验收](modules/portfolio/RESULTS.md#verify-freeze) |
| [PF-34 查看已结束周期和冻结详情](modules/portfolio/RESULTS.md#history) | [冻结成绩](database/PORTFOLIO.md#snapshot) | [验收](modules/portfolio/RESULTS.md#verify-history) |
| [PF-35 查看每日已实现收益及累计](modules/portfolio/RESULTS.md#daily) | [实盘日值](database/PORTFOLIO.md#daily) | [验收](modules/portfolio/RESULTS.md#verify-daily) |
| [PF-36 比较同一交易对的已结束周期](modules/portfolio/RESULTS.md#comparison) | [冻结结果](database/PORTFOLIO.md#snapshot) | [验收](modules/portfolio/RESULTS.md#verify-comparison) |
| [PF-37 查看独立遗留资产](modules/portfolio/LEGACY.md#assets) | [独立份额](database/PORTFOLIO.md#legacy-asset) | [验收](modules/portfolio/LEGACY.md#verify-assets) |
| [PF-38 核定遗留份额的整份卖量](modules/portfolio/LEGACY.md#quantity) | [原币范围](database/PORTFOLIO.md#legacy-asset) | [验收](modules/portfolio/LEGACY.md#verify-quantity) |
| [PF-39 核算遗留实际占用及负担](modules/portfolio/LEGACY.md#protection) | [主预占](database/PORTFOLIO.md#reservation) | [验收](modules/portfolio/LEGACY.md#verify-protection) |
| [PF-40 核实整份转属、耗尽及尾量](modules/portfolio/LEGACY.md#return) | [转属依据](database/PORTFOLIO.md#legacy-asset) | [验收](modules/portfolio/LEGACY.md#verify-return) |
| [PF-41 应用交接后的真实差额](modules/portfolio/LEGACY.md#late) | [经济根](database/PORTFOLIO.md#application) | [验收](modules/portfolio/LEGACY.md#verify-late) |
| [PF-42 建立独立虚拟资本](modules/portfolio/SIMULATION.md#initialize) | [运行资本](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/SIMULATION.md#verify-initialize) |
| [PF-43 核定模拟资金与卖出全量](modules/portfolio/SIMULATION.md#eligibility) | [运行资本](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/SIMULATION.md#verify-eligibility) |
| [PF-44 结算虚拟成交与尾量](modules/portfolio/SIMULATION.md#settle) | [经济根](database/PORTFOLIO.md#application) | [验收](modules/portfolio/SIMULATION.md#verify-settle) |
| [PF-45 固定模拟经济结果](modules/portfolio/SIMULATION.md#result) | [截止截面](database/PORTFOLIO.md#capital) | [验收](modules/portfolio/SIMULATION.md#verify-result) |

<a id="trading"></a>

### Trading　交易

[模块入口](modules/trading/README.md#functions) · [页面接口](modules/trading/README.md#http) · [原结果](modules/trading/README.md#receipt) · [数据分卷](database/TRADING.md#ownership) · [数据验收](database/TRADING.md#verify) · [开发与验证](modules/trading/README.md#development)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [TR-01 生成自动买入委托](modules/trading/EXECUTION.md#buy) | [请求](database/TRADING.md#request) | [验收](modules/trading/EXECUTION.md#verify-buy) |
| [TR-02 生成自动退出委托](modules/trading/EXECUTION.md#exit) | [请求授权](database/TRADING.md#request) | [验收](modules/trading/EXECUTION.md#verify-exit) |
| [TR-03 预览及确认人工全量卖出](modules/trading/EXECUTION.md#manual) | [本人操作](database/TRADING.md#operation) | [验收](modules/trading/EXECUTION.md#verify-manual) |
| [TR-04 核实交易条件与冲突](modules/trading/EXECUTION.md#check) | [影响范围](database/TRADING.md#impact) | [验收](modules/trading/EXECUTION.md#verify-check) |
| [TR-05 接纳并预占原请求](modules/trading/EXECUTION.md#accept) | [原请求与来源](database/TRADING.md#request) | [验收](modules/trading/EXECUTION.md#verify-accept) |
| [TR-06 确定实盘客户订单号](modules/trading/DISPATCH.md#number) | [客户号](database/TRADING.md#request) | [验收](modules/trading/DISPATCH.md#verify-number) |
| [TR-07 认领一次发单或撤单](modules/trading/DISPATCH.md#claim) | [唯一认领](database/TRADING.md#claim) | [验收](modules/trading/DISPATCH.md#verify-claim) |
| [TR-08 复核并向传输层唯一交出](modules/trading/DISPATCH.md#handoff) | [实际交出](database/TRADING.md#claim) | [验收](modules/trading/DISPATCH.md#verify-handoff) |
| [TR-09 区分交出与外部结果](modules/trading/DISPATCH.md#outcome) | [事实版本](database/TRADING.md#revision) | [验收](modules/trading/DISPATCH.md#verify-outcome) |
| [TR-10 预览并确认单张撤单](modules/trading/CANCEL.md#manual) | [撤单](database/TRADING.md#cancel) | [验收](modules/trading/CANCEL.md#verify-manual) |
| [TR-11 登记和执行唯一取消](modules/trading/CANCEL.md#register) | [取消资格](database/TRADING.md#cancel) | [验收](modules/trading/CANCEL.md#verify-register) |
| [TR-12 保护已失效的自动委托](modules/trading/CANCEL.md#invalid) | [保护](database/TRADING.md#protection) | [验收](modules/trading/CANCEL.md#verify-invalid) |
| [TR-13 执行止损接管撤单](modules/trading/CANCEL.md#takeover) | [接管登记](database/TRADING.md#cancel) | [验收](modules/trading/CANCEL.md#verify-takeover) |
| [TR-14 归属订单与合并状态](modules/trading/FACTS.md#orders) | [真实订单](database/TRADING.md#order) | [验收](modules/trading/FACTS.md#verify-orders) |
| [TR-15 归并逐笔成交及更正](modules/trading/FACTS.md#fills) | [成交](database/TRADING.md#fill) | [验收](modules/trading/FACTS.md#verify-fills) |
| [TR-16 认列费用与补齐估值](modules/trading/FACTS.md#fees) | [费用](database/TRADING.md#fee) | [验收](modules/trading/FACTS.md#verify-fees) |
| [TR-17 接收原来源并确认分量](modules/trading/FACTS.md#merge) | [接收](database/TRADING.md#merge) | [验收](modules/trading/FACTS.md#verify-merge) |
| [TR-18 交付经济影响并核实应用](modules/trading/FACTS.md#delivery) | [经济交付](database/TRADING.md#delivery) | [验收](modules/trading/FACTS.md#verify-delivery) |
| [TR-19 接续新份额与原绑定](modules/trading/FACTS.md#binding) | [后续效果](database/TRADING.md#delivery) | [验收](modules/trading/FACTS.md#verify-binding) |
| [TR-20 查原请求和本人操作](modules/trading/QUERY.md#requests) | [原回执](database/TRADING.md#operation) | [验收](modules/trading/QUERY.md#verify-requests) |
| [TR-21 查看订单与取消进度](modules/trading/QUERY.md#orders) | [订单](database/TRADING.md#order) | [验收](modules/trading/QUERY.md#verify-orders) |
| [TR-22 查看成交、费用与应用](modules/trading/QUERY.md#fills) | [逐笔费用](database/TRADING.md#fee) | [验收](modules/trading/QUERY.md#verify-fills) |
| [TR-23 核查未明发撤与订单](modules/trading/RECOVERY.md#unknown) | [认领证据](database/TRADING.md#claim) | [验收](modules/trading/RECOVERY.md#verify-unknown) |
| [TR-24 接续旧责任与封闭执行](modules/trading/RECOVERY.md#closure) | [实际成员](database/TRADING.md#impact) | [验收](modules/trading/RECOVERY.md#verify-closure) |
| [TR-25 查看灾后交易保护](modules/trading/RECOVERY.md#disaster) | [独立保护](database/TRADING.md#protection) | [验收](modules/trading/RECOVERY.md#verify-disaster) |
| [TR-26 确认解除指定灾后保护](modules/trading/RECOVERY.md#release) | [解除依据](database/TRADING.md#protection) · [账户核验](modules/account/SOURCE.md#balance-check) | [验收](modules/trading/RECOVERY.md#verify-release) |
| [TR-27 查看实盘资格与当前动作](modules/trading/LIFECYCLE.md#admission) | [原操作](database/TRADING.md#operation) | [验收](modules/trading/LIFECYCLE.md#verify-admission) |
| [TR-28 为创建或首次启动准备依据](modules/trading/LIFECYCLE.md#prepare) | [影响范围](database/TRADING.md#impact) | [验收](modules/trading/LIFECYCLE.md#verify-prepare) |
| [TR-29 确认创建实盘周期](modules/trading/LIFECYCLE.md#create) | [创建回执](database/TRADING.md#operation) | [验收](modules/trading/LIFECYCLE.md#verify-create) |
| [TR-30 首次启动实盘判断](modules/trading/LIFECYCLE.md#start) | [首启回执](database/TRADING.md#operation) | [验收](modules/trading/LIFECYCLE.md#verify-start) |
| [TR-31 确认进入结束](modules/trading/ENDING.md#entry) | [进入依据](database/TRADING.md#operation) | [验收](modules/trading/ENDING.md#verify-entry) |
| [TR-32 核清旧执行与发撤先后](modules/trading/ENDING.md#paths) | [原交出](database/TRADING.md#claim) | [验收](modules/trading/ENDING.md#verify-paths) |
| [TR-33 本地核清结束条件](modules/trading/ENDING.md#review) | [原操作与回执](database/TRADING.md#operation) | [验收](modules/trading/ENDING.md#verify-review) |
| [TR-34 自动核实交接清单](modules/trading/HANDOVER.md#preview) | [交接成员](database/TRADING.md#impact) | [验收](modules/trading/HANDOVER.md#verify-preview) |
| [TR-35 确定独立订单与真实接手方](modules/trading/HANDOVER.md#orders) | [独立订单](database/TRADING.md#legacy-order) | [验收](modules/trading/HANDOVER.md#verify-orders) |
| [TR-36 自动完成结束交接](modules/trading/HANDOVER.md#confirm) | [最终回执](database/TRADING.md#operation) | [验收](modules/trading/HANDOVER.md#verify-confirm) |
| [TR-37 查看独立遗留订单](modules/trading/LEGACY.md#orders) | [订单责任](database/TRADING.md#legacy-order) | [验收](modules/trading/LEGACY.md#verify-orders) |
| [TR-38 为遗留处置补齐证据](modules/trading/LEGACY.md#prepare) | [补证结果](database/TRADING.md#operation) | [验收](modules/trading/LEGACY.md#verify-prepare) |
| [TR-39 整份限价卖出遗留资产](modules/trading/LEGACY.md#sell) | [唯一请求](database/TRADING.md#request) | [验收](modules/trading/LEGACY.md#verify-sell) |
| [TR-40 撤销已发遗留订单](modules/trading/LEGACY.md#cancel) | [原取消](database/TRADING.md#cancel) | [验收](modules/trading/LEGACY.md#verify-cancel) |
| [TR-41 取消确定未发的遗留请求](modules/trading/LEGACY.md#unsent) | [封闭证据](database/TRADING.md#claim) | [验收](modules/trading/LEGACY.md#verify-unsent) |
| [TR-43 核清后自动完成订单](modules/trading/LEGACY.md#complete) | [责任修订](database/TRADING.md#legacy-order) | [验收](modules/trading/LEGACY.md#verify-complete) |
| [TR-44 确认整份归还原币](modules/trading/LEGACY.md#return) | [归还回执](database/TRADING.md#operation) | [验收](modules/trading/LEGACY.md#verify-return) |
| [TR-45 归并跨截止事实](modules/trading/LATE-FACTS.md#route) | [原子范围](database/TRADING.md#part) | [验收](modules/trading/LATE-FACTS.md#verify-route) |
| [TR-46 接续迟到成交与新责任](modules/trading/LATE-FACTS.md#successor) | [交付与后继](database/TRADING.md#delivery) | [验收](modules/trading/LATE-FACTS.md#verify-successor) |
| [TR-47 核定周期清理范围](modules/trading/CLEANUP.md#inspect) | [依赖与影响](database/TRADING.md#impact) | [验收](modules/trading/CLEANUP.md#verify-inspect) |
| [TR-48 清理交易明细](modules/trading/CLEANUP.md#details) | [明细回执](database/TRADING.md#operation) | [验收](modules/trading/CLEANUP.md#verify-details) |
| [TR-49 彻底删除已结束周期](modules/trading/CLEANUP.md#entire) | [整删结果](database/TRADING.md#operation) | [验收](modules/trading/CLEANUP.md#verify-entire) |
| [TR-50 释放最后一处遗留依赖](modules/trading/CLEANUP.md#release) | [存续边界](database/TRADING.md#legacy-order) | [验收](modules/trading/CLEANUP.md#verify-release) |
| [TR-51 跨生命周期查原操作](modules/trading/QUERY.md#original) | [原结果](database/TRADING.md#operation) | [验收](modules/trading/QUERY.md#verify-original) |
| [TR-52 固定本场模拟规则](modules/trading/SIMULATION.md#model) | [模型依据](database/TRADING.md#fill) | [验收](modules/trading/SIMULATION.md#verify-model) |
| [TR-53 核定模拟成交条件](modules/trading/SIMULATION.md#eligibility) | [原来源](database/TRADING.md#fill) | [验收](modules/trading/SIMULATION.md#verify-eligibility) |
| [TR-54 按本轮价格直接成交](modules/trading/SIMULATION.md#direct) | [成交](database/TRADING.md#fill) | [验收](modules/trading/SIMULATION.md#verify-direct) |
| [TR-55 交付模拟成交与费用](modules/trading/SIMULATION.md#settle) | [费用](database/TRADING.md#fee) | [验收](modules/trading/SIMULATION.md#verify-settle) |
| [TR-56 核实模拟原效果与截止](modules/trading/SIMULATION.md#close) | [截止截面](database/PORTFOLIO.md#capital) | [验收](modules/trading/SIMULATION.md#verify-close) |

<a id="backtest"></a>

### Backtest　历史回测

[模块入口](modules/backtest/README.md#functions) · [页面接口](modules/backtest/README.md#http) · [原结果](modules/backtest/README.md#receipt) · [数据分卷](database/BACKTEST.md#ownership) · [数据验收](database/BACKTEST.md#verify) · [开发与验证](modules/backtest/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [BT-01 查看数据集](modules/backtest/DATASET.md#list) | [集合](database/BACKTEST.md#dataset) | [验收](modules/backtest/DATASET.md#verify-list) |
| [BT-02 创建独立历史数据集](modules/backtest/DATASET.md#create) | [原获取](database/BACKTEST.md#dataset) | [验收](modules/backtest/DATASET.md#verify-create) |
| [BT-03 核验并发布完整数据集](modules/backtest/DATASET.md#publish) | [整集清单](database/BACKTEST.md#block) | [验收](modules/backtest/DATASET.md#verify-publish) |
| [BT-04 整理数据集名称和说明](modules/backtest/DATASET.md#metadata) | [元数据](database/BACKTEST.md#dataset) | [验收](modules/backtest/DATASET.md#verify-metadata) |
| [BT-05 取得固定历史输入](modules/backtest/DATASET.md#access) | [持久引用与短读者](database/BACKTEST.md#reference) | [验收](modules/backtest/DATASET.md#verify-access) |
| [BT-06 选择测试范围和策略](modules/backtest/TASK.md#select) | [批次条件](database/BACKTEST.md#task) | [验收](modules/backtest/TASK.md#verify-select) |
| [BT-07 确认并登记多策略任务](modules/backtest/TASK.md#register) | [登记](database/BACKTEST.md#task) | [验收](modules/backtest/TASK.md#verify-register) |
| [BT-08 查看任务与子运行进度](modules/backtest/TASK.md#progress) | [子运行](database/BACKTEST.md#run) | [验收](modules/backtest/TASK.md#verify-progress) |
| [BT-09 领取并初始化子运行](modules/backtest/TASK.md#claim) | [执行槽](database/BACKTEST.md#backtest-slot) | [验收](modules/backtest/TASK.md#verify-claim) |
| [BT-10 取消单项或整批任务](modules/backtest/TASK.md#cancel) | [原操作](database/BACKTEST.md#operation) | [验收](modules/backtest/TASK.md#verify-cancel) |
| [BT-11 推进历史时间](modules/backtest/EXECUTION.md#clock) | [位置](database/BACKTEST.md#run) | [验收](modules/backtest/EXECUTION.md#verify-clock) |
| [BT-12 完成历史位置与正式轮](modules/backtest/EXECUTION.md#position) | [段界与计数](database/BACKTEST.md#run) · [原动作](database/TRADING.md#fill) · [未成交去向](database/TRADING.md#operation) | [验收](modules/backtest/EXECUTION.md#verify-position) |
| [BT-13 处理资源让出与执行中断](modules/backtest/EXECUTION.md#failure) | [槽与代次](database/BACKTEST.md#backtest-slot) | [验收](modules/backtest/EXECUTION.md#verify-failure) |
| [BT-14 终结子运行](modules/backtest/EXECUTION.md#finish) | [可靠截止](database/BACKTEST.md#run) · [固定经济结果](database/PORTFOLIO.md#capital) | [验收](modules/backtest/EXECUTION.md#verify-finish) |
| [BT-15 查看单项成绩](modules/backtest/RESULT.md#detail) | [结果](database/BACKTEST.md#run) | [验收](modules/backtest/RESULT.md#verify-detail) |
| [BT-16 统计买入信号与实际买入](modules/backtest/RESULT.md#buys) | [统计](database/BACKTEST.md#run) | [验收](modules/backtest/RESULT.md#verify-buys) |
| [BT-17 统计卖出表现和剩余持仓](modules/backtest/RESULT.md#sells) | [结果依据](database/BACKTEST.md#run) | [验收](modules/backtest/RESULT.md#verify-sells) |
| [BT-18 比较同一任务的策略](modules/backtest/RESULT.md#compare) | [比较](database/BACKTEST.md#run) | [验收](modules/backtest/RESULT.md#verify-compare) |
| [BT-19 复用原测试设置](modules/backtest/RESULT.md#reuse) | [固定条件](database/BACKTEST.md#task) | [验收](modules/backtest/RESULT.md#verify-reuse) |
| [BT-20 删除完整回测任务](modules/backtest/CLEANUP.md#task) | [删除进度](database/BACKTEST.md#operation) | [验收](modules/backtest/CLEANUP.md#verify-task) |
| [BT-21 删除数据集正文](modules/backtest/CLEANUP.md#body) | [文件清理](database/BACKTEST.md#block) | [验收](modules/backtest/CLEANUP.md#verify-body) |

<a id="shadow"></a>

### Shadow　实时模拟

[模块入口](modules/shadow/README.md#functions) · [页面接口](modules/shadow/README.md#http) · [原结果](modules/shadow/README.md#receipt) · [数据分卷](database/SHADOW.md#ownership) · [数据验收](database/SHADOW.md#verify) · [开发与验证](modules/shadow/README.md#delivery)

| 功能与正文 | 数据依据 | 就地验收 |
| --- | --- | --- |
| [SH-01 查看实时模拟资格](modules/shadow/CYCLE.md#current) | [活动头](database/SHADOW.md#shadow-active) | [验收](modules/shadow/CYCLE.md#verify-current) |
| [SH-02 确认创建模拟周期](modules/shadow/CYCLE.md#create) | [创建](database/SHADOW.md#cycle) | [验收](modules/shadow/CYCLE.md#verify-create) |
| [SH-03 首次启动实时模拟](modules/shadow/CYCLE.md#start) | [启动](database/SHADOW.md#cycle) | [验收](modules/shadow/CYCLE.md#verify-start) |
| [SH-04 控制模拟运行与切换策略](modules/shadow/CYCLE.md#control) | [控制边界](database/SHADOW.md#cycle) | [验收](modules/shadow/CYCLE.md#verify-control) |
| [SH-05 取得本轮实时输入](modules/shadow/EXECUTION.md#inputs) | [执行资格](database/SHADOW.md#cycle) · [待截取与首次 F](database/STRATEGY.md#runtime) | [验收](modules/shadow/EXECUTION.md#verify-inputs) |
| [SH-06 推进模拟交易和持仓](modules/shadow/EXECUTION.md#dispatch) | [执行依据](database/SHADOW.md#cycle) · [原候选](database/STRATEGY.md#candidate) · [逐笔成交](database/TRADING.md#fill) · [去向](database/TRADING.md#operation) | [验收](modules/shadow/EXECUTION.md#verify-dispatch) |
| [SH-07 办理人工操作](modules/shadow/EXECUTION.md#manual) | [操作域](database/SHADOW.md#operation) | [验收](modules/shadow/EXECUTION.md#verify-manual) |
| [SH-08 观察当前周期与判断日志](modules/shadow/EXECUTION.md#monitor) | [当前状态](database/SHADOW.md#cycle) | [验收](modules/shadow/EXECUTION.md#verify-monitor) |
| [SH-09 断线与重启后接续](modules/shadow/EXECUTION.md#restart) | [代次](database/SHADOW.md#cycle) | [验收](modules/shadow/EXECUTION.md#verify-restart) |
| [SH-10 正常结束模拟周期](modules/shadow/ENDING.md#normal) | [结束意图](database/SHADOW.md#operation) | [验收](modules/shadow/ENDING.md#verify-normal) |
| [SH-11 确认异常结束](modules/shadow/ENDING.md#abnormal) | [异常关联](database/SHADOW.md#operation) | [验收](modules/shadow/ENDING.md#verify-abnormal) |
| [SH-12 查找已结束周期](modules/shadow/RESULT.md#history) | [终态](database/SHADOW.md#cycle) | [验收](modules/shadow/RESULT.md#verify-history) |
| [SH-13 查看固定成绩与干预记录](modules/shadow/RESULT.md#detail) | [截止依据](database/SHADOW.md#cycle) · [原经济截面](database/PORTFOLIO.md#capital) | [验收](modules/shadow/RESULT.md#verify-detail) |
| [SH-14 删除完整模拟周期](modules/shadow/RESULT.md#delete) | [删除进度](database/SHADOW.md#operation) | [验收](modules/shadow/RESULT.md#verify-delete) |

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
