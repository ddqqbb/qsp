> **SPEC-M4-W08-ENTRY-01 / Issue #57 candidate — NOT CANONICAL / PENDING HUMAN RE-REVIEW.** QSP-INDEX v1.3 continues to select QSP-05F v1.2 and QSP-15G v1.3. Existing Issue #44 candidate wording below is historical; no new rule takes effect from this copy.

# QSP-05F PnL 与 Profit Exit v1.3

> **Project**: Quant Strategy Platform（QSP）
> **Module**: `portfolio` / `strategy` / `trading` integration
> **Capability**: PnL / Profit Eligibility / Exit Policy
> **Backend**: `unx`
> **Java Root Package**: `com.qsp`
> **Document Version**: v1.3（Issue #57 候选；NOT CANONICAL / PENDING HUMAN RE-REVIEW）
> **Prior revision scope (historical)**: SPEC-M4-W07-B02-FIN-01 / Issue #44；仅在已验收 v1.1 上补充 W07-B02 收益率/阈值、逐笔 TradeRecord、估算退出费及 point-in-time 估值/READY 合同。§16.1 G1、SELL 基础资产手续费 G2、§13/05D §33.1 G3 原样保留；v1.0/v1.1 均留作历史。本候选按 [Human Direction 6084902564](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) 定稿四项金融裁决，仍须同一 PR #45 的 Human Re-Review、人工合并和准确 main CI 方可成为 Canonical；不授权 B02 业务实施。
> **Document Type**: Codex Development Specification
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.1.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.1.md`
> - `QSP-05E-Paper-Execution-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的权威 PnL 语义与 Profit Exit 模型。

必须回答：

```text
一个 Position 实际花了多少钱？
现在如果卖出预计赚/亏多少？
已经卖出的部分实际赚/亏多少？
什么时候满足利润条件？
Signal 与 Profit 条件如何组合？
Trailing Profit 如何工作？
```

核心原则：

> **PnL 必须基于实际 Fill 和 Fee，而不是请求价格、Kline 信号价格或配置 feeRate。**

---

# 2. Fundamental Formula

完整买入成本：

```text
AcquisitionCost
=
BuyQuoteAmount
+
BuyFeeQuoteValue
```

净卖出收入：

```text
NetSellIncome
=
SellQuoteAmount
-
SellFeeQuoteValue
```

实际净利润：

```text
NetProfit
=
NetSellIncome
-
ReleasedAcquisitionCost
```

完整 Position 全部关闭时：

```text
NetProfit
=
Actual Sell Proceeds
- Buy Cost
- Buy Fee
- Sell Fee
```

---

# 3. Profit Rate

统一定义：

```text
NetProfitRate
=
NetProfit / AcquisitionCost
```

对于部分退出：

```text
RealizedProfitRate
=
RealizedNetProfit / ReleasedAcquisitionCost
```

禁止使用：

```text
(sellPrice - buyPrice) / buyPrice
```

冒充净收益率。

---

# 4. Scope

本规格包含：

```text
cost basis
realized PnL
unrealized PnL
portfolio PnL aggregation
fee-aware valuation
partial exit cost release
profit eligibility
fixed profit exit
signal + profit exit
trailing profit exit
deep hold
peak profit tracking
reason/evidence
determinism
tests
```

---

# 5. Non-Goals

本规格不定义：

```text
tax accounting
FIFO across independent positions
margin/leverage/futures PnL
multi-currency accounting engine
portfolio optimization
stop-loss strategy research
```

V1 为 Spot 独立 Position。

---

# 6. PnL Ownership

建议把纯计算模型放在：

```text
portfolio.domain
```

例如：

```text
PositionPnLCalculator
PositionValuation
PortfolioPnLAggregator
```

Strategy 的 ExitPolicy 消费计算结果。

Trading 不自己重新计算另一套利润。

---

# 7. Single Source of PnL Semantics

必须避免：

```text
Backend PnL formula A
Frontend PnL formula B
Backtest PnL formula C
AI prompt PnL formula D
```

正式 PnL 由后端统一计算。

Frontend 只展示。

Backtest/Paper/Live 复用同一计算语义。

---

# 8. Entry Fill Facts

Position Entry 可能有多个 Fill：

```text
Fill 1
Fill 2
Fill 3
```

定义：

```text
GrossBuyQuoteAmount
=
Σ entryFill.quoteAmount
```

---

# 9. Entry Fee

定义：

```text
EntryFeeQuoteValue
=
Σ entryFill.feeQuoteValue
```

前提是 Fee conversion 已完成。

---

# 10. Acquisition Cost

定义：

```text
AcquisitionCost
=
GrossBuyQuoteAmount
+
EntryFeeQuoteValue
```

这是 Position 成本基础。

---

# 11. Base-Asset Entry Fee

若：

```text
BUY gross quantity = 0.020 BTC
fee = 0.00002 BTC
```

则 Position 实际 acquired quantity：

```text
0.01998 BTC
```

同时 fee 的 quote value 仍计入经济成本。

实现必须避免：

```text
既减少 quantity
又错误地把同一 fee 重复扣两次经济价值
```

---

# 12. Fee Accounting Policy

必须区分：

```text
asset quantity effect
economic fee value
```

Fee 对资产数量的实际影响按 Exchange Fill fact 处理；

PnL 的经济成本统一使用：

```text
feeQuoteValue
```

并通过测试证明没有 double-count。

---

# 13. Fee Conversion Readiness

如果任何必要 Fill：

```text
feeQuoteValue = unresolved
```

则权威：

```text
FINAL_REALIZED_PNL
```

不能标记完整。

原始 Fill 的 `PENDING` / `UNAVAILABLE` 不得修改或用零替代。只有 QSP-05D v1.1 §33.1 的可信、只追加 `FeeValuationEvidence` 被验证并作为唯一有效估值选中后，后续应用才可使用其 `feeQuoteValue`；应用需绑定证据身份。没有证据时不执行 Position/Portfolio 经济变更，不完成最终结算或 `READY`。后续不同证据不能静默改写已应用的 realized PnL。

可返回：

```text
PnLStatus = PENDING_FEE_VALUATION
```

---

# 14. PnL Status

建议：

```text
READY
PENDING_FEE_VALUATION
PENDING_MARKET_VALUATION
INCOMPLETE_EXECUTION_FACTS
```

不要用 `0` 表示“暂时算不了”。

---

# 15. Remaining Cost Basis

Position 部分卖出后必须维护：

```text
remainingCostBasis
```

或能够确定性推导。

---

# 16. Partial Exit Cost Allocation

V1 一个 Position 来自一个 Entry Intent，可包含多个 Entry Fill，但不支持 scale-in。

因此按数量比例释放成本：

```text
ReleasedCostBasis
=
CostBasisBeforeExit
×
SoldQuantity
/
RemainingQuantityBeforeExit
```

最终一次关闭：

```text
ReleasedCostBasis = all remaining cost basis
```

避免 rounding residual。

## 16.1 唯一部分退出 FinancialMathPolicy（SPEC-M4-FIN-01 G1）

本规则由 `portfolio.domain` 的统一 `FinancialMathPolicy` 定义，Paper、Backtest、Shadow、Live 和后续 W07 使用相同语义。本 v1.1 是规格，不要求在本规格 PR 实现代码。

对完整、权威且相互一致的退出前数量和成本，部分 SELL 必须满足 `remainingQuantityBefore > 0`、`remainingCostBasisBefore ≥ 0`、`0 < soldBaseQuantity < remainingQuantityBefore`。先用未舍入的 `BigDecimal.multiply` 求 `remainingCostBasisBefore × soldBaseQuantity`。按 QSP-00 §12 的“Scale、RoundingMode 或能够确定性推导”规则，先将这个乘积与 `remainingQuantityBefore` 的十进制比值约为最简分数：分母仅含因子 2、5 时，商为有限十进制，其最小精确小数位数由这两个因子的指数确定，执行不舍入的精确 `BigDecimal.divide` 并保留精确结果，不强制 24 位；否则商为无限小数，使用 `BigDecimal.divide(remainingQuantityBefore, 24, RoundingMode.HALF_EVEN)`，其中 24 是小数位 scale。不得对有限商调用 `setScale(24)`。

当 `remainingCostBasisBefore > 0` 且 `0 < soldBaseQuantity < remainingQuantityBefore` 时，**舍入后的**结果必须同时满足 `0 < releasedCostBasis < remainingCostBasisBefore`、`remainingCostBasisAfter > 0` 和 `remainingQuantityAfter > 0`。若 scale 24 / `HALF_EVEN` 使释放成本变为零或全部剩余成本，即使 `releasedCostBasis + remainingCostBasisAfter = remainingCostBasisBefore` 仍成立，也必须 `REJECT / FINANCIAL_APPLICATION_BLOCKED`：不得提交 Order、Position、Portfolio、资本结算或已实现 PnL 的经济变更，不得提交 Fill 的 `APPLIED` 标记。`remainingCostBasisBefore = 0` 属于 §100 的独立零成本判定，不得当作正常正成本部分退出。

每笔部分退出后，`remainingCostBasisAfter = remainingCostBasisBefore − releasedCostBasis`，使用精确减法，不再舍入。PostgreSQL 无精度/scale 上限的 `NUMERIC` 必须保存该后策略结果，不做第二次隐式舍入。最终仅当真实 `soldBaseQuantity == remainingQuantityBefore` 时，直接释放全部实际 `remainingCostBasisBefore`，令剩余数量与成本都精确为零，不再做除法；有任何真实剩余/dust 不得强制 CLOSED。负数、超卖、缺失来源或不一致的成本/数量必须拒绝。该 24 位规则仅适用于**无限小数的部分退出成本比例除法**，不适用于 Fill、价格、持仓数量、手续费换算、利润率或其他财务字段。

规范向量（十进制值精确比较）：

| 退出前成本 C | 退出前数量 Q | 本次交易数量 q | 结果 |
|---|---:|---:|---|
| `1` | `3` | `1` | 释放 `0.333333333333333333333333`；余 `0.666666666666666666666667` |
| `0.666666666666666666666667` | `2` | `2` | 最终退出释放全部 `0.666666666666666666666667`；余 `0` |
| `2` | `4` | `1` | 有限商精确释放 `0.5`；余 `1.5`，不强制 scale 24 |
| `0.000000000000000000000001` | `3` | `1` | 无限商按 24 位变为 `0`，必须拒绝，不得声称零成本已处置 |
| `0.000000000000000000000001` | `3` | `2` | 精确商 `0.000000000000000000000000666666…` 按 24 位 `HALF_EVEN` 变为全部 `0.000000000000000000000001`；成本余 `0`、数量余 `1`，必须 `REJECT / FINANCIAL_APPLICATION_BLOCKED`，不得提交任何经济变更或 `APPLIED` |
| `1` | `3` | `0` / `4` | 非正数量 / 超卖，必须拒绝 |
| `1` | `3` | `1` 后尚余 `2` | 不得因为执行订单终态而把剩余数量当 dust 清零 |

`HALF_EVEN` 的舍入原语应验证两个精确中点：`1.0000000000000000000000005` 在 scale 24 时向偶数尾位舍为 `1.000000000000000000000000`；`1.0000000000000000000000015` 向偶数尾位进为 `1.000000000000000000000002`。这两个有限十进制**不是**成本释放向量：依本规则，有限商必须保持精确，因此不会被舍入。无限十进制商不可能恰好是有限 scale 24 的中点；上述向量只证明所指定 `RoundingMode` 的临界行为，不授权对有限商调用 `setScale(24)`。

---

# 17. Why Proportional Cost

Position 内部的 Entry Fills 共同构成一个独立 Position。

V1 不需要：

```text
FIFO lots
LIFO lots
specific lot selection
```

比例成本足够且确定。

---

# 18. Cost Conservation

必须保持：

```text
Σ ReleasedCostBasis
+
RemainingCostBasis
=
Original AcquisitionCost
```

每笔已应用退出的 `releasedCostBasis` 与 `remainingCostBasis` 以精确减法保持上述恒等式；舍入残差留在实际剩余成本中。最终真实全额退出释放全部残余成本，不能容许隐式差额，也不能把非零持仓视作已关闭。

