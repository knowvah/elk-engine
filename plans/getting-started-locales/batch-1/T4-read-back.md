<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: read-back

**Context.** The page check and the lint see structure, not meaning ([G7](../decisions.md#g7)). With a current hash no stale banner warns the reader.

**Read.** The 23 pages next to the English one, and "Points of meaning" in [page-rules.md](page-rules.md).

**Writes.** Corrections in the 23 pages.

## Steps

1. Read one locale at a time, sentence by sentence, against the English, after all pages are written. Check each point of meaning and that terms match the
   locale's overview page.
2. Check that title, `#` heading and the label planned in T5 are the same words.
3. Journal what was corrected, per locale.

## Acceptance

- Given the 23 pages, when each point of meaning is looked up, then each page states it; the journal has one row with the result.
- Given the page check, then all 23 lines say `hash ok; equal`.

**Quality bar.** The acceptance checks; `npm run format:check`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): correct the getting-started translations` (skip it when nothing changed).
