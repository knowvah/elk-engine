<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 audit: `graph.json`

Group A, task T2. All 8 rows are in `xtend-gen/` (the compiled `JsonExporter.xtend`).

Java paths are relative to `plugins/org.eclipse.elk.graph.json/`, TS paths to `src/graph/json/`, both at pin `8bca22f4`. Every row of
the TSV was classified by the javac types it lists (D2). TSV rows: **8**. Per verdict: **kept** 8.

## Kept

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | json/JsonExporter.ts:319,336,353,370 | `JsonExporter.java:453,467,481,495` | `this.nodeIdCounter + 1`, `portIdCounter + 1`, `edgeIdCounter + 1`, `edgeSectionIdCounter + 1` (the compiled `x++` of the Xtend source) | kept | each counter advances once per exported node, port, edge or edge section that has no identifier, so it is bounded by the number of those objects in one graph |
| 2 | json/JsonExporter.ts:406-415 | `JsonExporter.java:524,525,526,536` | `_size - 1`; `i - 1`; `i--` | kept | index into the `idSplit` segments of one option id, with `i >= 1` guarding `i - 1` and `i >= 0` the loop |
