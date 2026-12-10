<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.topdownpacking (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.topdownpacking/` (Java paths are relative to it, at `8bca22f4`) against
`src/alg/topdownpacking/` (TS paths are relative to it). TSV rows: **20**. Each row was classified by the declared Java
types (D2).

Per verdict (`check_cov.py`): already Int32 14, kept 6 (sum 20). Nothing converted.

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `LeftRightTopDownNodePlacer.ts:53,57,139,141,145,151` | `LeftRightTopDownNodePlacer.java:60,63,142,144,147,151` | `cols * cols - cols`, `cols - 1`, `rows - 1` (two operations on lines 60 and 144) | already Int32 | `Int32.mul`, `Int32.sub` |
| 2 | `LeftRightTopDownNodePlacer.ts:112,120` | `LeftRightTopDownNodePlacer.java:98,106` | `currentCol += 1`; `currentRow += 1` | already Int32 | `Int32.add` |
| 3 | `BottomRowEqualWhitespaceEliminator.ts:70,78,106,109` | `BottomRowEqualWhitespaceEliminator.java:58,65,81,84` | `--lastIndex`, `lastIndex + 1`, `col.size() - 1`, `col.size() + 1` | already Int32 | `Int32.sub` / `Int32.add` |
| 4 | `BottomRowEqualWhitespaceEliminator.ts:64,81,113` | `BottomRowEqualWhitespaceEliminator.java:52,68,88` | `i++`, `j++` in `for` headers | kept | loop indices below `getRows()` and `lastIndex` |
| 5 | `GridElkNode.ts:119,144,146` | `GridElkNode.java:112,145,147` | `i++`, `j++` in `for` headers | kept | loop indices below `rows` and `cols` |
