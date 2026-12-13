<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: the coverage baseline

## Context

#146 gates every file at 90%, with a baseline for the files below. Four entries name #156. [D5](../decisions.md#d5) applies.

## Task

1. Run `npm run coverage` in a clean clone of the T4 commit, as the header of `tools/coverage-gate/check.ts` describes. Copy `reached` and raised lines
   from its output into the journal.
2. Remove the entries the gate lists as `reached`. Expected: `NorthToSouthRoutingStrategy.ts`, `SouthToNorthRoutingStrategy.ts`,
   `ModelOrderNodeComparatorHelperDummies.ts`, `ModelOrderPortComparatorIncoming.ts`.
3. If the gate reports another raised value that this mission's rows caused, raise that entry to the clone's value.
4. Run `check.ts` with the edited baseline against the clone's `coverage-summary.json`, inside the clone: it must print "every file is at its bar".

## Write-set

`tools/coverage-gate/baseline.json`, the journal.

## Read-set

`tools/coverage-gate/check.ts:1-35`; `baseline.json`, the entries that contain `156`; `plans/per-file-coverage-gate/decisions.md`.

## Acceptance criteria

- Given the edited baseline, when the gate runs, then it exits 0 and prints no `reached`, `gone` or raised line.
- Given `git diff` of the baseline, then no value went down and no entry was added.
- Given `grep 156 baseline.json`, then nothing is found.

## Quality bar

- `npx vitest run packages/elk-engine/test/coverage-gate packages/elk-engine/test/architecture` is green.
- Commit: `ci(coverage): drop the four files the new rows cover`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
