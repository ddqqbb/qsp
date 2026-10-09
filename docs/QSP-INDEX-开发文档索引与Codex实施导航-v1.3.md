# QSP 开发文档索引与 Codex 实施导航 v1.3

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）
> **Document Type**: Canonical Documentation Index / Codex Navigation Guide
> **Version**: v1.3（候选；待 PR #45 新 HEAD Human Re-Review、人工合并及准确 main 双门 CI）
> **Repository**: `qsp/`
> **Frontend**: `unm/`
> **Backend**: `unx/`
> **Java Root Package**: `com.qsp`
> **Purpose**: 将 QSP 当前全部正式设计规范、治理规范、前端规范和 M0–M16 实施规格收口为一份可供 Human 与 Codex 使用的总导航；明确版本优先级、文档职责、Milestone 阅读范围、Codex 最小上下文加载策略、冲突处理方式和实施顺序。
> **Important**: 本文件是导航文档，不新增业务语义，不覆盖任何正式规格。
> **Revision scope**: SPEC-M4-W07-B02-FIN-01 / Issue #44；仅候选选择 05F v1.2、15G v1.3 和本 INDEX v1.3，保留 05B/05D v1.1、其余正式规格 v1.0。旧版本保留；[Human Direction 6084902564](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) 已批准 A/B/C/D 金融方向，但同一 PR #45 的新 HEAD 尚待 Human Re-Review、人工合并和准确 main 双门 CI，故 INDEX v1.2 仍现行。本 INDEX 不批准 W07-B02 业务实施；无受控估费来源及不支持的跨币种转换按 05F §151 保持非 READY。
> **Canonical count**: 98 个正式 Document ID + 1 个 INDEX ID = 99 个逻辑文档；物理 QSP 文件数为 109（此前 106 + 本 Issue 的 3 个候选新版本），历史版本不新增逻辑 Document ID。早期对话草稿仍非 Canonical。

---

# 1. 为什么需要本 INDEX

QSP 文档已经形成完整体系：

```text
总体设计
→ 开发基线
→ 领域设计
→ 交易 / 研究 / Live
→ Production Governance
→ System Acceptance
→ Operator Console
→ M0–M16 Execution Specs
```

文档数量接近一百份后，最大的风险不再是“缺文档”，而是：

```text
Codex 一次性加载太多文档
→ 上下文被稀释
→ 找不到当前任务真正约束
→ 错把背景设计当当前 implementation task
→ 错把历史 revision 当现行版本
→ 实现跨 Milestone 范围
→ 产生巨大 patch
```

因此，本 INDEX 的核心作用不是让 Codex：

```text
一次性阅读全部 99 份
```

而是让 Codex：

```text
先定位 Milestone
→ 再定位 Work Unit / Batch
→ 只加载当前 Batch 必需规格
→ 实现
→ 验证
→ 更新 tracking
```

---

# 2. Documentation Authority Model

当前 Canonical QSP 文档分为四层。

## Layer A — Formal Development Specifications

```text
QSP-00
QSP-01
QSP-02
QSP-03A ... QSP-14Q
```

这些文件定义：

```text
architecture
domain semantics
business invariants
governance
API
persistence
security
acceptance
frontend behavior
```

它们是实现语义的正式来源。

---

## Layer B — Implementation Planning / Codex Protocol

```text
QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md
QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md
```

它们回答：

```text
先做什么？
后做什么？
一个 Codex task 应该多大？
如何验证？
如何处理失败？
如何报告完成？
```

---

## Layer C — Milestone Execution Specifications

```text
QSP-15C ... QSP-15S
```

一一对应：

```text
M0 ... M16
```

它们负责把正式设计翻译为：

```text
actual Work Units
actual Batches
actual implementation order
required tests
exit criteria
Codex completion report
```

---

## Layer D — Repository Implementation State

这些不是最初的设计规格，而是在真正开发过程中持续更新：

```text
AGENTS.md
PROJECT_STATUS.md
docs/implementation/MILESTONE-PLAN.md
docs/implementation/WORK-QUEUE.md
docs/implementation/WORK-UNIT-LOG.md
docs/implementation/RISK-REGISTER.md
docs/implementation/KNOWN-DEVIATIONS.md
```

它们描述：

```text
当前代码已经做到哪里
当前 Batch 是什么
哪些测试已通过
哪些 deviation 已存在
当前 repository 与设计规格之间有什么现实状态
```

它们不能偷偷覆盖正式规格。

---

# 3. Current Canonical Version Policy

Issue #36 的 SPEC-M4-FIN-01 和 Issue #38 的 SPEC-M4-AVG-01 均已 Human Review、人工合并及准确 main 双门 CI；INDEX v1.2 现行，05B/05D/05F v1.1 与 15G v1.2 的已验收规则继续生效。Human 在 Issue #44 授权本次有界候选修订；只有本 PR 经独立 Human Review、人工合并及准确 main 双门 CI 后，本 v1.3 INDEX 才选择以下版本：

```text
QSP-05B = v1.1（gross BUY 平均入场价的派生表示与权威边界）
QSP-05D = v1.1（SELL Base Asset Fee / FeeValuationEvidence）
QSP-05F = v1.2（保留 v1.1 G1/G2/G3，增补 W07-B02 金融/估值候选条款）
QSP-15G = v1.3（保留 v1.2 平均价，增补 W07-B02 实施入口、REQ-055–062 与向量）
QSP-00～QSP-15S 其余 94 个 Document ID = v1.0
QSP-INDEX = v1.3
```

