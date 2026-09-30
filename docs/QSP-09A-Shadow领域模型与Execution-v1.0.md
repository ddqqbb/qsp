# QSP-09A Shadow 领域模型与 Execution v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `shadow`\
> **Capability**: Shadow Campaign / Shadow Run / Real-Time Observation /
> Simulated Execution\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-03E-Market数据恢复与Readiness-v1.0.md` -
> `QSP-04A-Strategy-Runtime核心模型-v1.0.md` -
> `QSP-04B-Indicator可插拔计算框架-v1.0.md` -
> `QSP-04C-Signal与Signal-Edge-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md` -
> `QSP-05A-Portfolio与资金模型-v1.0.md` -
> `QSP-05B-独立Position生命周期-v1.0.md` -
> `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md` -
> `QSP-05D-Order-Fill与手续费模型-v1.0.md` -
> `QSP-05E-Paper-Execution-v1.0.md` -
> `QSP-05F-PnL与Profit-Exit-v1.0.md` -
> `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

Backtest / Walk-Forward 回答的是：

``` text
在冻结历史数据上，
这个 StrategyVersion / selection policy
过去会发生什么？
```

Shadow 回答的是：

``` text
在策略不可再看到未来数据之后，
让冻结的 StrategyVersion
持续消费真实到达的市场数据，
但不产生真实交易副作用，
它会如何决策、如何模拟成交、如何管理虚拟仓位？
```

09A 正式定义：

``` text
Walk-Forward / Research Candidate
→ Shadow Admission
→ immutable ShadowCampaign
→ isolated ShadowRun
→ live Market closed Kline
→ Indicator
→ Signal
→ Strategy Runtime
→ TradingIntent
→ TradeEligibility
→ ShadowExecutionGateway
→ simulated Order / Fill
→ virtual Position / Portfolio
→ immutable Shadow execution facts
```

核心目标：

> **Shadow
> 必须复用生产策略链路，同时彻底隔离真实账户与真实下单副作用；它是"前向实时观察 +
> 模拟执行"，不是历史回放，也不是 Live Trading。**

------------------------------------------------------------------------

# 2. Core Invariants

必须始终成立：

``` text
Shadow ≠ Backtest
Shadow ≠ Paper Session
Shadow ≠ Live Trading
Shadow ≠ Historical Replay
Shadow ≠ Champion Promotion
```

以及：

``` text
StrategyDecision
≠ TradingIntent
≠ TradeEligibility
≠ ExecutionRequest
≠ Order
≠ Fill
≠ Position
```

Shadow 不创建新的平行交易领域模型。

它复用 QSP 已有：

``` text
Strategy Runtime
Indicator
Signal
Signal Edge
TradingIntent
TradeEligibility
Order
Fill
Position
Portfolio
PnL
ExitPolicy
```

只在以下方面增加 Shadow 语义：

``` text
real-time forward observation
run isolation
campaign fairness
simulated execution
observation source/quality
shadow lifecycle
shadow execution identity
```

------------------------------------------------------------------------

# 3. Scope

本规格正式定义：

``` text
ShadowCampaign
ShadowRun
ShadowAdmission
Campaign member freeze
Comparator semantics
ShadowExecutionModelSnapshot
Shadow virtual Portfolio isolation
Shadow warm-up
Shadow effective start
Shadow termination
real-time closed-Kline consumption
recovery-backfill handling
observation source
observation quality
Signal State scope
StrategyEvaluation scope
TradeEligibility behavior in SHADOW
ShadowExecutionGateway
simulated fee/slippage
Order/Fill semantics
Position lifecycle reuse
campaign fan-out
event idempotency
run/campaign lifecycle
failure isolation
stop/finalization
execution facts and hashes
persistence
public API
frontend projection
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

09A 不定义：

``` text
Shadow performance metrics
Shadow-vs-Comparator statistical evaluation
Shadow promotion score
Promotion Gate
Champion replacement
Live private-account reconciliation
Live Order submission
Live Fill reconciliation
exchange user-data stream
AI mutation
AI promotion
adaptive parameter tuning during Shadow
candidate addition after Campaign starts
historical Shadow reconstruction as formal evidence
multi-symbol Shadow portfolio
order-book execution simulation
tick-level execution simulation
limit-order touch model
liquidity participation model
partial-fill model
market-impact model
```

Shadow Metrics / Promotion Evidence 在后续规格定义。

------------------------------------------------------------------------

# 5. Shadow Is Forward-Only Research

正式 Shadow evidence 的关键性质：

``` text
StrategyVersion frozen before observation
ConfigSnapshot frozen before observation
ExecutionModel frozen before observation
Campaign membership frozen before observation
Market events arrive after admission
```

因此 Shadow 不允许：

``` text
run today
then load last month's historical candles
and call that Shadow
```

那是 Backtest / Replay。

------------------------------------------------------------------------

# 6. Formal Shadow Time Boundary

Shadow Campaign 有：

``` text
requestedStartAt
effectiveStartAt
```

`requestedStartAt` 是用户/研究计划希望开始的时间。

`effectiveStartAt` 是所有 member run 真正开始接受正式 Shadow observation
的统一事件时间边界。

正式 evidence 只从：

``` text
effectiveStartAt
```

开始。

------------------------------------------------------------------------

# 7. No Retroactive Formal Start

如果 Campaign 在：

``` text
2026-09-29T10:00Z
```

才完成 admission，则不能把：

``` text
effectiveStartAt
```

设成：

``` text
2026-09-28T00:00Z
```

并补跑历史数据冒充 Shadow。

------------------------------------------------------------------------

# 8. Market Source

V1 Shadow 只消费：

``` text
market
```

模块提供的真实市场数据管道。

初始交易场景：

``` text
Binance Spot
BTCUSDT
15m closed Kline
```

但 Shadow domain 不依赖 Binance DTO。

------------------------------------------------------------------------

# 9. Closed Kline Rule

正式策略阶段仍然只消费：

``` text
closed Kline
```

即保持 Market 既有原则：

``` text
open candle
→ may display/cache

