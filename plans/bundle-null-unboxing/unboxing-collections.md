<!-- SPDX-License-Identifier: EPL-2.0 -->

# Null unboxing of values that are not property reads (T3, T4)

Issue #220 § 2 for all 18 in-scope bundles: every box that comes out of a collection, an array, a pair, a lambda or a method and is
unboxed. Java lines are those of the oracle worktree (`8bca22f4` + patches 0001-0004); port files are relative to
`packages/elk-engine/src/`, and a port method has the Java name unless a row says otherwise. Property reads are in
`sites.md` (fixed here), `plans/layered-null-unboxing/sites.md` (`alg.layered`) and `unboxing-audit-bundles.md` there (the others).

**Classes** ([D4](decisions.md#d4)): `diverges` (a layout or public calls put the null there, and the port did not throw as the JVM
does), `caller's null` (only a caller's boxed argument or collection element can be null), `non-null`, `no-unboxing`,
`shimmed`, `shimmed (inline)`.

## Searches {#searches}

| Search | Hits | Against planning |
| ------ | ---- | ---------------- |
| 1. generic types with a boxed argument | 251 lines | equal; the counts per bundle are in [sites.md § 2](sites.md#counts) |
| 2. boxed arrays | 6, all `BKAlignedLayout.java:40-58` | equal |
| 3. methods that return a box | 19, and five in Xtend | equal |
| 4. lambdas and functional interfaces with a boxed result | `OneDimensionalCompactor`, `ScanlineConstraintCalculator`, `NodePromotion`, `GraphStats` in `alg.layered`; none elsewhere | — |
| 5. `probes/nonnull.mjs` over the port | 414: 308 `INDEX`, 106 `OTHER` (396 after T5: 299 and 97) | equal |
| 6. `probes/unboxings.py`: the `<Box>.<primitive>Value()` calls in the byte code | 1,245, of which 244 in `alg.layered` and 233 in the other bundles are not property reads | new |
| 6b. the same with `--lambdas`: method references that unbox at run time | 6 | new |

Search 6 is the list the rows below follow: each of its 477 rows that are not property reads is in a table here (`probes/citations.py` checks it). The other 768
are 694 `getProperty` calls and 74 reads through `get(IProperty)`, `getIndividualOrDefault`, `getIndividualOrInherited` or `getDefault`.
Searches 1-5 found nothing that it does not have.

# `alg.layered` {#alg-layered}

## Rows that diverge {#layered-diverges}

`probes/Lookups.java` runs each state on the JVM (the same without and with `-ea`), and `probes/port-lookups.mts` in the port. Every state
comes from public constructors, setters and methods; no layout was found that reaches one (column "In a layout"). "Port" is what it did
before T5. The texts are in the output of `Lookups.java`. T5 fixed every row; the port now answers each state of the probe as the JVM does.

| Row | Java | Port | The null | JVM | Port before T5 | In a layout | T5 |
| --- | ---- | ---- | -------- | --- | -------------- | ----------- | --- |
| C1 | `BetweenLayerEdgeTwoNodeCrossingsCounter.java:283` (`portPositions.get`) | `intermediate/greedyswitch/BetweenLayerEdgeTwoNodeCrossingsCounterAdjacencyList.ts`, `addAdjacencyOf` | an edge over two layers: positions are put for the neighbouring layers only (`:64-71`) | NPE, the `Map.get` text | counts 0 and 0 | no: crossing minimization runs after `LongEdgeSplitter`, so an edge that is not in-layer joins neighbours, through the `EAST` and `WEST` ports that `:81-89` puts | fixed (T5), `BetweenLayerEdgeTwoNodeCrossingsCounter.test.ts` |
| C2 | `NorthSouthEdgeNeighbouringNodeCrossingsCounter.java:168` (`portPositions.get`) | `intermediate/greedyswitch/NorthSouthEdgeNeighbouringNodeCrossingsCounter.ts`, `originPortPositionOf` | a north-south dummy whose origin port is on the `EAST` or `WEST` side: only `SOUTH` and `NORTH` ports are put (`:59-72`) | NPE, the same text | counts 0 and 0 | no: `NorthSouthPortPreprocessor` makes these dummies for `NORTH` and `SOUTH` ports, in the layer of their node | fixed (T5), `NorthSouthEdgeNeighbouringNodeCrossingsCounter.test.ts` |
| C3 | `BKAlignedLayout.java:127`, `:148`, `:150`, `:167`, `:260`, `:278` (`y`) | `p4nodes/bk/BKAlignedLayout.ts`, `layoutSize`, `calculateDelta` (both ends), `shiftBlock`, `getMinY`, `getMaxY` | an alignment that was not compacted: `y` is null until `horizontalCompaction`; or, for `:150`, an edge to a node that is in no layer | NPE, the text names the slot, such as `"this.y[n.id]"` | takes `y` as 0; `layoutSize` and `shiftBlock` of a fresh alignment fail on `root` | no: `BKNodePlacer.process` compacts each layout before it calls these, and `BKCompactor` and `ThresholdStrategy.process` call them after the placement | fixed (T5), `BKAlignedLayout.test.ts` |
| C4 | `ThresholdStrategy.java:301`, `:315` (`bal.y` of the other block) | `p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts`, `rootThreshold`, `lastThreshold` | `init`, `finishBlock(otherRoot)` and `calculateThreshold` on an alignment that was not compacted | NPE, `"this.bal.y[otherRoot.id]"` and `"this.bal.y[this.bal.root[….getNode().id].id]"` | takes `y` as 0 | no: `pickEdge` (`:260`) takes only blocks in `blockFinished`, and `BKCompactor.placeBlock` places a block before it finishes it | fixed (T5), `ThresholdStrategy.test.ts` |
| C5 | `BKAlignedLayout.java:128` (`blockSize`) | `p4nodes/bk/BKAlignedLayout.ts`, `layoutSize` | `verticalAlignment`, then `horizontalCompaction` without `insideBlockShift`, then `layoutSize`. This corrects [D5](decisions.md#d5) | NPE, `"this.blockSize[this.root[n.id].id]"` | takes the size as 0 | no: `BKNodePlacer.java:210-227` runs all three | fixed (T5), `BKAlignedLayout.test.ts` |
| C6 | `NodePromotion.java:472`, `:473`, `:489`, `:490` (`biLayerMap.getKey(connectedNode)`) | `intermediate/NodePromotionModelOrder.ts`, `labelNodeBlocksPromotion`, `labelLayerBlocksPromotion` | a label dummy or a node whose edge leads to a node that is in no layer: the map has the nodes of the layers (`:372-375`) | NPE, the `BiLinkedHashMultiMap.getKey` text | promotes the node, as `NaN <= 2` is false | no: every node is in a layer after the layering | fixed (T5), `NodePromotion.test.ts` |

## The other rows {#layered-others}

| Java | Port | Class | Reason |
| ---- | ---- | ----- | ------ |
| `AlternatingLayerUnzipper.java:137` (pair) | same name | `non-null` | both `Pair`s are made from an `LNode` and an `int` in `process` |
| `BFSNodeOrderCycleBreaker.java:218`, `DFSNodeOrderCycleBreaker.java:191` (iterator) | same names | `non-null` | the sorted keys of a map filled with `int` model orders in the loop before |
| `BKAlignedLayout.java:148`, `:150`, `:261`, `:279` (`innerShift`) | same name | `non-null` | each expression reads `y` first, and a set `y` means that `verticalAlignment` ran, which sets `innerShift` of every node (`BKAligner.java:72-78`): `horizontalCompaction` (`:120`) reads `root`, which only `verticalAlignment` sets |
| `BKAligner.java:135`, `:153` (`od`) | same name | `non-null` | `Arrays.fill(od, true)`, `BKAlignedLayout.java:94` |
| `BKAligner.java:210`, `:227` (`innerShift`) | same name | `non-null` | the root's is set at `:188`, each next one at `:211` before it is read |
| `BKCompactor.java:142` (`shift`) | same name, `applyFinalCoordinates` | `shimmed` | #205 |
| `BKCompactor.java:147` (`y`) | same name | `non-null` | the loop before places every root, and `:136` copies its `y` |
| `BKCompactor.java:231-233`, `:238`, `:250-252`, `:257`, `:284-285`, `:289-290`, `:306-307`, `:309-310` (`y`, `innerShift`) | `BKCompactor.ts`, `placeBlock` and its frames | `non-null` | the root's `y` is set to 0 when the block is entered, the neighbour's by the recursive call before the first read; `innerShift` as above |
| `BKCompactor.java:361`, `:363`, `:365` (`classShift`) | same name, `placeClasses` | `no-unboxing` | `e.target.classShift` is null-tested at `:360`, `n.classShift` at `:352` and then set to 0; the other boxes are the results of `Math.min` and `Math.max` |
| `BKNodePlacer.java:272`, `:425`, `:449`, `:595`, `:596`, `:603` (`y`, `innerShift`) | `BKNodePlacer.ts`, `BKNodePlacerBalancing.ts`, `BKNodePlacerFeasibility.ts` | `non-null` | private methods, called by `process` after it aligned and compacted the layouts (`:210-227`); a balanced layout gets `y` and `innerShift` of every node (`:453`, `:458`) |
| `BarycenterHeuristic.java:116`, `:149`, `:156`, `:160`, `:167` (`barycenter`) | same name | `non-null` | set the line before, or null-tested at `:148`, `:139`, `:166` |
| `BaseRoutingDirectionStrategy.java:107`, `:109`, `:114`, `:116`; `NorthToSouthRoutingStrategy.java:74`, `SouthToNorthRoutingStrategy.java:74`, `WestToEastRoutingStrategy.java:74` (connection coordinates) | same names | `caller's null` | `HyperEdgeSegment` fills the lists from `double` (`insertSorted`, `:146`); only a caller that adds to the list of a getter puts a null |
| `HyperEdgeSegment.java:149`, `:354`, `:356`, `:361`, `:363`; `HyperEdgeSegmentSplitter.java:92`; `OrthogonalRoutingGenerator.java:275`, `:403`, `:404`, `:416`, `:418`, `:438` (the same lists) | same names, `OrthogonalRoutingGeneratorTolerance.ts`, `OrthogonalRoutingGeneratorConflicts.ts` | `caller's null` | as above |
| `OrthogonalRoutingGenerator.java:275` through `minimumHorizontalSegmentDistance` (a sorted stream of the lists) | `OrthogonalRoutingGeneratorTolerance.ts` | `caller's null` | as above |
| `BreakingPointInserter.java:119` (`applyCuts`) | same name | `non-null` | it returns the box of a local `int` (`:244`) |
| `BreakingPointInserter.java:131`, `:234`, `:256`; `SingleEdgeGraphWrapper.java:132`, `:187`, `:206`, `:234`, `:243`; `GraphStats.java:311` (a cut of the option `wrapping.cutting.cuts`) | same names | `shimmed` | #205 |
| `SingleEdgeGraphWrapper.java:133`, `:134`, `:137` (`cut`) | same name | `non-null` | the box of `cutIt.next() + offset` |
| `SingleEdgeGraphWrapper.java:177`, `:178`, `:189`, `:193`, `:194`, `:197`, `:198`, `:204` (`validCuts`) | same name | `non-null` | private method; the list is filled with `int` (`:156-167`) |
| `CoffmanGrahamLayerer.java:245` (`inTopo`) | same name | `non-null` | the lists get the `int` of `topoOrd` |
| `ComponentsProcessor.java:99`, `ComponentsToCGraphTransformer.java:303`, `:308`, `GraphTransformer.java:863`, `InteractiveNodePlacer.java:116`, `LGraphAdapters.java:651`, `PortListSorter.java:232` | same names | `no-unboxing` | null-tested: `:99`, `:303`, `:308`, `:862`, `:109`, `:650`, `:231` |
| `GraphConfigurator.java:118`, `:121`; `Spacings.java:219` | same names | `non-null` | property reads into a local, rows of the audit of #205 |
| `CrossingsCounter.java:380`, `:407`, `:453` (`ends.pop()`), `:446` (pair) | `CrossingsCounter.ts`, `CrossingsCounterNorthSouth.ts` | `non-null` | `int` positions are pushed; the loop tests `isEmpty`; the pairs are made from an `LPort` and an `int` (`:427`, `:433`, `:438`) |
| `SwitchDecider.java:140`, `:144`, `:152`, `:153`; `GreedyPortDistributor.java:110`, `:111` | same names | `non-null` | pairs of two `int`, made by `CrossingsCounter` and `countCrossings…` |
| `PortListSorter.java:98`, `:101`; `LNode.java:298` (port indices) | same names | `non-null` | `LNode.findPortIndices` (`:517-533`) makes each pair from two `int`; a missing side is null-tested |
| `ForsterConstraintResolver.java:239`, `:240`, `:260`, `:265`, `:309`, `:310`, `:323`, `:448` (`getBarycenter`) | `ForsterConstraintResolver.ts`, `ForsterConstraintResolverConstraintGroup.ts` | `non-null` or `shimmed` | audited row by row in `plans/forster-null-barycenter/unboxing-audit.md` (#190) |
| `GraphStats.java:106`, `:107`, `:134`, `:135` (`cuts`) | same name | `caller's null` | elements of the argument; no ELK code calls the two methods |
| `GraphStats.java:152`, `:159`, `:223` (memo fields) | same name | `no-unboxing` | null-tested in the line before |
| `GraphStats.java:157`, `:187`, `:239` (a reduced stream, and `Math::max` of search 6b) | same name | `non-null` | a stream of `double`; an empty one gives `NoSuchElementException` in `Optional.get` |
| `InteractiveExternalPortPositioner.java:96`, `:104`, `:111`, `:118` (`Optional.transform`) | same name | `non-null` | Guava's `Optional` holds no null; the values are `double` expressions (`:136`) |
| `LGraphToCGraphTransformer.java:546` (pair) | same name | `non-null` | made from a spline segment and a `double` |
| `LayerSweepCrossingMinimizer.java:475` (`hasNestedGraph`) | same name | `non-null` | it returns a comparison (`:579`) |
| `LinearSegmentsNodePlacer.java:277`, `:409`, `:433` (lists) | `LinearSegmentsNodePlacer.ts`, `LinearSegmentsNodePlacerCreation.ts` | `non-null` | filled with the literal 0 and `int` expressions |
| `MinWidthLayerer.java:222`, `:223`, `:226`, `:227`, `:236` (Guava `Range`, pair) | same name | `non-null` | `Range.closed` of two `int`; the pair is made from an `int` and a list |
| `StretchWidthLayerer.java:272` (`getRank`) | same name | `non-null` | it returns the box of a local `int` |
| `SortByInputModelProcessor.java:120` (`targetNodeModelOrder.get`) | same name | `non-null` | guarded by `containsKey` (`:119`); the values of the local map are `Math.min` of `int` (`:124`) |
| `ModelOrderPortComparator.java:299`, `:302` (the same map) | `ModelOrderPortComparatorOutgoing.ts` | `caller's null` | guarded by `containsKey` (`:298`, `:301`); only a map with a null value, given to the constructor, has one |
| `NetworkSimplexPlacer.java:694`, `:695` (`Optional.get`, and `Integer::compare` of search 6b) | same name | `non-null` | `NNode.layer` is an `int`; an empty stream throws `NoSuchElementException` |
| `NodePromotion.java:204`, `:218`, `:639`, `:640`, `:655`, `:656`, `:664`, `:665`, `:667`, `:668` (`currentWidth`, `currentWidthPixel`) | `NodePromotion.ts`, `NodePromotionHeuristic.ts` | `non-null` | allocated with nulls (`:284-285`), but `precalculateAndSetInformation` sets the entry of every layer (`:340-341`), and a new layer gets one before it is read (`:647-648`) |
| `NodePromotion.java:233`, `:242`, `:581`, `:585`, `:588`, `:590`, `:608`, `:678`, `:679` (pairs, `funky.apply`) | the same | `non-null` | pairs of two `int`; the three lambdas return a comparison or `true` |
| `NodePromotion.java:472`, `:473`, `:489`, `:490` (the key of the node itself), `:524` | `NodePromotionModelOrder.ts` | `non-null` | the node comes from the map; `promoteNodeByModelOrder` gets nodes whose key was just compared. `:541` compares two boxes with `==` and unboxes nothing (`sameValueOfBox`) |
| `NodePromotion.java:743` (sorted keys) | the same, `setNewLayeringModelOrder` | `non-null` | the keys are `int` |
| `NubSpline.java:176`, `:177`, `:205`, `:242`, `:244`, `:366`, `:388`, `:458`, `:489`, `:494`, `:615`, `:668`, `:867`, `:876`, `:1061`, `:1062`, `:1080` (knots) | `NubSpline.ts`, `NubSplineBezier.ts`, `NubSplineDerivation.ts`, `NubSplineKnots.ts`, `NubSplinePolarCP.ts` | `caller's null` | the knot vectors are filled from `double`; only a caller that writes into `getKnotVector()` puts a null |
| `OneDimensionalCompactor.java:371`, `:373` (`lockingStrategy.apply`) | same name | `caller's null` | ELK passes comparisons (`OneDimensionalCompactor.java:77`, `OneDimensionalComponentsCompaction.java:150`, `:161`) |
| `ScanlineConstraintCalculator.java:101`, `:124` (`spacingFun.apply`) | same name | `caller's null` | a protected method; its callers pass lambdas of `double` results |
| `RectilinearConvexHull.java:230` (comparator) | same name | `non-null` | sorts coordinates taken from `double` fields |
| `ThresholdStrategy.java:245`, `:253`, `:352` (`od`, `su`) | `ThresholdStrategySimpleThresholdStrategy.ts` | `non-null` | filled in the constructor, `BKAlignedLayout.java:92-94` |
| `ThresholdStrategy.java:302`, `:306`, `:316`, `:320` (`innerShift`) | the same | `non-null` | `root` was read before, so `verticalAlignment` ran |

**Declarations that unbox nothing** (search 1): `ARDCutIndexHeuristic.java:30`, `:34`, `ICutIndexCalculator.java:39-53` and
`MSDCutIndexHeuristic.java:40-71` (lists of cuts that are filled or handed on); `CMGroupModelOrderCalculator.java:33` (`contains` with
a boxed `int`); `ElkGraphImporter.java:239`, `:318`, `InteractiveLayeredGraphVisitor.java:697` and `RoutingSlotAssigner.java:403` (only
filled, sized or asked `contains`); `PartitionMidprocessor.java:66-85` (a `Multimap` keyed by the partition; a null key is sorted
and looked up but not unboxed, and a test pins that layout); `SCCModelOrderCycleBreaker.java:60` and `Tarjan.java:33`, `:43` (filled
and asked for equal boxes).

**Search 5.** `OTHER` rows: the lookups and pairs above; `HighDegreeNodeLayeringProcessor.ts` (`returned!`: the result of the port's own
loop for a recursion that returns `int`); `SplineEdgeRouter.ts`, `OrthogonalEdgeRouter.ts`, `FinalSplineBendpointsCalculator.ts` and
`SelfHyperLoopLabels.ts` (property reads, rows of the earlier audits). `INDEX` rows on `(number | null)[]`: `y` above, and
`PartitionMidprocessor.ts`. The others index `number[]`, `boolean[]` or a typed array: a primitive array in Java, or one of the
lists above, where a bad index is an `IndexOutOfBoundsException` and not a null.

# The other bundles {#bundles}

Their property reads are in `plans/layered-null-unboxing/unboxing-audit-bundles.md`. `alg.graphviz.layouter` was ported after that audit; its
section here has them too. Lines in an Xtend class are those of the generated Java in `xtend-gen/`.

## Row that diverges {#bundles-diverges}

| Row | Java | Port | The null | JVM (`probes/Weights.java`, the same with `-ea`) | Port before T5 | In a layout | T5 |
| --- | ---- | ---- | -------- | --- | -------------- | ----------- | --- |
| C7 | `NaiveMinST.java:59` (`weight.get(e1).compareTo(weight.get(e2))`) | `alg/common/NaiveMinST.ts`, the comparator | a public `ICostFunction` that moves a vector two edges share: a `TEdge` hashes its vectors, so the entry of an edge measured before is lost | NPE; with a null receiver the `Double.compareTo` and `Map.get` text, with a null argument `Cannot read field "value" because "anotherDouble" is null` | `IllegalStateException: No weight recorded for an edge` at the same place | no: the cost functions of ELK only read | fixed (T5), `NaiveMinST.test.ts` |

`NaiveMinST.java:88`, in the same method, unboxes `weight.get(edge)` and is `non-null`: the sort reads the weight of every edge first when there are two or
more, and with one edge the entry is hashed after the cost call (`Weights.java`, "moves, one edge"). `:76` formats the box for the
debug image and unboxes nothing.

## `alg.common` {#alg-common}

| Java | Class | Reason |
| ---- | ----- | ------ |
| `NetworkSimplex.java:875`, `:876` (pair) | `non-null` | `minimalSpan` makes it from two `int` (`:507`) |
| `PlanarGrid.java:201`, `:205`, `:208`, `:212`, `:283`, `:286`, `:287`, `:290`, `:291`, `:294` (the extensions of a polyomino) | `caller's null` | `Polyomino.addExtension` takes `int` (`Polyomino.java:143`); only the list given to the constructor (`:59`) can hold a null |
| `PolyominoCompactor.java:136`, `:137` (pair) | `non-null` | the successors return pairs of two `int` |
| `PolyominoCompactor.java:299`, `:310` (`Collectors.counting()`) | `non-null` | a count |
| `RectilinearConvexHull.java:231` (comparator) | `non-null` | sorts coordinates taken from `double` fields |
| `SuccessorJitter.java:77`, `:78`; `SuccessorLineByLine.java:76`, `:77`; `SuccessorManhattan.java:59`, `:60`; `SuccessorMaxNormWindingInMathPosSense.java:77`, `:78`; `SuccessorQuadrantsGeneric.java:124`, `:125` (the pair argument) | `caller's null` | `PolyominoCompactor.java:130` starts with two `int`, then passes each result back |
| `TwoBitGrid.java:146`, `:152` (`count`) | `non-null` | a local that starts at 0 |

Search 5: `NodeLabelAndSizeCalculator.ts` (`applyStuff!`, `ignoreInsidePortLabels!`) are parameters of the merged overloads, primitives in
Java; the `INDEX` rows of `GridContainerCell.ts`, `StripContainerCell.ts` and `ProfileFill.ts` are `double[]` and `int[]` there.

## `alg.disco`, `alg.force`, `alg.graphviz.dot` {#small-1}

| Java | Class | Reason |
| ---- | ----- | ------ |
| `DisCoPolyominoCompactor.java:116`, `:118`, `:120`, `:224` (`aspectRatio`) | `no-unboxing` | null-tested at `:112`, then set to 1 |
| `DisCoPolyominoCompactor.java:245`, `:246`, `:252`, `:253` (quadruple) | `non-null` | `getFilledBounds` makes it from four `int` |
| `ComponentsProcessor.java:64` (`alg.force`), `ForceLayoutProvider.java:89` | `no-unboxing` | null-tested before |
| `DotImporter.java:250`, `:253`, `:258`, `:270` (`Float.valueOf`, `Boolean.valueOf`) | `non-null` | results of a parse, never null |
| `DotImporter.java:334`, `:338` (default sizes) | `no-unboxing` | null-tested in the line before |
| `GraphImpl.java:282` (`eSet`) | `no-unboxing` | EMF's reflective setter is not ported: plain classes (AD-11) |

Search 5: the `INDEX` rows of `FGraph.ts` and `StressMajorization.ts` are `int[][]` and `double[][]` in Java.

## `alg.graphviz.layouter` {#graphviz-layouter}

| Search of #205 | Hits | Class |
| -------------- | ---- | ----- |
| null-default properties | `EPSILON`, `ITERATIONS_FACTOR`, `MAXITER`, `RANDOM_SEED`, `SEPARATE_CONNECTED_COMPONENTS` | `no-unboxing`: each is read into a box and null-tested, `LayoutDotExporter.java:151`, `:116`, `:169`, `:141`, `:184` |
| boxed declarations | `LayoutDotExporter.java:79`, `:115`, `:140`, `:150`, `:168`, `:183`; `GraphvizTool.java:299` | the first six are the locals of the row above and `spacing`; the seventh is in the Eclipse dialog, which is not ported (AD-17) |
| `getProperty(…)!` in the port | 0 | — |

| Java | Class | Reason |
| ---- | ----- | ------ |
| `LayoutDotExporter.java:98`, `:206`, `:219`, `:223` (unboxed property reads) | `shimmed` | `unbox*` since #178; `GraphvizLayoutProvider.java:117` reads `DEBUG_MODE`, which has a default |
| `LayoutDotExporter.java:80`, `:97`, `:99`, `:130`, `:134`, `:138`, `:162`, `:179`, `:185` (`spacing`) | `no-unboxing` | null-tested at `:80` and then set to a default |
| `LayoutDotExporter.java:116-119`, `:143`, `:145`, `:146`, `:151`, `:152`, `:169`, `:170`, `:184` | `no-unboxing` | null-tested in the same condition chain |
| `GraphvizTool.java:308` (`Maybe.get`) | `no-unboxing` | the same Eclipse dialog |

## `alg.mrtree`, `alg.radial`, `alg.rectpacking`, `alg.vertiflex` {#small-2}

| Java | Class | Reason |
| ---- | ----- | ------ |
| `CompactionProcessor.java:133`, `:146`, `:150`, `:156`, `:158`, `:202`, `:205`, `:209`, `:212`; `LevelCoordinatesProcessor.java:49`, `:52`, `:56`, `:59` (level bounds) | `non-null` | each pair is made from two `double` |
| `CompactionProcessor.java:255` (triple) | `non-null` | its third value is a `boolean` literal |
| `ComponentsProcessor.java:90` (`alg.mrtree`) | `no-unboxing` | null-tested in the same condition |
| `EdgeRouter.java:171`, `TreeUtil.java:69`, `:373` (`Optional.get`, and the method references of search 6b) | `non-null` | a stream of `int` or `double`; `TREE_LEVEL` has the default 0. An empty stream throws `NoSuchElementException` |
| `EdgeRouter.java:297`, `:298`, `:306`, `:307`, `:370`, `:373`, `:375` (pairs) | `non-null` | made from two `int` |
| `EdgeRouter.java:320`, `:325`, `:335`, `:340` (`Optional.get`), `:681`, `:683` (triples) | `non-null` | `double` values |
| `FanProcessor.java:70`, `:72`, `:129`, `:137`, `:140`; `LevelProcessor.java:51` (`Map.get`) | `no-unboxing` | null-tested in the same expression |
| `FanProcessor.java:138`, `:140` (`locEntry.getValue()`, `gloValue`) | `non-null` | the values are `int` expressions (`:129`, `:136`) |
| `AnnulusWedgeCompaction.java:56`, `:59`; `RadialCompaction.java:44`, `:47`; `RadiusExtensionOverlapRemoval.java:46` | `non-null` or `no-unboxing` | property reads into a local, rows of the audit of #205 |
| `InteractiveNodeReorderer.java:67` (`Map.get`) | `shimmed` | `MAP_GET_RETURN_VALUE` |
| `RowFillingAndCompaction.java:107` (pair) | `non-null` | `Compaction.java:201` makes it from two `boolean` |
| `RelativeXPlacer.java:507`, `:508` (`new Pair<>()`) | `non-null` | both values are set at `:467-468`, before the first read |

Search 5: `AbsoluteXPlacer.ts` (`returned!`) is the result of the port's own loop for a recursion that returns `double`; the `INDEX`
rows of `EdgeRouterSpecialEdges.ts` are the `int[]` counters of edges per level.

## `core`, `core.debug.grandom` {#core}

| Java | Class | Reason |
| ---- | ----- | ------ |
| `AggregatedMatchDecider.java:149`, `:159`, `:169`, `:179` | `caller's null` | elements of the argument; `CommentAttacher` passes the `double` of `IMatcher.normalized` |
| `BoxLayoutProvider.java:108`, `:114`, `:143`, `:145`, `:314`, `:331`, `:334`, `:337`, `:344` | `no-unboxing` | null-tested before, the aspect ratio then set to a default |
| `BoxLayoutProvider.java:254`, `:261`, `:262`, `:440`, `:447`, `:448` (row lists) | `non-null` | filled from `int` and `double` locals of the same method |
| `ElkGraphAdapters.java:508` (port indices) | `no-unboxing` | null-tested at `:507` |
| `ElkSpacings.java:291` (`factorMap.get`) | `non-null` | the loop goes over the keys of the map, whose values are `double` (`:157-164`, `:230`, `:252`) |
| `ExclusiveBounds.java:58`, `:112` (`compareTo` argument) | `caller's null` | the only ELK caller, `LayoutOptionValidator.java:76`, `:84`, null-tests the value (`:75`) |
| `RandomLayoutProvider.java:60`, `:61` | `no-unboxing` | null-tested in the same condition |
| `ConfigurationImpl.java:823`, `:835`, `:841`, `:847`; `DoubleQuantityImpl.java:417`, `:426`; `EdgesImpl.java:445`, `:448`, `:451`, `:454`, `:460`, `:463`; `NodesImpl.java:395`, `:401`; `PortsImpl.java:364` (`eSet`) | `no-unboxing` | EMF's reflective setter, not ported |
| `ConfigurationParser.java:211`, `:216`, `:218` (the numbers of a quantity) | `shimmed (inline)` | `unbox` of the port's class |
| `GRandomValidator.java:54` (`Function1.apply`) | `non-null` | the lambdas of `ERRORS` return comparisons |
| `RandomGraphGenerator.java:134` (`seed`) | `no-unboxing` | null-tested |
| `RandomGraphGenerator.java:539` (pair) | `non-null` | made from a node and an `int` |

## `graph`, `graph.json`, `graph.text`, `graph.json.text` {#graph}

| Java | Class | Reason |
| ---- | ----- | ------ |
| `ElkBendPointImpl.java:178`, `:181`; `ElkEdgeSectionImpl.java:612`, `:615`, `:618`, `:621`; `ElkShapeImpl.java:275`, `:278`, `:281`, `:284` (`eSet`) | `no-unboxing` | EMF's reflective setter, not ported |
| `GraphIdentifierGenerator.java:371`, `JsonExporter.java:577` (`seed`) | `no-unboxing` | null-tested |
| `JsonAdapter.java:61` | `non-null` | the box of a `double` |
| `JsonImporter.java:164`, `:204`, `:222`, `:352`, `:382`, `:399`, `:432`, `:457`, `:468`, `:570`, `:674`, `:704` (range index) | `non-null` | Xtend's `IntegerRange` |
| `JsonImporter.java:319`, `:324`, `:335`, `:340`, `:354`, `:533`, `:538`, `:551`, `:556`, `:572` (`optDouble`) | `shimmed (inline)` | `unbox` of `JsonAdapter.ts` |
| `JsonImporter.java:760` (`doubleValueValid`) | `no-unboxing` | null-tested |
| `JsonImporter.java:975`, `:1019` (`globalX`, `globalY`), and `:969`, `:973`, `:994`, `:1013`, `:1017`, `:1038`, where `DoubleExtensions.operator_plus` of the Xbase library unboxes | `shimmed (inline)` | the same `unbox`, in `globalX` and `globalY` of `JsonImporterLayoutTransfer.ts`; `:1168`, `:1171` replace the null by 0 |
| `NumberValueConverter.java:30`, `:31`, `:33` (both bundles) | `no-unboxing` | null-tested at `:27` |
| `PropertyValueValueConverter.java:52`, `:53` (`graph.text`), `:49`, `:50` (`graph.json.text`) | `no-unboxing` | after `instanceof Double` |

## No hit {#no-hit}

`alg.spore` and `alg.topdownpacking`: searches 1-5 find nothing, and every row of search 6 is a property read.

## Shims (search 5) {#shims}

Not ported ELK code, so no row: `java/` (`JavaString.ts`, `JavaCharacter.ts`, `WordBoundary.ts`) indexes strings and its own tables inside their
bounds; `gson/stream/JsonReader.ts` indexes the `int[]` stack of the reader; `xtext/` (`HiddenRegionFormatting.ts`,
`FormattableDocument.ts`, `TextReplacerContext.ts`, `WhitespaceReplacer.ts`) is written from the documented behaviour of a library, whose boxed
formatter values no ELK option sets to null.

# Totals {#totals}

Rows of the tables above, each of one construct. A row with two classes counts once, in the last line.

| Class | `alg.layered` | the others | Together |
| ----- | ------------- | ---------- | -------- |
| `diverges` | 6 | 1 | 7 |
| `caller's null` | 8 | 4 | 12 |
| `non-null` | 33 | 21 | 54 |
| `no-unboxing` | 3 | 20 | 23 |
| `shimmed` | 2 | 2 | 4 |
| `shimmed (inline)` | 0 | 3 | 3 |
| two classes, rows of an earlier audit | 1 | 1 | 2 |

Nothing is "not searched". No row needs a ruling.
