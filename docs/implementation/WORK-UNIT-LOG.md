# QSP Work Unit Log

每个实际执行的 Batch 追加记录：Batch ID、日期、base source revision、目标、
状态、要求覆盖、改动文件、验证命令/结果、失败分类、限制、偏差、风险及阻塞。
保留失败历史；不得预填未来 PASS。开发验证不等于系统验收或发布证据。

## M0-W01-B01

Date: 2026-10-01
Source Revision (base): a5e99f5de73c687ce4d8ac4c6776a1e770ff7db8
Goal: 建立 QSP monorepo 骨架与实施跟踪。
Risk: R1
Status: COMPLETED_READY_FOR_REVIEW

Entry: Git 初始干净；仅有 README、AGENTS 和正式规范，无代码/测试/迁移/公共契约。
Human 已确认预检通过；无上游依赖，无 W01 环境阻碍。
文档英文显示名对应磁盘中文 Canonical v1.0 文件；仅加载当前批次相关章节。

Requirements: QSP-15C 第 10–28、341、352 节；QSP-15B 执行、验证和跟踪规则。
修改 README、AGENTS；新增 .gitignore、.editorconfig、PROJECT_STATUS、
五份 implementation 跟踪文件和 unm/unx/docker/scripts 各自的 .gitkeep。
无业务代码、迁移、生成代码或自动化测试需要新增。

Verification (2026-10-01):

| Level | 实际命令 / 检查 | 结果 |
|---|---|---|
| L1 | `find unm unx docker scripts docs/implementation -maxdepth 2 -print` | PASS：四个占位目录和五份跟踪文档存在 |
| L1 | Python 调用 `git check-ignore --no-index -q <path>`，逐项断言退出码 | PASS：23 个应忽略路径、16 个应保留路径 |
| L2 | Python 检查改动文件集合、目录内容、UTF-8/LF、Markdown 链接 | PASS：14 个文件，四个目录仅含 .gitkeep，链接均存在 |
| L2 | 改动内容逐项审阅及 Python 私钥标头/长凭据赋值模式检查 | PASS：未发现真实 secret；未新增错误包名或业务实现 |
| L3（W01 收尾） | `git diff --check`、`git diff -- AGENTS.md README.md`、新增文件全文检查 | PASS：无空白错误；无越界实现或用户改动覆盖 |
| L3（W01 收尾） | `git diff --name-only -- 'docs/QSP-*.md'`、`git status --short` | PASS：正式规范未修改，改动仅限 W01 |

忽略探针包括 target、class、node_modules、dist、coverage、.vite、Playwright 输出、
IDE/OS 元数据、根目录与子目录 .env 变体、logs、docker/data、docker/volumes、私钥后缀。
保留探针包括根目录与子目录 .env.example、package-lock.json、mvnw/mvnw.cmd、
.mvn/wrapper properties/jar、Flyway migration、正式规范、工作队列及四个 .gitkeep。
探针仅检查路径，不创建凭据或构建产物。Secret 检查针对本批次改动，不代表完整安全审计。

NOT RUN：Maven、前端构建/测试、Compose、Testcontainers、全 M0 回归。
原因：相关工程与基础设施尚不存在，属于 W02–W06 / M0-EXIT；不能据此声称 M0 验收通过。
本批次无可执行应用代码，未新增自动化业务测试或 W05 验证脚本。

Requirements fully addressed: QSP-15C W01 第 10–28、341、352 节。
README 如实标注未来构建/启动命令未提供；AGENTS 保留原约束并补充基线链接和 Live 默认配置。
M0 其余要求均不在本批次范围。

Files Modified:

- AGENTS.md
- README.md

Files Created:

- .gitignore
- .editorconfig
- PROJECT_STATUS.md
- unm/.gitkeep
- unx/.gitkeep
- docker/.gitkeep
- scripts/.gitkeep
- docs/implementation/MILESTONE-PLAN.md
- docs/implementation/WORK-QUEUE.md
- docs/implementation/WORK-UNIT-LOG.md
- docs/implementation/RISK-REGISTER.md
- docs/implementation/KNOWN-DEVIATIONS.md

Forbidden Shortcut Check: 未安装/升级工具，未创建 Wrapper、前后端工程、Compose 或业务实现，
未改正式规范，未执行破坏性 Git 命令，未提交 commit，未宣告里程碑 ACCEPTED。
Ready For Review: YES — 仅本批次；停止，等待人工审核。

Implementation note: 首次 apply_patch 因 AGENTS 上下文未匹配而失败，未应用该 patch；
重新使用精确文本定位完成改动。这是编辑工具上下文不匹配，不是测试失败。

Deferred: W02 Java/Wrapper/后端；W03 Node/前端；W04 Compose/Docker；W05 验证脚本/CI；W06 构建身份。
Blockers: none.
Deviations: none.
Known Risks: 后续工具链及运行时尚未验证，见 RISK-REGISTER.md。

## M0-W02-B01

