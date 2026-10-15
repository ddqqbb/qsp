# QSP-14P Frontend Design System / Accessibility 与 Visualization Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Frontend Design System / Design Tokens / Shared Components / Accessibility / Data Visualization / Number & Time Presentation / Responsive & Density Governance  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Vue Router / Element Plus / Apache ECharts / Vitest / Playwright  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Applies To**: QSP Operator Console 全部 Workspace  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`
> - `QSP-14C-Market-Signal与Strategy-Monitoring-Workspace-v1.0.md`
> - `QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`
> - `QSP-14F-Strategy-Promotion与Champion-Governance-Workspace-v1.0.md`
> - `QSP-14G-Research-Backtest-Experiment与Shadow-Workspace-v1.0.md`
> - `QSP-14H-AI-Research与Evolution-Workbench-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md`
> - `QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md`
> - `QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md`
> - `QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md`
> - `QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md`

---

# 1. Objective

QSP Operator Console 不是普通 CRUD 后台。

它同时展示：

```text
Market Data
Signal
Order / Fill
Position
Portfolio
PnL
Risk
Readiness
Incident
Integrity
Release
AI Research
Backtest
Acceptance
Runtime
Security
```

其中大量状态具有相反或容易混淆的视觉含义：

```text
Signal GREEN
```

表示策略信号，

但：

```text
Health GREEN
```

可能表示健康，

而：

```text
PnL Green
```

可能表示正收益。

如果每个 Workspace 自行决定颜色、字体、状态标签和 Chart 规则，很容易出现：

```text
同一个RED
在Market里表示SELL signal
在Incident里表示Critical
在PnL里表示loss
在Button里表示destructive action
```

进一步会产生：

```text
颜色本身被误当成业务状态
Chart插值掩盖缺失行情
前端把百分数四舍五入后误导资金判断
同一金额在不同页面显示不同precision
UTC和Local时间混在一起
Status badge只有颜色没有文字
移动端把关键列隐藏掉
Disabled按钮看起来像“没有权限”
不同页面的Critical有不同严重程度
```

因此 14P 正式建立：

```text
Design Tokens
→ Primitive Components
→ Semantic Components
→ Domain Presentation Components
→ Workspace Composition
```

以及：

```text
Authoritative Data
→ Typed Presentation Adapter
→ Formatting Policy
→ Accessible Visual Encoding
→ Table / Chart / Status Rendering
```

核心原则：

> **QSP Design System 的目标不是“好看”，而是让 Operator 在高密度、高风险环境下快速、准确、可访问地理解同一份权威事实。视觉表达不能改变业务语义，也不能成为新的判断权威。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Visual Style
≠ Business Semantics

Color
≠ State

Color
≠ Severity

Icon
≠ State By Itself

Badge
≠ Authority

Signal GREEN
≠ Success

Signal RED
≠ Error

PnL Positive
≠ System Healthy

PnL Negative
≠ Incident

Incident CRITICAL
≠ Trading Signal RED

Health SAFE
≠ Live Enabled

Displayed Green
≠ Live Ready

Chart
≠ Source Of Truth

Chart Point
≠ Raw Fact Unless Declared

Interpolated Point
≠ Observed Point

Downsampled Point
≠ Decision Input

Tooltip
≠ Audit Evidence

Table Sort
≠ Business Ranking

Formatting
≠ Calculation

Rounded Display
≠ Rounded Authority

Decimal Display
≠ JS Number Authority

Currency Symbol
≠ Asset Identity

Local Time
≠ Canonical Time

Relative Time
≠ Audit Timestamp

Responsive Hiding
≠ Permission Hiding

Disabled
≠ Unauthorized

Read-Only
≠ Hidden

Tooltip
≠ Accessible Label

Hover
≠ Required Interaction

Animation
≠ State Change

Skeleton
≠ Data

Empty Illustration
≠ Empty Authority

Component Library
≠ Business Rule Engine

Element Plus
≠ QSP Design Semantics

ECharts
≠ Market / Strategy Authority

Design Token
≠ Feature Flag

Theme
≠ Environment Authority

Dark Mode
≠ Production Mode
```

---

# 3. Design System Core Invariants

必须永久成立：

```text
all shared visual semantics
must be token-driven

all business status rendering
must include textual meaning

all critical status rendering
must not rely on color alone

all icons
must have accessible names when semantically meaningful

shared component behavior
must remain consistent across workspaces

frontend
must not duplicate business rules in visual components

frontend
must not calculate authoritative PnL in display components

frontend
must not infer readiness from multiple green badges

frontend
must not infer severity from color

frontend
must not mutate source data while formatting

frontend
must not silently truncate meaningful precision

frontend
must not silently interpolate missing market data

frontend
must not hide missing data behind smooth chart curves

frontend
must not use browser-local timezone as canonical storage/time authority

frontend
must preserve exact IDs/hashes behind abbreviated display

frontend
must provide keyboard access to all actionable controls

frontend
must provide visible focus states

frontend
must support reduced-motion preference

frontend
must preserve operation usability without mouse hover

frontend
must keep production environment distinguishable without color alone

frontend
must keep Signal GREEN/RED distinguishable from success/error semantics

frontend
must keep destructive actions distinguishable from negative financial values

Element Plus
must be wrapped where QSP semantics are required

ECharts
must be treated as presentation only

