# QSP-12N Dependency Supply Chain 与 Build Reproducibility v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Dependency Governance / Software Supply Chain / SBOM / Build Provenance / Reproducible Build  
> **Primary Areas**: monorepo root, `unx`, `unm`, `docker/`, CI, release pipeline  
> **Backend**: Java 25 / Maven / Spring Boot 4.1.1  
> **Frontend**: Node.js 24 LTS / npm-compatible package manager / Vite 8  
> **Container**: Docker / OCI-compatible images  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md`

---

# 1. Objective

QSP 进入生产后，真正被部署的并不只是“我们的代码”。

实际运行软件由以下共同构成：

```text
QSP source code
+ Maven dependencies
+ npm dependencies
+ transitive dependencies
+ JDK
+ Node.js
+ Maven plugins
+ Vite / frontend toolchain
+ Docker base images
+ PostgreSQL / Redis images
+ OS packages
+ CI runner/tooling
+ generated jOOQ/OpenAPI artifacts
+ build configuration
```

如果供应链与构建没有正式治理，会出现：

```text
同一个 Git commit 两次构建出不同 artifact
SNAPSHOT / floating version 悄悄变化
npm lockfile 与 package.json 不一致
Maven plugin 版本没固定
Dockerfile 使用 latest
基础镜像 tag 未变但内容已变化
transitive dependency 更新后测试环境与生产不一致
依赖仓库被替换或恶意包混入
CI 下载未经验证的二进制
SBOM 缺失，事故时不知道受影响组件
高危漏洞发现后无法确认哪些 Release 正在使用
许可证变化未经审查
重新构建旧 commit 后误以为“还是原来的 Release”
生产镜像与通过测试的镜像不是同一 digest
构建过程中读取本机未声明工具导致不可重现
前端和后端分别从不同 dependency state 构建
```

12N 正式建立：

```text
Declared Dependencies
→ Locked / Resolved Dependency Graph
→ Trusted Repositories
→ Dependency Verification
→ Build Environment Fingerprint
→ Deterministic Build Inputs
→ Build
→ Artifact Digest
→ SBOM
→ Provenance
→ Security / License Evaluation
→ Release Manifest
→ Immutable Artifact Promotion
```

核心原则：

> **QSP 生产部署的对象必须是“已经被测试并具有明确来源、依赖图、SBOM、构建环境与不可变 Digest 的 Artifact”，而不是“某个 Git 分支当前重新 build 出来的东西”。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Git Revision
≠ Build Artifact

Build Artifact
≠ Release

Release
≠ Deployment

Dependency Declaration
≠ Resolved Dependency Graph

Direct Dependency
≠ Complete Dependency Set

Version Tag
≠ Immutable Content

Docker Tag
≠ Image Digest

latest
≠ Version

SBOM
≠ Vulnerability Scan

Vulnerability Scan
≠ Security Guarantee

Known CVE
≠ Confirmed Exploitability

No Known CVE
≠ Safe Dependency

License Metadata
≠ Legal Approval

Checksum
≠ Signature

Signature
≠ Trust By Itself

Rebuild Same Commit
≠ Same Artifact

Reproducible Build
≠ Same Deployment Configuration

Package Lock
≠ Source Authenticity

CI PASS
≠ Supply Chain Approved

Dependency Upgrade
≠ Routine No-Risk Change

Transitive Upgrade
≠ Invisible Change

Generated Code
≠ Uncontrolled Build Input
```

---

# 3. Core Invariants

必须永久成立：

```text
production artifact
must have immutable digest

production deployment
must reference exact artifact digest

Docker production image
must not use floating latest tag as identity

base images
must be pinned by digest for release builds

Maven dependency versions
must be deterministically resolved

Maven plugin versions
must be explicitly managed

frontend dependency graph
must be lockfile-controlled

CI install
must honor lockfile exactly

lockfile changes
must be reviewed as dependency changes

transitive dependencies
must be included in SBOM

production release
must include backend SBOM

production release
must include frontend SBOM

container release
must include image/base-image provenance

artifact under test
must be the artifact promoted to release

rebuilding source
must create a new build identity even if Git revision is unchanged

dependency repositories
must be allowlisted

arbitrary HTTP dependency repositories
must be forbidden

dependency checksum/integrity verification
must be enabled where ecosystem supports it

build must not require production secrets

build must not embed production secrets

source tree must be clean for production release build

release build
must record dependency-lock hashes

release build
must record toolchain versions

release build
must record container base-image digests

release build
must record generated-code inputs

security scan
must evaluate exact resolved artifact/dependency set

license scan
must evaluate exact resolved dependency set

critical unresolved supply-chain finding
must block release according to policy

waiver
must not mutate scan result to PASS

dependency update
must pass normal quality gates

dependency update
must not bypass regression / determinism tests

SBOM/provenance
must bind exact artifact digest

artifact registry
must be immutable for released digests

released artifact
must not be overwritten in place
```

---

# 4. Scope

本规格定义：

```text
DependencySource
DependencyRepositoryPolicy
DependencyLockState
ResolvedDependencyGraph
DependencyComponent
DependencyIntegrityEvidence
DependencyRiskFinding
VulnerabilityFinding
LicenseFinding
DependencyException
SupplyChainPolicyVersion
SBOM
BuildToolchainSnapshot
BuildEnvironmentFingerprint
BuildInputManifest
BuildIdentity
BuildProvenance
ArtifactDescriptor
ArtifactDigest
ContainerImageDescriptor
BaseImageDescriptor
GeneratedCodeManifest
ReproducibilityComparison
ArtifactPromotion
SupplyChainGate
DependencyUpgradePlan
DependencyDrift
Registry Integrity
CI Integration
Release Integration
RBAC
Frontend
Observability
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
private package registry product
custom Maven repository manager
custom npm registry
custom container registry
fully hermetic Nix/Bazel build conversion
air-gapped build farm
hardware-backed signing service
full SLSA implementation requirement
full in-toto framework requirement
automatic legal license approval
automatic dependency upgrade bot with merge authority
automatic CVE exploitability proof
source-code escrow
reproducible PostgreSQL/Redis upstream binaries
```

---

# 6. Dependency Ecosystems

QSP V1 正式管理：

```text
MAVEN
NPM
OCI_CONTAINER
OS_PACKAGE
BUILD_TOOL
GENERATED_CODE
```

---

# 7. Maven Dependency Governance

所有 backend dependency：

```text
groupId
artifactId
version
scope
```

必须可解析到稳定版本。

---

# 8. No Production SNAPSHOT

生产 release：

```text
SNAPSHOT dependency = forbidden
```

包括：

```text
direct
transitive
plugin
internal artifact
```

除非未来有专门内部 immutable snapshot policy；V1不支持。

---

# 9. Maven Dependency Management

版本优先由：

```text
dependencyManagement / BOM
```

统一治理。

---

# 10. Plugin Management

所有影响 build 输出的 Maven plugin：

```text
compiler
surefire
failsafe
spring-boot
flyway
jooq
openapi
sbom
```

必须：

```text
explicit version / managed version
```

---

# 11. No Floating Plugin Version

不能依赖 Maven 默认隐式 plugin version。

---

# 12. Maven Repository Policy

允许：

```text
approved HTTPS repositories
```

默认优先：

```text
Maven Central
approved organization mirror
```

---

# 13. Forbidden Maven Repositories

禁止：

```text
HTTP repository
personal repository
random GitHub raw repository
local developer file repository
```

进入 production dependency chain。

---

# 14. Maven Settings

CI使用：

```text
controlled settings.xml
```

不依赖 runner个人配置。

---

# 15. Maven Local Cache

可加速，

但：

```text
must not define resolution truth
```

---

# 16. Force Update

生产 release build不应：

```text
silently update floating artifact
```

因为 release dependency应固定。

---

# 17. Effective Dependency Graph

Release生成：

```text
resolved dependency graph
```

包含：

```text
direct + transitive
```

---

# 18. Maven Conflict

发生版本 mediation时：

SBOM记录：

```text
actually resolved version
```

而不是仅声明版本。

---

# 19. Maven Enforcer

推荐使用 Maven Enforcer 或等价机制验证：

