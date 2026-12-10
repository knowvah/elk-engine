<!-- SPDX-License-Identifier: EPL-2.0 -->

# Audit item 3: the 20 classes that declare `boolean equals(`

For each of the 20 in-scope Java classes with an `equals` override: the Java and port `equals` bodies, and every port site where an instance of the class meets `===`, `!==`, `includes`, `indexOf`, a plain `Set`/`Map` key or an `Array.prototype` membership call (decision D2, item 3). Verdicts: `same`, `handled`, `differs`, `unreachable-differs`. Java paths are relative to `plugins/org.eclipse.elk.` (`…` stands for `src/org/eclipse/elk/<bundle>`), at `8bca22f4`; TS paths are relative to the repo root; `#47` rows cite `plans/linkedlist-int32-cleanup/audit.md`.

**Method.** The TS sites come from `ts-typed.tsv` (hover types of every operand, key and element; tags `value:*`, `equals-call:*`, `java-hash:*`, `null-check:*`, `unresolved`), checked against `ts-all.tsv` (every operand row) by class name, and by a source search for declarations of `Map`/`Set`/`Multimap` types that name one of the classes (type aliases print under their alias in a hover, so the declarations were searched by name). The Java lines come from `java-eq.tsv` (the six `equals` lines tagged `value:*` and the 14 `list` lines, all covered in § Java coverage). `==`/`!=` in Java is identity, so a port `===` that came from one is `same` by construction; each row names the Java line the port line came from. Comparisons with `null` or `undefined` are grouped in one row per class (195 sites in all). Two names are ambiguous in a hover and are resolved by the file's import: `TEdge` (`alg.common` has a value `equals`, `alg.mrtree.graph` has none) and `Point` (`alg.common` and `alg.layered.compaction.recthull`, both value).

## 1. `Maybe`

- **Java:** `equals` (`core/…/util/Maybe.java:94-102`): `obj instanceof Maybe`, then `this.object == null ? other.object == null : this.object.equals(other.object)` (a direct `equals`, no identity shortcut); `hashCode` is 0 or `object.hashCode()` (`:105-111`).
- **Port:** `src/core/util/Maybe.ts:71-81` has both. The body calls `JavaObjects.equals`, which is `Objects.equals` (`(a == b) || a.equals(b)`, `src/java/util/JavaObjects.ts:30-42`), so it differs from Java for one input class: an object whose `equals` is not reflexive (a `KVector` with a `NaN` component) held as the same instance by both `Maybe`s.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O1.1 | `src/core/util/Maybe.ts:74` (`equals` body) | `JavaObjects.equals` | `T` | `core/…/util/Maybe.java:97-98` (T2 E141) | unreachable-differs | Separating input: `v = new KVector(NaN, 0)`, `a = new Maybe<KVector>()`, `a.set(v)`, `a.equals(a)`. Java: `v.equals(v)` is `false` (`KVector.java:120`, primitive `==`). Port: `true`, through the identity shortcut (`JavaObjects.ts:34-37`). No caller: the only `Maybe` the 18 bundles instantiate is `Maybe<JsonImporter>` (`graph.json/…/ElkGraphJson.java:76`; `JsonImporter` declares no `equals`), no Java line calls `Maybe.equals` (`java-eq.tsv` has only the two lines inside `Maybe.java`), `ts-typed.tsv` has no `.equals` on a `Maybe`, and `Maybe` is not exported from `src/index.ts`. |
| O1.2 | `src/graph/json/ElkGraphJson.ts:76` | `!==` | `Maybe<JsonImporter>` or null; `null` | `graph.json/…/ElkGraphJson.java:135` | same | Comparison with `null` (`importerMaybe != null`); the only `Maybe` site in `ts-typed.tsv` (`null-check:Maybe`, 1). |

Counts (`Maybe`): same 1, handled 0, differs 0, unreachable-differs 1.

## 2. `Pair`

