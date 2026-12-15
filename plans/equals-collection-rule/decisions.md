<!-- SPDX-License-Identifier: EPL-2.0 -->

# equals-collection-rule: decisions

## Auto-confirmed (unattended)

Recorded by an unattended `/plan-mission` run on 2026-12-14, base `b131455b` of `chore/issue-queue`. Each decision
takes the planner's recommendation; the rejected options and evidence are below it, for the maintainer to audit.

### D0. Plan the adoption, not a re-audit {#d0}

- **Decision:** the mission is the ruling on #185 (adopt the draft rule into `docs/translation-rules.md`). Both
  acceptance items are already done (`a71830e8`, `f2fda866`; parked comment of 2026-12-12), so nothing is re-audited.
- **Rejected:** re-running the typed audit of `plans/value-equals-audit/audit/README.md` § Method. Evidence: no added
  line since `f2fda866` has a comparison construct (parked comment); the ruling asks for the rule only.
- **Open question not answered:** the parked comment also asked whether to close #185. The branch merge closes it
  through `Refs:` as every queue mission does; the mission changes no label.

### D1. A new § 6.10 at the end of § 6 {#d1}

- **Decision:** add `### 6.10 equals at collection calls and comparisons` after § 6.9, one summary-table row pointing
  to `6.10`, and one bullet in § 6.1 pointing to it.
- **Rejected:** (a) rows inside § 6.1: its title is "as map keys", and the rule is about calls, so the title would
  change too; (b) a `6.1a` after § 6.1: no section in the file uses a letter suffix. Evidence: no document, test or
  `src/` comment links a § 6 anchor (`grep` for `translation-rules#6`, `§ 6.1` at planning: none), so either place is
  safe; 6.10 renumbers nothing.

### D2. Cite precedents by symbol {#d2}

- **Decision:** each precedent is cited as `Class.method` or a named constant or field, as resolved at planning:
  `LayoutMetaDataService.assignAlgorithmsToCategories`, mrtree `CompactionProcessor.placeWithinLevels`, `removeEqual`
  in `HypernodesProcessor` and in `LinearSegmentsNodePlacerCreation`, `NodeLabelLocation.fromNodeLabelPlacement`,
  `MapPropertyHolder`'s `PROPERTY`, `portIdMap` in `DotImporter.transform`, `MinSTPhase.nodeMap`
  (`KVECTOR_STRATEGY`), `GraphValidator`'s `#algorithmSpecificValidators`,
  `OrthogonalRoutingGeneratorConflicts.minimumDifference`,
  `EnumSet.equals`, `JavaObjects.equals`. Audit rows are cited as code spans of their `plans/` file.
- **Rejected:** the draft's `File.ts:line` cites. Evidence: Conventions of `docs/translation-rules.md` ("A data table
  may name a line in `src/` only if a test checks the construct on that line"; four tables do, this is not one).
  Markdown links to `plans/` are also rejected: the doc is `@include`d by VitePress and a link outside `docs-site/`
  risks a dead-link build failure; code spans are what § 6.8 already does (`plans/dev-assert/inventory.md`).

### D3. State the measured JDK 21 identity fact {#d3}

- **Decision:** § 6.10 states that the Javadoc defines `List.contains`/`indexOf`/`lastIndexOf`/`remove(Object)` via
  `Objects.equals(o, e)`, but JDK 21.0.1 `ArrayList` and `LinkedList` measured `o.equals(e)` with no identity shortcut,
  while `HashSet.contains` and `HashMap.get` find an element by identity first. The port matches both. Confidence
  MEDIUM (one black-box probe). T1 reruns the probe and journals it; T2 files one `follow-up` (`cause:evidence-gap`)
  for a committed JVM vector.
- **Planning probe** (class `V` with a non-reflexive `equals` holding `NaN`, one instance `n` added to each
  container): `LinkedList.contains=false indexOf=-1`, `ArrayList.contains=false indexOf=-1 lastIndexOf=-1`,
  `LinkedList.remove=false`, `ArrayList.remove=false`, `HashSet.contains=true`, `HashMap.get=1`,
  `Objects.equals=true`, `direct=false`. No OpenJDK source was read (AD-9).
- **Port side:** `JavaHashMap`'s lookup tests `e.key === k || this.strategy.equals(k, e.key)` (identity first, as the
  JVM hash containers); the list precedents call `equals` only (as the JVM lists).
- **Rejected:** (a) the draft as written ("as the Javadoc says (`o.equals(e)`)"): the Javadoc says `Objects.equals`,
  so the citation would be wrong; (b) adding the vector to `tools/vectors/JavaVectors.java` in this mission: a new
  recorder, ref and test are beyond the ruling, and no port site depends on the case (no defect found).

### D4. The `instanceof <interface>` row names #191's ruling {#d4}

- **Decision:** the row says a run-time brand (ruling on #191, option 4, 2026-12) and that, until #191 lands,
  `isIProperty` is the `getId` duck type of § 6.6, a known gap in `Property.equals` and `LayoutOptionData.equals`.
- **Rejected:** "open: #191" (stale: #191 is ruled); writing the rule as if the brand existed (it does not at the tip).

### D5. Element-side `equals` precedents {#d5}

- **Decision:** the list row prescribes the argument's `equals` and says the element's gives the same result for a
  symmetric `equals` (`Pair`, `KVector`, `EnumSet`), which is why the three element-side precedents are correct. No
  code changes.
- **Rejected:** rewriting the three sites to argument side: a `src/` change with no behaviour difference and outside
  the ruling.

### D6. Scope limits {#d6}

- No `CLAUDE.md` row (the ruling names `translation-rules.md`; CLAUDE.md links the full list), no fitness test, no
  `src/`, no ref, no oracle patch, no label change.
