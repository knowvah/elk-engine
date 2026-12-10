<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.vertiflex (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.vertiflex/` (Java paths are relative to it, at `8bca22f4`) against
`src/alg/vertiflex/` (TS paths are relative to it). TSV rows: **57**. Each row was classified by the declared Java types
(D2). The bundle has no `int` accumulator: every `int` is a loop index, a position in the children list of one node, or
the size of that list. All rows are kept; the bundle has no `Int32` call. `RelativeXPlacer.java` is spread over seven TS
files, and the TS lines below are those of the matching statement.

Per verdict (`check_cov.py`): kept 57 (sum 57).

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `p3absolute/AbsoluteXPlacer.ts:72,117`; `p1yplacement/NodeYPlacer.ts:63` | `p3absolute/AbsoluteXPlacer.java:54,66`; `p1yplacement/NodeYPlacer.java:65` | `i++` in `for` headers | kept | loop index over the outgoing edges of one node (the port uses an explicit stack frame `frame.i++`) |
| 2 | `VertiFlexLayoutProvider.ts:72` | `VertiFlexLayoutProvider.java:87` | `count += 1` | kept | numbers the `graph.getChildren()` nodes, one per element of one list (the model order) |
| 3 | `p2relative/RelativeXPlacer.ts:106,143,144,180,189,190` | `p2relative/RelativeXPlacer.java:164,174,175` | `i++`, `children.size() - 1`, `i + 1` | kept | loop indices and neighbour index inside `children` |
| 4 | `p2relative/RelativeXPlacerStraightSteps.ts:37,42` | `p2relative/RelativeXPlacer.java:189,193` | `pos += 1`; `pos - 1` (twice on line 193) | kept | `pos` indexes `children` and the `while` is guarded by `pos < children.size()` |
| 5 | `p2relative/RelativeXPlacerStraightSteps.ts:58,59,90,91` | `p2relative/RelativeXPlacer.java:205,206,229,230` | `i++`, `i + 1`, `maxDepthStartPos + 1`, `j++`, `pos - 1` | kept | loop indices into `children`; `maxDepthStartPos < children.size()` |
| 6 | `p2relative/RelativeXPlacerStraightSteps.ts:124,125,161,163` | `p2relative/RelativeXPlacer.java:198,199,267,270` | `children.size() - 1` | kept | index of the last child |
| 7 | `p2relative/RelativeXPlacerBentSteps.ts:23,24` | `p2relative/RelativeXPlacer.java:320` | `children.size() - 1` (twice) | kept | index of the last child |
| 8 | `p2relative/RelativeXPlacer.ts:106,180`; `p2relative/RelativeXPlacerBentSteps.ts:62` | `p2relative/RelativeXPlacer.java:305,315,316,333` | `i++`, `children.size() - 1`, `i + 1` | kept | loop indices and neighbour index inside `children` |
| 9 | `p2relative/RelativeXPlacerBentSteps.ts:55,66,90,95,99` | `p2relative/RelativeXPlacer.java:331,337,346,349,353` | `childrenSize - 1`, `a++`, `i--`, `a--` | kept | `childrenSize` is `children.size()`; `i`, `a` index `children` and stay in `[-1, childrenSize]` |
| 10 | `p2relative/RelativeXPlacerBentSteps.ts:129,131,140` | `p2relative/RelativeXPlacer.java:379,381,385` | `childrenSize - 1` | kept | index of the last child |
| 11 | `p2relative/RelativeXPlacerSorting.ts:29,32,34,35,37,38,65` | `p2relative/RelativeXPlacer.java:418,420,422,423,425,426,434` | `children.size() - 1`, `children.size() - 1 - i`, `i++` | kept | index from the end of `children`, with `i` below its size |
| 12 | `p2relative/RelativeXPlacerSorting.ts:83,84,133,149` | `p2relative/RelativeXPlacer.java:471,479,480,489,491,492` | `i++`, `finalIndexOfLeft + 1`, `original.size() - 1` | kept | `finalIndexOfLeft` is an index into `currentGroup` (`splitGroup`), and `i` indexes `original` |
| 13 | `p2relative/RelativeXPlacerSorting.ts:207,212` | `p2relative/RelativeXPlacer.java:540,546` | `i - 1`, `resultIndex + 1`, `j++` | kept | `resultIndex` is an index into `group`, between `-1` and `group.size() - 1` |
