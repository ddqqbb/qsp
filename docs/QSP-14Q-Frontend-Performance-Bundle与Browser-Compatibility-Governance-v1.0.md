# QSP-14Q Frontend Performance / Bundle 与 Browser Compatibility Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Frontend Performance / Bundle Governance / Asset Delivery / Runtime Version Compatibility / Browser Compatibility / Long-Session Stability  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Vue Router / Element Plus / Apache ECharts / Vitest / Playwright  
> **Runtime**: Node.js 24 LTS（build） / Modern Browser（runtime）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Applies To**: QSP Operator Console 全部 Workspace  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md`
> - `QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md`
> - `QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md`
> - `QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md`

---

# 1. Objective

QSP Operator Console 会长期运行在交易 Operator 的浏览器中。

真实生产环境不会只有：

```text
npm run dev
→ page opens
→ test finishes
```

而会出现：

```text
浏览器Tab打开数小时甚至数天
Production刚部署了新前端
旧Tab仍然持有旧JavaScript
用户此时准备执行Live关键动作
动态import引用的旧chunk已经不存在
SSE重连后页面继续运行，但API Contract已经变化
ECharts路由反复进入退出造成内存增长
后台Tab持续处理高频行情导致CPU占用
Research页面把大型chart/vendor全部塞进initial bundle
浏览器自动缓存旧HTML却拿到新asset
浏览器拿到新HTML却部分asset来自旧release
某个依赖加入后initial bundle突然增加数百KB
某个Workspace一次渲染数千行记录
前端source map被公网静态服务器直接暴露
某个浏览器缺少必要API但页面仍允许关键production command
```

这些问题不会改变后端领域模型，却会直接影响：

```text
Operator能否准确看到当前状态
Operator是否操作了过期UI
关键按钮是否响应
实时状态是否持续同步
浏览器是否在长时间运行后失控
发布以后旧Tab是否安全
```

因此 14Q 正式建立：

```text
Source
→ Frontend Build Identity
→ Bundle Manifest
→ Content-Hashed Assets
→ Immutable Asset Delivery
→ Browser Load
→ Frontend Runtime Identity
→ API Compatibility Check
→ Workspace Lazy Loading
→ Long-Session Runtime
→ Performance / Compatibility Evidence
```

同时建立：

```text
Browser Support Policy
→ Feature Capability Detection
→ Compatibility State
→ Safe Read / Mutation Policy
→ Release Validation Evidence
```

核心原则：

> **Frontend Performance 的目标不是追求漂亮的 Lighthouse 分数，而是保证 Operator Console 在受支持浏览器、长时间会话、版本切换和大量运营数据下仍保持可预测、可恢复、不会因旧资源或性能退化而误导生产操作。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Fast
≠ Correct

Small Bundle
≠ Correct Bundle

Performance PASS
≠ Functional PASS

Performance PASS
≠ Accessibility PASS

Performance PASS
≠ Production Readiness

Bundle Size
≠ Runtime Performance

Runtime Performance
≠ Backend Performance

Frontend Loaded
≠ Frontend Current

Frontend Current
≠ API Compatible

API Compatible
≠ User Authorized

Browser Supported
≠ User Authorized

Browser Unsupported
≠ Identity Invalid

Browser Version
≠ Security Permission

Feature Available
≠ Feature Authorized

Chunk Loaded
≠ Workspace Synchronized

ChunkLoadError
≠ Business Failure

Old Browser Tab
≠ Safe Production Context

New Deployment
≠ Old Tab Automatically Updated

Page Reload
≠ Safe Command Recovery

Hard Reload
≠ Command Cancellation

Cache Hit
≠ Correct Version

Asset Tag
≠ Asset Digest

Filename Hash
≠ Release Approval

Source Map
≠ Runtime Requirement

Service Worker
≠ Required Cache Strategy

Prefetch
≠ Required Load

Preload
≠ Business Priority

Lazy Load
≠ Permission Boundary

Route Split
≠ Security Boundary

Tree Shaking
≠ Dependency Governance

SBOM
≠ Bundle Report

Browser Engine Test
≠ Exact Vendor Browser Certification

Playwright WebKit
≠ Safari Certification

Chromium Test
≠ Edge Certification

Web Vitals
≠ Operator Workflow Correctness

Long Task
≠ Backend Incident

Memory Growth
≠ Memory Leak By Definition

Browser Online
≠ API Reachable

Client Telemetry
≠ Business Audit

Frontend Cache
≠ Source Of Truth
```

---

# 3. Core Invariants

必须永久成立：

```text
production frontend
must have immutable FrontendBuildIdentity

production frontend
must use content-hashed static assets

HTML entrypoint
must not be cached as immutable

content-hashed assets
should be cacheable as immutable

frontend build
must produce a machine-readable bundle manifest

frontend build
must produce bundle-size evidence

frontend build
must bind exact source revision

frontend build
must bind exact dependency lock/resolution

frontend build
must not load production JavaScript from arbitrary CDN

frontend build
must not rely on runtime remote code

frontend build
must not expose public production source maps by default

workspace routes
must be lazy-loadable where practical

heavy chart/research code
must not inflate unrelated critical routes

bundle regression
must be visible in CI

budget breach
must not be silently ignored

old frontend runtime
must be detectable

frontend/backend compatibility
must be explicit

incompatible frontend
must not perform production-sensitive mutations

chunk version mismatch
must not become mutation retry

automatic page reload
must not occur while command outcome is UNKNOWN

automatic page reload
must not discard dirty critical forms

browser support
must be based on maintained compatibility policy

feature capability
must be detected explicitly where needed

unsupported browser
must not be treated as authorization failure

unsupported critical feature
must fail closed for affected production mutation UX

browser sniffing
must not be used as business authority

long-running tab
must clean up subscriptions/timers/chart instances

hidden tab
must reduce unnecessary rendering where possible

large collections
must use server pagination / bounded DOM

high-frequency data
must use bounded buffering / rendering

client performance telemetry
must not contain secrets or high-cardinality business IDs

frontend performance optimization
must not alter authoritative trading calculations
```

---

# 4. Scope

本规格定义：

```text
FrontendBuildIdentity
Frontend Bundle Manifest
Route-Level Code Splitting
Vendor / Workspace Chunk Strategy
Tree Shaking
Element Plus Import Governance
ECharts Modular Import Governance
Bundle Performance Budgets
CI Bundle Regression Gate
Static Asset Cache Policy
HTML Cache Policy
Frontend Version Detection
Old-Tab Detection
ChunkLoadError Recovery
Frontend / Backend API Compatibility
Browser Support Matrix
Feature Detection
Unsupported Browser UX
Polyfill Governance
Runtime Performance Measurement
Client Telemetry
Long-Session Stability
Memory Leak Prevention
Hidden-Tab Performance
Large Table / Chart Performance
Source Map Governance
Font / Third-Party Asset Governance
Performance Test Profiles
Cross-Browser Test Matrix
Release Evidence
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
legacy Internet Explorer support
EdgeHTML support
arbitrary old-browser polyfill bundle
PWA
offline-first application
Service Worker application cache
background mutation queue
runtime module federation
remote micro-frontend loading
third-party CDN JavaScript
browser extension
native desktop shell
native mobile app
client-side strategy engine
browser-side financial authority
automatic browser update
automatic hard reload during critical workflow
generic frontend APM SaaS requirement
```

---

# 6. Frontend Build Identity

正式定义：

```text
FrontendBuildIdentity
├── frontendBuildId
├── sourceRevision
├── sourceTreeState
├── builtAt
├── nodeVersion
├── packageManager
├── lockfileHash
├── viteVersion
├── typescriptVersion
├── vueVersion
├── bundleManifestHash
├── entryAssetDigest
├── cssAssetDigest
└── buildIdentityHash
```

---

# 7. Build Identity Is Embedded

Frontend production build必须能在 runtime读取：

```text
frontendBuildId
sourceRevision
buildIdentityHash
```

---

# 8. Safe Exposure

这些属于：

```text
build metadata
```

不得包含：

```text
secret
token
repository credential
private path
CI credential
```

---

# 9. Runtime Frontend Identity

建议：

```ts
interface FrontendRuntimeIdentity {
  frontendBuildId: string;
  sourceRevision: string;
  buildIdentityHash: string;
  loadedAt: string;
}
```

---

# 10. App Shell Visibility

System / About / Runtime diagnostics可显示：

```text
Frontend Build ID
Source Revision
Loaded At
Compatibility State
```

---

# 11. Source Revision Is Not Build Identity

同一 source revision：

可能因为：

```text
dependency resolution
toolchain
build input
```

不同而产生不同 BuildIdentity。

---

# 12. Bundle Manifest

Production build必须生成：

```text
qsp-frontend-bundle-manifest.json
```

---

# 13. Bundle Manifest Content

至少：

```text
FrontendBuildIdentity
entry assets
route chunks
vendor chunks
CSS assets
asset sizes
gzip sizes
brotli sizes if measured
dynamic import relations
chunk hashes
generatedAt
manifestHash
```

---

# 14. No Source Content

Bundle Manifest不能包含：

```text
source code
source map content
secret
```

---

# 15. Bundle Report

CI生成：

```text
qsp-frontend-bundle-report.json
```

至少：

```text
initial JS
initial CSS
largest chunk
workspace chunks
chart-related chunks
UI-framework chunks
dependency contributors
budget results
baseline delta
```

---

# 16. Report Is Evidence

可进入：

```text
12L performance evidence
13D RC-PERFORMANCE
14M EvidenceRecord
```

---

# 17. Bundle Strategy

目标：

```text
small stable shell
+
workspace lazy chunks
+
bounded shared vendors
```

---

# 18. Route-Level Lazy Loading

Vue Router Workspace必须优先：

```ts
() => import(...)
```

---

# 19. Top-Level Workspace Split

至少按：

```text
overview
market
trading
strategy
research
operations
governance
system
```

进行 route chunking。

---

# 20. Heavy Sub-Workspace Split

以下建议进一步 lazy：

```text
ECharts-heavy views
Research result explorers
Backtest chart views
Evidence pack detail
SBOM dependency explorer
large audit viewers
```

---

# 21. No Permission Reliance

Lazy route：

```text
does not create security boundary
```

Backend仍授权。

---

# 22. Shared Vendor Strategy

允许稳定 vendor chunks：

```text
vue/router/pinia
Element Plus
ECharts
shared utility
```

