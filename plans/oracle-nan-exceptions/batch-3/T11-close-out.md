<!-- SPDX-License-Identifier: EPL-2.0 -->

# T11: docs, hand-back, gates and squash

## Task

1. `docs/architecture/alg-layered-loops.md`, "Copied ELK oddities": items (5) and (6) name the mechanisms in one or two
   sentences each with their reports (fork and upstream). Leave items (1) to (4).
2. Check which of the throws no committed test holds (`git grep` the messages and frames under `packages/elk-engine/src` and
   `test`). If any, search for an issue, then file one `follow-up` with `cause:evidence-gap` that lists them all
   ([D5](../decisions.md#d5)).
3. Comment on #147: a table of mechanism, cases, origin, report; then the hand-back: cases to drop and why, cases fixed by
   the next pin move (`dd144ab9`), the eight `SINGLE_EDGE` cases that throw only on upstream `master`, and short texts the
   maintainer can post on eclipse-elk/elk#542, #874, #1249 or PR #1253 if the diagnosis adds something. Leave labels and
   state of #147 alone.
4. Append `## Revision <date> (oracle-nan-exceptions)` to `plans/roadmap.md`. Write `.agent-notes/oracle-nan-exceptions.md`
   (novel facts only).
5. Run queue gates 1-7 ([README](../README.md#quality-gates)) and journal each result.
6. Mark the batches done, add the mission summary to the README, tag and squash ([README](../README.md#landing)).

## Write-set

`docs/architecture/alg-layered-loops.md`, `plans/roadmap.md` (append), `.agent-notes/oracle-nan-exceptions.md`, this brief;
one comment on #147; at most one `follow-up` issue.

## Read-set

`docs/architecture/alg-layered-loops.md:300-317`; the last revision of `plans/roadmap.md`; `mechanisms/*.md`; the journal.

## Interface input

T10's journal rows and the mechanism files.

## Acceptance criteria

- Given #147, when a reader opens the last comment, then every one of the 23 `NaN` rows, 76 throws and the recorder rows is
  under a named mechanism or in the list of cases to drop.
- Given `git diff --stat <base>`, then only `docs/`, `plans/` and `.agent-notes/` changed.
- Given the branch, then exactly one new commit is on `<base>`, with `Refs: #147`, and the pre-squash tag exists.

## Quality bar

- Queue gates 1-7 green; results in the journal.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
