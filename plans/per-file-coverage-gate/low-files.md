<!-- SPDX-License-Identifier: EPL-2.0 -->

# The 151 files below 90% (planning evidence for T2)

Measured on `81cf06b9` in a clean clone (no sweep caches, no oracle, no models), full suite. 151 of 1,481 files are below 90%
on at least one metric: lines 34, statements 36, branches 89, functions 74. The issue counted 146 of 1,422 on `55a11710`.

Percentages are lines / statements / branches / functions. Items come from `cobertura-coverage.xml`, so a branch is only a line
number here. For the arm, record `--coverage.reporter=json` and read `coverage-final.json` (T2). Line numbers are of `81cf06b9`.

33 files lack only their constructor. They were not checked one by one at planning; a search of the Java
found private constructors for most of them (for example `BowyerWatsonTriangulation.java:38`, `LabelPlacer.java:32`).

## alg/common (22)

Only an uncalled constructor (18): `src/alg/common/BowyerWatsonTriangulation.ts`, `src/alg/common/compaction/DebugUtil.ts`, `src/alg/common/compaction/oned/CompareFuzzy.ts`, `src/alg/common/nodespacing/NodeDimensionCalculation.ts`, `src/alg/common/nodespacing/NodeLabelAndSizeCalculator.ts`, `src/alg/common/nodespacing/internal/algorithm/CellSystemConfigurator.ts`, `src/alg/common/nodespacing/internal/algorithm/InsidePortLabelCellCreator.ts`, `src/alg/common/nodespacing/internal/algorithm/LabelPlacer.ts`, `src/alg/common/nodespacing/internal/algorithm/NodeLabelCellCreator.ts`, `src/alg/common/nodespacing/internal/algorithm/NodeSizeCalculator.ts`, `src/alg/common/nodespacing/internal/algorithm/PortContextCreator.ts`, `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculator.ts`, `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorConstrainedInside.ts`, `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorConstrainedOutside.ts`, `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorSimpleOutside.ts`, `src/alg/common/polyomino/ProfileFill.ts`, `src/alg/common/spore/InternalProperties.ts`, `src/alg/common/utils/Utils.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/common/NaiveMinST.ts` | 95.74 / 95.83 / 88.23 / 88.88 | constructor:54 | 34, 170 | 33, 169 |
| `src/alg/common/compaction/oned/OneDimensionalCompactorConstraints.ts` | 100 / 100 / 50 / 100 | — | — | 28 |
| `src/alg/common/compaction/oned/OneDimensionalCompactorDirections.ts` | 92.3 / 92.3 / 77.77 / 100 | — | 45, 68, 93, 116, 141, 180 | 23, 50, 73, 98, 121, 158 |
| `src/alg/common/nodespacing/internal/algorithm/PortLabelPlacementCalculatorSimpleInside.ts` | 96.87 / 95.38 / 96.55 / 81.81 | constructor:34, anonymous_10:238 | 238, 241 | 224 |

## alg/disco (1)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/disco/transform/OffsetApplier.ts` | 100 / 100 / 75 / 100 | — | — | 40 |

## alg/graphviz (6)

Only an uncalled constructor (1): `src/alg/graphviz/dot/transform/Attributes.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/graphviz/dot/dot/Attribute.ts` | 100 / 100 / 80 / 100 | — | — | 77, 79 |
| `src/alg/graphviz/dot/dot/Port.ts` | 100 / 100 / 80 / 100 | — | — | 86, 88 |
| `src/alg/graphviz/dot/parser/GraphvizDotAssignment.ts` | 100 / 100 / 84.61 / 100 | — | — | 38, 39, 61, 69 |
| `src/alg/graphviz/dot/parser/GraphvizDotParser.ts` | 97.26 / 97.71 / 88.4 / 100 | — | 96, 111, 208, 267, 384, 404 | 220, 264, 279, 312, 316, 319, 336, 465 |
| `src/alg/graphviz/dot/transform/DotImporterTransform.ts` | 100 / 96.87 / 88.23 / 100 | — | — | 137, 151 |

