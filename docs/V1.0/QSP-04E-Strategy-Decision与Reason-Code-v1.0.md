# QSP-04E Strategy Decision 与 Reason Code v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `strategy`  
> **Capability**: Strategy Evaluation / Decision / Reason / Evidence / Audit  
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
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`

---

# 1. Objective

本文件定义 QSP Strategy 层最终产出的可审计决策模型：

```text
StrategyEvaluation
StrategyDecision
DecisionType
ReasonCode
DecisionEvidence
Decision persistence
Decision events
Idempotency
Audit chain
Query API
```

目标是让系统对任何一次策略判断都能回答：

```text
什么时候评估？
基于哪根 Closed Kline？
哪个 StrategyVersion？
哪份 ConfigSnapshot？
当时 Signal 是什么？
为什么 BUY？
为什么 SELL？
为什么 HOLD？
为什么 SKIP？
为什么没有动作？
目标是哪个 Position？
```

---

# 2. Core Chain

正式链路：

```text
MarketSnapshot
→ IndicatorSnapshot
→ SignalSnapshot
→ StrategyContext
→ StrategyRuntime
→ StrategyEvaluationResult
→ StrategyDecision(s)
→ durable audit
→ StrategyDecisionCreatedEvent
→ Trading
```

StrategyDecision 是：

```text
策略层事实
```

不是：

```text
订单
成交
```

---

# 3. Scope

本规格包含：

```text
evaluation identity
decision identity
decision types
reason codes
structured evidence
multi-position decisions
decision persistence
transaction semantics
event publication
idempotency
query model
audit linkage
observability
tests
```

---

# 4. Non-Goals

本规格不负责：

```text
TradingIntent implementation
TradeEligibility
capital reservation
Order
Fill
exchange execution
actual PnL settlement
```

这些进入 QSP-05 系列。

---

# 5. StrategyEvaluation

一次正式 Runtime 调用对应：

```text
StrategyEvaluation
```

建议字段：

```text
evaluationId
evaluationKey
strategyVersionId
configSnapshotId
symbol
interval
asOfKlineOpenTime
executionMode
runId nullable
runtimeCodeRevision
status
startedAt
completedAt
createdAt
```

---

# 6. Evaluation Key

稳定业务幂等键：

```text
strategyVersionId
+ symbol
+ interval
+ asOfKlineOpenTime
+ executionMode
+ runScope
```

其中：

```text
runScope
```

在 Backtest / Experiment / Shadow 等模式中区分独立运行。

---

# 7. Evaluation ID

使用：

```text
UUID evaluationId
```

用于审计引用。

但重复防护依赖：

```text
evaluationKey
```

而不是 UUID。

---

# 8. Evaluation Status

建议：

```text
STARTED
COMPLETED
SKIPPED
FAILED
```

如果 Runtime 返回全部 SKIP，可将 Evaluation 标记：

```text
SKIPPED
```

具体 Decision 仍保存原因。

---

# 9. StrategyEvaluationResult

04A 已确定一次 Evaluation 可以返回多个 Decision。

模型：

```text
StrategyEvaluationResult
├── evaluationKey
├── decisions[]
└── metadata
```

例如：

```text
BUY candidate
Position A HOLD
Position B SELL
```

可以同时存在。

---

# 10. StrategyDecision

建议：

```text
StrategyDecision
├── decisionId
├── evaluationId
├── decisionType
├── targetPositionId nullable
├── primaryReasonCode
├── reasonCodes
├── evidence
├── strategyVersionId
├── configSnapshotId
├── signalSnapshotId/reference
├── asOfKlineOpenTime
├── executionMode
└── createdAt
```

Runtime 纯结果可不生成 `decisionId`，由 Application 持久化时分配。

---

# 11. DecisionType

固定语义：

```text
BUY
SELL
HOLD
SKIP
NO_ACTION
```

不要增加：

```text
BUY_NOW
STRONG_BUY
MAYBE_SELL
```

市场强弱应通过：

```text
Signal
Score
Evidence
Reason
```

表达。

---

# 12. BUY

表示：

> Strategy Runtime 认为存在一个新的开仓动作候选。

不表示：

```text
capital reserved
order created
exchange accepted
position opened
```

---

# 13. SELL

表示：

> Strategy Runtime 认为一个明确的 QSP Position 存在退出动作候选。

必须：

```text
targetPositionId != null
```

---

# 14. HOLD

表示：

> Runtime 已明确评估某个已有 Position，并决定继续持有。

通常：

```text
targetPositionId != null
```

---

# 15. SKIP

表示：

> 本次策略判断因必要前置条件不足或运行状态不允许而未完成正常策略评估。

例如：

```text
INDICATOR_NOT_READY
MARKET_DATA_NOT_READY
STRATEGY_DISABLED
INVALID_CONTEXT
```

---

# 16. NO_ACTION

表示：

> 输入正常、策略正常完成评估，但当前没有需要创建交易动作的事项。

典型：

```text
no Signal Edge
no open Position requiring explicit action
```

---

# 17. ReasonCode Principle

所有 Decision 必须至少有一个：

```text
primaryReasonCode
```

可以附加：

```text
reasonCodes[]
```

用于多因素解释。

机器逻辑不得解析自然语言 reason message。

---

# 18. Reason Code Namespace

不要建立一个无限混杂 Enum。

推荐按稳定前缀分类：

```text
SIGNAL_*
MARKET_*
INDICATOR_*
STRATEGY_*
POSITION_*
PROFIT_*
TRAILING_*
CONTEXT_*
```

Trading 后续使用：

```text
CAPITAL_*
ELIGIBILITY_*
EXECUTION_*
```

---

# 19. Strategy Reason Codes

V1 至少支持：

```text
BUY_SIGNAL_EDGE
SELL_SIGNAL_EDGE
NO_SIGNAL_EDGE
INDICATOR_NOT_READY
MARKET_DATA_NOT_READY
STRATEGY_DISABLED
INVALID_CONTEXT
PROFIT_NOT_ELIGIBLE
PROFIT_TARGET_REACHED
TRAILING_STOP_TRIGGERED
DEEP_HOLD_ACTIVE
POSITION_NOT_FOUND
POSITION_NOT_SELLABLE
```

其中部分 Position sellability 最终还会由 Trading 再验证。

---

# 20. Trading Reason Codes Boundary

以下概念应主要由 QSP-05：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
INSUFFICIENT_ORDER_AMOUNT
RECONCILIATION_IN_PROGRESS
LIVE_TRADING_DISABLED
EXCHANGE_FILTER_REJECTED
```

