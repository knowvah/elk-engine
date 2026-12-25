<!-- SPDX-License-Identifier: EPL-2.0 -->

# ELK pin move 8bca22f4 → 6949e704: mission brief (issue #248)

## Objective

Move `tools/oracle/ELK_COMMIT` from `8bca22f4afa3371562d2f702d59929818f7f7b71` to
`6949e704e37c770ea3c08a9769451562286bf88b` by runbook `docs/architecture/elk-upgrade.md` sections 2-13, drop oracle patch
`0004`, and port the net Java diff (21 Java files, 2 `.melk`) with its 19 JUnit files. Rebuild the oracle, re-record every
stamped ref, regenerate the goldens, rerun every sweep and ported suite, and triage every diff against #248's table.

Paths here are relative to `packages/elk-engine/` unless they start with `docs/`, `docs-site/`, `plans/` or `.agent-notes/`;
the working directory is the repository root, so commands name `packages/elk-engine/...`. The runbook's own commands are
written for the package directory: run them there in a subshell, `(cd packages/elk-engine && ...)`, with the `ELK_*` variables
set to absolute paths first.

Exit:

- `oracle-build.json` names `6949e704e37c...`, patches 0001-0003 and JDK 21.0.1. Every recorder, regen script and sweep is
  rerun; every ref diff is stamp-only, content (traced to a row of #248's table) or tool-side.
- Every changed Java line and JUnit test of the net diff is ported; Java line references after each hunk are renumbered.
- #235 (M1, M5) and #209 each have a comment with the result; every assertion change is listed on #248 before it is made (D4).
- Queue gates 1-7 green and journaled; one squashed commit; roadmap revision and `.agent-notes/elk-pin-move-6949e704.md`.

**Not in this mission:** `b00ee8ad` or any commit after `6949e704` (D1); writes in `../elk` other than the one granted
`worktree remove` and `build.sh`'s metadata; new pins for #235's other mechanisms; #216, #257, #260.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md`. The queue rules in the system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md), the
   runbook in full, `gh issue view 248 --comments` (its table is the triage key; look for an answer to the assertion list), and
   the notes `.agent-notes/elk-pin-move-6949e704-planning.md` and `.agent-notes/elk-pin-move-8bca22f4.md`.
3. `git branch --show-current` prints `chore/issue-queue`. If the brief is uncommitted, commit it (`docs(plans): add
   elk-pin-move-6949e704 mission brief`). Journal the squash base: the driver's, else `207774701f00a8aea00f14d9e6ce19e8ac0ddb22`.
4. Resume at the first batch marked `[ ]`.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Save the "before" side; port the JUnit classes meanwhile | T1, T2 | — | [x] |
| [2](batch-2/overview.md) | Bump, drop 0004, rebuild the oracle, metadata | T3 | 1 | [x] |
| [3](batch-3/overview.md) | Re-record vectors and goldens; triage | T4, T5 | 2 | [x] |
| [4](batch-4/overview.md) | Port the Java diff | T6-T10 | T5 (T4 may still run) | [x] |
| [5](batch-5/overview.md) | Sweeps, suites, triage | T11 | T4, 4 | [x] |
| [6](batch-6/overview.md) | Close-out, gates, squash | T12 | 5 | [x] |

## Quality gates

After each task: its tests, `npm run typecheck`, `npm run format:check`. T12 runs queue gates 1-7 and the runbook § 12 checks:

```bash
npm run format:check && npm run typecheck && npm run complexity
env PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent \
  ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent \
  LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent \
  DOT_EXPORT_SWEEP_DIR=/nonexistent npm run coverage
npm run docs:build && npm run docs:linkcheck && npm run codeql
git diff --stat <base> -- packages/elk-engine/test/golden/refs/   # every changed ref journaled with its class
```

Baseline at planning (`20777470`, 2026-12-22): format, typecheck and complexity exit 0; coverage 54,253 passed, 95 skipped,
gate ok (`coverage-logs/coverage-20261222-200128-77542.log`). docs:build and codeql were not run at planning.

## Execution model

Recommended executor: `fable`. The orchestrator owns every JVM run, the oracle, `plans/`, commits and `gh`. T6-T10 have
disjoint write-sets and may run inline one after another, or as `typescript-pro` subagents when that shortens the work beside
the `elkj` lane. Subagents never commit, start a JVM, or write `plans/` or `.agent-notes/`.

The `elkj` jobs set the length: sweep 5.8 h (before), recorder 4.8 h, sweep 5.8 h (after), from the last move's
measurements. They cannot overlap each other (D5). Run them detached and poll as the queue policy says; never end a turn
while one runs.

## Landing

Tag `elk-pin-move-6949e704/pre-squash`, `git reset --soft <base>`, one commit with
`git -c commit.gpgsign=false commit -F <file>`: subject `chore(oracle): move the elk pin to 6949e704`; the body gives the
why, the ported PRs, the content refs with their PRs and the sweep outcome; footer `Refs: #248, #235, #209`, no attribution
lines (queue rule). Never push.

Documents: [decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-23)

**State: done.** One squashed commit on `20777470`; tag `elk-pin-move-6949e704/pre-squash` keeps the per-task
history. Not pushed, unsigned.

- **Tasks.** T1-T12 complete, none blocked.
- **Pin and oracle.** `6949e704…`, patches 0001-0003, JDK 21.0.1. Patch `0004` is dropped: upstream merged it (#1247).
- **Port.** The net Java diff (21 Java files, 2 `.melk`) and its 19 JUnit files. JUnit on the oracle: 158 classes, 51,770 runs, 0 failures.
- **Refs.** Every ref diff is stamp-only, content traced to a row of #248's table, or tool-side (journal, T4 and T5).
- **Sweeps.** The port agrees with the new oracle on the whole corpus apart from the accepted case of #68. One of 18,930 verdicts changed,
  an upstream regression of #1231 (knowvah/elk#73). The `elkj` sweep
  ran last and alone (9 h 50 min on a loaded machine) and is byte-equal to the old oracle's.
- **Assertions.** Twelve expectations changed (D4.2), under the maintainer's ruling of 2026-12-23 on #248, "apply 1-12". The ruling was
  posted by the queue supervisor session on the maintainer's instruction. For review with the
  branch: row 10 compares the graph height to six digits where it was exact.
- **Decisions.** D1-D8 applied as written; push-forward decisions are in the journal.
- **Gates.** 1-7 green on the final tree. Coverage 98.93 / 97.17 / 98.71 / 98.98, 54,462 tests passed. The first coverage run failed on two time
  limits under a load of 160 to 170; the second passed (journal).
- **Issues.** Filed: #262, #263 (`follow-up`), knowvah/elk#73, knowvah/elk#74 (ruling R2). Commented: #248, #235, #209, #257. Closed: none.
- **Open for the maintainer.** Closing #248 and #209; #235 keeps nine mechanisms; the next pin move (#262).
