# QSP-15B Codex Task Batching 与 Implementation Execution Protocol v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Implementation Execution Specification  
> **Version**: v1.0  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Primary Goal**: 将 QSP-15A 的 Milestone / Work Unit 进一步约束为 Codex 可稳定执行、可验证、可审查、可恢复的 Task Batch 协议  
> **Source Of Truth**: QSP 正式 Markdown 规格  
> **Primary Prerequisite**: `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`  
> **Important**: 本文不重新定义任何业务语义。任何领域行为仍以 QSP-00 ～ QSP-14Q 对应正式规格为准。

---

# 1. Objective

QSP 已经有：

```text
Formal Specifications
→ Milestones
→ Work Units
```

但如果直接把一个 Work Unit 或整个 Milestone 交给 Codex，仍然会出现典型问题：

```text
一次修改太多文件
上下文过长
同时跨多个模块
边做边改变设计
测试只跑局部
Migration 和代码不同步
API 变更忘了前端
实现完成但 PROJECT_STATUS 未更新
失败后重新生成整套代码
重试时丢失上一次有效修改
多个任务同时修改同一 Aggregate
```

因此，本规格引入正式的：

```text
Execution Batch
```

作为 Codex 实际执行的最小编排单元。

正式执行链固定为：

```text
Milestone
→ Work Unit
→ Execution Batch
→ Task Packet
→ Preflight
→ Implement
→ Local Verification
→ Scope Verification
→ Evidence Capture
→ Review Summary
→ Status Update
```

核心原则：

> **Codex 一次只解决一个足够小、边界明确、可验证的工程问题。Batch 的完成标准不是“代码写出来了”，而是“规格、实现、测试、Migration、文档、验证证据和项目状态一致”。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Milestone
≠ Work Unit

Work Unit
≠ Execution Batch

Execution Batch
≠ Chat Turn

Task Packet
≠ Entire Specification Set

Large Prompt
≠ Better Context

More Files Changed
≠ More Progress

Code Compiles
≠ Tests Pass

Tests Pass
≠ Requirement Satisfied

Requirement Satisfied
≠ Milestone Accepted

Local Test PASS
≠ Scope Verification PASS

Scope Verification PASS
≠ Full Milestone PASS

Implementation Complete
≠ Review Complete

READY_FOR_REVIEW
≠ ACCEPTED

Patch Applied
≠ Correct Patch

Generated Code
≠ Handwritten Source

Migration Created
≠ Migration Valid

Schema Changed
≠ jOOQ Updated

Backend API Changed
≠ Frontend Compatible

Frontend Compiles
≠ Backend Contract Compatible

Retrying Codex
≠ Resolving Root Cause

Retrying Codex
≠ Resolving Spec Conflict

Task Failure
≠ Repository Corruption

Partial Implementation
≠ Batch Complete

Deferred
≠ Done

Skipped Test
≠ PASS

Flaky Retry
≠ Fixed Test

Known Limitation
≠ Hidden Defect

Context Window
≠ Source Of Truth

Summary
≠ Formal Spec

PROJECT_STATUS
≠ Formal Spec

Completion Report
≠ Acceptance Evidence
```

---

# 3. Core Execution Invariants

每个 Codex Batch 必须永久遵循：

```text
one batch
must have one primary goal

one batch
must have bounded scope

one batch
must identify exact relevant specs

one batch
must identify exact upstream dependencies

one batch
must identify forbidden shortcuts

one batch
must define expected changed areas before implementation

one batch
must include tests in the same batch

one batch
must include migration/schema regeneration when applicable

one batch
must run verification before reporting completion

one batch
must list remaining limitations

one batch
must not silently expand scope

one batch
must not change formal requirements

one batch
must stop on unresolved spec conflict

one batch
must preserve existing valid work

one batch
must not fix unrelated failures by default

one batch
must not weaken tests to achieve green

one batch
must not delete failing tests without requirement review

one batch
must not introduce production credentials

one batch
must not enable Live trading

one batch
must not perform destructive repository cleanup without explicit need

one batch
must update implementation tracking when completed
```

---

# 4. Execution Hierarchy

正式层级：

```text
Project
└── Milestone
    └── Work Unit
        └── Execution Batch
            ├── Task Packet
            ├── Code Changes
            ├── Tests
            ├── Verification
            ├── Evidence
            └── Completion Report
```

---

# 5. Milestone

由 QSP-15A 定义。

例如：

```text
M2 — Market Data Foundation
```

---

# 6. Work Unit

由 15A 建议并在实施阶段正式登记。

例如：

```text
M2-W02 Market Persistence
```

---

# 7. Execution Batch

一个 Work Unit 可以包含：

```text
1..N Execution Batches
```

但默认优先：

```text
1 Work Unit
→ 1–3 Batches
```

而不是：

```text
1 Batch
→ many Work Units
```

---

# 8. Execution Batch ID

建议格式：

```text
M2-W02-B01
M2-W02-B02
M4-W07-B01
```

必须稳定。

---

# 9. Batch Primary Goal

一个 Batch 必须只有一个主要目标。

合法例子：

```text
Create Market Kline persistence schema and repository
```

不推荐：

```text
Implement market persistence, indicators, paper execution and dashboard
```

---

# 10. Batch Scope Size

建议单 Batch：

```text
5–20 directly relevant source/test files
```

属于常规区间。

不是硬限制。

如果一个 Batch 预计修改：

```text
> 30 source/test files
```

必须优先考虑进一步拆分。

---

# 11. File Count Is Not Quality Metric

少量跨层 vertical slice 可以比大量 horizontal scaffolding 更好。

---

# 12. Batch Cognitive Boundary

一个 Batch 推荐只包含一种主复杂度：

```text
Domain
Persistence
Gateway
API
Frontend
Migration
Acceptance
```

可以跨层，但只能围绕一个业务 slice。

---

# 13. Good Vertical Batch

例如：

```text
Kline persistence