```text
Java version
Maven version
no SNAPSHOT
dependency convergence where appropriate
banned dependencies
```

---

# 20. Dependency Convergence

不是要求所有库永远只有一个版本，

但关键冲突必须：

```text
explicitly understood
```

---

# 21. Duplicate Class Risk

如多个依赖可能提供同一类：

需要：

```text
build-time detection/review
```

---

# 22. npm Dependency Governance

`unm` 必须：

```text
package.json
+
lockfile
```

共同管理。

---

# 23. Package Manager

项目必须固定：

```text
one package manager
```

例如 npm。

不能同一 repo同时出现多个 authoritative lockfile。

---

# 24. Lockfile

生产/CI安装使用：

```text
frozen / clean install semantics
```

例如 npm：

```text
npm ci
```

---

# 25. No Implicit Lockfile Rewrite

CI不能：

```text
npm install
→ modify lockfile
→ continue release
```

---

# 26. package.json / Lock Mismatch

必须：

```text
FAIL
```

---

# 27. npm Registry

使用：

```text
approved HTTPS registry
```

---

# 28. Dependency URL

禁止未审查：

```text
git+ssh
git URL
local path
tarball URL
```

作为 production dependency，

除非有明确 policy/exception。

---

# 29. Semver Ranges

package.json 可保留 ecosystem惯用 range，

但 production resolved graph必须由：

```text
lockfile
```

固定。

---

# 30. Lockfile Hash

Release Manifest记录：

```text
frontendLockfileHash
```

---

# 31. Node Version

固定：

```text
Node.js 24 LTS
```

并通过：

```text
toolchain file / CI config
```

验证。

---

# 32. Frontend Build Tool

Vite / TypeScript / ESLint / Vitest / Playwright版本：

必须由 lockfile固定。

---

# 33. OCI Container Governance

每个 release image：

```text
content digest
```

是唯一部署身份。

---

# 34. Tag

Tag只作为：

```text
human-readable alias
```

例如：

```text
qsp-unx:1.2.0
```

真正部署记录：

```text
sha256:...
```

---

# 35. No `latest`

生产 deployment manifest：

```text
latest = forbidden
```

---

# 36. Base Image

Dockerfile可以可读地写 tag，

但 release build必须解析并记录：

```text
exact base image digest
```

推荐直接：

```text
FROM image@sha256:...
```

---

# 37. Multi-Stage Build

每个 stage基础镜像都纳入 provenance。

---

# 38. OS Packages

若 Dockerfile安装：

```text
apt/apk/rpm package
```

需要：

```text
declared source
resolved package versions where feasible
SBOM inclusion
```

---

# 39. No Curl-Pipe-Shell

生产 build默认禁止：

```text
curl https://... | sh
wget ... | bash
```

---

# 40. Downloaded Binary

如必须下载：

必须：

```text
fixed version
HTTPS
checksum/signature verification
allowlisted source
```

---

# 41. Generated Code

QSP包含可能的：

```text
jOOQ generated code
OpenAPI generated types
```

---

# 42. Generated Code Manifest

```text
GeneratedCodeManifest
├── generatorName
├── generatorVersion
├── inputHashes
├── configHash
├── outputHash
└── manifestHash
```

---

# 43. jOOQ Generation

必须绑定：

```text
Flyway schema revision
jOOQ generator version
generation config
```

---

# 44. OpenAPI Generation

必须绑定：

```text
OpenAPI spec hash
generator version
config
```

---

# 45. Generated Code Drift

如果：

```text
same inputs
```

生成 output不同：

```text
reproducibility warning/failure
```

---

# 46. Build Toolchain Snapshot

```text
BuildToolchainSnapshot
├── javaVersion
├── javaVendor
├── mavenVersion
├── nodeVersion
├── packageManagerVersion
├── dockerVersion
├── buildPluginVersions
├── OS/arch
└── snapshotHash
```

---

# 47. Build Environment Fingerprint

```text
BuildEnvironmentFingerprint
├── toolchainSnapshotHash
├── runnerImageDigest nullable
├── OS
├── architecture
├── locale
├── timezone
├── sourceRevision
├── sourceTreeClean
└── environmentHash
```

---

# 48. Build Timezone

统一：

```text
UTC
```

---

# 49. Build Locale

固定：

```text
ROOT / en_US
```

避免生成输出漂移。

---

# 50. Build Input Manifest

```text
BuildInputManifest
├── sourceRevision
├── sourceTreeHash
├── mavenDescriptorHash
├── frontendPackageJsonHash
├── frontendLockfileHash
├── DockerfileHashes
├── buildConfigHashes
├── generatedCodeManifestRefs
├── baseImageDigests
├── toolchainHash
└── inputManifestHash
```

---

# 51. Source Tree Clean

Production release：

```text
git status clean
```

是必须条件。

---

# 52. Dirty Build

可以开发使用，

但不能成为 production Release Artifact。

---

# 53. Build Identity

```text
BuildIdentity
├── buildId
├── sourceRevision
├── inputManifestHash
├── environmentHash
├── backendArtifactHash
├── frontendArtifactHash
├── containerImageDigests
├── sbomHashes
├── provenanceHash
└── buildIdentityHash
```

---

# 54. Same Commit Rebuild

即使：

```text
sourceRevision same
```

只要重新构建：

```text
new buildId
```

---

# 55. Artifact Equality

只有：

```text
content digest equal
```

才可认为字节级 artifact相同。

---

# 56. Release Equality

即使 artifact digest相同，

不同：

```text
Release record / approval
```

仍是不同 governance object。

---

# 57. Reproducible Build

V1定义：

> 在受控且兼容的工具链/输入条件下，同一 BuildInputManifest 应尽可能产生相同业务 artifact bytes/digests。

---

# 58. Reproducibility Status

```text
REPRODUCIBLE
SEMANTICALLY_EQUIVALENT
DIFFERENT
INDETERMINATE
```

---

# 59. REPRODUCIBLE

```text
artifact digests identical
```

---

# 60. SEMANTICALLY_EQUIVALENT

如果不可避免的 build metadata：

```text
timestamp
archive ordering metadata
```

导致 bytes不同，

但规范化后业务内容一致。

V1应尽量减少这种情况。

---

# 61. DIFFERENT

同 input manifest：

```text
meaningful artifact difference
```

必须调查。

---

# 62. INDETERMINATE

环境/输入不兼容，无法比较。

---

# 63. Reproducibility Comparison

```text
ReproducibilityComparison
├── buildA
├── buildB
├── inputCompatibility
├── backendComparison
├── frontendComparison
├── imageComparison
├── status
├── differences
└── comparisonHash
```

---

# 64. Reproducibility Gate

Release Candidate推荐：

```text
at least periodic reproducibility verification
```

V1不要求每次 PR双构建。

---

# 65. Build Timestamp

不要无必要地嵌入：

```text
current wall-clock time
```

到业务 artifact内容。

---

# 66. Manifest Build Time

可以记录到外部：

```text
provenance metadata
```

而不强制改变 jar/js内容。

---

# 67. Archive Ordering

Jar/zip构建应尽量：

```text
stable file ordering
stable timestamps if tool supports
```

---

# 68. Frontend Hash

Vite输出本身包含 content hash是正常。

同输入应：

```text
stable output
```

---

# 69. Build Provenance

```text
BuildProvenance
├── buildId
├── sourceRevision
├── sourceRepository
├── buildActor
├── CI workflow identity
├── runner identity
├── inputManifestHash
├── environmentHash
├── startAt
├── completedAt
├── producedArtifacts
└── provenanceHash
```

---

# 70. Build Actor

通常：

```text
SYSTEM_CI
```

---

# 71. Local Build

可记录：

```text
HUMAN_LOCAL
```

但不能成为 production release provenance，除非未来紧急流程专门允许。

---

# 72. Production Release Build

必须：

```text
approved CI pipeline
```

产生。

---

# 73. No Developer Laptop Production Artifact

V1禁止。

---

# 74. SBOM

每个 release至少：

```text
backend SBOM
frontend SBOM
container SBOM
```

---

# 75. SBOM Format

允许标准格式：

