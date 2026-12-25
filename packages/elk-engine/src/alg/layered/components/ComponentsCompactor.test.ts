// SPDX-License-Identifier: EPL-2.0
// Oracle rows of ComponentsCompactor (mission 7g, T12): every `scenarios/ComponentsCompactor/*` row, every
// `full/components-compaction/*` row and the converted `ticket-213_componentsCompaction` row, replayed through the real
// enum (the three placers construct the compactor under `compaction.connectedComponents`), plus the W6 reversal twin of
// the identity-hashed edge sets of the external extensions.
import { execFileSync } from 'node:child_process';
import { join } from 'node:path';
import { beforeAll, describe, expect, it } from 'vitest';
import { repoRoot } from '../../../../test/corpus/corpus.js';
import {
  loadLoopsRows,
  replayLoopsRow,
  rowsByClass,
  type LoopsRow,
} from '../../../../test/helpers/layered-loops-replay-rows.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException.js';
import { LEdge } from '../graph/LEdge.js';
import { LNode } from '../graph/LNode.js';
import { LPort } from '../graph/LPort.js';
import { ComponentsCompactor } from './ComponentsCompactor.js';
import { ComponentsCompactorInternalExternalExtension } from './ComponentsCompactorInternalExternalExtension.js';
import type { ComponentsCompactorInternalUnionExternalExtension } from './ComponentsCompactorInternalUnionExternalExtension.js';

const SCENARIO_CLASS = 'scenarios/ComponentsCompactor';
const FULL_PREFIX = 'full/components-compaction/';
const CONVERTED_ROW = 'full/converted/labels/ticket-213_componentsCompaction';
const SPAWN_TIMEOUT_MS = 60_000;
const allRows = (): readonly LoopsRow[] => loadLoopsRows();
const scenarioRows = (): LoopsRow[] => rowsByClass(SCENARIO_CLASS, allRows());
const fullRows = (): LoopsRow[] =>
  allRows().filter((row) => row.id.startsWith(FULL_PREFIX) || row.id === CONVERTED_ROW);
const compactorRows: readonly LoopsRow[] = [...scenarioRows(), ...fullRows()];

// ------------------------------------------------------------------------------------------------------------
// W6 twin: `externalExtensions` (`HashMultimap<Direction, LEdge>`, Java :236) and the union extension's `edges`
// (`Sets.newHashSet`, :317/:691) are identity-keyed and iterated (`getExternalEdges`); the twin reverses the edge set of
// every union extension right after `transformLGraph` built it.

interface TwinStats {
  sets: number;
  multiEdgeSets: number;
}

type TransformLGraph = (graph: unknown) => { getExternalExtensions(): unknown[] };

function withReversedEdgeSets<T>(stats: TwinStats, body: () => T): T {
  const prototype = ComponentsCompactor.prototype as unknown as { transformLGraph: TransformLGraph };
  const original = prototype.transformLGraph;
  prototype.transformLGraph = function (this: unknown, graph: unknown) {
    const component = original.call(this, graph);
    for (const extension of component.getExternalExtensions() as ComponentsCompactorInternalUnionExternalExtension[]) {
      stats.sets++;
      stats.multiEdgeSets += extension.edges.size > 1 ? 1 : 0;
      extension.edges = new Set([...extension.edges].reverse());
    }
    return component;
  };
  try {
    return body();
  } finally {
    prototype.transformLGraph = original;
  }
}

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

describe('the rows of ComponentsCompactor', () => {
  it('holds 110 rows (30 scenarios, 79 full, 1 converted)', () => {
    expect(scenarioRows().length).toBe(30);
    expect(fullRows().filter((row) => row.id.startsWith(FULL_PREFIX)).length).toBe(79);
    expect(fullRows().filter((row) => row.id === CONVERTED_ROW).length).toBe(1);
    expect(compactorRows.length).toBe(110);
  });
});

describe('ComponentsCompactor (oracle rows)', () => {
  for (const row of compactorRows) {
    it(`replays ${row.id}`, () => {
      expect(replayLoopsRow(row)).toEqual([]);
    });
  }
});

describe('ComponentsCompactor (W6 reversal twin of the external extensions edge sets)', () => {
  const stats: TwinStats = { sets: 0, multiEdgeSets: 0 };
  for (const row of compactorRows) {
    it(`replays ${row.id} with the edge sets iterated in reverse`, () => {
      expect(withReversedEdgeSets(stats, () => replayLoopsRow(row))).toEqual([]);
    });
  }

  it('reached union extensions, some of them with more than one edge', () => {
    expect(stats.sets).toBeGreaterThan(0);
    expect(stats.multiEdgeSets).toBeGreaterThan(0);
  });
});

describe('ComponentsCompactorInternalExternalExtension', () => {
  it('rejects an edge that touches no external port dummy (Java :758)', () => {
    const edge = new LEdge();
    const source = new LPort();
    source.setNode(new LNode(null));
    const target = new LPort();
    target.setNode(new LNode(null));
    edge.setSource(source);
    edge.setTarget(target);
    expect(() => new ComponentsCompactorInternalExternalExtension(edge)).toThrow(IllegalArgumentException);
    expect(() => new ComponentsCompactorInternalExternalExtension(edge)).toThrow(/is not an external edge\.$/);
  });
});

describe('the modules load in a fresh process (F10)', () => {
  it.each([
    'ComponentsCompactor',
    'ComponentsCompactorHullpoints',
    'ComponentsCompactorInternalComponent',
    'ComponentsCompactorInternalConnectedComponents',
    'ComponentsCompactorInternalExternalExtension',
    'ComponentsCompactorInternalUnionExternalExtension',
    'ComponentsCompactorOuterSegments',
    'ComponentsCompactorPortSides',
    'ComponentsCompactorSegments',
  ])(
    '%s',
    (name) => {
      const script = `import(${JSON.stringify(join(repoRoot(), 'src/alg/layered/components', `${name}.ts`))})`;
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
