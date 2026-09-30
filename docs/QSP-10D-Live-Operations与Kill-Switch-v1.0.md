# QSP-10D Live Operations 与 Kill Switch v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Capability**: Live Operations / Kill Switch / Incident Control /
> Operational Safety\
> **Primary Modules**: `trading`, `account`, `portfolio`, `market`,
> `infrastructure`\
> **Backend**: `unx`\
> **Frontend**: `unm`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-02-前端架构-v1.0.md` -
> `QSP-03E-Market数据恢复与Readiness-v1.0.md` -
> `QSP-05A-Portfolio与资金模型-v1.0.md` -
> `QSP-05B-独立Position生命周期-v1.0.md` -
> `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md` -
> `QSP-05D-Order-Fill与手续费模型-v1.0.md` -
> `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md` -
> `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md` -
> `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

10A～10C 已经分别回答：

``` text
什么 StrategyVersion 可以成为 Champion？
当前账户与系统是否 Live Ready？
一个已获准的真实订单如何安全提交、成交与恢复？
```

10D 正式回答：

``` text
当 QSP 进入真实资金长期运行后，
如何让系统在异常、维护、账户漂移、行情故障、私有流断线、
UNKNOWN Order、运维操作失误和应用重启时，
能够快速“收紧权限”，
并且只有在证据恢复后才重新“放宽权限”？
```

正式控制链：

``` text
Configured Live Capability
+ Manual LiveTradingControl
+ Operational Safety Overlay
+ Live Readiness
+ Per-Intent TradeEligibility
+ Execution-Time Preflight
=
Effective Live Permission
```

核心原则：

> **Kill Switch 的首要作用是阻止新的危险 side
> effect，不是伪造交易所状态，也不是自动清仓。限制权限可以快速执行；恢复权限必须重新验证事实。**

------------------------------------------------------------------------

# 2. Core Invariants

必须永久成立：

``` text
Kill Switch
≠ automatic liquidation

Kill Switch
≠ pretend existing exchange orders disappeared

Kill Switch
≠ delete pending ExecutionRequest

Kill Switch
≠ mark UNKNOWN as FAILED

Kill Switch
≠ mark open Position as CLOSED

Kill Switch
≠ reconciliation stop

Kill Switch
≠ monitoring stop

Kill Switch
≠ private stream stop

Kill Switch
≠ recovery stop

DISABLED
≠ exchange has no active order

EXIT_ONLY
≠ force sell every Position

Account Quarantine
≠ mutate exchange truth

Restrictive transition
may be immediate

Permissive transition
must be evidence-gated

Operational state
must survive restart

Effective permission
must be evaluated at the final side-effect boundary

UI button state
is never the authoritative control

PostgreSQL
is the durable operational control source of truth
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
Live operational control plane
LiveTradingControl formalization
Operational Safety Overlay
Kill Switch levels
manual restrictive controls
automatic safety trips
incident lifecycle
incident acknowledgement
incident resolution
re-arm / resume workflow
permission precedence
action permission matrix
entry blocking
strategy execution halt
account quarantine
managed-order emergency cancellation workflow
maintenance mode
startup safe state
restart recovery
stale operator command protection
optimistic concurrency
control audit log
operator reason/evidence
readiness integration
market integration
account/reconciliation integration
UNKNOWN-order integration
private-stream integration
rate-limit/time-skew integration
health summary
alerts
frontend operations console
SSE projections
Micrometer metrics
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

V1 不实现：

``` text
automatic emergency liquidation
panic sell all positions
exchange-wide cancel-all without managed-order scoping
manual exchange-truth override
manual mark-order-filled
manual mark-position-closed
automatic credential rotation
automatic withdrawal
automatic asset transfer
multi-account operations
multi-exchange operations
24/7 human on-call scheduling
PagerDuty-specific integration
Slack-specific integration
SMS-specific integration
complex RBAC/SSO platform
four-eyes approval workflow
hardware security module integration
exchange-native kill switch
automatic strategy rollback based solely on PnL
automatic Champion replacement during incident
automatic parameter mutation during Live
```

这些能力未来如需要，必须单独规格化。

------------------------------------------------------------------------

# 5. Existing LiveTradingControl

沿用 10B/10C 的控制语义，不创建第二套同义开关。

正式状态：

``` text
ENABLED
EXIT_ONLY
DISABLED
```

------------------------------------------------------------------------

# 6. ENABLED

含义：

``` text
系统控制层允许进入正常 Live eligibility 流程
```

不代表：

``` text
BUY 一定允许
SELL 一定允许
系统一定 READY
```

最终仍需：

``` text
LiveReadiness
TradeEligibility
execution-time preflight
```

------------------------------------------------------------------------

# 7. EXIT_ONLY

含义：

``` text
禁止新的 OPEN_POSITION
允许符合条件的 CLOSE_POSITION
```

用途：

``` text
停止扩大风险暴露
继续管理已有 Position
```

------------------------------------------------------------------------

# 8. DISABLED

含义：

``` text
禁止新的 strategy-originated Live order submission
```

但继续：

``` text
market ingestion
private account events
Order/Fill processing
order recovery
reconciliation
Position/PnL projection
monitoring
alerts
```

------------------------------------------------------------------------

# 9. DISABLED Does Not Cancel Existing Orders

正式：

``` text
DISABLED
→ block new strategy execution side effects
```

不是：

``` text
DISABLED
→ assume all exchange orders cancelled
```

------------------------------------------------------------------------

# 10. Operational Safety Overlay

LiveTradingControl 表示人工/配置的基础授权。

另定义：

``` text
OperationalSafetyOverlay
```

表示运行期安全收紧。

------------------------------------------------------------------------

# 11. Overlay Levels

V1：

``` text
NONE
ENTRY_BLOCK
EXECUTION_HALT
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 12. NONE

无额外运维限制。

------------------------------------------------------------------------

# 13. ENTRY_BLOCK

效果：

``` text
OPEN_POSITION blocked
CLOSE_POSITION may continue
```

等价于运维层临时把有效能力收紧到：

``` text
EXIT_ONLY
```

------------------------------------------------------------------------

# 14. EXECUTION_HALT

效果：

``` text
OPEN_POSITION blocked
CLOSE_POSITION blocked for automatic strategy execution
```

继续允许：

``` text
read-only exchange query
reconciliation
order recovery
private event processing
monitoring
```

------------------------------------------------------------------------

# 15. ACCOUNT_QUARANTINE

用于：

``` text
账户事实严重不一致
未知外部活动
凭证/权限异常
无法确认 QSP 对资产/订单的控制范围
```

效果：

``` text
all automatic exchange-mutating actions blocked
```

继续允许：

``` text
safe read-only account/order/trade query
reconciliation
local fact processing
monitoring
```

------------------------------------------------------------------------

# 16. Overlay Is Restrictive Only

Overlay 只能：

``` text
reduce permission
```

不能：

``` text
override DISABLED → ENABLED
override NOT_READY → READY
override ineligible Intent → eligible
```

------------------------------------------------------------------------

# 17. Effective Permission

正式：

``` text
EffectiveLivePermission
=
intersection(
    configured capability,
    LiveTradingControl,
    OperationalSafetyOverlay,
    LiveReadiness,
    action-specific safety,
    TradeEligibility,
    execution-time preflight
)
```

------------------------------------------------------------------------

# 18. Most Restrictive Wins

若多个控制同时存在：

``` text
most restrictive applicable condition wins
```

------------------------------------------------------------------------

# 19. No Boolean Explosion

禁止在各处散落：

``` java
if (enabled && !halted && ready && ...)
```

实现集中：

``` text
LivePermissionService
```

------------------------------------------------------------------------

# 20. Action Types

权限按 action 判断，不只返回一个全局 boolean。

V1：

``` text
OPEN_POSITION
CLOSE_POSITION
CANCEL_MANAGED_ORDER
READ_EXCHANGE_FACTS
RECOVER_ORDER
RECONCILE_ACCOUNT
PROCESS_PRIVATE_EVENT
```

------------------------------------------------------------------------

# 21. Permission Result

建议：

``` text
LiveActionPermission
├── action
├── allowed
├── primaryReasonCode
├── contributingReasons
├── controlRevision
├── readinessRevision
├── incidentIds
├── evaluatedAt
└── evidence
```

------------------------------------------------------------------------

# 22. Permission Is Snapshot

`LiveActionPermission` 是一次评估事实。

side effect 前必须：

``` text
re-evaluate
```

------------------------------------------------------------------------

# 23. Permission Matrix

基础矩阵：

  --------------------------------------------------------------------------------------------
  State                            OPEN          CLOSE Managed Cancel   Read/Recover/Reconcile
  ---------------------- -------------- -------------- -------------- ------------------------
  `ENABLED + NONE`          eligibility    eligibility       explicit                      yes
                                                               policy 

  `EXIT_ONLY + NONE`                 no    eligibility       explicit                      yes
                                                               policy 

  `DISABLED`                         no   no automatic       explicit                      yes
                                              strategy      emergency 
                                                submit  workflow only 

  `ENTRY_BLOCK`                      no    eligibility       explicit                      yes
                                                               policy 

  `EXECUTION_HALT`                   no   no automatic       explicit                      yes
                                              strategy      emergency 
                                                submit  workflow only 

  `ACCOUNT_QUARANTINE`               no   no automatic       explicit                      yes
                                              strategy      emergency 
                                                submit  workflow only 
  --------------------------------------------------------------------------------------------

表中 `eligibility` 仍表示必须通过 05C/10B/10C。

------------------------------------------------------------------------

# 24. Why CLOSE Can Be Blocked

在：

``` text
EXECUTION_HALT
ACCOUNT_QUARANTINE
```

中，系统不能假定"卖出一定更安全"。

例如：

``` text
账户归属不明
Position 与 exchange balance 不一致
UNKNOWN SELL Order 可能已成交
凭证权限异常
```

盲目再 SELL 可能造成重复卖出或失败。

------------------------------------------------------------------------

# 25. Exit-Only Is the Preferred First Restriction

如果异常仅影响：

``` text
new exposure safety
```

优先：

``` text
ENTRY_BLOCK / EXIT_ONLY
```

而不是无条件 halt。

------------------------------------------------------------------------

# 26. Kill Switch

正式定义：

``` text
KillSwitchCommand
```

是快速创建/提升 OperationalSafetyOverlay 的运维命令。

------------------------------------------------------------------------

# 27. Kill Switch Levels

V1 operator-facing：

``` text
BLOCK_ENTRIES
HALT_STRATEGY_EXECUTION
QUARANTINE_ACCOUNT
```

分别映射：

