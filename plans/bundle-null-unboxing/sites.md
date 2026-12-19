<!-- SPDX-License-Identifier: EPL-2.0 -->

# Sites: bundle-null-unboxing

TS paths are relative to `packages/elk-engine/src/`; Java files are in the oracle worktree. Lines are those of `f63121f9`.

## 1. Property reads (T1, T2) {#property-reads}

Every message is `Cannot invoke "java.lang.Double.doubleValue()" because the return value of
"<owner>.getProperty(org.eclipse.elk.graph.properties.IProperty)" is null`. `<owner>` is
`org.eclipse.elk.core.util.adapters.GraphAdapters$PortAdapter` for E1-E3 and `org.eclipse.elk.graph.ElkNode` for E4-E7.

| Row | Java | Port | State | JVM |
| --- | ---- | ---- | ----- | --- |
| E1 | `NodeLabelAndSizeUtilities.java:69` | `alg/common/nodespacing/internal/algorithm/NodeLabelAndSizeUtilities.ts`, `setupNodePaddingForPortsWithOffset` | `^port.borderOffset: null` on a port, `layered` | observed (4 graphs) |
| E2 | `PortPlacementCalculator.java:220`, `:221`, `:395`, `:396` | `PortPlacementCalculator.ts`, `calculateHorizontalPortYCoordinate`, `calculateVerticalPortXCoordinate` | as E1 | observed by direct call (`Adapters.java`: each side, with `FIXED_SIDE`, `FIXED_RATIO` and `FIXED_POS`); E1 throws first in `process` |
| E3 | `PortLabelPlacementCalculator.java:114` | `PortLabelPlacementCalculatorSimpleInside.ts`, `placePortLabelCell` | as E1, inside port labels | observed by direct call (`Adapters.java`, each side; NORTH and SOUTH labels of `FIXED_POS` ports read no offset) |
| E4 | `VertiFlexLayoutProvider.java:138` | `alg/vertiflex/VertiFlexLayoutProvider.ts`, `enterConstraintFrame` | `vertiflex.verticalConstraint: null` on the tree's root | observed (`vf-root-null`) |
| E5 | `VertiFlexLayoutProvider.java:149` | the same method, the child loop | the same on a child | observed (`vf-child-null`) |
| E6 | `NodeYPlacer.java:60` | `alg/vertiflex/p1yplacement/NodeYPlacer.ts`, `enterYLevel` | as E4 | observed by direct call of the phase (`YPlacer.java`): on the root before any `y` is set, on a child after the root's |
| E7 | `TopdownSizeApproximator.java:110`, `:111` | `core/options/TopdownSizeApproximator.ts`, `lookaheadLayoutSize` | `LOOKAHEAD_LAYOUT` with only `childAreaHeight` (`:110`) or only `childAreaWidth` (`:111`) | observed (`tl-height`, `tl-height-par`, `tl-width`) |

Facts for the tests:

- `setProperty(p, null)` removes the key. Only graph text (or `copyProperties` from such an element) leaves a key with a null
  value: use `rootOf` of `test/helpers/null-unboxing.ts`. `port` is a keyword, so write `^port.borderOffset`.
- `ElkGraphAdapters` answers the border offset through a proxy with the default 0.0, so a context built on it never sees the null
  (`port-force` lays out on both sides). `LGraphAdapters` does see it. A direct case for E2 and E3 needs that adapter or a stub one.
- The text format rejects `topdown.sizeApproximator`; set it through the API, as `Bundles.java` does.

## 2. Counts of the type search {#counts}

| Bundle | Lines | Bundle | Lines | Bundle | Lines |
| ------ | ----- | ------ | ----- | ------ | ----- |
| `alg.layered` | 135 | `alg.rectpacking` | 4 | `graph.json.text` | 2 |
| `alg.common` | 53 | `core.debug.grandom` | 4 | `alg.vertiflex` | 2 |
| `alg.mrtree` | 27 | `graph` | 2 | `alg.disco` | 1 |
| `core` | 16 | `graph.json` | 2 | `alg.graphviz.layouter` | 1 |
| | | `graph.text` | 2 | the other five | 0 |

## 3. First read of the candidates (T3, T4) {#candidates}

Planning read these in part. The last column is a lead, not a verdict: each needs its proof in `unboxing-collections.md`.

