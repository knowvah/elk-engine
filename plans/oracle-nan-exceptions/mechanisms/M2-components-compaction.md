<!-- SPDX-License-Identifier: EPL-2.0 -->

# M2: zero-height rectangles stay open in the components compaction scanline

| Field         | Value                                                                                                       |
| ------------- | ----------------------------------------------------------------------------------------------------------- |
| Status        | new; filed as knowvah/elk#45                                                                                |
| Reports       | none before; filed as knowvah/elk#45. eclipse-elk/elk#1249 has the same symptom from another origin (below) |
| Cases         | 5 `NaN` rows: `213_componentsCompaction` default, `RIGHT`, `LEFT`, `DOWN`, `UP`                             |
| Master result | still `NaN` (no class of components compaction changed on `master`)                                         |

**Mechanism.** The scanline that finds the constraints of components compaction sorts, at one y, the end of a rectangle before
the start of a rectangle. For a rectangle without height both events have the same y, so it is removed before it is inserted and
then stays in the set of open intervals to the end. It becomes the neighbour of rectangles far below it, the false constraints
close a cycle between components, and the longest path step never places the components of a cycle.

**Origin.** `alg.layered`, `compaction/oned/algs/ScanlineConstraintCalculator.java:179-185` (the comparator), with `:229-260`
(insert and delete). Rectangles without a dimension come from nodes without a size through the hull of
`components/ComponentsCompactor.java:209-230`.

**Causal chain** for the minimal graph:

1. (traced) The nodes have size 0×0, so the component hulls contain rectangles of height 0: `g0 x=-0.5 w=1.5 y=-11 h=0`,
   `g1 x=19.5 w=1.0 y=-10 h=0`.
2. (traced) In compact call 3 (`UP`) the scanline gives `g0 (y=-11, h=0) -> g2 (y=10, h=10)`, `g2 (y=10) -> g1 (y=-10, h=0)`
   and `g2 (y=20, h=10) -> g0 (y=-11, h=0)`. None of these pairs overlaps in y; each has a zero-height rectangle in it.
3. (traced) `g0 -> g2 -> g0` is a cycle: `UNPROCESSED [g0, g1, g2]`.
4. (read) `LongestPathCompaction.java:49-56,117-120` takes only groups whose `outDegree` reaches 0. The nodes of the others keep
   their initial infinite `startPos`, which the last loop copies to the hitbox.
5. (traced) Calls 4 and 5 compute with `Infinity` and `-Infinity`, then `NaN`.

In the vertical pass the same happens to rectangles without width.

**Ruled out**

- eclipse-elk/elk#1249's cause (two hitboxes with the same centre, one dropped by the `TreeSet`): with the comparator of PR #1253
  alone, `213` and the minimal graph are still `NaN`. Before the first `NaN` the set rejects no entry. The other way round, an
  isolating experiment that inserts and deletes a zero-height rectangle at once makes `213` and the minimal graph finite and
  leaves #1249's graph `NaN`. Two origins, one symptom.
- That PR #1253 fixes the cause: its cycle fallback in `LongestPathCompaction` makes the output finite by giving the pass up. The
  compound node of `213` is then 144×174; with the zero-height rectangles handled it is 95×199.
- The `NaN` sign or the port: the port gives the same output.

**Repro** (17 non-finite values)

```
algorithm: layered
node c {
  portConstraints: FIXED_SIDE
  elk.layered.compaction.connectedComponents: true
  port CW2 { ^port.side: WEST }
  port CW3 { ^port.side: WEST }
  node N2_2
  node N2_3
  node N2_4
  node N4_1
  edge N2_2 -> N2_4
  edge N2_3 -> N2_4
  edge CW3 -> N4_1
}
```

Removing any node, port, edge or option gives a finite layout. All nodes 1×1 or 30×30 or 0×30: finite. 30×0: `NaN`.

`ComponentsCompactor.java:321-326` already knows the hazard: it gives the stand-in of a lone external port at least 1×1 because
"we may end up with dimension-less hull rectangles which causes the scanline to fail". Ordinary nodes get no such care.

**#148 item 2** ([D7](../decisions.md#d7)) is not this defect. Its graph is `NaN` unpatched (24 values), with the comparator of
#1253 (11) and with the isolating experiment (24), and finite only with all of PR #1253. It has a constraint cycle of
rectangles that do have a height (traced: call 6 `LEFT`, `g0` part y=81 h=19.00004 against `g1` y=40.5 h=60), the other case that
#1249 describes.

