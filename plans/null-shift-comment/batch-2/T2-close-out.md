<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: gates, records, squash

## Task

1. **Gates 1-7** as the [README](../README.md#quality-gates) lists them; journal each with its exit code and counts.
2. **AD-13 check:** read `git diff <base> -- packages docs` and journal that it holds comment lines only (stops 1 and 2).
3. **Records.** Append `## Revision <date> (null-shift-comment)` to `plans/roadmap.md` in the form of the last revision; edit no earlier
   line. Tick the batches and add `## Mission summary (<date>)` to the README. Write `.agent-notes/null-shift-comment.md` only for something
   novel; otherwise journal that there was nothing.
4. **Hand-back.** Comment on #239: the final wording, why it says "can" (D1), the second comment (D2), the gates. Leave labels to the driver.
5. **Squash** with the README's landing text: `git tag null-shift-comment/pre-squash`, `git reset --soft <base>`, one commit. Check that
   `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/null-shift-comment/`, `.agent-notes/null-shift-comment.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal; `decisions.md`.

## Interface contracts

Inputs: the journal rows of T1. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then each exits 0 and no ref has a diff.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #239`, and the tag
  `null-shift-comment/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
