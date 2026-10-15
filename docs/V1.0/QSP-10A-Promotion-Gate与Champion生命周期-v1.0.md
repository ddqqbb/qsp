# QSP-10A Promotion Gate 与 Champion 生命周期 v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `evolution` / `strategy` integration boundary\
> **Capability**: Promotion Gate / Human Approval / Atomic Champion
> Switch / Champion Lifecycle / Rollback\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md` -
> `QSP-05B-独立Position生命周期-v1.0.md` -
> `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md` -
> `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md` -
> `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

09B 已经形成：

``` text
immutable PromotionEvidenceSnapshot
```

10A 解决：

``` text
在不让 AI、单次盈利、陈旧证据或并发请求直接改变生产策略的前提下，
QSP 如何把一个经过研究验证的 StrategyVersion
安全、显式、可审计地晋升为 Champion？
```

正式链路：

``` text
PromotionEvidenceSnapshot
→ PromotionGatePolicy
→ PromotionGateEvaluation
→ PromotionRequest
→ explicit Human Approval
→ final pre-commit revalidation
→ atomic Champion Switch
→ ChampionLifecycleEvent
→ old Champion RETIRED
→ new Champion CHAMPION
```

核心原则：

> **Evidence 证明"有什么研究事实"；Gate 判断"是否满足晋升政策"；Human
> Approval 表达"是否批准这次变更"；Champion Switch 才真正修改
> StrategyVersion 生命周期。**

------------------------------------------------------------------------

# 2. Scope

本规格定义：

``` text
PromotionGatePolicy
PromotionGateEvaluation
PromotionGateCheck
PromotionRequest
PromotionRequestStatus
PromotionApproval
PromotionRejection
PromotionCancellation
PromotionExecution
ChampionSwitch
Champion lifecycle
first Champion promotion
Champion replacement
rollback to previous immutable StrategyVersion
concurrency control
stale evidence detection
final pre-commit validation
one-Champion invariant
old-position ownership
new-position eligibility after switch
audit events
idempotency
persistence
public APIs
frontend projections
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 3. Non-Goals

10A 不定义：

``` text
Binance private API
Live account synchronization
Live balance reconciliation
Live order submission
exchange Fill reconciliation
exchange outage recovery
kill switch implementation
LIVE_TRADING_ENABLED operational workflow
API key management
production deployment pipeline
AI strategy mutation
new Backtest
new Walk-Forward
new Shadow execution
automatic market-regime switching
multi-Champion capital allocation
portfolio-level strategy ensemble
```

Champion 是策略生命周期概念。

Champion 不等于：

``` text
Live trading is enabled
exchange is ready
account is reconciled
capital is available
```

------------------------------------------------------------------------

# 4. Fundamental Separation

必须保持：

``` text
PromotionEvidenceSnapshot
≠ PromotionGateEvaluation
≠ PromotionRequest
≠ Human Approval
≠ Champion Switch
≠ Live Activation
```

------------------------------------------------------------------------

# 5. Meaning of Champion

`CHAMPION` 表示：

``` text
该 Strategy 的当前正式生产候选版本，
允许在满足 execution mode、Live switch、market/account readiness、
TradeEligibility 等全部运行条件时创建新的生产交易决策。
```

它不表示：

``` text
guaranteed profitable
currently trading
Live enabled
exchange connected
account reconciled
capital reserved
```

------------------------------------------------------------------------

# 6. Existing StrategyVersion Statuses

沿用 04D：

``` text
DRAFT
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

10A 不增加：

``` text
APPROVED
PROMOTING
ROLLBACK
```

到 `StrategyVersionStatus`。

这些属于 Promotion workflow，不污染 StrategyVersion lifecycle。

------------------------------------------------------------------------

# 7. Formal Promotion Transition

V1 正式晋升：

``` text
SHADOW → CHAMPION
```

当已有 Champion：

``` text
old CHAMPION → RETIRED
new SHADOW → CHAMPION
```

必须在同一个数据库事务中完成。

------------------------------------------------------------------------

# 8. No Direct CANDIDATE → CHAMPION

V1 禁止：

``` text
CANDIDATE → CHAMPION
DRAFT → CHAMPION
```

Candidate 必须先进入正式 Shadow 阶段并形成 09B Promotion Evidence。

------------------------------------------------------------------------

# 9. RETIRED Semantics

`RETIRED` 表示：

``` text
不能为该 StrategyVersion 打开新的 Position，
但必须继续管理其已经存在的 Position，
直到这些 Position 自然退出。
```

因此：

``` text
RETIRED ≠ disabled runtime
```

------------------------------------------------------------------------

# 10. Existing Position Ownership

Champion Switch 绝不修改：

``` text
Position.strategyVersionId
```

旧 Champion 的 Position：

``` text
继续使用 originating StrategyVersion
+ originating ExitDefinition
```

管理。

------------------------------------------------------------------------

# 11. New Position Ownership

Champion Switch commit 后的新 evaluation：

``` text
resolve current Champion
```

并绑定新的：

``` text
strategyVersionId
configSnapshotId
```

------------------------------------------------------------------------

# 12. In-Flight Evaluation

04D 规则继续成立：

> Champion 在一次 evaluation 开始时解析；正在执行的 evaluation 不因中途
> Champion Switch 而切换版本。

因此：

``` text
Evaluation E started with V1
Promotion switches Champion V1 → V2
E completes using V1
next Evaluation resolves V2
```

------------------------------------------------------------------------

# 13. In-Flight BUY Decision

如果 V1 evaluation 已产生 BUY Decision，但 Champion Switch 在 Trading
admission 前发生：

``` text
V1 is now RETIRED
```

05C 的：

``` text
STRATEGY_NOT_EXECUTABLE
```

规则必须阻止 V1 再打开新 Position。

------------------------------------------------------------------------

# 14. In-Flight SELL Decision

旧 V1 已 RETIRED，但其 Position 仍存在。

V1 SELL：

``` text
仍允许继续关闭 V1 Position
```

不得因为 retirement 阻止退出。

------------------------------------------------------------------------

# 15. Champion Is Per Strategy

唯一性 scope：

``` text
strategyId
```

不是：

``` text
global QSP
symbol
portfolio
```

每个 Strategy 最多一个 Champion。

------------------------------------------------------------------------

# 16. One Champion Invariant

正式不变量：

``` text
COUNT(
  StrategyVersion
  WHERE strategy_id = X
  AND status = CHAMPION
) <= 1
```

------------------------------------------------------------------------

# 17. First Champion

一个 Strategy 可以：

``` text
0 Champion
```

首次 promotion：

``` text
SHADOW → CHAMPION
```

不需要 old Champion。

------------------------------------------------------------------------

# 18. Promotion Evidence Input

Gate 只接受 immutable：

``` text
PromotionEvidenceSnapshot
```

不得在 Gate 中临时重新拼：

``` text
latest backtest
latest shadow
current champion
current metrics
```

------------------------------------------------------------------------

# 19. Evidence Binding

PromotionRequest 必须固定：

``` text
promotionEvidenceSnapshotId
evidenceHash
strategyId
strategyVersionId
strategyDefinitionHash
configSnapshotId
configHash
runtimeCodeRevision
```

------------------------------------------------------------------------

# 20. No Evidence Drift

Request 创建后即使产生：

``` text
new Backtest
new Walk-Forward
new ShadowCampaign
new PromotionEvidenceSnapshot
```

旧 Request 仍只绑定原 Evidence。

------------------------------------------------------------------------

# 21. New Evidence Requires New Request

若用户希望使用更新证据：

``` text
cancel/reject old Request
→ create new PromotionRequest
```

不得替换旧 Request 的 evidence pointer。

------------------------------------------------------------------------

# 22. Promotion Gate Purpose

Gate 回答：

``` text
“这个冻结证据包是否满足当前明确版本的 Promotion Policy？”
```

不回答：

``` text
“未来会不会赚钱？”
```

------------------------------------------------------------------------

# 23. PromotionGatePolicy

建议：

``` text
PromotionGatePolicy
├── promotionGatePolicyId
├── version
├── evidenceSchemaVersion
├── allowedSourceStatus
├── requireBacktestEvidence
├── requireWalkForwardEvidence
├── requireRobustnessPass
├── requireShadowEvidence
├── requireShadowPass
├── requireComparator nullable
├── maximumEvidenceAge nullable
├── requireRuntimeRevisionMatch
├── requireStrategyDefinitionHashMatch
├── requireConfigHashMatch
├── requireNoNewerChampionAtApproval
├── approvalPolicy
├── schemaVersion
├── policyHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 24. Policy Is Versioned

修改任何 gate rule：

``` text
new PromotionGatePolicy version
```

不得原地编辑。

------------------------------------------------------------------------

# 25. Policy Does Not Duplicate Research Formulas

PromotionGatePolicy 不重新实现：

``` text
Backtest PnL formulas
Walk-Forward robustness formulas
Shadow drawdown formulas
```

它读取已冻结的：

``` text
evaluation status
evidence identity/hash
```

------------------------------------------------------------------------

# 26. Default V1 Evidence Chain

V1 推荐正式 Promotion Policy 要求：

``` text
StrategyVersion.status = SHADOW
PromotionEvidenceSnapshot exists
Backtest evidence exists
Walk-Forward evidence exists
Robustness evaluation exists and passes its own definition
Shadow evidence exists
ShadowEvaluation.status = PASS
all evidence hashes valid
```

具体是否强制 Comparator：

``` text
由 PromotionGatePolicy 配置
```

------------------------------------------------------------------------

# 27. Shadow PASS Is Necessary But Not Sufficient

即使：

``` text
ShadowEvaluation = PASS
```

Gate 仍需检查：

``` text
evidence lineage
strategy identity
config identity
runtime revision policy
evidence age policy
request concurrency
current lifecycle
```

------------------------------------------------------------------------

# 28. Gate Evaluation Status

正式：

``` text
ELIGIBLE
INELIGIBLE
INDETERMINATE
```

------------------------------------------------------------------------

# 29. ELIGIBLE

表示：

``` text
所有 required gate checks
在 frozen evidence + policy 上通过
```

仍然：

``` text
ELIGIBLE ≠ approved
ELIGIBLE ≠ promoted
ELIGIBLE ≠ Live enabled
```

------------------------------------------------------------------------

# 30. INELIGIBLE

表示：

``` text
存在明确 deterministic policy rule 不满足
```

例如：

``` text
ShadowEvaluation = FAIL
required robustness evaluation = FAIL
StrategyVersion not SHADOW
required evidence missing
```

------------------------------------------------------------------------

# 31. INDETERMINATE

表示：

``` text
hash mismatch
evidence corrupted
source cannot be resolved
required status ambiguous
runtime revision unavailable
input integrity failure
```

------------------------------------------------------------------------

# 32. Gate Check

建议：

``` text
PromotionGateCheck
├── checkCode
├── category
├── status
├── actualValue
├── expectedValue
├── sourceRef
├── sourceHash
└── messageCode
```

------------------------------------------------------------------------

# 33. Gate Check Status

``` text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

------------------------------------------------------------------------

# 34. Gate Evaluation

建议：

``` text
PromotionGateEvaluation
├── promotionGateEvaluationId
├── promotionEvidenceSnapshotId
├── evidenceHash
├── strategyId
├── strategyVersionId
├── promotionGatePolicyId
├── policyHash
├── checks
├── status
├── primaryReasonCode
├── reasonCodes
├── evaluationHash
├── evaluatedAt
└── immutable
```

------------------------------------------------------------------------

# 35. Gate Evaluation Determinism

相同：

``` text
PromotionEvidenceSnapshot
+ PromotionGatePolicy
```

必须产生相同：

``` text
checks
status
reasonCodes
evaluationHash
```

------------------------------------------------------------------------

# 36. Dynamic State Is Not Gate Evaluation Input

以下不进入纯 Gate Evaluation：

``` text
current Champion at execution moment
current open positions
current Live switch
current exchange account readiness
```

这些属于：

``` text
promotion execution preconditions
or later Live readiness
```

------------------------------------------------------------------------

# 37. Evaluation Hash

至少覆盖：

``` text
evidenceHash
policyHash
ordered checks
status
reasonCodes
```

不覆盖：

