# V3 功能覆盖、技术待验与 V4 交接

状态：`DRAFT / HUMAN_REVIEW_PENDING`。本文件是规范覆盖与验收要求，不是历史讨论日志或新审批平台。

## 1. 准确验证状态

七模块 r06 产品整体及独立 B01-H01=A 已获用户确认，属于 `PRODUCT_CONFIRMED`。这 14 份 V3 文档仍等待独立审核与最终 Human 决定。B-01～B-05 没有因编制而关闭。

本轮仅进行原文/文档覆盖核对、Markdown/路径/术语和 Git 静态检查。以下所有工程用例均为 **`NOT_EXECUTED / IMPLEMENTATION_UNVERIFIED`**，真实账户为 **`ACCOUNT_UNVERIFIED`**。没有运行 Java、PostgreSQL、SQL 迁移、浏览器、行情/账户接入、模拟引擎、真实发单或撤单。未取得的新账户样本、实际故障轨迹或测试成绩不能用文档推演替代。

## 2. 七模块功能覆盖

| 模块 | 完整使用范围 | 主要规范及验收去向 |
| --- | --- | --- |
| Strategy | 直接保存/复制/比较/简单归档，应用快照/旧份额切换，EMA/SMA/三信号，两层三态组合，六机会，固定/浮动止盈，一次正式提交/留证/恢复 | [STRATEGY](modules/STRATEGY.md) §2～12；V-01～05、V-10、V-19 |
| Backtest | 独立1s数据集，新获取唯一入口，删除引用保护；统一单/多策略，独立资金、无预热、原限价模拟、结果/取消/单槽/可信续跑/异常终止/独立新任务 | [BACKTEST](modules/BACKTEST.md) §2～6；[SIMULATION](contracts/SIMULATION.md)；V-12～14、V-17 |
| Shadow | CREATE/START双资格、同场切版、四模式、人工卖/单张撤、在线顺序、重启三许可、终止/异常、SH-E01、固定终态与长期历史 | [SHADOW](modules/SHADOW.md) §2～6；[SIMULATION](contracts/SIMULATION.md)；V-12、V-15～17 |
| Portfolio | 专属三资产、预算/并行容量、本金/现金盈利/完整净利、份额锁/成本、精确差额、统计、NAV与资金调整 | [PORTFOLIO](modules/PORTFOLIO.md)；[ORDER-ECONOMICS](contracts/ORDER-ECONOMICS.md)；V-06～11、V-16 |
| Trading | N1原请求/Claim/发送H、三类LIMIT单、单张撤、STOP/重启/人工独立许可、Fill/费用/待交、迟到与并发 | [TRADING](modules/TRADING.md) §2～6；V-05～10、V-18 |
| Account | 绑定/身份/权限、初始三资产与来源、停用/解绑、本机凭据、R/C/G/差异/待交/灾后 | [ACCOUNT](modules/ACCOUNT.md)；[ACCOUNT-RECONCILIATION](contracts/ACCOUNT-RECONCILIATION.md)；V-08、V-11、V-18～20 |
| Market | 当前BTC行情、15m/必要1s、合法来源与可知输入、后台历史获取、BNB三用途、缓存/重试/断线恢复 | [MARKET](modules/MARKET.md)；[MARKET-DATA](contracts/MARKET-DATA.md)；V-02、V-11～13、V-19 |

不再提供的功能也要验证其入口及隐含行为消失：独立策略 Draft/档案启禁用、永久资金组、参数网格、滚动验证/独立基准、回测持久配置草稿/原任务内重试、紧急批撤、两项独立手工交易禁止开关、Account 独立归档、Market 独立历史页及直接另存。不得连带删除原经济/订单/判断历史、安全或必要恢复。Strategy 简单归档与 Account 已删独立归档分别核查。

## 3. 已确认决议的紧凑映射

以下编号沿用输入，不新造用户逐题答复。Strategy 原文有同名编号，使用原主题区分，不将其重编号。表中章节都是本 V3 内部规范。

