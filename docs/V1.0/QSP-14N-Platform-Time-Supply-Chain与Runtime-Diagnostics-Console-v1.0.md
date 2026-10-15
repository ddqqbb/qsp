# QSP-14N Platform Time / Supply Chain 与 Runtime Diagnostics Console v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Time Governance / Clock Health / Runtime Identity / Build Provenance / SBOM / Dependency Supply Chain / Runtime Diagnostics  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/system/time`
> - `/system/runtime`
> - `/system/runtime/instances/:runtimeInstanceId`
> - `/system/builds`
> - `/system/builds/:buildIdentityId`
> - `/system/supply-chain`
> - `/system/supply-chain/sbom/:sbomId`
> - `/system/dependencies`
> - `/system/diagnostics`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md`

---

# 1. Objective

QSP 的生产可信度不仅取决于交易逻辑是否正确，还取决于：

```text
系统时间是否可信？
当前运行的进程到底是哪一个Build？
当前Runtime是否与Release记录一致？
JVM / Node / OS / container / dependency版本是否匹配？
当前SBOM对应哪个artifact digest？
是否存在已知供应链风险？
运行实例有没有发生binary/config/schema drift？
当前RuntimeRevision到底是什么？
进程重启以后generation是否变化？
数据库时间、主机时间、Exchange Server Time是否发生偏移？
某个duration究竟用wall clock还是monotonic clock？
Replay为什么不能使用当前系统时间？
```

如果这些信息分散在：

```text
Actuator
CI logs
Docker metadata
SBOM文件
NTP工具
Grafana
Release页面
```

Operator 很难判断：

```text
当前看到的生产行为
到底来自哪一套可重现的Runtime？
```

因此 14N 正式建立：

```text
Host / Process Time Samples
→ ClockHealth
→ Production Safety Projection

Source Revision
→ Build Input Manifest
→ Toolchain
→ Dependency Resolution
→ Build Artifact
→ Artifact Digest
→ SBOM
→ Build Provenance
→ Release
→ Runtime Instance
→ Runtime Identity Verification
```

以及：

```text
Runtime Instance
→ Process Generation
→ Artifact Identity
→ Runtime Revision
→ Schema Version
→ Config Snapshot
→ Module Versions
→ Clock State
→ Diagnostic Signals
→ Drift / Finding
```

核心原则：

> **Platform Diagnostics 的职责是证明“现在运行的是什么、它依赖什么、它的时间是否可信、它与发布记录是否一致”。它不是 Production Shell，也不是修改系统时间、依赖或运行进程的后台入口。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Wall Clock
≠ Monotonic Clock

Wall Clock
≠ ReplayClock

ReplayClock
≠ AcceptanceClock

QspClock
≠ System.currentTimeMillis() Everywhere

ClockHealth
≠ Application Health

ClockHealth
≠ Live Readiness

Clock Recovered
≠ Live Re-armed

Host Time
≠ Database Time

Database Time
≠ Exchange Server Time

Observed Offset
≠ Clock Correction

Duration Measurement
≠ Wall-Clock Timestamp Difference

Process Start Time
≠ Process Generation Identity

Source Revision
≠ Build Identity

Build Identity
≠ Release Identity

Release Identity
≠ Runtime Instance Identity

Artifact Tag
≠ Artifact Digest

Image Tag
≠ Image Digest

Same Commit
≠ Same Build

Same Build
≠ Same Runtime Context

RuntimeRevision
≠ StrategyVersion

RuntimeRevision
≠ ConfigRevision

ConfigRevision
≠ SchemaVersion

SBOM
≠ Vulnerability Scan

Vulnerability Scan
≠ Exploitability Proof

Vulnerability Finding
≠ Security Incident

Dependency Version
≠ Dependency Integrity

Checksum
≠ Provenance

Provenance
≠ Trust By Itself

Build Reproducible
≠ Production Correctness

Byte-Identical Build
≠ Same Production Configuration

Runtime Diagnostics
≠ Observability Platform

Runtime Diagnostics
≠ Admin Shell

Runtime Diagnostics
≠ Java Debug Console

Runtime Diagnostics
≠ SQL Console

Diagnostics Snapshot
≠ Authority To Mutate Runtime

Thread Dump
≠ Restart Permission

Heap Metric
≠ Heap Dump Download Permission

GC Pressure
≠ Database Pressure

Classpath Inventory
≠ Dependency Update Action

Supply-Chain Gate PASS
≠ Release Approval

Supply-Chain Gate PASS
≠ Production Acceptance

Supply-Chain Gate PASS
≠ Live Ready
```

---

# 3. Time Governance Invariants

必须永久成立：

```text
all domain timestamps
must use Instant / UTC

all deterministic runtime/replay logic
must use injected QspClock / ReplayClock

business code
must not call System.currentTimeMillis directly

business code
must not call Instant.now directly

duration measurement
must use monotonic timing where appropriate

clock health
must be backend authoritative

frontend
must not infer clock safety from browser time

frontend
must not compare browser time to server time as production authority

frontend
must not set system time

frontend
must not trigger ntpdate / chronyc / timedatectl

frontend
must not mark ClockHealth SAFE manually

clock unsafe
may block new risk-increasing actions

clock unsafe
must not force liquidation by itself

clock recovered
must not auto re-enable Live

replay
must remain independent from host wall clock

acceptance controlled time
must remain separate from production clock
```

---

# 4. Supply Chain Invariants

必须永久成立：

```text
every production artifact
must have exact digest

every production artifact
must have BuildIdentity

every BuildIdentity
must bind exact source revision

every BuildIdentity
must bind toolchain versions

every BuildIdentity
must bind dependency lock/resolution evidence

every build
must record dirty-source state

production artifact
must reject dirty source

production deployment
must use immutable digest

production deployment
must not use latest tag

SBOM
must bind exact artifact digest

dependency provenance
must remain inspectable

vulnerability evidence
must record scanner/tool version

license evidence
must record policy version

security waiver
must be explicit, scoped and expiring

frontend
must not edit SBOM

frontend
must not edit dependency graph

frontend
must not approve vulnerability waiver unless formal Human permission exists

frontend
must not update dependencies

frontend
must not rebuild artifact

frontend
must not replace artifact digest

frontend
must not reinterpret FAIL as PASS
```

---

# 5. Runtime Diagnostics Invariants

必须永久成立：

```text
runtime identity
must be backend generated

runtime instance
must bind exact artifact digest

runtime instance
must expose process generation

runtime instance
must expose RuntimeRevision

runtime instance
must expose schema version

runtime instance
must expose config revision/hash

runtime instance
must expose application version

runtime instance
must expose JVM/runtime metadata

runtime instance
must expose start time

runtime instance
must expose safe module/runtime diagnostics

runtime mismatch
must remain explicit

runtime mismatch
must not be silently normalized

frontend
must not execute arbitrary diagnostic command

frontend
must not attach debugger

frontend
must not invoke jcmd arbitrary arguments

frontend
must not download raw heap dump in V1

frontend
must not mutate JVM flags

frontend
must not change logging level globally unless separately governed

frontend
must not restart process

frontend
must not reload classpath

frontend
must not mutate environment variables

diagnostic GET
must be read-only
```

---

# 6. Scope

本规格定义：

```text
Time Overview
ClockHealth
Clock Sources
Host / DB / Exchange Time Samples
Offset / Jitter / Freshness
Process Generation
ReplayClock Boundary
AcceptanceClock Boundary

Runtime Instance Inventory
Runtime Identity
Runtime Revision
Artifact / Image Digest
Schema / Config Binding
Module Version Projection
Runtime Drift
Safe JVM Diagnostics
Process Metadata

Build Identity
Build Input Manifest
Toolchain
Source Revision
Dirty Build State
Artifact Digests
Build Reproducibility Evidence

SBOM
Dependency Inventory
Dependency Provenance
Checksums
License Findings
Vulnerability Findings
Supply-Chain Gate
Waivers

Runtime Diagnostic Findings
Cross-Links to Release / Incident / Readiness / Acceptance
Permissions
REST / SSE
Frontend Structure
Tests
Traceability
Acceptance Criteria
```

---

# 7. Non-Goals

V1 不实现：

```text
SSH shell
web terminal
arbitrary jcmd
remote debugger
JMX write console
heap dump browser download
thread kill
process restart
system time setter
NTP server editor
OS package manager
Maven dependency updater
npm dependency updater
container registry editor
SBOM editor
license-policy editor
arbitrary vulnerability waiver
CI pipeline editor
build execution from browser
classpath mutation
runtime instrumentation upload
```

---

# 8. Routes

正式：

