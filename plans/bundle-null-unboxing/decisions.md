<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: bundle-null-unboxing

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-18 with nobody present, at `f63121f9`. Every trial edit was reverted.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | `alg.common` gets one constant for the `PortAdapter` text; each other file names its own | a constant per file; moving all texts to `Unbox.ts` |
| [D2](#d2) | § 2 of #220 is in scope, `alg.layered` included, and what it finds is fixed here | E1-E7 only, with a second audit issue |
| [D3](#d3), amended | Four Java searches and one TypeScript-checker search; search 6, over the byte code, since 2026-12-19 | #220's grep alone |
| [D4](#d4) | A site is fixed when a layout or a public call can put the null there | fix every nullable type; fix only what a layout reaches |
| [D5](#d5), amended | `BKAlignedLayout.blockSize` and `innerShift` keep their 0; only `innerShift` does since 2026-12-19 | null arrays and an unboxing at 25 reads |
| [D6](#d6) | No new fork issue for E1-E7 | one per site |

**Irreversible changes:** none.

## D1: the message sources {#d1}

E1-E3 are three files with the text `PROPERTY_RETURN_VALUE('org.eclipse.elk.core.util.adapters.GraphAdapters$PortAdapter')`.
**Decision:** `src/alg/common/CommonUnboxSources.ts` exports it as `PORT_ADAPTER_PROPERTY`, after the model of
`LayeredUnboxSources.ts`. For E4-E7 the owner is `org.eclipse.elk.graph.ElkNode`: the two vertiflex files share one exported
constant, and `core` has its own. *Rejected:* texts of ELK classes in `src/java/`, which knows nothing of ELK types.

## D2: the search is part of the work {#d2}

#220 is titled an audit, and its § 2 says what was not searched, with the search to start from. The queue rule is "fix the
class, not the site". **Evidence that it fits one mission:** the type search gives 251 lines in all bundles. In the port, a
checker script finds 122 nullable-number reads outside plain arrays under ELK directories. With all 122 turned into a throw, the
whole package suite met a null at one of them, `PartitionMidprocessor.ts` (`sortedPartitionIDs[0]!`), where Java unboxes
nothing and a test pins the layout. So most rows are short proofs, and few fixes are expected.

## D3: the searches {#d3}

Run 1-4 over the Java of the 18 in-scope bundles in the oracle worktree, and 5 over the port:

1. #220's grep for generic types with a boxed argument. Planning: 251 lines; per bundle in [sites.md § 2](sites.md#counts).
2. Boxed arrays: `grep -rnE '\b(Integer|Double|Boolean|Float|Long)\[\]'`. Planning: 6 lines, all in `BKAlignedLayout.java`.
3. Methods that return a box. Planning: 19 lines; four in `alg.layered` can matter (`getBarycenter`, `getRank`, `applyCuts`,
   `hasNestedGraph`), and the rest are `Rectangle2D.Double`, EMF switches and a bundle out of scope. In Xtend:
   `JsonImporter.globalX/Y`, `adjustX/Y`, `JsonAdapter.optDouble`.
4. Lambdas with a boxed result whose call is unboxed: `Function<…, Double>`, `Function<…, Boolean>`, `BinaryOperator<Double>`.
5. `node plans/bundle-null-unboxing/probes/nonnull.mjs packages/elk-engine`: each `expr!` that makes a nullable number or boolean
   into a plain one. `INDEX` rows on `number[]` or typed arrays have no null in Java (a primitive array or a full list) unless
   the Java array is boxed; `OTHER` rows and `(number | null)[]` rows are read one by one.

The Java searches are the authority: a TypeScript type that hides the null (E1-E7 are such) does not show in search 5.

**Amended 2026-12-19 (T3).** Search 6, `probes/unboxings.py`, lists every unboxing call in the byte code of the oracle jars (1,245), and
with `--lambdas` the six that the lambda metafactory adds at run time. The rows of `unboxing-collections.md` follow it, and
`probes/citations.py` checks that each of the 477 that are no property read is cited; searches 1-5 are the cross-check.

## D4: which sites are fixed {#d4}

A row is `diverges`, and is fixed, when a null box can be there in a state that
(a) a layout of a graph text, of ELK JSON or of a model with options set through the API produces, or
(b) public Java constructors, setters and methods produce (a missing map key, an unset slot, `new Pair<>()`).

A row is `caller's null`, and is listed but not fixed, when the only null is one that a caller passes as a boxed argument or as
an element of a collection argument, for example `AggregatedMatchDecider.max(Collection<Double>)`. The port's signature says
`number` there, so TypeScript refuses the call. An option value is not such an argument: the property map erases the type.

Any other row is `non-null`, `no-unboxing`, `shimmed` or `shimmed (inline)`, as in
`plans/forster-null-barycenter/unboxing-audit.md` § Classes, with a cited test, assignment or default as the reason.

*Rejected:* fixing only what a layout reaches: #205 fixed direct-call rows too, and `BKCompactor.java:142` was first known
from hand-built input and later found in layouts (#148).

## D5: the two filled arrays {#d5}

Java allocates `new Double[nodeCount]` (nulls), the port `fill(0)`. **Evidence:** `BKAligner.java:72-78` assigns
`innerShift` of every node of every layer, `insideBlockShift` (`:173-234`) assigns `blockSize` of every block root, and both run
before any read. The fields are package-private in Java, so D4 (b) does not apply. With `fill(NaN)` the `alg.layered` suite fails in
three tests only, on alignments built by hand without `innerShift`: two long chains in `BKCompactor.test.ts` and
`BKCompactor.stack-depth.test.ts`, and the `java:142` case, whose JVM probe (`Bk.java`) sets `innerShift` itself. **Decision:** keep
the arrays and class them `non-null` with this proof. T3 checks the proof against all callers; a caller that reads first
turns the row into `diverges`.

**Amended 2026-12-19 (T3, T5): wrong for `blockSize`.** The three stage methods are public, and `verticalAlignment`, `horizontalCompaction`,
`layoutSize` without `insideBlockShift` reads an unset slot on the JVM (row C5 of `unboxing-collections.md`). The port fills `blockSize` with null and
unboxes it in `layoutSize`. `innerShift` stays filled with 0: `BKAligner` sets each slot before it reads it, and every other reader first needs the
`root`, `align` or `y` of the same node, which no public call sets before `verticalAlignment` has set the node's `innerShift`.

## D6: the ELK side {#d6}

Ruling R2 asks for a fork issue per ELK defect. knowvah/elk#42 (null-valued options) already lists the border offset and the
vertical constraint, and knowvah/elk#43 lists `TopdownSizeApproximator.java:104-111`. A defect that T3 or T4 finds gets its own
fork issue under R2, after a search.