同一 Document ID 的旧版本留作历史，不与选定新版本同时承担本修订范围的现行权威。QSP-00 v1.0、QSP-05B/05D v1.1 及 05F v1.1 §16.1 G1、G2/G3、15G v1.2 平均价政策均不变；新 §149 的 18 位有效数字只用于无限收益率商，不继承 24 位成本或 34 位平均价规则。M4-W06 与 M4-W07-B01 已 Human ACCEPTED；M4-W07-B02 仍 `NOT_STARTED / PLANNED`。本 INDEX 候选版本即使通过门禁，也不提供现成的 §151 受控估费 issuer/provider；缺源时非 READY，B02 仍须独立实施授权。

当前 Canonical 序列从以下文件开始：

```text
QSP-00-开发总基线-v1.0.md
QSP-01-后端架构与Spring-Modulith-v1.0.md
QSP-02-前端架构-v1.0.md
```

随后依次进入：

```text
QSP-03A ... QSP-15S
```

当前 Canonical Set：

```text
98 个 QSP-00 ～ QSP-15S 正式 Document ID
+ 本 INDEX Document ID
= 99 个现行逻辑文档
```

`QSP-项目详细设计-v1.0.md` / `v1.1.md` 属于早期 master design draft / 对话历史产物，用户本地最终正式集合中没有保存，因此：

```text
NOT PART OF CURRENT CANONICAL SET
NOT REQUIRED FOR CODEX IMPLEMENTATION
NOT COUNTED IN THE 99-DOCUMENT LOGICAL SET
```

同样，对话中临时出现过的 `QSP-00` / `QSP-01` 的 `v1.1` 变体也不属于当前用户本地 Canonical 集合。

Issue #36 的 05D/05F v1.1、Issue #38 的 05B v1.1/15G v1.2 已验收；旧版保留为历史。Issue #44 只授权 05F v1.2、15G v1.3 与本 INDEX v1.3 的候选修订；其他 Document ID 的未来修订仍须 Human 明确授权。

不得因为对话历史里存在临时高版本文件，就自动把它认定为现行版本。

---

# 4. Important Revision Rule

不同 Document ID 之间不得通过“猜优先级”解决真实冲突。

例如：

```text
QSP-05D
vs
QSP-10C
```

如果只是：

```text
05D = generic Order / Fill semantics
10C = Live-specific extension
```

则按作用域组合。

如果出现无法同时成立的正式约束：

```text
STOP
→ record SPEC_CONFLICT
→ request clarification / formal revision
```

不得：

```text
Codex 自行选择自己喜欢的一份
```

正式修订必须形成受控的新版本，例如：

```text
v1.0 → v1.1
v1.1 → v1.2
```

而不是静默修改已发布 v1.0。

---

# 5. Formal Spec Authority Rule

当前实现 authority 来自：

```text
QSP-00 ～ QSP-15S candidate Canonical specs only after Issue #44 PR Human Review, manual merge and exact-main dual-green CI: 05B/05D v1.1; 05F v1.2; 15G v1.3; all other IDs v1.0
```

任何早期 master design draft、临时版本、对话草稿若未进入当前用户本地 Canonical 集合：

```text
must not override formal specs
```

若 repository 代码与正式规格不一致：

```text
inspect
→ classify deviation
→ follow formal spec unless a real spec conflict/revision is approved
```

---

# 6. Duplicate Attachment Rule

对话中同名文件可能因为重新生成/上传出现多次。

例如：

```text
QSP-04C-Signal与Signal-Edge-v1.0.md
```

可能有多个 attachment occurrence。

这表示：

```text
same logical document attached more than once
```

而不是：

```text
multiple versions
```

Canonical identity 使用：

```text
filename + formal version
```

不是 attachment count。

---

# 7. Current Canonical Document Count

本 INDEX v1.3 候选保持 98 个正式规格 Document ID；05F v1.2 与 15G v1.3 仅候选替代同 ID 的旧现行版本，不新增 Document ID：

组成：

```text
3   QSP-00 / QSP-01 / QSP-02
5   QSP-03 market
5   QSP-04 strategy
6   QSP-05 portfolio / trading
4   QSP-06 replay / backtest
2   QSP-07 experiment
3   QSP-08 walk-forward
2   QSP-09 shadow
6   QSP-10 promotion / live
5   QSP-11 AI research / evolution
16  QSP-12 production governance
5   QSP-13 system acceptance / RC validation
17  QSP-14 operator console / frontend governance
19  QSP-15 implementation / execution
----------------------------------------
98
```

加上本文件：

```text
99 current canonical logical QSP documents
```

---

# 7.1 Logical Document Reconciliation

以下是 Document ID 数量，不是含历史版本的磁盘文件数：

```text
QSP-00 / QSP-01 / QSP-02            3
QSP-03A ... QSP-03E                  5
QSP-04A ... QSP-04E                  5
QSP-05A ... QSP-05F                  6
QSP-06A ... QSP-06D                  4
QSP-07A ... QSP-07B                  2
QSP-08A ... QSP-08C                  3
QSP-09A ... QSP-09B                  2
QSP-10A ... QSP-10F                  6
QSP-11A ... QSP-11E                  5
QSP-12A ... QSP-12P                 16
QSP-13A ... QSP-13E                  5
QSP-14A ... QSP-14Q                 17
QSP-15A ... QSP-15S                 19
---------------------------------------
正式规格                              98
QSP-INDEX                             1
---------------------------------------
Total logical IDs                     99
```

Issue #36 新增 05D/05F/15G/INDEX v1.1，形成 103 个物理 QSP 文件；Issue #38 新增 05B v1.1、15G v1.2、INDEX v1.2，形成 106 个。本 Issue #44 再新增 05F v1.2、15G v1.3、INDEX v1.3，保留旧版后为 **109 个物理 QSP 文件**（99 + 4 + 3 + 3）；逻辑集合仍为 99，候选尚未生效。

