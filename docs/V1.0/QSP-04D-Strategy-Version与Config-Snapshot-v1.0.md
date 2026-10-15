# QSP-04D Strategy Version 与 Config Snapshot v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `strategy`  
> **Capability**: Strategy / StrategyVersion / Immutable Config Snapshot  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.strategy`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的：

```text
Strategy
StrategyVersion
StrategyConfigSnapshot
IndicatorRequirements
SignalDefinition
ExitDefinition
Version lifecycle
immutability
persistence
activation
audit identity
```

核心目标：

> 任何一次正式策略评估，都必须能够准确回答“当时到底运行的是哪一个策略版本、哪一份配置”。

不能出现：

```text
Strategy V1
```

昨天代表：

```text
EMA 9/21 + 1% profit
```

今天仍叫 V1，但已经被直接修改成：

```text
EMA 12/26 + 0.7% profit
```

这种不可审计行为。

---

# 2. Fundamental Model

核心关系：

```text
Strategy
    ↓ 1:N
StrategyVersion
    ↓
Immutable StrategyConfigSnapshot
```

其中：

```text
Strategy
```

是长期业务身份。

```text
StrategyVersion
```

是不可变策略定义版本。

```text
StrategyConfigSnapshot
```

是该版本执行时使用的不可变配置事实。

---

# 3. Scope

本规格包含：

```text
Strategy aggregate identity
StrategyVersion identity
version lifecycle
immutable definitions
indicator requirements
signal definition
exit definition
config snapshot
validation
hashing
code revision
status transitions
Champion reference
persistence
concurrency
query API
tests
```

---

# 4. Non-Goals

本规格不负责：

```text
Indicator formula implementation
Signal calculation implementation
StrategyDecision persistence details
Order execution
Backtest runner
Experiment search algorithm
AI mutation implementation
automatic Champion promotion
```

---

# 5. Strategy

建议：

```text
Strategy
├── strategyId
├── name
├── description
├── status
├── currentChampionVersionId
├── createdAt
└── updatedAt
```

Strategy 本身不保存某次具体 EMA 参数。

---

# 6. Strategy Identity

使用：

```text
UUID strategyId
```

`name` 用于人类识别，不作为数据库主键。

允许未来：

```text
BTC Ultra Short Research
ETH Momentum
Generic Trend Strategy
```

不要把 Strategy Domain 命名绑定 BTC。

---

# 7. Strategy Status

Strategy 顶层可简单使用：

```text
ACTIVE
DISABLED
ARCHIVED
```

这与 StrategyVersion 的：

```text
DRAFT
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

是两个不同维度。

---

# 8. StrategyVersion

建议：

```text
StrategyVersion
├── strategyVersionId
├── strategyId
├── version
├── status
├── definition
├── indicatorRequirements
├── signalDefinition
├── exitDefinition
├── configSnapshotId
├── codeRevision
├── createdBy
├── createdAt
└── immutable
```

---

# 9. Version Number

对人类展示可使用：

```text
1
2
3
```

或：

```text
v1
v2
v3
```

StrategyVersion 的业务版本号必须在同一 Strategy 内唯一。

数据库：

```text
UNIQUE(strategy_id, version)
```

---

# 10. Internal ID vs Version Number

必须区分：

```text
strategyVersionId = UUID
version = human-readable sequence
```

跨模块关联使用：

```text
strategyVersionId
```

而不是只存：

```text
"v3"
```

---

# 11. Immutability

一旦 StrategyVersion 进入可执行/可比较阶段，其核心定义不得原地修改。

至少以下字段不可变：

```text
indicatorRequirements
signalDefinition
exitDefinition
configSnapshot
codeRevision binding semantics
```

修改策略必须：

```text
create new StrategyVersion
```

---

# 12. Draft Editing

`DRAFT` 阶段可以允许编辑。

一旦：

```text
DRAFT → CANDIDATE
```

建议冻结核心 Definition。

之后如果需要修改：

```text
clone → new DRAFT version
```

不要把 CANDIDATE 改回内容不同的“同一个版本”。

---