design-system change
must not silently change financial/business meaning
```

---

# 4. Scope

本规格定义：

```text
Design Token Architecture
Semantic Color Roles
Typography
Spacing
Sizing
Border / Surface / Elevation
Iconography
Status Badge Semantics
Buttons / Actions
Forms
Dialogs / Drawers
Tables
Descriptions / Key-Value Views
IDs / Hashes
Financial Number Formatting
Percentage Formatting
Quantity / Price Formatting
Time Presentation
Duration Presentation
Environment Presentation
Signal Presentation
Risk / Severity Presentation
Charts
Kline Visualization
PnL Visualization
Market Data Gaps
Downsampling
Tooltips / Legends
Responsive Layout
Information Density
Keyboard Navigation
Screen Reader Semantics
Focus Management
Reduced Motion
Contrast
Error / Empty / Loading Presentation
Visual Regression
Design-System Governance
Testing
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
custom UI framework replacing Element Plus
custom chart engine replacing ECharts
brand marketing website
3D visualization
canvas-only operator UI
mobile-native app
full WCAG certification process
full multi-brand theming
user-custom CSS
theme marketplace
arbitrary color editor
dashboard drag-and-drop builder
low-code form builder
generic report designer
frontend-side financial calculator authority
```

---

# 6. Architecture

正式层级：

```text
Design Tokens
↓
Primitive Wrappers
↓
Semantic Components
↓
Domain Presentation Components
↓
Workspace Components
↓
Pages
```

---

# 7. Design Token Directory

建议：

```text
unm/src/design-system/
├── tokens/
│   ├── color.ts
│   ├── typography.ts
│   ├── spacing.ts
│   ├── size.ts
│   ├── radius.ts
│   ├── elevation.ts
│   ├── motion.ts
│   ├── density.ts
│   └── z-index.ts
├── semantics/
│   ├── status.ts
│   ├── severity.ts
│   ├── signal.ts
│   ├── financial.ts
│   ├── environment.ts
│   └── accessibility.ts
├── components/
├── formatting/
├── visualization/
└── index.ts
```

---

# 8. CSS Variables

最终视觉 token 应映射为：

```text
CSS custom properties
```

例如：

```css
--qsp-surface-default
--qsp-text-primary
--qsp-border-default
--qsp-status-success-bg
--qsp-status-critical-bg
```

---

# 9. No Raw Color In Workspace

Workspace业务组件禁止大量直接写：

```css
color: #ff0000;
background: green;
```

应通过：

```text
semantic token
```

---

# 10. Exceptions

图表 series palette 可由 visualization layer集中定义。

---

# 11. Token Layers

至少：

```text
Primitive Token
Semantic Token
Component Token
```

---

# 12. Primitive Token

例如：

```text
neutral-100
neutral-900
space-2
font-size-sm
radius-md
```

---

# 13. Semantic Token

例如：

```text
text-primary
surface-critical
signal-green
financial-positive
environment-production
```

---

# 14. Component Token

例如：

```text
status-badge-critical-background
table-row-hover
command-button-destructive
```

---

# 15. Semantic Priority

业务代码：

优先使用：

```text
semantic/component tokens
```

而不是 primitive色值。

---

# 16. Theme

允许：

```text
LIGHT
DARK
SYSTEM
```

如果产品设置支持。

---

# 17. Theme Does Not Encode Environment

Production不能靠：

```text
red theme
```

作为唯一识别。

---

# 18. Environment Identity

Production必须使用：

```text
text label
icon
persistent header placement
optional accent
document title prefix
```

---

# 19. Environment Tokens

建议：

```text
environment.production
environment.acceptance
environment.test
environment.development
```

---

# 20. Production Label

至少：

```text
PRODUCTION
```

可本地化显示，但 technical identifier保留。

---

# 21. Acceptance Label

至少：

```text
ACCEPTANCE
```

---

# 22. No Environment By Background Only

---

# 23. Typography

目标：

```text
high-density operational readability
```

---

# 24. Typography Roles

至少：

```text
display
page-title
section-title
body
body-strong
caption
code
numeric-tabular
```

---

# 25. Numeric Font

金融/时间/统计值推荐：

```text
tabular numerals
```

---

# 26. Monospace

用于：

```text
ID
hash
revision
clientOrderId
artifact digest
requestId
correlationId
```

---

# 27. No Monospace Everything

---

# 28. Font Size Minimums

不得因为高密度而让：

```text
critical status / body text
```

不可读。

具体尺寸由 token定义并经过 accessibility review。

---

# 29. Line Height

长 reason / audit text：

必须有足够 line height。

---

# 30. Text Truncation

允许：

```text
IDs
hashes
very long technical labels
```

但必须：

```text
copy full
view full
```

---

# 31. Meaningful Text

禁止截断后导致：

```text
status ambiguity
```

例如：

```text
PRODUCTION RESTRICTED
```

不能变成只剩：

```text
PROD...
```

---

# 32. Spacing

统一 token：

```text
space-1
space-2
space-3
...
```

---

# 33. Density

支持至少：

```text
COMFORTABLE
COMPACT
```

如果实现。

---

# 34. Default Density

Operator Console：

```text
COMPACT but accessible
```

---

# 35. Density Does Not Remove Information

只能改变：

```text
padding
row height
spacing
```

不能隐藏：

```text
status text
revision
critical blocker
```

---

# 36. Surface Hierarchy

至少：

```text
page
section
card
panel
overlay
critical-banner
```

---

# 37. Elevation

不得用过度 shadow造成：

```text
fake hierarchy
```

---

# 38. Z-Index

集中 token管理：

```text
header
sidebar
dropdown
popover
dialog
critical-overlay
toast
```

---

# 39. No Arbitrary `z-index: 999999`

---

# 40. Iconography

统一 icon registry。

---

# 41. Semantic Icons

至少：

```text
info
success
warning
critical
unknown
stale
lock
read-only
production
live
guard
incident
clock
integrity
```

---

# 42. Icon + Text

Critical语义：

必须：

```text
icon + text
```

---

# 43. Decorative Icons

标记：

```text
aria-hidden="true"
```

---

# 44. Meaningful Icon

必须：

```text
accessible name
```

---

# 45. Status Semantics Registry

必须集中定义：

```ts
interface StatusPresentation {
  labelKey: string;
  semanticRole: string;
  icon: string;
  tone: string;
  ariaLabelKey?: string;
}
```

---

# 46. Domain Status Registry

按 domain拆：

```text
system health
signal
order
position
risk
incident
readiness
integrity
release
validation
security
```

---

# 47. No Generic `status === GREEN`

---

# 48. Signal Presentation

正式：

```text
GREEN
RED
NEUTRAL
```

---

# 49. Signal Visual Semantics

必须至少：

```text
label
icon/shape
color
score where relevant
```

---

# 50. Signal GREEN

绝不能复用：

```text
success check-circle
```

作为唯一 icon。

---

# 51. Signal RED

绝不能复用：

```text
error cross
```

作为唯一 icon。

---

# 52. Suggested Signal Shape

例如：

```text
GREEN → upward/positive signal glyph
RED → downward/negative signal glyph
NEUTRAL → neutral glyph
```

具体图标由设计系统确定。

---

# 53. Business Success

应使用：

```text
SUCCESS
```

独立 semantic role。

---

# 54. Business Failure

应使用：

```text
FAILED
```

独立 semantic role。

---

# 55. Severity Registry

统一：

```text
INFO
WARNING
HIGH
CRITICAL
```

或 domain canonical severity。

---

# 56. Severity ≠ Status

例如：

```text
Incident state = OPEN
Severity = CRITICAL
```

两个维度独立。

---

# 57. Risk Presentation

Risk limit / restriction：

必须显示：

```text
state text
reason
source
asOf
```

不只 badge。

---

# 58. Readiness

必须显示：

```text
READY
NOT_READY
STALE
INDETERMINATE
```

并使用独立语义。

---

# 59. UNKNOWN

统一：

```text
question/unknown icon
text
neutral but attention-worthy tone
```

不得显示为success。

---

# 60. STALE

统一：

```text
stale/clock icon
text
timestamp
```

---

# 61. Disabled

按钮 disabled：

必须通过：

```text
visible label
disabled style
reason via text/tooltip/help
```

---

# 62. Unauthorized

如果用户没有权限：

根据 14A：

```text
hidden / read-only / route 403
```

不能仅以 disabled gray button表达。

---

# 63. Buttons

统一 action types：

```text
PRIMARY
SECONDARY
TERTIARY
RESTRICTIVE
DESTRUCTIVE
```

---

# 64. PRIMARY

每个 view/dialog：

通常只应有一个主要推进动作。

---

# 65. RESTRICTIVE

用于：

```text
Disable Live
Arm safety restriction
Pause risky work
```

---

# 66. DESTRUCTIVE

用于：

```text
Purge
Revoke
Delete allowed draft
```

---

# 67. Restrictive ≠ Destructive

关闭 Live是限制性安全动作，

不应和数据删除使用同一视觉语义。

---

# 68. Dangerous Production Action

按钮旁必须有：

```text
target
environment
state context
```

由 14O confirmation负责。

---

# 69. Button Icon-Only

只有常见、低风险动作可使用，

且必须：

```text
accessible label
tooltip
keyboard focus
```

---

# 70. No Icon-Only Critical Mutation

---

# 71. Forms

统一：

```text
Label
Control
Help Text
Validation
Error Summary
```

---

# 72. Required Fields

不能只靠：

```text
red asterisk
```

应有：

```text
required semantics
```

---

# 73. Validation Error

必须：

```text
text
field association
aria-describedby
```

---

# 74. Global Form Error

放在：

```text
error summary
```

并可 focus。

---

# 75. Read-Only Field

必须在视觉上仍清晰，

不能像 disabled input一样难读。

---

# 76. Secret Input

QSP治理页面原则上：

```text
no SecretMaterial inputs
```

---

# 77. Decimal Input

必须：

```text
string-based
```

避免 JS number precision。

---

# 78. Numeric Constraints

前端可提示：

```text
min/max/step
```

但 backend最终 authority。

---

# 79. Dialog

Critical dialog必须：

```text
title
purpose
target
environment
consequence
blockers
primary action
cancel
```

---

# 80. Dialog Focus

打开：

```text
focus heading or safe first control
```

---

# 81. Dialog Close

Esc行为：

对不可中断的 local confirmation可以关闭，

但：

```text
closing dialog
≠ cancel server command
```

---

# 82. Focus Trap

必须。

---

# 83. Drawer

适合：

```text
secondary detail
command activity
filters
```

不应承载过于复杂的关键审批主流程。

---

# 84. Tables

Operator Console核心组件。

---

# 85. Table Requirements

至少支持：

```text
server-side filtering
server-side cursor pagination
stable sorting
column labels
empty state
loading state
stale state
keyboard access
row action access
```

---

# 86. Sticky Header

大型 operational table推荐。

---

# 87. Sticky Critical Columns

可用于：

```text
ID/status
```

但必须避免窄屏信息挤压。

---

# 88. Horizontal Scroll

允许。

---

# 89. No Critical Column Silent Hide

Responsive时不能默认隐藏：

```text
status
environment
risk
PnL
order state
incident severity
```

如果空间不足：

```text
stack / details row / horizontal scroll
```

---

# 90. Table Row Color

不能作为唯一状态。

---

# 91. Row Action

推荐：

```text
explicit action menu
```

避免整行 click同时承担 selection/navigation/mutation。

---

# 92. Table Selection

checkbox必须有 accessible label。

---

# 93. Cursor Pagination

显示：

```text
Next / Previous
```

而不是伪 page count。

---

# 94. Unknown Total

不要假装：

```text
Page 2 of 37
```

除非 backend有准确 total。

---

# 95. Empty Table

显示：

```text
No matching records
```

并区分：

```text
no data
filtered empty
```

---

# 96. Descriptions / Key-Value

用于：

```text
resource identity
current state
hashes
revisions
metadata
```

---

# 97. Technical IDs

统一 `QspTechnicalId`：

```text
abbreviated visual
copy full
open detail
```

---

# 98. Hashes

显示：

```text
prefix…suffix
```

且：

```text
copy exact full
```

---

# 99. Hash Comparison

如果 expected vs observed：

必须完整可比。

---

# 100. No Ambiguous Truncation

两个 hash prefix相同时：

应扩展更多字符。

---

# 101. Financial Presentation

必须集中：

```text
unm/src/design-system/formatting/financial.ts
```

---

# 102. Authority

所有金融值来自：

```text
backend decimal strings
```

---

# 103. No JS Float Authority

禁止：

```ts
Number(netProfit)
```

再作为 authoritative calculation。

---

# 104. Display Decimal Library

如果需要：

使用批准的 decimal library，

仅用于：

```text
format
comparison for UI-only presentation
```

不承担后端业务结算。

---

# 105. Money View

统一：

```text
value
asset
precision policy
sign
```

---

# 106. Asset Required

禁止只显示：

```text
2000.00
```

应显示：

```text
2,000.00 USDT
```

或表头明确 asset。

---

# 107. Quantity

例如：

```text
0.00123456 BTC
```

按 exchange/asset presentation precision。

---

# 108. Price

必须区分：

```text
display precision
trading tick size
```

显示精度不能暗示订单可接受 precision。

---

# 109. Fees

必须：

```text
amount + fee asset
```

如果已折算 quote value：

标明：

```text
feeQuoteValue
```

---

# 110. PnL

显示至少：

```text
Net Profit
Net Profit Rate
Realized / Unrealized distinction
asset / percent
```

---

# 111. Positive / Negative

必须：

```text
+ / -
textual context
```

颜色辅助。

---

# 112. Zero

独立 neutral。

---

# 113. Negative PnL

不得使用：

```text
Critical Incident red semantic
```

完全相同的 visual treatment。

---

# 114. Percentage

统一：

```text
decimal source
→ percentage formatting
```

---

# 115. Percent Input Semantics

必须明确后端到底传：

```text
0.01
```

还是：

```text
1
```

禁止组件猜。

---

# 116. Rate Naming

API字段应明确：

```text
profitRate
feeRate
takerBuyRatio
```

presentation adapter统一 contract。

---

# 117. Basis Point

如未来使用：

必须明确：

```text
bps
```

不和 percentage混。

---

# 118. Rounding

仅用于 display。

---

# 119. Hover / Expanded Value

对关键金融值允许展示：

```text
full precision
```

---

# 120. Scientific Notation

默认禁止用于正常交易金额。

---

# 121. Very Small Quantity

如果需要科学计数法：

必须由 formatter policy明确。

---

# 122. Time Presentation

集中：

```text
unm/src/design-system/formatting/time.ts
```

---

# 123. Canonical Time

API：

```text
UTC Instant
```

---

# 124. Default Display

Operator可看到：

```text
localized display
```

但 technical/critical时间应提供：

```text
UTC
```

---

# 125. Audit Time

推荐：

```text
YYYY-MM-DD HH:mm:ss.SSS UTC
```

或统一 locale equivalent，

且明确 UTC。

---

# 126. Market Candle Time

必须明确：

```text
openTime
closeTime
interval
```

---

# 127. Relative Time

例如：

```text
3 min ago
```

只能作为辅助。

---

# 128. Relative Time Tooltip

必须给：

```text
absolute timestamp
```

---

# 129. Stale Time

必须显示：

```text
asOf
age
freshness state
```

---

# 130. Duration

显示：

```text
elapsed
latency
timeout
RTO
```

使用 duration formatter。

---

# 131. Duration ≠ Timestamp

---

# 132. Timezone Preference

如果未来支持：

```text
UTC
LOCAL
```

只影响 presentation。

---

# 133. Timezone Preference Does Not Affect API

---

# 134. Chart Governance

所有 ECharts 图表必须经过：

```text
visualization adapter
```

---

# 135. Visualization Directory

建议：

```text
unm/src/design-system/visualization/
├── chart-theme.ts
├── axis.ts
├── tooltip.ts
├── time-series.ts
├── kline.ts
├── pnl.ts
├── volume.ts
├── signal.ts
├── missing-data.ts
├── downsampling.ts
└── accessibility.ts
```

---

# 136. Chart Source Contract

每个 Chart组件必须明确：

```text
data source
time range
interval
asOf
sampling
missing-data policy
```

---

# 137. Chart Is Presentation

固定：

```text
chart-derived visual
≠ authoritative calculation
```

---

# 138. No Hidden Transformation

任何：

```text
normalize
aggregate
downsample
smooth
interpolate
```

必须由 adapter显式配置。

---

# 139. Default Smooth

时间序列默认：

```text
smooth = false
```

避免视觉上制造未观察路径。

---

# 140. Missing Data

必须：

```text
gap
```

---

# 141. No Silent Interpolation

禁止：

```text
connectNulls = true
```

用于表示市场事实，除非明确是 presentation-only derived metric且有标记。

---

# 142. Data Gap Marker

Market chart：

可显示：

```text
gap region
data quality annotation
recovery marker
```

---

# 143. Closed / Open Candle

Formal strategy只使用：

```text
closed candle
```

如果 UI展示当前 open candle：

必须视觉区分：

```text
OPEN / provisional
```

---

# 144. No Open Candle As Formal Decision Input

Chart不能暗示相反。

---

# 145. Kline

必须至少正确展示：

```text
open
high
low
close
volume
openTime
closed state
```

---

# 146. Kline Interval

必须显示：

```text
15m
```

或当前 interval。

---

# 147. Signal Overlay

如果在Kline图叠加：

```text
GREEN / RED / NEUTRAL
BUY_TRIGGER / SELL_CANDIDATE
```

必须明确区分。

---

# 148. Signal ≠ Execution

图例必须保留：

```text
BUY_TRIGGER
≠ Order
```

---

# 149. Sell Candidate ≠ Sell Fill

同理。

---

# 150. Order / Fill Overlay

如果显示：

使用不同 glyph：

```text
Decision
Intent
Order
Fill
Position
```

---

# 151. Do Not Collapse Timeline

---

# 152. Volume

Volume与Price轴独立。

---

# 153. Taker Buy Ratio

百分比轴必须明确：

```text
0–100%
```

或 ratio contract。

---

# 154. Indicator Warmup

Indicator尚未 READY：

图表显示：

```text
NOT_READY / warmup
```

而不是 0。

---

# 155. Failed Indicator

显示 gap/error marker，

不能填 0。

---

# 156. Downsampling

只允许：

```text
presentation
```

---

# 157. Decision Data

不得使用 downsampled series作为：

```text
Strategy Runtime input
```

---

# 158. Downsampling Metadata

Chart tooltip/info：

显示：

```text
sampled
original count
rendered count
method
```

如果使用。

---

# 159. Time Range

必须精确显示：

```text
from
to
interval
```

---

# 160. Zoom

只改变 view，

不改变后端 business query authority之外的事实。

---

# 161. Chart Tooltip

至少：

```text
timestamp
series label
exact displayed value
asset/unit
source state if relevant
```

---

# 162. Tooltip Must Not Be Only Access Path

关键数值应可在：

```text
table / summary / accessible data view
```

中获取。

---

# 163. Chart Legend

支持键盘/屏幕阅读器语义。

---

# 164. Color Palette

Chart series palette需：

```text
color-blind-aware
contrast-tested
```

---

# 165. Signal Palette

不能只靠：

```text
red vs green
```

必须加：

```text
shape / icon / label
```

---

# 166. PnL Chart

正负区域：

必须有：

```text
zero baseline
text/legend
```

---

# 167. Equity Chart

显示：

```text
equity
cost-basis capital if relevant
```

不得混成一条未说明的“balance”。

---

# 168. Capital Utilization

必须：

```text
label percentage
formula tooltip/description
```

但不在前端重新计算 authoritative ratio。

---

# 169. Drawdown

如果显示：

必须说明：

```text
definition
reference peak
```

来自 backend metric。

---

# 170. Backtest Chart

必须标：

```text
BACKTEST
```

避免和 Live混淆。

---

# 171. Shadow Chart

必须标：

```text
SHADOW
```

---

# 172. Paper Chart

必须标：

```text
PAPER
```

---

# 173. Live Chart

必须标：

```text
LIVE
```

并显示环境。

---

# 174. Mode Is Not Color Only

---

# 175. Research Comparison

多个 Candidate：

Chart可以比较，

但不能用：

```text
winner colors
rank podium
```

暗示自动推广。

---

# 176. AI Output Visualization

AI-generated explanation：

必须标：

```text
AI-generated research text
```

如果正式 UI有相关能力。

---

# 177. AI Confidence Visualization

如果未来展示：

不能把 model confidence当：

```text
truth probability
```

除非正式 contract定义。

---

# 178. Dashboard Cards

每张 card至少：

```text
title
value/state
asOf where relevant
source/state affordance
```

---

# 179. Card Click

只用于：

```text
navigation
```

不能隐式执行 command。

---

# 180. No KPI Decorative Gauge By Default

避免：

```text
speedometer aesthetics
```

掩盖 exact value。

---

# 181. Gauges

仅当：

```text
bounded known scale
```

才允许。

---

# 182. Readiness Gauge Forbidden

不要：

```text
Readiness 82%
```

---

# 183. Integrity Gauge Forbidden

不要：

```text
Integrity 94%
```

---

# 184. Security Gauge Forbidden

不要：

```text
Security 90%
```

---

# 185. Tables vs Charts

精确操作/审计：

优先：

```text
table
```

趋势：

```text
chart
```

---

# 186. Chart Drilldown

必须可进入：

```text
authoritative table/detail
```

---

# 187. Data Export

Chart export图片：

可以是 presentation。

数据导出：

必须走正式 backend export。

---

# 188. No Chart CSV As Authority

如果 ECharts内存里是 downsampled数据：

不能导出成“完整事实CSV”。

---

# 189. Accessibility Target

QSP Operator Console V1目标：

```text
WCAG 2.2 AA design/development target
```

这表示开发目标，

不等于声明已经获得外部认证。

---

# 190. Keyboard Navigation

全部：

```text
navigation
buttons
links
menus
dialogs
drawers
tabs
tables actions
form controls
```

必须 keyboard accessible。

---

# 191. Logical Tab Order

必须符合视觉/语义顺序。

---

# 192. No Positive Tabindex

原则上禁止：

```text
tabindex > 0
```

---

# 193. Focus Visible

必须始终可见。

---

# 194. Route Change Focus

Route进入：

建议 focus：

```text
page heading
```

或保留合理上下文。

---

# 195. Dialog Close Focus

返回触发元素。

---

# 196. Dynamic Error Focus

关键提交失败：

focus：

```text
error summary / first invalid field
```

---

# 197. Skip Link

App Shell提供：

```text
Skip to main content
```

---

# 198. Landmarks

至少：

```text
header
nav
main
aside where appropriate
```

---

# 199. Page Heading

每页必须有唯一主 heading。

---

# 200. Heading Hierarchy

不能只靠字体大小。

---

# 201. Status Announcement

实时 critical state变化：

使用适当：

```text
aria-live
```

但避免高频 market event spam。

---

# 202. Live Region Policy

只用于：

```text
meaningful user-facing state
```

---

# 203. No Market Tick Screen Reader Spam

---

# 204. Contrast

Text/UI controls达到：

```text
AA contrast target
```

---

# 205. Large Text

按 WCAG定义处理。

---

# 206. Focus Indicator Contrast

必须可见。

---

# 207. Color Blindness

Signal/financial/severity：

必须有非颜色编码。

---

# 208. Motion

遵：

```text
prefers-reduced-motion
```

---

# 209. Critical Flashing

禁止：

```text
rapid flashing
```

---

# 210. Animation

只用于：

```text
orientation / transition
```

不能表达唯一状态。

---

# 211. Auto Refresh Motion

不得导致页面剧烈跳动。

---

# 212. Historical List Update

参考 14O：

提示：

```text
new records available
```

优于跳行。

---

# 213. Screen Reader Chart Alternative

每个重要 Chart需提供：

```text
summary
table alternative
```

至少其中之一。

---

# 214. Candlestick Accessibility

必须提供：

```text
selected candle OHLC table/detail
```

---

# 215. Tooltip Accessibility

Hover-only数据必须有 keyboard访问方式。

---

# 216. Touch

尽管 desktop-first，

可交互 target需有合理大小。

---

# 217. Responsive Policy

正式：

```text
DESKTOP_PRIMARY
```

---

# 218. Desktop

完整：

```text
monitoring
analysis
production governance
critical commands
```

---

# 219. Tablet / Narrow Window

保证：

```text
readability
navigation
read-only inspection where possible
```

---

# 220. Mobile

V1不承诺完整生产操作体验。

---

# 221. Mobile Critical Mutation

默认：

```text
not primary supported surface
```

具体页面可禁止。

---

# 222. Device Is Not Permission

禁止：

```text
mobile = unauthorized
```

只是 UX capability限制。

---

# 223. Breakpoints

集中 token定义。

禁止每页面任意：

```css
@media (max-width: 937px)
```

---

# 224. Layout Width

Operations页面允许：

```text
wide/full-width
```

避免强行 marketing-style窄 content。

---

# 225. Sidebar Collapse

不得丢失：

```text
accessible name
active route
workspace identity
```

---

# 226. Small Width Tables

优先：

```text
horizontal scroll
details drawer
stacked key/value
```

而不是静默隐藏关键列。

---

# 227. Dense Dashboard

必须保留：

```text
grouping
whitespace hierarchy
```

避免一屏全 badge。

---

# 228. Information Hierarchy

优先：

```text
Environment / Safety
Current State
Blockers
Primary Resource
Details
History
```

视 workspace而定。

---

# 229. Critical Banner Priority

全局优先级参考：

```text
Production Identity
Operational Restriction
Live / Guard
Critical Incident
Clock / Integrity / Readiness issue
```

但不可合成一个“总体健康分”。

---

# 230. Empty States

分类：

```text
NO_DATA
NO_MATCHING_FILTERS
NOT_CONFIGURED
NOT_APPLICABLE
```

---

# 231. Empty State Text

必须说明：

```text
为什么为空
用户是否需要动作
```

---

# 232. Empty State No Fake Success

例如：

```text
No incidents
```

可以 neutral/positive，

但不等于：

```text
system fully healthy
```

---

# 233. Loading

参考 14O。

---

# 234. Skeleton Layout

应近似最终结构，

减少 layout shift。

---

# 235. Stale Presentation

旧数据：

保持可读，

同时：

```text
banner
asOf
stale state
```

---

# 236. Unknown Presentation

不能使用：

```text
empty dash "-"
```

掩盖。

---

# 237. Null / Missing

区分：

```text
N/A
Unknown
Not Collected
Not Applicable
```

按 DTO semantics。

---

# 238. Formatting Registry

建议：

```text
unm/src/design-system/formatting/
├── decimal.ts
├── money.ts
├── quantity.ts
├── price.ts
├── percentage.ts
├── rate.ts
├── timestamp.ts
├── duration.ts
├── identifier.ts
└── index.ts
```

---

# 239. No Inline Formatting Proliferation

Workspace禁止大量：

```ts
value.toFixed(2)
new Date(...).toLocaleString()
```

---

# 240. Formatting Unit Tests

每 formatter必须：

```text
pure
deterministic
locale-aware where intended
```

---

# 241. Locale

Design system必须：

```text
i18n-ready
```

---

# 242. V1 Copy

不要求一次性完成多语言翻译。

---

# 243. No Business Logic In Translation Text

---

# 244. Translation Keys

共享 component使用稳定：

```text
message keys
```

---

# 245. Number Locale

千位分隔可以 locale-aware，

但：

```text
decimal meaning
asset
unit
```

必须不变。

---

# 246. Copy / Paste Values

复制金融值：

推荐复制：

```text
canonical plain numeric value
```

或提供：

```text
Copy exact
```

---

# 247. Copy Display vs Exact

对于 truncated / formatted：

可提供：

```text
Copy Exact
```

---

# 248. Design System Shared Components

至少实现/治理：

```text
QspStatusBadge
QspSeverityBadge
QspSignalBadge
QspEnvironmentBadge
QspModeBadge
QspTechnicalId
QspHash
QspMoney
QspQuantity
QspPrice
QspPercentage
QspTimestamp
QspDuration
QspMetric
QspKeyValueList
QspDataTable
QspEmptyState
QspLoadingState
QspStaleState
QspUnknownState
QspErrorState
QspSection
QspCriticalBanner
QspActionButton
QspDangerAction
QspRestrictiveAction
QspAccessibleChart
QspChartDataTable
```

---

# 249. `QspStatusBadge`

输入必须是：

```text
domain + canonical state
```

而不是：

```text
free-form color
```

---

# 250. `QspSeverityBadge`

输入：

```text
canonical severity
```

---

# 251. `QspSignalBadge`

只用于：

```text
GREEN / RED / NEUTRAL
```

---

# 252. `QspEnvironmentBadge`

只用于 canonical environment。

---

# 253. `QspModeBadge`

例如：

```text
LIVE
PAPER
BACKTEST
SHADOW
ACCEPTANCE
```

---

# 254. `QspMoney`

必须：

```text
decimal string + asset
```

---

# 255. `QspTimestamp`

必须：

```text
Instant string
```

---

# 256. `QspMetric`

用于：

```text
value
unit
state
asOf
```

---

# 257. `QspAccessibleChart`

统一：

```text
title
description
data source
asOf
chart
accessible alternative
```

---

# 258. Component Props

禁止允许业务页面传：

```text
raw unsafe HTML
arbitrary status color
```

---

# 259. Element Plus Wrappers

以下应优先封装：

```text
ElButton
ElTag
ElTable
ElDialog
ElDrawer
ElTooltip
ElAlert
ElForm
ElPagination where used
```

仅在需要 QSP semantic policy时。

---

# 260. No Wrapper For Everything

不做无价值一比一包装。

---

# 261. Wrapper Criteria

只有当需要：

```text
semantic constraint
accessibility correction
consistent formatting
security
behavior policy
```

才封装。

---

# 262. ECharts Theme

集中注册：

```text
qsp-light
qsp-dark
```

如果 dark mode实现。

---

# 263. ECharts Option Factory

推荐：

```text
buildTimeSeriesOptions()
buildKlineOptions()
buildPnlOptions()
```

避免每页面复制 option。

---

# 264. Chart Resize

统一：

```text
ResizeObserver
```

---

# 265. Chart Disposal

component unmount：

```text
dispose
```

---

# 266. No ECharts Memory Leak

---

# 267. Visual Regression

V1建立：

```text
controlled screenshot regression
```

用于 Design System关键状态。

---

# 268. Visual Regression Tooling

优先：

```text
Playwright screenshots
```

不新增外部 SaaS依赖。

---

# 269. Screenshot Determinism

必须固定：

```text
viewport
theme
locale
timezone presentation
font loading
data fixture
animation disabled
current time fixture
```

---

# 270. Screenshot Scope

至少：

```text
status badges
signal badges
environment header
tables
critical banners
dialogs
forms
Kline chart
PnL chart
stale/error/loading
dark/light if supported
```

---

# 271. Pixel Diff Is Not Accessibility Test

---

# 272. Visual PASS ≠ Functional PASS

---

# 273. Design System Governance

任何 shared semantic change：

必须评估：

```text
affected components
affected workspaces
accessibility
visual regression
business-semantic ambiguity
```

---

# 274. Token Change

例如：

```text
critical color
```

必须重新验证：

```text
contrast
Signal RED separation
negative PnL separation
destructive action separation
```

---

# 275. Status Registry Change

必须有：

```text
unit tests
snapshot/visual tests
```

---

# 276. No Workspace Fork

禁止：

```text
TradingStatusBadge.vue
ResearchStatusBadge.vue
OperationsStatusBadge.vue
```

各自重写相同语义。

---

# 277. Domain-Specific Components

可以：

```text
OrderStatusBadge
PositionStatusBadge
SignalBadge
```

但底层 semantic primitives统一。

---

# 278. Documentation Site

V1不要求独立 Storybook。

---

# 279. Component Catalog

可使用：

```text
internal dev route
```

或测试 fixtures。

---

# 280. Production Dev Route

不得默认暴露。

---

# 281. Storybook

未来可选，

不是 V1强依赖。

---

# 282. Design Token Type Safety

建议 TypeScript定义。

---

# 283. No Free-Form Status Tone

例如：

```ts
tone: string
```

应尽量使用 union。

---

# 284. Example

```ts
type SemanticTone =
  | 'NEUTRAL'
  | 'INFO'
  | 'SUCCESS'
  | 'WARNING'
  | 'CRITICAL'
  | 'STALE'
  | 'UNKNOWN';
