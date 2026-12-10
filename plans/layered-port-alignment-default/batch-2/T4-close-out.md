<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: close-out

## Context

T1-T3 are done. What remains is the gates, the queue's record-keeping, the squash, and the final #142 comment.

## Task

1. **Gates.** Run queue gates 1-7 as the README lists them. Journal each: test files and tests passed or skipped
   (52,135 passed and 83 skipped at planning; no change expected), the coverage figures, typedoc warnings, CodeQL, and
   gate 7 (empty diff of `packages/elk-engine/test/golden/refs/` against the base).
2. **Follow-ups.** Anything found on the way that is not this issue: first run
   `gh issue list --state open --search "<symbol>"`, then comment on a match or file `follow-up` with one `cause:`
   label. Journal the numbers.
3. **Roadmap.** Append `## Revision 2026-12-<dd> (layered-port-alignment-default)` to `plans/roadmap.md`, in the format
   of the last revision. Never edit an earlier line.
4. **Notes.** Write `.agent-notes/layered-port-alignment-default.md` for anything novel. Candidates: in `.elkt`,
   `portAlignment.default` needs the `^default` escape and acts only when set on the node, not on the root graph; an
   algorithm's `supports X = Y` default reaches only code that reads through its `*Options` property (eclipse-elk#104).
   If nothing is novel, journal that.
5. **README.** Add `## Mission summary (<date>)` to this brief's README, and tick the batch rows and Done columns.
6. **Squash.** Follow README § Landing: tag `layered-port-alignment-default/pre-squash`, run `git reset --soft <base>`,
   and make one commit through `-F <file>` with `Refs: #142`.
7. **Comment on #142.** The fork issue, the squash sha, and that the issue closes when the branch merges. Change no
   labels.

## Write-set

- `plans/roadmap.md` (append)
- `plans/layered-port-alignment-default/README.md` (summary, checkboxes), `batch-*/overview.md` (Done column)
- `plans/layered-port-alignment-default/decision-journal.md` (append)
- `.agent-notes/layered-port-alignment-default.md` (create)
- `packages/elk-engine/tools/codeql/accepted.json` (only for an accepted finding, journaled)

## Read-set

- The tail of `plans/roadmap.md` (the last revision's format, `## Revision 2026-12-09 (inverted-port-ptolemy-row)`)
- `plans/layered-port-alignment-default/decision-journal.md`

## Acceptance criteria

- Given gates 1-7, when they run on the final tree, then each is green and journaled.
- Given `git log <base>..HEAD`, when the mission ends, then there is exactly one commit, with `Refs: #142` and the tag
  `layered-port-alignment-default/pre-squash` on the pre-squash tip.
- Given `git diff --stat <base>`, then only `plans/`, `.agent-notes/` and the two docs of T3 change, plus
  `packages/elk-engine/tools/codeql/accepted.json` if an accepted CodeQL finding was journaled.
- Given #142, when the mission ends, then it has a comment with the fork issue and the sha, and its labels are
  unchanged.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
