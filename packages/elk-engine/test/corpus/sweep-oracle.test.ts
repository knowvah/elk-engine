// SPDX-License-Identifier: EPL-2.0
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { describe, expect, it } from 'vitest';
import {
  ORACLE_BUILD_FILE,
  type OracleIdentity,
  type SweepSummaryFields,
  assertOracleAtPin,
  assertSweepOracle,
  isRecord,
  isStringArray,
  oracleIdentityOf,
  readCheckedOracle,
  readCheckedSweep,
  readOracleAtPin,
  renderSweepSummary,
} from '../../tools/corpus/sweep-oracle.js';

const PIN = '8bca22f4afa3371562d2f702d59929818f7f7b71';
const OTHER_COMMIT = 'b'.repeat(40);
const MODELS_COMMIT = 'ac5af2ba511c0037e4f347e8bd91f013950951c7';
const P1 = '0001-graph.json-seedable-JsonExporter-id-collision-random.patch';
const P2 = '0002-graph-seedable-GraphIdentifierGenerator-random.patch';
const P3 = '0003-alg.test-pluggable-label-text-measurer.patch';
const P4 = '0004-Report-all-overlaps-of-a-node-inserted-into-the-over.patch';
const PATCHES_0004 = [P1, P2, P3, P4];
const PATCHES_0003 = [P1, P2, P3];
const LIVE: OracleIdentity = { commit: PIN, patches: PATCHES_0004 };

/** The stale cache's `summary.json` counts (decision-journal.md, rows "planning" and "start"). */
const PRE_139_CASES = 18930;
const PRE_139_WALL_MS = 123649;

const COMMIT_MESSAGE = 'oracle-build.json has no string "commit" field';
const PATCHES_MESSAGE = 'oracle-build.json has no string[] "patches" field';
const NO_ORACLE_MESSAGE = 'summary.json records no oracle (a sweep from before #139); rerun tools/oracle/sweep.sh';
const BAD_BUILD_JSON_MESSAGE = 'oracle-build.json is not valid JSON; run tools/oracle/build.sh';
const BAD_SUMMARY_JSON_MESSAGE = 'summary.json is not valid JSON; rerun tools/oracle/sweep.sh';

const ORACLE_BUILD_PATH = '/oracle/oracle-build.json';
const SUMMARY_PATH = '/oracle/sweep/x/summary.json';
const CHECKED = `(checked ${SUMMARY_PATH} against ${ORACLE_BUILD_PATH})`;

/** The real shape of `oracle-build.json` (`tools/oracle/build.sh`). */
function oracleBuild(fields: Record<string, unknown>): string {
  return JSON.stringify({
    commit: PIN,
    patches: PATCHES_0004,
    jdk: 'openjdk version "21.0.1" 2023-10-17 LTS',
    builtAt: '2026-11-25T00:05:58Z',
    jars: { 'org.eclipse.elk.core': '/oracle/core.jar' },
    ...fields,
  });
}

/** The five fields a sweep wrote before #139. */
const PRE_139_SUMMARY = {
  elkCommit: PIN,
  modelsCommit: MODELS_COMMIT,
  cases: PRE_139_CASES,
  wallMs: PRE_139_WALL_MS,
  parseErrors: [],
};

function summary(oracle: unknown): string {
  return JSON.stringify({ ...PRE_139_SUMMARY, oracle });
}

/** The whole message `fn` throws: an exact match, where `toThrow(string)` matches a substring. */
function thrown(fn: () => unknown): Error {
  try {
    fn();
  } catch (error) {
    if (error instanceof Error) return error;
    throw new Error(`threw a non-Error: ${String(error)}`);
  }
  throw new Error('did not throw');
}

function messageOf(fn: () => unknown): string {
  return thrown(fn).message;
}

