# QSP-15C M0 Repository Bootstrap 与 Build Baseline Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M0 — Repository & Build Baseline`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Primary Goal**: 建立 QSP 后续全部实现都能依赖的可重复仓库、构建、测试、PostgreSQL、Redis、版本身份与验证基线  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> **Important**: 本规格只实施 M0。不得提前实现 Market、Strategy、Trading、Backtest、AI、Live Execution 或 Production Governance 业务能力。

---

# 1. Objective

M0 的职责不是“先写一些能跑的代码”，而是建立一个以后所有 Milestone 都不需要反复推翻的工程底座。

M0 必须最终证明：

```text
Fresh Checkout
→ Toolchain Resolved
→ Dependencies Reproducibly Installed
→ PostgreSQL / Redis Available
→ Backend Compiles / Tests
→ Frontend Compiles / Tests
→ Build Identity Produced
→ Production Frontend Dist Verified
→ Verification Commands Stable
```

M0 不允许通过：

```text
IDE state
local manual DB
globally installed random packages
untracked .env
developer-specific path
```

才能工作。

必须达到：

```text
another developer / Codex
can clone the repository
follow documented commands
and reproduce the same project structure and build behavior
```

---

# 2. Fundamental Separation

必须始终成立：

```text
Repository Skeleton
≠ Business Architecture Implemented

Backend Starts
≠ Business Modules Implemented

Frontend Starts
≠ Operator Console Implemented

PostgreSQL Available
≠ Domain Schema Implemented

Redis Available
≠ Redis Is Source Of Truth

Build Green
≠ Production Ready

Build Identity
≠ Release Identity

Source Revision
≠ Artifact Digest

Same Commit
≠ Same Build

Docker Compose
≠ Production Deployment

Development Profile
≠ Production Profile

Health Endpoint
≠ Live Readiness

CI Baseline PASS
≠ Release Validation PASS

Frontend Bundle Builds
≠ Frontend Browser Compatibility Proven

Dependency Lock
≠ Supply Chain Fully Approved

M0 ACCEPTED
≠ M1 Automatically Accepted
```

---

# 3. M0 Scope

M0 只实现以下内容：

```text
Repository Skeleton
Root Documentation
Backend Build Baseline
Frontend Build Baseline
PostgreSQL / Redis Local Infrastructure
Testcontainers Baseline
Verification Scripts
CI Baseline
Build Identity Baseline
Frontend Dist Identity / Integrity Baseline
Dependency Lock / Resolution Discipline
Secret-Safe Local Configuration Pattern
Basic Health / Startup Smoke
```

---

# 4. M0 Non-Goals

M0 明确不实现：

```text
Market domain
Binance gateway
Kline schema
Strategy Runtime
Indicators
Signals
Portfolio
Position
Order
Fill
PnL
Paper Execution
Backtest
Experiment
Walk-Forward
Shadow
Promotion
OIDC
RBAC business roles
Production Secret Provider
LiveTradingControl
Kill Switch
AI
Operator Dashboard
Production Readiness
Go-Live
```

如果 Codex 在 M0 中开始创建：

```text
OrderService
StrategyService
BinanceOrderClient
PortfolioEntity
```

属于 scope violation。

---

# 5. M0 Work Units

正式拆成：

```text
M0-W01 Repository Skeleton
M0-W02 Backend Build Baseline
M0-W03 Frontend Build Baseline
M0-W04 PostgreSQL / Redis Compose
M0-W05 Verification & CI Commands
M0-W06 Build Identity / Lock / Dist Integrity
```

---

# 6. M0 Batch Order

默认顺序：

```text
M0-W01-B01
→ M0-W02-B01
→ M0-W03-B01
→ M0-W04-B01
→ M0-W05-B01
→ M0-W06-B01
→ M0-EXIT-B01
```

允许有限并行：

```text
M0-W02-B01 Backend Baseline
||
M0-W03-B01 Frontend Baseline
```

但必须在：

```text
M0-W01-B01
```

之后。

---

# 7. Shared File Ownership

M0 共享高冲突文件：

```text
README.md
AGENTS.md
PROJECT_STATUS.md
.gitignore
docker-compose.yml or docker/compose.yml
root scripts
CI workflow files
```

同一时间最好只有一个 Batch 修改这些文件。

---

# 8. Expected Repository Layout

M0 完成后至少：

```text
qsp/
├── AGENTS.md
├── PROJECT_STATUS.md
├── README.md
├── .gitignore
├── docker/
│   ├── compose.yml
│   └── README.md
├── docs/
│   └── implementation/
│       ├── MILESTONE-PLAN.md
│       ├── WORK-QUEUE.md
│       ├── WORK-UNIT-LOG.md
│       ├── RISK-REGISTER.md
│       └── KNOWN-DEVIATIONS.md
├── scripts/
│   ├── verify-backend.sh
│   ├── verify-frontend.sh
│   ├── verify-all.sh
│   └── ...
├── unx/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── .mvn/
│   └── src/
└── unm/
    ├── package.json
    ├── package-lock.json
    ├── tsconfig.json
    ├── vite.config.ts
    ├── src/
    └── tests/
```

具体辅助文件可按工具生成，但 repo 命名不得改变。

---

# 9. Repository Naming Invariants

固定：

```text
Repo: qsp
Frontend: unm
Backend: unx
Java root package: com.qsp
Main class: com.qsp.QspApplication
```

永远禁止：

```text
com.ai.qsp
```

---

# 10. M0-W01-B01 — Repository Skeleton

## Batch ID

```text
M0-W01-B01
```

## Risk

```text
R1 MODERATE
```

## Goal

创建或规范 QSP monorepo 骨架、根级文档、实施跟踪目录和安全 `.gitignore`。

---

# 11. Relevant Specs — W01

```text
QSP-00
QSP-15A
QSP-15B
```

---

# 12. W01 Scope

创建/确认：

```text
unm/
unx/
docker/
docs/
docs/implementation/
scripts/
AGENTS.md
PROJECT_STATUS.md
README.md
.gitignore
```

---

# 13. W01 Non-Goals

不生成：

```text
domain entities
DB business tables
REST business APIs
frontend business routes
```

---

# 14. Root README Requirements

`README.md` 至少说明：

```text
Project Name
QSP abbreviation
Repository layout
Backend prerequisites
Frontend prerequisites
Docker prerequisites
Quick start
Verification commands
Default safety statement
```

Default safety statement 必须明确：

```text
Live trading is disabled by default.
```

但 M0 不实现 Live control。

---

# 15. README Must Not Claim

禁止：

```text
Production-ready trading platform
Live trading supported
AI auto-trading available
```

因为尚未实现。

---

# 16. AGENTS.md Requirements

至少记录：

```text
QSP formal Markdown specs are source of truth
Java root package is com.qsp
Modular Monolith direction
Do not invent business semantics
Use PostgreSQL Testcontainers for SQL-critical tests
Do not use H2 as sole SQL proof
Use QspClock/Instant/UTC when time layer exists
Use BigDecimal for financial values
Do not use Redis as source of truth
Keep LIVE_TRADING_ENABLED=false when introduced
Never commit credentials
Do not rewrite applied Flyway migrations
Do not weaken tests to make them pass
Do not make frontend state authoritative
Run verification before claiming completion
```

M0 中尚未实现的约束可以作为未来开发守则存在。

---

# 17. PROJECT_STATUS Initial State

首次建立：

```text
# QSP Project Status

Current Milestone: M0
Current Work Unit: M0-W01
Current Batch: M0-W01-B01

Accepted Milestones:
- none

In Progress:
- M0-W01-B01 Repository Skeleton

Blocked:
- none

Latest Verification:
- not yet executed

Known Limitations:
- implementation baseline only
- no business capability implemented

Next Batch:
- M0-W02-B01 Backend Build Baseline
```

---

# 18. Implementation Tracking Files

创建：

```text
docs/implementation/MILESTONE-PLAN.md
docs/implementation/WORK-QUEUE.md
docs/implementation/WORK-UNIT-LOG.md
docs/implementation/RISK-REGISTER.md
docs/implementation/KNOWN-DEVIATIONS.md
```

---

# 19. MILESTONE-PLAN.md

只需简洁投影 15A：

```text
M0..M16
current milestone
hard dependency direction
```

不得复制全部正式设计。

---

# 20. WORK-QUEUE.md

初始至少包含：

```text
M0-W01-B01
M0-W02-B01
M0-W03-B01
M0-W04-B01
M0-W05-B01
M0-W06-B01
M0-EXIT-B01
```

状态：

```text
M0-W01-B01 = IN_PROGRESS
others = BACKLOG
```

---

# 21. WORK-UNIT-LOG.md

先创建格式说明，不预填未来 PASS。

---

# 22. RISK-REGISTER.md

初始可登记：

```text
toolchain version drift
Docker availability
PostgreSQL version mismatch
Node lock reproducibility
```

如果实际存在。

---

# 23. KNOWN-DEVIATIONS.md

如果没有：

```text
No known deviations.
```

不要伪造问题。

---

# 24. `.gitignore`

至少覆盖：

```text
Java target/
Maven local build output
Node modules
Vite dist
coverage
IDE metadata
OS metadata
.env
.env.*
except safe example file
local logs
temporary DB/data volumes if repository-local
Playwright report/test-results
```

但不要误忽略：

```text
package-lock.json
mvnw
formal docs
Flyway migrations
```

---

# 25. Secret-Safe Local Config Pattern

允许：

```text
.env.example
```

只包含：

```text
fake placeholder names
```

例如：

