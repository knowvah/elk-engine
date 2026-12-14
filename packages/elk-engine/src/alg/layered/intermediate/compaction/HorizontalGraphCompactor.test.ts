// SPDX-License-Identifier: EPL-2.0
// Oracle rows of HorizontalGraphCompactor (mission 7g, T7): every `scenarios/HorizontalGraphCompactor/*` row and every
// `models/*/HORIZONTAL_COMPACTOR/*` row, replayed with every processor built by its enum arm, plus the W6 reversal
// twins of the identity hashed containers whose iteration order is observable.
import { execFileSync } from 'node:child_process';
import { join } from 'node:path';
import { beforeAll, describe, expect, it } from 'vitest';
import { repoRoot } from '../../../../../test/corpus/corpus.js';
import { registerTwinHook, unregisterTwinHook } from '../../../../../test/helpers/layered-loops-replay-ops.js';
import {
  loadLoopsRows,
  replayLoopsRow,
  rowsByClass,
  rowsByLastPrefixEntry,
  type LoopsRow,
} from '../../../../../test/helpers/layered-loops-replay-rows.js';
import type { IElkProgressMonitor } from '../../../../core/util/IElkProgressMonitor.js';
import type { LGraph } from '../../graph/LGraph.js';
import { LayoutMetaDataService } from '../../../../core/data/LayoutMetaDataService.js';
import { HorizontalGraphCompactor } from './HorizontalGraphCompactor.js';
import { LGraphToCGraphTransformer } from './LGraphToCGraphTransformer.js';

const SCENARIO_CLASS = 'scenarios/HorizontalGraphCompactor';
const COMPACTOR_ARM = 'HORIZONTAL_COMPACTOR';
const SPAWN_TIMEOUT_MS = 60_000;
const TWIN_TRANSFORMER_MAPS = 'T7-twin-transformer-maps';

const allRows = (): readonly LoopsRow[] => loadLoopsRows();
const compactorRows: readonly LoopsRow[] = [
  ...rowsByClass(SCENARIO_CLASS, allRows()),
  ...rowsByLastPrefixEntry(COMPACTOR_ARM, allRows()).filter((row) => row.id.startsWith('models/')),
];

// ------------------------------------------------------------------------------------------------------------
// W6 twins

/** A `Map` whose key and entry iteration runs in reverse insertion order (lookups are unchanged). */
class ReversedIterationMap<K, V> extends Map<K, V> {
  override keys(): MapIterator<K> {
    return [...super.keys()].reverse().values() as MapIterator<K>;
  }

  override entries(): MapIterator<[K, V]> {
    return [...super.entries()].reverse().values() as MapIterator<[K, V]>;
  }
}

type ProcessFn = (graph: LGraph, monitor: IElkProgressMonitor) => void;
type TransformerPrivates = {
  nodesMap: Map<unknown, unknown>;
  verticalSegmentsMap: Map<unknown, unknown>;
  commentOffsets: Map<unknown, unknown>;
};

/** Runs `original` with `LGraphToCGraphTransformer.transform` installing reverse-iterating maps (nodesMap, verticalSegmentsMap, commentOffsets). */
function withReversedTransformerMaps(original: ProcessFn): ProcessFn {
  return function (this: unknown, graph: LGraph, monitor: IElkProgressMonitor): void {
    const prototype = LGraphToCGraphTransformer.prototype as unknown as { transform: (...args: unknown[]) => unknown };
    const transform = prototype.transform;
    prototype.transform = function (this: TransformerPrivates, ...args: unknown[]): unknown {
      this.nodesMap = new ReversedIterationMap();
      this.verticalSegmentsMap = new ReversedIterationMap();
      this.commentOffsets = new ReversedIterationMap();
      return transform.apply(this, args);
    };
    try {
      original.call(this, graph, monitor);
    } finally {
      prototype.transform = transform;
    }
  };
}

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
  registerTwinHook({
    name: TWIN_TRANSFORMER_MAPS,
    target: HorizontalGraphCompactor,
    wrap: withReversedTransformerMaps,
  });
  return () => {
    unregisterTwinHook(TWIN_TRANSFORMER_MAPS);
  };
});

describe('the rows of HorizontalGraphCompactor', () => {
  it('holds the 69 scenario rows and the 59 models rows', () => {
    expect(rowsByClass(SCENARIO_CLASS, allRows()).length).toBe(69);
    expect(compactorRows.length).toBe(128);
  });
});

describe('HorizontalGraphCompactor (oracle rows)', () => {
  for (const row of compactorRows) {
    it(`replays ${row.id}`, () => {
      expect(replayLoopsRow(row)).toEqual([]);
    });
  }
});

describe('HorizontalGraphCompactor (W6 reversal twins)', () => {
  for (const row of compactorRows) {
    it(`replays ${row.id} with the transformer maps iterated in reverse`, () => {
      expect(replayLoopsRow(row, { twins: [TWIN_TRANSFORMER_MAPS] })).toEqual([]);
    });
  }
});

describe('the modules load in a fresh process (F10)', () => {
  it.each([
    'VerticalSegment',
    'CNodeOrigins',
    'EdgeAwareScanlineConstraintCalculation',
    'HorizontalGraphCompactor',
    'NetworkSimplexCompaction',
    'LGraphToCGraphTransformer',
    'LGraphToCGraphTransformerOrthogonal',
    'LGraphToCGraphTransformerSplines',
  ])(
    '%s',
    (name) => {
      const script = `import(${JSON.stringify(join(repoRoot(), 'src/alg/layered/intermediate/compaction', `${name}.ts`))})`;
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

describe('NetworkSimplexCompaction on a comment box under EDGE_LENGTH (Java NetworkSimplexCompaction.java:250)', () => {
  it('throws where the Java throws its NullPointerException: reading cGroup of the missing target CNode', () => {
    // The oracle could not record these graphs (the Java throws), so the row is a recorded comment-box graph with only the
    // strategy changed; the expectation is the Java statement `nNodes[target.cGroup.id]` with a null `target`.
    const row = rowsByClass(SCENARIO_CLASS, allRows()).find((candidate) => candidate.id.includes('/comments-'))!;
    const input = structuredClone(row.input) as unknown as { elk: { layoutOptions: Record<string, string> } };
    input.elk.layoutOptions['postCompaction.strategy'] = 'EDGE_LENGTH';
    let thrown: unknown = null;
    try {
      replayLoopsRow({ ...row, input: input as unknown as LoopsRow['input'] });
    } catch (error) {
      thrown = error;
    }
    expect(thrown).toBeInstanceOf(TypeError);
    expect(String((thrown as TypeError).message)).toContain("reading 'cGroup'");
    expect(String((thrown as TypeError).stack).split('\n')[1]).toContain(
      'NetworkSimplexCompaction.addEdgeConstraintsOf',
    );
  });
});
