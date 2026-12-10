<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.graphviz.dot (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.graphviz.dot/` (Java paths are relative to it, at `8bca22f4`: `src/org/eclipse/elk/alg/graphviz/dot/`
for the 12 `src` rows and `src-gen/org/eclipse/elk/alg/graphviz/dot/` for the 80 `src-gen` rows; a file name in the Java cell is
unique within the bundle) against `src/alg/graphviz/dot/` (TS paths are relative to it). TSV rows: **92** (12 `src` + 80
`src-gen`). Each row was classified by the declared Java types (D2).

Per verdict (`check_cov.py`): already Int32 4, kept 33, no port site 55 (sum 92). Nothing converted.

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `transform/DotExporterEdgeLabels.ts:164` | `DotExporter.java:510` | `fontSize *= FONT_SIZE_MULT` (`int *= double`) | already Int32 | `d2i(stack.fontSize * FONT_SIZE_MULT)`: the compound assignment is `(int) (fontSize * mult)` (JLS 15.26.2), which is the saturating `d2i` |
| 2 | `transform/DotExporterEdgeLabels.ts:76` | `DotExporter.java:522` | `(int) labelSpacing - 1` | already Int32 | `Int32.sub(d2i(labelSpacing), 1)` |
| 3 | `transform/DotExporter.ts:425,454` | `DotExporter.java:594,622` | `id + 1` for `NEXT_NODE_ID` and `NEXT_EDGE_ID` | already Int32 | `Int32.add(id, 1)` |
| 4 | `transform/DotExporterEdgeLabels.ts:77` | `DotExporter.java:523` | `i++` in a `for` header | kept | loop index below `charsToAdd` |
| 5 | `transform/DotExporterAttributes.ts:99` | `DotExporter.java:563` | `i++` in a `for` header | kept | loop index below `label.length()` |
| 6 | - | `DotExporter.java:559` | `new StringBuilder(label.length() + 2)` | no port site | the port builds the string with `let escapeBuffer = '"'` and `+=` (`DotExporterAttributes.ts:96`); there is no capacity argument |
| 7 | `transform/DotExporterEdgeLayout.ts:151,153` | `DotExporter.java:809,811` | `splines.size() - 1`; `points.size() - 1` | kept | index of the last element of one list |
| 8 | `transform/DotExporterEdgeLayout.ts:318,325` | `DotExporter.java:958,965` | `token.substring(commaIndex + 1)` | kept | `commaIndex` is an `indexOf` result in one string, so the sum is at most its length |
| 9 | `transform/DotImporterAttributes.ts:209` | `DotImporter.java:694` | `value.substring(1, value.length() - 1)` | kept | end index inside one string |
| 10 | `dot/EdgeTarget.ts:83,86,106,109`; `dot/Node.ts:74,75`; `dot/NodeStatement.ts:56,57`; `dot/EdgeStatement.ts:62,65` | `EdgeTargetImpl.java:173,175,221,223`; `NodeImpl.java:160,162`; `NodeStatementImpl.java:134,136`; `EdgeStatementImpl.java:146,148` | `EOPPOSITE_FEATURE_BASE - DotPackage.<FEATURE>` | kept | both operands are `int` constants (the EMF base and a feature id of 0 to 4); the result is a fixed small constant |
| 11 | `dot/DotPackage.ts:232-258` | `DotPackage.java:193,202,211,230,239,248,304,313,322,331,396,405,414,433,442,451` | `STATEMENT_FEATURE_COUNT + n` (n is 0 to 3; `STATEMENT_FEATURE_COUNT` is 0) | kept | constant expressions of small `int` constants (the TS keeps them as the same expressions) |
| 12 | - | `EdgeOperator.java:117,138`; `AttributeType.java:143,164`; `GraphType.java:117,138` | `++i` in the `for` headers of `get(String)` and `getByName(String)` | no port site | the port looks the literal up with `VALUES.find(...)` (`EdgeOperator.ts:43` and the same in `AttributeType.ts`, `GraphType.ts`); there is no counter |
| 13 | - | `parser/antlr/internal/InternalGraphvizDotParser.java:136,195,255,345,384,434,501,561,579,597,615,633,704,757,792,849,906,963,1030,1112,1165,1211,1274,1333,1377,1403,1444,1511,1593,1647,1698,1735,1798,1855,1901,1968,2044,2183,2250,2303,2349,2412,2464,2568` | `state._fsp--` (43 rows) and `cnt12++` (`:1403`), ANTLR rule-stack depth and loop counters | no port site | generated ANTLR parser; the port's parser is hand-written (`parser/GraphvizDotParser.ts`, a recursive descent over `GraphvizDotParserTables.ts`) and has no `_fsp` or `cnt` counter |
| 14 | - | `parser/antlr/internal/InternalGraphvizDotLexer.java:449,603,982,1305` | `cnt2++`, `cnt6++`, `cnt15++` (loop counters), `i++` in a `for` header | no port site | generated ANTLR lexer; the port's lexer is hand-written (`parser/GraphvizDotLexer.ts`) and has no such counters |