因此截图中最前面的：

```text
QSP-00-开发总基线-v1.0.md
QSP-01-后端架构与Spring-Modulith-v1.0.md
QSP-02-前端架构-v1.0.md
```

正是正确的 Canonical 起点。

---

# 8. Non-Canonical Conversation Artifacts

对话早期曾存在：

```text
QSP-项目详细设计-v1.0.md / v1.1.md
以及临时出现的部分 v1.1 baseline 变体
```

它们没有进入用户本地最终 99 文件集合，因此：

```text
NOT CANONICAL
NOT TO BE COPIED INTO THE REPOSITORY
NOT TO BE USED AS DEFAULT CODEX INPUT
NOT COUNTED
```

Issue #36 的 05D/05F v1.1 与 Issue #38 的 05B v1.1/15G v1.2 已经 Human 批准并合并。05F v1.1、15G v1.2 仅在本候选 §3 门禁完成后转为历史；早期对话草稿不是这些文件。

---

# 9. Canonical Inventory — Baseline

当前：

```text
QSP-00-开发总基线-v1.0.md
QSP-01-后端架构与Spring-Modulith-v1.0.md
QSP-02-前端架构-v1.0.md
```

职责：

```text
项目开发基线
后端 Modular Monolith / Spring Modulith
frontend architecture baseline
cross-cutting coding rules
```

---

# 10. Canonical Inventory — QSP-03 Market

```text
QSP-03A-市场领域模型与模块边界-v1.0.md
QSP-03B-Binance行情网关-v1.0.md
QSP-03C-Kline处理与Closed事件-v1.0.md
QSP-03D-Market持久化与数据模型-v1.0.md
QSP-03E-Market数据恢复与Readiness-v1.0.md
```

核心主题：

```text
Market domain
REST / WebSocket
Kline normalization
closed-candle authority
persistence
gap recovery
market readiness
```

---

# 11. Canonical Inventory — QSP-04 Strategy Runtime

```text
QSP-04A-Strategy-Runtime核心模型-v1.0.md
QSP-04B-Indicator可插拔计算框架-v1.0.md
QSP-04C-Signal与Signal-Edge-v1.0.md
QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md
QSP-04E-Strategy-Decision与Reason-Code-v1.0.md
```

核心链：

```text
Kline
→ Indicator
→ Signal
→ Signal Edge
→ Runtime
→ StrategyDecision
```

---

# 12. Canonical Inventory — QSP-05 Portfolio / Trading

```text
QSP-05A-Portfolio与资金模型-v1.0.md
QSP-05B-独立Position生命周期-v1.1.md
QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md
QSP-05D-Order-Fill与手续费模型-v1.1.md
QSP-05E-Paper-Execution-v1.0.md
QSP-05F-PnL与Profit-Exit-v1.2.md
```

核心主题：

```text
capital
Position
TradingIntent
TradeEligibility
Order
Fill
fees
Paper Execution
PnL
profit exits
```

---

# 13. Canonical Inventory — QSP-06 Replay / Backtest

```text
QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md
QSP-06B-Backtest-Execution-Simulator-v1.0.md
QSP-06C-Backtest-Runner与Determinism-v1.0.md
QSP-06D-Backtest-Metrics与Evaluator-v1.0.md
```

核心主题：

```text
historical dataset
ReplayClock
execution simulator
determinism
metrics
evaluation
```

---

# 14. Canonical Inventory — QSP-07 Experiment

```text
QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md
QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md
```

---

# 15. Canonical Inventory — QSP-08 Walk-Forward

```text
QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md
QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md
QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md
```

---

# 16. Canonical Inventory — QSP-09 Shadow

```text
QSP-09A-Shadow领域模型与Execution-v1.0.md
QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md
```

---

# 17. Canonical Inventory — QSP-10 Promotion / Live

```text
QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md
QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md
QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md
QSP-10D-Live-Operations与Kill-Switch-v1.0.md
QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md
QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md
```

关键：

```text
Promotion
Champion
Account reconciliation
UNKNOWN Order recovery
Kill Switch
Live risk
Production Acceptance
```

---

# 18. Canonical Inventory — QSP-11 AI Research / Evolution

```text
QSP-11A-AI-Research-Context与Research-Memory-v1.0.md
QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md
QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md
QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md
QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md
```

核心边界：

```text
AI = research authority
AI ≠ production authority
```

---

# 19. Canonical Inventory — QSP-12 Production Governance

```text
QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md
QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md
QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md
QSP-12D-Observability-SLO与Incident-Response-v1.0.md
QSP-12E-Release-Deployment与Change-Management-v1.0.md
QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md
QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md
QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md
QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md
QSP-12J-Database-Performance与Capacity-Planning-v1.0.md
QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md
QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md
QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md
QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md
QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md
QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md
```

这一组是：

```text
production foundation
```

不是：

```text
optional enterprise extras
```

---

# 20. Canonical Inventory — QSP-13 System Acceptance / RC

```text
QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md
QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md
QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md
QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md
QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md
```

核心链：

```text
Requirement
→ Scenario
→ Exact Candidate
→ Evidence
→ Gate
→ Evidence Pack
→ Production Handoff
```

---

# 21. Canonical Inventory — QSP-14 Operator Console / Frontend Governance

