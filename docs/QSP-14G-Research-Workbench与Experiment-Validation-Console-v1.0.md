# QSP-14G Research Workbench 与 Experiment Validation Console v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Research Workbench / Backtest / Experiment / Walk-Forward / Shadow / Candidate Validation  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification

## 0. Prerequisites

依赖：

- `QSP-00-开发总基线-v1.0.md`
- `QSP-02-前端架构-v1.0.md`
- `QSP-04A` ～ `QSP-04E`
- `QSP-06A` ～ `QSP-06D`
- `QSP-07A` ～ `QSP-07B`
- `QSP-08A` ～ `QSP-08C`
- `QSP-09A` ～ `QSP-09B`
- `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
- `QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md`
- `QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md`
- `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`
- `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
- `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
- `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
- `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
- `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
- `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
- `QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md`
- `QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md`

---

# 1. Objective

Research 区域负责把：

```text
Strategy hypothesis
→ StrategyVersion
→ Historical evidence
→ Experiment evidence
→ Walk-Forward OOS evidence
→ Shadow evidence
→ Candidate Validation
→ Promotion Evidence
```

连接起来。

Research Console 不是“收益排行榜”。必须回答：

```text
这个结果用了哪个StrategyVersion？
用了哪个HistoricalDataset？
Dataset是否冻结？
RuntimeRevision是什么？
Simulator假设是什么？
回测是否可重放？
Experiment候选之间是否真的可比？
Walk-Forward的IS和OOS是否分离？
是否存在负收益OOS window？
Shadow运行多久、样本够不够？
Candidate Validation到底完成到哪一阶段？
为什么全部PASS以后仍然不能自动Promotion？
```

正式研究链：

```text
HistoricalDataset
→ ReplayClock
→ Backtest
→ Experiment
→ Walk-Forward
→ Shadow
→ CandidateValidation
→ PromotionEvidence
```

核心原则：

> Research Workbench 生成和解释证据；它不产生 Production authority。

---

# 2. Fundamental Separation

必须永久成立：

```text
Research Result ≠ Production Decision
Backtest SUCCEEDED ≠ Evaluator PASS
Backtest PASS ≠ Robust Strategy
Backtest Profit ≠ Robustness
Backtest ≠ Walk-Forward
Walk-Forward ≠ Shadow
Shadow ≠ Live Trading
Historical Dataset ≠ Live Market
DatasetVersion ≠ StrategyVersion
StrategyVersion ≠ RuntimeRevision
Experiment ≠ Promotion
ExperimentCandidate ≠ StrategyVersion
ParameterSet ≠ StrategyVersion Until Materialized
Highest Return ≠ Best Strategy
Metric Sort ≠ Promotion Ranking
Average OOS Return ≠ Robustness
Counterfactual Replay ≠ Causal Proof
Validation PASS ≠ Promotion Approval
Validation PASS ≠ Champion
PromotionEvidence ≠ Promotion Authority
Shadow PASS ≠ Live Enabled
Research Queue ≠ LIVE_CRITICAL Queue
Deterministic Replay ≠ Future-Leakage-Free By Definition
Same Metrics ≠ Same Decision Sequence
Incomplete ≠ FAIL
Incomplete ≠ PASS
INDETERMINATE ≠ FAIL
CANCELLED ≠ FAILED
```

---

# 3. Non-Negotiable Invariants

必须成立：

```text
every formal research result
must bind exact StrategyVersion

every Backtest
must bind exact HistoricalDataset

every Backtest
must bind exact RuntimeRevision

every Backtest
must bind exact simulator version/config

every Walk-Forward
must bind exact WindowPlan

every Shadow
must bind exact candidate StrategyVersion

every validation stage
must preserve exact evidence refs

frontend
must not recompute authoritative research metrics

frontend
must not recompute robustness classification

frontend
must not infer Validation PASS

frontend
must not select Promotion winner

frontend
must not label highest-return candidate as "Best"

frontend
must not silently compare incompatible Dataset/Runtime/Simulator results

frontend
must not hide failed or negative OOS windows

frontend
must not mutate completed research results

frontend
must not mutate frozen HistoricalDataset

research execution
must run through bounded durable RESEARCH jobs

research execution
must not consume LIVE_CRITICAL authority

Backtest / Shadow
must never use Live ExecutionGateway

validation completion
must not switch Champion

validation completion
must not enable Live

validation completion
must not arm ProductionSideEffectGuard

page load
must be read-only

all financial values
must preserve DecimalString

all timestamps
must preserve UTC Instant
```

---

# 4. Scope

本规格定义：

```text
Backtest List / Detail
Backtest Run Creation
HistoricalDataset Provenance
Replay Determinism
Backtest Metrics
Experiment List / Detail
Parameter Space
Experiment Candidates
Candidate Comparison
Candidate Materialization
Walk-Forward List / Detail
WindowPlan
IS / OOS
OOS Aggregation
Robustness Evaluation
Shadow List / Detail
Shadow Metrics / Sample Sufficiency
Candidate Validation Chain
Research Run Lifecycle
Research Job Integration
Cancellation / Re-run
Research Comparison Compatibility
Permissions
REST / SSE
Frontend Structure
Tests
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
browser-side StrategyRuntime
browser-side backtest engine
Jupyter replacement
arbitrary Python execution
arbitrary shell
raw SQL research console
runtime code upload
AutoML leaderboard
automatic Promotion
automatic Champion switch
automatic Live enable
browser causal-inference engine
distributed compute cluster UI
```

---

# 6. Routes

正式：

```text
/research/backtests
/research/backtests/:backtestRunId
/research/experiments
/research/experiments/:experimentId
/research/walk-forward
/research/walk-forward/:walkForwardRunId
/research/shadow
/research/shadow/:shadowRunId
/research/evolution
```

Route names：

```text
research.backtests
research.backtestDetail
research.experiments
research.experimentDetail
research.walkForward
research.walkForwardDetail
research.shadow
research.shadowDetail
research.evolution
```

---

# 7. Permissions

复用 canonical `PermissionCode`：

```text
BACKTEST_READ
BACKTEST_RUN
EXPERIMENT_READ
EXPERIMENT_RUN
WALK_FORWARD_READ
WALK_FORWARD_RUN
SHADOW_READ
SHADOW_RUN
RESEARCH_VALIDATION_READ
```

如实际命名不同，以 12A canonical catalog 为准。

研究权限绝不隐含：

```text
PROMOTION_APPROVE
PROMOTION_EXECUTE
LIVE_ENABLE
```

---

# 8. Research Run Common Model

所有长任务共享：

```text
ResearchRunSummary
├── runId
├── runType
├── state
├── strategyVersionId
├── createdAt
├── createdBy
├── startedAt nullable
├── completedAt nullable
├── jobRef
├── failureReason nullable
├── revision
└── runHash
```

RunType：

```text
BACKTEST
EXPERIMENT
WALK_FORWARD
SHADOW
CANDIDATE_VALIDATION
```

统一状态至少：

```text
QUEUED
RUNNING
SUCCEEDED
FAILED
CANCEL_REQUESTED
CANCELLED
INDETERMINATE
```

若具体领域已有更细 enum，UI 做明确映射，不覆盖原始状态。

---

# 9. Run State ≠ Evaluation Result

必须分离：

```text
Run State:
SUCCEEDED