Date: 2026-10-01
Source Revision (base): 32c8eef029a795963280d887d6279b5526e3a9eb
Goal: 在 `unx/` 建立 Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1 后端构建基线。
Risk: R2
Status: COMPLETED_READY_FOR_REVIEW

Entry: Human 确认 W01 已通过并授权 W02；Git 初始干净，`unx/` 仅有 `.gitkeep`，无后端代码、测试或迁移。
仅当前 shell 设置 `JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.4-tem` 和相应 `PATH`；`java -version` 为 Temurin 25.0.4 LTS，`javac -version` 为 25.0.4。

Requirements: QSP-15C 第 29–55、342 节；QSP-00/01、QSP-12K/12N 与 QSP-15A/15B 的相关基线。
单 Maven 工程、项目内 Wrapper、正确根包与主类、Actuator health/info、JUnit/context/Modulith 测试，
Testcontainers 依赖、Flyway/jOOQ/PostgreSQL 依赖及最小配置。默认启动暂不连接外部数据库；
`local` profile 用环境变量接入 PostgreSQL，迁移位置固定但尚无业务迁移。

Verification (2026-10-01):

| Level | 命令 / 检查 | 结果 |
|---|---|---|
| L1 | 临时 Java 25 环境中执行 `java -version`、`javac -version` | PASS：25.0.4 LTS / 25.0.4 |
| L1 | `cd unx && ./mvnw -version` | PASS：项目内 Wrapper，Maven 3.9.14、Java 25.0.4 |
| L2 | `cd unx && ./mvnw test` | PASS：3 tests，0 failures/errors/skips |
| L2 | `cd unx && ./mvnw verify` | PASS：测试、jar 打包与 Boot repackage |
| L2 | `cd unx && ./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=18080` | PASS：Boot 4.1.1 默认配置启动；验证后停止 |
| L2 | `curl` 本机 `/actuator/health`、`/actuator/info`、`/actuator/env` | PASS：200 `UP`、200、404 |
| L3 | `git status --short`、`git diff --check`、文件清单、禁用依赖/包名及 `docs/QSP-*.md` 改动检查 | PASS：仅 W02 文件；无空白错误、禁用项或正式规范改动 |

所有 Maven 命令均在临时 Java 25 环境中执行；首次引导用机器已有 `/usr/bin/mvn`
一次性运行固定版本 `maven-wrapper-plugin:3.3.4:wrapper`，生成 Maven 3.9.14 Wrapper，
未安装全局 Maven。因沙箱禁止写用户 Maven 缓存，使用 `/tmp/qsp-m2` 与
`MAVEN_USER_HOME=/tmp/qsp-maven-home`；首次下载经执行权限审批访问 Maven Central。
Wrapper 分发包 SHA-256 已写入属性文件。

Environment failures preserved: 初次引导的默认 `~/.m2` 写入失败；改用 `/tmp` 后沙箱 DNS 被拒；
`./mvnw test` 与 `verify` 的首次沙箱运行因缺少尚未缓存的依赖失败；启动 smoke 首次在沙箱中因
禁止绑定本机 socket 失败。分类均为 ENVIRONMENT_FAILURE；经审批在允许网络/socket 的环境中
使用同一版本与命令完成验证，未禁用或削弱测试。

Files Created: `unx/pom.xml`、`unx/mvnw`、`unx/mvnw.cmd`、
`unx/.mvn/wrapper/maven-wrapper.jar`、`unx/.mvn/wrapper/maven-wrapper.properties`、
`unx/src/main/java/com/qsp/QspApplication.java`、`unx/src/main/resources/application.yml`、
`unx/src/main/resources/application-local.yml`、`unx/src/main/resources/application-test.yml`、
`unx/src/main/resources/db/migration/.gitkeep`、`unx/src/test/java/com/qsp/QspApplicationTest.java`、
`unx/src/test/java/com/qsp/BackendBaselineTest.java`、
`unx/src/test/java/com/qsp/architecture/ModularityTest.java`。
Files Modified: `README.md`、`PROJECT_STATUS.md`、`docs/implementation/WORK-QUEUE.md`、
`docs/implementation/WORK-UNIT-LOG.md`、`docs/implementation/RISK-REGISTER.md`、
`docs/implementation/KNOWN-DEVIATIONS.md`。Removed: `unx/.gitkeep`。

Deferred: W03 前端；W04 Compose、PostgreSQL Testcontainers 与真实 Flyway/jOOQ 集成；
W05 CI/验证命令；W06 构建身份。当前 Modulith 验证只覆盖已存在的根包，业务模块边界待 M1 建立。
No business module, domain schema, Binance, AI, Live execution, H2, frontend or Compose was added.
No formal `docs/QSP-*.md` file was modified. No commit was made.
Deviations: none. Blockers: none. Remaining risk: 真实数据库集成与模块边界尚未验证，见风险登记。
Ready For Review: YES — 仅 W02；停止等待 Human 审核。
