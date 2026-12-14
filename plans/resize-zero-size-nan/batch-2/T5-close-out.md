<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: close-out

## Task

1. **Gates** 1-7 as the README lists them. Journal each, with test counts (planning: 1,276 files, 52,548 passed, 82
   skipped; expect one file more and the new tests) and coverage.
2. **Follow-ups.** Search first, then comment or file `follow-up` with one `cause:` label. Journal the numbers.
3. **Roadmap.** Append `## Revision <date> (resize-zero-size-nan)` to `plans/roadmap.md` in the last revision's form.
4. **Notes.** `.agent-notes/resize-zero-size-nan.md` for anything novel. Candidate: coverage under outside load can time
   out `phase-sweep.test.ts` without a mismatch. If nothing is novel, journal that.
5. **Brief.** Add `## Mission summary (<date>)` to the README; tick the batches and the Done columns.
6. **Squash** per README § Landing.
7. **Comment on #108**: the fork issue, the squash sha, and that it closes when the branch merges. Change no labels.

## Write-set

`plans/roadmap.md` (append), `plans/resize-zero-size-nan/`, `.agent-notes/resize-zero-size-nan.md`, and
`packages/elk-engine/tools/codeql/accepted.json` only for an accepted finding, journaled.

## Read-set

The last revision in `plans/roadmap.md`; the journal.

## Acceptance criteria

- Given the final tree, then gates 1-7 are green and journaled.
- Given `git log <base>..HEAD`, then there is one commit, with `Refs: #108`, and the tag
  `resize-zero-size-nan/pre-squash` is on the pre-squash tip.
- Given `git diff --stat <base>`, then only the README's files change.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