但不强制一个巨大：

```text
vendor.js
```

---

# 23. Avoid Mega Vendor

如果一个 shared vendor chunk使：

```text
Overview
```

加载不相关 Research/ECharts能力，

必须重新拆分。

---

# 24. Vue Runtime

Production不得出现多个 Vue runtime副本。

---

# 25. Pinia / Router

同样应避免 duplicate version。

---

# 26. Element Plus

必须采用：

```text
按需组件 / 按需样式
```

或构建工具能证明 tree-shaking生效的方式。

---

# 27. No Full UI Import By Default

禁止无评估：

```ts
import ElementPlus from 'element-plus'
```

把全部组件引入 initial bundle。

---

# 28. Element Plus Exception

若实际测量证明：

```text
full import
```

反而更稳定/更小或工程成本显著更低，

必须通过 bundle evidence正式调整，

不能随意。

---

# 29. ECharts

必须优先使用：

```text
modular imports
```

例如按需：

```text
CandlestickChart
LineChart
BarChart
GridComponent
TooltipComponent
LegendComponent
DataZoomComponent
CanvasRenderer
```

---

# 30. No Full ECharts Default

禁止无证据：

```ts
import * as echarts from 'echarts'
```

用于全应用。

---

# 31. Chart Lazy Boundary

不含 Chart 的页面：

不应因为公共入口而加载完整 ECharts。

---

# 32. Research Dependency Isolation

Research-only dependency：

不得无理由进入：

```text
Trading critical path
```

---

# 33. Dynamic Import Safety

禁止：

```ts
import(userControlledString)
```

---

# 34. Dynamic Import Registry

如果需要：

使用：

```text
static route/component registry
```

---

# 35. Bundle Budgets

V1使用：

```text
absolute budget
+
baseline regression budget
```

双约束。

---

# 36. Budget Configuration

必须存：

```text
unm/config/frontend-performance-budget.json
```

而不是散落 CI script。

---

# 37. Initial Default Budgets

建议初始值：

```text
initialJavaScriptGzipBytes <= 350 KiB
initialCssGzipBytes <= 120 KiB
largestSingleAsyncChunkGzipBytes <= 700 KiB
standardWorkspaceAsyncChunkGzipBytes <= 400 KiB
heavyVisualizationWorkspaceChunkGzipBytes <= 600 KiB
```

---

# 38. Budget Is Governance Policy

上述为 V1初始工程阈值。

如果实际 baseline需要调整：

必须：

```text
measure
→ explain
→ update budget config
→ review
```

不能：

```text
CI failed
→ increase limit silently
```

---

# 39. Initial Bundle Definition

必须明确：

```text
HTML entry
+ eagerly loaded JS
+ eagerly loaded CSS
```

---

# 40. Async Chunk Budget

按：

```text
compressed transfer size
```

评估。

---

# 41. Baseline Regression Budget

建议：

```text
critical bundle metric
must not regress > 10%
```

除非有批准的 performance impact reason。

---

# 42. Tiny Baseline Guard

对于很小 chunk：

不能只依赖百分比，

需 absolute delta threshold。

---

# 43. Budget Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 44. No Warning-Only For Required Gate

RC-required budget超限：

必须：

```text
FAIL
```

---

# 45. Bundle Attribution

失败时必须能看到：

```text
which dependency/chunk caused delta
```

---

# 46. Build Warning

Vite/Rollup large chunk warning：

不得成为唯一 budget机制。

---

# 47. Tree Shaking

CI应检测：

```text
unexpected full-library inclusion
```

至少通过 bundle report。

---

# 48. Dead Code

生产 bundle应：

```text
minified
tree-shaken
dev-only code removed
```

---

# 49. Acceptance / Dev Support Code

生产 frontend bundle不得包含：

```text
test fixtures
mock API
acceptance failpoint controls
dev static auth controls
```

---

# 50. Source Maps

Production默认：

```text
not publicly served
```

---

# 51. Hidden Source Maps

如果需要错误诊断：

可以生成：

```text
hidden/private source maps
```

并由受控 artifact storage保存。

---

# 52. No Public `.map` By Default

静态服务器生产配置：

不能直接暴露。

---

# 53. Source Map Security

Source map artifact：

需要：

```text
release binding
access control
retention
```

---

# 54. Third-Party Runtime Scripts

禁止：

```html
<script src="https://random-cdn/...">
```

生产核心 UI。

---

# 55. Runtime Remote Code

禁止：

```text
remote module federation
remote eval
download-and-execute plugin JavaScript
```

V1。

---

# 56. CSP Compatibility

Bundle必须与 12B CSP兼容。

---

# 57. `eval` / `new Function`

Production code不得依赖：

```text
unsafe-eval
```

---

# 58. Inline Scripts

遵 CSP nonce/hash策略。

优先避免不必要 inline executable script。

---

# 59. Fonts

V1优先：

```text
system font stack
```

---

# 60. No Remote Font Requirement

避免：

```text
runtime Google Fonts / third-party font CDN
```

---

# 61. Icons

优先：

```text
bundled icon assets/components
```

---

# 62. Static Asset Identity

所有 production JS/CSS/image资产：

使用：

```text
content hash filename
```

---

# 63. HTML Cache Policy

`index.html`：

推荐：

```text
Cache-Control: no-cache
```

或等效：

```text
must-revalidate
```

---

# 64. Hashed Asset Cache Policy

推荐：

```text
Cache-Control: public, max-age=31536000, immutable
```

在部署拓扑允许时。

---

# 65. Cache Policy Is Deployment Contract

必须与 12E部署配置一致。

---

# 66. Atomic Asset Deployment

新 release：

必须确保：

```text
new index.html
```

引用的 hashed assets已可用。

---

# 67. Old Asset Retention

部署切换后应在 bounded window保留旧 hashed assets，

支持：

```text
old loaded tab
→ later lazy-load old route chunk
```

---

# 68. Why

如果部署瞬间删除旧 chunks：

旧Tab进入新 route时会：

```text
ChunkLoadError
```

---

# 69. Old Asset Retention Policy

必须由 deployment policy定义。

建议至少覆盖：

```text
maximum expected operator tab lifetime
or explicit old-tab reload strategy
```

---

# 70. Retention Is Bounded

不能无限保存所有 frontend assets。

---

# 71. Frontend Version Discovery

必须存在安全 read-only机制：

例如：

```text
/api/v1/system/frontend-compatibility
```

或：

```text
/version.json
```

由正式实现选择。

---

# 72. Version Discovery Response

至少：

```text
currentFrontendBuildId
expectedApiMajor
minimumCompatibleFrontendBuild nullable
deploymentGeneration
publishedAt
```

不得含 secret。

---

# 73. Loaded Build vs Current Build

Frontend维护：

```text
loadedFrontendBuildId
```

并周期性/事件驱动检查：

```text
currentFrontendBuildId
```

---

# 74. Frontend Currency State

建议：

```text
CURRENT
OUTDATED_COMPATIBLE
OUTDATED_RELOAD_RECOMMENDED
INCOMPATIBLE
UNKNOWN
```

---

# 75. CURRENT

loaded build：

```text
matches current deployed build
```

---

# 76. OUTDATED_COMPATIBLE

旧UI仍：

```text
API-compatible
```

但有新 release。

---

# 77. OUTDATED_RELOAD_RECOMMENDED

建议刷新，

但当前 workflow仍可安全观察。

---

# 78. INCOMPATIBLE

当前 frontend不再满足：

```text
API compatibility / required capability
```

---

# 79. UNKNOWN

无法验证。

---

# 80. Production-Sensitive Mutation

当：

```text
frontend compatibility = INCOMPATIBLE
```

必须：

```text
disabled / blocked
```

---

# 81. Compatibility UNKNOWN

对 production-critical mutation：

默认：

```text
fail closed
```

---

# 82. Read-Only Observation

如果安全：

可继续显示：

```text
existing data
```

但必须 stale/compatibility banner。

---

# 83. Old Tab Banner

至少：

```text
A newer QSP frontend is available.
```

并说明：

```text
Reload recommended / required
```

---

# 84. No Surprise Auto Reload

默认：

```text
do not auto hard-reload
```

---

# 85. Hard Reload Blockers

以下存在时：

不能自动 reload：

```text
dirty critical form
UNKNOWN_OUTCOME command
unreconciled production command state
local unsaved research text if no persisted draft
```

---

# 86. Safe Reload Action

用户点击 Reload 前：

必须检查：

```text
dirty form
pending/unknown command observation
```

---

# 87. PENDING Server Workflow

可 reload，

如果：

```text
workflow can be rediscovered by backend reference
```

---

# 88. UNKNOWN Command

优先：

```text
resolve authoritative outcome
```

再 reload。

---

# 89. Reload ≠ Cancel

明确：

```text
reloading browser
does not cancel server-side workflow
```

---

# 90. ChunkLoadError

必须作为专门错误类型处理。

---

# 91. ChunkLoadError Causes

可能：

```text
new deployment removed old chunk
transient network failure
proxy/cache inconsistency
corrupt asset
```

---

# 92. ChunkLoadError Recovery

标准：

```text
detect
→ check current frontend build
→ determine version mismatch
→ safe reload prompt
```

---

# 93. No Mutation Retry

ChunkLoadError不能：

```text
repeat last POST
```

---

# 94. No Infinite Reload Loop

必须记录：

```text
reloadAttempt marker
```

如果 reload后仍失败：

显示：

```text
fatal asset compatibility error
```

---

# 95. Frontend / API Compatibility

API major：

```text
/api/v1
```

稳定。

---

# 96. Frontend Compatibility Contract

Frontend build声明：

```text
supportedApiMajor
supportedContractRevisionRange if needed
```

---

# 97. Backend Compatibility Projection

Backend返回：

```text
currentApiMajor
contractRevision
compatibilityState
reasonCodes
```

---

# 98. No Semver Guess

Frontend不得仅凭：

```text
appVersion string comparison
```

决定 compatibility。

---

# 99. Unknown Enum Compatibility

复用 14P：

```text
unrecognized enum
→ safe unsupported-state
```

---

# 100. Breaking API Change

必须走：

```text
12I versioning governance
```

不是靠 frontend workaround。

---

# 101. Browser Support Policy

正式 policy artifact：

```text
unm/config/browser-support-policy.json
```

---

# 102. V1 Browser Support Model

采用：

```text
modern evergreen desktop browsers
```

---

# 103. Tier A