```text
/system/time
/system/runtime
/system/runtime/instances/:runtimeInstanceId
/system/builds
/system/builds/:buildIdentityId
/system/supply-chain
/system/supply-chain/sbom/:sbomId
/system/dependencies
/system/diagnostics
```

---

# 9. Route Names

```text
system.time
system.runtime
system.runtimeInstanceDetail
system.builds
system.buildDetail
system.supplyChain
system.sbomDetail
system.dependencies
system.diagnostics
```

---

# 10. Permissions

复用 canonical catalog：

```text
TIME_DIAGNOSTICS_READ
RUNTIME_READ
RUNTIME_DIAGNOSTICS_READ
BUILD_PROVENANCE_READ
SBOM_READ
DEPENDENCY_READ
SUPPLY_CHAIN_READ
SUPPLY_CHAIN_WAIVER_READ
SUPPLY_CHAIN_WAIVER_APPROVE
DIAGNOSTIC_ARTIFACT_READ
```

实际名称以 12A / 12M / 12N 为准。

---

# 11. No Generic Platform Superuser

禁止：

```text
PLATFORM_ADMIN_ALL
EXECUTE_DIAGNOSTIC_COMMAND
SET_SYSTEM_TIME
RESTART_ANY_PROCESS
UPDATE_DEPENDENCY
```

---

# 12. `/system/time`

职责：

```text
production time authority / health projection
```

---

# 13. Time Overview Sections

至少：

```text
Clock Health
Host Time Sample
Database Time Sample
Exchange Server Time
Offset Summary
Jitter / Stability
Sample Freshness
Process Generation
Clock Incident / Restriction Relations
Recent Unsafe Transitions
ReplayClock Boundary
AcceptanceClock Boundary
```

---

# 14. Clock Health

正式状态建议：

```text
SAFE
DEGRADED
UNSAFE
UNKNOWN
STALE
```

以 12M 正式模型为准。

---

# 15. ClockHealth View

```text
ClockHealthView
├── state
├── evaluatedAt
├── policyVersion
├── hostOffset
├── databaseOffset
├── exchangeOffset
├── maxObservedOffset
├── jitter
├── sampleFreshness
├── processGeneration
├── reasonCodes
├── restrictionRef nullable
├── incidentRef nullable
└── healthHash
```

---

# 16. Clock Sources

至少：

```text
HOST
DATABASE
EXCHANGE
MONOTONIC_PROCESS_CLOCK
```

Replay/Acceptance Clock单独表达。

---

# 17. Time Sample

```text
ClockSampleView
├── sourceType
├── observedAt
├── sourceTimestamp
├── localReferenceTimestamp
├── offsetMillis
├── roundTripMillis nullable
├── sampleAgeMillis
├── state
└── sampleHash
```

---

# 18. Offset Sign Convention

必须在 UI 文档固定。

例如：

```text
positive offset
= source is ahead of local reference
```

不得页面之间相反。

---

# 19. Browser Clock

只允许用于：

```text
display preference
```

不能进入：

```text
ClockHealth
```

---

# 20. Browser Time Drift Banner

如检测浏览器与server差异很大：

可以提示：

```text
Your browser clock differs from QSP server time.
```

但必须标：

```text
UI display warning only
```

---

# 21. Host Time

不暴露：

```text
OS privileged controls
```

---

# 22. Database Time

来源：

```text
PostgreSQL current_timestamp sample
```

或 12M正式采样接口。

---

# 23. Exchange Time

来自 Exchange gateway：

```text
server time sample
```

不得由浏览器直接调用 Binance。

---

# 24. Exchange Time Unavailable

状态：

```text
UNKNOWN
```

不能假定：

```text
0 offset
```

---

# 25. Sample Freshness

必须单独显示：

```text
FRESH
STALE
UNKNOWN
```

---

# 26. Jitter

由 backend计算。

Frontend不得从几条图表点自己决定安全状态。

---

# 27. Clock Policy

显示：

```text
safe offset threshold
unsafe threshold
sample freshness threshold
policy version
```

只读。

---

# 28. No Hardcoded Threshold

Frontend不得写死：

```text
500ms
1000ms
```

除非来自 backend policy。

---

# 29. Unsafe Clock

必须显示：

```text
New risk-increasing activity may be blocked by production safety policy.
```

---

# 30. Unsafe Clock ≠ Liquidation

不得显示：

```text
Sell all positions
```

---

# 31. Clock Recovered

固定提示：

```text
Clock recovery does not automatically re-arm production or enable Live.
```

---

# 32. Process Generation

每次进程启动：

```text
new processGeneration
```

---

# 33. Why Process Generation Matters

用于区分：

```text
pre-restart sample
post-restart sample
```

---

# 34. Old Clock Samples

不得跨 generation错误聚合成当前 health。

---

# 35. Monotonic Clock

UI说明：

```text
used for duration/elapsed-time measurement
not a UTC timestamp source
```

---

# 36. QspClock

生产业务时间：

```text
QspClock
```

提供：

```text
Instant
```

---

# 37. ReplayClock

必须显示：

```text
Historical deterministic clock
not linked to current production wall clock
```

---

# 38. AcceptanceClock

必须显示：

```text
controlled acceptance-only clock
```

---

# 39. Clock Cross-Link

若 unsafe关联 Incident：

跳：

```text
/operations/incidents/:incidentId
```

---

# 40. Clock Cross-Link To Readiness

跳：

```text
/release/readiness
```

---

# 41. `/system/runtime`

职责：

```text
running instance inventory + runtime identity
```

---

# 42. Runtime Instance

```text
RuntimeInstanceView
├── runtimeInstanceId
├── instanceRole
├── environment
├── processGeneration
├── applicationVersion
├── sourceRevision
├── buildIdentityId
├── artifactDigest
├── imageDigest nullable
├── runtimeRevision
├── schemaVersion
├── configRevision
├── configHash
├── startedAt
├── lastHeartbeatAt
├── state
├── clockHealth
├── driftState
└── runtimeIdentityHash
```

---

# 43. Instance Role

V1 Modular Monolith通常：

```text
APPLICATION
```

如果接受 worker isolation：

```text
APPLICATION
WORKER
ACCEPTANCE
```

以实际部署模型为准。

---

# 44. Environment

至少：

```text
DEV
TEST
ACCEPTANCE
PRODUCTION
```

按正式环境定义。

---

# 45. Runtime State

```text
STARTING
RUNNING
DEGRADED
STOPPING
OFFLINE
UNKNOWN
```

---

# 46. Heartbeat ≠ Liveness Authority

Runtime页面显示 instance heartbeat，

但：

```text
Actuator liveness / orchestrator health
```

仍独立。

---

# 47. RuntimeIdentity

正式：

```text
RuntimeIdentityView
├── applicationVersion
├── sourceRevision
├── buildIdentityId
├── artifactDigest
├── imageDigest
├── runtimeRevision
├── javaVersion
├── springBootVersion
├── springModulithVersion
├── osSafeFingerprint
├── processGeneration
└── identityHash
```

---

# 48. Java Version

必须可见：

```text
Java 25.x
```

与 baseline对比。

---

# 49. Spring Versions

必须可见安全 metadata。

---

# 50. Node / Frontend Runtime

前端Build属于静态 artifact。

可在 `/system/runtime` 显示：

```text
frontendBuildIdentity
frontendArtifactDigest
Vite build version
sourceRevision
```

但浏览器自身 Node不存在于生产 runtime时不得伪造。

---

# 51. Runtime Revision

表示：

```text
deterministic Strategy Runtime implementation revision
```

不得与：

```text
app version
```

混为一谈。

---

# 52. Strategy Runtime Binding

跨 link：

```text
StrategyDecision
→ RuntimeRevision
→ Runtime Instance / Build
```

---

# 53. Runtime Drift

```text
RuntimeDriftView
├── driftType
├── expected
├── observed
├── state
├── detectedAt
├── severity
├── reasonCodes
└── incidentRef nullable
```

---

# 54. Drift Types

至少：

```text
ARTIFACT_DIGEST_MISMATCH
IMAGE_DIGEST_MISMATCH
BUILD_IDENTITY_MISMATCH
RUNTIME_REVISION_MISMATCH
SCHEMA_VERSION_MISMATCH
CONFIG_REVISION_MISMATCH
CONFIG_HASH_MISMATCH
TOOLCHAIN_BASELINE_MISMATCH
DEPENDENCY_FINGERPRINT_MISMATCH
UNKNOWN_INSTANCE
```

---

# 55. Drift State

```text
NONE
DETECTED
RECOVERING
RESOLVED
UNKNOWN
```

---

# 56. Drift Detection

backend authority。

---

# 57. No Auto-Fix Runtime Drift