Evaluator Result:
PASS / FAIL / INDETERMINATE
```

`SUCCEEDED` 仅表示任务完成，不表示策略表现通过。

---

# 10. Background Job

所有长研究任务：

```text
typed Research command
→ durable BackgroundJob
→ queue = RESEARCH
→ bounded worker
→ immutable run result
```

禁止：

```text
HTTP request holds connection until backtest finished
```

---

# 11. Research Queue Isolation

必须满足：

```text
Research
↛ LIVE_CRITICAL worker starvation
```

12J capacity pressure：

```text
HIGH / CRITICAL
→ may throttle or pause new Research
```

UI显示：

```text
Research admission temporarily restricted by capacity protection
```

而不是：

```text
Strategy failed
```

---

# 12. Backtest List

`/research/backtests`

列至少：

```text
Run ID
Strategy
StrategyVersion
Dataset
RuntimeRevision
SimulatorVersion
Run State
Evaluator Result
Net Return
Max Drawdown
Trade Count
Determinism
Created At
Completed At
```

禁止添加：

```text
Best
Winner
Production Ready
```

---

# 13. Backtest Run Request

```text
BacktestRunRequest
├── strategyVersionId
├── historicalDatasetId
├── simulatorConfigRef
├── evaluatorPolicyRef
└── runLabel nullable
```

必须选择：

```text
exact frozen HistoricalDataset
```

禁止：

```text
dataset = latest
```

作为正式验证输入。

---

# 14. HistoricalDataset Selector

至少展示：

```text
datasetId
symbol
interval
startTime
endTime
revision
datasetHash
barCount
qualityState
source
createdAt
```

Dataset quality：

```text
VALID
INVALID
INDETERMINATE
```

按 06A 正式模型适配。

INVALID / INDETERMINATE：

不能成为 formal validation evidence。

---

# 15. Dataset Immutability

正式 Backtest 输入必须：

```text
frozen
hash-addressable
replayable
```

UI不得提供：

```text
Edit Historical Dataset
```

---

# 16. Runtime Binding

Backtest必须记录：

```text
StrategyVersion
ConfigHash
RuntimeRevision
```

禁止：

```text
Run historical V1 with whichever runtime happens to be newest
```

除非未来有明确 compatibility/migration 流程。

---

# 17. Simulator Provenance

Backtest详情必须显示：

```text
simulatorVersion
simulatorConfigHash
fillModel
feeModel
slippageModel if supported
latencyModel if supported
```

并显著说明：

```text
Simulation ≠ Exchange Reality
```

---

# 18. Backtest Creation

提交：

```text
POST typed command
+ Idempotency-Key
```

返回：

```text
202 / run identity
```

不得同步计算完整 Backtest。

---

# 19. Backtest Detail

`/research/backtests/:backtestRunId`

Sections：

```text
Run Identity
StrategyVersion
Dataset Provenance
Runtime Provenance
Simulator Assumptions
Run State
Evaluator Result
Determinism Evidence
Key Metrics
Equity Curve
Drawdown
Trades
Decisions
Data Quality
Artifacts
Audit
```

---

# 20. Backtest Provenance

至少：

```text
strategyVersionId
configHash
runtimeRevision
datasetId
datasetRevision
datasetHash
simulatorVersion
simulatorConfigHash
evaluatorVersion
evaluatorPolicyHash
```

缺少关键 provenance：

```text
formal evidence = INDETERMINATE
```

---

# 21. Determinism Evidence

至少：

```text
decisionSequenceHash
economicResultHash
datasetHash
runtimeRevision
simulatorVersion
verificationState
```

Verification state：

```text
VERIFIED
FAILED
NOT_VERIFIED
INDETERMINATE
```

---

# 22. Determinism Definition

UI帮助文本必须明确：

```text
same frozen inputs
+ same runtime revision
+ same simulator semantics
→ expected same decision/economic result
```

它不自动证明：

```text
no future leakage
no model bias
production profitability
```

---

# 23. Future Leakage

如 evaluator 有 leakage checks：

独立展示：

```text
PASS
FAIL
NOT_VERIFIED
INDETERMINATE
```

禁止把 `Determinism VERIFIED` 渲染成 `Leakage PASS`。

---

# 24. Backtest Metrics

以 06D 正式 metrics 为准，至少支持：

```text
Net Return
Realized PnL
Max Drawdown
Win Rate
Profit Factor
Trade Count
Average Holding Duration
Capital Utilization
Exposure
```

Frontend：

```text
format only
```

不得重新计算 authoritative metrics。

---

# 25. Metric Context

每个重要 metric 应显示：

```text
metricCode
value
unit
sampleSize where relevant
evaluatorVersion
```

例如：

```text
Win Rate = 100%
Trade Count = 1
```

必须能同时看到，避免脱离样本解释。

---

# 26. Equity / Drawdown

曲线来自 backend read model / artifact。

禁止：

```text
frontend reconstruct ledger from trade list
```

---

# 27. Backtest Execution Markers

所有：

```text
Order
Fill
Position
```

必须明确：

```text
SIMULATED / BACKTEST
```

不能与 production Trading entities 混淆。

---

# 28. Market Workbench Link

Backtest详情：

```text
View on Market Workbench
```

跳：

```text
/market/klines?context=BACKTEST_RUN&runId=<id>
```

---

# 29. Experiment

`/research/experiments`

目的：

```text
bounded typed Parameter Space research
```

不是：

```text
production optimizer
```

---

# 30. Experiment Model

```text
ExperimentView
├── experimentId
├── baseStrategyVersionId
├── historicalDatasetId
├── parameterSpace
├── state
├── estimatedCandidateCount
├── candidateCount
├── completedCount
├── failedCount
├── indeterminateCount
├── evaluatorPolicyRef
├── createdAt
├── completedAt nullable
└── experimentHash
```

---

# 31. Parameter Space

必须 typed：

```text
INTEGER
DECIMAL
BOOLEAN
ENUM
```

每项：

```text
parameterKey
type
domain/range
step/enumeration
constraints
```

禁止：

```text
arbitrary JSON Patch
arbitrary expression
class name
script
```

---

# 32. Candidate Count

由 backend：

```text
validate
estimate
bound
```

Frontend不得自行生成巨大 Cartesian product。

---

# 33. Experiment Candidate

```text
ExperimentCandidateResult
├── candidateId
├── parameterSet
├── runRef
├── runState
├── evaluationResult
├── metrics
├── failureReason nullable
└── candidateHash
```

---

# 34. Candidate List

允许：

```text
sort by Net Return
sort by Drawdown
sort by Profit Factor
filter PASS/FAIL
```

但 UI 必须写：

```text
Sorted by Net Return
```

不得写：

```text
Winner
Best Candidate
Recommended Strategy
```

---

# 35. Failed Candidates

默认不能静默隐藏。

汇总至少：

```text
Total
Completed
Failed
Indeterminate
Cancelled
```

---

# 36. Candidate Comparison

建议同时比较：

```text
2–5
```

维度：

```text
Parameter Set
Evaluator Result
Net Return
Max Drawdown
Profit Factor
Trade Count
Capital Utilization
Determinism
```

比较是事实展示，不产生 ranking authority。

---

# 37. Materialization

如 07B 支持：

```text
ExperimentCandidate
→ typed materialization
→ new DRAFT StrategyVersion
```

必须成立：

```text
Materialize
≠ Freeze Candidate
≠ Promotion
≠ Champion
```

---

# 38. Materialization Provenance

新 DRAFT 记录：

```text
experimentId
candidateId
parameterSetHash
sourceStrategyVersionId
```

不继承：

```text
Promotion approval
Champion status
```

---

# 39. Experiment Detail

Tabs：

```text
Overview
Parameter Space
Candidates
Compare
Failures
Materializations
Audit
```

---

# 40. Distribution Charts

可展示：

```text
Return distribution
Drawdown distribution
Trade count distribution
```

但：

```text
descriptive only
```

不能由前端推断 robustness。

---

# 41. Walk-Forward

`/research/walk-forward`

目的：

```text
temporal out-of-sample evaluation
```

---

# 42. WalkForwardRun

```text
WalkForwardRunView
├── walkForwardRunId
├── strategyVersionId
├── historicalDatasetId
├── windowPlan
├── state
├── totalWindows
├── completedWindows
├── oosAggregationState
├── robustnessResult
├── createdAt
└── completedAt nullable
```

---

# 43. WindowPlan

必须完整展示：

```text
IS range
selection/training phase
OOS range
step
window count
overlap semantics
```

以 08A 正式模型为准。

---

# 44. IS / OOS

必须视觉与语义严格分离：

```text
IN_SAMPLE
OUT_OF_SAMPLE
```

禁止把 OOS 结果混回 IS summary。

---

# 45. Window Result

```text
WalkForwardWindowView
├── windowId
├── inSampleRange
├── outOfSampleRange
├── selectedConfigRef
├── inSampleResult
├── outOfSampleResult
├── state
└── reasonCodes
```

---

# 46. OOS Must Be First-Class

所有 OOS windows：

```text
must remain visible
```

即使某些：

```text
negative
failed
indeterminate
```

---

# 47. OOS Aggregate

展示：

```text
aggregate metrics
dispersion
window count
negative window count
failed window count
lowest measured window
highest measured window
```

“highest/lowest”只是事实 extrema，不是 Strategy winner。

---

# 48. Robustness

来自 08C backend evaluator：

```text
PASS
FAIL
INDETERMINATE
```

Frontend不得重新计算。

---

# 49. Robustness Evidence

至少展示：

```text
OOS coverage
window count
dispersion
drawdown stability
performance consistency
reason codes
```

按正式 evaluator。

---

# 50. Walk-Forward Detail

Tabs：

```text
Overview
Window Plan
Windows
IS/OOS
OOS Aggregate
Robustness
Artifacts
Audit
```

---

# 51. Leakage / Invalid Plan

如 backend判定：

```text
leakage risk
invalid window plan
```

显著显示并阻止 formal PASS。

---

# 52. Shadow

`/research/shadow`

目的：

```text
evaluate candidate under real-time market conditions
without production order authority
```

---

# 53. Shadow Boundary

页面必须永久显示：

```text
SHADOW
NO PRODUCTION ORDER AUTHORITY
```

---

# 54. Shadow ≠ Live Trading

Shadow输出不得出现在 production Order/Fill 列表中，除非正式模型仅以明确的 simulated entity 表达。

---

# 55. ShadowRun

```text
ShadowRunView
├── shadowRunId
├── candidateStrategyVersionId
├── baselineChampionVersionId nullable
├── state
├── startedAt
├── endedAt nullable
├── sampleDuration
├── decisionCount
├── simulatedTradeCount
├── metrics
├── sampleSufficiency
├── promotionEvidenceState
└── shadowHash
```

---

# 56. Shadow Detail

Tabs：

```text
Overview
Candidate
Baseline
Signals / Decisions
Simulated Execution
Metrics
Discrepancies
Evidence
Timeline
Audit
```

---

# 57. Sample Sufficiency

必须来自 backend：

```text
SUFFICIENT
INSUFFICIENT
INDETERMINATE
```

Frontend不得：

```text
duration > 7 days → sufficient
```

自行判断。

---

# 58. Shadow Metrics

显示：

```text
duration
sample count
decision count
simulated trade count
economic metrics
candidate-vs-baseline differences
```

所有结果必须标：

```text
Shadow / simulated
```

---

# 59. Shadow Completion

必须保持：

```text
COMPLETED
≠ Promotion Evidence READY
```

---

# 60. Candidate Validation

正式链：

```text
Backtest
→ Walk-Forward
→ Shadow
→ Promotion Evidence
```

---

# 61. CandidateValidationView

```text
CandidateValidationView
├── candidateStrategyVersionId
├── overallState
├── backtestStage
├── walkForwardStage
├── shadowStage
├── evidenceCompleteness
├── promotionEvidenceState
├── startedAt
├── completedAt nullable
└── validationHash
```

---

# 62. Stage State

统一：

```text
NOT_RUN
RUNNING
PASS
FAIL
INDETERMINATE
```

---

# 63. Evidence Completeness

```text
COMPLETE
INCOMPLETE
INDETERMINATE
```

---

# 64. Overall Result

由 backend authority 计算。

禁止：

```text
frontend: all visible cards green => PASS
```

---

# 65. Missing Required Stage

必须：

```text
INCOMPLETE / NOT_RUN
```

不能当 PASS。

---

# 66. Validation PASS

仅表示：

```text
candidate validation chain satisfied current validation policy
```

绝不意味着：

```text
Promotion Approved
Champion Switched
Live Enabled
Guard Armed
```

---

# 67. Validation Chain UI

使用：

```text
CandidateValidationChain
```

类似 stepper：

```text
Backtest
↓
Walk-Forward
↓
Shadow
↓
Promotion Evidence
```

点击步骤：

```text
navigate only
```

不能改变 stage state。

---

# 68. Promotion Link

只提供：

```text
View / Create Promotion Request
```

并且仅在 backend capability允许。

禁止：

```text
Promote Now
Make Champion
```

---

# 69. Cross-Run Compatibility

Research compare必须建立：

```text
ResearchComparisonCompatibility
├── datasetCompatibility
├── runtimeCompatibility
├── simulatorCompatibility
├── evaluatorCompatibility
├── windowPlanCompatibility
├── marketPeriodCompatibility
├── overallCompatibility
└── reasonCodes
```

---

# 70. Compatibility States

```text
COMPATIBLE
PARTIALLY_COMPATIBLE
INCOMPATIBLE
UNKNOWN
```

---

# 71. Backend Authority

Compatibility 由 backend判断。

---

# 72. Incompatible Results

仍可并列查看，但必须显示：

```text
Results are not directly comparable.
```

且不得计算：

```text
formal metric delta
improvement percentage
winner
```

---

# 73. Dataset Difference

显著：

```text
Dataset differs
```

---

# 74. Runtime Difference

显著：

```text
RuntimeRevision differs
```

---

# 75. Simulator Difference

显著。

---

# 76. Evaluator Difference

显著。

---

# 77. Shadow Different Market Period

显著。

---

# 78. Research Capabilities

建议：

```text
ResearchRunCapabilities
├── canCancel
├── canRerun
├── canMaterializeCandidate
├── canCreatePromotionRequest
├── blockers
├── revision
├── capabilityAsOf
└── capabilityHash
```

---

# 79. Capability Is Backend Authority

不能只依据 PermissionCode。

---

# 80. Cancellation

动作：

```text
Request Cancellation
```

不是：

```text
Kill
```

---

# 81. CANCEL_REQUESTED

必须与：

```text
CANCELLED
```

区分。

---

# 82. Rerun

失败/完成 run 的重新执行：

```text
creates a new run
```

记录：

```text
sourceRunId
```

禁止覆盖旧 run。

---

# 83. Completed Run Immutability

完成后：

```text
inputs
metrics
results
hashes
```

不可修改。

---

# 84. Run Label

非语义 metadata 可按正式 contract 修改，但不得改变 run hash/evidence语义。

---

# 85. Research Job View

显示：

```text
jobId
queue
state
attempt
claimedAt
startedAt
completedAt
failureReason
```

---

# 86. Attempt ≠ Run

一个 ResearchRun 可以有多个内部 job attempts。

---

# 87. Queue Delay

```text
QUEUED
```

不是 Strategy failure。

---

# 88. Capacity Protection

如果 Research 因 12J capacity pressure 被阻止：

显示：

```text
ADMISSION_BLOCKED_BY_CAPACITY
```

或正式 reason。

不是：

```text
Evaluator FAIL
```

---

# 89. Research Failure Categories

至少支持显示：

```text
INPUT_INVALID
DATASET_INVALID
RUNTIME_ERROR
SIMULATOR_ERROR
RESOURCE_LIMIT
INFRASTRUCTURE
CANCELLED
INDETERMINATE
```

按正式 reason codes。

---

# 90. API — Backtest

建议：

```http
GET  /api/v1/research/backtests
GET  /api/v1/research/backtests/{backtestRunId}
GET  /api/v1/research/backtests/{backtestRunId}/metrics
GET  /api/v1/research/backtests/{backtestRunId}/timeseries
GET  /api/v1/research/backtests/{backtestRunId}/trades
GET  /api/v1/research/backtests/{backtestRunId}/decisions
POST /api/v1/research/backtests
POST /api/v1/research/backtests/{backtestRunId}/cancellation-requests
```

---

# 91. API — Experiment

```http
GET  /api/v1/research/experiments
GET  /api/v1/research/experiments/{experimentId}
GET  /api/v1/research/experiments/{experimentId}/candidates
POST /api/v1/research/experiments
POST /api/v1/research/experiments/{experimentId}/cancellation-requests
```

Materialization 如正式支持：

```http
POST /api/v1/research/experiments/{experimentId}/candidates/{candidateId}/materializations
```

---

# 92. API — Walk-Forward

```http
GET  /api/v1/research/walk-forward
GET  /api/v1/research/walk-forward/{walkForwardRunId}
GET  /api/v1/research/walk-forward/{walkForwardRunId}/windows
GET  /api/v1/research/walk-forward/{walkForwardRunId}/oos-aggregate
POST /api/v1/research/walk-forward
POST /api/v1/research/walk-forward/{walkForwardRunId}/cancellation-requests
```

---

# 93. API — Shadow

```http
GET  /api/v1/research/shadow
GET  /api/v1/research/shadow/{shadowRunId}
GET  /api/v1/research/shadow/{shadowRunId}/metrics
GET  /api/v1/research/shadow/{shadowRunId}/evidence
POST /api/v1/research/shadow
POST /api/v1/research/shadow/{shadowRunId}/cancellation-requests
```

---

# 94. API — Validation

```http
GET /api/v1/research/candidate-validations
GET /api/v1/research/candidate-validations/{strategyVersionId}
```

这里不提供：

```text
Promotion approval
Champion switch
Live enable
```

---

# 95. No Generic Result PATCH

禁止：

```http
PATCH /api/v1/research/backtests/{id}
{ "result": "PASS" }
```

---

# 96. POST Idempotency

所有 run create/cancel/materialize：

```text
Idempotency-Key
```

---

# 97. Same Key / Same Request

```text
same logical result
```

---

# 98. Same Key / Different Request

```text
409
```

---

# 99. Unknown Mutation Outcome

例如 create run timeout：

```text
do not submit a new run blindly
```

查询：

```text
request/run authoritative status
```

---

# 100. Page Load Is Read-Only

所有 Research detail GET：

```text
must not create jobs
must not invoke StrategyRuntime
must not call Live Exchange
must not trigger Promotion
```

---

# 101. Execution Gateway Boundary

Backtest：

```text
BacktestExecutionSimulator
```

Shadow：

```text
Shadow/Paper-safe execution
```

禁止：

```text
Live Binance execution
```

---

# 102. SSE

复用 versioned envelope。

可能事件：

```text
BacktestRunChanged
ExperimentChanged
ExperimentCandidateChanged
WalkForwardRunChanged
WalkForwardPhaseChanged
ShadowRunChanged
CandidateValidationChanged
ResearchJobChanged
```

以现有正式 event 为准。

---

# 103. SSE Handling

默认：

```text
event
→ invalidate relevant query
→ bounded refetch
```

---

# 104. Progress

只有 backend知道 total 时显示：

```text
completed / total
```

total未知：

```text
indeterminate progress
```

禁止假造百分比。

---

# 105. Duplicate / Out-of-Order

使用：

```text
revision
```

防止旧 event 覆盖新状态。

---

# 106. SSE Disconnect

显示：

```text
Realtime updates unavailable
```

并使用 bounded polling fallback。

---

# 107. RESYNC_REQUIRED

执行：

```text
REST authoritative reload
```

---

# 108. Offline

允许查看已加载的：

```text
STALE
```

结果。

禁止：

```text
create
cancel
rerun
materialize
```

---

# 109. Frontend Structure

建议：

```text
unm/src/pages/research/
├── BacktestsPage.vue
├── BacktestDetailPage.vue
├── ExperimentsPage.vue
├── ExperimentDetailPage.vue
├── WalkForwardPage.vue
├── WalkForwardDetailPage.vue
├── ShadowPage.vue
├── ShadowDetailPage.vue
├── EvolutionPage.vue
├── components/
│   ├── ResearchRunStateBadge.vue
│   ├── ResearchExecutionContextBadge.vue
│   ├── DatasetProvenancePanel.vue
│   ├── RuntimeProvenancePanel.vue
│   ├── BacktestMetricTable.vue
│   ├── BacktestEquityChart.vue
│   ├── BacktestDrawdownChart.vue
│   ├── ReplayDeterminismPanel.vue
│   ├── ParameterSpaceTable.vue
│   ├── ExperimentCandidateTable.vue
│   ├── CandidateComparePanel.vue
│   ├── ResearchComparisonCompatibilityBanner.vue
│   ├── WalkForwardWindowPlan.vue
│   ├── WalkForwardWindowTable.vue
│   ├── OosAggregatePanel.vue
│   ├── RobustnessPanel.vue
│   ├── ShadowEvidencePanel.vue
│   ├── CandidateValidationChain.vue
│   ├── ResearchJobPanel.vue
│   └── ResearchRelations.vue
├── research.api.ts
├── research.types.ts
├── research.adapters.ts
├── research.events.ts
└── research.spec.ts
```

---

# 110. No Giant Research Store

优先：

```text
query/composable per page
```

例如：

```text
useBacktestDetail()
useExperimentDetail()
useWalkForwardDetail()
useShadowDetail()
```

---

# 111. Charts

允许：

```text
Equity
Drawdown
Candidate distributions
IS/OOS windows
Shadow comparisons
```

必须同时有：

```text
text/table summary
```

图表不能是唯一 evidence。

---

# 112. Timeseries Boundedness

不得首次加载：

```text
multi-million point series
```

采用：

```text
backend display series
bounded range
safe downsampling
lazy tab loading
```

Downsampling：

```text
must not change authoritative metrics
```

---

# 113. Candidate Default UX

默认不隐藏：

```text
negative
failed
indeterminate
```

如果用户过滤：

页面必须明显显示：

```text
Filtered results
```

避免 cherry-pick 视觉误导。

---

# 114. Cross Links

所有 run：

```text
StrategyVersion
HistoricalDataset metadata
Market Workbench
Audit
Job
```

Candidate：

```text
Experiment
Materialized Draft
Validation
Promotion Request
```

Shadow：

```text
Candidate
Baseline Champion
Market Workbench
Promotion Evidence
```

---

# 115. No “Latest Evidence” Substitution

Promotion/Validation 页面引用：

```text
exact run IDs
```

而不是动态：

```text
latest Backtest
```

---

# 116. Evolution Page

`/research/evolution`

14G定义 validation-oriented 视图：

```text
Candidate StrategyVersion
Origin
Current Validation Stage
Backtest State
Walk-Forward State
Shadow State
Evidence Completeness
Research Program
Budget Usage
Promotion Request Ref
```

AI Research Orchestrator / Research Memory 的详细 UI 由后续规格继续定义。

---

# 117. No Candidate Ranking

Evolution 列表默认按：

```text
createdAt
stage
state
```

排序。

不默认按收益降序塑造“赢家”。

---

# 118. AI Research Boundary

AI / Automation 可：

```text
start bounded research
generate candidate evidence
materialize governed DRAFT
```

不能：

```text
approve Promotion
execute Promotion
switch Champion
enable Live
activate RiskPolicy
```

---

# 119. Actor Display

Research run detail显示：

```text
effectiveActor
initiatorActor
automation/researchProgram refs
```

遵 12A。

---

# 120. Audit

必须审计：

```text
run creation
run cancellation
candidate materialization
research program invocation
```

普通 read：

```text
no business audit noise
```

---

# 121. Security

Research forms禁止：

```text
shell
SQL
arbitrary URL
arbitrary class name
Java source
Python source
SecretMaterial
credential
```

Parameter input必须 typed。

---

# 122. Artifact Handling

大 artifact：

```text
metadata first
lazy access
```

至少显示：

```text
artifactId/ref
type
hash
size
retentionState
```

不把完整大文件塞进普通 JSON response。

---

# 123. Research Result Retention

遵 12F。

Promotion evidence关联后：

```text
retention level may upgrade
```

UI显示 lifecycle metadata，不自行删除。

---

# 124. Performance

Query operation IDs建议：

```text
research.backtests.list
research.backtests.detail
research.backtests.metrics
research.backtests.timeseries
research.experiments.list
research.experiments.detail
research.experiments.candidates
research.walk-forward.list
research.walk-forward.detail
research.walk-forward.windows
research.shadow.list
research.shadow.detail
research.validation.detail
```

---

# 125. Workload Classes

普通 metadata：

```text
OPERATIONAL
```

大 timeseries/artifact：

```text
RESEARCH
```

必须受 12J admission control。

---

# 126. PostgreSQL Index Expectations

至少覆盖：

```text
backtest(strategyVersionId,state,createdAt)
experiment(state,createdAt)
experiment_candidate(experimentId,state)
walk_forward(strategyVersionId,state)
shadow(candidateStrategyVersionId,state)
candidate_validation(candidateStrategyVersionId)
```

以正式 schema 为准。

---

# 127. Redis

仅：

```text
cache
```

不得成为：

```text
research result authority
validation result authority
```

---

# 128. Accessibility

必须：

```text
run state not color-only
PASS/FAIL not color-only
charts have table/text alternative
WindowPlan has textual ranges
progress has numeric text when known
comparison diff has explicit labels
```

---

# 129. Responsive

Desktop优先。

Narrow：

优先保留：

```text
Run State
StrategyVersion
Dataset
Evaluator Result
Key Metrics
Validation Stage
```

Mobile：

```text
read-only baseline
```

研究 run creation/cancellation可要求 desktop。

---

# 130. Backend Tests — Backtest

至少：

```text
exact StrategyVersion binding
exact Dataset binding
exact RuntimeRevision binding
exact simulator binding
SUCCEEDED vs evaluator PASS
FAILED run readable
CANCELLED run readable
determinism evidence
future leakage state
```

---

# 131. Determinism Test

相同冻结输入：

```text
same decisionSequenceHash
same economicResultHash
```

---

# 132. Compatibility Tests

分别验证：

```text
different Dataset
different RuntimeRevision
different simulator
different evaluator
```

不会被标 `COMPATIBLE`。

---

# 133. Backend Tests — Experiment

至少：

```text
typed ParameterSpace
candidate count bounded
candidate results
failed candidates retained
materialization creates DRAFT
no direct Candidate/Champion
```

---

# 134. Backend Tests — Walk-Forward

至少：

```text
WindowPlan
IS/OOS separation
all windows preserved
negative OOS
failed OOS
OOS aggregate
robustness PASS/FAIL/INDETERMINATE
```

---

# 135. Backend Tests — Shadow

至少：

```text
candidate exact identity
baseline exact identity
sample duration
sample count
sample sufficiency
metrics
no Live order
promotion evidence state
```

---

# 136. Backend Tests — Candidate Validation

至少：

```text
Backtest PASS
Walk-Forward PASS
Shadow PASS
overall PASS
missing stage
stage FAIL
stage INDETERMINATE
evidence incomplete
```

---

# 137. No Auto Promotion Test

完成 validation：

```text
Champion unchanged
Live unchanged
Guard unchanged
```

---

# 138. Queue Isolation Test

Research run：

```text
queue = RESEARCH
```

不能进入：

```text
LIVE_CRITICAL
```

---

# 139. GET Read-Only Tests

所有 research GET：

```text
no job enqueue
no StrategyRuntime execution
no Exchange call
no Promotion
```

---

# 140. No Live Gateway Test

Backtest/Shadow：

```text
Live ExecutionGateway invocation count = 0
```

---

# 141. Idempotency Tests

覆盖：

```text
run create
cancel
materialize
```

---

# 142. Permission Tests

覆盖：

```text
read
run
cancel
materialize
promotion boundary
AI actor boundary
```

---

# 143. PostgreSQL Testcontainers

覆盖：

```text
run filters
candidate cursor
window queries
shadow queries
validation refs
```

禁止 H2 作为 PostgreSQL语义替代。

---

# 144. Redis Loss Test

Redis不可用：

```text
formal research result correctness unchanged
```

---

# 145. Frontend Unit Tests — Backtest

覆盖：

```text
run state vs evaluator result
provenance
determinism
metrics
failed run
cancelled run
```

---

# 146. Frontend Unit Tests — Experiment

覆盖：

```text
ParameterSpace
candidate counts
metric sort wording
no winner badge
failed candidate visibility
materialize DRAFT
```

---

# 147. Frontend Unit Tests — Compatibility

覆盖：

```text
COMPATIBLE
PARTIALLY_COMPATIBLE
INCOMPATIBLE
UNKNOWN
dataset difference
runtime difference
simulator difference
```

---

# 148. Frontend Unit Tests — Walk-Forward

覆盖：

```text
IS/OOS separation
negative OOS
failed OOS
aggregate
robustness
INDETERMINATE
```

---

# 149. Frontend Unit Tests — Shadow

覆盖：

```text
SHADOW label
no production authority
duration
sample
insufficient sample
baseline/candidate
```

---

# 150. Frontend Unit Tests — Validation

覆盖：

```text
NOT_RUN
RUNNING
PASS
FAIL
INDETERMINATE
INCOMPLETE evidence
```

---

# 151. SSE Tests

覆盖：

```text
run progress
candidate progress
Walk-Forward phase
Shadow progress
Validation change
duplicate
out-of-order
disconnect
RESYNC_REQUIRED
```

---

# 152. Playwright Scenarios

必须至少登记：

```text
E2E-UI-RESEARCH-BACKTEST-001
E2E-UI-RESEARCH-BACKTEST-DETERMINISM-001
E2E-UI-RESEARCH-EXPERIMENT-001
E2E-UI-RESEARCH-EXPERIMENT-NO-WINNER-001
E2E-UI-RESEARCH-WALK-FORWARD-001
E2E-UI-RESEARCH-WALK-FORWARD-NEGATIVE-OOS-001
E2E-UI-RESEARCH-SHADOW-001
E2E-UI-RESEARCH-CANDIDATE-VALIDATION-001
E2E-UI-RESEARCH-NO-AUTO-PROMOTION-001
E2E-UI-RESEARCH-PERMISSION-001
E2E-UI-RESEARCH-SSE-RESYNC-001
```

---

# 153. E2E — Backtest

```text
select exact StrategyVersion
→ select frozen HistoricalDataset
→ create Backtest
→ RESEARCH job
→ complete
→ metrics + provenance
→ Market Workbench historical link
```

---

# 154. E2E — Determinism

```text
same frozen input
→ two runs
→ matching determinism hashes
→ VERIFIED
```

---

# 155. E2E — Experiment

```text
typed ParameterSpace
→ bounded candidate count
→ run
→ candidate results
→ compare
→ materialize one candidate
→ new StrategyVersion DRAFT
```

---

# 156. E2E — No Winner

```text
Candidate A highest return
→ sorted first
→ label says Sorted by Net Return
→ no Winner / Best Strategy
→ Champion unchanged
```

---

# 157. E2E — Walk-Forward

```text
WindowPlan
→ IS/OOS windows
→ OOS aggregate
→ robustness result
```

---

# 158. E2E — Negative OOS

```text
one negative OOS window
→ visible in table/chart
→ aggregate does not hide it
```

---

# 159. E2E — Shadow

```text
candidate enters Shadow
→ persistent SHADOW label
→ no production Order
→ duration/sample visible
→ evidence state updated
```

---

# 160. E2E — Candidate Validation

```text
Backtest
→ Walk-Forward
→ Shadow
→ validation result
→ exact evidence refs
```

---

# 161. E2E — No Auto Promotion

```text
all required validation stages PASS
→ Candidate remains Candidate
→ Champion unchanged
→ Guard unchanged
→ Live unchanged
```

---

# 162. E2E — Permission

```text
research read only
→ inspect runs
→ cannot run/cancel/materialize
→ direct API denied
```

---

# 163. E2E — SSE Resync

```text
run progresses while disconnected
→ reconnect
→ resync
→ exact latest counts/state
→ no duplicate candidate completion
```

---

# 164. Traceability Requirements

13C 至少新增：

```text
QSP-14G-REQ-001 every formal research result binds exact StrategyVersion, Dataset and RuntimeRevision
QSP-14G-REQ-002 Backtest completion remains distinct from evaluator PASS
QSP-14G-REQ-003 metric sorting must not be presented as winner or Promotion ranking
QSP-14G-REQ-004 Experiment Candidate materialization creates DRAFT StrategyVersion only
QSP-14G-REQ-005 Walk-Forward preserves IS/OOS separation
QSP-14G-REQ-006 negative/failed OOS windows remain visible
QSP-14G-REQ-007 Shadow remains non-production and cannot submit Live orders
QSP-14G-REQ-008 validation PASS cannot approve Promotion, switch Champion, arm Guard or enable Live
QSP-14G-REQ-009 frontend does not recompute authoritative metrics or robustness
QSP-14G-REQ-010 completed runs and frozen datasets remain immutable
QSP-14G-REQ-011 incompatible Dataset/Runtime/Simulator results are not shown as directly comparable
QSP-14G-REQ-012 research jobs remain isolated from LIVE_CRITICAL capacity
QSP-14G-REQ-013 page load/result view does not trigger research execution
QSP-14G-REQ-014 incomplete, cancelled, failed and indeterminate remain distinct
QSP-14G-REQ-015 AI/automation research cannot gain Promotion authority
```

Q0 建议：

```text
REQ-001
REQ-002
REQ-003
REQ-004
REQ-005
REQ-006
REQ-007
REQ-008
REQ-009
REQ-010
REQ-011
REQ-012
REQ-013
REQ-015
```

Q1：

```text
REQ-014
```

---

# 165. Required Documentation

Codex必须生成：

```text
docs/frontend/RESEARCH-WORKBENCH.md
docs/frontend/BACKTEST-RESULT-SEMANTICS.md
docs/frontend/EXPERIMENT-CANDIDATE-UX.md
docs/frontend/WALK-FORWARD-VALIDATION-UX.md
docs/frontend/SHADOW-VALIDATION-UX.md
docs/frontend/RESEARCH-COMPARISON-COMPATIBILITY.md
```

---

# 166. Implementation Tasks

## Task 1 — Backtest Read APIs
List/detail/metrics/timeseries/trades/decisions。

## Task 2 — Backtest Run Command
Typed、idempotent、RESEARCH queue。

## Task 3 — Dataset Provenance
Exact dataset/revision/hash/quality。

## Task 4 — Determinism Evidence
Decision/economic hashes + verification。

## Task 5 — Experiment
Typed ParameterSpace + Candidate results。

## Task 6 — Candidate Comparison
Compatibility-aware，不做 winner。

## Task 7 — Candidate Materialization
只生成 DRAFT。

## Task 8 — Walk-Forward
WindowPlan + IS/OOS + aggregate。

## Task 9 — Robustness
Backend evaluator authority。

## Task 10 — Shadow
Persistent non-production semantics。

## Task 11 — Candidate Validation
Backtest → WF → Shadow chain。

## Task 12 — Research Capabilities
Run/cancel/rerun/materialize/promotion-request。

## Task 13 — Job Integration
12H RESEARCH queue。

## Task 14 — Capacity Integration
12J admission / throttling。

## Task 15 — SSE
Revision-aware progress/refetch/resync。

## Task 16 — Cross Links
Strategy / Market / Promotion / AI / Audit。

## Task 17 — Permissions
Server + client filtering。

## Task 18 — Idempotency
12I-compatible POST behavior。

## Task 19 — Precision
DecimalString + UTC。

## Task 20 — Performance
Lazy tabs / bounded range / pagination。

## Task 21 — Accessibility
Tables/charts/progress/state。

## Task 22 — Tests
Backend + PostgreSQL + frontend + Playwright。

## Task 23 — Traceability
Register 14G requirements and E2E evidence.

## Task 24 — Documentation
Generate section 165 docs。

---

# 167. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- backtests:
- experiments:
- walk-forward:
- shadow:
- evolution:

Backtest:
- StrategyVersion:
- Dataset:
- RuntimeRevision:
- Simulator:
- run state:
- evaluator result:
- metrics:
- determinism:
- leakage evidence:
- Market Workbench link:

Experiment:
- base StrategyVersion:
- ParameterSpace:
- candidate count:
- failed candidates:
- sorting:
- comparison:
- no winner:
- materialization to DRAFT:

Walk-Forward:
- WindowPlan:
- IS:
- OOS:
- OOS aggregate:
- negative windows:
- robustness:

Shadow:
- candidate:
- baseline:
- persistent SHADOW label:
- duration:
- sample:
- sufficiency:
- no production order:
- evidence:

Candidate Validation:
- Backtest:
- Walk-Forward:
- Shadow:
- evidence completeness:
- overall state:
- no auto Promotion:

Compatibility:
- Dataset:
- Runtime:
- Simulator:
- Evaluator:
- market period:
- banners:

Jobs:
- queue:
- cancellation:
- rerun:
- capacity admission:

Capabilities:
- canRun:
- canCancel:
- canRerun:
- canMaterialize:
- canCreatePromotionRequest:

SSE:
- progress:
- revision:
- duplicate:
- disconnect:
- resync:

Permissions:
- read:
- run:
- cancel:
- materialize:
- promotion boundary:

Security:
- no arbitrary code:
- no shell:
- no SQL:
- no secrets:
- no Live ExecutionGateway:
- GET read-only:

Performance:
- operation IDs:
- pagination:
- lazy loading:
- chart sampling:

Accessibility:
- states:
- charts:
- tables:
- progress:

Traceability:
- QSP-14G requirements:
- E2E scenarios:

Documentation:
- RESEARCH-WORKBENCH.md
- BACKTEST-RESULT-SEMANTICS.md
- EXPERIMENT-CANDIDATE-UX.md
- WALK-FORWARD-VALIDATION-UX.md
- SHADOW-VALIDATION-UX.md
- RESEARCH-COMPARISON-COMPATIBILITY.md

Tests:
- backend:
- PostgreSQL:
- Redis loss:
- frontend:
- Playwright:

Verification:
- mvn test
- mvn verify
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- traceability validation

Changed files:
- ...

Deferred:
- browser backtest engine
- Jupyter/notebook execution
- arbitrary code execution
- AutoML leaderboard
- automatic Promotion
- automatic Champion switch
- distributed compute UI

TODO:
- ...

Blockers:
- ...
```

