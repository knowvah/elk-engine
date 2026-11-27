<!-- SPDX-License-Identifier: EPL-2.0 -->

# Diagnosis: the failing assert at `ThresholdStrategy.java:395` (issue #128)

```text
Mechanism: The space is not negative: it is NaN. Post-compaction's scanline constraint calculation takes an infinite
           minimum spacing for a compaction graph that holds only external port dummies, enlarges the hitbox by it and
           shrinks it again, and Infinity - Infinity leaves a NaN y and height that travel up the hierarchy into BK.
Origin: org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/compaction/EdgeAwareScanlineConstraintCalculation.java:167
        (with :181; the first NaN is written at :252-253)
Outcome: elk-layout-defect
Graph: the root graph G1 (the BK run that fails), layout LEFTUP; the NaN is made two levels below, in N79
Block: long edge dummies #16, #12, #4 of edge G1.E14; neighbour: n_Vehicle (N78), y = NaN; worst gap: NaN
```

All numbers below come from the oracle (pin `8bca22f4`, patches 0001-0004, JDK 21.0.1, macOS arm64), on the loops sweep
case `c/model/realworld/ptolemy/hierarchical/tdl_activerearsteeringct_ActiveRearSteeringCT.json/org.eclipse.elk.layered.compaction.postCompaction.strategy=LEFT_RIGHT_CONNECTION_LOCKING`,
through the shadow-class probe described at the end. Paths are relative to
`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/` of the pinned Java.

## Mechanism

`SimpleThresholdStrategy.process` asserts that the space `checkSpaceAbove` returns is zero or positive. On this case
the value is `NaN`, so both arms of the assert are false. The NaN is not made in BK. It is made by
`HorizontalGraphCompactor` in a graph two hierarchy levels below, and it reaches the root graph's BK run through a
port position.

## Origin

`intermediate/compaction/EdgeAwareScanlineConstraintCalculation.java`, `calculateForOrthogonal`:

```java
163        double minSpacing = compactor.cGraph.cNodes.stream()
164            .mapToDouble(n -> {
165                // ignore external ports since their spacing is internally set to 0
166                if (n.origin instanceof LNode && ((LNode) n.origin).getType() == NodeType.EXTERNAL_PORT) {
167                    return Double.POSITIVE_INFINITY;
168                }
   …
181            }).min().orElseGet(() -> 0.0);
   …
184        compactor.cGraph.cGroups.stream()
185            .forEach(g -> {
186                alterGroupedHitboxOrthogonal(g, minSpacing, 1);
187                schedule.add(() -> alterGroupedHitboxOrthogonal(g, minSpacing, -1));
188            });
```

