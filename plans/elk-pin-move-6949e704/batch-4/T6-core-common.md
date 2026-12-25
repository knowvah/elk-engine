<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: core and alg.common

**PRs:** #1252, #1265, #1269, #1254, #1247. **Decisions:** D6, D7. **Common rules:** [overview.md](overview.md#rules).

| Java | Port site |
| ---- | --------- |
| `RecursiveGraphLayoutEngine.java` (`sizeMinimum` for topdown children) | `src/core/RecursiveGraphLayoutEngineTopdown.ts` |
| `TopdownSizeApproximator.java` (minimum sizes in `LOOKAHEAD_LAYOUT` and `LAYOUT_NEXT_LEVEL`; the `else if` and the local `width`/`height`) | `src/core/options/TopdownSizeApproximator.ts` |
| `ElkMath.java` `shortestDistance` (new touching case before case 3) | `src/core/math/ElkMathGeometry.ts` |
| `BoxLayoutProvider.java` (`>=` in both asserts) | `src/core/util/BoxLayoutProviderGroup.ts`, restored as `devAssert` (D7) |
| `RectangleStripOverlapRemover.java` (`PriorityQueue`; `peek`/`poll`) | `src/alg/common/overlaps/RectangleStripOverlapRemover.ts` |
| `ScanlineOverlapCheck.java` (#1247) | already ported: only the "carried" comment in `src/alg/common/spore/ScanlineOverlapCheckHandler.ts` changes |

Note: `hasProperty(NODE_SIZE_MINIMUM)` guards two of the four reads; the others read the default. Keep the difference.

## Acceptance criteria

- Given `ElkMathTest`, `TouchingNodesTest`, `BoxLayoutProviderTest` and `Issue1250Test`, when run after the port, then they pass.
- Given two rectangles with the same right border, when `computeOverlaps` runs, then both are kept and both add overlaps.
- Given `topdownpacking.json`, `spore-layout.json` and `alg-common.json`, when replayed, then every row passes at the AD-4 bar.

## Observability / rollback

N/A: no new observable operations. Reversible.
