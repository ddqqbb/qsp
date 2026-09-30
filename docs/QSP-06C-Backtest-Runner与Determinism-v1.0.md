# QSP-06C Backtest Runner 与 Determinism v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `backtest`  
> **Capability**: Backtest Run Lifecycle / Orchestration / Determinism  
> **Backend**: `unx`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-06B-Backtest-Execution-Simulator-v1.0.md`

---

# 1. Objective

本文件定义 QSP 正式 Backtest Run 的生命周期、输入冻结、顺序编排、失败语义、结果完整性与 Determinism Contract。

核心目标不是简单实现：

```text
for (kline : history) {
    strategy.evaluate(kline);
}
```

而是建立可审计的运行单元：

```text
Frozen Run Definition
→ Validate
→ Initialize Isolated Runtime
→ Warm-Up
→ Sequential Evaluation
→ Trading / Execution / Portfolio
→ Finalize
→ Determinism Fingerprint
```

---

# 2. Core Principle

> **BacktestRun 是一个不可变输入驱动、状态隔离、按 Event Time 顺序执行、能够被重新运行和比较的研究实验事实。**

正式结果必须能够回答：

```text
用了哪个 StrategyVersion？
用了哪个 ConfigSnapshot？
用了哪个 DatasetRevision？
用了哪个 Runtime Code Revision？
初始资金是多少？
Execution Model 是什么？
Exchange Rules 是什么？
Replay Clock 如何推进？
Random Seed 是什么？
最终执行了多少个事件？
结果是否完整？
同样输入是否产生同样业务输出？
```

---

# 3. Scope

本规格包含：

```text
BacktestRun
BacktestRunDefinition
run lifecycle
input freeze
preflight validation
run isolation
warm-up orchestration
evaluation orchestration
sequential event processing
progress
failure handling
cancellation
finalization
determinism fingerprint
rerun/comparison
output completeness
restart policy
persistence
API
observability
tests
```

---

# 4. Non-Goals

本规格不定义：

```text
performance metric formulas
Sharpe/Sortino
strategy ranking
candidate selection
Walk-Forward
Experiment parameter search
Shadow promotion
AI strategy generation
```

Backtest Metrics/Evaluator 属于：

```text
QSP-06D
```

---

# 5. BacktestRun Is a First-Class Aggregate

建议：

```text
BacktestRun
├── backtestRunId
├── definitionId
├── status
├── progress
├── startedAt
├── completedAt
├── failedAt
├── cancelledAt
├── failureCode
├── failureMessage
├── resultFingerprint
├── rowVersion
├── createdAt
└── updatedAt
```

---

# 6. BacktestRunDefinition

所有会影响结果的输入必须在开始前冻结。

建议：

```text
BacktestRunDefinition
├── definitionId
├── strategyVersionId
├── strategyConfigSnapshotId
├── runtimeCodeRevision
├── datasetRevisionId
├── symbol
├── interval
├── evaluationStartTime
├── evaluationEndTime
├── effectiveWarmupStartTime
├── initialPortfolioDefinition
├── executionModelSnapshotId
├── symbolTradingRulesRevision
├── clockModel
├── signalInitializationPolicy
├── randomSeed
├── definitionHash
├── schemaVersion
└── createdAt
```

---

# 7. Definition Immutability

Run 一旦创建：

```text
BacktestRunDefinition
```

不可修改。

任何输入变化：

```text
new definition
→ new run
```

---

# 8. Runtime Code Revision

必须记录：

```text
runtimeCodeRevision
```

推荐来源：

```text
Git commit SHA
build revision
```

不能只记录：

```text
application version = 1.0
```

如果无法唯一对应代码。

---

# 9. Definition Hash

对所有 resolved inputs 做：

```text
canonical serialization
→ SHA-256
```

生成：

```text
definitionHash
```

---

# 10. Hash Includes IDs and Effective Values

至少覆盖：

```text
strategyVersionId
configSnapshot hash/id
runtimeCodeRevision
datasetRevision hash/id
range
warm-up range
initial portfolio
execution model hash/id
rules revision
clock model
signal initialization policy
random seed
```

---

# 11. Run Status

正式状态：

```text
CREATED
VALIDATING
READY
RUNNING
COMPLETED
FAILED
CANCELLED
```

---

# 12. State Transitions

```text
CREATED
  ↓
VALIDATING
  ├── FAILED
  ↓
READY
  ↓
RUNNING
  ├── FAILED
  ├── CANCELLED
  ↓
COMPLETED
```

---

# 13. Terminal States

```text
COMPLETED
FAILED
CANCELLED
```

终态不能重新回到 RUNNING。

重跑创建：

```text
new BacktestRun
```

---

# 14. CREATED

表示：

```text
definition persisted
run not validated
```

不能开始处理 Kline。

---

# 15. VALIDATING

执行：

```text
definition integrity
StrategyVersion availability
ConfigSnapshot consistency
Dataset READY
range
warm-up
execution model
trading rules
initial capital
mode isolation
runtime revision presence
```

---

# 16. READY

表示所有 Preflight 检查通过。

READY 尚未产生任何：

```text
strategy decision
order
fill
trade
```

---

# 17. RUNNING

只有进入 RUNNING 后：

```text
ReplayClock
run-local Signal State
virtual Portfolio
```

开始工作。

---

# 18. COMPLETED

只有全部 evaluation range 已按规则处理并完成 finalization 才能进入。

---

# 19. FAILED

发生不可恢复的运行错误：

```text
data integrity failure
unexpected invariant violation
persistence failure after retry policy
runtime exception
determinism-critical violation
```

进入 FAILED。

---

# 20. CANCELLED

用户主动取消。

CANCELLED 不是 FAILED。

---

# 21. No Partial Success

如果 Run 只处理到 70% 后失败：

```text
status = FAILED
```

不能把已有输出包装成正式：

```text
COMPLETED result
```

---

# 22. Preflight Validation

正式 Run 必须在读取第一条 replay event 前完成全部可提前检查的条件。

---

# 23. Strategy Validation

至少：

```text
StrategyVersion exists
version immutable/frozen
version allowed for research/backtest
ConfigSnapshot matches StrategyVersion
IndicatorRequirements valid
SignalDefinition valid
ExitDefinition valid
```

---

# 24. Champion Not Required

Backtest 可以运行：

```text
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