closed candle
→ may trigger formal strategy evaluation
```

------------------------------------------------------------------------

# 10. Shadow Does Not Require Private Exchange API

Shadow：

``` text
does not query exchange account
does not submit exchange order
does not cancel exchange order
does not consume private Fill stream
does not require API trading key
```

公共行情来源仍可来自交易所 Market Gateway。

------------------------------------------------------------------------

# 11. ShadowCampaign

`ShadowCampaign` 是同一前向观察条件下的一组 Shadow Runs。

建议：

``` text
ShadowCampaign
├── shadowCampaignId
├── name
├── description
├── symbol
├── interval
├── requestedStartAt
├── effectiveStartAt nullable
├── terminationDefinition
├── initialPortfolioDefinitionId
├── executionModelSnapshotId
├── comparatorDefinition nullable
├── admissionDefinition
├── status
├── campaignDefinitionHash
├── campaignExecutionHash nullable
├── createdAt
├── startedAt nullable
├── completedAt nullable
└── rowVersion
```

------------------------------------------------------------------------

# 12. Why Campaign Exists

如果分别独立启动 Candidate A、B、C：

``` text
A sees Monday–Friday
B sees Tuesday–Saturday
C sees Wednesday–Sunday
```

则后续比较存在不同 observation window。

Campaign 用于固定：

``` text
same symbol
same interval
same effective start
same termination
same initial virtual capital
same execution model
same accepted market event sequence
```

------------------------------------------------------------------------

# 13. Campaign Member

建议：

``` text
ShadowCampaignMember
├── shadowCampaignId
├── memberOrdinal
├── role
├── strategyId
├── strategyVersionId
├── configSnapshotId
├── strategyDefinitionHash
├── configHash
├── candidateDefinitionHash nullable
├── sourceResearchEvidenceId nullable
└── memberHash
```

------------------------------------------------------------------------

# 14. Member Role

V1：

``` text
CANDIDATE
COMPARATOR
```

Campaign：

``` text
1..N CANDIDATE
0..1 COMPARATOR
```

------------------------------------------------------------------------

# 15. Comparator Is Optional

第一次建立策略时可能没有现任 Champion。

因此：

``` text
COMPARATOR
```

允许不存在。

没有 Comparator 时，09A 仍可正常运行 Shadow。

后续评价必须明确：

``` text
no comparator configured
```

而不是自动找一个当前 Champion。

------------------------------------------------------------------------

# 16. Comparator Is Frozen

如果 Campaign 创建时选择：

``` text
StrategyVersion X
```

作为 Comparator，则整个 Campaign 都绑定 X。

即使运行期间系统 Champion 从：

``` text
X → Y
```

Campaign Comparator 仍然是 X。

------------------------------------------------------------------------

# 17. Do Not Compare Against Actual Live Fills in 09A

V1 Comparator 使用：

``` text
same Shadow simulation semantics
```

而不是：

``` text
current Champion's actual Live Order/Fill
```

原因：

``` text
actual Live fill
```

受真实账户余额、其他仓位、网络、交易所延迟、真实手续费资产等影响。

这与 Candidate 的虚拟 Shadow execution 不属于同一执行条件。

------------------------------------------------------------------------

# 18. Campaign Membership Freeze

允许在：

``` text
CREATED
VALIDATING
```

修改成员。

一旦 Campaign：

``` text
READY
```

其正式成员集合必须冻结。

一旦：

``` text
RUNNING
```

绝对禁止新增/删除/替换成员。

------------------------------------------------------------------------

# 19. Late Candidate Requires New Campaign

Campaign 已 RUNNING 后出现 Candidate D：

``` text
do not append D
```

必须：

``` text
create new ShadowCampaign
```

避免不同 observation window 被误认为公平对比。

------------------------------------------------------------------------

# 20. ShadowRun

每个 Campaign Member 对应一个独立：

``` text
ShadowRun
```

建议：

``` text
ShadowRun
├── shadowRunId
├── shadowCampaignId
├── memberOrdinal
├── role
├── strategyVersionId
├── configSnapshotId
├── executionMode
├── virtualPortfolioId
├── status
├── effectiveStartAt nullable
├── effectiveEndAt nullable
├── acceptedObservationCount
├── realtimeObservationCount
├── recoveryObservationCount
├── firstObservationAt nullable
├── lastObservationAt nullable
├── finalMarketReference nullable
├── runExecutionHash nullable
├── failureCode nullable
├── failureMessage nullable
├── createdAt
├── startedAt nullable
├── completedAt nullable
└── rowVersion
```

固定：

``` text
executionMode = SHADOW
```

------------------------------------------------------------------------

# 21. One Member One Run

V1：

``` text
one Campaign Member
→ exactly one ShadowRun
```

同一 member 需要重新观察：

``` text
new Campaign
```

或未来定义新的 retry generation。

不覆盖旧 Run。

------------------------------------------------------------------------

# 22. ShadowRun Isolation

每个 Run 必须独立拥有：

``` text
Virtual Portfolio
Positions
CapitalReservations
Signal State
StrategyEvaluations
TradingIntents
Orders
Fills
PnL
Execution idempotency state
```

禁止 Candidate A 看到 Candidate B 的：

``` text
availableCapital
Position
SignalState
Order
Fill
```

------------------------------------------------------------------------

# 23. Initial Virtual Portfolio

所有 Campaign Member 使用相同：

``` text
InitialPortfolioDefinition
```

例如：

``` text
initialCapital = 20,000 USDT
maxActivePositions = 10
defaultOrderBudget = 2,000 USDT
```

具体值仍来自 frozen config，不在 Shadow 硬编码。

------------------------------------------------------------------------

# 24. Shadow Portfolio Is Not Live Portfolio

必须明确：

``` text
Shadow Virtual Portfolio
≠ Live Portfolio
≠ Exchange Account
```

Shadow BUY 不减少真实 USDT。

Shadow SELL 不出售真实 BTC。

------------------------------------------------------------------------

# 25. Portfolio Scope

建议所有 Portfolio API 支持：

``` text
PortfolioScope
├── executionMode
└── runScopeId
```

Shadow：

``` text
executionMode = SHADOW
runScopeId = shadowRunId
```

------------------------------------------------------------------------

# 26. StrategyVersion Eligibility

CANDIDATE member V1 必须绑定：

``` text
StrategyVersion.status = SHADOW
```

或由 admission transaction 正式从：

``` text
CANDIDATE → SHADOW
```

后再进入 READY Campaign。

不得让：

``` text
DRAFT
```

直接进入正式 Shadow。

------------------------------------------------------------------------

# 27. Comparator StrategyVersion

Comparator 通常可以是：

``` text
CHAMPION
```

V1 允许已冻结且可执行的：

``` text
CHAMPION
SHADOW
```

作为显式 Comparator。

不得在 Campaign RUNNING 后动态解析"当前 Champion"。

------------------------------------------------------------------------

# 28. Shadow Does Not Promote Version

进入 Shadow：

``` text
CANDIDATE → SHADOW
```

是生命周期阶段变化。

但 Shadow 完成不自动：

``` text
SHADOW → CHAMPION
```

------------------------------------------------------------------------

# 29. Open Historical Positions Are Not Imported

ShadowRun 创建时：

``` text
virtual Portfolio starts from its InitialPortfolioDefinition
```

不得复制：

``` text
Live open positions
Paper open positions
another ShadowRun positions
Backtest final positions
```

------------------------------------------------------------------------

# 30. Shadow Admission

建议：

``` text
ShadowAdmission
├── shadowAdmissionId
├── shadowCampaignId
├── status
├── checks
├── admittedAt nullable
├── admissionHash
└── immutable
```

------------------------------------------------------------------------

# 31. Admission Purpose

Admission 只回答：

``` text
这个冻结 Campaign 是否具备开始前向 Shadow observation 的工程前提？
```

不回答：

``` text
这个 Candidate 是否足够好？
```

------------------------------------------------------------------------

# 32. Admission Checks

至少检查：

``` text
Campaign definition valid
members non-empty
member identities unique
StrategyVersions immutable
ConfigSnapshots immutable
candidate statuses eligible
Comparator eligible if configured
symbol/interval supported
IndicatorRequirements resolvable
warm-up requirements resolvable
Market configuration exists
InitialPortfolioDefinition valid
ShadowExecutionModelSnapshot valid
SymbolTradingRules available
no Live side-effect adapter reachable from Shadow
termination definition valid
campaignDefinitionHash valid
```

------------------------------------------------------------------------

# 33. Research Evidence Reference

Campaign Member 可以保存：

``` text
sourceResearchEvidenceId
```

例如指向：

``` text
WalkForward OOS Aggregate
WalkForward Robustness Evaluation
```

但 09A 不规定：

``` text
必须 PASS 才能 Shadow
```

该门槛属于后续 Promotion / Research policy。

------------------------------------------------------------------------

# 34. No AI Admission Override

AI 可以生成研究建议。

AI 不得：

``` text
bypass invalid Campaign definition
force DRAFT into Shadow
modify frozen member
enable Live execution
```

------------------------------------------------------------------------

# 35. Campaign Definition Hash

至少覆盖：

``` text
symbol
interval
requestedStartAt policy
terminationDefinition
initialPortfolioDefinition hash
executionModelSnapshot hash
ordered frozen members
comparator identity if any
warmup policy
observation policy
schemaVersion
```

不包含：

``` text
createdAt
UUID
machine name
thread
```

------------------------------------------------------------------------

# 36. Member Ordering

成员顺序必须确定性。

推荐：

``` text
role
then candidateDefinitionHash / strategyDefinitionHash
then strategyVersionId only as final identity field
```

Campaign 创建后保存：

``` text
memberOrdinal
```

并纳入 definition hash。

------------------------------------------------------------------------

# 37. Campaign Lifecycle

V1：

``` text
CREATED
VALIDATING
READY
RUNNING
STOPPING
COMPLETED
FAILED
CANCELLED
```

------------------------------------------------------------------------

# 38. CREATED

允许：

``` text
edit Campaign definition
add/remove members
change execution model
change termination definition
```

------------------------------------------------------------------------

# 39. VALIDATING

正在执行：

``` text
admission validation
warm-up availability validation
market/symbol rules validation
```

------------------------------------------------------------------------

# 40. READY

表示：

``` text
definition frozen
admission passed
members frozen
waiting for activation
```

READY 不代表已经产生 Shadow evidence。

------------------------------------------------------------------------

# 41. RUNNING

表示：

``` text
effectiveStartAt established
formal observation events are being accepted
```

------------------------------------------------------------------------

# 42. STOPPING

停止接收新的正式 observation。

完成当前已开始的原子事件处理/持久化。

不启动新的策略事件。

------------------------------------------------------------------------

# 43. COMPLETED

表示：

``` text
termination condition reached
all member runs finalized successfully
execution hashes frozen
```

------------------------------------------------------------------------

# 44. FAILED

用于：

``` text
campaign orchestration invariant failure
member system failure preventing fair campaign completion
comparator failure when configured
source event integrity failure
unrecoverable persistence failure
```

业务上的：

``` text
HOLD
NO_ACTION
TradeEligibility rejection
no capital
no trade
```

不是 Campaign failure。

------------------------------------------------------------------------

# 45. CANCELLED

用于 Campaign 尚未正式开始 observation 前被取消。

如果已经 RUNNING 后用户要求正常结束：

``` text
STOPPING → COMPLETED
```

并记录：

``` text
terminationReason = MANUAL_STOP
```

------------------------------------------------------------------------

# 46. ShadowRun Lifecycle

建议：

``` text
CREATED
WARMING_UP
READY
RUNNING
STOPPING
COMPLETED
FAILED
CANCELLED
```

所有 Campaign member 必须在统一 activation 前 READY。

------------------------------------------------------------------------

# 47. Campaign Failure Policy

V1 公平性优先：

如果任一正式 member Run 出现不可恢复：

``` text
FAILED
```

则 Campaign 进入：

``` text
STOPPING
→ FAILED
```

其他已产生 facts 保留用于 diagnostics。

但不能把剩余部分称为完整公平 Campaign。

------------------------------------------------------------------------

# 48. Business Rejection Does Not Fail Run

例如：

``` text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
PROFIT_NOT_ELIGIBLE
EXCHANGE_FILTER_REJECTED
```

这些都是正常研究事实。

Run 继续。

------------------------------------------------------------------------

# 49. Shadow Termination Definition

建议：

``` text
ShadowTerminationDefinition
├── type
├── endTimeExclusive nullable
├── closedObservationCount nullable
└── definitionHash
```

------------------------------------------------------------------------

# 50. Termination Type

V1：

``` text
MANUAL
END_TIME
CLOSED_OBSERVATION_COUNT
```

------------------------------------------------------------------------

# 51. END_TIME

正式 observation 范围：

``` text
effectiveStartAt <= kline.closeTime < endTimeExclusive
```

当下一个 Kline：

``` text
closeTime >= endTimeExclusive
```

时，不处理为正式 observation，并开始 finalization。

------------------------------------------------------------------------

# 52. CLOSED_OBSERVATION_COUNT

所有 member 共享相同 accepted campaign event sequence。

达到：

``` text
N
```

个正式 closed-Kline observations 后停止。

------------------------------------------------------------------------

# 53. MANUAL

用户显式停止时：

``` text
finish current atomic observation if already claimed
do not claim next observation
```

以最后完整处理的 campaign event 为终点。

------------------------------------------------------------------------

# 54. Termination Does Not Force Liquidation

Shadow 结束时默认：

``` text
do not synthesize SELL
do not force-close open Positions
```

开放仓位保留为最终虚拟状态。

后续 metrics 使用最后 accepted closed-Kline mark 估值。

------------------------------------------------------------------------

# 55. Why No Forced Liquidation

强制平仓会加入一个并非策略产生的退出动作。

因此默认：

``` text
open Position remains open at Shadow end
```

如未来需要 liquidation model，必须显式版本化。

------------------------------------------------------------------------

# 56. Warm-Up Required

正式 Shadow V1 必须在 effective start 前完成：

``` text
Indicator warm-up
Signal baseline establishment
```

不能让第一个 live observation 因历史窗口不足而随机表现为冷启动。

------------------------------------------------------------------------

# 57. Warm-Up Bars

每个 StrategyVersion 根据：

``` text
IndicatorRequirements
IndicatorCalculator.minimumBarsRequired(...)
```

计算需求。

Campaign 使用：

``` text
max(required warm-up across all members)
```

准备共享历史 closed Klines。

------------------------------------------------------------------------

# 58. Warm-Up Data Source

Warm-up 可以从：

``` text
QSP Market Store
Binance REST historical gap/history via Market API
```

取得。

必须归一化为：

``` text
MarketKline
```

语义。

Shadow 模块不得读取 Binance DTO。

------------------------------------------------------------------------

# 59. Warm-Up Is Not Shadow Evidence

Warm-up Klines：

``` text
may update Indicator state
may establish Signal baseline
must not create TradingIntent
must not create Shadow Order
must not create Shadow Fill
must not count toward observation duration
must not count toward Shadow metrics
```

------------------------------------------------------------------------

# 60. Warm-Up Signal Edge

Warm-up 可以让最终 SignalState 成为：

``` text
RED
GREEN
NEUTRAL
```

但 warm-up 内 edge 不产生交易。

第一正式 Shadow Kline 的 edge：

``` text
relative to final warm-up SignalState
```

------------------------------------------------------------------------

# 61. Example

Warm-up final：

``` text
RED
```

第一正式 Shadow Kline：

``` text
GREEN
```

则：

``` text
RED → GREEN
= BUY_TRIGGER
```

允许产生正式 Shadow BUY Decision。

------------------------------------------------------------------------

# 62. Initial GREEN Does Not Auto-Buy Without Baseline Edge

如果 warm-up final 已是：

``` text
GREEN
```

第一正式 Kline仍是 GREEN：

``` text
GREEN → GREEN
= NONE
```

不能因为 Campaign 刚开始就自动 BUY。

------------------------------------------------------------------------

# 63. Warm-Up Failure

任一 member：

``` text
required indicators cannot become READY
```

则 Campaign 不进入 READY/RUNNING。

Reason：

``` text
SHADOW_WARMUP_INSUFFICIENT
```

------------------------------------------------------------------------

# 64. Effective Start

Campaign READY 后，不立即用 wall clock 直接开始策略。

正式 start 在第一个符合条件的：

``` text
closed MarketKline
```

到达时建立。

该 Kline 必须：

``` text
symbol matches
interval matches
closed = true
closeTime >= requestedStartAt
Market event accepted
```

------------------------------------------------------------------------

# 65. Shared Effective Start

所有 member：

``` text
effectiveStartAt
```

必须相同。

不能：

``` text
Candidate A starts on Kline N
Candidate B starts on Kline N+1
```

------------------------------------------------------------------------

# 66. Market Readiness At Activation

正式 activation 要求：

``` text
MarketReadiness = READY
```

如果 requestedStartAt 已到但 Market 仍恢复中：

``` text
Campaign remains READY
```

等待可接受的正式 activation event。

------------------------------------------------------------------------

# 67. Delayed Activation Is Audited

保存：

``` text
requestedStartAt
effectiveStartAt
activationDelay
activationReason
```

但 `activationDelay` 不参与策略经济计算。

------------------------------------------------------------------------

# 68. Observation Event

Campaign 接受的每个正式 Market Kline 映射为：

``` text
ShadowObservationEvent
```

建议：

``` text
ShadowObservationEvent
├── shadowCampaignId
├── campaignSequence
├── symbol
├── interval
├── klineOpenTime
├── klineCloseTime
├── marketKlineRevision
├── marketKlineHash
├── source
├── quality
├── acceptedAt
└── observationEventHash
```

------------------------------------------------------------------------

# 69. Observation Source

V1：

``` text
REALTIME
RECOVERY_BACKFILL
```

------------------------------------------------------------------------

# 70. REALTIME

Kline 在正常 Market WebSocket/normal live pipeline 中按预期到达。

------------------------------------------------------------------------

# 71. RECOVERY_BACKFILL

QSP 发生断线/恢复后，Market 模块通过 REST gap-fill 等机制补回已经关闭的
Kline。

Shadow 允许按事件时间顺序处理，以恢复策略状态连续性。

但必须明确标记：

``` text
RECOVERY_BACKFILL
```

------------------------------------------------------------------------

# 72. Recovery Backfill Is Not Hidden

不能把 backfilled Kline 伪装成：

``` text
REALTIME
```

后续 Shadow Metrics 必须能够计算：

``` text
realtime coverage
recovery coverage
```

------------------------------------------------------------------------

# 73. Why Process Recovery Backfill

如果直接跳过：

``` text
missing Kline
```

会破坏：

``` text
Indicator state
Signal state
Position exit evaluation
```

因此 V1：

``` text
process recovered closed Klines
but mark provenance
```

------------------------------------------------------------------------

# 74. Recovery Backfill Is Still Not Historical Shadow Reconstruction

允许的是：

``` text
Campaign already RUNNING
→ temporary Market disconnect
→ recover missing events
```

禁止的是：

``` text
Campaign created after the period
→ bulk load past month
→ call it Shadow
```

------------------------------------------------------------------------

# 75. Observation Quality

建议：

``` text
HEALTHY
RECOVERED
DELAYED
INCONSISTENT
```

正式 accepted event：

``` text
HEALTHY
RECOVERED
DELAYED
```

可以处理。

`INCONSISTENT`：

``` text
must not silently process as normal
```

应触发 Campaign failure / operator investigation。

------------------------------------------------------------------------

# 76. Quality Derivation

Shadow 不重新发明 MarketDataQuality。

它从：

``` text
MarketDataQuality
MarketConnectionState
Market event provenance
receivedAt vs closeTime
```

映射为 Shadow observation quality。

------------------------------------------------------------------------

# 77. Delay Threshold Is Configured

如果需要把：

``` text
REALTIME
```

细分为：

``` text
HEALTHY / DELAYED
```

阈值必须来自 frozen：

``` text
ShadowObservationPolicy
```

不得硬编码在业务逻辑。

------------------------------------------------------------------------

# 78. Observation Policy

建议：

``` text
ShadowObservationPolicy
├── warmupPolicy
├── recoveryPolicy
├── delayedEventThreshold
├── outOfOrderPolicy
├── duplicatePolicy
└── policyHash
```

V1 固定核心语义：

``` text
warmup required
recovery backfill accepted and marked
duplicate ignored idempotently
stale out-of-order rejected
future retroactive campaign reconstruction forbidden
```

------------------------------------------------------------------------

# 79. Campaign Event Sequence

正式 accepted observations 生成严格单调：

``` text
campaignSequence = 1, 2, 3, ...
```

所有 member 必须处理相同 sequence。

------------------------------------------------------------------------

# 80. Event Ordering

按：

``` text
klineOpenTime ASC
```

处理。

同 symbol/interval 不允许两个不同正式 Kline 占同一：

``` text
openTime
```

------------------------------------------------------------------------

# 81. Duplicate Kline

相同：

``` text
symbol
interval
openTime
revision/content
```

重复到达：

``` text
do not create new campaignSequence
do not reevaluate Strategy
do not create duplicate Intent
```

------------------------------------------------------------------------

# 82. Revised Kline After Acceptance

如果已经接受并处理的 closed Kline 后出现不同内容 revision：

``` text
do not silently rewrite Shadow history
```

V1：

``` text
SHADOW_ACCEPTED_KLINE_REVISION_CONFLICT
→ Campaign FAILED
```

保留原 facts 供审计。

------------------------------------------------------------------------

# 83. Out-of-Order Event

若收到：

``` text
klineOpenTime < lastAcceptedKlineOpenTime
```

且不是已知 duplicate：

``` text
reject as stale
```

如果说明存在未处理 gap：

``` text
delegate Market recovery
```

不得让 Signal State 倒退。

------------------------------------------------------------------------

# 84. Gap Detection

如果固定 interval 下：

``` text
next.openTime
!= previous.openTime + interval
```

Campaign 不直接跨过 gap 正常执行。

进入：

``` text
WAITING_FOR_RECOVERY
```

的 orchestration state 可作为内部状态。

Market recovery 补齐后再按序继续。

------------------------------------------------------------------------

# 85. No New Observation Across Unresolved Gap

gap 未恢复时：

``` text
do not process later Kline
```

避免 Indicator/Signal state 在缺数据条件下继续。

------------------------------------------------------------------------

# 86. Market Recovery Failure

如果 Market 判定 gap：

``` text
unrecoverable / inconsistent
```

则 Campaign：

``` text
FAILED
```

而不是假装完整 Shadow observation。

------------------------------------------------------------------------

# 87. Strategy Evaluation Scope

Shadow EvaluationKey：

``` text
strategyVersionId
+ symbol
+ interval
+ klineOpenTime
+ SHADOW
+ shadowRunId
```

------------------------------------------------------------------------

# 88. Signal State Scope

Shadow Signal State 至少：

``` text
strategyVersionId
symbol
interval
executionMode = SHADOW
runId = shadowRunId
```

------------------------------------------------------------------------

# 89. No Cross-Run Signal State

即使两个 Run 使用同一个 StrategyVersion：

``` text
ShadowRun A SignalState
≠ ShadowRun B SignalState
```

------------------------------------------------------------------------

# 90. StrategyContext

Shadow 使用正式：

``` text
StrategyContext
├── MarketSnapshot
├── IndicatorSnapshot
├── SignalSnapshot
├── PositionContexts
├── PortfolioContext
├── StrategyConfig
├── OptionalAISnapshot
├── TimeContext
└── ExecutionMode = SHADOW
```

V1 正式 Shadow 不在线调用 AI Provider。

------------------------------------------------------------------------

# 91. Runtime Output

保持：

``` java
StrategyEvaluationResult evaluate(
    StrategyContext context,
    StrategyVersion strategyVersion
);
```

允许同一 Kline：

``` text
Position A → SELL
Position B → HOLD
Position C → HOLD
```

以及可能：

``` text
BUY
```

candidate。

------------------------------------------------------------------------

# 92. Shadow Reason Codes

Strategy Runtime 继续使用正式 Strategy ReasonCode。

不要创建：

``` text
SHADOW_BUY_REASON
SHADOW_SELL_REASON
```

这种平行原因体系。

------------------------------------------------------------------------

# 93. TradingIntent In Shadow

只有：

``` text
BUY Decision → OPEN_POSITION
SELL Decision → CLOSE_POSITION
```

创建 TradingIntent。

`executionMode`：

``` text
SHADOW
```

并绑定：

``` text
shadowRunId
```

------------------------------------------------------------------------

# 94. TradeEligibility In Shadow

Shadow 复用：

``` text
TradeEligibilityService
```

但上下文是虚拟 Portfolio。

------------------------------------------------------------------------

# 95. Shadow Eligibility Does Not Require Live Account Readiness

对于：

``` text
executionMode = SHADOW
```

不得因为：

``` text
Exchange Account disconnected
private API unavailable
LIVE_TRADING_ENABLED=false
```

而拒绝。

这是正确行为。

------------------------------------------------------------------------

# 96. Shadow Still Requires Market Integrity

Shadow BUY/SELL 仍要求：

``` text
Market facts usable
SymbolTradingRules available
virtual Portfolio consistent
Position state valid
```

------------------------------------------------------------------------

# 97. LIVE_TRADING_ENABLED

Shadow 完全不依赖：

``` text
LIVE_TRADING_ENABLED
```

即使：

``` text
false
```

Shadow 仍应运行。

------------------------------------------------------------------------

# 98. Account Module Isolation

`shadow` 不读取：

``` text
actual exchange balance
actual BTC holding
actual USDT available
```

所有资金判断来自：

``` text
Shadow virtual Portfolio
```

------------------------------------------------------------------------

# 99. Max Position Limit

Shadow 使用 frozen Portfolio/Strategy config：

``` text
maxActivePositions
```

独立判断。

不同 Run 互不占 slot。

------------------------------------------------------------------------

# 100. NO_AVAILABLE_CAPITAL

Shadow virtual Portfolio 资金耗尽：

``` text
new BUY blocked
existing positions continue management
SELL still evaluated
market/signal/runtime continue
```

与正式 Portfolio 原则一致。

------------------------------------------------------------------------

# 101. ShadowExecutionGateway

正式接口仍是：

``` java
public interface ExecutionGateway {
    ExecutionResult execute(ExecutionRequest request);
}
```

实现：

``` java
ShadowExecutionGateway implements ExecutionGateway
```

------------------------------------------------------------------------

# 102. Gateway Mode Guard

`ShadowExecutionGateway` 只接受：

``` text
ExecutionMode.SHADOW
```

其他模式：

``` text
SHADOW_EXECUTION_MODE_MISMATCH
```

------------------------------------------------------------------------

# 103. No Exchange Side Effects

`ShadowExecutionGateway` 禁止依赖：

``` text
Binance private trading client
exchange account adapter
exchange cancel-order client
exchange user-data Fill stream
```

Architecture Test 必须验证。

------------------------------------------------------------------------

# 104. Shadow Execution Purpose

Shadow execution 的目标是：

``` text
under one frozen simulated execution model,
turn accepted ExecutionRequest
into standard Order / Fill facts
```

不是精确模拟真实撮合微结构。

------------------------------------------------------------------------

# 105. V1 Execution Timing

V1 正式默认：

``` text
CURRENT_CLOSED_BAR_CLOSE
```

即：

``` text
Kline N closes
→ Signal/Runtime evaluates N
→ accepted ExecutionRequest
→ simulate market fill using N.close
```

再应用：

``` text
slippage
tick/step normalization
fee
```

------------------------------------------------------------------------

# 106. Why V1 Uses Closed-Bar Close

Shadow 的主要目标是：

``` text
forward strategy behavior observation
```

而不是微观执行质量估计。

使用当前已接受 closed Kline close：

``` text
requires no future data
works with existing Market closed-event contract
matches Paper V1 reference semantics
is deterministic
keeps all Campaign members on identical execution reference
```

------------------------------------------------------------------------

# 107. Important Limitation

`CURRENT_CLOSED_BAR_CLOSE` 不声称：

``` text
real exchange order submitted after close
would actually fill at that exact close price
```

因此必须通过：

``` text
ShadowExecutionModelSnapshot
```

明确标记为模拟假设。

------------------------------------------------------------------------

# 108. No Look-Ahead

虽然同一 closed Kline 的：

``` text
close
```

已用于策略决策，但该价格已经是当前事件已知事实。

Shadow 不读取：

``` text
next Kline open
next Kline high
next Kline low
next Kline close
future trades
```

------------------------------------------------------------------------

# 109. Future Timing Models

未来可新增：

``` text
NEXT_MARKET_TICK
NEXT_BAR_OPEN_OBSERVED
```

但必须：

``` text
new execution model version
new event contract
new tests
```

不得静默改变 V1。

------------------------------------------------------------------------

# 110. ShadowExecutionModelSnapshot

建议：

``` text
ShadowExecutionModelSnapshot
├── shadowExecutionModelSnapshotId
├── executionModelVersion
├── marketFillTimingPolicy
├── fillPolicy
├── partialFillPolicy
├── feeModel
├── slippageModel
├── priceRoundingPolicy
├── quantityRoundingPolicy
├── symbolRulesRevision
├── configHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 111. V1 Model Constants

