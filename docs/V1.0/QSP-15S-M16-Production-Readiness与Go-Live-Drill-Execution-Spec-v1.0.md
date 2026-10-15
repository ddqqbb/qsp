# QSP-15S M16 Production Readiness 与 Go-Live Drill Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M16 — Production Readiness & Go-Live Drill`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Environment**: Production + Production-like drill paths  
> **Primary Goal**: 在 M15 已完成 exact Release Candidate 的 System Acceptance / Release Evidence / Production Handoff 之后，实现并演练完整 Production Deployment → Production Acceptance → Production Readiness Review → Human Go-Live Approval → Final Preflight → ProductionSideEffectGuard ARM → LiveTradingControl ENABLE → Observation Window → Stabilization → Launch Completion 流程，使 QSP 第一次真钱 Live Trading 进入“受控、最小暴露、可中止、可恢复、证据化”的初始生产运行状态。  
> **Primary Source Specs**:
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md`
> - `QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md`
> - `QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md`
> **Implementation Governance**:
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md`
> - `QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md`
> - `QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md`
> **Hard Entry Condition**:
> ```text
> M15 ACCEPTED
> AND
> SystemAcceptanceGate PASS
> AND
> ReleaseCoverageGate PASS
> AND
> RC ValidationGate PASS
> AND
> EvidencePack VALID
> AND
> Production Handoff Human-Accepted
> ```
> **Critical Production Default Before Go-Live**:
> ```text
> LiveTradingControl = DISABLED
> ProductionSideEffectGuard = BLOCKED
> OperationalRestriction = launch-safe / no unresolved incompatible blocker
> ```
> **Important**: `qsp.live-trading.enabled` / `qsp.live.execution.enabled` 的具体 boot/runtime configuration 必须服从 M10/M11 正式实现。M16 不得通过“改环境变量绕过治理”来启用 Live。最终 Live 权限必须通过持久化、审计、Human-governed 的正式 control path。  
> **First-Live Principle**:
> ```text
> minimal exposure
> + normal production eligibility
> + stricter launch-stage risk cap
> + mandatory observation
> ```
> **Capital Boundary**: M16 不规定任何固定投入金额。首次真钱 exposure 必须由已批准的 `RiskPolicy` 与 `GoLivePlan` / `LaunchStageRiskCap` 共同约束，且不得因为账户总资产规模而自动使用全部可用资本。  
> **Codex Boundary**: Codex 可以实现代码、tests、drill harness、operator workflows、dry-runs，并准备 Go-Live 执行能力；Codex 不得自行执行或批准真实真钱 Go-Live，除非 Human operator 在正式 Production workflow 中按本规范逐步授权。

---

# 1. Objective

M16 正式闭合 QSP 实施主线：

```text
Validated Release Candidate
→ Human Production Handoff
→ Exact Production Deployment
→ Post-Deployment Verification
→ Production Acceptance
→ Production Readiness Context
→ Fresh Evidence Collection
→ Human Production Readiness Review
→ Immutable GoLivePlan
→ Human GoLiveApproval
→ Final Fresh Preflight
→ Apply Launch Stage 1 Risk Cap
→ ARM ProductionSideEffectGuard
→ Verify Guard
→ Set LiveTradingControl according to plan
→ Verify persisted Live state
→ Observation Window
→ First natural Live Order / Fill if strategy produces one
→ Stabilization
→ explicit Human stage advance(s)
→ Launch Completion
→ Initial Production Operational
```

如果任一关键条件变化：

```text
context change
→ old approval STALE
→ reduce/hold permission as required
→ refresh evidence
→ new review
→ new approval
```

如果任一重大异常出现：

```text
anomaly
→ reduce permission immediately
→ Incident / Recovery / Reconciliation
→ verify authoritative facts
→ invalidate prior Go-Live approval
→ fresh readiness review
→ separate re-arm / re-enable
```

---

# 2. Fundamental Separation

必须永久成立：

```text
ReleaseCandidate
≠ ProductionRelease

Release Approval
≠ Deployment Authorization

Deployment Authorization
≠ Deployment Started

Deployment Success
≠ Production Acceptance

Production Acceptance
≠ Production Readiness

Production Readiness
≠ Go-Live Approval

Go-Live Approval
≠ Guard ARMED

Guard ARMED
≠ Live ENABLED

Live ENABLED
≠ Entry Allowed

Entry Allowed
≠ BUY_TRIGGER

BUY_TRIGGER
≠ Order Submitted

Order Submitted
≠ Fill

First Fill
≠ Launch Healthy

Launch Healthy
≠ Strategy Profitable

Strategy Profitable
≠ Operationally Healthy

Checklist Complete
≠ Current State Safe

Evidence Fresh
≠ Evidence Applicable

Evidence PASS Yesterday
≠ Evidence Fresh Now

No Incident
≠ Ready

Incident RECOVERED
≠ Incident RESOLVED

Incident RESOLVED
≠ Restriction CLEARED

Restriction CLEARED
≠ Guard ARMED

Guard ARMED
≠ Live ENABLED

Launch Abort
≠ Cancel All

Launch Abort
≠ Force Sell

Rollback
≠ Restore

Restore
≠ Re-arm

Rollback Success
≠ Live Re-enabled

Production Readiness Review
≠ Profitability Review

Stage Advance
≠ Strategy Winner Selection

PnL Positive
≠ Stage Advance Approved

Stage 1 Successful
≠ Automatic Capital Expansion

Human Confirmation Dialog
≠ Human Governance Approval

HTTP 200
≠ Persisted Control State

HTTP Timeout
≠ Action Failed

UNKNOWN Activation Outcome
≠ Safe To Retry New Command

No BUY_TRIGGER
≠ Need To Force Trade

First Live Trade Delayed
≠ Launch Failure

Minimal Exposure
≠ Hidden Risk Rule

LaunchStageRiskCap
≠ RiskPolicy Rewrite
```

---

# 3. Core Governance Chain

正式：

```text
M15 Evidence
→ Production Handoff
→ Deployment
→ PostDeploymentVerification
→ ProductionAcceptance
→ ProductionReadinessReview
→ Readiness Approval
→ GoLivePlan
→ GoLiveApproval
→ Change Freeze
→ FinalPreFlight
→ Stage 1 Cap
→ Guard ARM
→ Guard Verification
→ Live Control Update
→ Live Verification
→ Observation
→ Stabilization
→ Human Stage Advance
→ Completion
```

以下不得跳过：

```text
Production Acceptance
Readiness Review
Go-Live Approval
Final Freshness Check
Guard Verification
Live Verification
Observation Window
```

---

# 4. M16 Scope

M16 实现 / 完成：

```text
Production deployment consumption of exact M15 handoff
Post-deployment verification
ProductionAcceptancePlan / Run / Evidence / Snapshot
Production environment validation
Schema/migration acceptance
Config/secret/credential acceptance
Market/account/reconciliation acceptance
Champion/risk acceptance
Live execution dry-run without order placement
UNKNOWN recovery drill
private-stream recovery drill
Kill Switch / re-arm drill
managed cancel drill
restart drill
Redis loss drill
backup/restore/DR evidence refresh
observability / alert routing validation
operator / runbook acceptance
rollback acceptance

ProductionReadinessContext
ReadinessRequirementCatalog
ReadinessEvidenceSnapshot
ReadinessBlocker / Waiver
ProductionReadinessReview
ReadinessDecision

GoLivePlan
GoLiveWindow
LaunchStage / LaunchStageRiskCap
GoLiveApproval
ChangeFreeze
FinalPreFlightSnapshot
GoLiveExecution
GoLiveStepResult
ProductionSideEffectGuard arm workflow
LiveTradingControl activation workflow
GoLiveObservationWindow
LaunchHealthSnapshot
FirstLiveTradeEvidence
LaunchAnomaly
LaunchAbort
LaunchRollbackDecision
LaunchStabilization
LaunchCompletion

Operator Console final production workflows
Audit
Observability
Persistence
E2E / drills / production-safe dry-run
```

---

# 5. Explicit Non-Goals

M16 不实现：

```text
automatic Go-Live approval
AI Go-Live approval
SYSTEM Go-Live approval
AUTOMATION Go-Live approval
automatic capital ramp-up
automatic risk loosening
automatic strategy promotion
automatic Champion switch during launch
automatic database restore
automatic release rollback from one metric
automatic force liquidation
automatic cancel-all on anomaly
multi-region active-active
blue/green trading account cutover
Kubernetes rollout
multi-exchange launch
multi-account coordinated launch
profitability guarantee
market prediction to choose launch time
manual trade injection just to test first order
hidden launch-only financial bypass
```

---

# 6. M16 Work Units

正式拆分：

```text
M16-W01 Production Deployment Consumption / Exact Identity
M16-W02 Post-Deployment Verification
M16-W03 Production Acceptance
M16-W04 Production Readiness Evidence Collection
M16-W05 Production Readiness Review
M16-W06 GoLivePlan / Launch Stages / Risk Caps
M16-W07 Human Go-Live Approval / Change Freeze
M16-W08 Final Fresh Preflight
M16-W09 Guard ARM / Live Activation
M16-W10 Observation Window / First Live Evidence
M16-W11 Launch Abort / Recovery / Rollback
M16-W12 Stabilization / Stage Advance
M16-W13 Operator Console / Audit / Observability
M16-W14 Full Drill / Production Launch Rehearsal
M16-EXIT-B01 Initial Production Operational Review
```

---

# 7. Recommended Batch Plan

```text
M16-W01-B01 Production Handoff Validation
M16-W01-B02 Exact Artifact / Build / Schema / Config Binding
M16-W01-B03 Deployment Preconditions / Change Window
M16-W01-B04 Exact Production Deployment Execution Contract

M16-W02-B01 Runtime Artifact Verification
M16-W02-B02 Schema / Config / Runtime Drift Verification
M16-W02-B03 Startup Recovery / Jobs / UNKNOWN Orders
M16-W02-B04 DB / Redis / Capacity / Observability Verification

M16-W03-B01 ProductionAcceptancePlan
M16-W03-B02 Environment / Credential / Account Acceptance
M16-W03-B03 Market / Reconciliation / Strategy / Risk Acceptance
M16-W03-B04 Execution / UNKNOWN / Private Stream / Kill-Switch Drills
M16-W03-B05 Backup / Restore / Rollback / Operator Acceptance
M16-W03-B06 ProductionAcceptanceSnapshot

M16-W04-B01 Readiness Requirement Catalog Activation
M16-W04-B02 Static / Deployment-Bound Evidence
M16-W04-B03 Dynamic Market / Clock / Reconciliation / Integrity Evidence
M16-W04-B04 Incident / Restriction / Capacity / Credential Evidence
M16-W04-B05 Evidence Snapshot / Freshness / Compatibility

M16-W05-B01 Readiness Evaluation
M16-W05-B02 Blockers / Non-Waivable Conditions
M16-W05-B03 Waiver Governance
M16-W05-B04 Human Readiness Review / Immutable Decision

M16-W06-B01 GoLivePlan
M16-W06-B02 GoLiveWindow / Operators / Communication
M16-W06-B03 LaunchStage / Risk Cap
M16-W06-B04 Stage Advance / Regression Policy
M16-W06-B05 Abort Conditions

M16-W07-B01 GoLiveApproval
M16-W07-B02 Exact Hash Binding
M16-W07-B03 Change Freeze
M16-W07-B04 Approval Staleness

M16-W08-B01 FinalPreFlightSnapshot
M16-W08-B02 Current-State Revalidation
M16-W08-B03 Production Network / Exchange / Private Stream Preflight
M16-W08-B04 Final Blocker Decision

M16-W09-B01 Stage 1 Cap Activation
M16-W09-B02 Guard ARM
M16-W09-B03 Guard Persisted Verification
M16-W09-B04 LiveTradingControl Update
M16-W09-B05 Live Persisted Verification / Timeout Recovery

M16-W10-B01 Observation Window
M16-W10-B02 Launch Health Snapshots
M16-W10-B03 First Natural Order Observation
M16-W10-B04 First Fill Verification
M16-W10-B05 First Position Round-Trip Evidence if naturally completed

M16-W11-B01 Launch Anomaly Classification
M16-W11-B02 Immediate Restrictive Abort
M16-W11-B03 Existing Order / Position Safe Management
M16-W11-B04 Rollback vs Restore Decision
M16-W11-B05 Fresh Re-Review Requirement

M16-W12-B01 Stabilization Policy
M16-W12-B02 Stage Completion Evaluation
M16-W12-B03 Human Stage Advance
M16-W12-B04 Stage Regression
M16-W12-B05 Launch Completion / Normal Operations Handoff

M16-W13-B01 Readiness / Go-Live Console
M16-W13-B02 Activation / Observation / Abort Console
M16-W13-B03 Audit / Evidence / Timeline
M16-W13-B04 Alerts / Launch Channel / Notifications

M16-W14-B01 Full Non-Money Drill
M16-W14-B02 Testnet / Controlled Side-Effect Drill Where Supported
M16-W14-B03 Production Dry Run With Guard BLOCKED
M16-W14-B04 Human Launch Rehearsal
M16-W14-B05 Production Execution Evidence Checklist

M16-EXIT-B01
```

