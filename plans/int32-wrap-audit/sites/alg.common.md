<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.common (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.common/` (Java paths are relative to it, at `8bca22f4`) against `src/alg/common/`
(TS paths are relative to it). TSV rows: **222** (javac Tree enumeration of `+ - *`, `+= -= *=`, `++ -- unary -`
with integral type). Each row was classified by the declared Java types (D2).

Per verdict (`check_cov.py`): already Int32 141, converted (no seam) 13 (modCount 10 Java rows, SVGImage 1, the two negations of the simplex 2), kept 67, no port site 1 (sum 222).

## networksimplex

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `networksimplex/NGraph.ts:60,105` | `networksimplex/NGraph.java:89,153` | `n.internalId = id++` | kept | numbers the nodes of `nodes`, one graph's node list |
| 2 | `networksimplex/NGraph.ts:112,139,141` | `networksimplex/NGraph.java:160,177,178` | `incident[…] += …size()`, `layer[…] + 1`, `incident[…]--` | already Int32 | `Int32.add`/`Int32.sub` at those lines |
| 3 | - | `networksimplex/NNode.java:112` | `allEdges.ensureCapacity(incomingEdges.size() + outgoingEdges.size())` | no port site | the port's `getConnectedEdges` (`NNode.ts:49-58`) fills a JS array with `push(...a, ...b)`; there is no capacity call and no addition |
| 4 | `networksimplex/NNodeChangeAwareArrayList.ts:45,51,66,73,91,101,109,115,142` | `networksimplex/NNode.java:235,241,252,258,266,275,282,293,299,305` | `modCount++` (10 Java sites; `removeAll` and `retainAll` share `#retain` in the port) | converted (no seam) | `Int32.add(modCount, 1)`: `modCount` counts every structural mutation of the list over its lifetime, not elements; it wraps after 2^32 mutations. No seam: the field is private and a wrap needs 2^31 calls |
| 5 | `networksimplex/NetworkSimplex.ts:87,97` | `networksimplex/NetworkSimplex.java:217,227` | `node.internalId = index++`; `edge.internalId = counter++` | kept | numbers the nodes of `graph.nodes` and the edges of the lists built from them |
| 6 | `networksimplex/NetworkSimplex.ts:148` | `networksimplex/NetworkSimplex.java:304` | `iter++` | kept | guarded by `iter < iterationLimit`, so `iter + 1 <= iterationLimit <= MAX_VALUE` |
| 7 | `networksimplex/NetworkSimplexSubtrees.ts:69,72`; `NetworkSimplexPivot.ts:24,32,62,68`; `NetworkSimplexTree.ts:18,27,28,54,119`; `NetworkSimplexCutValues.ts:184`; `NetworkSimplexNormalize.ts:20,53,55,63,89,90` | `networksimplex/NetworkSimplex.java:387,390,422,430,458,467,468,492,532,561,762,800,806,837,839,875` | layer arithmetic: `placed.layer ± edge.delta`, `target.layer - source.layer - edge.delta`, `node.layer += slack`, `incident[…]--`, `highest - lowest + 1`, `node.layer -= lowest`, `node.layer - range.getFirst() + 1`, `node.layer + range.getSecond()` | already Int32 | every one is `Int32.add`/`Int32.sub` (layer values and deltas are unbounded `int`) |
| 8 | `networksimplex/NetworkSimplexNormalize.ts:63` | `networksimplex/NetworkSimplex.java:847` | `filling[layerID++] += nodeCntInLayer` (the `+=` operation of the line) | already Int32 | `Int32.add(filling[layerID], nodeCntInLayer)`; the `layerID++` of the same line is row 12 |
| 9 | `networksimplex/NetworkSimplexPivot.ts:26,64` | `networksimplex/NetworkSimplex.java:424,802` | `slack = -slack`; `delta = -delta` | converted (no seam) | `Int32.neg` (T6). The operand is the difference of layer values that row 7 already wraps; it is `>= 0` only while the layering is feasible, which is the invariant an overflow breaks, so it can be `MIN_VALUE` (D2: an unbounded accumulator). No seam: `feasibleTree` and `exchange` work on the private state of one simplex run |
| 10 | `networksimplex/NetworkSimplexTree.ts:102` | `networksimplex/NetworkSimplex.java:530,537` | `nodeCount += tightTreeDFS(opposite)` | kept | counts the nodes of the tight tree, compared with `graph.nodes.size()` by `feasibleTree`'s `while` loop: bounded by one graph's node count |
| 11 | `networksimplex/NetworkSimplexTree.ts:159`; `NetworkSimplexCutValues.ts:69` | `networksimplex/NetworkSimplex.java:595,657` | `postOrder++`; `treeEdgeCount++` | kept | post-order numbers of the nodes of one graph; tree edges incident on one node |
| 12 | `networksimplex/NetworkSimplexNormalize.ts:56,64,91,99,100` | `networksimplex/NetworkSimplex.java:840,847,876,883,884` | `filling[node.layer]++`/`--`, `layerID++` (of line 847), `i++` | kept | `filling` counts the nodes per layer (at most the node count) and is indexed by `layerID`, `i` and `node.layer`; `i < node.layer + range.getSecond()` bounds the loop |

## nodespacing

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 13 | `nodespacing/internal/algorithm/PortContextCreator.ts:42` | `nodespacing/internal/algorithm/PortContextCreator.java:55` | `port.setVolatileId(volatileId++)` | kept | `volatileId` (`:48`) starts at 0 per node context and counts that node's ports |
| 14 | `nodespacing/internal/algorithm/PortPlacementCalculator.ts:305,308,350,360` | `nodespacing/internal/algorithm/PortPlacementCalculator.java:147,152,183,192,323,328,359,368` | `nodeContext.portContexts.get(portSide).size() ± 1` | kept | the size of one port list, plus or minus one; a list cannot be near `MAX_VALUE` |
| 15 | `nodespacing/cellsystem/StripContainerCell.ts:102,108,128,134` | `nodespacing/cellsystem/StripContainerCell.java:131,137,163,169` | `activeCells++`; `activeCells - 1` | kept | counts the non-empty cells of one strip, an array of three cells |
| 16 | `nodespacing/cellsystem/GridContainerCell.ts:321,327` | `nodespacing/cellsystem/GridContainerCell.java:390,396` | `activeComponents++`; `activeComponents - 1` | kept | counts the active areas of one row or column, at most `ContainerArea.values().length` (3) |
| 17 | `nodespacing/cellsystem/GridContainerCell.ts:257,297,383,390` | `nodespacing/cellsystem/GridContainerCell.java:322,365,459,469` | `rowIndex++`, `column++`, `row++` in `for` headers | kept | loop indices bounded by the constant 3 |

## top level and utils

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 18 | `TEdge.ts:44` | `TEdge.java:56` | `Objects.hashCode(u) + Objects.hashCode(v)` | already Int32 | `int32Add` |
| 19 | `TTriangle.ts:101` | `TTriangle.java:119` | `Objects.hashCode(a) + Objects.hashCode(b) + Objects.hashCode(c)` | already Int32 | nested `int32Add`, left to right |
| 20 | `RectilinearConvexHull.ts:71` | `RectilinearConvexHull.java:291` | `return -val` | kept | `val` is `1` or `-1` (`:286`) |
| 21 | `utils/SVGImage.ts:311` | `utils/SVGImage.java:295` | `index++` in `isave` | converted (no seam) | `Int32.add(index, 1)`: counts every `isave` call over the image's lifetime; no seam: private field, a wrap needs 2^31 calls |

## polyomino

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 22 | `polyomino/structures/Polyominoes.ts:40,41,48,49,54,55` | `polyomino/structures/Polyominoes.java:67,68,75,76,81,82` | `gridWidth += poly.getWidth()`, `gridHeight += …`, `gridWidth *= 2`, `gridHeight *= 2` | already Int32 | `Int32.add` / `Int32.mul` |
| 23 | `polyomino/structures/TwoBitGrid.ts:115,121,124` | `polyomino/structures/TwoBitGrid.java:144,150,153` | `x++`, `y++` in `for` headers | kept | loop indices below `xSize`/`ySize` |
| 24 | `polyomino/structures/TwoBitGrid.ts:129` | `polyomino/structures/TwoBitGrid.java:165` | `output.length() - 1` | kept | index into the string just built; a string length is at least 1 here |
| 25 | `polyomino/structures/TwoBitGrid.ts:203` | `polyomino/structures/TwoBitGrid.java:242` | `return num + 1` in `incModTen` | kept | guarded by `num > 8 -> 0`, so `num <= 8` and the result is at most 9 |
| 26 | `polyomino/structures/PlanarGrid.ts:36,37,321,322` | `polyomino/structures/PlanarGrid.java:57,58,408,409` | `width - 1`, `height - 1` | already Int32 | `Int32.sub` inside `Int32.shr` |
| 27 | `polyomino/structures/PlanarGrid.ts:51,60,69,79,80,328,337,346` | `polyomino/structures/PlanarGrid.java:78,98,118,137,138,424,443,462` | `x + xCenter`, `y + yCenter`, `xt += xCenter`, `yt += yCenter` | already Int32 | `Int32.add` |
| 28 | `polyomino/structures/PlanarGrid.ts:102,104,139-142,182,184,205,206,268,269` | `polyomino/structures/PlanarGrid.java:158,160,194-197,238,240,277,278,321,322` | `x - other.getCenterX() + xOffset`, `leftX + other.getWidth()`, `topY + other.getHeight()`, `this.xCenter - other.getCenterX() + xOffset`, `maxX - minX + 1`, `maxY - minY + 1` (two operations per line) | already Int32 | nested `Int32.add(Int32.sub(…), …)` |
| 29 | `polyomino/structures/PlanarGrid.ts:145,146,150-156,222,226-229,234-237,241` | `polyomino/structures/PlanarGrid.java:201,205,208,209,212,283,286,287,290,291,294` | `leftX + ext.getSecond()`, `topY - 1`, `getWidth() - 1`, `other.getX() + ext.getThird()`, `other.getY() - 1`, and the like (`Integer` operands unboxed) | already Int32 | `Int32.add`/`Int32.sub` at every operation |
| 30 | `polyomino/structures/PlanarGrid.ts:101,103,181,183,258,259,281,282,298,299` | `polyomino/structures/PlanarGrid.java:157,159,237,239,311,312,344,345,372,373` | `x++`, `y++`, `++xi`, `++yi`, `yi++`, `xi++` in `for` headers | kept | loop indices below the grid dimensions or the given bounds |
| 31 | `polyomino/SuccessorManhattan.ts:23-47` | `polyomino/SuccessorManhattan.java:66,70,73,74,77,78,81,82,84,85` | `newY -= 1`, `newY -= 2`, `newX ± 1`, `newY ± 1` | already Int32 | `Int32.add`/`Int32.sub` |
| 32 | `polyomino/SuccessorMaxNormWindingInMathPosSense.ts:15-24` | `polyomino/SuccessorMaxNormWindingInMathPosSense.java:80,81,84,86,87,90` | `-cost`, `x ± 1`, `y ± 1` | already Int32 | `Int32.neg`, `Int32.add`, `Int32.sub` |
| 33 | `polyomino/SuccessorLineByLine.ts:12-23` | `polyomino/SuccessorLineByLine.java:80,82,83,88,90,92` | `-x - 1`, `-x`, `-y`, `y + 1`, `x + 1` | already Int32 | `Int32.neg`/`Int32.sub`/`Int32.add` |
| 34 | `polyomino/SuccessorJitter.ts:20-32` | `polyomino/SuccessorJitter.java:87,89,93,96` | `y - 1`, `-cost`, `newX++`, `-y` | already Int32 | `Int32.sub`, `Int32.neg`, `Int32.add` |
| 35 | `polyomino/PolyominoCompactorMinPerimeterComparator.ts:13,14` | `polyomino/PolyominoCompactor.java:155,156` | `o1.getWidth() + o1.getHeight()` and the same for `o2` | already Int32 | `Int32.add` |
| 36 | `polyomino/PolyominoCompactorMinPerimeterComparatorWithShape.ts:17,19,22,28,30,33` | `polyomino/PolyominoCompactor.java:179,181,184,190,192,195` | `width *= width`, `height *= height`, `width + height` | already Int32 | `Int32.mul`, `Int32.add` |
| 37 | `polyomino/ProfileFill.ts:30,31,42,55,68,81` | `polyomino/ProfileFill.java:59,67,75,83,92,93` | `xi++`, `yi++` in `for` headers | kept | loop indices below `width`/`height` |
| 38 | `polyomino/ProfileFill.ts:45,56,58,71,82,84` | `polyomino/ProfileFill.java:62,68,70,78,84,86` | `y++`, `height - 1`, `y--`, `x++`, `width - 1`, `x--` | kept | scan positions in `[-1, height]` / `[-1, width]` (`y < height`, `y >= 0` guards); `height - 1` is the index of the last row of the array |

## compaction/oned

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 39 | `compaction/oned/CNodeCNodeBuilder.ts`, `compaction/oned/CNode.ts:72` | `compaction/oned/CNode.java:85` | `2 * 2 * 2` | kept | a constant expression, 8 |
| 40 | `compaction/oned/ScanlineConstraintCalculatorConstraintsScanlineHandler.ts:52` | `compaction/oned/ScanlineConstraintCalculator.java:158` | `n.id = index++` | kept | numbers the nodes of `cGraph.cNodes`, which sizes `cand` |
| 41 | `compaction/oned/OneDimensionalCompactorConstraints.ts:34,35`; `compaction/oned/LongestPathCompaction.ts:127` | `compaction/oned/OneDimensionalCompactor.java:483,484`; `compaction/oned/LongestPathCompaction.java:113` | `outDegree++`, `outDegreeReal++`, `outDegree--` | kept | one increment per constraint object of a node outside the group; the count never exceeds the number of constraints that exist (it is not a count of pairs) |
