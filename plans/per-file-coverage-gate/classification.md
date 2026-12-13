<!-- SPDX-License-Identifier: EPL-2.0 -->

# Classification of the 151 low files (T2, T3)

One row per file of [low-files.md](low-files.md); paths are relative to `packages/elk-engine/`. The note is the text of the
baseline entry. Java lines are at the pin, `8bca22f4`. The reason follows D5: with the unreachable and the debug-only items
counted as covered, a file at 90% or more in all four metrics is `unreachable` or `debug-only`, whichever has more items;
any other file is `needs-evidence`. A scratch script computed the reason of every row from the clean clone's
`coverage-final.json`.

How an item was classed:

- **unreachable**: the pinned Java excludes it. A private constructor, an `assert false` arm, the default of an exhaustive
  `switch`, code behind a constant `false`, or a state that no caller builds, with the line that proves it. It includes the
  port's guards that stand for an implicit exception of the Java, where the proof says it is never thrown.
- **debug-only**: only the debug drawing or debug text reaches it. This goes before the next class: code whose only
  purpose is the debug output, such as `drawHitboxes`, is here even when nothing calls it.
- **evidence**: everything else. A method that nothing calls is here, since a test can call it. So are port-local arms.

## Open items of `unreachable` entries

An `unreachable` entry has no issue number, but some notes also name items that a test may reach. #156 has those of the two
model order files. These seven are on no issue yet:

- `ComponentsCompactor.ts`: an external edge with an oblique step.
- `EdgeAwareScanlineConstraintCalculation.ts`: the routing style exception.
- `loops/routing/LabelPlacer.ts`: a null alignment.
- `DotDebugUtil.ts`, `JsonDebugUtilGraph.ts`: an origin that is no node.
- `HypernodesProcessor.ts`: top and bottom ports, and two bend-point arms.
- `wrapping/CuttingUtils.ts`: a layer index out of bounds.

## alg/common (22)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/common/BowyerWatsonTriangulation.ts` | `unreachable` | Private constructor, BowyerWatsonTriangulation.java:38. |  |
| `src/alg/common/compaction/DebugUtil.ts` | `unreachable` | Private constructor, DebugUtil.java:30. |  |
| `src/alg/common/compaction/oned/CompareFuzzy.ts` | `unreachable` | Private constructor, CompareFuzzy.java:26. |  |
| `src/alg/common/nodespacing/NodeDimensionCalculation.ts` | `unreachable` | Private constructor, NodeDimensionCalculation.java:31. |  |
| `src/alg/common/nodespacing/NodeLabelAndSizeCalculator.ts` | `unreachable` | Private constructor, NodeLabelAndSizeCalculator.java:53. |  |
| `src/alg/common/nodespacing/internal/algorithm/CellSystemConfigurator.ts` | `unreachable` | Private constructor, CellSystemConfigurator.java:35. |  |
| `src/alg/common/nodespacing/internal/algorithm/InsidePortLabelCellCreator.ts` | `unreachable` | Private constructor, InsidePortLabelCellCreator.java:36. |  |
| `src/alg/common/nodespacing/internal/algorithm/LabelPlacer.ts` | `unreachable` | Private constructor, LabelPlacer.java:32. |  |
| `src/alg/common/nodespacing/internal/algorithm/NodeLabelCellCreator.ts` | `unreachable` | Private constructor, NodeLabelCellCreator.java:40. |  |
| `src/alg/common/nodespacing/internal/algorithm/NodeSizeCalculator.ts` | `unreachable` | Private constructor, NodeSizeCalculator.java:34. |  |
| `src/alg/common/nodespacing/internal/algorithm/PortContextCreator.ts` | `unreachable` | Private constructor, PortContextCreator.java:33. |  |
| `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculator.ts` | `unreachable` | Private constructor, PortLabelPlacementCalculator.java:44. |  |
| `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorConstrainedInside.ts` | `unreachable` | Private constructor, PortLabelPlacementCalculator.java:44 (a split of that class). |  |
| `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorConstrainedOutside.ts` | `unreachable` | Private constructor, PortLabelPlacementCalculator.java:44 (a split of that class). |  |
| `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorSimpleOutside.ts` | `unreachable` | Private constructor, PortLabelPlacementCalculator.java:44 (a split of that class). |  |
| `src/alg/common/polyomino/ProfileFill.ts` | `unreachable` | Private constructor, ProfileFill.java:42. |  |
| `src/alg/common/spore/InternalProperties.ts` | `unreachable` | Private constructor, InternalProperties.java:39. |  |
| `src/alg/common/utils/Utils.ts` | `unreachable` | Private constructor, Utils.java:30. |  |
| `src/alg/common/NaiveMinST.ts` | `unreachable` | Private constructor, NaiveMinST.java:39. The two null guards: every edge gets a weight at NaiveMinST.java:54 before the read at :88, and the node looked up at NaiveMinST.java:114 was found in the map. |  |
| `src/alg/common/compaction/oned/OneDimensionalCompactorConstraints.ts` | `needs-evidence` | A constraint between two nodes of one group. Both calculators skip such pairs, but predefined constraints (OneDimensionalCompactor.java:446-452) are not checked. | #227 |
| `src/alg/common/compaction/oned/OneDimensionalCompactorDirections.ts` | `needs-evidence` | changeDirection(UNDEFINED) from LEFT, RIGHT, UP and DOWN: four default arms that change nothing. The defaults at OneDimensionalCompactor.java:221 (the short-circuit at :192 excludes UNDEFINED) and :302 are unreachable. | #227 |
| `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorSimpleInside.ts` | `unreachable` | Private constructor, PortLabelPlacementCalculator.java:44; the assert-false default of the port-side switch, PortLabelPlacementCalculator.java:207-208. |  |

