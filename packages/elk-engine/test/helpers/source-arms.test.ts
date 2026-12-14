// SPDX-License-Identifier: EPL-2.0
// The keying rules of source-arms.ts, on small literal sources: one case per construct of the table in
// plans/line-anchor-checks/decisions.md (D1).
import { describe, expect, it } from 'vitest';
import { armSearchIds, armsOf, missingArms, movedArmHelp, parseArmTable, readArmTable } from './source-arms.js';

const FILE = 'src/sample.ts';
const ROW = 'row';
const TABLE = 'test/helpers/table.json';

/** The arms of a source given line by line, as sorted `<line> <form>:<arm count>` strings. */
const keyed = (...lines: string[]): string[] =>
  [...armsOf(FILE, lines.join('\n'))].map(([key, count]) => `${key}:${count}`).sort();

/** The specs the source does not hold, as messages of a table with the one row `ROW`. */
const missing = (source: string, ...specs: [line: number, arm: string][]): string[] =>
  missingArms({ [ROW]: specs.map(([line, arm]) => ({ file: FILE, line, arm })) }, () => source);

describe('source arms', () => {
  it('gives an if two arms, with or without an else', () => {
    expect(keyed('if (a) b();', 'if (a) b(); else c();')).toEqual(['1 if:2', '2 if:2']);
  });

  it('keys an else-if on the line of its own if', () => {
    expect(keyed('if (a) {', '  b();', '} else if (c) {', '  d();', '}')).toEqual(['1 if:2', '3 if:2']);
  });

  it('gives a conditional expression two arms', () => {
    expect(keyed('const x =', '  a ? b : c;')).toEqual(['2 cond-expr:2']);
  });

  it('flattens nested and parenthesised logical operands into the outermost expression', () => {
    expect(keyed('x = a && (b || c);')).toEqual(['1 binary-expr:3']);
    expect(keyed('x = a ?? b;')).toEqual(['1 binary-expr:2']);
  });

  it('flattens through type-only wrappers, which the measured JavaScript does not have', () => {
    expect(keyed('x = (a || b)! && ((c ?? d) as T);')).toEqual(['1 binary-expr:4']);
  });

  it('treats a logical expression inside a call as a branch of its own', () => {
    expect(keyed('x = a &&', '  f(b || c || d);')).toEqual(['1 binary-expr:2', '2 binary-expr:3']);
  });

  it('keys an expression that continues on the next line on its first line', () => {
    expect(keyed('x = a', '  && b', '  && c;')).toEqual(['1 binary-expr:3']);
  });

  it('keeps the largest arm count when one line starts two branches of a kind', () => {
    expect(keyed('f(a && b, c && d && e);')).toEqual(['1 binary-expr:3']);
  });

  it('keys a method on its key, a function declaration on its name, any other function on its start', () => {
    expect(keyed('class C {', '  private', '  m(): void {}', '}')).toEqual(['3 fn:1']);
    expect(keyed('export function', '  f(): void {}')).toEqual(['2 fn:1']);
    expect(keyed('const g =', '  () => 1;')).toEqual(['2 fn:1']);
    expect(keyed('const o = {', '  get', '  m() {', '    return 1;', '  },', '};')).toEqual(['3 fn:1']);
    expect(keyed('const f =', '  function', '  g() {};')).toEqual(['3 fn:1']);
  });

  it('keys a function expression that is a property value on the property, an arrow function on its own start', () => {
    expect(keyed('const o = {', '  m:', '    function () {},', '};')).toEqual(['2 fn:1']);
    expect(keyed('const o = {', '  m:', '    () => 1,', '};')).toEqual(['3 fn:1']);
  });

  it('keys a branch on its parenthesised first operand, where v8 takes the line before (the known difference)', () => {
    expect(keyed('if (', '  (a || b) &&', '  c', ') d();')).toEqual(['1 if:2', '2 binary-expr:3']);
    expect(keyed('x =', '  (a = b) ? c : d;')).toEqual(['2 cond-expr:2']);
  });

  it('gives a function without a body no arm', () => {
    expect(keyed('declare function f(): void;', 'abstract class C { abstract m(): void; }')).toEqual([]);
    expect(keyed('class C {', '  m(): void;', '  m(a?: number): void {}', '}')).toEqual(['3 fn:1']);
  });

  it('ignores comments and strings that look like branches', () => {
    expect(keyed('// if (a) b();', "const s = 'a && b ? c : d';", '/* x || y */')).toEqual([]);
  });

  it('reports a spec whose line starts no such arm, or fewer arms than it names, with what the line holds', () => {
    const source = 'if (a && b) c();';
    const holds = '(the line holds if:2, binary-expr:2)';
    expect(missing(source, [1, 'if[0]'], [1, 'if[1]'], [1, 'binary-expr[1]'])).toEqual([]);
    expect(missing(source, [1, 'if[2]'], [1, 'binary-expr[2]'], [1, 'cond-expr[0]'], [1, 'fn'], [2, 'if[0]'])).toEqual([
      `${ROW}: ${FILE}:1 if[2] ${holds}`,
      `${ROW}: ${FILE}:1 binary-expr[2] ${holds}`,
      `${ROW}: ${FILE}:1 cond-expr[0] ${holds}`,
      `${ROW}: ${FILE}:1 fn ${holds}`,
      `${ROW}: ${FILE}:2 if[0] (the line holds no arm)`,
    ]);
  });

  it('finds a function that starts on the named line, and no other', () => {
    expect(missing('\nfunction f() {}', [2, 'fn'])).toEqual([]);
    expect(missing('\nfunction f() {}', [1, 'fn'])).toEqual([`${ROW}: ${FILE}:1 fn (the line holds no arm)`]);
  });

  it('follows a branch that an added line moves', () => {
    const moved = '\nif (a) b();';
    expect(missing(moved, [1, 'if[1]'])).toEqual([`${ROW}: ${FILE}:1 if[1] (the line holds no arm)`]);
    expect(missing(moved, [2, 'if[1]'])).toEqual([]);
  });

  it('throws on a source it cannot parse, naming the file and the place, and on an arm form it does not know', () => {
    expect(() => armsOf(FILE, 'if (')).toThrow(`${FILE}: parse error`);
    expect(() => armsOf(FILE, 'a();\nif (')).toThrow(`${FILE}:2:5`);
    expect(() => missing('', [1, 'switch[0]'])).toThrow('unknown arm form switch[0]');
    expect(() => missing('', [1, 'switch[0]'])).toThrow('expected if[k], cond-expr[k], binary-expr[k] or fn');
  });
});

