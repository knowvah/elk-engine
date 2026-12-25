<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Task

1. Run gates 1-7 from the [README](../README.md#quality-gates) and journal each with its result. Never end a turn while a
   detached run is going.
2. Append `## Revision <date> (oracle-record-only-live)` to `plans/roadmap.md`; edit no earlier line. State that live (a) of
   #183 is now proven live, both `builtAt` values, the counts, the README paragraph and the follow-up.
3. Write `.agent-notes/oracle-record-only-live.md` only for something novel. One candidate: an evidence run with
   `ELK_VECTORS_CACHE=off` as the last run of a recorder leaves the next warm run cold (D2).
4. Comment on #216 (hand-back): the result against its ruling question 1, the counts, the follow-up's number, and the new
   `builtAt`. Leave every label as it is. #183 is closed and released; one line there is enough.
5. Mark the batches done and add a mission summary to the README, then squash as its landing section says. Check that
   `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.

## Write-set

`plans/roadmap.md` (append), `plans/oracle-record-only-live/`, `.agent-notes/oracle-record-only-live.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal.

## Interface contracts

Inputs: the journal rows of T1 and T2. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-6 run, then each exits 0, and gate 7 prints nothing.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #216`, and the tag
  `oracle-record-only-live/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
