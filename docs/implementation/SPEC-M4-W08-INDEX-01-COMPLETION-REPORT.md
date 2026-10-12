# SPEC-M4-W08-INDEX-01 Completion Report — Issue #59

**State:** COMPLETED_READY_FOR_REVIEW after local documentation verification; exact PR HEAD CI and independent Human Review remain separate gates. QSP-INDEX v1.4 is a candidate. QSP-INDEX v1.3 remains current through PR review, explicit Human merge authorization, manual merge, fresh exact-main backend/frontend CI and Human Post-Merge ACCEPTED.

## Authority and entry evidence

- [Issue #59 Task Packet](https://github.com/ddqqbb/qsp/issues/59) authorizes this eight-file navigation-only Batch and branch `spec-m4-w08-index-01-issue-59`.
- [Issue #57 Human Post-Merge ACCEPTED](https://github.com/ddqqbb/qsp/issues/57#issuecomment-6132337554) records CLOSED/COMPLETED; [PR #58](https://github.com/ddqqbb/qsp/pull/58) is MERGED/CLOSED and its [Post-Merge ACCEPTED record](https://github.com/ddqqbb/qsp/pull/58#issuecomment-6132334140) follows independent [Re-Review PASS](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495738398). Earlier R1 HOLD, R2 REWORK_REQUIRED, reviewed HEADs and PR CI #202/#204 remain historical records.
- Independently fetched remote `main` and PR #58 actual merge SHA: `c29959c0a1651ec658a7d2b87c61cffc1f229f54`. [Main push CI #207 / run 38305907759](https://github.com/ddqqbb/qsp/actions/runs/38305907759) has that exact SHA, completed/success, with backend-quality and frontend-quality each SUCCESS. This proves the **entry baseline**, not this PR.
- Primary checkout was clean on its pre-existing W07 branch and left intact. A separate clean worktree was created from exact `c29959c0a1651ec658a7d2b87c61cffc1f229f54` for the Issue #59 branch. M4-W07 = ACCEPTED, M4 = IN_PROGRESS, W08-B01/B02 = NOT_STARTED.

## Controlled selection and precedence

| Logical ID | Current accepted INDEX v1.3 during this PR | INDEX v1.4 only after complete Issue #59 gate |
|---|---|---|
| QSP-05B | v1.1 | v1.1 |
| QSP-05D | v1.1 | v1.1 |
| QSP-05F | v1.2 | v1.3 (Issue #57 accepted) |
| QSP-15G | v1.3 | v1.4 (Issue #57 accepted) |
| Remaining 94 formal IDs | v1.0 | v1.0 |
| QSP-INDEX | v1.3 | v1.4 |

The new INDEX selects accepted existing contract versions; it adds no economic choice. QSP-05F v1.3 and QSP-15G v1.4 have historical candidate headers containing `NOT CANONICAL`. Their Issue #57 acceptance and this later INDEX gate supply the time-dependent navigation precedence; those file headers are not edited. INDEX v1.3, 05F v1.2 and 15G v1.3 stay immutable. No second exit policy, fee issuer or production permission is created.

## Inventory and active-pointer audit

Actual branch file-tree scan of `docs/QSP-*.md`: **112 physical files**, of which 111 existed at the verified parent; **98 distinct formal IDs + one INDEX ID = 99 logical IDs**. Group counts: 00/01/02 each 1; 03=5, 04=5, 05=6, 06=4, 07=2, 08=3, 09=2, 10=6, 11=5, 12=16, 13=5, 14=17, 15=19, INDEX=1. No pre-existing QSP document is changed or deleted.

Operationally active INDEX v1.4 references audited and updated: title/metadata, §3 selection/gate, §5 authority, §7 and §7.1 counts, §9–§22 inventory, §27 minimal context, §35 M4 and §36 M5 source paths, §61 repository layout, §62 current-versus-candidate precedence, §63 future revision, §85 INDEX revision policy, and §91 first-command historical template. AGENTS.md initial Source-of-Truth pointer and conditional authority were updated. An exact-path scan permits only the explicitly labeled pre-gate current INDEX v1.3 pointer in §61; no active exact path points to 05F v1.2 or 15G v1.3. INDEX v1.3 itself still carries its own as-of PR #45 candidate text; it is preserved, not edited. Prior Issue #36/#38/#44/#57 versions, PRs, review outcomes, CI and financial rules appear only as historical or conditional pre-gate statements in this candidate. The five tracking files gain one current top entry each; older \"Latest\"/\"Current\" paragraphs remain dated history.

## Exact eight-path file inventory

1. ADD `docs/QSP-INDEX-开发文档索引与Codex实施导航-v1.4.md`
2. MODIFY `AGENTS.md` — initial Source-of-Truth/navigation section only
3. ADD `docs/implementation/SPEC-M4-W08-INDEX-01-COMPLETION-REPORT.md`
4. MODIFY `PROJECT_STATUS.md` — new current entry
5. MODIFY `docs/implementation/MILESTONE-PLAN.md` — new current entry
6. MODIFY `docs/implementation/WORK-QUEUE.md` — new current entry
7. MODIFY `docs/implementation/WORK-UNIT-LOG.md` — new current entry
8. MODIFY `docs/implementation/RISK-REGISTER.md` — new current entry

## Verification

- Exact eight-path allowlist PASS. All 111 pre-existing QSP files byte-identical to parent; AGENTS.md content after §1 byte-identical; five tracking historical tails byte-identical. `git diff --check` PASS.
- INDEX exact-path scan found 100 distinct referenced QSP paths, all existing. Old 05F v1.2 / 15G v1.3 exact paths have no active references in candidate INDEX. The one INDEX v1.3 exact path in §61 is explicitly labeled current until §3 gate. File tree count: 112 physical, 98 formal IDs + one INDEX ID.
- `scripts/check-project-tracking.sh --root .`: **TRACKING PASS (T01–T12)**.
- `scripts/test-project-tracking.sh`: restricted child-process run failed under sandbox (`ENVIRONMENT_FAILURE`); one approved current-user rerun **PASS 21/21**. The initial restricted result remains recorded.
- `scripts/verify-frontend.sh`: **PASS**, including npm clean install, lint, Prettier, TypeScript, Vitest 2/2, Node test 1/1, Vite build and dist integrity.
- `scripts/check-toolchain.sh`: Docker socket unavailable in both restricted and one approved current-user preflight (`ENVIRONMENT_FAILURE`); backend Maven **NOT RUN** locally. No repeated sandbox Maven attempt or weakened check. Actual new PR HEAD backend/frontend CI is required separately; main CI #207 is entry evidence only.
- Exact commit HEAD, PR number and new PR CI result will be recorded in the PR handoff after push; they cannot be pre-recorded in this commit without creating a different HEAD.

## Preserved limitations and future gates

Accepted OPEN/fail-closed boundaries remain: absent production frozen prospective exit-fee/run/quote issuers; Market B03 complete known CLOSED history limit N=4096 with 4097th unavailable; arbitrary historical economics ledger unavailable; pre-V017 per-SELL `UNPROVEN_LEGACY` audit distinct from proven cumulative PnL; G2/base SELL fee and unsupported currency conversion; M3-PORTFOLIO-01 and M4-CAPACITY-01. No READY, business W08-B01/B02, W09, Live, order, Fill or capital authority is inferred.

The separate PR must receive independent Human Review on its exact HEAD, explicit Human merge authorization, manual merge, fresh exact-main backend/frontend SUCCESS and Human Post-Merge ACCEPTED before INDEX v1.4 is selected as Canonical. A future W08 business Batch requires its own Human-approved Task Packet.