## alg/disco (1)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/disco/transform/OffsetApplier.ts` | `unreachable` | The null arm of ElkGraphTransformer.java:737: JUNCTION_POINTS has a non-null default, and MapPropertyHolder.java:67-73 returns it for an unset property. |  |

## alg/graphviz (6)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/graphviz/dot/transform/Attributes.ts` | `unreachable` | Private constructor, Attributes.java:27. |  |
| `src/alg/graphviz/dot/dot/Attribute.ts` | `unreachable` | The non-null default arms of eIsSet, AttributeImpl.java:220 and :222: both default constants are null (AttributeImpl.java:52, :72). |  |
| `src/alg/graphviz/dot/dot/Port.ts` | `unreachable` | The non-null default arms of eIsSet, PortImpl.java:221 and :223: both default constants are null (PortImpl.java:53, :73). |  |
| `src/alg/graphviz/dot/parser/GraphvizDotAssignment.ts` | `needs-evidence` | Conversion-failure arms: no token, a thrown value that is not an Error, and the class-name message. A test needs a value converter service that fails. | #229 |
| `src/alg/graphviz/dot/parser/GraphvizDotParser.ts` | `needs-evidence` | Six recoverRule catches and eight null-result arms: syntax errors inside a model, graph, node, edge target or port rule. | #229 |
| `src/alg/graphviz/dot/transform/DotImporterTransform.ts` | `needs-evidence` | Two port-local rethrows in the margin parsing, for an exception that the Java catch clauses (DotImporter.java) let through. | #229 |

