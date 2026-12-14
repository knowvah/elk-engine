<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: gates, records and squash

## Task

1. Run queue gates 1-7 on the final tree ([README](../README.md#quality-gates)) and journal each with its exit code, test counts and coverage. For gate 7,
   rerun `mrtree-vectors.sh` cold into scratch and `cmp`; journal the three refs as the ones the ruling on #161 names. `mrtree-units.json` has
   its own recorder, which did not change.
2. Append `## Revision <date> (mrtree-dump-in-edges)` to `plans/roadmap.md`: the two fields, the three refs with sizes, the counts that moved, and
   anything filed.
3. Write `.agent-notes/mrtree-dump-in-edges.md` for what is new (candidates: a strip proof must skip the row's `input`, which holds layout options with
   the same key; the headroom left in `mrtree-extra.json`). If nothing is new, say so in the journal instead.
4. Comment on #161: the dump is extended on `chore/issue-queue`, 0 of 1,518 graphs refused (27 before), old fields byte-equal, the cap unchanged. Leave
   its labels and state.
5. Fill in the README's batch table and add a mission summary.
6. Squash as the README's "Landing" says, and check that `git status` is clean and `git diff mrtree-dump-in-edges/pre-squash` is empty.

## Write-set

`plans/roadmap.md` (append), `.agent-notes/mrtree-dump-in-edges.md`, `plans/mrtree-dump-in-edges/`, one comment on #161, and
`tools/coverage-gate/baseline.json` only if the gate asks for it.

## Read-set

The last revision of `plans/roadmap.md`; [decision-journal.md](../decision-journal.md).

## Acceptance criteria

- Given the branch, then exactly one commit stands on the squash base, with `Refs: #161` and no attribution line.
- Given `git diff --stat <base> -- packages/elk-engine/test/golden/refs/`, then it names the three mrtree refs only.
- Given `git diff --stat <base> -- packages/elk-engine/src`, then it names `*.test.ts` files only.

## Quality bar

- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the squash commit).