产生。

Strategy 可以预判，但不能把 Trading Eligibility 的最终结果冒充 Strategy Decision 原因。

---

# 21. Primary Reason

`primaryReasonCode` 表示：

```text
最直接决定该 DecisionType 的原因
```

例如：

```text
SELL
primary = PROFIT_TARGET_REACHED
secondary = SELL_SIGNAL_EDGE
```

或 Mode B：

```text
SELL
primary = SELL_SIGNAL_EDGE
secondary = PROFIT_TARGET_REACHED
```

必须由 Exit Policy 语义固定，不要随机选择。

---

# 22. Evidence

Reason Code 回答：

```text
what category of reason
```

Evidence 回答：

```text
what exact facts supported it
```

两者都必须存在。

---

# 23. DecisionEvidence

推荐 JSON-compatible typed model / builder。

至少可包含：

```text
signal
indicators
components
position
profit
exitPolicy
thresholds
market
```

但只保存本 Decision 有意义的数据。

---

# 24. Evidence Example: BUY

概念：

```json
{
  "signal": {
    "previousState": "RED",
    "currentState": "GREEN",
    "edge": "BUY_TRIGGER",
    "score": "0.74"
  },
  "components": {
    "trend": "0.82",
    "momentum": "0.61"
  }
}
```

---

# 25. Evidence Example: HOLD

```json
{
  "signal": {
    "edge": "SELL_CANDIDATE"
  },
  "position": {
    "positionId": "...",
    "netProfitRate": "0.0064"
  },
  "exitPolicy": {
    "mode": "SIGNAL_AND_PROFIT",
    "minProfitRate": "0.0100"
  }
}
```

Reason：

```text
PROFIT_NOT_ELIGIBLE
```

---

# 26. Evidence Example: SKIP

```json
{
  "indicatorReadiness": {
    "status": "NOT_READY",
    "missing": ["trend.slow"]
  }
}
```

Reason：

```text
INDICATOR_NOT_READY
```

---

# 27. Evidence Must Be Structured

