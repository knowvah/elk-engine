<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.graphviz.layouter (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.graphviz.layouter/` (Java paths are relative to it, at `8bca22f4`:
`src/org/eclipse/elk/alg/graphviz/layouter/`). TSV rows: **8**. The bundle is not ported yet: `src/alg/graphviz/` holds only
`dot/` (open issue #178), and no TS file carries an `@see` for these three Java files, so every row is `no port site`.

Per verdict (`check_cov.py`): no port site 8 (sum 8).

When the bundle is ported (#178), these rows need a verdict.

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | - | `GraphvizLayoutProvider.java:118` | `++serialCallNo` | no port site | `GraphvizLayoutProvider` is not ported (#178) |
| 2 | - | `LayoutDotExporter.java:146` | `-seed` (`Integer` operand) | no port site | `LayoutDotExporter` is not ported (#178) |
| 3 | - | `GraphvizTool.java:101,105,429,501,503,505` | `i++`, `envPaths[i].length() - 1`, `exitValue - 128`, `depth++`, `depth--`, `finished++` | no port site | `GraphvizTool` is not ported (#178) |