---

# 58. Production Runtime Drift

可能：

```text
Incident
Restriction
Deployment block
Readiness block
```

由 backend governance。

---

# 59. Runtime Instance Detail

Sections：

```text
Identity
Build
Artifact
Runtime Revision
Schema
Configuration
Clock
JVM
Modules
Dependencies
Supply Chain
Diagnostics
Drift
Incidents
Audit
```

---

# 60. JVM Safe Metadata

至少：

```text
javaVersion
vmName
vmVendor
uptime
maxHeap
usedHeap
committedHeap
gcSummary
threadCount
classCount
```

---

# 61. JVM Diagnostics Are Read-Only

---

# 62. No Heap Dump Download V1

原因：

```text
may contain secrets / sensitive data
```

---

# 63. Thread Summary

可以显示：

```text
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
```

aggregate counts。

---

# 64. Thread Dump

如果未来/正式支持：

必须：

```text
restricted
sanitized
bounded
audited
```

V1默认：

```text
not exposed
```

---

# 65. GC Summary

展示：

```text
collector
pause count
pause duration
recent pressure
```

backend聚合。

---

# 66. Heap

只读 telemetry。

---

# 67. No JVM Mutation

禁止：

```text
change Xmx
trigger GC
change system property
reload logging
```

除非未来单独治理。

---

# 68. Module Diagnostics

Spring Modulith模块至少显示：

```text
moduleCode
status
publicApiVersion nullable
eventConsumerHealth
lastError nullable
```

但不暴露 private bean graph。

---

# 69. Module Status

```text
READY
DEGRADED
FAILED
UNKNOWN
```

---

# 70. Module Status ≠ Live Readiness

---

# 71. `/system/builds`

职责：

```text
Build Identity / reproducibility / provenance inventory
```

---

# 72. Build Identity

```text
BuildIdentityView
├── buildIdentityId
├── sourceRevision
├── sourceTreeState
├── buildTimestamp
├── backendArtifactDigest
├── frontendArtifactDigest
├── imageDigest nullable
├── toolchainManifestRef
├── dependencyManifestRef
├── sbomRef
├── provenanceRef
├── reproducibilityState
├── qualityEvidenceRef
└── buildIdentityHash
```

---

# 73. Source Tree State

```text
CLEAN
DIRTY
UNKNOWN
```

---

# 74. Production Candidate

必须：

```text
CLEAN
```

---

# 75. Build Input Manifest

```text
BuildInputManifestView
├── sourceRevision
├── sourceTreeHash
├── javaVersion
├── mavenVersion
├── nodeVersion
├── npm/pnpmVersion if applicable
├── backendDependencyLockHash
├── frontendDependencyLockHash
├── baseImageDigests
├── buildContainerDigest nullable
├── buildFlags
└── manifestHash
```

---

# 76. Toolchain Baseline

目标：

```text
Java 25 LTS
Node.js 24 LTS
Maven approved version
Vite 8
```

以正式 baseline为准。

---

# 77. Build Timestamp

不是 artifact identity。

---

# 78. Artifact Digest

才是 immutable binary identity。

---

# 79. Reproducibility State

```text
VERIFIED_BYTE_IDENTICAL
VERIFIED_FUNCTIONAL_EQUIVALENCE
NOT_VERIFIED
FAILED
INDETERMINATE
```

以 12N正式定义为准。

---

# 80. Rebuild Old Commit

不能替代：

```text
retained old artifact
```

作为 rollback。

---

# 81. Build Detail

Sections：

```text
Source
Input Manifest
Toolchain
Dependencies
Artifacts
Digests
SBOM
Provenance
Reproducibility
Quality Evidence
Release Usage
Runtime Usage
Audit
```

---

# 82. Build vs Release

页面固定：

```text
Build Identity does not imply Release approval.
```

---

# 83. Build Provenance

```text
BuildProvenanceView
├── builderIdentity
├── sourceIdentity
├── buildInputManifestHash
├── outputDigests
├── buildEnvironmentFingerprint
├── toolVersions
├── startedAt
├── completedAt
└── provenanceHash
```

---

# 84. Provenance Integrity

显示：

```text
VERIFIED
FAILED
INDETERMINATE
```

---

# 85. No Browser Build

不存在：

```text
Rebuild
Build Now
```

按钮。

---

# 86. `/system/supply-chain`

职责：

```text
current supply-chain posture
```

---

# 87. Supply Chain Overview

至少：

```text
Current Production Artifact
Build Provenance
SBOM State
Dependency Integrity
Vulnerability Findings
License Findings
Base Image Findings
Expired Waivers
Supply-Chain Gate
Recent Scan
```

---

# 88. SupplyChainGate

```text
PASS
FAIL
INDETERMINATE
BLOCKED
```

---

# 89. Gate ≠ Release Approval

固定 banner。

---

# 90. SBOM

`/system/supply-chain/sbom/:sbomId`

```text
SbomView
├── sbomId
├── artifactDigest
├── format
├── formatVersion
├── componentCount
├── generatedAt
├── generator
├── sbomHash
├── integrityState
└── artifactRef
```

---

# 91. SBOM Formats

可支持：

```text
CycloneDX
SPDX
```

以 12N正式实现。

---

# 92. SBOM Is Immutable

---

# 93. SBOM Component

```text
SbomComponentView
├── componentId
├── ecosystem
├── name
├── version
├── purl nullable
├── licenseSummary
├── checksum
├── direct
├── scope
└── provenanceState
```

---

# 94. Direct / Transitive

必须可区分。

---

# 95. `/system/dependencies`

职责：

```text
dependency inventory / findings
```

---

# 96. Dependency Categories

至少：

```text
MAVEN
NPM
CONTAINER_BASE
OS_PACKAGE if included in SBOM
```

---

# 97. Dependency View

```text
DependencyView
├── dependencyId
├── ecosystem
├── name
├── version
├── direct
├── scopes
├── source
├── checksumState
├── provenanceState
├── vulnerabilityCount
├── licenseState
└── usedByArtifacts
```

---

# 98. No Update Action

Dependencies page：

```text
read-only
```

---

# 99. Vulnerability Finding

```text
VulnerabilityFindingView
├── findingId
├── vulnerabilityId
├── dependencyRef
├── affectedVersion
├── severity
├── scannerRef
├── scannerVersion
├── state
├── detectedAt
├── lastEvaluatedAt
├── waiverRef nullable
├── exploitabilityAssessment nullable
└── findingHash
```

---

# 100. Vulnerability State

```text
OPEN
NOT_AFFECTED
MITIGATED
WAIVED
RESOLVED
INDETERMINATE
```

---

# 101. Severity

来自扫描器/治理归一化：

```text
CRITICAL
HIGH
MEDIUM
LOW
UNKNOWN
```

---

# 102. Severity ≠ Exploitability

单独显示。

---

# 103. Exploitability

如果有：

```text
CONFIRMED
LIKELY
UNLIKELY
NOT_ASSESSED
INDETERMINATE
```

不能前端推断。

---

# 104. License Finding

```text
LicenseFindingView
├── dependencyRef
├── detectedLicenses
├── policyState
├── policyVersion
├── reasonCodes
└── findingHash
```

---

# 105. License Policy State

```text
ALLOWED
REVIEW_REQUIRED
DENIED
UNKNOWN
```

---

# 106. Waiver

```text
SupplyChainWaiverView
├── waiverId
├── findingRefs
├── scope
├── reason
├── residualRisk
├── owner
├── approvedBy
├── approvedAt
├── expiresAt
└── waiverHash
```

---

# 107. Waiver Must Expire

Production vulnerability waiver：

```text
time-bounded
```

---

# 108. Expired Waiver

恢复：

```text
finding blocking state
```

由 backend policy。

---

# 109. Waiver ≠ Finding Resolved

固定语义：

```text
WAIVED
≠ RESOLVED
```

---

# 110. Base Image

必须显示：

```text
image name safe identifier
digest
createdAt
vulnerability summary
provenance
```

---

# 111. No Floating Base Image

Build manifest必须使用：

```text
digest
```

或可验证 immutable identity。

---

# 112. Dependency Lock

Maven依赖本身未必有传统 lock file。

必须记录：

```text
resolved dependency manifest
repository provenance
checksums
```

Frontend只展示正式证据，不发明 lock 机制。

---

# 113. Frontend Lockfile

必须显示：

```text
package-lock / pnpm-lock / equivalent hash
```

以项目实际 package manager为准。

---

# 114. Registry / Repository Provenance

显示 safe：

```text
approved repository code
origin
integrity state
```

不显示 repository credentials。

---

# 115. Unknown Dependency Provenance

