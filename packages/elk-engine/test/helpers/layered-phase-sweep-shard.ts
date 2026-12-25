// SPDX-License-Identifier: EPL-2.0
// B6 sweep (mission 7b, T10): every cycle breaker and layerer, replayed through the real strategy factories over every
// hierarchy level of every realworld/ptolemy model, hashes the same canonical phase dump as the oracle's
// tools/vectors/LayeredPhaseVectors.java --sweep (written by tools/oracle/phase-sweep.sh to test/corpus/.phase-sweep/).
// Each ok case replays the `prefix` and `options` the oracle ran. Skipped with a message when the models dir or the
// sweep dir is absent. A hash that differs is diagnosed with `--dump <case id>`, never by touching the port or a helper.
//
// The sweep is split into PHASE_SWEEP_SHARDS test files, test/corpus/phase-sweep-<n>.test.ts (issue #236). vitest runs
// files in parallel and the tests of one file one after the other, so each shard gets its own worker and its own limit.
// A shard takes every PHASE_SWEEP_SHARDS-th selected case, not every n-th model: the cost sits in a few large models, and
// this spreads the cases of each model over the shards.
import { existsSync } from 'node:fs';
import path from 'node:path';
import { beforeAll, describe, expect, it } from 'vitest';
import { CycleBreakingStrategy } from '../../src/alg/layered/options/CycleBreakingStrategy.js';
import { LayeringStrategy } from '../../src/alg/layered/options/LayeringStrategy.js';
import { LayoutMetaDataService } from '../../src/core/data/LayoutMetaDataService.js';
import { phaseDump, importDumpOf } from './layered-phase-replay-dump.js';
import { runPrefix } from './layered-phase-replay-ops.js';
import {
  isThrows,
  phaseHash,
  isOk,
  readSweep,
  STATUS_REFUSED,
  STATUS_TIMEOUT,
  sweepRow,
  type SweepLine,
  type SweepOk,
  type SweepThrows,
} from './layered-phase-sweep.js';
import { STRICT_LAYERING_PHASE_FACTORIES } from './layered-replay-factories.js';
import { repoRoot, resolveModelsDir } from '../corpus/corpus.js';

const SWEEP_DIR_ENV = 'PHASE_SWEEP_DIR';
const SWEEP_DIR = process.env[SWEEP_DIR_ENV] ?? path.join(repoRoot(), 'test', 'corpus', '.phase-sweep');
const RESULTS_FILE = path.join(SWEEP_DIR, 'results.jsonl');
const SWEEP_SCRIPT = 'tools/oracle/phase-sweep.sh';
const SWEEP_TIMEOUT_MS = 900_000;
const MODEL_SEPARATOR = '/';
/**
 * The number of shards, and so of `test/corpus/phase-sweep-<n>.test.ts` files. To change it, set the constant, then add or
 * delete files until there is one for each number, the same as the others but for its number;
 * `layered-phase-sweep-shard.test.ts` fails until they agree. Its literal shards and the times in
 * `docs/architecture/alg-layered.md` change with the count.
 */
export const PHASE_SWEEP_SHARDS = 4;

const models = resolveModelsDir();
const skipReason =
  'skip' in models
    ? models.skip
    : existsSync(RESULTS_FILE)
      ? undefined
      : `no oracle sweep at ${SWEEP_DIR}; run ${SWEEP_SCRIPT}`;

/**
 * The sampling rule that keeps the sweep short: with stride N, a case runs when (model index + strategy index) % N === 0,
 * where the model index counts the sweep's models in file (sorted) order and the strategy index is the strategy's position
 * in its enum (`CycleBreakingStrategy` for P1, `LayeringStrategy` for P2). Every strategy is covered by every N-th model,
 * and every model by 1/N of the strategies. PHASE_SWEEP_STRIDE=1 runs every case. On 12 cores the shards together take
 * about 1 minute at stride 2 and 2 minutes at stride 1; in the coverage gate each takes about 3 minutes at stride 2.
 */
const STRIDE_ENV = 'PHASE_SWEEP_STRIDE';
const DEFAULT_STRIDE = 2;
const STAGE_CYCLE = 'P1';

function strategyIndex(line: SweepLine): number {
  const parts = line.id.split(MODEL_SEPARATOR);
  const strategy = parts[parts.length - 1] as string;
  const names = (parts[parts.length - 2] === STAGE_CYCLE ? CycleBreakingStrategy : LayeringStrategy).values();
  return names.findIndex((value) => value.name() === strategy);
}

/** The stride of PHASE_SWEEP_STRIDE, a positive integer: an empty, zero or text value would select no case, and so pass. */
export function sweepStride(value: string | undefined): number {
  const stride = Number(value ?? DEFAULT_STRIDE);
  if (!Number.isInteger(stride) || stride < 1) {
    throw new Error(`${STRIDE_ENV} must be a positive integer, not "${String(value)}"`);
  }
  return stride;
}

