# QSP Work Queue

Operational next-work authority。Human 已接受 M0 与 M0-EXIT-B01，接受 revision 为 `61c58ba7b5e43cbe5a4340204e8be04477baf58c`。Human 已确认 M1-W01-B01、M1-W02-B01 通过审核、提交推送且远端 CI 绿色。M1-W03-B01 已完成本地验证，等待 Human 审核；下一批次为 M1-W04-B01，仅在本批审核后执行。
本表为 QSP-15C 第 6、338 节的执行投影，owner 为 Codex，reviewer 为 Human。

| Batch ID | Milestone | Work Unit / Goal | Priority | Risk | Dependencies | State |
|---|---|---|---|---|---|---|
| M0-W01-B01 | M0 | Repository Skeleton | P0 | R1 | none | DONE（Human 已通过） |
| M0-W02-B01 | M0 | Backend Build Baseline | P0 | R2 | M0-W01 | DONE（Human 已通过） |
| M0-W03-B01 | M0 | Frontend Build Baseline | P0 | R2 | M0-W01 | DONE（Human 已通过、提交并推送） |
| M0-W04-B01 | M0 | PostgreSQL / Redis Compose | P0 | R2 | M0-W02 | DONE（Human 已通过、提交并推送） |
| M0-W05-B01 | M0 | Verification / CI | P0 | R2 | M0-W02, M0-W03, M0-W04 | ACCEPTED（Human；远端 CI PASS） |
| M0-W06-B01 | M0 | Build Identity / Dist Integrity | P0 | R2 | M0-W02, M0-W03, M0-W05 | DONE（Human 已通过） |
| M0-EXIT-B01 | M0 | M0 Exit Review | P0 | R2 | M0-W01 至 M0-W06 | ACCEPTED（Human；`61c58ba7b5e43cbe5a4340204e8be04477baf58c`） |
| M1-W01-B01 | M1 | Module Skeleton | P0 | R2 | M0 ACCEPTED | ACCEPTED（Human；`ed5304354510c2f622f065cfeadf8f91d23782a5`；远端 CI PASS） |
| M1-W02-B01 | M1 | Spring Modulith Boundary Tests | P0 | R2 | M1-W01 ACCEPTED | ACCEPTED（Human；`25c36f93a4ffe0f05ac5b3599414e01aab487992`；远端 CI PASS） |
| M1-W03-B01 | M1 | QspClock | P0 | R2 | M1-W02 ACCEPTED | COMPLETED_READY_FOR_REVIEW（待 Human 审核） |
| M1-W04-B01 | M1 | Decimal / JSON Financial Representation Policy | P0 | R2 | M1-W03 Human Review | NEXT（未执行） |

W03 来源：QSP-01、QSP-12M、QSP-12K、QSP-15A、QSP-15B、QSP-15D；当前批次仅实施时间基础。
W04 按 QSP-15D 的独立批次执行，不在本批次展开。
队列 COMPLETED_READY_FOR_REVIEW 表示本地实施完成、尚待 Human 审核；ACCEPTED 仅由 Human 决定。