```text
CycloneDX
SPDX
```

项目选择一种主格式即可。

V1推荐：

```text
CycloneDX
```

---

# 76. SBOM Component

```text
name
version
package URL if available
supplier/author if available
license metadata
hashes if available
dependency relationship
```

---

# 77. SBOM Must Bind Artifact

SBOM metadata包含：

```text
artifact digest
build identity
```

---

# 78. SBOM Is Immutable Evidence

Release后不重写旧 SBOM。

新漏洞数据库更新：

```text
new scan result
```

不是修改旧 SBOM。

---

# 79. Vulnerability Scan

扫描对象：

```text
resolved Maven graph
resolved npm graph
container layers/base image
OS packages
```

---

# 80. Vulnerability Finding

```text
VulnerabilityFinding
├── findingId
├── componentRef
├── advisoryId
├── severity
├── affectedVersion
├── fixedVersion nullable
├── exploitabilityAssessment nullable
├── scanSource
├── scanDatabaseVersion
├── observedAt
├── status
└── findingHash
```

---

# 81. Severity

使用扫描源规范化后的等级：

```text
CRITICAL
HIGH
MEDIUM
LOW
UNKNOWN
```

---

# 82. Severity ≠ Actual Risk

必须保留：

```text
affected path
runtime usage
exposure
fix availability
```

供 Human review。

---

# 83. Vulnerability Status

```text
OPEN
NOT_AFFECTED
MITIGATED
ACCEPTED_TEMPORARILY
FIXED
FALSE_POSITIVE
```

---

# 84. FALSE_POSITIVE

必须有：

```text
evidence
reviewer
reason
```

---

# 85. ACCEPTED_TEMPORARILY

必须有：

```text
expiry
risk reason
compensating controls
Human approval
```

---

# 86. No Permanent Vulnerability Waiver

高危 production finding默认不能无限期接受。

---

# 87. Scan Freshness

Vulnerability database会变化。

所以 Release/Production Acceptance可要求：

```text
fresh scan
```

---

# 88. Historical Release Re-Scan

新漏洞出现后：

必须能：

```text
re-evaluate currently deployed release SBOM
```

无需重建 artifact。

---

# 89. Running Release Exposure

正式链：

```text
deployed ArtifactDigest
→ SBOM
→ current vulnerability scan
→ exposure status
```

---

# 90. License Scan

所有 resolved dependency：

```text
license metadata
```

纳入。

---

# 91. License Finding

```text
LicenseFinding
├── componentRef
├── detectedLicense
├── policyClassification
├── evidenceSource
├── status
└── findingHash
```

---

# 92. License Classification

项目策略可定义：

```text
ALLOW
REVIEW_REQUIRED
FORBIDDEN
UNKNOWN
```

---

# 93. UNKNOWN License

生产 Release：

```text
not automatically PASS
```

---

# 94. Legal Boundary

QSP系统只记录：

```text
policy classification
```

不声称自动提供法律意见。

---

# 95. Supply Chain Policy

```text
SupplyChainPolicy
├── policyId
├── name
├── currentVersionId
└── policyHash
```

---

# 96. Supply Chain Policy Version

```text
SupplyChainPolicyVersion
├── versionId
├── version
├── status
├── repositoryRules
├── dependencyRules
├── vulnerabilityRules
├── licenseRules
├── imageRules
├── reproducibilityRules
├── waiverRules
├── evidenceFreshness
├── approvedByActorSnapshotId
└── versionHash
```

---

# 97. Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 98. ACTIVE Immutable

变更创建新版本。

---

# 99. Repository Allowlist

至少维护：

```text
Maven repositories
npm registries
OCI registries
binary download hosts
```

---

# 100. Dependency Source

```text
DependencySource
├── ecosystem
├── repository
├── coordinate
├── resolvedVersion
├── integrity
└── sourceHash
```

---

# 101. Integrity

npm lockfile已有 integrity字段时：

必须保留/验证。

---

# 102. Maven Integrity

Maven仓库 checksum机制由 resolver使用。

CI可增加：

```text
artifact checksum capture
```

---

# 103. Dependency Integrity Evidence

```text
DependencyIntegrityEvidence
├── componentRef
├── expectedHash nullable
├── observedHash nullable
├── verificationMethod
├── result
└── evidenceHash
```

---

# 104. Result

```text
VERIFIED
FAILED
UNAVAILABLE
```

---

# 105. FAILED

Release：

```text
FAIL
```

---

# 106. UNAVAILABLE

根据 policy：

```text
INDETERMINATE / REVIEW
```

---

# 107. Dependency Drift

定义：

```text
same declared source
→ different resolved graph
```

---

# 108. Drift Detection

比较：

```text
lockfile hash
Maven resolved graph hash
base image digest
OS package manifest
```

---

# 109. Dependency Graph Hash

```text
canonical sorted dependency list
→ SHA-256
```

---

# 110. Transitive Drift

即使 direct dependency未变，

resolved graph变：

```text
must be visible
```

---

# 111. Maven Dynamic Version

禁止：

```text
LATEST
RELEASE
[1.0,)
version ranges for production dependencies
```

除非明确批准；V1默认禁止。

---

# 112. npm Lock Drift

package-lock改变：

```text
dependency change
```

必须触发：

```text
review + security scan + tests
```

---

# 113. Base Image Drift

tag相同 digest变化：

若 Release Build未按 digest pin：

```text
FAIL
```

---

# 114. Container Registry

生产 image来源：

```text
approved registry
```

---

# 115. Pull By Digest

Deployment：

```text
image@sha256:...
```

或平台等价 digest引用。

---

# 116. Registry Immutability

Release digest：

```text
must not be overwritten
```

---

# 117. Tag Mutation

即使 tag重新指向其他 digest：

已部署 Release记录仍：

```text
old digest
```

---

# 118. Artifact Descriptor

```text
ArtifactDescriptor
├── artifactId
├── artifactType
├── name
├── version
├── digestAlgorithm
├── digest
├── size
├── mediaType
├── registryRef
├── createdByBuildId
└── descriptorHash
```

---

# 119. Artifact Type

```text
BACKEND_JAR
FRONTEND_BUNDLE
OCI_IMAGE
SBOM
PROVENANCE
MIGRATION_BUNDLE
OTHER_RELEASE_EVIDENCE
```

---

# 120. Hash Algorithm

V1：

```text
SHA-256
```

---

# 121. Release Manifest Integration

12E `ReleaseManifest`必须包含：

```text
sourceRevision
buildIdentityHash
backendArtifactHash
frontendArtifactHash
OCI image digests
SBOM hashes
provenance hash
Maven resolved graph hash
frontend lockfile hash
base-image digests
toolchain hash
OpenAPI spec hash
migrationSetHash
```

---

# 122. Release Candidate

绑定：

```text
exact ArtifactDescriptor set
```

---

# 123. Promote, Don't Rebuild

正式：

```text
Build once
→ Test
→ Accept
→ Promote same artifact
```

禁止：

```text
Test staging build
→ rebuild same commit
→ deploy production
```

---

# 124. Artifact Promotion

```text
ArtifactPromotion
├── promotionId
├── artifactDigest
├── sourceRegistry
├── targetRegistry
├── sourceEnvironment
├── targetEnvironment
├── promotedAt
├── promotedByActor
└── promotionHash
```

---

# 125. Promotion Does Not Change Bytes

如果 target registry copy后 digest不同：

```text
FAIL
```

---

# 126. Frontend Artifact Promotion

同理：

```text
same bundle digest
```

---

# 127. Configuration Separation

12G配置：

```text
not baked as mutable environment-specific secret/config into artifact
```

生产配置应外置。

---

# 128. Build-Time Config

只有真正：

```text
compile/build semantic
```

才进入 BuildInputManifest。

---

# 129. Runtime Config

进入：

```text
ProductionConfigSnapshot
```

不应导致重新 build。

---

# 130. Environment-Specific Frontend Config

优先：

```text
runtime-injected safe config
```

若必须 build-time：

则每环境是：

```text
different artifact digest
```

必须分别测试/治理。

---

# 131. Secret Separation

Build不需要：