``` text
ENTRY_BLOCK
EXECUTION_HALT
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 28. Kill Switch Is Not Toggle

Kill Switch 触发后不能用同一个按钮：

``` text
toggle off
```

恢复必须走：

``` text
ReArm / Resume
```

------------------------------------------------------------------------

# 29. Restrictive Transition Direction

允许：

``` text
NONE → ENTRY_BLOCK
NONE → EXECUTION_HALT
NONE → ACCOUNT_QUARANTINE
ENTRY_BLOCK → EXECUTION_HALT
ENTRY_BLOCK → ACCOUNT_QUARANTINE
EXECUTION_HALT → ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 30. Direct Escalation

紧急情况下允许：

``` text
NONE → ACCOUNT_QUARANTINE
```

无需先经过较低级别。

------------------------------------------------------------------------

# 31. Restrictive Command Must Be Fast

人工触发 restrictive transition：

``` text
不依赖 market READY
不依赖 account reconciliation success
不依赖 AI
不依赖 Champion
```

------------------------------------------------------------------------

# 32. Restrictive Command Durability

API 返回成功前必须：

``` text
control transition committed in PostgreSQL
```

------------------------------------------------------------------------

# 33. No Exchange Network Dependency

触发 Kill Switch 本身：

``` text
不得等待 Binance network call
```

------------------------------------------------------------------------

# 34. Why

Kill Switch 的首要目标：

``` text
立即阻止 QSP 发起新的危险 side effect
```

若先等交易所：

``` text
network outage
```

反而可能无法停住本地执行器。

------------------------------------------------------------------------

# 35. Worker Final Boundary Check

10C `LiveExecutionWorker` 在任何 exchange-mutating side effect 前：

``` text
must load/evaluate latest effective permission
```

------------------------------------------------------------------------

# 36. Race: Kill Switch vs Order Submit

必须处理：

``` text
worker admitted
→ operator hits kill switch
→ worker about to submit
```

最终 submit 前再次检查 control revision。

若已限制：

``` text
do not send
```

------------------------------------------------------------------------

# 37. Already-Sent Race

如果 Kill Switch commit 前订单已可能发送：

``` text
do not pretend blocked
```

订单继续：

``` text
Order/Fill/recovery lifecycle
```

------------------------------------------------------------------------

# 38. Control Revision

每次控制变更：

``` text
controlRevision + 1
```

------------------------------------------------------------------------

# 39. Optimistic Guard

Execution worker 可携带：

``` text
observedControlRevision
```

side effect 前验证：

``` text
current permission still allows action
```

------------------------------------------------------------------------

# 40. Operational Incident

每次 manual/automatic safety trip 创建或关联：

``` text
LiveOperationalIncident
```

------------------------------------------------------------------------

# 41. Incident Fields

建议：

``` text
incidentId
incidentKey
category
severity
status
source
triggerReasonCode
summary
details
affectedAccountBindingId
affectedSymbol nullable
requestedOverlay
effectiveOverlay
detectedAt
acknowledgedAt nullable
acknowledgedBy nullable
resolvedAt nullable
resolvedBy nullable
resolutionSummary nullable
rearmRequired
createdAt
updatedAt
rowVersion
```

------------------------------------------------------------------------

# 42. Incident Status

V1：

``` text
OPEN
ACKNOWLEDGED
RECOVERY_IN_PROGRESS
RESOLVED
CLOSED
```

------------------------------------------------------------------------

# 43. OPEN

异常已触发，尚未人工确认。

------------------------------------------------------------------------

# 44. ACKNOWLEDGED

operator 已看到并接手。

不表示：

``` text
问题已解决
```

------------------------------------------------------------------------

# 45. RECOVERY_IN_PROGRESS

已执行：

``` text
reconciliation
reconnect
order recovery
rule refresh
time resync
```

等恢复动作。

------------------------------------------------------------------------

# 46. RESOLVED

系统证据显示：

``` text
触发问题已消除
```

但仍可能：

``` text
overlay remains latched
```

------------------------------------------------------------------------

# 47. CLOSED

完成：

``` text
resolution
re-arm decision
audit closure
```

------------------------------------------------------------------------

# 48. Latching

V1 safety overlay 默认：

``` text
latched
```

即触发原因消失后：

``` text
不会自动恢复权限
```

------------------------------------------------------------------------

# 49. Why Latching

防止：

``` text
flapping condition
→ enable
→ disable
→ enable
```

导致真实资金 side effect 抖动。

------------------------------------------------------------------------

# 50. Automatic Trip, Manual Re-Arm

V1 默认：

``` text
automatic restriction
manual/evidence-gated re-arm
```

------------------------------------------------------------------------

# 51. Re-Arm

正式命令：

``` text
ReArmLiveOperationsCommand
```

------------------------------------------------------------------------

# 52. Re-Arm Is Not "Set NONE"

Re-arm 必须执行：

``` text
validate incident resolution
validate current LiveReadiness
validate unresolved orders
validate account consistency
validate execution channel
validate market readiness where required
validate Champion/live configuration
validate current control
then reduce overlay
```

------------------------------------------------------------------------

# 53. Re-Arm Can Be Partial

例如：

``` text
ACCOUNT_QUARANTINE
→ EXECUTION_HALT
→ ENTRY_BLOCK
→ NONE
```

可分阶段恢复。

------------------------------------------------------------------------

# 54. No Mandatory One-Step Resume

系统不要求从最高限制直接恢复正常。

------------------------------------------------------------------------

# 55. Permissive Transition

任何：

``` text
more restrictive → less restrictive
```

都是 permissive transition。

------------------------------------------------------------------------

# 56. Permissive Transition Requirements

至少：

``` text
operator identity
explicit target level
reason
current revision
all required readiness checks
no unresolved blocking incident
no unresolved UNKNOWN order that blocks target action
fresh reconciliation where required
```

------------------------------------------------------------------------

# 57. Stale UI Protection

Re-arm command 必须携带：

``` text
expectedControlRevision
```

若 UI 基于旧状态：

``` text
reject with CONTROL_REVISION_CONFLICT
```

------------------------------------------------------------------------

# 58. Kill Switch Command Revision

restrictive command 即使 revision stale，也可采用：

``` text
escalation-safe semantics
```

只要它不会降低当前限制。

------------------------------------------------------------------------

# 59. Example

当前：

``` text
ACCOUNT_QUARANTINE
```

旧 UI 发：

``` text
BLOCK_ENTRIES
```

不得把状态降为 ENTRY_BLOCK。

结果：

``` text
remain ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 60. Idempotent Kill Switch

同：

``` text
incidentKey + requested restriction
```

重复命令：

``` text
does not create weaker state
does not duplicate economic side effects
```

------------------------------------------------------------------------

# 61. Incident Key

自动 trip 应有稳定 key，例如：

``` text
ACCOUNT_DRIFT:{accountBindingId}
PRIVATE_STREAM_GAP:{accountBindingId}
UNKNOWN_ORDER:{orderId}
MARKET_STALE:{symbol}:{interval}
```

------------------------------------------------------------------------

# 62. Incident Dedup

同一 active incidentKey：

``` text
update observation/evidence
```

而不是每秒创建新 Incident。

------------------------------------------------------------------------

# 63. New Episode

Incident CLOSED 后相同问题再次发生：

``` text
new incidentId
```

保留历史。

------------------------------------------------------------------------

# 64. Severity

V1：

``` text
INFO
WARNING
HIGH
CRITICAL
```

------------------------------------------------------------------------

# 65. Severity Does Not Directly Grant Permission

permission 由：

``` text
overlay/action policy
```

决定。

------------------------------------------------------------------------

# 66. Incident Category

建议：

``` text
MARKET_DATA
ACCOUNT_DRIFT
ORDER_AMBIGUITY
PRIVATE_STREAM
EXECUTION_CHANNEL
AUTHENTICATION
PERMISSION
EXCHANGE_RULES
TIME_SYNC
RATE_LIMIT
PORTFOLIO_INVARIANT
POSITION_INVARIANT
DATABASE
OPERATOR
MAINTENANCE
UNKNOWN
```

------------------------------------------------------------------------

# 67. Trigger Source

``` text
AUTOMATIC
OPERATOR
SYSTEM_STARTUP
RECONCILIATION
WATCHDOG
```

------------------------------------------------------------------------

# 68. Automatic Safety Trip Service

实现：

``` text
LiveSafetyTripService
```

接收：

``` text
typed safety observations/events
```

映射为：

``` text
incident + overlay escalation
```

------------------------------------------------------------------------

# 69. No String-Based Automation

禁止：

``` java
if (message.contains("timeout"))
```

触发 Kill Switch。

必须使用 typed reason/category。

------------------------------------------------------------------------

# 70. Trip Policy

定义：

``` text
LiveSafetyTripPolicy
```

配置/代码版本化。

------------------------------------------------------------------------

# 71. Trip Policy Output

``` text
NO_CHANGE
ENTRY_BLOCK
EXECUTION_HALT
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 72. V1 Mandatory Automatic Trips

至少覆盖：

``` text
market not ready / stale
private stream disconnect or unhealthy
reconciliation in progress
account inconsistency
managed asset shortfall
unresolved UNKNOWN order
authentication failure
permission failure
unsafe exchange time skew
critical private-event processing lag
critical invariant violation
database persistence failure in execution path
```

------------------------------------------------------------------------

# 73. Market Not Ready

默认：

``` text
ENTRY_BLOCK
```

因为：

``` text
不应继续开新仓
```

------------------------------------------------------------------------

# 74. Market Degradation and Exit

已有 Position 的风险减少型 SELL：

``` text
是否允许
```

沿用 05C/10B 对 degraded market exit 的可信执行上下文规则。

10D 不简单地：

``` text
market stale → block every SELL
```

------------------------------------------------------------------------

# 75. Private Stream Disconnect

默认：

``` text
ENTRY_BLOCK
```

并触发：

``` text
reconnect + reconciliation
```

------------------------------------------------------------------------

# 76. Private Stream Severe Gap

如果无法确认订单/账户事实：

``` text
EXECUTION_HALT
```

必要时升级：

``` text
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 77. Reconciliation In Progress

至少：

``` text
ENTRY_BLOCK
```

------------------------------------------------------------------------

# 78. Reconciliation Inconsistent

``` text
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 79. Managed Asset Shortfall

例如：

``` text
QSP managed remaining BTC > trustworthy exchange available/covered BTC
```

默认：

``` text
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 80. External Unknown Activity

若影响 managed assets/orders：

``` text
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 81. UNKNOWN BUY Order

至少：

``` text
ENTRY_BLOCK
```

防止重复扩大暴露。

------------------------------------------------------------------------

# 82. UNKNOWN SELL Order

若可能导致重复退出：

``` text
EXECUTION_HALT
```

至少对相关 Position/symbol 阻止新的 close。

V1 全账户可保守升级为：

``` text
EXECUTION_HALT
```

------------------------------------------------------------------------

# 83. Authentication Failure

``` text
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 84. Permission Failure

``` text
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 85. Unsafe Time Skew

``` text
ENTRY_BLOCK
```

若持续且影响所有 signed mutations：

``` text
EXECUTION_HALT
```

------------------------------------------------------------------------

