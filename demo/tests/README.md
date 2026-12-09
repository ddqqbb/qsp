# QSP 演示构建与回归

本目录仅用于开发期对本地合成演示进行回归。不会连接真实账户或交易接口，不会修改产品夹具、存储协议或正式 V4 业务合同。测试文件不参与 HTML 合并。

## 日常修改后

在 `demo/` 中执行：

```sh
python build.py
python check.py
```

构建只需要 Python 3.9+ 标准库（无需 npm、框架、后端或数据库）。常规自检需要 Node.js（实际验证使用 22.x）；检查现有 `index.html` 是否与 manifest 一致，执行独立临时副本中的构建测试，以及实际生成脚本的语法与模拟模型回归。正常功能改动允许生成新哈希；不要为了通过历史基线校验而覆盖 manifest 中的原迁移基线。

## 本次无损迁移验收

```sh
python build.py --verify-baseline
python check.py --verify-baseline
```

`--verify-baseline` 只用于要求字节与原 STR05-B 完全一致的无损迁移。后续有意更改产品源码时，不使用此开关。普通构建仍验证文件库存、模板、编码、路径、清单及内联结构；有意更改 manifest 顺序需人工检查依赖和回归，普通模式不保证所有语义顺序错误都能静态发现。

## 可选真实浏览器检查

安装 Playwright，并具备可使用的 Chromium（系统 `chromium`、`QSP_CHROMIUM` 指定的可执行文件或 Playwright 自带 Chromium）后，可执行：

```sh
python check.py --browser
python check.py --browser --windows --report ../check-result.json
```

`--browser` 分段运行 core、ux01a、ux01b、ux01c 、UX02-A lifecycle / storage 及 UX02-B rich scenario，检查实际 HTML 内容加载、导航、渲染、图表鼠标、策略应用、情景选择及生命周期。新增情景检查采用隔离存储桩、窗口参数桩及合成事件，不等于真实 HTTP / file:// 打开、独立窗口或刷新持久化测试。

各阶段也可单独运行（可选 `--report ../report.json`）：

```sh
python tests/browser-regression.py --suite core
python tests/browser-regression.py --suite ux01a
python tests/browser-regression.py --suite ux01b
python tests/browser-regression.py --suite ux01c
python tests/scenario-regression.py --suite lifecycle
python tests/scenario-regression.py --suite storage
python tests/rich-regression.py
```
`--windows` 在临时 127.0.0.1 静态服务及全新浏览器上下文中测试真实导航、弹窗、保存、原生 storage 事件、刷新和交易对隔离；不用实际用户的浏览器数据。若运行环境禁止导航，则标记 BLOCKED。没有绕过浏览器策略，不把未执行的检查视为通过。

统一入口 `check.py` 只读当前产品输出，负向构建用临时副本，报告指定到 demo/ 外。退出码：0 表示已请求检查通过（未请求浏览器项显式 NOT_EXECUTED，汇总 PASS_WITH_NOTES）；1 表示实际失败或未能运行请求的检查；2 表示已识别的 HTTP 环境阻塞且没有其他失败。UX04-F 已认可候选正常构建模式的 15 项构建、40 项模型/语法、197 项 Chromium 内容及操作检查分组通过（原业务断言保留，适配有界历史/成交摘要、固定目标预览及资金摘要定位），另通过53项联合专项检查；原197项报告与最终候选 SHA-256 一致，未重复执行；HTTP 窗口项被管理员策略阻断，0 项执行通过。原无损迁移额外的历史基线检查仅适用于原字节不变的 SRC06，不强制用于新 UI。仍需在允许独立导航的环境中验证真实窗口与存储；所有正式工程、经济、执行及未覆盖异常分支保持待验。

## 构建保护边界

`manifest.json` 是唯一运行片段顺序；`src/`、`mock/` 内的 HTML/CSS/JS 文件均须登记且只登记一次（模板独立，说明文件和 tests/ 不合并）。新增运行数据以已登记 JS 夹具/生成器提供。拒绝越界路径、符号链接、重复文件、遗漏文件、错误编码/换行、额外内联脚本或样式及不符合原静态模板边界的内容。按原字节拼接，不排序或包装闭包，不引入 ES Module 或运行时加载。失败时不覆盖原 index.html；成功原子替换。生成文件应随实际源码一并验收发布，不能手改生成文件代替改源文件。

## UX05 阶段专项检查（Human 已认可）

依次执行各批实际浏览器回归，`--baseline` 使用相应上一轮完整候选 HTML（A/A/B/C/D/E），不提交历史 HTML 副本。