``` text
UUID
evaluatedAt
host
```

------------------------------------------------------------------------

# 38. PromotionRequest

建议：

``` text
PromotionRequest
├── promotionRequestId
├── strategyId
├── targetStrategyVersionId
├── promotionEvidenceSnapshotId
├── evidenceHash
├── promotionGateEvaluationId
├── gateEvaluationHash
├── promotionGatePolicyId
├── policyHash
├── expectedCurrentChampionVersionId nullable
├── expectedCurrentChampionRevision nullable
├── requestStatus
├── requestedBy
├── requestedAt
├── approvedBy nullable
├── approvedAt nullable
├── rejectedBy nullable
├── rejectedAt nullable
├── cancelledBy nullable
├── cancelledAt nullable
├── executedAt nullable
├── failureReasonCode nullable
├── rowVersion
└── immutableCore
```

------------------------------------------------------------------------

# 39. Request Immutable Core

创建后以下不可修改：

``` text
strategyId
targetStrategyVersionId
promotionEvidenceSnapshotId
evidenceHash
promotionGateEvaluationId
gateEvaluationHash
promotionGatePolicyId
policyHash
expectedCurrentChampionVersionId
expectedCurrentChampionRevision
requestedBy
requestedAt
```

------------------------------------------------------------------------

# 40. Request Status

正式：

``` text
PENDING_APPROVAL
APPROVED
REJECTED
CANCELLED
EXECUTING
EXECUTED
FAILED
STALE
```

------------------------------------------------------------------------

# 41. No DRAFT Promotion Request V1

只有 Gate：

``` text
ELIGIBLE
```

才允许创建：

``` text
PENDING_APPROVAL
```

Gate `INELIGIBLE/INDETERMINATE` 结果可审计保存，但不创建可审批 Request。

------------------------------------------------------------------------

# 42. Request Creation

流程：

``` text
load immutable Evidence
→ resolve PromotionGatePolicy
→ evaluate Gate
→ persist GateEvaluation
→ if ELIGIBLE:
     snapshot current Champion identity/revision
     create PENDING_APPROVAL Request
```

------------------------------------------------------------------------

# 43. Expected Champion Snapshot

Request 创建时保存：

``` text
expectedCurrentChampionVersionId
expectedCurrentChampionRevision
```

用于检测审批期间 Champion 已改变。

------------------------------------------------------------------------

# 44. Why Expected Champion Matters

例如：

``` text
Request A targets V2, expected Champion V1
Request B targets V3, expected Champion V1
B executes first: V1 → V3
A later approval must not silently do V3 → V2
```

A 应：

``` text
STALE
```

除非重新创建 Request 并重新确认。

------------------------------------------------------------------------

# 45. Promotion Request Uniqueness

同一：

``` text
targetStrategyVersionId
+ evidenceHash
+ policyHash
```

只能有一个 active Request：

``` text
PENDING_APPROVAL
APPROVED
EXECUTING
```

------------------------------------------------------------------------

# 46. Human Approval Required

V1 所有 Champion promotion：

``` text
require explicit human approval
```

不得由：

``` text
AI
scheduled job
Shadow completion callback
Backtest completion callback
automatic threshold trigger
```

直接批准。

------------------------------------------------------------------------

# 47. Actor Identity

审批必须记录稳定 actor：

``` text
actorId
actorType
displayNameSnapshot optional
authenticationContextRef optional
```

不要只存自由文本用户名。

------------------------------------------------------------------------

# 48. Actor Type

建议：

``` text
HUMAN
SYSTEM
AI
```

V1 approve operation 只接受：

``` text
HUMAN
```

------------------------------------------------------------------------

# 49. AI Cannot Approve

如果：

``` text
actorType = AI
```

调用 approve：

``` text
PROMOTION_APPROVAL_ACTOR_NOT_ALLOWED
```

------------------------------------------------------------------------

# 50. System Cannot Auto-Approve

`SYSTEM` 可以：

``` text
evaluate gate
mark stale
emit audit
```

但不能：

``` text
approve promotion
```

------------------------------------------------------------------------

# 51. Approval Semantics

Approval 表达：

``` text
“我批准执行这个精确 Request，
它绑定这个 Evidence、Policy、Target Version、Expected Champion。”
```

不是泛化批准：

``` text
“以后这个策略都可以自动升级”
```

------------------------------------------------------------------------

# 52. Approval Record

建议：

``` text
PromotionApproval
├── promotionApprovalId
├── promotionRequestId
├── actorId
├── actorType
├── approvedAt
├── requestCoreHash
├── approvalComment nullable
└── approvalHash
```

------------------------------------------------------------------------

# 53. Approval Hash

覆盖：

``` text
promotionRequestId
requestCoreHash
actorId
actorType
approvedAt
```

Comment 可进入 hash，但需规范化。

------------------------------------------------------------------------

# 54. Approval Does Not Mutate Champion By Itself

正式实现建议：

``` text
approveAndExecute
```

可以在一个 Application use case 中完成：

``` text
approval audit
→ final revalidation
→ atomic Champion Switch
```

但领域语义仍区分：

``` text
Approval
≠ Switch
```

------------------------------------------------------------------------

# 55. Approval Transaction Boundary

推荐 V1：

``` text
Approval record
+ final revalidation
+ StrategyVersion switch
+ PromotionExecution
+ outbox event
```

在一个 PostgreSQL transaction 中完成。

这样避免：

``` text
APPROVED forever but switch never happened
```

------------------------------------------------------------------------

# 56. APPROVED Status

由于推荐 approve-and-execute 同事务：

``` text
APPROVED
```

可以是短暂内部状态。

最终成功：

``` text
EXECUTED
```

------------------------------------------------------------------------

# 57. EXECUTING Status

如果未来 promotion execution 需要外部 side effect：

``` text
EXECUTING
```

可用于 saga。

V1 Champion Switch 只涉及本地 PostgreSQL，因此不应跨网络事务。

------------------------------------------------------------------------

# 58. No External Call in Promotion Transaction

Champion Switch transaction 中禁止：

``` text
Binance call
AI call
email call
webhook call
deployment call
Redis network dependency for correctness
```

------------------------------------------------------------------------

# 59. Final Pre-Commit Revalidation

Human approve 时必须重新验证动态条件：

``` text
Request still PENDING_APPROVAL
Target StrategyVersion still SHADOW
Target belongs to same Strategy
Evidence still resolvable
Evidence hash unchanged
GateEvaluation hash unchanged
Policy hash unchanged
Expected current Champion still matches
one-Champion invariant can be maintained
Target is not already Champion/Retired
Request is not stale/cancelled/rejected
```

------------------------------------------------------------------------

# 60. Do Not Recompute Research During Approval

Approval 时不重新运行：

``` text
Backtest
Walk-Forward
Shadow
```

只验证 frozen evidence/hash/identity。

------------------------------------------------------------------------

# 61. Optional Evidence Age Recheck

若 Policy 配置：

``` text
maximumEvidenceAge
```

这是动态时间约束。

Request 创建时检查一次。

Approval 时必须再次检查：

``` text
approvalTime - evidenceReferenceTime <= maximumEvidenceAge
```

------------------------------------------------------------------------

# 62. Evidence Reference Time

V1 推荐使用：

``` text
PromotionEvidenceSnapshot.createdAt
```

若未来定义更严格：

``` text
latest source evidence event time
```

必须升级 policy/schema，不能静默改语义。

------------------------------------------------------------------------

# 63. Clock

Promotion workflow 使用：

``` text
QspClock
```

生产实现：

``` text
SystemQspClock
```

测试：

``` text
FixedQspClock
```

不得在 domain/application 直接 `Instant.now()`。

------------------------------------------------------------------------

# 64. Runtime Revision Match

若 Policy：

``` text
requireRuntimeRevisionMatch = true
```

则 Evidence 中：

``` text
runtimeCodeRevision
```

必须等于当前可执行 Runtime revision。

------------------------------------------------------------------------

# 65. Runtime Revision Mismatch

如果代码已部署新 revision：

``` text
Evidence runtime = abc
Current runtime = def
```

则：

``` text
INELIGIBLE
or STALE at approval
```

正式推荐 reason：

``` text
PROMOTION_RUNTIME_REVISION_MISMATCH
```

------------------------------------------------------------------------

# 66. Why Runtime Revision Matters

不能：

``` text
validate strategy under code A
→ deploy materially different code B
→ promote using evidence from A
```

而不显式重新验证。

------------------------------------------------------------------------

# 67. Strategy Definition Hash Match

Evidence：

``` text
strategyDefinitionHash
```

必须等于 Target StrategyVersion 当前 immutable definition hash。

不匹配：

``` text
INDETERMINATE
```

因为 immutable invariant 已破坏或 evidence lineage 错误。

------------------------------------------------------------------------

# 68. Config Hash Match

同理：

``` text
Evidence.configHash
=
Target StrategyVersion.configSnapshot.configHash
```

------------------------------------------------------------------------

# 69. Source Lifecycle Check

Target 必须：

``` text
status = SHADOW
```

如果在 Request 审批前变成：

``` text
RETIRED
CHAMPION
CANDIDATE
```

Request：

``` text
STALE
```

------------------------------------------------------------------------

# 70. Atomic Champion Switch

核心事务：

``` text
lock Strategy aggregate / Champion scope
→ re-read current Champion
→ verify expected Champion
→ verify target SHADOW
→ old Champion CHAMPION → RETIRED if present
→ target SHADOW → CHAMPION
→ persist PromotionExecution
→ persist lifecycle audit
→ write outbox event
→ commit
```

------------------------------------------------------------------------

# 71. Lock Scope

推荐：

``` text
strategy row
```

使用：

``` text
SELECT ... FOR UPDATE
```

或等价 pessimistic lock。

不要只锁 target StrategyVersion。

------------------------------------------------------------------------

# 72. Database Unique Constraint

除 application lock 外，数据库必须最终保护：

``` text
one CHAMPION per strategy
```

PostgreSQL 推荐 partial unique index：

``` sql
CREATE UNIQUE INDEX uq_strategy_one_champion
ON strategy_version(strategy_id)
WHERE status = 'CHAMPION';
```

------------------------------------------------------------------------

# 73. Application Lock + DB Constraint

两者都需要：

``` text
application lock
→ clean deterministic conflict handling

DB unique constraint
→ final invariant defense
```

------------------------------------------------------------------------

# 74. Champion Revision

建议 `Strategy` 聚合保存：

``` text
championVersionId nullable
championRevision BIGINT
```

每次成功 Champion Switch：

``` text
championRevision += 1
```

------------------------------------------------------------------------

# 75. Why Champion Pointer

虽然可从：

``` text
StrategyVersion.status = CHAMPION
```

查询，但显式 pointer/revision 有助于：

``` text
fast resolution
optimistic comparison
event audit
stale request detection
```

------------------------------------------------------------------------

# 76. Champion Pointer Consistency

必须保证：

``` text
strategy.championVersionId
```

与：

``` text
the only StrategyVersion.status=CHAMPION
```

一致。

同一 transaction 更新。

------------------------------------------------------------------------

# 77. No Champion State

首次 promotion 前：

``` text
championVersionId = null
championRevision = 0
```

------------------------------------------------------------------------

# 78. Champion Switch Result

建议：

``` text
ChampionSwitchResult
├── strategyId
├── previousChampionVersionId nullable
├── newChampionVersionId
├── previousChampionRevision
├── newChampionRevision
├── promotionRequestId
├── promotionExecutionId
├── switchedAt
└── switchHash
```

------------------------------------------------------------------------

# 79. PromotionExecution

建议：

``` text
PromotionExecution
├── promotionExecutionId
├── promotionRequestId
├── strategyId
├── targetStrategyVersionId
├── previousChampionVersionId nullable
├── newChampionVersionId
├── previousChampionRevision
├── newChampionRevision
├── evidenceHash
├── gateEvaluationHash
├── approvalHash
├── executedBy
├── executedAt
├── status
├── reasonCodes
└── executionHash
```

------------------------------------------------------------------------

# 80. Promotion Execution Status

V1：

``` text
SUCCEEDED
FAILED
```

如果 transaction rollback：

``` text
FAILED
```