---

# 8. Risk Classification

全部 M16：

```text
R3 CRITICAL
```

原因：

```text
M16 contains the only planned permission-increase path
that can eventually permit real-money production order side effects.
```

因此：

```text
one invariant / one workflow / one batch
```

优先于“大补丁”。

---

# 9. Entry Conditions

M16开始前必须证明：

```text
M15 ACCEPTED
exact ReleaseCandidate selected
SystemAcceptanceGate PASS
ReleaseCoverageGate PASS
RC ValidationGate PASS
EvidencePack VALID
RC Exit approved for handoff
Production Handoff Human accepted
exact rollback artifact retained
migration/restore path known
production config expectations known
required SecretRefs known
required observability/runbooks known
```

---

# 10. Entry Blockers

任一：

```text
unknown artifact digest
missing EvidencePack
expired residual-risk acceptance
stale handoff
unknown migration compatibility
missing rollback bytes
critical KnownIssue
production credential uncertainty
```

则：

```text
M16 BLOCKED
```

---

# 11. M16-W01 — ProductionRelease

必须正式：

```text
ProductionRelease
├── productionReleaseId
├── releaseVersion
├── releaseCandidateId
├── sourceRevision
├── BuildIdentityHash
├── backendArtifactDigest
├── frontendArtifactDigest
├── migrationSetHash
├── schemaTarget
├── configSchemaVersion
├── EvidencePackHash
├── ProductionHandoffManifestHash
├── status
├── createdAt
└── releaseHash
```

---

# 12. ProductionRelease Identity

ProductionRelease必须引用：

```text
exact M15 candidate bytes
```

不得：

```text
rebuild same commit
```

---

# 13. Release Promotion Across Environments

必须：

```text
same artifact digest
```

---

# 14. Production Deployment Preconditions

至少：

```text
ChangeRequest approved
DeploymentPlan exact
Production Handoff current
maintenance/change window valid
backup prerequisite satisfied
migration prechecks satisfied
rollback/restore decision points explicit
Live disabled
Guard blocked
```

---

# 15. Live Must Be Disabled Before Deployment

部署之前和之后默认：

```text
LiveTradingControl = DISABLED
```

---

# 16. Guard Must Be Blocked During Deployment

```text
ProductionSideEffectGuard = BLOCKED
```

---

# 17. Deployment Must Not Auto-Enable

---

# 18. Exact Deployment Record

至少：

```text
deploymentId
productionReleaseId
deploymentPlanHash
backendArtifactDigest
frontendArtifactDigest
schemaBefore
schemaAfter
configSnapshotRef
startedBy
startedAt
completedAt
result
deploymentHash
```

---

# 19. Deployment Result

```text
SUCCEEDED
FAILED
INDETERMINATE
ROLLED_BACK
RESTORE_REQUIRED
```

---

# 20. Deployment Success ≠ Production Acceptance

---

# 21. M16-W02 — PostDeploymentVerification

必须在同一 deployment context 下检查：

```text
backend artifact digest
frontend artifact digest
BuildIdentity
source revision
schema version
Flyway state
RuntimeRevision
ConfigSnapshot / fingerprint
SecretRef metadata
ProcessGeneration
Clock
Market
account connectivity
private stream
Order recovery
jobs
DB capacity
Redis health
integrity
observability
Live disabled
Guard blocked
```

---

# 22. Runtime Drift

任一：

```text
expected != observed
```

标：

```text
DRIFT / INDETERMINATE
```

并block Production Acceptance。

---

# 23. Startup Recovery

部署后必须先：

```text
reload durable state
recover pending jobs
recover non-terminal Orders
recover UNKNOWN Orders
reconcile account
rebuild Redis projections
verify safety state
```

---

# 24. Startup Must Not Submit New Entry Order

直到：

```text
Production Acceptance + Readiness + Go-Live
```

完成。

---

# 25. Unexpected Live Enabled State

若startup发现：

```text
LiveTradingControl = ENABLED unexpectedly
```

必须：

```text
fail safe
→ apply restriction / block guard / incident
```

不能“继续因为DB里就是ENABLED”。

---

# 26. M16-W03 — ProductionAcceptancePlan

正式：

```text
ProductionAcceptancePlan
├── planId
├── productionReleaseId
├── deploymentId
├── environmentFingerprint
├── requiredChecks
├── requiredDrills
├── evidencePolicy
├── operatorRequirements
├── planHash
└── immutable
```

---

# 27. Production Acceptance Answers

```text
Is this exact deployed production system operationally capable
of entering the separate readiness/go-live process?
```

不回答：

```text
Will the strategy be profitable?
```

---

# 28. ProductionAcceptanceRun

至少：

```text
acceptanceRunId
planId
productionReleaseId
deploymentId
environmentFingerprint
status
checkResults
drillResults
startedBy
startedAt
completedAt
acceptanceHash
```

---

# 29. Acceptance Status

至少：

```text
CREATED
RUNNING
PASS
FAIL
INDETERMINATE
CANCELLED
STALE
```

---

# 30. Evidence Result

每项：

