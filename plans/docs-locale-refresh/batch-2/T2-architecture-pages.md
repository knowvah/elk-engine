<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the architecture pages

**Context.** [D1](../decisions.md#d1), [D4](../decisions.md#d4), [D5](../decisions.md#d5). `plans/docs-site/translation-spec.md` § Hard rules
and § Tone apply: never translate identifiers, code spans, file paths or product nouns.

**Read.** `git show 681df9d6 -- docs/architecture/overview.md` (the source text); in each locale page the `grandom.md` and `elk-json-text.md` table
rows, the three paragraphs on the text adapters, the 7h sentence and the 8a sentence. These already hold the locale's words for lexer, parser,
writer, serialize, evidence, runbook, port, hand-written, "same Xtext subset" and "The entry point is internal; see".

**Writes.** `docs-site/<l>/guide/architecture.md` for the 23 locales.

## The four edits per page

1. **Table row**, after the `grandom.md` row (line 19 in every locale) and before `core-engine.md`. Link target
   `https://github.com/knowvah/elk-engine/blob/main/docs/architecture/graphviz-dot.md`, like its neighbours.
2. **Paragraph**, after the `grandom.md` paragraph and before the heading of the tech stack section (the fourth `##`). Same link target. "(#95)" stays as it is.
3. **7h sentence**: the locale form of "24 layered goldens (27 since #68)". The 24 stands directly after the "`sites` 24)" of the row counts: change the
   second 24, not the first. In `ko` the number follows the noun.
4. **8a sentence**: 40 → 37 beside `trees`. In `ko` the number follows the noun ("`trees` 골든 40개"); in `fi` the word breaks across two lines.

Points of meaning that must survive: the lexer and parser are hand-written; lines wrap **at 255 columns**; `DotExporter` does **two** things
(ElkGraph to DOT model, and reading a laid-out DOT model back); `DotImporter` is the reverse; **nothing here runs Graphviz**; the
layouter is **not ported yet**.

## Steps

1. Write the translations for all 23 locales into a data file in `$TMPDIR`, then a script that applies the four edits and fails when an anchor
   does not match exactly once.
2. Apply, run `npx prettier --write` on the 23 pages, and look at `git diff -w`.

## Acceptance

- Given a locale page, when the locale check runs, then code spans and issue numbers are `equal` (for `et` only `loops 0->2` and `options 0->1`
  remain). The page is still `STALE` until T4.
- Given `git diff -w --stat`, then each page gains one table row and one paragraph and changes only the lines with the two counts.
- Given the 23 pages, then none has a 40 beside `trees`, and each has `graphviz-dot.md` linked twice.
- Given `npx vitest run docs-site/test/translation-lint.test.ts`, then it is green.

**Quality bar.** The acceptance commands. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): add the graphviz-dot text to the locales` (per task; squashed at the end).