```text
QSP_DB_USER=qsp
QSP_DB_PASSWORD=change-me-local-only
```

不得包含真实 credential。

---

# 26. W01 Verification

至少：

```text
repository tree inspection
git status
git check-ignore relevant paths
```

如果已有 Git。

---

# 27. W01 Stop Conditions

立即停止如果：

```text
existing repo layout conflicts with fixed qsp/unm/unx naming
user files would be overwritten
existing formal implementation history exists and contradicts blank bootstrap assumption
real secrets are discovered
```

---

# 28. W01 Completion

必须：

```text
repo skeleton exists
tracking files exist
README truthful
AGENTS constraints exist
.gitignore safe
no business implementation added
```

---

# 29. M0-W02-B01 — Backend Build Baseline

## Batch ID

```text
M0-W02-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立可编译、可测试、可启动的 Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1 backend baseline。

---

# 30. Relevant Specs — W02

```text
QSP-00
QSP-01
QSP-12K
QSP-12N
QSP-15A
QSP-15B
```

---

# 31. Backend Toolchain

固定：

```text
Java 25 LTS
Maven Wrapper
Spring Boot 4.1.1
Spring Modulith 2.1.1
```

---

# 32. Backend Dependencies

M0 允许建立以下 baseline dependencies：

```text
spring-boot-starter
spring-boot-starter-actuator
spring-boot-starter-validation
spring-modulith-starter-core or approved equivalent
spring-boot-starter-jooq
flyway-core
postgresql
spring-data-redis or minimal Redis integration if baseline needed
micrometer
spring-boot-starter-test
junit-jupiter
testcontainers
testcontainers-postgresql
testcontainers-junit-jupiter
```

实际 artifact coordinates 以 Spring Boot 4.1.1 / Spring Modulith 2.1.1 兼容依赖为准。

---

# 33. No Unneeded Dependency

M0 不应加入：

```text
Spring Security/OIDC unless required for bootstrap
Spring AI
Binance SDK
Kafka
Spring Cloud
Kubernetes client
Python bridge
```

除非正式 build baseline 确实必须。

---

# 34. Backend Main Class

必须：

```java
package com.qsp;

public class QspApplication
```

入口：

```text
com.qsp.QspApplication
```

---

# 35. Backend Package Baseline

M0 可以只有：

```text
com.qsp
com.qsp.common
com.qsp.infrastructure
```

或直接只保留 main + future module placeholder。

不需要预建全部业务 class。

---

# 36. Module Skeleton Policy

M0 可创建模块 package directories：

```text
market
account
portfolio
strategy
trading
research
backtest
experiment
shadow
ai
evolution
```

但不要创建无意义：

```text
XxxService
XxxController
XxxEntity
```

空壳 class。

真正 module skeleton 属于 M1。

---

# 37. Application Configuration

至少：

```text
application.yml
application-local.yml optional
application-test.yml
```

不得嵌入真实 secret。

---

# 38. Default Startup Safety

M0 可以预留：

```text
qsp.live-trading-enabled=false
```

如果配置体系允许。

但 M0 不建立 Live 业务控制。

不得出现默认：

```text
true
```

---

# 39. Actuator

至少启用：

```text
health
info
```

M0 不应把：

```text
env
configprops
heapdump
threaddump
```

公开暴露。

---

# 40. Basic Health

只表示：

```text
application process health
```

不得命名成：

```text
live-readiness
```

---

# 41. Maven Compiler

必须明确 Java 25。

---

# 42. Reproducible Build Configuration

Maven 应尽量固定：

```text
plugin versions
source encoding UTF-8
build timestamp normalization if applicable
```

遵 12N。

---

# 43. Maven Wrapper

必须入库：

```text
mvnw
mvnw.cmd
.mvn/wrapper/...
```

---

# 44. No Global Maven Assumption

README 优先命令：

```text
./mvnw
```

而不是只写：

```text
mvn
```

---

# 45. Backend Test Baseline

至少：

```text
QspApplication context test
architecture baseline smoke
basic JUnit test
```

---

# 46. No H2

M0 不引入 H2。

---

# 47. Testcontainers Baseline

至少证明：

```text
PostgreSQL container can start
backend test can connect
```

可以在 W04 完成最终集成，但依赖先就位。

---

# 48. jOOQ Baseline

M0 只需要：

```text
dependency/configuration baseline
```

不生成 business schema classes。

如果空 schema 让 generation不必要，可留到 M1。

---

# 49. Flyway Baseline

M0 至少：

```text
Flyway enabled
migration location fixed
```

可创建：

```text
db/migration/.gitkeep
```

或一个只验证环境/extension 的最小 migration。

不应创建 business tables。

---

# 50. Backend Logging

必须：

```text
structured/safe baseline
no secret logging
```

M0 不需要完整 production JSON logging，除非 baseline已正式决定。

---

# 51. Backend Build Commands

必须可执行：

```text
./mvnw test
./mvnw verify
./mvnw spring-boot:run
```

---

# 52. Backend Verification

至少：

```text
./mvnw -version
./mvnw test
./mvnw verify
```

如果 `spring-boot:run` 自动化 smoke：

确认 health endpoint。

---

# 53. W02 Stop Conditions

停止如果：

```text
Java 25 unavailable
Spring Boot 4.1.1 artifact cannot resolve
Spring Modulith 2.1.1 incompatible
existing backend uses different root package with real implementation
dependency resolution requires unapproved repository
```

---

# 54. W02 Forbidden Shortcuts

禁止：

```text
downgrade Java silently
downgrade Spring Boot silently
use com.ai.qsp
add H2
disable tests
remove Modulith dependency just to compile
```

---

# 55. W02 Completion

必须：

```text
backend compiles
backend tests pass
main class correct
Actuator health works
Maven wrapper works
no business feature implemented
```

---

# 56. M0-W03-B01 — Frontend Build Baseline

## Batch ID

```text
M0-W03-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立 Vue 3 / TypeScript / Vite 8 / Node 24 LTS 的可重复 frontend baseline。

---

# 57. Relevant Specs — W03

```text
QSP-00
QSP-02
QSP-14O
QSP-14P
QSP-14Q
QSP-15A
QSP-15B
```

---

# 58. Frontend Toolchain

固定：

```text
Node.js 24 LTS
Vue 3
TypeScript
Vite 8
Pinia
Vue Router
Element Plus
Apache ECharts
Vitest
Playwright
ESLint
Prettier
```

---

# 59. Package Manager

V1 M0 默认：

```text
npm
```

如果现有 repo 已正式采用：

```text
pnpm
```

不得擅自切换。

若全新仓库：

使用：

```text
npm + package-lock.json
```

是允许的默认。

---

# 60. Lockfile

必须提交：

```text
package-lock.json
```

并使用：

```text
npm ci
```

进行正式验证。

---

# 61. Node Version Declaration

至少一处正式声明：

```text
package.json engines
```

可再加入：

```text
.nvmrc
```

或：

```text
.node-version
```

但不强制多份。

---

# 62. Frontend Minimal Application

M0 只需要：

```text
App Shell placeholder
Router
Pinia registration
basic root page
build identity placeholder
```

不实现业务 Workspace。

---

# 63. Frontend Routes

M0 可仅有：

```text
/
```

或：

```text
/bootstrap
```

开发页。

不得预建大量 fake business page。

---

# 64. No Fake Operator Data

禁止在正式 source 中加入：

```text
fake Portfolio
fake Order
fake PnL
fake Live state
```

作为未来 UI authority。

---

# 65. Frontend Directory Baseline

建议：

```text
unm/src/
├── app/
├── router/
├── stores/
├── shared/
├── design-system/
├── platform/
├── App.vue
└── main.ts
```

业务 workspace目录可在 M14 建立。

---

# 66. API Client Baseline

M0 可以建立空的：

```text
shared/api/
```

只包含：

```text
base URL config
safe fetch/client wrapper skeleton
```

但不实现业务 DTO。

---

# 67. No Generic POST Retry

从 M0 就禁止。

---

# 68. Frontend Environment Variables

必须使用：

```text
VITE_*
```

仅存：

```text
public runtime/build configuration
```

绝不能放：

```text
secret
private API credential
exchange key
```

---

# 69. `.env.example`

只提供：

```text
VITE_QSP_API_BASE_URL
```

等公开配置。

---

# 70. Element Plus

M0 只需证明可集成。

不要为了 demo：

```text
full-library eager import
```

如果 14Q 要求按需策略，M0 即按该方向初始化。

---

# 71. ECharts

M0 可安装依赖，但无需在 initial page 中加载。

必须避免：

```text
import * as echarts
```

进入初始 bundle仅为测试安装。

---

# 72. Frontend Tests

至少：

```text
App smoke test
router smoke
build identity module unit test if already introduced
```

---

# 73. Playwright Baseline

至少：

```text
one smoke spec
```

验证：

```text
app loads
expected bootstrap text visible
```

---

# 74. Frontend Build Commands

至少：

```text
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

可增加：

```text
npm run test:e2e
```

---

# 75. No Nondeterministic Install

正式验证禁止：

```text
npm install
```

作为 CI build command。

---

# 76. TypeScript Strictness

建议：

```text
strict = true
```

不得为了快速起步全面关闭。

---

# 77. No `any` Baseline

初始模板不应大量：

```ts
any
```

---

# 78. ESLint / Prettier

必须可执行并与 Vue/TS兼容。

---

# 79. Frontend Build Output

固定：

```text
dist/
```

并由 `.gitignore` 忽略，除非未来正式策略另有要求。

---

# 80. Public Source Map

Production build 默认：

```text
disabled or hidden/private
```

M0 不公开 `.map`。

---

# 81. Service Worker

M0 明确：

```text
no service worker registration
```

---

# 82. Remote Runtime Script

Production frontend 不依赖第三方 remote JS。

---

# 83. W03 Verification

至少：

```text
node --version
npm --version
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