```text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

---

# 31. No Checkbox-Only Acceptance

高风险check必须引用：

```text
snapshot
hash
drill result
query result
audit record
artifact digest
```

---

# 32. Production Environment Acceptance

必须验证：

```text
environment identity
exchange account identity
database identity
Redis identity
network destinations
release identity
frontend identity
```

---

# 33. Schema / Migration Acceptance

必须：

```text
migration target reached
Flyway clean
expected tables/indexes
critical query plans acceptable
capacity headroom
migration effects verified
```

---

# 34. Credential Acceptance

至少：

```text
correct environment
correct account
required trade permission
no unnecessary withdrawal permission where exchange/account policy allows validation
credential health
rotation metadata
```

不得输出secret plaintext。

---

# 35. Market Acceptance

必须：

```text
BTCUSDT 15m initial configured instrument
latest closed Kline fresh
no unresolved gap
recovery idle/ready
WS/REST healthy
formal closed semantics correct
```

架构仍保持generic。

---

# 36. Account Acceptance

必须：

```text
expected account identity
balance observations
open orders
fills
external activity
```

---

# 37. Reconciliation Acceptance

最新：

```text
CONSISTENT
```

且满足freshness policy。

---

# 38. UNKNOWN Count

必须：

```text
0 unresolved UNKNOWN Orders
```

才能进入Go-Live activation。

---

# 39. Champion Acceptance

必须：

```text
exact approved Champion
StrategyVersion
definition/config hash
Promotion evidence
Human approval
```

---

# 40. Existing Positions

若Production已有历史Position：

```text
must preserve originating StrategyVersion
```

不能relabeled为current Champion。

---

# 41. Risk Acceptance

必须：

```text
exact ACTIVE RiskPolicy
policy hash
RiskSnapshot READY
no hard breach
reservation consistency
launch stage overlay capability ready
```

---

# 42. Live Execution Dry Run

必须：

```text
validate adapter/config/rules/private channel
without placing production order
```

不得：

```text
manual tiny order just to test
```

---

# 43. UNKNOWN Recovery Drill

真实Production launch前必须已有可接受证据。

M16允许：

```text
testnet / acceptance fake / controlled non-production drill
```

并检查Production wiring。

不得故意制造真钱UNKNOWN。

---

# 44. Private Stream Recovery Drill

必须证明：

```text
disconnect
→ reconnect
→ REST reconcile
→ converge
```

---

# 45. Kill Switch Drill

必须证明：

```text
tighten immediately
```

以及：

```text
does not imply cancel-all / force-sell
```

---

# 46. Re-Arm Drill

必须证明：

```text
cause recovered
≠ automatic re-arm
```

Human-governed。

---

# 47. Managed Cancel Drill

验证：

```text
typed cancel path
cancel-fill race
authoritative exchange state
```

不是：

```text
cancel all
```

---

# 48. Restart Drill

验证：

```text
restart
→ Live safe
→ Order recovery
→ reconciliation
→ no duplicate submit
```

---

# 49. Redis Loss Drill

验证：

```text
authoritative facts survive
Redis rebuilds
```

---

# 50. Backup / Restore Acceptance

必须：

```text
recent policy-compliant backup
restore drill evidence
DR path current
```

---

# 51. Backup Exists ≠ Restore Proven

---

# 52. Rollback Acceptance

必须：

```text
exact previous artifact retained
schema/config compatibility known
rollback decision point known
restore-required path known
```

---

# 53. Observability Acceptance

至少：

```text
metrics flowing
alerts evaluated
alert route delivered
incident workflow reachable
Operator Console working
SSE working
audit working
```

---

# 54. Alert Routing

必须实际验证到：

```text
designated operator channel / sink
```

但不要求特定vendor。

---

# 55. Runbook Acceptance

Operator必须能够定位并演练：

```text
UNKNOWN recovery
Kill Switch
restriction/re-arm
rollback
restore
credential incident
clock incident
reconciliation mismatch
DB capacity
```

---

# 56. Operator Acceptance

不是：

```text
read checkbox
```

必须：

```text
role/capability + drill evidence
```

---

# 57. ProductionAcceptanceSnapshot

不可变：

```text
snapshotId
productionReleaseId
deploymentId
environmentFingerprint
acceptanceRunId
checkEvidenceRefs
drillEvidenceRefs
result
createdAt
acceptanceHash
```

---

# 58. Production Acceptance PASS

不自动：

```text
Live ENABLE
Guard ARM
```

---

# 59. M16-W04 — ProductionReadinessContext

必须绑定：

```text
ProductionRelease
Deployment
deployed artifact digests
BuildIdentity
RuntimeRevision
schema
ConfigSnapshot
RiskPolicyVersion
Champion/StrategyVersion
live account identity
credential profile metadata
Market readiness
Account reconciliation
Order recovery state
ClockHealth
OperationalIntegrity
DB capacity
Redis health
Incident state
OperationalRestriction
Quality evidence
Performance evidence
SupplyChain evidence
Backup/DR evidence
Observability evidence
Runbook/operator evidence
ProductionAcceptanceSnapshot
```

---

# 60. Context Hash

canonical。

---

# 61. Readiness Requirement Catalog

复用/完成12P。

Categories至少：

```text
RELEASE
DEPLOYMENT
CONFIGURATION
SECURITY
IDENTITY_RBAC
SECRETS
MARKET
ACCOUNT
TRADING
PORTFOLIO
RISK
STRATEGY
RECONCILIATION
ORDER_RECOVERY
INTEGRITY
CLOCK
OBSERVABILITY
INCIDENT
BACKUP_DR
QUALITY
PERFORMANCE
SUPPLY_CHAIN
CAPACITY
RUNBOOK
OPERATOR
```

---

# 62. Evidence Kinds

区分：

```text
STATIC
ARTIFACT_BOUND
DEPLOYMENT_BOUND
CONFIG_BOUND
RISK_BOUND
CHAMPION_BOUND
RESTART_BOUND
DYNAMIC
```

---

# 63. Dynamic Evidence

至少：

```text
Market
Clock
Reconciliation
UNKNOWN count
RiskSnapshot
Integrity
Incident
Restriction
DB capacity
Private stream
```

freshness通常更短。

---

# 64. Static Evidence

例如：

```text
M15 EvidencePack
SBOM
build provenance
```

可有更长有效性，但context变化仍需compatibility。

---

# 65. Readiness Evidence Evaluation

顺序：

```text
binding
→ compatibility
→ applicability
→ freshness
→ integrity
→ result
```

---

# 66. Missing Evidence

```text
not PASS
```

---

# 67. Stale Evidence

```text
not PASS
```

---

# 68. INDETERMINATE

```text
not PASS
```

---

# 69. Non-Waivable Blockers

至少：

```text
UNKNOWN Order
artifact digest mismatch
BuildIdentity mismatch
production account identity uncertainty
credential environment mismatch
critical integrity finding
unsafe/unknown critical ClockHealth
reconciliation mismatch or stale critical reconciliation
critical incident
incompatible active restriction
critical DB capacity
Live state unexpected
Guard state unexpected
M15 Gate no longer applicable
expired critical residual risk acceptance
```

---

# 70. No Generic Waiver

---

# 71. ReadinessWaiver

只对catalog明确：

```text
waivable=true
```

项。

必须：

```text
Human
reason
compensating controls
expiry
contextHash
```

---

# 72. Waived ≠ PASS

UI / API保持：

```text
WAIVED
```

---

# 73. M16-W05 — ProductionReadinessReview

至少：

```text
reviewId
contextHash
catalogVersion
evidenceSnapshotHash
blockers
waivers
decision
reviewedBy
reviewedAt
reviewHash
```

---

# 74. Decision

```text
APPROVED
REJECTED
HOLD
STALE
```

---

# 75. Human Readiness Approval

必须：

```text
actorType=HUMAN
```

并具正式capability。

---

# 76. AI / SYSTEM / AUTOMATION

不得批准。

---

# 77. Readiness Approval ≠ Go-Live Approval

两个独立记录。

---

# 78. Readiness Context Change

以下任一：

```text
deployment
restart
config
RiskPolicy
Champion
credential profile
account binding
critical incident
restriction
integrity
clock
reconciliation
UNKNOWN Order
artifact/runtime drift
```

按policy使review：

```text
STALE
```

---

# 79. M16-W06 — GoLivePlan

正式：

```text
GoLivePlan
├── planId
├── productionReleaseId
├── deploymentId
├── readinessReviewId
├── readinessContextHash
├── goLiveWindow
├── operators
├── communicationPlan
├── stageDefinitions
├── observationPolicy
├── abortConditions
├── rollbackDecisionPolicy
├── completionPolicy
├── createdBy
├── createdAt
└── planHash
```

---

# 80. Plan Immutable After Approval

---

# 81. GoLiveWindow

至少：

```text
windowStart
windowEnd
timezone=UTC canonical
operatorAvailability
changeFreezeStart
```

---

# 82. Launch Time Is Human-Chosen

系统不得根据：

```text
market prediction
AI sentiment
price expectation
```

自动选时间。

---

# 83. Initial Go-Live Must Be Attended

Human operators必须在正式window内在线/可响应。

---

# 84. LaunchStage

至少：

```text
stageId
stageOrdinal
name
riskCaps
minimumDuration
minimumCompletedTrades nullable
requiredNoCriticalIncident
requiredReconciliationHealthy
requiredUnknownOrderCountZero
requiredRiskSnapshotReady
status
stageHash
```

---

# 85. At Least Two Stages

正式launch plan至少：

```text
Stage 1 = clearly restrictive
Stage 2+ = explicit later expansion
```

数量不硬编码三段。

---

# 86. Stage 1 Minimal Exposure

必须比ACTIVE RiskPolicy更严格。

不得：

```text
Stage 1 == full policy
```

除非正式Human review明确证明“full policy本身已是minimal first-live cap”，且有证据；默认不接受。

---

# 87. LaunchStageRiskCap

至少可限制：

```text
maxActivePositionCount
maxOpenPositionQuoteBudget
maxTotalDeployedCapitalQuote
maxDailyOpenNotionalQuote
```

可按实际RiskPolicy字段映射。

---

# 88. Effective Limit

```text
effectiveLimit
=
min(
  ActiveRiskPolicy,
  LaunchStageRiskCap
)
```

---

# 89. Launch Stage Cap Is Restrictive Only

不能扩大ACTIVE RiskPolicy。

---

# 90. No Hidden Launch Risk Rule

Stage cap必须：

```text
versioned
audited
visible
```

---

# 91. Stage Advance Requirements

至少：

```text
minimum duration
minimum completed trades if configured
UNKNOWN count zero
no unresolved critical incident
reconciliation healthy
RiskSnapshot READY
no hard breach
private stream healthy
execution channel healthy
integrity acceptable
clock healthy
```

---

# 92. Stage Advance Is Operational

不以：

```text
PnL positive
return threshold
```

作为自动升级依据。

---

# 93. No Automatic Stage Advance

Human explicit action required。

---

# 94. Stage Regression

严重异常可：

```text
automatic or Human reduce-only
```

回到更严格cap / halt。

---

# 95. Stage Expansion

只能Human。

---

# 96. Abort Conditions

至少：

```text
UNKNOWN Order
critical reconciliation mismatch
critical integrity finding
Clock unsafe
private stream unrecoverable
order recovery inconsistency
capital accounting inconsistency
critical DB pressure
critical incident
unexpected runtime/artifact/config drift
Guard/control inconsistency
credential/account identity uncertainty
```

---

# 97. M16-W07 — GoLiveApproval

至少：

```text
approvalId
planId
planHash
readinessReviewId
readinessReviewHash
readinessContextHash
approvedWindow
approvedStage1Hash
approvedBy
approvedAt
expiresAt
approvalHash
status
```

---

# 98. Approval Status

```text
APPROVED
REJECTED
STALE
EXPIRED
REVOKED
```

---

# 99. Human Only

---

# 100. Exact Hash Confirmation

approval必须绑定：

```text
ProductionRelease
Deployment
Readiness context
Readiness review
GoLivePlan
Stage 1 cap
```

---

# 101. Change Freeze

Go-Live approval后到activation期间：

默认冻结：

```text
release deployment
schema migration
system config affecting launch
RiskPolicy
Champion
credential binding
account binding
feature flags affecting critical path
```

---

# 102. Safety Reduction Exception

紧急：

```text
Kill Switch
restriction
disable Live
block Guard
```

永远允许。

---

# 103. Change Freeze Violation

使approval：

```text
STALE
```

---

# 104. Approval Expiry

到window/expiry：

```text
EXPIRED
```

不得复用。

---

# 105. M16-W08 — FinalPreFlightSnapshot

必须在权限增加前即时收集。

至少：

```text
finalPreFlightId
approvalId
planHash
productionReleaseHash
runtimeIdentityHash
configHash
RiskPolicyHash
ChampionHash
accountIdentity
Market status
ClockHealth
Reconciliation
UNKNOWN count
Integrity
Incident
Restriction
DB capacity
Redis health
private stream
Guard state
LiveTradingControl state
observedAt
result
preFlightHash
```

---

# 106. Final Preflight Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 107. Final Preflight PASS Required

---

# 108. No Last-Second Ignore

Operator不能点击：

```text
Proceed Anyway
```

绕过non-waivable failure。

---

# 109. Final Preflight Freshness

必须是：

```text
immediately before activation
```

具体时间policy化。

---

# 110. Final Preflight Is Backend-Authoritative

浏览器不计算。

---

# 111. Initial State Before Activation

必须：

```text
Guard = BLOCKED
LiveTradingControl = DISABLED or launch-plan allowed EXIT_ONLY state
Stage1 cap = active
no incompatible restriction
```

---

# 112. M16-W09 — Activation Sequence

正式顺序：

```text
1. verify exact GoLiveApproval current
2. verify FinalPreFlight PASS current
3. verify Stage 1 cap active
4. ARM ProductionSideEffectGuard
5. read back Guard persisted state
6. re-check no critical state change
7. update LiveTradingControl per approved plan
8. read back persisted LiveTradingControl
9. re-check restriction/readiness
10. start ObservationWindow
```

---

# 113. Guard First

```text
Stage 1 cap
→ Guard ARMED
→ Live control
```

---

# 114. Guard ARM Command

必须：

```text
Human
Idempotency-Key
planHash
approvalHash
expectedRevision
reason
audit
```

---

# 115. Guard Arm Failure

```text
Live enable forbidden
```

---

# 116. Guard Persisted Verification

不能只看HTTP response。

---

# 117. LiveTradingControl Update

正式允许plan选择：

```text
EXIT_ONLY
or
ENABLED
```

---

# 118. EXIT_ONLY Staging

可先：

```text
EXIT_ONLY
```

验证control/private stream/account路径，再单独Human命令进入：

```text
ENABLED
```

---

# 119. No Auto ENABLED

---

# 120. Live Enable Command

同样：

```text
Human
Idempotency-Key
planHash
approvalHash
finalPreFlightHash
expectedRevision
audit
```

---

# 121. HTTP Timeout During Activation

结果：

```text
UNKNOWN_OUTCOME
```

必须：

```text
query GoLiveExecution
query Guard
query persisted LiveTradingControl
```

不得：

```text
new key / blindly retry new logical activation
```

---

# 122. Post-Enable Verification

必须读取：

```text
LiveTradingControl
Guard
Readiness
Restriction
Stage cap
```

---

# 123. GoLiveExecution

至少：

```text
executionId
planId
approvalId
finalPreFlightRef
status
stepResults
startedAt
guardArmedAt nullable
liveEnabledAt nullable
observationWindowId nullable
abortedAt nullable
completedAt nullable
executionHash
```

---

# 124. GoLiveExecution Status

```text
CREATED
PRE_FLIGHT
ACTIVATING
LIVE_ENABLED
OBSERVING
STABILIZED
COMPLETED
ABORTING
ABORTED
FAILED
INDETERMINATE
```

---

# 125. Step Result

每step：

```text
stepId
result
observedStateBefore
actionRef
observedStateAfter
evidenceRefs
executedBy
executedAt
stepHash
```

---

# 126. Step Idempotency

每mutating step保持：

```text
one logical step
→ one Idempotency-Key
```

---

# 127. Crash During Activation

restart后：

```text
load GoLiveExecution
query persisted Guard/Live states
reconcile step results
fail closed on uncertainty
```

---

# 128. Unexpected Partial Activation

例如：

```text
Guard ARMED
Live DISABLED
```

是合法可恢复中间状态。

不得自动ENABLE。

---

# 129. Unexpected Live Enabled Without Valid Execution

必须：

```text
critical incident
→ tighten permissions
→ investigate
```

---

# 130. M16-W10 — Observation Window

Live enable后必须：

```text
GoLiveObservationWindow
```

---

# 131. Observation Model

```text
observationWindowId
executionId
startsAt
minimumDuration
maximumDuration
observationRequirements
status
snapshots
anomalies
completedAt
observationHash
```

---

# 132. Observation Status

```text
ACTIVE
HEALTHY
DEGRADED
ABORT_REQUIRED
COMPLETED
```

---

# 133. Required Observation Domains

至少：

```text
Market freshness
private stream health
ClockHealth
Reconciliation freshness
UNKNOWN Order count
Order submit/recovery state
Fill ingestion
Position quantity integrity
Portfolio capital integrity
actual fee processing
RiskSnapshot
risk reservations
DB pool/capacity
Redis health
Incident/Alert stream
Integrity findings
OperationalRestriction
Guard
LiveTradingControl
```

---

# 134. Observation Checkpoints

建议policy：

```text
T+1m
T+5m
T+15m
T+30m
T+60m
```

不是硬编码。

---

# 135. No Fixed Times In Domain Code

使用：

```text
ProductionReadinessPolicyVersion / ObservationPolicy
```

---

# 136. LaunchHealthSnapshot

至少：

```text
snapshotId
observationWindowId
observedAt
marketStatus
accountStatus
clockStatus
reconciliationStatus
integrityStatus
riskStatus
orderRecoveryStatus
databaseStatus
redisStatus
incidentStatus
restrictions
guardState
liveControlState
anomalies
snapshotHash
```

---

# 137. Observation Must Produce Evidence

不能：

```text
Looks Fine
```

---

# 138. First Natural Live Order

如果策略自然产生BUY_TRIGGER并通过全部normal gates：

进入heightened observation。

M16绝不：

```text
force market order
manually create BUY_TRIGGER
lower thresholds just to create trade
```

---

# 139. First Trade May Be Delayed

如果Observation Window期间没有自然entry：

不算失败本身。

需要：

```text
launch infrastructure observation evidence
```

FirstLiveTradeEvidence可在后续自然交易产生后补齐，按policy决定LaunchCompletion是否要求它。

---

# 140. First Order Observation

必须跟踪：

```text
Kline
Signal
Edge
StrategyDecision
TradingIntent
TradeEligibility
RiskAdmission
ExecutionRequest
Order
exchange ack/observation
Fill
Position
Portfolio
Risk reservation
Reconciliation
Audit
```

---

# 141. First Order UNKNOWN

立即：

```text
new entry blocked
```

并：

```text
Order Recovery
Incident if policy
```

绝不发第二Order。

---

# 142. First Fill Verification

必须核对：

```text
actual quantity
actual price
actual fee
fee asset / quote valuation
Position quantity
cost basis
Portfolio capital
risk counters
exchange balance
reconciliation
```

---

# 143. FirstLiveTradeEvidence

至少：

```text
evidenceId
executionId
orderId
clientOrderId
fillRefs
positionRef
portfolioSnapshotRefs
riskSnapshotRefs
reconciliationRefs
auditRefs
evidenceHash
```

---

# 144. First Position Round Trip

如果自然完成entry+exit：

必须核对：

```text
AcquisitionCost
NetSellIncome
ReleasedAcquisitionCost
NetProfit
NetProfitRate
capital release
fees
Position CLOSED semantics
```

---

# 145. Profit / Loss Does Not Determine Operational Health

---

# 146. M16-W11 — LaunchAnomaly

至少：

```text
anomalyId
executionId
type
severity
detectedAt
sourceRefs
description
automaticRestrictionRef nullable
incidentRef nullable
status
anomalyHash
```

---

# 147. Anomaly Types

至少：

```text
MARKET_STALE
PRIVATE_STREAM_UNHEALTHY
CLOCK_UNSAFE
RECONCILIATION_MISMATCH
UNKNOWN_ORDER
ORDER_RECOVERY_FAILURE
FILL_PROCESSING_FAILURE
POSITION_INTEGRITY
PORTFOLIO_INTEGRITY
RISK_STATE
DATABASE_CAPACITY
REDIS_DEGRADED
CRITICAL_INCIDENT
RUNTIME_DRIFT
CONFIG_DRIFT
GUARD_CONTROL_MISMATCH
CREDENTIAL_OR_ACCOUNT_IDENTITY
```

---

# 148. Automatic Safety Can Tighten

```text
automatic reduce-only
```

允许：

```text
ENTRY_BLOCK
EXECUTION_HALT
Guard BLOCKED
Live control reduction where formal 10D permits
```

---

# 149. Automatic Safety Cannot Relax

---

# 150. Launch Abort

```text
anomaly / Human decision
→ ABORTING
→ restrictive safe state
→ evidence
→ ABORTED
```

---

# 151. Abort Default

根据是否有真实Position / Order：

```text
LiveTradingControl = DISABLED or EXIT_ONLY
Guard = BLOCKED where safe/appropriate
OperationalRestriction = tightened
```

必须由formal safety rules决定。

---

# 152. Abort ≠ Cancel All

---

# 153. Abort ≠ Force Sell

---

# 154. Existing Positions During Abort

必须继续：

```text
manage safely
```

通常需要：

```text
EXIT_ONLY
```

而不是放弃已有Position。

---

# 155. Existing Orders

必须：

```text
recover/reconcile
```

不能：

```text
forget
```

---

# 156. UNKNOWN During Abort

继续：

```text
recovery first
```

---

# 157. LaunchAbortRecord

至少：

```text
abortId
executionId
reasonCodes
trigger
actor
activePositions
activeOrders
unknownOrders
guardBefore/After
liveControlBefore/After
restrictionBefore/After
incidentRef
abortedAt
abortHash
```

---

# 158. Rollback Decision

Launch failure不自动意味着：

```text
application rollback
```

必须区分：

```text
operational issue
configuration issue
data issue
release defect
schema incompatibility
exchange issue
```

---

# 159. LaunchRollbackDecision

至少：

```text
NO_ROLLBACK
APPLICATION_ROLLBACK
FORWARD_FIX
RESTORE_REQUIRED
HOLD_FOR_INVESTIGATION
```

Human-governed where required。

---

# 160. Rollback Never Auto-Enables Previous Release

---

# 161. Restore

进入：

```text
12C RECOVERY_MODE
```

且：

```text
Live disabled
Guard blocked
fresh reconciliation/readiness required
```

---

# 162. Post-Abort Approval

旧：

```text
ReadinessReview
GoLiveApproval
FinalPreFlight
```

全部不可复用。

---

# 163. M16-W12 — Stabilization

Observation健康后进入：

```text
LaunchStabilization
```

---

# 164. Stabilization Requirements

至少：

```text
minimumDuration
UNKNOWN zero
no critical incident
reconciliation healthy
clock healthy
integrity no blocker
private stream healthy
execution recovery healthy
DB capacity acceptable
risk snapshot ready
no hard breach
```

---

# 165. Optional Minimum Trades

可配置：

```text
minimumCompletedTrades
```

但：

```text
not hardcoded
```

---

# 166. No Forced Trade To Meet Count

---

# 167. Stage Completion

必须：

```text
typed evaluation
```

---

# 168. Stage Advance

Human explicit：

```text
AdvanceLaunchStageCommand
```

---

# 169. Advance Command Preconditions

```text
current stage expected
stage completion PASS
no new blocker
reconciliation fresh
UNKNOWN zero
RiskSnapshot ready
plan/approval current
expectedRevision
```

---

# 170. Expansion Cannot Exceed RiskPolicy

---

# 171. Stage Advance Does Not Rewrite RiskPolicy

---

# 172. Stage Advance Does Not Change Strategy

---

# 173. Champion Change During Launch

默认：

```text
stales approval / requires new review
```

不能在同一launch silently switch。

---

# 174. Stage Regression

可因安全事件快速：

```text
smaller cap
EXIT_ONLY
DISABLED
```

---

# 175. Launch Completion

至少：

```text
completionId
executionId
completedStage
observationWindowHash
stabilizationEvidenceRefs
openKnownIssues
openIncidents
restrictions
decision
completedBy
completedAt
completionHash
```

---

# 176. Completion Decision

```text
COMPLETED
HOLD
ABORTED
```

---

# 177. Completion Policy

必须：

```text
no unresolved critical launch anomaly
required observation completed
required stage stability achieved
required evidence valid
operator handoff complete
```

---

# 178. Launch Completion ≠ End Of Monitoring

转入：

```text
normal production operations
```

---

# 179. Initial Production Operational

只有：

```text
controlled production observation
+ required evidence
+ no unresolved critical issue
+ Human completion where policy requires
```

才可标：

```text
INITIAL_PRODUCTION_OPERATIONAL
```

---

# 180. Initial Production Operational ≠ Unlimited Risk

---

# 181. M16-W13 — Operator Console

M14已有基础页面，M16完成真实workflow。

---

# 182. Required Production Context Header

始终显示：

```text
PRODUCTION
exchange/account
ProductionRelease
LiveTradingControl
Guard
Restriction
Readiness
Launch stage
Observation status
UNKNOWN count
frontend/backend compatibility
```

---

# 183. Readiness Page

必须显示：

```text
context hash
exact release/deployment
evidence snapshot
freshness
blockers
waivers
Human reviewer
decision
staleness
```

---

# 184. No Readiness Score

---

# 185. Go-Live Plan Page

显示：

```text
plan hash
window
operators
stage caps
abort conditions
observation policy
rollback policy
```

---

# 186. Go-Live Approval Page

必须要求：

```text
exact hash confirmation
Human authentication
reason
```

不能只是：

```text
Are you sure?
```

---

# 187. Final Preflight UI

显示：

```text
PASS/FAIL/INDETERMINATE
observedAt
critical dynamic evidence
```

---

# 188. Activation UI

步骤式：

```text
Stage cap
Guard
Live control
Verification
Observation
```

---

# 189. No One-Click Blind Go Live

---

# 190. Guard and Live Must Be Separate Controls

---

# 191. UNKNOWN Activation Outcome

persistent：

```text
UNKNOWN_OUTCOME
```

直到authoritative resolution。

---

# 192. Observation Page

实时展示：

```text
Market
Clock
Private Stream
Reconciliation
UNKNOWN
Orders/Fills
Position/Portfolio
Risk
DB/Redis
Incidents
Integrity
Restrictions
```

---

# 193. First Order Timeline

必须可追踪整条causal chain。

---

# 194. Abort Action

必须：

```text
high visibility
permission reducing
```

---

# 195. Abort Permission Asymmetry

安全收紧权限应比权限增加：

```text
faster / lower approval friction
```

但仍backend-authoritative/audited。

---

# 196. Re-Enable After Abort

必须：

```text
fresh review + approval
```

---

# 197. Operator Console Must Not Offer

```text
Force Trade
Force BUY
Force SELL
Ignore UNKNOWN
Ignore Clock
Waive All
Enable Anyway
```

---

# 198. Audit Events

至少：

```text
PRODUCTION_DEPLOYMENT_STARTED
PRODUCTION_DEPLOYMENT_COMPLETED
POST_DEPLOYMENT_VERIFICATION_COMPLETED
PRODUCTION_ACCEPTANCE_STARTED
PRODUCTION_ACCEPTANCE_COMPLETED
READINESS_EVIDENCE_SNAPSHOT_CREATED
PRODUCTION_READINESS_REVIEWED
GO_LIVE_PLAN_CREATED
GO_LIVE_APPROVED
GO_LIVE_APPROVAL_STALE
FINAL_PREFLIGHT_COMPLETED
LAUNCH_STAGE_CAP_ACTIVATED
PRODUCTION_GUARD_ARMED
LIVE_TRADING_CONTROL_CHANGED
GO_LIVE_OBSERVATION_STARTED
FIRST_LIVE_ORDER_OBSERVED
FIRST_LIVE_FILL_VERIFIED
LAUNCH_ANOMALY_DETECTED
LAUNCH_ABORTED
LAUNCH_STAGE_ADVANCED
LAUNCH_STAGE_REGRESSED
LAUNCH_COMPLETED
```

---

# 199. Every Permission Increase Audit

必须：

```text
effectiveActor
initiatorActor
Human identity snapshot
target
before state
after state
planHash
approvalHash
reason
requestId/correlationId
```

---

# 200. Observability Metrics

至少：

```text
qsp_production_acceptance_check_total{category,result}
qsp_readiness_requirement_total{category,result}
qsp_readiness_blocker_total{category,severity}
qsp_go_live_execution_total{status}
qsp_go_live_step_total{step,result}
qsp_launch_stage_total{stageOrdinal,status}
qsp_launch_observation_snapshot_total{status}
qsp_launch_anomaly_total{type,severity}
qsp_launch_abort_total{reasonClass}
qsp_first_live_order_total{result}
qsp_first_live_fill_verification_total{result}
```

---

# 201. Low Cardinality

不得labels：

```text
orderId
executionId
userId
accountId
releaseId
clientOrderId
```

---

# 202. Launch Alert Routing

M16期间 HIGH/CRITICAL：

```text
must reach attended launch channel
```

---

# 203. Monitoring Blindness

关键telemetry不可用：

```text
block launch / abort as policy
```

不能：

```text
no metrics = healthy
```

---

# 204. SLI Missing

```text
INDETERMINATE
```

---

# 205. Incident Integration

Launch anomaly触发Incident时：

```text
append-only timeline
restriction refs
recovery evidence
```

---

# 206. M16-W14 — Drill Strategy

在真实Go-Live前必须完成分层演练。

---

# 207. Drill Level 1 — Full Non-Money

使用：

```text
acceptance/staging
FakeExchange
exact release artifact
```

完整：

```text
readiness
approval
preflight
guard
live-control simulation
observation
abort
recovery
```

---

# 208. Drill Level 2 — Testnet

若Binance Testnet覆盖能力足够：

```text
controlled exchange integration
```

但不能替代：

```text
fault injection
UNKNOWN after-send ambiguity
DB crash boundaries
```

---

# 209. Drill Level 3 — Production Dry Run

在Production：

```text
Guard BLOCKED
Live DISABLED
```

执行所有：

```text
readiness
GoLivePlan
approval simulation / dry-run approval path where formal
final preflight
observation readiness
```

但不ARM/ENABLE。

---

# 210. Production Dry Run Must Be Side-Effect Safe

---

# 211. Drill Level 4 — Human Rehearsal

Operators逐步演练：

```text
who approves
who observes
who aborts
who investigates UNKNOWN
who decides rollback
who owns incident
```

---

# 212. Real Go-Live Is Separate

即使所有drill PASS：

```text
still requires fresh Human approval
```

---

# 213. Production Go-Live Execution

只有正式Human批准后可执行。

Codex不自动执行。

---

# 214. Required Tests — Deployment

```text
ProductionReleaseExactArtifactTest
DeploymentUsesM15ArtifactDigestTest
DeploymentLiveDisabledTest
DeploymentGuardBlockedTest
PostDeployRuntimeIdentityTest
PostDeploySchemaTest
PostDeployConfigHashTest
PostDeployUnknownRecoveryTest
UnexpectedLiveEnabledStartupSafetyTest
DeploymentContextStalesPriorReadinessTest
```

---

# 215. Tests — Production Acceptance

```text
ProductionAcceptancePlanHashTest
ProductionAcceptanceExactReleaseTest
ProductionEnvironmentIdentityTest
CredentialEnvironmentBindingTest
NoSecretAcceptanceEvidenceTest
MarketAcceptanceTest
ReconciliationFreshnessTest
UnknownOrderBlocksAcceptanceTest
ChampionAcceptanceTest
RiskPolicyAcceptanceTest
PrivateStreamRecoveryDrillTest
KillSwitchDrillTest
ReArmDrillTest
RestartDrillTest
RedisLossDrillTest
BackupRestoreEvidenceTest
RollbackEvidenceTest
ObservabilityDeliveryTest
OperatorDrillEvidenceTest
ProductionAcceptanceSnapshotTest
```

---

# 216. Tests — Readiness

```text
ProductionReadinessContextHashTest
ReadinessArtifactBindingTest
ReadinessDynamicFreshnessTest
ReadinessMissingEvidenceTest
ReadinessIndeterminateTest
UnknownOrderNonWaivableBlockerTest
ArtifactMismatchBlockerTest
AccountIdentityUnknownBlockerTest
ClockUnsafeBlockerTest
ReconciliationMismatchBlockerTest
CriticalIntegrityBlockerTest
CriticalIncidentBlockerTest
DbCapacityBlockerTest
GenericWaiverAllForbiddenTest
WaiverHumanOnlyTest
WaiverExpiryTest
ReadinessHumanOnlyApprovalTest
AiReadinessApprovalDeniedTest
SystemReadinessApprovalDeniedTest
ContextChangeStalesReadinessTest
```

---

# 217. Tests — Plan / Approval

```text
GoLivePlanHashTest
GoLiveWindowTest
Stage1RestrictiveCapTest
LaunchCapCannotExpandRiskPolicyTest
AtLeastTwoLaunchStagesTest
NoAutomaticStageAdvanceTest
GoLiveApprovalHumanOnlyTest
GoLiveApprovalExactHashesTest
GoLiveApprovalExpiryTest
ConfigChangeStalesApprovalTest
RiskPolicyChangeStalesApprovalTest
ChampionChangeStalesApprovalTest
RestartStalesDynamicEvidenceTest
ChangeFreezeTest
SafetyReductionAllowedDuringFreezeTest
```

---

# 218. Tests — Final Preflight

```text
FinalPreFlightFreshTest
FinalPreFlightUnknownOrderTest
FinalPreFlightClockTest
FinalPreFlightReconciliationTest
FinalPreFlightIntegrityTest
FinalPreFlightIncidentTest
FinalPreFlightRuntimeDriftTest
FinalPreFlightGuardStateTest
FinalPreFlightLiveStateTest
NoProceedAnywayTest
```

---

# 219. Tests — Activation

```text
StageCapBeforeGuardTest
GuardArmIdempotencyTest
GuardArmFailureBlocksLiveTest
GuardPersistedVerificationTest
LiveEnableIdempotencyTest
LiveEnableRequiresValidApprovalTest
LiveEnableRequiresFreshPreflightTest
LiveEnableRequiresGuardArmedTest
LivePersistedVerificationTest
ActivationTimeoutUnknownOutcomeTest
ActivationTimeoutNoNewLogicalCommandTest
CrashAfterGuardBeforeLiveRecoveryTest
CrashAfterLiveBeforeResponseRecoveryTest
UnexpectedPartialActivationTest
UnexpectedEnabledWithoutExecutionIncidentTest
```

---

# 220. Tests — Observation

```text
ObservationWindowRequiredTest
ObservationCheckpointPolicyTest
LaunchHealthSnapshotHashTest
MissingTelemetryIndeterminateTest
FirstOrderFullCausalTraceTest
FirstOrderUnknownBlocksEntryTest
FirstOrderUnknownNoSecondOrderTest
FirstFillActualFeeVerificationTest
FirstFillPositionPortfolioVerificationTest
FirstRoundTripPnlVerificationTest
NoForcedFirstTradeTest
DelayedFirstTradeAllowedTest
PositivePnlDoesNotAutoAdvanceTest
```

---

# 221. Tests — Abort / Recovery

```text
LaunchAnomalyTest
AutomaticSafetyReduceOnlyTest
LaunchAbortNoCancelAllTest
LaunchAbortNoForceSellTest
AbortWithOpenPositionExitOnlyTest
AbortRecoversExistingOrdersTest
AbortUnknownRecoveryTest
RollbackNoAutoLiveTest
RestoreNoAutoRearmTest
PostAbortApprovalInvalidTest
PostAbortFreshReadinessRequiredTest
```

---

# 222. Tests — Stage Advance / Completion

```text
StageAdvanceMinimumDurationTest
StageAdvanceMinimumTradeCountTest
StageAdvanceUnknownZeroTest
StageAdvanceReconciliationFreshTest
StageAdvanceRiskReadyTest
StageAdvanceHumanOnlyTest
StageAdvanceCannotExceedRiskPolicyTest
StageRegressionReduceOnlyTest
ChampionChangeDuringLaunchStalesTest
LaunchCompletionEvidenceTest
LaunchCompletionCriticalAnomalyBlocksTest
InitialProductionOperationalStatusTest
```

---

# 223. Architecture Tests

必须：

```text
GoLive governance cannot create BUY/SELL signal
GoLive governance cannot create TradingIntent
GoLive governance cannot create ExecutionRequest
GoLive governance cannot bypass TradeEligibility
GoLive governance cannot bypass Risk
AI cannot approve Readiness
AI cannot approve GoLive
SYSTEM cannot approve Readiness
SYSTEM cannot approve GoLive
AUTOMATION cannot approve GoLive
deployment module cannot directly enable Live
release module cannot arm Guard
frontend cannot directly mutate DB control state
```

---

# 224. PostgreSQL Testcontainers

覆盖：

```text
approval hashes
readiness snapshots
activation idempotency
step state
crash recovery
observation
anomaly
abort
stage advance
completion
concurrency
```

---

# 225. Concurrency Tests

至少：

```text
two GoLive approvals
approval vs context staleness
two Guard arm commands
Guard arm vs safety restriction
Live enable vs Kill Switch
Live enable vs approval expiry
stage advance vs new UNKNOWN Order
completion vs critical anomaly
abort vs stage advance
```

安全结果：

```text
permission increase only if exact current hashes/revisions still valid
```

---

# 226. Operator Console E2E

至少：

```text
E2E-PROD-READINESS-001
E2E-GOLIVE-APPROVAL-001
E2E-GOLIVE-PREFLIGHT-BLOCK-001
E2E-GUARD-ARM-VERIFY-001
E2E-LIVE-ENABLE-VERIFY-001
E2E-ACTIVATION-UNKNOWN-001
E2E-FIRST-ORDER-UNKNOWN-001
E2E-LAUNCH-ABORT-001
E2E-STAGE-ADVANCE-001
E2E-CONTEXT-STALE-001
```

默认在safe/non-money harness执行。

---

# 227. Real Production Tests

禁止自动CI：

```text
real order placement
real Live enable
real Guard arm
```

这些只在：

```text
Human-attended production workflow
```

执行。

---

# 228. Testnet Evidence

可作为：

```text
exchange integration evidence
```

不能替代：

```text
production config/account/readiness evidence
```

---

# 229. Production Dry-Run Evidence

必须记录：

```text
exact release
exact environment
Guard BLOCKED
Live DISABLED
all checks
```

---

# 230. Rollback Drill

Production-like环境必须实际验证：

```text
exact prior bytes
config
schema compatibility
Live stays disabled
new readiness required
```

---

# 231. DR Drill

必须验证：

```text
restore
→ RECOVERY_MODE
→ Redis rebuild
→ reconciliation
→ integrity
→ Live disabled
→ Guard blocked
```

---

# 232. Required Persistence

建议至少：

```text
production_release
production_deployment
post_deployment_verification

