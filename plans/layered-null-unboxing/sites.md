<!-- SPDX-License-Identifier: EPL-2.0 -->

# Sites and the JVM's messages (layered-null-unboxing)

Recorded at planning by the [probes](probes/README.md). The exception is a `NullPointerException` (a `TypeError` in the port,
D10 of elkgraph-model). Each message is `Cannot invoke "<method>" because <source> is null` unless the table quotes one.

Sources: **LG** = `the return value of "org.eclipse.elk.alg.layered.graph.LGraph.getProperty(org.eclipse.elk.graph.properties.IProperty)"`;
**LN** = the same with `…graph.LNode`; **PH** = the same with `org.eclipse.elk.graph.properties.IPropertyHolder`; **EN** = the same
with `org.eclipse.elk.graph.ElkNode` (`ELK_NODE_PROPERTY`). Methods: **int** = `java.lang.Integer.intValue()`, **dbl** =
`java.lang.Double.doubleValue()`, **bool** = `java.lang.Boolean.booleanValue()`.

## T1: #189

| Row | Java | TS | Message | How the null gets there |
| --- | ---- | -- | ------- | ----------------------- |
| B22 | `p3order/MedianHeuristic.java:158` | `MedianHeuristic.ts:102` | dbl, LN | layout run: `median.elkt` |
| B8 | `p3order/ModelOrderBarycenterHeuristic.java:85`, `:86` | `:105`, `:111` | int, LG | direct call; graph without `MAX_MODEL_ORDER_NODES` |
| B9 | `intermediate/preserveorder/ModelOrderNodeComparator.java:268`, `:269` | `:125`, `:131` | int, LG | direct call, as B8 |

## T2: direct call only

| Row | Java | TS | Message | State |
| --- | ---- | -- | ------- | ----- |
| B2 | `p1cycles/GreedyModelOrderCycleBreaker.java:37` | `:22-25` | int, LG | two-node cycle, no `MAX_MODEL_ORDER_NODES` |
| B3 | `…:38` | `:26` | int, LG | `MAX` = 2, no `CB_NUM_MODEL_ORDER_GROUPS` |
| B4 | `p1cycles/SCCModelOrderCycleBreaker.java:97` | `:76-79` | int, LG | as B2 (`SCCNodeTypeCycleBreaker`; also with no cycle) |
| B5 | `…:110` | `:92` | int, LG | as B3; read once per loop pass, so only with a cycle |
| B6 | `p1cycles/BFSNodeOrderCycleBreaker.java:199` | `:225` | int, LG | group order `ENFORCED`, no `MAX`; with `MAX` = 2 no throw |
| B7 | `p1cycles/DFSNodeOrderCycleBreaker.java:174` | `:225` | int, LG | as B6 |
| B10 | `intermediate/preserveorder/ModelOrderPortComparator.java:245`, `:247` | `ModelOrderPortComparatorOutgoing.ts:89`, `:95` | int, LG | `PREFER_NODES`, two long-edge targets; with `MAX` = 2 the answer is -1 |
| B28 | `p4nodes/bk/BKNodePlacer.java:161` | `:109` | bool, LG | no `NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES` |
| B29 | `p4nodes/NetworkSimplexPlacer.java:237`, `:287` | `:99`, `:114` | bool, LG | as B28 (throws at `:237`) |

## T3: a null-valued option (`.elkt` `key: null`)

| Row | Java | TS | Message | Graph |
| --- | ---- | -- | ------- | ----- |
| B47 | `graph/transform/ElkGraphImporter.java:131` | `ElkGraphImporter.ts:83` | dbl, LG | `base-root` |
| B47 | `…:351` | `ElkGraphImporterHierarchical.ts:77` | dbl, LG | `base-nested` |
| B43 | `graph/LGraphUtil.java:928` (NORTH, EAST), `:933` (SOUTH, WEST) | `LGraphUtilExternalPorts.ts` `indexInformation` | `java.lang.Integer.doubleValue()`, PH | `portidx-*`, `portidxh-SOUTH` |
| B45 | `intermediate/PartitionPreprocessor.java:99`, null receiver | `PartitionPreprocessor.ts:65` | `java.lang.Integer.compareTo(java.lang.Integer)`, `"sourcePartition"` | `part99src` |
| B45 | `…:99`, null argument | `:65` | `Cannot read field "value" because "anotherInteger" is null` | `part99tgt` |
| B44 | `…:107` | `:72` | int, LN | `part107` |
| B44 | `…:110` | `:75` | int, LN | `part110` |
| new | `intermediate/PartitionMidprocessor.java:79-81` (`.sorted()`) | `PartitionMidprocessor.ts:58` | `Cannot read field "value" because "anotherInteger" is null` ([D4](decisions.md#d4)) | `partmid`, `mid-1-null`, `mid-2-1-null`, `mid-null-0` |
| B38 | `InteractiveLayeredGraphVisitor.java:698` | `InteractiveLayeredGraphVisitorPositions.ts:200` | int, EN | direct `visit`; texts below |
| B39 | `…:848-849` | `:263` | int, EN | direct `visit` |

Controls, no throw on either side: `partmid1` (54 x 104), `portidx-plain` (58 x 54), `mid-1-2` (104 x 54).

Texts of B38 and B39 (JVM rows in `plans/forster-null-barycenter/decision-journal.md`, T2):

```
node a { crossingMinimization.positionChoiceConstraint: null crossingMinimization.inLayerPredOf: "b" } node b
node a { crossingMinimization.positionChoiceConstraint: null } node b { crossingMinimization.positionChoiceConstraint: 1 }
```

**C1** (`options/Spacings.java:216-219`) needs no change. All 18 horizontal and 32 vertical cells name a property with a non-null default, and
`getProperty` answers the default for a null value, so `s1` and `s2` are never null. T3 pins that with a test.

## T4: cut lists and class shifts

`WRAPPING_CUTTING_CUTS` has no text parser, so a null element needs the API. A chain of 8 layers, strategy `MANUAL`:

| Java | Reached with | Message |
| ---- | ------------ | ------- |
| `intermediate/wrapping/SingleEdgeGraphWrapper.java:132` | `GREEDY`, `[null]` and `[2, null]` | int, `the return value of "java.util.Iterator.next()"` |
| `…:187` | `LOOK_BACK`, `[null]` | int, `the return value of "java.util.List.get(int)"` |
| `…:206` | `LOOK_BACK`, `[2, null]` | as `:187` |
| `…:234`, `:243` | `NO`, `[null]`; `NO`, `[2, null]` | int, `Iterator.next()` as `:132` |
| `intermediate/wrapping/BreakingPointInserter.java:131`, `:234` | `NO`, `[null]`; `NO`, `[2, null]`; improve cuts off | int, `Iterator.next()` |
| `…:256` | improve cuts on, any validify strategy | int, `"cutIdx"` |
| `intermediate/wrapping/GraphStats.java:311` (added by the review, `probes/Forbidden.java`) | `WRAPPING_VALIDIFY_FORBIDDEN_INDICES` = `[null]`, `[2, null]` | int, `Iterator.next()` |

`p4nodes/bk/BKCompactor.java:142` (TS `BKCompactor.ts:158`): dbl, `"bal.shift[bal.sink[v.id].id]"`. State, from `probes/Bk.java`:
layers of 2, 3 and 2 nodes of height 10, `root` = `3 5 5 3 4 5 6`, `align` = `3 5 1 0 4 2 6`, inner shifts 0, block sizes 10,
`UP`, `LEFT`. After the throw `y` = `null null null -30 0 -30 0` and `shift` = `-∞ -∞ -∞ -∞ null -∞ null`.