记录应通过安全的 outer failure audit / retryable application
mechanism保存，不能在已 rollback transaction 中假装成功持久化。

------------------------------------------------------------------------

# 81. Promotion Event

成功 commit 后发布：

``` text
ChampionPromotedEvent
```

建议：

``` text
eventId
strategyId
previousChampionVersionId nullable
newChampionVersionId
championRevision
promotionRequestId
promotionExecutionId
evidenceHash
occurredAt
```

------------------------------------------------------------------------

# 82. Event After Commit

消费者只能看到：

``` text
committed Champion state
```

使用：

``` text
transactional outbox
```

或项目统一 after-commit event 机制。

------------------------------------------------------------------------

# 83. Event Delivery

按系统统一原则：

``` text
at-least-once
```

消费者必须幂等。

------------------------------------------------------------------------

# 84. Event Is Not Live Activation

`ChampionPromotedEvent` 消费者不得自动：

``` text
LIVE_TRADING_ENABLED=true
```

除非未来独立 Live Activation policy 明确设计。

V1 禁止。

------------------------------------------------------------------------

# 85. Strategy Runtime Champion Resolution

新 evaluation：

``` text
StrategyRuntime orchestration
→ Strategy Public API
→ resolve championVersionId
```

不得：

``` text
cache forever
```

------------------------------------------------------------------------

# 86. Champion Cache

可以有 Redis/cache，但：

``` text
PostgreSQL is Source of Truth
```

Champion switch commit 后 cache：

``` text
invalidate/rebuild
```

缓存失败不得回滚已提交 promotion。

------------------------------------------------------------------------

# 87. Cache Staleness Safety

若 cache 可能短暂返回旧 Champion：

``` text
Trading admission
```

仍必须根据 authoritative lifecycle：

``` text
old RETIRED cannot OPEN_POSITION
```

因此不会因缓存陈旧产生新的旧版本 Position。

------------------------------------------------------------------------

# 88. Promotion Idempotency

重复相同：

``` text
ApprovePromotionCommand
```

如果第一次已成功：

``` text
return existing successful execution
```

不得再次：

``` text
increment championRevision
emit logically new promotion
retire/promote again
```

------------------------------------------------------------------------

# 89. Approval Idempotency Key

建议：

``` text
promotionRequestId
+ approvalActorId
+ requestCoreHash
```

Application command 还可带：

``` text
commandId
```

------------------------------------------------------------------------

# 90. Duplicate HTTP Request

网络重试：

``` text
same commandId
```

必须返回相同 logical result。

------------------------------------------------------------------------

# 91. Concurrent Approval Same Request

两个并发 approve：

``` text
one succeeds
one observes EXECUTED and returns idempotent result
```

不得两个 PromotionExecution。

------------------------------------------------------------------------

# 92. Concurrent Requests Same Strategy

Request A：

``` text
V1 → V2
```

Request B：

``` text
V1 → V3
```

只有一个可按原 expected Champion 成功。

另一个：

``` text
STALE
```

------------------------------------------------------------------------

# 93. Stale Request

正式 `STALE` 用于：

``` text
expected Champion changed
target lifecycle changed
evidence expired under policy
runtime revision changed under strict policy
```

------------------------------------------------------------------------

# 94. STALE Is Terminal V1

V1：

``` text
STALE
```

不能重新 approve。

必须：

``` text
create new GateEvaluation/Request
```

------------------------------------------------------------------------

# 95. Rejected Request

Human 可以拒绝：

``` text
PENDING_APPROVAL → REJECTED
```

记录：

``` text
actor
time
structured reason
optional comment
```

------------------------------------------------------------------------

# 96. Rejection Does Not Retire Candidate

拒绝 promotion 不自动：

``` text
SHADOW → RETIRED
```

Target 仍可继续：

``` text
SHADOW
```

以便收集更多证据。

------------------------------------------------------------------------

# 97. Cancellation

Request 创建者或授权 operator 可：

``` text
PENDING_APPROVAL → CANCELLED
```

------------------------------------------------------------------------

# 98. Cannot Cancel Executed

``` text
EXECUTED → CANCELLED
```

禁止。

------------------------------------------------------------------------

# 99. Rejection/Cancellation Audit

建议：

``` text
PromotionRequestDecision
├── requestId
├── action
├── actor
├── reasonCode
├── comment nullable
├── decidedAt
└── decisionHash
```

------------------------------------------------------------------------

# 100. Human Comment

Comment：

``` text
optional
not used by deterministic gate
not parsed to drive lifecycle
```

------------------------------------------------------------------------

# 101. Structured Human Reason Codes

建议：

``` text
MANUAL_RISK_CONCERN
MANUAL_MORE_EVIDENCE_REQUIRED
MANUAL_OPERATIONAL_HOLD
MANUAL_SUPERSEDED_BY_NEW_REQUEST
MANUAL_OTHER
```

它们是审计分类，不是自动研究结论。

------------------------------------------------------------------------

# 102. Rollback Definition

V1 rollback 不是：

``` text
undo database history
```

而是：

``` text
通过一个新的、显式、可审计的 Champion Switch，
把某个以前的 immutable StrategyVersion 再次设为 Champion。
```

------------------------------------------------------------------------

# 103. Why Rollback Is New Event

例如：

``` text
V1 CHAMPION
→ promote V2
V1 RETIRED
V2 CHAMPION
→ rollback to V1
V2 RETIRED
V1 CHAMPION
```

历史不能被删除。

------------------------------------------------------------------------

# 104. RETIRED → CHAMPION for Rollback

04D 一般 promotion chain：

``` text
... → CHAMPION → RETIRED
```

10A 正式增加唯一受控例外：

``` text
RETIRED → CHAMPION
```

仅允许：

``` text
RollbackChampion use case
```

不得通过普通 `PromoteStrategyVersion`。

------------------------------------------------------------------------

# 105. Rollback Target Requirements

Rollback target 必须：

``` text
belong to same Strategy
have previously been CHAMPION
be immutable
have valid StrategyDefinition/ConfigSnapshot
be runtime-compatible
not be DRAFT
```

------------------------------------------------------------------------

# 106. Rollback Does Not Reuse Old Approval

旧 promotion approval：

``` text
不能自动授权 rollback
```

Rollback 需要新的：

``` text
RollbackRequest
+ explicit Human Approval
```

------------------------------------------------------------------------

# 107. Rollback Evidence

紧急 rollback 的目标是恢复：

``` text
previously known production version
```

V1 不要求重新跑完整 Backtest→WalkForward→Shadow 链。

但必须引用：

``` text
previous ChampionLifecycle history
original promotion evidence if available
current rollback reason
runtime compatibility check
```

------------------------------------------------------------------------

# 108. Rollback Is Not New Promotion Evidence

不要伪造：

``` text
new PromotionEvidenceSnapshot
```

来包装 rollback。

使用独立：

``` text
RollbackRequest
```

语义。

------------------------------------------------------------------------

# 109. RollbackRequest

建议：

``` text
RollbackRequest
├── rollbackRequestId
├── strategyId
├── currentChampionVersionId
├── targetPreviousChampionVersionId
├── expectedChampionRevision
├── rollbackPolicyId
├── reasonCode
├── requestedBy
├── requestedAt
├── status
├── approvedBy nullable
├── approvedAt nullable
├── executionId nullable
└── rowVersion
```

------------------------------------------------------------------------

# 110. Rollback Status

复用：

``` text
PENDING_APPROVAL
REJECTED
CANCELLED
EXECUTED
FAILED
STALE
```

无需新增 StrategyVersion status。

------------------------------------------------------------------------

# 111. Rollback Policy

建议独立：

``` text
ChampionRollbackPolicy
```

检查：

``` text
target was previously Champion
target immutable
runtime compatible
same Strategy
expected current Champion unchanged
human approval
```

------------------------------------------------------------------------

# 112. Emergency Does Not Mean Untracked

即使紧急 rollback：

``` text
human actor
reason code
timestamp
expected champion
execution hash
lifecycle event
```

都必须保存。

------------------------------------------------------------------------

# 113. Rollback Atomic Switch

与 promotion 相同：

``` text
current CHAMPION → RETIRED
target RETIRED → CHAMPION
strategy champion pointer update
championRevision += 1
```

同一 transaction。

------------------------------------------------------------------------

# 114. Rollback Event

发布：

``` text
ChampionRolledBackEvent
```

包含：

``` text
strategyId
fromChampionVersionId
toChampionVersionId
championRevision
rollbackRequestId
reasonCode
occurredAt
```

------------------------------------------------------------------------

# 115. Rollback Does Not Close Positions

Rollback 不自动：

``` text
close V2 positions
```

V2 已有 Position：

``` text
仍由 V2 ExitDefinition 管理
```

------------------------------------------------------------------------

# 116. Rollback Does Not Transfer Positions

禁止：

``` text
V2 Position.strategyVersionId = V1
```

------------------------------------------------------------------------

# 117. Multiple Generations of Open Positions

系统可能同时存在：

``` text
V1 RETIRED open Position
V2 RETIRED open Position
V3 CHAMPION open Position
```

这是合法状态。

------------------------------------------------------------------------

# 118. Position Limit Scope

05C 的 max positions / capital policy 仍按 Portfolio 当前 active
positions 计算。

Champion switch 不重置：

``` text
activePositionCount
```

------------------------------------------------------------------------

# 119. Capital Is Not Reset

Promotion/Rollback 不：

``` text
reset portfolio
reset realized PnL
reset available capital
create fresh capital
```

------------------------------------------------------------------------

# 120. Signal State for New Champion

04D/04C 规则：

新的 StrategyVersion 有独立：

``` text
Signal State scope
```

Champion switch 不复制旧 Champion Signal State。

------------------------------------------------------------------------

# 121. First Observation After Promotion

如果新 Champion 的 Live Signal State 尚无 baseline：

``` text
first observation establishes baseline
edge = NONE
```

包括初始 GREEN。

因此 promotion 不应因当前 GREEN 立即制造 BUY_TRIGGER。

------------------------------------------------------------------------

# 122. Shadow Signal State Is Not Live Signal State

Shadow run 中：

``` text
executionMode=SHADOW + runId
```

的 Signal State 不能复制到：

``` text
LIVE
```

------------------------------------------------------------------------

# 123. Champion Promotion Does Not Emit Trade Signal

`ChampionPromotedEvent`：

``` text
≠ BUY_TRIGGER
≠ TradingIntent
```

------------------------------------------------------------------------

# 124. Promotion During Market Recovery

Champion lifecycle 可以在：

``` text
market recovery
```

期间完成。

但新 Live BUY 仍由 05C：

``` text
MARKET_DATA_NOT_READY
RECONCILIATION_IN_PROGRESS
```

阻止。

------------------------------------------------------------------------

# 125. Promotion During No Capital

可以 promotion。

`NO_AVAILABLE_CAPITAL` 仍只阻止：

``` text
new BUY
```

不阻止 lifecycle switch。

------------------------------------------------------------------------

# 126. Promotion During Open Old Positions

允许。

不要求：

``` text
old Champion has zero positions
```

------------------------------------------------------------------------

# 127. Promotion During Pending Old Exit

允许。

旧 Version：

``` text
PENDING_EXIT
```

继续完成。

------------------------------------------------------------------------

# 128. Promotion During Pending Old Entry

这是风险边界。

如果旧 Champion 已有：

``` text
PENDING_ENTRY
```

Promotion 可以发生，但：

``` text
already admitted/submitted execution
```

属于已发生交易流程，不因 retirement 自动取消。

------------------------------------------------------------------------

# 129. Admitted vs Not Admitted

关键时间边界：

``` text
BUY Decision exists, no admission
→ after retirement, reject new admission

TradeAdmission already committed
→ execution may continue under old version
```

------------------------------------------------------------------------

# 130. Why Not Cancel Admitted Orders

自动取消可能：

``` text
create exchange ambiguity
break idempotency
create partial-fill inconsistencies
```

Order recovery 应由 Trading/Execution 规则处理。

------------------------------------------------------------------------

# 131. Champion Lifecycle History

建议 append-only：