# 13. Version Status

V1 支持：

```text
DRAFT
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

---

# 14. DRAFT

表示：

```text
under construction
not eligible for production evaluation
```

允许编辑。

---

# 15. CANDIDATE

表示：

```text
definition frozen
eligible for validation/backtest/experiment
not production Champion
```

---

# 16. SHADOW

表示：

```text
validated enough for shadow observation
no real order execution
```

它可以：

```text
same market
same runtime
independent state
independent virtual portfolio
```

---

# 17. CHAMPION

表示：

```text
currently approved production strategy version
```

但：

```text
CHAMPION != live trading enabled
```

Live 仍受：

```text
LIVE_TRADING_ENABLED
Market Readiness
Account Readiness
TradeEligibility
```

保护。

---

# 18. RETIRED

表示：

```text
historical immutable version
not selected for new active runs
```

历史：

```text
Decision
Backtest
Experiment
Trade
```

仍可引用。

禁止物理删除导致审计断链。

---

# 19. Allowed Transitions

V1 推荐：

```text
DRAFT → CANDIDATE
CANDIDATE → SHADOW
CANDIDATE → RETIRED
SHADOW → CHAMPION
SHADOW → RETIRED
CHAMPION → RETIRED
```

是否允许：

```text
CANDIDATE → CHAMPION
```

V1 默认不允许，要求先经过 Shadow。

---

# 20. No Automatic Promotion

V1：

```text
Promotion = manual approved action
```

AI、Backtest 或 Experiment 不能直接：

```text
set status = CHAMPION
```

---

# 21. Promotion Gate

未来正式 Promotion Gate 至少会参考：

```text
Backtest
Walk-Forward
Shadow
Risk/operational checks
manual approval
```

本规格只建立状态模型，不实现完整 Gate。

---

# 22. One Champion

同一个 Strategy 默认最多：

```text
one current CHAMPION
```

必须通过数据库/事务逻辑保证。

---

# 23. Champion Reference

Strategy 保存：

```text
currentChampionVersionId
```

用于快速查询。

Promotion transaction 必须原子：

```text
old Champion → RETIRED or demoted per policy
new version → CHAMPION
strategy.currentChampionVersionId → new version
```

V1 推荐旧 Champion：

```text
RETIRED
```

如果未来需要 rollback，可以创建明确 re-promotion workflow。

---

# 24. Strategy Definition

不要建立一个巨大的：

```text
Map<String,Object>
```

作为全部策略。

建议 StrategyVersion 组合：

```text
IndicatorRequirements
SignalDefinition
ExitDefinition
StrategyConfigSnapshot
```

各部分有明确验证。

---

# 25. IndicatorRequirements

来自 04B。

示例：

```text
trend.fast = EMA(period=9)
trend.slow = EMA(period=21)
momentum.rsi = RSI(period=14)
flow.takerBuy = TAKER_BUY_RATIO
```

必须随 StrategyVersion 冻结。

---

# 26. SignalDefinition

来自 04C。

至少：

```text
component definitions
weights
thresholds
edge policy reference/version
```

必须随 StrategyVersion 冻结。

---

# 27. ExitDefinition

描述策略退出规则：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

及参数。

示例：

```text
mode = SIGNAL_AND_PROFIT
minProfitRate = 0.01
```

但：

```text
0.01
```

只是配置，不是系统常量。

---

# 28. Exit Definition Extensibility

未来：

```text
STOP_LOSS
TIME_BASED
VOLATILITY_ADAPTIVE
AI_ASSISTED
```

应通过新增 Exit Policy/Definition 扩展。

不要修改 Position 基础模型。

---

# 29. StrategyConfigSnapshot

用于冻结运行配置。

建议：

```text
StrategyConfigSnapshot
├── configSnapshotId
├── strategyVersionId
├── schemaVersion
├── config
├── configHash
├── createdAt
└── createdBy
```

---

# 30. Config Snapshot vs Platform Config

必须区分。

Platform Config：

```text
DB URL
Redis URL
Binance endpoint
logging
Actuator
```

不属于 StrategyConfigSnapshot。

---

# 31. Runtime Trading Config

例如：

```text
LIVE_TRADING_ENABLED
max active positions
default order amount
symbol enabled
```

属于运行安全/Trading Config。

它们不一定是策略算法 Definition。

---

# 32. Strategy Config

例如：

```text
EMA periods
RSI period
Signal weights
Signal thresholds
minProfitRate
trailing activation
trailing drawdown
```

属于 StrategyVersion/ConfigSnapshot。

---

# 33. Why Snapshot

不能让 Runtime 每次从：

```text
application.yml
```

读取：

```text
minProfitRate
```

否则配置修改后历史 Decision 无法复现。

正确：

```text
StrategyVersion
→ immutable ConfigSnapshot
→ StrategyContext
```

---

# 34. Snapshot Granularity

V1 推荐：

```text
one immutable config snapshot per StrategyVersion
```

如果未来同一 StrategyVersion 允许运行时参数 override，则每个 Run 必须生成新的：

```text
RunConfigSnapshot
```

但 V1 不先增加复杂 override。

---

# 35. Canonical Serialization

Config Hash 依赖稳定 canonical representation。

要求：

```text
stable property ordering
stable decimal representation
explicit schema version
no transient fields
```

不要直接对任意 Java `toString()` 做 Hash。

---

# 36. Config Hash

建议：

```text
SHA-256
```

输入：

```text
canonical config JSON
```

输出：

```text
configHash
```

用于：

```text
audit
replay
duplicate detection
```

不是安全认证用途。

---

# 37. Definition Hash

StrategyVersion 还可以保存：

```text
definitionHash
```

覆盖：

```text
indicator requirements
signal definition
exit definition
strategy config
```

同样使用稳定 canonical serialization。

---

# 38. Code Revision

Strategy Definition 不等于 Runtime Code。

因此 StrategyVersion/Run 必须能够关联：

```text
codeRevision
```

例如：

```text
Git commit SHA
build revision
```

---

# 39. Code Revision Semantics

如果：

```text
same StrategyVersion
```

在不同 Runtime code revision 下运行，Replay 定义必须记录实际：

```text
runtimeCodeRevision
```

不要假设 StrategyVersion 单独足以完全定义算法实现。

---

# 40. CreatedBy

至少支持：

```text
HUMAN
SYSTEM
AI_RESEARCH
```

或更结构化：

```text
creatorType
creatorId
```

但 AI 生成版本仍只能进入：

```text
DRAFT/CANDIDATE
```

不能直接 Champion。

---

# 41. AI Candidate Safety

AI 可以未来：

```text
propose IndicatorRequirements
propose thresholds
propose exit config
```

系统创建：

```text
DRAFT
```

然后走：

```text
Backtest
Walk-Forward
Shadow
Promotion Gate
```

---

# 42. No Production Mutation

AI 不允许：

```text
UPDATE champion definition
UPDATE production config in place
```

它只能创建新的候选版本。

---

# 43. Validation Pipeline

StrategyVersion 从 DRAFT 进入 CANDIDATE 前执行：

```text
structural validation
indicator validation
signal validation
exit validation
config validation
calculator availability validation
hash generation
freeze
```

任一失败：

```text
remain DRAFT
```

---

# 44. Indicator Validation

至少：

```text
IndicatorType supported
parameters valid
aliases unique
required calculators registered
```

---

# 45. Signal Validation

至少：

```text
referenced indicator aliases exist
weights valid
component scores compatible
thresholds valid
edge policy supported
```

---

# 46. Exit Validation

至少：

```text
exit mode supported
profit rates valid
trailing thresholds valid
required parameters present
```

具体金融规则在 05F 补充。

---

# 47. Cross-Definition Validation

例如：

```text
Signal component references "trend.fast"
```

但 IndicatorRequirements 没有该 alias：

```text
reject candidate
```

不能运行时才发现。

---

# 48. Strategy Version Factory

建议：

```text
StrategyVersionFactory
```

负责：

```text
create Draft
clone from existing
freeze candidate
```

不要在 Controller 拼装不可变领域对象。

---

# 49. Clone Workflow

研究新版本：

```text
Champion V3
→ clone to Draft V4
→ edit V4
→ validate
→ Candidate V4
```

V3 完全不变。

---

# 50. Persistence Tables

建议：

```text
strategy
strategy_version
strategy_config_snapshot
```

复杂 Definition 可以：

```text
JSONB
```

但核心查询字段应结构化。

---

# 51. strategy Table

建议字段：

```text
id UUID PK
name
description
status
current_champion_version_id nullable
created_at
updated_at
```

---

# 52. strategy_version Table

建议：

```text
id UUID PK
strategy_id UUID NOT NULL
version_number
status
definition_json
definition_hash
config_snapshot_id
code_revision
creator_type
creator_id nullable
created_at
frozen_at nullable
retired_at nullable
```

---

# 53. strategy_config_snapshot Table

建议：

```text
id UUID PK
strategy_version_id UUID NOT NULL
schema_version
config_json
config_hash
created_at
creator_type
creator_id nullable
```

---

# 54. JSONB Use

适合 JSONB：

```text
indicatorRequirements
signalDefinition
exitDefinition
strategy config
```

原因：

```text
definition extensible
mostly loaded as immutable whole
not high-frequency relational joins
```

---

# 55. JSONB Does Not Mean Untyped Domain

数据库可以 JSONB。

Java Domain 必须：

```text
typed
validated
```

不要：

```java
Map<String, Object> definition;
```

贯穿 Runtime。

---

# 56. Schema Version

JSONB 必须带：

```text
schemaVersion
```

未来 Definition 结构变化时：

```text
reader/migration
```

有明确依据。

---

# 57. Foreign Keys

建议：

```text
strategy_version.strategy_id
→ strategy.id
```

Config Snapshot：

```text
strategy_config_snapshot.strategy_version_id
→ strategy_version.id
```

历史对象不做 Cascade Delete。

---

# 58. Delete Policy

正式 StrategyVersion：

```text
never hard delete
```

特别是已经：

```text
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