历史版本，只要它是不可变且可执行。

DRAFT 默认不允许正式 Backtest。

---

# 25. Dataset Validation

必须：

```text
DatasetRevision exists
status = READY
hash available
symbol/interval match
evaluation range inside revision
warm-up sufficient
```

---

# 26. Execution Validation

必须：

```text
ExecutionModelSnapshot valid
supported by current runtime
rules revision resolved
fee/slippage config valid
```

---

# 27. Initial Portfolio Validation

至少：

```text
baseCurrency defined
initialCapital > 0
availableCapital = initialCapital
frozenCapital = 0
positionCapital = 0
no initial Position in V1
```

---

# 28. V1 Initial Positions

V1 正式 Backtest：

```text
starts flat
```

即：

```text
no pre-existing Position
```

未来可增加：

```text
InitialPortfolioSnapshot
```

支持持仓起跑。

---

# 29. Initial Capital

例如：

```text
20,000 USDT
```

只是配置。

不得硬编码。

---

# 30. Execution Mode

Run 固定：

```text
ExecutionMode.BACKTEST
```

任何其它 mode：

```text
preflight fail
```

---

# 31. Run Isolation

每个 Run 必须拥有独立：

```text
ReplayQspClock
Signal State
Portfolio
Capital Reservations
Positions
Trading Intents
Orders
Fills
Trade Records
runtime progress
```

---

# 32. No Shared Mutable State

不同 Run 不得共享：

```text
mutable signal state
portfolio aggregate
position map
replay clock
execution simulator state
```

---

# 33. Safe Shared State

可共享只读：

```text
StrategyVersion
ConfigSnapshot
DatasetRevision
ExecutionModelSnapshot
SymbolTradingRulesSnapshot
```

---

# 34. Run Scope

所有 run-local business records 应能关联：

```text
backtestRunId
```

或其 Portfolio/Execution scope 能唯一追溯到 Run。

---

# 35. Initialization Order

推荐：

```text
load frozen definition
→ validate hashes
→ construct ReplayClock
→ create virtual Portfolio
→ initialize run-scoped Signal State
→ initialize Indicator Engine state
→ bind BacktestExecutionGateway
→ transition RUNNING
→ start warm-up
```

---

# 36. Virtual Portfolio Creation

Run 创建唯一：

```text
Portfolio
```

作用域：

```text
BACKTEST + backtestRunId
```

---

# 37. Portfolio Capital

初始：

```text
availableCapital = initialCapital
frozenCapital = 0
positionCapital = 0
realizedPnL = 0
```

---

# 38. Warm-Up Phase

Warm-Up 范围：

```text
effectiveWarmupStartTime
→ evaluationStartTime exclusive
```

---

# 39. Warm-Up Pipeline

每条 Warm-Up Kline：

```text
ReplayClock.advanceTo(closeTime)
→ update MarketSnapshot
→ Indicator Engine
→ Signal Engine
→ advance Signal State baseline
```

但：

```text
no Strategy trading action
no TradingIntent
no Order
no Fill
```

---

# 40. Warm-Up Strategy Runtime

V1 推荐：

```text
do not invoke trading-producing Strategy Runtime during warm-up
```

如果需要验证 Runtime readiness，可通过独立 diagnostics，不产生 Decision audit 污染。

---

# 41. Evaluation Phase

从：

```text
evaluationStartTime
```

开始，每个 Closed Kline 执行完整 pipeline。

---

# 42. Canonical Evaluation Pipeline

```text
1. read next HistoricalKline
2. validate chronological order
3. ReplayClock.advanceTo(kline.closeTime)
4. update current MarketSnapshot
5. calculate required Indicators
6. calculate SignalSnapshot
7. detect SignalEdge
8. build StrategyContext
9. StrategyRuntime.evaluate
10. validate StrategyEvaluationResult
11. persist StrategyEvaluation + Decisions
12. convert BUY/SELL Decisions to TradingIntent
13. authoritative TradeEligibility
14. authorize capital/position transition
15. create ExecutionRequest
16. BacktestExecutionGateway
17. persist Order/Fill
18. apply Position/Portfolio/PnL
19. persist progress
20. next Kline
```

---

# 43. Pipeline Ordering Is Part of Semantics

不能随意改成：

```text
execute old intent after next Kline
```

或：

```text
update portfolio after next strategy evaluation
```

否则下一 Kline 的 StrategyContext 会看到错误状态。

---

# 44. Same-Event Execution

与 06B 对齐：

```text
Decision on Kline N
→ execution and resulting Portfolio state applied
→ before Kline N+1 evaluation
```

---

# 45. Multiple Decisions

04A 允许：

```text
StrategyEvaluationResult
→ multiple StrategyDecision
```

例如：

```text
Position A SELL
Position B HOLD
Position C SELL
```

---

# 46. Decision Processing Order

同一 Evaluation 内必须定义 stable order。

V1 推荐：

```text
SELL decisions first
then BUY decision
then non-execution decisions
```

---

# 47. Why SELL First

如果同一 Kline：

```text
close old Position
open new Position
```

先 SELL 可以释放资本。

但这是正式 Backtest semantics，必须固定并测试。

