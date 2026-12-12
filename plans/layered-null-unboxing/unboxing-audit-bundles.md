<!-- SPDX-License-Identifier: EPL-2.0 -->

# Null unboxing in the bundles other than `alg.layered` (T5)

Issue #205 asks for the recipe of #190 § 4 over the other 16 in-scope bundles. Java lines are those of the oracle worktree
(`8bca22f4` + patches 0001-0004), relative to the bundle's source root; TS lines are relative to
`packages/elk-engine/src/`. The classes are those of `plans/forster-null-barycenter/unboxing-audit.md`. Nothing was fixed:
the sites are outside the bundle of this mission ([D10](decisions.md#d10)). They are issue #220.

**Result.** Three places let a graph text or an API caller lay out a graph that ELK rejects: the port border offset
(`alg.common`, reached by a `layered` run), the vertical constraint (`alg.vertiflex`), and the look-ahead size approximator
(`core`). Every other hit is proven non-null, does not unbox, or already throws.

## Counts

| Search | Hits |
| ------ | ---- |
| 1. Properties with a null default and a boxed type | 27: `CoreOptions` 10, `DisCoOptions` 1, dot importer 2, rectpacking 6, vertiflex 8 |
| 2. Boxed declarations | 35: `core` 16, `graph` 1, `core.debug.grandom` 1, `alg.common` 1, `alg.mrtree` 3, `alg.force` 2, `alg.disco` 1, `alg.graphviz.dot` 3, `alg.radial` 7, the other seven bundles 0 |
| 3. `$A.getProperty($P)!` in the port | 15: `core` 4, `alg.mrtree` 10, `alg.disco` 1 |

Searches 2 and 3 equal the planning table. Search 1 evaluated `getDefault()` of every static `IProperty` and read the Java
type of each null one. `GeneratorOptions.EXACT_RELATIVE_HIER` also has a null default but holds a `RandVal`, which the Java
tests for null (`RandomGraphGenerator.java:173`).

## Rows that diverge

| Row | Java | Port | Null comes from | Oracle | Port today |
| --- | ---- | ---- | --------------- | ------ | ---------- |
| E1 | `alg.common` `…/nodespacing/internal/algorithm/NodeLabelAndSizeUtilities.java:69` | `NodeLabelAndSizeUtilities.ts:54` | `.elkt` `^port.borderOffset: null` on a port, algorithm `layered`. The guard is `hasProperty`; `LGraphAdapters` reads `CoreOptions.PORT_BORDER_OFFSET`, whose default is null | NPE at `:69` (`port-free`, `port-order`, `port-order-east`, `port-hier`) | lays out, offset 0 |
| E2 | `…/PortPlacementCalculator.java:220`, `:221`, `:395`, `:396` | `PortPlacementCalculator.ts:150`, `:151`, `:261`, `:262` | as E1 | not seen: E1 throws first in the same `process` | as E1 |
| E3 | `…/PortLabelPlacementCalculator.java:114` | `PortLabelPlacementCalculatorSimpleInside.ts:92` | as E1 | as E2 | as E1 |
| E4 | `alg.vertiflex` `VertiFlexLayoutProvider.java:138` | `VertiFlexLayoutProvider.ts:170` | `.elkt` `vertiflex.verticalConstraint: null` on the root of the tree; the guard is `hasProperty` | NPE at `:138` (`vf-root-null`) | lays out, 42 x 142 |
| E5 | `VertiFlexLayoutProvider.java:149` | `VertiFlexLayoutProvider.ts:183` | the same on a child | NPE at `:149` (`vf-child-null`) | `UnsupportedConfigurationException`: the null counts as 0 |
| E6 | `p1yplacement/NodeYPlacer.java:60` | `p1yplacement/NodeYPlacer.ts:75` | as E4, E5 | not seen: E4 or E5 throws first | as E4 |
| E7 | `core` `options/TopdownSizeApproximator.java:110`, `:111` | `options/TopdownSizeApproximator.ts:97`, `:98` | `LOOKAHEAD_LAYOUT` on a node with only one of `childAreaWidth` and `childAreaHeight` (the guard is `hasProperty(a) \|\| hasProperty(b)`), or with a null one | NPE at `:110` (`tl-height`), `:111` (`tl-width`) | with `HIERARCHICAL_NODE` throws later, at the port's `RecursiveGraphLayoutEngine.java:324`, `:325`; with `PARALLEL_NODE` (`tl-height-par`) lays out with an infinite height |

The message of E1-E3 names `GraphAdapters$PortAdapter.getProperty`, that of E4-E7 `ElkNode.getProperty`; all are
`Cannot invoke "java.lang.Double.doubleValue()" because the return value of "…" is null`. E7 cannot be reached from a graph
text: the parser answers "IDataType class expected for layout option org.eclipse.elk.topdown.sizeApproximator". An API
caller sets the option. All runs are the same with and without `-ea`. Controls on both sides: `port-force` (179.28 x 130),
`vf-control` (42 x 142), `td-none` and `tl-none`.

**Blocking tests: none.** With the eleven reads of E1-E7 wrapped in a marker throw (reverted), the whole package suite passed
(1,268 files / 51,562 tests), and the port threw on every graph above that throws on the oracle.

## Search 1: null-default properties

| Property | Uses | Class | Reason |
| -------- | ---- | ----- | ------ |
| `CoreOptions.PORT_BORDER_OFFSET` | E1-E3 | `diverges` | above |
| the same, through `ElkGraphAdapters` | `ElkGraphAdapters.java:130-131` / `ElkGraphAdaptersAbstractElkGraphElementAdapter.ts:50` | `non-null` | `OFFSET_PROXY` has the default 0.0 (`port-force`: both sides lay out) |
| `VertiFlexOptions.VERTICAL_CONSTRAINT` | E4-E6 | `diverges` | above |
| `CoreOptions.CHILD_AREA_WIDTH`, `CHILD_AREA_HEIGHT` | E7 | `diverges` | above |
| | `TopdownSizeApproximator.java:220-221` / `.ts:182-183` | `non-null` | `computeChildAreaDimensions` sets both, the line before |
| | `RecursiveGraphLayoutEngine.java:295`, `:297` / `RecursiveGraphLayoutEngineTopdown.ts:192-193` | `non-null` | as above (`:292`) |
| | `RecursiveGraphLayoutEngine.java:324-325` / `RecursiveGraphLayoutEngineTopdown.ts:244-245` | `shimmed (inline)` | `'Cannot unbox a null Double'`; `td-height` throws on both sides |
| `CoreOptions.ASPECT_RATIO`, `DisCoOptions.ASPECT_RATIO` | `DisCoPolyominoCompactor.java:111-120`, `:224` / `.ts:67-76`, `:168` | `no-unboxing` | null-tested at `:112` |
| `CoreOptions.PORT_INDEX` | `ElkGraphAdapters.java:505-508` / `ElkGraphAdaptersPortComparator.ts:27-28` | `no-unboxing` | null-tested at `:507` |
| `CoreOptions.FONT_SIZE` | `DotExporter.java:507` / `DotExporterEdgeLabels.ts:161` | `shimmed` | |
| `CoreOptions.PRIORITY`, `RANDOM_SEED`, `SEPARATE_CONNECTED_COMPONENTS` | only written (`RectPackingLayoutProvider.java:98`, `DotImporter.java:262`, `:299`, `:302`) | `no-unboxing` | the readers use their algorithm's own option, whose default is not null: `BoxLayouterOptions`, `RandomLayouterOptions`, `MrTreeOptions`, `ForceOptions`, `SporeCompactionOptions` (evaluated); a key with a null value answers that default |
| `CoreOptions.PARTITIONING_PARTITION` | none outside `alg.layered` | — | |
| dot `PROP_DEF_WIDTH`, `PROP_DEF_HEIGHT` | `DotImporter.java:332`, `:336` / `DotImporterElements.ts:69`, `:73` | `no-unboxing` | null-tested |
| rectpacking `TARGET_WIDTH`, `MIN_WIDTH`, `MIN_HEIGHT`, `DRAWING_WIDTH`, `DRAWING_HEIGHT`, `ADDITIONAL_HEIGHT` | `RectPackingLayoutProvider`, `MinSizePostProcessor`, `Compactor`, `NoPlacement`, `RowFillingAndCompaction`, `SimplePlacement`, `EqualWhitespaceEliminator`, `ToAspectratioNodeExpander` | `shimmed` | every read goes through `unboxDouble` |
| vertiflex `NODE_MODEL_ORDER` | `NodeComparator.java:46-47`, `RelativeXPlacer.java:455-456` / `NodeComparator.ts:35-36`, `RelativeXPlacerSorting.ts:99-100` | `shimmed` | |
| vertiflex `EDGE_BEND_HEIGHT` | `BendEdgeRouter.java:70` / `.ts:51-53` | `shimmed (inline)` | |
| | `RelativeXPlacer.java:336-358`, `:374`, `:385` / `RelativeXPlacerBentSteps.ts:65-140` | `non-null` | set for every child at `:325` |
| vertiflex `OUTLINE_MAX_DEPTH`, `MIN_X`, `MAX_X` | `RelativeXPlacer.java:278-285`, `:391-398`, `:602-665` / `RelativeXPlacerStraightSteps.ts:180-195`, `RelativeXPlacerBundling.ts:54-120` | `non-null` | `makeSimpleOutlines` (`:578-584`) sets them first on each node, children before their parent reads them; the properties have no registered id |
| vertiflex `MIN_Y`, `MAX_Y` | only written | `no-unboxing` | |

## Search 2: boxed declarations

| Java | Port | Class | Reason |
| ---- | ---- | ----- | ------ |
| `core` `comments/IBoundsProvider.java:109`, `:122`; `DistanceMatcher.java:107`, `:108`; `AlignmentMatcher.java:110`, `:111`; `NodeReferenceMatcher.java:307`, `:308`; `SizeFilter.java:99` | `core/comments/` | `no-unboxing` | `Rectangle2D.Double`, not a box |
| `util/RandomLayoutProvider.java:59` | `RandomLayoutProvider.ts:64` | `no-unboxing` | null-tested; default 0 |
| `util/BoxLayoutProvider.java:107`, `:313` | `BoxLayoutProvider.ts:104`, `:340` | `no-unboxing` | null-tested before `<=` |
| `util/BoxLayoutProvider.java:133`, `:138` | `BoxLayoutProvider.ts:141`, `:146` | `no-unboxing` | null-tested |
| `util/adapters/ElkGraphAdapters.java:505`, `:506` | `ElkGraphAdaptersPortComparator.ts:27`, `:28` | `no-unboxing` | null-tested |
| `graph` `util/GraphIdentifierGenerator.java:370` (`Long seed`) | `GraphIdentifierGenerator.ts:472` | `no-unboxing` | null-tested; reads a JVM system property, which the port does not have |
| `core.debug.grandom` `RandomGraphGenerator.java:130` | `RandomGraphGenerator.ts:195` | `no-unboxing` | null-tested |
| `alg.common` `polyomino/structures/TwoBitGrid.java:143` | `TwoBitGrid.ts:114` | `non-null` | starts at 0, then the result of `incModTen` |
| `alg.mrtree` `TreeUtil.java:367` | `TreeUtil.ts:427-429` | `non-null` | `Optional.get()` |
| `alg.mrtree` `ComponentsProcessor.java:89` | `ComponentsProcessor.ts:89` | `no-unboxing` | null-tested; default `true` |
| `alg.mrtree` `intermediate/FanProcessor.java:136` | `FanProcessor.ts:186-189` | `non-null` | the conditional gives 0; the second value is null-tested |
| `alg.force` `ComponentsProcessor.java:63`; `ForceLayoutProvider.java:87` | `ComponentsProcessor.ts:72`; `ForceLayoutProvider.ts:74` | `no-unboxing` | null-tested; defaults `true`, 1 |
| `alg.disco` `DisCoPolyominoCompactor.java:84` | `DisCoPolyominoCompactor.ts:47` | `no-unboxing` | null-tested at `:112` |
| `alg.graphviz.dot` `DotImporter.java:256` | `DotImporterAttributes.ts` | `non-null` | `Boolean.valueOf(String)` |
| `alg.graphviz.dot` `DotImporter.java:332`, `:336` | `DotImporterElements.ts:69`, `:73` | `no-unboxing` | null-tested |
| `alg.radial` `sorting/IDSorter.java:31`, `:32` | `IDSorter.ts:16`, `:17` | `non-null` | `ORDER_ID` has the default 0 |
| `alg.radial` `RadiusExtensionOverlapRemoval.java:45`; `AnnulusWedgeCompaction.java:58`; `RadialCompaction.java:46` | `.ts:40`; `.ts:49`; `.ts:29` | `non-null` | `CoreOptions.SPACING_NODE_NODE` has the default 20 |
| `alg.radial` `AnnulusWedgeCompaction.java:54`; `RadialCompaction.java:42` | `.ts:47`; `.ts:27` | `no-unboxing` | null-tested; default 1 |

## Search 3: `getProperty(…)!`

| Port | Class | Reason |
| ---- | ----- | ------ |
| `core/data/DeprecatedLayoutOptionReplacer.ts:18`, `:29-31` | `no-unboxing` | `EnumSet` values |
| `alg/mrtree/ComponentsProcessor.ts:269-276`, `:288-291`, `:308-311`, `:401` | `no-unboxing` | `KVector` values |
| `alg/mrtree/p2order/OrderBalance.ts:88` | `no-unboxing` | a `TNode` |
| `alg/disco/transform/OffsetApplier.ts:41` | `no-unboxing` | a `KVectorChain` |

## Not searched

Boxed values that come out of a collection (`Map.get`, `List.get`, an iterator, a `for (int x : list)`) or out of a method
that returns a box, in all 17 bundles. Places to start, as lines with a generic type that has a boxed argument:

```sh
grep -rnE '<[^<>]*\b(Integer|Double|Boolean|Float|Long)\b[^<>]*>' org.eclipse.elk.<bundle>/src \
  --include=*.java --include=*.xtend | grep -v 'Property<'
```

It gives 135 lines in `alg.layered` and 115 in the others: `alg.common` 53, `alg.mrtree` 27, `core` 16, `core.debug.grandom`
4, `alg.rectpacking` 4, `graph`, `graph.json`, `graph.text`, `graph.json.text` and `alg.vertiflex` 2 each, `alg.disco` 1,
the other five 0. (Planning counted 134 and 89 with a narrower pattern.)

One site seen on the way: `alg.layered` `intermediate/wrapping/GraphStats.java:311` unboxes each element of
`WRAPPING_VALIDIFY_FORBIDDEN_INDICES`. The review of this mission probed and fixed it.
