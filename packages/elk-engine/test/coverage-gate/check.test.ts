// SPDX-License-Identifier: EPL-2.0
import { spawnSync } from 'node:child_process';
import { mkdtempSync, rmSync, symlinkSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterAll, describe, expect, it } from 'vitest';
import {
  type BaselineEntry,
  type Percentages,
  annotations,
  baselineProblems,
  compareCoverage,
  formatRaised,
  formatReport,
  parseBaseline,
  percentagesOf,
  raisedValues,
} from '../../tools/coverage-gate/check.js';
import { PACKAGE_ROOT, REPO_ROOT } from '../../tools/repo-root.js';

const FILE = 'packages/elk-engine/src/alg/force/A.ts';
const OTHER = 'packages/elk-engine/src/alg/force/B.ts';

const pct = (over: Partial<Percentages> = {}): Percentages => ({
  lines: 100,
  statements: 100,
  branches: 100,
  functions: 100,
  ...over,
});
const entry = (over: Partial<BaselineEntry> = {}): BaselineEntry => ({
  file: FILE,
  coverage: pct({ lines: 95.5, functions: 50 }),
  reason: 'needs-evidence',
  note: 'toString() has no test.',
  issue: 146,
  ...over,
});
const measured = (files: Record<string, Percentages>) => new Map(Object.entries(files));
const metric = (value: number, total = 10) => ({ total, covered: 0, skipped: 0, pct: value });
const row = (p: Percentages, total?: number) => ({
  lines: metric(p.lines, total),
  statements: metric(p.statements, total),
  branches: metric(p.branches, total),
  functions: metric(p.functions, total),
});

describe('percentagesOf', () => {
  it('reads the four percentages per repository-relative file and drops the total', () => {
    const summary = { total: row(pct()), [`/repo/${FILE}`]: row(pct({ branches: 71.42 })) };
    expect([...percentagesOf(summary, '/repo')]).toEqual([[FILE, pct({ branches: 71.42 })]]);
  });

  it('rejects a file without one of the metrics', () => {
    const summary = { [`/repo/${FILE}`]: { lines: metric(1) } };
    expect(() => percentagesOf(summary, '/repo')).toThrow(`${FILE} has no statements percentage`);
  });

  it.each([
    ['nothing', {}],
    ['only the total', { total: row(pct()) }],
  ])('rejects a summary with %s', (_name, summary) => {
    expect(() => percentagesOf(summary, '/repo')).toThrow('the coverage summary has no file');
  });
});

describe('compareCoverage', () => {
  it('fails an unlisted file below 90 in one metric, and passes it at exactly 90', () => {
    expect(compareCoverage(measured({ [FILE]: pct({ branches: 89.99 }) }), [])).toEqual({
      failures: [{ file: FILE, metric: 'branches', actual: 89.99, required: 90 }],
      reached: [],
      gone: [],
    });
    const atBar = { lines: 90, statements: 90, branches: 90, functions: 90 };
    expect(compareCoverage(measured({ [FILE]: atBar }), [])).toEqual({ failures: [], reached: [], gone: [] });
  });

  it('fails a listed file one hundredth below its recorded value, above 90 too', () => {
    const now = pct({ lines: 95.49, functions: 49.99 });
    expect(compareCoverage(measured({ [FILE]: now }), [entry()]).failures).toEqual([
      { file: FILE, metric: 'lines', actual: 95.49, required: 95.5 },
      { file: FILE, metric: 'functions', actual: 49.99, required: 50 },
    ]);
  });

  it('passes a listed file at its recorded values, and above them', () => {
    const none = { failures: [], reached: [], gone: [] };
    expect(compareCoverage(measured({ [FILE]: entry().coverage }), [entry()])).toEqual(none);
    expect(compareCoverage(measured({ [FILE]: pct({ lines: 96, functions: 60 }) }), [entry()])).toEqual(none);
  });

  it('reports a listed file that reached 90 in every metric, and an entry without a file', () => {
    const now = measured({ [FILE]: pct({ functions: 90 }) });
    expect(compareCoverage(now, [entry(), entry({ file: OTHER })])).toEqual({
      failures: [],
      reached: [FILE],
      gone: [OTHER],
    });
  });

  it('fails a listed file that dropped but is still over 90 everywhere, and says that its entry can leave', () => {
    const now = measured({ [FILE]: pct({ lines: 95, functions: 95 }) });
    expect(compareCoverage(now, [entry()])).toEqual({
      failures: [{ file: FILE, metric: 'lines', actual: 95, required: 95.5 }],
      reached: [FILE],
      gone: [],
    });
  });

  it('says nothing about a file without statements, which the summary gives 100 for 0 of 0', () => {
    const now = percentagesOf({ [`/repo/${FILE}`]: row(pct(), 0) }, '/repo');
    expect(compareCoverage(now, [])).toEqual({ failures: [], reached: [], gone: [] });
  });
});