```text
QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md
QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md
QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md
QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md
QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md
QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md
QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md
QSP-14H-AI-Research与Evolution-Workbench-v1.0.md
QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md
QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md
QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md
QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md
QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md
QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md
QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md
QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md
QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md
```

关键原则：

```text
Frontend Projection ≠ Source Of Truth
Navigation ≠ Authorization
SSE Connected ≠ Synchronized
UNKNOWN ≠ FAILED
```

---

# 22. Canonical Inventory — QSP-15 Implementation / Execution

总实施规划：

```text
QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md
QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md
```

M0–M16：

```text
QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md
QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md
QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md
QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md
QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.3.md
QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md
QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md
QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md
QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md
QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md
QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md
QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md
QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md
QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md
QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md
QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md
QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md
```

---

# 23. Implementation Sequence

唯一主实施顺序：

```text
M0 Repository & Build Baseline
→ M1 Architecture & Persistence Foundation
→ M2 Market Data Foundation
→ M3 Deterministic Strategy Runtime
→ M4 Portfolio / Trading Core
→ M5 Paper Trading End-to-End
→ M6 Historical Replay / Backtest
→ M7 Experiment / Walk-Forward
→ M8 Shadow Evaluation
→ M9 Promotion Governance
→ M10 Live Safety Foundation
→ M11 Controlled Live Execution
→ M12 AI Research / Evolution
→ M13 Production Governance Foundation
→ M14 Operator Console Core
→ M15 System Acceptance / Release Evidence
→ M16 Production Readiness & Go-Live Drill
```

---

# 24. Hard Dependency Chain

核心：

```text
M0 → M1

M1 → M2
M1 → M3
M1 → M4

M2 → M3
M3 → M4

M2 + M3 + M4 → M5

M5 → M6
M6 → M7
M7 → M8
M8 → M9

M4 + M5 + M9 → M10
M10 → M11

M6 + M7 + M8 + M9 → M12

M10 + M11 → M13
M13 → M14
M13 + M14 → M15
M15 → M16
```

---

# 25. M12 AI And First Controlled Live

M12 AI Research 是 QSP V1 完整能力的一部分。

但确定性生产执行：

```text
must not depend on AI availability
```

如果只讨论首次 Controlled Live 的技术关键路径：

```text
M12 is not allowed to become a Live dependency
```

---

# 26. Codex Golden Rule

不要把 99 份 Markdown 一次性粘给 Codex。

正确：

```text
INDEX
+ QSP-15B
+ current Milestone Execution Spec
+ directly referenced formal specs
+ current repository tracking docs
```

---

# 27. Minimal Context Package

每个 Batch 推荐加载：

```text
1. QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md
2. QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md
3. 当前 Mx Execution Spec
4. 当前 Work Unit 对应的 1–5 份正式 source specs
5. AGENTS.md
6. PROJECT_STATUS.md
7. WORK-QUEUE.md
8. 必要时 WORK-UNIT-LOG / KNOWN-DEVIATIONS
```

不要默认加载：

```text
all QSP-03 ... QSP-14
```

---

# 28. Codex Prompt Construction

每次交给 Codex 的 task packet 推荐：

```text
Batch ID:
Milestone:
Work Unit:
Goal:

Read First:
- QSP-INDEX...
- QSP-15B...
- QSP-15X current milestone...
- exact source specs...

Repository State:
- AGENTS.md
- PROJECT_STATUS.md
- WORK-QUEUE.md

Scope:
...

Non-Goals:
...

Hard Invariants:
...

Expected Files / Areas:
...

Required Tests:
...

Verification Commands:
...

Completion Criteria:
...

Do not:
- expand scope
- change unrelated dependencies
- silently revise specs
- declare milestone ACCEPTED
```

---

# 29. Batch Size

Codex Batch必须：

```text
one bounded goal
```

而不是：

```text
implement M4
```

正确：

```text
M4-W02-B01
Capital Reservation
```

---

# 30. Batch Completion State

Codex只能：

```text
COMPLETED_READY_FOR_REVIEW
PARTIAL
BLOCKED
FAILED
```

Milestone：

```text
READY_FOR_REVIEW
```

而不是自报：

```text
ACCEPTED
```

---

# 31. Milestone Reading Guide — M0

Execution：

```text
QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-00-开发总基线-v1.0.md
QSP-01-后端架构与Spring-Modulith-v1.0.md
QSP-02-前端架构-v1.0.md
QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md
```

重点：

```text
repo
Maven
frontend
Docker
CI commands
build identity
```

---

# 32. Milestone Reading Guide — M1

Execution：

```text
QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-00-开发总基线-v1.0.md
QSP-01-后端架构与Spring-Modulith-v1.0.md
QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md
QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md
QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md
```

重点：

```text
module boundaries
QspClock
BigDecimal / JSON decimal
Flyway
jOOQ
API foundation
HTTP idempotency
```

---

# 33. Milestone Reading Guide — M2

Execution：

```text
QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-03A-市场领域模型与模块边界-v1.0.md
QSP-03B-Binance行情网关-v1.0.md
QSP-03C-Kline处理与Closed事件-v1.0.md
QSP-03D-Market持久化与数据模型-v1.0.md
QSP-03E-Market数据恢复与Readiness-v1.0.md
QSP-12J-Database-Performance与Capacity-Planning-v1.0.md
QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md
QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md
```

---

# 34. Milestone Reading Guide — M3

Execution：

```text
QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-04A-Strategy-Runtime核心模型-v1.0.md
QSP-04B-Indicator可插拔计算框架-v1.0.md
QSP-04C-Signal与Signal-Edge-v1.0.md
QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md
QSP-04E-Strategy-Decision与Reason-Code-v1.0.md
QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md
QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md
```