---

# 19. Sell Proceeds

每个 Exit Fill：

```text
GrossSellQuoteAmount
=
fill.quoteAmount
```

---

# 20. Exit Fee

```text
ExitFeeQuoteValue
=
fill.feeQuoteValue
```

---

# 21. Net Sell Income

```text
NetSellIncome
=
GrossSellQuoteAmount
-
ExitFeeQuoteValue
```

---

# 22. Realized PnL Per Exit Allocation

```text
RealizedNetProfit
=
NetSellIncome
-
ReleasedCostBasis
```

---

# 23. Position Cumulative Realized PnL

```text
PositionRealizedPnL
=
Σ realized PnL from accepted exit fills/settlements
```

必须幂等。

---

# 24. Closed Position

完整关闭后：

```text
RemainingQuantity = 0
RemainingCostBasis = 0
```

并且：

```text
PositionRealizedPnL
=
Total Net Sell Income
-
Original AcquisitionCost
```

---

# 25. Unrealized PnL

对于仍持有部分：

```text
EstimatedNetExitIncome
=
EstimatedGrossSellValue
-
EstimatedExitFee
```

```text
UnrealizedPnL
=
EstimatedNetExitIncome
-
RemainingCostBasis
```

---

# 26. Estimated Gross Sell Value

```text
EstimatedGrossSellValue
=
SellableRemainingQuantity
×
ValuationPrice
```

ValuationPrice 必须有：

```text
source
asOf
```

---

# 27. Estimated Exit Fee

V1 必须使用明确：

```text
ExitFeeEstimationPolicy
```

不能把当前 Unrealized PnL 有时算费、有时不算费。

---

# 28. V1 Exit Fee Estimation

推荐：

```text
Paper/Backtest/Shadow:
configured execution fee model

Live:
current applicable configured fee estimate for valuation only
```

但实际结算后：

```text
Exchange actual Fill fee
```

永远覆盖估算。

---

# 29. Estimated vs Actual

必须命名清楚：

```text
estimatedUnrealizedPnL
actualRealizedPnL
```

UI 不应把未实现估算显示成已实现实际利润。

---

# 30. Unrealized Profit Rate

```text
UnrealizedProfitRate
=
UnrealizedPnL / RemainingCostBasis
```

若：

```text
RemainingCostBasis = 0
```

则不得除零。

---

# 31. Valuation Price

正式 V1 Portfolio/Strategy valuation 推荐：

```text
latest accepted CLOSED Kline close
```

避免使用未来数据。

---

# 32. Live UI Price

UI 可额外显示实时：

```text
mark price
```

但若它与正式 Strategy Exit valuation 不同，必须标记：

```text
Realtime Display
vs
Strategy Valuation
```

---

# 33. Position Valuation

建议：

```text
PositionValuation
├── positionId
├── valuationPrice
├── valuationTime
├── remainingQuantity
├── remainingCostBasis
├── estimatedGrossSellValue
├── estimatedExitFee
├── estimatedNetExitIncome
├── unrealizedPnL
├── unrealizedProfitRate
├── realizedPnL
└── status
```

---

# 34. Portfolio Aggregation

```text
PortfolioRealizedPnL
=
Σ PositionRealizedPnL
```

```text
PortfolioUnrealizedPnL
=
Σ Open Position UnrealizedPnL
```

```text
TotalPnL
=
RealizedPnL + UnrealizedPnL
```

---

# 35. Portfolio Equity

与 05A 对齐：

```text
Equity
=
availableCapital
+ frozenCapital
+ estimated net market value of open positions
```

在无外部 cash flow 时，应与：

```text
initialCapital
+ realizedPnL
+ unrealizedPnL
```

可 reconciliation。

---

# 36. No Double Count

如果卖出后：

```text
net proceeds
```

已经进入 availableCapital，

计算 Equity 时不能再额外加一次：

```text
realizedPnL
```

Realized PnL 是解释收益来源，不是额外现金 Bucket。

---

# 37. Profit Eligibility

定义：

> Position 当前是否满足某个 ExitPolicy 的利润条件。

它与：

```text
Signal SELL_CANDIDATE
```

是不同维度。

---

# 38. Temporary Default

早期实验参数：

```text
minProfitRate ≈ 1%
```

但只是：

```text
StrategyConfigSnapshot
```

中的可配置研究参数。

不得硬编码：

```java
0.01
```

---

# 39. Profit Eligibility Result

建议：

```text
ProfitEligibility
├── eligible
├── currentNetProfit
├── currentNetProfitRate
├── requiredProfitRate
├── valuation
├── reasonCode
└── evidence
```

---

# 40. Profit Threshold Comparison

推荐：

```text
currentNetProfitRate >= minProfitRate
```

则：

```text
PROFIT_TARGET_REACHED
```

否则：

```text
PROFIT_NOT_ELIGIBLE
```

---

# 41. BigDecimal Comparison

使用：

```java
current.compareTo(required) >= 0
```

不要使用：

```text
double
==
```

---

# 42. Exit Modes

V1 正式支持三个策略：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

对应早期：

```text
Mode A
Mode B
Mode C
```

---

# 43. ExitPolicy Interface

建议：

```java
public interface ExitPolicy {
    ExitPolicyType type();

    ExitEvaluation evaluate(
        PositionContext position,
        PositionValuation valuation,
        SignalSnapshot signal,
        ExitDefinition definition,
        TimeContext timeContext
    );
}
```

必须保持：

```text
pure
deterministic
I/O-free
```

---

# 44. ExitEvaluation

建议：

```text
ExitEvaluation
├── action
├── primaryReasonCode
├── reasonCodes
├── evidence
└── stateUpdate
```

Action：

```text
SELL
HOLD
DEEP_HOLD
```

---

# 45. Mode A — FIXED_PROFIT

规则：

```text
if currentNetProfitRate >= minProfitRate
    SELL
else
    HOLD
```

不要求 SELL Signal。

---

# 46. Mode A Evidence

至少：

```text
positionId
currentNetProfitRate
minProfitRate
valuationPrice
estimatedExitFee
```

---

# 47. Mode B — SIGNAL_AND_PROFIT

这是早期默认实验模式。

规则：

```text
SELL_CANDIDATE
AND
currentNetProfitRate >= minProfitRate
→ SELL
```

否则：

```text
HOLD
```

---

# 48. Mode B Signal Requirement

必须使用：

```text
Signal Edge = SELL_CANDIDATE
```

而不是简单：

```text
SignalState == RED
```

避免每根 RED Kline 重复触发同一语义。

---

# 49. Mode B No Profit

如果：

```text
SELL_CANDIDATE = true
profit = 0.4%
minProfitRate = 1%
```

则：

```text
HOLD
Reason = PROFIT_NOT_ELIGIBLE
```

---

# 50. Mode B No Signal

如果：

```text
profit = 3%
SELL_CANDIDATE = false
```

则：

```text
HOLD
Reason = NO_SIGNAL_EDGE
```

不能仅因盈利自动卖出。

---

# 51. Independent Position Mode B

同一 SELL_CANDIDATE：

```text
Position A profit 2.0% → SELL
Position B profit 0.3% → HOLD
Position C profit -1.0% → HOLD / DEEP_HOLD
```

不能 Sell All。

---

# 52. Mode C — TRAILING_PROFIT

目的：

> Position 达到一定盈利后，不立即固定卖出，而是跟踪峰值；当利润从峰值回撤达到阈值时锁定利润。

---

# 53. Trailing Definition

建议：

```text
TrailingProfitDefinition
├── activationProfitRate
├── trailingDrawdownRate
├── minimumExitProfitRate
└── requireSellSignal
```

---

# 54. Trailing Activation

例如：

```text
activationProfitRate = 1%
```

当：

```text
currentProfitRate >= activationProfitRate
```

进入：

```text
trailing active
```

---

# 55. Peak Tracking

激活前后都可以持续记录：

```text
highestProfitRate
```

但 Trailing trigger 只在激活后生效。

---

# 56. Trailing Drawdown

推荐定义：

```text
profitDrawdown
=
highestProfitRate
-
currentProfitRate
```

当：

```text
profitDrawdown >= trailingDrawdownRate
```

形成 Trailing exit candidate。

---

# 57. Minimum Exit Profit

为避免：

```text
peak 1.1%
current 0.1%
```

仍按 trailing 卖出，可以设置：

```text
minimumExitProfitRate
```

规则：

```text
trailing triggered
AND currentProfitRate >= minimumExitProfitRate
```

才 SELL。

---

# 58. Trailing Example

配置：

```text
activation = 1.0%
drawdown = 0.5%
minimumExit = 0.3%
```

路径：

```text
0.8% → not active
1.2% → active, peak 1.2%
1.8% → peak 1.8%
1.5% → drawdown 0.3%, HOLD
1.2% → drawdown 0.6%, SELL
```

---

# 59. Trailing Signal Requirement

如果：

```text
requireSellSignal = true
```

则：

```text
trailing trigger
AND SELL_CANDIDATE
→ SELL
```

如果 false：

```text
trailing trigger
→ SELL
```

必须在 StrategyVersion ExitDefinition 中固定。

---

# 60. Trailing State

Position 至少需要：

```text
highestProfitRate
highestProfitRateAt
```

如需：

```text
trailingActivatedAt
```

可增加。

不要把瞬时 Runtime 内存作为唯一状态。

---

# 61. Trailing Determinism

同一：

```text
market sequence
fills
fees
strategy config
```

必须得到相同：

```text
peak sequence
trigger point
exit decision
```

---

# 62. DEEP_HOLD

当 Position 亏损或暂不满足退出条件时，策略可以：

```text
HOLD
```

或显式：

```text
DEEP_HOLD
```

---

# 63. Deep Hold Is Not Loss Realization

DEEP_HOLD 不修改：

```text
acquisitionCost
remainingQuantity
realizedPnL
```

它只是 Position 管理状态。

---

# 64. Deep Hold Re-Evaluation

每个新的有效策略周期仍重新评估：

```text
valuation
profit eligibility
signal
exit policy
```

未来可能从：

```text
DEEP_HOLD → PENDING_EXIT → CLOSED
```

---

# 65. No Forced Stop Loss

V1 不默认：

```text
loss <= X → SELL
```

但架构必须允许未来增加：

```text
STOP_LOSS
TIME_STOP
VOLATILITY_EXIT
```

作为新的 ExitPolicy。

---

# 66. ExitDefinition

建议：

```text
ExitDefinition
├── policyType
├── minProfitRate nullable
├── activationProfitRate nullable
├── trailingDrawdownRate nullable
├── minimumExitProfitRate nullable
├── requireSellSignal
├── schemaVersion
└── parameters
```

---

# 67. Definition Validation

例如：

```text
FIXED_PROFIT requires minProfitRate
SIGNAL_AND_PROFIT requires minProfitRate
TRAILING_PROFIT requires activation + drawdown + minimum
```

无效配置在 StrategyVersion freeze 前拒绝。

---

# 68. Parameter Range

V1 至少验证：

```text
minProfitRate >= 0
activationProfitRate >= 0
trailingDrawdownRate > 0
minimumExitProfitRate >= 0
```

允许未来研究负值退出时，再显式扩展。

---

# 69. Strategy Runtime Integration

Runtime 对每个可管理 Position：

```text
resolve Position's originating StrategyVersion
→ resolve ExitDefinition
→ calculate PositionValuation
→ evaluate ExitPolicy
→ produce SELL/HOLD
```

---

# 70. No DB in ExitPolicy

ExitPolicy 不允许：

```text
query PositionRepository
query Market DB
query Binance
call AI
```

所有输入由：

```text
StrategyContext
PositionContext
Valuation
Signal
Definition
```

提供。

---

# 71. No Wall Clock

ExitPolicy 不直接：

```java
Instant.now()
```

使用：

```text
TimeContext
```

---

# 72. Signal Separation

PnL Calculator 不知道：

```text
GREEN
RED
SELL_CANDIDATE
```

ExitPolicy 才组合：

```text
PnL facts + Signal facts
```

---

# 73. Profit Reason Codes

至少：