建议：

```text
Chrome current + previous stable major
Edge current + previous stable major
```

---

# 104. Tier B

建议：

```text
Firefox current + previous stable major
Safari current + previous major on supported macOS
```

---

# 105. Release-Time Resolution

具体 version numbers：

在每个 release validation时解析并记录。

---

# 106. No Permanent Numeric Versions In Spec

因为浏览器快速演进。

---

# 107. Unsupported

明确不支持：

```text
Internet Explorer
EdgeHTML
obsolete embedded WebViews
legacy Android browsers
```

---

# 108. Mobile Browsers

V1：

```text
not a primary production-operation target
```

可有 read-only best effort，

不构成正式 critical workflow支持承诺。

---

# 109. Playwright Engines

CI至少：

```text
Chromium
Firefox
WebKit
```

---

# 110. Engine Test ≠ Vendor Certification

必须固定：

```text
Playwright WebKit
≠ exact Safari production certification
```

---

# 111. Edge

Chromium engine测试能覆盖大量 compatibility，

但不等于：

```text
all Edge enterprise policy behaviors
```

---

# 112. Browser Support Matrix Evidence

每个 RC记录：

```text
browser policy version
tested engines/versions
test result
known exceptions
```

---

# 113. Browser Detection

优先：

```text
feature detection
```

---

# 114. User-Agent Detection

只用于：

```text
support diagnostics / display
```

不能用于业务 authorization。

---

# 115. Required Browser Capabilities

至少评估：

```text
ES modules
fetch
AbortController
History API
URL / URLSearchParams
CSS Custom Properties
ResizeObserver
Intl.NumberFormat
Intl.DateTimeFormat
crypto.getRandomValues
SSE transport capability required by chosen implementation
```

---

# 116. `crypto.randomUUID`

如果使用：

必须有：

```text
secure fallback based on crypto.getRandomValues
```

或受支持浏览器 policy确保存在。

---

# 117. No Weak Random Idempotency Key

禁止：

```ts
Math.random()
```

用于 Idempotency-Key / correlation identity。

---

# 118. Feature Capability State

建议：

```text
SUPPORTED
DEGRADED
UNSUPPORTED
UNKNOWN
```

---

# 119. Missing Non-Critical Feature

可以：

```text
degraded presentation
```

例如某些 visualization enhancement。

---

# 120. Missing Critical Feature

例如：

```text
secure random
required realtime transport
safe fetch/abort semantics
```

相关 production-critical mutation UX：

```text
blocked
```

---

# 121. Browser Unsupported ≠ Unauthorized

错误页/横幅必须分别表达。

---

# 122. Browser Unsupported Does Not Change Backend Role

---

# 123. Compatibility Page

System runtime/diagnostics可显示：

```text
Browser
Engine
Version
Frontend Build
Compatibility
Required Features
Missing Features
```

只作为 client diagnostics。

---

# 124. Browser Data Privacy

只收集：

```text
coarse browser/engine/version
```

用于支持和质量。

不做 fingerprinting。

---

# 125. Polyfill Governance

仅允许：

```text
explicit required capability
```

对应的 bounded polyfill。

---

# 126. No Global Legacy Polyfill Bundle

---

# 127. Polyfill Must Be Bundled

不得从 runtime third-party CDN下载。

---

# 128. Polyfill Supply Chain

进入：

```text
package lock
SBOM
bundle report
```

---

# 129. Build Target

Vite build target必须和：

```text
browser-support-policy.json
```

一致。

---

# 130. Browserslist / Target Governance

如使用 Browserslist：

配置必须纳入 source control。

---

# 131. CSS Compatibility

优先现代标准 CSS。

如果需要 prefix：

通过 build tooling集中处理。

---

# 132. No Browser-Specific Workspace Fork

禁止：

```text
TradingPageChrome.vue
TradingPageSafari.vue
```

除非正式 compatibility exception。

---

# 133. Runtime Performance Metrics

前端可采集：

```text
navigation timing
route load timing
API latency
chunk load timing
long task count/duration
render timing
SSE reconnect count
resync count
memory proxy metrics where supported
```

---

# 134. Web Vitals

可采集：

```text
LCP
INP
CLS
```

作为用户体验指标。

---

# 135. Web Vitals Are Not Business Gate Alone

---

# 136. Client Performance Context

必须绑定：

```text
frontendBuildId
route class
browser engine/version bucket
environment class
```

---

# 137. No Business IDs As Metric Labels

禁止：

```text
orderId
positionId
principalId
strategyVersionId
```

作为 metric label。

---

# 138. Route Labels

使用：

```text
route template
```

例如：

```text
/trading/orders/:orderId
```

而不是具体ID。

---

# 139. Client Timing Authority

用于：

```text
UX performance
```

不是 server clock/business timing authority。

---

# 140. PerformanceObserver

可使用：

```text
feature-detected
```

不存在时：

```text
degrade gracefully
```

---

# 141. No Production Error From Missing Perf API

---

# 142. Runtime Performance Budgets

V1定义 reference targets，

由：

```text
unm/config/frontend-runtime-performance-policy.json
```

管理。

---

# 143. Reference Metrics

至少：

```text
app shell usable time
workspace route load time
interaction feedback latency
long task threshold
table render time
chart render time
memory growth over route cycles
```

---

# 144. Default UX Targets

建议开发目标：

```text
local interaction acknowledgement <= 100 ms
no continuous main-thread blocking > 1 s
route change should provide visible progress <= 100 ms
```

这些属于 UX presentation目标，

不是网络业务完成时间。

---

# 145. Network-Dependent Completion

不能把：

```text
backend command completion
```

要求压到100ms。

---

# 146. Reference Test Profiles

至少：

```text
CI_DESKTOP
DEGRADED_DESKTOP
LONG_SESSION
```

---

# 147. `CI_DESKTOP`

固定：

```text
browser engine
viewport
CPU environment
test data
```

用于 regression。

---

# 148. `DEGRADED_DESKTOP`

使用正式配置：

```text
CPU slowdown
network latency/bandwidth
```

验证：

```text
loading/stale/progress UX
```

---

# 149. No Hardcoded Profile In Tests

profile config：

```text
unm/config/frontend-performance-profiles.json
```

---

# 150. `LONG_SESSION`

用于：

```text
subscriptions
chart lifecycle
timer lifecycle
memory stability
```

---

# 151. Long Session V1

建议：

```text
2-hour automated/nightly soak
```

并支持更长 manual/release test。

---

# 152. PR Gate

不要求每个 PR运行2小时。

---

# 153. Long-Session Acceptance

必须验证：

```text
no unbounded subscription growth
no unbounded timer growth
no unbounded chart instance growth
no uncontrolled event buffer growth
no continuous CPU spin
```

---

# 154. Memory Growth

不能只设：

```text
absolute MB
```

跨浏览器比较。

应结合：

```text
baseline
repeated route cycles
heap trend where supported
object/subscription counts
```

---

# 155. Memory Leak Evidence

至少包括：

```text
route-cycle count
start snapshot
end snapshot
retained subscription count
retained chart count
timer count
trend
```

---

# 156. ECharts Lifecycle

必须：

```text
init once per component lifecycle
ResizeObserver bounded
dispose on unmount
remove listeners
```

---

# 157. Chart Instance In Pinia

禁止。

---

# 158. DOM References In Global Store

默认禁止。

---

# 159. EventSource / Realtime Lifecycle

复用 14O：

```text
shared manager
bounded ownership
```

---

# 160. No One-SSE-Per-Widget

---

# 161. Polling Lifecycle

必须：

```text
stop on dispose/final state
```

---

# 162. Timers

统一可清理。

---

# 163. Hidden Tab Performance

当：

```text
document.hidden
```

时：

可以降低：

```text
chart redraw rate
non-critical polling
visual animation
```

---

# 164. Hidden Tab Does Not Pause Authority

服务端 workflow继续。

---

# 165. Resume

参考 14O：

```text
freshness check
REST resync
```

---

# 166. Request Deduplication

相同 read-only query短时间重复：

可以合并/复用 in-flight request。

---

# 167. Mutation Deduplication

不能靠 read-query dedupe机制。

mutation使用：

```text
Idempotency-Key
```

---

# 168. Large Tables

优先：

```text
server cursor pagination
```

---

# 169. DOM Row Bound

不应一次性渲染：

```text
tens of thousands
```

运营记录。

---

# 170. Client Virtualization

只有在业务确实需要单页大量行时引入。

---

# 171. Virtualization ≠ Pagination

两者语义不同。

---

# 172. Table Benchmark

至少测试：

```text
typical page size
maximum supported page size
expanded rows
action columns
```

---

# 173. Table Page Size

由 API/UI policy限定。

不能提供：

```text
Show 100000
```

---

# 174. Search

使用：

```text
debounce
AbortController
server filtering
```

---

# 175. Search Results

不得一次把全库拉到前端过滤。

---

# 176. Large JSON

API应：

```text
bounded
paged
summary/detail split
```

Frontend不得要求：

```text
load all then hide
```

---

# 177. Chart Point Volume

可视数据量达到 threshold后：

```text
presentation downsampling / aggregation
```

遵 14P。

---

# 178. Chart Threshold

配置：

```text
visualization performance policy
```

不散落 magic number。

---

# 179. Worker

Web Worker可用于：

```text
presentation-only heavy transformation
```

如果确有 profiling证据。

---

# 180. Worker Cannot Become Business Authority

---

# 181. No Premature Worker

V1不因为“可能快”就引入。

---

# 182. JSON Parsing Cost

超大 payload：

应先优化 API：

```text
pagination / summary
```

而不是立即上 worker。

---

# 183. Vue Reactivity

大型 immutable dataset：

可使用：

```text
shallowRef
markRaw
```

等性能策略。

---

# 184. No Deep Reactive Chart Library Objects

ECharts实例不应深度 reactive。

---

# 185. Computed Complexity

高频 computed必须 profile。

---

# 186. Watchers

禁止：

```text
deep watch giant object
```

作为通用状态同步方案。

---

# 187. Rendering Keys

列表：

使用稳定 business ID。

---

# 188. No Array Index Key For Mutable Operational Lists

---

# 189. Image Assets

V1 Operator Console应尽量少使用大图片。

---

# 190. Icons

SVG/component优先。

---

# 191. Image Compression

如有截图/diagram：

纳入 asset budget。

---

# 192. Browser Cache

Runtime API response：