Playwright 如果 W04 后才有稳定 backend，不必等 backend；M0 smoke 可运行静态 Vite preview。

---

# 84. W03 Stop Conditions

停止如果：

```text
Node 24 unavailable
Vite 8 incompatible with selected package versions
existing frontend package manager differs
existing formal frontend implementation would be overwritten
```

---

# 85. W03 Forbidden Shortcuts

禁止：

```text
use legacy Vue
disable strict mode globally
skip lockfile
commit node_modules
enable service worker
include secrets in VITE vars
```

---

# 86. W03 Completion

必须：

```text
npm ci deterministic
lint passes
typecheck passes
unit tests pass
production build passes
no public secret
no fake business authority
```

---

# 87. M0-W04-B01 — PostgreSQL / Redis Compose

## Batch ID

```text
M0-W04-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立统一、可重复的本地 PostgreSQL 18.x / Redis 8.x 开发与测试基础设施。

---

# 88. Relevant Specs — W04

```text
QSP-00
QSP-12J
QSP-12K
QSP-12N
QSP-15A
QSP-15B
```

---

# 89. Compose Location

固定优先：

```text
docker/compose.yml
```

Root README 提供命令。

---

# 90. PostgreSQL Version

必须：

```text
18.x
```

镜像必须固定到：

```text
specific approved tag
```

而不是：

```text
latest
```

---

# 91. Redis Version

必须：

```text
8.x
```

同样不能：

```text
latest
```

---

# 92. Container Names

避免依赖固定 global container name，防止多个 checkout 冲突。

可以使用 Compose project namespace。

---

# 93. PostgreSQL Local Credentials

只允许：

```text
local-development values
```

不得与 production credential复用。

---

# 94. Volume

Local compose 可使用 named volume。

README 必须说明：

```text
how to stop
how to remove disposable local data
```

---

# 95. Destructive Command Warning

例如：

```text
docker compose down -v
```

必须标：

```text
DELETES LOCAL DEVELOPMENT DATA
```

---

# 96. PostgreSQL Healthcheck

必须有合理：

```text
pg_isready
```

healthcheck。

---

# 97. Redis Healthcheck

必须有：

```text
PING
```

或镜像支持的安全 healthcheck。

---

# 98. Backend Connection

Local backend config 从 environment / profile读取：

```text
JDBC URL
DB username
DB password
Redis host/port
```

不得硬编码 production信息。

---

# 99. Testcontainers vs Compose

正式测试优先：

```text
Testcontainers
```

Local manual development：

```text
Compose
```

必须保持：

```text
Compose DB
≠ test DB authority
```

---

# 100. No Shared Developer DB Requirement

单元/集成 CI 不依赖：

```text
developer manually started Compose
```

---

# 101. Testcontainers PostgreSQL

至少一个 integration smoke test：

```text
start PostgreSQL 18.x compatible container
connect
run Flyway
perform simple query
```

---

# 102. Testcontainers Redis

可建立一个 smoke：

```text
start Redis 8.x
PING
```

如果 backend baseline已有 Redis client。

---

# 103. Redis Authority Test

M0 可以添加 architecture/documentation check：

```text
Redis may be absent without changing persistent truth
```

不需要 business semantics。

---

# 104. Compose Network

使用内部 compose network。

不暴露不必要服务。

---

# 105. Port Configuration

允许默认：

```text
5432
6379
```

但最好支持 environment override，防止本机冲突。

---

# 106. No Admin UI

M0 不添加：

```text
pgAdmin
RedisInsight
```

除非有明确需要。

---

# 107. No Kafka / MQ

M0 Compose 禁止加入：

```text
Kafka
RabbitMQ
Elasticsearch
```

---

# 108. Docker Documentation

`docker/README.md` 至少：

```text
start
health
stop
destroy local data warning
versions
ports
```

---

# 109. W04 Verification

至少：

```text
docker compose config
docker compose up -d
docker compose ps
PostgreSQL health
Redis health
backend integration smoke
docker compose down
```

不能默认执行：

```text
down -v
```

除非是 disposable CI/local setup。

---

# 110. W04 Stop Conditions

停止如果：

```text
Docker unavailable
required image tag unavailable
version mismatch cannot be resolved
existing compose contains production-sensitive resources
```

---

# 111. W04 Completion

必须：

```text
PostgreSQL starts healthy
Redis starts healthy
versions correct
backend Testcontainers independent
local docs correct
no latest tags
```

---

# 112. M0-W05-B01 — Verification & CI Commands

## Batch ID

```text
M0-W05-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立稳定、统一、可在 Codex/开发机/CI 使用的验证入口。

---

# 113. Relevant Specs — W05

```text
QSP-12K
QSP-12L
QSP-12N
QSP-14Q
QSP-15A
QSP-15B
```

---

# 114. Verification Script Principles

脚本必须：

```text
fail fast
return non-zero on failure
not hide command output
not retry tests automatically
not mutate production-like data
```

---

# 115. Required Root Verification

至少：

```text
scripts/verify-backend.sh
scripts/verify-frontend.sh
scripts/verify-all.sh
```

Windows support可以通过 README 命令而不是强制 `.cmd`。

---

# 116. `verify-backend.sh`

至少执行：

```text
cd unx
./mvnw test
./mvnw verify
```

避免重复过度执行可按 Maven lifecycle优化，但最终语义等价。

---

# 117. `verify-frontend.sh`

至少：

