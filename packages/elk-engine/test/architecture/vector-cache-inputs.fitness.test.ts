// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (issue #183, plans/vector-cache-key D2, D3): a whole-program recorder that `vc_run` of
 * `tools/vectors/vector-cache.sh` runs is keyed on its own sources (the salt) and on the data paths it declares in
 * its entry source, on lines `// vector-cache inputs: <path>…` (or `none`). A path it reads and does not declare
 * would leave a warm entry warm after that file changed, so every declaration is held to the program's own literals.
 *
 * 1. The whole programs (the `PROGRAM="$VECTORS_DIR/<Name>.java"` lines of every `tools/vectors/*.sh` that calls
 *    `vc_run`, plus the `-name '<glob>'` patterns of the looping scripts, minus `VC_ROW_PROGRAMS`) are exactly the
 *    entry files that carry a marker. The count is an inventory (ruling R1).
 * 2. Every marker is one `vc_declared_inputs` accepts (not empty, `none` alone), and every declared path exists, is
 *    relative and normalized, is not `.`, and has no `..` segment.
 * 3. In each program's sources (the entry plus `tools/vectors/<Name>/**\/*.java`), every string literal naming an entry
 *    directly under `tools/vectors/` (not a `.java` or `.sh` file, not the program's own helper directory), every
 *    literal starting `test/` or `../../test/`, and every `repo:<path>` table token is equal to or under a declared
 *    path. A prefix literal such as `"test/golden/inputs/"` therefore needs `test/golden/inputs`: coarse, never narrow.
 */

import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs';
import path from 'node:path';
import { describe, expect, it } from 'vitest';
import { repoRoot } from '../corpus/corpus.js';

const VECTORS_DIR = 'tools/vectors';
const CACHE_LAYER = `${VECTORS_DIR}/vector-cache.sh`;
const MARKER = '// vector-cache inputs:';
const NONE = 'none';
const CACHE_RUN = /\bvc_run\b/;
const PROGRAM_LINE = /^PROGRAM="\$VECTORS_DIR\/([A-Za-z0-9]+\.java)"$/gm;
const FIND_GLOB = /-name '([A-Za-z0-9*]+Vectors\.java)'/g;
const ROW_PROGRAMS = /^VC_ROW_PROGRAMS="([^"]*)"$/m;
/** A Java string literal, escapes included; text blocks hold `repo:` tokens, which REPO_TOKEN finds. */
const STRING_LITERAL = /"((?:[^"\\\n]|\\.)*)"/g;
const REPO_TOKEN = /\brepo:([\w.-][^\s"|,;<>)]*)/g;
const TEST_PREFIX = /^(?:\.\.\/\.\.\/)?(test\/.*)$/;
const UNREAD_SUFFIX = /\.(?:java|sh)$/;
/** Whole programs that carry a marker, at the mission (R1 inventory: change it with the evidence, journaled). */
const EXPECTED_WHOLE_PROGRAMS = 43;

/** The paths a program's sources read, as `[path, how it was named]`: the evidence a declaration must cover. */
export function readPaths(
  sources: readonly string[],
  vectorsEntries: ReadonlySet<string>,
  ownHelperDir: string,
): [string, string][] {
  const found: [string, string][] = [];
  for (const text of sources) {
    for (const [, literal = ''] of text.matchAll(STRING_LITERAL)) {
      const named = literalPath(literal, vectorsEntries, ownHelperDir);
      if (named !== undefined) found.push([named, `"${literal}"`]);
    }
    for (const [token, rel = ''] of text.matchAll(REPO_TOKEN)) found.push([trimSlash(rel), token]);
  }
  return found;
}

function trimSlash(p: string): string {
  return p.replace(/\/+$/, '');
}

/** The package path a literal names, if it names one under `test/` or an entry of `tools/vectors/`. */
// Code review: the literal detector only sees whole string literals naming a tools/vectors/ entry or starting
// test/ or ../../test/; paths built from Path.of segments, concatenation, ./, or other package directories escape
// it. Revisit if a recorder builds a read path from parts or reads outside test/ and tools/vectors/.
function literalPath(literal: string, vectorsEntries: ReadonlySet<string>, ownHelperDir: string): string | undefined {
  const test = TEST_PREFIX.exec(literal);
  if (test?.[1] !== undefined) return trimSlash(test[1]);
  const rel = trimSlash(literal.startsWith(`${VECTORS_DIR}/`) ? literal.slice(VECTORS_DIR.length + 1) : literal);
  const first = rel.split('/')[0] ?? '';
  if (!vectorsEntries.has(first) || first === ownHelperDir || UNREAD_SUFFIX.test(first)) return undefined;
  return `${VECTORS_DIR}/${rel}`;
}

/** Whether `p` is equal to or under one of `declared`. */
function covered(p: string, declared: readonly string[]): boolean {
  return declared.some((d) => p === d || p.startsWith(`${d}/`));
}

/** One `<program>: <how it was named> is outside its declared inputs` line per read path no declaration covers. */
export function inputGaps(program: string, reads: readonly [string, string][], declared: readonly string[]): string[] {
  const gaps = reads.filter(([p]) => !covered(p, declared)).map(([, how]) => how);
  return [...new Set(gaps)].map((how) => `${program}: ${how} is outside its declared inputs`);
}

/** The paths of a source's marker lines (column 0), `none` as no path; `undefined` when it has no marker. */
export function declaredInputs(entryText: string): string[] | undefined {
  const lines = entryText.split('\n').filter((line) => line.startsWith(MARKER));
  if (lines.length === 0) return undefined;
  const words = lines.flatMap((line) =>
    line
      .slice(MARKER.length)
      .trim()
      .split(/\s+/)
      .filter((w) => w !== ''),
  );
  return words.filter((w) => w !== NONE);
}

/** Why a source's marker lines are refused by `vc_declared_inputs` as a whole, or `undefined` when they are not. */
function markerProblem(entryText: string): string | undefined {
  const words = entryText
    .split('\n')
    .filter((line) => line.startsWith(MARKER))
    .flatMap((line) =>
      line
        .slice(MARKER.length)
        .trim()
        .split(/\s+/)
        .filter((w) => w !== ''),
    );
  if (words.length === 0) return 'empty marker line';
  return words.includes(NONE) && words.length > 1 ? '"none" beside other inputs' : undefined;
}

/** Why a declared path is unusable (`vc_declared_inputs`' reasons, in its order), or `undefined` when usable. */
function pathProblem(root: string, p: string): string | undefined {
  if (path.posix.isAbsolute(p)) return 'is absolute';
  if (p.split('/').includes('..')) return 'has a .. segment';
  if (p.endsWith('/')) return 'ends in a slash';
  if (p === '.') return 'names the whole package';
  const normal = path.posix.normalize(p);
  if (normal !== p) return `is not normalized (write ${normal})`;
  return existsSync(path.join(root, p)) ? undefined : 'does not exist';
}

function globMatcher(glob: string): RegExp {
  return new RegExp(`^${glob.replaceAll('.', '\\.').replaceAll('*', '.*')}$`);
}

const root = repoRoot();
const read = (rel: string): string => readFileSync(path.join(root, rel), 'utf8');
const vectorsEntries: ReadonlySet<string> = new Set(readdirSync(path.join(root, VECTORS_DIR)));
const javaFiles = [...vectorsEntries].filter((e) => e.endsWith('.java')).sort();

/**
 * The whole programs `vc_run` runs, as entry file names, from the cache layer's text, the other scripts' texts and
 * the `.java` files of `tools/vectors/`.
 */
function wholeProgramsOf(cacheLayer: string, scripts: readonly string[], java: readonly string[]): string[] {
  const rows = new Set((ROW_PROGRAMS.exec(cacheLayer)?.[1] ?? '').split(' ').map((n) => `${n}.java`));
  const named = new Set<string>();
  for (const text of scripts.filter((t) => CACHE_RUN.test(t))) {
    for (const [, file = ''] of text.matchAll(PROGRAM_LINE)) named.add(file);
    for (const [, glob = ''] of text.matchAll(FIND_GLOB))
      for (const file of java.filter((f) => globMatcher(glob).test(f))) named.add(file);
  }
  return [...named].filter((f) => !rows.has(f)).sort();
}

/** The whole programs `vc_run` runs in this package. */
function wholePrograms(): string[] {
  const scripts = [...vectorsEntries]
    .filter((e) => e.endsWith('.sh'))
    .map((e) => `${VECTORS_DIR}/${e}`)
    .filter((script) => script !== CACHE_LAYER)
    .map(read);
  return wholeProgramsOf(read(CACHE_LAYER), scripts, javaFiles);
}

/** The entry plus every helper source under `tools/vectors/<Name>/`, as texts. */
function sourcesOf(file: string): string[] {
  const helperDir = path.join(root, VECTORS_DIR, file.replace(/\.java$/, ''));
  const walk = (dir: string): string[] =>
    readdirSync(dir).flatMap((e) => {
      const full = path.join(dir, e);
      if (statSync(full).isDirectory()) return walk(full);
      return e.endsWith('.java') ? [full] : [];
    });
  const helpers = existsSync(helperDir) ? walk(helperDir) : [];
  return [path.join(root, VECTORS_DIR, file), ...helpers].map((f) => readFileSync(f, 'utf8'));
}

const programs = wholePrograms();
const marked = javaFiles.filter((f) => declaredInputs(read(`${VECTORS_DIR}/${f}`)) !== undefined);

describe('vector-cache inputs: every whole-program recorder declares the data it reads (D2)', () => {
  it(`finds ${EXPECTED_WHOLE_PROGRAMS} whole programs, and exactly those carry a marker`, () => {
    expect(programs).toHaveLength(EXPECTED_WHOLE_PROGRAMS);
    expect(marked).toEqual(programs);
  });

  it('carries markers vc_declared_inputs accepts: not empty, none alone', () => {
    const problems = programs.flatMap((file) => {
      const why = markerProblem(read(`${VECTORS_DIR}/${file}`));
      return why === undefined ? [] : [`${file}: ${why}`];
    });
    expect(problems).toEqual([]);
  });

  it('declares only relative, normalized paths that exist', () => {
    const problems = programs.flatMap((file) =>
      (declaredInputs(read(`${VECTORS_DIR}/${file}`)) ?? []).flatMap((p) => {
        const why = pathProblem(root, p);
        return why === undefined ? [] : [`${file}: ${p} ${why}`];
      }),
    );
    expect(problems).toEqual([]);
  });

  it('covers every path literal and repo: token of the program sources with a declaration', () => {
    const gaps = programs.flatMap((file) => {
      const name = file.replace(/\.java$/, '');
      const reads = readPaths(sourcesOf(file), vectorsEntries, name);
      return inputGaps(name, reads, declaredInputs(read(`${VECTORS_DIR}/${file}`)) ?? []);
    });
    expect(gaps).toEqual([]);
  });
});

describe('vector-cache inputs: the gap checker on synthetic sources', () => {
  const entries: ReadonlySet<string> = new Set(['x-cases.txt', 'x-scenarios', 'XVectors', 'XVectors.java', 'a.sh']);
  const source = [
    `${MARKER} tools/vectors/x-cases.txt test/golden/inputs/tickets`,
    'class XVectors {',
    '  String a = "x-cases.txt", b = "test/corpus/x.json", c = "x-scenarios/one";',
    '  String d = "../../test/golden/inputs/tickets/t.elkt", e = "XVectors", f = "a.sh", g = "plain words";',
    '  String table = """',
    '    repo:test/golden/inputs/realworld/r.elkt|abc',
    '    repo:test/golden/inputs/tickets/t2.elkt|def',
    '    """;',
    '  String h = "test/golden/inputs/";',
    '}',
  ].join('\n');

  it('names each undeclared literal and repo: token with the program, once', () => {
    const declared = declaredInputs(source) ?? [];
    expect(declared).toEqual(['tools/vectors/x-cases.txt', 'test/golden/inputs/tickets']);
    expect(inputGaps('XVectors', readPaths([source, source], entries, 'XVectors'), declared)).toEqual([
      'XVectors: "test/corpus/x.json" is outside its declared inputs',
      'XVectors: "x-scenarios/one" is outside its declared inputs',
      'XVectors: "test/golden/inputs/" is outside its declared inputs',
      'XVectors: repo:test/golden/inputs/realworld/r.elkt is outside its declared inputs',
    ]);
  });

  it('accepts a source whose declarations cover every read', () => {
    const declared = ['tools/vectors/x-cases.txt', 'tools/vectors/x-scenarios', 'test'];
    expect(inputGaps('XVectors', readPaths([source], entries, 'XVectors'), declared)).toEqual([]);
  });

  it('reads none as no path, and a source without a marker as undeclared', () => {
    expect(declaredInputs(`${MARKER} ${NONE}\nclass A {}`)).toEqual([]);
    expect(declaredInputs(`  ${MARKER} ${NONE}\nclass A {}`)).toBeUndefined();
  });

  it('refuses a declared path that is absolute, unnormalized, outside the package or missing', () => {
    const paths = ['/etc', 'a/../b', './a', 'a//b', 'a/', '..', 'tools/vectors/nope'];
    expect(paths.map((p) => pathProblem(root, p))).toEqual([
      'is absolute',
      'has a .. segment',
      'is not normalized (write a)',
      'is not normalized (write a/b)',
      'ends in a slash',
      'has a .. segment',
      'does not exist',
    ]);
    expect(pathProblem(root, VECTORS_DIR)).toBeUndefined();
  });

  it('refuses the package root itself, as vc_declared_inputs does', () => {
    expect(pathProblem(root, '.')).toBe('names the whole package');
  });

  it('refuses an empty marker and none beside a path, across marker lines, as vc_declared_inputs does', () => {
    expect(markerProblem(`${MARKER}\nclass A {}`)).toBe('empty marker line');
    expect(markerProblem(`${MARKER} ${NONE} tools/vectors/x-cases.txt\nclass A {}`)).toBe('"none" beside other inputs');
    expect(markerProblem(`${MARKER} ${NONE}\n${MARKER} tools/vectors/x-cases.txt\nclass A {}`)).toBe(
      '"none" beside other inputs',
    );
    expect(markerProblem(`${MARKER}\n${MARKER} tools/vectors/x-cases.txt\nclass A {}`)).toBeUndefined();
    expect(markerProblem(`${MARKER} ${NONE}\nclass A {}`)).toBeUndefined();
  });
});

describe('vector-cache inputs: the whole-program finder on synthetic scripts', () => {
  const cacheLayer = 'VC_ROW_PROGRAMS="RowAVectors RowBVectors"\n';
  const java = ['ElkqLexerVectors.java', 'ElkqParseVectors.java', 'OtherVectors.java', 'RowAVectors.java'];

  it('takes PROGRAM= lines and -name globs of vc_run scripts, minus the row programs', () => {
    const scripts = [
      'PROGRAM="$VECTORS_DIR/OneVectors.java"\nvc_run "$0" "$CP" "$PROGRAM" "$OUT"\n',
      'find "$VECTORS_DIR" -name \'Elkq*Vectors.java\'\nvc_run x\n',
      'PROGRAM="$VECTORS_DIR/RowAVectors.java"\nvc_run "$0" "$CP" "$PROGRAM" "$OUT"\n',
    ];
    expect(wholeProgramsOf(cacheLayer, scripts, java)).toEqual([
      'ElkqLexerVectors.java',
      'ElkqParseVectors.java',
      'OneVectors.java',
    ]);
  });

  it('ignores a script that never calls vc_run, and an indented PROGRAM= line', () => {
    const scripts = [
      'PROGRAM="$VECTORS_DIR/OtherVectors.java"\njava "$PROGRAM"\n',
      '  PROGRAM="$VECTORS_DIR/IndentedVectors.java"\nvc_run x\n',
    ];
    expect(wholeProgramsOf(cacheLayer, scripts, java)).toEqual([]);
  });
});