**History.** The comparator and the `TreeSet` are from `dc4c17d0` (2016-02-17); the hull code and its comment from `f1f8db2e`
(2016-02-17).

## Fork issue

Filed as knowvah/elk#45, `queue:ready`. The text as filed:

**Branch:** `fix/components-compaction-zero-height-hulls`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The comparator and the `TreeSet` are from `dc4c17d0` (2016-02-17), the hulls of `ComponentsCompactor` from `f1f8db2e` (2016-02-17).

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M2-components-compaction.md` and `decision-journal.md` (row `M2`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

With `elk.layered.compaction.connectedComponents`, nodes without a size give `NaN` coordinates. `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/oned/algs/ScanlineConstraintCalculator.java:179-185` sorts, at equal y, the end of a rectangle before the start of a rectangle:

```java
        // ... and if they are equal, sort low->high
        if (cmp == 0) {
            if (!p1.low && p2.low) {
                return -1;
```

For a rectangle of height 0 its own end and start are at equal y. It is deleted before it is inserted, and then stays in `intervals` until the sweep ends. Traced on the first graph below:

1. The component hulls (`ComponentsCompactor.java:209-230`) contain rectangles of height 0: `g0 x=-0.5 w=1.5 y=-11 h=0`, `g1 x=19.5 w=1.0 y=-10 h=0`.
2. In the first `UP` pass the scanline adds `g0 (y=-11, h=0) -> g2 (y=10, h=10)` and `g2 (y=20, h=10) -> g0 (y=-11, h=0)`. Neither pair overlaps in y.
3. `g0 -> g2 -> g0` is a cycle, so `LongestPathCompaction` (`:49-56`, `:117-120`) never processes the groups. Their nodes keep the infinite start value, and the next passes turn it into `NaN`.

In the vertical pass the same happens to rectangles of width 0. `ComponentsCompactor.java:321-326` knows the hazard and gives the stand-in of a lone external port at least 1x1 ("we may end up with dimension-less hull rectangles which causes the scanline to fail"), but nothing does this for ordinary nodes.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

```
algorithm: layered
node c {
  portConstraints: FIXED_SIDE
  elk.layered.compaction.connectedComponents: true
  port CW2 { ^port.side: WEST }
  port CW3 { ^port.side: WEST }
  node N2_2
  node N2_3
  node N2_4
  node N4_1
  edge N2_2 -> N2_4
  edge N2_3 -> N2_4
  edge CW3 -> N4_1
}
```

It exits 0 and the output has 17 `NaN` values. Removing any node, port, edge or option gives a finite layout. `elk-models/tickets/layered/213_componentsCompaction.elkt` gives 73.

**What was checked**

- Node sizes on the graph above: 1x1, 0x30 and 30x30 are finite, 30x0 is `NaN`.
- eclipse-elk/elk#1249 has the same symptom from another origin (hitboxes with the same centre, one dropped by the `TreeSet`). With the comparator of its fix eclipse-elk/elk#1253 alone, both graphs here are still `NaN`; in the trace the set rejects nothing before the first infinite value. An experiment that handles a zero-height rectangle's insert and delete together makes both graphs finite and leaves #1249's graph `NaN`.
- All of #1253 makes both graphs finite, because its fallback gives up the passes whose constraints are cyclic. The compaction is then lost: the compound node of `213` is 144x174, against 95x199 in the experiment.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `ScanlineConstraintCalculator`, `ComponentsCompactor`, "connectedComponents compaction" and "NaN": eclipse-elk/elk#1249 and #1251 (spacing) are the only neighbours.

**Not checked**

- eclipse-elk/elk#1255 (open), which rejects passes with non-finite positions. By its diff it would hide this like #1253 does; it was not run.
- Whether the copy of the scanline in `alg.common` has a caller with zero-height hitboxes. Its constraint sweep has the same event order.

**Suggested direction** (not tried)

Give every event of a zero-height rectangle the order insert, then delete, while a rectangle that only touches another still gives no constraint; or give dimension-less hull rectangles a minimal size, as the port stand-in gets. Regression test: the graph above, asserting finite coordinates and no overlap of the components.