## alg/layered: compaction and components (23)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/layered/compaction/oned/CGroup.ts` | 95.23 / 95.23 / 66.66 / 100 | — | 67 | 66, 81 |
| `src/alg/layered/compaction/oned/CNode.ts` | 66.66 / 66.66 / 0 / 50 | getDebugSVG:91, toString:104 | 92, 93, 94, 98, 101, 106 | — |
| `src/alg/layered/compaction/oned/CompareFuzzy.ts` | 57.14 / 57.14 / 100 / 83.33 | constructor:16 | 19, 31, 35 | — |
| `src/alg/layered/compaction/oned/OneDimensionalCompactor.ts` | 89.33 / 88.15 / 69.23 / 85.71 | anonymous_1:69, setCompactionAlgorithm:100, drawHitboxes:326 | 101, 102, 121, 126, 179, 185, 327, 328 | 120, 125, 178, 184 |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorConstraints.ts` | 100 / 100 / 50 / 100 | — | — | 27 |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorDebug.ts` | 4.76 / 4.76 / 100 / 0 | determineViewBox:18, drawHitboxes:37 | 19, 20, 21, 22, 23, 24, 25, 27, 39, 41, 44, 46, 47, 51, 58, 60, 63, 64, 72, 74 | — |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorDirections.ts` | 92.3 / 92.3 / 77.77 / 100 | — | 45, 68, 93, 116, 141, 180 | 23, 50, 73, 98, 121, 158 |
| `src/alg/layered/compaction/oned/OneDimensionalCompactorTransforms.ts` | 96 / 96 / 83.33 / 100 | — | 54 | 53 |
| `src/alg/layered/compaction/oned/Quadruplet.ts` | 50 / 50 / 42.85 / 75 | setDirection:44 | 28, 40, 45, 47, 48, 50, 51, 53, 54, 56, 57, 59, 80 | 25, 37, 45, 70 |
| `src/alg/layered/compaction/oned/algs/ScanlineConstraintCalculator.ts` | 76 / 76 / 43.18 / 77.77 | spacesFirstSide:134, spacesSecondSide:142 | 95, 101, 102, 104, 105, 114, 120, 121, 123, 124, 135, 143 | 77, 94, 100, 101, 104, 113, 119, 120, 123 |
| `src/alg/layered/compaction/oned/algs/ScanlineConstraintCalculatorTreeSet.ts` | 89.65 / 89.65 / 87.5 / 81.81 | floor:47, ceiling:53 | 48, 49, 54 | 49 |
| `src/alg/layered/compaction/recthull/Point.ts` | 70 / 70 / 83.33 / 80 | hashCode:65 | 54, 57, 66, 67, 68, 70 | 53, 56 |
| `src/alg/layered/compaction/recthull/PointQuadrant.ts` | 70 / 66.66 / 90.9 / 75 | anonymous_3:39, name:86, compareTo:94 | 39, 40, 41, 45, 87, 95 | 40 |
| `src/alg/layered/compaction/recthull/Scanline.ts` | 100 / 100 / 50 / 100 | — | — | 38 |
| `src/alg/layered/components/AbstractGraphPlacer.ts` | 100 / 100 / 50 / 100 | — | — | 50, 88 |
| `src/alg/layered/components/ComponentsCompactor.ts` | 99.37 / 99.37 / 89.47 / 100 | — | 294 | 170, 223, 291, 386 |
| `src/alg/layered/components/ComponentsCompactorInternalConnectedComponents.ts` | 60 / 60 / 100 / 33.33 | anonymous_0:17, isContainsExternalExtensions:25 | 18, 26 | — |
| `src/alg/layered/components/ComponentsCompactorInternalExternalExtension.ts` | 83.33 / 83.33 / 100 / 60 | getRepresentor:51, getParent:55 | 52, 56 | — |
| `src/alg/layered/components/ComponentsCompactorInternalUnionExternalExtension.ts` | 83.33 / 83.33 / 100 / 80 | getParent:33 | 34 | — |
| `src/alg/layered/components/ComponentsCompactorPortSides.ts` | 88.88 / 88.88 / 87.5 / 100 | — | 21 | 18 |
| `src/alg/layered/intermediate/compaction/EdgeAwareScanlineConstraintCalculation.ts` | 97.93 / 98.07 / 89.18 / 100 | — | 48, 189 | 40, 184, 223, 250 |
| `src/alg/layered/intermediate/compaction/LGraphToCGraphTransformerSplines.ts` | 95.45 / 95.58 / 87.5 / 100 | — | 58, 97, 105 | 57, 73, 76, 96 |
| `src/alg/layered/intermediate/compaction/VerticalSegment.ts` | 88.88 / 88.88 / 92.85 / 80 | toString:148 | 149, 150, 151, 152, 153, 154 | 71 |

## alg/layered: edge routing (5)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/layered/p5edges/orthogonal/HyperEdgeCycleDetector.ts` | 98.96 / 97.97 / 100 / 87.5 | constructor:31, anonymous_1:32 | 32 | — |
| `src/alg/layered/p5edges/orthogonal/direction/BaseRoutingDirectionStrategyForRoutingDirection.ts` | 80 / 80 / 75 / 100 | — | 28 | 20 |
| `src/alg/layered/p5edges/orthogonal/direction/NorthToSouthRoutingStrategy.ts` | 69.69 / 69.69 / 62.5 / 100 | — | 39, 79, 81, 82, 83, 86, 87, 89, 90, 91 | 38, 58, 78 |
| `src/alg/layered/p5edges/orthogonal/direction/SouthToNorthRoutingStrategy.ts` | 69.69 / 69.69 / 62.5 / 100 | — | 39, 79, 81, 82, 83, 86, 87, 89, 90, 91 | 38, 58, 78 |
| `src/alg/layered/p5edges/splines/SplineEdgeRouterSegments.ts` | 97.41 / 97.43 / 96.77 / 88.88 | anonymous_13:339, anonymous_14:340 | 339, 340, 341 | 102, 336 |