```text
Binance API secret
DB password
OIDC client secret
```

---

# 132. Registry Credential

CI push/pull credential：

属于：

```text
build infrastructure secret
```

由 12B治理。

---

# 133. Secret Scanning

Build inputs/output：

必须运行：

```text
secret scan
```

---

# 134. Artifact Secret Scan

Jar、frontend bundle、container image至少做：

```text
known secret pattern/sentinel scan
```

---

# 135. Source Secret Scan

PR / Release Gate都运行。

---

# 136. Dependency Upgrade Plan

```text
DependencyUpgradePlan
├── planId
├── ecosystem
├── components
├── fromVersions
├── toVersions
├── reason
├── securityDrivers
├── breakingRisk
├── migrationNotes
├── requiredTestSuites
└── planHash
```

---

# 137. Upgrade Classification

```text
PATCH
MINOR
MAJOR
SECURITY
TOOLCHAIN
BASE_IMAGE
TRANSITIVE_ONLY
```

---

# 138. Major Upgrade

至少：

```text
ChangeRequest
full relevant test suite
contract/migration review
```

---

# 139. Security Upgrade

不能因为紧急：

```text
skip all tests
```

可采用：

```text
expedited change
```

但 Q0 safety tests不可绕。

---

# 140. Transitive-Only Upgrade

也需要：

```text
SBOM diff
security/license diff
tests
```

---

# 141. Dependency Diff

Release PR展示：

```text
added
removed
upgraded
downgraded
transitive changed
license changed
vulnerability changed
```

---

# 142. Downgrade

必须显式标记。

---

# 143. No Silent Downgrade

---

# 144. Dependency Exception

```text
DependencyException
├── exceptionId
├── componentRef
├── findingRef
├── exceptionType
├── reason
├── compensatingControls
├── approvedBy
├── approvedAt
├── expiresAt
└── exceptionHash
```

---

# 145. Exception Type

```text
VULNERABILITY_TEMP_ACCEPT
LICENSE_TEMP_REVIEW
SOURCE_EXCEPTION
INTEGRITY_EXCEPTION
```

---

# 146. No Integrity Exception For Failed Hash

`FAILED` integrity：

默认：

```text
non-waivable
```

---

# 147. No Untrusted Source Exception For Production Runtime Dependency

V1默认：

```text
non-waivable
```

---

# 148. Critical CVE Waiver

可以由 policy决定，

但至少：

```text
Human approval
short expiry
exposure analysis
compensating controls
incident/change link
```

---

# 149. AI Boundary

AI可以：

```text
summarize dependency diff
summarize CVE description
suggest upgrade candidates
draft upgrade plan
```

不能：

```text
approve vulnerability exception
change repository allowlist
merge dependency upgrade
accept new baseline
publish artifact
sign artifact
deploy release
```

---

# 150. SYSTEM CI Actor

可：

```text
resolve dependencies
build
scan
generate SBOM
generate provenance
evaluate policy
```

不能：

```text
approve exception
```

---

# 151. RBAC

向 12A 可增加：

```text
SUPPLY_CHAIN_READ
SUPPLY_CHAIN_POLICY_MANAGE
DEPENDENCY_EXCEPTION_APPROVE
ARTIFACT_PROMOTION_MANAGE
BUILD_PROVENANCE_READ
```

---

# 152. Human-Only

生产至少：

```text
SUPPLY_CHAIN_POLICY_MANAGE
DEPENDENCY_EXCEPTION_APPROVE
ARTIFACT_PROMOTION_MANAGE
```

---

# 153. Supply Chain Gate

```text
SupplyChainGateResult
├── releaseCandidateId
├── policyVersionId
├── dependencyGraphResult
├── integrityResult
├── vulnerabilityResult
├── licenseResult
├── sbomResult
├── provenanceResult
├── reproducibilityResult
├── artifactDigestResult
├── exceptions
├── result
└── gateHash
```

---

# 154. Gate Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 155. Missing SBOM

Production Release：

```text
FAIL
```

---

# 156. Missing Provenance

Production Release：

```text
FAIL
```

---

# 157. Unknown Artifact Digest

```text
FAIL
```

---

# 158. Incompatible Scan Evidence

```text
INDETERMINATE
```

---

# 159. Waiver Semantics

原 finding保持：

```text
OPEN / ACCEPTED_TEMPORARILY
```

Gate可以按 policy：

```text
PASS_WITH_EXCEPTION
```

但底层扫描绝不改成 CLEAN。

如果统一 Gate enum只允许 PASS/FAIL/INDETERMINATE：

则：

```text
PASS + exceptionRefs
```

UI必须显著显示例外。

---

# 160. Non-Waivable Findings

至少：

```text
artifact digest mismatch
integrity verification failure
unapproved repository source
production SNAPSHOT
production latest tag identity
missing artifact provenance
secret embedded in artifact
```

---

# 161. Vulnerability Policy

可按：

```text
severity
runtime reachability assessment
fix availability
exception
```

决定 gate。

---

# 162. Dependency Reachability

V1不要求完整静态调用图证明。

可记录：

```text
UNKNOWN
LIKELY_USED
NOT_RUNTIME
```

等人工/工具评估。

---

# 163. Scanner Difference

不同扫描器可能不同。

QSP记录：

```text
scanner identity
database version
scan time
```

---

# 164. Scan Tool Version

进入 evidence。

---

# 165. No Scanner Monoculture Claim

单个扫描器 PASS：

不代表绝对安全。

---

# 166. CI Pipeline Order

推荐：

```text
source checkout
→ source integrity / clean check
→ dependency resolution
→ dependency policy
→ compile/build
→ tests
→ SBOM
→ vulnerability/license scan
→ artifact secret scan
→ provenance
→ artifact digest
→ supply-chain gate
→ release candidate
```

---

# 167. Build Before Scan?

依赖 graph可先 scan，

最终 artifact还需：

```text
artifact/container scan
```

---

# 168. Build Network Policy

Build期间网络只允许：

```text
approved package/container registries
```

理想情况下。

V1至少通过配置与文档治理。

---

# 169. No Runtime Dependency Download

生产应用启动：

不能：

```text
download Maven/npm dependency
```

---

# 170. No Dynamic Plugin Download At Runtime

---

# 171. Container Runtime

生产 image：

```text
self-contained
```

除外部 runtime配置/secret。

---

# 172. JRE/JDK

如果运行 image使用 JRE/JDK：

其版本/digest纳入 SBOM/provenance。

---

# 173. PostgreSQL/Redis Images

Docker Compose / deployment：

必须：

```text
version pin
```

生产推荐：

```text
digest pin
```

---

# 174. Testcontainers Images

12K/12L测试：

至少：

```text
major/minor compatible pin
```

避免 latest。

---

# 175. CI Runner Image

如果使用容器 runner：

记录：

```text
runner image digest
```

---

# 176. Hosted Runner

若无法固定完整 image：

记录：

```text
runner image/version metadata
```

Reproducibility：

```text
PARTIALLY_COMPATIBLE
```

---

# 177. Tool Download

例如：

```text
scanner
SBOM generator
```

也要：

```text
version pin
```

---

# 178. CI Action / Plugin

如果平台使用 third-party CI action：

必须：

```text
pin immutable revision/digest where supported
```

不能只：

```text
@main
```

---

# 179. Repository Checkout

必须记录：

```text
full commit SHA
```

---

# 180. Submodules

V1尽量：

```text
none
```

若使用：

```text
pin commit
```

---

# 181. Git LFS

若未来使用：

内容 hash进入：

```text
BuildInputManifest
```

---

# 182. Source Archive

Release可生成：

```text
source revision reference
```

但 artifact authority仍是 digest。

---

# 183. Build Cache

Maven/npm/Docker build cache可用。

但必须保证：

```text
cache hit does not bypass integrity/policy
```

---

# 184. Poisoned Cache

如果 cache疑似异常：

可：

```text
clean rebuild
```

验证 digest。

---

# 185. Cache Is Optimization

不是 provenance source。

---

# 186. Reproducibility Clean Build

至少 periodic：

```text
empty dependency/build cache
```

重新构建。

---

# 187. Offline Rebuild

