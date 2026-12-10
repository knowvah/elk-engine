<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: close-out

## Context

T1-T3 are done. What remains is the gates, the queue's record-keeping, the squash, and the #140 comment.

## Task

1. **Gates.** Run queue gates 1-7 as the README lists them. Journal each: test files and tests passed or skipped (52,096
   passed and 83 skipped at planning, so record the R1 change), the coverage figures, typedoc warnings, CodeQL, and
   gate 7. For gate 7, rerun `layered-order-vectors.sh` on the final tree and check
   `git diff --exit-code packages/elk-engine/test/golden/refs/`.
2. **Follow-ups.** Anything found on the way that is not this issue: first run
   `gh issue list --state open --search "<symbol>"`, then comment on a match or file `follow-up` with one `cause:` label.
   Journal the numbers.
3. **Roadmap.** Append `## Revision 2026-12-<dd> (inverted-port-ptolemy-row)` to `plans/roadmap.md`, in the format of
   the last revision. Never edit an earlier line.
4. **Notes.** Write `.agent-notes/inverted-port-ptolemy-row.md` for anything novel. Candidates: the corpus ships `.json`
   beside every `.elkg`, so vendoring needs no converter; inputs vendored for a recorder go outside `realworld/`, which
   two closed consumers read. If nothing is novel, journal that.
5. **README.** Add `## Mission summary (<date>)` to this brief's README, and tick the batch rows and Done columns.
6. **Squash.** Follow README § Landing: tag `inverted-port-ptolemy-row/pre-squash`, run `git reset --soft <base>`, and
   make one commit through `-F <file>` with `Refs: #140`.
7. **Comment on #140.** Say which model, why no converter was needed, the new rows and the edges asserted, the R1
   edits, and the squash sha. Change no labels.

## Write-set

- `plans/roadmap.md` (append)
- `plans/inverted-port-ptolemy-row/README.md` (summary, checkboxes), `batch-*/overview.md` (Done column)
- `plans/inverted-port-ptolemy-row/decision-journal.md` (append)
- `.agent-notes/inverted-port-ptolemy-row.md` (create)
- `packages/elk-engine/tools/codeql/accepted.json` (only for an accepted finding, journaled)

## Read-set

- The tail of `plans/roadmap.md` (the last revision's format)
- `plans/inverted-port-ptolemy-row/decision-journal.md`

## Acceptance criteria

- Given gates 1-7, when they run on the final tree, then each is green and journaled.
- Given `git log <base>..HEAD`, when the mission ends, then there is exactly one commit, with `Refs: #140` and the tag
  `inverted-port-ptolemy-row/pre-squash` on the pre-squash tip.
- Given #140, when the mission ends, then it has a comment with the model, the counts and the sha, and its labels are
  unchanged.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
