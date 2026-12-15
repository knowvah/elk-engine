<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: radial track (R-LEAF, R-POLAR, R-RCOMP, R-WCOMP)

**Agent:** `claude` (opus). **Budget:** 90 min from spawn (stop 7). **Configurations:** four options × path and
caterpillar.

## Context

Planning probes on the base (path, 2,000 on `--stack-size=190`, about 10,000 on the default stack) overflowed in:

- `getNumberOfLeaves` (R-LEAF);
- `setIDForNodes` (R-POLAR);
- `RadialCompaction.contract` (R-RCOMP);
- `AnnulusWedgeCompaction.contractWedge` (R-WCOMP).

`findRootOfNode` was not named. `PolarCoordinateSorter.sort` calls it once per sorter instance, on the first list it
sorts, so it is likely `not needed`. Convert it only if a probe names it.

## Task

Run the batch-2 loop ([overview](overview.md#the-loop-t2-t3-t4)) for the eight configurations. Site notes:

- `getNumberOfLeaves` (`RadialUtil.java:128-139`): a value-returning walk. Each frame holds the node, its successors
  list (`getSuccessors` returns a fresh list per call; say so) and `leafs`. Fold `leafs += child` in successor order. A
  leaf returns 1.
- `setIDForNodes` (`PolarCoordinateSorter.java:68-91`): one frame per call, holding `nodes`, the position, `id` and
  `nextLayerId`. The steps before the call stay before the push: `ORDER_ID` with `id++`, `getSuccessors`, `atan2`, and
  the sort by quadrant. The child's return value becomes `nextLayerId`, and the frame returns `id`. The `sort`
  comparators are unchanged.
- `contract` (`RadialCompaction.java:63-83`) and `contractWedge` (`AnnulusWedgeCompaction.java:97-120`): tail calls, so
  each becomes a loop over its arguments. In `contract`, `lastRadius` is set before the next level, as the Java does. In
  `contractWedge`, the arguments (`currentRadiusNodes` as the next `predecessors`) shift per iteration. Count iterations
  for D7. `RadialCompaction.contract` is public: its signature stays.
- `findRootOfNode`, if named: a tail call, so a loop up `getTreeParent`. A cyclic parent chain is an endless input; test
  it.
- Endless input: a cyclic successor structure that passes `findRoot` (two radial sweep cases throw `StackOverflowError`,
  for example `retarget/radial/default/tests/layered/transform_direction/example`). Assert that port and twin both throw
  `RangeError`, where the site can loop.
- Twin effects: positions as raw bits, `ORDER_ID` per node, return values, `lastRadius`, and the order of
  `contractLayer`/`moveNode` calls (wrap the prototype in the test).

## Read-set

- The four site files and their Java; `src/alg/radial/p1position/wedge/AnnulusWedgeByLeafs.ts`.
- `src/alg/radial/intermediate/overlaps/RadiusExtensionOverlapRemoval.explicit-stack.test.ts` (tail-call loop pattern)
  and `src/alg/radial/p1position/wedge/AnnulusWedgeByNodeSpace.explicit-stack.test.ts` (sum pattern).
- `test/helpers/radial-tree-fixtures.ts`, `test/helpers/radial-replay-*.ts`.
- `src/alg/radial/RadialVectors.test.ts` and `RadialExtraVectors.test.ts` (read only).

## Write-set

Under `packages/elk-engine/`:

- `src/alg/radial/RadialUtil.ts` and the new `RadialUtil.explicit-stack.test.ts`;
- `src/alg/radial/sorting/PolarCoordinateSorter.ts` and the new `PolarCoordinateSorter.explicit-stack.test.ts`;
- `src/alg/radial/intermediate/compaction/RadialCompaction.ts`, `AnnulusWedgeCompaction.ts` and a new
  `*.explicit-stack.test.ts` for each;
- `test/helpers/radial-tree-fixtures.ts` (additive builders only).

## Acceptance criteria

- Given each converted site, when its explicit-stack test runs, then port and twin agree on every effect over at least
  60 seeded trees, and the 15,000-deep case completes (red before the change).
- Given a site that can loop on a cyclic input, when given one, then port and twin both throw `RangeError`.
- Given the eight radial configurations at `D_oracle`, when probed on the default stack, then all are `ok`.
- Given `npx vitest run packages/elk-engine/src/alg/radial`, when the track ends, then every landed test passes
  unchanged.

**Observability:** N/A. **Rollback:** Reversible.
