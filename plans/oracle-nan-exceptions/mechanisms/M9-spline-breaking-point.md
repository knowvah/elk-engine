<!-- SPDX-License-Identifier: EPL-2.0 -->

# M9: spline segments still name removed breaking points

| Field         | Value                                                                                                                |
| ------------- | -------------------------------------------------------------------------------------------------------------------- |
| Status        | new                                                                                                                  |
| Reports       | none open; eclipse-elk/elk#216 (closed) ends with "Still broken for the sloppy case though"; filed as knowvah/elk#52 |
| Cases         | 1 sweep throw, `compaction_oned/splines/moreThanOneStraightSegmentPath`                                              |
| Master result | `master` (`7da82fb1`) does the same                                                                                  |

**Mechanism.** A wrapped edge has three spline routes, each with an end node in its first and last segment. Joining them keeps the
breaking point dummies in those fields, and the dummies lose their layer. The check for sloppy routing, made only with
post-compaction, asks for the width of that layer.

**Origin.** `BreakingPointRemover.java:113-129` (joins without updating the segments) with `:179-180` (no layer any more).

**Traced.** `BPR remove start=[BREAKING_POINT]`, then
`FSB segment straight=false initial=true last=true source=[n1] target=[BREAKING_POINT]`, `layer null`. The node is the start dummy;
`BreakingPointRemover.java:180` took it out of its layer.

**Generality.** One cut and one bent edge are enough. `SLOPPY` throws. `CONSERVATIVE` and `CONSERVATIVE_SOFT` do not look at the
node, and give `NaN` from another defect: [M12](M12-wrapped-spline-constraints.md). That one was hidden behind this throw.

**Ruled out**

- `LongEdgeJoiner`: the long edge dummies it removes are never an end node of a route (`isNormalNode`).
- A label dummy as the end node: a labelled edge with the same options lays out; its route starts and ends at the real nodes.

## Fork issue

Filed as knowvah/elk#52, `queue:ready`. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/spline-segments-of-removed-breaking-points`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The threshold is from `767708e4` (2017-07-05), the remover from `895ca56d` (2017-01-26), its spline arm from `a9e345aa` (2018-04-30, "#216 fixed wrapping in combination with splines").

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M9-spline-breaking-point.md` and `decision-journal.md` (row `M9`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

`MULTI_EDGE` wrapping with sloppy splines (the default) and post-compaction throws a `NullPointerException` at `FinalSplineBendpointsCalculator.java:617`.

`SplineEdgeRouter.getSplinePath` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/p5edges/splines/SplineEdgeRouter.java:962-968`) notes the end nodes of a route in its first and last segment. Breaking points count as normal nodes, so a wrapped edge has three routes, and the segments at the cut name the breaking point dummies as `sourceNode` or `targetNode`.

`BreakingPointRemover` joins the three routes into one (`:113-129`) but leaves these fields and `initialSegment` / `lastSegment` as they are, and takes the dummies out of their layers (`:179-180`).

`FinalSplineBendpointsCalculator.segmentAllowsSloppyRouting` (`:584-612`) runs later. With a compaction strategy set it calls `segmentNodeDistanceThreshold(segment.targetNode)`, which reads `n.getLayer().getSize()`, and the layer is `null`. Traced: `remove start=[BREAKING_POINT #0]`, then `segment initial=true last=true source=[n1] target=[BREAKING_POINT #0]`, `layer null`.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
elk.layered.nodePlacement.strategy: SIMPLE
elk.layered.compaction.postCompaction.strategy: LEFT
elk.edgeRouting: SPLINES
elk.layered.wrapping.strategy: MULTI_EDGE
node n1 {
  layout [ size: 150, 20 ]
}
node n2
edge n1 -> n2
```

Removing any node, the edge, the size or any option gives a layout.

**What was checked**

- `postCompaction.strategy` `LEFT` and `EDGE_LENGTH` throw, with `SCANLINE` and `QUADRATIC` constraints. Without post-compaction, with `ORTHOGONAL`, `POLYLINE` or `SINGLE_EDGE` the graph lays out: the method returns early or is not reached.
- `splines.mode` `CONSERVATIVE` and `CONSERVATIVE_SOFT` do not reach this line, **but the result is all `NaN`**. That is another defect of the same three options, #51. Fixing only this one turns the exception into `NaN`, so take both.
- The node placer matters only because `BRANDES_KOEPF` and the others draw this edge straight. Of 1,500 small random graphs (most with the default placer) 219 throw here; with wrapping off none does.
- eclipse-elk/elk#216 ("Multi-edge graph wrapping broken for splines", closed) ends with "Still broken for the sloppy case though"; it may mean this. Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `FinalSplineBendpointsCalculator`, "wrapping splines" and "post compaction splines": no open report.

**Not checked**

- Whether the sloppy curve through a cut looks right when nothing throws. The joined middle route still carries `initialSegment` and `lastSegment` flags in the middle of the edge.

**Suggested direction** (not tried)

When `BreakingPointRemover` joins the routes, let only the first and the last segment of the joined route keep the flag and the node. Regression test: the graph above.
