# QSP Work Queue

Operational next-work authority。Human 已接受 M0 与 M0-EXIT-B01，接受 revision 为 `61c58ba7b5e43cbe5a4340204e8be04477baf58c`。M1-W01-B01 已实施并完成本地验证，等待 Human 审核；当前没有获准执行的后续批次。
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
| M1-W01-B01 | M1 | Module Skeleton | P0 | R2 | M0 ACCEPTED | READY_FOR_REVIEW（待 Human 审核） |

W01 来源：QSP-00、QSP-15A、QSP-15B、QSP-15C 第 10–28、341、352 节；
QSP-01/02 仅确认后端/前端命名与架构边界。
W03 来源：QSP-15C 第 56–86、343、354 节；QSP-00/02 与 QSP-14Q 相关基线。
后续批次按 QSP-15C 各自的 Relevant Specs 加载，不在本批次展开。
队列 READY_FOR_REVIEW 对应批次报告 COMPLETED_READY_FOR_REVIEW；DONE 仅由外部审核后使用。