```text
PROFIT_NOT_ELIGIBLE
PROFIT_TARGET_REACHED
TRAILING_NOT_ACTIVATED
TRAILING_ACTIVE
TRAILING_DRAWDOWN_NOT_REACHED
TRAILING_STOP_TRIGGERED
DEEP_HOLD_ACTIVE
PNL_NOT_READY
FEE_VALUATION_PENDING
MARKET_VALUATION_NOT_READY
```

---

# 74. Evidence

SELL/HOLD Evidence 至少应能包含：

```text
positionId
exitPolicyType
valuationPrice
remainingCostBasis
estimatedNetExitIncome
currentNetProfit
currentNetProfitRate
requiredProfitRate
highestProfitRate
trailingDrawdown
sellSignalEdge
feeEstimate
valuationTime
```

只保存适用字段。

---

# 75. PnL Snapshot

建议：

```text
PositionPnLSnapshot
```

用于：

```text
Research
UI
Exit evidence
Backtest metrics
```

---

# 76. Snapshot Fields

建议：

```text
snapshotId
positionId
asOf
valuationPrice
remainingQuantity
remainingCostBasis
realizedPnL
unrealizedPnL
unrealizedProfitRate
highestProfitRate
status
createdAt
```

V1 是否单独持久化每根 Kline 可按性能决定。

---

# 77. Decision Evidence First

即使不保存所有 PnL Snapshot，StrategyDecision Evidence 必须保存当时关键 PnL 数字。

这样未来能解释：

```text
为什么卖？
为什么没卖？
```

---

# 78. Realized Trade Record

Position 完全或部分退出后可形成：

```text
TradeRecord
```

建议：

```text
tradeId
positionId
entryCostBasis
sellQuantity
grossSellAmount
sellFeeQuoteValue
netSellIncome
releasedCostBasis
realizedPnL
realizedProfitRate
openedAt
exitExecutedAt
holdingDuration
```

---

# 79. TradeRecord Granularity

V1 推荐：

```text
one realized trade record per exit settlement allocation
```

完整 Position 可通过聚合得到总结果。

如果只允许一次完整退出，则自然只有一个。

---

# 80. Trade Record Immutability

基于最终 Fill/Fee 结算后：

```text
TradeRecord
```

应不可变。

如果 fee conversion 尚未完成：

先保持：

```text
settlement pending
```

不要生成错误最终 PnL。

---

# 81. Portfolio Realized Update

每次完成 Exit settlement：

```text
Portfolio.realizedPnL += realizedNetProfit
```

并把：

```text
net sell income
```

进入 availableCapital。

必须幂等。

---

# 82. Partial Exit Portfolio Update

Partial Sell：

```text
released cost basis
```

从：

```text
positionCapital
```

移除。

```text
net sell income
```

进入：

```text
availableCapital
```

差额成为：

```text
realizedPnL
```

---

# 83. Accounting Identity

部分退出后应满足：

```text
New CostBasisCapital
=
Old CostBasisCapital
+
RealizedPnL from settlement
```

在无外部 cash flow 且考虑一致费用定义时可 reconciliation。

---

# 84. Portfolio Capital Utilization

05A 的 `capitalUtilization` 应使用成本占用视角。

推荐正式定义为：

```text
capitalUtilization
=
(frozenCapital + positionCapital)
/
(availableCapital + frozenCapital + positionCapital)
```

当分母：

```text
<= 0
```

返回：

```text
0 or NOT_AVAILABLE
```

V1 推荐 `NOT_AVAILABLE` 内部语义，UI 可显示 `--`。

---

# 85. Why Not Equity Denominator

如果用 Equity：

```text
price rises
→ utilization falls
```

即使实际没有释放任何资本。

对于“资金占用率”，成本账本分母更稳定。

因此正式 V1 采用：

```text
cost-based utilization
```

覆盖 05A 中尚待固定的候选定义。

---

# 86. Capital Utilization Is Not Risk

它只是：

```text
allocation occupancy metric
```

不是：

```text
VaR
leverage
risk score
```

---

# 87. Portfolio Accounting Identity

定义：

```text
CostBasisCapital
=
availableCapital
+ frozenCapital
+ positionCapital
```

无外部资金流时：

```text
CostBasisCapital
=
initialCapital
+ realizedPnL
```

---

# 88. Equity Identity

定义：

```text
Equity
=
CostBasisCapital
+ unrealizedPnL
```

等价：

```text
Equity
=
initialCapital
+ realizedPnL
+ unrealizedPnL
```

前提：

```text
no external cash flow
```

---

# 89. External Cash Flow

V1 Virtual Run：

```text
no in-run deposit/withdrawal
```

Live Account 外部变动不应被当成策略 PnL。

未来若支持：

```text
PortfolioAdjustment
```

需单独建模。

---

# 90. PnL Reconciliation

必须能够验证：

```text
Fill facts
→ Position cost basis
→ Trade realized PnL
→ Portfolio realized PnL
→ Equity
```

链条一致。

---

# 91. No Frontend Recalculation

Frontend 不应重新：

```text
buyPrice/sellPrice
```

计算“利润”。

API 返回：

```text
authoritative PnL fields
```

---

# 92. No AI Override

AI 可以分析：

```text
PnL outcome
exit timing
candidate thresholds
```

但不能：

```text
override actual Fill fee
rewrite realized PnL
bypass ExitPolicy in production
```

---

# 93. Paper Integration

Paper：

```text
simulated Fill
simulated fee
```

进入完全相同：

```text
PnL Calculator
ExitPolicy
Portfolio accounting
```

---

# 94. Live Integration

Live：

```text
actual Exchange Fill
actual fee
```

进入同一 PnL Calculator。

只有数据来源不同。

---

# 95. Backtest Integration

Backtest：

```text
simulated Fill
fee/slippage model
```

同样复用正式 PnL。

禁止 Backtest 自己写一套简化利润公式。

---

# 96. Shadow Integration

Shadow 使用：

```text
virtual Fill
virtual Portfolio
same PnL semantics
```

从而可以公平比较 Champion/Challenger。

---

# 97. Precision

所有：

```text
cost
income
fee
PnL
profitRate
drawdownRate
```

使用：

```text
BigDecimal
NUMERIC
```

---

# 98. Rounding

金额与比率必须使用统一：

```text
FinancialMathPolicy
```

明确：

```text
calculation scale
storage scale
rounding mode
```

不能各模块随意 `setScale()`。

本 v1.1 对 §16.1 的**无限小数部分退出成本除法**指定 calculation fractional scale `24` 和 `RoundingMode.HALF_EVEN`。有限商保持精确；存储 scale 是结果自身的实际 scale，PostgreSQL `NUMERIC` 不得再舍入。其他计算（含费率换算和收益率）仍须各自明确策略，不能继承本规则的 24 位。

---

# 99. Rate Storage

数据库推荐：

```text
0.01 = 1%
```

而不是：

```text
1 = 1%
```

UI 负责百分比格式化。

---

# 100. Zero Cost Guard

如果：

```text
costBasis <= 0
```

属于异常或不可计算状态。

不得除零。

返回：

```text
PNL_NOT_READY / invariant violation
```

视上下文决定。

---

# 101. Negative PnL

PnL 允许：

```text
< 0
```

这是正常业务事实，不是异常。

---

# 102. Negative Profit Threshold

V1 ExitDefinition 默认不允许负：

```text
minProfitRate
```

因为当前策略原则不是 Stop Loss。

未来扩展 Stop Loss 时用独立 Policy，不滥用 profit target。

---

# 103. Peak Update Ordering

每个正式 valuation 时点：

```text
calculate current profit rate
→ update peak if higher
→ evaluate trailing against effective peak
```

必须固定顺序。

---

# 104. Same-Bar Trailing

如果当前 Kline 同时创造新 peak：

```text
current == new peak
```

则 drawdown：

```text
0
```

不能同一 valuation 因旧 peak 逻辑错误触发。

---

# 105. Closed-Kline High vs Close

V1 `highestProfitRate` 推荐基于：

```text
formal valuation price = closed Kline close
```

而不是 Kline high。

原因是 Strategy 正式决策点在 close。

未来可研究：

```text
intrabar high watermark
```

但必须成为新版本的 valuation/trailing semantics。

---

# 106. Signal Edge Consumption

Mode B/C 如果要求 SELL Signal：

同一个：

```text
SELL_CANDIDATE
```

只属于该 Signal transition。

如果当时利润不足：

```text
HOLD
```

后续持续 RED 不自动重复产生 SELL_CANDIDATE。

这是 04C 的既定语义。

---

# 107. Consequence of Edge Semantics

因此 Mode B 可能出现：

```text
RED edge at profit 0.5% → HOLD
later profit rises to 1.5%
signal remains RED
→ no new edge
→ still no SELL from that old edge
```

这是正式 V1 语义，而不是 bug。

---

# 108. Research Implication

未来如果研究认为需要：

```text
while RED and profit becomes eligible → SELL
```

应创建新的 ExitPolicy/Signal semantics，例如：

```text
RED_STATE_AND_PROFIT
```

而不是偷偷改变 `SIGNAL_AND_PROFIT`。

---

# 109. Exit Policy Versioning

任何改变：

```text
profit formula
signal requirement
trailing semantics
valuation price
threshold
```

都必须进入：

```text
StrategyVersion / ConfigSnapshot / Runtime revision
```

保证 Replay 可解释。

---

# 110. PnL Calculator Versioning

若核心计算语义改变，应通过：

```text
runtimeCodeRevision
```

进入运行审计。

不要回写历史 TradeRecord。

---

# 111. Persistence

建议新增/完善：

```text
trade_record
```

可选：

```text
position_pnl_snapshot
```

Position 主表需要：

```text
remaining_cost_basis
realized_pnl
highest_profit_rate
highest_profit_rate_at
```

若尚未存在。

---

# 112. trade_record Table

建议：

```text
id UUID PK
position_id UUID NOT NULL
order_id UUID NOT NULL
settlement_key VARCHAR NOT NULL
sold_quantity NUMERIC NOT NULL
gross_sell_amount NUMERIC NOT NULL
sell_fee_quote_value NUMERIC NOT NULL
net_sell_income NUMERIC NOT NULL
released_cost_basis NUMERIC NOT NULL
realized_pnl NUMERIC NOT NULL
realized_profit_rate NUMERIC NOT NULL
opened_at TIMESTAMPTZ NOT NULL
exit_executed_at TIMESTAMPTZ NOT NULL
holding_duration_ms BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 113. Settlement Idempotency

建立：

```text
UNIQUE(settlement_key)
```

同一 Exit Fill/settlement 不得：

```text
realize PnL twice
credit available twice
release cost twice
```

---

# 114. Position Persistence Additions

建议：

```text
remaining_cost_basis NUMERIC NOT NULL
realized_pnl NUMERIC NOT NULL
highest_profit_rate NUMERIC NULL
highest_profit_rate_at TIMESTAMPTZ NULL
```

---

# 115. PnL Snapshot Persistence

若启用：

```text
position_pnl_snapshot
```

至少：

```text
id
position_id
as_of
valuation_price
remaining_cost_basis
realized_pnl
unrealized_pnl
unrealized_profit_rate
status
created_at
```

---

# 116. Events

建议：

```text
PositionValuedEvent
ProfitEligibilityChangedEvent
TradeSettledEvent
PositionPnLUpdatedEvent
```

V1 不必为每个小数变化发布大量事件。

关键事件优先。

---

# 117. TradeSettledEvent

建议最小 payload：

```text
tradeId
positionId
portfolioId
realizedPnL
exitExecutedAt
correlationId
```

Research 可通过 API 查询详情。

---

# 118. Query API

至少：

```text
get Position PnL
get Position valuation
get TradeRecord
list TradeRecords
get Portfolio PnL
```

列表分页。

---

# 119. Frontend Position View

至少显示：

```text
Acquisition Cost
Remaining Cost Basis
Realized PnL
Unrealized PnL
Net Profit Rate
Entry Fee
Estimated Exit Fee
Highest Profit Rate
Exit Mode
Profit Target
Trailing State
```

---

# 120. Frontend Portfolio View

至少显示：

```text
Realized PnL
Unrealized PnL
Total PnL
Equity
Capital Utilization
```

并区分：

```text
actual
estimated
```

---

# 121. Unit Tests — Full Trade

示例：

```text
Buy quote = 2000
Buy fee = 2
AcquisitionCost = 2002

