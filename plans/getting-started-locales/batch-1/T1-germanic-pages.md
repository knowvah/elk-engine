<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: da, de, is, nl, no, sv

**Context.** [page-rules.md](page-rules.md) holds the context, read set, rules, points of meaning and acceptance.

**Writes.** `docs-site/<l>/guide/getting-started.md` for da, de, is, nl, no and sv.

## Steps

1. Save the [page check](../page-check.md) if it is not there yet, and run it: these pages are `missing`.
2. Per locale: read its two reference pages, then write the page.
3. Run the acceptance checks of the rules.

Start with `de`, the reviewed model of the translation spec, and journal the wording chosen for "in place", "twin graph" and "merged over"; the other
locales follow the same reading of the sentence.

**Quality bar.** The acceptance checks. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): translate getting started, germanic locales` (per task; squashed at the end).