的版本。

DRAFT 如果从未运行过，可以未来设计删除。

V1 可统一不提供 delete API。

---

# 59. Uniqueness

至少：

```text
UNIQUE(strategy_id, version_number)
UNIQUE(definition_hash) within appropriate strategy scope if useful
UNIQUE(config_hash) not mandatory
```

不要因为两个 Strategy 恰好配置一样就禁止创建。

---

# 60. Champion Concurrency

两个管理员同时 Promote：

```text
V4
V5
```

不能形成两个 Champion。

Promotion 必须：

```text
transactional
```

并锁定：

```text
Strategy row
```

或使用等价并发控制。

---

# 61. Optimistic Versioning

Strategy mutable metadata 可增加：

```text
row_version
```

用于 optimistic locking。

StrategyVersion frozen content 不依赖频繁更新。

---

# 62. Status Transition Service

建议：

```text
StrategyLifecycleService
```

负责：

```text
validate transition
freeze
promote
retire
```

不要让 Controller：

```text
repository.updateStatus(...)
```

任意跳状态。

---

# 63. Public Commands

Application API 可以有：

```text
CreateStrategyCommand
CreateDraftVersionCommand
UpdateDraftVersionCommand
FreezeCandidateCommand
PromoteToShadowCommand
PromoteToChampionCommand
RetireStrategyVersionCommand
```

