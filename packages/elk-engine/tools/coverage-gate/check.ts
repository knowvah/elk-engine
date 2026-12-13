// SPDX-License-Identifier: EPL-2.0
// The per-file half of the coverage gate: every file must be at 90% on lines, statements, branches and functions. The
// files that were below when the gate came (issue #146) are listed in tools/coverage-gate/baseline.json, and each must
// keep its recorded value in all four metrics. run.sh runs this after a green `vitest run --coverage`.
//
//   npx tsx packages/elk-engine/tools/coverage-gate/check.ts <baseline.json> <coverage-summary.json>
//   exit 0 ok (reports may be printed), 1 a file failed, 2 usage, unreadable input or an invalid baseline
//
// The baseline is a ratchet:
// - Values only go up. A drop is fixed with tests, never by lowering a value. The one exception is a Node or vitest
//   upgrade that counts unchanged code differently: the change that upgrades records the values again and says so.
// - An entry leaves when its file is at 90% on all four; the gate reports it and does not fail. It also reports a file
//   that rose above its entry: raise the entry, or the gain can be lost again.
// - A file that is not listed never gets an entry. There is no update mode, on purpose.
// - A renamed file keeps its entry: change `file` and keep the values. The entry of a deleted file leaves.
// - The check cannot see an edit of the baseline that breaks these rules. Whoever reviews a change has to read the diff
//   of baseline.json: a lowered value needs the maintainer's agreement, and a file that is new there must be a rename.
//
// Values are the floored percentages of the JSON summary, compared exactly. Record a raised value in a clean clone,
// without sweep caches, oracle or models, because that is what CI can reach. The clone has only committed work, so
// commit the tests first; `npm ci` needs the npm.pkg.github.com login of ~/.npmrc (see .npmrc). Then read the file's
// line:
//     d="$(mktemp -d)" && git clone . "$d/c" && cd "$d/c" && npm ci && npm run coverage
//     grep '/<File>.ts"' coverage/coverage-summary.json
// Code review: the first values were recorded on macOS, and CI runs on linux. Revisit if the first CI run of this gate
// fails without a change to the file or its tests.
//
// Reasons. Count the items the pinned Java makes unreachable, and the debug-only ones, as covered: if the file is then
// at 90% on all four, the reason is `unreachable` or `debug-only`, whichever has more items. Otherwise it is
// `needs-evidence`, with the issue that will add the tests.
import { readFileSync, realpathSync } from 'node:fs';
import { relative, sep } from 'node:path';
import { pathToFileURL } from 'node:url';
import { REPO_ROOT } from '../repo-root.js';

export const METRICS = ['lines', 'statements', 'branches', 'functions'] as const;
export type Metric = (typeof METRICS)[number];

/** The percentage every file must reach in every metric. */
export const BAR = 90;

const REASONS = ['unreachable', 'debug-only', 'needs-evidence'] as const;
export type Reason = (typeof REASONS)[number];

export type Percentages = Readonly<Record<Metric, number>>;

export interface BaselineEntry {
  /** Repository-relative, with forward slashes: `packages/elk-engine/src/...`. */
  readonly file: string;
  readonly coverage: Percentages;
  readonly reason: Reason;
  /** The uncovered items; `<File>.java:<line>` for an unreachable one. */
  readonly note: string;
  /** Required for `needs-evidence`, absent otherwise. */
  readonly issue?: number;
}

export interface Failure {
  readonly file: string;
  readonly metric: Metric;
  readonly actual: number;
  readonly required: number;
}

export interface Report {
  readonly failures: readonly Failure[];
  /** Listed, and now at {@link BAR} or above in every metric. */
  readonly reached: readonly string[];
  /** Listed, and not in the summary. */
  readonly gone: readonly string[];
}

type Summary = Readonly<Record<string, Readonly<Partial<Record<Metric, { readonly pct: number }>>>>>;

const TOTAL_KEY = 'total';
const PREFIX = 'coverage gate:';
const EXIT = { ok: 0, failed: 1, unusable: 2 } as const;
const ENTRY_KEYS: readonly string[] = ['file', 'coverage', 'reason', 'note', 'issue'];
const JAVA_LINE = /\b\w+\.java:\d+/;

const atBar = (coverage: Percentages): boolean => METRICS.every((m) => coverage[m] >= BAR);