---

# 48. Stable SELL Order

多个 SELL：

```text
sort by positionId/business stable key
```

不能依赖：

```text
HashMap iteration order
```

---

# 49. BUY Limit

根据 04A：

```text
max one BUY candidate per evaluation in V1
```

Runner 应验证这一 invariant。

---

# 50. Same-Bar Released Capital

V1 正式规定：

> 同一 Kline 内先执行的 SELL 所释放资本，可以被该 Evaluation 的后续 BUY 使用。

因为 canonical order 明确为：

```text
SELL → settle → BUY eligibility
```

---

# 51. Why This Must Be Explicit

否则不同实现可能：

```text
A: BUY check before SELL settlement
B: BUY check after SELL settlement
```

得到不同交易序列。

---

# 52. Alternative Future Semantics

未来如研究希望：

```text
all decisions use pre-event portfolio snapshot
```

必须作为新的 Runner semantics/version。

V1 不采用。

---

# 53. Position Evaluation Snapshot

Strategy Runtime 在第 9 步看到的 Portfolio/Positions 是：

```text
Kline N evaluation start snapshot
```

同一 Runtime call 内不会因为处理第一个 SELL 而重新计算后续 Decision。

---

# 54. Execution Is After Runtime Result

因此：

```text
Runtime evaluates all positions
→ immutable result
→ Runner processes actions in stable order
```

不能处理一个 SELL 后再回头让 Runtime 重评另一个 Position。

---

# 55. Trade Eligibility Recheck

即使 Runtime 输出 BUY/SELL：

```text
Eligibility
```

仍使用执行时 authoritative state。

这会使同一 result 中后续动作受前序 settlement 影响，这是 V1 明确语义。

---

# 56. Event Atomicity

“一个 Kline 的所有业务动作”不要求一个巨大数据库事务。

但必须保证每个关键状态转换：

```text
idempotent
recoverable
ordered
```

---

# 57. No Giant Transaction

禁止把多年 Backtest 放进一个 transaction。

推荐：

```text
short transaction per logical stage/event
```

---

# 58. Progress

建议：

```text
BacktestRunProgress
├── warmupProcessed
├── warmupTotal
├── evaluationProcessed
├── evaluationTotal
├── currentOpenTime
├── currentReplayTime
├── percentage
└── updatedAt
```

---

# 59. Progress Is Operational

Progress 不进入策略决策。

不能因：

```text
80% complete
```

改变交易行为。

---

# 60. Progress Percentage

```text
processed / total
```

仅 UI 使用。

避免金融 BigDecimal 规则与 progress 混用。

---

# 61. Cancellation

Runner 在安全边界检查：

```text
cancelRequested
```

推荐：

```text
between Kline events
```

---

# 62. Cancellation Atomicity

不能在：

```text
Order persisted
but Fill not applied
```

这种中间阶段直接终止。

必须先完成当前 logical execution unit 或恢复一致状态。

---

# 63. CANCELLED Result

CANCELLED Run：

```text
may retain partial audit data
```

但不能进入正式 Metrics comparison/promotion pipeline。

---

# 64. Failure Handling