## alg/layered: model order and cycle breaking (6)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/layered/intermediate/SortByInputModelProcessor.ts` | 88.05 / 87.5 / 92.85 / 100 | — | 186, 187, 188, 189, 190, 191, 193, 195 | 189 |
| `src/alg/layered/intermediate/preserveorder/ModelOrderNodeComparatorHelperDummies.ts` | 88.63 / 88.63 / 83.33 / 100 | — | 58, 59, 63, 64, 173, 174, 178, 180, 182, 237 | 57, 62, 120, 172, 175, 178 |
| `src/alg/layered/intermediate/preserveorder/ModelOrderNodeComparatorPreviousLayer.ts` | 87.14 / 85.91 / 94 / 87.5 | anonymous_5:142 | 114, 142, 145, 146, 147, 148, 149, 152, 153 | 53, 147 |
| `src/alg/layered/intermediate/preserveorder/ModelOrderNodeComparatorState.ts` | 90 / 81.81 / 100 / 50 | anonymous_0:56 | 56 | — |
| `src/alg/layered/intermediate/preserveorder/ModelOrderPortComparatorIncoming.ts` | 95.34 / 95.34 / 88.23 / 100 | — | 131, 164 | 69, 76, 156, 157 |
| `src/alg/layered/p1cycles/SCCModelOrderCycleBreaker.ts` | 59.09 / 57.77 / 16.66 / 66.66 | findNodes:137, findMaximum:151 | 139, 140, 141, 143, 144, 152, 153, 154, 155, 159, 161, 163, 164, 169, 172, 173, 174, 178 | 143, 161, 164, 169, 172 |

## alg/layered: self-loops (8)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/layered/intermediate/loops/ordering/PortRestorerAddMode.ts` | 35.71 / 33.33 / 0 / 37.5 | anonymous_3:30, ordinal:39, name:43, toString:47, compareTo:51 | 25, 30, 31, 32, 36, 40, 44, 48, 52 | 31 |
| `src/alg/layered/intermediate/loops/ordering/PortRestorerPortList.ts` | 100 / 100 / 88.88 / 100 | — | — | 175, 177 |
| `src/alg/layered/intermediate/loops/ordering/PortRestorerPortSideArea.ts` | 46.66 / 43.75 / 0 / 37.5 | anonymous_3:31, ordinal:40, name:44, toString:48, compareTo:52 | 31, 32, 33, 37, 41, 45, 49, 53 | 32 |
| `src/alg/layered/intermediate/loops/ordering/PortSideAssigner.ts` | 97.87 / 96.42 / 85.71 / 92.3 | anonymous_2:43 | 43 | 29, 87 |
| `src/alg/layered/intermediate/loops/ordering/PortSideAssignerTarget.ts` | 80.48 / 78.57 / 0 / 81.48 | anonymous_19:92, ordinal:116, name:120, toString:124, compareTo:128 | 92, 93, 94, 98, 117, 121, 125, 129 | 93 |
| `src/alg/layered/intermediate/loops/routing/LabelPlacer.ts` | 92.9 / 89.63 / 90.8 / 77.77 | anonymous_5:122, anonymous_8:174, anonymous_15:256, anonymous_17:291, anonymous_23:382, anonymous_25:420 | 122, 123, 174, 175, 256, 291, 382, 383, 420, 421, 429 | 17, 103, 154, 253, 282, 360, 402, 428 |
| `src/alg/layered/intermediate/loops/routing/OrthogonalSelfLoopRouterEdgeRoutingDirection.ts` | 60 / 60 / 100 / 33.33 | name:22, toString:26 | 23, 27 | — |
| `src/alg/layered/intermediate/loops/routing/SplineSelfLoopRouter.ts` | 95.83 / 96.15 / 75 / 100 | — | 39 | 38 |

