# QSP-12G System Configuration 与 Feature Flag Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Typed System Configuration / Runtime Configuration / Feature Flag Governance / Drift Control  
> **Primary Areas**: `common.config`, `infrastructure.config`, module-level public configuration contracts  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`

---

# 1. Objective

QSP 已经存在多类“配置”：

```text
Spring Boot properties
Environment variables
Docker Compose configuration
StrategyConfigSnapshot
Indicator parameters
SignalDefinition
ExitDefinition
LiveRiskPolicy
LiveTradingControl
OperationalSafetyOverlay
CredentialProfile / SecretRef
AI model settings
Research budgets
Observability thresholds
Retention policies
Deployment config bundles
```

如果这些概念没有明确边界，系统很容易出现：

```text
同一个 key 在多个地方生效
UI 改了配置但服务实际没热更新
Environment Variable 覆盖了数据库配置却没人知道
Feature Flag 被拿来当 Live 开关
Feature Flag 被拿来绕过 RiskPolicy
动态改配置导致正在运行的 Strategy 行为不可重放
配置改变后没有 snapshot/hash
重启后配置和部署时不一致
配置漂移无法解释
缺少关键配置时偷偷使用默认值
开发默认值进入生产
AI/Automation 可以修改生产开关
```

12G 正式建立：

```text
Configuration Catalog
→ typed ConfigDefinition
→ Config Source Resolution
→ ConfigSnapshot
→ Validation
→ ConfigFingerprint
→ Activation
→ Runtime Read Model
→ optional Dynamic Reload
→ Audit / Drift Detection
```

Feature Flag 走独立治理：

```text
FeatureFlagDefinition
→ FeatureFlagVersion
→ typed Scope
→ Validation
→ Human Approval if production-sensitive
→ Activation
→ deterministic Evaluation
→ Audit / Observability
→ Retirement
```

核心原则：

> **System Configuration 负责“系统如何运行”；Feature Flag 负责“某个可选能力是否暴露/启用”。它们都不能替代 StrategyVersion、RiskPolicy、LiveTradingControl、Kill Switch、Promotion Gate、Credential Secret 或 Production Acceptance。**

---

# 2. Fundamental Separation

必须永久成立：

```text
System Config
≠ Strategy Config

System Config
≠ RiskPolicy

System Config
≠ LiveTradingControl

System Config
≠ OperationalSafetyOverlay

System Config
≠ Credential Secret

System Config
≠ Promotion Approval

Feature Flag
≠ Live Enable

Feature Flag
≠ Kill Switch

Feature Flag
≠ Risk Limit

Feature Flag
≠ Strategy Promotion

Feature Flag
≠ Deployment Authorization

Feature Flag
≠ User Permission

Feature Flag
≠ Security Boundary

Feature Flag
≠ Research Experiment Parameter

Feature Flag
≠ Randomized Trading Experiment

Config Default
≠ Production Approval

Config Snapshot
≠ Config Definition

Config Change
≠ Deployment

Runtime Reload
≠ Restart

Runtime Reload
≠ Safe For Every Key

Environment Variable
≠ Source Of Truth For Every Config

SecretRef
≠ Secret Value
```

---

# 3. Core Invariants

必须永久成立：

```text
all governed runtime config keys
must be registered in ConfigCatalog

unknown production config key
must not silently alter behavior

production-sensitive config
must not be changed by AI_SESSION

production-sensitive config
must not be changed by AUTOMATION

feature flag
must never bypass LiveTradingControl

feature flag
must never bypass LiveRiskGuard

feature flag
must never bypass TradeEligibility

feature flag
must never bypass OperationalSafetyOverlay

feature flag
must never bypass ProductionSideEffectGuard

feature flag
must never approve Promotion

feature flag
must never activate RiskPolicy

feature flag
must never expose Secret value

dynamic config activation
must be atomic at snapshot revision boundary

running request/evaluation
must observe one coherent config revision

config value validation
must happen before activation

invalid config
must fail closed

missing required production config
must fail closed

unsafe dev defaults
must not silently become production values

config source precedence
must be deterministic and documented

effective config
must be observable without exposing secrets

config snapshot
must be hashable/canonical

config drift
must be detectable

StrategyRuntime deterministic path
must not fetch mutable config ad hoc mid-evaluation

Backtest replay
must use frozen config snapshots

Live Risk
must use Active RiskPolicy, not generic system config

live controls
must remain dedicated domain controls

PostgreSQL
= governed dynamic config metadata source of truth

environment / file config
= bootstrap and deployment-controlled sources

Redis
must not be config source of truth
```

---

# 4. Scope

本规格定义：

```text
ConfigCatalog
ConfigDefinition
ConfigKey
ConfigValueType
ConfigScope
ConfigCategory
ConfigSensitivity
ConfigMutability
ConfigReloadMode
ConfigSourceType
ConfigSourcePrecedence
ConfigValue
ConfigSnapshot
ConfigSnapshotRevision
ConfigFingerprint
ConfigValidation
ConfigChangeSet
ConfigChangeItem
ConfigActivation
ConfigRollback
ConfigDrift
ConfigReadModel
ConfigResolver
ConfigProvider
ConfigOverridePolicy
FeatureFlagDefinition
FeatureFlagVersion
FeatureFlagScope
FeatureFlagStatus
FeatureFlagEvaluation
FeatureFlagSnapshot
FeatureFlagChange
FeatureFlagRetirement
RBAC
Persistence
Frontend
Observability
Architecture Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
LaunchDarkly replacement
Unleash replacement
Consul config service
Spring Cloud Config
distributed config microservice
percentage rollout
randomized user targeting
A/B experimentation engine
multi-tenant config
arbitrary expression language
user-authored scripting
dynamic Java code loading
remote arbitrary property editing
secret-management backend
generic policy engine
service discovery
feature flag SDK ecosystem
```

---

# 6. Configuration Ownership

正式归属：

```text
common.config
├── contracts
├── typed definitions
├── value objects
└── validation primitives

infrastructure.config
├── providers
├── resolver
├── persistence adapters
├── Spring binding
├── runtime projection
└── drift detection
```

业务模块：

```text
market
strategy
trading
portfolio
research
ai
...
```

只通过：

```text
public typed configuration contracts
```

消费。

---

# 7. Do Not Create New Business Module

12G 不新增：

```text
config microservice
feature-flag service
```

仍保持 Modular Monolith。

---

# 8. Config Catalog

```text
ConfigCatalog
├── catalogVersion
├── definitions
├── categoryIndex
├── schemaVersion
└── catalogHash
```

---

# 9. Config Definition

```text
ConfigDefinition<T>
├── key
├── valueType
├── category
├── scope
├── sensitivity
├── mutability
├── reloadMode
├── required
├── defaultPolicy
├── validationRules
├── productionPolicy
├── description
├── ownerModule
├── introducedInVersion
├── deprecatedSince nullable
└── definitionHash
```

---

# 10. Config Key

格式：

```text
qsp.<area>.<name>
```

例如：

```text
qsp.market.binance.public-stream.enabled
qsp.market.default-interval
qsp.trading.execution.request-timeout
qsp.ai.research.enabled
qsp.observability.tracing.enabled
qsp.backup.enabled
```

---

# 11. Config Key Rules

必须：

```text
lowercase
dot-separated
stable
unique
```

禁止：

```text
spaces
free-form dynamic keys
user IDs in key
strategyVersion IDs in key
```

---

# 12. Config Value Types

正式：

```text
BOOLEAN
INTEGER
LONG
DECIMAL
STRING
DURATION
INSTANT
ENUM
STRING_LIST
STRING_SET
URI
PATH
```

---

# 13. BigDecimal

金融/比例相关系统 config：

```text
DECIMAL
```

使用：

```text
BigDecimal
```

不得 `double`。

---

# 14. Duration

Java：

```text
Duration
```

持久化 canonical ISO-8601。

---

# 15. URI

外部 endpoint：

```text
URI
```

并经过 12B SSRF/TLS policy。

---

# 16. Config Category

至少：

```text
BOOTSTRAP
MARKET
TRADING
RESEARCH
AI
OBSERVABILITY
SECURITY
BACKUP_DR
DATA_LIFECYCLE
FRONTEND
SYSTEM
```

---

# 17. Excluded Categories

以下不进入 generic config registry：

```text
STRATEGY_DEFINITION
RISK_POLICY
LIVE_CONTROL
PROMOTION
CREDENTIAL_SECRET
ORDER
POSITION
```

---

# 18. Config Scope

V1：

```text
GLOBAL
ENVIRONMENT
INSTALLATION
MODULE
SYMBOL
```

---

# 19. Scope Restrictions

不是所有 key 都允许所有 scope。

例如：

```text
qsp.market.default-interval
→ GLOBAL / ENVIRONMENT