Expected business blocks：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
PROFIT_NOT_ELIGIBLE
```

不是 Run failure。

---

# 65. Business Block

它们应：

```text
persist Decision/Intent outcome
continue next Kline
```

---

# 66. Run Failure

以下属于 FAILED：

```text
unexpected exception
dataset hash mismatch
out-of-order event
clock backward move
broken invariant
duplicate conflicting Fill
cross-run state contamination
unsupported frozen model
```

---

# 67. Failure Record

建议：

```text
failureCode
failureMessage
failureStage
failureEventTime
failureKlineOpenTime
correlationId
```

---

# 68. Stack Trace

技术日志保存完整 stack trace。

数据库只保存：

```text
sanitized summary
```

不要存 secrets。

---

# 69. Restart Policy

V1 正式推荐：

> **FAILED/CANCELLED Run 不原地 resume；重新创建新 Run，从头 deterministic replay。**

---

# 70. Why Restart From Beginning

15m 初期数据量小。

从头 replay：

```text
simpler
safer
easier to prove deterministic
```

比 checkpoint 恢复复杂状态更可靠。

---

# 71. No In-Place Resume

FAILED Run：

```text
terminal
```

不能：

```text
FAILED → RUNNING
```

---

# 72. Rerun

提供：

```text
RerunBacktestCommand
```

从旧 Definition clone：

```text
same frozen inputs
→ new runId
```

---

# 73. Exact Rerun

Exact Rerun 必须使用：

```text
same definitionHash
```

---

# 74. Reproduction Run

如果当前代码 revision 已变化，但用户希望重现旧结果：

系统必须识别：

```text
runtimeCodeRevision mismatch
```

不能声称是 Exact Rerun。

---

# 75. Current Runtime Limitation

V1 运行中的应用通常只能执行当前部署代码。

因此如果旧 Run 的：

```text
runtimeCodeRevision != current runtime revision
```

应标记：

```text
NON_EXACT_RUNTIME_REPRODUCTION
```

或拒绝 exact reproduction。

---

# 76. Do Not Fake Historical Code

不要只把旧：

```text
runtimeCodeRevision
```

写进新 Run metadata，却实际用当前代码并称“完全复现”。

---

# 77. Determinism Contract

在：

```text
same frozen definition
same runtime revision
same implementation
```

条件下，应产生相同的：

```text
Signal sequence
Strategy Decision sequence
Trading Intent outcomes
Order economics
Fill economics
Position transitions
Portfolio economics
Trade outcomes
final equity
```

---

# 78. Determinism Does Not Require Same UUID

默认不要求：

```text
runId
decisionId
orderId
fillId
```

相同。

---

# 79. Business-Normalized Trace

为比较 Run，定义：

```text
NormalizedBacktestTrace
```

排除随机 identity / processing metadata。

---

# 80. Normalized Trace Content

建议按事件顺序包含：

```text
event sequence
kline open/close time
signal state/score/edge
decision type/reason/target position logical key
intent action/result
order side/type
fill quantity/price/quote/fee
position state/economics
portfolio capital/equity facts
```

---

# 81. Logical Position Identity

如果 UUID 不同，Determinism compare 需要稳定 Position logical key。

推荐：

```text
entry sequence number within run
```

例如：

```text
P000001
P000002
```

仅用于 normalized trace/comparison。

---

# 82. Logical Order Identity

同理：

```text
O000001
O000002
```

按 deterministic processing order 分配。

---

# 83. Result Fingerprint

Run COMPLETED 时：

```text
canonicalize normalized trace
→ SHA-256
```

得到：

```text
resultFingerprint
```

---

# 84. Fingerprint Scope

Fingerprint 应覆盖足够多业务结果，不能只 hash：

```text
final equity
```

两个完全不同交易路径可能得到相同 final equity。

---

# 85. Trace Hash Strategy

数据较大时无需把完整 trace 拼成巨大字符串。

可：

```text
incremental hash ordered canonical records
```

---

# 86. Fingerprint Version

保存：

```text
fingerprintSchemaVersion
```

未来 normalized trace 字段变化时仍可解释旧 hash。

---

# 87. Determinism Comparison

提供：

```text
compare Run A vs Run B
```

至少返回：

```text
definitionHash equal?
runtimeCodeRevision equal?
resultFingerprint equal?
first divergence if trace available
```

---

# 88. First Divergence

开发/测试环境建议能定位：

```text
first differing event sequence
```

并显示：

```text
expected normalized record
actual normalized record
```

---

# 89. Run Completeness

COMPLETED 前必须验证：

```text
all expected evaluation Klines processed
no pending authorized intent
no unresolved execution unit
no unresolved Fill application
portfolio internally consistent
result fingerprint generated
```

---

# 90. Open Positions at End

Backtest evaluation end 时可能仍有：

```text
OPEN / DEEP_HOLD
```

Position。

V1 默认：

```text
do not force liquidate
```

---

# 91. End Valuation

开放 Position 使用最后一个 evaluation Kline：

```text
close
```

做最终 Unrealized valuation。

---

# 92. No Forced Liquidation

强制卖出会改变策略语义。

如果未来需要：

```text
FORCE_CLOSE_AT_END
```

必须是显式 Run/Execution policy。

---

# 93. Final Equity

因此最终：

```text
Ending Equity
=
available
+ frozen
+ net estimated market value of open positions
```

与 05F 对齐。

---

# 94. Frozen Capital at End

正常 COMPLETED 时不应存在悬空：

```text
capital reservation
```

若存在未解决 reservation：

```text
finalization failure
```

除非未来明确建模 pending order across end。

---

# 95. Pending Orders at End

V1 FULL_FILL/SAME_EVENT_CLOSE：

正常不应有：

```text
SUBMITTED / PARTIALLY_FILLED
```

未完成订单。

存在则视为 invariant violation。

---

# 96. Finalization

推荐：

```text
validate no unresolved execution
→ value open positions
→ aggregate portfolio
→ close trace
→ generate fingerprint
→ persist completion summary
→ status COMPLETED
```

---

# 97. Completion Transaction

最后：

```text
resultFingerprint
completion summary
status=COMPLETED
```

应在一个短事务内原子写入。

---

# 98. Run Summary

06C 可保存基础运行 summary：

```text
processedBars
decisionCount
intentCount
orderCount
fillCount
positionCount
tradeCount
endingAvailableCapital
endingPositionCapital
endingEquity
openPositionCount
```

复杂 performance metrics 由 06D。

---

# 99. Summary Is Derived

Summary 必须可由 Run audit facts 重建。

不要让 Summary 成为唯一真相。

---

# 100. Persistence Tables

建议：

```text
backtest_run_definition
backtest_run
backtest_run_progress
backtest_run_summary
```

现有：

```text
strategy_decision
trading_intent
order_record
fill_record
position
trade_record
```

通过 run scope 关联。

---

# 101. backtest_run_definition

建议：

```text
id UUID PK
strategy_version_id UUID NOT NULL
strategy_config_snapshot_id UUID NOT NULL
runtime_code_revision VARCHAR NOT NULL
dataset_revision_id UUID NOT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
evaluation_start_time TIMESTAMPTZ NOT NULL
evaluation_end_time TIMESTAMPTZ NOT NULL
effective_warmup_start_time TIMESTAMPTZ NOT NULL
initial_portfolio_json JSONB NOT NULL
execution_model_snapshot_id UUID NOT NULL
symbol_trading_rules_revision VARCHAR NOT NULL
clock_model VARCHAR NOT NULL
signal_initialization_policy VARCHAR NOT NULL
random_seed BIGINT NULL
definition_hash VARCHAR NOT NULL
schema_version INTEGER NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 102. Definition Deduplication

可以允许多个 Run 共享同一个完全相同：

```text
BacktestRunDefinition
```

建议：

```text
UNIQUE(definition_hash)
```

前提是 canonical definition 真正包含所有结果输入。

若暂不能保证，先不做 unique，只建 index。

---

# 103. backtest_run

建议：

