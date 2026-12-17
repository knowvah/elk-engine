<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the assertion rule, its test, and both sweeps

**Owner:** orchestrator. **Budget:** 20 min. Paths are relative to `packages/elk-engine/`.

## Context

Both sweeps' `throwsVerdict` return `undefined` for any port throw on a case the oracle threw on
(`test/corpus/loops-sweep.test.ts:88-103`, `test/corpus/compound-sweep.test.ts:84-99`). The ruling on #181 (D0) adds one
failing arm: the port threw an `AssertionError` and the oracle's class is not `AssertionError`.

## Write-set

- `test/helpers/sweep-assertion-rule.ts` (create)
- `test/helpers/sweep-assertion-rule.test.ts` (create)
- `test/corpus/loops-sweep.test.ts` (header `:8-9`, `throwsVerdict` and its doc comment, one import)
- `test/corpus/compound-sweep.test.ts` (the same)
- this mission's `decision-journal.md`

## Read-set

- [decisions.md](../decisions.md) D0-D3
- `src/java/lang/AssertionError.ts`, `src/java/lang/DevAssert.ts:27-31`
- `test/corpus/labels-sweep.test.ts:79-88` (how the class-comparing sweeps word their mismatch)
- `test/helpers/assertion-error-of.ts` and its test (helper and test shape in `test/helpers/`)

## Steps (TDD)

1. Red: write `sweep-assertion-rule.test.ts` with the acceptance cases below, importing the not-yet-written helper; run
   `npx vitest run packages/elk-engine/test/helpers/sweep-assertion-rule.test.ts` from the root and journal the failure.
2. Green: write the helper (SPDX header, a doc comment citing #181 and the ruling; the oracle name as a named constant).
3. In each sweep: import the helper and `messageOf` stays local; in `throwsVerdict`'s `catch`, push the pair as today, then
   return the D3 mismatch line when `portAssertionHidesThrow(line.class, error)`; otherwise `undefined`. Rewrite the doc
   comment ("The class is compared only for `AssertionError` (#181): …") and the header sentence on `throws` cases.
4. Run the T1 gates of the README; journal a `result` row with counts.
5. Commit: `git -c commit.gpgsign=false commit -F <file>`, subject
   `test(corpus): fail a port assertionerror on an oracle-throws sweep case` (≤ 72 chars), no attribution lines.

## Acceptance criteria

- Given oracle class `NullPointerException` and a port `TypeError`, when the helper runs, then it returns `false`; the
  same for `IndexOutOfBoundsException`/`TypeError` and `IllegalStateException`/the port's `IllegalStateException`.
- Given oracle class `NullPointerException` and `new AssertionError('x')` (also one from a failing `devAssert` under
  `withAssertions(true, …)`), when the helper runs, then it returns `true`.
- Given oracle class `AssertionError` and a port `AssertionError`, when the helper runs, then it returns `false`.
- Given a non-`Error` thrown value (a string) or a plain `Error` named `AssertionError` that is not the shim, when the
  helper runs, then it returns `false` (D2).
- Given the two sweeps with their caches absent (`LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent`), when
  vitest runs them, then each reports its one skipped test, as at the base.

## Interface contracts

Output, consumed by both sweeps: `portAssertionHidesThrow(oracleClass: string, error: unknown): boolean`.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: revert the commit.