Sell quote = 2040
Sell fee = 2.04
NetSellIncome = 2037.96

NetProfit = 35.96
NetProfitRate = 35.96 / 2002
```

断言 BigDecimal 结果。

---

# 122. Unit Tests — Loss

```text
AcquisitionCost = 2002
NetSellIncome = 1900
```

必须得到：

```text
negative realized PnL
```

不是异常。

---

# 123. Unit Tests — Partial Exit

Position：

```text
quantity = 2
cost = 2000
```

先卖：

```text
0.5
```

释放：

```text
500 cost basis
```

剩余：

```text
1500
```

后续最终关闭释放全部剩余成本。

正成本严格部分退出还须验证 §16.1 的双侧界限：`C=1e-24,Q=3,q=1` 舍入到零和 `C=1e-24,Q=3,q=2` 舍入到全部成本均 fail closed；后者即使成本守恒恒等式成立且仍有数量 `1`，也不得提交经济变更或 `APPLIED`。真正全量退出直接释放全部实际剩余成本，不执行比例舍入。

---

# 124. Cost Conservation Test

多个 Partial Exit 后：

```text
Σ released cost + remaining cost
=
original acquisition cost
```

最终 CLOSED：

```text
remaining cost = 0
```

---

# 125. Fee Asset Test

覆盖：

```text
entry fee in quote
entry fee in base
entry fee in BNB
exit fee in quote
exit fee in BNB
```

确保经济 Fee 不 double-count。

---

# 126. Pending Fee Test

如果：

```text
feeQuoteValue unresolved
```

断言：

```text
PnLStatus != READY
final settlement not completed
```

覆盖 `PENDING` / `UNAVAILABLE` 原始 Fill 不可变、无权威证据时零经济变更、相同可信证据幂等、矛盾或无权威证据 fail closed、证据身份绑定结算与已应用后不同估值拒绝。另覆盖 SELL 手续费币种为交易基础资产时 Fill 持久但金融应用阻断，不能因为存在 quote 估值而修改 Position/Portfolio/PnL；BUY 基础资产手续费保持净获得数量与经济 fee 值分离。

---

# 127. Unrealized PnL Test

固定：

```text
remaining cost
quantity
valuation price
estimated exit fee
```

验证：

```text
estimatedNetExitIncome
unrealizedPnL
unrealizedProfitRate
```

---

# 128. Portfolio Identity Test

无外部 flow：

```text
CostBasisCapital
=
initialCapital + realizedPnL
```

以及：

```text
Equity
=
CostBasisCapital + unrealizedPnL
```

---

# 129. No Double Count Test

Sell 后：

```text
available already includes proceeds
```

断言 Equity 不再次加：

```text
realizedPnL
```

---

# 130. Mode A Test

```text
profit 0.9%, target 1% → HOLD
profit 1.0%, target 1% → SELL
profit 1.1%, target 1% → SELL
```

---

# 131. Mode B Test

覆盖：

```text
SELL edge + profit eligible → SELL
SELL edge + profit not eligible → HOLD
no SELL edge + profit eligible → HOLD
```

---

# 132. Independent Position Test

同一 SELL Edge：

```text
A 2% → SELL
B 0.5% → HOLD
C -3% → HOLD/DEEP_HOLD
```

---

# 133. Trailing Activation Test

验证：

```text
below activation
at activation
above activation
```

状态正确。

---

# 134. Trailing Drawdown Test

固定 peak/current：

```text
peak 2.0%
current 1.7%
drawdown threshold 0.5%
→ HOLD
```

```text
peak 2.0%
current 1.4%
→ trigger
```

---

# 135. Minimum Exit Profit Test

即使 trailing drawdown 达到：

```text
currentProfit < minimumExitProfit
```

不得按该 Policy SELL。

---

# 136. Peak Monotonic Test

输入利润序列：

```text
1%
2%
1.5%
3%
2%
```

peak：

```text
1%
2%
2%
3%
3%
```

---

# 137. Same-Bar Peak Test

当前利润创新高时：

```text
drawdown = 0
```

不错误触发 trailing。

---

# 138. Signal Edge Semantics Test

```text
GREEN → RED
profit below target
→ HOLD

RED → RED
profit above target
→ no new SELL edge
```

确保 V1 不偷偷变成 state-based exit。

---

# 139. Deep Hold Test

DEEP_HOLD：

```text
quantity unchanged
cost unchanged
realized PnL unchanged
```

下一 Kline 可重新评估。

---

# 140. Paper/Live Parity Test

构造相同 Fill/Fee facts：

```text
Paper
Live
```

输入 PnL Calculator。

结果必须相同。

---

# 141. Backtest Parity Contract Test

Backtest 使用同一 Calculator。

禁止存在：

```text
BacktestProfitCalculator
```

使用不同公式。

---

# 142. Persistence Integration Tests

PostgreSQL Testcontainers：

```text
NUMERIC precision
remaining cost
trade settlement uniqueness
partial settlement
restart
queries
```

---

# 143. Concurrency Test

同一 Exit Fill 两次并发 settlement：

```text
one TradeRecord
one realized PnL update
one available credit
```

---

# 144. Architecture Test

必须保证：

```text
ExitPolicy
PnL Calculator
```

不依赖：

```text
Binance DTO
DB repository
Redis
AI Provider
wall clock
```

---

# 145. Implementation Tasks

## Task 1 — Implement PnL Value Model

实现：

```text
PositionValuation
ProfitEligibility
PnLStatus
```

## Task 2 — Implement PositionPnLCalculator

统一：

```text
acquisition cost
realized PnL
unrealized PnL
profit rate
```

## Task 3 — Implement Partial Cost Release

按比例释放，并保证最终 rounding residual 清零。

## Task 4 — Implement PortfolioPnLAggregator

统一：

```text
realized
unrealized
total PnL
equity
cost-based utilization
```

## Task 5 — Implement ExitPolicy SPI

实现：

```text
FixedProfitExitPolicy
SignalAndProfitExitPolicy
TrailingProfitExitPolicy
```

## Task 6 — Implement Peak State

确定性更新：

```text
highestProfitRate
highestProfitRateAt
```

## Task 7 — Implement Trade Settlement

Fill/Fee ready 后：

```text
release cost basis
credit net income
record realized PnL
create TradeRecord
```

## Task 8 — Implement Persistence / Events / Queries

Flyway + jOOQ + Spring Modulith contracts。

## Task 9 — Integrate Strategy Runtime

每个 Position 独立执行 ExitPolicy。

## Task 10 — Add Tests

覆盖：

```text
fees
partial exits
accounting identities
all exit modes
signal edge semantics
trailing
deep hold
idempotency
parity
```

---

# 146. Acceptance Criteria

完成本规格后必须满足：

1. PnL 基于 Fill。
2. PnL 基于实际/模拟 Fee fact。
3. AcquisitionCost = BuyQuote + EntryFeeQuoteValue。
4. NetSellIncome = SellQuote - ExitFeeQuoteValue。
5. RealizedPnL = NetSellIncome - ReleasedCostBasis。
6. ProfitRate 分母使用成本基础。
7. 不使用简单价格涨幅冒充净利润率。
8. Entry 多 Fill 可聚合。
9. FeeQuoteValue unresolved 时最终 PnL 不伪装 READY。
10. 支持 READY/PENDING 类 PnL 状态。
11. Partial Exit 使用确定性成本释放。
12. 成本释放满足 conservation。
13. 最终关闭 RemainingCostBasis=0。
14. Realized PnL 允许负数。
15. Unrealized PnL 使用明确 ValuationPrice。
16. Unrealized PnL 考虑 Estimated Exit Fee。
17. Estimated 与 Actual 明确区分。
18. Portfolio Realized PnL 可聚合。
19. Portfolio Unrealized PnL 可聚合。
20. TotalPnL = Realized + Unrealized。
21. Equity 不重复计算 Realized PnL。
22. CostBasisCapital 定义明确。
23. CapitalUtilization 正式采用 cost-based 语义。
24. CapitalUtilization 不冒充 Risk Metric。
25. minProfitRate 配置化。
26. 1% 不硬编码。
27. 支持 FIXED_PROFIT。
28. 支持 SIGNAL_AND_PROFIT。
29. 支持 TRAILING_PROFIT。
30. Mode A 不要求 SELL Signal。
31. Mode B 同时要求 SELL_CANDIDATE 和 Profit Eligible。
32. Mode B Profit Eligible 但无 SELL Edge 时 HOLD。
33. Mode B SELL Edge 但利润不足时 HOLD。
34. 每个 Position 独立 Exit Evaluation。
35. 禁止 Sell All。
36. Trailing 有 activation threshold。
37. Trailing 有 drawdown threshold。
38. Trailing 有 minimum exit profit。
39. Trailing 可配置是否要求 SELL Signal。
40. Peak Profit 单调。
41. Same-bar 新 Peak 不错误触发回撤。
42. Trailing 状态可恢复。
43. DEEP_HOLD 不改变数量/成本/PnL。
44. DEEP_HOLD 后续仍重新评估。
45. V1 不默认强制 Stop Loss。
46. ExitDefinition 在 StrategyVersion 中版本化。
47. ExitDefinition 在 freeze 前验证。
48. ExitPolicy 是 pure/deterministic/I/O-free。
49. ExitPolicy 不访问 DB。
50. ExitPolicy 不访问 Binance。
51. ExitPolicy 不调用 AI。
52. ExitPolicy 不直接读取 wall clock。
53. PnL Calculator 不知道 Signal。
54. Signal/PnL 只在 ExitPolicy 层组合。
55. ReasonCode 结构化。
56. Decision Evidence 保存关键利润事实。
57. TradeRecord 基于 settlement。
58. TradeRecord settlement 幂等。
59. 同一 Exit Fill 不重复实现利润。
60. 同一 Exit Fill 不重复 credit capital。
61. Paper 与 Live 使用同一 PnL Calculator。
62. Backtest 使用同一 PnL Calculator。
63. Shadow 使用同一 PnL Calculator。
64. Frontend 不自行实现另一套 PnL。
65. 所有金融计算使用 BigDecimal/NUMERIC。
66. Rate 使用小数语义：0.01=1%。
67. Zero-cost 有明确保护。
68. Fee asset 多样性不造成 double-count。
69. Signal Edge 持续 RED 不重复触发。
70. V1 Mode B 保持 edge-based 语义。
71. 若未来改为 RED_STATE_AND_PROFIT，必须新 Policy/版本。
72. Full Trade Formula Test 通过。
73. Partial Exit Cost Conservation Test 通过。
74. Fee Asset Tests 通过。
75. Pending Fee Test 通过。
76. Portfolio Accounting Identity Test 通过。
77. No Double Count Test 通过。
78. Mode A/B/C Tests 通过。
79. Independent Position Exit Test 通过。
80. Signal Edge Semantics Test 通过。
81. Deep Hold Test 通过。
82. Paper/Live Parity Test 通过。
83. Backtest Parity Contract Test 通过。
84. Concurrent Settlement Test 通过。
85. PostgreSQL Testcontainers 测试通过。
86. Spring Modulith Architecture Test 继续通过。
87. `mvn test` / `mvn verify` 通过。

---

# 147. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

PnL model:
- ...

Acquisition cost:
- ...

Realized PnL:
- ...

Unrealized PnL:
- ...

Partial cost basis:
- ...

Portfolio PnL / equity:
- ...

Capital utilization:
- ...

Exit policies:
- FixedProfit
- SignalAndProfit
- TrailingProfit

Deep hold:
- ...

Trade settlement:
- ...

Persistence / events / queries:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-06A:
- Historical Dataset
- Replay Clock

Deferred to QSP-06B:
- Backtest execution simulation
- advanced slippage/fill assumptions

Deferred to later research:
- stop loss
- time stop
- volatility exit
- state-based RED + profit policy
- intrabar trailing watermark

TODO:
- ...

Blockers:
- ...
```

---

# 148. Final Constraint

QSP 的正式利润定义必须始终基于真实经济结果：