遵 backend Cache-Control。

---

# 193. No Browser Cache For Sensitive Command Response

---

# 194. Sensitive GET

按 API policy：

```text
no-store
```

如果包含敏感数据。

---

# 195. Static Asset Cache ≠ API Cache

---

# 196. Service Worker

V1明确：

```text
not used
```

---

# 197. Why No Service Worker

减少：

```text
stale UI shell
offline command ambiguity
cache invalidation complexity
```

---

# 198. Future Service Worker

必须单独规格。

---

# 199. Frontend Deployment Compatibility

新 backend部署时：

必须确认：

```text
currently served frontend
new frontend
old loaded frontend within grace window
```

与 API contract兼容策略。

---

# 200. Rolling Compatibility

如果部署不是原子同时切换前后端：

需要：

```text
bounded backward/forward compatibility window
```

---

# 201. No Undefined Mixed Version

---

# 202. Frontend Compatibility Matrix

Release handoff必须包含：

```text
FrontendBuild
BackendRelease
API Major
Contract Revision
Compatibility
Grace Window
```

---

# 203. Asset 404

Content-hashed asset 404：

必须：

```text
telemetry
version check
safe recovery prompt
```

---

# 204. Asset Integrity Failure

如果 hash/manifest mismatch：

```text
fatal frontend integrity state
```

production-sensitive mutations：

```text
blocked
```

---

# 205. No Silent Asset Fallback

不要从：

```text
unversioned generic app.js
```

fallback。

---

# 206. HTML / Asset Mixed Version

通过 build marker检测。

---

# 207. Runtime Build Marker

HTML与JS入口应共享：

```text
frontendBuildId
```

---

# 208. Mismatch

如果：

```text
HTML build ID != loaded JS build ID
```

进入：

```text
INCOMPATIBLE / asset mismatch
```

---

# 209. Client Telemetry

至少允许：

```text
frontend build
route template
browser engine
performance metric
chunk load failure
runtime JS error class
SSE reconnect
resync
asset mismatch
```

---

# 210. Telemetry Security

不得包含：

```text
secret
token
full URL query with IDs/secrets
request body
order details as labels
strategy config content
AI prompt content
```

---

# 211. Error Stack

生产 telemetry如记录 stack：

必须：

```text
sanitized
source-map processed in controlled environment
```

---

# 212. Public Console Stack

用户界面不显示完整 stack。

---

# 213. Frontend Error Rate

可作为：

```text
operational SLI
```

但不是 Live readiness单独 authority。

---

# 214. Performance Alerts

例如：

```text
chunk load failure spike
JS fatal error spike
```

可进入 Observability/Incident。

---

# 215. Alert ≠ Auto Rollback

---

# 216. Performance Regression

Release gate：

可阻止新 release。

---

# 217. Existing Production Regression

Incident response按 12D/12E。

---

# 218. Cross-Browser Functional Matrix

至少在：

```text
Chromium
Firefox
WebKit
```

运行关键 frontend E2E子集。

---

# 219. Critical Cross-Browser Scenarios

至少：

```text
login/session bootstrap mock
navigation
environment identity
portfolio/trading read
critical confirmation
409 conflict
SSE reconnect/resync
chart render
UTC/time formatting
decimal formatting
file/download safe path if applicable
```

---

# 220. Browser-Specific E2E

不能只跑：

```text
homepage loads
```

---

# 221. Mutation E2E

Acceptance环境：

可验证：

```text
Idempotency-Key
Conflict
Unknown outcome
```

---

# 222. Safari / WebKit Note

如果实际生产声明支持 Safari：

Release acceptance应补充：

```text
real Safari smoke evidence
```

在可用测试基础设施中。

---

# 223. Chrome / Edge Note

如果企业只使用 Edge：

仍需：

```text
real Edge production-like smoke
```

进入 release evidence。

---

# 224. Browser Policy Is Configurable

无需修改业务代码即可：

```text
update support matrix
```

---

# 225. Unsupported Browser UX

Banner：

```text
This browser is outside the supported QSP production matrix.
```

---

# 226. Must Show

至少：

```text
detected browser/engine
support status
required action
read-only availability
critical mutation availability
```

---

# 227. No Shame Language

使用中性技术说明。

---

# 228. Feature Missing UX

例如：

```text
Secure random capability unavailable.
Production mutation is disabled in this browser.
```

---

# 229. Backend Still Authoritative

即使前端禁用：

backend仍必须校验。

---

# 230. Browser Upgrade Link

如提供：

必须：

```text
admin-configured / allowlisted documentation link
```

不直接跳任意外部站点。

---

# 231. Client Capability Model

建议：

```ts
interface ClientCapabilityView {
  browserSupportState: 'SUPPORTED' | 'DEGRADED' | 'UNSUPPORTED' | 'UNKNOWN';
  frontendCurrencyState:
    | 'CURRENT'
    | 'OUTDATED_COMPATIBLE'
    | 'OUTDATED_RELOAD_RECOMMENDED'
    | 'INCOMPATIBLE'
    | 'UNKNOWN';
  apiCompatibilityState: 'COMPATIBLE' | 'INCOMPATIBLE' | 'UNKNOWN';
  features: Record<string, 'SUPPORTED' | 'DEGRADED' | 'UNSUPPORTED' | 'UNKNOWN'>;
  blockers: string[];
}
```

---

# 232. Production Capability

App Shell可以派生：

```text
clientMutationCapability
```

但：

```text
UX-only
```

Backend仍 authority。

---

# 233. No Business Capability Merge

不要把：

```text
browser capability
+
user permission
+
risk readiness
```

合成一个 opaque boolean。

---

# 234. Explain Blocker

必须可说明：

```text
browser unsupported
frontend outdated
API incompatible
permission denied
business capability blocked
```

各自原因。

---

# 235. Performance Build Scripts

建议：

```text
unm/scripts/
├── build-bundle-report.mjs
├── check-bundle-budget.mjs
├── check-browser-policy.mjs
├── build-frontend-identity.mjs
└── verify-dist-integrity.mjs
```

---

# 236. No Hidden Custom Magic

Scripts必须：

```text
documented
deterministic
tested
```

---

# 237. Dist Integrity

Build后验证：

```text
manifest references exist
hashes match
no unexpected .map public artifact
no dev mock/failpoint asset
no source secret pattern
```

---

# 238. Production Build Command

应固定：

```text
npm ci
npm run build
npm run verify:dist
```

或项目选定 package manager的等价命令。

---

# 239. Package Manager

一旦选定：

必须统一。

---

# 240. Lockfile

CI production build：

必须使用：

```text
frozen/exact lockfile
```

---

# 241. No Floating Install

禁止 release pipeline：

```text
npm install
```

导致 lock变化。

---

# 242. Dependency Duplication Report

Bundle report应能识别：

```text
duplicate large dependency versions
```

---

# 243. Duplicate Dependency

不一定自动 FAIL，

但大体积/核心运行时 duplicate应 review。

---

# 244. Bundle Analysis Artifact

不能包含：

```text
source code body
```

只需 module identifiers / sizes。

---

# 245. Module Path Sanitization

不泄露：

```text
CI private absolute paths
```

---

# 246. RC Validation Stage

14M `RC-FRONTEND-QUALITY` / `RC-PERFORMANCE` 至少引用：

```text
bundle budget
cross-browser
runtime perf
visual/accessibility
long-session policy result where required
```

---

# 247. Evidence Applicability

Frontend performance evidence绑定：

```text
frontendBuildId
artifact digest
browser policy
test profile
route/scenario
```

---

# 248. New Frontend Digest

旧 bundle/performance evidence默认：

```text
not directly applicable
```

除非 formal reuse policy允许。

---

# 249. Browser Policy Change

旧 compatibility evidence：

需要重新评估。

---

# 250. Performance Policy Change

同理。

---

# 251. Route Addition

Change impact分析：

```text
bundle
navigation
cross-browser
performance
```

---

# 252. Dependency Addition

Change impact分析：

```text
bundle size
SBOM
license
vulnerability
browser compatibility
```

---

# 253. ECharts Upgrade

必须：

```text
bundle
chart regression
accessibility
browser matrix
```

---

# 254. Element Plus Upgrade

必须：

```text
bundle
visual regression
keyboard/focus
browser matrix
```

---

# 255. Vue / Vite Upgrade

必须：

```text
full frontend quality + bundle + browser compatibility
```

---

# 256. Runtime Compatibility Store

建议：

```text
clientCompatibilityStore
```

维护：

```text
frontend identity
current deployed build
API compatibility
browser support
feature capabilities
reload required
```

---

# 257. No Giant Store

不包含：

```text
all business state
```

---

# 258. App Bootstrap

标准：

```text
load embedded FrontendBuildIdentity
→ initialize session/environment
→ query API compatibility
→ evaluate browser/features
→ start app shell
```

---

# 259. Bootstrap Failure

如果 compatibility API不可用：

可加载：

```text
read-only shell/error state
```

但 production-critical mutation：

```text
blocked
```

---

# 260. Bootstrap Does Not Delay Basic Error UI

---

# 261. Compatibility Check Cache

短期内可缓存，

但：

```text
deployment generation change
```

必须刷新。

---

# 262. SSE Deployment Event

如果系统有：

```text
ReleaseDeployed / FrontendBuildChanged
```

可触发 compatibility refresh。

---

# 263. Poll Fallback

无事件时：

低频查询 current frontend version。

---

# 264. Version Polling

必须：

```text
bounded
visibility-aware
```

---

# 265. Hidden Tab

降低 version poll。

---

# 266. Reopen Tab

立即检查。

---

# 267. Chunk Preload

仅：

```text
high-confidence next route
```

使用。

---

# 268. No Global Prefetch All Routes

---

# 269. Prefetch On Idle

可选，

必须受：

```text
network/browser capability
```

约束。

---

# 270. Critical Trading Route

可适当提前加载核心依赖，

但需 bundle evidence。

---

# 271. Research Heavy Route

不应预加载给只使用 Trading 的 operator。

---

# 272. Compression

Static server应支持：

```text
gzip
```

推荐：

```text
brotli
```

如部署环境支持。

---

# 273. Compression Evidence

Bundle budget使用：

```text
gzip
```

作为统一 baseline，

可额外记录 brotli。

---

# 274. HTTP/2 / HTTP/3

属于部署优化，

不是 correctness requirement。

---

# 275. Request Count

避免：

```text
hundreds of tiny initial chunks
```

