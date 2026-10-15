# QSP-10F Live Launch Checklist 与 Production Acceptance v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Capability**: Production Launch Gate / Go-Live Checklist /
> Operational Acceptance / Release Evidence\
> **Primary Modules**: cross-cutting (`market`, `account`, `portfolio`,
> `strategy`, `trading`, `research`, `shadow`, `evolution`,
> `infrastructure`)\
> **Backend**: `unx`\
> **Frontend**: `unm`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-02-前端架构-v1.0.md` -
> `QSP-03E-Market数据恢复与Readiness-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md` -
> `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md` -
> `QSP-05D-Order-Fill与手续费模型-v1.0.md` -
> `QSP-05F-PnL与Profit-Exit-v1.0.md` -
> `QSP-06C-Backtest-Runner与Determinism-v1.0.md` -
> `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md` -
> `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md` -
> `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md` -
> `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md` -
> `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md` -
> `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md` -
> `QSP-10D-Live-Operations与Kill-Switch-v1.0.md` -
> `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

10A～10E 已经分别解决：

``` text
Strategy 是否有资格成为 Champion？
真实账户是否一致且 Live Ready？
真实订单如何安全执行与恢复？
运维异常时如何快速收紧权限？
真实资金风险如何设定硬上限？
```

10F 解决最后一个上线前问题：

``` text
在真正允许 Production Live Order Side Effect 之前，
QSP 如何用一套可重复、可审计、不可跳步的验收流程证明：
代码、配置、数据库、账户、策略、风控、执行、恢复、告警、备份、
运维手册和人工操作都已经达到上线标准？
```

正式链路：

``` text
Build Artifact
→ Release Candidate
→ Production Environment Validation
→ Schema/Migration Validation
→ Secret/Credential Validation
→ Market/Data Validation
→ Account/Reconciliation Validation
→ Champion/Evidence Validation
→ Risk Policy Validation
→ Live Execution Dry Run
→ Fault/Recovery Drills
→ Kill Switch / Re-Arm Drill
→ Backup / Restore Drill
→ Observability / Alert Validation
→ Operational Acceptance
→ ProductionAcceptanceSnapshot
→ LaunchAuthorization
→ staged Live activation
```

核心原则：

> **Production Acceptance
> 是"允许进入真实资金阶段"的工程与治理证据，不是"策略未来一定盈利"的证明。部署成功、Shadow
> PASS、Champion
> 存在、账户连接成功，任何单一条件都不能替代完整上线验收。**

------------------------------------------------------------------------

# 2. Core Invariants

必须永久成立：

``` text
deployment success
≠ production acceptance

Champion
≠ launch authorization

Shadow PASS
≠ launch authorization

LiveReadiness READY
≠ launch authorization

RiskPolicy ACTIVE
≠ launch authorization

ProductionAcceptance PASS
≠ guaranteed profitability

ProductionAcceptance PASS
≠ automatic Live ENABLED

LaunchAuthorization
≠ bypass TradeEligibility

LaunchAuthorization
≠ bypass LiveRiskGuard

LaunchAuthorization
≠ bypass Kill Switch

LaunchAuthorization
≠ full-capital deployment

production configuration
must be immutable/auditable per release

production secrets
must never be committed to Git

rollback
must be tested before launch

backup
must be restore-tested, not merely “exists”

incident controls
must be exercised before launch

UNKNOWN order recovery
must be exercised before launch

reconciliation
must be exercised before launch

go-live
must be staged and reversible

PostgreSQL
remains the durable source of truth

Redis
remains rebuildable

release evidence
must survive application restart
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
ProductionRelease
ProductionReleaseArtifact
ReleaseManifest
EnvironmentFingerprint
ProductionAcceptancePlan
ProductionAcceptanceRun
ProductionAcceptanceCheck
ProductionAcceptanceEvidence
ProductionAcceptanceStatus
LaunchAuthorization
LaunchPhase
LaunchStage
staged capital activation
dry-run/live-side-effect guard
go-live preflight
production configuration freeze
schema migration acceptance
backup/restore acceptance
secret/credential acceptance
market acceptance
account acceptance
reconciliation acceptance
Champion/promotion evidence acceptance
risk policy acceptance
execution acceptance
UNKNOWN recovery drill
private-stream recovery drill
kill-switch drill
re-arm drill
emergency managed-cancel drill
restart drill
database failover/restart drill
Redis loss drill
frontend operational acceptance
observability acceptance
alert routing acceptance
audit acceptance
runbook acceptance
operator training acceptance
rollback acceptance
launch-day checklist
post-launch stabilization
production acceptance persistence
public APIs
frontend release console
events
metrics
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

10F 不实现：

``` text
CI/CD vendor-specific pipeline
Kubernetes
Spring Cloud
multi-region active-active
zero-downtime global deployment
automatic production rollout
automatic database failover orchestration
external incident-management vendor integration
automatic financial decision-making
strategy performance guarantee
automatic Champion selection
automatic Live enable
automatic capital increase
automatic risk-limit loosening
automatic rollback based solely on PnL
automatic liquidation
```

V1 仍保持：

``` text
Docker Compose / controlled production host deployment
Modular Monolith
PostgreSQL
Redis
explicit human-controlled Live activation
```

------------------------------------------------------------------------

# 5. Acceptance Philosophy

上线验收回答：

``` text
“系统是否具备按设计运行和失败恢复的能力？”
```

不回答：

``` text
“策略会不会赚钱？”
```

------------------------------------------------------------------------

# 6. Evidence-Based Acceptance

每项验收必须产生：

``` text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

并绑定证据。

------------------------------------------------------------------------

# 7. No Checkbox-Only Acceptance

禁止：

``` text
operator clicks "done"
without evidence
```

高风险检查必须引用：

``` text
hash
snapshot
test result
drill result
query result
audit record
artifact checksum
```

------------------------------------------------------------------------

# 8. ProductionRelease

建议：

``` text
ProductionRelease
├── productionReleaseId
├── releaseVersion
├── gitRevision
├── backendArtifactHash
├── frontendArtifactHash
├── migrationSetHash
├── configurationSchemaVersion
├── runtimeCodeRevision
├── buildTime
├── buildEnvironment
├── status
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 9. Release Status

``` text
CANDIDATE
ACCEPTANCE_RUNNING
ACCEPTED
REJECTED
DEPLOYED
RETIRED
```

------------------------------------------------------------------------

# 10. Release Version

必须是人类可读版本。

示例：

``` text
2026.09.29-rc1
1.0.0
```

项目可选择一种规则，但必须稳定。

------------------------------------------------------------------------

# 11. Git Revision

必须绑定：

``` text
full commit SHA
```

不是：

``` text
branch name only
```

------------------------------------------------------------------------

# 12. Dirty Tree

生产 Release build 禁止：

``` text
dirty working tree
```

------------------------------------------------------------------------

# 13. Build Reproducibility Evidence

至少记录：

``` text
Java version
Maven version
Node version
frontend lockfile hash
backend dependency lock/effective pom hash
artifact hash
```

------------------------------------------------------------------------

# 14. Backend Artifact

建议：

``` text
Spring Boot executable JAR/container image digest
```

------------------------------------------------------------------------

# 15. Frontend Artifact

记录：

``` text
bundle/container digest
```

------------------------------------------------------------------------

# 16. Docker Image Digest

若使用 image：

``` text
must pin by digest for production acceptance
```

不要只记录：

``` text
latest
```

------------------------------------------------------------------------

# 17. ReleaseManifest

建议：

``` text
ReleaseManifest
├── releaseVersion
├── gitRevision
├── backendArtifact
├── frontendArtifact
├── dbMigrationVersions
├── runtimeCodeRevision
├── supportedDbVersion
├── supportedRedisVersion
├── supportedJavaVersion
├── supportedNodeVersion
├── productionConfigSchemaVersion
├── featureFlags
└── manifestHash
```

------------------------------------------------------------------------

# 18. Manifest Immutable

Release Candidate 创建后：

``` text
manifest immutable
```

任何 artifact/config schema 改变：

``` text
new Release Candidate
```

------------------------------------------------------------------------

# 19. EnvironmentFingerprint

Production Acceptance 必须绑定具体环境：

``` text
EnvironmentFingerprint
├── environment
├── hostFingerprint
├── osVersion
├── javaVersion
├── postgresVersion
├── redisVersion
├── timezone
├── locale
├── containerRuntimeVersion
├── databaseIdentity
├── accountBindingIdentity
├── networkEnvironmentClass
└── environmentHash
```

------------------------------------------------------------------------

# 20. No Secret In Fingerprint

禁止：

``` text
API key
secret
password
private key
raw connection password
```

------------------------------------------------------------------------

# 21. Timezone

Production host：

``` text
UTC
```

推荐强制。

即使 OS 不是 UTC：

``` text
QSP business time must remain Instant/UTC
```

------------------------------------------------------------------------

# 22. Clock Validation

Acceptance 检查：

``` text
system clock sane
NTP/time sync healthy
ExchangeTimeService skew safe
```

------------------------------------------------------------------------

# 23. ProductionAcceptancePlan

正式：

``` text
ProductionAcceptancePlan
├── acceptancePlanId
├── planVersion
├── requiredCheckDefinitions
├── requiredDrills
├── requiredApprovals
├── schemaVersion
├── planHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 24. Plan Versioned

新增/修改上线 gate：

``` text
new plan version
```

------------------------------------------------------------------------

# 25. ProductionAcceptanceRun

建议：

``` text
ProductionAcceptanceRun
├── acceptanceRunId
├── productionReleaseId
├── acceptancePlanId
├── environmentHash
├── status
├── startedAt
├── completedAt nullable
├── startedBy
├── completedBy nullable
├── checkSummary
├── acceptanceHash nullable
└── rowVersion
```

------------------------------------------------------------------------

# 26. Acceptance Status

``` text
CREATED
RUNNING
PASS
FAIL
INDETERMINATE
CANCELLED
```

------------------------------------------------------------------------

# 27. PASS

仅当：

``` text
all REQUIRED checks PASS
```

且无 unresolved blocking evidence。

------------------------------------------------------------------------

# 28. FAIL

至少一个 REQUIRED check：

``` text
FAIL
```

------------------------------------------------------------------------

# 29. INDETERMINATE

例如：

``` text
required evidence unavailable
drill interrupted
hash mismatch
external dependency unavailable
```

------------------------------------------------------------------------

# 30. NOT_APPLICABLE

仅对 plan 明确：

``` text
optional/conditional check
```

可用。

------------------------------------------------------------------------

# 31. Acceptance Check

建议：

``` text
ProductionAcceptanceCheck
├── checkCode
├── category
├── severity
├── required
├── status
├── actual
├── expected
├── evidenceRefs
├── startedAt
├── completedAt
├── executedBy
└── checkHash
```

------------------------------------------------------------------------

# 32. Check Severity

``` text
INFO
WARNING
BLOCKING
CRITICAL
```

------------------------------------------------------------------------

# 33. Required Check

`required=true`：

``` text
must PASS
```

不能：

``` text
WARNING override
```

------------------------------------------------------------------------

# 34. Manual Override

V1 不提供：

``` text
override required failed check
```

------------------------------------------------------------------------

# 35. Why No Override

真实资金 Launch Gate 若允许：

``` text
“我知道失败但继续”
```

会让验收失去约束力。

未来 break-glass 必须单独设计。

------------------------------------------------------------------------

# 36. Acceptance Categories

正式：

``` text
BUILD
DEPENDENCY
CONFIGURATION
DATABASE
BACKUP_RESTORE
SECURITY
MARKET
ACCOUNT
RECONCILIATION
STRATEGY
PROMOTION
RISK
EXECUTION
RECOVERY
OPERATIONS
OBSERVABILITY
FRONTEND
RUNBOOK
OPERATOR
ROLLBACK
LAUNCH
```