# 86. Critical Rate Limit Exhaustion

默认：

``` text
ENTRY_BLOCK
```

为：

``` text
recovery/reconciliation/risk-reducing actions
```

保留预算。

------------------------------------------------------------------------

# 87. Private Event Backlog

超过 10C critical lag：

``` text
ENTRY_BLOCK
```

若事实严重滞后：

``` text
EXECUTION_HALT
```

------------------------------------------------------------------------

# 88. Portfolio Invariant Violation

例如：

``` text
availableCapital < impossible bound
remainingQuantity < 0
cost basis conservation broken
```

默认：

``` text
EXECUTION_HALT
```

严重时：

``` text
ACCOUNT_QUARANTINE
```

------------------------------------------------------------------------

# 89. Database Write Failure

若 execution path 无法可靠持久化：

``` text
EXECUTION_HALT
```

------------------------------------------------------------------------

# 90. Database Entirely Unavailable

如果无法持久化 control transition：

``` text
process-local emergency gate
```

可作为最后防线立即阻止 side effect。

------------------------------------------------------------------------

# 91. Durable vs Process-Local Gate

正式：

``` text
PostgreSQL control = authoritative durable control

ProcessLocalEmergencyGate = fail-safe supplemental barrier
```

------------------------------------------------------------------------

# 92. ProcessLocalEmergencyGate

仅允许：

``` text
OPEN → BLOCKED
```

不能用来：

``` text
re-enable Live
```

------------------------------------------------------------------------

# 93. Database Recovery

DB 恢复后：

``` text
persist incident/control
reconcile
```

在此之前：

``` text
no automatic Live resume
```

------------------------------------------------------------------------

# 94. Fail Closed

execution safety control 读取失败：

``` text
block external mutation
```

------------------------------------------------------------------------

# 95. Fail Closed Does Not Mean Stop Fact Intake

仍尽可能：

``` text
receive private events
query
monitor
```

------------------------------------------------------------------------

# 96. Maintenance Mode

定义：

``` text
LiveMaintenanceWindow
```

用于计划维护。

------------------------------------------------------------------------

# 97. Maintenance Is Not Incident

维护是：

``` text
planned operational restriction
```

但仍走同一 permission engine。

------------------------------------------------------------------------

# 98. Maintenance Modes

V1：

``` text
ENTRY_BLOCK
EXECUTION_HALT
```

------------------------------------------------------------------------

# 99. Maintenance Start

operator 显式：

``` text
StartLiveMaintenanceCommand
```

------------------------------------------------------------------------

# 100. Maintenance End

结束维护：

``` text
does not automatically resume
```

仍执行：

``` text
ReArm
```

------------------------------------------------------------------------

# 101. Maintenance Reason

必须填写：

``` text
reason
planned work
operator
```

------------------------------------------------------------------------

# 102. Maintenance and Incident

若维护期间发生更严重 Incident：

``` text
most restrictive wins
```

结束维护不能解除 Incident overlay。

------------------------------------------------------------------------

# 103. Live Control State Model

建议：

``` text
LiveOperationsState
├── accountBindingId
├── liveTradingControl
├── operationalOverlay
├── processEmergencyBlocked
├── effectiveMode
├── controlRevision
├── activeIncidentCount
├── highestSeverity
├── activeMaintenanceId nullable
├── lastChangedAt
├── lastChangedBy
└── rowVersion
```

------------------------------------------------------------------------

# 104. Effective Mode

UI-friendly projection：

``` text
NORMAL
EXIT_ONLY
HALTED
QUARANTINED
MAINTENANCE
NOT_READY
```

------------------------------------------------------------------------

# 105. Effective Mode Is Projection

不是新的 authoritative state machine。

authoritative inputs 仍是：

``` text
control
overlay
maintenance
readiness
```

------------------------------------------------------------------------

# 106. Avoid Conflicting States

不要把：

``` text
NORMAL/EXIT_ONLY/HALTED
```

再写进多个可独立修改的表形成冲突。

------------------------------------------------------------------------

# 107. Operational Overlay Derivation

如果存在多个 active causes：

``` text
effectiveOverlay = maxRestriction(active causes)
```

------------------------------------------------------------------------

# 108. Cause Model

建议：

``` text
OperationalRestrictionCause
├── causeId
├── sourceType
├── sourceId
├── requestedOverlay
├── active
├── activatedAt
├── clearedAt nullable
└── evidence
```

------------------------------------------------------------------------

# 109. Why Causes

避免：

``` text
Incident A 设置 HALT
Incident B 设置 ENTRY_BLOCK
B resolved 后错误地把全局状态恢复 NONE
```

------------------------------------------------------------------------

# 110. Recompute, Do Not Toggle

每次 cause 变化：

``` text
effectiveOverlay
=
most restrictive active cause
```

------------------------------------------------------------------------

# 111. Clear One Cause

只清：

``` text
that cause
```

不直接：

``` text
set global overlay NONE
```

------------------------------------------------------------------------

# 112. Manual Kill Switch Cause

manual kill 创建：

``` text
sourceType = OPERATOR_KILL_SWITCH
```

------------------------------------------------------------------------

# 113. Automatic Cause

自动 trip：

``` text
sourceType = INCIDENT
sourceId = incidentId
```

------------------------------------------------------------------------

# 114. Maintenance Cause

``` text
sourceType = MAINTENANCE
```

------------------------------------------------------------------------

# 115. Cause Persistence

active cause 必须 durable。

------------------------------------------------------------------------

# 116. Restart

应用重启：

``` text
load active causes
recompute overlay
```

不得默认 NONE。

------------------------------------------------------------------------

# 117. Startup Default

在 controls 尚未加载/验证前：

``` text
external mutation blocked
```

------------------------------------------------------------------------

# 118. Startup Sequence

正式：

``` text
application boot
→ process emergency gate BLOCKED
→ load durable Live controls
→ load active restriction causes
→ connect market/private channels
→ recover unresolved Orders
→ account reconciliation
→ evaluate readiness
→ keep/raise restrictions as required
→ operator/system re-arm eligibility
→ only then permit normal execution
```

------------------------------------------------------------------------

# 119. No Auto-Enable on Restart

即使上次：

``` text
ENABLED + NONE
```

重启后也不能在 recovery/reconciliation 前直接下单。

------------------------------------------------------------------------

# 120. Startup Guard vs Durable State

可以保持 durable：

``` text
ENABLED + NONE
```

但 startup ephemeral guard：

``` text
BLOCKED
```

直到 startup safety sequence 完成。

------------------------------------------------------------------------

# 121. Startup Guard Release

只在：

``` text
startup recovery completed
required reconciliation consistent
channels healthy
readiness evaluated
```

后释放。

------------------------------------------------------------------------

# 122. Release Does Not Override Durable Restriction

若 durable overlay：

``` text
ENTRY_BLOCK
```

startup guard release 后仍：

``` text
ENTRY_BLOCK
```

------------------------------------------------------------------------

# 123. Emergency Managed-Order Cancellation

10C 明确：

``` text
Kill Switch does not automatically cancel existing orders
```

10D 定义一个独立显式运维动作：

``` text
EmergencyCancelManagedOrdersCommand
```

------------------------------------------------------------------------

# 124. Managed Only

只允许目标：

``` text
QSP-owned
known
non-terminal
managed Orders
```

------------------------------------------------------------------------

# 125. No Exchange-Wide Blind Cancel-All

V1 禁止：

``` text
cancel every Binance order
```

因为账户可能存在：

``` text
external/manual activity
```

且归属未确认。

------------------------------------------------------------------------

# 126. Cancellation Selection

命令先生成：

``` text
EmergencyCancellationPlan
```

------------------------------------------------------------------------

# 127. Cancellation Plan

``` text
planId
accountBindingId
controlRevision
orderIds
clientOrderIds
exchangeOrderIds
positionIds
orderStatuses
createdAt
createdBy
planHash
expiresAt
```

------------------------------------------------------------------------

# 128. Plan Is Snapshot

执行前必须重新验证每个 Order。

------------------------------------------------------------------------

# 129. Plan Expiry

避免 operator 对旧页面执行过期 cancel。

------------------------------------------------------------------------

# 130. Cancel Requires Explicit Confirmation

V1：

``` text
build plan
→ inspect
→ confirm planHash
→ execute
```

------------------------------------------------------------------------

# 131. Cancel Does Not Liquidate

只：

``` text
cancel open managed exchange Orders
```

不创建新的 SELL。

------------------------------------------------------------------------

# 132. Cancel Uses 10C

每个 Order 通过：

``` text
LiveOrderCancellationService
```

------------------------------------------------------------------------

# 133. Cancel Race

仍遵循：

``` text
Fill may win
cancel accepted ≠ no fill
```

------------------------------------------------------------------------

# 134. UNKNOWN Order in Cancel Plan

UNKNOWN 必须先：

``` text
recover/query
```

不能盲目假定可 cancel。

------------------------------------------------------------------------

# 135. Quarantine and Emergency Cancel

`ACCOUNT_QUARANTINE` 默认阻止自动 mutation。

operator 可显式执行：

``` text
EmergencyCancelManagedOrdersCommand
```

但每个 Order 必须具备：

``` text
trustworthy identity
```

------------------------------------------------------------------------

# 136. No Emergency Liquidate Command V1

明确不实现：

``` text
SellAllPositionsNow
LiquidatePortfolio
```

------------------------------------------------------------------------

# 137. Why No Auto Liquidation

在：

``` text
account mismatch
UNKNOWN orders
stale market
private stream gap
```

时自动全卖可能：

``` text
duplicate SELL
sell wrong quantity
sell assets not controlled by QSP
```

------------------------------------------------------------------------

# 138. Operator Actions

V1：

``` text
SetLiveTradingControlCommand
TriggerKillSwitchCommand
AcknowledgeLiveIncidentCommand
StartIncidentRecoveryCommand
ResolveLiveIncidentCommand
ReArmLiveOperationsCommand
StartLiveMaintenanceCommand
EndLiveMaintenanceCommand
BuildEmergencyCancellationPlanCommand
ConfirmEmergencyCancellationPlanCommand
RecoverLiveOrderCommand
StartAccountReconciliationCommand
```

------------------------------------------------------------------------

# 139. SetLiveTradingControl

允许：

``` text
ENABLED
EXIT_ONLY
DISABLED
```

------------------------------------------------------------------------

# 140. Restrictive Set

``` text
ENABLED → EXIT_ONLY
ENABLED → DISABLED
EXIT_ONLY → DISABLED
```

可立即执行。

------------------------------------------------------------------------

# 141. Permissive Set

``` text
DISABLED → EXIT_ONLY
DISABLED → ENABLED
EXIT_ONLY → ENABLED
```

必须经过：

``` text
LiveControlEnablementValidator
```

------------------------------------------------------------------------

# 142. LiveControlEnablementValidator

至少检查：