### 3.1 Strategy A～D

| 原编号/主题 | 本版主章节 |
| --- | --- |
| A-01 直接配置操作 | [STRATEGY](modules/STRATEGY.md) §2、§10 |
| A-02 应用快照 | STRATEGY §3 |
| A-02 Candidate/T-ACCEPT/发送H | STRATEGY §4；[SYSTEM §4](SYSTEM.md#lifecycle)；TRADING §3 |
| A-03 去档案启禁用/简单归档/四模式 | STRATEGY §2、§4 |
| A-04 全部1～10及A-04-7补充 | STRATEGY §3、§8：旧仓默认保留、整份限制/选中不合格整体拒绝、无补切队列、原买晚到、必要新份额、原子应用及本人恢复 |
| B-01 指标/三信号/位置 | STRATEGY §5；MARKET-DATA |
| B-02 两层组合/多实例/三态权重 | STRATEGY §6 |
| B-03 六项平铺机会 | STRATEGY §6；ORDER-ECONOMICS §3 |
| C-01 两止盈/单位/预算 | STRATEGY §7；ORDER-ECONOMICS §5.1 |
| C-02 H观察/继承/受损出路 | STRATEGY §8；ORDER-ECONOMICS §5.1 |
| C-03 卖单占用/部分成交/一次转换 | STRATEGY §8；ORDER-ECONOMICS §5.1 |
| D-01 一次最终提交 | STRATEGY §9；SYSTEM §4.2 |
| D-01 历史保存/共享依据 | STRATEGY §9～10；SYSTEM §8 |
| D-02 失败/漏轮/长期历史 | STRATEGY §9、§11 |
| D-02 重启/未知/迟到栅栏 | STRATEGY §4、§9、§11；SYSTEM §7 |

### 3.2 Backtest 全部21项

| 决议 | 主章节 |
| --- | --- |
| BT-A01、A02、A03 | [BACKTEST](modules/BACKTEST.md) §2.1：独立数据集、新获取唯一入口、纠错独立新集 |
| BT-A04 | BACKTEST §2.2：单次确认、活动引用/删除竞争、只删正文留正式历史 |
| BT-B01、B04、B06 | BACKTEST §3.1：直接预览确认、固定条件/费用、已保存用途配置；B04另见SIMULATION §4 |
| BT-B02、B07=A | BACKTEST §3.2：历史钟/15m与无预热、首桶缺前缀 |
| BT-B03 | [SIMULATION](contracts/SIMULATION.md) §3：目标秒、IOC/GTC、原限价 |
| BT-B05 | BACKTEST §3.3：摘要、期末留仓、UNKNOWN和正式证据 |
| BT-C01、C02、C03 | BACKTEST §1/4：无网格、单多统一/无基准、独立资金/局部失败 |
| BT-D01 | BACKTEST §1/4：滚动及其替代产品整体删除 |
| BT-E01、E02、E03 | BACKTEST §5.1：单历史槽、持久队列、可信自动恢复/轻量检查点 |
| BT-E04、E06 | BACKTEST §5.3：异常四条件、独立新任务/保原失败 |
| BT-E05 | BACKTEST §5.2：整批及单项取消 |

### 3.3 Shadow 全部36项

| 决议 | 主章节 |
| --- | --- |
| SH-A01、A06-F01、A06 | [SHADOW](modules/SHADOW.md) §2：唯一实时执行、每场独立初始化、CREATE/START分离 |
| SH-A02、A03、A04 | SHADOW §3.1：同场受控应用、快照与旧份额、暂停/确认/恢复 |
| SH-A05 | SHADOW §4.1：四模式及独立保护 |
| SH-A07、A08 | SHADOW §2.2：合法需求起点、无额外预热、允许WAITING_INPUT |
| SH-A09-R01、A10 | SHADOW §2：待启动/实时双资格、原子转换 |
| SH-A09 | SHADOW §4.3：待启动及已启动统一终止入口 |
| SH-A11、A12、A13 | SHADOW §2/5：创建原值、START重核/无到期、固定模型费率计划及E01限定例外 |
| SH-B01 | SHADOW §3.2；SIMULATION §2/5：一次正式提交及实时顺序 |
| SH-B02=A、B03=A、B04、B05 | SHADOW §3.3：人工部分/全部卖、单张撤自动单、不重发旧Candidate、自动/人工均可准确单撤 |
| SH-B06 | SHADOW §6：单一实际经济、干预可追溯、无纯自动反事实 |
| SH-B07、B08 | SHADOW §3.3/4.1：四模式人工卖/单撤有条件独立允许 |
| SH-C01、C02 | SHADOW §4.1：STOP分类收尾仍占资格、本人恢复目标模式 |
| SH-C03、C04、C07 | SHADOW §4.2：重启保模式、自动门/旧单观察/人工三许可 |
| SH-C05、C06=A | SHADOW §4.3/4.4：正常全未结收尾、受损四条件/准确原资格 |
| SH-D01、D02、D03、D04、D05 | SHADOW §6：整场结果、无实盘认证、固定终态、长期历史、无跨模块比较专页 |
| SH-E01=B | SHADOW §5；PORTFOLIO §3：已启动受控虚拟资金及未来预算/容量 |

A09-R01 替代 CREATE 占实时资格的旧措辞，A09 的统一终止职责仍有效；B02/B03 按最终 A；早期固定同场版本措辞由 A02～04 替代；“组数”依 PF-B01 统一为 logicalBuy 并行容量。

### 3.4 Portfolio、Trading、Account、Market 与独立合同

| 决议 | 主章节 |
| --- | --- |
| PF-A01=A、A02=A | [PORTFOLIO](modules/PORTFOLIO.md) §1～3；Shadow薄协调与USDT减少指定类别 |
| PF-B01=B、B02=A、B03=A | PORTFOLIO §2～4；[ORDER-ECONOMICS](contracts/ORDER-ECONOMICS.md) §3：容量/足额B/独立配置 |
| PF-C01=A、C02=A、C03=A | PORTFOLIO §4；STRATEGY §8：逻辑买入锁、暂停H、锁中切版 |
| PF-D01=A、D02=A | ORDER-ECONOMICS §2、§6：ExactRatio、可靠分量与原根差额 |
| PF-D03=A（D03-01～09全部） | PORTFOLIO §2/3/5；ACCOUNT/账户合同、MARKET/行情合同、ORDER-ECONOMICS §4/7：专属账户/仅BTCUSDT/三资产/初始范围/手工流/逐项真实费/BNB不足/无主Key与转账权限/统一NAV |
| PF-E01=B、E02=B、E03=B、E06=B | PORTFOLIO §6；ORDER-ECONOMICS §7：删四限制保真实统计 |
| PF-E04=B、E05=A | PORTFOLIO §3/6/7；ORDER-ECONOMICS §7及账户合同：纯配置分离、非正值与零规模锚 |
| TR-A01=B、A02=A、A03=B | [TRADING](modules/TRADING.md) §2.2/4：删批撤、STOP的ONLY_NEW、重启不新增撤单 |
| TR-A04=A、A05=B | TRADING §2.2/4：自动恢复与人工分离、仅低价提醒缺价的本次确认例外 |
| TR-E01=B、E02=B | TRADING §4：删两独立手工禁令，保客观保护 |
| AC-A01=B | [ACCOUNT](modules/ACCOUNT.md)：删除独立归档，保停用/安全解绑，不影响Strategy归档 |
| MK-A01=B | [MARKET](modules/MARKET.md)：删历史查询页/直接另存，保后台获取和Backtest唯一创建 |
| B01-H01=A（独立，不计PF17或TR7） | ORDER-ECONOMICS §4.2～5.1：现金盈利/BNB储备费用/完整净利、不复投不补BNB |

<a id="cross-coverage"></a>
## 4. X-01～X-31 跨模块覆盖与验证去向

X 编号为交叉核查事项，不是新 Human 决议。表中每项均有当前规范和未来测试，工程状态全部未执行。

| ID | 必须保持的联合行为 | 本版主位置 | 验证 |
| --- | --- | --- | --- |
| X-01 | 一次最终轮、原键唯一、历史检查点与实时栅栏 | STRATEGY §9；SIMULATION §6 | V-04、V-14 |
| X-02 | 固定买快照、当前卖绑定、历史多卖单准确归属 | STRATEGY §3；TRADING §4 | V-01、V-10 |
| X-03 | Candidate/T-ACCEPT/发送H、控制及原请求 | SYSTEM §4；TRADING §3 | V-05 |
| X-04 | 卖单占用冻H、部分成交/补费后一次有证转换 | ORDER-ECONOMICS §5；STRATEGY §8 | V-07、V-10 |
| X-05 | 四模式、恢复限制与合法人工相互独立 | STRATEGY §4；TRADING §4；SYSTEM §7 | V-09 |
| X-06 | 六机会用真实firstFill/在途/VWAP/原身份 | STRATEGY §6；ORDER-ECONOMICS §3；SIMULATION §5 | V-03、V-06、V-12 |
| X-07 | 任意偏移、缺口/可知性、模拟无未来 | MARKET-DATA；STRATEGY §5；SIMULATION §2 | V-02、V-12 |
| X-08 | 正式判断长期保留/查询/备份/资源 | SYSTEM §8；STRATEGY §9/10 | V-17、V-19 |
| X-09 | 删旧草稿/网格/滚动/任务内重试，保模拟正确性 | BACKTEST §1/3/4/5；SIMULATION | V-13、V-14 |
| X-10 | 无预热、非整桶起点、合法首样本 | BACKTEST §3.2；MARKET-DATA | V-02、V-13 |
| X-11 | 历史可信恢复、单次提交、逐秒与N2 | BACKTEST §5.1；SIMULATION §6 | V-04、V-14 |
| X-12 | 单槽、局部失败、取消/异常/引用竞争 | BACKTEST §4/5 | V-14、V-17 |
| X-13 | BACKTEST固定配置与REAL/SHADOW应用快照不同 | STRATEGY §1/3；BACKTEST §3.1；SHADOW §3.1 | V-01、V-13、V-15 |
| X-14 | 固定过滤精度有来源，不冒称历史规则，新集新获取 | BACKTEST §2/3.1；SIMULATION §4 | V-12、V-13 |
| X-15 | CREATE/START双资格、初始化及准确释放 | SHADOW §2/4 | V-15、V-17 |
| X-16 | 同场多快照、原单、份额basis | SHADOW §3；STRATEGY §3/8 | V-10、V-15 |
| X-17 | 实际接收/核验/处理序，IOC原目标、GTC未来 | SIMULATION §3/5 | V-12 |
| X-18 | 模式、STOP、重启门、旧单及人工独立 | SHADOW §4；TRADING §4 | V-09、V-15 |
| X-19 | 正常全订单收尾、异常四条件保未知 | SHADOW §4.3/4.4；SIMULATION §6 | V-17 |
| X-20 | SH-E01调资/配置，原值/旧单保留，流中性 | SHADOW §5；PORTFOLIO §3 | V-11、V-16 |
| X-21 | 整场实际结果、无认证/专页、固定终态及留存 | SHADOW §6 | V-15、V-19 |
| X-22 | 正式轮/长期GTC观察量、共享但保证据 | SYSTEM §8；SIMULATION §6 | V-19 |
| X-23 | Backtest唯一数据集入口，无Shadow/Market另存 | BACKTEST §2；MARKET；SHADOW §6 | V-13 |
| X-24 | B-01三资产、双成本、现金分类/P-H | ORDER-ECONOMICS §4～6 | V-07、V-10 |
| X-25 | B-02专属身份、初始BNB/USDT授权、手工流 | ACCOUNT；ACCOUNT-RECONCILIATION | V-08、V-11、V-20 |
| X-26 | B-03 BNB当前/历史费/流价用途 | MARKET-DATA；ORDER-ECONOMICS §7 | V-07、V-11、V-20 |
| X-27 | B-04容量关闭/迟到/暂时超目标/待交窗口 | ORDER-ECONOMICS §3.1；TRADING §5 | V-06、V-08 |
| X-28 | B-05实际外部流缺锚/v≤0不造本金利润 | ACCOUNT-RECONCILIATION；ORDER-ECONOMICS §7 | V-11 |
| X-29 | 删除四限制保统计/NAV/真实业务日 | PORTFOLIO §6；ORDER-ECONOMICS §7；SIMULATION §5 | V-06、V-11、V-12 |
| X-30 | logicalBuy锁、锁中切版、旧单、费用H转换 | PORTFOLIO §4；STRATEGY §8 | V-01、V-10 |
| X-31 | REAL三资产、模拟BTC/USDT、SH虚拟流及零锚隔离 | SYSTEM §3；SIMULATION §1/4；SHADOW §5 | V-11、V-16、V-18 |

<a id="open-contracts"></a>
## 5. 五项未闭环合同

| 合同/状态 | 已确认语义与尚缺的实施合同 | 缺证时行为 | 关闭所需证据 |
| --- | --- | --- | --- |
| B-01 P0 `CONTRACT_OPEN` | B01-H01=A有效；cashCost/economicCost的完整资产/费用分配、混合费/BTC卖费、预算总费用边界、Strategy P/收益率/C/B/H转换仍须定版 | 存有证原币分量；依赖净量/成本/净利/资源保持待核，未知费不填0，不借利润 | 同数量范围精确等式、所有费用路径与部分退出/更正闭包、35/25等止盈和BNB联合夹具；真实DB全事务及ACK故障 |
| B-02 P0 `ACCOUNT_UNVERIFIED / CONTRACT_OPEN` | 专属Spot子账户、无主Key/转账权限、初始三资产及手工流已定；实际UID/权限/转账方向状态/历史覆盖未证 | 不新增真实资格；来源未知不认本金/旧BTC，不要求更高权限换便利 | 获单独授权后的准确账户身份/读与交易权限/子账户来源能力/全覆盖样本、初始同一权益基线 |
| B-03 P0 `CONTRACT_OPEN` | BNB计NAV、历史费/流价用途已定；历史成交选价、最大距离/TTL、同时间先后、分页完整、时间单位/政策版本及H前当前性发布未定版 | 缺价不填0/现价；实际依赖风险/成本/流待核；独立BTC输入可用 | 可追溯完整来源、各用途价格政策与拒绝条件、历史/当前不混、断流/修订/H前后测试 |
| B-04 P0 `CONTRACT_OPEN` | logicalBuy容量及旧迟到原归属已定；唯一性/资本范围锁序、pending→事实→经济的失效传播、旧关系迁移待定 | 相关新买不消费过期容量头；旧事实照收、允许暂时超目标，不强撤新单 | T-ACCEPT/释放/迟到/调目标并发、Account已存未交、T-MERGE未T-ECON、H先后、COMMIT未知及旧执行者隔离 |
| B-05 重要异常 `CONTRACT_OPEN` | 真实外部流不丢、普通v≤0不得补资重置、合法零规模原锚接续已定；flow边界/顺序、历史价、待核分量与灾后恢复须细化 | 真实观察先存，NAV及资金分类待核，不造利润/本金/新高点；纯配置可独立核自身条件 | flowRef幂等、同时间流/fee两种先后、锚缺失/非正/合法全退出、ACK丢失与灾后演练 |

上述缺口没有构成本轮重新选择已确认产品的理由。若未来实际平台或数学证据确实要求改变产品语义，应列原规则、证据、候选影响和建议，待 Human 决定；不能把当前保守受限解释成取消该功能。

## 6. 未来验收用例（全部未执行）

U=纯计算/属性，I=模块整链，D=真实 PostgreSQL/事务/并发，R=操作系统/进程/存储/恢复，E=API/浏览器，X=另行授权的准确真实账户能力。H2、Mock、静态 Markdown 或纸面算例不能代替 D/R/X。

| ID/层级 | 正向、负向与故障输入 | 必须/禁止结果及保存证据 |
| --- | --- | --- |
| V-01 U/I/D/E | 保存不应用，同operation应用重送、无变化、X→Y→X；v1买0.05、v2卖0.02后v3接0.03；选中未结份额；预览后修订 | 无空快照/双应用，原买/订单归属固定，不合格整次拒绝；保存配置/绑定/回执和冲突证据 |
| V-02 U/I/D | 完成价10/12/14/16/18、形成20→14；SMA3/5与EMA种子；S03前根100现101/100/99；S08 80/100+10/20；缺邻根/未来秒/起点半桶 | SMA3=16/SMA5=14，临时不污染完成态；S03真/假/假，缺邻根UNKNOWN；S08=75%非65%，无预热/未来泄漏；保存实际输入与状态前后 |
| V-03 U/I/D | weighted T60，TRUE40/UNKNOWN20与TRUE40/UNKNOWN10；冷却首fill12:00:10、后partial12:00:25，30s门槛；本笔/他pending/VWAP双参考 | 前者UNKNOWN后者FALSE，未知不归一；12:00:40才过冷却、partial不重启；每逻辑买入计一次，OR不绕资金/容量；存原事实修订与原因 |
| V-04 I/D/R | 两旧EXIT+BUY不同快照，轮初本金1000、轮中回款500；正式事务每写点失败、COMMIT ACK丢失、同键并发/迟到计算 | 一次提交全成或全无，最多一新买且不用轮中新款；原键新视图，旧代次不可晚写；不依赖PREPARED；存事务轨迹/完整subjects/Candidate |
| V-05 I/D/R | 发送H前封闭、H后丢响应、受理后本地未存；Claim提交未知、worker暂停、两JVM、STOP先生效/后生效、客户端代理重送 | 可证未发调用0；可能已发总尝试≤1，恢复新增0；无换ID/重领Permit/查无释放；保存Claim、锁、交接顺序与出口计数 |
| V-06 U/I/D/E | B1000只成quote200、净BTC0.001998；本金1000买1000与减500并发；目标2，L1关闭L3接纳后L1迟到；跨日/减目标/尾量 | 未用800只释已证部分不补买；并发不双花；容量可3/2保全部事实并挡新买；实际统计非在途预算，无四隐藏限制；存原根/容量修订 |
| V-07 U/I/D | BNB买卖费3/3、现金1000→1100；再USDT卖费5；部分0.004/0.010；BTC费/混合费、UNKNOWN→KNOWN→更正、同根重送/ACK丢 | 现金利润100与完整94分开；95与89例一致；部分40与37.6；无虚USDT扣款/双费，未知不当0；完整delta闭包或全回滚，存精确向量/前序 |
| V-08 I/D/R | Account先存F2、重叠页P1、P2失败/P3存，重启补P2及F1费；1001同桶分页；Trading已merge未econ；应用成ACK丢 | R/C/G据真实页，不能跳缺口或只看余额；pending先保护资源，原根一次；最终与完整有序夹具一致，旧正式判断不改；存页正文/覆盖/回执 |
| V-09 I/D/E/R | STOP查询NEW后转partial，ONLY_NEW失败；正常重启、原STOP未完；未恢复自动却人工卖/撤；低价提醒唯一缺价/其他必需证据缺 | 不降无条件撤；重启无新增撤；合法人工独立、禁写时发撤0；仅提醒缺价可本次确认；存原授权、模式和请求计数 |
| V-10 U/I/D | T10/F2；A20/F5/D10，P19→20→35→25、比例r20%；卖T-ACCEPT后partial/补费；锁/解锁/切版并发；C400/H16卖半 | 固定P10成立；浮动H35、金额线25/比例线28，P4不自动卖；冻H经济继续；同比可证才H8，BNB改成本不能机械缩放；存basis与一次转换 |
| V-11 U/I/D/R | BNB现价变/历史费缺价；USDT未授权转入；BNB流与同时间费顺序互换；缺锚、v≤0、只E0与合法全资产归零 | NAV含BNB且不双扣费；流不造本金/收益，顺序不明待核，不以后来现价配历史；零锚须全责任归零且原锚，不重设1；存flow/价格/源顺序/U-v-H |
| V-12 U/I/D | S15.520与16.000均首目标[16,17)；close99买/101卖L100；真实无成交/缺行/早收晚核；17.150、17.200、17.250；取消同边界；正式轮间成交、跨15m/上海午夜及ACK/重启延后 | 原限价100，IOC唯一秒不平移，GTC仅未来；合法零成与受限分开；同边界固定合法观察先，晚数据不补插；firstFill/冷却/桶次数按每logicalBuy原首次成交，日成交额按每笔实际Fill一次计入；均用原businessAt，BT为历史边界、SHADOW为实际合法生效时刻，后轮/T-ACCEPT照原事实复核；存实际可知/处理序/观察/fill |
| V-13 I/D/E | Market/Shadow另存或缓存转新集请求；新集获取、保存中断；1～N策略不同首次就绪；源策略后改；一个子项失败/共同数据坏；相同条件A→B与B→A及不同块/慢速/恢复 | 唯一Backtest明确新获取；发布前正文完整；各scope独立、无预热/网格/滚动/基准；执行顺序与速度不改变最终owner业务结果；失败项可见不填0排名；存输入全文/原配置/任务条件 |
| V-14 I/D/R/E | 多任务争单槽；排队取消/领取竞争；检查点落后及领先、经济ACK丢；崩溃重启；失败后新任务 | 一个历史执行者；旧已成事实不重撮合、不再初始化；可信原历史续跑，未知待核；重试是新独立任务保旧失败；存原run/检查点/回执 |
| V-15 I/D/E/R | 同时CREATE/START、初始化ACK未知；运行场+待启动场；切版有旧单；重启模式正常/暂停/STOP，旧单/人工/自动三许可 | 双资格各唯一；CREATE无正式轮，START转准确原资格；同场保经济；新自动待本人、旧已核单看未来秒、人工独立；固定终态不刷现价 |
| V-16 I/D/E | SH已启动增/减USDT、改B/容量；未启动改原值；减资与买并发；缺NAV时纯配置；跨scope伪REAL流 | 原创建值/旧budget/订单不变、无双花/伪收益；未启动终止新建；纯配置不清风险；无真实凭据或BNB模拟费用，存operation/flow/资金修订 |
| V-17 I/D/R/E | 数据集删除vs活动引用；取消未初始化子项；正常终止未知；受损四条件缺一/齐备，T1未知与T2异常、旧回调 | 缺条件不放槽/删正文；四条件齐备只释原资格，自有未知不抹；T1成功不能异常覆盖；旧路径永久封闭；存影响正文/确认/owner代次/终态 |
| V-18 I/R/E | REAL/模拟同裸ID、模拟企图取密钥/Claim/私有接口；回环恶意Origin/CSRF/慢SSE；配对及会话过期；密文篡改/缺钥/路径替换/断电 | 所有模拟真实出口0，跨域拒；秘密泄漏0，GCM验证失败不自动重建；自动解锁非交易许可；存脱敏安全断言/平台证据 |
| V-19 D/R/E | 长期正式轮/GTC观察、关日志/断SSE/慢页、缓存淘汰、磁盘满、64MiB解压展开、备份缺文件/旧库恢复 | 正式依据不删不只存hash，展示不反压事实；资源等待不跳历史；失败备份保旧；灾后先禁真实发撤，再原键核查；存容量/恢复/引用测量 |
| V-20 X/I | 另获授权的准确子账户UID/环境/权限、三资产/手工流、费用/filters/ONLY_NEW/STP与BNB价格覆盖 | 每能力独立有原始脱敏证据，不以公开样本/一次成功证明；只读授权不含试单；不要求主账户Key/提款权限；账户未验不启真实资格 |

继承的工程责任以这些行为保留：N1-V→V-05/09/18；N2-V/N2-C→V-06/07/08/10；N3-V→V-08/11/20；SEC-V→V-18/19；N4→V-20。旧 RD-01～13/15 的有效来源、数学、经济、发送、核对、模拟/删除风险由上述对应夹具承接；旧 RD-14 的滚动/网格特有结果不再作为当前功能，独立资金与确定比较转 V-13/14。旧仅固定 Shadow 版本、重启自动撤单、永久组及四限额相关期望以本版确认行为替代，不能同时验两套相反规则。

每次未来执行至少保：准确规范/代码/环境版本、测试ID及完整输入/时钟、原scope/操作/订单/fillRoot/application/修订、注入点和实际先后、预期与实值、禁止结果计数、提交后owner查询及失败/未覆盖范围。只保存hash无夹具正文不能声称可复现；导出脱敏，不含Key/Secret/master.key/会话/签名。

## 7. V4 前置定版与真实启用门槛

V4 编制前应补齐五项合同的实施级语义，不用本文候选字段直接生成SQL：原根/费项/双成本与P-H完整定义、统一B费用上界、来源及价格政策、logicalBuy资源锁与失效传播、外部流时序及NAV异常接续。Strategy 保存无效配置与归档名称占用等尚未固定细节须明确；如改变产品体验，集中交Human，不恢复多阶段Draft。

V4 必须自足继承：全部用途/账户/原操作/请求/经济根身份；Candidate/T-ACCEPT/发送H的区别；原快照/份额及H冻结；四模式与独立限制；足额B/不复投/原容量；三资产现金与完整收益；无损精度/原根delta；R/C/G及pending保护；两个模拟时钟、原限价、初始化/检查点/双资格；异常四条件；灾后禁写、真实唯一出口、同机秘密保护与全部正式证据长期留存。

V4 再完整规定 Java 组件/公开接口、DTO/错误与前端状态、SQL/FK/唯一键/锁序/迁移、事务/文件持久化、真实适配、依赖版本/构建、测试夹具和开发批次。不能因为本次只给14文而删掉前端、安全、运维或失败分支，也不能把旧V2链接当缺失规范的实现输入。

真实交易启用前，B-01～04 P0与B-05异常路径必须取得适用合同及工程证据，N1/N2/N3/Security/灾后/备份/资源全部关键测试通过，并核准确账户能力及本人运行授权。未通过的独立范围保持可解释限制；无证能力不能以文档验收、模拟收益或本人点击强行变成可靠。

## 8. 本轮交付检查与停点

交付检查仅针对14文：正文完整/决议及排除覆盖、唯一主定义、内部相对链接、术语/用途、旧设计残留、全部DRAFT标记、白名单与 `git diff --check`；审阅ZIP只含本目录14份最新Markdown，保持 `docs/V3.0/` 相对结构。旧文件、STATE、main和代码不修改；本地提交与推送分别报告，不能混称已同步。

完成后报告 `V3-P01 DOCS_ONLY DRAFT_READY_FOR_INDEPENDENT_REVIEW` 并停止，等待 ChatGPT 独立审核与 Human 决定。V3-P02、旧目录整理、入口切换、V4、Java开发及真实Binance操作均不自动启动。