## alg/layered: compaction and components (23)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/layered/compaction/oned/CGroup.ts` | `needs-evidence` | The exception for a node of another group (CGroup.java), and removeCNode of a node that is not in the group. | #227 |
| `src/alg/layered/compaction/oned/CNode.ts` | `debug-only` | getDebugSVG() and the toString() it prints, used only by the debug drawing of OneDimensionalCompactor.java:581. |  |
| `src/alg/layered/compaction/oned/CompareFuzzy.ts` | `needs-evidence` | eq(), ge() and le(), which nothing calls. The private constructor, CompareFuzzy.java:25, is unreachable. | #227 |
| `src/alg/layered/compaction/oned/OneDimensionalCompactor.ts` | `needs-evidence` | The default locking strategy, setCompactionAlgorithm, compact() without a direction, the two finished-instance exceptions, and an unsupported direction. drawHitboxes is debug-only. | #227 |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorConstraints.ts` | `unreachable` | A constraint inside one group, OneDimensionalCompactor.java:494: both calculators skip such pairs (ScanlineConstraintCalculator.java:245, :253; QuadraticConstraintCalculation.java:43). |  |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorDebug.ts` | `debug-only` | drawHitboxes and its view box: the debug SVG of OneDimensionalCompactor.java:552, which nothing calls. |  |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorDirections.ts` | `needs-evidence` | changeDirection(UNDEFINED) from LEFT, RIGHT, UP and DOWN: four default arms that change nothing. The defaults of the UNDEFINED case and of the outer switch are unreachable. | #227 |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorTransforms.ts` | `unreachable` | The parent-node arm of OneDimensionalCompactor.java:436: CNode.java:42 sets parentNode to null and nothing in ELK assigns it. |  |
| `src/alg/layered/compaction/oned/Quadruplet.ts` | `needs-evidence` | The four-argument constructor, set(value, direction) for every direction, and get() of UNDEFINED. | #227 |
| `src/alg/layered/compaction/oned/algs/ScanlineConstraintCalculator.ts` | `needs-evidence` | sweep() with a filter that excludes a node and with a spacing above zero. calculateConstraints passes neither, so a test needs a subclass. | #227 |
| `src/alg/layered/compaction/oned/algs/ScanlineConstraintCalculatorTreeSet.ts` | `needs-evidence` | floor() and ceiling() of the port-local TreeSet, which the scanline does not call. | #227 |
| `src/alg/layered/compaction/recthull/Point.ts` | `needs-evidence` | hashCode(), and equals() with null and with an object of another class. | #227 |
| `src/alg/layered/compaction/recthull/PointQuadrant.ts` | `needs-evidence` | The methods that the Java compiler gives an enum: valueOf (found and not found), name and compareTo. | #226 |
| `src/alg/layered/compaction/recthull/Scanline.ts` | `needs-evidence` | execute() with a list of event handlers instead of one. | #227 |
| `src/alg/layered/components/AbstractGraphPlacer.ts` | `unreachable` | The null arms of AbstractGraphPlacer.java:85 and AbstractGraphPlacer.java:133: JUNCTION_POINTS has a non-null default, returned by MapPropertyHolder.java:67-73. |  |
| `src/alg/layered/components/ComponentsCompactor.ts` | `unreachable` | The arms for a side other than the four, ComponentsCompactor.java:291 and ComponentsCompactor.java:332: an external port dummy always has one (LGraphUtil.java:905-907). Reachable: an external edge with an oblique step (ComponentsCompactor.ts:170). |  |
| `src/alg/layered/components/ComponentsCompactorInternalConnectedComponents.ts` | `needs-evidence` | The iterator and isContainsExternalExtensions(), which nothing calls. | #227 |
| `src/alg/layered/components/ComponentsCompactorInternalExternalExtension.ts` | `needs-evidence` | getRepresentor() and getParent(), which nothing calls. | #227 |
| `src/alg/layered/components/ComponentsCompactorInternalUnionExternalExtension.ts` | `needs-evidence` | getParent(), which throws an UnsupportedOperationException and which nothing calls. | #227 |
| `src/alg/layered/components/ComponentsCompactorPortSides.ts` | `unreachable` | The UNDEFINED result of the private portSideToDirection, ComponentsCompactor.java:582: an external port dummy always has one of the four sides (LGraphUtil.java:905-907). |  |
| `src/alg/layered/intermediate/compaction/EdgeAwareScanlineConstraintCalculation.ts` | `unreachable` | A segment that ignores neither spacing (EdgeAwareScanlineConstraintCalculation.java:226) and an origin of a third kind (:251): LGraphToCGraphTransformer.java:158 and :395 set the only two. Open: the routing style exception (:65). |  |
| `src/alg/layered/intermediate/compaction/LGraphToCGraphTransformerSplines.ts` | `unreachable` | The empty spline, LGraphToCGraphTransformer.java:525, which the filter at :482 removes; the straight last segment and the missing needle, LGraphToCGraphTransformer.java:541, :545, :566 and :575. |  |
| `src/alg/layered/intermediate/compaction/VerticalSegment.ts` | `debug-only` | toString(), used only in debug output (VerticalSegment.java:178). The null arm of VerticalSegment.java:102 is unreachable: JUNCTION_POINTS has a non-null default. |  |