正式：

``` text
executionModelVersion = SHADOW_EXECUTION_V1
marketFillTimingPolicy = CURRENT_CLOSED_BAR_CLOSE
fillPolicy = MARKET_ONLY_V1
partialFillPolicy = FULL_FILL_V1
```

------------------------------------------------------------------------

# 112. No Randomness In V1

V1：

``` text
no random slippage
no random rejection
no random partial fill
```

因此不需要 randomSeed。

未来随机模型必须：

``` text
explicit seed
versioned model
```

------------------------------------------------------------------------

# 113. Market Reference

每次 execution 使用：

``` text
ShadowMarketReference
├── shadowCampaignId
├── campaignSequence
├── symbol
├── interval
├── klineOpenTime
├── klineCloseTime
├── referenceType
├── referencePrice
├── marketKlineRevision
├── observationSource
├── observationQuality
└── referenceHash
```

V1：

``` text
referenceType = CLOSED_KLINE_CLOSE
referencePrice = MarketKline.closePrice
```

------------------------------------------------------------------------

# 114. Gateway Must Not Query "Latest Price"

禁止：

``` text
ExecutionGateway receives request
→ queries current ticker
→ uses whatever price comes back
```

因为不同 member 会获得不同时间点价格。

必须使用当前 Campaign event 已冻结：

``` text
ShadowMarketReference
```

------------------------------------------------------------------------

# 115. Same Reference Across Members

同一：

``` text
campaignSequence
```

所有 member 使用相同：

``` text
market reference price
market reference time
market revision
observation source
```

差异只能来自：

``` text
strategy action
portfolio state
order sizing
fee/slippage config if Campaign definition explicitly allowed
```

V1 Campaign 固定同一 execution model，所以 fee/slippage 也相同。

------------------------------------------------------------------------

# 116. Slippage Model

V1 固定 rate：

``` text
BUY fillPrice
=
referencePrice * (1 + slippageRate)

SELL fillPrice
=
referencePrice * (1 - slippageRate)
```

要求：

``` text
slippageRate >= 0
```

------------------------------------------------------------------------

# 117. Conservative Tick Rounding

应用 slippage 后：

``` text
BUY → round up to tickSize
SELL → round down to tickSize
```

避免 rounding 人为改善模拟成交。

------------------------------------------------------------------------

# 118. Invalid Sell Price

如果：

``` text
referencePrice * (1 - slippageRate) <= 0
```

则：

``` text
SHADOW_INVALID_FILL_PRICE
```

不得产生 Fill。

------------------------------------------------------------------------

# 119. Fee Model

V1：

``` text
feeAsset = quote asset
feeAmount = grossQuoteAmount * feeRate
feeQuoteValue = feeAmount
```

要求：

``` text
feeRate >= 0
```

------------------------------------------------------------------------

# 120. Fee Model Is Simulation Only

Shadow simulated fee：

``` text
must never overwrite
Live actual Fill fee
```

也不得被 Account reconciliation 当成真实交易手续费。

------------------------------------------------------------------------

# 121. BUY Quote Budget

保持 Paper / Backtest 安全语义。

`requestedQuoteAmount` 表示：

``` text
total virtual reserved budget including simulated fee
```

计算：

``` text
tradeBudget
=
requestedQuoteAmount / (1 + feeRate)

rawQuantity
=
tradeBudget / fillPrice

normalizedQuantity
=
floorToStep(rawQuantity)

grossQuote
=
normalizedQuantity * fillPrice

fee
=
grossQuote * feeRate

totalDebit
=
grossQuote + fee
```

必须：

``` text
totalDebit <= requestedQuoteAmount
```

------------------------------------------------------------------------

# 122. BUY Remainder

由于 stepSize / rounding：

``` text
requestedQuoteAmount - totalDebit
```

可能大于 0。

Fill finalization 后：

``` text
release unused CapitalReservation
```

------------------------------------------------------------------------

# 123. SELL Quantity

V1 CLOSE_POSITION：

``` text
requested quantity
=
authoritative Position.remainingQuantity
```

然后：

``` text
normalize down to stepSize
```

------------------------------------------------------------------------

# 124. SELL Dust

如果 normalization 后：

``` text
quantity = 0
or quantity < minQty
or notional < minNotional
```

则：

``` text
do not fake Fill
do not fake Position CLOSED
```

返回正式 execution rejection/no-fill fact。

Position 恢复：

``` text
OPEN / DEEP_HOLD
```

并保留 dust。

------------------------------------------------------------------------

# 125. Exchange Filters

即使 Eligibility 已检查，Execution 阶段仍重新检查：

``` text
tickSize
stepSize
minQty
maxQty
minNotional
```

因为 normalized fill price 会受 slippage/rounding 影响。

------------------------------------------------------------------------

# 126. SymbolTradingRules

Shadow 只使用 exchange-neutral：

``` text
SymbolTradingRules
```

禁止 Binance filter DTO 泄漏。

------------------------------------------------------------------------

# 127. Rules Revision Freeze

Campaign 开始前绑定：

``` text
symbolRulesRevision
```

V1 Campaign 运行期间不静默切换 rules revision。

如果交易所规则变化：

``` text
detect mismatch
stop/fail campaign or require explicit new Campaign
```

不能让 member 在不同规则版本下运行。

------------------------------------------------------------------------

# 128. MARKET Only

V1 Shadow execution 只支持：

``` text
MARKET
```

LIMIT：

``` text
SHADOW_ORDER_TYPE_UNSUPPORTED
```

不实现 intra-bar touch 推断。

------------------------------------------------------------------------

# 129. Full Fill V1

V1：

``` text
one accepted market ExecutionRequest
→ one simulated Order
→ zero or one Fill
```

正常成功：

``` text
exactly one Fill
```

不使用 candle volume 推断 partial fill。

------------------------------------------------------------------------

# 130. Standard Order

Shadow 使用 QSP 标准 `Order`。

示例状态：

``` text
CREATED
→ SUBMITTED
→ FILLED
```

模拟 execution-time filter failure：

``` text
CREATED
→ REJECTED
```

------------------------------------------------------------------------

# 131. No Shadow-Specific Parallel Order Entity

禁止创建：

``` text
ShadowOrder
ShadowFill
```

作为另一套交易事实。

可通过标准字段：

``` text
executionMode = SHADOW
runScopeId = shadowRunId
source = SHADOW
```

区分。

------------------------------------------------------------------------

# 132. Order Exchange Fields

Shadow：

``` text
exchangeOrderId = null
```

但仍保留稳定：

``` text
clientOrderId / clientOrderKey
```

用于 QSP idempotency。

------------------------------------------------------------------------

# 133. Stable Client Order Key

建议至少由：

``` text
shadowRunId
executionRequestId
positionId
side
```

确定。

同一 ExecutionRequest 重试：

``` text
same logical Order
```

------------------------------------------------------------------------

# 134. Standard Fill

Shadow Fill：

``` text
source = SHADOW
exchangeTradeId = null
executedAt = current closed Kline closeTime
```

`receivedAt` 可记录 processing time，但：

``` text
does not affect economics
does not affect research hash
```

------------------------------------------------------------------------

# 135. Fill Fee

保存：

``` text
feeAmount
feeAsset
feeQuoteValue
```

保持与 05D/05F 一致。

------------------------------------------------------------------------

# 136. Position Update

BUY Fill：

``` text
PENDING_ENTRY
→ OPEN
```

SELL Fill：

``` text
PENDING_EXIT
→ CLOSED
```

V1 full-fill 下正常 market exit 一次完成。

------------------------------------------------------------------------

# 137. Multiple Independent Positions

同一 Run 可以有：

``` text
Position A
Position B
Position C
```

每个独立：

``` text
entry cost
fee
remaining quantity
highestProfitRate
exitMode
PnL
```

Shadow 不把虚拟 symbol balance 合并成一个 Position。

------------------------------------------------------------------------

# 138. SELL Candidate

保持正式语义：

``` text
GREEN → RED
= one SELL_CANDIDATE
```

对每个 open Position：

``` text
evaluate ExitPolicy independently
```

------------------------------------------------------------------------

# 139. SIGNAL_AND_PROFIT

仍然是：

``` text
SELL_CANDIDATE
AND currentNetProfitRate >= minProfitRate
→ SELL
```

如果 edge 时利润不足，之后 RED→RED 即使利润上升：

``` text
no new SELL edge
```

Shadow 不修改该正式 V1 语义。

------------------------------------------------------------------------

# 140. Exit Modes

Shadow 复用：