---

# 168. Acceptance Criteria

必须满足：

1. Research Result ≠ Production Decision。
2. Backtest SUCCEEDED ≠ Evaluator PASS。
3. Backtest PASS ≠ robust strategy。
4. Backtest profit ≠ robustness。
5. Backtest ≠ Walk-Forward。
6. Walk-Forward ≠ Shadow。
7. Shadow ≠ Live。
8. Dataset ≠ Live Market。
9. DatasetVersion ≠ StrategyVersion。
10. StrategyVersion ≠ RuntimeRevision。
11. Experiment ≠ Promotion。
12. Candidate ≠ StrategyVersion before materialization。
13. highest return ≠ best strategy。
14. metric sort ≠ promotion ranking。
15. average OOS ≠ robustness。
16. Validation PASS ≠ Promotion approval。
17. PromotionEvidence ≠ authority。
18. Shadow PASS ≠ Live enabled。
19. Research queue ≠ Live queue。
20. deterministic replay ≠ leakage-free。
21. incomplete ≠ pass/fail。
22. cancelled ≠ failed。
23. exact StrategyVersion binding完成。
24. exact Dataset binding完成。
25. exact RuntimeRevision binding完成。
26. exact simulator binding完成。
27. exact WindowPlan binding完成。
28. exact Shadow candidate binding完成。
29. evidence refs完成。
30. no frontend metrics recompute。
31. no frontend robustness calculation。
32. no frontend Validation PASS inference。
33. no winner selection。
34. no parameter→Champion。
35. frozen Dataset immutable。
36. completed result immutable。
37. incompatible comparison明确。
38. negative OOS visible。
39. failed OOS visible。
40. run/evaluator states separated。
41. bounded durable RESEARCH jobs完成。
42. no LIVE_CRITICAL queue usage。
43. no Live ExecutionGateway。
44. no Champion switch。
45. no Live enable。
46. page load read-only。
47. DecimalString/UTC完成。
48. routes完成。
49. permissions完成。
50. no Promotion permission implication。
51. Backtest list/detail完成。
52. exact provenance完成。
53. Determinism panel完成。
54. leakage status独立完成。
55. authoritative metrics完成。
56. simulation labeling完成。
57. Experiment完成。
58. typed ParameterSpace完成。
59. candidate count bounded完成。
60. no winner badge完成。
61. failed candidates retained完成。
62. materialize→DRAFT完成。
63. materialization provenance完成。
64. Walk-Forward完成。
65. IS/OOS严格分离完成。
66. OOS aggregate完成。
67. robustness backend authority完成。
68. Shadow完成。
69. SHADOW label完成。
70. sample sufficiency backend authority完成。
71. no production order完成。
72. validation chain完成。
73. missing stage not PASS完成。
74. no Promote Now完成。
75. run cancellation semantics完成。
76. rerun new identity完成。
77. job attempt≠run完成。
78. capacity protection完成。
79. failure category完成。
80. comparison compatibility完成。
81. no incompatible improvement delta完成。
82. exact metric metadata完成。
83. chart + table完成。
84. no cherry-pick default完成。
85. filters visibly active完成。
86. exact evidence cross-links完成。
87. API sets完成。
88. no result PATCH完成。
89. POST idempotency完成。
90. unknown outcome safe handling完成。
91. GET no side effect完成。
92. SSE revision/resync完成。
93. no fake progress完成。
94. offline mutation disabled。
95. frontend structure完成。
96. no giant store完成。
97. bounded timeseries完成。
98. Research Evolution validation view完成。
99. AI boundary完成。
100. audit actor chain完成。
101. no arbitrary code/shell/SQL完成。
102. artifact metadata lazy load完成。
103. workload classes完成。
104. indexes完成。
105. Redis non-authority完成。
106. Backtest backend tests完成。
107. determinism tests完成。
108. compatibility tests完成。
109. Experiment tests完成。
110. Walk-Forward tests完成。
111. negative OOS tests完成。
112. Shadow tests完成。
113. no Live Gateway tests完成。
114. Candidate Validation tests完成。
115. no-auto-promotion tests完成。
116. queue isolation tests完成。
117. GET read-only tests完成。
118. idempotency tests完成。
119. permission/AI boundary tests完成。
120. PostgreSQL Testcontainers完成。
121. no H2完成。
122. Redis loss完成。
123. frontend Backtest tests完成。
124. frontend Experiment tests完成。
125. compatibility UI tests完成。
126. Walk-Forward UI tests完成。
127. Shadow UI tests完成。
128. validation UI tests完成。
129. SSE tests完成。
130. accessibility tests完成。
131. Backtest E2E完成。
132. Determinism E2E完成。
133. Experiment E2E完成。
134. no-winner E2E完成。
135. Walk-Forward E2E完成。
136. negative OOS E2E完成。
137. Shadow E2E完成。
138. Candidate Validation E2E完成。
139. no-auto-promotion E2E完成。
140. permission E2E完成。
141. SSE resync E2E完成。
142. traceability登记完成。
143. docs生成完成。
144. `mvn test`通过。
145. `mvn verify`通过。
146. frontend lint通过。
147. frontend typecheck通过。
148. frontend unit tests通过。
149. frontend build通过。
150. Playwright通过。

