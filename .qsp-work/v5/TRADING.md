# 交易工作记录

**窗口 A · 第二阶段 · 两项调整及小结已获本人认可**　[模块小结](#模块小结) · [本轮决议](#本轮已确认的调整) · [正式目录 36 项][all] · [核查进度](#核查进度) · [返回模块列表](../ROLLING-CHECKPOINT.md#进度与分工)

| 功能 | 状态 | 要点 |
| --- | --- | --- |
| [本人撤销一张订单](#本人撤销一张订单) | ✅ 已确认 ① | 同一原单仅因已核实的成交减少余量，可沿用原确认，撤销全部未成交余量。 |
| [人工限价卖出的低价提醒](#人工限价卖出的低价提醒) | ✅ 已确认 ② | 生成确认单时判断一次，同一有效确认单内不随行情再提醒。 |
| [实盘创建与启动](#实盘创建与启动) | 已确认 | 核本金、单笔预算与金额止损。首次启动仍由本人决定。 |
| [买入与自动卖出](#买入与自动卖出) | 沿用 | 买入预占完整预算，止盈保护最低收益，止损保留固定限价。 |
| [活动持仓人工卖出](#活动持仓人工卖出) | 已确认 | 实盘与实时模拟均限单份全量。保留低价提醒及独立撤单。 |
| [止盈单与止损接管](#止盈单与止损接管) | 沿用 | 先证实具备替换条件，撤中有成交则按新事实重新判断。 |
| [发撤与结果未知](#发撤与结果未知) | 沿用 | 同一真实请求最多交给发送通道一次。未知先核原单。 |
| [逐笔成交与费用](#逐笔成交与费用) | 已确认 | 归并原始成交和实扣费用。历史 BNB 等值使用已确认的秒线规则。 |
| [实盘结束](#实盘结束) | 沿用 | 先封闭旧操作，再核最终影响，由本人确认交接。 |
| [遗留订单与资产](#遗留订单与资产) | 已确认 | 已发送与未发送分开处理。遗留资产可部分卖出，归还须整笔。 |
| [历史与清理](#删除后的查询与费用更正) | 目标已确认 | 两端各自清理，保留仍在使用的证据。删除方式的候选归 Portfolio。 |
| [模拟执行](#模拟执行) | 沿用 | 共同的限价判定，独立的时钟、订单与资金。 |
| [查询和通知](#查询和通知) | 已确认 | 请求、订单、成交、入账分开显示。公共页按需读本地。 |
| [账户与恢复](#账户与恢复) | B 协调 | 已核原三项及激活后的密钥权限决议。补充二至四由 B 维护。 |

## 模块小结

**本人已认可两项新版方案及 Trading 阶段小结。** 已完成 36 项有效功能和重点交易场景的业务核查。本轮选择已明确，尚未实施或工程验证。

- **实盘人工操作**　[单张撤单](#本人撤销一张订单)针对同一原单届时全部未成交余量。[低价提醒](#人工限价卖出的低价提醒)在生成卖出确认单时判断一次。两项均保留实际发撤前必需的权限、身份及交易条件核验。
- **买卖与资金**　沿用已确认的预算和金额止损校验。买入占用完整预算，未成交部分不补买。自动止盈保留最低收益条件，止损保留固定限价及接管前核验。活动持仓人工卖出限单份全部合法可卖量，独立遗留资产仍可部分卖出。
- **成交与异常**　同一真实请求最多发送一次。结果未知核原单。成交、费用、资金入账和占用释放分别核实。部分成交后按真实余量和剩余成本处理。模拟交易与真实账户隔离。
- **结束与清理**　保留进入结束和最终交接两次决定。旧执行路径封闭后，未清订单及资产独立承接。已清周期记录和遗留记录按各自实际依赖清理。

**跨模块事项**　[Account](#账户与恢复)已确认激活后的密钥权限规则。交易准备、主动停用后恢复与普通刷新记录由窗口 B 继续讨论。[Portfolio](#周期与遗留清理)负责清理选择及遗留保护额等事项。后续按各自获认可的结论联核。没有需要在 Trading 重复征询的项目。

## 本轮已确认的调整

两项均限实盘人工操作。确认仍绑定原会话、本人权限、操作身份、内容、有效期及目标。预览只读，重复提交先查原结果，不重复发撤。

### 本人撤销一张订单

**① 已确认「撤掉这张原单届时仍未成交的全部余量」。** [本人单撤][cancel]预览显示原单、已成交量、当前余量及撤单范围。确认时和真正发送前分别核实。仅因同一原单新增的可靠成交使余量减少，且其他必要条件不变时，沿用原确认。

例，预览时尚余 10，确认前已成交 5，可继续撤销该单余量，无须再确认 5。实际撤掉的数量可能更少，本人可能在撤单后才看到最新成交量。若已证全部成交或已结束且无可撤对象，显示真实原因，不再发撤。

**成交一半后撤单**　接上例，若撤成前又成交 1，最终成交 6、撤掉 4。不能自行指定只撤一部分、其余继续挂单。逐笔核实成交和费用，计算净款和剩余成本。原单、成交、费用及占用未核清时，不把预计余量拿去再卖。撤单确认的简化仅减少重复操作，后续处理规则不变。

- **活动持仓**　撤清后，余量沿用原卖出策略及原锁状态。原单不会自动重挂。周期运行中、自动卖出开启、持仓未锁定且条件满足时，下一合法判断可按实际余量和剩余成本产生新卖单。[止盈](https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/TAKE-PROFIT.md#st-38)按剩余成本换算适用金额目标，浮动追踪按真实变化处理。[止损](https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/strategy/STOP-LOSS.md#st-42)在部分成交改变依据后重新核定，不能沿用失效触发。本人另卖须按该份当前全部合法可卖量重新确认。
- **想暂停这笔的自动卖出**　可先用[人工锁](PORTFOLIO.md#人工锁与解锁)，再撤原单。锁定影响同一笔逻辑买入及后续到账，止盈和止损一并暂停。锁定本身不撤挂单。独立遗留资产不再由旧周期策略管理，撤单后继续独立处理。

<details>
<summary>适用订单、证据变化及失败处理</summary>

- 仅适用实盘中本人准确单撤及[独立遗留的远端单撤][legacyconfirm]。限同一受管原单、同账户和环境、同交易对、原周期或同一遗留对象、同方向及原量价。不含批撤、外部单、未发送请求的本地取消、自动保护撤单或止损接管。模拟仍用原全成或零成规则。
- 原预览和实际复核分别保留。只能接受原确认余量以内、能逐笔解释的单向减少及其直接结果。仍须核当前修订、归属、授权和竞争关系。余量增加、来源冲突、身份或其他影响改变、出现新的不确定性或保护失效，先停下核实，必要时重新预览。已有撤单在途先核原结果。
- 只撤这一张，不调保留额、不释放未清资金、不顺带卖出或重挂。登记后不替换原授权。已交给发送通道的只追查原结果。后到的成交和费用照实归并，不能把已登记或收到回执显示成已撤成。
- 正式编制时联核 TR-11-T01～05、TR-12、TR-24/25/31 的目标修订及原操作结果，覆盖正常部分成交、全成、状态回退、并发竞争、交接和响应丢失。

</details>

### 人工限价卖出的低价提醒

**② 已确认在生成卖出确认单时只判断一次。** 适用于实盘[活动持仓人工限价卖出][manual]与[独立遗留资产卖出][legacyprev]。

- 本人填好卖价进入确认时，读一次 [Market 已有的最新可信成交价][price]，同时显示价格与取价时间。达到提醒阈值时就在同一张确认单上提醒，由本人明确接受。仅提醒所需的参考价不可用时，仍须明确提示并由本人专门确认本次无法核实偏离。
- 同一张有效确认单内，之后行情涨跌或这笔参考价自然过期，都不再取价重算低价提醒，不再弹窗。未触发提醒的也一样。本人修改限价、可选数量、阈值或目标，确认单到期后重新确认，或另开新单时，均在生成新确认单时重新判断。重复提交同一操作只查原结果。
- **代价**　限价 96、阈值 5%，生成确认单时参考价 100，偏低 4%，无提醒。之后涨到 102，偏低约 5.88%，依然不再提醒。其他条件满足时按原限价委托。本人已接受确认期间跨过阈值不再提醒的取舍。

<details>
<summary>取价时点与仍须复核的条件</summary>

- 初次取价仍要求实际年龄上界严格小于 3 秒，不能用过期价。按原精确公式判断，达到阈值即提醒，阈值为零时任何低于参考价的限价都提醒。保留原价、时点、提醒结果与确认内容，不新增私有读取。
- 仅停止为本项提醒反复取价。真实接纳及发送前仍要核对原确认、本人权限、委托量价、可卖量、占用、费用支付与当前交易规则。若其他规则需要最新行情，仍须独立满足。关键条件变化按原规则限制，不能静默改价、缩量、延长确认或复活旧请求。本条限实盘人工卖出。模拟盘的[一次性提醒](SHADOW.md#人工卖出的低价提醒)按 Shadow 独立决议执行。
- 正式编制时联核 TR-10-T05～09、T19、TR-24/25 及 MK-19。核阈值等号、初次取价缺证、确认期间跨阈值、修改输入、确认过期和其他必要价格依赖失效。

</details>

## 现行及已确认的业务规则

### 实盘创建与启动

[创建][create]确定本次本金、预算、容量和独立策略快照。按 [Strategy 两项校验](STRATEGY.md#使用策略时的两项校验)，新建时单笔预算 ≤ 初始本金，启用的金额止损 < 单笔预算。后者也适用于换入策略。旧持仓和原买单晚到份额保留原卖出依据。建好后[首次启动][start]单独确认，防止初始化即开始自动交易。运行中不能改预算或容量。

### 买入与自动卖出

- **[买入][buy]**　实盘按合法卖一价向下对齐，按预算与步长取量，限价立即成交或取消（IOC）。[接纳][accept]时占用完整预算，只用本轮开始时及接纳时均可证的本金，不借轮内卖出回款。预算 500、可用本金 490 时不改买 490。零成交或部分成交均不补买，核清实际未用量后才释放。
- **[自动退出][exit]**　按单份全量提交持续有效的限价单（GTC）。止盈取可证收益底价和适用买一价中较高者，向上对齐后再核实际费用下的净收益。止损按原有效固定限价，不能为满足最小成交额抬价、缩量或改市价。市场跌穿时可能长期不成交，不能承诺最大实际亏损。

### 活动持仓人工卖出

按 [Portfolio 已确认规则](PORTFOLIO.md#活动持仓人工卖出)取代 TR-10 等处允许活动份额部分卖出的旧选择。仅选中一份，显示净余、按步长对齐的整份合法量和尾量，数量只读。整量不足或受限时不自动缩量或拆单。锁定不阻本人合法操作，卖出不解锁。实盘实际部分成交仍照实入账。

该份额已有未撤清的自动卖单时，卖出确认不含撤单授权。本人须另行确认撤销该单。若原单占用 10，撤中又成交 4，等责任和费用核清后，按实际可卖量重新预览并确认。不能拿撤单确认或旧卖出确认直接卖 6。不得合卖同笔其他份额、未来到账或独立遗留。

### 止盈单与止损接管

[止损接管][take]、保护失效时的安全撤单和本人单撤各核各自的授权。只有有效触发、同份自动止盈单、控制允许，且能证明仅解除这张单后原固定限价和全量可执行，才允许接管撤单。原单锁定 10、本地同笔占用 10，最多只释放 10。缺证不先撤。撤中成交先核新余量、费用与原责任，按合法新轮判断，不沿用旧数量、补发旧信号或擅撤人工单。

### 发撤与结果未知

[接纳][accept]、[实际发送][send]、[回执][receipt]、交易所成交和资金入账分别说明。即使能证明尚未发送，也须先封闭所有迟到路径才能[关闭原请求][recover]。已可能发送时保留占用和影响范围。重复点击、重启、超时和更换密钥不能获得第二次发送机会。

现行唯一真实出口、进程排他、不可重领的请求占用、原键防重、受控频率和有界核查继续有效。订单结果未知先核原单，不盲目重发。超时、服务端 5xx、撤单回执、查无订单或空活动单均不能单独证明责任已清。

### 逐笔成交与费用

由 Account 提供原始观察。按[原订单和成交身份][facts]区分环境、账户、交易对和执行用途。不能根据订单累计值推算并补造逐笔成交。归属未明时不直接认定为外部订单。[原事实修订][fees]、[事实归并][merge]和[经济交付][econ]分别核对，Portfolio 按原效果入账一次。入账回执丢失先查原结果，不再扣一次。首次建立份额时按原绑定接续，不能因换策改绑。

- 按原单补缺，覆盖 `myTrades` 边界分页，核真实成交、费币和金额、净款、占用及经济应用。相同内容不重记，缺项补齐。冲突保原值和实际影响，按需再核或人工补证，不能手填覆盖。
- 真实成交和原币扣费逐笔核实。历史 BNB 等值按 Market 的秒线规则，不能替代原币事实。活跃责任存续期间有证才按真实前序精确补差。
- 本人操作总结果与 Trading、Portfolio 的实际参与分量分开。交付确认只证接收，独立核查事实、应用、费用和释放是否全部结清。

按 [Market 实扣 BNB 折算](MARKET.md#实盘实扣-bnb-手续费的历史折算)，取费用所在秒前最近一根可信、有成交的完整秒线，遵守最坏时距与缺口规则。只缺等值时保留原币事实，依赖完整成本的判断待核。当前支付能力和预计费用独立核验。

### 实盘结束

保留两次明确决定。[进入结束][end]后不可撤回，封闭原周期发撤和自动判断，不自动撤外部挂单。执行[一次有限核对][review]，展示尚有的资产、订单、未清费用、未知结果及移交影响。外部订单仍有效时可交接，前提是旧执行路径已封闭且能完整保全每笔责任。无法证明时保持结束中。

[最终确认][finalize]把成绩冻结、旧管理结束、责任迁属、资产保护、活动资格释放和结果回执一次提交。关页或重启不能替本人确认。迟到事实按实际归属处理，不恢复旧周期或修改已冻结成绩。

### 遗留订单与资产

[原周期独立交接][legacy]。无挂单但仍有资产的，由 Portfolio 承接独立资产，不造订单。不同周期不合并。旧买单晚到资产归该来源的独立资产，旧卖单可靠释放的净款归公共。本人可按合法部分或全量限价卖出遗留资产。归还只对整笔核清的剩余原币改变内部归属，不在交易所划转。

### 已发送与未发送的遗留请求

已发送订单可准确撤单。未发送且能可靠封闭发送路径的请求方可取消。撤单中成交照实归并，发送卖单或发起撤单不代表完成。按需核查并显示状态，不建独立核查按钮。本人卖出、归还及保护金额操作见 Portfolio。

**按需核查的入口**　把缺项、核查进度与结果放在本笔处理详情。已有充分证据时直接预览。缺证时可在本次处理中明确请求补证，只查该笔所需范围，不能隐含撤单、调整保护额或处理完成。结果改变实际影响时重看。保留仅查事实及退出不操作的能力。浏览、刷新、预览均不触发私有读取。

### 周期与遗留清理

[明细][cleanup]和[冻结摘要][summary]按 [Portfolio 的 V5 目标](PORTFOLIO.md#实盘周期历史及遗留清理)独立预览确认，删最后一项时连同无依赖的周期外壳和回执清理。遗留责任独立存续，最后实际依赖结清时清除已无用途的专属记录。先清周期不妨碍在遗留页继续处理。两端清完后不留逐笔识别的专属副本。整周期一次删、是否保留部分清理和人工保护额调整等选择仍归 Portfolio。

### 删除后的查询与费用更正

以下方向已确认，须在 V5 联合落实。

- 存续或结果未知期间保留原结果。彻底清理后放弃永久查询及旧操作复现，清理本身不再生成永久回执。删除响应丢失时，先核原操作排他及旧路径封闭，再在新的读已提交（READ COMMITTED）视图中核实当前完整效果。单个 404 不能证明成功或失败，不自动重删。
- 清结后不为假设性的未来改费永久保留逐笔追溯、自动补差或恢复旧身份。保留真实未清责任、事实修订和存续期成本更正。删后无有效关联不自动扣记或回写新旧成绩，查无记录不能直接判定为外部行为。
- 只在有实际可疑影响时按需核当前订单、成交、资产和人工补证。确有新增未管理责任则独立承接，缺证只限受影响部分，不复活旧授权。没有证据证明交易所存在常规逐笔改费事件和可靠版本序，也不排除人工调整。费用从 10 改为 5 是合成测试。

### 删除前的执行保护

预览仍绑定原资格。创建及结束在同库事务内推进 `admission_revision`。`owner_evidence` 拟保存足以证明当前资格的最小依据，解除对已清旧操作的存活依赖。旧创建、遗留确认或原请求不得换绑，不因查无而重建。

旧入口和执行者可靠封闭，真实发撤、事务结果与资金责任均已核清后，才可一并清除原请求和 Claim。原编号与客户订单号不可复用，灾后禁发撤要求见 Account。删除与新事实并发时，先提交者改变依据，另一方须重新核查。超限如实报未完，不自动续删。

### 模拟执行

[模拟建单][sim]、[观察][observe]、[费用][simfee]及[恢复][simresume]共用模型，实时模拟与回测各守自己的时钟、数据和资金，不读取真实账户，不走真实发撤。用合法目标秒的收盘价判定是否满足限价，满足时按委托价一次全成。买入费扣基础资产，卖出费扣 USDT。保留原结果与经济作用的一次性。

例，限价买 100，目标收盘价 99，按 100 成交。IOC 只看原目标，已证缺失且封闭时记为受限，不能算普通零成交或换下一秒。GTC 对已可靠封闭的缺口可继续看未来合法秒。未核清的目标不能跳过。实时模拟不补停机成交，回测不借未来数据。异常结果删除等选择由各运行模块决定。

### 查询和通知

[订单][orders]、[请求][requests]、[成交和费用][fills]、[当前遗留][list]和[本人操作结果][result]各保留必要信息。只有请求、尚无真实订单时，在请求中显示已知阶段与待核原因，不造订单。沿用同一笔详情中的成交及费用，按同一笔操作区分已登记、发出情况、实际成交、入账和剩余责任，不追加确认步骤。

按 [Market 页面规则](MARKET.md#行情页面与刷新)取消交易公共推送及普通页面 5 秒轮询。[交易通知][events]仅保留可见实盘或实时模拟运行所需范围。断线恢复重读当前状态。打开页面、预览和查询结果不发撤、不申请补证。

### 账户与恢复

[激活或更新][activate]、[安全解绑][detach]和[按原因解除灾后保护][disaster]承接 [Account 有效记录][account]。核清相关责任后允许无负担的公共 BNB 留在原账户。只有解绑或解除单项灾后保护、仅余额证据过期且本人明确授权时，才适用一次补读。严重故障后原实盘周期须证据完整才可接续。普通重启仍由本人重新激活并逐运行确认，短断线按原资格恢复。

**[激活后的密钥权限](https://github.com/ddqqbb/qsp/blob/work/checkpoint-b/.qsp-work/v5/ACCOUNT.md#激活后的密钥权限)已确认。** 同一进程、同一绑定、同一次激活内沿用已核实的权限。实际接纳、发单及撤单前仍核当前激活状态、身份、已验证范围、动作授权及已知限制，无须按时间或每单另查密钥权限。发现异常立即限制受影响的操作。余额、费率、规则、签名及本人确认的时限不变。重启或换钥须重新验证。结果未知仍先核原单。

**补充二至四由 B 继续讨论。** A 已对照[判断与交易准备][prep]、[主动停用后恢复][resume]及普通刷新记录的影响。取费率与取实际余额用途不同，B 正在处理形成候选前费率不足、形成交易意图时余额过期的衔接问题，普通策略轮仍不读取余额。止损接管若需核锁定量，只能在原条件下先证明可替换再撤单。相关取证时机及主动停用后的恢复要求以 B 获认可的结论为准。未确认前沿用现行授权，缺证限制相关动作，不自行开放读取。普通刷新记录精简不得导致仍需的交易、经济和恢复依据丢失。

## 核查进度

2026-12-16 · 本人选择 A 认可 [Strategy 小结](STRATEGY.md#模块小结)，授权继续 Trading。共同入口、策略与交易启动记录已在 A `cbf6b4f` 同步回读。以 main `3bcec0c` 为正式依据。Shadow 小结时更新跨窗口说明，复核 B `a283253` 的 Account（Blob `13bf568e5dc6f554d4f8cc5844e389a5390ef7ca`）。B 独写 Account，Portfolio 和 Backtest 尚未交接。

**当前停点**　TR-01～34、36、37 的业务核查完成。本人选择 A，认可[单张撤单及一次性低价提醒新版方案](https://github.com/ddqqbb/qsp/blob/43e8e4789560eb9d2dfe76161156733c34439c0c/.qsp-work/v5/TRADING.md#待确认的调整)。本人再选 A，认可[Trading 阶段小结](https://github.com/ddqqbb/qsp/blob/8a7cb5d4bade7b8ca1e59951399de4bd18beb9be/.qsp-work/v5/TRADING.md#模块小结)，授权继续 Shadow 整体业务梳理。提交小结时复核 A `43e8e47` 的共同入口及六份有效模块记录、B 的 Account 全文和 Blob，跨模块事项已列明。若 B 有更新，先核有效版本。未认可的提案不改变现行授权。未启动独立审核，未改正式手册，未执行工程验证。

<details>
<summary>核查范围、统计差异与待验证条件</summary>

- **目录核对**　[七份正文][all]逐功能列出的验收数与正文首列的 867 个不同编号一致，未发现缺号或重号。末尾汇总写成 859，LEGACY 为 94（汇总 90），SIMULATION 为 144（汇总 140），其余五份一致。按正文保全适用要求。TR-35 已退役，原安全责任依 DEVELOPMENT 处置。这里核的是索引与业务场景，未逐条执行验收。
- **普通整理**　复用既有详情表达请求、成交、费用与待核原因。保留明确请求补证的能力，按 V5 既有决定取消独立核查按钮。正式编制时要同步处理活动份额数量、公共通知、费用折算、锁与换策、历史查询及清理的旧口径。
- 联核 SYSTEM 的操作结果、交易接纳及原结果查询、账户资格、遗留处理和历史清理。验证旧请求重放、同一身份恢复边界、发撤未知、断电和数据库回退。旧记录仍有安全作用或依据不足时保留必要记录或暂缓删除。
- 真实成交标识的唯一范围和双边返回、实际费币、精度、限额、权限、独立账户保护、最后发送检查、订单类型和时间覆盖仍待验证。真实资金和模拟用途严格隔离。
- 现行交易表中回执、子范围及版本关联继续保留。核对 Account 的观察合表和 Portfolio 的独立资产交接，验证重复交付、跨周期共享、部分成交、撤单竞态和迟到费用不重复入账。
- **后续验证**　依[协作与既有专项约束][workflow]、[未完责任][open]和[实盘启用门槛][gate]，保留原 P0、注意事项、J06～09、P03、LAB-10 及回测集中增量审核等适用要求。验证多进程与进程退出、替代发送路径、时钟和限流、旧请求重放、提交未知、停用和结束并发、费用修订、模拟顺序与共享数据清理。证据不足时保持相应限制。

</details>

[all]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/README.md
[facts]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/FACTS.md#tr-01
[fees]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/FACTS.md#tr-02
[merge]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/FACTS.md#tr-03
[econ]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/FACTS.md#tr-04
[accept]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-05
[buy]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-06
[exit]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-07
[send]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-08
[receipt]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-09
[manual]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-10
[cancel]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-11
[recover]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-12
[take]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-13
[sim]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/SIMULATION.md#tr-14
[observe]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/SIMULATION.md#tr-15
[simfee]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/SIMULATION.md#tr-16
[simresume]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/SIMULATION.md#tr-17
[create]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-18
[start]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-19
[end]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-20
[review]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-21
[finalize]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-22
[legacy]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LEGACY.md#tr-23
[legacyprev]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LEGACY.md#tr-24
[legacyconfirm]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LEGACY.md#tr-25
[orders]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/QUERY.md#tr-28
[requests]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/QUERY.md#tr-29
[fills]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/QUERY.md#tr-30
[list]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/QUERY.md#tr-31
[result]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/QUERY.md#tr-32
[activate]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/ACCOUNT-BINDING.md#tr-33
[detach]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/ACCOUNT-BINDING.md#tr-34
[cleanup]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-26
[summary]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/LIFECYCLE.md#tr-27
[disaster]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/EXECUTION.md#tr-36
[events]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/trading/QUERY.md#tr-37
[price]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/modules/market/PRICE.md#mk-19
[account]: https://github.com/ddqqbb/qsp/blob/work/checkpoint-b/.qsp-work/v5/ACCOUNT.md
[prep]: https://github.com/ddqqbb/qsp/blob/work/checkpoint-b/.qsp-work/v5/ACCOUNT.md#自动判断缺少费率或交易规则
[resume]: https://github.com/ddqqbb/qsp/blob/work/checkpoint-b/.qsp-work/v5/ACCOUNT.md#主动停用后恢复实盘
[workflow]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/06-WORKFLOW.md#checkpoint
[open]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#open-items
[gate]: https://github.com/ddqqbb/qsp/blob/3bcec0c4c8760149f607e9c4f32d6f7835e87071/docs/04-DEVELOPMENT.md#real-gate