## alg/layered: the rest (22)

Only an uncalled constructor (6): `src/alg/layered/DebugUtil.ts`, `src/alg/layered/JsonDebugUtil.ts`, `src/alg/layered/graph/LGraphAdapters.ts`, `src/alg/layered/options/InternalProperties.ts`, `src/alg/layered/options/LayeredSpacings.ts`, `src/alg/layered/p3order/counting/CrossMinUtil.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/layered/DotDebugUtil.ts` | 98.52 / 98.55 / 75 / 87.5 | constructor:22 | 207 | 165, 199, 204, 211 |
| `src/alg/layered/JsonDebugUtilGraph.ts` | 100 / 100 / 86.36 / 100 | — | — | 182, 188, 191 |
| `src/alg/layered/graph/transform/ElkGraphLayoutTransferrerNonMutating.ts` | 90.22 / 90.22 / 78.84 / 100 | — | 188, 206, 240, 308, 318, 319, 320, 321, 322, 335, 339, 340, 341 | 184, 205, 238, 298, 307, 317, 331, 335 |
| `src/alg/layered/intermediate/EndLabelPreprocessorPlacement.ts` | 93.9 / 91.95 / 91.42 / 87.5 | anonymous_5:65, anonymous_7:90 | 65, 66, 90, 91, 228 | 54, 79, 214 |
| `src/alg/layered/intermediate/HypernodesProcessor.ts` | 94.31 / 94.38 / 86 / 100 | — | 74, 75, 80, 81, 86 | 55, 72, 138, 204, 221 |
| `src/alg/layered/intermediate/LabelDummySwitcherSupport.ts` | 75 / 75 / 50 / 100 | — | 12 | 11 |
| `src/alg/layered/intermediate/LayerConstraintPostprocessor.ts` | 98.43 / 96.92 / 94.28 / 87.5 | anonymous_5:162 | 162 | 141, 151 |
| `src/alg/layered/intermediate/LongEdgeJoiner.ts` | 95.45 / 95.45 / 80 / 100 | — | 164, 165 | 162, 163 |
| `src/alg/layered/intermediate/NorthSouthPortPreprocessorDummies.ts` | 87.31 / 87.5 / 80 / 92.85 | createOldApproachDummies:153 | 148, 163, 164, 166, 167, 168, 172, 173, 177, 179, 180, 184, 185, 186, 189, 190, 191 | 138, 166, 172, 243 |
| `src/alg/layered/intermediate/PortSideProcessor.ts` | 95 / 95 / 87.5 / 100 | — | 71 | 70 |
| `src/alg/layered/intermediate/SelfLoopPortRestorer.ts` | 94.73 / 90 / 92.3 / 75 | anonymous_2:66 | 66 | 50 |
| `src/alg/layered/intermediate/wrapping/BreakingPointRemover.ts` | 98.55 / 98.59 / 75 / 100 | — | 160 | 115, 159 |
| `src/alg/layered/intermediate/wrapping/CuttingUtils.ts` | 98.36 / 98.38 / 90 / 85.71 | constructor:22 | 106 | 105 |
| `src/alg/layered/options/LayeredSpacingsLayeredSpacingsBuilder.ts` | 87.5 / 87.5 / 100 / 81.81 | anonymous_4:56, anonymous_6:66 | 57, 67 | — |
| `src/alg/layered/p3order/MedianHeuristic.ts` | 89.55 / 89.55 / 73.07 / 100 | — | 134, 147, 179, 180, 181, 182, 184 | 133, 146, 174, 179, 181 |
| `src/alg/layered/p4nodes/LinearSegmentsNodePlacer.ts` | 100 / 100 / 83.33 / 100 | — | — | 130 |

## alg/mrtree (2)

Only an uncalled constructor (1): `src/alg/mrtree/options/InternalProperties.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/mrtree/intermediate/GraphBoundsProcessor.ts` | 95.45 / 95.45 / 87.5 / 100 | — | 33 | 32 |

## alg/radial (8)