```sh
python tests/backtest-workspace-regression.py --baseline <UX05A_HTML>
python tests/backtest-dataset-regression.py --baseline <UX05A_HTML>
python tests/backtest-task-form-regression.py --baseline <UX05B_HTML>
python tests/backtest-task-management-regression.py --baseline <UX05C_HTML>
python tests/backtest-result-regression.py --baseline <UX05D_HTML>
python tests/backtest-comparison-regression.py --baseline <UX05E_HTML>
node tests/backtest-fixture-regression.js <UX05F_HTML>
python tests/backtest-scenario-regression.py --report ../ux05g-scenario.json
```

UX05-G 原两个情景选择测试仅适配显式第四卡片数量；原操作断言继续执行。新测试使用实际第四夹具，不依赖给产品注入测试任务；独立待核执行者由模型测试副本验证。内容加载、隔离存储桩、窗口参数桩、模型参考断言不代替真实独立 HTTP/file:// 窗口或刷新持久化。

UX05-G 认可候选通过15项构建、40项原模型/语法、16项新增夹具模型、197项通用 Chromium、317项 UX05-A～F 及46项 UX05-G 专项浏览器检查。发布仅调整演示元数据及维护文档，旧候选的身份与检查结果保留，不能将原检查冒称新版本重复执行。原真实窗口阻塞及全部正式工程待验保持。

## UX06-A 模拟工作区专项（阶段成果）

使用当前已发布的 UX05-G 完整 HTML 作为只读父基线：

```sh
python tests/shadow-workspace-regression.py --baseline <UX05G_RELEASE_HTML> --report ../ux06a-shadow.json --screenshots ../ux06a-shots
```

核五标签页、独立虚拟权益及本金/预占、原持仓与订单表及操作、历史冻结、无活动/待启动、行情缺证、窄屏和16处其他模块 DOM 对照。Chromium 内容加载和隔离存储桩不代替真实窗口、持久化和正式工程验收。

## UX06-B 模拟持仓及订单专项（阶段成果）

```sh
python tests/shadow-orders-regression.py --baseline <UX06A_HTML> --report ../ux06b-shadow.json --screenshots ../ux06b-shots
```

仅扩展 Shadow 的持仓展示及当前周期原订单只读查询；复用原 REAL 表格、分页、筛选和详情，按用途隔离查询状态。原取消、核查、锁定及人工卖出操作和模拟数据不变。历史订单与成交摘要各每页30笔；成交摘要按订单汇总，不补造逐笔事实。旧丰富交易夹具存在部分成交和买单 USDT 费用，不能作为正式模拟撮合或费用规则证据。UX06-A 回归中三处原表格逐字比较改为原身份、顺序和操作入口比较，适配本次明确调整；其余断言保持。

## UX06-C 虚拟资金及运行配置专项（阶段成果）

使用上一批 UX06-B 完整 HTML 作为保护对照；可分三组执行以减轻浏览器资源占用：

```sh
python tests/shadow-funds-regression.py --suite funds --baseline <UX06B_HTML> --report ../ux06c-funds.json --screenshots ../ux06c-shots
python tests/shadow-funds-regression.py --suite config --baseline <UX06B_HTML> --report ../ux06c-config.json --screenshots ../ux06c-shots
python tests/shadow-funds-regression.py --suite protect --baseline <UX06B_HTML> --report ../ux06c-protect.json
```

使用原 `transition()` 的结果构建资金及未来配置预览；核对三种资金类别、原虚拟 NAV、公共/REAL 隔离、原预占和参数保护、同修订变化拒绝、待启动限制、固定费率及计划、分页和窄屏。只在测试隔离副本中补充流水与缺证，不改实际四情景。A 回归两项旧资金页结构断言按有意变更改为准确入口与原依据保护，其他断言保持；B 测试不改。真实窗口、刷新、跨窗口及正式工程仍待验。

## UX06-D 模拟周期生命周期及运行控制专项（阶段成果）

```sh
python tests/shadow-lifecycle-regression.py --baseline <UX06C_HTML> --report ../ux06d-lifecycle.json --screenshots ../ux06d-shots
```

检查原初始化分组与固定费率、首次启动、暂停恢复、方向独立、待恢复责任、原结束预览和同修订依据变化拒绝；核对原周期、订单占用、冻结摘要及公共/REAL 隔离。结束仍使用原本地合成模型，未知订单预置收尾不等于正式核清；原恢复责任不等于风险解除。A 中控制区 DOM 断言适配为原动作/方向逐项比较；C 的未修改页面比较只排除本次明确调整的 Shadow 控制区；其他保护断言保持。正式窗口、持久化和工程验收待验。

## UX06-E 实时判断及冻结历史专项（阶段成果）

```sh
python tests/shadow-history-print-regression.py --baseline <UX06D_HTML> --report ../ux06e.json
```