`Double.POSITIVE_INFINITY` is meant as "leave this node out of the minimum". That works only while the graph holds one
other CNode. When every CNode is an external port dummy, the stream is not empty, so `orElseGet` does not apply and
`minSpacing` is `Infinity`. `alterGroupedHitboxOrthogonal` hands it to `alterHitbox` (`:251-254`; the two trailing comments are this document's):

```java
251        } else if (n.origin instanceof LNode) {
252            n.hitbox.y -= delta;          // +1: 0 - Infinity = -Infinity;  -1: -Infinity + Infinity = NaN
253            n.hitbox.height += 2 * delta; // +1: 8 + Infinity = Infinity;   -1: Infinity - Infinity = NaN
254        }
```

The enlarge and the scheduled restore are meant to cancel. With an infinite spacing they do not: the hitbox keeps a
NaN `y` and `height`.

Probe (round 4, the only call of the run with a non-finite `minSpacing`):

```text
P128 EASCC orthogonal minSpacing=Infinity cNodes=1
P128 EASCC   before enlarge n(external_port)_G1.N78.N79.P179 hitbox=Rect[x=12.0,y=0.0,w=0.0,h=8.0]
P128 EASCC   after enlarge (+1) n(external_port)_G1.N78.N79.P179 hitbox=Rect[x=12.0,y=-Infinity,w=0.0,h=Infinity]
P128 EASCC   after restore (-1) n(external_port)_G1.N78.N79.P179 hitbox=Rect[x=12.0,y=NaN,w=0.0,h=NaN]
```

`calculateForSpline` has the same construct (`:85-103`, then `alterHitbox(n, minSpacing, ±1)` at `:108-109`). It was
read, not probed on this case (the model routes orthogonally); T3 checks it on the minimal repro.

## Causal chain

Each step names the Java line and the probe line that shows it. "read" marks a step taken from the source between two
probed states.

1. **A component of `N79` holds one external port dummy and nothing else.** `N79` ("Lin Einspurmodell") has the port
   `P179` with no edge inside `N79`. `ComponentsProcessor.split` gives its dummy a component of its own. Probe:
   `P128 CGRAPH transform origin=ElkNode "N79" cNodes=1 … layers=1`, and `after-combine(components=2)`.
2. **`minSpacing` is `Infinity` and the hitbox becomes NaN** (the origin above). The option
   `compaction.postCompaction.strategy` only has to differ from `NONE` (`HorizontalGraphCompactor.java:82-85` returns
   early otherwise); the constraint calculation runs once, on the first `compact()`, for every strategy.
3. **The component's size and offset become NaN.** `LGraphToCGraphTransformer.applyLayout` (`:501-510`) takes the
   bounding box of all hitboxes. Probe: `P128 SCAN after HorizontalGraphCompactor graph(origin=ElkNode "N79" …)
   nonFinite 0 -> 2`, `graph size = 0.0 NaN`, `graph offset = -12.0 NaN`.
4. **The dummy's position becomes NaN when the components are combined.** `AbstractGraphPlacer.moveGraph`
   (`components/AbstractGraphPlacer.java:77-80`) adds the component's offset to each node position. Probe:
   `P128 SCAN after-combine(components=2) ComponentsProcessor graph(origin=ElkNode "N79" …) nonFinite 0 -> 1`,
   `node EXTERNAL_PORT n(external_port)_G1.N78.N79.P179 pos = 0.0 NaN`. The graph's own size stays finite here.
5. **The ElkPort `N79.P179` gets `y = NaN`** (read: `graph/transform/ElkGraphLayoutTransferrer.java:105-111`,
   `elkport.setLocation(portPosition.x, portPosition.y)`), and `N79` is set to `FIXED_POS` (`:369`).
6. **The parent graph `N78` imports the port with that position.** Probe, before `N78`'s first processor:
   `node NORMAL n_Lin Einspurmodell port EAST p_G1.N78.N79.P179 pos = 802.0 NaN`.
7. **The node's margin becomes NaN.** Probe: `P128 SCAN after InnermostNodeMarginCalculator graph(origin=ElkNode "N78"
   …)`, `node NORMAL n_Lin Einspurmodell margin(t,b,l,r) = NaN NaN 8.0 8.0`.
8. **BK in `N78` places every block that touches that node at NaN.** `BKAligner.insideBlockShift` (`:210-211`) makes
   the block's `innerShift` NaN from the port position, and `BKCompactor.placeBlock` (same-class arm, `:222-266`) takes
   `Math.min`/`Math.max` over terms with the NaN margin. Probe (verbose round 1, run 61):
   `PLACED root=#1[EXTERNAL_PORT n(external_port)_G1.N78.P168] y=NaN`, `PLACED root=#4[NORMAL n_Const] y=NaN`. After
   `BKNodePlacer`: `N78`'s external port dummies `P168` and `P170` have `pos = 0.0 NaN`. No `process` call of `N78`
   has a NaN neighbour (run 63 has one call, `availableSpace=76.16666666666669`), so the assert does not fire here.
