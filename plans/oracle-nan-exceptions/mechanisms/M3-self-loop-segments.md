<!-- SPDX-License-Identifier: EPL-2.0 -->

# M3: self-loop segments inside their own node

| Field         | Value                                                                                                                   |
| ------------- | ----------------------------------------------------------------------------------------------------------------------- |
| Status        | new mechanism for a known report                                                                                        |
| Reports       | eclipse-elk/elk#542 (open since 2020-04-02, no mechanism); filed as knowvah/elk#46                                      |
| Cases         | 8 sweep throws (`selfloop_orthogonal`, `128_…_complex`, `128_…_simple`, `360_…`, two strategies each), 20 recorder rows |
| Master result | `master` (`7da82fb1`) does the same                                                                                     |

**Mechanism.** The compaction graph gets a vertical segment from a NORTH or SOUTH loop port to the edge of the node's hitbox. The
node's margins already enclose the loop, so that segment lies inside the hitbox. After the node is enlarged and the segment is
shortened, the two overlap (throw) or the segment has a negative height (false constraints, `NaN`).

**Origin.** `LGraphToCGraphTransformer.java:239-252,306-319` (the segments) with
`EdgeAwareScanlineConstraintCalculation.java:222-229` (the shortening), both in `alg.layered`.

**Traced per case.** All 28 cases reject a loop segment of a node against that node. Three of the shapes:

| Case                                                  | Segment                | Node               |
| ----------------------------------------------------- | ---------------------- | ------------------ |
| `selfloop_orthogonal`, `selfloop_spline`              | x=20, y=-0.02, h=-4.49 | x=20, y=-4.5, h=19 |
| `selfloop_crash` (four nested loops)                  | x=80, y=79.98, h=25.51 | x=80, y=75.5, h=49 |
| `128_selfLoopLabelSpacing_simple` (loop with a label) | x=0, y=-0.02, h=25.51  | x=0, y=-4.5, h=49  |

**Ruled out**

- The infinite spacing of M1: no case has it, and the fix of #29 changes none.
- The equal-centre fix of eclipse-elk/elk#1253: it is in the other copy of the scanline (`alg.layered`).
- A zero-size node as the condition: a 30×30 node with the loop port at its centre throws too.
- The recorder: the rows use the normal layout, and the repros below run through `tools/oracle/run.sh`.

## Fork issue

Filed as knowvah/elk#46, `queue:ready`. Two slips in the filed text: eclipse-elk/elk#542 is open since 2020, not 2019, and the two
blocks are at `:239-252` and `:306-319`. Neither changes the diagnosis. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/post-compaction-self-loop-segments`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). `alterGroupedHitboxOrthogonal` is from `648ea22f` (2017-06-21). Node margins enclose self loops since `89bda881` (2019-08-29, "Layered: Self loops now respect and set node margins. #446"), which fits the report that 0.5.0 worked and 0.6.0 does not.

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M3-self-loop-segments.md` and `decision-journal.md` (row `M3`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

This is the mechanism behind eclipse-elk/elk#542 (open since 2019, no cause known).

**Defect**

Horizontal post-compaction with orthogonal edges and the default `SCANLINE` constraints breaks when a node has a self loop on a NORTH or SOUTH port.

`LGraphToCGraphTransformer.collectVerticalSegmentsOrthogonal` (`:238-250`, `:300-318`, in `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/compaction/`) adds a vertical segment from the port's bend point to the top or bottom of the node's hitbox. It assumes that the bend point is outside the hitbox. The hitbox is the node with its margins, and since `89bda881` the margins enclose the self loops. So the segment of the outermost loop has height 0, and the segments of inner loops and of loops with a label lie inside the hitbox.

`EdgeAwareScanlineConstraintCalculation.alterGroupedHitboxOrthogonal` (`:203-232`) then enlarges the node by the spacing and shortens such a segment by the same amount. Traced on the first graph below: the segment gets `y=-0.02, h=-4.49`, inside the enlarged node `y=-4.5, h=19`.

Two endings:

1. The segment and the node have the same x-centre. `TreeSet.add` in `ScanlineConstraintCalculator.java:177` (`alg.common`) rejects the second one: `IllegalStateException: Invalid hitboxes for scanline constraint calculation.`
2. The centres differ. The height is negative, so the delete event of the segment comes before its insert event. The segment stays in the sweep's set and becomes the neighbour of nodes far below. Traced on the second graph: `n3 -> n2`, `n1 -> (loop segment of n3)`, `(loop segment of n3) -> n1` close a cycle of groups, `LongestPathCompaction` never places them, and the output has `-Infinity` and `NaN`. This is the "all nodes and edges stacked to the very left" of #542.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

The exception:

```
elk.layered.compaction.postCompaction.strategy: EDGE_LENGTH
node n1
edge n1 -> n1
```

The broken layout (exits 0, 14 non-finite values):

```
elk.layered.compaction.postCompaction.strategy: LEFT
node n1 { layout [ size: 20, 20 ] }
node n2
node n3 { layout [ size: 20, 20 ] }
edge n1 -> n2
edge n3 -> n3
edge n3 -> n2
```

Removing any element or option of either graph gives a finite layout.

**What was checked**

- First graph: `EDGE_LENGTH`, `LEFT`, `RIGHT`, `LEFT_RIGHT_CONSTRAINT_LOCKING` and `LEFT_RIGHT_CONNECTION_LOCKING` throw. `postCompaction.constraints: QUADRATIC`, `edgeRouting: SPLINES` and strategy `NONE` lay out.
- It is not limited to nodes without a size. A 30x30 node with a loop port fixed NORTH at x=15 (the centre) throws too; the same port at the SOUTH side does not.
- The graph of #542, `selfloop_orthogonal.elkt`: case a) is ending 1. Case b), all nodes 20x20 with `LEFT`, is ending 2; without the loop, or with `QUADRATIC`, it is finite.
- 8 cases of a corpus sweep and 20 rows of a recorder over the four models in `elk-models/tests/layered/compaction_oned/selfloop` and `tickets/layered/{128,360}_*` were traced: each rejects a loop segment against its own node.
- The fixes of #29 and of eclipse-elk/elk#1253 change none of them.
- A related case without a self loop: a zero-size node with one NORTH and one SOUTH port, edges `n1 -> n2.north` and `n2.south -> n3`, strategy `LEFT`. The two port segments are merged into one that ignores the spacing both up and down, but `alterGroupedHitboxOrthogonal` handles the two as `if … else if` (`:222-229`), shortens it only at the top, and the rest overlaps the node at the same x.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for "Invalid hitboxes", `LGraphToCGraphTransformer`, `ScanlineConstraintCalculator` and "selfloop compaction": only #542 and #38 (another origin, no self loop).

**Not checked**

- Loops on EAST and WEST ports with several slots, and `POLYLINE` routing.
- Whether 0.5.0 really laid out #542's graph.
- A side effect seen in the trace: the `SMALL_EPSILON` terms of enlarging and restoring do not cancel, so a segment's y ends up 0.02 off.

**Suggested direction** (not tried)

Do not add a port segment that lies inside its own node's hitbox: the hitbox already covers it. Regression tests: both graphs above and #542's model with and without node sizes.
