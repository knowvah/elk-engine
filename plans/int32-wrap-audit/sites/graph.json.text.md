<!-- SPDX-License-Identifier: EPL-2.0 -->

# Int32 audit: `graph.json.text`

Group A, task T2. 109 rows are in `src-gen/` (ANTLR) and 5 in `xtend-gen/` (compiled Xtend value converters).

Java paths are relative to `plugins/org.eclipse.elk.graph.json.text/`, TS paths to `src/graph/json/text/`, both at pin `8bca22f4`. Every row of
the TSV was classified by the javac types it lists (D2). TSV rows: **114**. Per verdict: **kept** 5, **no port site** 109.

## Kept

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 1 | json/text/conversion/PropertyValueValueConverter.ts:92 | `PropertyValueValueConverter.java:107` | `s.substring(1, s.length() - 1)` | kept | string length guarded by `s.length() >= 2` |
| 2 | json/text/conversion/PropertyKeyValueConverter.ts:52-54 | `PropertyKeyValueConverter.java:64,68,71` | `_size - 1`; `i--` (twice) | kept | index into the segments of one option id; `i >= 0` guards every decrement |
| 3 | json/text/conversion/PropertyKeyValueConverter.ts:91 | `PropertyKeyValueConverter.java:111` | `s.substring(1, s.length() - 1)` | kept | string length guarded by `s.length() >= 2` |

## No port site

| # | TS file:line | Java file:line | operation (Java) | verdict | reason or test name |
| - | ------------ | -------------- | ---------------- | ------- | ------------------- |
| 4 | - | `InternalElkGraphJsonParser.java:157,236,276,466,487,508,526,550,568,592,610,634,652,676,694,715,761,818,858,1012,1033,1054,1072,1096,1114,1135,1181,1238,1278,1441,1462,1483,1536,1554,1578,1596,1617,1663,1720,1760,1916,1937,1955,1979,1997,2021,2039,2063,2081,2102,2488,2596,2652,2784,2840,2972,3028,3160,3216,3348,3404,3561,3582,3619,3640,3677,3698,3735,3756,3819,3876,3942,3979,4016,4082,4205,4281,4397,4508,4624,4687,4727,4815,4878,4918,5006,5104,5150,5258,5278,5298,5318,5378,5509,5640,5771,5902,6081,6212,6343,6474,6605,6736,6867,6998` | `state._fsp--` (rule-call exits) | no port site | ANTLR-generated parser; the port's parser is hand-written (`src/graph/json/text/parser/`) and keeps no `_fsp` depth |
| 5 | json/text/parser/ElkGraphJsonLexer.ts | `InternalElkGraphJsonLexer.java:1434,1782,2274,2665` | `cnt8++`, `cnt16++` (iteration counters) and the two `i++` of the DFA table unpacking | no port site | the hand-written lexer scans with `while` loops and has no DFA tables or iteration counters (`ElkGraphJsonLexer.ts` has no such statement) |