``` text
ChampionLifecycleRecord
├── lifecycleRecordId
├── strategyId
├── sequence
├── eventType
├── fromVersionId nullable
├── toVersionId nullable
├── championRevision
├── sourceRequestType
├── sourceRequestId
├── actorId
├── reasonCode
├── occurredAt
├── recordHash
└── previousRecordHash nullable
```

------------------------------------------------------------------------

# 132. Lifecycle Event Type

``` text
PROMOTED
ROLLED_BACK
```

V1 不需要：

``` text
AUTO_DEMOTED
```

------------------------------------------------------------------------

# 133. Lifecycle Sequence

每个 Strategy：

``` text
1, 2, 3, ...
```

单调递增。

------------------------------------------------------------------------

# 134. Optional Hash Chain

推荐：

``` text
recordHash includes previousRecordHash
```

形成可审计 hash chain。

这不是数字签名，但可检测意外历史修改。

------------------------------------------------------------------------

# 135. No Hard Delete

以下不可 hard delete：

``` text
PromotionGateEvaluation
PromotionRequest
PromotionApproval
PromotionExecution
RollbackRequest
ChampionLifecycleRecord
```

------------------------------------------------------------------------

# 136. StrategyVersion No Hard Delete

被 Promotion Evidence、PromotionRequest 或 ChampionLifecycle 引用的
StrategyVersion：

``` text
禁止 hard delete
```

------------------------------------------------------------------------

# 137. Gate Reason Codes

建议：

``` text
PROMOTION_GATE_ELIGIBLE
PROMOTION_GATE_INELIGIBLE
PROMOTION_GATE_INDETERMINATE
PROMOTION_EVIDENCE_NOT_FOUND
PROMOTION_EVIDENCE_HASH_MISMATCH
PROMOTION_EVIDENCE_SCHEMA_UNSUPPORTED
PROMOTION_BACKTEST_EVIDENCE_REQUIRED
PROMOTION_WALK_FORWARD_EVIDENCE_REQUIRED
PROMOTION_ROBUSTNESS_EVIDENCE_REQUIRED
PROMOTION_ROBUSTNESS_NOT_PASSED
PROMOTION_SHADOW_EVIDENCE_REQUIRED
PROMOTION_SHADOW_NOT_PASSED
PROMOTION_COMPARATOR_REQUIRED
PROMOTION_STRATEGY_VERSION_NOT_SHADOW
PROMOTION_STRATEGY_ID_MISMATCH
PROMOTION_STRATEGY_DEFINITION_HASH_MISMATCH
PROMOTION_CONFIG_HASH_MISMATCH
PROMOTION_RUNTIME_REVISION_MISMATCH
PROMOTION_EVIDENCE_EXPIRED
PROMOTION_POLICY_NOT_FOUND
PROMOTION_POLICY_HASH_MISMATCH
```

------------------------------------------------------------------------

# 138. Workflow Reason Codes

建议：

``` text
PROMOTION_REQUEST_NOT_FOUND
PROMOTION_REQUEST_NOT_PENDING
PROMOTION_REQUEST_ALREADY_EXECUTED
PROMOTION_REQUEST_CANCELLED
PROMOTION_REQUEST_REJECTED
PROMOTION_REQUEST_STALE
PROMOTION_APPROVAL_ACTOR_NOT_ALLOWED
PROMOTION_APPROVAL_CONFLICT
PROMOTION_TARGET_STATUS_CHANGED
PROMOTION_EXPECTED_CHAMPION_CHANGED
PROMOTION_CHAMPION_CONFLICT
PROMOTION_ONE_CHAMPION_INVARIANT_VIOLATION
PROMOTION_EXECUTION_FAILED
PROMOTION_IDEMPOTENCY_CONFLICT
```

------------------------------------------------------------------------

# 139. Rollback Reason Codes

建议：

``` text
ROLLBACK_REQUEST_NOT_FOUND
ROLLBACK_TARGET_NOT_FOUND
ROLLBACK_TARGET_NOT_PREVIOUS_CHAMPION
ROLLBACK_TARGET_RUNTIME_INCOMPATIBLE
ROLLBACK_TARGET_STRATEGY_MISMATCH
ROLLBACK_EXPECTED_CHAMPION_CHANGED
ROLLBACK_APPROVAL_ACTOR_NOT_ALLOWED
ROLLBACK_REQUEST_STALE
ROLLBACK_EXECUTION_FAILED
```

Human business reasons：

``` text
ROLLBACK_LIVE_ANOMALY
ROLLBACK_OPERATIONAL_RISK
ROLLBACK_STRATEGY_REGRESSION
ROLLBACK_EXECUTION_ANOMALY
ROLLBACK_MANUAL_OTHER
```

------------------------------------------------------------------------

# 140. Promotion Policy Persistence

建议：

``` text
promotion_gate_policy
```

字段：

``` text
id UUID PRIMARY KEY
version VARCHAR NOT NULL UNIQUE
evidence_schema_version VARCHAR NOT NULL
policy_json JSONB NOT NULL
policy_hash VARCHAR NOT NULL UNIQUE
created_at TIMESTAMPTZ NOT NULL
immutable BOOLEAN NOT NULL
```

------------------------------------------------------------------------

# 141. Gate Evaluation Persistence

建议：

``` text
promotion_gate_evaluation
```

字段：

``` text
id UUID PRIMARY KEY
promotion_evidence_snapshot_id UUID NOT NULL
evidence_hash VARCHAR NOT NULL
strategy_id UUID NOT NULL
strategy_version_id UUID NOT NULL
promotion_gate_policy_id UUID NOT NULL
policy_hash VARCHAR NOT NULL
checks_json JSONB NOT NULL
status VARCHAR NOT NULL
primary_reason_code VARCHAR NOT NULL
reason_codes_json JSONB NOT NULL
evaluation_hash VARCHAR NOT NULL UNIQUE
evaluated_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 142. Promotion Request Persistence

建议：

``` text
promotion_request
```

字段：

``` text
id UUID PRIMARY KEY
strategy_id UUID NOT NULL
target_strategy_version_id UUID NOT NULL
promotion_evidence_snapshot_id UUID NOT NULL
evidence_hash VARCHAR NOT NULL
promotion_gate_evaluation_id UUID NOT NULL
gate_evaluation_hash VARCHAR NOT NULL
promotion_gate_policy_id UUID NOT NULL
policy_hash VARCHAR NOT NULL
expected_current_champion_version_id UUID NULL
expected_current_champion_revision BIGINT NOT NULL
request_status VARCHAR NOT NULL
requested_by VARCHAR NOT NULL
requested_at TIMESTAMPTZ NOT NULL
approved_by VARCHAR NULL
approved_at TIMESTAMPTZ NULL
rejected_by VARCHAR NULL
rejected_at TIMESTAMPTZ NULL
cancelled_by VARCHAR NULL
cancelled_at TIMESTAMPTZ NULL
executed_at TIMESTAMPTZ NULL
failure_reason_code VARCHAR NULL
row_version BIGINT NOT NULL
```

------------------------------------------------------------------------

# 143. Active Request Unique Index

PostgreSQL 推荐 partial unique index：

``` sql
CREATE UNIQUE INDEX uq_active_promotion_target
ON promotion_request(
    target_strategy_version_id,
    evidence_hash,
    policy_hash
)
WHERE request_status IN (
    'PENDING_APPROVAL',
    'APPROVED',
    'EXECUTING'
);
```

------------------------------------------------------------------------

# 144. Promotion Approval Persistence

建议：

``` text
promotion_approval
```

字段：

``` text
id UUID PRIMARY KEY
promotion_request_id UUID NOT NULL UNIQUE
actor_id VARCHAR NOT NULL
actor_type VARCHAR NOT NULL
approved_at TIMESTAMPTZ NOT NULL
request_core_hash VARCHAR NOT NULL
approval_comment TEXT NULL
approval_hash VARCHAR NOT NULL UNIQUE
```

------------------------------------------------------------------------

# 145. Promotion Execution Persistence

建议：

``` text
promotion_execution
```

字段：

``` text
id UUID PRIMARY KEY
promotion_request_id UUID NOT NULL UNIQUE
strategy_id UUID NOT NULL
target_strategy_version_id UUID NOT NULL
previous_champion_version_id UUID NULL
new_champion_version_id UUID NOT NULL
previous_champion_revision BIGINT NOT NULL
new_champion_revision BIGINT NOT NULL
evidence_hash VARCHAR NOT NULL
gate_evaluation_hash VARCHAR NOT NULL
approval_hash VARCHAR NOT NULL
executed_by VARCHAR NOT NULL
executed_at TIMESTAMPTZ NOT NULL
status VARCHAR NOT NULL
reason_codes_json JSONB NOT NULL
execution_hash VARCHAR NOT NULL UNIQUE
```

------------------------------------------------------------------------

# 146. Rollback Persistence

建议：

``` text
champion_rollback_request
champion_rollback_execution
```

与 Promotion 分表，避免把：

``` text
research promotion
```

和：

``` text
operational rollback
```

混成一个含糊 action。

------------------------------------------------------------------------

# 147. Lifecycle Persistence

建议：

``` text
champion_lifecycle_record
```

字段：

``` text
id UUID PRIMARY KEY
strategy_id UUID NOT NULL
sequence BIGINT NOT NULL
event_type VARCHAR NOT NULL
from_version_id UUID NULL
to_version_id UUID NOT NULL
champion_revision BIGINT NOT NULL
source_request_type VARCHAR NOT NULL
source_request_id UUID NOT NULL
actor_id VARCHAR NOT NULL
reason_code VARCHAR NOT NULL
occurred_at TIMESTAMPTZ NOT NULL
previous_record_hash VARCHAR NULL
record_hash VARCHAR NOT NULL
UNIQUE(strategy_id, sequence)
UNIQUE(strategy_id, champion_revision)
UNIQUE(record_hash)
```

------------------------------------------------------------------------

# 148. Strategy Table Extension

如 04D 尚未持久化：

``` text
strategy.champion_version_id UUID NULL
strategy.champion_revision BIGINT NOT NULL DEFAULT 0
```

------------------------------------------------------------------------

# 149. Foreign Key Policy

关键 refs：

``` text
PromotionRequest → Strategy
PromotionRequest → StrategyVersion
PromotionRequest → PromotionEvidenceSnapshot
PromotionRequest → GateEvaluation
PromotionExecution → PromotionRequest
LifecycleRecord → Strategy
```

不得使用软字符串替代已有 UUID identity。

------------------------------------------------------------------------

# 150. Transaction Isolation

Champion Switch 至少要求：

``` text
row-level lock + unique constraint
```

不强制整个数据库 SERIALIZABLE。

------------------------------------------------------------------------

# 151. Deadlock Avoidance

统一锁顺序：

``` text
Strategy
→ current Champion StrategyVersion
→ target StrategyVersion
→ PromotionRequest
```

或实现中选择另一固定顺序，但必须全路径一致。

------------------------------------------------------------------------

# 152. Optimistic Request Version

PromotionRequest 使用：

``` text
rowVersion
```

防止：

``` text
approve
reject
cancel
```

并发覆盖。

------------------------------------------------------------------------

# 153. Promotion Service Boundary

建议：

``` text
evolution.api
evolution.application
evolution.domain
evolution.internal
```

Promotion workflow 归：

``` text
evolution
```

------------------------------------------------------------------------

# 154. Strategy Ownership

StrategyVersion status / Champion pointer 的 authoritative mutation 归：

``` text
strategy
```

------------------------------------------------------------------------

# 155. No Cross-Module Repository Access

`evolution` 禁止：

``` text
strategy.internal.StrategyVersionRepository
```

------------------------------------------------------------------------

# 156. Strategy Public Command API

建议 `strategy.api` 提供：

``` text
GetStrategyLifecycleQuery
GetChampionQuery
ValidateChampionSwitchCommand
ExecuteChampionSwitchCommand
ValidateChampionRollbackCommand
ExecuteChampionRollbackCommand
```

------------------------------------------------------------------------

# 157. Atomicity Across Modules

Modular Monolith 同一 PostgreSQL 可通过：

``` text
strategy application facade
```

在调用方 transaction 中参与本地事务。

但不要暴露 repository。

------------------------------------------------------------------------

# 158. Preferred Orchestration

建议：

``` text
evolution.application.PromotionApplicationService
```

负责：

``` text
Gate
Request
Approval
Audit
```

调用：

``` text
strategy.api.StrategyLifecycleFacade
```

执行受控 Champion Switch。

------------------------------------------------------------------------

# 159. StrategyLifecycleFacade

建议：

``` java
public interface StrategyLifecycleFacade {

