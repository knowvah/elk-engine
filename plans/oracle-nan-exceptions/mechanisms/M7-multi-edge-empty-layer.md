<!-- SPDX-License-Identifier: EPL-2.0 -->

# M7: the wrapping improvement leaves an empty layer

| Field         | Value                                                                           |
| ------------- | ------------------------------------------------------------------------------- |
| Status        | new                                                                             |
| Reports       | none (eclipse-elk/elk#1084 and #298 are other origins); filed as knowvah/elk#49 |
| Cases         | 9 sweep throws                                                                  |
| Master result | `master` (`7da82fb1`) does the same                                             |

**Mechanism.** `BreakingPointProcessor` shortens wrapped edges by moving a breaking point and its in-layer dummy into the
neighbouring layer. When the two were alone in their layer, the layer stays behind empty, because empty layers were removed before this
step. The next crossing minimisation reads the first node of every layer.

**Origin.** `BreakingPointProcessor.java:313-323` (the move), with the clean-up at `:165-172` running before it.

**Traced per case.** All nine: `BPP drop … moved from layers [] / []`, with `forwards=false` in seven models, and with `forwards=true`
in `ptango_cookies_Cookies` and `ddf_rijndaelencryption_RijndaelEncryption`.

**Ruled out**

- The brief's hypothesis that a cut lies where no edge crosses: `openEdges` is at least 1 at every cut of the nine models, and the
  layers are not empty after `BreakingPointInserter` nor after `performWrapping`.
- An earlier reader of the empty layer: the last processor started is `LayerSweepCrossingMinimizer` in all nine.
- A common origin with M6: that one is in the cut positions, this one comes after the cuts, in `MULTI_EDGE` only.
- With `improveWrappedEdges=false` (a control run) all nine lay out.

## Fork issue

Filed as knowvah/elk#49, `queue:ready`. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/multi-edge-wrapping-empty-layer`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). All of it is from `895ca56d` (2017-01-26, "initial contribution of wrapping code #123").

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M7-multi-edge-empty-layer.md` and `decision-journal.md` (row `M7`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

`MULTI_EDGE` wrapping can leave a layer without nodes, and the crossing minimisation after it throws `ArrayIndexOutOfBoundsException` at `LayerSweepTypeDecider.java:226`.

`BreakingPointProcessor` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/wrapping/`) removes empty layers at the end of `performWrapping` (`:165-172`). After that, with `wrapping.multiEdge.improveWrappedEdges` (on by default), `improveUnneccesarilyLongEdges` (`:87-88`) calls `dropDummies` (`:288-336`). It removes a pair of long edge dummies and moves the breaking point and its in-layer dummy one layer on, into the layer of the dropped pair (`:313-323`):

```java
                } else {
                    bpNode.setLayer(predOne.id, newLayer);
                    bpNode.id = predOne.id;
                    inLayerDummy.setLayer(predTwo.id + 1, newLayer);
```

If these two were the only nodes of their layer, the layer is empty now, and nothing removes it. `LayerSweepTypeDecider.initAtLayerLevel` reads `nodeOrder[l][0]` and fails. Traced on the repro: `moved from layers [] / []`.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
node n1 {
  elk.layered.wrapping.strategy: MULTI_EDGE
  port p1
  node n2 {
    layout [ size: 100, 40 ]
  }
  node n3
  edge n2 -> n3
  edge p1 -> n3
}
```

```
java.lang.ArrayIndexOutOfBoundsException: Index 0 out of bounds for length 0
	at org.eclipse.elk.alg.layered.p3order.LayerSweepTypeDecider.initAtLayerLevel(LayerSweepTypeDecider.java:226)
```

Removing any node, port, edge, the size or the option gives a layout. The graph needs no hierarchy; this one does, too:

```
elk.layered.wrapping.strategy: MULTI_EDGE
node n1 {
  layout [ size: 20, 20 ]
  elk.portConstraints: FIXED_ORDER
  port p1
}
node n2 {
  layout [ size: 69, 41 ]
}
node n3 {
  layout [ size: 30, 30 ]
}
edge n1.p1 -> n3
edge n2 -> n1
```

**What was checked**

- Nine models of `elk-models/realworld/ptolemy` throw here. In all nine the trace shows `dropDummies` emptying a layer first (seven times with `forwards=false`, twice with `forwards=true`).
- With `improveWrappedEdges=false` both graphs and all nine models lay out.
- `crossingMinimization.strategy` `NONE` and `INTERACTIVE` lay out the first graph: they do not run this class. The empty layer is still there.
- The cut is not at fault: at every cut of the nine models at least one edge crosses.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `LayerSweepTypeDecider`, `BreakingPointProcessor`, "MULTI_EDGE" and "wrapping": eclipse-elk/elk#1084 is a `NullPointerException` at another line of the class, eclipse-elk/elk#298 (closed, 2018) the same exception from inside self loops.

**Not checked**

- What the empty layer does to the layout when no crossing minimisation looks at it (an extra layer gap, perhaps).

**Suggested direction** (not tried)

Remove empty layers after the improvement steps as well. Regression tests: both graphs above.