Domain mapping
→ Flyway table
→ jOOQ
→ Repository
→ PostgreSQL integration test
```

属于合理单 Batch。

---

# 14. Bad Mixed Batch

例如：

```text
Kline persistence
+ RSI indicator
+ Binance order submission
+ Risk page UI
```

必须拆开。

---

# 15. Batch Scope Expansion Rule

如果实施中发现需要新增工作：

先判断：

```text
required to satisfy current requirement?
```

如果是：

可以纳入。

如果不是：

记录：

```text
Deferred Follow-Up
```

不能静默扩张。

---

# 16. Batch Entry Conditions

任何 Batch 开始前必须确认：

```text
parent Milestone exists
parent Work Unit exists
required upstream Milestone accepted or explicitly available
relevant formal specs available
repository builds at known baseline
working tree state understood
required test infrastructure available
```

---

# 17. Dirty Working Tree

如果开始时存在未提交修改：

Codex 必须先：

```text
inspect
classify
preserve
```

不能自动：

```text
git reset --hard
git clean -fd
```

---

# 18. Existing User Changes

必须视为：

```text
protected
```

除非明确属于当前任务且用户要求修改。

---

# 19. No Destructive Git Cleanup

默认禁止：

```text
git reset --hard
git checkout -- .
git clean -fdx
```

---

# 20. Task Packet

每个 Execution Batch 必须有明确 Task Packet。

最小结构：

```text
Batch ID
Milestone
Work Unit
Goal
Relevant Specs
Relevant Requirements
Hard Dependencies
Current Repository State
Scope
Non-Goals
Expected Files / Areas
Domain Invariants
Forbidden Shortcuts
Required Tests
Verification Commands
Completion Criteria
```

---

# 21. Task Packet Is Bounded Context

不得把：

```text
all QSP specs
```

全部复制进每个 Task Packet。

---

# 22. Relevant Spec Selection

优先顺序：

```text
1. Direct domain spec
2. Direct upstream contract spec
3. Cross-cutting specs actually relevant
4. QSP-15A / 15B execution rules
```

---

# 23. Example — Market Persistence Context

对于：

```text
M2-W02
```

推荐提供：

```text
QSP-03A
QSP-03D
QSP-12M relevant time requirements
QSP-12K relevant testing rules
QSP-15A milestone context
QSP-15B execution protocol
```

无需加载：

```text
AI
Go-Live UI
Research Evolution
```

---

# 24. Context Compression

允许给 Codex 提供：

```text
short architectural summary
```

但 Summary 只能帮助导航。

发生语义冲突时：

```text
Formal Spec
wins
```

---

# 25. Formal Requirement References

Task Packet 应尽量引用：

```text
QSP-xx-REQ-xxx
```

如果当前正式 spec 已登记 Requirement IDs。

---

# 26. Requirement Scope

每 Batch 应明确：

```text
Requirements Fully Addressed
Requirements Partially Addressed
Requirements Not In Scope
```

---

# 27. No False Full Coverage

如果只完成部分：

必须写：

```text
PARTIAL
```

---

# 28. Preflight

实施前必须执行最小 preflight。

至少：

```text
inspect relevant files
inspect build configuration
inspect existing migrations
inspect existing tests
inspect package/module boundaries
```

---

# 29. Do Not Code Before Inspecting Existing Implementation

Codex 不得默认：

```text
class does not exist
table does not exist
API does not exist
```

必须先检查。

---

# 30. Duplicate Implementation Guard

发现已有类似实现：

必须判断：

```text
reuse
extend
replace
or conflict
```

不能创建第二套平行 authority。

---

# 31. Existing Contract Preservation

除非本 Batch 明确要求 breaking change：

必须尽量保持：

```text
public API
event contract
database compatibility
```

---

# 32. Breaking Change

如果不可避免：

必须停下确认是否：

```text
formal spec requires
```

并执行：

```text
impact analysis
```

---

# 33. Implementation Order Inside Batch

推荐：

```text
1. domain/value objects
2. application contract
3. persistence / adapter
4. API/event integration
5. tests
6. docs/status
```

具体可按任务调整。

---

# 34. Test-First / Test-Alongside

不要求形式化 TDD，

但核心 invariant 应：

```text
test added before or together with implementation
```

---

# 35. No Test-Later Debt

禁止：

```text
implementation complete
tests deferred
```

用于 Q0/P0 capability。

---

# 36. Minimal Patch Principle

每个 Batch：

```text
change only what is necessary
```

---

# 37. No Opportunistic Refactor

发现邻近代码“不够漂亮”：

除非阻碍当前任务，

否则：

```text
do not refactor
```

记录 follow-up。

---

# 38. Required Refactor

如果当前需求无法安全实现而必须重构：

允许纳入，但必须在 Completion Report 中说明：

```text
why required
what changed
compatibility impact
```

---

# 39. Generated Code Rule

以下通常属于 generated：

```text
jOOQ generated classes
frontend generated API client if adopted
OpenAPI generated artifacts if adopted
```

不得手工修改 generated output 作为最终方案。

---

# 40. Generated Source Change

应通过：

```text
source schema / generator input
→ regenerate
```

---

# 41. Flyway Batch Rule

涉及 schema：

Batch 必须包含：

```text
new migration
migration test
jOOQ regeneration
repository adaptation
```

除非专门拆成连续的 schema Batch + consumer Batch，并且中间 repository 可编译。

---

# 42. No Migration Rewrite

已经进入共享主线的 Migration：

默认：

```text
immutable
```

修复使用：

```text
new forward migration
```

---

# 43. Fresh Development Exception

只有在 migration 尚未共享/发布且项目政策明确允许时，才可调整。

不得由 Codex 自行假设。

---

# 44. Migration Verification

至少：

```text
empty DB migrate
existing supported schema migrate
Flyway validate
jOOQ generation
```

按阶段适用。

---

# 45. Database Transaction Review

涉及 application service：

必须检查：

```text
transaction start/end
locking
isolation assumptions
external I/O
```

---

# 46. No Network In Transaction

继续严格禁止。

---

# 47. Concurrency Review Trigger

以下一出现即必须加入 concurrency consideration：

```text
capital reservation
position transition
order recovery
promotion
config activation
Live control
job leasing
approval
```

---

# 48. Idempotency Review Trigger

以下一出现即必须加入 idempotency：

```text
external event
mutation API
job execution
Fill
Kline upsert
exchange callback
command retry
```

---

# 49. Time Review Trigger

以下一出现必须确认：

```text
QspClock
Instant
UTC
monotonic duration if needed
```

---

# 50. Financial Review Trigger

出现：

```text
money
quantity
fee
price
PnL
capital
```

必须确认：

```text
BigDecimal
scale/rounding policy
asset identity
```

---

# 51. External Side Effect Review Trigger

出现：

```text
Exchange
Secret provider
Deployment system
Backup
External AI tool
```

必须确认：

```text
persist-before-side-effect
timeout
unknown outcome
retry class
reconciliation
audit
```

---

# 52. Frontend Command Review Trigger

出现 mutation UI：

必须确认：

```text
permission
capability
expectedRevision
Idempotency-Key
unknown outcome
conflict
authoritative refresh
durable result
```

---

# 53. Batch Verification Levels

每 Batch 至少存在：

```text
L1 Targeted Verification
L2 Scope Verification
```

必要时：

```text
L3 Milestone Regression
```

---

# 54. L1 — Targeted Verification

只验证当前修改最相关范围。

例如：

```text
specific JUnit class
specific Maven module test
specific Vitest file
specific Playwright scenario
```

---

# 55. L2 — Scope Verification

验证当前 Work Unit 所属模块/功能范围。

例如：

```text
mvn test
```

或：

```text
frontend unit tests + build
```

按项目布局。

---

# 56. L3 — Milestone Regression

在以下场景必须运行：

```text
Work Unit final batch
shared infrastructure changed
public API changed
migration changed
financial core changed
runtime core changed
Live safety changed
```

---

# 57. Full Repository Verification

不要求每个小 Batch 都跑所有耗时套件。

但以下节点必须：

```text
Milestone Exit
Release Candidate
```

运行完整要求。

---

# 58. Verification Failure Classification

测试失败必须先归类：

```text
REGRESSION_CAUSED_BY_BATCH
PRE_EXISTING_FAILURE
ENVIRONMENT_FAILURE
FLAKY_TEST
SPEC_CONFLICT
TEST_DEFECT
UNKNOWN
```

---

# 59. Batch-Caused Failure

必须在 Batch 内修复。

---

# 60. Pre-Existing Failure

必须：

```text
document
prove unrelated where practical
```

不能为了 green 随意修改。

---

# 61. Environment Failure

例如：

```text
Docker unavailable
PostgreSQL port conflict
dependency registry outage
```

必须报告。

不得把：

```text
not run
```

写成 PASS。

---

# 62. Flaky Test

不得：

```text
retry until green
```

作为完成依据。

必须记录：

```text
flaky classification
evidence
follow-up
```

---

# 63. Test Defect

只有明确测试与正式 spec 冲突时才可修改测试。

---

# 64. No Weakening Test

禁止：

```text
remove assertion
increase timeout blindly
ignore exception
disable test
```

来获得 green。

---

# 65. Timeout Change

如果确实需要增加 timeout：

必须说明：

```text
why
measured behavior
new bound
```

---

# 66. Codex Retry Protocol

如果第一次实现失败：

不得：

```text
regenerate entire feature from scratch
```

优先：

```text
inspect failure
localize cause
apply minimal correction
rerun targeted verification
```

---

# 67. Retry Count

本文不规定机械次数。

判断依据：

```text
same root cause repeating?
scope becoming unclear?
formal spec ambiguity?
```

若重复失败且没有新证据：

```text
STOP
```

并报告 blocker。

---

# 68. No Blind Retry Loop

禁止：

```text
run same failing command repeatedly
```

而没有诊断。

---

# 69. Compile Failure Protocol

顺序：

```text
read compiler error
identify first root cause
fix root cause
rerun
```

不要一次修所有 cascading errors。

---

# 70. Migration Failure Protocol

顺序：

```text
inspect Flyway history
inspect SQL error
inspect target PostgreSQL semantics
fix migration or add forward migration
rerun on clean disposable DB
```

不得在 production-like DB 上手工修表绕过 Migration。

---

# 71. jOOQ Failure Protocol

确认：

```text
schema migrated
generator config
generated source location
Java compatibility
```

再修。

---

# 72. Frontend Type Failure Protocol

优先修：

```text
DTO / adapter / union exhaustiveness
```

不要：

```text
as any
```

绕过。

---

# 73. Type Escape Rule

禁止无说明：

```ts
as any
as unknown as X
```

用于消除核心 contract 错误。

---

# 74. Allowed Type Escape

只在：

```text
third-party typing defect
well-contained adapter
documented invariant
```

情况下谨慎使用。

---

# 75. Backend Suppression Rule

禁止随意：

```java
@SuppressWarnings
```

隐藏 correctness 问题。

---

# 76. Lint Suppression Rule

任何 disable：

```text
eslint-disable
style suppression
```

必须局部、说明原因。

---

# 77. Warning Budget

Build warning 不等于 error，

但新增 warning 应尽量避免。

Q0 related warning：

不得忽略。

---

# 78. Batch Output

每 Batch 完成必须输出：

```text
What changed
Why
Files changed
Tests added
Verification run
Verification result
Requirements addressed
Known limitations
Deferred
Blockers
Ready for review
```

---

# 79. No Vague Completion

禁止只说：

```text
Done.
```

---

# 80. File Change Summary

应按类型：

```text
Domain
Application
Persistence
API
Frontend
Tests
Docs
Migration
Generated
```

分组。

---

# 81. Exact Verification Result

不能只写：

```text
tests passed
```

应写：

```text
command
result
scope
```

---

# 82. Not Run

必须明确：

```text
NOT RUN
```

并说明原因。

---

# 83. Deferred Items

必须说明：

```text
why deferred
which Work Unit / Batch should own it
```

---

# 84. No Hidden TODO

源码 TODO 如果留下：

必须在 Completion Report 中列出。

---

# 85. TODO Format

建议：

```text
TODO(QSP-Mx-Wyy): ...
```

以便搜索。

---

# 86. FIXME

Q0/P0 路径不允许留下未解释的：

```text
FIXME
```

---

# 87. Batch Completion States

统一：

```text
COMPLETED_READY_FOR_REVIEW
PARTIAL
BLOCKED
FAILED
```

---

# 88. COMPLETED_READY_FOR_REVIEW

必须：

```text
scope implemented
required tests implemented
required verification passed
no unresolved in-scope blocker
completion report updated
```

---

# 89. PARTIAL

用于：

```text
useful work completed
but required completion criteria not yet satisfied
```

---

# 90. BLOCKED

存在：

```text
external dependency
spec conflict
environment problem
missing authority
```

---

# 91. FAILED

实现尝试未产生可安全继续的结果。

---

# 92. PARTIAL Is Not Failure

但：

```text
PARTIAL ≠ completed
```

---

# 93. Batch Rollback

如果 Batch 产生错误修改：

优先：

```text
surgical revert of batch-owned changes
```

不能破坏其他用户修改。

---

# 94. Revert Scope

必须明确：

```text
which files/lines belong to batch
```

---

# 95. No Whole-Repo Reset

---

# 96. Commit Protocol

如果工作流使用 Git Commit：

推荐：

```text
one bounded Work Unit
→ one or few reviewable commits
```

---

# 97. Commit Naming

建议：

```text
feat(market): add kline persistence
test(strategy): add runtime determinism harness
fix(trading): preserve reservation on unknown order
```

具体遵项目 commit policy。

---

# 98. No Giant Milestone Commit

---

# 99. Generated Files Commit

如果 repository policy要求生成物入库：

与其 source change 同一 Work Unit 管理。

---

# 100. Commit ≠ Acceptance

---

# 101. Project Tracking Update

一个 Batch `COMPLETED_READY_FOR_REVIEW` 后：

至少更新：

```text
PROJECT_STATUS.md
WORK-UNIT-LOG.md
```

如果项目还未到对应文档创建阶段，则在首次实现时建立。

---

# 102. PROJECT_STATUS Update

至少：

```text
current milestone
current work unit
batch state
latest verification
next batch
blockers
```

---

# 103. Work Unit Log

建议字段：

```text
Batch ID
Date
Source Revision
Goal
Status
Verification
Requirements
Notes
```

---

# 104. No Status Ahead Of Code

禁止：

```text
PROJECT_STATUS says complete
but code/tests not complete
```

---

# 105. No Code Ahead Of Tracking For Long

在 Batch 结束前必须同步。

---

# 106. Multi-Batch Work Unit

如果一个 Work Unit 拆三 Batch：

例如：

```text
B01 schema/domain
B02 repository/application
B03 integration tests
```

必须确保中间状态：

```text
repository remains buildable
```

或明确：

```text
branch-local incomplete state
```

不能 merge 半成品到主线。

---

# 107. Preferred Multi-Batch Pattern

推荐：

```text
B01 domain + contracts
B02 persistence / adapter
B03 integration + hardening
```

每个 Batch 尽量能验证。

---

# 108. Avoid Test-Only Final Batch

测试应该随实现进入。

最终 Batch 可以补：

```text
integration / acceptance / regression
```

但不能把所有测试都推到最后。

---

# 109. Batch Ordering

一个 Work Unit 内：

```text
contract
→ implementation
→ integration
→ hardening
```

通常优于：

```text
all implementations
→ all tests
```

---

# 110. Task Queue

建议维护：

```text
docs/implementation/WORK-QUEUE.md
```

当实际进入大规模编码后。

---

# 111. Work Queue Entry

建议：

```text
Batch ID
Milestone
Work Unit
Priority
Hard Dependencies
State
Owner
Relevant Specs
```

---

# 112. Work Queue State

```text
BACKLOG
READY
IN_PROGRESS
BLOCKED
READY_FOR_REVIEW
DONE
```

---

# 113. DONE

只有外部 review 接受后才使用。

Codex 自己最多：

```text
READY_FOR_REVIEW
```

---

# 114. Ready Queue

只有满足：

```text
hard dependencies accepted
spec available
environment ready
```

才能进入 `READY`。

---

# 115. No Queue By Document Number Alone

任务排序由：

```text
dependency
priority
risk
```

决定。

---

# 116. Batch Priority

建议：

```text
P0
P1
P2
P3
```

复用 15A。

---

# 117. P0 Queue Rule

P0 blocker 必须优先于：

```text
P2/P3 polish
```

---

# 118. Context Freshness

每次 Batch 开始必须重新检查：

```text
current branch/source revision
PROJECT_STATUS
relevant migrations
relevant APIs
recent upstream changes
```

不能依赖上一轮聊天中的旧假设。

---

# 119. Long Conversation Rule

即使同一对话连续执行多个 Batch，

每个 Batch 仍必须：

```text
re-read current repository state
```

---

# 120. Formal Spec Freshness

如果对应 spec 可能存在：

```text
v1.1
```

必须优先确认当前正式版本。

---

# 121. No Memory-Only Implementation

聊天上下文只用于帮助定位。

最终以：

```text
repository
formal specs
```

为准。

---

# 122. Cross-Batch Contract Freeze

一旦 upstream Work Unit accepted：

下游应依赖其：

```text
public contract
```

不得直接依赖 internal implementation。

---

# 123. Contract Change After Downstream Starts

必须做：

```text
impact analysis
```

---

# 124. API Change Batch

任何 API contract change Batch 必须同时考虑：

```text
OpenAPI
backend DTO
consumer tests
frontend typed client
compatibility
```

按实际实现。

---

# 125. Event Change Batch

Domain/Application Event 改变必须同时考虑：

```text
producer
consumer
serialization
replay
compatibility
tests
```

---

# 126. Schema Change Batch

必须同时考虑：

```text
migration
jOOQ
repository
indexes
retention
performance
```

---

# 127. Financial Formula Change

必须视为高风险。

需要：

```text
formal spec reference
property/invariant tests
historical regression
backtest/replay impact
```

不能仅改一行公式。

---

# 128. Strategy Runtime Change

必须评估：

```text
RuntimeRevision
determinism
historical replay comparability
existing evidence applicability
```

---

# 129. Runtime Revision Rule

行为性 Strategy Runtime 修改：

必须考虑提升：

```text
RuntimeRevision
```

---

# 130. Config Schema Change

必须考虑：

```text
ConfigSnapshot compatibility
hash
existing StrategyVersion
```

---

# 131. Exchange Gateway Change

必须优先验证：

```text
UNKNOWN recovery
clientOrderId stability
partial fill
duplicate Fill
reconciliation
```

---

# 132. Live Safety Change

任何：

```text
Guard
Restriction
Kill Switch
Risk Limit
Readiness
```

修改都必须视为 P0。

---

# 133. AI Tool Change

必须验证：

```text
allowlist
schema
permission
budget
hard ceiling
```

---

# 134. Frontend Shared Interaction Change

修改 14O shared layer：

必须跑：

```text
affected workspace unit tests
critical Playwright subset
```

---

# 135. Design System Change

修改 14P：

必须评估：

```text
visual semantics
accessibility
visual regression
```

---

# 136. Bundle / Compatibility Change

修改 14Q：

必须运行：

```text
production build
bundle report
browser compatibility tests
```

---

# 137. Batch Review Risk Classes

建议：

```text
R0 LOW
R1 MODERATE
R2 HIGH
R3 CRITICAL
```

---

# 138. R0

例如：

```text
documentation
safe test utility
non-business UI text
```

---

# 139. R1

例如：

```text
read-only API
non-financial persistence
frontend display component
```

---

# 140. R2

例如：

```text
strategy runtime
Kline recovery
migration
promotion
configuration activation
```

---

# 141. R3

例如：

```text
financial accounting
capital reservation
Live execution
UNKNOWN recovery
Kill Switch
Go-Live
credential handling
```

---

# 142. Risk Class Effect

风险越高：

```text
smaller batch
more targeted tests
more regression tests
more explicit review evidence
```

---

# 143. R3 Batch Size

R3 应尽量：

```text
one invariant / one workflow
```

而不是大范围改动。

---

# 144. R3 Human Review

必须重点给出：

```text
before/after behavior
failure modes
tests
recovery behavior
```

---

# 145. Batch Preflight Checklist

Codex 开始编码前必须过：

```text
[ ] Batch ID confirmed
[ ] Milestone confirmed
[ ] Work Unit confirmed
[ ] Relevant specs confirmed
[ ] Upstream dependencies available
[ ] Working tree inspected
[ ] Existing implementation inspected
[ ] Existing tests inspected
[ ] Existing migrations inspected if relevant
[ ] No unresolved spec conflict
[ ] Goal bounded
[ ] Non-goals explicit
[ ] Required verification known
```

---

# 146. Batch Completion Checklist

结束前：

```text
[ ] Implementation matches formal spec
[ ] No scope creep
[ ] Tests added/updated
[ ] Targeted verification passed
[ ] Scope verification passed
[ ] Migration verified if relevant
[ ] Generated code regenerated if relevant
[ ] No new secret
[ ] No Live default change
[ ] No Redis authority introduced
[ ] No direct wall-clock violation
[ ] No frontend business authority introduced
[ ] PROJECT_STATUS updated
[ ] Work Unit log updated
[ ] Limitations listed
[ ] Deferred items listed
[ ] Blockers listed
[ ] Completion report produced
```

---

# 147. Backend Batch Template

建议 Codex Task Packet：

```text
Batch:
Milestone:
Work Unit:
Risk Class:

Goal:

Relevant Specs:
- ...

Requirements:
- ...

Hard Dependencies:
- ...

Scope:
- domain
- application
- persistence
- API/event
- tests

Non-Goals:
- ...

Invariants:
- ...

Persistence:
- migration:
- indexes:
- jOOQ:

Concurrency:
- ...

Idempotency:
- ...

Time:
- ...

External Side Effects:
- ...

Forbidden Shortcuts:
- ...

Required Tests:
- ...

Verification:
- ...

Completion:
- ...
```

---

# 148. Frontend Batch Template

```text
Batch:
Milestone:
Work Unit:
Risk Class:

Goal:

Relevant Specs:
- ...

Backend Contracts:
- ...

Routes / Components:
- ...

Read Models:
- ...

Commands:
- none / details

Async States:
- ...

Realtime:
- ...

Concurrency:
- ...

Permissions / Capabilities:
- ...

Accessibility:
- ...

Performance:
- ...

Non-Goals:
- ...

Forbidden Shortcuts:
- no frontend authority
- no optimistic critical mutation
- no generic POST retry
- ...

Required Tests:
- unit
- Playwright

Verification:
- lint
- typecheck
- unit
- build
- Playwright subset

Completion:
- ...
```

---

# 149. Migration Batch Template

```text
Batch:
Goal:

Schema Owner:
Migration Version:
Affected Tables:
Affected Indexes:
Affected Constraints:
Data Backfill:
Compatibility:
Rollback / Forward Fix:
jOOQ Impact:
Repository Impact:
Retention Impact:
Performance Impact:

Required Tests:
- empty DB migration
- upgrade migration
- constraints
- indexes
- repository integration

