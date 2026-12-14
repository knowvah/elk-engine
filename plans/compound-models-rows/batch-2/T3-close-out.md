<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records and squash

## Task

1. Run queue gates 1-7 on the final tree ([README](../README.md#quality-gates)) and journal each with its exit code, test counts and coverage. For gate 7,
   rerun the recorder cold into scratch and `cmp`; journal the ref as the one #165 names. If a gate needs the coverage baseline changed, journal why:
   no `src/` code changed, so none is expected.
2. Append `## Revision <date> (compound-models-rows)` to `plans/roadmap.md`: the six rows, the ref's size before and after, the two inventories (old value, new value, ruling),
   and the issue filed for the 18 rows.
3. Write `.agent-notes/compound-models-rows.md` for what is new (candidate: "the only failing test" of an issue holds for the suites that were run; dry-run the rows
   against every consumer of the ref before relying on a ruling).
4. Comment on #165: what landed on `chore/issue-queue`, that the issue's premise was incomplete, and the number of the new issue. Leave its labels and state.
5. Fill in the README's batch table and add a mission summary.
6. Squash as the README's "Landing" says; check that `git status` is clean and `git diff compound-models-rows/pre-squash` is empty.

## Write-set

`plans/roadmap.md` (append), `.agent-notes/compound-models-rows.md`, `plans/compound-models-rows/`, one comment on #165.

## Read-set

The last revision of `plans/roadmap.md`; [decision-journal.md](../decision-journal.md).

## Acceptance criteria

- Given the branch, then exactly one commit stands on the squash base, with `Refs: #165` and no attribution line.
- Given `git diff --stat <base> -- packages/elk-engine/test/golden/refs/`, then it names `layered-compound.json` only.
- Given `git diff --stat <base> -- packages/elk-engine/src`, then it names two `*.test.ts` files only.

## Quality bar

- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the squash commit).