```

---

# 285. Signal Is Separate

不要把：

```text
GREEN / RED
```

放进 `SemanticTone`。

---

# 286. Financial Tone Separate

例如：

```text
POSITIVE
NEGATIVE
ZERO
```

---

# 287. Environment Tone Separate

---

# 288. CSS Specificity

避免：

```text
!important
```

泛滥。

---

# 289. Scoped Styles

Workspace styles可 scoped，

shared tokens全局。

---

# 290. Deep Selector

对 Element Plus内部覆盖：

必须集中/最小化。

---

# 291. No DOM Fragile Styling

避免依赖第三方内部 class结构。

---

# 292. Accessibility Lint

建议启用 Vue accessibility相关 lint规则，

若当前依赖允许。

不为了本规格强行引入不成熟插件。

---

# 293. Automated A11y Tests

Playwright可结合当前可用 accessibility assertions。

若引入 axe-core：

必须作为正式依赖评审，

不是隐式加入。

---

# 294. Manual Accessibility Checklist

每个新 shared component至少检查：

```text
keyboard
focus
screen reader label
contrast
zoom
reduced motion
color independence
```

---

# 295. Zoom

至少在：

```text
200%
```

浏览器 zoom下不丢关键功能。

---

# 296. Text Reflow

关键页面不能因为放大而：

```text
clip blockers
clip dialog primary action
```

---

# 297. OS High Contrast

尽量保持：

```text
status text
border/focus
```

可辨识。

---

# 298. Print

V1非核心。

---

# 299. Browser Support

由后续 Browser Compatibility规格统一，

本规格仅要求不依赖：

```text
hover-only
mouse-only
color-only
```

---

# 300. Security Presentation

Secret / credential：

必须继续：

```text
metadata only
```

---

# 301. Redaction Component

统一：

```text
QspRedactedValue
```

若需要。

---

# 302. Redaction

必须显示：

```text
REDACTED
```

而不是空字符串。

---

# 303. Copy On Redacted

禁止。

---

# 304. Audit Presentation

Historical snapshot：

必须视觉区分：

```text
Historical Actor Snapshot
Current Principal
```

---

# 305. AI Presentation

AI-generated text：

应明确：

```text
AI-generated
```

且不与系统权威计算结果混排到无法区分。

---

# 306. Authoritative Metric

例如 Backtest Metric：

显示：

```text
Calculated by QSP evaluator
```

如 UI需要 source label。

---

# 307. AI Commentary

显示：

```text
Research commentary
```

不覆盖 metric。

---

# 308. Warning Language

视觉组件不得把：

```text
potential
candidate
hypothesis
```

改成：

```text
confirmed
```

---

# 309. Human Approval

Approval badge必须明确：

```text
APPROVED
```

及：

```text
actor/time
```

如果页面需要。

---

# 310. Approval ≠ Execution

视觉上不能只显示一个笼统：

```text
Done
```

---

# 311. Timeline Components

必须：

```text
timestamp
state/action
actor/source
result
```

按 domain需要。

---

# 312. Timeline Order

按：

```text
authoritative sequence/time
```

---

# 313. Same Timestamp

使用 sequence/id稳定排序。

---

# 314. Timeline Current Event

不得通过动画闪烁。

---

# 315. Timeline Failure

必须显式文字。

---

# 316. Timeline Historical Failure

不能因为最终成功而隐藏。

---

# 317. Comparison Views

例如：

```text
StrategyVersion A vs B
Config old vs new
Expected vs Observed
```

必须：

```text
side labels
units
revision/hash
```

---

# 318. Diff Colors

新增/删除/变化：

不能只用：

```text
green/red
```

需：

```text
+ / -
labels/icons
```

---

# 319. Numeric Delta

显示：

```text
old
new
delta
unit
```

---

# 320. No Relative Delta Without Base

---

# 321. Chart Annotations

事件标注：

必须有：

```text
legend
label
event type
```

---

# 322. Incident Annotation

不能和：

```text
trade SELL
```

使用相同 glyph。

---

# 323. Live / Paper / Backtest Visual Identity

至少：

```text
mode badge + environment
```

---

# 324. Production Live

必须最高辨识：

```text
PRODUCTION
LIVE state
Guard
Restriction
```

但不等于把整页染红。

---

# 325. Avoid Alarm Fatigue

只有真正：

```text
CRITICAL / blocking
```

使用最强 visual emphasis。

---

# 326. Warning Density

大量 warning时：

需要：

```text
grouping
summary
drilldown
```

不能全部闪烁。

---

# 327. Critical Count

显示 count，

但必须能展开具体 blockers。

---

# 328. Composite Health

不提供：

```text
Overall Health = Green
```

覆盖独立 critical dimensions。

---

# 329. Dashboard Summary

可提供：

```text
independent chips/cards
```

而不是单一状态分数。

---

# 330. Loading Charts

显示 chart skeleton，

但轴/旧数据策略参考14O。

---

# 331. Stale Charts

保留旧图：

```text
stale overlay
asOf
```

---

# 332. Error Charts

若旧数据存在：

```text
stale chart + error banner
```

---

# 333. No Fake Zero Line

数据失败不能画：

```text
0
```

代替。

---

# 334. Null Financial Value

显示：

```text
Unknown / N/A
```

按语义。

---

# 335. Unit Position

统一：

```text
value unit
```

---

# 336. Unit Abbreviation

必须一致：

```text
ms
s
min
h
%
bps
USDT
BTC
```

---

# 337. Internationalization

单位 technical abbreviation可保持。

---

# 338. Negative Zero

Formatter必须避免：

```text
-0.00
```

除非实际语义需要。

---

# 339. NaN / Infinity

不得渲染：

```text
NaN
Infinity
```

到 Operator UI。

转换为：

```text
Unknown / Invalid
```

并记录前端 telemetry。

---

# 340. Decimal Parse Failure

必须：

```text
INDETERMINATE / display error
```

不能变 0。

---

# 341. Time Parse Failure

同理。

---

# 342. Large Count

可以 compact display：

```text
1.2M
```

仅用于非关键统计。

---

# 343. Critical Count

优先 exact。

---

# 344. Tooltips

不能承载：

```text
required legal/security warning
```

---

# 345. Help Text

复杂语义如：

```text
UNKNOWN Order
INDETERMINATE Readiness
```

应提供 inline help / docs link。

---

# 346. Docs Links

必须内部安全 route / allowlisted external docs。

---

# 347. Visual Regression Fixtures

建议：

```text
unm/tests/visual/fixtures/
```

包含：

```text
all semantic statuses
long labels
large numbers
negative numbers
unknown states
stale states
critical banners
dark/light
narrow width
```

---

# 348. Design System Unit Tests

至少：

```text
token registry
status registry
formatter
component props
a11y attributes
```

---

# 349. Status Registry Exhaustiveness

TypeScript：

对于 canonical union：

```text
exhaustive mapping
```

---

# 350. Unknown Backend Enum

Frontend adapter：

不能 crash。

应：

```text
UNKNOWN_PRESENTATION
```

同时 telemetry。

---

# 351. New Enum Compatibility

向后兼容：

```text
safe unknown rendering
```

---

# 352. Backend Enum Unknown ≠ Business UNKNOWN

必须区分：

```text
unrecognized enum
```

与 canonical：

```text
UNKNOWN
```

---

# 353. Unrecognized Enum

展示：

```text
Unsupported state
```

并 telemetry。

---

# 354. Formatter Tests — Money

覆盖：

```text
0
positive
negative
high precision
large number
tiny quantity
different asset
```

---

# 355. Formatter Tests — Percentage

覆盖：

```text
0
0.01
negative
>100%
tiny rate
```

根据 contract。

---

# 356. Formatter Tests — Time

覆盖：

```text
UTC
local presentation
DST boundary
invalid input
relative time
```

---

# 357. DST

只影响 display，

不改变 canonical Instant。

---

# 358. Chart Tests — Missing Data

输入 gap：

必须：

```text
visible gap
```

---

# 359. Chart Tests — Open Candle

open candle：

视觉区别。

---

# 360. Chart Tests — Signal Overlay

Signal与execution glyph不同。

---

# 361. Chart Tests — Downsampling

metadata显示 sampling。

---

# 362. Chart Tests — Accessibility

重要 chart有：

```text
title
description
table/summary
```

---

# 363. Table Tests

覆盖：

```text
loading
empty
filtered empty
stale
error
horizontal scroll
keyboard row action
cursor pagination
```

---

# 364. Dialog Tests

覆盖：

```text
focus trap
Esc
return focus
critical action labels
```

---

# 365. Button Tests

覆盖：

```text
enabled
disabled-with-reason
read-only context
restrictive
destructive
```

---

# 366. Environment Tests

PRODUCTION：

即使关闭颜色：

仍能识别。

---

# 367. Signal Color-Blind Test

模拟无颜色：

仍能区分：

```text
GREEN / RED / NEUTRAL
```

---

# 368. PnL Color-Blind Test

仍能识别正/负/零。

---

# 369. Severity Color-Blind Test

仍能识别 Critical/Warning。

---

# 370. Contrast Tests

共享 tokens至少通过 automated contrast checks where feasible。

---

# 371. Visual Regression Tests

Playwright截图：

```text
stable
reviewable
```

---

# 372. No Pixel Test On Dynamic IDs

fixtures固定。

---

# 373. Accessibility E2E

至少：

```text
keyboard-only navigation
critical dialog
table actions
chart alternative
skip link
focus on route
```

---

# 374. Playwright Scenarios

至少：

```text
E2E-UI-DESIGN-STATUS-SEMANTICS-001
E2E-UI-DESIGN-SIGNAL-NOT-SUCCESS-001
E2E-UI-DESIGN-ENVIRONMENT-IDENTITY-001
E2E-UI-DESIGN-FINANCIAL-PRECISION-001
E2E-UI-DESIGN-TIME-PRESENTATION-001
E2E-UI-DESIGN-KLINE-GAP-001
E2E-UI-DESIGN-OPEN-CANDLE-001
E2E-UI-DESIGN-CHART-ACCESSIBILITY-001
E2E-UI-DESIGN-KEYBOARD-001
E2E-UI-DESIGN-FOCUS-001
E2E-UI-DESIGN-REDUCED-MOTION-001
E2E-UI-DESIGN-RESPONSIVE-001
E2E-UI-DESIGN-STALE-VISUAL-001
E2E-UI-DESIGN-UNKNOWN-STATE-001
E2E-UI-DESIGN-VISUAL-REGRESSION-001
```

---

# 375. E2E — Status Semantics

```text
Signal GREEN
Health SAFE
Command SUCCEEDED
Positive PnL
```

同时出现。

验证：

```text
four concepts remain visually/textually distinct
```

---

# 376. E2E — Signal Not Success

```text
Signal GREEN
```

不得使用唯一：

```text
Success checkmark
```

语义。

---

# 377. E2E — Environment Identity

禁用颜色/模拟高对比：

仍能识别：

```text
PRODUCTION
ACCEPTANCE
```

---

# 378. E2E — Financial Precision

backend返回：

```text
123456789.123456789
```

UI：

```text
no JS float corruption
```

且 Copy Exact一致。

---

# 379. E2E — Time Presentation

同一 Instant：

```text
UTC technical view
localized display
```

指向同一时刻。

---

# 380. E2E — Kline Gap

缺少一个15m candle：

Chart显示：

```text
gap
```

而不是连接成连续市场路径。

---

# 381. E2E — Open Candle

open candle：

```text
provisional visual
```

closed candle：

```text
formal historical visual
```

---

# 382. E2E — Chart Accessibility

keyboard/screen reader路径可读取：

```text
chart title
summary
selected point/candle values
```

---

# 383. E2E — Keyboard

不用鼠标完成：

```text
navigate sidebar
open detail
filter table
open/close safe dialog
```

---

# 384. E2E — Focus

Route和Dialog：

focus正确迁移/返回。

---

# 385. E2E — Reduced Motion

`prefers-reduced-motion`：

关键信息仍完整。

---

# 386. E2E — Responsive

窄屏：

```text
status/environment/risk
```

不静默消失。

---

# 387. E2E — Stale

Realtime/API断开：

旧数据：

```text
still visible
+ stale marker
+ asOf
```

---

# 388. E2E — Unknown

`UNKNOWN`：

不显示为：

```text
success
empty
zero
```

---

# 389. E2E — Visual Regression

关键 semantic fixtures截图对比。

---

# 390. Traceability Requirements

13C 至少新增：

```text
QSP-14P-REQ-001 business status, severity, signal, financial sign and environment identity must remain visually and semantically distinct
QSP-14P-REQ-002 critical business state must not rely on color alone and must include textual/non-color encoding
QSP-14P-REQ-003 Signal GREEN/RED must remain distinct from generic success/error presentation
QSP-14P-REQ-004 production environment identity must remain recognizable without color and must not be represented by theme alone
QSP-14P-REQ-005 financial values must be rendered from authoritative decimal strings without JS floating-point recalculation of business truth
QSP-14P-REQ-006 formatting and rounding must remain presentation-only and must not mutate authoritative values
QSP-14P-REQ-007 UTC Instant must remain canonical and local/relative time must remain presentation-only
QSP-14P-REQ-008 charts must remain presentation artifacts and must not become authoritative decision/calculation sources
QSP-14P-REQ-009 missing market data must remain visibly gapped and must not be silently interpolated
QSP-14P-REQ-010 open/provisional candles must remain visually distinct from closed candles used by formal strategy evaluation
QSP-14P-REQ-011 presentation downsampling must not alter decision data and must be disclosed when materially relevant
QSP-14P-REQ-012 all critical interactive controls must remain keyboard-accessible with visible focus and appropriate accessible names
QSP-14P-REQ-013 important charts must expose accessible textual/table alternatives rather than tooltip-only information
QSP-14P-REQ-014 responsive layouts must not silently remove critical status/environment/risk information
QSP-14P-REQ-015 UNKNOWN/STALE/INDETERMINATE must never be rendered as successful/healthy states
QSP-14P-REQ-016 shared design semantics must be centralized and workspace code must not create arbitrary competing color/status vocabularies
QSP-14P-REQ-017 visual regression must remain distinct from functional/accessibility correctness
QSP-14P-REQ-018 reduced-motion and color-independent presentation must preserve full operational meaning
QSP-14P-REQ-019 unrecognized backend enum values must fail into safe unsupported-state presentation rather than crashing or mapping to success
QSP-14P-REQ-020 design-system components must not contain or duplicate backend business authority
```

Q0 建议：

```text
REQ-001
REQ-002
REQ-003
REQ-004
REQ-005
REQ-006
REQ-007
REQ-008
REQ-009
REQ-010
REQ-011
REQ-012
REQ-013
REQ-014
REQ-015
REQ-016
REQ-018
REQ-019
REQ-020
```

Q1：

```text
REQ-017
```

---

# 391. Required Documentation

Codex必须生成：

```text
docs/frontend/DESIGN-SYSTEM.md
docs/frontend/VISUAL-SEMANTICS.md
docs/frontend/ACCESSIBILITY-GUIDE.md
docs/frontend/FINANCIAL-FORMATTING.md
docs/frontend/TIME-PRESENTATION.md
docs/frontend/CHART-VISUALIZATION-GOVERNANCE.md
docs/frontend/RESPONSIVE-DENSITY-GOVERNANCE.md
docs/frontend/VISUAL-REGRESSION-TESTING.md
```

---

# 392. `DESIGN-SYSTEM.md`

至少：

```text
tokens
semantic layers
shared components
Element Plus wrapper policy
theme
component governance
```

---

# 393. `VISUAL-SEMANTICS.md`

至少：

```text
status
severity
signal
financial
environment
unknown
stale
restrictive/destructive
```

---

# 394. `ACCESSIBILITY-GUIDE.md`

至少：

```text
WCAG target
keyboard
focus
screen reader
contrast
color independence
reduced motion
charts
forms
tables
```

---

# 395. `FINANCIAL-FORMATTING.md`

至少：

```text
decimal strings
money
price
quantity
fees
PnL
percent
rounding
copy exact
```

---

# 396. `TIME-PRESENTATION.md`

至少：

```text
UTC Instant
local presentation
relative time
duration
market candle time
audit time
```

---

# 397. `CHART-VISUALIZATION-GOVERNANCE.md`

至少：

```text
ECharts
source contract
missing data
open/closed candle
signals
orders/fills
downsampling
tooltips
accessible alternative
```

---

# 398. `RESPONSIVE-DENSITY-GOVERNANCE.md`

至少：

```text
desktop primary
density
breakpoints
tables
critical columns
mobile limitations
```

---

# 399. `VISUAL-REGRESSION-TESTING.md`

至少：

```text
fixtures
viewport
theme
animations
timezone
screenshots
review
limitations
```

---

# 400. Implementation Tasks

## Task 1 — Token System

建立 primitive / semantic / component tokens。

## Task 2 — Environment Semantics

PRODUCTION / ACCEPTANCE 等。

## Task 3 — Status Registry

系统状态统一映射。

## Task 4 — Signal Registry

GREEN / RED / NEUTRAL与success/error解耦。

## Task 5 — Financial Semantics

positive / negative / zero。

## Task 6 — Typography / Density

高密度可读性。

## Task 7 — Core Shared Components

第 248 节组件。

## Task 8 — Element Plus Semantic Wrappers

只封装必要组件。

## Task 9 — Financial Formatting

decimal/money/price/quantity/percent。

## Task 10 — Time Formatting

UTC/local/relative/duration。

## Task 11 — Technical ID / Hash

abbreviation + exact copy。

## Task 12 — Table Governance

cursor/loading/stale/accessibility。

## Task 13 — Form / Dialog Governance

validation/focus/critical actions。

## Task 14 — Chart Theme

ECharts centralized theme。

## Task 15 — Kline Visualization

gaps/open-closed/signals。

## Task 16 — Trading Overlay

decision/intent/order/fill distinction。

## Task 17 — Research Visualization

BACKTEST/SHADOW/PAPER/LIVE labeling。

## Task 18 — Downsampling Policy

presentation-only metadata。

## Task 19 — Chart Accessibility

summary/table alternative。

## Task 20 — Responsive Policy

desktop primary / narrow fallback。

## Task 21 — Accessibility Baseline

keyboard/focus/contrast/motion。

## Task 22 — Unknown Enum Safety

unsupported-state adapters。

## Task 23 — Visual Regression

Playwright deterministic screenshots。

## Task 24 — Design System Unit Tests

tokens/formatters/components。

## Task 25 — E2E

第 374 节 scenarios。

## Task 26 — Traceability

注册 14P requirements。

## Task 27 — Documentation

生成第 391 节文件。

---

# 401. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Design Tokens:
- primitive:
- semantic:
- component:
- CSS variables:
- light:
- dark:
- environment:

Typography:
- roles:
- numeric/tabular:
- monospace:
- truncation:

Density:
- compact:
- comfortable:
- critical info preserved:

Visual Semantics:
- status:
- severity:
- signal:
- financial:
- environment:
- unknown:
- stale:
- restrictive:
- destructive:

Shared Components:
- QspStatusBadge:
- QspSeverityBadge:
- QspSignalBadge:
- QspEnvironmentBadge:
- QspModeBadge:
- QspTechnicalId:
- QspHash:
- QspMoney:
- QspQuantity:
- QspPrice:
- QspPercentage:
- QspTimestamp:
- QspDuration:
- QspMetric:
- QspDataTable:
- QspCriticalBanner:
- QspAccessibleChart:
- QspChartDataTable:

Financial Formatting:
- decimal strings:
- money:
- quantity:
- price:
- fees:
- PnL:
- percentage:
- rounding:
- copy exact:
- NaN/Infinity handling:

Time:
- UTC canonical:
- local presentation:
- relative:
- duration:
- candle time:
- audit time:
- DST:

Tables:
- cursor:
- filtering:
- sorting:
- stale/error:
- critical columns:
- keyboard:

Forms:
- labels:
- validation:
- errors:
- read-only:
- focus:

Dialogs:
- focus trap:
- return focus:
- critical context:
- action semantics:

Visualization:
- theme:
- time series:
- Kline:
- gap:
- open candle:
- volume:
- signals:
- orders/fills:
- PnL:
- downsampling:
- tooltip:
- legends:
- accessible alternative:

Modes:
- LIVE:
- PAPER:
- BACKTEST:
- SHADOW:
- ACCEPTANCE:

Responsive:
- desktop primary:
- breakpoints:
- narrow layout:
- mobile limitations:
- no silent critical-column hiding:

Accessibility:
- WCAG target:
- keyboard:
- focus:
- landmarks:
- headings:
- aria-live:
- contrast:
- color independence:
- reduced motion:
- zoom:
- chart accessibility:

Security:
- redaction:
- no raw HTML:
- no secret copy:
- no secret visualization:

Visual Regression:
- fixtures:
- deterministic viewport:
- theme:
- time:
- screenshots:
- review:

Traceability:
- QSP-14P requirements:
- E2E scenarios:

Documentation:
- DESIGN-SYSTEM.md
- VISUAL-SEMANTICS.md
- ACCESSIBILITY-GUIDE.md
- FINANCIAL-FORMATTING.md
- TIME-PRESENTATION.md
- CHART-VISUALIZATION-GOVERNANCE.md
- RESPONSIVE-DENSITY-GOVERNANCE.md
- VISUAL-REGRESSION-TESTING.md

Tests:
- token:
- formatter:
- component:
- table:
- form:
- chart:
- accessibility:
- visual:
- Playwright:

Verification:
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- visual regression
- accessibility checks
- traceability validation

Changed files:
- ...

Deferred:
- custom UI framework
- custom chart engine
- native mobile app
- drag-and-drop dashboard builder
- Storybook as mandatory dependency
- external visual-regression SaaS
- full WCAG certification
- user-custom CSS

TODO:
- ...

Blockers:
- ...
```