---

# 35. Milestone Reading Guide — M4

Execution：

```text
QSP-15G-M4-Portfolio-Trading-Core-Execution-Spec-v1.3.md
```

Primary source：

```text
QSP-05A-Portfolio与资金模型-v1.0.md
QSP-05B-独立Position生命周期-v1.1.md
QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md
QSP-05D-Order-Fill与手续费模型-v1.1.md
QSP-05F-PnL与Profit-Exit-v1.2.md
QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md
```

M4 不把 `QSP-05E Paper Execution` 当主实现；Paper 在 M5。

---

# 36. Milestone Reading Guide — M5

Execution：

```text
QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-05E-Paper-Execution-v1.0.md
QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md
QSP-05D-Order-Fill与手续费模型-v1.1.md
QSP-05F-PnL与Profit-Exit-v1.2.md
```

---

# 37. Milestone Reading Guide — M6

Execution：

```text
QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md
QSP-06B-Backtest-Execution-Simulator-v1.0.md
QSP-06C-Backtest-Runner与Determinism-v1.0.md
QSP-06D-Backtest-Metrics与Evaluator-v1.0.md
```

---

# 38. Milestone Reading Guide — M7

Execution：

```text
QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md
QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md
QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md
QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md
QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md
```

---

# 39. Milestone Reading Guide — M8

Execution：

```text
QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-09A-Shadow领域模型与Execution-v1.0.md
QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md
```

---

# 40. Milestone Reading Guide — M9

Execution：

```text
QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md
QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md
QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md
```

---

# 41. Milestone Reading Guide — M10

Execution：

```text
QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md
QSP-10D-Live-Operations与Kill-Switch-v1.0.md
QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md

QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md
QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md
QSP-12D-Observability-SLO与Incident-Response-v1.0.md
QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md
QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md
```

---

# 42. Milestone Reading Guide — M11

Execution：

```text
QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md
QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md
QSP-10D-Live-Operations与Kill-Switch-v1.0.md
QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md
QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md
QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md
QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md
QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md
```

关键：

```text
persist-before-submit
UNKNOWN
same clientOrderId recovery
no blind retry
```

---

# 43. Milestone Reading Guide — M12

Execution：

```text
QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-11A-AI-Research-Context与Research-Memory-v1.0.md
QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md
QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md
QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md
QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md
```

必要 research execution dependencies：

```text
QSP-06
QSP-07
QSP-08
QSP-09
```

按具体 Work Unit 加载，不要全部一次加载。

---

# 44. Milestone Reading Guide — M13

Execution：

```text
QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-12A ... QSP-12P
```

但 **不要每个 Batch 都同时加载全部 16 份**。

例如：

```text
M13-W01 Backup/DR
→ 12C + 12F + 12O

M13-W04 Config
→ 12G

M13-W05 Jobs
→ 12H

M13-W06 API
→ 12I

M13-W07 Database
→ 12J

M13-W08 Testing
→ 12K

M13-W09 Performance
→ 12L

M13-W10 Supply Chain
→ 12N

M13-W12 Readiness
→ 12P + relevant dynamic safety specs
```

---

# 45. Milestone Reading Guide — M14

Execution：

```text
QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-14A ... QSP-14Q
```

同样：

```text
load by workspace
```

不是：

```text
load all 17 for every Vue component
```

例如：

```text
Market workspace
→ 14A + 14C + 14O + 14P + 14Q

Trading workspace
→ 14A + 14D + 14O + 14P

Risk workspace
→ 14A + 14E + 14O + 14P

Acceptance workspace
→ 14A + 14M + 14O

Frontend infrastructure
→ 14O + 14P + 14Q
```

---

# 46. Milestone Reading Guide — M15

Execution：

```text
QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md
QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md
QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md
QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md
QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md
QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md
```

Supporting：

```text
QSP-12K
QSP-12L
QSP-12N
QSP-12P
```

按 Work Unit 加载。

---

# 47. Milestone Reading Guide — M16

Execution：

```text
QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md
```

Primary source：

```text
QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md
QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md
QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md
QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md
QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md
QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md
QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md
QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md
```

M16 必须保持：

```text
Human-governed permission increase
```

---

# 48. Architecture Invariants — Always Applicable

以下即使当前 batch 没有显式加载所有来源，也不得违反：

```text
Monorepo
Modular Monolith
Java root = com.qsp
PostgreSQL = durable source of truth
Redis = rebuildable
Financial values = BigDecimal / NUMERIC
Time = QspClock / Instant / UTC
No business Instant.now()
No H2 as sole SQL proof
No network inside long DB transaction
No cross-module internal repository access
No circular module dependencies
No hidden generic risk engine
No generic blind retry over external side effects
No AI production authority
No frontend business authority
```

---

# 49. Canonical Trading Chain

始终：

```text
Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ Strategy Runtime
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ Capital Reservation
→ ExecutionRequest
→ Order
→ Fill
→ Position
→ Portfolio / PnL
```

不能：

```text
Signal → Exchange Order
```

---

# 50. Signal Invariants

```text
GREEN / RED / NEUTRAL
```

Edge：

```text
RED → GREEN       = BUY_TRIGGER
NEUTRAL → GREEN   = BUY_TRIGGER
GREEN → RED       = SELL_CANDIDATE
GREEN → GREEN     = no retrigger
```

并且：

