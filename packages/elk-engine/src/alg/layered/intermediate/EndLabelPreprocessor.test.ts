// SPDX-License-Identifier: EPL-2.0
// Proof of EndLabelPreprocessor and EndLabelPostprocessor (mission 7f2, T6): every `layered-labels.json` row whose plan
// holds `END_LABEL_PREPROCESSOR` or `END_LABEL_POSTPROCESSOR` (the `models` stops and the `scenarios`, FX2's
// parallel-edge ones included) replayed with the plan built from the real enums. Expectations come only from the rows
// (L4, AD-13). G4: `END_LABELS` is an insertion-ordered Map, so the reversal twin runs `EndLabelPostprocessor` over
// each map in reverse order and must dump what the forward order dumps.
import { execFileSync } from 'node:child_process';
import { join } from 'node:path';
import { beforeAll, describe, expect, it } from 'vitest';
import { repoRoot } from '../../../../test/corpus/corpus.js';
import { assertionErrorOf } from '../../../../test/helpers/assertion-error-of.js';
import { compareLabels, labelsDump, type LabelsExpected } from '../../../../test/helpers/layered-labels-replay-dump.js';
import { runLabelsRow, type LabelsStepsResult } from '../../../../test/helpers/layered-labels-replay-ops.js';
import { loadLabelsRows, rowsByGroup } from '../../../../test/helpers/layered-labels-replay-rows.js';
import type { Factories } from '../../../../test/helpers/layered-phase-replay-ops.js';
import { STRICT_ROUTING_PHASE_FACTORIES } from '../../../../test/helpers/layered-replay-factories.js';
import { isStopRow, type PipelineStopRow } from '../../../../test/helpers/layered-pipeline-replay-rows.js';
import { compareRoutingFullDump } from '../../../../test/helpers/layered-routing-replay-compare.js';
import { runRoutingPrefix } from '../../../../test/helpers/layered-routing-replay-ops.js';
import type { RoutingRow } from '../../../../test/helpers/layered-routing-replay-rows.js';
import { dumpLGraph } from '../../../../test/helpers/layered-framework-replay.js';
import type { ILayoutProcessor } from '../../../core/alg/ILayoutProcessor.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import type { LGraph } from '../graph/LGraph.js';
import type { LabelCell } from '../../common/nodespacing/cellsystem/LabelCell.js';
import type { LPort } from '../graph/LPort.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { EndLabelPostprocessor } from './EndLabelPostprocessor.js';
import { EndLabelPreprocessor } from './EndLabelPreprocessor.js';

const PRE = 'END_LABEL_PREPROCESSOR';
const POST = 'END_LABEL_POSTPROCESSOR';
const PHASE_SEPARATOR = '/';
const FX2_PARALLEL = 'fx2';
const SPAWN_TIMEOUT_MS = 60_000;

/** The member names of a row's plan: the `runProcessor` steps of a step row, the plain entries of a model row's prefix. */
function planMembers(row: PipelineStopRow): readonly string[] {
  if (row.steps !== null) {
    return row.steps.filter((step) => step[0] === 'runProcessor').map((step) => String(step[1]));
  }
  return (row.prefix ?? []).filter((entry) => !entry.includes(PHASE_SEPARATOR));
}

/** Makes `EndLabelPostprocessor` visit each node's label cells in reverse order (G4's twin): the maps are rebuilt reversed. */
class ReversedEndLabelPostprocessor implements ILayoutProcessor<LGraph> {
  process(graph: LGraph, monitor: BasicProgressMonitor): void {
    for (const layer of graph.getLayers()) {
      for (const node of layer.getNodes()) {
        if (node.hasProperty(InternalProperties.END_LABELS)) {
          const entries = [...node.getProperty(InternalProperties.END_LABELS).entries()].reverse();
          node.setProperty(InternalProperties.END_LABELS, new Map<LPort, LabelCell>(entries));
        }
      }
    }
    new EndLabelPostprocessor().process(graph, monitor);
  }
}

const forward = STRICT_ROUTING_PHASE_FACTORIES;
const reversed: Factories = {
  ...forward,
  createProcessor: (name) => (name === POST ? new ReversedEndLabelPostprocessor() : forward.createProcessor(name)),
};
const components = { split: () => [], combine: () => undefined };

function replay(row: PipelineStopRow, factories: Factories): LabelsStepsResult {
  if (row.steps === null) {
    return { graph: runRoutingPrefix(row as unknown as RoutingRow, factories), components: null, terminal: null };
  }
  return runLabelsRow(row, { factories, components });
}

