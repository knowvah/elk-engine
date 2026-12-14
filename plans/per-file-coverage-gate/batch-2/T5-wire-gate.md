<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: the baseline and the wiring

## Task

1. **Baseline.** A scratch script in `$TMPDIR` joins `classification.md` with the four percentages of T2's clean-clone
   `coverage-summary.json` and writes `packages/elk-engine/tools/coverage-gate/baseline.json`: an array of `BaselineEntry`,
   sorted by `file`. Format it with Prettier. Do not commit the script (D6).
2. **`run.sh`.** After vitest exits 0, run
   `npx tsx "$ROOT/tools/coverage-gate/check.ts" "$ROOT/tools/coverage-gate/baseline.json" coverage/coverage-summary.json`,
   append its output to the log and the terminal, and let its exit code be the gate's. When vitest fails nothing changes: the
   same classification, the same exit code (D8). "coverage gate: ok" is printed only when both pass. Update the header.
3. **Text reporter.** In the root `vitest.config.ts`: `reporter: [['text', { skipEmpty: true }], 'json-summary', 'cobertura']`.
   The global thresholds and the `include` stay.
4. **Tests**, new files only:
   - `test/coverage-gate/baseline.test.ts`: `baselineProblems` of the committed file is empty; each `file` exists in the
     repository; the entries are sorted. No test counts the entries.
   - `test/coverage-gate/run.test.ts`: `run.sh` end to end without vitest. Copy `run.sh` and `tools/lib/repo-root.sh` into a
     temporary `packages/elk-engine/tools/` tree and put a stub `npx` first on `PATH` (tried at planning: it works, and logs go
     to the temporary root). Never point the test at the real tree: it runs inside the real coverage run, which owns `coverage/`.

## Write-set

`packages/elk-engine/tools/coverage-gate/{baseline.json,run.sh}`, `vitest.config.ts`,
`packages/elk-engine/test/coverage-gate/{baseline,run}.test.ts`.

## Read-set

T1's interface, `classification.md`, D2, D3, D6, D8, D9, `packages/elk-engine/tools/lib/repo-root.sh`,
`packages/elk-engine/test/architecture/coverage-gate.test.ts` (frozen: it must pass unedited).

## Acceptance criteria

- Given a stub vitest that exits 0 and a stub check that exits 1, when `run.sh` runs, then it exits 1, the check's output is in
  the terminal and in the log, and "coverage gate: ok" is not printed.
- Given a stub vitest that exits 1, then the check is not started and the exit code is 1.
- Given this commit in a new clean clone, when `npm run coverage` runs there, then it exits 0 with no failure and no `reached`
  or `gone` line. Given the worktree, then it exits 0 too.
- Given the real summary and a copy of the baseline in `$TMPDIR` with one value raised by 0.01, then `check.ts` exits 1 and names
  that file; with one entry deleted, it exits 1 and names the deleted file. Journal both outputs.
- Given `env -u AI_AGENT -u CLAUDECODE npx vitest run --coverage <one test file>`, then the table has no row with four zeros for
  a file without statements, for example `ICostFunction.ts` (D9; such a partial run fails the thresholds, as expected).

## Observability

N/A: the gate's output and log are its report.

## Rollback

Reversible: revert the commit. CI then gates the totals only.