```text
BUY_TRIGGER != Order
SELL_CANDIDATE != Sell
```

---

# 51. Market Invariants

```text
closed candles only
for formal strategy evaluation
```

Recovery：

```text
recovery replay edge
≠ fresh Live trigger
```

Gap：

```text
never synthesize OHLCV
```

---

# 52. Order / Fill Invariants

```text
persist Order/clientOrderId before side effect
```

UNKNOWN：

```text
may-have-sent
```

因此：

```text
UNKNOWN
→ recover exact order identity
```

绝不：

```text
UNKNOWN
→ new clientOrderId
→ submit again
```

Fill：

```text
immutable
idempotent
actual exchange fee authoritative
```

---

# 53. Financial Invariants

```text
AcquisitionCost
= BuyQuoteAmount + BuyFeeQuoteValue

NetSellIncome
= SellQuoteAmount - SellFeeQuoteValue

NetProfit
= NetSellIncome - ReleasedAcquisitionCost

NetProfitRate
= NetProfit / AcquisitionCost
```

Capital：

```text
CostBasisCapital
= available + frozen + positionCapital

CostBasisCapital
= initialCapital + realizedPnL

Equity
= CostBasisCapital + unrealizedPnL
```

Utilization：

```text
(frozenCapital + positionCapital)
/
(available + frozen + positionCapital)
```

---

# 54. Live Safety Invariants

始终区分：

```text
RiskPolicy
OperationalRestriction
Kill Switch
ProductionSideEffectGuard
LiveTradingControl
TradeEligibility
```

并且：

```text
cause recovered
≠ restriction cleared
≠ Guard armed
≠ Live enabled
```

---

# 55. Production Lifecycle Invariants

```text
Build
≠ Release
≠ Deployment
≠ Production Acceptance
≠ Production Readiness
≠ Go-Live Approval
≠ Guard ARM
≠ Live ENABLE
```

---

# 56. DR Invariants

```text
Database Restore
≠ Trading Reality Restored
```

Restore：

```text
RECOVERY_MODE
Live disabled
Guard blocked
Redis rebuilt
Exchange reconciled
Integrity verified
Tombstones replayed
fresh readiness required
```

---

# 57. AI Invariants

AI 可：

```text
analyze
review
hypothesize
propose
mutate DRAFT
plan research
```

AI 不可：

```text
place Live order
enable Live
arm Guard
approve Promotion
switch Champion
activate RiskPolicy
clear restriction
read secret
approve Go-Live
```

Candidate：

```text
Backtest
→ Walk-Forward
→ Shadow
→ Promotion Gate
```

---

# 58. Frontend Invariants

```text
Frontend State
≠ Source Of Truth

Navigation
≠ Authorization

HTTP Timeout
≠ Server Did Nothing

SSE Connected
≠ Synchronized

UNKNOWN
≠ FAILED

STALE
≠ ERROR

Signal GREEN
≠ Success

Signal RED
≠ Error
```

---

# 59. Acceptance Invariants

```text
Fixture Precondition
≠ Behavior Under Test

Scenario Exists
≠ Requirement Covered

Same Commit
≠ Same Candidate

New PASS
≠ Delete Old FAIL

Product Defect
≠ Invalidatable Harness Error

99% Coverage
≠ Q0 Complete

Evidence Fresh
≠ Evidence Applicable

EvidencePack VALID
≠ Release Approved
```

---

# 60. M16 First-Live Invariants

```text
Stage 1
= restrictive minimal exposure
```

有效上限：

```text
min(
  ActiveRiskPolicy,
  LaunchStageRiskCap
)
```

并且：

```text
positive PnL
≠ auto stage advance

no BUY_TRIGGER
≠ force test order

Launch Abort
≠ cancel all
≠ force sell
```

---

# 61. Recommended Repository Documentation Layout

将这些正式规格纳入仓库时，推荐：

```text
docs/
├── specs/
│   ├── QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md
│   ├── QSP-00-开发总基线-v1.0.md
│   ├── ...
│   └── QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md
└── implementation/
    ├── MILESTONE-PLAN.md
    ├── WORK-QUEUE.md
    ├── WORK-UNIT-LOG.md
    ├── RISK-REGISTER.md
    └── KNOWN-DEVIATIONS.md
```

如果当前 repo 已存在另一正式路径：

```text
do not move files just to match this suggestion
```

先保持现有路径一致性。

---

# 62. Stale Conversation Artifacts Must Not Enter The Repo

当前那 3 份早期 `v1.1` 只存在于对话历史中。

推荐：

```text
do not copy them into docs/specs
do not include them in Codex default search path
do not treat them as a newer formal revision
```

当前目录保留旧版本与本次候选文件；现行仍由 INDEX v1.2 选择 05B/05D/05F v1.1、15G v1.2。只有 §3 门禁完成后，本候选 INDEX v1.3 才选择 05B/05D v1.1、05F v1.2、15G v1.3；其余正式规格继续 v1.0。

---

# 63. Future Formal Revision Rule

未来如果真正发布受控的新版本，例如：

```text
v1.0 → v1.1
v1.1 → v1.2
```

则：

```text
retain preceding versions for history
mark the new version canonical within its revision scope after the review/merge/CI gate
update this INDEX
```

本次受控候选修订仅限 Issue #44 明列的 05F、15G 及本 INDEX；不使任何早期对话草稿获得权威，也不改写 Issue #36/#38 已验收的金融/平均价政策。A/B/C/D 已获 Issue #44 Human Direction 批准；PR #45 尚须 Human Re-Review、人工合并和准确 main CI。B02 另需独立实施授权，缺可验证估费 issuer 时按正式候选规则非 READY，不能把缺源说成仍待决定的数值政策。