---

# 276. Chunk Count Budget

可在 performance policy中定义。

---

# 277. Over-Splitting

同样是风险。

---

# 278. Bundle Governance Goal

不是：

```text
chunk越多越好
```

而是：

```text
critical-path bounded
unrelated code deferred
cache stable
```

---

# 279. CSS

Workspace CSS也应：

```text
route/component scoped
```

避免全局无限增长。

---

# 280. Duplicate CSS

bundle report可统计。

---

# 281. Theme CSS

如果 Light/Dark：

不应复制整套组件CSS两份，

优先 CSS variables。

---

# 282. Browser Zoom Performance

200% zoom仍需：

```text
functional
```

但性能测试以 reference zoom为准。

---

# 283. Dev Mode Performance

不作为 production performance evidence。

---

# 284. Production Build Only

所有正式 bundle/runtime性能证据：

必须基于：

```text
production build
```

---

# 285. Browser Extensions

测试环境：

```text
clean profile
```

避免 extension污染。

---

# 286. Test Data Determinism

性能测试：

使用固定 fixture。

---

# 287. Clock Determinism

性能基准：

使用固定测试环境时间或忽略时间变化导致的 UI差异。

---

# 288. Animation

性能截图/benchmark：

可关闭动画。

---

# 289. Warm vs Cold Load

必须区分：

```text
cold cache
warm cache
```

---

# 290. Initial Budget

以：

```text
cold asset load
```

为主要基准。

---

# 291. Route Switch Budget

可测试：

```text
warm app shell
lazy route load
```

---

# 292. Cache Benefit

不能掩盖：

```text
oversized initial bundle
```

---

# 293. Benchmark Noise

性能 gate需要：

```text
multiple runs
median/p75 policy
noise tolerance
```

---

# 294. No Single Lucky Run

---

# 295. Regression Evaluation

建议：

```text
current
vs
approved baseline
```

---

# 296. Baseline Identity

必须绑定：

```text
frontendBuildId / commit / policy
```

---

# 297. Baseline Update

需要：

```text
explicit review
```

---

# 298. No Moving Baseline Automatically

不能：

```text
every main build becomes new baseline
```

从而隐藏持续退化。

---

# 299. Performance Exception

如果必须接受 regression：

```text
owner
reason
scope
expiry/review
impact
```

---

# 300. Exception ≠ PASS

应显示：

```text
accepted exception
```

---

# 301. Critical Performance Regression

如果影响：

```text
production critical workflow usability
```

应阻止 RC。

---

# 302. Client Freeze

主线程完全无响应：

属于：

```text
critical UX defect
```

---

# 303. Error Recovery Performance

错误/断线状态页面也必须：

```text
responsive
```

不能因为无限重试而卡死。

---

# 304. Reconnect Storm Test

后端断开：

前端多个组件不能造成：

```text
N× reconnect storm
```

---

# 305. API Retry Storm Test

读取失败：

重试必须：

```text
bounded
shared policy
```

---

# 306. Rendering Storm Test

100个 SSE invalidation：

应：

```text
coalesce
```

而不是100次全页重绘。

---

# 307. Background CPU

hidden tab：

不应持续高频 chart redraw。

---

# 308. Browser Memory Warning

如果浏览器暴露有限 memory API：

仅用于 diagnostics。

不能作为唯一 leak gate。

---

# 309. Frontend Support Diagnostics

允许用户复制：

```text
FrontendBuildId
Browser engine/version
Compatibility state
API major
Deployment generation
```

---

# 310. Support Bundle

V1不自动导出：

```text
browser history
tokens
local storage
```

---

# 311. No Full Browser Dump

---

# 312. Security Tests

必须检查：

```text
no source map public
no remote scripts
no unsafe-eval requirement
no dev mocks in dist
no secrets in bundle/report
```

---

# 313. Bundle Secret Scan

对：

```text
dist/
bundle manifest
bundle report
```

运行 secret scan。

---

# 314. Browser Cache Security

退出登录后：

敏感 API response不得通过 app cache保留为 authority。

---

# 315. App Memory

logout：

清理：

```text
session stores
business data
SSE
command activity safe state
```

遵 14O。

---

# 316. Back/Forward Cache

浏览器 bfcache 恢复页面：

必须执行：

```text
visibility/pageshow compatibility + freshness check
```

---

# 317. `pageshow`

当：

```text
event.persisted = true
```

必须：

```text
resync
```

关键上下文。

---

# 318. bfcache ≠ Fresh State

---

# 319. Browser Page Lifecycle

至少考虑：

```text
visibilitychange
pagehide
pageshow
online
offline
```

---

# 320. No `beforeunload` As Cleanup Authority

浏览器不保证执行。

---

# 321. Server Correctness

不能依赖浏览器 cleanup request。

---

# 322. Cross-Browser Time Formatting

`Intl`差异：

关键 technical timestamp使用固定 formatter contract。

---

# 323. Locale Differences

不能改变：

```text
decimal meaning
UTC meaning
asset identity
```

---

# 324. Clipboard API

如果 browser不支持：

提供：

```text
safe fallback
```

或明确 degraded。

---

# 325. Download API

不同浏览器差异：

必须测试 evidence/download path。

---

# 326. File Name

由 safe server metadata决定。

---

# 327. Focus / Dialog

跨 Chromium/Firefox/WebKit测试。

---

# 328. ResizeObserver

Chart容器 resize：

feature检测。

---

# 329. Resize Fallback

如果必要：

安全 window resize fallback。

---

# 330. No Polyfill For Everything

---

# 331. Frontend Performance Dashboard

14N/System Diagnostics可链接前端 performance summary：

```text
current build
bundle budget
client error rate
chunk failure rate
browser support distribution
```

但不新建复杂 telemetry产品。

---

# 332. Browser Support Distribution

只做：

```text
aggregated
privacy-safe
```

---

# 333. No User Fingerprinting

---

# 334. Bundle Gate Result

建议：

```text
FrontendBundleGate
├── frontendBuildId
├── policyVersion
├── state
├── metrics
├── baselineRef
├── regressions
├── exceptions
├── generatedAt
└── gateHash
```

---

# 335. Browser Compatibility Gate

建议：

```text
BrowserCompatibilityGate
├── frontendBuildId
├── browserPolicyVersion
├── testedMatrix
├── requiredScenarioResults
├── exceptions
├── state
└── gateHash
```

---

# 336. Frontend Runtime Performance Gate

建议：

```text
FrontendRuntimePerformanceGate
├── frontendBuildId
├── performancePolicyVersion
├── profiles
├── scenarioResults
├── regressions
├── exceptions
├── state
└── gateHash
```

---

# 337. Gate State

统一：

```text
PASS
FAIL
INDETERMINATE
BLOCKED
```

---

# 338. Gate ≠ Release Approval

---

# 339. API — Frontend Compatibility

建议：

```http
GET /api/v1/system/frontend-compatibility
```

---

# 340. Response

```text
deploymentGeneration
currentFrontendBuildId
currentApiMajor
contractRevision
compatibilityPolicyVersion
minimumCompatibleBuild nullable
publishedAt
```

---

# 341. No Mutation Endpoint

不存在：

```text
POST /frontend/reload-users
POST /frontend/invalidate-tabs
```

V1。

---

# 342. API — Client Diagnostics

可选：

```http
POST /api/v1/system/client-diagnostics/performance-samples
POST /api/v1/system/client-diagnostics/error-events
```

---

# 343. Telemetry Is Bounded

必须：

```text
rate limited
sampled
schema-validated
```

---

# 344. Telemetry Failure

不得影响：

```text
trading UI correctness
```

---

# 345. Telemetry Endpoint

不得成为：

```text
arbitrary log ingestion
```

---

# 346. No Raw Message Blob

使用 typed schema。

---

# 347. Performance Evidence API

System/Acceptance可读取：

```http
GET /api/v1/system/frontend-quality/bundle
GET /api/v1/system/frontend-quality/browser-compatibility
GET /api/v1/system/frontend-quality/runtime-performance
```

如果 backend持久化正式证据。

---

# 348. Page Load Read-Only

所有 quality GET：

不得：

```text
build
deploy
reload browser
rerun mutation
```

---

# 349. Frontend Architecture

建议新增：

```text
unm/src/platform/
├── build-identity/
│   ├── identity.ts
│   └── embedded-build.ts
├── compatibility/
│   ├── browser-policy.ts
│   ├── feature-detection.ts
│   ├── api-compatibility.ts
│   ├── frontend-currency.ts
│   └── compatibility-store.ts
├── performance/
│   ├── performance-observer.ts
│   ├── route-performance.ts
│   ├── long-task.ts
│   ├── telemetry.ts
│   └── types.ts
└── version-recovery/
    ├── chunk-error.ts
    ├── reload-policy.ts
    └── build-refresh.ts
```

---

# 350. Build Config Files

必须纳入 source control：

```text
unm/config/frontend-performance-budget.json
unm/config/frontend-runtime-performance-policy.json
unm/config/frontend-performance-profiles.json
unm/config/browser-support-policy.json
```

---

# 351. No Runtime Editable Budget

这些是：

```text
release/build policy
```

不是普通 Operator config。

---

# 352. Change Governance

修改 policy：

进入：

```text
code/release review
```

---

# 353. Backend Tests

如果实现 compatibility/evidence endpoints，

至少：

```text
frontend current build
API major
contract revision
compatibility state
policy version
```

---

# 354. Frontend Unit Tests — Build Identity

覆盖：

```text
embedded ID
source revision
manifest hash
runtime read
```

---

# 355. Unit Tests — Compatibility

覆盖：

```text
CURRENT
OUTDATED_COMPATIBLE
OUTDATED_RELOAD_RECOMMENDED
INCOMPATIBLE
UNKNOWN
```

---

# 356. Unit Tests — Browser Capability

覆盖：

```text
all required feature supported
one degraded feature
critical feature missing
unknown browser
```

---

# 357. Unit Tests — Reload Policy

覆盖：

```text
safe clean state
dirty form
UNKNOWN command
PENDING rediscoverable workflow
reload loop guard
```

---

# 358. Unit Tests — ChunkLoadError

覆盖：

```text
network transient
old build mismatch
same-build missing asset
reload once
persistent failure
```

---

# 359. Unit Tests — Bundle Budget Script

覆盖：

```text
PASS
absolute FAIL
regression FAIL
exception
missing metric
manifest corruption
```