``` text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

不创建 Shadow 特殊退出规则。

------------------------------------------------------------------------

# 141. Highest Profit

使用正式 closed-Kline valuation 规则更新。

Shadow 不使用未来 intrabar high 偷看。

------------------------------------------------------------------------

# 142. PnL

Shadow PnL 使用标准：

``` text
AcquisitionCost
NetSellIncome
ReleasedCostBasis
RealizedPnL
UnrealizedPnL
```

手续费来自 Shadow simulated Fill。

------------------------------------------------------------------------

# 143. QspClock

Shadow 使用：

``` text
SystemQspClock
```

用于真实运行 processing timestamps。

但策略经济逻辑应优先使用：

``` text
Market event time
```

------------------------------------------------------------------------

# 144. Event Time

正式策略 as-of：

``` text
current accepted closed Kline closeTime
```

Order Fill `executedAt`：

``` text
same market reference time
```

------------------------------------------------------------------------

# 145. No Wall-Clock-Driven Strategy Decisions

禁止：

``` text
if Instant.now() - openedAt > ...
```

直接散落在 Runtime。

如持仓时间参与策略，必须使用：

``` text
TimeContext
```

其 as-of 来自正式 event time。

------------------------------------------------------------------------

# 146. Campaign Fan-Out

一个 accepted `ShadowObservationEvent`：

``` text
Campaign sequence N
→ Run 1
→ Run 2
→ ...
→ Run M
```

每个 Run 独立处理。

------------------------------------------------------------------------

# 147. Deterministic Member Processing Order

V1 推荐按：

``` text
memberOrdinal ASC
```

顺序执行。

这不是为了共享状态，而是为了：

``` text
debuggability
repeatable logs
bounded resource use
```

------------------------------------------------------------------------

# 148. No Cross-Member Side Effects

即使按顺序处理：

``` text
Run 1 result
```

不得改变：

``` text
Run 2 context
```

唯一共享的是 immutable：

``` text
Market observation
Campaign definition
Execution model
SymbolTradingRules
```

------------------------------------------------------------------------

# 149. Atomic Per-Run Observation

对某个：

``` text
shadowRunId + campaignSequence
```

必须保证：

``` text
at most one formal processing result
```

------------------------------------------------------------------------

# 150. ShadowRunObservationResult

建议：

``` text
ShadowRunObservationResult
├── shadowRunId
├── campaignSequence
├── observationEventHash
├── strategyEvaluationId
├── strategyEvaluationHash
├── decisionSetHash
├── tradingIntentSetHash
├── orderSetHash
├── fillSetHash
├── portfolioStateHash
├── positionStateHash
├── resultStatus
├── resultHash
└── immutable
```

------------------------------------------------------------------------

# 151. Result Status

建议：

``` text
COMPLETED
SKIPPED
FAILED
```

`SKIPPED` 仅用于正式前置条件导致没有 normal evaluation，例如：

``` text
MARKET_DATA_NOT_READY
```

但 Campaign 正常 accepted event 一般应尽量达到 COMPLETED。

------------------------------------------------------------------------

# 152. Observation Result Hash

至少覆盖：

``` text
shadowRun identity
campaignSequence
observationEventHash
strategyVersion definition hash
config hash
strategy evaluation business content
decision business content
intent business content
order/fill economic facts
ending portfolio/position economic state
```

不包含：

``` text
UUID
createdAt
receivedAt
thread
host
```

------------------------------------------------------------------------

# 153. Campaign Event Completion

只有所有 member 对同一：

``` text
campaignSequence
```

都完成成功处理后，Campaign 才把该 sequence 标记：

``` text
COMPLETED
```

然后允许 claim 下一个 sequence。

------------------------------------------------------------------------

# 154. One-Event Barrier

V1 为公平性采用：

``` text
Campaign event barrier
```

即：

``` text
do not advance campaign sequence N+1
until all members complete N
```

------------------------------------------------------------------------

# 155. Why Barrier

避免：

``` text
Candidate A already processed N+5
Candidate B still at N
```

在故障恢复时造成难以审计的 observation mismatch。

V1 优先：

``` text
correctness > throughput
```

------------------------------------------------------------------------

# 156. Performance Note

初期：

``` text
15m Kline
small candidate set
```

barrier 成本很低。

未来大规模 Shadow 可以版本化并行 orchestration，但不能破坏相同 event
sequence。

------------------------------------------------------------------------

# 157. Event Idempotency Key

Campaign：

``` text
shadowCampaignId
+ symbol
+ interval
+ klineOpenTime
```

Run：

``` text
shadowRunId
+ campaignSequence
```

------------------------------------------------------------------------

# 158. Strategy Evaluation Idempotency

继续使用：

``` text
strategyVersionId
+ symbol
+ interval
+ klineOpenTime
+ SHADOW
+ shadowRunId
```

------------------------------------------------------------------------

# 159. Intent Idempotency

继续使用：

``` text
strategyDecisionId
+ targetPositionId
+ action
```

------------------------------------------------------------------------

# 160. Execution Idempotency

同一：

``` text
ExecutionRequest
```

最多产生一个逻辑 Order。

------------------------------------------------------------------------

# 161. Fill Idempotency

V1 full-fill：

``` text
one successful Shadow Order
→ one Fill
```

重复 Gateway call 不得产生第二 Fill。

------------------------------------------------------------------------

# 162. Crash After Fill Persist

如果：

``` text
Fill committed
process crashes before event completion marker
```

恢复后重放同一 Run observation：

``` text
must discover existing Order/Fill
must not create duplicate
must reconstruct same result hash
```

------------------------------------------------------------------------

# 163. Crash Before Fill Persist

如果纯 simulation 已计算但 DB transaction 未 commit：

``` text
retry same ExecutionRequest
→ same economics
```

因为：

``` text
market reference frozen
model snapshot frozen
rules revision frozen
no randomness
```

------------------------------------------------------------------------

# 164. External Side-Effect Safety

由于 Shadow 无真实 exchange side effect：

``` text
UNKNOWN exchange order state
```

不适用。

Shadow execution 不应产生 05D 的真实网络 ambiguity。

------------------------------------------------------------------------

# 165. Execution Failure Categories

业务模拟拒绝：

``` text
REJECTED
```

系统/invariant failure：

``` text
FAILED
```

不要混淆。

------------------------------------------------------------------------

# 166. Simulation Rejection Examples

``` text
SHADOW_ORDER_TYPE_UNSUPPORTED
SHADOW_EXECUTION_FILTER_REJECTED
SHADOW_INVALID_FILL_PRICE
SHADOW_INVALID_FILL_QUANTITY
SHADOW_INSUFFICIENT_RESERVED_BUDGET
```

这些可形成 Order REJECTED / execution outcome。

------------------------------------------------------------------------

# 167. Rejected BUY Cleanup

如果 BUY 已完成 admission：

``` text
capital reserved
PENDING_ENTRY Position created
```

但 Shadow execution REJECTED：

``` text
release reservation
PENDING_ENTRY → CANCELLED or FAILED according to standard known-no-fill semantics
```

不得留下永久 frozen capital。

------------------------------------------------------------------------

# 168. Rejected SELL Cleanup

如果 SELL admission 已：

``` text
Position → PENDING_EXIT
```

但 Shadow execution明确无 Fill：

``` text
restore prior OPEN / DEEP_HOLD state
```

不得伪造 CLOSED。

------------------------------------------------------------------------

# 169. No Automatic Re-Try From Old Edge

Shadow execution明确 rejected 后：

``` text
do not automatically create a new TradingIntent
```

旧 Signal Edge 不应在未来重新执行。

若需要 execution retry，只能是同一 ExecutionRequest 的技术幂等
retry，不能变成新策略机会。

------------------------------------------------------------------------

# 170. Observation Processing Pipeline

V1 正式：

``` text
Market Kline persisted
→ KlineClosedEvent
→ ShadowCampaignCoordinator filters matching Campaigns
→ validate next expected Kline
→ create/resolve ShadowObservationEvent
→ for memberOrdinal ASC:
     build run-scoped MarketSnapshot
     update Indicator
     update Signal
     detect Signal Edge
     evaluate Strategy Runtime
     persist StrategyEvaluation + Decisions
     create TradingIntents for BUY/SELL
     evaluate TradeEligibility
     admit eligible intents
     ShadowExecutionGateway
     persist standard Order/Fill
     update Position/Portfolio/PnL
     persist ShadowRunObservationResult
→ complete campaign sequence
→ evaluate termination
```

------------------------------------------------------------------------

# 171. Market Persistence Before Shadow

Shadow 只消费已经通过 Market 正式处理的 closed Kline。

保持：

``` text
persist MarketKline successfully
→ publish KlineClosedEvent
```

------------------------------------------------------------------------

# 172. No Direct WebSocket Subscription In Shadow

`shadow` 不直接连接 Binance WebSocket。

它订阅：

``` text
market.api
```

事件/查询。

------------------------------------------------------------------------

# 173. Recovery Pipeline

Market 断线：

``` text
DISCONNECTED
→ RECONNECTING
→ BACKFILLING
→ RECONCILING
→ READY
```

Shadow：

``` text
pause normal next-event advancement
→ accept ordered recovered closed Klines from Market
→ mark RECOVERY_BACKFILL
→ rebuild continuous strategy state
→ resume REALTIME observations
```

------------------------------------------------------------------------

# 174. Recovery Does Not Use Live Account Reconciliation

Market `RECONCILING` 在此是行情恢复语义。

Shadow 不需要：

``` text
private account reconciliation
```

------------------------------------------------------------------------

# 175. Realtime Coverage Facts

09A 必须累计基础 counts：

``` text
acceptedObservationCount
realtimeObservationCount
recoveryObservationCount
delayedObservationCount
```

但不在 09A 判断：

``` text
coverage good/bad
```

阈值评价留给 09B。

------------------------------------------------------------------------

# 176. Observation Count Invariant

对 COMPLETED Run：

``` text
acceptedObservationCount
=
realtimeObservationCount
+ recoveryObservationCount
```

如果 DELAYED 是 quality 而不是
source，则它是交叉计数，不加入该等式右侧第三项。

------------------------------------------------------------------------

# 177. Campaign Count Invariant

所有 COMPLETED member：

``` text
acceptedObservationCount
```

必须相同。

否则 Campaign 不得 COMPLETED。

------------------------------------------------------------------------

# 178. First/Last Observation Invariant

所有 member：

``` text
firstObservationAt
lastObservationAt
```

必须相同。

------------------------------------------------------------------------

# 179. Campaign Execution Snapshot

Campaign 正常结束后生成：

``` text
ShadowCampaignExecutionSnapshot
├── shadowCampaignId
├── campaignDefinitionHash
├── effectiveStartAt
├── effectiveEndAt
├── terminationReason
├── acceptedObservationCount
├── observationSetHash
├── orderedRunExecutionHashes
├── campaignExecutionHash
├── finalizedAt
└── immutable
```

------------------------------------------------------------------------

# 180. Run Execution Snapshot

建议：

``` text
ShadowRunExecutionSnapshot
├── shadowRunId
├── shadowCampaignId
├── memberHash
├── effectiveStartAt
├── effectiveEndAt
├── acceptedObservationCount
├── realtimeObservationCount
├── recoveryObservationCount
├── delayedObservationCount
├── observationResultSetHash
├── finalPortfolioStateHash
├── finalPositionSetHash
├── finalMarketReferenceHash
├── runExecutionHash
├── finalizedAt
└── immutable
```

------------------------------------------------------------------------

# 181. Observation Set Hash

Campaign 按：

``` text
campaignSequence ASC
```

对：

``` text
observationEventHash
```

canonical 聚合生成：

``` text
observationSetHash
```

------------------------------------------------------------------------

# 182. Run Observation Result Set Hash

按：

``` text
campaignSequence ASC
```

对该 Run：

``` text
resultHash
```

生成：

``` text
observationResultSetHash
```

------------------------------------------------------------------------

# 183. Run Execution Hash

至少覆盖：

``` text
memberHash
campaignDefinitionHash
effectiveStartAt
effectiveEndAt
terminationReason
observationSetHash
observationResultSetHash
finalPortfolioStateHash
finalPositionSetHash
finalMarketReferenceHash
executionModel configHash
symbolRulesRevision
```

------------------------------------------------------------------------

# 184. Campaign Execution Hash

按：

``` text
memberOrdinal ASC
```

聚合：

``` text
runExecutionHash
```

并结合：

``` text
campaignDefinitionHash
observationSetHash
terminationReason
effectiveStartAt
effectiveEndAt
```

生成。

------------------------------------------------------------------------

# 185. Hash Exclusions

Research/execution hash 不包含：

``` text
createdAt
startedAt processing timestamp
completedAt processing timestamp
receivedAt
DB UUID
hostname
thread
retry count
log correlation id
```

------------------------------------------------------------------------

# 186. Recovery Provenance Affects Hash

如果同一 Kline sequence 一次是：

``` text
REALTIME
```

另一次是：

``` text
RECOVERY_BACKFILL
```

其 `observationEventHash` 应不同。

因为 Shadow observation provenance 不同。

------------------------------------------------------------------------

# 187. No Rewriting Completed Hash

一旦 Run / Campaign：

``` text
COMPLETED
```

其：

``` text
runExecutionHash
campaignExecutionHash
```

不可 update。

------------------------------------------------------------------------

# 188. Strategy Definition Mutation

Campaign RUNNING 时如果检测：

``` text
StrategyVersion definitionHash changed
ConfigSnapshot hash changed
```

属于严重 invariant violation：

``` text
SHADOW_FROZEN_DEFINITION_CHANGED
```

Campaign FAILED。

正常架构下不应发生。

------------------------------------------------------------------------

# 189. Execution Model Mutation

同理：

``` text
ShadowExecutionModelSnapshot
```

必须 immutable。

Hash mismatch：

``` text
SHADOW_EXECUTION_MODEL_HASH_MISMATCH
```

------------------------------------------------------------------------

# 190. Symbol Rules Mutation

Campaign 绑定的 rules revision 如果无法继续解析：

``` text
do not silently switch
```

结束/失败并要求新 Campaign。

------------------------------------------------------------------------

# 191. Manual Stop Semantics

RUNNING Campaign 收到 stop：

``` text
status → STOPPING
```

如果没有正在处理 event：

``` text
finalize immediately
```

如果有：

``` text
finish current campaignSequence atomically
then finalize
```

------------------------------------------------------------------------

# 192. Manual Stop Does Not Delete Open Positions

Final snapshot 保留：

``` text
open positions
remaining quantity
unrealized PnL
highestProfitRate
```

------------------------------------------------------------------------

# 193. Cancel Before Start

READY Campaign：

``` text
Cancel
→ CANCELLED
```

不创建正式 OOS/Shadow execution evidence。

Warm-up diagnostics 可保留。

------------------------------------------------------------------------

# 194. Restart After Completion

COMPLETED Campaign 不允许：

``` text
resume
```

要继续观察：

``` text
new Campaign
```

并可引用旧 Campaign 作为 lineage。

------------------------------------------------------------------------

# 195. Restart After Failure

FAILED Campaign 不直接修改成 RUNNING。

修复原因后：

``` text
new Campaign
```

V1 优先 immutable research history。

------------------------------------------------------------------------

# 196. Application Layer Coordinator

建议：

``` java
public interface ShadowCampaignCoordinator {

    void onKlineClosed(KlineClosedEvent event);

    void startCampaign(StartShadowCampaignCommand command);

