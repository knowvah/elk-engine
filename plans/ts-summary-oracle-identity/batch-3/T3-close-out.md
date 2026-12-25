<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records, squash

## Task

1. **Gates 1-7** from the repository root, as the README lists them; journal each with its exit code and counts.
2. **AD-13 check:** read `git diff <base> -- packages/elk-engine/test` once, and journal every changed line of an existing
   test. Only D4's are allowed (stop 1).
3. **Records.**
   - `plans/roadmap.md`: append `## Revision <date> (ts-summary-oracle-identity)` in the form of the last revision. Edit
     no earlier line.
   - `.agent-notes/ts-summary-oracle-identity.md`, only for something novel.
   - The README: tick the batches and add `## Mission summary (<date>)`.
4. **Hand-back.** Comment on #208: what the summary records, what the report refuses, the four CLI results of T2, the
   fixture lines changed under the ruling, and that the field is optional in the type (D1) with the reason. Leave labels
   to the driver.
5. **Squash.** `git tag ts-summary-oracle-identity/pre-squash`, `git reset --soft <base>`, then one commit with
   `git -c commit.gpgsign=false commit -F <file>` and the README's landing text. Check that
   `git log --oneline <base>..HEAD` shows one commit and that `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/ts-summary-oracle-identity/`, `.agent-notes/ts-summary-oracle-identity.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal.

## Interface contracts

Inputs: the journal rows of T1 and T2. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then each exits 0 and no ref has a diff.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #208`, and the tag
  `ts-summary-oracle-identity/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
