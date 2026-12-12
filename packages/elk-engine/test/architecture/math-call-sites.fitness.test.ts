// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (TP7, AD-4): every transcendental `Math.*` call in `src/`
 * is listed in `math-call-sites.json`.
 *
 * Java's `Math.sin` and kin may differ from `StrictMath` (and from V8) in the
 * last bit, so each call site is on the AD-4 known-divergences list, which
 * `docs/conformance.md` (`#math-call-sites`) documents row by row. This test
 * pins the multiset of `(file, fn)` pairs: a new call, or a removed one, fails
 * until the JSON (and the conformance table) is updated. The TS column of that
 * table is held to the source by `(file, line, fn)`: an edit that moves a call
 * fails until the cell names its new line.
 *
 * Scanning rules: non-test `src/**\/*.ts`; comments and `'...'` / `"..."`
 * strings are blanked first, so text inside them is not a call; the
 * lookbehind keeps `JavaMath.log(` (the `StrictMath.log` shim) and
 * `obj.Math.sin(` from matching. Blanking keeps the newlines, so a match gives
 * the line of its call.
 */

import { describe, it, expect } from 'vitest';
import { readdirSync, readFileSync } from 'node:fs';
import { dirname, join, relative } from 'node:path';
import { fileURLToPath } from 'node:url';
import { lineOf, lineStartsOf } from '../../tools/complexity/inventory.js';
import { REPO_ROOT } from '../../tools/repo-root.js';

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..', '..');
const SRC = join(ROOT, 'src');
const LIST_PATH = join(ROOT, 'test', 'architecture', 'math-call-sites.json');
const CONFORMANCE = 'docs/conformance.md';
const KEY_SEPARATOR = '::';
const TABLE_ANCHOR = '{#math-call-sites}';