qsp.market.symbol.enabled
→ SYMBOL

qsp.ai.research.enabled
→ ENVIRONMENT / INSTALLATION
```

---

# 20. No Principal Scope V1

Feature/config不针对：

```text
individual user
email
principalAccountId
```

避免复杂 targeting。

---

# 21. No Strategy Scope For System Config

Strategy-specific参数属于：

```text
StrategyVersion / StrategyConfigSnapshot
```

---

# 22. Config Sensitivity

```text
PUBLIC_INTERNAL
INTERNAL
SENSITIVE_REFERENCE
```

---

# 23. Secret Value Is Not Config

真正：

```text
password
API key
token
private key
```

由 12B SecretProvider。

Config只保存：

```text
SecretRef alias/profile reference
```

---

# 24. Config Mutability

```text
IMMUTABLE_AFTER_BOOT
RESTART_REQUIRED
DYNAMIC
DYNAMIC_RESTRICTIVE_ONLY
```

---

# 25. IMMUTABLE_AFTER_BOOT

例如：

```text
installation identity
database environment identity
core runtime mode
```

运行期间不可改。

---

# 26. RESTART_REQUIRED

可以变更配置 snapshot，

但：

```text
new value effective only after restart/deployment
```

---

# 27. DYNAMIC

允许安全原子热更新。

---

# 28. DYNAMIC_RESTRICTIVE_ONLY

运行时只允许：

```text
reduce capability
tighten operational resource usage
disable optional feature
```

若要放宽：

```text
restart / explicit higher-governance activation
```

---

# 29. Why Restrictive-Only

对安全相关技术 config：

```text
quickly disable
```

应该容易。

```text
re-enable
```

需要更强证据。

与 10D 哲学一致。

---

# 30. Config Reload Mode

```text
NONE
ATOMIC_SNAPSHOT
MODULE_REFRESH
PROCESS_RESTART
```

---

# 31. Dynamic Reload Default

只有 Definition 明确：

```text
reloadMode = ATOMIC_SNAPSHOT / MODULE_REFRESH
```

才允许热更新。

---

# 32. Unknown Dynamic Behavior

默认：

```text
PROCESS_RESTART
```

不要猜。

---

# 33. Config Source Type

V1：

```text
BUILT_IN_DEFAULT
APPLICATION_FILE
ENVIRONMENT_VARIABLE
COMMAND_LINE
DATABASE_GOVERNED
```

---

# 34. Source Precedence

默认建议：

```text
COMMAND_LINE
> ENVIRONMENT_VARIABLE
> APPLICATION_FILE
> DATABASE_GOVERNED
> BUILT_IN_DEFAULT
```

但必须理解：

`DATABASE_GOVERNED` 只对允许 dynamic/governed override 的 key 生效。

---

# 35. Why Not Database Highest Always

Bootstrap关键项：

```text
DB connection
environment identity
security bootstrap
```

在数据库读取前必须已经存在。

---

# 36. Per-Key Override Policy

每个 `ConfigDefinition` 必须声明：

```text
allowedSourceTypes
```

---

# 37. Example

```text
qsp.database.url
→ APPLICATION_FILE / ENVIRONMENT_VARIABLE
→ DATABASE_GOVERNED forbidden

qsp.observability.tracing.enabled
→ DATABASE_GOVERNED allowed