```text
cd unm
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

是否含 Playwright：

可通过：

```text
VERIFY_E2E=true
```

或独立脚本。

---

# 118. `verify-all.sh`

顺序：

```text
backend
frontend
```

如果任一失败：

```text
exit non-zero
```

---

# 119. Optional Scripts

允许：

```text
scripts/verify-e2e.sh
scripts/start-local-infra.sh
scripts/stop-local-infra.sh
scripts/check-toolchain.sh
```

---

# 120. No Magic Tool Installation

脚本不得自动：

```text
install Java
install Node
install Docker
curl | sh random installer
```

只检测并报错。

---

# 121. Toolchain Check

至少检查：

```text
Java major = 25
Node major = 24
Docker available if infra/e2e requested
```

---

# 122. Maven Wrapper Integrity

CI必须使用：

```text
./mvnw
```

---

# 123. npm CI

CI必须使用：

```text
npm ci
```

---

# 124. CI Provider

本规格不强制 GitHub Actions。

如果 repository 已使用某 CI：

复用。

全新 repo 可建立：

```text
.github/workflows/ci.yml
```

作为默认。

---

# 125. CI Stages

至少：

```text
backend-quality
frontend-quality
```

可并行。

---

# 126. Backend CI

至少：

```text
checkout
Java 25
./mvnw verify
```

Testcontainers 需有 Docker runtime。

---

# 127. Frontend CI

至少：

```text
checkout
Node 24
npm ci
lint
typecheck
unit test
production build
```

---

# 128. Playwright CI

M0 至少可以建立：

```text
smoke
```

可单独 job。

---

# 129. No Automatic Test Retry

CI 不配置：

```text
retry 3 until green
```

用于核心 suite。

Playwright retry如果未来为浏览器基础设施噪声使用，必须遵 12K flaky governance；M0 默认关闭。

---

# 130. CI Cache

允许缓存：

```text
Maven repository
npm cache
```

但 lockfile / build identity仍必须控制。

---

# 131. Cache ≠ Dependency Authority

---

# 132. CI Artifact

M0 可保存：

```text
backend build artifact
frontend dist
test reports
```

但不等于正式 Release。

---

# 133. CI Secret

M0 CI 不需要真实业务 secret。

---

# 134. No Production Credential In CI

---

# 135. CI Branch

不要求正式 release branch策略，留给 12E/M13。

---

# 136. Verification Docs

README 必须有：

```text
Fast local check
Full local check
Infra start/stop
```

---

# 137. W05 Verification

至少运行：

```text
scripts/verify-backend.sh
scripts/verify-frontend.sh
scripts/verify-all.sh
```

并验证错误 command 能返回 non-zero。

---

# 138. W05 Stop Conditions

停止如果：

```text
baseline backend/frontend tests already failing for unresolved reason
CI runtime cannot provide Java 25 / Node 24
Testcontainers cannot run in chosen CI
```

不得通过删除测试解决。

---

# 139. W05 Completion

必须：

```text
one-command backend verification
one-command frontend verification
one-command full verification
CI equivalents
no hidden retries
```

---

# 140. M0-W06-B01 — Build Identity / Lock / Dist Integrity

## Batch ID

```text
M0-W06-B01
```

## Risk

```text
R2 HIGH
```

## Goal

建立后续 Release/Supply Chain 可复用的最小 Build Identity、dependency lock discipline 和 Frontend dist integrity baseline。

---

# 141. Relevant Specs — W06

```text
QSP-12N
QSP-14N
QSP-14Q
QSP-15A
QSP-15B
```

---

# 142. Backend Build Identity

至少能生成：

```text
BackendBuildIdentity
├── sourceRevision
├── sourceTreeState
├── javaVersion
├── mavenVersion
├── applicationVersion
├── builtAt
└── buildIdentityHash
```

M0 可以是构建 metadata 文件，不需要完整 production provenance系统。

---

# 143. Frontend Build Identity

至少：

```text
FrontendBuildIdentity
├── frontendBuildId
├── sourceRevision
├── sourceTreeState
├── nodeVersion
├── packageManager
├── lockfileHash
├── viteVersion
├── applicationVersion
├── builtAt
└── buildIdentityHash
```

---

# 144. Source Tree State

至少：

```text
CLEAN
DIRTY
UNKNOWN
```

---

# 145. Production Policy Placeholder

M0 只需建立：

```text
DIRTY is observable
```

正式 Production Candidate 拒绝 DIRTY 属于后续 Release governance。

---

# 146. Source Revision

优先从：

```text
git commit SHA
```

获取。

如果非 Git 环境：

```text
UNKNOWN
```

不得伪造。

---

# 147. Dirty Detection

通过 Git：

```text
git status --porcelain
```

或等价。

---

# 148. Build Identity Hash

必须由稳定字段 canonical serialization计算。

---

# 149. Build Timestamp

不是 identity唯一来源。

---

# 150. Dependency Lock — Frontend

正式：

```text
package-lock.json
```

hash进入 FrontendBuildIdentity。

---

# 151. Dependency Resolution — Backend

Maven 没有传统 lockfile时：

M0 至少生成：

```text
resolved dependency tree/report
```

并记录：

```text
pom.xml hash
```

可后续 M13强化为 manifest/provenance。

---

# 152. No Fake Maven Lock

不要为了“有 lockfile”自造不成熟机制。

---

# 153. Build Metadata Location

建议：

```text
unx/target/qsp-build-info.json
unm/dist/qsp-build-info.json
```

或其他 build output路径。

Source tree 中可保留 schema/template，不提交每次生成的 timestamp artifact。

---

# 154. Frontend Runtime Exposure

前端运行时可安全读取：

```text
frontendBuildId
sourceRevision
buildIdentityHash
```

M0 bootstrap page可暂时显示在 dev info。

---

# 155. Backend Runtime Exposure

可通过：

```text
Actuator info
```

安全暴露：

```text
application version
source revision
build identity hash
```

不得暴露：

```text
secret
absolute private paths
environment dump
```

---

# 156. Frontend Bundle Manifest Baseline

M0 至少使用 Vite manifest：

```text
build.manifest = true
```

或等效机制。

---

# 157. QSP Bundle Report

M0 可建立最小脚本：

```text
scripts / unm scripts
```

产生：

```text
initial JS files
initial CSS files
file sizes
gzip sizes
manifest hash
```

完整 route budget在 14Q/M14继续强化。

---

# 158. Frontend Dist Integrity

至少验证：

```text
index.html exists
manifest exists
all manifest references exist
content-hashed JS/CSS names
no public source maps
no Service Worker registration
no obvious test fixtures
no obvious secret fixture
```

---

# 159. Content Hash

Vite 默认 hashed assets必须保留。

---

# 160. No `app.js` Fixed Production Asset

除非 build system同时提供 immutable digest identity，但默认采用 hashed filenames。

---

# 161. Index Cache

M0 不配置 production web server，但文档必须记录：

```text
index.html should be revalidated
hashed assets may be immutable
```

留给 deployment实现。

---

# 162. Frontend Service Worker Check

构建输出不得包含：

```text
sw.js registration
workbox runtime
```

除非明确不是 Service Worker。

---

# 163. Source Map Check

Production dist：

```text
*.map
```

默认不存在。

---

# 164. Secret Scan Baseline

M0 至少建立轻量检查或 CI hook：

```text
dist
source
config examples
```

不含真实 credential pattern。

如果项目已有正式 secret scanner，复用。

---

# 165. No Homegrown Weak Secret Scanner As Authority

简单 grep只能是辅助。

完整 supply-chain/security scan属于 M13。

---

# 166. Build Identity Reproducibility Test

同一 source tree 连续生成 identity：

除：

```text
builtAt
```

外稳定。

如果 `builtAt`进入 hash：

必须规范，否则会导致：

```text
same inputs → different identity
```

因此推荐：

```text
buildIdentityHash
excludes volatile wall-clock timestamp
```

或使用 SOURCE_DATE_EPOCH / normalized timestamp。

---

# 167. Identity Hash Inputs

推荐包括：

```text
sourceRevision
sourceTreeState
toolchain versions
lock/dependency manifest hash
application version
build config hash
```

---

# 168. BuiltAt

可以作为 metadata，但不应单独导致 semantic identity变化，除非正式 BuildIdentity模型明确包含并接受每次build不同identity。

M0必须在文档中明确策略。

---

# 169. Recommended Strategy

M0 使用：

```text
BuildInstanceId
```

与：

```text
ReproducibleBuildKey
```

区分更清晰。

如果暂不引入两个概念，至少写清：

```text
buildIdentityHash = deterministic input identity
builtAt = observation metadata
```

---

# 170. Frontend Lock Verification

CI：

```text
npm ci
```

已经验证 lock一致。

额外检查：

```text
package-lock.json exists
```

---

# 171. Maven Dependency Snapshot

可执行：

```text
./mvnw dependency:tree
```

输出作为 build report。

---

# 172. Supply Chain Boundaries

M0 不做：

```text
SBOM gate
vulnerability policy
license approval
waiver
reproducibility certification
```

这些留给 M13。

---

# 173. W06 Verification

至少：

```text
backend build metadata generated
frontend build metadata generated
source revision correct or UNKNOWN
dirty state correct
npm lock hash stable
Vite manifest exists
dist integrity script passes
no .map public
no service worker
```

---

# 174. W06 Stop Conditions

停止如果：

```text
build metadata would require secret exposure
source revision cannot be determined but code tries to fake one
dist contains unapproved remote runtime code
production sourcemaps unexpectedly public
```

---

# 175. W06 Completion

必须：

```text
build identity baseline exists
frontend lock discipline exists
backend dependency resolution evidence exists
frontend dist integrity baseline exists
runtime safe identity exposure exists
```

---

# 176. M0-EXIT-B01 — Milestone Exit Review

## Batch ID

```text
M0-EXIT-B01
```

## Risk

```text
R2 HIGH
```

## Goal

不新增业务功能，只验证 M0 是否达到可供 M1 依赖的工程成熟度。

---

# 177. M0 Exit Entry Conditions

以下 Batch 均：

```text
READY_FOR_REVIEW
```

至少：

```text
M0-W01-B01
M0-W02-B01
M0-W03-B01
M0-W04-B01
M0-W05-B01
M0-W06-B01
```

---

# 178. Exit Verification — Repository

检查：

```text
repo naming
unm/unx
AGENTS
PROJECT_STATUS
implementation tracking
.gitignore
README truthfulness
```

---

# 179. Exit Verification — Backend

运行：

```text
cd unx
./mvnw -version
./mvnw verify
```

必须确认：

```text
Java 25
Spring Boot 4.1.1
Spring Modulith 2.1.1
root package com.qsp
main class QspApplication
```

---

# 180. Exit Verification — Frontend

运行：

```text
cd unm
node --version
npm --version
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

必须确认：

```text
Node 24
Vite 8
Vue 3
```

---

# 181. Exit Verification — Infrastructure

至少：

```text
docker compose config
PostgreSQL 18.x
Redis 8.x
healthchecks
Testcontainers independent smoke
```

---

# 182. Exit Verification — Dist

检查：

```text
frontend manifest
content hashes
build identity
no public sourcemaps
no service worker
no secret
```

---

# 183. Exit Verification — Safety

必须确认：

```text
no real exchange credential
no real production credential
no Live execution code
no Live enabled default
no business fake data authority
```

---

# 184. Exit Verification — Tracking

`PROJECT_STATUS.md` 应更新为：

```text
Current Milestone: M0
State: READY_FOR_REVIEW
```

不能自行写：

```text
ACCEPTED
```

---

# 185. Exit Review Output

必须生成 M0 Completion Report：

```text
Milestone: M0
State: READY_FOR_REVIEW

Work Units:
- W01 ...
- W02 ...
...

Toolchains:
- Java:
- Maven:
- Node:
- npm:
- PostgreSQL:
- Redis:

Backend:
- build:
- tests:
- actuator:

Frontend:
- lint:
- typecheck:
- tests:
- build:
- Playwright smoke:

Infrastructure:
- compose:
- Testcontainers:

Build Identity:
- backend:
- frontend:
- lock:
- dist integrity:

Security:
- no secrets:
- no public sourcemaps:
- no remote runtime scripts:
- no service worker:

Known Limitations:
- ...

Deferred To M1+:
- ...

Blockers:
- ...

Recommended Next Milestone:
- M1 Architecture & Persistence Foundation

Ready For Review:
- YES / NO
```

---

# 186. M0 Requirement Mapping

至少建立：

