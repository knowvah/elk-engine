<!-- SPDX-License-Identifier: EPL-2.0 -->

# layouter-equals: mission brief (issue #120)

## Objective

`LayoutMetaDataService.applyDependencies` puts every registered algorithm into its category unless the category already
`contains` it (`LayoutMetaDataService.java:494`). Java's `contains` calls `LayoutAlgorithmData.equals`, which compares
ids (`LayoutAlgorithmData.java:82-87`). The port's `assignAlgorithmsToCategories` uses `includes`, which compares
identity (`src/core/data/LayoutMetaDataService.ts:139`). Registering a provider a second time builds a new instance with
the same id, so the port lists that algorithm twice in its category where the Java lists it once. This mission:

1. writes two tests first, with oracle values ([D1](decisions.md#d1)), and watches both fail on the current code;
2. compares by `equals` at the call site ([D2](decisions.md#d2));
3. rewords the two comments that give #120 as the reason for the runner's register-once guards
   ([D3](decisions.md#d3)), and closes out.

Exit (both items of #120's "To do"):

- `LayoutMetaDataService.test.ts` has two new cases: two registrations leave one layouter in the category, and it is
  the **first** instance (stub case and the issue's layered case, D1's values). Both failed before the fix and pass
  after it. No existing expected value changed.
- `LayoutMetaDataService.ts:139` reads `!category.getLayouters().some((listed) => algorithm.equals(listed))` (or the same
  call with a different parameter name).
- `test/helpers/layout-test-runner.ts:268-277` and `docs/architecture/alg-layered-compound.md:356-357` give the Java's
  `initialized` flag as the reason for the guards, not #120. The guards' code is unchanged.
- Queue gates 1-7 green and journaled. One squashed commit on the base with `Refs: #120`. `plans/roadmap.md` gains
  `## Revision <date> (layouter-equals)`.

**Not in this mission:** the rest of the "Java value equals in collection calls" construct (#121, and the umbrella #185,
which waits on a ruling and lists #120 as a member: D0). Also out: any change to `registerTestAlgorithms`'s code, to
`LayoutCategoryData`, `LayoutAlgorithmData` or `JsonMetaDataConverter`, any ref, any oracle patch, and any edit to an
earlier line of `plans/`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/layouter-equals-planning.md`. Then run `gh issue view 120 --comments` and `gh issue view 185`.
   If #185 has lost `needs-ruling` and carries `queue:ready`, stop 5 fires.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/layouter-equals .agent-notes/layouter-equals-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add layouter-equals mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`a8a24419` at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` and patches
   0001-0004 (stop 6), and run
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.core plugins/org.eclipse.elk.alg.layered`.
   Journal both.
5. Baseline: see the journal's `plan` rows. Rerun the scoped baseline only if the base differs from `a8a24419`.
6. Find the first task in [batch-1/overview.md](batch-1/overview.md) marked `[ ]` and resume there.

## Blast radius

- **Data model.** None. No ref or recorded format changes. The fixed list is `LayoutCategoryData.getLayouters()`.
  Its in-scope readers are `JsonMetaDataConverter.toJsonCategory` (`src/graph/json/JsonMetaDataConverter.ts:66-79`,
  `knownLayouters`) and `test/melk/helpers.ts:157`. The issue's "No in-scope bundle reads it" misses the graph.json
  reader (journaled at planning). Both readers see a change only after a second registration of one provider, and no
  recorder or ref registers twice: `metadata.json` and `layered-framework.json` stay as they are (gate 7).
- **API contracts.** `LayoutMetaDataService` and `LayoutCategoryData` are public (`src/index.ts`). After a repeated
  registration, the observable result now matches the Java: one entry per id. A single registration behaves as
  before. There is no signature change.
- **Service dependencies.** None. The oracle is used only for the planning probe, which is recorded.

| File | Action | Task |
| ---- | ---- | ---- |
| `src/core/data/LayoutMetaDataService.test.ts` | Modify (two cases appended to `describe('LayoutMetaDataService registration')`) | T1 |
| `src/core/data/LayoutMetaDataService.ts` | Modify (`:139`, one condition) | T1 |
| `test/helpers/layout-test-runner.ts` | Modify (comment only, `:268-277`) | T1 |
| `docs/architecture/alg-layered-compound.md` | Modify (one sentence, `:356-357`) | T1 |
| `plans/layouter-equals/*` (journal, README table and summary) | Modify | T1-T2 |
| `plans/roadmap.md` (appended section), `.agent-notes/layouter-equals.md` | Modify / Create | T2 |

No package, env var or database change.

## Quality gates

- After T1: `npm run typecheck`, `npx prettier --check <changed files>`, and
  `npx vitest run src/core/data src/graph/json test/melk test/helpers/layout-test-runner.test.ts src/core/issues`
  green. Before the fix, the two new cases fail with D1's red values. Planning ran
  `src/core/data test/helpers/layout-test-runner.test.ts src/core/issues`: 14 files, 144 tests, all passing.
- T2 runs queue gates 1-7 ([T2](batch-1/T2-close-out.md)). Start `npm run coverage` detached with
  `nohup ... ; echo "exit $?"` and poll it for at most 9 minutes at a time.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 3: an existing test or ref turns out to
depend on the duplicate entry. Planning found none (the `getLayouters()` readers are listed above).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Test, fix, reword the guard comments, close out | T1, T2 | — | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator owns both tasks, every commit and every `gh` call. No subagents: the work
is a one-line fix, two tests and two comments in four files.

**Time:** about 1 h: 20 min for T1, 40 min for T2 (most of it the coverage run).

## Landing

1. Tag the tip `layouter-equals/pre-squash`.
2. Run `git reset --soft <base>`, then make one commit with `git -c commit.gpgsign=false commit -F <file>`, using T2's
   message. The footer is `Refs: #120`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md) holds D0-D4 and the auto-confirmed record.
- [diagrams/component-map.md](diagrams/component-map.md) and [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedents for comparing by `equals` at a list call: `LinearSegmentsNodePlacerCreation.ts:347-351`,
  `CompactionProcessor.ts:199-201`, `NodeLabelLocation.ts:403`.
- `plans/linkedlist-int32-cleanup/audit.md` § 4, row A3: the audit that found this site, and the only `differs` row of
  that table.
- Java: `LayoutMetaDataService.java:482-497`, `LayoutAlgorithmData.java:81-92`,
  `test/org.eclipse.elk.alg.test/src/org/eclipse/elk/alg/test/PlainJavaInitialization.java:62-90`.

## Mission summary (2026-11-26)

Completed 2026-11-26: 2 of 2 tasks. No halt, no gate rerun, no stop condition fired.

- **Result.** A category now lists an algorithm once however often its provider is registered, and keeps the first
  instance, as the Java does. `LayoutMetaDataService.ts:140` compares with `algorithm.equals(listed)` through `some`
  (D2; the line moved from `:139` because of the one-line comment above it).
- **Landed.**
  - Two cases in `LayoutMetaDataService.test.ts` with D1's oracle values. Red first, both on a count of 2: `expected
    [ LayoutAlgorithmData{ …(11) }, …(1) ] to have a length of 1 but got 2`, and two `org.eclipse.elk.layered` entries
    where one is expected. Green after the fix: 13 of 13 in the file.
  - The fix, one condition.
  - The comment of `registerTestAlgorithms` and the H13 bullet of `docs/architecture/alg-layered-compound.md` give the
    Java's `initialized` flag as the reason for the guards (D3). The runner's diff is comment lines only.
  - The roadmap revision, and comments on #120 and #185 (labels unchanged).
- **Not as planned.**
  - The layered case also asserts that the map's entry has the layered id, so `not.toBe` cannot pass on `null`. The id
    is a file constant, `LAYERED_ID`.
  - The #185 comment cites the commit by base and subject, not by sha: the maintainer signs later, which changes the sha.
  - `.agent-notes/layouter-equals.md` is not written: nothing novel beyond the planning note.
- **Decisions.** D0-D4 as planned; push-forward rows (test titles, the constant, comment wording) in the journal. No
  deviation, and no file outside the table above changed.
- **Gates.** Queue gates 1-7 green:
  - format, typecheck and complexity (no violation);
  - coverage: 1,258 files, 51,990 tests, 98.88 / 97.05 / 98.67 / 98.92 (base: 1,258 files, 51,988 tests);
  - docs build, and CodeQL with no new accepted entry;
  - `test/golden/refs/` byte-identical to the base.
- **Open.** Nothing: no `needs-ruling` and no `follow-up` issue was filed. #121 and the umbrella #185 hold the rest of
  the construct.