```text
id UUID PK
definition_id UUID NOT NULL
status VARCHAR NOT NULL
started_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
failed_at TIMESTAMPTZ NULL
cancelled_at TIMESTAMPTZ NULL
cancel_requested BOOLEAN NOT NULL
failure_code VARCHAR NULL
failure_message TEXT NULL
failure_stage VARCHAR NULL
failure_event_time TIMESTAMPTZ NULL
result_fingerprint VARCHAR NULL
fingerprint_schema_version INTEGER NULL
row_version BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

---

# 104. backtest_run_progress

建议：

```text
backtest_run_id UUID PK
phase VARCHAR NOT NULL
warmup_processed BIGINT NOT NULL
warmup_total BIGINT NOT NULL
evaluation_processed BIGINT NOT NULL
evaluation_total BIGINT NOT NULL
current_open_time TIMESTAMPTZ NULL
current_replay_time TIMESTAMPTZ NULL
updated_at TIMESTAMPTZ NOT NULL
```

---

# 105. Progress Write Frequency

不必每根 Kline 都强制单独事务写 progress。

可配置：

```text
every N bars
or every logical event
```

但 completion count 必须准确。

V1 15m 可优先简单正确。

---

# 106. backtest_run_summary

建议：

```text
backtest_run_id UUID PK
processed_bars BIGINT NOT NULL
decision_count BIGINT NOT NULL
intent_count BIGINT NOT NULL
order_count BIGINT NOT NULL
fill_count BIGINT NOT NULL
position_count BIGINT NOT NULL
trade_count BIGINT NOT NULL
open_position_count BIGINT NOT NULL
ending_available_capital NUMERIC NOT NULL
ending_position_capital NUMERIC NOT NULL
ending_equity NUMERIC NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 107. Trace Persistence

V1 不必新增完整：

```text
backtest_trace
```

表，如果现有业务表足够重建 normalized trace。

可以在 finalization 时流式读取 audit facts 生成 fingerprint。

---

# 108. Trace Ordering

重建 trace 必须有 stable order：

```text
Kline event sequence
then deterministic decision/action sequence
```

不要依赖 createdAt 微秒碰巧排序。

---

# 109. Event Sequence

建议 Runner 分配：

```text
eventSequence
```

每个 evaluation Kline：

```text
1..N
```

并在关键 audit record 中保存或可推导。

---

# 110. Action Sequence

同一 event：

```text
actionSequence
```

按：

```text
SELL stable order
BUY
others
```

生成。

---

# 111. CreatedAt Is Not Business Order

禁止使用：

```text
ORDER BY created_at
```

作为唯一 Determinism ordering。

Processing timestamp 可能受数据库/线程影响。

---

# 112. Application API

建议：

```text
CreateBacktestRunCommand
ValidateBacktestRunCommand
StartBacktestRunCommand
CancelBacktestRunCommand
RerunBacktestCommand
GetBacktestRunQuery
GetBacktestRunProgressQuery
GetBacktestRunSummaryQuery
CompareBacktestRunsQuery
```

---

# 113. Start Idempotency

同一 Run：

```text
READY → RUNNING
```

只能成功一次。

重复 Start：

```text
return existing state / conflict
```

不能启动第二个 Runner。

---

# 114. Concurrency Lock

开始 Run 时使用：

```text
optimistic/pessimistic DB coordination
```

保证一个 runId 只有一个 active runner owner。

---

# 115. Multi-Run Parallelism

不同 runId 可并行。

但 V1 单 Run 内：

```text
sequential
```

---

# 116. Resource Limits

为了避免一次启动大量 Run 压垮应用，可增加：

```text
maxConcurrentBacktestRuns
```

属于 Platform Runtime Config。

---

# 117. Queueing

V1 可选择简单：

```text
reject/start later
```

或：

```text
READY waiting queue
```

不要为此引入 Kafka。

---

# 118. Run Worker

建议：

```text
BacktestRunner
```

只负责 Application orchestration。

不要把所有业务规则塞进一个 3000 行 Runner。

---

# 119. Suggested Components

```text
BacktestRunService
BacktestPreflightValidator
BacktestRunner
BacktestRuntimeFactory
BacktestEventProcessor
BacktestFinalizer
BacktestTraceNormalizer
BacktestFingerprintService
BacktestRunComparator
```

保持职责明确。

---

# 120. BacktestRuntimeFactory

构造 run-local：

```text
ReplayQspClock
Indicator runtime state
Signal state scope
Portfolio
Execution Gateway context
```

不复制 Strategy implementation。

---

# 121. BacktestEventProcessor

处理单个：

```text
HistoricalKline
```

并执行 canonical pipeline。

它应易于 unit/integration test。

---

# 122. No Hidden Global Singleton State

以下不能用共享 Singleton mutable fields：

```text
currentBacktestRun
currentReplayTime
currentPortfolio
previousSignal
```

全部显式 run scoped。

---

# 123. Spring Scope

不要求使用自定义 Spring Scope。

可以用：

```text
plain run context object
```

由 Runner 生命周期持有。

---

# 124. Run Context

建议：

```text
BacktestRunContext
├── runId
├── definition
├── replayClock
├── portfolioId
├── datasetManifest
├── strategyVersion
├── configSnapshot
├── executionModel
├── tradingRules
└── counters
```

---

# 125. Run Context Is Not Persistence Truth

RunContext 是执行期 convenience object。

正式事实仍在：

```text
PostgreSQL
immutable snapshots
audit records
```

---

# 126. Deterministic Collections

涉及业务顺序时：

```text
sort explicitly
```

不要依赖：

```text
HashMap
HashSet
unordered DB query
```

---

# 127. BigDecimal Determinism

业务 comparison 使用数值语义。

Fingerprint canonicalization 必须统一：

```text
scale representation
```

避免：

```text
1.0
1.00
```

产生假差异。

---

# 128. JSON Determinism

Evidence JSON 进入 fingerprint 时：

```text
canonical key ordering
canonical decimal/string representation
```

或只选明确 normalized fields。

不要直接 hash 数据库 JSON 文本原样。

---