qsp.ai.research.enabled
→ DATABASE_GOVERNED allowed
```

---

# 38. Production Source Policy

生产可禁止：

```text
COMMAND_LINE overrides
```

除非 deployment plan 明确。

---

# 39. Config Source Precedence Is Deterministic

同一 key/scope：

```text
one winner
```

必须可解释。

---

# 40. Effective Value Explanation

系统必须能回答：

```text
key
effective value
source type
source ref
scope
revision
```

但敏感 reference 只显示 safe metadata。

---

# 41. Config Resolver

```java
public interface ConfigResolver {
    <T> ResolvedConfigValue<T> resolve(
        ConfigKey<T> key,
        ConfigResolutionContext context
    );
}
```

---

# 42. Resolution Context

```text
ConfigResolutionContext
├── environment
├── installationId
├── module nullable
├── symbol nullable
└── snapshotRevision
```

---

# 43. Resolved Config Value

```text
ResolvedConfigValue<T>
├── key
├── value
├── sourceType
├── sourceRef
├── scope
├── snapshotRevision
└── valueHash
```

---

# 44. No Direct `System.getenv()` In Business Modules

Architecture rule：

```text
business modules
must not call
System.getenv()
System.getProperty()
```

直接取生产语义配置。

---

# 45. Spring `@Value` Restrictions

业务 domain/application核心：

```text
do not scatter @Value
```

允许：

```text
infrastructure bootstrap/binding
```

然后转换成 typed config contracts。

---

# 46. `@ConfigurationProperties`

推荐用于：

```text
bootstrap config binding
```

---

# 47. Config Snapshot

```text
ConfigSnapshot
├── snapshotId
├── revision
├── environment
├── installationId
├── catalogVersion
├── effectiveValues
├── sourceRefs
├── createdAt
├── createdBy
└── snapshotHash
```

---

# 48. Snapshot Effective Values

不包含 Secret plaintext。

对于 Secret：

```text
SecretRef metadata only
```

---

# 49. Snapshot Revision

单调：

```text
long / sequence
```

同 installation：

```text
strictly increasing
```

---

# 50. Atomicity

一次 ConfigActivation：

```text
all changed keys
→ one new revision
```

---

# 51. No Half-Activated ChangeSet

---

# 52. Runtime Coherence

单个：

```text
Strategy evaluation
Trading eligibility
HTTP command
Research task
```

若依赖 dynamic config：

默认捕获：

```text
configRevision at start
```

并在本次 use case保持一致。

---

# 53. No Mid-Evaluation Mutable Reads

尤其：

```text
StrategyRuntime
```

不得 evaluation中多次从 mutable resolver取不同 revision。

---

# 54. Strategy Runtime Config

Strategy行为定义仍来自：

```text
StrategyVersion
StrategyConfigSnapshot
```

不是 global dynamic config。

---

# 55. Runtime Technical Config

例如：

```text
timeouts
feature exposure
monitoring
research queue size
```

可由 12G 管理。

---

# 56. Backtest

必须冻结：

```text
relevant System Config Snapshot Revision
```

若其影响模拟执行环境。

---

# 57. Replay Hash

Backtest reproducibility metadata可记录：

```text
systemConfigSnapshotHash
```

---

# 58. Config Fingerprint

12E 已定义 production config fingerprint。

12G 正式提供：

```text
ConfigFingerprintService
```

---

# 59. Fingerprint Input

只覆盖：

```text
registered behavior-relevant effective values
```

---

# 60. Fingerprint Exclusions

不含：

```text
Secret value
volatile timestamp
instance hostname
process ID
temporary cache state
```

---

# 61. Canonicalization

统一：

```text
key lexicographic order
typed canonical values
UTC timestamps
ISO-8601 durations
BigDecimal plain canonical form
```

---

# 62. Config Validation

```text
ConfigValidationResult
├── status
├── violations
├── warnings
├── catalogVersion
├── evaluatedAt
└── validationHash
```

---

# 63. Validation Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 64. Validation Rule Types

```text
REQUIRED
TYPE
RANGE
ENUM
FORMAT
URI_POLICY
PATH_POLICY
CROSS_FIELD
ENVIRONMENT_POLICY
SOURCE_POLICY
RELOAD_POLICY
SECURITY_POLICY
```

---

# 65. Cross-Field Validation

例如：

```text
connectTimeout < requestTimeout
```

或：

```text
feature A requires capability B
```

---

# 66. No Business Policy Duplication

Cross-field validator不得复制：

```text
RiskPolicy
TradeEligibility
Strategy semantics
```

---

# 67. Environment Validation

Production：

```text
DEV_STATIC auth forbidden
testnet endpoint forbidden for production profile
unsafe TLS forbidden
inline Secret forbidden
```

继续复用 12B/12E。

---

# 68. Config Default Policy

```text
ConfigDefaultPolicy
├── defaultValue nullable
├── defaultAllowedEnvironments
├── mustBeExplicitInProduction
└── hash
```

---

# 69. Production Must-Be-Explicit

某些 key：

```text
required=true
mustBeExplicitInProduction=true
```

如果只来自 built-in default：

```text
validation FAIL
```

---

# 70. Safe Defaults

安全 default应该倾向：

```text
disabled
restricted
lower capability
```

---

# 71. Examples

```text
qsp.live-trading.enabled=false
qsp.live.execution.enabled=false
qsp.ai.enabled=false
qsp.ai.research.enabled=false
```

---

# 72. But Live Flags Are Technical Gates

必须保持：

```text
technical flag true
≠ LiveTradingControl ENABLED
```

---

# 73. Config Change Set

```text
ConfigChangeSet
├── changeSetId
├── targetEnvironment
├── expectedCurrentRevision
├── expectedCurrentSnapshotHash
├── items
├── reason
├── status
├── createdByActorSnapshotId
├── approvedByActorSnapshotId nullable
├── createdAt
└── changeSetHash
```

---

# 74. Change Item

```text
ConfigChangeItem
├── key
├── scope
├── oldValueHash
├── newValue
├── sourceType
├── changeClass
└── itemHash
```

---

# 75. Config Change Class

```text
DYNAMIC_SAFE
DYNAMIC_RESTRICTIVE
RESTART_REQUIRED
PRODUCTION_SENSITIVE
FORBIDDEN_GENERIC_CHANGE
```

---

# 76. FORBIDDEN_GENERIC_CHANGE

例如试图改：

```text
RiskPolicy
LiveTradingControl
Promotion state
Credential secret
```

必须拒绝。

---

# 77. Config Change Status

```text
DRAFT
VALIDATING
AWAITING_APPROVAL
APPROVED
ACTIVATING
ACTIVE
FAILED
STALE
CANCELLED
```

---

# 78. Approval

生产：

```text
PRODUCTION_SENSITIVE
RESTART_REQUIRED
```

默认 HUMAN approval。

---

# 79. AI Boundary

AI 可：

```text
suggest config optimization
draft ConfigChangeSet
explain diff
```

不能：

```text
approve
activate production-sensitive config
override source policy
```

---

# 80. Automation Boundary

SYSTEM 可：

```text
activate pre-approved restrictive change
```

例如：

```text
disable optional research feature
```

不能：

```text
enable production capability
```

---

# 81. Config Activation

```text
ConfigActivation
├── activationId
├── changeSetId
├── previousRevision
├── newRevision
├── snapshotHash
├── status
├── activatedAt
├── actorSnapshotId
└── activationHash
```

---

# 82. Activation Transaction

PostgreSQL：

```text
lock current revision
verify expected revision/hash
validate all items
write new values
write snapshot metadata
increment revision
write audit
commit
```

---

# 83. Event After Commit

```text
ConfigSnapshotActivatedEvent
```

---

# 84. Listener

模块 listener：

```text
reads exact new snapshot revision
```

---

# 85. Listener Failure

不能回滚已提交 ConfigActivation。

应：

```text
mark module refresh failure
alert
possibly require restart
```

---

# 86. Dynamic Reload Failure

若新 config已 active但某 module不能应用：

```text
runtime config health = DEGRADED/FAILED
```

对安全关键功能：

```text
fail closed
```

---

# 87. No Silent Mixed Revision

每个 module必须公开：

```text
appliedConfigRevision
```

---

# 88. Config Convergence

```text
ConfigConvergenceStatus
├── targetRevision
├── moduleRevisions
├── status
└── observedAt
```

---

# 89. Convergence Status

```text
CONVERGED
PARTIAL
FAILED
UNKNOWN
```

---

# 90. Production Dynamic Activation Complete

只有：

```text
required modules CONVERGED
```

才可视为 activation成功。

---

# 91. Restrictive Change Exception

若：

```text
disable capability
```

部分 module failed to consume：

必须：

```text
treat as critical
```

因为限制未完整生效。

---

# 92. Config Rollback

```text
ConfigRollbackRequest
```

不是“编辑旧 snapshot”。

---

# 93. Rollback

生成：

```text
new revision
```

其 values与旧 snapshot一致。

---

# 94. No Revision Rewind

禁止：

```text
revision 18 → set current revision back to 16
```

应：

```text
revision 19 = semantic rollback to revision 16 values
```

---

# 95. Rollback Validation

仍需：

```text
current catalog/schema compatible
```

---

# 96. Feature Flag Definition

```text
FeatureFlagDefinition
├── flagKey
├── ownerModule
├── description
├── scopePolicy
├── productionSensitivity
├── defaultState
├── reloadMode
├── introducedInVersion
├── retirementTarget nullable
└── definitionHash
```

---

# 97. Flag Key

格式：

```text
qsp.feature.<area>.<name>
```

例如：

```text
qsp.feature.ai.research-ui
qsp.feature.shadow.dashboard
qsp.feature.experimental.indicator-preview
```

---

# 98. Forbidden Flag Names

禁止：

```text
qsp.feature.live-trading-enabled
qsp.feature.bypass-risk
qsp.feature.disable-kill-switch
qsp.feature.auto-promote
qsp.feature.skip-reconciliation
```

---

# 99. Feature Flag Version

```text
FeatureFlagVersion
├── featureFlagVersionId
├── flagKey
├── version
├── status
├── state
├── scopes
├── reason
├── createdByActorSnapshotId
├── approvedByActorSnapshotId nullable
├── effectiveFrom
├── expiresAt nullable
└── versionHash
```

---

# 100. Feature Flag Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 101. Feature State

V1：

```text
OFF
ON
```

---

# 102. No Percentage Rollout V1

不实现：

```text
5%
20%
random user cohorts
```

---

# 103. Why

QSP 是：

```text
small operator-controlled quant platform
```

无需把生产交易行为变成随机 rollout。

---

# 104. No Random Evaluation

Flag Evaluation：

```text
pure deterministic
```

---

# 105. Feature Flag Scope

V1：

```text
GLOBAL
ENVIRONMENT
INSTALLATION
MODULE
```

---

# 106. No User Targeting

不允许：

```text
principal
email
role
IP
```

作为 flag target。

RBAC仍由 12A。

---

# 107. No Strategy Targeting

Strategy candidate实验属于：

```text
Experiment / Shadow / StrategyVersion
```

不使用 Feature Flag。

---

# 108. Feature Flag Default

Production unknown/missing flag：

```text
OFF
```

除非 definition明确 safe default ON。

---

# 109. Fail Closed

未注册 flag：

```text
OFF + alert/dev error
```

production不得：

```text
assume ON
```

---

# 110. Feature Flag Evaluation

```java
public interface FeatureFlagEvaluator {
    FeatureFlagEvaluation evaluate(
        FeatureFlagKey key,
        FeatureFlagContext context,
        ConfigSnapshotRevision revision
    );
}
```

---

# 111. Evaluation Result

```text
FeatureFlagEvaluation
├── flagKey
├── enabled
├── flagVersion
├── scope
├── configRevision
├── reasonCode
└── evaluationHash
```

---

# 112. Evaluation Reason

至少：

```text
FLAG_ACTIVE_ON
FLAG_ACTIVE_OFF
FLAG_DEFAULT_ON
FLAG_DEFAULT_OFF
FLAG_NOT_FOUND
FLAG_SCOPE_NOT_MATCHED
FLAG_EXPIRED
FLAG_RETIRED
```

---

# 113. Flag Expiry

临时 flag可设置：

```text
expiresAt
```

到期：

```text
OFF
```

并告警：

```text
FEATURE_FLAG_EXPIRED
```

---

# 114. Retirement

Feature Flag 应有：

```text
retirementTarget
```

避免永久堆积。

---

# 115. Stale Flag

超过 retirement target仍存在：

```text
warning
```

---

# 116. Flag Lifecycle

```text
introduce OFF
→ deploy code supporting both paths
→ optionally activate ON
→ verify
→ make new behavior normal
→ remove old path
→ retire flag
```

---

# 117. Flag Is Not Permanent Config

Feature flag用于：

```text
temporary capability rollout
optional UI/capability gating
safe experimental non-authoritative feature
```

长期稳定行为应：

```text
become normal ConfigDefinition or code behavior
```

---

# 118. Production Sensitive Flag

```text
FeatureFlagSensitivity
├── NON_SENSITIVE
├── OPERATIONAL
└── PRODUCTION_SENSITIVE
```

---

# 119. PRODUCTION_SENSITIVE

例如影响：

```text
exchange adapter routing
research resource isolation
operator capabilities
```

虽然不能绕业务 Gate，但仍需要：

```text
HUMAN approval
```

---

# 120. Feature Flag Cannot Expand Authorization

即使 flag ON：

```text
RBAC permission still required
```

---

# 121. Feature Flag Cannot Expand Live Authority

即使某个 execution implementation flag ON：

仍必须：

```text
technical gate
LiveTradingControl
ProductionSideEffectGuard
LiveReadiness
TradeEligibility
LiveRiskGuard
```

全部通过。

---

# 122. Feature Flag Cannot Change Champion

---

# 123. Feature Flag Cannot Change Existing Position Strategy

---

# 124. Feature Flag Cannot Mutate Historical Runs

---

# 125. Research Feature Flags

可以用于：

```text
new Research UI
new optional report
new offline analyzer
new candidate visualization
```

不能改变已冻结：

```text
Backtest semantics
historical result
```

---

# 126. Runtime Flag Snapshot

每个长运行 ResearchRun可冻结：

```text
FeatureFlagSnapshotHash
```

如其功能确实影响运行。

---

# 127. Feature Flag Snapshot

```text
FeatureFlagSnapshot
├── configRevision
├── activeFlagVersions
├── evaluatedStates
└── snapshotHash
```

---

# 128. Audit

必须记录：

```text
CONFIG_CHANGESET_CREATED
CONFIG_CHANGESET_APPROVED
CONFIG_ACTIVATED
CONFIG_ACTIVATION_FAILED
CONFIG_ROLLBACK_REQUESTED
CONFIG_ROLLBACK_ACTIVATED
CONFIG_DRIFT_DETECTED