```text
QSP-15C-REQ-001 qsp/unm/unx repository naming and Java root package must be fixed before business implementation begins

QSP-15C-REQ-002 M0 must provide reproducible backend and frontend build entrypoints through repository-managed wrappers/lockfiles

QSP-15C-REQ-003 Java 25, Spring Boot 4.1.1 and Spring Modulith 2.1.1 must be verified rather than silently downgraded

QSP-15C-REQ-004 Node.js 24 LTS, Vue 3 and Vite 8 must be verified rather than silently substituted with incompatible baselines

QSP-15C-REQ-005 PostgreSQL 18.x and Redis 8.x local infrastructure must use explicit non-latest versions

QSP-15C-REQ-006 PostgreSQL integration tests must use Testcontainers and must not depend on a manually started developer database

QSP-15C-REQ-007 H2 must not be introduced as the sole proof of SQL correctness

QSP-15C-REQ-008 Redis must be established as rebuildable infrastructure and must not be documented or implemented as source of truth

QSP-15C-REQ-009 root README/AGENTS/PROJECT_STATUS and implementation tracking files must exist before sustained Codex implementation begins

QSP-15C-REQ-010 M0 must not introduce Market, Trading, Strategy, AI or Live business authority

QSP-15C-REQ-011 Live trading must remain disabled by default and no real exchange submission path may be introduced in M0

QSP-15C-REQ-012 local and CI configuration must not require real production credentials

QSP-15C-REQ-013 frontend production dependencies must be reproducibly installed from the committed lockfile

QSP-15C-REQ-014 production frontend output must not publicly expose source maps by default

QSP-15C-REQ-015 M0 frontend must not register a Service Worker

QSP-15C-REQ-016 production frontend must not depend on arbitrary remote runtime JavaScript/CDN scripts

QSP-15C-REQ-017 frontend dist must use content-hashed static assets and generate a machine-readable manifest

QSP-15C-REQ-018 frontend and backend build identity metadata must expose exact source revision or explicit UNKNOWN rather than fabricated identity

QSP-15C-REQ-019 build identity hashing must distinguish deterministic build inputs from volatile observation timestamps

QSP-15C-REQ-020 M0 verification scripts must fail non-zero on test/build failures and must not retry core tests until green

QSP-15C-REQ-021 CI must execute backend and frontend quality baselines using repository-controlled toolchain inputs

QSP-15C-REQ-022 M0 completion must run actual verification commands and must not report unexecuted checks as PASS

QSP-15C-REQ-023 M0 completion must leave the repository ready for M1 without requiring IDE-only state or developer-specific hidden configuration

QSP-15C-REQ-024 M0 must preserve existing user changes and must not use destructive repository resets as bootstrap behavior

QSP-15C-REQ-025 M0 may be marked READY_FOR_REVIEW by Codex but must not be self-declared ACCEPTED
```

建议全部 Q0。

---

# 187. M0 Tests

至少覆盖：

```text
backend context
backend actuator health
Java version enforcement where feasible
PostgreSQL Testcontainers smoke
Redis Testcontainers smoke if Redis baseline initialized
frontend app smoke
frontend router smoke
frontend production build
frontend dist integrity
build identity generation
dirty source detection
package lock presence
no public sourcemap
no service worker
verification script failure propagation
```

---

# 188. Architecture Tests At M0

M0 可建立最小 guard：

```text
root package com.qsp
no com.ai.qsp package
```

完整 module boundary在 M1。

---

# 189. Toolchain Enforcement

Backend：

可使用 Maven Enforcer 或等效：

```text
require Java 25
```

Frontend：

可通过：

```text
package engines
CI setup
check-toolchain script
```

要求 Node 24。

---

# 190. No Silent Toolchain Fallback

如果开发机不满足：

应该：

```text
fail with clear message
```

而不是自动：

```text
use Java 21
use Node 20
```

---

# 191. Backend Version Verification

测试/脚本应能验证：

```text
Spring Boot resolved version
Spring Modulith resolved version
```

可通过 Maven effective POM / dependency tree。

---

# 192. Frontend Version Verification

脚本可读取：

```text
package.json
package-lock
```

确认：

```text
Vue major
Vite major
```

---

# 193. Compose Version Verification

脚本可：

```text
docker compose config
```

解析 image tags，避免 latest。

---

# 194. Build Output Directories

必须保持：

```text
unx/target
unm/dist
```

为 generated output。

---

# 195. No Generated Output As Formal Source

除非 supply-chain证据被正式上传/归档。

---

# 196. Local Development Start

README 推荐：

```text
1. start infra
2. start backend
3. start frontend
```

---

# 197. Suggested Commands

示例：

```bash
docker compose -f docker/compose.yml up -d

cd unx
./mvnw spring-boot:run

cd ../unm
npm ci
npm run dev
```

具体端口以实际配置为准。

---

# 198. Ports

建议：

```text
backend: 8080
frontend dev: 5173
postgres: 5432
redis: 6379
```

但必须支持合理 override。

---

# 199. CORS Baseline

开发环境如 frontend/backend分端口：

允许：

```text
local development origin
```

但不要：

```text
Access-Control-Allow-Origin: *
```

作为 production baseline。

---

# 200. Production CORS

留给安全/部署治理。

---

# 201. Local Profile

允许：

```text
local
test
```

profile。

---

# 202. Production Profile

M0 不需要完整生产配置。

不得创建：

```text
fake production secrets
```

---

# 203. Backend Test Profile

必须能自动连接 Testcontainers。

不要要求：

```text
application-test.yml contains localhost DB
```

---

# 204. Flyway Startup

Testcontainers smoke应验证：

```text
Flyway executes
```

即使暂无 business migration。

---

# 205. jOOQ Generation Timing

如果 M0 没有业务 schema：

允许：

```text
generation configured but deferred to M1
```

Completion Report 必须明确。

不能假装已生成有意义 model。

---

# 206. Maven Multi-Module

M0 默认不需要把 `unx`拆成多个 Maven module。

因为架构基线是：

```text
Modular Monolith
```

Java package/module边界即可。

---

# 207. No Premature Maven Multi-Module

除非 QSP-01正式要求。

---

# 208. Frontend Monorepo Tooling

M0 不需要：

```text
Nx
Turborepo
pnpm workspace
```

因为仅一个 frontend app。

---

# 209. No Premature Tooling Platform

---

# 210. Lint Scope

Backend：

可暂不增加额外 lint插件，除非已有 baseline。

Frontend：

ESLint + Prettier必须。

---

# 211. Formatting

避免在 M0 对用户已有代码做全仓格式化。

---

# 212. Unit Test Naming

Backend：

```text
*Test
```

Integration：

```text
*IT
```

如果 Maven lifecycle作区分。

具体 conventions可在 M1正式固定。

---

# 213. Testcontainers Reuse

CI 不依赖本地 reuse。

---

# 214. Docker Image Pull

CI 网络问题属于：

```text
ENVIRONMENT_FAILURE
```

不能改测试绕过。

---

# 215. Supply Chain Minimum

M0 至少记录：

```text
Java version
Maven version
Node version
npm version
PostgreSQL image
Redis image
package lock hash
source revision
```

---

# 216. SBOM

M0 不强制完整 SBOM gate。

如果工具容易生成可以保留 artifact，但不能把它冒充：

```text
QSP-12N full SupplyChainGate
```

---

# 217. Vulnerability Scan

M0 可运行基础依赖扫描，但不是 M0 Exit硬条件，除非现有 CI政策要求。

---

# 218. License Scan

同理。

---

# 219. No Runtime AI Dependency

Backend M0 不引入 Spring AI 只是为了“以后会用”。

Spring AI在真正 M12需要或 M1 architecture正式要求时加入。

---

# 220. No Binance SDK

Market REST/WS 在 M2 才决定 gateway技术。

---

# 221. No Trading Exchange SDK

M11再决定。

---

# 222. Build Baseline Simplicity

M0应保持：

```text
small
boring
reproducible
```

---

# 223. Repository Security Review

Exit前至少检查：

```text
.env not tracked
no *.pem
no *.key
no access token
no API secret
```

---

# 224. Example Secret Value

测试/文档可使用：

```text
TEST_ONLY_NOT_A_SECRET
```

或明显假值。

---

# 225. No Real-Looking Long Token

避免误导扫描/维护者。

---

# 226. CI Permissions

如果使用 GitHub Actions：

默认最小：

```text
contents: read
```

除非 job确实需要更多。

---

# 227. No CI Write Token Requirement

M0 baseline不需要 release publish。

---

# 228. Dependabot / Renovate

M0 不强制。

可留给 supply-chain治理。

---

# 229. Docker Compose Secrets

Local compose可用 env var，但不提交真实值。

---

# 230. PostgreSQL Authentication

Local环境不应：

```text
trust
```

作为默认，如果容易配置密码认证。

---

# 231. Redis Authentication

Local开发是否设密码可按 baseline决定。

即使 local 无密码，也不能被误解为 production策略。

---

# 232. Host Binding

Local Postgres/Redis暴露到：

```text
127.0.0.1
```

优先于：

```text
0.0.0.0
```

如果 Compose配置支持。

---

# 233. Docker Data

Repository不得提交：

```text
database volume files
```

---

# 234. Backend Info Endpoint

Actuator `/actuator/info` 可包含：

```text
application name
version
build identity hash
source revision
```

---

# 235. Frontend Bootstrap Page

开发 bootstrap page可以显示：

```text
QSP
Frontend Build
API Connection Status
```

但不要显示虚假的：

```text
Trading Healthy
Live Ready
```

---

# 236. API Connectivity

如果 M0 frontend访问 backend health：

只能说明：

```text
backend reachable
```

不得标：

```text
system healthy
```

---

# 237. Browser Support

M0只建立现代 browser baseline，不需完整 14Q matrix acceptance。

Playwright Chromium smoke最低可用。

如果配置三个 engine成本合理，也可立即建立。

---

# 238. Accessibility

Bootstrap page必须基本：

```text
semantic heading
keyboard accessible
no color-only status
```

---

# 239. Frontend Styling

M0 只需最小 CSS。

不投入 Design System实现，14P/M14再完成。

---

# 240. No Dashboard Polish

---

# 241. Error Handling

Frontend API bootstrap失败：

显示：

```text
Backend unavailable
```

而不是空白页。

---

# 242. Backend Startup Without DB

策略可选择：

