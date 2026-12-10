<!-- SPDX-License-Identifier: EPL-2.0 -->

# Null unboxing in `alg.layered`: audit (forster-null-barycenter, T2, D4)

The construct: the Java unboxes an `Integer`, `Double` or `Boolean` that can be null (auto-unboxing, or an explicit
`intValue()`/`doubleValue()`/`floatValue()`). The JVM throws a `NullPointerException` there. The port coerces the null (0
in arithmetic and comparisons, `false` in a condition) and goes on, unless the read goes through `src/java/lang/Unbox.ts`.

Java paths are relative to `plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/` at the pin `8bca22f4`,
TS paths to `src/alg/layered/`.

## Searches (D4) and raw counts

| # | Search | Hits |
| - | ------ | ---- |
| 1 | `number`/`boolean` properties whose default is null, found at runtime (`getDefault()` of every `IProperty<number\|boolean>` of `LayeredOptions`, `InternalProperties`, `CoreOptions`), then every read in `src/alg/layered` | `LayeredOptions` 8 of 89, `InternalProperties` 6 of 25, `CoreOptions` 10 of 57 (no `CoreOptions.<null-default>` read in `src/alg/layered`); 14 properties, 96 non-test TS lines |
| 2 | `grep -rnE "\b(Double\|Integer\|Boolean\|Float\|Long)\s+\w+\s*(;\|=)"` over the Java bundle | 33 lines in 17 files |
| 3 | `ast-grep run -l ts -p '$A.getProperty($P)!' src/alg/layered` (non-test) | 18 |

