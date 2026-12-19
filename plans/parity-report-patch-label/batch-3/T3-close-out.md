<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records, squash

## Task

1. **Gates 1-7** from the repository root, as the README lists them; journal each with its exit code and counts. No recorder or
   regen script reads a changed file, so none is rerun; confirm and journal that.
2. **AD-13 check:** read `git diff <base> -- packages/elk-engine/test` and journal every changed line of an existing test. Only D3's is
   allowed (stop 1).
3. **Records.** Append `## Revision <date> (parity-report-patch-label)` to `plans/roadmap.md` in the form of the last revision; edit no
   earlier line. It names #256 as filed at planning. Tick the README's batches and add `## Mission summary (<date>)`. Write
   `.agent-notes/parity-report-patch-label.md` only for something novel.
4. **Hand-back.** Comment on #209: the new label and intro, the one assertion edited under the ruling, what changed in the report and
   what did not, and why the Graphviz rows have no case (#256). Leave labels to the driver.
5. **Squash** with the README's landing text: `git tag parity-report-patch-label/pre-squash`, `git reset --soft <base>`, one commit.
   Check that `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/parity-report-patch-label/`, `.agent-notes/parity-report-patch-label.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal.

## Interface contracts

Inputs: the journal rows of T1 and T2. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then each exits 0 and no ref has a diff.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #209`, and the tag
  `parity-report-patch-label/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
