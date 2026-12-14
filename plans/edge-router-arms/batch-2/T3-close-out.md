<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records and squash

## Task

1. Run queue gates 1-7 on the final tree ([README](../README.md#quality-gates)) and journal each with its exit code, test counts and coverage. Gate 7:
   rerun `mrtree-vectors.sh` cold into scratch and `cmp` all three refs.
2. Append `## Revision <date> (edge-router-arms)` to `plans/roadmap.md`: the three rows, the ref's size and counts, the corrected claim, anything filed.
3. Write `.agent-notes/edge-router-arms.md`: "dead because an interpolation cannot leave its interval" is no proof in doubles
   (`m * (1 - t) + m * t < m` for `m = -15`, `t = 1/3`).
4. Comment on #163: both arms are recorded on `chore/issue-queue`, the first is reachable from ELK input and why, the mutants killed. Leave its labels and
   state.
5. Fill in the README's batch table and add a mission summary.
6. Squash as the README's "Landing" says; `git status` is clean and `git diff edge-router-arms/pre-squash` is empty.

## Write-set

`plans/roadmap.md` (append), `.agent-notes/edge-router-arms.md`, `plans/edge-router-arms/`, one comment on #163, and
`tools/coverage-gate/baseline.json` only if the gate asks for it.

## Read-set

The last revision of `plans/roadmap.md`; [decision-journal.md](../decision-journal.md).

## Acceptance criteria

- Given the branch, then exactly one commit stands on the squash base, with `Refs: #163` and no attribution line.
- Given `git diff --stat <base> -- packages/elk-engine/test/golden/refs/`, then it names `mrtree-extra2.json` only.
- Given `git diff --stat <base> -- packages/elk-engine/src`, then it is empty.

## Quality bar

- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible. Reverting the squash commit also removes this directory, which is append-only history: restore `plans/` afterwards.