V1不强制完全 offline。

但应能从：

```text
approved repositories
```

重建。

---

# 188. Artifact Registry Retention

Released artifacts：

```text
must not be garbage-collected
```

直到 12F release retention允许。

---

# 189. SBOM Retention

至少与：

```text
Release record
```

同生命周期。

---

# 190. Provenance Retention

同上。

---

# 191. Vulnerability Scan Retention

历史 scan：

```text
append-only
```

以便看到：

```text
当时已知风险
后来发现风险
```

---

# 192. Deployment Inventory

必须能回答：

```text
当前 production 正在运行哪些 artifact digests
```

---

# 193. Exposure Query

必须能回答：

```text
某个 dependency/CVE影响哪些 deployed Releases
```

---

# 194. Component Inventory

建议：

```text
DependencyComponentInventory
```

从 SBOM建立可查询 projection。

---

# 195. Inventory Is Derived

SBOM仍是 release evidence。

---

# 196. Frontend

新增/扩展：

```text
System / Supply Chain
System / Dependencies
System / SBOM
System / Vulnerabilities
System / Build Provenance
```

---

# 197. Supply Chain Overview

展示：

```text
current production release
artifact digests
SBOM status
provenance status
open critical/high findings
active exceptions
base image
toolchain
```

---

# 198. Dependency Diff View

对两个 Release：

```text
added
removed
changed
license diff
vulnerability diff
```

---

# 199. Vulnerability View

展示：

```text
component
version
advisory
severity
deployed?
fix version
status
exception expiry
```

---

# 200. No Auto Upgrade Button

V1 UI不提供：

```text
Upgrade dependency
```

自动修改代码。

---

# 201. Build Provenance View

展示：

```text
source commit
build id
CI workflow
runner
toolchain
artifact digests
input manifest
SBOM hashes
```

---

# 202. Artifact Promotion View

展示：

```text
source/target registry
digest
promotion time
actor
```

---

# 203. Public API

建议：

```text
GetActiveSupplyChainPolicyQuery
GetBuildIdentityQuery
GetBuildProvenanceQuery
GetReleaseSbomQuery
ListDependencyComponentsQuery
CompareReleaseDependenciesQuery
ListVulnerabilityFindingsQuery
GetVulnerabilityFindingQuery
ListLicenseFindingsQuery
ListDependencyExceptionsQuery
GetArtifactDescriptorQuery
ListArtifactPromotionsQuery
```

Governance命令：

```text
ApproveDependencyExceptionCommand
ExpireDependencyExceptionCommand
AcceptReproducibilityEvidenceCommand
PromoteArtifactCommand
```

---

# 204. No Dependency Mutation API

禁止：

```text
POST /dependencies/upgrade
```

直接修改源码。

---

# 205. No Registry Push Arbitrary Artifact API

Promotion只能：

```text
known ArtifactDescriptor
```

---

# 206. Artifact Promotion Preconditions

至少：

```text
digest known
SBOM present
provenance present
supply-chain gate acceptable
quality gate acceptable
source registry trusted
target registry trusted
```

---

# 207. Promotion Idempotency

相同：

```text
artifactDigest + target registry
```

重复 promotion：

```text
same logical result
```

---

# 208. Promotion Cannot Rebuild

只：

```text
copy/reference existing bytes
```

---

# 209. Release Build Reproducibility Evidence

建议至少：

```text
backend JAR
frontend bundle
OCI image
```

分别比较。

---

# 210. Container Image Reproducibility

镜像通常受：

```text
layer timestamps
metadata
base-image tooling
```

影响。

V1至少要求：

```text
same inputs → explainable result
```

若不能 byte-identical：

```text
SEMANTICALLY_EQUIVALENT
```

必须有差异说明。

---

# 211. Backend JAR Reproducibility

目标：

```text
byte-identical where feasible
```

---

# 212. Frontend Bundle Reproducibility

目标：

```text
byte-identical
```

在相同 Node/lockfile/env下。

---

# 213. Reproducibility Failure

如果同输入产生意义不同 artifact：

```text
Release Gate FAIL
```

---

# 214. Supply Chain Incident

以下可触发 12D Incident：

```text
artifact digest mismatch
registry overwrite detected
malicious/untrusted dependency source
critical vulnerability in deployed release
secret found in released artifact
SBOM/provenance mismatch
base-image provenance mismatch
```

---

# 215. Incident Severity

由 12D policy。

不能由 12N自己决定最终 SEV。

---

# 216. Artifact Digest Mismatch

若 production运行 digest与 ReleaseManifest不一致：

```text
CRITICAL governance/security signal
```

---

# 217. Deployment Drift

正式：

```text
expected digest
≠ observed digest
→ deployment drift
```

---

# 218. Drift Never Auto-Fixed By Rebuild

必须：

```text
investigate / redeploy exact approved artifact
```

---

# 219. Runtime Inventory Agent

V1不需要 agent。

可由 deployment/runtime metadata读取：

```text
current image digest
release version
```

---

# 220. Startup Build Metadata

应用启动可暴露安全只读：

```text
releaseVersion
sourceRevision
buildIdentityHash
artifactHash short form
```

---

# 221. No Sensitive Provenance Leakage

Public endpoint只提供安全摘要。

详细 provenance需 operator permission。

---

# 222. Observability Metrics

建议：

```text
qsp_supply_chain_gate_total{result}
qsp_supply_chain_findings{severity,status}
qsp_supply_chain_active_exceptions{type}
qsp_supply_chain_reproducibility_total{status}
qsp_supply_chain_artifact_drift{status}
qsp_supply_chain_scan_age_seconds{scan_group}
```

---

# 223. No Component Name Metric Explosion

不把每个 dependency name作为常驻 metric label。

---

# 224. Alerts

至少：

```text
SUPPLY_CHAIN_GATE_FAILED
ARTIFACT_DIGEST_MISMATCH
DEPLOYED_ARTIFACT_UNTRUSTED
CRITICAL_VULNERABILITY_DEPLOYED
DEPENDENCY_EXCEPTION_EXPIRING
DEPENDENCY_EXCEPTION_EXPIRED
SBOM_MISSING
PROVENANCE_MISSING
BASE_IMAGE_DRIFT
SECRET_FOUND_IN_ARTIFACT
SUPPLY_CHAIN_SCAN_STALE
```

---

# 225. Scan Stale

若生产 Acceptance要求 fresh：

```text
stale scan = not PASS
```

---

# 226. Release Integration

12E `ProductionRelease` 创建前：

```text
SupplyChainGate PASS/acceptable
```

---

# 227. Quality Integration

12K Release Candidate gate增加：

```text
dependency integrity
SBOM
vulnerability scan
license policy
artifact secret scan
provenance
reproducibility evidence by policy
```

---

# 228. Production Acceptance Integration

10F检查：

```text
deployed digest == authorized Release digest
SBOM present
provenance present
scan fresh
no non-waivable finding
exceptions unexpired
base image expected
```

---

# 229. Deployment Integration

12E deployment：

```text
pull exact digest
verify digest
deploy
post-deploy observe digest
```

---

# 230. Rollback

Rollback目标：

```text
previous approved artifact digest
```

不能：

```text
rebuild previous Git commit
```

作为默认 rollback。

---

# 231. DR

12C恢复应用：

```text
use approved retained release artifact
```

不能依赖：

```text
future repository still能重新 build旧版本
```

---

# 232. Retention

12F至少保留：

```text
release artifact
SBOM
provenance
scan evidence
dependency exception history
```

满足 release/DR/audit周期。

---

# 233. Dependency Emergency

如果关键包被撤回：

已批准 artifact仍可从：

```text
immutable artifact registry
```

部署/回滚。

---

# 234. Repository Availability

源码 dependency repo暂时不可用：

不应影响：

```text
running production
```

但可能影响新 build。

---

# 235. Build Failure

无法获取 dependency：

```text
Release build fail
```

不能自动切换 random mirror。

---

# 236. Mirror Failover

如果配置多个 approved mirrors：

必须：

```text
same trusted source policy
```

---

# 237. Typosquatting

新 dependency name：

必须 review。

---

# 238. New Dependency Review