    ChampionLifecycleSnapshot getLifecycle(UUID strategyId);

    ChampionSwitchResult promote(
        PromoteChampionCommand command
    );

    ChampionSwitchResult rollback(
        RollbackChampionCommand command
    );
}
```

------------------------------------------------------------------------

# 160. PromoteChampionCommand

至少：

``` text
strategyId
targetStrategyVersionId
expectedCurrentChampionVersionId
expectedCurrentChampionRevision
promotionRequestId
actorId
evidenceHash
gateEvaluationHash
approvalHash
occurredAt
```

------------------------------------------------------------------------

# 161. Strategy Module Revalidates

即使 evolution 已检查，strategy module 仍必须保护自身 invariant：

``` text
target belongs to strategy
target SHADOW for normal promotion
expected champion matches
one Champion
```

------------------------------------------------------------------------

# 162. Do Not Trust Caller for Status

`strategy` 必须从自己的 authoritative persistence 读取：

``` text
current status
current champion
```

------------------------------------------------------------------------

# 163. Public Query --- Champion

建议：

``` text
ChampionSnapshot
├── strategyId
├── championVersionId nullable
├── championRevision
├── strategyDefinitionHash nullable
├── configSnapshotId nullable
├── configHash nullable
└── resolvedAt
```

------------------------------------------------------------------------

# 164. Champion Resolution Does Not Return Mutable Entity

Public API 返回：

``` text
immutable DTO
```

不泄漏 JPA/jOOQ persistence record。

------------------------------------------------------------------------

# 165. Event Contracts

建议 public events：

``` text
ChampionPromotedEvent
ChampionRolledBackEvent
PromotionRequestCreatedEvent
PromotionRequestRejectedEvent
PromotionRequestCancelledEvent
PromotionRequestStaleEvent
```

------------------------------------------------------------------------

# 166. Event Payload Minimalism

Event 不塞：

``` text
entire evidence JSON
entire strategy definition
all metrics
```

只带 identity/hash + lifecycle facts。

------------------------------------------------------------------------

# 167. Audit Query

建议：

``` text
GetPromotionRequestQuery
ListPromotionRequestsQuery
GetPromotionGateEvaluationQuery
GetChampionLifecycleQuery
GetRollbackRequestQuery
```

------------------------------------------------------------------------

# 168. Create Gate Evaluation API

建议：

``` text
EvaluatePromotionGateCommand
```

输入：

``` text
promotionEvidenceSnapshotId
promotionGatePolicyId
```

------------------------------------------------------------------------

# 169. Create Promotion Request API

建议：

``` text
CreatePromotionRequestCommand
```

输入：

``` text
promotionGateEvaluationId
actor
```

Application 从 Evaluation 反查 Target/Evidence/Policy。

不得让客户端重新提交 hash 值作为事实来源。

------------------------------------------------------------------------

# 170. Approve API

建议：

``` text
ApprovePromotionCommand
├── promotionRequestId
├── actor
├── commandId
└── comment nullable
```

------------------------------------------------------------------------

# 171. Reject API

``` text
RejectPromotionCommand
├── promotionRequestId
├── actor
├── reasonCode
└── comment nullable
```

------------------------------------------------------------------------

# 172. Cancel API

``` text
CancelPromotionRequestCommand
├── promotionRequestId
├── actor
├── reasonCode
└── comment nullable
```

------------------------------------------------------------------------

# 173. Rollback API

建议：

``` text
CreateChampionRollbackRequestCommand
ApproveChampionRollbackCommand
RejectChampionRollbackCommand
CancelChampionRollbackCommand
```

------------------------------------------------------------------------

# 174. No Generic Status Mutation API

禁止：

``` text
PATCH /strategy-version/{id}/status
```

把任意状态改成 CHAMPION/RETIRED。

Champion lifecycle 只能走专用 use case。

------------------------------------------------------------------------

# 175. Frontend --- Promotion Gate

Strategy Version 页面展示：

``` text
Promotion Evidence
Gate Policy version/hash
Gate Evaluation status
all Gate checks
evidence lineage
evidence age
runtime revision
current Champion
target version
```

------------------------------------------------------------------------

# 176. Frontend --- Request Creation

只有：

``` text
Gate = ELIGIBLE
Target = SHADOW
```

显示：

``` text
Create Promotion Request
```

------------------------------------------------------------------------

# 177. Frontend --- Approval Confirmation

审批前明确展示：

``` text
Strategy
Current Champion
Target Version
Evidence Hash
Gate Policy
Gate Evaluation
Expected Champion Revision
Impact:
  old Champion will become RETIRED
  target will become CHAMPION
  existing positions will NOT migrate
  Live trading will NOT be automatically enabled