Only an uncalled constructor (1): `src/alg/radial/InternalProperties.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/radial/RadialLayoutPhases.ts` | 94.44 / 94.73 / 80 / 100 | — | 71 | 65 |
| `src/alg/radial/intermediate/IntermediateProcessorStrategy.ts` | 95.83 / 96 / 87.5 / 100 | — | 101 | 89 |
| `src/alg/radial/intermediate/overlaps/RadiusExtensionOverlapRemoval.ts` | 100 / 100 / 87.5 / 100 | — | — | 110 |
| `src/alg/radial/options/AnnulusWedgeCriteria.ts` | 94.44 / 94.73 / 80 / 100 | — | 71 | 65 |
| `src/alg/radial/options/OverlapRemovalStrategy.ts` | 93.75 / 94.11 / 75 / 100 | — | 63 | 59 |
| `src/alg/radial/options/RadialTranslationStrategy.ts` | 95.45 / 95.65 / 85.71 / 100 | — | 90 | 80 |
| `src/alg/radial/options/SortingStrategy.ts` | 95 / 95.23 / 83.33 / 100 | — | 76 | 68 |

## alg/rectpacking (5)

Only an uncalled constructor (2): `src/alg/rectpacking/p1widthapproximation/Calculations.ts`, `src/alg/rectpacking/p3whitespaceelimination/RectangleExpansion.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/rectpacking/intermediate/IntermediateProcessorStrategy.ts` | 95.45 / 95.65 / 85.71 / 100 | — | 109 | 97 |
| `src/alg/rectpacking/p2packing/InitialPlacement.ts` | 95.45 / 95.45 / 94.11 / 85.71 | constructor:37 | 11, 20 | 10, 19 |
| `src/alg/rectpacking/p2packing/SimplePlacement.ts` | 96.42 / 96.42 / 50 / 100 | — | 44 | 43 |

## alg/spore (1)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/spore/options/SporeOverlapRemovalOptions.ts` | 85.18 / 85.18 / 100 / 90.9 | destroy:26 | 27, 64, 81, 141 | — |

## alg/topdownpacking (2)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/alg/topdownpacking/NodeArrangementStrategy.ts` | 93.75 / 94.11 / 75 / 100 | — | 71 | 67 |
| `src/alg/topdownpacking/WhitespaceEliminationStrategy.ts` | 93.75 / 94.11 / 75 / 100 | — | 70 | 66 |

## core (17)

Only an uncalled constructor (3): `src/core/debug/grandom/generators/BlindTextGenerator.ts`, `src/core/util/ElkSpacings.ts`, `src/core/util/adapters/ElkGraphAdapters.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/core/comments/AbstractNormalizedMatcher.ts` | 94.44 / 91.89 / 96.77 / 87.5 | anonymous_5:77 | 77, 78 | 71 |
| `src/core/comments/DistanceMatcher.ts` | 95.38 / 95.38 / 82.69 / 100 | — | 196, 198, 199 | 191, 196, 198 |
| `src/core/debug/grandom/GRandomText.ts` | 100 / 100 / 75 / 100 | — | — | 33 |
| `src/core/debug/grandom/generators/RandomGraphGenerator.ts` | 100 / 100 / 87.5 / 100 | — | — | 226, 275, 290, 291, 292 |
| `src/core/debug/grandom/generators/RandomGraphGeneratorAnte.ts` | 89.71 / 89.74 / 73.68 / 75 | compareId:32, compare:42, compare_2:53, anonymous_4:63 | 33, 43, 54, 156, 157, 158, 159, 160, 217, 218, 225 | 33, 43, 54, 194, 199, 237 |
| `src/core/debug/grandom/generators/RandomGraphGeneratorConnect.ts` | 98.31 / 98.36 / 88.6 / 100 | — | 81, 92 | 80, 91, 193, 292, 298, 315, 316, 375, 423 |
| `src/core/debug/grandom/generators/RandomGraphGeneratorRewire.ts` | 100 / 100 / 89.47 / 100 | — | — | 49, 76, 97, 106 |
| `src/core/debug/grandom/parser/GRandomParser.ts` | 99.2 / 99.33 / 86.66 / 100 | — | 299 | 298 |
| `src/core/math/CubicSplineInterpolator.ts` | 97.29 / 97.53 / 75 / 100 | — | 46, 50 | 45, 49, 77, 87 |
| `src/core/math/ElkMathBezier.ts` | 96.61 / 96.98 / 75.67 / 100 | — | 98, 150, 226, 227, 325, 340 | 96, 141, 149, 219, 225, 321, 324, 339, 342 |
| `src/core/options/FixedLayouterOptions.ts` | 95 / 95 / 100 / 88.88 | destroy:28 | 29 | — |
| `src/core/util/ElkSpacingsElkCoreSpacingsBuilder.ts` | 87.5 / 87.5 / 100 / 81.81 | anonymous_4:51, anonymous_6:61 | 52, 62 | — |
| `src/core/util/IElkProgressMonitor.ts` | 0 / 0 / 100 / 100 | — | 7 | — |
| `src/core/util/adapters/ElkGraphAdaptersAbstractElkGraphElementAdapter.ts` | 92.85 / 92.85 / 66.66 / 100 | — | 82, 95 | 81, 94 |