## alg/layered: edge routing (5)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/layered/p5edges/orthogonal/HyperEdgeCycleDetector.ts` | `unreachable` | Private constructor with an assert-false body, HyperEdgeCycleDetector.java:43-44. |  |
| `src/alg/layered/p5edges/orthogonal/direction/BaseRoutingDirectionStrategyForRoutingDirection.ts` | `unreachable` | The default arm of forRoutingDirection, BaseRoutingDirectionStrategy.java:65: every constant of the enum has a case. |  |
| `src/alg/layered/p5edges/orthogonal/direction/NorthToSouthRoutingStrategy.ts` | `needs-evidence` | A dummy segment, a straight edge and a split partner. #156 holds oracle rows that reach all three. | #156 |
| `src/alg/layered/p5edges/orthogonal/direction/SouthToNorthRoutingStrategy.ts` | `needs-evidence` | A dummy segment, a straight edge and a split partner. #156 holds oracle rows that reach all three. | #156 |
| `src/alg/layered/p5edges/splines/SplineEdgeRouterSegments.ts` | `unreachable` | The assert-false arm for a third side, SplineEdgeRouter.java:582, and a remove() that finds nothing, SplineEdgeRouter.java:401 and :448: the edge was added in the same iteration. |  |

## alg/layered: model order and cycle breaking (6)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/layered/intermediate/SortByInputModelProcessor.ts` | `needs-evidence` | insertionSortPort, a public method that nothing calls. | #228 |
| `src/alg/layered/intermediate/preserveorder/ModelOrderNodeComparatorHelperDummies.ts` | `unreachable` | A dummy that meets its own source or target node, ModelOrderNodeComparator.java:345 and :350 (proof in plans/layered-crossing-min/unreached.md), and the false arm of ModelOrderNodeComparator.java:456. Reachable: dummies with one reference node, see #156. |  |
| `src/alg/layered/intermediate/preserveorder/ModelOrderNodeComparatorPreviousLayer.ts` | `unreachable` | The assert-false tail of the comparison by the previous layer, ModelOrderNodeComparator.java:189-201, and its fall-through, ModelOrderNodeComparator.java:216: both nodes connect to that layer. |  |
| `src/alg/layered/intermediate/preserveorder/ModelOrderNodeComparatorState.ts` | `needs-evidence` | A port-local default of the compare field, which the comparator's constructor overwrites. | #228 |
| `src/alg/layered/intermediate/preserveorder/ModelOrderPortComparatorIncoming.ts` | `unreachable` | No port found on the same node (ModelOrderPortComparator.java:160) and a zero from checkReferenceLayer (ModelOrderPortComparator.java:423, 'Should never happen'). Reachable: two ports not both EAST (:185), see #156. |  |
| `src/alg/layered/p1cycles/SCCModelOrderCycleBreaker.ts` | `needs-evidence` | findNodes and findMaximum of the base class, which both subclasses override. A test needs a subclass that keeps them. | #228 |

## alg/layered: self-loops (8)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/layered/intermediate/loops/ordering/PortRestorerAddMode.ts` | `needs-evidence` | The methods that the Java compiler gives an enum: values, valueOf (found and not found), ordinal, name, toString and compareTo. | #226 |
| `src/alg/layered/intermediate/loops/ordering/PortRestorerPortList.ts` | `unreachable` | A port of a dummy that belongs to another port or has no edge, PortRestorer.java:476 and :478: each dummy is made for one port with edges, NorthSouthPortPreprocessor.java:481, :564 and :587. |  |
| `src/alg/layered/intermediate/loops/ordering/PortRestorerPortSideArea.ts` | `needs-evidence` | The methods that the Java compiler gives an enum: valueOf (found and not found), ordinal, name, toString and compareTo. | #226 |
| `src/alg/layered/intermediate/loops/ordering/PortSideAssigner.ts` | `unreachable` | The assert-false default, PortSideAssigner.java:55-56 (all constants have a case), and the false arm of PortSideAssigner.java:98, the negation of the test at :94. |  |
| `src/alg/layered/intermediate/loops/ordering/PortSideAssignerTarget.ts` | `needs-evidence` | The methods that the Java compiler gives an enum: valueOf (found and not found), ordinal, name, toString and compareTo. | #226 |
| `src/alg/layered/intermediate/loops/routing/LabelPlacer.ts` | `unreachable` | The assert-false defaults and else arms, LabelPlacer.java:126, :174, :249, :286, :360 and :399, and the equal arm of LabelPlacer.java:191: loops share no port. Reachable by a direct call: a null alignment. |  |
| `src/alg/layered/intermediate/loops/routing/OrthogonalSelfLoopRouterEdgeRoutingDirection.ts` | `needs-evidence` | The methods that the Java compiler gives an enum: name and toString. | #226 |
| `src/alg/layered/intermediate/loops/routing/SplineSelfLoopRouter.ts` | `unreachable` | The null guard for the unboxing at SplineSelfLoopRouter.java:46: SPACING_EDGE_LABEL has a non-null default. |  |