FEATURE_FLAG_VERSION_CREATED
FEATURE_FLAG_ACTIVATED
FEATURE_FLAG_DEACTIVATED
FEATURE_FLAG_RETIRED
FEATURE_FLAG_EXPIRED
```

---

# 129. RBAC Permissions

向 12A 增加：

```text
CONFIG_READ
CONFIG_CHANGE_CREATE
CONFIG_CHANGE_APPROVE
CONFIG_ACTIVATE
CONFIG_ROLLBACK

FEATURE_FLAG_READ
FEATURE_FLAG_CREATE
FEATURE_FLAG_APPROVE
FEATURE_FLAG_ACTIVATE
FEATURE_FLAG_RETIRE
```

---

# 130. Human-Only

生产至少：

```text
CONFIG_CHANGE_APPROVE
CONFIG_ACTIVATE for PRODUCTION_SENSITIVE
CONFIG_ROLLBACK
FEATURE_FLAG_APPROVE for PRODUCTION_SENSITIVE
FEATURE_FLAG_ACTIVATE for PRODUCTION_SENSITIVE
```

必须 HUMAN。

---

# 131. SYSTEM Worker

允许：

```text
apply approved ConfigActivation
expire flag
disable expired flag
refresh projection
detect drift
```

不能：

```text
approve
enable production-sensitive flag
relax restrictive-only config
```

---

# 132. AI Boundary

AI可以：

```text
suggest
draft change
explain impact
compare snapshots
```

AI不能：

```text
approve
activate
rollback
retire production flag
override policy
```

---

# 133. Config Drift

12E定义 Drift。

12G正式提供：

```text
ConfigDriftDetector
```

比较：

```text
expected governed snapshot
bootstrap/environment observed config
runtime module applied revision
deployment ConfigBundle fingerprint
```

---

# 134. Drift Types

```text
SOURCE_DRIFT
VALUE_DRIFT
REVISION_DRIFT
MODULE_CONVERGENCE_DRIFT
UNREGISTERED_KEY
MISSING_REQUIRED_KEY
```

---

# 135. Drift Severity

```text
INFO
WARNING
HIGH
CRITICAL
```

由 key policy决定。

---

# 136. Drift Is Not Auto-Corrected

默认：

```text
detect
alert
governed correction
```

---

# 137. Restrictive Drift

如果 drift导致：

```text
safety control unexpectedly relaxed
```

立即：

```text
fail closed / operational restriction
```

---

# 138. Example

期望：

```text
qsp.live.execution.enabled=false
```

观察到：

```text
true
```

即使 persisted LiveControl=DISABLED：

仍是：

```text
critical technical drift
```

需告警。

---

# 139. Runtime Config Health

```text
ConfigHealth
├── catalogStatus
├── validationStatus
├── currentRevision
├── snapshotHash
├── convergenceStatus
├── driftCount
├── criticalDriftCount
├── observedAt
└── healthHash
```

---

# 140. Health Status

```text
HEALTHY
DEGRADED
UNHEALTHY
UNKNOWN
```

---

# 141. Config Health ≠ Live Readiness

但 critical config failure：

```text
may feed LiveReadiness/10D restriction
```

通过正式 public contract。

---

# 142. No Generic Config Event Side Effects

例如：

```text
ConfigSnapshotActivatedEvent
```

不能直接：

```text
place order
promote strategy
enable Live
```

---

# 143. Public Config API

建议：

```text
GetConfigCatalogQuery
GetEffectiveConfigQuery
GetConfigSnapshotQuery
CompareConfigSnapshotsQuery
GetConfigHealthQuery

CreateConfigChangeSetCommand
ValidateConfigChangeSetCommand
ApproveConfigChangeSetCommand
ActivateConfigChangeSetCommand
RollbackConfigSnapshotCommand

ListFeatureFlagsQuery
GetFeatureFlagQuery
CreateFeatureFlagVersionCommand
ValidateFeatureFlagVersionCommand
ApproveFeatureFlagVersionCommand
ActivateFeatureFlagVersionCommand
RetireFeatureFlagCommand
```

---

# 144. No Generic Raw Property Write

永久禁止：

```text
PUT /api/config/{any-key}
```

直接写任意 key。

必须先：

```text
registered key
ChangeSet
validation
approval
activation
```

---

# 145. No Arbitrary YAML Upload To Runtime

生产不支持：

```text
upload application.yml
→ apply
```

---

# 146. Bootstrap File Changes

走 12E：

```text
ConfigBundle / ChangeRequest / Deployment
```

---

# 147. Dynamic DB-Governed Changes

走 12G：

```text
ConfigChangeSet
```

---

# 148. Restart-Required Changes

12G创建 approved config snapshot，

然后：

```text
12E Deployment/Restart
```

使其生效。

---

# 149. No Hidden Restart

Runtime API不能：

```text
change RESTART_REQUIRED key
→ silently restart process
```

---

# 150. Persistence

建议：

```text
config_catalog_version
config_definition_metadata
config_value
config_snapshot
config_snapshot_item
config_change_set
config_change_item
config_activation
config_module_revision
config_drift
config_audit