```

------------------------------------------------------------------------

# 178. No Dark Pattern

不要把：

``` text
Approve & Promote
```

设计成默认自动点击。

必须显式用户动作。

------------------------------------------------------------------------

# 179. Frontend --- Stale Request

若 expected Champion 改变：

``` text
STALE
```

UI 禁用 approve，并提示：

``` text
Create a new request against the current Champion state.
```

------------------------------------------------------------------------

# 180. Frontend --- Champion History

展示：

``` text
sequence
time
PROMOTED / ROLLED_BACK
from version
to version
actor
reason
evidence/request refs
championRevision
recordHash
```

------------------------------------------------------------------------

# 181. Frontend --- Old Open Positions

Champion detail 可以显示：

``` text
open positions by originating StrategyVersion
```

帮助用户理解：

``` text
Champion switch does not migrate positions
```

------------------------------------------------------------------------

# 182. Frontend --- Rollback

Rollback UI 只能选择：

``` text
previously Champion immutable versions
```

并明确：

``` text
rollback will not close current Champion positions
rollback will not migrate positions
rollback will not automatically enable/disable Live
```

------------------------------------------------------------------------

# 183. Security Boundary

10A 需要 application-level actor context。

具体：

``` text
authentication provider
RBAC product
SSO
```

可由后续 security spec 细化。

但 domain 必须要求：

``` text
actor identity
actor type
authorization result
```

------------------------------------------------------------------------

# 184. Authorization Hook

建议：

``` text
PromotionAuthorizationService
```

Public semantic：

``` text
canRequestPromotion
canApprovePromotion
canRejectPromotion
canCancelPromotion
canRequestRollback
canApproveRollback
```

------------------------------------------------------------------------

# 185. No Self-Approval Policy V1

V1 是否允许：

``` text
requester == approver
```

必须显式配置。

推荐生产默认：

``` text
requireDistinctRequesterAndApprover = true
```

但本地开发环境可通过 policy 放宽。

------------------------------------------------------------------------

# 186. ApprovalPolicy

建议：

``` text
PromotionApprovalPolicy
├── requiredHumanApprovals
├── requireDistinctRequesterAndApprover
├── requireDistinctApprovers
└── approvalExpiry nullable
```

------------------------------------------------------------------------

# 187. V1 Approval Count

为了保持实现边界，正式 V1 支持：

``` text
requiredHumanApprovals = 1
```

Schema 可为未来多审批预留，但不要在 V1 实现复杂 quorum engine。

------------------------------------------------------------------------

# 188. Production Default

推荐 production profile：

``` text
requiredHumanApprovals = 1
requireDistinctRequesterAndApprover = true
```

------------------------------------------------------------------------

# 189. Local Development Default

可：

``` text
requireDistinctRequesterAndApprover = false
```

但仍必须是显式 Human actor。

------------------------------------------------------------------------

# 190. Approval Expiry

若配置：

``` text
approvalExpiry
```

Approval 和 execution 同事务的 V1 中通常不产生窗口。

未来异步多审批才实际使用。

------------------------------------------------------------------------

# 191. Authorization Is Not Evidence

用户有权限：

``` text
≠ Gate eligible
```

Gate eligible：

``` text
≠ user authorized
```

两个条件都必须满足。

------------------------------------------------------------------------

# 192. Observability

建议：

``` text
qsp_promotion_gate_evaluations_total{status}
qsp_promotion_requests_total{status}
qsp_promotion_approvals_total{result}
qsp_champion_switch_total{result}
qsp_champion_rollback_total{result}
qsp_promotion_stale_requests_total{reason}
qsp_promotion_gate_duration
qsp_champion_switch_duration
```

------------------------------------------------------------------------

# 193. No High-Cardinality Tags

禁止：

``` text
strategyId
strategyVersionId
promotionRequestId
actorId
evidenceHash
```

作为 metric tag。

------------------------------------------------------------------------

# 194. Structured Logs

建议：

``` text
strategyId
targetStrategyVersionId
previousChampionVersionId
promotionRequestId
promotionGateEvaluationId
promotionExecutionId
policyHash
evidenceHash
gateEvaluationHash
championRevision
actorId
reasonCode
```

------------------------------------------------------------------------

# 195. Secrets

日志不得包含：

``` text
API key
exchange secret
session token
authorization token
```

------------------------------------------------------------------------

# 196. Test --- Gate Requires Evidence

无 PromotionEvidenceSnapshot。

断言：

``` text
INELIGIBLE
PROMOTION_EVIDENCE_NOT_FOUND
```

或 command validation failure，按 API 层设计保持一致。

------------------------------------------------------------------------

# 197. Test --- Evidence Hash Mismatch

Evidence row 与 canonical hash 不一致。

断言：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 198. Test --- Target Must Be Shadow

Target = CANDIDATE。

断言：

``` text
INELIGIBLE
PROMOTION_STRATEGY_VERSION_NOT_SHADOW
```

------------------------------------------------------------------------

# 199. Test --- Shadow Fail

PromotionEvidence 中 ShadowEvaluation=FAIL。

断言 Gate：

``` text
INELIGIBLE
```

------------------------------------------------------------------------

# 200. Test --- Shadow Indeterminate

ShadowEvaluation=INDETERMINATE。

断言 Gate：

``` text
INELIGIBLE or INDETERMINATE
```

正式 V1 采用：

``` text
INELIGIBLE
```

因为 required evidence 未达到 PASS；若 source integrity 本身损坏则
INDETERMINATE。

------------------------------------------------------------------------

# 201. Test --- Missing Walk-Forward

Policy requireWalkForwardEvidence=true。

缺失。

断言：

``` text
INELIGIBLE
```

------------------------------------------------------------------------

# 202. Test --- Robustness Fail

required robustness evaluation exists but FAIL。

断言：

``` text
INELIGIBLE
```

------------------------------------------------------------------------

# 203. Test --- Comparator Required

Policy requireComparator=true。

Evidence 无 Comparator。

断言：

``` text
INELIGIBLE
```

------------------------------------------------------------------------

# 204. Test --- Runtime Revision Match

Evidence revision A，current runtime A。

PASS check。

------------------------------------------------------------------------

# 205. Test --- Runtime Revision Mismatch

Evidence A，current B。

strict policy：

``` text
INELIGIBLE
```

------------------------------------------------------------------------

# 206. Test --- Definition Hash Match

Evidence definition hash 与 target 相同。

PASS。

------------------------------------------------------------------------

# 207. Test --- Definition Hash Corruption

不一致。

断言：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 208. Test --- Config Hash Match

一致 PASS。

------------------------------------------------------------------------

# 209. Test --- Config Hash Mismatch

不一致 INDETERMINATE。

------------------------------------------------------------------------

# 210. Test --- Evidence Age

FixedQspClock。

验证 boundary：

``` text
age == max → valid
age > max → expired
```

------------------------------------------------------------------------

# 211. Test --- Gate Determinism

相同 Evidence + Policy，不同 evaluatedAt/UUID。

断言：

``` text
same evaluationHash
same status
same checks
```

------------------------------------------------------------------------

# 212. Test --- Gate Does Not Promote

执行 Gate Evaluation。

断言：

``` text
StrategyVersion.status unchanged
```

------------------------------------------------------------------------

# 213. Test --- Ineligible Cannot Create Request

Gate=INELIGIBLE。

CreatePromotionRequest 被拒绝。

------------------------------------------------------------------------

# 214. Test --- Indeterminate Cannot Create Request

Gate=INDETERMINATE。

被拒绝。

------------------------------------------------------------------------

# 215. Test --- Eligible Creates Pending Request

Gate=ELIGIBLE。

断言：

``` text
PENDING_APPROVAL
```

------------------------------------------------------------------------

# 216. Test --- Request Freezes Evidence

创建 Request 后生成新 Evidence。

旧 Request evidence id/hash 不变。

------------------------------------------------------------------------

# 217. Test --- Request Freezes Policy

创建 Request 后创建新 Policy version。

旧 Request policy id/hash 不变。

------------------------------------------------------------------------

# 218. Test --- Request Captures Champion

当前 Champion=V1 revision=3。

Request 保存：

``` text
V1
3
```

------------------------------------------------------------------------

# 219. Test --- Human Approval Required

不调用 approve。

即使 Gate ELIGIBLE，Target 仍 SHADOW。

------------------------------------------------------------------------

# 220. Test --- AI Approval Rejected

actorType=AI。

断言：

``` text
PROMOTION_APPROVAL_ACTOR_NOT_ALLOWED
```

------------------------------------------------------------------------

# 221. Test --- System Approval Rejected

actorType=SYSTEM。

同样拒绝。

------------------------------------------------------------------------

# 222. Test --- Human Approval

合法 Human actor。

完成 approve-and-execute。

------------------------------------------------------------------------

# 223. Test --- Distinct Approver

production policy：

``` text
requester == approver
```

断言拒绝。

------------------------------------------------------------------------

# 224. Test --- Local Same Actor

dev policy允许 same actor。

断言可执行。

------------------------------------------------------------------------

# 225. Test --- First Champion

Strategy 无 Champion。

Target SHADOW。

执行后：

``` text
target=CHAMPION
championVersionId=target
championRevision=1
```

------------------------------------------------------------------------

# 226. Test --- Champion Replacement

V1 CHAMPION，V2 SHADOW。

执行：

``` text
V1=RETIRED
V2=CHAMPION
```

------------------------------------------------------------------------

# 227. Test --- Atomic Failure

在 target update 前/后模拟异常。

断言 transaction rollback 后：

``` text
V1 still CHAMPION
V2 still SHADOW
champion pointer unchanged
```

------------------------------------------------------------------------

# 228. Test --- One Champion Constraint

直接尝试插入第二 CHAMPION。

DB partial unique index 拒绝。

------------------------------------------------------------------------

# 229. Test --- Champion Pointer Consistency

成功 switch 后 pointer/status 一致。

------------------------------------------------------------------------

# 230. Test --- Champion Revision

每次成功 switch：

``` text
+1
```

失败不增加。

------------------------------------------------------------------------

# 231. Test --- Old Position Unchanged

V1 Position 在 promotion 前后：

``` text
strategyVersionId = V1
```

------------------------------------------------------------------------

# 232. Test --- Old Position Exit Allowed

V1 RETIRED 后：

``` text
CLOSE_POSITION
```

eligibility 可通过。

------------------------------------------------------------------------

# 233. Test --- Old Version New Buy Rejected

V1 RETIRED 的新：

``` text
OPEN_POSITION
```

被：

``` text
STRATEGY_NOT_EXECUTABLE
```

拒绝。

------------------------------------------------------------------------

# 234. Test --- In-Flight Evaluation

Evaluation 在 switch 前绑定 V1。

switch 后完成仍记录：

``` text
strategyVersionId=V1
```

------------------------------------------------------------------------

# 235. Test --- Pre-Admission Old BUY

V1 BUY Decision 未 admission。

promotion 后 admission。

断言 rejected。

------------------------------------------------------------------------

# 236. Test --- Already Admitted Old BUY

V1 admission 已 committed。

promotion 后 execution 继续，不自动取消。

------------------------------------------------------------------------

# 237. Test --- New Champion Signal Baseline

V2 首次 Live Signal=GREEN。

断言：

``` text
edge=NONE
```

------------------------------------------------------------------------

# 238. Test --- Shadow State Not Copied

V2 Shadow Signal State=RED。

promotion 后 Live state 仍独立。

------------------------------------------------------------------------

# 239. Test --- Promotion Emits No TradingIntent

ChampionPromotedEvent 不产生 BUY/SELL Intent。

------------------------------------------------------------------------

# 240. Test --- Promotion During No Capital

availableCapital=0。

promotion 可成功。

新 BUY 仍被 NO_AVAILABLE_CAPITAL 拒绝。

------------------------------------------------------------------------

# 241. Test --- Promotion During Market Recovery

promotion 可成功。

Live BUY 仍受 readiness 限制。

------------------------------------------------------------------------

# 242. Test --- Concurrent Same Request Approval

两个线程 approve 同 Request。

断言：

``` text
one logical PromotionExecution
one championRevision increment
```

------------------------------------------------------------------------

# 243. Test --- Concurrent V2/V3 Requests

两 Request 都 expected V1。

一个成功后另一个：

``` text
STALE
```

------------------------------------------------------------------------

# 244. Test --- Expected Champion Changed

Request expected V1。

当前已 V3。

approve：

``` text
STALE
```

不切换。

------------------------------------------------------------------------

# 245. Test --- Target Status Changed

Target 从 SHADOW 被合法改为 RETIRED。

approve：

``` text
STALE
```

------------------------------------------------------------------------

# 246. Test --- Runtime Changed After Request

strict policy。

Request 创建时 revision A，审批时 B。

断言：

``` text
STALE
```

------------------------------------------------------------------------

# 247. Test --- Evidence Expired After Request

创建时未过期，审批时已过期。

断言：

``` text
STALE
```

------------------------------------------------------------------------

# 248. Test --- Reject

PENDING_APPROVAL → REJECTED。

Target 仍 SHADOW。

------------------------------------------------------------------------

# 249. Test --- Cancel

PENDING_APPROVAL → CANCELLED。

Target 仍 SHADOW。

------------------------------------------------------------------------

# 250. Test --- Cannot Approve Rejected

拒绝后 approve。

断言失败，无 switch。

------------------------------------------------------------------------

# 251. Test --- Cannot Approve Cancelled

同理。

------------------------------------------------------------------------

# 252. Test --- Cannot Cancel Executed

EXECUTED 后 cancel 被拒绝。

------------------------------------------------------------------------

# 253. Test --- Duplicate Approve HTTP Retry

同 commandId 重试。

返回相同 logical execution。

------------------------------------------------------------------------

# 254. Test --- No Duplicate Event

幂等重试不创建第二个 logical ChampionPromotedEvent。

Outbox delivery 可重复，但 event identity 相同。

------------------------------------------------------------------------

# 255. Test --- Cache Failure

DB promotion commit 成功，cache invalidation 失败。

断言 authoritative Champion 仍是新版本。

------------------------------------------------------------------------

# 256. Test --- Stale Cache Safety

Runtime cache 返回 old Champion V1。

Trading admission authoritative check 发现 V1 RETIRED。

断言不能开新 Position。

------------------------------------------------------------------------

# 257. Test --- Rollback Target Was Champion

V1 曾 Champion，现 RETIRED。

允许创建 rollback request。

------------------------------------------------------------------------

# 258. Test --- Rollback Never-Champion Target

V0 从未 Champion。

拒绝 rollback target。

------------------------------------------------------------------------

# 259. Test --- Rollback Same Strategy

其他 Strategy Version 不可作为 target。

------------------------------------------------------------------------

# 260. Test --- Rollback Runtime Compatibility

旧 V1 与当前 Runtime 不兼容。

Rollback Gate 拒绝。

------------------------------------------------------------------------

# 261. Test --- Rollback Human Approval

无 Human approval 不执行。

------------------------------------------------------------------------

# 262. Test --- Rollback Atomic Switch

V2 CHAMPION，V1 RETIRED。

rollback 后：

``` text
V2 RETIRED
V1 CHAMPION
revision +1
```

------------------------------------------------------------------------

# 263. Test --- Rollback Keeps V2 Positions

V2 Position 不迁移、不关闭。

------------------------------------------------------------------------

# 264. Test --- Rollback Keeps V1 Old Positions

V1 原有 Position 仍绑定 V1。

------------------------------------------------------------------------

# 265. Test --- Rollback New V1 Buys

rollback commit 后新的 evaluation 可使用 V1。

------------------------------------------------------------------------

# 266. Test --- Rollback Does Not Enable Live

LIVE_TRADING_ENABLED=false。

rollback 后仍 false。

------------------------------------------------------------------------

# 267. Test --- Lifecycle Sequence

Promotion / Promotion / Rollback：

``` text
sequence 1,2,3
```

------------------------------------------------------------------------

# 268. Test --- Lifecycle Revision

Lifecycle championRevision 与 Strategy championRevision 一致。

------------------------------------------------------------------------

# 269. Test --- Lifecycle Hash Chain

修改历史 record 内容。

hash chain verification 失败。

------------------------------------------------------------------------

# 270. Test --- No Hard Delete

尝试删除被引用 Evidence/Request/Version。

数据库/application 拒绝。

------------------------------------------------------------------------

# 271. Test --- Promotion Transaction No External Call

架构测试确保 promotion transaction 不依赖 Binance/AI gateway。

------------------------------------------------------------------------

# 272. Test --- No Generic Champion Status Mutation

API/architecture 不存在可绕过 workflow 的 public：

``` text
setStatus(CHAMPION)
```

------------------------------------------------------------------------

# 273. Test --- Strategy Module Protects Invariant

直接通过 `StrategyLifecycleFacade` 提交非法 target。

strategy module 自己拒绝。

------------------------------------------------------------------------

# 274. Test --- Module Boundary

`evolution` 不访问：

``` text
strategy.internal
```

------------------------------------------------------------------------

# 275. Test --- Event After Commit

transaction rollback 时：

``` text
no committed ChampionPromotedEvent
```

------------------------------------------------------------------------

# 276. Test --- Event Consumer Idempotency

重复 delivery 不造成 Live activation 或第二次 switch。

------------------------------------------------------------------------

# 277. Test --- PostgreSQL Constraint

Testcontainers 验证 partial unique index。

------------------------------------------------------------------------

# 278. Test --- Request Optimistic Lock

approve 与 reject 并发。

只能一个 terminal path 成功。

------------------------------------------------------------------------

# 279. Test --- Deadlock Discipline

并发多 Strategy promotion 不互相不必要阻塞。

同 Strategy 请求按统一 lock order 完成/冲突。

------------------------------------------------------------------------

# 280. Test --- Big Evidence Not Copied

Promotion event 不包含完整 PromotionEvidence JSON。

------------------------------------------------------------------------

# 281. Test --- Actor Audit

成功 promotion 可追踪：

``` text
requester
approver
executor
```

V1 approve-and-execute 中 approver/executor 可同 actor。

------------------------------------------------------------------------

# 282. Test --- Comment Not Gate Input

修改 rejection/approval comment 不改变 GateEvaluationHash。

------------------------------------------------------------------------

# 283. Test --- Policy Immutable

已创建 PromotionGatePolicy 不可修改。

------------------------------------------------------------------------

# 284. Test --- New Policy Version

新 rule 创建新 policyHash。

旧 Request 仍引用旧 policy。

------------------------------------------------------------------------

# 285. Test --- Request Core Hash

修改 immutable core 任一字段：

``` text
requestCoreHash changes
```

------------------------------------------------------------------------

# 286. Test --- Approval Hash

Approval 绑定 requestCoreHash。

不能把 Approval 移用到另一个 Request。

------------------------------------------------------------------------

# 287. Test --- Execution Hash

相同 committed lifecycle facts 产生稳定 executionHash。

------------------------------------------------------------------------

# 288. Test --- QspClock

FixedQspClock 可确定：

``` text
requestedAt
approvedAt
executedAt
```

Domain/Application 不直接调用系统时间。

------------------------------------------------------------------------

# 289. Test --- Frontend Stale Safety

STALE Request 不显示可执行 approve action。

------------------------------------------------------------------------

# 290. Test --- Frontend Impact Disclosure

Approval confirmation 展示：

``` text
old → RETIRED
target → CHAMPION
positions not migrated
Live not automatically enabled
```

------------------------------------------------------------------------

# 291. Architecture Tests

至少：

``` text
evolution does not access strategy.internal
evolution does not access trading.internal
PromotionGateEvaluator has no repository dependency
PromotionGateEvaluator has no Binance dependency
PromotionGateEvaluator has no AI dependency
StrategyLifecycle domain has no exchange dependency
no public generic StrategyVersion status setter
Champion switch only through StrategyLifecycleFacade
```

------------------------------------------------------------------------

# 292. PostgreSQL Testcontainers

至少覆盖：

``` text
one Champion partial unique index
first Champion transaction
Champion replacement transaction
transaction rollback atomicity
active PromotionRequest uniqueness
approval uniqueness
execution uniqueness
optimistic locking
concurrent V2/V3 requests
championRevision
lifecycle sequence uniqueness
lifecycle revision uniqueness
rollback atomicity
outbox after-commit persistence
foreign key retention
```

------------------------------------------------------------------------

# 293. Implementation Tasks

## Task 1 --- Promotion Gate Domain

实现：

``` text
PromotionGatePolicy
PromotionGateCheck
PromotionGateEvaluation
PromotionGateStatus
reason codes
```

## Task 2 --- Promotion Gate Evaluator

实现 pure deterministic：

``` java
PromotionGateEvaluationResult evaluate(
    PromotionEvidenceSnapshot evidence,
    PromotionGatePolicy policy
);
```

动态 runtime revision resolver 应在 Application 形成明确 input snapshot
后传入 evaluator，避免 pure evaluator 直接查环境。

## Task 3 --- Policy Persistence

Flyway + jOOQ：

``` text
promotion_gate_policy
promotion_gate_evaluation
```

## Task 4 --- Promotion Request Aggregate

实现状态机：

``` text
PENDING_APPROVAL
→ EXECUTED
→ REJECTED
→ CANCELLED
→ STALE
```

其中成功 approve-and-execute 可内部经过 APPROVED/EXECUTING。

## Task 5 --- Actor / Approval

实现：

``` text
PromotionActor
PromotionApproval
PromotionApprovalPolicy
PromotionAuthorizationService
```

## Task 6 --- Request Core Hash

实现 deterministic canonical hash。

## Task 7 --- Final Revalidation

实现 59\~69 节。

## Task 8 --- Strategy Champion Pointer

如尚未存在，增加：

``` text
championVersionId
championRevision
```

## Task 9 --- DB One-Champion Constraint

实现 partial unique index。

## Task 10 --- StrategyLifecycleFacade

通过 Public API 封装所有 CHAMPION mutation。

## Task 11 --- Atomic Promotion

实现：

``` text
old CHAMPION → RETIRED
target SHADOW → CHAMPION
pointer/revision
execution/audit/outbox
```

## Task 12 --- In-Flight Safety

确认 05C：

``` text
RETIRED cannot OPEN_POSITION
RETIRED may CLOSE own Position
```

测试与必要补丁。

## Task 13 --- Lifecycle History

实现 append-only：

``` text
ChampionLifecycleRecord
```

及可选 hash chain。

## Task 14 --- Idempotency

实现 commandId / request / execution 唯一性。

## Task 15 --- Stale Request Detection

实现 expected Champion / revision / runtime / evidence age checks。

## Task 16 --- Reject / Cancel

实现 terminal workflow 与审计。

## Task 17 --- Rollback Domain

实现：

``` text
ChampionRollbackPolicy
RollbackRequest
RollbackExecution
```

## Task 18 --- Atomic Rollback

只允许 previously Champion immutable Version：

``` text
current → RETIRED
target → CHAMPION
```

## Task 19 --- Public Events

实现：

``` text
ChampionPromotedEvent
ChampionRolledBackEvent
PromotionRequest...
```

使用 transactional outbox / 项目统一 after-commit 机制。

## Task 20 --- Cache Invalidation

Champion cache 可选；若使用，确保 DB authoritative + stale-cache
safety。

## Task 21 --- Public APIs

实现：

``` text
EvaluatePromotionGate
CreatePromotionRequest
ApprovePromotion
RejectPromotion
CancelPromotion
Get/List Promotion
GetChampionLifecycle
Create/Approve/Reject/Cancel Rollback
```

## Task 22 --- Frontend

实现 175\~182 节。

## Task 23 --- Observability

实现 192\~195 节。

## Task 24 --- Tests

完成 196\~292 节。

------------------------------------------------------------------------

# 294. Acceptance Criteria

完成本规格后必须满足：

1.  Promotion Evidence 与 Gate Evaluation 分离。
2.  Gate Evaluation 与 Promotion Request 分离。
3.  Promotion Request 与 Human Approval 分离。
4.  Human Approval 与 Champion Switch 语义分离。
5.  Champion Switch 与 Live Activation 分离。
6.  CHAMPION 不表示 guaranteed profitable。
7.  CHAMPION 不表示 Live enabled。
8.  CHAMPION 不表示 account reconciled。
9.  继续使用 DRAFT/CANDIDATE/SHADOW/CHAMPION/RETIRED。
10. 普通 promotion 只允许 SHADOW→CHAMPION。
11. DRAFT→CHAMPION 禁止。
12. CANDIDATE→CHAMPION 禁止。
13. old CHAMPION→RETIRED 与 new SHADOW→CHAMPION 原子完成。
14. RETIRED 不可打开新 Position。
15. RETIRED 可继续管理自己的 Position。
16. Champion switch 不修改 Position.strategyVersionId。
17. Existing Position 继续使用 originating ExitDefinition。
18. 新 evaluation 在开始时解析 Champion。
19. in-flight evaluation 不切换 StrategyVersion。
20. 旧版本 pre-admission BUY 在 retirement 后被拒绝。
21. 旧版本 SELL 仍可关闭自己的 Position。
22. 已 committed TradeAdmission 不因 promotion 自动取消。
23. Champion 唯一性 scope 为 strategyId。
24. 每 Strategy 最多一个 Champion。
25. Strategy 可以暂时没有 Champion。
26. 首次 promotion 支持 null previous Champion。
27. Gate 只读取 immutable PromotionEvidenceSnapshot。
28. Request 固定 evidence id/hash。
29. Request 固定 target StrategyVersion。
30. Request 固定 definition/config/runtime identity。
31. 新 evidence 不修改旧 Request。
32. 使用新 evidence 必须新 Request。
33. PromotionGatePolicy versioned。
34. PromotionGatePolicy immutable。
35. Gate 不重新计算 Backtest formulas。
36. Gate 不重新计算 Walk-Forward formulas。
37. Gate 不重新计算 Shadow metrics。
38. Gate 可要求 Backtest evidence。
39. Gate 可要求 Walk-Forward evidence。
40. Gate 可要求 robustness pass。
41. Gate 可要求 Shadow evidence。
42. Gate 可要求 Shadow PASS。
43. Gate 可配置 Comparator requirement。
44. Gate 可配置 evidence age。
45. Gate 可配置 runtime revision match。
46. Gate 检查 definition hash。
47. Gate 检查 config hash。
48. Gate status 支持 ELIGIBLE。
49. Gate status 支持 INELIGIBLE。
50. Gate status 支持 INDETERMINATE。
51. ELIGIBLE 不等于 approved。
52. ELIGIBLE 不等于 promoted。
53. ELIGIBLE 不等于 Live enabled。
54. 明确 policy failure → INELIGIBLE。
55. integrity/hash failure → INDETERMINATE。
56. Gate checks typed。
57. Gate check 支持 PASS。
58. Gate check 支持 FAIL。
59. Gate check 支持 INDETERMINATE。
60. Gate check 支持 NOT_APPLICABLE。
61. GateEvaluation immutable。
62. GateEvaluationHash deterministic。
63. UUID 不进入 GateEvaluationHash。
64. evaluatedAt 不进入 GateEvaluationHash。
65. pure Gate 不读取 current Champion 动态状态。
66. pure Gate 不读取 exchange state。
67. pure Gate 不读取 Live switch。
68. PromotionRequest immutable core。
69. Request status 支持 PENDING_APPROVAL。
70. Request status 支持 REJECTED。
71. Request status 支持 CANCELLED。
72. Request status 支持 STALE。
73. Request status 支持 EXECUTED。
74. 只有 ELIGIBLE Gate 可创建审批 Request。
75. Request 创建时 snapshot current Champion。
76. Request 保存 expected champion revision。
77. 并发请求可通过 expected Champion 检测 stale。
78. 同 target/evidence/policy 只允许一个 active Request。
79. V1 Champion promotion 必须 explicit Human Approval。
80. AI 不能 approve。
81. SYSTEM 不能 auto-approve。
82. Shadow completion 不能 auto-approve。
83. scheduled job 不能 auto-approve。
84. Actor identity 可审计。
85. Actor type 可审计。
86. Approval 绑定精确 Request。
87. Approval 不可泛化授权未来 promotion。
88. ApprovalRecord immutable。
89. ApprovalHash 绑定 requestCoreHash。
90. V1 推荐 approve-and-execute 同本地事务。
91. Promotion transaction 不做 Binance call。
92. Promotion transaction 不做 AI call。
93. Promotion transaction 不依赖 Redis correctness。
94. Approval 时重新验证 Request 状态。
95. Approval 时重新验证 target SHADOW。
96. Approval 时重新验证 Evidence hash。
97. Approval 时重新验证 GateEvaluation hash。
98. Approval 时重新验证 Policy hash。
99. Approval 时重新验证 expected Champion。
100. Approval 时重新验证 one-Champion invariant。
101. Approval 不重新跑 Backtest。
102. Approval 不重新跑 Walk-Forward。
103. Approval 不重新跑 Shadow。
104. evidence age 可在 approval 再检查。
105. QspClock 用于 workflow 时间。
106. domain/application 不直接 Instant.now()。
107. strict policy 可要求 runtime revision 一致。
108. runtime revision mismatch 可阻止 promotion。
109. strategy definition hash mismatch 被检测。
110. config hash mismatch 被检测。
111. target lifecycle changed → STALE。
112. Champion Switch 锁定 Strategy scope。
113. current Champion 在 transaction 内重新读取。
114. target status 在 transaction 内重新读取。
115. old Champion retirement 与 target promotion 同事务。
116. Strategy champion pointer 同事务更新。
117. championRevision 同事务更新。
118. DB partial unique index 保护 one Champion。
119. Application lock 与 DB constraint 双重保护。
120. championVersionId 可为 null。
121. championRevision 初始为 0。
122. 首次 promotion 后 revision=1。
123. 每次成功 switch revision +1。
124. 失败 switch 不增加 revision。
125. Champion pointer 与 status 一致。
126. ChampionSwitchResult typed。
127. PromotionExecution 保存 previous/new Champion。
128. PromotionExecution 保存 evidence hash。
129. PromotionExecution 保存 gate hash。
130. PromotionExecution 保存 approval hash。
131. PromotionExecutionHash deterministic。
132. 成功 commit 发布 ChampionPromotedEvent。
133. Event 在 commit 后可见。
134. Event delivery at-least-once。
135. Event consumer 必须幂等。
136. ChampionPromotedEvent 不自动 enable Live。
137. Runtime 通过 Strategy Public API 解析 Champion。
138. PostgreSQL 是 Champion Source of Truth。
139. cache 只可作为优化。
140. cache failure 不回滚 committed promotion。
141. stale cache 不能允许 RETIRED 新 BUY。
142. duplicate approve 幂等。
143. duplicate HTTP command 幂等。
144. concurrent same-request approval 只有一个 logical execution。
145. concurrent V2/V3 requests 只有一个基于旧 Champion 成功。
146. 另一个并发 Request 变 STALE。
147. STALE 在 V1 为 terminal。
148. STALE 必须新建 Request 才能再次批准。
149. Human 可 reject PENDING Request。
150. rejection 不自动 retire Target。
151. Human 可 cancel PENDING Request。
152. executed Request 不可 cancel。
153. rejection/cancellation 保存 actor/time/reason。
154. comment 不驱动 deterministic gate。
155. rollback 不删除历史。
156. rollback 是新的 Champion Switch。
157. RETIRED→CHAMPION 只允许 Rollback use case。
158. 普通 promotion 不允许 RETIRED→CHAMPION。
159. rollback target 必须同 Strategy。
160. rollback target 必须曾经是 Champion。
161. rollback target 必须 immutable。
162. rollback target 必须 runtime-compatible。
163. rollback 需要新的 Human Approval。
164. rollback 不复用旧 Approval。
165. rollback 不伪造新 PromotionEvidence。
166. RollbackRequest 独立建模。
167. rollback expected Champion revision 可检测 stale。
168. rollback 同样 atomic。
169. rollback current Champion→RETIRED。
170. rollback target RETIRED→CHAMPION。
171. rollback revision +1。
172. rollback 发布 ChampionRolledBackEvent。
173. rollback 不自动关闭 current Champion Positions。
174. rollback 不迁移 Positions。
175. 多代 StrategyVersion open positions 合法。
176. Position limit 仍计算所有 active positions。
177. promotion 不重置 Portfolio。
178. promotion 不重置 realized PnL。
179. promotion 不重置 available capital。
180. Signal State 不在 Champion 间复制。
181. Shadow Signal State 不复制到 Live。
182. 新 Champion 首次 Live observation 建 baseline。
183. 初始 GREEN 不因 promotion 立即 BUY_TRIGGER。
184. ChampionPromotedEvent 不是 Trade Signal。
185. promotion 可在 market recovery 期间发生。
186. market recovery 仍可阻止新 Live BUY。
187. promotion 可在 NO_CAPITAL 状态发生。
188. NO_CAPITAL 仍阻止新 BUY。
189. promotion 不要求 old Champion zero positions。
190. promotion 不要求 old Champion zero pending exits。
191. 已 admitted old entry 不自动取消。
192. ChampionLifecycleRecord append-only。
193. Lifecycle sequence per Strategy 单调。
194. Lifecycle record 保存 from/to Version。
195. Lifecycle record 保存 championRevision。
196. Lifecycle record 保存 actor/reason。
197. lifecycle hash chain 可验证。
198. Promotion audit records 不 hard delete。
199. StrategyVersion 被 lifecycle 引用后不 hard delete。
200. Gate reason codes structured。
201. Workflow reason codes structured。
202. Rollback reason codes structured。
203. PromotionGatePolicy 持久化。
204. GateEvaluation 持久化。
205. PromotionRequest 持久化。
206. active Request partial unique index。
207. PromotionApproval 持久化。
208. PromotionExecution 持久化。
209. Rollback persistence 独立。
210. ChampionLifecycle persistence append-only。
211. Strategy table 支持 champion pointer/revision。
212. Foreign keys 使用正式 identity。
213. Champion switch 不要求全库 SERIALIZABLE。
214. lock order 固定。
215. PromotionRequest 使用 optimistic rowVersion。
216. Promotion workflow 归 evolution。
217. Strategy lifecycle mutation 归 strategy。
218. evolution 不访问 strategy.internal。
219. Strategy Public API 暴露受控 lifecycle facade。
220. strategy module 自己重新验证 invariant。
221. Public Champion query 返回 immutable DTO。
222. Public events payload 保持最小。
223. Gate API 可显式 evaluate evidence。
224. Request API 从 GateEvaluation 解析事实。
225. 客户端不能覆盖 authoritative evidence hash。
226. Approve API 接受 commandId。
227. Reject API 使用 structured reason。
228. Cancel API 使用 structured reason。
229. Rollback 有专用 API。
230. 不存在 generic PATCH status→CHAMPION。
231. Frontend 展示 evidence lineage。
232. Frontend 展示 Gate policy/hash。
233. Frontend 展示 Gate checks。
234. Frontend 展示 current/target Champion。
235. Frontend approval 明确 old→RETIRED。
236. Frontend approval 明确 target→CHAMPION。
237. Frontend approval 明确 positions 不迁移。
238. Frontend approval 明确 Live 不自动开启。
239. STALE Request UI 禁止 approve。
240. Frontend 展示 Champion history。
241. Frontend 展示 originating-version open positions。
242. Rollback UI 只选择 previously Champion versions。
243. Rollback UI 明确不迁移/不强平。
244. Actor authorization 与 evidence eligibility 分离。
245. ApprovalPolicy 显式。
246. V1 requiredHumanApprovals=1。
247. production 推荐 requester/approver 分离。
248. dev 可配置 same actor。
249. 无论环境仍必须 Human actor。
250. observability 有 Gate counters。
251. observability 有 Request counters。
252. observability 有 Approval counters。
253. observability 有 Champion switch counters。
254. observability 有 Rollback counters。
255. observability 不使用高基数 IDs tags。
256. structured logs 可追踪 lifecycle。
257. secrets 不进入 logs。
258. Gate Requires Evidence Test 通过。
259. Evidence Hash Mismatch Test 通过。
260. Target Must Be Shadow Test 通过。
261. Shadow Fail Test 通过。
262. Shadow Indeterminate Test 通过。
263. Missing Walk-Forward Test 通过。
264. Robustness Fail Test 通过。
265. Comparator Required Test 通过。
266. Runtime Revision Match Test 通过。
267. Runtime Revision Mismatch Test 通过。
268. Definition Hash Match Test 通过。
269. Definition Hash Corruption Test 通过。
270. Config Hash Match Test 通过。
271. Config Hash Mismatch Test 通过。
272. Evidence Age Test 通过。
273. Gate Determinism Test 通过。
274. Gate Does Not Promote Test 通过。
275. Ineligible Cannot Create Request Test 通过。
276. Indeterminate Cannot Create Request Test 通过。
277. Eligible Creates Pending Request Test 通过。
278. Request Freezes Evidence Test 通过。
279. Request Freezes Policy Test 通过。
280. Request Captures Champion Test 通过。
281. Human Approval Required Test 通过。
282. AI Approval Rejected Test 通过。
283. System Approval Rejected Test 通过。
284. Human Approval Test 通过。
285. Distinct Approver Test 通过。
286. Local Same Actor Test 通过。
287. First Champion Test 通过。
288. Champion Replacement Test 通过。
289. Atomic Failure Test 通过。
290. One Champion Constraint Test 通过。
291. Champion Pointer Consistency Test 通过。
292. Champion Revision Test 通过。
293. Old Position Unchanged Test 通过。
294. Old Position Exit Allowed Test 通过。
295. Old Version New Buy Rejected Test 通过。
296. In-Flight Evaluation Test 通过。
297. Pre-Admission Old BUY Test 通过。
298. Already Admitted Old BUY Test 通过。
299. New Champion Signal Baseline Test 通过。
300. Shadow State Not Copied Test 通过。
301. Promotion Emits No TradingIntent Test 通过。
302. Promotion During No Capital Test 通过。
303. Promotion During Market Recovery Test 通过。
304. Concurrent Same Request Approval Test 通过。
305. Concurrent V2/V3 Requests Test 通过。
306. Expected Champion Changed Test 通过。
307. Target Status Changed Test 通过。
308. Runtime Changed After Request Test 通过。
309. Evidence Expired After Request Test 通过。
310. Reject Test 通过。
311. Cancel Test 通过。
312. Cannot Approve Rejected Test 通过。
313. Cannot Approve Cancelled Test 通过。
314. Cannot Cancel Executed Test 通过。
315. Duplicate Approve HTTP Retry Test 通过。
316. No Duplicate Event Test 通过。
317. Cache Failure Test 通过。
318. Stale Cache Safety Test 通过。
319. Rollback Target Was Champion Test 通过。
320. Rollback Never-Champion Target Test 通过。
321. Rollback Same Strategy Test 通过。
322. Rollback Runtime Compatibility Test 通过。
323. Rollback Human Approval Test 通过。
324. Rollback Atomic Switch Test 通过。
325. Rollback Keeps V2 Positions Test 通过。
326. Rollback Keeps V1 Old Positions Test 通过。
327. Rollback New V1 Buys Test 通过。
328. Rollback Does Not Enable Live Test 通过。
329. Lifecycle Sequence Test 通过。
330. Lifecycle Revision Test 通过。
331. Lifecycle Hash Chain Test 通过。
332. No Hard Delete Test 通过。
333. Promotion Transaction No External Call Test 通过。
334. No Generic Champion Status Mutation Test 通过。
335. Strategy Module Protects Invariant Test 通过。
336. Module Boundary Test 通过。
337. Event After Commit Test 通过。
338. Event Consumer Idempotency Test 通过。
339. PostgreSQL Constraint Test 通过。
340. Request Optimistic Lock Test 通过。
341. Deadlock Discipline Test 通过。
342. Big Evidence Not Copied Test 通过。
343. Actor Audit Test 通过。
344. Comment Not Gate Input Test 通过。
345. Policy Immutable Test 通过。
346. New Policy Version Test 通过。
347. Request Core Hash Test 通过。
348. Approval Hash Test 通过。
349. Execution Hash Test 通过。
350. QspClock Test 通过。
351. Frontend Stale Safety Test 通过。
352. Frontend Impact Disclosure Test 通过。
353. ArchUnit/Spring Modulith tests 通过。
354. PostgreSQL Testcontainers tests 通过。
355. `mvn test` 通过。
356. `mvn verify` 通过。

------------------------------------------------------------------------

# 295. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Promotion Gate:
- policy version/hash:
- required evidence:
- runtime revision policy:
- evidence age policy:
- ELIGIBLE/INELIGIBLE/INDETERMINATE:
- deterministic evaluation hash:

Promotion Request:
- immutable core:
- expected Champion:
- expected revision:
- status machine:
- idempotency:

Approval:
- Human-only:
- authorization:
- requester/approver policy:
- approval hash:
- final revalidation:

Champion Switch:
- lock scope:
- DB unique constraint:
- first Champion:
- replacement:
- pointer/revision:
- transaction:
- outbox event:

Position Safety:
- old Position ownership:
- RETIRED exit:
- RETIRED new BUY:
- admitted order behavior:
- signal state isolation:

Stale Requests:
- Champion changed:
- target changed:
- runtime changed:
- evidence expired:

Rollback:
- target rules:
- human approval:
- atomic switch:
- lifecycle event:
- open-position behavior:

Lifecycle Audit:
- sequence:
- championRevision:
- hash chain:
- retention:

Persistence:
- ...

Public API:
- ...

Frontend:
- ...

Observability:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred to Live Trading:
- private exchange account readiness
- account reconciliation
- order reconciliation
- LiveExecutionGateway
- Binance private REST/WebSocket
- kill switch
- Live activation workflow

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 296. Final Constraint

10A 必须把下面几件事永久分开：

``` text
research evidence
policy eligibility
human approval
Champion lifecycle mutation
Live trading activation
```

正式安全链：

``` text
PromotionEvidenceSnapshot
→ deterministic PromotionGateEvaluation
→ ELIGIBLE
→ immutable PromotionRequest
→ explicit Human Approval
→ final pre-commit revalidation
→ lock Strategy
→ verify expected Champion
→ old Champion RETIRED
→ target SHADOW CHAMPION
→ championRevision + 1
→ append lifecycle record
→ commit
→ publish ChampionPromotedEvent
```

Rollback：

``` text
current Champion
→ explicit RollbackRequest
→ Human Approval
→ verify previously-Champion target
→ atomic current RETIRED / target CHAMPION
→ championRevision + 1
→ append rollback history
```

必须始终成立：

``` text
Shadow PASS
≠ Promotion

Gate ELIGIBLE
≠ Approval

Approval
≠ Live Enabled

Champion
≠ guaranteed profitable

Champion switch
≠ Position migration

RETIRED
≠ existing Position abandoned

Rollback
≠ history deletion

AI recommendation
≠ Human approval

cache value
≠ authoritative Champion

two concurrent approvals
≠ two Champions
```

只有当 Champion 的每一次变化都能回答：

``` text
谁请求？
基于哪一份不可变证据？
使用哪一个 Gate Policy？
谁批准？
当时预期的 Champion 是谁？
最终从哪个 Version 切到哪个 Version？
为什么切换？
是否发生并发冲突？
哪些旧 Position 仍属于旧 Version？
这次变化是否自动影响 Live？（答案必须是：不会）
```

QSP 才具备进入真实交易前所需要的策略治理基础。