describe('baselineProblems', () => {
  const JAVA_NOTE = 'Private constructor, A.java:12.';
  const unreachable: BaselineEntry = {
    file: OTHER,
    coverage: pct({ functions: 80 }),
    reason: 'unreachable',
    note: JAVA_NOTE,
  };

  it('accepts one valid entry of each reason', () => {
    const debug: BaselineEntry = { ...unreachable, file: 'x.ts', reason: 'debug-only', note: 'getDebugSVG().' };
    expect(baselineProblems([entry(), unreachable, debug])).toEqual([]);
  });

  it.each<[string, BaselineEntry[], string]>([
    ['a duplicate file', [entry(), entry()], 'is listed more than once'],
    ['a value over 100', [entry({ coverage: pct({ lines: 101, functions: 1 }) })], 'lines is 101, not in 0 to 100'],
    ['a value below 0', [entry({ coverage: pct({ branches: -1 }) })], 'branches is -1, not in 0 to 100'],
    ['a missing value', [entry({ coverage: { lines: 1 } as Percentages })], 'statements is undefined, not in 0 to 100'],
    ['a file at the bar', [entry({ coverage: pct({ lines: 90 }) })], 'is at 90 in every metric, so it needs no entry'],
    ['an unknown reason', [entry({ reason: 'later' as 'debug-only', issue: undefined })], 'unknown reason later'],
    ['an empty note', [entry({ note: ' ' })], 'has no note'],
    ['unreachable without a Java line', [{ ...unreachable, note: 'See A.java.' }], 'cites no <Name>.java:<line>'],
    ['needs-evidence without an issue', [entry({ issue: undefined })], 'needs-evidence needs an issue number'],
    ['needs-evidence with issue 0', [entry({ issue: 0 })], 'needs-evidence needs an issue number'],
    ['another reason with an issue', [{ ...unreachable, issue: 146 }], 'unreachable takes no issue number'],
  ])('reports %s once', (_name, entries, message) => {
    const problems = baselineProblems(entries).filter((p) => p.includes(message));
    expect(problems).toEqual([`${entries[0]?.file}: ${message}`]);
  });
});

describe('baselineProblems at its boundaries', () => {
  const PRIVATE: BaselineEntry = {
    file: OTHER,
    coverage: pct({ functions: 0 }),
    reason: 'unreachable',
    note: 'Private constructor, LayeredOptions.java:1204.',
  };

  it('accepts a recorded value of 0, a Java line of more than one digit, and a value at 100', () => {
    expect(baselineProblems([PRIVATE])).toEqual([]);
  });

  it.each<[string, BaselineEntry, string[]]>([
    ['only the range for 101 among 100s', entry({ coverage: pct({ lines: 101 }) }), ['lines is 101, not in 0 to 100']],
    ['an issue of debug-only', entry({ reason: 'debug-only' }), ['debug-only takes no issue number']],
    ['an issue of 1.5', entry({ issue: 1.5 }), ['needs-evidence needs an issue number']],
    ['an issue of -3', entry({ issue: -3 }), ['needs-evidence needs an issue number']],
  ])('reports %s and nothing else', (_name, bad, messages) => {
    expect(baselineProblems([bad])).toEqual(messages.map((m) => `${FILE}: ${m}`));
  });
});

describe('parseBaseline', () => {
  const { coverage: _coverage, ...noCoverage } = entry();
  const { file: _file, ...noFile } = entry();
  const numberFor = (m: string) => `needs a number for ${m}`;

  it('returns the entries of a valid baseline', () => {
    expect(parseBaseline([entry()])).toEqual([entry()]);
  });

  it.each<[string, unknown]>([
    ['an object', {}],
    ['null', null],
    ['a text', 'x'],
  ])('rejects %s in place of the list', (_name, value) => {
    expect(() => parseBaseline(value)).toThrow(new Error('the baseline is not a list of entries'));
  });

  it.each<[string, unknown, string[]]>([
    ['null', null, ['entry 2: is not an object']],
    ['an entry without a file', noFile, ['entry 2: needs a text file']],
    ['a note that is a number', { ...entry(), note: 1 }, [`${FILE}: needs a text note`]],
    [
      'an entry without coverage',
      noCoverage,
      ['lines', 'statements', 'branches', 'functions'].map((m) => `${FILE}: ${numberFor(m)}`),
    ],
    ['true as a value', { ...entry(), coverage: { ...pct(), lines: true } }, [`${FILE}: ${numberFor('lines')}`]],
    [
      'a text as a value',
      { ...entry(), coverage: { ...pct(), functions: '' } },
      [`${FILE}: ${numberFor('functions')}`],
    ],
    ['null as a value', { ...entry(), coverage: { ...pct(), branches: null } }, [`${FILE}: ${numberFor('branches')}`]],
    ['a misspelled field', { ...entry(), isue: 2 }, [`${FILE}: has an unknown field isue`]],
  ])('names the entry and the defect for %s', (_name, bad, messages) => {
    const expected = new Error(`the baseline is invalid:\n  ${messages.join('\n  ')}`);
    expect(() => parseBaseline([entry({ file: OTHER }), bad])).toThrow(expected);
  });
});

