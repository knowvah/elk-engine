<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: docs and notes

## Task

1. `docs/architecture/alg-trees.md` § 3, "Replays (TR1 exit)": the paragraph says that states with a multi-parent node cannot be rebuilt and that
   `buildBeforeGraphs` restores the `DIRECTION` write. Say what holds now: each node dumps its in-edge refs in list order and each graph its
   `DIRECTION`, so every recorded state is rebuilt, and the whole-pipeline replay compares both. The paragraph's replay times are history; leave them.
2. Same file, the sentences around "`mrtree.json` is byte-identical because committed tests pin its counts" and "`mrtree-extra.json` is at its 8 MiB cap":
   add that #161 re-recorded the three mrtree refs with two more fields and equal old fields. The file is still near its cap (94 KB left).
3. `.agent-notes/alg-trees.md`, "stop dumps that omit state a later step writes limit isolated replays": add a `**Superseded in part**` line with the date
   and #161, in the form that file uses already. The general lesson stands.
4. `.agent-notes/tree-recorder-gaps-planning.md`: the same mark on "the mrtree dump extension collides with a frozen count" and on the headroom of
   "`mrtree-extra.json` is at its size cap".
5. `git grep -nE "in-edge|first parent is dumped|UNRESTORABLE" docs .agent-notes packages/elk-engine/{src,test,tools}` must show nothing else that is stale.
   `plans/` is history: do not edit it.

## Write-set

`docs/architecture/alg-trees.md`, `.agent-notes/alg-trees.md`, `.agent-notes/tree-recorder-gaps-planning.md`, the journal.

## Read-set

`docs/architecture/alg-trees.md:107-152`; `.agent-notes/alg-trees.md:26-34`, `:62-70`; `.agent-notes/tree-recorder-gaps-planning.md:14-30`.

## Acceptance criteria

- Given the three pages, when a reader looks up what an isolated mrtree replay can rebuild, then no sentence contradicts the code.
- Given `npm run docs:build`, then it exits 0.

## Quality bar

- `npx prettier --check` on the three files. Commit: `docs(mrtree): describe the extended stop dump`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