/** A `ReadText` over fixed files that records the order of its reads; a missing file throws like `readFileSync`. */
function reader(files: Record<string, string>): { read: (file: string) => string; reads: string[] } {
  const reads: string[] = [];
  const read = (file: string): string => {
    reads.push(file);
    const text = files[file];
    if (text === undefined) throw new Error(`ENOENT: no such file or directory, open '${file}'`);
    return text;
  };
  return { read, reads };
}

describe('ORACLE_BUILD_FILE', () => {
  it("names the oracle's build record", () => {
    expect(ORACLE_BUILD_FILE).toBe('oracle-build.json');
  });

  it('is the file tools/oracle/build.sh writes in $ELK_ORACLE_DIR', () => {
    const buildScript = readFileSync(fileURLToPath(new URL('../../tools/oracle/build.sh', import.meta.url)), 'utf8');
    expect(buildScript).toContain(`>"$ELK_ORACLE_DIR/${ORACLE_BUILD_FILE}"`);
  });
});

describe('isRecord / isStringArray', () => {
  it('accepts a plain object only', () => {
    expect([isRecord({}), isRecord([]), isRecord(null), isRecord('x')]).toEqual([true, false, false, false]);
  });

  it('accepts an array of strings only, including the empty array', () => {
    expect([isStringArray([]), isStringArray(['a']), isStringArray(['a', 1]), isStringArray('a')]).toEqual([
      true,
      true,
      false,
      false,
    ]);
  });
});

describe('oracleIdentityOf', () => {
  it('keeps only the commit and the ordered patch list', () => {
    expect(oracleIdentityOf(oracleBuild({}))).toEqual({
      commit: PIN,
      patches: PATCHES_0004,
    });
  });

  it('keeps an empty patch list (an unpatched oracle)', () => {
    expect(oracleIdentityOf(oracleBuild({ patches: [] }))).toEqual({ commit: PIN, patches: [] });
  });

  it('rejects a missing or non-string commit', () => {
    expect(messageOf(() => oracleIdentityOf(oracleBuild({ commit: undefined })))).toBe(COMMIT_MESSAGE);
    expect(messageOf(() => oracleIdentityOf(oracleBuild({ commit: 42 })))).toBe(COMMIT_MESSAGE);
  });

  it('rejects missing patches or a non-string patch', () => {
    expect(messageOf(() => oracleIdentityOf(oracleBuild({ patches: undefined })))).toBe(PATCHES_MESSAGE);
    expect(messageOf(() => oracleIdentityOf(oracleBuild({ patches: [P1, 7] })))).toBe(PATCHES_MESSAGE);
    expect(messageOf(() => oracleIdentityOf(oracleBuild({ patches: P1 })))).toBe(PATCHES_MESSAGE);
  });

  it('rejects a text that is not an object', () => {
    expect(messageOf(() => oracleIdentityOf('[]'))).toBe(COMMIT_MESSAGE);
    expect(messageOf(() => oracleIdentityOf('null'))).toBe(COMMIT_MESSAGE);
  });

  it('names the file and the remedy for a text that is not JSON, keeping the parse error as the cause', () => {
    expect(messageOf(() => oracleIdentityOf(''))).toBe(BAD_BUILD_JSON_MESSAGE);
    const error = thrown(() => oracleIdentityOf('{'));
    expect(error.message).toBe(BAD_BUILD_JSON_MESSAGE);
    expect(error.cause).toBeInstanceOf(SyntaxError);
  });
});

