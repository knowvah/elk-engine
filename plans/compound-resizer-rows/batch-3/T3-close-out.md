<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records, squash

## Task

1. **Gates 1-7** on the final tree as the [README](../README.md#quality-gates) lists them; journal each with its exit code and counts. Gate 7 records cold
   into scratch and compares with `cmp`; journal the ref as the one #237 names. No other recorder or regen script reads a changed file; confirm
   and journal that.
2. **AD-13 check:** read `git diff <base>` of the two test files and journal each changed assertion with its basis: the ruling on #237 for the level check, the map check and
   the index line; R1 for the stop count (11 → 14) and the three ids.
3. **Records.** Append `## Revision <date> (compound-resizer-rows)` to `plans/roadmap.md` in the form of the last revision; edit no earlier line. It names the
   rows, the ref's size before and after, the changed checks and the ruling, and that the withheld patch has been used. Tick the batches and add
   `## Mission summary (<date>)` to the README. Write `.agent-notes/compound-resizer-rows.md` only for something novel.
4. **Hand-back.** Comment on #237: the rows landed, the SHA-256, the checks as approved, the controls, the edited titles. Leave labels and state to the driver.
5. **Squash** with the README's landing text: `git tag compound-resizer-rows/pre-squash`, `git reset --soft <base>`, one commit. Check that
   `git log --oneline <base>..HEAD` shows one commit, that `git diff compound-resizer-rows/pre-squash` is empty and that `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/compound-resizer-rows/`, `.agent-notes/compound-resizer-rows.md`, one comment on #237.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal.

## Interface contracts

Inputs: the journal rows of T1 and T2. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then each passes, and `layered-compound.json` is the only ref with a diff.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #237` and no attribution line, and the tag
  `compound-resizer-rows/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
