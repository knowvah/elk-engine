<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: et, fi, hu, tr, ja, ko, zh-cn, zh-tw

**Context.** [page-rules.md](page-rules.md) holds the context, read set, rules, points of meaning and acceptance.

**Writes.** `docs-site/<l>/guide/getting-started.md` for et, fi, hu, tr, ja, ko, zh-cn and zh-tw.

## Steps

1. Save the [page check](../page-check.md) if it is not there yet, and run it: these pages are `missing`.
2. Per locale: read its two reference pages, then write the page.
3. Run the acceptance checks of the rules.

`ja`, `zh-cn` and `zh-tw` keep one line per paragraph. `fi`: the passive of "portata" is "portattu"; the older pages misspell it (#224), so do not copy that
form. `zh-tw` uses Taiwan terms (版面配置, 匯出), not converted `zh-cn` text.

**Quality bar.** The acceptance checks. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): translate getting started, other locales` (per task; squashed at the end).
