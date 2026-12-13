<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: gates, records and squash

## Task

1. Run queue gates 1-7 on the final tree ([README](../README.md#quality-gates)) and journal each with its exit code, test counts and coverage. For gate 7,
   rerun both recorders cold into scratch and `cmp`; journal the two refs as the ones #156 names.
2. Append `## Revision <date> (arm-search-rows)` to `plans/roadmap.md`: the rows, the two refs with sizes, the lists, the baseline entries that left, and
   anything filed.
3. Write `.agent-notes/arm-search-rows.md` for what is new (candidates: old recordings under a tag as a prediction; the size hook and helper files).
4. Comment on #156: the ten rows are recorded on `chore/issue-queue`, the result of the arm check, the four baseline entries. Leave its labels and state.
5. Fill in the README's batch table and mission summary.
6. Squash as the README's "Landing" says, and check that `git status` is clean and `git diff arm-search-rows/pre-squash` is empty.

## Write-set

`plans/roadmap.md` (append), `.agent-notes/arm-search-rows.md`, `plans/arm-search-rows/`, one comment on #156.

## Read-set

The last two revisions of `plans/roadmap.md`; [decision-journal.md](../decision-journal.md).

## Acceptance criteria

- Given the branch, then exactly one commit stands on the squash base, with `Refs: #156` and no attribution line.
- Given `git diff --stat <base> -- packages/elk-engine/test/golden/refs/`, then it names `layered-order.json` and `layered-compound.json` only.
- Given `git diff --stat <base> -- packages/elk-engine/src`, then it names `*.test.ts` files only.

## Quality bar

- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the squash commit).
