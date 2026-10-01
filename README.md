# QSP — Quant Strategy Platform / 量化策略平台

QSP 采用 Monorepo、Modular Monolith 和 Application / Domain Event 架构。
当前仅建立 M0-W01-B01 仓库骨架，尚无可构建或可启动的应用。

## 仓库目录

| 路径 | 用途 / 当前状态 |
|---|---|
| `unx/` | 后端目录占位；M0-W02 建立构建基线 |
| `unm/` | 前端目录占位；M0-W03 建立构建基线 |
| `docker/` | 本地基础设施目录占位；M0-W04 引入 Compose |
| `scripts/` | 脚本目录占位；M0-W05 引入验证脚本 |
| `docs/` | Canonical v1.0 正式规范 |
| `docs/implementation/` | 计划、队列、实施记录、风险与偏差 |
| `AGENTS.md` | 仓库执行规则 |
| `PROJECT_STATUS.md` | 当前实施状态 |

空目录通过 `.gitkeep` 保留，不代表已实现能力。

## 后续批次的环境前提

- 后端：Java 25 LTS、Maven Wrapper、Spring Boot 4.1.1、Spring Modulith 2.1.1；Java 设置与 Wrapper 创建属于 M0-W02。
- 前端：Node.js 24 LTS、Vue 3、TypeScript、Vite 8；Node 设置属于 M0-W03。
- 基础设施：Docker 运行时及 Compose、PostgreSQL 18.x、Redis 8.x；配置与运行验证属于 M0-W04。

这些是正式目标基线，不是本机环境已验证的声明。W01 不安装或升级这些工具。
Java 根包固定为 `com.qsp`，未来主类为 `com.qsp.QspApplication`。

## 当前快速开始与验证

取得仓库后进入 `qsp/`，先阅读 [AGENTS.md](AGENTS.md)、
[文档索引](docs/QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md) 和
[当前工作队列](docs/implementation/WORK-QUEUE.md)。

W01 可运行的检查：

```sh
find unm unx docker scripts docs/implementation -maxdepth 2 -print
git status --short
git diff --check
git check-ignore -v unx/target/probe unm/node_modules/probe unm/dist/probe .env docker/.env.local
```

目前没有应用启动命令。后端构建/启动说明由 W02 补充，前端由 W03 补充，
Compose 由 W04 补充，统一验证及 CI 由 W05 补充，构建身份与产物完整性由 W06 补充。
当前不得把未运行的构建或测试记为 PASS。

## 安全默认值

Live trading is disabled by default.

当前没有 Live 控制或交易实现。未来默认保持 `LiveTradingControl = DISABLED`、
`ProductionSideEffectGuard = BLOCKED`，引入时保持 `LIVE_TRADING_ENABLED=false`。
不得提交真实凭据；`.env.example` 仅允许安全占位内容。
PostgreSQL 是未来持久化权威，Redis 可重建且不具业务权威，前端状态不具业务权威。

正式规范位于 `docs/QSP-*.md`；实现跟踪不能覆盖正式规范。
