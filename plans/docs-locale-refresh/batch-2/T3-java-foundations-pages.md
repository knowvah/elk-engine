<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: the java-foundations pages

**Context.** [D2](../decisions.md#d2), [D4](../decisions.md#d4).

**Read.** `docs-site/guide/java-foundations.md:30-33` after T1; in each locale page the paragraph that names `JavaVectors.java` (lines 28 to 35).

**Writes.** `docs-site/<l>/guide/java-foundations.md` for the 23 locales.

## Steps

1. In each page change the first sentence of that paragraph so that it names `tools/vectors/java-vectors.sh` as what runs `JavaVectors.java`
   and `tools/vectors/guava-vectors.sh` as what runs `GuavaVectors.java`. Keep "for Guava 33.3.0-jre" attached to the Guava program, and leave
   the "They are frozen" sentence as it is.
2. Use the same kind of data file and script as T2. Run `npx prettier --check` on the 23 pages.

## Acceptance

- Given a locale page, when the locale check runs, then its code spans are `equal`. The page is still `STALE` until T4.
- Given `git diff`, then each page changes in that one paragraph only.

**Quality bar.** The acceptance commands; `npx vitest run docs-site/test`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): name the recorder scripts in the locales` (per task; squashed at the end).
