<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the three English edits

**Context.** [D1](../decisions.md#d1), [D2](../decisions.md#d2), [D3](../decisions.md#d3).

**Read.** `docs/architecture/overview.md:41` (one very long line); `docs-site/guide/java-foundations.md:30-33`;
`docs/translation-rules-collections.md:255-268`; `docs/translation-rules.md` § Conventions, the "Proof" item (the form to follow).

**Writes.** Those first three files.

## Steps

1. Save the [locale check](../locale-check.md) and run it on the unchanged tree. Journal the red state: 23 architecture pages `STALE` with
   the spans of `681df9d6`, 23 `java-foundations` pages `hash ok; equal`.
2. Confirm the counts: `golden` has 37 entries in `packages/elk-engine/test/golden/trees.json` and 27 in `layered.json`.
3. `overview.md:41`: "40 `trees` goldens" → "37 `trees` goldens"; "24 layered goldens" → "24 layered goldens (27 since #68)". Both phrases
   occur once.
4. `java-foundations.md:32`: the sentence of D2, wrapped like the rest of the page.
5. `translation-rules-collections.md:265`: the cell of D2. Prettier realigns the table.
6. Run `npx prettier --check` on the three files, then read `git diff -w`.

**Interface output (T2, T3, T4).** The final bytes of the two English sources. T4 hashes them.

## Acceptance

- Given the three files, when `git diff -w --stat` runs, then only they changed, and `overview.md` has one changed line and the same line count
  (its include ranges in `docs-site/guide/architecture.md` must not move, #223).
- Given `grep -rn 'GuavaVectors.java' docs docs-site --include='*.md'`, then both #200 sites name `tools/vectors/guava-vectors.sh`.
- Given the locale check after this task, then every page is `STALE`, and the missing spans and issue numbers are exactly the text T2 and T3 add.

**Quality bar.** `npx prettier --check` on the three files; `npx vitest run docs-site/test` green.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs: state current golden counts and recorder scripts` (per task; squashed at the end).