feature_flag_definition
feature_flag_version
feature_flag_activation
feature_flag_audit
```

---

# 151. Definition Source

Config definitions首选：

```text
code-first typed registry
```

数据库存：

```text
metadata snapshot/version
```

用于审计/UI。

---

# 152. Why Code-First

避免数据库新增：

```text
unknown key
unknown type
arbitrary behavior
```

---

# 153. Definition Hash

代码启动时：

```text
compute catalog hash
```

并和数据库 metadata对比。

---

# 154. Catalog Drift

代码 catalog与DB metadata不一致：

```text
validation / migration required
```

---

# 155. Deprecated Config

Definition 可：

```text
deprecatedSince
replacementKey nullable
```

---

# 156. Deprecated Key

仍可读取兼容期，

但：

```text
warn
```

---

# 157. Removed Key

若 production仍配置：

```text
UNREGISTERED_KEY drift
```

不能悄悄忽略。

---

# 158. Config Migration

若 key rename/type change：

必须：

```text
ConfigSchemaMigration
```

---

# 159. Config Schema Migration

```text
ConfigSchemaMigration
├── migrationId
├── fromCatalogVersion
├── toCatalogVersion
├── transformations
├── validation
└── migrationHash
```

---

# 160. No Arbitrary Script Migration

仅 typed transformations：

```text
RENAME_KEY
COPY_KEY
SET_DEFAULT_IF_ABSENT
ENUM_REMAP
TYPE_CONVERSION_SAFE
REMOVE_DEPRECATED
```

---

# 161. Unsafe Conversion

例如：

```text
STRING → DECIMAL
```

若 parsing失败：

```text
FAIL
```

不猜。

---

# 162. Feature Flag Persistence

一条 Active version：

```text
per flagKey + scope tuple
```

---

# 163. Scope Conflict

如果：

```text
GLOBAL ON
ENVIRONMENT OFF
```

必须按明确 specificity规则。

---

# 164. Scope Specificity

V1：

```text
INSTALLATION
> ENVIRONMENT
> MODULE
> GLOBAL
```

但 Module与Environment可能交叉。

更安全做法：

```text
FeatureFlagScopeKey
```

只允许一种 scope kind per active version。

---

# 165. Recommended V1 Simplification

每个 flag definition声明：

```text
allowedScopeKind = exactly one
```

避免 scope lattice复杂度。

---

# 166. Example

```text
qsp.feature.ai.research-ui
allowedScopeKind = ENVIRONMENT
```

---

# 167. Feature Flag Evaluation Cache

可缓存：

```text
in-memory
```

按：

```text
configRevision
```

失效。

---

# 168. No Redis Required

Redis不是 flag authority。

---

# 169. Expired Flag Cache

到期检查必须：

```text
QspClock
```

---

# 170. Flag Evaluation In Request

必须：

```text
constant-time/local
```

不能：

```text
network call per evaluation
```

---

# 171. Frontend

新增：

```text
System / Configuration
System / Config Changes
System / Config Snapshots
System / Feature Flags
System / Config Drift
```

---

# 172. Effective Config Page

展示：

```text
key
typed value
category
scope
effective source
mutability
reload mode
current revision
description
```

---

# 173. Sensitive Reference Display

只显示：

```text
SecretRef alias
CredentialProfileId/name
```

不显示 value。

---

# 174. Config Diff

展示：

```text
old
new
source
reload requirement
risk class
validation result
```

---

# 175. Restart Required Banner

明显显示：

```text
Approved but not effective until Deployment Restart
```

---

# 176. Config Convergence View

展示：

```text
target revision
module applied revision
status
last apply error
```

---

# 177. Feature Flag Page

展示：

```text
flag
description
owner
state
version
scope
sensitivity
effective from
expiry
retirement target
```

---

# 178. No Flag Named “Bypass”

UI validation也拒绝危险命名模式。

---

# 179. Feature Flag Warning

页面固定提示：

```text
Feature flags do not grant authorization and do not bypass Live/Risk/Safety gates.
```

---

# 180. No Combined Buttons

禁止：

```text
Enable Feature + Enable Live
```

---

# 181. Frontend Cannot Invent Keys

Change form：

```text
select from ConfigCatalog
```

---

# 182. Typed Editors

根据 valueType：

```text
boolean toggle
duration input
enum select
decimal input
URI input
```

---

# 183. Validation Before Submit

前端可做基础 validation，

但：

```text
backend is authority
```

---

# 184. SSE

可推送：

```text
ConfigSnapshotUpdated
ConfigConvergenceUpdated
ConfigDriftDetected
FeatureFlagUpdated
```

---

# 185. Observability Metrics

建议：

```text
qsp_config_changes_total{result,class}
qsp_config_activation_total{result}
qsp_config_current_revision
qsp_config_convergence_status{module,status}
qsp_config_drift_total{type,severity}

qsp_feature_flag_changes_total{result,sensitivity}
qsp_feature_flags_active{state}
qsp_feature_flag_evaluation_total{result}
qsp_feature_flag_expired_total
```

---

# 186. No Config Key Metric Label

避免：

```text
high cardinality
sensitive config names
```

---

# 187. Logs

记录 safe metadata：

```text
changeSetId
revision
catalogVersion
changeClass
result
actorType
```

不记录：

```text
Secret value
full sensitive URI credentials
```

---

# 188. Alerts

至少：

```text
CONFIG_VALIDATION_FAILED
CONFIG_CONVERGENCE_FAILED
CONFIG_CRITICAL_DRIFT
CONFIG_REQUIRED_KEY_MISSING
CONFIG_UNREGISTERED_KEY
FEATURE_FLAG_EXPIRED
FEATURE_FLAG_STALE
FEATURE_FLAG_ACTIVATION_FAILED
```

---

# 189. Incident Integration

Critical：

```text
Config drift
Convergence failure
Missing required config
```

可创建 12D Incident。

---

# 190. Restriction Integration

若 safety-critical config drift：

```text
request 10D restrictive overlay
```

只 reduce-only。

---

# 191. No Auto Release

Config恢复后：

```text
alert may RECOVER
```

但 latched 10D cause：

```text
Human re-arm
```

---

# 192. Production Acceptance Integration

10F 应检查：

```text
ConfigCatalog valid
current ConfigSnapshot hash
no critical drift
required keys explicit
module convergence CONVERGED
production-sensitive flags approved
no expired critical flag
feature flag catalog valid
```

---

# 193. Release Integration

12E ReleaseManifest应记录：

```text
ConfigCatalogVersion
expected ConfigSchemaVersion
required feature flag definitions
```

---

# 194. Deployment Integration

DeploymentPlan：

```text
expected ConfigSnapshotHash
expected CatalogVersion
```

---

# 195. Post Deployment

验证：

```text
observed runtime config revision
catalog version
config fingerprint
module convergence
```

---

# 196. Config Change During Deployment

生产：

```text
blocked
```

除非：

```text
same approved ChangeRequest
```

---

# 197. Feature Flag Change During Deployment

默认：

```text
blocked for PRODUCTION_SENSITIVE
```

---

# 198. Research Flag During Deployment

非敏感 flag可由 policy允许，

但推荐：

```text
freeze
```

保持部署可解释。

---

# 199. Audit Actor

复用：

```text
AuditActorSnapshot
```

---

# 200. Config History

永久可以回答：

```text
what was effective at time T?
```

---

# 201. Config Snapshot Lookup

支持：

```text
by revision
by time
by snapshot hash
```

---

# 202. No Historical Mutation

Snapshot immutable。

---

# 203. Historical Incident Evidence

12D Incident Snapshot可记录：

```text
configRevision
configSnapshotHash
activeFeatureFlagSnapshotHash
```

---

# 204. Research Provenance

Long-running research可记录：

```text
systemConfigSnapshotHash
featureFlagSnapshotHash
```

---

# 205. Trading Decision Evidence

默认不需要把所有 system config复制进每个 Decision。

但可以记录：

```text
runtimeConfigRevision
```

用于审计。

Strategy semantic仍由 StrategyVersion决定。

---

# 206. Decision Determinism

不允许 dynamic feature flag直接改变：

```text
BUY / SELL semantic
```

生产 Strategy Runtime。

---

# 207. If A Flag Changes Strategy Logic

这是禁止的设计。

必须：

```text
new StrategyVersion
```

---

# 208. If A Config Changes Fee Model

Backtest/Paper：

```text
must freeze Execution/Fee model snapshot
```

不能读 dynamic runtime config。

---

# 209. If Config Changes Trading Timeout

可以：

```text
technical behavior
```

但不得改变：

```text
economic intent
```

---

# 210. If Config Changes Retry Policy

必须遵守 10C：

```text
no unsafe automatic resubmit
```

Generic config不能开启违反既有 safety invariant 的 retry。

---

# 211. Invariant Guard

Config validation必须拒绝：

```text
order placement retry attempts > allowed V1 safety policy
```

如果当前 formal spec规定：

```text
automatic placement attempt = 1
```

则 generic config不得放宽。

---

# 212. Same For AI

Generic config不得打开：

```text
AI production tool access
```

因为 11A/11E明确禁止。

---

# 213. Same For Live

Generic config不得打开：

```text
bypass reconciliation
bypass risk
bypass account readiness
```

---

# 214. Config Policy Ceiling

定义：

```text
ConfigSafetyCeiling
```

---

# 215. Safety Ceiling

硬编码/typed invariant：

```text
maximum allowed capability
```

配置只能：

```text
within ceiling
```

不能通过 config扩大到被正式架构禁止的能力。

---

# 216. Examples

```text
AI tool policy ceiling
= NO_PRODUCTION_SIDE_EFFECT