``` text
qsp.live-trading.enabled
qsp.live.execution.enabled
environment match
account binding
Champion availability
market readiness
private channel readiness
account reconciliation consistency
managed asset coverage
unresolved UNKNOWN orders
active incidents
active maintenance
time skew
exchange permissions
symbol rules readiness
```

------------------------------------------------------------------------

# 143. ENABLED Is Explicit

即使所有 readiness 自动变好：

``` text
DISABLED
```

也不会自动变：

``` text
ENABLED
```

------------------------------------------------------------------------

# 144. EXIT_ONLY Recovery

如果 operator 只希望恢复退出能力：

``` text
DISABLED → EXIT_ONLY
```

可使用较窄的 readiness gate。

------------------------------------------------------------------------

# 145. Action-Specific Re-Arm

例如：

``` text
market data degraded
```

可能：

``` text
OPEN remains blocked
CLOSE allowed under degraded-exit policy
```

------------------------------------------------------------------------

# 146. Reason Required

所有人工控制变更必须：

``` text
reason non-blank
```

------------------------------------------------------------------------

# 147. Operator Identity

从认证上下文获取：

``` text
actorId
```

不得由 request body 自报。

------------------------------------------------------------------------

# 148. Authentication/RBAC Boundary

完整企业 RBAC 不在 V1。

但必须至少区分：

``` text
VIEWER
LIVE_OPERATOR
LIVE_ADMIN
```

------------------------------------------------------------------------

# 149. VIEWER

只读。

------------------------------------------------------------------------

# 150. LIVE_OPERATOR

可：

``` text
restrict
acknowledge
start recovery
request cancellation plan
```

------------------------------------------------------------------------

# 151. LIVE_ADMIN

可：

``` text
perform permissive re-arm
enable Live
confirm emergency managed cancellation
```

------------------------------------------------------------------------

# 152. Restrictive Access Principle

未来可允许更多角色：

``` text
stop
```

但恢复权限必须更严格。

------------------------------------------------------------------------

# 153. No Frontend-Only RBAC

后端必须 enforce。

------------------------------------------------------------------------

# 154. Audit Event

每个运维动作产生：

``` text
LiveOperationAuditRecord
```

------------------------------------------------------------------------

# 155. Audit Fields

``` text
auditId
actionType
actorId
actorRole
accountBindingId
requestedAt
completedAt
requestId
expectedControlRevision nullable
previousControl
newControl
previousOverlay
newOverlay
incidentId nullable
maintenanceId nullable
planId nullable
reason
result
failureCode nullable
evidence
sourceIpHash nullable
userAgentClass nullable
```

------------------------------------------------------------------------

# 156. No Sensitive PII Requirement

audit 不需要保存完整：

``` text
IP
user agent
```

如保存，按安全策略最小化/哈希。

------------------------------------------------------------------------

# 157. Audit Append-Only

正式运维 audit：

``` text
immutable
no update/delete through normal API
```

------------------------------------------------------------------------

# 158. Audit and Domain Facts

Audit 不能替代：

``` text
control state
incident
restriction cause
```

------------------------------------------------------------------------

# 159. Reason Codes

建议：

``` text
LIVE_CONTROL_DISABLED
LIVE_CONTROL_EXIT_ONLY
LIVE_ENTRY_BLOCKED
LIVE_EXECUTION_HALTED
LIVE_ACCOUNT_QUARANTINED
LIVE_STARTUP_GUARD_ACTIVE
LIVE_MAINTENANCE_ACTIVE
LIVE_INCIDENT_ACTIVE
LIVE_REARM_REQUIRED
LIVE_CONTROL_REVISION_CONFLICT
LIVE_PERMISSION_NOT_READY
LIVE_UNKNOWN_ORDER_BLOCK
LIVE_ACCOUNT_INCONSISTENT
LIVE_PRIVATE_STREAM_UNHEALTHY
LIVE_MARKET_NOT_READY
LIVE_TIME_SKEW_UNSAFE
LIVE_RATE_LIMIT_GUARD
LIVE_AUTH_FAILED
LIVE_EXCHANGE_PERMISSION_FAILED
LIVE_DATABASE_FAIL_CLOSED
LIVE_EMERGENCY_CANCEL_PLAN_EXPIRED
LIVE_EMERGENCY_CANCEL_PLAN_CHANGED
LIVE_MANAGED_ORDER_IDENTITY_UNTRUSTED
LIVE_REARM_VALIDATION_FAILED
```

------------------------------------------------------------------------

# 160. Reason Code Stability

reason code 可被：

``` text
UI
metrics
tests
audit
```

使用。

不要频繁重命名。

------------------------------------------------------------------------

# 161. Control Events

after commit：

``` text
LiveTradingControlChangedEvent
OperationalRestrictionActivatedEvent
OperationalRestrictionClearedEvent
LiveOperationalIncidentOpenedEvent
LiveOperationalIncidentAcknowledgedEvent
LiveOperationalIncidentResolvedEvent
LiveOperationsRearmedEvent
LiveMaintenanceStartedEvent
LiveMaintenanceEndedEvent
EmergencyCancellationPlanCreatedEvent
EmergencyManagedOrderCancellationStartedEvent
EmergencyManagedOrderCancellationCompletedEvent
```

------------------------------------------------------------------------

# 162. Events Are Notification

消费者不能假设：

``` text
event bus = source of truth
```

应可 query 当前状态。

------------------------------------------------------------------------

# 163. Duplicate Event

消费者 idempotent。

------------------------------------------------------------------------

# 164. Permission Check API

建议：

``` java
LiveActionPermission evaluate(
    LiveAction action,
    LiveActionContext context
);
```

------------------------------------------------------------------------

# 165. Pure vs I/O

`LivePermissionService` application 层可加载：

``` text
control/readiness/incidents
```

最终规则计算器建议纯函数：

``` text
LivePermissionPolicy
```

------------------------------------------------------------------------

# 166. LiveActionContext

建议：

``` text
accountBindingId
symbol nullable
positionId nullable
orderId nullable
strategyVersionId nullable
executionRequestId nullable
action
```

------------------------------------------------------------------------

# 167. Action-Specific Evidence

例如 CLOSE：

``` text
position sellable
no unknown exit
trusted account coverage
```

------------------------------------------------------------------------

# 168. No Global READY Shortcut

禁止：

``` text
if systemReady then everything allowed
```

------------------------------------------------------------------------

# 169. Market Safety Integration

消费：

``` text
MarketReadiness
MarketDataQuality
```

------------------------------------------------------------------------

# 170. Account Safety Integration

消费 10B：

``` text
LiveReadiness
AccountReconciliation
ManagedAssetCoverage
ExternalActivity
```

------------------------------------------------------------------------

# 171. Execution Safety Integration

消费 10C：

``` text
ExecutionChannelState
UNKNOWN Orders
private stream health
time skew
rate limit
stale orders
```

------------------------------------------------------------------------

# 172. Portfolio Safety Integration

读取：

``` text
portfolio invariants
active Position count
capital reservation consistency
```

------------------------------------------------------------------------

# 173. Strategy Safety Integration

读取：

``` text
Champion state
originating StrategyVersion lineage
```

不调用 Runtime。

------------------------------------------------------------------------

# 174. Champion Missing

对于新 OPEN：

``` text
block
```

已有 Position exit：

``` text
仍使用 originating StrategyVersion
```

沿用既有规则。

------------------------------------------------------------------------

# 175. Champion Promotion During Halt

允许研究/治理层完成 promotion 与否取决于 10A。

但：

``` text
promotion does not clear operational halt
```

------------------------------------------------------------------------

# 176. Champion Rollback During Incident

同样：

``` text
does not re-arm Live
```

------------------------------------------------------------------------

# 177. AI Boundary

AI 可：

``` text
summarize incident
explain evidence
suggest diagnostic checklist
```

AI 不可：

``` text
trigger real exchange mutation
clear Kill Switch
re-arm Live
enable Live
confirm emergency cancellation
mark incident resolved without deterministic checks
```

------------------------------------------------------------------------

# 178. AI Output Is Advisory

UI 必须标识：

``` text
advisory
```

------------------------------------------------------------------------

# 179. PnL-Based Safety

V1 不把：

``` text
daily loss threshold
drawdown threshold
```

直接纳入 automatic kill，除非后续单独 formalize Live Risk Limits。

------------------------------------------------------------------------

# 180. Why Deferred

历史/Backtest drawdown 与真实资金风险限额：

``` text
不是同一语义
```

需要独立资金风险规格。

------------------------------------------------------------------------

# 181. Operational Safety vs Risk Management

10D：

``` text
system correctness / operational trust
```

不是完整：

``` text
portfolio market-risk engine
```

------------------------------------------------------------------------

# 182. Incident Resolution Evidence

`ResolveLiveIncidentCommand` 必须引用：

``` text
resolution evidence
```

例如：

``` text
reconciliationRunId
orderRecoveryAttemptId
market readiness revision
private stream generation
time-sync observation
rules revision
```

------------------------------------------------------------------------

# 183. Resolve Does Not Re-Arm

正式：

``` text
RESOLVED
≠ permission restored
```

------------------------------------------------------------------------

# 184. Re-Arm After Resolve

只有：

``` text
required causes cleared
+ readiness valid
+ explicit re-arm
```

才减少 restriction。

------------------------------------------------------------------------

# 185. Automatic Cause Clearing

技术条件恢复后，可把 cause 标记：

``` text
eligibleForClear
```

V1 对高危 cause 不自动清除。

------------------------------------------------------------------------

# 186. Low-Risk Cause

例如短暂：

``` text
market stale
```

可以在 policy 中配置自动 clear eligibility。

但 overlay 仍可被：

``` text
latched incident/manual cause
```

保持。

------------------------------------------------------------------------

# 187. Flapping Detection

同一 incidentKey 在短时间反复：

``` text
open/resolve/open
```

记录：

``` text
flapCount
```

并可升级 severity/restriction。

------------------------------------------------------------------------

# 188. No Wall-Clock Business Race

所有 timeout/window 使用：

``` text
QspClock
```

application operational timing 可用 SystemQspClock。

------------------------------------------------------------------------

# 189. Instant/UTC

全部 operational timestamps：

``` text
Instant
UTC
TIMESTAMPTZ
```

------------------------------------------------------------------------

# 190. Maintenance Scheduling

V1 不实现后台 scheduler 自动开始维护。

operator command 即时开始/结束即可。

------------------------------------------------------------------------

# 191. Future Automation

未来若支持 maintenance schedule：

``` text
必须仍落 durable cause
```

------------------------------------------------------------------------

# 192. Persistence Tables

建议：

``` text
live_operations_state
live_operational_incident
operational_restriction_cause
live_maintenance_window
emergency_cancellation_plan
emergency_cancellation_plan_order
live_operation_audit
```

------------------------------------------------------------------------

# 193. live_operations_state

一 account binding 一行：