------------------------------------------------------------------------

# 37. Production Configuration Freeze

上线 Release 必须绑定：

``` text
ProductionConfigSnapshot
```

------------------------------------------------------------------------

# 38. ProductionConfigSnapshot

建议：

``` text
configSnapshotId
releaseId
configSchemaVersion
nonSecretConfig
secretReferenceNames
featureFlags
configHash
createdAt
```

------------------------------------------------------------------------

# 39. Secret Values Excluded

只记录：

``` text
credentialRef name/alias
secret key name
```

不记录实际值。

------------------------------------------------------------------------

# 40. Config Hash

包含：

``` text
all non-secret production behavior-affecting values
```

------------------------------------------------------------------------

# 41. Config Drift

部署后配置与 accepted configHash 不一致：

``` text
ProductionAcceptance no longer current
```

------------------------------------------------------------------------

# 42. Runtime Config Change

影响 Live 行为的生产配置变更：

``` text
must create new operational/config evidence
```

重大变更要求新 Acceptance Run。

------------------------------------------------------------------------

# 43. Which Changes Require Full Re-Acceptance

至少：

``` text
live trading flags
execution flags
risk subsystem flags
database connection topology
exchange account binding
credential ref
symbol set
market intervals
risk policy schema
execution timeout policy
UNKNOWN recovery policy
reconciliation max age
private stream processing threshold
```

------------------------------------------------------------------------

# 44. Minor Non-Behavior Config

例如：

``` text
log verbosity
UI display preference
```

可不要求完整重验。

需明确分类。

------------------------------------------------------------------------

# 45. Database Version Acceptance

Production acceptance 必须验证：

``` text
PostgreSQL supported version
```

与 ReleaseManifest 一致。

------------------------------------------------------------------------

# 46. Redis Version Acceptance

同理。

------------------------------------------------------------------------

# 47. Java Runtime Acceptance

必须是：

``` text
supported Java 25 LTS line
```

具体 patch 记录。

------------------------------------------------------------------------

# 48. Node Runtime

仅构建环境需要生产 server Node 时才 relevant。

前端静态部署则记录 build Node version。

------------------------------------------------------------------------

# 49. Migration Set

所有 Flyway migration：

``` text
version
checksum
order
```

进入：

``` text
migrationSetHash
```

------------------------------------------------------------------------

# 50. Migration Preflight

上线前运行：

``` text
Flyway validate
```

必须 PASS。

------------------------------------------------------------------------

# 51. Migration Dry Run

在：

``` text
production-like database clone
```

执行 migration。

------------------------------------------------------------------------

# 52. Migration Timing

记录：

``` text
duration
locks
largest table impact
```

------------------------------------------------------------------------

# 53. Migration Rollback Philosophy

Flyway forward migration：

``` text
不假定自动 down migration
```

必须有：

``` text
release rollback plan
```

------------------------------------------------------------------------

# 54. Destructive Migration

V1 production launch 禁止：

``` text
drop authoritative trading columns/tables
delete historical Orders/Fills/Positions
```

作为普通上线 migration。

------------------------------------------------------------------------

# 55. Expand/Contract

涉及 schema 演进时优先：

``` text
expand
→ deploy compatible code
→ verify
→ later contract
```

------------------------------------------------------------------------

# 56. Database Backup Acceptance

Launch 前必须有：

``` text
fresh PostgreSQL backup
```

------------------------------------------------------------------------

# 57. Backup Is Not Enough

必须完成：

``` text
restore drill
```

------------------------------------------------------------------------

# 58. Restore Drill

在隔离环境：

``` text
restore backup
→ start compatible QSP
→ validate key counts/hashes
→ query Orders/Fills/Positions/Portfolio
→ validate Flyway history
```

------------------------------------------------------------------------

# 59. Backup Freshness

配置：

``` text
productionAcceptance.maxBackupAge
```

------------------------------------------------------------------------

# 60. Backup Evidence

记录：

``` text
backupId
backupTime
backupSize
checksum
storageClass
restoreDrillId
restoreResult
```

不记录 secret storage credential。

------------------------------------------------------------------------

# 61. RPO/RTO

V1 必须显式配置目标：

``` text
Recovery Point Objective
Recovery Time Objective
```

具体数值由部署方决定，不硬编码。

------------------------------------------------------------------------

# 62. RPO/RTO Acceptance

Restore drill 结果必须证明：

``` text
actual recovery procedure
```

与目标可接受。

------------------------------------------------------------------------

# 63. Redis Loss Drill

因为 Redis 可重建：

``` text
stop/clear Redis
→ restart/reconnect
→ QSP rebuild cache
→ authoritative PostgreSQL facts unchanged
```

------------------------------------------------------------------------

# 64. Redis Loss Must Not Lose

``` text
Order
Fill
Position
Portfolio
Risk Policy
Risk Reservation
Champion
Operational Incident
```

------------------------------------------------------------------------

# 65. PostgreSQL Restart Drill

模拟：

``` text
DB restart
```

验收：

``` text
no duplicate Orders
unresolved live facts recover
startup guard blocks mutation
reconciliation runs
risk reservations recover
```

------------------------------------------------------------------------

# 66. Application Restart Drill

在存在：

``` text
open Position
non-terminal Order or simulated recovery fixture
```

的测试/演练环境执行。

------------------------------------------------------------------------

# 67. Restart Acceptance

必须验证：

``` text
no auto new BUY before recovery
```

------------------------------------------------------------------------

# 68. Secrets Acceptance

必须验证：

``` text
no production secret in Git
no production secret in build artifact
no production secret in frontend bundle
no production secret in logs
no production secret in DB business tables
```

------------------------------------------------------------------------

# 69. Credential Binding Acceptance

检查：

``` text
credentialRef exists
environment matches PRODUCTION
permissions expected
withdraw permission not required
```

------------------------------------------------------------------------

# 70. Least Privilege

Binance credential V1 应只具备业务需要的：

``` text
Spot trading/read account
```

不需要：

``` text
withdrawal
```

------------------------------------------------------------------------

# 71. Withdrawal Permission

若 credential 具备 withdrawal permission：

``` text
BLOCKING acceptance failure
```

除非未来专门 security spec 改变。

------------------------------------------------------------------------

# 72. Account Identity

Production account binding 必须与 acceptance evidence 一致。

------------------------------------------------------------------------

# 73. Wrong Account Guard

任何：

``` text
account key / environment / portfolio binding
```

不匹配：

``` text
FAIL
```

------------------------------------------------------------------------

# 74. Testnet/Production Separation

必须验证：

``` text
production release cannot bind TESTNET account
```

反之亦然。

------------------------------------------------------------------------

# 75. Market Acceptance

至少检查：

``` text
WebSocket market connection
REST history access
closed-Kline persistence
KlineClosedEvent
gap detection
gap fill
Market Readiness
data quality
```

------------------------------------------------------------------------

# 76. Market Symbol

必须验证当前启用 symbol 集：

``` text
与 production config 一致
```

------------------------------------------------------------------------

# 77. Interval

首个策略：

``` text
15m
```

但验收读取 config，不写死。

------------------------------------------------------------------------

# 78. Closed Kline Rule

验收必须证明：

``` text
open candle does not trigger production Strategy
```

------------------------------------------------------------------------

# 79. Market Recovery Drill

模拟：

``` text
disconnect
miss one or more closed Klines
reconnect
REST gap fill
RECONCILING
READY
```

------------------------------------------------------------------------

# 80. Market Drill PASS

必须证明：

``` text
no new BUY while gap/recovery unresolved
```

------------------------------------------------------------------------

# 81. Account Acceptance

至少：

``` text
account snapshot fresh
canTrade = true
ownershipMode supported
portfolio binding correct
quote asset correct
enabled symbols correct
```

------------------------------------------------------------------------

# 82. Baseline Acceptance

10B：

``` text
valid AccountBaselineSnapshot
no blocking pre-existing open orders
```

------------------------------------------------------------------------

# 83. Reconciliation Acceptance

Launch 前：

``` text
fresh CONSISTENT reconciliation
```

------------------------------------------------------------------------

# 84. Reconciliation Age

必须小于：

``` text
configured max age
```

------------------------------------------------------------------------

# 85. External Activity

任何未解决：

``` text
EXTERNAL_OPEN_ORDER_DETECTED
EXTERNAL_TRADE_DETECTED
ORPHAN_QSP_EXCHANGE_ORDER
MANAGED_ASSET_SHORTFALL
```

→ FAIL。

------------------------------------------------------------------------

# 86. UNKNOWN Order

Launch Authorization 前：

``` text
zero unresolved UNKNOWN Live Orders
```

------------------------------------------------------------------------

# 87. Account Coverage

必须验证：

``` text
managed quote coverage
managed base coverage
```

无 shortfall。

------------------------------------------------------------------------

# 88. Champion Acceptance

必须存在：

``` text
current Champion
```

用于新 OPEN。

------------------------------------------------------------------------

# 89. Champion Lifecycle

验证：

``` text
one Champion invariant
champion pointer/status consistency
championRevision
```

------------------------------------------------------------------------

# 90. Promotion Evidence Acceptance

当前 Champion 必须关联：

``` text
executed PromotionRequest
PromotionEvidenceSnapshot
PromotionGateEvaluation
Human Approval
PromotionExecution
```

------------------------------------------------------------------------

# 91. Evidence Hash Verification

所有 hash：

``` text
valid
```

------------------------------------------------------------------------

# 92. Runtime Revision

当前 production runtime：

``` text
must match evidence/policy requirements
```

按 10A policy。

------------------------------------------------------------------------

# 93. Strategy Config

Champion config hash 与 accepted evidence 一致。

------------------------------------------------------------------------

# 94. Open Old Positions

允许存在：

``` text
RETIRED StrategyVersion Positions
```

但必须验证：

``` text
originating version still resolvable
ExitDefinition resolvable
```

------------------------------------------------------------------------

# 95. Risk Policy Acceptance

必须存在：

``` text
one ACTIVE LiveRiskPolicyVersion
```

------------------------------------------------------------------------

# 96. Risk Policy Hash

必须有效。

------------------------------------------------------------------------

# 97. Risk Snapshot

Launch 前：

``` text
READY
```

------------------------------------------------------------------------

# 98. Risk Breaches

不得存在阻止 target launch stage 的：

``` text
OPEN hard breach
```

------------------------------------------------------------------------

# 99. HWM Acceptance

如果 Live 风险阶段要求 HWM：

``` text
valid and auditable
```

------------------------------------------------------------------------

# 100. Daily Counter Acceptance

当前 UTC day：

``` text
initialized
consistent
```

------------------------------------------------------------------------

# 101. Risk Reservation Acceptance

Launch 前：

``` text
all non-terminal reservations correlated
```

不可有 orphan reservation。

------------------------------------------------------------------------

# 102. Live Trading Flags

默认验收阶段：

``` text
qsp.live-trading.enabled=false
qsp.live.execution.enabled=false
```

------------------------------------------------------------------------

# 103. Why Both False During Acceptance

避免 Acceptance Drill 意外产生 production side effect。

------------------------------------------------------------------------

# 104. Side-Effect Guard

定义：

``` text
ProductionSideEffectGuard
```

------------------------------------------------------------------------

# 105. Guard States

``` text
BLOCKED
ARMED
```

------------------------------------------------------------------------

# 106. Acceptance Default

整个 acceptance：

``` text
BLOCKED
```

------------------------------------------------------------------------

# 107. Guard Responsibility

在 Binance live adapter 最终 side-effect 边界：

``` text
guard must be ARMED
```

否则硬拒绝。

------------------------------------------------------------------------

# 108. Guard Does Not Replace Other Checks