```text
fail startup
```

或 health degraded，取决于 baseline配置。

对于 QSP，PostgreSQL作为 source of truth，正式应用通常应要求 DB。

M0 local smoke必须记录实际行为。

---

# 243. Redis Startup Without Redis

M0 不要让 Redis成为 backend最小启动的不可解释 authority。

如果 Redis client配置存在：

可：

```text
optional local dependency
```

或 health degraded。

正式策略 M1/M13再固定。

---

# 244. PostgreSQL Is Required

一旦 persistence baseline启用：

正式 backend集成运行需要 PostgreSQL。

---

# 245. Redis Is Rebuildable

M0文档必须明确：

```text
loss of Redis does not equal loss of business truth
```

---

# 246. Database Name

建议：

```text
qsp
```

测试由 Testcontainers创建独立数据库。

---

# 247. Database Schema

可使用：

```text
public
```

V1。

除非 QSP-01/12J以后决定独立 schema。

---

# 248. Timezone

PostgreSQL/session尽量：

```text
UTC
```

或应用明确以 UTC读写。

M0记录。

---

# 249. JVM Timezone

不强依赖 OS local timezone。

测试应以：

```text
Instant
```

为基线。

---

# 250. Frontend Timezone

M0不建立业务时间逻辑。

---

# 251. Build Identity and Time

BuiltAt 使用：

```text
UTC ISO-8601
```

---

# 252. Hash Encoding

统一：

```text
SHA-256
hex lowercase
```

建议。

---

# 253. Hash No Secret

Build identity hash输入不得包含 secret。

---

# 254. Hash Canonicalization

必须稳定：

```text
ordered fields
UTF-8
explicit separators or canonical JSON
```

---

# 255. Build Identity Unit Tests

至少：

```text
same inputs -> same hash
changed source revision -> different hash
changed lock hash -> different hash
builtAt change -> hash behavior matches documented policy
```

---

# 256. Dirty Source Unit/Integration Test

如果测试环境是 Git repository：

验证 dirty检测。

若 CI checkout机制影响，可在 helper unit test模拟 Git output。

---

# 257. Frontend Build Identity Injection

推荐 Vite define / generated module。

不得手动维护常量。

---

# 258. Backend Build Identity Injection

推荐 build-generated resource：

```text
META-INF/qsp-build-info.json
```

或 Actuator BuildProperties扩展。

---

# 259. Build Metadata Missing

运行时显示：

```text
UNKNOWN
```

而不是启动失败，除非 production policy后续要求。

---

# 260. No Fake Git SHA

禁止：

```text
0000000
```

冒充真实 revision。

---

# 261. Local Dirty Build

允许开发运行，但必须可见：

```text
DIRTY
```

---

# 262. Release Build

后续 M13正式要求：

```text
CLEAN
```

M0只铺路。

---

# 263. Frontend Dist Integrity Script

建议命令：

```text
npm run verify:dist
```

---

# 264. `verify:dist`

至少验证：

```text
dist exists
index exists
manifest exists
hashed assets
build info exists
no public source maps
no service worker
```

---

# 265. Frontend Package Scripts

建议至少：

```json
"dev"
"build"
"preview"
"lint"
"typecheck"
"test"
"test:e2e"
"verify:dist"
```

---

# 266. Backend Maven Profiles

M0保持少量。

不建立：

```text
dozens of environment profiles
```

---

# 267. External Repositories

Dependency只使用批准公共仓库。

不要临时加入个人 Maven repo。

---

# 268. Maven Reproducibility

避免：

```text
SNAPSHOT dependencies
```

作为核心 baseline。

---

# 269. Frontend Dependency Versions

锁定在 package-lock中。

package.json可以使用合理 semver range，但 CI实际依赖 lock。

---

# 270. Major Version Drift

CI可检查：

```text
Vite major = 8
Node major = 24
```

---

# 271. Java Runtime Drift

Maven Enforcer可检查：

```text
25
```

---

# 272. Docker Version Drift

Compose image tag固定。

---

# 273. Root `.editorconfig`

允许并推荐：

```text
UTF-8
LF
final newline
basic indentation
```

如果创建：

应适配 Java/TS/YAML。

---

# 274. No IDE-Specific Project Files

不提交：

```text
.idea workspace
.vscode personal settings
```

除非共享设置正式需要。

---

# 275. VSCode Recommendations

可选：

```text
extensions.json
```

但 M0非必要。

---

# 276. License File

用户未指定开源许可证时：

不要自作主张添加 MIT/Apache License。

---

# 277. Copyright

同理。

---

# 278. Repository Name In Artifacts

应用名：

```text
qsp
```

backend Spring application name可：

```text
qsp
```

---

# 279. Frontend Title

可：

```text
QSP — Quant Strategy Platform
```

---

# 280. Chinese Name

README可注明：

```text
量化策略平台
```

---

# 281. Default Locale

M0不强制 i18n。

---

# 282. File Encoding

统一：

```text
UTF-8
```

---

# 283. Line Endings

默认：

```text
LF
```

---

# 284. Shell Scripts

必须：

```text
set -euo pipefail
```

或等效 fail-fast策略。

---

# 285. Shell Portability

目标：

```text
bash on Linux/macOS/CI
```

Windows用户通过 WSL/Git Bash 或直接运行 underlying commands。

不需要复杂跨平台 shell abstraction。

---

# 286. No Makefile Requirement

可以有，但不强制。

---

# 287. No Task Runner Dependency

不引入：

```text
Just
Taskfile
Nx
```

只为包一层命令。

---

# 288. Docker Compose Wrapper

脚本可以帮助，但 underlying command必须透明。

---

# 289. Startup Smoke

Backend smoke可：

```text
start
wait health
curl /actuator/health
stop
```

但不得引入后台 orphan process。

---

# 290. Frontend Preview Smoke

可：

```text
npm run build
npm run preview
Playwright smoke
```

---

# 291. No Port Leak

测试脚本结束必须清理自己启动的 process。

---

# 292. Testcontainers Cleanup

依赖框架 cleanup。

---

# 293. Docker Compose Cleanup

CI结束：

```text
down
```

但不随意删除 developer volume。

---

# 294. CI Timeout

设置合理 job timeout，防卡死。

但不能通过过短 timeout制造 flaky。

---

# 295. Dependency Download Failure

归类：

```text
ENVIRONMENT_FAILURE
```

---

# 296. Version Fetch

M0不依赖实时网络在运行时检查版本。

---

# 297. Build Offline

首次依赖已缓存后可评估 offline build，但 M0不硬要求。

---

# 298. Dependency Manifest

Backend W06可保存：

```text
dependency tree
```

为 CI artifact。

不一定提交到 source。

---

# 299. Frontend Bundle Report

同样可作为 CI artifact。

---

# 300. Artifacts Are Not Source

---

# 301. CI Artifact Retention

M0不强制天数。

M13再治理。

---

# 302. Build Number

CI build number可以记录为 observation metadata。

不是 source identity。

---

# 303. Git Tag

M0不依赖 tag作为 version authority。

---

# 304. Application Version

初始可以：

```text
0.1.0-SNAPSHOT
```

或：

```text
0.0.1-SNAPSHOT
```

但正式 Release版本策略留 M13。

必须前后一致。

---

# 305. Snapshot Version

不是 production release。

---

# 306. Backend Artifact

M0可以生成：

```text
jar
```

但不需 Docker image。

---

# 307. Backend Dockerfile

M0 可暂不创建。

如果创建：

必须固定 base image digest/tag策略方向，且不涉及 production deployment。

---

# 308. Frontend Dockerfile

同理。

---

# 309. Avoid Premature Containerization

Local dev可：

```text
backend/frontend host process
Postgres/Redis containers
```

---

# 310. Production Image

M13 release/deployment阶段正式完成。

---

# 311. Build Identity for Docker

M0若无 app image：

无需 image digest。

---

# 312. Spring Modulith Baseline

M0依赖可解析即可。

M1才做 module verification。

---

# 313. Spring AI

不在 M0。

---

# 314. Redis Client

如果只为未来使用而没有任何 smoke价值，可以只在 pom里准备或推迟 M1。

不要制造无用 connection logic。

---

# 315. jOOQ Plugin

如果没有 schema，复杂 generation可推迟 M1。

但依赖/方向不得改变。

---

# 316. Flyway Version Compatibility

必须确保：

```text
PostgreSQL 18
```

支持。

如果 Flyway需要特定 database module，正确配置。

---

# 317. Testcontainers Image

测试最好也固定：

```text
postgres:18.x
redis:8.x
```

与 local baseline一致或明确兼容。

---

# 318. Latest Tag Ban

代码/Compose/Testcontainers都避免：

```text
postgres:latest
redis:latest
```

---

# 319. Backend Health Test

可验证：

```text
status UP
```

但文档标明：

```text
Application Health only
```

---

# 320. No `/ready` Misnomer

M0不要命名：

```text
/live-ready
```

---

# 321. Frontend Connectivity Badge

如有：

```text
Backend Reachable / Unreachable
```

不要：

```text
System Ready
```

---

# 322. Local Error Message

不得输出 DB password。

---

# 323. JDBC URL Logging

如果含密码参数：

不得 log完整。

---

# 324. Redis URL Logging

同理。

---

# 325. Secret Scan Fixtures

不要把文档中的 placeholder误当真实 secret。

---

# 326. GitHub Actions Pinning

如果使用第三方 action：

优先 pin：

```text
major/version
```

完整 commit SHA pinning可在 M13 supply-chain强化。

---

# 327. CI Node Setup