    void stopCampaign(StopShadowCampaignCommand command);
}
```

具体 transaction orchestration 在 application/internal。

------------------------------------------------------------------------

# 197. Pure Execution Calculator

建议提取：

``` java
public interface ShadowExecutionSimulator {

    ShadowExecutionOutcome simulate(
        ExecutionRequest request,
        ShadowMarketReference marketReference,
        ShadowExecutionModelSnapshot model,
        SymbolTradingRules rules
    );
}
```

纯计算。

------------------------------------------------------------------------

# 198. Simulator Restrictions

不得：

``` text
query DB
query Redis
query Binance
query Account
read wall clock
call AI
mutate Portfolio
persist Order
publish Event
```

Application/Gateway 负责 orchestration。

------------------------------------------------------------------------

# 199. Execution Outcome

建议：

``` text
ShadowExecutionOutcome
├── status
├── normalizedPrice
├── normalizedQuantity
├── grossQuoteAmount
├── feeAmount
├── feeAsset
├── feeQuoteValue
├── totalDebit nullable
├── netCredit nullable
├── reasonCode
├── evidence
└── outcomeHash
```

------------------------------------------------------------------------

# 200. Outcome Status

V1：

``` text
FILLED
REJECTED
```

系统异常不包装成业务 outcome：

``` text
throw / fail orchestration
```

------------------------------------------------------------------------

# 201. BUY Outcome Invariant

FILLED BUY：

``` text
quantity > 0
price > 0
grossQuote > 0
fee >= 0
totalDebit = grossQuote + fee
totalDebit <= reserved budget
```

------------------------------------------------------------------------

# 202. SELL Outcome Invariant

FILLED SELL：

``` text
quantity > 0
quantity <= Position.remainingQuantity
price > 0
grossQuote > 0
fee >= 0
netCredit = grossQuote - fee
```

------------------------------------------------------------------------

# 203. Fee Cannot Exceed Gross Sell Proceeds

V1 model要求：

``` text
fee <= grossQuote
```

否则：

``` text
SHADOW_EXECUTION_MODEL_INVALID
```

------------------------------------------------------------------------

# 204. Precision

全部：

``` text
BigDecimal
NUMERIC
```

禁止 `double/float` 作为最终交易事实。

------------------------------------------------------------------------

# 205. Rounding

必须显式：

``` text
price tick rounding
quantity step rounding
fee scale/rounding
quote amount scale/rounding
```

不得依赖默认 BigDecimal rounding。

------------------------------------------------------------------------

# 206. Same Input Same Outcome

相同：

``` text
ExecutionRequest business fields
ShadowMarketReference
ShadowExecutionModelSnapshot
SymbolTradingRules
```

必须得到相同：

``` text
ShadowExecutionOutcome
```

------------------------------------------------------------------------

# 207. Persistence --- shadow_campaign

建议：

``` text
id UUID PRIMARY KEY
name VARCHAR NOT NULL
description TEXT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
requested_start_at TIMESTAMPTZ NOT NULL
effective_start_at TIMESTAMPTZ NULL
termination_definition_json JSONB NOT NULL
initial_portfolio_definition_id UUID NOT NULL
execution_model_snapshot_id UUID NOT NULL
observation_policy_json JSONB NOT NULL
comparator_member_id UUID NULL
status VARCHAR NOT NULL
campaign_definition_hash VARCHAR NOT NULL
campaign_execution_hash VARCHAR NULL
termination_reason VARCHAR NULL
created_at TIMESTAMPTZ NOT NULL
started_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
```

------------------------------------------------------------------------

# 208. Persistence --- shadow_campaign_member

建议：

``` text
id UUID PRIMARY KEY
shadow_campaign_id UUID NOT NULL
member_ordinal INTEGER NOT NULL
role VARCHAR NOT NULL
strategy_id UUID NOT NULL
strategy_version_id UUID NOT NULL
config_snapshot_id UUID NOT NULL
strategy_definition_hash VARCHAR NOT NULL
config_hash VARCHAR NOT NULL
candidate_definition_hash VARCHAR NULL
source_research_evidence_id UUID NULL
member_hash VARCHAR NOT NULL
UNIQUE(shadow_campaign_id, member_ordinal)
UNIQUE(shadow_campaign_id, strategy_version_id, role)
```

------------------------------------------------------------------------

# 209. Persistence --- shadow_admission

建议：

``` text
id UUID PRIMARY KEY
shadow_campaign_id UUID NOT NULL UNIQUE
status VARCHAR NOT NULL
checks_json JSONB NOT NULL
admission_hash VARCHAR NOT NULL
admitted_at TIMESTAMPTZ NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 210. Persistence --- shadow_run

建议：

``` text
id UUID PRIMARY KEY
shadow_campaign_id UUID NOT NULL
campaign_member_id UUID NOT NULL UNIQUE
member_ordinal INTEGER NOT NULL
role VARCHAR NOT NULL
strategy_version_id UUID NOT NULL
config_snapshot_id UUID NOT NULL
virtual_portfolio_id UUID NOT NULL UNIQUE
status VARCHAR NOT NULL
effective_start_at TIMESTAMPTZ NULL
effective_end_at TIMESTAMPTZ NULL
accepted_observation_count BIGINT NOT NULL
realtime_observation_count BIGINT NOT NULL
recovery_observation_count BIGINT NOT NULL
delayed_observation_count BIGINT NOT NULL
first_observation_at TIMESTAMPTZ NULL
last_observation_at TIMESTAMPTZ NULL
run_execution_hash VARCHAR NULL
failure_code VARCHAR NULL
failure_message TEXT NULL
created_at TIMESTAMPTZ NOT NULL
started_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
```

------------------------------------------------------------------------

# 211. Persistence --- shadow_observation_event

建议：

``` text
shadow_campaign_id UUID NOT NULL
campaign_sequence BIGINT NOT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
kline_open_time TIMESTAMPTZ NOT NULL
kline_close_time TIMESTAMPTZ NOT NULL
market_kline_revision BIGINT NOT NULL
market_kline_hash VARCHAR NOT NULL
source VARCHAR NOT NULL
quality VARCHAR NOT NULL
observation_event_hash VARCHAR NOT NULL
accepted_at TIMESTAMPTZ NOT NULL
PRIMARY KEY(shadow_campaign_id, campaign_sequence)
UNIQUE(shadow_campaign_id, symbol, interval, kline_open_time)
```

------------------------------------------------------------------------

# 212. Persistence --- shadow_run_observation_result

建议：

``` text
shadow_run_id UUID NOT NULL
campaign_sequence BIGINT NOT NULL
observation_event_hash VARCHAR NOT NULL
strategy_evaluation_id UUID NULL
strategy_evaluation_hash VARCHAR NULL
decision_set_hash VARCHAR NOT NULL
trading_intent_set_hash VARCHAR NOT NULL
order_set_hash VARCHAR NOT NULL
fill_set_hash VARCHAR NOT NULL
portfolio_state_hash VARCHAR NOT NULL
position_state_hash VARCHAR NOT NULL
result_status VARCHAR NOT NULL
result_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
PRIMARY KEY(shadow_run_id, campaign_sequence)
```

------------------------------------------------------------------------

# 213. Persistence --- shadow_execution_model_snapshot

建议：

``` text
id UUID PRIMARY KEY
execution_model_version VARCHAR NOT NULL
market_fill_timing_policy VARCHAR NOT NULL
fill_policy VARCHAR NOT NULL
partial_fill_policy VARCHAR NOT NULL
fee_model_json JSONB NOT NULL
slippage_model_json JSONB NOT NULL
price_rounding_policy VARCHAR NOT NULL
quantity_rounding_policy VARCHAR NOT NULL
symbol_rules_revision VARCHAR NOT NULL
config_hash VARCHAR NOT NULL UNIQUE
created_at TIMESTAMPTZ NOT NULL
immutable BOOLEAN NOT NULL
```

------------------------------------------------------------------------

# 214. Persistence --- shadow_run_execution_snapshot

建议：

``` text
id UUID PRIMARY KEY
shadow_run_id UUID NOT NULL UNIQUE
shadow_campaign_id UUID NOT NULL
member_hash VARCHAR NOT NULL
effective_start_at TIMESTAMPTZ NOT NULL
effective_end_at TIMESTAMPTZ NOT NULL
accepted_observation_count BIGINT NOT NULL
realtime_observation_count BIGINT NOT NULL
recovery_observation_count BIGINT NOT NULL
delayed_observation_count BIGINT NOT NULL
observation_result_set_hash VARCHAR NOT NULL
final_portfolio_state_hash VARCHAR NOT NULL
final_position_set_hash VARCHAR NOT NULL
final_market_reference_hash VARCHAR NOT NULL
run_execution_hash VARCHAR NOT NULL
finalized_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 215. Persistence --- shadow_campaign_execution_snapshot

建议：

``` text
id UUID PRIMARY KEY
shadow_campaign_id UUID NOT NULL UNIQUE
campaign_definition_hash VARCHAR NOT NULL
effective_start_at TIMESTAMPTZ NOT NULL
effective_end_at TIMESTAMPTZ NOT NULL
termination_reason VARCHAR NOT NULL
accepted_observation_count BIGINT NOT NULL
observation_set_hash VARCHAR NOT NULL
ordered_run_execution_hashes_json JSONB NOT NULL
campaign_execution_hash VARCHAR NOT NULL
finalized_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 216. Standard Trading Tables

Order/Fill/Position/Portfolio 继续使用已有正式表。

必须能通过：

``` text
execution_mode = SHADOW
run_scope_id = shadowRunId
```

查询隔离。

如果现有 schema 缺 run scope，本规格要求补齐通用字段，而不是创建 Shadow
专用交易表。

------------------------------------------------------------------------

# 217. Database Constraints

至少：

``` text
one member → one run
one campaign + sequence → one observation
one run + sequence → one result
one run → one execution snapshot
one campaign → one execution snapshot
```

------------------------------------------------------------------------

# 218. Optimistic Locking

Campaign / Run mutable lifecycle row 使用：

``` text
rowVersion
```

防止：

``` text
double start
double stop
concurrent event claim
```

------------------------------------------------------------------------

# 219. No Long Transaction Across Campaign Members

不要：

``` text
one DB transaction
→ process all candidates
→ dozens of strategy evaluations
→ dozens of fills
```

推荐：

``` text
claim Campaign observation
commit

for each member:
    process one run observation in bounded transaction(s)
    persist immutable result

after all member results exist:
    atomically complete campaign sequence
```

------------------------------------------------------------------------

# 220. Barrier Recovery

进程 crash 后：

``` text
campaign sequence N claimed
Run A completed
Run B completed
Run C missing
```

恢复：

``` text
reuse same ObservationEvent
skip/reverify A and B
process C
complete sequence N
```

不得创建 sequence N+1。

------------------------------------------------------------------------

# 221. Public API --- Commands

建议：

``` text
CreateShadowCampaignCommand
AddShadowCampaignMemberCommand
RemoveShadowCampaignMemberCommand
ValidateShadowCampaignCommand
StartShadowCampaignCommand
StopShadowCampaignCommand
CancelShadowCampaignCommand
```

------------------------------------------------------------------------

# 222. Public API --- Queries

建议：

``` text
GetShadowCampaignQuery
ListShadowCampaignsQuery
GetShadowCampaignMembersQuery
GetShadowRunQuery
ListShadowRunsQuery
GetShadowObservationEventsQuery
GetShadowRunObservationResultsQuery
GetShadowExecutionSnapshotQuery
GetShadowVirtualPortfolioQuery
GetShadowPositionsQuery
GetShadowOrdersQuery
GetShadowFillsQuery
```

------------------------------------------------------------------------

# 223. Internal Market Event Handler

建议：

``` text
ShadowMarketEventHandler
```

订阅：

``` text
KlineClosedEvent
```

它只做：

``` text
find RUNNING/activation-ready Campaigns for symbol+interval
delegate coordinator
```

不在 listener 中塞完整业务。

------------------------------------------------------------------------

# 224. Module Boundaries

`shadow` 可依赖：

``` text
market.api
strategy.api
trading.api
portfolio.api
common
```

必要时依赖：

``` text
experiment.api
backtest.api
```

只用于 research lineage reference。

------------------------------------------------------------------------

# 225. Forbidden Dependencies

禁止：

``` text
shadow → market.internal
shadow → strategy.internal
shadow → trading.internal
shadow → portfolio.internal
shadow → account.internal
```

------------------------------------------------------------------------

# 226. Account Dependency

V1 Shadow 核心业务不应依赖 `account`。

如果 UI 需要同时展示 Live account，那是 composition/read model，不是
Shadow domain requirement。

------------------------------------------------------------------------

# 227. Spring Modulith Events

建议公开：

``` text
ShadowCampaignReadyEvent
ShadowCampaignStartedEvent
ShadowObservationCompletedEvent
ShadowRunFailedEvent
ShadowCampaignCompletedEvent
ShadowCampaignFailedEvent
```

------------------------------------------------------------------------

# 228. Events After Commit

所有 public application events：

``` text
after commit
```

下游必须按：

``` text
at-least-once
```

设计幂等。

------------------------------------------------------------------------

# 229. Event Payload Size

不要把：

``` text
all Decisions
all Orders
all Positions
full Portfolio
```

塞入事件。

只传：

``` text
IDs
sequence
hashes
status
event time
```

------------------------------------------------------------------------

# 230. Frontend --- Shadow Campaign List

至少展示：

``` text
Campaign name
symbol / interval
status
requested start
effective start
termination
candidate count
comparator
accepted observations
realtime/recovery counts
last observation
```

------------------------------------------------------------------------

# 231. Frontend --- Campaign Detail

至少展示：

``` text
CampaignDefinitionHash
ExecutionModel
InitialPortfolioDefinition
ObservationPolicy
members
member roles
StrategyVersion
ConfigSnapshot
source research evidence
run status
virtual equity
open positions
orders
fills
observation source
execution hashes
```

------------------------------------------------------------------------

# 232. Frontend --- Observation Provenance

必须能区分：

``` text
REALTIME
RECOVERY_BACKFILL
```

不能都显示成"Live"。

------------------------------------------------------------------------

# 233. Frontend --- Shadow Safety Label

所有 Shadow Order / Position 页面必须清楚标识：

``` text
SHADOW / SIMULATED
```

避免用户误认为是真实 exchange order。

------------------------------------------------------------------------

# 234. Frontend --- No Fake Exchange ID

Shadow Order：

``` text
exchangeOrderId = —
```

不要生成看起来像真实 Binance Order ID 的值。

------------------------------------------------------------------------

# 235. Frontend --- Open Positions At End

Campaign COMPLETED 后仍有虚拟 open Position：

``` text
display as OPEN AT SHADOW END
```

不能 UI 自动显示 CLOSED。

------------------------------------------------------------------------

# 236. Observability Metrics

建议：