Not searched (outside D4's three sources): `Map.get`/`List.get` results unboxed into a primitive, and method results typed
as a box (apart from `ConstraintGroup.getBarycenter()`, T1). One such site turned up while reading: `BKCompactor.java:379`
stores a `Double` `classShift` into `Double[] shift`, and `:142` unboxes it (`bal.shift[…]!` at `p4nodes/bk/BKCompactor.ts:158`);
a class node that is never polled keeps null. Not proven reachable.

## Classes

- `shimmed`: the port throws a `TypeError` through `Unbox.ts`, with HotSpot's message.
- `shimmed (inline)`: the port throws a `TypeError` with a port-local message (`'Cannot unbox …'`), written before `Unbox.ts`
  was the rule. The condition is Java's, the message is not. A test pins each message, so they stay (AD-13).
- `non-null`: the value is non-null on every path to the unboxing. The evidence cites the default, the null test or the
  assignment that dominates the read.
- `non-null (key)`: as `non-null`, but the only guard is `hasProperty`. See the caveat below.
- `no-unboxing`: the Java does not unbox there (box to box, a reference `==` of two boxes, a null-tested boxed local, a
  generic parameter).
- `diverges`: the Java throws an NPE where the port goes on. The row says how the null gets there.
- `blocked`: `diverges`, and an existing test passes only while the port goes on (AD-13, stop 1). Not fixed here.

### Caveat: `hasProperty` does not prove a non-null value

`hasProperty` is `containsKey` (`EMapPropertyHolderImpl.java:139-141`, `MapPropertyHolder.java:77-79`), and `getProperty`
answers the default for a key whose value is null. An `.elkt` `key: null` (and an unparseable value, a `LayoutOptionProxy`
that resolves to null) leaves such a key on the ElkGraph element, and `MapPropertyHolder.copyProperties` (`:82-97`) copies
the map, null values included, to the `LGraph` element. The port keeps the same state
(`src/graph/impl/EMapPropertyHolderImpl.ts`). ELK JSON cannot create it (`JsonImporter.xtend:462-470` skips a null parse).

So a row whose only guard is `hasProperty` is `non-null (key)`: proven for every holder that has no null-valued key, and
open otherwise. Three oracle runs confirm the path (`tools/oracle/run.sh`, journal T2 `evidence`):

- `layered.spacing.baseValue: null` on the root: the oracle throws the `Double.doubleValue()` NPE of
  `graph/transform/ElkGraphImporter.java:131`; the port lays the graph out.
- `partitioning.activate: true` with `partitioning.partition: null` on a node: the oracle throws
  `Cannot invoke "java.lang.Integer.compareTo(java.lang.Integer)" because "sourcePartition" is null`
  (`intermediate/PartitionPreprocessor.java:99`, a null receiver, not an unboxing); the port lays the graph out.
- The eight `InteractiveLayeredGraphVisitor` rows below (a direct `visit`, since no layout run applies the visitor).

Only properties a graph text can name are open this way: `PORT_INDEX`, `PARTITIONING_PARTITION`, `SPACING_BASE_VALUE`,
the two choice constraints, and the two `CB_PREFERRED_*_ID`s. `MODEL_ORDER`, `WEIGHT` and the other `InternalProperties` have
no registered id, and `setProperty(p, null)` on an `LGraph` element removes the key (`MapPropertyHolder.java:39-40`).

## A. The barycenter `Double` (T1)

| # | Java | Expression | TS | Source | Class | Evidence |
| - | ---- | ---------- | -- | ------ | ----- | -------- |
| A1 | `p3order/ForsterConstraintResolver.java:240` | `lastValue = group.getBarycenter()` | `p3order/ForsterConstraintResolver.ts` `findSources` | field `BarycenterState.barycenter` | `shimmed` (T1) | `unboxDouble`, JVM probe (journal T1) |
| A2 | `…:260` | `predecessor.getBarycenter().floatValue() == group.getBarycenter().floatValue()` | `findViolatedPredecessor` | field | `shimmed` (T1, D2 amendment) | `unbox(…, 'java.lang.Double.floatValue()', …)`, JVM probe: a group outside the sorted list is not unboxed at `:240` |
| A3 | `…:265` | `predecessor.getBarycenter() > group.getBarycenter()` | `findViolatedPredecessor` | field | `non-null` | the `else` of `:260`, same two groups (journal T1) |
| A4 | `…:309-310` | the two `assert`s of `handleViolatedConstraint` | `handleViolatedConstraint` | field | `non-null` | the pair passed `:260`; the constructor (`:447-455`) writes a non-null value to all three |
| A5 | `…:323` | `nodeGroup.getBarycenter() > newNodeGroup.getBarycenter()` | `replaceNodeGroups` | field | `non-null` | `:240` walked the same list in the call that returned the pair |
| A6 | `…:449-454`, `:472` (`toString`) | guarded reads | `ForsterConstraintResolverConstraintGroup.ts:95-100`, `:239-240` | field | `non-null` | `!= null` tests in the same expression |
| A7 | `p3order/BarycenterHeuristic.java:116` | `summedWeight = stateOf(node).barycenter` | `p3order/BarycenterHeuristic.ts:142` | field | `non-null` | assigned from `nextDouble()` at `:115` |
| A8 | `…:137-159` | `Double value`, `Double x`, `lastValue = value` | `…:170-187` | local | `non-null` | `value == null` arm assigns before `lastValue = value`; `x != null` test |
| A9 | `…:166-167` | `Math.max(maxBary, stateOf(node).barycenter)` | `…:201-202` | field | `non-null` | `!= null` at `:166` |
| A10 | `…:325-329`, `ModelOrderBarycenterHeuristic.java:182-193` | `s1.barycenter.compareTo(s2.barycenter)` | `…:407-411`, `ModelOrderBarycenterHeuristic.ts:211-222` | field | `non-null` | both `!= null` tests |

## B. Reads of null-default properties

### `InternalProperties.MAX_MODEL_ORDER_NODES`, `CB_NUM_MODEL_ORDER_GROUPS` (`Integer`)

The importer sets both on the top-level graph (`ElkGraphImporter.java:254-256`, `:385-387`). A nested graph under
`INCLUDE_CHILDREN` has neither, and `ensureNoModelOrderStrategies` (`:525-566`) refuses the strategies that read them
(elk#1241). The crossing-counter path builds its comparator with the graph being swept, and only when that graph's
`CONSIDER_MODEL_ORDER_STRATEGY` is not `NONE` (`LayerSweepCrossingMinimizer.java:432-436`), which the guard refuses for a
nested graph. Two nested graphs with `crossingCounterNodeInfluence` (`nested-cc*.elkt`) throw on neither the oracle nor the
port. So the null reaches these rows only when the processor is called on an `LGraph` that lacks the property.

| # | Java | Expression | TS | Class | Evidence |
| - | ---- | ---------- | -- | ----- | -------- |
| B1 | `p1cycles/ModelOrderCycleBreaker.java:70`, `:71` | `Math.max(size, getProperty(MAX))`, `offset * getProperty(CB_NUM)` | `p1cycles/ModelOrderCycleBreaker.ts:81`, `:85` | `shimmed` | `unboxInteger` (issue #83) |
| B2 | `p1cycles/GreedyModelOrderCycleBreaker.java:37` | `Math.max(size, getProperty(MAX))` | `p1cycles/GreedyModelOrderCycleBreaker.ts:22-25` | `diverges` | no guard; `Math.max(n, null)` is `n` in TS. Direct call only |
| B3 | `…:38` | `offset * getProperty(CB_NUM)` | `…:26` | `diverges` | no guard; `Int32.mul(offset, null)` is 0. Direct call only |
| B4 | `p1cycles/SCCModelOrderCycleBreaker.java:97` | `Math.max(size, getProperty(MAX))` | `p1cycles/SCCModelOrderCycleBreaker.ts:76-79` | `diverges` | as B2 (`SCCNodeTypeCycleBreaker` inherits it) |
| B5 | `…:110` | `offset * getProperty(CB_NUM)` | `…:92` | `diverges` | as B3 |
| B6 | `p1cycles/BFSNodeOrderCycleBreaker.java:199` | `int maxModelOrderGroupSize = graph.getProperty(MAX)` | `p1cycles/BFSNodeOrderCycleBreaker.ts:225` | `diverges` | inside `if (groupModelOrder)`, no guard. Direct call only |
| B7 | `p1cycles/DFSNodeOrderCycleBreaker.java:174` | the same | `p1cycles/DFSNodeOrderCycleBreaker.ts:225` | `diverges` | as B6 |
| B8 | `p3order/ModelOrderBarycenterHeuristic.java:85`, `:86` | `calculateModelOrderOrGroupModelOrder(n1, n2, lgraph, lgraph.getProperty(MAX))` (an `int` parameter), twice | `p3order/ModelOrderBarycenterHeuristic.ts:105`, `:111` | `blocked` | JVM probe: NPE at `:85` on a graph without the property (journal T2). 8 existing tests of `ModelOrderBarycenterHeuristic.test.ts` build that graph and expect an order |
| B9 | `intermediate/preserveorder/ModelOrderNodeComparator.java:268`, `:269` | the same call, twice | `intermediate/preserveorder/ModelOrderNodeComparator.ts:125`, `:131` | `blocked` | JVM probe: NPE at `:268`. 6 existing tests expect an order on such a graph: 5 of `ModelOrderNodeComparator.test.ts` (`by model order`) and 1 of `LayerSweepCrossingMinimizerCounting.test.ts` |
| B10 | `intermediate/preserveorder/ModelOrderPortComparator.java:245`, `:247` | the same call, twice | `intermediate/preserveorder/ModelOrderPortComparatorOutgoing.ts:89`, `:95` | `diverges` | no guard on the graph property. Direct call only; no existing test fails with the wrap |

### `InternalProperties.MODEL_ORDER` (`Integer`)

| # | Java | Expression | TS | Class | Evidence |
| - | ---- | ---------- | -- | ----- | -------- |
| B11 | `p1cycles/GroupModelOrderCalculator.java:66`, `:105` | `modelOrder += node.getProperty(MO)`, `… + node.getProperty(MO)` | `p1cycles/GroupModelOrderCalculator.ts:31`, `:53` | `non-null (key)` | `hasProperty` at `:65`, `:103`; an internal property, so no null-valued key |
| B12 | `p1cycles/BFSNodeOrderCycleBreaker.java:201`, `:203` | `… + target.getProperty(MO)`, `targetModelOrder = …` | `p1cycles/BFSNodeOrderCycleBreaker.ts:231`, `:234` | `non-null (key)` | `else` of `!hasProperty` at `:186`, same node |
| B13 | `p1cycles/DFSNodeOrderCycleBreaker.java:176`, `:178` | the same | `p1cycles/DFSNodeOrderCycleBreaker.ts:231`, `:234` | `non-null` | `else` of `getProperty(MO) == null` at `:161` |
| B14 | `graph/LGraphUtil.java:1157` | `Math.min(order, node.getProperty(MO))` | `graph/LGraphUtilOther.ts:74` | `non-null (key)` | `hasProperty` at `:1156` |
| B15 | `p2layers/DepthFirstModelOrderLayerer.java:107-108`, `p2layers/BreadthFirstModelOrderLayerer.java:82-83` | `Integer.compare(n1.getProperty(MO), n2.getProperty(MO))` | `p2layers/DepthFirstModelOrderLayerer.ts:186-188`, `p2layers/BreadthFirstModelOrderLayerer.ts:84-86` | `non-null (key)` | both `hasProperty` at `:106` / `:81`, else `UnsupportedGraphException` |
| B16 | `intermediate/NodePromotion.java:80`, `:93`, `:412-415`, `:437-440` | `o2.getProperty(MO) - o1.getProperty(MO)` and the `<`/`>` pairs | `intermediate/NodePromotionPrecalculation.ts:20`, `:33`, `intermediate/NodePromotionModelOrder.ts:147-148`, `:193-194` | `non-null (key)` | `hasProperty` at `:78-79`, `:91-92`, `:396-397`, `:411`, `:434` |
| B17 | `intermediate/preserveorder/CMGroupModelOrderCalculator.java:43`, `:48`, `:50` | `offset * id + element.getProperty(MO)`, `return element.getProperty(MO)` | `intermediate/preserveorder/CMGroupModelOrderCalculator.ts:41-51` | `non-null (key)` | `:34` returns -1 without the key; the id property defaults to 0 |
| B18 | `intermediate/SortByInputModelProcessor.java:125` | `Math.min(edge.getProperty(MO), previousOrder)` | `intermediate/SortByInputModelProcessor.ts:129-133` | `shimmed (inline)` | `throw new TypeError('Cannot unbox the model order of an edge without one')` |
| B19 | `intermediate/preserveorder/ModelOrderNodeComparator.java:298` | `return edge.getProperty(MO)` (`int`) | `intermediate/preserveorder/ModelOrderNodeComparatorAssociations.ts:34-38` | `shimmed (inline)` | the same inline `TypeError` |
| B20 | `intermediate/wrapping/BreakingPointInserter.java:206-207`, `:213-214` | `setProperty(MO, originalEdge.getProperty(MO))` | `intermediate/wrapping/BreakingPointInserter.ts:202`, `:208` | `no-unboxing` | generic `T` parameter; a null removes the key |
| B21 | `hasProperty(MO)` only: `GreedyModelOrderCycleBreaker.java:45`, `ModelOrderNodeComparator.java:142-143`, `:233`, `:266`, `ModelOrderPortComparator.java:242-243`, `:275`, `:279`, `:322`, `:364-365`, `ModelOrderBarycenterHeuristic.java:80-81`, `LayerSweepCrossingMinimizer.java:345-346`; `DFSNodeOrderCycleBreaker.java:161` (`== null`) | no read | the matching TS lines | `no-unboxing` | the value is read behind B11 or B17 |

### `InternalProperties.WEIGHT`, `ORIGINAL_DUMMY_NODE_POSITION`, `SPLINE_NS_PORT_Y_COORD` (`Double`)

| # | Java | Expression | TS | Class | Evidence |
| - | ---- | ---------- | -- | ----- | -------- |
| B22 | `p3order/MedianHeuristic.java:158` | `double newWeight = connectedNodes.get(size / 2).getProperty(WEIGHT)` | `p3order/MedianHeuristic.ts:102` | `blocked` | **A layout run reaches it.** `LayerSweepCrossingMinimizer.java:490-495` skips `setFirstLayerOrder` for a nested graph whose start layer begins with an external port dummy, so the reference layer has no `WEIGHT`. `median-hier.elkt` (`MEDIAN_LAYER_SWEEP`, `INCLUDE_CHILDREN`): the oracle throws the `Double.doubleValue()` NPE at `:158`, the port lays the graph out (journal T2). 2 existing tests of `LayerSweepCrossingMinimizerSweep.test.ts` (hand-built nested graph, `CrossMinType.MEDIAN`) pass only while the port goes on |
| B23 | `p3order/MedianHeuristic.java:195-198` | `Double w1`, `w2`; `w1.compareTo(w2)` | `p3order/MedianHeuristic.ts:164-167` | `non-null` | `w1 != null && w2 != null` at `:197` |
| B24 | `p4nodes/InteractiveNodePlacer.java:106-116` | `Double originalYCoordinate`; `position.y = originalYCoordinate` | `p4nodes/InteractiveNodePlacer.ts:117-126` | `non-null` | `else` of `== null` at `:109` |
| B25 | `p5edges/splines/SplineSegment.java:247` | `return p.getProperty(SPLINE_NS_PORT_Y_COORD)` (`double`) | `p5edges/splines/SplineSegment.ts:292-296` | `shimmed (inline)` | `throw new TypeError('Cannot unbox the spline north/south y coordinate of a port without one')` |
| B26 | `intermediate/FinalSplineBendpointsCalculator.java:488`, `:524` | `double y = port.getProperty(SPLINE_NS_PORT_Y_COORD)` | `intermediate/FinalSplineBendpointsCalculatorBezier.ts:43-49` | `shimmed (inline)` | the same inline `TypeError` |

### `LayeredOptions.NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES` (`Boolean`)

`GraphConfigurator.java:124-128` sets the property on every graph before a phase runs, so the null reaches B28-B29 only on
a direct call.

| # | Java | Expression | TS | Class | Evidence |
| - | ---- | ---------- | -- | ----- | -------- |
| B27 | `GraphConfigurator.java:124-125` | `Boolean favorStraightness`; `== null` | `GraphConfigurator.ts:129-130` | `no-unboxing` | boxed local, null test |
| B28 | `p4nodes/bk/BKNodePlacer.java:161` | `boolean favorStraightEdges = getProperty(…)` | `p4nodes/bk/BKNodePlacer.ts:109` | `diverges` | no guard; `!null` is `true` in TS. Direct call only |
| B29 | `p4nodes/NetworkSimplexPlacer.java:237`, `:287` | `if (getProperty(…))` | `p4nodes/NetworkSimplexPlacer.ts:99`, `:114` | `diverges` | no guard; `if (null)` is false in TS. Direct call only |

### `LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT`, `CROSSING_MINIMIZATION_POSITION_CHOICE_CONSTRAINT` (`Integer`)

`InteractiveLayeredGraphVisitor.java`; TS `InteractiveLayeredGraphVisitorLayers.ts` (L) and
`InteractiveLayeredGraphVisitorPositions.ts` (P). Every guard is `hasProperty`, so a null-valued key (`.elkt`
`layering.layerChoiceConstraint: null`) reaches the read. JVM probe: parse the text, `new InteractiveLayeredGraphVisitor().visit(root)`
(journal T2). No layout run applies the visitor.

| # | Java | Expression | TS | Class | Evidence |
| - | ---- | ---------- | -- | ----- | -------- |
| B30 | `:225` | `int val = node.getProperty(LCC)` | L `updateListsForTarget` | `shimmed` (T2 fix 1) | was `diverges`; probe: NPE at `:225` |
| B31 | `:322-323` | `a.getProperty(LCC) - b.getProperty(LCC)` | L `assignLayersToNodesWithProperty` | `shimmed` (T2 fix 2) | was `diverges`; probe: NPE at `lambda$0:323` |
| B32 | `:334` | `node.getProperty(LCC) - diff` | L `assignLayersToNodesWithProperty` | `shimmed` (T2 fix 3) | was `diverges`; probe: NPE at `:334` |
| B33 | `:271-274`, `:291-297` | `int succVal = n.hasProperty(layProp) ? n.getProperty(layProp) : n.getProperty(LAYER_ID)` | L, the read through `layerChoiceOf` at `:144` | `non-null` | every node with the key is unboxed at `:334` before `:185` runs; `LAYER_ID` defaults to -1 |
| B34 | `:575` | `int posCosTarget = target.getProperty(PCC)` | P `translateNodesWithBothRC` | `shimmed` (T2 fix 4) | was `diverges` (the port threw `IndexOutOfBoundsException` later); probe: NPE at `:575` |
| B35 | `:622` | `int val = targets[t].getProperty(PCC)` | P `addNodeNextToTarget` | `shimmed` (T2 fix 5) | was `diverges`; probe: NPE at `:622` |
| B36 | `:642` | `int pos = node.getProperty(PCC)` | P `addNodesWithPC` (the loop) | `shimmed` (T2 fix 6) | was `diverges`; probe: NPE at `:642` |
| B37 | `:636-637` | `a.getProperty(PCC) - b.getProperty(PCC)` | P `addNodesWithPC` (the sort) | `non-null` | members were unboxed by `:848-849` or `:622`, or set from an `int` at `:626` |
| B38 | `:698` | `int val = node.getProperty(PCC)` | P `collectTargets` | `diverges` | probe: NPE at `:698` (`positionChoiceConstraint: null` with `inLayerPredOf`). Over D4's cap |
| B39 | `:848-849` | `a.getProperty(PCC) - b.getProperty(PCC)` | P `sortNodesInLayer` | `diverges` | probe: NPE at `lambda$4:849` (two position choices, one null). Over D4's cap |
| B40 | `:278`, `:433`, `:442`, `:563-564` | reads of `LAYER_ID`, `POSITION_ID` | L `:197`, `:367`, `:375`, P `:407` | `non-null` | both default to -1 (`LayeredMetaDataProvider.java:271`, `:500`) |

### `PORT_INDEX`, `PARTITIONING_PARTITION`, `SPACING_BASE_VALUE`, `CB_PREFERRED_*_ID`, `RANDOM_SEED`, `SEPARATE_CONNECTED_COMPONENTS`

| # | Java | Expression | TS | Class | Evidence |
| - | ---- | ---------- | -- | ----- | -------- |
| B41 | `graph/LGraphAdapters.java:648-652`, `intermediate/PortListSorter.java:229-233` | `Integer index1`, `index2`; `index1 - index2` | `graph/LGraphAdaptersPortComparator.ts:25-28`, `intermediate/PortListSorter.ts:216-219` | `non-null` | `index1 != null && index2 != null` |
| B42 | `intermediate/GraphTransformer.java:861-863` | `Integer index`; `-index` | `intermediate/GraphTransformerSupport.ts:14-17` | `non-null` | `if (index != null)` |
| B43 | `graph/LGraphUtil.java:928`, `:933` | `getProperty(PORT_INDEX).doubleValue()` | `graph/LGraphUtilExternalPorts.ts:269` | `non-null (key)` | `hasProperty` at `:921`. Open for `port.index: null` (not probed) |
| B44 | `intermediate/PartitionPreprocessor.java:107`, `:110` | `int sourcePartition = …getProperty(P)`, `lNode.getProperty(P) < sourcePartition` | `intermediate/PartitionPreprocessor.ts:72`, `:75` | `non-null (key)` | `filter(hasProperty)` at `:75`, `:78`. Open for `partitioning.partition: null`: the oracle throws at `:99` first for a partitioned target (caveat above); `:107` needs an unpartitioned target (not probed) |
| B45 | `intermediate/PartitionPreprocessor.java:95-99` | `sourcePartition.compareTo(targetPartition)` | `intermediate/PartitionPreprocessor.ts:61-65` | `no-unboxing` | boxed locals; a null receiver is a null dereference, which the caveat's oracle run hits and the port does not |
| B46 | `intermediate/PartitionMidprocessor.java:71`, `:79-81`, `:87-91` | `put(node.getProperty(P), node)`, sorted keys, `Integer firstId` | `intermediate/PartitionMidprocessor.ts:43-64` | `no-unboxing` | generic parameters and boxed locals |
| B47 | `graph/transform/ElkGraphImporter.java:131`, `:351` | `LayeredSpacings.withBaseValue(getProperty(SPACING_BASE_VALUE))` (`double` parameter) | `graph/transform/ElkGraphImporter.ts:83`, `graph/transform/ElkGraphImporterHierarchical.ts:77` | `diverges` | guard is `hasProperty` (`:130`, `:350`). `layered.spacing.baseValue: null`: the oracle throws at `:131`, the port lays the graph out. **A layout run reaches it** |
| B48 | `p1cycles/SCCNodeTypeCycleBreaker.java:80-81`, `:88-89` | `min.getProperty(CYCLE_BREAKING_ID) == graph.getProperty(CB_PREFERRED_SOURCE_ID)` | `p1cycles/SCCNodeTypeCycleBreaker.ts:51`, `:63` | `no-unboxing` | reference `==` of two `Integer`s |
| B49 | `GraphConfigurator.java:117-121` | `Integer randomSeed`; `randomSeed == 0`, `new Random(randomSeed)` | `GraphConfigurator.ts:121-125` | `non-null` | `LayeredOptions.RANDOM_SEED` defaults to 1 |
| B50 | `components/ComponentsProcessor.java:98-99` | `separateProperty == null \|\| separateProperty.booleanValue()` | `components/ComponentsProcessor.ts:69-70` | `non-null` | null test in the same expression |

## C. Boxed fields and locals with no property behind them

| # | Java | Expression | TS | Class | Evidence |
| - | ---- | ---------- | -- | ----- | -------- |
| C1 | `options/Spacings.java:216-219` | `Double s1`, `s2`; `Math.max(s1, s2)` | `options/Spacings.ts:192-195` | `non-null` | `getIndividualOrDefault` answers an individual value behind `hasProperty` (`:244-245`) or a graph property with a default (`:250`). Open for a null-valued individual spacing key (not probed) |
| C2 | `p2layers/CoffmanGrahamLayerer.java:242-245` | `Integer iu`, `iv`; `iu != iv`; `Integer.compare(iu, iv)` | `p2layers/CoffmanGrahamLayerer.ts:270-275` | `non-null` | the lists are filled from an `int[]` at `:138`; `!=` is a reference compare (`sameValueOfBox` in TS) |
| C3 | `compaction/components/ComponentsToCGraphTransformer.java:289-308` | `individualSpacing != null ? individualSpacing : spacing` | `compaction/components/ComponentsToCGraphTransformerCRectNode.ts:29-37` | `non-null` | the ternary's condition is the null test |
| C4 | `p4nodes/bk/BKCompactor.java:352-365` | `n.classShift + e.separation`, `Math.min(e.target.classShift, …)` | `p4nodes/bk/BKCompactor.ts:452-464` | `non-null` | `n.classShift` is set to `0d` at `:352-353` when null; the target read is the `else` of `== null` |
| C5 | `p5edges/orthogonal/OrthogonalRoutingGenerator.java:268-275` | `currentNumber.doubleValue() - previousNumber.doubleValue()` | `p5edges/orthogonal/OrthogonalRoutingGeneratorConflicts.ts:36-43` | `non-null` | the coordinate lists take primitives only (`HyperEdgeSegment.java:130-146`, `:403-413`) |
| C6 | `p5edges/splines/NubSpline.java:614-615`, `:667-668` | `Double maxVal`; `maxVal - knot` | `p5edges/splines/NubSplineDerivation.ts:154-155`, `:216-217` | `non-null` | knot vectors take primitives only (`:420`, `:432`, `:437`, `:521`, `:244`) |
| C7 | `intermediate/wrapping/SingleEdgeGraphWrapper.java:132` | `Integer cut = cutIt.next() + offset` | `intermediate/wrapping/SingleEdgeGraphWrapper.ts:113-115` | `diverges` | a null element of a caller-supplied `WRAPPING_CUTTING_CUTS` list (`ICutIndexCalculator.java:53-55` returns it unchecked). The computed lists never hold null. API only (the option has no text parser); not probed |
| C8 | `intermediate/wrapping/GraphStats.java:149-159`, `:220-223` | `if (maxWidth == null) maxWidth = …; return maxWidth;` (also `sumWidth`, `maxHeight`) | `intermediate/wrapping/GraphStats.ts:154-164`, `:219-222` | `non-null` | assigned from a `double` just before the unboxing return |

## D. The 18 `getProperty(…)!` reads

| # | TS | Property | Class | Evidence |
| - | -- | -------- | ----- | -------- |
| D1 | `p5edges/splines/SplineEdgeRouter.ts:264-270`, `intermediate/FinalSplineBendpointsCalculator.ts:71-72`, `p5edges/OrthogonalEdgeRouter.ts:330-332` (9 reads) | `SPACING_NODE_NODE_BETWEEN_LAYERS`, `SPACING_EDGE_NODE_BETWEEN_LAYERS`, `SPACING_EDGE_EDGE_BETWEEN_LAYERS`, `EDGE_ROUTING_SPLINES_SLOPPY_LAYER_SPACING_FACTOR` | `non-null` | non-null defaults (search 1's runtime check lists none of them) |
| D2 | `p5edges/splines/SplineEdgeRouter.ts:176`, `:404`, `p5edges/OrthogonalEdgeRouter.ts:242`, `p5edges/orthogonal/OrthogonalRoutingGenerator.ts:165`, `intermediate/SelfLoopRouter.ts:52`, `intermediate/SelfLoopPostProcessor.ts:39`, `intermediate/SelfLoopPortRestorer.ts:36` (9 reads) | `GRAPH_PROPERTIES`, `RANDOM`, `SELF_LOOP_HOLDER` | `no-unboxing` | object values (`EnumSet`, `Random`, `SelfLoopHolder`): a null is a dereference, not an unboxing |

## Result

| Class | Rows |
| ----- | ---- |
| `shimmed` (`Unbox.ts`) | A1, A2, B1, B30, B31, B32, B34, B35, B36 |
| `shimmed (inline)` | B18, B19, B25, B26 |
| `blocked` (AD-13) | B8, B9, B22 |
| `diverges`, not fixed | B2, B3, B4, B5, B6, B7, B10, B28, B29, B38, B39, B47, C7 |
| `non-null (key)` | B11, B12, B14, B15, B16, B17, B43, B44 |
| `non-null` | A3-A10, B13, B23, B24, B33, B37, B40, B41, B42, B49, B50, C1-C6, C8, D1 |
| `no-unboxing` | B20, B21, B27, B45, B46, B48, D2 |

**Fixed in this mission (six, D4's cap):** B30, B31, B32, B34, B35, B36, the first six `diverges` rows in file order that no
existing test blocks. The three rows ahead of them in D4's order (B22, reachable by a layout run; B8, in `p3order`) and B9
are `blocked`. Sources: `InteractiveLayeredGraphVisitorLayers.ts`, `InteractiveLayeredGraphVisitorPositions.ts`,
`InteractiveLayeredGraphVisitorConstants.ts`; test: `InteractiveLayeredGraphVisitorUnboxing.test.ts`.

**How the rows were classified.** Sections A and D, and the `MAX_MODEL_ORDER_NODES`, `WEIGHT`, `FAVOR_STRAIGHT_EDGES`, choice
constraint, `PORT_INDEX`, `PARTITIONING_PARTITION` and `SPACING_BASE_VALUE` rows: read by the orchestrator, and every
`diverges`, `blocked` and fixed row has a JVM probe or oracle run of its own in the journal, apart from the "direct call
only" rows (B2-B7, B10, B28, B29) and C7, which rest on the Java lines cited. The other `MODEL_ORDER` rows and section C
were classified by a read-only subagent from the Java and TS lines cited; the orchestrator re-read B12, B13, B17, B23, B24,
B27, B41, B42, B44, B50, C3, C4, C7 and C8, and not B14-B16, B20, B21, B46, C1, C2, C5, C6.
