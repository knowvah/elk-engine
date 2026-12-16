// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (issue #222, ruled in #241): no comment and no document cites a line of this repository's own
 * TypeScript or `.mjs` files.
 *
 * Every edit above a cited line moves it, and a citation `<file>.ts:<n>` then names other code without any gate
 * noticing; 14 of 67 such sites had drifted within weeks. A name (method, constant, test title, arm or section)
 * survives the edit. `docs/translation-rules.md`, section "Conventions", states the rule; the sibling
 * `tool-java-citations.fitness.test.ts` (#207) checks the same rule for the Java under `tools/`.
 *
 * Names: the basenames of every `.ts` and `.mjs` file under the package's `src/`, `test/` and `tools/`, the
 * repository's `docs-site/` (with its `.vitepress/` sources) and `scripts/`, and the top-level files of the repository
 * and the package (`vitest.config.ts`). A citation counts only when its file name is in that set, so made-up fixture
 * names (`a.ts`, `B.ts`) pass with no list. The walk skips dot directories, `node_modules`, `dist` and `coverage`.
 *
 * Scanned: every regular file under `docs/`, `src/`, `test/` and `tools/`, except `test/golden/refs/` (recorded
 * data), dot directories, `node_modules`, `dist` and `coverage`. Not scanned: `docs-site/`, whose generated typedoc
 * pages (`docs-site/reference/`, present after any docs build) carry third-party "Defined in" lines by the hundred;
 * `plans/` and `.agent-notes/` (the archaeology, never rewritten); the repository's top-level Markdown.
 *
 * Exempt, each checked to be still alive:
 * - the Math call-site table of `docs/conformance.md` (heading `{#math-call-sites}` to the next heading of any level,
 *   so a sub-heading inside the table ends the exemption): its rows cite `src/` lines on purpose, and
 *   `math-call-sites.fitness.test.ts` checks every one against the source;
 * - the files of `FIXTURE_FILES`, whose fixtures are stack frames naming real files.
 *
 * Not seen: a bare `:<n>` continuation after a name given earlier, and any other line form (`X.ts line 12`,
 * `X.ts (12)`, `X.ts:L12`). The test checks the form, not the name: it cannot see a renamed method.
 *
 * Code review: a third-party file that shares a basename with a repository file (`index.ts`, `config.ts`) and is cited
 * by line is rejected too; cite it by name. The leading `[\w$.-]+` is quadratic on a long run of word characters, as in
 * the sibling; revisit if a minified file joins the scanned directories.
 */

import { describe, expect, it } from 'vitest';
import { existsSync, mkdirSync, mkdtempSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { basename, dirname, extname, join } from 'node:path';
import { PACKAGE_ROOT, REPO_ROOT } from '../../tools/repo-root.js';
import { collect, lineCitations as repoLineCitations, scanTree as repoScanTree } from '../helpers/repo-text-files.js';

const TS_EXTENSIONS: ReadonlySet<string> = new Set(['.ts', '.mjs']);
const SCAN_DIRS: readonly string[] = [
  join(REPO_ROOT, 'docs'),
  join(PACKAGE_ROOT, 'src'),
  join(PACKAGE_ROOT, 'test'),
  join(PACKAGE_ROOT, 'tools'),
];
const NAME_DIRS: readonly string[] = [
  join(PACKAGE_ROOT, 'src'),
  join(PACKAGE_ROOT, 'test'),
  join(PACKAGE_ROOT, 'tools'),
  join(REPO_ROOT, 'docs-site'),
  join(REPO_ROOT, 'docs-site', '.vitepress'),
  join(REPO_ROOT, 'scripts'),
];
/** Directories whose own top-level files (not their subdirectories) join the name set. */
const NAME_ROOTS: readonly string[] = [REPO_ROOT, PACKAGE_ROOT];

/** The checked table of `docs/conformance.md`: its rows cite `src/` lines, and a fitness test reads each one. */
const MATH_SECTION = { file: 'docs/conformance.md', anchor: '{#math-call-sites}' } as const;
const HEADING = /^#{1,6} /;

/** Files (relative to the repository root) whose fixtures name real files by line, with the reason. */
const FIXTURE_FILES: ReadonlyMap<string, string> = new Map([
  [
    'packages/elk-engine/test/helpers/layered-compound-replay-sites.test.ts',
    'stack-frame fixtures: the parser under test reads real source paths with their line and column',
  ],
]);

/**
 * A TypeScript or `.mjs` file name (group 1) with a line: `X.ts:12`, `X.ts:12-14`, `X.ts:12,14`, `X.mjs#L12`, also
 * with a closing backtick between the two. A path prefix drops at the last `/`. The generic form is matched first and
 * the name looked up after, as in the sibling.
 *
 * Code review: a citation whose file name is preceded by `[\w$.-]` characters (`v1.0-Foo.ts:12`) is read as one
 * longer name, not in the set, and passes. Revisit if a doc cites a repository file with such a prefix.
 */
const LINE_CITATION = /([\w$.-]+\.(?:ts|mjs))`?(?::\d+|#L\d+)/g;

const CONVENTION =
  "a citation into this repository's .ts or .mjs files names the method, constant, test title or section, not the " +
  'line (docs/translation-rules.md, "Conventions"); lines move with the next edit of the file';

/** `<path>:<line>  <citation>` for every citation in `source` of a line of a file named in `names`. */
const lineCitations = (path: string, source: string, names: ReadonlySet<string>): string[] =>
  repoLineCitations(LINE_CITATION, path, source, names);

/** Whether `markdown` has the heading that carries `anchor`. */
const hasSection = (markdown: string, anchor: string): boolean =>
  markdown.split('\n').some((line) => HEADING.test(line) && line.includes(anchor));

/** `markdown` with the lines from the heading carrying `anchor` to the next heading blanked; line numbers stay. */
function blankSection(markdown: string, anchor: string): string {
  const lines = markdown.split('\n');
  const start = lines.findIndex((line) => HEADING.test(line) && line.includes(anchor));
  if (start < 0) return markdown;
  const next = lines.findIndex((line, index) => index > start && HEADING.test(line));
  const end = next < 0 ? lines.length : next;
  return lines.map((line, index) => (index >= start && index < end ? '' : line)).join('\n');
}

const isTsFile = (file: string): boolean => TS_EXTENSIONS.has(extname(file));

/** The top-level regular `.ts` and `.mjs` files of `dir`. */
const topLevelTsFiles = (dir: string): string[] =>
  readdirSync(dir, { withFileTypes: true })
    .filter((entry) => entry.isFile() && isTsFile(entry.name))
    .map((entry) => entry.name);

let repoTsNameSet: ReadonlySet<string> | undefined;

/** The repository's `.ts` and `.mjs` basenames, walked once per run of this file. */
function repoTsNames(): ReadonlySet<string> {
  repoTsNameSet ??= new Set([
    ...NAME_DIRS.flatMap((dir) => collect(dir, isTsFile)).map((file) => basename(file)),
    ...NAME_ROOTS.flatMap(topLevelTsFiles),
  ]);
  return repoTsNameSet;
}

/** The source of `path` as the scan reads it: the Math section blanked in `docs/conformance.md`. */
function scannedText(path: string, source: string): string {
  return path === MATH_SECTION.file ? blankSection(source, MATH_SECTION.anchor) : source;
}

/** The line citations in all files under `dir`, with paths relative to `root`, outside the exemptions. */
function scanTree(root: string, dir: string, names: ReadonlySet<string>): string[] {
  return repoScanTree(root, dir, (path, source) =>
    FIXTURE_FILES.has(path) ? [] : lineCitations(path, scannedText(path, source), names),
  );
}

describe('fitness: the TypeScript of this repository is cited by name, not by line (issue #222)', () => {
  // Code review: this file is scanned too, so its fixtures use names no repository file has. Revisit if the
  // repository gets a `Probe.ts` or a `Probe.mjs`.
  const names: ReadonlySet<string> = new Set(['Probe.ts', 'Probe.mjs', 'Probe.test.ts']);

  it('self-check: finds a line, a range, a comma list, an anchor, a path prefix, a backtick and two hits', () => {
    const source = [
      '// as Probe.ts:12 does',
      '(`src/alg/Probe.ts:12-14`)',
      'Probe.test.ts:95,96,169',
      '[export](../tools/Probe.mjs#L12)',
      '`Probe.ts`:12',
      'Probe.ts:1, then Probe.mjs:22',
    ].join('\n');
    expect(lineCitations('a.md', source, names)).toEqual([
      'a.md:1  Probe.ts:12',
      'a.md:2  Probe.ts:12',
      'a.md:3  Probe.test.ts:95',
      'a.md:4  Probe.mjs#L12',
      'a.md:5  Probe.ts`:12',
      'a.md:6  Probe.ts:1',
      'a.md:6  Probe.mjs:22',
    ]);
  });

  it('self-check: accepts a name without a line, a Java file and a longer file name', () => {
    const source = [
      '`Probe.place` (src/alg/Probe.ts): the placement',
      'Probe.java:3',
      'OtherProbe.ts:12',
      'Probe.tsx:4',
    ].join('\n');
    expect(lineCitations('a.md', source, names)).toEqual([]);
  });

  it('self-check: does not see the other line forms the header names', () => {
    const source = ['Probe.ts line 12', 'Probe.ts (12)', 'Probe.ts:L12', '`Probe.ts`, `:12`', 'Probe.ts', ':12'].join(
      '\n',
    );
    expect(lineCitations('a.md', source, names)).toEqual([]);
  });

  it('self-check: blanks the exempt section to the next heading and keeps the line numbers', () => {
    const markdown = [
      '## Before',
      'Probe.ts:1',
      '### Math call sites {#math-call-sites}',
      '| `src/Probe.ts:9` | row |',
      '## After',
      'Probe.ts:6',
    ].join('\n');
    expect(lineCitations('c.md', blankSection(markdown, MATH_SECTION.anchor), names)).toEqual([
      'c.md:2  Probe.ts:1',
      'c.md:6  Probe.ts:6',
    ]);
    expect(blankSection('Probe.ts:1', MATH_SECTION.anchor)).toBe('Probe.ts:1');
  });

  it('self-check: reports paths relative to the root; skips dot, node_modules, dist and coverage directories', () => {
    const root = mkdtempSync(join(tmpdir(), 'repo-ts-citations-'));
    try {
      for (const dir of ['docs/guide', 'docs/.hidden', 'docs/node_modules', 'docs/dist', 'docs/coverage']) {
        mkdirSync(join(root, dir), { recursive: true });
        writeFileSync(join(root, dir, 'a.md'), 'text\nProbe.ts:12\n');
      }
      expect(scanTree(root, join(root, 'docs'), names)).toEqual(['docs/guide/a.md:2  Probe.ts:12']);
    } finally {
      rmSync(root, { recursive: true });
    }
  });

  it('self-check: the scan skips the exempt fixture files and the Math section, and nothing else', () => {
    const root = mkdtempSync(join(tmpdir(), 'repo-ts-citations-'));
    try {
      const [fixture] = [...FIXTURE_FILES.keys()];
      const files: Record<string, string> = {
        [MATH_SECTION.file]: [
          '## Math call sites {#math-call-sites}',
          '`src/Probe.ts:9`',
          '## After',
          'Probe.ts:4',
        ].join('\n'),
        [fixture ?? '']: 'at f (src/alg/Probe.ts:12:5)\n',
        [`${dirname(fixture ?? '')}/sibling.test.ts`]: 'at f (src/alg/Probe.ts:12:5)\n',
      };
      for (const [path, text] of Object.entries(files)) {
        mkdirSync(dirname(join(root, path)), { recursive: true });
        writeFileSync(join(root, path), text);
      }
      expect(scanTree(root, root, names)).toEqual([
        'docs/conformance.md:4  Probe.ts:4',
        'packages/elk-engine/test/helpers/sibling.test.ts:1  Probe.ts:12',
      ]);
    } finally {
      rmSync(root, { recursive: true });
    }
  });

  it('self-check: the name set reaches src/, test/, tools/, docs-site/, .vitepress/, scripts/ and the roots', () => {
    const repoNames = repoTsNames();
    for (const name of [
      'ElkLayered.ts',
      'compare-json.ts',
      'repo-root.ts',
      'i18n-hash.mjs',
      'i18n.ts',
      'vitest.config.ts',
    ]) {
      expect([...repoNames], `the name set must hold ${name}`).toContain(name);
    }
    expect(
      [...repoNames].filter((name) => names.has(name)),
      'a fixture name is a repository name',
    ).toEqual([]);
  });

  it('self-check: every exemption still covers a citation of a repository file (no dead exemption)', () => {
    const repoNames = repoTsNames();
    const conformance = readFileSync(join(REPO_ROOT, MATH_SECTION.file), 'utf8');
    expect(
      hasSection(conformance, MATH_SECTION.anchor),
      `${MATH_SECTION.file} has no heading with ${MATH_SECTION.anchor}; fix the anchor in MATH_SECTION`,
    ).toBe(true);
    const outside = new Set(lineCitations(MATH_SECTION.file, scannedText(MATH_SECTION.file, conformance), repoNames));
    const inSection = lineCitations(MATH_SECTION.file, conformance, repoNames).filter((hit) => !outside.has(hit));
    expect(
      inSection.length,
      `the ${MATH_SECTION.anchor} section of ${MATH_SECTION.file} cites no line; drop the exemption`,
    ).toBeGreaterThan(0);
    for (const path of FIXTURE_FILES.keys()) {
      const file = join(REPO_ROOT, path);
      expect(existsSync(file), `${path} does not exist; drop it from FIXTURE_FILES or name its new path`).toBe(true);
      const hits = lineCitations(path, readFileSync(file, 'utf8'), repoNames);
      expect(hits.length, `${path} cites no line of a repository file; drop it from FIXTURE_FILES`).toBeGreaterThan(0);
    }
  });

  it('reaches files below the top level of every scanned directory', () => {
    const shallow = SCAN_DIRS.filter((dir) => collect(dir, (file) => dirname(file) !== dir).length === 0);
    expect(shallow, 'the scan reads no nested file of these directories, so it would pass unseen').toEqual([]);
  });

  it("finds no line citation into the repository's TypeScript under docs/, src/, test/ and tools/", () => {
    const repoNames = repoTsNames();
    expect(
      SCAN_DIRS.flatMap((dir) => scanTree(REPO_ROOT, dir, repoNames)),
      CONVENTION,
    ).toEqual([]);
  });
});