# 129. Reason Codes

ReasonCode 进入 normalized trace 时使用：

```text
stable enum/string code
```

不要 hash 本地化中文 message。

---

# 130. Failure Messages

FailureMessage 不进入 result fingerprint。

它属于 operational metadata。

---

# 131. Processing Timestamps

以下不进入 normalized business fingerprint：

```text
createdAt
updatedAt
DB transaction time
machine execution duration
```

除非它们本身是 replay Event Time。

---

# 132. Replay Event Time

以下属于业务事实，可进入 trace：

```text
kline.openTime
kline.closeTime
fill.executedAt
position.openedAt
position.closedAt
```

因为它们来自 replay semantics。

---

# 133. Benchmark Duration

可以记录：

```text
wallClockDurationMs
```

用于性能监控。

但不进入交易结果 Determinism。

---

# 134. Performance Must Not Affect Result

同一 Run 在：

```text
fast machine
slow machine
```

只要没有 timeout/失败，业务结果必须相同。

---

# 135. No AI During Backtest Runtime

正式 V1 Backtest Runner 不在线调用：

```text
AI Provider
```

如果策略未来使用 AISnapshot：

```text
snapshot must be frozen input
```

而不是回放时重新问模型。

---

# 136. No Network Dependency

正式 deterministic replay 路径不应依赖：

```text
Binance network
AI network
external market API
```

Dataset/Rules/Snapshots 必须预先冻结。

---

# 137. Research Safety

Backtest 产生：

```text
research evidence
```

不能：

```text
activate Champion
submit Live Order
change production StrategyVersion
```

这些属于后续 Promotion workflow。

---

# 138. Observability

建议 metrics：

```text
qsp.backtest.run.started
qsp.backtest.run.completed
qsp.backtest.run.failed
qsp.backtest.run.cancelled
qsp.backtest.run.duration
qsp.backtest.run.processed_events
qsp.backtest.run.determinism_mismatch
```

---

# 139. Metric Cardinality

不要把：

```text
runId
strategyVersionId
datasetRevisionId
```

作为普通高基数 tag。

放结构化日志。

---

# 140. Structured Logs

至少：

```text
backtestRunId
definitionHash
strategyVersionId
datasetRevisionId
runtimeCodeRevision
phase
eventSequence
klineOpenTime
replayTime
status
failureCode
```

---

# 141. Error Codes

建议：

```text
BACKTEST_RUN_NOT_FOUND
BACKTEST_RUN_INVALID_STATE
BACKTEST_DEFINITION_INVALID
BACKTEST_RUNTIME_REVISION_MISSING
BACKTEST_DATASET_NOT_READY
BACKTEST_RANGE_INVALID
BACKTEST_WARMUP_INSUFFICIENT
BACKTEST_EXECUTION_MODEL_INVALID
BACKTEST_RULES_NOT_READY
BACKTEST_RUN_ALREADY_STARTED
BACKTEST_EVENT_OUT_OF_ORDER
BACKTEST_CLOCK_VIOLATION
BACKTEST_RESULT_INVARIANT_VIOLATION
BACKTEST_UNRESOLVED_EXECUTION
BACKTEST_CROSS_RUN_SCOPE_VIOLATION
BACKTEST_DETERMINISM_MISMATCH
BACKTEST_CANCELLED
```

---

# 142. Unit Test — Lifecycle

验证：

```text
CREATED → VALIDATING → READY → RUNNING → COMPLETED
```

非法 transition 被拒绝。

---

# 143. Validation Failure Test

Dataset not READY：

```text
VALIDATING → FAILED
```

且没有创建：

```text
Order/Fill/Position
```

---

# 144. Warm-Up Orchestration Test

验证：

```text
clock advances
indicators update
signal baseline advances
no TradingIntent
```

---

# 145. Evaluation Pipeline Test

一根 Kline：

```text
Indicator
→ Signal
→ Runtime
→ Decision
→ Intent
→ Fill
→ Portfolio
```

顺序正确。

---

# 146. SELL-Before-BUY Test

同一 Evaluation：

```text
existing Position SELL
new BUY candidate
```

初始 available 不够 BUY。

SELL 后释放资金。

断言：

```text
BUY becomes eligible
```

---

# 147. Stable Multi-SELL Test

多个 SELL 输入顺序随机。

Runner 必须按 stable position key 处理，结果一致。

---

# 148. Runtime Snapshot Test

同一 Runtime evaluation 中：

```text
all decisions
```

基于 evaluation-start Position/Portfolio context。

执行第一个 SELL 不改变已经产生的其它 StrategyDecision。

---

# 149. Business Block Continuation Test

BUY 因：

```text
NO_AVAILABLE_CAPITAL
```

被 BLOCKED。

Run：

```text
continues next Kline
```

不 FAILED。

---

# 150. Failure Test

制造：

```text
ReplayClock backward move
```

Run：

```text
FAILED
```

不能 COMPLETED。

---

# 151. Cancellation Test

请求 cancel。

Runner 完成当前安全 logical unit 后：

```text
CANCELLED
```

无半应用 Fill。

---

# 152. No Resume Test

FAILED Run：

```text
Start command rejected
```

Rerun 创建：

```text
new runId
```

---

# 153. Exact Rerun Test

同：

```text
definitionHash
runtime revision
```

重跑。

断言：

```text
same resultFingerprint
```

---

# 154. Different Fee Test

只改变：

```text
feeRate
```

必须：

```text
different definitionHash
```

通常也会不同 resultFingerprint。

---

# 155. Different Dataset Test

只改变：

```text
datasetRevision
```

必须：

```text
different definitionHash
```

---

# 156. Different Code Revision Test

只改变：

```text
runtimeCodeRevision
```

必须：

```text
different definitionHash
```

