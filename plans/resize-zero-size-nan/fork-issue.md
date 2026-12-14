<!-- SPDX-License-Identifier: EPL-2.0 -->

# Fork issue: the `NaN` ports of a resized zero-size node (#108)

## Evidence (T1, 2026-12-13)

Oracle: `8bca22f4` with patches 0001-0004, JDK 21.0.1, macOS arm64. The trace comes from scratch copies of `ElkUtil`,
`ScanlineOverlapCheck` and `LGraphUtil` with print lines, compiled ahead of the oracle jars. With the traced `ElkUtil`
and `ScanlineOverlapCheck`, 879 of 1,070 corpus outputs were byte-equal to the sweep cache; the other 191, all
`disco`, differ only in the identity hash of `debug.discoGraph`.

The traced copies, the case list and the scratch graphs were in `$TMPDIR` and are not committed. To repeat a run: trace a
scratch class as `.agent-notes/spore-scanline-0004.md` describes, and list the cases whose cached sweep output holds a bare
`NaN` or `Infinity`, plus the `results.jsonl` rows with the scanline message, as `.agent-notes/resize-zero-size-nan.md`
describes. The small graphs are repros A and B with the changes named below, written again by hand.

### Trace of repro B

| Step                | Node `a`                            | Node `b`                            |
| ------------------- | ----------------------------------- | ----------------------------------- |
| `oldSize`, `newSize` | (0, 0), (24, 24)                   | (0, 0), (24, 24)                    |
| ratios              | `Infinity`, `Infinity`              | `Infinity`, `Infinity`              |
| port before, after  | `pa` WEST (0, 0), (0, `NaN`)        | `pb` WEST (0, 0), (0, `NaN`)        |
| sweep 1: rect       | x -4, y `NaN`, w 32, h `NaN`        | x -4, y `NaN`, w 32, h `NaN`        |
| sweep 1: centre     | (12, 12)                            | (12, 112)                           |
| sweep 2: centre     | (12, `NaN`)                         | (12, `NaN`): the insert fails       |

`s` and `t` start on one point (`t` is shifted by under 0.001) and overlap, so a second iteration runs. Sweep 1 still
orders `a` and `b` by their imported centres; before sweep 2 `updateGraph` replaces them by the rectangles' centres.

### Trace of one corpus case

`retarget/sporeOverlap/default/realworld/ptolemy/hierarchical/sr_threadedcomposite_MulticoreExecution`: `N2` and `N8`
(0 x 0, new size 231.446 x 96) get ratio `Infinity` and their WEST ports `P2` and `P12` go from y 0 to y `NaN`. The
parents `N1` and `N7` then get the new height `NaN`. In the root's second sweep both have the rectangle x -4, y `NaN`,
w 255.446 and the centre (123.724, `NaN`), and the insert fails.

### Removals

Repro A (`port p1`, `node c1`): without either line the layout is clean. Planning's form (`algorithm: fixed`, a WEST
side) is not minimal: without the algorithm the default layout (layered) gives the same `NaN`, and layered also sets the
side itself.

Repro B, one element removed at a time:

| Removed or changed                            | Result                                   |
| --------------------------------------------- | ---------------------------------------- |
| `algorithm: sporeOverlap`                     | clean                                    |
| `a`, `pa`, `ca`, `b`, `pb` or `cb`            | lays out, `NaN` in the output            |
| `b`'s position, or moved to (100, 0)          | lays out, `NaN` in the output            |
| `s`, `t`, or both                             | lays out, `NaN` in the output            |
| `t` moved to (500, 0)                         | lays out, `NaN` in the output            |
| `b`'s position (0, 1)                         | still throws                             |
| `a` and `b` sized 1 x 1                       | clean                                    |
| `sporeOverlap` and WEST ports inside          | still throws (the form the tests pin)    |
| the same, sized 1 x 1                         | clean                                    |
| `sporeOverlap` inside, ports without a side   | clean (the side stays `UNDEFINED`)       |

### Scope

`algorithm: fixed`, one port on a 0 x 0 graph that becomes 30 x 30:

| Side  | at (0, 0)     | at (3, 5)        | (0, 0) with `FIXED_POS` |
| ----- | ------------- | ---------------- | ----------------------- |
| WEST  | (0, `NaN`)    | (3, `Infinity`)  | (0, 0)                  |
| EAST  | (30, `NaN`)   | (33, `Infinity`) | (30, 0)                 |
| NORTH | (`NaN`, 0)    | (`Infinity`, 5)  | (0, 0)                  |
| SOUTH | (`NaN`, 30)   | (`Infinity`, 35) | (0, 30)                 |

With `elk.padding` 0 on every side the same graph stays 0 x 0, and both ratios are 0 / 0 = `NaN` (run at review):

| Side  | at (0, 0)    | at (3, 5)    |
| ----- | ------------ | ------------ |
| WEST  | (0, `NaN`)   | (3, `NaN`)   |
| EAST  | (0, `NaN`)   | (3, `NaN`)   |
| NORTH | (`NaN`, 0)   | (`NaN`, 5)   |
| SOUTH | (`NaN`, 0)   | (`NaN`, 5)   |

- `FIXED_SIDE`, `FIXED_ORDER` and `FIXED_RATIO` give the `NaN` too. An `UNDEFINED` side is left alone: `calcPortSide`
  returns `UNDEFINED` for a 0 x 0 node and no arm of the switch runs.
- Only the extent along the side matters: size (1, 0) gives the `NaN` for a WEST port, size (0, 1) does not.
- Root algorithms that show it on repro A with a WEST side: layered, `fixed`, `sporeOverlap`, `sporeCompaction`. The
  others (`box`, `disco`, `force`, `mrtree`, `radial`, `random`, `rectpacking`, `stress`, `topdownpacking`, `vertiflex`)
  do not. A nested node keeps its `NaN` port when the parent's algorithm does not place ports.
- `box`: `ElkUtil.resizeNode(ElkNode)` (`ElkUtil.java:187`) reaches the same formula. `nodeSize.constraints: [PORTS]`, or
  `[MINIMUM_SIZE]`, on a 0 x 0 node with one WEST port gives `NaN`.
- Callers with `movePorts = true` at `8bca22f4`: `ElkUtil.java:244` (called by `BoxLayoutProvider.java:189, 370`,
  `DotExporter.java:208`, `Draw2DLayoutProvider.java:110`), `FixedLayoutProvider.java:74, 146`,
  `ElkGraphLayoutTransferrer.java:379, 780`, spore's `ElkGraphImporter.java:288`.
- Labels: the label arm never writes a non-finite value for a finite label. With `oldSize` (0, 0) both comparisons of
  `widthPercent - heightPercent` are false, and with one zero extent the infinite percentage is never the one multiplied.
  Eleven runs (size 0 x 0, 0 x 10 and 10 x 0) agree.
- `LGraphUtil.resizeNode` (`LGraphUtil.java:91-131`): the same formula, with ratios and differences cast to `float`
  (`:96-99`; `Infinity` and `NaN` pass through the cast), reached from
  `HierarchicalNodeResizingProcessor.java:105`. The trace shows ports going from 0 to `NaN` in four `INCLUDE_CHILDREN`
  graphs. All four outputs were finite, because the parent graph's layout places the ports again.

### Oracle values the tests pin

The two scope tables above, and the sized control (B with `sporeOverlap` and WEST ports inside, `a` and `b` sized 1 x 1): `a`
(23.99935841245296, 16.00000000002215) and `b` (16, 116), both 16 x 16; `s` (8, 8); `t` (16, 8.00000000002215); graph
47.99935841245296 x 140; `pa` (0, 0).

### Weight

Every corpus case with a non-finite number in its cached output, and every one that throws this message, was run again
with the trace. "First" means that the first non-finite port position came out of `ElkUtil.resizeNode` from a finite
position, finite sizes and a zero old extent.

| Cases                         | Count | First in `ElkUtil.resizeNode` |
| ----------------------------- | ----- | ----------------------------- |
| `fixed`, laid out             | 261   | 261                           |
| `sporeCompaction`, laid out   | 271   | 271                           |
| `sporeOverlap`, laid out      | 245   | 245                           |
| `sporeOverlap`, throws        | 26    | 26                            |
| `box`, laid out               | 5     | 5                             |
| `disco`, `radial`, `layered`  | 288   | 0 (191, 90 and 7: other causes) |