不要一个万能：

```text
UpdateStrategyCommand(Map everything)
```

---

# 64. Public Queries

至少：

```text
get Strategy
list StrategyVersions
get StrategyVersion
get current Champion
get ConfigSnapshot
```

返回 API DTO/View，不泄漏 jOOQ Record。

---

# 65. Strategy Runtime Resolution

正式 Evaluation：

```text
resolve StrategyVersion
→ verify immutable/frozen
→ resolve ConfigSnapshot
→ build StrategyContext
→ Runtime
```

Runtime 不查询数据库。

---

# 66. Champion Resolution

Live 模式默认从：

```text
Strategy.currentChampionVersionId
```

解析。

但一次 Evaluation 开始后必须固定：

```text
strategyVersionId
```

即使随后发生 Promotion，该次 Evaluation 仍属于旧 Version。

---

# 67. Promotion Boundary

如果在：

```text
12:45 evaluation
```

期间 Promote 新 Champion：

必须有明确边界。

推荐：

```text
each new Closed Kline evaluation resolves Champion at evaluation start
```

已开始 Evaluation 不切换版本。

---

# 68. Signal State on New Version

新 StrategyVersion：

```text
must have independent Signal State
```

不能继承旧 Version 的：

```text
previousSignalState
```

除非未来有明确 migration policy。

