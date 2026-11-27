<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.rectpacking (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.rectpacking/` (Java paths are relative to it, at `8bca22f4`) against
`src/alg/rectpacking/` (TS paths are relative to it). TSV rows: **48**. Each row was classified by the declared Java
types (D2). The bundle holds no `int` accumulator: every `int` is a row, stack, block or rectangle index, a list size, or a
countdown of an option. All rows are index arithmetic over one list, so all are kept; the bundle has no `Int32` call.

Per verdict (`check_cov.py`): kept 48 (sum 48).

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `RectPackingLayoutProvider.ts:149,152,160` | `RectPackingLayoutProvider.java:79,82,88` | `counter + 2`, `counter++` | kept | `counter` is an index into `rectangles`; the `while` guard is `counter + 2 < rectangles.size()` |
| 2 | `RectPackingLayoutProvider.ts:94` | `RectPackingLayoutProvider.java:99` | `priority--` | kept | `priority` starts at `rectangles.size()` and drops once per rectangle |
| 3 | `RectPackingLayoutProvider.ts:126` | `RectPackingLayoutProvider.java:124` | `slotIndex++` | kept | counts the processors of the `algorithm` list |
| 4 | `p1widthapproximation/AreaApproximation.ts:116,181` | `p1widthapproximation/AreaApproximation.java:80,151` | `rectangleIdx++` in a `for` header; `candidates.size() - 1` | kept | loop index below `rectangles.size()`; index of the last candidate |
| 5 | `util/BlockStack.ts:60,146` | `util/BlockStack.java:93,181` | `index++` | kept | position of a block in `blocks` (used as `index > 0` and a factor) |
| 6 | `util/RectRow.ts:56,71` | `util/RectRow.java:76,91` | `index++` | kept | position in `children` or `stacks` |
| 7 | `util/RectRow.ts:95,115` | `util/RectRow.java:103,106,123` | `stacks.size() - 1`, `children.size() - 1` | kept | index of the last element of one list |
| 8 | `util/BlockRow.ts:112` | `util/BlockRow.java:139` | `i++` | kept | position in the row's rectangles |
| 9 | `util/DrawingUtil.ts:50` | `util/DrawingUtil.java:68` | `index++` | kept | position in `rows` |
| 10 | `util/Block.ts:226,249,289,334` | `util/Block.java:278,290,354,392` | `row++`, `index++` | kept | row number and position inside the rows and children of one block |
| 11 | `util/Block.ts:144,161,439` | `util/Block.java:111,189,195,374,557` | `rows.size() - 1`, `children.size() - 1` | kept | index of the last row, or the child count minus one, widened to `double` afterwards |
| 12 | `p2packing/Compaction.ts:56,262,264` | `p2packing/Compaction.java:58,214,216` | `rowIdx + 1`, `getNumberOfAssignedBlocks() - 1`, `blockId + 1` | kept | indices into `rows` and `blocks` of one row |
| 13 | `p2packing/Compaction.ts:68,118,172` | `p2packing/Compaction.java:68,76,136` | `blockId++` in a `for` header; `blockId--` | kept | loop index into one row's blocks, stepped back after a removal |
| 14 | `p2packing/CompactionPlacement.ts:140` | `p2packing/Compaction.java:391` | `rows.size() - 1` | kept | index of the last row |
| 15 | `p2packing/Compactor.ts:93,199` | `p2packing/Compactor.java:93,193` | `i++` in `for` headers | kept | loop indices below the children count |
| 16 | `p2packing/Compactor.ts:68` | `p2packing/Compactor.java:101` | `iterations--` | kept | inside `while (iterations > 1)`; it counts down from the `PACKING_COMPACTION_ITERATIONS` option and never goes below 1 |
| 17 | `p2packing/RowFillingAndCompaction.ts:95,137,142,143,156` | `p2packing/RowFillingAndCompaction.java:99,102,117,122,126,130` | `rowIdx++`, `rowIdx - 1`, `rowIdx--`, `rowIdx + 1` | kept | `rowIdx` indexes `rows`; the helper returns the stepped-back index |
| 18 | `p2packing/RowFillingAndCompaction.ts:197,201,209,210` | `p2packing/RowFillingAndCompaction.java:134,137,143,144` | `getStacks().size() - 1`, `getBlocks().size() - 1` | kept | index of the last stack or block |
| 19 | `p2packing/RowFillingAndCompaction.ts:245` | `p2packing/RowFillingAndCompaction.java:191` | `index++` | kept | position in the row's stacks |
| 20 | `intermediate/InteractiveNodeReorderer.ts:91` | `intermediate/InteractiveNodeReorderer.java:81` | `index++` | kept | numbers the `rectangles` list |
| 21 | `p3whitespaceelimination/RectangleExpansion.ts:38` | `p3whitespaceelimination/RectangleExpansion.java:54` | `index++` | kept | position in `rows` |
