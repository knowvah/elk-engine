<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: rewire the runners and prove it

## Context

T1 added `endLabelRuleListener`, `withEndLabelProcessorRule` and `layoutWithEndLabelRule`. Five runners still wrap a
whole layout in `withEndLabelRule`. The site table is in [decisions.md#d3](../decisions.md#d3), the evidence in
[#d4](../decisions.md#d4), and the triage in [#d5](../decisions.md#d5).

## Task

1. Rewire the five sites as D3 gives them. Unselected models keep their current path, with no controller added where
   there was none. Update each JSDoc. In `runRoutingPrefix`, name the entry with a constant
   (`END_LABEL_PREPROCESSOR`). If a constant with that value already exists in the replay helpers (for example
   `layered-pipeline-replay-names.ts`), import it instead of declaring a new one.
2. From `packages/elk-engine`, run the affected files:

   ```bash
   npx vitest run test/helpers src/alg/layered/LayeredLabelsVectors.test.ts src/alg/layered/LayeredCompoundTwins.test.ts \
     src/alg/layered/LayeredCompoundVectors.test.ts test/corpus/ts-layout-compare.test.ts
   ```

   Also run every other file that imports one of the five runners. Find them with `grep -rl` on the runner names
   under `src test`.
3. **D4.1 and D4.2.** From the root, run the full suite twice, with sweep dirs off, detached:
   - once with assertions on (the default);
   - once with `ELK_DEV_ASSERTIONS=off`.

   Journal the counts against the planning baseline (52,036 passed and 92 skipped) and against an off-mode base. Run
   the off-mode base on the T1 commit first if it was not journaled at mission start.
4. **D4.3.** From `packages/elk-engine`, run `npx vitest run test/corpus/labels-sweep.test.ts
   test/corpus/compound-sweep.test.ts test/corpus/loops-sweep.test.ts`, which uses the local `.<name>-sweep` dirs.
   Journal the pass counts.
5. **D4.1 and D4.4 corpus.** Run `npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/erl-after-off.json"` and
   the same with `--assertions on` (`erl-after-on.json`). Compare each with its base case by case on `category`,
   `detail` and `optionsOnly`, using a short throwaway script under `$TMPDIR`. Off must be identical (stop 3). For on,
   every difference goes to D5.
6. **D4.5 counts.** Use a temporary counter that is never committed, and journal the counts (R1).
7. **D5 triage** for each new `AssertionError`: the artifact, the oracle under `-ea`, and then R2 or a `follow-up`.
   The rows go into a named fallback id set. Re-run steps 2-5 for the touched runner.
8. Commit a temporary commit: `test(layered): scope the end-label rule in the runners` (temporary).

## Write-set

- `packages/elk-engine/test/helpers/layered-routing-replay-ops.ts`
- `packages/elk-engine/test/helpers/layered-compound-replay-run.ts`
- `packages/elk-engine/test/helpers/layered-labels-sweep.ts`
- `packages/elk-engine/test/helpers/layered-labels-replay-full.ts`
- `packages/elk-engine/tools/corpus/ts-layout-pipeline.ts`
- `plans/end-label-rule-scope/decision-journal.md` (append)

## Read-set

- `packages/elk-engine/test/helpers/unsized-end-labels.ts` (T1's result)
- The five sites: `layered-routing-replay-ops.ts:40-75`, `layered-compound-replay-run.ts:255-283`,
  `layered-labels-sweep.ts:80-98`, `layered-labels-replay-full.ts:108-125`, `tools/corpus/ts-layout-pipeline.ts:95-112`
- `plans/dev-assert-restore/decision-journal.md` rows T3 and T6 (the 572 split, and the 72 firing sweep cases)
- `plans/parity-worker-asserts/decision-journal.md` (how the corpus on/off runs were compared)

## Interface contracts

Inputs: T1's three exports. Outputs: none consumed by T3 beyond the journal's counts and outcomes.

## Acceptance criteria

- Given the rewired runners, when the full suite runs with `ELK_DEV_ASSERTIONS=off`, then its counts equal the
  off-mode base.
- Given the rewired runners, when the full suite runs with assertions on, then it is green, and the 176 tests that
  reach `:377` still pass.
- Given the corpus, when the off-run is compared with `erl-base-off.json`, then no case differs.
- Given the corpus, when the on-run is compared with `erl-base-on.json`, then any case that differs has a D5 outcome
  (R2 or `follow-up`) and a fallback row.
- Given the labels, compound and loops sweep suites, when they run with assertions on, then they pass.

## Quality bar

- Typecheck, prettier and `npx tsx tools/complexity/check.ts test/helpers tools/corpus` are clean.
- No expected value changes (stop 4). Nothing under `src/` changes (stop 1).

## Observability

N/A: no new observable operations (test harness).

## Rollback

Reversible: the change is test helpers and one tool file, and a revert of the commit undoes it.
