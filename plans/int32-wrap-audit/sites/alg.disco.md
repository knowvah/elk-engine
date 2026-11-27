<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.disco (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.disco/` (Java paths are relative to it, at `8bca22f4`) against `src/alg/disco/`
(TS paths are relative to it). TSV rows: **26**. Each row was classified by the declared Java types (D2).

Per verdict (`check_cov.py`): already Int32 5, kept 21 (sum 26). Nothing converted: every unbounded `int` operation
(grid coordinates, low-resolution cell counts) is already `Int32`.

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `DisCoPolyominoCompactor.ts:198,199` | `DisCoPolyominoCompactor.java:252,253` | `poly.getX() - gridCrop.getFirst()`; `poly.getY() - gridCrop.getSecond()` | already Int32 | `Int32.sub` |
| 2 | `structures/DCPolyomino.ts:156` | `structures/DCPolyomino.java:171` | `fitTruncated++` | already Int32 | `Int32.add(fitTruncated, 1)` |
| 3 | `structures/DCPolyomino.ts:236,246` | `structures/DCPolyomino.java:252,261` | `pWidth - 1`; `pHeight - 1` | already Int32 | `Int32.sub` |
| 4 | `DisCoPolyominoCompactor.ts:164` | `DisCoPolyominoCompactor.java:220` | `id++` | kept | numbers the polyominoes of `polys` (a debug id), one per list element |
| 5 | `structures/DCPolyomino.ts:176,178` | `structures/DCPolyomino.java:190,192` | `y++`, `x++` in `for` headers | kept | loop indices below `pHeight` and `pWidth` |
| 6 | `graph/DCElement.ts:82,87,88` | `graph/DCElement.java:107,113,114` | `shape.size() * 2`; `i + 1`; `i += 2` | kept | length of the `coords` array (twice the size of one list) and indices into it |
| 7 | `transform/ElkGraphTransformerGeometry.ts:117` | `transform/ElkGraphTransformer.java:551` | `i++` in a `for` header | kept | loop index below `numberOfPoints` |
| 8 | `transform/ElkGraphTransformerGeometry.ts:148-159` | `transform/ElkGraphTransformer.java:574,577,586,589,592,601` | `ccwPoints.size() - 2`, `i += 2`, `i - 1`, `i + 1`, `i + 2`, `size() - 1` (the ccw and cw copies are one TS function) | kept | loop index and index arithmetic inside `ccwPoints` or `cwPoints` |
| 9 | `transform/ElkGraphTransformerGeometry.ts:181` | `transform/ElkGraphTransformer.java:604` | `cwMerged.size() - 1`; `i--` | kept | loop index inside `cwMerged` |
