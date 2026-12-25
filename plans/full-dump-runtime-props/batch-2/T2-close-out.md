<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: close-out

## Task

1. In `.agent-notes/replay-dump-fallbacks.md`, mark the observation "no recorded full dump holds `processors`" as superseded in
   its "Impact" line: since this mission `compareFullDump` ignores no id, so an extra `processors` is reported. The finding
   itself still holds.
2. Run gates 1-7 from the [README](../README.md#quality-gates) and journal each with its result. Never end a turn while a
   detached run is going.
3. Append `## Revision <date> (full-dump-runtime-props)` to `plans/roadmap.md`; edit no earlier line. State what the comparison
   now reads, the new cases, the counts of the two controls, and that no ref or expected value changed.
4. Write `.agent-notes/full-dump-runtime-props.md` only for something novel. One candidate: `{ class }` values are compared by
   simple name (D3's trap).
5. Mark the batches done and add a mission summary to the README, then squash as its landing section says. Check that
   `git log --oneline <base>..HEAD` shows one commit and `git status` is clean.
6. Comment on #219 (hand-back): the result against its "Done when", D1's departure from the proposal (`processors` is compared
   too), and the gates. Leave every label as it is.

## Write-set

`plans/roadmap.md` (append), `plans/full-dump-runtime-props/`, `.agent-notes/replay-dump-fallbacks.md`,
`.agent-notes/full-dump-runtime-props.md`.

## Read-set

The tail of `plans/roadmap.md`; this brief's journal; `.agent-notes/replay-dump-fallbacks.md:26-33`.

## Interface contracts

Inputs: the journal rows of T1. Output: none.

## Acceptance criteria

- Given the final tree, when gates 1-6 run, then each exits 0, and gate 7 prints nothing.
- Given the squash, when `git log <base>..HEAD` runs, then there is one commit with `Refs: #219`, and the tag
  `full-dump-runtime-props/pre-squash` keeps the per-task history.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: `git reset --soft <base>` before the maintainer signs; after that, revert the one commit.