禁止只保存：

```text
"Didn't buy because indicators were not ready"
```

这种不可查询字符串。

可以额外有：

```text
reasonMessage
```

供 UI，但它不是 Source of Truth。

---

# 28. Evidence Snapshot Semantics

Decision Evidence 必须代表：

```text
decision-time facts
```

后续 Position/Signal/Config 改变不能反向改变历史 Evidence。

因此 Evidence 持久化后视为不可变。

---

# 29. Financial Values in Evidence

使用：

```text
decimal string
```

序列化，例如：

```json
"netProfitRate": "0.010000000000000000"
```

不要依赖 JSON binary floating point。

---

# 30. Evidence Size

Evidence 只保存：

```text
decision-relevant facts
```

不要把：

```text
5000 historical candles
full Binance payload
entire StrategyContext object graph
```

塞进 JSONB。

---

# 31. Audit References

Decision 至少直接关联：

```text
strategyVersionId
configSnapshotId
evaluationId
asOfKlineOpenTime
```

并可追踪：

```text
SignalSnapshot
IndicatorSnapshot / evidence
Market Kline
```

---

# 32. Decision Audit Chain

目标：

```text
Market Kline
→ Indicator Snapshot
→ Signal Snapshot
→ Strategy Evaluation
→ Strategy Decision
→ Trading Intent
→ Order
→ Fill
→ Position/Trade
→ Outcome
→ Research Review
```

04E 建立中间最关键的 Strategy 审计节点。

---

# 33. Persistence Tables

建议：

```text
strategy_evaluation
strategy_decision
```

已有 `signal_snapshot` 由 04C 所属 Strategy 模块维护。

---

# 34. strategy_evaluation Table

建议字段：

```text
id UUID PK
strategy_version_id UUID NOT NULL
config_snapshot_id UUID NOT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
as_of_kline_open_time TIMESTAMPTZ NOT NULL
execution_mode VARCHAR NOT NULL
run_id UUID NULL
runtime_code_revision VARCHAR NOT NULL
status VARCHAR NOT NULL
started_at TIMESTAMPTZ NOT NULL
completed_at TIMESTAMPTZ NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 35. Evaluation Unique Constraint

必须建立等价唯一约束：

```text
strategy_version_id
symbol
interval
as_of_kline_open_time
execution_mode
run_scope
```

PostgreSQL 对 nullable `run_id` 的唯一语义要明确处理。

不要让 NULL 导致 Live Evaluation 重复。

可以使用：

```text
normalized run_scope key
```

或合适的 unique index 设计。

---

# 36. strategy_decision Table

建议：

```text
id UUID PK
evaluation_id UUID NOT NULL
decision_type VARCHAR NOT NULL
target_position_id UUID NULL
primary_reason_code VARCHAR NOT NULL
reason_codes_json JSONB NOT NULL
evidence_json JSONB NOT NULL
strategy_version_id UUID NOT NULL
config_snapshot_id UUID NOT NULL
signal_snapshot_id UUID NULL
as_of_kline_open_time TIMESTAMPTZ NOT NULL
execution_mode VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 37. Decision Consistency Constraints

至少 Application/Domain 保证：

```text
SELL → targetPositionId required
HOLD → targetPositionId required
BUY → targetPositionId absent
NO_ACTION → targetPositionId normally absent
```

DB 可增加合理 CHECK constraint，但不要把复杂策略规则全塞 SQL。

---

# 38. One Decision Per Target/Type

同一 Evaluation 不应产生：

```text
SELL Position A
SELL Position A
```

重复 Decision。

建议业务唯一性：

```text
evaluationId + decisionType + normalized target
```

具体允许的组合由 Runtime Result Validator 检查。

---

# 39. Conflicting Decisions

同一次 Evaluation 对同一 Position：

```text
SELL
HOLD
```

同时出现属于 Runtime invariant violation。

必须拒绝持久化或标记 Evaluation FAILED。

不要让 Trading 自己猜哪个优先。

---

# 40. BUY Count

04A 规定 V1 每次 Evaluation：

```text
最多一个 BUY candidate
```

Result Validator 必须检查。

---

# 41. NO_ACTION Exclusivity

如果 Evaluation 已有：

```text
BUY
SELL
HOLD
```

通常不应再添加一个全局：

