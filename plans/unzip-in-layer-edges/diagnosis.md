<!-- SPDX-License-Identifier: EPL-2.0 -->

# Item 1 of #148: layer unzipping breaks a layer whose nodes belong together

**Is it a bug? Yes.** `InvertedPortProcessor` states that "the following phases must support in-layer connections for this to work", and the
option text of the unzipper promises to split a layer "while maintaining the existing ordering of nodes and edges after crossing minimization". Neither the option texts, the
blog post of 0.9.2 nor the discussions of the four pull requests exclude port sides or a router. **What should happen:** the graph lays out, and no edge runs
through a node. For U1 and U2 below the routers need no change: the unzipper must leave such a layer whole (or keep its joined nodes together). U3
needs a change of its own, in `PolylineEdgeRouter` or by not adding a sub-layer without a node. See [What should happen](#what-should-happen).

The trace found three defects, each with its own origin:

| | Defect | Symptom |
| --- | --- | --- |
| U1 | An **in-layer edge** is split as if it went to the next or previous layer | exception with every router, edges through nodes, detours. Item 1 of #148 |
| U2 | A **north/south port dummy** is separated from its node | exception with `SPLINES`, edges through the node with the others |
| U3 | A sub-layer can hold **only dummies**; `PolylineEdgeRouter` sets no bend point in a layer without width | edges through nodes with `POLYLINE` |

The sections up to [Repro](#repro) describe U1. [U2](#u2-north-and-south-ports) and [U3](#u3-sub-layers-of-dummies-only) follow.

Oracle `8bca22f4` with patches 0001-0004, JDK 21.0.1, macOS arm64. "Shadow" is a run with instrumented copies of `ElkLayered`,
`AlternatingLayerUnzipper` and `SplineEdgeRouter` ahead of the oracle jars. Without the trace variable the shadow run printed the same
result as the plain oracle for each of the 39 graphs of the rule-out set (compared by the hash of the exported JSON).

Paths below are in `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/` of `knowvah/elk`.

## Mechanism

`InvertedPortProcessor` gives the edge of an inverted port a dummy **in the layer of its node**, so this layer holds an edge between two of
its own nodes (an in-layer edge). `AlternatingLayerUnzipper` moves every node of a layer to a sub-layer of its own, and `shiftNode` treats
every edge of the node as an edge to the previous or the next layer: it puts a chain of long edge dummies between them. For an in-layer edge
this is wrong at both ends. The edge now leaves a WEST port to the right, and a dummy's EAST port to the left. The spline router finds no
segment for such an edge and throws; the other routers draw it.

## Origin

`intermediate/unzipping/AlternatingLayerUnzipper.java:264-270`, the loop over the outgoing edges in `shiftNode`, and `:229-240`, the same loop
over the incoming edges. Neither looks at the layer of the other end. `process` (`:119-133`) has assigned the sub-layers by list position
before, also without looking at edges.

`SplineEdgeRouter.getSplinePath` (`:956`) is only where it shows.

## Causal chain

1. `W.p` is an output on the WEST side. `InvertedPortProcessor` inserts `d1`: `W.p -> d1` stays in layer 0, `d1 -> T` goes on. The layering is
   correct at this point: the Javadoc of the class says that later phases "must support in-layer connections".
2. The layer `[W, d1]` has two nodes, `layerSplit` is 2, so the unzipper splits it.
3. `shiftNode(W, 0)`: `W` stays. Its outgoing in-layer edge gets the dummy `d2` in sub-layer 1. Now `W.p` (WEST) `-> d2` runs to the right, and
   `d2` (EAST) `-> d1` runs back to the left. **These are the first wrong edges.**
4. `shiftNode(d1, 1)`: `d1` moves to sub-layer 1, its incoming edge gets `d3` in sub-layer 0. The chain is `W`(0), `d2`(1), `d3`(0), `d1`(1).
5. `SplineEdgeRouter.clearThenFillMappings` looks at outgoing edges of EAST ports towards the right layer and of WEST ports towards the left
   layer. For both wrong edges the target is in neither layer of the pair: "Unhandled situation" (`:398-402`, `:445-449`), the edge is dropped
   from `edgesRemainingLayer` and gets no `SplineSegment`. `W.p -> d2` was already added to `startEdges`.
6. `getSplinePath` follows the chain from that start edge, `edgeToSegmentMap.get` gives `null`, and `:956` throws.

## Trace

The minimal graph, with `d1` from `InvertedPortProcessor` and `d2`, `d3` from the unzipper:

```
## before AlternatingLayerUnzipper
  L0 [W, d1]
  L1 [T]
    W.WEST -> d1.WEST  L0->L0 in-layer
    d1.EAST -> T.WEST  L0->L1
## layer 0: after shiftNode(W, targetLayer=0)
  L0 [W, d1]
  L1 [d2]
    W.WEST -> d2.WEST  L0->L1 BAD sides
    d1.EAST -> T.WEST  L0->outside
    d2.EAST -> d1.WEST  L1->L0 BAD backwards
## layer 0: after shiftNode(d1, targetLayer=1)
  L0 [W, d3]
  L1 [d2, d1]
    W.WEST -> d2.WEST  L0->L1 BAD sides
    d2.EAST -> d3.WEST  L1->L0 BAD backwards
    d3.EAST -> d1.WEST  L0->L1
    d1.EAST -> T.WEST  L1->outside
clearThenFillMappings(left=null, right=L_0[n_W, n(long_edge)_1]) drops W.WEST -> d2.WEST startEdge=true
clearThenFillMappings(left=L_1[n(long_edge)_0, n(long_edge)_1], right=L_2[n_T]) drops d2.EAST -> d3.WEST startEdge=false
getSplinePath W.WEST -> d2.WEST segment=false
```

The graph of #148 gives the same chain (`W`, `d5`, `d6`, `d2` there). In R1 of `decisions.md` the dummy comes first in the layer
(`[d1, W]`), so `d1` **and** `W` both go to sub-layer 0 (a long edge dummy resets the alternation), and the chain is `W`(0), `d5`(1), `d1`(0): still
wrong after the one step `shiftNode(W, 0)`. So the planning hypothesis was right about the cause, and its chain was right for #148 but not for
R1. Two nodes in **one** sub-layer are not safe either.

An input on an EAST port is the mirror image. `d1.EAST -> W.EAST` is the in-layer edge; with `W` in sub-layer 0 and `d1` in sub-layer 1 the edge
runs backwards from an EAST port.

**The one arrangement that survives.** If the node with the WEST output lands in the last sub-layer and its dummy in the first one, neither loop of `shiftNode` touches the edge, and it runs from the WEST port to the layer on the left, which every router supports. With 0, 1, 2 and 3 other
nodes above `W` in the layer (their order fixed by the model order), the result alternates: throws, lays out, throws, lays out. So adding one
unrelated node can hide the exception. For an EAST input all four throw.

## Ruled out

One change each to the R1 graph, `SPLINES`:

| Change | Result | So |
| --- | --- | --- |
| `layerUnzipping.strategy` NONE | lays out | the unzipper is needed |
| `layerSplit` 1 | lays out, in-layer edge present | the router handles an in-layer edge |
| `layerSplit` 3 on the layer of two nodes | lays out, in-layer edge present | only a layer that is really split breaks |
| `layerSplit` 3 on a layer with three nodes | throws | not special to 2 |
| `minimizeEdgeLength` true | lays out | the heuristic skips the layer |
| both ports EAST | lays out | no inverted port, no in-layer edge |
| `resetOnLongEdges` false | lays out | traced: `d1` in the first sub-layer, `W` in the last one, the arrangement above |
| `portConstraints` FIXED_ORDER, FIXED_RATIO, FIXED_POS | throws | any constraint that fixes the side |
| `portConstraints` FREE or unset | lays out | no inverted port |
| `splines.mode` CONSERVATIVE, CONSERVATIVE_SOFT, SLOPPY | throws | not a matter of the mode |
| `ORTHOGONAL`, `POLYLINE` | lay out, with the same wrong edges | see [Other symptoms](#other-symptoms) |

- **A cycle in the graph**: not needed; the minimal graph has one edge.
- **Incoming and outgoing edges on one port** (what the comment in `clearThenFillMappings` guesses): no port here has both.
- **`InvertedPortProcessor`**: the layering it returns holds only edges that a router supports, as the runs with an unsplit layer show.

## Repro

The smallest graph, smaller than R1:

```
algorithm: layered
elk.edgeRouting: SPLINES
elk.layered.layerUnzipping.strategy: ALTERNATING
node W {
  portConstraints: FIXED_SIDE
  port p { ^port.side: WEST }
  port q
}
node T
edge W.p -> T
```

`java.lang.NullPointerException: Cannot assign field "sourcePort" because "segment" is null` at `SplineEdgeRouter.java:956`.

| Removed | `W.p -> T`, side WEST | `T -> W.p`, side EAST |
| --- | --- | --- |
| nothing | throws | throws |
| `algorithm: layered` | throws (it is the default) | throws |
| `elk.edgeRouting` | lays out | lays out |
| `layerUnzipping.strategy` | lays out | lays out |
| `portConstraints` | lays out | lays out |
| `port.side` of `p` | lays out | lays out |
| port `p` (edge at `W`) | lays out | lays out |
| port `q` | lays out | lays out |
| the edge | lays out | lays out |
| `T` and the edge | lays out | lays out |

`algorithm` stays in the repro for clarity. The unused port `q` is needed because `EdgeAndLayerConstraintEdgeReverser` (`:172-209`) reverses the
edges of a node when **all** its ports are inverted; the layer order is then `T`, `W`, and no port is inverted any more.

**The port** gives the oracle's result on every graph of this file: it throws a `TypeError` where the oracle throws, and every other layout is equal
(largest difference 0).

## Other symptoms

Same origin, no spline router involved.

**Wrong routes.** `W.p -> T` with two 30 × 30 nodes and `ORTHOGONAL`: the edge leaves the WEST port at (12,32) and runs **through `W`** to (72,32), (72,52),
(82,52). Without unzipping it goes around: (22,32), (12,32), (12,52), (72,52). In the graph of #148 it is the detour of D3: 208 × 75 against 168 × 65.

**An exception with the default router.** Nobody had reported this one:

```
algorithm: layered
elk.layered.layerUnzipping.strategy: ALTERNATING
node V
node W {
  portConstraints: FIXED_SIDE
  port a { ^port.side: WEST }
  port b { ^port.side: WEST }
  port c
}
node T {
  port t
}
edge W.a -> T.t
edge V -> T.t
edge W.b -> T
```

`java.lang.NullPointerException: Cannot invoke "java.lang.Double.doubleValue()" because "bal.shift[bal.sink[v.id].id]" is null` at `BKCompactor.java:142`
(`horizontalCompaction`). Removing any node, port, edge, side, the port constraints or the unzipper gives a layout.

Traced: after the unzipper the layers are `[d2, W, d7, V]`, `[d3, d5, d6, d1, d8]`, `[T]`, and `d6 -> d2` and `d5 -> d7` run from layer 1 back to layer 0. `NeighborhoodInformation`
therefore lists `d6`, a node of the layer to the **right**, as the left neighbour of `d2`. `BKAligner` goes through the layers once from left to right and puts
`d7` (layer 0) into the block of `d5` (layer 1). Two blocks then require each other to be above: the class graph has `W -> V` and `V -> W`.
`BKCompactor.placeClasses` (`:337-381`) only reaches classes whose `indegree` drops to 0, so both keep a `classShift` of `null`, and `:142` unboxes it.

`MULTI_EDGE` wrapping makes in-layer edges as well: `BreakingPointProcessor` runs before the unzipper in the same slot. A chain of eight nodes
`a` to `h` with a second edge `b -> g`, wrapping, unzipping and `aspectRatio: 1.0` fails at the same line with every router, and the trace shows a class cycle again. The chain alone does not
(corrected in the review, 2026-12-13; the copy of knowvah/elk#55 below says only "a chain of eight nodes").

## U2: north and south ports

```
algorithm: layered
elk.edgeRouting: SPLINES
elk.layered.layerUnzipping.strategy: ALTERNATING
node W {
  portConstraints: FIXED_SIDE
  port p { ^port.side: NORTH }
}
node T
edge T -> W.p
```

The same exception at `SplineEdgeRouter.java:956`, with **no** in-layer edge. Every removal except `algorithm` lays out.

- **Mechanism.** `NorthSouthPortPreprocessor` puts a dummy for `p` above `W`, in the same layer, and connects the edge to the dummy. The two are tied by a property
  (`ORIGIN`) only. The unzipper gives the dummy sub-layer 0 and `W` sub-layer 1. With splines `NorthSouthPortPostprocessor` runs **before** the
  router and reconnects the edge to `W.p`, which is now two layers away from `T`.
- **Origin.** `AlternatingLayerUnzipper.java:119-133`: the sub-layer follows from the position in the list, not from the node a dummy belongs to.
- **Chain.** An edge that spans two layers has no target in either layer of a pair (`:398-402`), gets no segment, and `getSplinePath` unboxes `null`.
- **Other routers.** `ORTHOGONAL`, two 30 × 30 nodes: the edge runs (42,27), (97,27), (97,12), that is, through `W` (82 to 112, 12 to 42) and into the port from inside the node.
  An output on the SOUTH side is drawn through the node too. A NORTH output and a SOUTH input are drawn without a crossing.
- **Isolated from U1.** Candidate A below repairs all in-layer cases and none of these.
- `685_hierarchicalSpike.elkt` (an external NORTH port) throws at `SplineSegment.java:247` for the same reason and lays out when the layer stays whole. The same line fails
  for such ports without unzipping on 9 other models; that is the known case of `docs/conformance.md`, not this one.

## U3: sub-layers of dummies only

```
algorithm: layered
elk.edgeRouting: POLYLINE
elk.layered.layerUnzipping.strategy: ALTERNATING
node S { layout [ size: 30, 30 ] }
node A { layout [ size: 30, 30 ] }
node B { layout [ size: 30, 30 ] }
node C { layout [ size: 30, 30 ] }
node T { layout [ size: 30, 30 ] }
edge S -> A
edge S -> T
edge A -> B
edge A -> C
edge A -> T
edge B -> T
```

`S -> T` goes from (66.1,103) straight to (218.5,59.5), through `C` (139.8 to 169.8, 63 to 93). Without unzipping it has one more bend point, (149.8,103), and passes
below `C`. Removing any edge or `C` removes the crossing.

- **Mechanism.** The layer is `[B, d, C, d]`. A long edge dummy resets the alternation, so `B` and `C` both go to sub-layer 0 and sub-layer 1 holds three dummies (the two `d` and the one that
  the unzipper puts on `B -> T`): its width is 0.
  `PolylineEdgeRouter.processNode` (`:359-362`) sets no bend point where the port is at most `slopedEdgeZoneWidth` away from the border of its layer. In a layer of width 0 that
  is every dummy, at any setting. `addBendPoint` (`:469`) would also refuse, since the point equals the anchor. When `LongEdgeJoiner` removes the dummy, the place it kept free is lost.
- **Origin.** The unzipper creates a layer that the router's shortcut (`e1a7283d`, 2018, eclipse-elk/elk#341) could rely on not to exist: a layer of the layering always holds a node.
- **Proof.** A shadow router that sets the bend point at the dummies of such a layer draws the edge below `C`, does not change any of the 1,448 models without unzipping, and removes
  every crossing that U1 and U2 leave in the corpus (table below). `elk.layered.unnecessaryBendpoints: true` hides the defect for a user.
- `resetOnLongEdges: false` still shows it on this graph.

## Reach

**What puts an edge into a layer before phase 4** (from `GraphConfigurator` and the producers, one graph each):

| Producer | With unzipping |
| --- | --- |
| WEST output, EAST input, both on one edge, two on one node, a hyperedge, a node in a child graph | throws with `SPLINES`; crossings or detours with the others |
| feedback edge with fixed sides | the same |
| `MULTI_EDGE` wrapping | throws at `BKCompactor.java:142` with every router |
| `SINGLE_EDGE` wrapping, self loops, labels, EAST and WEST external ports | no in-layer edge to split, lays out |
| interactive layering | none (read, not run) |

**Corpus.** elk-models at `ac5af2b`, all 1,448 models (898 `.elkt`, 550 `.json`), every parent set to `layered`, seed 1, `resetOnLongEdges` and the heuristic at their defaults. "Crossing" means
that the model has more edge segments through a node without children than without unzipping.

| Result with `ALTERNATING` | `SPLINES` | `ORTHOGONAL` | `POLYLINE` |
| --- | --- | --- | --- |
| lays out, no new crossing | not counted (control points) | 1,017 | 851 |
| lays out, new crossings | not counted | 355 | 501 |
| lays out, total | 878 | 1,372 | 1,352 |
| `SplineEdgeRouter.getSplinePath:956`, in-layer edge | 404 | — | — |
| `SplineEdgeRouter.getSplinePath:956`, no in-layer edge (U2) | 87 | — | — |
| `BKCompactor.horizontalCompaction:142`, in-layer edge | 66 | 73 | 92 |
| `SplineSegment.anchorY:247` (U2) | 1 | — | — |
| throws without unzipping too | 12 | 3 | 4 |
| **sum** | **1,448** | **1,448** | **1,448** |

With `SPLINES` 558 of the 1,436 models that otherwise lay out throw, and 470 of the 478 models with an in-layer edge do. "Throws without unzipping too" are known: `SplineSegment.java:247` (9),
`BetweenLayerEdgeTwoNodeCrossingsCounter.java:283` (2, 0, 3), `ElkGraphImporter.java:1205` (1 each), and `ScanlineConstraintCalculator.java:177` (2, `ORTHOGONAL`).

The plain oracle and the shadow classes gave the same result for all 1,448 models with `SPLINES`.

**Port against oracle.** Every graph of this file and the variants around them (about 70 graphs, six configurations): both throw, or both lay out with a largest difference of 0.

## History

- `ad04950f` (2024-07-18, eclipse-elk/elk#1052) added the unzipper with the loops of U1, the assignment of U2 and the reset that makes the layers of U3. eclipse-elk/elk#1094 (`95417f0a`) renamed the
  strategy, eclipse-elk/elk#1150 (`dcbe972a`) added the heuristic. None of them changed those lines.
- `b1aca40b` (2026-07-09, eclipse-elk/elk#1170) changed `nodes > N` to `nodes >= N`. With the older test in a shadow class the minimal graphs of U1 and U2 lay out, because a
  layer of two nodes was not split. **It did not introduce the defect:** larger layers threw before too (two WEST outputs on one node; the `BKCompactor` graph above; the graph of U3).
  On the corpus the older test still throws for 502 models with `SPLINES` (558 now) and 77 with `ORTHOGONAL` (73 now). The `ORTHOGONAL` counts go the
  other way because they are not nested: 71 models throw with both tests, 6 only with the older one and 2 only with the newer one, all at `BKCompactor.java:142`.
  Both tests split the larger layers; the newer one also splits the layers of two nodes, which gives other layers. Why the class cycle is then absent in the 6 models was not traced.
- Upstream `master` (`7da82fb1`) has not changed these classes. All repros were run with the classes that did change, with the same results.
- **Documentation.** Option text: "... unzipping a layer into multiple sublayers while maintaining the existing ordering of nodes and edges after crossing minimization". Blog post:
  "It evenly distributes the nodes into several sub-layers". Neither they nor the four pull requests mention inverted ports, in-layer edges, north/south ports or splines. `AlternatingLayerUnzipperTest` has no
  graph with port sides.

## What should happen

The candidates A and B of [D5](decisions.md#d5), as shadow unzippers; with the dummies of U2 they are A+ and B+:

| | A layer is ... |
| --- | --- |
| A | not split when it holds an in-layer edge |
| A+ | A, and also not split when it holds a north/south port dummy |
| B+ | split, but nodes joined by an in-layer edge, and a north/south dummy with its node, stay in one sub-layer |

| Corpus, `ALTERNATING` | now | A | A+ | B+ |
| --- | --- | --- | --- | --- |
| `SPLINES`: throws that unzipping adds | 558 | 153 | **0** | 1 |
| `ORTHOGONAL`: throws / models with new crossings | 73 / 355 | 0 / 91 | **0 / 0** | 0 / 0 |
| `POLYLINE`: throws / models with new crossings | 92 / 501 | 0 / 290 | 0 / 202 | 0 / 298 |
| `POLYLINE`, A+ with the bend points of U3 | | | **0 / 0** | |

- **A does not touch other graphs.** For all models without an in-layer edge the output equals the oracle's: 970 of 970, 963 of 964 and 964 of 964. The one exception,
  `213_componentsCompaction`, has a `NaN` layout (knowvah/elk#45) that differs from run to run on the plain oracle too.
- **A+ is the suggestion.** It is the smallest change, it is like the heuristic's `continue` (`:97-100`), and no case is left. It gives up the split for layers with such ports: the unzipped size stays a size the user
  can get today with `layerSplit: 1` on that layer.
- **B+** keeps the split but is larger, needs the groups in the assignment **and** in `shiftNode`, and leaves one exception.
- **C** (reject the combination) is not supported by the evidence: most models lay out well, and the defect depends on one layer, not on the option pair.
- **A null check in `SplineEdgeRouter` is not a fix.** It leaves the wrong edges, the exception in `BKCompactor` and the edges through nodes.
- U3 needs its own change, in the router or by not adding a sub-layer without a node. Only the first was tried.

For U3, the last row is a shadow router that sets the bend points in layers of width 0 that hold only long edge and external port dummies. With long edge
dummies alone 10 of the 202 models are left, all with external ports. The wider variant changes one model **without** unzipping (one more bend point in
`content_centered_with_external_ports.elkt`), the narrow one none.

## Values the tests hold

From `tools/oracle/run.sh`, written down before the port ran. `AlternatingLayerUnzipperSites.test.ts` builds the same graphs from ELK JSON; nodes without a size in the table's
graph `two` have none, all others are 30 × 30. An edge is the list of its points (x, y, x, y, …). Five more runs of the oracle gave the same output for every graph.

| Graph | Strategy, router | Root | `W` | Edges |
| --- | --- | --- | --- | --- |
| `W.p -> T`, `p` WEST | `ALTERNATING`, `ORTHOGONAL` | 124 × 79 | 12, 12 | `e` 12, 32, 72, 32, 72, 52, 82, 52 |
| | `NONE`, `ORTHOGONAL` | 114 × 79 | 22, 12 | `e` 22, 32, 12, 32, 12, 52, 72, 52 |
| `T -> W.p`, `p` NORTH | `ALTERNATING`, `ORTHOGONAL` and `POLYLINE` | 124 × 54 | 82, 12 | `e` 42, 27, 97, 27, 97, 12 |
| | `ALTERNATING`, `SPLINES` | throws at `SplineEdgeRouter.java:956` | | |
| | `NONE`, `ORTHOGONAL` and `POLYLINE` | 104 × 79 | 62, 37 | `e` 42, 27, 77, 27, 77, 37 |
| | `NONE`, `SPLINES` | 104 × 79 | 62, 37 | `e` 42, 27, 52, 27, 77, 27, 77, 37 |
| `two`: the `BKCompactor` graph | `ALTERNATING`, `ORTHOGONAL` | throws at `BKCompactor.java:142` | | |
| | `NONE`, `ORTHOGONAL` | 74 × 54 | 32, 22 | `e1` 32, 22, 22, 22, 22, 32, 62, 32; `e2` 32, 42, 42, 42, 42, 32, 62, 32; `e3` 32, 22, 12, 22, 12, 12, 52, 12, 52, 32, 62, 32 |
| the eight nodes with `b -> g`, `MULTI_EDGE` | `ALTERNATING`, all three routers | throws at `BKCompactor.java:142` | | |
| the graph of U3 (`W` is its `C`) | `ALTERNATING`, `POLYLINE` | 260.5 × 116 | 139.8, 63 | `e0` 42, 82.5, 66.1, 103, 218.5, 59.5; `e1` 42, 72.5, 66.1, 52; `e2` 96.1, 44.5, 139.8, 27; `e3` 96.1, 59.5, 139.8, 78; `e4` 96.1, 52, 218.5, 52; `e5` 169.8, 27, 218.5, 44.5 |
| | `NONE`, `POLYLINE` | 220.5 × 116 | 119.8, 63 | `e0` 42, 82.5, 66.1, 103, 149.8, 103, 178.5, 59.5; `e1` 42, 72.5, 66.1, 52; `e2` 96.1, 44.5, 119.8, 27; `e3` 96.1, 59.5, 119.8, 78; `e4` 96.1, 52, 178.5, 52; `e5` 149.8, 27, 178.5, 44.5 |
| `W.p -> T`, `p` WEST, one node `V0 -> T` above `W` (`considerModelOrder.strategy: NODES_AND_EDGES`) | `ALTERNATING`, `ORTHOGONAL` | 154 × 95 | 62, 42 | `v0` 42, 27, 112, 27; `e` 62, 52, 52, 52, 52, 82, 102, 82, 102, 37, 112, 37 |
| | `ALTERNATING`, `SPLINES` | 154 × 95 | 62, 42 | lays out; with no node and with two nodes above `W` it throws at `SplineEdgeRouter.java:956`, with three it lays out |

The graph `two` throws at `BKCompactor.java:142` with the default router only: with `POLYLINE` it lays out, with `SPLINES` it throws at `SplineEdgeRouter.java:956`.

## Not checked

- Hit counts for `SPLINES`: the route has control points, not the drawn curve.
- `layerSplit` above 2 on the corpus (only on single graphs), `interactive` layering with unzipping, and `TOPDOWN` layouts.
- Whether a layer that stays whole makes a drawing worse than users of unzipping accept; only sizes and crossings were measured.

## Fork issue

Filed on 2026-12-13 with `queue:ready` (ruling R2), one issue per defect. Each repro was copied out of the filed issue and run with `tools/oracle/run.sh`.

| Defect | Issue |
| --- | --- |
| U1 | knowvah/elk#55 |
| U2 | knowvah/elk#56 |
| U3 | knowvah/elk#57 |
| Item 2 | knowvah/elk#58 ([components-nan.md](components-nan.md)) |

### knowvah/elk#55

**Branch:** `fix/unzip-in-layer-edges`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repros were run with its changed classes). The code is from `ad04950f` (2024-07-18, eclipse-elk/elk#1052).

**Found by:** knowvah/elk-engine#148, item 1. Evidence: `plans/unzip-in-layer-edges/diagnosis.md` (U1) and `decision-journal.md` (rows `T1`, `T2`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#148.

**Defect**

With `layerUnzipping.strategy: ALTERNATING`, an output on a WEST port or an input on an EAST port breaks the layout: a `NullPointerException` in the node placer (any edge router) or in the spline router, or an edge drawn through its own node.

`InvertedPortProcessor` puts the dummy of an inverted port into the layer of its node, so the layer holds an edge between two of its own nodes. Its Javadoc says that "the following phases must support in-layer connections for this to work". `AlternatingLayerUnzipper` does not. `shiftNode` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/unzipping/AlternatingLayerUnzipper.java:229-240` incoming, `:264-270` outgoing) puts long edge dummies on every edge of the node, as if it went to the previous or next layer. Traced for `W.p -> T` below, `d1` being the dummy of the inverted port: `W`(0) -> `d2`(1) -> `d3`(0) -> `d1`(1). One edge leaves a WEST port to the right, one runs back to the left.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

1. With the default edge router:

```
algorithm: layered
elk.layered.layerUnzipping.strategy: ALTERNATING
node V
node W {
  portConstraints: FIXED_SIDE
  port a { ^port.side: WEST }
  port b { ^port.side: WEST }
  port c
}
node T {
  port t
}
edge W.a -> T.t
edge V -> T.t
edge W.b -> T
```

```
java.lang.NullPointerException: Cannot invoke "java.lang.Double.doubleValue()" because "bal.shift[bal.sink[v.id].id]" is null
	at org.eclipse.elk.alg.layered.p4nodes.bk.BKCompactor.horizontalCompaction(BKCompactor.java:142)
```

Because of the edges that run back, a node gets a left neighbour from the layer to its right (`NeighborhoodInformation`), the classes of the placer need each other (`W -> V`, `V -> W`), and `placeClasses` (`:337-381`) never sets their shift.

2. With splines, one edge is enough:

```
algorithm: layered
elk.edgeRouting: SPLINES
elk.layered.layerUnzipping.strategy: ALTERNATING
node W {
  portConstraints: FIXED_SIDE
  port p { ^port.side: WEST }
  port q
}
node T
edge W.p -> T
```

```
java.lang.NullPointerException: Cannot assign field "sourcePort" because "segment" is null
	at org.eclipse.elk.alg.layered.p5edges.splines.SplineEdgeRouter.getSplinePath(SplineEdgeRouter.java:956)
```

`clearThenFillMappings` (`:398-402`, `:445-449`) drops the wrong edges as "Unhandled situation", so they get no segment.

3. Without an exception: the second graph with `ORTHOGONAL` and `layout [ size: 30, 30 ]` on both nodes. The edge goes (12,32), (72,32), (72,52), (82,52), through `W` at (12,12). Without unzipping it goes around `W`.

In the first two graphs, removing any node, port, edge, side or option except `algorithm` removes the exception. The unused port (`c`, `q`) is needed: `EdgeAndLayerConstraintEdgeReverser` reverses the edges of a node whose ports are all inverted.

**What was checked**

- `T -> W.p` with `p` on the EAST side fails in the same way. `layerSplit: 1`, `layerUnzipping.strategy: NONE` and `minimizeEdgeLength: true` (which skips the layer) lay out. `splines.mode` makes no difference.
- `MULTI_EDGE` wrapping creates in-layer edges too, and runs before the unzipper: a chain of eight nodes throws at `BKCompactor.java:142` with every router.
- All 1,448 graphs of elk-models (`ac5af2b`) with `ALTERNATING`: 470 of the 478 that have an in-layer edge throw with `SPLINES` (404 in `getSplinePath`, 66 in `BKCompactor`); with `ORTHOGONAL` 73 throw, with `POLYLINE` 92.
- eclipse-elk/elk#1170 (`b1aca40b`, `nodes > N` to `nodes >= N`) did not introduce it. It made layers of two nodes split, so the second graph fails since then; the first one fails with the old test too.
- The option texts, the 0.9.2 blog post and eclipse-elk/elk#1052, eclipse-elk/elk#1094, eclipse-elk/elk#1150 and eclipse-elk/elk#1170 exclude neither port sides nor a router. `AlternatingLayerUnzipperTest` has no graph with port sides.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for unzipping, `AlternatingLayerUnzipper`, `getSplinePath`, `BKCompactor` and inverted ports: no report. eclipse-elk/elk#276 is about the looks of inverted ports.

**Not checked**

- `layerSplit` above 2 on the corpus, interactive layering, top-down layout.
- Whether a layer that is left whole is acceptable for users who want unzipping; only sizes, exceptions and crossings were measured.

**Suggested direction** (tried with replaced classes, not as a patch)

Do not split a layer that holds an in-layer edge, like the `continue` of the heuristic (`:97-100`). On elk-models this removes every exception with an in-layer edge, and the output of every graph without one stays the same (but for one `NaN` layout that differs from run to run anyway, #45). Keeping the joined nodes in one sub-layer also works and still splits the layer, but needs changes in the assignment and in `shiftNode`.

A null check in `SplineEdgeRouter` is not a fix: the exception in `BKCompactor` and the edges through nodes stay.

Regression tests: the three graphs above. The north/south port case is a second defect in the same class, with its own issue (#56); one `continue` can cover both.

### knowvah/elk#56

**Branch:** `fix/unzip-north-south-dummy`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The code is from `ad04950f` (2024-07-18, eclipse-elk/elk#1052).

**Found by:** knowvah/elk-engine#148. Evidence: `plans/unzip-in-layer-edges/diagnosis.md` (U2) and `decision-journal.md` (row `T2`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#148.

**Defect**

With `layerUnzipping.strategy: ALTERNATING`, an edge at a NORTH or SOUTH port throws a `NullPointerException` with `SPLINES`, and runs through its own node with `ORTHOGONAL` and `POLYLINE`.

`NorthSouthPortPreprocessor` puts a dummy for the port next to its node, in the same layer. Only a property (`ORIGIN`) ties the two. `AlternatingLayerUnzipper.process` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/unzipping/AlternatingLayerUnzipper.java:119-133`) assigns sub-layers by the position in the list, so the dummy and the node end up in different layers. Traced: `[dummy, W]` becomes `[dummy]`, `[W]`.

With splines, `NorthSouthPortPostprocessor` runs before the router and connects the edge to the port of `W` again. The edge now spans two layers, `clearThenFillMappings` finds its target in neither of them (`SplineEdgeRouter.java:398-402`), it gets no segment, and `getSplinePath` fails.

This is not the in-layer edge defect of #55: no edge lies inside the layer here, and a fix for in-layer edges alone leaves all of these cases.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
algorithm: layered
elk.edgeRouting: SPLINES
elk.layered.layerUnzipping.strategy: ALTERNATING
node W {
  portConstraints: FIXED_SIDE
  port p { ^port.side: NORTH }
}
node T
edge T -> W.p
```

```
java.lang.NullPointerException: Cannot assign field "sourcePort" because "segment" is null
	at org.eclipse.elk.alg.layered.p5edges.splines.SplineEdgeRouter.getSplinePath(SplineEdgeRouter.java:956)
```

Removing any node, port, edge, side or option except `algorithm` removes the exception.

With `ORTHOGONAL` and `layout [ size: 30, 30 ]` on both nodes the edge goes (42,27), (97,27), (97,12): through `W` (x 82 to 112, y 12 to 42), into the port from inside the node. Without unzipping it enters from above.

**What was checked**

- `ORTHOGONAL`: an input on the NORTH side and an output on the SOUTH side run through the node; an output on the NORTH side and an input on the SOUTH side do not.
- `layerSplit: 1`, and `layerSplit: 3` on this layer of two nodes, lay out.
- All 1,448 graphs of elk-models (`ac5af2b`) with `SPLINES` and `ALTERNATING`: 88 without any in-layer edge throw because of this; with the in-layer defect fixed it is 153. With `ORTHOGONAL` 91 graphs then still have more edge segments through nodes than without unzipping.
- `tickets/layered/685_hierarchicalSpike.elkt` is one of them: an external NORTH port, at `SplineSegment.java:247`.
- eclipse-elk/elk#1170 (`nodes > N` to `nodes >= N`) made this layer of two nodes split; larger layers failed before.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for unzipping, `AlternatingLayerUnzipper`, `getSplinePath` and north/south dummies: no report.

**Not checked**

- `layerSplit` above 2 on the corpus, interactive layering, top-down layout.

**Suggested direction** (tried with replaced classes, not as a patch)

Do not split a layer that holds a `NORTH_SOUTH_PORT` dummy. Together with the same rule for in-layer edges (#55) this removes every exception that unzipping adds on elk-models with all three routers, and every new edge through a node with `ORTHOGONAL`. Keeping the dummy in the sub-layer of its node also works and still splits the layer, but left one exception (`685_hierarchicalSpike.elkt`).

Both issues change the same method, so fix them one after the other or together.

### knowvah/elk#57

**Branch:** `fix/polyline-dummy-only-layer`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The router's shortcut is from `e1a7283d` (2018-08-07, eclipse-elk/elk#341), the layers that break it from `ad04950f` (2024-07-18, eclipse-elk/elk#1052).

**Found by:** knowvah/elk-engine#148. Evidence: `plans/unzip-in-layer-edges/diagnosis.md` (U3) and `decision-journal.md` (row `T2`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#148.

**Defect**

With `POLYLINE` and `layerUnzipping.strategy: ALTERNATING`, a long edge can run straight through a node.

`AlternatingLayerUnzipper.process` (`:119-133`) starts again at the first sub-layer after every long edge dummy (`resetOnLongEdges`, default true). For a layer `[B, d, C, d]` both nodes go to the first sub-layer, and the second one holds only dummies. Its width is 0.

`PolylineEdgeRouter.processNode` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/p5edges/PolylineEdgeRouter.java:359-362`) sets no bend point where a port is at most `slopedEdgeZoneWidth` away from the border of its layer. In a layer of width 0 that is true for every dummy. `addBendPoint` (`:469`) would refuse as well, because the point equals the anchor of the port. `LongEdgeJoiner` then removes the dummy, and the place it kept free for the edge is lost.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
algorithm: layered
elk.edgeRouting: POLYLINE
elk.layered.layerUnzipping.strategy: ALTERNATING
node S { layout [ size: 30, 30 ] }
node A { layout [ size: 30, 30 ] }
node B { layout [ size: 30, 30 ] }
node C { layout [ size: 30, 30 ] }
node T { layout [ size: 30, 30 ] }
edge S -> A
edge S -> T
edge A -> B
edge A -> C
edge A -> T
edge B -> T
```

`S -> T` goes (42,82.5), (66.1,103), (218.5,59.5). `C` is at x 139.8 to 169.8, y 63 to 93, so the edge crosses it. Without unzipping the edge has one more bend point, (149.8,103), and passes below `C`. Removing any node, any edge, the size of `C`, the router or the unzipper removes the crossing; the other sizes are there for the coordinates.

**What was checked**

- `ORTHOGONAL` and `SPLINES` draw this graph without a crossing. `slopedEdgeZoneWidth: 0` and `resetOnLongEdges: false` still cross. `unnecessaryBendpoints: true` hides it.
- All 1,448 graphs of elk-models (`ac5af2b`) with `POLYLINE` and `ALTERNATING`: 501 have more edge segments through nodes than without unzipping. With #55 and #56 fixed it is 202, all because of this.
- eclipse-elk/elk#1170 (`nodes > N` to `nodes >= N`) makes no difference here.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `PolylineEdgeRouter`, unzipping, `slopedEdgeZoneWidth` and polyline edges over nodes: eclipse-elk/elk#515 (closed) is about north/south ports.

**Not checked**

- Other layers of width 0, for example one that holds only nodes without a size.

**Suggested direction** (tried with replaced classes, not as a patch)

Set the bend point at the dummies of a layer of width 0 that holds only long edge dummies. With #55 and #56 fixed this leaves 10 of the 202 graphs, and no layout without unzipping changes. The other 10 have external port dummies in such a layer; with those included none is left, but one graph without unzipping gets one more bend point (`content_centered_with_external_ports.elkt`).

Not tried: not adding a sub-layer that gets no node.

### knowvah/elk#58

**Branch:** `fix/compaction-external-edge-width`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The code is from `f1f8db2e` (2016-02-17, "Added improved components compaction").

**Found by:** knowvah/elk-engine#148, item 2. Evidence: `plans/unzip-in-layer-edges/components-nan.md` and `decision-journal.md` (rows `T3`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#148.

**Defect**

`compaction.connectedComponents` gives `NaN` coordinates when a component with an edge to a WEST or NORTH external port gets closer than 1 to the border, which needs `spacing.componentComponent` below 1.

The edges from a component to the external ports of one side are one rectangle from the component to the border. After each pass `updateExternalExtensionDimensions` gives it its new width, but never less than 1 (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/components/OneDimensionalComponentsCompaction.java:406-410`, `LEFT`; `:416-420`, `UP`, is the same code):

```java
case LEFT:
    // x sticks to the left of the diagram
    cNode.hitbox.x = topLeft.x;
    cNode.hitbox.width = Math.max(1, cNode.hitbox.width + adelta);
```

The rectangle starts at the border, so the added width grows **into its own component**. The EAST and SOUTH rectangles start at the component and grow away from it.

Traced on the graph below: the rectangle is the only neighbour the next component sees, the constraint to the component itself is missing, and the components are moved over each other. In the next pass each needs the other on its left. `LongestPathCompaction` (`:49-56`, `:117-120`) never reaches them, and their infinite start position becomes `NaN`.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
algorithm: layered
node c {
  portConstraints: FIXED_SIDE
  elk.layered.compaction.connectedComponents: true
  elk.spacing.componentComponent: 0
  port pS { ^port.side: SOUTH }
  port pW { ^port.side: WEST }
  node x { layout [ size: 30, 30 ] }
  node y { layout [ size: 20, 60 ] }
  edge pS -> x
  edge pW -> y
}
```

10 `NaN` values: every x inside `c`, and the widths of `c` and of the root. Removing any port, edge, side, node size or option except `algorithm` gives a finite layout. With `pW` on the EAST side it is finite.

**This is not eclipse-elk/elk#1249**, although the end (a cycle that `LongestPathCompaction` does not resolve) is the same. Run with replaced classes:

| Classes | Graph above | Graph of eclipse-elk/elk#1249 |
| --- | --- | --- |
| `master` | 10 `NaN` | 8 `NaN` |
| only the comparator of eclipse-elk/elk#1253 | 10 `NaN` | finite |
| all of eclipse-elk/elk#1253 (open) | finite, 118 x 138, the size without compaction | finite |
| all of eclipse-elk/elk#1255 (open) | finite, 98.5 x 150 | finite |
| rectangle grows away from the component (see below) | finite, 98.5 x 123.5 | 8 `NaN` |

So the open eclipse-elk/elk#1253 removes the `NaN` by giving the compaction up.

**What was checked**

- With `spacing.componentComponent: 0.5` a similar graph is finite, but the edge of one component runs through a node of the other. From 1 on the results are right.
- 3,000 random graphs (two to five nodes, external ports on random sides). `NaN` / an edge through a node: `master` 125 / 28, all of eclipse-elk/elk#1253 0 / 22, the change below 0 / 0. For the 724 graphs with the default spacing of 20 the output does not change. The comparator alone makes 117 of the 125 finite and 26 others `NaN`, so on many graphs the two causes act together.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `updateExternalExtensionDimensions`, `OneDimensionalComponentsCompaction` and components compaction: eclipse-elk/elk#1249 and eclipse-elk/elk#1251 (spacing not kept), and #45 (nodes without a size), are neighbours with other causes.

**Not checked**

- The `UP` case was read, and covered by the random graphs, but not traced.

**Suggested direction** (tried with replaced classes, not as a patch)

When the width is below 1, move the rectangle's start outwards, so that it ends at the component, and keep the real width for the next update. Today the clamped width is also the base of the next change, so the rectangle stays too wide.

Regression test: the graph above.
