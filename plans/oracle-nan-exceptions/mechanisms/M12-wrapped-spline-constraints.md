<!-- SPDX-License-Identifier: EPL-2.0 -->

# M12: wrapped splines close a constraint cycle

| Field         | Value                                                          |
| ------------- | -------------------------------------------------------------- |
| Status        | new, found on the way behind [M9](M9-spline-breaking-point.md) |
| Reports       | none; filed as knowvah/elk#51                                  |
| Cases         | the `CONSERVATIVE` form of the M9 case                         |
| Master result | `master` (`7da82fb1`) does the same                            |

**Mechanism.** The compaction graph gets a left-to-right constraint between each two consecutive segments of a spline route. The
route of a wrapped edge has a part that runs back from right to left, so these constraints close a cycle, and the groups in a cycle are
never placed.

**Origin.** `LGraphToCGraphTransformer.java:351-355` in `alg.layered`.

**Ruled out**

- Constraints from the scanline: the two wrong ones are in `predefinedHorizontalConstraints`, before the scanline runs (traced).
- M1 and M2: no infinite spacing, and another copy of the compaction code (`alg.common`).

## Fork issue

Filed as knowvah/elk#51, `queue:ready`. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/wrapped-splines-compaction-cycle`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The constraint between consecutive segments is from `767708e4` (2017-07-05), the joined route of a wrapped edge from `a9e345aa` (2018-04-30, "#216 fixed wrapping in combination with splines").

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M12-wrapped-spline-constraints.md` and `decision-journal.md` (row `M12`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

`MULTI_EDGE` wrapping with `SPLINES` and post-compaction gives `NaN` coordinates.

`LGraphToCGraphTransformer.collectVerticalSegmentsSplines` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/compaction/LGraphToCGraphTransformer.java:329-362`) makes one compaction node per curved segment and adds a constraint from each segment to the next one of the route:

```java
                    // remember that there has to be a constraint between the two (non-straight) segments
                    if (lastVs != null) {
                        lastVs.constraints.add(vs);
                    }
```

"First left of second" holds for a route that runs from left to right. `BreakingPointRemover` (`intermediate/wrapping/BreakingPointRemover.java:113-129`, runs before) has joined the three routes of a wrapped edge, and the middle one runs back from right to left. Traced on the repro, the constraints added for the one edge:

```
x=180 -> x=200     right
x=200 -> x=10      false
x=10  -> x=0       false
x=0   -> x=10      right
```

With the constraints the scanline adds, all groups are in a cycle. `LongestPathCompaction` (`alg.common`) never places them, their `startPos` stays `-Infinity`, and the result is `NaN`.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
elk.edgeRouting: SPLINES
elk.layered.edgeRouting.splines.mode: CONSERVATIVE
elk.layered.compaction.postCompaction.strategy: LEFT
elk.layered.wrapping.strategy: MULTI_EDGE
elk.layered.nodePlacement.strategy: SIMPLE
node n1 {
  layout [ size: 150, 20 ]
}
node n2
edge n1 -> n2
```

It exits 0 and the output has 79 non-finite values. Removing any node, the edge, the size, or any option except the spline mode gives a finite layout. Without the spline mode (`SLOPPY`, the default) this graph throws at `FinalSplineBendpointsCalculator.java:617` first, which is another defect, #52.

**What was checked**

- `LEFT`, `RIGHT`, `LEFT_RIGHT_CONSTRAINT_LOCKING` and `LEFT_RIGHT_CONNECTION_LOCKING`: `NaN`. `EDGE_LENGTH` and `QUADRATIC` constraints: finite. `QuadraticConstraintCalculation` clears the constraints made beforehand.
- It is common: of 1,500 small random graphs with these options (most with the default node placer), 325 give `NaN` with `CONSERVATIVE` and 135 with `SLOPPY`; with wrapping off none does.
- In the repro `nodePlacement.strategy: SIMPLE` only keeps the edge from being straight. `BRANDES_KOEPF` and `NETWORK_SIMPLEX` lay this one graph out.
- The fix of #29 and eclipse-elk/elk#1253 concern other classes (the second changes the copy of the compaction in `alg.layered`, not the one in `alg.common` used here).
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `LGraphToCGraphTransformer`, "post compaction splines", "wrapping splines" and "NaN": no report.

**Not checked**

- Whether `EDGE_LENGTH`, which finishes, gives a good layout with the false constraints.
- `ORTHOGONAL` edges have no such constraints; not looked at further.

**Suggested direction** (not tried)

Turn the constraint round for the segments of the way back (`SplineSegment.inverseOrder` is set for them), and decide what holds between the last segment before a cut and the first one after it. Regression test: the graph above.
