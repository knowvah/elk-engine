<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: split the phase sweep

## Context

`test/corpus/phase-sweep.test.ts` reads `results.jsonl`, selects cases by a stride rule, replays each through the port and
compares a hash, all in one `it`. D1 to D3 of the [decisions](../decisions.md) say how it is split and why.

## Task

Paths are relative to `packages/elk-engine/`.

1. **Tests first:** `test/helpers/layered-phase-sweep-shard.test.ts`.
   - `selectCases(lines, stride)` on a handful of made-up lines (two models, several real strategy names, plus a `refused` and a
     `timeout` line): stride 1 returns every ok and throws line in file order; stride 2 returns exactly the ids the rule
     `(model index + strategy index) % 2 === 0` gives, written out as literals. Work the literals out by hand from the rule's
     doc comment and the enum order, not from the function.
   - `shardCases(cases, shard)`: for ten items, the four shards written out; together they hold every item once.
   - The files: `test/corpus/phase-sweep-*.test.ts` are exactly numbers 1 to `PHASE_SWEEP_SHARDS`, and file `<n>` calls
     `describePhaseSweepShard(<n>)`.

   Journal the red run.
2. **Helper:** `test/helpers/layered-phase-sweep-shard.ts`. Move the code of today's test file there. Verbatim: `strategyIndex`,
   `portHash`, `throwsVerdict`, the skip reason, `beforeAll`, the limit, the assertion and its title, the doc comment of the
   stride rule. Changed: the selection becomes the two pure functions, the `describe` title ends in `shard <n> of 4`, the log
   line gains `shard=<n>/4`, and the header comment explains the split (one worker and one limit per file; why by ordinal).
   `cases`, `refused` and `timeout` in the log line stay counts of the whole file.
3. **Files:** `test/corpus/phase-sweep-1.test.ts` to `-4.test.ts`: the SPDX line (a fitness test checks it), one comment line
   that names the helper, the import and the call. `git rm test/corpus/phase-sweep.test.ts`.
4. **Same cases.** Run `npx vitest run --silent=false test/corpus/phase-sweep- test/helpers/layered-phase-sweep` from the package
   directory, then the same with `PHASE_SWEEP_STRIDE=1`. Journal the four log lines of each. The sums must be `checked` 15,101
   and `throws-checked` 1,320 at stride 2, and `checked` 30,265 and `throws-checked` 2,648 at stride 1, with `mismatches=0` everywhere.
5. **Control.** Copy `.phase-sweep/results.jsonl` to a directory under `$TMPDIR`, change one hex digit of the `sha256` of one
   case that stride 2 selects, and run the four files with `PHASE_SWEEP_DIR` set to that directory. Exactly one shard fails, and
   its message names that case alone. Journal it. Never change the recorded file itself.
6. Make a temporary commit.

## Write-set

`test/helpers/layered-phase-sweep-shard.ts`, `test/helpers/layered-phase-sweep-shard.test.ts`,
`test/corpus/phase-sweep-{1,2,3,4}.test.ts`, `test/corpus/phase-sweep.test.ts` (deleted).

## Read-set

- [decisions.md](../decisions.md)
- `test/corpus/phase-sweep.test.ts`, whole file
- `test/helpers/layered-phase-sweep.ts`, the line types, `isOk`, `isThrows`, `readSweep`
- `test/corpus/corpus.ts`, `repoRoot` and `resolveModelsDir` (from a helper: `../corpus/corpus.js`)

## Interface contracts

```ts
export const PHASE_SWEEP_SHARDS = 4;
/** The ok and throws lines the stride rule selects, in file order. */
export function selectCases(lines: readonly SweepLine[], stride: number): (SweepOk | SweepThrows)[];
/** Every PHASE_SWEEP_SHARDS-th case, from the 1-based shard number on. */
export function shardCases<T>(cases: readonly T[], shard: number): T[];
export function describePhaseSweepShard(shard: number): void;
```

T2 consumes the file names `test/corpus/phase-sweep-<n>.test.ts` and the wall time of the two runs of step 4.

## Acceptance criteria

- Given any list and the four shard numbers, when `shardCases` runs, then each item is in exactly one shard.
- Given the recorded sweep, when the four files run at stride 2 and at stride 1, then their counts add up to those of step 4 and
  no case mismatches.
- Given one altered hash, when the four files run, then one shard fails and names that case.
- Given a shard file removed or calling another number, when the helper's test runs, then it fails.
- Given no models directory or no recording, when a shard file runs, then it skips with today's message.

## Observability

The log line per shard (step 2). No other observable operation.

## Rollback

Reversible: revert the commit.
