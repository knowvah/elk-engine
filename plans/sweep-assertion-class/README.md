<!-- SPDX-License-Identifier: EPL-2.0 -->

# sweep-assertion-class: mission brief (issue #181)

## Objective

Two corpus sweeps accept any port exception on a case the oracle threw on: `throwsVerdict` in
`test/corpus/loops-sweep.test.ts:88-103` (76 throws cases) and `test/corpus/compound-sweep.test.ts:84-99` (5). So a port
`AssertionError` (a restored Java `assert` firing before the port reaches the Java's throw site) passes them, while the six
other layered sweeps compare the class and would fail. The maintainer ruled on #181 (2026-12-12): keep the presence rule for
the `TypeError` pairs, and fail a throws case whose port class is `AssertionError` when the oracle's is not, in these two
sweeps only ([D0](decisions.md#d0-what-done-means)). This mission puts that rule in one pure, gate-tested helper that both
sweeps call ([D1](decisions.md#d1-one-pure-helper-shared-by-both-sweeps)), and proves it on the oracle: both sweeps at
stride 1 stay green, and a reverted mutant makes the loops sweep fail ([D4](decisions.md#d4-evidence-is-the-two-sweeps-at-stride-1-and-one-reverted-mutant)).

Exit:

- A port `AssertionError` on an oracle-throws case is a mismatch in both sweeps; every other port throw still passes; a
  missing throw still fails. The helper's test runs in `npm run coverage`.
- Both sweeps at stride 1, assertions on, against re-recorded caches: exit 0, `mismatches=0`, no `->AssertionError` pair.
- The mutant run reports `port threw AssertionError` lines; the mutant is reverted, never committed.
- No expected value of an existing test changes (AD-13; the ruling allows the pass-rule change). No other sweep changes.
- Queue gates 1-7 green and journaled. One squashed commit on the base with `Refs: #181`. `plans/roadmap.md` gains
  `## Revision <date> (sweep-assertion-class)`.

**Not in this mission:** the stricter table of accepted pairs (excluded by the ruling); the six class-comparing sweeps and
`tools/corpus/ts-layout-classify.ts` ([D5](decisions.md#d5-no-audit-issue)); any `src/` change (the mutant is temporary);
any ref, vector, golden, oracle patch or `ELK_COMMIT` change; any edit to an earlier `plans/` file.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/sweep-assertion-class-planning.md`. Then run `gh issue view 181 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/sweep-assertion-class .agent-notes/sweep-assertion-class-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add sweep-assertion-class mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`24b19274` at planning).
4. Oracle: check `~/git/knowvah/elk-oracle/oracle-build.json` names `8bca22f4…` and patches 0001-0004 (stop 6).
5. Baseline: see the journal's `plan` rows. Rerun it only if the base sha differs from `24b19274`.
6. Find the first task in [batch-1/overview.md](batch-1/overview.md) marked `[ ]` and resume there.

## Blast radius

- **Data model and API contracts.** None. Only test code and runbook prose change; nothing in `src/` or `src/index.ts`.
- **Service dependencies.** None. The oracle is read through the existing sweep scripts; their caches are gitignored.

| File (relative to `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ------ | ---- |
| `test/helpers/sweep-assertion-rule.ts` | Create (one pure function) | T1 |
| `test/helpers/sweep-assertion-rule.test.ts` | Create | T1 |
| `test/corpus/loops-sweep.test.ts` | Modify (header `:8-9`, `throwsVerdict` `:88-103`, one import) | T1 |
| `test/corpus/compound-sweep.test.ts` | Modify (header `:8-9`, `throwsVerdict` `:84-99`, one import) | T1 |
| `docs/architecture/alg-layered-loops.md`, `docs/architecture/alg-layered-compound.md` (rooted) | Modify (one runbook row each) | T3 |
| This mission's journal, README batch table and summary | Modify | T1-T3 |
| `plans/roadmap.md` (appended section), `.agent-notes/sweep-assertion-class.md` (rooted) | Modify / Create | T3 |

No package, env var or database change. `src/alg/layered/intermediate/LongEdgeJoiner.ts` is edited only temporarily in T2
and reverted.

## Quality gates

- After T1: `npm run typecheck`, `npx prettier --check <changed files>`, and
  `npx vitest run packages/elk-engine/test/helpers/sweep-assertion-rule.test.ts packages/elk-engine/test/corpus/loops-sweep.test.ts packages/elk-engine/test/corpus/compound-sweep.test.ts`
  with `LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent` (the helper passes, both sweeps skip as at the base).
- T2 is the oracle evidence ([T2](batch-1/T2-sweep-evidence.md)): JVM runs detached under `nice -n 10`, `uptime` first.
- T3 runs queue gates 1-7 ([T3](batch-1/T3-close-out.md)). Start `npm run coverage` detached and poll it for at most
  9 minutes at a time; it takes about 10 minutes at light load, longer under load.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 5: a stride-1 sweep against the re-recorded
cache reports a mismatch, which is diagnosis, never a reason to weaken the rule.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The rule; sweep evidence; gates, records and squash | T1, T2, T3 | — | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns every task, every commit and every `gh` call. No subagents: two small
test edits, one helper, and four short oracle runs.

**Time:** about 75 min: 20 for T1, 25 for T2 (more if the load is above 12), 30 for T3.

## Landing

1. Tag the tip `sweep-assertion-class/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T3's
   message. The footer is `Refs: #181`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md): D0-D6 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md), [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedents: the class-comparing `throwsVerdict` of `test/corpus/labels-sweep.test.ts:79-88`;
  `plans/corpus-sweeps-asserts/decision-journal.md` (the 2026-11-25 stride-1 runs and their `throw-pairs:` lines).

## Mission summary (2026-12-16)

Completed 2026-12-16: 3 of 3 tasks. No halt, no gate rerun.

- **Result.** A port `AssertionError` on a case the oracle threw another class on is a mismatch in the loops and compound
  sweeps (`oracle threw X (frame), port threw AssertionError: <message>`); every other port throw still passes, and a
  missing throw still fails.
- **Landed.**
  - `test/helpers/sweep-assertion-rule.ts` (`portAssertionHidesThrow`; since the review also `assertionHidesThrowMismatch`) and its test file (6 tests, 12
    since the review), run in the gate (D1, D2).
  - Both `throwsVerdict` call it, after recording the pair as before (D3); headers and doc comments cite #181.
  - One runbook row each in `alg-layered-loops.md` § 9 and `alg-layered-compound.md` § 10.
  - The roadmap revision, a "Superseded" line in `.agent-notes/corpus-sweeps-asserts-planning.md`, and a comment on #181
    (labels unchanged).
- **Evidence.** Re-recorded caches with unchanged counts (loops 3,073: 2,997 ok, 76 throws; compound 1,169: 1,164 ok,
  5 throws). Both sweeps at stride 1, assertions on: exit 0, `mismatches=0`, no `->AssertionError` pair. The reverted
  `LongEdgeJoiner.joinAt` mutant: exit 1, 68 `port threw AssertionError` lines (23 from `LongEdgeJoiner.java:125`).
  <!-- Code review: the compound sweep's "no ->AssertionError pair" result is weak evidence, because its 5 throws are
       import NPEs, 10 layouts run with assertions off, and the mutant ran on the loops sweep only. Revisit if a
       compound mutant run or an assertions-on census is needed to trust the compound rule. -->
- **Not as planned.** The `.agent-notes` superseded line (outside the write table, journaled). No
  `.agent-notes/sweep-assertion-class.md` at landing; the review added it (two discoveries).
- **Decisions.** D0-D6 as planned; no deviation in scope.
- **Review (2026-12-16).** `/code-review` of the commit: APPROVE, 4 Suggestions and 3 Notes, all fixed and amended in.
  The mismatch line now comes from `assertionHidesThrowMismatch` and names the port's `src/` site; the runbook rows say how
  to diagnose; three Note comments added. Sweeps and mutant rerun with the T2 counts; gates rerun (journal).
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation);
  - coverage: 1,326 files, 53,734 tests, 98.94 / 97.16 / 98.69 / 98.98;
  - docs build, and CodeQL with no new accepted entry;
  - `test/golden/refs/` untouched against the base.
