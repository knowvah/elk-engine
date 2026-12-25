<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Task

1. Run gates 1-7 from the [README](../README.md#quality-gates) and journal each with its result. Never end a turn while a
   detached run is going.
2. Append `## Revision <date> (vector-ref-stamps)` to `plans/roadmap.md`; edit no earlier line. State the rule, the two
   stamped refs, the removed count (49) and the runbook changes #248 depends on.
3. Write `.agent-notes/vector-ref-stamps.md` only for something novel; otherwise journal that there was nothing.
4. Comment on #214 (hand-back: the result, the decisions to review, the evidence of T1 step 6) and, in one line, on #248: the
   new test is part of its re-record, and sections 7.2 and 9 changed. On #199, add the one new inline reader of the pin, in
   `layered-label-metrics-vectors.sh`, to its inventory. Leave every label as it is.
5. Mark the batches done and add a mission summary to the README, then squash as its landing section says. Check that
   `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/vector-ref-stamps/`, `.agent-notes/vector-ref-stamps.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal.

## Interface contracts

Inputs: the journal rows of T1 and T2. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-6 run, then each exits 0, and gate 7 prints `1 0` for the two label refs and nothing else.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #214`, and the tag
  `vector-ref-stamps/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