---

# 64. Codex Start-of-Session Procedure

每次新 Codex session：

```text
1. Read QSP-INDEX
2. Read AGENTS.md
3. Read PROJECT_STATUS.md
4. Read WORK-QUEUE.md
5. Identify exactly one active Batch
6. Read QSP-15B
7. Read current Milestone Execution Spec
8. Read only source specs listed for this Batch
9. Inspect repository
10. Verify entry conditions
11. Implement
```

---

# 65. Do Not Load The Entire Specification Set Every Time

错误：

```text
“Read all QSP specifications and implement the next thing.”
```

正确：

```text
“Execute M4-W02-B01 according to QSP-15G and QSP-15B.
Read QSP-05A/QSP-05C sections relevant to capital reservation.
Inspect current repository first.”
```

---

# 66. Repository Inspection Comes Before Coding

Codex必须先看：

```text
existing packages
existing migrations
generated jOOQ
existing tests
current public APIs
existing working-tree changes
```

不得假设 repository 仍为空。

---

# 67. Protect Existing Human Changes

默认禁止：

```text
git reset --hard
git clean -fd
mass rewrite
```

除非明确要求。

---

# 68. Generated Code Rule

jOOQ 等 generated code：

```text
regenerate from source
```

不：

```text
hand edit generated Java
```

---

# 69. Migration Rule

Schema change：

```text
Flyway migration
→ migration tests
→ jOOQ regenerate
→ repository changes
```

禁止：

```text
rewrite an already-applied/shared migration
schema reset instead of migration
```

---

# 70. Test Rule

失败必须分类：

```text
REGRESSION_CAUSED_BY_BATCH
PRE_EXISTING_FAILURE
ENVIRONMENT_FAILURE
FLAKY_TEST
SPEC_CONFLICT
TEST_DEFECT
UNKNOWN
```

禁止：

```text
retry until green
disable failing test
weaken assertion
```

---

# 71. Verification Levels

```text
L1 Targeted
L2 Scope
L3 Milestone Regression
```

Milestone exit：

```text
full required verification
```

---

# 72. Financial Batch Rule

涉及：

```text
money
fee
capital
PnL
reservation
risk amount
```

必须明确：

```text
BigDecimal
asset
scale/rounding point
formula
partial state
idempotency
concurrency
conservation invariant
```

---

# 73. External Gateway Batch Rule

涉及：

```text
Binance
OIDC
AI model
other external system
```

必须明确：

```text
request identity
timeout
retry class
UNKNOWN behavior
reconciliation
rate limit
clock
security
audit
observability
```

---

# 74. Frontend Mutation Batch Rule

必须明确：

```text
backend contract
permission
Idempotency-Key
expectedRevision
UNKNOWN_OUTCOME
conflict
authoritative verification
```

不得：

```text
generic POST retry
optimistic authoritative success
```

---

# 75. AI Batch Rule

必须：

```text
typed inputs
typed outputs
FakeModel
tool policy
budget
permission
production hard ceiling
```

---

# 76. Acceptance Batch Rule

必须：

```text
requirement
scenario boundary
fixture boundary
exact candidate
assertion
evidence
applicability
freshness
```

---

# 77. Live Batch Rule

任何权限增加：

```text
Human
typed command
Idempotency-Key
expectedRevision
exact hash binding
audit
fresh safety evidence
```

---

# 78. Work Queue Is The Operational Entry Point

开发开始后，不要通过文档编号猜“现在该做什么”。

以：

```text
docs/implementation/WORK-QUEUE.md
```

确定 active Batch。

---

# 79. PROJECT_STATUS Is Current State, Not Specification

`PROJECT_STATUS.md` 可以说：

```text
M4-W02-B01 in progress
```

但不能说：

```text
we decided to ignore QSP-05A invariant
```

来覆盖 formal spec。

---

# 80. KNOWN-DEVIATIONS

任何无法严格实现但暂时接受的差异：

```text
must be explicit
```

记录：

```text
requirement
reason
impact
temporary behavior
owner
resolution milestone
```

---

# 81. No Hidden TODO

Q0 / R3 未完成项：

```text
cannot disappear into code comment TODO
```

必须进入：

```text
WORK-QUEUE
KNOWN-DEVIATIONS
RISK-REGISTER
or BLOCKER
```

---

# 82. Current End-State Of Documentation

现在 QSP 已具备：

```text
Overall Architecture
Domain Specs
Trading Specs
Research Specs
Live Specs
AI Specs
Production Governance
System Acceptance
Operator Console
Implementation Sequence
Codex Execution Protocol
M0–M16 Execution Specs
```

因此：

```text
major new design documents are no longer the default next step
```

后续工作应转向：

```text
implementation
test
review
revision only when evidence requires it
```

---

# 83. Do Not Keep Generating Specs By Default

从本 INDEX 完成以后：

如果没有出现：

```text
new capability
real spec conflict
missing invariant
implementation-discovered architectural gap
formal revision need
```

不要继续：

```text
QSP-16A
QSP-16B
...
```

只是为了“文档更完整”。

---

# 84. When To Create A Versioned Revision

当前 Canonical 版本组合由 §3 精确声明；不得以较高版本号自动提升未列明文件。

未来只在：

```text
formal semantic correction
implementation-discovered necessary change
accepted architecture revision
production incident lesson requiring requirement change
```

时创建。

流程：

```text
identify affected document
→ create explicit next version for the affected Document ID
→ define revision scope
→ update INDEX
→ update affected requirement traceability
→ do not silently overwrite v1.0
```

---

