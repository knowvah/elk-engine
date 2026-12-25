<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: gates, records, squash

## Task

1. **Gates 1-7** from the repository root, as the README lists them; journal each with its exit code and counts.
   Gate 7: no recorder input changed, so `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` exits 0.
2. **Comment-only check:** read `git diff <base> -- packages/elk-engine/src ':!*.test.ts'` once and journal that no
   executable line changed (stop 1).
3. **Records.**
   - `plans/roadmap.md`: append `## Revision <date> (range-error-docs)` in the form of the last revision. Edit no
     earlier line.
   - `.agent-notes/range-error-docs.md` for anything novel, such as the public seed path.
   - The README: tick the batches and add `## Mission summary (<date>)`.
4. **Hand-back.** Comment on #193: where the APIs are documented, the inputs that reach a `RangeError` (name the public
   `randomSeed` one first), what the oracle did on the `.elkr` inputs, and what was filed. Leave labels to the driver.
5. **Squash.** `git tag range-error-docs/pre-squash`, `git reset --soft <base>`, then one commit with
   `git -c commit.gpgsign=false commit -F <file>` and the README's landing text. Check that
   `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/range-error-docs/`, `.agent-notes/range-error-docs.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal.

## Interface contract

Inputs: the journal rows of T1-T3. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then each exits 0 and no ref has a diff.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #193`, and the tag
  `range-error-docs/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
