# D00 迁移清单与读取覆盖

这是文件级元数据记录，不是 D01 功能/模块审计，不包含功能取舍建议。

## 固定来源与映射

源提交：`65506f5076deb305ad99a45ed2850a44007681ea`。源 docs tree：`9d633a9c24766c1a0373061e1e293e9e0d4dfeeb`。

来源为 GitHub 完整 tree 响应，`truncated=false`。下面每行 F 的旧路径为 `docs/F`，新路径为 `docs/V1.0/F`；mode 均为 `100644`，type 均为 blob。这个规则和逐项文件名共同给出完整的一对一路径映射。

99 行，6,948,533 字节，无目录、符号链接或额外资源。以这些文件名、mode、blob SHA 重算 Git tree，结果等于上述源 tree；不是只比较文件数量。迁移时复用原 blob。新增 V1.0/README.md 不计入原始集合。

## 正文阅读覆盖

原 99 份文件的元数据均已核对；正文未进行全量审计。仅旧 INDEX 的 1–100 行在 D00 读取，用于识别旧导航和历史执行声明，标记 PARTIAL；其余 98 份本轮正文 NOT_READ。旧聊天中的抽查不视为本轮审计覆盖。

D01 尚未开始，没有已经确认的产品范围或功能去留结果。授权后的后续阅读应新增文件/行段、固定 SHA、完整/部分状态和续读位置；不能把本表误当“已经读完全部文档”。

## 链接检查边界

本轮检查新入口的路径目标和历史同目录结构；未对 99 份原文执行全部内链、锚点或外部 URL 扫描。旧路径通过源提交及迁移映射定位，发现问题记录而不改写原始 blob。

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

[当前状态](../STATE.md) · [归档说明](../V1.0/README.md)
