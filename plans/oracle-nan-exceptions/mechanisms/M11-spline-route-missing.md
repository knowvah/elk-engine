<!-- SPDX-License-Identifier: EPL-2.0 -->

# M11: no spline route for a wrapped edge from a north/south port

| Field         | Value                                                   |
| ------------- | ------------------------------------------------------- |
| Status        | new, found on the way                                   |
| Reports       | none; filed as knowvah/elk#54                           |
| Cases         | no row of #147; the same line as [M5](M5-label-cuts.md) |
| Master result | throws, eclipse-elk/elk#1245 does not cover it          |

**Mechanism.** `BreakingPointRemover` joins three spline routes and assumes that each exists. The spline router makes routes only for
edges that leave an EAST or WEST port.

**Origin.** `BreakingPointRemover.java:107-124`; the routes are made in `SplineEdgeRouter.java:373-388,420-435`.

**Ruled out**

- A label (M5): the graph has none, and the cut position does not matter.
- The target side: an edge into a NORTH port lays out.

## Fork issue

Filed as knowvah/elk#54, `queue:ready`. The emphasis markers of the filed text are the only difference to the issue: Prettier writes `_x_` for `*x*`. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/wrapped-spline-north-south-port`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The spline arm of the remover is from `a9e345aa` (2018-04-30, "#216 fixed wrapping in combination with splines").

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M11-spline-route-missing.md` and `decision-journal.md` (row `M11`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

`MULTI_EDGE` wrapping with `SPLINES` throws a `NullPointerException` at `BreakingPointRemover.java:116` when the wrapped edge starts at a NORTH or SOUTH port.

`BreakingPointRemover.remove` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/wrapping/BreakingPointRemover.java:105-129`) joins three spline routes: node to start dummy (`s1`), start to end dummy (`s2`), end dummy to node (`s3`). It takes each from `SPLINE_ROUTE_START` and assumes that all three exist.

`SplineEdgeRouter` sets that property only for edges that leave a port on the EAST or WEST side (`clearThenFillMappings`, `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/p5edges/splines/SplineEdgeRouter.java:373-388`, `:420-435`). With splines, `NorthSouthPortPostprocessor` runs _before_ the router (`:113-116`), so the first piece of the edge leaves the node's own SOUTH port again and gets no route. Traced: `nodeStartEdge source=[n1] NORMAL routes s1=null s2=set s3=set`. `joinedSegments.addAll(s1)` throws.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
elk.edgeRouting: SPLINES
elk.layered.wrapping.strategy: MULTI_EDGE
node n1 {
  layout [ size: 100, 20 ]
  elk.portConstraints: FIXED_SIDE
  port p1 {
    elk.^port.side: SOUTH
  }
}
node n2
edge n1.p1 -> n2
```

```
java.lang.NullPointerException: Cannot invoke "java.util.Collection.toArray()" because "c" is null
	at org.eclipse.elk.alg.layered.intermediate.wrapping.BreakingPointRemover.remove(BreakingPointRemover.java:116)
```

Removing any node, port, edge, the size or any option gives a layout.

**What was checked**

- A NORTH port at the source throws too. A WEST port at the source, and a NORTH port at the target, lay out: those pieces leave an EAST or WEST port.
- `ORTHOGONAL`, `POLYLINE`, `SINGLE_EDGE` and wrapping `OFF` lay out; `splines.mode` `CONSERVATIVE` and `CONSERVATIVE_SOFT` throw too.
- Without wrapping the router gives such an edge no curve either: it is drawn as a straight line from port to node.
- The same line was reached through label dummies (a cut right after the layer of a label). eclipse-elk/elk#1245, merged as `dd144ab9`, stops that by not cutting there. It does not help here: of 1,500 small random graphs 224 throw at this line before and after it.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `BreakingPointRemover`, "wrapping splines" and `SplineEdgeRouter`: eclipse-elk/elk#216 (closed) is the neighbour, about the order of the joined segments.

**Not checked**

- The look of the edge if the missing route is simply left out.

**Suggested direction** (not tried)

Skip a route that is `null` when joining; `e1` (`SPLINE_EDGE_CHAIN`) is missing in the same case. Regression test: the graph above.