Forbidden:
- schema reset
- manual production SQL
- edit applied migration
```

---

# 150. External Gateway Batch Template

```text
Batch:
Gateway:
External System:

Goal:

Request Identity:
External Idempotency:
Timeout:
Unknown Outcome:
Retry Class:
Reconciliation:
Rate Limit:
Clock:
Security:
Audit:
Observability:

Required Failure Tests:
- before-send failure
- after-send ambiguity
- duplicate
- out-of-order
- partial result
- recovery
```

---

# 151. Financial Batch Template

```text
Batch:
Goal:

Authoritative Values:
Assets:
Formula:
Rounding:
Scale:
Conservation Invariant:
Partial State:
Concurrency:
Idempotency:
Historical Compatibility:

Property Tests:
- ...

Scenario Tests:
- ...

Forbidden:
- double
- float
- frontend calculation authority
```

---

# 152. AI Batch Template

```text
Batch:
Goal:

Research Input:
Typed Output:
Model Provider:
FakeModel:
Tool Calls:
Tool Policy:
Budget:
Permission:
Production Hard Ceiling:
Persistence:
Audit:
Evidence:

Forbidden Capabilities:
- PlaceLiveOrder
- CancelLiveOrder
- EnableLiveTrading
- ...
```

---

# 153. Acceptance Batch Template

```text
Batch:
Goal:

Requirements:
Risk Class:
Scenario:
Boundary:
Fixtures:
Environment:
Assertions:
Evidence:
Candidate Binding:
Freshness:
Applicability:
Gate Impact:

