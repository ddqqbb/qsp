# QSP 本地模拟数据与情景维护

本目录只服务独立 HTML 产品演示。所有金额、交易对身份、市场报价、订单、成交字段、费用、资金、策略、结果及核清依据均为合成夹具。不能使用真实密钥、账户、私有交易记录或真实 API，不把演示操作视为正式 V4 业务/经济/安全实现。

## 1. 现有数据与入口

| 文件 | 现有函数 | 维护边界 |
| --- | --- | --- |
| `fixtures/legacy-config.js` | `defaultConfig`、`leaf`、`group` 及旧字段定义 | 原 R02 配置夹具，也是旧配置阅读和 V4 新编辑器重编的兼容依赖；不能把旧配置当已核新版 |
| `fixtures/initial-state.js` | `fixture()` | 唯一原默认状态：BTC、ETH、SOL、公共模拟账户、REAL/Shadow 周期、源策略、固定快照、原订单和份额、数据集、回测与历史摘要 |
| `fixtures/v4-start.js` | `v4StartFixture()` | 新独立 V4 起步夹具；三个空周期交易对、每对一份经原配置校验的源策略、15,000 USDT 公共现金及独立 BNB 储备。不是旧配置迁移 |
| `scenarios/catalog.js` | `scenarioFixture`、`scenarioKey`、`scenarioFromSearch` | 固定情景清单和白名单身份；原始情景保留原键，新情景独立存储及显式地址 |
| `generators/candles.js` | `candleSeries(p,offset,n)` | 固定公式和输入决定合成 15m 时间根及指标；USDT 成交额与主动买入成交额为独立合成字段，缺口保留位置 |
| `generators/curves.js` | `curve(start,end,kind,seed)` | 原 34 点合成曲线和 SVG 输出；种子是现有可复现扰动参数，曲线不能作为实际成交、费用、NAV 或收益计算依据 |
| `scenarios/transitions.js` | `transition(src,sym,purpose,action,a)` | 原共享状态模拟操作：以副本推进，保留原作用域和确认入口；不是正式事务或真实执行器 |
| `scenarios/strategy-share-proof.js` | `demoShareProof(p,k,r,q)` | 原 BTC-REAL-001 / BTC-LB-21 指定核清夹具；必须保持 STR 原闭包位置。其余份额不能从缺少订单或事实推定已核清 |

`manifest.json` 是唯一源码合并顺序。上述文件是经典 inline script 的有序片段，并非独立 ES Module；核清夹具与 STR 的规则在同一闭包中。新文件须纳入构建清单；本说明、测试和记录不拼入产品 HTML。`src/core/`、各模块仍使用一份共享演示状态，禁止为某一页面另外发明不一致的余额或持仓。

## 2. 情景工作区与现有操作

| 情景 | 原函数/动作 | 已有合成行为与限制 |
| --- | --- | --- |
| 默认/重置 | `fixture()`；`reset` | 预置正常/暂停周期、SOL 空周期、历史任务、部分成交；明确确认后仅重建当前所选情景全部交易对及其数据；其他情景保留 |
| 行情缺口及恢复 | `marketScene`、`candleSeries` | 只切换准确交易对行情质量，生成三处近期根缺口；指标与占比缺证时不可用 |
| 行情推进/观察 | `tick`、`print` | 合成报价推进不生成交易；合法观察只增临时打印，不冒充正式轮或关键事实 |
| 公共来源差额/核清 | `accountScene`、`legacyScene`、`legacyCheck` | 预置公共限制、指定遗留责任和确认；保留其他范围、原消耗及冻结历史 |
| 交易责任情景 | `orderUnknown`、`orderCheck`、`sell`、`cancel` | 未知占用保持；原委托核查、人工卖出和部分成交余量取消。当前没有完整模拟撮合/Fill 流，不能将委托建立当成交 |
| 资金/运行 | `init`、`fund`、`settings`、`lock`、`end`、`reboot`、`recover`、`risk` | 真实与虚拟用途在合成范围内独立；仍调用原预览、确认、控制及缺证限制。旧周期固定计划缺失不补值 |
| 应用与改绑 | STR 的 `buildApplication`、`confirmApplication`、`demoShareProof` | 默认不选旧份额，原指定夹具仅覆盖可证明情景；未知/原责任不完整时拒绝，不因显示需要放宽正式规则 |
| 回测 | `dataset`、`datasetReady`、`task`、`advanceTask`、`cancelTask`、`datasetDelete` | 原固定输入和多策略配置、全局历史槽、合成进度与结果；不声称真实 1s 正文或正式回测计算 |

现有触发入口继续保留在 `src/core/events.js` 与 STR 原操作接缝。UX02-A 增加独立情景选择，详见下节；原始默认 fixture 不改。已有固定 V4 配置的临时观察仅报告准确快照身份及未执行正式信号结果，不机械替换旧编号伪造 TRUE/FALSE。原旧固定配置的 R02 观察示例仍保留。

## 3. 后续新增演示数据的约定