describe('raisedValues', () => {
  it('names each value above its entry, and says to raise the entry', () => {
    const now = measured({ [FILE]: pct({ lines: 95.51, functions: 60 }), [OTHER]: pct() });
    const raised = raisedValues(now, [entry()]);
    expect(raised).toEqual([`${FILE} lines 95.5% -> 95.51%`, `${FILE} functions 50% -> 60%`]);
    expect(formatRaised(raised)).toBe(
      [
        'coverage gate: 2 values are above their baseline entries; raise the entry, with the value of a clean clone (see check.ts):',
        `  ${FILE} lines 95.5% -> 95.51%`,
        `  ${FILE} functions 50% -> 60%`,
      ].join('\n'),
    );
  });

  it('is empty for equal and lower values, a file that reached 90, and an entry without a file', () => {
    expect(raisedValues(measured({ [FILE]: entry().coverage }), [entry()])).toEqual([]);
    expect(raisedValues(measured({ [FILE]: pct({ lines: 1, functions: 1 }) }), [entry()])).toEqual([]);
    expect(raisedValues(measured({ [FILE]: pct() }), [entry(), entry({ file: OTHER })])).toEqual([]);
  });
});

describe('annotations', () => {
  it('gives one escaped notice for each thing that does not fail the gate', () => {
    expect(annotations({ failures: [], reached: ['a.ts'], gone: ['b.ts'] }, ['c.ts lines 1% -> 2%'])).toEqual([
      '::notice title=coverage gate::a.ts has reached 90%25; remove its baseline entry',
      '::notice title=coverage gate::b.ts is not in the report; remove its baseline entry',
      '::notice title=coverage gate::c.ts lines 1%25 -> 2%25; raise its baseline entry',
    ]);
  });
});

describe('formatReport', () => {
  it('gives actual and required values and says what to do', () => {
    const text = formatReport({
      failures: [{ file: FILE, metric: 'lines', actual: 95.49, required: 95.5 }],
      reached: [OTHER],
      gone: ['x.ts', 'y.ts'],
    });
    expect(text).toBe(
      [
        'coverage gate: 1 file value is below its bar; add tests (never lower a baseline value or add an entry):',
        `  ${FILE} lines 95.49%, required 95.5%`,
        'coverage gate: 1 listed file has reached 90% in every metric; remove its entry from the baseline:',
        `  ${OTHER}`,
        'coverage gate: 2 listed files are not in the report; remove their entries from the baseline:',
        '  x.ts',
        '  y.ts',
      ].join('\n'),
    );
  });

  it('says so when there is nothing to report', () => {
    expect(formatReport({ failures: [], reached: [], gone: [] })).toBe('coverage gate: every file is at its bar');
  });
});