---

# 360. Unit Tests — Dist Integrity

覆盖：

```text
all manifest files exist
digest matches
public source map rejected
dev fixture rejected
secret fixture rejected
```

---

# 361. Unit Tests — Feature Detection

不得依赖：

```text
UA string only
```

---

# 362. Unit Tests — Long Session Helpers

subscription/timer counters。

---

# 363. Bundle CI Tests

正式 build后：

```text
build manifest
bundle report
budget check
dist integrity
secret scan
```

---

# 364. Route Bundle Test

验证：

```text
Trading route
```

不会加载：

```text
Research-only chunk
```

---

# 365. ECharts Lazy Test

无 chart route：

不得 eager load完整 ECharts chunk。

---

# 366. Element Plus Import Test

bundle report验证：

```text
no unintended whole-library regression
```

---

# 367. Duplicate Vue Test

Production bundle：

```text
one Vue runtime lineage
```

---

# 368. Static Cache Test

模拟：

```text
index no-cache
hashed assets immutable
```

---

# 369. Old Asset Grace Test

旧 loaded build：

在 grace window内 lazy route asset仍可获取。

---

# 370. Asset Removal Test

超过 grace window：

旧Tab chunk failure走：

```text
version mismatch recovery
```

---

# 371. API Compatibility Test

旧frontend + compatible backend：

允许 read/declared mutation。

旧frontend + incompatible backend：

critical mutation blocked。

---

# 372. No Auto Reload Dirty Form Test

---

# 373. No Auto Reload Unknown Command Test

---

# 374. Cross-Browser Tests

Playwright：

```text
chromium
firefox
webkit
```

---

# 375. Browser Matrix Test

按 support policy动态生成 required projects。

---

# 376. No Silent Browser Skip

Required browser project缺失：

```text
gate INDETERMINATE/FAIL
```

不能默默 PASS。

---

# 377. Decimal Cross-Browser Test

高精度 display一致。

---

# 378. Time Cross-Browser Test

UTC technical display一致。

---

# 379. SSE Cross-Browser Test

连接/断开/重连/resync。

---

# 380. Resize Cross-Browser Test

ECharts resize。

---

# 381. Dialog/Focus Cross-Browser Test

---

# 382. Long Session Test

至少：

```text
repeated route cycles
market chart mount/unmount
research chart mount/unmount
SSE reconnect cycles
dialog cycles
table filter cycles
```

---

# 383. Leak Acceptance

结束后：

```text
active subscriptions return to expected baseline
chart instances return to baseline
pollers return to baseline
route-scoped timers return to baseline
```

---

# 384. Memory Trend

不得持续近似线性增长。

---

# 385. Hidden Tab Test

确认：

```text
render/update frequency reduced
```

且 resume后：

```text
state resync
```

---

# 386. Reconnect Storm Test

多个 views：

仍只有 bounded realtime reconnect逻辑。

---

# 387. Render Storm Test

高频 events：

UI更新被 coalesce。

---

# 388. Large Table Test

最大支持 page size：

交互仍可用。

---

# 389. Large Chart Test

超过 point threshold：

downsampling presentation被激活并显示 metadata。

---

# 390. Telemetry Failure Test

client telemetry endpoint 500：

主应用无功能失败。

---

# 391. Source Map Test

生产静态服务器：

`.map`：

```text
404 / inaccessible
```

除非明确私有机制。

---

# 392. CSP Test

Production bundle：

不要求：

```text
unsafe-eval
```

---

# 393. Remote Script Test

Production HTML：

无未批准 remote runtime JS。

---

# 394. Service Worker Test

V1：

```text
no service worker registration
```

---

# 395. bfcache Test

页面进入 bfcache后恢复：

```text
compatibility/freshness resync
```

---

# 396. Playwright Scenarios

至少：

```text
E2E-UI-PERF-BUNDLE-BUDGET-001
E2E-UI-PERF-ROUTE-LAZY-LOAD-001
E2E-UI-PERF-ECHARTS-LAZY-001
E2E-UI-PERF-OLD-TAB-001
E2E-UI-PERF-CHUNK-LOAD-RECOVERY-001
E2E-UI-PERF-INCOMPATIBLE-FRONTEND-001
E2E-UI-PERF-DIRTY-FORM-NO-RELOAD-001
E2E-UI-PERF-UNKNOWN-COMMAND-NO-RELOAD-001
E2E-UI-BROWSER-SUPPORT-001
E2E-UI-BROWSER-CRITICAL-FEATURE-MISSING-001
E2E-UI-BROWSER-CROSS-ENGINE-001
E2E-UI-PERF-LONG-SESSION-001
E2E-UI-PERF-HIDDEN-TAB-001
E2E-UI-PERF-RECONNECT-STORM-001
E2E-UI-PERF-BFCACHE-RESYNC-001
E2E-UI-PERF-SOURCE-MAP-SECURITY-001
```

---

# 397. E2E — Bundle Budget

```text
production build
→ manifest
→ bundle report
→ budget evaluation
→ FrontendBundleGate
```

注入 oversized fixture dependency：

```text
→ FAIL
```

---

# 398. E2E — Route Lazy Load

```text
open Trading
→ Research heavy chunks absent

navigate Research
→ Research chunks load
```

---

# 399. E2E — ECharts Lazy

```text
open non-chart governance page
→ ECharts heavy chunk not loaded

open Market chart
→ chart chunk loaded
```

---

# 400. E2E — Old Tab

```text
load frontend build A
→ deploy build B
→ tab A detects newer build
→ OUTDATED_COMPATIBLE
→ banner
→ no silent reload
```

---

# 401. E2E — Chunk Recovery

```text
load build A
→ old lazy chunk removed after grace
→ navigate route
→ ChunkLoadError
→ version check detects build B
→ safe reload prompt
→ no POST retry
```

---

# 402. E2E — Incompatible Frontend

```text
old frontend A
→ backend contract moves beyond A compatibility
→ compatibility = INCOMPATIBLE
→ reads show warning where safe
→ production-critical mutation disabled
→ direct backend still authorizes independently
```

---

# 403. E2E — Dirty Form No Reload

```text
open production config form
→ edit locally
→ new frontend deployed
→ outdated banner
→ no auto reload
→ user resolves draft first
```

---

# 404. E2E — Unknown Command No Reload

```text
submit production command
→ response lost
→ UNKNOWN_OUTCOME
→ new frontend detected
→ no auto reload
→ recover command outcome
→ then allow reload
```

---

# 405. E2E — Browser Support

按 support matrix：

```text
supported engine
→ SUPPORTED
```

模拟 unsupported：

```text
→ warning
→ correct client capability state
```

---

# 406. E2E — Critical Feature Missing

模拟 secure-random/realtime critical feature缺失：

```text
→ affected production mutation blocked
→ reason visible
→ read-only state remains where safe
```

---

# 407. E2E — Cross Engine

关键 workflow在：

```text
Chromium
Firefox
WebKit
```

一致通过。

---

# 408. E2E — Long Session

长时间反复：

```text
Market
Trading
Research
Operations
```

切换。

结束：

```text
subscriptions/timers/charts bounded
```

---

# 409. E2E — Hidden Tab

```text
tab hidden
→ chart/render throttled
→ backend state changes
→ tab visible
→ resync
```

---

# 410. E2E — Reconnect Storm

同时打开多个 realtime workspace component：

断开后：

```text
shared reconnect
```

不会成倍请求。

---

# 411. E2E — bfcache

```text
navigate away
→ browser restores page from bfcache
→ pageshow persisted
→ compatibility/freshness revalidated
```

---

# 412. E2E — Source Map Security

production：

```text
app.js.map
→ unavailable publicly
```

---

# 413. Traceability Requirements

13C 至少新增：

```text
QSP-14Q-REQ-001 every production frontend must have an immutable FrontendBuildIdentity bound to exact source/build inputs
QSP-14Q-REQ-002 production frontend assets must use content-hashed identities while HTML entrypoints must remain revalidatable rather than immutable
QSP-14Q-REQ-003 route/workspace code splitting must keep heavy unrelated code out of critical initial routes where practical
QSP-14Q-REQ-004 frontend bundle budgets and baseline regressions must be machine-checked and budget breaches must not be silently waived
QSP-14Q-REQ-005 production builds must not publicly expose source maps, dev fixtures, acceptance failpoints or secret material
QSP-14Q-REQ-006 production frontend must not depend on arbitrary runtime third-party JavaScript/CDN code
QSP-14Q-REQ-007 loaded frontend build, current deployed frontend build and backend API compatibility must remain distinct and observable
QSP-14Q-REQ-008 an incompatible or unknown frontend/API compatibility state must block production-critical mutation UX
QSP-14Q-REQ-009 old-tab/chunk-load version mismatch recovery must not re-submit mutations or automatically discard dirty/unknown command state
QSP-14Q-REQ-010 Service Worker/offline mutation replay must remain disabled in V1
QSP-14Q-REQ-011 browser support must be governed by an explicit release-time policy and must remain distinct from user authorization
QSP-14Q-REQ-012 critical browser feature capability must be detected explicitly and missing critical capabilities must fail closed for affected production mutation UX
QSP-14Q-REQ-013 Idempotency-Key/security identities must not use weak browser randomness
QSP-14Q-REQ-014 long-running tabs must not exhibit unbounded growth in route-scoped subscriptions, timers, chart instances or event buffers
QSP-14Q-REQ-015 hidden/suspended tabs must reduce unnecessary rendering and must revalidate freshness/compatibility on resume
QSP-14Q-REQ-016 large operational collections must remain bounded through server pagination and must not be loaded entirely into browser memory by default
QSP-14Q-REQ-017 presentation performance optimization/downsampling/worker use must not alter authoritative trading/business calculations
QSP-14Q-REQ-018 frontend performance/client telemetry must remain privacy-safe and must not contain secrets or high-cardinality business identifiers
QSP-14Q-REQ-019 cross-browser release evidence must cover required engines and missing required browser evidence must not silently pass the gate
QSP-14Q-REQ-020 frontend performance/browser compatibility gates must remain distinct from Release Approval, Production Acceptance, Readiness and Go-Live
```

Q0 建议：

```text
REQ-001
REQ-002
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
REQ-017
REQ-018
REQ-019
REQ-020
```

Q1：

```text
REQ-003
```

---

# 414. Required Documentation

Codex必须生成：