```text
NO_ACTION
```

V1 推荐：

```text
NO_ACTION only when no actionable/position decision exists
```

避免语义矛盾。

---

# 42. SKIP Exclusivity

如果整个 Evaluation：

```text
SKIP
```

则默认不同时产生 BUY/SELL。

如果未来支持 per-position partial skip，需要单独模型。

V1 保持简单：

```text
global SKIP is exclusive
```

---

# 43. Evaluation Result Validator

建议：

```text
StrategyEvaluationResultValidator
```

纯 Domain 校验：

```text
max one BUY
no conflicting target decisions
SELL/HOLD target required
SKIP exclusivity
NO_ACTION consistency
reason present
evidence valid
```

---

# 44. Persistence Transaction

正式流程：

```text
build context
→ runtime evaluate
→ validate result
→ persist evaluation
→ persist all decisions
→ commit
→ publish events
```

Evaluation 与 Decision 应在同一数据库事务内成为一致事实。

---

# 45. Failed Evaluation

如果 Runtime 抛出非预期异常：

建议保存：

```text
StrategyEvaluation status = FAILED
```

以及受控：

```text
failureCode
```

不要把 Java stack trace 塞进业务 JSON。

Stack trace 写日志。

---

# 46. Failure Is Not Decision

系统异常：

```text
NullPointerException
database failure
serialization bug
```

不应伪造成：

```text
SKIP / INVALID_CONTEXT
```

必须区分：

```text
expected strategy outcome
vs
system failure
```

---

# 47. Idempotent Application Flow

重复 `KlineClosedEvent`：

```text
same EvaluationKey
```

不得：

```text
run strategy twice
create duplicate decisions
publish duplicate logical trading opportunity
```

---

# 48. Existing Evaluation

如果 EvaluationKey 已：

```text
COMPLETED/SKIPPED
```

Application 返回已有结果或 no-op。

不要重新 evaluate。

---

# 49. In-Progress Duplicate

并发两个相同 Evaluation：

数据库唯一约束必须作为最终防线。

Application 可先查，但：

```text
check-then-insert
```

不是并发正确性的唯一手段。

---

# 50. Failed Retry Policy

对于：

```text
FAILED Evaluation
```

是否允许同 key retry 必须明确。

V1 推荐：

```text
failure attempt recorded
explicit retry creates controlled retry attempt
```

不要直接覆盖 FAILED 行。

可以未来增加：

```text
attempt_number
```

V1 若暂不实现自动 retry，则保持 FAILED 可审计并由运维/上游重新触发受控流程。

---

# 51. Event Publication

成功持久化后发布：

```text
StrategyEvaluatedEvent
```

以及对需要下游消费的 Decision：

```text
StrategyDecisionCreatedEvent
```

使用 Spring / Spring Modulith 事务事件机制。

---

# 52. Commit Before Consumption

Trading 不得在 Strategy 事务尚未成功提交时执行 Decision。

必须满足：

```text
durable Strategy Decision
→ downstream consumption
```

---

# 53. At-Least-Once

事件消费按：

```text
at-least-once
```

设计。

Trading 必须使用稳定 Decision ID / business key 幂等。

04E 不假设 Event Bus exactly-once。

---

# 54. Event Payload

`StrategyDecisionCreatedEvent` 建议：

```text
eventId
decisionId
evaluationId
strategyVersionId
decisionType
targetPositionId nullable
symbol
interval
asOfKlineOpenTime
executionMode
occurredAt
correlationId
```

不要把完整 Evidence JSON 全塞事件。

---

# 55. Downstream Query

Trading 如果需要更多上下文：

通过：

```text
strategy.api
```

查询 Decision View。

禁止直接访问：

```text
strategy internal repository
```

---

# 56. Which Decisions Emit Trading Event

V1 推荐：

```text
BUY
SELL
```

产生可供 Trading 消费的：

```text
StrategyDecisionCreatedEvent
```

`HOLD`、`NO_ACTION`、`SKIP` 可以仍持久化并用于 UI/Research，但无需触发 Trading。

可以统一发布 StrategyEvaluatedEvent。

---

# 57. HOLD Must Be Auditable

虽然 HOLD 不执行交易，它对研究很重要。

例如：

```text
SELL signal existed
but profit < threshold
→ HOLD
```

必须能看到。