``` text
account_binding_id PK
live_trading_control
control_revision
last_changed_at
last_changed_by
row_version
```

`operationalOverlay` 推荐从 active causes 派生，不重复作为独立可写事实。

------------------------------------------------------------------------

# 194. Incident Table

索引：

``` text
(status, severity, detected_at)
(account_binding_id, status)
(incident_key, status)
```

------------------------------------------------------------------------

# 195. Active Incident Key Constraint

可通过 partial unique index 保证：

``` text
one active incident per incidentKey
```

------------------------------------------------------------------------

# 196. Restriction Cause Table

约束：

``` text
source_type + source_id + active episode unique
```

------------------------------------------------------------------------

# 197. Maintenance Table

状态：

``` text
ACTIVE
ENDED
CANCELLED
```

------------------------------------------------------------------------

# 198. Cancellation Plan Persistence

plan 与 order list immutable。

执行结果另存：

``` text
per-order cancellation result
```

------------------------------------------------------------------------

# 199. Audit Table

append-only。

------------------------------------------------------------------------

# 200. No Hard Delete

以下不 hard delete：

``` text
incident
restriction cause history
maintenance
cancellation plan
audit
```

------------------------------------------------------------------------

# 201. Transactions

restrictive transition：

``` text
BEGIN
create/update incident/cause
increment control/restriction revision as needed
append audit
COMMIT
publish event
```

------------------------------------------------------------------------

# 202. No Network in Control Transaction

禁止：

``` text
DB transaction
→ call Binance
→ wait
→ commit
```

------------------------------------------------------------------------

# 203. Re-Arm Transaction

先在事务外/短 query 阶段收集 fresh facts。

最终短事务：

``` text
revalidate revisions
clear eligible causes
append audit
commit
```

------------------------------------------------------------------------

# 204. TOCTOU Protection

re-arm 期间如果新 incident 出现：

``` text
revision/cause set changed
→ reject/re-evaluate
```

------------------------------------------------------------------------

# 205. Emergency Cancel Transaction Boundary

plan create：

``` text
DB only
```

plan execute：

``` text
claim plan
→ per-order bounded cancellation calls
→ persist each outcome
```

不包一个大事务。

------------------------------------------------------------------------

# 206. Partial Emergency Cancel Failure

一个 Order cancel 失败：

``` text
其他 Order 继续
```

最终 summary：

``` text
COMPLETED
PARTIALLY_COMPLETED
FAILED
```

------------------------------------------------------------------------

# 207. Cancel Summary Does Not Clear Halt

即使全部 cancel 成功：

``` text
operational restriction remains
```

直到 re-arm。

------------------------------------------------------------------------

# 208. Public API

建议 `trading.api` / dedicated operations public facade：

``` text
GetLiveOperationsStateQuery
GetEffectiveLivePermissionsQuery
SetLiveTradingControlCommand
TriggerKillSwitchCommand
AcknowledgeLiveIncidentCommand
StartIncidentRecoveryCommand
ResolveLiveIncidentCommand
ReArmLiveOperationsCommand
ListLiveOperationalIncidentsQuery
GetLiveOperationalIncidentQuery
StartLiveMaintenanceCommand
EndLiveMaintenanceCommand
BuildEmergencyCancellationPlanCommand
GetEmergencyCancellationPlanQuery
ConfirmEmergencyCancellationPlanCommand
ListLiveOperationAuditQuery
```

------------------------------------------------------------------------

# 209. API Boundary

不要暴露：

``` text
JPA/jOOQ record
Binance DTO
credential material
```

------------------------------------------------------------------------

# 210. TriggerKillSwitch Request

建议：

``` text
accountBindingId
level
reason
expectedControlRevision nullable
requestId
```

restrictive stale revision 不得导致降级。

------------------------------------------------------------------------

# 211. ReArm Request

建议：

``` text
accountBindingId
targetOverlay
targetLiveTradingControl nullable
expectedControlRevision
incidentIds
reason
requestId
```

------------------------------------------------------------------------

# 212. Idempotency Request ID

人工 mutation command：

``` text
requestId
```

用于防止浏览器重试重复执行。

------------------------------------------------------------------------

# 213. Idempotency Scope

``` text
actor + command type + requestId
```

或全局 UUID unique。

------------------------------------------------------------------------

# 214. Duplicate Mutation Request

返回已有结果。

------------------------------------------------------------------------

# 215. Frontend --- Live Operations Console

新增/扩展：

``` text
System Status / Live Operations
```

------------------------------------------------------------------------

# 216. Top-Level Banner

必须显示：

``` text
LIVE DISABLED
EXIT ONLY
ENTRY BLOCKED
EXECUTION HALTED
ACCOUNT QUARANTINED
MAINTENANCE
NOT READY
NORMAL
```

------------------------------------------------------------------------

# 217. No Green Based on Config Alone

不能因为：

``` text
LIVE_TRADING_ENABLED=true
```

就显示 NORMAL。

------------------------------------------------------------------------

# 218. Control Card

展示：

``` text
LiveTradingControl
Operational Overlay
Effective Mode
control revision
startup guard
last changed by/at
```

------------------------------------------------------------------------

# 219. Readiness Card

展示：

``` text
market
account
reconciliation
private stream
execution channel
time sync
rate limit
Champion
unknown orders
```

------------------------------------------------------------------------

# 220. Incident Panel

展示：

``` text
open incidents
severity
category
trigger
overlay
detectedAt
status
evidence links
```

------------------------------------------------------------------------

# 221. Kill Switch UX

按钮：

``` text
Block Entries
Halt Strategy Execution
Quarantine Account
```

限制越强，视觉越明确。

------------------------------------------------------------------------

# 222. Restrictive Confirmation

`Block Entries` 可简单确认。

`Halt` / `Quarantine` 要求：

``` text
reason
explicit confirmation
```

但不能设计成需要复杂流程导致紧急时无法停止。

------------------------------------------------------------------------

# 223. Re-Arm UX

与 Kill Switch 分离。

展示：

``` text
failed prerequisites
blocking incidents
unresolved orders
latest reconciliation
target capability
```

------------------------------------------------------------------------

# 224. No Single "Resume Anyway"

V1 不提供：

``` text
force resume
ignore checks
```

------------------------------------------------------------------------

# 225. Emergency Cancel UX

流程：

``` text
Build Plan
→ review managed orders
→ confirm exact planHash
→ execute
→ inspect per-order outcomes
```

------------------------------------------------------------------------

# 226. Cancellation Warning

明确：

``` text
Cancellation may race with fills.
A successful request does not erase fills.
```

------------------------------------------------------------------------

# 227. No Sell-All Button

V1 Operations Console 不提供：

``` text
Sell All
Liquidate All
```

------------------------------------------------------------------------

# 228. Audit View

可过滤：

``` text
time
actor
action
result
incident
control transition
```

------------------------------------------------------------------------

# 229. SSE

可推送：

``` text
LiveOperationsStateChanged
LiveIncidentChanged
LivePermissionChanged
EmergencyCancellationProgress
```

------------------------------------------------------------------------

# 230. SSE Is Projection

页面 reload 后：

``` text
query API source of truth
```

------------------------------------------------------------------------

# 231. Observability Metrics

建议：

``` text
qsp_live_effective_mode{mode}
qsp_live_control_state{state}
qsp_live_operational_overlay{overlay}
qsp_live_active_incidents{severity}
qsp_live_safety_trip_total{category,overlay,source}
qsp_live_rearm_total{result,target}
qsp_live_kill_switch_total{level,result}
qsp_live_permission_denied_total{action,reason}
qsp_live_maintenance_active
qsp_live_emergency_cancel_total{result}
qsp_live_emergency_cancel_order_total{result}
qsp_live_startup_guard
qsp_live_fail_closed_total{reason}
```

------------------------------------------------------------------------

# 232. Metric Tags

禁止：

``` text
incidentId
orderId
positionId
actorId
account key
requestId
```

高基数 tag。

------------------------------------------------------------------------

# 233. Alerts

至少：

``` text
ACCOUNT_QUARANTINE active
EXECUTION_HALT active
UNKNOWN order incident
reconciliation inconsistent
private stream gap
auth/permission failure
database fail-closed
startup guard stuck
re-arm repeatedly failing
incident flapping
emergency cancellation partial failure
```

------------------------------------------------------------------------

# 234. Alert Does Not Change Permission

除非通过：

``` text
typed safety trip policy
```

明确映射。

------------------------------------------------------------------------

# 235. Structured Logs

字段：

``` text
action
actorId
accountBindingId
controlRevision
previousControl
newControl
previousOverlay
newOverlay
incidentId
incidentCategory
restrictionCauseId
permissionAction
permissionAllowed
primaryReasonCode
requestId
```

------------------------------------------------------------------------

# 236. Sensitive Logging

不记录：

``` text
credential
API secret
signature
raw private account payload
```

------------------------------------------------------------------------

# 237. Test Strategy

必须覆盖：

``` text
domain policy
application commands
concurrency
restart
fault injection
permission race
incident dedup
cause aggregation
re-arm TOCTOU
emergency cancellation
frontend API contract
architecture
PostgreSQL Testcontainers
```

------------------------------------------------------------------------

# 238. Test --- Most Restrictive Wins

组合：

``` text
ENABLED
+ ENTRY_BLOCK
+ NOT_READY
```

OPEN 必须 denied。

------------------------------------------------------------------------

# 239. Test --- Overlay Cannot Grant

``` text
DISABLED + NONE
```

不能 OPEN。

------------------------------------------------------------------------

# 240. Test --- EXIT_ONLY

OPEN denied，eligible CLOSE 可继续。

------------------------------------------------------------------------

# 241. Test --- EXECUTION_HALT

automatic OPEN/CLOSE 都 denied。

read/recover/reconcile allowed。

------------------------------------------------------------------------

# 242. Test --- QUARANTINE

automatic mutation denied。

read/reconcile allowed。

------------------------------------------------------------------------

# 243. Test --- Kill Switch Immediate

即使 market/account service unavailable：

``` text
durable restriction still commits
```

只要 DB 可用。

------------------------------------------------------------------------

# 244. Test --- No Binance Call During Kill

触发 kill 本身无 exchange call。

------------------------------------------------------------------------

# 245. Test --- Worker Race Before Submit

worker 已 admission。

kill commit。

worker final preflight：

``` text
no send
```

------------------------------------------------------------------------

# 246. Test --- Worker Already Sent

kill 后不把 Order 标 rejected/cancelled。

------------------------------------------------------------------------

# 247. Test --- Control Revision

每次 mutation revision 增加。

------------------------------------------------------------------------

# 248. Test --- Stale Re-Arm

expected revision 旧：

``` text
CONTROL_REVISION_CONFLICT
```

------------------------------------------------------------------------

# 249. Test --- Stale Restrictive Command

当前 QUARANTINE，旧命令 BLOCK_ENTRIES：

``` text
remain QUARANTINE
```

------------------------------------------------------------------------