```text
docs/frontend/FRONTEND-BUILD-IDENTITY.md
docs/frontend/BUNDLE-GOVERNANCE.md
docs/frontend/STATIC-ASSET-CACHE-AND-VERSIONING.md
docs/frontend/FRONTEND-BACKEND-COMPATIBILITY.md
docs/frontend/BROWSER-SUPPORT-POLICY.md
docs/frontend/FRONTEND-RUNTIME-PERFORMANCE.md
docs/frontend/LONG-SESSION-STABILITY.md
docs/frontend/FRONTEND-PERFORMANCE-EVIDENCE.md
```

---

# 415. `FRONTEND-BUILD-IDENTITY.md`

至少：

```text
build ID
source revision
toolchain
lockfile
bundle manifest
runtime exposure
```

---

# 416. `BUNDLE-GOVERNANCE.md`

至少：

```text
route splitting
vendors
Element Plus
ECharts
budgets
baseline regressions
reports
CI gate
```

---

# 417. `STATIC-ASSET-CACHE-AND-VERSIONING.md`

至少：

```text
HTML cache
hashed assets
old asset grace
atomic deploy
ChunkLoadError
reload policy
```

---

# 418. `FRONTEND-BACKEND-COMPATIBILITY.md`

至少：

```text
loaded build
deployed build
API major
contract revision
compatibility states
critical mutation blocking
```

---

# 419. `BROWSER-SUPPORT-POLICY.md`

至少：

```text
Tier A
Tier B
release-time versions
Playwright engines
feature detection
unsupported UX
mobile boundary
```

---

# 420. `FRONTEND-RUNTIME-PERFORMANCE.md`

至少：

```text
metrics
profiles
rendering
tables
charts
realtime
hidden tab
telemetry
```

---

# 421. `LONG-SESSION-STABILITY.md`

至少：

```text
subscriptions
timers
ECharts
polling
route cycles
memory trend
soak tests
```

---

# 422. `FRONTEND-PERFORMANCE-EVIDENCE.md`

至少：

```text
bundle gate
browser gate
runtime performance gate
candidate binding
policy binding
Evidence Pack relation
```

---

# 423. Implementation Tasks

## Task 1 — FrontendBuildIdentity

生成、嵌入、runtime读取。

## Task 2 — Bundle Manifest

构建产物 manifest。

## Task 3 — Bundle Report

size/chunk/dependency attribution。

## Task 4 — Performance Budget

absolute + regression gate。

## Task 5 — Route Splitting

workspace lazy loading。

## Task 6 — Element Plus Imports

按需/验证 tree-shaking。

## Task 7 — ECharts Imports

modular + lazy。

## Task 8 — Dist Integrity

hash/source-map/dev-fixture/secret验证。

## Task 9 — Asset Cache Contract

HTML vs hashed assets。

## Task 10 — Old Asset Grace

部署保留策略。

## Task 11 — Frontend Currency

loaded/current build比较。

## Task 12 — API Compatibility

explicit compatibility state。

## Task 13 — ChunkLoad Recovery

version-aware safe reload。

## Task 14 — Browser Policy

Tier A/B config。

## Task 15 — Feature Detection

critical capability checks。

## Task 16 — Polyfill Governance

minimal bundled only。

## Task 17 — Client Compatibility Store

browser/frontend/API state。

## Task 18 — Runtime Performance Telemetry

safe bounded metrics。

## Task 19 — Large Table / Chart Performance

bounded DOM/data。

## Task 20 — Long Session Stability

leak prevention + soak。

## Task 21 — Hidden Tab Optimization

render/poll throttling + resume。

## Task 22 — Cross-Browser Matrix

Chromium/Firefox/WebKit。

## Task 23 — Source Map Security

private/not-public。

## Task 24 — Service Worker Guard

ensure absent in V1。

## Task 25 — Performance Gates

bundle/browser/runtime。

## Task 26 — RC Evidence Integration

12L/13D/14M。

## Task 27 — Tests

unit/build/Playwright/soak。

## Task 28 — Traceability

注册 14Q requirements。

## Task 29 — Documentation

生成第 414 节文档。

---

# 424. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Frontend Build:
- build identity:
- source revision:
- lockfile hash:
- toolchain:
- bundle manifest:
- build hash:
- runtime identity:

Bundle:
- initial JS:
- initial CSS:
- route chunks:
- vendor strategy:
- Element Plus:
- ECharts:
- heavy workspace isolation:
- duplicate dependencies:
- budgets:
- regression policy:
- bundle report:

Dist Integrity:
- content hashes:
- manifest verification:
- source maps:
- dev fixtures:
- acceptance failpoints:
- secret scan:
- remote scripts:
- CSP compatibility:

Static Delivery:
- index cache:
- hashed asset cache:
- compression:
- atomic publish:
- old-asset grace:
- mixed-version detection:

Frontend Currency:
- CURRENT:
- OUTDATED_COMPATIBLE:
- OUTDATED_RELOAD_RECOMMENDED:
- INCOMPATIBLE:
- UNKNOWN:
- old-tab banner:
- reload policy:
- dirty form:
- unknown command:

Chunk Recovery:
- ChunkLoadError:
- version check:
- safe reload:
- reload-loop guard:
- no command retry:

API Compatibility:
- API major:
- contract revision:
- policy:
- mutation blocking:
- unknown state:

Browser Policy:
- Tier A:
- Tier B:
- unsupported:
- mobile boundary:
- release-time matrix:
- Playwright engines:

Feature Detection:
- fetch:
- AbortController:
- ResizeObserver:
- Intl:
- crypto:
- realtime:
- degraded features:
- critical blockers:
- no weak random:

Polyfills:
- explicit:
- bundled:
- SBOM:
- no global legacy bundle:

Runtime Performance:
- metrics:
- profiles:
- route timing:
- long tasks:
- tables:
- charts:
- realtime:
- telemetry:
- privacy:

Long Session:
- soak duration:
- route cycles:
- subscriptions:
- timers:
- chart instances:
- polling:
- event buffers:
- memory trend:
- hidden tab:
- resume:

Caching / Lifecycle:
- no service worker:
- bfcache:
- pageshow:
- visibility:
- online/offline:

Cross-Browser:
- Chromium:
- Firefox:
- WebKit:
- real-browser smoke if required:
- decimal:
- UTC:
- SSE:
- dialogs/focus:
- charts:

Gates:
- FrontendBundleGate:
- BrowserCompatibilityGate:
- FrontendRuntimePerformanceGate:
- Release authority separation:

Evidence:
- frontendBuildId:
- browser policy:
- performance policy:
- profile:
- candidate:
- Evidence Pack links:

Security:
- no public source maps:
- no remote runtime JS:
- no unsafe-eval dependency:
- no secret telemetry:
- no fingerprinting:
- no raw browser dump:

Traceability:
- QSP-14Q requirements:
- E2E scenarios:

Documentation:
- FRONTEND-BUILD-IDENTITY.md
- BUNDLE-GOVERNANCE.md
- STATIC-ASSET-CACHE-AND-VERSIONING.md
- FRONTEND-BACKEND-COMPATIBILITY.md
- BROWSER-SUPPORT-POLICY.md
- FRONTEND-RUNTIME-PERFORMANCE.md
- LONG-SESSION-STABILITY.md
- FRONTEND-PERFORMANCE-EVIDENCE.md

Tests:
- unit:
- build:
- dist integrity:
- bundle:
- compatibility:
- cross-browser:
- long-session:
- Playwright:

Verification:
- npm ci
- frontend lint
- frontend typecheck
- frontend unit tests
- production build
- verify:dist
- bundle budget
- browser matrix
- Playwright
- long-session/nightly
- traceability validation

Changed files:
- ...

Deferred:
- Internet Explorer
- legacy EdgeHTML
- PWA
- Service Worker
- offline mutation queue
- remote micro-frontends
- remote runtime plugins
- frontend APM SaaS requirement
- native mobile app

TODO:
- ...