---

# 169. Final Constraint

Research Workbench 必须始终遵循：

```text
HistoricalDataset
→ exact provenance
→ exact StrategyVersion
→ exact RuntimeRevision
→ exact Simulator
→ Research Run
→ authoritative Metrics
→ Evidence
```

Backtest：

```text
SUCCEEDED
≠ Evaluator PASS
≠ Robust Strategy
≠ Promotion Approval
```

Experiment：

```text
Parameter Space
→ Candidate Results
→ Comparison
→ optional Materialization
→ DRAFT StrategyVersion
```

绝不：

```text
Highest Return
→ Winner
→ Champion
```

Walk-Forward：

```text
IS
≠ OOS

all OOS windows
→ aggregate
→ backend robustness evaluator
```

绝不：

```text
average
→ hide negative OOS windows
```

Shadow：

```text
real-time market context
→ candidate evaluation
→ simulated/shadow execution
→ evidence
```

绝不：

```text
Shadow
→ production Order
```

Candidate Validation：

```text
Backtest
→ Walk-Forward
→ Shadow
→ Promotion Evidence
```

而：

```text
Validation PASS
≠ Promotion Approval
≠ Champion
≠ Guard Armed
≠ Live Enabled
```

必须始终成立：

```text
BacktestRun
= exact historical replay evidence

Experiment
= bounded parameter-space research

ExperimentCandidate
= research result, not production authority

WalkForwardRun
= temporal OOS evidence

ShadowRun
= non-production real-time candidate evidence

CandidateValidation
= staged evidence chain

PromotionEvidence
= input to governance, not governance itself

Research Workbench
= evidence generation and inspection surface, never an automatic path to Production
```

只有当 QSP 能明确回答：

```text
这个Backtest用了哪个Dataset、StrategyVersion、RuntimeRevision和Simulator？
它只是跑完了，还是Evaluator真的PASS？
Determinism是否验证过？
为什么两个收益相同的Run可能完全不可直接比较？
Experiment里收益最高为什么不能叫Winner？
Candidate什么时候才真正materialize成StrategyVersion？
为什么materialize以后仍只是DRAFT？
Walk-Forward为什么必须逐个展示OOS window？
为什么负收益OOS不能被平均值隐藏？
Shadow为什么永久不能产生真实Live Order？
Validation全部PASS后为什么Champion、Guard、Live都完全不变？
Research任务为什么必须与LIVE_CRITICAL worker隔离？
AI为什么可以自动研究，却不能批准Promotion？
```

QSP 才真正拥有一个严谨的 Research / Experiment / Validation Console，而不是一个把漂亮回测曲线直接转成上线结论的策略排行榜。
