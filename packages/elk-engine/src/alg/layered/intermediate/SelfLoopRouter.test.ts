// SPDX-License-Identifier: EPL-2.0
// Proof of SelfLoopRouter and the four routers (mission 7g, T13): every `scenarios/SelfLoopRouter/*` row and every
// `models/*/SELF_LOOP_ROUTER/*` row of test/golden/refs/java/layered-loops.json, replayed with every processor built by
// its enum arm. A row passes when `replayLoopsRow` reports no mismatch (numbers within 1e-6, everything else exactly),
// `expected.selfLoops` included. W6 twin: `SelfHyperLoop.getSLEdges()` (a Java `HashSet`) iterated in reverse inside
// the router. Expectations come only from the rows (L4).
import { execFileSync } from 'node:child_process';
import { join } from 'node:path';
import { beforeAll, describe, expect, it } from 'vitest';
import { repoRoot } from '../../../../test/corpus/corpus.js';
import { registerTwinHook, unregisterTwinHook } from '../../../../test/helpers/layered-loops-replay-ops.js';
import { loadLoopsRows, replayLoopsRow, type LoopsRow } from '../../../../test/helpers/layered-loops-replay-rows.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import type { IElkProgressMonitor } from '../../../core/util/IElkProgressMonitor.js';
import type { LGraph } from '../graph/LGraph.js';
import { SelfHyperLoop } from './loops/SelfHyperLoop.js';
import { SelfLoopRouter } from './SelfLoopRouter.js';

const STOP = 'SELF_LOOP_ROUTER';
const SCENARIO_PREFIX = 'scenarios/SelfLoopRouter/';
const STOP_SEGMENT_FROM_END = 2;
const SPAWN_TIMEOUT_MS = 60_000;
const TWIN_SL_EDGES = 'T13-twin-slEdges-router';

/** The `models` rows end `.../<stop>/<variant>`. */
const isStopRow = (row: LoopsRow): boolean =>
  row.group === 'models' && row.id.split('/').at(-STOP_SEGMENT_FROM_END) === STOP;

const allRows = (): readonly LoopsRow[] => loadLoopsRows();
const scenarios = allRows().filter((row) => row.id.startsWith(SCENARIO_PREFIX));
const models = allRows().filter(isStopRow);

// ------------------------------------------------------------------------------------------------------------
// W6 twin

type ProcessFn = (graph: LGraph, monitor: IElkProgressMonitor) => void;

/** `original` run with `getSLEdges()` returning a reversed copy of the loop's edge set. */
function withReversedSLEdges(original: ProcessFn): ProcessFn {
  return function (this: unknown, graph: LGraph, monitor: IElkProgressMonitor): void {
    const prototype = SelfHyperLoop.prototype as unknown as { getSLEdges: () => Set<unknown> };
    const getSLEdges = prototype.getSLEdges;
    prototype.getSLEdges = function (this: SelfHyperLoop): Set<unknown> {
      return new Set([...getSLEdges.call(this)].reverse());
    };
    try {
      original.call(this, graph, monitor);
    } finally {
      prototype.getSLEdges = getSLEdges;
    }
  };
}

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
  registerTwinHook({ name: TWIN_SL_EDGES, target: SelfLoopRouter, wrap: withReversedSLEdges });
  return () => {
    unregisterTwinHook(TWIN_SL_EDGES);
  };
});

const replay = (row: LoopsRow, twins: readonly string[] = []) => replayLoopsRow(row, { twins });

describe('the rows of SelfLoopRouter', () => {
  it('finds 83 scenario rows and 42 models rows', () => {
    expect(scenarios.length).toBe(83);
    expect(models.length).toBe(42);
  });

  describe('scenario rows', () => {
    it.each(scenarios.map((row) => [row.id, row] as const))('%s', (_id, row) => {
      expect(replay(row)).toEqual([]);
    });
  });

  describe('models rows', () => {
    it.each(models.map((row) => [row.id, row] as const))('%s', (_id, row) => {
      expect(replay(row)).toEqual([]);
    });
  });

  describe('W6 twin: getSLEdges() iterated in reverse', () => {
    it.each([...scenarios, ...models].map((row) => [row.id, row] as const))('%s', (_id, row) => {
      expect(replay(row, [TWIN_SL_EDGES])).toEqual([]);
    });
  });
});

describe('the modules load in a fresh process (F10)', () => {
  it.each([
    'intermediate/SelfLoopRouter',
    'intermediate/SelfLoopPostProcessor',
    'intermediate/loops/routing/AbstractSelfLoopRouter',
    // Not `OrthogonalSelfLoopRouter` or `PolylineSelfLoopRouter`: once the enum creates `SelfLoopRouter`, a process
    // entering at the base class meets `SplineSelfLoopRouter extends OrthogonalSelfLoopRouter` before the base has
    // evaluated (7b decision E1, part 3; `test/architecture/layered-entry-points.fitness.test.ts`).
    'intermediate/loops/routing/SplineSelfLoopRouter',
  ])(
    '%s',
    (name) => {
      const script = `import(${JSON.stringify(join(repoRoot(), 'src/alg/layered', `${name}.ts`))})`;
      let stderr = '';
      try {
        execFileSync(process.execPath, ['--import', 'tsx', '-e', script], {
          cwd: repoRoot(),
          stdio: ['ignore', 'ignore', 'pipe'],
          timeout: SPAWN_TIMEOUT_MS,
        });
      } catch (error) {
        stderr = String((error as { stderr?: Buffer | string }).stderr ?? error);
      }
      expect(stderr).toBe('');
    },
    SPAWN_TIMEOUT_MS,
  );
});