production_acceptance_plan
production_acceptance_run
production_acceptance_check_result
production_acceptance_snapshot

production_readiness_context
readiness_evidence_snapshot
production_readiness_review
readiness_waiver

go_live_plan
go_live_stage
go_live_stage_cap
go_live_approval
go_live_execution
go_live_step_result
final_preflight_snapshot

go_live_observation_window
launch_health_snapshot
first_live_trade_evidence
launch_anomaly
launch_abort
launch_rollback_decision
launch_stage_transition
launch_completion
```

如果M13已建同义表：

```text
extend/reuse
```

不要建立重复authority。

---

# 233. No Duplicate Business Facts

Go-Live表只引用：

```text
Order IDs
Position IDs
Portfolio snapshot refs
Risk snapshot refs
Reconciliation refs
```

不复制其权威字段。

---

# 234. PostgreSQL Authority

Go-Live governance durable state：

```text
PostgreSQL
```

---

# 235. Redis

可缓存：

```text
projection
UI realtime
```

不能成为activation authority。

---

# 236. APIs — Production Acceptance

```http
GET  /api/v1/operations/production-acceptance
GET  /api/v1/operations/production-acceptance/runs/{id}
POST /api/v1/operations/production-acceptance/run-requests
```

---

# 237. APIs — Readiness

```http
GET  /api/v1/operations/production-readiness
GET  /api/v1/operations/production-readiness/reviews/{id}
POST /api/v1/operations/production-readiness/review-requests
POST /api/v1/operations/production-readiness/reviews/{id}/decision-requests
```

---

# 238. APIs — Go-Live Plan

```http
GET  /api/v1/operations/go-live/plans
GET  /api/v1/operations/go-live/plans/{id}
POST /api/v1/operations/go-live/plan-requests
POST /api/v1/operations/go-live/plans/{id}/approval-requests
```

---

# 239. APIs — Preflight

```http
POST /api/v1/operations/go-live/plans/{id}/preflight-requests
GET  /api/v1/operations/go-live/preflights/{id}
```

---

# 240. APIs — Execution

必须typed：

```http
POST /api/v1/operations/go-live/executions
POST /api/v1/operations/go-live/executions/{id}/guard-arm-requests
POST /api/v1/operations/go-live/executions/{id}/live-control-requests
POST /api/v1/operations/go-live/executions/{id}/abort-requests
POST /api/v1/operations/go-live/executions/{id}/stage-advance-requests
POST /api/v1/operations/go-live/executions/{id}/completion-requests
```

实际可以合并为更严格state-machine commands，但不得generic `set-state`。

---

# 241. No Generic Force API

禁止：

```http
POST /live/force-enable
POST /guard/force-arm
POST /readiness/force-pass
POST /restrictions/clear-all
```

---

# 242. Mutation Command Requirements

所有生产敏感command：

```text
HUMAN actor
permission
Idempotency-Key
expectedRevision
exact plan/approval/context hash
reason
AuditActorSnapshot
```

---

# 243. Permission Model

至少：

```text
PRODUCTION_ACCEPTANCE_RUN
PRODUCTION_READINESS_REVIEW
PRODUCTION_READINESS_APPROVE
GO_LIVE_PLAN_MANAGE
GO_LIVE_APPROVE
PRODUCTION_GUARD_ARM
LIVE_CONTROL_CHANGE
LAUNCH_ABORT
LAUNCH_STAGE_ADVANCE
LAUNCH_COMPLETE
```

映射到12A角色。

---

# 244. LIVE_ADMIN

可以是这些permission的主要Human role。

但：

```text
role != wildcard
```

---

# 245. Safety Reduction Permission

Kill Switch / abort / restrictive action可以按10D拥有不同、更快permission path。

---

# 246. No AI Authority

---

# 247. No Automation Approval

Automation可：

```text
collect evidence
evaluate facts
tighten safety
```

不能：

```text
approve launch
increase cap
re-enable Live
```

---

# 248. M16 Requirement Catalog

至少登记：

```text
QSP-15S-REQ-001 M16 may begin only after the same exact ReleaseCandidate has PASS SystemAcceptanceGate, PASS ReleaseCoverageGate, PASS RC ValidationGate, VALID EvidencePack and Human-accepted Production Handoff