因此首次新版本 observation：

```text
baseline
edge = NONE
```

---

# 69. Position Ownership Across Version Promotion

已有 Position 必须保留其：

```text
entry strategyVersionId
```

不能 Promotion 后把旧 Position 改成新版本。

---

# 70. Position Exit Version Policy

V1 推荐：

```text
Position continues to be managed by its originating StrategyVersion exit definition
```

这样历史语义稳定。

如果未来希望 Champion 接管旧仓位，需要单独 Position Migration Policy。

不要隐式切换。

---

# 71. Why This Matters

例如：

```text
V1 minProfitRate = 1%
V2 minProfitRate = 0.5%
```

Promotion V2 后，V1 已持有 Position 如果突然按 0.5% 卖出，会改变原策略行为。

必须显式定义，而不是偶然发生。

---

# 72. Config Snapshot in Decision

后续每个 StrategyDecision 至少关联：

```text
strategyVersionId
configSnapshotId
```

这样 UI/Research 可以回答：

```text
为什么当时没有卖？
```

例如因为当时：

```text
minProfitRate = 1%
```

---

# 73. Config Snapshot in Backtest

Backtest Run 必须冻结：

```text
StrategyVersion
ConfigSnapshot
Runtime Code Revision
Dataset Revision
Execution Model
```

不能运行一半修改配置。

---

# 74. Experiment Candidate

Experiment 不直接修改 StrategyVersion。

推荐：

```text
Baseline StrategyVersion
+
candidate parameter override
→ Candidate Definition Snapshot
→ evaluation
```

验证成功后再生成正式新的 StrategyVersion。

具体 07 系列定义。

---

# 75. Version Comparison

API/Research 后续应可以比较：

```text
V3 vs V4
```

至少能看到：

```text
Indicator requirement diff
Signal definition diff
Exit definition diff
Config diff
code revision
```

V1 Persistence 必须保留足够信息支持。

---

# 76. Audit Event

生命周期变化建议发布：

```text
StrategyVersionCreatedEvent
StrategyVersionFrozenEvent
StrategyVersionPromotedEvent
StrategyVersionRetiredEvent
```

供：

```text
Research
Audit
UI projection
```

不要发布 Order Event。

---

# 77. Event Payload

至少：

```text
strategyId
strategyVersionId
fromStatus
toStatus
occurredAt
actor
correlationId
```

Definition 大 JSON 不必全部塞 Event。

消费者需要时通过 Public API 查询。

---

# 78. Time

生命周期 Processing Time 使用：

```text
QspClock
```

例如：

```text
createdAt
frozenAt
retiredAt
```

不要在 Domain 直接 `Instant.now()`。

---

# 79. Security

Strategy Promotion 是高影响操作。

V1 即使还没有完整 RBAC，也必须：

```text
server-side command
audit actor
explicit endpoint
```

不能让前端仅修改一个 JSON status 字段完成 Champion 切换。

---

# 80. Live Trading Independence

再次强调：

```text
Champion
```

只代表策略选择。

真实 Live 下单还要求：

```text
LIVE_TRADING_ENABLED = true
```

及其他安全检查。

---

# 81. Default Live Safety

项目默认：

```text
LIVE_TRADING_ENABLED=false
```

创建 Champion 不应自动开启 Live Trading。

---

# 82. No Secrets

StrategyConfigSnapshot 不保存：

```text
Binance API Key
Binance Secret
DB password
AI API Key
```

