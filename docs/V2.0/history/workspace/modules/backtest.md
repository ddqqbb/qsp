# backtest 功能讨论稿

## A. 模块简介

用途：在明确历史数据与模拟假设下复现策略，帮助个人比较行为、风险与绩效，并追溯结果来自哪些输入。

原文职责：冻结历史数据集、按事件时间回放、模拟执行、组织运行与评价结果；原始行情仍归 market，策略／成交／资金／PnL 算法沿原模块公共契约复用，不拥有真实交易所执行权。它不是 experiment 的候选搜索或 evolution 的晋升批准。该文件是讨论容器，不确认 V2 架构。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；06A L1–2645、06B L1–2267、06C L1–3102、06D L1–2803 已全文；15I L1–6457 已全文关联；14G L1–3568 研究界面已全文关联。第4步本组关联／归属／可讨论性已复核，结果见C，全局结果见[INVENTORY](../INVENTORY.md)。全部功能默认未讨论、无已确认方案／确认依据／方案修订；原文未来或推荐不等于本轮已批准取舍。

## B. 功能树

### 历史输入与可复现回放

#### BKT-001 建立具有明确来源的历史数据集

用途：选择历史行情形成可重复引用的数据输入。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §5–14/49/96–99/109–111，L146–345、L961–982、L1714–1783、L1949–1989。
- 原文归属与关联：backtest 数据集；MKT-003/008 提供原始历史查询，market 原始事实不移交回测。
- 原文性质与限制：V1 Dataset 是逻辑集合，实际运行必须引用 DatasetRevision。来源可为 BINANCE_REST、QSP_MARKET_STORE、IMPORTED，最终统一标准行情，策略回放只用 closed Kline，不让 Binance DTO 进入领域。记录品种／周期／范围、来源修订与 builder/schema 版本；经 market 公共能力提取，不访问其内部库。导入格式与界面未由本文完整规定，不能自行增加任意上传接口。原文推荐 backtest 拥有冻结修订，属于来源归属，尚非 V2 架构批准。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §29–35，L838–969。普通 Dataset build 不触发生产 Market recovery；源不足则失败／INVALID。显式 BINANCE_REST 来源可做有界、可审计、规范化历史导入，不能污染 Live event 链；这是原能力，不是本次实际调用交易所授权。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-002 检查历史数据质量并解释不合格原因

用途：在运行前发现缺口、重复或无效行情，防止使用看似完整的半份数据。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §22–31/81/88–92/115–119，L475–658、L1476–1491、L1601–1679、L2038–2138。
- 原文归属与关联：backtest revision validation；MKT-012/015 负责原行情缺口／冲突，BKT-003 冻结依赖此结果。
- 原文性质与限制：V1 按 symbol/interval/openTime 稳定排序，重复须 INVALID 或在 build 时按明确规则解决再冻结；默认 FAIL_ON_GAP，不前填 OHLC 或补零量假 candle。检查 OHLC、非负量／tradeCount、takerBuy 与总量、UTC 边界／顺序／重叠。质量报告保存计数与前 N 条问题，不把无限错误塞 JSON；构建失败只留 DRAFT/INVALID，正式 run 只接受 READY。内部状态和校验字段不逐项编号。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §36–42，L970–1078。重复自然键 INVALID，除非 build 前经正式 source reconciliation 已形成唯一 canonical record；不能在冻结时静默去重。Dataset READY 与策略充分预热分开。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-003 冻结并追溯不可变的数据修订

用途：让旧回测永远指向当时真正使用的数据，数据变化另建新修订。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §7–10/32–43/91–93/109–111/117–118，L178–270、L659–859、L1646–1695、L1949–1989、L2079–2114。
- 原文归属与关联：backtest DatasetRevision；STR-006 策略配置身份与运行代码修订分别保留，COM-132 归档重新载入关联。
- 原文性质与限制：V1 先校验、规范化字段／十进制／UTC／记录顺序，再算 dataHash 和 manifestHash、原子转 READY；后续禁止增删改成员。只存动态查询范围不足以复现，§39 复用 market 行需其不被覆盖，§41 安全推荐及验收 §133 要求不可变成员 projection；存储复制与共享方案保持原条件，不把优化当产品取舍。Hash 用于复现／腐坏检测而非签名，历史纠错生成新 revision；未来内容寻址块／Parquet／分区是存储优化，不单列用户功能。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §31–33/43–50，L866–927、L1079–1185。15I 允许复制 canonical rows 或引用不可变 CLOSED fact membership，须证明未来修复不变旧序列；若原行可修正，则复制或 content hash＋immutable fact version，不能引用无版本可变行。与 06A 的安全推荐保持一致条件，非最终架构裁决。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-004 查看修订清单并稳定读取历史行情

用途：核对回测用了哪份数据，并按固定序列重新读取它。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §35–38/50–52/94–96/102/128–129，L718–790、L983–1032、L1696–1729、L1823–1845、L2284–2317。
- 原文归属与关联：backtest manifest／revision 查询；COM-127/132 留存与归档，MKT-010 原行情保留。
- 原文性质与限制：V1 可查版本／范围／质量／来源／hash，READY 修订重读顺序与内容稳定；cursor/page 流式读取，不一次装入多年行情。ARCHIVED 不等于删除，被正式 run 引用的修订不能硬删；12F 已读归档要求保持物化内容或可验证重新载入，既有 COM-132 承接冷数据入口，不再造归档功能。06C 已明确终态不原地 resume，重跑见 BKT-021；数据修订不可变不等于运行 checkpoint 恢复。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-005 指定评价区间并准备充分热身

