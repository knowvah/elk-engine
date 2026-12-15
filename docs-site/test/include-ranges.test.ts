// SPDX-License-Identifier: EPL-2.0
// Include ranges of the wrapper pages (issue #223, ruled in #241). A page such as
// `guide/architecture.md` splices line ranges of an English source into itself:
// `<!--@include: path{a,b}-->`, 1-based and inclusive, `{a,}` to the end, `{,b}`
// from line 1 (VitePress `processIncludes`). The text is spliced before markdown
// runs, so a range that starts on a closing fence or inside a block, or ends on an
// opening fence or inside a block, leaves a stray fence that turns the rest of the
// page into a code block, and the build stays green. The rule is conservative
// (decision D4 of plans/repo-line-citations): it also rejects a start on an
// opening fence and an end on a closing fence, which take the block whole. When
// both ends lie outside every fence, each fence in the slice is whole. A missing
// target is left unexpanded with no error, so every include target must exist and
// be a file too. A range past the end of the file fails here, where VitePress
// would cut it short.
//
// Not checked: whether a range still covers the text the page means to show (a
// range shifted by whole paragraphs passes); the includes inside an included file
// (VitePress expands them too); a directive split over two lines. The built page is
// checked by hand: `npm run docs:build`, then `docs-site/.vitepress/dist/guide/
// architecture.html` has the `key-flows` `<h2>` and every diagram image of the
// English page. A failing include: move the named range end onto a prose line of
// the included file (docs/translation-rules.md, "Conventions").
import { describe, expect, it } from 'vitest';
import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  rmSync,
  statSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, relative, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { fencedLines, SITE_DIR } from './helpers/docs.js';

const REPO = fileURLToPath(new URL('../../', import.meta.url));
// Code review: includesOf does not follow VitePress's include grammar (no `#region` suffix, `@` only as `@/`), so a
// region include would be reported as a missing file. Revisit if a page adds an `@include` with a `#region` suffix
// or a bare `@` path.
const INCLUDE = /<!--\s*@include:\s*(.*?)\s*-->/g;
const RANGE = /\{(\d*),(\d*)\}$/;
const SITE_ALIAS = '@/';
const SKIP_DIRS: ReadonlySet<string> = new Set(['node_modules']);
/** The site's own tests, skipped at the top level only. */
const TEST_DIR = 'test';

/** One include directive of a page. */
interface Include {
  /** `<page>:<line>` with the page relative to the site directory. */
  readonly where: string;
  readonly directive: string;
  /** Absolute path of the included file. */
  readonly target: string;
  /** The raw `{a,b}` bounds, or undefined for a whole-file include. */
  readonly range?: { readonly start: string; readonly end: string };
}

/** Whether `listPages` skips the directory `name` found in `rel` (relative to the site). */
const skipsDir = (rel: string, name: string): boolean =>
  name.startsWith('.') || SKIP_DIRS.has(name) || (rel === '' && name === TEST_DIR);

/** The `.md` pages under `site` (absolute), relative to it, without dot directories, `node_modules`, `site/test/`. */
function listPages(site: string, rel = ''): string[] {
  return readdirSync(join(site, rel), { withFileTypes: true }).flatMap((entry) => {
    const path = rel ? `${rel}/${entry.name}` : entry.name;
    if (entry.isDirectory()) {
      return skipsDir(rel, entry.name) ? [] : listPages(site, path);
    }
    return entry.name.endsWith('.md') ? [path] : [];
  });
}

/** Every include directive of `page` (relative to `site`), its path resolved against the page or the site. */
function includesOf(site: string, page: string): Include[] {
  return readFileSync(join(site, page), 'utf8')
    .split('\n')
    .flatMap((text, index) =>
      [...text.matchAll(INCLUDE)].map((match): Include => {
        const spec = match[1] ?? '';
        const range = RANGE.exec(spec);
        const path = range ? spec.slice(0, range.index) : spec;
        const target = path.startsWith(SITE_ALIAS)
          ? join(site, path.slice(SITE_ALIAS.length))
          : resolve(dirname(join(site, page)), path);
        const where = `${page}:${String(index + 1)}`;
        return range
          ? { where, directive: match[0], target, range: { start: range[1] ?? '', end: range[2] ?? '' } }
          : { where, directive: match[0], target };
      }),
    );
}