- 先说明需要演示的模块/功能、合成数据规模、所需情景和边界，再按实际需要增加数据；默认情景、已认可截图及交互不随意变化。
- 固定事实使用独立 fixture；规模数据按需生成。新增生成器应具有可记录的种子、版本、输入身份与确定的时间基准（不使用不可控随机数冒充可复现结果）。现有 candleSeries 以确定公式生成，现有曲线使用 seed；报价变化后原序列按当前输入重新生成，并非持久化历史行情；操作时间目前仍使用系统时钟，不宣称全部事件完全可复现。
- 所有生成对象保留准确交易对、用途、运行、份额、订单、快照等关联身份；同一模拟操作在共享状态中更新相关事实，页面仅投影，不使用独立造数掩盖不一致。无证据字段保持未知，不能填 0 或用错误量额推算。
- 情景切换保持独立身份、明确恢复/重置范围以及未保存编辑和待确认操作的处理方式。`default` 保持原 `VERSION`、原结构与 `qsp-ui-demo-str05b-preview-v1` 键；`v4-start` 增加明确 `demoScenario` 标记及 `qsp-ui-demo-str05b-preview-v1--v4-start` 独立键。只允许清单中的情景身份；非默认窗口地址显式携带 `scenario`，独立窗口名称按情景区分。切换确认后回目标首页、停止原报价播放、清理原草稿/确认上下文；其他窗口仍属于原情景。重置只针对当前情景，保留原修订冲突拒绝。原始数据不自动迁移或升级。
- 已保存记录仅在身份及基本结构核对通过时读取，打开不无意义重写。无效/异情景记录保持原字节，使用有提示的本窗口临时进度。存储失败时仅在本窗口内按情景保留临时副本；如果持久记录发生冲突不自动合并或覆盖。查看器不能更新地址时明确提示重开可能需重新选择；真实跨窗口和刷新持久化仍待验证，不把本地隔离示例当正式事务。
- 大量 K 线、日志、历史订单、快照、回测结果应按需生成、分页或有界加载；不要把大规模样本 JSON 或多个完整生成 HTML 当作长期源码。情景和生成器依赖保持轻量，不引入后端、数据库、外部网络或框架。
- 正式评估、费用、实际来源和权限、N1/N2/N3、H/S、可靠恢复及 targetCapacity=0 等仍由正式设计约束；模拟数据不能新增、关闭或代替正式技术待验。各模块进一步优化时按实际有效合同核对，不直接吸收未验收临时稿。

## 3A. UX02-B 丰富交易情景（阶段已认可并授权同步）

新增 `rich-trading` allowlist 身份，使用独立 `qsp-ui-demo-str05b-preview-v1--rich-trading` 存储键与 `demoScenario` 标记。沿用 UX02-A 切换、恢复、重置及窗口隔离；原 default / v4-start 的数据、键与生命周期不变。`mock/fixtures/rich-trading.js` 构造独立合成公共账户及 V4 源配置，`mock/generators/trade-history.js` 使用固定种子、固定时间基准和有限数量生成原委托、逐笔 Fill、份额、快照与费用。仅在该情景缺少已保存进度或明确重置时生成，不在报价推进或每次页面刷新时再造数。

| 用途 | 订单 | 未结 / 历史 | 合成 Fill | 当前份额 |
| --- | ---: | ---: | ---: | ---: |
| BTC REAL | 246 | 20 / 226 | 454 | 24 |
| ETH REAL | 47 | 7 / 40 | 83 | 8 |
| BTC Shadow | 58 | 8 / 50 | 103 | 10 |

原订单 `demoFills` 为只读合成事实，具备唯一身份、symbol、purpose、run、关联份额、原快照、数量、价格、成交额、费用原币/价值及时间。原订单详情仅在该字段存在时展开逐笔成交（合成）表；普通旧订单保持原摘要。数量为整样本 lot，生成金额使用整数微 USDT；REAL 示例费用为独立虚构 BNB，按固定合成 600 USDT/BNB 价值表达；Shadow 示例费用为 USDT（合成 0.1%）。这不是 Binance 费率、正式费用保护或正式经济算法。各份额剩余数量、现金/完整成本、已实现收益、留存现金盈利、余额和剩余占用从同一批 Fill 事实推导；已清零历史份额仅保留原引用，不进入当前持仓。预置已实现退出均为正收益路径，负估值份额用于观察持仓变化；不实现正式亏损结算。NAV high 是固定合成估值路径的样本，不是实际可靠历史。两个 REAL 周期授权本金合计 37000 U，合成初始公共现金 50000 U，授权后公共现金 13000 U；公共 BNB 仅扣 REAL 样本实际费项。SOL 仍为空周期场景。

原模拟操作规则不修改。取消仅释放该单剩余占用，原 Fill/费用保持；未知须原结果核查。新人工委托不产生新 Fill，正式信号、真实撮合、完整经济/费用模型、正式调度与 owner 核清仍未实现；丰富样本不授予份额改绑资格。页面继续使用现有原列表，搜索、筛选、分页和大量数据的视觉/性能精修归 UX03 后续范围。新增独立模型测试从逐笔事实重新核算数量、成本、收益、费用与隔离，并执行真实 Chromium 内容加载的 `python tests/rich-regression.py`。真实窗口、刷新、跨窗口存储仍待验。

## 4. 本地验证

在 `demo/` 执行：

```sh
python build.py
python build.py --check
node tests/mock-regression.js
python tests/scenario-regression.py --suite lifecycle
python tests/scenario-regression.py --suite storage
python tests/rich-regression.py
```

`node tests/mock-regression.js` 使用 Node 内置模块和实际生成 HTML 的模型/夹具，仅用 DOM/存储桩完成初始化，不需 npm 依赖。它覆盖基础状态复现、指标与比例缺证、报价不产交易、原订单占用、用途隔离、固定计划/快照、指定核清证据及历史槽等代表性情景。测试只使用独立副本，不写入产品数据。它不代替真实浏览器、正式交易、安全或完整工程测试。未来有意改变演示行为时更新对应测试，`--verify-baseline` 仅用于此次无损源码迁移。浏览器运行始终只需完整 `index.html`。