Secret 属于安全配置。

---

# 83. Validation Errors

使用结构化：

```text
StrategyValidationError
├── path
├── code
└── message
```

例如：

```text
indicatorRequirements[2].parameters.period
INVALID_PERIOD
period must be > 0
```

---

# 84. Validation Result

Candidate freeze 时返回全部合理可发现错误，而不是只返回第一个。

这样研究配置修改更高效。

---

# 85. Hash Tests

必须测试：

```text
same semantic definition
→ same canonical hash

changed parameter
→ different hash
```

JSON property order 不应改变 Hash。

---

# 86. Immutability Tests

CANDIDATE 后：

```text
update indicator requirement
update threshold
update exit config
```

必须失败。

---

# 87. Lifecycle Tests

覆盖：

```text
DRAFT → CANDIDATE
CANDIDATE → SHADOW
SHADOW → CHAMPION
CHAMPION → RETIRED
```

以及非法：

```text
DRAFT → CHAMPION
RETIRED → DRAFT
```

---

# 88. Promotion Concurrency Test

两个并发 Promotion：

```text
V4
V5
```

最终：

```text
exactly one current Champion
```

不能出现 Strategy reference 与 version status 不一致。

---

# 89. Version Isolation Test

V1/V2：

```text
different indicator requirements
different signal thresholds
different exit config
```

分别构建 Context。

断言：

```text
no config cross-contamination
```

---

# 90. New Version Signal Baseline Test

V1 当前 Signal：

```text
GREEN
```

创建 V2 并进入 Shadow。

V2 第一次 Signal：

```text
GREEN
```

必须：

```text
edge = NONE
```

不能继承 V1 previous RED/GREEN。

---

# 91. Position Version Test

V1 创建 Position。

V2 成为 Champion。

断言：

```text
Position.strategyVersionId remains V1
```

并可继续解析 V1 的 ExitDefinition。

---

# 92. Persistence Integration Tests

使用 PostgreSQL Testcontainers：

```text
Flyway
jOOQ
create Strategy
create Draft
freeze Candidate
JSONB round-trip
hash round-trip
status transition
Champion transaction
immutability
```

禁止用 H2 替代核心 PostgreSQL 行为。

---

# 93. Observability

建议：

```text
qsp.strategy.version.created
qsp.strategy.version.frozen
qsp.strategy.version.promoted
qsp.strategy.version.retired
qsp.strategy.version.validation_failed
```

不要把 StrategyVersion UUID 作为默认 metric tag。

---

# 94. Structured Logging

生命周期变化 INFO：

```text
strategyId
strategyVersionId
version
fromStatus
toStatus
actor
definitionHash
configHash
correlationId
```

不要打印 Secret。

---

# 95. Implementation Tasks

## Task 1 — Implement Strategy Aggregate

定义：

```text
Strategy
StrategyStatus
```

## Task 2 — Implement StrategyVersion

定义：

```text
StrategyVersion
StrategyVersionStatus
```

并建立冻结规则。

## Task 3 — Integrate Definitions

组合：

```text
IndicatorRequirements
SignalDefinition
ExitDefinition
```

## Task 4 — Implement Config Snapshot

包括：

```text
schemaVersion
canonical serialization
SHA-256 hash
immutability
```

## Task 5 — Implement Validation

覆盖：

```text
indicator
signal
exit
cross-reference
calculator availability
```

## Task 6 — Implement Lifecycle Service

支持合法：

```text
Draft
Candidate
Shadow
Champion
Retired
```

转换。

## Task 7 — Implement Persistence

Flyway + jOOQ：

```text
strategy
strategy_version
strategy_config_snapshot
```

## Task 8 — Implement Champion Transaction

保证同 Strategy 只有一个 current Champion。

## Task 9 — Implement Public Commands/Queries

禁止通用万能 update。

## Task 10 — Add Tests

覆盖：

```text
immutability
hash
validation
lifecycle
concurrency
version isolation
position/version semantics
```

---

# 96. Acceptance Criteria

完成本规格后必须满足：

