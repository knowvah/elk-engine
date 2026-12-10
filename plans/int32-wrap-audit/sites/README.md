<!-- SPDX-License-Identifier: EPL-2.0 -->

# Java `int` arithmetic outside the crossing-min directories: the audit (issue #122)

Java `int` `+ - *`, `op=`, `++`/`--` and unary `-` wrap at 32 bits (JLS 15.17-15.18, 15.26.2, 15.14.2, 15.15.4). The
port's `number` does not. This directory holds one table per in-scope bundle with a verdict for every such operation
of the pinned Java (`8bca22f4`), outside the three directories #47 already tabulated
(`plans/linkedlist-int32-cleanup/int32-sites.md`).

## Method

1. **Java side, by type** ([D1](../decisions.md#d1)). `IntOps.java` is a javac Tree program: it parses and attributes
   the sources, then prints every `BinaryTree` (`+ - *`), `CompoundAssignmentTree` (`+= -= *=`) and `UnaryTree`
   (`++`, `--`, unary `-`) whose result type (or, for the compound and unary forms, whose variable type) is `int`,
   `long`, `short`, `byte`, `char` or a boxed form. Each row carries the operand types javac resolved and a context
   tag (a hint, not a verdict).
2. **TS side, by `@see`.** Each Java file is matched to the port files whose `@see` tag names it
   (`<bundle>/<src|src-gen>/<path>.java`, or the `.xtend` source for an `xtend-gen` file). Each Java row is then
   matched to its TS statement by reading both.
3. **Verdict, by the Java declared types** ([D2](../decisions.md#d2)). Convert when the operands are `int` (or an
   unboxed `Integer`) and the result is not provably bounded by one Java collection or array size. Keep bare: loop
   indices, counters of one collection's elements, index arithmetic inside one array or list. For `++`/`--` the
   question is what the variable accumulates, not which operator the line uses. Unary `-` wraps only for
   `Integer.MIN_VALUE`. Verdicts: `converted` (with its wrap test), `converted (no seam)`, `kept` (with its bound),
   `not int`, `already Int32`, `no port site`; and `blocked` or `deferred` where a stop condition applied.
4. **Conversion and test** ([D3](../decisions.md#d3), [D4](../decisions.md#d4)). `Int32.add/sub/mul/neg`, nested left
   to right in the Java's grouping. Where a pure seam exists, a wrap case with a JLS-derived literal, red against the
   bare form first.

## Program

`IntOps.java` is the program in `.agent-notes/int32-wrap-audit-planning.md` § Program and run, unchanged. Run from the
repository root on 2026-11-26 against the oracle worktree (`oracle-build.json`: `8bca22f4…`, patches 0001-0004), with
the classpath of `tools/oracle/elkt-sweep.sh:19-69` (`build_classpath`: the oracle jars plus the third-party bundles
of the p2 cache):

```sh
CP=$(ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c \
  'set -euo pipefail; source <(sed -n "19,69p" tools/oracle/elkt-sweep.sh); build_classpath')
O=$HOME/git/knowvah/elk-oracle/plugins/org.eclipse.elk; DIRS=()
for b in core core.debug.grandom graph graph.json graph.text graph.json.text alg.common alg.layered alg.mrtree \
  alg.radial alg.force alg.disco alg.rectpacking alg.spore alg.topdownpacking alg.vertiflex alg.graphviz.dot \
  alg.graphviz.layouter; do for d in src src-gen xtend-gen; do [ -d $O.$b/$d ] && DIRS+=($O.$b/$d); done; done
nice -n 10 java -Xss16m -cp "$CP" IntOps.java "$CP" "${DIRS[@]}" > intops.tsv
```

39 source directories, 2.8 s, exit 0, no error output, **2,438 rows** in 274 Java files.

Columns of `intops.tsv`: `file:line`, kind, result type, left or variable type, right type, context tag, source text
(first 120 characters). The group files handed to the classifiers (`A.tsv` … `D.tsv`) add the bundle in front and the
`@see`-matched TS files at the end.

Limits of the program: integer division and `%` are not listed (they do not wrap except `MIN_VALUE / -1`, and the
port's `Int32.div`/`Int32.rem` are rule 1.2's subject); shifts are not arithmetic wraps; a negative literal (`-1`) is
one literal to javac, not a unary minus; the context tag looks only up to the enclosing statement.

## Counts

By kind: `++` 707, binary `-` 593, binary `+` 499, `--` 355, `+=` 139, binary `*` 65, unary `-` 50, `-=` 21, `*=` 9.

By result type: `int` 2,431, `long` 6, boxed `Integer` 1. No compound or `++`/`--` on `char`, `short` or `byte`.

By context tag: none 1,726, for-update 343, index argument 188, array index 120, for-condition 32, array dimension 29.

By bundle (the 18 in-scope bundles of CLAUDE.md's source map; `alg.layered` in three parts):

| Bundle                     | Java files | Rows | `src` | `src-gen` | `xtend-gen` | `++` | `--` | `+` | `-` | `*` | `+=` | `-=` | `*=` | unary `-` |
| -------------------------- | ---------- | ---- | ----- | --------- | ----------- | ---- | ---- | --- | --- | --- | ---- | ---- | ---- | --------- |
| `core`                     | 21         | 234  | 234   | 0         | 0           | 70   | 4    | 54  | 82  | 9   | 8    | 3    | 0    | 4         |
| `core.debug.grandom`       | 16         | 242  | 146   | 96        | 0           | 65   | 55   | 45  | 65  | 8   | 4    | 0    | 0    | 0         |
| `graph`                    | 3          | 53   | 53    | 0         | 0           | 3    | 0    | 48  | 2   | 0   | 0    | 0    | 0    | 0         |
| `graph.json`               | 1          | 8    | 0     | 0         | 8           | 0    | 2    | 4   | 2   | 0   | 0    | 0    | 0    | 0         |
| `graph.text`               | 5          | 85   | 0     | 78        | 7           | 7    | 75   | 0   | 3   | 0   | 0    | 0    | 0    | 0         |
| `graph.json.text`          | 4          | 114  | 0     | 109       | 5           | 4    | 107  | 0   | 3   | 0   | 0    | 0    | 0    | 0         |
| `alg.common`               | 24         | 222  | 222   | 0         | 0           | 55   | 6    | 66  | 50  | 2   | 17   | 7    | 6    | 13        |
| `alg.layered` intermediate | 50         | 373  | 373   | 0         | 0           | 130  | 13   | 69  | 116 | 4   | 22   | 3    | 0    | 16        |
| `alg.layered` other        | 58         | 475  | 475   | 0         | 0           | 161  | 24   | 97  | 126 | 24  | 29   | 4    | 0    | 10        |
| `alg.layered` (#47's dirs) | 22         | 240  | 240   | 0         | 0           | 91   | 7    | 41  | 36  | 10  | 46   | 4    | 1    | 4         |
| `alg.mrtree`               | 15         | 103  | 103   | 0         | 0           | 37   | 9    | 26  | 22  | 4   | 2    | 0    | 1    | 2         |
| `alg.radial`               | 8          | 20   | 20    | 0         | 0           | 8    | 0    | 2   | 8   | 0   | 2    | 0    | 0    | 0         |
| `alg.force`                | 8          | 17   | 17    | 0         | 0           | 10   | 0    | 3   | 1   | 1   | 2    | 0    | 0    | 0         |
| `alg.disco`                | 4          | 26   | 26    | 0         | 0           | 5    | 1    | 5   | 11  | 1   | 3    | 0    | 0    | 0         |
| `alg.rectpacking`          | 12         | 48   | 48    | 0         | 0           | 20   | 5    | 7   | 16  | 0   | 0    | 0    | 0    | 0         |
| `alg.spore`                | 1          | 1    | 1     | 0         | 0           | 1    | 0    | 0   | 0   | 0   | 0    | 0    | 0    | 0         |
| `alg.topdownpacking`       | 3          | 20   | 20    | 0         | 0           | 6    | 1    | 2   | 7   | 2   | 2    | 0    | 0    | 0         |
| `alg.vertiflex`            | 4          | 57   | 57    | 0         | 0           | 17   | 2    | 9   | 27  | 0   | 2    | 0    | 0    | 0         |
| `alg.graphviz.dot`         | 12         | 92   | 12    | 80        | 0           | 13   | 43   | 21  | 14  | 0   | 0    | 0    | 1    | 0         |
| `alg.graphviz.layouter`    | 3          | 8    | 8     | 0         | 0           | 4    | 1    | 0   | 2   | 0   | 0    | 0    | 0    | 1         |
| **Total**                  | 274        | 2438 | 2055  | 363       | 20          | 707  | 355  | 499 | 593 | 65  | 139  | 21   | 9    | 50        |

`#47's dirs` are `alg/layered/intermediate/greedyswitch/` and `alg/layered/p3order/` (with `counting/`): 240 rows,
tabulated by #47 in `plans/linkedlist-int32-cleanup/int32-sites.md` and cited from the two `alg.layered` tables, not
redone ([D0](../decisions.md#d0)).

Generated (`src-gen`) rows: 363, of them 287 in the four ANTLR parsers and their lexers (`InternalElkGraphJsonParser`
105, `InternalElkGraphParser` 74, `InternalGRandomParser` 49, `InternalGraphvizDotParser` 44, the four lexers 15), 76
in EMF `*Impl`, enum and `DotPackage` code. `xtend-gen` rows (the compiled form of hand-written Xtend): 20.

The audit's groups, and the tables that hold them:

| Group | Bundles                                                                         | Rows | Tables                                                             |
| ----- | ------------------------------------------------------------------------------- | ---- | ------------------------------------------------------------------ |
| A     | `core`, `core.debug.grandom`, `graph`, `graph.json`, `graph.text`, `graph.json.text` | 736  | [core](core.md), [core.debug.grandom](core.debug.grandom.md), [graph](graph.md), [graph.json](graph.json.md), [graph.text](graph.text.md), [graph.json.text](graph.json.text.md) |
| B     | `alg.common` and the ten other non-layered algorithm bundles                    | 614  | [alg.common](alg.common.md), [alg.mrtree](alg.mrtree.md), [alg.radial](alg.radial.md), [alg.force](alg.force.md), [alg.disco](alg.disco.md), [alg.rectpacking](alg.rectpacking.md), [alg.spore](alg.spore.md), [alg.topdownpacking](alg.topdownpacking.md), [alg.vertiflex](alg.vertiflex.md), [alg.graphviz.dot](alg.graphviz.dot.md), [alg.graphviz.layouter](alg.graphviz.layouter.md) |
| C     | `alg.layered` `intermediate/` except `greedyswitch/`                            | 373  | [alg.layered-intermediate](alg.layered-intermediate.md)            |
| D     | the rest of `alg.layered` except `p3order/`                                     | 475  | [alg.layered-other](alg.layered-other.md)                          |
| #47   | `intermediate/greedyswitch/`, `p3order/`                                        | 240  | `plans/linkedlist-int32-cleanup/int32-sites.md`                    |

A + B + C + D + #47 = 736 + 614 + 373 + 475 + 240 = 2,438.

**Java files with no `@see` match** (13 of 274): the three ANTLR parsers `InternalGRandomParser`,
`InternalElkGraphParser`, `InternalElkGraphJsonParser` (the port's parsers are hand-written); the seven EMF
`gRandom/impl/*Impl` files (the port's plain classes cite the `gRandom/<Name>.java` interface); and the three files
of `alg.graphviz.layouter` (`GraphvizLayoutProvider`, `LayoutDotExporter`, `GraphvizTool`), a bundle the port does not
hold yet (#178).

## Summary

Verified by T6 on 2026-11-26. Every one of the 2,198 rows outside #47's directories is in exactly one table row
(`check_cov.py`, a scratch checker: it parses each table's Java cell and compares the lines with the group's TSV).

| Bundle                     | Rows | converted | converted (no seam) | kept | already Int32 | not int | no port site |
| -------------------------- | ---- | --------- | ------------------- | ---- | ------------- | ------- | ------------ |
| `core`                     | 234  | 9         | 1                   | 203  | 6             | 2       | 13           |
| `core.debug.grandom`       | 242  | 11        | 3                   | 135  | 6             | 0       | 87           |
| `graph`                    | 53   | 0         | 1                   | 52   | 0             | 0       | 0            |
| `graph.json`               | 8    | 0         | 0                   | 8    | 0             | 0       | 0            |
| `graph.text`               | 85   | 0         | 0                   | 7    | 0             | 0       | 78           |
| `graph.json.text`          | 114  | 0         | 0                   | 5    | 0             | 0       | 109          |
| `alg.common`               | 222  | 0         | 13                  | 67   | 141           | 0       | 1            |
| `alg.mrtree`               | 103  | 0         | 8                   | 85   | 8             | 0       | 2            |
| `alg.radial`               | 20   | 0         | 1                   | 19   | 0             | 0       | 0            |
| `alg.force`                | 17   | 0         | 0                   | 13   | 4             | 0       | 0            |
| `alg.disco`                | 26   | 0         | 0                   | 21   | 5             | 0       | 0            |
| `alg.rectpacking`          | 48   | 0         | 0                   | 48   | 0             | 0       | 0            |
| `alg.spore`                | 1    | 0         | 0                   | 1    | 0             | 0       | 0            |
| `alg.topdownpacking`       | 20   | 0         | 0                   | 6    | 14            | 0       | 0            |
| `alg.vertiflex`            | 57   | 0         | 0                   | 57   | 0             | 0       | 0            |
| `alg.graphviz.dot`         | 92   | 0         | 0                   | 33   | 4             | 0       | 55           |
| `alg.graphviz.layouter`    | 8    | 0         | 0                   | 0    | 0             | 0       | 8            |
| `alg.layered` intermediate | 373  | 5         | 20                  | 288  | 60            | 0       | 0            |
| `alg.layered` other        | 475  | 9         | 35                  | 305  | 126           | 0       | 0            |
| **Total**                  | 2198 | 34        | 82                  | 1353 | 374           | 2       | 353          |

Counts are Java rows of the listing, not TS statements: one TS statement can hold several rows (`a + b + c` is two),
and one row can be several TS statements (a Java method the port splits). No row is `blocked` or `deferred`.

- **Converted: 116 rows** (34 with a wrap case, 82 with no pure seam), plus one construct the operator listing cannot
  show: the four `IntStream.sum()` calls of `HyperEdgeCycleDetector.java:104-126` (`alg.layered-other.md` row 119,
  found by `IntCalls.java`, the method-call companion of `IntOps.java`, in `.agent-notes/int32-wrap-audit.md`). In
  the source: 35 files, about 95 `Int32.add/sub/mul/neg` calls.
- **Wrap cases: 20** in 17 test files (five new): `TopdownSizeApproximatorUtil` (2), `ElkGraphAdapters`,
  `ElkMathCombinatorics`, `AbstractRandomListAccessor`, `BezierSplineTest`, `RandomGraphGenerator`,
  `RandomGraphGeneratorElements`, `RandomGraphGeneratorTypes`, `RandomGraphGeneratorAnte` (group A);
  `PartitionPreprocessor`, `SelfHyperLoop`, `SingleEdgeGraphWrapper`, `BreakingPointInserterCut` (2) (group C);
  `LGraphAdapters`, `NetworkSimplexPlacerEdgeRep` (2), `SplineEdgeRouterRanking`, `HyperEdgeCycleDetector` (group D).
  Each expected value is a JLS-derived literal, and each case was red first; the red line is in its table row.
  Group B has none: its 22 converted rows count mutations, calls or pairs behind private state.
- **Already `Int32`: 374 rows**, two thirds of them in `alg.common` (polyomino grids, network simplex) and
  `alg.layered` (model orders, network simplex placer, interactive constraints). An `Int32Array` element store counts
  (ToInt32 on store; `GreedyCycleBreaker.ts`).
- **`long`: 6 rows.** `BasicProgressMonitor.java:222,292,295` are `not int` (nanosecond and millisecond timestamps,
  below 2^53); `ElkMath.java:107,109,708` are `already Int32` through `Int64` (`bigint`).
- **`int op= double`: 1 row.** `DotExporter.java:510` is `already Int32` (`d2i`, `alg.graphviz.dot.md`).
- **No port site: 353 rows**: the four ANTLR parsers and lexers (287), EMF feature-id code of the `gRandom` `*Impl`
  classes (34), the enum-lookup loops of `alg.graphviz.dot` (6), the unported `alg.graphviz.layouter` (8, #178), and 18
  statements the port has no counterpart for (debug output, capacity hints, a zeroing loop).

What a `kept` row means here, since D2 leaves the edge open (journal, T6 `decision`): a loop index; an index or size
inside one list or array, within a small multiple of one size (`2 * n`, `size + size`); a value in `{-1, 0, 1}`; or a
counter that steps once per graph element visited (the nodes, ports, edges or labels of one node, layer or graph), as
#47's rows 25 and 26 kept them. Everything fed by an option, a property or an input value, every weight, every pair,
path or crossing count, every difference of layer values or model orders, and every unary minus of one of these is
converted.

Three things T6 fixed because a conversion exposed them (journal, T6 `diagnosis` and `deviation` rows): the missing
`IndexOutOfBoundsException` of `AbstractRandomListAccessor.getListItem`; the `NegativeArraySizeException` of the three
converted array sizes (an existing translation rule, now applied at `BezierSpline.ts` and
`RandomGraphGeneratorAnte.ts`); and the bare `IntStream.sum()` above.

Filed, not fixed: #192 (`Math.abs(int)` keeps `MIN_VALUE` in Java: 12 calls in 6 files, rule 1.9 names an `Int32.abs`
that does not exist; two of its sites are next to rows converted here) and #193 (`Random.nextInt` throws `RangeError`
where the JVM throws `IllegalArgumentException`; `needs-ruling`, because a frozen assertion pins it).

## Draft rule

A draft for the maintainer ([D6](../decisions.md#d6)). `docs/translation-rules.md` is **not** edited by this mission.

Today's § 1.1 names `+ - *` and `x op= e`. It does not name `++`/`--` (JLS 15.14.2, 15.15.1-2), unary `-`
(JLS 15.15.4) or `IntStream.sum()`, and it gives no test for when a bare operator may stay. Proposed text:

> ### 1.1 `int` overflow
>
> - Rule: every `+ - *` on `int` wraps to 32 bits; `x op= e` means `x = (T)(x op e)` (JLS 15.26.2), so
>   `intVar += doubleExpr` adds in double, then truncates with `d2i`; `x++`/`x--` are the same addition of 1
>   (JLS 15.14.2); unary `-x` is `0 - x`, so `-Integer.MIN_VALUE` is `Integer.MIN_VALUE` (JLS 15.15.4);
>   `IntStream.sum()` is an `int` addition per element. TS: `Int32.add/sub/mul/neg` (`Math.imul` for `*`), nested left
>   to right in the Java's grouping; a `reduce` for `sum()` adds with `Int32.add`.
> - **Classify by the Java declared types, never by name**, and by what the variable accumulates, not by the operator
>   on the line.
> - **Convert** when an operand is read from an option, a property or input
>   (`PartitionPreprocessor.java:149` `priority += PRIORITY_DIRECTION`); is a weight or a sum of weights
>   (`SplineEdgeRouter.java:724`); counts pairs, paths or crossings (`LayerSweepTypeDecider.java:165-167`,
>   `CrossingMinimizationPosition.java:45`); is a difference or sum of layer values or model orders
>   (`NetworkSimplexPlacer.java:869`); sums per-layer or per-node subtotals over a graph (`NodePromotion.java:344`); or
>   is the unary minus of any of these (`NetworkSimplex.java:424`).
> - **Keep bare** a loop index; an index or size inside one list or array, within a small multiple of one size
>   (`RelativeXPlacer.java:422` `children.size() - 1 - i`, `LPort.java:239` `in.size() + out.size()`); a value in
>   `{-1, 0, 1}` (`RectilinearConvexHull.java:291` `-val`); a counter that steps once per graph element visited
>   (`NorthSouthPortPreprocessor.java:340` `inOutPorts++`). An `Int32Array` element store already wraps.
> - A wrapped size passed to an array allocation can be negative: see "Array allocation with a computed negative
>   size" (§ 6.7).
> - Audit: `plans/linkedlist-int32-cleanup/int32-sites.md` (#47) and `plans/int32-wrap-audit/sites/` (#122) hold a
>   verdict for every `int` `+ - *`, `op=`, `++`/`--` and unary `-` of the 18 in-scope bundles at `8bca22f4`.
> - Proof: `lang.json` `i32` (add, sub, mul, neg include wrapping cases). Confidence HIGH (JLS 15.14.2, 15.15.4,
>   15.26.2).

Open beside it: § 1.9's `Int32.abs` (#192). The "keep bare" line for element counters is the audit's reading of #47's
rows 25 and 26. A stricter reading (convert every counter that spans more than one list) would move the cross-list
element counts, for example `RecursiveGraphLayoutEngine.java:486-548`, `NodePromotion.java:326-345` and
`CommentPreprocessor.java:70`; they were not counted, and none can wrap below 2^31 elements held in memory.