describe('the command line', () => {
  const dir = mkdtempSync(path.join(tmpdir(), 'coverage-check-'));
  afterAll(() => rmSync(dir, { recursive: true, force: true }));

  const write = (name: string, value: unknown): string => {
    const file = path.join(dir, name);
    writeFileSync(file, JSON.stringify(value));
    return file;
  };
  const summaryOf = (p: Percentages) => ({ total: row(pct()), [path.join(REPO_ROOT, FILE)]: row(p) });
  // The child's output must not depend on how this suite was started.
  const env: NodeJS.ProcessEnv = { ...process.env };
  for (const name of ['NODE_OPTIONS', 'NODE_V8_COVERAGE', 'GITHUB_ACTIONS']) delete env[name];
  const SCRIPT = 'tools/coverage-gate/check.ts';
  const runFrom = (packageRoot: string, args: readonly string[], extra: NodeJS.ProcessEnv = {}) => {
    const r = spawnSync(process.execPath, ['--import', 'tsx', path.join(packageRoot, SCRIPT), ...args], {
      cwd: PACKAGE_ROOT,
      encoding: 'utf8',
      env: { ...env, ...extra },
    });
    return { status: r.status, stdout: r.stdout, stderr: r.stderr };
  };
  const run = (...args: string[]) => runFrom(PACKAGE_ROOT, args);

  it('exits 0 when every file is at its bar, and when a listed file has only reached 90', () => {
    const baseline = write('ok.json', [entry()]);
    expect(run(baseline, write('same.json', summaryOf(entry().coverage)))).toEqual({
      status: 0,
      stdout: 'coverage gate: every file is at its bar\n',
      stderr: '',
    });
    const reached = run(baseline, write('reached.json', summaryOf(pct())));
    expect(reached.status).toBe(0);
    expect(reached.stdout).toContain(`remove its entry from the baseline:\n  ${FILE}\n`);
  });

  it('exits 1 when a file fails', () => {
    const r = run(write('empty.json', []), write('low.json', summaryOf(pct({ lines: 10 }))));
    expect(r.status).toBe(1);
    expect(r.stdout).toContain(`  ${FILE} lines 10%, required 90%\n`);
  });

  it('checks through a symlinked path too, instead of passing unseen', () => {
    const link = path.join(dir, 'package');
    symlinkSync(PACKAGE_ROOT, link, 'dir');
    const r = runFrom(link, [write('none.json', []), write('low10.json', summaryOf(pct({ lines: 10 })))]);
    expect(r.status).toBe(1);
    expect(r.stdout).toContain(`  ${FILE} lines 10%, required 90%\n`);
  });

  it('exits 2 on no arguments, a missing summary and an invalid baseline', () => {
    expect(run()).toMatchObject({ status: 2, stderr: 'usage: check.ts <baseline.json> <coverage-summary.json>\n' });
    const absent = path.join(dir, 'absent.json');
    const missing = run(write('b.json', []), absent);
    expect(missing.status).toBe(2);
    expect(missing.stderr).toContain(`coverage gate: cannot read ${absent}`);
    const invalid = run(write('bad.json', [entry({ note: '' })]), write('s.json', summaryOf(pct())));
    expect(invalid.status).toBe(2);
    expect(invalid.stderr).toContain(`${FILE}: has no note`);
  });

  it('exits 2 with nothing on stdout for one argument, a missing baseline, and input that checks nothing', () => {
    const good = write('good.json', []);
    const broken = path.join(dir, 'broken.json');
    writeFileSync(broken, '{');
    const unusable = (stderr: unknown) => ({ status: 2, stdout: '', stderr });
    expect(run(good)).toEqual(unusable('usage: check.ts <baseline.json> <coverage-summary.json>\n'));
    const absent = path.join(dir, 'no-baseline.json');
    expect(run(absent, good)).toEqual(
      unusable(expect.stringMatching(/^coverage gate: cannot read .*no-baseline\.json: ENOENT/)),
    );
    expect(run(good, broken)).toEqual(
      unusable(expect.stringMatching(/^coverage gate: cannot read .*broken\.json: .*JSON/)),
    );
    expect(run(good, write('only-total.json', { total: row(pct()) }))).toEqual(
      unusable('coverage gate: the coverage summary has no file\n'),
    );
    expect(run(write('object.json', {}), write('any.json', summaryOf(pct())))).toEqual(
      unusable('coverage gate: the baseline is not a list of entries\n'),
    );
  });

  it('says where a required value comes from when a file fails', () => {
    const baseline = write('listed.json', [entry()]);
    const r = run(baseline, write('dropped.json', summaryOf(pct({ lines: 95.49, functions: 50 }))));
    expect(r.status).toBe(1);
    expect(r.stdout).toContain(
      `coverage gate: the required value is the file's entry in ${baseline}, or 90% without one\n`,
    );
  });

  it('reports a raised value with exit 0, and adds a notice only under GitHub Actions', () => {
    const args = [write('old.json', [entry()]), write('raised.json', summaryOf(pct({ lines: 95.5, functions: 60 })))];
    const local = run(...args);
    expect(local).toMatchObject({ status: 0, stderr: '' });
    expect(local.stdout).toContain(`  ${FILE} functions 50% -> 60%\n`);
    expect(local.stdout).not.toContain('::notice');
    const ci = runFrom(PACKAGE_ROOT, args, { GITHUB_ACTIONS: 'true' });
    expect(ci.stdout).toBe(
      `${local.stdout}::notice title=coverage gate::${FILE} functions 50%25 -> 60%25; raise its baseline entry\n`,
    );
  });
});
