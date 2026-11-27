<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: layouter-equals (issue #120)

These decisions are locked for this mission. If execution finds a contradiction, stop 4 fires
([stop-conditions.md](stop-conditions.md)).

## D0: what done means, and the class {#d0}

#120's "To do" has two numbered items, the test and the fix, and both are in scope. The queue rule "fix the class, not
the site" is met as follows:

- The construct, Java value `equals` in a collection call, already has its audit issue, #121, with #120 as its example.
- The umbrella #185 (`Subsumes: #120 #121`) is labelled `needs-ruling` and is not approved. Its acceptance item for
  #120 is #120's own text, so this mission completes that item.
- In this bundle's directory, `ast-grep run -l ts -p '$A.includes($B)' src/core/data` and `-p '$A.indexOf($B)'` find
  one membership call on an ELK element type, `:139`; the other hit is a string `includes`
  (`LayoutDataContentAssist.ts:132`).
- `plans/linkedlist-int32-cleanup/audit.md` § 4 checked every Java list call on a value-equal element type: A3 is the
  only `differs` row.

So no new audit issue is filed. T2 comments on #185 that its #120 item has landed on the branch.

## D1: two tests, oracle values, written first {#d1}

**Context.** The issue's oracle run uses `LayeredMetaDataProvider`. In the Java the service's first registration comes
from `ServiceLoader`, so only the state after a later registration compares. The port has no `ServiceLoader`. The test
file resets the singleton around each case (`LayoutMetaDataService.unload()` in `beforeEach`/`afterEach`).
Module-boundary fitness skips `*.test.ts` (`test/architecture/module-boundaries.fitness.test.ts:162`), so a core test may
import the layered provider.

**Decision.** Append two cases to `describe('LayoutMetaDataService registration')`:

1. **Stub case (registry-independent).** Register two providers. The first registers category `t.cat` and algorithm
   `first = algorithm('t.x', 't.cat')` (the file's helper; it sets a stub factory, which the port's `InstancePool`
   assert needs). The second registers `second = algorithm('t.x', 't.cat')`. Then expect:
   - `getCategoryData('t.cat').getLayouters()` to have length 1;
   - its `[0]` to be `first` (`toBe`);
   - `getAlgorithmData('t.x')` to be `second` (`toBe`).
2. **Issue case.** Register `new LayeredMetaDataProvider()` twice. Then expect:
   - `getCategoryData('org.eclipse.elk.layered').getLayouters().map((a) => a.getId())` to equal
     `['org.eclipse.elk.layered']`;
   - its `[0]` not to be `getAlgorithmData('org.eclipse.elk.layered')`, because the category keeps the stale first
     instance.

**Evidence (planning probe, oracle `8bca22f4` + 0001-0004, JDK 21.0.1, no `-ea`; source in
`.agent-notes/layouter-equals-planning.md`):**

```
layered reg 1: layouters=1 sameAsCurrent=false
layered reg 2: layouters=1 sameAsCurrent=false
stub reg 1: layouters=1 isFirst=true current=true
stub reg 2: layouters=1 isFirst=true current=true
```

The port, same steps, before the fix:

```
layered reg 1: layouters=1 sameAsCurrent=true
layered reg 2: layouters=2 sameAsCurrent=false
```

So red is expected as length 2 in both cases. The port's stub run without a factory hit the `InstancePool` dev-assert,
which is why the case uses the helper. Layered reg 1 differs only because of `ServiceLoader`, so it is not asserted.

**Rejected.** The layered case alone: it depends on a second bundle's provider and cannot pin "first instance" by
identity. The stub case alone drops the issue's own oracle evidence. Asserting the state after one registration: the
Java's first explicit registration is its second (ServiceLoader), so no port state corresponds to it.

## D2: `some` with `algorithm.equals(listed)` at the call site {#d2}

**Decision.** `:139` becomes `category !== null && !category.getLayouters().some((listed) => algorithm.equals(listed))`.
Java's `ArrayList.contains(o)` is specified as `o == null ? e == null : o.equals(e)` (Javadoc `Collection.contains`).
`algorithm` is non-null here because it comes from the map values, so the receiver is the argument, as in Java. Add no
comment beyond a short one naming `LayoutAlgorithmData.equals` (ids), as the precedents do.

**Rejected.** A `LayoutCategoryData.containsLayouter` helper adds API the Java lacks (YAGNI). Changing `getLayouters()`
to a value-comparing list type would be a data-model change for one caller. `findIndex(...) >= 0` is equivalent but
longer.

## D3: keep the runner's guards, and give the Java's reason {#d3}

**Context.** `registerTestAlgorithms` (`test/helpers/layout-test-runner.ts:278-286`) registers force and stress only when
their algorithm id is absent. Its comment and `alg-layered-compound.md:356-357` say the guards exist because of #120.
The Java registers its whole provider list once, behind `private static boolean initialized`
(`PlainJavaInitialization.java:62-90`).

**Decision.** Keep the code. Reword the comment's last sentence and the doc sentence so they say each provider is
registered once, as `PlainJavaInitialization`'s `initialized` flag does. Name the flag and drop the #120 reason.

**Rejected.** Removing the guards: a second registration would still replace the map's algorithm data and re-run
`applyDependencies`. That departs from the Java's register-once, and it changes code no test asked to change. Leaving
the comment as it is: it would then state a reason that no longer holds (stale doc).

## D4: no ref, no recorder, no oracle patch {#d4}

No recorder registers a provider twice, so gate 7 expects `test/golden/refs/` byte-identical to the base. The planning
probe was a throwaway program in `$TMPDIR` and needs no patch.

## Auto-confirmed (unattended)

Planned by `/plan-mission --unattended next --branch chore/issue-queue` on 2026-11-26. `next` resolved to #120: the
lowest-numbered open `queue:ready` issue, with none `queue:planned`, no "Blocked by" line and no `needs-ruling`.

- **D0** (plan #120 alone, not wait for #185): #185 is `needs-ruling`, and #120 is `queue:ready` on its own. Waiting
  would park ready work on an unapproved proposal. If #185 is approved first, this mission has done one of its two
  items. Rejected: parking #120 (no ruling reserves it), and folding #121's audit in (not approved).
- **D1-D4** as above, each with its rejected options and evidence.