# 85. INDEX Revision Policy

如果：

```text
a new spec is added
a canonical version changes
a filename changes
a milestone mapping changes
```

则：

```text
QSP-INDEX v1.3
```

INDEX v1.0/v1.1 留作历史，v1.2 在 Issue #44 候选审核期间仍现行；v1.3 的生效受独立 Human Review、人工合并及准确 main 双门 CI 约束。

---

# 86. Formal Documentation Freeze

本 INDEX 完成后建议状态：

```text
DESIGN BASELINE = FROZEN FOR IMPLEMENTATION
```

含义：

```text
not immutable forever
```

而是：

```text
no speculative expansion
changes require evidence/revision
```

---

# 87. Implementation Entry Point

真正开始编码时：

第一步不是：

```text
M16
```

而是：

```text
M0
```

除非 repository 已经存在相应实现并通过 entry audit。

---

# 88. Existing Repository Audit

如果已有部分代码：

在 M0 前先做：

```text
Repository State Audit
```

分类：

```text
ALREADY_SATISFIED
PARTIALLY_SATISFIED
NOT_IMPLEMENTED
CONFLICTING
UNKNOWN
```

然后仍按 M0→M16 顺序确认，而不是重新生成全部代码。

---

# 89. Milestone Skip Rule

允许：

```text
skip implementation work already demonstrably satisfied
```

不允许：

```text
skip acceptance evidence
```

必须有：

```text
tests / repository evidence
```

证明其已满足对应 Exit Criteria。

---

# 90. No Rewrite-From-Scratch Default

若已有代码：

```text
adapt minimal
```

不要：

```text
delete everything
→ regenerate architecture
```

---

# 91. Suggested First Codex Command

当正式开始实现 QSP 时，可使用：

```text
Start QSP implementation at M0.

Read:
- QSP-INDEX-开发文档索引与Codex实施导航-v1.0.md
- QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md
- QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md
- QSP-00-开发总基线-v1.0.md
- QSP-01-后端架构与Spring-Modulith-v1.0.md
- QSP-02-前端架构-v1.0.md
- AGENTS.md
- PROJECT_STATUS.md

First inspect the repository and classify M0-W01-B01 entry conditions.
Do not implement later batches.
Do not rewrite existing user work.
Return a bounded plan before modifying files.
```

---

# 92. Suggested Ongoing Codex Command

后续：

```text
Continue only the next READY batch from WORK-QUEUE.md.

Use:
- QSP-INDEX
- QSP-15B
- the current milestone QSP-15 execution spec
- only the source specs referenced by that batch
- AGENTS.md
- PROJECT_STATUS.md
- WORK-QUEUE.md
- KNOWN-DEVIATIONS.md if relevant

Inspect repository state first.
Implement only that batch.
Run required L1/L2 verification.
Run L3 if the batch changes shared/core/public/migration/financial/runtime/Live behavior.
Update tracking files.
Mark only READY_FOR_REVIEW.
```

---

# 93. Recommended Human Review Loop

```text
Codex Batch
→ READY_FOR_REVIEW
→ Human review
→ tests/evidence
→ ACCEPT batch/work unit
→ next Batch
```

Milestone：

```text
all Work Units accepted
→ Milestone Exit review
→ ACCEPTED
→ next Milestone
```

---

# 94. Do Not Ask Codex To Self-Accept

错误：

```text
If tests pass, mark M10 accepted.
```

正确：

```text
If all required checks pass, mark M10 READY_FOR_REVIEW.
```

---

# 95. Documentation Roles At A Glance

```text
QSP-00–02
= project architecture baseline

QSP-03–11
= domain and product capability semantics

QSP-12
= production governance semantics

QSP-13
= system acceptance / RC evidence semantics

QSP-14
= operator console / frontend semantics

QSP-15A
= milestone plan

QSP-15B
= Codex execution protocol

QSP-15C–15S
= executable milestone plans

QSP-INDEX
= navigation / context selection
```

---

# 96. Canonical Source Of Truth Hierarchy

正确理解：

```text
Formal semantic truth
= current-version QSP specifications

Current implementation truth
= repository code + DB migrations + tests + tracking state

Release truth
= exact artifact / BuildIdentity / evidence

Production truth
= authoritative runtime state + PostgreSQL + exchange facts
```

这几层不能互相混淆。

---

# 97. What This INDEX Does Not Do

本文件不：

```text
change trading rules
change PnL formulas
change module boundaries
add a risk rule
approve AI authority
approve Live
approve a release
approve a candidate
mark any Milestone accepted
```

---

# 98. Documentation Completion Statement

在本 INDEX 创建后，QSP V1 设计与实施规划文档体系可以视为：

```text
DOCUMENTATION BASELINE COMPLETE
```

具体含义：

```text
99 current canonical documents including this INDEX
M0–M16 covered
no planned missing major design area
implementation can begin
```

不是：

```text
software complete
```

---

# 99. Next Phase

从这里开始，默认下一阶段：

```text
Implementation
```

正式入口：

```text
M0-W01-B01
```

除非 repository audit 证明已完成。

---

# 100. Final Navigation Rule

对任何未来 QSP 实现问题，先问：

```text
Which Milestone?
Which Work Unit?
Which Batch?
Which exact source specs?
Which current repository state?
```

然后才编码。

永远不要：

```text
99 docs
→ one prompt
→ giant patch
```

应当：

```text
INDEX
→ active Batch
→ minimal source specs
→ inspect repo
→ minimal patch
→ tests
→ evidence
→ review
```

这就是 QSP 文档体系从“接近一百份规格”真正转化为可执行工程计划的最后一步。