function dumpOf(row: PipelineStopRow, factories: Factories): { dump: LabelsExpected; full: LabelsExpected } {
  const result = replay(row, factories);
  const dump = labelsDump(result, row.expected as unknown as LabelsExpected);
  const withValues = { ...dump, dump: dumpLGraph(result.graph) } as unknown as LabelsExpected;
  return { dump, full: withValues };
}

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

const stopRows = (): PipelineStopRow[] =>
  (['models', 'scenarios'] as const).flatMap((group) => rowsByGroup(group, loadLabelsRows()).filter(isStopRow));
const members =
  (name: string) =>
  (row: PipelineStopRow): boolean =>
    planMembers(row).includes(name);
const preRows = stopRows().filter(members(PRE));
const postRows = stopRows().filter(members(POST));

describe('the rows of EndLabelPreprocessor and EndLabelPostprocessor', () => {
  it('finds the recorded rows', () => {
    // 29 model stops at each arm plus the scenario rows; the scenarios also run each arm's plan to its own stop
    expect(preRows.length).toBeGreaterThan(0);
    expect(postRows.length).toBeGreaterThan(0);
    expect(postRows.some((row) => row.id.includes(`/${FX2_PARALLEL}/`))).toBe(true);
  });
});

describe('EndLabelPreprocessor (oracle rows)', () => {
  for (const row of preRows) {
    it(`replays ${row.id}`, () => {
      const { dump, full } = dumpOf(row, forward);
      expect(compareLabels(dump, row.expected as unknown as LabelsExpected)).toEqual([]);
      if (row.expected.dump !== undefined) {
        expect(compareRoutingFullDump(full as never, row.expected)).toEqual([]);
      }
    });
  }
});

describe('EndLabelPreprocessor under -ea', () => {
  // `labelStacking_down_up.elkt` has nine edge labels and no label size; the oracle with `JAVA_TOOL_OPTIONS=-ea` throws
  // at `EndLabelPreprocessor.removeLabelOverlaps` (:377) on it (issue #112, row 32). The row's replay runs its
  // `END_LABEL_PREPROCESSOR` entry with assertions off (`withEndLabelRule` in `runRoutingPrefix`, #127, #138), so only
  // this test, which runs the preprocessor under `assertionErrorOf`, runs it with them on.
  const UNSIZED_END_LABEL_ROW = `models/edge_label_placement-labelStacking_down_up/root/${PRE}/default`;

  it('throws AssertionError for the empty cell of an end label without a size (EndLabelPreprocessor.java:377)', () => {
    const row = preRows.find((candidate) => candidate.id === UNSIZED_END_LABEL_ROW)!;
    let preprocessorRuns = 0;
    const underEa: Factories = {
      ...forward,
      createProcessor: (name) =>
        name === PRE
          ? {
              process: (graph, monitor): void => {
                preprocessorRuns += 1;
                throw assertionErrorOf(() => new EndLabelPreprocessor().process(graph, monitor));
              },
            }
          : forward.createProcessor(name),
    };
    const error = assertionErrorOf(() => replay(row, underEa));
    expect(error.message).toBe('');
    expect(error.stack).toContain('removeLabelOverlaps');
    expect(preprocessorRuns).toBe(1);
  });
});

describe('EndLabelPostprocessor (oracle rows, forward and reversed label cell order)', () => {
  for (const row of postRows) {
    it(`replays ${row.id} in both orders`, () => {
      const forwardDump = dumpOf(row, forward);
      expect(compareLabels(forwardDump.dump, row.expected as unknown as LabelsExpected)).toEqual([]);
      const reversedDump = dumpOf(row, reversed);
      expect(reversedDump.dump).toEqual(forwardDump.dump);
      expect(reversedDump.full).toEqual(forwardDump.full);
      if (row.expected.dump !== undefined) {
        expect(compareRoutingFullDump(forwardDump.full as never, row.expected)).toEqual([]);
      }
    });
  }
});

describe('the modules load in a fresh process (F10)', () => {
  it.each(['EndLabelPreprocessor', 'EndLabelPreprocessorPlacement', 'EndLabelPostprocessor'])(
    '%s',
    (name) => {
      const script = `import(${JSON.stringify(join(repoRoot(), 'src/alg/layered/intermediate', `${name}.ts`))})`;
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