否则研究数据只剩成交行为，会丢失策略拒绝信息。

---

# 58. SKIP Must Be Auditable

同样：

```text
Indicator not ready
Market not ready
```

应该被统计。

否则系统可能“整天没有交易”，但无法区分：

```text
strategy chose no trade
vs
system never had valid input
```

---

# 59. NO_ACTION Sampling

15m V1 数据量很小，可保存全部 NO_ACTION。

未来高频系统如果量巨大，再设计 sampling/retention。

现在不要提前丢失研究数据。

---

# 60. Query API

Strategy Public API 至少支持：

```text
get evaluation by id
get decision by id
list decisions by time range
list decisions by strategy version
list decisions by symbol
list decisions by position
```

所有 list 必须分页。

---

# 61. Decision Filters

建议支持：

```text
strategyVersionId
symbol
interval
decisionType
reasonCode
executionMode
from
to
targetPositionId
```

供：

```text
Decision Logs UI
Research
Incident investigation
```

---

# 62. No Unbounded Query

禁止：

```text
findAllDecisions()
```

必须：

```text
bounded time range
pagination
```

---

# 63. Decision View

前端 View 建议：

```text
decisionId
evaluationId
time
strategy
strategyVersion
mode
symbol
interval
decisionType
targetPositionId
primaryReasonCode
reasonCodes
signal summary
evidence summary
```

详细 Evidence 通过详情 API。

---

# 64. Explainability View

Decision 详情应能形成：

```text
StrategyVersion
→ ConfigSnapshot
→ Indicators
→ Signal
→ Edge
→ Position
→ Exit Policy
→ Decision
```

这是 QSP 前端 Decision Logs 的核心。

---

# 65. Correlation ID

从：

```text
KlineClosedEvent
```

到：

```text
Evaluation
Decision
TradingIntent
Order
Fill
```

应尽可能传播：

```text
correlationId
```

但它不是业务幂等键。

---

# 66. Runtime Code Revision

Evaluation 必须记录：

```text
runtimeCodeRevision
```

方便解释：

```text
same StrategyVersion
different application build
```

的差异。

---

# 67. Market Revision

如果 Market 数据未来支持修订，Evaluation/Decision 应能够追踪：

```text
market data revision / dataset revision
```

Live V1 至少通过：

```text
Kline identity
```

定位当时市场事实。

Backtest 在 06A 强化 Dataset Revision。

---

# 68. Time Semantics

区分：

```text
asOfKlineOpenTime
market close time
evaluation startedAt
evaluation completedAt
decision createdAt
```

不要只保存一个：

```text
timestamp
```

---

# 69. QspClock

Processing Time：

```text
startedAt
completedAt
createdAt
occurredAt
```

使用：

```text
QspClock
```

Runtime 仍不直接读取 Clock。

---

# 70. Execution Mode

每个 Evaluation/Decision 必须保存：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

Research 不能把 Shadow Decision 与 Live Decision 混在一起。

---

# 71. Run ID

对于：

```text
BACKTEST
SHADOW
EXPERIMENT
```

必须能够关联具体 Run。

Live/Paper 可按 Runtime Session/稳定 scope 设计。

不要仅凭 executionMode 区分两个 Backtest。

---

# 72. Data Retention

Strategy Decision 是高价值 Research/Audit 数据。

V1：

```text
no automatic deletion
```

后续数据规模增长再设计归档。

---

# 73. No Mutable Decision

一旦持久化：

```text
StrategyDecision
```

核心字段不可修改。

后续执行结果通过：

```text
TradingIntent
Order
Fill
Trade
```

关联，不回写 Decision 成：

```text
executed=true
```

如果需要 UI 状态，应通过 projection/query 聚合。

---

# 74. Why Immutable Decision

Decision 表示：

```text
策略当时决定了什么
```

Execution 表示：

```text
后来实际发生了什么
```

两者必须分离。

例如：

```text
BUY Decision
→ NO_CAPITAL
```

Decision 仍然是 BUY。

这样 Research 才知道策略有机会，但资金约束阻止执行。

---

# 75. Research Value

未来 AI/Research 可以分析：

```text
BUY decisions that were blocked
SELL candidates held by profit rule
NO_ACTION periods
SKIP frequency
reason distribution
decision → outcome
```

因此 Reason/Evidence 是正式数据，不是日志装饰。

