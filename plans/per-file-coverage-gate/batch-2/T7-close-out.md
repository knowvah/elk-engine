<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: close-out

## Task

1. **Gates** 1-7 as the README lists them. Journal each, with test counts and coverage.
2. **Follow-ups** found on the way, beyond T4: search first, then comment or file with one `cause:` label.
3. **Roadmap.** Append `## Revision <date> (per-file-coverage-gate)` to `plans/roadmap.md` in the last revision's form.
4. **Notes.** `.agent-notes/per-file-coverage-gate.md`. Candidates: vitest hides full rows when it detects an agent (D9); the clone
   and the worktree differ in one file (D3); how to record a baseline value.
5. **Brief.** Add `## Mission summary (<date>)` to the README; tick the batches and the Done columns.
6. **Squash** per README § Landing.
7. **Comment on #146**: what the gate does, the entry count per reason, the follow-up numbers, the squash sha, D4's one-line
   change, and that it closes when the branch merges. Change no labels.

## Write-set

`plans/roadmap.md` (append), `plans/per-file-coverage-gate/`, `.agent-notes/per-file-coverage-gate.md`, and
`packages/elk-engine/tools/codeql/accepted.json` only for an accepted finding, journaled.

## Read-set

The last revision in `plans/roadmap.md`; the journal.

## Acceptance criteria

- Given the final tree, then gates 1-7 are green and journaled.
- Given `git log <base>..HEAD`, then there is one commit, with `Refs: #146`, and the tag
  `per-file-coverage-gate/pre-squash` is on the pre-squash tip.
- Given `git diff --stat <base>`, then only the README's files change.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
