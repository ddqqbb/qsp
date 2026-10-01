# QSP Risk Register

当前无 W02 阻塞。Java 25.0.4 与项目内 Maven Wrapper 已实测；
其余工具与服务留待对应批次验证，不构成降低正式基线的理由。

| ID | 风险 / 未完成验证 | 影响批次 | 状态 | 处理 |
|---|---|---|---|---|
| ENV-01 | Java 25 设置及 Maven Wrapper 尚待建立 | M0-W02 | CLOSED：W02 已验证 | Java 25.0.4；Wrapper Maven 3.9.14 |
| ENV-02 | Node.js 24 设置尚待完成 | M0-W03 | OPEN / 非 W01 阻塞 | W03 对齐并验证安装与锁文件可重复性 |
| ENV-03 | PostgreSQL 18.x / Redis 8.x Compose 及 Docker 运行时未验证 | M0-W04 | OPEN / 非 W01 阻塞 | W04 创建明确版本配置并验证运行时 |
| ENV-04 | W02 默认启动关闭持久化自动配置；真实 PostgreSQL/Testcontainers/Flyway/jOOQ 集成未验证 | M0-W04 | OPEN / 非 W02 阻塞 | W04 建立 Compose 与真实数据库集成验证 |

Owner: 后续对应批次实施者；Human 审核。W02 未安装全局 Maven，也未启动 PostgreSQL/Redis。