Forbidden:
- fixture bypass
- manual PASS
- hidden FAIL
```

---

# 154. Batch Evidence

每 Batch 可保存轻量 evidence：

```text
verification command output summary
test report path
migration version
build identity
screenshots if relevant
```

但不需要为每个开发 Batch 建完整 Release Evidence Pack。

---

# 155. Development Evidence ≠ Release Evidence

正式：

```text
Batch Evidence
≠ RC Evidence Pack
```

---

# 156. Evidence Reuse

开发阶段测试结果可帮助后续 RC，

但只有 13D/14M compatibility policy 决定是否可正式复用。

---

# 157. Local Environment Evidence

不能冒充：

```text
Acceptance / Production evidence
```

---

# 158. Screenshot Evidence

只能证明：

```text
rendering / UI state
```

不能证明 backend financial truth。

---

# 159. Unit Test Evidence

不能单独证明：

```text
end-to-end behavior
```

---

# 160. Testcontainers Evidence

可证明：

```text
PostgreSQL integration semantics
```

但不等于 production operational evidence。

---

# 161. Batch Security

Codex 在实现过程中不得：

```text
print secrets
commit secrets
write secrets to fixtures
store production credentials
copy real tokens into tests
```

---

# 162. Secret Fixture

必须使用：

```text
obviously fake test values
```

并确保 secret scanning规则不会误把真实 secret 混入。

---

# 163. Logging During Tests

不得因为断言方便而打印：

```text
credential
Authorization
SecretMaterial
```

---

# 164. External Internet

单元/集成测试不应依赖公网。

---

# 165. Gateway Test

使用：

```text
FakeExchange
Mock server
Testnet only when explicitly integration-tested
```

---

# 166. Deterministic Tests

不能依赖：

```text
current wall clock
random uncontrolled input
network timing
```

---

# 167. Randomness

测试需要 random 时：

使用：

```text
fixed seed
```

或 property test framework可复现 seed。

---

# 168. Test Data IDs

优先 deterministic fixture IDs。

---

# 169. Snapshot Tests

仅用于稳定输出。

不能用巨大 snapshot 替代行为断言。

---

# 170. Frontend Snapshot

视觉语义优先：

```text
specific assertions
+ controlled visual regression
```

---

# 171. Performance Batch

优化 Batch 必须先记录：

```text
baseline
bottleneck
target metric
```

---

# 172. No Optimization Without Measurement

---

# 173. Performance Completion

必须提供：

```text
before
after
same correctness tests
```

---

# 174. Database Index Batch

必须确认：

```text
query ID
plan before
plan after
write impact
```

---

# 175. Frontend Bundle Batch

必须确认：

```text
bundle before
bundle after
route behavior
```

---

# 176. Refactor Batch

纯重构必须声明：

```text
NO INTENDED BEHAVIOR CHANGE
```

并通过 regression tests。

---

# 177. Mixed Refactor + Feature

高风险时应拆开。

---

# 178. Refactor Evidence

至少：

```text
tests unchanged or expanded
behavior equivalence
```

---

# 179. API Deprecation Batch

如果未来发生：

必须：

```text
deprecation period
consumer inventory
replacement
removal condition
```

V1 尽量避免。

---

# 180. Database Backfill Batch

大量数据 backfill：

必须单独规划：

```text
bounded chunks
resume
idempotency
progress
load impact
```

---

# 181. No Huge Migration Transaction By Default

---

# 182. Operational Job Backfill

优先 Durable Job，

但需遵 12H。

---

# 183. Batch Concurrency

同一时间多个 Codex agent/workstream 如果存在：

必须建立 ownership。

---

# 184. File Ownership

建议 Batch 声明：

```text
Primary Files / Directories
Shared Files
```

---

# 185. Shared File Conflict

例如：

```text
pom.xml
package.json
router
main Flyway config
```

同时修改时需要序列化或人工合并。

---

# 186. Schema Ownership

同一 table/domain：

同一时间只允许一个主要 Batch 修改 authority。

---

# 187. Aggregate Ownership

同理。

---

# 188. API DTO Ownership

Public DTO 同时修改必须协调。

---

# 189. Frontend Shared Component Ownership

Design system / API client shared core 修改：

必须优先合并，再让依赖 Batch rebase。

---

# 190. No Parallel Hidden Forks

禁止两组任务分别创建：

```text
two Order models
two Kline repositories
two status badge systems
```

---

# 191. Merge Order

推荐：

```text
foundation/shared contract
→ domain implementation
→ consumers
```

---

# 192. Rebase Verification

rebase/merge 后：

必须重新跑受影响验证。

---

# 193. Conflict Resolution

Git conflict 不能只以：

```text
compiles
```

作为正确标准。

必须对照：

```text
formal contract
```

---

# 194. Dependency Upgrade Batch

任何 dependency upgrade 单独或明确标识。

必须检查：

```text
build
tests
SBOM
license
vulnerability
bundle if frontend
runtime compatibility
```

---

# 195. No Opportunistic Major Upgrade

业务 Batch 不顺便升级：

```text
Spring
Vue
Element Plus
ECharts
```

除非必要。

---

# 196. Toolchain Upgrade

必须独立 Batch。

---

# 197. Batch Failure Recovery

若实现半途失败但部分修改有效：

可以保留：

```text
safe, verified subset
```

并把 Batch 标：

```text
PARTIAL
```

---

# 198. Partial Preservation

必须明确哪些文件：

```text
verified
unverified
```

---

# 199. No Pretend Atomicity

如果 Batch 实际只完成一半：

必须真实报告。

---

# 200. Batch Restart

后续重新开始：

必须从当前 repository state继续。

不是从旧聊天计划重新假设。

---

# 201. Work Unit Completion

只有所有该 Work Unit 必须 Batch 都：

```text
READY_FOR_REVIEW
```

并完成 Work Unit scope verification，

才可把 Work Unit 标为：

```text
READY_FOR_REVIEW
```

---

# 202. Work Unit Acceptance

仍需要：

```text
human/review process
```

---

# 203. Milestone Exit

只有全部 mandatory Work Units accepted 且 Milestone Gate 通过，才能进入：

```text
READY_FOR_REVIEW
```

然后由 review 决定 `ACCEPTED`。

---

# 204. No Automatic Next Milestone

Codex 不得因为最后一个 Work Unit完成就自动声明：

```text
Milestone ACCEPTED
```

---

# 205. Implementation Review

Review 重点不是行数。

至少看：

```text
spec compliance
authority boundaries
failure handling
tests
migration
security
observability
deferred items
```

---

# 206. Q0 Review

必须特别看：

```text
negative paths
unknown state
recovery
concurrency
idempotency
fail-closed behavior
```

---

# 207. Financial Review

必须看：

```text
formula
asset
precision
partial fill
fees
capital conservation
```

---

# 208. Exchange Review

必须看：

```text
clientOrderId
persist-before-submit
UNKNOWN
reconciliation
```

---

# 209. AI Review

必须看：

```text
hard ceiling
tool allowlist
budget
permission
```

---

# 210. Frontend Review

必须看：

```text
backend authority
unknown outcome
stale state
conflict
permission
SSE resync
accessibility
```

---

# 211. Acceptance Review

必须看：

```text
fixture boundary
candidate identity
applicability
historical failures
```

---

# 212. Progress Reporting

Codex 每次回复应偏事实：

```text
Implemented
Verified
Not Verified
Deferred
Blocked
```

避免：

```text
should be fine
probably works
production ready
```

---

# 213. Verification Honesty

未执行的命令：

```text
must not be reported as passed
```

---

# 214. Environment Limitation

如果工具/环境无法运行：

必须明确：

```text
NOT VERIFIED IN CURRENT ENVIRONMENT
```

---

# 215. No Synthetic Evidence

不能用：

```text
code inspection
```

冒充：

```text
test execution
```

---

# 216. Code Inspection

可以报告：

```text
static review suggests ...
```

但不是 PASS evidence。

---

# 217. Batch Documentation

核心行为变化必须更新对应正式 implementation docs。

但不要重复整份 formal spec。

---

# 218. README Update

只有：

```text
developer setup
commands
high-level navigation
```

发生变化时更新。

---

# 219. AGENTS Update

只有通用 Codex 开发约束改变时更新。

---

# 220. No AGENTS Business Spec Dump

---

# 221. PROJECT_STATUS Update

每 Batch 完成时都应足够小。

不要把巨大测试日志复制进去。

---

# 222. Evidence Paths

如果 CI/test report 有正式路径：

可以记录 link/path。

---

# 223. Local Temporary Output

不得写成长期 source-of-truth。

---

# 224. Implementation Directory

建议：

```text
docs/implementation/
├── MILESTONE-PLAN.md
├── WORK-QUEUE.md
├── WORK-UNIT-LOG.md
├── RISK-REGISTER.md
└── KNOWN-DEVIATIONS.md
```

Completion report 可：

```text
docs/implementation/milestones/
docs/implementation/work-units/
```

---

# 225. No Completion File Before Completion

禁止预创建：

```text
M3-COMPLETION.md
```

并填占位 `PASS`。

---

# 226. Batch Task File

可选：

```text
docs/implementation/tasks/M2-W02-B01.md
```

如果团队希望把 Codex prompt 也纳入 repo。

---

# 227. Task File Is Operational

不是 Formal Requirement。

---

# 228. Task File Version

无需 formal `v1.0`，

可由 Git 管理。

---

# 229. Batch Output Size

Codex Completion Report 应简洁但完整。

不需要复制全部测试日志。

---

# 230. Test Failure Detail

只需：

```text
failed command
first/root error
relevant summary
```

---

# 231. Large Log

保存为 artifact/log，

不要塞入 PROJECT_STATUS。

---

# 232. Batch Prompt Strategy

推荐：

```text
one primary imperative
+
structured constraints
```

不要写成多页散文要求 Codex自行提炼。

---

# 233. Good Prompt Opening

例如：

```text
Implement M2-W02-B01: Kline persistence schema and repository.
Follow QSP-03D and the execution constraints below.
```

---

# 234. Prompt Must Name Non-Goals

这可以显著减少 scope creep。

---

# 235. Prompt Must Name Verification

Codex 不应自己猜：

```text
what counts as done
```

---

# 236. Prompt Must Name Stop Conditions

例如：

```text
Stop if an existing migration conflicts with the expected schema.
Do not renumber applied migrations.
```

---

# 237. Prompt Must Name Forbidden Shortcuts

例如：

```text
Do not use H2.
Do not write direct JDBC from other modules.
Do not use Redis as Kline source of truth.
```

---

# 238. Prompt Must Avoid Ambiguous "Best Practices"

使用具体 QSP rule，

不要仅说：

```text
follow best practices
```

---

# 239. Batch Prompt Reuse

可以使用模板，

但每个 Batch 必须填具体：

```text
goal
spec
scope
tests
```

---

# 240. No Prompt That Says "Implement Everything"

---

# 241. Suggested Batch Size By Risk

```text
R0: 1–3 small related changes
R1: 1 bounded slice
R2: 1 main invariant or workflow
R3: 1 critical transition/recovery behavior
```

---

# 242. Example R3 Batch

好：

```text
M11-W04-B01
Recover UNKNOWN submit using same Order/clientOrderId
```

不好：

```text
Implement all Binance live trading
```

---

# 243. Example R2 Batch

好：

```text
M3-W05-B01
Durable Signal Edge state and first-observation semantics
```

---

# 244. Example R1 Batch

好：

```text
M14 Operations incident list read-only projection
```

---

# 245. Milestone Batch Planning

进入每个 Milestone 时，先做：

```text
Milestone Batch Plan
```

---

# 246. Milestone Batch Plan Content

至少：

```text
mandatory Work Units
proposed Batch IDs
risk class
hard dependencies
parallelizable groups
expected verification
```

---

# 247. Batch Plan Is Adjustable

实施发现新事实时可调整，

但不能绕过正式 requirements。

---

# 248. Replanning Trigger

以下触发重新计划：

```text
unexpected existing implementation
schema ownership conflict
new formal spec revision
critical defect
dependency unavailable
major test architecture issue
```

---

# 249. Replanning Does Not Mean Rewrite Everything

只更新受影响 Batch。

---

# 250. M0 Batch Protocol

建议：

```text
M0-W01-B01 repo skeleton
M0-W02-B01 backend Maven baseline
M0-W03-B01 frontend Vite baseline
M0-W04-B01 PostgreSQL/Redis Compose
M0-W05-B01 verification scripts
M0-W06-B01 build identity / lock validation
```

可以适当并行：

```text
backend baseline
frontend baseline
```

但共享 root files需协调。

---

# 251. M1 Batch Protocol

建议先：

```text
module skeleton
→ architecture tests
→ QspClock
→ decimal policy
→ persistence baseline
→ API request/error
→ idempotency base
```

---

# 252. M2 Batch Protocol

建议：

```text
Market domain
→ schema/repository
→ REST gateway
→ WS gateway
→ closed processor
→ gap detection
→ recovery
→ readiness
```

---

# 253. M3 Batch Protocol

建议：

```text
runtime contract
→ indicator framework
→ indicators
→ signal
→ edge
→ version/config
→ decision
→ determinism harness
```

---

# 254. M4 Batch Protocol

高风险。

建议每项独立：

```text
Portfolio
Capital reservation
Position
Intent/Eligibility
Order
Fill/Fee
PnL
Exit
```

---

# 255. M5 Batch Protocol

先固定：

```text
ExecutionGateway
```

再实现 Paper。

---

# 256. M6 Batch Protocol

先：

```text
Dataset + ReplayClock
```

再：

```text
Simulator + Runner + Metrics
```

---

# 257. M7 Batch Protocol

Experiment 与 Walk-Forward 可以是两个 Workstream，

但：

```text
Walk-Forward depends on stable Experiment/Backtest contracts
```

---

# 258. M8 Batch Protocol

Shadow 必须先证明：

```text
no live gateway path
```

---

# 259. M9 Batch Protocol

Promotion gate 与 approval/execution 分开 Batch。

---

# 260. M10 Batch Protocol

R3 安全模块必须小 Batch。

尤其：

```text
LiveTradingControl
Guard
Restriction
Kill Switch
```

不要一个 Batch 一次实现全部。

---

# 261. M11 Batch Protocol

必须按风险拆：

```text
rules
gateway request
persist-before-submit
UNKNOWN recovery
private stream
Fill reconciliation
cancel race
testnet acceptance
```

---

# 262. M12 Batch Protocol

AI Provider adapter 和 AI hard ceiling 不应混成一个大 Batch。

先：

```text
policy/typed context/FakeModel
```

再 Provider。

---

# 263. M13 Batch Protocol

每一份 QSP-12* 规格都可形成一个或多个 Work Unit。

不要：

```text
M13-B01 implement production governance
```

---

# 264. M14 Batch Protocol

Frontend 推荐顺序：

```text
Shell
Interaction primitives
Design system
Compatibility
Read-only domain page
Governed commands
E2E
```

---

# 265. M15 Batch Protocol

推荐：

```text
Acceptance environment
Fixtures
Requirement registry
Scenario catalog
Coverage
RC pipeline
Evidence compatibility
Evidence pack
Handoff
```

---

# 266. M16 Batch Protocol

只围绕 exact RC：

```text
deployment
production acceptance
readiness
go-live approval
fresh preflight
controlled enable
observation
```

不得夹带新 Feature。

---

# 267. No Feature Work During M16 Candidate

如果发现 feature缺失：

```text
new candidate
→ return to implementation
→ revalidate
```

不能在已验证 artifact 上热修。

---

# 268. Release Freeze

M15 生成 validated RC 后：

进入：

```text
release freeze
```

直到 M16完成或 candidate废弃。

---

# 269. Candidate Change

任何 binary/config/migration 变化：

重新判断：

```text
new candidate identity
```

---

# 270. Config Change During Go-Live

若 formal policy认为 material：

必须重新 readiness / evidence。

---

# 271. Batch Security Stop Conditions

立即停止如果发现：

```text
real secret in repository
production credential in fixture
plaintext secret persistence
unexpected live trading enabled
unsafe unknown-order retry
```

这些不是普通 warning。

---

# 272. Batch Financial Stop Conditions

立即停止如果发现：

```text
double/float financial authority
negative capital impossible invariant violated
Fill duplicate changes PnL twice
Position closes without full economic accounting
```

---

# 273. Batch Data Stop Conditions

立即停止如果：

```text
Kline duplicate creates second authoritative record
future Kline used in replay
Redis required for financial truth
```

---

# 274. Batch Frontend Stop Conditions

立即停止如果：

```text
frontend computes authoritative PnL
POST timeout becomes FAILED then resubmits
critical state inferred only from color
localStorage contains production business authority
```

---

# 275. Batch AI Stop Conditions

立即停止如果 AI 获得：

```text
production order
Live control
promotion approval
secret read
arbitrary SQL
shell
```

能力。

---

# 276. Batch Completion Does Not Hide Discoveries

实施中发现的新风险：

必须进入：

```text
RISK-REGISTER
```

如果值得长期跟踪。

---

# 277. Known Deviation

如果必须暂时偏离设计：

必须：

```text
KNOWN-DEVIATIONS
```

并默认：

```text
Milestone cannot be ACCEPTED
```

如果偏离影响 Q0。

---

# 278. Non-Q0 Deviation

可由 review决定：

```text
defer
```

但必须有 owner/plan。

---

# 279. Task Batching Anti-Patterns

明确禁止：

```text
One Chat = One Milestone
Implement Everything Then Test
Generate All Entities First
Generate All Controllers First
Create All Tables First Without Domain Use Cases
UI Mock Until Backend Exists And Keep Mock In Production
Retry Until Green
Disable Failing Tests
Rewrite Migration History
Add Generic Framework To Solve One Small Problem
Refactor Entire Repo While Adding Feature
```

---

# 280. Layer-First Anti-Pattern

避免：

```text
all entities
→ all repositories
→ all services
→ all controllers
```

跨完整系统。

优先：

```text
bounded vertical capability
```

---

# 281. Scaffold-Only Risk

大量 skeleton：

```text
compiles
```

但没有行为。

不能计为 functional progress。

---

# 282. Generated CRUD Risk

QSP 核心 domain 不得依赖：

```text
generic CRUD generation
```

代替 transition/use case。

---

# 283. Generic Repository Risk

不建立：

```text
GenericRepository<T>
```

来绕开 aggregate boundaries。

---

# 284. Generic Command Risk

不建立：

```text
POST /commands
{ type: "...", payload: {...} }
```

代替 typed APIs。

---

# 285. Generic Job Retry Risk

不建立：

```text
Retry Any Job
```

绕过 12H retry class。

---

# 286. Generic Status Risk

不建立一个：

```text
status: string
```

代替 canonical enums/value objects。

---

# 287. Generic JSON Config Risk

不使用：

```text
Map<String,Object>
```

作为核心 typed config长期方案。

---

# 288. Batch Review Diff Size

Review 应尽量保持：

```text
human-comprehensible
```

R3 Batch diff 如果很大：

优先拆分。

---

# 289. Batch Estimated Complexity

可标：

```text
S
M
L
```

但不是时间估算。

---

# 290. Complexity Meaning

```text
S = one bounded implementation concept
M = vertical slice with persistence/API
L = high-risk/multi-layer but still one work unit
```

---

# 291. XL Batch

默认：

```text
not allowed
```

先拆。

---

# 292. Batch Dependencies

可以依赖同 Work Unit 前一个 Batch：

```text
B02 depends on B01
```

必须显式。

---

# 293. Circular Batch Dependency

禁止。

---

# 294. Batch Cancellation

尚未实施的 Batch 可：

```text
cancel / supersede
```

如果计划改变。

---

# 295. Superseded Batch

保留记录：

```text
why
replacement batch
```

---

# 296. Batch Naming

名称应描述：

```text
capability
```

而不是：

```text
misc fixes
cleanup
phase 2
```

---

# 297. Good Batch Name

```text
M4-W02-B01 Atomic capital reservation
```

---

# 298. Bad Batch Name

```text
M4 stuff
```

---

# 299. Completion Evidence Minimum By Risk

R0：

```text
targeted test/build
```

R1：

```text
targeted + scope
```

R2：

```text
targeted + scope + relevant regression
```

R3：

```text
targeted + scope + negative/failure tests + relevant regression
```

---

# 300. Human Review Input

Completion Report 应使 reviewer 不需要猜：

```text
what changed
why
what can fail
how tested
what remains
```

---

# 301. Implementation Execution Protocol

每个 Batch 正式执行步骤：

```text
STEP 1 — Load Task Packet
STEP 2 — Inspect Repository
STEP 3 — Validate Entry Conditions
STEP 4 — Identify Existing Contracts
STEP 5 — Plan Minimal Change
STEP 6 — Implement
STEP 7 — Add/Update Tests
STEP 8 — Run Targeted Verification
STEP 9 — Diagnose/Correct Failures
STEP 10 — Run Scope Verification
STEP 11 — Run Required Regression
STEP 12 — Inspect Diff
STEP 13 — Check Forbidden Shortcuts
STEP 14 — Update Tracking Docs
STEP 15 — Produce Completion Report
```

---

# 302. STEP 1 — Load Task Packet

确认：

```text
Goal
Specs
Requirements
Scope
Non-Goals
Tests
Verification
```

---

# 303. STEP 2 — Inspect Repository

至少：

```text
git status
relevant tree
relevant source
tests
migrations
build files
```

---

# 304. STEP 3 — Validate Entry Conditions

如果失败：

```text
BLOCKED
```

不要强行实施。

---

# 305. STEP 4 — Identify Existing Contracts

检查：

```text
public interfaces
events
DTOs
DB constraints
frontend types
```

---

# 306. STEP 5 — Plan Minimal Change

形成内部简短计划。

不得把计划变成未经批准的新 architecture。

---

# 307. STEP 6 — Implement

按正式 spec。

---

# 308. STEP 7 — Tests

必须覆盖：

```text
happy path
important negative path
relevant invariant
```

---

# 309. STEP 8 — Targeted Verification

先快速反馈。

---

# 310. STEP 9 — Diagnose

基于 root cause。

---

# 311. STEP 10 — Scope Verification

确认没有破坏相邻能力。

---

# 312. STEP 11 — Regression

按风险和 shared impact执行。

---

# 313. STEP 12 — Inspect Diff

Codex 必须检查：

```text
unexpected files
generated noise
secret
debug code
TODO/FIXME
formatting explosion
```

---

# 314. STEP 13 — Forbidden Shortcut Check

至少检查当前 Task Packet列出的禁止项。

---

# 315. STEP 14 — Tracking

同步：

```text
PROJECT_STATUS
Work Unit Log
Risk / Deviation if needed
```

---

# 316. STEP 15 — Completion Report

使用正式模板。

---

# 317. Diff Hygiene

禁止提交：

```text
IDE temp files
debug dumps
local DB files
coverage temp
secrets
large unrelated generated output
```

---

# 318. Formatting

只格式化：

```text
changed/relevant files
```

避免全仓无意义格式化 diff。

---

# 319. Import Sorting

同理。

---

# 320. Line Ending

保持 repository标准。

---

# 321. Generated Timestamp Noise

尽量避免生成文件包含无意义当前时间导致每次 diff。

如果工具强制生成：

记录。

---

# 322. Deterministic Generation

优先：

```text
same inputs
→ same generated output
```

---

# 323. Dependency Lock Changes

若 package/pom dependency 没变化：

不应出现无理由 lock变化。

---

# 324. Maven Dependency Change

必须说明：

```text
why added
scope
license/supply-chain impact
```

---

# 325. Frontend Dependency Change

同样必须说明：

```text
bundle impact
browser impact
```

---

# 326. New Library Threshold

如果能用 JDK/Spring/Vue现有能力合理解决：

不要为了很小功能引入大型依赖。

---

# 327. No Reinventing Security

认证/密码/crypto 等不得自造不安全实现。

---

# 328. New Crypto Dependency

需单独安全评审。

---

# 329. API Test

新增 endpoint 至少测试：

```text
auth
validation
success
conflict/idempotency if mutation
error DTO
```

---

# 330. Read API Test

至少：

```text
authorization
filter/pagination
empty
not found
```

按适用。

---

# 331. Mutation API Test

至少：

```text
permission
idempotency
expectedRevision
validation
domain rejection
success
unknown outcome if external side effect
```

---

# 332. Event Test

至少：

```text
emitted exactly when expected
payload identity
duplicate handling
consumer idempotency
```

---

# 333. Repository Test

至少：

```text
insert
load
unique constraint
concurrency/locking if needed
numeric precision
time mapping
```

---

# 334. Domain Test

优先不启动 Spring。

---

# 335. Application Test

按需要使用 Spring context / Testcontainers。

---

# 336. Gateway Test

Fake server优先。

---

# 337. Full External Integration

仅在专门 profile / pipeline执行。

---

# 338. Test Categories

建议：

```text
unit
integration
acceptance
external
performance
```

命名/标签由项目统一。

---

# 339. No Test That Requires Production Credential

---

# 340. Frontend Unit Test

shared state逻辑优先纯函数/Store test。

---

# 341. Frontend Component Test

验证：

```text
state semantics
permissions/capabilities
accessibility
```

---

# 342. Playwright

仅覆盖有价值的 integrated workflows。

不是每个小组件都写 E2E。

---

# 343. E2E Fixture

必须 deterministic。

---

# 344. Browser E2E

不调用真实 production API。

---

# 345. Visual Test

不替代 functional assertions。

---

# 346. Batch Performance Test

只有 performance-sensitive改动才必需。

---

# 347. Query Performance Batch

必须有：

```text
representative volume
EXPLAIN / plan evidence where formal
```

---

# 348. Frontend Bundle Batch

必须 production build。

---

# 349. Long Session Change

修改 realtime/lifecycle/shared chart必须考虑 soak regression。

---

# 350. Batch Observability

新增重要 workflow时：

应同步添加：

```text
structured log event
metric
trace/correlation
```

按正式 Observability 规范。

---

# 351. No Business ID Metrics Explosion

继续遵 14Q。

---

# 352. Reason Codes

领域拒绝优先：

```text
stable ReasonCode
```

而不是字符串。

---

# 353. Error Message

人类可读，但机器逻辑使用：

```text
errorCode / reasonCode
```

---

# 354. Batch Documentation Test

如果文档中列出了 command：

应确保 command真实存在。

---

# 355. No Aspirational Documentation

不能写：

```text
supports X
```

而代码未实现。

---

# 356. Temporary Feature

文档必须标：

```text
experimental / unavailable / deferred
```

---

# 357. Task Packet Example — M2-W02-B01

```text
Batch:
M2-W02-B01

