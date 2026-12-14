<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: es, fr, it, pt-br, ro, cs, pl, ru, sk

**Context.** [page-rules.md](page-rules.md) holds the context, read set, rules, points of meaning and acceptance.

**Writes.** `docs-site/<l>/guide/getting-started.md` for es, fr, it, pt-br, ro, cs, pl, ru and sk.

## Steps

1. Save the [page check](../page-check.md) if it is not there yet, and run it: these pages are `missing`.
2. Per locale: read its two reference pages, then write the page.
3. Run the acceptance checks of the rules.

`fr` uses a narrow or no-break space before `:` and typographic apostrophes; keep what its other pages do. cs and sk: the warning on case endings in the
rules applies to "the test … runs the example".

**Quality bar.** The acceptance checks. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): translate getting started, romance and slavic` (per task; squashed at the end).
