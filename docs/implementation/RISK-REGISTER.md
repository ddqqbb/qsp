# QSP Risk Register

M4-W07-B02 R1 risk update (2026-10-09): [PR #47 Human Review 5473771867](https://github.com/ddqqbb/qsp/pull/47#pullrequestreview-5473771867) found that original HEAD `b86c34a9cdede70ab08e548cd27a088bd86df6b0` could retro-certify historical V016 APPLIED SELL through a post-hoc self-consistent audit pair; original CI #165/#166 dual green was insufficient. Same-PR V017 repair refuses any audit insert when the Fill application is already APPLIED and retains the first-transition deferred pair check. Regression-first PostgreSQL exploit and repaired mixed old/new coverage tests demonstrate the boundary; real W06 fresh settlement tests remain green. Human Re-Review/new-head CI are pending. Historical original allocation absence remains OPEN and reported UNPROVEN_LEGACY, with no backfill authorization; existing M3-PORTFOLIO-01/M4-CAPACITY-01 remain OPEN.

Current B02 risk projection (2026-10-09): SPEC #44 / PR #45 is Human ACCEPTED after R1, A/B/C/D Direction, rework review, manual merge and main `72d849d` CI #164 dual green. Issue #46 B02 is COMPLETED_READY_FOR_REVIEW pending exact PR HEAD CI and Human Review. V016 APPLIED SELL has no independently provable per-allocation released cost/ordering/before-after evidence, so old rows remain disclosed UNPROVEN_LEGACY without backfill or economic mutation; actual database-specific identity/count coverage must be read from the scoped API. B03 Market, B04 controlled fee issuer and B05 valuation remain NOT_STARTED; missing exit-fee source and unsupported conversion are non-READY. M3-PORTFOLIO-01/M4-CAPACITY-01 remain OPEN. Earlier candidate gate and failure records below are historical.

Current financial-spec gate (2026-10-09): B01 is Human [post-merge ACCEPTED](https://github.com/ddqqbb/qsp/pull/43#issuecomment-6084101446) after R1, Human Re-Review PASS, manual main merge `30b539d233e19941ca084766710b0efb0d2bf58c` and exact-main CI #159/run 37952316107 backend/frontend SUCCESS. Issue #44 SPEC-only candidate addresses W07-B02 return policy, historical TradeRecord coverage, fee-estimation configuration and valuation/READY. Original [PR #45 R1](https://github.com/ddqqbb/qsp/pull/45#pullrequestreview-5472626750) on `5d80d424ece15e5e5d4d04a4fe85493dec9f4131` was HUMAN_DIRECTION_REQUIRED despite CI #161 dual green; [Human Direction](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) approved A/B/C/D. Remaining OPEN risk is reworked candidate Re-Review/canonical gate and actual legacy evidence/controlled fee-source availability, with prescribed fail-closed outputs; it is no longer an undecided rate/fee-conversion numerical policy. W07-B02 remains NOT_STARTED/PLANNED; M3-PORTFOLIO-01 and M4-CAPACITY-01 remain OPEN.

M4-W07-B01 R1 risk update (2026-10-09): Original PR #43 head `acd54db246211d2958f4da00419e47b8968c4492` had a false-READY path after a durable Order MISMATCH and later complete Fill totals. Same-PR rework checks that persistent incident in read-only readiness; no automatic MATCHED transition. V016 permits a fee evidence FK referring to another Fill, so the read projection validates the bound evidence ID and Fill identity for applied SELL. PostgreSQL regressions cover both fail-closed boundaries. Original Human REWORK_REQUIRED and CI #156 dual green remain historical; exact new-head CI/Human Re-Review are pending. W07-B02 financial-authority questions and both existing OPEN risks remain unchanged.

M4-W07-B01 boundary (2026-10-09): W06 is Human post-merge ACCEPTED. Issue #42 reads existing settled costs and realized PnL only; incomplete Fill, fee, authority, stale exit and Order evidence remain explicit non-READY. W07-B02 is NOT_STARTED / PLANNED and retains unresolved return precision/threshold, historical TradeRecord evidence and migration, fee estimation configuration authority/version, time-consistent valuation and READY contract. M3-PORTFOLIO-01 and M4-CAPACITY-01 stay OPEN; B01 does not close them.

Historical M3-W04-B02 note (2026-10-05; superseded by the M3 risk table below): M3-SIGNAL-01 was OPEN pending W08 integration. B02 persisted historical mathematical edges with `recovery=true` and returned `freshEdge=false`; at that time no Decision or Trading consumer existed, and the future W08 consumer had to use only fresh accepted edges as Live triggers. W08 is now Human ACCEPTED, and the current M3-SIGNAL-01 state is CLOSED as recorded in the table.

M3-W04-B01 verification note (2026-10-05): restricted `./mvnw test` and `./mvnw verify` each had 1 failure/18 errors from local socket/Mockito restrictions while Signal and W01–W03 tests passed. Current-user rerun was rejected twice before execution by automatic approval review due to selected model capacity. Full `test`/`verify` remain unverified; keep this as an environment blocker for B01 review, without weakening host security.
M3-W04-B01 verification continuation (2026-10-05): the historical sandbox and automatic approval failures above remain preserved. New sandbox attempts reproduced socket/Mockito ENVIRONMENT_FAILURE. Approved current-user `./mvnw test` and `./mvnw verify` now PASS (217 Surefire, 55 Failsafe, PostgreSQL 18.6/Flyway, jOOQ and Modulith); the B01 verification blocker is closed. No host security changes.

W04 首次尝试因 Docker daemon 不可访问而阻塞；人工在仓库外恢复后，本次 Compose 与 Testcontainers 验证通过。
Java 25.0.4、项目内 Maven Wrapper、Node 24.21.0、npm 11.19.0 与前端构建此前已实测。
W05 本地验证及已推送的 GitHub Actions 工作流均已通过（Human 报告）；远端未验证风险已关闭。

| ID | 风险 / 未完成验证 | 影响批次 | 状态 | 处理 |
|---|---|---|---|---|
| M4-W07-FIN-01 | V016 历史 APPLIED SELL 缺原始逐笔分摊/顺序证据；运行级冻结退出费 issuer 未建立 | M4-W07-B02/B04/B05 | OPEN；SPEC #44 ACCEPTED；B02 只读审计标记 UNPROVEN_LEGACY，生产库实际身份/数量待运行时查询 | 不补造历史 TradeRecord/二次入账；完整逐笔历史查询非 READY；缺估费 issuer 或跨币种转换 PENDING_EXIT_FEE_ESTIMATE；后续 B04/B05 须独立 Human 批准 |
| M4-CAPACITY-01 | 尚无正式受控 maxActivePositions 配置 authority，生产 Portfolio-stage BUY 不可自动启用 | M4-W02-B02 / W04-B02 / W04-B03 | OPEN；W04-B03 已组成原子 Final Admission，但生产默认 capacity 与执行权限缺失时仍 fail closed；仅显式受控测试 provider 验证容量边界 | 后续须有正式受控配置来源及审查证据方可启用生产 BUY；不得硬编码容量或借测试 provider 生产放行 |
| ENV-01 | Java 25 设置及 Maven Wrapper 尚待建立 | M0-W02 | CLOSED：W02 已验证 | Java 25.0.4；Wrapper Maven 3.9.14 |
| ENV-02 | Node.js 24 设置尚待完成 | M0-W03 | CLOSED：W03 已验证 | 本次 shell 使用 fnm v24.21.0；npm 11.19.0，最终 npm ci 通过 |
| ENV-03 | 首次尝试 Docker daemon 不可访问，`/var/run/docker.sock` 不存在 | M0-W04 | CLOSED：环境已由 Human 恢复，W04 已验证 | 保留首次 BLOCKED 历史；本次以当前用户完成 Compose / Testcontainers 验证 |
| ENV-04 | W02 默认启动关闭持久化自动配置；真实 PostgreSQL/Testcontainers/Flyway/jOOQ 集成曾未验证 | M0-W04 / 后续业务持久化批次 | CLOSED：M2-W02-B02 已验证 | W05 技术基线、B01 schema、B02 生产 Repository/查询/并发及 PostgreSQL 18.6 回归均已通过；默认无数据库的安全启动保留 |
| ENV-05 | npm ci 报告 ESLint 9 和两个传递依赖的弃用提示 | 后续依赖治理 | OPEN / 非 W03 阻塞 | 保持已验证的 peer 兼容基线；待依赖生态支持时按正式批次评估升级 |
| CI-01 | W05 workflow 首次远端运行待验证 | M0-W05 / M0 Exit | CLOSED：backend-quality、frontend-quality 均 PASS，整体 Success（Human 报告） | 已接受 revision `61c58ba7b5e43cbe5a4340204e8be04477baf58c` 的 GitHub Actions 亦由 Human 确认 PASS；保留原先待验证风险的历史 |
| EXIT-ENV-01 | M0 Exit 尝试 1 中 Codex 沙箱拒绝访问 Docker socket | M0-EXIT-B01 | CLOSED：尝试 2 获批当前用户执行权限后 `docker info`、`docker ps`、Compose、Testcontainers 均通过 | 保留首次 ENVIRONMENT_FAILURE / BLOCKED 记录；未用 sudo/root，未更改 Docker 配置 |
| EXIT-TEST-01 | 尝试 2 Playwright smoke 仍断言 W06 前的 `Build identity pending M0-W06` 文案 | M0-EXIT-B01 | CLOSED：尝试 3 修正测试并通过 L1/L2 和退出回归 | 保留 REWORK_REQUIRED / TEST_DEFECT 历史；现断言运行时三个构建身份字段，无固定 SHA、时间戳或重试 |
| M1-ARCH-01 | 当前业务模块仍是包元数据骨架，尚无真实业务依赖可验证 | M1-W02 及后续业务批次 | OPEN / 非 W02 阻塞 | `verify()` 与 ArchUnit 已接入 CI 测试生命周期；独立负向夹具证明违规被检出，后续每批持续运行架构门禁 |
| M1-DEC-01 | 当前没有具体金融类，无法用包范围规则证明未来所有金融字段不使用二进制浮点 | M1-W04 及后续金融批次 | OPEN / 非 W04 阻塞 | 先以 DecimalString 基础、正反测试和文档固定表示；后续具体金融模块出现时增加窄范围架构门禁 |
| M1-PERSIST-01 | 当前无真实外部网关，无法可靠静态证明未来所有数据库事务都不跨网络调用 | M1-W05 及后续外部副作用批次 | OPEN / 非 W05 阻塞 | 事务边界已文档化；引入真实网关时增加有针对性的架构门禁与集成测试 |
| M1-API-01 | 当前尚无业务列表，Cursor token 未绑定具体排序/筛选条件；同步 Servlet 之外的上下文传播未建立 | M1-W06 及后续业务/后台批次 | OPEN / 非 W06 阻塞 | 业务 Endpoint 引入时定义类型化排序、筛选绑定与 page size；后台任务引入时显式传播 correlation/Actor 上下文并测试 |
| M1-IDEMP-01 | 当前无真实业务 mutation adapter，无法逐端点验证其只提交安全逻辑响应、稳定类型化 command 且 LOCAL_ATOMIC handler 不调用网络 | M1-W07 及后续 mutation 批次 | OPEN / 非 W07 阻塞 | 引入每个业务端点时按 HTTP-IDEMPOTENCY 合同审查并做端到端测试；外部副作用使用领域恢复路径 |
| M1-IDEMP-02 | W07 有有界终态保留期限与到期查询，但没有清理 Job/墓碑治理；长期运行会积累记录 | M1-W07 / M13 治理 | OPEN / 非 W07 阻塞 | M13/12F 设计保留与安全清理，绝不盲删 IN_PROGRESS 或允许已知 key 复用 |
| M1-EXIT-OBS-01 | Attempt 1 发现 QSP-15D §391/§467 幂等计数器/指标和 §391/§442 requestId/correlationId、DB operation name、安全 5xx 日志基线未实现/验证 | M1-EXIT-B01 | CLOSED in Attempt 2 / 待 Human 审核 | Micrometer 无请求标签计数器、固定 DB operationName 计时、真实日志事件与伪 secret/SQL 负向测试均通过；完整 33+12 后端及 M0 回归通过。保留 Attempt 1 REWORK_REQUIRED 历史 |
| M2-DOM-01 | MarketKline 的 openTime/interval 边界对齐未由 Domain 强制；QSP-03A §62 允许由 Adapter 校验 | M2-W03/W04 | CLOSED：B01 Mapper 已校验 | REST/WS 共用归一化入口以 UTC epoch 与 interval duration 校验 openTime；异常对齐测试 PASS，不以本地时区推算 |
| M2-PERSIST-01 | V003 只约束静态行合法性；OPEN/CLOSED 并发、首次关闭与冲突处理尚无生产写入路径 | M2-W02-B02 | CLOSED：B02 已获 Human ACCEPTED | PostgreSQL 18.6 下 14 项 Repository 集成测试覆盖状态转换、四类竞争、查询/游标、回滚及固定 DB 指标名；生产路径使用唯一键、事务与行锁 |
| M2-BINANCE-REST-01 | REST 行本身没有 WS `x` 关闭标志；若未来编排方提供错误的确认历史边界，会把未完成 Candle 当作 CLOSED | M2-W07 及调用方 | OPEN / 非 B02 阻塞 | B02 将 `toExclusive` 定义为调用方确认的历史关闭边界，筛除 `closeTime >= toExclusive` 的行；本地 mock 覆盖边界/当前 Candle。W07 编排方须证明传入边界真实可信，不能以本机时间或请求成功代替确认 |
| M2-BINANCE-WS-01 | B01 只建立初次连接并手动订阅，异常断线后尚无自动 reconnect/resubscribe；长时间失联时无法自行恢复 | M2-W04-B02 | CLOSED：B02 已获 Human ACCEPTED | 有界重连预算、退避抖动、代次保护、退订/关闭取消和 mock 测试通过；保持 `CONNECTED != READY` |
| M2-BINANCE-WS-02 | 传输重连后可能遗漏 CLOSED Kline，不能因 `CONNECTED` 直接恢复 MarketReadiness | M2-W07 | CLOSED：W07-B02 及 W08-B01 已获 Human ACCEPTED；W08-B02 即时状态读取本地验证通过 | CONNECTED 后保持非 Live，B01 补数和 B02 对账成功才建立恢复边界；W08-B01 从当前事实派生 MarketReadiness，过期候选不能产生正式事件 |
| M2-PROCESS-01 | B01 已能将 RECOVERY/IMPORT/REPLAY 历史 CLOSED 持久化，但正式 KlineClosedEvent 创建、事务发布及 Live 边界尚未实现 | M2-W05-B02 / M2-W07 | CLOSED：W05 事务发布与 W07-B02 运行时边界/生产 Gate 已验证 | 仅边界后的下一根首次 durable LIVE CLOSED 可发事件；恢复历史与重复帧无事件 |
| M2-EVENT-01 | Spring Modulith 发布登记按事务监听器建记录；当前尚无生产 Market 消费者，W08 前 Gate 安全拒绝 | M2-W05-B02 / W08 | OPEN / 非 W07-B02 阻塞 | PostgreSQL 测试监听器已验证提交、回滚、失败后未完成记录及至少一次合同；V007 已以 Flyway 接管 JDBC Registry 表，local profile 关闭自动建表。W08 消费者须采用事务监听器并按 Kline 自然键幂等 |
| M2-GAP-01 | B01 仅能检测已知 CLOSED 事实之间的内部缺口；无期望最新 CLOSED 边界时，空历史和尾部缺失不能据此判断新鲜或健康 | M2-W06-B02 / M2-W07 | CLOSED：W06 Freshness、W07 补数/对账/边界已验证 | 最终 PostgreSQL 重读与单次 QspClock 快照复查 gap/freshness 后才安装边界；W08 再派生公开 Readiness |
| M2-RECOVERY-01 | B01 的显式补数完成后，REST/WS 间仍有盲区，尚无 overlap reconciliation、Live boundary 与生产 Gate 放行 | M2-W07-B02 | CLOSED：W07-B02 已获 Human ACCEPTED | stream-first；恢复中 WS 用 RECOVERY 即时入库；重叠对账一致、最终复查后安装自然键边界，生产 Gate 仅允许后续连续首次关闭 |
| M2-RECOVERY-02 | B01 初次提交对历史网关失败只做一次请求，Human Review 发现不满足受控暂态重试 | M2-W07-B01 rework | CLOSED / Human ACCEPTED | 仅 TIMEOUT/RATE_LIMIT/TEMPORARY_TRANSPORT/SERVER_ERROR 有界重试；总尝试含首次、固定退避、429 Retry-After 封顶、QspClock 总超时优先；单元与 PostgreSQL 重启/部分页回归 PASS。保留初次缺口历史 |
| M2-EXIT-OBS-01 | QSP-15E §14 原审查发现四项连接/缺口/恢复指标缺口；Rework 盘点又发现 received 指标缺口，Human 已批准纳入同批 | M2-EXIT-B01 / M2-REWORK-B01 | CLOSED / M2-REWORK-B01 与 M2 Human ACCEPTED | 五项已在有界 Rework 中补齐，受审源码 `c3245a8` 的 Exit Attempt 3 新鲜 verify PASS；Attempt 1 REWORK_REQUIRED 历史保留。后续有界限制及延期责任不变 |
| M2-EXIT-OBS-02 | Attempt 2 静态审查发现旧 Market 指标调用未隔离 MeterRegistry 异常；例如 `ProcessMarketKlineUseCase` 持久化写入与事件创建后的计数及计时调用可能抛错并中断事务 | M2-EXIT-B01 Attempt 2 / M2-REWORK-B02 | CLOSED / B02 与 M2 Human ACCEPTED | B02 以窄边界 `MarketMetricRecorder` 隔离，新增注册/递增/计时故障注入与 PostgreSQL 18.6 事件测试；受审源码 `c3245a8` 新鲜 verify 164 Surefire、55 Failsafe PASS。Attempt 2 原 Q0 失败历史保留 |

Owner: 后续对应批次实施者；Human 审核。W03 未更改系统默认 Node，Playwright 浏览器仅临时下载到 `/tmp`。

## M3 风险（M3-W01-B01 登记；未来批次负责关闭）

| ID | 风险 | 责任批次 | 状态 / 控制 |
|---|---|---|---|
| M3-IND-01 | 指标公式漂移 | W03 / W09 | MITIGATED；11 种 V1 公式及边界回归与 M3-EXIT 干净验证通过；W09 冻结输入/持久化重载证明同输入逻辑结果一致，未来公式修订仍须新回归 |
| M3-DECIMAL-01 | BigDecimal 边界舍入漂移 | W03 / W06 | MITIGATED；MathContext(34, HALF_EVEN)、11 种公式/零边界与 Runtime 等价 decimal scale 测试在 M3-EXIT 干净验证通过；未来新金融权威属 M4 范围 |
| M3-HISTORY-01 | 递推指标的历史加载深度影响 asOf 数值 | W09 | MITIGATED；W08-B01 以 calculator 最小需求固定有界窗口，W09 冻结输入重复/重载回放与 M3-EXIT 干净验证通过；改变历史窗口属于新语义，应显式验证，不能混作相同输入 |
| M3-SIGNAL-01 | 信号状态竞态 | W04-B02 | CLOSED；W04-B02 已获 Human ACCEPTED，PostgreSQL 范围行锁、单调状态、重复/冲突及恢复隔离经 M3-EXIT 干净验证；W08 消费者遵守 freshEdge |
| M3-EVAL-01 | 重复评估竞态 | W07-B02 | CLOSED；PostgreSQL 完整键锁、锁后重查和 V006 唯一键在双线程同键 BUY 测试及 M3-EXIT 干净验证通过，单 Evaluation/Decision 集合 |
| M3-EVAL-02 | B01 只写入已完成事实集，尚无同键认领/复用、FAILED 受控重试或提交后事件；直接重复调用会被唯一键拒绝 | W07-B02 | CLOSED；B02 已补 claim/reuse、终态 FAILED 不自动重试、安全 failureCode 与事务事件，M3-EXIT 定向 PostgreSQL 测试通过；B01 原始缺口历史保留。显式受控重试尝试模型未引入，未来如需实现须另立批次 |
| M3-EVAL-03 | W08 若在 B02 的延迟结果回调内先写 SignalState 后执行可能失败的 Runtime，可能把部分 Signal 转换随 FAILED Evaluation 提交；外部 I/O 还可能拉长事务 | W08-B01 | CLOSED；Market 准备在写事务外，锁后先纯计算/Runtime 校验，再写 Signal/Evaluation/Decision；并发 RED→GREEN、Runtime 失败基线不推进及 M3-EXIT 干净验证通过 |
| M3-PORTFOLIO-01 | M3 的 PortfolioContext 需要非空财务数值，尚无完整 M4 权威适配器 | M4 | OPEN；M4-W01-B02 已接入 PostgreSQL Portfolio/Snapshot 只读适配器，W03-B02 已建立持久 Position 原始事实、公开查询和当前 active count。Strategy 对当前活动 Position 仍 fail closed；权威 PositionValuation/currentNetProfitRate 与完整 PositionContext 需后续 W07/W09 集成，不能填虚构利润、峰值或资本事实。缺失/不合格快照也继续 fail closed |
| M3-RECOVERY-01 | 恢复边缘被重播成新 Live 触发 | W08-B02 | MITIGATED；重建复用 W04 `recovery` 审计位和 `freshEdge=false`，新鲜路径前核对持久 LIVE 基线；历史 BUY_TRIGGER 不发布 Runtime/Decision，M3-EXIT 重载/并发/冲突定向与完整验证通过 |
| M3-RECOVERY-02 | 极长历史缺口逐页重建可能长时间占用同一 SignalStateScope 行锁 | 后续运行容量评估 | OPEN；每次 Market 分页和 Indicator 输入有界，整个重建事务为保证冲突时全量回滚仍跨越全部待恢复 candle；正式规格未给恢复步数上限，未自行发明固定截断值 |
| M3-CONFIG-01 | 配置哈希不稳定 | W05-B02 | MITIGATED；B02 固定 UTF-8/V1 JSON、BigDecimal 规范化及 SHA-256，PostgreSQL 冻结往返与回归已验证；当前 V1 StrategyConfig 无独立算法字段，ConfigHash 仅区分 schemaVersion，未来新增字段须显式 schema 修订和回归 |
| M3-VERSION-01 | 当前生产 Signal evaluator 注册表为空，尚无可冻结的真实规则定义 | W06 / 后续规则批次 | OPEN；B02 明确拒绝未注册 evaluator，集成测试仅使用确定性测试规则；不得借 Candidate 冻结虚构生产 Signal 规则 |
| M3-RUNTIME-01 | Runtime 代码 revision 与冻结版本不匹配 | W07 / W09 | MITIGATED；每个持久 Evaluation 绑定 build-info sourceRevision，未知值明确 UNKNOWN；W09 相同冻结输入/显式 RuntimeRevision 重复及持久化重载等价性经 M3-EXIT 干净验证通过；不同 revision 不宣称等价 |
| M3-CONTEXT-01 | 上下文混入未来数据 | W01-B01 / W09 | MITIGATED；本批验证指标/信号 as-of、Position openedAt 和 Market 时间；未来新增事实须扩展校验 |
| M3-EVIDENCE-01 | 决策证据膨胀或调用方写入不应持久化的内容 | W07-B02 | PARTIALLY MITIGATED；W07-B01/B02 固定类型化事实、v1 schema、4096 UTF-8 字节写前拒绝、BigDecimal 十进制字符串，M3-EXIT 干净验证通过；未来事实生产者仍须防止将敏感文本填入允许的文本字段 |
| M3-EXIT-01 | W05 冻结的 TrailingProfit 定义只有 activationRate/drawdownRate，缺少 QSP-05F/15G 完整退出所需 minimumExitProfitRate/requireSellSignal；M3 无权凭空生成安全的 trailing SELL | M4-W08-B02 / 正式定义修订 | OPEN；W06-B02 仅用调用方预计算 currentNetProfitRate 与 highestProfitRate 产生目标明确的 HOLD/状态原因，不更新峰值、不创建 trailing SELL。后续正式冻结定义和 M4 估值/峰值权威建立后补完整语义；不得让 W07/W08 把 TRAILING_ACTIVE 当 SELL |
