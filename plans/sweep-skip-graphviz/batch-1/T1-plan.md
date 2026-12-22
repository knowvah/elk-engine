<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: leave the Graphviz algorithms out of the sweep plan

## Context

`planModel` retargets every model to every algorithm of `run.sh --list-algorithms`. Five of the 19 cannot run in the harness.

## Task

Paths are relative to `packages/elk-engine/`.

1. **Before.** Journal the output of `tools/oracle/sweep.sh --plan-only` (23,420 at planning).
2. **Tests first.** Create `test/corpus/oracle-algorithms.test.ts` and add cases to `test/corpus/sweep.test.ts` for the criteria below. Change
   no existing line except the import list. Journal the red run.
3. **Create `tools/corpus/oracle-algorithms.ts`** (D2): move `listAlgorithms` out of `sweep.ts` and `parity-report.ts`, which import it; keep
   its messages. Use `sweep.ts`'s 64 MiB buffer. Add `runsInHarness`. Remove imports and constants that become unused.
4. **`planModel`** filters the retarget algorithms with `runsInHarness` (D1). Update the JSDoc of `planCases` in one sentence. Keep
   `sweep.ts` at or below 500 lines.
5. **After.** Journal `sweep.sh --plan-only`, and `sweep.sh --plan-only --filter graphviz` (0 cases).
6. Per-task gates, with `npx vitest run test/corpus/oracle-algorithms.test.ts test/corpus/sweep.test.ts test/corpus/parity-report.test.ts
   test/corpus/parity-report-ts.test.ts test/corpus/sweep-oracle-callers.test.ts`. Temporary commit.

## Write-set

`tools/corpus/oracle-algorithms.ts`, `tools/corpus/sweep.ts`, `tools/corpus/parity-report.ts`, `test/corpus/oracle-algorithms.test.ts`,
`test/corpus/sweep.test.ts`.

## Read-set

[decisions.md](../decisions.md) D1, D2, D4; `tools/corpus/sweep.ts:118-168`, `:411-452`; `tools/corpus/parity-report.ts:306-317`;
`tools/corpus/census.ts:40-60`; `test/corpus/sweep.test.ts:20-140` and its `fakeScript` helper in `describe('runShard')`.

## Interface contracts

Output, used by T2:

```ts
export function listAlgorithms(script: string): string[]; // throws on a non-zero exit or a non-string[] output
export function runsInHarness(algorithm: string): boolean; // full id; false for org.eclipse.elk.graphviz.*
```

## Acceptance criteria

- Given a list with `org.eclipse.elk.graphviz.dot`, when cases are planned, then no retarget case names it and the cases of the other
  algorithms are the same as for the list without it.
- Given a census model whose root algorithm is `org.eclipse.elk.graphviz.dot`, when cases are planned, then its native cases are planned.
- Given a script that prints a JSON string array, when `listAlgorithms` runs it, then it returns that array; given exit 3, or output that is
  no string array, then it throws with the message of today.
- Given `layered`, `box` and each of the five Graphviz ids, when `runsInHarness` is asked, then only the five give false.
- Given the live oracle, when `sweep.sh --plan-only` runs, then it prints 18,930 cases: 72, 7,184 and 11,674.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
