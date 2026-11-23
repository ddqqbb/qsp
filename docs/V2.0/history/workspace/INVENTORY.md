# 迁移清单与读取覆盖

保留 D00 迁移元数据及 D01 真实阅读事实；旧工作稿已停用，仅保留 Git 历史。本轮提取与核验单列，不能把历史阅读直接算作新功能树完成；功能入口见 [地图](README.md)。

## 固定来源与映射

源提交：`65506f5076deb305ad99a45ed2850a44007681ea`。源 docs tree：`9d633a9c24766c1a0373061e1e293e9e0d4dfeeb`。

来源为 GitHub 完整 tree 响应，`truncated=false`。下面每行 F 的旧路径为 `docs/F`，新路径为 `docs/V1.0/F`；mode 均为 `100644`，type 均为 blob。这个规则和逐项文件名共同给出完整的一对一路径映射。

99 行，6,948,533 字节，无目录、符号链接或额外资源。以这些文件名、mode、blob SHA 重算 Git tree，结果等于上述源 tree；不是只比较文件数量。迁移时复用原 blob。新增 V1.0/README.md 不计入原始集合。

## 正文阅读覆盖

D00 历史覆盖：原 99 份文件的元数据均已核对；仅旧 INDEX L1–100 为识别历史入口而部分读取，其余 98 份当时正文未读。旧聊天抽查不视为本轮覆盖。

### D01 第一批 / D01-SCOPE-01

历史授权见 GOV-003；当时保存工作稿 r01，后续方向由 DIR-001 纠正、工作稿更新为 r02。本节阅读事实继续保留。本批来源提交统一固定为 `58c6e804ef4aa6a6d247aec0f7dd1c1cdf9c6fa9`（重新核验的远端 docs/replan 起点）。以下 L 为该 SHA 下 `docs/V1.0/文件名` 的行号。

状态含义：FULL_READ 是全文读完，PARTIAL 是仅列示区间已读，不等于全面审查／用户已确认。续读起点为最早未读行，不要求下一批机械顺序读完；应按待查问题选择并追加区间。

| 文件 | 总行数 | 本批正文状态／已读区间 | 最早续读位置 | 已核对主题及限制 |
| --- | ---: | --- | --- | --- |
| [00](../../../V1.0/QSP-00-开发总基线-v1.0.md) | 1247 | FULL_READ：L1–1247 | 无全文缺口；关联正文仍待核实 | 全文；目标、核心闭环、非目标、通用约束 |
| [INDEX](../../../V1.0/QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md) | 2665 | FULL_READ：L1–2665 | 无全文缺口；关联正文仍待核实 | 全文；仅历史导航，未执行旧命令 |
| [03E](../../../V1.0/QSP-03E-Market数据恢复与Readiness-v1.0.md) | 1917 | PARTIAL：L1–124；L214–365 | L125 | 目标／范围／非目标、readiness 与启动恢复；缺口算法和账户区分等后文未读 |
| [04B](../../../V1.0/QSP-04B-Indicator可插拔计算框架-v1.0.md) | 2004 | PARTIAL：L1–175；L1842–1895 | L176 | 目标／职责／范围及验收；具体计算公式未读 |
| [05E](../../../V1.0/QSP-05E-Paper-Execution-v1.0.md) | 2219 | PARTIAL：L1–217；L326–521；L1359–1543 | L218 | 定位／模式隔离、V1 成交与费用、Session；定价／资金／失败补偿等仍未完整读 |
| [05F](../../../V1.0/QSP-05F-PnL与Profit-Exit-v1.0.md) | 3047 | PARTIAL：L1–199；L335–486；L710–826；L1193–1262 | L200 | 目标／范围／归属、部分退出成本、利润条件与退出类型、DEEP_HOLD；三类退出完整规则等未读 |
| [06B](../../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) | 2267 | PARTIAL：L1–292；L576–643 | L293 | 目标／范围／默认模型、FULL_FILL 与未来扩展；完整执行／结算／验收未读 |
| [07A](../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) | 3397 | PARTIAL：L1–198；L573–610 | L199 | 目标／范围、V1 参数搜索与网格；候选全生命周期未读 |
| [08A](../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) | 3749 | PARTIAL：L1–232；L387–429 | L233 | 目标／范围／归属、单品种周期；窗口算法与时序细则未读 |
| [09A](../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) | 6538 | PARTIAL：L1–337 | L338 | 目标／范围、前向时间边界、行情与私有 API 隔离；Admission/执行/生命周期未完整读 |
| [10A](../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) | 5259 | PARTIAL：L1–173；L370–407；L529–587 | L174 | 目标／范围、Champion 含义、首次晋升及默认 V1 证据链；审批执行全链未读 |
| [10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) | 5997 | PARTIAL：L1–398 | L399 | 目标／范围、账户职责和专用账户；完整对账/readiness 未读 |
| [10C](../../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) | 5864 | PARTIAL：L1–225；L386–434；L570–598 | L226 | 目标／范围、UNKNOWN 与订单身份、V1 MARKET；§28 仅读到标题及开头，不算该节读完 |
| [11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) | 6396 | PARTIAL：L1–310；L1844–1888 | L311 | 目标／范围／边界、子工作流预算片段；§119 仅到结果字段开头，不算读完 |
| [12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) | 5329 | PARTIAL：L22–174；L301–482；L1180–1232 | L1 | 目标／归属、范围／非目标、workspace、OIDC/DEV_STATIC、角色目录；角色／权限全表未读 |
| [12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) | 6683 | PARTIAL：L25–301 | L1 | 目标／分离／不变量／范围／非目标；备份/恢复实现及验收未读 |
| [13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) | 5583 | PARTIAL：L39–122；L306–401；L4910–4983 | L1 | 目标、范围／职责、初始验收与扩展；环境/场景/证据完整规则未读 |
| [14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) | 6030 | PARTIAL：L23–87；L292–518 | L1 | 目标、范围／非目标、角色／导航；各页面/交互/验收未读 |
| [15A](../../../V1.0/QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md) | 3732 | PARTIAL：L2051–2119；L2219–2241；L2716–2979 | L1 | 安全前移／可观测性／恢复、检查点／优先级／首次 Live 前置；仅历史规划旁证 |

合计：2 份 FULL_READ、17 份 PARTIAL、80 份 NOT_READ（正文）；NOT_READ 即下方 99 份原清单排除上表 19 份的其余文件。未读集合包括 QSP-01/02、03A–03D、04A/C/D/E、05A–05D、06A/C/D、07B、08B/C、09B、10D–10F、11A–11D、12B/D–P、13B–13E、14B–14Q、15B–15S。没有 99 份全量审计完成结论，也没有已批准功能去留。

读取异常与覆盖真实性：INDEX 分段输出曾在工具汇总时截断，已专门补读 L1697–1800，全文缺口已补齐；17 份关联文件曾做标题定位，标题输出被截断，该扫描不计正文覆盖，最终仅以上表实际回显的正文区间为准。部分区间以后一节标题或开头结束，未将该后续章节记为完整读取。

历史建议：r01 曾建议先选择最小闭环，再安排 03–06 或 Live 相关调查；该分析假设及其后续安排已由 DIR-001 纠正，不再作为当前规划依据。原阅读覆盖、来源和续读位置不变；当时解释建议见下节，已由 GOV-004 替代当前执行安排。

### D01 全模块总览修订 / D01-OVERVIEW-02

来源提交：`c44fdec3d9f9c633ed34d512db9cd8d376a50375`（本轮重新核验的远端起点）。本轮完整读取现有工作稿／覆盖记录及流程状态；复用上表旧证据，仅为解释业务模块、工程支撑及研究／AI／演化边界补读以下原文，不扩展为详细设计审计。

| 文件 | 总行数 | 本轮新增正文区间 | 状态／最早未读位置 | 核对主题与限制 |
| --- | ---: | --- | --- | --- |
| [01](../../../V1.0/QSP-01-后端架构与Spring-Modulith-v1.0.md) | 2103 | L228–286；L466–647 | PARTIAL / L1 | 11 个业务模块、common/infrastructure、模块关系；其他正文未读 |
| [11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) | 4865 | L1–310 | PARTIAL / L311 | 目标、范围、边界及 ai/research 职责；未审查全部记忆和权限机制 |
| [11B](../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) | 5642 | L29–100；L273–330 | PARTIAL / L1 | 目标、模块所有权与变更引擎归属；§7 只读到依赖代码段中间，不视为完整读取 |

累计：22/99 份正文有读取记录，其中 2 份 FULL_READ、20 份 PARTIAL、77 份 NOT_READ。原第一批 19 份的来源、区间和未读部分继续有效；当前 NOT_READ 集合为原第一批的 80 份剔除本轮 01/11A/11B。本轮对 11C 等的标题定位不计正文覆盖；没有新增整份全文阅读或全量审计完成结论。

本轮工具汇总读取当前流程／工作稿时曾截断，已拆分补读相关现行材料；上述三份新增原文区间回显完整。未完成段落按表保留，未把标题命中当作正文已读。

当时曾建议先解释 strategy/trading/portfolio 并结合 account，再看研究关系；当时停在 D01 全模块总览讨论点。该执行安排现由 GOV-004 替代，不是当前待办。

## 链接检查边界

D00 检查新入口的路径目标和历史同目录结构；D01 第一批检查本轮修改材料的本地链接目标及证据文件／行号。未对 99 份原文执行全部内链、锚点或外部 URL 扫描。旧路径通过源提交及迁移映射定位，发现问题记录而不改写原始 blob。已发现 11E L17 对 08B 的名称与实际文件不一致，该发现记录在旧稿历史提交 `c44fdec3d9f9c633ed34d512db9cd8d376a50375`；本轮仍需直接核对原文，不复用旧分析结论。

## 原文件清单

| 文件名 F | 原 blob SHA（迁移后必须相同） | 字节数 |
| --- | --- | ---: |
| QSP-00-开发总基线-v1.0.md | `4ebb925e4e1023a4136b88526ae13b430d22adbe` | 18497 |
| QSP-01-后端架构与Spring-Modulith-v1.0.md | `47d2376b719b5a064ee1e69ac44a2f6d20162d95` | 32961 |
| QSP-02-前端架构-v1.0.md | `ae8bbdf19f898529b40eb42aeaeb50aa10055916` | 32836 |
| QSP-03A-市场领域模型与模块边界-v1.0.md | `a6414517f226c6d1631538e191a558b84c50a2fc` | 29055 |
| QSP-03B-Binance行情网关-v1.0.md | `ee10571b4b4cf58b88ec839db5c88933bbb9d9d5` | 26836 |
| QSP-03C-Kline处理与Closed事件-v1.0.md | `0b264f09b1c93d8347e6c7610879778a44f61a64` | 24346 |
| QSP-03D-Market持久化与数据模型-v1.0.md | `4b0580c597d5503a5b80970081d8e1fc5d5a7ee1` | 25162 |
| QSP-03E-Market数据恢复与Readiness-v1.0.md | `2b09d3259ea645100c2d9449f521ed94e04e3555` | 25289 |
| QSP-04A-Strategy-Runtime核心模型-v1.0.md | `8c4e371c5e0863777db12eeff5e4b5ffab01ccae` | 28994 |
| QSP-04B-Indicator可插拔计算框架-v1.0.md | `5ae0593bad757559336c1471d6f3d327a3ebf467` | 25292 |
| QSP-04C-Signal与Signal-Edge-v1.0.md | `6b5d701cfebc0418d55092159a726ca739f79635` | 27735 |
| QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md | `438913ed88e901e3d4fd4cf5d011c01ea362efd1` | 27392 |
| QSP-04E-Strategy-Decision与Reason-Code-v1.0.md | `7b9879c5fa01591d9a006a385abbe992ae261713` | 27869 |
| QSP-05A-Portfolio与资金模型-v1.0.md | `71e18b2275da86ff2fb9bbd18b4af6ed615fb535` | 28437 |
| QSP-05B-独立Position生命周期-v1.0.md | `65538761c7e264f8494c1026fed02ce7068993c3` | 32455 |
| QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md | `5ba645beb6c1ca16ee0c2b2adc20a3e49c509839` | 30408 |
| QSP-05D-Order-Fill与手续费模型-v1.0.md | `f5fc31e15b28d14b5bb2875d5ebf742b7ff195fb` | 31446 |
| QSP-05E-Paper-Execution-v1.0.md | `ec7c66720c0a283b7d41d5e76dd6397fa50c1509` | 28365 |
| QSP-05F-PnL与Profit-Exit-v1.0.md | `523f67e9ac0929f30d76ffbac3ade55c21b8836f` | 37821 |
| QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md | `bd32c912d41d2e72c932191d7644c57296e0eded` | 33831 |
| QSP-06B-Backtest-Execution-Simulator-v1.0.md | `502e4e5d1c851c8b6e64e158f88ad961cebe93f9` | 27797 |
| QSP-06C-Backtest-Runner与Determinism-v1.0.md | `51070fcc3af8e116e3de1661efd18e9fe02ae503` | 44050 |
| QSP-06D-Backtest-Metrics与Evaluator-v1.0.md | `ad62b06a2e42ec85d651247055d228cf39886a93` | 37386 |
| QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md | `02734643f8011631b450c0e98cb8e9ed9263d9a9` | 48140 |
| QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md | `ac7228e07b2c02f7ffae8ad76bca26c66c674974` | 55230 |
| QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md | `d89a5eddd6984258359bb0a3ae6b80e324c72731` | 69845 |
| QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md | `2f7d7658be8dd37c674d78dfcc2be98fb0995344` | 72139 |
| QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md | `1ae988e095865a4a60e06f88523302b8091480f1` | 97569 |
| QSP-09A-Shadow领域模型与Execution-v1.0.md | `33cc5e8d7c7893191e6d2befeb7fae258fa42336` | 124951 |
| QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md | `a6ae8c29a76024e4d39a5239d7ce571d39c5d03d` | 87544 |
| QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md | `6e1d11ef16c6eb50d3d7ab222e8bd0fb38dd870e` | 103953 |
| QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md | `ade3b4de34988708b6a835f43bf3653de3b6902a` | 119027 |
| QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md | `3238f6c47e525ad848174af0b9ed428c6ad44555` | 112253 |
| QSP-10D-Live-Operations与Kill-Switch-v1.0.md | `aec4a291ab519b6c1930431e317aa67f653f32f3` | 97803 |
| QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md | `105e2e7bfb7c4b7f9960001cb8a8ad30837ecafc` | 115938 |
| QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md | `cb46fa85a15f57b6b34c22fd6688888f2d6a4af7` | 109480 |
| QSP-11A-AI-Research-Context与Research-Memory-v1.0.md | `38e68d4e5e1f8a7fa0f85d6e20f891c1ac56c84a` | 90646 |
| QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md | `e730d43dc32056b18391af4d14860f472c3a80d4` | 107882 |
| QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md | `7689826057f8eeabf021a4efbbf94010d95fe51c` | 85618 |
| QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md | `545e7f64ddaf6d7c04ca0841e1fd1d2eed134859` | 80561 |
| QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md | `b9b1d9046de0d165efc81dab9571a1367844029b` | 88041 |
| QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md | `c41c0f227d5f749a313c7d333378a9276f60f78e` | 74568 |
| QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md | `6daea5e7602c44c0fb8cf88dd14fbe4463731f30` | 76441 |
| QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md | `622bc17a57e962c63550984c8a5b4b3b29125a8a` | 94128 |
| QSP-12D-Observability-SLO与Incident-Response-v1.0.md | `06b03b3128899c7238c4c97e9b93dec631e65b84` | 59035 |
| QSP-12E-Release-Deployment与Change-Management-v1.0.md | `8057069cafd9f64474eb970d54917d25416e2cbd` | 82622 |
| QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md | `3b19f5b29c529ce9826b37fdf53ebb8b2fd1b274` | 92699 |
| QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md | `aab7bdd6220b83c1f10047a2481dfe7165f1b47b` | 63520 |
| QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md | `5f1e5cbf2019113a21efe708009496bfb0048f31` | 84057 |
| QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md | `72463857571a4c39ff5e05f4b2d26da94a9e2ffb` | 81713 |
| QSP-12J-Database-Performance与Capacity-Planning-v1.0.md | `d6b03dba0d5b4cadaac49f41e4973406e73e826b` | 80313 |
| QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md | `5d18392bb1c4ec3510a2e30e9efedab52c1d629d` | 92452 |
| QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md | `1268671cb3882c2de5fbadd5cc43fe71c7cbd148` | 98548 |
| QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md | `0f1df738ad75b0c66b610a3ec021940c5817fb4e` | 62757 |
| QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md | `2e5a37b9b2f440d19291b3ec0ebf1be7ec3816bc` | 65249 |
| QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md | `8d191904718efcab32620425db9aac848af42e7b` | 80490 |
| QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md | `60e121a631b6eeb4d6e40ba71972d94b2417b6a6` | 96138 |
| QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md | `2c9b1ce0d78a0a5fcfdc9940396ba65bb6ae100a` | 74659 |
| QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md | `458f3c567ca6e70ffdea26d79c77d400667262d4` | 75129 |
| QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md | `55ee7ad5ceb0e7fef52f19c1f5ad869dd8f3f44d` | 68484 |
| QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md | `337dea48287e68f0a3b596a243ec9764509e7029` | 72337 |
| QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md | `78fc97e8690c67ba95119525115925d170dea99c` | 65075 |
| QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md | `e30187d57054f87b05c7db9898e3f7651657f964` | 71563 |
| QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md | `0cf62f37cfc843d082b32fb17c5142e9e75ee3be` | 80261 |
| QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md | `a96c9bf024b45a330f0f34ffaa683939eef70bfb` | 79263 |
| QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md | `8ba69555f149d29b793d330a5f59ef9e44709b88` | 86672 |
| QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md | `ec04593005870efd1a4a76aaf8d6344b3119d094` | 82270 |
| QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md | `782fc0308ef514426139befe7791961fb11db8e7` | 80452 |
| QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md | `4fed47f9a45ec3b130afce8562c4ffd39bf3e4f4` | 51459 |
| QSP-14H-AI-Research与Evolution-Workbench-v1.0.md | `8c7ccc2291b8835cdc8095ba9cc565482f4aad19` | 71546 |
| QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md | `4eae55d5963d1cc27e22d8e4402913133a199743` | 61697 |
| QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md | `bb13ef063fc112e176b9482ba452a55a26ff1342` | 72570 |
| QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md | `43c58e5bdfe0dc078087c440d1e131c70b319290` | 72294 |
| QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md | `bfedadeaf6e65c9549e2f54f14ad1dce6e706d6e` | 81573 |
| QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md | `b3de838951b02d17b20f2484d0ae04a2e5cb36eb` | 79329 |
| QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md | `4bac3ebe785e4b897c48055ec70199356a7d13b7` | 66424 |
| QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md | `ee75470a643a7f09eca2ff19a1afd43a73b4cf6b` | 75239 |
| QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md | `9e22c7fc6a4fe71a97168e34119b4926e8a7f319` | 69709 |
| QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md | `5e4d73c432c90e78c6010bf896319404f7bd71d3` | 83567 |
| QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md | `6f70b2b6d80c1432b6d18176d034dfe81b505fd9` | 50222 |
| QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md | `3ff7610597af1de0411da803a94cd0f8d5633c91` | 76648 |
| QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md | `a68f5dbaa5b73b224d5b5475a146c8e3758dccba` | 74296 |
| QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md | `9af6dc33d6f397474a90c003e71c225e37beb0d5` | 97645 |
| QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md | `32bd2e65cc80b9896647fc47d9a295a3c84f19cf` | 43534 |
| QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md | `4264dfa121b95292a2b9de1d0b50ed5230e2c01e` | 99705 |
| QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md | `0c65c172807ffe2d0a25023088ccaf82d81eda4d` | 95195 |
| QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md | `cf6035678e61171138bca5e292d5391a676b1765` | 83378 |
| QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md | `c67cf5136142a9c4eab3535a7016d40f646b184c` | 90984 |
| QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md | `84df08b69a60bba280f519f32f64cce9be05344c` | 90438 |
| QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md | `b61e8f49a6b16cc4899be968fea1b3d8853e9407` | 87595 |
| QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md | `f3dc6d70317239f7e7bfe4213fe2b5ff448f90f8` | 84971 |
| QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md | `c102fcc14cdb588ac4565abcd1173841107a88f0` | 106790 |
| QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md | `9103a573c654da20db7be8af04ec27893258349c` | 107597 |
| QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md | `7a0c2041220ce9c969a479870b7f51f802144837` | 112348 |
| QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md | `ae604aa07f9da64e9a88cbcd819ab7c7b35bf797` | 65095 |
| QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md | `683d462637d63da06d0afea39083a8b204734809` | 88479 |
| QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md | `eb1dbc7518984581bdd201450ef83441463d35bb` | 95130 |
| QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md | `0b1ea449cd910eac53ccde224c6f150a3b0318b2` | 97276 |
| QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md | `028567629c4ad65a94e4ffe3d3d055bd13899d19` | 44025 |

[当前状态](../STATE.md) · [归档说明](../../../V1.0/README.md)

## 本轮最终覆盖与检查

本清单的历史推送／首卡停止安排仅为当时执行事实；现行本地保存、自动下一题及显式同步规则由GOV-005／[WORKFLOW](../WORKFLOW.md)规定，不将旧台账当当前推送授权。

本节的未讨论／首卡待答表述保留五步准备完成时的检查事实（发布于`55f778e31170dae317d6279acd3a96e69d57f7d0`及此前检查点）；后续产品确认以[STATE](../STATE.md)及对应模块为准。2026-10-18用户明确“确认 B”，MKT-001 / r01已收口并同步MKT-021部分关联，未新增功能编号或扩大原文覆盖。

固定来源为 `2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7` 下的 `docs/V1.0`，不是当前发布 HEAD。上方99行原路径／mode／blob／字节数表保持原样。以下为本轮现状；后续“读取与提取台账”和“分组检查记录”中的部分完成、下一处与检查数量均是当时事实，不覆盖此表。

**99份 FULL_READ，0份 PARTIAL，0份 NOT_READ；全文提取对应和11业务模块／9共性组复核均已记录。** 每行范围为该原文件L1至末行；分段读取、截断补读和必要关联复查的实际证据留在本文件后续台账。总表汇总既有阅读，不把生成表格或标题检索当新一轮全文阅读。V1.0/README.md是新增迁移导航，不属于99份原始正文。

表中编号的唯一主记录在[11模块地图](README.md)与[共性稿](COMMON-REVIEW.md)。这里只列主要定位，不代替功能点内的细分原文行号及台账逐节表。实现类、字段、测试步骤和旧开发安排分别附着已有能力或按工程材料说明，不继续拆新用户功能。

| 原文件 | 本轮正文覆盖 | 主要功能位置 | 材料处理与限制 |
| --- | --- | --- | --- |
| [00](../../../V1.0/QSP-00-开发总基线-v1.0.md) | FULL_READ：L1–1247 | 11模块地图；STR-016–041、POR-011–026、TRD-017–020及共性基础 | 总基线与各专项对应；目录、技术约束和旧任务不另建功能 |
| [01](../../../V1.0/QSP-01-后端架构与Spring-Modulith-v1.0.md) | FULL_READ：L1–2103 | 11模块地图；COM-094/100/101/114/190/192/193/247 | 后端架构支撑；Position早期归属差异留portfolio，类／包不拆功能 |
| [02](../../../V1.0/QSP-02-前端架构-v1.0.md) | FULL_READ：L1–2480 | COM-001/002/004/018–024/242–244/247及各工作台 | 前端只投影与发命令；早期未来表述与14系列分阶段来源区分 |
| [03A](../../../V1.0/QSP-03A-市场领域模型与模块边界-v1.0.md) | FULL_READ：L1–2164 | market MKT-001–010/017/021 | 行情事实与边界 |
| [03B](../../../V1.0/QSP-03B-Binance行情网关-v1.0.md) | FULL_READ：L1–1954 | market MKT-001–004/011/021 | 公开行情网关；多交易所仍是原未来能力 |
| [03C](../../../V1.0/QSP-03C-Kline处理与Closed事件-v1.0.md) | FULL_READ：L1–1726 | market MKT-005–007/015/016 | K线状态与Closed通知 |
| [03D](../../../V1.0/QSP-03D-Market持久化与数据模型-v1.0.md) | FULL_READ：L1–1883 | market MKT-005/006/008/010/021 | 持久历史／查询；不按表和字段添号 |
| [03E](../../../V1.0/QSP-03E-Market数据恢复与Readiness-v1.0.md) | FULL_READ：L1–1917 | market MKT-012–020 | 恢复与行情就绪 |
| [04A](../../../V1.0/QSP-04A-Strategy-Runtime核心模型-v1.0.md) | FULL_READ：L1–2191 | strategy STR-016–022 | 共享确定运行 |
| [04B](../../../V1.0/QSP-04B-Indicator可插拔计算框架-v1.0.md) | FULL_READ：L1–2004 | strategy STR-023–041 | 指标框架与计算；未来／可选性质分别保留 |
| [04C](../../../V1.0/QSP-04C-Signal与Signal-Edge-v1.0.md) | FULL_READ：L1–2250 | strategy STR-042–058 | 信号计算、状态及边缘事件 |
| [04D](../../../V1.0/QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md) | FULL_READ：L1–2154 | strategy STR-001–015 | 策略版本／配置；模板与实验物化性质差异留原点 |
| [04E](../../../V1.0/QSP-04E-Strategy-Decision与Reason-Code-v1.0.md) | FULL_READ：L1–2070 | strategy STR-059–067 | 决策、动作请求与诊断 |
| [05A](../../../V1.0/QSP-05A-Portfolio与资金模型-v1.0.md) | FULL_READ：L1–2192 | portfolio POR-001–010 | 资金分配、预留与快照 |
| [05B](../../../V1.0/QSP-05B-独立Position生命周期-v1.0.md) | FULL_READ：L1–2477 | portfolio POR-011–022；strategy STR-010 | 独立仓位、平仓与版本来源 |
| [05C](../../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) | FULL_READ：L1–2361 | trading TRD-001–014 | 交易资格与意图 |
| [05D](../../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) | FULL_READ：L1–2468 | trading TRD-015–024 | 订单、成交、费用与真实经济结果 |
| [05E](../../../V1.0/QSP-05E-Paper-Execution-v1.0.md) | FULL_READ：L1–2219 | trading TRD-025–038 | Paper隔离会话及公用模拟语义 |
| [05F](../../../V1.0/QSP-05F-PnL与Profit-Exit-v1.0.md) | FULL_READ：L1–3047 | portfolio POR-023–027；strategy STR-069–076 | 经济事实与利润退出规则分属主记录 |
| [06A](../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) | FULL_READ：L1–2645 | backtest BKT-001–011 | 数据集、质量、冻结及回放时间 |
| [06B](../../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) | FULL_READ：L1–2267 | backtest BKT-012/013；trading TRD-028–033/036/038 | 历史模拟执行；共用经济模型只引用 |
| [06C](../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) | FULL_READ：L1–3102 | backtest BKT-014–023；COM-093 | 运行、恢复与重跑；通用Job不替代领域恢复 |
| [06D](../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) | FULL_READ：L1–2803 | backtest BKT-024–034 | 指标、评价、比较与报告 |
| [07A](../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) | FULL_READ：L1–3397 | experiment EXP-001–012 | 参数空间与候选物化 |
| [07B](../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) | FULL_READ：L1–2853 | experiment EXP-013–019；COM-148 | 实验运行、评价与恢复 |
| [08A](../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) | FULL_READ：L1–3749 | experiment EXP-020–028 | 滚动窗口、时间隔离与计划 |
| [08B](../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) | FULL_READ：L1–3636 | experiment EXP-029–034 | 窗口执行、候选选择及样本外运行 |
| [08C](../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) | FULL_READ：L1–5180 | experiment EXP-035–047 | 样本外聚合、稳定性与稳健性 |
| [09A](../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) | FULL_READ：L1–6538 | shadow SHD-001–014；MKT-016及TRD共用模拟 | 实时观察与隔离执行；不产生Live订单 |
| [09B](../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) | FULL_READ：L1–4431 | shadow SHD-015–024；evolution EVL-001 | 指标、充分性、比较与晋升证据 |
| [10A](../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) | FULL_READ：L1–5259 | evolution EVL-001–011；STR版本与POR旧仓关联 | 晋升、个人确认、原子切换与回退 |
| [10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) | FULL_READ：L1–5997 | account ACC-001–013；COM-051/052 | 账户事实、对账与实盘就绪 |
| [10C](../../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) | FULL_READ：L1–5864 | trading TRD-040–048；COM-044–046 | Live执行、私有通道与UNKNOWN恢复 |
| [10D](../../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) | FULL_READ：L1–5113 | trading TRD-049–058；COM-047/048 | 运行限制、Kill Switch与个人明确操作 |
| [10E](../../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) | FULL_READ：L1–6136 | portfolio POR-028–040；COM-049/050 | 风险政策、预算、限制与权益保护 |
| [10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) | FULL_READ：L1–5702 | COM-167–176；TRD-059及POR-030 | 上线验收、阶段cap与观察；不替代12P当前就绪 |
| [11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) | FULL_READ：L1–4865 | research RSH-001–011；ai AIR-001–010；EVL-012 | 研究上下文、模型记录、记忆与草稿 |
| [11B](../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) | FULL_READ：L1–5642 | evolution EVL-012–019；RSH-005/011 | 确定性变更计划／应用与候选草稿 |
| [11C](../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) | FULL_READ：L1–6042 | evolution EVL-020–033；各研究运行主记录 | 候选验证、有界演化循环与证据 |
| [11D](../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) | FULL_READ：L1–5561 | research RSH-012–024；COM-158/159 | 假设、证据评价与反事实研究 |
| [11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) | FULL_READ：L1–6396 | research RSH-025–040；ai AIR-011；COM-161–164 | 长期计划、编排、能力预算与个人Gate |
| [12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) | FULL_READ：L1–5329 | COM-003/047/053/054 | 旧多人治理按DIR-001排除；个人可信入口与真实来源保留待讨论 |
| [12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) | FULL_READ：L1–5610 | COM-045/053–057/186–188 | 秘密、凭据及网络保护；不自动确定个人部署形式 |
| [12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) | FULL_READ：L1–6683 | COM-118–125；ACC-014/POR-041 | 备份、隔离还原、灾后事实恢复与切换 |
| [12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) | FULL_READ：L1–3808 | COM-065–072/077/079–084 | 可靠性目标、告警、事故与后续事项 |
| [12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) | FULL_READ：L1–6050 | COM-109–117；COM-098/103/105/108 | 发布、迁移、部署与回退；不同回退对象不合并 |
| [12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) | FULL_READ：L1–6726 | COM-126–140；MKT-010及研究证据保留关联 | 保留、归档、隐私与恢复后重放 |
| [12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) | FULL_READ：L1–4689 | COM-101–108 | 版本化配置、漂移与功能开关 |
| [12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) | FULL_READ：L1–6292 | COM-085–093；COM-073–077 | 持久任务、调度、资源准入与恢复 |
| [12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) | FULL_READ：L1–6799 | COM-192/193；COM-002/018/020/022 | 接口兼容与重复命令保护；UNKNOWN仍按领域恢复 |
| [12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) | FULL_READ：L1–5884 | COM-094–100；COM-078/087 | 数据库容量、维护与缓存重建 |
| [12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) | FULL_READ：L1–7323 | COM-227–230及验收证据关联 | 质量政策、测试证据、隔离与例外；不声称已运行 |
| [12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) | FULL_READ：L1–7839 | COM-231–236；COM-077/078/096/100 | 性能实验、预算、基线与比较；不同于运行SLO |
| [12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) | FULL_READ：L1–4957 | COM-190/191；COM-058及各域时间关联 | 统一时间、时钟观察与政策；正式WARNING与界面别名分开 |
| [12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) | FULL_READ：L1–4764 | COM-223–226/237–241 | 依赖、供应链政策、复现与产物身份 |
| [12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) | FULL_READ：L1–5846 | COM-059–061/141–143；POR-041 | 完整性规则、扫描、异常复核与受控修复 |
| [12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) | FULL_READ：L1–6948 | COM-177–185；TRD-059/POR-030 | 当前就绪、个人批准、上线执行与完成 |
| [13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) | FULL_READ：L1–5583 | COM-194–199/201/204/206/207 | 端到端系统验收及场景证据 |
| [13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) | FULL_READ：L1–5633 | COM-208/209；COM-195/196/198/200/206 | 隔离环境、确定前置及外部模拟 |
| [13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) | FULL_READ：L1–5103 | COM-194/195/198–201/203/210 | 要求追溯、覆盖与当前适用复核 |
| [13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) | FULL_READ：L1–5348 | COM-202–205/211–213 | RC验证政策与证据包；阶段／hash自依赖差异保留 |
| [13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) | FULL_READ：L1–4380 | COM-214–221；COM-117/169 | 候选退出、已知问题、剩余风险与运行准备 |
| [14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) | FULL_READ：L1–6030 | COM-001–004/018–024/248 | 导航、可信上下文与准确编号定位；搜索可选性差异保留 |
| [14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) | FULL_READ：L1–6477 | COM-063/064；COM-018–024/048 | 总览及待处理事项只聚合各域权威事实 |
| [14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) | FULL_READ：L1–6791 | COM-004–024；market关联 | 行情工作台、查询、图表与来源观察 |
| [14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) | FULL_READ：L1–6928 | COM-032–043；COM-002/015/018/020–023 | 订单、成交、资金、仓位工作台；计算不回前端 |
| [14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) | FULL_READ：L1–6263 | COM-048–052及ACC/POR/TRD相关点 | 风险、对账与Live安全操作界面 |
| [14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) | FULL_READ：L1–6318 | COM-025–031；strategy STR-014 | 策略工作台与因果诊断；观察不同于领域计算 |
| [14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) | FULL_READ：L1–3568 | COM-147–153及BKT/EXP/SHD主记录 | 历史研究、比较、滚动验证与Shadow界面 |
| [14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) | FULL_READ：L1–5087 | COM-154–165；research/ai/evolution主记录 | AI、研究与演化界面；个人Gate不自动合并 |
| [14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) | FULL_READ：L1–4626 | COM-065–079 | 运行、告警、事故、任务与容量工作台 |
| [14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) | FULL_READ：L1–5123 | COM-101–117/169/178/182/184 | 配置、发布、部署及上线界面；权限仍由正式契约约束 |
| [14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) | FULL_READ：L1–5194 | COM-003/047/053–057/188/189 | 旧多人界面排除；个人凭据、来源与安全发现分别记录 |
| [14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) | FULL_READ：L1–5631 | COM-059–061/118–146 | 完整性、备份、灾备与数据治理界面；缺后端契约不假设已有 |
| [14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) | FULL_READ：L1–5539 | COM-194–206；COM-110/169 | 系统验收、追溯、RC与证据界面 |
| [14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) | FULL_READ：L1–4730 | COM-058/191/222–226 | 时钟、运行诊断与供应链界面；标签映射差异保留 |
| [14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) | FULL_READ：L1–5721 | COM-242/243；COM-002/004/018–023/053/057/193 | 共用交互、实时状态与命令观察 |
| [14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) | FULL_READ：L1–5926 | COM-244；COM-005/007/008/019–024/228 | 语义、精度、可访问性与条件性偏好 |
| [14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) | FULL_READ：L1–6156 | COM-245/246；COM-109/115/192/231/233/236 | 浏览器、旧tab恢复与前端性能／产物；个人支持范围未选 |
| [15A](../../../V1.0/QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md) | FULL_READ：L1–3732 | 11业务模块与共性组；TRD-036/COM-202差异 | 旧实施次序和依赖；逐节表已对照，不继承里程碑／延期安排 |
| [15B](../../../V1.0/QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md) | FULL_READ：L1–5900 | 既有COM-002/046/114/192/193/227–230等 | 旧开发批次／模板／验证协议；逐节表已对应，无独立新产品功能，不执行命令 |
| [15C](../../../V1.0/QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md) | FULL_READ：L1–5680 | COM-109/247及构建／质量主记录 | 开发验证环境；不冒充个人实际部署安装器 |
| [15D](../../../V1.0/QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md) | FULL_READ：L1–7395 | COM-114/190/192/193及技术支撑 | 旧基础架构、事务与持久化实施；LOCAL_ATOMIC适配差异保留 |
| [15E](../../../V1.0/QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md) | FULL_READ：L1–2174 | market MKT-001–021 | 旧行情实施／验证对照；领域能力不重建 |
| [15F](../../../V1.0/QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md) | FULL_READ：L1–7662 | strategy STR-001–068 | 旧Runtime、指标、信号、决策实施及配置关联 |
| [15G](../../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) | FULL_READ：L1–7270 | portfolio POR-001–027；trading TRD-001–024 | 旧金融核心实施；费用、来源和幂等差异回主点 |
| [15H](../../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) | FULL_READ：L1–5945 | trading TRD-025–039；COM-043 | 旧Paper实施；费用／时间／partial性质回主点 |
| [15I](../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) | FULL_READ：L1–6457 | backtest BKT-001–034 | 旧历史回测实施；状态／hash／指标差异已定位 |
| [15J](../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) | FULL_READ：L1–5893 | experiment EXP-001–047；COM-148/149 | 旧实验与滚动验证实施；字段不拆新功能 |
| [15K](../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) | FULL_READ：L1–5641 | shadow SHD-001–024；MKT-016/EVL-001 | 旧Shadow实施；实时与恢复投递边界回主点 |
| [15L](../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) | FULL_READ：L1–5223 | evolution EVL-001–011；STR/POR关联 | 旧晋升治理实施；context／旧仓关系对照 |
| [15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) | FULL_READ：L1–6746 | account ACC-001–013；POR-028–040；COM-045–061 | 旧Live安全基础实施；身份、凭据、时钟与控制对应 |
| [15N](../../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) | FULL_READ：L1–6761 | trading TRD-040–059；COM-062 | 旧受控执行与恢复实施；测试网验证未实际执行 |
| [15O](../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) | FULL_READ：L1–7479 | research/ai/evolution及COM-166 | 旧AI研究实施与FakeAI验收对照；不把Fake结果当真实质量 |
| [15P](../../../V1.0/QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md) | FULL_READ：L1–4172 | COM-065–146/177–193/222–241 | 旧生产治理实施；构建身份等差异回主点 |
| [15Q](../../../V1.0/QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md) | FULL_READ：L1–5891 | 各工作台与COM-242–246 | 旧前端实施／验证；2h与4h长会话等差异保留 |
| [15R](../../../V1.0/QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md) | FULL_READ：L1–5936 | COM-194–221及COM-227–241 | 旧验收／RC实施；Debt、包与exact产物差异回主点 |
| [15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) | FULL_READ：L1–5824 | COM-167–185；TRD-059/POR-030 | 旧就绪／上线演练实施；预检顺序、cap及退出组合差异保留 |
| [INDEX](../../../V1.0/QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md) | FULL_READ：L1–2665 | 全部原文导航；本清单逐节对应表 | 旧索引／任务／报告导航，无独立新功能，不继承开发授权 |

### 全局收口

- 功能层级：11业务模块400点、共性248点，合计648个稳定编号。用途、来源／行号、固定提交、原归属与关联、性质、证据及未讨论状态均具备；允许共用模块级来源与个人价值说明。未因字段、私有方法、测试步骤或重复约束添号。
- 覆盖与遗漏：99份来源逐组对照，包括14系列界面、12系列配置／安全／恢复／治理、13系列验收、15系列旧实施与总基线／索引。已读原文缺失或互相不一致的契约明确留在对应点，不再以泛化“待读”标签充数；全文读取与功能提取完成不代表原规格无缺陷。
- 主要归属与重复：行情事实／策略决定／资金仓位／交易执行／账户对账分别定位；模拟共用规则在trading，各研究模块保留其独立运行／评价；研究编排、AI建议、候选演化与生产切换分开。界面只观察／发命令，共性配置、任务、来源保护、恢复与验收只引用业务事实。交界差异已记录，未自动合并或取消任何功能。
- 可讨论性：各点可从一个独立用途提出问题；未来／可选／原排除与明确要求分开。仅COM-003沿用DIR-001多人需求排除，其余具体功能未讨论。已明确的个人定位不重复申请；产品取舍、正式设计与旧技术栈采纳均未批准。
- 已知缺口：状态／hash／权限与恢复契约、原文可选性或适用范围差异、个人实际部署入口等保留在各模块C及共性分组说明／对应COM点。来源、功能提取和必要关联检查已完成；这些设计问题在选中相关题时处理，本轮不伪造解决结果。
- 验证界限：本次是文档自检，不等于独立评审、业务测试、运行恢复、用户验收或开发批准。此前新会话与本次接续只记录各自实际仓库核验，未覆盖所有恢复场景；未执行原文开发／验收命令或访问交易接口。

最终文档检查已通过：648编号唯一且各前缀连续，全部编号引用存在，各点必要元数据齐全；当前修订本地链接与模块／共性稿引用的来源行范围有效。99行当前表与原文件集合完全一致，末行数逐一匹配，每份均有详细过程台账与功能／工程对应；原迁移哈希表及详细读取／分组历史逐字保留。此结构检查结合上文逐组语义复核，不把链接有效冒充语义完整。

最终保护核验：99原路径、mode=100644、blob及字节数逐项匹配BASE与原INVENTORY，共6,948,533字节；整个V1树仍为`d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`，V1.0与V2.0相对BASE无差异，旧SCOPE不存在，git diff --check通过。已审实际修改：覆盖表与过程说明、过时进度语句、共性索引和STATE，不改产品事实、性质或批准状态。

共性最后组检查点`21365bb437e604ebecccf6aa9650963e32363324`已正常推送并按实际远端回读4文件一致，工作区当时干净，main未变。第4步文档准备标准已达到；其覆盖与全局检查点`07be8db895fe2de6148bff4ff3bc61fb7626aef5`随后已正常推送，12个变更文件按实际远端回读一致，工作区当时干净，main未变。第5步首卡准备与当前停点见下。

### 第5步首卡准备与最终停点

已在[market MKT-001](modules/market.md)保存r01首卡：建议从“行情来源与输入”开始，比较固定BTCUSDT／15m与按明确清单接入多个品种／周期；后者明确标为新建议，未篡改V1的未来性质。用户尚未选择范围或作答，未批准取舍、重编号或处理第二个产品决定。

必要原文复查：03B L109–155、313–360、1479–1528；03A L208–353；03E L267–310；04D L645–699（均BASE_SHA）。用途、可配置性、未来能力、逐组合恢复负担及交易启用分界已核；不是新增全文覆盖，也未验证交易所当前可用产品或运行容量。一次检索误用04D旧猜测文件名后，已按实际文件列表定位并读取正确文件，没有把失败查询计作覆盖。

最终导航回读还发现少量“总检查未收口／待下组”的旧进度句，已在对应模块及共性稿清理；真实设计差异保留。首卡检查与普通发布／回读完成后，以该卡向用户回执并停止。下一处为MKT-001 / r01的用户答复或其选择的其他范围，**没有剩余原文续读起点或已授权的第二项产品决定**。未来若需处理关联缺口，按实际选题定向复查，不重读重建全树。

首卡自检：13份实际修改的diff已审，648编号及引用、各点必要元数据、1746处本地链接与模块／共性来源行范围有效；恰有一张首卡，未记录用户批准。99文件路径／mode／blob／大小和V1全树再次逐项核对一致，V1.0与V2.0未变、旧SCOPE不存在，git diff --check通过。此为文档检查；本检查点的提交／推送／远端实际回读结果由最终回执报告，不在文件中预写成功。

## 本轮功能树准备覆盖（过程台账）

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`，路径为 `docs/V1.0/<原文件名>`。以下按保存次序保留读取与提取过程，当时的“未完／续读”不表示当前缺口；当前结果见上方最终覆盖表。上方历史区间仅记录历史读过，不代表本轮已提取、核验或用户确认。

目录整理自检已完成：整个 V1.0 与 BASE_SHA 无差异（tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`），99 份原文的路径、mode、blob、大小与原表及迁移前来源一致，共 6,948,533 字节；原哈希表逐行未变。V2.0 未变化，旧稿无当前工作区副本，55 处现行修改文件中的本地链接目标存在，允许路径和空白检查通过。未全量检查归档原文链接。

### 早期正文读取与提取快照

下列为早期实际回显区间与当时状态；后续各节追加直到最终覆盖表全部FULL_READ。早期区间不代表当时各文件全文已读；区间在标题或段中结束时不推定该节完整。所有文件均已定位（原清单），用户确认状态与提取核验分开；目前仅 DIR-001 方向有效，无新功能批准。

| 文件 | 本轮正文已读区间 | 功能提取／核验位置 | 仍需补查 |
| --- | --- | --- | --- |
| [00](../../../V1.0/QSP-00-开发总基线-v1.0.md) | L1–260 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [01](../../../V1.0/QSP-01-后端架构与Spring-Modulith-v1.0.md) | L220–290；450–655 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [02](../../../V1.0/QSP-02-前端架构-v1.0.md) | L1–200 | COMMON-REVIEW COM-001–003（已核实上述功能点） | 其余正文及专项关联 |
| [03A](../../../V1.0/QSP-03A-市场领域模型与模块边界-v1.0.md) | FULL_READ：L1–2164 | market MKT-001–010/017/021；正文与功能点已自检 | 全项目关联仍待第 4 步 |
| [04A](../../../V1.0/QSP-04A-Strategy-Runtime核心模型-v1.0.md) | FULL_READ：L1–2191 | STR-016–022，关联 STR-009/017/020；运行组已提取 | 04C/E 决策与状态衔接、05F 退出细则及全局关联 |
| [05A](../../../V1.0/QSP-05A-Portfolio与资金模型-v1.0.md) | FULL_READ：L1–2192 | portfolio POR-001–010；资金组已提取 | 05F、14D、15G 与全局关联 |
| [05C](../../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) | FULL_READ：L1–2361 | TRD-001–014；准入组提取并对照 15G | 05D/E、10B/C/D/E、14D 余文及全局关联 |
| [06A](../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) | L1–240 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [07A](../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) | L1–240 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [08A](../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) | L1–240 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [09A](../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) | L1–240 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [10A](../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) | L1–290 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) | L1–398 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) | L1–310 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [11B](../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) | L1–140；265–320 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [11C](../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) | L29–110；290–390 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [11D](../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) | L29–100；260–340 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) | L29–90；275–345 | 顶层地图；逐点提取未完成 | 其余正文及专项关联 |
| [14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) | L292–518 | COMMON-REVIEW COM-001–003（已核实上述功能点） | 其余正文及专项关联 |

其余未列原文件本轮正文未读，不计提取完成。第 4 步需完成全体来源对应，尤其不能以旧实施安排为名忽略其中产品能力。目录检查点 `068a1f29c7243da6b7512a32c1b17838612c0f4e` 已正常提交、推送并抓取远端逐文件回读（含旧稿删除核验），main 仍为原起点。

### market 模块与关联页面检查点

| 原文 | 本轮正文读取 | 主要功能位置 | 提取／检查状态 |
| --- | --- | --- | --- |
| [03B](../../../V1.0/QSP-03B-Binance行情网关-v1.0.md) | FULL_READ：L1–1954 | MKT-001–004/011/021 | 本组功能已提取／自检；全项目关联待查 |
| [03C](../../../V1.0/QSP-03C-Kline处理与Closed事件-v1.0.md) | FULL_READ：L1–1726 | MKT-005–007/015/016 | 本组功能已提取／自检；全项目关联待查 |
| [03D](../../../V1.0/QSP-03D-Market持久化与数据模型-v1.0.md) | FULL_READ：L1–1883 | MKT-005/006/008/010/021 | 本组功能已提取／自检；全项目关联待查 |
| [03E](../../../V1.0/QSP-03E-Market数据恢复与Readiness-v1.0.md) | FULL_READ：L1–1917 | MKT-012–020 | 本组功能已提取／自检；全项目关联待查 |
| [14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) | FULL_READ：L1–6791 | COMMON-REVIEW COM-004–024；MKT-017/018/019 原文衔接 | 本组功能已提取／自检；全项目关联待查 |
| [15E](../../../V1.0/QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md) | FULL_READ：L1–2174 | market 对照；旧 M2 安排不执行 | 本组功能已提取／自检；全项目关联待查 |

本轮累计 25/99 份正文有读取记录：7 份全文（03A–E、14C、15E），18 份部分；74 份本轮正文未读。各已读文件原先未显示的空行、代码围栏、分隔线被过滤，仅省格式不省正文。03C/03D 合并输出及 15E 曾截断，已补读 03C L1309–1726、03D L1–566、15E L941–1505，补齐实际回显缺口；标题扫描截断不计正文读取。

来源对应：03A–E 的产品能力主位置为 market；工程字段／类／SQL／测试不另立功能点。14C 的观察操作主位置为 COMMON-REVIEW，其策略、订单、成交、仓位计算仍需对应业务模块核验；多人权限引用 DIR-001 排除。15E §6–13、17、22、26 与 MKT 功能对应，其余是旧工程安排或重复说明，不是当前执行命令。MKT-017 的就绪状态示例差异、MKT-018 的恢复历史衔接保留，未裁决新模型。

未完成覆盖：market 的跨项目关联 12D/G/H/I/M/O、13A–E、14B/I/N/O/P/Q 与其余实施材料；COMMON 的本地启动、配置、保护／恢复、其他页面与治理能力；其余 10 个业务模块的细化。已读不代表用户已确认，也不代表第 4 步全量核验通过。

顶层地图检查点 `a442bf43a2b6f88f1ce83c6694f06a73f0c78e45` 已提交、推送并从远端抓取的提交逐文件回读（4 个变更路径），main 未变。当前模块检查点的发布结果以实际回执为准。

本模块本地检查：变更限于 STATE、workspace 索引／覆盖／共性稿及新 market.md；45 个 MKT/COM 编号唯一，103 处本地链接目标存在，显式引用行号未越界；对照本组原文核对含义、拆分粒度与主记录位置，未把未讨论项写成批准。V1/V2 相对 BASE_SHA 无变化，`git diff --check` 通过。这是本地文档自检，不是第 4 步全项目核验或独立评审。


### strategy 版本与配置功能组检查点

| 原文 | 本轮正文读取 | 功能提取／核验位置 | 仍需补查 |
| --- | --- | --- | --- |
| [04D](../../../V1.0/QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md) | FULL_READ：L1–2154 | STR-001–015；版本与配置功能自检 | 实验候选物化、代码修订、仓位关联及全局来源 |
| [14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) | FULL_READ：L1–6318 | STR-001–015、COM-025–027；先核对版本部分 | 信号／决策／晋升及通用交互虽已读，尚待对应组提取核验 |

本轮累计 27/99 份正文有读取记录：9 份全文，18 份部分；72 份未读。14F 分段读取并补回输出截断的 L5798–5818，仅过滤空行、围栏和分隔线。标题扫描不计正文新增覆盖。

04D 的产品能力主位置为 strategy，工程字段、存储与测试属于能力支撑；晋升批准和验证链仅引用，待 evolution 主记录。14F 的版本目录／详情／草稿操作归共性稿，版本语义归 strategy；信号、决策、晋升及其他共性要求尚未提取，不能将全文读取算作全文提取。多人角色权限按 DIR-001 排除，必要确认和正确性保护未随之删除。

market 检查点 `4e321aae79ba3521b3d758a3467eb7ee288994c1` 已提交、推送并按远端提交逐一回读 5 个变更路径；main 未变。当前仍处第 3 步，第 4 步全局覆盖未完成，无新增用户功能确认。

本功能组自检：63 个已建编号唯一，当前变更文件 103 处本地链接目标存在，strategy 引用行号未越界；按正文核对版本状态差异、草稿表单可选性和未来扩展标记。V1/V2 未变，空白检查通过；这些结果不是全局覆盖核验或用户验收。


### strategy 运行与指标功能组检查点

04A 已补读 L221–2191，与本轮已有 L1–220 合并为全文；04B 全文读取 L1–2004（两段 L1–1039、L1040–2004）。输出未截断，仅省空行、代码围栏和分隔线。

| 原文 | 功能位置 | 提取／核验情况 |
| --- | --- | --- |
| [04A](../../../V1.0/QSP-04A-Strategy-Runtime核心模型-v1.0.md) | STR-009/016–022；决策细节后续 04E 核对 | 上下文、统一运行、前置条件及多仓判断已提取；退出细则待 05F，不按早期接口伪造冲突 |
| [04B](../../../V1.0/QSP-04B-Indicator可插拔计算框架-v1.0.md) | STR-023–041，COM-009 关联 | 11 类初始指标、声明／输入／预热／结果／失败／扩展已提取；类、方法、缓存、测试为工程支撑，公式数值未裁决 |

本轮累计 28/99 份正文有读取记录：11 份全文，17 份部分；71 份未读。逐点功能仍全部未讨论，已核实的是原文能力。04A/B 的实现任务、测试与验收文字只用于功能对照，不执行其开发命令；同一能力在工程与界面材料中引用主编号。

版本与配置检查点 `f7e906afb54929227255312a1fea20a59211424c` 已提交、推送并按远端提交逐一回读 5 个变更路径，main 未变。下一组从 04C L1、04E L1 起；14F 已全文读取，待把信号／决策界面与专项核对。strategy 还需 15F 及全局关联，不是全模块完成。

本组自检：89 个编号唯一，当前 5 个变更文件的 131 处本地链接目标存在，strategy 引用行号未越界；新增点已对照 04A/B 用途、限制与工程／产品粒度，COM-009 已指向指标主记录。V1/V2 未变，空白检查通过；第 4 步仍未完成。


### strategy 信号与决策功能组检查点

| 原文 | 本轮正文读取 | 功能提取／核验位置 | 未完成关联 |
| --- | --- | --- | --- |
| [04C](../../../V1.0/QSP-04C-Signal与Signal-Edge-v1.0.md) | FULL_READ：L1–2250 | STR-042–058；补充 STR-021；COM-010/028/030 | 15F、恢复／验收／研究关联 |
| [04E](../../../V1.0/QSP-04E-Strategy-Decision与Reason-Code-v1.0.md) | FULL_READ：L1–2070 | STR-059–067；COM-011/029；补足 STR-017/019/050 | 15F、交易／退出细则及全局关联 |
| [14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) | 已全文读取，本组未重复计数 | COM-025–031；COM-018/020/022/023 补充共用操作 | 晋升 §139–179/211–214/320–327 等需 evolution 核对；权限按 DIR-001 排除；其他安全、交互与验收共性仍待全局归位 |

04C 分段 L1–1152、L1153–2250；04E 分段 L1–1050、L1051–2070。无截断，仅过滤格式行。本轮累计 30/99 份正文有读取记录：13 份全文，17 份部分；69 份未读。

已区分信号颜色、就绪、变化边沿、决策与执行；恢复的历史边沿显示不等于实时机会发送。04C/E 的 runScope 补足 04A 简例，04E 明确失败不伪装 SKIP。14F 的动作名是以 04E 为准的示例，未引入新枚举。指标与信号来源、决策证据和共性查询主位置已互相引用；尚未覆盖 15F、05F 和跨项目全部关联，不能宣布 strategy 全部完成。

运行与指标检查点 `cf2ee5291b94ac5537992e1f70719fd4e961849e` 已提交、推送并按远端提交回读 5 个实际变更路径，main 未变。后续从 15F L1 起做旧实施／验收材料对照；再进入下一业务模块，不重新建树或重复读 04A–E。

本组自检：119 个已建编号唯一，当前变更文件 165 处本地链接目标存在，strategy 显式来源行号未越界；已按正文复核信号恢复、不同决定／失败、运行隔离和界面查询归属。V1/V2 未变，允许路径及空白检查通过；全局来源、独立评审和用户验收未完成。


### strategy 旧实施材料对照与续接

[15F](../../../V1.0/QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md) FULL_READ：L1–7662，分段 L1–1500、L1501–3000、L3001–4500、L4501–6000、L6001–6999、L7000–7662，均未截断，仅省格式行。本轮累计 31/99 份正文有记录：14 份全文，17 份部分；68 份未读。历史部分计数保留为当时检查点事实，当前覆盖以此及 STATE 为准。

| 15F 原文范围 | 对应位置与性质 |
| --- | --- |
| §1–7/13–43/154–184/210–235 | STR-016–020/053/059–064；补足实时就绪再检查、无 Champion 的处理、恢复基线冲突；利润经济事实仍待 05F |
| §44–118 | STR-023–058；初始指标、评分、状态与边沿；STR-036/037/038/047 标明比早期“推荐”更明确的原文措辞 |
| §119–153/375–403/455–470/483–499 | STR-001–015/054/061；版本、冻结、运行修订与历史；测试示例与初始种子不冒充生产 Champion |
| §185–209/273–287/297–321/357–374/471–482 | STR-059–068；评估、事件、查询、一致性与恢复来源，重算／重试边界；旧多人权限按 DIR-001 排除 |
| §236–272/288–296/322–356/415–438/440–454/500–501 | 以上功能的确定性、诊断、并发、异常、性能和验收支撑；未执行业务测试；不重复建立功能树 |
| §8–12/404–414/439 | 旧工作单元、批次、目录、治理及报告安排；不执行，不生成那些文件，也不变成当前分期计划 |

新增 STR-068 记录信号推进与评估结果协调；STR-026 显式保留 04B 的失败后 SKIP 与 15F 的 Evaluation FAILED 差异。15F 明确实际 RuntimeRevision 记录，STR-009 不再将其本身列为未知；兼容迁移仍未来。所有未讨论项未变为批准。

信号／决策检查点 `df77bb0d53c68c77f86d26f8db28f07efcbfd410` 已提交、推送、按远端提交回读 5 个变更路径，main 未变。下一模块从 portfolio 的 05A L221 起续读（L1–220 已读），接 05B/05F，再查 14D 对应资金／仓位界面和 15G；05F 若确认某项退出规则主归 strategy，则补回此稿并互引，不先裁决归属。

本次收口自检：120 个稳定编号唯一，全部现行入口与工作稿 228 处本地链接目标存在，无现行旧稿链接；strategy 显式来源行号未越界，正文差异和来源强化已逐点记录。整个 V1.0 与 BASE_SHA 一致，99 份原文路径／mode／blob／大小及原始哈希表再核对通过（6,948,533 字节，tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`）；V2.0 未变，变更限于授权 12 路径，空白检查通过。仅文档自检，未做独立评审、运行测试或新会话恢复实测；全局功能覆盖仍未完成。

### 新会话恢复与 portfolio 资金／仓位组

本次新会话先核对实际仓库 `/home/pt-asky/ai/qsp`、origin fetch/push `git@github.com:ddqqbb/qsp.git`、工作区、分支和远端 HEAD：本地及实际远端 docs/replan 都是 `700ec5c730b7b31a85dc81e567bd8c103bf5687b`，无后续提交；工作区／暂存区干净，无进行中的 Git 操作和额外 worktree，main 仍为 `65506f5076deb305ad99a45ed2850a44007681ea`。依次读取要求的入口、STATE、DIR-001／GOV-004、地图与本轮覆盖，从 05A L221 续读。只记录此次实际恢复成功，不扩大为所有恢复场景均已验证。恢复 HEAD 不是原文来源；仍用本节固定的 `2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`。

| 原文 | 本轮正文读取 | 提取位置 | 未完成关联 |
| --- | --- | --- | --- |
| [05A](../../../V1.0/QSP-05A-Portfolio与资金模型-v1.0.md) | FULL_READ：L1–2192；本次补读 L221–1250、L1251–2192 | POR-001–010；资金隔离、分配、预留、快照、对账边界 | 精确盈亏、交易准入、UI 与全局关联 |
| [05B](../../../V1.0/QSP-05B-独立Position生命周期-v1.0.md) | FULL_READ：L1–2477；分段 L1–1250、L1251–2477 | POR-011–022；STR-010/016 旧版本持续管理与上下文关联 | 05F、14D、15G、交易／账户和全局关联 |

正文输出仅省空行、围栏和分隔线，无截断；05A L29–220 为新模块归属／资金身份关联必要复核，不重复计数。恢复时一次合并工作稿与标题扫描输出截断，所需入口和工作稿已通过独立回显核实；标题扫描不计正文覆盖。本轮累计 32/99 份正文有记录：16 份全文、16 份部分、67 份未读。

05A §1–65/68/70/72–93 对应 POR-001–010；05B §1–60/62–65/68–96 对应 POR-011–022 与 STR-010/016/020。其余表／字段／方法、测试、实施任务和完成报告作为上述能力支撑，未执行旧开发指令。资金不足限制新买入，旧版本持续退出、不可卖尾量和仓位身份均保留；未选择新的首版范围、技术架构或退出归属。

下一处原文：05F L1，随后 14D 对应资金／仓位界面和 15G；05F/14D/15G 本轮正文未读，不能把历史阅读或标题扫描算作已提取。其余 8 模块和共性能力、第 4 步全局覆盖／重复／可讨论性检查仍未完成；第 5 步首卡未生成。剩余普通操作沿 GOV-004 授权继续。

本组文档自检：142 个功能编号唯一，265 处现行入口／工作稿本地链接目标存在，portfolio 显式原文行号未越界；对照资金／仓位正文检查归属、条件项和旧版本持续退出关系。V1/V2 与 BASE_SHA 无差异，变更仅授权 5 路径，空白检查通过。未做业务测试、独立评审或用户功能确认；发布结果以实际远端回执为准。

### portfolio 盈亏、strategy 退出与资金／仓位界面

| 原文 | 本轮正文已读区间 | 功能提取／核验 | 剩余关联 |
| --- | --- | --- | --- |
| [05F](../../../V1.0/QSP-05F-PnL与Profit-Exit-v1.0.md) | FULL_READ：L1–3047，分段 L1–1070、L1071–2120、L2121–3047 | POR-023–027，补充 POR-003/007/013–015/021；STR-069–076，补充 STR-004/020/064 | 05D 手续费、15G、各执行模式与全局关联 |
| [14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) | PARTIAL：L1–1287；2731–2934；2995–3133；3364–3385；3767–3942；4403–4444；4534–4774；4996–5055；5366–5401；5463–5490；5640–5667；5833–5956；6441–6928 | COM-032–035；补充 COM-014/018/020/022/023；资金／仓位原文关联自检 | 最早未读 L1288；订单／成交／意图／执行请求、恢复、跨实体链路与安全交互专项仍未提取，不能仅凭验收条目宣称完成 |

以上原文输出未截断，仅省格式行。本轮累计 34/99 份正文有记录：17 份全文、17 份部分、65 份未读。05F §6–7/69–72 明确 portfolio 统一经济计算，strategy ExitPolicy 组合估值与信号，交易模块不另算一套；三种正式退出、五种未来策略线索各保留讨论定位，未批准采纳。05F §84–88 已正式替代 05A 利用率候选分母，14D §20–22 一致；不是待用户裁决的原文矛盾。14D 的 TRAILING_PROFIT_PROTECTION 示例须适配 05F 正式 TRAILING_PROFIT，DUST 显示不等于新增状态。

05F §1–110/113/115–120 的产品能力已对应 POR／STR；其余存储结构、事件、测试、验收、旧实现与报告作为已有能力证据，不执行命令。14D §1–15/524–525 全链边界已读，但后文交易与治理细节尚未核对；§16–65/189–206/355–358 对应 COM-032–035，所列筛选、同步、时间、精度、复制与可访问性并入共性既有编号；所列测试仅对照资金／仓位行为，不计业务测试通过。

资金／仓位检查点 `62cce3f714596a5273c8321f8e1597361154e347` 已正常提交／推送并抓取远端逐文件回读 5 个变更路径，main 未变。下一处 15G L1；之后 trading 从 05C L221 和 14D L1288 的未读区间继续。第 3 步剩余模块／共性、第 4 步全局检查仍有缺口，第 5 步未生成首卡；剩余授权与最终停点不变。

本组自检：159 个稳定编号唯一，295 处本地入口／工作稿链接目标存在；明确链接来源的行号边界检查及新增原文出处人工对照通过。5F 盈亏／退出和 14D 相关界面已检查主记录与重复边界，其他原文未读部分保持缺口。V1/V2 未变，授权 6 路径与空白检查通过；未执行业务测试、独立评审或用户验收。

### portfolio 的 15G 对照

[15G](../../../V1.0/QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.0.md) FULL_READ：L1–7270，分段 L1–1250、L1251–2500、L2501–3850、L3851–5155、L5156–6400、L6401–7270。输出未截断，仅省格式行。本轮累计 35/99 份正文有记录：18 份全文、17 份部分、64 份未读。

| 15G 范围 | 本次对应与限制 |
| --- | --- |
| §1–6/12–90 | POR-001–020/023–027；资金口径、名额与原子准入、仓位状态和来源，补核 PENDING_ENTRY 创建时点 |
| §91–162/174–175/231–249/263/267–270/323–337 | trading 意图／准入／请求／订单／Fill／Fee 与恢复边界已读，独立功能尚未提取；资金／仓位端关联补入 POR-004/005/013/020/026；下一模块须对照，不重复整份阅读 |
| §163–173/176–204/282–300 | POR-005/020/023–026；Fill 同事务或显式恢复标记，比例成本释放、费用补全、真实结算与 closed close 正式估值 |
| §205–230 | STR-020/069–071、POR-014/015/016；三种退出、峰值恢复与旧版本上下文，无新增退出模式 |
| §250–266/271–281/301–379/390–414/418–426/429–430 | 已有能力的守恒、精度、权限边界之外的个人保护、诊断、测试与验收证据；Live 上限权威须再核对 10E；不是业务测试通过或全局覆盖完成 |
| §7–11/380–389/415–417/427–428 | 旧 M4 范围、批次、目录、命令和报告安排；不继承其当前阶段，不执行、不生成指定实现文件，不据此删掉旧稿后续能力 |

15G 确认 05F 的成本利用率口径；将比例成本释放、accepted CLOSED close 估值和活动仓位计数写得更明确。预留状态示例 ACTIVE 明确服从 05A，不制造第二套枚举。已补记 UNKNOWN 不盲释资金、Fill 先于 Ack、缺 Fill 不造仓位、费用补全不改原始事实；完整订单／费用／账户恢复流程仍待对应模块。

盈亏／退出检查点 `e6c9c8561630550fa30edeb1d66969530a0a7ee1` 已提交／推送，6 个变更路径按远端提交回读通过，main 未变。下一原文为 trading 的 05C L221；接 05D/E、10C/D/E 与 14D 最早未读 L1288（跳过本轮已读区间）。15G 本身无正文缺口，但 trading 功能提取未完成；其余模块／共性、第 4 步、第 5 步仍未完成。

本组自检：159 个稳定编号唯一，309 处现行入口／工作稿本地链接目标存在，新增 15G 来源行号未越界；逐点对照明确强化、边界及仍未提取的 trading 内容。V1/V2 与 BASE_SHA 无差异，授权 5 路径和空白检查通过；未执行业务测试或用户验收。

### trading 意图与准入组

[05C](../../../V1.0/QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md) FULL_READ：L1–2361；本次从 L221–1550、L1551–2361 补读，并为归属／映射复核 L20–221，不重复计数。TRD-001–014 记录意图、准入、规则规范化、原子开平仓、拒绝不补买、稳定请求、通知与查询。[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) 新增读取 L1838–2375（§111–157），对应 COM-036–038 的意图／执行请求观察和跨实体因果图／时间线；其余区间沿上表，无重复提取。两份新增正文回显未截断，仅省格式行。

15G §91–130/231–249 对照 TRD-001–014，§131–204 的订单／Fill／Fee 已读但仍待 05D 核对后提取。05C 不因资金恢复自动补买被拒绝的旧 BUY，退出恢复不重造 StrategyDecision；Live 默认关闭与非 Live 隔离、退化退出的可信条件分别保留。05C 的 kill switch 未来线索须与 10D 正文核对，未直接判为当前延期；其允许补偿的准入描述与 15G 同事务要求并列，未裁决实现。

本轮累计仍 35/99 份正文有记录：19 份全文、16 份部分、64 份未读。05C §1–92 的功能主记录为 trading，资金／仓位／PnL 和策略退出主记录互引；表／私有方法、测试、任务和验收不无限拆号，不执行业务命令。14D 交易相关 UI 仅已读组提取，后续订单／恢复仍有缺口。

15G 检查点 `babe9e914763f15a8a49571cc6bc814bb5f6acd8` 已提交、推送并按实际远端提交回读 5 个变更路径，main 未变。下一处原文为 05D L1；再接 05E、10C/D/E 和 14D 未读段。第 3 步其余 7 模块与共性、第 4 步、第 5 步仍未完成，普通操作授权沿用。

本组自检：176 个编号唯一，346 处现行入口／工作稿本地链接目标存在，新增 trading 来源行号未越界。逐点核对 05C／15G 及已读 14D 的职责和原文强弱差异；V1 全目录与 BASE_SHA 无差异，99 份原文路径／mode／blob／大小和原始哈希表再次核验一致（6,948,533 字节，tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`），V2 未变。变更仅授权 6 路径，空白检查通过；未做业务测试、独立评审或用户功能确认。

### trading 订单、成交、费用与精确续读

[05D](../../../V1.0/QSP-05D-Order-Fill与手续费模型-v1.0.md) FULL_READ：L1–2468，分段 L1–1250、L1251–2468；对应 TRD-015–024 并补核 TRD-012/013 与 portfolio，15G 已读内容一起对照。[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) 本次补读 L1288–1837、L2376–2730，对应 COM-039–042；均未截断，仅省格式行。

**14D 累计实际覆盖**：L1–2934；L2995–3133；L3364–3385；L3767–3942；L4403–4444；L4534–4774；L4996–5055；L5366–5401；L5463–5490；L5640–5667；L5833–5956；L6441–6928。最早未读 L2935（§207 Order / Fill / Position Market Context）；其余间隙未读，不能因验收部分已看就宣称全文核验。

05D §1–63/66/68–93 对应 TRD-012/015–024、POR-004/005/012/013/020/023–026；其他存储结构、指标、测试、任务、验收和报告为已列能力支撑，不执行旧命令。15G §131–204/263/267–270/323–379/390–414/418–430 中相关订单、成交、费用、恢复与金融一致性已对照本组；旧 M4 的 fake/test 限制不变成本轮功能范围裁决。05D §33 的明确 fallback policy 与 05F／15G 最终费用就绪要求的适用关系保留待查，不自行选择兜底估值。

本轮累计 36/99 份正文有记录：20 份全文、16 份部分、63 份未读。已建 market 21、strategy 76、portfolio 27、trading 24、共性 42 点；均为提取和讨论定位，无新增功能批准。COM-041/042 仅记录 14D 的条件恢复／取消入口，10C 正式能力及完整交互治理尚未核验。

trading 准入检查点 `e0fa9e9e3d4f533d5a895121664aad6193808843` 已正常提交／推送并回读远端 6 个变更路径，main 未变。此次按上下文容量保存部分完成；**下一原文为 05E L1**，然后 10C/D/E；14D 续 L2935，跳过上述已读区间。其他 7 模块、完整共性、第 4 步全局覆盖／重复／可讨论性核验和第 5 步首卡均未完成。剩余授权不变，不另建交接文件，不重复请求普通操作许可；最终仍在前四步准备达标后的首卡停下等用户选择或回答。

本次收口自检：190 个稳定编号唯一且各前缀连续，现行单点引用均有定义，368 处本地入口／工作稿链接目标存在；新增 trading／共性明确链接来源行号未越界，并按已读正文核对用途、条件项与未决边界。检查脚本起初未处理旧的无链接来源行，修正为仅检明确链接后通过，未将脚本限制误当文档错误。V1/V2 仍与 BASE_SHA 无差异，99 原文哈希／mode／大小完整核对见上一组实际记录；本组仅授权 6 路径，空白检查通过。全局第 4 步、独立评审和用户验收未做，不能以本地文档自检冒充完成。


### trading Paper 会话与模拟执行组

本次接续先核验本地仓库、origin fetch/push、分支、HEAD／跟踪引用、实际远端、工作区／暂存区及进行中的 Git 操作。本地和远端均为 `8c66b39b36615a5c27c9cbe28b6489d394f265ad`，main 仍为 `65506f5076deb305ad99a45ed2850a44007681ea`，工作区和暂存区干净，无额外 worktree 或操作锁；未发现未知提交或并发写入。按 STATE／本台账恢复 05E L1；不把本次接续核验写成另一种新会话恢复实测，也不改原文来源提交。

| 原文 | 本次正文读取 | 对应功能与限制 |
| --- | --- | --- |
| [05E](../../../V1.0/QSP-05E-Paper-Execution-v1.0.md) | FULL_READ：L1–2219，分段 L1–1100、L1101–2219；第二段合并标题扫描输出中间截断后补读 L2060–2125 | TRD-025–039；订单、资金、退出与幂等复用既有主编号；COM-043 |
| [15H](../../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) | FULL_READ：L1–5945；分段 L1–1557、L1558–3059、L3060–4542、L4543–5945，无截断 | TRD-025–039、COM-043；明确停止／含费预算、价格、模型与来源；共用金融链不重复造点 |
| [14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) | 新增 L2935–2994、L3134–3363，无截断 | COM-015/038/043；§228–248 的 Live 安全／风险／恢复关联已读，完整归位仍待 10C/D/E |

仅省空行、围栏和分隔线。14D 累计：L1–3385；L3767–3942；L4403–4444；L4534–4774；L4996–5055；L5366–5401；L5463–5490；L5640–5667；L5833–5956；L6441–6928，最早未读 L3386。累计 38/99 份正文有读取记录：22 全文、16 部分、61 未读；market 21、strategy 76、portfolio 27、trading 39、共性 43，共 206 点，全部只作定位，无新功能批准。

05E §1–89/108、15H §1–6/10–178/230–291/365 的能力已对应 Paper 组及现有金融链；05E 其余测试／任务／报告、15H §7–9/179–229/292–364 的批次、架构、确定性演示、测试、需求与验收对照作为能力证据，不执行原开发命令或新建其指定管理文件。演示只属于隔离测试／验收支撑，不生成生产行情注入功能。15H 的旧 M5 禁止 Live 不能推成产品永久禁止 Live；未来模型保留原性质，未决定当前采用。

订单／成交／费用检查点 `8c66b39b36615a5c27c9cbe28b6489d394f265ad` 已在前次发布，本次远端 HEAD 复核一致。下一处 10C L1，接 10D/E；14D 续 L3386 并跳过已读段。第 3 步其余 7 模块及共性、第 4 步全局检查、第 5 步首卡仍未完成；剩余授权和最终停点不变。

本组自检：206 个稳定编号唯一且各前缀连续，402 处现行入口／工作稿本地链接目标存在，单点引用均有定义、trading／共性显式来源行号未越界。已核对 Paper 停止、启动、含费预算、来源冻结与既有经济主记录，无重复金融算法编号。V1/V2 与 BASE_SHA 无差异，变更限于授权 7 路径，空白检查通过；这是文档自检，未执行业务测试、独立评审或第 4 步全局验收。


### trading Live 下单、私有通道与订单恢复组

[10C](../../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) FULL_READ：L1–5864，分段 L1–1200、L1201–2500、L2501–3900、L3901–5864；末段合并输出截断后补读 L5180–5320，完整补齐实际缺口，其余仅省格式行。[10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) 为 UNKNOWN 关联新增 L1707–1825，累计 L1–398；L1707–1825，其余未读。14D 未新增读取，最早未读仍 L3386。

10C §1–269/364–374/378 的执行、恢复、时间／凭据／环境、诊断、资源约束已对应 TRD-040–048、COM-044–046 及补核 TRD-007/008/012/016–019/021–024、POR-004/012/013/020/023–026；重复资金／订单规则保留主编号。§270–363/375–377 的测试、任务、验收与报告作已有能力的证据，不执行原命令、不声称测试通过。10C 明确 MARKET 数量政策、一次自动 placement、确认查无仍不自动补单；私有事件先持久且旧事件携带新 Fill 仍应用。10B §94–100 仅补核有界确认／孤儿订单不自动认领，不代表完整账户模块提取。

原文 API／transport 建议按固定来源记录，未作当前 Binance API 兼容性验证。Fill 唯一键在 10C §193 与 §353 的账户维度措辞保留待核；05D 费用 fallback 与最终结算关系仍未解决。14D 条件恢复／取消入口已有 10C 正式能力依据，具体安全动作矩阵和剩余交互仍待 10D/E 与页面余文。

累计 39/99 份正文有读取记录：23 全文、16 部分、60 未读；market 21、strategy 76、portfolio 27、trading 48、共性 46，共 218 点。Paper 检查点 `821d596e1e999a7d5d5774a977843e2aedd7df01` 已正常提交、推送、抓取后回读 7 个变更路径，工作区当时干净、main 未变。

下一处为 10D L1，接 10E；14D L3386 起跳过已读段。第 3 步其余 7 模块／共性、第 4 步全局检查与第 5 步首卡仍未完成；剩余授权和最终停点不变。

本组自检：218 个稳定编号唯一且连续、单点引用均存在，428 处本地链接目标存在；trading／共性显式链接来源行号未越界，新增出处已按正文核对。一次扩大行号脚本范围误把旧 market 同行多来源行号归给首链接，已限定检查本组适用文本后通过，不据此修改旧来源。V1/V2 与 BASE_SHA 无差异，授权 6 路径、空白检查通过；未做业务运行、独立评审或全局第 4 步验收。


### Live 运行控制与交易工作台余文核对

[10D](../../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) FULL_READ：L1–5113，分段 L1–1400、L1401–2750、L2751–4050、L4051–5113，无截断。TRD-049–058 提取基础控制、按动作最严格限制、分级紧急停止、自动 trip、事故、显式恢复、维护、启动／故障屏障及受管订单取消计划；个人操作记录与运行观察 COM-047/048，COM-003/031 关联多人排除和 AI 建议边界。

[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) 已补齐 FULL_READ：L1–6928；本次只补 L3386–3766、L3943–4402、L4445–4533、L4775–4995、L5056–5365、L5402–5462、L5491–5639、L5668–5832、L5957–6440，均无截断，仅省格式行。结合既有覆盖，交易 UI 主记录 COM-032–043；共用命令、原行情定位、筛选、精度／时间、同步、可访问性、上下文与隐私补核 COM-002/015/018–024/038/039/045/048。10C/D 已补证恢复／取消正式能力；风险／账户／完整性／Job 的语义尚需 10E/10B/12O/12H，不把 FULL_READ 当所有关联已核验。

10D §1–236/327–334/338 对应上述能力及既有 trading／common；§148–153 的 VIEWER/LIVE_OPERATOR/LIVE_ADMIN 按 DIR-001 排除，未连带删除原因、可信来源、密钥保护、个人确认与审计。§237–326/335–337 的测试、任务、验收和报告仅作对应支撑，未执行。14D §1–456 的业务观察与操作对应已有主编号，§457–525 的测试、需求、实施、报告、验收按同组对照，不新增管理文件／私有方法功能。14D 的孤儿／外部活动不自动归当前 Champion、未知 HTTP 结果不重发新键均已补记。10D §179–181 将 PnL 风控留给专项，下一份 10E 必须查，不能据此裁决取消。

累计 40/99 份正文有读取记录：25 全文、15 部分、59 未读；market 21、strategy 76、portfolio 27、trading 58、共性 48，共 230 个稳定讨论定位点。Live 执行／通道／恢复检查点 `880fa24cd0d48035deb4c773d7653627290967a7` 已正常提交／推送并回读远端 6 个实际变更路径，工作区当时干净，main 未变。

本次容量收口：**下一原文为 10E L1**（6136 行，本轮未读）；之后 account 的 10B L399 起，跳过已读 L1707–1825，再核对应运行页面与旧实施资料。05E/15H/10C/10D/14D 本次已完成正文及以上功能组的实际提取，不机械重读。第 3 步仍有 Live 风险、其余 7 模块及完整共性；第 4 步全局覆盖／重复／可讨论性检查未完成，第 5 步无首卡，无新功能批准。仍沿 GOV-004 完成剩余五步及普通检查点，最终在准备达标后的首卡停下等用户；不新增交接文件，不申请重复授权。

本次收口自检：230 个稳定编号唯一且前缀连续，现行单点引用有定义，452 处本地入口／工作稿链接目标存在；trading／共性显式链接来源行号未越界，新增运行控制和交易交互按正文核对。工作稿同时使用三级／四级标题，编辑脚本命中保护停止后已修正匹配并完成检查，无丢失原段。V1.0 全目录与 BASE_SHA 无差异，99 原文路径／mode／blob／大小及原始哈希表逐项一致，共 6,948,533 字节（tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`）；V2.0 未变，旧稿不存在，变更限授权 6 路径，空白检查通过。未做独立评审、业务运行或全局第 4 步验收；本次核对不扩大此前恢复实测的适用范围。


### Live 风险政策、预算与资金保护组

本次接续已核验实际仓库、origin fetch/push、docs/replan 分支、工作区／暂存区、worktree 与 Git 进行中操作；本地 HEAD、跟踪引用和实际远端均为 `79982e6b3be3cc6af7c72d0e98f5dc4b19a37460`，main 为 `65506f5076deb305ad99a45ed2850a44007681ea`。工作区和暂存区干净，未发现未知提交或并发改动。按入口／STATE／GOV-004／DIR-001 与本台账续接 10E L1；仅记录此次实际核对，不新增另一种恢复场景的实测结论，原文来源 SHA 不变。

[10E](../../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) FULL_READ：L1–6136，分段 L1–1350、L1351–2750、L2751–4200、L4201–6136；末段输出截断后补读 L5480–5565。格式过滤中单独的公式减号 L1628 已另行回显核实，并收紧后续过滤为只省三字符以上分隔线，未省略公式语义。正文全部补齐，不以标题计覆盖。

POR-028–040 提取政策草稿／版本、变更激活、整体与品种风险、日活动、风险预留／跨日恢复、日损失、HWM 回撤、可选未实现亏损、快照解释、预警与硬超限保护；COM-049/050 为风险观察和政策预览审阅。TRD-003/004/006/009/042/054/056 补充风险步骤、独立守卫、原子预留、发送前当前政策、启动与 ReArm 关联，已有资金／仓位／订单／退出／运行状态机不另造编号。10E §245–246 原推荐归属 portfolio＋trading，与地图一致，不批准新架构。

10E §1–308/417–420/424 对应上述能力与既有主编号；§309–416/421–423 的测试、任务、验收与报告仅作为同组能力支撑，未执行开发或测试。原文未来／非目标（资本增减与 HWM 重设、自动清仓／止损、杠杆衍生品、VaR／相关性／Kelly、跨账户净额等）保留其性质，不自动成为产品取消决定；相关实际外部现金流扩展引用 POR-027。多人角色分权按 DIR-001 排除，个人原因／确认／审计不删。§4 不做 AI-generated Live limits 与 §208 AI 可建议 DRAFT 的精确边界待 AI 专项核对，未擅自批准自动限额生成。

本组明确 10E ACTIVE risk policy 是 Live 仓位上限权威、外部余额不增加 QSP 容量、两类预留有别、UNKNOWN 不盲释、真实 Fill 优先、UTC 跨日／迟到事实可恢复、换政策不清 HWM／锁定。14D 已读风险预留／快照／保护已对应，10B 完整账户和运行页面尚未核完。累计 41/99 份正文有记录：26 全文、15 部分、58 未读；market 21、strategy 76、portfolio 40、trading 58、共性 50，共 245 点。

前组 `79982e6b3be3cc6af7c72d0e98f5dc4b19a37460` 已发布，本次实际远端核验一致。下一处原文 **10B L399**，跳过已读 L1707–1825；之后对应运行页面与旧实施资料。第 3 步其余 7 模块／完整共性、第 4 步全局覆盖／重复／可讨论性、第 5 步首卡仍未完成，普通操作授权及最终首卡停点不变。

本组文档自检：245 个稳定编号唯一且连续、单点引用均存在，476 处现行本地链接目标存在；新风险点及 trading／共性显式来源行号未越界，并对照正文核实来源语义。V1/V2 与 BASE_SHA 无差异，变更限授权 6 路径，空白检查通过；未执行业务测试、独立评审或第 4 步全局验收。


### account 账户事实、对账与实盘就绪组

[10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) 补齐 FULL_READ：L1–5997；新增分段 L399–1706、L1826–3200、L3201–4450、L4451–5300、L5301–5997，均无截断，仅省空行／围栏／分隔线。为首次建立 account 主稿及核对 UNKNOWN 与 10C 的恢复关系，必要复查 L1–398、L1707–1825，不重复增加覆盖。

ACC-001–013 提取真实账户绑定、不可变快照、连接／新鲜度／交易所许可、启用基线、有界对账运行与证据、增量游标、真实事实修复、受管资产覆盖、外部活动、只读查询通道、按动作就绪及启用预检；COM-051/052 为账户／对账观察，COM-048 补预检证据。已建 TRD-006/022/049/056 与 portfolio 补核，订单／Fill／Fee／资金／控制不重复建点。

10B §1–244/353 的能力与非目标对应 account、既有 trading／portfolio／common；§245–352 的测试、架构、性能、实施、验收和报告仅作为能力证据，未执行。私有流与真实执行的“后续”已由已读 10C 承接，不按旧 10B 阶段删掉；API 密钥 UI／存储、共享账户资产归属、跨账户净额及其他原非目标保持原性质，不冒充新产品取消决定。账户不是多人用户管理，专用交易所账户要求也不意味着多角色分权。

仍待核：10B §27 每次成功读取新快照与 §210 hash 唯一示例；§183–186 可选 startup reset 与 10D 启动屏障适用关系；10B/10C Fill identity 的账户／品种维度；05D 费用 fallback 与最终结算关系。10B §143 行情枚举示例按 03E 正式语义适配，§66 ABANDONED 不扩成 §64 正式状态，§198 已明确失败后新 run；均未裁决新模型。

累计仍 41/99 份正文有记录：27 全文、14 部分、58 未读；market 21、strategy 76、portfolio 40、trading 58、account 13、共性 52，共 260 点。Live 风险组 `24ef71acac1c216db057b78f4df5d0ff1547ddfe` 已正常提交／推送、抓取后逐文件回读 6 个变更路径，工作区当时干净、main 未变。

下一处 **15M L1**（6746 行，旧 Live Safety Foundation），再接 15N L1（6761 行，Controlled Live）及 14B/I 完整运行页面。上述文件仅定位文件名／行数，15M 标题扫描不计正文覆盖。第 3 步其余 6 模块／完整共性、第 4 步全局检查与第 5 步首卡仍未完成，剩余授权与最终停点不变。

本组自检：260 个稳定编号唯一且连续，现行单点引用有定义，504 处本地入口／工作稿链接目标存在；account／trading／共性显式来源行号未越界，新增出处与正文已对照。99 原文路径／mode／blob／大小及原始哈希表逐项一致，共 6,948,533 字节，V1 tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`；V1/V2 与 BASE_SHA 无差异，旧稿不存在。变更限授权 7 路径（含有实质内容的新 account 稿），空白检查通过；未做独立评审、业务测试或全局第 4 步验收。


### 15M 身份、凭据、账户、控制与时钟功能组（部分）

[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) **PARTIAL：L1–2910**。本次分段 L1–1500、L1501–2300、L2301–2690、L2691–2910，均无截断；只省格式行。为确定组边界另看 L2690–2725，不增加覆盖；§168 及后续标题扫描不计正文，L2911–6746 仍未读。没有完成全份旧实施、测试／验收关联。

| 已读范围 | 本次提取／对应 | 限制与剩余 |
| --- | --- | --- |
| 开头／§1–9，L1–529 | 事实与权限分离、原职责／旧 M10 阶段约束 | 旧 M9_ACCEPTED／批次／风险级别／禁止当期下单均不继承为当前指令或产品取消决定 |
| §10–46，L534–1159 | COM-053/054；COM-003 多人排除、COM-047 历史真实来源 | OIDC／DEV_STATIC 是原 production/dev 假设，不改变 DIR-001 个人本地定位；12A/B 待核，未批准认证技术。角色授予／目录／分权不新增个人功能 |
| §47–78，L1164–1583 | COM-055–057；COM-045 秘密引用／用途有界读取、来源隔离 | 元数据／健康、轮换／停用、脱敏与连接／诊断保护；不是创建凭据或调用服务的授权，12B 细则待查 |
| §79–102，L1588–1948 | ACC-001–012；TRD-022 既有恢复关联 | 所有权／run 状态示例服从 10B，修复仍经真实事实；没有解决快照 hash 唯一性和 Fill identity 未决 |
| §103–136，L1952–2468 | TRD-007/049–056、COM-047/048 | §113–114 确认可选启动 reset 与显式政策例外，和临时启动屏障分别记录；ReArm 不直接 enable 或 arm Guard |
| §137–148，L2473–2663 | TRD-059 最终副作用屏障 | Guard BLOCKED/ARMED 与控制／就绪分开；正式 arm 授权须 10F/15N 后续，旧 M10 不可 arm 是阶段约束，不裁决整个产品 |
| §149–167，L2668–2907 | COM-058 时钟健康、采样、跳变与限制 | COM-044 的交易所签名时间是关联而非第二套时钟；12M 详文／15N 执行关联待核 |

账号组 `ddc462893ac3e88a987638936a532ca20cebefe6` 已正常提交／推送、抓取后按远端提交回读 7 个变更路径，工作区当时干净，main 未变。累计 42/99 份正文有记录：27 全文、15 部分、57 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 58，共 267 个稳定定位点，全部具体功能仍未讨论。

本次按容量保存部分成果，**下一原文 15M L2911，§168 M10-W08 — LiveRiskPolicy**，然后余文至 L6746、15N L1、14B/I 页面；已读组不机械重读。剩余 6 模块／完整共性、第 4 步全局覆盖／重复／可讨论性与第 5 步首卡仍未完成。继续沿 GOV-004 普通检查点授权，不新增交接报告、不申请重复授权；前四步达标后才呈现首卡并停等用户，不自行确认取舍。

本组收口自检：267 个稳定编号唯一且连续，单点引用均存在，515 处本地链接目标存在；account／trading／共性明确来源行号未越界，新保护组用途／性质／原文依据已对照。99 原文完整哈希／mode／大小核对见本次上一组实际记录，本组 V1/V2 仍与 BASE_SHA 无差异，变更仅授权 6 路径，空白检查通过。旧多人治理未重新纳入，未读余文、基础专项和全局关联明确留缺；未做业务运行、独立评审、第 4 步全局验收或其他恢复场景实测。


### 15M 风险、完整性、就绪与后续验收对照

本次接续核验实际仓库／origin、docs/replan、工作区／暂存区、worktree、Git 操作状态，本地 HEAD／跟踪引用／实际远端均为 `c48fc1a7f155f86d2f5a1a57df31495f19d22779`；main 仍为 `65506f5076deb305ad99a45ed2850a44007681ea`。无未知改动、未知提交或并发写入迹象。仅记录本次实际核对，不扩大其他恢复场景；固定原文来源仍为 `2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`。

[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) 补齐 **FULL_READ：L1–6746**。新增 L2911–4300、L4301–5535、L5536–6100、L6101–6746；第二段输出中部截断，已补读 L5036–5099。末段联合输出只截断其后的共性稿内容，原文至 L6746 完整可见；只省空行／围栏／三字符以上分隔线，公式单独减号保留。为规则语义复核再次读 §209–230、§315，不重复计覆盖。

| 新读范围 | 提取／对应 | 限制与后续 |
| --- | --- | --- |
| §168–208，L2911–3401 | POR-028–040、TRD-009/042 | 不新增重复风险编号；状态示例服从 10E，M10 不具真实下单是旧阶段边界 |
| §209–230，L3406–3723 | COM-059 检查、COM-060 异常复核、COM-061 原职责修复与验证；TRD-052 限制 | 只读扫描、有界来源、INDETERMINATE 不假健康；目录的 FIN/TRD/RSK/OPS 编号不当本功能树编号，12O 详细能力仍待查 |
| §231–257，L3727–4113 | ACC-012/013，COM-048 | 仍为原就绪／预检模型，加入凭据／时钟／风险／完整性／Guard 来源、时效与分动作结果；不产生执行授权 |
| §258–299，L4118–4810 | TRD-052/053/056；COM-002/046/048/055/058–060 | 直接事实检测、健康层级、持久重启、有类型命令、观察矩阵；字段／指标／端点不逐个新增功能。14E/K 等完整界面关联未读 |
| §300–349，L4814–6491 | 对应已有账户／风险／交易／凭据／时钟／完整性能力 | 测试／需求／任务／演示／退出／报告只作原文证据，§315 入口安全与 §316 缺失凭据保护补入 COM-045/055/057，未执行测试、开发或 M10 验收 |
| §350，L6496–6746 | 复核事实／权限、保护／恢复、最终执行边界 | 保留原阶段限制，未把旧任务表或开发命令继承为本轮工作，未作产品决定 |

累计 42/99 份正文有记录：28 全文、14 部分、57 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 61，共 270 个稳定定位点。此前 15M 部分组 `c48fc1a7f155f86d2f5a1a57df31495f19d22779` 已推送并回读 6 路径；本次检查点结果由实际发布回执提供。

下一原文 **15N L1**（6761 行），接 14B/I；其余 6 模块／完整共性、第 4 步全局检查及第 5 步首卡未完成。10B 快照 hash 唯一性、10B/C Fill identity 和费用 fallback 未在 15M 解决；12A/B/M/O 详文及完整前端／配置／恢复／安全／验收关联继续留缺。沿 GOV-004 完成剩余授权，前四步达标后仅呈现首卡并停止，不新建交接报告。

本组自检：270 个稳定编号唯一且连续，单点引用均有定义，531 处本地链接目标存在；account／trading／共性显式来源行号未越界，新出处已按正文核对并修正章节／行号。V1/V2 与 BASE_SHA 无差异，变更限授权 7 路径，空白检查通过；未做独立评审、业务运行或第 4 步全局验收。


### 15N 受控实盘执行、恢复与测试网证据组

[15N](../../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) **FULL_READ：L1–6761**；分段 L1–1000、L1001–2300、L2301–3600、L3601–4900、L4901–6000、L6001–6761，均完整无截断，只省格式行。来源仍为 BASE_SHA，不用本次恢复 HEAD。

| 范围 | 本轮对应 | 说明 |
| --- | --- | --- |
| 开头／§1–23，L1–748 | TRD-012/015/016/021/040/059 | 职责、保守结果分类、旧阶段与非目标；不自动取消后续投产／高级执行，也不继承旧 M11 开发命令 |
| §24–76，L753–1633 | TRD-008/040–045、COM-044/045/058 | 市价数量／规则／费用保护、签名时间、限流和通道；当前官方 API 兼容性未验证 |
| §77–113，L1638–2215 | TRD-012/016/021/042/049–059；POR 预留与待入／退 | 稳定身份、先持久化、一次 placement、最终边界竞态、控制改变仍接真实事实 |
| §114–168，L2220–3054 | TRD-017/021/022/043/056、ACC-005–012 | 有界 confirmed-not-found、只读恢复、先恢复再新 entry、私有 inbox 与真实对账 |
| §169–194，L3059–3415 | TRD-018–020/022、POR-020/023–026/033 | actual Fill／fee／增量结算；§171 的账户维度服从已验证交易所 scope，未解决当前合同核验；费用 fallback 最终性仍未定义 |
| §195–240，L3420–4181 | TRD-023/024/043、COM-039–047 | 受管取消、模糊后查证与显式再次请求、存储／查询／工作台／告警审计；没有任意买卖或改真值 API |
| §241–269，L4186–4671 | COM-062 受控测试网计划、验证与证据 | 使用正常链条、有界计划、真实费用、对账、重启与中止；故障注入是验证支撑，非逐测试用户功能；不是生产批准 |
| §270–339，L4676–6761 | 对照上述能力及 TRD-043/COM-058 配置／积压补充 | 测试／需求／拒绝／退出／runbook／报告／验收均已读，不运行旧命令，不创建实施报告，不假称通过；NOT RUN 与接受缺项明确区分 |

累计 43/99 份正文有记录：29 全文、14 部分、56 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 62，共 271 点。15M 全文组 `0f4679dc4cba2c20b4803fbb36814cceee44d6a7` 已正常提交／推送、抓取后按实际远端回读 7 个变更文件，工作区当时干净、main 未变。

下一原文 **14B L1**（6477 行），再接 **14I L1**（4626 行）；仅已定位标题／长度，正文未读。15N 没有解决 10B 快照 hash 唯一性，Fill 唯一键增加了条件证据但尚未核当前合同，费用 fallback 仍有缺口；10F 正式投产、12A/B/M/O 及完整配置／恢复／安全／界面／验收材料未核完。第 3 步剩余 6 模块与完整共性、第 4 步和第 5 步仍未完成，授权与最终停点不变。

本组自检：271 个稳定编号唯一且连续，单点引用有定义，544 处本地链接目标存在，account／trading／共性显式出处行号未越界；新增用途／限制与原文逐组对应。99 份原文路径／mode／blob／大小、原始哈希表逐项未变，共 6,948,533 字节；V1 tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`，V1/V2 与 BASE_SHA 无差异。变更限授权 7 路径，空白检查通过；未做独立评审、业务运行或第 4 步全局验收。


### 14B 跨模块总览与待处理事项组

[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) **FULL_READ：L1–6477**。分段 L1–1250、L1251–2700、L2701–4000、L4001–5200、L5201–6477 均完整无截断，只省格式行。因总览枚举关联，必要复查已读 04C L580–605、04E L130–213 及 DecisionType L271–280 的定位命中，不增加新正文覆盖；没有重读已完成模块全文。

COM-063 提取只读跨模块总览与来源时效，COM-064 提取待处理事项导航；首页中的各业务摘要不重新建一套资金／订单／风险／对账／控制功能。共用同步、局部失败、精确值、可访问性、状态解释、信号／决定、资金及可选趋势、运行观察、会话失效和敏感内容保护归 COM-018/019/022–024/028–029/032/035/048/053/057。功能点仅定位讨论，没有采用决定。

| 范围 | 对应 | 限制 |
| --- | --- | --- |
| 开头／§1–44，L1–810 | COM-063、COM-019/022；COM-003 排除旧多人分权 | 前端／只读组合是支撑，不新建 dashboard 业务模块；范围／布局／字段不是独立功能 |
| §45–86，L814–1427 | COM-064、COM-024/048/063 | 注意事项不当事故权威、总览不执行治理；Guard 别名／时钟示例按正式模型核对，不能从 UI 推断许可 |
| §87–155，L1432–2172 | 既有资金／交易／行情／策略／风险／对账／事故／完整性／时钟观察 | 04C 信号 READY/NOT_READY/FAILED 已对应；§119 OPEN_POSITION/CLOSE_POSITION 例按 04E BUY/SELL 正式类型适配，不另增枚举 |
| §156–177，L2177–2456 | COM-063 平台／发布／研究低优先摘要 | 含 Job 队列、配置漂移、监控盲点、备份演练、容量、部署与投产证据；只提观察入口，12/13 系列完整能力仍未读 |
| §178–334，L2461–4235 | COM-018/019/022–024/028–029/032/035/048/053/057/063/064 | 只读有界聚合、缓存来源时点、SSE／REST 与局部失败、注意事项去重、状态同源；角色视图排除，组件／方法／端点不拆号 |
| §335–383，L4239–4851 | 同组测试对照及 COM-023 可访问性 | 不执行测试、不声称独立验收；图表／移动端同样保留关键文字与只读边界 |
| §384–419，L4855–5208 | COM-063 诊断／性能／留存与 COM-057 暴露面 | Dashboard 故障不自动停交易；观测盲点由 12D 判断，原文不要求历史快照表或每次刷新业务审计 |
| §420–463，L5213–6477 | 同组文档／任务／需求／验收／最终约束对照 | 不生成旧实施文件、不运行命令、不把验收条件写成已经通过；§5/304 原非目标／未来入口保留原性质，不代用户取消或延期 |

累计 44/99 份正文有记录：30 全文、14 部分、55 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 64，共 273 点。15N 组 `ffd6d25f93f247a25233451021486d96b8020748` 已正常提交／推送、抓取后逐文件回读 7 个变更路径，工作区当时干净、main 未变。

本次按容量收口，**下一原文 14I L1**（4626 行，本轮正文未读），继续运行／事故／Job 页面及其必要基础专项，再按模块推进剩余 6 模块。14B Clock DEGRADED 示例与 15M WARNING 等待 12M 正式模型核对；10B 快照 hash、Fill scope 当前合同、费用 fallback 仍未解决。完整共性、前端／配置／恢复／安全／验收与跨模块关联有实际缺口，第 4 步全局覆盖／重复／可讨论性未完成，第 5 步无首卡。剩余五步与普通检查点授权不变；前四步达标后仅呈现首卡并停等用户，不新建交接报告，不自动确认功能取舍。

本组自检：273 个稳定编号唯一且前缀连续，现行单点引用均有定义，560 处本地链接目标存在；共性显式来源行号未越界，新增原文／显示模型关联已核对。99 原文的完整 mode／blob／大小核验见本次 15N 组记录，当前 V1/V2 与 BASE_SHA 仍无差异，变更仅授权 4 路径，空白检查通过；未做独立评审、业务运行或第 4 步全局验收。


### 14I 运行观测、事故与后台工作台组

本次新会话恢复实际核验仓库／origin、docs/replan、工作区／暂存区、worktree 与 Git 操作状态：本地 HEAD／跟踪引用／实际远端均为 `97dbc988fd0140c282f6b6633adb9d26f4eaaa31`，main 仍为 `65506f5076deb305ad99a45ed2850a44007681ea`。现场干净，无未知提交、分叉或并发写入迹象。仅记录本次恢复核对，未验证所有恢复场景；原文来源保持 BASE_SHA。

[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) **FULL_READ：L1–4626**，分段 L1–1450、L1451–2700、L2701–4626 均无原文截断；只省空行／围栏／三字符以上分隔线，保留单独数学减号。COM-065–079 新增 15 个讨论定位点；字段、DTO、队列／状态枚举、端点与重复交互未逐个拆号。

| 范围 | 对应 | 限制／关联 |
| --- | --- | --- |
| 开头／§1–8，L1–493 | 运行工作台边界；COM-003 排除多人分权 | 保留个人安全；旧非目标不当本轮去留决定 |
| §9–42，L497–959 | COM-065 可靠性目标、COM-066 告警查询、COM-067 确认、COM-068 有期限静音 | 指标不是安全权威，Silence 只通知，12D 正式政策待核 |
| §43–61，L963–1246 | COM-069 事故调查、COM-070 响应进展、COM-071 证据结案、COM-072 复盘 | TRD-053 保留 Live 事故控制关联；MITIGATING 与 10D 状态表差异待 12D，不自动合并状态机 |
| §62–111，L1250–1899 | COM-073 任务证据、COM-074 取消、COM-075 安全重试／领域恢复、COM-076 死信、COM-077 工作池 | lease 过期不证明旧 worker 停止；外部副作用不通用重试；12H 正式模型待核 |
| §112–141，L1903–2275 | COM-078 容量观察、COM-079 指南导航及既有业务链接 | 容量不清仓、Runbook 不在浏览器执行命令；12J 完整能力待核 |
| §142–217，L2278–3220 | 上述明确操作及 COM-002/018/020/023/024/045/047/057 | 幂等／修订／有界查询／安全与可访问性复用原编号 |
| §218–278，L3224–4626 | 同组测试／需求／旧任务／报告／验收／最终约束对照 | 只读原文，不执行测试或旧开发任务，不新增实施文档，不声称运行验收通过 |

累计 45/99 份正文有记录：31 全文、14 部分、54 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 79，共 288 点。14B 组 `97dbc988fd0140c282f6b6633adb9d26f4eaaa31` 已推送并回读 4 个文件，本次恢复确认现场干净与 main 未变。

下一原文 **12D L1**，继续告警／事故正式模型，再接 12H、12J；不能把 UI 覆盖当正式基础能力完成。快照 hash、Fill scope 当前合同、费用 fallback、Clock 显示适配未决；其余 6 模块、完整共性与全局关联尚缺，第 4 步全局覆盖／重复／可讨论性和第 5 步首卡未完成。剩余五步及普通检查点授权不变，前四步达标后呈现首卡并停，不自动确认取舍、不新增交接报告。

本组自检：288 个稳定编号唯一且连续，单点引用有定义，576 处本地链接目标存在，共性显式来源行号未越界；新增功能按用途／原文性质／关联检查，执行请求观察引用修正为 COM-037。V1/V2 与 BASE_SHA 无差异，变更仅授权 4 路径，空白检查通过；未做独立评审、业务运行或第 4 步全局验收。


### 12D 可靠性目标、告警与事故正式能力组

[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) **FULL_READ：L1–3808**；分段 L1–1550、L1551–2800、L2801–3808 均无截断，仅省格式行。为状态差异必要复查 10D §42–46 的 L831–885，旧已读覆盖不重复累计；没有机械重读整份交易文档。固定来源仍为 BASE_SHA。

| 范围 | 提取／对应 | 结论与未决 |
| --- | --- | --- |
| 开头／§1–12，L1–453 | COM-046 指标／日志／trace／health，COM-003 排除角色分工 | 不把字段、指标标签或技术基线拆用户功能；观测不改业务真值 |
| §13–28，L457–1003 | COM-065–068/080/081；TRD-052 | 新增版本化目标和告警规则；14I 告警六态已与正式模型一致，ACK／Silence 正式能力确认存在，未批准采用 |
| §29–46，L1008–1536 | COM-069–072/079/082/084；TRD-053 关联 | 通用 Incident 有 MITIGATING，10D 五态未列；映射未明确。人工／自动登记、明确响应、证据收口、不可变复盘与后续事项均保留原边界 |
| §47–57，L1541–1830 | COM-063/065/069/077/078/083 | 冻结事故事发证据；低样本不 PASS，正常业务拒绝不计系统错误，个人通知与可选渠道不等于多人分工 |
| §58–74，L1835–2312 | 上述操作及 COM-002/018/022/045–047/054/057 | 多人权限目录排除，个人 Human 确认／安全保护保留；监控盲点不一概停 Live，必要审计 fail-closed 详文仍待 12A |
| §75–94，L2316–2878 | 同组政策、通知、证据／留存／重启／Runbook；COM-058 时钟关联 | 未解决 14B Clock 显示与 12M 模型；10F 投产证据和演练要求只记关联，未宣称已验收 |
| §95–102，L2882–3808 | 同组旧任务／测试／报告／验收与最终约束对照 | 未执行命令、未生成原实施文件，原非目标不当本轮产品去留决定 |

累计 46/99 份正文有记录：32 全文、14 部分、53 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 84，共 293 点。14I 检查点 `d7774c00ba51268bf681f5d7cd97f79b9436ea99` 已正常推送、抓取并按远端逐文件回读 4 路径，现场干净，main 未变。

下一原文 **12H L1**（6292 行），随后 12J L1（5884 行），这里只定位路径／行数，尚未阅读正文。其余 6 模块、完整共性／界面／配置／恢复／安全／验收与全局关联仍有缺口；第 4 步全局检查、第 5 步首卡未完成。剩余授权和停点不变，不自动批准功能、不新建交接报告。10D/12D 事故映射、快照 hash、Fill scope 合同、费用 fallback 和 Clock 适配保持未决。

本组自检：293 个稳定编号唯一且连续，单点引用有定义，595 处本地链接目标存在，共性／trading 显式来源行号未越界；功能与源政策／界面关联已对照，已核完的待查措辞已更新，未明确的事故映射和条件性 mitigation note 仍保留。V1/V2 与 BASE_SHA 无差异，变更仅授权 5 路径，空白检查通过；未做独立评审、业务运行或第 4 步全局验收。


### 12H 持久任务、调度、资源准入与恢复组

[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) **FULL_READ：L1–6292**；分段 L1–1550、L1551–3150、L3151–4800、L4801–6292 均无截断，仅省格式行。来源固定 BASE_SHA。新增 COM-085–093 共 9 点；任务 schema／字段／索引／方法／异常码／测试场景不逐个拆功能。

| 范围 | 本轮对应 | 结论与缺口 |
| --- | --- | --- |
| 开头／§1–40，L1–912 | COM-085 持久交付、COM-087 隔离准入；COM-054 自动能力 | PostgreSQL 权威、Redis 提示、typed/code-first，无任意任务或新交易权威；技术非目标不当产品去留批准 |
| §41–116，L917–1952 | COM-073–077/085/087/093；TRD-016/021/023 关联 | 自动重试同 Job 新 attempt，有意 rerun 保留 lineage；死信不复活旧状态，新 Job/generation；外部变更不通用重试 |
| §117–155，L1957–2420 | COM-088 调度版本、COM-089 暂停恢复退役、COM-090 misfire、COM-091 人工触发 | 不生成交易决定／下单／取消调度；暂停安排不取消已入队工作；旧多人权限分工排除，个人操作与 SYSTEM ceiling 保留 |
| §156–200，L2424–2980 | COM-085/086 补漏、COM-087 准入、COM-092 pool 控制、COM-093 重启 | scanner 只补既有工作；lease 过期不证明旧 worker 死亡；领域结果／checkpoint 不复制 |
| §201–245，L2985–3614 | 上述操作与 COM-002/047/054/073–077 | pool pause/resume 为 12H 正式能力，14I 页面未详列不等于取消；没有 Pause All 或 raw enqueue |
| §246–277，L3618–4077 | COM-077/079/085/087 及配置／诊断关联 | 12H WorkerPoolState、WorkerHealth、14I 压力例值分别记录，完整适配未明；BACKGROUND_JOB 类型是新增或映射建议，未改 12D 目录 |
| §278–317，L4082–4517 | COM-085/088/093，COM-083 通知；其他模块结果关联 | 还原不直接恢复全部旧 job；12C/E/F/G、11E 仍待查，未把 Job SUCCESS 当业务 Run 成功 |
| §318–428，L4521–6292 | 同组崩溃／幂等／资源隔离测试、任务／目录／报告／验收／最终约束对照 | 完成“原文读取”，未执行旧命令、未宣称测试／投产通过、未生成实施文件 |

累计 47/99 份正文有记录：33 全文、14 部分、52 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 93，共 302 点。12D 检查点 `bd54196c32096a8e44dce20345e4db03887589ed` 已正常推送、抓取并逐文件回读 5 路径，工作区当时干净、main 未变。

本组保存部分成果，**下一原文 12J L1**（5884 行，§1 Objective 前文件说明开始）；12J 仅已定位文件／长度，正文未读。然后按实际关联核对其余基础与 6 个剩余模块。Job pool 状态适配、10D/12D 事故映射、快照 hash、Fill scope 合同、费用 fallback、Clock 适配仍未决；完整共性／界面／配置／恢复／安全／验收和全局关联尚缺，第 4 步全局覆盖／重复／可讨论性、第 5 步首卡未完成。剩余五步及普通检查／提交／推送／回读授权不变，前四步达标后仅呈现首卡并停止，不自行确认去留，不新增交接报告。

本组自检：302 个稳定编号唯一且连续，单点引用有定义，615 处本地链接目标存在，共性／trading 显式来源行号未越界；源模型与 UI 关联差异如实保留。99 份原文路径／mode／blob／大小、原始哈希表逐项未变，共 6,948,533 字节，V1 tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`；V1/V2 与 BASE_SHA 无差异。变更限授权 5 路径，空白检查通过，旧 SCOPE 未恢复；未做独立评审、业务运行或第 4 步全局验收。


### 12J 数据库性能、容量政策与缓存恢复组

[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) **FULL_READ：L1–5884**；分段 L1–1550、L1551–3250、L3251–4550、L4551–5884 均无截断，仅省格式行；固定 BASE_SHA 来源。新增 COM-094–100 共 7 点，字段／SQL 参数／锁／索引实现／测试方法不逐个拆功能。

| 范围 | 本轮对应 | 限制与未决 |
| --- | --- | --- |
| 开头／§1–68，L1–1259 | COM-094 DB 预算与安全事务、COM-095 诊断、COM-087 分层关联 | DB workload 不等于 Job queue；§64/65 锁顺序示例反向涉及 Portfolio/Order，虽然要求不交叉，但未给跨用例完整协调，留作关联缺口 |
| §69–117，L1264–1881 | COM-020 查询排序、COM-095/096 索引计划与维护诊断 | 优化不改业务语义；生产 EXPLAIN ANALYZE 非普通查询，不从旧命令执行任何数据库操作 |
| §118–146，L1885–2304 | COM-078 快照／预测、COM-097 阈值与分阶段保护、COM-094 准入 | 14I 压力／confidence 对上，快照完整性状态独立；12J 只发事实或收紧请求，10D 权威、不清仓／自动 ReArm |
| §147–200，L2309–3022 | COM-020/094–098；备份／留存／迁移关联 | Fill 冲突不覆盖但未解决合同 scope；两套锁例、12C/E/F 完整流程仍未决／未读 |
| §201–247，L3027–3674 | COM-100 缓存重建、COM-095–099 页面／政策／维护计划／索引候选 | 无 SQL／kill connection／自动建索引按钮；Human 确认与保护保留、旧多人分工排除，12G/E 具体治理待读 |
| §248–272，L3679–4038 | 同组持久证据／投产／发布／灾备关联及 COM-079 Runbook | 证据低频，建议不自动执行；生产验收与恢复演练尚未核完，更未运行 |
| §273–350，L4043–5004 | 同组任务／关键查询／测试／诊断／未来分区证据 | 方法、DB/Redis 版本只记录固定原文，不宣称当前软件兼容已验证；未安装或执行原文测试 |
| §351–373，L5009–5884 | COM-047/054/057 记录与安全复用、同组方法／政策版本／报告／验收对照 | 预测和 ACTIVE 政策不改写历史，原开发报告不生成；用户具体功能去留未讨论 |

累计 48/99 份正文有记录：34 全文、14 部分、51 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 100，共 309 点。12H 检查点 `a67f35b16dfb16e6e423764e20ef0e72dd925d92` 已正常推送、抓取并按远端回读 5 路径，工作区当时干净，main 未变。

本次按容量保存部分成果，**下一原文 12G L1**（4689 行，文件说明／§1 Objective），接配置政策，之后按实际必要关联继续剩余基础与 6 模块；12G 仅路径与长度已定位，正文未读。锁顺序跨用例协调、pool 状态适配、通用／Live 事故映射，以及先前快照 hash、Fill scope、费用 fallback、Clock 适配仍有缺口。第 4 步全局覆盖／重复／可讨论性、第 5 步首卡未完成。剩余五步及普通检查点授权不变，前四步达标后仅呈现首卡并停止，不自动确认取舍、不新增交接报告。

本组自检：309 个稳定编号唯一且连续，单点引用有定义，630 处本地链接目标存在，共性显式来源行号未越界；已复核实际 diff、新点原文性质／功能粒度／已有归属与条件性能力，未裁决原文差异。99 原文 mode／blob／大小和原哈希表的本次完整核验见 12H 组，当前 V1/V2 与 BASE_SHA 仍无差异。变更限授权 4 路径，空白检查通过；未做独立评审、业务运行、第 4 步全局验收或其他恢复场景实测。


### 12G 系统配置与功能开关治理组

本次新会话实际恢复核对：本地 HEAD、origin/docs/replan 与实际远端均为 `88f54a89c8d31f6cbb53d2392a0f2bfdbd3b9478`；仓库 `/home/pt-asky/ai/qsp`、origin fetch/push `git@github.com:ddqqbb/qsp.git`、分支符合预期，工作区／暂存区干净，无进行中 Git 操作或额外 worktree，main 仍为 `65506f5076deb305ad99a45ed2850a44007681ea`。未发现未知提交、分叉或并发改动；仅记录此次恢复，不扩大为其他场景验证。

[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) **FULL_READ：L1–4689**；分段 L1–1550、L1551–3100、L3101–4689 均无截断，仅省格式行。必要复查 L3025–3105 的部署变更条件，不重复累计。固定原文来源仍 BASE_SHA；新增 COM-101–108 共 8 点，不按字段、目录键、DTO、校验器和测试方法拆号。

| 范围 | 本轮对应 | 限制与缺口 |
| --- | --- | --- |
| 开头／§1–61，L1–1170 | COM-101 来源／快照、COM-102 变更条件 | generic config 不接管策略／风险／Live／秘密，原非目标不当本轮产品取舍 |
| §62–95，L1175–1646 | COM-102 校验／个人批准、COM-103 原子激活／收敛、COM-104 新 revision 回退 | 保存、批准、提交和实际生效分开，未读部署／恢复流程不臆造 |
| §96–132，L1651–2180 | COM-106 开关版本评价、COM-107 到期／退役；COM-003/047/054 复用 | 明确个人确认保留，旧多人分工排除，AI/SYSTEM 不获生产批准权 |
| §133–170，L2185–2733 | COM-105 漂移、COM-108 目录迁移；COM-101/103/106 | flags specificity 与推荐单 scope kind 尚需明确，未自行确定组合优先级 |
| §171–218，L2738–3368 | 同组页面／发布／历史／安全上限及 COM-002/018/046/057 | 配置不改策略经济语义、放宽下单重试或启用 AI 生产工具；12E/C/F 仍待关联 |
| §219–247，L3373–3898 | 同组并发／启动／还原／Runbook／测试对照 | CONFIGURATION incident 是新增或映射建议，不把它写成已完成的 12D 类型 |
| §248–267，L3902–4689 | 同组持久记录、可选目录导出／建议 CLI、旧报告／验收／最终约束 | 未执行原开发／测试／迁移命令，没有功能取舍或验收通过结论 |

累计 49/99 份正文有记录：35 全文、14 部分、50 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 108，共 317 点。上个 12J 检查点 `88f54a89c8d31f6cbb53d2392a0f2bfdbd3b9478` 已推送且按远端回读 4 路径，本次恢复再次核实 HEAD 与干净现场。

下一原文 **12E L1**（文件说明／§1 Objective），接配置所需部署、重启和数据库维护治理；12E 只定位路径与长度、正文未读。其余 6 模块、完整共性／前端／恢复／安全／验收和全局关联仍缺；原锁顺序、pool 状态、事故映射、快照 hash、Fill scope、费用 fallback、Clock 适配未决，加本组配置 scope／事故类型关联。第 4 步与第 5 步未完成。剩余五步及普通检查／提交／推送／回读授权不变，前四步达标后仅呈现首卡并停止，不自动确认取舍、不新增交接报告。

本组自检：317 个稳定编号唯一且连续，单点引用有定义，639 处本地链接目标存在；新点章节与行号按原文标题复核，已查实际 diff 与功能粒度。变更限授权 4 路径，空白检查通过，V1/V2 与 BASE_SHA 无差异，旧 SCOPE 未恢复。未做独立评审、业务运行或第 4 步全局验收。


### 12E 发布、变更、迁移与部署回退组

[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) **FULL_READ：L1–6050**；分段 L1–1600、L1601–3200、L3201–4700、L4701–6050 均无截断，仅省格式行。固定 BASE_SHA 来源。新增 COM-109–117 共 9 点；配置漂移／激活／目录迁移、数据库维护沿既有点补核，不按字段、步骤类型、锁或测试方法逐个拆号。

| 范围 | 本轮对应 | 限制与缺口 |
| --- | --- | --- |
| 开头／§1–37，L1–856 | COM-109 产物与运行版本、COM-110 候选放行、COM-111 撤销 | release 非 strategy 晋升；SBOM 推荐、不强制字节级可复现，旧非目标不当功能取舍 |
| §38–75，L857–1437 | COM-112 变更批准、COM-115 计划与前置；COM-103/105 配置关联 | ChangeRequest 与 12G ConfigChangeSet 绑定细节待明确，非默认审批互认 |
| §76–110，L1438–1989 | COM-114 迁移、COM-115 受控重启 | 显式迁移、部分失败留状态，不自动 repair／cancel-all／重新启 Live |
| §111–162，L1990–2722 | COM-116 核验、COM-117 回退、COM-113 冻结、COM-112 紧急修复 | 兼容才应用回退，实际数据库还原转 12C；验收刷新待 10F 全文 |
| §163–225，L2723–3549 | COM-109/110/112/115，来源／命令／审计复用 COM-002/047/054/057 | Human initiator 与 SYSTEM fixed-step 分开，旧多人分工排除；不继承开发命令 |
| §226–271，L3550–4165 | 同组紧急／失败／环境／锁恢复／Runbook；COM-105 漂移 | 锁过期不代表 worker 死亡；12C 切换身份与安全还原流程尚缺 |
| §272–377，L4166–4942 | 同组测试矩阵／模拟／性能与超时约束对照 | 测试仅作原文证据，未执行；软件版本是固定来源记录，不宣称现时兼容 |
| §378–402，L4943–6050 | 同组界面／保留／旧任务／验收／Runbook 最终约束 | §94 先锁定、§398 在维护／备份校验后锁定，统一执行次序仍缺；产物保留详文 12F 待读 |

累计 50/99 份正文有记录：36 全文、14 部分、49 未读；market 21、strategy 76、portfolio 40、trading 59、account 13、共性 117，共 326 点。12G 检查点 `3fd508b1d24dc33b684261adea5f860309f1ad41` 已正常提交推送、抓取且逐文件回读 4 路径，工作区当时干净、main 未变。

下一原文 **12C L1**（文件说明／§1 Objective），核对真正备份／还原与发布依赖；12C 正文未读。其余 6 模块、完整前端／共性／安全／验收及全局关联仍缺，第 4 步与第 5 步未完成。新增部署锁定序列、12E/12G 请求／快照绑定未决，其余前组未决继续保留。剩余五步及普通检查点授权不变，前四步达标后仅呈现首卡并停止；没有新功能批准，不新增交接报告。

本组自检：326 个稳定编号唯一且连续，单点引用有定义，653 处本地链接存在，显式来源行号与原文章节复核无越界；实际 diff／归属／功能粒度已查，变更限 4 个授权路径，空白检查通过。99 原文路径／mode／blob／大小与原哈希表逐项不变，共 6,948,533 字节，V1 tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`；V1/V2 与 BASE_SHA 无差异。旧 SCOPE 未恢复；未做独立评审、业务运行或第 4 步全局验收。


### 12C 备份、隔离还原与灾后事实恢复组

[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) **FULL_READ：L1–6683**；分段 L1–1650、L1651–3300、L3301–4950、L4951–6683 均无截断，仅省格式行。固定 BASE_SHA 来源。新增 COM-118–125 共 8 点、ACC-014／POR-041 各 1 点；重复订单恢复、身份、缓存／任务与审计补核旧点，不逐字段／状态／方法拆号。为核对不自动认领，必要复查 10B L1783–1900，旧覆盖不重复计数；既有模块稿首次批量输出截断后按目标点重读完整区间，未把截断部分当新覆盖。

| 范围 | 本轮对应 | 限制与缺口 |
| --- | --- | --- |
| 开头／§1–51，L1–958 | COM-118 目标政策／仓库、COM-119 一致备份／外置清单 | RPO/RTO 不伪造保证，checksum 非身份签名，秘密库灾备独立；原未来项不当本轮取舍 |
| §52–83，L959–1364 | COM-119/120 WAL／验证、COM-121 保留清理、COM-122 CLI | §72 human/system 与 §75 BACKUP_DELETE Human-only 边界未说明，12F 待读 |
| §84–129，L1365–1957 | COM-122 精确隔离还原、COM-123 恢复模式；COM-100 缓存、STR-053 恢复基线关联 | 不覆故障现场、不自动迁移／repair，过程词不直接扩展领域 canonical 状态 |
| §130–166，L1958–2431 | ACC-014 灾后发现／来源、TRD-012 身份、TRD-022 事实关联、COM-123 屏障 | 12C 恢复记录与 10B 禁自动认领的契约未完整说明，当前 Exchange 历史／identity 合同未验证 |
| §167–208，L2432–2930 | POR-041 仓位／资金来源、STR-053/071 恢复基线峰值关联、COM-047/123 治理审计缺口 | 不绑定当前 Champion、不造 Decision，缺失审批需 Human 核对；风险日基线／HWM 恢复尚待关联 |
| §209–242，L2931–3382 | COM-123 逐域核验、COM-124 独立切换、COM-125 演练 | critical 不可豁免，演练缺关键检查 PARTIAL，切换不自动启 Live |
| §243–290，L3383–4125 | 同组页面／接口／差异／安全／离线记录，COM-047 来源 | 无浏览器备份下载／任意 dump 上传；OFFLINE_OPERATOR 不冒充在线 Human |
| §291–333，L4126–4653 | 同组资源／就绪／目录区间、COM-093 研究与调度恢复 | 仓库故障默认不自动 Kill Live；无历史交易补放，研究专属完整流程尚待模块正文 |
| §334–446，L4654–5491 | 同组测试／架构／工具集成／流式超时／路径安全对照 | 未执行原测试或灾备演练，固定 PG baseline 不代表当下兼容已验证 |
| §447–453，L5492–6683 | 同组旧任务／Runbook／验收／报告／最终约束对照 | 不生成实施文件或执行命令，无产品取舍与实盘恢复授权推断 |

累计 51/99 份正文有记录：37 全文、14 部分、48 未读；market 21、strategy 76、portfolio 41、trading 59、account 14、共性 125，共 336 点。12E 检查点 `6afddd16346fc2266723efd38bd0473f4a9c2165` 已正常提交推送、抓取并回读 4 路径，工作区当时干净、main 未变。

本次按容量保存部分成果，**下一原文 12F L1**（文件说明／§1 Objective），接备份清理和治理历史保留；12F 正文未读。备份删除授权边界、灾后事实重建与普通禁止认领、风险日基线／HWM 灾后关联新增未决；12E/G 请求／快照、两类锁序、配置 scope／事故类型、pool 状态／事故映射与快照 hash／Fill scope／费用 fallback／Clock 既有问题保留。其余 6 模块、完整前端／共性／安全／验收与全局关联仍有实质缺口，第 4 步全局检查、第 5 步首卡未完成。剩余五步及普通检查／提交／推送／回读授权不变，前四步达标后仅呈现首卡并停止；不重新初始化、不新增交接报告、不自动确认去留。

本组自检：336 个稳定编号唯一且连续，单点引用有定义，670 处本地链接目标存在；新点章节行号与显式来源区间已核实，实际 diff 审查中纠正两处补核段落归属，分别落在 COM-093 与 TRD-022。功能粒度／原文性质／权限及未决关联已复核，变更限授权 7 路径，空白检查通过。99 原文逐项哈希／mode／大小核验见本次 12E 组，当前 V1/V2 与 BASE_SHA 仍无差异；旧 SCOPE 未恢复。未做独立评审、业务运行／灾备演练或第 4 步全局验收。


### 12F 数据保留、归档与隐私处理组

本次新会话实际恢复核对：仓库 `/home/pt-asky/ai/qsp`，origin fetch/push 均为 `git@github.com:ddqqbb/qsp.git`，分支 `docs/replan`；本地 HEAD、跟踪引用与实际远端均为 `d80223116f105651f6feda669cdaddc98bca3065`，工作区／暂存区干净，无进行中 Git 操作或额外 worktree，main 仍为 `65506f5076deb305ad99a45ed2850a44007681ea`。未发现未知提交、分叉或并发改动；只记此次结果，不扩大为其他恢复场景通过。

[QSP-12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) **FULL_READ：L1–6726**；分段 L1–1650、L1651–3300、L3301–5000、L5001–6726 无截断，仅省空行／围栏／分隔线。固定 BASE_SHA 来源；新增 COM-126–140 共 15 点，MKT-010 及既有审计／观测／发布／灾备补关联，未按字段、API、持久表和测试方法拆号。既有稿批量输出截断后，目标前言／COM-046/047 和正确的 MKT-010 正文已单独复查，未把截断部分当新读取。

| 范围 | 本轮对应 | 限制与缺口 |
| --- | --- | --- |
| §1–41，L1–938 | COM-126 资产、COM-127 政策、COM-128 候选 | 资料／秘密／金融事实分开；未知资产失败，过期不等于可删除 |
| §42–86，L939–1605 | COM-129–133 保护／归档／核验／重新载入／清理 | 计划预批准与新保护复核；写成功不代 PASS，不能直接写 Live |
| §87–122，L1606–2117 | MKT-010、COM-128/132/136 | 行情热窗口、金融来源、晋升证据、原始会话与研究记忆各保护；研究模块详文待核 |
| §123–177，L2118–2892 | COM-134–140 隐私请求／处理／外置重放、COM-121/123 | 请求不等于全删，旧备份不原地修改；外部证据与 journal 不全不伪造成功 |
| §178–242，L2893–3740 | COM-127–140 与 COM-046/047/109 | 留存最低窗口、政策激活／权限、归档一致性／目录；SYSTEM hold 例外待明确定义 |
| §243–304，L3741–4595 | 同组健康／失败／页面／类型化 API／恢复 | 请求 INDETERMINATE 命名、外置 journal 崩溃契约未决；未实现任意 SQL 入口 |
| §305–331，L4596–4967 | 同组维护／事故／损坏／Runbook 及 COM-079 | 压力交既有控制、无自动批准删除；旧操作指南不生成执行 |
| §332–446，L4968–5771 | 同组测试／架构／集成／性能对照 | 包括还原后防复现，仅阅读要求，未运行测试或演练 |
| §447–453，L5772–6726 | 同组旧任务／验收／报告／最终约束 | 未执行旧开发命令，无用户取舍或准备完成结论 |

累计 52/99 份正文有记录：38 全文、14 部分、47 未读；market 21、strategy 76、portfolio 41、trading 59、account 14、共性 140，共 351 点。12C 检查点 `d80223116f105651f6feda669cdaddc98bca3065` 已正常推送并按远端回读 7 路径，本次恢复再次确认 HEAD 与干净现场。

下一原文 **12O L1**（5846 行，文件说明／§1 Objective），核对完整性扫描和修复的正式专项，再接 14L（5631 行）综合界面；两者本次仅定位路径／长度，正文未读。新增 SYSTEM hold 例外、隐私请求状态、journal 提交崩溃边界未决，03D 与 12F 正式行情留存层次未裁决。既有备份删除授权、灾后认领／风险基线、请求／快照、锁序／pool／事故及其余跨模块差异继续保留。其余 6 模块、完整共性／前端／安全／验收与全局关联仍缺，第 4 步及第 5 步未完成。剩余五步及普通检查、提交、推送、回读授权不变；前四步达标后仅呈现首卡并停，不新增交接报告，不自动确认去留。

本组自检：351 个稳定编号唯一连续，单点引用有定义，693 处本地链接目标存在，新增章节／来源行号已按原文标题核对。实际 diff、功能粒度、原文性质和必要关联已复核；截断的 diff 中新点区间另读补齐。99 原文 mode／blob／大小与原哈希表逐项不变，共 6,948,533 字节，V1 tree `d43dabd1ba88c0092213b1ee10737cef1f1f6ff2`，V1/V2 与 BASE_SHA 无差异，旧 SCOPE 未恢复。变更限 5 个授权路径、空白检查通过；没有独立评审、运行测试／灾备演练或第 4 步全局验收。


### 12O 运行数据完整性与受控修复组

[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) **FULL_READ：L1–5846**；分段 L1–1550、L1551–3100、L3101–4600、L4601–5846 均无截断，仅省格式行。固定 BASE_SHA 来源。先对照 COM-059–061 和 POR-041 既有稿，主要补核旧点，新增 COM-141–143 共 3 点；原 FIN/TRD/RSK 等规则示例不作本树编号，未逐公式／字段／测试拆功能。

| 范围 | 本轮对应 | 限制与缺口 |
| --- | --- | --- |
| §1–52，L1–1067 | COM-059/060 扫描／发现、COM-141 规则 | 只读、缺来源不 PASS，不声称全局原子快照 |
| §53–106，L1068–1997 | COM-059 领域规则、COM-061 修复分类、POR-041 灾后关联 | 保持原业务主编号，UNKNOWN 非 orphan／dust 非损坏；HWM 与日基线来源仍缺 |
| §107–136，L1998–2439 | COM-142 政策、COM-143 计划批准、COM-061 执行 | 独立政策激活契约、finding OPEN 与阶段状态前提待核 |
| §137–181，L2440–3041 | COM-048 安全、COM-059–061/123 与本组页面／权限 | 立即 guard 仍由 10D 管限制，不强制 SELL、不自动 ReArm；非金融自动执行界限待核 |
| §182–218，L3042–3592 | COM-046/047 观测审计、COM-059–061/141 规则／修复矩阵 | 未知订单不凭年龄释放，事件重复不等于经济重复；不复制业务权威库 |
| §219–269，L3593–4243 | COM-059/061 深扫恢复与部分修复、COM-060 复核、COM-123 灾备 | 取消不假装撤销已提交步骤，超时不新建计划，scan 不阻事实恢复 |
| §270–311，L4244–4709 | 同组测试／架构／性能／分页证据 | 未运行旧测试或实施，无验收通过结论 |
| §312–342，L4710–5846 | COM-141/142 目录／频率、COM-079 指南、同组任务／验收／最终约束 | 规则变化不重写历史，原开发命令不执行，用户取舍未讨论 |

累计 53/99 份正文有记录：39 全文、14 部分、46 未读；market 21、strategy 76、portfolio 41、trading 59、account 14、共性 143，共 354 点。12F 检查点 `250bceb1e11a2a4517155a37058fa978c13261aa` 已正常推送、抓取并回读 5 路径，工作区当时干净，main 未变。

下一原文 **14L L1**（5631 行，文件说明／§1 Objective），核对完整性／备份／灾备／留存界面；14L 只定位、正文未读。新增扫描政策激活、finding OPEN 状态前提、非金融自动执行权限待核；灾后风险基线／HWM 重建来源及旧未决继续保留。其余 6 模块、完整共性／前端／安全／验收与全局关联尚缺，第 4 步全局检查、第 5 步首卡未完成。剩余五步及普通检查点授权不变，前四步可核验达标后仅呈现首卡并停，不自动裁决功能，不新增交接报告。

本组自检：354 个稳定编号唯一连续，单点引用有定义，705 处本地链接目标存在；新增来源章节与行号逐组核对，包含 POR-041 补核。实际 diff／功能粒度／原文性质和权限边界已查，变更限 5 个授权路径，空白检查通过；99 原文完整哈希／mode／大小核验见本次 12F 组，当前 V1/V2 与 BASE_SHA 仍无差异、旧 SCOPE 未恢复。未独立评审、运行测试或执行修复，未做第 4 步全局验收。


### 14L 完整性、备份、灾备与生命周期综合界面组

[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) **FULL_READ：L1–5631**；分段 L1–1500、L1501–3000、L3001–4500、L4501–5631 均无截断，仅省格式行。固定 BASE_SHA 来源。主要补核既有 COM-059–061/118–143 与共用交互，不为每页／字段／DTO／状态／测试建号；新增 COM-144–146 共 3 点，明确只由界面稿提出、后端契约尚缺。为核对差异，必要复查 12C L3106–3167、L3749–3810，12F L1477–1508、L2118–2131；12O accepted exception 与 12C 独立 DR Plan/Run 仅在已读全文中检索定位，不重复累计原文覆盖。

| 范围 | 本轮对应 | 限制与缺口 |
| --- | --- | --- |
| §1–11，L1–733 | 既有能力与 COM-003/054/057 | 三条治理链分离，原角色目录排除、个人确认保留 |
| §12–54，L734–1344 | COM-059–061/141/143；COM-144 非关键例外 | scan／finding／repairability 与 12O 状态需适配，例外不冒充误报 |
| §55–80，L1345–1643 | COM-118–120/125 | 类型／运行／验证状态及 BACKUP queue 示例不自动变 canonical |
| §81–117，L1644–2135 | COM-122–124/140；关联 ACC-014/POR-041/TRD-012 | barrier／Guard／孤儿分类需适配，事故接受不豁免 critical discrepancy |
| §118–134，L2136–2342 | COM-145 声明／DR 场景记录；既有目标／还原／演练 | 12C 未列独立 DR Plan/Run 正式状态契约，自动声明权限未说明 |
| §135–184，L2343–2971 | COM-126–140；COM-146 匿名化 | hold EXPIRED 与 12F Human release、隐私动作与后端枚举差异保留；归档读取未来措辞不作延期 |
| §185–239，L2972–3811 | COM-002/018/020/023/047/057 交互保护复用 | 只读 GET／超时先查／SSE重取／移动端限制，个人数据导出与备份下载分开 |
| §240–300，L3812–4644 | 同组测试／端到端证据 | 测试是旧规格要求，本轮未实施或执行 |
| §301–314，L4645–5631 | 同组追溯／旧任务／报告／验收／最终约束 | 未生成旧实施文档，准备状态仍部分完成，未批准功能 |

累计 54/99 份正文有记录：40 全文、14 部分、45 未读；market 21、strategy 76、portfolio 41、trading 59、account 14、共性 146，共 357 点。12O 检查点 `5710064bf2f807668ff0cf37d7cb0286aee34775` 已正常推送、抓取并回读 5 路径，工作区当时干净，main 未变。

本次按容量保存部分成果。**下一原文：backtest 的 06A L241**（`QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`，2645 行，本轮既有覆盖 L1–240），之后按该模块及必要关联继续；本次未新读 06A 正文、不重新初始化或建已有树。非关键异常例外、DR 声明、匿名化的后端契约与 14L 各状态／政策适配未决，先前灾后来源／风险基线、权限／journal 及其他差异仍保留。其余 6 模块、完整基础安全／配置关联／前端／验收和全局关系仍缺，第 4 步全局覆盖／重复／可讨论性、第 5 步首卡均未完成。剩余五步与普通检查／提交／推送／回读授权不变；前四步达标后仅呈现首卡并停止，不自动裁决功能、不新建交接报告。

本组自检：357 个稳定编号唯一连续，单点引用有定义，735 处本地链接目标存在。按原文章节标题逐项核对本轮 12F/12O/14L 共性显式来源共 60 组章节／行号；实际 diff 中被截断的还原／切换补核段已单独读全，纠正 SSE 断开与网络离线的用词，不把显示状态当正式领域枚举。变更限 4 个授权路径、空白检查通过；99 原文完整哈希／mode／大小核验见本次 12F 组，V1/V2 与 BASE_SHA 仍无差异，旧 SCOPE 未恢复。未独立评审、业务运行、恢复／修复／隐私处理或执行原文测试；第 4 步全局检查尚未完成。


### backtest 06A 历史输入与可复现回放组

本次持续执行目标起点实际核验：仓库 `/home/pt-asky/ai/qsp`，origin fetch/push 均为 `git@github.com:ddqqbb/qsp.git`，分支 `docs/replan`；本地、跟踪引用和实际远端均为 `3faef1aeaf8997ab11717ef01bbfa1a6eac3f10c`。工作区／暂存区干净，无 Git 进行中操作或额外 worktree，main 仍 `65506f5076deb305ad99a45ed2850a44007681ea`；未发现未知提交或并发变化。不把此核对扩写为其他恢复场景实测。用户本次明确持续完成目标，普通检查点后直接继续；无需重新初始化或普通授权，不新增续跑脚本、并行任务或自动化平台。

[06A](../../../V1.0/QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md) **FULL_READ：L1–2645**；本次新读 L241–1450、L1451–2645，均无截断，仅省格式行。为建立首组功能而必要复查原顶层地图 L1–240 的职责／范围／身份语义，不重复累计覆盖。固定 BASE_SHA 来源。新建有实质内容的 backtest 模块稿 BKT-001–011，共 11 点；已有 5 模块未重建。

| 范围 | 本轮对应 | 限制与缺口 |
| --- | --- | --- |
| §1–14，L1–345 | BKT-001/003 数据集与修订 | 不是动态查询或原始行情所有权转移 |
| §15–31，L346–658 | BKT-002/005 热身／质量 | 默认无热身交易／无合成补缺 candle |
| §32–52，L659–1032 | BKT-003/004 冻结与读取 | 复制／共享存储保持原条件，表字段不建功能 |
| §53–80，L1033–1475 | BKT-006/007 回放／隔离 | 不见未来、不用 wall clock，比较业务结果不要求 UUID 相同 |
| §81–99，L1476–1783 | BKT-001–005/009 运行输入／保护 | 不足默认不运行，冷启动为原未来选项；06C 待读 |
| §100–115，L1784–2060 | BKT-006/007/010/011 与共性观察 | 多品种／周期属原未来，线程与存储技术不另拆功能 |
| §116–135，L2061–2645 | 同组测试／实施／验收／报告对照 | 旧命令未执行，06B/C/D 仍待核 |

累计仍 54/99 份正文有记录：41 全文、13 部分、45 未读；market 21、strategy 76、portfolio 41、trading 59、account 14、backtest 11、共性 146，共 368 点。14L 检查点 `3faef1aeaf8997ab11717ef01bbfa1a6eac3f10c` 已推送并按远端回读 4 路径，本次重新核实 HEAD 与干净现场。

下一原文 **06B L1**（2267 行），随后 06C（3102 行）／06D（2803 行）；后三者本次仅定位路径与长度、正文未读。backtest 后续及其余 5 模块、完整共性／前端／安全／验收和全局关联仍缺，第 4 步与首卡未完成。此前所有未决保留；可以记录而不妨碍提取的差异不当阻断。继续当前持续目标及普通检查点授权，前四步达标后呈现首卡并停止，不能按普通模块保存提前停止或确认取舍。

06A 组自检：368 个功能编号唯一且各前缀连续，749 处本地链接存在；功能引用和新增来源行号有效，必要 STR 关联标题已核对。实际差异仅本组 5 路径（含新 backtest 稿），V1.0/V2.0 与 BASE_SHA 无差异，`git diff --check` 通过。此处仅记录文档自检，推送与远端回读待执行。


### backtest 06B 执行模拟组

[06B](../../../V1.0/QSP-06B-Backtest-Execution-Simulator-v1.0.md) **FULL_READ：L1–2267**；本次分 L1–1150、L1151–2267 读取，无截断，仅省空行／围栏／分隔。来源仍固定 BASE_SHA；必要对照既有 Paper 模拟功能块，避免逐模式复制公共规则。

| 范围 | 对应 | 覆盖说明 |
| --- | --- | --- |
| §1–15，L1–319 | TRD-028–030/038、BKT-006 | 共享执行、冻结模型与 SAME_EVENT_CLOSE，未来 next-bar 不自动采用 |
| §16–40，L320–737 | TRD-031–033/036、BKT-012 | 费用滑点数量与固定历史规则，原非目标／未来保持原性质 |
| §41–69，L738–1222 | TRD-030/033、BKT-007/013 | 标准领域归属、幂等、证据、Run 隔离及 dust |
| §70–93，L1223–1603 | TRD-028–030/036、BKT-007 | 拒绝 unsupported LIMIT、确定性、未来 bar-path 假设 |
| §94–99，L1604–1708 | BKT-013、COM-046 | 查询与执行证据，技术计数器不另拆点 |
| §100–122，L1709–2267 | 同组测试／实施／验收／报告 | 均已读取对应，未执行业务测试／开发命令 |

新增 BKT-012/013，backtest 13 点；其他编号不变，合计 370 点。累计 55/99 份有正文覆盖：42 全文、13 部分、44 未读。06A 检查点 `2699bb2d2b4af14307acb74bc278db690a31725e` 已正常推送并回读 5 文件一致，干净且 main 未变。

下一原文 **06C L1**，3102 行；06D 接续。未核 Run 失败／重启，不能由 06B 幂等推断已有 resume；完整界面、验收、其余模块与全局检查仍缺。所有功能未讨论，继续现有持续授权，无普通检查点停点。

06B 组自检：370 个编号唯一连续，761 处本地链接有效，功能引用及新增来源行号通过；5 路径差异已对照。V1.0/V2.0 未改，`git diff --check` 通过。未把文档检查写成运行测试或全局验收，推送／回读尚待执行。


### backtest 06C 运行、重跑与完成核验组

[06C](../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) **FULL_READ：L1–3102**；分 L1–1550、L1551–3102 阅读，无截断，仅省格式行。来源固定 BASE_SHA。新增 BKT-014–023，并回填已核 06A/B 关联、TRD-030 和 COM-093；未另建同义任务恢复规则。

| 范围 | 对应 | 限制 |
| --- | --- | --- |
| §1–10，L1–266 | BKT-014 | 冻结定义不等于已批准运行设计 |
| §11–30，L267–563 | BKT-014–016/019/020 | 区分状态、输入完整性，当前 starts flat／未来带仓 |
| §31–44，L564–784 | BKT-005–007/016 | 热身无交易，评价完整链逐事件 |
| §45–57，L785–967 | BKT-017 | SELL 后 BUY 可使用释放资金；稳定键细节保留 |
| §58–76，L968–1238 | BKT-018–021 | 进度、取消、业务阻断／失败及新 run 重跑 |
| §77–99，L1239–1601 | BKT-022/023 | 规范轨迹、完整性、默认期末不强平 |
| §100–117，L1602–1929 | BKT-014/016/018/022、COM-087 | 表字段及资源实现不独立编号 |
| §118–141，L1930–2316 | BKT-006/007/014/020/022、COM-046 | 组件与保护约束沿主功能；不新增运行权限 |
| §142–172，L2317–3102 | 同组测试／实施／验收／报告 | 只作来源核对，未运行测试／部署旧代码 |

backtest 23 点，累计 380 点；56/99 份已有正文覆盖：43 全文、13 部分、43 未读。06B 检查点 `219b26f410c5f02cafda142c11a7f98ffde7deb2` 已正常推送并回读 5 文件一致，干净且 main 未变。06C 的随机 UUID／稳定排序键、进程崩溃后残留 RUNNING 与 job 重试的关系均保留待关联，不影响继续提取。

下一处 **06D L1**（2803 行）；随后回测完整前端／旧实施。其余 5 模块、完整共性／安全／验收与第 4 步仍未完成；首卡未准备。继续现有持续执行授权，不把此组保存当最终停点。

06C 组自检：380 个功能编号唯一连续，773 处本地链接有效；功能引用及新来源范围通过，6 路径差异已检查。V1.0/V2.0 未改，`git diff --check` 通过；不代表业务测试或全局验收。推送与远端回读待执行。


### backtest 06D 指标、评价与报告组

[06D](../../../V1.0/QSP-06D-Backtest-Metrics与Evaluator-v1.0.md) **FULL_READ：L1–2803**；本次 L1–1400、L1401–2803 阅读，无截断，仅省格式行。固定 BASE_SHA 来源。新增 BKT-024–034，不按每个指标字段拆点；正式计算、完整交易统计、持仓时长、权益回撤、资金占用／无资金时长、评价定义／结果、比较和报告分别可讨论。

| 范围 | 对应 | 限制 |
| --- | --- | --- |
| §1–12，L1–268 | BKT-024/025 | 正式指标仅完整 run，非运行交易输入 |
| §13–43，L269–742 | BKT-025–027 | 完整 Trade 不按 Fill 数；null不伪造0，费用／PnL保留权威 |
| §44–52，L743–888 | BKT-028 | 逐事件完整权益／回撤，不用降采样计算 |
| §53–66，L889–1087 | BKT-026/029/030 | 沿领域资金口径，按冻结开仓要求统计无资金时长 |
| §67–72，L1088–1200 | BKT-024 | 计算／快照技术字段不单列功能 |
| §73–93，L1201–1539 | BKT-031–033 | 约束／目标分离，未知保持未知，严格比较有前提 |
| §94–123，L1540–2068 | BKT-024/028/031/032/034、COM-046 | 报告／持久／任务／查询／观测，执行与指标状态分开 |
| §124–153，L2069–2803 | 同组测试／实施／验收／报告 | 未执行旧测试或开发指令；原未来研究算法未被虚构 |

backtest 34 点，累计 391 点；57/99 份已有正文覆盖：44 全文、13 部分、42 未读。06C 检查点 `4686a931250de43d2c33f5fe7f466558edd1e0c4` 已推送并回读 6 文件一致，干净且 main 未变。

下一处 **15I L1**（6457 行），之后 14G 完整研究界面；本次仅定位 15I 路径／长度和头部 L1–9，不计正文覆盖。14E 仅定位及头部 L1–9，不计正文，留账户／风险全局关联时处理。评价的 FAIL 与 INDETERMINATE 混合约束优先级、PARTIALLY_COMPATIBLE 判定、06C 崩溃／排序关联仍待核。其余 5 模块、完整共性／安全／验收和第 4 步未完，首卡未准备；正常检查点后继续已有授权。

06D 组自检：391 个功能编号唯一连续，785 处本地链接有效；功能引用与来源范围通过，4 文件差异及必要主记录关联已核对。V1.0/V2.0 未改，`git diff --check` 通过；仅文档自检，推送／远端回读待执行。


### backtest 15I 旧实施与验收关联核对

[15I](../../../V1.0/QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md) **FULL_READ：L1–6457**；L1–1400、L1401–2800、L2801–4200、L4201–5600、L5601–6457 分段阅读，无截断，仅省格式行。固定 BASE_SHA；旧 M6 工作安排、AGENTS／状态更新／文档生成／测试／命令均只作为来源，不执行、不覆盖当前 GOV-004 工作流。

| 范围 | 功能对应 | 核对结果 |
| --- | --- | --- |
| §1–9，L1–508 | backtest 简介、BKT-014、共享 TRD-028–033 | 范围及旧实施安排已区分，未新增后端目录 |
| §10–57，L509–1273 | BKT-001–005 | 明确受控来源导入不触发生产恢复，inclusive 边界、冻结内容与质量 |
| §58–87，L1274–1649 | BKT-005–007 | 热身不交易、无未来事实、回放时间与隔离 |
| §88–124，L1650–2066 | TRD-028–033/036/038、BKT-007/012/013 | 模型独立快照，复用正式交易资金，不重复建点 |
| §125–161，L2067–2656 | BKT-014–020 | 补 RunnerSemanticsVersion，稳定逻辑顺序支持跨 run 比较 |
| §162–193，L2657–3050 | BKT-021–023/028–030 | 完成／轨迹／权益／资金，原 artifact 条件不冒充自动部署能力 |
| §194–237，L3051–3607 | BKT-024–030 | 完整指标、TradeRecord 聚合口径和独立后处理状态 |
| §238–274，L3608–4093 | BKT-031–034/016/019–021、COM-002/087/093 | 类型化评价、只读 GET、资源界限和旧进程 RUNNING 推荐失败后重跑 |
| §275–327，L4094–4626 | 上述功能与 COM-046 | 验证矩阵及技术实现／性能，未执行旧测试 |
| §328–407，L4627–6457 | 上述功能的实施／需求／验收映射 | 原58条REQ与325条验收逐段已读，未声明通过／ACCEPTED，不新建旧工作报告 |

不新增编号，仍 391 点。累计 58/99 份有正文覆盖：45 全文、13 部分、41 未读。06D 检查点 `d31f5e6a1aa49acd942813f13503660d1e0af380` 已推送并按远端回读 4 文件一致，干净且 main 未变。

已补清 06C 稳定排序的来源依据，以及 process crash 残留 RUNNING 的推荐处理；15I 同时提及非 canonical 的 INTERRUPTED，保留状态与原因的区分。混合 FAIL/INDETERMINATE 总体优先级、部分兼容细则仍未获答案，继续记录而不阻断提取。

下一原文 **14G L1**（此前仅文件定位，正文未读）；接研究界面与 experiment／Walk-Forward。其余 5 模块、完整共性／安全／验收及第 4 步仍缺，首卡未准备；普通检查点之后直接继续持续目标。

15I 组自检：391 个编号唯一连续，801 处本地链接有效；引用及新增来源范围通过，5 文件实际差异已核对。V1.0/V2.0 未改，`git diff --check` 通过。此为文档来源检查，不是 M6 测试或验收通过；推送／远端回读待执行。


### 14G 研究工作台与 backtest 界面关联

[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) **FULL_READ：L1–3568**；本次L1–1400、L1401–2800、L2801–3568分段读取，无截断，仅省格式行。固定 BASE_SHA。新增 COM-147–153，backtest原34点追加证据；07/08/09/10/11仍缺全文业务提取，界面覆盖不冒充模块完成。

| 范围 | 对应 | 未决或边界 |
| --- | --- | --- |
| §1–11，L1–442 | COM-147–152、COM-002/085/087 | 研究证据无生产权；多人权限DIR-001排除，Job与Run状态映射 |
| §12–28，L443–825 | COM-147、BKT-014/016/022/025/034 | 数据revision身份、quality／hash适配及Exposure定义保留 |
| §29–40，L826–1072 | COM-148 | 实验完整业务待07A/B，materialize条件性DRAFT待核 |
| §41–51，L1073–1246 | COM-149 | IS/OOS／窗口／稳健性业务待08A/B/C |
| §52–68，L1247–1515 | COM-150/151 | Shadow及候选验证正式业务待09/11C/10A |
| §69–89，L1516–1769 | COM-152、BKT-016/019/021/033、COM-073–075/085/087 | 兼容性由后端，attempt不等run，容量阻断非评价失败 |
| §90–108，L1770–2041 | COM-002/018/019、COM-147–152 | typed command／幂等／SSE／离线；不复制新规则 |
| §109–129，L2042–2488 | COM-020/022/023/047/054/094/097/100、COM-151/153 | 大产物元数据／懒加载非任意下载，图表非唯一证据 |
| §130–169，L2489–3568 | 上述界面与业务的测试／需求／实施／验收 | 全文核对，不运行旧命令／不生成旧报告／不宣称验收通过 |

累计398点：market21、strategy76、portfolio41、trading59、account14、backtest34、共性153。59/99份正文已有覆盖：46全文、13部分、40未读。15I检查点 `5eef8765daf89f15398b70cce09819d7e2f7d16c` 已推送并回读5文件一致，干净且main未变。

下一处 **07A L241**（共3397行，L1–240为本轮顶层地图已读）；接07B2853行、08A3749行／08B3636行／08C5180行和15J。本次07/08仅定位文件与长度，不新增正文覆盖。按需复核已有首段与14G界面避免重复编号；其余模块／完整共性／安全／验收与第4步仍缺，首卡未准备，继续既有持续授权。

14G 组自检：398 个功能编号唯一连续，817 处本地链接有效；功能引用及新来源范围通过，5 文件实际差异已核对。V1.0/V2.0 未改，`git diff --check` 通过；模块全文与界面证据的缺口分别记录。此为文档自检，推送／回读待执行。

### experiment 07A 定义、参数空间与候选物化组

[07A](../../../V1.0/QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md) **FULL_READ：L1–3397**；本次L241–1700、L1701–3397续读并必要复核L1–240（定义范围／状态），正文无截断，仅省空行与格式行。固定BASE_SHA。新建有实质内容的experiment稿 EXP-001–012，保留STR-013与COM-148的主记录并补关联，无编号重建。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–28，L1–557 | EXP-001/002/010 | 定义冻结、基线与固定条件；评价范围相同，预热可不同 |
| §29–68，L558–1156 | EXP-003–005 | 类型化参数、规范化、先计原始组合上限、有限约束 |
| §69–84，L1157–1398 | EXP-006–008 | 稳定候选集、剪枝证据与独立基线参照 |
| §85–110，L1399–1797 | EXP-002/006/009/010、STR-013、COM-148 | 回测前冻结CANDIDATE；与04D未来overlay／14G新DRAFT有差异 |
| §111–132，L1798–2144 | EXP-001/003/006/007/012 | 未来自适应、语义hash、物化版本与无效证据 |
| §133–151，L2145–2472 | EXP-001/005/006/009–011、COM-126–132 | 存储／命令、幂等与部分物化续作、READY和preview |
| §152–155，L2473–2531 | COM-046/057、EXP-003 | 敏感输入与日志／低基数指标，不重复拆功能 |
| §156–190，L2532–3397 | 上述能力的测试／旧任务／验收支撑 | 已读，未执行旧命令／报告或测试，无开发授权 |

累计410点：market21、strategy76、portfolio41、trading59、account14、backtest34、experiment12、共性153。59/99份有覆盖：47全文、12部分、40未读。14G检查点 `f4ed49a010076f6c6b95c48097afad67ccca0bad` 已推送并回读5文件一致，干净且main未变。

下一处 **07B L1**（2853行），接08A L241及必要首段、08B/C与15J。实验模块仅定义与候选完成，本次不声称运行／窗口已覆盖；4个尚未建模块、完整共性及第4步仍缺。继续原持续授权，最终准备达标后首卡停下。

07A组自检：410个功能编号唯一连续、833处本地链接有效，来源行号边界及功能引用通过；6文件差异（含新模块）已核对。V1.0/V2.0未改，空白检查通过。此为文档自检，当前保存的推送／回读待执行。

### experiment 07B 运行、评价与恢复组

[07B](../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) **FULL_READ：L1–2853**；本次L1–1450、L1451–2853无截断，省空行／围栏／分隔线。固定BASE_SHA。新增EXP-013–019，补EXP-001/002/008/009/011及COM-148，不重建Backtest或评价器算法。

| 范围 | 对应 | 证据与边界 |
| --- | --- | --- |
| §1–18，L1–545 | EXP-001/002/008/009/013 | 一实验一次生命周期；baseline先成功、等价复用；仍要求执行前物化 |
| §19–30，L546–885 | EXP-013–017/019 | 评价≠执行失败、无winner、并发有界隔离与失败不盲重试 |
| §31–39，L886–1167 | EXP-011/015/016/019、COM-148 | 幂等事件、指标评价链、正式结果、兼容性／null差值、进度 |
| §40–45，L1168–1378 | EXP-017/018 | 取消、终态汇总hash与全候选失败仍可完成 |
| §46–60，L1379–1762 | EXP-011/014/015/019 | 持久事实、恢复先查已有run、结果复用、受控编排 |
| §61–64，L1763–1887 | COM-148/018/046/057 | 研究界面、SSE投影、低基数与密钥保护，规则不重复编号 |
| §65–101，L1888–2853 | 上述能力的测试／旧实施／验收支撑 | 全文对照，未执行原命令／生成旧报告／宣称通过 |

07B未补14G可选新DRAFT动作，差异保留EXP-009；baseline评价可选但candidate链／表要求evaluation的契约差异保留EXP-013，待15J。COMPLETED只表示一致终态，不等于优秀策略或晋升许可。

累计417点，experiment19点，其余数量沿前记录；60/99份有覆盖：48全文、12部分、39未读。07A检查点 `e0a1ce261473cdadc407692e9f617bf587fb32d8` 已推送并回读6文件一致，干净且main未变。下一处 **08A L241**（3749行，L1–240此前已读，必要复核），然后08B/C与15J。其余4模块、完整共性、第4步仍未完成；持续执行授权与首卡最终停点不变。

07B组自检：417个编号唯一连续，847处本地链接有效，功能引用与新增来源范围通过；5文件实际差异已核对，V1.0/V2.0及main未改、空白检查通过。当前检查点推送／回读待执行。

### experiment 08A 滚动窗口、就绪与时间隔离组

[08A](../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) **FULL_READ：L1–3749**；本次L1–1500（含必要复核L1–240）、L1501–2850、L2851–3749分段无截断，省格式行。固定BASE_SHA。新增EXP-020–028，EXP-006/011及COM-149补证据；Walk-Forward仍属experiment，不新增第12模块。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–23，L1–626 | EXP-006/020/024/026 | Study／Plan分离，候选冻结、跨窗口固定条件、资金重置 |
| §24–47，L627–1118 | EXP-021/027/028 | 三段、ROLLING／ANCHORED、step=forward、精确bar边界／数量 |
| §48–72，L1119–1625 | EXP-021/022/024/028 | 最大预热／独立phase、完整末窗、稳定hash与时间角色复用 |
| §73–93，L1626–2025 | EXP-020/022/023 | 结构性隔离数据及已缓存未来结果、就绪证据、语义hash |
| §94–113，L2026–2426 | EXP-011/020–022 | 冻结存储与保留、数量guard、纯planner、预热版本、显式起点不后移 |
| §114–128，L2427–2707 | EXP-011/020/025、COM-149 | 未用前后缀、原子冻结、界面与preview≠正式计划 |
| §129–131，L2708–2754 | COM-046 | 低基数指标／日志关联，不单列字段功能 |
| §132–170，L2755–3749 | 上述能力的测试／旧实施／验收支撑 | 已全文对照，仅文档证据，未执行开发／测试／旧报告 |

08A跨窗口候选身份不含时间／窗口结果，和07A含experimentDefinitionHash的候选身份投影须08B/15J对照，集中EXP-006；HEALTHY质量标签与06A报告适配留EXP-022，未创建新状态。未来模式只保存来源，不批准保留或延期。

累计426点，experiment28点；60/99份有覆盖：49全文、11部分、39未读。07B检查点 `11e2db419d383d10cde85b12f8797d5c1dcc8ed5` 已推送并回读5文件一致，干净且main未变。下一处 **08B L1**（3636行），接08C（5180行）与15J。其余4模块、完整共性、第4步与首卡仍缺；继续原授权。

08A组自检：426个功能编号唯一连续，860处本地链接有效，功能引用与新来源行号边界通过；5文件实际差异已核对，V1.0/V2.0未改、空白检查通过。当前推送／回读待执行，未验证业务运行。

### experiment 08B 滚动执行、准入与窗口选择组

[08B](../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) **FULL_READ：L1–3636**；本次L1–1350、L1351–2700、L2701–3636分段无截断，省格式行。固定BASE_SHA。新增EXP-029–034，取消／恢复／查询／隔离沿EXP-018/019/011/023/024补证据，不复制共用规则，COM-149补界面。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–21，L1–507 | EXP-020/029/032 | 一次执行计划、顺序窗口、fail-stop、预冻结选择政策 |
| §22–35，L508–801 | EXP-006/013/030 | 训练准入，系统失败不能装排除；候选hash相等要求仍待投影解释 |
| §36–50，L802–1071 | EXP-024/031 | 独立验证、基线先行、完整结果后选择 |
| §51–70，L1072–1443 | EXP-023/032 | 仅validation目标、词典序／null排除／稳定tie-break、选择先提交 |
| §71–89，L1444–1775 | EXP-024/033 | Forward基线总有、无选择非失败、等价复用及结果 |
| §90–100，L1776–1973 | EXP-019/029/034 | 窗口与study执行汇总、终态clone、唯一child与不盲重试 |
| §101–118，L1974–2297 | EXP-018/019/023/024/032 | 恢复复用已冻结选择、分阶段取消、故障分类与条件投影 |
| §119–141，L2298–2735 | EXP-011/019/032/034、COM-149/018/087 | 持久性、选择事务、背压、查询／进度／解释，字段不另编号 |
| §142–143，L2736–2774 | COM-046 | 日志及低基数观测 |
| §144–148，L2775–3636 | 上述能力的测试／旧任务／验收支撑 | 全文对照，未执行旧命令／开发或报告 |

08B明确无Evaluator时可凭完整指标准入／选择，但与07B候选结果评价必填仍有接口适配差异；要求跨TRAIN候选hash严格相等但未解释07A日期包含的身份投影，集中EXP-006/013继续15J核对。没有自行裁决。

累计432点，experiment34点；61/99份有覆盖：50全文、11部分、38未读。08A检查点 `b840a65420e2b644815f6bd1ad16b0f769675083` 已推送并回读5文件一致，干净且main未变。下一处 **08C L1**（5180行），之后15J；4模块、完整共性、第4步与首卡尚缺，持续授权不变。

08B组自检：432个功能编号唯一连续，875处本地链接有效，功能引用与新来源行号边界通过；5文件实际差异已核对，V1.0/V2.0未改，空白检查通过。推送／远端回读待执行，未进行运行验证或产品批准。

### experiment 08C 样本外聚合、稳定性与稳健性评价组

[08C](../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) **FULL_READ：L1–5180**；本次L1–1400、L1401–2800、L2801–4100、L4101–5180分段无截断，省格式行。固定BASE_SHA。新增EXP-035–047、补EXP-011及COM-149；所有具体指标归入有意义功能组，未逐字段编号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–10，L1–292 | EXP-035/047 | 正式聚合仅完整COMPLETED；版本与未来方法边界 |
| §11–20，L293–532 | EXP-024/036/037/046 | 资金重置不变，双轨指数及CASH未选，不偷换基线 |
| §21–36，L533–849 | EXP-035 | 来源／完整性、同币种条件、权益时间轴与Return核对 |
| §37–49，L850–1115 | EXP-036/037 | 归一化拼接、乘法复利、跨窗回撤，不复用Portfolio |
| §50–77，L1116–1621 | EXP-038–041 | 覆盖、分布、基线相对事实、泛化、交易池化及null语义 |
| §78–93，L1622–1923 | EXP-042/043 | 选择路径／参数距离，不跨未选间隔、不自动判好坏 |
| §94–105，L1924–2205 | EXP-035、EXP-038–043 | typed指标与版本快照／hash，技术字段不另编号 |
| §106–130，L2206–2650 | EXP-042/044/045 | 显式评价约束／来源、多评价不覆盖、无晋升权 |
| §131–164，L2651–3305 | EXP-035/044/045、COM-046/087 | 确定计算／有界读写、失败不回写Study、幂等、登记规则 |
| §165–176，L3306–3530 | COM-149/046、EXP-011及上述功能 | 界面覆盖／空仓／N/A／POST_HOC显著、错误解释 |
| §177–243，L3531–5180 | 上述能力的测试／旧任务／验收支撑 | 全文已对照，未执行旧命令或开发／测试／生成旧报告 |

08C §161明确RUNNING后关联是POST_HOC，已补§120仅举完成后例子的边界；未解决明确FAIL与不可判同时存在时的总体优先级，以及数值descriptor无min/max的参数距离处理，分别记EXP-044/043；不擅自补算法。07A/B与08A/B候选hash、可选Evaluator及物化跨文差异仍待15J。

累计445点，experiment47点；62/99份有覆盖：51全文、11部分、37未读。08B检查点 `43d4aed3463be0e7ca53795a31ca9c954f4d7c84` 已推送并回读5文件一致，干净且main未变。下一处 **15J L1**，实验核心07A/B及08A/B/C已读并提取，旧实施关联仍缺。其余4模块、完整共性、第4步与首卡尚缺；继续原持续授权，不在普通检查点停止。

08C组自检：445个功能编号唯一连续，891处本地链接有效，功能引用与新来源行号边界通过；5文件实际差异已核对，V1.0/V2.0未改、空白检查通过。当前推送／回读待执行；本检查不等于业务运行、独立评审或产品批准。

### experiment 15J 旧实施与验收关联核对

[15J](../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) **FULL_READ：L1–5893**；本次L1–1400、L1401–2800、L2801–4200、L4201–5400、L5401–5893分段无截断，省格式行。固定BASE_SHA，旧M7工作单／状态／AGENTS／报告／测试命令仅是来源，均未执行；未自称M7验收。全部对应已有EXP-001–047及共性／STR-013，无重复编号。

| 范围 | 对应 | 核对结论 |
| --- | --- | --- |
| §1–11，L1–523 | EXP模块职责及EXP-009／STR-013 | 生命周期补清：公共API草稿→验证→冻结CANDIDATE；无生产权 |
| §12–35，L524–861 | EXP-003–005/010 | typed空间、保护字段、有界计数／预热；约束例子服从07A canonical |
| §36–52，L862–1118 | EXP-006–009 | 时间无关候选身份、轻量剪枝保留强度、状态／顺序示例差异 |
| §53–77，L1119–1483 | EXP-001/002/010/013 | 固定条件／就绪／基线；定义evaluator可空 |
| §78–105，L1484–1861 | EXP-014–019、COM-085/087 | RESEARCH容量；Candidate evaluator可选；失败隔离、取消与恢复 |
| §106–131，L1862–2246 | EXP-006/020–028/045 | 窗口定义、Universe、预热／资金重置；稳健性关联字段的hash分离待明确 |
| §132–175，L2247–2825 | EXP-029–032/023/024 | 窗序、准入、完整验证、纯选择及先冻结；无Evaluator政策显式 |
| §176–192，L2826–3022 | EXP-018/019/033/034 | Forward、基线复用、窗口fail-stop、hash与恢复 |
| §193–232，L3023–3534 | EXP-035–043 | OOS只读、CASH与双轨、复利／回撤、覆盖、稳定性缺公式不猜 |
| §233–255，L3535–3821 | EXP-035/044/045 | typed评价、来源、多结果与不可变版本，未解决混合状态优先级 |
| §256–285，L3822–4238 | EXP-011/014/019、COM-148/149/002/018/046/085/087 | GET无副作用、SSE重取、资源隔离、来源及页面解释 |
| §286–344，L4239–5582 | 以上功能测试、REQ-001–065、旧报告与验收 | 已逐段读取对照，不执行原测试／生成管理文档；REQ-031 terminal比正文COMPLETED宽松，不据此跳失败窗 |
| §345–350，L5583–5893 | 旧实施文档／AGENTS／队列／风险安排及能力总结 | 只作来源，不覆盖当前授权／入口；业务边界回已有主点 |

15J补明普通Candidate Evaluator optional（§83/93）、时间无关identity（§43/110）、公共策略生命周期（§8/48）；07B旧表评价必填与07A旧hash含实验定义仍需契约协调，不把语义澄清扩大为跨文完全一致。15J §64与§88研究条件错误升级范围不同；14G独立DRAFT动作、参数descriptor无域界距离、混合FAIL/不可判总体优先级等尚未裁决。它们是已定位规则／算法差异，不是把未读正文标完成。

累计仍445点：experiment47，其他沿前记录；63/99份有覆盖：52全文、11部分、36未读。08C检查点 `40bdde85a49ddf70285b902a2cb388e670b0a9e8` 已推送并回读5文件一致，干净且main未变。下一处 **09A L241**（此前L1–240为地图读取，必要复核），接09B、15K及COM-150界面。其余4模块／完整共性／第4步未完，首卡未准备；沿原持续授权直接继续。

15J组自检：445个编号唯一连续，918处本地链接有效，功能引用与新增来源行号边界通过；6文件实际差异已核对，V1.0/V2.0未改、空白检查通过。当前推送／回读待执行；未运行历史测试、独立评审或产品验收。

### shadow 09A 活动、公平观察与隔离模拟执行组

[09A](../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) **FULL_READ：L1–6538**；本次L1–1400（含必要复核原L1–240）、L1401–2700、L2701–4000、L4001–5300、L5301–6538。末段回显截断处L6035–6073已以L6025–6078补齐；其余正文无截断，只省格式行。固定BASE_SHA，创建实质shadow稿SHD-001–014，已有模拟能力补TRD-028–033/036/038，不重编号。必要复查03C L426–450、03E L1317–1361以核对恢复边界，不重复计覆盖。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–29，L1–784 | SHD-001–004 | 前向活动、共同条件、冻结可选参照、隔离Run与虚拟资金 |
| §30–48，L785–1127 | SHD-003/006/012/013 | 工程准入／状态／完成与失败，非质量或晋升判断 |
| §49–67，L1128–1458 | SHD-005/006/011 | 预热基线、共同实际起点与终止条件 |
| §68–86，L1459–1825 | SHD-007/008、MKT-016 | 实时／恢复来源，顺序、重复、缺口与内容修订 |
| §87–145，L1826–2949 | SHD-004、TRD-028–033/036/038、STR/POR既有点 | 标准策略／交易／仓位／盈亏复用，不拆重复功能 |
| §146–178，L2950–3536 | SHD-007–010/012/013 | 事件屏障、幂等／崩溃恢复、来源计数及失败 |
| §179–195，L3537–3867 | SHD-011–013 | 不可变终态证据、停止／取消及新活动 |
| §196–229，L3868–4540 | SHD-009/010/014及TRD共享点 | 纯计算／精度、持久化、公共查询与事件，技术字段不建号 |
| §230–240，L4541–4751 | COM-150/046/057、SHD-014 | 来源／模拟标识、结束未平仓、诊断与脱敏 |
| §241–323，L4752–6538 | 上述功能验收例及旧任务／报告／总结 | 已读对应，不执行历史命令或宣称运行验收 |

09A要求运行后补数进入Shadow连续观察，03C/03E限制恢复行情变成新Live机会；语义不能直接混为实盘补买，公共恢复投递与隔离契约待15K。09A保守tick舍入和06B MARKET Fill不机械tick舍入保留模式差异。COMPLETED与样本充分／晋升分开；09B指标与证据尚缺。当前只是提取，不批准取舍。

累计459点：shadow14，其余沿前记录。63/99份有覆盖：53全文、10部分、36未读。15J检查点 `f6f869ef6a9a0290f6d50da0bf6f435ae59acc26` 已推送并回读6文件一致；接续复查仓库／origin／分支正确，工作区和暂存区干净，无Git进行中操作或额外worktree，main未变。仅记录此次实际核对，不扩大验证范围。

下一处 **09B L1**（4431行），接15K（5641行）；后二者本次仅定位。其余3模块、shadow后续、完整共性及第4步仍未完成，首卡未准备；持续授权／最终首卡停点保持不变，普通检查点后继续。

09A组自检：459个编号唯一连续，945处本地链接有效；功能引用／新来源行号及7文件实际差异已核，修正了补关联时的标题位置，主记录仍沿原编号。V1.0/V2.0未改，空白检查通过；当前推送／回读待执行，未作业务运行或独立评审。

### shadow 09B 指标、充分性、评价及晋升证据边界组

[09B](../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) **FULL_READ：L1–4431**；本次L1–1400、L1401–2800、L2801–3650、L3651–4431无截断，省格式行。固定BASE_SHA。SHD-015–024新增10点，按原文推荐职责把通用证据包保存为有实质依据的evolution EVL-001，不把门槛／替换等未读功能标成已完成；COM-150和SHD-014补已有界面与查询。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–10，L1–292 | SHD-015/024、EVL-001 | 事实／指标／评价／证据／决定分离，正式来源完整性 |
| §11–49，L293–1002 | SHD-016–020及SHD-015 | 来源比例、收益／未平估值、曲线风险、仓位统计与行为 |
| §50–59，L1003–1186 | SHD-021 | 冻结参照、typed差异与无参照 |
| §60–98，L1187–1879 | SHD-022–024/015 | 不可变政策、充分性、逐候选规则与重评／重算 |
| §99–108，L1880–2073 | EVL-001 | 只读证据包、缺失前序证据显式、无生产副作用 |
| §109–129，L2074–2408 | SHD-015/018/019/024 | canonical值／来源守恒、初始权益锚点及未来统计边界 |
| §130–157，L2409–2918 | EVL-001、SHD-014/015/021–024 | 持久化／API、条件性归属、规则验证和比较契约 |
| §158–167，L2919–3105 | COM-150/046/057、EVL-001 | 展示N/A／∞、逐check与来源、诊断支撑 |
| §168–238，L3106–4431 | 上述功能测试例／旧任务／验收／报告 | 全文已对照，未运行命令或宣称验收 |

09B §149的minRealtime>1-maxRecovery不单独构成不可能配置（来源守恒下二者都是实时率下界），已明确记SHD-022待澄清；不照搬错误拒绝条件。充分性不足总体INDETERMINATE已明确；充分后FAIL与必需不可判并存优先级尚需15K。Shadow指标输入域独立，PnL／占用／成交主规则引用已有编号，不无限按字段新增。

累计470点：shadow24、evolution1，其余沿前记录。64/99份有覆盖：54全文、10部分、35未读。09A检查点 `d9c132c22b648ce68f345fe99126265aa441268e` 已推送并回读7文件一致，干净且main未变。下一处 **15K L1**（5641行），之后10A **L291**及必要首段、15L；其他核心模块／完整共性／第4步与首卡未完，继续原持续授权。

09B组自检：470个编号唯一连续，961处本地链接有效，功能引用与新增来源行号边界通过；6文件实际差异及主归属已核，V1.0/V2.0未改、空白检查通过。当前推送／回读待执行；未作运行测试或用户验收。

### shadow 15K 旧实施与验收关联核对

[15K](../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) **FULL_READ：L1–5641**；本次L1–1400、L1401–2800、L2801–4200、L4201–5000、L5001–5641无截断，省格式行。固定BASE_SHA。原M8工作批次／AGENTS／队列／文档／测试命令仅作来源，未执行，未自称M8验收。所有业务功能对应已有SHD-001–024、EVL-001及共享TRD/POR/STR/MKT/COM，无新编号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–9，L1–415 | SHD简介、EVL-001与旧实施安排 | 前向／无生产副作用，builder示例归属条件差异保留 |
| §10–42，L416–928 | SHD-001–004/006/011–013 | 冻结／准入／生命周期、角色例与排序hash边界 |
| §43–78，L929–1348 | SHD-005–008、MKT-016 | 激活／预热、恢复formal、来源／quality及冲突／缺口 |
| §79–130，L1349–1883 | TRD-028–033、SHD-004/010、既有STR/POR | 模拟模型／标准领域链，统一预算与资金隔离 |
| §131–153，L1884–2161 | SHD-009–013 | 屏障／重启／失败、终止和完整终态 |
| §154–200，L2162–2793 | SHD-015–020 | 指标与typed数值、初始权益、标准PnL／占用 |
| §201–245，L2794–3342 | SHD-021–024/015 | 比较、充分性、评价政策／状态及重算 |
| §246–259，L3343–3540 | EVL-001 | 冻结证据包，missing typed状态入hash、无Gate决定 |
| §260–274，L3541–3820 | SHD-014、EVL-001、COM-150/018/046 | 持久化复用、GET无隐式计算、请求／SSE／诊断 |
| §275–325，L3821–4579 | 上述功能测试／需求／拒绝条件 | 已逐段读取，不以测试标题另建功能 |
| §326–348，L4580–5641 | 旧实施／报告／验收／最终总结 | 仅来源，不改当前工作流或执行开发命令 |

15K §66明确恢复补数可作活动正式观察，但独立Market投递契约仍缺；REFERENCE／ON_TIME例子服从09A canonical定义，不新增状态。§72未处理revision的条件性例外、§20概括CANCELLED与09A前置限制、§132终态屏障与SKIPPED、member排序含versionId而hash排除UUID等细节仍须合同协调。15K未修正09B §149阈值冲突示例，也未完整列出混合FAIL/不可判优先级；如实保留而非阻断其他提取。

仍470点；65/99份有覆盖：55全文、10部分、34未读。09B检查点 `e67fd5c87ac353d7da81aec4dd6bd7a860d0042e` 已推送并回读6文件一致，干净且main未变。下一处 **10A L291**（5259行，L1–290必要复核），接15L（5223行）、14H（5087行）；本次后三者仅定位路径／长度。evolution核心、research、ai、完整共性和第4步未完，首卡未准备，持续授权与最终停点不变。

15K组自检：470个编号唯一连续，990处本地链接有效，单点引用与来源行号边界通过；8文件实际差异及重复／主记录归属已核，V1.0/V2.0未改、空白检查通过。当前推送／回读待执行；不等于独立评审、业务运行或全局验收。

### evolution 10A 晋升门槛、个人确认与受控切换组

[10A](../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) **FULL_READ：L1–5259**；本次L1–1400（含为定义边界必要复核原L1–290）、L1401–2800、L2801–4100、L4101–5259无截断，仅省格式行。固定BASE_SHA。新增EVL-002–011，既有EVL-001沿用；STR-007/008/009/010/050/052、TRD-004/009、POR-016与COM-026补主规则关联，不重复建立状态／资金／信号点。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–17，L1–387 | EVL-005/007、STR-007–010、TRD-004 | 证据／批准／切换／Live分离，普通SHADOW晋升及in-flight边界 |
| §18–37，L388–753 | EVL-001–004 | 冻结证据、versioned政策和Gate状态／hash |
| §38–58，L754–1147 | EVL-004/005/007 | 不可变请求、expected Champion、个人明确批准与本地事务 |
| §59–69，L1148–1355 | EVL-006/008、STR-009 | 最终复核、年龄／运行修订／身份适用性 |
| §70–94，L1356–1802 | EVL-007/008/011、STR-008 | 单Champion原子切换、指针／缓存／事件、幂等与并发失效 |
| §95–119，L1803–2218 | EVL-009/010、STR-007/010、POR-016 | 拒绝／撤销、专门回退、既有仓位资金不重置 |
| §120–139，L2219–2555 | STR-050/052、TRD-004/009、EVL-011 | 信号基线、已准入边界、可追溯历史与原因 |
| §140–174，L2556–3183 | EVL-002–011、STR-008 | 技术持久化／公共边界／命令查询，不按字段建号 |
| §175–195，L3184–3535 | COM-026/047/046/057、EVL-005/008/010/011 | 明确影响／失效界面；多人分权按DIR-001排除，个人确认不连带删除 |
| §196–296，L3536–5259 | 上述功能验收例与旧任务／报告 | 全文已读，未执行业务命令或宣称验收 |

§200将完整来源的Shadow INDETERMINATE但未达到必需PASS视为Gate INELIGIBLE，源完整性坏则Gate INDETERMINATE，已明确记录。§293 Task2要求runtime输入snapshot，但与§35仅Evidence+Policy确定hash的投影仍需15L核对；动态时间适用性与混合FAIL／不可判总优先级尚未裁决。普通退役有仓可继续管理、回退RETIRED→CHAMPION专门例外、已准入Entry不自动取消均补原主点。

累计480点：evolution11，其余沿前记录。65/99份有覆盖：56全文、9部分、34未读。15K检查点 `ac36ea344682c6d6b52974f4cb00e498014874de` 已推送并回读8文件一致，干净且main未变。下一处 **15L L1**（5223行），接14H（5087行）和11B/C等；后续演化、research、ai、完整共性／全局检查仍缺，首卡未准备，继续原持续授权。

10A组自检：480个编号唯一连续，1012处本地链接有效，单点引用和已检查来源行号边界通过；8文件实际差异及主记录归属已核，V1.0/V2.0未改、空白检查通过。当前提交／推送／回读待执行；不等于独立评审、业务运行或全局验收。

### evolution 15L 晋升治理执行关联组

[15L](../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) **FULL_READ：L1–5223**。分段L1–1400、1401–2800、2801–4100、4101–5223；末段与模块稿合并输出发生截断，L4918–4993已补读，覆盖补齐。固定BASE_SHA。不新增编号，沿EVL-001–011及STR/TRD/POR/COM主点。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–10，L36–500 | EVL-001–011及STR-007/008 | 治理链与模块公共边界，旧批次安排不执行 |
| §11–40，L501–1065 | EVL-002/003 | 冻结政策、状态、显式动态上下文与hash |
| §41–61，L1066–1456 | EVL-004/008/009 | 请求core／失效／拒绝撤销 |
| §62–76，L1457–1688 | EVL-005、COM-054 | 可信个人确认；多人分权排除，旧生产接入安排非当前授权 |
| §77–104，L1689–2101 | EVL-006/007、STR-007/008 | 最终复核／事务／单Champion／失败审计 |
| §105–122，L2102–2346 | STR-009/050/052、TRD-004/009、POR-016 | 运行中版本、准入边界、仓位／资金和信号隔离 |
| §123–134，L2347–2521 | EVL-011、STR-008 | 生命周期记录与事后事件 |
| §135–160，L2522–2891 | EVL-010/007 | 回退与幂等／并发／锁序 |
| §161–189，L2892–3386 | EVL-011、COM-002/026/046/057 | 持久化、typed API、只读界面与诊断 |
| §190–268，L3387–5223 | 上述功能验证及旧实施／验收材料 | 逐段读取，不执行测试／报告命令，不宣称业务验收 |

15L §31–38及§197–198补明10A动态上下文：runtime/asOf仅在policy使用时形成语义contextHash／check facts并纳入评价，evaluatedAt非直接hash字段；证据时间基准明确createdAt。§93明确失效提交但不建批准／切换。混合FAIL与完整性不可判的全局优先级仍未定义，不替原文裁决。没有重复建字段、表、测试或技术规则点。

累计480点。66/99份有覆盖：57全文、9部分、33未读。10A检查点 `e69fa84ec12662e24b13c3e01929e9643fc284cf` 已推送并回读8文件一致，干净且main未变。下一处 **14H L1**（5087行），后续11A–E；演化生成／验证、research／ai、完整共性和全局检查仍缺，首卡未准备，持续授权不变。

15L组自检：480个编号唯一连续，1033处本地链接有效，单点引用与已检查来源行号边界通过；8文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局验收。

### 14H AI研究与演化工作台组

[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) **FULL_READ：L1–5087**，分L1–1300、1301–2700、2701–3950、3951–5087，输出无截断，仅省格式行。固定BASE_SHA。新增COM-154–165共12个界面功能，沿既有共性交互／自动化边界／晋升主点，不按字段、API或测试建号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–10，L50–564 | COM-054/156/162 | 事实／解释与自动研究上限，旧多角色权限排除 |
| §11–20，L565–722 | COM-154/155 | 总览／provider安全状态及会话详情 |
| §21–37，L723–919 | COM-156/157 | 上下文来源、事实分区和记忆 |
| §38–58，L920–1189 | COM-158/159 | 假设及反事实限制／评价来源 |
| §59–79，L1190–1406 | COM-160 | typed提案／MutationPlan与DRAFT-only物化 |
| §80–111，L1407–1782 | COM-161–164 | 计划／工具政策／预算／个人研究门 |
| §112–137，L1783–2079 | COM-165/157、EVL-004 | 演化谱系／验证交接与记忆整编 |
| §138–170，L2080–2420 | COM-155/156/161、COM-054/057 | provider、会话控制、冻结计划snapshot与来源 |
| §171–193，L2421–2721 | COM-002/018与上述工作台 | typed API、幂等、SSE、离线及结构示例 |
| §194–248，L2722–3359 | COM-154–165、COM-057/126–140 | 界面细节／错误／安全／留存 |
| §249–265，L3360–3559 | COM-020/023/046/094/100/153 | 有界查询、资源、缓存及可访问性 |
| §266–323，L3560–5087 | 上述功能验证及旧实施材料 | 全文阅读，未执行开发／测试／报告命令 |

14H各session/hypothesis/Program/autonomy/Mutation操作状态明确服从11系正式模型，本组不把显示示例当已核实业务契约。已记录页面不能隐式model/tool/materialize/next iteration、物化只DRAFT、研究个人Gate不等晋升、预算unknown非0、DENY正常可见、记忆保留provenance等用户能力。11A–E正文仍可能补充／纠正相关规则，后续必须补主模块关联，不以界面覆盖冒充后端完整提取。

累计492点（共性165，其他沿前记录）。67/99份有覆盖：58全文、9部分、32未读。15L检查点 `0eae672b2b488a9b3e84bf6ad64f153701ca7e4c` 已推送并回读8文件一致，干净且main未变。下一处 **11A L311**，建立模块前可必要复核L1–310上下文／职责，后接11B–E；research／ai尚未建树，演化生成／验证、完整共性及全局检查仍缺，首卡未准备，持续授权不变。

14H组自检：492个编号唯一连续，1056处本地链接有效，单点引用／已检查来源行号通过；5文件实际diff已核，尾部空行问题已修复，V1.0/V2.0未改。检查点提交／推送／回读待执行；不等于全局语义验收。

### 11A 研究上下文、模型产物与研究记忆组

[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) **FULL_READ：L1–4865**。本次L1–1300（L1–310为建新模块职责／边界必要复核）、1301–2600、2601–3800、3801–4865无截断，仅省格式行。固定BASE_SHA。新建ai AIR-001–010、research RSH-001–011；evolution补EVL-012（AI策略草稿），共新增22点，不按字段／表／测试拆号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–8，L28–309 | ai/research简介、COM-054 | 用途／归属／公共边界与旧非目标 |
| §9–29，L310–668 | AIR-001/002 | 会话及精确context／evidence／policy |
| §30–55，L669–1049 | AIR-004/005/007、STR-021 | 提示版本、模型快照／usage／预算及非在线交易 |
| §56–80，L1050–1378 | AIR-006 | 结构化产物／claim／citation及数字校验 |
| §81–98，L1379–1643 | RSH-001/002/011、EVL-012 | 假设、问题及实验／策略提案物化 |
| §99–130，L1644–2074 | RSH-006–010、AIR-003 | 记忆修订／范围／检索及context预算摘要 |
| §131–150，L2075–2331 | RSH-003/004、AIR-002/003 | 证据质量、建议／反事实、终态facts和选样 |
| §151–165，L2332–2509 | AIR-008/010 | 有界重试／repair与新session比较 |
| §166–181，L2510–2701 | RSH-005–008 | 复核、记忆发布、来源及冲突／替代 |
| §182–210，L2702–3084 | AIR-002/005、EVL-012、RSH-011、COM-054/057 | 输入／工具／公开命令／草稿来源及保存保护 |
| §211–239，L3085–3468 | COM-047/154–164、AIR-007/008 | 审计、已有界面／诊断及默认disabled独立运行 |
| §240–320，L3469–4039 | 上述功能验收例与AIR-003 | 测试作为来源，含必需证据缺失／抽样及性能 |
| §321–322，L4040–4071 | AIR-009 | 取消与迟到响应不发布 |
| §323–326，L4072–4865 | 上述功能旧实施／验收／总结 | 已读未执行命令，不宣称业务测试通过 |

差异如实保留：11A正式会话状态比14H细且无部分界面等待／预算态，记忆type/status和14H展示分类／保留态不同；11A假设TESTING/INCONCLUSIVE/RETIRED与14H命名待11D。11A只读工具与14H研究Job/mutation能力待11E分层；正式no-hard-delete与12F受控purge仍待全局协调。没有自行统一状态、放宽AI权限或批准采用某模型／自治方案。

累计514点：AIR10、RSH11、EVL12，共性165，其他沿前记录。67/99份有覆盖：59全文、8部分、32未读。14H检查点 `0dda82c8d3695601e6f78118d384162c25627152` 已推送并回读5文件一致，干净且main未变。下一处 **11B L141**（既有L265–320只在必要关联时复核；L1–140定义可必要复核），后续11C–E。演化生成／验证、研究反事实／编排、完整共性和全局检查未完，首卡未准备，持续授权不变。

11A组自检：514编号唯一连续，1093处本地链接有效；AIR/RSH引用已纳入检查，全部模块与共性显式链接后的行号边界通过（同句后续未链接来源另分段，不误归前链接）。8个变更文件含2份新模块已实际回读，V1.0/V2.0未改，空白检查通过。提交／推送／回读待执行，不等于全局覆盖／独立评审或用户验收。

### 11B 确定性策略变更与草稿物化组

[11B](../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) **FULL_READ：L1–5642**；本次L1–1400（含为候选职责／边界必要复核L1–140、265–320）、1401–2800、2801–4200、4201–5642无截断，仅省格式行。固定BASE_SHA。新增EVL-013–019共7点，EVL-012沿用并补物化／恢复，RSH-005/011、STR-011、EXP-001和COM-160/165补关联。不按操作字段／私有方法／测试另建号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–7，L29–341 | evolution简介、EVL-012–019 | 职责／纯变更及旧非目标 |
| §8–25，L342–637 | EVL-013、RSH-005/011 | 来源review与具体值／范围分流 |
| §26–36，L638–792 | EVL-014 | versioned policy和保护字段 |
| §37–58，L793–1091 | EVL-015 | typed绝对操作与冲突／canonical排序 |
| §59–81，L1092–1389 | EVL-014–016 | 预算／bounds／注册能力／指标依赖和warmup |
| §82–101，L1390–1651 | EVL-015、既有STR | 参数可变、平台信号／退出／研究条件不偷改 |
| §102–144，L1652–2246 | EVL-015–018 | 冻结plan／验证／纯应用／diff／兼容及hash |
| §145–170，L2247–2601 | EVL-012/018、STR-011 | DRAFT-only／去重／lineage／命名／幂等恢复 |
| §171–186，L2602–2801 | RSH-011/005、EXP-001 | 范围路由、count guard及逐proposal复核 |
| §187–215，L2802–3205 | EVL-013/016/017 | base生命周期／evidence／冻结policy-capability再验证 |
| §216–243，L3206–3555 | COM-047、EVL-012/017/019 | audit／public命令／preview／持久化与不硬删 |
| §244–266，L3556–3896 | COM-160/165/046/057/106 | 工作台、诊断与独立开关 |
| §267–396，L3897–5642 | 上述功能验收与旧实施材料 | 已全文读，不执行开发／测试／报告命令 |

本组补明具体候选与参数范围分开、数据定义与平台算法分开、NO_OP不建新版本、semantic duplicate不绕生命周期、已冻Plan不偷换policy/capability。仍保留§31无ACTIVE阻物化与§210旧policy可apply但最终物化条件不完整、§213不可判未出现在application enum、跨不同plan语义去重原子契约未充分规定。11B默认可用DRAFT base与开头immutable base须靠明确snapshot/hash检查解释，未把草稿当永久不可变。未来随机演化／GA／crossover／Bayesian等非目标不等本轮用户取消。

累计521点（EVL19，其他沿前记录）；67/99份有覆盖：60全文、7部分、32未读。11A检查点 `5e443681b9d27410e8a840d8d4ec4e0f16594fb5` 已推送并回读8文件一致、干净且main未变。下一处 **11C L1–28、L111起**，原L29–110、290–390仅必要关联复核，后续11D/E。研究编排／反事实、验证循环、完整共性及全局检查仍缺，首卡未准备，持续授权不变。

11B组自检：521个编号唯一连续、1108处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；8文件实际diff已核，V1.0/V2.0未改，空白检查通过。普通检查不等于全局语义验收。提交／推送／远端回读待执行。

### 11C 候选验证与有界演化循环组

[11C](../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) **FULL_READ：L1–6042**。本次L1–1450、1451–2900、2901–4400、4401–6042分段，末段工具汇总截断后已明确补读L5445–6042；此前已见L4401–5444。仅省格式行；原L29–110、290–390为候选冻结／状态定义必要关联复核。固定BASE_SHA。新增EVL-020–033共14点；冻结仍在STR-005、阶段引擎沿BKT/EXP/SHD，不按字段／私有方法／测试拆号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–6，L31–304 | EVL-020/021 | 职责／研究与生产边界及默认链 |
| §7–17，L305–463 | STR-005 | 显式冻结与review/lineage条件 |
| §18–48，L464–939 | EVL-020/028 | 活动定义／初代／候选／角色与稳定顺序 |
| §49–74，L940–1275 | EVL-021–024 | 计划／证据状态／进阶与复核 |
| §75–103，L1276–1650 | EVL-022/023/031、BKT/EXP/SHD | 已有研究引擎对接及公平Shadow |
| §104–112，L1651–1774 | EVL-001/033 | 仅证据交接与不可变结果 |
| §113–136，L1775–2097 | EVL-025–027 | 预算／停止／父集 |
| §137–162，L2098–2482 | EVL-028/033、AIR-002、RSH-006 | 代际review／新候选／记忆与摘要 |
| §163–186，L2483–2780 | EVL-029–031/021 | 暂停／停止／有界retry及新计划 |
| §187–204，L2781–3020 | EVL-021–023/001 | 条件身份／check／晋升边界 |
| §205–224，L3021–3247 | AIR-002、RSH-002/006、EVL-026/028 | 真实失败上下文／假设／NO_ACTION |
| §225–252，L3248–3567 | EVL-022/024/025/032 | 公平调度／幂等恢复／复核 |
| §253–271，L3568–3842 | EVL-020/032/033、COM-047 | 持久化／审计／公共命令与编排边界 |
| §272–298，L3843–4208 | COM-151/165/046/106、EVL-029/030 | 工作台／诊断／开关 |
| §299–434，L4209–6042 | 上述功能验证及旧实施材料 | 已读，未执行开发／测试／报告命令 |

本组保留实质差异：11C固定候选version/config验证与08系可逐窗选择不同候选的OOS归属未完整衔接；HOLD是进阶决定但部分文段作Candidate状态称呼；混合FAIL／不可判check优先级、首个VALIDATED停止与整代完成屏障、Resume的active-policy检查与冻结旧policy引用仍未明确。未把这些差异自行统一，也不以此阻断其余文档提取。11C晋升交接入口要求VALIDATED和完整Shadow，通用EVL-001可表达missing并不因此自动取消。

累计535点（EVL33，其他沿前记录）；67/99份有覆盖：61全文、6部分、32未读。11B检查点 `734f5adce04d57647f23102351a3f6ca0c09f685` 已推送并回读8文件一致、干净且main未变。下一处 **11D L1–28、L101起**，既有L29–100、260–340仅必要关联复核，后接11E。研究假设／反事实／编排、完整共性和全局检查仍缺，首卡未准备，持续授权不变。

11C组自检：535个编号唯一连续、1133处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；11文件实际diff已核，修正停止条件的交叉编号，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行；不等于全局语义验收。

### 11D 假设登记、证据评价与反事实研究组

[11D](../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) **FULL_READ：L1–5561**。本次L1–1400、1401–2800、2801–4150、4151–5561无截断，仅省格式行；原L29–100、260–340作假设职责／origin必要复核。固定BASE_SHA。新增RSH-012–024共13点，已有RSH-002假设与RSH-004建议沿用。必要复查11B L793–910、1390–1505（formal operation／Signal约束），14H L1050–1190（重放显示），09A L2354–2388（同模型成本约束），均不算新文件覆盖。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–4，L30–260 | research简介、RSH-012–024 | 用途与模拟／事实／因果边界及旧非目标 |
| §5–36，L261–691 | RSH-002/012/015 | 假设／origin／类型／scope及状态 |
| §37–48，L692–856 | RSH-012/023 | 登记／证据边界与独立follow-up |
| §49–79，L857–1249 | RSH-013/014 | 预先判据／充分性／复验／完整variants |
| §80–108，L1250–1671 | RSH-016/017 | 反事实定义／typed干预／受控条件 |
| §109–130，L1672–1959 | RSH-018–020 | 压力／公共引擎／forward公平与slice |
| §131–145，L1960–2168 | RSH-021 | 权威差值／typed undefined／非因果 |
| §146–176，L2169–2617 | RSH-014/015 | 不可变证据／确定性评价／反证与更新 |
| §177–188，L2618–2776 | RSH-006/012/016、AIR-006 | 记忆与AI来源限制 |
| §189–208，L2777–3035 | RSH-017/018/020/022、EXP-001 | 预算／既有候选与实验／压力结果／媒介 |
| §209–228，L3036–3304 | RSH-012/021/023/024 | review／权威来源／精确复用／恢复／hash |
| §229–245，L3305–3554 | RSH-012/015/022/024、COM-047 | 持久记录／公共命令／审计／不硬删 |
| §246–273，L3555–3921 | COM-158/159/046/106 | 界面与诊断／开关 |
| §274–389，L3922–5561 | 上述功能验证及旧实施材料 | 已读，未执行开发／测试／报告命令 |

11D确认假设正式状态沿11A，14H的UNDER_TEST/INDETERMINATE/SUPERSEDED仍需显示适配；registration自身有SUPERSEDED。原文还未完整说明11D component增删如何对应11B七类operation、14H三种replayType如何映射正式媒介、Shadow V1同fee/slippage与成本压力研究适配、undefined FAIL政策与必需指标不可判优先级、Study执行态与result/evaluation态混用。已保留功能用途和证据，不自行造新枚举、因果算法或已批准取舍。

累计548点（RSH24，其他沿前记录）；67/99份有覆盖：62全文、5部分、32未读。11C检查点 `1f62d69485b83dafc43e2300b92c55107e596bc6` 已推送并回读11文件一致、干净且main未变。下一处 **11E L1–28、L91起**，原L29–90、275–345仅必要关联复核；其后补完整共性与未读工程／前端／验收材料。第4步与首卡未做，持续授权不变。

11D组自检：548个编号唯一连续、1156处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；9文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 11E 长期研究计划、能力边界与自动编排组

[11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) **FULL_READ：L1–6396**。本次L1–1450、1451–2900、2901–4400、4401–5450、5451–6396无截断，仅省格式行；原L29–90、275–345为职责／边界必要复核。另必要复查11A L2702–2904工具policy，确认只读范围与11E新增研究写／执行能力的差别。固定BASE_SHA。新增RSH-025–040及AIR-011共17点，不按字段／私有方法／测试拆号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–5，L29–309 | research/ai简介、RSH-028/033 | 自动研究用途与生产边界，旧非目标 |
| §6–17，L310–495 | RSH-025/027 | Program／Objective与单次Run |
| §18–34，L496–760 | RSH-026 | typed DAG／版本／校验 |
| §35–53，L761–987 | RSH-027/032/037 | task依赖／attempt与timeout |
| §54–60，L988–1078 | AIR-011、RSH-026 | 结构化AI计划／独立校验 |
| §61–84，L1079–1432 | RSH-028/033/034 | 工具registry／自治及限制overlay |
| §85–94，L1433–1567 | RSH-029 | 精确个人Gate及过期 |
| §95–118，L1568–1878 | RSH-030/031 | 统一预算／停止／有界迭代与child扣减 |
| §119–136，L1879–2105 | RSH-027/039 | immutable输入输出／Outcome |
| §137–160，L2106–2388 | RSH-033/032、AIR-002/007 | 会话／工具审计／调度 |
| §161–198，L2389–2797 | RSH-035–038 | 暂停／停止／重试恢复及事务 |
| §199–242，L2798–3297 | RSH-028/033/034、AIR-011 | fail-closed／范围／拒绝／计划可信边界 |
| §243–267，L3298–3567 | RSH-032/035/039 | 公平额度／版本／hash／模型来源 |
| §268–285，L3568–3806 | RSH-025–028/040 | 模板／compile／显式启动／可选schedule |
| §286–290，L3807–3856 | DIR-001排除多人分工；RSH-029保留个人来源 | 不把角色枚举继承为产品需求 |
| §291–318，L3857–4233 | RSH-027/033/038/039、COM-047 | 审计／持久化／public command／adapter |
| §319–348，L4234–4632 | COM-161–164/046/106 | 界面／诊断／开关及AI独立性 |
| §349–458，L4633–6396 | 上述功能验证及旧实施材料 | 已读，未执行开发／测试／报告命令 |

11E正式三级ASSISTED/SUPERVISED/BOUNDED_AUTONOMOUS与14H显示示例及11C两类执行mode需明确映射。工具边界已提取，但11A仅read-only model tools与11E受profile约束研究写／执行工具的session/toolPolicy协商未完整展开；动态AI下一步计划怎样纳入每Run单一frozen workflow、个人Gate批准消费和多层资源预算原子归属也保留待明确。不以这些实现／契约缺口取消功能，不继承旧RESEARCH_VIEWER/RESEARCHER/ADMIN多人分权。

累计565点（RSH40、AIR11，其他沿前记录）；67/99份有覆盖：63全文、4部分、32未读。11D检查点 `8da1e6c62cd4db7a955d1b82650e3c388734bf12` 已推送并回读9文件一致、干净且main未变。下一处 **15O L1**，核对AI／研究／演化旧实施；后续10F/14E及剩余共性／工程／验收材料。11A–E专项已全文提取不代表全项目准备完成；第4步与首卡未做，持续授权不变。

11E组自检：565个编号唯一连续、1183处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；7文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 15O AI／研究／演化实施关联组

[15O](../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) **FULL_READ：L1–7479**。L1–1400已在11E提交期间读，随后L1401–2800、2801–4250、4251–5750、5751–7479；末段工具汇总截断于L6506–6696附近，已显式补读L6490–6708。仅省格式行，固定BASE_SHA。必要复查11B L793–910正式operations及15O L539–710职责／provider，不重复计覆盖。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–11，L1–612 | 三模块简介与已有职责／旧实施材料 | 旧M12入口、work units非当前授权；context语义归research |
| §12–54，L613–1403 | AIR-001–010 | provider配置／会话／冻结上下文／模型／结构产物 |
| §55–69，L1404–1657 | RSH-006–010 | 版本记忆／发布政策／检索 |
| §70–93，L1658–2040 | RSH-028/033/034 | 工具registry／profile／自治及上限 |
| §94–116，L2041–2437 | EVL-012–019、RSH-011 | proposal／mutation／DRAFT；保留操作表差异 |
| §117–142，L2438–2818 | STR-005、EVL-001/021–024 | freeze／三阶段验证与证据交接 |
| §143–166，L2819–3188 | RSH-012–024 | 登记／反事实／评价／来源 |
| §167–215，L3189–3975 | RSH-025–039、AIR-011 | Program／Run／DAG／task／gate／预算／恢复 |
| §216–242，L3976–4339 | EVL-020–033 | 有界代际／全部证据／兼容复用／终态 |
| §243–257，L4340–4568 | COM-166、AIR-005/007/008 | FakeModel／provider／双层预算／核心独立 |
| §258–288，L4569–5134 | 以上域查询／COM-154–165/046/047/057 | 持久化／只读API／界面／审计；多人角色按DIR-001排除 |
| §289–338，L5135–6016 | COM-166及对应功能 | 验证条件／凭据保护／重试／结果／异步界面 |
| §339–373，L6017–7479 | 对应功能要求及旧实施／验收材料 | requirement／拒绝／exit／报告与命令已读，不执行 |

本组新增COM-166一项共性验收支撑，累计566点（COM166，其他沿前记录）；不按测试名／字段／私有方法重复拆点。15O §102操作示例与11B §38正式表不一致且要求服从11B，已留EVL-015；vector可选／未来表述差异留RSH-010。15O确认研究权限与双层预算，但未完整消除旧只读session协商、动态计划纳入frozen workflow、跨层预算原子归属、单候选WF身份及混合状态等契约缺口。

累计68/99份有覆盖：64全文、4部分、31未读。11E检查点 `2455f8213e1b85497da90e88b54f7ae2e47d7db0` 已推送并回读7文件一致，工作区当时干净且main未变。下一处 **10F L1**，然后14E及其余共性／工程／验收材料；第4步全局与首卡仍未完成，持续授权不变。

15O组自检：566个编号唯一连续、1199处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；7文件实际diff已核，修正上下文请求快照的章节引用，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行；不等于全局语义验收。

### 10F 上线验收与分阶段启用组

[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) **FULL_READ：L1–5702**。L1–1400、1401–2800、2801–4250、4251–5702无截断，仅省格式行；固定BASE_SHA。新增COM-167–176共10点，复用发布／配置／迁移／备份／恢复／风险／Guard／Champion主记录，不按单个check或测试再拆号。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–7，L35–308 | COM-167 | 用途与边界；旧非目标 |
| §8–22，L309–542 | COM-109、COM-168 | 发布／环境身份，保留12E状态模型差异 |
| §23–36，L543–756 | COM-167/168 | 计划／检查／结果 |
| §37–44，L757–865 | COM-101/105/169 | 配置与重新验收 |
| §45–55，L866–999 | COM-114 | 迁移证据 |
| §56–74，L1000–1246 | COM-171、COM-118–125/055/057 | 备份／恢复演练及凭据隔离 |
| §75–101，L1247–1556 | COM-168/171、MKT/ACC/EVL/POR | 沿公共事实核行情／账户／Champion／risk |
| §102–119，L1557–1770 | TRD-059、COM-170 | Guard与无真实副作用dry-run |
| §120–175，L1771–2503 | COM-171、COM-079/117、TRD/ACC/POR | 故障／观测／界面／指南／回退；多人安排排除 |
| §176–186，L2504–2648 | COM-172 | 个人上线许可与失效 |
| §187–207，L2649–2920 | COM-173–175、POR-030 | 阶段cap／人工扩容／快速收紧 |
| §208–225，L2921–3181 | COM-174–176 | 首单／启动／中止／稳定观察 |
| §226–245，L3182–3496 | COM-168/169 | 不可变证据／expiry／公共命令 |
| §246–256，L3497–3626 | TRD-059、COM-172 | Guard与授权消费缺口 |
| §257–273，L3627–3884 | COM-168/172/174–176/046/047 | 界面／诊断／审计 |
| §274–390，L3885–4721 | 上述功能验证条件 | 全文核对，包含attempt并发／重试和Guard cache |
| §391–394，L4722–5702 | 上述功能及旧实施材料 | 任务／验收列表／报告已读，未执行命令 |

原文差异保留：LaunchAuthorization Stage1后可CONSUMED但ARM仍要求ACTIVE；验收双flag=false与flag改变需完整重验，向启用状态的过渡未完备；abort Guard BLOCKED与EXIT_ONLY继续持仓管理不能自动同时满足；required FAIL和不可判混合优先级未全。10F/12E发布状态与12F保留清理的契约仍待全局协调，不自行裁决或扩权。

累计576点（COM176，其他沿前记录），69/99份有覆盖：65全文、4部分、30未读。15O检查点 `3ca05a51a746cb67f9dcb986608ed801a5b647d6` 已推送并回读7文件一致，工作区当时干净且main未变。下一处 **14E L1**，原文此前仅标题定位未正文阅读；后续剩余共性／工程／验收。第4步与首卡未做，持续授权不变。

10F组自检：576个编号唯一连续、1218处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；7文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 14E 风险／对账／Live安全界面关联组

[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) **FULL_READ：L1–6263**。本次L1–1400、1401–2800、2801–4250、4251–5400、5401–6263无截断，仅省格式行；此前只有标题定位，不算已读。固定BASE_SHA，无新增编号，沿已有功能主记录补界面与关联，不将每个字段／event／测试拆点。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–17，L42–566 | COM-048/003，TRD-050 | 职责／自动收紧边界；多人分工排除 |
| §18–40，L567–904 | COM-049、POR-028/038 | 风险观察和来源／状态适配 |
| §41–69，L905–1289 | COM-051/052、ACC-005/006/008 | 对账差异／外部活动／请求与修复分离 |
| §70–138，L1290–2153 | COM-048、TRD-049/050/054/059 | 控制／限制／Guard／release review／证据与timeline |
| §139–170，L2154–2507 | COM-049/051/052 | 查询／来源／治理导航 |
| §171–213，L2508–2952 | COM-002/048/052 | typed命令／single safety surface／只读GET |
| §214–238，L2953–3264 | COM-018/048 | 同源revision／SSE／离线保守显示 |
| §239–265，L3265–3516 | COM-049/052 | 依赖freshness／delta／run provenance |
| §266–308，L3517–3969 | COM-047/048、TRD-050/054 | 来源／多cause／release结果区别请求 |
| §309–338，L3970–4233 | COM-002/022/048/049/052 | 治理导航／精确时间／独立操作面及提交复核 |
| §339–369，L4234–4572 | COM-019/020/046/047/057 | 部分失败／资源／诊断／审计／脱敏 |
| §370–379，L4573–4682 | COM-023 | 键盘／状态文字／移动端边界 |
| §380–436，L4683–5367 | 上述功能验证与来源要求 | 全文对照，测试／REQ不作独立用户功能 |
| §437–446，L5368–6263 | 上述功能及旧实施材料 | 指南／任务／报告／验收清单已读，未执行命令 |

14E状态示例要求适配正式模型：RiskPolicy APPROVED、RiskSnapshot INDETERMINATE/FAILED、Reconciliation MATCHED/MISMATCH、Guard DISARMED以及缺EXIT_ONLY的Live示例不自动扩／改域状态。14E no-auto-insert与10B后台真实Fill补录已区分UI和恢复，效果披露契约仍待明确；14E全解除条件与10D逐级恢复不能混成直接set NONE。12P就绪／Go-Live被引用但尚未全文核，继续下一组，不据界面声称已实现治理。

累计576点不变，70/99份有覆盖：66全文、4部分、29未读。10F检查点 `7a737be2451d37e016f70aaafd02aa2cf678594c` 已推送并回读7文件一致，工作区当时干净且main未变。下一处 **12P L1**，再接14J及其余共性／工程／验收材料；第4步与首卡仍未做，持续授权不变。

14E组自检：576个编号唯一连续、1238处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；7文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 12P 当前就绪审查与个人上线治理组

[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) **FULL_READ：L1–6948**。本次分L1–1400、1401–2800、2801–4250、4251–5600、5601–6948读取，无截断，仅省格式行；固定BASE_SHA。新增COM-177–185九点，已有观察／中止／阶段限额等沿主记录补核，旧实施／测试命令只作来源。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–8，L43–469 | COM-169/177 | 验收与当前就绪边界 |
| §9–26，L470–762 | COM-177/178 | 目录／typed证据／context／适用性 |
| §27–36，L763–907 | COM-178/179 | 审查与个人决定 |
| §37–45，L908–1043 | COM-178/180 | 阻断及不可冒充PASS的例外 |
| §46–72，L1044–1359 | COM-177、已有模块权威 | 政策与全领域证据 |
| §73–91，L1360–1608 | COM-181/182、COM-113 | 计划／窗口／冻结／精确批准 |
| §92–108，L1609–1875 | COM-183/184、TRD-049/059 | 即时复核／顺序启用／结果查询 |
| §109–124，L1876–2138 | COM-176/173 | 观察与首单／资本来源 |
| §125–146，L2139–2463 | COM-175/185 | 中止／恢复／完成 |
| §147–176，L2464–2943 | COM-177–184/047/002 | 新鲜度／命令／审计持久化；多人分工排除 |
| §177–214，L2944–3430 | COM-048/178/181/184/176/185/085/046/083 | 界面／jobs／监测／模块权威 |
| §215–244，L3431–3806 | COM-181/173/175、EVL-007 | 个人可操作性／限额／仓位／异常 |
| §245–268，L3807–4114 | COM-176/169/185/057/127 | 首单可后补／不可变记录／关联验收 |
| §269–276，L4115–4410 | COM-079及上述能力 | 指南及旧实施任务 |
| §277–318，L4411–5009 | 上述能力验证来源 | 全读未执行测试／环境命令 |
| §319–350，L5010–5415 | COM-178/185/084/176 | 报告／后续事项／技术健康非收益 |
| §351–377，L5416–5777 | COM-178–185/083 | 变化／总流程／事件不自动启用／人工证据边界 |
| §378–415，L5778–6231 | COM-177/181/182/184、TRD-059 | 环境／额外证据／并发／持久恢复 |
| §416–419，L6232–6948 | 上述能力及旧验收／报告材料 | 全读，不声称实现或验证完成 |

12P在10F之上定义当前就绪、个人计划批准和执行，未取消10F。保留具体差异：10F授权消费与12P批准映射；Guard状态改变使旧context失效但计划又先arm；12P起始DISABLED与10F EXIT_ONLY过渡；12P既有risk/config资本上限与10F额外stage cap；中止时安全退出与BLOCKED Guard。无自然交易可FIRST_LIVE_TRADE_PENDING完成观察不等豁免10F已配置最少完成交易数；按适用政策明确，不私定产品取舍。

累计585点（COM185，其他沿前记录），71/99份有覆盖：67全文、4部分、28未读。14E检查点 `813be64d9d9083fb7a44a6e38e21168af027630a` 已推送并回读7文件一致，工作区当时干净，main未变。本段压缩后核对本地／实际远端仍该SHA且干净，不扩大为所有恢复场景实测。下一处 **14J L1**，后续剩余共性／工程／验收；第4步全局与首卡未完，持续授权不变。

12P组自检：585个编号唯一连续、1261处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；7文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 14J 发布、部署、配置与上线操作界面组

[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) **FULL_READ：L1–5123**。本次L1–1400、1401–2800、2801–4100、4101–5123无截断，仅省格式行；固定BASE_SHA。必要复查12E L634–748、1800–1855正式candidate／release／deployment状态，不重新计覆盖。无新增功能编号，原开发／测试／文档生成命令未执行。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–10，L48–567 | COM-002/003 | 边界／旧非目标；多人分工排除 |
| §11–30，L568–836 | COM-109–111 | 发布／证据／撤销 |
| §31–42，L837–1013 | COM-112 | 变更／批准／失效 |
| §43–69，L1014–1375 | COM-115/116/169 | 部署／恢复／验证／验收失效 |
| §70–91，L1376–1640 | COM-114/117 | 迁移／兼容／回退与restore导航 |
| §92–126，L1641–2088 | COM-101–105 | 配置／typed修改／激活收敛／drift |
| §127–146，L2089–2295 | COM-106/107 | 开关版本／边界／退出 |
| §147–178，L2296–2685 | COM-169/178/182/184 | 验收与当前就绪／批准／Arm／Enable |
| §179–214，L2686–3155 | COM-002/018 | 正式API／capability／SSE／确认；组件清单为实现支撑 |
| §215–240，L3156–3489 | COM-020/057/047/023 | 有界查询／安全／审计／可访问性 |
| §241–291，L3490–4201 | 上述能力验证／traceability来源 | 全文已读，测试／REQ不新拆功能 |
| §292–303，L4202–5123 | 上述能力／旧实施材料 | 指南／任务／报告／验收全读未执行 |

14J Deployment显示PLANNED/SUCCEEDED/ROLLBACK_REQUIRED/INDETERMINATE与12E正式CREATED/COMPLETED/ROLLBACK_PENDING等需适配；Readiness当前状态不混入12P Review审批态。configChangeSetRef补出关联但未完整解决12E ConfigBundle与12G ChangeSet的批准绑定。原文mobile只读／desktop优先作为待讨论建议，个人必要确认保留，组织角色不恢复。

累计585点不变，72/99份有覆盖：68全文、4部分、27未读。12P检查点 `2e71a8df995561b619d46efdd6a3cfe1ffbb9b7d` 已推送并回读7文件一致、工作区当时干净且main未变。下一处 **12A L1**，接12B、14K及其余共性／工程／验收；第4步与首卡仍未完，持续授权不变。

14J组自检：585个编号唯一连续、1286处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；4文件实际diff已核，V1.0/V2.0未改，空白检查通过。一次追加因既有四级标题定位中止，已只补未执行段并核无重复，不影响已有成果。提交／推送／远端回读待执行，不等于全局语义验收。

### 12A 个人可信入口、执行来源与审计边界组

[12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) **FULL_READ：L1–5329**。本次L1–1400、1401–2800、2801–4200、4201–5329无截断，仅省格式行；固定BASE_SHA。无新增编号；原角色目录／权限清单／bootstrap不按字段新增产品能力，旧开发／测试命令未执行。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–9，L22–419 | COM-003/053/054/047 | 职责／旧非目标／单workspace |
| §10–24，L420–657 | COM-053 | 认证模式／稳定身份／会话状态 |
| §25–48，L658–996 | COM-054/047/053 | 实际与发起来源／委托／assurance只是契约 |
| §49–77，L997–1409 | COM-003 | 旧角色目录、授予撤销及admin bootstrap按DIR-001排除 |
| §78–104，L1410–1850 | COM-054、EVL-005、TRD-049 | 服务端能力边界／Human确认／独立业务条件 |
| §105–120，L1851–2120 | COM-047/057 | 不可变actor及安全／业务审计／拒绝可追 |
| §121–150，L2121–2509 | COM-053/054 | session／缓存权威／异步／IdP故障 |
| §151–165，L2510–2687 | EVL-005、TRD-049、COM-054 | 个人晋升／生产动作；组织分权排除 |
| §166–172，L2688–2782 | RSH-033/034、COM-054 | 研究委托与权限收紧 |
| §173–179，L2783–2865 | COM-047/057 | 归因IDs／留存／隐私 |
| §180–200，L2866–3187 | COM-053/047/003 | me/logout／审计查询；角色管理不继承 |
| §201–226，L3188–3542 | COM-047/046/053/057 | 持久化／缓存／观测／启动保护 |
| §227–332，L3543–4290 | 上述能力验证／效率／来源支撑 | 全文已读，未运行测试 |
| §333–340，L4291–5329 | 上述能力及旧实施／验收材料 | 角色建议按DIR-001排除，命令未执行 |

12A原production OIDC／DEV_STATIC隔离是历史方案，个人本地认证形式仍须讨论，不能将DIR-001本地使用降为dev。MFA／独立M2M／offline break-glass不是已实现要求。12A支持个人晋升批准后SYSTEM代执行并保留双方来源，未赋予AI批准权；AI与AUTOMATION实际工具能力应取各自ceiling，11A/11E协商缺口仍记录。多人角色及组织分工排除不连带移除会话、密钥、真实审计和自动来源保护。

累计585点不变，73/99份有覆盖：69全文、4部分、26未读。14J检查点 `5315df94cd0933259e72939f63beda85e115ba5c` 已推送并回读4文件一致，工作区当时干净且main未变。下一处 **12B L1**，再接14K及其余共性／工程／验收；第4步和首卡未做，持续授权不变。

12A组自检：585个编号唯一连续、1297处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；7文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 12B 秘密来源、凭据操作与网络安全基线组

[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) **FULL_READ：L1–5610**。本次L1–1400、1401–2800、2801–4200、4201–5610无截断，仅省格式行；固定BASE_SHA。新增COM-186–188三项功能组，秘密来源／轮换／健康／防泄沿既有点，不按provider类型、字段、headers或测试拆号。旧实现／安装／CI／测试命令未执行。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–5，L24–299 | COM-045/055/056/057/186–188 | 职责／原非目标 |
| §6–43，L300–837 | COM-045/047 | 用途／短期秘密／provider／cache |
| §44–74，L838–1190 | COM-055/045、AIR-002/005 | profile／环境／能力与业务gate分离 |
| §75–88，L1191–1372 | COM-045/057 | 外部注入policy／缺失／扫描支撑 |
| §89–95，L1373–1458 | COM-055 | 有界健康、不下单与默认昂贵推理 |
| §96–120，L1459–1732 | COM-056 | 轮换／并发／撤销／inflight限制 |
| §121–156，L1733–2172 | COM-057/186、AIR-002、RSH-006 | 防泄／管理端／context与memory |
| §157–192，L2173–2595 | COM-186/187/053 | TLS／proxy／输入／URL/SSRF |
| §193–199，L2596–2681 | COM-045 | 安全文件路径／alias |
| §200–238，L2682–3149 | COM-055/056/054/047 | 元数据API、Human动作、UI／审计／持久化 |
| §239–252，L3150–3320 | COM-188/110 | 启动基线／只读展示／漏洞扫描hook |
| §253–277，L3321–3587 | COM-186/057/053 | 不可信输入／XSS／session／MFA未来 |
| §278–289，L3588–3733 | COM-055/046/057 | expiry／告警／安全日志 |
| §290–407，L3734–4517 | 上述功能验证和性能支撑 | 全读，未运行测试／外部调用 |
| §408–420，L4518–5610 | COM-056/057及上述能力／旧实施材料 | 无新微服务；泄漏处理／示例／验收命令只读 |

Secret store厂商实现、自动外部密钥创建／轮换、HSM/KMS/WAF等原非目标不冒充本轮取消决定。秘密provider ENV可由生产policy显式允许，不能把示例配置当绝对禁用；UI/API不收发明文。原文轮换有Abort但未完整给ACTIVATED后与外部撤销状态的前提，已留COM-056；现存in-flight请求不能被QSP REVOKED记录反向抹除。个人认证／暴露拓扑／技术选型尚未批准。

累计588点（COM188，其他沿前记录），74/99份有覆盖：70全文、4部分、25未读。12A检查点 `8767afe1ef2c5db429404c61eb202946ad1b98c5` 已推送并回读7文件一致、工作区当时干净且main未变。下一处 **14K L1**，再接12M及剩余共性／工程／验收；第4步与首卡未做，持续授权不变。

12B组自检：588个编号唯一连续、1313处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；6文件实际diff已核并补准入口TLS章节，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 14K 身份、凭据、安全发现与审计界面组

[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) **FULL_READ：L1–5194**。本次L1–1400、1401–2800、2801–4100已无截断读取，4101–5194输出中部截断后补读4471–4760填齐；只省格式行，固定BASE_SHA。新增COM-189一项安全发现跟踪，其他沿既有点补核；旧开发／测试／生成文档指令未执行。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–17，L47–676 | COM-003/054/057 | 边界及Actor差异 |
| §18–59，L677–1251 | COM-003/053 | 旧组织目录／AccessReview排除；个人会话 |
| §60–74，L1252–1443 | COM-188/189 | 当前安全与发现 |
| §75–109，L1444–1839 | COM-055/056/057 | 凭据／轮换／撤销与状态适配 |
| §110–139，L1840–2229 | COM-047/189 | 审计／安全发现／条件完整性显示 |
| §140–158，L2230–2497 | COM-054/003/188 | 委托与旧权限审查 |
| §159–182，L2498–2822 | COM-002/053/057/186/187 | typed命令／Web保护 |
| §183–221，L2823–3352 | COM-018/047/055/056 | SSE与界面交互 |
| §222–233，L3353–3494 | COM-020/100 | 有界查询／缓存非权威 |
| §234–293，L3495–4325 | 上述能力与COM-023 | 验证／可访问性／traceability全读 |
| §294–306，L4326–5194 | 上述能力／旧实施材料 | 任务报告验收与最终约束全读未执行 |

14K的AI_SESSION/AUTOMATION“明确设计的自动收紧”与12A禁止直接生产控制有差异，未授予新权限；principal/credential/validation显示态与正式枚举需适配，审计chain验证、逐session撤销及风险接受均保持条件性，后端不足不伪称完整契约。组织角色及AccessReview按DIR-001排除。

累计589点（COM189），75/99份有覆盖：71全文、4部分、24未读。12B检查点 `089458264cfe677abac3fc0fe38093adaa900c12` 已推送并回读6文件一致、工作区干净且main未变。本段恢复复核同SHA、origin及分支正确，暂存／工作区干净，远端main未变；仅该实际场景，不扩大为所有恢复验证。下一处 **12M L1**，其后剩余共性／工程／验收；第4步和首卡未做，持续授权不变。

14K组自检：589个编号唯一连续、1327处本地链接有效，全部模块／共性显式来源行号边界及功能引用通过；4文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 12M 统一时间、时钟观察与政策组

[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) **FULL_READ：L1–4957**。本次L1–1400、1401–2800、2801–4100、4101–4957无截断，仅省格式行；固定BASE_SHA。新增COM-190/191两组，健康观察与业务时间归属沿既有编号补核，不按接口／字段／测试拆新点，旧开发／测试／配置／NTP命令未执行。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–43，L35–861 | COM-190、MKT-004、TRD-017、POR-034 | 时间来源／UTC／迟到与未来时间 |
| §44–69，L862–1192 | COM-058/191 | 样本／偏移／健康／jump |
| §70–95，L1193–1568 | COM-190/085/088/107/047/022 | 超时／lease／expiry／安排 |
| §96–120，L1569–1873 | STR-016、BKT-006、TRD-017、COM-190 | 模式时间／顺序／精度／范围 |
| §121–153，L1874–2297 | COM-058、TRD-052/054 | 安全／启动／采样／暂停恢复 |
| §154–178，L2298–2634 | COM-046/058/191 | 观测／查询／个人采样／政策边界 |
| §179–187，L2635–2754 | COM-058/169 | 持久证据／验收／恢复 |
| §188–211，L2755–3021 | COM-190及上述业务点 | 测试时间与顺序边界 |
| §212–236，L3022–3300 | COM-058/191 | 采样预算／source／政策版本／快照 |
| §237–258，L3301–3572 | COM-046/140/053/044 | 监测／备份／身份／签名时间 |
| §259–268，L3573–3728 | COM-058/079 | 启动与操作指南 |
| §269–302，L3729–4957 | 上述能力／旧实施与验证来源 | 全读未运行测试或命令 |

12M明确不改06A inclusive评价边界，固定多worker持久lease使用DB权威；时钟异常不造SELL、恢复不自动ReArm。保留12M未来offset compensation与10C/15N既有补偿描述的范围差异、host可选与DR全部source验证的适用性，以及12H非UTC安排和12M production默认不支持local-time的边界，未私定取舍。安全上界及政策MIXED分类细化仍待设计讨论。

累计591点（COM191），76/99份有覆盖：72全文、4部分、23未读。14K检查点 `076101a1be7cb3742c7bb6eab709bc0d2e7faed8` 已推送并回读4文件一致、工作区当时干净且main未变。下一处 **12I L1**，再接剩余共性／工程／验收；第4步与首卡未做，持续授权不变。

12M组自检：591个编号唯一连续、1346处本地链接有效，全部模块／共性来源行号边界及功能引用通过；9文件实际diff已核并补准UTC日区间引用，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 12I 接口契约、重复命令与投影同步组

[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) **FULL_READ：L1–6799**。本次L1–1400、1401–2800、2801–4200、4201–5500、5501–6200、6201–6799无截断，仅省格式行；固定BASE_SHA。新增COM-192/193两点，已有界面命令／SSE／查询／安全等沿原点补核，不逐endpoint、schema、字段或错误码拆号。原开发／CI／测试命令未执行。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–23，L32–638 | COM-192 | 契约边界／版本／目录 |
| §24–69，L639–1299 | COM-022/002/057/047 | 表示／命令／校验／错误 |
| §70–110，L1300–1892 | COM-193/002/085 | 重复请求／恢复／async与Job边界 |
| §111–129，L1893–2171 | TRD-049、COM-002 | 生产命令／修订／GET/DELETE语义 |
| §130–150，L2172–2433 | COM-020 | 有界查询及一致性 |
| §151–167，L2434–2648 | COM-192/002 | 契约验证与客户端 |
| §168–196，L2649–2996 | COM-018 | 投影同步／重连／freshness |
| §197–224，L2997–3313 | COM-186/047/046 | 安全／审计／监测 |
| §225–236，L3314–3463 | COM-192/109/169 | 兼容／发布／验收 |
| §237–269，L3464–3891 | COM-193/002/057 | 持久恢复／结果／安全错误 |
| §270–292，L3892–4195 | COM-192/193/018/057 | 文档与测试支撑／retention／秘密边界 |
| §293–329，L4196–4653 | COM-002/193/020/186/047 | 客户端未知结果／cache／恢复／审计 |
| §330–352，L4654–4978 | COM-018/057/193/085 | SSE契约／归因／分层去重／背压 |
| §353–394，L4979–5482 | COM-002/192/022、TRD-049 | 批量限制／typed命令／strict DTO |
| §395–428，L5483–6799 | 上述能力验证／旧实施材料 | 全读未运行或生成实现报告 |

12I重复请求只保证同logical command，不替代Job／订单／Fill身份；浏览器取消不是业务取消，UNKNOWN不可强制完成或删记录重试。SSE snapshot first与cursor的无遗漏交接未完整规定，后续前端专项核对；§283未来专用秘密通道不放宽12B/14K当前UI/API不收明文边界。一般no-hard-delete不覆盖12F正式保留／purge审批；契约实现与测试仍非本轮任务。

累计593点（COM193），77/99份有覆盖：73全文、4部分、22未读。12M检查点 `6471f52705422910558885a94bcab2487c1ef9ad` 已推送并回读9文件一致、工作区当时干净且main未变。下一处 **14M L1**，再接14N及剩余共性／工程／验收；第4步与首卡未做，持续授权不变。

12I组自检：593个编号唯一连续、1361处本地链接有效，全部模块／共性来源行号边界及功能引用通过；5文件实际diff已核并补准strict DTO／批量限制／SSE版本引用，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 14M 系统验收、需求追溯与证据界面组

[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) **FULL_READ：L1–5539**。本次L1–1400、1401–2800、2801–4200、4201–5539无截断，仅省格式行；固定BASE_SHA。新增COM-194–206十三组，区分系统验收与10F生产验收，正式13A–E核心尚未读，不以view代完整契约；字段、stage、错误与测试不各自拆号。旧开发／测试／运行环境／报告命令未执行。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–14，L45–637 | COM-169/194/199、COM-003 | 边界／派生权威／总览；组织分权不继承 |
| §15–24，L638–775 | COM-194 | 要求／出处／义务 |
| §25–39，L776–1021 | COM-195 | 场景与fixture边界 |
| §40–59，L1022–1296 | COM-196/197/206 | 环境／run／失效／历史 |
| §60–75，L1297–1555 | COM-198/203 | 证据适用／新鲜／复用 |
| §76–91，L1556–1773 | COM-194/199 | 追溯／双门槛／例外边界 |
| §92–103，L1774–1932 | COM-200/201 | 影响／回归缺口 |
| §104–132，L1933–2276 | COM-202/197 | RC阶段／attempt／正式状态待核 |
| §133–148，L2277–2485 | COM-204/205/110 | 构包／核验／复核绑定 |
| §149–156，L2486–2575 | COM-194/199 | 矩阵／双向定位 |
| §157–171，L2576–2751 | COM-206/198 | 隔离／reset／时间 |
| §172–192，L2752–3040 | COM-002/018/196–206 | capability／API／SSE |
| §193–219，L3041–3433 | COM-023/196–206/110 | 上下文／历史／复用／环境UX |
| §220–236，L3434–3674 | COM-057/020/047/023 | 安全／性能／审计／可访问性 |
| §237–300，L3675–4527 | 上述能力验证及traceability来源 | 全读，测试要求不是执行结果 |
| §301–313，L4528–5539 | 上述能力／旧实施材料 | 任务／报告／验收全读未执行 |

14M反复要求真实来源、latest applicable valid及保留失败，不可人工洗绿；与本轮建树检查是不同事情。新增十三组先据界面正文可定位，正式13A–E/12K/L/N未核，不能宣称完整验收链：run/gate/debt状态及invalidation／reuse批准、exact candidate与acceptance-only failpoint构建、ValidationGateHash与pack阶段生成顺序仍待核心原文。SSE仅补invalidate/refetch，未解除12I snapshot/cursor交接缺口。

累计606点（COM206），78/99份有覆盖：74全文、4部分、21未读。12I检查点 `282403cf23dda0795d2471fd25f044ef00ad4345` 已推送并回读5文件一致、工作区当时干净且main未变。下一处 **13A L1**，接13B/C/D/E先完成本组正式关联，再接14N及12K/L/N等剩余材料；第4步和首卡未做，持续授权不变。

14M组自检：606个编号唯一连续、1383处本地链接有效，全部模块／共性来源行号边界及功能引用通过；4文件实际diff已核，V1.0/V2.0未改，空白检查通过。提交／推送／远端回读待执行，不等于全局语义验收。

### 13A 系统验收正式核心与跨模块场景组

[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) **FULL_READ：L1–5583**。本次L1–1400、1401–2800、2801–4200、4201–5583无截断，仅省格式行；固定BASE_SHA。新增COM-207一项政策，沿14M既有点补正式来源。所有验收场景是业务功能的证明要求，不各建重复功能；未启动harness、环境／测试／外部服务或执行旧实施命令。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–6，L39–400 | COM-196/199/206 | 系统闭环／边界／旧非目标 |
| §7–22，L401–633 | COM-206 | exact artifact／配置／环境／reset |
| §23–51，L634–1030 | COM-195/196/198/207 | 目录／整套run／政策／typed步骤断言与trace |
| §52–62，L1031–1242 | STR-016/051/059、TRD-001/004/005/016/018、POR-001/004/012/014/018/024 | BUY/SELL/HOLD/无资金/partial/dust已有功能场景 |
| §63–74，L1243–1457 | TRD-015/022/043/052/054、MKT-011/012/016、COM-058/059/100、POR-030–040 | UNKNOWN／gap／重启／时钟／完整性／风险／Kill与ReArm |
| §75–83，L1458–1622 | BKT-006/022/024、EXP-001/006/013/029/035、SHD-004/008、EVL-003/005/007/008/015、RSH-001/002、AIR-002/006、COM-054 | 研究链／晋升／AI拒绝，非盈利保证 |
| §84–88，L1623–1716 | COM-193/085/105/109/115 | HTTP去重／worker fencing／漂移／部署／供应链 |
| §89–100，L1717–1928 | COM-169/177–185/119/122–124/140/066–071/057/053、COM-003 | 模拟上线／中止／DR／事故／防泄；组织RBAC排除 |
| §101–120，L1929–2204 | COM-195/196/023 | 分组／真实use case／有界等待 |
| §121–138，L2205–2451 | COM-198/199/204/197/207 | 子证据包／正式gate／失败分类 |
| §139–178，L2452–2946 | COM-195/206/018 | 版本／独立性／fault harness／真实UI与SSE |
| §179–203，L2947–3256 | COM-198/046/196 | 权威证据／观测／执行次序 |
| §204–225，L3257–3530 | COM-198/199/110/169/054/207 | 归属与动态就绪／可选testnet／个人及SYSTEM边界 |
| §226–250，L3531–3833 | COM-047/198/199/201/046 | 持久化／保留／UI／回归缺口 |
| §251–280，L3834–4350 | 上述能力验证／指南与旧实施来源 | 全文已读未执行 |
| §281–311，L4351–4701 | COM-199/207/206 | 门槛组合／新目录／runtime资源／test隔离 |
| §312–340，L4702–5583 | COM-196/054/201/207及旧实施材料 | 隔离runner触发／本地适用／阶段建议／报告验收只读 |

13A AcceptanceRun含整catalog的scenarioResults，14M同名view单scenario+attempt须区分；scenario SKIPPED和正式run/gate枚举不能被view丢弃。13A主要CI/scripts且production只读，而14M提供请求入口，隔离控制面界限需13B/D/E；local仅开发预查、正式发布approved CI/staging是历史方案，DIR-001个人本地适用尚待讨论。exact released artifact与不携带harness/injector仍待13B/N明确钩子方案。SystemAcceptanceEvidencePack是子包，不等最终RC EvidencePack。13A缺Q0 trace已阻系统门槛，与14M另立coverage gate的组合待13C；Q1 waiver规则待12K。NO_CAPITAL等场景简写不覆盖原模块正式reason catalog。

累计607点（COM207），79/99份有覆盖：75全文、4部分、20未读。14M检查点 `027b44852bf7decbe5752d178ca92c3c5356595d` 已推送并回读4文件一致、工作区当时干净且main未变。其发布首次自动权限审查超时、命令未启动；核对HEAD／暂存未变后按工具仅重试一次同范围成功，未扩大权限或改安全配置。下一处 **13B L1**，接13C/D/E及剩余共性／工程／验收；第4步与首卡未做，持续授权不变。

13A本组自检：逐项实际diff已审；607个编号连续且唯一、1397处本地引用与来源范围有效；业务场景沿既有主编号，未自动批准具体功能。V1.0/V2.0对BASE无差异，git diff --check通过；只有STATE/COMMON-REVIEW/INVENTORY/workspace README四文件。本句是本地自检，不预写发布成功。

### 13B 验收环境、确定前置与外部模拟组

[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) **FULL_READ：L1–5633**。四段L1–1400、1401–2800、2801–4200、4201–5633均无截断，仅省格式行；固定BASE_SHA。新增COM-208/209，生命周期细节留已有COM-206，未运行任何fixture、重置／清理命令或测试。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–8，L37–413 | COM-206/208/209 | 边界／旧排除及工程布局 |
| §9–52，L414–1043 | COM-206 | 版本拓扑／exact artifacts／guard／bootstrap与自检 |
| §53–93，L1044–1527 | COM-208 | typed确定fixture与独立corruption |
| §94–152，L1528–2224 | COM-209/190/054 | 外部模拟／验收钟／failpoints／身份 |
| §153–175，L2225–2483 | COM-206/208 | dirty／reset／snapshot |
| §176–183，L2484–2576 | COM-198/208 | provenance与显式bypass |
| §184–222，L2577–3030 | COM-206/209/196/054 | 产物边界／内部控制／CI隔离／故障 |
| §223–250，L3031–3406 | COM-195/208 | 完整业务lineage示例和范围声明 |
| §251–268，L3407–3625 | COM-206/209 | 模板迁移／self-check／fake协议 |
| §269–284，L3626–3773 | COM-209/190 | 时间签名／限流／有界故障 |
| §285–299，L3774–3931 | COM-198/206/046 | manifest／证据／资源／harness API |
| §300–317，L3932–4134 | COM-054/046/206 | Actor／观测／安全teardown |
| §318–338，L4135–4370 | COM-196/208/200 | 环境流程／cache／fixture格式及依赖影响 |
| §339–374，L4371–4806 | 上述能力验证义务 | self-test／生产隔离／模板／manifest；已读未执行 |
| §375–384，L4807–5633 | COM-079及旧实施材料 | 指南／实施任务／报告／验收清单，不继承执行指令 |

13B明确浏览器不可直达内部clock/failpoint控制，但未给14M请求到harness代理契约。same exact artifact与production image无failpoint runtime类仍并存；profile缺bean不等image无类，留12N/13D。§266可选Binance facade与§267至少Binance兼容子集需厘清；不把provider-neutral fake说成adapter已验。LOCAL_SYSTEM本地build不作formal release evidence的旧要求与DIR-001本地实际产品仍需政策适用讨论。组织角色测试矩阵已排除，其余个人认证／来源上限不删。

累计609点（COM209），80/99份有覆盖：76全文、4部分、19未读。13A检查点 `41d187ebf1b12218afabf176dd2c41a1bf32921b` 已推送并回读4文件一致、当时干净且main未变。下一处 **13C L1**，接13D/E；第4步与首卡未做，持续授权不变。

13B本组自检：实际diff已审，609个编号连续唯一、1408处引用及关联来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四个授权文档变化。尚未执行原文所列运行测试或用户验收，发布结果随后实际核验。

### 13C 需求与场景追溯、覆盖及回归组

[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) **FULL_READ：L1–5103**。L1–1400、1401–2800、2801–4100、4101–5103无截断，仅省格式行；固定BASE_SHA。新增COM-210，已有registry／scenario／coverage／impact等沿COM-194–209补核；本轮不是V1 RequirementRegistry发布、CI或产品运行验收。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–5，L20–326 | COM-194/195/198/199 | 正式追溯边界／排除 |
| §6–30，L327–701 | COM-194 | 要求身份／风险／义务与版本来源 |
| §31–58，L702–1101 | COM-195/198 | 场景boundary／断言／证据契约 |
| §59–87，L1102–1446 | COM-198/199/201 | 双向trace／coverage状态／gap与例外 |
| §88–101，L1447–1633 | COM-200 | 机器辅助impact与Human语义复核 |
| §102–107，L1634–1771 | TRD-015/022、POR-003/024、COM-054/058/124 | UNKNOWN／守恒／AI／DR／时钟既有业务义务示例 |
| §108–141，L1772–2158 | COM-195 | 覆盖维度／维护／flaky／权威断言 |
| §142–146，L2159–2212 | COM-198/203 | 证据适用性／复用边界 |
| §147–161，L2213–2383 | COM-194/199 | 双gate并列／registry完整性 |
| §162–178，L2384–2588 | COM-201/195 | debt／defect／incident／场景拆合历史 |
| §179–196，L2589–2843 | COM-194/195/199/200/201/054 | 校验／界面／来源上限 |
| §197–208，L2844–3005 | COM-194/198/047/210 | 持久版本／审计／旧发布当前重评 |
| §209–222，L3006–3243 | COM-195及13A映射业务编号 | GROUP-A–G完整目录与要求，无新业务点 |
| §223–240，L3244–3482 | COM-200/201/198/199 | review／report／发布与配置等关联 |
| §241–259，L3483–3709 | COM-198/199/201 | 测试层级／权威证据／只读与治理API |
| §260–278，L3710–3915 | COM-200/194/198/046 | impact preview／工程分层／正式发布／报告／观测 |
| §279–305，L3916–4390 | 上述能力验证与COM-079／旧实施材料 | 指南／任务／测试义务已读未执行 |
| §306–320，L4391–4572 | COM-194 | 分期旧建议／完整性review／Markdown上位来源 |
| §321–323，L4573–5103 | 旧实施报告与上述能力验收约束 | 已读，不继承命令和开发授权 |

13C确证SystemAcceptanceGate与ReleaseCoverageGate均须PASS，coverage侧Q1可policy+Human例外但不得改原状态；执行侧13A required全PASS与12K waiver组合仍待12K/13D。13C gap枚举与14M debt view不同对象，debt完整转态/暂接受仍待13E；scenario四档风险补足14M但13A三档需适配。新registry不改历史release，current compatibility另结果。全部group业务义务沿13A前表对应，组织RBAC排除保留个人认证及真实Actor防越权。

累计610点（COM210），81/99份有覆盖：77全文、4部分、18未读。13B检查点 `5393009c95287e01b7f0e0eed7477c55519cb143` 已推送回读4文件、当时干净且main未变。下一处 **13D L1**，接13E；第4步与首卡尚未完成，持续授权不变。

13C本组自检：实际diff与关键语义对应已核；610个编号连续唯一、1420处引用及来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过，仅四个授权文档变化。不以文档自检替代运行测试／用户批准。

### 13D 发布候选验证、证据复用与正式证据包组

[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) **FULL_READ：L1–5348**。四段L1–1400、1401–2800、2801–4200、4201–5348均无截断，仅省格式行；固定BASE_SHA。新增COM-211–213，既有执行/证据/失效/复用沿原编号；没有运行任何CI、build、验证stage或发布产品证据包。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–8，L32–439 | COM-202/204 | 验证链与旧排除／阶段顺序 |
| §9–33，L440–785 | COM-202/211 | 冻结context／versioned pipeline／DAG |
| §34–66，L786–1233 | COM-202/197 | 已有stage／attempt／失败分类，不每stage新点 |
| §67–84，L1234–1502 | COM-198 | typed证据与适用性／freshness |
| §85–97，L1503–1677 | COM-204/205 | manifest／semantic hash／可见历史 |
| §98–111，L1678–1869 | COM-202/212/199 | run与聚合gate／有限例外 |
| §112–140，L1870–2229 | COM-203/200 | stage特定复用／impact／hotfix |
| §141–155，L2230–2382 | COM-202/211/198 | 有界rerun／cancel／环境 |
| §156–178，L2383–2699 | COM-204/205/110 | 不可变pack／核验／Human批准／时间 |
| §179–208，L2700–3088 | COM-202/198/054/047/046 | UI／API／Actor／持久／观测 |
| §209–226，L3089–3298 | COM-202/204/205 | 各gate组合／required证据／安全export |
| §227–248，L3299–3582 | COM-211/203/197/202 | profile／选择／formal invalidation |
| §249–272，L3583–3832 | COM-198/202 | report／展示／取消与extractor |
| §273–283，L3833–3937 | COM-211/202 | CI编排与typed evaluator边界 |
| §284–296，L3938–4096 | COM-213/204 | 包发布／撤销／幂等／可重复hash |
| §297–324，L4097–4467 | 上述能力验证义务 | 测试矩阵／并发约束／retention／DR，已读未执行 |
| §325–338，L4468–5348 | COM-079及旧实施／报告 | 指南／任务／CI建议／验收约束，只读 |

13D明确gate先于pack，gate模型不含packHash；但required RC-EVIDENCE-PACK自身是否排除聚合selection与hash自包含规则未明，仍记缺口。§188 Human-only publish与§291允许policy SYSTEM publish并存。§38 frontend build与不可rebuild candidate的界限仍待12N；13B failpoint类产物边界未解决。invalidation可Human或typed SYSTEM+证据审计，但14M请求批准态链及规则范围尚未完整；13D聚合例外不改子gate，Q1与12K组合继续核。§232 source-bound例外只按subject和policy解释，不能跨digest复用系统验收。

累计613点（COM213），82/99份有覆盖：78全文、4部分、17未读。13C检查点 `6cb65cd2c8f29e225ae11ec3e5d8b105ec5176db` 已推送回读4文件、当时干净且main未变。下一处 **13E L1**，其后14N、12K/L/N及其他剩余；第4步及首卡未做，持续授权不变。

13D本组自检：实际diff与发布／失效／例外边界逐项审阅，613个编号连续唯一、1435处引用及来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四个授权文档变更。本地检查不冒充产品运行验证或已推送。

### 13E 候选退出、已知问题与运行准备组

[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) **FULL_READ：L1–4380**。L1–1400、1401–2800、2801–4380均无截断，仅省格式行；固定BASE_SHA。新增COM-214–221；多岗位OperationalOwnership/signoff/Operations团队接收按DIR-001排除，个人确认必要性／合并尚未决定。并未生成真实部署包、执行release/部署或新增聊天交接文件。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–7，L33–440 | COM-214/215/220/221 | 退出验证→发布准备，非授权部署/Live |
| §8–18，L441–611 | COM-214 | versioned exit criteria及不可豁免 |
| §19–26，L612–739 | COM-215 | evaluation/decision/context |
| §27–33，L740–829 | COM-216 | KnownIssue及未修复语义 |
| §34–42，L830–950 | COM-217 | residual risk/Human接受及禁止项 |
| §43–47，L951–1027 | COM-218 | typed notes/impact |
| §48–66，L1028–1264 | COM-219/114/117/122 | 兼容预评、迁移／回退／restore条件 |
| §67–78，L1265–1422 | COM-220/101/106/055/056/046/079 | 配置／安全／观测／runbook要求不重复执行功能 |
| §79–84，L1423–1498 | COM-003/221 | 组织owner/职责分离排除，个人确认待讨论 |
| §85–97，L1499–1691 | COM-219/220 | 窗口／环境期望／不可变manifest |
| §98–109，L1692–1862 | COM-221/220 | 原signoff/接收与staleness，个人适用待讨论 |
| §110–124，L1863–2079 | COM-215/110/112 | blocker／eligibility复用12E状态机 |
| §125–137，L2080–2251 | COM-169/218/216/217 | 预期与实际、版本和新问题失效 |
| §138–153，L2252–2465 | COM-219/114/117/220/192 | production base冲突／rollback／backup／API |
| §154–179，L2466–2877 | COM-215–221/054/047 | typed API/Actor/持久历史/界面 |
| §180–195，L2878–3080 | COM-046/110/112/169/220 | 发布提示／既有治理关联／清单非权威 |
| §196–228，L3081–3699 | 上述能力验证义务与旧实施材料 | 指南／任务／tests，已读未执行 |
| §229–235，L3700–3787 | COM-195及COM-214–221 | 新增handoff系统场景／coverage要求 |
| §236–238，L3788–4380 | 旧实施报告及上述能力约束 | 只读，不继承命令/批准 |

13E§118明确复用12E状态机、不另造READY平行状态，补13D建议状态的定位。13E不含AcceptanceDebt完整转态、14M暂接受或验收run失效请求批准链；13A–E读完仍列原文契约不足，不再误记“未读13E即可补齐”。其KnownIssue/Risk/ExitBlocker不是上述对象，不能偷换。多人流程排除不等删除个人版本/回退/秘密/运行准备信息；各个人确认层数留讨论，不自行合并或批准。13D pack发布Human/SYSTEM、自包含hash及13B failpoint产物边界差异仍未解决。

累计621点（COM221），83/99份有覆盖：79全文、4部分、16未读。13D检查点 `dcd83d7f0c0af472ef3219a71d33dff5dd3d5a2a` 已推送回读4文件、当时干净且main未变。下一处 **14N L1**，接12K/L/N；目前总计16份未读；另外4份部分读取仍须补齐。第4步及首卡未做，持续授权不变。

13E本组自检：已审实际diff及功能归属；621个编号连续唯一、1455处引用及来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过，只有四个授权文档变更。未执行产品测试、批准或部署；本次自检不构成全局检查已完成。

### 14N 时钟、运行诊断与供应链平台界面组

[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) **FULL_READ：L1–4730**。L1–1400、1401–2800、2801–4100、4101–4730无截断，仅省格式行；固定BASE_SHA。新增COM-222–226，既有时钟／identity／遥测／数据库及共用界面不重复建点；没有执行诊断、构建、扫描、waiver或原文开发任务。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–11，L45–610 | COM-001/002/109/222–226 | 页面范围／只读及命令边界 |
| §12–40，L611–985 | COM-058/190/191 | clock权威／来源／generation及政策 |
| §41–59，L986–1267 | COM-109/116 | runtime inventory/identity/drift |
| §60–70，L1268–1403 | COM-222/046 | safe JVM/module aggregates |
| §71–85，L1404–1602 | COM-109 | build/provenance/复现只读 |
| §86–118，L1603–2025 | COM-223–226/109 | SBOM/dependencies/findings/gate/waiver |
| §119–136，L2026–2247 | COM-222/095/046 | diagnostics/finding/snapshot |
| §137–154，L2248–2483 | COM-002/018/193/222/226 | REST/optional命令/SSE |
| §155–184，L2484–2907 | COM-058/109/222–226/023 | 页面组件／显示／查询 |
| §185–203，L2908–3176 | COM-222/057/047/046/077 | 安全下载／脱敏／审计／资源／持久事实 |
| §204–205，L3177–3207 | COM-023 | a11y及原mobile限制 |
| §206–259，L3208–3916 | 上述能力验证义务及COM-194/195 | tests/E2E/需求映射已读未执行 |
| §260–270，L3917–4730 | COM-079及旧实施材料 | 指南/任务/报告/清单只读 |

14N clock DEGRADED与12M正式WARN映射未统一；旧12E SBOM推荐性质与14N完整供应链视图、SupplyChainGate BLOCKED及conditional waiver均待12N正式规则核验。14N只描述安全diagnostics snapshot/finding能力，不提供任意shell/JVM/heap管理；具体后端契约不足保留，不虚称已验证。原移动端禁批准与个人功能取舍未决定。

累计626点（COM226），84/99份有覆盖：80全文、4部分、15未读。13E检查点 `ca6be90ca1319edf130c703a7e82283998870830` 已推送回读4文件、当时干净且main未变。下一处 **12K L1**，接12L/12N及剩余材料；4份部分仍须补齐，第4步及首卡未做，持续授权不变。

14N本组自检：实际diff与主归属已审，626个编号连续唯一，1471处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四份授权文档修改。未执行业务测试或扫描，不构成全局准备已完成。

### 12K 测试策略与质量门槛组

[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) **FULL_READ：L1–7323**。L1–1400首轮组合输出开头被截，已补读L1–55；实际可见L56–1400及后续1401–2800、2801–4300、4301–5800、5801–7323均完整，省格式行；固定BASE_SHA。新增COM-227–230，COM-201纳入同一回归缺口下QualityDebt不同对象。未运行mvn/npm/Playwright或创建测试／CI／runbook。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–26，L36–701 | COM-194/227 | 风险／证明层次／架构和正反向断言，非用户功能逐test扩展 |
| §27–41，L702–905 | COM-208/192/018/114 | 真实持久依赖／迁移／契约验证 |
| §42–50，L906–1053 | COM-002/023/209/062 | 前端关键旅程与外部协议证明 |
| §51–62，L1054–1226 | STR-018/051/053、BKT-005/006/022、COM-208 | 确定性／语义hash／隔离／无lookahead／恢复 |
| §63–81，L1227–1487 | POR-004/017、TRD-015/018/021/043/047、COM-193/093/209 | 竞争／故障／外部歧义及恢复无二次效果 |
| §82–91，L1488–1638 | COM-053/054/057/208 | 安全拒绝／合成秘密／隐私，组织roles排除 |
| §92–100，L1639–1771 | COM-193/085/093/094/114/120/122/124/069–071 | API/job/DB/迁移/DR/事故测试义务 |
| §101–110，L1772–1926 | TRD-050/052/054、POR-023/028–040、STR-024–054、MKT-005–018、TRD-025–038、BKT-001–034 | 安全／金融／行情／策略／Paper／Backtest边界，不另建新业务规则 |
| §111–119，L1927–2060 | EXP-001–047、SHD-001–024、EVL-001–033、AIR-001–011、RSH-001–040 | 研究／晋升／AI／变更／编排验证，原条件性实现字样不延期功能考虑 |
| §120–127，L2061–2193 | COM-053–057/046/109–117/127–146/101–108/192/193/094–100 | 共性模块正反向／恢复／兼容证明 |
| §128–143，L2194–2416 | COM-208 | fixture数据治理／来源／确定隔离 |
| §144–155，L2417–2582 | COM-229/230 | flaky／quarantine／waiver |
| §156–186，L2583–3006 | COM-227/202 | coverage非分数／工具可选／policy分层 |
| §187–204，L3007–3252 | COM-228/203 | exact质量证据与失败分型／重跑 |
| §205–228，L3253–3557 | COM-208 | env／seed／golden／metamorphic及可选bounded fuzz |
| §229–238，L3558–3681 | COM-078/095/096及后续12L | 性能／资源验证类别，暂未核12L |
| §239–254，L3682–3899 | COM-054/209/046 | 无后门／fake／事务事件／安全遥测断言 |
| §255–268，L3900–4078 | COM-169/227–230 | 不授生产authority／Human例外／expiry |
| §269–293，L4079–4410 | COM-046/047/192/208/228 | 报告／版本／audit／privacy／调度／配置验证 |
| §294–308，L4411–4600 | COM-206/208/209 | test-only隔离及故障结果矩阵 |
| §309–318，L4601–4737 | COM-095/096/023/194 | 性能/a11y/浏览器及要求test trace |
| §319–342，L4738–5031 | COM-227–230/202/109 | 只读quality界面／治理API／CI证据身份 |
| §343–368，L5032–5342 | COM-229/228/046/227/203 | flaky检测/缺shard/留存/incident/证据age/policy |
| §369–386，L5343–5589 | COM-194/202/208/047 | 断言质量／收敛／failclosed／audit原子 |
| §387–405，L5590–5824 | COM-201/084/228 | 回归／QualityDebt/结构化manual非Q0唯一证明 |
| §406–425，L5825–6058 | COM-206/109/117/192/193 | 隔离／exact artifact／升级与真实回退兼容 |
| §426–435，L6059–6178 | COM-190/192、POR-034、TRD-008/019/020 | 时间数值等号／fee未知／稳定错误码测试义务 |
| §436–446，L6179–6478 | COM-079及旧实施材料 | 指南／任务／命令／testkit只读 |
| §447–453，L6479–6611 | COM-227–230/199/212 | required evidence/保留raw失败/waiver与不可豁免最小项 |
| §454–456，L6612–7323 | 上述能力验证义务及旧报告模板 | 325项清单／报告／约束已读，未声明通过 |

12K§450明确原FAIL/INDETERMINATE不变、治理WAIVED_FOR_RELEASE；13D aggregate例外PASS可按层表达，但13A/C required全部PASS的子gate接口合成仍未完整说明，保留差异。Q0隔离坏test紧急alternative evidence不豁免Q0安全invariant；§453最小不可豁免列明。QualityDebt OPEN/PLANNED/RESOLVED/ACCEPTED_TEMPORARILY须waiver+expiry，但不代替14M AcceptanceDebt缺失转态。12K的test-only beans/failpoint约束没消除13B产物边界问题。旧框架／库／脚本及具体测试是实施材料，业务异常验证对应既有主点，未拆字段/方法造功能，未跑测试。

累计630点（COM230），85/99份有覆盖：81全文、4部分、14未读。14N检查点 `c0d549bf0fa0f6357063f9bd55757528a8482d17` 已推送回读4文件、当时干净且main未变。下一处 **12L L1**，接12N及其他剩余材料；4份部分仍须补齐，第4步及首卡未做，持续授权不变。

12K本组自检：实际diff与主归属已审，630个编号连续唯一，1486处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四份授权文档修改。没有执行业务测试或质量gate，不构成第4步全局完成。

### 12L 性能、负载与基线证据组

[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) **FULL_READ：L1–7839**。L1–1500、1501–3000、3001–4600、4601–6200、6201–7839输出完整，仅省格式行；固定BASE_SHA。新增COM-231–236，性能waiver明确沿12K/COM-230，不另建重复能力。没有运行负载、安装Gatling/JMH、执行故障或修改生产参数。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–47，L37–1066 | COM-231/235 | 类型／风险／负载数据与环境 |
| §48–80，L1067–1525 | COM-231/232/236 | warmup/measurement/tail/goodput/generator |
| §81–86，L1526–1634 | COM-231及旧实施布局 | 可选工具及test-only，不继承安装/脚本任务 |
| §87–99，L1635–1809 | COM-002/018/193/232 | API与SSE负载义务 |
| §100–108，L1810–1937 | MKT-005–018、STR-018/053/059、COM-231 | 行情与策略负载正确性 |
| §109–116，L1938–2067 | TRD-015/018/021/041/047/057、POR-004/012/023、ACC-005、COM-209 | 组件seed不等全链路证明，UNKNOWN no resubmit |
| §117–124，L2068–2181 | COM-077/087、BKT-022、EXP-014/047、RSH-030 | 隔离队列／研究／回放正确性 |
| §125–136，L2182–2354 | COM-094/096/100/018 | DB/Redis/前端有界义务 |
| §137–155，L2355–2605 | COM-233/234/235 | budget/baseline/compatibility |
| §156–181，L2606–2962 | COM-232/233/077/078 | stress/soak/recovery/backpressure |
| §182–213，L2963–3390 | COM-232/236/230/202/169/116/078 | run/evidence/gate/waiver/发布及生产smoke边界 |
| §214–243，L3391–3771 | COM-234/235/096/100/078 | 基线审阅／profiling/DB/隔离压力 |
| §244–256，L3772–3942 | MKT-007、STR-020、BKT-022、EXP-014、AIR-007/008、COM-209/077 | fan-in/out及fake provider，不改生产规模/语义 |
| §257–266，L3943–4071 | COM-130/133/119/122/118/231 | archive/purge/backup/restore及storage限制 |
| §267–292，L4072–4401 | COM-046/018/193/077/231 | 遥测时窗/投影buffer/限流/池公平 |
| §293–314，L4402–4673 | COM-232/234/236/208 | 环境reset/repetitions/cooldown/正确性hash |
| §315–343，L4674–5078 | COM-054/047/234/233/236/116/209 | Actor/read UI/optional lab/production guard |
| §344–376，L5079–5461 | COM-231/232/236/046/190 | manifest/config/启动恢复/clock/安全观测 |
| §377–383，L5462–5748 | COM-079及旧实施材料 | 指南/任务只读 |
| §384–386，L5749–5847 | 上述业务主点与COM-231/236 | P0/P1目录及correctness，不逐scenario造用户功能 |
| §387–410，L5848–6133 | COM-232/234/235/236 | abort/cleanup/failure/统计聚合 |
| §411–434，L6134–6413 | COM-232/077/100/018/096、MKT-007 | 收敛/leak/优化不改语义及闭线不丢 |
| §435–443，L6414–6530 | COM-231/235/236/230/084 | 审阅／回归／事故followup及不可豁免 |
| §444–505，L6531–6968 | 上述能力验证义务 | harness/业务/隔离/tests，已读未执行 |
| §506–514，L6969–7089 | COM-231/236/127/077/078/102/112 | 工具版本／保留／容量证据／配置治理 |
| §515–518，L7090–7839 | 旧文档报告模板及上述能力清单 | 未创建原报告、未宣称测试通过 |

12L质量例外直接继承12K：只有允许latency-only可个人限时批准，负载正确性/资金/幂等/恢复/critical隔离不可waive。Gate WARNING按policy且P0 FAIL/INDET阻release，不擅自定义全部聚合；PARTIALLY_COMPATIBLE具体可比指标未完整说明。PerformanceRun取消/前端专用lab触发为原能力定位，精确后台命令协议不足不假称已补全；原生产smoke默认关闭，仅有专用只读有界例外，不是生产stress授权。性能数据只能作12J/12H/12C证据，不能自动调生产/预测/RTO承诺。

累计636点（COM236），86/99份有覆盖：82全文、4部分、13未读。12K检查点 `e7b32d9965f3c42eef98fe21775c5badf5773af5` 已推送回读4文件、当时干净且main未变。下一处 **12N L1**，接14O/P/Q及其他剩余材料；4份部分仍须补齐，第4步及首卡未做，持续授权不变。

12L本组自检：实际diff与主归属已审，636个编号连续唯一，1503处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四份授权文档修改。未执行性能或产品测试，第4步全局仍未完成。

### 12N 依赖供应链与可重复构建组

[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) **FULL_READ：L1–4764**。L1–1500、1501–3100、3101–4764完整无截断，仅省格式行；固定BASE_SHA。新增COM-237–241，补既有COM-109/223–226等，未构建/扫描/安装依赖/升版/晋级产物或执行旧任务。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–5，L27–343 | COM-109/237–241 | 构建身份与供应链范围／旧非目标 |
| §6–40，L344–826 | COM-223/237 | ecosystem/版本/来源/锁/OCI/二进制校验 |
| §41–56，L827–1046 | COM-109/238 | generated inputs/toolchain/env/build identity |
| §57–68，L1047–1184 | COM-238 | 复现四态／comparison/metadata |
| §69–78，L1185–1314 | COM-109/223 | CI来源及必需SBOM/不可变 |
| §79–94，L1315–1520 | COM-224/226/241 | 漏洞状态/exposure/重扫/许可证 |
| §95–117，L1521–1792 | COM-237/223/240 | 政策／integrity／graph drift及registry |
| §118–135，L1793–2035 | COM-109/239/057/101 | descriptor/release/exact晋级/config与secret分离 |
| §136–143，L2036–2136 | COM-240 | 升级计划／语义分类／变更差异 |
| §144–152，L2137–2275 | COM-226/054/239 | 正式例外与Human边界 |
| §153–165，L2276–2445 | COM-225/224 | gate/例外合成/不可豁免/reachability |
| §166–187，L2446–2734 | COM-109/237/238 | CI构建/运行无下载/runner限制/cache与clean比较 |
| §188–208，L2735–3017 | COM-223/241/109/239/226/238 | 保留/inventory/views/APIs/晋级前置与幂等 |
| §209–213，L3018–3091 | COM-238 | 分产物复现及实质DIFFERENT失败 |
| §214–225，L3092–3232 | COM-046/116/109/241 | 当前digest drift/incident/safe metadata |
| §226–236，L3233–3389 | COM-110/228/169/115/117/122/127/237 | 发布/验收/部署/DR保留/仓库不可用 |
| §237–248，L3390–3518 | COM-237/240/223 | 新依赖与build/test/plugin风险 |
| §249–272，L3519–3831 | 上述能力验证义务 | tests全部已读，未执行 |
| §273–278，L3832–3936 | COM-079/240/238/241及旧指南安排 | incident/upgrade/复现指南，未新建文件 |
| §279–285，L3937–4764 | 旧实施/报告与上述约束 | metadata/CI/250条验收要求只读，未声称通过 |

12N明确生产SBOM必需（12E原推荐保留历史差异）；正式漏洞ACCEPTED_TEMPORARILY/FIXED/FALSE_POSITIVE与14N WAIVED/RESOLVED/INDETERMINATE、license ALLOW/FORBIDDEN与ALLOWED/DENIED、repro REPRODUCIBLE/SEMANTICALLY_EQUIVALENT/DIFFERENT/INDET与14N视图名须映射。DependencyException已有Approve/Expire及Human/expiry条件，SupplyChainGate可PASS+exceptionRefs，原scan不改clean；未因此解决泛SecurityFinding或系统验收Q1子gate组合。CI-only/no local production build是原限制，个人本地如何适用待讨论，不擅自删正确性来源保护。§282/285概览ProductionAcceptance→deployment与10F/12P实际部署后证据的阶段关系需明确；13D验证build命令及13B failpoint产物边界仍缺精确实现契约，不妨碍功能提取。

累计641点（COM241），87/99份有覆盖：83全文、4部分、12未读。12L检查点 `d6724473029a008ae52a37c7ef0c2818fc9e0690` 已推送回读4文件、当时干净且main未变。下一处 **14O L1**，再14P/Q、15A/B/C/D/P/Q/R/S、INDEX；00/01/02/14A部分仍须补齐，第4步及首卡未做，持续授权不变。

12N本组自检：实际diff与主归属已审，641个编号连续唯一，1519处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四份授权文档修改。未执行业务测试或供应链扫描，全局检查仍未完成。

### 14O 共用交互状态与实时韧性组

[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) **FULL_READ：L1–5721**。L1–1400、1401–2800、2801–4250、4251–5721完整，仅省格式行，固定BASE_SHA。新增COM-242/243，其余共用规则并入既有点，没有执行E2E或旧实现任务。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–37，L37–867 | COM-019/018 | 分层状态、freshness与API连接 |
| §38–93，L868–1620 | COM-002/193/243 | 错误/命令/重试/取消观察/UNKNOWN |
| §94–141，L1621–2160 | COM-018/004 | snapshot/bootstrap/SSE/resync/浏览器生命周期 |
| §142–158，L2161–2363 | COM-242/057 | 并发dirty form/draft/storage |
| §159–178，L2364–2613 | COM-243/064/019 | drawer/通知/错误隔离 |
| §179–193，L2614–2800 | COM-022/019 | DTO/Decimal/时间/枚举呈现，store实施非功能 |
| §194–213，L2801–3021 | COM-053/002/004 | 当前capability/确认/多标签 |
| §214–233，L3022–3247 | COM-020/018 | URL/列表/游标/图表更新 |
| §234–238，L3248–3289 | COM-023 | 可访问性 |
| §239–248，L3290–3461 | COM-057/046 | 安全显示及遥测 |
| §249–270，L3462–3731 | COM-002/018 | 共享实现边界/拦截器/连接资源 |
| §271–284，L3732–3887 | COM-243/053/004 | 长workflow/认证失效/环境切换 |
| §285–296，L3888–4003 | COM-242 | 校验与dirty冲突 |
| §297–312，L4004–4162 | COM-020/002/057 | 集合/搜索/连点/受控下载及未来upload约束 |
| §313–361，L4163–4807 | 上述能力验证义务及COM-194/195 | 单元/E2E与Q0义务已读未跑 |
| §362–374，L4808–5721 | 旧实施材料及上述约束 | 文档/任务/报告/验收清单只读 |

§99提供先订阅再快照、或带revision快照后续订的两种bootstrap方向，但后端snapshot/cursor契约仍必需，不能据此宣布12I无遗漏协议完整。opaque revision的比较语义也不能由前端假定。§161安全command refs可选sessionStorage与§155/374偏好allowlist例外需明确；尚无ref的UNKNOWN跨刷新key恢复没有完整说明。可选NotificationCenter归COM-064而非新事故系统；未将每个状态/字段/组件/test扩成独立功能。

累计643点（COM243），88/99有覆盖：84全文、4部分、11未读。12N检查点 `9a7b647059d62ac58f58c6b232b1f3b099e48e27` 已推送且4文件按实际远端回读、干净、main未变。下一处 **14P L1**，接14Q/15A/B/C/D/P/Q/R/S/INDEX及4份部分；第4步和首卡未做，持续授权不变。

14O本组自检：实际diff与归属已审，643个编号连续唯一、1533处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四份授权文档。未执行前端或业务测试，全局检查仍未完成。

### 14P 设计系统、可访问性与图表呈现组

[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) **FULL_READ：L1–5926**。L1–1500、1501–3000、3001–4500、4501–5926完整，仅省格式行，固定BASE_SHA。新增条件性／未来显示偏好COM-244；共用组件、tokens、图表实现和tests不逐项造功能。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–15，L36–573 | COM-024/023 | 呈现与业务权威分离；设计分层是实施 |
| §16–22，L574–652 | COM-244/004 | 条件性theme及明确环境 |
| §23–44，L653–934 | COM-023/244 | 字体/密度/图标可读性 |
| §45–70，L935–1261 | COM-024/002 | 状态语义与限制/破坏动作区别 |
| §71–100，L1262–1611 | COM-023/020/022 | form/dialog/table/ID/hash |
| §101–133，L1612–1997 | COM-022/244 | 精确值/单位/UTC及未来显示偏好 |
| §134–165，L1998–2376 | COM-005/007/008/023 | chart source/gaps/overlay/sampling/a11y |
| §166–188，L2377–2650 | COM-008/021/024 | 财务/模式/研究图与导出边界 |
| §189–229，L2651–3081 | COM-023/004 | 可访问目标/响应布局/关键优先 |
| §230–247，L3082–3299 | COM-019/022 | 空/unknown/格式/i18n-ready/exact copy |
| §248–266，L3300–3544 | 既有呈现点及旧实施支撑 | 共享组件/必要封装/ECharts生命周期 |
| §267–299，L3545–3908 | COM-228/023 | 视觉证据/语义变更/a11y检查与实现边界 |
| §300–329，L3909–4265 | COM-057/024/020/064 | redaction/AI/批准/历史/diff/独立状态 |
| §330–353，L4266–4553 | COM-019/022/024 | stale/error/parse/unsupported enum |
| §354–390，L4554–5046 | 上述验证义务及COM-194/195/228 | tests/E2E/traceability已读未执行 |
| §391–403，L5047–5926 | 旧实施材料及上述约束 | 文档任务/报告/201条清单只读 |

主题/密度是条件性，时区偏好是未来，不把i18n-ready变成已承诺完整翻译。mobile非主要生产操作面是原UX边界，不当新身份权限；各页面限制仍待个人取舍。WCAG 2.2 AA为V1目标不是认证，visual PASS不替代业务/a11y证明。unknown backend enum的Unsupported呈现区别canonical UNKNOWN，补早期总览笼统映射；图表缺口/采样不得改变源事实。原prerequisite中14C/14F历史标题别名不误作新文件，按实际原文件引用。

累计644点（COM244），89/99有覆盖：85全文、4部分、10未读。14O检查点 `4b748a43b4570fb244484d0851fa45f835edd9a7` 已推送回读4文件、干净且main未变。下一处 **14Q L1**，再15A/B/C/D/P/Q/R/S/INDEX及4份部分，第4步/首卡未做，持续授权不变。

14P本组自检：实际diff及主归属已审，644个编号连续唯一、1546处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；只有四份授权文档，无产品验证执行，全局未完。

### 14Q 前端性能、产物与浏览器兼容组

[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) **FULL_READ：L1–6156**。L1–1500、1501–3100、3101–4600、4601–6156完整，仅省格式行，固定BASE_SHA。新增COM-245/246，构建/性能/资源/安全复用既有点；没有运行build、browser或soak测试，没有改CI/配置。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–16，L31–584 | COM-109/236/245/246 | scope/build/manifest/report |
| §17–34，L585–816 | COM-231及旧实现支撑 | route/vendor/modular imports非逐点功能 |
| §35–47，L817–979 | COM-233/236 | absolute+regression budget |
| §48–61，L980–1130 | COM-057/109 | dist/source map/runtime代码边界 |
| §62–70，L1131–1236 | COM-115 | cache/atomicassets/oldgrace |
| §71–100，L1237–1610 | COM-245/192 | currency/API兼容/safe reload/chunkfailure |
| §101–132，L1611–1971 | COM-246/023/057 | browser policy/features/privacy/有界polyfill |
| §133–155，L1972–2279 | COM-046/231/233 | UX指标/profile/soak/trend |
| §156–167，L2280–2392 | COM-018 | 资源cleanup/hidden/resync/read vs mutation |
| §168–191，L2393–2618 | COM-020/008/231及旧实现支撑 | 分页/DOM/chart/presentationworker/reactivity |
| §192–208，L2619–2795 | COM-115/245/192 | API vs assetcache/noSW/mixedversion |
| §209–217，L2796–2891 | COM-046/057 | typed telemetry/incident非自动rollback |
| §218–234，L2892–3121 | COM-246/236 | cross-browser/厂商smoke/blocker解释 |
| §235–245，L3122–3248 | COM-109/057及旧build脚本 | dist验证/exactlock/安全report |
| §246–255，L3249–3365 | COM-236/240 | 证据适用/变更影响 |
| §256–266，L3366–3489 | COM-245/192 | bootstrap/discovery/event/poll |
| §267–292，L3490–3751 | COM-231/233及旧实现支撑 | prefetch/compression/CSS/正式build/coldwarm |
| §293–308，L3752–3928 | COM-234/235/230/018 | baseline/noise/例外/风暴及memory验证 |
| §309–333，L3929–4176 | COM-222/057/018/023 | 安全诊断/bfcache/浏览器差异 |
| §334–348，L4177–4362 | COM-236/246/192/046 | 三类gate/readonly质量API/typedtelemetry |
| §349–352，L4363–4428 | COM-233及旧架构 | sourcecontrolled policy非runtimeeditable |
| §353–413，L4429–5174 | 上述能力验证义务及COM-194/195 | tests/E2E/20requirements已读未执行 |
| §414–426，L5175–6156 | 旧实施材料及上述约束 | 指南/tasks/report/244项清单只读 |

14Q frontend三gate含BLOCKED而12L performance含WARNING，须适配不自动同enum；例外保留原结果。前端budget/browser/profile是code-release policy非普通runtime可编辑，不直接挪12L管理API。建议阈值、浏览器矩阵和nightly 2h均原工程参考，个人采用未批准；引擎E2E不冒充Safari/Edge实测。旧tab明确禁止UNKNOWN自动刷新，但无ref原key跨reload恢复仍未详；production frontend不得含acceptance failpoint与13B exact产物验收的实现关系仍缺精确说明。

累计646点（COM246），90/99有覆盖：86全文、4部分、9未读。14P检查点 `cb771c976011c725c4ab9aa11198f7973eed0138` 已推送回读4文件、干净且main未变。下一处 **15A L1**，接15B/C/D/P/Q/R/S/INDEX及4份部分；第4步/首卡未做，持续授权不变。

14Q本组自检：实际diff及主归属已审，646个编号连续唯一、1560处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅四份授权文档，没有运行浏览器/构建/性能测试，全局未完。

### 15A 实施顺序与里程碑依赖对照组

[15A](../../../V1.0/QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md) **FULL_READ：L1–3732**。L1–1400、1401–2800、2801–3732完整，仅省格式行，固定BASE_SHA。全篇旧实施地图，不取代领域规格、不启动M0–M16、不开并行任务、不创建PROJECT_STATUS/ADR/工作日志、不执行命令。没有新增产品功能点；领域重复与必要差异见下表。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–7，L14–469 | 旧实施边界及COM-109/114/190/192/193 | M0/M1基础技术/目录/架构/decimal/clock/DB，00/01剩余仍待补 |
| §8–9，L470–708 | MKT-001–021、STR-016–059 | Market与共享确定runtime，非第二套业务 |
| §10–11，L709–936 | POR-001–027、TRD-001–040、STR-069–076 | 金融与Paper实现验证，真实partial与Paper模式不混 |
| §12–14，L937–1144 | BKT-001–034、EXP-001–047、SHD-001–024 | 历史/候选/OOS/Shadow隔离与证据 |
| §15–15，L1145–1207 | EVL-001–011、POR-015 | 个人晋升与origin保留 |
| §16–17，L1208–1387 | ACC-001–014、TRD-041–059、POR-028–041、COM-045–062 | Live安全前置与sameidentity恢复，DISARMED沿既有UI映射差异，组织RBAC排除 |
| §18–18，L1388–1486 | AIR-001–011、RSH-001–040、EVL-012–033、COM-054/166 | AI非确定交易前置，typed提案不越权 |
| §19–19，L1487–1600 | COM-065–146/177–193/222–241 | 生产治理旧依赖，不重复建能力 |
| §20–20，L1601–1719 | COM-001–044/147–165/242–246及各workspace | 界面顺序与共用命令，不继承分期读写产品策略 |
| §21–22，L1720–1907 | COM-194–221/167–185/202 | 验收/证据/实际部署后投产；非已批准Live |
| §23–30，L1908–2149 | 旧实施依赖/并行/迁移/flag及COM-114/106/046/057/208 | 不继承当前任务或角色权限 |
| §31–35，L2150–2240 | 既有业务异常验证及COM-193/209 | determinism/idempotency/concurrency/故障/恢复义务 |
| §36–53，L2241–2586 | 旧workunit/AGENTS/状态/DoD任务材料 | 不新建管理文件、不当执行指令 |
| §54–54，L2587–2597 | TRD-036 | M5-W03 partial与05E/15H当前边界有差异 |
| §55–78，L2598–3137 | 旧workunits/优先级/firstLive/架构/停止及修订安排 | 当前仅准备；AI非criticalpath不等功能延期；无通用rules/repair/mega模块 |
| §79–82，L3138–3286 | COM-200/201/202/117及MKT/POR/TRD恢复 | incident验收缺口/actual证据/升级连续性；无新产品点 |
| §83–88，L3287–3732 | 既有验证义务及旧报告/指南 | 20要求与milestone报告只读，不伪ACCEPTED |

15A是旧实现次序而非DIR-001产品范围。其Paper partial任务名与05E/15H全量模型/未来partial边界已显式记TRD-036，不擅裁。§22/81明确exact artifact、部署后ProductionAcceptance与Readiness再启用；没有补RC-EVIDENCE-PACK自依赖/hash契约或其他已记差异。算法/模型/具体技术采纳不因此获批，旧并行/停止/创建文件命令不适用于当前已授权提取。

累计646点（COM246），91/99有覆盖：87全文、4部分、8未读。14Q检查点 `0f16ffb5c0f929b116809a73ea0f70880c600c69` 已推送回读4文件、干净且main未变。下一处 **15B L1**，再15C/D/P/Q/R/S/INDEX及4份部分，第4步/首卡未做，持续授权不变。

15A本组自检：实际diff及原文差异归属已审，646个编号连续唯一、1563处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；五份授权文档，无旧开发任务执行，全局未完。

### 15B 旧开发任务分批与执行协议组

[15B](../../../V1.0/QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md) **FULL_READ：L1–5900**。L1–1500、1501–3000、3001–4500、4501–5900完整，仅省格式行，固定BASE_SHA。该文明确不重定义业务；全篇开发协议／模板／验证约束，未新增独立产品点，也未执行原文命令或维护新工作队列。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–40，L16–830 | 旧batch/packet/preflight/最小patch协议 | 状态/文件/范围规则不是产品功能，保护已有工作 |
| §41–52，L831–1022 | COM-114/190/193/002及POR/TRD既有invariant | migration/事务/并发/时间/金融/外部/命令review触发，不改领域语义 |
| §53–77，L1023–1400 | COM-227–230及旧失败诊断协议 | L1/L2/L3验证、flaky/环境/测试缺陷分型；未执行测试 |
| §78–123，L1401–1985 | 旧报告/状态/commit/队列/上下文/公共契约协议 | 不创建PROJECT_STATUS/WORK-QUEUE/日志，不当新授权 |
| §124–136，L1986–2170 | COM-192/114/200/240及STR/TRD/AI/前端既有能力 | API/schema/公式/runtimeRevision/网关/安全/前端变更影响 |
| §137–153，L2171–2611 | 旧风险分级与task模板 | R0–R3不是产品权限/风险政策，模板不逐字段提取 |
| §154–160，L2612–2690 | COM-198/203及旧开发证据 | batch证据不冒充exact RC/生产证据 |
| §161–178，L2691–2879 | COM-057/208/209/231–236及旧开发限制 | fakesecret/确定fixtures/测量优化/重构验证 |
| §179–182，L2880–2924 | COM-192/098/085/093 | deprecation与有界可恢复backfill重复已有能力 |
| §183–204，L2925–3172 | 旧并行ownership/merge/partial/接受协议 | 不启动并行agent/分支操作，不继承当前停点 |
| §205–249，L3173–3688 | 旧review/报告/文档/prompt/replanning材料 | 观察和实际执行证据分清，不新建报告 |
| §250–278，L3689–4114 | 15A旧M0–M16批次/候选freeze/停止规则 | exact产物与material config重核对应COM-109/113/169/178/202，无新业务 |
| §279–328，L4115–4690 | 旧anti-pattern/执行步骤/diff/依赖约束 | typed命令/源生成/依赖治理对应COM-002/193/240，不造框架功能 |
| §329–356，L4691–4954 | 既有验证义务及COM-046/192/228 | API/event/DB/gateway/frontend/performance/observability tests只读 |
| §357–361，L4955–5169 | MKT-005/006、TRD-015/047、COM-002/070/054/209 | 持久/UNKNOWN/ack/AI/fake验收示例，非新的用户用例 |
| §362–375，L5170–5900 | 旧报告/queue/AGENTS/requirements/可选工具链 | 25requirements与protocol自检；可选脚本非产品工作流平台 |

§368–370对task schema/queue/report校验及可选脚本是开发工具链材料，明示不强制Jira/Temporal/Airflow/GitHubProject/自建workflow平台；不提取为QSP个人交易产品能力，也不据此建立本轮自动续跑。§197–204关于恢复和接受是旧实施阶段约束，不替代GOV-004当前持续授权。该文无补齐既有业务缺失契约的新正式规则，仍保持已记录原文差异和未决项。

累计646点（COM246），92/99有覆盖：88全文、4部分、7未读。15A检查点 `c2a2737cc00a4781a6d0105fec691eaedf8976f5` 已推送回读5文件、干净且main未变。下一处 **15C L1**，接15D/P/Q/R/S/INDEX及4份部分；第4步/首卡未做，持续授权不变。

15B本组自检：实际diff和模板示例主归属已审，646个编号连续唯一、1564处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；仅STATE/INVENTORY两文件，未执行旧开发协议，全局未完。

### 15C 仓库与构建基线组

[15C](../../../V1.0/QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md) **FULL_READ：L1–5680**。本次L1–1500、1501–3000、3001–4400、4401–5680完整，仅省格式行，固定BASE_SHA。新增COM-247，其余旧初始化／版本／测试／报告材料及重复能力按下表对应，未创建任何旧实施文件或运行其命令。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–28，L22–658 | 旧M0边界/目录/ignore与COM-057 | 不重新初始化；不继承旧AGENTS/任务 |
| §29–86，L659–1560 | 旧后端/前端工具链与COM-109/192/002/057/228 | 固定版本仅原要求，未安装；health非Live-ready，无前端金融权威 |
| §87–139，L1561–2280 | COM-247/101/186/206/208/228 | 隔离本地依赖/独立测试/非破坏stop/验证入口/CI |
| §140–175，L2281–2807 | COM-109/238/223 | 真实source/tree/manifest/hash，实例与可复现输入不同，M0无SBOMgate不否定12N |
| §176–195，L2808–3240 | 旧退出/要求/测试/版本/报告 | 验证义务未实际执行 |
| §196–245，L3241–3808 | COM-247/101/057/186/190及旧简化实施 | 启动顺序/端口/profile/本地安全/健康语义 |
| §246–288，L3809–4278 | COM-109/190/208及旧schema/脚本/包管理基线 | UTC/canonical hash/工具版本/生成输出/许可证，不按字段新建功能 |
| §289–337，L4279–4764 | COM-247/109/057/228 | 启动清理/网络阻塞/固定依赖/构建与验证证据，非Release |
| §338–359，L4765–5398 | 旧任务队列/parallel/taskpacket/报告 | 不执行旧并行授权，不造跟踪文件 |
| §360–361，L5399–5680 | 上述能力的126项验收与最终约束 | 完整已读，NOT RUN不算PASS，不自报ACCEPTED |

§166–169将BuildInstanceId与ReproducibleBuildKey分开，已关联COM-109；12N每次rebuild新buildId仍成立。§326第三方action可major/version且SHA后续强化是旧M0阶段边界，不将其冒充12N正式发布供应链条件。开发CI只是验证入口；production CI-only与个人本地适用性仍待讨论，未通过旧分期自动裁范围。

累计647点（COM247），93/99有覆盖：89全文、4部分、6未读。15B检查点 `a27f32e8d8abe7a296982a45fd94eda5a0248088` 已推送回读2文件、干净且main未变。下一处 **15D L1**，再15P/Q/R/S/INDEX及4份部分；第4步/首卡未做，持续授权不变。

15C本组自检：实际diff、工程／产品归属与hash语义已审，647个编号连续唯一，1567处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；四份授权文档修改，全局未完。

### 15D 共用架构与持久化实施对照组

[15D](../../../V1.0/QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md) **FULL_READ：L1–7395**。L1–1600、1601–3200、3201–4800、4801–6200、6201–7395完整，仅省格式行，固定BASE_SHA。不把package/interface/字段/测试/技术限制拆成新用户功能；HTTP幂等补到COM-193，其余对应既有能力与旧实施约束。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–40，L25–835 | 旧M1模块/边界/test安排；11模块地图与COM-228 | 模块非Maven子项目，无新业务授权 |
| §41–60，L836–1115 | COM-190/208 | 可注入UTC/Instant/测试时钟；业务time非monotonic elapsed |
| §61–84，L1116–1505 | COM-022/192及POR/TRD精度边界 | BigDecimal/NUMERIC/JSON string，无统一scale/交易舍入 |
| §85–124，L1506–2037 | COM-114/109/208及旧SQL/事务约束 | Flyway不可改历史，codegen不依赖手工DB，application事务不跨网络 |
| §125–164，L2038–2549 | COM-192/002/020/022/057/242 | typed error/request/correlation/opaque cursor/revision，不把RequestContext当Actor |
| §165–230，L2550–3520 | COM-193/127及TRD-015/018、COM-085 | LOCAL_ATOMIC同事务；外部不明不得通用takeover；scope/状态阶段差异显式 |
| §231–262，L3521–3884 | COM-192/057/095/100/193及旧事务/event实施 | API error非领域reason；事件registry/outbox不是强行新增架构 |
| §263–334，L3885–4776 | COM-192/020/022/053/109/114/193及旧技术文档 | strict mutation、additive response、safe replay；SQL/框架选择不自动批准 |
| §335–370，L4777–5599 | 旧batch/任务/出口/要求/tests/禁止过度框架 | 30要求/测试全读，不执行或自报ACCEPTED |
| §371–419，L5600–6127 | COM-057/186/193/046/208及旧测试技术细节 | safe typed fingerprint、低基数观察、test-only端点、context清理 |
| §420–448，L6128–6413 | 旧跟踪/阻断/工具链与COM-109/114/057 | 实施文档不覆盖原规格，原停点不覆盖当前授权 |
| §449–493，L6414–6931 | COM-020/242/193/053/127 | typed cursor/revision；auth-before-claim，key清理与重试语义 |
| §494–500，L6932–7395 | 上述能力验证与旧报告/150条验收/最终约束 | 开发证据非Release Evidence Pack，未运行 |

已必要复查12I L1385–1514的scope/状态，与15D阶段性operation+key／未接Actor区别保存COM-193；无跨reload新恢复机制。Decimal负零／尾零canonicalization按字段语义，不能用基础serializer改领域金融值。技术栈/迁移/并发实现仍为原要求与待讨论选择，不产生新增业务点。

累计647点（COM247），94/99有覆盖：90全文、4部分、5未读。15C检查点 `f724ef923e7a134758aade8b3691d2800de2b568` 已推送回读4文件、干净且main未变。下一处 **15P L1**，再15Q/R/S/INDEX及4份部分；第4步/首卡未做，持续授权不变。

15D本组自检：实际diff、旧实施与正式幂等状态差异已审，647个编号连续唯一，1569处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；三份授权文档修改，全局未完。

### 15P 生产治理实施对照组

[15P](../../../V1.0/QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md) **FULL_READ：L1–4172**。L1–1500、1501–3000、3001–4172完整，仅省格式行，固定BASE_SHA。全部能力对应既有主记录，无新增编号；15D检查点 `9c4d01141b0863b06be961074ec4ca88d180447a` 已推送回读3文件，干净且main未变。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–7，L49–392 | 旧M13目标/非目标/依赖/批次 | 不是当前授权或产品延期决定 |
| §8–21，L393–634 | COM-118–125/140、ACC-014、POR-041、TRD-015/018/022 | 恢复隔离／Redis重建／真实交易所对账／防旧身份冲突／tombstone回放；不重建新功能 |
| §22–39，L635–926 | COM-109–117/239 | exact软件/配置/迁移/部署/核验/回退，§26摘要表述差异记COM-109 |
| §40–51，L927–1110 | COM-126–140 | 资产完整分类、archive/backup分开、引用/hold保护、隐私不改金融事实 |
| §52–63，L1111–1266 | COM-101–108 | 原子快照/单请求一致revision，flag不绕Live/Risk/Guard，drift不自修 |
| §64–79，L1267–1467 | COM-073–077/085–093/054 | PostgreSQL/at-least-once/lease+fencing/队列隔离/领域恢复，非通用订单重试 |
| §80–95，L1468–1624 | COM-192/193/002/018/020/022/242 | API/typed DTO/幂等/revision/cursor/SSE已有主记录 |
| §96–113，L1625–1849 | COM-094–100及TRD-052 | workload/pool/SQL预算/index/capacity，优先降研究压力，恢复不自动清限制 |
| §114–122，L1850–1965 | COM-194/198/227–230 | 风险/覆盖证据与flaky，gate非个人批准 |
| §123–132，L1966–2101 | COM-231–236 | 负载/latency/goodput/正确性/可比证据，无生产压测 |
| §133–144，L2102–2240 | COM-109/223–226/237–240 | 锁定输入/provenance/SBOM/scan/exception/保留及晋级，不自动升级 |
| §145–150，L2241–2311 | COM-065–084及TRD-052/053 | authoritative detector直接保护，alert恢复不等incident结案或rearm |
| §151–168，L2312–2561 | COM-177–185 | context/freshness/blocker/waiver/Human review，旧M13仅preflight dry-run |
| §169–173，L2562–2652 | COM-093/115/116/123/178、TRD-056 | restart/deploy/DR跨能力顺序与旧证据失效 |
| §174–186，L2653–2916 | 上述typed API及持久结构 | 接口/表只是支撑，不按字段新建功能，拒通用shell/SQL/status |
| §187–205，L2917–3272 | COM-079/198/208及上述验证义务 | 指南/tests/隔离/禁止生产凭据；未实际运行 |
| §206–233，L3273–4172 | 上述60要求/拒绝/演示/报告/验证及旧跟踪 | 全部已读；nonprod集成demo非实际发布或GoLive通过 |

15P明确deployment后Live仍禁用、Readiness context变化使旧批准失效；不能据此消除10F/12P的启用时失效顺序缺口。它没有新增12I snapshot/cursor握手、无ref跨刷新恢复、13D pack自依赖等正式契约。另必要复查12I §74–75 L1320–1386，精确说明Actor scope为生产敏感命令推荐，并非所有operation都硬编码Actor。

累计647点（COM247），95/99有覆盖：91全文、4部分、4未读。下一处 **15Q L1**，再15R/S/INDEX及4份部分；第4步/首卡未做，持续授权不变。

15P本组自检：实际diff、共性主归属及构建身份差异已审，647个编号连续唯一，1571处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；三份授权文档修改，全局未完。

### 15Q 操作界面实施对照组

[15Q](../../../V1.0/QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md) **FULL_READ：L1–5891**。L1–1500、1501–3000、3001–4500、4501–5891完整，仅省格式行，固定BASE_SHA。全部对应已建界面能力，不把组件／Store／路由逐个扩成新点。15P检查点 `e2fd87ff947355dfd124809d319520824fe5cad8` 已推送回读3文件，干净且main未变。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–9，L41–538 | 旧M14目标/顺序/批次/目录与共性支撑 | 原非目标不自动取消产品，旧指令不执行 |
| §10–32，L539–951 | COM-001/003/004/020/048/053/057/063 | 任务导航/可信环境/持续安全上下文/深链；多人权限已按DIR-001排除 |
| §33–74，L952–1488 | COM-002/018/019/193/242/243 | 查询/命令/UNKNOWN/冲突/幂等/SSE/多tab，无跨reload丢key新契约 |
| §75–100，L1489–1852 | COM-005/007–017/022–024/228 | 语义/精度/图表/a11y/visual，不造金融权威 |
| §101–124，L1853–2105 | COM-109/115/192/231/233/245/246 | 构建/缓存/兼容/浏览器/长会话；后续§314的4h差异已记 |
| §125–132，L2106–2228 | COM-063/064/019 | 总览partial-safe只读，不计算健康总分 |
| §133–140，L2229–2340 | COM-004–017、MKT-019 | 行情与条件性显式恢复入口，GET不发恢复 |
| §141–155，L2341–2529 | COM-032–043、TRD-015/022/023/041/057、POR-016 | 因果链/真实Fill费用/历史仓位来源/UNKNOWN不重下单 |
| §156–164，L2530–2660 | COM-048–052、TRD-049–055 | 风险/对账/Live保护；无generic修复或forceSell |
| §165–180，L2661–2868 | COM-025–030/147–153、EVL-001–012 | 版本/信号/决策/研究阶段与证据，非收益winner |
| §181–191，L2869–3009 | COM-154–165及AIR/RSH/EVL主记录 | AI事实/解释/假设/提案分开，研究无生产授权 |
| §192–199，L3010–3131 | COM-065–079/085–093 | incident/alert/job/attempt/worker/capacity，不通用重试外部结果不明 |
| §200–209，L3132–3244 | COM-101–117/177–185 | release/deploy/config/readiness按各后端权威；旧M14未接GoLive非永久取消 |
| §210–217，L3245–3332 | COM-003/047/053–057 | 身份/凭据元数据/历史Actor审计；排除多人分工保留个人可信来源 |
| §218–226，L3333–3436 | COM-059–061/118–146 | integrity/repair/backup/DR/lifecycle按正式typed计划 |
| §227–233，L3437–3548 | COM-019/194–205 | 缺M15能力明确不可用，不把M13 evidence冒成正式验收 |
| §234–241，L3549–3648 | COM-058/109/190/191/222–226 | Clock/runtime/supply只读诊断，不新增shell/GC/改系统时间 |
| §242–264，L3649–3948 | COM-001/002/004/019/024/057/193/243 | 读model只经public API，能力缺失不假命令成功，统一安全client |
| §265–298，L3949–4584 | 上述能力验证与COM-208/228/231/246 | fixtures非真实实现通过，60要求全读 |
| §299–320，L4585–4905 | 上述拒绝/集成E2E/性能义务 | UNKNOWN/SSE/冲突/旧tab/a11y演示未执行；4h参考差异COM-231 |
| §321–337，L4906–5891 | 旧文档/跟踪/报告/验证/235条验收 | 未生成新实施文件或自报ACCEPTED |

15Q §227–233明确旧实施先界面后验收后端时的NOT_AVAILABLE语义，补COM-019；不消除14M与13A–E部分mutation契约缺口。§39 revision opaque与§67比较低revision仍需12I正式排序语义，不用例子数字自创客户端契约。§309仍只要求same key保留／status查询，未定义无ref跨reload找回，因此原缺口保留。

累计647点（COM247），96/99有覆盖：92全文、4部分、3未读。下一处 **15R L1**，再15S/INDEX及4份部分；第4步/首卡未做，持续授权不变。

15Q本组自检：实际diff、界面主归属／能力不可用及长会话差异已审，647个编号连续唯一，1574处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；三份授权文档修改，全局未完。

### 15R 系统验收与发布证据实施对照组

[15R](../../../V1.0/QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md) **FULL_READ：L1–5936**。L1–1500、1501–3000、3001–4500完整；4501–5936显示中§321开头被截，已单独补读L5168–5201，其余正文可见。固定BASE_SHA。无新增点，COM-197/201/202/204/206补证据与限定缺口。15Q检查点 `7ffef4746f2a70de20192b566de69d133cf8c32d` 已推送回读3文件，干净且main未变。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–11，L52–570 | 旧M15目标/范围/批次/目录与COM-206/209 | 只读旧实施，exact candidate与production testcode差异保留 |
| §12–25，L571–761 | COM-194/199 | derived requirement/obligation，Markdown来源权威，Q0不可用覆盖率抵消 |
| §26–34，L762–915 | COM-195/208 | 版本场景/被测边界/前置fixture不算已测试转态 |
| §35–51，L916–1145 | COM-206/109 | exact前后端/no rebuild/nonprod guard/隔离与selfcheck |
| §52–72，L1146–1442 | COM-208/209/206 | 合法完整前置lineage/fakes/clock/注入/reset失败禁后续 |
| §73–97，L1443–1781 | COM-196–199 | immutable attempt、失败/无效分类、证据与机器gate |
| §98–127，L1782–2258 | 既有MKT/STR/POR/TRD/ACC/RSH/AIR/EVL、COM-002/018/054/057/123/193/195/199/245 | mandatory Q0交易partial/UNKNOWN/Fill/cancel/risk/recovery/Redis/DR/UI等场景不新增业务功能；最低集非全量 |
| §128–142，L2259–2476 | COM-199–201 | coverage/debt/impact/regression；debt枚举补全，转态仍缺 |
| §143–173，L2477–2852 | COM-202/211/228/236/225 | candidate/pipeline/stage/selectedattempt/gate，冻结后不得替换build |
| §174–189，L2853–3043 | COM-198/203 | binding→compatibility→applicability→freshness→integrity→sufficiency/reuse |
| §190–200，L3044–3191 | COM-204/205 | manifest含gate hash且pack在required stage，自身依赖缺口；safe download |
| §201–229，L3192–3584 | COM-214–221/079/114/117/123 | exit/knownissue/residual/Human/handoff，组织多owner按DIR-001排除 |
| §230–244，L3585–3798 | COM-019/194–205/214–221 | 已有验收页接真实后端，Human失效入口明确但完整批准链仍缺 |
| §245–258，L3799–3956 | COM-196/202/206/087/093 | 旧CI/隔离runner/崩溃恢复/有界图查询，未执行 |
| §259–276，L3957–4268 | 上述typed API/persistence/Actor/audit及COM-047/054 | 表结构不逐项新功能，SYSTEM可buildpack不替Human批准 |
| §277–296，L4269–4749 | 上述验证义务 | fakes/环境/runner/覆盖/pack/exit/UI及64要求全读，未运行 |
| §297–320，L4750–5169 | 上述拒绝/验证与旧指南/跟踪 | 完整链和失败链不代表收益保证，命令未执行 |
| §321–325，L5170–5936 | 旧完成报告/306验收/最终链 | 结果不预填，不自报ACCEPTED或进入真实投产 |

15R提供AcceptanceDebt五态及attempt invalidation的Human typed入口，但两者完整转态条件不足仍保留；明确冻结后不能重建candidate，不能再只写“15R待查”。pack循环hash、同artifact与无testhook、required门槛与非关键例外适配仍有原文缺口，提取不裁决。测试集含FakeExchange partial不表示批准Paper引入partial模型。

累计647点（COM247），97/99有覆盖：93全文、4部分、2未读。下一处 **15S L1**，再INDEX及4份部分；第4步/首卡未做，持续授权不变。

15R本组自检：实际diff、验收主归属与已补／仍缺契约已审，647个编号连续唯一，1580处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；三份授权文档修改，全局未完。

### 15S 生产就绪与上线演练实施对照组

[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) **FULL_READ：L1–5824**。L1–1500、1501–3000、3001–4400、4401–5824完整，仅省格式行，固定BASE_SHA。无新增编号；COM-079/171/173/175/176/184/185补适用性与明确差异，其余沿既有主记录。15R检查点 `8ab5a8b636df3a4d2faa4f59c75559aff8168ee8` 已推送回读3文件，干净且main未变。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–10，L60–553 | 旧M16依赖/目标/批次及COM-167–185 | 不是当前开发/投产授权，收益不等运行健康 |
| §11–25，L554–778 | COM-109/115/116/093、TRD-015/056 | exact部署、默认禁用、恢复事实后仍不自动enable |
| §26–58，L779–1261 | COM-167–171/062/079/083/118–125 | typed验收、生产不发单预演、隔离破坏性场景、个人操作证据 |
| §59–78，L1262–1573 | COM-177–180/169 | 精确上下文、适用性/新鲜度/不可例外、Human review |
| §79–104，L1574–1918 | COM-172–174/181/182/113 | 计划与stage cap/approval/freeze，保留12P ramp适用性差异 |
| §105–129，L1919–2264 | COM-183/184、TRD-049/054/059 | 即时核查、有序命令回读、幂等UNKNOWN恢复；cap初态/顺序差异 |
| §130–145，L2265–2533 | COM-176/065–084及TRD/POR/ACC | 有界观察、首单自然发生，缺遥测不能判健康 |
| §146–162，L2534–2774 | COM-175/117/123/145、TRD-049–055/059 | 安全收紧、中止、保留仓位/订单事实、回退/还原后新审查 |
| §163–180，L2775–2973 | COM-173/174/176/185 | 个人扩容、政策要求首单、证据化完成 |
| §181–205，L2974–3306 | COM-004/048/067/083/167–185/047/057 | 生产上下文、typed UI/事件/告警，不按字段拆功能 |
| §206–213，L3307–3415 | COM-062/170/171/206/208/209 | fake/staging/Testnet及生产dry-run边界 |
| §214–231，L3416–3771 | 上述能力验证及COM-228 | 并发、失效、UNKNOWN、abort/restore验证义务，未实际执行 |
| §232–247，L3772–4007 | 上述治理typed命令/持久结构及COM-054/193 | PostgreSQL权威、增加权限Human、安全自动收紧另行权限 |
| §248–264，L4008–4365 | 上述60要求/拒绝/演示/首单适用性 | 342验收项前置要求，Testnet不等生产身份或实际首单 |
| §265–281，L4366–4674 | COM-079/109/112/177–185及旧指南/跟踪 | 运行代码变化必须新candidate重走M15；未创建旧实施报告 |
| §282–292，L4675–4859 | COM-167–185/079、TRD-048 | typed清单不替权威；UI失效的安全备用入口不允许直接DB启用 |
| §293–299，L4860–5824 | COM-185及旧完成报告/342验收 | implementation-ready与actual NOT_RUN分开，不能自报投产通过 |

15S补明首单是否完成前必需由policy决定，避免把12P无自然信号与10F可选min trades当无条件矛盾；未补全flag启用失效、LaunchAuthorization消费、cap/Guard变化使context失效的形式化接线。Guard收紧与安全exit仍留精确组合缺口，未擅自修正文档或批准取舍。

累计647点（COM247），98/99有覆盖：94全文、4部分、1未读。下一处 **INDEX L1**，再4份部分；第4步/首卡未做，持续授权不变。

15S本组自检：实际diff、既有归属、首单适用性及仍缺接线已审，647个编号连续唯一，1588处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；三份授权文档修改，全局未完。

### INDEX 与总／后端／前端基线补齐组

固定BASE_SHA；15S检查点 `ab400d32a36d8f516891bc30856161b649056fa9` 已推送并回读3文件，干净且main未变。补读如下，不机械重读已覆盖段落：

- [INDEX](../../../V1.0/QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md)：**FULL_READ**，L1–1400、1401–2665，本次全文2665行。
- [00](../../../V1.0/QSP-00-开发总基线-v1.0.md)：**FULL_READ**，原L1–260，本次L261–1247；输出格式过滤误省单行减号，已专门补读L749/759，未漏公式。
- [01](../../../V1.0/QSP-01-后端架构与Spring-Modulith-v1.0.md)：**FULL_READ**，原L220–290、450–655；本次L1–219、291–449、656–1400、1401–2103。
- [02](../../../V1.0/QSP-02-前端架构-v1.0.md)：**FULL_READ**，原L1–200；本次L201–1400、1401–2480。

| 来源范围 | 对应与处理 |
| --- | --- |
| INDEX §1–8，L23–422 | 99文件／固定版本／历史附件识别及冲突原则，只为来源导航，不继承旧开发授权 |
| INDEX §9–22，L423–737 | 98正式来源分组与现有11模块／共性对应，无第12业务模块 |
| INDEX §23–47，L738–1420 | 旧M0–M16依赖、批次、上下文及阅读导航；非本轮任务／延期决定 |
| INDEX §48–60，L1421–1788 | 既有交易／资金／Live／DR／AI／前端／验收／首阶段约束的摘要，无新增能力或冲突裁决优先级 |
| INDEX §61–100，L1789–2665 | 旧目录/开发/验证/修订/报告/完工导航，不创建旧追踪文件，不以其documentation complete代替本轮准备检查 |
| 00 §1–8，L14–325 | 已核顶层范围、11模块及工程目录/栈，只读历史依据 |
| 00 §9–11，L326–447 | STR-016–041确定性运行与可插拔指标；未来例子沿STR-040，不逐一增点 |
| 00 §12–17，L448–654 | COM-022/190/193/094/100及各领域稳定键、事务/事件证据；技术规则不独立扩功能 |
| 00 §18–20，L655–774 | POR-011–026、TRD-017–020，独立仓位/真实Fill/费用及利润 |
| 00 §21–26，L775–978 | STR-002/006/009/021、BKT-001–022、COM-101–108/054、TRD-007，冻结版本与运行输入/AI生产边界 |
| 00 §27–37，L979–1247 | COM-046/057/065/192/227–230及已有界面/架构；旧实施与验收义务未运行 |
| 01 §1–17，L14–647 | 后端工程支撑、11模块、最小公共API/无环依赖/common基础设施；不按类/包拆功能 |
| 01 §18–27，L648–916 | 各模块的after-commit幂等与持久事实、COM-114/193；Position早期trading归属差异记portfolio |
| 01 §28–41，L917–1348 | COM-094/100/101/190/192/057/247，金融精度/时间/配置与默认禁Live |
| 01 §42–60，L1349–1797 | COM-046/065/109/227–230/247，技术health非业务readiness，分层测试与开发Compose |
| 01 §61–68，L1798–2103 | 旧文件建议/任务/验证/报告，不执行，不重建AGENTS或PROJECT_STATUS |
| 02 §1–26，L15–819 | COM-001/002/004/018/022/192，前端投影职责与REST/SSE/精度/时区，不另写交易规则 |
| 02 §27–44，L820–1349 | COM-005–017/025–043/048/063/147–153，市场/决策因果/历史来源/研究与Live明确操作 |
| 02 §45–63，L1350–1810 | COM-019/020/022/023/057/186/242/244，非空/错误/过期、条件性theme、本地proxy及typed UI |
| 02 §64–78，L1811–2142 | COM-018/020/022/024/038/228/231/243，验证/有界查询/历史来源/命令结果；基础可选OpenAPI生成不是取消12I正式contract治理 |
| 02 §79–85，L2143–2480 | COM-019/247及旧开发验证义务；缺backend明确不可用，不假数据/假Connected |

必要关联复查04B §52–53 L1231–1270：总基线持久化与专项选择完整快照/永久保留须区分范围，记STR-027，未擅自选存储方案。01示例Position归trading与05B推荐portfolio的差异新增记录；源码初始UI阶段“未来”与后续14系列正式能力按来源阶段区分，不能据早期措辞删除研究/Shadow/AI。

累计647点（COM247），99/99有覆盖：98全文、1部分（14A原L292–518）、0未读。下一处 **14A L1–291、519–6030**，再第4步全局关联；编号/来源/可讨论性全局检查未完成，不呈现首卡。持续授权与最终停点不变。

基线本组自检：五份授权文档diff及归属／存储范围差异已审，647个编号连续唯一，1596处链接及模块／共性来源范围有效，V1.0/V2.0对BASE无差异，git diff --check通过；全局检查仍未完。

### 14A 导航与全局上下文补齐组

[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) **FULL_READ：L1–6030**。原已读L292–518；本次L1–291、519–1700、1701–3200、3201–4600、4601–6030完整，仅省空行/fence/至少三连字符分隔行，单行数学减号保留。固定BASE_SHA。COM-248新增准确编号跨对象定位；其余对应既有主记录，不逐route/component建点。基线检查点 `a594fef7363fd6ed0dae89ff9f59b17cfc20f8e4` 已推送回读5文件，干净且main未变。

| 范围 | 对应 | 说明 |
| --- | --- | --- |
| §1–14，L23–517 | COM-001–004/053/054 | 旧角色分工按DIR-001排除；任务导航不是业务模块数 |
| §15–45，L518–1069 | COM-001/003/053/054 | 九组route、typed catalog、读/操作分离，不按路由添业务功能 |
| §46–72，L1070–1413 | COM-004/019/048/063 | 可信持续生产上下文，badge未知不能0；EXIT_ONLY/Guard别名缺口 |
| §73–89，L1414–1639 | COM-001/015/020/038/047 | breadcrumb/back context/deep links/关联来源，历史不能用当前Champion覆盖 |
| §90–94，L1640–1685 | COM-248 | 准确编号/前缀查对象，原文optional与实施要求差异 |
| §95–128，L1686–2094 | COM-018–024/193 | URL筛选/游标/UTC/状态/未知结果/同key契约 |
| §129–159，L2095–2447 | COM-002/022/023/048 | 个人明确目标、收紧入口快捷，增加权限单独review；非任意状态编辑 |
| §160–179，L2448–2696 | COM-004/018/053/057 | store/session清理/typed SSE/revision，未新增snapshot-cursor完整契约 |
| §180–218，L2697–3102 | COM-001/019/023/047/057/244 | 明确错误/降级/可用性、可选recent和原文不需favorites、a11y/无clickstream |
| §219–240，L3103–3412 | COM-001/002/192 | 前端目录/API/DTO/路由typed支撑，不拆字段功能 |
| §241–285，L3413–3905 | COM-001/004/019/020/192/245 | 内部安全重定向、兼容旧深链、旧tab/断线/上下文/lifecycle只导航 |
| §286–320，L3906–4351 | 上述能力及COM-208/228 | 导航/会话/未知结果/搜索/精度/隔离E2E/visual义务，未执行 |
| §321–342，L4352–4804 | COM-001/046/057/248及旧指南/任务 | 性能/安全遥测/路由说明/搜索任务不产生业务授权 |
| §343–377，L4805–5201 | COM-001/002/004/018/019/022/243 | 启动失败降级、GET取消不等命令取消、权限和运行模式清楚 |
| §378–405，L5202–5489 | COM-001/020/047/244/194/195/228 | 多tab靠后台、浏览器偏好、追溯与E2E证据义务 |
| §406–408，L5490–6030 | 上述能力与旧报告/206验收项 | 原文排除/未来功能留边界，不自报已实现/验收 |

累计648点（COM248），**99/99全文读取并对应**，0部分、0未读。全局ID search契约、状态别名及可选性是已识别的原文设计缺口，不借其声称没读或擅自定案。第3步来源提取已到全量，转入第4步检查，不等于准备全部完成；下一处market/strategy既有稿及关联，随后全模块/共性重复归属与来源可讨论性、99份覆盖总表、保护核验。只有全部检查达标才保存首卡。

14A本组自检：四份授权文档diff与导航／对象定位归属已审；648个编号连续唯一，1602处链接及模块／共性来源范围有效。99原路径/mode=100644/blob/字节数逐项匹配BASE与原INVENTORY，共6,948,533字节，V1树仍d43dabd1ba88c0092213b1ee10737cef1f1f6ff2；V1.0/V2.0无差异、旧SCOPE不存在，git diff --check通过。这是文档自检，不是独立评审或软件验收。

## 第4步分组检查记录（过程台账）

以下按实际完成次序保留当时检查和续接位置；当前结果见上方最终覆盖与检查。11业务模块与9共性组已逐组复核，只有来源含义或关联疑点才定向回原文，不把原文缺口误改为已解决。

### market：21点复核

已读现有market稿全部21点、C/D关系／讨论段及strategy/trading/backtest/shadow相关引用，核对共性观测／配置／后台任务／完整性／时钟／界面／验收主记录。必要原文复查12H L474–528、626–672、2140–2220、5500–5542；12O L1702–1745；13C L3026–3055、3110–3180；12G L575–622（均固定BASE_SHA，先前全文覆盖不重计）。

- 覆盖与归属：MKT-001–021均对应既有来源；领域保有行情事实/就绪/补数，配置、Job、scan、UI、告警和验收只引用各COM主记录。研究冻结输入与实时来源、Shadow观察补数与Live机会分开。
- 重复与粒度：外部获取/本地查询/恢复协调有不同结果；幂等、Decimal、字段、限流/退避不新增编号。每点用途可提出单个讨论问题；未来/可选属性保留。
- 过期缺口：删除“00/01/02等尚未读”泛化标记，已有读取与关联事实回填，未宣布其他组完成。
- 真缺口：MKT-010保留与归档、MKT-016Shadow公共投递、MKT-017状态映射、MKT-018RecoveryRun与durable Job历史接线仍待讨论／契约明确；并未自动批准产品取舍。

前次99份覆盖检查点 `8ce036142f823faf53c59c9e5e4310db371cdc04` 已正常推送且回读4文件一致，干净且main未变。累计648点不变。**下一处第4步 strategy STR-001 起**，其余模块、共性、全局总表和首卡尚未完成，持续授权不变。

market复核自检：四份授权文档实际diff已审，648编号连续唯一、1606链接及既有来源行范围有效，V1/V2对BASE无差异，git diff --check通过；这里只完成本组检查。

### strategy：76点复核

已读strategy全稿及evolution EVL-007/010/012/018、experiment EXP-009、trading TRD-005/006、portfolio POR-015/025与相关共性记录，按版本／运行／指标／信号／决策／退出核对关联。必要原文复查04B L1231–1270（快照选择）、10A L231–335（旧仓与进行中评估）、15F L3744–3797（选择／禁用）、12F L2930–3050（预热及证据保留）；固定BASE_SHA，既有全文不重复计覆盖。

- 76点来源与用途齐全，版本／指标／信号／决策／退出各有可单独讨论的问题；字段、Decimal、事务、测试不加ID。新增0，累计648不变。
- 冻结与晋升／回退、语义版本与系统配置、策略判断与资金事实／交易准入、受控评估重试与通用Job重试已明确主要记录位置，不自动合并／取消功能。
- 清理过期“晋升未提取、跨项目来源待读”等泛化标记；退役旧仓规则已经由10A/15L明确。顶层Strategy禁用选择与旧仓调度仍未完整衔接；保留原指标错误分类、实验物化、快照保留／归档、界面别名及受控重试差异，未替用户决定。
- 共性时钟／安全／配置／恢复／质量／验收引用既有COM，领域保有来源与决策语义；原验收命令未执行，不声称软件测试通过。

前次market检查点 `e18836ff9b6c957e8dcf0d8577bb01d4e0fdac32` 已推送并回读4文件，干净且main未变。**下一处第4步portfolio POR-001起**；其余组、共性、全局总表和首卡尚未完成，持续授权不变。

### portfolio：41点复核

已读portfolio 41点全稿、trading 59点全稿与account 14点全稿的资金／Fill／费用／常规及灾后恢复交界，核对BKT-007/017/022、SHD-004/010/013、RSH-034与COM-032–035/043/050–052/059/062/143/173/184，此前strategy退出组已对照。必要原文复查10E L3060–3120（AI建议与激活）、12F L1709–1860（财务／引用保护），固定BASE_SHA。交易／账户稿虽已复读，其过期缺口清理及本组检查记录接续完成，不在本提交冒称两组完成。

41点用途、来源、性质与讨论状态完整，原始默认金额未采纳。资金预留与风险预留、逐仓峰值与Portfolio HWM、查询与计算、常规与灾后恢复有不同目的；原子性、字段、算法不添ID。清除已被15M/N、14E等解决的待读标签，保留费用最终性、Position归属、stage-cap对接、AI风险建议形式、风险视图及灾后丢失证据契约；未来／可选功能仍未讨论。

前次strategy检查点 `3e8deeade098160dd9c6ad069578dbb0ef0bbd09` 已推送并回读4文件一致、干净、main未变。648点不变；**下一处trading/account既有稿的本组复核收口**，不是重读99份原文；其余模块／共性／总表／首卡未完。

### trading/account：59＋14点复核

两稿全篇与portfolio经济／恢复关系已复读，现完成共性配置／后台工作／凭据／Actor／时钟／完整性／留存／界面／上线验收关联。必要原文复查12H L480–535、674–706（注册工作类型与MAINTENANCE资源类），不把通用队列当原文未来定时Live维护实现。其余疑点沿各点已读正式来源及15M/N/15S对照，不机械重复99份全文。

- 订单UNKNOWN恢复、执行明细核对、账户对账、完整性扫描与灾后来源有各自主位置及不同目的；资金／仓位不归账户或UI重算。
- Paper/Backtest/Shadow公用模拟模型保留TRD主点；运行隔离／进度／屏障回各自业务稿。一次placement、域恢复、Job retry和API幂等不是相互替代许可。
- Live开关、人工控制、限制交集、Guard、就绪、preflight和上线授权的不同职责已明确；AI／AUTOMATION与确定SYSTEM保护分开，旧多角色按DIR-001排除，不取消个人必要确认。
- 清理所有本组过期待读和旧续读位置，保留明确的原文差异：交易所ID作用域待后续真实兼容性验证、费用最终性、模拟规则／时间／舍入、事故与界面别名、部分ReArm、可选reset、上线授权／Guard接线；账户重复hash、修复披露及灾后认领边界仍在原点。没有把设计缺口当成阅读缺口，也未批准任何动作。

73点来源／用途／性质／讨论状态齐全，未加字段／技术规则编号，累计648不变。前次portfolio检查点 `4ded22b49cedbac7f0374e7cb12e9c22b0cdd78c` 已推送回读4文件一致、干净、main未变。**下一处第4步backtest BKT-001起**；六个其余模块、共性、覆盖总表与首卡尚未完成，授权持续。

### backtest：34点复核

已读backtest全稿（首段输出截断的BKT-008–011已单独补齐，BKT-007/017/022此前已读），核对experiment候选／phase／比较／聚合、shadow隔离与恢复、evolution证据及attempt、research充分性与复用，关联COM-087/093/132/147/152/153等。必要原文复查12F L1243–1321、1606–1708；06D L1280–1358，固定BASE_SHA。Exposure关键词在06/08/09/11D/15I仅定位检索，未用检索冒充新增全文阅读。

- 原始行情与冻结修订分工、公共经济模型复用、失败重跑与Job恢复、经济轨迹与构建字节复现均有主记录；各研究consumer只引用不可变证据。
- 12F实际要求new dataset provenance且保护既有冻结修订物化／verified archive，修正COM-132一律“新dataset revision”的过度表述；并未宣称重物化天然满足exact rerun或新增自动历史代码部署。
- 34点来源／用途／性质／未讨论状态完整，指标字段和公式不添ID；保留真正缺口（状态／hash／Exposure、混合未知与失败、部分兼容、未来模式及具体历史执行机制），消除已过时的研究模块待读。

前次trading/account检查点 `1d6f4168bd6419b5ae781c876297ed4916cbc5bb` 已推送回读5文件、干净且main未变。累计648点；**下一处第4步experiment EXP-001起**，五模块、共性全组、99份总表及首卡未完。COM-132只完成本次关联修正，不据此标整个共性检查完成。


### experiment：47点复核

已读experiment全稿，核对backtest运行／恢复／指标、Shadow模式隔离、EVL-013–018/021/027/028、RSH-011/012/014/023与AIR-011及共性调度／配置／留存／界面／验收。原文关联已在各点给出，不机械重计全文；本组没有新增原文覆盖或编号。

普通对照、窗口选取、演化代际与生产晋升分别有主记录；AI建议、单候选变更和网格候选不互相冒充。旧无评价器流程疑点由15J明确，旧表适配仍保留。其余身份／物化／phase／质量态／距离／聚合优先级／hash投影差异具体留EXP原点。47点均可按单个用途讨论，未来性质保留，648点未变，无产品批准。

backtest检查点 `f20d4a8a02a06fd23a062383f41dbac47924f498` 已推送并回读5文件一致、干净、main未变。**下一处第4步shadow SHD-001起**；其余四模块、共性、99份总表和首卡未完，持续授权不变。


### shadow：24点复核

已读shadow全稿，核对STR运行／TRD共享模拟／POR资金，MKT恢复来源，EXP历史研究，EVL-001–005/021/022证据与验证门槛，RSH-014/018/023比较与复用及COM-150/190/227等共性主记录。本组沿既有各点原文引用复核，无新增全文覆盖。

观察恢复不授Live补买，独立准入不等完整验证链，指标／样本充分／规则通过／晋升资格分别有主位置。清除09B及10A/15L待读标签；排序／修订／屏障／停止适配／阈值示例／聚合优先级和builder归属等具体差异保留。24点来源／用途／性质／讨论状态齐全，未按字段或技术方法添号。

experiment检查点 `20b4614b8bc46108e3437c326828c0024df9e59e` 已推送回读4文件一致、干净、main未变。648点未变；**下一处第4步evolution EVL-001起**，三模块、共性、99份总表与首卡尚未完成，授权持续。


### evolution：33点复核

已读evolution全稿，逐一核对strategy草稿／冻结／版本／旧仓来源，BKT/EXP/SHD运行与指标，RSH-005/025–038和AIR-006/011，COM-026/054/151/160/164/165及配置／任务／留存／时钟／API／上线／验收主记录。已有原文证据和后续关联足以定位，本组不机械重读全文或计新增覆盖。

策略提案、演化代际、上层研究Program和生产请求分别处理不同对象；各个人确认也未擅自合并。11系待读标签已清理，Gate动态context已由15L明确，余下组件操作／旧政策物化／capability状态／去重／固定候选WF／HOLD／屏障／暂停政策／预算和收敛等准确缺口留原点。33点来源／用途／性质／讨论状态齐全，无新功能号或产品批准。

shadow检查点 `6843dd6afae9b11d420477a5657b247477be0f09` 已推送回读4文件一致、干净、main未变。648点；**下一处第4步research RSH-001起**，二模块、共性、99份总表与首卡未完，授权持续。


### research／ai：40＋11点复核

已读两稿全部功能点及关系／讨论段，核对experiment、shadow、evolution与共性来源／网络／凭据／配置／任务／界面／验收主记录。必要原文复查12F §105–114/139，L1857–1992、2348–2400，固定BASE_SHA，全文覆盖不重计。原始模型记录、curated memory、晋升证据及最小来源保护分层已说明，正式不硬删与具体purge对象适配仍保留缺口。

AI建议／校验不等事实评价／批准，参数空间与具体mutation不重复，上层研究编排不另造BKT/WF/Shadow引擎。清理已读11B/E的待读表述，保留状态映射、独立复验、评价顺序、component能力、研究媒介、动态workflow、Gate消费、未知外部计费和恢复等真实契约缺口。各点有独立用途和讨论问题，字段／内部算法不添号，51点均未讨论。

evolution检查点 `263938f22e45fee89cc760866439c8ba8c186184` 已推送回读4文件一致、干净、main未变。648点未变；11个业务模块本组检查均已记录，**下一处COMMON-REVIEW COM-001起**，按有意义功能组检查后补99份覆盖总表及最终保护／一致性核验，达到条件才准备首卡；授权持续。


### 共性第一组：COM-001–043

已读COMMON-REVIEW本组全部界面／观察／命令条目与附加来源；L181–357首次输出中部截断后，COM-019尾段及020已单独补齐。必要复查COM-193/242–244/248及相关安全／时钟记录；对照已完成的11模块事实与动作归属，没有机械重读全部原文或新计覆盖。

清理交易、Live、风险、AI、14O等已过期待读表述；Shadow标准模拟实体已由SHD-004明确，Paper缺完整创建／启停页面则保留。图表／列表／因果链、界面命令／后台幂等／表单冲突／会话观察分别有主位置，重复技术要求不添号。SSE交接、无ref命令恢复、状态别名、可选UI、设备与时间偏好差异如实保留。

research/ai检查点 `42cf4993efa1ed47603f7d848d9f9be0f2d2cc67` 已推送回读5文件一致、干净、main未变。累计648点未变；**下一处COMMON-REVIEW COM-044起**，剩余共性／99份总表／最终检查／首卡未完成，持续授权不变。


### 共性第二组：COM-044–064

已读全组与附加证据；首次长输出COM-046尾段／047及061末尾／062开头截断，已单独补齐。对照TRD／ACC／POR／RSH／EVL与COM现有安全、运行、投产和验收主记录。定向原文复查12M L1026–1062、1880–1940（§57/58、122–126），纠正上一界面组COM-024新写及既有COM-058的WARN误称：正式为UNKNOWN/HEALTHY/WARNING/UNSAFE/STALE，15M WARNING同名；14N SAFE/DEGRADED仍需显示适配。14N关键词只作定位，不当新增全文阅读。

保留真实差异：个人认证／秘密存储与部署选择、AI自动收紧上限、轮换激活后Abort、签名补偿、DR host前提、状态适配、留存保护和非金融自动修复权限。通道诊断／审计、秘密来源／元数据／轮换、身份／自动来源、对账／扫描／修复／复扫／ReArm及总览／源事项均有主位置；21点可独立讨论，字段／探针不新编号。本组只做文档核验，未运行验收或外部接口。

共性界面检查点 `5461c9cb96b4906bc5959d7fa490530b06eecc4a` 已推送回读4文件一致、干净、main未变。648点未变；**下一处COMMON-REVIEW COM-065起**，其余共性、99份总表、最终检查与首卡未完，持续授权不变。


### 共性第三组：COM-065–100

已读全组与附加来源；COM-079短截断的证据／共用段已单独补齐。核对交易UNKNOWN、各研究Run恢复、RSH/EVL预算／调度以及配置、时钟、发布、备份、留存和验收主记录。定向复查12J L1160–1238（§60–66），确认Portfolio→Position→Order与Account→Order→Position→Portfolio两种示例及禁止反向交叉并存，具体跨用例事务边界仍待明确，未改原文。

清理研究、配置、备份／发布待读标记；保留一般事故与Live状态、conditional note、SLO专门表单、worker压力投影、时区、锁序与维护计划映射等准确缺口。观察／配置／操作／恢复不同结果各有主位置，重试不授新外部副作用；36点来源／性质／用途／讨论状态齐全，无技术字段新编号。

共性安全检查点 `0891573a3b080beea169c9034d2cda776117b3a0` 已推送回读4文件一致、干净、main未变。648点未变；**下一处COMMON-REVIEW COM-101起**，其余共性、99份总表、最终检查与首卡未完，授权持续。


### 共性第四组：COM-101–117

已读配置／发布全组及附加证据，核对已读研究冻结输入、凭据与Actor上限、备份／留存、供应链、验收和14J/N/Q页面主记录。未重复计算全文覆盖；17点来源／性质／用途／讨论状态齐全，技术字段不添号。

已清理研究、12E/C/F、10F、12N及14/13系的过期待读标签。ConfigBundle与ChangeSet映射、Flag scope、部署锁与状态适配、SBOM推荐／要求、build实例与byte identity、个人本地CI及确认层次等具体差异保留。配置回退、应用回退、数据库restore、Champion回退不同对象不自动合并；发布或验证通过不授Live。

共性运行检查点 `cd4312976a8e8a654b995fe1f7cd46a69f0f64d9` 已推送回读4文件一致、干净、main未变。648点未变；**下一处COMMON-REVIEW COM-118起**，剩余共性、总表、最终检查与首卡未完，授权持续。


### 共性第五组：COM-118–146

已读备份／灾备／保留归档／隐私／完整性全组与附加来源，核对BKT/EXP/SHD/EVL/RSH/AIR恢复／冻结／引用及交易现实、发布、配置、时钟、来源上限、界面和验收已有主记录；无新增全文覆盖。29点来源／性质／用途／讨论状态齐全，不将字段或批处理步骤继续拆号。

清理过期待读标签；保留备份删除、SYSTEM hold、界面枚举、critical差异不可接受、journal原子性、普通不硬删与purge对象映射、独立政策命令、finding状态及页面补充能力缺后端等具体缺口。研究层级保留不等无限保留raw prompt，恢复不同于重新上线，匿名化不同于显示去标识；均未替用户裁决。

共性配置／发布检查点 `1c48bf855563cc33b283ce1562a20800efd515b0` 已推送回读4文件一致、干净、main未变。648点未变；**下一处COMMON-REVIEW COM-147起**，其余共性、总表、最终检查与首卡未完，授权持续。


### 共性第六组：COM-147–166

已读研究、AI与演化界面以及FakeAI支撑全部条目，核对BKT/EXP/SHD/EVL/RSH/AIR主记录、保留治理与13A/B/15Q/R验收已有映射；没有新增全文覆盖。清理11系待读与COMMON中间过期进度总述；历史读取事实继续留本清单，不重复建树。定向复查14D L4984–5010，将§417全账户CSV排除移至COM-021保存；不增加功能号。

20点有来源／用途／性质／讨论状态；界面展示与域计算单一主位置，页面不另造指标或批准。状态／质量／hash投影、DRAFT物化、跨域可比、会话与Run、记忆分类、反事实媒介、自治／工具／Gate／计费的真实契约缺口保留，未运行Fake或真实模型。

共性备份／数据检查点 `5e04dc0f3899769ce27ee661e933db8873d77d30` 已推送回读4文件一致、干净、main未变。648点未变；**下一处COMMON-REVIEW COM-167起**，剩余共性、总表、最终检查与首卡未完，授权持续。


### 共性第七组：COM-167–193

已读投产、安全网络、统一时间与接口全组及附加证据，对照TRD/ACC/POR/EVL领域事实、14E/J/K/N/O/Q界面、15D/S工程与13系验收主记录；本组无新增全文覆盖。27点来源／用途／性质／讨论状态齐全，字段和检查项不添号。

清理剩余待读标签；保留验收flag变化、授权消费、Guard变化失效、stage cap原子性／初态／预检顺序、中止后退出条件、状态投影、安全发现命令、时间适用、API scope与无ref跨刷新恢复等具体契约缺口。多层个人确认是否保留仍待讨论；文档关联不等实际投产、验收或恢复已验证。

共性研究界面检查点 `3006493d0eac8d28e33ce35e458dcab64b98e767` 已推送回读4文件一致、干净、main未变。648点未变；**下一处COMMON-REVIEW COM-194起**，共性194–248、总表、最终检查与首卡未完，持续授权不变。


### 共性第八组：COM-194–221

已读系统验收／要求追溯／RC验证／发布准备全组与附加证据，核对12K/L/N、13A–E、14M、15Q/R/S与业务异常、发布投产和留存主记录；本组无新增全文覆盖。28点来源／性质／用途／讨论状态齐全，无新编号。

清理已读核心及工程材料的待读标签；保留单场景runner代理、invalidation批准、子gate／聚合例外、debt转态、构建与冻结、exact产物／failpoint、pack-stage/gate hash、pack发布权限、政策API和个人确认层次的真实差异。13E已明确READY沿12E，不再虚列冲突；证据包、准备包和实际生产验收分别有主位置，任何PASS都不等本轮运行已验收。

共性投产／协议检查点 `6a16f22d1e21fa5f36f2f7b140bc120e17585b5d` 已推送回读4文件一致、干净、main未变。648点未变；**下一处COMMON-REVIEW COM-222起**，其余27点、总表、最终检查与首卡未完，授权持续。


### 共性第九组：COM-222–248

已读最后平台／质量／性能／供应链／前端／本地开发／准确ID定位27点与附加证据，核对12K/L/N、14A–Q、15C/D/P/Q/R/S已有主记录。没有新增全文覆盖。各点来源／用途／性质／讨论状态齐全，测试类、字段、工具与私有方法未独立添号；总648点不变。

清理已读材料的待读标签，保留诊断正式契约、供应链撤销／转态、性能并发／状态／长会话、复现与copy恢复、UNKNOWN跨刷新、storage、时区／浏览器、个人实际部署与查找契约的真实缺口。SBOM明确12N要求比12E推荐更强；14N复现标签与12N语义等价不能直接同义。开发启动不等个人生产一键安装；普通文档验证不等测试、运行或投产通过。

共性验收／发布证据检查点 `51b3ec476670ddf6e668c4f28bd27005bb74775d` 已推送回读4文件一致、干净、main未变。11业务模块400点、共性248点的逐组检查已记录；**下一处本INVENTORY的99份当前覆盖总表和全局最终核验**，达标后准备首卡，授权持续。