核默认关闭、最近120完整块、原缓存、有界刷新、首尾跳转、FIFO阅读锚点、受限只读、同周期及用途隔离；历史按本交易对原冻结记录分页30条，旧缺证不填零，不使用当前行情重估。只读详情无删除或复活。A、C 的历史/打印结构断言适配 E 明确的展示变化，保留原摘要、事件、查询身份及其他页面保护。

## UX06-F 整体联合检查（已认可发布）

本批只统一候选标题、演示边界元数据和测试维护说明，不改产品运行行为。按 A～E 上述命令顺序执行，C 分 funds/config/protect 三组。通用检查按 `check.py --browser` 的七个分组逐组执行；回测沿 UX05 原专项命令复跑。UX05-A 的未调整页面 DOM 对照使用本批实际前序 UX06-E HTML（Shadow 已获本专项定向修改），UX06-A 同时核与 UX05-G 发布版的16处非 Shadow 页面。其余回测专项继续用原对应历史基线。回测夹具模型同时传入 UX05-F HTML 检查原三个情景的字节身份。真实 HTTP 窗口单独执行 `python tests/window-regression.py`，被管理员策略阻断时不绕过、不计通过。

丰富交易回归中原 Shadow 英文标签断言适配为当前「模拟盘 · 独立虚拟资金」，并比对完整原模拟周期、原持仓身份、独立账户及跳转后的准确订单集合；其余操作断言保持。测试报告不入运行源码。版本说明最终调整前的实际浏览器报告可通过对生成文件中唯一演示边界元数据的逆向还原逐字节核验，不冒称在不同字节上重新执行。

发布仅修改标签描述、演示边界及维护说明，原候选反向还原逐字节一致。认可候选实际312项 Shadow、197项通用、363项回测浏览器检查通过；发布版重新执行构建与模型/语法及回测夹具模型检查。真实 HTTP 窗口仍 BLOCKED，0项执行。原 UX04 独立53项未单独复跑。

## UX07-A～B 全产品体验检查（已认可阶段成果）

```sh
python tests/product-navigation-regression.py --baseline <UX06F_RELEASE_HTML> --report ../ux07a.json
python tests/product-operation-regression.py --baseline <UX07A_HTML> --report ../ux07b.json --screenshots ../ux07b-shots
```

B 保留 A 的导航修正，定点保护共用两阶段操作表单：原页面、情景、修订及实际原依据一致方可确认；首次预览保留只读并移动阅读焦点，输入框回车及重复点击不直接执行；明确激活确认按钮后执行原转换一次。原专用校验及模型保持，保存受限明确提示。专项包括 UX07-A 母版缺陷复现三项与候选检查；存储冲突通过隔离存储桩注入，不代表真实跨窗口通信、可靠事务或正式工程验收。

## UX07-C 全产品视觉及信息表达（已认可阶段成果）

```sh
python tests/product-visual-regression.py --baseline <UX07B_HTML> --report ../ux07c.json --screenshots ../ux07c-shots
```

以原 UX07-B 实际母版复现零差额被绿色标记、空/无效数值转换为零或带单位的缺证，以及原持仓数字列左对齐。仅调整共用数值格式及 Account/Portfolio/Trading 已有量化列的对齐；Shadow 自动复用。合法有限数值保留原显示精度，非空可转换的数值字符串兼容；精确零（含负零）使用中性 0.00、无正号，缺证用横线，不能用布尔/空字符串补零。保持进度组件、原费用混合单位、业务状态、操作入口及 G05 材质；不改计算或模型。回测结果、比较、Shadow 历史三份原专项只更新实际改变的 `+0.00` 文本期望，其他断言保持。实际 C 专项核对原始七模块、丰富交易、丰富回测及三种窗口尺寸；母版比较使用隔离存储桩。真实 HTTP/file://、刷新、跨窗口、正式工程继续待验。

## UX07-D 全产品整体联合验收（已认可最终发布）

在原 UX07-C 源码上仅更新候选版本及演示边界元数据，不改变运行行为。完整复跑通用、UX05、UX06、UX07-A～C 全部分组。回测工作区及后续 Shadow 的未调整页面 DOM 保护使用实际 UX07-C 直接前序母版（含已认可的数字显示、导航与对齐调整），保留其余业务及操作断言；Shadow A 仍以原 UX05-G 发布版比较原控制动作、数据及历史布局高度，新增 `--dom-baseline <UX07C_HTML>` 仅指定末尾未调整模块的 DOM 比较。产品视觉专项的跨版本文本对照仅将动态 `#clock` 的时刻归一化，同时分别检查两侧时钟存在及 `HH:MM:SS 北京时间` 格式，其他文本、按钮、布局、原模型断言不放宽。首次视觉对照中断及诊断、复测结果随验收报告保留。

