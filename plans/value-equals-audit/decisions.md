<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: value-equals-audit (issue #121)

These decisions are locked for this mission. If execution finds a contradiction, stop 4 fires
([stop-conditions.md](stop-conditions.md)).

## D0: what done means, and the umbrella {#d0}

#121's "Done when" is the exit: three tables (Java cite, TS cite, verdict per row), and every `differs` row fixed or
filed. #120, the construct's one known site, landed on this branch as `d08b115b` (`LayoutMetaDataService.ts:140`). It
becomes a `handled` row of item 3 here, and is not reworked.

The umbrella #185 (`Subsumes: #120 #121`) is labelled `needs-ruling` and is not approved. #121 is `queue:ready` on its
own, and its comment says its labels stay until the maintainer approves #185. If #185 is approved before this mission
starts, the umbrella's mission owns #121 (stop 5).

## D1: enumerate both sides by type {#d1}

**Java.** Rerun `EqCalls2.java` (`.agent-notes/value-equals-audit-planning.md`), #47's javac Tree program widened to
every call on a collection, stream or iterable receiver, the static helpers and every `equals`. Input: the 39
`src`/`src-gen`/`xtend-gen` directories of the 18 in-scope bundles in the oracle worktree. Classpath: the oracle jars
plus the third-party bundles. Then narrow `filt.mjs`'s value-type test to:

- the 20 classes that declare `boolean equals(` (list in [batch-2/T4-overrides.md](batch-2/T4-overrides.md));
- `Double`/`Float`, where Java's `equals` (`-0.0` ≠ `0.0`, `NaN` = `NaN`) differs from JS SameValueZero and `===`;
- `List`/`Set`/`Map`/`Collection` used as keys or elements (value `equals`);
- `Object` and type variables, resolved by hand to their instantiation.

`String`, `Integer`, `Long`, `Boolean`, `Character`, enums, `Class`, arrays, EMF objects and classes without an
override compare the same in both languages (identity or primitive value). They need no row, only a count.

**TS.** A throwaway LSP client drives `node_modules/@typescript/typescript-darwin-arm64/lib/tsc --lsp --stdio`. It
hovers the operand of every non-test `src/` site that ast-grep finds for `$A === $B`, `$A !== $B`,
`.includes`/`.indexOf`/`.lastIndexOf`, `.has`/`.get`/`.set`/`.add`/`.delete`, `new Set(...)` and `new Map(...)`. It
prints `file:line`, the pattern and the hover type. Rows whose type names one of the 20 classes (or `number` for item
2's `Double` keys) feed T3 and T4.

Both programs stay in `audit/README.md` (§ "Programs"), and their outputs go under `$TMPDIR/v121/`. Nothing goes into
`tools/`: neither program has a second user, as with #47's.

**Evidence.** The planning run: 10,791 Java calls in 2.9 s; 1,868 equality-relevant; 768 with a value or unresolved
type. LSP hover gives `const found: Pair<number, number>` in 7 ms. The counts are in the planning note.

**Rejected.**
- grep alone: not type-driven, and #47 set the bar at typed enumeration.
- A CodeQL query: the local JS database has no TS types (the probe returned 0 rows, and `getType` is deprecated).
- #47's rename trick: it finds method calls, not `===` operands.

## D2: rows and verdicts {#d2}

- **Item 1** (other entry points): one row per call site, for `Objects.equals`/`hash`/`hashCode`, `Stream.distinct`,
  `Collectors.toSet`/`toMap`/`groupingBy`, `Sets.newHashSet`/`newLinkedHashSet`/`intersection`, `ImmutableSet.of`/
  `copyOf`, `Collections.disjoint`/`frequency`, and the Guava/`removeIf`/`Arrays.asList` forms #121 names.
  - An entry point with zero calls gets one row that cites the enumeration.
  - The `equals` bodies of the 20 classes themselves (for example `Objects.equals(double, double)` in `ElkRectangle`,
    `Point`) are item 3's, and are cross-referenced, not duplicated.
- **Item 2** (`Set`/`Map` receivers): one row per container, at its declaration (field, local or factory result). It
  lists the key or element type, the Java kind (Hash, LinkedHash, Tree, Enum, Multimap, BiMap), the AD-10 inventory id
  (V/I/E number, or "none"), the port's container and its strategy.
  - All calls on one container are one row, and the row cites the call count.
  - Containers keyed by a type that compares the same (D1) are counted per kind, without a row.
- **Item 3** (overrides): one row per class per port comparison site where an instance meets `===`, `!==`,
  `includes`, `indexOf`, a plain `Set`/`Map` key, or `Array.prototype` membership. A class with no such site gets one
  row saying so, with the LSP evidence.
- **Verdicts** (#47's vocabulary):
  - `same`: identity `equals`, or JS equality coincides for every value that can arrive;
  - `handled`: the port calls `equals`, or uses `JavaHashMap`/`JavaHashSet` with a matching strategy;
  - `differs`: an input exists for which the two answer differently, reached through a public entry (a layout, a
    parser, an importer, `LayoutMetaDataService`);
  - `unreachable-differs`: the two would differ, but no caller can build the state. The reason must be a proof
    (AST-proven, as the fork-issue standard asks for dead code), not "unlikely".
  - A `Double`/`Float` key is `differs` only if `-0.0` (or a second `NaN` bit pattern, where it matters) can reach it.

## D3: fix each `differs` row test first, at the call site, up to six {#d3}

For each `differs` row, in order of reach (a layout or import path first, then API-only):

1. Diagnosis artifact in the journal (mechanism, origin `file:line`, causal chain, ruled out).
2. An oracle probe: a single-file Java program on the oracle classpath (the one-liner of
   `.agent-notes/layouter-equals-planning.md`), run without `-ea`, and its source in `.agent-notes/value-equals-audit.md`.
   Its output is the expected value (AD-13).
3. A new case in the call site's colocated test, red first, with the red line journaled.
4. The fix at the call site, copying a precedent: `some((x) => a.equals(x))`/`findIndex` for a list, or `JavaHashMap`/
   `JavaHashSet` with an existing strategy (`hashable()`, `KVECTOR_STRATEGY`, `DOUBLE`) for a hashed container. Where
   AD-10 makes an iterated value-hashed container a `JavaHashMap`, the order follows the model.
5. Green, scoped gate, one commit per row (`fix(<bundle>): …`).

**Cap.** At most six fixes. If the tables yield more than six `differs` rows, fix the six with the widest reach. List
the rest, with their diagnosis so far, in one `follow-up` issue with `cause:translation-gap`, after
`gh issue list --search` (queue rule). `unreachable-differs` rows are not fixed; they go in the same issue only if the
proof is weaker than AST level.

**Rejected.**
- A value-comparing list or set type shared by every site: a data-model change, and API the Java does not have.
- Filing every `differs` row without fixing it: the queue rule says to fix the class in-mission when it is in the
  bundle, and every site here is in an in-scope bundle.
- Unlimited fixes: each needs an oracle probe and red/green evidence, so beyond six the mission outgrows its 4 h box.

## D4: draft the translation rule, do not adopt it {#d4}

`docs/translation-rules.md` § 6.1 covers `equals`/`hashCode` **keys** only. No row covers `contains`/`indexOf`/
`remove(Object)` on lists, or `===` on value classes. `audit/README.md` ends with a draft rule (a Java concept, the TS
form, the precedents), and T6 posts it on #121. Editing `docs/translation-rules*.md` is the maintainer's call (#185
"Out of scope"; queue rule "draft the rule there").

## D5: counts are inventories (ruling R1) {#d5}

#121's "329 of the 845 calls" and § 6.1's "21 `equals` and 21 `hashCode` overrides" are inventories. The planning
enumeration finds 20 classes with `boolean equals(` in the 18 bundles, and a wider method set than #47's. The audit
states its own counts with the commands that produce them, and journals the difference (ruling R1).
`docs/translation-rules.md` is not edited (D4; P4 is not in force). If its count is stale, comment on an open
`cause:stale-doc` issue after `gh issue list --search "translation-rules"`, or file one `follow-up` with that label.

## D6: no ref, no recorder, no oracle patch {#d6}

Probes are throwaway programs in `$TMPDIR`; their sources go in the agent note. No recorder's input changes unless a
fix changes what a recorder's port-side replay computes. In that case a replay test fails, and stop 3 applies. Gate 7
expects `test/golden/refs/` byte-identical to the base.

## Auto-confirmed (unattended)

Planned by `/plan-mission --unattended next --branch chore/issue-queue` on 2026-11-26. `next` resolved to #121: no open
`queue:planned` issue, and #121 is the lowest-numbered open `queue:ready` issue. It has no "Blocked by" line and no
`needs-ruling` label.

- **D0** (plan #121 alone, not wait for #185): #185 is `needs-ruling`; #121 is `queue:ready` on its own; #120, its
  other member, has landed. Rejected: parking #121 on an unapproved proposal (no ruling reserves the audit for the
  maintainer). "Done when" is explicit, so the issue is not parked for want of a definition.
- **D1** (typed enumeration on both sides): evidence is the planning run (10,791 typed Java calls) and the LSP hover
  probe. Rejected options and their evidence are in D1.
- **D2** (rows per container for item 2, per site for items 1 and 3; #47's four verdicts): matches #47's tables, which
  the maintainer accepted, and #121's "every receiver whose key or element type has a value `equals`". Rejected: one row
  per call (768 rows, 178 of them one `ComponentGroup` multimap), which buries the verdicts.
- **D3** (fix in-mission, cap six): the queue rule "fix the class" and #121's "fixed or filed" both allow it. The cap
  keeps the 1-4 h box. Rejected: file-only, or no cap.
- **D4-D6** follow #185's "Out of scope", ruling R1 and the AD-13/AD-3 rules. They choose nothing new.