The 7 `layered` cases are `tickets/layered/213_componentsCompaction` (#147): no link to this mechanism.

### History

- `629b5f4c` (2015-10-20, "Initial commit of all the plug-in code."): the ratio and the multiplication, in
  `KimlUtil.resizeNode` and in `LGraphUtil.resizeNode`.
- `6d070d10` (2016-11-10, "#74: More fixes to core."): `ElkUtil.resizeNode` moves to the new graph model and from `float`
  to `double`. The formula is unchanged.
- `c513c0f9` (2020-02-14, #489): changes only how `newSize` is computed.
- `c0bfcaf5` (2017-12-27): SPOrE, with its `resizeNode(…, true, true)` call and the scanline's throw.
- `ElkUtil.java` is the same at `8bca22f4` and at the checkout's HEAD, and upstream `master` has the same lines today.

### Port

All 102 scratch graphs were run through the port: 94 equal the oracle within AD-4 (including the non-finite values), 3
throw the same exception and message, and 5 are scratch files both parsers reject.

### Earlier reports

Both trackers, all states, searched for `resizeNode`, `heightRatio`, "zero size node port NaN", "port position ratio",
"0x0 node port", "NaN port position" and "Invalid hitboxes for scanline overlap". No report of this cause. Near misses
with other causes: knowvah/elk#29, knowvah/elk#38, eclipse-elk/elk#1243.

## Issue body

Title: core: ElkUtil.resizeNode gives NaN port positions when the node had size 0 (sporeOverlap then throws "Invalid hitboxes")

**Branch:** `fix/resize-zero-size-node-ports`

**ELK:** `master` at `8bca22f4`; upstream `master` has the same lines on 2026-12-13. The ratio has been there since `629b5f4c` (2015-10-20, "Initial commit of all the plug-in code.", then in `KimlUtil`). `6d070d10` (2016-11-10, `#74: More fixes to core.`) moved it to the new graph model and from `float` to `double`. SPOrE's call and the scanline's throw came with `c0bfcaf5` (2017-12-27).

**Found by:** knowvah/elk-engine#108 (26 corpus cases that throw). Journal: `plans/resize-zero-size-nan/decision-journal.md` and `fork-issue.md` on `chore/issue-queue` of knowvah/elk-engine (the branch is not pushed yet, so they arrive with the squash for #108).

**Defect**

`plugins/org.eclipse.elk.core/src/org/eclipse/elk/core/util/ElkUtil.java`, `resizeNode(ElkNode, double, double, boolean, boolean)`:

```java
266        double widthRatio = newSize.x / oldSize.x;
267        double heightRatio = newSize.y / oldSize.y;
   …
304                case WEST:
305                    if (!fixedPorts) {
306                        port.setY(port.getY() * heightRatio);
307                    }
308                    break;
```

Ports without `FIXED_POS` keep their relative position along their side. A node that starts with an extent of 0 has no relative position to keep: the ratio is `Infinity`, so a port at 0 gets `0 * Infinity = NaN` and a port at any other position gets `Infinity`. The NORTH, EAST and SOUTH arms do the same (`:289`, `:295`, `:300`).

A size of 0 is the normal start of a compound node: its size comes from its content. The `NaN` stays when nothing places the ports afterwards, that is, on the root graph, or when the parent's algorithm leaves ports alone (`fixed`, `box`, `random`, `topdownpacking`, SPOrE).

**Consequence: sporeOverlap throws**

With `sporeOverlap` on the parent, the `NaN` port makes the node's margins `NaN`, so its rectangle has `y = NaN` and `height = NaN`. After the first iteration `ElkGraphImporter.updateGraph` (`:240-251`) takes the rectangle's centre as the node's centre. Two such nodes with the same left side and centre x then both have a centre y of `NaN`. `ScanlineOverlapCheck` (`:130-142`) sorts by left side, centre x and centre y, "which is unique"; `Double.compare(NaN, NaN)` is 0, `TreeSet.add` returns false, and `:166` throws `IllegalStateException`. `shiftUntilUnique` does not separate them, because `KVector.equals` is false for `NaN`.

This is not a second defect. The scanline's assumption is broken from outside, and the same graphs give `NaN` positions when they do not throw.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

The `NaN`, with no options at all (default algorithm, layered):

```
port p1
node c1
```

It exits 0. The graph is 24 x 24 and `p1` is at x 0, y `NaN`. Without `p1` or without `c1` the output has no `NaN`.

The throw:

```
algorithm: sporeOverlap
node a {
    port pa
    node ca
}
node b {
    layout [ position: 0, 100 ]
    port pb
    node cb
}
node s
node t
```

```
java.lang.IllegalStateException: Invalid hitboxes for scanline overlap calculation.
```

`s` and `t` overlap, so a second iteration runs; in the first one the centres of `a` and `b` are still finite.

**What was checked**

- Both repros are minimal by element. For the second, each of the nodes, the ports, `b`'s position and the algorithm was removed in turn: none throws. Without the algorithm the output is clean; every other removal leaves `NaN` in it. With `a` and `b` sized 1 x 1 there is no throw and no `NaN`.
- The values, from print lines in copies of the classes placed first on the classpath (no change to the build): for `a` and `b`, `oldSize` (0, 0), `newSize` (24, 24), both ratios `Infinity`, port y 0 before and `NaN` after. At the throw both nodes have the rectangle x -4, y `NaN`, width 32, height `NaN` and the centre (12, `NaN`).
- All four sides, with `algorithm: fixed`: a port at (0, 0) gets `NaN` along its side, a port at (3, 5) gets `Infinity`. `portConstraints: FIXED_POS` is clean; `FIXED_SIDE`, `FIXED_ORDER` and `FIXED_RATIO` are not. Only the extent along the side has to be 0.
- The one-argument `ElkUtil.resizeNode(ElkNode)` (`:187`) reaches the same lines: `algorithm: box` with `nodeSize.constraints: [PORTS]` on a 0 x 0 node with one WEST port gives `NaN`.
- The label arm of the method (`:317-336`) also divides by the old size, but gives no `NaN`: its comparisons are false when both percentages are infinite or `NaN`, and the infinite one is never multiplied. Eleven runs with a size of 0 in one or both directions agree.
- The corpus (`elk-models`), one run per model and algorithm: 782 layouts have `NaN` output that starts at this multiplication (`sporeCompaction` 271, `fixed` 261, `sporeOverlap` 245, `box` 5), and so do all 26 `sporeOverlap` cases that throw. The `NaN` outputs of `disco`, `radial` and `layered` there do not start here.
- The second repro throws with and without eclipse-elk/elk#1247 (the overlap walk in `ScanlineOverlapCheck`).
- No existing report on eclipse-elk/elk or knowvah/elk: searched for `resizeNode`, `heightRatio`, "zero size node port NaN", "port position ratio", "NaN port position" and the exception message. eclipse-elk/elk#1270 and eclipse-elk/elk#1272 have other causes (layered post-compaction), and so had eclipse-elk/elk#1243 (coincident centres, fixed).

**Not checked**

- `LGraphUtil.resizeNode` (`alg.layered`, `LGraphUtil.java:91-131`) has the same formula, and with `INCLUDE_CHILDREN` its ports do become `NaN` (traced in four small graphs, called from `HierarchicalNodeResizingProcessor.java:105`). In all four the parent graph's layout placed the ports again and the output was clean. Whether the `NaN` can survive there is not known.
- The other callers that move ports were listed but not run: `FixedLayoutProvider.java:74`, `DotExporter.java:208`, `Draw2DLayoutProvider.java:110`, and the static transfer in `ElkGraphLayoutTransferrer.java:780`.
- The fix below.
- Other JDKs and platforms. Nothing in the mechanism depends on them.

**Suggested direction** (not tried)

When the old extent is 0 there is no ratio to keep, so leave the coordinate along that side as it is (a ratio of 1), in `ElkUtil.resizeNode` and, for the same reason, in `LGraphUtil.resizeNode`. `ElkUtil.resizeNode` also returns the two ratios; its callers should be checked before that value changes. Making the scanline accept `NaN` would only hide the throw: the positions would still be `NaN`. Regression tests: the two graphs above (no coordinate is `NaN`; the second one lays out).

## Filed

Fork issue: knowvah/elk#44 (<https://github.com/knowvah/elk/issues/44>), label `queue:ready`, 2026-12-13.

The body above is the filed text. Its references to `chore/issue-queue` resolve once that branch is pushed; until then the
issue stands on its own repros and counts. Not in the filed text: `LGraphUtil.resizeNode` casts its ratios to `float`, which
changes nothing for `Infinity` and `NaN`.