QSP-15S-REQ-002 Production deployment must use exact M15-validated artifact bytes and must not rebuild an artifact from the same source revision

QSP-15S-REQ-003 deployment success must not enable LiveTradingControl or arm ProductionSideEffectGuard

QSP-15S-REQ-004 post-deployment verification must prove runtime artifact/build/schema/config identities and must block acceptance on unexplained drift

QSP-15S-REQ-005 production startup after deployment must recover durable Orders/jobs/reconciliation before any permission increase and must not submit new entry orders

QSP-15S-REQ-006 unexpected Live-enabled production startup state must fail safe and must not be trusted merely because it is persisted

QSP-15S-REQ-007 ProductionAcceptance must produce typed/hash-bound evidence for environment/schema/config/credential/market/account/reconciliation/strategy/risk/execution/recovery/DR/observability/operator/rollback checks

QSP-15S-REQ-008 ProductionAcceptance PASS must not imply guaranteed profitability or automatic Go-Live

QSP-15S-REQ-009 unresolved UNKNOWN Orders must block Production Acceptance/Readiness/Go-Live entry permission increase

QSP-15S-REQ-010 Production credential acceptance must verify environment/account/permissions without exposing secret plaintext or requiring a manual real-money test order

QSP-15S-REQ-011 Production execution acceptance must exercise UNKNOWN/private-stream/kill-switch/re-arm/restart/Redis-loss paths using safe drills rather than intentionally creating uncontrolled production financial ambiguity

QSP-15S-REQ-012 backup evidence must include restore-tested/DR evidence and mere backup existence must not be sufficient

QSP-15S-REQ-013 ProductionReadinessContext must bind exact ProductionRelease/Deployment/artifacts/config/schema/RiskPolicy/Champion/account/runtime/current operational evidence

QSP-15S-REQ-014 readiness evidence must be typed/hash-bound/freshness-aware and missing/stale/INDETERMINATE required evidence must not PASS

