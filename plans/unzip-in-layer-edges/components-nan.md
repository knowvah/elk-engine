<!-- SPDX-License-Identifier: EPL-2.0 -->

# Item 2 of #148: NaN from components compaction

**Same origin as eclipse-elk/elk#1249: no.** Only the last step is the same (a cycle between components that `LongestPathCompaction` never
resolves). The comment on #148 of 2026-12-13 ("item 2 is the cyclic case of eclipse-elk/elk#1249") is corrected by this file, and
[D2](decisions.md#d2) then asks for a fork issue of its own. It is knowvah/elk#58.

Oracle `8bca22f4` with patches 0001-0004. "Shadow" is the oracle with replaced classes ahead of its jars; with the trace classes the exported
JSON has the hash of the plain oracle's. Paths are in `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/`.

## Mechanism

Components compaction represents the edges from a component to an external port by one rectangle per side, from the component's hull to the
border of the drawing. After each horizontal pass `updateExternalExtensionDimensions` gives the WEST rectangle its new width and never lets it
get smaller than 1. The rectangle is anchored at the border, so when the component is closer than 1 to the border, the missing width grows
**into the component itself**. The code for NORTH edges is the same, but it acts only with `direction: DOWN` in the graphs that were run ([below](#north-edges)). The rectangles of EAST and SOUTH edges are anchored at the hull and grow
outwards, away from it.

The scanline that finds the constraints orders rectangles by their centre and assumes that they do not overlap. The short rectangle inside
its own component becomes the neighbour of the next component instead of the component's hull. Only the edge keeps its distance then, and the next
component is moved over the hull. Overlapping components need each other on their left: a cycle.

## Origin

`compaction/components/OneDimensionalComponentsCompaction.java:406-410` (`LEFT`) and `:416-420` (`UP`):

```java
case LEFT:
    // x sticks to the left of the diagram
    cNode.hitbox.x = topLeft.x;
    cNode.hitbox.width = Math.max(1, cNode.hitbox.width + adelta);
```

The clamped width is also the base of the next update, so after a clamp the rectangle stays too wide even when the component moves away from
the border again.

## Causal chain

Traced on the [minimal graph](#minimal-graph). `g0` is the component of `x` (SOUTH edge), `g1` that of `y` (WEST edge), `g2` the placeholder at
the west border. In the vertical passes x and y are swapped.

1. Calls 1-3 (horizontal): `y` ends flush with the border, at x = −12. Its WEST edge has length 0, and its rectangle becomes 1 wide: x from −12
   to −11, inside `y` (−12 to 8).
2. Call 4 (`UP`): the rectangle (`[x=29.5 w=1]`) lies inside `y`'s hull (`[x=0 w=60]`). The only constraint between the components is *edge* →
   `g0`. The constraint *hull of `y`* → `g0` is missing.
3. Calls 5 and 6 (`DOWN`, `UP`): `g1` moves down until only the edge touches `g0`. `y` is now at y = 30 to 90 and `g0` at y = 46 to 76: they overlap.
4. Call 7 (`LEFT`): `g1` (y = 30, h = 60) → `g0` (y = 60.5) and `g0` (the SOUTH edge, y = 76) → `g1`. A cycle: `UNPROCESSED g0`, `UNPROCESSED g1`.
5. `LongestPathCompaction.java:49-56,117-120` takes only groups whose `outDegree` reaches 0. The others keep the initial infinite position, and
   from call 8 on it becomes `NaN`.

The graph of #148 takes the same steps (the cycle in its call 7, `y=40.5 h=60` against `y=81 h=19.00004`).

## The four runs of the brief, and three more

| Classes ahead of the oracle | #148 item 2 | Minimal graph | Graph of eclipse-elk/elk#1249 |
| --- | --- | --- | --- |
| none | 24 `NaN` | 10 `NaN` | 8 `NaN` |
| `ScanlineConstraintCalculator` of eclipse-elk/elk#1253 (equal centres) | 11 `NaN` | 10 `NaN`, same output | finite, 94 × 114 |
| `LongestPathCompaction` of eclipse-elk/elk#1253 | throws `CyclicConstraintsException` | throws the same | throws the same |
| all of eclipse-elk/elk#1253 | finite, 118 × 136.00004 | finite, 118 × 138 | finite, 94 × 114 |
| all of eclipse-elk/elk#1255 (spacing, open) | finite, 98.5 × 136.50004 | finite, 98.5 × 150 | finite, 94 × 114 |
| **experiment**: the rectangle grows outwards, the real width is kept | finite, 98.5 × 97.00004 | finite, 98.5 × 123.5 | 8 `NaN`, same as without |
| no compaction (option off) | 118 × 136.00004 | 118 × 138 | — |

- The two causes are isolated in both directions: the comparator of eclipse-elk/elk#1253 repairs the graph of #1249 and not these; the experiment
  repairs these and not #1249's.
- eclipse-elk/elk#1253 makes item 2 finite by **giving the pass up**: the size is the size without compaction.
- eclipse-elk/elk#1255 makes it finite by taking back every pass that brings components too close. The layout is valid but less compact (150 high
  against 123.5).

## Ruled out

- **Equal centres in the `TreeSet`** (#1249, step 2). In call 4 the set does reject the edge's rectangle, because the port sits in the middle of `y`.
  With the comparator that keeps both, calls 1 to 7 are the same, constraint for constraint.
- **Rounding** (#1249, step 1). All sizes of the minimal graph are integers, and the overlap is 30, not 1e-14.
- **The 4e-5 padding.** Not needed: 12 and the default padding give the same 24 `NaN`. It does make the SOUTH rectangle 0.49996 *negative* in calls 1
  to 3, but that rectangle is there without harm in the finite experiment too.
- **Rectangles without a height** (knowvah/elk#45). Its nodes have no size; these have one, and no rectangle here has height 0.
- **The component spacing** is the trigger. The edge is as long as the spacing after compaction, so the clamp acts below 1:

  | `spacing.componentComponent` | Graph of #148, default padding | With the experiment |
  | --- | --- | --- |
  | 0 | 24 `NaN` | 98.5 × 109 |
  | 0.5 | finite, 98.5 × 108, but the edge `pS -> s` runs through `y` | 99 × 110, no overlap |
  | 1, 1.5, 2, 3, 5, 20 | finite | same output, byte for byte |

## Random graphs

3,000 graphs (two to five sized nodes in one parent, external ports on random sides, `spacing.componentComponent` 0, 0.5 or 20), each with five sets of classes:

| Classes ahead of the oracle | Spacing 0 (1,521) | Spacing 0.5 (755) | Spacing 20 (724) |
| --- | --- | --- | --- |
| none | 94 `NaN`, 12 with an edge through a node | 31 `NaN`, 16 | 0, 0 |
| comparator of eclipse-elk/elk#1253 | 26 `NaN` | 8 `NaN` | 0 |
| all of eclipse-elk/elk#1253 | 0 `NaN`, 13 with an edge through a node | 0 `NaN`, 9 | 0, 0 |
| all of eclipse-elk/elk#1255 | 0, 0 | 0, 0 | 0, 0 |
| **experiment** | **0, 0** | **0, 0** | 0, 0 (all 724 equal to the oracle) |

This limits one sentence above. On the minimal graph and on #148's the comparator changes nothing that matters, but of the 125 random `NaN` graphs it makes 117 finite (and 26 others
`NaN`): there the cycle needs both the rectangle inside the component and the rejected equal centre. The rectangle is still the common cause: only the experiment and the rollback of
eclipse-elk/elk#1255 leave no `NaN` and no edge through a node.

## NORTH edges

Added in the review (2026-12-13). The 3,000 graphs above use the default direction, and there the NORTH code does nothing: the experiment in the `LEFT` case only gives the same output as the full
experiment on every graph, and no graph without a WEST port has a `NaN`. With `direction: DOWN` on the same graphs it counts:

| Classes ahead of the oracle, `direction: DOWN` | `NaN` | An edge through a node |
| --- | --- | --- |
| none | 59 (6 without a WEST port) | 8 |
| experiment in `LEFT` only | 41 | 7 |
| experiment in `UP` only | 39 | 2 |
| experiment in both | 29 | 1 |
| comparator of eclipse-elk/elk#1253 | 41 | 2 |
| experiment in both, with that comparator | 46 | 1 |
| all of eclipse-elk/elk#1253 | 0 | 2 |
| all of eclipse-elk/elk#1255 | 0 | 0 |

- A component with a NORTH edge closer than 1 to the border gives `NaN` (graph `north` below). Only the `UP` change repairs it, so the origin holds for both cases.
- **The experiment is not a complete fix with `direction: DOWN`**: 29 graphs keep a `NaN`, also with the comparator. Their cause was not traced.
- All `NaN` are at a spacing of 0 or 0.5 (55 and 4). One of the 8 graphs with an edge through a node has the default spacing of 20; it was not traced either.
- The counts vary: five runs of the plain oracle on the graphs with the default direction gave 123 to 125 `NaN` and 21 to 28 graphs with an edge through a node. The graphs of the tests gave the same
  output in every run.

## Values of the further tests

From `tools/oracle/run.sh`, written down before the port ran.

- #148's graph with a bottom padding of 12: the same 24 `NaN` as below, the same finite values.
- #148's graph with `spacing.componentComponent` 1: root 98.5 × 138.50004; `c` at (12, 12), 74.5 × 114.50004; `x` (32.5, 73), `y` (13, 12), `pS` (10.5, 114.50004), `pW` (0, 42), `s` (13, 30);
  `south` (12.5, 114.50004), (12.5, 113), (47.5, 113), (47.5, 103); `west` (0, 42), (13, 42).
- With 0.5: root 98.5 × 96.00004; `c` at (12, 12), 74.5 × 72.00004; `x` (32.5, 31), `y` (12.5, 12), `pS` (10.5, 72.00004), `pW` (0, 42), `s` (13, 30); `south` (12.5, 72.00004), (12.5, 71), (47.5, 71),
  (47.5, 61): its horizontal part runs through `y`, which ends at 72; `west` (0, 42), (12.5, 42).
- Graph `north`: the options of `c` as in #148 and `direction: DOWN`; NORTH ports `pA`, `pB`, `pC` without a size, nodes `x` (60 × 100) and `y` (10 × 40), edges `a` = `pA -> y`, `b` = `pB -> x`, `d` = `y -> pC`.
  - Spacing 0: root 121.83333333333333 × `NaN`; `c` x 12, width 97.83333333333333, y and height `NaN`; `x` (25.833333333333332, `NaN`), `y` (12, `NaN`), `pA` (25.333333333333332, 0), `pB` (55.83333333333333, 0),
    `pC` (15.333333333333332, 0); `a` (25.333333333333332, 0), (25.333333333333332, `NaN`), (18.666666666666664, `NaN`) twice; `b` (55.83333333333333, 0), (55.83333333333333, `NaN`);
    `d` (15.333333333333332, `NaN`), (15.333333333333332, 0). 10 `NaN`.
  - Spacing 1: root 122.83333333333333 × 137.00003814697266; `c` at (12, 12), 98.83333333333333 × 113.00004; `x` (26.833333333333332, 13), `y` (12, 23.5), `pA` (25.333333333333332, 0), `pB` (56.83333333333333, 0),
    `pC` (15.333333333333332, 0); `a` (25.333333333333332, 0), (25.333333333333332, 13.5), (18.666666666666664, 13.5), (18.666666666666664, 23.5); `b` (56.83333333333333, 0), (56.83333333333333, 13);
    `d` (15.333333333333332, 23.5), (15.333333333333332, 0).

## Minimal graph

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

10 `NaN` values: every x of `c`'s content and the widths of `c` and the root. Finite without any one of: a port, an edge, a port side, a node size, the port
constraints, the spacing, the compaction option (`algorithm` is the default). `pS` may also be on the NORTH side, and the two ports can trade sides. With
EAST in place of WEST it is finite, as the mechanism says.

## What the oracle gives for #148's graph

Used by the pin (T5). 24 `NaN`:

- root: `width`, `height`; node `c`: `x`, `y`, `width`, `height`; nodes `x` and `y`: `x`, `y`;
- port `pS`: `x`, `y`; port `pW`: `y`;
- edge `pS -> s`: both coordinates of the start, the end and two bend points;
- edge `pW -> y`: `y` of the start, both coordinates of the end.

Finite: root `x`, `y` = 0; `pW.x` = −0; the start `x` of `pW -> y` = 0; port `s` at (13, 30); all node and port sizes that the input gives.

Control, one component (only `pS -> x`, `x` without a port, no `pW`, no `y`): root 98.5 × 66.00004; `c` at (12, 12), 74.5 × 42.00004; `x` at (32.5, 12); `pS` at (10.5,
42.00004); the edge (12.5, 42.00004), (12.5, 27), (32.5, 27).

## History

`updateExternalExtensionDimensions` is unchanged since `f1f8db2e` (2016-02-17, "Added improved components compaction"). Upstream `master` (`7da82fb1`) has not
touched `compaction/` or `components/` since the pin; the minimal graph was run with all classes that did change, with the same 10 `NaN`.