``` text
qsp_shadow_campaign_created_total
qsp_shadow_campaign_started_total
qsp_shadow_campaign_completed_total
qsp_shadow_campaign_failed_total
qsp_shadow_observations_total{source,quality}
qsp_shadow_run_observations_total{status}
qsp_shadow_orders_total{side,status}
qsp_shadow_fills_total{side}
qsp_shadow_recovery_events_total
qsp_shadow_event_processing_duration
qsp_shadow_campaign_lag_seconds
```

------------------------------------------------------------------------

# 237. High Cardinality

不要把：

``` text
shadowCampaignId
shadowRunId
strategyVersionId
candidateDefinitionHash
```

作为常规 Micrometer tag。

------------------------------------------------------------------------

# 238. Structured Logs

建议字段：

``` text
shadowCampaignId
shadowRunId
campaignSequence
memberOrdinal
symbol
interval
klineOpenTime
observationSource
observationQuality
strategyVersionId
strategyEvaluationId
tradingIntentId
orderId
positionId
reasonCode
campaignDefinitionHash
runExecutionHash
```

------------------------------------------------------------------------

# 239. Secrets

Shadow 不需要 private trading secret。

日志禁止：

``` text
API key
secret
auth header
private account payload
```

------------------------------------------------------------------------

# 240. Error / Reason Codes

建议：

``` text
SHADOW_CAMPAIGN_NOT_FOUND
SHADOW_RUN_NOT_FOUND
SHADOW_CAMPAIGN_INVALID
SHADOW_CAMPAIGN_NOT_READY
SHADOW_CAMPAIGN_ALREADY_STARTED
SHADOW_CAMPAIGN_IMMUTABLE
SHADOW_MEMBER_DUPLICATE
SHADOW_MEMBER_NOT_ELIGIBLE
SHADOW_COMPARATOR_NOT_ELIGIBLE
SHADOW_FROZEN_DEFINITION_CHANGED
SHADOW_WARMUP_INSUFFICIENT
SHADOW_MARKET_NOT_READY
SHADOW_SYMBOL_RULES_NOT_READY
SHADOW_SYMBOL_RULES_REVISION_CHANGED
SHADOW_OBSERVATION_DUPLICATE
SHADOW_OBSERVATION_OUT_OF_ORDER
SHADOW_OBSERVATION_GAP_DETECTED
SHADOW_ACCEPTED_KLINE_REVISION_CONFLICT
SHADOW_OBSERVATION_INCONSISTENT
SHADOW_EXECUTION_MODE_MISMATCH
SHADOW_EXECUTION_MODEL_INVALID
SHADOW_EXECUTION_MODEL_HASH_MISMATCH
SHADOW_ORDER_TYPE_UNSUPPORTED
SHADOW_MARKET_REFERENCE_INVALID
SHADOW_EXECUTION_FILTER_REJECTED
SHADOW_INVALID_FILL_PRICE
SHADOW_INVALID_FILL_QUANTITY
SHADOW_INSUFFICIENT_RESERVED_BUDGET
SHADOW_RUN_OBSERVATION_FAILED
SHADOW_CAMPAIGN_MEMBER_FAILED
SHADOW_EXECUTION_HASH_MISMATCH
SHADOW_CAMPAIGN_EXECUTION_HASH_MISMATCH
```

------------------------------------------------------------------------

# 241. Test --- Campaign Membership Freeze

创建 A/B 两个 members。

Campaign READY 后尝试添加 C。

断言：

``` text
SHADOW_CAMPAIGN_IMMUTABLE
```

------------------------------------------------------------------------

# 242. Test --- Late Candidate

Campaign RUNNING 后添加 Candidate。

断言拒绝，并要求新 Campaign。

------------------------------------------------------------------------

# 243. Test --- Optional Comparator

无 Comparator 的 Campaign 可 READY/RUNNING。

不得自动解析当前 Champion。

------------------------------------------------------------------------

# 244. Test --- Comparator Freeze

Campaign 启动后系统 Champion 改变。

断言 Campaign comparator StrategyVersion 不变。

------------------------------------------------------------------------

# 245. Test --- Same Initial Portfolio

A/B 两个 Run：

``` text
same initial capital
different virtualPortfolioId
```

------------------------------------------------------------------------

# 246. Test --- Portfolio Isolation

A BUY 后：

``` text
A.availableCapital decreases
```

B 不交易：

``` text
B.availableCapital unchanged
```

------------------------------------------------------------------------

# 247. Test --- Signal State Isolation

相同 StrategyVersion 两个 Run。

修改/推进 A SignalState。

断言 B SignalState 不受影响。

------------------------------------------------------------------------

# 248. Test --- Warm-Up Required

历史 bars 少于最大 required warm-up。

断言 Campaign 不能 READY。

------------------------------------------------------------------------

# 249. Test --- Warm-Up No Trading

Warm-up 中出现 RED→GREEN。

断言：

``` text
no TradingIntent
no Order
no Fill
```

------------------------------------------------------------------------

# 250. Test --- Warm-Up Establishes Baseline

Warm-up final RED。

第一正式 Kline GREEN。

断言：

``` text
BUY_TRIGGER
```

------------------------------------------------------------------------

# 251. Test --- Warm-Up Final GREEN

warm-up final GREEN，第一正式 Kline GREEN。

断言：

``` text
no BUY_TRIGGER
```

------------------------------------------------------------------------

# 252. Test --- Shared Effective Start

A/B/C Run 必须在同一 accepted Kline 建立 effectiveStartAt。

------------------------------------------------------------------------

# 253. Test --- Market Not Ready Delays Activation

requestedStartAt 已到但 Market RECOVERING。

断言 Campaign 仍 READY。

Market READY 后第一个 accepted closed Kline 才 RUNNING。

------------------------------------------------------------------------

# 254. Test --- No Retroactive Start

Campaign 今日 admission。

请求 effective start 昨日。

断言不能补跑历史冒充正式 Shadow。

------------------------------------------------------------------------

# 255. Test --- Closed Kline Only

open Kline 更新：

``` text
closed=false
```

断言不产生 Shadow observation / StrategyEvaluation。

------------------------------------------------------------------------

# 256. Test --- Realtime Observation

正常 closed event：

``` text
source = REALTIME
```

所有 member 处理同一 campaignSequence。

------------------------------------------------------------------------

# 257. Test --- Recovery Backfill

Campaign RUNNING 后断线。

补回两个 closed Klines。

断言：

``` text
source = RECOVERY_BACKFILL
```

按 openTime 顺序处理。

------------------------------------------------------------------------

# 258. Test --- Recovery Not Hidden

Recovery Kline 不得被保存成 REALTIME。

------------------------------------------------------------------------

# 259. Test --- Recovery Maintains Indicator State

中间缺失 Kline 恢复后，Indicator window 与连续输入结果一致。

------------------------------------------------------------------------

# 260. Test --- Gap Barrier

缺 N+1，却收到 N+2。

断言：

``` text
N+2 not processed
```

直到 N+1 recovery 完成。

------------------------------------------------------------------------

# 261. Test --- Duplicate Kline

同一 Kline 重复事件。

断言：

``` text
one ShadowObservationEvent
one StrategyEvaluation per Run
no duplicate Intent/Order/Fill
```

------------------------------------------------------------------------

# 262. Test --- Revised Accepted Kline

同 openTime 不同 closed content revision。

断言：

``` text
SHADOW_ACCEPTED_KLINE_REVISION_CONFLICT
```

不得重写旧结果。

------------------------------------------------------------------------

# 263. Test --- Stale Out-of-Order

已处理 N+2 后收到未知旧 N。

断言不回滚 Signal State。

------------------------------------------------------------------------

# 264. Test --- Evaluation Key

同 StrategyVersion / Kline，但不同 shadowRunId。

允许两个独立 Evaluation。

同 run 重复：

``` text
one Evaluation
```

------------------------------------------------------------------------

# 265. Test --- LIVE Switch Off

``` text
LIVE_TRADING_ENABLED=false
```

Shadow 仍正常执行。

------------------------------------------------------------------------

# 266. Test --- Private Account Down

Account/private exchange unavailable。

Shadow 仍正常运行。

------------------------------------------------------------------------

# 267. Test --- No Private API Calls

Mock/architecture assertion：

Shadow processing 0 次调用 private exchange trading/account client。

------------------------------------------------------------------------

# 268. Test --- Current Closed-Bar Close

Kline close：

``` text
100
```

slippage=0。

BUY Shadow fill reference：

``` text
100
```

------------------------------------------------------------------------

# 269. Test --- No Future Data

N event processing 时，给 N+1 一个极端未来价格。

断言 N 的 Shadow fill/decision 不变。

------------------------------------------------------------------------

# 270. Test --- BUY Slippage

reference：

``` text
100
```

slippage：

``` text
0.01
```

raw BUY fill：

``` text
101
```

再按 tick conservative round up。

------------------------------------------------------------------------

# 271. Test --- SELL Slippage

reference：

``` text
100
```

slippage：

``` text
0.01
```

raw SELL fill：

``` text
99
```

再按 tick conservative round down。

------------------------------------------------------------------------

# 272. Test --- Tick Rounding

BUY 不得因 rounding 得到更低价格。

SELL 不得因 rounding 得到更高价格。

------------------------------------------------------------------------

# 273. Test --- Quote Budget No Overspend

任意合法：

``` text
budget
price
feeRate
stepSize
```

断言：

``` text
grossQuote + fee <= reserved budget
```

建议 property-based test。

------------------------------------------------------------------------

# 274. Test --- Step Size

raw quantity 非 step multiple。

断言：

``` text
floorToStep
```

------------------------------------------------------------------------

# 275. Test --- Min Notional Recheck

Eligibility 时看起来合法，但 slippage/normalization 后不满足 filter。

断言：

``` text
no Fill
Order REJECTED
reservation released
```

------------------------------------------------------------------------

# 276. Test --- SELL Dust

remainingQuantity normalization 后不可卖。

断言：

``` text
no Fill
Position not CLOSED
```

------------------------------------------------------------------------

# 277. Test --- MARKET Only

LIMIT ExecutionRequest。

断言：

``` text
SHADOW_ORDER_TYPE_UNSUPPORTED
```

------------------------------------------------------------------------

# 278. Test --- Full Fill

正常 market request：

``` text
one Order
one Fill
```

------------------------------------------------------------------------

# 279. Test --- Shadow Order Fields

断言：

``` text
executionMode = SHADOW
source = SHADOW
exchangeOrderId = null
runScopeId = shadowRunId
```

------------------------------------------------------------------------

# 280. Test --- Shadow Fill Fields

断言：

``` text
source = SHADOW
exchangeTradeId = null
executedAt = kline.closeTime
```

------------------------------------------------------------------------

# 281. Test --- Fee

quote fee：

``` text
fee = grossQuote * feeRate
```

PnL 使用该 simulated fee。

------------------------------------------------------------------------

# 282. Test --- Zero Fee

feeRate=0。

断言：

``` text
feeAmount=0
feeQuoteValue=0
```

------------------------------------------------------------------------

# 283. Test --- Invalid Slippage

导致 SELL price \<= 0。

断言：

``` text
SHADOW_INVALID_FILL_PRICE
```

------------------------------------------------------------------------

# 284. Test --- Multiple Independent Positions

同一 Run 多个 Position。

SELL_CANDIDATE 到来时：

``` text
one Position SELL
another HOLD
```

互不合并。

------------------------------------------------------------------------

# 285. Test --- SIGNAL_AND_PROFIT Edge

SELL edge 时利润不足。

之后 RED→RED 利润达标。

断言：

``` text
no new SELL
```

保持正式 V1 语义。

------------------------------------------------------------------------

# 286. Test --- NO_AVAILABLE_CAPITAL

虚拟 capital 用尽。

断言：

``` text
new BUY blocked
existing Position exit evaluation continues
```

------------------------------------------------------------------------

# 287. Test --- One-Event Barrier

Run A 完成 sequence N。

Run B 未完成。

断言 Campaign 不处理 N+1。

------------------------------------------------------------------------

# 288. Test --- Barrier Crash Recovery

A/B 已完成，C 未完成时 crash。

恢复后：

``` text
A/B not duplicated
C completes
sequence N completes
```

------------------------------------------------------------------------

# 289. Test --- Duplicate ExecutionRequest

同 ExecutionRequest 调用 Shadow gateway 两次。

断言：

``` text
one logical Order
one Fill
```

------------------------------------------------------------------------

# 290. Test --- Crash After Fill Commit

Fill 已提交但 observation result 未完成。

重试：

``` text
no second Fill
same economics
same resultHash
```

------------------------------------------------------------------------

# 291. Test --- Rejected BUY Cleanup

execution rejection 后：

``` text
capital reservation released
PENDING_ENTRY not left active
```

------------------------------------------------------------------------

# 292. Test --- Rejected SELL Cleanup

execution rejection 后：

``` text
PENDING_EXIT restored
```

------------------------------------------------------------------------

# 293. Test --- No Old-Edge Auto Retry

旧 BUY Intent execution rejected。

下一 Kline GREEN→GREEN。

断言不创建新 BUY Intent。

------------------------------------------------------------------------

# 294. Test --- Manual Stop

正在处理 sequence N 时 stop。

断言：

``` text
N completes
N+1 not claimed
Campaign COMPLETED
terminationReason = MANUAL_STOP
```

------------------------------------------------------------------------

# 295. Test --- End Time Exclusive

Kline：

``` text
closeTime = endTimeExclusive
```

断言该 Kline 不进入正式 observation。

------------------------------------------------------------------------

# 296. Test --- Observation Count Termination

N=100。

断言恰好处理 100 个 campaign observations。

------------------------------------------------------------------------

# 297. Test --- No Forced Liquidation

Campaign 结束仍有 OPEN Position。

断言：

``` text
no synthetic SELL
Position remains OPEN
```

------------------------------------------------------------------------

# 298. Test --- Run Count Invariant

所有 COMPLETED member：

``` text
acceptedObservationCount equal
```

------------------------------------------------------------------------

# 299. Test --- First/Last Time Invariant

所有 member first/last observation time 相同。

------------------------------------------------------------------------

# 300. Test --- Realtime/Recovery Count

例如：

``` text
90 REALTIME
10 RECOVERY_BACKFILL
```

断言：

``` text
accepted=100
realtime=90
recovery=10
```

------------------------------------------------------------------------

# 301. Test --- Observation Hash Determinism

相同 market facts/provenance：

``` text
same observationEventHash
```

只改变 acceptedAt：

``` text
hash unchanged
```

------------------------------------------------------------------------

# 302. Test --- Recovery Provenance Hash

同 Kline：

``` text
REALTIME
vs RECOVERY_BACKFILL
```

断言 observation hash 不同。

------------------------------------------------------------------------

# 303. Test --- Run Result Hash Determinism

相同 business facts，不同 DB UUID / processing timestamp：

``` text
same resultHash
```

