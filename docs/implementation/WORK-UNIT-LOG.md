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
