<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the 18 rows and the two checks

## Context

In the two resizer runs the engine root has no `INCLUDE_CHILDREN` and holds one or two compound nodes that do. The engine makes one layered run
per level, so the tree of a stop starts at `root/c`, `root/cw` or `root/ch`, or holds `root` alone, and the flat run has no `CompoundGraphPreprocessor`,
which is what sets `crossHierarchyMap` (`CompoundGraphPreprocessor.java:116`). Decisions [D1](../decisions.md#d1-all-18-rows-land-with-the-test-changes-of-the-patch-as-they-are) to D3 apply.

## Task

Paths are relative to `packages/elk-engine/`; run the commands from the repository root.

1. `git apply plans/compound-models-rows/withheld/resizer-models-rows.patch`. It changes four files.
2. Red run: `npx vitest run` on the four files `CompoundGraphPreprocessorSections.test.ts`, `layered-compound-replay-ref.test.ts`,
   `LayeredCompoundVectors.test.ts` and `LayeredCompoundTwins.test.ts` with the old ref. Only the stop inventory should fail, for its three new
   ids (1 of 601 tests at planning). Journal it.
3. Record cold: `ELK_VECTORS_CACHE=off nice -n 10 bash packages/elk-engine/tools/vectors/layered-compound-vectors.sh <scratch dir>`. Check size and
   SHA-256 against [decisions.md](../decisions.md#measured-at-planning) item 2, and compare the rows with the committed ref by id. Then copy the file over
   `test/golden/refs/java/layered-compound.json`.
4. Correct the prose that the rows make false (D2):
   - `LayeredCompoundVectors.java:282`: the `sites` rows `resizerTopLevel*` and the two resizer runs of "Evidence models" have an engine root that is not
     the compound graph. In `:166`, the map is null at the stops of a flat run too.
   - `layered-compound-replay-ref.test.ts`: the titles "begins every models run at index 0 with the CompoundGraphPreprocessor on the root level" and
     "records the origin of each graph as an ELK reference and a map that is set after the first stop", and "The ref is 9 MB" (`:13`). Titles
     and comments only.
   - Read the patch's own header text once more against the rows: the run order is `c`, then `root`; and `cw`, `ch`, then `root`.
5. The header is a comment, but it is part of the recorder: record cold again and `cmp` with the ref.
6. Repeat a sample of the planning controls in a scratch copy or by an edit that you revert (D3), and journal the failing tests:
   the map set to null in `models/evidence/2-root/c-HierarchicalNodeResizingProcessor/resizerTopLevelChild`; an empty map in
   `models/evidence/4-root-LayerSweepCrossingMinimizer/resizerTopLevelChild`; the last graph dropped from
   `models/evidence/0-root-CompoundGraphPreprocessor/thickness`; and the EAST mutant at `HierarchicalNodeResizingProcessor.ts:184`.

## Write-set

`tools/vectors/LayeredCompoundVectors.java` (comment), `tools/vectors/LayeredCompoundVectors/LayeredCompoundVectorsFamilies.java`,
`test/golden/refs/java/layered-compound.json`, `src/alg/layered/compound/CompoundGraphPreprocessorSections.test.ts`,
`test/helpers/layered-compound-replay-ref.test.ts`, the journal.

## Read-set

The patch; `LayeredCompoundVectors.java:104-185` and `:268-284`; `layered-compound-replay-ref.test.ts:145-215` and `:360-385`;
`CompoundGraphPreprocessorSections.test.ts:40-60` and `:124-140`.

## Interface output

The ref's bytes, its row counts, and the test counts of `LayeredCompoundVectors.test.ts` (587 at planning), used by T2.

## Acceptance criteria

- Given the new ref, when its rows are compared with the base by id, then 567 are identical and in order, and the 18 new rows stand between
  `models/evidence/5-root-CompoundGraphPostprocessor/thickness` and the first `scenarios` row.
- Given the new ref, when `LayeredCompoundVectors.test.ts` runs, then all 18 rows replay at the AD-4 bar.
- Given the changed checks, when a control of step 6 runs, then the check it aims at fails and names the row.
- Given `git diff <base>` of the two test files, then every changed assertion is one the patch changes, and the rest is titles and comments.

## Quality bar

- `npx prettier --check` on the two test files, `npm run typecheck`, and
  `npx vitest run packages/elk-engine/src/alg/layered packages/elk-engine/test/helpers packages/elk-engine/test/architecture packages/elk-engine/test/vectors packages/elk-engine/test/golden/vector-ref-stamps.test.ts`
  are green (without the last file: 25,259 passed, 12 skipped at planning).
- Commit: `test(layered): record the resizer runs of the compound ref`.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