------------------------------------------------------------------------

# 304. Test --- Run Execution Hash Determinism

相同 ordered observation results：

``` text
same runExecutionHash
```

------------------------------------------------------------------------

# 305. Test --- Campaign Execution Hash Determinism

相同 member definitions、events、run results：

``` text
same campaignExecutionHash
```

------------------------------------------------------------------------

# 306. Test --- Frozen Strategy Mutation Detection

模拟 StrategyVersion definition hash 改变。

断言 Campaign FAILED。

------------------------------------------------------------------------

# 307. Test --- Execution Model Mutation Detection

模拟 execution config hash mismatch。

断言 Campaign FAILED。

------------------------------------------------------------------------

# 308. Test --- Rules Revision Change

运行中 SymbolTradingRules revision 改变。

V1 断言不静默切换。

------------------------------------------------------------------------

# 309. Test --- Completed Immutable

Campaign COMPLETED 后：

``` text
cannot add member
cannot change execution model
cannot resume
cannot rewrite hashes
```

------------------------------------------------------------------------

# 310. Test --- Failed Campaign Immutable History

FAILED 后旧 observations/results 保留。

重新开始必须新 Campaign。

------------------------------------------------------------------------

# 311. Test --- Comparator Uses Same Market Reference

Candidate 与 Comparator 同 campaignSequence：

``` text
same referencePrice
same referenceTime
same executionModel
```

------------------------------------------------------------------------

# 312. Test --- Champion Change Does Not Change Comparator

运行期间 Champion 改变。

Comparator member identity/hash 不变。

------------------------------------------------------------------------

# 313. Test --- No Actual Live Fill Comparison In Execution

09A pipeline 不读取真实 Champion Fill 来生成 Comparator Fill。

------------------------------------------------------------------------

# 314. Test --- BigDecimal

所有 price/quantity/fee/PnL simulation 不以 double 作为最终 truth。

------------------------------------------------------------------------

# 315. Test --- No Wall Clock Economics

改变 processing delay / machine current time。

同一 accepted event + frozen inputs：

``` text
same decision economics
same fill economics
same resultHash
```

------------------------------------------------------------------------

# 316. Test --- No Randomness

重复相同 event：

``` text
same execution outcome
```

------------------------------------------------------------------------

# 317. Architecture Test

ArchUnit / Modulith 至少验证：

``` text
shadow does not access market.internal
shadow does not access strategy.internal
shadow does not access trading.internal
shadow does not access portfolio.internal
shadow does not access account.internal
ShadowExecutionGateway does not depend on Binance private client
ShadowExecutionSimulator has no repository dependency
```

------------------------------------------------------------------------

# 318. PostgreSQL Testcontainers

至少覆盖：

``` text
Campaign optimistic lock
member uniqueness
one member one run
observation sequence uniqueness
run observation result uniqueness
duplicate Kline idempotency
duplicate ExecutionRequest idempotency
Order/Fill run isolation
Portfolio run isolation
crash/retry recovery
completed snapshot immutability
hash persistence
concurrent start
concurrent stop
concurrent Kline event delivery
```

------------------------------------------------------------------------

# 319. Performance Test

至少模拟：

``` text
20 Campaign members
1,000 closed-Kline observations
```

验证：

``` text
bounded memory
no N+1 repository query per Position where avoidable
stable barrier
stable hashes
no cross-run state leak
```

V1 不要求超低延迟；15m 策略优先正确性。

------------------------------------------------------------------------

# 320. Implementation Tasks

## Task 1 --- Create Shadow Module Domain

实现：

``` text
ShadowCampaign
ShadowCampaignMember
ShadowRun
ShadowAdmission
ShadowTerminationDefinition
ShadowObservationPolicy
```

## Task 2 --- Implement Campaign Lifecycle

实现：

``` text
CREATED
VALIDATING
READY
RUNNING
STOPPING
COMPLETED
FAILED
CANCELLED
```

及合法 transition。

## Task 3 --- Implement Campaign Definition Freeze

READY 后冻结：

``` text
members
execution model
initial portfolio
termination
observation policy
comparator
```

## Task 4 --- Implement Shadow Admission

完成 32 节 checks。

## Task 5 --- Implement Warm-Up

通过 Market Public API 获取历史 closed Klines。

根据所有 member IndicatorRequirements 计算最大 warm-up。

禁止 warm-up trading。

## Task 6 --- Implement Shared Activation

所有 Run 在同一正式 closed Kline 建立：

``` text
effectiveStartAt
```

## Task 7 --- Implement Observation Event Model

支持：

``` text
REALTIME
RECOVERY_BACKFILL
HEALTHY
RECOVERED
DELAYED
```

及 hash。

## Task 8 --- Implement Gap / Duplicate / Ordering Rules

保证 campaignSequence 连续、单调、幂等。

## Task 9 --- Implement Run-Scoped Signal/Evaluation State

所有 state 绑定：

``` text
SHADOW + shadowRunId
```

## Task 10 --- Implement Virtual Portfolio Isolation

每个 Run 独立 Portfolio / Position / Reservation。

## Task 11 --- Implement ShadowExecutionModelSnapshot

V1 固定：

``` text
CURRENT_CLOSED_BAR_CLOSE
MARKET_ONLY_V1
FULL_FILL_V1
fixed fee rate
fixed slippage rate
```

## Task 12 --- Implement ShadowExecutionSimulator

纯 deterministic BigDecimal calculator。

## Task 13 --- Implement ShadowExecutionGateway

只接受 SHADOW。

不得访问 private exchange API。

## Task 14 --- Reuse Standard Order/Fill

补齐通用：

``` text
executionMode
runScopeId
source
```

如果现有 schema 尚缺。

## Task 15 --- Implement BUY Budget Logic

保证：

``` text
totalDebit <= reserved budget
```

## Task 16 --- Implement SELL / Dust Logic

不可卖 dust 不得 fake-close。

## Task 17 --- Implement Campaign Event Barrier

所有 member 完成 N 后才进入 N+1。

## Task 18 --- Implement Crash Recovery

支持：

``` text
partial member completion
duplicate event
duplicate gateway call
fill committed before result marker
```

## Task 19 --- Implement Finalization

生成：

``` text
ShadowRunExecutionSnapshot
ShadowCampaignExecutionSnapshot
```

及 hashes。

## Task 20 --- Implement Termination

支持：

``` text
MANUAL
END_TIME
CLOSED_OBSERVATION_COUNT
```

默认不强制平仓。

## Task 21 --- Flyway + jOOQ

实现 207\~215 节表结构。

## Task 22 --- Implement Public API

完成 221\~222 节 commands/queries。

## Task 23 --- Implement Modulith Events

完成 227\~229 节。

## Task 24 --- Implement Frontend Projection

完成 Campaign List / Detail / Observation provenance / simulated safety
labels。

## Task 25 --- Implement Observability

完成 metrics / logs。

## Task 26 --- Add Tests

完成 241\~319 节。

------------------------------------------------------------------------

# 321. Acceptance Criteria

完成本规格后必须满足：

1.  Shadow 是独立 execution mode。
2.  Shadow 不等于 Backtest。
3.  Shadow 不等于 Paper。
4.  Shadow 不等于 Live。
5.  Shadow 正式 evidence 是 forward-only。
6.  Campaign 不能 retroactive bulk replay 成正式 Shadow。
7.  ShadowCampaign 可包含 1..N Candidate。
8.  ShadowCampaign 可包含 0..1 Comparator。
9.  Comparator 缺失时 Campaign 仍可运行。
10. Comparator 在 Campaign 内冻结。
11. 当前 Champion 变化不修改已运行 Comparator。
12. Campaign member 在 READY 后冻结。
13. RUNNING 后不能新增 Candidate。
14. Late Candidate 必须新建 Campaign。
15. 每个 member 对应一个 ShadowRun。
16. 每个 Run executionMode = SHADOW。
17. 每个 Run 有独立 virtual Portfolio。
18. 每个 Run 有独立 Position 集。
19. 每个 Run 有独立 Signal State。
20. 每个 Run 有独立 Evaluation scope。
21. 每个 Run 有独立 TradingIntent/Order/Fill。
22. Run 不读取其他 Run 的 capital。
23. Shadow virtual Portfolio 不等于 Live Portfolio。
24. Shadow 不导入 Live open positions。
25. 所有 Campaign members 使用同一 InitialPortfolioDefinition。
26. CANDIDATE member 不允许 DRAFT。
27. Candidate 必须是正式 Shadow-eligible immutable version。
28. Comparator identity 显式冻结。
29. Shadow 完成不自动 CHAMPION。
30. ShadowAdmission 可审计。
31. Admission 验证 member uniqueness。
32. Admission 验证 immutable StrategyVersion。
33. Admission 验证 ConfigSnapshot。
34. Admission 验证 IndicatorRequirements。
35. Admission 验证 warm-up。
36. Admission 验证 execution model。
37. Admission 验证 SymbolTradingRules。
38. Admission 不被 AI override。
39. CampaignDefinitionHash 确定性。
40. CampaignDefinitionHash 不包含 operational timestamps。
41. Campaign lifecycle 支持 CREATED。
42. lifecycle 支持 VALIDATING。
43. lifecycle 支持 READY。
44. lifecycle 支持 RUNNING。
45. lifecycle 支持 STOPPING。
46. lifecycle 支持 COMPLETED。
47. lifecycle 支持 FAILED。
48. lifecycle 支持 CANCELLED。
49. business TradeEligibility rejection 不导致 Campaign FAILED。
50. member unrecoverable system failure 导致 Campaign 无法正式
    COMPLETED。
51. Termination 支持 MANUAL。
52. Termination 支持 END_TIME。
53. END_TIME 是 end-exclusive。
54. Termination 支持 CLOSED_OBSERVATION_COUNT。
55. Campaign end 默认不强制 liquidation。
56. Shadow end 可保留 OPEN Position。
57. Warm-up 是正式 V1 必需。
58. Warm-up bars 来自 IndicatorRequirements。
59. Campaign warm-up 能满足所有 members。
60. Warm-up closed Klines 不计 Shadow observation。
61. Warm-up 不创建 TradingIntent。
62. Warm-up 不创建 Order。
63. Warm-up 不创建 Fill。
64. Warm-up 建立 Signal baseline。
65. 第一正式 Kline edge 相对 warm-up final state。
66. Warm-up不足阻止 Campaign 启动。
67. effectiveStartAt 由正式 closed Market event 建立。
68. 所有 member effectiveStartAt 相同。
69. Market 未 READY 时延迟 activation。
70. requestedStartAt 与 effectiveStartAt 都保留。
71. 正式策略只消费 closed Kline。
72. Shadow 不直接订阅 Binance WebSocket。
73. Shadow 通过 market.api 消费 Market facts。
74. ObservationSource 支持 REALTIME。
75. ObservationSource 支持 RECOVERY_BACKFILL。
76. Recovery backfill 不伪装成 REALTIME。
77. Recovery backfill 按事件时间顺序处理。
78. Recovery 用于保持 Indicator/Signal 连续。
79. Recovery 不允许 retroactive 创建 Campaign。
80. ObservationQuality 可记录恢复/延迟事实。
81. delay threshold 来自 frozen policy。
82. CampaignSequence 严格单调。
83. Duplicate Kline 幂等。
84. Duplicate Kline 不重复 StrategyEvaluation。
85. Duplicate Kline 不重复 Order/Fill。
86. accepted closed Kline revision conflict 不静默改写。
87. stale out-of-order event 不回滚 Signal State。
88. unresolved gap 时不跨 gap 处理。
89. unrecoverable market gap 阻止正式 Campaign completion。
90. Shadow EvaluationKey 包含 shadowRunId。
91. Signal State scope 包含 SHADOW + shadowRunId。
92. 同 StrategyVersion 的不同 Runs SignalState 隔离。
93. StrategyContext.executionMode = SHADOW。
94. Shadow Runtime 仍返回多 Decision EvaluationResult。
95. Shadow 不创建平行 Strategy ReasonCode 体系。
96. BUY Decision 映射 OPEN_POSITION。
97. SELL Decision 映射 CLOSE_POSITION。
98. HOLD/SKIP/NO_ACTION 不创建 TradingIntent。
99. Shadow 复用 TradeEligibilityService。
100. Shadow Eligibility 使用 virtual Portfolio。
101. Shadow 不要求 Live Account readiness。
102. Shadow 不依赖 LIVE_TRADING_ENABLED。
103. LIVE_TRADING_ENABLED=false 时 Shadow 可运行。
104. private account unavailable 时 Shadow 可运行。
105. Shadow 仍要求 Market integrity。
106. Shadow 仍要求 SymbolTradingRules。
107. Shadow virtual capital 耗尽只阻止新 BUY。
108. capital 耗尽不阻止 existing Position management。
109. ShadowExecutionGateway 实现 ExecutionGateway。
110. ShadowExecutionGateway 只接受 SHADOW。
111. ShadowExecutionGateway 不调用 private exchange API。
112. ShadowExecutionGateway 不提交真实 order。
113. V1 timing = CURRENT_CLOSED_BAR_CLOSE。
114. V1 fill reference = accepted Kline close。
115. V1 不读取 next Kline。
116. V1 execution timing limitation 有明确模型标识。
117. ShadowExecutionModelSnapshot immutable。
118. executionModelVersion = SHADOW_EXECUTION_V1。
119. fillPolicy = MARKET_ONLY_V1。
120. partialFillPolicy = FULL_FILL_V1。
121. V1 不使用 uncontrolled randomness。
122. MarketReference 绑定 campaignSequence。
123. MarketReference 绑定 Kline identity/revision。
124. Gateway 不查询任意 latest ticker 作为 fill price。
125. 同 campaignSequence 所有 members 使用同一 reference。
126. BUY slippage = reference\*(1+rate)。
127. SELL slippage = reference\*(1-rate)。
128. slippageRate \>= 0。
129. BUY price conservative round up。
130. SELL price conservative round down。
131. invalid non-positive fill price 不产生 Fill。
132. V1 fee asset = quote asset。
133. fee = grossQuote\*feeRate。
134. feeRate \>= 0。
135. Shadow fee 不覆盖 Live fee。
136. BUY requestedQuoteAmount 包含 fee budget。
137. BUY quantity 先按 fee-adjusted trade budget 计算。
138. BUY quantity floorToStep。
139. BUY totalDebit 不超过 reservation。
140. BUY unused reservation 被释放。
141. SELL 使用 authoritative remainingQuantity。
142. SELL quantity floorToStep。
143. SELL dust 不 fake Fill。
144. SELL dust 不 fake Position CLOSED。
145. execution-time filters 重新检查。
146. Shadow 使用 exchange-neutral SymbolTradingRules。
147. Campaign 固定 rules revision。
148. rules revision 不静默切换。
149. V1 LIMIT 被明确拒绝。
150. V1 normal success 一 Order 一 Fill。
151. Shadow 使用标准 Order entity。
152. Shadow 不创建 ShadowOrder 平行领域。
153. Shadow 使用标准 Fill entity。
154. Shadow 不创建 ShadowFill 平行领域。
155. Shadow Order executionMode = SHADOW。
156. Shadow Order runScopeId = shadowRunId。
157. Shadow Order exchangeOrderId = null。
158. Shadow Fill source = SHADOW。
159. Shadow Fill exchangeTradeId = null。
160. Shadow Fill executedAt = market reference time。
161. Shadow Fill 保存 feeAmount。
162. Shadow Fill 保存 feeAsset。
163. Shadow Fill 保存 feeQuoteValue。
164. BUY Fill 驱动标准 Position OPEN。
165. SELL Fill 驱动标准 Position CLOSED。
166. 多独立 Positions 不合并。
167. SELL_CANDIDATE 对 Positions 独立 ExitPolicy evaluation。
168. SIGNAL_AND_PROFIT 保持 edge 语义。
169. RED→RED 不重新生成 SELL_CANDIDATE。
170. Shadow 复用 FIXED_PROFIT。
171. Shadow 复用 SIGNAL_AND_PROFIT。
172. Shadow 复用 TRAILING_PROFIT。
173. Shadow highest profit 使用正式 closed-Kline valuation。
174. Shadow PnL 使用标准 Fill+Fee。
175. Shadow 不以请求价格计算 authoritative PnL。
176. event-time 驱动策略 as-of。
177. Fill executedAt 使用 event time。
178. wall clock processing delay 不改变经济结果。
179. Campaign event fan-out 给所有 members。
180. member processing order 确定性。
181. memberOrdinal 可审计。
182. member 之间没有 mutable shared portfolio state。
183. 一个 run+sequence 最多一个正式 result。
184. RunObservationResult immutable。
185. RunObservationResult 有 resultHash。
186. 所有 members 完成 N 后才完成 campaign sequence N。
187. V1 使用 one-event barrier。
188. N 未完成时不进入 N+1。
189. Campaign event idempotency key 稳定。
190. Run event idempotency key 稳定。
191. Strategy Evaluation idempotency key 稳定。
192. TradingIntent idempotency 保持正式语义。
193. ExecutionRequest 重试不产生第二逻辑 Order。
194. successful Shadow Order 不产生重复 Fill。
195. crash after Fill commit 可安全恢复。
196. crash before commit 重试得到相同 economics。
197. Shadow 不产生真实 exchange UNKNOWN side-effect ambiguity。
198. 模拟业务拒绝与系统 failure 区分。
199. rejected BUY 释放 capital reservation。
200. rejected BUY 不留下 active PENDING_ENTRY。
201. rejected SELL 恢复 Position state。
202. rejected old edge 不自动生成新 TradingIntent。
203. Observation processing pipeline 从 persisted KlineClosedEvent
     开始。
