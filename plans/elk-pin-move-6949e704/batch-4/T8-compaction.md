<!-- SPDX-License-Identifier: EPL-2.0 -->

# T8: components compaction and post-compaction

**PRs:** #1253, #1255, #1271. **Decisions:** D4.2, D6, D7. **Common rules:** [overview.md](overview.md#rules).

| Java | Port site (`src/alg/layered/`) |
| ---- | --------- |
| `OneDimensionalComponentsCompaction.java`: `compactBothAxes`, `compactAxis`, `compactWithFinitePositions` (two), `hasRequiredSpacing` | `compaction/components/OneDimensionalComponentsCompaction.ts` (455 lines today; the 500-line limit may force a split file) |
| `LongestPathCompaction.java`: `CyclicConstraintsException`, processed count | `compaction/oned/algs/LongestPathCompaction.ts` and D6's new file |
| `ScanlineConstraintCalculator.java`: comparator tie on `id` | `compaction/oned/algs/ScanlineConstraintCalculatorConstraintsScanlineHandler.ts` |
| `ComponentsCompactor.java`: local compactor, `dummyNodes`, the catch with its cleanup | `components/ComponentsCompactor.ts` |
| `EdgeAwareScanlineConstraintCalculation.java`: the two `filter` calls | `intermediate/compaction/EdgeAwareScanlineConstraintCalculation.ts` |
| `ThresholdStrategy.java` (unchanged Java; D7) | `p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts` |

Order matters in `compactAxis`: the `&&` chain stops before a non-finite graph is transposed; the hulls list is sorted in place
and shared between axes; the cleanup in the catch runs before the offsets are set.

## Acceptance criteria

- Given `CompactionTest`, `Issue1249Test`, `Issue1251Test` and `PostCompactionExternalPortTest`, when run after the port, then they pass.
- Given a cyclic constraint graph, when `ComponentsCompactor.compact` runs, then the placement and size stay as they were and no
  temporary node or edge is left.
- Given the components and compaction rows of `layered-loops.json`, when replayed, then every row passes at the AD-4 bar.
- Given `ComponentsCompactorAnchored.test.ts`'s #148 block, when run, then each red test is listed with the new oracle's values (D4.2).

## Observability / rollback

N/A: no new observable operations. Reversible.
