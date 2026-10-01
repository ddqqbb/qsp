# QSP Risk Register

当前无 W03 阻塞。Java 25.0.4 与项目内 Maven Wrapper 已实测；
Node 24.21.0、npm 11.19.0 与前端构建已实测。其余服务留待对应批次验证。

| ID | 风险 / 未完成验证 | 影响批次 | 状态 | 处理 |
|---|---|---|---|---|
| ENV-01 | Java 25 设置及 Maven Wrapper 尚待建立 | M0-W02 | CLOSED：W02 已验证 | Java 25.0.4；Wrapper Maven 3.9.14 |
| ENV-02 | Node.js 24 设置尚待完成 | M0-W03 | CLOSED：W03 已验证 | 本次 shell 使用 fnm v24.21.0；npm 11.19.0，最终 npm ci 通过 |
| ENV-03 | PostgreSQL 18.x / Redis 8.x Compose 及 Docker 运行时未验证 | M0-W04 | OPEN / 非 W03 阻塞 | W04 创建明确版本配置并验证运行时 |
| ENV-04 | W02 默认启动关闭持久化自动配置；真实 PostgreSQL/Testcontainers/Flyway/jOOQ 集成未验证 | M0-W04 | OPEN / 非 W03 阻塞 | W04 建立 Compose 与真实数据库集成验证 |
| ENV-05 | npm ci 报告 ESLint 9 和两个传递依赖的弃用提示 | 后续依赖治理 | OPEN / 非 W03 阻塞 | 保持已验证的 peer 兼容基线；待依赖生态支持时按正式批次评估升级 |

Owner: 后续对应批次实施者；Human 审核。W03 未更改系统默认 Node，Playwright 浏览器仅临时下载到 `/tmp`。
