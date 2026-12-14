<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the per-file check

## Context

`npm run coverage` gates only the totals. `coverage/coverage-summary.json` holds, per absolute file path, `lines`,
`statements`, `branches` and `functions`, each `{ total, covered, skipped, pct }`, plus a `total` key.

## Task

Write the tests first, then `packages/elk-engine/tools/coverage-gate/check.ts`, in the shape of `tools/codeql/check.ts`:

```
npx tsx packages/elk-engine/tools/coverage-gate/check.ts <baseline.json> <coverage-summary.json>
exit 0 ok (reports may be printed)   1 a file failed   2 usage, unreadable input or an invalid baseline
```

The header comment states the ratchet rules: values only go up; an entry leaves at 90% on all four; an unlisted file never
gets an entry; where values are recorded (D3: a clean clone, with the command); what each reason means (D5).

## Interface contracts

```ts
export const METRICS = ['lines', 'statements', 'branches', 'functions'] as const;
export type Metric = (typeof METRICS)[number];
export const BAR = 90;
export type Reason = 'unreachable' | 'debug-only' | 'needs-evidence';
export type Percentages = Readonly<Record<Metric, number>>;
export interface BaselineEntry {
  readonly file: string; // repository-relative, forward slashes: packages/elk-engine/src/...
  readonly coverage: Percentages;
  readonly reason: Reason;
  readonly note: string; // the items; "<File>.java:<line>" for an unreachable one
  readonly issue?: number; // required for needs-evidence, absent otherwise
}
export interface Failure { readonly file: string; readonly metric: Metric; readonly actual: number; readonly required: number }
export interface Report {
  readonly failures: readonly Failure[];
  readonly reached: readonly string[]; // listed, now at BAR or above on all four
  readonly gone: readonly string[]; // listed, not in the summary
}
export function percentagesOf(summary: unknown, root: string): ReadonlyMap<string, Percentages>; // drops `total`
export function baselineProblems(entries: readonly BaselineEntry[]): string[];
export function compareCoverage(measured: ReadonlyMap<string, Percentages>, baseline: readonly BaselineEntry[]): Report;
export function formatReport(report: Report): string;
```

For an unlisted file `required` is `BAR`; for a listed one it is the recorded value, for each of the four metrics (D2).

`baselineProblems` returns one message per defect: a duplicate `file`; a value outside 0 to 100; all four values at `BAR` or
above (no entry needed); an unknown `reason`; an empty `note`; `unreachable` without a `<Name>.java:<line>` in the note;
`needs-evidence` without a positive integer `issue`; another reason with one.

## Write-set

`packages/elk-engine/tools/coverage-gate/check.ts`, `packages/elk-engine/test/coverage-gate/check.test.ts` (both new).

## Read-set

`packages/elk-engine/tools/codeql/check.ts`, `packages/elk-engine/test/codeql/check.test.ts`, `tools/repo-root.ts`,
[decisions.md](../decisions.md) D1, D2, D4, D6.

## Acceptance criteria

1. Given a file absent from the baseline at 89.99 in one metric, when compared, then one failure names the file, the metric,
   89.99 and 90. At exactly 90 there is none.
2. Given a listed file one hundredth below its recorded value in one metric, then that metric fails, also when it is above
   90. Given equal or higher values, then nothing fails.
3. Given a listed file at 90 or more on all four, then it is in `reached` and the exit code is 0.
4. Given a file with 0 of 0 in every metric (`pct` 100 in the summary), then nothing is printed for it.
5. Given an invalid baseline, a missing summary or no arguments, then `main` exits 2 with a message that names the path or
   the entry. Run `main` through `execFileSync` on temporary files for the exit codes 0, 1 and 2.

`formatReport` starts each line group with `coverage gate:` as `run.sh` does, gives actual and required values, and says what
to do: "add tests" for a failure, "remove its entry" for `reached` and `gone`.

## Observability

N/A: no new observable operations; the gate's output is its log.

## Rollback

Reversible: revert the commit.
