<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: layered-null-unboxing

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-12 with nobody present. Measurements come from `c20f9b02`; every trial edit was reverted.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | One module with the `getProperty` source texts of `alg.layered` | a constant per file |
| [D2](#d2) | Ruling 1: the fixtures gain the missing property, at the smallest scope | change the minimizer type; leave the reads |
| [D3](#d3) | `PartitionMidprocessor`'s null sort joins the mission | a follow-up issue |
| [D4](#d4) | `JavaInteger.compareTo` for the two null comparisons; one message for the sort | reproduce the JDK's two sort messages |
| [D5](#d5) | C7 covers all eight cut unboxings | `:132` only |
| [D6](#d6) | Port `BKCompactor.java:142` | list it as unreachable |
| [D7](#d7) | Wrap every read a row names, also a dominated one; leave B37 raw | wrap only testable reads |
| [D8](#d8) | Two `knowvah/elk` issues: the median NPE, and null-valued options as one class | one issue per site; median only |
| [D9](#d9) | The rule: a summary-table row and a bullet in § 6.7 | a new section |
| [D10](#d10) | The other bundles: the three-step recipe; collection results listed as not searched | search them too; fix sites |

**Fixed by the maintainer, not decided here.** #205 was approved with two rulings: (1) for #189 the fixtures change and no
expected value does (also "Use option a" on #189); (2) the port-local `'Cannot unbox …'` messages of B18, B19, B25 and B26 stay.
**Irreversible changes:** none.

## D1: where the message sources live {#d1}

`PROPERTY_RETURN_VALUE('org.eclipse.elk.alg.layered.graph.LGraph')` is a constant in `ModelOrderCycleBreaker.ts`, and about ten
more files need it or the `LNode` one. **Decision:** `src/alg/layered/LayeredUnboxSources.ts` exports `LGRAPH_PROPERTY` and
`LNODE_PROPERTY`; `ModelOrderCycleBreaker.ts` uses it. A source used once stays in its file. *Rejected:* a constant per file repeats
one literal ten times. `InteractiveLayeredGraphVisitorConstants.ts` is the precedent for a port-local constants file.

## D2: the 16 tests of #189 {#d2}

**Evidence.** Trial with every read of [sites.md](sites.md) wrapped, whole package suite: the failures were the 16 tests #189 names
plus the two line-anchored tables (stop-conditions, push-forward), and nothing else. With the fixture changes below the test files
were green, with no expected value touched.

| Test file | Fixture change |
| --------- | -------------- |
| `ModelOrderBarycenterHeuristic.test.ts` | `layerOf`: `MAX_MODEL_ORDER_NODES` = `count` on the graph |
| `ModelOrderNodeComparator.test.ts` | `setup` of "by model order": `MAX_MODEL_ORDER_NODES` = 3 |
| `LayerSweepCrossingMinimizerCounting.test.ts` | the "count a pair of nodes" test: `MAX_MODEL_ORDER_NODES` = 4 |
| `LayerSweepCrossingMinimizerSweep.test.ts` | the two `MEDIAN` tests on `nested()`: `WEIGHT` = 1, 2 on the dummies of the two end layers, as `setFirstLayerOrder` leaves them (`MedianHeuristic.java:61-83`: 1 to n) |

The JVM returns the tests' values for the first two files once the property is set (#189, probe). For the sweep tests the expected
values are invariants (permutations, sums of the same counters), so the weights cannot change them.

**Scope.** Set the property in the fixture or the test that needs it, not in shared `nested()` or `twoLayers()`: the other users of
those builders do not need it. Each bare state stays covered by a new test that pins the JVM's exception.

## D3: the partition sort {#d3}

`PartitionMidprocessor.java:79-81` sorts partition IDs; with a null ID and at least one other ID the JVM throws, and the port
sorts the null as 0. Found at planning by a layout run (`partmid.elkt`). It is the same state and option as `PartitionPreprocessor.java:99`,
in the same bundle, and the queue rule is to fix the class. With the null ID alone nothing is compared and neither side throws.

## D4: null in `Integer.compareTo` {#d4}

**Decision.** Add `compareTo(value, anotherInteger, source)` to `src/java/lang/JavaInteger.ts`, from the Javadoc (numeric order; a
null argument is a `NullPointerException`). A null receiver gives `Cannot invoke "java.lang.Integer.compareTo(java.lang.Integer)"
because <source> is null`, a null argument `Cannot read field "value" because "anotherInteger" is null`. Both texts were observed on
the JVM; no OpenJDK source was read (AD-9).

**The sort's message.** The JVM has two. When the null ID comes first in hash order it is the argument text (`mid-1-null`,
`mid-2-1-null`, `mid-null-0`). When an earlier ID shares the null's bucket (0, 16, -1) it is `Cannot invoke
"java.lang.Comparable.compareTo(Object)" because "c1" is null`. The port throws the first text for both: the class and the place are
right, and the second text names a local of the JDK's comparator, chosen by hash buckets. `docs/conformance.md` states this; the
corpus verdict compares the class only (`both-throw`). *Rejected:* a `JavaHashMap` just to pick a message.

## D5: the cut list {#d5}

A null element of `WRAPPING_CUTTING_CUTS` is unboxed at eight places ([sites.md](sites.md#t4-cut-lists-and-class-shifts)), not only at
`:132` (C7). They are one value and two files, so all are ported (fix the class, not the site).

## D6: `BKCompactor.java:142` {#d6}

**Evidence.** The shift stays null when the class graph has a cycle. A search over the port with random hand-built alignments found
it in 3,512 of 240,000 layouts when blocks may cross, and in none of 800,000 when they may not, which is what `BKAligner` builds. The
smallest case throws on the JVM at `:142`. **Decision:** port it. `ForsterConstraintResolver.java:240` was ported on the same ground:
a direct call reaches it, and the message can be tested. No layout run is known to reach it, and the comment says so.

## D7: dominated reads {#d7}

`:86`, `:269`, `:247` and `:287` repeat a read that has just thrown or passed, so no input tests them alone. #205 asks for "each read",
so they are wrapped. `InteractiveLayeredGraphVisitor.java:636-637` (B37) is not in the issue, is proven non-null in the audit, and stays.

## D8: fork issues under R2 {#d8}

1. **The median NPE** (`MedianHeuristic.java:158`), as #205 asks.
2. **Null-valued options** (`ElkGraphImporter.java:131`, `:351`; `LGraphUtil.java:928`, `:933`; `PartitionPreprocessor.java:99`, `:107`,
   `:110`; `PartitionMidprocessor.java:79-81`): the grammar accepts `key: null`, `hasProperty` is `containsKey`, and the code unboxes.
   One mechanism, so one issue. It does not claim where the fix belongs.

Not filed: B2-B10, B28, B29, the cut list and `BKCompactor` (no layout run from a graph file reaches them).

## D9: the rule {#d9}

The row of #190 § 5 goes into the summary table, shortened to its columns, and a bullet in § 6.7 carries the detail: the HotSpot text,
`PROPERTY_RETURN_VALUE`, "`hasProperty` is `containsKey` and does not prove a non-null value", an `.elkt` `key: null` as the source of the
state, and that a hand-built fixture needs the properties the importer sets.

## D10: the other bundles {#d10}

#205 quotes #190 § 4's recipe (null-default properties, boxed declarations, `getProperty(…)!`). Sizes at planning, 16 bundles: 35
declaration lines, 15 `getProperty(…)!` reads. `Map.get`/`List.get` results are #190's separate bullet and not in #205's
acceptance. A type search gives 89 lines in these bundles and 134 in `alg.layered`. The new issue lists them as not searched, with the
search. Sites found are listed, not fixed (#205, out of scope).