Milestone:
M2 Market Data Foundation

Work Unit:
M2-W02 Market Persistence

Risk:
R2

Goal:
Implement the authoritative PostgreSQL schema and repository for Kline persistence.

Relevant Specs:
- QSP-03A
- QSP-03D
- QSP-12M
- QSP-12K
- QSP-15A
- QSP-15B

Invariants:
- PostgreSQL is authoritative
- Redis is not authoritative
- unique(symbol, interval, openTime)
- IN_PROGRESS → CLOSED only
- Instant / UTC
- no financial float
- closed event publication not implemented in this batch unless required by repository contract

Scope:
- Flyway migration
- jOOQ generation
- Kline persistence record mapping
- repository
- PostgreSQL integration tests

Non-Goals:
- Binance REST
- Binance WS
- gap recovery
- strategy evaluation
- frontend

Required Tests:
- insert/load
- duplicate identity
- update IN_PROGRESS → CLOSED
- reject CLOSED → IN_PROGRESS
- precision/time round-trip
- PostgreSQL Testcontainers

Verification:
- targeted repository tests
- mvn test
- Flyway validate
- jOOQ generation

Forbidden:
- H2
- Redis source of truth
- direct SQL from other modules
- migration rewrite
```

---

# 358. Task Packet Example — M11-W04-B01

```text
Batch:
M11-W04-B01