| Group | Java | Port | Lead |
| ----- | ---- | ---- | ---- |
| K1 | `BetweenLayerEdgeTwoNodeCrossingsCounter.java:283` (`portPositions.get`) | `…AdjacencyList.ts`, `addAdjacencyOf` | positions are put for the two neighbouring layers only. Look for an edge that is not in-layer and whose other end is in neither (a hand-built graph, a port of side NORTH or SOUTH). Null gives `undefined` here |
| K2 | `NorthSouthEdgeNeighbouringNodeCrossingsCounter.java:168` | the same class, `originPortPositionOf` | only NORTH and SOUTH ports of the same layer are put; check the dummies whose `ORIGIN` is no port, or a port of another layer |
| K3 | `BKCompactor.java:136-310`, `BKAlignedLayout.java`, `BKNodePlacer.java:272-603`, `ThresholdStrategy.java:301-321` (`y`) | `p4nodes/bk/` | 24 reads of `(number \| null)[]`. `ThresholdStrategy` reads the `y` of another block: is it placed by then? |
| K4 | the same files (`blockSize`, `innerShift`, `su`, `od`) | `BKAlignedLayout.ts` | `non-null`, proof in [D5](decisions.md#d5); Java fills `su` and `od` itself |
| K5 | `NodePromotion.java:472-541` (`biLayerMap.getKey`) | `NodePromotionModelOrder.ts` | every node of every layer is put (`:374`); `:541` compares boxes by `==` and is ported with `sameValueOfBox` |
| K6 | `ForsterConstraintResolver.java` (`getBarycenter`), `BarycenterHeuristic.java` (`barycenterState…barycenter`) | `p3order/` | audited in `plans/forster-null-barycenter/`; cite it, and check only `BarycenterHeuristic.ts`, which it may not cover |
| K7 | `CrossingsCounter.java:380`, `:407`, `:453` (`ends.pop()`), `:446` | `p3order/counting/` | guarded by `isEmpty`; the pairs are made two lines before |
| K8 | pairs built and read in one class: `SwitchDecider`, `GreedyPortDistributor`, `PortListSorter`, `NodePromotion`, `MinWidthLayerer`, `LNode.portSideIndices` | same names | `non-null`: every constructor call passes two values |
| K9 | `ModelOrderPortComparator.java:299`, `:302`, `SortByInputModelProcessor.java` | same names | guarded by `containsKey`; check that no null value is put |
| K10 | `OrthogonalRoutingGenerator.java:261-446`, `HyperEdgeSegment.java`, `NubSpline.java` | same names | lists filled from `double` expressions |
| K11 | `CMGroupModelOrderCalculator.java:33-44` | same name | `contains` on the caller's list unboxes nothing; the group ID has a default, but check `MODEL_ORDER` of `element` after its `hasProperty` |
| K12 | `alg.mrtree` `LevelProcessor`, `LevelCoordinatesProcessor`, `CompactionProcessor`, `FanProcessor`, `EdgeRouter` | same names | null-tested, or pairs built with two values |
| K13 | `alg.common` polyomino `Successor*`, `PlanarGrid`, `Polyomino`, `PolyominoCompactor` | same names | coordinates from `int`; a null only as a caller's argument |
| K14 | `NaiveMinST.java:59`, `:76`, `:88` (`weight.get`) | `weightOf` | the port throws `IllegalStateException` where Java gives an NPE. Can a cost function change an edge's vectors, and so its hash? |
| K15 | `alg.common` and `alg.layered` `ScanlineConstraintCalculator` (`spacingFun.apply`) | same names | a caller's lambda; read the ones ELK passes |
| K16 | `RelativeXPlacer.java:466-560` (`new Pair<>()`) | same name | both set before the first read |
| K17 | `BoxLayoutProvider.java:217-260`, `:395-445`, `RandomGraphGenerator.java:525-552`, `Compaction.java:201`, `DisCoPolyominoCompactor.java:238` | same names | filled from primitives |
| K18 | `AggregatedMatchDecider.java:126-180` | same name | the values are the `double` of `IMatcher.normalized`; otherwise `caller's null` |
| K19 | `JsonImporter.xtend:709-855` | `JsonImporterLayoutTransfer.ts` | `shimmed (inline)` |
| K20 | `InteractiveNodeReorderer.java:67` | same name | `shimmed` |
| K21 | `SplineEdgeRouter.ts`, `OrthogonalEdgeRouter.ts`, `FinalSplineBendpointsCalculator.ts`, `SelfHyperLoopLabels.ts`: `getProperty(…)!` | — | not collections; the earlier audits class them by their defaults. Cite, do not repeat |

These are the leads of the planning, kept as written; the verdicts are in [unboxing-collections.md](unboxing-collections.md). Two leads
do not hold any more: K4 (a direct call can read an unset `blockSize`, row C5) and K14 (a weight can be lost, row C7; `weightOf` is gone, and
the port throws the JVM's `TypeError`). K1, K2, K3 and K5 gave the rows C1-C4 and C6, which no layout reaches.