即使 ARMED：

``` text
all 10B/10C/10D/10E gates still apply
```

------------------------------------------------------------------------

# 109. Arming Is Explicit

只有：

``` text
valid LaunchAuthorization
```

才可 ARMED。

------------------------------------------------------------------------

# 110. Restart

进程启动默认：

``` text
BLOCKED
```

重新加载 durable LaunchAuthorization 后仍要完成 startup safety sequence
才能有效 ARMED。

------------------------------------------------------------------------

# 111. Live Execution Dry Run

在 acceptance 期间用：

``` text
NoSideEffectLiveExecutionAdapter
```

或明确 dry-run mode。

------------------------------------------------------------------------

# 112. Dry Run Must Use Same Request Builder

必须复用：

``` text
LiveOrderRequestFactory
clientOrderId codec
filter validation
fee safety
preflight
risk guard
```

------------------------------------------------------------------------

# 113. Dry Run Does Not Call Binance Place Order

可以调用：

``` text
read-only account/query
```

但绝不下单。

------------------------------------------------------------------------

# 114. Dry Run Evidence

至少保存：

``` text
TradingIntent
eligibility
risk decision
normalized LiveOrderRequest
clientOrderId
side-effect blocked result
```

------------------------------------------------------------------------

# 115. BUY Dry Run

构造合法：

``` text
OPEN_POSITION
```

验证链路到 side-effect guard。

------------------------------------------------------------------------

# 116. SELL Dry Run

使用隔离 fixture/模拟 Position：

``` text
CLOSE_POSITION
```

验证正常请求构造。

不得对真实 Position 发 exchange mutation。

------------------------------------------------------------------------

# 117. Execution Adapter Contract Test

必须在 Testnet/Mock 完成：

``` text
submit accepted
reject
timeout after send
duplicate clientOrderId
partial fill
full fill
cancel race
```

------------------------------------------------------------------------

# 118. Production Read-Only Connectivity

Acceptance 可执行 production read-only：

``` text
time
account
exchange info
order query for known non-mutating case
```

------------------------------------------------------------------------

# 119. No "One Tiny Real Order" Required For Acceptance

10F 不要求用真实资金下一个测试单作为验收前置。

真实首单属于：

``` text
staged launch
```

------------------------------------------------------------------------

# 120. UNKNOWN Recovery Drill

必须通过 fault injection/Testnet 演练：

``` text
submit may-have-sent
→ UNKNOWN
→ reservation retained
→ same clientOrderId query
→ reconcile
→ resolve
```

------------------------------------------------------------------------

# 121. UNKNOWN Drill Evidence

保存：

``` text
Order
SubmitAttempt
RecoveryAttempt
ReconciliationRun
reservation state
final state
```

------------------------------------------------------------------------

# 122. Private Stream Recovery Drill

模拟：

``` text
stream disconnect
→ entry block
→ fills may happen
→ reconnect
→ reconciliation
→ missing Fill imported
→ readiness restored
```

------------------------------------------------------------------------

# 123. Duplicate Event Drill

必须证明：

``` text
duplicate private events
→ one Fill
```

------------------------------------------------------------------------

# 124. Out-of-Order Drill

必须证明：

``` text
FILLED then stale NEW
→ no regression
```

以及：

``` text
old event with missing Fill
→ Fill still imported
```

------------------------------------------------------------------------

# 125. Kill Switch Drill

人工触发：

``` text
BLOCK_ENTRIES
HALT_STRATEGY_EXECUTION
QUARANTINE_ACCOUNT
```

至少在 acceptance environment 验证。

------------------------------------------------------------------------

# 126. Kill-vs-Submit Race Drill

必须 fault inject：

``` text
execution admitted
kill committed
submit boundary check
→ no send
```

------------------------------------------------------------------------

# 127. Re-Arm Drill

验证：

``` text
incident resolved
≠ auto resume
```

必须显式：

``` text
ReArm
```

------------------------------------------------------------------------

# 128. Re-Arm Failure Drill

制造：

``` text
stale reconciliation
```

确认：

``` text
re-arm rejected
```

------------------------------------------------------------------------

# 129. Emergency Managed Cancellation Drill

在 Testnet/Mock：

``` text
build plan
review
confirm
cancel managed order
fill race
```

------------------------------------------------------------------------

# 130. No Sell-All Drill

Acceptance 反而应验证：

``` text
不存在 SellAll/LiquidateAll production API
```

------------------------------------------------------------------------

# 131. Risk Limit Drill

至少：

``` text
position limit
capital utilization
symbol exposure
daily open notional
daily realized loss
drawdown
```

------------------------------------------------------------------------

# 132. Risk Atomicity Drill

并发多 OPEN：

``` text
must not exceed configured limits
```

------------------------------------------------------------------------

# 133. UNKNOWN Risk Reservation Drill

确认：

``` text
UNKNOWN BUY keeps risk budget
```

------------------------------------------------------------------------

# 134. Policy Tightening Drill

激活更严格 risk policy：

``` text
current exposure may breach
→ future entry block
→ no forced sell
```

------------------------------------------------------------------------

# 135. Policy Loosening Drill

确认：

``` text
does not auto clear operational latch
```

------------------------------------------------------------------------

# 136. Startup Guard Drill

应用重启后：

``` text
before recovery/reconciliation
→ no Live mutation
```

------------------------------------------------------------------------

# 137. Startup With Persisted ENABLED

确认：

``` text
still blocked by startup guard
```

------------------------------------------------------------------------

# 138. Redis Loss Drill

确认：

``` text
no authoritative fact loss
```

------------------------------------------------------------------------

# 139. DB Restart Drill

确认：

``` text
startup guard
recovery
reconciliation
risk recovery
```

全部生效。

------------------------------------------------------------------------

# 140. Application Crash Drill

至少覆盖 crash points：

``` text
after Order persisted before send
after SUBMITTING before send
after possible send before response persist
after private inbox commit before Fill apply
after Fill commit before inbox marked processed
```

------------------------------------------------------------------------

# 141. Crash Drill PASS

必须证明：

``` text
no duplicate economic effect
```

------------------------------------------------------------------------

# 142. Backup/Restore Drill

见 56～62 节，必须作为 REQUIRED。

------------------------------------------------------------------------

# 143. Observability Acceptance

必须验证：

``` text
Actuator health
Micrometer metrics
structured logs
alert conditions
dashboard views
SSE operational projections
```

------------------------------------------------------------------------

# 144. Health Endpoint

至少：

``` text
liveness
readiness
```

含义明确。

------------------------------------------------------------------------

# 145. Liveness

不因：

``` text
exchange temporarily disconnected
```

就让 process 被误判死循环重启。

------------------------------------------------------------------------

# 146. Readiness

可反映：

``` text
application dependency readiness
```

但不得与：

``` text
Live Trading Readiness
```

混为一个 Kubernetes-style boolean。

------------------------------------------------------------------------

# 147. System Status Page

必须展示：

``` text
Market
Account
Reconciliation
Champion
Risk
Private Stream
Execution Channel
Operational Overlay
Live Control
Launch Stage
```

------------------------------------------------------------------------

# 148. Alert Acceptance

每个 CRITICAL/HIGH alert：

``` text
must be manually triggered/tested
```

至少验证：

``` text
emission
routing
content
dedup
clear/recovery behavior
```

------------------------------------------------------------------------

# 149. Alert Destination

10F 不绑定具体 vendor。

必须配置至少一个：

``` text
operator-visible route
```

------------------------------------------------------------------------

# 150. Alert Failure

如果 production 没有任何有效 alert route：

``` text
FAIL
```

------------------------------------------------------------------------

# 151. Logging Acceptance

验证：

``` text
correlation IDs
order/clientOrder IDs where appropriate
reason codes
no secrets
UTC timestamps
```

------------------------------------------------------------------------

# 152. Log Retention

必须有：

``` text
retention policy
```

具体期限由部署方配置。

------------------------------------------------------------------------

# 153. DB Audit Acceptance

验证以下 append-only history 可查询：

``` text
Promotion
Champion lifecycle
Live control
Operational incidents
Risk policy
Risk breaches
Production acceptance
Launch authorization
```

------------------------------------------------------------------------

# 154. Frontend Acceptance

至少验证：

``` text
Dashboard
Market
Signals
Decision Logs
Positions
Orders
Trades
Strategies
Backtests
Experiments
System Status
Live Operations
Live Risk
```

------------------------------------------------------------------------

# 155. Live Labels

所有真实交易页面明确：

``` text
LIVE
```

------------------------------------------------------------------------

# 156. Simulation Labels

Paper/Shadow/Backtest 明确：

``` text
SIMULATED / SHADOW / BACKTEST
```

不得混淆。

------------------------------------------------------------------------

# 157. UNKNOWN UI

必须高可见。

------------------------------------------------------------------------

# 158. Kill Switch UI

必须可访问且不被普通行情页面故障阻塞。

------------------------------------------------------------------------

# 159. Risk Banner

Capital Protection 时明确：

``` text
NEW ENTRIES BLOCKED
```

------------------------------------------------------------------------

# 160. Runbook Acceptance

必须存在版本化 runbook。

------------------------------------------------------------------------

# 161. Required Runbooks

至少：

``` text
Production Startup
Production Shutdown
Market Disconnect Recovery
Private Stream Disconnect Recovery
UNKNOWN Order Recovery
Account Reconciliation Failure
Managed Asset Shortfall
External Activity Detection
Kill Switch
Re-Arm
Emergency Managed Cancellation
Database Restart
Redis Loss
Application Crash Recovery
Risk Breach
Champion Rollback
Credential Failure
Backup Restore
Release Rollback
```

------------------------------------------------------------------------

# 162. Runbook Version

绑定：

``` text
release
```

------------------------------------------------------------------------

# 163. Runbook Is Not Just Documentation

Acceptance 要求至少执行关键 runbook drill。

------------------------------------------------------------------------

# 164. Operator Acceptance

上线前至少有明确：

``` text
primary Live operator
backup operator
```

------------------------------------------------------------------------

# 165. Operator Must Demonstrate

至少：

``` text
read System Status
identify UNKNOWN order
trigger Block Entries
trigger Halt
identify reconciliation failure
perform Re-Arm after evidence
read risk breach
locate Champion
locate launch stage
```

------------------------------------------------------------------------

# 166. Operator Role

上线操作账户必须具备：

``` text
LIVE_ADMIN
```

但日常查看可用：

``` text
VIEWER
```

------------------------------------------------------------------------

# 167. No Shared Operator Credential

Production operator identity：

``` text
individual
```

不使用共享用户名。

------------------------------------------------------------------------

# 168. Rollback Acceptance

必须存在：

``` text
ReleaseRollbackPlan
```

------------------------------------------------------------------------

# 169. ReleaseRollbackPlan

建议：

``` text
rollbackPlanId
releaseId
previousReleaseId
applicationRollbackSteps
databaseCompatibilityAssessment
configRollbackSteps
validationSteps
expectedDowntime
riskNotes
planHash
```

------------------------------------------------------------------------

# 170. Rollback Is Not Champion Rollback

区分：

``` text
Release Rollback
= software/config release

Champion Rollback
= strategy lifecycle
```

------------------------------------------------------------------------

# 171. Both May Be Needed

但必须分别执行、分别审计。

------------------------------------------------------------------------

# 172. Database Compatibility

Rollback plan 必须回答：

``` text
old application can read new schema?
```

------------------------------------------------------------------------

# 173. If Not Backward Compatible

Launch：

``` text
FAIL
```

除非有明确：

``` text
restore-from-backup downtime rollback plan
```

且已演练。

------------------------------------------------------------------------

# 174. Rollback Drill

至少在 production-like 环境：

``` text
deploy RC
→ validate
→ rollback app/config
→ start
→ verify
```

