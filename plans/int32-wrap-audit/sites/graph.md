<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 audit: `graph`

Group A, task T2.

Java paths are relative to `plugins/org.eclipse.elk.graph/`, TS paths to `src/graph/`, both at pin `8bca22f4`. Every row of
the TSV was classified by the javac types it lists (D2). TSV rows: **53**. Per verdict: **converted (no seam)** 1, **kept** 52.

## Converted

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | util/ElkGraphUtil.ts:177 | `ElkGraphUtil.java:341` | `switch (edge.getSources().size() + edge.getTargets().size())` | converted (no seam) | the sum of the sizes of two collections is not bounded by either one; wrapping needs more than 2^30 endpoints on one edge, so no test can build it |

## Kept

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 2 | ElkGraphPackage.ts:43-205 | `ElkGraphPackage.java:107,116,144,153,162,208,217,226,235,244,326,335,344,426,435,444,544,553,562,571,580,589,689,698,744,753,762,771,780,789,798,807,816,881,890,899,908,917,926,935,944,953,962,971,980` | `<SUPER>_FEATURE_COUNT + k` (the EMF feature ids and feature counts of the metamodel) | kept | compile-time constants below 30 (the largest metamodel class has fewer than 20 features); the TS keeps them as `static readonly` sums of the same constants |
| 3 | util/ElkGraphUtil.ts:135 | `ElkGraphUtil.java:264` | `sections.remove(sections.size() - 1)` | kept | index of the last element of one list, inside `while (sections.size() > 1)` |
| 4 | util/ElkGraphUtil.ts:255,265 | `ElkGraphUtil.java:460,478` | `Lists.newArrayListWithCapacity(1 + node.getPorts().size())` | kept | list capacity: one more than the size of one list |
| 5 | util/GraphIdentifierGenerator.ts:302 | `GraphIdentifierGenerator.java:236` | `for (int i = 0; i < chars.length; i++)` | kept | loop index over the identifier characters |
| 6 | util/GraphIdentifierGenerator.ts:440-441 | `GraphIdentifierGenerator.java:343` | `++currentIDs[elementType.ordinal()]` | kept | counts the identifiers handed out for one element type; it grows once per element plus once per collision with `existingIdentifiers`, so it is bounded by the number of elements and existing identifiers of one graph |
| 7 | util/GraphIdentifierGenerator.ts:484 | `GraphIdentifierGenerator.java:383` | `length - s.length()`; `++i` | kept | `length` is the digit count of the largest number and `s` a number of at most that many digits: string lengths |