/** Why the include is wrong, or undefined when it is right. */
function problemOf(include: Include): string | undefined {
  if (!existsSync(include.target)) return 'the included file does not exist';
  if (!statSync(include.target).isFile()) return 'the included path is not a file';
  if (include.range === undefined) return undefined;
  const fenced = fencedLines(readFileSync(include.target, 'utf8'));
  const start = include.range.start === '' ? 1 : Number(include.range.start);
  const end = include.range.end === '' ? fenced.length : Number(include.range.end);
  if (start < 1 || end > fenced.length || start > end) {
    return `the range is not within lines 1-${String(fenced.length)}`;
  }
  if (fenced[start - 1]) return `line ${String(start)} (the start) is a fence line or inside a fenced block`;
  if (fenced[end - 1]) return `line ${String(end)} (the end) is a fence line or inside a fenced block`;
  return undefined;
}

/** `<page>:<line> <directive>: <reason>` for every wrong include under `site`. */
function rangeProblems(site: string): string[] {
  return listPages(site)
    .flatMap((page) => includesOf(site, page))
    .flatMap((include) => {
      const problem = problemOf(include);
      return problem === undefined ? [] : [`${include.where} ${include.directive}: ${problem}`];
    });
}

describe('fencedLines', () => {
  it('marks the delimiters and the body of backtick and tilde fences', () => {
    const text = ['a', '```ts', 'x', '```', 'b', '~~~', 'y', '~~~', 'c'].join('\n');
    expect(fencedLines(text)).toEqual([false, true, true, true, false, true, true, true, false]);
  });

  it('keeps a four-backtick fence open across a three-backtick line', () => {
    const text = ['````md', '```', 'x', '```', '````', 'after'].join('\n');
    expect(fencedLines(text)).toEqual([true, true, true, true, true, false]);
  });

  it('runs an unclosed fence to the end', () => {
    expect(fencedLines(['a', '```', 'x', 'y'].join('\n'))).toEqual([false, true, true, true]);
  });

  it('opens a fence indented by up to 3 spaces and closes it with an indented closer', () => {
    expect(fencedLines(['a', '  ```', 'x', '   ```', 'b'].join('\n'))).toEqual([false, true, true, true, false]);
  });

  it('closes a backtick fence neither by a tilde line nor by a line with an info string', () => {
    const text = ['```', '~~~', '```ts', 'x', '```', 'after'].join('\n');
    expect(fencedLines(text)).toEqual([true, true, true, true, true, false]);
  });
});