必须指定：

```text
24
```

---

# 328. CI Java Setup

必须指定：

```text
25
```

---

# 329. CI Docker

确保 Testcontainers可访问 Docker。

---

# 330. Frontend E2E Server

Playwright配置可以自动启动：

```text
npm run preview
```

---

# 331. E2E Backend Dependency

M0 smoke可不依赖 backend业务。

若测试 connectivity，可脚本启动 backend。

---

# 332. E2E Must Not Require External Internet

---

# 333. M0 Regression Suite

最低：

```text
backend verify
frontend lint
frontend typecheck
frontend unit
frontend build
frontend dist integrity
Testcontainers PostgreSQL
Docker Compose config
```

---

# 334. M0 Optional E2E

推荐：

```text
Playwright bootstrap smoke
```

---

# 335. M0 Evidence

开发证据：

```text
verification summary
tool versions
build identity output
compose version output
```

不等于 Release Evidence Pack。

---

# 336. M0 Known Limitations

正常允许：

```text
no domain schema
no business module boundaries enforced beyond baseline
no production deployment image
no full SBOM gate
no vulnerability gate
no browser matrix gate
no production auth
```

这些应明确 Deferred。

---

# 337. M0 Must Not Defer

以下不能 Deferred：

```text
repo naming
Java 25
Node 24
Spring Boot 4.1.1
Spring Modulith 2.1.1
PostgreSQL 18.x
Redis 8.x
backend build
frontend build
lockfile
verification scripts
no secret
no live
```

---

# 338. M0 Work Queue Initial Content

建议：

```text
| Batch | Work Unit | Priority | Risk | Dependencies | State |
| M0-W01-B01 | Repository Skeleton | P0 | R1 | none | READY |
| M0-W02-B01 | Backend Build Baseline | P0 | R2 | W01 | BACKLOG |
| M0-W03-B01 | Frontend Build Baseline | P0 | R2 | W01 | BACKLOG |
| M0-W04-B01 | PostgreSQL / Redis Compose | P0 | R2 | W02 | BACKLOG |
| M0-W05-B01 | Verification / CI | P0 | R2 | W02,W03,W04 | BACKLOG |
| M0-W06-B01 | Build Identity / Dist Integrity | P0 | R2 | W02,W03,W05 | BACKLOG |
| M0-EXIT-B01 | M0 Exit Review | P0 | R2 | all M0 | BACKLOG |
```

---

# 339. M0 Parallel Group

允许：

```text
Group A:
M0-W02-B01

Group B:
M0-W03-B01
```

共享 root tracking文件更新需要协调。

---

# 340. No Parallel W05/W06 Before Baselines

---

# 341. W01 Codex Task Packet

可直接交给 Codex：

```text
Batch:
M0-W01-B01

Goal:
Create the QSP monorepo skeleton and implementation tracking files.

Relevant Specs:
QSP-00, QSP-15A, QSP-15B, QSP-15C

Scope:
- qsp root directories
- README.md
- AGENTS.md
- PROJECT_STATUS.md
- docs/implementation/*
- .gitignore
- optional .editorconfig

Non-Goals:
- no backend business code
- no frontend business page
- no DB schema
- no Docker services yet

Forbidden:
- do not rename unm/unx
- do not use com.ai.qsp
- do not add real credentials
- do not claim production readiness
- do not delete existing user files

Verification:
- inspect tree
- inspect git status
- verify ignored generated/secret files
- verify package names are not introduced incorrectly

Completion:
- repository skeleton exists
- tracking docs exist
- README/AGENTS are truthful
- PROJECT_STATUS points to M0-W01
```

---

# 342. W02 Codex Task Packet

```text
Batch:
M0-W02-B01

Goal:
Create the Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1 backend build baseline in unx.

Scope:
- Maven wrapper
- pom.xml
- com.qsp.QspApplication
- minimal application config
- Actuator health/info
- JUnit baseline
- Testcontainers dependencies
- Flyway/jOOQ dependencies/config baseline

Non-Goals:
- no business module implementation
- no domain schema
- no Binance
- no AI
- no Live execution

Forbidden:
- no Java downgrade
- no Spring downgrade
- no H2
- no com.ai.qsp
- no real secret
- no broad actuator exposure

Verification:
- ./mvnw -version
- ./mvnw test
- ./mvnw verify
- application startup smoke
```

---

# 343. W03 Codex Task Packet

```text
Batch:
M0-W03-B01

Goal:
Create the Vue 3 / TypeScript / Vite 8 / Node 24 frontend build baseline in unm.

Scope:
- package.json
- package-lock.json
- Vue app
- Router
- Pinia
- Element Plus integration baseline
- ECharts dependency without eager import
- ESLint
- Prettier
- Vitest
- Playwright smoke
- safe env example
- no service worker
- no public source maps

Non-Goals:
- no business workspaces
- no fake trading data
- no production command UI

Forbidden:
- no legacy Vue
- no node_modules commit
- no secret in VITE env
- no full ECharts eager import
- no Service Worker
- no generic POST retry

Verification:
- node --version
- npm ci
- npm run lint
- npm run typecheck
- npm run test
- npm run build
```

---

# 344. W04 Codex Task Packet

```text
Batch:
M0-W04-B01

Goal:
Provide explicit PostgreSQL 18.x and Redis 8.x local Compose infrastructure and independent Testcontainers smoke coverage.

Scope:
- docker/compose.yml
- docker/README.md
- PostgreSQL healthcheck
- Redis healthcheck
- local env wiring
- PostgreSQL Testcontainers smoke
- Redis Testcontainers smoke if client initialized

Forbidden:
- no latest tags
- no Kafka
- no pgAdmin/RedisInsight by default
- no production credential
- no test dependence on manually started Compose

Verification:
- docker compose config
- docker compose up -d
- docker compose ps
- Testcontainers tests
- docker compose down
```

---

# 345. W05 Codex Task Packet

```text
Batch:
M0-W05-B01

Goal:
Create stable backend/frontend/full verification commands and CI baseline.

Scope:
- scripts/verify-backend.sh
- scripts/verify-frontend.sh
- scripts/verify-all.sh
- toolchain checks
- CI workflow
- README verification section

Forbidden:
- no automatic test retry
- no tool auto-install
- no production credential
- no ignored failure
- no replacing npm ci with npm install

Verification:
- run each script
- induce one controlled failure and verify non-zero behavior if practical
- run CI-equivalent commands locally where possible
```

---

# 346. W06 Codex Task Packet

```text
Batch:
M0-W06-B01

Goal:
Create minimal build identity, dependency-resolution evidence and frontend dist integrity baseline.

Scope:
- backend build info
- frontend build info
- source revision
- dirty state
- lock hash
- deterministic identity hash policy
- Vite manifest
- dist integrity
- no public sourcemaps
- no service worker
- runtime safe build info

Non-Goals:
- no full SBOM gate
- no vulnerability approval
- no release approval
- no deployment

Verification:
- build twice with same inputs
- validate identity behavior
- verify dirty state
- npm run build
- npm run verify:dist
- inspect generated build info
```

---

# 347. Exit Codex Task Packet

```text
Batch:
M0-EXIT-B01

Goal:
Verify M0 without adding business functionality.

Required:
- full backend verify
- full frontend verify
- Compose version/config check
- Testcontainers check
- build identity check
- dist integrity
- secret/live safety check
- implementation tracking review

Forbidden:
- no new feature
- no dependency upgrade unless required to fix baseline
- no ACCEPTED self-declaration

Output:
M0 Completion Report
State must be READY_FOR_REVIEW or BLOCKED/REWORK_REQUIRED
```

---

# 348. M0 Review Focus

Human reviewer重点：

```text
Does clean checkout work?
Are versions exactly correct?
Are wrappers/lockfiles committed?
Are PostgreSQL/Redis versions explicit?
Does CI actually run?
Do tests rely on Testcontainers?
Are there secrets?
Did M0 accidentally create business authority?
Is BuildIdentity honest?
Is frontend dist safe?
```

---

# 349. M0 Rejection Conditions

任一即不能进入 M1：

```text
Java not 25
Node not 24
Spring Boot not 4.1.1
Spring Modulith not 2.1.1
PostgreSQL not 18.x
Redis not 8.x
backend verify fails
frontend build/typecheck fails
no lockfile
H2 used as SQL proof
real secrets committed
Live trading enabled
business code prematurely implemented with unclear authority
CI silently retries failing tests
frontend public source maps
Service Worker enabled
build identity fabricated
```

---

# 350. M0 Deferred To M1

正常应推迟：

```text
formal Spring Modulith module declarations
module dependency tests
QspClock implementation
BigDecimal domain policy
canonical API error DTO
Flyway business schema
jOOQ business generation
Idempotency persistence
```

这些属于：

```text
M1
```

除非建立 minimal baseline不引入业务语义。

---

# 351. No Overbuilding M0

M0 不追求：

```text
perfect production CI
complete security scanning
complete deployment image
complete monitoring
complete browser matrix
```

因为这些后续有正式 Milestone。

M0只保证：

```text
the foundation is real
repeatable
safe enough to build on
```

---

# 352. Codex Completion Report — W01

必须至少：

```text
Batch: M0-W01-B01
Status:
Files Created:
Files Modified:
Tracking Files:
Gitignore:
Secrets Found:
Verification:
Deferred:
Blockers:
Ready For Review:
```

---

# 353. Codex Completion Report — W02

至少：

```text
Java:
Maven:
Spring Boot:
Spring Modulith:
Main Class:
Dependencies:
Actuator:
Flyway:
jOOQ:
Tests:
Verification:
Known Limitations:
```