---

# 402. Acceptance Criteria

必须满足：

1. Visual style ≠ business semantics。
2. Color ≠ state。
3. Signal GREEN ≠ success。
4. Signal RED ≠ error。
5. positive PnL ≠ health。
6. negative PnL ≠ incident。
7. Incident CRITICAL ≠ Signal RED。
8. Health SAFE ≠ Live enabled。
9. chart ≠ source of truth。
10. interpolation ≠ observation。
11. downsampling ≠ decision input。
12. formatting ≠ calculation。
13. rounded display ≠ rounded authority。
14. local time ≠ canonical time。
15. responsive hiding ≠ permission hiding。
16. disabled ≠ unauthorized。
17. tooltip ≠ accessible label。
18. theme ≠ environment authority。
19. token-driven semantics完成。
20. textual critical states完成。
21. non-color encoding完成。
22. meaningful icon labels完成。
23. no duplicated business rules in components。
24. no frontend authoritative PnL calculation。
25. no readiness inference from green badges。
26. no precision silent truncation。
27. no market-gap interpolation。
28. no browser timezone authority。
29. exact IDs/hashes preserved。
30. keyboard access完成。
31. visible focus完成。
32. reduced motion完成。
33. production identity non-color完成。
34. Signal/success separation完成。
35. destructive/negative-PnL separation完成。
36. Element Plus semantic wrapper policy完成。
37. ECharts presentation-only完成。
38. design token directories完成。
39. CSS variables完成。
40. no raw workspace colors policy完成。
41. primitive/semantic/component layers完成。
42. light/dark semantics完成 if theme supported。
43. environment tokens完成。
44. typography roles完成。
45. tabular numerals完成。
46. technical monospace完成。
47. safe truncation完成。
48. spacing/density完成。
49. density不隐藏信息。
50. z-index centralized完成。
51. icon registry完成。
52. status registry完成。
53. domain status split完成。
54. Signal badge完成。
55. severity/status separation完成。
56. risk/readiness/unknown/stale semantics完成。
57. button action types完成。
58. restrictive/destructive separation完成。
59. no icon-only critical mutation。
60. form accessibility完成。
61. read-only field完成。
62. string decimal input完成。
63. dialog focus trap完成。
64. table server-side/cursor完成。
65. no critical column silent hide。
66. technical IDs/hashes完成。
67. financial formatter完成。
68. no JS float authority。
69. asset labels完成。
70. price/tick distinction完成。
71. fee asset完成。
72. PnL realized/unrealized distinction完成。
73. positive/negative/zero完成。
74. percent contract完成。
75. display-only rounding完成。
76. full precision affordance完成。
77. time formatter完成。
78. UTC canonical完成。
79. audit time完成。
80. relative time auxiliary完成。
81. duration separate完成。
82. timezone presentation-only完成。
83. ECharts adapter完成。
84. no hidden chart transformation。
85. smooth=false default完成。
86. market gaps visible完成。
87. closed/open candle distinction完成。
88. Kline data contract完成。
89. Signal/Edge/Execution overlay distinction完成。
90. indicator warmup ≠ zero完成。
91. failed indicator ≠ zero完成。
92. downsampling disclosure完成。
93. chart range/interval完成。
94. accessible tooltip alternative完成。
95. color-blind chart palette完成。
96. PnL zero baseline完成。
97. equity semantics完成。
98. no readiness/integrity/security gauge score。
99. table vs chart policy完成。
100. chart drilldown完成。
101. no downsampled CSV authority。
102. WCAG 2.2 AA target完成。
103. keyboard navigation完成。
104. logical tab order完成。
105. no positive tabindex完成。
106. route focus完成。
107. dialog focus return完成。
108. skip link完成。
109. landmarks/headings完成。
110. aria-live policy完成。
111. no market-tick SR spam。
112. contrast完成。
113. color blindness支持完成。
114. prefers-reduced-motion完成。
115. no flashing完成。
116. chart alternative完成。
117. candlestick accessible detail完成。
118. desktop-primary policy完成。
119. device ≠ permission完成。
120. breakpoints centralized完成。
121. wide operational layout完成。
122. narrow-table fallback完成。
123. critical banner priority完成。
124. no overall health score。
125. empty-state categories完成。
126. stale visual完成。
127. unknown/non-applicable distinction完成。
128. formatting registry完成。
129. no inline formatting proliferation。
130. i18n-ready完成。
131. no business logic in translations。
132. exact-copy semantics完成。
133. all shared components完成。
134. component props safe完成。
135. Element Plus wrapper criteria完成。
136. no wrapper-for-everything完成。
137. ECharts theme/factories完成。
138. resize/dispose完成。
139. no ECharts memory leak。
140. visual regression完成。
141. screenshot determinism完成。
142. visual pass ≠ functional pass明确。
143. token-change impact governance完成。
144. no workspace semantic fork。
145. domain-specific semantic components完成。
146. no mandatory Storybook依赖。
147. typed tokens完成。
148. separate signal/financial/environment tones完成。
149. CSS specificity policy完成。
150. no fragile deep style完成。
151. accessibility checklist完成。
152. 200% zoom完成。
153. high-contrast survivability完成。
154. redaction semantics完成。
155. AI-generated content distinction完成。
156. authoritative metric vs AI commentary distinction完成。
157. approval ≠ execution visual完成。
158. timeline failure/history完成。
159. comparison/diff non-color encoding完成。
160. annotations distinct完成。
161. Live/Paper/Backtest/Shadow labels完成。
162. no alarm fatigue policy完成。
163. stale chart retained完成。
164. no fake zero line完成。
165. NaN/Infinity safe处理完成。
166. parse failure ≠ zero完成。
167. unit consistency完成。
168. status registry exhaustive完成。
169. unknown backend enum safe fallback完成。
170. money formatter tests完成。
171. percentage tests完成。
172. UTC/DST tests完成。
173. chart gap tests完成。
174. open candle tests完成。
175. overlay tests完成。
176. downsampling tests完成。
177. chart a11y tests完成。
178. table tests完成。
179. dialog tests完成。
180. button tests完成。
181. environment non-color test完成。
182. Signal color-blind test完成。
183. PnL color-blind test完成。
184. severity color-blind test完成。
185. contrast tests完成。
186. Playwright visual regression完成。
187. keyboard E2E完成。
188. focus E2E完成。
189. reduced-motion E2E完成。
190. responsive E2E完成。
191. stale/unknown E2E完成。
192. traceability登记完成。
193. docs生成完成。
194. frontend lint通过。
195. frontend typecheck通过。
196. frontend unit tests通过。
197. frontend build通过。
198. Playwright通过。
199. visual regression通过。
200. accessibility checks通过。
201. traceability validation通过。