/** The four percentages per file of an istanbul JSON summary, keyed by the path relative to `root`. */
export function percentagesOf(summary: unknown, root: string): ReadonlyMap<string, Percentages> {
  const files = Object.entries(summary as Summary).filter(([name]) => name !== TOTAL_KEY);
  // Without this, a report that measured nothing would pass: no file is low, and a missing one is only printed.
  if (files.length === 0) throw new Error('the coverage summary has no file');
  return new Map(
    files.map(([name, metrics]) => {
      // Code review: a summary written under another root gives `../` names, so every entry looks gone and low files fail
      // at 90%. Revisit if the summary is ever made on another machine or in another checkout.
      const file = relative(root, name).split(sep).join('/');
      const pct = (m: Metric): number => {
        const value = metrics[m]?.pct;
        if (typeof value !== 'number') throw new Error(`${file} has no ${m} percentage`);
        return value;
      };
      const coverage: Percentages = {
        lines: pct('lines'),
        statements: pct('statements'),
        branches: pct('branches'),
        functions: pct('functions'),
      };
      return [file, coverage] as const;
    }),
  );
}

function coverageProblems(coverage: Percentages): string[] {
  const outside = METRICS.filter((m) => !(coverage[m] >= 0 && coverage[m] <= 100));
  if (outside.length > 0) return outside.map((m) => `${m} is ${coverage[m]}, not in 0 to 100`);
  return atBar(coverage) ? [`is at ${BAR} in every metric, so it needs no entry`] : [];
}

function reasonProblems(entry: BaselineEntry): string[] {
  if (!REASONS.includes(entry.reason)) return [`unknown reason ${entry.reason}`];
  if (entry.reason === 'needs-evidence')
    return Number.isInteger(entry.issue) && Number(entry.issue) > 0 ? [] : ['needs-evidence needs an issue number'];
  const problems = entry.issue === undefined ? [] : [`${entry.reason} takes no issue number`];
  if (entry.reason === 'unreachable' && !JAVA_LINE.test(entry.note)) problems.push('cites no <Name>.java:<line>');
  return problems;
}

const isRecord = (value: unknown): value is Readonly<Record<string, unknown>> =>
  typeof value === 'object' && value !== null && !Array.isArray(value);

function entryShapeProblems(entry: unknown): string[] {
  if (!isRecord(entry)) return ['is not an object'];
  const { coverage } = entry;
  const unknown = Object.keys(entry).filter((key) => !ENTRY_KEYS.includes(key));
  return [
    ...(['file', 'reason', 'note'] as const)
      .filter((key) => typeof entry[key] !== 'string')
      .map((key) => `needs a text ${key}`),
    ...METRICS.filter((m) => !isRecord(coverage) || typeof coverage[m] !== 'number').map(
      (m) => `needs a number for ${m}`,
    ),
    ...unknown.map((key) => `has an unknown field ${key}`),
  ];
}

/** The entries of a parsed baseline.json. Throws with the defects of the shape, or else {@link baselineProblems}. */
export function parseBaseline(value: unknown): readonly BaselineEntry[] {
  if (!Array.isArray(value)) throw new Error('the baseline is not a list of entries');
  const shape = value.flatMap((entry: unknown, i) =>
    entryShapeProblems(entry).map((problem) => {
      const name = isRecord(entry) && typeof entry['file'] === 'string' ? entry['file'] : `entry ${i + 1}`;
      return `${name}: ${problem}`;
    }),
  );
  const problems = shape.length > 0 ? shape : baselineProblems(value as BaselineEntry[]);
  if (problems.length > 0) throw new Error(`the baseline is invalid:\n  ${problems.join('\n  ')}`);
  return value as BaselineEntry[];
}

/** One message per defect of the entries of a baseline that has the right shape. */
export function baselineProblems(entries: readonly BaselineEntry[]): string[] {
  const files = entries.map((e) => e.file);
  const duplicates = new Set(files.filter((file, i) => files.indexOf(file) !== i));
  return [
    ...[...duplicates].map((file) => `${file}: is listed more than once`),
    ...entries.flatMap((e) =>
      [...coverageProblems(e.coverage), ...(e.note.trim() === '' ? ['has no note'] : []), ...reasonProblems(e)].map(
        (problem) => `${e.file}: ${problem}`,
      ),
    ),
  ];
}

/** Every value below its bar: the recorded value for a listed file, {@link BAR} for any other. */
export function compareCoverage(
  measured: ReadonlyMap<string, Percentages>,
  baseline: readonly BaselineEntry[],
): Report {
  const recorded = new Map(baseline.map((e) => [e.file, e.coverage]));
  const failures = [...measured].flatMap(([file, actual]) =>
    METRICS.map((metric) => ({
      file,
      metric,
      actual: actual[metric],
      required: recorded.get(file)?.[metric] ?? BAR,
    })).filter((f) => f.actual < f.required),
  );
  const reached = [...recorded.keys()].filter((file) => {
    const actual = measured.get(file);
    return actual !== undefined && atBar(actual);
  });
  return { failures, reached, gone: [...recorded.keys()].filter((file) => !measured.has(file)) };
}

