// SPDX-License-Identifier: EPL-2.0

/**
 * Every JVM vector ref under `test/golden/refs/java/` was recorded at the pinned ELK commit (issue #214). A recorder
 * that runs ELK, or that stands for a piece of it, stamps its ref with the pin under the top-level key `oracle` or
 * `elkCommit`; a ref of the JDK or of a third-party library alone carries no stamp and is listed in UNSTAMPED_REFS with
 * the reason. After a pin move this test names every ref that was not recorded again.
 *
 * That each stamping recorder is handed the pin is the other half: `test/architecture/elk-pin.fitness.test.ts`, rule 3.
 */

import { describe, expect, it } from 'vitest';
import { readdirSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { repoRoot } from '../corpus/corpus.js';
import { PINNED_COMMIT_RELATIVE, readPinnedCommit } from '../../tools/elk-pin.js';

const REFS_DIR = path.join(repoRoot(), 'test', 'golden', 'refs', 'java');
const JSON_EXT = '.json';
/** The two spellings of the stamp; a ref has exactly one of them, or none when it is exempt. */
const STAMP_KEYS = ['oracle', 'elkCommit'] as const;

const CORE_JDK = 'JDK only (CoreJdkVectors)';
const JAVA_SHIMS = 'JDK only (JavaVectors)';
/** The refs that carry no stamp, each with the reason: what they record cannot change with ELK. */
const UNSTAMPED_REFS: ReadonlyMap<string, string> = new Map([
  ['awt.json', CORE_JDK],
  ['character.json', CORE_JDK],
  ['collections.json', JAVA_SHIMS],
  ['gson.json', 'Gson only (GsonVectors)'],
  ['guava.json', 'Guava only (GuavaVectors)'],
  ['hash.json', JAVA_SHIMS],
  ['lang.json', JAVA_SHIMS],
  ['numeric.json', JAVA_SHIMS],
  ['random-setseed.json', JAVA_SHIMS],
  ['random.json', JAVA_SHIMS],
  ['regex-boundary.json', CORE_JDK],
  ['regex.json', CORE_JDK],
  ['stream-sum.json', CORE_JDK],
  ['text.json', JAVA_SHIMS],
]);

/** The stamp keys of one parsed ref; a key the ref does not have is absent. */
export type RefHeader = Readonly<Partial<Record<(typeof STAMP_KEYS)[number], unknown>>>;

/** A stamp as a failure message shows it: a sha as it is, a value of any other type as JSON. */
function shown(stamp: unknown): string {
  return typeof stamp === 'string' ? stamp : JSON.stringify(stamp);
}

function refOffence(header: RefHeader | string, pin: string, reason: string | undefined): string | undefined {
  if (typeof header === 'string') return header;
  const keys = STAMP_KEYS.filter((key) => key in header);
  if (keys.length > 1) return `has more than one stamp: ${keys.join(', ')}`;
  const [key] = keys;
  if (key === undefined) return reason === undefined ? 'has no stamp and is not exempt' : undefined;
  if (reason !== undefined) return `has the stamp ${key}, but is exempt as "${reason}"`;
  return header[key] === pin ? undefined : `${key} is ${shown(header[key])}, the pin is ${pin}`;
}

/**
 * One `<ref>: <why>` per ref whose stamp breaks the rule and per exempt name without a ref, sorted. A ref that could not
 * be read has the reason in place of its header.
 */
export function stampOffenders(
  refs: ReadonlyMap<string, RefHeader | string>,
  pin: string,
  exempt: ReadonlyMap<string, string>,
): string[] {
  const offenders = [...exempt.keys()]
    .filter((ref) => !refs.has(ref))
    .map((ref) => `${ref}: is exempt, but no such ref`);
  for (const [ref, header] of refs) {
    const offence = refOffence(header, pin, exempt.get(ref));
    if (offence !== undefined) offenders.push(`${ref}: ${offence}`);
  }
  return offenders.sort();
}

/**
 * The stamp keys of a ref's text, or why it has none to read. The whole text is parsed, so that a nested key is never
 * taken for the stamp.
 */
export function parseHeader(text: string): RefHeader | string {
  let ref: unknown;
  try {
    ref = JSON.parse(text);
  } catch (error) {
    return `is not valid JSON: ${error instanceof Error ? error.message : String(error)}`;
  }
  if (typeof ref !== 'object' || ref === null || Array.isArray(ref)) return 'is not a JSON object';
  return Object.fromEntries(Object.entries(ref).filter(([key]) => (STAMP_KEYS as readonly string[]).includes(key)));
}

describe('the pin stamps of the JVM vector refs (issue #214)', () => {
  it('finds the pin in every ref that is not exempt, and no stamp in one that is', () => {
    const files = readdirSync(REFS_DIR).filter((file) => file.endsWith(JSON_EXT));
    const refs = new Map(files.map((file) => [file, parseHeader(readFileSync(path.join(REFS_DIR, file), 'utf8'))]));
    expect(refs.size).toBeGreaterThan(UNSTAMPED_REFS.size);
    const offenders = stampOffenders(refs, readPinnedCommit(repoRoot()), UNSTAMPED_REFS);
    expect(
      offenders,
      `record a ref that is unreadable or not at the pin of ${PINNED_COMMIT_RELATIVE} again ` +
        `(docs/architecture/elk-upgrade.md, section 7); for any other line, correct the recorder or UNSTAMPED_REFS:\n` +
        offenders.join('\n'),
    ).toEqual([]);
  });
});

describe('stampOffenders', () => {
  const PIN = 'a'.repeat(40);
  const OLDER = 'b'.repeat(40);
  const NO_EXEMPTIONS: ReadonlyMap<string, string> = new Map();

  it('reports nothing for refs at the pin under either key and an exempt ref without a stamp', () => {
    const refs = new Map<string, RefHeader>([
      ['a.json', { oracle: PIN }],
      ['b.json', { elkCommit: PIN }],
      ['jdk.json', {}],
    ]);
    expect(stampOffenders(refs, PIN, new Map([['jdk.json', 'JDK only']]))).toEqual([]);
  });

  it('reports a ref without a stamp that is not exempt', () => {
    expect(stampOffenders(new Map([['a.json', {}]]), PIN, NO_EXEMPTIONS)).toEqual([
      'a.json: has no stamp and is not exempt',
    ]);
  });

  it('reports a stamp that is not the pin, under either key, and one that is no string', () => {
    const refs = new Map<string, RefHeader>([
      ['c.json', { oracle: null }],
      ['b.json', { elkCommit: OLDER }],
      ['a.json', { oracle: OLDER }],
    ]);
    expect(stampOffenders(refs, PIN, NO_EXEMPTIONS)).toEqual([
      `a.json: oracle is ${OLDER}, the pin is ${PIN}`,
      `b.json: elkCommit is ${OLDER}, the pin is ${PIN}`,
      `c.json: oracle is null, the pin is ${PIN}`,
    ]);
  });

  it('reports an exempt ref that has a stamp, even at the pin', () => {
    expect(stampOffenders(new Map([['a.json', { oracle: PIN }]]), PIN, new Map([['a.json', 'JDK only']]))).toEqual([
      'a.json: has the stamp oracle, but is exempt as "JDK only"',
    ]);
  });

  it('reports an exempt ref whose stamp is not the pin as stamped, and one with both keys as having both', () => {
    const refs = new Map<string, RefHeader>([
      ['a.json', { elkCommit: OLDER }],
      ['b.json', { oracle: PIN, elkCommit: OLDER }],
    ]);
    const exempt = new Map([...refs.keys()].map((ref) => [ref, 'JDK only']));
    expect(stampOffenders(refs, PIN, exempt)).toEqual([
      'a.json: has the stamp elkCommit, but is exempt as "JDK only"',
      'b.json: has more than one stamp: oracle, elkCommit',
    ]);
  });

  it('prints a stamp that is no string as JSON', () => {
    const refs = new Map<string, RefHeader>([
      ['a.json', { oracle: { sha: PIN } }],
      ['b.json', { oracle: [PIN] }],
      ['c.json', { oracle: 8 }],
    ]);
    expect(stampOffenders(refs, PIN, NO_EXEMPTIONS)).toEqual([
      `a.json: oracle is {"sha":"${PIN}"}, the pin is ${PIN}`,
      `b.json: oracle is ["${PIN}"], the pin is ${PIN}`,
      `c.json: oracle is 8, the pin is ${PIN}`,
    ]);
  });

  it('reports a ref that could not be read, exempt or not, beside the other offenders', () => {
    const refs = new Map<string, RefHeader | string>([
      ['a.json', 'is not a JSON object'],
      ['b.json', 'is not a JSON object'],
      ['c.json', {}],
    ]);
    expect(stampOffenders(refs, PIN, new Map([['b.json', 'JDK only']]))).toEqual([
      'a.json: is not a JSON object',
      'b.json: is not a JSON object',
      'c.json: has no stamp and is not exempt',
    ]);
  });

  it('reports an exempt name that no ref has', () => {
    expect(stampOffenders(new Map(), PIN, new Map([['gone.json', 'JDK only']]))).toEqual([
      'gone.json: is exempt, but no such ref',
    ]);
  });

  it('reports a ref with both keys, even when both are the pin', () => {
    expect(stampOffenders(new Map([['a.json', { oracle: PIN, elkCommit: PIN }]]), PIN, NO_EXEMPTIONS)).toEqual([
      'a.json: has more than one stamp: oracle, elkCommit',
    ]);
  });
});

describe('parseHeader', () => {
  it('keeps the top-level stamp keys only', () => {
    expect(parseHeader('{ "jdk": "21", "oracle": "x", "rows": [{ "elkCommit": "y" }] }')).toEqual({ oracle: 'x' });
    expect(parseHeader('{ "rows": [{ "oracle": "y" }] }')).toEqual({});
  });

  it.each(['null', '[]', '"oracle"', '1'])('says that %s is not a JSON object', (text) => {
    expect(parseHeader(text)).toBe('is not a JSON object');
  });

  it.each(['', '{ "oracle": "x"'])('says why the truncated text %j is not valid JSON', (text) => {
    expect(parseHeader(text)).toMatch(/^is not valid JSON: \S.+$/);
  });
});