至少：

```text
purpose
owner
license
security
maintenance health
alternative
runtime/build-only
```

---

# 239. Dependency Minimalism

优先：

```text
JDK/Spring existing capability
```

避免为了几行代码引入巨大 dependency。

---

# 240. Build-Only Dependency

也纳入：

```text
SBOM/provenance where relevant
```

至少进入 build dependency inventory。

---

# 241. Runtime vs Build SBOM

可区分：

```text
runtime SBOM
build-tool inventory
```

---

# 242. Test Dependencies

不进入 production runtime SBOM，

但：

```text
build/test supply-chain inventory
```

仍需治理。

---

# 243. Vulnerable Test Dependency

可能影响：

```text
CI compromise
```

不能完全忽略。

---

# 244. Dev Dependency Severity Policy

可比 runtime dependency更宽松，

但 critical build compromise仍阻断。

---

# 245. License Dev Dependency

同样纳入政策。

---

# 246. Source Generation Plugin Risk

Maven/Node build plugin有：

```text
code execution
```

权限，

必须视为高信任 dependency。

---

# 247. New Build Plugin

需要比普通 library更严格 review。

---

# 248. CI Script Dependencies

shell下载工具等也纳入：

```text
BuildInputManifest / toolchain
```

---

# 249. Build Reproducibility Tests

至少：

```text
same source + same lock/toolchain
→ backend digest compare

same source + same lock/toolchain
→ frontend digest compare

same Docker build inputs
→ image comparison

dirty tree release build rejected

lockfile changed
→ build identity changes

base image digest changed
→ build identity changes

plugin version changed
→ build identity changes
```

---

# 250. Dependency Integrity Tests

至少：

```text
unapproved Maven repository rejected
HTTP repository rejected
SNAPSHOT rejected
dynamic Maven version rejected
npm lock mismatch rejected
unapproved registry rejected
latest production image rejected
base image no digest release rejected
downloaded binary checksum mismatch rejected
```

---

# 251. SBOM Tests

至少：

```text
direct dependency present
transitive dependency present
frontend dependency present
OS package present where supported
artifact digest bound
SBOM hash stable
```

---

# 252. Vulnerability Gate Tests

至少：

```text
critical finding blocks by policy
temporary exception permits only if policy allows
expired exception blocks
false positive needs evidence
stale scan not pass
```

---

# 253. License Gate Tests

至少：

```text
ALLOW
REVIEW_REQUIRED
FORBIDDEN
UNKNOWN
```

行为正确。

---

# 254. Artifact Promotion Tests

至少：

```text
same digest copied
different digest rejected
untrusted registry rejected
missing SBOM rejected
missing provenance rejected
repeat promotion idempotent
```

---

# 255. Deployment Drift Test

模拟：

```text
expected digest A
observed digest B
```

产生：

```text
ARTIFACT_DIGEST_MISMATCH
```

---

# 256. Rollback Test

必须：

```text
uses previous artifact digest
```

不调用 rebuild。

---

# 257. DR Test

从 retention registry：

```text
retrieve exact old artifact
```

可恢复。

---

# 258. Secret Artifact Test

构建 synthetic secret sentinel进 artifact：

```text
gate FAIL
```

---

# 259. No Secret False Negative

至少扫描：

```text
JAR resources
frontend static files
container filesystem
```

---

# 260. Provenance Tamper Test

修改 provenance：

```text
hash mismatch
→ FAIL
```

---

# 261. SBOM Tamper Test

同理。

---

# 262. Registry Overwrite Test

若 registry允许 tag移动：

digest authority仍正确。

若相同 digest记录内容不一致：

```text
critical failure
```

---

# 263. Dependency Diff Test

升级一个 direct dependency，

确认 transitive diff可见。

---

# 264. Transitive-Only Drift Test

直接声明不变但 lock/resolved graph变化：

```text
detected
```

---

# 265. Build Cache Test

clean build与cache build：

如果 inputs相同，

artifact digest应：

```text
equal or explainably semantically equivalent
```

---

# 266. Time Reproducibility Test

在不同 build时间：

artifact不应因 timestamp产生业务差异。

---

# 267. Timezone Reproducibility Test

UTC固定。

---

# 268. Locale Reproducibility Test

固定 locale后输出稳定。

---

# 269. Architecture Tests

必须断言：

```text
production Docker/deployment files do not use latest as artifact identity
production build has no SNAPSHOT dependencies
runtime code does not download executable dependencies
runtime code does not execute package-manager install
build code cannot access production trading SecretRef namespace
AI module cannot approve dependency exceptions
AI module cannot promote artifacts
dependency scanner cannot mutate source/release
application runtime cannot rewrite SBOM/provenance
```

---

# 270. CI Gate Tests

必须测试：

```text
missing lockfile
dirty tree
unapproved registry
scan stale
missing SBOM
missing provenance
digest mismatch
expired exception
```

---

# 271. Testcontainers / Tool Image Pinning

CI检查：

```text
no :latest
```

关键 tool images。

---

# 272. Frontend Tests

至少：

```text
Supply Chain page permissions
finding status
exception expiry warning
digest display
baseline/provenance detail
no auto-upgrade button
```

---

# 273. Runbooks

Codex 必须生成：

```text
docs/runbooks/SUPPLY-CHAIN-INCIDENT.md
docs/runbooks/CRITICAL-DEPENDENCY-VULNERABILITY.md
docs/runbooks/ARTIFACT-DIGEST-MISMATCH.md
docs/runbooks/DEPENDENCY-UPGRADE.md
docs/runbooks/BUILD-REPRODUCIBILITY-FAILURE.md
```

---

# 274. SUPPLY-CHAIN-INCIDENT

至少：

```text
identify affected artifact
identify deployed release
freeze promotion
inspect SBOM/provenance
verify registry digest
verify source/lockfile
rotate credentials if compromise suspected
create incident/change
rebuild only after root cause understood
```

---

# 275. CRITICAL-DEPENDENCY-VULNERABILITY

至少：

```text
identify component/version
which releases include it
which environments deploy it
fixed version availability
runtime exposure
compensating controls
upgrade plan
expedited tests
temporary exception policy
post-fix rescan
```

---

# 276. ARTIFACT-DIGEST-MISMATCH

至少：

```text
stop treating deployment as accepted
compare expected/observed digest
do not rebuild blindly
inspect registry/promotion/deployment
verify provenance
redeploy exact approved artifact if safe
incident/audit
```

---

# 277. DEPENDENCY-UPGRADE

至少：

```text
dependency diff
transitive diff
SBOM
license
vulnerability
breaking changes
tests
determinism
performance if relevant
release evidence
```

---

# 278. BUILD-REPRODUCIBILITY-FAILURE

至少：

```text
compare BuildInputManifest
toolchain
environment
lockfiles
base images
generated code
timestamps/order
cache
artifact byte diff
do not accept new baseline blindly
```

---

# 279. Implementation Tasks

## Task 1 — Supply Chain Domain Metadata

实现：

```text
SupplyChainPolicyVersion
BuildIdentity
BuildInputManifest
BuildProvenance
ArtifactDescriptor
DependencyComponent
DependencyException
Performance-independent gate metadata
```

## Task 2 — Maven Governance

实现：

```text
plugin/dependency version checks
no SNAPSHOT
no dynamic versions
repository allowlist
resolved graph export
```

## Task 3 — npm Governance

实现：

```text
single package manager
lockfile enforcement
npm ci/frozen install
registry allowlist
dependency graph export
```

## Task 4 — Container Governance

实现：

```text
base image digest capture
release image digest
no latest production identity
registry allowlist
```

## Task 5 — SBOM

生成 backend/frontend/container SBOM。

## Task 6 — Vulnerability Scan

对 resolved graph/artifact/container执行。

## Task 7 — License Scan

生成 policy findings。

## Task 8 — Secret Artifact Scan

扫描：

```text
JAR
frontend bundle
OCI image
```

## Task 9 — Build Input Manifest

计算所有关键 build input hashes。

## Task 10 — Build Provenance

记录 CI/workflow/runner/toolchain/input/artifact。

## Task 11 — Generated Code Manifest

