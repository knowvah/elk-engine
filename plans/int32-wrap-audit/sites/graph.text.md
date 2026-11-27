<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 audit: `graph.text`

Group A, task T2. 78 rows are in `src-gen/` (ANTLR) and 7 in `xtend-gen/` (compiled Xtend: formatter and value converters).

Java paths are relative to `plugins/org.eclipse.elk.graph.text/`, TS paths to `src/graph/text/`, both at pin `8bca22f4`. Every row of
the TSV was classified by the javac types it lists (D2). TSV rows: **85**. Per verdict: **kept** 7, **no port site** 78.

## Kept

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | text/formatting2/ElkGraphFormatter.ts:275 | `ElkGraphFormatter.java:256` | `container.getProperties().size() - 1` | kept | index of the last entry of one list |
| 2 | text/formatting2/ElkGraphFormatter.ts:285-287 | `ElkGraphFormatter.java:268,271` | `propCount++` (twice) | kept | counts at most two set features of one shape |
| 3 | text/conversion/PropertyValueValueConverter.ts:153 | `PropertyValueValueConverter.java:121` | `s.substring(1, s.length() - 1)` | kept | string length guarded by `s.length() >= 2` |
| 4 | text/conversion/PropertyKeyValueConverter.ts:41-43 | `PropertyKeyValueConverter.java:60,64,67` | `_size - 1`; `i--` (twice) | kept | index into the segments of one option id; `i >= 0` guards every decrement |

## No port site

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 5 | - | `InternalElkGraphParser.java:145,273,309,378,415,452,489,555,672,708,777,814,851,888,964,1124,1160,1209,1282,1393,1429,1478,1647,1682,1763,1798,1895,2017,2064,2105,2152,2207,2243,2292,2412,2462,2488,2539,2698,2776,2849,2884,2965,3000,3086,3136,3194,3260,3541,3619,3692,3727,3808,3843,3929,3979,4037,4107,4160,4195,4252,4372,4488,4548,4624,4661,4698,4735,4811,4938,5014,5055,5098,5214` | `state._fsp--` (rule-call exits, 73 rows) and one `cntNN++` loop counter | no port site | ANTLR-generated parser; the port's parser is hand-written (`src/graph/text/parser/ElkGraphParser.ts`) and keeps no `_fsp` depth or loop counters |
| 6 | text/parser/ElkGraphLexer.ts | `InternalElkGraphLexer.java:897,1245,1562,1744` | `cnt8++`, `cnt16++` (iteration counters) and the two `i++` of the DFA table unpacking | no port site | the hand-written lexer scans with `while` loops and has no DFA tables or iteration counters (`ElkGraphLexer.ts` has no such statement) |