## alg/layered: the rest (22)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/layered/DebugUtil.ts` | `unreachable` | Private constructor, DebugUtil.java:31. |  |
| `src/alg/layered/JsonDebugUtil.ts` | `unreachable` | Private constructor, JsonDebugUtil.java:51. |  |
| `src/alg/layered/graph/LGraphAdapters.ts` | `unreachable` | Private constructor, LGraphAdapters.java:51. |  |
| `src/alg/layered/options/InternalProperties.ts` | `unreachable` | Private constructor, InternalProperties.java:503. |  |
| `src/alg/layered/options/LayeredSpacings.ts` | `unreachable` | Private constructor, LayeredSpacings.java:44. |  |
| `src/alg/layered/p3order/counting/CrossMinUtil.ts` | `unreachable` | Private constructor, CrossMinUtil.java:32. |  |
| `src/alg/layered/DotDebugUtil.ts` | `unreachable` | Private constructor, DotDebugUtil.java:41; a null designation, DotDebugUtil.java:179 and :184, which LNode.java:545 excludes; an empty option list, DotDebugUtil.java:212. Open: an origin that is no node (:191). |  |
| `src/alg/layered/JsonDebugUtilGraph.ts` | `unreachable` | A null designation, JsonDebugUtil.java:630 and JsonDebugUtil.java:636, which LNode.java:545 excludes. Open: an origin that is no node (:643). |  |
| `src/alg/layered/graph/transform/ElkGraphLayoutTransferrerNonMutating.ts` | `needs-evidence` | Spline routing, an edge without a target element, external ports, computed padding, included port labels and a fixed graph size in the non-mutating transfer. The null junction points are unreachable. | #228 |
| `src/alg/layered/intermediate/EndLabelPreprocessorPlacement.ts` | `unreachable` | The assert-false defaults, EndLabelPreprocessor.java:408 and :482 (the callers pass four constants, EndLabelPreprocessor.java:258-262), and a port without a side, EndLabelPreprocessor.java:278. |  |
| `src/alg/layered/intermediate/HypernodesProcessor.ts` | `unreachable` | A port without a side, HypernodesProcessor.java:57 (PortSideProcessor.java:103-106 sets one), and null junction points, HypernodesProcessor.java:177. Open: top and bottom ports, and two bend-point arms. |  |
| `src/alg/layered/intermediate/LabelDummySwitcherSupport.ts` | `unreachable` | next() on an empty list, LabelDummySwitcher.java:386-387 and :569-572: LongEdgeSplitter.java:159 and :165 give every label and long-edge dummy one edge in and one out. |  |
| `src/alg/layered/intermediate/LayerConstraintPostprocessor.ts` | `unreachable` | The assert-false default, LayerConstraintPostprocessor.java:197, and a neighbour that is no label dummy, LayerConstraintPostprocessor.java:172: the checks at :128 and :134 have thrown. |  |
| `src/alg/layered/intermediate/LongEdgeJoiner.ts` | `unreachable` | The null arms of LongEdgeJoiner.java:164 and LongEdgeJoiner.java:165: JUNCTION_POINTS has a non-null default, returned by MapPropertyHolder.java:67-73. |  |
| `src/alg/layered/intermediate/NorthSouthPortPreprocessorDummies.ts` | `unreachable` | createOldApproachDummies and its call, NorthSouthPortPreprocessor.java:481: dead behind the constant USE_NEW_APPROACH = true, NorthSouthPortPreprocessor.java:148. |  |
| `src/alg/layered/intermediate/PortSideProcessor.ts` | `unreachable` | The port-dummy arm of PortSideProcessor.java:101: CompoundGraphPreprocessor.java:133-137 sets PORT_DUMMY together with FIXED_SIDE and a side, so PortSideProcessor.java:81 skips such a port. |  |
| `src/alg/layered/intermediate/SelfLoopPortRestorer.ts` | `unreachable` | The assert-false arm of the switch at SelfLoopPortRestorer.java:65: SelfLoopPreProcessor.java:103-105 hides no ports when their order is fixed. |  |
| `src/alg/layered/intermediate/wrapping/BreakingPointRemover.ts` | `unreachable` | The null arms of BreakingPointRemover.java:166 and BreakingPointRemover.java:188: JUNCTION_POINTS has a non-null default, returned by MapPropertyHolder.java:67-73. |  |
| `src/alg/layered/intermediate/wrapping/CuttingUtils.ts` | `unreachable` | Private constructor, CuttingUtils.java:39. Reachable by a direct call: a layer index out of bounds. |  |
| `src/alg/layered/options/LayeredSpacingsLayeredSpacingsBuilder.ts` | `unreachable` | The messages of two static asserts on a constant, LayeredSpacings.java:85 and LayeredSpacings.java:87-88: the default base spacing is neither null nor zero. |  |
| `src/alg/layered/p3order/MedianHeuristic.ts` | `unreachable` | A free node in the fixed layer, MedianHeuristic.java:131 and :144, and a null weight in the comparator, which the tests at MedianHeuristic.java:189 and :192 exclude. |  |
| `src/alg/layered/p4nodes/LinearSegmentsNodePlacer.ts` | `unreachable` | The zero arm of LinearSegmentsNodePlacer.java:540: the count was incremented at LinearSegmentsNodePlacer.java:535. |  |