# 250. Test --- Restrictive Idempotency

重复 requestId 不重复 audit/economic side effect。

------------------------------------------------------------------------

# 251. Test --- Incident Dedup

相同 active incidentKey 不创建无限 incident。

------------------------------------------------------------------------

# 252. Test --- Incident New Episode

CLOSED 后再触发创建新 incident。

------------------------------------------------------------------------

# 253. Test --- Acknowledge

不改变 overlay。

------------------------------------------------------------------------

# 254. Test --- Resolve

不自动 re-arm。

------------------------------------------------------------------------

# 255. Test --- Latching

trigger condition 消失后权限不自动恢复。

------------------------------------------------------------------------

# 256. Test --- Partial Re-Arm

QUARANTINE → HALT 成功，但不直接 NORMAL。

------------------------------------------------------------------------

# 257. Test --- Re-Arm Requires Readiness

readiness 不通过：

``` text
re-arm rejected
```

------------------------------------------------------------------------

# 258. Test --- Re-Arm UNKNOWN BUY

unresolved UNKNOWN BUY 阻止恢复 OPEN。

------------------------------------------------------------------------

# 259. Test --- Re-Arm UNKNOWN SELL

按 policy 阻止相关 close/全局恢复。

------------------------------------------------------------------------

# 260. Test --- Re-Arm Reconciliation

需要 fresh consistent reconciliation。

------------------------------------------------------------------------

# 261. Test --- Re-Arm TOCTOU

validation 后、新 incident 在 commit 前出现：

``` text
re-arm fails/re-evaluates
```

------------------------------------------------------------------------

# 262. Test --- Cause Aggregation

Incident A HALT，Incident B ENTRY_BLOCK。

清 B：

``` text
still HALT
```

------------------------------------------------------------------------

# 263. Test --- Clear Strong Cause

清 A 后 B active：

``` text
ENTRY_BLOCK
```

------------------------------------------------------------------------

# 264. Test --- Maintenance + Incident

maintenance ENTRY_BLOCK + incident QUARANTINE。

结束 maintenance：

``` text
still QUARANTINE
```

------------------------------------------------------------------------

# 265. Test --- Restart Loads Causes

重启不回 NONE。

------------------------------------------------------------------------

# 266. Test --- Startup Guard

durable ENABLED+NONE 也先 blocked。

------------------------------------------------------------------------

# 267. Test --- Startup Recovery Before Release

Order recovery/reconciliation 未完成：

``` text
guard remains
```

------------------------------------------------------------------------

# 268. Test --- No Auto Enable Restart

startup 不直接 submit。

------------------------------------------------------------------------

# 269. Test --- DB Control Read Failure

execution mutation fail closed。

------------------------------------------------------------------------

# 270. Test --- Process Emergency Gate

DB failure 时本进程阻止 external mutation。

------------------------------------------------------------------------

# 271. Test --- Process Gate Cannot Re-enable

只有 BLOCK 能由本地 gate 表达。

------------------------------------------------------------------------

# 272. Test --- Market Stale Trip

默认 ENTRY_BLOCK。

------------------------------------------------------------------------

# 273. Test --- Market Stale Does Not Blindly Block Safe Exit

使用 05C/10B degraded-exit policy。

------------------------------------------------------------------------

# 274. Test --- Private Stream Disconnect

ENTRY_BLOCK + reconnect/reconcile trigger。

------------------------------------------------------------------------

# 275. Test --- Severe Private Gap

升级 HALT/QUARANTINE。

------------------------------------------------------------------------

# 276. Test --- Reconciliation In Progress

new OPEN blocked。

------------------------------------------------------------------------

# 277. Test --- Reconciliation Inconsistent

QUARANTINE。

------------------------------------------------------------------------

# 278. Test --- Managed Asset Shortfall

QUARANTINE。

------------------------------------------------------------------------

# 279. Test --- External Unknown Activity

QUARANTINE。

------------------------------------------------------------------------

# 280. Test --- UNKNOWN BUY

至少 ENTRY_BLOCK。

------------------------------------------------------------------------

# 281. Test --- UNKNOWN SELL

不会允许重复 SELL。

------------------------------------------------------------------------

# 282. Test --- Auth Failure

QUARANTINE。

------------------------------------------------------------------------

# 283. Test --- Permission Failure

QUARANTINE。

------------------------------------------------------------------------

# 284. Test --- Time Skew

正确 trip。

------------------------------------------------------------------------

# 285. Test --- Rate Limit

new BUY blocked，recovery budget preserved。

------------------------------------------------------------------------

# 286. Test --- Private Event Lag

正确 trip。

------------------------------------------------------------------------

# 287. Test --- Portfolio Invariant

HALT/QUARANTINE。

------------------------------------------------------------------------

# 288. Test --- DB Write Failure in Execution Path

HALT/fail closed。

------------------------------------------------------------------------

# 289. Test --- Maintenance Start

restriction active。

------------------------------------------------------------------------

# 290. Test --- Maintenance End

不自动 NORMAL。

------------------------------------------------------------------------

# 291. Test --- Maintenance Reason Required

空 reason rejected。

------------------------------------------------------------------------

# 292. Test --- Operator Reason Required

所有 manual mutation 空 reason rejected。

------------------------------------------------------------------------

# 293. Test --- Actor From Auth Context

body 中伪造 actor 无效。

------------------------------------------------------------------------

# 294. Test --- VIEWER

不能 mutation。

------------------------------------------------------------------------

# 295. Test --- LIVE_OPERATOR Restrict

可 restrict。

------------------------------------------------------------------------

# 296. Test --- LIVE_OPERATOR Cannot Re-enable

不能 permissive re-arm 到 ENABLED。

------------------------------------------------------------------------

# 297. Test --- LIVE_ADMIN Re-Arm

仍必须通过 readiness，不是 bypass。

------------------------------------------------------------------------

# 298. Test --- Audit Append-Only

不能通过 normal API 修改。

------------------------------------------------------------------------

# 299. Test --- Audit Atomicity

control mutation 成功则 audit 同事务存在。

------------------------------------------------------------------------

# 300. Test --- Events After Commit

control/incident events after commit。

------------------------------------------------------------------------

# 301. Test --- Event Duplicate Consumer

projection 幂等。

------------------------------------------------------------------------

# 302. Test --- Emergency Cancellation Plan Managed Only

外部 Order 不进入 plan。

------------------------------------------------------------------------

# 303. Test --- Plan Hash

order set/status/control revision 变化影响 hash。

------------------------------------------------------------------------

# 304. Test --- Plan Expiry

expired plan 不执行。

------------------------------------------------------------------------

# 305. Test --- Plan Changed

Order 状态变化后重新验证。

------------------------------------------------------------------------

# 306. Test --- UNKNOWN Not Blind Cancelled

先 recover。

------------------------------------------------------------------------

# 307. Test --- Emergency Cancel Fill Race

Fill 永久保留。

------------------------------------------------------------------------

# 308. Test --- Partial Cancel Failure

其他 Orders 继续。

------------------------------------------------------------------------

# 309. Test --- Cancel Success Does Not Re-Arm

restriction remains。

------------------------------------------------------------------------

# 310. Test --- No Sell-All API

Public API 不存在 liquidation shortcut。

------------------------------------------------------------------------

# 311. Test --- Champion Promotion Does Not Clear Halt

overlay unchanged。

------------------------------------------------------------------------

# 312. Test --- Champion Rollback Does Not Clear Halt

overlay unchanged。

------------------------------------------------------------------------

# 313. Test --- AI Cannot Re-Arm

AI module 无 mutation dependency/path。

------------------------------------------------------------------------

# 314. Test --- AI Cannot Confirm Cancel

AI 无此 command authority。

------------------------------------------------------------------------

# 315. Test --- No PnL Auto-Kill in 10D

除非另有正式 risk-limit spec，不因简单 PnL threshold 自动 trip。

------------------------------------------------------------------------

# 316. Test --- Permission Is Action-Specific

OPEN/CLOSE/READ 得到不同结果。

------------------------------------------------------------------------

# 317. Test --- Final Preflight Re-evaluates

旧 permission snapshot 不可直接提交。

------------------------------------------------------------------------

# 318. Test --- Redis Loss

durable controls/incidents 不丢。

------------------------------------------------------------------------

# 319. Test --- PostgreSQL Restart

active causes/control/audit 恢复。

------------------------------------------------------------------------

# 320. Test --- Concurrent Kill Switch

多个并发 restrictive commands 最终取最严格。

------------------------------------------------------------------------

# 321. Test --- Concurrent Re-Arm and Trip

trip 不会被 stale re-arm 覆盖。

------------------------------------------------------------------------

# 322. Test --- Concurrent Cause Clear

不会误清其他 active cause。

------------------------------------------------------------------------

# 323. Test --- Incident Flapping

flap count 正确。

------------------------------------------------------------------------

# 324. Test --- Metrics No High Cardinality

无 incident/order/actor ID tags。

------------------------------------------------------------------------

# 325. Architecture Tests

必须断言：

``` text
strategy does not depend on live operations internal package
ai does not depend on live mutation commands
Binance adapter does not own operational policy
frontend cannot bypass backend permission
operational control does not access StrategyRuntime
incident service does not mutate Position directly
kill switch service does not mark Order terminal
kill switch service does not mark Position CLOSED
emergency cancel delegates to 10C cancellation service
```

------------------------------------------------------------------------

# 326. PostgreSQL Testcontainers

覆盖：

``` text
control revision concurrency
incident active-key uniqueness
restriction cause aggregation
restart recovery
audit atomicity
request idempotency
maintenance persistence
cancellation plan immutability
plan order uniqueness
concurrent trip/re-arm
```

------------------------------------------------------------------------

# 327. Performance

Kill Switch 不是 HFT，但 restrictive command 必须短路径。

目标：

``` text
no exchange network dependency
small DB transaction
bounded rows
no scan of all historical audit
no synchronous full reconciliation before restriction
```

------------------------------------------------------------------------

# 328. Re-Arm May Be Slower

因为需要：

``` text
fresh evidence
```

但必须：

``` text
bounded
observable
timeout-safe
```

------------------------------------------------------------------------

# 329. No Giant Global Lock

并发控制使用：

``` text
rowVersion
DB constraints
short transactions
```

不使用 JVM 全局大锁作为唯一保证。

------------------------------------------------------------------------

# 330. Configuration

建议：

``` text
qsp.live-trading.enabled=false
qsp.live.execution.enabled=false
qsp.live.operations.startup-guard-enabled=true
qsp.live.operations.auto-trip-enabled=true
qsp.live.operations.incident-latching-enabled=true
qsp.live.operations.emergency-cancel-plan-ttl
qsp.live.operations.rearm-reconciliation-max-age
qsp.live.operations.flap-window
qsp.live.operations.flap-threshold
```

------------------------------------------------------------------------

# 331. Safe Defaults

必须：

