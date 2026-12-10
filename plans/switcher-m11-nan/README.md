<!-- SPDX-License-Identifier: EPL-2.0 -->

# switcher-m11-nan: mission brief (issue #129)

## Objective

Mission label-switcher-mutants (#48) left one mutant of the space-efficient label switcher `open`: **M11**, the
initial `widestLayerWidth` of `findPotentiallyWidestLayer` changed from `0` to `-1`
(`src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.ts:118`, Java `LabelDummySwitcher.java:489`). It
differs from the Java only when the leftmost layer's potential width is NaN and a later one is 0. The oracle reaches
that state, but every recorder refuses a NaN in a recorded value, so no row can carry it (#123). The maintainer ruled
on #123 (2026-11-20, option 3): **pin it with a direct unit case on the exported `computeSpaceEfficientAssignment`,
its expected value taken from the Java source.** No recorded row, and no change to the recorders' NaN guard.

Exit:

- A new `src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.test.ts` holds one case (one `it`, at most a
  second for the facade-equivalence note of [D3](decisions.md#d3)) that feeds the state #123's probe printed at the
  switcher's entry and asserts the `assignLayer` calls in order, `le3 → 1` then `le4 → 1`. The expected value is
  derived from the Java before the test runs (AD-13; [D4](decisions.md#d4) records the trace).
- In a scratch copy, the unmutated kill suite passes and M11 fails the new case ([D5](decisions.md#d5)).
- M11 is `killed` in a section appended to `plans/label-switcher-mutants/mutants.md` and a superseding row appended to
  `plans/label-switcher-mutants/decision-journal.md` (both append-only).
- No `src/` production change, no recorder, vector, golden or ref change. Queue gates 1-7 green and journaled. One
  squashed commit on the base. `plans/roadmap.md` gains `## Revision <date> (switcher-m11-nan)`.

**Not in this mission:** any change to `LabelDummySwitcherSpaceEfficient.ts` or the facade; lifting the recorders'
NaN guard (#123 ruled it out); a NaN-bearing row; rerunning the other 28 mutants (their verdicts stand; the new file
only adds a case); the remaining T17a/T17b mutant tables (#194).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md), `.agent-notes/switcher-m11-nan-planning.md`,
   `.agent-notes/label-switcher-mutants.md`, `plans/label-switcher-mutants/{decisions,mutants}.md` (D2, D3 and the M11
   row), and `LabelDummySwitcher.java:404-549` at the pin. Then `gh issue view 129 --comments` and
   `gh issue view 123 --comments`. If #129 carries `queue:subsumed` or an umbrella lists it in `Subsumes:`, halt
   before any edit and ask which to run.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/switcher-m11-nan .agent-notes/switcher-m11-nan-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add switcher-m11-nan mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`4b8ea90b` at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004 (it did at planning, built 2026-11-25), and run
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered plugins/org.eclipse.elk.core`
   (empty at planning). Journal both. This mission runs no JVM; the oracle evidence is #123's probe.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** None. No ref, vector or golden changes.
- **API contracts.** None. `computeSpaceEfficientAssignment` is already exported from its module (internal, not in
  `src/index.ts`); the test imports it.
- **Service dependencies.** None. No JVM run; the oracle result is #123's recorded probe.

| File | Action | Task |
| ---- | ---- | ---- |
| `src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.test.ts` | Create | T1 |
| `plans/switcher-m11-nan/decision-journal.md` | Modify (append) | T1-T3 |
| `plans/label-switcher-mutants/mutants.md` | Modify (append a section only) | T2 |
| `plans/label-switcher-mutants/decision-journal.md` | Modify (append one row only) | T2 |
| `docs/conformance.md` (one bullet after the #125 bullet near `:1595`) | Modify (append) | T3 |
| `plans/roadmap.md` (append), `plans/switcher-m11-nan/README.md` (summary), `.agent-notes/switcher-m11-nan.md` | Modify / Create | T3 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |

Read-only context: `LabelDummySwitcherSpaceEfficient.ts`, `LabelDummySwitcher.ts:160-175` (the injection site),
`LabelDummySwitcherLabelDummyInfo.ts`, `test/helpers/TestGraphCreator.ts`, `LabelDummySwitcherSites.test.ts`,
`tools/vectors/LayeredLabelsVectors.java:3071-3072` (the M11 comment, which stays true and stays as it is).

## Quality gates

After each task: its own tests, `npm run typecheck`, `npx prettier --check <changed files>`, `npm run complexity`.
T3 runs queue gates 1-7 and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count (200 at the last base)
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- test/golden/refs/                  # gate 7: no ref changes at all
```

Baseline at planning (`4b8ea90b`, sweep dirs off): `npx vitest run` 1,254 files passed, 9 skipped; 52,014 tests
passed, 92 skipped, 0 failed; typecheck, `format:check`, complexity and `test/architecture` (250) green.

Start `npm run coverage`, `docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`) and poll each for at most 9
minutes at a time. Check `uptime` before the full-suite run; above 12, wait, and run it under `nice -n 10`.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 4 (the case passes under M11, so it
does not kill it), which most likely means the injected `assignLayer` does not apply `java:544` ([D3](decisions.md#d3)).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The direct NaN case | T1 | — | [x] |
| [2](batch-2/overview.md) | M11 mutation check and the superseding verdict | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Close-out: gates, docs, roadmap, notes, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The chain is sequential and small; the orchestrator does everything itself, with no
subagent (the test is one file of under 120 lines). The orchestrator owns every commit, every `gh` call, `plans/` and
`.agent-notes/`. The mutation run happens only in a scratch copy under `$TMPDIR/m11-mutant/`
([D5](decisions.md#d5)), never in the worktree.

**Time:** about 1 h. T1 20 min; T2 15 min; T3 30 min, most of it the coverage run.

## Landing

Subject `test(layered): pin m11 of the space-efficient switcher with a nan case` (≤ 72, lowercase). The body gives the
why: #123's ruling (option 3); M11 differs from the Java only on a NaN potential width, which no recorder can carry;
the case's input (the probe's state) and its expected value derived from `LabelDummySwitcher.java:433-435,488-522,544`;
the correction to #129's trace ([D4](decisions.md#d4)); the scratch run (unmutated green, M11 fails the case); the
switcher's table now 27 killed, 2 equivalent, 0 open; no production, recorder or ref change. Footer `Refs: #129` and a
second line `Refs: #123`, no attribution lines (queue rule). Tag `switcher-m11-nan/pre-squash`, run
`git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-11-26)

- **Tasks:** 3 of 3 (T1-T3), one session, about 20 min. Per-task history: tag `switcher-m11-nan/pre-squash`.
- **Result:** M11 is **killed** by the direct case of `LabelDummySwitcherSpaceEfficient.test.ts` (2 cases; expected
  calls `le3 → 1`, `le4 → 1`, derived from `LabelDummySwitcher.java:433-435,489-516,544` before the port ran, and equal
  to #123's probe). The switcher's table: **29 mutants, 27 killed, 2 equivalent, 0 open**. Scratch run: unmutated
  1,425 of 1,425; under M11 the two new cases fail and nothing else. The port passed on the first run (stop 5 did not
  fire); no stop condition fired.
- **Decisions:** D1-D6 applied as planned, D4's correction to #129's trace confirmed against the Java. Journaled
  judgment calls: `TestGraphCreator` for the fixture; calls compared by info identity; the optional second case
  (`layerWidths` `[0, NaN, 0, 0]`); the optional record-only-stub run for D3; three Java line references of the brief
  corrected in the test's comments. None is flagged for review.
- **Files outside the README's table:** none.
- **Gates:** 1-7 green on the final tree: 1,255 files, 52,016 tests passed, 92 skipped, 0 failed; coverage 98.92 /
  97.04 / 98.67 / 98.88 (lines / branches / functions / statements); `docs:build` with 200 typedoc warnings as at the
  base; CodeQL with no new accepted entry; gate 7's diff of `test/golden/refs/` empty.
- **Issues:** #196 (`follow-up`, `cause:stale-doc`): `@see` Java line anchors that are not the declaration's line. No
  `needs-ruling`, no `knowvah/elk` issue. #129 and #123 commented, neither closed.
- **Slips, journaled:** five journal rows first stamped ahead of the clock, corrected before the squash; one
  `git show <pin>:<path>` run in the wrong repository (it failed, nothing written).
