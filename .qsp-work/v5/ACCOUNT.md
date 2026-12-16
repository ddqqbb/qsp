# 账户工作记录

**窗口 B · 第二阶段 · 整体核查完成，三项待本人决定**　[正式手册的 16 项功能][all] · [核查进度](#核查进度) · [返回双窗口入口][entry]

| 功能 | 状态 | 要点 |
| --- | --- | --- |
| [解绑时的公共 BNB](#解绑时的公共-bnb) | 🟡 待定 ① | 建议核清所有相关责任后，允许无负担的 BNB 留在原账户。 |
| [确认时余额过期](#确认时余额过期) | 🟡 待定 ② | 建议解绑或解除单项灾后保护时，允许本人明确授权补读一次。 |
| [严重故障后的原周期](#严重故障后的原周期) | 🟡 待定 ③ | 建议有证才续，不承诺重建损坏的实盘周期。 |
| [账户状态与页面刷新](#账户状态与页面刷新) | ✅ 已确认 | 普通刷新读本地，「刷新实际资产」才请求交易所余额。 |
| [激活与更新密钥](#激活与更新密钥) | 🟢 保留 | 同一入口核对专属子账户。密钥只在本次进程内使用。 |
| [停用与安全解绑](#停用与安全解绑) | 🟢 保留 | 随时可停用。换账户要先安全解绑。 |
| [实际资产与缺口](#实际资产与缺口) | ✅ 已确认 | 区分数量不足、资金被占和证据不足，只限制受影响的动作。 |
| [交易前核验](#交易前核验) | 🟢 保留 | 按需取证，同次可复用，实际发送前再核。 |
| [原订单与成交交付](#原订单与成交交付) | ✅ 已确认 | 观察和交付合表，接收、入账和责任结清分别核实。 |
| [周期清理与共享证据](#周期清理与共享证据) | ✅ 已确认 | 只清已无依赖的部分，不能拆开的证据如实说明。 |
| [断线与重启](#断线与重启) | 🟢 保留 | 短断线核清后可继续。重启须重新激活并逐运行确认。 |

**待定**只列建议，未获本人确认前沿用原规则。**已确认**按原范围承接 V5 决议。**保留**沿用现行设计。尚未实施，工程未验证。

## 待确认的调整

### 解绑时的公共 BNB

**① 待定 · 业务与资金安全**　[现行安全解绑][detach]要求核清公共 BNB 储备并证明实际退出。其他已证无关的非受管资产可以留下。[公共 BNB][bnb]按实际余额观察，未计入运行净值。即使已经没有订单或待扣费用，少量剩余 BNB 仍需按储备退出处理。

**建议允许留下已证无相关负担的公共 BNB。** 仅取消这部分储备必须实际退出的条件。本人确认前列明币种、余额和留在原账户的影响。解绑不卖币、不划转、不把余额带到新账户。同一账户再绑定时沿用原身份和防重依据，按当前可靠余额重新观察，不重复入账。

<details>
<summary>什么情况下仍然不能解绑</summary>

- 所有相关实盘周期、原请求和可能已发出的指令、遗留订单及无挂单的遗留资产，仍逐项核清。原受管资金、基础币和尾量的退出条件不变。
- 完整核对 BNB 可用量、锁定量、实际扣费、未入账费用、相关占用及外部订单影响。仍有相关锁定、已有成交可能漏记费用、证据缺失或确认后条件变化，均不能按此例外放行。不设小额豁免。
- 例如只剩 0.003 BNB，锁定为零且上述责任均已核清，建议准许保留。相同余额但有一笔成交的实扣费用未知，仍不能解绑。这里的数量只用于举例。
- 收益是省去处理无负担余额的步骤。代价是解绑后由本人自行管理余币，QSP 不能再用该绑定继续查询。后到事实按原账户核实，不转给新账户。保留原方案则继续要求实际退出。涉及 AC-09-T29、[TR-34][tr34] 的 T05 和 [Portfolio 绑定核验][pbind]。

</details>

### 确认时余额过期

**② 待定 · 操作与私有读取权限**　[安全解绑][tr34]和[解除单项灾后保护][tr36]当前都只核已有证据。若依赖余额和锁定量，其有效期从请求开始算，必须严格小于 5 秒。本人读完说明时可能已过期，需要另行取证。这里的 5 秒与已取消的页面轮询无关。

**建议把阅读时间和余额有效期分开。** 预览仍只读本地，标明数据时点。只有原操作对象、范围及影响已明确，其他必要条件已证，仅余额时效不足时，才提供「刷新余额并解绑」或「刷新余额并解除本项保护」。两种操作互不授权。本人明确选择后，按原操作补读一次，再核全部条件。刷新成功本身不能解除保护。

<details>
<summary>一次确认可以用到什么时候</summary>

1. 将本人的选择限定在原会话、账户、操作、准确目标、影响和有效确认期限内。过期的预览或确认必须重做。缺少原依据、绑定改变、保护原因不明、无合法读取权限或恢复环境不可信时，不提供这条路径。已有证据有效就直接复核。
2. 先查原操作结果，再按既有 [AC-05][jobs] 在最终写事务与业务锁外取证，共用原限额与退避。只允许这次明确的余额读取，不自动激活、重试、追查全历史或持续刷新。停用和其他禁止读取的条件始终优先。
3. 新旧相关数量、锁定、权限、成员、责任及影响必须一致并可核实。只有本次读取时间和对应证据版本更新，才可沿用原确认并关联新证据。提交前在同一事务重新核完整范围及有效期。实质变化重列影响、重新确认。读取失败、已过期或无法证明一致则不执行，提交结果未知先查原结果。
4. 省去在几秒内来回切页的操作。代价是这两个明确动作可能多一次私有读取和等待。保留原方案则继续单独刷新。调整涉及 AC-09、AC-20、AC-22、TR-34、TR-36。普通确认、预览、页面读取及原结果查询都不增加隐式取证，其他时限及解除门槛不变。

</details>

### 严重故障后的原周期

**③ 待定 · 恢复范围**　[现行灾后规则][proof]已允许在证据不足时长期禁止真实发单和撤单，也不承诺能发现任意静默回退。仍待本人决定是否放弃严重故障后原实盘周期一定能接续的保证。

**建议只在证据完整时接续原周期，不承诺重建损坏的实盘周期。** 继续核清原单、成交、费用、资金归属及遗留责任。无法证明原授权、持仓成本、风险状态或订单编号连续性时，保留现场和可核事实，不用当前余额拼回周期。这样省去专门的重建流程，代价是严重损坏的周期可能永久无法续跑，相关实盘也可能长期不可用。

<details>
<summary>旧备份恢复后如何判断</summary>

例如恢复上午的备份，下午可能已下单。即使当前余额相同、活动订单为空，也不能证明下午未发单。原请求、可能发送、成交、扣费及经济应用仍须按原身份查证。

- 能证明原数据连续、旧执行路径已封闭、真实出口唯一、原编号及 `clientOrderId` 不复用，且所有必要责任和风险状态可信时，由 Trading 核验并由本人单独确认解除准确原因。已核清归属且受保护的存续挂单可继续存在。解除本身不发撤，仍须分别满足账户、风险及逐运行恢复条件。
- 不能证明时，受影响范围内连人工撤单也禁止。仅在安全条件允许时读证据、继续处理已证事实。不能用强制结束、清库、换钥、另开周期或转交遗留管理绕过限制。无法证明范围独立时按共享影响保护。
- 如希望额外支持恢复损坏周期，须另定能保存和还原哪些授权、经济及策略证据，评估与完整删除目标的冲突。当前不引入独立防回退账本，普通重启、短断线和两类模拟均不在此取舍内。

</details>

[回到功能表](#账户工作记录)

## 账户与密钥

### 账户状态与页面刷新

**已确认**　按 [Market 的页面规则][market]取消账户页面推送（AC-21）和统一 5 秒轮询。打开、恢复可见、主动刷新页面或操作后按需读本地，显示数据时点。交易所私有订单事件、后台事实核查和有限的原操作结果查询保留。

| 本人操作 | 实际效果 |
| --- | --- |
| 查看或刷新页面 | 读取本地状态。分列绑定、是否激活、读取与交易权限、资产时点和限制原因。 |
| 刷新实际资产 | [AC-17][manual] 明确请求一次完整余额。没有运行也能操作，须有合法读取权限。 |
| 查询上次结果 | [AC-12][status] 查安全操作，[AC-18][result] 查原刷新结果。原操作成功不保证现在仍有效。 |

**等价整理（C）**　原操作处就地显示结果。刷新时分列是否取得新余额、数据时点、限制和待核原因。最近可靠值保留原时间，当前缺证单独提示。重复点击或回包丢失先核原操作，不重发敏感输入，不新增结果中心。

### 激活与更新密钥

**保留**　只绑定本人一个专属现货子账户。首次、重启后激活和同账户更新共用[同一流程][activate]。本人输入离线保管的加密记录和密码，核对实际身份与影响，再确认。新密钥验证失败不替换原有效密钥，切换结果未知时先限制使用。

<details>
<summary>身份验证、内存与会话保护</summary>

- [AC-02][identity] 分别核交易所、环境、稳定 UID、主子关系及实际权限。候选只允许有限只读验证。不接收主账户密钥及超出范围的权限，不以试单或试撤验证。激活不授权资金、不启动运行。
- [AC-08][secrets] 保留固定认证格式、一个有效内存槽、一个限时候选和原 120 秒总期限。密码、密钥、加密记录和可恢复材料不持久化，不进日志或备份。取消、会话失效或超时封闭未完成候选。关闭浏览器不停止已合法运行的后台。
- 本机同源本人会话及多窗口共用规则保持。更新核所有活动、待启动、结束中和遗留责任。同 UID 不重置原订单、费用、占用、授权、风险或限额。旧响应可证明原事实，不能刷新新密钥资格。模拟和回测不接触真实凭据、私有账户或发撤通道。

</details>

### 停用与安全解绑

**保留**　[停用][disable]立即禁止本程序用当前密钥及候选发起新的私有读、发单或撤单。无须先处理完订单，数据库故障也不能恢复已撤销的资格。已发出的请求和交易所挂单仍可能成交。

[解绑][detach]是更换账户前的独立操作。先核清原绑定相关的运行、订单、费用、资金、遗留及旧执行权限，再由本人确认。停用、周期结束、删除历史都不能代替解绑。解绑不代为撤单、清仓、转账、删除历史或吊销交易所密钥。两项拟调整见[①](#解绑时的公共-bnb)和[②](#确认时余额过期)。

## 资产与交易事实

### 实际资产与缺口

**已确认**　[Account][assets] 只提供可信的完整资产快照和必要来源证据。[Portfolio][capital] 核算受管归属、占用、缺口和可用量。Trading 核查原单、成交和费用。普通外部转入转出只反映在实际余额中，不建立差异账、来源认领、人工变化确认或混用解除流程，不改本金、持仓和收益。

<details>
<summary>例子 · 账户有 0.07 BTC，两笔责任共需保护 0.08 BTC</summary>

| 情形 | 如何处理 |
| --- | --- |
| 活动持仓和遗留资产各 0.04 BTC，实际共 0.07 BTC | 可比且无其他负担时缺口 0.01 BTC。限制增加该币持仓，不按比例减记。 |
| 选中活动持仓，需卖 0.04 BTC | 先保护遗留 0.04 BTC，只余 0.03 BTC。按 [V5 活动持仓][active] 的整份规则拒绝，不自动缩量，人工锁定也一样。 |
| 改为处理遗留资产 | 先保护活动 0.04 BTC。按[遗留操作][legacy]，本人可在 0.03 BTC 上界内选择合法数量，仍须满足费用、占用和交易规则。归还只可整笔核清后办理。 |
| 总量足够但已锁定 | 显示实际占用。能证明是同一笔预占才去重。 |
| 资产响应不完整或成交尚未反映，无法比较 | 保留原可靠值并标明待核，不把未返回币种填零，不报假缺口。 |

实际总量为可用量加锁定量。可比时缺口为应保护量减总量的正差额。按依赖核 USDT、基础币和 BNB，独立有证的退出、准确撤单及既成事实分别处理。补足后下次合法核验重判，不补发旧指令，不解除人工暂停或风险限制。

</details>

### 交易前核验

**保留**　[按需读取][source]用于真实交易候选、明确刷新、初始化、账户验证和必要的原责任核查、交接、遗留操作及灾后取证。未形成真实交易候选的策略轮、行情、预览和余额事件不触发余额读取。余额事件只使相关证据失效。

同一次仍有效的证据可复用，接纳及实际发送前分别核验。准确撤单只核自身所需条件。本人限价卖出、遗留整笔归还和未发送请求的本地取消分别核验。归还只改内部归属。未发请求须先证实没有发出且已封闭发送路径。

<details>
<summary>时效、共用限额与缺页</summary>

- [AC-03][fresh] 从真实请求开始计时，余额和锁定量小于 5 秒、权限小于 60 秒、费率和交易规则小于 5 分钟。到点即失效。这些是现行待验证设计值。时钟不可信、换代或相关新事实出现时，不能凭时间未到放行。
- 复用 [AC-05][jobs] 的单账户一项活动读取工作、一个在途请求及共享限额。换密钥、重启和重复点击不重置已用额度或等待。按原单核必要分页，缺页、同刻满页无法继续、断流或迟到时保留未证范围，不跳过旧挂单。
- 只为准确动作提供短期签名材料，Trading 负责唯一的真实发送出口。原请求占用不可重新领取。结果未知、查无订单或空列表都不能单独证明未发出。已证成交和实扣费用照实接收，历史实扣 BNB 手续费折算依 [Market][fee]。

</details>

### 原订单与成交交付

**已确认，尚未写入正式设计**　把 `account_delivery` 合入 `account_observation`。每个观察修订最多对应一份交给 Trading 的父交付。原观察正文与来源版本不随交付状态改变。余额快照不产生经济交付。

<details>
<summary>合表后仍须保留哪些证据</summary>

- 复用 `observation_id`、`source_revision`、`account_id` 和固定目标 TRADING。保留原交付键、完整范围、实际影响、状态、接收和确认凭据、确认时间、独立交付版本、待交检索及原来源时效。
- [AC-01][deliver] 与 [TR-03][merge] 保持原顺序。Trading 归并与 Portfolio 待应用影响在同一事务登记。全部必要子范围可靠接收、未决责任已承接后，释放原锁再按原交付确认。部分接收不整页确认，旧确认不清新修订，结果未知查原键。确认接收不代表经济已应用或责任已结清。重复交付不重复入账。
- 原十表分析中其余八张保留，归并回执、子范围和事实版本仍有多对多关系。按这一次调整单算，账户详细表 9 → 8，全册 73 → 72，非 V5 最终表数。隔离或并发安全未能证明时保留原设计并报告。

</details>

### 周期清理与共享证据

**已确认方向，尚未实施**　按 [Portfolio 的清理目标][cleanup] 和 [Trading 的删后处理][after] 核实当前依赖。同一原始页涉及多个周期时，优先拆成能独立验证的部分。最后依赖结清时清理无用的专属观察、交付、修订和相关回执，不另存等量档案。

仍在使用的账户身份、当前余额、独立安全依据、未清责任和防重证据继续保护。共享内容不能安全拆分时说明保留范围和原因，不报已全清。清理不要求为无关历史重新激活，不能恢复旧授权或重建已删周期。

### 断线与重启

**保留**　同一进程短断线，核清缺失事实且授权仍有效时从下一合法时点继续。程序重启先恢复可信状态，内存密钥为空。实盘须本人重新激活账户，再逐个确认哪些运行可以恢复自动判断。已存事实可继续处理，原挂单按原身份核查，不补旧判断或自动发撤。备份、克隆及连续性不明的情况见[③](#严重故障后的原周期)。

## 核查进度

2026-12-16　本人已启动 B 的 Account 业务梳理。核对 [main 正式基线][base] 的账户目录、来源、安全、恢复、共同设计与相关模块。按主定义核得 16 项功能、408 个验收编号。只完成业务与文档核查，未执行工程测试。

**下一步**　本人可一并决定①②③或分项保留。确认跨窗口影响前复核有效记录，有冲突交本人决定。取舍明确后提交一次 Account 小结，获认可后同步回读并停写，等 A 接收。本轮只维护 B 的本文件，未启动 Portfolio 或 Backtest。

<details>
<summary>正式编制时需要联核的地方</summary>

- [SYSTEM 的旧直交描述][oldsys]及 DATABASE 的[双目标说明][olddb]、[关系图][graph]、[确认规则][ack]与[账户数据定义][db]不一致。按已确认的单一 Trading 目标整理字段、图和验收。保留 Portfolio 合法只读账户证据，以及 [TR-12][close] 核实无成交原责任后由 Portfolio 按证据释放确定未用的占用，不恢复普通外部流水。
- 更新 AC-21 及旧轮询引用，保留身份校验、会话到期、脱敏、迟到响应和原结果查询保护。清理 AC-07 等退役引用，不恢复旧的资金认领功能。活动持仓部分卖出旧例同步核 AC-22-T08、PF-05 及交易验收，保留遗留资产的独立数量规则。
- [AC-11][restart]、[AC-20][disaster]、TR-36、[策略恢复][resume] 与资金归属分别核实。原 R13 各阶段已验收，整体未最终验收。完整删除与后续联合核查仍在 V5 范围内。

</details>

<details>
<summary>工程待验与恢复依据</summary>

- **身份与来源**　独立获准后核真实账户身份、权限、费率、过滤规则、资产完整性、分页和事件覆盖。验证遗漏币种、同刻满页、重连、限流及证据恰好过期。
- **资金与并发**　验证余额与受管责任是否可比、跨周期共用证据拆分、合表后扫描和修订隔离。覆盖部分接收、确认丢失、旧响应晚到、删除竞争及未知提交，检查不重复入账、不漏限制。
- **安全与恢复**　验证密钥内存及会话保护、同一文件多句柄与唯一进程、停用和发送竞争、备份回退、旧路径封闭和编号不复用。缺证维持相应限制。保留 [WORKFLOW][flow]、[工程待验][verify] 中适用专项及审查说明、B-01～04 P0、B-05、N/SEC、E05、回测集中增量审核及[实盘启用门槛][gate]。
- **读写范围**　唯一入口为 [work/checkpoint][entry]。本轮复核 A 的 `85bbf04`（入口及六份有效记录），B 的交接起点 `112be08`，原 Account Blob `6d44c213a6bf7ae9de7671817b114d0cb5840043`。正式依据只取 main。未授权改正式手册、建 docs/v5、独立审核、工程、DDL、实验或真实账户及交易操作。

</details>

[回到功能表](#账户工作记录) · [返回双窗口入口][entry]

[entry]: https://github.com/ddqqbb/qsp/blob/work/checkpoint/.qsp-work/ROLLING-CHECKPOINT.md#进度与分工
[base]: https://github.com/ddqqbb/qsp/tree/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs
[all]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/README.md#functions
[detach]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SECURITY.md#safe-detach
[bnb]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/CAPITAL.md#pf-07
[tr34]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/ACCOUNT-BINDING.md#tr-34
[pbind]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/CAPITAL.md#binding-public-cut
[tr36]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-36
[jobs]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SOURCE.md#ac-05
[proof]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#disaster-continuity-proof
[market]: https://github.com/ddqqbb/qsp/blob/work/checkpoint/.qsp-work/v5/MARKET.md#行情页面与刷新
[manual]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SOURCE.md#ac-17
[status]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SECURITY.md#ac-12
[result]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SOURCE.md#ac-18
[activate]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SECURITY.md#ac-13
[identity]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SECURITY.md#ac-02
[secrets]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SECURITY.md#ac-08
[disable]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SECURITY.md#ac-15
[assets]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/RECOVERY.md#ac-22
[capital]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/portfolio/CAPITAL.md#pf-05
[active]: https://github.com/ddqqbb/qsp/blob/work/checkpoint/.qsp-work/v5/PORTFOLIO.md#活动持仓人工卖出
[source]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SOURCE.md#ac-04
[fresh]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SECURITY.md#execution-freshness
[fee]: https://github.com/ddqqbb/qsp/blob/work/checkpoint/.qsp-work/v5/MARKET.md#实盘实扣-bnb-手续费的历史折算
[deliver]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/SOURCE.md#ac-01
[merge]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/FACTS.md#tr-03
[cleanup]: https://github.com/ddqqbb/qsp/blob/work/checkpoint/.qsp-work/v5/PORTFOLIO.md#实盘周期历史及遗留清理
[after]: https://github.com/ddqqbb/qsp/blob/work/checkpoint/.qsp-work/v5/TRADING.md#删除后的查询与费用更正
[oldsys]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/02-SYSTEM.md#L241
[olddb]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/03-DATABASE.md#L3414-L3417
[graph]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/03-DATABASE.md#L3495
[ack]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/03-DATABASE.md#L3557
[db]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/03-DATABASE.md#account-data
[close]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-12
[restart]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/RECOVERY.md#ac-11
[disaster]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/account/RECOVERY.md#ac-20
[resume]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/CONTROL.md#st-22
[flow]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/06-WORKFLOW.md#checkpoint
[verify]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#open-items
[gate]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#real-gate
[legacy]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LEGACY.md#tr-25