describe('assertSweepOracle', () => {
  it('accepts a sweep from the live oracle', () => {
    expect(assertSweepOracle(summary(LIVE), LIVE)).toBeUndefined();
  });

  it('accepts extra fields on the recorded oracle, comparing the commit and patches only', () => {
    expect(assertSweepOracle(summary({ ...LIVE, builtAt: '2026-12-09T00:00:00Z' }), LIVE)).toBeUndefined();
  });

  it('accepts an empty patch list on both sides', () => {
    const unpatched = { commit: PIN, patches: [] };
    expect(assertSweepOracle(summary(unpatched), unpatched)).toBeUndefined();
  });

  it('refuses a sweep that records no oracle', () => {
    expect(messageOf(() => assertSweepOracle(JSON.stringify(PRE_139_SUMMARY), LIVE))).toBe(NO_ORACLE_MESSAGE);
    expect(messageOf(() => assertSweepOracle('[]', LIVE))).toBe(NO_ORACLE_MESSAGE);
    expect(messageOf(() => assertSweepOracle(summary(null), LIVE))).toBe(NO_ORACLE_MESSAGE);
  });

  it('refuses a malformed oracle field', () => {
    expect(messageOf(() => assertSweepOracle(summary(PIN), LIVE))).toBe(NO_ORACLE_MESSAGE);
    expect(messageOf(() => assertSweepOracle(summary({ commit: 1, patches: PATCHES_0004 }), LIVE))).toBe(
      NO_ORACLE_MESSAGE,
    );
    expect(messageOf(() => assertSweepOracle(summary({ commit: PIN, patches: P1 }), LIVE))).toBe(NO_ORACLE_MESSAGE);
    expect(messageOf(() => assertSweepOracle(summary({ commit: PIN, patches: [P1, 2] }), LIVE))).toBe(
      NO_ORACLE_MESSAGE,
    );
  });

  it('names the file and the remedy for a summary that is not JSON', () => {
    expect(messageOf(() => assertSweepOracle('', LIVE))).toBe(BAD_SUMMARY_JSON_MESSAGE);
    expect(thrown(() => assertSweepOracle('{', LIVE)).cause).toBeInstanceOf(SyntaxError);
  });

  it('refuses a sweep from another commit, naming both', () => {
    const sweep = { commit: OTHER_COMMIT, patches: PATCHES_0004 };
    expect(messageOf(() => assertSweepOracle(summary(sweep), LIVE))).toBe(
      `summary.json: the sweep's oracle is ${OTHER_COMMIT} + [${P1}, ${P2}, ${P3}, ${P4}] ` +
        `but oracle-build.json has ${PIN} + [${P1}, ${P2}, ${P3}, ${P4}]; rerun tools/oracle/sweep.sh`,
    );
  });

  it('refuses a sweep that lacks a patch the live oracle has (#139: 0001-0003 vs 0001-0004)', () => {
    const sweep = { commit: PIN, patches: PATCHES_0003 };
    expect(messageOf(() => assertSweepOracle(summary(sweep), LIVE))).toBe(
      `summary.json: the sweep's oracle is ${PIN} + [${P1}, ${P2}, ${P3}] ` +
        `but oracle-build.json has ${PIN} + [${P1}, ${P2}, ${P3}, ${P4}]; rerun tools/oracle/sweep.sh`,
    );
  });

  it('refuses a sweep that has a patch the live oracle lacks', () => {
    const live = { commit: PIN, patches: PATCHES_0003 };
    expect(messageOf(() => assertSweepOracle(summary(LIVE), live))).toBe(
      `summary.json: the sweep's oracle is ${PIN} + [${P1}, ${P2}, ${P3}, ${P4}] ` +
        `but oracle-build.json has ${PIN} + [${P1}, ${P2}, ${P3}]; rerun tools/oracle/sweep.sh`,
    );
  });

  it('refuses a patch list of the same length with one patch replaced', () => {
    const sweep = { commit: PIN, patches: [P1, P2, P3, 'X.patch'] };
    expect(messageOf(() => assertSweepOracle(summary(sweep), LIVE))).toBe(
      `summary.json: the sweep's oracle is ${PIN} + [${P1}, ${P2}, ${P3}, X.patch] ` +
        `but oracle-build.json has ${PIN} + [${P1}, ${P2}, ${P3}, ${P4}]; rerun tools/oracle/sweep.sh`,
    );
  });

  it('refuses an unpatched sweep against a patched oracle', () => {
    expect(messageOf(() => assertSweepOracle(summary({ commit: PIN, patches: [] }), LIVE))).toBe(
      `summary.json: the sweep's oracle is ${PIN} + [] ` +
        `but oracle-build.json has ${PIN} + [${P1}, ${P2}, ${P3}, ${P4}]; rerun tools/oracle/sweep.sh`,
    );
  });

  it('refuses the same patches in another order', () => {
    const sweep = { commit: PIN, patches: [P2, P1, P3, P4] };
    expect(messageOf(() => assertSweepOracle(summary(sweep), LIVE))).toBe(
      `summary.json: the sweep's oracle is ${PIN} + [${P2}, ${P1}, ${P3}, ${P4}] ` +
        `but oracle-build.json has ${PIN} + [${P1}, ${P2}, ${P3}, ${P4}]; rerun tools/oracle/sweep.sh`,
    );
  });
});