```text
Actual Net Profit
=
Actual Net Sell Income
-
Actual Acquisition Cost
```

而不是：

```text
Sell Price > Buy Price
```

早期默认 Mode B 必须保持：

```text
SELL_CANDIDATE
AND
NetProfitRate >= configured minProfitRate
→ SELL
```

且每个 Position 独立计算：

```text
Position A → SELL
Position B → HOLD
Position C → DEEP_HOLD
```

同时必须牢记 Signal Edge 的正式语义：

```text
GREEN → RED = one SELL_CANDIDATE
RED → RED = no new edge
```

如果 SELL Edge 出现时利润不足，后续持续 RED 即使利润升高，也不会自动复用旧 Edge。若研究证明需要这种行为，应创建新的 ExitPolicy/StrategyVersion，而不是偷偷改变历史策略语义。

最终会计链必须可验证：

```text
Fill + Fee
→ Position Cost Basis
→ Realized / Unrealized PnL
→ Portfolio Capital
→ Equity
→ Research Outcome
```

只有这套 PnL 语义在 Live、Paper、Backtest、Shadow 中保持一致，后续策略研究和 AI Evolution 的比较结果才具有可信度。

---

# 149. W07-B02 Return Authority and Threshold Boundary（Issue #44 Human 裁决候选）

本节只扩展 §3、§30、§40–41、§98–100，不变更 §16.1 的部分 SELL 成本除法或 QSP-05B §24 的平均价。金额、分母及阈值均为精确 `BigDecimal`/`NUMERIC` 十进制值；有限商精确保存数值，不作二次舍入。非终止商不得直接执行无策略的 `BigDecimal.divide`，亦不得自动继承成本的 scale 24 或平均价的 34 有效位。

四类比率的分子/分母分别为：已实现逐笔 `realizedPnL / releasedCostBasis`；未实现 `unrealizedPnL / remainingCostBasis`；TradeRecord `realizedPnL / releasedCostBasis`，与同一 allocation 的已实现率相同；完整 Position 的 `NetProfitRate` 依 §3 为该 Position 的完整 `NetProfit / AcquisitionCost`。Position 尚未完整结算时，不以部分已实现利润冒充完整净利润率。任何 Position/Portfolio 聚合不得把不同分母的逐笔 rate 相加或平均。负利润产生负 rate，是正常结果。正且与经济证据一致的成本是执行比例计算与阈值判定的前置条件；零、负、缺失或不一致分母均为不可计算、非 READY，不得以零、无穷大或默认正收益率代替。W06 对零成本 SELL 的既有阻断继续成立。

**已确定的阈值合同：**当正成本分母 `C`、精确利润 `P` 和有限十进制阈值 `T` 均可信时，`P / C >= T` **等价于** `P.compareTo(C.multiply(T)) >= 0`。ExitPolicy 只用该精确金额比较结果决定资格，等号属于达到阈值；展示或持久化 rate 的舍入结果不得反向影响资格。负 `P` 仍依同一比较，不当作异常。未知 `P/C/T` 返回 `PNL_NOT_READY` 或更具体的非 READY 原因，不作交易资格判断。运行证据同时保存原始 `P,C,T`、比较结果及所用估值/费用版本；展示 rate 只是派生表示。

**Human 已批准的收益率表示策略（本候选经合并门后生效）：**为可审计的 `QSP-05F-v1.2-RETURN-1` 计算策略绑定精确分子/分母及来源。先判定数学商是否为有限十进制；有限商保留精确值，即使超过 18 位有效数字也不舍入。仅无限商使用 `BigDecimal.divide(C, MathContext(18, RoundingMode.HALF_EVEN))` 的最终结果，18 是**有效数字**而非小数位；最终进位可改变指数/scale。此规则一致适用于上述四类 rate，不继承 G1 的成本 scale 24 或平均价的 34 位策略。正、负商对称；零分子、正分母得到精确零。必须保留精确分子/分母、计算策略 ID/版本和输入来源；策略未来变更须另立版本，不回写旧 TradeRecord/Decision。

持久化 rate 使用无附加精度/scale 限制的 PostgreSQL `NUMERIC`，存入上述最终策略值，不在 JDBC、SQL、数据库列或 API 重读处二次舍入。重读按数值及计算策略元数据比对，尾零文本不是经济权威。API 返回十进制**比率**字符串（`0.01` 表示 1%）；UI 百分数只是比率精确乘 `100` 的展示，任何更短格式必须显式标为展示专用，不能改动持久化比率或资格。不得发明第二套财务展示舍入权威。

规范数学向量；表中 rate 按数值比较，尾零文本不要求持久化保持：

| 精确 P / 正 C | 权威 rate 数值 | 验收意义 |
|---|---|---|
| `1 / 4` | `0.25` | 有限商精确 |
| `1 / 8E+20` | `1.25E-21` | 有限商超过常见 scale 仍精确 |
| `1234567890123456789 / 1` | `1234567890123456789` | 有限商超过 18 位不截断 |
| `1 / 3` | `0.333333333333333333` | 无限商 18 位有效数字 |
| `-1 / 3` | `-0.333333333333333333` | 负率有效且对称 |
| `1E-40 / 3` | `3.33333333333333333E-41` | 小数量级保留 18 位有效数字，不用固定小数位归零 |
| `1E+40 / 3` | `3.33333333333333333E+39` | 大数量级不溢出、不经浮点 |
| `3.703703670370370355000000000001 / 3` | `1.23456789012345679` | 无限商略高于第 18 位的 HALF_EVEN 中点，进位 |
| `3.703703670370370354999999999999 / 3` | `1.23456789012345678` | 无限商略低于该中点，不进位；精确有限中点本身须保留原值 |
| `29.999999999999999985000000000004 / 3` | `10` | 无限商跨十进制指数进位，最终以 `MathContext` 的数值结果为准 |

阈值向量单独验证精确资格；`T` 是可信、有限十进制比率，`C>0`：

| P | C | T | `P` 对 `C×T` | 必须断言 |
|---:|---:|---:|---|---|
| `1` | `100` | `0.01` | `=` | 达标；精确等号保留 |
| `0.9999999999999999995` | `100` | `0.01` | `<` | 不达标，虽然 UI 可显示相同百分数 |
| `1.0000000000000000005` | `100` | `0.01` | `>` | 达标，展示格式不得改变资格 |
| `0.0299999999999999999999999999999999999999` | `3` | `0.01` | `<` | 无限商经 18 位表示可与右侧相同，仍不达标 |
| `0.0300000000000000000000000000000000000001` | `3` | `0.01` | `>` | 无限商同显示率，仍达标 |
| `-1` | `100` | `0` | `<` | 合法亏损，不达标 |
| `1` | `0` / `-1` / 缺失或证据不一致 | `0.01` | 无比较 | 非 READY；不除零、不造值 |
| `1E-40` / `1E+40` | `3` | `0` | `>` | 高低数量级资格均不因表示改变 |

PostgreSQL/重启验收：将上述精确分子/分母、策略身份、来源、rate 与阈值证据持久化并重读；对无额外舍入的 `NUMERIC` 验证有限与无限商数值、负率、阈值等号/两侧，重建后资格与原执行一致。失败/回滚不得留下仅有 rate 而无原始金额或版本的半记录；重复计算同身份同内容幂等，冲突拒绝。此处定义的是 B02 将来必须满足的验收合同，不表示本 SPEC PR 已运行该业务测试。

---

# 150. W07-B02 Per-SELL Allocation Evidence and Legacy Coverage（Issue #44 Human 裁决候选）

本节收紧 §78–81、§111–113；既有 W06 已应用经济结果不重算。业务自然身份为**规范 `fillId` 的一个已应用 SELL settlement allocation**；未来每个新 APPLIED SELL 必须恰有一份不可变逐笔分摊证据和一个最终 TradeRecord，其他状态不得有 final TradeRecord。`tradeId` 可为独立稳定 ID，但须有唯一 `fillId`/`settlementKey` 约束，且同身份重放内容完全相同才幂等；同键异内容拒绝。未 `APPLIED`、手续费未定或 SELL 基础资产手续费受 G2 阻断时不得生成 final TradeRecord。

逐笔记录须绑定：`fillId`、`orderId`、`tradingIntentId`、`positionId`、`portfolioId`、`strategyVersionId`、执行模式/运行范围、规范 Fill 真实成交数量和 quote、实际费额/币种/权威 quote 值、若适用则已绑定的 `FeeValuationEvidence.evidenceId`、`executedAt`、`appliedAt`、Position/Portfolio 的结算前后 revision、数量/成本及已实现累计。`entryCostBasis` 指该 Position 原始精确 `AcquisitionCost`，不指这次释放成本；`releasedCostBasis` 指**这次 SELL**按已验收 §16.1 真正释放的金额；`netSellIncome = grossSellAmount - actualSellFeeQuoteValue`；`realizedPnL = netSellIncome - releasedCostBasis`；`realizedProfitRate` 用本次正 `releasedCostBasis` 为分母，按 §149 已批准的表示策略计算。`openedAt` 是 Position 首笔有效 Entry Fill 的业务开仓时点，`exitExecutedAt` 是该 SELL Fill 的执行时点；`holdingDuration` 从二者计算，不用接收/处理时点伪造。§112 推荐列应补齐上述身份/版本/证据，不能使推荐旧表结构覆盖这些合同。

未来新成交在 W06 的**同一短 PostgreSQL 事务**内，按原有账本结算计算一次精确逐笔分摊，同时形成不可变分摊证据/TradeRecord，然后提交原有 `APPLIED`、Position、Portfolio 和本地累计。任一阶段失败全部回滚；重复/并发同一 Fill 只有一个经济效果和一个记录；同一 Position 不同 SELL 按既有资本/Position 锁及 revision 顺序串行化。TradeRecord 只是 W06 经济结果的逐笔审计投影，绝不再次释放成本、增加 realizedPnL 或 credit available。不能通过修改 V016 或旧 Flyway Migration 实现；后续实施须新增前向 Migration 和 PostgreSQL 约束/不可变性测试。

V016 已有的历史 `APPLIED` SELL **先只读审计**：规范 Fill、V009 Position-side EXIT、V016 Trading-side APPLIED、Order/Position/Portfolio lineage、原始或与同 Fill 绑定的手续费估值、真实经济应用顺序、结算前后数量/成本、以及**原始逐笔 released cost/net income/realized 值**均须有可独立核对的权威证据。当前累计 Position、Fill `executedAt` 或时间戳排序单独不足以证明逐笔分摊；顺序同时间戳或丢失旧版本时不能猜。只有全套证据充分且与累计守恒一致，才允许受控、只增加审计记录的幂等补记。补记绝不重新运行 W06 结算、改变 Position/Portfolio/Order/Fill、credit 资本或增加 realizedPnL。重复同键同内容返回原记录；冲突、审计失败或事务中断不留下半条记录。

证据不足的旧 Fill 标明 `UNPROVEN_LEGACY` 类**TradeRecord 审计覆盖缺口**，查询须按规范 `fillId` 返回 APPLIED SELL 总数、已证明记录数、未证明数及身份集合，守恒为 `总数 = 已证明 + 未证明`，重复读/重启不得漂移；不显示伪 final TradeRecord。Human 已在 Issue #44 认可此**披露后的历史覆盖限制可与 B02 验收并存**：已独立证明的 W06/B01 实际成本与 realized PnL 仍可维持其金融结算 readiness；依赖完整逐笔历史的分析/查询保持非 READY，并披露缺口，不能以覆盖率掩盖缺失身份。审计覆盖和财务账本完整性是两个独立状态；若原始经济账本本身不一致，财务 readiness 仍按 B01 fail closed。B02 验收须证明实际缺口数量、身份、范围、查询行为与守恒，不以无法证明的旧记录阻断无关的当前账本估值。