---

# 157. UUID Independence Test

让 Run A/B 使用不同：

```text
UUID
```

但业务输入相同。

normalized trace / result fingerprint：

```text
same
```

---

# 158. BigDecimal Canonical Test

```text
1.0
1.00
```

业务相同的 normalized numeric value 不产生 fingerprint 差异。

---

# 159. Unordered Collection Test

随机化 Position/Decision 原始集合迭代顺序。

stable processing 后：

```text
same fingerprint
```

---

# 160. Wall Clock Independence Test

同一 Run 在不同真实时间执行：

```text
same fingerprint
```

---

# 161. Open Position End Test

Run 结束仍有 OPEN Position。

断言：

```text
not force sold
ending equity includes unrealized valuation
COMPLETED allowed
```

---

# 162. Pending Execution End Test

人为留下：

```text
unresolved reservation/order
```

Finalizer：

```text
fails run
```

---

# 163. Completion Atomicity Test

如果写：

```text
summary/fingerprint
```

失败，不得出现：

```text
status COMPLETED but no fingerprint
```

---

# 164. Run Isolation Integration Test

并行 Run A/B：

```text
same Strategy/Dataset
different initial capital
```

确保所有：

```text
Portfolio
Position
Order
Fill
SignalState
```

不串线。

---

# 165. Determinism Regression Test

准备一个固定小 Dataset fixture。

CI 每次：

```text
run same frozen test definition
```

比较：

```text
expected resultFingerprint
```

这是关键回归测试。

---

# 166. Fingerprint Update Discipline

如果有意改变正式策略/执行语义导致 fingerprint 变化：

```text
must update runtime semantics/version and test expectation deliberately
```

不能随手改 golden hash。

---

# 167. PostgreSQL Testcontainers

至少覆盖：

```text
run lifecycle
optimistic locking
single start
run scoping
progress
summary
terminal state
rerun
fingerprint persistence
```

---

# 168. Architecture Test

必须保证：

```text
backtest
```

只通过公开 contracts 使用：

```text
market
strategy
trading
portfolio
```

不能访问其它模块 `internal` repository。

---

# 169. Implementation Tasks

## Task 1 — Implement BacktestRunDefinition

冻结全部输入并生成：

```text
definitionHash
```

## Task 2 — Implement BacktestRun Aggregate

状态机、失败、取消、完成。

## Task 3 — Implement Preflight Validator

一次性检查 Strategy/Dataset/Execution/Portfolio/Rules。

## Task 4 — Implement BacktestRuntimeFactory

构造完全隔离的 run-local runtime。

## Task 5 — Implement Warm-Up Orchestration

建立 Indicator/Signal baseline，不交易。

## Task 6 — Implement BacktestEventProcessor

按 canonical pipeline 处理一根 Kline。

## Task 7 — Implement Stable Decision Processing

固定：

```text
SELL → BUY → non-execution
```

并定义 stable action order。

## Task 8 — Implement Progress / Cancellation

安全边界取消。

## Task 9 — Implement Finalizer

检查完整性、开放持仓 valuation、summary、fingerprint。

## Task 10 — Implement Trace Normalizer / Fingerprint

支持 deterministic comparison。

## Task 11 — Implement Rerun / Compare

Exact definition clone + result comparison。

## Task 12 — Implement Persistence / API / Observability

Flyway + jOOQ + application API + metrics/logs。

## Task 13 — Add Tests

重点覆盖：

```text
lifecycle
warm-up
ordering
SELL-before-BUY
failure
cancellation
run isolation
fingerprint
wall-clock independence
golden determinism
```

---

# 170. Acceptance Criteria

完成本规格后必须满足：