---

# 403. Final Constraint

QSP Design System 必须始终遵循：

```text
Authoritative Business State
→ Typed Presentation Adapter
→ Semantic Token
→ Accessible Component
→ Operator View
```

绝不：

```text
color
→ business meaning
```

Signal 必须：

```text
GREEN / RED / NEUTRAL
→ signal-specific label + shape + color
```

绝不：

```text
GREEN
→ generic Success
```

Financial Presentation 必须：

```text
Backend Decimal String
→ Presentation Formatter
→ Display Value + Asset / Unit
```

绝不：

```text
Backend Decimal
→ JS Number
→ Recalculate Business Truth
```

Time 必须：

```text
UTC Instant
→ presentation timezone / relative display
```

绝不：

```text
browser local time
→ canonical timestamp
```

Chart 必须：

```text
Authoritative Series
→ explicit visualization transformation
→ accessible visual
```

绝不：

```text
missing point
→ silent interpolation
```

绝不：

```text
downsampled rendering series
→ Strategy decision input
```

Market Kline 必须：

```text
Closed Candle
≠ Open / Provisional Candle
```

且：

```text
Signal
≠ Edge
≠ Intent
≠ Order
≠ Fill
```

图表必须保留这种区别。

Accessibility 必须：

```text
text
+ icon/shape
+ color
+ keyboard
+ focus
+ screen-reader semantics
```