describe('assertOracleAtPin', () => {
  it('accepts an oracle built at the pin', () => {
    expect(assertOracleAtPin(LIVE, PIN)).toBeUndefined();
  });

  it('refuses an oracle built at another commit, naming both and the remedy', () => {
    expect(messageOf(() => assertOracleAtPin(LIVE, OTHER_COMMIT))).toBe(
      `oracle-build.json names commit ${PIN} but the pin is ${OTHER_COMMIT}; run tools/oracle/build.sh`,
    );
  });

  it('compares the full sha exactly: an abbreviated or uppercase pin is another commit', () => {
    expect(messageOf(() => assertOracleAtPin(LIVE, PIN.slice(0, 8)))).toBe(
      `oracle-build.json names commit ${PIN} but the pin is 8bca22f4; run tools/oracle/build.sh`,
    );
    expect(messageOf(() => assertOracleAtPin(LIVE, PIN.toUpperCase()))).toBe(
      `oracle-build.json names commit ${PIN} but the pin is ${PIN.toUpperCase()}; run tools/oracle/build.sh`,
    );
  });
});

describe('readOracleAtPin', () => {
  it("returns the live oracle's identity when it was built at the pin", () => {
    const { read, reads } = reader({ [ORACLE_BUILD_PATH]: oracleBuild({}) });
    expect(readOracleAtPin(read, ORACLE_BUILD_PATH, PIN)).toEqual(LIVE);
    expect(reads).toEqual([ORACLE_BUILD_PATH]);
  });

  it('refuses an oracle off the pin, naming the file it read', () => {
    const { read } = reader({ [ORACLE_BUILD_PATH]: oracleBuild({}) });
    expect(messageOf(() => readOracleAtPin(read, ORACLE_BUILD_PATH, OTHER_COMMIT))).toBe(
      `oracle-build.json names commit ${PIN} but the pin is ${OTHER_COMMIT}; run tools/oracle/build.sh ` +
        `(${ORACLE_BUILD_PATH})`,
    );
  });

  it('names the path and the remedy when the build record is missing or not JSON', () => {
    const missing = thrown(() => readOracleAtPin(reader({}).read, ORACLE_BUILD_PATH, PIN));
    expect(missing.message).toBe(`cannot read ${ORACLE_BUILD_PATH}; run tools/oracle/build.sh`);
    expect(missing.cause).toBeInstanceOf(Error);
    const { read } = reader({ [ORACLE_BUILD_PATH]: '{' });
    expect(messageOf(() => readOracleAtPin(read, ORACLE_BUILD_PATH, PIN))).toBe(
      `${BAD_BUILD_JSON_MESSAGE} (${ORACLE_BUILD_PATH})`,
    );
  });
});

