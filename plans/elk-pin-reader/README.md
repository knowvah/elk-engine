<!-- SPDX-License-Identifier: EPL-2.0 -->

# elk-pin-reader: mission brief (issue #132)

## Objective

The pin file `tools/oracle/ELK_COMMIT` (AD-2) is named and read in separate copies across the TypeScript tools and
tests: two exported constants for the path (`ELK_COMMIT_RELATIVE` in `tools/corpus/census.ts`,
`PINNED_COMMIT_RELATIVE` in `tools/bundle-deps.ts`), two readers (`readElkCommit` in `ts-layout-compare.ts`,
`readPinnedCommit` in `bundle-deps.ts`), four more inline reads in tools, and 13 tests that build the path from literals.
This mission puts the path and the reader in one leaf module, `tools/elk-pin.ts`, and points every site at it. The
value read at every site is unchanged.

Exit:

- `tools/elk-pin.ts` exports `PINNED_COMMIT_RELATIVE` and `readPinnedCommit(repoRoot)` ([D1](decisions.md#d1)).
- Every row of [sites.md](sites.md) groups A-C (and any row the executor adds) is journaled `changed`; group D `kept`.
- D2's done-greps print what [D2](decisions.md#d2) says.
- The suite is equal to the baseline in test files, tests, skips and coverage ([D3](decisions.md#d3)).
- Queue gates 1-7 green and journaled. One squashed commit on the base. `plans/roadmap.md` gains
  `## Revision <date> (elk-pin-reader)`.

**Not in this mission:** shell, Java or Markdown mentions of the pin file (#96 settled the recorders); test titles and
comments that name the file; any behaviour, assertion or ref.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [sites.md](sites.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/elk-pin-reader-planning.md`. Then
   `gh issue view 132 --comments`. If #132 carries `queue:subsumed` or an umbrella lists it in `Subsumes:`, halt
   before any edit and ask which to run.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/elk-pin-reader .agent-notes/elk-pin-reader-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add elk-pin-reader mission brief"`. Record the squash base in
   the journal: the driver's base if the prompt names one, otherwise that commit's parent (`a79afc5e` at planning).
4. Oracle: the mission runs no oracle, recorder or sweep. Journal that `~/git/knowvah/elk-oracle/oracle-build.json`
   names `8bca22f4…` and patches 0001-0004 (it did at planning, built 2026-11-25) and that
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins` is what it is; neither gates this mission.
5. Rerun the planning grep and journal the hit count (27 files at planning, classified in sites.md):

   ```bash
   grep -rn "ELK_COMMIT" tools test --include=*.ts
   ```

6. Take the affected-file baseline before the first edit and journal its counts (61 files, 1,372 tests at planning):

   ```bash
   npx vitest run test/architecture test/melk test/corpus test/golden/tree-goldens.test.ts \
     test/golden/algorithm-refs.test.ts test/golden/oracle-refs.test.ts test/golden/force-disco-goldens.test.ts \
     test/golden/layered-hierarchy-goldens.test.ts test/golden/packing-goldens.test.ts test/docs/examples.test.ts
   ```

7. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** None. No ref, vector, golden or stamp changes; every site reads the same bytes.
- **API contracts.** None public: `src/index.ts` and the npm `files` list are untouched. Internal tool exports change
  ([D4](decisions.md#d4)): `ELK_COMMIT_RELATIVE` leaves `census.ts`; `PINNED_COMMIT_RELATIVE` and `readPinnedCommit`
  move from `bundle-deps.ts` to `elk-pin.ts`, and `readPinnedCommit` loses its default argument.
- **Service dependencies.** None. No oracle or JVM run.

| File | Action | Task |
| ---- | ---- | ---- |
| `tools/elk-pin.ts` | Create | T1 |
| `tools/bundle-deps.ts`, `tools/corpus/{census,ts-layout-compare,sweep,parity-report,ts-layout-pipeline}.ts` | Modify | T1 |
| `test/architecture/{module-boundaries.fitness,bundle-deps}.test.ts`, `test/melk/sync-sources.test.ts` | Modify | T1 |
| `docs/architecture/deferred-bundles-adr.md:108` (only if the cited lines moved, D4) | Modify | T1 |
| `test/golden/{tree-goldens,algorithm-refs,oracle-refs,force-disco-goldens,layered-hierarchy-goldens,packing-goldens}.test.ts` | Modify | T2 |
| `test/docs/examples.test.ts`, `test/melk/sources.test.ts`, `test/architecture/elk-pin.fitness.test.ts` | Modify | T2 |
| `test/corpus/{elkt-sweep,elkj-sweep,census,dot-export-sweep,ts-layout-compare,ts-layout-shards}.test.ts` | Modify | T2 |
| `plans/elk-pin-reader/decision-journal.md` | Modify (append) | T1-T3 |
| `plans/roadmap.md` (append), `plans/elk-pin-reader/README.md` (summary), `.agent-notes/elk-pin-reader.md` | Modify / Create | T3 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |

## Quality gates

After T1 and T2: `npm run typecheck`, `npx prettier --check <changed files>`, and the step-6 vitest command (counts
equal to its baseline). T3 runs queue gates 1-7 and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count (200 at the last base)
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- test/golden/refs/                  # gate 7: no recorder input changed, no ref changes
```

Baseline at planning (`a79afc5e`, sweep dirs off, 2026-11-27): `npx vitest run` 1,255 files passed, 9 skipped; 52,016
tests passed, 92 skipped, 0 failed (96 s); `npm run typecheck` and `npm run format:check` exit 0; the step-6 command
61 files, 1,372 tests; `npx tsx tools/bundle-deps.ts` output equal to `test/architecture/bundle-deps.json`. The previous
mission's gates on that tree: coverage 98.92 / 97.04 / 98.67 / 98.88, 200 typedoc warnings, CodeQL clean. This
refactor must leave the test and coverage numbers exactly equal (stop 4).

Start `npm run coverage`, `docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`) and poll each for at most 9
minutes at a time. Check `uptime` before the full-suite run; above 12, wait, and run under `nice -n 10`.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 3 (a site that reads the pin differently
from the others), which is partial: leave that site and journal it.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The module, the tools and the `readPinnedCommit` importers | T1 | — | [x] |
| [2](batch-2/overview.md) | The remaining tests | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Close-out: gates, roadmap, notes, squash, issue comment | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent: about 25 small,
mechanical edits that must use one import style and one naming, and T2 depends on T1's module. The orchestrator owns
every commit (one temporary commit per task), every `gh` call, `plans/` and `.agent-notes/`.

**Time:** about 1 h. T1 15 min; T2 20 min; T3 25 min, most of it the coverage, docs and CodeQL runs.

## Landing

Subject `refactor(tools): read the elk pin through one module` (≤ 72, lowercase). The body gives the why: the pin path
(AD-2) was a repeated literal with domain meaning, with two constants, two readers and inline reads in tools and
tests; one leaf module now holds it, so no tool depends on another for a repository fact (the reason #89 left it);
same value at every site; suite and coverage equal to the base. Footer `Refs: #132`, no attribution lines (queue
rule). Tag `elk-pin-reader/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [sites.md](sites.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-11-27)

- **Tasks:** 3 of 3 (T1-T3). One executor, no subagent.
- **Module:** `tools/elk-pin.ts` exports `PINNED_COMMIT_RELATIVE` and `readPinnedCommit(repoRoot)` as D1 gives them.
  `ELK_COMMIT_RELATIVE` and `readElkCommit` are gone; `bundle-deps.ts` no longer exports the constant or the reader.
- **Sites:** 24 rows `changed` (A1-A7, B1-B13, C1-C4) in 6 tools and 18 test files; 5 rows `kept` (D1-D4 and D5,
  added by the executor: two fixture strings of synthetic Java in `elk-pin.fitness.test.ts`); none left under stop 3.
  `docs/architecture/deferred-bundles-adr.md` unchanged (`IN_SCOPE_SUFFIXES` is still lines 30-49).
- **Decisions:** D1-D5 followed. One journaled departure, for review: D2's first done-grep prints five lines, not two,
  because three kept `it(` titles end in `…ELK_COMMIT'`; no title was changed, and without the title lines it prints
  the two lines D2 names. Push-forward choices: `repoRoot()` for B12, `path.dirname` of the constant for the fixture
  directories (C2, C3), C1's `PIN_FILE` dropped for the constant.
- **Gates 1-7:** green. 1,255 test files and 52,016 tests passed, 9 files and 92 tests skipped, 0 failed; coverage
  98.92 / 97.04 / 98.67 / 98.88; 200 typedoc warnings; CodeQL clean with no new accepted entry; no ref changed. All
  equal to the base. The affected-file run was 61 files and 1,372 tests before the first edit, after T1 and after T2.
- **Filed:** #199 (`follow-up`, `cause:tooling`): the shell readers of the pin, one issue listing every site.
- **Open:** nothing blocks. #132 stays open for the maintainer to close; no `needs-ruling` was filed.
