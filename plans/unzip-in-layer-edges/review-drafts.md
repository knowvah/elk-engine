<!-- SPDX-License-Identifier: EPL-2.0 -->

# Drafts from the review (2026-12-13): not posted

The review session was not allowed to post on GitHub. The maintainer decides. The first two matter most: both reports are `queue:ready`, and a fix session reads them.

## Comment for knowvah/elk#58

**More evidence, from the review of the mission** (oracle `8bca22f4`, the same setup). It sharpens two points of the report.

**NORTH edges.** In the 3,000 random graphs of the report, all with the default direction, the `UP` code never made a difference. With `direction: DOWN` it does, and this graph has no WEST port:

```
algorithm: layered
elk.direction: DOWN
node c {
  elk.direction: DOWN
  portConstraints: FIXED_SIDE
  elk.layered.compaction.connectedComponents: true
  elk.spacing.componentComponent: 0
  port pA { ^port.side: NORTH }
  port pB { ^port.side: NORTH }
  port pC { ^port.side: NORTH }
  node x { layout [ size: 60, 100 ] }
  node y { layout [ size: 10, 40 ] }
  edge pA -> y
  edge pB -> x
  edge y -> pC
}
```

10 `NaN` values: every y inside `c` and the heights of `c` and of the root. With the change of the suggested direction in the `UP` case only it is finite (121.83 x 148); in the `LEFT` case only it stays `NaN`.
With `spacing.componentComponent: 1` it is finite without any change.

**The suggested direction is not complete for `direction: DOWN`.** The same 3,000 graphs with that direction:

| Classes | `NaN` | An edge through a node |
| --- | --- | --- |
| `8bca22f4` | 59 | 8 |
| suggested change, `LEFT` only | 41 | 7 |
| suggested change, `UP` only | 39 | 2 |
| suggested change, both | 29 | 1 |
| both, with the comparator of eclipse-elk/elk#1253 | 46 | 1 |
| all of eclipse-elk/elk#1253 | 0 | 2 |
| all of eclipse-elk/elk#1255 | 0 | 0 |

The cause of the 29 that are left was not traced. A fix should be tried with both directions.

**The counts vary.** Five runs of the unchanged classes on the graphs of the report gave 123 to 125 `NaN`, so read its 125 as a range.

Regression tests: this graph as well as the one in the report.

## Comment for knowvah/elk#55

**Correction to "What was checked", from the review of the mission.** "A chain of eight nodes throws at `BKCompactor.java:142` with every router" leaves something out: the chain needs a second edge. The plain chain
lays out with `ORTHOGONAL` and `POLYLINE`, and with `SPLINES` it throws at `SplineEdgeRouter.java:956`. This graph throws at `BKCompactor.java:142` with all three routers, and lays out without unzipping:

```
algorithm: layered
elk.aspectRatio: 1.0
elk.layered.wrapping.strategy: MULTI_EDGE
elk.layered.layerUnzipping.strategy: ALTERNATING
node a { layout [ size: 30, 30 ] }
node b { layout [ size: 30, 30 ] }
node c { layout [ size: 30, 30 ] }
node d { layout [ size: 30, 30 ] }
node e { layout [ size: 30, 30 ] }
node f { layout [ size: 30, 30 ] }
node g { layout [ size: 30, 30 ] }
node h { layout [ size: 30, 30 ] }
edge a -> b
edge b -> c
edge c -> d
edge d -> e
edge e -> f
edge f -> g
edge g -> h
edge b -> g
```

The rest of the report is unchanged. The first graph there throws at `:142` with the default router only: `POLYLINE` lays it out, `SPLINES` throws at `SplineEdgeRouter.java:956`.

## Issue for knowvah/elk-engine (`follow-up`, `cause:stale-doc`)

Title: docs: the null-shift comment in BKCompactor.ts says no layout reaches it

`packages/elk-engine/src/alg/layered/p4nodes/bk/BKCompactor.ts:159-160` says of the unboxing for `BKCompactor.java:142`:

> Blocks that cross give one; `BKAligner` was found to build none (a search, not a proof), so no layout run is known to get here with a null.

That no longer holds. Layer unzipping on a layer with an edge inside it makes `BKAligner` build such blocks, and the layout throws there (knowvah/elk#55, found under #148). `AlternatingLayerUnzipperSites.test.ts` pins
it with two graphs, one of them for all three edge routers. Comment only; the code is right. The brief of `unzip-in-layer-edges` excludes changes to non-test `src/` files. The docs and the note with the same statement are
corrected there. Suggested text: "a cycle in the class graph leaves the shift null. Layer unzipping on a layer with an edge inside it gives one (knowvah/elk#55)."
