<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: docs-locale-refresh

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-13 with nobody present. Measurements come from `c7ed92f7`.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | `37` trees goldens; `24 layered goldens (27 since #68)` | counts as each mission left them; only 27 |
| [D2](#d2) | Name both scripts by full path beside their programs | scripts instead of programs; a warning about the bare run |
| [D3](#d3) | English first and frozen, then pages, then hashes | one member at a time |
| [D4](#d4) | One agent, inline; edits applied from a table of translations | 4 to 6 translation subagents |
| [D5](#d5) | The check: code spans and issue numbers equal to English | lint only; a new test in the repository |
| [D6](#d6) | #223 (broken include ranges) stays out | fix it here |

## D1: which counts the status paragraph states {#d1}

**The maintainer's ruling.** #218 proposes the current counts, approval accepts it, and the approving comment repeats it: "the status
paragraph states the current counts".

**Decision.** In `docs/architecture/overview.md:41`: "40 `trees` goldens" becomes "37 `trees` goldens", and in the 7h sentence "24
layered goldens" becomes "24 layered goldens (27 since #68)". Nothing else in the paragraph changes.

**Evidence.** `test/golden/trees.json` holds 37 and `layered.json` 27 entries. `docs/conformance.md`, `alg-trees.md` and
`alg-layered-compound.md` already say so. Outside the architecture pages no doc repeats the two phrases.

## D2: the recorder sentence {#d2}

**Decision.** `docs-site/guide/java-foundations.md:32`:

> Vectors are recorded by `tools/vectors/JavaVectors.java`, run by `tools/vectors/java-vectors.sh` (and by `GuavaVectors.java`, run by
> `tools/vectors/guava-vectors.sh`, for Guava 33.3.0-jre). They are frozen: regenerating them produces byte-identical files.

`docs/translation-rules-collections.md:265`, the cell: "`guava.json` (`tools/vectors/GuavaVectors.java`, run by
`tools/vectors/guava-vectors.sh`)". This is the form `docs/translation-rules.md` § Conventions uses since #134.

**Rejected.** *Scripts instead of programs*: #200 asks for the scripts beside the programs. *A sentence on why a bare `java` run is
wrong*: `translation-rules-collections.md` has it, and every added sentence is 23 translations nobody asked for.

## D3: the order {#d3}

**Decision.** #218 fixes it: every English edit, then each locale page once, then the hashes. After T1 the two English sources are
frozen. `overview.md` and `component-map.md` hash into one value, so a later English edit makes 23 finished pages stale again.

## D4: one agent, table-driven edits {#d4}

**Context.** Per locale: one table row, one paragraph, two counts, one sentence, two hashes. The structure is the same in all 23
architecture pages (53 table lines; the `grandom.md` row on line 19; the `grandom.md` paragraph last before the fourth `##`).

**Decision.** Write the translations into one data file under `$TMPDIR` and let a small script insert them, failing on any anchor
that does not match exactly once. One writer keeps the wording consistent.

**Rejected.** *Subagents*: earlier refreshes used them for whole pages. Here the text is about 120 words per locale, and the
justification test of `rules/parallelism.md` finds no bottleneck.

## D5: how a translation is checked {#d5}

**Decision.** Three checks: the site's own lint (links, fences, `sourceHash` form), the [locale check](locale-check.md) (the multiset of
inline code spans and of issue numbers equals the English sources), and a read-back of every changed hunk against the English.

**Evidence.** Today the locale check names, in every locale, exactly the spans `681df9d6` added and nothing else; only `et` has three
extra spans (`loops` twice, `options` once) from its original translation. So it fails before the work and passes after it.

**Rejected.** *A permanent test*: a failing staleness check is out of scope in #218 ("a separate decision for the maintainer"), and a code-span
test would have the same effect on the next English edit.

## D6: the broken English include ranges {#d6}

**Context.** `docs-site/guide/architecture.md` includes `overview.md{62,70}` and `{85,}`. Both start on a closing fence since
`681df9d6`, so the built English page shows "Key flows" as a code block. The wrapper is not hashed, and the locale pages are right.

**Decision.** Filed as #223 (`follow-up`, `cause:stale-doc`) and left there: the queue rules send new defects to an issue, and #218
names no change to the wrapper. T1 keeps the line count of `overview.md`, so this mission makes it neither better nor worse.

## Operational readiness

Reversible: revert the commit. No code, API, schema, log or metric. Failure mode: a wrong translation, which a reader reports; the
English page stays the reference, and the stale banner goes away only with a matching hash, so a hash must never be refreshed
on a page whose text was not brought up to date.
