<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: gates, records, squash

## Task

1. **Gates 1-7** as the [README](../README.md#quality-gates) lists them; journal each with its exit code and counts. No recorder or regen
   script reads a changed file, so none is rerun; confirm and journal that.
2. **AD-13 check:** read `git diff <base> -- packages/elk-engine/test` and journal that only imports and added cases changed (stop 4).
3. **Follow-up (D6).** Search open issues for `ElkOracle` and `TimedRunner`, then file one issue, labels `follow-up` and `cause:tooling`: a
   case that ends in an `Error` loses its id, class and message. Give the mechanism with `file:line` (`CaseRunner.java`,
   `TimedRunner.java`, `ElkOracle.java`), and note that a harness edit changes the stamp of `json-sweep.sh`.
4. **Records.** Append `## Revision <date> (sweep-skip-graphviz)` to `plans/roadmap.md` in the form of the last revision; edit no earlier
   line. Tick the batches and add `## Mission summary (<date>)` to the README. Write `.agent-notes/sweep-skip-graphviz.md` only for
   something novel.
5. **Hand-back.** Comment on #256: the option taken and why, the plan's counts before and after, the evidence sweep, the answer to "Not
   checked" (D4), what the report says now, the follow-up. Comment on #248 that its full sweep can run as planned. Comment on #254 that
   item 3 also removes the exception in `runsInHarness`. Leave labels to the driver.
6. **Squash** with the README's landing text: `git tag sweep-skip-graphviz/pre-squash`, `git reset --soft <base>`, one commit. Check that
   `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/sweep-skip-graphviz/`, `.agent-notes/sweep-skip-graphviz.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal; `decisions.md`, D4 and D6.

## Interface contracts

Inputs: the journal rows of T1 to T3. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then each exits 0 and no ref has a diff.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #256`, and the tag
  `sweep-skip-graphviz/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