用途：确定绩效从哪里开始计算，同时让指标和信号已有必要历史。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §15–21/81–87/120–122，L346–474、L1476–1600、L2139–2200。
- 原文归属与关联：backtest 运行输入；STR-023/024 指标需求、STR-051/052 信号边界，Runner 已在 06C 核对，见 BKT-014–023。
- 原文性质与限制：V1 将 warmupStart、evaluationStart/End 分开，可选修订内子范围；所需 bars 从冻结策略的 IndicatorRequirements 推导，不硬编码 200，不足默认阻正式 run。热身更新指标与基线，但不建 TradingIntent、不持仓、不计绩效；正式首根使用热身末态，可形成真实 RED→GREEN edge。默认 WARMUP_ESTABLISHES_BASELINE，研究若 reset baseline 必须显式 initialization policy；是否保留此选择尚未讨论。inclusive 范围是原推荐；06C §38/41 明确热身结束不含 evaluationStart，评价从该时点开始。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §20–21/70–78，L704–738、L1433–1541。15I 正式评价 start/end inclusive，内部 [from,to) 必须集中转换；热身结束不含 evaluationStart。RESET_AT_EVALUATION_START 被明确列为未来冻结政策，不能临时切换；默认热身末 GREEN 且第一根仍 GREEN 不制造 edge。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-006 按回放时点顺序推进策略

