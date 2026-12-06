# QSP 演示构建与回归

本目录仅用于开发期对本地合成演示进行回归。不会连接真实账户或交易接口，不会修改默认情景、存储协议或正式 V4 业务合同。测试文件不参与 HTML 合并。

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
