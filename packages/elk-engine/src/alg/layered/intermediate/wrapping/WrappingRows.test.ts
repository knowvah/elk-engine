// SPDX-License-Identifier: EPL-2.0
// Oracle rows of the four wrapping processors (mission 7g, T11): every `scenarios/<Class>/*` row and every
// `models/*/<ARM>/*` row of BreakingPointInserter, BreakingPointProcessor, BreakingPointRemover and
// SingleEdgeGraphWrapper, replayed with every processor built by its enum arm. The recorder's `breakingPoint.info`
// encoding is installed by test/helpers/layered-loops-replay-wrapping.ts.
import { execFileSync } from 'node:child_process';
import { join } from 'node:path';
import { describe, expect, it } from 'vitest';
import { repoRoot } from '../../../../../test/corpus/corpus.js';
import {
  loadLoopsRows,
  replayLoopsRow,
  rowsByClass,
  rowsByLastPrefixEntry,
  type LoopsRow,
} from '../../../../../test/helpers/layered-loops-replay-rows.js';

const SPAWN_TIMEOUT_MS = 60_000;
const INSERTER_ARM = 'BREAKING_POINT_INSERTER';
const PROCESSOR_ARM = 'BREAKING_POINT_PROCESSOR';
const REMOVER_ARM = 'BREAKING_POINT_REMOVER';
const WRAPPER_ARM = 'SINGLE_EDGE_GRAPH_WRAPPER';

/** The four stops: arm, class (scenario group) and the counts the recording holds (scenarios, models). */
const STOPS = [
  { arm: INSERTER_ARM, cls: 'BreakingPointInserter' },
  { arm: PROCESSOR_ARM, cls: 'BreakingPointProcessor' },
  { arm: REMOVER_ARM, cls: 'BreakingPointRemover' },
  { arm: WRAPPER_ARM, cls: 'SingleEdgeGraphWrapper' },
] as const;

const allRows = (): readonly LoopsRow[] => loadLoopsRows();
const stopRows = (stop: (typeof STOPS)[number]): LoopsRow[] => [
  ...rowsByClass(`scenarios/${stop.cls}`, allRows()),
  ...rowsByLastPrefixEntry(stop.arm, allRows()).filter((row) => row.id.startsWith('models/')),
];

/** Recorded rows per stop: scenarios and models (the task's counts: 18 + 15, 18 + 15, 26 + 15, 26 + 10). */
const RECORDED: Readonly<Record<string, readonly [number, number]>> = {
  [INSERTER_ARM]: [18, 15],
  [PROCESSOR_ARM]: [18, 15],
  [REMOVER_ARM]: [26, 15],
  [WRAPPER_ARM]: [26, 10],
};

describe('the rows of the wrapping processors', () => {
  it.each(STOPS)('holds every recorded row of $cls', (stop) => {
    const rows = stopRows(stop);
    const [scenarios, models] = RECORDED[stop.arm]!;
    expect(rows.filter((row) => row.id.startsWith('scenarios/')).length).toBe(scenarios);
    expect(rows.filter((row) => row.id.startsWith('models/')).length).toBe(models);
  });

  it('holds 143 rows over the four stops', () => {
    expect(STOPS.flatMap(stopRows).length).toBe(143);
  });
});

for (const stop of STOPS) {
  describe(`${stop.cls} (oracle rows)`, () => {
    for (const row of stopRows(stop)) {
      it(`replays ${row.id}`, () => {
        expect(replayLoopsRow(row)).toEqual([]);
      });
    }
  });
}

// The `full/wrapping/*` rows run the whole pipeline (LayeredLayoutProvider); they prove the wrapping, validify and
// SPLINES / POLYLINE routing variants end to end.
const FULL_ROW_PREFIX = 'full/wrapping/';
const FULL_ROWS = 156;
describe('the full/wrapping rows', () => {
  const fullRows = (): LoopsRow[] => allRows().filter((row) => row.id.startsWith(FULL_ROW_PREFIX));

  it('holds the 156 recorded rows', () => {
    expect(fullRows().length).toBe(FULL_ROWS);
  });

  for (const row of fullRows()) {
    it(`replays ${row.id}`, () => {
      expect(replayLoopsRow(row)).toEqual([]);
    });
  }
});

describe('the modules load in a fresh process (F10)', () => {
  it.each([
    'BreakingPointInserter',
    'BreakingPointInserterBPInfo',
    'BreakingPointInserterCut',
    'BreakingPointProcessor',
    'BreakingPointRemover',
    'SingleEdgeGraphWrapper',
  ])(
    '%s',
    (name) => {
      const script = `import(${JSON.stringify(join(repoRoot(), 'src/alg/layered/intermediate/wrapping', `${name}.ts`))})`;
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