Order auto submit retry ceiling
= 1 attempt in V1

Feature Flag authorization ceiling
= no permission expansion

Live technical flag ceiling
= still subject to dedicated Live control
```

---

# 217. Config Safety Ceiling Is Not Tunable

---

# 218. Architecture Tests

必须断言：

```text
StrategyRuntime does not query mutable generic config for Strategy semantics
Risk module Active policy is not sourced from generic ConfigCatalog
LiveTradingControl is not sourced from FeatureFlag
OperationalSafetyOverlay is not sourced from FeatureFlag
Promotion approval cannot be changed by ConfigChangeSet
SecretMaterial cannot be stored in config_value
business modules do not call System.getenv/System.getProperty for governed runtime behavior
FeatureFlagEvaluator has no trading execution side effect
ConfigSnapshotActivatedEvent has no LiveEnable listener
Config module cannot call ExecutionGateway
AI module cannot approve/activate production-sensitive config
Redis is not configuration source of truth
```

---

# 219. PostgreSQL Persistence Tests

覆盖：

```text
catalog metadata
value type persistence
snapshot revision
snapshot immutability
change set lifecycle
approval
activation atomicity
module convergence
rollback as new revision
drift
flag versioning
flag activation
flag expiry
audit
concurrency
restart
```

---

# 220. Concurrency Tests

必须：

```text
two ConfigChangeSets same expected revision
→ one wins
→ one STALE
```

---

# 221. Activation Idempotency

同 changeSet：

```text
at most one successful activation
```

---

# 222. Flag Activation Idempotency

同 version：

```text
at most one active transition
```

---

# 223. Feature Flag Version Immutability

ACTIVE后不能改。

---

# 224. Flag Rollback

不是编辑旧 version，

而：

```text
new version
```

恢复旧状态。

---

# 225. Expiry Job

使用：

```text
QspClock
```

扫描 bounded。

---

# 226. Expiry Semantics

`expiresAt <= now`：

```text
OFF
```

---

# 227. Startup

应用启动：

```text
load Catalog
bind bootstrap config
load governed DB snapshot
resolve effective config
validate
build ConfigHealth
```

---

# 228. Startup Failure

Production遇到：

```text
missing required
invalid type
catalog mismatch
critical drift
unsafe source
```

必须：

```text
fail startup or fail readiness closed
```

按 key policy。

---

# 229. Bootstrap Circularity

DB连接配置不能依赖：

```text
DATABASE_GOVERNED config
```

---

# 230. Config DB Unavailable At Startup

Bootstrap可启动到：

```text
NOT_READY
```

但不能：

```text
use stale unknown production config
→ Live
```

---

# 231. Local Snapshot Cache

可保留：

```text
last-known config snapshot
```

用于诊断。

不能作为生产 authoritative fallback重新启 Live，除非未来 formal policy。

---

# 232. Redis Cache

可缓存 projection，

但：

```text
PostgreSQL remains authoritative
```

---

# 233. Configuration Backup

12C PostgreSQL backup会包含：

```text
config metadata/snapshots
```

Secret值不包含。

---

# 234. Restore

12C恢复后：

```text
Config Snapshot restored
```

仍需：

```text
environment/bootstrap drift check
```

---

# 235. Post-Restore

如果 restore后的 config与当前 deployment/SecretRef/environment不兼容：

```text
DR verification fails
```

---

# 236. Retention

Config history / flag history属于：

```text
GOVERNANCE_RECORD
```

按 12F 长期保留。

---

# 237. Privacy

Config/Flag history不应包含：

```text
PII
```

---

# 238. Runbooks

Codex 必须生成：

```text
docs/runbooks/CONFIGURATION-CHANGE.md
docs/runbooks/CONFIG-DRIFT.md
docs/runbooks/FEATURE-FLAG-OPERATIONS.md
docs/runbooks/CONFIG-CONVERGENCE-FAILURE.md
```

---

# 239. CONFIGURATION-CHANGE Runbook

至少：

```text
select registered key
inspect type/scope/mutability
build ChangeSet
validate
approve
activate
verify revision
verify module convergence
observe alerts
rollback as new revision if needed
```

---

# 240. CONFIG-DRIFT Runbook

至少：

```text
identify expected snapshot
identify observed source
classify drift
check secrets remain hidden
check deployment/change history
do not auto-overwrite
apply governed correction
verify convergence
re-arm separately if safety restriction latched
```

---

# 241. FEATURE-FLAG-OPERATIONS Runbook

至少：

```text
create version
validate safe scope
approve if sensitive
activate
verify evaluation
monitor
expire/retire
remove stale code path
never use flag as authorization
```

---

# 242. CONFIG-CONVERGENCE-FAILURE Runbook

至少：

```text
identify target revision
find module lagging
inspect apply error
determine restrictive/non-restrictive impact
fail closed if safety-critical
restart if required
never fake applied revision
```

---

# 243. Frontend Acceptance

必须验证：

```text
unknown keys cannot be typed manually
typed editors work
Secret values never shown
restart-required banner shown
convergence visible
drift visible
feature sensitivity visible
expiry visible
retirement target visible
no combined Feature+Live button
```

---

# 244. Test Strategy

必须覆盖：

```text
catalog
definitions
types
source precedence
scope
bootstrap
snapshots
hashes
validation
defaults
change sets
approval
activation
atomic revision
module convergence
rollback
drift
feature flags
expiry
retirement
RBAC
AI boundary
Live/Risk/Promotion boundaries
frontend
observability
backup/restore
retention
concurrency
Testcontainers
architecture
```

---

# 245. Detailed Tests

至少：

```text
Unknown key rejected
Duplicate key rejected
Wrong type rejected
BigDecimal exact
Duration canonical
URI TLS policy
Path policy
Scope not allowed rejected
Secret plaintext rejected
System.getenv usage architecture scan
Business @Value scatter architecture scan

Source precedence deterministic
Per-key allowed source enforced
Production command-line override rejected when policy forbids
Built-in default rejected when must-be-explicit
Effective source explanation correct

Snapshot hash deterministic
Snapshot revision monotonic
Two-key activation atomic
No half activation
Concurrent expected revision conflict
Config rollback creates new revision
Historical snapshot immutable
Lookup by revision/time/hash

StrategyRuntime sees one revision
No mid-evaluation mutable read
Backtest freezes system config hash when relevant
Dynamic technical config does not alter StrategyVersion semantics

Validation cross-field
Environment validation
Production unsafe default fail
Config Safety Ceiling enforced
Unsafe order retry config rejected
AI production capability config rejected
Live bypass config rejected

Module convergence
Module failure visible
Restrictive change partial application critical
No fake applied revision
Restart-required key not dynamically applied

Feature flag OFF/ON
Unknown flag fails OFF
Flag scope
Flag expiry
Flag retirement
No percentage/random rollout
No principal targeting
No strategy targeting
No RBAC expansion
No Live bypass
No Risk bypass
No Promotion bypass
No historical result mutation

