<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.mrtree (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.mrtree/` (Java paths are relative to it, at `8bca22f4`) against `src/alg/mrtree/`
(TS paths are relative to it). TSV rows: **103**. Each row was classified by the declared Java types (D2).

Per verdict (`check_cov.py`): already Int32 8, converted (no seam) 8, kept 85, no port site 2 (sum 103).

## Converted

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `p4route/EdgeRouterSpecialEdges.ts:324,330` | `p4route/EdgeRouter.java:268,273,278,283` | `sideOneEdges++`, `sideTwoEdges++` (the horizontal and vertical copies are one TS function) | converted (no seam) | `Int32.add(…, 1)`: the counters add one per (edge, intermediate level) pair of every multi-level edge, so they are not bounded by one collection. No seam: only `avoidOverlapSpecialEdges` is exported, so a test needs a layout run |
| 2 | `p4route/EdgeRouterSpecialEdges.ts:363,369` | `p4route/EdgeRouter.java:317,322,332,337` | `final int finalSideTwoEdges = ++sideTwoEdges`; `final int finalSideOneEdges = ++sideOneEdges` | converted (no seam) | statement `sides.x = Int32.add(sides.x, 1)` and then the local takes the new value (pre-increment value semantics kept); the counters are seeded from row 1's; the function is private to the module |

## Already Int32

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 3 | `p2order/OrderBalanceSortTEdgeTargetProperty.ts:29` | `p2order/OrderBalance.java:229` | `t2…getProperty(property) - t1…getProperty(property)` | already Int32 | `Int32.sub` |
| 4 | `intermediate/FanProcessor.ts:70,176,187` | `intermediate/FanProcessor.java:72,129,138` | `1 + (gloDescMap.get(key) …)`, `locFanMap.get(key) + 1`, `locEntry.getValue() + gloValue` | already Int32 | `add` from `Int32` at every site |
| 5 | `intermediate/DirectionProcessor.ts:31,41` | `intermediate/DirectionProcessor.java:51,60` | `y *= -1`; `-y` | already Int32 | `Int32.mul`, `Int32.neg` |
| 6 | `ComponentsProcessor.ts:252,267` | `ComponentsProcessor.java:180,194` | `priority += node.getProperty(PRIORITY)`; `graph2…PRIORITY - graph1…PRIORITY` | already Int32 | `Int32.add`, `Int32.sub` |

## Kept bare

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 7 | `p2order/NodeOrderer.ts:155` | `p2order/NodeOrderer.java:128` | `firstOcc--` | kept | starts at `currentLevel.size()` and drops once per list element |
| 8 | `p2order/NodeOrderer.ts:121,127,192` | `p2order/NodeOrderer.java:144,150,180` | `pos++` | kept | one position per node of one level (`inners` plus `leaves` of `currentLevel`); `pos` is a local of each call |
| 9 | `p2order/NodeOrderer.ts:193` | `p2order/NodeOrderer.java:181` | `fillGap--` | kept | starts at the out-degree of one node and is guarded by `0 < fillGap` |
| 10 | `p2order/NodeOrderer.ts:226,254,260,267,275,282,303,310` | `p2order/NodeOrderer.java:220,226,230,238,245,255,262,270` | `i++`, `i--`, `sortedNodes.length - 1` | kept | loop indices into `inBoundNodes` or `sortedNodes` (`i--` follows a `remove(i)`) |
| 11 | `p2order/NodeOrderer.ts:270-282` | `p2order/NodeOrderer.java:233,234,241` | `j++`, `targetPos + j`, `targetPos - j` | kept | `targetPos` is in `[0, currentLevel.size())` (the `inBoundNodes` filter, `:150`) and the loop ends at the first free slot, so `j` is below the array length |
| 12 | `p2order/NodeOrderer.ts:294-296` | `p2order/NodeOrderer.java:252` | `-Integer.compare(…)` | kept | `Integer.compare` returns `-1`, `0` or `1` |
| 13 | `p2order/OrderBalance.ts:195,197` | `p2order/OrderBalance.java:185,187` | `indexEnd--`; `gaps--` | kept | guarded by `0 < indexEnd` and `0 < gaps`; `indexEnd` starts at `outgoing.size()` |
| 14 | `p1treeify/DFSTreeifyer.ts:74` | `p1treeify/DFSTreeifyer.java:94` | `node.id = id++` | kept | numbers the nodes of `tGraph.getNodes()`, which sizes `visited` |
| 15 | - | `MrTree.java:186` | `for (int i = 0; …; i++)` in the debug-mode log | no port site | the `// elkjs-exclude` debug block (`DEBUG_MODE` log of the slots) is not ported; `MrTree.ts:97` loops `for…of`; the index would be a list index anyway |
| 16 | `p4route/MultiLevelEdgeNodeNodeGap.ts:121,143,158-227` | `p4route/MultiLevelEdgeNodeNodeGap.java:120,126,132,138,144,183,189,195,201,215` | `i + 1`, `count + 1`, `i++` | kept | `i` indexes the `bendPoints` list and `count` is its size |
| 17 | `p4route/EdgeRouterShared.ts:47` | `p4route/EdgeRouter.java:131` | `bendPoints.size() - 2` | kept | index in one list |
| 18 | `p4route/EdgeRouterSpecialEdges.ts:107` | `p4route/EdgeRouter.java:169` | `max(TREE_LEVEL) + 1` | kept | the tree depth of one graph; it sizes `outsPerLevel`/`insPerLevel`, so it is an array length |
| 19 | - | `p4route/EdgeRouter.java:174` | `for (int i = 0; i < maxLevel; i++)` zeroing the two arrays | no port site | the port allocates with `new Array(maxLevel).fill(0)` (`EdgeRouterSpecialEdges.ts:114-115`); there is no loop |
| 20 | `p4route/EdgeRouterSpecialEdges.ts:85,88,218,219` | `p4route/EdgeRouter.java:183,186,195,196,222,223` | `targetLevel - sourceLevel`, `sourceLevel + 1`, `curLevel++`, `i++`, `curLevel - sourceLevel` | kept | `TREE_LEVEL` values are tree depths set by `LevelProcessor`, bounded by the node count of one graph; `i` indexes `nextLevelNodes` |
| 21 | `p4route/EdgeRouterSpecialEdges.ts:240,243,262,265,296` | `p4route/EdgeRouter.java:207,208,211,234,235,238,256` | `nextLevelNodes.size() - 1`, `i - 1` | kept | index or size arithmetic on one list |
| 22 | `p4route/EdgeRouterSpecialEdges.ts:127,128` | `p4route/EdgeRouter.java:291,292` | `outsPerLevel[sourceLevel]++`; `insPerLevel[targetLevel]++` | kept | one increment per distinct edge of the graph, so each is at most the edge count of one list |
| 23 | `p4route/EdgeRouterStartPoints.ts:40,49` | `p4route/EdgeRouter.java:409,419` | `i++`, `(i + 1) / (double) (num + 1)` | kept | `i` is an index into `outs` and `num` its size |
| 24 | `p4route/EdgeRouterEndPoints.ts:57,58` | `p4route/EdgeRouter.java:476,477` | `i++`, `(1 + i) / (double) (num + 1)` | kept | `i` is an index into `ins` and `num` its size |
| 25 | `p4route/EdgeRouterCyrusBeck.ts:45,47,193,196` | `p4route/EdgeRouter.java:613,615,682,685` | `bends.size() - 1`, `i++`, `i + 1`, `j++`, `j - 1` | kept | indices into `bends` and `pclips`, bounded by their sizes |
| 26 | `p4route/EdgeRouterCyrusBeck.ts:14,55` | `p4route/EdgeRouter.java:698` | `i += 2 * 2 * 2 * 2 * 2` and its four constant products | kept | the products are the constant 32 (`SEGMENT_JUMP`); `i` is an index into `bends` (`i < size - 1`), so `i + 32` cannot reach `MAX_VALUE` |
| 27 | `TreeUtil.ts:83,115` | `TreeUtil.java:69,99` | `max(depth(x)) + 1`; `rootDistance(p, root) + 1` | kept | depth of a tree: bounded by its node count (and by the Java recursion depth) |
| 28 | `TreeUtil.ts:454` | `TreeUtil.java:410` | `d--` in `getLeftMost` | kept | guarded by `1 < d` |
| 29 | `ElkGraphImporter.ts:66` | `ElkGraphImporter.java:91` | `new TNode(index++, …)` | kept | numbers the nodes of one ELK graph, one per child node |
| 30 | `intermediate/CompactionProcessor.ts:243`; `intermediate/LevelCoordinatesProcessor.ts:25` | `intermediate/CompactionProcessor.java:195`; `intermediate/LevelCoordinatesProcessor.java:43` | `levels.size() - 1` | kept | size of one list; compared with `TREE_LEVEL` |
| 31 | `intermediate/FanProcessor.ts:150,152` | `intermediate/FanProcessor.java:110,112` | `formatRight(index++, digits)` | kept | numbers the nodes of one level (`index` is reset per parent) |
| 32 | `intermediate/FanProcessor.ts:173,175` | `intermediate/FanProcessor.java:126,128` | `id.length() - digits`, `i++`, `i + 1` | kept | loop index over the characters of an id string and a `substring` end |
| 33 | `intermediate/LevelProcessor.ts:72` | `intermediate/LevelProcessor.java:75` | `setLevel(nextLevel, level + 1)` | kept | `level` is the depth of a tree level; the Java recursion overflows the stack long before |
| 34 | `ComponentsProcessor.ts:110` | `ComponentsProcessor.java:110` | `node.id = id++` | kept | numbers the nodes of one component |
| 35 | `p3place/NodePlacer.ts:162` | `p3place/NodePlacer.java:160` | `firstWalk(…, level + 1)` | kept | tree depth, bounded by the node count |
| 36 | `p3place/NodePlacer.ts:244` | `p3place/NodePlacer.java:215` | `i++` in a `for` header | kept | loop index below `compareDepth` |
| 37 | `p3place/NodePlacer.ts:289` | `p3place/NodePlacer.java:235` | `leftSiblings++` | kept | counts the siblings of one node |
| 38 | `p3place/NodePlacer.ts:265` | `p3place/NodePlacer.java:262` | `compareDepth++` | kept | depth in the tree, bounded by the node count |
