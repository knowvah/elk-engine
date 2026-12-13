<!-- SPDX-License-Identifier: EPL-2.0 -->

# M5: cuts next to a label dummy

| Field         | Value                                                                                                          |
| ------------- | -------------------------------------------------------------------------------------------------------------- |
| Status        | known, fixed upstream after the pin; no new issue                                                              |
| Reports       | eclipse-elk/elk#1079, fixed by eclipse-elk/elk#1245 (`dd144ab9`)                                               |
| Cases         | 2 sweep throws at `BreakingPointRemover.java:116`, 3 recorder rows at `LabelDummySwitcher.java:705` and `:723` |
| Master result | the 2 throws are gone; the 3 rows still throw, by design                                                       |

## The sweep cases

**Mechanism.** The cut heuristics of the pin may put a cut right after the layer of a center label. With `MULTI_EDGE`, the edge
from the label dummy to the breaking point is then the first of the three pieces `BreakingPointRemover` joins. With splines only
the first edge of a route carries the route, and a label dummy does not start one, so the remover gets `null` and throws.

**Origin.** Nothing at the pin looks for label layers when it chooses a cut: `GraphStats.isCutAllowed` (`GraphStats.java:332-357`)
only asks for a single pair of connected nodes, and `ARDCutIndexHeuristic` and `MSDCutIndexHeuristic` do not ask at all. `dd144ab9` adds
the rule to `GraphStats`, uses it in both heuristics, and drops such cuts in `BreakingPointInserter` (`removeLabelAdjacentCuts`). The
symptom is at `BreakingPointRemover.java:116`.

**Causal chain.** (traced) cut 2 lies after the `LABEL` layer; `nodeStartEdge` starts at the `LABEL` dummy; its
`SPLINE_ROUTE_START` is `null`. (read) `SplineEdgeRouter.isQualifiedAsStartingNode` leaves label dummies out, so the route is stored
at the edge before the dummy.

**Repro**

```
elk.layered.wrapping.strategy: MULTI_EDGE
elk.edgeRouting: SPLINES
node n1
node n2
edge n2 -> n1 { label "x" { layout [ size: 102, 17 ] } }
```

Throws at the pin, lays out with the classes of `dd144ab9`, as do both sweep cases.

**Ruled out.** M11 has the same line from another cause (an edge from a NORTH or SOUTH port) and is not fixed by `dd144ab9`:
[M11](M11-spline-route-missing.md).

## The recorder rows

The three rows of `LabelDummySwitcher` (the `preserve_order` models `simpleLongEdges01`, `longConflictingExample`, `timedAutomaton`) use
`wrapping.strategy: SINGLE_EDGE`, `wrapping.cutting.strategy: MANUAL` with the cuts 2, 4, 6, and `wrapping.validify.strategy: NO`. Traced:
every cut lies next to a `LABEL` layer. The pin's `isCutAllowed` refuses cut 4 in all three rows, but allows cut 2 in two of them; the
label rule of `dd144ab9` refuses them all. The rows throw as before with `dd144ab9`, because only `BreakingPointInserter` (`MULTI_EDGE`)
drops such cuts when validify is off, and `SingleEdgeGraphWrapper` does not.

**The same lines without `MANUAL` and `NO`.** With default options the two lines are eclipse-elk/elk#1079 itself: this graph throws
`NoSuchElementException` at `LabelDummySwitcher.java:705`, a chain of three such nodes at `:723`, the port in the same two methods, and
both lay out with `dd144ab9`.

```
elk.layered.wrapping.strategy: SINGLE_EDGE
node n1 { layout [ size: 60, 20 ] }
node n2 { layout [ size: 60, 20 ] }
edge n1 -> n2 { label "x" { layout [ size: 30, 10 ] } }
```

**By design, dropped.** This is about the three rows only. `ValidifyStrategy.NO` says "Do not touch my cuts!", and the caller chose
these cuts. The cut list (`wrapping.cutting.cuts`) cannot even be given in `.elkt` ("IDataType class expected for layout option"),
so these rows have no repro through the normal entry point (stop condition 7).
