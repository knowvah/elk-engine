<!-- SPDX-License-Identifier: EPL-2.0 -->

# Measurement: every case of #147 at the current pin

Oracle `8bca22f4` with patches 0001-0004 (`oracle-build.json`, checked), JDK 21.0.1, macOS arm64, 2026-12-13. Harness:
the functions of `tools/oracle/loops-sweep.sh` with a directory of other classes ahead of the oracle jars ([D4](decisions.md#d4)),
in `$TMPDIR/oracle-nan` (not committed).

Overlays: **#29** = `EdgeAwareScanlineConstraintCalculation` of the fork branch `fix/post-compaction-external-port-nan`
(eclipse-elk/elk#1271); **#1253** = the three library classes of eclipse-elk/elk#1253; **#1245** = the four wrapping classes of
`dd144ab9` (merged upstream).

## Throws of the loops sweep (3,073 cases)

| Site                                       | none | #29 | #1253 | #1245 | Mechanism                                                                                    |
| ------------------------------------------ | ---- | --- | ----- | ----- | -------------------------------------------------------------------------------------------- |
| `ScanlineConstraintCalculator.java:177`    | 28   | 8   | 28    | 28    | 20 [M1](mechanisms/M1-external-port-spacing.md), 8 [M3](mechanisms/M3-self-loop-segments.md) |
| `LongEdgeJoiner.java:125`                  | 23   | 23  | 23    | 31    | [M6](mechanisms/M6-single-edge-last-cut.md)                                                  |
| `MapPropertyHolder.java:67`                | 13   | 13  | 13    | 13    | [M8](mechanisms/M8-breaking-point-spacing.md)                                                |
| `LayerSweepTypeDecider.java:226`           | 9    | 9   | 9     | 9     | [M7](mechanisms/M7-multi-edge-empty-layer.md)                                                |
| `BreakingPointRemover.java:116`            | 2    | 2   | 2     | 0     | [M5](mechanisms/M5-label-cuts.md)                                                            |
| `FinalSplineBendpointsCalculator.java:617` | 1    | 1   | 1     | 1     | [M9](mechanisms/M9-spline-breaking-point.md)                                                 |
| Total                                      | 76   | 56  | 76    | 82    |                                                                                              |

The unpatched sweep gives the same 76 throws as #56 measured, so no case has gone away at the pin.

## `NaN` rows

#147 and #56 name 23 rows. That list held only the rows whose hash differed between JVM and port by the sign bit of a `NaN`. A
scan of the output of all 2,737 whole-model cases for a non-finite number finds **49 rows**, the 23 among them:

| Rows                                                                       | none  | #29  | #1253 | both | Mechanism                                    |
| -------------------------------------------------------------------------- | ----- | ---- | ----- | ---- | -------------------------------------------- |
| `213_componentsCompaction`, 5 directions                                   | 73-74 | same | 0     | 0    | [M2](mechanisms/M2-components-compaction.md) |
| 22 models with `EDGE_LENGTH` and with `LEFT_RIGHT_CONNECTION_LOCKING` (44) | 3-88  | 0    | same  | 0    | [M1](mechanisms/M1-external-port-spacing.md) |

Non-finite values per model of the 44 (the two strategies give the same count): `ddf_randomwalk_RandomWalk` 42,
`de_clockdrift_ClockDrift` 36, `de_clockdrift_SetClockDriftViaParameterOrPortParameter` 41, `de_switch_Switch` 47,
`hoc_case_Case` 12, `modal_case_Case` 12, `pn_blindcommunication_BlindCommunication` 47,
`psdf_blindcommunication_BlindCommunication` 47, `psdf_speech_Speech` 38, `ptides_actuatorpattern_ActuatorPattern2` 15,
`ptides_cosimulation_CoSimulation` 11, `ptolemy_execdemos_demos_GuardedCount` 14, `sdf_case_Case` 12, `sdf_speech_Speech` 38,
`sr_guardedcount_GuardedCount` 14, `sr_guardedcount_GuardedCountTimed` 20, `tdl_activerearsteeringct_ActiveRearSteeringCT` 72,
`wireless_network_SimpleModel` 73, `wireless_smallworld_SmallWorldRouter` 3,
`xslt_momlfiletransformation_XMLFileTransformer3` 88 (all `realworld/ptolemy/hierarchical`),
`tests/layered/self_loops/inside_outside` 13, `tickets/layered/416_longSelfLoops` 18.

### The `level` cases

The sweep's 336 `level` cases lay out one nested graph alone. The first version of this file left them out; the review of the mission
scanned them (`loops-sweep.sh --force` into a scratch directory, with `LOOPS_SWEEP_ONLY` and `LOOPS_SWEEP_DUMP_DIR`; the five
`213_componentsCompaction` rows, run along as a control, gave their 73 to 74 values). **45 rows** (15 nested graphs, three routings each)
have a `NaN`. It is another defect, and a known one:

- **Where.** All 135 values are the y of a port of the laid-out node itself.
- **Mechanism.** knowvah/elk#44: `ElkUtil.resizeNode` scales the port positions by `newSize / oldSize`. A `level` case starts with a node
  of 0×0, so a port at 0 gets `0 * Infinity`.
- **Traced.** All 336 cases enter `resizeNode` with the old size (0, 0), and no port is non-finite before it. With the ratio set to 1
  for an old size of 0 (an experiment), no case has a `NaN`, and the 135 values are the only difference in the 336 outputs.
- **Not wrapping or compaction.** No mechanism above is part of it. The whole-model cases have none of it: their 49 rows are M1 and M2.

## Recorder rows

`LayeredLoopsVectors`, run in scratch (its output without an overlay is byte-identical to the committed
`test/golden/refs/java/layered-loops.json`), drops 51 rows whose oracle run throws:

| Site                                                                                 | none | #29 | #1253 | #1245 | Mechanism                                                                 |
| ------------------------------------------------------------------------------------ | ---- | --- | ----- | ----- | ------------------------------------------------------------------------- |
| `ScanlineConstraintCalculator.java:177`, self-loop models                            | 20   | 20  | 20    | 20    | [M3](mechanisms/M3-self-loop-segments.md)                                 |
| the same, `hports1` with `SPLINES`                                                   | 5    | 5   | 5     | 5     | knowvah/elk#38 ([M10](mechanisms/M10-enlarged-hitboxes.md#fork-issue-38)) |
| `NetworkSimplexCompaction.java:250`                                                  | 7    | 7   | 7     | 7     | [M4](mechanisms/M4-comment-boxes.md)                                      |
| `LongEdgeJoiner.java:125`, `chain12` with validify `NO`                              | 3    | 3   | 3     | 1     | [M6](mechanisms/M6-single-edge-last-cut.md#the-chain12-rows), by design   |
| `LabelDummySwitcher.java:705` (2) and `:723` (1)                                     | 3    | 3   | 3     | 3     | [M5](mechanisms/M5-label-cuts.md#the-recorder-rows), by design            |
| `BetweenLayerEdgeTwoNodeCrossingsCounter.java:283` (6), `SplineSegment.java:247` (7) | 13   | 13  | 13    | 13    | outside #147 (mission 7e knows them)                                      |

## Found on the way

A run of 6,000 small random graphs with `MULTI_EDGE` (and variants of it) to see which node types meet, gave four defects
#147 does not name: [M10](mechanisms/M10-enlarged-hitboxes.md), [M11](mechanisms/M11-spline-route-missing.md),
[M12](mechanisms/M12-wrapped-spline-constraints.md), and the `EXTERNAL_PORT` half of [M8](mechanisms/M8-breaking-point-spacing.md).
Of 1,500 of these graphs with splines and `postCompaction: LEFT`, 429 lay out, 219 end in M9, 224 in M11, 135 in M12 and 44 in
M7; with wrapping off none of the four appears. The other 449 throw at sites that are not new: 398 at
`BetweenLayerEdgeTwoNodeCrossingsCounter.java:283`, 36 at `MapPropertyHolder.java:67` (M8), 15 at `SplineSegment.java:247`.

## The port

Every repro in `mechanisms/` was run through the port with `layoutToJson` of `tools/corpus/ts-layout-pipeline.ts`. Where the oracle
throws, the port throws on the same path; where the oracle gives `NaN`, the port's output equals the oracle's (same `NaN`
positions, the rest within 1e-6). No port difference was found.

"The same path" in detail (the port's frames, read again in the review): the same method for `ScanlineConstraintCalculator:177`,
`NetworkSimplexCompaction:250`, `LayerSweepTypeDecider:226` and `FinalSplineBendpointsCalculator:617`; a helper split out of the method for
`LongEdgeJoiner:125` (`joinEdge`, one statement later), `BreakingPointRemover:116` (`joinSplineRoutes`), `LabelDummySwitcher:705,723`
(`firstOf`) and `LGraphToCGraphTransformer:267,287` (`ignoreSpacingAgainst`); for `MapPropertyHolder:67` the hash lookup inside
`getProperty`, before the line that throws in Java. A Java null or index exception is a `TypeError` in the port.