Config drift
Missing key drift
Unregistered key drift
Revision drift
Module convergence drift
Critical drift restriction integration
No auto-correct
Alert recovered does not auto re-arm

RBAC Human-only
AI draft allowed
AI approval denied
Automation approval denied
SYSTEM restrictive pre-approved action only

Frontend typed editors
Frontend no arbitrary key
Frontend no Secret
Frontend warning text
Frontend no combined Live button

Deployment ConfigBundle integration
Post-deployment config fingerprint check
Restore environment drift check
Config history retention
```

---

# 246. Observability Integration

12D 应新增/消费：

```text
ConfigHealth
ConfigConvergenceStatus
ConfigDrift
FeatureFlagExpiry
```

Critical drift可形成：

```text
CONFIGURATION Incident
```

若 12D IncidentType尚无 CONFIGURATION：

正式建议扩展：

```text
CONFIGURATION
```

---

# 247. Metrics Cardinality

禁止：

```text
configKey
changeSetId
snapshotHash
flagKey
```

作为 metrics tag，

除非 flag catalog极小且 policy明确；V1默认禁止。

---

# 248. Log Correlation

日志可安全包含：

```text
changeSetId
activationId
revision
```

因为日志可检索且不作为 metrics cardinality。

---

# 249. Persistence Integrity

Config activation和audit：

```text
same DB transaction
```

Feature activation和audit同理。

---

# 250. Event Publication

必须：

```text
after commit
```

---

# 251. Config Read Availability

高频业务读取应：

```text
local immutable snapshot
```

而不是每次 query PostgreSQL。

---

# 252. Snapshot Swap

动态激活：

```text
AtomicReference / immutable holder
```

或等价机制。

---

# 253. Thread Safety

所有读：

```text
lock-free or read-optimized
```

---

# 254. No Partially Mutable Map

避免：

```text
shared HashMap modified in place
```

---

# 255. Snapshot Memory

旧 revision可由 DB查询，

内存只需：

```text
current + maybe recent
```

---

# 256. Large Config Values

禁止放：

```text
large AI prompts
binary
dataset
certificate
```

Generic config不是 blob store。

---

# 257. Max Value Size

定义：

```text
bounded
```

例如由 policy设置。

---

# 258. String List Size

bounded。

---

# 259. URI List

如未来需要，

仍：

```text
bounded + validated
```

---

# 260. Config Documentation

每个 Definition必须有：

```text
description
owner
default semantics
production requirement
reload semantics
```

---

# 261. Catalog Export

可提供：

```text
safe JSON schema-like export
```

给 frontend/ops。

不包含：

```text
Secret value
```

---

# 262. CLI

建议：

```text
scripts/qsp-config
scripts/qsp-feature
```

支持：

```text
list
show
diff
validate
create-change
activate approved change
rollback
flag list/show
```

---

# 263. No CLI Arbitrary Key Write

同 API。

---

# 264. CLI Production Activation

必须：

```text
exact changeSetId
expected revision
approval
```

---

# 265. Completion Report

Codex 完成后输出：

```text
Implemented:
- ...

Config Catalog:
- keys:
- types:
- categories:
- scopes:
- sensitivity:
- mutability:
- reload modes:
- source policies:

Resolution:
- providers:
- precedence:
- effective source explanation:
- bootstrap:

Snapshots:
- revisions:
- canonicalization:
- hashes:
- atomic swap:
- read model:

Validation:
- type/range:
- cross-field:
- environment:
- source:
- safety ceilings:
- production defaults:

Change Sets:
- lifecycle:
- approval:
- activation:
- concurrency:
- rollback:

Convergence:
- module revisions:
- failure handling:
- restrictive changes:

Drift:
- types:
- severity:
- alerts:
- 10D integration:

Feature Flags:
- definitions:
- versions:
- scopes:
- OFF/ON:
- expiry:
- retirement:
- deterministic evaluation:
- no targeting/random rollout:

RBAC:
- permissions:
- Human-only:
- SYSTEM boundaries:
- AI boundaries:

Persistence:
- ...

Frontend:
- ...

Observability:
- ...

Deployment / DR:
- ConfigBundle:
- fingerprint:
- restore validation:

Runbooks:
- CONFIGURATION-CHANGE.md
- CONFIG-DRIFT.md
- FEATURE-FLAG-OPERATIONS.md
- CONFIG-CONVERGENCE-FAILURE.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- centralized config service
- Spring Cloud Config
- percentage rollout
- user targeting
- A/B experiment flags
- multi-tenant config
- arbitrary rule DSL
- remote code/config scripting
- feature flag SaaS integration

TODO:
- ...