Production RC：

可能：

```text
SupplyChainGate BLOCKED
```

按 policy。

---

# 116. Runtime Supply Chain Binding

Runtime detail必须能跳：

```text
artifactDigest
→ BuildIdentity
→ SBOM
→ Dependency Findings
```

---

# 117. Release Binding

Build detail：

```text
usedByReleaseIds
```

---

# 118. Evidence Pack Binding

Supply-chain evidence：

可跳 14M：

```text
EvidenceRecord / EvidencePack
```

---

# 119. `/system/diagnostics`

职责：

```text
safe runtime diagnostic summary
```

---

# 120. Diagnostic Sections

至少：

```text
Runtime Identity
Clock
JVM
Thread Summary
GC
Heap
Database Connectivity
Redis Connectivity
Module Status
Event Processing Lag
Background Job Connectivity
External Gateway Health
Current Drift
Recent Diagnostic Findings
```

---

# 121. Diagnostic Finding

```text
RuntimeDiagnosticFindingView
├── findingId
├── category
├── severity
├── state
├── instanceRef
├── observedAt
├── summary
├── evidenceRefs
├── incidentRef nullable
├── runbookRefs
└── findingHash
```

---

# 122. Diagnostic Categories

至少：

```text
CLOCK
RUNTIME_IDENTITY
HEAP
GC
THREAD
DATABASE_CONNECTIVITY
REDIS_CONNECTIVITY
EVENT_LAG
JOB_RUNTIME
EXTERNAL_GATEWAY
MODULE
CONFIG_DRIFT
SUPPLY_CHAIN
```

---

# 123. Diagnostic Finding State

```text
OPEN
INVESTIGATING
RECOVERED
RESOLVED
INDETERMINATE
```

---

# 124. Finding ≠ Incident

高严重度可以关联 Incident。

---

# 125. Diagnostic Action

V1：

```text
Open Runbook
Open Incident
Open Release
Open Runtime
Open Capacity
```

---

# 126. No "Fix Now"

---

# 127. Database Connectivity

只显示：

```text
connectivity
latency
pool state
schema identity
```

不提供 SQL。

---

# 128. Redis Connectivity

只显示：

```text
connectivity
latency
rebuildable cache state
```

不提供 Redis CLI。

---

# 129. External Gateway

显示：

```text
Market REST
Market WS
Private Stream
Execution REST
AI Provider
Secret Provider
```

按可用模块。

---

# 130. External Gateway Health ≠ Live Readiness

---

# 131. Event Processing Lag

至少：

```text
KlineClosedEvent
Strategy Decision
Trading Job
Recovery Job
```

按实际 event pipeline。

---

# 132. Lag Authority

backend metrics。

---

# 133. Runtime Diagnostic Snapshot

```text
RuntimeDiagnosticSnapshotView
├── runtimeInstanceId
├── capturedAt
├── runtimeIdentityHash
├── clockHealthHash
├── configRevision
├── schemaVersion
├── jvmSummary
├── connectivitySummary
├── moduleSummary
├── driftSummary
└── snapshotHash
```

---

# 134. Snapshot Is Immutable

---

# 135. Snapshot Capture

自动/periodic。

如果提供手工：

```text
Request Diagnostic Snapshot
```

只能收集安全只读数据。

---

# 136. No Raw Memory Capture

---

# 137. API — Time

建议：

```http
GET /api/v1/system/time
GET /api/v1/system/time/samples
GET /api/v1/system/time/policy
GET /api/v1/system/time/transitions
```

---

# 138. No Time Mutation API

不存在：

```text
POST /system/time/set
POST /system/time/sync
```

---

# 139. API — Runtime

```http
GET /api/v1/system/runtime
GET /api/v1/system/runtime/instances
GET /api/v1/system/runtime/instances/{runtimeInstanceId}
GET /api/v1/system/runtime/instances/{runtimeInstanceId}/drift
GET /api/v1/system/runtime/instances/{runtimeInstanceId}/diagnostics
```

---

# 140. No Restart API

不存在：

```text
POST /runtime/{id}/restart
```

---

# 141. API — Builds

```http
GET /api/v1/system/builds
GET /api/v1/system/builds/{buildIdentityId}
GET /api/v1/system/builds/{buildIdentityId}/provenance
GET /api/v1/system/builds/{buildIdentityId}/artifacts
```

---

# 142. No Build API

不存在：

```text
POST /builds
```

用于浏览器触发生产构建。

---

# 143. API — Supply Chain

```http
GET /api/v1/system/supply-chain
GET /api/v1/system/supply-chain/findings
GET /api/v1/system/supply-chain/waivers
GET /api/v1/system/supply-chain/sbom/{sbomId}
GET /api/v1/system/dependencies
GET /api/v1/system/dependencies/{dependencyId}
```

Waiver approval仅如果 12N formal governance支持：

```http
POST /api/v1/system/supply-chain/waivers/{waiverId}/approval-requests
```

---

# 144. API — Diagnostics

```http
GET /api/v1/system/diagnostics
GET /api/v1/system/diagnostics/findings
GET /api/v1/system/diagnostics/snapshots
GET /api/v1/system/diagnostics/snapshots/{snapshotId}
```

可选：

```http
POST /api/v1/system/diagnostics/snapshot-requests
```

必须是 safe read-only capture。

---

# 145. Page Load Read-Only

所有 GET：

```text
must not sync clock
must not restart process
must not trigger build
must not update dependency
must not modify SBOM
must not change JVM
must not repair runtime
```

---

# 146. Idempotency

如果存在：

```text
diagnostic snapshot request
waiver approval request
```

必须：

```text
Idempotency-Key
```

---

# 147. Optimistic Concurrency

Waiver等 mutable governance：

```text
expectedRevision
expectedFindingHash
```

---

# 148. Unknown Outcome

HTTP timeout：

查询 authoritative state。

---

# 149. SSE

可能事件：

```text
ClockHealthChanged
ClockSampleObserved
RuntimeInstanceChanged
RuntimeDriftChanged
RuntimeDiagnosticFindingChanged
BuildEvidenceChanged
SupplyChainFindingChanged
SupplyChainWaiverChanged
DependencyFindingChanged
DiagnosticSnapshotCreated
```

复用正式 event。

---

# 150. SSE Handling

默认：

```text
invalidate + REST refetch
```

---

# 151. Clock Sample Streaming

高频 sample：

不直接每个 event重绘。

使用：

```text
bounded aggregation
throttled UI refresh
```

---

# 152. Duplicate / Out-of-Order

不得：

```text
roll back process generation
roll back config revision
roll back clock health
duplicate findings
```

---

# 153. RESYNC_REQUIRED

REST reload。

---

# 154. Offline

允许 stale read。

任何 governance mutation：

```text
disabled
```

---

# 155. Frontend Structure

建议：

```text
unm/src/pages/system/platform/
├── TimePage.vue
├── RuntimePage.vue
├── RuntimeInstanceDetailPage.vue
├── BuildsPage.vue
├── BuildDetailPage.vue
├── SupplyChainPage.vue
├── SbomDetailPage.vue
├── DependenciesPage.vue
├── DiagnosticsPage.vue
├── components/
│   ├── ClockHealthBadge.vue
│   ├── ClockOffsetPanel.vue
│   ├── ClockSourceTable.vue
│   ├── ClockTransitionTimeline.vue
│   ├── ProcessGenerationPanel.vue
│   ├── RuntimeInstanceTable.vue
│   ├── RuntimeIdentityPanel.vue
│   ├── RuntimeDriftPanel.vue
│   ├── JvmSummaryPanel.vue
│   ├── GcSummaryPanel.vue
│   ├── ThreadSummaryPanel.vue
│   ├── ModuleDiagnosticsTable.vue
│   ├── BuildIdentityPanel.vue
│   ├── BuildInputManifestPanel.vue
│   ├── BuildProvenancePanel.vue
│   ├── ReproducibilityBadge.vue
│   ├── SupplyChainGatePanel.vue
│   ├── SbomSummaryPanel.vue
│   ├── DependencyTable.vue
│   ├── VulnerabilityFindingTable.vue
│   ├── LicenseFindingTable.vue
│   ├── SupplyChainWaiverPanel.vue
│   ├── RuntimeDiagnosticPanel.vue
│   └── DiagnosticFindingTable.vue
├── platform.api.ts
├── platform.types.ts
├── platform.adapters.ts
├── platform.events.ts
└── platform.spec.ts
```

---

# 156. Shared Components

复用：

```text
QspStatusBadge
QspEntityLink
QspUtcTime
QspCopyId
QspStaleBanner
QspUnknownBanner
QspCapabilityPanel
```