/** The ok and throws lines the stride rule selects, in file order. */
export function selectCases(lines: readonly SweepLine[], stride: number): (SweepOk | SweepThrows)[] {
  const cases = lines.filter((line) => isOk(line) || isThrows(line));
  const modelIndex = new Map<string, number>();
  cases.forEach((line) => {
    if (!modelIndex.has(line.model)) {
      modelIndex.set(line.model, modelIndex.size);
    }
  });
  return cases.filter((line) => ((modelIndex.get(line.model) as number) + strategyIndex(line)) % stride === 0);
}

/** Every PHASE_SWEEP_SHARDS-th case, from the 1-based shard number on. */
export function shardCases<T>(cases: readonly T[], shard: number): T[] {
  if (!Number.isInteger(shard) || shard < 1 || shard > PHASE_SWEEP_SHARDS) {
    throw new Error(`no shard ${String(shard)}: the phase sweep has shards 1 to ${String(PHASE_SWEEP_SHARDS)}`);
  }
  return cases.filter((_, index) => index % PHASE_SWEEP_SHARDS === shard - 1);
}

/** The hash of the port's canonical dump of an ok case, replaying the prefix and options the oracle ran. */
function portHash(line: SweepOk, modelsDir: string): string {
  const graph = runPrefix(sweepRow(line, modelsDir), STRICT_LAYERING_PHASE_FACTORIES);
  return phaseHash(phaseDump(graph, importDumpOf(graph)));
}

/** Verdict on a case the oracle threw on: undefined when the port throws an error of the recorded simple class name. */
function throwsVerdict(line: SweepThrows, modelsDir: string): string | undefined {
  if (line.prefix === null) {
    return undefined;
  }
  try {
    runPrefix(sweepRow({ ...line, prefix: line.prefix }, modelsDir), STRICT_LAYERING_PHASE_FACTORIES);
  } catch (error) {
    const name = error instanceof Error ? error.constructor.name : typeof error;
    return name === line.class ? undefined : `${line.id} oracle threw ${line.class}, port threw ${name}`;
  }
  return `${line.id} oracle threw ${line.class}, port did not throw`;
}

/** Verdict on one case: undefined when the port does what the oracle did. */
export function verdictOf(line: SweepOk | SweepThrows, modelsDir: string): string | undefined {
  if (isThrows(line)) {
    return throwsVerdict(line, modelsDir);
  }
  const actual = portHash(line, modelsDir);
  return actual === line.sha256 ? undefined : `${line.id} oracle ${line.sha256} port ${actual}`;
}

/** The log line of a shard; `cases`, `refused` and `timeout` count the whole file, the others the shard. */
export function shardSummary(
  shard: number,
  stride: number,
  lines: readonly SweepLine[],
  cases: readonly SweepLine[],
  mismatches: number,
): string {
  const count = (status: string): number => lines.filter((l) => 'status' in l && l.status === status).length;
  return (
    `phase sweep: shard=${String(shard)}/${String(PHASE_SWEEP_SHARDS)} cases=${String(lines.length)} ` +
    `checked=${String(cases.length)} mismatches=${String(mismatches)} ` +
    `throws-checked=${String(cases.filter(isThrows).length)} stride=${String(stride)} ` +
    `refused=${String(count(STATUS_REFUSED))} timeout=${String(count(STATUS_TIMEOUT))}`
  );
}

/** Declares the test of one shard (1-based); each `test/corpus/phase-sweep-<n>.test.ts` calls it with its number. */
export function describePhaseSweepShard(shard: number): void {
  describe(`layered phase sweep vs the oracle, shard ${String(shard)} of ${String(PHASE_SWEEP_SHARDS)}`, () => {
    if (skipReason !== undefined) {
      it.skip(`skipped: ${skipReason}`, () => undefined);
      return;
    }
    const dir = (models as { dir: string }).dir;
    beforeAll(() => {
      LayoutMetaDataService.unload();
      LayoutMetaDataService.getInstance();
    });

    it(
      'every case matches the oracle',
      () => {
        const lines: SweepLine[] = readSweep(RESULTS_FILE);
        const stride = sweepStride(process.env[STRIDE_ENV]);
        const selected = selectCases(lines, stride);
        expect(selected.length, `cases selected from ${RESULTS_FILE}`).toBeGreaterThan(0);
        const cases = shardCases(selected, shard);
        const mismatches = cases.map((line) => verdictOf(line, dir)).filter((verdict) => verdict !== undefined);
        console.log(shardSummary(shard, stride, lines, cases, mismatches.length));
        expect(mismatches.join('\n')).toBe('');
      },
      SWEEP_TIMEOUT_MS,
    );
  });
}