------------------------------------------------------------------------

# 175. Rollback Must Preserve Facts

不得丢失：

``` text
Order
Fill
Position
Portfolio
Risk facts
Audit
```

------------------------------------------------------------------------

# 176. Launch Authorization

只有 Acceptance Run：

``` text
PASS
```

才能创建：

``` text
LaunchAuthorization
```

------------------------------------------------------------------------

# 177. LaunchAuthorization

建议：

``` text
LaunchAuthorization
├── launchAuthorizationId
├── productionReleaseId
├── acceptanceRunId
├── acceptanceHash
├── environmentHash
├── configHash
├── accountBindingId
├── portfolioId
├── championVersionId
├── championRevision
├── riskPolicyVersionId
├── authorizationStatus
├── authorizedBy
├── authorizedAt
├── expiresAt
├── launchPlanId
├── authorizationHash
└── immutable
```

------------------------------------------------------------------------

# 178. Authorization Status

``` text
ACTIVE
EXPIRED
REVOKED
CONSUMED
```

------------------------------------------------------------------------

# 179. Human Authorization

V1：

``` text
LIVE_ADMIN
```

显式授权。

------------------------------------------------------------------------

# 180. AI Cannot Authorize Launch

禁止。

------------------------------------------------------------------------

# 181. Authorization Expiry

必须有：

``` text
expiresAt
```

避免验收一周后环境早已变化仍使用旧授权。

------------------------------------------------------------------------

# 182. Suggested Expiry

具体值配置。

不硬编码。

------------------------------------------------------------------------

# 183. Authorization Invalidation

以下任一改变：

``` text
release artifact
environmentHash
configHash
account binding
Champion/revision
risk policy version
blocking incident state
required reconciliation
```

可以使 authorization：

``` text
stale/revoked
```

------------------------------------------------------------------------

# 184. Champion Change Before Launch

LaunchAuthorization 绑定：

``` text
championVersionId
championRevision
```

若改变：

``` text
new acceptance delta/re-authorization required
```

------------------------------------------------------------------------

# 185. Risk Policy Change Before Launch

同理。

------------------------------------------------------------------------

# 186. Config Drift Before Launch

同理。

------------------------------------------------------------------------

# 187. Launch Plan

定义：

``` text
ProductionLaunchPlan
```

------------------------------------------------------------------------

# 188. LaunchPlan Fields

``` text
launchPlanId
releaseId
portfolioId
stageDefinitions
minimumStabilizationDuration
stageAdvanceRequirements
rollbackTriggers
createdBy
createdAt
planHash
```

------------------------------------------------------------------------

# 189. Staged Launch

V1 正式要求：

``` text
Production Live activation
must be staged
```

------------------------------------------------------------------------

# 190. No Full-Capital First Step

第一阶段不得直接：

``` text
使用全部配置允许资本
```

------------------------------------------------------------------------

# 191. Capital Stage Mechanism

通过：

``` text
LaunchStageRiskCap
```

额外收紧 10E Risk Policy。

------------------------------------------------------------------------

# 192. Stage Cap Is Restrictive Overlay

只允许：

``` text
reduce existing risk capacity
```

不能扩大 ACTIVE RiskPolicy。

------------------------------------------------------------------------

# 193. Stage Cap Dimensions

至少可限制：

``` text
maxActivePositionCount
maxOpenPositionQuoteBudget
maxTotalDeployedCapitalQuote
maxDailyOpenNotionalQuote
```

------------------------------------------------------------------------

# 194. Stage Cap Does Not Rewrite Risk Policy

RiskPolicy 仍 immutable。

Stage cap：

``` text
launch operational overlay
```

------------------------------------------------------------------------

# 195. Effective Risk

正式：

``` text
effectiveLimit
=
min(
    ActiveRiskPolicy limit,
    LaunchStage cap if applicable
)
```

------------------------------------------------------------------------

# 196. Launch Stage

建议：

``` text
LaunchStage
├── stageId
├── stageOrdinal
├── name
├── riskCaps
├── minimumDuration
├── minimumCompletedTrades nullable
├── requiredNoCriticalIncident
├── requiredReconciliationHealthy
├── requiredUnknownOrderCountZero
├── requiredRiskSnapshotReady
├── status
└── stageHash
```

------------------------------------------------------------------------

# 197. Stage Status

``` text
PENDING
ACTIVE
COMPLETED
FAILED
CANCELLED
```

------------------------------------------------------------------------

# 198. Stage Count

V1 不硬编码必须三阶段。

计划至少：

``` text
2 stages
```

其中第一阶段为明显收紧的小规模阶段。

------------------------------------------------------------------------

# 199. Example Only

非规范示例：

``` text
Stage 1:
  small capital cap
  small position count

Stage 2:
  larger but still bounded cap

Stage 3:
  full ACTIVE risk policy
```

具体数值由 LaunchPlan 配置。

------------------------------------------------------------------------

# 200. Stage Activation

必须：

``` text
explicit LIVE_ADMIN action
```

------------------------------------------------------------------------

# 201. No Automatic Stage Advance

即使所有指标健康：

``` text
不自动升级到更大资金
```

------------------------------------------------------------------------

# 202. Stage Advance Check

必须验证：

``` text
minimum duration
minimum trades if configured
no unresolved UNKNOWN
no critical incident
reconciliation healthy
risk snapshot READY
no hard risk breach
private stream healthy
execution channel healthy
```

------------------------------------------------------------------------

# 203. Stage Advance Is Not Strategy Evaluation

不根据：

``` text
盈利更多
```

自动提高资金。

------------------------------------------------------------------------

# 204. Performance Is Informational

可以展示：

``` text
PnL
return
fill count
fees
```

但 Stage Advance 主要是：

``` text
operational correctness evidence
```

------------------------------------------------------------------------

# 205. Stage Regression

发生严重异常：

``` text
can regress to smaller cap
or halt
```

------------------------------------------------------------------------

# 206. Restrictive Regression

可自动/人工快速执行。

------------------------------------------------------------------------

# 207. Stage Expansion

只能人工显式。

------------------------------------------------------------------------

# 208. First Real Order

在 Stage 1：

``` text
must pass all normal production gates
```

没有 special bypass。

------------------------------------------------------------------------

# 209. First Order Monitoring

第一个真实 Order 进入：

``` text
heightened observation
```

UI/alerts 重点展示。

------------------------------------------------------------------------

# 210. First Fill Verification

必须人工/自动核对：

``` text
Order identity
Fill quantity
Fill price
commission
Position
Portfolio
exchange balance
reconciliation
```

------------------------------------------------------------------------

# 211. First Trade Pair

完成第一笔逻辑 Position entry/exit 后：

``` text
verify PnL
cost basis
fee
capital release
```

------------------------------------------------------------------------

# 212. Stage 1 Stabilization

不得只因第一单成功立即升阶。

必须满足：

``` text
minimumDuration
```

和可选：

``` text
minimumCompletedTrades
```

------------------------------------------------------------------------

# 213. Launch Day Sequence

正式：

``` text
confirm accepted release
confirm valid LaunchAuthorization
confirm startup guard active
deploy accepted artifacts
verify configHash/environmentHash
run startup recovery
run reconciliation
verify Champion
verify active risk policy
verify no UNKNOWN
verify Operations no blocking incident
verify LiveRiskSnapshot READY
verify private channel
verify market
activate Stage 1 cap
arm side-effect guard
set LiveTradingControl as planned
re-evaluate permission
observe first real order/fill
continue stabilization
```

------------------------------------------------------------------------

# 214. Order of Arming

推荐：

``` text
Stage cap active
→ side-effect guard ARMED
→ LiveTradingControl EXIT_ONLY or ENABLED per launch plan
```

------------------------------------------------------------------------

# 215. EXIT_ONLY Before ENABLED

生产上线可以先：

``` text
EXIT_ONLY
```

验证 private/account/control plane，再显式：

``` text
ENABLED
```

------------------------------------------------------------------------

# 216. No Auto ENABLED

Deploy 完成：

``` text
does not enable
```

------------------------------------------------------------------------

# 217. Side-Effect Guard Arming Record

必须审计：

``` text
who
when
authorizationHash
release
environment
controlRevision
```

------------------------------------------------------------------------

# 218. Launch Abort

任何关键 gate 失败：

``` text
abort launch
```

------------------------------------------------------------------------

# 219. Abort Action

默认：

``` text
DISABLED or EXIT_ONLY
side-effect guard BLOCKED
```

根据是否已有 Position 决定。

------------------------------------------------------------------------

# 220. Existing Positions During Abort

若已经有真实 Position：

``` text
do not abandon
```

选择：

``` text
EXIT_ONLY
```

通常比完全 DISABLED 更适合持续安全管理，但必须由 operator 根据 10D
事实决定。

------------------------------------------------------------------------

# 221. LaunchAbortRecord

记录：

``` text
reason
stage
actor
active Positions
active Orders
UNKNOWN Orders
control state
```

------------------------------------------------------------------------

# 222. Post-Launch Stabilization

Stage 1 后设：

``` text
StabilizationWindow
```

------------------------------------------------------------------------

# 223. Stabilization Monitoring

重点：

``` text
UNKNOWN count
order reject count
reconciliation failures
private-stream reconnects
Fill processing lag
risk rejections
capital accounting drift
fee valuation
alert health
operator interventions
```

------------------------------------------------------------------------

# 224. No Silent Alert During Stabilization

所有 HIGH/CRITICAL alert：

``` text
must be acknowledged
```

------------------------------------------------------------------------

# 225. Stabilization Acceptance

Stage advance 前：

``` text
no unresolved critical condition
```

------------------------------------------------------------------------

# 226. ProductionAcceptanceSnapshot

最终不可变快照：

``` text
ProductionAcceptanceSnapshot
├── productionRelease
├── releaseManifestHash
├── environmentHash
├── configHash
├── migrationSetHash
├── backupRestoreEvidenceHash
├── secretValidationHash
├── marketEvidenceHash
├── accountEvidenceHash
├── reconciliationEvidenceHash
├── championEvidenceHash
├── riskEvidenceHash
├── executionDryRunEvidenceHash
├── recoveryDrillEvidenceHash
├── operationsDrillEvidenceHash
├── observabilityEvidenceHash
├── rollbackEvidenceHash
├── operatorEvidenceHash
├── checkResultsHash
├── acceptanceStatus
├── acceptanceHash
└── immutable
```

------------------------------------------------------------------------

# 227. Acceptance Hash

canonical SHA-256 over semantic evidence.

排除：

``` text
UUID
host thread
UI timestamps
```

但包括：

``` text
release/environment/config identities
```

------------------------------------------------------------------------

# 228. New Release Requires New Acceptance

即使只有一行代码：

``` text
new production artifact
→ new acceptance run
```

可复用部分仍有效的外部证据，但最终 Snapshot 必须新建。

------------------------------------------------------------------------

# 229. Environment Change

生产数据库、账户 binding 等关键环境改变：

``` text
new acceptance required
```

------------------------------------------------------------------------

# 230. Evidence Reuse

例如：

``` text
operator training
runbook version
```

若 plan 允许且未过期，可引用已有 evidence。

必须明确：

``` text
source
expiry
hash
```

------------------------------------------------------------------------

# 231. Acceptance Evidence Expiry

不同 check 可有不同：

``` text
validFor
```

例如：

``` text
backup
reconciliation
credential permission
```

------------------------------------------------------------------------

# 232. Finalization Recheck

Acceptance Run finalize 时：

``` text
recheck evidence freshness
```

------------------------------------------------------------------------

# 233. No Stale PASS

某 check 在开始时 PASS，但 finalize 时已过期：

``` text
run cannot PASS
```

------------------------------------------------------------------------