``` text
live trading false
live execution false
startup guard true
incident latching true
```

------------------------------------------------------------------------

# 332. Configuration Cannot Clear Durable Incident

修改配置：

``` text
auto-trip-enabled=false
```

不得自动清除已有 active restriction。

------------------------------------------------------------------------

# 333. Local Development

dev profile 可以：

``` text
simulate operations
```

但不能因为 UI demo 自动启用 production Live。

------------------------------------------------------------------------

# 334. Production Startup

若关键 operational tables/migrations 缺失：

``` text
Live external mutation hard blocked
```

------------------------------------------------------------------------

# 335. Implementation Tasks

## Task 1 --- Formalize LiveTradingControl

统一：

``` text
ENABLED
EXIT_ONLY
DISABLED
```

移除重复/冲突开关语义。

## Task 2 --- Operational Restriction Model

实现：

``` text
OperationalSafetyOverlay
OperationalRestrictionCause
cause aggregation
most restrictive wins
```

## Task 3 --- Live Permission Engine

实现：

``` text
LiveAction
LiveActionContext
LiveActionPermission
LivePermissionPolicy
LivePermissionService
```

## Task 4 --- Kill Switch

实现：

``` text
TriggerKillSwitchCommand
BLOCK_ENTRIES
HALT_STRATEGY_EXECUTION
QUARANTINE_ACCOUNT
```

## Task 5 --- Final Execution Boundary Guard

10C worker/cancel path 接入最新 permission check。

## Task 6 --- Incident Domain

实现：

``` text
LiveOperationalIncident
status
category
severity
source
incidentKey
dedup
flapping
```

## Task 7 --- Automatic Safety Trip

实现：

``` text
LiveSafetyTripService
LiveSafetyTripPolicy
typed event mapping
```

## Task 8 --- Re-Arm

实现：

``` text
ReArmLiveOperationsCommand
LiveControlEnablementValidator
partial re-arm
revision guard
fresh evidence
```

## Task 9 --- Startup Guard

实现：

``` text
process-local startup block
recovery/reconciliation sequence
explicit release
```

## Task 10 --- Fail-Closed Gate

实现：

``` text
ProcessLocalEmergencyGate
```

仅可收紧。

## Task 11 --- Maintenance

实现：

``` text
StartLiveMaintenanceCommand
EndLiveMaintenanceCommand
maintenance restriction cause
```

## Task 12 --- Emergency Managed Cancellation

实现：

``` text
BuildEmergencyCancellationPlanCommand
planHash
TTL
managed-only scope
confirm
per-order 10C cancel
summary
```

## Task 13 --- Operator Authorization

至少：

``` text
VIEWER
LIVE_OPERATOR
LIVE_ADMIN
```

后端 enforce。

## Task 14 --- Audit

实现 append-only：

``` text
LiveOperationAuditRecord
```

## Task 15 --- Persistence

Flyway + jOOQ：

``` text
live_operations_state
live_operational_incident
operational_restriction_cause
live_maintenance_window
emergency_cancellation_plan
emergency_cancellation_plan_order
live_operation_audit
```

## Task 16 --- Public API

实现 208 节。

## Task 17 --- Events

实现 161 节 after-commit events。

## Task 18 --- Frontend Operations Console

实现：

``` text
effective mode
control
readiness
incidents
kill switch
re-arm
maintenance
emergency cancellation
audit
```

## Task 19 --- Observability

实现 metrics/alerts/logs。

## Task 20 --- Concurrency Tests

重点：

``` text
kill vs submit
trip vs re-arm
multiple causes
restart
idempotent mutation
```

## Task 21 --- Testcontainers / Architecture

实现 325～326 节。

------------------------------------------------------------------------

# 336. Acceptance Criteria

完成后必须满足：

1.  `LiveTradingControl` 只有一套正式语义。
2.  `ENABLED/EXIT_ONLY/DISABLED` 行为明确。
3.  `OperationalSafetyOverlay` 与 LiveTradingControl 分离。
4.  Overlay 只能收紧权限。
5.  Overlay 不能绕过 readiness。
6.  Overlay 不能绕过 eligibility。
7.  Overlay 不能把 DISABLED 变 ENABLED。
8.  `NONE/ENTRY_BLOCK/EXECUTION_HALT/ACCOUNT_QUARANTINE` 完成。
9.  Effective permission 使用交集语义。
10. Most restrictive wins。
11. permission 按 action 计算。
12. OPEN 与 CLOSE 可得到不同权限。
13. read/recover/reconcile 与 trade mutation 分离。
14. permission result 有 structured reason。
15. permission snapshot 不可替代 final preflight。
16. Kill Switch 不自动 liquidation。
17. Kill Switch 不伪造 cancel。
18. Kill Switch 不伪造 Fill。
19. Kill Switch 不关闭 monitoring。
20. Kill Switch 不关闭 reconciliation。
21. Kill Switch 不关闭 recovery。
22. Kill Switch 不删除 pending ExecutionRequest。
23. restrictive transition 可立即执行。
24. restrictive transition 不依赖 Binance。
25. restrictive transition 不依赖 AI。
26. restrictive transition DB commit 后才返回成功。
27. worker side effect 前读取最新 permission。
28. kill-vs-submit race 安全。
29. 已可能发送的 Order 不被 Kill Switch 伪造成 rejected。
30. control revision 单调。
31. stale permissive command 被拒绝。
32. stale restrictive command 不降低限制。
33. Kill Switch command 幂等。
34. Incident domain 完成。
35. Incident 有 stable incidentKey。
36. active incident dedup。
37. CLOSED 后新 episode 新建 incident。
38. Incident status 完成。
39. ACKNOWLEDGED 不等于 resolved。
40. RESOLVED 不等于 re-armed。
41. incident latching 默认开启。
42. 自动 trip 不自动 resume。
43. Re-Arm 独立于 Kill Switch。
44. Re-Arm 不是直接 set NONE。
45. Re-Arm 检查 readiness。
46. Re-Arm 检查 unresolved orders。
47. Re-Arm 检查 account consistency。
48. Re-Arm 检查 execution channel。
49. Re-Arm 检查 market where required。
50. Re-Arm 检查 Champion/live configuration。
51. Re-Arm 检查 active incidents。
52. Re-Arm 检查 maintenance。
53. Re-Arm 可部分恢复。
54. 无强制一步恢复 NORMAL。
55. permissive transition 需要 operator identity。
56. permissive transition 需要 reason。
57. permissive transition 需要 expected revision。
58. permissive transition 使用 fresh evidence。
59. Re-Arm TOCTOU 被防护。
60. automatic safety trip 使用 typed policy。
61. 不用 message string 判断安全状态。
62. market not ready 至少阻止 new entry。
63. degraded market exit 沿用 05C/10B。
64. private stream disconnect 阻止 new entry。
65. private stream disconnect 触发 reconnect/reconcile。
66. severe private gap 可 halt/quarantine。
67. reconciliation in progress 阻止 new entry。
68. reconciliation inconsistent → quarantine。
69. managed asset shortfall → quarantine。
70. external unknown activity → quarantine。
71. UNKNOWN BUY 阻止重复扩大 exposure。
72. UNKNOWN SELL 阻止重复 exit。
73. auth failure → quarantine。
74. permission failure → quarantine。
75. unsafe time skew 触发限制。
76. rate limit exhaustion 优先保护 recovery/exit。
77. private event lag 触发限制。
78. portfolio invariant violation 触发限制。
79. execution DB write failure fail closed。
80. DB unavailable 时有 process-local fail-safe gate。
81. process-local gate 只能收紧。
82. DB 恢复不自动 resume。
83. control read failure fail closed。
84. fact intake 与 fail-closed 分离。
85. Maintenance 与 Incident 分离。
86. Maintenance 使用同一 permission engine。
87. Maintenance start durable。
88. Maintenance end 不自动 resume。
89. Maintenance + Incident most restrictive wins。
90. LiveOperationsState 完成。
91. EffectiveMode 只是 projection。
92. 不重复维护冲突 authoritative mode。
93. RestrictionCause 模型完成。
94. overlay 从 active causes 聚合。
95. clear 一个 cause 不清其他 cause。
96. manual kill 有独立 cause。
97. incident 有独立 cause。
98. maintenance 有独立 cause。
99. active causes durable。
100. restart 后重新加载 causes。
101. restart 不默认 NONE。
102. startup guard 默认 block mutation。
103. startup recovery 在 release guard 前完成。
104. startup reconciliation 在 release guard 前完成。
105. startup channel/readiness 在 release guard 前评估。
106. startup 不自动启用真实下单。
107. startup guard release 不覆盖 durable restriction。
108. Emergency Managed Cancellation 独立于 Kill Switch。
109. emergency cancel 只针对 QSP-managed orders。
110. V1 不 blind exchange-wide cancel-all。
111. cancellation plan immutable。
112. cancellation plan 有 planHash。
113. cancellation plan 有 TTL。
114. execution 前重新验证 plan Orders。
115. emergency cancel 需要显式确认。
116. emergency cancel 不创建 SELL。
117. emergency cancel 复用 10C cancellation。
118. cancel/fill race 正确。
119. UNKNOWN Order 先 recover。
120. quarantine 下 cancel 仍需 trustworthy identity。
121. V1 无 liquidation command。
122. operator command 集合完成。
123. SetLiveTradingControl 完成。
124. restrictive Set 可快速执行。
125. permissive Set 走 validator。
126. validator 检查双 Live flags。
127. validator 检查 environment。
128. validator 检查 account binding。
129. validator 检查 Champion。
130. validator 检查 market。
131. validator 检查 private channel。
132. validator 检查 reconciliation。
133. validator 检查 managed asset coverage。
134. validator 检查 UNKNOWN orders。
135. validator 检查 incidents。
136. validator 检查 maintenance。
137. validator 检查 time skew。
138. validator 检查 exchange permissions。
139. validator 检查 symbol rules。
140. readiness 自动恢复不会把 DISABLED 自动变 ENABLED。
141. DISABLED→EXIT_ONLY 可独立验证。
142. action-specific re-arm 完成。
143. manual mutation reason required。
144. actor 从 auth context 获取。
145. request body 不能伪造 actor。
146. VIEWER 只读。
147. LIVE_OPERATOR 可收紧。
148. LIVE_OPERATOR 不能绕过 re-arm。
149. LIVE_ADMIN 仍不能绕过 deterministic checks。
150. 后端 enforce role。
151. LiveOperationAuditRecord 完成。
152. audit append-only。
153. audit 与 control mutation 原子一致。
154. audit 不替代 domain state。
155. audit 不要求存储敏感 PII。
156. structured reason codes 完成。
157. reason codes 可供 UI/tests 使用。
158. control events after commit。
159. event consumers 幂等。
160. query API 是 source of truth。
161. permission policy 集中。
162. 不散落 boolean explosion。
163. Market safety 通过 Public API/contract。
164. Account safety 通过 10B contract。
165. Execution safety 通过 10C contract。
166. Portfolio invariants 可参与 trip。
167. Strategy safety 不调用 Runtime。
168. Champion missing 阻止新 OPEN。
169. existing Position 仍保留 originating version。
170. Champion promotion 不清 halt。
171. Champion rollback 不清 halt。
172. AI 不能 trigger exchange mutation。
173. AI 不能 clear Kill Switch。
174. AI 不能 re-arm。
175. AI 不能 enable Live。
176. AI 不能 confirm emergency cancellation。
177. AI incident summary 仅 advisory。
178. 10D 不擅自引入 PnL auto-kill。
179. Operational Safety 与 market-risk engine 分离。
180. incident resolution 有 evidence。
181. resolve 不自动 re-arm。
182. active cause clear 与 re-arm 分离。
183. flapping 可检测。
184. operational timestamps 使用 Instant/UTC。
185. persistence tables 完成。
186. active incident key 有约束。
187. restriction cause 有约束。
188. maintenance persistence 完成。
189. cancellation plan persistence 完成。
190. audit persistence 完成。
191. formal operational records 不 hard delete。
192. control transaction 不跨 exchange network。
193. re-arm 使用短事务。
194. re-arm 有 revision validation。
195. emergency cancel 不用一个大 DB transaction 包 network。
196. partial cancel failure 不阻塞其他 orders。
197. cancel summary 不清 restriction。
198. Public API 完成。
199. Public API 不暴露 Binance DTO。
200. Public API 不暴露 credentials。
201. mutation request 支持 requestId idempotency。
202. duplicate request 返回已有结果。
203. Operations Console 完成。
204. top-level mode banner 完成。
205. UI 不因 config flag 单独显示 NORMAL。
206. control card 完成。
207. readiness card 完成。
208. incident panel 完成。
209. kill switch UX 分级。
210. emergency restriction 不被复杂审批拖死。
211. re-arm UX 与 kill 分离。
212. re-arm UI 展示 failed prerequisites。
213. 无 Resume Anyway。
214. emergency cancel plan review 完成。
215. cancel race warning 完成。
216. 无 Sell All 按钮。
217. audit view 完成。
218. SSE 完成。
219. SSE 不是 source of truth。
220. metrics 完成。
221. metrics 无高基数 IDs。
222. alerts 完成。
223. alert 不直接改变 permission。
224. structured logs 完成。
225. logs 不含 secrets。
226. Most Restrictive Wins Test 通过。
227. Overlay Cannot Grant Test 通过。
228. EXIT_ONLY Test 通过。
229. EXECUTION_HALT Test 通过。
230. QUARANTINE Test 通过。
231. Kill Switch Immediate Test 通过。
232. No Binance Call During Kill Test 通过。
233. Worker Race Before Submit Test 通过。
234. Worker Already Sent Test 通过。
235. Control Revision Test 通过。
236. Stale Re-Arm Test 通过。
237. Stale Restrictive Command Test 通过。
238. Restrictive Idempotency Test 通过。
239. Incident Dedup Test 通过。
240. Incident New Episode Test 通过。
241. Acknowledge Test 通过。
242. Resolve Test 通过。
243. Latching Test 通过。
244. Partial Re-Arm Test 通过。
245. Re-Arm Requires Readiness Test 通过。
246. Re-Arm UNKNOWN BUY Test 通过。
247. Re-Arm UNKNOWN SELL Test 通过。
248. Re-Arm Reconciliation Test 通过。
249. Re-Arm TOCTOU Test 通过。
250. Cause Aggregation Test 通过。
251. Clear Strong Cause Test 通过。
252. Maintenance + Incident Test 通过。
253. Restart Loads Causes Test 通过。
254. Startup Guard Test 通过。
255. Startup Recovery Before Release Test 通过。
256. No Auto Enable Restart Test 通过。
257. DB Control Read Failure Test 通过。
258. Process Emergency Gate Test 通过。
259. Process Gate Cannot Re-enable Test 通过。
260. Market Stale Trip Test 通过。
261. Market Stale Safe Exit Test 通过。
262. Private Stream Disconnect Test 通过。
263. Severe Private Gap Test 通过。
264. Reconciliation In Progress Test 通过。
265. Reconciliation Inconsistent Test 通过。
266. Managed Asset Shortfall Test 通过。
267. External Unknown Activity Test 通过。
268. UNKNOWN BUY Test 通过。
269. UNKNOWN SELL Test 通过。
270. Auth Failure Test 通过。
271. Permission Failure Test 通过。
272. Time Skew Test 通过。
273. Rate Limit Test 通过。
274. Private Event Lag Test 通过。
275. Portfolio Invariant Test 通过。
276. DB Write Failure Test 通过。
277. Maintenance Start Test 通过。
278. Maintenance End Test 通过。
279. Maintenance Reason Required Test 通过。
280. Operator Reason Required Test 通过。
281. Actor From Auth Context Test 通过。
282. VIEWER Test 通过。
283. LIVE_OPERATOR Restrict Test 通过。
284. LIVE_OPERATOR Cannot Re-enable Test 通过。
285. LIVE_ADMIN Re-Arm Test 通过。
286. Audit Append-Only Test 通过。
287. Audit Atomicity Test 通过。
288. Events After Commit Test 通过。
289. Duplicate Event Consumer Test 通过。
290. Emergency Cancellation Managed Only Test 通过。
291. Plan Hash Test 通过。
292. Plan Expiry Test 通过。
293. Plan Changed Test 通过。
294. UNKNOWN Not Blind Cancelled Test 通过。
295. Emergency Cancel Fill Race Test 通过。
296. Partial Cancel Failure Test 通过。
297. Cancel Success Does Not Re-Arm Test 通过。
298. No Sell-All API Test 通过。
299. Champion Promotion Does Not Clear Halt Test 通过。
300. Champion Rollback Does Not Clear Halt Test 通过。
301. AI Cannot Re-Arm Test 通过。
302. AI Cannot Confirm Cancel Test 通过。
303. No PnL Auto-Kill Test 通过。
304. Permission Action-Specific Test 通过。
305. Final Preflight Re-evaluates Test 通过。
306. Redis Loss Test 通过。
307. PostgreSQL Restart Test 通过。
308. Concurrent Kill Switch Test 通过。
309. Concurrent Re-Arm and Trip Test 通过。
310. Concurrent Cause Clear Test 通过。
311. Incident Flapping Test 通过。
312. Metrics No High Cardinality Test 通过。
313. ArchUnit/Spring Modulith boundary tests 通过。
314. PostgreSQL Testcontainers tests 通过。
315. restrictive path bounded-resource test 通过。
316. startup guard 默认 true。
317. incident latching 默认 true。
318. Live Trading 默认 false。
319. Live Execution 默认 false。
320. configuration change 不清 durable incident。
321. production migrations 缺失时 Live hard blocked。
322. `mvn test` 通过。
323. `mvn verify` 通过。