规范场景：新 SELL 同事务成功/任一点故障回滚/重复并发 100 次；历史证据完整的只增记录；缺原始分摊、手续费冲突或顺序不明的不可证明记录；重复补记及同键异内容；补记前后 Position/Portfolio revision、成本、capital、realizedPnL 完全不变；重启后身份和覆盖状态不漂移。例如只读审计发现三个历史 APPLIED `fillId`，仅两笔有原始完整分摊证据，则 `total=3/proven=2/unproven=1`，第三笔不得有 final TradeRecord，已证明累计 realized 不被扣减或再增加；若第三笔的经济账本也矛盾，B01 readiness 另行非 READY。未来前向 Migration 必须保持唯一键、不可变性、证据 FK/版本与原 W06 事务原子性；本 SPEC PR 不运行 Migration 或补记。

---

# 151. W07-B02 ExitFeeEstimationPolicy Authority（Issue #44 Human 裁决候选）

本节限定 §27–29。`portfolio` 拥有唯一纯计算 `ExitFeeEstimationPolicy` 合同及估算结果；M4 可信的执行费配置签发者仅能是**显式 allowlist 中、可审计的 Paper/Backtest/Shadow 运行级冻结执行费 fixture/snapshot issuer**。执行运行配置 owner 负责签发和冻结，Portfolio 仅通过公开、只读、类型化输入取得快照及签发证明并核验，不越界读取 Trading 内部表或接受调用方自述。`StrategyConfigSnapshot` 只冻结策略定义和阈值，不自动充当执行费配置。全局可变默认值、现时未验证费率、浏览器输入、历史 Fill fee 或单有 issuer 名称均非估费权威。Experiment/Live 不因模式枚举存在而自动获准。

**现有源码边界（2026-10-09）：**`trading.application.ConfiguredFixtureFinancialSourceAuthority` 的 allowlist 与预核验事实，仅供 W06 的**已发生 Fill**资产对及 `FeeValuationEvidence` 签发核验；`FillFinancialApplicationIT` 中的 `fixture-ledger` 是该真实费用事实的测试签发者，不是退出估费运行配置。`backtest`/`shadow` 当前只有模块占位，`portfolio` 没有可读取的运行级冻结执行费快照 issuer/provider。因此本候选**不声称已有生产配置权威或可用估费源**；没有另行受控批准并形成该来源时，估值保持 `PENDING_EXIT_FEE_ESTIMATE`。后续 B02 可实现只读验证边界，不得借本规范制造 Paper/Live 集成或 M5 来源。

每个可用快照至少绑定被授权 issuer/配置 owner、`policyId`、不可变 `version/hash`、精确 fee 参数及适用条件、执行模式、`runScope`、symbol/SELL、报价与计价币种、生效区间 `[effectiveFrom,effectiveTo)`、签发/冻结时间和来源证据身份；冻结后不可原位修改、撤销不得悄悄变成另一历史版本。只读注入/核验合同须检查 allowlist、签发证据与 hash、Position 模式/运行范围及交易对、费用资产/币种、`valuationAsOf` 区间、snapshot 捕获身份，返回唯一适用版本或明确非 READY；不能仅凭类型或调用方传入的版本号放行。`asOf=effectiveFrom` 纳入，`asOf=effectiveTo` 排除。相同范围/时点出现两个不一致版本、缺失/失效/未批准、版本哈希冲突或签发证据不可核验均为 `PENDING_EXIT_FEE_ESTIMATE`。相同 runScope/asOf 与冻结版本重放必须稳定，不能用当前较新配置回算旧估值；估算结果记录精确金额输入、市价来源、政策身份/版本/hash、scope/asOf 和结果。

**本次获准的唯一数值估费路径：**当冻结快照明确给出报价币种比例费用且计价币种与 gross estimated exit quote 相同，`estimatedExitFeeQuote = exactGrossEstimatedExitQuote × exactAuthoritativeDecimalFeeRate`，使用精确 `BigDecimal.multiply`，不额外除法/舍入，不以缺失费率推断零。费用资产为 base/第三资产、需要汇率或分层费率转换、币种不符，或需要其他未经单独批准的数值换算时，一律 `PENDING_EXIT_FEE_ESTIMATE`，不沿用 G1/§149 精度。比例费率为负、缺失或未获授权时也不估费；被明确授权的零费率与默认零不同。并发发行同一 scope/版本内容冲突必须拒绝；冻结或估值事务失败不得留下半个可用版本/结果。

Live 仅保留未来受控、审计、按时点适用的配置要求；本修订不建立 Live issuer、权限或估算服务，缺权威时 fail closed。估算费只用于 `estimatedUnrealizedPnL` 和研究/展示；**实际已应用 Fill fee 或其 QSP-05D §33.1 可信证据永远是 realized PnL 唯一手续费来源**，不得被估算覆盖。Portfolio/Strategy 不能因估算成功推断生产交易许可。

验收场景：已签发报价币种比例 `rate=0.00125`、精确 gross quote `80.125` 得精确 fee `0.10015625`，PostgreSQL 重读无二次舍入；显式已授权 `rate=0` 得零，但缺失 rate 非 READY。同一 runScope/asOf 在配置 v1→v2 后重放仍选 v1；区间端点、跨模式/symbol/币种、版本哈希冲突、缺失/撤销/伪 issuer、base/第三币种与需换汇者均非 READY；并发冻结冲突只接受一个规范版本，回滚不留下半冻结配置；重启后同一配置和输入得到相同估算；实际 Fill fee 与估算不同仍仅以实际值结算。具体可信 issuer/provider 若未来单独获批，须经相同审核合同；本次 Human 已批准**缺源和跨币种转换均 fail closed**，不再把估费换算精度列作当前未决财务选择。

---

# 152. W07-B02 Market Time, Consistent Snapshot and Readiness（Issue #44 Human 裁决候选）

本节扩展 §25–34、§75–77，落实 QSP-15G v1.3 W07-B02。估值请求必须声明 UTC `valuationAsOf`、执行模式/运行范围、目标 Portfolio、估值 interval 和**估值种类**：`CURRENT_LEDGER_AT_MARKET_BOUNDARY` 使用本次一致读取的**当前** Position/Portfolio 账本按指定 Market 边界计价；`HISTORICAL_POINT_IN_TIME` 要求该时点可证明的 Position/Portfolio 经济版本和当时可获知行情。前者另存账本快照捕获时点，不得标记为历史账本重放或把捕获时点写成 Market `asOf`。当前 V008/V009/V016 仅有当前经济状态和应用身份，不能证明任意历史账本版本；Human 已接受此范围限制，在独立历史权威建立前，后一种请求返回 `HISTORICAL_LEDGER_UNAVAILABLE`，绝不以当前账本冒充。

正式 Market 价格选择须经 `market.api` 返回至少 symbol、interval、CLOSED 状态、closePrice、openTime、closeTime、来源、**首次规范接受为 CLOSED 的不可回写时间**和可审计自然键；单有 `latestClosedKline()`、接收请求时间或后来回填时间不能证明历史可见性。候选 Kline 同时满足 `openTime < closeTime <= valuationAsOf` 与首次规范接受/关闭时点 `<= valuationAsOf`，并有可靠来源/无 gap；按 `(openTime, natural key)` 的确定性顺序取界限内最新的**已接受 CLOSED**，冲突身份或不唯一结果 fail closed。晚到 CLOSED、事后补数即使其 candle closeTime 较早，只要首次接受时点晚于原 `asOf`，不得进入原视图；未来 candle 或 OPEN 永远不合格。Market gap、冲突、不可证明来源/首次接受时点或未通过适用 Readiness 边界时 `PENDING_MARKET_VALUATION`，不得使用零价/最新 UI mark price。若需要另一种“使用今日已知历史 candle 计价”研究视图，必须显式另命名，不能宣称当时可知。`valuationAsOf`、Kline 的 open/close 市场时间、source event time、首次接受时间及账本快照捕获时间须分别保存，不相互替代。

一次 Portfolio 估值读取 Portfolio 与**全部适用 Position 集合**、B01 Trading 财务证据、Market 价格和冻结估费策略时，须基于一个可证明一致的数据库/版本边界；公开 API 可提供有版本的输入，不得依赖 `market.internal`。记录 Portfolio revision、完整 Position 身份/版本集合、Market 自然键/首次接受时点、估费 policy 身份/版本/hash、账本捕获时点以及本次 snapshot identity。数据库一致读取或读取前后全量 revision/集合校验可建立边界；并发改变导致混合版本时重新获得**完整**一致视图或 fail closed，不得把部分旧、部分新 Position 求和。估费版本和 Market 身份须与本次完整快照绑定，不能跨快照拼接。OPEN、DEEP_HOLD、仍有真实剩余数量的 PENDING_EXIT 参与估算；CLOSED 不再取市价或估算剩余退出费，只保留实际 realized；PENDING_ENTRY 无可估值资产，但未完成的进入执行事实仍是独立非 READY 原因。不能因为单个 Position APPLIED 就推断全部 Position 或 Portfolio READY。

`FinancialReadiness` 是 B01 的**已应用成本/realized 与执行证据**合同；`MarketValuationReadiness` 检查合格 CLOSED、估费及适用 Position；`PortfolioAggregationReadiness` 仅在所有应纳入 Position 的输入可信且同版、汇总公式可验证时 READY。三个范围独立，结果携带原因集合而不是一个覆盖其他原因的优先枚举：`INCOMPLETE_EXECUTION_FACTS`、`PENDING_FEE_VALUATION`、`PENDING_AUTHORITY`、`STALE_EXIT_FLOW`、`PENDING_MARKET_VALUATION`、`PENDING_EXIT_FEE_ESTIMATE`、`INCONSISTENT_SNAPSHOT`、`HISTORICAL_LEDGER_UNAVAILABLE` 及 TradeRecord `UNPROVEN_LEGACY` 覆盖缺口按适用范围并列呈现。已确定的 realized 金额可单独展示；任一适用 Position 的 unrealized 未知时 Portfolio `unrealizedPnL/totalPnL/equity` 不给权威数值，也不以其余 Position 求和并标 READY。TradeRecord 审计覆盖缺口单独显示，不自动抹去已证明的 B01 财务事实；需要逐笔历史完整性的输出则非 READY。

规范场景：`asOf=10:00:00Z`、Kline `closeTime=09:59:59Z/firstAcceptedClosedAt=10:00:01Z` 不可用；同一 Kline 若首次接受在 `09:59:59Z` 可用；`closeTime=10:00:01Z` 即使提早接收也不可用；随后补数不改旧 asOf 结果；OPEN、来源冲突和未知接受时点拒绝。两 Position 在读取中间任一 revision、成员集合或 Portfolio revision 改变，不能提交混合 Portfolio；费用配置重启后稳定；一 Position fee 缺失且另一缺 Market 时两类原因并存；PENDING_EXIT 有余量继续估值、CLOSED 不被虚估；历史账本不可证明时明确失败；任何不可用输入不存零 unrealized；快照/TradeRecord 事务失败不留下半成品。PostgreSQL/重启验收要证明完整集合、版本、时点和多原因重读稳定，而非只依赖进程内缓存。

---

# 153. SPEC-M4-W08-ENTRY-01 Rework 1 Authority and Boundary