# 234. Acceptance Persistence

建议表：

``` text
production_release
production_release_manifest
production_config_snapshot
production_acceptance_plan
production_acceptance_run
production_acceptance_check
production_acceptance_evidence
production_acceptance_snapshot
launch_authorization
production_launch_plan
production_launch_stage
production_launch_event
release_rollback_plan
launch_abort_record
```

------------------------------------------------------------------------

# 235. Evidence Table

建议：

``` text
evidenceId
evidenceType
sourceRef
sourceHash
capturedAt
validUntil nullable
metadataJson
evidenceHash
```

------------------------------------------------------------------------

# 236. No Binary Dump Requirement

大日志/报告可存：

``` text
artifact ref
```

DB 只保存：

``` text
hash + metadata + location ref
```

------------------------------------------------------------------------

# 237. Artifact Integrity

外部证据文件：

``` text
checksum
```

必须保存。

------------------------------------------------------------------------

# 238. Audit Retention

Production acceptance/launch authorization：

``` text
no hard delete
```

------------------------------------------------------------------------

# 239. Public API

建议：

``` text
CreateProductionReleaseCommand
GetProductionReleaseQuery
CreateProductionAcceptanceRunCommand
RunProductionAcceptanceCheckCommand
GetProductionAcceptanceRunQuery
ListProductionAcceptanceChecksQuery
FinalizeProductionAcceptanceCommand
GetProductionAcceptanceSnapshotQuery
CreateLaunchAuthorizationCommand
RevokeLaunchAuthorizationCommand
CreateProductionLaunchPlanCommand
ActivateLaunchStageCommand
AdvanceLaunchStageCommand
RegressLaunchStageCommand
AbortProductionLaunchCommand
GetProductionLaunchStateQuery
GetReleaseRollbackPlanQuery
```

------------------------------------------------------------------------

# 240. Check Runner Architecture

定义：

``` text
ProductionAcceptanceCheckRunner
```

------------------------------------------------------------------------

# 241. Check Interface

建议：

``` java
public interface ProductionAcceptanceCheckRunner {
    AcceptanceCheckCode code();
    AcceptanceCheckResult run(AcceptanceCheckContext context);
}
```

------------------------------------------------------------------------

# 242. Check Independence

单个 Check：

``` text
small
typed
auditable
```

不要构建一个巨型：

``` text
runEverything()
```

无法定位原因。

------------------------------------------------------------------------

# 243. Required Check Registry

AcceptancePlan 决定：

``` text
which checks
```

不是代码里暗藏固定 if chain。

------------------------------------------------------------------------

# 244. Check Result Deterministic Where Possible

相同 frozen input：

``` text
same result
```

------------------------------------------------------------------------

# 245. Live External Drill

涉及实时环境的 check：

``` text
must record observation time
```

并有 freshness。

------------------------------------------------------------------------

# 246. Production Side-Effect Boundary

所有真实 Binance mutation：

``` text
must verify ProductionSideEffectGuard
```

------------------------------------------------------------------------

# 247. Architecture Test

确保：

``` text
BinanceExecutionGateway cannot bypass side-effect guard
```

------------------------------------------------------------------------

# 248. Side-Effect Guard Storage

durable：

``` text
production_side_effect_guard_state
```

------------------------------------------------------------------------

# 249. Guard Audit

每次：

``` text
BLOCKED ↔ ARMED
```

append-only audit。

------------------------------------------------------------------------

# 250. Guard Restrictive Transition

``` text
ARMED → BLOCKED
```

可立即执行。

------------------------------------------------------------------------

# 251. Guard Permissive Transition

``` text
BLOCKED → ARMED
```

需要：

``` text
valid ACTIVE LaunchAuthorization
startup guard clear
no blocking operational restriction
```

------------------------------------------------------------------------

# 252. Guard and 10D

若：

``` text
ACCOUNT_QUARANTINE
```

则即使 Guard ARMED：

``` text
no mutation
```

------------------------------------------------------------------------

# 253. Guard and 10E

若 Risk breach：

``` text
OPEN blocked
```

Guard 不覆盖。

------------------------------------------------------------------------

# 254. Guard and Live Flags

所有条件是：

``` text
AND
```

不是 `OR`。

------------------------------------------------------------------------

# 255. LaunchAuthorization Consumption

首次 Stage 1 成功激活后可标：

``` text
CONSUMED
```

但 launch lifecycle 仍保留授权引用。

------------------------------------------------------------------------

# 256. Re-Authorization

若 launch 中断且环境 materially changed：

``` text
new authorization
```

------------------------------------------------------------------------

# 257. Frontend --- Production Release

新增：

``` text
Release / Production Acceptance
```

------------------------------------------------------------------------

# 258. Release View

展示：

``` text
version
git revision
artifact hashes
migration hash
environment
config hash
status
```

------------------------------------------------------------------------

# 259. Acceptance Matrix

分类展示：