------------------------------------------------------------------------

# 337. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Live Control:
- LiveTradingControl:
- control revision:
- enablement validator:
- restrictive transitions:
- permissive transitions:

Operational Safety:
- overlay:
- restriction causes:
- aggregation:
- process emergency gate:
- startup guard:

Permission Engine:
- actions:
- policy:
- final execution check:
- reason codes:

Kill Switch:
- BLOCK_ENTRIES:
- HALT_STRATEGY_EXECUTION:
- QUARANTINE_ACCOUNT:
- idempotency:
- race handling:

Incidents:
- model:
- categories:
- severity:
- dedup:
- latching:
- flapping:
- acknowledge:
- resolve:

Automatic Trips:
- market:
- account:
- reconciliation:
- UNKNOWN order:
- private stream:
- auth/permission:
- time skew:
- rate limit:
- database/invariants:

Re-Arm:
- validation:
- revision guard:
- partial re-arm:
- TOCTOU protection:

Maintenance:
- ...

Emergency Managed Cancellation:
- plan:
- hash:
- TTL:
- managed-order scope:
- confirmation:
- per-order results:
- Fill race:

Authorization:
- VIEWER:
- LIVE_OPERATOR:
- LIVE_ADMIN:

Audit:
- ...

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

Deferred:
- automatic liquidation
- portfolio market-risk limits
- PnL/drawdown auto-kill
- exchange-wide blind cancel-all
- break-glass truth override
- automatic credential rotation
- multi-account operations
- multi-exchange operations
- enterprise four-eyes approval
- external paging-provider integration

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 338. Final Constraint

QSP Live Operations 必须始终遵循：

``` text
restriction
can be fast

permission restoration
must be evidence-based
```

因此：

``` text
problem detected
→ create/update incident
→ activate restriction cause
→ effective permission becomes more restrictive
→ stop unsafe new side effects
→ continue fact intake/recovery/reconciliation
→ diagnose
→ resolve factual problem
→ validate current evidence
→ explicit re-arm
→ only then restore permission
```

绝不：

``` text
network recovered
→ automatically enable Live
```

绝不：

``` text
WebSocket reconnected
→ automatically clear halt
```

绝不：

``` text
reconciliation finished
→ automatically set ENABLED
```

绝不：

``` text
Kill Switch
→ mark existing Orders cancelled
```

绝不：

``` text
Kill Switch
→ mark Positions closed
```

绝不：

``` text
Kill Switch
→ sell everything
```

绝不：

``` text
Incident RESOLVED
→ silently resume trading
```

绝不：

``` text
one incident cleared
→ erase another active restriction
```

必须始终成立：

``` text
LiveTradingControl
= operator/configured base authorization

OperationalRestrictionCause
= durable reason for temporary safety restriction

OperationalSafetyOverlay
= aggregation of active restriction causes

LiveReadiness
= current factual readiness

TradeEligibility
= per-intent business eligibility

Execution-Time Preflight
= final side-effect safety check

Kill Switch
= fast permission restriction

Re-Arm
= evidence-gated permission restoration

Reconciliation / Recovery
= continue even while trading is halted

Exchange Order / Fill
= never rewritten by operational convenience
```

只有当 QSP 能在真实资金运行中明确回答：

``` text
现在为什么不能 BUY？
现在为什么还能或不能 SELL？
是谁在什么时候触发了哪一级限制？
这个限制来自人工、自动 Incident 还是 Maintenance？
当前还有哪些 active restriction causes？
哪个 cause 是最严格的？
是否存在 UNKNOWN Order？
是否存在账户不一致？
是否已经完成 reconciliation？
Kill Switch 之后哪些 exchange Orders 仍然真实存在？
是否执行过 managed-order emergency cancellation？
每个 cancel 是否与 Fill 发生竞争？
为什么当前仍然不能 re-arm？
re-arm 使用了哪些最新证据？
当前 control revision 是什么？
重启后为什么没有自动恢复交易？
最终 exchange side effect 前是否再次检查了最新权限？
```

QSP 才具备真实资金系统所需要的最小 Live Operations 安全控制面。
