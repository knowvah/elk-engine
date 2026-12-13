<!-- SPDX-License-Identifier: EPL-2.0 -->

# M6: SINGLE_EDGE wrapping cuts inside a long edge

| Field         | Value                                                             |
| ------------- | ----------------------------------------------------------------- |
| Status        | new mechanism for a known report                                  |
| Reports       | eclipse-elk/elk#874 (open, no mechanism); filed as knowvah/elk#48 |
| Cases         | 23 sweep throws, 8 more that only upstream `master` has           |
| Master result | throws, and in eight more models than the pin                     |

**Mechanism.** `GraphStats.isCutAllowed` allows a cut when one pair of nodes is connected across it, also when the source is a long
edge dummy. `SingleEdgeGraphWrapper.performCuts` reverses that last piece of the long edge only. The dummy then has two incoming
edges and none going out, and `LongEdgeJoiner` fails.

**Origin.** `GraphStats.java:332-360` (the cut is allowed) with `SingleEdgeGraphWrapper.java:262-273` (half of the edge is reversed).

**Traced per case.** 23 of 23: the cut is before the last layer, `allowed=true`, `LONG_EDGE -> EXTERNAL_PORT LAST_SEPARATE`.
eclipse-elk/elk#874's graph: the same with `LONG_EDGE -> NORMAL LAST_SEPARATE`. The eight models that throw only with
eclipse-elk/elk#1245: the same pair, reached because the new cut positions are later. So it is one defect, and upstream `master`
runs into it more often than the pin.

**Ruled out**

- The brief's hypothesis that the hidden `FIRST_SEPARATE` / `LAST_SEPARATE` nodes are missing when the cuts are computed. They and
  their edges are back in the layers before the wrapper runs (trace after every processor).
- Hierarchy: #874's graph and the repro are flat. The sweep cases are all hierarchical because only an external port is alone in
  the last layer there.
- The joiner: the dummy is already wrong right after `SingleEdgeGraphWrapper`.

## The chain12 rows

`chain12` with `ARD`, `MSD` and `MANUAL` cuts and `wrapping.validify.strategy: NO` ends at the same line, at cuts 6 (and 4) that
`isCutAllowed` refuses (`allowed=false`). `ValidifyStrategy.NO` is documented as "Do not touch my cuts!", and the option's text says
the validification "makes sure every computed split point is allowed". A caller who turns it off gets what the wrapper cannot do.
**By design, dropped.** The `ARD` and `MSD` rows are gone with eclipse-elk/elk#1245 because it moves the computed cuts.

## Fork issue

Filed as knowvah/elk#48, `queue:ready`. The emphasis markers of the filed text are the only difference to the issue: Prettier writes `_x_` for `*x*`. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/single-edge-wrapping-long-edge-cut`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The test is from `895ca56d` (2017-01-26) and `1a644f83` (2018-01-02), `performCuts` from `895ca56d`.

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M6-single-edge-last-cut.md` and `decision-journal.md` (row `M6`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

This is the mechanism behind eclipse-elk/elk#874 (open, no cause known).

**Defect**

`SINGLE_EDGE` wrapping throws `IndexOutOfBoundsException` at `LongEdgeJoiner.java:125` when a cut lies just before the last piece of a long edge.

`GraphStats.isCutAllowed` (`:332-360`, in `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/wrapping/`) allows a cut before a layer if all edges into that layer join one pair of nodes. It does not look at the types. `LongEdgeSplitter` has run by then, so the source can be a `LONG_EDGE` dummy: the pair `LONG_EDGE -> x` passes.

`SingleEdgeGraphWrapper.performCuts` (`:262-273`) then reverses that edge and inserts new dummies. The edge now leaves `x` and _enters_ the old dummy on its EAST port. That dummy has two incoming edges and no outgoing one. `LongEdgeJoiner.joinAt` expects one in and one out per dummy, and `outputPortEdges.get(0)` (`:125`) fails.

A node that is alone in the last layer gives this cut: an external port dummy, or a node with `LAST_SEPARATE`. Traced on the repro: `cut before layer k of k+1, allowed=true: LONG_EDGE -> NORMAL LAST_SEPARATE`.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
elk.layered.wrapping.strategy: SINGLE_EDGE
node n2
node n3
node n4 { layout [ size: 53, 25 ] }
node n5
node n6
node x { elk.layered.layering.layerConstraint: LAST_SEPARATE }
edge n2 -> x
edge n3 -> n2
edge n3 -> n6
edge n5 -> n4
edge n6 -> n5
```

```
java.lang.IndexOutOfBoundsException: Index 0 out of bounds for length 0
	at org.eclipse.elk.alg.layered.intermediate.LongEdgeJoiner.joinAt(LongEdgeJoiner.java:125)
```

Removing any node, any edge, the size of `n4`, the layer constraint or the wrapping option gives a layout.

**What was checked**

- The graph of #874: the same cut, `LONG_EDGE -> NORMAL LAST_SEPARATE`, so the same origin. The guess there (the edge was removed by `LayerConstraintPreprocessor`) does not hold: the hidden nodes and their edges are back before the wrapper runs.
- 23 hierarchical ptolemy models of `elk-models` throw with `wrapping.strategy=SINGLE_EDGE`. In all 23 the failing cut is `LONG_EDGE -> EXTERNAL_PORT LAST_SEPARATE` before the last layer.
- With eclipse-elk/elk#1245 (merged as `dd144ab9`) **31** of them throw: the new cut positions reach the same kind of cut in eight more models (`pn_countermachine_CounterMachine`, `…Prelim`, `…WithException`, `ptolemy_execdemos_demos_EvaderAndPursuer`, `wireless_evaderandpursuer_EvaderAndPursuer`, `wireless_personalareanetwork_BluetoothNodes`, `…PersonalAreaNetwork2`, `wireless_zigbee_Zigbee`). Traced: the same pair of types.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `LongEdgeJoiner`, "SINGLE_EDGE" and "wrapping": #874 is the only report.

**Not checked**

- A cut in the middle of a long edge (`LONG_EDGE -> LONG_EDGE`), and `FIRST_SEPARATE` nodes.
- Whether the layout of such a cut would look right if the joiner coped with it.

**Suggested direction** (not tried)

Forbid in `isCutAllowed` a cut whose one source is a long edge dummy, as #1245 did for label dummies; or make `performCuts` reverse the whole long edge. Regression tests: the graph above and #874's.
