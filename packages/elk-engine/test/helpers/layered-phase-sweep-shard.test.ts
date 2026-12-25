// SPDX-License-Identifier: EPL-2.0
// The split of the phase sweep (issue #236): which cases the stride rule selects, that the shards are a partition of them,
// that every shard has its file, and the verdict and log line of a shard. A missing file would drop a quarter of the cases
// and leave every gate green. The sweep itself skips where its recording is absent, as in CI; these tests always run.
import { readdirSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { describe, expect, it } from 'vitest';
import { repoRoot } from '../corpus/corpus.js';
import {
  PHASE_SWEEP_SHARDS,
  selectCases,
  shardCases,
  shardSummary,
  sweepStride,
  verdictOf,
} from './layered-phase-sweep-shard.js';
import {
  STATUS_REFUSED,
  STATUS_THROWS,
  STATUS_TIMEOUT,
  type SweepLine,
  type SweepOk,
  type SweepThrows,
} from './layered-phase-sweep.js';

const MODEL_A = 'ptolemy/a';
const MODEL_B = 'ptolemy/b';
const MODEL_WITHOUT_CASES = 'ptolemy/a2';

function ok(model: string, stageAndStrategy: string): SweepOk {
  return { id: `${model}/root/${stageAndStrategy}`, model, target: null, prefix: [], options: {}, sha256: '00' };
}

function throwing(model: string, stageAndStrategy: string): SweepThrows {
  const { id, target, prefix, options } = ok(model, stageAndStrategy);
  return { id, status: STATUS_THROWS, model, target, prefix, options, class: 'NullPointerException', message: '' };
}

// After each line: model index + strategy index. The model without an ok or throws line takes no index.
const LINES: readonly SweepLine[] = [
  ok(MODEL_A, 'P1/DEPTH_FIRST'), // 0 + 1
  ok(MODEL_A, 'P1/GREEDY'), // 0 + 0
  { id: `${MODEL_A}/root/P1/INTERACTIVE`, status: STATUS_REFUSED, processor: 'P' },
  ok(MODEL_A, 'P2/INTERACTIVE'), // 0 + 4
  throwing(MODEL_A, 'P2/LONGEST_PATH_SOURCE'), // 0 + 2
  { id: `${MODEL_WITHOUT_CASES}/root/P1/GREEDY`, status: STATUS_TIMEOUT },
  throwing(MODEL_B, 'P1/DEPTH_FIRST'), // 1 + 1
  ok(MODEL_B, 'P1/GREEDY'), // 1 + 0
  ok(MODEL_B, 'P2/LONGEST_PATH'), // 1 + 1
  throwing(MODEL_B, 'P2/NETWORK_SIMPLEX'), // 1 + 0
];

const selectedIds = (stride: number): string[] => selectCases(LINES, stride).map((line) => line.id);

describe('selectCases (the stride rule of the phase sweep)', () => {
  it('returns every ok and throws line in file order at stride 1', () => {
    expect(selectedIds(1)).toEqual([
      'ptolemy/a/root/P1/DEPTH_FIRST',
      'ptolemy/a/root/P1/GREEDY',
      'ptolemy/a/root/P2/INTERACTIVE',
      'ptolemy/a/root/P2/LONGEST_PATH_SOURCE',
      'ptolemy/b/root/P1/DEPTH_FIRST',
      'ptolemy/b/root/P1/GREEDY',
      'ptolemy/b/root/P2/LONGEST_PATH',
      'ptolemy/b/root/P2/NETWORK_SIMPLEX',
    ]);
  });

  it('returns the cases whose model index plus strategy index is even at stride 2', () => {
    expect(selectedIds(2)).toEqual([
      'ptolemy/a/root/P1/GREEDY',
      'ptolemy/a/root/P2/INTERACTIVE',
      'ptolemy/a/root/P2/LONGEST_PATH_SOURCE',
      'ptolemy/b/root/P1/DEPTH_FIRST',
      'ptolemy/b/root/P2/LONGEST_PATH',
    ]);
  });

  it('returns the cases whose sum is a multiple of four at stride 4', () => {
    expect(selectedIds(4)).toEqual(['ptolemy/a/root/P1/GREEDY', 'ptolemy/a/root/P2/INTERACTIVE']);
  });

  it('returns nothing for a sweep without lines', () => {
    expect(selectCases([], 1)).toEqual([]);
  });
});

describe('sweepStride', () => {
  it('is 2 when the variable is not set, and its value otherwise', () => {
    expect([undefined, '1', '7'].map(sweepStride)).toEqual([2, 1, 7]);
  });

  it.each(['', '0', '-2', '1.5', 'all'])('rejects "%s", which is no positive integer', (value) => {
    expect(() => sweepStride(value)).toThrow(`PHASE_SWEEP_STRIDE must be a positive integer, not "${value}"`);
  });
});

const SHARD_NUMBERS = Array.from({ length: PHASE_SWEEP_SHARDS }, (_, index) => index + 1);

describe('shardCases', () => {
  const TEN = [0, 1, 2, 3, 4, 5, 6, 7, 8, 9];

  it('gives shard n every fourth case from the n-th on', () => {
    expect(SHARD_NUMBERS.map((shard) => shardCases(TEN, shard))).toEqual([
      [0, 4, 8],
      [1, 5, 9],
      [2, 6],
      [3, 7],
    ]);
  });

  it('puts every case in exactly one shard', () => {
    const all = SHARD_NUMBERS.flatMap((shard) => shardCases(TEN, shard));
    expect(all.sort((a, b) => a - b)).toEqual(TEN);
  });

  it('leaves the last shards empty when there are fewer cases than shards', () => {
    expect(SHARD_NUMBERS.map((shard) => shardCases(['a', 'b'], shard))).toEqual([['a'], ['b'], [], []]);
    expect(SHARD_NUMBERS.map((shard) => shardCases([], shard))).toEqual([[], [], [], []]);
  });

  it('splits the selected cases, not the lines of the sweep', () => {
    expect(SHARD_NUMBERS.map((shard) => shardCases(selectCases(LINES, 2), shard).map((line) => line.id))).toEqual([
      ['ptolemy/a/root/P1/GREEDY', 'ptolemy/b/root/P2/LONGEST_PATH'],
      ['ptolemy/a/root/P2/INTERACTIVE'],
      ['ptolemy/a/root/P2/LONGEST_PATH_SOURCE'],
      ['ptolemy/b/root/P1/DEPTH_FIRST'],
    ]);
  });

  it.each([0, 5, 1.5])('rejects %d, which is no shard', (shard) => {
    expect(() => shardCases(TEN, shard)).toThrow(`no shard ${String(shard)}: the phase sweep has shards 1 to 4`);
  });
});

describe('the files of the phase sweep', () => {
  const CORPUS_DIR = path.join(repoRoot(), 'test', 'corpus');
  const SHARD_FILE = /^phase-sweep.*\.test\.ts$/;
  const SHARD_CALL = /^describePhaseSweepShard\((.*)\);$/gm;

  it('are one per shard, and each runs the shard of its number', () => {
    const calls = readdirSync(CORPUS_DIR)
      .filter((name) => SHARD_FILE.test(name))
      .sort()
      .map((name) => [
        name,
        ...[...readFileSync(path.join(CORPUS_DIR, name), 'utf8').matchAll(SHARD_CALL)].map((m) => m[1]),
      ]);
    expect(calls, 'see PHASE_SWEEP_SHARDS for how to change the number of shards').toEqual(
      SHARD_NUMBERS.map((shard) => [`phase-sweep-${String(shard)}.test.ts`, String(shard)]),
    );
  });

  it.each(SHARD_NUMBERS)('hold only the import of the helper and the call: file %d', (shard) => {
    const lines = readFileSync(path.join(CORPUS_DIR, `phase-sweep-${String(shard)}.test.ts`), 'utf8').split('\n');
    expect(lines.filter((line) => line !== '' && !line.startsWith('//'))).toEqual([
      `import { describePhaseSweepShard } from '../helpers/layered-phase-sweep-shard.js';`,
      `describePhaseSweepShard(${String(shard)});`,
    ]);
  });
});

describe('verdictOf (two lines of the recorded sweep, over the vendored copies of their models)', () => {
  const VENDORED_MODELS = path.join(repoRoot(), 'test', 'golden', 'inputs');
  const NOT_SEPARATED = { 'org.eclipse.elk.separateConnectedComponents': { t: 'bool', v: false } };
  const OK_MODEL = 'realworld/ptolemy/hierarchical/hoc_threadedcomposite_MulticoreExecution';
  const THROWS_MODEL = 'realworld/ptolemy/flattened/continuous_levelcrossingdetector_LevelCrossingDetector';
  const ORACLE_HASH = 'eda0a5e8ce869738545c647362259834a678ce17234b30b663855fcbf4e1dac4';
  const OTHER_HASH = '0'.repeat(ORACLE_HASH.length);
  const OK_LINE: SweepOk = {
    id: `${OK_MODEL}/root/P1/GREEDY`,
    model: OK_MODEL,
    target: null,
    prefix: ['EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER', 'P1_CYCLE_BREAKING/GREEDY'],
    options: {
      'org.eclipse.elk.layered.cycleBreaking.strategy': { c: 'CycleBreakingStrategy', n: 'GREEDY', t: 'enum' },
      ...NOT_SEPARATED,
    },
    sha256: ORACLE_HASH,
  };
  const THROWS_LINE: SweepThrows = {
    id: `${THROWS_MODEL}/root/P2/BF_MODEL_ORDER`,
    status: STATUS_THROWS,
    model: THROWS_MODEL,
    target: null,
    prefix: [
      'EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER',
      'P1_CYCLE_BREAKING/GREEDY',
      'LAYER_CONSTRAINT_PREPROCESSOR',
      'P2_LAYERING/BF_MODEL_ORDER',
    ],
    options: {
      'org.eclipse.elk.layered.layering.strategy': { c: 'LayeringStrategy', n: 'BF_MODEL_ORDER', t: 'enum' },
      ...NOT_SEPARATED,
    },
    class: 'UnsupportedGraphException',
    message: '',
  };

  it('passes the hash and the exception class the oracle recorded', () => {
    expect([OK_LINE, THROWS_LINE].map((line) => verdictOf(line, VENDORED_MODELS))).toEqual([undefined, undefined]);
  });

  it('names the case and both hashes when they differ', () => {
    expect(verdictOf({ ...OK_LINE, sha256: OTHER_HASH }, VENDORED_MODELS)).toBe(
      `${OK_LINE.id} oracle ${OTHER_HASH} port ${ORACLE_HASH}`,
    );
  });

  it('names the case and both classes when the port throws another one', () => {
    expect(verdictOf({ ...THROWS_LINE, class: 'NullPointerException' }, VENDORED_MODELS)).toBe(
      `${THROWS_LINE.id} oracle threw NullPointerException, port threw UnsupportedGraphException`,
    );
  });

  it('reports a case on which only the oracle threw', () => {
    const { sha256: _, ...replay } = OK_LINE;
    const line: SweepThrows = { ...replay, status: STATUS_THROWS, class: 'NullPointerException', message: '' };
    expect(verdictOf(line, VENDORED_MODELS)).toBe(
      `${OK_LINE.id} oracle threw NullPointerException, port did not throw`,
    );
  });

  it('has nothing to replay for a case whose plan could not be built', () => {
    expect(verdictOf({ ...THROWS_LINE, model: 'no such model', prefix: null }, VENDORED_MODELS)).toBeUndefined();
  });
});

describe('shardSummary', () => {
  it('counts cases, refused and timeout over the whole sweep and the rest over the shard', () => {
    const cases = shardCases(selectCases(LINES, 1), 1);
    expect(shardSummary(1, 1, LINES, cases, 3)).toBe(
      'phase sweep: shard=1/4 cases=10 checked=2 mismatches=3 throws-checked=1 stride=1 refused=1 timeout=1',
    );
  });
});