- **Java:** `equals` (`core/…/util/Pair.java:152-163`): `obj instanceof Pair`; each member is compared as `first == null ? other.first == null : first.equals(other.first)` (a direct `equals`, no identity shortcut); `hashCode` mixes the member hashes (`:170-179`).
- **Port:** `src/core/util/Pair.ts:109-125` has both. Same shortcut difference as `Maybe` (`JavaObjects.equals`, `:112`): it differs only for a member whose `equals` is not reflexive and that is the same instance in both pairs. `Double` members agree (`Double.equals` and `Object.is` both treat `NaN` as equal and `-0.0` as unequal to `0.0`). `src/xtext/util/Pair.ts` is Xtext's `Pair`, not this class, and gets no rows.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O2.1 | `src/core/util/Pair.ts:112` (`equals` body) | `JavaObjects.equals` ×2 | `F`, `S` | `core/…/util/Pair.java:155-158` (T2 E142) | unreachable-differs | Separating input: `v = new KVector(NaN, 0)`; `new Pair(v, 1).equals(new Pair(v, 1))`. Java: `false` (`v.equals(v)` is `false`). Port: `true` (identity shortcut). No caller: every Java call that can reach `Pair.equals` is in `java-eq.tsv` (rows O2.2-O2.5: `Set<Pair<SideToProcess,LEdge>>.add`, `Map<Pair<ElkNode,String>,…>` get/put, `List<Pair<Double,Double>>.indexOf`, and the `HashMultimap` values `Pair<CGroup,CNode>`); their members are enums, `LEdge`, `ElkNode`, `String`, `Double`, `CGroup`, `CNode`, all with a reflexive `equals`. The `Pair<KVector,KVector>` instances (`alg.layered/…/ComponentsCompactor.java:524,805`, `graphviz.dot/…/DotExporter.java:979`) and the `Pair<LNode,KVector>` map values (`LGraphToCGraphTransformer.java:67,143`) are iterated or stored only; the `list` kind has no `contains`/`indexOf`/`remove` on them. `Pair` is not exported from `src/index.ts`. |
| O2.2 | `src/alg/layered/p5edges/splines/SplineEdgeRouterSegments.ts:303,305,371,372` | `.add`, `new Set` | `Set<Pair<SideToProcess, LEdge>>`; `Pair<SideToProcess, LEdge>` | `alg.layered/…/p5edges/splines/SplineEdgeRouter.java:588-589,615,617,621,623` (`Sets.newLinkedHashSet`, `.add`) | same | Java dedupes by `Pair.equals` (same `SideToProcess`, same `LEdge` by identity); the port `Set` does not. The dedup can fire only when one `LEdge` is added twice to one set. Both sets are created per `singlePort` (`:588-589`) and receive one `Pair.of(side, edge)` per element of `singlePort.getConnectedEdges()` (`:593`), a `CombineIter` of the incoming and outgoing lists (`LPort.java:76`), which lists an edge twice only for a self-loop on that port. Self-loops are detached before phase 2 (`SelfLoopPreProcessor.java:80-81`, "before phase 2" at `:42`); one that stayed would take `continue` at `:608`, since source and target port coincide, dy is 0 and `isStraight` is `0 < 0.2` (`:82,937-939`). So the dedup never fires; both containers iterate in insertion order (LinkedHashSet, `Set`). |
| O2.3 | `src/alg/mrtree/intermediate/CompactionProcessor.ts:201` | `.equals` | `Pair<number, number>`; `Pair<number, number>` | `alg.mrtree/…/intermediate/CompactionProcessor.java:165` (`List.indexOf(Object)`) | handled | `findIndex((x) => x.equals(found))`; the port comment at `:199` names the Java `indexOf` semantics (#47 A7). |
| O2.4 | `src/alg/graphviz/dot/transform/DotImporterElements.ts:181` (and the `put` at `:185`) | `.get` (`JavaHashMap`) | `JavaHashMap<Pair<ElkNode, string or null>, ElkPort>` | `alg.graphviz.dot/…/transform/DotImporter.java:413,417` | handled | The map is built with `hashable()` (`src/alg/graphviz/dot/transform/DotImporter.ts:41`), so lookup uses `Pair.hashCode`/`Pair.equals`. Item 2 owns the container row. |
| O2.5 | `src/alg/layered/compaction/components/ComponentsToCGraphTransformer.ts:58-61` | `LinkedHashMultimap.create` | `Multimap<Direction, Pair<CGroup, CNode>>` | `alg.layered/…/compaction/components/ComponentsToCGraphTransformer.java:79,168` (`HashMultimap.put`) | handled | Created with `identity<Direction>()` and `hashable<Pair<CGroup, CNode>>()`, so the value set dedupes by `Pair.equals`. Item 2 owns the container row. |
| O2.6 | 7 sites: `alg/layered/graph/LNode.ts:221`; `alg/layered/intermediate/compaction/LGraphToCGraphTransformerSplines.ts:76`; `alg/layered/p3order/ForsterConstraintResolver.ts:174,281`; `alg/mrtree/intermediate/CompactionProcessor.ts:186,198,222` | `!==`, `===` | `Pair<…>` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |

Counts (`Pair`): same 2, handled 3, differs 0, unreachable-differs 1.

## 3. `ExclusiveBounds`

- **Java:** two private inner classes with `equals` (`core/…/util/ExclusiveBounds.java:66-72`, `:120-126`): `instanceof` the own class, then `==` on the primitive `double` bound; `hashCode` is `Double.hashCode` (`:75-77`, `:129-131`).
- **Port:** `src/core/util/ExclusiveBounds.ts:26-35`, `:62-71`: `===` on the `number` bound (`==` on `double` and `===` agree: `NaN` never equal, `-0.0` equals `0.0`); `hashCode` through `JavaDouble.hashCode`. Bodies match.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O3.1 | none | - | - | - | same | No site. `ts-all.tsv` has no operand, key or element whose type matches `Exclusive(Lower|Upper)?Bound` (0 rows; columns 4 and 5), `ts-typed.tsv` has no row for it, and `java-eq.tsv` has no `equals`, `list`, `set` or `map-key` line on it (0 rows). |

Counts (`ExclusiveBounds`): same 1, handled 0, differs 0, unreachable-differs 0.

## 4. `Triple`

- **Java:** `equals` (`core/…/util/Triple.java:93-97`): casts `obj` to `Triple` without an instance check (a non-`Triple` throws `ClassCastException`; `null` passes the cast and throws `NullPointerException` at `getFirst()`), then `Objects.equals` on the three members (identity shortcut included); `hashCode` is `Objects.hash(first, second, third)` (`:83-85`).
- **Port:** `src/core/util/Triple.ts:51-70` has both. The members use `JavaObjects.equals`, the same `Objects.equals` semantics, so the member comparison matches. The cast is `if (!(obj instanceof Triple)) throw new ClassCastException(...)`: a non-`Triple` matches, `null` throws `ClassCastException` where Java throws `NullPointerException`.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O4.1 | none | - | - | - | same | No site. `ts-all.tsv` has no operand, key or element typed `Triple<…>` (0 rows; `UniqueTriple` is another class), and `java-eq.tsv` has no collection call on a `Triple` (4 lines, all `Objects.*` inside `Triple.java`: T2 E5, E10). The instantiations (`Triple<KVector,KVector,TEdge>` in `alg.mrtree/…/MultiLevelEdgeNodeNodeGap.java:36`, `EdgeRouter.java:253`) are only iterated. |
| O4.2 | `src/core/util/Triple.ts:61-63` (`equals` body) | `instanceof` | `unknown` | `core/…/util/Triple.java:94` | unreachable-differs | Separating input: `t.equals(null)`. Java: `NullPointerException`; port: `ClassCastException`. No caller: no Java line calls `Triple.equals` (`java-eq.tsv` has no `equals` line with a `Triple` receiver, and the `list` kind has no `contains`/`indexOf`/`remove` with a `Triple` element), and `Triple` is not exported from `src/index.ts`. |

Counts (`Triple`): same 1, handled 0, differs 0, unreachable-differs 1.

## 5. `Quadruple`

- **Java:** `equals` (`core/…/util/Quadruple.java:108-113`): the same shape as `Triple`: unchecked cast (`ClassCastException`; `null` gives `NullPointerException` at `getFirst()`), then `Objects.equals` on four members; `hashCode` is `Objects.hash` of the four (`:98-100`).
- **Port:** `src/core/util/Quadruple.ts:60-80` has both, with the same `instanceof` guard: `null` throws `ClassCastException` where Java throws `NullPointerException`; the member comparison matches.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O5.1 | none | - | - | - | same | No site. `ts-all.tsv` has no operand, key or element typed `Quadruple<…>` (0 rows; the 13 matches of `Quadruple` are `Quadruplet`, another class), and `java-eq.tsv` has no collection call on a `Quadruple` (5 lines, all `Objects.*` inside `Quadruple.java`: T2 E6, E11; the three `java-eq-same.tsv` lines that match the name are `Map<CNode,Quadruplet>` calls, another class). The one instantiation is `Quadruple<Integer,Integer,Integer,Integer>` (`alg.common/…/PlanarGrid.java:305,324`). |
| O5.2 | `src/core/util/Quadruple.ts:70-72` (`equals` body) | `instanceof` | `unknown` | `core/…/util/Quadruple.java:109` | unreachable-differs | Separating input: `q.equals(null)`. Java: `NullPointerException`; port: `ClassCastException`. No caller: no Java line calls `Quadruple.equals`; `Quadruple` is not exported from `src/index.ts`; its one consumer, `DisCoPolyominoCompactor.java:238`, reads the four members. |

Counts (`Quadruple`): same 1, handled 0, differs 0, unreachable-differs 1.

## 6. `LayoutOptionProxy`

- **Java:** `equals` (`core/…/util/internal/LayoutOptionProxy.java:81-87`): `instanceof LayoutOptionProxy`, then `value == null ? other.value == null : value.equals(other.value)` on a `String`; `hashCode` is the string hash or 0 (`:90-95`).
- **Port:** `src/core/util/internal/LayoutOptionProxy.ts:61-73`: `===` on `string or null`, `JavaString.hashCode`. Bodies match (`String.equals` and `===` agree).

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O6.1 | none | - | - | - | same | No site. `ts-all.tsv` has no operand, key or element typed `LayoutOptionProxy` (0 rows), and `java-eq.tsv` has no line on it (the one `java-eq-same.tsv` line is the `String.equals` inside `equals`, `LayoutOptionProxy.java:84`). The `IProperty` and `LayoutOptionData` null checks in `LayoutOptionProxy.ts:42,48` are counted under those classes. |

Counts (`LayoutOptionProxy`): same 1, handled 0, differs 0, unreachable-differs 0.

## 7. `ElkRectangle`

- **Java:** `equals` (`core/…/math/ElkRectangle.java:186-193`): `obj != null` and `instanceof ElkRectangle`, then `Objects.equals` on the `double` fields `x, y, width, height`, boxed to `Double` (`Double.equals`: `NaN` equals `NaN`, `-0.0` does not equal `0.0`); `hashCode` is `Objects.hash(x, y, width, height)` (`:196-198`).
- **Port:** `src/core/math/ElkRectangle.ts:127-146` has both. `doubleEquals` compares `doubleToLongBits` (`:11-13`: canonical `NaN`, `-0.0` distinct), and `hashCode` folds `doubleHashCode` by 31 as `Arrays.hashCode` does. Bodies match field for field.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O7.1 | `src/core/math/ElkRectangle.ts:131-136` (`equals` body) | `doubleEquals` ×4 | `number` | `core/…/math/ElkRectangle.java:191-192`, `:197` (T2 E3, E9) | same | Boxed `Double.equals` and `doubleToLongBits` equality agree for every input; no `Object.is`-versus-`===` gap. |
| O7.2 | 10 sites: `alg/common/RectilinearConvexHull.ts:223`; `alg/common/RectilinearConvexHullRectangleEventHandler.ts:53`; `alg/layered/compaction/components/ComponentsToCGraphTransformer.ts:147`; `alg/layered/compaction/components/IExternalExtension.ts:42`; `alg/layered/compaction/recthull/RectilinearConvexHull.ts:223`; `alg/layered/compaction/recthull/RectilinearConvexHullRectangleEventHandler.ts:53`; `alg/layered/components/ComponentsCompactor.ts:223`; `alg/layered/intermediate/LabelAndNodeSizeProcessor.ts:91`; `core/util/ElkUtilLabels.ts:30,37` | `!==`, `===` | `ElkRectangle` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. The other operand rows of `ts-all.tsv` with an `ElkRectangle` type (`ComponentsCompactorEdgeTransformer.ts:52` `hullPoints.add(rect)`, a hull method, not a collection) are not membership calls. No `===` of two rectangles, no `Set`/`Map`/`indexOf` use. |

Counts (`ElkRectangle`): same 2, handled 0, differs 0, unreachable-differs 0.

## 8. `KVector` (and `KVectorChain`)

- **Java:** `equals` (`core/…/math/KVector.java:117-124`): `instanceof KVector`, then `this.x == other.x && this.y == other.y` on primitive `double` (`NaN` never equal, `-0.0` equals `0.0`); `hashCode` is `Double.valueOf(x).hashCode() + Integer.reverse(Double.valueOf(y).hashCode())` (`:154-156`). `KVectorChain` is a `LinkedList<KVector>`, so it inherits `AbstractList.equals`/`hashCode`.
- **Port:** `src/core/math/KVector.ts:85-91,107-109` matches (`===` on `number`, `doubleHashCode` + `integerReverse`). `KVectorChain` (`src/core/math/KVectorChain.ts:47`, extends the `LinkedList` shim) defines no `equals`/`hashCode`: a chain-level mismatch, row O8.8.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O8.1 | `src/core/math/KVector.ts:87` (`equals` body) | `===` ×2 | `number` | `core/…/math/KVector.java:120` | same | Primitive `==` on `double` and `===` give the same answer for every input (`NaN`, `±0.0`). |
| O8.2 | `src/alg/force/model/AbstractForceModel.ts:187` | `===` | `KVector`; `KVector` | `alg.force/…/model/AbstractForceModel.java:200` (`uVector == vVector`) | same | The Java line is `==` (identity); both operands are fresh `new KVector(...)` objects, so it is always `false` in both (port comment at `:186`). |
| O8.3 | `src/alg/layered/p5edges/splines/Rectangle.ts:51`; `…/splines/SplinesMath.ts:98,143`; `src/alg/topdownpacking/TopdownpackingLayoutProvider.ts:20`; `src/core/RecursiveGraphLayoutEngineTopdown.ts:30`; `src/core/math/ElkMathBezier.ts:40`; `src/core/math/KVector.ts:51`; `src/core/util/ElkUtilCoordinates.ts:134` (12 operand rows) | `===`, `!==` | `number` or `KVector`; `'number'`/`'function'` | the same `instanceof`/overload tests in Java | same | `typeof x === 'number'` and `typeof f === 'function'` select the overload or the optional method; no `KVector` instance is compared. |
| O8.4 | `src/alg/layered/intermediate/HypernodesProcessor.ts:28-35` | `.equals` (local `removeEqual`) | `KVector`; `KVector` | `alg.layered/…/intermediate/HypernodesProcessor.java:178` (`KVectorChain.remove(Object)`) | handled | #47 row 1: the first element with `KVector.equals` is found and removed by index. |
| O8.5 | `src/alg/layered/p5edges/PolylineEdgeRouter.ts:441` | `.equals` | `KVector`; `KVector` | `alg.layered/…/p5edges/PolylineEdgeRouter.java:469` (`KVector.equals`; T2 E153) | handled | `currPort.getAbsoluteAnchor().equals(bendPoint)`: the same call. |
| O8.6 | `src/alg/layered/p5edges/PolylineEdgeRouter.ts:28,458`; `…/orthogonal/direction/BaseRoutingDirectionStrategy.ts:44,80`; `src/alg/common/NaiveMinST.ts:82,168`; `src/alg/spore/p2processingorder/MinSTPhase.ts:36,85,112`; `src/alg/spore/ElkGraphImporter.ts:31,130,286` | `JavaHashSet`/`JavaHashMap` calls | `JavaHashSet<KVector>`; `JavaHashMap<KVector, …>` | `PolylineEdgeRouter.java:476,486`; `BaseRoutingDirectionStrategy.java:93,130`; `NaiveMinST.java:66,89,95,96,114,115`; `MinSTPhase.java:79,80,92`; `alg.spore/…/ElkGraphImporter.java:79-96,188-278` | handled | Each container is built with a `KVector` strategy (`KVECTOR_STRATEGY`/`hashable()`: `KVector.hashCode`, `KVector.equals`). Item 2 owns the container rows; the five `ts-typed.tsv` rows tagged `java-hash:KVector` are `NaiveMinST.ts:168`, `PolylineEdgeRouter.ts:458`, `BaseRoutingDirectionStrategy.ts:80`, `MinSTPhase.ts:85,112`. |
| O8.7 | `src/alg/disco/transform/ElkGraphTransformerGeometry.ts:236` | `removeFirst()` | `KVectorChain` | `alg.disco/…/transform/ElkGraphTransformer.java:692` (`KVectorChain.remove()`) | same | #47 row 2: the no-argument `LinkedList.remove()` is `removeFirst()`; no comparison. |
| O8.8 | `src/core/math/KVectorChain.ts:47` (no `equals`/`hashCode`) | (absent) | `KVectorChain` | `java.util.AbstractList.equals` (inherited; no Java line) | unreachable-differs | Separating input: two chains with equal points, `a.equals(b)` (also `JavaObjects.equals(a, b)`, `hashCode`). Java: `true` (list equality over `KVector.equals`); port: no method, so `Object.is` or identity. No caller: `java-typed.tsv` has no `equals`, `hashCode`, `Objects.*` or `Arrays.*` call with a `KVectorChain` operand (0 rows, columns 3 and 5), no hashed container is keyed by a chain (`java-eq.tsv`), and no `Pair`/`Triple`/`Quadruple`/`Maybe` holds a chain (instantiations in rows O1-O5). #47 §3 found the same for `contains`/`remove`. `KVectorChain` is exported (`src/index.ts:28`), so the gap a consumer can see is the absent method itself (a type error at the call), not a wrong answer (orchestrator's note). |
| O8.9 | 37 sites: `alg/common/NaiveMinST.ts:169`; `alg/common/nodespacing/cellsystem/GridContainerCell.ts:123,148,269,305`; `alg/common/nodespacing/internal/algorithm/NodeLabelAndSizeUtilities.ts:39`; `alg/common/nodespacing/internal/algorithm/NodeSizeCalculator.ts:83,152`; `alg/force/model/AbstractForceModel.ts:107`; `alg/graphviz/dot/transform/DotExporterEdgeLayout.ts:315,322`; `alg/layered/JsonDebugUtilEdges.ts:56`; `alg/layered/components/ComponentsCompactor.ts:163`; `alg/layered/compound/CompoundGraphPostprocessorSections.ts:175`; `alg/layered/graph/LGraphUtilPorts.ts:69,358`; `alg/layered/graph/transform/ElkGraphLayoutTransferrerNonMutating.ts:221`; `alg/layered/intermediate/HierarchicalPortOrthogonalEdgeRouterCoordinates.ts:25`; `alg/layered/intermediate/LabelManagementProcessor.ts:313`; `alg/layered/intermediate/loops/routing/OrthogonalSelfLoopRouter.ts:379`; `alg/layered/p5edges/splines/NubsSelfLoop.ts:22,87`; `alg/layered/p5edges/splines/SplinesMath.ts:170`; `alg/mrtree/p4route/EdgeRouterCyrusBeck.ts:81`; `core/math/ElkMathBezier.ts:404,410`; `core/math/ElkMathGeometry.ts:37,40,185,189,202,224`; `core/util/ElkUtilJunctions.ts:86`; `core/util/ElkUtilSizing.ts:277`; `core/util/FixedLayoutProvider.ts:72,97,106` | `===`, `!==` | `KVector` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |
| O8.10 | 29 sites: `alg/disco/transform/OffsetApplier.ts:40`; `alg/layered/components/AbstractGraphPlacer.ts:50,88`; `alg/layered/compound/CompoundGraphPostprocessorSections.ts:57,239,245,259`; `alg/layered/graph/LGraphUtil.ts:195`; `alg/layered/graph/transform/ElkGraphLayoutTransferrerApply.ts:224`; `alg/layered/graph/transform/ElkGraphLayoutTransferrerNonMutating.ts:184`; `alg/layered/intermediate/GraphTransformerMirrorX.ts:110`; `alg/layered/intermediate/GraphTransformerMirrorY.ts:97`; `alg/layered/intermediate/GraphTransformerTranspose.ts:78`; `alg/layered/intermediate/HypernodesProcessor.ts:221`; `alg/layered/intermediate/LongEdgeJoiner.ts:162,163`; `alg/layered/intermediate/NorthSouthPortPostprocessor.ts:213`; `alg/layered/intermediate/compaction/VerticalSegment.ts:71`; `alg/layered/intermediate/wrapping/BreakingPointRemover.ts:115,115,115,159,159`; `alg/layered/p3order/InteractiveCrossingMinimizer.ts:206`; `alg/layered/p5edges/PolylineEdgeRouter.ts:451`; `alg/layered/p5edges/orthogonal/direction/BaseRoutingDirectionStrategy.ts:73`; `core/util/ElkUtilCoordinates.ts:68`; `core/util/FixedLayoutProvider.ts:160`; `graph/json/JsonImporterLayoutTransfer.ts:227` | `===`, `!==` | `KVectorChain` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |

Counts (`KVector`): same 6, handled 3, differs 0, unreachable-differs 1.

## 9. `Spacing` (with `ElkPadding`, `ElkMargin`)

- **Java:** `equals` (`core/…/math/Spacing.java:184-192`): `instanceof Spacing`, then `==` on the four primitive `double` fields `top, bottom, left, right`; `hashCode` packs the `Double.hashCode` of the sides (`:195-205`). `ElkPadding` and `ElkMargin` inherit both.
- **Port:** `src/core/math/Spacing.ts:147-163`: `===` on the four `number` fields and the same packed hash; `ElkPadding`/`ElkMargin` inherit (their sites are listed here). Bodies match.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O9.1 | `src/core/math/Spacing.ts:149` (`equals` body) | `===` ×4 | `number` | `core/…/math/Spacing.java:187-188` | same | Primitive `==` on `double` and `===` agree for every input. |
| O9.2 | `src/core/math/Spacing.ts:289` | `===` | `number` or `Spacing`; `'number'` | the overloaded constructor (no Java line) | same | `typeof any === 'number'` selects the overload; no instance is compared. |
| O9.3 | 9 sites: `alg/common/nodespacing/internal/algorithm/HorizontalPortPlacementSizeCalculator.ts:151,223`; `alg/common/nodespacing/internal/algorithm/InsidePortLabelCellCreator.ts:108,162`; `alg/common/nodespacing/internal/algorithm/VerticalPortPlacementSizeCalculator.ts:142,203`; `alg/layered/p4nodes/NetworkSimplexPlacerFlexibleNode.ts:28`; `alg/layered/p4nodes/NetworkSimplexPlacerGraphBuilding.ts:172`; `core/util/adapters/ElkGraphAdaptersAbstractElkGraphElementAdapter.ts:94` | `!==`, `===` | `ElkMargin` (or null); `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |
| O9.4 | 3 sites: `alg/common/nodespacing/internal/algorithm/NodeLabelCellCreator.ts:94`; `alg/graphviz/dot/transform/DotExporterTransfer.ts:118`; `core/util/adapters/ElkGraphAdaptersAbstractElkGraphElementAdapter.ts:81` | `!==`, `===` | `ElkPadding` (or null); `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. `ts-all.tsv` has no `===`, `includes`, `indexOf`, `Set` or `Map` operand typed `Spacing`, `ElkPadding` or `ElkMargin` beyond these (the `.add` rows are `Spacing.add` vector arithmetic, e.g. `ElkGraphImporterGraphs.ts:60-61`). |

Counts (`Spacing`): same 4, handled 0, differs 0, unreachable-differs 0.

## 10. `LayoutCategoryData`

- **Java:** `equals` (`core/…/data/LayoutCategoryData.java:49-54`): `instanceof LayoutCategoryData`, then `this.id.equals(other.id)` (a `String`); `hashCode` is `id.hashCode()` (`:57-59`).
- **Port:** `src/core/data/LayoutCategoryData.ts:80-89`: `this.id === obj.id`, `JavaString.hashCode(this.id)`. Bodies match.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O10.1 | `src/core/data/LayoutMetaDataService.ts:98,134,178,181,468` | `.get`, `.set` | `Map<string, LayoutCategoryData>` | `core/…/data/LayoutMetaDataService.java:406,457,528,531` | same | The key is the `String` id; the category is the value. No category instance is compared or used as a key. |
| O10.2 | 3 sites: `core/data/LayoutMetaDataService.ts:135,140,179` | `===`, `!==` | `LayoutCategoryData` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. `LayoutMetaDataService.ts:140` is also the `listed` comparison of `LayoutAlgorithmData` (row O12.1). |

Counts (`LayoutCategoryData`): same 2, handled 0, differs 0, unreachable-differs 0.

## 11. `LayoutOptionData`

- **Java:** `equals` (`core/…/data/LayoutOptionData.java:167-175`): `instanceof LayoutOptionData` compares `id.equals(other.id)`; else `instanceof IProperty` compares `id.equals(other.getId())`; else `false`. `hashCode` is `id.hashCode()` (`:178-180`).
- **Port:** `src/core/data/LayoutOptionData.ts:147-159`: same two branches with `===` on the ids; the second branch tests `isIProperty` (an object with a `getId` function, `src/graph/properties/Property.ts:14-16`), where Java tests `instanceof IProperty`: a body mismatch, row O11.1.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O11.1 | `src/core/data/LayoutOptionData.ts:150` (`equals`, second branch) | `isIProperty` | `unknown` | `core/…/data/LayoutOptionData.java:170` (`obj instanceof IProperty<?>`) | differs → needs-ruling (#191) | Same mechanism as O14.1. Separating input: `option.equals(x)` where `x` has a `getId()` but is not an `IProperty` (`LayoutAlgorithmData` and `LayoutCategoryData` have one) and `x.getId() === option.getId()`. Java: `false`; port: `true`. Reach: API only. `LayoutMetaDataService` (exported) hands out `LayoutOptionData` and `LayoutAlgorithmData` objects, so `service.getOptionData(id).equals(service.getAlgorithmData(sameId))` runs it; no engine path does: `LayoutOptionData.equals` is called only at `LayoutDataContentAssist.ts:163` (argument typed `IProperty<string>`), and the id-keyed containers use `PROPERTY.equals`/`hash` on `getId()` (`MapPropertyHolder.ts:18-21`). |
| O11.2 | `src/core/data/LayoutDataContentAssist.ts:163` | `.equals` | `LayoutOptionData`; `IProperty<string>` | `core/…/data/LayoutDataContentAssist.java:174` (T2 E156) | handled | `o.equals(CoreOptions.ALGORITHM)`: the same call. |
| O11.3 | `src/core/data/LayoutMetaDataService.ts:407` | `===` on `getId()` | `string`; `string` | `core/…/data/LayoutMetaDataService.java:388` (`CoreOptions.ALGORITHM.equals(optionData)`; T2 E157) | handled | `Property.equals(IProperty)` is `id.equals(obj.getId())` (`Property.java:102-104`); the port compares the two ids with `===`: the test `equals` performs, and no instance operand. |
| O11.4 | `src/core/data/LayoutDataContentAssist.ts:165` | `containsKey(o)` on the EMap | `EcoreEMap<IProperty<unknown>, unknown>`; `LayoutOptionData` | `core/…/data/LayoutDataContentAssist.java:175` (`element.getProperties().containsKey(o)`) | handled | The `LayoutOptionData` argument meets `Property` keys. The `EcoreEMap` is built with the `PROPERTY` strategy (`graph/impl/EMapPropertyHolderImpl.ts:70`), whose `hash` is `JavaString.hashCode(getId())` and `equals` compares ids, so a `LayoutOptionData` finds the `Property` entry with the same id, as Java's `key.equals(entryKey)` does. |
| O11.5 | 21 sites: `alg/layered/options/LayeredSpacings.ts:39`; `core/LayoutConfigurator.ts:64`; `core/data/LayoutDataContentAssist.ts:169`; `core/data/LayoutMetaDataService.ts:154,154,169,430,438,447`; `core/util/IndividualSpacings.ts:132`; `core/util/internal/LayoutOptionProxy.ts:48`; `graph/json/JsonExporter.ts:400,412,434`; `graph/json/JsonImporter.ts:230`; `graph/json/text/conversion/PropertyKeyValueConverter.ts:59,77`; `graph/text/conversion/PropertyKeyValueConverter.ts:48,66`; `graph/text/validation/ElkGraphValidator.ts:160,168` | `===`, `!==` | `LayoutOptionData` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |

Counts (`LayoutOptionData`): same 1, handled 3, differs 1, unreachable-differs 0.

## 12. `LayoutAlgorithmData`

- **Java:** `equals` (`core/…/data/LayoutAlgorithmData.java:82-87`): `instanceof LayoutAlgorithmData`, then `this.id.equals(other.id)` (a `String`; a null `id`, the `Builder` default, would throw `NullPointerException`); `hashCode` is `id.hashCode()` (`:90-92`).
- **Port:** `src/core/data/LayoutAlgorithmData.ts:172-181`: `this.id === obj.id`, `JavaString.hashCode(this.id)`. Bodies match; the port does not throw for a null id, and all 14 `new LayoutAlgorithmData.Builder()` calls (the generated providers) set `.id(` on the next line.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O12.1 | `src/core/data/LayoutMetaDataService.ts:140` | `.some((listed) => algorithm.equals(listed))` | `LayoutAlgorithmData`; `LayoutAlgorithmData` | `core/…/data/LayoutMetaDataService.java:494` (`List.contains(Object)`) | handled | Fixed by `d08b115b` (#120): the port calls `equals`, so a re-registered id is not added to the category twice. #47 row A3. |
| O12.2 | `src/core/RecursiveGraphLayoutEngine.ts:224` | `.equals` | `LayoutAlgorithmData`; `LayoutAlgorithmData` | `core/…/RecursiveGraphLayoutEngine.java:203` (T2 E154) | handled | `!algorithmData.equals(node.getProperty(RESOLVED_ALGORITHM))`: the same call. |
| O12.3 | `src/core/RecursiveGraphLayoutEngine.ts:406` | `===` | `LayoutAlgorithmData` or null; the same | `core/…/RecursiveGraphLayoutEngine.java:546` (`parentData == childData`) | same | The Java operator is `==` (identity), so the port `===` is the same test by construction; the `||` branch that follows is the `equals` call (O12.4). |
| O12.4 | `src/core/RecursiveGraphLayoutEngine.ts:406` | `.equals` | `LayoutAlgorithmData`; `LayoutAlgorithmData` or null | `core/…/RecursiveGraphLayoutEngine.java:546` (T2 E155) | handled | `parentData !== null && parentData.equals(childData)`: the same call, with the same null guard. |
| O12.5 | `src/core/validation/GraphValidator.ts:53` | `!==` | `LayoutAlgorithmData`; `LayoutAlgorithmData` | `core/…/validation/GraphValidator.java:60-61` (`!=`) | same | The Java operator is `!=` (identity); both operands are read from `RESOLVED_ALGORITHM` of the parent and the element. |
| O12.6 | `src/core/validation/GraphValidator.ts:36,124,135` | `new Map`, `.get`, `.set` | `Map<LayoutAlgorithmData, IValidatingGraphElementVisitor>`; `LayoutAlgorithmData` | `core/…/validation/GraphValidator.java:42-43` (`new HashMap`), `:129` (`get`), `:139` (`put`) | differs → fixed (item 2, C1) | Java `HashMap` finds the cached validator for any `LayoutAlgorithmData` with an equal id (`LayoutAlgorithmData.java:82-92`); the port's identity `Map` misses for a second instance. Separating input: (1) a provider registers algorithm `a.b.X` with `validatorClass(V)`; (2) `getAlgorithmDataBySuffix("X")` caches instance A in `algorithmSuffixMap` (`LayoutMetaDataService.ts:208,342-349`; Java `:179,236,253`), which no registration clears; (3) the provider is registered again and `register` replaces the id entry with instance B (`:94`; Java `:438`); (4) a graph is validated whose node `n1` says `X` (resolves to A) and whose child `n2` says `b.X` (first lookup: B). Java reuses A's cached `V` for `n2`; the port builds a second `V` (`getValidator`, `:123-141`), so `getIssues()` (`:142-150`) lists `n2`'s issues after those of every A-checked element, and a stateful `V` sees split inputs. No caller can build it: no non-test file of `src/` imports or constructs `GraphValidator` (grep: 0; its only Java user is `core.service/…/DiagramLayoutEngine.java:306`, a bundle outside the 18), `src/index.ts` does not export it, and `package.json` `exports` exposes only `.`. No generated provider sets a validator class either (`grep validatorClass` over the oracle bundles: `LayoutAlgorithmData.java`, `GraphValidator.java`, the metadata inferrer only). Becomes reachable if `GraphValidator` is ever wired into a layout path. The orchestrator takes the verdict from item 2's row C1, which is the same container: the class is driven directly by its test, its one Java caller is in an out-of-scope bundle, and inventory V5 prescribes a value-hashed container (journal, T2-T4 `decision` row). |
| O12.7 | `src/core/data/LayoutMetaDataService.ts:402` | `===` | `string` or `LayoutAlgorithmData`; `'string'` | the overloaded `getOptionData` (no Java line) | same | `typeof first === 'string'` selects the overload; no instance is compared. |
| O12.8 | `src/core/data/LayoutMetaDataService.ts:94,167,328,342,349` | `.set`, `.get` | `Map<string, LayoutAlgorithmData>` | `core/…/data/LayoutMetaDataService.java:212,253,438` | same | The key is the `String` id (also the suffix cache); the algorithm is the value. |
| O12.9 | 21 sites: `alg/disco/DisCoLayoutProvider.ts:43`; `alg/spore/OverlapRemovalLayoutProvider.ts:106`; `alg/spore/ShrinkTreeLayoutProvider.ts:26`; `core/RecursiveGraphLayoutEngine.ts:40,406`; `core/data/LayoutAlgorithmResolver.ts:80`; `core/data/LayoutDataContentAssist.ts:163,279`; `core/data/LayoutMetaDataService.ts:169,344,348,369,378,399`; `core/util/PropertyConstantsDelegator.ts:77`; `core/validation/GraphValidator.ts:111,111`; `graph/json/JsonMetaDataConverter.ts:69`; `graph/text/validation/ElkGraphValidator.ts:233,258,264` | `===`, `!==` | `LayoutAlgorithmData` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |

Counts (`LayoutAlgorithmData`): same 5, handled 3, differs 1, unreachable-differs 0.

## 13. `GraphIssue`

- **Java:** `equals` (`core/…/validation/GraphIssue.java:97-105`): `instanceof GraphIssue`, then `element == other.element` (identity), `message.equals(other.message)` (`String`), `severity == other.severity` (enum); `hashCode` XORs the element, message and severity hashes (`:108-110`).
- **Port:** `src/core/validation/GraphIssue.ts:113-127`: `===` on the three private fields (same tests: identity, `String.equals`, enum identity). `hashCode` uses `identityHashCode` for the element and severity (journaled: JVM identity hashes differ), which affects the order of a hashed container only; none is keyed by a `GraphIssue`.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O13.1 | `src/core/util/ElkUtilVisitors.ts:38` | `===` | `(() => Iterable<GraphIssue>) or undefined`; `'function'` | `core/…/util/ElkUtil.java:1115` (`visitors[i] instanceof IValidatingGraphElementVisitor`) | same | `typeof visitor.getIssues === 'function'`: not an instance comparison. It is the only `GraphIssue` row in `ts-all.tsv` (1 row); `java-eq.tsv` has no line on `GraphIssue` (its `java-eq-same.tsv` lines are `GraphIssue.java:101,109`, a `String.equals` and an identity `hashCode` inside the class). No `Set`, `Map`, `List` or `Objects.equals` takes an issue. |

Counts (`GraphIssue`): same 1, handled 0, differs 0, unreachable-differs 0.

## 14. `Property` (interface `IProperty`)

- **Java:** `equals` (`graph/…/properties/Property.java:102-108`): `obj instanceof IProperty`, then `this.id.equals(other.getId())`; `hashCode` is `id.hashCode()` (`:111-113`). `LayoutOptionData` implements `IProperty` and compares ids too (`:167-175`).
- **Port:** `src/graph/properties/Property.ts:88-98`: `isIProperty(obj)` (duck type: an object with a `getId` function; the file documents it as the stand-in for `instanceof`, no interfaces at run time), then `===` on the ids: a body mismatch, row O14.1. `hashCode` is `JavaString.hashCode(id)`.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O14.1 | `src/graph/properties/Property.ts:89` (`equals` body) | `isIProperty` | `unknown` | `graph/…/properties/Property.java:103` (`obj instanceof IProperty<?>`) | differs → needs-ruling (#191) | Separating input: `new Property("x").equals({ getId: () => "x" })`, or `property.equals(algorithmData)` with `algorithmData.getId() === "x"` (`LayoutAlgorithmData`, `LayoutCategoryData`). Java: `false` (not an `IProperty`); port: `true` (the duck type accepts any object with a `getId` function; documented at `Property.ts:6-10` as the stand-in for `instanceof`). Reach: API only: `Property` is exported (`src/index.ts:26`) with `equals(obj: unknown)`; no engine path passes such an object (the only `.equals` call on an `IProperty` receiver in `ts-typed.tsv` is `LayoutDataContentAssist.ts:163`, argument typed `IProperty<string>`; id-keyed containers use `PROPERTY`; the item 1 sites E31, E35, E36 compare `getId()` strings). A fix needs a run-time brand: a design call. |
| O14.2 | `src/core/util/adapters/ElkGraphAdaptersAbstractElkGraphElementAdapter.ts:50` | `===` on `getId()` | `string`; `string` | `core/…/util/adapters/ElkGraphAdapters.java:130` (`prop.equals(CoreOptions.PORT_BORDER_OFFSET)`; T2 E158) | handled | The port compares the ids `Property.equals` compares; both operands are `IProperty`. |
| O14.3 | `src/core/util/PropertyConstantsDelegator.ts:103` | `.get` (`JavaHashMap`) | `JavaHashMap<IProperty<unknown>, IProperty<unknown>>`; `IProperty<T>` | `core/…/util/PropertyConstantsDelegator.java:125,143,144` | handled | The map is a `JavaHashMap` with the `PROPERTY` strategy (id hash, id equality). Item 2 owns the container row. |
| O14.4 | `src/graph/properties/MapPropertyHolder.ts:23,54,116,140`; `src/graph/impl/EMapPropertyHolderImpl.ts:19,69-72`; `src/core/util/ElkSpacingsAbstractSpacingsBuilder.ts:65` | containers keyed by `IProperty` | `JavaHashMap<IProperty<unknown>, unknown>`; `EcoreEMap<IProperty<unknown>, unknown, …>`; `JavaHashMap<IProperty<number>, number>` | `graph/…/properties/MapPropertyHolder.java`; `core/…/util/ElkSpacings.java:148,157,164,218,230,240,252,291` | handled | Every `IProperty`-keyed container is a `JavaHashMap`/`EcoreEMap` with the `PROPERTY` strategy; there is no plain `Map`/`Set` keyed by an `IProperty` apart from the `ImmutableMap`s of row O14.5 (declaration grep over `src/` for `Map<…IProperty` and `Set<…IProperty`; `ConfigurationParser.ts:33,39` keys by `Side`). Item 2 owns the rows. |
| O14.5 | `src/core/util/ElkSpacingsAbstractSpacingsBuilder.ts:113-115` (`getFactors`); `src/core/data/DeprecatedLayoutOptionReplacer.ts:43,51` | `ImmutableMap.copyOf`/`of` (a `Map` subclass) | `ReadonlyMap<IProperty<number>, number>`; `ReadonlyMap<IProperty<unknown>, Rule>` | `core/…/util/ElkSpacings.java:208-209` (`ImmutableMap.copyOf(factorMap)`); `core/…/data/DeprecatedLayoutOptionReplacer.java:60,68` (`RULES.forEach`) | unreachable-differs | Java `ImmutableMap` looks keys up by `IProperty.equals`/`hashCode` (ids); the port's `ImmutableMap` extends the native `Map` (`guava/ImmutableMap.ts:20`), so `get`/`has` compare by identity. Separating input: `builder.getFactors().get(p2)` with `p2` a different `IProperty` of the same id as a key (a `LayoutOptionData`, or `new Property(id)`): Java finds the factor, the port answers `undefined`. No caller can build it: `getFactors` has no caller in `src/` outside tests or in the Java bundles (`grep getFactors`: the two declarations), and `ElkSpacings`' builders are not exported from `src/index.ts` (only `IndividualSpacings`). `RULES` is only iterated (`forEach`), in both languages; `DeprecatedLayoutOptionReplacer` is not exported either. |
| O14.6 | `src/graph/text/formatting2/ElkGraphFormatter.ts:275` | `.indexOf` | `EObjectContainmentEList<BasicEMapEntry<IProperty<unknown>, unknown>>`; `ElkPropertyToValueMapEntryImpl` | `graph.text/…/formatting2/ElkGraphFormatter.xtend:187` (`properties.indexOf(entry)`) | same | The operand is a map entry (an `EObject`), not an `IProperty`; EMF `EObjectEList` compares by identity (`BasicEList.ts:19`) and the entry class declares no `equals` (not among the 20 classes). |
| O14.7 | 22 sites: `alg/layered/options/LayeredSpacingsLayeredSpacingsBuilder.ts:28`; `alg/layered/options/Spacings.ts:133,148`; `core/debug/grandom/generators/ConfigurationParser.ts:96`; `core/util/ElkSpacingsElkCoreSpacingsBuilder.ts:28`; `core/util/internal/LayoutOptionProxy.ts:42,42`; `core/validation/LayoutOptionValidator.ts:65`; `graph/impl/EMapPropertyHolderImpl.ts:31,160`; `graph/impl/ElkPropertyToValueMapEntryImpl.ts:91,105`; `graph/json/JsonExporter.ts:251,272`; `graph/json/text/conversion/PropertyKeyValueConverter.ts:46`; `graph/json/text/conversion/PropertyValueValueConverter.ts:101`; `graph/text/conversion/PropertyKeyValueConverter.ts:35`; `graph/text/conversion/PropertyValueValueConverter.ts:173`; `graph/text/formatting2/ElkGraphFormatter.ts:275`; `graph/text/serializer/ElkGraphSemanticSequencer.ts:345,370`; `graph/text/validation/ElkGraphValidator.ts:106` | `===`, `!==` | `IProperty<…>` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |

Counts (`Property`): same 2, handled 3, differs 1, unreachable-differs 1.

## 15. `alg.common.TEdge`

- **Java:** `equals` (`alg.common/…/TEdge.java:44-52`): `instanceof TEdge`, then `Objects.equals(u, other.u) && Objects.equals(v, other.v)` or the same with `u`/`v` swapped (undirected; `KVector.equals` on the members); `hashCode` is `Objects.hashCode(u) + Objects.hashCode(v)` (`:55-57`). `alg.mrtree.graph.TEdge` is another class with no `equals` and gets no rows.
- **Port:** `src/alg/common/TEdge.ts:30-45`: the same two disjuncts through `JavaObjects.equals`, and `int32Add` of the member hashes. Bodies match.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O15.1 | `src/alg/common/TEdge.ts:34-35` (`equals` body) | `JavaObjects.equals` ×4 | `KVector` | `alg.common/…/TEdge.java:47-48`, `:56` (T2 E4, E12) | same | Same `Objects.equals` semantics (identity shortcut included) on `KVector` members. |
| O15.2 | `src/alg/common/NaiveMinST.ts:101` | `.delete` | `Set<TEdge>`; `TEdge` | `alg.common/…/NaiveMinST.java:116` (`edges.remove(nextEdge)`) | same | T2 E41: `edges` is `Sets.newLinkedHashSet(edgeList)` over the list copy of a `JavaHashSet<TEdge>` (`MinSTPhase.ts:58,65`, `MaxSTPhase.ts:40,47`), so no two elements are `TEdge.equals`; `next.edge` is an element taken from that same set (`findNextEdge` iterates `edges`), so identity removal removes what Java's `remove` finds. |
| O15.3 | `src/alg/common/NaiveMinST.ts:32,130`; `src/alg/common/BowyerWatsonTriangulation.ts:209`; `src/alg/spore/OverlapRemovalLayoutProvider.ts:66,69` | `JavaHashMap`/`JavaHashSet` calls | `JavaHashMap<TEdge, number>`; `JavaHashSet<TEdge>` | `NaiveMinST.java:54,59,76,88`; `BowyerWatsonTriangulation.java:155-156`; `OverlapRemovalLayoutProvider.java:86-87`; `alg.spore/…/DelaunayTriangulationPhase.java:56` | handled | Built with `TEDGE_STRATEGY` (`TEdge.ts:49`: `TEdge.hashCode`/`equals`). Item 2 owns the container rows. |
| O15.4 | 1 site: `alg/spore/p1structure/DelaunayTriangulationPhase.ts:37` | `===`, `!==` | `TEdge` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. The two other `null-check:TEdge` rows (`alg/mrtree/graph/TNode.ts:148,160`) are the mrtree `TEdge`, which is not one of the 20 classes. |

Counts (`alg.common.TEdge`): same 3, handled 1, differs 0, unreachable-differs 0.

## 16. `alg.common.Point`

- **Java:** `equals` (`alg.common/…/Point.java:80-90`): `obj == null` is `false`; `getClass() != obj.getClass()` is `false`; then `Objects.equals(x, p2.x) && Objects.equals(y, p2.y)` on `double` fields boxed to `Double` (`NaN` equals `NaN`, `-0.0` does not equal `0.0`); `hashCode` is `Objects.hash(x, y)` (`:93-95`).
- **Port:** `src/alg/common/Point.ts:52-71`: `null`/`undefined` guard, `Object.getPrototypeOf(obj) !== Object.getPrototypeOf(this)` for `getClass()`, then `doubleToLongBits` equality (canonical `NaN`, `-0.0` distinct) and an `Arrays.hashCode`-style hash. Bodies match field for field.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O16.1 | `src/alg/common/Point.ts:61` (`equals` body) | `doubleToLongBits` ×2 | `number` | `alg.common/…/Point.java:89`, `:94` (T2 E1, E7) | same | `Double.equals` ↔ bit equality with canonical `NaN`: no `-0.0`/`NaN` gap. |
| O16.2 | `src/alg/common/Point.ts:56` | `!==` | `any` (prototype); `any` | `alg.common/…/Point.java:84` (`getClass() != obj.getClass()`) | same | The Java operator is `!=` on `Class` objects (identity); the port compares the prototypes, which are identity-compared in the same way. |
| O16.3 | 9 sites: `alg/common/RectilinearConvexHull.ts:187,191,195,199,232,232`; `alg/common/RectilinearConvexHullRectangleEventHandler.ts:54,71,71` | `===`, `!==` | `Point` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. Both `Point` classes appear in `ts-typed.tsv` under one name; the import of each file decides (`alg/common/*` imports `./Point.js` of `alg/common`). No `Set`/`Map`/`indexOf` takes a `Point`. |

Counts (`alg.common.Point`): same 3, handled 0, differs 0, unreachable-differs 0.

## 17. `TTriangle`

- **Java:** `equals` (`alg.common/…/TTriangle.java:106-113`): `instanceof TTriangle`, then `contains(other.a) && contains(other.b) && contains(other.c)`, where `contains(KVector)` is three `Objects.equals` (`:139-141`): equal when the vertex sets match, in any order; `hashCode` is the vertex-order independent sum of `Objects.hashCode` (`:116-120`).
- **Port:** `src/alg/common/TTriangle.ts:89-102`: the same `contains` calls (`contains` tells `TEdge` and `KVector` apart with `instanceof`, `:110-123`) and the same sum with `int32Add`. Bodies match.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O17.1 | `src/alg/common/TTriangle.ts:92,111-122` (`equals` and `contains`) | `JavaObjects.equals` ×6 | `KVector`; `TEdge` | `alg.common/…/TTriangle.java:109,128-130,139-141` (T2 E13, E14, E15) | handled | The port calls `JavaObjects.equals`, i.e. `TEdge.equals`/`KVector.equals` with the `Objects.equals` identity shortcut Java has. |
| O17.2 | `src/alg/common/BowyerWatsonTriangulation.ts:141` | `!==` | `TTriangle`; `TTriangle` | `alg.common/…/BowyerWatsonTriangulation.java:120` (`other != triangle`) | same | The Java operator is `!=` (identity); both operands come from `invalidTriangles`. |
| O17.3 | `src/alg/common/BowyerWatsonTriangulation.ts:55,58,189` | `JavaHashSet` calls | `JavaHashSet<TTriangle>` | `BowyerWatsonTriangulation.java:85,88,134,143` (`add`, `removeAll`) | handled | Built with `TTRIANGLE_STRATEGY` (`TTriangle.ts:131`: `hashable()`); T2 E38. Item 2 owns the container row. |

Counts (`TTriangle`): same 1, handled 2, differs 0, unreachable-differs 0.

## 18. `alg.layered.compaction.recthull.Point`

- **Java:** `equals` (`alg.layered/…/compaction/recthull/Point.java:80-90`): identical to `alg.common.Point`: `null` and `getClass()` guards, then `Objects.equals` on the boxed `double` fields; `hashCode` is `Objects.hash(x, y)` (`:93-95`).
- **Port:** `src/alg/layered/compaction/recthull/Point.ts:52-71`: byte-for-byte the same body as `alg/common/Point.ts`; matches field for field.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O18.1 | `src/alg/layered/compaction/recthull/Point.ts:61` (`equals` body) | `doubleToLongBits` ×2 | `number` | `alg.layered/…/recthull/Point.java:89`, `:94` (T2 E2, E8) | same | Same as O16.1. |
| O18.2 | `src/alg/layered/compaction/recthull/Point.ts:56` | `!==` | `any` (prototype); `any` | `alg.layered/…/recthull/Point.java:84` | same | Same as O16.2: Java `!=` on `Class` objects. |
| O18.3 | 9 sites: `alg/layered/compaction/recthull/RectilinearConvexHull.ts:187,191,195,199,232,232`; `alg/layered/compaction/recthull/RectilinearConvexHullRectangleEventHandler.ts:54,71,71` | `===`, `!==` | `Point` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. `RectilinearConvexHull*.ts` in `recthull/` import `./Point.js` of `recthull`. No `Set`/`Map`/`indexOf` takes a `Point`. |

Counts (`alg.layered.compaction.recthull.Point`): same 3, handled 0, differs 0, unreachable-differs 0.

## 19. `LinearSegment` (inner class of `LinearSegmentsNodePlacer`)

- **Java:** `equals` (`alg.layered/…/p4nodes/LinearSegmentsNodePlacer.java:141-147`): `instanceof LinearSegment`, then `this.id == other.id` on an `int`; `hashCode` is `id` (`:150-152`).
- **Port:** `LinearSegmentsNodePlacerLinearSegment.ts:75-84` (class `LinearSegmentsNodePlacerLinearSegment`, imported as `LinearSegment`): `this.id === object.id`, `hashCode` returns `id`. Bodies match.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O19.1 | `src/alg/layered/p4nodes/LinearSegmentsNodePlacerCreation.ts:349` | `.equals` (`findIndex`) | `LinearSegment`; `LinearSegment` | `alg.layered/…/p4nodes/LinearSegmentsNodePlacer.java:410` (`List.remove(Object)`) | handled | `removeEqual` finds the first candidate with `segment.equals(candidate)`; #47 A5. |
| O19.2 | `src/alg/layered/p4nodes/LinearSegmentsNodePlacerBalancing.ts:239` | `!==` | `LinearSegment`; `LinearSegment` | `alg.layered/…/p4nodes/LinearSegmentsNodePlacer.java:690,708` (`segment != linearSegments[otherNode.id]`) | same | The Java operator is `!=` (identity); the port merges the two Java loops into `addEdge`. Both operands come from `linearSegments` (the same object graph). |
| O19.3 | `src/alg/layered/p4nodes/LinearSegmentsNodePlacerBalancing.ts:276` | `!==` | `LinearSegment`; `LinearSegment` | `alg.layered/…/p4nodes/LinearSegmentsNodePlacer.java:768` (`region1 != region2`) | same | The Java operator is `!=` (identity); both operands are `linearSegments[…].region()` results. |
| O19.4 | `src/alg/layered/p4nodes/LinearSegmentsNodePlacerCreation.ts:281`; `src/alg/layered/p4nodes/LinearSegmentsNodePlacerLinearSegment.ts:37` | `!==` | `LinearSegment` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`. `:37` prints its operand as `LinearSegmentsNodePlacerLinearSegment` and so is absent from the `null-check` tag of `ts-typed.tsv` (only `:281` is in it); found by a search of `ts-all.tsv` on the class name. |

Counts (`LinearSegment`): same 3, handled 1, differs 0, unreachable-differs 0.

## 20. `HyperEdgeSegment`

- **Java:** `equals` (`alg.layered/…/p5edges/orthogonal/HyperEdgeSegment.java:441-447`): `instanceof HyperEdgeSegment`, then `this.mark == other.mark` on a mutable package-private `int` (default 0); `hashCode` is `mark` (`:450-452`); `compareTo` is `mark - other.mark` (`:437`).
- **Port:** `HyperEdgeSegment.ts:400-410`: `this.mark === object.mark`, `hashCode` returns `mark`. Bodies match.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| O20.1 | `src/alg/layered/p5edges/orthogonal/HyperEdgeCycleDetector.ts:174,200,222` | `.delete` | `Set<HyperEdgeSegment>`; `HyperEdgeSegment` | `alg.layered/…/p5edges/orthogonal/HyperEdgeCycleDetector.java:165,172,206` (`unprocessed.remove`) | same | The Java set is a `TreeSet` (`Sets.newTreeSet(segments)`, `:152`), so `remove` uses `compareTo` (`mark - other.mark`), not `equals`/`hashCode`. `initialize` gives every segment a distinct mark `-1…-n` (`:99-101`), and a segment's mark is reassigned only after its own `remove` (`:165-166,172-173,206-207`), so a `remove` finds exactly the instance named. The port's `Sets.newTreeSet(segments, compareTo)` snapshot (`guava/Sets.ts:165-183`) deletes that instance by identity. |
| O20.2 | `src/alg/layered/p5edges/orthogonal/HyperEdgeSegmentSplitter.ts:107,115,134` | `new Set`, `.has`, `.add` | `Set<HyperEdgeSegment>`; `HyperEdgeSegment` | `alg.layered/…/p5edges/orthogonal/HyperEdgeSegmentSplitter.java:120,128,147` (`LinkedHashSet` `contains`, `add`) | same | Java hashes and compares by `mark`. The set is filled in `decideWhichSegmentsToSplit` from the dependencies that `HyperEdgeCycleDetector.detectCycles` returned immediately before (`OrthogonalRoutingGenerator.java:455-464`); `detectCycles` marks the segments of `edgeSegments` with mutually different values (`HyperEdgeCycleDetector.java:99-101,145-146`; the shifted sink marks `2n-t+1…2n` lie above the source marks `n+1…2n-t`, `:213-218`) and no mark changes before the set is consumed (new segments, mark 0, appear only in `split`, after `decide`). Two distinct segments of `edgeSegments` never share a mark, so `equals` is identity for every pair that can meet. |
| O20.3 | `src/alg/layered/p5edges/orthogonal/HyperEdgeSegmentSplitter.ts:178` | `!==` ×3 | `HyperEdgeSegment`; `HyperEdgeSegment` | `alg.layered/…/p5edges/orthogonal/HyperEdgeSegmentSplitter.java:187` (`!=` ×3) | same | The Java operator is `!=` (identity); `otherSegment` comes from the same `segments` list as the three operands. |
| O20.4 | 10 sites: `alg/layered/p5edges/orthogonal/HyperEdgeSegment.ts:292,292`; `alg/layered/p5edges/orthogonal/HyperEdgeSegmentDependency.ts:121,127,147,153`; `alg/layered/p5edges/orthogonal/OrthogonalRoutingGenerator.ts:315`; `alg/layered/p5edges/orthogonal/direction/NorthToSouthRoutingStrategy.ts:78`; `alg/layered/p5edges/orthogonal/direction/SouthToNorthRoutingStrategy.ts:78`; `alg/layered/p5edges/orthogonal/direction/WestToEastRoutingStrategy.ts:78` | `===`, `!==` | `HyperEdgeSegment` or null; `null` | the matching `== null`/`!= null` tests (a comparison with `null` is identity in both languages) | same | Comparison with `null`/`undefined`: no second instance is involved. |

Counts (`HyperEdgeSegment`): same 4, handled 0, differs 0, unreachable-differs 0.

## 21. Unresolved operands in generic helpers

Rows tagged `unresolved` (`any`, `unknown`, a type variable) in `ts-typed.tsv`. They matter only when a caller instantiates the helper with one of the 20 classes; the callers were checked and the result is in each row. They are not counted per class.

| # | TS file:line | pattern | operand types | Java file:line | verdict | reason |
| - | ------------ | ------- | ------------- | -------------- | ------- | ------ |
| OU.1 | `src/alg/common/networksimplex/NNodeChangeAwareArrayList.ts:31,51,57-61,81,86,120,124` | `.includes`, `.indexOf`, `.lastIndexOf` | `E[]`; `E` (type parameter) | `alg.common/…/networksimplex/NNode.java:215,242,247,264,273,311,316` (`contains`, `remove(Object)`, `containsAll`, `removeAll`, `retainAll`, `indexOf`, `lastIndexOf`) | same | #47 A9: the list is instantiated only as `ChangeAwareArrayList<NEdge>` (`NNode.ts:22,24`; Java `NNode.java:51,53`), and `NEdge` has no `equals`. Not one of the 20 classes. |
| OU.2 | `src/alg/layered/graph/{LEdge.ts:242,LNode.ts:451,LPort.ts:310}`; `src/alg/layered/compaction/components/OneDimensionalComponentsCompaction.ts:449`; `src/alg/layered/p3order/ForsterConstraintResolverConstraintGroup.ts:252`; `src/alg/layered/p5edges/orthogonal/HyperEdgeSegmentDependency.ts:177`; `src/alg/layered/p5edges/splines/{SplineEdgeRouterRanking.ts:28,SplineEdgeRouterSegments.ts:101}`; `src/alg/layered/InteractiveLayeredGraphVisitorLists.ts:22,27` | `.indexOf`, `===` in `contains` | `T[]`; `T` | the Java `List.remove(Object)`/`contains`/`indexOf` calls of the `same`-by-type group of `java-eq-same.tsv` (`list` kind, 133) | same | Generic helpers; every caller passes an identity class: `CNode`/`CGroup` (`OneDimensionalComponentsCompaction.ts:332,355,356`), `LEdge` (`LEdge.ts:94,118,140`), `LPort` (`LPort.ts:80`), `LNode` (`LNode.ts:93,109`), `ConstraintGroup` (`ForsterConstraintResolverConstraintGroup.ts:112,127`, `ForsterConstraintResolver.ts:423-424`), `HyperEdgeSegmentDependency` (`:122,148`), the spline router's `LEdge`/dependency (`SplineEdgeRouterRanking.ts:147`, `SplineEdgeRouterSegments.ts:141,323`), `ElkNode` (`InteractiveLayeredGraphVisitorChains.ts:95,103,131`). None is among the 20, and the 14 `list`-kind lines whose element is one of the 20 (or unresolved) are all rows here. |
| OU.3 | `src/alg/layered/intermediate/EndLabelPreprocessor.ts:145`; `…/NorthSouthPortPostprocessor.ts:137`; `…/loops/ordering/PortRestorerPortList.ts:175`; `src/alg/layered/p3order/{AbstractBarycenterPortDistributor.ts:318,SweepCopy.ts:151}`; `src/alg/layered/intermediate/HierarchicalPortConstraintProcessor.ts:164,165,204,254,259,277,282` | `===`, `!==`, `Map.get`/`.set` | `unknown` (`getProperty(InternalProperties.ORIGIN)`); `Map<unknown, LNode>` | the Java `==`/`!=` on `ORIGIN` values and `Map<Object, LNode>` keys of the same classes | same | Java `==`/`!=` is identity, and every value stored under `ORIGIN` is a graph element (`setProperty(InternalProperties.ORIGIN, …)` takes `ElkGraphElement`s (`ElkEdge`, `ElkPort`, `ElkNode`, `ElkLabel`, the graph) and layered elements (`LPort`, `LNode`, `LEdge`); none is among the 20). |
| OU.4 | `src/alg/mrtree/ComponentsProcessor.ts:356`; `src/alg/mrtree/intermediate/FanProcessor.ts:144`; `src/graph/json/text/serializer/ElkGraphJsonTransientValueService.ts:139,141`; `src/graph/text/serializer/ElkGraphTransientValueService.ts:169,171` | `!==` | `unknown`; `unknown`, `number`, `string` | `alg.mrtree/…/ComponentsProcessor.java:249` (`!=`); `FanProcessor.java` identity ids | same | `:356` is Java `getDefault() != getValue()` (identity in Java, so `!==` is the same test by construction); `FanProcessor` compares `Object` ids by identity; the serializer lines compare `unknown` against the number/string defaults `0` and `""` (item 2's `Double` question, not a class of the 20). |
| OU.5 | `src/emf/common/util/{BasicEList.ts:98,107,145,227,282,ECollections.ts:16}`; `src/emf/ecore/util/{EObjectEList.ts:76,154,185,212,219,EcoreEMap.ts:262}`; `src/graph/util/ElkGraphCopy.ts:131`; `src/alg/graphviz/dot/serializer/GraphvizDotSerializationDiagnostic.ts:70` | `===`, `.indexOf` | `E`; `this`; `EList<T>` | the EMF list calls behind `EList.contains`/`indexOf` | same | EMF lists compare by identity (`BasicEList.ts:19`); their elements are `EObject`s (`ElkNode`, `ElkEdge`, `ElkPort`, `ElkLabel`, property entries, `DotEObject`), none among the 20. `EcoreEMap.ts:262` removes an entry object from its bucket by identity. |
| OU.6 | `src/java/util/{LinkedList.ts:94,115,119,PriorityQueue.ts:77,120,HashStrategy.ts:77,JavaHashMap.ts:145,217,277,JavaHashMapTree.ts:36,72,142,162,176,182,190,JavaObjects.ts:34,41}`; `src/guava/{Sets.ts,Maps.ts,Table.ts,Multimap.ts,HashBiMap.ts,LinkedHashMultimap.ts,LinkedListMultimap.ts}` | generic `===`, `.indexOf`, `.has`, `Map`/`Set` | `E`, `K`, `V` (type parameters) | the Java calls on the same containers | handled | The helpers that compare by value take a `HashStrategy` (`JavaHashMap`/`JavaHashSet`/`Multimap.create(strategy…)`); the 20 classes meet them only with a value strategy (`hashable()`, `KVECTOR_STRATEGY`, `TEDGE_STRATEGY`, `TTRIANGLE_STRATEGY`, `PROPERTY`: rows O2.4, O2.5, O8.6, O14.3-O14.4, O15.3, O17.3; declaration grep for `identity<` and for `Sets.`/`Maps.`/`Multimaps.` factories with a type argument among the 20: none with an identity strategy). The shims `LinkedList.ts` and `PriorityQueue.ts` are instantiated with identity classes only (#47 § 2; `PriorityQueue<Group>`, `<LNode>`, `<FNode>`); the lone `KVectorChain` instance of `LinkedList` is O8.4/O8.7. `JavaObjects.ts:34,41` is `Objects.equals` itself (item 1). |
| OU.7 | `src/alg/layered/compaction/components/ComponentsToCGraphTransformer.ts:46,47,56,76,78,118,119,120,143`; `src/core/comments/{IBoundsProvider.ts:62-86,IDataProvider.ts:80-111,NodeReferenceMatcher.ts:47,184-259,CommentAttacher.ts:175-181}`; `src/core/LayoutConfigurator.ts:314,317`; `src/alg/layered/intermediate/BiLinkedHashMultiMap.ts:16-79`; `src/core/alg/{AlgorithmAssembler.ts,LayoutProcessorConfiguration.ts}`; `src/core/data/LayoutMetaDataService.ts:202-205,294-295`; `src/graph/util/ElkReflect.ts` | `new Map`, `new Set`, `.get`, `.set`, `.has`, `.add` | `Map<IComponent<N,E>, KVector>`, `Map<C, …>`, `Map<K, …>`, `Map<string, …>`, `Map<V, K>` | the Java maps of the same names | same | Keys are identity classes (`IComponent`, `ElkNode`/`ElkLabel` as `C`/`T`, `ElkGraphElement`, `LNode`, strings, enums, class objects); the 20 classes appear only as values (`KVector`, `Pair<CGroup,CNode>`). `BiLinkedHashMultiMap` is #47 row 3 (`V` = `LNode`). |

Counts (unresolved helpers): same 6, handled 1, differs 0, unreachable-differs 0.

## Java coverage: the 20 lines of `java-eq.tsv`

| Java file:line | kind | row |
| -------------- | ---- | --- |
| `core/…/util/adapters/ElkGraphAdapters.java:130` | equals | O14.2 |
| `core/…/RecursiveGraphLayoutEngine.java:203` | equals | O12.2 |
| `core/…/RecursiveGraphLayoutEngine.java:546` | equals | O12.3, O12.4 |
| `core/…/data/LayoutDataContentAssist.java:174` | equals | O11.2 |
| `core/…/data/LayoutMetaDataService.java:388` | equals | O11.3 |
| `alg.layered/…/p5edges/PolylineEdgeRouter.java:469` | equals | O8.5 |
| `core/…/data/LayoutMetaDataService.java:494` | list | O12.1 (handled by `d08b115b`, #120) |
| `alg.common/…/networksimplex/NNode.java:215,242,247,264,273,311,316` | list (7 lines) | OU.1 (#47 A9) |
| `alg.common/…/nodespacing/internal/NodeLabelLocation.java:373` | list | #47 A4, handled: `NodeLabelLocation.ts:403` `some((placements) => placements.equals(labelPlacement))`; `Set<NodeLabelPlacement>` is not one of the 20 classes |
| `alg.layered/…/p4nodes/LinearSegmentsNodePlacer.java:410` | list | O19.1 |
| `alg.layered/…/intermediate/HypernodesProcessor.java:178` | list | O8.4 (#47 row 1) |
| `alg.layered/…/intermediate/BiLinkedHashMultiMap.java:57` | list | #47 row 3, same: `BiLinkedHashMultiMap.ts:46`, `V` = `LNode`; see OU.7 |
| `alg.mrtree/…/intermediate/CompactionProcessor.java:165` | list | O2.3 |
| `alg.disco/…/transform/ElkGraphTransformer.java:692` | list | O8.7 (#47 row 2) |

The `equals` kind has 6 lines and the `list` kind 14 (one `NNode` row stands for 7 lines): 20 in all.

## Cross-references from item 1 (`1-entry-points.md`)

| T2 rows | what | row here |
| ------- | ---- | -------- |
| E1, E7 | `alg.common.Point` body | O16.1 |
| E2, E8 | `recthull.Point` body | O18.1 |
| E3, E9 | `ElkRectangle` body | O7.1 |
| E4, E12 | `TEdge` body | O15.1 |
| E13, E14, E15 | `TTriangle` `hashCode`, `contains(TEdge)`, `contains(KVector)` | O17.1 |
| E5, E10 | `Triple` body | O4.1, O4.2 |
| E6, E11 | `Quadruple` body | O5.1, O5.2 |
| E141 | `Maybe` body | O1.1 |
| E142 | `Pair` body | O2.1 |
| E153 | `PolylineEdgeRouter.java:469` | O8.5 |
| E154, E155 | `RecursiveGraphLayoutEngine.java:203,546` | O12.2-O12.4 |
| E156 | `LayoutDataContentAssist.java:174` | O11.2 |
| E157 | `LayoutMetaDataService.java:388` | O11.3 |
| E158 | `ElkGraphAdapters.java:130` | O14.2 |
| E31, E35, E36 | `Objects.equals(IProperty…)` | O14.1 (no `equals` call on an `IProperty`) |
| E41 | `NaiveMinST.java:60` `newLinkedHashSet` | O15.2 |
| E38, E39, E40 | `Sets.newHashSet` of `TTriangle`/`TEdge` | O17.3, O15.3 |

## Counts

| class | same | handled | differs | unreachable-differs | rows |
| ----- | ---- | ------- | ------- | ------------------- | ---- |
| 1. `Maybe` | 1 | 0 | 0 | 1 | 2 |
| 2. `Pair` | 2 | 3 | 0 | 1 | 6 |
| 3. `ExclusiveBounds` | 1 | 0 | 0 | 0 | 1 |
| 4. `Triple` | 1 | 0 | 0 | 1 | 2 |
| 5. `Quadruple` | 1 | 0 | 0 | 1 | 2 |
| 6. `LayoutOptionProxy` | 1 | 0 | 0 | 0 | 1 |
| 7. `ElkRectangle` | 2 | 0 | 0 | 0 | 2 |
| 8. `KVector` | 6 | 3 | 0 | 1 | 10 |
| 9. `Spacing` | 4 | 0 | 0 | 0 | 4 |
| 10. `LayoutCategoryData` | 2 | 0 | 0 | 0 | 2 |
| 11. `LayoutOptionData` | 1 | 3 | 1 | 0 | 5 |
| 12. `LayoutAlgorithmData` | 5 | 3 | 1 | 0 | 9 |
| 13. `GraphIssue` | 1 | 0 | 0 | 0 | 1 |
| 14. `Property` | 2 | 3 | 1 | 1 | 7 |
| 15. `alg.common.TEdge` | 3 | 1 | 0 | 0 | 4 |
| 16. `alg.common.Point` | 3 | 0 | 0 | 0 | 3 |
| 17. `TTriangle` | 1 | 2 | 0 | 0 | 3 |
| 18. `alg.layered.compaction.recthull.Point` | 3 | 0 | 0 | 0 | 3 |
| 19. `LinearSegment` | 3 | 1 | 0 | 0 | 4 |
| 20. `HyperEdgeSegment` | 4 | 0 | 0 | 0 | 4 |
| **per-class total** | 47 | 19 | 3 | 6 | 75 |
| 21. unresolved helpers | 6 | 1 | 0 | 0 | 7 |
| **all rows** | 53 | 20 | 3 | 6 | 82 |