---

# 76. No Reason Parsing

Research 应查询：

```text
primary_reason_code = 'PROFIT_NOT_ELIGIBLE'
```

而不是：

```text
message LIKE '%profit%'
```

---

# 77. Evidence Schema Version

建议 Evidence 保存：

```text
schemaVersion
```

便于未来扩展。

不要假设 JSON 永远不变。

---

# 78. Evidence Validation

持久化前验证：

```text
serializable
size bounded
financial values normalized
no secret
no framework object
```

必要时设置合理最大 JSON 大小。

---

# 79. Security

Evidence 禁止：

```text
API key
secret
authorization header
raw credential
```

AI Snapshot 若未来引用，也只保存允许审计的数据。

---

# 80. Observability

建议 Metrics：

```text
qsp.strategy.evaluations
qsp.strategy.evaluation.failures
qsp.strategy.decisions
qsp.strategy.decision.events
qsp.strategy.evaluation.duration
```

低基数 tags：

```text
decisionType
primaryReasonCode
executionMode
result
```

ReasonCode 数量必须受控。

---

# 81. Structured Logging

Decision 创建可记录：

```text
evaluationId
decisionId
strategyVersionId
symbol
interval
asOf
decisionType
targetPositionId
primaryReasonCode
executionMode
correlationId
```

不要把完整 Evidence 默认 INFO 输出。

---

# 82. Unit Tests: Result Validation

覆盖：

```text
SELL without target → invalid
HOLD without target → invalid
BUY with target → invalid
two BUY → invalid
SELL + HOLD same target → invalid
global SKIP + BUY → invalid
NO_ACTION + BUY → invalid
valid multi-position decisions → valid
```

---

# 83. Unit Tests: Reason/Evidence

覆盖：

```text
decision requires primary reason
evidence serializable
BigDecimal serialized safely
evidence immutable
reasonMessage not required for machine logic
```

---

# 84. Persistence Integration Tests

PostgreSQL Testcontainers：

```text
insert evaluation
insert multiple decisions
unique evaluation key
JSONB evidence round-trip
decision immutability
filters/pagination
```

---

# 85. Idempotency Integration Test

并发处理相同 EvaluationKey：

断言：

```text
one logical Evaluation
one logical set of Decisions
```

不产生两个 BUY trading events。

---

# 86. Event Transaction Test

模拟 Strategy persistence transaction rollback。

断言：

```text
no committed downstream Decision event
```

成功 commit：

```text
event becomes consumable
```

---

# 87. Multi-Position Audit Test

同一次 Evaluation：

```text
Position A SELL
Position B HOLD
Position C HOLD
```

全部独立保存，并可按：

```text
targetPositionId
```

查询。

---

# 88. BUY Blocked Later Scenario

Strategy：

```text
BUY_SIGNAL_EDGE
→ BUY Decision
```

后续 Trading：

```text
NO_AVAILABLE_CAPITAL
```

必须保证历史 StrategyDecision 仍为：

```text
BUY
```

不能被 Trading 改成：

```text
SKIP
```

此项在 05C 再做跨模块集成测试。

---

# 89. Runtime Determinism Link

Decision Evidence 不应包含随机生成且影响业务比较的字段。

ID/createdAt 由 Application 添加。

纯 Runtime Result 仍保持：

```text
same input → same business result
```

---

# 90. Implementation Tasks

## Task 1 — Implement Evaluation Model

```text
StrategyEvaluation
StrategyEvaluationKey
StrategyEvaluationStatus
```

## Task 2 — Implement Decision Model

```text
StrategyDecision
DecisionType
ReasonCode
DecisionEvidence
```

## Task 3 — Implement Result Validator

校验：

```text
targets
conflicts
BUY count
SKIP/NO_ACTION exclusivity
reason/evidence
```

## Task 4 — Implement Persistence

Flyway + jOOQ：

```text
strategy_evaluation
strategy_decision
```

## Task 5 — Implement Idempotent Evaluation Application Service

基于稳定 EvaluationKey。

## Task 6 — Implement Transactional Events

```text
StrategyEvaluatedEvent
StrategyDecisionCreatedEvent
```

## Task 7 — Implement Public Query API

分页 + filters + details。

## Task 8 — Implement Evidence Serialization

包括：