9. **The root graph `G1` imports `N78` ("Vehicle") with NaN ports.** Probe, before `G1`'s first processor:
   `nonFinite 0 -> 6`, the six ports `P168`-`P173` of `n_Vehicle` with `pos = … NaN`; after
   `InnermostNodeMarginCalculator` its margin is NaN too, and BK gives it `y = NaN`, `innerShift = NaN`.
10. **`checkSpaceAbove` returns NaN.** `p4nodes/bk/BKAlignedLayout.java:199-202` takes
    `Math.min(availableSpace, minYCurrent - (maxYNeighbor + spacing))`, and `Math.min` with a NaN argument is NaN.
    The block is the three long edge dummies of `G1.E14`; the upper neighbour of one of them is `n_Vehicle`:

    ```text
    P128 PROCESS run=76 arm=above ASSERT-FAILS layout=LEFTUP free=#16[LONG_EDGE n(long_edge)_3] isRoot=true
         edge=e_G1.E14 … fix=p_G1.N174.P405[n_RearActuatorController] block=p_0[n(long_edge)_3] delta=56.5
         availableSpace=NaN shiftBlock(NaN)
    P128   BLOCKNODE #12[LONG_EDGE n(long_edge)_6] root=#16 y=-10.0 innerShift=0.0 minY=-10.0 maxY=-9.0
           neighbour=#11[LONG_EDGE n(long_edge)_5] maxY(nb)=-61.400000000000006 spacing=10.0 term=41.400000000000006
    P128   BLOCKNODE #4[LONG_EDGE n(long_edge)_3] root=#16 y=-10.0 innerShift=0.0 minY=-10.0 maxY=-10.0
           neighbour=#3[NORMAL n_Vehicle] y(nb)=NaN innerShift(nb)=NaN minY(nb)=NaN maxY(nb)=NaN spacing=10.0 term=NaN
    P128   BLOCKNODE #16[LONG_EDGE n(long_edge)_3] root=#16 y=-10.0 innerShift=0.0 minY=-10.0 maxY=-10.0
           neighbour=#15[NORMAL n_RearActuatorController] maxY(nb)=-20.0 spacing=10.0 term=0.0
    ```

11. **The assert fails** (`p4nodes/bk/ThresholdStrategy.java:395`): `DoubleMath.fuzzyEquals(NaN, 0, 1e-4)` is false
    and `NaN >= 0` is false. Stack: `process` (`:395`), `postProcess` (`:358`), `BKCompactor.horizontalCompaction`
    (`:154`), `BKNodePlacer.process` (`:226`), `ElkLayered.layout` (`:611`).

**Without `-ea`** the run goes on: `shiftBlock(#16, NaN)` makes the block's `y` NaN, `process` returns
`NaN > 0 == false`, and the layout ends with NaN coordinates. The canonical dump of the case holds 73 NaN values: the
root's height, the `y` of all 11 children of `G1` and all 3 of `N78`, 7 port `y` values (six on `N78`, `P179` on `N79`)
and 51 edge coordinates in `G1` and `N78`. The port computes the same dump: its
hash equals the oracle's `d30b9bb5c882d802455eef2e2bddc5104384c50cbaa7439f9380b2cc10c50adc` (the row the loops sweep
already pins). So the assert is right to object, and it is the first check that notices: the defect is the NaN, an
ELK layout defect, not a wrong assert.

## Ruled out

