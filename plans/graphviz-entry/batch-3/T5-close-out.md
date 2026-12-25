<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: gates, records, squash

1. Run every T5 gate of the [README](../README.md#quality-gates) and journal each with its exit code. For coverage also journal the test
   counts; at planning they were 54,220 passed and 82 skipped, and they may only grow by the added tests.
2. Check `git diff --name-only <base>` against the README's file table, and
   `git diff <base> -- packages/elk-engine/src/index.ts packages/elk-engine/src/index.test.ts`, which must print nothing.
3. Append `## Revision <date> (graphviz-entry)` to `plans/roadmap.md` in the form of the earlier ones: what a consumer can do now, the
   build and its consequence for `dist/index.js`, the evidence, what stays open (#254).
4. Write `.agent-notes/graphviz-entry.md` for anything novel. Candidates: the kind-first table (D4) and the two typedoc runs (D7).
5. Complete the README's batch table and add a `## Mission summary` to it.
6. Squash as [Landing](../README.md#landing) says, and check that `git status` is clean and `git log <base>..HEAD` shows one commit.
7. Comment on #247: what landed, the commit, the decisions that were auto-confirmed (D5 most of all, since the type is frozen at the next
   release), the gates. Do not close the issue or change labels unless the driver's prompt says so.

## Acceptance criteria

- Given the squashed commit, when `git diff graphviz-entry/pre-squash HEAD` runs, then it prints nothing.
- Given the journal, then every gate has a row.

**Observability:** N/A. **Rollback:** Reversible.
