<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: `Int32.abs` with JVM vectors

## Context

`src/java/lang/Int32.ts` exports `add sub mul div rem neg shl shr ushr`, each proven by the `i32` block of
`test/golden/refs/java/lang.json` (558 rows), which `tools/vectors/JavaVectors.java` records (`OPS` at `:43`, `INTS` at
`:41`, `i32Rows` at `:249-263`, `apply` at `:265-278`) and `Int32.test.ts:34-43` replays through its `OPS` table.
Java's `Math.abs(int)` has no shim; [D1](../decisions.md#d1), [D2](../decisions.md#d2).

## Task

1. **Vectors.** In `JavaVectors.java`: append `"abs"` to `OPS`; add `ABS_INTS` (D2's ten values) next to `INTS`; in
   `i32Rows` pick `ABS_INTS` for `a` and `{0}` for `b` when `op` is `"abs"` (as `neg` takes `{0}`); add
   `case "abs" -> Math.abs(a);` to `apply`. Nothing else in the file.
2. **Record.** `uptime` (≤ 12), then from the package
   `nice -n 10 tools/vectors/java-vectors.sh test/golden/refs/java`. Check:
   - `git diff --stat -- test/golden/refs/java/` lists `lang.json` only;
   - `git diff -- test/golden/refs/java/lang.json` is ten added lines inside `i32`, after the last `ushr` row, and
     nothing removed;
   - the `abs` row for `-2147483648` has `r` `-2147483648`, and the one for `-2147483647` has `2147483647`.
   Journal the command, exit code, and these three facts (regen row: `lang.json`, no patch id change).
3. **Red.** In `Int32.test.ts`: import `abs`, add `abs: (a) => abs(a)` to `OPS`, change `toBe(558)` to `toBe(568)` (R1:
   journal old, new, reason), and add a named case `abs keeps MIN_VALUE and returns +0 for 0`
   (`abs(INT_MIN) === INT_MIN`, `abs(INT_MIN + 1) === INT_MAX`, `Object.is(abs(0), 0)`, `abs(-7) === 7`). Run it:
   it fails on the missing export. Journal the failure.
4. **Green.** Add `abs` to `Int32.ts` after `neg`, with a JSDoc that states the `MIN_VALUE` case and the `@see` Javadoc
   URL of D1. Run `npx vitest run src/java/lang/Int32.test.ts`.
5. Commit (temporary, per task): `feat(java): add int32.abs from the math.abs(int) javadoc`.

## Write-set

`tools/vectors/JavaVectors.java`, `test/golden/refs/java/lang.json` (by script only), `src/java/lang/Int32.ts`,
`src/java/lang/Int32.test.ts`, the journal.

## Read-set

`src/java/lang/Int32.ts` (whole, 80 lines), `src/java/lang/Int32.test.ts:1-43`, `tools/vectors/JavaVectors.java:36-62`
and `:249-278`, `tools/vectors/java-vectors.sh`.

## Interface contract (consumed by T2, T3)

`export function abs(a: number): number` in `src/java/lang/Int32.ts`; input an int32 `number`, output an int32
`number`; `abs(-2147483648) === -2147483648`; `abs(0)` is `+0`. Callers use the existing `import * as Int32`.

## Acceptance criteria

- Given the edited recorder, when `java-vectors.sh` runs, then `lang.json` gains exactly ten `abs` rows and the other
  six refs it writes are byte-identical.
- Given `abs` is not yet exported, when `Int32.test.ts` runs, then it fails (red journaled).
- Given `Int32.abs`, when the 568 `i32` rows replay, then every row equals its JVM `r`.
- Given `abs(0)`, then `Object.is(result, 0)` is true.

## Quality bar

AD-9: written from the Javadoc only, never OpenJDK source. `npm run typecheck`, prettier on the two TS files,
`npx tsx tools/complexity/check.ts src/java/lang`.

## Observability

N/A — no new observable operations (library-internal shim).

## Rollback

Reversible: revert the commit; the ref rows are additive.
