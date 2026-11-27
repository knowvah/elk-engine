<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.force (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.force/` (Java paths are relative to it, at `8bca22f4`) against `src/alg/force/`
(TS paths are relative to it). TSV rows: **17**. Each row was classified by the declared Java types (D2).

Per verdict (`check_cov.py`): already Int32 4, kept 13 (sum 17). Nothing converted: the group's unbounded `int` sums were
wrapped before this audit.

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `graph/FGraph.ts:90,110` | `graph/FGraph.java:103,120` | `adjacency[a][b] + adjacency[b][a]`; `adjacency[s][t] += edge.getProperty(PRIORITY)` | already Int32 | `Int32.add` (adjacency weights are sums of user priorities) |
| 2 | `ComponentsProcessor.ts:257,276` | `ComponentsProcessor.java:182,197` | `priority += node.getProperty(PRIORITY)`; `graph2…PRIORITY - graph1…PRIORITY` | already Int32 | `Int32.add`, `Int32.sub` |
| 3 | `graph/FEdge.ts:139` | `graph/FEdge.java:154` | `1 / (double) (count + 1)` | kept | `count` is `bendpoints.size()` (`:150`) |
| 4 | `graph/FNode.ts:90` | `graph/FNode.java:126` | `depth++` | kept | depth of a node in the compound hierarchy, bounded by the node count |
| 5 | `model/AbstractForceModel.ts:63` | `model/AbstractForceModel.java:80` | `i++` in a `for` header | kept | loop index below `count` (the `REPULSIVE_POWER` bend point count of one edge, in `initialize`) |
| 6 | `model/AbstractForceModel.ts:121` | `model/AbstractForceModel.java:139` | `iterations++` | kept | iteration counter of the layout loop: `EadesModel` stops at `count < maxIterations`; `FruchtermanReingoldModel` stops when `temperature`, which drops by `temperature / ITERATIONS` per round, reaches zero, so about `ITERATIONS` rounds, each an O(n^2) pass |
| 7 | `model/FruchtermanReingoldModel.ts:44` | `model/FruchtermanReingoldModel.java:60` | `area / (2 * n)` | kept | `n` is `graph.getNodes().size()`; `2 * n` is size arithmetic on one list (as the kept `2 * i + 1` rows of the crossing-count audit) |
| 8 | `ElkGraphImporter.ts:72` | `ElkGraphImporter.java:89` | `newNode.id = index++` | kept | numbers the child nodes of one ELK graph |
| 9 | `ComponentsProcessor.ts:92` | `ComponentsProcessor.java:83` | `node.id = id++` | kept | numbers the nodes of one component |
| 10 | `stress/StressMajorization.ts:90,91,203,205` | `stress/StressMajorization.java:95,96,200,202` | `++i`, `++j`, `i + 1` | kept | loop indices over the nodes of one graph |
| 11 | `stress/StressMajorization.ts:131` | `stress/StressMajorization.java:136` | `done(count++, …)` | kept | `done` returns true once `count >= iterationLimit` (`:190`), an `int`, so the increment never passes `MAX_VALUE` before the loop ends (the port's comment says the same) |
