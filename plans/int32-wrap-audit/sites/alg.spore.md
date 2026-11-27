<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 wrap audit: alg.spore (T3, group B)

Scope: `plugins/org.eclipse.elk.alg.spore/` (Java paths are relative to it, at `8bca22f4`) against `src/alg/spore/`
(TS paths are relative to it). TSV rows: **1**. The row was classified by the declared Java types (D2).

Per verdict (`check_cov.py`): kept 1 (sum 1).

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | `OverlapRemovalLayoutProvider.ts:141` | `OverlapRemovalLayoutProvider.java:124` | `iteration++` | kept | guarded by `iteration < maxIterations` (`:95`; `maxIterations` is an `int`), so the increment stays at most `maxIterations` |
