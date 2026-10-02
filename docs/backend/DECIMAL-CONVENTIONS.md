# Decimal conventions

- 金融及精度敏感值在 Java 使用 `BigDecimal`，持久化方向为 PostgreSQL `NUMERIC`；不以二进制浮点数承担金融权威。本批不定义 SQL 列。
- API Decimal 使用 JSON 字符串。JSON 数字不是 DecimalString 合同；避免 JavaScript IEEE-754 对大整数和高精度小数的精度损失。
- Spring 管理的 JSON mapper 对 `BigDecimal` 输出纯十进制字符串，并只从 JSON 字符串反序列化。输入语法为 `^-?(0|[1-9][0-9]*)(\.[0-9]+)?$`；拒绝科学计数法、逗号、小数点不完整、空白、NaN 和 Infinity。
- 非零值用 `toPlainString()`，保留实例的小数位，不舍入或截断。数值为零（包括 `-0.00`）输出 `"0"`。如字段未来需要零值 scale 语义，应由该 DTO/领域合同另行定义。
- 不设全局 `setScale` 或全局舍入模式；scale、精度与舍入点须由具体资产、交易所或领域边界定义。`BigDecimal.equals()` 对 scale 敏感；数值相等场合应明确采用 `compareTo()` 等政策。
- 将来引入 OpenAPI 时，DecimalString schema 应为 `type: string`，并附相同的十进制 pattern 与字段精度/scale 说明。当前仓库尚无 OpenAPI 生成工具。
- 当前模块注册于 Spring JSON mapper；若未来同一 mapper 被用于非 API 的 BigDecimal 文档，需要审查该用途的表示合同。