describe('arm tables', () => {
  it('holds each entry to its own file, and names the row and number of one that fails', () => {
    const sources: Record<string, string> = { 'src/a.ts': 'if (a) b();', 'src/b.ts': '\nx = a ? b : c;' };
    const [inA, inB] = [
      { file: 'src/a.ts', line: 1, arm: 'if[0]' },
      { file: 'src/b.ts', line: 2, arm: 'cond-expr[1]' },
    ];
    const read = (file: string): string => sources[file]!;
    expect(missingArms({ one: [inA!, inB!], two: [inB!] }, read)).toEqual([]);
    expect(missingArms({ one: [inA!], two: [inB!, { ...inA!, file: 'src/b.ts', n: 7 }] }, read)).toEqual([
      'two #7: src/b.ts:1 if[0] (the line holds no arm)',
    ]);
  });

  it('reads the files it is given, relative to the package', () => {
    const file = 'test/helpers/source-arms.ts';
    expect(missingArms({ [ROW]: [{ file, line: 1, arm: 'fn' }] })).toEqual([
      `${ROW}: ${file}:1 fn (the line holds no arm)`,
    ]);
  });

  it('says which entry names a file that cannot be read', () => {
    const spec = { file: 'src/gone.ts', line: 1, arm: 'fn' };
    expect(() => missingArms({ [ROW]: [spec] })).toThrow(`${ROW}: cannot read src/gone.ts; correct the entry's file`);
  });

  it('keeps the rows of a table, and rejects one it cannot read, naming the table and the entry', () => {
    const spec = { file: FILE, line: 3, arm: 'if[0]' };
    const parse = (value: unknown) => () => parseArmTable(TABLE, JSON.stringify(value));
    expect(parse({ [ROW]: [spec, { ...spec, n: 2 }] })()).toEqual({ [ROW]: [spec, { ...spec, n: 2 }] });
    expect(() => parseArmTable(TABLE, '{')).toThrow(`${TABLE}: not valid JSON`);
    for (const value of [[spec], null, 'text']) expect(parse(value)).toThrow(`${TABLE}: expected an object of rows`);
    expect(parse({ [ROW]: spec })).toThrow(`${TABLE}: ${ROW} is not a list of entries`);
    const malformed = [
      null,
      { ...spec, file: undefined },
      { ...spec, file: '/src/sample.ts' },
      { ...spec, file: 'src/../../sample.ts' },
      { ...spec, file: 'test/sample.ts' },
      { ...spec, file: 'src/sample.js' },
      { ...spec, line: undefined },
      { ...spec, line: 1.5 },
      { ...spec, line: 0 },
      { ...spec, arm: undefined },
      { ...spec, n: 'x' },
    ];
    for (const entry of malformed)
      expect(parse({ [ROW]: [spec, entry] })).toThrow(`${TABLE}: ${ROW}[1] is not an entry`);
  });

  it('reads a table of the package', () => {
    const table = readArmTable('tools/arm-search/arms.json');
    expect(Object.keys(table)).toEqual(['north-south', 'model-order', 'barycenter']);
    expect(table['north-south']![0]!.n).toBe(1);
  });

  it('tells how to correct a moved entry, with the table and the coverage tool', () => {
    const help = movedArmHelp(TABLE, 'node tool.mjs (exit 0)');
    expect(help).toContain(`git blame -- ${TABLE}`);
    expect(help).toContain('From packages/elk-engine:');
    expect(help).toMatch(/node tool\.mjs \(exit 0\)$/);
  });
});

describe('armSearchIds', () => {
  it('lists the recorded rows of the arm search by kind', () => {
    const portRouter = 'sites/HierarchicalPortOrthogonalEdgeRouter';
    expect(armSearchIds('order')).toEqual([
      'scenarios/ModelOrderPortComparator/noModelOrderPorts',
      'sites/ModelOrderNodeComparator/sourceThenTargetFeedback',
      'sites/ModelOrderNodeComparator/targetFeedbackPair',
      'sites/ModelOrderPortComparator/westLongEdgeSources',
      'sites/ModelOrderPortComparator/edgesWithoutModelOrder',
      'scenarios/ForsterConstraintResolver/equalFloatBarycenter',
    ]);
    expect(armSearchIds('compound')).toEqual([
      `${portRouter}/splitSegment/north`,
      `${portRouter}/splitSegment/south`,
      `${portRouter}/straightEdge/north`,
      `${portRouter}/straightEdge/south`,
    ]);
  });
});
