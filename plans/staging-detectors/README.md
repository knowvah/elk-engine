<!-- SPDX-License-Identifier: EPL-2.0 -->

# staging-detectors: mission brief (issue #206, umbrella of #197 #198)

## Objective

While layered was ported in stages (7d-7h), its tests detected enum arms that still threw "… is ported in mission …", and
skipped or filtered the rows that needed them. Every arm is wired now. Remove the detectors, replay the rows three filters
still leave out, make a lost ref fail instead of skip, and let titles and messages say what the tests do.

Test code and a few doc lines only. No library file, recorder, ref or port expected value changes.

Paths without a leading `docs/` or `plans/` are relative to `packages/elk-engine/` (AD-18). Line numbers cite `ab727f15`.

Exit:

- No test or helper under `src/alg/layered` or `test/helpers/` catches, filters or skips on a staged arm, an unported class
  or an absent layered ref. The greps of [T6](batch-2/T6-titles-and-search.md#search) show it.
- `HorizontalGraphCompactor.test.ts` replays all 128 rows (forward and reversed), `WrappingRows.test.ts` all 143 and
  `GraphTransformer.test.ts` all 606 + 30.
- Every removed or changed assertion is listed in [assertions.md](assertions.md), and the title diff is explained by it.
- Every title and message in #198's table, and the radial one, describes the present state.
- Queue gates 1-7 are green and journaled. One squashed commit on the base: `Refs: #206`, `Subsumes: #197 #198`.

**Not in this mission** (from #206): sites outside `src/alg/layered` and `test/helpers/` (T6 journals them and files one
follow-up), `plans/` files of other missions, any ref or recorder, the reversal twins.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [assertions.md](assertions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/staging-detectors-planning.md`. Run
   `gh issue view <N> --comments` for 206, 197 and 198, and journal any comment newer than this brief.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/staging-detectors .agent-notes/staging-detectors-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add staging-detectors mission brief"`. Journal the squash base: the
   driver's base if the prompt names one, otherwise that commit's parent (`ab727f15` at planning).
4. No JVM run is planned. Journal that `~/git/knowvah/elk-oracle/oracle-build.json` still names `tools/oracle/ELK_COMMIT`
   (`8bca22f4…`) and patches 0001-0004, and the output of
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered` (four commits at planning).
5. Run the [title diff](assertions.md#title-diff) command on the unedited tree and keep the JSON as the base.
6. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model / API / services:** none. The helpers are consumed only by tests and by `tools/arm-search/screen.spec.ts`,
  which imports `registerCompoundEnums` (unchanged).

| File | Action | Task |
| ---- | ------ | ---- |
| `test/helpers/layered-{loops,compound}-replay-rows.ts` and their `.test.ts`; `test/helpers/radial-replay-rows.ts` and its `.test.ts` | Modify (absent-ref code and message) | T1 |
| 29 importers (25 `src/alg/layered/**/*.test.ts`, 4 `test/helpers/*.test.ts`; `git grep -lE '(Loops\|Compound)RowsIfPresent\|describe(Loops\|Compound)\(\|(loops\|compound)RefExists'`) | Modify (loader name, plain `describe`) | T1 |
| `docs/architecture/alg-layered-loops.md:190` | Modify (`describeLoops` is gone) | T1 |
| `test/helpers/layered-pipeline-replay-names.ts`, `layered-compound-replay-dump.ts`, `layered-site-replay.ts`, `layered-site-replay-ops-transform.ts`, the first two's `.test.ts`, `src/alg/layered/LayeredSiteVectors.test.ts` | Modify | T2 |
| `intermediate/compaction/HorizontalGraphCompactor.test.ts`, `intermediate/wrapping/WrappingRows.test.ts`, `intermediate/{SelfLoopRouter,GraphTransformer}.test.ts`, `components/ComponentsCompactor.test.ts` (under `src/alg/layered/`) | Modify (filters) | T3 |
| `intermediate/{LabelDummyInserterReplay,LabelDummyInserter,LabelDummyRemover,LabelDummySwitcher,EndLabelPreprocessor}.test.ts`, `DebugUtilLogged.test.ts`, `components/ComponentsProcessor.test.ts` | Modify (detectors) | T4 |
| `test/helpers/layered-pipeline-pinned-rows.ts` | **Delete** | T5 |
| `LayeredPipelineVectors.test.ts`, `LayeredPipelineReplay.test.ts`, `LayeredLoopsVectors.test.ts`; `docs/conformance.md:1536,1695`, `docs/architecture/alg-layered-pipeline.md:78-84`, `docs/architecture/alg-layered-loops.md:257` | Modify | T5 |
| `graph/LGraphAdapters.test.ts:403-407`, `ElkLayered.test.ts:55`, `test/helpers/layered-compound-replay-stops.test.ts:430`, `test/helpers/layout-test-runner.test.ts:280` | Modify (titles, comments) | T6 |
| `plans/staging-detectors/**`, `plans/roadmap.md` (append), `.agent-notes/staging-detectors.md`; `tools/codeql/accepted.json` only for an accepted finding | Modify / Create | T1-T7 |

**Documentation against code** (the code wins): #197 says the two filters are the ones that still act; a third does
(`GraphTransformer.test.ts`, 39 rows). #197 leaves open whether another suite replays the 35 rows; two do
(`SelfLoopRouter.test.ts`, `LayeredLoopsVectors.test.ts`). #206's 135 + 8 and 93 + 35 are right.

## Quality gates

Per task, from `packages/elk-engine/`: `npx tsc --noEmit` and `nice -n 10 npx vitest run src/alg/layered test/helpers`
(about 1 minute), with the nine sweep variables set. Batch 3, from the repository root, journaled with numbers:

| Command | Pass | On fail |
| ------- | ---- | ------- |
| `npm run format:check` | exit 0 | fix and rerun |
| `npm run typecheck` | exit 0 | fix and rerun |
| `npm run complexity` | no violation printed (never trust the exit code alone) | fix and rerun |
| `env $SWEEPS npm run coverage` | exit 0, 90/90/90/90 | diagnose, then fix |
| `npm run docs:build` | exit 0 | fix and rerun |
| `npm run codeql` | exit 0 | fix the finding |
| `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/tools/vectors/` | empty | stop 1 |

```bash
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
```

Baseline at planning (`ab727f15`): format, typecheck and complexity clean; coverage 1,266 files, 52,327 passed, 92 skipped,
98.88 / 97.04 / 98.67 / 98.92 (statements / branches / functions / lines), 200 s. Start coverage, `docs:build` and `codeql`
detached (`nohup nice -n 10 bash -c '…; echo "exit $?"'`), poll in the foreground for at most 9 minutes at a time, and never
end a turn while one runs. Above load 12, wait.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The one to watch is stop 3: an assertion outside [assertions.md](assertions.md).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Shared helpers: absent refs, name tables, comparator, class filter | T1, T2 | — | [x] |
| [2](batch-2/overview.md) | Test files: filters, detectors, pins, titles | T3-T6 | 1 | [x] |
| [3](batch-3/overview.md) | Gates, close-out, squash | T7 | 2 | [x] |

## Execution model

Recommended executor: `fable`; no subagents, since T1 edits most files that T3 and T4 edit again. About 2 h 30 min: T1 25,
T2 15, T3 25, T4 25, T5 10, T6 10, T7 40 minutes.

## Landing

Subject: `test(layered): remove the detectors of unported arms` (wording is push-forward, ≤ 72 characters). Body: the arms
were wired and the detectors stayed; three filters still left 82 rows out of their class tests; a lost ref now fails.
Footer: `Refs: #206` and `Subsumes: #197 #198`; no attribution lines (queue rule). Tag `staging-detectors/pre-squash`, run
`git reset --soft <base>`, then one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [assertions.md](assertions.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-12)

- **Tasks:** 7 of 7 done. Nothing is blocked and no `needs-ruling` was filed.
- **Result:** the detectors are gone, and the 82 rows that three filters left out replay in the files that own them. None failed.
  `src/alg/layered` and `test/helpers` ran 24,633 tests before and 24,666 after, with 13 and 12 skipped.
- **Decisions:** D1-D6 followed as written. For review: four guards inside local test factories went with those factories (D4;
  journal, T7 "Assertion check"), and two titles outside the brief's lists were reworded (T4).
- **Gates:** 1-7 green on the final tree. The first coverage run failed two wall-clock budgets under load from other queues; the
  first clean CodeQL run found four unused imports left by T1, now removed.
- **Follow-up:** #221.