/** `<file> <metric> <recorded>% -> <measured>%` for each value above its entry, without the files at {@link BAR}. */
export function raisedValues(
  measured: ReadonlyMap<string, Percentages>,
  baseline: readonly BaselineEntry[],
): readonly string[] {
  return baseline.flatMap(({ file, coverage }) => {
    const actual = measured.get(file);
    if (actual === undefined || atBar(actual)) return [];
    return METRICS.filter((m) => actual[m] > coverage[m]).map((m) => `${file} ${m} ${coverage[m]}% -> ${actual[m]}%`);
  });
}

function group(items: readonly string[], one: string, many: string): string[] {
  if (items.length === 0) return [];
  return [`${PREFIX} ${items.length} ${items.length === 1 ? one : many}:`, ...items.map((item) => `  ${item}`)];
}

export function formatReport(report: Report): string {
  const rule = 'add tests (never lower a baseline value or add an entry)';
  const lines = [
    ...group(
      report.failures.map((f) => `${f.file} ${f.metric} ${f.actual}%, required ${f.required}%`),
      `file value is below its bar; ${rule}`,
      `file values are below their bars; ${rule}`,
    ),
    ...group(
      report.reached,
      `listed file has reached ${BAR}% in every metric; remove its entry from the baseline`,
      `listed files have reached ${BAR}% in every metric; remove their entries from the baseline`,
    ),
    ...group(
      report.gone,
      'listed file is not in the report; remove its entry from the baseline',
      'listed files are not in the report; remove their entries from the baseline',
    ),
  ];
  return lines.length === 0 ? `${PREFIX} every file is at its bar` : lines.join('\n');
}

export function formatRaised(raised: readonly string[]): string {
  const rule = 'raise the entry, with the value of a clean clone (see check.ts)';
  return group(
    raised,
    `value is above its baseline entry; ${rule}`,
    `values are above their baseline entries; ${rule}`,
  ).join('\n');
}

/** GitHub Actions annotations for what does not fail the gate: nobody opens the log of a green run. */
export function annotations(report: Report, raised: readonly string[]): string[] {
  const notice = (text: string): string => `::notice title=coverage gate::${text.replaceAll('%', '%25')}`;
  return [
    ...report.reached.map((file) => notice(`${file} has reached ${BAR}%; remove its baseline entry`)),
    ...report.gone.map((file) => notice(`${file} is not in the report; remove its baseline entry`)),
    ...raised.map((value) => notice(`${value}; raise its baseline entry`)),
  ];
}

function readJson(path: string): unknown {
  try {
    return JSON.parse(readFileSync(path, 'utf8'));
  } catch (cause) {
    throw new Error(`cannot read ${path}: ${(cause as Error).message}`, { cause });
  }
}

/** The text of a run, and whether a file failed. */
function check(baselinePath: string, summaryPath: string): { readonly lines: readonly string[]; readonly ok: boolean } {
  const baseline = parseBaseline(readJson(baselinePath));
  const measured = percentagesOf(readJson(summaryPath), REPO_ROOT);
  const report = compareCoverage(measured, baseline);
  const raised = raisedValues(measured, baseline);
  const ok = report.failures.length === 0;
  const lines = [formatReport(report)];
  if (!ok) lines.push(`${PREFIX} the required value is the file's entry in ${baselinePath}, or ${BAR}% without one`);
  if (raised.length > 0) lines.push(formatRaised(raised));
  if (process.env['GITHUB_ACTIONS'] === 'true') lines.push(...annotations(report, raised));
  return { lines, ok };
}

function main(argv: readonly string[]): number {
  const [baselinePath, summaryPath] = argv;
  if (baselinePath === undefined || summaryPath === undefined) {
    process.stderr.write('usage: check.ts <baseline.json> <coverage-summary.json>\n');
    return EXIT.unusable;
  }
  try {
    const { lines, ok } = check(baselinePath, summaryPath);
    process.stdout.write(`${lines.join('\n')}\n`);
    return ok ? EXIT.ok : EXIT.failed;
  } catch (error) {
    process.stderr.write(`${PREFIX} ${(error as Error).message}\n`);
    return EXIT.unusable;
  }
}

// Without realpathSync the check would not run through a symlinked path, such as macOS's $TMPDIR, and the gate would
// pass.
// Code review: run.sh reads a silent exit 0 as a pass, so if this guard is ever false the check is skipped unseen.
// Revisit if run.sh starts this file in another way than `npx tsx <path>`.
const entry = process.argv[1];
if (entry !== undefined && pathToFileURL(realpathSync(entry)).href === import.meta.url) {
  process.exitCode = main(process.argv.slice(2));
}
