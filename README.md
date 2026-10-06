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

系统默认 Java 和 Node 保持不变；仓库脚本会从已安装的工具链解析 Java 25 与 Node 24，不依赖交互 shell 初始化，也不会自动安装工具。
Java 根包固定为 `com.qsp`，主类为 `com.qsp.QspApplication`。

## 当前快速开始与验证

在仓库根目录运行以下命令。脚本失败即返回非零状态，不自动安装工具或重试测试。后端 `verify` 包含 unit 与 Failsafe 集成测试；前端先用 lockfile 执行 `npm ci`。

快速本地检查（按需选择）：

```sh
./scripts/check-toolchain.sh
./scripts/mvnw25.sh -Dtest=FooTest test
./scripts/mvnw25.sh -version
./scripts/npm24.sh --version
./scripts/npm24.sh run lint
./scripts/verify-backend.sh
./scripts/verify-frontend.sh
./scripts/verify-all.sh
```

`check-toolchain.sh` 会报告 Git、Java、Node、npm、Maven Wrapper、前端清单及当前执行环境的 Docker/Compose 状态。Docker socket 在受限沙箱中不可访问时，后端脚本会在 Maven 启动前以 `QSP_ENVIRONMENT_FAILURE=DOCKER_SOCKET_UNAVAILABLE` 退出；此时应申请当前用户执行权限后最多重跑一次，不要在同一受限环境反复运行。单独的浏览器 smoke 可在前端构建后用 `./scripts/npm24.sh run test:e2e` 运行，需先安装项目对应的 Playwright Chromium。CI 使用 GitHub Actions 的 `backend-quality` 与 `frontend-quality` 任务；后端使用有 Docker Engine 的 Linux runner 供 Testcontainers 独立启动 PostgreSQL，不依赖本地 Compose 或生产凭据。

PostgreSQL 集成测试的共享容器仅在单个测试 JVM 内复用；每个共享库测试开始前以 FK 安全的 `TRUNCATE ... RESTART IDENTITY CASCADE` 清理业务表和事件发布表，保留 Flyway 历史。真实 Flyway 迁移仍在容器启动时执行一次，独立的新库迁移、Schema 与 jOOQ 验证测试继续使用全新容器。新增的测试 fixture 使用最小有效默认值，业务事实使用显式确定的 UUID、`Instant` 和字符串构造的 `BigDecimal`；CI 不要求跨 Maven 进程的 Testcontainers 全局复用。详见 `unx/src/test/java/com/qsp/testsupport/PostgreSqlIntegrationTestSupport.java`。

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
./scripts/mvnw25.sh -version
./scripts/mvnw25.sh -Dtest=FooTest test
./scripts/verify-backend.sh
./scripts/mvnw25.sh spring-boot:run
```

默认启动仅提供进程健康基线：`/actuator/health` 与 `/actuator/info`。默认配置暂不连接数据库；
`local` profile 使用 `QSP_DB_URL`、`QSP_DB_USERNAME`、`QSP_DB_PASSWORD` 启用持久化自动配置，
W04 使用 PostgreSQL 18 Testcontainers 做独立集成验证。Flyway migration 路径为 `classpath:db/migration`，
目前没有业务迁移或数据表。Actuator health 不表示交易就绪。

前端构建与验证（在仓库根目录）：

```sh
./scripts/npm24.sh --version
./scripts/npm24.sh ci
./scripts/npm24.sh run lint
./scripts/npm24.sh run typecheck
./scripts/npm24.sh run test
./scripts/npm24.sh run build
./scripts/npm24.sh exec playwright -- install chromium --only-shell
./scripts/npm24.sh run test:e2e
```

无需修改 shell 配置或系统默认 Node。Playwright smoke 需要本机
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
