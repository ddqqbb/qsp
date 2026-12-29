# 系统｜本人会话与工作窗口

[系统目录](../02-SYSTEM.md#functions) · [本机配对及本人会话](#session) · [公共首页与系统状态](#home) · [固定交易对工作窗口](#window) · [功能索引](../01-INDEX.md#system)

[访问矩阵与时限](../02-SYSTEM.md#access) · [读取与通知](UPDATES.md#read) · [实际授权验证](../verification/SAFETY.md#session)

<a id="session"></a>

## SYS-02　本机配对及本人会话

**首次打开。** 浏览器从本机固定地址加载引导。本人从可信本机终端读取 `issueCode` 本次给出的码，在本机页面提交。已配对的新页先核当前会话。未配对只能看必要静态引导，不返回交易对、账户、安装状态或故障细节。更换码只废旧码，直到新配对真正成功才替换已生效会话。

`verifyLocalRequest` 按[共同矩阵](../02-SYSTEM.md#access)核实际协议、主机、端口及来源。只绑定配置的 `127.0.0.1`。无 Origin 的本机只读仍须无跨源证据并符合读取权。所有 POST 含配对、退出、预览和临时需求都要求准确 Origin、JSON 和所属上下文防伪校验。不能依赖同站、转发头或前端按钮隐藏。以下 `U` 为 `/api/system`，时间用 UTC 微秒，代次、修订和标识无损传递。

| 路径 | 输入与输出 | 原子边界 |
| --- | --- | --- |
| GET `U/pairing` | `pairingContext` 为未配对浏览器给短期预会话绑定、`csrf,expiresAtUs`。已配对按现有会话读取 | 不交付码或正式授权，不续会话，不给别的预会话使用 |
| POST `U/pair` | `exchangeCode` 取原预会话、绑定防伪值和 `code`。成功由 Cookie 交付会话。响应含 `sessionGeneration,csrf,idleExpiresAtUs,absoluteExpiresAtUs` | 在同一短保护下核原上下文、期限、次数及码，消费一次、替换唯一会话及 CSRF 并使旧权失效。并发失败统一提示，按真实限制等待 |
| GET `U/session` | `readSession` 按当前 Cookie 核本人及进程。返回同形非秘密代次、两种期限与当前防伪上下文，无 Cookie 正文 | 401 回引导，禁止把陈旧授权自动续成新权 |
| POST `U/logout` | `revokeSession` 取当前会话、防伪值及 `expectedSessionGeneration`。返回已撤销的原代次和本次结果。撤销匹配的 Cookie 和交付 | 锁后重核原代次。过期、无权或旧代次不能撤销新会话。失联先遮蔽本页，重查会话，不推断已退出 |

### 防止旧页越权

1. `authorizeTarget` 在读取、敏感交付和实际命令授权点重核当前进程及实际来源、当前会话、窗口、用途、对象、动作及适用修订。后端按真正生效时间判超期。短预览同时绑定会话、原进程、目标和完整影响。仅本人有效交互可刷新闲置期限，不能延长绝对寿命。
2. 退出、置换或到期后，拒绝旧防伪值、预会话、确认及订阅。撤销依赖该会话的未发布候选，清临时输入、页面缓存和旧权限。已可靠登记的业务按原责任办理，已发布密钥按[账户状态](../modules/account/README.md#state)独立核。
3. 多页收到置换或退出答复顺序相反时，不凭最后一包、共享 Cookie 或跨窗消息判断当前人。会话交换按实际代次串行核实，任何迟到响应都不能在服务端恢复旧代或撤销新代。客户端凭据与当前代次不能对应时限制使用，重新核实或配对。历史恢复、从后台唤醒和新窗口先遮蔽旧内容，验证新范围后重读，不能重提旧命令。
4. 业务响应禁止公共缓存。配对码、防伪值、Cookie、离线密钥材料和密码均不得写入地址、业务表、持久表单、诊断或日志。按[临时秘密处理](../modules/account/SECURITY.md#secret)及时释放，实际平台残留须验证。

<a id="verify-session"></a>

**验收**

两个窗口同时提交同一码仅一次成功。换码前已配对页面可继续至置换成功，旧页在候选发布前失权不得发布。跨端口、字面 null、无 Origin 的 POST 和错预会话均拒绝。SSE 长开、页面定时器未运行也不得越过闲置期限。退出配对不代替停用密钥。

<a id="home"></a>

## SYS-03　公共首页与系统状态

GET `U/status` 调 `readAvailability`。返回 `bootId,revision,readAtUs,capabilities[],reasons[]`，每项列 `objectRef,readable,existingWork,allowedActions,unavailableReasons,asOf,revision`。后台核实中明示未核部分。必要全局行未证只给安全的受限范围。不给真实路径、敏感配置或交易所原响应。读取状态不触发访问外部服务或取得业务许可。

首页按区块打开，独立显示原时点、读取时点、处理阶段、缺项和可办动作。统一跳往已有业务入口，禁止以一个汇总结果取代各区块的实际权限。

| 本人要看或办理 | 权威来源与操作 |
| --- | --- |
| 账户与密钥 | [固定绑定和激活](../modules/account/README.md#state)。「换钥」先提示影响，确认前取消不变，确认停用后进入同账户激活。随后放弃或失败保持停用，成功后本人逐周期恢复实盘。验证中可取消候选或停用 |
| 公共资产 | [实际证据及归属](../modules/portfolio/README.md#public)。按币展开总量、锁定、保护、可用、未分配、缺口和未清责任。本人点击[刷新实际资产](../modules/account/SOURCE.md#balance)才发起普通刷新。进行中或待核只看原进度，不再排队。翻页和重载只读本地 |
| 活动实盘 | [原周期](../modules/portfolio/LIFECYCLE.md#cycles)与[资格](../modules/trading/LIFECYCLE.md#admission)。列待启、运行、暂停、结束中、待恢复、方向和时点。结束前预览影响并确认一次，之后查[自动交接进度](../modules/trading/ENDING.md#review)、阻断或报告。创建号未知查原操作。没有全局启停或批量恢复 |
| 实盘历史 | [冻结成绩](../modules/portfolio/RESULTS.md#history)及[比较](../modules/portfolio/RESULTS.md#comparison)。明细和摘要按原资格清理。不能借历史操作同币新周期 |
| 独立遗留 | [订单](../modules/trading/LEGACY.md#orders)和[份额](../modules/portfolio/LEGACY.md#assets)分栏，按原买入订单号及份额定位，含无单余仓。本人整份限价卖出或整份归还，订单核清自动完成。历史已清也可办理有依据的责任，不合并同币对象 |
| 设置与限制 | [行情管理](../modules/market/README.md#history)、[源策略文件](../modules/strategy/README.md#export)、[限制与解除](RECOVERY.md#fault)、独立的[初始化](RESET.md#reset)。故障提示不代选清空 |

首页实盘列表和周期详情按本周期的首启或恢复依据与当前激活代次显示待恢复。账户页只给当前资格、恢复要求和未清操作提示，不盘点全部周期。资产显示核 `balanceRevision` 及原时点，同额新证也按新版读取。

**资产读法。** 实际证据与应保护的业务归属同范围可比才合算。有责任无余额行也展示，完整覆盖及省略即零未证时不得填零。公共未分配、可授权上限及 [BNB 储备](../modules/portfolio/README.md#bnb)按原规则，不按当前页相加。只保留最近一次已结束刷新结果，失败显示原可信余额及其时间，无值显示「未取得」。当前交易证据按实际用途另核。外部增减不自动改仓、收益或本金。

<a id="verify-home"></a>

**验收**

总量 10,000、保护 6,000、锁定 500，锁定全重合或完全独立且无其他负担时上限分别为 4,000、3,500。未证重合不能选较高者。可信 BNB 恰 0.01 不报偏低。10:30 刷新失败仍显示 10:00 的可信余额并列失败。重读首页、展开详情的新增私有读取均为零。

<a id="window"></a>

## SYS-04　固定交易对工作窗口

1. `normalizeSymbol` 只在本人提交基础币后按[现货标识](../modules/market/README.md#status)核字符、长度和唯一规范形式。去首尾空白并规范大小写后，`btc` 对应 BTC/USDT。非法路径、歧义、其他计价、合约及杠杆拒绝。BNBUSDT 仅供适用公共用途。没有逐字请求、自动选币或全市场扫描。
2. `openWorkspace` 按本进程、有效会话和交易对优先唤起同币窗口，否则打开新页。允许并排及重复同币窗口。物理窗口数不参与业务资格。每个真实页面独立 `windowId,windowGeneration`，复制标签页不复制命令权和订阅。跨窗口只传导航目标和失效提示，核精确来源与真实接收方。换币回首页另开。
3. `resolveWorkspace` 先读 Market 状态，无依据显示待核。进入行情按[显式准备](../modules/market/README.md#prepare)办。停牌或下架仍可查有权历史与配置，已有图表不证明可交易。
4. `selectRun` 分清源策略、实盘周期、实时模拟周期、回测任务及子运行。按[完整路由](../02-SYSTEM.md#http)核币、用途和原 ID，Trading 与 Portfolio 的通用运行路径另核 symbol。切换对象先作废旧范围读、确认、订阅和临时输入，再读新范围。不得跟随活动头替旧页改目标。
5. 关页尽力释放本页临时需求。无关闭通知按会话、连接、窗口、代次和有界存活条件回收，先核其他使用者。切换显示不关原打印，断流不取消后台工作。

<a id="verify-window"></a>

**验收**

复制同币页面同时创建模拟，窗口可有两份，活动资格只有一份。旧周期结束再开同币周期，旧确认不能命中新对象。一个窗口关图，其他窗口和运行仍可持有原需求。回测等待页不透露其他交易对的队列详情。