QSP-15S-REQ-015 UNKNOWN Order, artifact/runtime mismatch, account identity uncertainty, unsafe critical clock, critical integrity, critical incident and critical reconciliation failure must be non-waivable launch blockers

QSP-15S-REQ-016 generic waiver-all behavior must not exist and any allowed waiver must be Human/context-bound/time-bounded and remain visibly WAIVED rather than PASS

QSP-15S-REQ-017 ProductionReadinessReview approval must be Human-only, immutable/hash-bound and distinct from Go-Live approval

QSP-15S-REQ-018 any material deployment/restart/config/RiskPolicy/Champion/credential/account/incident/restriction/integrity/clock/reconciliation/runtime change must stale readiness approval according to policy

QSP-15S-REQ-019 GoLivePlan must bind exact release/readiness context, Human operators, launch window, stage caps, observation policy, abort conditions and completion policy

QSP-15S-REQ-020 initial Live activation must use a clearly restrictive LaunchStageRiskCap and must not default to full account capital exposure

QSP-15S-REQ-021 LaunchStageRiskCap may only tighten ACTIVE RiskPolicy and must never expand or rewrite it

QSP-15S-REQ-022 V1 launch plans must contain at least two stages with all stage expansion requiring explicit Human action

QSP-15S-REQ-023 stage advance must be based on operational correctness/readiness evidence rather than positive PnL or return

QSP-15S-REQ-024 GoLiveApproval must be Human-only and bind exact plan/readiness/context/stage hashes with expiry/window semantics

QSP-15S-REQ-025 change freeze violations affecting launch context must stale GoLiveApproval; emergency safety-tightening actions must remain allowed

QSP-15S-REQ-026 FinalPreFlight must collect fresh authoritative dynamic state immediately before permission increase and must return PASS/FAIL/INDETERMINATE without a Proceed-Anyway bypass for non-waivable blockers

QSP-15S-REQ-027 production activation order must apply Stage 1 cap before Guard ARM and must verify persisted Guard ARMED before any Live ENABLE command

QSP-15S-REQ-028 Guard ARM and LiveTradingControl change must remain separate typed Human commands with idempotency/revision/hash binding and audit

QSP-15S-REQ-029 activation HTTP timeout/connection loss must become UNKNOWN_OUTCOME and must be recovered by querying GoLiveExecution/Guard/Live state rather than issuing a new logical activation command

QSP-15S-REQ-030 post-enable verification must read persisted Guard/Live/Restriction/Readiness states and must not trust HTTP 200 alone

QSP-15S-REQ-031 crashes during partial activation must reconcile durable GoLiveExecution and persisted control states and must fail closed on uncertainty

QSP-15S-REQ-032 Live activation must enter a mandatory GoLiveObservationWindow with typed launch-health snapshots and anomalies

QSP-15S-REQ-033 observation must include Market/private stream/Clock/Reconciliation/UNKNOWN/Order/Fill/Position/Portfolio/Risk/DB/Redis/Incident/Integrity/Restriction states

QSP-15S-REQ-034 the system/operator must not force a BUY/SELL/order merely because no natural first trade occurred during the initial observation period

QSP-15S-REQ-035 the first natural live Order must pass the normal StrategyDecision→Intent→Eligibility→Risk→ExecutionRequest chain with no launch bypass

QSP-15S-REQ-036 a first live Order entering UNKNOWN must immediately block new entries and must never create a second placement with a new clientOrderId

QSP-15S-REQ-037 first Fill verification must use actual exchange quantity/price/fee and must verify Position/Portfolio/risk/reconciliation effects

QSP-15S-REQ-038 first-trade profitability must not be used as proof of launch correctness or as automatic basis for capital expansion

QSP-15S-REQ-039 automatic launch safety actions may only reduce permission/risk and must never automatically relax restrictions, increase launch caps or re-enable Live

QSP-15S-REQ-040 LaunchAbort must not default to cancel-all or force-sell and must preserve safe management/recovery of existing Orders/Positions

QSP-15S-REQ-041 rollback/restore after launch anomaly must leave Live disabled and require fresh readiness/review before re-arm/re-enable

QSP-15S-REQ-042 old Readiness/GoLiveApproval/FinalPreFlight evidence must not be reused after abort or material launch-context change

QSP-15S-REQ-043 stage advance must require minimum duration plus configured operational evidence and must be explicit Human action

QSP-15S-REQ-044 stage regression may be immediate/reduce-only while stage expansion must remain Human-governed

QSP-15S-REQ-045 Champion/StrategyVersion changes during launch must not silently apply under an existing GoLiveApproval and must trigger policy-defined staleness/re-review

QSP-15S-REQ-046 LaunchCompletion must require mandatory observation/stabilization evidence and no unresolved critical launch anomaly

QSP-15S-REQ-047 Initial Production Operational status must not imply unlimited risk or automatic full RiskPolicy utilization

QSP-15S-REQ-048 production Operator Console must simultaneously display PRODUCTION identity, account, LiveTradingControl, Guard, restriction, readiness, launch stage, observation and UNKNOWN state

QSP-15S-REQ-049 M16 UI must not expose Force Trade, Force Enable, Ignore UNKNOWN, Ignore Clock or Waive All shortcuts

QSP-15S-REQ-050 every production permission-increase action must produce immutable AuditActorSnapshot evidence with before/after state and plan/approval hashes

QSP-15S-REQ-051 missing critical telemetry/SLI during launch must be INDETERMINATE/blocking rather than interpreted as healthy

QSP-15S-REQ-052 required HIGH/CRITICAL launch alerts must be routed to an attended operator channel and launch anomalies must not disappear due to acknowledgement alone

QSP-15S-REQ-053 production dry-run must exercise the entire governance flow with Guard BLOCKED and Live DISABLED before real Go-Live

QSP-15S-REQ-054 Testnet may supplement exchange integration evidence but must not replace production environment/account/config/readiness evidence or fault-injection acceptance

QSP-15S-REQ-055 real production Guard ARM/Live ENABLE/order side effects must never run automatically in CI or unattended Codex execution

QSP-15S-REQ-056 all activation/drill APIs must be typed, idempotent/revision-aware where mutating, Human-authorized where permission-increasing and fully audited

QSP-15S-REQ-057 PostgreSQL must remain authority for Go-Live governance/control/evidence and Redis loss must not erase launch state or economic facts

QSP-15S-REQ-058 M0–M15 regressions, architecture boundaries, System Acceptance and production safety invariants must remain green before real activation

QSP-15S-REQ-059 any production-critical M16 step not actually executed must be recorded NOT RUN/BLOCKED/INDETERMINATE and must never be fabricated PASS