Blockers:
- ...
```

---

# 425. Acceptance Criteria

必须满足：

1. Fast ≠ correct。
2. bundle size ≠ runtime performance。
3. frontend loaded ≠ current。
4. current ≠ API compatible。
5. browser supported ≠ authorized。
6. ChunkLoadError ≠ business failure。
7. old tab ≠ safe current context。
8. page reload ≠ command recovery。
9. cache hit ≠ correct version。
10. source map ≠ runtime requirement。
11. Playwright WebKit ≠ Safari certification。
12. Web Vitals ≠ workflow correctness。
13. frontend cache ≠ source of truth。
14. immutable FrontendBuildIdentity完成。
15. content-hashed assets完成。
16. revalidatable HTML完成。
17. bundle manifest完成。
18. bundle report完成。
19. source revision binding完成。
20. dependency lock binding完成。
21. no arbitrary runtime CDN JS。
22. no runtime remote code。
23. no public source maps by default。
24. route lazy loading完成。
25. heavy code isolation完成。
26. budget CI完成。
27. budget breach not silently ignored。
28. old frontend detection完成。
29. explicit compatibility完成。
30. incompatible critical mutation block完成。
31. no auto reload unknown command。
32. no auto reload dirty form。
33. browser support policy完成。
34. critical feature detection完成。
35. unsupported ≠ unauthorized。
36. secure randomness完成。
37. long-running cleanup完成。
38. bounded high-frequency handling完成。
39. privacy-safe telemetry完成。
40. frontend identity runtime display完成。
41. source revision ≠ build identity完成。
42. manifest content完成。
43. no source content in report。
44. top-level workspace split完成。
45. heavy sub-route split完成。
46. no lazy-load security assumption。
47. no mega-vendor regression完成。
48. no duplicate Vue完成。
49. Element Plus import governance完成。
50. ECharts modular import完成。
51. no chart eager-load on unrelated route。
52. research isolation完成。
53. safe dynamic imports完成。
54. performance budget config完成。
55. default budgets登记完成。
56. budget-change governance完成。
57. initial bundle definition完成。
58. regression budget完成。
59. attribution完成。
60. dev-only code removed。
61. acceptance failpoint absent production。
62. hidden/private source map policy完成。
63. no remote font requirement。
64. hashed asset cache完成。
65. atomic asset deployment完成。
66. old asset grace完成。
67. bounded grace完成。
68. version discovery完成。
69. frontend currency states完成。
70. old-tab banner完成。
71. no surprise reload。
72. safe reload blockers完成。
73. reload≠cancel wording完成。
74. ChunkLoadError classifier完成。
75. version-aware recovery完成。
76. no reload loop完成。
77. API compatibility contract完成。
78. no semver guess完成。
79. `/api/v1` stability preserved。
80. browser support config完成。
81. Tier A/B完成。
82. release-time version recording完成。
83. unsupported legacy browsers明确。
84. mobile boundary完成。
85. Chromium/Firefox/WebKit CI完成。
86. engine≠vendor certification说明完成。
87. feature detection优先完成。
88. required features完成。
89. crypto random secure完成。
90. degraded/unsupported feature states完成。
91. critical feature fail-closed UX完成。
92. no browser authority。
93. privacy-safe browser diagnostics完成。
94. explicit polyfill governance完成。
95. no legacy global polyfill bundle。
96. Vite target matches policy。
97. no browser-specific workspace forks。
98. runtime performance metrics完成。
99. no high-cardinality business labels。
100. PerformanceObserver degrade-safe完成。
101. runtime performance policy config完成。
102. UX acknowledgement target登记完成。
103. CI/Degenerated/LongSession profiles完成。
104. long-session nightly完成。
105. no unbounded subscriptions完成。
106. no unbounded timers完成。
107. no unbounded charts完成。
108. no unbounded buffers完成。
109. memory trend evidence完成。
110. ECharts dispose完成。
111. no chart instance in Pinia。
112. shared realtime manager完成。
113. polling cleanup完成。
114. hidden-tab throttling完成。
115. resume resync完成。
116. read request dedupe完成。
117. mutation idempotency separation完成。
118. server pagination完成。
119. bounded DOM完成。
120. no huge client-side filtering。
121. chart downsampling presentation-only完成。
122. no premature Web Worker。
123. no business authority in worker。
124. shallow/markRaw optimization where profiled。
125. no giant deep watchers。
126. stable list keys完成。
127. API/static cache separation完成。
128. no sensitive command response cache。
129. Service Worker absent。
130. mixed frontend/backend deployment compatibility完成。
131. compatibility matrix handoff完成。
132. asset 404 recovery完成。
133. asset mismatch fail-closed完成。
134. HTML/JS build marker完成。
135. client telemetry schema完成。
136. no telemetry secrets完成。
137. no full URL/business ID metric labels。
138. telemetry failure non-critical完成。
139. cross-browser critical scenario subset完成。
140. real Safari/Edge smoke condition documented。
141. unsupported-browser UX完成。
142. explain blockers完成。
143. performance build scripts完成。
144. deterministic/documented scripts完成。
145. dist integrity完成。
146. lockfile frozen build完成。
147. no floating install。
148. duplicate dependency visibility完成。
149. sanitized module paths完成。
150. RC evidence integration完成。
151. evidence exact build binding完成。
152. browser-policy change invalidation完成。
153. dependency upgrade impact analysis完成。
154. compatibility store完成。
155. app bootstrap完成。
156. bootstrap fail-closed for critical mutation。
157. deployment event/version poll完成。
158. visibility-aware version polling完成。
159. no prefetch-all完成。
160. bounded prefetch完成。
161. compression完成。
162. chunk-count consideration完成。
163. no over-splitting目标完成。
164. CSS growth治理完成。
165. production build-only evidence完成。
166. deterministic performance fixture完成。
167. cold/warm distinction完成。
168. multi-run regression evaluation完成。
169. reviewed baseline完成。
170. no auto-moving baseline。
171. performance exception semantics完成。
172. critical regression blocks RC。
173. reconnect storm protection完成。
174. retry storm protection完成。
175. render storm coalescing完成。
176. support diagnostics完成。
177. no full browser dump。
178. bundle/browser/runtime gates完成。
179. gates≠release approval。
180. API compatibility endpoint完成。
181. typed/bounded telemetry完成。
182. no arbitrary client log ingestion。
183. frontend architecture目录完成。
184. policy files versioned完成。
185. no runtime budget editing。
186. build identity tests完成。
187. compatibility unit tests完成。
188. feature detection tests完成。
189. reload policy tests完成。
190. chunk error tests完成。
191. bundle budget tests完成。
192. dist integrity tests完成。
193. route bundle test完成。
194. ECharts lazy test完成。
195. Element Plus bundle test完成。
196. duplicate Vue test完成。
197. cache tests完成。
198. old asset grace test完成。
199. API compatibility test完成。
200. no auto reload dirty form test完成。
201. no auto reload unknown command test完成。
202. cross-browser tests完成。
203. decimal/time/SSE cross-browser完成。
204. focus/chart cross-browser完成。
205. long-session tests完成。
206. hidden-tab tests完成。
207. reconnect storm test完成。
208. render storm test完成。
209. large table test完成。
210. large chart test完成。
211. telemetry failure test完成。
212. source map test完成。
213. CSP test完成。
214. remote script test完成。
215. no Service Worker test完成。
216. bfcache test完成。
217. Bundle Budget E2E完成。
218. Route Lazy Load E2E完成。
219. ECharts Lazy E2E完成。
220. Old Tab E2E完成。
221. Chunk Recovery E2E完成。
222. Incompatible Frontend E2E完成。
223. Dirty Form No Reload E2E完成。
224. Unknown Command No Reload E2E完成。
225. Browser Support E2E完成。
226. Critical Feature Missing E2E完成。
227. Cross Engine E2E完成。
228. Long Session E2E完成。
229. Hidden Tab E2E完成。
230. Reconnect Storm E2E完成。
231. bfcache E2E完成。
232. Source Map Security E2E完成。
233. traceability登记完成。
234. docs生成完成。
235. frontend lint通过。
236. frontend typecheck通过。
237. frontend unit tests通过。
238. production build通过。
239. verify:dist通过。
240. bundle budget通过。
241. browser matrix通过。
242. Playwright通过。
243. long-session/nightly通过。
244. traceability validation通过。

---

# 426. Final Constraint

Frontend Build 必须始终遵循：

```text
Source Revision
→ Exact Lock / Toolchain
→ FrontendBuildIdentity
→ Bundle Manifest
→ Content-Hashed Assets
→ Dist Integrity
```

绝不：

```text
branch name
→ production identity
```

Bundle Governance 必须始终遵循：

```text
Small App Shell
→ Workspace Lazy Chunks
→ Bounded Shared Vendors
→ Measured Budgets
→ CI Gate
```

绝不：

```text
all workspaces
→ one initial bundle
```

也绝不为了更小 bundle：

```text
split everything
→ hundreds of tiny critical requests
```

Static Delivery 必须始终遵循：

```text
index.html
→ revalidate

content-hashed assets
→ immutable cache
```

新部署必须考虑：

```text
Old Loaded Tab
→ Old Lazy Chunk
```

因此需要：

```text
bounded old-asset grace
or
safe version-mismatch recovery
```

Frontend Currency 必须始终遵循：

```text
Loaded Build
→ Current Deployed Build
→ API Compatibility
→ Client Capability
```

绝不：

```text
page still open
→ assume current
```

ChunkLoadError 必须：

```text
detect
→ version check
→ safe reload decision
```

绝不：

```text
chunk error
→ retry last production command
```

Browser Governance 必须始终遵循：

```text
Support Policy
→ Engine / Version Matrix
→ Feature Detection
→ Client Capability
```

而：

```text
Browser Supported
≠ Authorized

Browser Unsupported
≠ Identity Invalid
```

缺少关键 client capability时：

```text
affected production mutation UX
→ fail closed
```

但 Backend Authorization始终独立存在。

Long-Session Stability 必须：

```text
Route Enter
→ subscribe / render
→ Route Leave
→ unsubscribe / dispose / stop timer
```

绝不：

```text
every navigation
→ one more SSE listener
→ one more ECharts instance
→ one more polling timer
```

Hidden / Suspended Browser 必须：

```text
reduce visual work
→ resume
→ compatibility check
→ freshness check
→ authoritative resync
```

Performance Optimization 必须始终遵循：

```text
Presentation optimization
→ less CPU / transfer / DOM
```

绝不：

```text
optimization
→ change authoritative business calculation
```

Frontend Quality Gates 必须保持：

```text
FrontendBundleGate
BrowserCompatibilityGate
FrontendRuntimePerformanceGate
```

而：

```text
all PASS
≠ Release Approval
≠ Deployment
≠ Production Acceptance
≠ Production Readiness
≠ Go-Live
```

必须始终成立：

```text
FrontendBuildIdentity
= exact identity of one built frontend artifact

BundleManifest
= immutable mapping of entry/routes/assets/sizes/hashes

FrontendCurrencyState
= relationship between loaded browser build and current deployed build

ApiCompatibilityState
= explicit frontend/backend contract compatibility result

BrowserSupportPolicy
= release-time supported browser matrix

ClientCapability
= browser/runtime technical ability, never user authority

FrontendBundleGate
= bundle budget validation result

BrowserCompatibilityGate
= required browser-engine compatibility evidence

FrontendRuntimePerformanceGate
= runtime UX/stability performance evidence

LongSessionStability
= proof that extended operator use does not accumulate unbounded client resources

Frontend Performance / Bundle / Browser Governance
= controlled delivery and runtime-compatibility layer, never a shortcut around backend correctness or authorization
```

只有当 QSP 能明确回答：

```text
当前浏览器到底加载的是哪个FrontendBuildIdentity？
这个Build和当前Production部署的是不是同一个？
如果不是，它仍然API-compatible吗？
为什么旧Tab不能因为“页面还开着”就默认安全？
部署以后旧Tab晚一点才进入Research页面，旧chunk还存在吗？
旧chunk不存在发生ChunkLoadError时为什么不能自动重试最后一个POST？
为什么Dirty Config Form或UNKNOWN command存在时不能自动刷新页面？
为什么Trading route不应该加载Research和完整ECharts代码？
某个dependency让bundle增加了多少，它为什么进入critical path？
为什么source map不能默认公开？
为什么Service Worker在V1反而会增加旧版本与离线mutation的不确定性？
当前浏览器是否在正式支持矩阵内？
缺少某个关键browser feature时为什么只是client capability blocker，而不是权限变化？
为什么同一个operator打开几小时以后，SSE listener、timer和ECharts instance不能持续增长？
为什么hidden tab可以减少rendering，却仍然必须在resume后重新同步authoritative state？
```

QSP 才真正拥有一个能够长期稳定运行、可控升级、可验证兼容且不会因旧前端版本或浏览器差异破坏生产操作语义的 Operator Console。
