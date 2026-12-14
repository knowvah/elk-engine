// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (issue #207, from #201): no comment and no document cites a line of a Java file under `tools/`.
 *
 * The recorders and the oracle harness are this repository's own files. An edit to one moves its lines, and a citation
 * `<File>.java:<n>` then names other code without any gate noticing. A name (method, constant or section) survives the
 * edit and a move between files. `docs/translation-rules.md`, section "Conventions", states the rule. ELK's own Java is
 * pinned and is cited by line; no Java file under `tools/` shares its name with an ELK file, so the file name decides.
 *
 * Code review: nothing checks that no tools file shares its name with an ELK file; a shared name would reject a correct
 * line citation of the ELK file. Revisit if a file under `tools/` takes an ELK name: rename the tools file.
 *
 * Scanned: every file under `docs/`, `src/`, `test/` and `tools/`, except `test/golden/refs/` (recorded data), dot
 * directories, `node_modules`, `dist` and `coverage`. The test cannot see a renamed method: it checks the form, not the
 * name. Nor does it see a line given in another form: `X.java line 12`, `X.java (12)`, `X.java:L12`, or a name and its
 * `:12` with text or a line break between them.
 */

import { describe, expect, it } from 'vitest';
import { mkdirSync, mkdtempSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { basename, dirname, extname, join, relative } from 'node:path';
import { PACKAGE_ROOT, REPO_ROOT } from '../../tools/repo-root.js';

const JAVA_EXTENSION = '.java';
const TOOLS_DIR = join(PACKAGE_ROOT, 'tools');
const SCAN_DIRS: readonly string[] = [
  join(REPO_ROOT, 'docs'),
  join(PACKAGE_ROOT, 'src'),
  join(PACKAGE_ROOT, 'test'),
  TOOLS_DIR,
];
const GOLDEN_DIR = join(PACKAGE_ROOT, 'test', 'golden');
const REFS_DIR = join(GOLDEN_DIR, 'refs');
const SKIP_DIR_NAMES: ReadonlySet<string> = new Set(['node_modules', 'dist', 'coverage']);

/**
 * A Java file name (group 1) with a line or a line range: `X.java:12`, `X.java:12-14`, `X.java#L12`, also with a
 * closing backtick between the two. The generic form is matched first and the name looked up after: an alternation of
 * all the names is about a hundred times slower.
 *
 * Code review: the leading `[\w$]+` is quadratic on a long run of word characters (100,000 take 6.5 s). Revisit if a
 * minified or base64 file joins the scanned directories.
 */
const LINE_CITATION = /([\w$]+\.java)`?(?::\d+(?:-\d+)?|#L\d+(?:-L?\d+)?)/g;

const CONVENTION =
  'a citation into tools/**/*.java names the method, constant or section, not the line ' +
  '(docs/translation-rules.md, "Conventions"); lines move with the next edit of the file';

/** `<path>:<line>  <citation>` for every citation in `source` of a line of a file named in `names`. */
function lineCitations(path: string, source: string, names: ReadonlySet<string>): string[] {
  return source
    .split('\n')
    .flatMap((text, index) =>
      [...text.matchAll(LINE_CITATION)]
        .filter((match) => names.has(match[1] ?? ''))
        .map((match) => `${path}:${String(index + 1)}  ${match[0]}`),
    );
}

/** Every file under `dir` (absolute) that `keep` accepts, without the refs and the skipped directories. */
function collect(dir: string, keep: (file: string) => boolean): string[] {
  return readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    const child = join(dir, entry.name);
    if (entry.isDirectory()) {
      const skipped = entry.name.startsWith('.') || SKIP_DIR_NAMES.has(entry.name) || child === REFS_DIR;
      return skipped ? [] : collect(child, keep);
    }
    return keep(child) ? [child] : [];
  });
}

const toolJavaNames = (): ReadonlySet<string> =>
  new Set(collect(TOOLS_DIR, (file) => extname(file) === JAVA_EXTENSION).map((file) => basename(file)));

/** The line citations in all files under `dir`, with paths relative to `root`. */
function scanTree(root: string, dir: string, names: ReadonlySet<string>): string[] {
  return collect(dir, () => true).flatMap((file) =>
    lineCitations(relative(root, file).split('\\').join('/'), readFileSync(file, 'utf8'), names),
  );
}

describe('fitness: the Java under tools/ is cited by name, not by line (issue #207)', () => {
  // Code review: this file is scanned too, so its fixtures use names no tools file has. Revisit if `tools/` gets a
  // `Recorder.java` or a `Recorder$Inner.java`.
  const names: ReadonlySet<string> = new Set(['Recorder.java', 'Recorder$Inner.java']);

  it('self-check: finds a line, a range, an anchor, a path prefix, a closing backtick and two hits on one line', () => {
    const source = [
      '// as Recorder.java:12 does',
      '(`tools/vectors/Recorder.java:12-14`)',
      '[export](../tools/Recorder.java#L12)',
      '`Recorder.java`:12',
      'Recorder.java:1, then Recorder.java:22',
    ].join('\n');
    expect(lineCitations('a.md', source, names)).toEqual([
      'a.md:1  Recorder.java:12',
      'a.md:2  Recorder.java:12-14',
      'a.md:3  Recorder.java#L12',
      'a.md:4  Recorder.java`:12',
      'a.md:5  Recorder.java:1',
      'a.md:5  Recorder.java:22',
    ]);
  });

  it('self-check: finds an anchor range with and without the second L, and a name with a dollar sign', () => {
    const source = ['Recorder.java#L12-L14', 'Recorder.java#L12-14', 'Recorder$Inner.java:3'].join('\n');
    expect(lineCitations('a.md', source, names)).toEqual([
      'a.md:1  Recorder.java#L12-L14',
      'a.md:2  Recorder.java#L12-14',
      'a.md:3  Recorder$Inner.java:3',
    ]);
  });

  it('self-check: accepts a name without a line, an ELK file and a longer file name', () => {
    const source = [
      '`Recorder.export` (tools/vectors/Recorder.java): the export',
      'TreeLayoutProvider.java:49-88',
      'OtherRecorder.java:12',
    ].join('\n');
    expect(lineCitations('a.md', source, names)).toEqual([]);
  });

  it('self-check: does not see the other line forms the header names', () => {
    const source = [
      'Recorder.java line 12',
      'Recorder.java (12)',
      'Recorder.java:L12',
      '`Recorder.java`, `:12`',
      'Recorder.java',
      ':12',
    ].join('\n');
    expect(lineCitations('a.md', source, names)).toEqual([]);
  });

  it('self-check: reports paths relative to the root and skips dot, node_modules, dist and coverage directories', () => {
    const root = mkdtempSync(join(tmpdir(), 'tool-java-citations-'));
    try {
      for (const dir of ['docs/guide', 'docs/.hidden', 'docs/node_modules', 'docs/dist', 'docs/coverage']) {
        mkdirSync(join(root, dir), { recursive: true });
        writeFileSync(join(root, dir, 'a.md'), 'text\nRecorder.java:12\n');
      }
      expect(scanTree(root, join(root, 'docs'), names)).toEqual(['docs/guide/a.md:2  Recorder.java:12']);
    } finally {
      rmSync(root, { recursive: true });
    }
  });

  it('self-check: skips the recorded refs and keeps the files beside them', () => {
    const files = collect(GOLDEN_DIR, () => true);
    expect(files).toContain(join(GOLDEN_DIR, 'compare-json.ts'));
    expect(files.filter((file) => file.startsWith(REFS_DIR))).toEqual([]);
  });

  it('reaches files below the top level of every scanned directory', () => {
    const shallow = SCAN_DIRS.filter((dir) => collect(dir, (file) => dirname(file) !== dir).length === 0);
    expect(shallow, 'the scan reads no nested file of these directories, so it would pass unseen').toEqual([]);
  });

  it('finds no line citation into tools/**/*.java under docs/, src/, test/ and tools/', () => {
    const toolNames = toolJavaNames();
    expect(
      [...toolNames],
      'the set of tools/ Java names must hold the oracle harness; if ElkOracle.java was renamed, name its successor here',
    ).toContain('ElkOracle.java');
    expect(
      SCAN_DIRS.flatMap((dir) => scanTree(REPO_ROOT, dir, toolNames)),
      CONVENTION,
    ).toEqual([]);
  });
});