## alg/mrtree (2)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/mrtree/options/InternalProperties.ts` | `unreachable` | Private constructor, InternalProperties.java:135. |  |
| `src/alg/mrtree/intermediate/GraphBoundsProcessor.ts` | `unreachable` | The empty-stream arm of max() at GraphBoundsProcessor.java:39: for an empty graph the min() at GraphBoundsProcessor.java:35 has already thrown. |  |

## alg/radial (8)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/radial/InternalProperties.ts` | `needs-evidence` | A private constructor that InternalProperties.java does not have: the Java class keeps its implicit public one. | #231 |
| `src/alg/radial/RadialLayoutPhases.ts` | `unreachable` | The default arm of create(), RadialLayoutPhases.java:41: every constant of the enum has a case. |  |
| `src/alg/radial/intermediate/IntermediateProcessorStrategy.ts` | `unreachable` | The default arm of create(), IntermediateProcessorStrategy.java:59: every constant of the enum has a case. |  |
| `src/alg/radial/intermediate/overlaps/RadiusExtensionOverlapRemoval.ts` | `unreachable` | The empty-list arm of RadiusExtensionOverlapRemoval.java:73: the guard at RadiusExtensionOverlapRemoval.java:58 has excluded an empty list. |  |
| `src/alg/radial/options/AnnulusWedgeCriteria.ts` | `unreachable` | The default arm of create(), AnnulusWedgeCriteria.java:47: every constant of the enum has a case. |  |
| `src/alg/radial/options/OverlapRemovalStrategy.ts` | `unreachable` | The default arm of create(), OverlapRemovalStrategy.java:37: every constant of the enum has a case. |  |
| `src/alg/radial/options/RadialTranslationStrategy.ts` | `unreachable` | The default arm of create(), RadialTranslationStrategy.java:52: every constant of the enum has a case. |  |
| `src/alg/radial/options/SortingStrategy.ts` | `unreachable` | The default arm of create(), SortingStrategy.java:47: every constant of the enum has a case. |  |

