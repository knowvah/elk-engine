<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: read-back, then the hashes

**Context.** [D3](../decisions.md#d3), [D5](../decisions.md#d5). A refreshed hash removes the page's stale banner, so the read-back comes first.

**Read.** Every changed hunk of the 46 pages (`git diff -w <base>`), next to the English hunks of T1 and `681df9d6`.

**Writes.** Corrections in the 46 pages; the `sourceHash` line of each.

## Steps

1. Read each translated hunk against the English, one locale at a time. Check T2's "points of meaning", the two counts, and that each script is
   named as running **its own** program. Earlier refreshes went wrong in short, list-like parts (`.agent-notes/overview-status.md`), so read the
   table row with care. Journal what was corrected, per locale.
2. Confirm that `git diff <base> -- docs/architecture/component-map.md` is empty and that `overview.md` and `java-foundations.md` have not changed since
   T1's commit (stop 3).
3. Compute the two values once, `node scripts/i18n-hash.mjs docs-site/de/guide/architecture.md` and
   `node scripts/i18n-hash.mjs docs-site/de/guide/java-foundations.md`, and write them into the 23 pages each.
4. Run the locale check and `npm run docs:i18n-status`.

## Acceptance

- Given `npm run docs:i18n-status`, then every locale reports 0 missing pages, 0 stale pages, 0 pages without `sourceHash` and 0 orphaned pages.
- Given the locale check, then all 46 lines say `hash ok; equal`, except `et`'s architecture page with `loops 0->2 | options 0->1`.
- Given `npx vitest run docs-site/test`, then it is green with 770 tests and no test file changed.

**Quality bar.** The acceptance commands; `npm run format:check`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): refresh the source hashes of the locales` (per task; squashed at the end).
