<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Task

1. Run gates 1-7 from the [README](../README.md#quality-gates) and journal each with its result. Never end a turn while a
   detached run is going.
2. **Timing.** Run the coverage gate with
   `npm run coverage -- --reporter=default --reporter=json --outputFile.json="$TMPDIR/cov.json"` (the gate accepts it) and
   journal from the JSON, per file `endTime - startTime`: the four shards, `pipeline-sweep`, `routing-sweep`, `order-sweep`,
   `placement-sweep`, the suite's duration, and the load. If vitest has not seen the new files in an earlier full run, it starts
   them last (D1); judge the exit's timing on a run after that one.
3. Append `## Revision <date> (phase-sweep-shards)` to `plans/roadmap.md`; edit no earlier line. State the split, the counts that
   prove the cases are the same, the control, the times before and after, and the measured margins of the other sweeps (D4).
4. Write `.agent-notes/phase-sweep-shards.md` only for something novel. Two candidates: one long test file sets the gate's
   length, because vitest runs files, not tests, in parallel; and unseen small files start last.
5. Mark the batches done and add a mission summary to the README, then squash as its landing section says. Check that
   `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.
6. Comment on #236 (hand-back): the option taken, the times before and after, the answer to its "Not checked" (the sweep alone
   with and without coverage, and how close the other sweeps come), what stays sensitive to load (D5), and the gates. Leave every
   label as it is.

## Write-set

`plans/roadmap.md` (append), `plans/phase-sweep-shards/`, `.agent-notes/phase-sweep-shards.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal; `decisions.md`, D1 and D4.

## Interface contracts

Inputs: the journal rows of T1 and T2. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-6 run, then each exits 0, and gate 7 prints nothing.
- Given the timing run, when the JSON is read, then no phase shard takes longer than `pipeline-sweep.test.ts`.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #236`, and the tag
  `phase-sweep-shards/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