本地最终候选完整通过15项构建、40项模型/语法、16项回测夹具模型、197项通用、363项回测、312项模拟及197项 UX07-A～C 浏览器分组检查（合计1069项，含7项原母版复现断言；各分组可能覆盖相同路径）。真实 HTTP 窗口独立复测仍因浏览器策略 BLOCKED，0项执行；file://、真实刷新与跨窗口持久化、正式工程和真实账户均待验。原 UX04 独立53项未单独复跑。Human 已整体认可并明确授权发布。发布仅更新标题描述、演示边界及维护说明，生成 HTML 逆向还原元数据后与认可候选逐字节一致；发布版重新执行构建与模型/语法及回测夹具模型检查，1069项浏览器分组检查继承原认可候选报告，不冒称重新执行。实际 Git 提交及 Pages 部署分别以实际远端回读为准。

## M01 新版演示入口维护（已认可并授权发布）

`python tests/entry-maintenance-regression.py --report ../m01-entry.json --screenshots ../m01-screens`；统一 `check.py --browser` 亦包含此检查。无 scenario 参数使用丰富交易；原始演示显式 `scenario=default`，原键及四份实际夹具不变。历史专项的初始 Chromium 内容加载改为显式原始情景（about:blank?scenario=default），避免把路由调整误认为模型变化；原断言不放宽。

Human 认可候选实际重新通过15项构建、42项模型/语法、16项回测夹具模型、197项通用浏览器分组及18项 M01 入口专项。正式发布仅调整描述、演示边界元数据及维护说明，逆向还原 HTML 与认可候选逐字节一致；浏览器证据按等价继承，不冒称重复执行。浏览器内容加载使用隔离存储/弹窗桩；真实 HTTP 窗口因管理员策略 BLOCKED，0项通过。历史 UX04/05/06/07 其他独立专项未单独复跑，不冒称通过；正式工程待验不变。

## M02 行情双判断与导航维护

Human 已授权本次四项定点调整及同步。`python tests/print-desk-regression.py --report ../m02-print.json --screenshots ../m02-screens`，统一 `check.py --browser` 包含此检查。40 项实际 Chromium 专项覆盖原首页路由、三/四功能页签、独立开关、真实拖拽分合/分隔线、隐藏页签原状态更新、FIFO锚点、双用途刷新隔离、旧周期/受限/缺证拒绝、离页清理及窄屏堆叠。另实际运行 `python tests/product-navigation-regression.py --report ../m02-nav.json`（98项）及 `python tests/shadow-history-print-regression.py --baseline <M01_RELEASE_HTML> --report ../m02-shadow.json`（64项）；后者在行情 Shadow 页签重放原打印断言，同时保留冻结历史验证及 REAL 原块逐字对照。

历史对比脚本的当前导航枚举适配三/四功能页签；`m02_surface.py` 仅归一化获准的主区域变化：原交易快捷按钮（及空父容器）、资金/模拟原打印标签及行情打印区域。保留所有其他 DOM、原模型、原验收及历史基线保护，M02 专项独立检查被定向替换的区域。未单独复跑的历史独立专项不冒称通过。实际 16 项回测夹具模型检查通过。真实独立窗口/存储等以 `check.py --windows` 的实际结果为准。模拟观察仍使用原合成模型，隐藏更新测试使用隔离存储事件路径，不是正式打印需求/自动判断/真实跨窗口通信验收。

## M03 七项界面精简维护

Human 已确认 M03-01～07 并授权一次性发布。`python tests/m03-regression.py --report ../m03.json --screenshots ../m03-screens`，统一 `check.py --browser` 亦包含此检查。63项实际 Chromium 专项验证单行工具栏及受限提示、首页居中与原路由、两用途订单完整分区与逐笔详情、取消/核查预览、资金单入口及原三类预览、独立运行配置及原结束预览、窄屏。原相关浏览器测试仅适配被授权移除/迁移的入口或文字；已删除摘要分页断言替换为当前与全部历史订单的准确并集、原逐笔及费用详情保护。旧DOM比较仅归一化获准变化，不排除其余表格及配置正文；新区域由M03专项独立检查。历史缺陷复现仍可传原对应基线；导航与产品确认本轮不传旧缺陷基线，不冒称重放。

实际最终运行 HTML 通过15项构建、42项模型/语法、16项回测夹具模型、255项通用及原维护浏览器检查、63项M03专项、98项导航、21项产品确认、64项原模拟打印/历史、46项生命周期、59项模拟订单、69项模拟资金/配置/保护（各组可能重叠）。初次误用M02作历史缺陷复现基线未通过；改为当前回归；并行导航一次焦点断言失败，独立完整复跑98项通过，未证具体根因。原未单独复跑的其他专项不冒称通过。真实HTTP独立窗口BLOCKED，0项通过；正式工程、真实存储及账户仍待验。