---

# 157. Time Visualization

允许：

```text
offset timeline
jitter timeline
source availability
```

---

# 158. Chart Boundaries

图表：

```text
presentation only
```

ClockHealth仍来自 backend。

---

# 159. Clock Timeline

必须按：

```text
processGeneration
```

区段显示。

---

# 160. Cross-Generation Break

图表不得用连续线伪装成同一进程。

---

# 161. Time Display

默认：

```text
UTC authoritative
```

UI可附：

```text
local display
```

但 tooltip显示UTC。

---

# 162. Runtime List Columns

至少：

```text
Instance
Environment
State
Process Generation
Application Version
Artifact Digest
RuntimeRevision
Schema
Config Revision
Clock
Drift
Started At
Last Heartbeat
```

---

# 163. Builds List Columns

至少：

```text
Build ID
Source Revision
Source State
Backend Digest
Frontend Digest
Image Digest
SBOM
Reproducibility
Created
Used By Release
```

---

# 164. Supply Chain Finding Columns

至少：

```text
Finding
Type
Dependency
Version
Severity
State
Exploitability
Waiver
Artifact
Detected
```

---

# 165. Dependency Columns

至少：

```text
Ecosystem
Name
Version
Direct?
Scope
Checksum
Provenance
Vulnerabilities
License
Artifact Count
```

---

# 166. No “Upgrade” Button

---

# 167. SBOM Detail

Sections：

```text
Identity
Artifact
Format
Generator
Integrity
Components
Licenses
Vulnerabilities
Provenance
Evidence Pack Relations
Audit
```

---

# 168. SBOM Large Component List

必须：

```text
server pagination/filter
```

---

# 169. Dependency Search

支持：

```text
name
ecosystem
version
direct/transitive
vulnerability
license state
```

---

# 170. Vulnerability Filters

```text
severity
state
exploitability
waiver
artifact
```

---

# 171. Waiver UX

必须显示：

```text
scope
reason
owner
approvedBy
expiresAt
residual risk
```

---

# 172. No Permanent Waiver Default

---

# 173. Expiring Waiver

明显：

```text
expires soon
```

---

# 174. Waiver Action

如果有权限：

```text
Approve Scoped Waiver
```

而不是：

```text
Ignore
```

---

# 175. Diagnostics Page

不能有：

```text
Execute
Shell
Restart
Kill
Force GC
Dump Heap
```

按钮。

---

# 176. Runtime Drift UX

必须显示：

```text
Expected
Observed
Reason
Detected At
Impact
Incident
```

---

# 177. Current Production Runtime

必须显著：

```text
PRODUCTION
```

且使用 text/icon，不仅颜色。

---

# 178. Runtime / Release Mismatch

例如：

```text
Release says digest A
Runtime reports digest B
```

必须：

```text
CRITICAL / explicit drift
```

---

# 179. Drift ≠ Auto Rollback

---

# 180. Drift Link

跳：

```text
/release/deployments
/operations/incidents
/release/readiness
```

---

# 181. Build Reproducibility UX

显示：

```text
verification method
reference build
result
output digest comparison
```

---

# 182. No “Reproducible” From Same Commit Alone

---

# 183. Supply Chain Gate Detail

展示：

```text
required checks
current results
waivers
blockers
policy version
```

---

# 184. Gate PASS

不等于 Release approval。

---

# 185. Diagnostics Snapshot Download

V1默认：

```text
JSON metadata
```

可下载受控 snapshot if needed。

不包括：

```text
heap dump
secrets
full env
tokens
```

---

# 186. Environment Variables

只显示：

```text
registered safe config provenance
```

不显示 raw process environment。

---

# 187. System Properties

同理：

只 allowlist safe entries。

---

# 188. Classpath

如展示：

只展示 dependency identities。

不暴露 filesystem secrets/path if sensitive。

---

# 189. Security

禁止：

```text
secret
credential
token
Authorization header
raw environment
heap dump
private key
repository credential
registry credential
```

---

# 190. Runtime Diagnostic Artifact

必须：

```text
redacted
bounded
hashable
```

---

# 191. Audit

以下 governance mutation必须 audit：

```text
Supply-chain waiver approval
Diagnostic snapshot request if user-triggered
```

普通 reads：

```text
no noisy business audit
```

---

# 192. Time Unsafe Transition Audit

Clock health transition本身可作为：

```text
operational event
```

不是 Human audit action。

但若触发 safety restriction：

对应 restriction action需 audit/incident evidence。

---

# 193. Build Evidence

Build provenance来源CI/build pipeline。

前端不能创建。

---

# 194. Performance

Time/runtime页面属于高频运营读取。

必须：

```text
bounded snapshots
server aggregation
lazy dependency lists
cursor pagination
```

---

# 195. Operation IDs

建议：

```text
platform.time.current
platform.time.samples
platform.runtime.instances
platform.runtime.instance-detail
platform.runtime.drift
platform.runtime.diagnostics
platform.builds.list
platform.builds.detail
platform.supply-chain.current
platform.supply-chain.findings
platform.sbom.detail
platform.dependencies.list
platform.diagnostics.current
platform.diagnostics.findings
```

---

# 196. Workload Classes

Current runtime/time：

```text
OPERATIONAL
```

large SBOM/dependency:

```text
OPERATIONAL / MAINTENANCE
```

按 12J catalog。

---

# 197. No Supply-Chain Query Starves Live

---

# 198. PostgreSQL Index Expectations

至少：

```text
runtime_instance(environment,state,last_heartbeat_at)
runtime_drift(state,detected_at)
clock_health_transition(observed_at)
build_identity(source_revision,build_timestamp)
build_identity(backend_artifact_digest)
supply_chain_finding(state,severity,detected_at)
supply_chain_finding(dependency_ref,state)
sbom_component(sbom_id,name,version)
dependency_inventory(ecosystem,name,version)
diagnostic_finding(state,severity,observed_at)
```

按正式 schema。

---

# 199. Redis

仅：

```text
cache
```

---

# 200. Runtime Identity Authority

来自：

```text
process self-report
+ release/deployment authoritative registry
```

backend进行比对。

---

# 201. Supply Chain Authority

来自：

```text
Build provenance
SBOM
scanner evidence
policy
```

不是 Redis。

---

# 202. Clock Authority

来自：

```text
backend samples/policy
```

不是浏览器。

---

# 203. Redis Loss

不影响：

```text
BuildIdentity
SBOM
SupplyChain findings
Clock transitions
Runtime drift history
```

正确性。

---

# 204. Accessibility

必须：

```text
Clock state not color-only
Drift state textual
Reproducibility textual
Vulnerability severity textual
Waiver state textual
SupplyChainGate textual
charts have table alternatives
digest copy keyboard accessible
```

---

# 205. Responsive

Desktop优先。

Mobile：

```text
read-only summary
```

不执行 waiver approval。

---

# 206. Backend Tests — Clock

至少：

```text
SAFE
DEGRADED
UNSAFE
UNKNOWN
STALE
host sample
DB sample
Exchange sample
freshness
jitter
process generation
```

---

# 207. No Browser Clock Authority Test

API/backend不会接受：

```text
browserTimestamp
```

作为 ClockHealth authority。

---

# 208. QspClock Architecture Test

业务模块禁止：

```text
Instant.now()
System.currentTimeMillis()
```

按 12M architecture rules。

---

# 209. Replay Clock Test

相同历史输入：

```text
host wall clock changes
→ replay result unchanged
```

---

# 210. Monotonic Duration Test

wall clock jump：

```text
elapsed duration measurement remains valid
```

---

# 211. Clock Unsafe Safety Test

```text
Clock UNSAFE
→ new entry blocked according to policy
```

---

# 212. Clock Recovery No Auto Live Test

```text
UNSAFE → SAFE
→ Live/Guard unchanged
```

---

# 213. Process Generation Test

restart：

```text
new generation
old sample not treated as current
```

---

# 214. Backend Tests — Runtime Identity

覆盖：

```text
artifact digest
image digest
source revision
build identity
runtime revision
schema
config revision/hash
process generation
```

---

# 215. Runtime Drift Tests

逐项：

```text
artifact mismatch
config mismatch
schema mismatch
runtime revision mismatch
unknown instance
```

---

# 216. Drift No Auto-Fix Test

---

# 217. Backend Tests — Build

至少：

```text
clean source
dirty source
toolchain manifest
artifact digest
BuildIdentity hash
reproducibility
provenance
```

---

# 218. Dirty Build Production Test

```text
DIRTY
→ cannot become valid production candidate
```

---

# 219. Same Commit Different Build Test

构建输入变化：

```text
same sourceRevision
different BuildIdentity / artifact digest
```