**NOT CANONICAL / PENDING INDEPENDENT HUMAN RE-REVIEW.** [Issue #57 binding Human Direction](https://github.com/ddqqbb/qsp/issues/57#issuecomment-6131623793) approved C1=A, C2=A, C3=A with exact qualified peak rules, C4=A and C5=A **for this candidate SPEC rework only**. [PR #58 independent R1 HOLD](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495350286) on immutable original HEAD `87eaf669dea811a039777842a23c56c809ce4bfd` and its exact-head CI #202 dual success remain historical, not a PASS. QSP-INDEX v1.3 still selects QSP-05F v1.2 and QSP-15G v1.3. A later Human Review, manual merge, exact-main dual-green CI and controlled INDEX selection are separate. No W08-B01/B02 implementation, source issuer, Order, Fill, capital action, W09 or Live permission arises here.

[Independent R2 Re-Review](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495597408) of immutable Rework 1 HEAD `5f60f16ac87f7d5f3c8fbe6b3ddbfcf75d35b934` is **REWORK_REQUIRED**, despite exact-head CI #204 backend/frontend success. Rework 2 corrects only R2-01 reason classification and R2-02 semantic replay identity in §§156–158; neither historical HOLD nor CI is converted to PASS.

Sections 149–152 retain accepted W07 authority and fail-closed behavior. Earlier §§40–41/45/47 rate examples are governed, for qualified complete-Position exit eligibility, by later accepted §149 exact amount comparison. Reuse the M3 `ExitPolicy/Registry`, `DefaultStrategyRuntime`, immutable StrategyVersion and versioned Signal Edge path. A new independent financial engine, parallel universal ExitPolicy SPI, Strategy read of `portfolio.internal`/`market.internal`, or Trading-side profit recalculation is outside this contract. The accepted limitations—no production frozen prospective fee/run/quote issuer, B03 N=4096 entire-known CLOSED history cap, arbitrary historical ledger unavailable, independently scoped `UNPROVEN_LEGACY` per-SELL audit, G2/base-fee and unsupported conversion, `M3-PORTFOLIO-01` and `M4-CAPACITY-01`—remain fail closed.

# 154. C1 Approved — One Qualified Amount Port and Exact Eligibility

Portfolio is the **sole qualification/source authority** for immutable W07 V022 `PositionNetProfitRateEvidence`. A future public, read-only, typed operand port must return either qualified exact `P` and `C` with immutable lineage or explicit unavailable causes. It may validate and expose amounts; it must **not** prequalify a Strategy threshold. The Strategy adapter consumes only that public result, never an unproven caller rate or Portfolio internal/domain type. Existing pure Strategy ExitPolicy composes trusted operands with the originating frozen threshold `T` and, when required, a qualified edge. One deterministic, I/O-free exact comparator contract is used by all W08 exit modes; no second rounding/financial authority is introduced.

For a still-open eligible Position, only V022 `CURRENT_ESTIMATED_FULL_POSITION` may supply `P = actually applied cumulative realizedPnL + qualified remaining estimated unrealizedPnL` and `C = exact original AcquisitionCost > 0`. `FULL_ACTUAL_CLOSED` is a distinct closed-state fact, never an active exit input. `P` and `C` must match the original Position financial lineage, not partial-SELL released cost or remaining-cost unrealized rate. For a valid finite decimal `T`, the sole profit threshold predicate is `P.compareTo(C.multiply(T)) >= 0`; equality passes, negative P is valid, and no division or rate rounding participates. The same controlled comparator applies to Fixed/Signal minProfitRate and Trailing activation/minimum; Trailing peak/drawdown use §156's exact fraction contract. `ReturnMathPolicy.rate`, `highestProfitRate`, persisted rate and UI percent remain derived representations, never boundary authority.

The operand port and read-only Strategy adapter must bind one target `positionId` to `snapshotId`, `portfolioId`, Position and Portfolio revisions, original `strategyVersionId`/ConfigSnapshot, execution mode, runScope, symbol/quote proof, UTC valuationAsOf and separate ledger capture identity; V022 amount/policy identity and immutable JSON/hash; B03 sourced CLOSED Market identity/first acceptance; B04 issuer-verified frozen prospective quote fee; Trading applied facts and independent run/quote attestations. All must refer to one version-consistent W07 snapshot. The adapter rejects mixed members/revisions, stale or conflicting proofs, unavailable V021-only rate projection, bad cost or mismatch. The portfolio-wide per-SELL `UNPROVEN_LEGACY` label does not by itself erase independently proven Position cumulative P/C. A qualified estimate is still an estimate and cannot become actual realized PnL or a guaranteed Fill.

Missing, stale, mismatched, unauthorized or cross-version input yields typed **non-SELL**, not `PROFIT_NOT_ELIGIBLE`, fabricated zero, generic READY or a default fee. §157 fixes per-Position and no-target reason placement. The B01 Task Packet must identify the exact public API/type and cross-module architecture proof; this SPEC approves its authority and behavior, not Java code.

# 155. C2 Approved — Explicit Frozen v2 Wire, Immutable v1 Replay

For **new** StrategyDefinition freezes, the root canonical definition `schemaVersion` is the literal string `"v2"`. The v2 root property order follows v1: `config`, `exitDefinition`, `indicatorRequirements`, `schemaVersion`, `signalDefinition`; the unchanged nested strategy config retains its own v1 schema and deterministic bytes/hash because this revision changes the exit definition, not the config content. A new StrategyVersion and its ConfigSnapshot remain separate immutable frozen records. The v2 `exitDefinition` JSON uses exact property names/order and types:

| Mode | Exact v2 `exitDefinition` properties in canonical order | Validation |
|---|---|---|
| `FIXED_PROFIT` | `mode`, `minProfitRate` | required decimal string, `>= 0` |
| `SIGNAL_AND_PROFIT` | `mode`, `minProfitRate` | required decimal string, `>= 0` |
| `TRAILING_PROFIT` | `mode`, `activationProfitRate`, `trailingDrawdownRate`, `minimumExitProfitRate`, `requireSellSignal` | first/third decimal strings `>= 0`; drawdown decimal string `> 0`; Boolean literal `true`/`false` required |

Decimal strings retain the accepted v1 canonical normalization (`stripTrailingZeros().toPlainString()`), including canonical `"0"`; hash is SHA-256 of UTF-8 full canonical definition JSON with the explicit v2 root schema. Boolean is a JSON Boolean, not the string `"false"`. Required absent/null/ill-typed values, negative nonnegative fields, zero/nonpositive drawdown, unsupported extra exit properties or an unrecognized schema are invalid before freeze/read. Explicit zero is valid for v2 `minProfitRate`, `activationProfitRate` and `minimumExitProfitRate`; `requireSellSignal=false` is an explicit value, never an omitted default. The old v1 `activationRate`/`drawdownRate` names do **not** alias v2 properties.

The reader dispatches by the **persisted root schema** to an unchanged v1 parser/canonical writer/hash and a separate strict v2 parser/writer/hash. Existing v1 bytes, field order, decimal spelling, definition/config hashes, ConfigSnapshots and frozen StrategyVersions are byte-preserved and must round-trip under v1 golden vectors. Old v1 Fixed/Signal positive-only validation remains historical; v2 zero allowance does not retroactively validate or mutate a v1 freeze. Existing two-field v1 Trailing retains its accepted M3 **HOLD-only** behavior and cannot emit a new trailing SELL because minimum and signal fields are absent. No read-time defaults, hash reinterpretation, record update or same-version executable rule change is allowed. Moving an old Position to a new executable version would require a separately Human-approved strategy/Position migration contract; Issue #57 grants none. New v2 golden vectors must assert exact canonical bytes and hash stability across write/read/restart; expected hash is computed from the complete bytes, never guessed from an exit fragment.

# 156. C3 Approved — Exact Qualified, Durable Peak Protocol

Portfolio is the **single durable owner** of each Position's peak and qualified observation provenance. `Position.highestProfitRate/highestProfitRateAt` and `PositionCommands.updatePeak` are existing M3/W07 fields/API, but a bare old M3 rate/time is not a W07-qualified peak. A future forward-only persisted proof must bind exact `P,C` (`C>0`), W07 return policy ID, snapshot ID/hash, Position/Portfolio financial revisions, B03 CLOSED Market natural key/open/close/firstAcceptedClosedAt and valuationAsOf, B04 frozen fee identity/hash, Trading/run/quote attestations, origin frozen StrategyVersion/ConfigSnapshot, and the accepted observation sequence. If an old stored peak cannot be independently qualified or migrated under a separately reviewed contract, Trailing is typed non-SELL; do not reset it, default it to zero, or silently start a new peak over it. A genuinely absent peak with **no unverifiable predecessor** is initialized by the first qualified, ordered observation.

The comparison authority is the **exact signed fraction** `P/C`; W07's 18-significant-digit representation, displayed highestProfitRate or any blanket scale cannot decide equality. For two observations `(P1,C1)` and `(P2,C2)` with both denominators positive, compare peaks by exact `P1×C2` versus `P2×C1`. Activation/minimum thresholds use §154 exact `P` versus `C×T`. Drawdown from accepted peak `(Pp,Cp)` to current `(P,C)` reaches decimal `D>0` exactly when `Pp×C - P×Cp >= D×Cp×C`. No division/rounding is needed. Preserve exact operands and policy/source identity durably so restart reconstructs the same comparison. An existing `highestProfitRate` is a derived display/projection and may be checked against the exact proof, never used alone for a SELL. No unauthorized rebase when cost/lineage changes.

Admission and decision form one coherent ordered protocol: prove Market sequence and immutable first acceptance, admit the current qualified observation, set **effective peak = max(previous qualified peak, current exact fraction)**, and only then evaluate activation, drawdown, minimum and optional fresh version-scoped edge on that same observation. A newly established peak has drawdown zero. Persist accepted observation/peak and enough proof to reconstruct activated/not-activated state deterministically across restart; an in-memory activation flag cannot be authority. An old/out-of-order bar, late backfill, unproved sequence or first-acceptance, or observation from a mixed financial revision fails closed and cannot update peak or retrigger SELL. Exact duplicate immutable observation is an idempotent no-op with no new peak mutation/SELL; same identity with different content rejects.

Use **two separate identities**. The durable **Peak observation semantic key** is Position, originating StrategyVersion, execution mode/runScope, symbol/interval, authoritative CLOSED Market bar natural key and accepted sequence, an immutable ordered **APPLIED financial-event epoch** (the proven identities/order of economic applications that change that Position's P/C, including a genuinely applied partial SELL), and purpose `PEAK_OBSERVATION`. The financial epoch is not the mutable Position revision produced by a Peak-only update. The separate **evidence identity/content** binds snapshotId/hash, exact P/C, Position/Portfolio revisions, fee/run/quote/Market proof and source hash to that semantic key; these facts certify or conflict with an observation but cannot by themselves mint a new semantic key. A different snapshotId for the same bar and financial epoch is the **same** observation, not a new Peak/SELL opportunity. If its qualified underlying economic/source content is equivalent, including a proven revision change caused **only** by the already accepted Peak update, the retry is an idempotent no-op. If P/C, underlying financial/Market/fee/source lineage or unproved revision content differs, reject the same-event conflict as typed non-SELL and preserve the previously accepted fact. No replacement by the later snapshot is inferred.

A later accepted CLOSED bar with proven first-acceptance order, or a genuinely new ordered APPLIED financial event such as partial SELL followed by a coherent qualified valuation, may create a **new Peak observation key** even if the bar is unchanged after that financial event. It must pass §154 qualification and the existing strict order/partial comparability rules; a mere recapture, fee/source change without an identity-defining economic/Market event, Peak-induced revision, retry or backfill does not. New Peak observation authority does **not** restore an already consumed Signal Edge. Portfolio serializes admission by row lock/revision CAS, records semantic-key uniqueness and immutable content/proof, and rechecks both under concurrency and restart. Pure ExitPolicy has no I/O or hidden Portfolio mutation. Future forward-only schema/jOOQ proof must retain both identities, exact operands, order and conflict/no-op behavior; no migration is performed here.

A genuine APPLIED partial SELL neither resets nor fabricates peak. Continue the same Position/full-Position cumulative `P` and original `C` only after revision-consistent qualified applied finance; partial-SELL or remaining-cost rates cannot replace them. If an additional entry changes original C, or historical peak comparability cannot be proved, return typed non-SELL pending a separately reviewed comparability/migration policy—never guess a reset/rebase. During `PENDING_EXIT` with unresolved flow, do not emit a second SELL or mutate Trailing peak from an unfinalized exit. After verified cancellation/partial finalization, restore the authoritative prior OPEN/DEEP_HOLD state and re-evaluate only on fresh, appropriately later qualified observations; do not reuse the old edge. DEEP_HOLD changes no quantity, cost or realized PnL and is eligible on later qualified cycles.

# 157. C4/C5 Approved — Origin-Version Edge, Typed Decision Boundary

Each Position resolves its own originating immutable StrategyVersion and ConfigSnapshot, even after Champion promotion. Its Signal State and indicator/Signal proof are independent in the origin-version, symbol, interval, execution-mode and run-scope lineage. Only one fresh, accepted `GREEN -> RED` transition yields `SELL_CANDIDATE`; RED->RED, recovery reconstruction/baseline, stale/backfilled Kline or a previously consumed edge for that Position cannot retrigger. No Champion-scoped edge or threshold fallback. Missing old-version indicator/Signal proof is typed non-SELL. The **Signal Edge consumption semantic key** binds Position, origin version, execution mode/runScope, symbol/interval, authoritative accepted CLOSED Kline/transition identity and purpose `SELL_CANDIDATE_CONSUMPTION`. Its immutable **Signal-specific** source content hash proves the transition and detects conflicting claims; valuation snapshotId/hash, fee proof, financial epoch and mutable Position/Portfolio revisions are evidence, **not new consumption identity**. Once a permitted evaluation durably records consumption, that edge is consumed once for that Position. A later snapshot or post-partial Peak observation at the same transition cannot reuse it; same-event equivalent retry is no-op. Different Signal content or underlying qualified P/C/source content against the recorded consumption proof is conflict/non-SELL, never a replacement evaluation or a second SELL. Only a genuinely later accepted fresh GREEN->RED transition after the required intervening Signal State can supply a new edge. Concurrent/restarted replay cannot produce multiple decisions. Independent A/B/C Positions remain independent; no SELL_ALL or forced loss liquidation.

Future **B01** includes the read-only active V022 adapter, exact amount/provenance public contract, per-origin-version edge for Fixed/Signal, deterministic existing ExitPolicy adaptation, Position-specific evidence and real PostgreSQL APPLIED BUY/partial SELL positive/negative proofs. If that cannot fit one reviewable R3 Batch, request another Human scope decision; no automatic sub-Batch. Future **B02** includes v2 Trailing, v1 HOLD-only replay, qualified Portfolio-owned durable peak and restart/concurrency/partial/cancel/DEEP_HOLD proof. Both need separately approved Task Packets. B02 cannot be an isolated pure policy while the active adapter still rejects all Positions.

The adapter preserves every W07 typed cause and projects it to a Strategy-owned typed primary reason. For a **known target Position**, unavailable financial input produces an evidence-bound `HOLD` with no SELL; valid P/C below T alone yields `PROFIT_NOT_ELIGIBLE`. **Classification order:** first inspect and de-duplicate granular `PositionRate.kind=UNAVAILABLE` `reasons` and adapter causes; `UNAVAILABLE` is a status, **not** itself a generic PnL cause. Map each cause to the source categories below, then choose the primary. A single recognized category (even with multiple codes in that category) gets its specific reason **only if no unclassifiable/core-invalid cause coexists**. A missing V022 projection, empty reasons, any unclassifiable cause, invalid/inconsistent core P/C or snapshot, or two or more independent unavailable categories gets `PNL_NOT_READY` primary. Whenever generic primary coexists with recognized categories, retain every distinct specific mapped category as secondary in lexical reason-code order. Original W07 reason codes are likewise retained de-duplicated in stable lexical code order. Required mapping for the later B01 contract:

| W07/adapter condition | Strategy primary reason | Evidence behavior |
|---|---|---|
| V022 projection absent; `UNAVAILABLE` without a classifiable granular cause; invalid original C/P, `INCONSISTENT_SNAPSHOT`, `POSITION_STATE_UNAVAILABLE`, `INVALID_COST_BASIS`, or an inappropriate `HISTORICAL_LEDGER_UNAVAILABLE` active request | `PNL_NOT_READY` | core invalidity/missing projection only; `UNAVAILABLE` with a recognized single source cause takes its source-specific row, never this row merely because kind is `UNAVAILABLE`; never substitute P=0 |
| actual Fill fee valuation pending or frozen prospective quote exit fee absent | `FEE_VALUATION_PENDING` | retain `PENDING_FEE_VALUATION` / `PENDING_EXIT_FEE_ESTIMATE` and policy/issuer cause |
| sourced CLOSED Market/asOf/continuity proof unavailable | `MARKET_VALUATION_NOT_READY` | retain `PENDING_MARKET_VALUATION` and Market cause |
| run/scope/Trading authority unavailable | `AUTHORITY_NOT_READY` | retain `PENDING_AUTHORITY` / `INCOMPLETE_EXECUTION_FACTS` / `STALE_EXIT_FLOW` as applicable |
| independent symbol→quote/currency proof unavailable | `QUOTE_PROOF_NOT_READY` | retain `CURRENCY_PROOF_UNAVAILABLE` and quote scope |
| original-version indicator/Signal/edge lineage unavailable | `SIGNAL_NOT_READY` | retain version, bar, source and precise missing proof; never Champion fallback |
| trusted P/C and T, exact comparator false | `PROFIT_NOT_ELIGIBLE` | include P,C,T and exact comparison; this reason is forbidden for unknown P/C |

For example, `kind=UNAVAILABLE,reasons=[PENDING_EXIT_FEE_ESTIMATE]` is **FEE_VALUATION_PENDING**, `[PENDING_MARKET_VALUATION]` is **MARKET_VALUATION_NOT_READY**, `[PENDING_AUTHORITY]` is **AUTHORITY_NOT_READY**, and `[CURRENCY_PROOF_UNAVAILABLE]` is **QUOTE_PROOF_NOT_READY**; none is generic merely because the kind is UNAVAILABLE. Fee plus Market yields primary `PNL_NOT_READY` with both specific secondary categories and both original codes. `UNPROVEN_LEGACY` remains separately scoped audit evidence and alone cannot negate otherwise qualified cumulative Position P/C; if it is the sole reason on an unavailable target projection, it is unclassifiable for active exit and yields `PNL_NOT_READY`, never READY. A missing reliable Position/Portfolio context has **no fabricated target Position** and follows existing orchestration/runtime `SKIP` with `INVALID_CONTEXT` plus traceable unavailable causes, not a made-up Position HOLD. `PENDING_EXIT` with an unresolved flow cannot yield a new SELL. M3 `DecisionType` is `BUY/SELL/HOLD/SKIP/NO_ACTION`; **DEEP_HOLD is not a StrategyDecision enum value**. A future `ExitEvaluation` may separately propose a DEEP_HOLD `stateUpdate`, while the StrategyDecision projection stays type-safe (`HOLD` or `SKIP` as context permits). Portfolio lifecycle mutation requires separately authorized orchestration. W08 output stops at evidence-bound Position-specific StrategyDecision; W09 retains Decision→TradingIntent/Final Admission/Order. W08 has no Fill, reservation, capital, production or Live side effect.

# 158. Normative Future PostgreSQL, Replay and Negative Vectors

These are required for later separately approved B01/B02 implementation, **not executed by this SPEC rework**:

| Vector | Required later assertion |
|---|---|
| Exact threshold equality/traps | Qualified `P=1,C=100,T=.01` passes; `P=.9999999999999999995` fails and `P=1.0000000000000000005` passes even if rendered rate matches. At `T=0`, `P=0` passes, negative P fails; missing/zero/negative/mismatched original C yields typed non-SELL. Released/remaining cost and UI rate never replace C/P. |
| Real active PostgreSQL path | Genuine APPLIED BUY + partial SELL: cumulative realized `3.94`, qualified remaining estimated unrealized `17.88`, full P `21.82`, original C `50.10`, remaining basis `30.06`. V022 `CURRENT_ESTIMATED_FULL_POSITION` and complete B03/B04/Trading/run/quote test-only attestations yield eligible/noneligible decisions by frozen T; `FULL_ACTUAL_CLOSED` cannot authorize active exit. Remove each proof independently for §157 reasons. |
| UNAVAILABLE source classification | Real PostgreSQL active path with `PositionRate.kind=UNAVAILABLE,reasons=[PENDING_EXIT_FEE_ESTIMATE]` yields target HOLD / primary `FEE_VALUATION_PENDING`, and fee code retained; `[PENDING_MARKET_VALUATION]` yields `MARKET_VALUATION_NOT_READY`, `[PENDING_AUTHORITY]` yields `AUTHORITY_NOT_READY`, and `[CURRENCY_PROOF_UNAVAILABLE]` yields `QUOTE_PROOF_NOT_READY`. Fee + Market yields primary `PNL_NOT_READY`, both specific secondary categories and both original codes in stable order; two fee codes remain one fee category. Empty/unclassifiable reasons and invalid P/C yield generic `PNL_NOT_READY`; scoped `UNPROVEN_LEGACY` alone cannot erase independently proven P/C. No case emits `PROFIT_NOT_ELIGIBLE` without qualified P/C. |
| Exact fraction rounding trap | Peak `(Pp=1,Cp=3)`, current `(P=.9999999999999999997,C=3)`, `D=.0000000000000000001`: exact drawdown equals D and qualifies if other gates pass, although 18-significant-digit rates can display equal. Current `P=.99999999999999999985` gives drawdown `0.00000000000000000005 < D` and does not qualify. Negative fractions and differing positive denominators use exact cross-products. |
| Same-bar/activation | First qualified observation initializes only with no untrusted predecessor; v2 activation/minimum `0` accepted, drawdown `0` rejected. New same-bar peak yields effective drawdown `0`, never an old-peak SELL. Exact activation/minimum equality passes; near-equality just below fails. Optional `requireSellSignal=true` requires fresh origin-version SELL_CANDIDATE. |
| v1/v2 frozen replay | v1 full canonical bytes/hash and ConfigSnapshot read unchanged across restart; old two-field v1 Trailing remains HOLD-only and v1 Fixed/Signal zero remains invalid. v2 full canonical JSON/hash golden vectors for explicit fields, `false` Boolean and zero strings; missing/null/wrong type/extra fields fail. No V021-to-V022 retro-certification, no old Position conversion. |
| Peak replay/legacy | Old bare `highestProfitRate` without qualified W07 provenance gives typed non-SELL; no reset to first new observation. Exact duplicate immutable observation no mutation/SELL; same key different content rejects; older/out-of-order/late-backfill/unproved sequence rejects even if its profit is higher; restart preserves peak/activation; racing observations serialize by row lock/CAS and stable key unaffected by peak revision. |
| Cross-snapshot semantic replay | Same Position/origin version/scoped CLOSED bar/financial epoch/Peak purpose under snapshot IDs S1 and S2: equivalent qualified underlying economic/source content is one Peak observation/no second SELL, regardless of Peak-only Position revision; differing P/C, fee/source hash or underlying lineage for that same semantic event is conflict/non-SELL and cannot overwrite S1. The same accepted GREEN->RED Edge under S1/S2 is consumed once per Position despite snapshot or applied partial SELL; a different snapshot never mints another Edge. A genuinely later accepted bar with a fresh GREEN->RED after intervening Signal State has a new consumption key. An ordered APPLIED partial SELL with coherent new financial epoch may create a new qualified Peak observation at the same bar, but cannot reuse the old Edge. Assert durable uniqueness, CAS, restart, rollback and concurrent retry behavior in PostgreSQL. |
| Partial/PENDING_EXIT/cancel/DEEP_HOLD | Qualified peak `5/100`, real APPLIED partial SELL then qualified full-Position `4/100` with original C `100`, D `.01`, activation `.04`, minimum `.02` reaches drawdown at equality on a fresh eligible cycle, without reset; additional entry changing C or unprovable comparability is non-SELL. During unresolved PENDING_EXIT, higher observation neither mutates peak nor emits second SELL. Verified cancel/partial finalization restores prior OPEN/DEEP_HOLD and only a later fresh qualified observation/edge may act; old edge cannot replay. DEEP_HOLD economics unchanged, later eligible evaluation allowed. |
| Version and idempotence | Independent A/B/C Positions; old origin version after Champion promotion; GREEN->RED once versus RED->RED, baseline/recovery/backfill and consumed edge; missing old-version inputs non-SELL. Same durable Position/version/bar/source/purpose key idempotent across restart/concurrency regardless of mutable peak Position revision. No duplicate Decision, Peak mutation, Order, Fill or capital effect. |
| W07 limits and persistence | B03 entire-known CLOSED N=4096 succeeds only when otherwise complete; 4097th unavailable. Historical ledger remains unavailable, per-SELL `UNPROVEN_LEGACY` audit stays separate, missing production fee/run/quote stays non-READY, G2 and open risks remain. Future forward-only PostgreSQL/Flyway/jOOQ proof must show exact P/C, qualification/ordering identities, uniqueness, immutable v1/v2 read, conflict/rollback/restart; no migration or issuer is added here. |