QSP-15S-REQ-060 M16 may be considered initially operational only after controlled production observation, required evidence and absence of unresolved critical issues; Codex itself must not self-approve this Human-governed final state
```

全部建议 Q0。

---

# 249. Rejection Conditions — Deployment

任一：

```text
rebuild candidate for production
deploy mutable latest tag
deployment auto enables Live
deployment auto arms Guard
runtime digest mismatch ignored
```

→ M16 reject。

---

# 250. Rejection — Acceptance

```text
account connected → PASS
backup exists → PASS
runbook exists → PASS
no UNKNOWN query executed
credential secret logged
manual tiny production order used as connectivity test
```

---

# 251. Rejection — Readiness

```text
stale Clock accepted
stale Reconciliation accepted
UNKNOWN waived
critical integrity waived
readiness score averages blockers away
AI approves readiness
```

---

# 252. Rejection — Plan

```text
Stage 1 full capital by default
hidden launch cap
auto stage advance
PnL positive triggers expansion
plan lacks abort conditions
```

---

# 253. Rejection — Approval

```text
approval not hash-bound
approval survives config/risk/champion change
SYSTEM approves
AI approves
expired approval reused
```

---

# 254. Rejection — Activation

```text
Live before Guard
Guard ARM failure but Live attempted
HTTP 200 treated persisted truth
timeout → new activation key
browser directly edits control table
```

---

# 255. Rejection — First Trade

```text
no signal → force order
UNKNOWN → second order
first profitable trade → auto expand cap
Fill fee estimated instead of actual
```

---

# 256. Rejection — Abort

```text
abort = cancel all
abort = force sell all
abort discards UNKNOWN
rollback auto enables old release
restore auto re-arms
```

---

# 257. Rejection — Completion

```text
observation skipped
critical anomaly unresolved
telemetry missing but marked healthy
stage timer alone means complete
```

---

# 258. Required Production Dry-Run Chain

在真钱activation之前必须：

```text
exact ProductionRelease
→ deployed
→ post-deploy verified
→ ProductionAcceptance PASS
→ Readiness Review APPROVED
→ GoLivePlan
→ Human dry-run approval flow
→ Final Preflight PASS
→ STOP with Guard BLOCKED / Live DISABLED
```

生成dry-run evidence。

---

# 259. Required Full Non-Money Launch Drill

必须在acceptance/staging执行：

```text
Readiness
→ Approval
→ Stage Cap
→ Guard simulation
→ Live simulation
→ Observation
→ First-order scenario
→ UNKNOWN scenario
→ Abort
→ Recovery
→ Re-review
→ Stage Advance
→ Completion
```

---

# 260. Required Crash Drill

至少：

```text
crash after Guard ARM before Live
crash after Live persisted before client response
crash during observation
```

---

# 261. Required Timeout Drill

```text
Guard command timeout
Live enable timeout
stage advance timeout
```

都不产生新logical action。

---

# 262. Required Race Drill

```text
Kill Switch vs Live enable
UNKNOWN Order arrives vs stage advance
critical incident vs completion
approval expiry vs enable
```

permission increase必须fail closed。

---

# 263. Required Launch Observation Evidence

如果没有自然真钱trade：

仍必须有：

```text
control-plane
market
clock
account
private stream
DB/Redis
reconciliation
integrity
risk
incident
```

证据。

---

# 264. First Natural Trade Evidence Policy

正式policy决定：

```text
required before LaunchCompletion
or
required before later Stage advance
```

但不得强制造单。

---

# 265. Required Documentation

至少：

```text
docs/operations/PRODUCTION-DEPLOYMENT-FINAL.md
docs/operations/PRODUCTION-ACCEPTANCE.md
docs/operations/PRODUCTION-READINESS-REVIEW.md
docs/operations/GO-LIVE-PLAN.md
docs/operations/GO-LIVE-ACTIVATION.md
docs/operations/LAUNCH-OBSERVATION.md
docs/operations/LAUNCH-STAGE-GOVERNANCE.md
docs/operations/LAUNCH-ABORT-AND-RECOVERY.md
docs/operations/FIRST-LIVE-TRADE-VERIFICATION.md
docs/operations/INITIAL-PRODUCTION-OPERATIONS.md
```

---

# 266. Required Runbooks

至少：

```text
docs/runbooks/PRODUCTION-DEPLOYMENT-FINAL.md
docs/runbooks/PRODUCTION-ACCEPTANCE.md
docs/runbooks/PRODUCTION-READINESS-REVIEW.md
docs/runbooks/GO-LIVE-APPROVAL.md
docs/runbooks/GO-LIVE-FINAL-PREFLIGHT.md
docs/runbooks/GO-LIVE-GUARD-ARM.md
docs/runbooks/GO-LIVE-LIVE-CONTROL.md
docs/runbooks/GO-LIVE-ACTIVATION-UNKNOWN.md
docs/runbooks/FIRST-LIVE-ORDER.md
docs/runbooks/FIRST-LIVE-ORDER-UNKNOWN.md
docs/runbooks/LAUNCH-ABORT.md
docs/runbooks/LAUNCH-ROLLBACK.md
docs/runbooks/LAUNCH-RESTORE.md
docs/runbooks/LAUNCH-STAGE-ADVANCE.md
docs/runbooks/LAUNCH-COMPLETION.md
```

---

# 267. AGENTS Update

至少加入：

```text
M16 is the only planned permission-increase path into real-money production Live.
Deployment never implies Production Acceptance, Readiness, Go-Live approval or Live enable.
Production activation always uses exact validated artifact bytes.
Production acceptance proves operational capability, never profitability.
UNKNOWN Order is a non-waivable activation blocker.
Readiness is exact-current-state, not historical green evidence.
AI/SYSTEM/AUTOMATION never approve Readiness or Go-Live.
Initial launch uses restrictive Stage 1 caps and never defaults to full capital exposure.
LaunchStageRiskCap can only tighten Active RiskPolicy.
Stage expansion is Human-only and never PnL-triggered.
FinalPreFlight is mandatory immediately before activation.
Activation order is Stage cap → Guard ARM → verify Guard → Live control → verify Live → observation.
HTTP timeout during activation is UNKNOWN_OUTCOME; never issue a new logical activation blindly.
No forced first trade.
First UNKNOWN blocks new entries and never creates a second order.
Abort is not cancel-all and not force-sell.
Rollback/restore never re-enable Live.
Any material context change invalidates old readiness/approval.
Observation is mandatory and missing telemetry is INDETERMINATE.
Real production permission increase must never run unattended in CI/Codex.
```

---

# 268. PROJECT_STATUS

在实现阶段：

```text
Current Milestone: M16
```

Human正式完成后才可变更：

```text
Platform State: INITIAL_PRODUCTION_OPERATIONAL
```

---

# 269. WORK-QUEUE

登记：

```text
M16-W01 ... M16-W14
M16-EXIT-B01
```

---

# 270. Risk Register

至少：

```text
wrong production artifact
runtime drift after deploy
unexpected Live enabled startup
stale readiness evidence
UNKNOWN Order before launch
account identity mismatch
credential environment mismatch
clock stale at activation
reconciliation stale at activation
critical integrity late finding
DB capacity collapse during launch
private stream loss
activation timeout duplicate command
Guard/Live partial state
Kill Switch vs enable race
stage cap accidentally expands policy
auto capital ramp
forced first trade
first Fill accounting mismatch
first order UNKNOWN
abort cancel-all mistake
abort force-sell mistake
rollback auto-live
restore auto-rearm
missing launch telemetry
approval surviving context change
old frontend during Go-Live
Human operator role confusion
```

---

# 271. Verification Commands

Backend：

```text
cd unx
./mvnw verify
```

Frontend：

```text
cd unm
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
npm run test:e2e
```

仅按repo实际scripts执行。

---

# 272. M15 Regression

M16任何改变后必须至少确认：

```text
SystemAcceptanceGate
ReleaseCoverageGate
RC ValidationGate
EvidencePack
```

对最终candidate仍适用。

如果artifact发生变化：

```text
new candidate
→ rerun M15 as required
```

---

# 273. Critical Rule — M16 Code Change After M15

如果M16发现必须修改Production runtime代码：

```text
STOP launch
→ create new build/candidate
→ rerun affected M15 validation
→ new Production Handoff
```

不能：

```text
hotfix production
→ keep old M15 EvidencePack
```

---

# 274. Config-Only Change

即使无需新artifact：

```text
readiness / production acceptance / approval applicability
```

必须重新评估。

---

# 275. Production Launch Evidence

每次真实Go-Live必须保留：

```text
deployment evidence
ProductionAcceptanceSnapshot
Readiness context/snapshot/review
GoLivePlan
GoLiveApproval
FinalPreFlightSnapshot
Guard arm record
Live control record
GoLiveExecution
ObservationWindow
Health snapshots
anomalies
abort/stage transitions
FirstLiveTradeEvidence if applicable
LaunchCompletion
audit
```

---

# 276. Evidence Survives Restart

---

# 277. No Secret In Launch Evidence

---

# 278. Human Roles

至少明确：

```text
Release Operator
Database Operator
Live Admin
Incident Owner
Observer
Rollback Decision Owner
```

一个人可兼任某些角色，服从12A与组织实际，但权限必须显式。

---

# 279. Separation Of Duties

高风险环境如配置多人approval：

必须支持。

V1不强制组织人数，但backend模型不得阻碍扩展。

---

# 280. Launch Communication Plan

至少：

```text
start notice
current stage
abort channel
incident channel
owner availability
completion notice
```

---

# 281. No Market-Timing Advice

Launch时间依据：

```text
operator availability
change window
system stability
exchange operational status
```

而不是：

```text
预测价格会上涨
```

---

# 282. Required Pre-Go-Live Checklist

由typed state生成，不是authority。

至少：

```text
exact production release
exact deployed digests
M15 gates still applicable
Production Handoff current
post-deploy verification PASS
ProductionAcceptance PASS
readiness APPROVED
GoLivePlan current
approval current
window active
Stage1 cap active
no UNKNOWN
reconciliation fresh/consistent
clock healthy
integrity clear
risk ready
private stream healthy
market ready
DB capacity acceptable
no blocking incident/restriction
Guard BLOCKED before arm
Live DISABLED before activation
operator team present
```

---

# 283. Checklist ≠ Authority

Authority来自：

```text
typed backend state + evidence + Human approvals
```

---

# 284. Full Launch Day Sequence

正式：

```text
1  confirm exact ProductionRelease
2  confirm exact deployment / runtime identity
3  confirm ProductionAcceptance PASS
4  build fresh ProductionReadinessContext
5  Human Readiness Review APPROVED
6  freeze GoLivePlan
7  Human GoLiveApproval
8  enter change freeze
9  collect FinalPreFlightSnapshot
10 require FinalPreFlight PASS
11 activate Stage 1 Risk Cap
12 ARM Guard
13 verify persisted Guard ARMED
14 re-check critical blockers
15 set LiveTradingControl EXIT_ONLY or ENABLED per plan
16 verify persisted LiveTradingControl
17 start ObservationWindow
18 monitor required health domains
19 if natural first Order occurs, heightened trace
20 if first Fill occurs, verify accounting/reconciliation
21 if anomaly, reduce/abort
22 if stabilization complete, Human decides stage advance
23 repeat observation for higher stage
24 Human LaunchCompletion
25 handoff to normal production operations
```

---

# 285. No Implicit Step Skip

每step：

```text
step result + evidence
```

---

# 286. Launch Execution Lock

同一：

```text
environment + account
```

只允许：

```text
one active GoLiveExecution
```

---

# 287. Duplicate Approval

两Human同时approval：

必须通过：

```text
expectedRevision / unique active approval rules
```

避免多个冲突approval。

---

# 288. Guard/Live Revisions

都使用：

```text
optimistic concurrency
```

---

# 289. Abort Is Always Available

在：

```text
ACTIVATING
LIVE_ENABLED
OBSERVING
STABILIZED
```

阶段均应可快速进入restrictive path。

---

# 290. Safety Command During API Degradation

若UI不可用：

必须有：

```text
documented alternate typed operational path
```

例如authenticated CLI/HTTP runbook，但仍：

```text
typed API
Human auth
audit
```

不是数据库直接UPDATE。

---

# 291. No Direct DB Emergency Enable

永远禁止：

```text
UPDATE live_control SET enabled=true
```

作为runbook。

---

# 292. Direct DB Safety Recovery

如极端事故需DB操作：

必须单独formal break-glass governance；V1不以此作为常规路径。

---

# 293. Final M16 Exit Criteria

只有以下均成立：

```text
Exact production release deployed
Post-deployment verification PASS
ProductionAcceptance PASS
ProductionReadinessReview APPROVED
Human GoLiveApproval current
FinalPreFlight PASS
Stage 1 cap enforced
Guard ARM verified
Live state verified
ObservationWindow completed per policy
No unresolved critical launch anomaly
No unresolved UNKNOWN Order
Reconciliation current/consistent
Clock healthy
Integrity non-blocking
Risk state ready
DB capacity acceptable
Required operator/audit evidence complete
LaunchCompletion recorded
```

才可认为：

```text
INITIAL_PRODUCTION_OPERATIONAL
```

---

# 294. Exit Does Not Mean

```text
full capital
full launch-stage expansion
strategy guaranteed profitable
incident-free forever
automatic future re-enable
```

---

# 295. M16 Completion Report

Codex / Operator workflow必须输出：

```text
Milestone: M16
State:
Source Revision:
Production Release:
Build Identity:
Backend Artifact Digest:
Frontend Artifact Digest:
Deployment ID:

M15 Binding:
- ReleaseCandidate:
- SystemAcceptanceGate:
- ReleaseCoverageGate:
- RC ValidationGate:
- EvidencePack:
- Production Handoff:
- hashes current:

Deployment:
- plan:
- artifact identity:
- schema before/after:
- config:
- backup:
- result:
- Live after deploy:
- Guard after deploy:

Post-Deployment Verification:
- runtime identity:
- schema:
- Flyway:
- config:
- process generation:
- Redis:
- jobs:
- order recovery:
- DB capacity:
- observability:
- result:

Production Acceptance:
- plan:
- run:
- environment:
- credential/account:
- market:
- reconciliation:
- Champion:
- RiskPolicy:
- execution dry-run:
- UNKNOWN recovery drill:
- private-stream drill:
- Kill Switch:
- re-arm:
- restart:
- Redis loss:
- backup/restore:
- rollback:
- observability:
- operator/runbook:
- snapshot:
- result:

Readiness:
- context:
- context hash:
- catalog:
- evidence snapshot:
- Market:
- Clock:
- Reconciliation:
- UNKNOWN:
- Integrity:
- Risk:
- Incidents:
- Restriction:
- Capacity:
- SupplyChain:
- Quality:
- Performance:
- DR:
- blockers:
- waivers:
- decision:
- reviewer:
- review hash:

GoLivePlan:
- plan hash:
- window:
- operators:
- communication:
- stages:
- Stage 1 cap:
- abort conditions:
- observation policy:
- rollback policy:

GoLiveApproval:
- actor:
- approval hash:
- context hash:
- expiry:
- status:

Final Preflight:
- snapshot:
- observedAt:
- release/runtime:
- config:
- RiskPolicy:
- Champion:
- Market:
- Clock:
- Reconciliation:
- UNKNOWN:
- Integrity:
- Incident:
- Restriction:
- Capacity:
- Guard:
- Live:
- result:

Activation:
- execution id:
- Stage1 cap:
- Guard arm:
- Guard verification:
- Live control command:
- Live verification:
- timeout/unknown handling:
- step hashes:

Observation:
- window:
- checkpoints:
- market:
- private stream:
- clock:
- reconciliation:
- UNKNOWN:
- orders:
- fills:
- positions:
- portfolio:
- fees:
- risk:
- DB:
- Redis:
- incident:
- integrity:
- restriction:
- anomalies:

First Live Trade:
- occurred: YES / NO
- forced: NO
- order:
- stable clientOrderId:
- UNKNOWN:
- fills:
- actual fees:
- Position:
- Portfolio:
- reconciliation:
- evidence hash:

Abort / Recovery:
- abort occurred:
- reason:
- active orders/positions:
- control reduction:
- no cancel-all:
- no force-sell:
- recovery:
- rollback/restore:
- fresh review required:

Stage Governance:
- stages:
- Stage 1 duration:
- completed trades if policy:
- stage advance evidence:
- Human advances:
- regressions:
- effective risk vs RiskPolicy:

Launch Completion:
- observation complete:
- unresolved critical anomaly:
- UNKNOWN count:
- reconciliation:
- clock:
- integrity:
- risk:
- completion decision:
- completion hash:
- operational handoff:

Operator Console:
- production banner:
- safety header:
- readiness:
- plan/approval:
- preflight:
- activation:
- observation:
- abort:
- stage:
- audit:

Security:
- no secret evidence:
- Human-only approval:
- AI denied:
- SYSTEM denied:
- AUTOMATION denied:
- no direct DB enable:
- production mutation audit:

Tests:
- deployment:
- acceptance:
- readiness:
- plan:
- approval:
- preflight:
- activation:
- observation:
- abort:
- stage:
- concurrency:
- architecture:
- PostgreSQL:
- frontend:
- Playwright:

Drills:
- full non-money:
- Testnet:
- production dry-run:
- crash:
- timeout:
- race:
- rollback:
- DR:
- operator rehearsal:

Verification:
- mvnw verify:
- frontend lint:
- frontend typecheck:
- frontend unit:
- frontend build:
- Playwright:
- M15 gate applicability:
- results:

QSP-15S Requirements:
- covered:
- missing:
- indeterminate:

Known Deviations:
- ...

Production-Critical NOT RUN:
- ...

Blockers:
- ...

