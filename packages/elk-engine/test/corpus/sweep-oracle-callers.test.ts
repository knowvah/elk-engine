// SPDX-License-Identifier: EPL-2.0
// The callers' side of the #139 oracle check. Kept apart from `parity-report.test.ts` and `census.test.ts`, which stay
// byte-identical (decisions.md D3).
import path from 'node:path';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { DEFAULT_ORACLE_RELATIVE, ORACLE_DIR_ENV, resolveOracleDir } from '../../tools/corpus/census.js';
import { parseSummary, readSweepInputs } from '../../tools/corpus/parity-report.js';
import { renderSweepSummary } from '../../tools/corpus/sweep-oracle.js';
import { REPO_ROOT } from '../../tools/repo-root.js';

const PIN = '8bca22f4afa3371562d2f702d59929818f7f7b71';
const MODELS_COMMIT = 'ac5af2ba511c0037e4f347e8bd91f013950951c7';
const P1 = '0001-graph.json-seedable-JsonExporter-id-collision-random.patch';
const P2 = '0002-graph-seedable-GraphIdentifierGenerator-random.patch';
const SWEEP_DIR = '/oracle/sweep/x';
const ORACLE_DIR = '/oracle';
const SUMMARY_PATH = path.join(SWEEP_DIR, 'summary.json');
const RESULTS_PATH = path.join(SWEEP_DIR, 'results.jsonl');
const ORACLE_BUILD_PATH = path.join(ORACLE_DIR, 'oracle-build.json');
const RESULTS_TEXT = '{"caseId":"c"}\n';
const FIELDS = { elkCommit: PIN, modelsCommit: MODELS_COMMIT, cases: 1, wallMs: 5, parseErrors: [] };
const BUILD_TEXT = JSON.stringify({ commit: PIN, patches: [P1, P2], jdk: 'j', builtAt: 't', jars: {} });

/** A `ReadText` over fixed files that records the order of its reads. */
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

describe('readSweepInputs (parity-report.ts)', () => {
  it('reads the oracle build record, then the summary, then results.jsonl, and returns the three texts', () => {
    const summaryText = renderSweepSummary({ ...FIELDS, oracle: { commit: PIN, patches: [P1, P2] } });
    const { read, reads } = reader({
      [ORACLE_BUILD_PATH]: BUILD_TEXT,
      [SUMMARY_PATH]: summaryText,
      [RESULTS_PATH]: RESULTS_TEXT,
    });
    expect(readSweepInputs(read, SWEEP_DIR, ORACLE_DIR)).toEqual({
      summaryText,
      oracleBuildText: BUILD_TEXT,
      resultsText: RESULTS_TEXT,
    });
    expect(reads).toEqual([ORACLE_BUILD_PATH, SUMMARY_PATH, RESULTS_PATH]);
    expect(parseSummary(summaryText)).toEqual(FIELDS);
  });

  it('refuses a sweep from another oracle before results.jsonl is read', () => {
    const summaryText = renderSweepSummary({ ...FIELDS, oracle: { commit: PIN, patches: [P1] } });
    const { read, reads } = reader({
      [ORACLE_BUILD_PATH]: BUILD_TEXT,
      [SUMMARY_PATH]: summaryText,
      [RESULTS_PATH]: RESULTS_TEXT,
    });
    expect(() => readSweepInputs(read, SWEEP_DIR, ORACLE_DIR)).toThrow(
      new Error(
        `summary.json: the sweep's oracle is ${PIN} + [${P1}] but oracle-build.json has ${PIN} + [${P1}, ${P2}]; ` +
          `rerun tools/oracle/sweep.sh (checked ${SUMMARY_PATH} against ${ORACLE_BUILD_PATH})`,
      ),
    );
    expect(reads).toEqual([ORACLE_BUILD_PATH, SUMMARY_PATH]);
  });
});

describe('resolveOracleDir (census.ts)', () => {
  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it('is the AD-15 default under REPO_ROOT when ELK_ORACLE_DIR is unset or empty', () => {
    const fallback = path.resolve(REPO_ROOT, DEFAULT_ORACLE_RELATIVE);
    vi.stubEnv(ORACLE_DIR_ENV, undefined);
    expect(resolveOracleDir()).toBe(fallback);
    vi.stubEnv(ORACLE_DIR_ENV, '');
    expect(resolveOracleDir()).toBe(fallback);
  });

  it('is ELK_ORACLE_DIR resolved to an absolute path when set', () => {
    vi.stubEnv(ORACLE_DIR_ENV, '/abs/oracle');
    expect(resolveOracleDir()).toBe('/abs/oracle');
    vi.stubEnv(ORACLE_DIR_ENV, 'rel/oracle');
    expect(resolveOracleDir()).toBe(path.resolve('rel/oracle'));
  });
});