``` text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

------------------------------------------------------------------------

# 260. Evidence Drill-Down

每项可查看：

``` text
evidence refs
hashes
timestamps
validity
operator
```

------------------------------------------------------------------------

# 261. Launch Authorization View

展示：

``` text
authorized release
accepted environment
Champion
RiskPolicy
expiresAt
authorizedBy
```

------------------------------------------------------------------------

# 262. Launch Stage View

展示：

``` text
current stage
caps
duration
trade count
unknown orders
incidents
risk status
reconciliation
```

------------------------------------------------------------------------

# 263. Arm Live UX

与普通：

``` text
LiveTradingControl
```

分开显示：

``` text
Production Side Effect Guard
```

------------------------------------------------------------------------

# 264. Arm Confirmation

必须明确显示：

``` text
You are enabling real exchange side effects.
```

------------------------------------------------------------------------

# 265. No Ambiguous Button

禁止按钮只写：

``` text
Start
```

必须明确：

``` text
ARM PRODUCTION LIVE EXECUTION
```

------------------------------------------------------------------------

# 266. Stage Advance Confirmation

显示：

``` text
current cap
new cap
evidence
incidents
unknown orders
risk headroom
```

------------------------------------------------------------------------

# 267. Abort Button

必须始终易访问。

------------------------------------------------------------------------

# 268. Abort Is Restrictive

不需要复杂 approval。

必须需要：

``` text
reason
```

------------------------------------------------------------------------

# 269. Observability Metrics

建议：

``` text
qsp_production_release_info
qsp_production_acceptance_checks_total{status,category}
qsp_production_acceptance_run_status{status}
qsp_production_launch_authorization_state{state}
qsp_production_side_effect_guard{state}
qsp_production_launch_stage{stage}
qsp_production_launch_abort_total{reason}
qsp_production_acceptance_evidence_expired_total{type}
qsp_production_stage_advance_total{result}
```

------------------------------------------------------------------------

# 270. No High Cardinality

禁止 tag：

``` text
releaseId
acceptanceRunId
authorizationId
actorId
```

------------------------------------------------------------------------

# 271. Alerts

至少：

``` text
side-effect guard armed without valid authorization
accepted config drift
release artifact drift
LaunchAuthorization expiring
launch stage has UNKNOWN order
launch stage critical incident
launch stage reconciliation stale
launch stage risk snapshot non-ready
startup guard stuck
backup evidence expired
alert route unhealthy
```

------------------------------------------------------------------------

# 272. Side-Effect Guard Violation

任何：

``` text
mutation attempted while BLOCKED
```

必须：

``` text
reject
metric
structured log
```

正常 dry-run 可标明：

``` text
EXPECTED_BLOCK
```

避免错误告警。

------------------------------------------------------------------------

# 273. Structured Logs

字段：

``` text
releaseVersion
gitRevision
acceptanceRunId
checkCode
checkStatus
launchAuthorizationId
launchStage
sideEffectGuard
configHash
environmentHash
reasonCode
actorId
```

------------------------------------------------------------------------

# 274. Test Strategy

必须覆盖：

``` text
acceptance status logic
evidence expiry
artifact/config hash
migration checks
backup/restore evidence
launch authorization
guard race
restart
stage caps
stage advance
abort
rollback evidence
frontend/API
architecture
PostgreSQL Testcontainers
```

------------------------------------------------------------------------

# 275. Test --- Deployment Success Not Acceptance

仅部署应用。

断言：

``` text
no LaunchAuthorization
guard BLOCKED
```

------------------------------------------------------------------------

# 276. Test --- Champion Not Enough

有 Champion，无 acceptance。

guard 不能 ARMED。

------------------------------------------------------------------------

# 277. Test --- LiveReadiness Not Enough

READY 仍不能绕过 acceptance。

------------------------------------------------------------------------

# 278. Test --- RiskPolicy Not Enough

ACTIVE policy 仍不能 ARMED。

------------------------------------------------------------------------

# 279. Test --- Required Check Fail

Acceptance Run：

``` text
FAIL
```

------------------------------------------------------------------------

# 280. Test --- Required Indeterminate

整体：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 281. Test --- Optional N/A

plan 明确 optional 才允许。

------------------------------------------------------------------------

# 282. Test --- No Manual Override

required FAIL 无 bypass API。

------------------------------------------------------------------------

# 283. Test --- Git Revision

full SHA 持久化。

------------------------------------------------------------------------

# 284. Test --- Dirty Build

release creation rejected。

------------------------------------------------------------------------

# 285. Test --- Artifact Hash

同 artifact stable。

变更 artifact hash changes。

------------------------------------------------------------------------

# 286. Test --- Image Digest

不接受 `latest` 作为 production identity。

------------------------------------------------------------------------

# 287. Test --- Manifest Immutable

RC 创建后不能修改。

------------------------------------------------------------------------

# 288. Test --- Environment Hash

non-secret environment changes可检测。

------------------------------------------------------------------------

# 289. Test --- Secret Excluded

fingerprint/config snapshot 不含 raw secret。

------------------------------------------------------------------------

# 290. Test --- Config Drift

accepted config 与 runtime config 不同：

``` text
authorization invalid
```

------------------------------------------------------------------------

# 291. Test --- Flyway Validate

失败 → acceptance FAIL。

------------------------------------------------------------------------

# 292. Test --- Migration Dry Run

失败 → acceptance FAIL。

------------------------------------------------------------------------

# 293. Test --- Destructive Migration

权威 trading fact drop 被 policy 拒绝。

------------------------------------------------------------------------

# 294. Test --- Backup Freshness

超过 max age → FAIL/INDETERMINATE。

------------------------------------------------------------------------

# 295. Test --- Backup Without Restore Drill

不能 PASS。

------------------------------------------------------------------------

# 296. Test --- Restore Counts

Orders/Fills/Positions 等关键事实一致。

------------------------------------------------------------------------

# 297. Test --- Redis Loss Drill

权威事实不丢。

------------------------------------------------------------------------

# 298. Test --- PostgreSQL Restart

startup guard 生效。

------------------------------------------------------------------------

# 299. Test --- App Restart

recovery 前无新 BUY。

------------------------------------------------------------------------

# 300. Test --- Secret Scan

Git/artifact/frontend/log fixture 无 production secret。

------------------------------------------------------------------------

# 301. Test --- Withdrawal Permission

credential 有 withdrawal → FAIL。

------------------------------------------------------------------------

# 302. Test --- Wrong Production Account

binding mismatch → FAIL。

------------------------------------------------------------------------

# 303. Test --- Testnet Account In Production

FAIL。

------------------------------------------------------------------------

# 304. Test --- Market Closed Kline

open candle 不触发 production evaluation。

------------------------------------------------------------------------

# 305. Test --- Market Gap Drill

gap unresolved 时 no new BUY。

------------------------------------------------------------------------

# 306. Test --- Reconciliation Fresh

CONSISTENT 且 age valid。

------------------------------------------------------------------------

# 307. Test --- External Activity

未解决 external activity → FAIL。

------------------------------------------------------------------------

# 308. Test --- UNKNOWN Zero

有 UNKNOWN → FAIL。

------------------------------------------------------------------------

# 309. Test --- Account Coverage

shortfall → FAIL。

------------------------------------------------------------------------

# 310. Test --- Champion Unique

多 Champion impossible。

------------------------------------------------------------------------

# 311. Test --- Promotion Evidence

Champion lineage 完整。

------------------------------------------------------------------------

# 312. Test --- Promotion Hash Corrupt

FAIL。

------------------------------------------------------------------------

# 313. Test --- Runtime Revision

strict mismatch → FAIL。

------------------------------------------------------------------------

# 314. Test --- Old Position Strategy Resolve

RETIRED version仍可解析 exit。

------------------------------------------------------------------------

# 315. Test --- One Active Risk Policy

通过。

------------------------------------------------------------------------

# 316. Test --- Risk Snapshot Ready

非 READY → FAIL。

------------------------------------------------------------------------

# 317. Test --- Open Risk Breach

blocking breach → FAIL。

------------------------------------------------------------------------

# 318. Test --- Risk Reservation Orphan

FAIL。

------------------------------------------------------------------------

# 319. Test --- Acceptance Live Flags False

dry-run acceptance 中 side effect blocked。

------------------------------------------------------------------------

# 320. Test --- Guard Default Blocked

fresh process：

``` text
BLOCKED
```

------------------------------------------------------------------------

# 321. Test --- Guard Blocks Adapter

Binance mutation path无法绕过。

------------------------------------------------------------------------

# 322. Test --- Dry Run Same Request Builder

字段/normalization 与 Live path 一致。

------------------------------------------------------------------------

# 323. Test --- Dry Run No Place Order

无 external mutation。

------------------------------------------------------------------------

# 324. Test --- UNKNOWN Drill

全链通过。

------------------------------------------------------------------------

# 325. Test --- Private Stream Drill

全链通过。

------------------------------------------------------------------------

# 326. Test --- Duplicate Event Drill

one Fill。

------------------------------------------------------------------------

# 327. Test --- Out-of-Order Drill

无 regression。

------------------------------------------------------------------------

# 328. Test --- Kill Switch Drill

三级限制通过。

------------------------------------------------------------------------

# 329. Test --- Kill Race Drill

最终 side effect blocked。

------------------------------------------------------------------------

# 330. Test --- Re-Arm Drill

resolve 不自动 resume。

------------------------------------------------------------------------

# 331. Test --- Re-Arm Failure Drill

stale evidence不能恢复。

------------------------------------------------------------------------

# 332. Test --- Emergency Cancel Drill

plan/confirm/race semantics通过。

------------------------------------------------------------------------

# 333. Test --- No Sell-All Endpoint

架构/API检查通过。

------------------------------------------------------------------------

# 334. Test --- Risk Limit Drill

各硬限制正确。

------------------------------------------------------------------------

# 335. Test --- Concurrent Risk Admission

无 oversubscription。

------------------------------------------------------------------------

# 336. Test --- Startup Persisted Enabled

仍被 startup guard block。

------------------------------------------------------------------------

# 337. Test --- Crash After Order Persist

恢复正确。

------------------------------------------------------------------------

# 338. Test --- Crash After Possible Send

UNKNOWN/recovery正确。

------------------------------------------------------------------------

# 339. Test --- Crash After Inbox

event不丢。

------------------------------------------------------------------------

# 340. Test --- Crash After Fill Commit

Fill不重复。

------------------------------------------------------------------------

# 341. Test --- Alert Route

关键 test alert 可到达。

------------------------------------------------------------------------

# 342. Test --- No Secret Logs

通过。

------------------------------------------------------------------------

# 343. Test --- Runbook Presence

所有 required runbook 存在且版本匹配。

------------------------------------------------------------------------

# 344. Test --- Operator Drill

required operator steps有 evidence。

------------------------------------------------------------------------

# 345. Test --- Release Rollback

production-like演练成功。

------------------------------------------------------------------------

# 346. Test --- Rollback Preserves Facts

关键事实未丢失。

------------------------------------------------------------------------

# 347. Test --- Acceptance PASS Creates Snapshot

不可变。

------------------------------------------------------------------------

# 348. Test --- Acceptance Hash Deterministic

相同证据 semantic hash 相同。

------------------------------------------------------------------------

# 349. Test --- Expired Evidence At Finalize

不能 PASS。

------------------------------------------------------------------------

# 350. Test --- LaunchAuthorization Requires PASS

非 PASS 不能创建。

------------------------------------------------------------------------

# 351. Test --- AI Cannot Authorize

拒绝。

------------------------------------------------------------------------

# 352. Test --- Authorization Expiry

过期不能 arm。

------------------------------------------------------------------------

# 353. Test --- Champion Changed

authorization invalid。

------------------------------------------------------------------------

# 354. Test --- RiskPolicy Changed

authorization invalid。

------------------------------------------------------------------------

# 355. Test --- Config Changed

authorization invalid。

------------------------------------------------------------------------

# 356. Test --- Side Effect Guard Arm Requires Authorization

通过。

------------------------------------------------------------------------

# 357. Test --- Restart Guard

默认 BLOCKED。

------------------------------------------------------------------------

# 358. Test --- Guard ARMED + Quarantine

仍不能 mutation。

------------------------------------------------------------------------

# 359. Test --- Guard ARMED + Risk Breach

OPEN blocked。

------------------------------------------------------------------------

# 360. Test --- Launch Stage At Least Two

plan validation。

------------------------------------------------------------------------

# 361. Test --- Stage Cap Restrictive Only

不能扩大 risk policy。

------------------------------------------------------------------------

# 362. Test --- Effective Limit Min

正确。

------------------------------------------------------------------------

# 363. Test --- Stage Advance Manual

不会自动发生。

------------------------------------------------------------------------

# 364. Test --- Stage Advance Unknown Order

拒绝。

------------------------------------------------------------------------

# 365. Test --- Stage Advance Critical Incident

拒绝。

------------------------------------------------------------------------

# 366. Test --- Stage Advance Stale Reconciliation

拒绝。

------------------------------------------------------------------------

# 367. Test --- Stage Advance Risk Not Ready

拒绝。

------------------------------------------------------------------------

# 368. Test --- Stage Minimum Duration

未达到拒绝。

------------------------------------------------------------------------

# 369. Test --- Stage Minimum Trades

配置后未达到拒绝。

------------------------------------------------------------------------

# 370. Test --- Stage Regression

可快速降低 cap。

------------------------------------------------------------------------

# 371. Test --- First Fill Verification

order/fill/fee/portfolio/reconciliation一致。

------------------------------------------------------------------------

# 372. Test --- First Position Round Trip

PnL/cost basis/capital release正确。

------------------------------------------------------------------------

# 373. Test --- Launch Abort

guard BLOCKED/control restrictive。

------------------------------------------------------------------------

# 374. Test --- Abort With Position

不删除/不 fake-close Position。

------------------------------------------------------------------------

# 375. Test --- Stabilization Critical Alert

不能 stage advance。

------------------------------------------------------------------------

# 376. Test --- New Release New Acceptance

artifact change强制新 run。

------------------------------------------------------------------------

# 377. Test --- Environment Change

关键环境变更强制新 run。

------------------------------------------------------------------------

# 378. Test --- Evidence Reuse With Expiry

plan规则正确。

------------------------------------------------------------------------

# 379. Test --- Acceptance Persistence Restart

run/snapshot/authorization不丢。

------------------------------------------------------------------------

# 380. Architecture Tests

必须断言：

``` text
BinanceExecutionGateway requires ProductionSideEffectGuard
ProductionAcceptance does not call StrategyRuntime for promotion
ProductionAcceptance cannot set Champion directly
ProductionAcceptance cannot modify Fill/Order/Position truth
LaunchAuthorization cannot bypass TradeEligibility
LaunchAuthorization cannot bypass LiveRiskGuard
LaunchAuthorization cannot bypass 10D permission
AI has no LaunchAuthorization mutation path
frontend cannot arm guard without backend validation
acceptance package does not access module internals directly
```

------------------------------------------------------------------------

# 381. PostgreSQL Testcontainers

覆盖：

``` text
release immutability
acceptance plan immutability
acceptance run concurrency
check persistence
evidence expiry
acceptance snapshot uniqueness
launch authorization uniqueness/state
guard state concurrency
launch stage transitions
abort persistence
rollback-plan persistence
audit retention
restart recovery
```

------------------------------------------------------------------------

# 382. Acceptance Check Concurrency

同一 Run：

``` text
same checkCode
```

不得被并发执行成两个 authoritative final result。

------------------------------------------------------------------------

# 383. Check Retry

失败/INDETERMINATE check 可重新执行：

``` text
new check attempt
```

但历史 attempt 保留。

------------------------------------------------------------------------

# 384. Final Check Result

Acceptance 使用：

``` text
latest valid completed attempt
```

并保存引用。

------------------------------------------------------------------------

# 385. No Silent Overwrite

check retry 不覆盖旧 evidence。

------------------------------------------------------------------------

# 386. ProductionAcceptanceCheckAttempt

如实现需要，单独表：

``` text
attemptNo
status
evidence
```

------------------------------------------------------------------------

# 387. Performance

Acceptance 不是交易热路径。

但：

``` text
side-effect guard check
```

位于热路径，必须：

``` text
fast
bounded
durable-state cached carefully
fail closed
```

------------------------------------------------------------------------

# 388. Guard Cache

可缓存：

``` text
ARMED/BLOCKED
```

但：

``` text
PostgreSQL durable state + local fail-safe
```

共同保护。

------------------------------------------------------------------------

# 389. Cache Stale Safety

若 control/guard cache 不确定：

``` text
BLOCK
```

------------------------------------------------------------------------

# 390. No Remote Acceptance Call In Submit Transaction

最终 submit 不调用：

``` text
Acceptance service over network
```

Modular Monolith 本地 state check。

------------------------------------------------------------------------

# 391. Implementation Tasks

## Task 1 --- Production Release Model

实现：

``` text
ProductionRelease
ReleaseManifest
artifact hashes
environment fingerprint
```

## Task 2 --- Production Config Snapshot

实现：

``` text
non-secret canonical config
secret refs
configHash
drift detector
```

## Task 3 --- Acceptance Plan

实现 versioned：

``` text
ProductionAcceptancePlan
required checks
evidence freshness
```

## Task 4 --- Acceptance Run / Check

实现：

``` text
run lifecycle
typed check results
attempt history
finalization
```

## Task 5 --- Check Runner Registry

实现：

``` text
ProductionAcceptanceCheckRunner
```

## Task 6 --- Database/Migration Checks

实现：

``` text
Flyway validate evidence
migration set hash
supported version
```

## Task 7 --- Backup/Restore Evidence

实现：

``` text
backup metadata
restore drill evidence
RPO/RTO comparison
```

## Task 8 --- Security Checks

实现：

``` text
secret scan evidence
credential permissions
environment match
withdraw-disabled check
```

## Task 9 --- Market/Account Checks

接入 03E/10B Public APIs。

## Task 10 --- Strategy/Promotion Checks

接入 10A：

``` text
Champion
evidence
approval
runtime/config hash
```

## Task 11 --- Risk Checks

接入 10E：

``` text
ACTIVE policy
READY snapshot
no blocking breach
reservation consistency
```

## Task 12 --- Execution Dry Run

实现：

``` text
NoSideEffectLiveExecutionAdapter
same request builder
guard block evidence
```

## Task 13 --- Recovery Drill Framework

支持：

``` text
UNKNOWN
private stream
duplicate/out-of-order
restart/crash fixtures
```

## Task 14 --- Operations Drill

10D：

``` text
Kill Switch
Re-Arm
Emergency Managed Cancel
```

## Task 15 --- ProductionSideEffectGuard

实现 durable + process-local startup safety。

## Task 16 --- Launch Authorization

实现：

``` text
PASS-only
expiry
hash
invalidation
human authorization
```

## Task 17 --- Staged Launch

实现：

``` text
ProductionLaunchPlan
LaunchStage
Stage caps
manual advance/regress
```

## Task 18 --- Launch Abort

实现 restrictive abort。

## Task 19 --- Rollback Plan Evidence

实现 release rollback metadata/evidence。

## Task 20 --- Persistence

Flyway + jOOQ 实现 234 节表。

## Task 21 --- Public API

实现 239 节。

## Task 22 --- Frontend

实现：

``` text
Release
Acceptance Matrix
Evidence
Authorization
Launch Stage
Arm/Abort
```

## Task 23 --- Observability

实现 metrics/alerts/logs。

## Task 24 --- Tests

实现 274～390 节。

------------------------------------------------------------------------

# 392. Acceptance Criteria

完成本规格后必须满足：

1.  Deployment success 与 Production Acceptance 分离。
2.  Champion 与 Launch Authorization 分离。
3.  Shadow PASS 与 Launch Authorization 分离。
4.  LiveReadiness READY 与 Launch Authorization 分离。
5.  RiskPolicy ACTIVE 与 Launch Authorization 分离。
6.  Acceptance PASS 不代表未来盈利。
7.  Acceptance PASS 不自动 enable Live。
8.  LaunchAuthorization 不绕过 TradeEligibility。
9.  LaunchAuthorization 不绕过 LiveRiskGuard。
10. LaunchAuthorization 不绕过 Kill Switch。
11. LaunchAuthorization 不等于 full-capital deployment。
12. production config 对 release 可审计。
13. production secrets 不进 Git。
14. rollback 上线前必须有 evidence。
15. restore drill 上线前必须有 evidence。
16. incident controls 上线前必须演练。
17. UNKNOWN recovery 上线前必须演练。
18. reconciliation 上线前必须演练。
19. go-live 必须 staged。
20. ProductionRelease 完成。
21. Release status 完成。
22. releaseVersion human-readable。
23. full git SHA 持久化。
24. dirty tree build 被拒绝。
25. build runtime versions 可审计。
26. backend artifact hash 完成。
27. frontend artifact hash 完成。
28. Docker production identity 使用 digest。
29. ReleaseManifest 完成。
30. manifest immutable。
31. artifact/config改变需新 RC。
32. EnvironmentFingerprint 完成。
33. environment fingerprint 不含 secret。
34. business time保持 UTC/Instant。
35. clock/time-sync acceptance完成。
36. ProductionAcceptancePlan versioned。
37. plan immutable。
38. AcceptanceRun 完成。
39. status 支持 CREATED/RUNNING/PASS/FAIL/INDETERMINATE/CANCELLED。
40. PASS requires all required checks PASS。
41. required FAIL→overall FAIL。
42. required unavailable→INDETERMINATE。
43. NOT_APPLICABLE仅 conditional/optional。
44. AcceptanceCheck typed。
45. severity typed。
46. required checks不可 override。
47. no break-glass override API。
48. acceptance categories完整。
49. ProductionConfigSnapshot 完成。
50. secret values不进入 config snapshot。
51. configHash覆盖行为配置。
52. config drift可检测。 53.重大 config改变需重新验收。
53. supported PostgreSQL version检查。
54. supported Redis version检查。
55. Java 25 runtime检查。
56. frontend build Node version记录。
57. migration set hash完成。
58. Flyway validate必须 PASS。
59. migration dry-run required。
60. migration duration/lock evidence保存。
61. destructive authoritative-data migration禁止普通上线。
62. expand/contract优先。
63. fresh backup required。
64. backup without restore drill不能 PASS。
65. restore drill验证权威事实。
66. backup freshness可配置。
67. backup evidence有 checksum。
68. RPO/RTO 显式。
69. restore drill与RPO/RTO比较。
70. Redis loss drill required。
71. Redis loss不丢权威事实。
72. PostgreSQL restart drill required。
73. restart启动 guard生效。
74. application restart drill required。
75. recovery前不能 new BUY。
76. secret scan required。
77. Git无production secret。
78. artifact无production secret。
79. frontend bundle无production secret。
80. logs无production secret。
81. business DB无raw production secret。
82. credentialRef存在。
83. credential environment=PRODUCTION。
84. least privilege检查。
85. withdrawal permission默认 BLOCKING failure。
86. account binding identity固定。
87. wrong account→FAIL。
88. testnet/production mismatch→FAIL。
89. market WebSocket acceptance。
90. market REST history acceptance。
91. closed-Kline persistence acceptance。
92. KlineClosedEvent acceptance。
93. gap detection acceptance。
94. gap-fill acceptance。
95. MarketReadiness acceptance。
96. symbol config一致。
97. interval config一致。
98. open candle不触发 production strategy。
99. market recovery drill required。
100. gap unresolved禁止 new BUY。
101. account snapshot fresh。
102. canTrade=true。
103. ownershipMode supported。
104. portfolio binding正确。
105. quote asset正确。
106. enabled symbols正确。
107. baseline valid。
108. pre-existing blocking open order不存在。
109. fresh CONSISTENT reconciliation required。
110. reconciliation age valid。
111. unresolved external activity→FAIL。
112. unresolved UNKNOWN order→FAIL。
113. managed asset shortfall→FAIL。
114. Champion exists for OPEN。
115. one-Champion invariant verified。
116. champion pointer/status一致。
117. championRevision verified。
118. promotion lineage完整。
119. PromotionEvidenceSnapshot可解析。
120. GateEvaluation可解析。
121. Human Approval可解析。
122. PromotionExecution可解析。
123. evidence hashes valid。
124. runtime revision policy满足。
125. strategy config hash一致。
126. RETIRED old-position versions仍可解析。
127. one ACTIVE risk policy。
128. risk policy hash valid。
129. LiveRiskSnapshot READY。
130. no blocking OPEN hard breach。
131. HWM valid where required。
132. daily counter consistent。
133. no orphan risk reservation。
134. acceptance阶段 live flags默认 false。
135. ProductionSideEffectGuard 完成。
136. guard支持 BLOCKED/ARMED。
137. acceptance默认 BLOCKED。
138. Binance mutation最终边界检查 guard。
139. guard不替代其他 gates。 141.只有 valid LaunchAuthorization 可 ARM。
140. restart默认 BLOCKED。
141. startup safety完成前不能有效 ARMED。
142. dry run复用 same request builder。
143. dry run复用 clientOrderId codec。
144. dry run复用filter normalization。
145. dry run复用fee safety。
146. dry run复用risk/preflight。
147. dry run不place order。
148. BUY dry-run evidence完整。
149. SELL dry-run evidence完整。
150. execution adapter contract tests完成。
151. production read-only connectivity完成。
152. acceptance不要求真实资金测试单。
153. UNKNOWN recovery drill required。
154. UNKNOWN drill保留 reservation。
155. UNKNOWN drill same clientOrderId query。
156. private stream recovery drill required。
157. duplicate event drill required。
158. out-of-order drill required。
159. Kill Switch drill required。
160. kill-vs-submit race drill required。
161. Re-Arm drill required。
162. stale-evidence re-arm failure drill required。
163. emergency managed cancellation drill required。
164. no SellAll API verified。
165. risk limit drills required。
166. concurrent risk atomicity drill required。
167. UNKNOWN risk reservation drill required。
168. tightening risk policy drill required。
169. loosening does not clear latch drill required。
170. startup guard drill required。
171. Redis loss drill required。
172. DB restart drill required。
173. crash-point drills required。
174. no duplicate economic effect after crash。
175. backup/restore drill REQUIRED。
176. Actuator acceptance。
177. Micrometer acceptance。
178. structured logs acceptance。
179. alert acceptance。
180. dashboard acceptance。
181. SSE acceptance。
182. liveness/readiness semantics明确。
183. app readiness不等于 LiveTradingReadiness。
184. System Status展示关键维度。
185. CRITICAL/HIGH alerts实际测试。 188.至少一个有效alert route。
186. no alert route→FAIL。
187. log correlation IDs验证。
188. log reason codes验证。
189. logs UTC。
190. log retention policy存在。
191. DB audit history可查询。
192. frontend核心页面验收。
193. LIVE label明确。
194. PAPER/SHADOW/BACKTEST label明确。
195. UNKNOWN UI高可见。
196. Kill Switch UI可访问。
197. Capital Protection banner正确。
198. runbook versioned。
199. required runbooks齐全。 203.关键 runbook执行 drill。
200. primary operator明确。
201. backup operator明确。
202. operator能读取System Status。
203. operator能识别UNKNOWN。
204. operator能Block Entries/Halt。
205. operator能处理reconciliation failure。
206. operator能按证据Re-Arm。
207. operator能读取risk breach。
208. operator能定位Champion/launch stage。
209. operator identity非共享。
210. ReleaseRollbackPlan完成。
211. release rollback与Champion rollback分离。
212. rollback schema compatibility评估。 217.不可回滚 schema且无restore
     plan→FAIL。
213. production-like rollback drill完成。
214. rollback保留Order/Fill/Position。 220.只有 Acceptance PASS
     可创建LaunchAuthorization。
215. LaunchAuthorization immutable。
216. authorization绑定release。
217. authorization绑定acceptanceHash。
218. authorization绑定environmentHash。
219. authorization绑定configHash。
220. authorization绑定account。
221. authorization绑定portfolio。
222. authorization绑定Champion/revision。
223. authorization绑定risk policy。
224. authorization由Human LIVE_ADMIN创建。
225. AI不能authorize。
226. authorization有expiry。
227. authorization可revoke。 234.关键环境变化invalidate authorization。
228. Champion变化invalidate/re-authorize。
229. RiskPolicy变化invalidate/re-authorize。
230. Config drift invalidate。
231. ProductionLaunchPlan完成。
232. go-live必须staged。
233. first stage不能full-capital。
234. LaunchStageRiskCap只能收紧。
235. stage cap不修改RiskPolicy。
236. stage cap可限制position count。
237. stage cap可限制per-position budget。
238. stage cap可限制deployed capital。
239. stage cap可限制daily open notional。
240. effective limit=min(policy,stage cap)。
241. LaunchStage model完成。
242. stage status完整。
243. launch plan至少2 stages。 251.示例阶段数值不硬编码。
244. stage activation需要LIVE_ADMIN。
245. stage不自动advance。
246. advance检查minimum duration。
247. advance检查minimum trades if configured。
248. advance检查UNKNOWN=0。
249. advance检查critical incident=0。
250. advance检查reconciliation healthy。
251. advance检查risk READY。
252. advance检查no hard breach。
253. advance检查private stream healthy。
254. advance检查execution channel healthy。
255. performance不是自动stage expansion依据。
256. restrictive stage regression可快速执行。
257. stage expansion只能人工。
258. first real order无特殊bypass。
259. first order heightened observation。
260. first Fill核对完整。
261. first round-trip PnL核对完整。
262. Stage1不因一单成功立即advance。
263. Launch Day Sequence固定。
264. deploy不自动enable。
265. side-effect arm audit完整。
266. launch abort完成。
267. abort默认restrictive。
268. abort不删除已有Position。 277.已有Position时可保留exit management。
269. LaunchAbortRecord完成。
270. StabilizationWindow完成。
271. stabilization监控关键指标。
272. HIGH/CRITICAL alert需acknowledged。
273. unresolved critical condition阻止stage advance。
274. ProductionAcceptanceSnapshot完成。
275. snapshot包含关键evidence hashes。
276. acceptanceHash canonical。
277. UUID不影响acceptanceHash。
278. new release→new acceptance。 288.关键 environment change→new
     acceptance。
279. evidence reuse必须有hash/source/expiry。
280. finalize时recheck evidence freshness。
281. stale PASS不允许。
282. persistence tables完成。
283. evidence table完成。 294.大artifact可用ref+checksum。
284. acceptance/authorization no hard delete。
285. Public API完成。
286. CheckRunner interface完成。
287. check runner小而typed。
288. plan决定required checks。
289. live check保存observation time。
290. Binance adapter不可绕过 guard。
291. side-effect guard durable persistence。
292. guard transition有audit。
293. ARMED→BLOCKED可立即执行。
294. BLOCKED→ARMED需valid authorization。
295. quarantine覆盖ARMED。
296. risk breach覆盖ARMED。
297. live flags与guard是AND。
298. frontend Release/Acceptance完成。
299. Acceptance Matrix完成。
300. evidence drill-down完成。
301. Launch Authorization view完成。
302. Launch Stage view完成。
303. Guard与LiveControl UI分离。
304. Arm确认文案明确真实side effect。 316.无ambiguous Start按钮。
305. stage advance显示cap变化。
306. Abort按钮易访问。
307. abort只需reason，不被复杂流程阻塞。
308. production acceptance metrics完成。
309. metrics无高基数ID。
310. production alerts完成。
311. mutation while guard BLOCKED被拒绝并记录。
312. structured logs完成。
313. Acceptance Check concurrency安全。
314. check retry保留历史attempt。
315. final result引用latest valid attempt。
316. retry不覆盖旧evidence。
317. guard hot-path check bounded。
318. guard cache不确定时fail closed。
319. submit不做remote acceptance network call。
320. Deployment Success Test通过。
321. Champion Not Enough Test通过。
322. LiveReadiness Not Enough Test通过。
323. RiskPolicy Not Enough Test通过。
324. Required Check Fail Test通过。
325. Required Indeterminate Test通过。
326. Optional N/A Test通过。
327. No Manual Override Test通过。
328. Git Revision Test通过。
329. Dirty Build Test通过。
330. Artifact Hash Test通过。
331. Image Digest Test通过。
332. Manifest Immutable Test通过。
333. Environment Hash Test通过。
334. Secret Excluded Test通过。
335. Config Drift Test通过。
336. Flyway Validate Test通过。
337. Migration Dry Run Test通过。
338. Destructive Migration Test通过。
339. Backup Freshness Test通过。
340. Backup Restore Drill Test通过。
341. Restore Counts Test通过。
342. Redis Loss Drill Test通过。
343. PostgreSQL Restart Test通过。
344. App Restart Test通过。
345. Secret Scan Test通过。
346. Withdrawal Permission Test通过。
347. Wrong Account Test通过。
348. Testnet Production Mismatch Test通过。
349. Market Closed Kline Test通过。
350. Market Gap Drill Test通过。
351. Reconciliation Fresh Test通过。
352. External Activity Test通过。
353. UNKNOWN Zero Test通过。
354. Account Coverage Test通过。
355. Champion Unique Test通过。
356. Promotion Evidence Test通过。
357. Promotion Hash Test通过。
358. Runtime Revision Test通过。
359. Old Position Resolve Test通过。
360. One Active Risk Policy Test通过。
361. Risk Snapshot Ready Test通过。
362. Open Risk Breach Test通过。
363. Risk Reservation Orphan Test通过。
364. Acceptance Flags False Test通过。
365. Guard Default Blocked Test通过。
366. Guard Blocks Adapter Test通过。
367. Dry Run Same Request Builder Test通过。
368. Dry Run No Place Order Test通过。
369. UNKNOWN Drill Test通过。
370. Private Stream Drill Test通过。
371. Duplicate Event Drill Test通过。
372. Out-of-Order Drill Test通过。
373. Kill Switch Drill Test通过。
374. Kill Race Drill Test通过。
375. Re-Arm Drill Test通过。
376. Re-Arm Failure Drill Test通过。
377. Emergency Cancel Drill Test通过。
378. No Sell-All Test通过。
379. Risk Limit Drill Test通过。
380. Concurrent Risk Admission Test通过。
381. Startup Persisted Enabled Test通过。
382. Crash Recovery Tests通过。
383. Alert Route Test通过。
384. No Secret Logs Test通过。
385. Runbook Presence Test通过。
386. Operator Drill Test通过。
387. Release Rollback Test通过。
388. Rollback Preserves Facts Test通过。
389. Acceptance Snapshot Test通过。
390. Acceptance Hash Test通过。
391. Expired Evidence Finalize Test通过。
392. LaunchAuthorization Requires PASS Test通过。
393. AI Cannot Authorize Test通过。
394. Authorization Expiry Test通过。
395. Champion Changed Test通过。
396. RiskPolicy Changed Test通过。
397. Config Changed Test通过。
398. Guard Arm Requires Authorization Test通过。
399. Restart Guard Test通过。
400. Guard+Quarantine Test通过。
401. Guard+Risk Breach Test通过。
402. Stage At Least Two Test通过。
403. Stage Cap Restrictive Only Test通过。
404. Effective Limit Min Test通过。
405. Stage Advance Manual Test通过。
406. Stage Unknown Order Test通过。
407. Stage Critical Incident Test通过。
408. Stage Stale Reconciliation Test通过。
409. Stage Risk Not Ready Test通过。
410. Stage Minimum Duration Test通过。
411. Stage Minimum Trades Test通过。
412. Stage Regression Test通过。
413. First Fill Verification Test通过。
414. First Round Trip Test通过。
415. Launch Abort Test通过。
416. Abort With Position Test通过。
417. Stabilization Critical Alert Test通过。
418. New Release New Acceptance Test通过。
419. Environment Change Test通过。
420. Evidence Reuse Expiry Test通过。
421. Persistence Restart Test通过。
422. Architecture Tests通过。
423. PostgreSQL Testcontainers Tests通过。
424. side-effect guard bounded-resource test通过。
425. `mvn test`通过。
426. `mvn verify`通过。

------------------------------------------------------------------------

# 393. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Production Release:
- release version:
- git revision:
- artifact hashes:
- manifest:
- environment fingerprint:
- config snapshot/hash:

Acceptance Plan:
- plan version/hash:
- required checks:
- evidence expiry:
- manual override policy:

Database:
- Flyway validation:
- migration dry run:
- backup:
- restore drill:
- RPO/RTO:

Security:
- secret scan:
- credential environment:
- permissions:
- withdrawal disabled:

Market:
- closed-kline validation:
- recovery drill:
- readiness:

Account:
- binding:
- baseline:
- reconciliation:
- UNKNOWN count:
- managed coverage:

Strategy:
- Champion:
- promotion evidence:
- runtime/config hashes:

Risk:
- active policy:
- risk snapshot:
- breaches:
- reservations:

Execution:
- dry run:
- side-effect guard:
- UNKNOWN recovery:
- private stream recovery:
- duplicate/out-of-order:
- crash recovery:

Operations:
- kill switch:
- re-arm:
- emergency managed cancellation:
- startup guard:

Observability:
- health:
- metrics:
- alerts:
- logs:
- SSE:

Runbooks:
- ...

Operators:
- ...

Rollback:
- release rollback:
- Champion rollback distinction:
- restore path:

Acceptance Snapshot:
- status:
- acceptanceHash:

Launch Authorization:
- status:
- expiry:
- hashes:
- authorizedBy:

Staged Launch:
- stages:
- stage caps:
- current stage:
- advance conditions:
- abort:

Frontend:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- multi-region HA
- Kubernetes deployment
- automated canary orchestration
- automatic production rollout
- vendor-specific incident paging
- automatic financial-risk stage expansion
- break-glass acceptance override
- automatic liquidation
- multi-account launch coordination
- multi-exchange launch coordination

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 394. Final Constraint

QSP 的 Production Launch 必须始终遵循：

``` text
build
→ identify exact artifact
→ identify exact environment
→ freeze non-secret config
→ validate database/schema
→ prove backup restore
→ validate credentials/permissions
→ validate market
→ validate account/reconciliation
→ validate Champion/evidence
→ validate Live risk
→ dry-run execution
→ drill failures/recovery
→ drill operations controls
→ validate observability
→ validate rollback
→ ProductionAcceptance PASS
→ Human LaunchAuthorization
→ staged risk cap
→ arm side-effect guard
→ explicit Live control
→ first real order
→ first Fill verification
→ stabilization
→ manual stage advance
```

绝不：

``` text
deployment succeeded
→ enable Live
```

绝不：

``` text
Champion exists
→ enable Live
```

绝不：

``` text
Shadow PASS
→ enable Live
```

绝不：

``` text
account connected
→ enable Live
```

绝不：

``` text
LiveReadiness READY
→ bypass acceptance
```

绝不：

``` text
Acceptance PASS
→ full capital immediately
```

绝不：

``` text
backup exists
→ assume restore works
```

绝不：

``` text
WebSocket reconnect works once
→ assume recovery works
```

绝不：

``` text
kill switch button exists
→ assume kill-vs-submit race is safe
```

绝不：

``` text
operator read runbook
→ assume operator can execute recovery
```

绝不：

``` text
Stage 1 profitable
→ automatically increase capital
```

必须始终成立：

``` text
ProductionRelease
= exact code/artifact identity

