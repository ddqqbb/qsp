# QSP — Quant Strategy Platform / 量化策略平台

QSP 采用 Monorepo、Modular Monolith 和 Application / Domain Event 架构。
当前已建立 M0-W02-B01 后端、M0-W03-B01 前端构建基线及 M0-W04-B01 本地基础设施；尚无业务能力。

## 仓库目录

| 路径 | 用途 / 当前状态 |
|---|---|
| `unx/` | Java 25 / Spring Boot 4.1.1 后端构建基线 |
| `unm/` | Vue 3 / TypeScript / Vite 8 前端构建基线 |
| `docker/` | PostgreSQL 18.6 / Redis 8.10.2 本地 Compose 与使用说明 |
| `scripts/` | M0-W05 开发者验证入口与工具链检查 |
| `docs/` | Canonical v1.0 正式规范 |
| `docs/implementation/` | 计划、队列、实施记录、风险与偏差 |
| `AGENTS.md` | 仓库执行规则 |
| `PROJECT_STATUS.md` | 当前实施状态 |

仍为空的目录通过 `.gitkeep` 保留，不代表已实现能力。

## 后续批次的环境前提

- 后端：Java 25 LTS、Maven Wrapper、Spring Boot 4.1.1、Spring Modulith 2.1.1；W02 已验证当前机器上的 Java 25.0.4 和 Wrapper。
- 前端：Node.js 24 LTS、npm 11、Vue 3、TypeScript、Vite 8；W03 在当前 shell 使用 fnm 选择 Node 24。
- 基础设施：Docker 运行时及 Compose；M0-W04 提供 PostgreSQL 18.6、Redis 8.10.2 的本地容器配置。

系统默认 Java 和 Node 保持不变；后端命令需在当前 shell 临时选择 Java 25，前端命令需临时选择 Node 24。
Java 根包固定为 `com.qsp`，主类为 `com.qsp.QspApplication`。

## 当前快速开始与验证

在仓库根目录运行以下标准命令。脚本检查工具链版本，直接输出失败信息并返回非零状态；不会自动安装工具或重试测试。后端命令使用项目内 `./mvnw verify`（包含 unit 与 Failsafe 集成测试），前端命令先用 lockfile 执行 `npm ci`。

快速本地检查（按需选择）：

```sh
export JAVA_HOME="$HOME/.sdkman/candidates/java/25.0.4-tem"
export PATH="$JAVA_HOME/bin:$PATH"
scripts/verify-backend.sh

export PATH="$HOME/.local/share/fnm:$PATH"
eval "$(fnm env --shell zsh)"
fnm use v24.21.0
scripts/verify-frontend.sh
```

完整本地检查：在同一个 shell 中先配置上述 Java 25 和 Node 24，再运行 `scripts/verify-all.sh`。它按后端、前端的顺序执行，两者任一失败即失败。单独的浏览器 smoke 可在前端构建后用 `cd unm && npm run test:e2e` 运行，需先安装项目对应的 Playwright Chromium。CI 使用 GitHub Actions 的 `backend-quality` 与 `frontend-quality` 任务；后端使用有 Docker Engine 的 Linux runner 供 Testcontainers 独立启动 PostgreSQL，不依赖本地 Compose 或生产凭据。

本地基础设施启动与停止：

```sh
scripts/check-toolchain.sh docker
docker compose -f docker/compose.yml config
docker compose -f docker/compose.yml up -d --wait
docker compose -f docker/compose.yml down
```

`down` 保留 PostgreSQL 命名卷。详细版本、端口和数据清理规则见 [docker/README.md](docker/README.md)。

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

后端构建与启动（在仓库根目录）：

```sh
cd unx
export JAVA_HOME="$HOME/.sdkman/candidates/java/25.0.4-tem"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
./mvnw -version
./mvnw test
./mvnw verify
./mvnw spring-boot:run
```

默认启动仅提供进程健康基线：`/actuator/health` 与 `/actuator/info`。默认配置暂不连接数据库；
`local` profile 使用 `QSP_DB_URL`、`QSP_DB_USERNAME`、`QSP_DB_PASSWORD` 启用持久化自动配置，
W04 使用 PostgreSQL 18 Testcontainers 做独立集成验证。Flyway migration 路径为 `classpath:db/migration`，
目前没有业务迁移或数据表。Actuator health 不表示交易就绪。

前端构建与验证（在仓库根目录）：

```sh
cd unm
export PATH="$HOME/.local/share/fnm:$PATH"
eval "$(fnm env --shell zsh)"
fnm use v24.21.0
node --version
npm --version
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
npm exec playwright -- install chromium --only-shell
npm run test:e2e
```

若当前执行环境的 `XDG_RUNTIME_DIR` 只读，可在执行 `fnm env` 前临时设置可写的
`XDG_RUNTIME_DIR`；无需修改 shell 配置或系统默认 Node。Playwright smoke 需要本机
Chromium 浏览器及本地端口权限；浏览器安装命令只安装项目 Playwright 对应版本，
可使用 `PLAYWRIGHT_BROWSERS_PATH` 指定缓存位置。Smoke 使用构建产物的 Vite preview，不依赖后端。
`.env.example` 仅声明公开的 `VITE_API_BASE_URL`，当前 bootstrap 页面不连接 API。

本地基础设施（在仓库根目录）：

```sh
docker compose -f docker/compose.yml config
docker compose -f docker/compose.yml pull
docker compose -f docker/compose.yml up -d --wait
docker compose -f docker/compose.yml ps
docker compose -f docker/compose.yml down
```

版本、健康检查、端口、本地凭据覆盖与开发数据清理说明见 [docker/README.md](docker/README.md)。
统一验证及 CI 由 W05 建立，构建身份与产物完整性由 W06 补充。
当前不得把未运行的集成验证记为 PASS。

## 安全默认值

Live trading is disabled by default.

当前没有 Live 控制或交易实现。未来默认保持 `LiveTradingControl = DISABLED`、
`ProductionSideEffectGuard = BLOCKED`，引入时保持 `LIVE_TRADING_ENABLED=false`。
不得提交真实凭据；`.env.example` 仅允许安全占位内容。
PostgreSQL 是未来持久化权威，Redis 可重建且不具业务权威，前端状态不具业务权威。

正式规范位于 `docs/QSP-*.md`；实现跟踪不能覆盖正式规范。

# M0-W06 build evidence

The repository verification entrypoints create build evidence in ignored output directories.
`scripts/verify-backend.sh` writes `unx/target/qsp-build-info.json`,
`unx/target/qsp-dependency-tree.txt`, and `unx/target/qsp-dependency-evidence.json`.
`scripts/verify-frontend.sh` uses `npm ci`, builds full evidence in
`unm/target/qsp-build-info.json`, a three-field public projection in
`unm/dist/qsp-build-info.json`, and Vite's `.vite/manifest.json`, then runs
`npm run verify:dist`.

Build identity hashes are SHA-256 of ordered NUL-delimited UTF-8 stable fields.
The backend inputs are source revision, tree state, Java/Maven/application versions,
and the POM hash. Frontend inputs are source revision, tree state, Node/npm/Vite/
application versions, and the committed `package-lock.json` hash. `builtAt` is UTC
observation metadata and is excluded from both hashes. A source archive without Git
is marked `UNKNOWN`; a Git checkout with uncommitted changes is marked `DIRTY`.
Frontend builds in a Git checkout reject an uncommitted lockfile change.

Deployment should revalidate `index.html`; content-hashed assets may be cached as
immutable. The M0 verification does not publish or deploy either build.
