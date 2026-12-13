<!-- SPDX-License-Identifier: EPL-2.0 -->

# M10: hitboxes that overlap only after the enlarging step

| Field         | Value                               |
| ------------- | ----------------------------------- |
| Status        | new, found on the way               |
| Reports       | none; filed as knowvah/elk#53       |
| Cases         | no row of #147                      |
| Master result | `master` (`7da82fb1`) does the same |

**Mechanism.** Before its last sweep the constraint calculation enlarges every hitbox by half of the smallest spacing in the graph.
External port dummies and vertical segments of different edges can be closer than that, so the enlarged boxes overlap, and at the same
x-centre the scanline rejects one.

**Origin.** `EdgeAwareScanlineConstraintCalculation.java:163-190` (splines `:85-112`) in `alg.layered`.

**Ruled out**

- The sentinel of M1: the minimum is finite (9.5), and the fix of #29 changes nothing.
- Self loops (M3): no graph here has one.
- An overlap that was there before (knowvah/elk#38): the boxes are 10 and 5.5 apart.

## Fork issue 38

The five `hports1` rows with `SPLINES` are **not** this defect. Traced: the dummy of a center label without width (y=-9.5, h=23)
and the dummy of the port (y=-6.5, h=19) have x=0 and overlap before the enlarging as well. That is knowvah/elk#38
(eclipse-elk/elk#1272), so far known only for a node without a size. A minimal graph in which every node has a size is in
[the comment there](https://github.com/knowvah/elk/issues/38#issuecomment-7673754688).

## Fork issue

Filed as knowvah/elk#53, `queue:ready`. The emphasis markers of the filed text are the only difference to the issue: Prettier writes `_x_` for `*x*`. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/post-compaction-enlarged-hitboxes`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The enlarging step came with `648ea22f` (2017-06-21, orthogonal) and `767708e4` (2017-07-05, splines); the rule that external ports have no spacing is older, `dc4c17d0` (2016-02-17).

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M10-enlarged-hitboxes.md` and `decision-journal.md` (row `M10`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

Horizontal post-compaction throws `IllegalStateException: Invalid hitboxes for scanline constraint calculation.` (`ScanlineConstraintCalculator.java:177`, `alg.common`) for a graph whose elements do not overlap. The compaction's own enlarging step makes them overlap.

`EdgeAwareScanlineConstraintCalculation` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/compaction/`), step "Everything", takes the minimum of all spacings, `minSpacing` = half a spacing (`:163-181`), and enlarges every hitbox by it (`:183-190`, splines `:105-112`). That is safe only if any two elements above each other are at least `2 * minSpacing` apart. Two kinds are not:

1. **External port dummies.** The minimum leaves them out ("their spacing is internally set to 0", `:165-168`), but the enlarging does not. Traced on the first graph: `minSpacing` = 9.5 from the default `spacing.nodeNode` of 20; the two port dummies are 10 apart (`spacing.portPort`) at the same x and become `y=0.5, h=19` and `y=10.5, h=19`.
2. **Vertical segments of two edges in one routing slot.** Traced on the second graph: at x=60 one segment ends at y=4.5 and the next starts at y=10. They become `y=0, h=9.01` and `y=5.49, h=50.01`.

Elements above each other often have the same x-centre, and the scanline's `TreeSet` takes only one of two such elements while both are open.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
node n1 {
  elk.layered.compaction.postCompaction.strategy: LEFT
  port p1
  port p2
  node n2 { layout [ size: 30, 30 ] }
  edge p1 -> n2
  edge p2 -> n2
}
```

The second kind:

```
node n1 {
  elk.layered.wrapping.strategy: MULTI_EDGE
  elk.layered.compaction.postCompaction.strategy: EDGE_LENGTH
  elk.layered.nodePlacement.strategy: SIMPLE
  port p1
  node n2 {
    layout [ size: 20, 20 ]
  }
  node n3 {
    layout [ size: 10, 10 ]
  }
  node n4 {
    layout [ size: 20, 20 ]
    elk.portConstraints: FIXED_SIDE
    port p2 {
      elk.^port.side: SOUTH
    }
  }
  edge n2 -> n3
  edge n3 -> n4.p2
  edge p1 -> n3
}
```

Removing any node, edge, port, size or option gives a layout without the exception. Removing one of the two edges of the first graph leaves a lone port dummy and gives the `NaN` of #29 instead.

**What was checked**

- All five strategies throw on both graphs; `NONE` and `QUADRATIC` constraints lay both out. The first graph throws with `SPLINES` too, and with `direction` `DOWN` and `LEFT`.
- First graph: `spacing.nodeNode` up to 11 lays out, 12 throws. With `spacing.portPort` 18 to 20 it lays out. With any vertical segment in the graph the minimum drops to 4.5 and it lays out.
- The fix of #29 (no sentinel in the minimum) does not change it.
- How this differs from #38: there the zero-size node and the port dummy have the same y before anything is enlarged. Here the hitboxes are apart until the enlarging.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for "Invalid hitboxes", `ScanlineConstraintCalculator` and "postCompaction": #38, #29 and eclipse-elk/elk#542 have the same message from other origins.

**Not checked**

- Whether an overlap of two elements with _different_ x-centres, which does not throw, gives a worse layout through a false constraint.

**Suggested direction** (not tried)

Either enlarge each pair of neighbours by no more than their distance allows (the enlarging is there to create constraints between neighbours, not to overlap them), or leave port dummies at their size and order equal centres in the scanline. The second part alone would also silence #38, so look at both together. Regression tests: both graphs above.