用途：让策略只看到当时已收盘的历史，并以模拟时间形成可复现决策。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §53–66/69–76/100–108/123–126/135，L1033–1271、L1308–1414、L1784–1948、L2201–2267、L2588–2645。
- 原文归属与关联：backtest orchestration 的回放能力；STR-016/017/025 与原业务算法复用，COM-058 系统时钟观察不是回放时钟。
- 原文性质与限制：V1 每根 N 先将 ReplayClock 推到 closeTime，再按指标→信号→策略→交易→模拟执行→资金完成后推进下一根；只暴露 ≤N，不把未来列表或预计算信号整段泄漏给策略。Clock 单调，由 Runner 推进，策略不能自行调时间，决策路径不用机器 wall clock。每 run 顺序／同步是原确定性建议，共享业务契约不要求共享 Live 异步线程；回放标 HISTORICAL_REPLAY，不能订阅 Live WebSocket。时钟方法和防未来字段属于此能力保护。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §58–69/79–87，L1274–1432、L1542–1649。未来 Fill／Position outcome 同样不可提前可见，不能把整个 Dataset reader 交给 Runtime。业务 clock 与 processing metadata 分开；性能、时区、locale 不进入结果语义。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。
- 12M时间关联：[12M](../../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §11–14/101–104/115–118/200/275，L423–472、L1635–1680、L1809–1853、L2900–2911、L4022–4039。每run独立ReplayQspClock，由引擎单调推进到closeTime后处理，无SystemQspClock依赖；模拟延时用ExecutionModel而非真实sleep，性能计时用真实monotonic且不进入结果语义。12M明确保留06A评价结束inclusive，与一般half-open查询默认分开。

#### BKT-007 隔离重复或并行回测的运行状态

用途：让相同数据上的不同运行互不影响，并按业务结果比较复现性。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §63–68/77–80/127–129，L1200–1307、L1415–1475、L2268–2317。
- 原文归属与关联：backtest run scope；STR-050/062 信号与评估隔离，模拟及运行已核 06B/C，绩效评价见 BKT-024–034。
- 原文性质与限制：V1 一个 run 独立 Clock、信号、资金／仓位／订单／Fill、模拟状态和指标；多个独立 run 可并行，本次文档工作不据此创建并行代理。状态键包含 BACKTEST＋runId，不依赖共享 Redis 可变权威。随机 UUID 可作 DB 身份，但复现比业务序列、决定和成交经济值，不要求 UUID 相同；未来随机执行需种子进定义，字节相同事件日志是未来能力，本文未引入随机。
- 06B 关联核对：[06B](../../../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §49–62/87–93，L872–1102、L1495–1603。重复 ExecutionRequest 必须同一逻辑 Order／Fill，持久键防重复结算；完全不访问 Live 私有交易、余额或状态。执行幂等不代表支持原 run 中途 resume，06C 已明确终态须新 run 从头重放，见 BKT-021。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §139–141/299–309，L2285–2336、L4345–4450。复用标准 core 表并用 BACKTEST＋runScope 隔离，不另造 backtest_order/position 领域；冻结后不能动态换当前 Champion 或读当前 Live 配置，单 run owner 由 claim/lease/DB 状态协调。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

### 原文条件性与未来能力

#### BKT-008 允许带缺口标记的研究数据模式

用途：在明确知道数据缺失影响的前提下研究不完整历史。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §25–27，L531–584。
- 原文归属与关联：backtest 条件性质量政策；BKT-002 默认严格质量。
- 原文性质与限制：原文未来 ALLOW_GAP_WITH_MARKER，不能自动造假 Kline；与默认 FAIL_ON_GAP 分开记录。标记如何影响指标／结果解释仍需正式契约，未批准采用或延期。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-009 研究评价期内的冷启动行为

用途：观察历史不足时指标逐步就绪对策略表现的影响。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §84–87，L1525–1600。
- 原文归属与关联：backtest 可选研究模式；BKT-005 默认充分热身。
- 原文性质与限制：原文未来 ALLOW_INDICATOR_WARMUP_DURING_EVALUATION；默认 REQUIRE_WARMUP_BEFORE_EVALUATION 不变。不能把普通热身不足静默当冷启动，指标未就绪与绩效解释需进一步定义；未批准取舍。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-010 扩展到多品种历史回放

用途：在同一运行中按一致时序处理多个品种。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §103/105，L1846–1866、L1885–1899。
- 原文归属与关联：backtest 原未来能力；现有单品种数据与运行隔离不直接证明已支持。
- 原文性质与限制：原文 V1 可先单 symbol，但 schema 不写死 BTC；未来多 symbol 须定义全局事件时间顺序与稳定 tie-breaker。这里只提取扩展能力，不按最小版本假设自行延期或批准单品种最终范围。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

#### BKT-011 扩展到多周期历史回放

用途：让不同周期的数据按明确可见时点共同参与策略回放。

- V1 来源：[06A](../../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) §104–105，L1867–1899。
- 原文归属与关联：backtest 原未来能力；与 BKT-006 可见时点约束相关。
- 原文性质与限制：原文当前一个 primary interval，未来多 timeframe 需明确事件顺序／可见性；不能把未完成大周期 candle 提前作为已知数据。完整规格未在 06A 提供，不将字段存在当功能已具备。
- 证据：06A/B/C 已读，相关运行语义沿本文件追加点核对；06D 已核本文件评价组，15I 已关联，14G 已核，本组必要全局关联已核，具体差异见C，未执行原测试或开发命令。讨论：未讨论。

### 历史模拟成交与证据

06B 的公共模拟能力以 trading 为唯一主记录：TRD-028 模型冻结，TRD-029 收盘价／成交时间，TRD-030 标准全量成交，TRD-031 手续费，TRD-032 滑点，TRD-033 含费预算与数量；原未来复杂执行和下一根价格分别沿 TRD-036/038。这里只补回测独有上下文，未复制已有算法或再建字段编号。

#### BKT-012 为回测固定交易所规则假设

用途：明确历史模拟采用哪份交易约束，防止同一历史因今天的规则变化而漂移。

- V1 来源：[06B](../../../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §34–40/81–83/122，L643–737、L1395–1440、L2211–2267。
- 原文归属与关联：backtest Run 与 ExecutionModel；TRD-008 为共同规范化／准入主记录，TRD-028 为模型版本。
- 原文性质与限制：V1 可使用 Run 固定 SymbolTradingRulesSnapshot，保存 revision 与假设；不默读当前 Live 最新规则。至少 stepSize、数量上下界、minNotional，规范后重新检查；准入仍优先由共享 TradeEligibility 负责，模拟器仅防御性校验。规则历史会变化，本文未定义按历史生效时间重建全量规则的能力，固定快照不能声称真实还原当年规则。
- 证据：06B 全文与既有 05E/15H 模拟组必要关联核对；06C/D 已读，15I 已全文关联，14G 已核，本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-013 查看回测交易与模拟依据

用途：逐笔解释信号之后如何得到成交价、费用、数量与拒绝结果。

- V1 来源：[06B](../../../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) §56–58/94–99，L987–1040、L1604–1708。
- 原文归属与关联：backtest 按 Run 查询；TRD-024 标准订单／成交查询、POR-023–026 统一 PnL，运行摘要见 BKT-018，完整绩效报告见 BKT-034，详细界面见 COM-147/153。
- 原文性质与限制：V1 推荐持久每笔 Order/Fill，按 run 查订单、成交、拒绝和 execution evidence，展示信号时间、referencePrice、滑点、Fill、数量、费用、PnL、模型和规则版本；追溯 datasetRevision 与冻结策略／执行模型。JSON 或独立证据表、批量写和紧凑轨迹是实现／规模选择，不单列功能，不从展示数值另算 PnL。
- 证据：06B 全文与既有 05E/15H 模拟组必要关联核对；06C/D 已读，15I 已全文关联，14G 已核，本组必要全局关联已核，具体差异见C。讨论：未讨论。

### 回测运行、重跑与完成核验

#### BKT-014 创建并冻结完整回测定义

用途：准确保存一场回测所有会影响结果的输入。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §5–10/27–30/100–102/135–137，L130–266、L495–563、L1602–1675、L2187–2238。
- 原文归属与关联：backtest RunDefinition；STR-006、BKT-003/005/012、TRD-028 分别维护其来源身份。
- 原文性质与限制：V1 创建即冻结策略／配置、确切代码修订、数据及范围、热身、初始资金、执行／交易规则、时钟／基线政策和种子；canonical definitionHash 同时覆盖身份和有效值，改输入建新定义及新 run。初始资本可配且 >0，当前从空仓开始；InitialPortfolioSnapshot 带仓起跑是原未来选项。运行期无在线 AI／Binance 依赖，未来 AISnapshot 须预冻结；结果仅研究证据，不激活 Champion 或改变生产。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §3/125–131/310–312，L214–265、L2067–2166、L4451–4490。15I 将 RunnerSemanticsVersion 明确纳入输入与 definitionHash；SELL→BUY、same-event 和热身政策变化都需要版本变化，不能只用最终收益标识行为。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §13–18，L476–614。创建界面必须选择精确冻结数据，不用latest；请求字段名historicalDatasetId仍须映射到06A/C datasetRevision身份，不能只绑定逻辑集合。14G要求异步202／身份，不在HTTP同步跑完整回测；runtime精确绑定沿06C/15I而非最新代码。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-015 在回放前核验完整输入

用途：在产生第一笔业务事实前解释运行是否具备完整条件。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §14–16/22–30/143，L320–367、L428–563、L2329–2344。
- 原文归属与关联：backtest preflight；BKT-002/005 数据和热身、STR-005/007 冻结版本状态。
- 原文性质与限制：V1 核对不可变可执行版本及匹配配置、READY 数据／hash／symbol／interval／区间／热身、可执行模型与规则、初始资金和 BACKTEST 模式、代码修订。无需 Champion，CANDIDATE/SHADOW/CHAMPION/RETIRED 可用于历史研究，DRAFT 默认拒绝。失败 VALIDATING→FAILED 且不产订单／成交／仓位；不能用共享运行注册成功代替业务 preflight。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-016 按明确状态启动一次回测

用途：区分已创建、已校验、运行中和终态，并避免重复启动同一运行。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §11–21/31–37/112–117，L267–427、L564–669、L1838–1929。
- 原文归属与关联：backtest Run；COM-087 资源准入、COM-085 持久工作及 BKT-007 隔离不取代领域状态。
- 原文性质与限制：V1 CREATED→VALIDATING→READY→RUNNING→COMPLETED，异常／取消分别 FAILED/CANCELLED，终态不再 RUNNING。READY 未产生交易事实；启动需 DB 协调且同 run 仅一个活动 owner，重复 Start 返回已有状态或冲突。不同 run 可并行，单 run 顺序；原可选 maxConcurrentBacktestRuns、拒绝稍后启动或 READY 队列沿共性资源政策，不据此建立新调度功能。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §8–11/78–89，L331–442、L1607–1769。14G共同研究视图QUEUED/SUCCEEDED/CANCEL_REQUESTED等需映射原CREATED/READY/COMPLETED及取消标记，不覆盖领域枚举。能力由后端状态／阻断判断而非仅权限；durable RESEARCH Job与15I可用bounded executor的阶段建议保留差异，COM-085/087承接。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-017 固定同次评估内卖出与买入的处理顺序

用途：解释同根行情释放的资金何时可供新开仓使用。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §42–57/108–111/146–148/172，L728–967、L1773–1837、L2376–2418、L3034–3102。
- 原文归属与关联：backtest Runner 行为；STR-020 一次评估与 TRD-003/004 执行时准入，POR 结算仍为原权威。
- 原文性质与限制：V1 Runtime 先基于事件起点快照一次产生不可变结果，再稳定处理 SELL→BUY→非执行决定，最多一个 BUY；前序 SELL 结算释放的资金可供同次后续 BUY，后者按当时权威状态重新准入。不能每卖一仓重算剩余决定或延至 N+1 才结算。§48 提到 positionId/business stable key，§81 又要求跨 run UUID 无关的逻辑身份；具体排序键需保证跨 run 稳定，不能未经验证采用随机 UUID。未来全部动作使用事件前资金快照须新 Runner 语义版本，未批准取舍。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §148–153，L2453–2547。15I 补清：不依赖随机 UUID 生成顺序，推荐 positionEntrySequence／origin evaluation sequence＋ordinal 等稳定逻辑键，已有 M4 稳定键可复用。稳定业务顺序已获原文支撑，具体编码仍未由本轮批准。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-018 查看运行阶段、进度和基础结果

用途：了解回测处理到了哪里并追查其定义、状态和结果摘要。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §58–60/98–99/104–106/112/138–141，L968–1011、L1572–1601、L1702–1758、L1838–1855、L2239–2316。
- 原文归属与关联：backtest 查询；BKT-013 逐笔执行、BKT-022 复现比较，绩效见 BKT-024–034。
- 原文性质与限制：V1 查询 run／progress／summary，区分热身与评价已处理／总数、当前事件／回放时间；进度只用于运行观察，不能改变策略。摘要含处理量、交易量、资金权益与开放仓位数，必须从审计事实重建；百分比与批量写频率不是金融规则。业务时间与机器耗时分开，COM-046 承接结构日志和低基数指标，不为各 counter 新建点。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-019 在一致边界取消回测

用途：停止不再需要的运行，同时保留已产生的可解释事实。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §20–21/61–63/151，L404–427、L1012–1054、L2457–2470。
- 原文归属与关联：backtest Cancel；COM-074 协作取消，领域状态由本模块确认。
- 原文性质与限制：V1 用户 cancelRequested 后在 Kline 间等安全边界生效，必须完成当前 logical execution unit 或恢复一致状态，不能停在订单已保存但 Fill 未应用中间。CANCELLED 区别 FAILED，可留部分审计，但不作为正式指标比较／晋升结果，不能把部分完成伪装成功。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §80–83/96–100，L1631–1691、L1859–1913。界面Request Cancellation只请求，CANCEL_REQUESTED不等于CANCELLED；超时先查权威状态，不另发新运行或伪造成功，沿COM-002。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-020 识别运行失败并保留失败位置

用途：分清策略正常没有交易和回测本身不可信的中断。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §19–21/64–71/130，L388–427、L1055–1165、L2121–2128。
- 原文归属与关联：backtest failure；TRD-011 正常业务拒绝、COM-093 工作恢复与 BKT-021 重跑。
- 原文性质与限制：V1 无资金、仓位上限、利润不足等业务 BLOCK 保存结果后继续；数据 hash 错、乱序／时钟倒退、冲突 Fill、串 run、未知冻结模型／异常不变量等进入 FAILED。保留 stage／event／correlation 与脱敏摘要，日志保存技术堆栈而非密钥；部分输出仅排查，非 COMPLETED。06C 明确终态不原地恢复，但运行时崩溃留下 RUNNING 如何与 worker lease 核对，已由下述 15I 给出推荐政策，不能凭普通 job 重试自动 resume。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §271–274/290–297，L4047–4093、L4220–4314。15I 推荐旧进程遗留 RUNNING→FAILED，reason=PROCESS_INTERRUPTED，保留部分审计并新 run 重放；§271 也提 INTERRUPTED／正式 recovery state，但这些不在 §133 canonical 枚举，本轮不新增状态。没有完整 checkpoint 语义时不尝试无缝中途 resume；普通 worker 重新排队不凌驾此边界。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-021 用固定定义重跑并标明复现精度

用途：在新运行中重现旧输入，准确区分完全复现和代码已变的研究。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §69–76/152–156，L1126–1238、L2471–2555。
- 原文归属与关联：backtest Rerun；BKT-014 定义、BKT-022 结果比较、COM-093 启动／还原。
- 原文性质与限制：V1 FAILED/CANCELLED 不原地 resume，clone 原定义建新 runId 从头 replay；Exact Rerun 必须同 definitionHash 且确切 runtime revision 相同。当前代码不同则拒绝 exact 或标 NON_EXACT_RUNTIME_REPRODUCTION；不能把旧 SHA 写入元数据却运行新代码。本文未提供自动取回／部署历史代码能力；未据此批准容器或后台执行方案。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §181–184/271–274，L2877–2927、L4047–4093。15I 对 runtime mismatch 的 exact 例外仅是能真正运行保留的相同 artifact/runtime；本文仍未给自动部署历史产物的完整能力，不把记旧 SHA 当复现。崩溃后的推荐新 run 与本点统一。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §82–84，L1659–1697。UI rerun新run并记录sourceRunId，旧输入／指标／hash不改；非语义label若正式contract支持可改，不影响定义证据。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。
- 11C关联：[11C](../../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §81–84/174–183，L1356–1413、L2636–2746。演化可对高价值候选做推荐的fingerprint复验，系统故障有界attempt；评价FAIL不重复求PASS，相同成功结果不一致标确定性违规，不能选更好者。编排主点EVL-031，原有有意新Run复现功能仍保留。

#### BKT-022 比较重复回测的业务轨迹及首处差异

用途：检查相同输入是否产生相同过程，避免只看最终收益碰巧相等。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §77–88/107–111/126–134/157–160/165–166，L1239–1432、L1759–1837、L2055–2186、L2556–2606、L2676–2707。
- 原文归属与关联：backtest determinism comparison；BKT-007 隔离和 BKT-021 精确重跑是前提。
- 原文性质与限制：V1 对 normalized业务轨迹生成有 schemaVersion 的 fingerprint，覆盖信号／决定／意图／成交经济值／仓位／资金与事件次序，不仅最终权益。逻辑仓位／订单序列替代随机 UUID，数字和 JSON 规范化，排除 wall-clock、错误文案／本地化文本；业务 replay time 保留。比较 definitionHash、runtime revision、fingerprint；有 trace 时可定位首处差异，开发／测试环境建议显示不同记录。存储表／流式 hash 是实现方式，黄金指纹更新不代替版本语义变更说明。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §21–23，L667–728。14G独立展示VERIFIED/FAILED/NOT_VERIFIED/INDETERMINATE；decisionSequenceHash/economicResultHash与06C统一resultFingerprint须正式适配。复现通过不能自动证明无未来泄漏、无模型偏差或盈利；若有leakage检查单独显示。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

#### BKT-023 核验回测完整性并结算期末估值

用途：只有处理完全部事件且账务完整时才发布正式完成结果。

- V1 来源：[06C](../../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §89–99/161–163/172，L1433–1601、L2607–2652、L3034–3102。
- 原文归属与关联：backtest finalizer；POR-003/020/025–026 资金／估值和 BKT-022 指纹，不复制 PnL。
- 原文性质与限制：V1 COMPLETED 前检查全部评价 bars、无悬空准入／订单／Fill 应用／资金预留，资金自洽且指纹生成；summary＋fingerprint＋COMPLETED 原子保存。期末 OPEN/DEEP_HOLD 默认保留，不强制卖出，以最后评价 close 作净未实现估值并计入 Ending Equity；不是 realized profit。当前 SAME_EVENT_CLOSE/FULL_FILL 不应遗留未完成订单；未来 FORCE_CLOSE_AT_END 须显式运行政策，不能把测试清理冒充策略成交。
- 证据：06C 全文及已有策略／模拟／后台任务必要关联已核；06D 评价已核，15I 旧实施已全文关联，14G 已核，本组必要全局关联已核，具体差异见C，未运行原测试。讨论：未讨论。

### 指标、研究评价与报告

#### BKT-024 计算、保存并重算有版本的指标快照

用途：让同一场回测按明确算法生成稳定结果，并保留历史研究引用。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §1–9/67–72/102–103/110–117，L23–200、L1088–1200、L1694–1760、L1859–1978。
- 原文归属与关联：backtest metric calculation；BKT-023 完成事实为输入，COM-127/128 保护被研究引用的数据。
- 原文性质与限制：V1 仅 COMPLETED 且有定义／指纹／摘要／审计／终值的 run 生成正式指标；FAILED/CANCELLED 只有诊断。固定 resultFingerprint＋metricDefinitionVersion＋规范值形成 metricHash，calculatedAt 不参与，算法变更新版快照而非覆盖。可由保留的审计重建，研究引用快照不建议物理删除。指标后处理失败独立记状态／错误，不回改运行为 FAILED；异步 PENDING/CALCULATING/COMPLETED/FAILED 是可选实现，同步也允许。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §194–198/229–237，L3051–3128、L3505–3607。15I 将 06D 中部分建议补充指标（起始权益、已／未实现、费用、开放仓位数、最长无资金 bars 等）列为 M6 必备输出；这里只记录来源强度，不据此替用户批准。原算法升级仍新 metricDefinitionVersion，指标失败不改 run 完成事实。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-025 查看净收益、回报和费用归因

用途：把已实现收益、未平仓估值和费用一起解释，避免只看已平仓利润。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §10–12/17–25/42–43/124–126/139，L201–268、L328–461、L706–742、L2069–2122、L2307–2316。
- 原文归属与关联：backtest 聚合；POR-023–026 权威 PnL／估值与 BKT-023 期末权益，TRD-031 模拟费用。
- 原文性质与限制：V1 NetPnL=EndingEquity−StartingEquity，Return=NetPnL/StartingEquity，且须与 Realized＋Unrealized 对账；只容许明确 rounding policy 的差异，超出则计算失败。统一基础币与 BigDecimal，金额不能混币直接相加；费用汇总全部 entry/exit Fill feeQuoteValue 各一次，未估值费用阻正式计算。展示百分比不改变内部小数率，Metrics 不重造估值或手续费公式。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §24–25，L729–777。指标只格式化，须连同单位／样本数／评价版本呈现；Exposure是14G显示线索，06D/15I未给定义，不能自行计算并当V1已明确指标。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-026 按完整仓位生命周期统计交易表现

用途：知道交易次数、胜负和盈亏比来自哪些真正完成的交易。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §13–16/26–37/64–66/127–132，L269–327、L462–648、L1042–1087、L2123–2219。
- 原文归属与关联：backtest trade statistics；POR-011/013/023–024 与 TRD-018 为成交和仓位原事实。
- 原文性质与限制：V1 一个独立 Position 最终 CLOSED 才计一次 Trade，多 entry/exit Fill 或分段退出不多算。胜／负／平按净 PnL；WinRate 和 LossRate 分母包含平手，故和可小于 1。GrossLoss 与 AverageLoss 为正损失绝对值，无相应胜／负交易的均值 null；零 Trade 的比率 null，不伪造 0。ProfitFactor=GrossProfit/GrossLoss，有盈利且无亏损时用 null＋POSITIVE_WITH_NO_LOSS，均零用 NO_PROFIT_NO_LOSS，不造 Infinity。原未来 Average Trade Return 沿本组保留。§15 未关闭分类包括 PENDING_EXIT，但 06C 不允许 unresolved execution 完成；此分类不授权带未结订单发布正式结果。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §203–216，L3199–3372。如果原 M4 按 allocation 保存多条 TradeRecord，指标必须按 Position 完整生命周期聚合，不能直接 count 记录行。无亏损和零交易的 typed-null 语义再次明确。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-027 统计已完成交易的持仓时间

用途：观察资金在已完成仓位中持续占用多久。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §33/38–41/133，L546–569、L649–705、L2220–2231。
- 原文归属与关联：backtest holding statistics；POR-011 仓位业务时间，BKT-026 完整 Trade 范围。
- 原文性质与限制：V1 采用 replay 的 closedAt−openedAt 统计均值和最大值，以 Duration／秒表达；未平仓不进入 completed holding stats，零交易为 null。maxOpenPositionAgeAtEnd 是原可选额外报告，不能混入已完成平均值或用机器处理时间代替。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-028 查看完整权益曲线和最大回撤

用途：暴露持仓期间的浮亏及其峰谷，防止只看平仓点漏掉风险。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §44–52/98–101/118–119/134–135，L743–888、L1628–1693、L1979–2006、L2232–2269。
- 原文归属与关联：backtest equity/drawdown；POR-025 权威逐点估值，COM-022 统一数字／时间展示。
- 原文性质与限制：V1 在评价开始前保留 StartingEquity 点，每根评价 Kline 所有执行／结算后记录权益，开放仓位按当前 close 估值。由完整逐事件曲线求历史峰值、peak−equity 和除以 peak 的回撤率，记录最大金额／率及峰谷时点；不得用仅平仓点或 UI 降采样结果计算。查询可按范围／分页／降采样展示，原未来 drawdown/recovery duration 未列必选；Sharpe/Sortino、alpha/beta 等是 §3 后续研究线索，本文不提供正式算法。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-029 统计最大资金占用

用途：评估一次回测中资金最紧张的程度。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §53–55/63/136，L889–930、L1028–1041、L2270–2281。
- 原文归属与关联：backtest 聚合；POR-007 是 capitalUtilization 定义唯一主记录。
- 原文性质与限制：V1 直接消费 PortfolioSnapshot 的正式资金利用率并对完整评价点取最大值；原推荐(frozen＋positionCapital)/(available＋frozen＋positionCapital)与成本分配口径一致，不因市价变化另造指标公式。指标不能反向改变当场资金分配。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-030 统计无法按配置开仓的连续时长

用途：知道资金虽未归零但不足以开启下一配置仓位持续了多久。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §56–62/137–138，L931–1027、L2282–2306。
- 原文归属与关联：backtest no-capital statistics；TRD-004 准入、POR-002/006 原资金规则。
- 原文性质与限制：V1 每个评价事件末以 frozen trading/eligibility config 的 minimumRequiredEntryCapital 判定，available 小于要求即 NO_CAPITAL，不是 available==0，也不从报告猜阈值。沿 replay Event Time 形成区间，持续到终点时截在最后评价 closeTime，记录最长秒数及 bars；其他原因阻开仓不自动等同资金不足。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-031 定义可追溯的评价条件和目标

用途：明确用哪些条件判断研究是否合格，而不隐含一个万能分数。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §73–77/84–88/104–105，L1201–1277、L1373–1455、L1761–1787。
- 原文归属与关联：backtest EvaluatorDefinition；experiment对照EXP-016与Walk-Forward选择EXP-032有各自主记录，不能用评价目标字段推导自动排名。
- 原文性质与限制：V1 不可变 name/version/hash，hard constraints 与 objectives 分开，使用 typed MetricKey 和 GT/GTE/LT/LTE/EQ，避免任意 JSON path／表达式。可记录多目标方向，无强制通用加权分数；tradeCount≥30、回撤≤15%只是原示例，非 QSP 默认推荐或本轮批准阈值。ABSOLUTE_ONLY 当前完整支持，BASELINE_RELATIVE 是原可选扩展，比较约束见 BKT-033。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-032 评价指标并解释通过、失败或无法判断

用途：让每项约束结果和原因可见，同时保留未知状态。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §78–87/106–109/142–145，L1278–1436、L1788–1858、L2347–2402。
- 原文归属与关联：backtest EvaluationResult；BKT-024 指标、BKT-031 定义，evolution 晋升另有 gate。
- 原文性质与限制：V1 固定 MetricSnapshot＋EvaluatorDefinition 生成不可变结果和 evaluationHash；全部约束满足 PASS，明确不满足 FAIL，必要指标缺失／无定义则 INDETERMINATE，不把 null 当 0。保存 expected/actual/operator/status/reason 和目标值；没有自动候选排序、Champion 或 Live 激活，AI 不能改指标／判断事实。原 §81/82 对“同时有失败约束和未知约束”的总体优先级未明确，07/08/09/11相关评价并未明确替本点确定总体优先级，保留原文缺口。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §247–254/340，L3722–3814、L4799–4924。15I 同样分别写至少一项明确失败为 FAIL、必要指标无定义为 INDETERMINATE，未额外给混合时优先级；该缺口仍保留，不能用重复陈述假装解决。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-033 核对回测之间是否具备严格比较条件

用途：在比较策略差异前说明输入差异可能造成的误导。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §88–93/146，L1437–1539、L2403–2414。
- 原文归属与关联：backtest metric comparison；区别 BKT-022 同定义复现比较，experiment 负责多候选工作流。
- 原文性质与限制：V1 返回 COMPATIBLE/PARTIALLY_COMPATIBLE/INCOMPATIBLE 并检查数据修订、评价范围、初始资金／组合、执行模型、交易规则和指标版本；策略版本／配置可不同，正是比较目标。不同数据或费用／滑点不能默认严格 A/B，兼容性本身不作优劣结论。若采用 baseline-relative Return/Drawdown 差，必须满足同条件约束；部分兼容的具体判定仍待更完整规格。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §255–258/310–312，L3815–3858、L4451–4490。严格兼容另需 clock／runner semantics 相容，不同 RunnerSemanticsVersion 不能默认严格兼容；PARTIALLY_COMPATIBLE 的细分仍未定义。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §69–77，L1516–1606。跨研究兼容性视图沿COM-152，不兼容可并列看但不计算正式差值／改善百分比；UNKNOWN展示值不是原06D三态的静默扩充。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

#### BKT-034 阅读带来源和假设的回测报告

用途：把表现、开放仓位、评价和模拟限制放在同一可追查结果中。

- V1 来源：[06D](../../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) §94–97/116–119/153，L1540–1627、L1947–2006、L2739–2803。
- 原文归属与关联：backtest report projection；BKT-013 逐笔依据、BKT-018 基础状态、BKT-024–033 指标／评价主记录。
- 原文性质与限制：V1 报告包含 run／dataset／strategy 元数据、执行假设和费用滑点、指纹、指标、可选评价、权益／回撤曲线、交易摘要、开放仓位及审计引用。报告可从原事实重建，非新权威；undefined 显示 N/A 而非 0，分页与展示降采样不改计算。研究证据不等于生产晋升；15I/14G 都未定义通用导出命令，界面交互见 COM-147/153，不凭报告对象字段新增导出功能。
- 15I 关联核对：[15I](../../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) §259–265，L3859–3986。普通 GET 不启动 run、重建 dataset 或隐式算缺失指标；build／freeze／start／cancel／metrics／evaluate 使用 typed commands，HTTP 幂等与领域身份各自保护，沿 COM-002，不复制一套通用命令功能。
- 14G 界面核对：[14G](../../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §19–28/111–115/122–123，L615–825、L2106–2222、L2336–2372。COM-147/153承接页面／产物展示；曲线由后端投影而非浏览器从交易重建账本，标清BACKTEST并可跳历史行情上下文。14G仍未定义通用导出命令。
- 证据：06D 全文与 06A/B/C、既有 portfolio／trading 必要关联核对；15I 已全文关联；14G 已核，研究模块本组必要全局关联已核，具体差异见C。讨论：未讨论。

## C. 关系、差异与待查

- 06A §44–48 的表和字段、§116–135 的测试／实施／验收只作能力证据，不执行旧命令或拆为独立功能；分块存储等优化沿 BKT-003 记录，不当产品取舍。
- 历史行情修订 MKT-020 与冻结研究输入 BKT-003 分属原数据和固定运行输入；COMMON 的数据保留、归档与完整性复用原编号，不复制规则。
- 06B §100–122 测试／实施／验收仅作功能证据，未执行开发指令；执行幂等与 run 恢复不是同一个承诺。
- 06C 表／组件／测试／实施／验收只作本组证据；15I 已补核 BKT-017 稳定逻辑排序与 BKT-020 崩溃推荐失败后新 run 重放。INTERRUPTED 不是该文 canonical 状态，不自行增加。
- 06D §124–153 测试／实施／验收作为同组证据，未执行旧指令；未知与失败混合约束的优先级、比较部分兼容定义仍为已定位的原文设计缺口。统计显著性／Monte Carlo 等只属原后续研究线索，未提供算法或拆成已明确功能。
- 第4步研究关联：EXP-014/015/016调用已有BKT运行／指标／评价及比较，不重建第二套回测；Walk-Forward EXP-020/023/031/033区分各phase与事前选择，EXP-041统计复用完整Position计数，不能平均窗口胜率。SHD-004/010复用经济链但用实时观察屏障，其恢复不等BKT-021新run从头重放。EVL-001组合引用、EVL-031只重试系统故障，研究评价失败不能反复求PASS；RSH-014/023区分兼容复用与独立复验，重跑同份数据不自动等统计独立。
- 历史／归档关联：[12F](../../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §61–66/87–94（L1243–1321、L1606–1708）规定归档载入新来源依据及值／顺序／closed／时间保真，同时明确已有DatasetRevision保持物化或引用verified archive。COM-132主记载入，不应一概断言载入必换revision；BKT-021的exact仍须相同冻结定义／真正相同runtime，内容像旧数据不自动证明身份与来源相同。未新增自动部署历史runtime能力。
- 共性关联：研究定义引用COM-101的有效配置来源，冻结仍属BKT-014，COM-085/087/093调度／容量／重启不覆盖域run状态；COM-109/238的产物复现不同于BKT-022经济轨迹复现。COM-059完整性、COM-127/128/132留存／归档、COM-190回放时间、COM-147/152/153界面／产物及COM-194–206/227/228验收均已定位；只有引用和验证义务，未运行测试或生成结果。
- 可讨论性与缺口：34点按数据／回放／运行／评价分组；各指标组有独立用途，公式／参数／字段保留在点内，不再拆新功能。BKT-008–011、014带仓／AI输入、023强制期末平仓等原未来／可选性质保留。真缺口包括导入格式／界面、崩溃别名与具体checkpoint、界面状态／hash／Exposure映射、混合失败／未知优先级、部分兼容细分与历史runtime取得方式；全局检查与已知限制见[INVENTORY](../INVENTORY.md)。

- 14G的统一状态、数据标识／质量、复现hash、Exposure及通用job接续只作界面适配线索；与06A–D/15I差异见相关主点，不用前端示例覆盖领域规则。

## D. 讨论记录

本模块无用户功能取舍。全局检查见[INVENTORY](../INVENTORY.md)，首卡与等待位置见[STATE](../../STATE.md)。