204. Shadow 不绕过 Market persistence。
205. Market recovery 后 Shadow 继续 ordered processing。
206. Shadow 不需要 private account reconciliation。
207. Run 累计 acceptedObservationCount。
208. Run 累计 realtimeObservationCount。
209. Run 累计 recoveryObservationCount。
210. Run 累计 delayedObservationCount。
211. accepted = realtime + recovery。
212. 所有 COMPLETED members accepted count 相同。
213. 所有 COMPLETED members first observation 相同。
214. 所有 COMPLETED members last observation 相同。
215. Campaign finalization 生成 RunExecutionSnapshot。
216. Campaign finalization 生成 CampaignExecutionSnapshot。
217. ObservationSetHash 按 campaignSequence。
218. ObservationResultSetHash 按 campaignSequence。
219. RunExecutionHash 确定性。
220. CampaignExecutionHash 确定性。
221. operational timestamps 不进入 research hash。
222. DB UUID 不进入 research hash。
223. recovery provenance 进入 ObservationEventHash。
224. COMPLETED execution hashes immutable。
225. frozen Strategy definition hash 变化触发 failure。
226. frozen execution model hash 变化触发 failure。
227. frozen rules revision 不静默变化。
228. Manual stop 完成当前已 claim event。
229. Manual stop 不 claim 下一 event。
230. Manual stop 不删除 open Position。
231. Cancel before start 不生成正式 Shadow execution evidence。
232. COMPLETED Campaign 不能 resume。
233. FAILED Campaign 不直接 resume。
234. 继续观察需要新 Campaign。
235. ShadowExecutionSimulator 是纯 deterministic calculator。
236. Simulator 不访问 DB。
237. Simulator 不访问 Redis。
238. Simulator 不访问 Binance。
239. Simulator 不访问 Account。
240. Simulator 不读取 wall clock。
241. Simulator 不调用 AI。
242. Simulator 不直接 mutate Portfolio。
243. Simulator 不直接 persist Order。
244. Simulator 输出 typed ShadowExecutionOutcome。
245. BUY FILLED outcome 满足 quantity/price/fee invariants。
246. SELL FILLED outcome 满足 quantity/price/fee invariants。
247. fee 不超过 V1 SELL gross proceeds。
248. 金融值使用 BigDecimal。
249. DB 金融值使用 NUMERIC。
250. rounding policy 显式。
251. 相同 simulator inputs 得到相同 outcome。
252. Shadow tables 通过 Flyway 管理。
253. jOOQ 生成/访问 Shadow persistence。
254. Campaign member uniqueness 有 DB constraint。
255. one member one run 有 DB constraint。
256. one campaign+sequence one observation 有 DB constraint。
257. one run+sequence one result 有 DB constraint。
258. one run one execution snapshot。
259. one campaign one execution snapshot。
260. Campaign/Run lifecycle 使用 optimistic locking。
261. 不用一个长 transaction 包住所有 members。
262. barrier crash recovery 支持部分 member 已完成。
263. Public API 不暴露 internal repository。
264. Shadow 只依赖其他模块 Public API。
265. shadow 不访问 market.internal。
266. shadow 不访问 strategy.internal。
267. shadow 不访问 trading.internal。
268. shadow 不访问 portfolio.internal。
269. shadow 不访问 account.internal。
270. Modulith events after commit。
271. 下游按 at-least-once 幂等。
272. event payload 不包含完整 domain graph。
273. Frontend 有 Shadow Campaign List。
274. Frontend 有 Campaign Detail。
275. Frontend 明确区分 REALTIME/RECOVERY_BACKFILL。
276. Frontend 明确标识 SHADOW/SIMULATED。
277. Frontend 不伪造 exchangeOrderId。
278. Frontend 正确显示 Shadow end open positions。
279. Observability 有 campaign counters。
280. Observability 有 observation source/quality counters。
281. Observability 有 processing duration。
282. Metrics 不使用高基数 Campaign/Run ID tags。
283. 日志不包含 private secret。
284. Campaign Membership Freeze Test 通过。
285. Late Candidate Test 通过。
286. Optional Comparator Test 通过。
287. Comparator Freeze Test 通过。
288. Same Initial Portfolio Test 通过。
289. Portfolio Isolation Test 通过。
290. Signal State Isolation Test 通过。
291. Warm-Up Required Test 通过。
292. Warm-Up No Trading Test 通过。
293. Warm-Up Establishes Baseline Test 通过。
294. Warm-Up Final GREEN Test 通过。
295. Shared Effective Start Test 通过。
296. Market Not Ready Delays Activation Test 通过。
297. No Retroactive Start Test 通过。
298. Closed Kline Only Test 通过。
299. Realtime Observation Test 通过。
300. Recovery Backfill Test 通过。
301. Recovery Not Hidden Test 通过。
302. Recovery Maintains Indicator State Test 通过。
303. Gap Barrier Test 通过。
304. Duplicate Kline Test 通过。
305. Revised Accepted Kline Test 通过。
306. Stale Out-of-Order Test 通过。
307. Evaluation Key Test 通过。
308. LIVE Switch Off Test 通过。
309. Private Account Down Test 通过。
310. No Private API Calls Test 通过。
311. Current Closed-Bar Close Test 通过。
312. No Future Data Test 通过。
313. BUY Slippage Test 通过。
314. SELL Slippage Test 通过。
315. Tick Rounding Test 通过。
316. Quote Budget No Overspend Test 通过。
317. Step Size Test 通过。
318. Min Notional Recheck Test 通过。
319. SELL Dust Test 通过。
320. MARKET Only Test 通过。
321. Full Fill Test 通过。
322. Shadow Order Fields Test 通过。
323. Shadow Fill Fields Test 通过。
324. Fee Test 通过。
325. Zero Fee Test 通过。
326. Invalid Slippage Test 通过。
327. Multiple Independent Positions Test 通过。
328. SIGNAL_AND_PROFIT Edge Test 通过。
329. NO_AVAILABLE_CAPITAL Test 通过。
330. One-Event Barrier Test 通过。
331. Barrier Crash Recovery Test 通过。
332. Duplicate ExecutionRequest Test 通过。
333. Crash After Fill Commit Test 通过。
334. Rejected BUY Cleanup Test 通过。
335. Rejected SELL Cleanup Test 通过。
336. No Old-Edge Auto Retry Test 通过。
337. Manual Stop Test 通过。
338. End Time Exclusive Test 通过。
339. Observation Count Termination Test 通过。
340. No Forced Liquidation Test 通过。
341. Run Count Invariant Test 通过。
342. First/Last Time Invariant Test 通过。
343. Realtime/Recovery Count Test 通过。
344. Observation Hash Determinism Test 通过。
345. Recovery Provenance Hash Test 通过。
346. Run Result Hash Determinism Test 通过。
347. Run Execution Hash Determinism Test 通过。
348. Campaign Execution Hash Determinism Test 通过。
349. Frozen Strategy Mutation Detection Test 通过。
350. Execution Model Mutation Detection Test 通过。
351. Rules Revision Change Test 通过。
352. Completed Immutable Test 通过。
353. Failed Campaign Immutable History Test 通过。
354. Comparator Same Market Reference Test 通过。
355. Champion Change Does Not Change Comparator Test 通过。
356. No Actual Live Fill Comparison Test 通过。
357. BigDecimal Test 通过。
358. No Wall Clock Economics Test 通过。
359. No Randomness Test 通过。
360. ArchUnit / Spring Modulith tests 通过。
361. PostgreSQL Testcontainers tests 通过。
362. bounded-memory/performance test 通过。
363. `mvn test` 通过。
364. `mvn verify` 通过。

------------------------------------------------------------------------

# 322. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Shadow Domain:
- Campaign lifecycle:
- Run lifecycle:
- member freeze:
- comparator semantics:
- termination semantics:

Admission:
- checks:
- candidate eligibility:
- warm-up validation:
- symbol/rules validation:

Warm-Up:
- max required bars:
- signal baseline:
- no-trading guarantee:

Observation:
- effectiveStartAt:
- campaignSequence:
- REALTIME:
- RECOVERY_BACKFILL:
- gap handling:
- duplicate handling:
- revision conflict handling:

Isolation:
- virtual portfolios:
- Signal State scope:
- Evaluation scope:
- Order/Fill run scope:

Execution Model:
- version:
- timing policy:
- fill policy:
- partial fill policy:
- fee model:
- slippage model:
- rounding:
- symbol rules revision:

Shadow Execution:
- BUY budget:
- SELL quantity:
- filter recheck:
- dust:
- Order lifecycle:
- Fill semantics:
- idempotency:

Campaign Barrier:
- event claim:
- per-member result:
- crash recovery:

Finalization:
- observationSetHash:
- runExecutionHash:
- campaignExecutionHash:
- open-position behavior:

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

Deferred to QSP-09B:
- Shadow performance metrics
- realtime/recovery coverage evaluation
- Candidate-vs-Comparator metrics
- minimum observation evidence
- Shadow robustness evaluation
- Promotion evidence snapshot

Deferred to Promotion Gate:
- automatic/manual eligibility rules for CHAMPION
- current Champion replacement
- approval workflow
- production activation

Deferred to Live:
- private account readiness
- exchange order submission
- user-data Fill stream
- order reconciliation
- account/position reconciliation

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 323. Final Constraint

09A 必须始终保持：

``` text
frozen StrategyVersion / ConfigSnapshot
+ frozen Campaign members
+ same InitialPortfolioDefinition
+ same ShadowExecutionModel
+ same accepted real-time Market event sequence
→ isolated ShadowRuns
→ same Strategy/Trading domain chain
→ simulated Order/Fill only
→ immutable execution facts
```

正式 V1：

``` text
Warm-up:
    historical closed Klines
    indicator/signal state only
    no trading
    not Shadow evidence

Formal observation:
    forward-only after Campaign admission
    closed Klines only

Normal event:
    source = REALTIME

Temporary market recovery:
    source = RECOVERY_BACKFILL
    process in event-time order
    preserve provenance

Execution:
    MARKET_ONLY_V1
    CURRENT_CLOSED_BAR_CLOSE
    FULL_FILL_V1
    deterministic fee/slippage
    no private exchange side effect

Termination:
    no forced liquidation
    preserve final open virtual positions
```

严格禁止：

``` text
historical replay
→ relabel as Shadow

current Champion changes
→ mutate Campaign comparator

Campaign RUNNING
→ append late Candidate

Shadow BUY
→ debit real exchange account

Shadow SELL
→ sell real BTC

ShadowExecutionGateway
→ call Binance private trading API

different Campaign members
→ query different arbitrary latest prices

recovery backfill
→ hide as REALTIME

missing Kline
→ silently skip and continue

accepted Kline correction
→ rewrite completed Shadow history

No Selection / weak research evidence
→ AI bypass admission

Shadow COMPLETED
→ automatically CHAMPION

Shadow order
→ fabricate real exchangeOrderId

Campaign end
→ silently force-liquidate positions
```

最终链路：

``` text
Research Candidate
→ immutable StrategyVersion
→ ShadowAdmission
→ frozen ShadowCampaign
→ warm-up
→ shared effectiveStartAt
→ REALTIME / marked RECOVERY_BACKFILL closed Klines
→ campaignSequence
→ isolated ShadowRun
→ Indicator
→ Signal
→ Signal Edge
→ StrategyEvaluationResult
→ TradingIntent
→ TradeEligibility
→ ShadowExecutionGateway
→ standard simulated Order / Fill
→ virtual Position / Portfolio / PnL
→ ShadowRunObservationResult
→ one-event barrier
→ immutable RunExecutionHash
→ immutable CampaignExecutionHash
```

只有当 QSP 能证明：

``` text
Candidate 没有看到未来，
所有比较成员看到相同市场事件，
每个成员资金与状态完全隔离，
恢复数据没有被伪装成实时数据，
模拟成交没有任何真实交易副作用，
运行结束后事实不可被回写，
```

Shadow 才能成为从 Walk-Forward 研究走向后续 Promotion Gate / Live
Trading 之前可信的前向证据层。