## graph and xtext (16)

Only an uncalled constructor (1): `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts`.

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/graph/json/text/ElkGraphJsonText.ts` | 92.5 / 90.69 / 85 / 80 | anonymous_5:101, anonymous_7:106, anonymous_8:107, logValidationFailure:142 | 106, 107, 143 | 186 |
| `src/graph/json/text/conversion/NumberValueConverter.ts` | 92.3 / 92.3 / 87.5 / 100 | — | 44 | 41 |
| `src/graph/text/ElkGraphText.ts` | 97.72 / 95.74 / 83.33 / 89.47 | anonymous_6:134, anonymous_8:139 | 139 | 210 |
| `src/graph/text/conversion/NumberValueConverter.ts` | 92.3 / 92.3 / 87.5 / 100 | — | 44 | 41 |
| `src/graph/text/linking/ElkGraphReferences.ts` | 93.33 / 94.23 / 100 / 87.5 | anonymous_9:118, anonymous_10:119, anonymous_14:123 | 118, 119, 123 | — |
| `src/xtext/conversion/impl/INTValueConverter.ts` | 92.3 / 92.3 / 85.71 / 100 | — | 46 | 43 |
| `src/xtext/conversion/impl/STRINGValueConverter.Implementation.ts` | 91.07 / 91.22 / 86.95 / 100 | — | 110, 111, 112, 113, 115 | 109, 110 |
| `src/xtext/formatting2/preferences/IntegerKey.ts` | 90.9 / 90.9 / 83.33 / 100 | — | 29 | 24 |
| `src/xtext/formatting2/regionaccess/internal/AbstractHiddenRegion.ts` | 100 / 100 / 83.33 / 100 | — | — | 59 |
| `src/xtext/formatting2/regionaccess/internal/SemanticRegionMatcher.ts` | 100 / 100 / 75 / 100 | — | — | 20 |
| `src/xtext/formatting2/regionaccess/internal/StringSemanticRegion.ts` | 100 / 100 / 66.66 / 100 | — | — | 68, 80 |
| `src/xtext/formatting2/regionaccess/internal/TextRegionRewriter.ts` | 100 / 100 / 85.71 / 100 | — | — | 43 |
| `src/xtext/linking/lazy/ILazyLinkingResource.ts` | 100 / 100 / 80 / 100 | — | — | 53 |
| `src/xtext/linking/lazy/LazyLinkingResourceBase.ts` | 95 / 95 / 100 / 87.5 | getLazyProxyInformationList:44 | 45 | — |
| `src/xtext/linking/lazy/LazyLinkingResourceDiagnosticContext.ts` | 80 / 80 / 100 / 75 | getContext:19 | 20 | — |

## src/layout.ts (1)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `src/layout.ts` | 100 / 100 / 87.5 / 100 | — | — | 70 |

## tools/melk (6)

| File | L / S / B / F | Uncalled functions | Uncovered lines | Lines with an untaken branch |
| --- | --- | --- | --- | --- |
| `tools/melk/generate.ts` | 96.87 / 96.96 / 78.57 / 100 | — | 76 | 63, 70, 75 |
| `tools/melk/model-algorithms.ts` | 96.66 / 96.87 / 86.36 / 100 | — | 111 | 85, 110 |
| `tools/melk/model-index.ts` | 100 / 100 / 89.47 / 100 | — | — | 91, 126 |
| `tools/melk/model-option.ts` | 100 / 100 / 88.23 / 100 | — | — | 69 |
| `tools/melk/model-ported.ts` | 93.47 / 91.66 / 88 / 93.75 | anonymous_15:140 | 97, 122, 144 | 96, 119, 143 |
| `tools/melk/model.ts` | 97.14 / 97.5 / 84.21 / 100 | — | 117 | 87, 116 |