jOOQ/OpenAPI generation绑定输入与版本。

## Task 12 — Reproducibility Harness

实现 clean rebuild comparison。

## Task 13 — Supply Chain Gate

实现 PASS/FAIL/INDETERMINATE + exception refs。

## Task 14 — Artifact Promotion

只允许 immutable digest promotion。

## Task 15 — Release Integration

扩展 12E ReleaseManifest。

## Task 16 — Production Acceptance

扩展 10F checks。

## Task 17 — DR / Rollback

使用 retained exact artifact。

## Task 18 — RBAC

扩展 12A permissions。

## Task 19 — Frontend

实现 Supply Chain/Dependency/SBOM/Provenance pages。

## Task 20 — Observability

metrics/alerts/incidents。

## Task 21 — Persistence

建议表：

```text
supply_chain_policy
supply_chain_policy_version
build_identity
build_provenance
artifact_descriptor
artifact_promotion
dependency_exception
supply_chain_gate_result
supply_chain_audit
```

原始 SBOM/scan report：

```text
artifact store + hash/ref
```

## Task 22 — Runbooks

生成第 273 节文件。

## Task 23 — Tests

完成全部 test matrix。

---

# 280. Recommended Build Output

Release CI最终至少产出：

```text
unx.jar
unm-dist.tar.gz or equivalent immutable frontend bundle
OCI image(s)
backend-sbom.json
frontend-sbom.json
container-sbom.json
build-provenance.json
build-input-manifest.json
dependency-diff.json
vulnerability-report.json
license-report.json
artifact-digests.txt
```

---

# 281. Recommended CI Stages

```text
source-verify
dependency-verify
backend-build
frontend-build
tests
contract
security
sbom
container-build
artifact-scan
provenance
reproducibility-check
supply-chain-gate
release-candidate-publish
```

可合并执行，但 evidence必须可区分。

---

# 282. Production Artifact Rule

正式：

```text
CI-built
→ tested
→ scanned
→ SBOM/provenance generated
→ supply-chain gate
→ immutable registry
→ ReleaseCandidate
→ ProductionAcceptance
→ deployment by digest
```

---

# 283. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Maven:
- dependency management:
- plugin management:
- SNAPSHOT/dynamic-version rules:
- repository allowlist:
- resolved graph:

Frontend Dependencies:
- package manager:
- lockfile:
- clean install:
- registry allowlist:
- graph/hash:

Containers:
- base image pinning:
- image digests:
- registry policy:
- no latest:
- OS packages:

Build Inputs:
- source:
- lockfiles:
- Dockerfiles:
- generated code:
- toolchain:
- hashes:

Build Identity:
- build id:
- environment fingerprint:
- artifact digests:
- build input manifest:

Provenance:
- CI workflow:
- runner:
- toolchain:
- provenance hash:

SBOM:
- backend:
- frontend:
- container:
- format:
- hashes:

Security:
- vulnerability scan:
- license scan:
- secret artifact scan:
- freshness:

Supply Chain Policy:
- active version:
- non-waivable rules:
- exceptions:
- gate:

Reproducibility:
- backend:
- frontend:
- images:
- comparison:
- periodic clean build:

Artifact Promotion:
- source registry:
- target registry:
- digest:
- idempotency:
- immutability:

Release / Deployment:
- ReleaseManifest:
- deployment by digest:
- post-deploy digest verification:
- rollback artifact:

DR:
- retained artifacts:
- exact old digest:
- SBOM/provenance retention:

RBAC:
- permissions:
- Human-only:
- AI/SYSTEM boundaries:

Frontend:
- ...

Observability:
- metrics:
- alerts:
- incidents:

Runbooks:
- SUPPLY-CHAIN-INCIDENT.md
- CRITICAL-DEPENDENCY-VULNERABILITY.md
- ARTIFACT-DIGEST-MISMATCH.md
- DEPENDENCY-UPGRADE.md
- BUILD-REPRODUCIBILITY-FAILURE.md

Tests:
- ...

Verification:
- mvn test
- mvn verify
- npm ci
- npm lint/typecheck/test/build
- SBOM generation
- vulnerability/license scan
- artifact secret scan
- image digest verification
- reproducibility comparison

Changed files:
- ...

Deferred:
- private package registry product
- full hermetic Nix/Bazel build
- hardware signing
- mandatory SLSA level
- air-gapped build
- automatic dependency merge bot
- automatic exploitability proof

TODO:
- ...

