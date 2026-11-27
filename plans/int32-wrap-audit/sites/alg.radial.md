<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.radial (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.radial/` (Java paths are relative to it, at `8bca22f4`) against `src/alg/radial/`
(TS paths are relative to it). TSV rows: **20**. Each row was classified by the declared Java types (D2).

Per verdict (`check_cov.py`): converted (no seam) 1, kept 19 (sum 20).

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `intermediate/optimization/CrossingMinimizationPosition.ts:30` | `intermediate/optimization/CrossingMinimizationPosition.java:45` | `crossings += 1` | converted (no seam) | `Int32.add(crossings, 1)`: counts the crossing pairs among the successors of the root, up to n(n-1)/2, so it is not bounded by the list size. No seam: `evaluate` needs a root with about 65,537 successors and 2^31 crossing pairs to wrap |
| 2 | `intermediate/optimization/CrossingMinimizationPosition.ts:26,27` | `intermediate/optimization/CrossingMinimizationPosition.java:42,43` | `k++`; `i++` in a `for` header | kept | `k` counts the elements of `nodes` visited; `i` is a loop index below `nodes.size()` |
| 3 | `RadialUtil.ts:115` | `RadialUtil.java:135` | `leafs += getNumberOfLeaves(child)` | kept | counts the leaves of one tree: at most the node count of the graph |
| 4 | `sorting/PolarCoordinateSorter.ts:55` | `sorting/PolarCoordinateSorter.java:72` | `setProperty(ORDER_ID, id++)` | kept | one id per node; `idOffset` is the count of nodes already numbered in earlier layers of the same tree |
| 5 | `p1position/EadesRadial.ts:64` | `p1position/EadesRadial.java:71` | `i++` in a `for` header | kept | loop index below `CIRCLE_DEGREES` (360) |
| 6 | `intermediate/overlaps/RadiusExtensionOverlapRemoval.ts:81` | `intermediate/overlaps/RadiusExtensionOverlapRemoval.java:87` | `index++` | kept | `index` is set to 1 and incremented once per call (a log label); it accumulates nothing |
| 7 | `intermediate/compaction/AnnulusWedgeCompaction.ts:62,63,65,66,135,184,192` | `intermediate/compaction/AnnulusWedgeCompaction.java:71,72,74,75,144,202,210` | `k++`, `i++`, `successors.size() - 1`, `i + 1`, `i - 1`, `layerNodes.size() - 1` | kept | loop indices and index arithmetic inside `successors` or `layerNodes` (`k` is bounded by 2) |
| 8 | `intermediate/compaction/AbstractRadiusExtensionCompaction.ts:148,150,151` | `intermediate/compaction/AbstractRadiusExtensionCompaction.java:168,169,170` | `i++`, `nodes.size() - 1`, `i + 1` | kept | loop index and index arithmetic inside `nodes` |
| 9 | `intermediate/rotation/AngleRotation.ts:40` | `intermediate/rotation/AngleRotation.java:37` | `root.getOutgoingEdges().size() - 1` | kept | index of the last element of one list |