## alg/rectpacking (5)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/rectpacking/p1widthapproximation/Calculations.ts` | `unreachable` | Private constructor, Calculations.java:30. |  |
| `src/alg/rectpacking/p3whitespaceelimination/RectangleExpansion.ts` | `unreachable` | Private constructor, RectangleExpansion.java:30. |  |
| `src/alg/rectpacking/intermediate/IntermediateProcessorStrategy.ts` | `unreachable` | The default arm of create(), IntermediateProcessorStrategy.java:61: every constant of the enum has a case. |  |
| `src/alg/rectpacking/p2packing/InitialPlacement.ts` | `unreachable` | Private constructor, InitialPlacement.java:34. The index guard of get(0) (a row always holds a block, InitialPlacement.java:59) and the null parent of a child of the graph, InitialPlacement.java:72. |  |
| `src/alg/rectpacking/p2packing/SimplePlacement.ts` | `unreachable` | The null arm of SimplePlacement.java:69: InitialPlacement.place (SimplePlacement.java:66) never returns null. |  |

## alg/spore (1)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/spore/options/SporeOverlapRemovalOptions.ts` | `needs-evidence` | destroy() and the getters of three generated options (PADDING, SPACING_NODE_NODE, RANDOM_SEED) that no test reads. | #231 |

## alg/topdownpacking (2)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/alg/topdownpacking/NodeArrangementStrategy.ts` | `unreachable` | The default arm of create(), NodeArrangementStrategy.java:38: every constant of the enum has a case. |  |
| `src/alg/topdownpacking/WhitespaceEliminationStrategy.ts` | `unreachable` | The default arm of create(), WhitespaceEliminationStrategy.java:40: every constant of the enum has a case. |  |

## core (17)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/core/debug/grandom/generators/BlindTextGenerator.ts` | `unreachable` | Private constructor, BlindTextGenerator.java:37. |  |
| `src/core/util/ElkSpacings.ts` | `unreachable` | Private constructor, ElkSpacings.java:42. |  |
| `src/core/util/adapters/ElkGraphAdapters.ts` | `unreachable` | Private constructor, ElkGraphAdapters.java:55. |  |
| `src/core/comments/AbstractNormalizedMatcher.ts` | `unreachable` | The assert-false default of the normalization switch, AbstractNormalizedMatcher.java:126-127: both constants have a case. |  |
| `src/core/comments/DistanceMatcher.ts` | `needs-evidence` | touchingDistance for bounds that overlap vertically and touch, or do not overlap at all. | #231 |
| `src/core/debug/grandom/GRandomText.ts` | `needs-evidence` | The fallback position of a diagnostic whose feature has no recorded position (port-local). | #230 |
| `src/core/debug/grandom/generators/RandomGraphGenerator.ts` | `needs-evidence` | An empty parent and fewer than two levels in cross-hierarchy generation, the iteration limit, and four port-local null fallbacks. | #230 |
| `src/core/debug/grandom/generators/RandomGraphGeneratorAnte.ts` | `needs-evidence` | The edge comparators and their sort, the walk over non-node vertices, and the arm of a child that gets no hierarchy. | #230 |
| `src/core/debug/grandom/generators/RandomGraphGeneratorConnect.ts` | `needs-evidence` | Removing a node end that the edge already has (sources and targets), the port-local null fallbacks, and the target that is neither node nor port. | #230 |
| `src/core/debug/grandom/generators/RandomGraphGeneratorRewire.ts` | `unreachable` | The neither-node-nor-port arms of moveSource and moveTarget, RandomGraphGenerator.java:1365, :1380, :1392 and :1402: ElkConnectableShape has only these two kinds. |  |
| `src/core/debug/grandom/parser/GRandomParser.ts` | `needs-evidence` | The lexer error without an invalid token, and the rethrow of a failure that is not a syntax failure (port-local). | #230 |
| `src/core/math/CubicSplineInterpolator.ts` | `needs-evidence` | calculateClosedBezierSpline with an even number of points, and the two index guards of the coefficient tables. | #231 |
| `src/core/math/ElkMathBezier.ts` | `needs-evidence` | approximateBezierSpline with two points left, the distance at the curve's end, the depth limit of findRoots, and the signs of the control-point distances. | #231 |
| `src/core/options/FixedLayouterOptions.ts` | `needs-evidence` | destroy() of the generated provider factory. | #231 |
| `src/core/util/ElkSpacingsElkCoreSpacingsBuilder.ts` | `unreachable` | The messages of two static asserts on a constant, ElkSpacings.java:78 and ElkSpacings.java:80-81: the default base spacing is neither null nor zero. |  |
| `src/core/util/IElkProgressMonitor.ts` | `needs-evidence` | UNKNOWN_WORK: every import of the module is a type import, so the constant never runs. | #231 |
| `src/core/util/adapters/ElkGraphAdaptersAbstractElkGraphElementAdapter.ts` | `unreachable` | The null arms of ElkGraphAdapters.java:166 and ElkGraphAdapters.java:179: PADDING and MARGINS have non-null defaults. |  |