```text
schema version
BigDecimal handling
size/security validation
```

## Task 9 — Add Observability

Metrics + structured logs。

## Task 10 — Add Tests

覆盖：

```text
domain invariants
persistence
idempotency
transactional event
multi-position audit
```

---

# 91. Acceptance Criteria

完成本规格后必须满足：

1. StrategyEvaluation 与 StrategyDecision 分离。
2. Evaluation 使用稳定 EvaluationKey。
3. Evaluation 有独立 UUID。
4. Decision 使用独立 UUID。
5. 支持 BUY/SELL/HOLD/SKIP/NO_ACTION。
6. BUY 不代表 Order。
7. SELL 必须指定 Position。
8. HOLD 必须指定 Position。
9. 一次 Evaluation 可保存多个 Position Decision。
10. V1 一次 Evaluation 最多一个 BUY。
11. 同一 Position 不允许同时 SELL/HOLD。
12. Global SKIP 不与 BUY/SELL 并存。
13. NO_ACTION 不与实际 Decision 矛盾并存。
14. 每个 Decision 至少一个 primary ReasonCode。
15. ReasonCode 不依赖自然语言解析。
16. ReasonCode 有明确 Strategy/Trading 边界。
17. Decision Evidence 结构化。
18. Evidence 是 decision-time immutable fact。
19. Evidence 金融 Decimal 不使用 JSON floating point。
20. Evidence 不保存巨大 Kline 历史。
21. Evidence 不保存 Secret。
22. Decision 关联 strategyVersionId。
23. Decision 关联 configSnapshotId。
24. Decision 可关联 SignalSnapshot。
25. Evaluation 保存 runtimeCodeRevision。
26. Evaluation/Decision 保存 executionMode。
27. Backtest/Shadow/Experiment 可关联 runId。
28. Evaluation 与 Decisions 同事务持久化。
29. Runtime unexpected failure 不伪装 SKIP。
30. Duplicate EvaluationKey 不产生重复逻辑评估。
31. 数据库唯一约束是并发最终防线。
32. Decision commit 后才允许下游消费。
33. Event Consumer 按 at-least-once 设计。
34. Trading 不直接访问 Strategy internal repository。
35. BUY/SELL 可发布 Decision event。
36. HOLD/SKIP/NO_ACTION 可持久化审计。
37. HOLD 原因可用于 Research。
38. SKIP 原因可用于运维/Research。
39. NO_ACTION V1 可完整保存。
40. Query API 分页。
41. Query API 支持核心 filters。
42. Decision 可按 targetPositionId 查询。
43. Decision 核心事实持久化后不可变。
44. Trading 执行结果不覆盖 Strategy Decision。
45. Correlation ID 可向 Trading 链传播。
46. Result Validator Unit Tests 通过。
47. PostgreSQL Persistence Tests 通过。
48. Concurrent Idempotency Test 通过。
49. Transactional Event Test 通过。
50. Multi-Position Audit Test 通过。
51. Spring Modulith Architecture Test 继续通过。
52. `mvn test` / `mvn verify` 通过。

---

# 92. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Evaluation model:
- ...

Decision model:
- ...

Reason codes:
- ...

Evidence:
- ...

Persistence:
- ...

Idempotency:
- ...

Transactional events:
- ...

Query API:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-05A:
- Portfolio / capital truth

Deferred to QSP-05B:
- Position lifecycle

Deferred to QSP-05C:
- TradingIntent / TradeEligibility

Deferred to QSP-05D:
- Order / Fill / fee

Deferred to QSP-05F:
- authoritative PnL / profit exit calculations

TODO:
- ...

Blockers:
- ...
```

---

# 93. Final Constraint

Strategy Decision 必须始终表达：

```text
“策略在那个市场时点，根据那个不可变版本和那些输入事实，决定了什么，以及为什么。”
```

它不能表达：

```text
“后来订单有没有成功”
```

因此 QSP 必须永久保持：

```text
Decision ≠ Intent
Intent ≠ Eligibility
Eligibility ≠ Order
Order ≠ Fill
Fill ≠ Position
```

并建立：

```text
Decision
→ Reason
→ Evidence
→ Execution
→ Outcome
→ Review
```

的完整审计链。

这是后续 Backtest、Research、AI Review 和 Strategy Evolution 能够基于真实数据工作的基础。