共同表达关键状态。

Responsive 必须：

```text
reflow
→ preserve critical meaning
```

绝不：

```text
small viewport
→ silently hide safety state
```

Visual Regression 必须：

```text
detect visual change
```

但：

```text
Visual PASS
≠ Accessibility PASS
≠ Functional PASS
≠ Business Correctness
```

必须始终成立：

```text
DesignToken
= centralized visual primitive/semantic definition

StatusPresentation
= safe mapping from canonical state to accessible presentation

SignalPresentation
= signal-specific semantics, never generic success/error

FinancialFormatter
= presentation-only decimal renderer

TimeFormatter
= UTC-based presentation adapter

QspAccessibleChart
= chart plus semantic/accessibility contract

ResponsivePolicy
= layout adaptation without information-authority loss

VisualRegression
= controlled rendering regression evidence

Frontend Design System
= shared operational presentation language, never a business-rule engine
```

只有当 QSP 能明确回答：

```text
Signal GREEN为什么不是“操作成功”的绿色？
Negative PnL为什么不能和Critical Incident使用完全相同的语义？
PRODUCTION为什么即使关闭颜色也能一眼识别？
为什么123456789.123456789不能先转成JS Number再格式化？
为什么UTC仍然是canonical，而Local Time只能是展示层？
为什么缺失15m Kline必须显示gap，而不能为了图好看连接起来？
为什么Open Candle必须和Closed Candle有明确差异？
为什么BUY_TRIGGER、Order和Fill不能在Chart上用同一种marker？
为什么Chart downsampling只能影响渲染，不能影响Strategy Runtime？
为什么所有Critical状态必须同时有文字和非颜色编码？
为什么窄屏不能静默隐藏Risk、Environment或Order Status？
为什么Visual Regression通过仍然不等于Accessibility或业务正确性通过？
```

QSP 才真正拥有一套适用于高风险量化交易运营场景的前端视觉语言，而不是一组各页面自行定义颜色、图表和格式的普通后台组件。