1. BacktestRun 是 first-class aggregate。
2. RunDefinition 与 Run lifecycle 分离。
3. RunDefinition immutable。
4. StrategyVersion 被冻结引用。
5. ConfigSnapshot 被冻结引用。
6. RuntimeCodeRevision 被记录。
7. DatasetRevision 被冻结引用。
8. Evaluation range 被记录。
9. Warm-up range 被记录。
10. InitialPortfolioDefinition 被记录。
11. ExecutionModelSnapshot 被记录。
12. TradingRulesRevision 被记录。
13. ClockModel 被记录。
14. Signal initialization policy 被记录。
15. RandomSeed 字段存在，即使 V1 可为空。
16. DefinitionHash 使用 canonical SHA-256。
17. CREATED/VALIDATING/READY/RUNNING/COMPLETED/FAILED/CANCELLED 状态明确。
18. Terminal state 不可恢复到 RUNNING。
19. 正式 Run 有 Preflight Validation。
20. DRAFT StrategyVersion 默认不能正式运行。
21. Dataset 必须 READY。
22. Warm-up 必须充分。
23. ExecutionModel 必须有效。
24. Initial capital 配置化。
25. V1 初始 Portfolio flat。
26. Run 固定 BACKTEST mode。
27. 每 Run 有独立 ReplayClock。
28. 每 Run 有独立 SignalState。
29. 每 Run 有独立 Portfolio。
30. 每 Run 有独立 Positions。
31. 每 Run 有独立 Orders/Fills。
32. 只读 immutable snapshots 可以共享。
33. Warm-up 不产生 TradingIntent。
34. Warm-up 建立 Signal baseline。
35. Evaluation phase 执行完整正式 pipeline。
36. Pipeline ordering 固定。
37. Kline N 的执行在 N+1 evaluation 前应用完成。
38. Runtime 先一次性产生 immutable result。
39. 同一 result 的动作按 stable order 处理。
40. V1 同一 event SELL 先于 BUY。
41. 多 SELL 有 deterministic order。
42. 同一 event SELL 释放的资金可供后续 BUY。
43. Runner 验证 max one BUY invariant。
44. Eligibility 在执行时 authoritative recheck。
45. Expected business block 不导致 Run FAILED。
46. Unexpected invariant violation 导致 FAILED。
47. FAILED Run 不原地 resume。
48. CANCELLED Run 不原地 resume。
49. Rerun 创建新 runId。
50. Exact Rerun 保持相同 definitionHash。
51. 当前 runtime revision 不匹配时不得假称 exact reproduction。
52. Determinism 不要求 UUID 相同。
53. 定义 NormalizedBacktestTrace。
54. Trace 排除随机 identity。
55. Trace 排除 wall-clock processing metadata。
56. Trace 包含业务 Event Time。
57. Position 有 deterministic logical comparison key。
58. Order 有 deterministic logical comparison key。
59. ResultFingerprint 使用 canonical normalized trace。
60. Fingerprint 有 schema version。
61. Fingerprint 不只基于 final equity。
62. 可比较两个 Run 的 definitionHash。
63. 可比较两个 Run 的 resultFingerprint。
64. 开发环境可定位 first divergence。
65. COMPLETED 前所有 evaluation Kline 已处理。
66. COMPLETED 前没有 unresolved execution。
67. COMPLETED 前 Portfolio invariant 通过。
68. V1 end-of-run 不强制平仓。
69. Open Position 用最后 valuation 计入 Ending Equity。
70. 正常 COMPLETED 不应有悬空 reservation。
71. 正常 V1 COMPLETED 不应有 pending Order。
72. Summary 是 derived data。
73. Completion summary + fingerprint + COMPLETED 原子落库。
74. Progress 不影响业务结果。
75. Cancellation 在安全边界执行。
76. 一个 runId 只能启动一个 Runner。
77. 不同 Run 可并行。
78. 单 Run V1 sequential。
79. Runner 不使用隐藏 global mutable state。
80. Business ordering 不依赖 HashMap/HashSet。
81. Business ordering 不依赖 createdAt。
82. BigDecimal fingerprint canonicalization 稳定。
83. JSON fingerprint canonicalization 稳定。
84. ReasonCode 而非本地化 message 进入 normalized trace。
85. Backtest runtime 不在线调用 AI。
86. Backtest runtime 不依赖 Binance network。
87. Backtest 不能产生 Live Order。
88. Lifecycle Test 通过。
89. Validation Failure Test 通过。
90. Warm-Up Test 通过。
91. Evaluation Pipeline Test 通过。
92. SELL-Before-BUY Test 通过。
93. Stable Multi-SELL Test 通过。
94. Business Block Continuation Test 通过。
95. Failure Test 通过。
96. Cancellation Test 通过。
97. No Resume Test 通过。
98. Exact Rerun Test 通过。
99. Different Fee DefinitionHash Test 通过。
100. Different Dataset DefinitionHash Test 通过。
101. Different Code Revision DefinitionHash Test 通过。
102. UUID Independence Test 通过。
103. BigDecimal Canonical Test 通过。
104. Unordered Collection Test 通过。
105. Wall Clock Independence Test 通过。
106. Open Position End Test 通过。
107. Pending Execution End Test 通过。
108. Completion Atomicity Test 通过。
109. Parallel Run Isolation Test 通过。
110. Golden Determinism Regression Test 通过。
111. PostgreSQL Testcontainers 测试通过。
112. Spring Modulith Architecture Test 通过。
113. `mvn test` / `mvn verify` 通过。

---

# 171. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

BacktestRunDefinition:
- ...

Definition hash:
- ...

BacktestRun lifecycle:
- ...

Preflight validation:
- ...

Run isolation:
- ...

Warm-up orchestration:
- ...

Evaluation pipeline:
- ...

Decision processing order:
- SELL first
- BUY second
- stable action ordering

Progress / cancellation:
- ...

Failure / rerun:
- ...

Finalization:
- ...

Normalized trace:
- ...

Result fingerprint:
- ...

Run comparison:
- ...

Persistence / API:
- ...

Tests:
- ...

Golden determinism fingerprint:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-06D:
- Backtest performance metrics
- evaluator
- report model

Deferred to Experiment:
- candidate parameter sweeps
- ranking/evaluation workflow

Deferred to Walk-Forward:
- train/validation/forward segmentation

TODO:
- ...

Blockers:
- ...
```

---

# 172. Final Constraint

正式 Backtest 必须满足：

```text
Frozen Definition
+ Immutable Dataset
+ Replay Clock
+ Deterministic Strategy Runtime
+ Deterministic Execution Model
+ Isolated Portfolio
+ Stable Processing Order
=
Reproducible Business Trace
```

V1 canonical event semantics 固定为：

```text
Kline N closes
→ ReplayClock = N.closeTime
→ Indicator
→ Signal / Edge
→ Runtime evaluates all Positions once
→ immutable StrategyEvaluationResult
→ persist Decisions
→ process SELL actions in stable order
→ apply Fill / Portfolio / PnL
→ process BUY action
→ apply Fill / Portfolio / PnL
→ finalize event
→ Kline N+1
```

其中同一 Kline 的 SELL 所释放资本：

```text
may be used by the subsequent BUY
```

这是正式 V1 Runner 语义，不能由实现偶然决定。

Run 结束时：

```text
do not force liquidate open Positions
```

而是按最后正式 valuation 计算 Ending Equity。

最终，一个 COMPLETED Run 必须同时拥有：

```text
immutable definition
complete audit trail
completion summary
resultFingerprint
```

并且：

```text
same definition
+ same runtime revision
→ same normalized business trace
→ same resultFingerprint
```

如果这一条件无法成立，该 Backtest 不能作为 Experiment、Walk-Forward、Shadow 或 AI Strategy Evolution 的可信研究基础。