EnvironmentFingerprint
= exact production environment identity

ProductionConfigSnapshot
= exact non-secret behavior configuration

ProductionAcceptanceRun
= evidence-producing verification process

ProductionAcceptanceSnapshot
= immutable accepted evidence package

LaunchAuthorization
= explicit human permission to enter staged production launch

ProductionSideEffectGuard
= final production mutation arming barrier

LiveTradingControl
= operator intent

OperationalSafetyOverlay
= runtime safety restriction

LiveReadiness
= current system/account readiness

LiveRiskPolicy
= maximum financial risk

LaunchStageRiskCap
= temporary stricter launch limit

TradeEligibility
= per-intent business eligibility

Execution-Time Preflight
= final current-state validation

Exchange Fill
= authoritative execution fact
```

只有当 QSP 能在正式上线前后持续回答：

``` text
现在运行的准确 git revision 是什么？
backend/frontend artifact hash 是什么？
production configHash 是什么？
数据库 migration set 是什么？
最近一次可验证 backup 是什么？
最近一次 restore drill 是否成功？
production credential 是否只具备必要权限？
withdrawal 权限是否关闭？
当前连接的是哪个真实 Binance account？
最新 reconciliation 是否 CONSISTENT？
是否还有 UNKNOWN Order？
当前 Champion 是谁？
它的 Promotion Evidence 与 Human Approval 是什么？
当前 ACTIVE RiskPolicy 是哪个版本？
RiskSnapshot 是否 READY？
是否有 hard breach？
Kill Switch 是否实际演练过？
kill-vs-submit race 是否实际验证过？
UNKNOWN recovery 是否实际演练过？
private stream gap 是否能恢复？
应用崩溃后是否会重复下单？
Redis 丢失后是否会丢交易事实？
PostgreSQL 重启后是否会在 recovery 前错误下单？
alert route 是否真的能收到告警？
operator 是否真的会执行 Re-Arm？
release rollback 是否真的演练过？
当前 LaunchAuthorization 是否仍有效？
ProductionSideEffectGuard 为什么是 BLOCKED 或 ARMED？
当前处于哪个 Launch Stage？
当前阶段比正式 RiskPolicy 又额外收紧了多少？
为什么现在允许或禁止下一笔真实订单？
如果现在出问题，怎样在不伪造交易事实的前提下停止继续扩大风险？
```

QSP 才完成从"研究与功能可用"到"可受控地承载真实资金"的 Production
Acceptance 闭环。