Goal:
Recover an ambiguous Binance order submission without creating a second economic order.

Risk:
R3

Relevant Specs:
- QSP-05D
- QSP-10C
- QSP-10D
- QSP-12H
- QSP-15A
- QSP-15B

Invariant:
UNKNOWN
→ same Order
→ same clientOrderId
→ reconciliation
→ authoritative convergence

Forbidden:
UNKNOWN
→ FAILED
→ new clientOrderId
→ retry submit

Required Tests:
- timeout before exchange accept
- timeout after exchange accept
- same clientOrderId query
- duplicate query result
- partial fill after timeout
- restart during recovery
- reservation preserved
```

---

# 359. Task Packet Example — Frontend Critical Command

```text
Batch:
M14-...-B01

Goal:
Implement governed Incident acknowledgement.

Required:
- permission projection
- capability projection
- expectedRevision
- Idempotency-Key
- confirmation
- SUBMITTING / ACCEPTED / SUCCEEDED / CONFLICT
- backend refresh
- 403 mid-flow handling
- no optimistic authoritative state

Forbidden:
- direct status patch
- success toast from click
- generic POST retry
- localStorage command state
```

---

# 360. Task Packet Example — AI Tool

```text
Batch:
M12-W03-B01

Goal:
Implement typed AI research tool authorization policy.

Required:
- tool schema
- allowed scope
- actor context
- budget
- audit
- DENY reason

Hard Ceiling:
- no live order
- no live control
- no promotion approval
- no secret
- no SQL
- no shell

Tests:
- allowed read-only research tool
- denied live tool
- denied secret access
- denied over-budget call
- audit trail
```

---

# 361. Task Packet Example — Acceptance Scenario

```text
Batch:
M15-...-B01

Goal:
Add Q0 acceptance scenario for UNKNOWN live order recovery.

Boundary:
Behavior Under Test:
- ambiguous submit recovery
- same Order/clientOrderId
- reconciliation

Fixture Preconditions:
- account configured
- capital available
- Live safety prerequisites established

Forbidden Fixture:
- pre-seed final reconciled Order
- pre-seed Fill that bypasses recovery

Evidence:
- Order history
- FakeExchange observation
- Fill
- reservation
- audit
```

---

# 362. Codex Completion Report Template

正式：

```text
Batch:
Milestone:
Work Unit:
Status:
Risk Class:
Source Revision:

Goal:
- ...

Implemented:
- ...

Relevant Specs:
- ...

Requirements:
- fully addressed:
- partially addressed:
- not in scope:

Files Changed:
Domain:
- ...
Application:
- ...
Persistence:
- ...
API/Event:
- ...
Frontend:
- ...
Tests:
- ...
Docs:
- ...
Migration:
- ...
Generated:
- ...

Architecture:
- module boundaries:
- authority:
- transaction boundaries:

Invariants:
- ...

Concurrency:
- ...

Idempotency:
- ...

Time:
- ...

Financial:
- ...

External Side Effects:
- ...

Security:
- permissions:
- secrets:
- audit:

Observability:
- logs:
- metrics:
- correlation:

Tests Added:
- ...

Verification:
- command:
  result:
- command:
  result:

Failures Encountered:
- ...

Known Limitations:
- ...

Deferred:
- ...

Blockers:
- ...

Tracking Updated:
- PROJECT_STATUS:
- WORK-UNIT-LOG:
- RISK-REGISTER:
- KNOWN-DEVIATIONS:

Forbidden Shortcut Check:
- ...

Ready For Review:
- YES / NO
```

---

# 363. Work Unit Completion Report

所有 Batch完成后：

```text
Work Unit:
Milestone:
State:
Source Revision:

Batches:
- ID / state

Formal Specs:
- ...

Requirements:
- covered:
- partial:
- missing:

Architecture:
- ...

Migrations:
- ...

API / Events:
- ...

Tests:
- ...

Scope Verification:
- ...

Known Limitations:
- ...

Deferred:
- ...

Blockers:
- ...

Recommended Review Focus:
- ...

Ready For Review:
- YES / NO
```

---

# 364. Milestone Batch Plan Template

进入 Milestone 时：

```text
Milestone:
Goal:
Entry Conditions:

Mandatory Work Units:
- ...

Batch Plan:
| Batch | Work Unit | Goal | Risk | Dependencies | Parallel Group |
| ... |

Shared Files:
- ...

Migration Sequence:
- ...

Verification Strategy:
- ...

Milestone Exit Tests:
- ...

Known Risks:
- ...

Stop Conditions:
- ...
```

---

# 365. Work Queue Template

```text
| Batch ID | Milestone | Work Unit | Priority | Risk | Dependencies | State | Goal |
|---|---|---|---|---|---|---|---|
```

---

# 366. Required Implementation Documentation

进入实际编码时必须维护或建立：

```text
PROJECT_STATUS.md
AGENTS.md

docs/implementation/MILESTONE-PLAN.md
docs/implementation/WORK-QUEUE.md
docs/implementation/WORK-UNIT-LOG.md
docs/implementation/RISK-REGISTER.md
docs/implementation/KNOWN-DEVIATIONS.md
```

可选：

```text
docs/implementation/tasks/
docs/implementation/work-units/
docs/implementation/milestones/
```

---

# 367. QSP-15B Requirements

QSP-13C 至少登记：

```text
QSP-15B-REQ-001 every Codex implementation batch must have one bounded primary goal and explicit scope/non-goals

QSP-15B-REQ-002 every batch must identify relevant formal specifications and must not rely on chat context as the final source of truth

QSP-15B-REQ-003 Codex must inspect existing repository state before creating parallel or duplicate implementation authority

QSP-15B-REQ-004 core implementation and its required tests must be delivered in the same work unit rather than deferring tests

QSP-15B-REQ-005 batches must not silently expand scope beyond what is required to satisfy the current formal requirement

QSP-15B-REQ-006 schema changes must use Flyway, include migration verification and regenerate jOOQ where applicable

QSP-15B-REQ-007 applied/shared migrations must not be rewritten merely to make a batch pass

QSP-15B-REQ-008 test failures must be classified and root-caused rather than hidden through retries, disabled tests or weakened assertions

QSP-15B-REQ-009 a failed or partial batch must preserve valid user/repository work and must not use destructive whole-repository reset by default

QSP-15B-REQ-010 external-side-effect batches must explicitly implement unknown-outcome, retry-class and reconciliation behavior

QSP-15B-REQ-011 financial batches must use BigDecimal/typed asset semantics and include conservation/partial/concurrency tests

QSP-15B-REQ-012 frontend mutation batches must preserve backend authority, idempotency, concurrency and UNKNOWN_OUTCOME semantics

QSP-15B-REQ-013 AI batches must preserve the production hard ceiling and must include deterministic FakeModel/tool-policy tests where applicable

QSP-15B-REQ-014 acceptance batches must preserve scenario boundary, exact-candidate binding and evidence applicability semantics

QSP-15B-REQ-015 every completed batch must run and report required verification commands; unexecuted verification must never be represented as PASS

QSP-15B-REQ-016 every completed batch must explicitly report known limitations, deferred items and blockers

QSP-15B-REQ-017 Codex must stop affected implementation on unresolved formal-spec conflict rather than selecting semantics independently

QSP-15B-REQ-018 Codex may mark a batch/work unit ready for review but must not self-declare formal milestone acceptance

QSP-15B-REQ-019 implementation tracking must remain synchronized with actual repository state at batch completion

QSP-15B-REQ-020 parallel batches must not create duplicate authority or concurrently own the same aggregate/schema/public contract without coordination

QSP-15B-REQ-021 high-risk R3 batches must be smaller and must include explicit negative/failure-path verification

QSP-15B-REQ-022 release-candidate/go-live batches must not introduce new product feature work into an already validated candidate

QSP-15B-REQ-023 production-sensitive discovery of leaked secrets, enabled Live defaults, unsafe order retry or financial invariant violations must stop the batch immediately

QSP-15B-REQ-024 generated artifacts must be regenerated from authoritative inputs rather than hand-edited as the final implementation

QSP-15B-REQ-025 batch evidence must remain distinct from formal release evidence and must not be presented as Production Acceptance evidence
```

建议全部按 Q0/Q1 高等级纳入 traceability；其中 REQ-001～020、022～025 建议 Q0，REQ-021 至少 Q1 或更高。

---

# 368. Testing Requirements For This Protocol

Codex 实施工具链后必须能测试/验证：

```text
Task Packet schema
Batch ID format
Work Queue state transitions
Completion report completeness
No PASS when verification NOT RUN
No DONE before review
Spec reference presence
Forbidden shortcut checklist presence
Migration batch checklist
R3 negative-test requirement
```

---

# 369. Optional Automation

可以后续实现：

```text
scripts/validate-work-queue
scripts/validate-completion-report
scripts/check-project-status
```

但 V1 不是 M0 必须条件。

---

# 370. No Workflow Platform Requirement

本协议不要求引入：

```text
Jira
Temporal
Airflow
GitHub Project
custom workflow engine
```

Markdown + Git 即可先执行。

---

# 371. PROJECT_STATUS Minimal Initial State

首次进入编码前建议：

```text
# QSP Project Status