Initial Production Operational:
- YES / NO
- Human decision reference:
```

---

# 296. Codex Completion State Before Real Go-Live

如果代码/演练全部完成，但尚未执行真钱Go-Live：

Codex必须输出：

```text
Ready For Review: YES
Real Production Go-Live: NOT RUN
Initial Production Operational: NO
```

这是完全合法的M16 implementation完成状态。

---

# 297. Real Launch Evidence Cannot Be Fabricated

如尚未发生：

```text
First Live Order
First Fill
Observation
LaunchCompletion
```

必须：

```text
NOT RUN
```

不能用Testnet/Fake替代并标Production PASS。

---

# 298. M16 Final Acceptance Criteria

必须至少满足：

1. M15 exact candidate绑定。
2. M15 gates current。
3. EvidencePack current。
4. Production Handoff current。
5. exact production artifact bytes。
6. no rebuild。
7. production release identity。
8. deployment plan exact。
9. Live disabled before deployment。
10. Guard blocked before deployment。
11. deployment no auto Live。
12. deployment no auto Guard。
13. runtime digest verification。
14. frontend digest verification。
15. BuildIdentity verification。
16. schema verification。
17. Flyway verification。
18. ConfigSnapshot verification。
19. RuntimeRevision verification。
20. drift blocking。
21. startup recovery。
22. pending job recovery。
23. UNKNOWN recovery。
24. Redis rebuild。
25. account reconcile。
26. unexpected Live-enabled startup safe。
27. ProductionAcceptancePlan。
28. evidence-based checks。
29. environment identity。
30. account identity。
31. credential environment。
32. no secret output。
33. market acceptance。
34. latest closed Kline freshness。
35. no unresolved market gap。
36. account acceptance。
37. reconciliation fresh。
38. reconciliation consistent。
39. UNKNOWN zero。
40. Champion exact。
41. Promotion evidence。
42. Position origin preserved。
43. RiskPolicy exact。
44. RiskSnapshot ready。
45. no hard breach。
46. execution dry-run no order。
47. UNKNOWN recovery drill。
48. private-stream drill。
49. Kill Switch drill。
50. re-arm drill。
51. managed cancel drill。
52. restart drill。
53. Redis-loss drill。
54. backup current。
55. restore drill evidence。
56. rollback exact bytes。
57. observability accepted。
58. alert delivery accepted。
59. audit accepted。
60. runbook accepted。
61. operator drill evidence。
62. ProductionAcceptanceSnapshot。
63. acceptance PASS not auto live。
64. ProductionReadinessContext。
65. context hash。
66. requirement catalog。
67. static evidence。
68. dynamic evidence。
69. artifact binding。
70. config binding。
71. RiskPolicy binding。
72. Champion binding。
73. account binding。
74. Market freshness。
75. Clock freshness。
76. Reconciliation freshness。
77. Integrity freshness。
78. Risk freshness。
79. Incident current。
80. Restriction current。
81. Capacity current。
82. private stream current。
83. missing evidence blocks。
84. stale evidence blocks。
85. INDETERMINATE blocks。
86. UNKNOWN non-waivable。
87. digest mismatch non-waivable。
88. account unknown non-waivable。
89. clock unsafe non-waivable。
90. integrity critical non-waivable。
91. reconciliation critical non-waivable。
92. incident critical non-waivable。
93. generic waiver-all absent。
94. Human waiver only。
95. waiver expiry。
96. WAIVED visible。
97. Readiness Review。
98. Human reviewer。
99. AI cannot approve。
100. SYSTEM cannot approve。
101. AUTOMATION cannot approve。
102. readiness ≠ GoLive approval。
103. context change stale。
104. GoLivePlan。
105. exact release/deployment binding。
106. exact readiness hash binding。
107. launch window。
108. Human operators。
109. communication plan。
110. stage definitions。
111. at least 2 stages。
112. Stage1 restrictive。
113. no full-capital default。
114. Stage cap versioned。
115. cap visible。
116. cap restrictive only。
117. effective min semantics。
118. no RiskPolicy rewrite。
119. stage advance requirements。
120. no PnL auto advance。
121. no auto stage advance。
122. stage regression reduce-only。
123. abort conditions。
124. GoLiveApproval。
125. Human-only approval。
126. exact plan hash。
127. exact readiness hash。
128. exact Stage1 hash。
129. approval expiry。
130. change freeze。
131. safety tighten allowed。
132. config change stale。
133. Risk change stale。
134. Champion change stale。
135. deployment change stale。
136. credential change stale。
137. account change stale。
138. FinalPreFlightSnapshot。
139. final preflight fresh。
140. release identity current。
141. runtime identity current。
142. config current。
143. risk current。
144. Champion current。
145. Market current。
146. Clock current。
147. Reconciliation current。
148. UNKNOWN zero current。
149. Integrity current。
150. Incident current。
151. Restriction current。
152. DB capacity current。
153. private stream current。
154. no proceed-anyway。
155. Stage1 cap before Guard。
156. Guard command typed。
157. Guard Human。
158. Guard idempotency。
159. Guard revision。
160. Guard plan hash。
161. Guard persisted verification。
162. Guard failure blocks Live。
163. Live control separate。
164. EXIT_ONLY supported if plan。
165. Live Human command。
166. Live idempotency。
167. Live approval hash。
168. Live preflight hash。
169. Live persisted verification。
170. HTTP 200 not authority。
171. activation timeout UNKNOWN。
172. no new logical activation。
173. GoLiveExecution durable。
174. step results durable。
175. crash recovery。
176. partial activation safe。
177. unexpected enabled incident。
178. ObservationWindow mandatory。
179. observation duration policy。
180. observation checkpoints。
181. Market monitoring。
182. private stream monitoring。
183. Clock monitoring。
184. Reconciliation monitoring。
185. UNKNOWN monitoring。
186. Order monitoring。
187. Fill monitoring。
188. Position monitoring。
189. Portfolio monitoring。
190. fee monitoring。
191. Risk monitoring。
192. DB monitoring。
193. Redis monitoring。
194. Incident monitoring。
195. Integrity monitoring。
196. restriction monitoring。
197. launch health snapshots。
198. no “looks fine”。
199. no forced first trade。
200. delayed first trade semantics。
201. first order normal gates。
202. full causal trace。
203. first UNKNOWN entry block。
204. first UNKNOWN no second order。
205. first Fill actual quantity。
206. first Fill actual price。
207. first Fill actual fee。
208. Position verified。
209. Portfolio verified。
210. Risk counters verified。
211. Reconciliation verified。
212. round-trip PnL if available。
213. profitability not operational gate。
214. LaunchAnomaly typed。
215. auto safety tighten-only。
216. no auto relax。
217. LaunchAbort typed。
218. abort ≠ cancel-all。
219. abort ≠ force-sell。
220. open Position safe management。
221. open Order recovery。
222. UNKNOWN recovery during abort。
223. restrictive state after abort。
224. rollback decision typed。
225. rollback no auto Live。
226. restore enters recovery mode。
227. restore no auto re-arm。
228. old approval invalid after abort。
229. fresh readiness required。
230. Stabilization。
231. minimum duration。
232. optional trade count。
233. no forced trades for count。
234. Stage completion typed。
235. stage advance Human。
236. stage advance expectedRevision。
237. stage advance UNKNOWN zero。
238. stage advance reconciliation。
239. stage advance risk ready。
240. stage expansion within RiskPolicy。
241. no strategy change via stage。
242. Champion change stale。
243. stage regression。
244. LaunchCompletion typed。
245. no critical anomaly。
246. observation evidence complete。
247. operational handoff。
248. Initial Production Operational distinct。
249. initial operational ≠ unlimited risk。
250. PRODUCTION header visible。
251. account visible。
252. Live visible。
253. Guard visible。
254. restriction visible。
255. readiness visible。
256. launch stage visible。
257. observation visible。
258. UNKNOWN visible。
259. no readiness score。
260. no one-click blind Go-Live。
261. Guard/Live separate。
262. activation UNKNOWN persistent。
263. abort high-visibility。
264. no Force Trade UI。
265. no Force Enable UI。
266. no Ignore UNKNOWN。
267. no Ignore Clock。
268. no Waive All。
269. audit every increase。
270. audit before/after。
271. audit plan hash。
272. audit approval hash。
273. observability metrics。
274. low-cardinality。
275. HIGH/CRITICAL routing。
276. missing telemetry INDETERMINATE。
277. incident integration。
278. full non-money drill。
279. testnet supplement only。
280. production dry-run。
281. Human rehearsal。
282. real Go-Live separate。
283. deployment tests。
284. acceptance tests。
285. readiness tests。
286. plan tests。
287. approval tests。
288. preflight tests。
289. activation tests。
290. observation tests。
291. abort tests。
292. stage tests。
293. architecture tests。
294. PostgreSQL tests。
295. concurrency tests。
296. Playwright tests。
297. no real production side effect in CI。
298. rollback drill。
299. DR drill。
300. PostgreSQL authority。
301. Redis non-authority。
302. typed APIs。
303. no force API。
304. Human permission increase。
305. AI ceiling。
306. SYSTEM ceiling。
307. AUTOMATION ceiling。
308. requirement mapping。
309. docs updated。
310. runbooks updated。
311. AGENTS updated。
312. PROJECT_STATUS updated。
313. WORK-QUEUE updated。
314. WORK-UNIT-LOG updated。
315. RISK-REGISTER updated。
316. KNOWN-DEVIATIONS explicit。
317. M15 regression current。
318. runtime code change → new M15 candidate。
319. config change reevaluated。
320. launch evidence retained。
321. secret-free evidence。
322. operator roles explicit。
323. communication plan。
324. no market timing logic。
325. checklist generated。
326. checklist not authority。
327. launch execution lock。
328. approval concurrency safe。
329. Guard revision safe。
330. Live revision safe。
331. abort always available。
332. alternate safety path typed/audited。
333. no direct DB enable。
334. Completion Report。
335. real production NOT RUN explicit if not executed。
336. no fabricated first-trade evidence。
337. no fabricated observation evidence。
338. `./mvnw verify` actually run。
339. frontend verification actually run。
340. M16 READY_FOR_REVIEW only before Human acceptance。
341. INITIAL_PRODUCTION_OPERATIONAL only by formal Human-governed evidence。
342. no automatic full capital after completion。

---

# 299. Final Constraint

M16 必须使 QSP 的第一次真钱 Live 从：

```text
“把 Live 开关打开”
```

彻底转变为：

```text
Exact Validated Software
+ Exact Production State
+ Fresh Evidence
+ Human Approval
+ Restricted Initial Risk
+ Technical Guard
+ Persisted Live Control
+ Mandatory Observation
+ Immediate Restrictive Abort
+ Fresh Re-Review After Any Anomaly
```

正式Launch必须始终遵循：

```text
Exact ProductionRelease
→ Exact Deployment
→ ProductionAcceptance
→ Fresh ProductionReadinessContext
→ Human Readiness Approval
→ Immutable GoLivePlan
→ Human GoLiveApproval
→ Final Fresh Preflight
→ Launch Stage 1 Risk Cap
→ Guard ARM
→ Verify Guard
→ Live Control
→ Verify Live
→ Observation Window
→ Stabilization
→ Human Stage Advance
→ Launch Completion
```

绝不：

```text
Deployment success
→ Live
```

绝不：

```text
Champion active
→ Live
```

绝不：

```text
RiskPolicy active
→ Live
```

绝不：

```text
Readiness was green one hour ago
→ Live now
```

绝不：

```text
Guard ARMED
→ assume Live enabled
```

绝不：

```text
HTTP 200
→ assume persisted authority changed
```

绝不：

```text
activation timeout
→ click Enable again with new key
```

绝不：

```text
no BUY_TRIGGER
→ manually place a test order
```

绝不：

```text
first trade profitable
→ expand capital
```

绝不：

```text
UNKNOWN first order
→ send second order
```

绝不：

```text
abort
→ cancel everything
```

绝不：

```text
abort
→ force liquidate everything
```

绝不：

```text
rollback / restore
→ auto Live
```

绝不：

```text
AI / SYSTEM / AUTOMATION
→ approve Go-Live
```

首次เงินจริง风险必须由：

```text
ActiveRiskPolicy
∩ LaunchStageRiskCap
∩ TradeEligibility
∩ LiveRiskGuard
∩ OperationalRestriction
```

共同决定。

Go-Live governance只允许：

```text
grant the possibility of normal production flow
```

不能绕过：

```text
Closed Kline
→ Signal
→ Edge
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ ExecutionRequest
→ Order
```

Observation必须回答：

```text
Market还是新鲜的吗？
Private Stream还连得可靠吗？
Clock还是安全吗？
Reconciliation还是一致的吗？
有没有UNKNOWN？
第一张Order是不是唯一的？
实际Fill手续费是不是正确？
Position数量是不是正确？
Portfolio资本是不是守恒？
Risk reservation有没有泄漏？
数据库有没有出现压力？
Redis丢失会不会影响事实？
有没有新的Integrity finding？
有没有Incident / Restriction？
Guard与Live控制是否与预期完全一致？
```

Launch Completion回答的也不是：

```text
“策略赚钱了吗？”
```

而是：

```text
“这个 exact production system 在受限真钱环境下，
是否已完成必要观察并证明核心执行、恢复、资金、风险和治理路径按设计工作？”
```

只有当这些问题都有：

```text
typed state
+ immutable evidence
+ exact hashes
+ audit
+ Human governance
```

支撑后，QSP 才能从项目实施阶段正式进入：

```text
INITIAL_PRODUCTION_OPERATIONAL
```

而即使到了这里，也仍然必须坚持：

```text
production operational
≠ unrestricted risk
≠ guaranteed profit
≠ permanent approval
```

任何后续：

```text
deployment
restart
critical incident
restore
RiskPolicy change
Champion change
credential/account change
material config change
```

都必须继续服从相同的证据、Readiness 与权限治理原则。