describe('include ranges of the docs-site pages (issue #223)', () => {
  const withSite = (files: Record<string, string>, check: (site: string) => void): void => {
    const root = mkdtempSync(join(tmpdir(), 'include-ranges-'));
    try {
      for (const [path, text] of Object.entries(files)) {
        mkdirSync(dirname(join(root, path)), { recursive: true });
        writeFileSync(join(root, path), text);
      }
      check(join(root, 'site'));
    } finally {
      rmSync(root, { recursive: true });
    }
  };
  // Lines 1-9: two prose lines, a fenced block at 3-5, two prose lines, a fenced block at 8-9 left open.
  const source = ['one', '', '```plantuml', 'x', '```', '', 'two', '```', 'y'].join('\n');

  it('self-check: a range that starts on a closing fence or ends inside a block fails', () => {
    const page = [
      '<!--@include: ../../docs/src.md{5,7}-->',
      '<!--@include: ../../docs/src.md{1,4}-->',
      '<!--@include: ../../docs/src.md{6,}-->',
      '<!--@include: ../../docs/src.md{,3}-->',
    ].join('\n');
    withSite({ 'docs/src.md': source, 'site/guide/page.md': page }, (site) => {
      expect(rangeProblems(site).map((problem) => problem.replace(/ <!--.*-->/, ''))).toEqual([
        'guide/page.md:1: line 5 (the start) is a fence line or inside a fenced block',
        'guide/page.md:2: line 4 (the end) is a fence line or inside a fenced block',
        'guide/page.md:3: line 9 (the end) is a fence line or inside a fenced block',
        'guide/page.md:4: line 3 (the end) is a fence line or inside a fenced block',
      ]);
    });
  });

  it('self-check: a range around whole blocks, a whole-file include and the site alias pass', () => {
    const page = [
      '<!--@include: ../../docs/src.md{1,7}-->',
      '<!--@include: ../../docs/src.md{6,7}-->',
      '<!--@include: ../../docs/src.md-->',
      '<!--@include: @/part.md{1,1}-->',
    ].join('\n');
    withSite({ 'docs/src.md': source, 'site/part.md': 'part', 'site/guide/page.md': page }, (site) => {
      expect(rangeProblems(site)).toEqual([]);
    });
  });

  it('self-check: a missing file or a range past the end fails; test/ and dot directories are not read', () => {
    const page = ['<!--@include: ../docs/gone.md{1,2}-->', '<!--@include: ../docs/src.md{7,12}-->'].join('\n');
    const stray = '<!--@include: ../docs/gone.md-->';
    withSite(
      { 'docs/src.md': source, 'site/a.md': page, 'site/test/b.md': stray, 'site/.vitepress/c.md': stray },
      (site) => {
        expect(rangeProblems(site)).toEqual([
          'a.md:1 <!--@include: ../docs/gone.md{1,2}-->: the included file does not exist',
          'a.md:2 <!--@include: ../docs/src.md{7,12}-->: the range is not within lines 1-9',
        ]);
      },
    );
  });

  it('self-check: a range before line 1, a reversed range and an open start past the end fail', () => {
    const page = [
      '<!--@include: ../docs/src.md{0,3}-->',
      '<!--@include: ../docs/src.md{5,3}-->',
      '<!--@include: ../docs/src.md{,99}-->',
    ].join('\n');
    withSite({ 'docs/src.md': source, 'site/a.md': page }, (site) => {
      expect(rangeProblems(site)).toEqual([
        'a.md:1 <!--@include: ../docs/src.md{0,3}-->: the range is not within lines 1-9',
        'a.md:2 <!--@include: ../docs/src.md{5,3}-->: the range is not within lines 1-9',
        'a.md:3 <!--@include: ../docs/src.md{,99}-->: the range is not within lines 1-9',
      ]);
    });
  });

  it('self-check: a missing site-alias target and a directory target fail', () => {
    const page = ['<!--@include: @/missing.md{1,1}-->', '<!--@include: ../docs{1,1}-->'].join('\n');
    withSite({ 'docs/src.md': source, 'site/a.md': page }, (site) => {
      expect(rangeProblems(site)).toEqual([
        'a.md:1 <!--@include: @/missing.md{1,1}-->: the included file does not exist',
        'a.md:2 <!--@include: ../docs{1,1}-->: the included path is not a file',
      ]);
    });
  });

  it('self-check: a test/ directory below the top level is read', () => {
    withSite({ 'site/guide/test/b.md': '<!--@include: ../../../docs/gone.md-->' }, (site) => {
      expect(rangeProblems(site)).toEqual([
        'guide/test/b.md:1 <!--@include: ../../../docs/gone.md-->: the included file does not exist',
      ]);
    });
  });

  it('inventory: the architecture page splices six ranges (R1: a list, change it with the evidence)', () => {
    const site = join(REPO, SITE_DIR);
    const ranged = includesOf(site, 'guide/architecture.md').filter((include) => include.range !== undefined);
    expect(
      ranged.map((include) => `${include.where} -> ${relative(REPO, include.target)}`),
      'the ranged includes of guide/architecture.md changed; update this list with the evidence (ruling R1)',
    ).toEqual([
      'guide/architecture.md:7 -> docs/architecture/overview.md',
      'guide/architecture.md:11 -> docs/architecture/overview.md',
      'guide/architecture.md:15 -> docs/architecture/overview.md',
      'guide/architecture.md:17 -> docs/architecture/component-map.md',
      'guide/architecture.md:21 -> docs/architecture/component-map.md',
      'guide/architecture.md:25 -> docs/architecture/component-map.md',
    ]);
  });

  it('no include of a docs-site page names a missing file or cuts a fenced block', () => {
    expect(
      rangeProblems(join(REPO, SITE_DIR)),
      'move each named range end onto a prose line of the included file (docs/translation-rules.md, "Conventions")',
    ).toEqual([]);
  });
});
