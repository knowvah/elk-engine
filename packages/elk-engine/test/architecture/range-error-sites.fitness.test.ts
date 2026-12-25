// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (issue #193): every `throw new RangeError(` of the library is documented.
 *
 * The port throws `RangeError` where the JVM throws a JDK exception that nothing in scope catches (AD-16b), so a user who
 * meets one needs the trigger and the remedy. The table under `{#port-range-errors}` in `docs/conformance.md` has one row
 * per throwing member, and the member's doc comment has an `@throws RangeError` line.
 *
 * Scanning rules: non-test `src/**\/*.ts`, comment lines skipped. The member is found by Prettier's indentation: the
 * blocks around the throw open on lines of decreasing indent, down to a function or a class at column 0. Not covered: the
 * callers that reach a throw (that needs a call graph), the `RangeError`s V8 raises itself, and what the prose says:
 * the test asks only that some text follows the tag, not that the text or the table's other cells are true.
 */

import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { describe, expect, it } from 'vitest';
import { PACKAGE_ROOT, REPO_ROOT } from '../../tools/repo-root.js';
import { collect, relativePath } from '../helpers/repo-text-files.js';

const CONFORMANCE = join(REPO_ROOT, 'docs', 'conformance.md');
const SECTION_ANCHOR = '{#port-range-errors}';
// Code review: sites are found by this literal, so a call without `new`, a prebuilt error, a helper or a subclass is
// not scanned. Revisit if the port adds any other way to throw a RangeError.
const THROW = 'throw new RangeError(';
const THROWS_TAG = '@throws RangeError';
/** The tag with a text after it: a bare tag documents nothing. */
const THROWS_LINE = /@throws RangeError (?!\*\/)\S/;
const FUNCTION = /^(?:export )?(?:async )?function (\w+)/;
const MEMBER = /^ {2}(?:(?:public|private|protected|static|override|async|get|set) )*(#?\w+)(?:<.*>)?\(/;

interface Site {
  readonly member: string;
  readonly documented: boolean;
}

const indentOf = (line: string): number => line.length - line.trimStart().length;
const isComment = (line: string): boolean => /^\s*(?:\/\/|\/?\*)/.test(line);

/** The indices of the lines that open the blocks around line `at`, innermost first, down to column 0. */
function openers(lines: readonly string[], at: number): number[] {
  const found: number[] = [];
  let indent = indentOf(lines[at] ?? '');
  for (let i = at - 1; i >= 0 && indent > 0; i--) {
    const line = lines[i] ?? '';
    if (line.endsWith('{') && !isComment(line) && indentOf(line) < indent) {
      found.push(i);
      indent = indentOf(line);
    }
  }
  return found;
}

/** The first line of the declaration whose body opens on line `at`: a wrapped signature opens on its `): T {` line. */
function declarationStart(lines: readonly string[], at: number): number {
  const indent = indentOf(lines[at] ?? '');
  let i = at;
  while (i > 0 && (indentOf(lines[i] ?? '') > indent || (lines[i] ?? '').trimStart().startsWith(')'))) i--;
  return i;
}

/** Whether the doc comment directly above line `at` has an `@throws RangeError` tag with a text. */
function hasThrowsTag(lines: readonly string[], at: number): boolean {
  for (let i = at - 1; i >= 0 && isComment(lines[i] ?? ''); i--) {
    if (THROWS_LINE.test(lines[i] ?? '')) return true;
  }
  return false;
}

/** The function, method or constructor around line `at`; an enclosing line of another form is its own name. */
function siteAt(lines: readonly string[], at: number): Site {
  const starts = openers(lines, at).map((i) => declarationStart(lines, i));
  const outer = starts.at(-1) ?? at;
  const named = FUNCTION.exec(lines[outer] ?? '');
  if (named !== null) return { member: named[1] ?? '', documented: hasThrowsTag(lines, outer) };
  const inner = starts.at(-2) ?? outer;
  const line = lines[inner] ?? '';
  return { member: MEMBER.exec(line)?.[1] ?? line.trim(), documented: hasThrowsTag(lines, inner) };
}

function rangeErrorSites(source: string): Site[] {
  const lines = source.split('\n');
  return lines.flatMap((line, at) => (line.includes(THROW) && !isComment(line) ? [siteAt(lines, at)] : []));
}

/** `<file> <member>` of every table row of the section, read from the two code spans of the first cell. */
function tableKeys(markdown: string): string[] {
  const start = markdown.indexOf(SECTION_ANCHOR);
  if (start < 0) return [];
  const end = markdown.indexOf('\n## ', start);
  const section = markdown.slice(start, end < 0 ? undefined : end);
  return [...section.matchAll(/^\| `(src\/[^`]+)` `([^`]+)`/gm)].map((row) => `${row[1] ?? ''} ${row[2] ?? ''}`);
}

const sources = collect(join(PACKAGE_ROOT, 'src'), (file) => file.endsWith('.ts') && !file.endsWith('.test.ts'));
const sites = sources.flatMap((file) =>
  rangeErrorSites(readFileSync(file, 'utf8')).map((site) => ({
    key: `${relativePath(PACKAGE_ROOT, file)} ${site.member}`,
    documented: site.documented,
  })),
);

const FIXTURE = `
/** @throws RangeError for a negative depth */
export function check(depth: number): void {
  if (depth < 0) {
    throw new RangeError('depth');
  }
}

function wrapped(
  first: number,
): void {
  // throw new RangeError('in a comment')
  log(
    first,
  );
  throw new RangeError('wrapped');
}

export class List<E> {
  /** @throws RangeError for a size below 1 */
  constructor(size: number) {
    if (size < 1) {
      throw new RangeError('size');
    }
  }

  /** Reads an element. */
  static async get<T>(index: number): Promise<T> {
    for (const x of this.all()) {
      if (x === index) throw new RangeError('get');
    }
  }

  /**
   * @throws RangeError for a bad index
   */
  #check(
    index: number,
  ): void {
    throw new RangeError('check');
  }

  /** @throws RangeError */
  bare(): void {
    throw new RangeError('bare');
  }
}

const table = {
  entry: () => {
    throw new RangeError('entry');
  },
};
`;

describe('fitness: every RangeError the library throws is documented (issue #193)', () => {
  it('self-check: finds the enclosing function, constructor and methods, and whether each is documented', () => {
    expect(rangeErrorSites(FIXTURE)).toEqual([
      { member: 'check', documented: true },
      { member: 'wrapped', documented: false },
      { member: 'constructor', documented: true },
      { member: 'get', documented: false },
      { member: '#check', documented: true },
      { member: 'bare', documented: false },
      { member: 'entry: () => {', documented: false },
    ]);
  });

  it('self-check: reads the keys of the section alone', () => {
    const row = (member: string): string => `| \`src/a/B.ts\` \`${member}\` | when |\n`;
    const markdown = `## A\n${row('before')}## B ${SECTION_ANCHOR}\n| Site | When |\n${row('#in')}\n## C\n${row('after')}`;
    expect(tableKeys(markdown)).toEqual(['src/a/B.ts #in']);
    expect(tableKeys('## A\n')).toEqual([]);
  });

  it('the table of docs/conformance.md lists exactly the members that throw a RangeError', () => {
    const thrown = [...new Set(sites.map((site) => site.key))].sort();
    expect(
      tableKeys(readFileSync(CONFORMANCE, 'utf8')).sort(),
      `give each throwing member one row under ${SECTION_ANCHOR}: trigger, Java at the same state, remedy`,
    ).toEqual(thrown);
  });

  it('the doc comment of every such member has an @throws RangeError line', () => {
    expect(
      sites.filter((site) => !site.documented).map((site) => site.key),
      `state the trigger, what Java does and the remedy in an ${THROWS_TAG} line`,
    ).toEqual([]);
  });
});
