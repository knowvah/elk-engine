<!-- SPDX-License-Identifier: EPL-2.0 -->

# ts-summary-oracle-identity: mission brief (issue #208)

## Objective

Since #139 the oracle sweep records which oracle it ran on, and `parity-report.ts` refuses a sweep from another one. The TS
sweep summary (`ts-layout-compare.ts --out`) records no oracle, so a summary made before an oracle patch is still accepted
beside a newer sweep of the same two commits, and the report then describes two oracles at once. This mission writes the
oracle's identity into the TS summary and makes the report require it to equal the sweep's.

Exit:

- `ts-layout-compare.ts --out` writes `oracle: { commit, patches }`, the identity its `main` has checked (D1).
- `parity-report.ts` exits 2 on a TS summary with no `oracle`, a malformed one, or one whose commit or ordered patch list
  differs from the sweep's, and names both sides and the remedy (D2).
- Only the two `parseTsSummary` fixtures the ruling allows are edited (D4); new tests pin the rest.
- The four CLI runs of T2 are journaled, and the docs describe the check (D6).
- Queue gates 1-7 are green and journaled; one squashed commit sits on the base; `plans/roadmap.md` has
  `## Revision <date> (ts-summary-oracle-identity)`; #208 has a hand-back comment.

**Not in this mission:** regenerating `docs/parity-report.md` (D5); the "Oracle seam patches" label (#209); the pin move
(#248); any change in `src/`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md) and
   [decision-journal.md](decision-journal.md). Run `gh issue view 208 --comments`: the comment of 2026-12-12 is the ruling
   behind D4.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/ts-summary-oracle-identity` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add ts-summary-oracle-identity mission brief"`. Journal the squash
   base: the driver's base if the prompt names one, otherwise that commit's parent (`8bb4bebe` at planning).
4. Journal that `~/git/knowvah/elk-oracle/oracle-build.json` and the default sweep's `summary.json` name the same oracle:
   `8bca22f4…` with patches 0001-0004 (both true at planning; the sweep is of 2026-12-09). If they differ, the evidence
   runs need a fresh sweep: `docs/architecture/parity-dashboard.md` § 7, step 2.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data format:** the TS summary, a local scratch file that is never committed, gains one field. Files from before this
  mission are refused by the report; the remedy is a rerun of about a minute.
- **API contracts, service dependencies, `src/`:** none. Its only reader outside tests is `parity-report.ts`.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ---- | ---- |
| `tools/corpus/sweep-oracle.ts` | Modify (export helpers) | T1 |
| `tools/corpus/ts-layout-classify.ts` | Modify (the field) | T1 |
| `tools/corpus/ts-layout-compare.ts` | Modify (write it) | T1 |
| `tools/corpus/parity-report-ts.ts` | Modify (require it) | T1 |
| `tools/corpus/parity-report.ts` | Modify (`buildReport` passes the sweep's) | T1 |
| `test/corpus/parity-report-ts.test.ts` | Modify (two fixtures, new cases) | T1 |
| `test/corpus/ts-layout-shards.test.ts`, `test/corpus/sweep-oracle.test.ts` | Modify (add cases) | T1 |
| `docs/conformance.md`, `docs/architecture/parity-dashboard.md` (repository root) | Modify | T2 |
| `tools/oracle/README.md`, `.agent-notes/sweep-cache-oracle-identity.md` (root) | Modify | T2 |
| `plans/ts-summary-oracle-identity/`, `plans/roadmap.md` (append) | Modify | T1-T3 |
| `.agent-notes/ts-summary-oracle-identity.md` (root), if novel | Create | T3 |

**Docs versus code.** `docs/architecture/parity-dashboard.md` § 6 says a TS summary "of another oracle or models commit is
rejected"; the code compares the ELK and models commits only, not the patch series. This mission makes the sentence true.

## Quality gates

**Per task:** `npm run typecheck`; `npx prettier --check <changed files>`; from the package,
`npx tsx tools/complexity/check.ts tools/corpus` (the default gate scans `src` only) and
`npx vitest run test/corpus/parity-report-ts.test.ts test/corpus/parity-report.test.ts test/corpus/ts-layout-shards.test.ts test/corpus/ts-layout-compare.test.ts test/corpus/sweep-oracle.test.ts test/corpus/sweep-oracle-callers.test.ts`.

**T3,** from the repository root, each journaled:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ docs/parity-report.md   # gate 7 and D5
```

**Baseline at planning:** `8bb4bebe`, 2026-12-18: `format:check`, `typecheck` and `complexity` exit 0. `coverage` first
failed on the time limit of `phase-sweep.test.ts` alone (#236, `mismatches=0`, load above 130 from another project), then
passed with `VITEST_MAX_WORKERS=4`: 54,020 passed, 82 skipped. The "planning" row of the journal has the detail.

**Long runs.** Start `coverage`, `docs:build` and `codeql` detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`) and poll at most 9 minutes at a time.
Check `uptime` first (stop 7).

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). Likeliest to fire: stop 7 (load) and stop 1 (a fixture beyond D4).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Record and require the oracle | T1 | — | [x] |
| [2](batch-2/overview.md) | CLI evidence and docs | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Gates, records, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator works inline with no subagent: the tasks are small and sequential. One
temporary commit per task; the orchestrator owns every commit, every `gh` call, `plans/` and `.agent-notes/`. **Time:** the
edits are minutes of work; the gates set the length. Coverage took 16 and 18 minutes in the two planning runs, both under load,
and the two TS sweeps take over a minute each, so expect about 35 to 60 minutes, more if the load forces a rerun.

## Landing

Subject: `fix(corpus): record the oracle in the ts sweep summary` (≤ 72 characters, lowercase). The body gives the why: the
summary was tied to its sweep by two commits only, so one made before an oracle patch passed beside a newer sweep; the
report now requires the same commit and patch list; the two `parseTsSummary` fixtures gained the field under the maintainer's
ruling of 2026-12-12. Footer `Refs: #208`, no attribution lines (queue rule). Tag `ts-summary-oracle-identity/pre-squash`,
run `git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-18)

- **Tasks:** 3 of 3 (T1, T2, T3). No stop condition fired; nothing is blocked.
- **Result:** the exit list above holds. The CLI evidence is in the journal rows "T2 evidence".
- **Decisions for review:** the field is optional in the type (D1), because the `executeSharded` fixtures name no oracle; the
  report refuses a summary without it. `docs/conformance.md` § 5 has a row of its own for the TS summary.
- **Departure from the brief:** the committed parity report is stale by 10 "no cases" Graphviz rows (five
  algorithms, one row each in two tables) as well as by its wall-clock cells (D5 expected the latter only). Not caused
  here; posted on #209.
- **Gates 1-7:** green, see the journal rows "T3 gate".