const MATH_CALL =
  /(?<![\w$.])Math\.(sin|cos|tan|asin|acos|atan|atan2|exp|log|log10|log1p|expm1|pow|sinh|cosh|tanh|hypot|cbrt)\(/g;
/** A quoted string (kept as is) or a comment (blanked). */
const STRING_OR_COMMENT = /("(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*')|\/\/[^\n]*|\/\*[\s\S]*?\*\//g;

const HEADING = /^#{1,6} /;
/** The TS site, Java site and function cells of a table row. */
const TABLE_ROW = /^\| `(src\/[^`]+\.ts):(\d+)`\s*\| `([^`]+)`\s*\| `([a-z0-9]+)`\s*\|/;
/** A line that is meant as a table row: its first cell names something in `src/`. */
const ROW_START = /^\|\s*`?src\//;

/** One `Math.*` call in a source file, or one row of the conformance table. */
interface Call {
  readonly line: number;
  readonly fn: string;
}

interface LocatedCall extends Call {
  readonly file: string;
}

interface TableRow extends LocatedCall {
  readonly javaSite: string;
}

interface CallSite {
  readonly file: string;
  readonly fn: string;
  readonly javaSite: string;
}

interface Comparison {
  /** Found in the source, absent from the list (or more often than listed). */
  readonly unlisted: string[];
  /** Listed, absent from the source (or less often than listed). */
  readonly stale: string[];
}

const keyOf = (file: string, fn: string): string => `${file}${KEY_SEPARATOR}${fn}`;

/** Replaces comments and strings with blanks of the same length, keeping newlines. */
function blankCommentsAndStrings(source: string): string {
  return source.replace(STRING_OR_COMMENT, (match) => match.replace(/[^\n]/g, ' '));
}

/** Every `Math.*` call in one source file, in order of appearance. */
function scanCalls(source: string): Call[] {
  const lineStarts = lineStartsOf(source);
  return [...blankCommentsAndStrings(source).matchAll(MATH_CALL)].map((m) => ({
    line: lineOf(lineStarts, m.index),
    fn: m[1] as string,
  }));
}

/** The `fn` of every `Math.*` call in one source file, in order of appearance. */
function scanSource(source: string): string[] {
  return scanCalls(source).map((call) => call.fn);
}

/** The rows of the call-site table: those between the heading with its anchor and the next heading. */
function readTable(markdown: string): TableRow[] {
  const lines = markdown.split('\n');
  const start = lines.findIndex((line) => HEADING.test(line) && line.includes(TABLE_ANCHOR));
  if (start < 0) throw new Error(`no heading with ${TABLE_ANCHOR} in ${CONFORMANCE}`);
  const after = lines.slice(start + 1);
  const end = after.findIndex((line) => HEADING.test(line));
  return after.slice(0, end < 0 ? after.length : end).flatMap((line) => {
    if (!ROW_START.test(line)) return [];
    const cells = TABLE_ROW.exec(line);
    if (cells === null) throw new Error(`${CONFORMANCE} (${TABLE_ANCHOR}): cannot read the row ${line}`);
    return [{ file: cells[1]!, line: Number(cells[2]), javaSite: cells[3]!, fn: cells[4]! }];
  });
}

/**
 * The calls whose lines differ between the table and the source, one message per `(file, fn)`, with the Java site of each cited line.
 * Both sides are sorted by line, so the k-th cited line belongs to the k-th actual one.
 */
function compareLines(cited: readonly TableRow[], actual: readonly LocatedCall[]): string[] {
  const groups = new Map([...cited, ...actual].map(({ file, fn }) => [keyOf(file, fn), { file, fn }]));
  return [...groups.values()].flatMap(({ file, fn }) => {
    const ofGroup = <T extends LocatedCall>(calls: readonly T[]): T[] =>
      calls.filter((call) => call.file === file && call.fn === fn).sort((a, b) => a.line - b.line);
    const [rows, calls] = [ofGroup(cited), ofGroup(actual)];
    if (rows.length === calls.length && rows.every((row, k) => row.line === calls[k]!.line)) return [];
    const from = rows.map((row) => `${row.line} (${row.javaSite})`).join(', ') || 'none';
    const to = calls.map((call) => call.line).join(', ') || 'none';
    return [`${file} Math.${fn}: cited ${from}; actual ${to}`];
  });
}

function countKeys(keys: readonly string[]): Map<string, number> {
  const counts = new Map<string, number>();
  for (const key of keys) counts.set(key, (counts.get(key) ?? 0) + 1);
  return counts;
}

/** Multiset difference of `(file, fn)` keys in both directions; one message per surplus occurrence. */
function compareCallSites(found: readonly string[], listed: readonly string[]): Comparison {
  const foundCounts = countKeys(found);
  const listedCounts = countKeys(listed);
  const surplus = (a: Map<string, number>, b: Map<string, number>): string[] =>
    [...a].flatMap(([key, n]) => {
      const extra = n - (b.get(key) ?? 0);
      return extra > 0 ? [`${key.split(KEY_SEPARATOR).join(' Math.')} x${extra}`] : [];
    });
  return { unlisted: surplus(foundCounts, listedCounts), stale: surplus(listedCounts, foundCounts) };
}

/** Recursively collect non-test .ts files under dir. */
function collectSrc(dir: string): string[] {
  return readdirSync(dir, { withFileTypes: true }).flatMap((ent) => {
    const full = join(dir, ent.name);
    if (ent.isDirectory()) return collectSrc(full);
    return ent.name.endsWith('.ts') && !ent.name.endsWith('.test.ts') ? [full] : [];
  });
}

function scanTreeCalls(): LocatedCall[] {
  return collectSrc(SRC).flatMap((f) => {
    const file = relative(ROOT, f).split('\\').join('/');
    return scanCalls(readFileSync(f, 'utf8')).map((call) => ({ file, ...call }));
  });
}

function scanTree(): string[] {
  return scanTreeCalls().map((call) => keyOf(call.file, call.fn));
}

function readList(): CallSite[] {
  return JSON.parse(readFileSync(LIST_PATH, 'utf8')) as CallSite[];
}

const compareStrings = (a: string, b: string): number => (a < b ? -1 : a > b ? 1 : 0);

describe('fitness: non-strict Math call sites (AD-4 known-divergences list)', () => {
  it('self-check: scanning ignores comments, strings, JavaMath and member access', () => {
    const sample = [
      'const a = Math.sin(x) + Math.pow(2, 3);',
      '// Math.cos(y)',
      '/* Math.tan(y)',
      '   Math.exp(y) */',
      "const s = 'Math.log(z)';",
      'const t = JavaMath.log(z) + this.Math.asin(z);',
      'const u = Math.sqrt(4) + Math.max(1, 2) + Math.PI;',
      'const v = Math.atan2(1, 2) * Math.log10(3) + Math.log(4);',
    ].join('\n');
    expect(scanSource(sample)).toEqual(['sin', 'pow', 'atan2', 'log10', 'log']);
  });

  it('self-check: an extra Math.sin( in a fixture fails and names the file and sin', () => {
    const listed = [keyOf('src/a.ts', 'cos'), keyOf('src/b.ts', 'pow')];
    const found = [
      keyOf('src/a.ts', 'cos'),
      keyOf('src/b.ts', 'pow'),
      ...scanSource('x = Math.sin(y);').map((fn) => keyOf('src/a.ts', fn)),
    ];
    expect(compareCallSites(found, listed)).toEqual({ unlisted: ['src/a.ts Math.sin x1'], stale: [] });
  });

  it('self-check: a removed call and a repeated call are both reported', () => {
    const listed = [keyOf('src/a.ts', 'cos'), keyOf('src/b.ts', 'pow'), keyOf('src/b.ts', 'pow')];
    const found = [keyOf('src/b.ts', 'pow')];
    expect(compareCallSites(found, listed)).toEqual({
      unlisted: [],
      stale: ['src/a.ts Math.cos x1', 'src/b.ts Math.pow x1'],
    });
  });

  it('lists every call site found in src/, and nothing else', () => {
    const list = readList();
    const { unlisted, stale } = compareCallSites(
      scanTree(),
      list.map((e) => keyOf(e.file, e.fn)),
    );
    expect(
      unlisted,
      'New or more frequent Math.* call in src/. Add an entry to test/architecture/math-call-sites.json ' +
        'and a row to docs/conformance.md (#math-call-sites).',
    ).toEqual([]);
    expect(
      stale,
      'Listed Math.* call is gone from src/. Remove its entry from test/architecture/math-call-sites.json ' +
        'and its row from docs/conformance.md (#math-call-sites).',
    ).toEqual([]);
  });

  it('self-check: the scan gives the line of each call', () => {
    const sample = ['/* Math.cos(a)', '   two lines', '*/', 'x = Math.sin(a) +', '  Math.cos(a) * Math.cos(b);'].join(
      '\n',
    );
    expect(scanCalls(sample)).toEqual([
      { line: 4, fn: 'sin' },
      { line: 5, fn: 'cos' },
      { line: 5, fn: 'cos' },
    ]);
  });

  it('self-check: the table reader takes only rows of the section with the anchor', () => {
    const row = (line: number, fn: string): string =>
      `| \`src/a.ts:${line}\` | \`b/src/A.java:7\` | \`${fn}\` | \`Math\` |`;
    const markdown = [
      '### Other',
      row(1, 'sin'),
      `### Sites ${TABLE_ANCHOR}`,
      'Text that names `src/a.ts:9`.',
      '| TS site | Java site | Function | Java calls |',
      '| ------- | --------- | -------- | ---------- |',
      row(2, 'cos'),
      '## Next',
      row(3, 'pow'),
    ].join('\n');
    expect(readTable(markdown)).toEqual([{ file: 'src/a.ts', line: 2, javaSite: 'b/src/A.java:7', fn: 'cos' }]);
    expect(() => readTable('# No table')).toThrow(`no heading with ${TABLE_ANCHOR}`);
    expect(readTable(markdown.slice(0, markdown.indexOf('## Next'))).map((site) => site.line)).toEqual([2]);
  });

  it('self-check: the table reader rejects a row of the section that it cannot read', () => {
    const malformed = [
      '| `src/a.ts` | `b/src/A.java:7` | `cos` | `Math` |',
      '| src/a.ts:2 | `b/src/A.java:7` | `cos` | `Math` |',
      '| `src/a.ts:2` | `cos` | `b/src/A.java:7` | `Math` |',
    ];
    for (const row of malformed) {
      expect(() => readTable(`### Sites ${TABLE_ANCHOR}\n${row}`)).toThrow(`cannot read the row ${row}`);
    }
  });

  it('self-check: an inserted line is reported with the cited and the actual line', () => {
    const file = 'src/a.ts';
    const locate = (source: string): LocatedCall[] => scanCalls(source).map((call) => ({ file, ...call }));
    const cite = (source: string): TableRow[] =>
      locate(source).map((call, i) => ({ ...call, javaSite: `b/src/A.java:${i + 7}` }));
    const source = 'a = Math.sin(x);\nb = Math.sin(y) + Math.cos(y);';
    expect(compareLines(cite(source), locate(source))).toEqual([]);
    expect(compareLines(cite(source), locate(`\n${source}`))).toEqual([
      'src/a.ts Math.sin: cited 1 (b/src/A.java:7), 2 (b/src/A.java:8); actual 2, 3',
      'src/a.ts Math.cos: cited 2 (b/src/A.java:9); actual 3',
    ]);
    expect(compareLines(cite(source), locate('a = Math.sin(x);\nb = Math.sin(y);'))).toEqual([
      'src/a.ts Math.cos: cited 2 (b/src/A.java:9); actual none',
    ]);
    expect(compareLines([], locate('a = Math.sin(x);'))).toEqual(['src/a.ts Math.sin: cited none; actual 1']);
  });

  it('has one row in the conformance table per listed call site, with its Java site, by file and line', () => {
    const rows = readTable(readFileSync(join(REPO_ROOT, CONFORMANCE), 'utf8'));
    const siteKeys = (sites: readonly CallSite[]): string[] =>
      sites.map((site) => `${keyOf(site.file, site.fn)} ${site.javaSite}`).sort();
    expect(
      siteKeys(rows),
      `the rows of ${CONFORMANCE} (${TABLE_ANCHOR}) and the entries of test/architecture/math-call-sites.json name ` +
        'different call sites. Add, remove or correct a call site in both.',
    ).toEqual(siteKeys(readList()));
    const inOrder = [...rows].sort((a, b) => compareStrings(a.file, b.file) || a.line - b.line);
    expect(rows, `the rows of ${CONFORMANCE} (${TABLE_ANCHOR}) are ordered by file, then line`).toEqual(inOrder);
  });

  it('cites the line of every call in the TS column of the conformance table', () => {
    const rows = readTable(readFileSync(join(REPO_ROOT, CONFORMANCE), 'utf8'));
    expect(
      compareLines(rows, scanTreeCalls()),
      `${CONFORMANCE} (#math-call-sites) cites lines that do not hold the call. Correct the TS site cells: the rows of ` +
        'one file and function are in call order, so the k-th row takes the k-th actual line. If calls were reordered, ' +
        'find each one by the Java site of its row, read at the pin: ' +
        'git -C "${ELK_SOURCE_DIR:-../elk}" show "$(cat packages/elk-engine/tools/oracle/ELK_COMMIT):plugins/<Java file>", ' +
        'from the repository root.',
    ).toEqual([]);
  });

  it('gives every entry a repo-relative file, a Math function and a Java site, sorted by file, fn, javaSite', () => {
    const list = readList();
    for (const e of list) {
      expect(e.file).toMatch(/^src\/.+\.ts$/);
      expect(e.fn).toMatch(/^[a-z0-9]+$/);
      expect(e.javaSite).toMatch(/^org\.eclipse\.elk\.[\w.]+\/src\/.+\.java:\d+$/);
    }
    const sorted = [...list].sort(
      (a, b) => compareStrings(a.file, b.file) || compareStrings(a.fn, b.fn) || compareStrings(a.javaSite, b.javaSite),
    );
    expect(list).toEqual(sorted);
  });
});
