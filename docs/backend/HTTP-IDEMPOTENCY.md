# HTTP Idempotency（M1-W07-B01）

未来 `/api/v1` mutation adapter 显式选择使用 `IdempotentCommandExecutor`。一个逻辑动作使用一个 `Idempotency-Key`；传输重试复用同一 key，新动作使用新 key。GET 不自动进入幂等流程。key 是 1–128 个 ASCII 字母、数字、点、下划线、波浪号或连字符，首字符必须为字母或数字；推荐随机 UUID。`requestId`/`correlationId` 不是 key。

adapter 必须提供服务端固定的 `operationId`，与 key 组成唯一作用域。数据库的 `idempotency_key` 列保存原 key 的 SHA-256 十六进制摘要，不存原始 header。`UNIQUE(operation_id, idempotency_key)` 是并发权威；Redis 与 JVM 锁都不是权威。M1 无 Actor/RBAC，不记录伪 Actor。

`RequestFingerprint.sha256` 接受 HTTP method、服务端 operationId、**已解析的类型化不可变 command**。记录字段、Map 键按名称排序，UTF-8 编码且带类型标记；BigDecimal 去掉无意义尾零后使用已有纯十进制语义。JSON 空白、属性顺序和 DecimalString 显示 scale 不改变同一类型化语义。字符串与数字不同。adapter 只传稳定 command 字段，不传 Authorization、Cookie、requestId、correlationId 或易变传输时间戳。request body 不入库；SecretMaterial 不得入库，允许按正式 endpoint 合同将 SecretRef 标识纳入指纹。

表 `http_idempotency_record` 由 V002 前向迁移建立，状态为 `IN_PROGRESS`、`COMPLETED`、`TERMINAL_RESPONSE`。后两者仅表示可重放的 HTTP 逻辑结果，不宣告经济或领域成功。`LOCAL_ATOMIC` 在单个 PostgreSQL 事务内占位、执行本地 handler、保存响应快照并提交。插入唯一键会等待竞争事务；竞争者在提交后读快照，在回滚后可重新占位。handler 抛出未预期异常时，业务修改与占位一起回滚，不缓存基础设施 5xx。

同 operation/key/hash 的终态请求返回原状态码、`application/json` 类型和原逻辑响应体，handler 不再执行；传输层仍产生新的 requestId。同 key、不同 hash 返回 `409 IDEMPOTENCY_KEY_REUSED`。已提交的 `IN_PROGRESS` 行不自动接管，即使过期：通用层无法单凭超时证明原副作用缺席，返回 `409 IDEMPOTENCY_RECOVERY_REQUIRED`。纯本地事务回滚后无行，同 key 可安全重试。executor 必须自行持有事务，拒绝嵌套在调用方已有事务中。终态保留期默认 7 天，可用 `qsp.http-idempotency.retention` 的 ISO-8601 Duration 配置，上限 30 天；已知到期 key 返回 `409 IDEMPOTENCY_KEY_EXPIRED`。M1 不调度清理，也不删除过期 `IN_PROGRESS`；后续保留/墓碑治理需单独设计。

`DOMAIN_RECOVERABLE` 与 `EXTERNAL_AMBIGUOUS` 目前只有执行类别契约，不能交给 `executeLocalAtomic` 执行。前者需所属领域按自身 identity/invariant 恢复；后者在可能已发送外部请求时由领域恢复，通用 HTTP 层绝不重执。M1 不实现二者的占位/恢复接口，也不把 HTTP 状态命名为 Exchange `UNKNOWN`。

`LogicalResponse` 只接受 JSON、200–499 中排除 401/403 的状态，以及最多 64 KiB 的 UTF-8 响应体；数据库另以 `octet_length` 约束相同上限。构造器拒绝明显的 secret、认证和传输 ID 字段。adapter 仍必须只构造经审查的安全小型逻辑响应，不能把原始异常、secret-bearing rejected value、二进制或流交给快照。稳定的领域/应用拒绝可作为 `TERMINAL_RESPONSE` 重放；预占位的输入/权限拒绝不占 key。原响应体不应含 requestId，传输 envelope 在提交后生成。原始 key 和请求体不得用于 metric label 或无必要日志。

HTTP Idempotency ≠ Domain Idempotency ≠ Exchange Idempotency ≠ Fill Idempotency ≠ Job Idempotency。HTTP key 不得直接作为 Exchange clientOrderId。该 executor 只允许纯数据库本地 mutation；网络调用不得放进事务。没有通用 POST 重试或业务端点。

## M1 观测基线

Micrometer Java meter 名称为 `qsp.http.idempotency.claim`、`qsp.http.idempotency.replay`、`qsp.http.idempotency.conflict`、`qsp.http.idempotency.in.progress`；按 Prometheus Counter 惯例暴露时分别对应 `qsp_http_idempotency_claim_total`、`qsp_http_idempotency_replay_total`、`qsp_http_idempotency_conflict_total`、`qsp_http_idempotency_in_progress_total`。Java 名称不带 `_total`，避免导出时重复后缀。当前没有接入 Prometheus exporter；测试验证实际 `SimpleMeterRegistry` 中的 Java 名称及计数。四个计数器不带标签，原始 key、请求/关联 ID、指纹、请求与响应体都不能成为标签。

- `claim`：新 LOCAL_ATOMIC 执行占位、完成并提交后加一；回滚不计。
- `replay`：返回已有终态逻辑响应且未再次执行 handler 后加一。
- `conflict`：同 operation/key 对应的请求指纹不同，加一。
- `in.progress`：重复请求读到已提交的 `IN_PROGRESS`，无论 execution class，加一；不会执行 handler。

三个现有生产数据库动作由固定名称 `api.idempotency.claim`、`api.idempotency.find`、`api.idempotency.complete` 计时，Micrometer `qsp.db.operation` 的唯一标签 `operationName` 仅从内部枚举生成。计时围绕实际 JDBC 调用；原始 SQL、bind 值、key、UUID 或请求特定值都不进入操作名。M1 不引入完整数据库观测平台、动态 SQL 指标或额外清理任务。
