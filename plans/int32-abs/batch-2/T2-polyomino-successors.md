<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: polyomino successors (rows 2-4 of #192)

## Context

`SuccessorMaxNormWindingInMathPosSense.ts:17` and `SuccessorJitter.ts:22` compute
`Math.max(Math.abs(x), Math.abs(y))`; `SuccessorLineByLine.ts:25` tests `Math.abs(x) > Math.abs(y)`. Java
(`alg.common/src/.../polyomino/Successor*.java:79/83/86` at `8bca22f4`) calls `Math.abs(int)`. The `_poly` argument is
unused in all three. `tools/vectors/AlgCommonVectors.java` writes `alg-common.json` as
`{ jdk, oracle, triangulation, polyomino, overlaps, spore }` (`main`, `:150-162`; header comment `:16-17`), every
scenario through `twice` (`:174-184`). [D4](../decisions.md#d4).

## Task

1. **Vectors.** In `AlgCommonVectors.java`: add `successorRows()` and call `section(out, "successors", …)` after
   `spore` in `main`. For each of the three classes (by simple class name) and every `(x, y)` in D4's 9 × 9 grid, one row
   `{name: "<Class>/<x>,<y>", x, y, result: [x', y']}` from `new <Class>().apply(new Pair<>(x, y), new Polyomino(1, 1))`
   (use the Polyomino constructor the class actually offers at the pin), through `twice`. Document the section in the
   header comment, in the form of the other sections. Ints are plain JSON (header `:11`).
2. **Record.** `uptime` (≤ 12), then from the package `nice -n 10 tools/vectors/alg-common-vectors.sh test/golden/refs/java`
   (the cache misses once: the program source changed). Check that `git diff -- test/golden/refs/java/alg-common.json`
   is additions only, at the end of the file (the new section, and the `]` / `,` punctuation it needs), and that
   stderr prints `successors: 243 scenarios`. Journal command, exit, `cache:` line, the row count, and the JVM row for
   `SuccessorLineByLine/-2147483648,0` (planning expects `[-2147483647, 0]`).
3. **Red.** Write `src/alg/common/polyomino/SuccessorVectors.test.ts`: read the `successors` section (pattern of
   `PolyominoVectors.test.ts:1-40`), map the name prefix to the port class, assert the row count (243) and that every
   row's `apply` equals `result` exactly; one `it` per class so a failure names it. Run it against the unconverted
   classes and journal which rows fail (planning expects rows with `x` or `y` at `MIN_VALUE`; any other failing row is
   stop 4).
4. **Green.** Replace each of the six `Math.abs` calls (two per file) in the three files with `Int32.abs` (they already import
   `Int32`). Run `npx vitest run src/alg/common/polyomino`.
5. Commit (temporary): `fix(alg-common): use int32.abs in the polyomino successors`.

## Write-set

`tools/vectors/AlgCommonVectors.java`, `test/golden/refs/java/alg-common.json` (by script only),
`src/alg/common/polyomino/SuccessorVectors.test.ts` (new), the three `Successor*.ts`, the journal.

## Read-set

The three `Successor*.ts` (≤ 45 lines each), `tools/vectors/AlgCommonVectors.java:1-60` and `:150-200`,
`src/alg/common/polyomino/PolyominoVectors.test.ts:1-40`, `tools/vectors/alg-common-vectors.sh:1-40`.

## Interface contract

Input from T1: `Int32.abs` (see T1). Output: none consumed by later tasks.

## Acceptance criteria

- Given the edited recorder, when `alg-common-vectors.sh` runs, then `alg-common.json` gains a last section
  `successors` with 243 rows and every earlier byte is unchanged.
- Given the unconverted classes, when `SuccessorVectors.test.ts` runs, then rows with a `MIN_VALUE` coordinate fail and
  all other rows pass.
- Given the converted classes, when the test runs, then all 243 rows equal the JVM and `Successors.test.ts` still
  passes unchanged.

## Quality bar

`npm run typecheck`; prettier on the four TS files; `npx tsx tools/complexity/check.ts src/alg/common/polyomino`.
The test asserts exact values (no tolerance: ints).

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit; the ref section is additive.
