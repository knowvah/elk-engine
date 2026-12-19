<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: gates, records, squash

1. Run the seven gates and the corpus sweep of the [README](../README.md#quality-gates). No recorder's input changes, so none is
   rerun; gate 7 must print nothing. Journal each with its numbers, and the test count before and after (R1).
2. Rerun the JVM probes and `port-bundles.mts` with the final code; journal agreement.
3. Append `## Revision <date> (bundle-null-unboxing)` to `plans/roadmap.md`. Never edit an earlier line.
4. Write `.agent-notes/bundle-null-unboxing.md` for anything novel, and update `bundle-null-unboxing-planning.md` where it was wrong.
5. Mark the batches done and add a mission summary to the README.
6. Land as the [README](../README.md#landing) says, then comment on #220: what throws now, the audit's totals, issues filed, the
   gates. Leave the labels to the driver.

**Acceptance.** Given `git log <base>..HEAD`, then there is one commit, and `git status` is clean. Given the journal, then every gate has
a row.

**Observability:** N/A. **Rollback:** the `pre-squash` tag keeps the history.