---

# 354. Codex Completion Report — W03

至少：

```text
Node:
npm:
Vue:
Vite:
TypeScript:
Pinia:
Router:
Element Plus:
ECharts:
Vitest:
Playwright:
Lockfile:
Source Maps:
Service Worker:
Verification:
```

---

# 355. Codex Completion Report — W04

至少：

```text
PostgreSQL Image:
Redis Image:
Compose Health:
Testcontainers PostgreSQL:
Testcontainers Redis:
Ports:
Local Credentials:
Verification:
```

---

# 356. Codex Completion Report — W05

至少：

```text
Backend Verify Script:
Frontend Verify Script:
Full Verify Script:
Toolchain Check:
CI Provider:
CI Jobs:
Test Retry:
Verification:
```

---

# 357. Codex Completion Report — W06

至少：

```text
BackendBuildIdentity:
FrontendBuildIdentity:
Source Revision:
Dirty State:
Lock Hash:
Dependency Evidence:
Vite Manifest:
Dist Integrity:
Source Maps:
Service Worker:
Secret Scan:
Verification:
```

---

# 358. M0 Completion Report — Required

最终：

```text
Milestone: M0
State: READY_FOR_REVIEW | BLOCKED | REWORK_REQUIRED
Source Revision:

Repository:
- structure:
- AGENTS:
- PROJECT_STATUS:
- implementation tracking:

Backend:
- Java:
- Spring Boot:
- Spring Modulith:
- build:
- tests:
- health:

Frontend:
- Node:
- Vue:
- Vite:
- lockfile:
- lint:
- typecheck:
- tests:
- build:
- Playwright:

Infrastructure:
- PostgreSQL:
- Redis:
- Compose:
- Testcontainers:

Build Identity:
- backend:
- frontend:
- source:
- dirty:
- dependency/lock:
- dist:

Security:
- secrets:
- source maps:
- service worker:
- remote runtime JS:
- Live default:

Verification:
- commands:
- results:

QSP-15C Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- ...

Deferred To M1:
- ...

Blockers:
- ...

Recommended Next:
- M1-W01-B01

Ready For Review:
- YES / NO
```

---

# 359. Required Documentation Generated By M0

实际实施后至少：

```text
README.md
AGENTS.md
PROJECT_STATUS.md
docker/README.md

docs/implementation/MILESTONE-PLAN.md
docs/implementation/WORK-QUEUE.md
docs/implementation/WORK-UNIT-LOG.md
docs/implementation/RISK-REGISTER.md
docs/implementation/KNOWN-DEVIATIONS.md
```

此外 Build/Frontend docs 可等 M1/M14正式展开。

---

# 360. Acceptance Criteria

M0 必须全部满足：

1. repository name remains `qsp`。
2. frontend remains `unm`。
3. backend remains `unx`。
4. Java root package is `com.qsp`。
5. main class is `com.qsp.QspApplication`。
6. `com.ai.qsp` 不存在。
7. Java 25 verified。
8. Spring Boot 4.1.1 verified。
9. Spring Modulith 2.1.1 verified。
10. Maven Wrapper committed。
11. backend `./mvnw test`通过。
12. backend `./mvnw verify`通过。
13. backend health smoke通过。
14. no H2 sole proof。
15. Flyway baseline存在。
16. jOOQ direction/config baseline明确。
17. PostgreSQL source-of-truth方向写入开发约束。
18. Redis rebuildable方向写入开发约束。
19. Node.js 24 verified。
20. Vue 3 verified。
21. Vite 8 verified。
22. TypeScript strict baseline建立。
23. Pinia integrated。
24. Vue Router integrated。
25. Element Plus baseline integrated。
26. ECharts dependency available但不无意义 eager-load。
27. Vitest baseline通过。
28. Playwright smoke可运行或明确环境阻塞。
29. ESLint通过。
30. Prettier配置存在。
31. package-lock committed。
32. formal frontend install uses `npm ci`。
33. no node_modules committed。
34. no business fake data authority。
35. no generic POST retry。
36. no Service Worker。
37. no public production source maps。
38. no remote runtime JS dependency。
39. PostgreSQL image is explicit 18.x。
40. Redis image is explicit 8.x。
41. no `latest` tag。
42. PostgreSQL healthcheck完成。
43. Redis healthcheck完成。
44. Compose docs完成。
45. Testcontainers PostgreSQL independent of Compose。
46. Testcontainers Redis smoke完成或明确 deferred due no client initialization。
47. local credentials only。
48. no production credentials。
49. `.env` ignored。
50. safe `.env.example` only。
51. README exists。
52. README truthful。
53. README has build/start/verify instructions。
54. README says Live disabled by default。
55. AGENTS exists。
56. AGENTS includes no secret/no H2/no Redis authority/no frontend authority constraints。
57. PROJECT_STATUS exists。
58. implementation tracking directory exists。
59. WORK-QUEUE lists all M0 batches。
60. no future completion falsely prefilled。
61. `verify-backend.sh` works。
62. `verify-frontend.sh` works。
63. `verify-all.sh` works。
64. scripts fail non-zero on failure。
65. scripts do not automatically retry tests。
66. scripts do not auto-install toolchains。
67. CI Java 25。
68. CI Node 24。
69. CI backend quality job。
70. CI frontend quality job。
71. CI does not need production secret。
72. backend build identity baseline exists。
73. frontend build identity baseline exists。
74. source revision is real or `UNKNOWN`。
75. dirty state is real or `UNKNOWN`。
76. build identity hash policy documented。
77. volatile builtAt semantics documented。
78. package lock hash captured。
79. Maven dependency resolution evidence generated。
80. Vite manifest generated。
81. static asset filenames content-hashed。
82. dist integrity command exists。
83. dist integrity verifies manifest refs。
84. dist integrity verifies no public `.map`。
85. dist integrity verifies no Service Worker。
86. dist integrity checks obvious dev/test leakage。
87. runtime safe build identity exposure exists。
88. no secret exposed by build info。
89. no business tables created。
90. no Strategy business code。
91. no Market gateway business code。
92. no Trading business code。
93. no AI business code。
94. no Live execution code。
95. `LIVE_TRADING_ENABLED` is absent or false; never true。
96. Actuator does not expose dangerous endpoints broadly。
97. health is not mislabeled Live readiness。
98. frontend backend-reachable state is not mislabeled system readiness。
99. no premature microservices tooling。
100. no Kafka。
101. no Kubernetes。
102. no Python service。
103. no generic workflow engine。
104. no unnecessary admin UI containers。
105. no schema reset workflow。
106. Git destructive cleanup is not part of bootstrap。
107. existing user changes are preserved。
108. build outputs ignored。
109. secret/private files ignored。
110. lockfiles not ignored。
111. docs not ignored。
112. UTF-8 baseline。
113. line-ending baseline明确。
114. optional `.editorconfig` reasonable if created。
115. no unapproved license added。
116. no hidden developer-only configuration required。
117. clean checkout instructions sufficient。
118. full M0 verification actually executed。
119. unexecuted checks explicitly marked `NOT RUN`。
120. M0 completion report produced。
121. Codex state is `READY_FOR_REVIEW`, not self-declared `ACCEPTED`。
122. no unresolved QSP-15C Q0 requirement hidden。
123. Known Limitations explicit。
124. Deferred To M1 explicit。
125. Blockers explicit。
126. recommended next batch points to M1 only after M0 ready。

---

# 361. Final Constraint

M0 必须始终保持：

```text
Repository
→ Toolchain
→ Build
→ Tests
→ Infrastructure
→ Build Identity
→ Verification
```

而不是：

```text
Repository
→ Business Features
```

Backend M0 必须是：

```text
Java 25
+ Spring Boot 4.1.1
+ Spring Modulith 2.1.1
+ PostgreSQL/Testcontainers direction
+ reproducible build
```

而不是：

```text
premature Strategy / Trading code
```

Frontend M0 必须是：

```text
Vue 3
+ TypeScript
+ Vite 8
+ Node 24
+ lockfile
+ lint/typecheck/test/build
```

而不是：

```text
fake Operator Console with invented business state
```

Infrastructure M0 必须：

```text
PostgreSQL 18.x
Redis 8.x
explicit versions
local-safe configuration
```

并始终：

```text
PostgreSQL = future authoritative persistence
Redis = rebuildable infrastructure
```

Build Identity 必须：

```text
real source revision
or explicit UNKNOWN
```

绝不：

```text
fabricated SHA
```

Frontend dist 必须：

```text
content-hashed assets
machine-readable manifest
no public source maps
no Service Worker
no remote runtime code
```

Verification 必须：

```text
actual command executed
→ actual result reported
```

绝不：

```text
not run
→ PASS
```

M0 最终只允许输出：

```text
READY_FOR_REVIEW
```

而：

```text
ACCEPTED
```

仍由外部 review 决定。

必须始终成立：

```text
M0
= a boring, deterministic, secret-safe, reproducible engineering foundation

M0
≠ a partially implemented trading platform

QSP-15C
= the first executable Codex milestone specification that turns QSP planning into a real repository/build baseline
```

只有当一个新的开发者或 Codex 在没有隐藏 IDE 状态、没有真实 Secret、没有手工本地数据库依赖的情况下，可以从：

```text
clone
→ verify toolchains
→ start PostgreSQL / Redis
→ build backend
→ test backend
→ build frontend
→ test frontend
→ inspect build identity
→ run full verification
```

稳定走通，M0 才真正达到了进入 M1 的资格。