1. Strategy 与 StrategyVersion 分离。
2. StrategyVersion 使用独立 UUID。
3. 同 Strategy version number 唯一。
4. DRAFT 可以编辑。
5. CANDIDATE 后核心 Definition 冻结。
6. 修改冻结版本必须创建新版本。
7. 支持 DRAFT/CANDIDATE/SHADOW/CHAMPION/RETIRED。
8. 非法生命周期转换被拒绝。
9. V1 不允许 AI 自动 Promote Champion。
10. V1 Promotion 是显式人工批准动作。
11. 同 Strategy 最多一个 Champion。
12. Champion Promotion 事务化。
13. Strategy 保存 currentChampionVersionId。
14. Champion 不等于 Live Trading Enabled。
15. IndicatorRequirements 随版本冻结。
16. SignalDefinition 随版本冻结。
17. ExitDefinition 随版本冻结。
18. minProfitRate 等不是代码常量。
19. StrategyConfigSnapshot 不可变。
20. Platform Config 与 Strategy Config 分离。
21. Secret 不进入 StrategyConfigSnapshot。
22. Config 使用稳定 canonical serialization。
23. Config Hash 稳定。
24. Definition Hash 稳定。
25. JSON property order 不影响 canonical hash。
26. Java Domain 不使用裸 Map 作为全部 Strategy Definition。
27. JSONB 带 schemaVersion。
28. Candidate activation 前执行完整 Validation。
29. Signal 引用不存在 Indicator alias 时拒绝。
30. Unsupported Indicator Calculator 时拒绝 Candidate。
31. Validation Error 结构化。
32. Strategy Runtime 不直接查询 Strategy DB。
33. Evaluation 开始时固定 StrategyVersion。
34. Promotion 不改变已开始 Evaluation 的版本。
35. 新 StrategyVersion Signal State 独立。
36. 新版本首次状态默认 Edge NONE。
37. 已有 Position 保留 entry strategyVersionId。
38. Promotion 不隐式迁移旧 Position。
39. V1 Position 默认继续按 originating StrategyVersion 管理退出。
40. Decision 可关联 strategyVersionId/configSnapshotId。
41. Backtest 可冻结相同 Version/Snapshot。
42. 正式版本不 hard delete。
43. PostgreSQL Testcontainers 测试通过。
44. Champion 并发 Promotion Test 通过。
45. Immutability Test 通过。
46. Hash Determinism Test 通过。
47. Version Isolation Test 通过。
48. Spring Modulith Architecture Test 继续通过。
49. `mvn test` / `mvn verify` 通过。

---

# 97. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Strategy model:
- ...

StrategyVersion lifecycle:
- ...

Config snapshot:
- ...

Definition/config hashing:
- ...

Validation:
- ...

Persistence:
- ...

Champion transaction:
- ...

Version isolation:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-04E:
- StrategyDecision persistence
- Decision event
- Reason Code audit chain

Deferred to QSP-05:
- Position / TradingIntent / Eligibility / Execution / PnL

Deferred to later validation phases:
- Backtest Promotion evidence
- Walk-Forward
- Shadow Promotion Gate
- AI candidate generation

TODO:
- ...

Blockers:
- ...
```

---

# 98. Final Constraint

QSP 必须能够在未来任何时间回答：

```text
这笔 Decision 使用哪个 Strategy？
哪个 StrategyVersion？
哪个 ConfigSnapshot？
哪些 IndicatorRequirements？
哪个 SignalDefinition？
哪个 ExitDefinition？
哪个 Runtime Code Revision？
```

因此禁止：

```text
修改 application.yml
→ 生产策略行为悄悄改变

UPDATE champion config
→ 历史版本定义被覆盖

AI modifies current production strategy
→ no new version
```

正确演化方式永远是：

```text
Existing Version
→ Clone
→ New Draft
→ Validate
→ Candidate
→ Backtest / Walk-Forward
→ Shadow
→ Promotion Gate
→ Champion
```

策略研究可以不断变化，但已经发生过的策略事实必须保持不可变、可解释、可重放。