Current Milestone: M0
Current Work Unit: M0-W01
Current Batch: M0-W01-B01

Accepted Milestones:
- none

In Progress:
- M0-W01-B01 Repository skeleton

Blocked:
- none

Latest Verification:
- not yet executed

Known Limitations:
- implementation not started

Next Batch:
- M0-W02-B01 Backend build baseline
```

---

# 372. AGENTS Minimal Execution Rules

至少应明确：

```text
Read relevant formal specs before editing.
Do not invent business semantics.
Do not access another module's internal package.
Use PostgreSQL Testcontainers for SQL-critical integration.
Do not use H2 as sole proof.
Use QspClock/Instant/UTC.
Use BigDecimal for financial values.
Do not use Redis as source of truth.
Keep LIVE_TRADING_ENABLED=false.
Never commit credentials.
Do not blindly retry UNKNOWN external side effects.
Do not weaken tests to make them pass.
Do not rewrite applied Flyway migrations.
Do not make frontend state authoritative.
Run required verification before reporting completion.
```

---

# 373. Batch Governance Summary

最终 Codex 执行模型：

```text
Formal Spec
→ Milestone
→ Work Unit
→ Batch Plan
→ Task Packet
→ Repository Preflight
→ Minimal Implementation
→ Tests
→ Verification
→ Diff Review
→ Tracking Update
→ Ready For Review
```

绝不能变成：

```text
Formal Spec
→ giant prompt
→ massive generated patch
→ compile
→ done
```

---

# 374. Acceptance Criteria

本规格落地后必须满足：

1. Milestone / Work Unit / Batch 三层执行模型明确。
2. Batch ID 规则明确。
3. 单 Batch 有唯一 primary goal。
4. Scope / Non-Goals 必须显式。
5. Relevant Specs 必须显式。
6. Relevant Requirements 必须显式。
7. Hard Dependencies 必须显式。
8. Forbidden Shortcuts 必须显式。
9. Required Tests 必须显式。
10. Verification Commands 必须显式。
11. Completion Criteria 必须显式。
12. 开始前必须 inspect repository。
13. 不得假定 class/table/API 不存在。
14. 不得创建 duplicate authority。
15. 不得静默扩大 scope。
16. 测试与核心实现同 Work Unit。
17. 不得把所有测试拖到最后。
18. Flyway schema change 规则明确。
19. Applied migration 不得随意修改。
20. jOOQ regeneration 规则明确。
21. transaction boundary review 明确。
22. no network in DB transaction 保持。
23. concurrency trigger 明确。
24. idempotency trigger 明确。
25. time trigger 明确。
26. financial trigger 明确。
27. external-side-effect trigger 明确。
28. frontend mutation trigger 明确。
29. L1/L2/L3 verification 分层明确。
30. test failure classification 明确。
31. pre-existing failure 不得静默修正。
32. environment failure ≠ PASS。
33. flaky retry ≠ fixed。
34. test assertion 不得为 green 被削弱。
35. retry protocol 基于 root cause。
36. migration failure protocol 明确。
37. frontend type failure不得用 `any` 粗暴绕过。
38. batch output必须具体。
39. Verification NOT RUN 必须显式。
40. Deferred 必须有 ownership。
41. TODO/FIXME 规则明确。
42. Batch completion states 明确。
43. PARTIAL ≠ complete。
44. destructive Git cleanup 默认禁止。
45. user changes必须保护。
46. reviewable commit原则明确。
47. PROJECT_STATUS同步规则明确。
48. Work Unit Log同步规则明确。
49. multi-batch buildable-state规则明确。
50. Ready Queue规则明确。
51. Context freshness规则明确。
52. formal spec version freshness规则明确。
53. cross-batch contract freeze规则明确。
54. API change impact规则明确。
55. event change impact规则明确。
56. schema change impact规则明确。
57. financial formula高风险规则明确。
58. RuntimeRevision impact规则明确。
59. exchange gateway high-risk checks明确。
60. Live Safety P0规则明确。
61. AI tool hard-ceiling checks明确。
62. 14O shared interaction regression规则明确。
63. 14P Design System regression规则明确。
64. 14Q bundle/browser regression规则明确。
65. R0–R3风险分级明确。
66. R3 batch更小规则明确。
67. preflight checklist完整。
68. completion checklist完整。
69. backend Task Packet template完成。
70. frontend Task Packet template完成。
71. migration Task Packet template完成。
72. gateway Task Packet template完成。
73. financial Task Packet template完成。
74. AI Task Packet template完成。
75. acceptance Task Packet template完成。
76. development evidence ≠ release evidence明确。
77. secret handling规则明确。
78. deterministic test规则明确。
79. performance batch baseline规则明确。
80. refactor batch规则明确。
81. database backfill规则明确。
82. parallel ownership规则明确。
83. shared file conflict规则明确。
84. no hidden parallel forks明确。
85. dependency/toolchain upgrade规则明确。
86. partial batch preservation规则明确。
87. work-unit completion规则明确。
88. milestone acceptance仍需 review。
89. review focus按领域明确。
90. verification honesty规则明确。
91. no synthetic evidence规则明确。
92. implementation docs目录明确。
93. task prompt结构明确。
94. prompt必须包含 stop conditions。
95. prompt必须包含 forbidden shortcuts。
96. R3 batch例子完成。
97. Milestone Batch Plan定义完成。
98. replanning triggers定义完成。
99. M0–M16 batching guidance完成。
100. M16 no-feature-work rule完成。
101. validated candidate freeze规则明确。
102. production-sensitive stop conditions明确。
103. financial stop conditions明确。
104. data stop conditions明确。
105. frontend stop conditions明确。
106. AI stop conditions明确。
107. risk/deviation tracking规则明确。
108. anti-patterns明确。
109. layer-first anti-pattern明确。
110. scaffold-only progress不得冒充 functional progress。
111. generic CRUD/repository/command风险明确。
112. complexity S/M/L 与 no-XL默认规则明确。
113. circular batch dependency禁止。
114. superseded batch保留理由。
115. completion evidence按风险明确。
116. execution 15 steps完整。
117. diff hygiene规则明确。
118. deterministic generation规则明确。
119. dependency-change review规则明确。
120. API/repository/event测试最低要求明确。
121. no production credential test requirement。
122. E2E deterministic fixture规则明确。
123. observability同步规则明确。
124. stable reason/error code规则明确。
125. no aspirational docs规则明确。
126. examples覆盖 persistence/live/frontend/AI/acceptance。
127. Codex Completion Report模板完成。
128. Work Unit Completion Report模板完成。
129. Milestone Batch Plan模板完成。
130. Work Queue模板完成。
131. Required implementation docs定义完成。
132. QSP-15B requirements登记完成。
133. no workflow platform dependency明确。
134. initial PROJECT_STATUS示例完成。
135. AGENTS execution rules示例完成。

---

# 375. Final Constraint

Codex 实施必须始终遵循：

```text
One Bounded Goal
→ Exact Formal Specs
→ Exact Scope
→ Repository Inspection
→ Minimal Change
→ Tests
→ Verification
→ Diff Review
→ Tracking
→ Ready For Review
```

绝不：

```text
Huge Prompt
→ Huge Patch
→ Compile
→ Done
```

Task Packet 必须始终回答：

```text
What exactly am I implementing?
Which formal specs define it?
Which upstream contracts already exist?
Which files/areas should change?
Which areas must not change?
What invariants must remain true?
What shortcuts are forbidden?
What tests prove the behavior?
What verification must run?
When must I stop instead of guessing?
```

Batch 完成必须始终回答：

```text
What changed?
Why did it change?
Which requirements were addressed?
What tests were added?
What commands were actually run?
What failed during implementation?
What remains unverified?
What is deferred?
What is blocked?
Is this only READY_FOR_REVIEW, or truly accepted by an external review?
```

External side effect 必须始终：

```text
Identity
→ Persist
→ Side Effect
→ Observe
→ Recover / Reconcile
```

绝不：

```text
timeout
→ assume failure
→ create new economic action
```

Financial implementation 必须始终：

```text
BigDecimal
→ typed asset semantics
→ invariants
→ partial-state tests
→ concurrency tests
```

Frontend mutation 必须始终：

```text
Permission
→ Capability
→ Expected Revision
→ Idempotency-Key
→ Command Lifecycle
→ Authoritative Refresh
```

AI implementation 必须始终：

```text
Typed Research Context
→ Tool Policy
→ Budget
→ Hard Ceiling
→ Deterministic Validation
```

Acceptance implementation 必须始终：

```text
Requirement
→ Scenario Boundary
→ Exact Candidate
→ Assertions
→ Evidence
```

必须始终成立：

```text
ExecutionBatch
= bounded, reviewable, verifiable Codex implementation unit

TaskPacket
= exact execution contract for one Batch

BatchVerification
= executed evidence that the Batch satisfies its implementation scope

WorkUnit
= one bounded capability composed of one or more Batches

Milestone
= maturity boundary that requires externally reviewed Work Units and Exit Gates

QSP-15B
= protocol preventing Codex from converting a detailed architecture into uncontrolled large patches
```

只有当每一次 Codex 实施都能清楚回答：

```text
我现在只应该改什么？
我明确不应该改什么？
我为什么有权依赖这个上游接口？
我需要新增哪些测试？
我真的运行了哪些测试？
失败属于我的修改还是已有问题？
如果网络结果不确定，我应该恢复还是重试？
如果规格冲突，我应该继续猜还是停止？
如果只做了一半，我是否明确标记 PARTIAL？
如果代码写好了但验证没跑，我是否诚实写 NOT VERIFIED？
```

QSP 的实施过程才具备真正的可控性、可审查性和可恢复性。