describe('readCheckedSweep', () => {
  it('returns both texts, reading the build record before the summary', () => {
    const files = { [ORACLE_BUILD_PATH]: oracleBuild({}), [SUMMARY_PATH]: summary(LIVE) };
    const { read, reads } = reader(files);
    expect(readCheckedSweep(read, SUMMARY_PATH, ORACLE_BUILD_PATH)).toEqual({
      summaryText: files[SUMMARY_PATH],
      oracleBuildText: files[ORACLE_BUILD_PATH],
    });
    expect(reads).toEqual([ORACLE_BUILD_PATH, SUMMARY_PATH]);
  });

  it('refuses a sweep from another oracle, naming the two files it compared', () => {
    const { read } = reader({ [ORACLE_BUILD_PATH]: oracleBuild({}), [SUMMARY_PATH]: summary(null) });
    const error = thrown(() => readCheckedSweep(read, SUMMARY_PATH, ORACLE_BUILD_PATH));
    expect(error.message).toBe(`${NO_ORACLE_MESSAGE} ${CHECKED}`);
    expect(error.cause).toBeInstanceOf(Error);
  });

  it('names the path and the remedy of a missing file', () => {
    expect(messageOf(() => readCheckedSweep(reader({}).read, SUMMARY_PATH, ORACLE_BUILD_PATH))).toBe(
      `cannot read ${ORACLE_BUILD_PATH}; run tools/oracle/build.sh`,
    );
    const { read } = reader({ [ORACLE_BUILD_PATH]: oracleBuild({}) });
    expect(messageOf(() => readCheckedSweep(read, SUMMARY_PATH, ORACLE_BUILD_PATH))).toBe(
      `cannot read ${SUMMARY_PATH}; rerun tools/oracle/sweep.sh`,
    );
  });
});

describe('readCheckedOracle', () => {
  it('returns the identity the sweep and the build record both name, and no other field of either (#208)', () => {
    const { read, reads } = reader({ [ORACLE_BUILD_PATH]: oracleBuild({}), [SUMMARY_PATH]: summary(LIVE) });
    expect(readCheckedOracle(read, SUMMARY_PATH, ORACLE_BUILD_PATH)).toEqual(LIVE);
    expect(reads).toEqual([ORACLE_BUILD_PATH, SUMMARY_PATH]);
  });

  it('refuses a sweep from another oracle, as readCheckedSweep does', () => {
    const { read } = reader({ [ORACLE_BUILD_PATH]: oracleBuild({}), [SUMMARY_PATH]: summary(null) });
    expect(messageOf(() => readCheckedOracle(read, SUMMARY_PATH, ORACLE_BUILD_PATH))).toBe(
      `${NO_ORACLE_MESSAGE} ${CHECKED}`,
    );
  });
});

describe('renderSweepSummary', () => {
  const fields: SweepSummaryFields = { ...PRE_139_SUMMARY, oracle: LIVE };

  it('writes the six fields as indented JSON with a final newline', () => {
    expect(renderSweepSummary({ ...fields, oracle: { commit: PIN, patches: [P1] } })).toBe(
      [
        '{',
        `  "elkCommit": "${PIN}",`,
        `  "modelsCommit": "${MODELS_COMMIT}",`,
        '  "cases": 18930,',
        '  "wallMs": 123649,',
        '  "parseErrors": [],',
        '  "oracle": {',
        `    "commit": "${PIN}",`,
        '    "patches": [',
        `      "${P1}"`,
        '    ]',
        '  }',
        '}',
        '',
      ].join('\n'),
    );
  });

  it('round-trips through the readers: the live oracle passes, another is refused', () => {
    expect(assertSweepOracle(renderSweepSummary(fields), LIVE)).toBeUndefined();
    const other = { commit: PIN, patches: PATCHES_0003 };
    expect(messageOf(() => assertSweepOracle(renderSweepSummary(fields), other))).toBe(
      `summary.json: the sweep's oracle is ${PIN} + [${P1}, ${P2}, ${P3}, ${P4}] ` +
        `but oracle-build.json has ${PIN} + [${P1}, ${P2}, ${P3}]; rerun tools/oracle/sweep.sh`,
    );
  });
});