## graph and xtext (16)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts` | `needs-evidence` | The constructor. The Java one is protected and throws an AssertionError, which the port does not yet do. | #180 |
| `src/graph/json/text/ElkGraphJsonText.ts` | `needs-evidence` | The placeholder positions, logValidationFailure, a warning's severity, a diagnostic without a message, and a parse without a root. | #232 |
| `src/graph/json/text/conversion/NumberValueConverter.ts` | `needs-evidence` | The rethrow of an exception that is not a NumberFormatException (port-local). | #232 |
| `src/graph/text/ElkGraphText.ts` | `needs-evidence` | Two placeholder positions, and a parse without a root. | #232 |
| `src/graph/text/conversion/NumberValueConverter.ts` | `needs-evidence` | The rethrow of an exception that is not a NumberFormatException (port-local). | #232 |
| `src/graph/text/linking/ElkGraphReferences.ts` | `needs-evidence` | The list accessors of outgoingEdges, incomingEdges and incomingSections. | #232 |
| `src/xtext/conversion/impl/INTValueConverter.ts` | `needs-evidence` | The rethrow of an exception that is not a NumberFormatException (port-local). | #232 |
| `src/xtext/conversion/impl/STRINGValueConverter.Implementation.ts` | `needs-evidence` | A string that ends in a backslash: the invalid escape at the end, first and repeated. | #232 |
| `src/xtext/formatting2/preferences/IntegerKey.ts` | `needs-evidence` | The rethrow of an exception that is not a NumberFormatException (port-local). | #232 |
| `src/xtext/formatting2/regionaccess/internal/AbstractHiddenRegion.ts` | `needs-evidence` | getPreviousHiddenRegion of the first region. | #232 |
| `src/xtext/formatting2/regionaccess/internal/SemanticRegionMatcher.ts` | `needs-evidence` | The list result when a region matches. | #232 |
| `src/xtext/formatting2/regionaccess/internal/StringSemanticRegion.ts` | `needs-evidence` | The next and the previous region when the hidden region is null. | #232 |
| `src/xtext/formatting2/regionaccess/internal/TextRegionRewriter.ts` | `needs-evidence` | A last replacement that ends past the text. | #232 |
| `src/xtext/linking/lazy/ILazyLinkingResource.ts` | `needs-evidence` | An object without eResource(). | #232 |
| `src/xtext/linking/lazy/LazyLinkingResourceBase.ts` | `needs-evidence` | getLazyProxyInformationList(). | #232 |
| `src/xtext/linking/lazy/LazyLinkingResourceDiagnosticContext.ts` | `needs-evidence` | getContext(). | #232 |

## src/layout.ts (1)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `src/layout.ts` | `needs-evidence` | Extra layout options together with a graph given as a JSON string (port-local API). | #233 |

## tools/melk (6)

| File | Reason | Note | Follow-up |
| --- | --- | --- | --- |
| `tools/melk/generate.ts` | `needs-evidence` | Running the module as a script, a run without arguments, and a thrown value that is not an Error. No Java counterpart. | #233 |
| `tools/melk/model-algorithms.ts` | `needs-evidence` | An unresolved supported option, a source path without a bundle, and an algorithm whose label is blank. No Java counterpart. | #233 |
| `tools/melk/model-index.ts` | `needs-evidence` | Two lookups from a .melk file without a package name. No Java counterpart. | #233 |
| `tools/melk/model-option.ts` | `needs-evidence` | An option without targets, and an option whose label is blank. No Java counterpart. | #233 |
| `tools/melk/model-ported.ts` | `needs-evidence` | A field that is not a number, a value of a class without an encoding, and a KVectorChain. No Java counterpart. | #233 |
| `tools/melk/model.ts` | `needs-evidence` | An unresolved option, a file without options, and a category whose label is blank. No Java counterpart. | #233 |
