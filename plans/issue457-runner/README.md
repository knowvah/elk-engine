<!-- SPDX-License-Identifier: EPL-2.0 -->

# issue457-runner: mission brief (issue #118)

## Objective

`Issue457Test` is the last suite on `test/helpers/elkt-layout-harness.ts`. The Java class carries
`@DefaultConfiguration` (`Issue457Test.java:40-42`), which the harness never applies and `layout-test-runner.ts` does.
With it, the runner labels the label-less nodes `n` and `ni` with their identifiers, and `ensureSensibleLabelSize`
throws because `test/golden/refs/java/layered-label-metrics.json` has no entry for either text. This mission:

1. appends `n` and `ni` to the label texts and re-records the table by script ([D1](decisions.md#d1));
2. converts `Issue457Test` to `defineLayoutTest` with `defaultConfiguration: true`, assertions unchanged ([D2](decisions.md#d2));
3. ports the harness test's three cases into `layout-test-runner.test.ts` ([D3](decisions.md#d3)), deletes the harness
   and its test, and fixes `docs/architecture/core-engine.md` §7.2 ([D4](decisions.md#d4)).

Exit (#118's "To do", all three items):

- `layered-label-metrics.json` holds `n` and `ni`, written by `tools/vectors/layered-label-metrics-vectors.sh`; every
  earlier entry is byte-identical (`layout-test-labels.append-only.test.ts` green). The re-record is journaled.
- `Issue457Test` runs on the runner: 1 case, passing, every `expect` line of the old file unchanged.
- `elkt-layout-harness.ts` and its test are gone; each of its 3 cases has a ported runner case (D3 table);
  `grep -rn elkt-layout-harness` outside `plans/` and `.agent-notes/` finds nothing.
- Queue gates 1-7 green and journaled; one squashed commit on the base with `Refs: #118`; `plans/roadmap.md` gains
  `## Revision <date> (issue457-runner)`.

**Not in this mission:** any other suite, any change to `layout-test-runner.ts`, `layout-test-labels.ts` or
`layout-test-text-measurer.ts`, any oracle patch or `ELK_COMMIT` change, any ref other than the label table, and any
edit to an earlier line of `plans/`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/issue457-runner-planning.md`. Then run `gh issue view 118 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/issue457-runner .agent-notes/issue457-runner-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add issue457-runner mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`5386040f` at planning).
4. Oracle: the recorder is JDK only and runs no ELK class, and no layout is compared with the oracle. Journal the state
   of `~/git/knowvah/elk-oracle/oracle-build.json` anyway (stop 6), `java -version` (stop 2), and
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- test/org.eclipse.elk.core.test plugins/org.eclipse.elk.core`.
5. Baseline: see the journal's `plan` rows. Rerun the scoped baseline only if the base differs from `5386040f`.
6. Find the first task in [batch-1/overview.md](batch-1/overview.md) marked `[ ]` and resume there.

## Blast radius

- **Data model.** One ref gains two entries: `test/golden/refs/java/layered-label-metrics.json` (2,321 → 2,323 texts).
  Readers: `layout-test-text-measurer.ts` (lookup by text) and the three label tests; the append-only test reads the
  list by position, so the new texts go last (G8).
- **API contracts.** None. Every changed file is under `test/`, `tools/vectors/`, `src/**/*.test.ts` or `docs/`; nothing
  in `src/index.ts` or any shipped module changes.
- **Service dependencies.** None at runtime. The re-record needs JDK 21.0.1 on this machine (the table's `jdk` field).

| File | Action | Task |
| ---- | ------ | ---- |
| `tools/vectors/layered-label-metrics-texts.txt` | Modify (append `n`, `ni`) | T1 |
| `test/golden/refs/java/layered-label-metrics.json` | Regenerate by script (two entries appended) | T1 |
| `src/core/issues/Issue457Test.test.ts` | Modify (to `defineLayoutTest`) | T2 |
| `test/helpers/layout-test-runner.test.ts` | Modify (append 3 ported cases) | T2 |
| `test/helpers/elkt-layout-harness.ts`, `test/helpers/elkt-layout-harness.test.ts` | Delete | T2 |
| `docs/architecture/core-engine.md` | Modify (§7.2 harness bullet, `:282-286`) | T2 |
| `plans/issue457-runner/*` (journal, README table and summary) | Modify | T1-T3 |
| `plans/roadmap.md` (appended section), `.agent-notes/issue457-runner.md` | Modify / Create | T3 |

No package, env var or database change.

## Quality gates

- After T1: `npx vitest run test/helpers/layout-test-labels.append-only.test.ts test/helpers/layout-test-labels.test.ts
  test/helpers/layout-test-text-measurer.test.ts` green, and `git diff test/golden/refs/` shows only the two appended
  entries and the comma on the line before them.
- After T2: `npm run typecheck`, `npx prettier --check <changed files>`, and
  `npx vitest run src/core/issues test/helpers/layout-test-runner.test.ts` (planning: `src/core/issues` plus the four
  helper tests ran 7 files, 59 tests, all passing). Then the same with `ELK_TEST_TEXT_MEASURER=fixed`.
- T3 runs queue gates 1-7 ([T3](batch-1/T3-close-out.md)). Start `npm run coverage` detached with
  `nohup ... ; echo "exit $?"` and poll it for at most 9 minutes at a time.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 1 (the re-record changes an earlier entry).
Planning re-recorded into `$TMPDIR` and saw no such change, and ran the converted suite with the recorded sizes: it
passed (`n` laid out 60 × 60).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Record the two texts, move 457 to the runner, retire the harness, close out | T1, T2, T3 | — | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns all three tasks, every commit and every `gh` call; no subagents.
The work is three small sequential steps in about eight files, and T2 depends on T1's ref.

**Time:** about 1 h 15 min: 10 min for T1, 25 min for T2, 40 min for T3 (most of it the coverage run).

## Landing

1. Tag the tip `issue457-runner/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T3's
   message. The footer is `Refs: #118`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md) holds D0-D6 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md) and [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedents:
  - `plans/test-helper-consolidation/decisions.md` D4 and `batch-1/T3-harness-to-runner.md`: the conversion and the
    mapping this mission finishes.
  - `src/core/issues/Issue489Test.test.ts`: the converted shape.
  - Commit `70d44b5e` (Issue665/700): the last append to the label texts, and how its re-record was journaled.
  - `test/helpers/layout-test-labels.append-only.test.ts`: decision G8 (mission 7f2), append only.

## Mission summary (2026-11-26)

Completed 2026-11-26: 3 of 3 tasks. No halt, no gate rerun, no stop condition fired.

- **Result.** `Issue457Test` runs on `layout-test-runner.ts` with the Java's `@DefaultConfiguration`, and
  `elkt-layout-harness.ts` is gone. With the recorded AWT sizes node `n` lays out at 60 × 60, so the frozen
  `|60 - w| ≤ 1` holds and the port discrepancy #118 allowed for does not arise.
- **Landed.**
  - `n` and `ni` appended to `tools/vectors/layered-label-metrics-texts.txt`; `layered-label-metrics.json` re-recorded
    by script: `"n": [6.0, 11.77734375]`, `"ni": [9.0, 11.77734375]`, one comma, nothing else (2,321 → 2,323, R1).
  - `Issue457Test.test.ts` as a `defineLayoutTest` spec; its three `expect` lines are byte-identical. One case, retitled
    with its graph file and configurator, green in the AWT and the fixed measurer mode.
  - Three ported cases in `layout-test-runner.test.ts` (19 → 22), with the harness test's literals (D3's table).
  - The harness and its test deleted; `docs/architecture/core-engine.md` §7.2 in the past tense.
  - The roadmap revision, `.agent-notes/issue457-runner.md`, and a comment on #118 (labels unchanged).
- **Not as planned.**
  - Gate 7 found a second reader of the texts list that the brief does not name:
    `label-sizing-vectors.sh --remeasure-awt`, which re-measures every text through the oracle's `TestConfiguration`.
    Rerun into `$TMPDIR`: 2,323 texts, byte-identical to the ref. No file changed because of it.
  - Ported case 1 also pins its one title and records `'check'` after the harness literals, and case 2 counts its
    check, so each proves the check ran. Case 3 also asserts `listGraphFiles` returns `[]`.
  - A throwaway probe test (written, run in both measurer modes, deleted) repeated planning's conversion probe:
    the same geometry.
- **Decisions.** D0-D6 as planned; push-forward rows (titles, constants, comment wording) in the journal. No deviation,
  and no file outside the README's table changed.
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation);
  - coverage: 1,258 files, 51,988 tests, 98.88 / 97.05 / 98.67 / 98.92 (base: 1,259 files, 51,988 tests);
  - docs build, and CodeQL with no new accepted entry;
  - `test/golden/refs/` untouched against the base apart from the label table, which this brief names.
- **Open.** Nothing: no `needs-ruling` and no `follow-up` issue was filed.