---

# 220. Rebuild Is Not Rollback Test

旧commit重新build：

```text
not accepted as exact retained artifact rollback identity
```

---

# 221. Backend Tests — SBOM

覆盖：

```text
artifact binding
format
component inventory
hash
immutability
direct/transitive
```

---

# 222. Dependency Integrity Tests

```text
checksum valid
checksum fail
provenance unknown
```

---

# 223. Vulnerability Tests

覆盖：

```text
severity
state
scanner version
exploitability
waiver
expiry
```

---

# 224. Waiver Expiry Test

expired：

```text
no longer suppresses blocking state
```

---

# 225. License Tests

```text
ALLOWED
REVIEW_REQUIRED
DENIED
UNKNOWN
```

---

# 226. SupplyChainGate Tests

```text
PASS
FAIL
INDETERMINATE
BLOCKED
```

---

# 227. Gate No Release Authority Test

PASS：

```text
Release state unchanged
```

---

# 228. Backend Tests — Diagnostics

覆盖：

```text
JVM summary
heap
GC
thread counts
module states
DB connectivity
Redis connectivity
gateway health
event lag
diagnostic finding
snapshot
```

---

# 229. No Diagnostic Mutation Test

API不存在：

```text
restart
set time
force GC
jcmd arbitrary
heap dump
```

---

# 230. Diagnostic Snapshot Secret Test

known secret fixture：

不得出现在 snapshot。

---

# 231. GET Read-Only Tests

所有 Platform GET：

```text
no clock sync
no process restart
no build
no dependency update
no JVM mutation
```

---

# 232. Idempotency Tests

覆盖：

```text
snapshot request
waiver approval
```

如实现。

---

# 233. Concurrency Tests

stale waiver revision：

```text
409
```

---

# 234. Permission Tests

至少：

```text
VIEWER
AUDITOR
SYSTEM_ADMIN
release/security governance role
```

验证 read vs waiver approve。

---

# 235. PostgreSQL Testcontainers

覆盖：

```text
runtime instances
drift
clock transition
build identity
findings
SBOM metadata
dependency filters
diagnostic findings
```

---

# 236. No H2

---

# 237. Redis Loss Tests

平台诊断 authority不变。

---

# 238. Frontend Unit Tests — Time

覆盖：

```text
SAFE
UNSAFE
UNKNOWN
STALE
host/db/exchange sources
generation
no browser authority
```

---

# 239. Frontend Unit Tests — Runtime

覆盖：

```text
identity
digest
runtime revision
schema
config
drift
JVM metadata
```

---

# 240. Frontend Unit Tests — Builds

覆盖：

```text
clean/dirty
digests
toolchain
provenance
reproducibility
```

---

# 241. Frontend Unit Tests — Supply Chain

覆盖：

```text
SBOM
dependency
vulnerability
license
waiver
gate
```

---

# 242. Frontend Unit Tests — Diagnostics

覆盖：

```text
heap
GC
threads
modules
connectivity
findings
no mutation buttons
```

---

# 243. Secret Render Test

已知secret：

```text
not in DOM
```

---

# 244. SSE Tests

覆盖：

```text
ClockHealthChanged
RuntimeDriftChanged
SupplyChainFindingChanged
WaiverChanged
DiagnosticFindingChanged
duplicate
out-of-order
disconnect
RESYNC_REQUIRED
```

---

# 245. Accessibility Tests

badges/charts/tables/copy controls。

---

# 246. Playwright Scenarios

至少：

```text
E2E-UI-PLATFORM-CLOCK-UNSAFE-001
E2E-UI-PLATFORM-CLOCK-RECOVERY-001
E2E-UI-PLATFORM-RUNTIME-IDENTITY-001
E2E-UI-PLATFORM-RUNTIME-DRIFT-001
E2E-UI-PLATFORM-BUILD-PROVENANCE-001
E2E-UI-PLATFORM-SAME-COMMIT-DIFFERENT-BUILD-001
E2E-UI-PLATFORM-SBOM-001
E2E-UI-PLATFORM-SUPPLY-CHAIN-WAIVER-001
E2E-UI-PLATFORM-SUPPLY-CHAIN-GATE-001
E2E-UI-PLATFORM-DIAGNOSTICS-READONLY-001
E2E-UI-PLATFORM-PERMISSION-001
E2E-UI-PLATFORM-SSE-RESYNC-001
```

---

# 247. E2E — Clock Unsafe

```text
host/DB/Exchange offset exceeds policy
→ ClockHealth UNSAFE
→ UI shows exact sources/reasons
→ new-entry safety blocker visible
→ no automatic liquidation
```

---

# 248. E2E — Clock Recovery

```text
UNSAFE
→ samples recover
→ SAFE
→ Incident/restriction may remain
→ Guard/Live unchanged
```

---

# 249. E2E — Runtime Identity

```text
deployment exact digest A
→ runtime reports digest A
→ BuildIdentity B
→ runtime revision R
→ schema/config exact match
→ drift NONE
```

---

# 250. E2E — Runtime Drift

```text
deployment expects digest A
→ test runtime reports digest B
→ ARTIFACT_DIGEST_MISMATCH
→ Incident/readiness relation visible
→ no auto rollback
```

---

# 251. E2E — Build Provenance

```text
source revision
→ clean source
→ toolchain manifest
→ dependency resolution
→ artifact digest
→ SBOM
→ provenance
→ BuildIdentity
```

全部可追溯。

---

# 252. E2E — Same Commit Different Build

```text
same source revision
→ change build input/toolchain in controlled fixture
→ different BuildIdentity
→ different artifact digest
→ UI does not merge them
```

---

# 253. E2E — SBOM

```text
artifact
→ exact SBOM
→ components
→ direct/transitive
→ licenses
→ vulnerabilities
```

---

# 254. E2E — Supply Chain Waiver

```text
HIGH finding
→ scoped Human waiver
→ state WAIVED
→ expiry visible
→ finding not RESOLVED
→ expiry restores blocking policy
```

---

# 255. E2E — SupplyChainGate

```text
required evidence PASS
→ SupplyChainGate PASS
→ Release not auto-approved
→ Live unchanged
```

---

# 256. E2E — Diagnostics Read-Only

```text
open diagnostics
→ inspect JVM/DB/Redis/modules
→ no shell
→ no restart
→ no set-time
→ no heap dump
→ no force-GC
```

---

# 257. E2E — Permission

```text
RUNTIME_READ only
→ inspect runtime
→ cannot approve supply-chain waiver
→ direct API denied
```

---

# 258. E2E — SSE Resync

```text
ClockHealth / RuntimeDrift changes while disconnected
→ reconnect
→ RESYNC_REQUIRED
→ authoritative reload
→ stale safe/healthy state not retained
```

---

# 259. Traceability Requirements

13C 至少新增：

```text
QSP-14N-REQ-001 production domain time must use UTC Instant/QspClock and deterministic replay must remain independent of host wall clock
QSP-14N-REQ-002 ClockHealth must remain backend-authoritative and browser time must never become production clock authority
QSP-14N-REQ-003 clock recovery must not automatically clear restrictions, arm Guard or enable Live
QSP-14N-REQ-004 duration measurement must use monotonic timing where wall-clock jumps would make elapsed-time calculation unsafe
QSP-14N-REQ-005 every production runtime instance must bind exact BuildIdentity, artifact digest, RuntimeRevision, schema version and config revision/hash
QSP-14N-REQ-006 runtime identity drift must remain explicit and must not be silently auto-corrected
QSP-14N-REQ-007 same source revision must not imply same BuildIdentity or artifact digest
QSP-14N-REQ-008 production artifacts must be immutable digest-addressed and dirty-source builds must not become production candidates
QSP-14N-REQ-009 SBOM must bind exact artifact digest and must remain immutable
QSP-14N-REQ-010 vulnerability severity, exploitability, waiver and resolution must remain distinct concepts
QSP-14N-REQ-011 supply-chain waivers must be scoped, Human-governed where required and time-bounded
QSP-14N-REQ-012 SupplyChainGate PASS must not imply Release Approval, Production Acceptance, Readiness or Live Enable
QSP-14N-REQ-013 Platform Diagnostics must remain read-only and must not expose shell, arbitrary jcmd, process restart, system-time mutation, heap dump or dependency update controls
QSP-14N-REQ-014 runtime diagnostic artifacts must be bounded and secret-safe
QSP-14N-REQ-015 page load/read-only inspection must not mutate clock, runtime, build, dependencies, JVM or supply-chain state
QSP-14N-REQ-016 platform governance mutations must be typed, permissioned, idempotent/revision-bound where applicable and audited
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
```