Blockers:
- ...
```

---

# 266. Acceptance Criteria

完成后必须满足：

1. System Config ≠ Strategy Config。
2. System Config ≠ RiskPolicy。
3. System Config ≠ LiveTradingControl。
4. System Config ≠ OperationalSafetyOverlay。
5. System Config ≠ Credential Secret。
6. System Config ≠ Promotion Approval。
7. Feature Flag ≠ Live Enable。
8. Feature Flag ≠ Kill Switch。
9. Feature Flag ≠ Risk Limit。
10. Feature Flag ≠ Strategy Promotion。
11. Feature Flag ≠ Deployment Authorization。
12. Feature Flag ≠ RBAC。
13. Feature Flag ≠ Security Boundary。
14. Feature Flag ≠ Experiment Parameter。
15. Feature Flag ≠ randomized trading experiment。
16. Config Default ≠ Production Approval。
17. Config Change ≠ Deployment。
18. Runtime Reload ≠ Restart。
19. runtime reload并非所有key安全。
20. SecretRef ≠ Secret value。
21.所有 governed key注册在Catalog。
22. unknown key不能静默改变生产行为。
23. AI不能改production-sensitive config。
24. Automation不能approve production config。
25. Feature Flag不绕Live。
26.不绕Risk。
27.不绕TradeEligibility。
28.不绕SafetyOverlay。
29.不绕ProductionGuard。
30.不approve Promotion。
31.不activate RiskPolicy。
32.不暴露Secret。
33. dynamic activation atomic。
34. use case观察单一revision。
35. activation前validation。
36. invalid config fail closed。
37. missing required production config fail closed。
38. unsafe dev default不进production。
39. source precedence deterministic。
40. effective config可解释。
41. snapshot canonical/hashable。
42. drift可检测。
43. StrategyRuntime不ad-hoc读mutable config。
44. Backtest冻结相关snapshot。
45. Live Risk来自RiskPolicy。
46. Live control保持domain control。
47. PostgreSQL是dynamic config metadata authority。
48. Redis不是authority。
49. ConfigCatalog完成。
50. ConfigDefinition完成。
51. key rules完成。
52. value types完整。
53. BigDecimal精确。
54. Duration canonical。
55. URI security validation完成。
56. category完整。
57. strategy/risk/live/secret排除generic config。
58. scope完整。
59. no principal scope。
60. no strategy scope。
61. sensitivity完成。
62. Secret plaintext不存config。
63. mutability完整。
64. restrictive-only完成。
65. reload mode完整。
66. unknown reload默认restart。
67. source types完整。
68. source precedence完成。
69. per-key allowed sources完成。
70. bootstrap key禁止DB source。
71. effective source explanation完成。
72. ConfigResolver完成。
73. business module不直接System.getenv。
74.业务核心不散布@Value。
75. ConfigSnapshot完成。
76. snapshot无Secret。
77. revision monotonic。
78. activation单revision。
79.无half activation。
80. runtime coherence完成。
81. Strategy semantics仍由StrategyVersion。
82. Backtest记录相关system config hash。
83. ConfigFingerprintService完成。
84. canonicalization完成。
85. ConfigValidationResult完成。
86. validation rule types完整。
87. cross-field validation完成。
88.不复制Risk/Strategy policy。
89. production environment validation完成。
90. DefaultPolicy完成。
91. must-be-explicit完成。
92. safe defaults restrictive。
93. technical Live flag仍不等于Live Control。
94. ConfigChangeSet完成。
95. change item完成。
96. change classes完整。
97. forbidden generic change完成。
98. status完整。
99. production approval Human-only。
100. AI只能draft/suggest。
101. SYSTEM仅可pre-approved restrictive action。
102. ConfigActivation完成。
103. activation transaction完整。
104. after-commit event完成。
105. listener读取exact revision。
106. module apply failure可观测。
107. ConfigConvergenceStatus完成。
108. restrictive partial application critical。
109. ConfigRollback生成新revision。
110. no revision rewind。
111. rollback重新validation。
112. FeatureFlagDefinition完成。
113. safe flag naming完成。
114. forbidden dangerous names完成。
115. FeatureFlagVersion完成。
116. status完整。
117. V1 state只有OFF/ON。
118. no percentage rollout。
119. no random evaluation。
120. scope完整。
121. no user targeting。
122. no Strategy targeting。
123. missing flag fail OFF。
124. Flag evaluation deterministic。
125. reasons完整。
126. expiry完成。
127. retirement target完成。
128. stale flag warning完成。
129. proper flag lifecycle完成。
130. stable behavior不长期滥用flag。
131. sensitivity完成。
132. production-sensitive flag Human approval。
133. flag不能扩大RBAC。
134. flag不能扩大Live authority。
135. flag不能改Champion。
136. flag不能改existing Position strategy。
137. flag不能改historical run。
138. research flag只用于非权威能力。
139. FeatureFlagSnapshot完成。
140. audit actions完整。
141. RBAC permissions完成。
142. Human-only规则完成。
143. SYSTEM worker边界完成。
144. AI boundaries完成。
145. drift detector完成。
146. drift types完整。
147. drift severity完成。
148. no auto-correct。
149. restrictive drift fail closed。
150. ConfigHealth完成。
151. ConfigHealth不等于LiveReadiness。
152. generic config event无business side effect。
153. Public API完成。
154.无generic raw property write。
155.无arbitrary YAML upload。
156. bootstrap file change走12E。
157. dynamic DB change走12G。
158. restart-required config走12E restart。
159. runtime API不hidden restart。
160. persistence tables完成。
161. code-first registry完成。
162. catalog hash完成。
163. catalog drift检测完成。
164. deprecated key支持。
165. removed key不silent ignore。
166. ConfigSchemaMigration完成。
167.无arbitrary script migration。
168. unsafe type conversion失败。
169. one active flag version per scope。
170. V1 scope simplification完成。
171. flag evaluation cache按revision失效。
172. Redis非flag authority。
173. expiry用QspClock。
174. local evaluation无network。
175. frontend pages完成。
176. effective config page完成。
177. SecretRef安全显示。
178. diff展示完整。
179. restart banner完成。
180. convergence view完成。
181. feature flag page完成。
182. warning text完成。
183. no combined Feature+Live button。
184. frontend不能invent key。
185. typed editors完成。
186. backend authoritative validation。
187. SSE完成。
188. metrics完成。
189. metrics无configKey/flagKey高基数标签。
190. logs安全。
191. alerts完成。
192. Incident integration完成。
193. safety drift reduce-only restriction完成。
194. config恢复不auto re-arm。
195. 10F integration完成。
196. 12E ReleaseManifest integration完成。
197. Deployment expected snapshot integration完成。
198. post-deployment config verification完成。
199. deployment期间敏感config change阻断。
200. config history可按revision/time/hash查。
201. historical snapshot immutable。
202. Incident evidence记录config revision/hash。
203. Research provenance可记录config/flag snapshot。
204. Decision可记录runtime config revision。
205. dynamic flag不能改Strategy logic。
206. Strategy逻辑变更必须new StrategyVersion。
207. Backtest/Paper经济模型冻结。
208. timeout config不改economic intent。
209. unsafe retry config被Safety Ceiling拒绝。
210. generic config不能开AI production tool。
211. generic config不能bypass Live readiness。
212. ConfigSafetyCeiling完成。
213. safety ceiling不可配置。
214. architecture tests完成。
215. PostgreSQL tests完成。
216. concurrent ChangeSet one wins/one stale。
217. activation idempotent。
218. flag activation idempotent。
219. Active flag version immutable。
220. flag rollback用new version。
221. expiry job bounded。
222. startup config sequence完成。
223. unsafe startup fail closed。
224. bootstrap circularity避免。
225. DB unavailable不以未知stale config开Live。
226. last-known snapshot不作unauthorized fallback。
227. backup/restore integration完成。
228. retention/governance history完成。
229. runbooks全部生成。
230. frontend acceptance通过。
231. Testcontainers通过。
232. concurrency tests通过。
233. drift tests通过。
234. safety ceiling tests通过。
235. deployment integration tests通过。
236. restore integration tests通过。
237. `mvn test`通过。
238. `mvn verify`通过。

---

# 267. Final Constraint

QSP System Configuration 必须始终遵循：

```text
Typed ConfigDefinition
→ allowed Config Source
→ deterministic Resolution
→ validation
→ immutable ConfigSnapshot
→ canonical hash
→ governed ChangeSet
→ Human Approval when required
→ atomic Activation
→ module convergence
→ drift detection
→ audit
```

QSP Feature Flag 必须始终遵循：

```text
registered FeatureFlagDefinition
→ versioned OFF/ON state
→ bounded scope
→ validation
→ Human Approval when sensitive
→ deterministic evaluation
→ expiry / retirement
→ audit
```

绝不：

```text
Feature Flag ON
→ Enable Live
```

绝不：

```text
Feature Flag
→ bypass Risk
```

绝不：

```text
Feature Flag
→ bypass TradeEligibility
```

绝不：

```text
Feature Flag
→ bypass Kill Switch
```

绝不：

```text
Feature Flag
→ Promote Champion
```

绝不：

```text
Config Change
→ mutate Strategy semantics mid-run
```

绝不：

```text
Config Change
→ activate RiskPolicy
```

绝不：

```text
Config Change
→ write Secret plaintext
```

绝不：

```text
unknown key
→ silently accepted in production
```

绝不：

```text
missing required config
→ use unsafe built-in default
```

绝不：

```text
rollback config
→ rewind revision number
```

绝不：

```text
dynamic reload
→ partial mixed revision
```

绝不：

```text
AI
→ approve or activate production-sensitive config
```

绝不：

```text
Redis
→ configuration source of truth
```

必须始终成立：

```text
ConfigCatalog
= typed registry of allowed governed system settings

ConfigDefinition
= key/type/scope/source/mutability contract

ConfigSnapshot
= coherent immutable effective system configuration

ConfigRevision
= monotonic runtime configuration generation

ConfigChangeSet
= governed atomic configuration mutation

ConfigConvergence
= proof that required modules applied the intended revision

ConfigDrift
= observed divergence from approved configuration

FeatureFlag
= optional capability gate only

FeatureFlagEvaluation
= deterministic local decision, not authorization

ConfigSafetyCeiling
= non-configurable architectural upper bound

StrategyVersion
= strategy semantic authority

LiveRiskPolicy
= financial risk authority

LiveTradingControl
= production trading permission authority

OperationalSafetyOverlay
= operational restriction authority

SecretProvider
= secret material authority

PostgreSQL
= governed dynamic configuration metadata authority
```

只有当 QSP 能明确回答：

```text
这个 Config Key 是否注册？
它是什么类型？
属于哪个 module？
允许什么 scope？
来自哪个 source？
为什么这个 source赢得 precedence？
当前 runtime revision是多少？
这个请求实际看到哪个 revision？
这个 key 能否热更新？
还是必须 restart？
生产是否允许使用 built-in default？
这个 ChangeSet是谁创建、谁批准、改了哪些 typed values？
Activation是否原子？
每个 module是否都 CONVERGED 到同一 revision？
有没有 Config Drift？
某个 Feature Flag 为什么是 ON？
它的 version/scope/expiry是什么？
为什么 Flag ON仍然不能绕过 RBAC / Live / Risk / Safety？
这个配置是否触碰 ConfigSafetyCeiling？
StrategyRuntime为什么不会因为动态配置在同一根K线处理中改变语义？
重启/部署/恢复后，当前 ConfigSnapshot与 approved ConfigBundle是否一致？
```

QSP 才具备长期稳定运行所需要的可解释、可审计、可热更新但不会绕过生产安全边界的系统配置与 Feature Flag 治理能力。