| Hypothesis | Verdict | Evidence |
| ---- | ---- | ---- |
| A block already overlaps its neighbour before post-processing (#128) | ruled out | At `postProcess` entry no adjacent pair of any layer is below `-EPSILON` in any of the 76 `horizontalCompaction` runs (`PRE … overlaps=0` 76 times). The failing term is NaN, not a negative gap. |
| An earlier post-processing shift makes the overlap (planning note) | ruled out | Run 76 has no `shiftBlock` before the failing call: it is the run's first `process` call. At `postProcess` exit `overlaps=0` in all 76 runs. |
| A floating-point residue just past `EPSILON` (#128) | ruled out | Per run, the worst gap at `postProcess` entry is `0.0` (60 runs), `-7.105427357601002E-15` (3 runs), `-2.842170943040401E-14` (1 run), NaN (8 runs: `N78` and `G1`) or absent (4 runs with one node per layer). The two residues are ten orders of magnitude inside `EPSILON = 1e-4`; no `process` call receives them as a negative space. Of the 116 `process` calls of the no-`-ea` run (78 above, 38 below), 115 return a space `>= 0` and one returns NaN. No call returns a negative number. |
| `checkSpaceAbove` uses another spacing than `placeBlock` did (planning note) | ruled out for this case | `spacing=10.0` on all three block nodes, and the two finite terms are `41.4` and `0.0`. (The `CLASSES` arm of `placeBlock` does use `SPACING_NODE_NODE` where `checkSpaceAbove` uses the node-type spacing, `BKCompactor.java:273` against `BKAlignedLayout.java:202`; no probe value of this case depends on it. Not followed further.) |
| The assert is wrong on valid input (D5 row 2) | ruled out | The input to the failing BK run is not valid: a node of the graph has NaN ports and a NaN margin before BK starts (chain step 9). |
| The planning lead: a child's compacted **size** feeds an ancestor's BK | half right | A child's result does feed the ancestors, but it is a port position, and the child's size stays finite (`n_Lin Einspurmodell size.y=3693.706666666668`). |
| A port defect | ruled out | The port's hash equals the oracle's on this case with the sites off (#112), NaN values included, and T2's live site throws on the same cases as the JVM. |

## Why these cases and no others

All eight loops cases of the model, on the probe under the `-ea` switch:

| Model form | Variant | Non-finite compaction graph | Throws at `:395` |
| ---- | ---- | ---- | ---- |
| flattened | `wrapping.strategy=SINGLE_EDGE`, `MULTI_EDGE` | no | no |
| flattened | `postCompaction.strategy=EDGE_LENGTH`, `LEFT_RIGHT_CONNECTION_LOCKING` | no | no |
| hierarchical | `wrapping.strategy=SINGLE_EDGE`, `MULTI_EDGE` | no | no |
| hierarchical | `postCompaction.strategy=EDGE_LENGTH` | yes (`N79`, 1 CNode) | **yes** |
| hierarchical | `postCompaction.strategy=LEFT_RIGHT_CONNECTION_LOCKING` | yes (`N79`, 1 CNode) | **yes** |

- The wrapping cases leave post-compaction at `NONE`, so `HorizontalGraphCompactor` returns before the constraint
  calculation.
- The flattened model has no hierarchy, so no external port dummies and no component made only of them.
- Both hierarchical post-compaction cases fire, at the same call. #112 reported one because
  `test/corpus/loops-sweep.test.ts` replays every second case by default (`DEFAULT_STRIDE = 2`) and the two cases are
  neighbours in the results file. T2's stride-1 pass shows both (section "Reach").

What a graph needs to hit the defect: a hierarchical node laid out by `layered` with
`compaction.postCompaction.strategy` other than `NONE`, and a connected component of that node's graph that holds only
external port dummies (the plain case: a port of the node with no edge on the inside). The NaN then needs a path to a
BK `process` call with `edgeStraightening=IMPROVE_STRAIGHTNESS` (the default) to fail **this** assert; without such a
path the layout still carries the NaN (the output is wrong either way).

## The probe (how to rebuild it)

Nothing is written outside `$TMPDIR/p128/`. The pinned sources are copied into `shadow/src/<package path>/`, edited as
below, compiled with `javac -cp <classpath>` into `shadow/classes`, and run with `shadow/classes` first on the
classpath of `tools/vectors/LayeredLoopsVectors.java --dump <case> <models dir> <out dir>`. The classpath is
`build_classpath` of `tools/oracle/loops-sweep.sh` (source the script without its last line, `main "$@"`); the run goes
through `jp_run` of `tools/vectors/java-program.sh`, with the script's `JAVA_TOOL_OPTIONS` (`-XX:hashCode=2 …`) and,
for the assert, `-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy` in front. Every trace line goes to
`System.err`, starts with `P128` and is printed only when the environment variable `P128_TRACE` is set (`2` adds the
per-node dumps). With the variable unset, and with it set, the dump's hash is the recorded one.

| Shadow file | Method | What is printed |
| ---- | ---- | ---- |
| `p4nodes/bk/P128.java` (new) | helpers | `n(node)`: id, type, name; `overlaps(tag, graph, bal, spacings)`: every adjacent pair of every layer with `getMinY(cur) - getMaxY(upper) - spacing < -1e-4`, the count and the worst gap; `dump`: per node `y`, `innerShift`, size, margin, root, sink |
| `p4nodes/bk/BKCompactor.java` | `horizontalCompaction` | `HC begin` (run number, layout, graph origin, strategy); the class shifts; `overlaps` and `dump` before and after `threshStrategy.postProcess()` |
| | `placeBlock` | (verbose) each same-class and class-graph step with spacing, threshold and both roots' `y`; `PLACED root … y` |
| `p4nodes/bk/ThresholdStrategy.java` | `process` | after `checkSpaceAbove` / `checkSpaceBelow`: arm, layout, `pp.free`, `pp.isRoot`, edge, fix and block ports, `delta`, `availableSpace`, and `ASSERT-FAILS` when the assert's condition is false; then the block (next row) when `!(availableSpace >= 0)` |
| `p4nodes/bk/BKAlignedLayout.java` | `traceBlock` (new), `shiftBlock` | per block node: `y`, `innerShift`, size, margin, `getMinY`, `getMaxY`, the neighbour and its values, the spacing and the term; each `shiftBlock` call with its delta |
| `P128Scan.java` (new), `ElkLayered.java` | `layout`, `doLayout` | after each processor, after `combine` and after `resizeGraph`: when the number of non-finite values of the LGraph changes (graph size, offset, padding, layer sizes, node position, size, margin, ports, labels, bend points), the processor and the first 12 values |
| `intermediate/compaction/LGraphToCGraphTransformer.java` | `transform`, `applyLayout` | the CNode count and, when a hitbox is non-finite, every CNode with its origin, hitbox and `hitboxPreCompaction` |
| `intermediate/compaction/EdgeAwareScanlineConstraintCalculation.java` | `calculateForOrthogonal` | when `minSpacing` is not finite: its value, and every hitbox before the enlarge, after it and after the restore |

History of the origin (`git -C ../elk log`, pin `8bca22f4`): the `POSITIVE_INFINITY` sentinel for external ports came
with `dc4c17d0` (2016-02-17, "Added one dimensional compaction and horizontal compaction intermediate processor"), moved
to this class in `648ea22f` (2017-06-21, "migrated post compaction to new alg.common.compaction plugin"), and was
copied into the spline arm in `767708e4` (2017-07-05, "first version of post compaction that allows spline edges"). The
assert lines (`ThresholdStrategy.java:390-406`) date from `995b8b4d` (2016-02-17), `f15ca95a` (2016-07-19) and
`772fa263` (2018-05-03).

## Reach

T2 (D4): the port with one site live at a time, as a scratch edit of
`src/alg/layered/p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts` that was never staged:
`devAssert(() => fuzzyEquals(availableSpace, 0, EPSILON) || availableSpace >= 0, () => 'P128 site :<line> availableSpace=… delta=…')`
with `fuzzyEquals` of `src/guava/DoubleMath.ts` and a local `EPSILON = 0.0001`. The detail message is not in the Java;
it marks the site in a sweep's mismatch line. Each pass ran `npx vitest run src/alg/layered/p4nodes/bk/` and then the
nine sweep tests in one vitest run with `<NAME>_SWEEP_STRIDE=1` (pass A 384 s, pass B 410 s).

| Sweep test | Cases in the cache | Replayed at stride 1 | Pass A (`:395`) hits | Pass B (`:403`) hits |
| ---- | ---- | ---- | ---- | ---- |
| `phase-sweep` | 32,652 | 30,265 (2,648 of them oracle throws; 1,792 refused, 595 timeouts) | 0 | 0 |
| `order-sweep` | 6,728 | 6,280 (448 refused) | 0 | 0 |
| `placement-sweep` | 8,410 | 1,970 (6,440 refused) | 0 | 0 |
| `routing-sweep` | 6,728 | 6,280 (448 refused) | 0 | 0 |
| `pipeline-sweep` | 7,246 | 6,646 (600 refused) | 0 | 0 |
| `labels-sweep` | 1,105 | 950 (155 refused) | 0 | 0 |
| `loops-sweep` | 3,073 | 3,073 (76 of them oracle throws) | **2** | 0 |
| `compound-sweep` | 1,169 | 1,169 | 0 | 0 |
| `label-sizing-sweep` | 759 models | 759 (sizes labels only; no layout runs, so it cannot reach BK) | 0 | 0 |
| unit and vector suites of `p4nodes/bk/` | 7 files, 253 tests | all | 0 failed | 0 failed |

The pass A hits, both `UNEXPECTED THROW AssertionError: P128 site :395 availableSpace=NaN delta=56.5`:

- `c/model/realworld/ptolemy/hierarchical/tdl_activerearsteeringct_ActiveRearSteeringCT.json/org.eclipse.elk.layered.compaction.postCompaction.strategy=EDGE_LENGTH`
- `c/model/realworld/ptolemy/hierarchical/tdl_activerearsteeringct_ActiveRearSteeringCT.json/org.eclipse.elk.layered.compaction.postCompaction.strategy=LEFT_RIGHT_CONNECTION_LOCKING`
  (the #112 case: the positive control)

JVM confirmation, both on the unmodified oracle (`tools/oracle/loops-sweep.sh --dump <case> <dir>` with
`JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy`): each exits 1 with
`java.lang.AssertionError at …ThresholdStrategy$SimpleThresholdStrategy.process(ThresholdStrategy.java:395)`. The port's
`availableSpace` and `delta` equal the probe's (`NaN`, `56.5`). No port-only hit (stop 5 does not fire).

**Does any case reach `:403`? No.** No replayed case of the nine sweeps makes the `:403` check fail, and neither does a
unit test. On the JVM side, the model's no-`-ea` probe run has 38 `checkSpaceBelow` calls, all with a space `>= 0`, and
the origin series below (256 models under the `-ea` switch) has no throw at `:403`.

Notes on the evidence:

- In pass A the summaries of the four sweep tests without a `*_SWEEP_REPORT` variable (phase, order, placement,
  routing) and of label-sizing were not captured: vitest prints a passing test's console output only with
  `--silent=false`, which pass B used. Pass A's `0` for those five is "the test passed" (its only assertion is an empty
  mismatch list). The replay counts are pass B's, from the same script and variables. Loops, labels, compound and
  pipeline wrote reports in both passes.
- The sweep caches under `test/corpus/.*-sweep/` were recorded 2026-11-24 10:41-10:53, before the oracle rebuild of
  2026-11-25 that added patch 0004 (a SPOrE patch). The replay tests read `results.jsonl` and do not check the stamp.
  The pin and the layered sources are the same, and the two hits were confirmed on the current build. Not rebuilt
  (T2 step 1; #139 tracks the cache key).

### Reach of the origin (beyond the brief: how far the NaN itself goes)

The pass A hit set is small because a failing `:395` needs a NaN neighbour of a block that post-processing moves. The
origin fires more often. Every hierarchical ptolemy model of the loops sweep with `postCompaction.strategy=EDGE_LENGTH`
(256 cases, half of the 512 post-compaction cases of that family; the constraint calculation does not depend on the
strategy) was run on the shadow probe under the `-ea` switch:

| Outcome on the JVM | Models |
| ---- | ---- |
| `minSpacing` finite everywhere, no NaN, no throw | 226 |
| `minSpacing=Infinity` in at least one component; the layout completes with NaN coordinates (3 to 93 NaN values in the canonical dump) | 19 |
| `minSpacing=Infinity`; then `IllegalStateException: Invalid hitboxes for scanline constraint calculation.` (`ScanlineConstraintCalculator.java:177`) | 10 |
| `minSpacing=Infinity`; then `AssertionError` at `ThresholdStrategy.java:395` | 1 (this model) |

The 30 models (ids under `realworld/ptolemy/hierarchical/`, without `.json`):

- NaN coordinates, with the number of NaN values in the dump: `ddf_randomwalk_RandomWalk` (42),
  `de_clockdrift_ClockDrift` (37), `de_clockdrift_SetClockDriftViaParameterOrPortParameter` (42), `de_switch_Switch`
  (47), `hoc_case_Case` (12), `modal_case_Case` (12), `pn_blindcommunication_BlindCommunication` (50),
  `psdf_blindcommunication_BlindCommunication` (50), `psdf_speech_Speech` (38),
  `ptides_actuatorpattern_ActuatorPattern2` (15), `ptides_cosimulation_CoSimulation` (11),
  `ptolemy_execdemos_demos_GuardedCount` (14), `sdf_case_Case` (12), `sdf_speech_Speech` (38),
  `sr_guardedcount_GuardedCount` (14), `sr_guardedcount_GuardedCountTimed` (20), `wireless_network_SimpleModel` (73),
  `wireless_smallworld_SmallWorldRouter` (3), `xslt_momlfiletransformation_XMLFileTransformer3` (93).
- `IllegalStateException`: `algebraic_heateropentank_HeaterOpenTank`, `ca_conway_Conway`,
  `continuous_starmac_Starmac`, `de_clockdrift_ClockDrifts`, `de_linefault_LineFault`,
  `de_trilateration_Trilateration`, `ptides_actuatorpattern_ActuatorPatternComplex1`, `ptides_tte_TTE`,
  `sdf_opencvreader_OpenCVReader`, `tdl_activerearsteeringde_ActiveRearSteeringDE`.
- `AssertionError` at `:395`: `tdl_activerearsteeringct_ActiveRearSteeringCT`.

No model has a NaN or one of these throws without the infinite `minSpacing`. The ten `IllegalStateException` models are
the 20 hierarchical-ptolemy rows the loops sweep already records as `throws` at that frame (ten models, two
strategies). On one of them (`continuous_starmac_Starmac`) the probe shows the order of events: the NaN hitbox in the
child `N30`, the NaN port and margin in the parent `N29`, a non-finite compaction graph of `N29`, and the exception in
that graph's node sweep (`EdgeAwareScanlineConstraintCalculation.java:155`). Why a NaN hitbox makes the scanline's
`TreeSet.add` fail was not traced: **hypothesis**, not a finding. The loops sweep's other eight rows at that frame
(four self-loop `.elkt` models) have no infinite `minSpacing` and no NaN; they are another defect (eclipse-elk/elk#542
describes it).

```text
Reach :395: 2 cases (loops); JVM-confirmed 2
Reach :403: 0 cases (none of nine sweeps); JVM-confirmed 0
```

## Minimal repro and fork issue

```text
Fork issue: knowvah/elk#29
```

https://github.com/knowvah/elk/issues/29, label `queue:ready`, branch line `fix/post-compaction-external-port-nan`
(ruling R2; no elk-engine issue and no `needs-ruling` for this defect).

**Shrink.** Stop 6 did not fire: a `.elkt` reproduces. The model's JSON, with the option set as the sweep sets it (on
the root and on every node with children), went through a greedy element shrink on the oracle classpath (a small
harness in `$TMPDIR/p128/shrink/`: one JVM lays out a batch of candidate graphs and prints one verdict each; the
candidates are "remove this node / edge / port / label / property"):

| Step | Elements that can still be removed | JSON bytes |
| ---- | ---- | ---- |
| the model with the option | 2,294 | 103,112 |
| round 1 | 63 | 3,823 |
| round 2 | 27 | 1,786 |
| round 3 (fixpoint: no single removal keeps the assert) | 26 | 1,769 |

The result was written by hand as `.elkt` and shrunk again through `tools/oracle/run.sh` itself under
`JAVA_TOOL_OPTIONS=-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy`: all 13 sizes (12 port sizes and one
node size) go, and the option value goes from `LEFT_RIGHT_CONNECTION_LOCKING` to `LEFT`. The final repro has 5 nodes,
13 ports, 7 edges and the one option (30 lines). It throws `AssertionError` at `ThresholdStrategy.java:395` under the
switch and exits 0 without it (17 NaN values in the output). Hierarchy stays: the defect needs external port dummies.

Removing one element of the final repro (verdict of `run.sh` under the switch):

| Removed | Verdict |
| ---- | ---- |
| node `N78`; port `N78.P170`; node `N79`; port `N79.P178`; edge `N79.P178 -> P170`; the option | clean layout, no NaN |
| ports `N78.P169`, `N78.P171`, `N78.P173` | NaN in the output, no assert |
| node `N169`; its ports `P379`, `P380`, `P381` | NaN in the output, no assert |
| node `N174`; its ports `P402`, `P404`, `P405`, `P406`; node `N176`; port `N176.P412`; edge `P402 -> N176.P412` | NaN in the output, no assert |
| the five root edges | NaN in the output, no assert |

So six elements make the NaN, and the other twenty carry it to a BK block that post-processing moves.

**The NaN alone** (no `-ea`): `N78` with the option, ports `P170` and `P173`, child `N79` with port `P178`, and the edge
`N79.P178 -> P170` (9 lines). `run.sh` exits 0 with `P173.y`, `N78.y` and the root's height NaN. Removing any of its
seven elements gives a clean layout: the node needs one port with an inside edge (otherwise no external port dummies
are made) and one port without.

**Variants of the small repro on the oracle:** the strategies `LEFT`, `RIGHT`, `LEFT_RIGHT_CONSTRAINT_LOCKING`,
`LEFT_RIGHT_CONNECTION_LOCKING` and `EDGE_LENGTH` all give the three NaN values; `NONE` gives none;
`compaction.postCompaction.constraints: QUADRATIC` gives none; `elk.edgeRouting: SPLINES` throws
`IllegalStateException: Invalid hitboxes for scanline constraint calculation.`; `POLYLINE` gives none.

**The port (cross-check, T3 step 3, no file changed):** the JSON forms of both repros through `layout()` of
`src/index.ts` (a `tsx` script under `$TMPDIR`). The port computes the same NaN values (`P169.y`, `P171.y`, `P173.y`,
the `y` of the three nodes, the root's height), and then `layout()` itself rejects with
`SyntaxError: Unexpected token 'N' … is not valid JSON`: `src/layout.ts:92` runs `JSON.parse` on the exporter's text,
which holds a bare `NaN` as the Java exporter's does. That is a port-local finding outside #128, filed as a `follow-up`
(T4).

**Searched first** (stop 7 did not fire): `gh issue list --state all --search` on eclipse-elk/elk and knowvah/elk for
`ThresholdStrategy`, `checkSpaceAbove`, `availableSpace`, `EdgeAwareScanlineConstraintCalculation`,
`HorizontalGraphCompactor`, `minSpacing`, "Invalid hitboxes", "postCompaction NaN", "compaction NaN", "external port
NaN", "NaN hierarchical port", "post compaction external port", "Infinity compaction". The only near match is
eclipse-elk/elk#542 (open; the same exception message from orthogonal self loops in a flat graph, another cause).