---

# 260. Required Documentation

Codex必须生成：

```text
docs/frontend/TIME-GOVERNANCE-CONSOLE.md
docs/frontend/RUNTIME-IDENTITY-DIAGNOSTICS.md
docs/frontend/BUILD-PROVENANCE-UX.md
docs/frontend/SBOM-DEPENDENCY-UX.md
docs/frontend/SUPPLY-CHAIN-GOVERNANCE.md
docs/frontend/RUNTIME-DIAGNOSTICS-READONLY-BOUNDARY.md
```

---

# 261. `TIME-GOVERNANCE-CONSOLE.md`

至少：

```text
QspClock
ClockHealth
host/db/exchange sources
offset
jitter
freshness
process generation
ReplayClock
AcceptanceClock
```

---

# 262. `RUNTIME-IDENTITY-DIAGNOSTICS.md`

至少：

```text
RuntimeInstance
BuildIdentity
artifact digest
RuntimeRevision
schema
config
drift
JVM
modules
```

---

# 263. `BUILD-PROVENANCE-UX.md`

至少：

```text
source revision
clean/dirty
toolchain
input manifest
artifacts
digests
reproducibility
provenance
```

---

# 264. `SBOM-DEPENDENCY-UX.md`

至少：

```text
SBOM
components
direct/transitive
checksums
provenance
licenses
vulnerabilities
```

---

# 265. `SUPPLY-CHAIN-GOVERNANCE.md`

至少：

```text
gate
findings
scanner evidence
waivers
expiry
release/evidence-pack relations
```

---

# 266. `RUNTIME-DIAGNOSTICS-READONLY-BOUNDARY.md`

至少：

```text
safe metadata
JVM summary
thread aggregate
GC
connectivity
forbidden shell/restart/time-set/heap-dump/jcmd
```

---

# 267. Implementation Tasks

## Task 1 — ClockHealth Read Model

Host / DB / Exchange / freshness / jitter / policy。

## Task 2 — Time Console

`/system/time` + generation-aware charts。

## Task 3 — QspClock Architecture Enforcement

architecture tests / no direct wall-clock calls。

## Task 4 — Runtime Instance Inventory

identity/build/runtime/schema/config binding。

## Task 5 — Runtime Drift

typed mismatch detection。

## Task 6 — JVM Safe Diagnostics

heap/GC/thread counts/module summaries。

## Task 7 — Build Identity

source/input/toolchain/digests。

## Task 8 — Build Provenance / Reproducibility

read-only evidence。

## Task 9 — SBOM

artifact-bound immutable read model。

## Task 10 — Dependency Inventory

Maven/npm/container/base dependencies。

## Task 11 — Vulnerability / License Findings

typed scanner/policy state。

## Task 12 — Supply-Chain Gate

current evidence / blockers。

## Task 13 — Waiver Governance

scoped/time-bounded Human approval if supported。

## Task 14 — Runtime Diagnostics

safe read-only snapshots/findings。

## Task 15 — Cross Links

Release / Acceptance / Incident / Readiness / Evidence Pack。

## Task 16 — SSE

Clock/Runtime/Drift/SupplyChain/Diagnostics。

## Task 17 — Permissions

backend + frontend UX filtering。

## Task 18 — Idempotency / Concurrency

waiver/snapshot requests。

## Task 19 — Security

secret-safe snapshots / no raw env / no heap dump。

## Task 20 — Performance

bounded aggregation/pagination。

## Task 21 — Accessibility

states/charts/tables。

## Task 22 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 23 — Traceability

13C requirements/scenarios。

## Task 24 — Documentation

生成第 260 节文档。

---

# 268. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /system/time
- /system/runtime
- /system/runtime/instances/:id
- /system/builds
- /system/builds/:id
- /system/supply-chain
- /system/supply-chain/sbom/:id
- /system/dependencies
- /system/diagnostics

Time:
- QspClock:
- UTC Instant:
- ClockHealth:
- host sample:
- DB sample:
- Exchange sample:
- offset:
- jitter:
- freshness:
- process generation:
- ReplayClock boundary:
- AcceptanceClock boundary:
- unsafe safety integration:
- no auto Live:

Runtime:
- instances:
- application version:
- source revision:
- BuildIdentity:
- artifact digest:
- image digest:
- RuntimeRevision:
- schema:
- config revision/hash:
- process generation:
- state:
- drift:

JVM Diagnostics:
- Java version:
- heap:
- GC:
- threads:
- modules:
- no heap dump:
- no jcmd:
- no restart:

Build:
- clean/dirty:
- input manifest:
- toolchain:
- dependency resolution:
- artifact digests:
- image digest:
- reproducibility:
- provenance:

SBOM:
- artifact binding:
- format:
- integrity:
- components:
- direct/transitive:
- hashes:

Dependencies:
- Maven:
- NPM:
- container/base:
- provenance:
- checksums:
- licenses:
- vulnerabilities:

Supply Chain:
- current artifact:
- findings:
- severity:
- exploitability:
- scanner:
- waiver:
- expiry:
- gate:
- no Release authority:

Diagnostics:
- runtime identity:
- clock:
- DB:
- Redis:
- event lag:
- gateways:
- findings:
- snapshots:
- read-only boundary:

Capabilities:
- waiver:
- snapshot:
- blockers:
- revisions:

SSE:
- clock:
- runtime:
- drift:
- findings:
- waivers:
- diagnostics:
- resync:

Permissions:
- time:
- runtime:
- build:
- supply chain:
- waiver:
- diagnostics:
- server enforcement:

Security:
- no secret:
- no raw env:
- no heap dump:
- no repository credentials:
- no registry credentials:
- no shell:
- no time mutation:
- no process restart:

Performance:
- operation IDs:
- workload classes:
- pagination:
- indexes:
- clock aggregation:

Accessibility:
- clock:
- runtime:
- drift:
- supply chain:
- diagnostics:

Traceability:
- QSP-14N requirements:
- E2E scenarios:

Documentation:
- TIME-GOVERNANCE-CONSOLE.md
- RUNTIME-IDENTITY-DIAGNOSTICS.md
- BUILD-PROVENANCE-UX.md
- SBOM-DEPENDENCY-UX.md
- SUPPLY-CHAIN-GOVERNANCE.md
- RUNTIME-DIAGNOSTICS-READONLY-BOUNDARY.md

Tests:
- backend:
- PostgreSQL:
- Redis loss:
- frontend:
- Playwright:

Verification:
- mvn test
- mvn verify
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- traceability validation

Changed files:
- ...

Deferred:
- shell terminal
- arbitrary jcmd
- remote debugger
- process restart UI
- heap dump download
- system-time mutation
- dependency updater
- build execution
- SBOM editor
- CI pipeline editor

TODO:
- ...

