# API Foundation（M1-W06-B01）

QSP V1 的正式 REST 路径从 `/api/v1` 开始。当前批次只提供公共传输基础，不提供业务 Endpoint；测试中的 `/_test` 路径不会进入生产代码。HTTP DTO 与 domain 类型分离，Web adapter 不直接依赖 `internal`、domain 或 jOOQ。

## 请求上下文

- `X-Request-Id`：每个 HTTP 请求由服务端生成一个 UUID，响应必定返回。客户端传入的同名字段不作为权威 ID；因此缺失、格式错误、超长或有效客户端值均不会复用。`requestId` 只标识本次请求，不是 Actor 身份。
- `X-Correlation-Id`：若客户端提供规范小写 UUID，则沿用以串联因果链；否则生成新 UUID。响应必定返回。两种 ID 始终分别存储，不能作为认证、授权或资源修订号。
- `RequestContextFilter` 在调用链内写入 MDC 的 `requestId`、`correlationId`，并在 `finally` 移除，以防 Servlet 线程复用造成泄漏。异步及后台传播不属于本批次。不记录 `Authorization`、`Cookie`、凭据或 secret 等请求头。
- 请求完成时服务端以 INFO 记录生成的 `requestId`、`correlationId` 和响应状态；日志不含请求路径、请求体或请求头。事件在 MDC 清理前发出，测试捕获真实 Logback 事件并校验两个安全字段，随后确认 MDC 已清理。
- Actor/RBAC 由未来身份批次建立。HTTP `Idempotency-Key` 属于 M1-W07，既不等同于 requestId/correlationId，也未在本批次实现。

## 错误合同

`ApiExceptionHandler` 返回 QSP-12I 的 `ApiErrorResponse`：`timestamp`、`requestId`、`correlationId`、`status`、`errorCode`、`message`、`details`、`fieldErrors`、`retryable`、`documentationRef`。`errorCode` 为客户端判断依据；`message` 仅供人阅读。字段错误含 `field`、`code`、`message`、可空的 `rejectedValueSummary`，当前实现始终不回显拒绝值。

校验/畸形请求为 `400 VALIDATION_FAILED`，无效 Cursor 为 `400 INVALID_CURSOR`，资源不存在为 `404 RESOURCE_NOT_FOUND`，冲突为 `409 CONFLICT`，意外异常为 `500 INTERNAL_ERROR`。内部错误的响应只包含安全固定文案，不含堆栈、SQL、异常类名或 secret。`timestamp` 使用现有 `QspClock` 的 `Instant`，经 Spring 现有 JSON 映射输出 ISO-8601 UTC。`BigDecimal` 沿用已有 `DecimalString` 模块，未新增 JSON mapper 策略。

意外 5xx 的服务端 ERROR 事件显式包含 `requestId`、`correlationId`、异常类名与固定安全文案 `Internal server error`。不记录异常原始 message、堆栈或 cause；这些内容可能含 SQL、凭据或敏感拒绝值。测试用携带伪 secret/SQL 的异常同时验证日志和 HTTP 响应均未泄漏。

## Cursor 与 Revision

`CursorToken` 是 `v1.<Base64URL payload>.<SHA-256 checksum>` 格式。客户端应将整个 token 视为不透明字符串。解码时验证版本、字符、长度、UTF-8 及校验和；无效 token 抛出 `InvalidCursorException`。校验和检测意外/直接篡改，不提供身份认证。未来具体列表须定义类型化排序键、tie-breaker 与筛选绑定。`PageSize` 初始默认 50、上限 200，具体 Endpoint 可以选择更小的限制。本批没有 offset 分页合同。

`Revision` 用 Java `long` 表示，要求 `>= 0`；负值为请求校验错误。它不等同于数据库序列 ID、请求 ID、关联 ID 或幂等键。实际资源变更与 ETag 工作流留待相应业务批次。