Blockers:
- ...
```

---

# 284. Acceptance Criteria

完成后必须满足：

1. Git Revision ≠ Build Artifact。
2. Build Artifact ≠ Release。
3. Release ≠ Deployment。
4. declaration ≠ resolved graph。
5. direct dependency ≠ complete set。
6. tag ≠ immutable content。
7. Docker tag ≠ digest。
8. latest ≠ version。
9. SBOM ≠ vulnerability scan。
10. vulnerability scan ≠ security guarantee。
11. CVE ≠ confirmed exploitability。
12. no CVE ≠ safe。
13. license metadata ≠ legal approval。
14. checksum ≠ signature。
15. signature ≠ trust by itself。
16. rebuild same commit ≠ same release artifact。
17. reproducible build ≠ runtime config。
18. package lock ≠ source authenticity。
19. CI PASS ≠ supply-chain approval。
20. transitive upgrade visible。
21. generated code受控。
22. production artifact有immutable digest。
23. deployment by exact digest。
24. no latest production identity。
25. base image digest pinned。
26. Maven graph deterministic。
27. Maven plugin versions managed。
28. frontend lockfile authority。
29. CI frozen install。
30. lockfile change reviewed。
31. transitives in SBOM。
32. backend SBOM present。
33. frontend SBOM present。
34. container provenance present。
35. tested artifact == promoted artifact。
36. rebuild creates new build identity。
37. repos allowlisted。
38. no arbitrary HTTP repos。
39. integrity verification enabled。
40. build no production secret。
41. artifact no embedded production secret。
42. clean tree required。
43. lock hashes recorded。
44. toolchain recorded。
45. base image digests recorded。
46. generated-code inputs recorded。
47. scan exact resolved set。
48. license exact resolved set。
49. critical finding gates release。
50. waiver不改scan PASS。
51. dependency update跑quality gates。
52. dependency update不绕determinism。
53. SBOM/provenance bind digest。
54. registry immutable。
55. released artifact不可overwrite。
56. ecosystems catalog完成。
57. no production SNAPSHOT。
58. dependency management完成。
59. plugin management完成。
60. no floating plugin version。
61. Maven repo policy完成。
62. controlled settings.xml。
63. local cache不当truth。
64. resolved graph完成。
65. Maven mediation记录actual version。
66. enforcer/equivalent完成。
67. npm package manager唯一。
68. lockfile enforcement完成。
69. package-lock mismatch fail。
70. npm registry allowlist完成。
71. unreviewed URL dependency禁止。
72. Node 24 LTS验证。
73. frontend toolchain lock完成。
74. OCI digest identity完成。
75. tag仅alias。
76. no latest deployment。
77. base images digests完成。
78. multi-stage base images纳入provenance。
79. OS packages纳入inventory。
80. no curl-pipe-shell。
81. binary download checksum。
82. GeneratedCodeManifest完成。
83. jOOQ generation inputs绑定。
84. OpenAPI generation inputs绑定。
85. generated drift检测。
86. toolchain snapshot完成。
87. environment fingerprint完成。
88. UTC/locale固定。
89. BuildInputManifest完成。
90. clean source enforcement。
91. dirty build不可production。
92. BuildIdentity完成。
93. same commit rebuild new buildId。
94. artifact equality by digest。
95. reproducibility statuses完成。
96. comparison完成。
97. no unnecessary build timestamp drift。
98. stable archive ordering尽量实现。
99. frontend output稳定。
100. provenance完成。
101. production build来自approved CI。
102. no laptop production artifact。
103. backend/frontend/container SBOM完成。
104. SBOM format固定。
105. SBOM artifact binding完成。
106. SBOM immutable。
107. vulnerability scan覆盖Maven/npm/container/OS。
108. VulnerabilityFinding完成。
109. status model完成。
110. false positive需evidence。
111. temporary acceptance需expiry。
112. no permanent high-risk waiver。
113. scan freshness完成。
114. historical release rescan完成。
115. deployed exposure chain完成。
116. license scan完成。
117. license classification完成。
118. UNKNOWN license不自动pass。
119. legal boundary明确。
120. SupplyChainPolicy完成。
121. policy version immutable。
122. repository allowlist完成。
123. DependencySource完成。
124. npm integrity完成。
125. Maven integrity evidence完成。
126. FAILED integrity blocks。
127. drift detection完成。
128. graph hash完成。
129. dynamic Maven versions禁止。
130. lock drift visible。
131. base image drift检测。
132. approved OCI registry完成。
133. pull by digest完成。
134. tag mutation不影响authority。
135. ArtifactDescriptor完成。
136. SHA-256统一。
137. ReleaseManifest扩展完成。
138. build once promote same artifact。
139. ArtifactPromotion完成。
140. promotion digest不变。
141. config/runtime separation完成。
142. frontend env build semantics明确。
143. build secret separation完成。
144. registry credentials 12B治理。
145. source/artifact secret scan完成。
146. DependencyUpgradePlan完成。
147. upgrade classifications完成。
148. major upgrade change governance。
149. security upgrade不跳Q0。
150. transitive-only diff治理。
151. added/removed/upgrade/downgrade diff完成。
152. downgrade显式。
153. DependencyException完成。
154. integrity failure non-waivable。
155. untrusted production source non-waivable。
156. critical CVE exception规则完成。
157. AI边界完成。
158. SYSTEM CI边界完成。
159. RBAC完成。
160. SupplyChainGate完成。
161. missing SBOM fail。
162. missing provenance fail。
163. unknown digest fail。
164. incompatible scan indeterminate。
165. exception显示不伪clean。
166. non-waivable findings完成。
167. vulnerability policy完成。
168. scanner identity/version记录。
169. CI stages完成。
170. runtime不下载dependencies。
171. container self-contained。
172. JDK/JRE纳入inventory。
173. PostgreSQL/Redis image pinning。
174. Testcontainers no latest。
175. runner provenance记录。
176. tool/scanner version pin。
177. CI action immutable pin where supported。
178. commit SHA记录。
179. submodule pin rule完成。
180. build cache仅optimization。
181. clean rebuild支持。
182. artifact registry retention完成。
183. SBOM/provenance retention完成。
184. scan history append-only。
185. deployment inventory可查询。
186. CVE exposure可查询。
187. component inventory derived。
188. frontend Supply Chain UI完成。
189. no auto upgrade button。
190. provenance detail完成。
191. API完成。
192. no dependency mutation API。
193. no arbitrary artifact push。
194. promotion preconditions完成。
195. promotion idempotent。
196. promotion不rebuild。
197. reproducibility evidence完成。
198. backend jar target完成。
199. frontend bundle target完成。
200. meaningful reproducibility failure blocks。
201. supply-chain incident integration完成。
202. deployment drift完成。
203. runtime metadata安全摘要完成。
204. metrics完成。
205. no dependency-name cardinality explosion。
206. alerts完成。
207. Release integration完成。
208. Quality integration完成。
209. Production Acceptance integration完成。
210. deployment digest verify完成。
211. rollback uses old digest。
212. DR exact artifact完成。
213. retention integration完成。
214. dependency repo outage不影响running prod。
215. no random mirror fallback。
216. new dependency review完成。
217. dependency minimalism rule完成。
218. build/test dependencies治理完成。
219. vulnerable build plugin治理完成。
220. build plugin严格review。
221. reproducibility tests完成。
222. dependency integrity tests完成。
223. SBOM tests完成。
224. vulnerability gate tests完成。
225. license tests完成。
226. promotion tests完成。
227. deployment drift test完成。
228. rollback no-rebuild test完成。
229. DR artifact retrieval test完成。
230. secret artifact test完成。
231. provenance/SBOM tamper tests完成。
232. registry tag movement authority正确。
233. dependency diff tests完成。
234. transitive drift test完成。
235. cache vs clean build test完成。
236. time/locale reproducibility tests完成。
237. architecture tests完成。
238. CI gate tests完成。
239. tool image pin checks完成。
240. frontend tests完成。
241. runbooks全部生成。
242. production build output完整。
243. CI stage evidence完整。
244. `mvn test`通过。
245. `mvn verify`通过。
246. frontend clean install/build/tests通过。
247. SBOM生成通过。
248. vulnerability/license scan通过或有合规exception。
249. artifact secret scan通过。
250. ReleaseCandidate supply-chain gate通过。

---

# 285. Final Constraint

QSP Production Build 必须始终遵循：

```text
Clean Source Revision
→ Locked Dependency Inputs
→ Allowlisted Repositories
→ Verified Toolchain
→ Deterministic Build Inputs
→ Build
→ Exact Artifact Digests
→ SBOM
→ Vulnerability / License / Secret Scan
→ Build Provenance
→ SupplyChainGate
→ Immutable Artifact Registry
→ ReleaseCandidate
→ ProductionAcceptance
→ Deploy exact digest
```

升级依赖必须始终遵循：

```text
Dependency Change
→ direct/transitive diff
→ SBOM diff
→ security/license evaluation
→ quality tests
→ determinism tests
→ performance tests if relevant
→ Change/Release governance
```

回滚必须：

```text
previous approved Release
→ previous retained artifact digest
→ deploy exact bytes
```

绝不：

```text
Git commit
→ assume artifact identity
```

绝不：

```text
same commit
→ rebuild
→ call it the same release
```

绝不：

```text
Docker :latest
→ production deployment identity
```

绝不：

```text
tag stayed same
→ assume image stayed same
```

绝不：

```text
staging tested image
→ rebuild for production
```

绝不：

```text
SNAPSHOT / dynamic Maven version
→ production dependency
```

绝不：

```text
npm lockfile ignored
→ production frontend build
```

绝不：

```text
curl | sh
→ production build tool install
```

绝不：

```text
critical integrity mismatch
→ waiver
```

绝不：

```text
SBOM missing
→ production release
```

绝不：

```text
provenance missing
→ production release
```

绝不：

```text
dependency scanner PASS
→ claim absolute security
```

绝不：

```text
AI
→ approve dependency exception / artifact promotion
```

绝不：

```text
rollback
→ rebuild old source and hope bytes match
```

必须始终成立：

```text
ResolvedDependencyGraph
= exact direct + transitive dependency truth

Lockfile
= frontend resolved dependency authority

ArtifactDigest
= immutable artifact identity

BuildInputManifest
= exact build-input fingerprint

BuildIdentity
= one concrete build execution identity

BuildProvenance
= where/how/by whom artifact was built

SBOM
= artifact-bound component inventory

SupplyChainPolicy
= versioned dependency/source/security/license governance

DependencyException
= temporary governed deviation, not hidden PASS

Performance/Quality Gates
= required evidence before release

Immutable Registry
= released byte retention authority

ReleaseManifest
= approved artifact + evidence binding

Deployment
= execution of exact approved digest
```

只有当 QSP 能明确回答：

```text
当前 production 的 backend/frontend/image digest 是什么？
这个 artifact 对应哪个 Git commit？
它具体由哪个 CI workflow、JDK、Maven、Node、base image 构建？
Maven实际解析了哪些 transitive dependencies？
Frontend lockfile hash是什么？
这个 container base image的 digest是什么？
这个 artifact对应哪个 SBOM？
某个 CVE 当前影响哪些已部署 Release？
某个 vulnerability exception什么时候到期？
这次 dependency upgrade到底改变了哪些 direct/transitive组件？
同一个 source revision重新 build为什么不是同一个 Release？
如果今天需要 rollback，能否拿到原来通过测试的确切 artifact bytes？
Staging与Production是不是部署同一个 digest？
如果 registry tag被移动，QSP为什么仍知道应该运行哪个artifact？
这个 build是否含有任何 production secret？
SBOM/provenance是否与artifact digest一致？
```

QSP 才具备生产量化平台所需要的软件供应链可追溯性、依赖治理与可重复构建基础。