Blockers:
- ...
```

---

# 269. Acceptance Criteria

必须满足：

1. Wall Clock ≠ Monotonic Clock。
2. Wall Clock ≠ ReplayClock。
3. ReplayClock ≠ AcceptanceClock。
4. ClockHealth ≠ App Health。
5. ClockHealth ≠ Live Readiness。
6. Clock recovered ≠ Live re-armed。
7. Host Time ≠ DB Time。
8. DB Time ≠ Exchange Time。
9. observed offset ≠ correction。
10. duration ≠ wall timestamp delta。
11. process start ≠ process generation。
12. source revision ≠ BuildIdentity。
13. BuildIdentity ≠ Release identity。
14. Release ≠ Runtime instance。
15. tag ≠ digest。
16. same commit ≠ same build。
17. RuntimeRevision ≠ StrategyVersion。
18. RuntimeRevision ≠ ConfigRevision。
19. ConfigRevision ≠ SchemaVersion。
20. SBOM ≠ vulnerability scan。
21. vulnerability severity ≠ exploitability。
22. checksum ≠ provenance。
23. reproducible build ≠ production correctness。
24. diagnostics ≠ admin shell。
25. domain time uses UTC Instant/QspClock。
26. no direct business `Instant.now()`。
27. no direct business `System.currentTimeMillis()`。
28. monotonic duration完成。
29. backend authoritative ClockHealth完成。
30. no browser clock authority。
31. no system time mutation。
32. clock unsafe may restrict entry。
33. no forced liquidation from clock。
34. recovery no auto Live。
35. exact production artifact digest完成。
36. BuildIdentity完成。
37. source revision binding完成。
38. toolchain binding完成。
39. dependency evidence完成。
40. dirty build rejection完成。
41. immutable digest deploy identity完成。
42. no latest production identity。
43. SBOM exact artifact binding完成。
44. vulnerability scanner identity完成。
45. license policy version完成。
46. waiver scoped/expiring完成。
47. no frontend SBOM edit。
48. no dependency update。
49. no browser build。
50. RuntimeInstance exact identity完成。
51. process generation完成。
52. RuntimeRevision完成。
53. schema/config binding完成。
54. runtime mismatch explicit完成。
55. no drift auto-fix。
56. no arbitrary diagnostics command。
57. no debugger。
58. no jcmd arbitrary。
59. no heap dump download。
60. no JVM flag mutation。
61. no process restart。
62. GET diagnostics read-only。
63. routes完成。
64. permissions完成。
65. no platform wildcard。
66. Time Overview完成。
67. ClockHealth states完成。
68. source samples完成。
69. offset sign convention完成。
70. browser warning non-authority完成。
71. Exchange unavailable→UNKNOWN完成。
72. freshness完成。
73. jitter backend authority完成。
74. policy display完成。
75. no hardcoded thresholds。
76. process generation timeline完成。
77. cross-generation break完成。
78. ReplayClock boundary完成。
79. AcceptanceClock boundary完成。
80. runtime inventory完成。
81. JVM safe metadata完成。
82. thread aggregate完成。
83. GC summary完成。
84. module diagnostics完成。
85. Build list/detail完成。
86. BuildInputManifest完成。
87. toolchain baseline显示完成。
88. reproducibility state完成。
89. rebuild-old-commit≠rollback完成。
90. provenance完成。
91. Supply Chain overview完成。
92. SupplyChainGate完成。
93. SBOM完成。
94. component direct/transitive完成。
95. Dependencies page完成。
96. no upgrade button。
97. Vulnerability findings完成。
98. Exploitability独立完成。
99. License findings完成。
100. Waiver完成。
101. waiver expiry完成。
102. WAIVED≠RESOLVED完成。
103. base image digest完成。
104. frontend lock hash完成。
105. repository provenance safe完成。
106. runtime→build→SBOM chain完成。
107. Evidence Pack links完成。
108. Diagnostics page完成。
109. no fix-now完成。
110. DB diagnostics read-only。
111. Redis diagnostics read-only。
112. gateway health完成。
113. event lag完成。
114. diagnostic snapshot完成。
115. no raw memory capture。
116. APIs完成。
117. no time mutation API。
118. no restart API。
119. no browser build API。
120. GET read-only完成。
121. idempotency完成。
122. concurrency完成。
123. SSE完成。
124. high-frequency clock throttling完成。
125. duplicate/out-of-order safe完成。
126. offline mutation disabled。
127. frontend structure完成。
128. list columns完成。
129. no update actions完成。
130. large SBOM pagination完成。
131. filtering完成。
132. no permanent waiver default。
133. Diagnostics no dangerous buttons。
134. production runtime badge完成。
135. mismatch critical drift完成。
136. no drift auto rollback。
137. reproducibility method visible。
138. gate detail完成。
139. safe snapshot download only。
140. no raw env完成。
141. safe classpath identity完成。
142. secret-safe diagnostics完成。
143. audit governance mutations完成。
144. performance bounded完成。
145. operation IDs完成。
146. indexes完成。
147. Redis non-authority完成。
148. accessibility完成。
149. Clock backend tests完成。
150. browser clock authority test完成。
151. QspClock architecture test完成。
152. ReplayClock test完成。
153. monotonic duration test完成。
154. clock unsafe safety test完成。
155. recovery no-auto-live test完成。
156. process generation test完成。
157. Runtime identity tests完成。
158. drift tests完成。
159. no auto-fix drift test完成。
160. Build tests完成。
161. dirty build production test完成。
162. same commit different build test完成。
163. rebuild-is-not-rollback test完成。
164. SBOM tests完成。
165. dependency integrity tests完成。
166. vulnerability tests完成。
167. waiver expiry test完成。
168. license tests完成。
169. SupplyChainGate tests完成。
170. gate no release authority test完成。
171. diagnostics backend tests完成。
172. no diagnostic mutation tests完成。
173. snapshot secret test完成。
174. GET read-only tests完成。
175. idempotency tests完成。
176. concurrency tests完成。
177. permission tests完成。
178. PostgreSQL Testcontainers完成。
179. no H2完成。
180. Redis loss完成。
181. frontend Time tests完成。
182. frontend Runtime tests完成。
183. frontend Build tests完成。
184. frontend Supply Chain tests完成。
185. frontend Diagnostics tests完成。
186. secret DOM test完成。
187. SSE tests完成。
188. accessibility tests完成。
189. Clock Unsafe E2E完成。
190. Clock Recovery E2E完成。
191. Runtime Identity E2E完成。
192. Runtime Drift E2E完成。
193. Build Provenance E2E完成。
194. Same Commit Different Build E2E完成。
195. SBOM E2E完成。
196. Supply Chain Waiver E2E完成。
197. SupplyChainGate E2E完成。
198. Diagnostics Read-Only E2E完成。
199. Permission E2E完成。
200. SSE Resync E2E完成。
201. traceability登记完成。
202. docs生成完成。
203. `mvn test`通过。
204. `mvn verify`通过。
205. frontend lint通过。
206. frontend typecheck通过。
207. frontend unit tests通过。
208. frontend build通过。
209. Playwright通过。

---

# 270. Final Constraint

Time Governance 必须始终遵循：

```text
Host / DB / Exchange samples
→ backend policy
→ ClockHealth
→ Safety projection
```

绝不：

```text
browser clock
→ production authority
```

Duration必须：

```text
monotonic timing
```

Replay必须：

```text
ReplayClock
→ deterministic historical time
```

绝不依赖：

```text
current host wall clock
```

Runtime Identity 必须始终遵循：

```text
Runtime Instance
→ Process Generation
→ BuildIdentity
→ Artifact Digest
→ RuntimeRevision
→ SchemaVersion
→ ConfigRevision / ConfigHash
```

任何不一致：

```text
→ explicit RuntimeDrift
```

绝不：

```text
silently normalize
```

Build / Supply Chain 必须始终遵循：

```text
Source Revision
→ Build Input Manifest
→ Toolchain
→ Dependency Resolution
→ Immutable Artifact Digest
→ SBOM
→ Provenance
→ Security / License Evidence
→ SupplyChainGate
```

而：

```text
SupplyChainGate PASS
≠ Release Approval
≠ Production Acceptance
≠ Readiness
≠ Live Enable
```

Vulnerability Governance 必须始终遵循：

```text
Finding
→ Severity
→ Exploitability Assessment
→ Policy
→ Remediation / Scoped Waiver
```

并且：

```text
WAIVED
≠ RESOLVED
```

Runtime Diagnostics 必须始终遵循：

```text
observe
→ diagnose
→ cross-link to governed response
```

绝不：

```text
diagnostics
→ shell
→ restart
→ set time
→ force GC
→ heap dump
→ dependency update
```

必须始终成立：

```text
ClockHealth
= authoritative backend evaluation of production time trustworthiness

ProcessGeneration
= identity of one concrete process lifetime

RuntimeInstance
= exact running process identity

BuildIdentity
= immutable identity of a build from exact source/input/toolchain

RuntimeRevision
= deterministic strategy runtime implementation revision

SBOM
= immutable component inventory bound to exact artifact

DependencyFinding
= supply-chain evidence, not an update command

SupplyChainGate
= supply-chain validation result, not release authority

RuntimeDiagnosticSnapshot
= safe immutable read-only diagnostic projection

Platform Time / Supply Chain / Runtime Diagnostics Console
= provenance and diagnosis surface, never a production shell
```

只有当 QSP 能明确回答：

```text
当前Host、PostgreSQL和Exchange时间分别偏差多少？
ClockHealth为什么是SAFE/UNSAFE，它使用了哪个policy？
为什么浏览器本地时间永远不能决定Production clock safety？
为什么wall-clock恢复后Live不会自动重新启用？
这个运行进程到底来自哪个BuildIdentity和artifact digest？
它的RuntimeRevision、SchemaVersion和ConfigRevision分别是什么？
同一个Git commit为什么仍然可能产生不同BuildIdentity？
当前SBOM到底对应哪个artifact？
某个CVE是HIGH，但是否真的可利用？
为什么WAIVED不等于RESOLVED？
为什么SupplyChainGate PASS仍然不能批准Release？
Runtime与Deployment记录digest不一致时为什么必须显式报Drift？
为什么Diagnostics页面只能观察JVM/DB/Redis状态，却不能Restart、Set Time或执行jcmd？
```

QSP 才真正拥有一个能够证明运行时身份、时间可信度和供应链来源的 Platform Diagnostics Console，而不是一个隐藏着生产Shell能力的“高级系统设置”页面。
