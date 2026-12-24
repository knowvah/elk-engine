<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: graph wrapping

**PRs:** #1245, #1267. **Decisions:** D4.2, D6, D7. **Common rules:** [overview.md](overview.md#rules).

| Java | Port site (`src/alg/layered/intermediate/wrapping/`) |
| ---- | --------- |
| `GraphStats.java`: `isCutAllowedForWrapping`, `isCutAllowedForMultiEdge`, `isLabelLayer`, `isCutAllowed(layer, previousLayer)` | `GraphStats.ts` |
| `ARDCutIndexHeuristic.java`: nearest legal unused cut | `ARDCutIndexHeuristic.ts` |
| `MSDCutIndexHeuristic.java`: extra condition | `MSDCutIndexHeuristic.ts` |
| `BreakingPointInserter.java`: `removeLabelAdjacentCuts`; `improveCuts` takes the stats and skips illegal indexes | `BreakingPointInserter.ts` |
| `SingleEdgeGraphWrapper.java`: `validifyIndexesLookingBack` | `SingleEdgeGraphWrapper.ts` |

The later upstream change to `GraphStats.java` (#1289, long edge dummies) is **not** in this pin.

## Acceptance criteria

- Given `GraphStatsTest`, `GraphWrappingCutIndexTest` and `LookBackValidifyTest`, when run after the port, then they pass.
- Given a target below `validCuts[iIdx]`, when `LOOK_BACK` runs, then `validCuts[iIdx]` is selected and never the `-inf` sentinel.
- Given the wrapping rows of `layered-loops.json` and `LayeredNullUnboxingDirect.test.ts`, when run, then they pass; a null cut that
  now fails at another statement is a D4.2 entry.
- Given the seeded `twin` tests of both heuristics, when run, then their red seeds are listed with old and new cuts (D4.2).

## Observability / rollback

N/A: no new observable operations. Reversible.
