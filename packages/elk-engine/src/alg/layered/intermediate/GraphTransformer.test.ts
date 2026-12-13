// SPDX-License-Identifier: EPL-2.0
// Proof of GraphTransformer (mission 7f, T5): the `scenarios/GraphTransformer/*` rows and every `models/*/DIRECTION_*`
// row of test/golden/refs/java/layered-pipeline.json, replayed with the real enums building the plan:
// `DIRECTION_PREPROCESSOR` runs `TO_INPUT_DIRECTION` (sic) and `DIRECTION_POSTPROCESSOR` `TO_INTERNAL_LTR` (sic), as
// the Java `IntermediateProcessorStrategy.create()` (`:211-215`) has them. Expectations come only from the rows and the
// Java (L4, AD-13, F16).
import { beforeAll, describe, expect, it } from 'vitest';
// the enum first: tests enter through it, never through the class (E1/F10, module cycle)
import { IntermediateProcessorStrategy } from './IntermediateProcessorStrategy.js';
import { repoRoot } from '../../../../test/corpus/corpus.js';
import { importRow } from '../../../../test/helpers/layered-phase-replay-rows.js';
import { STRICT_ROUTING_PHASE_FACTORIES } from '../../../../test/helpers/layered-replay-factories.js';
import { compareRouting, compareRoutingFullDump } from '../../../../test/helpers/layered-routing-replay-compare.js';
import { routingDump } from '../../../../test/helpers/layered-routing-replay-dump.js';
import { runRoutingPrefix, runRoutingSteps } from '../../../../test/helpers/layered-routing-replay-ops.js';
import {
  loadPipelineRows,
  isStopRow,
  type PipelineStopRow,
} from '../../../../test/helpers/layered-pipeline-replay-rows.js';
import { dumpLGraph } from '../../../../test/helpers/layered-framework-replay.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import { LGraph } from '../graph/LGraph.js';
import { GraphTransformer } from './GraphTransformer.js';
import { Mode } from './GraphTransformerMode.js';

const PIPELINE_FILE = `${repoRoot()}/test/golden/refs/java/layered-pipeline.json`;
const DIRECTION_PREPROCESSOR = 'DIRECTION_PREPROCESSOR';
const DIRECTION_POSTPROCESSOR = 'DIRECTION_POSTPROCESSOR';
const SCENARIO_PREFIX = 'scenarios/GraphTransformer/';
const MODEL_STOP = /\/DIRECTION_(PRE|POST)PROCESSOR\//;

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

const all: PipelineStopRow[] = loadPipelineRows(PIPELINE_FILE).filter(isStopRow);
const scenarios = all.filter((row) => row.id.startsWith(SCENARIO_PREFIX));
const modelRows = all.filter((row) => row.group === 'models' && MODEL_STOP.test(row.id));

function replay(row: PipelineStopRow): LGraph {
  return row.steps === null
    ? runRoutingPrefix(row, STRICT_ROUTING_PHASE_FACTORIES)
    : runRoutingSteps(row, STRICT_ROUTING_PHASE_FACTORIES);
}

function check(row: PipelineStopRow): void {
  const graph = replay(row);
  const actual = routingDump(graph, importRow(row).importDump);
  expect(compareRouting(actual, row.expected)).toEqual([]);
  if (row.expected.dump !== undefined) {
    expect(compareRoutingFullDump({ ...actual, dump: dumpLGraph(graph) }, row.expected)).toEqual([]);
  }
}

describe('GraphTransformer (oracle rows)', () => {
  it('finds the recorded rows', () => {
    expect({ scenarios: scenarios.length, models: modelRows.length }).toEqual({ scenarios: 30, models: 606 });
  });

  for (const row of [...scenarios, ...modelRows]) {
    it(`replays ${row.id}`, () => {
      check(row);
    });
  }
});

describe('GraphTransformer (the rows are not vacuous)', () => {
  it.each(['LEFT', 'DOWN', 'UP'])(
    'the %s state without the transformer differs from the recorded state after it',
    (side) => {
      const row = scenarios.find((r) => r.id === `${SCENARIO_PREFIX}${side}/long-edges/pre`)!;
      const steps = row.steps!.filter(
        ([op, arg]) => op !== 'dump' && !(op === 'runProcessor' && arg === DIRECTION_PREPROCESSOR),
      );
      const before = routingDump(
        runRoutingSteps({ ...row, steps }, STRICT_ROUTING_PHASE_FACTORIES),
        importRow(row).importDump,
      );
      expect(compareRouting(before, row.expected).length).toBeGreaterThan(0);
    },
  );
});

describe('GraphTransformer.Mode (Java enum order, `GraphTransformer.java:52-57`)', () => {
  it('lists TO_INTERNAL_LTR then TO_INPUT_DIRECTION, and prints the name', () => {
    expect(Mode.values().map((m) => m.toString())).toEqual(['TO_INTERNAL_LTR', 'TO_INPUT_DIRECTION']);
    expect(Mode.valueOf('TO_INPUT_DIRECTION')).toBe(Mode.TO_INPUT_DIRECTION);
    expect(Mode.TO_INPUT_DIRECTION.ordinal()).toBe(1);
    expect(Mode.TO_INTERNAL_LTR.compareTo(Mode.TO_INPUT_DIRECTION)).toBeLessThan(0);
    expect(() => Mode.valueOf('NOPE')).toThrow('GraphTransformer.Mode.NOPE');
  });

  // FX4 (user): replaces the temporary "the arm throws until T8". Java literals, IntermediateProcessorStrategy.java:211-215;
  // the mode is private, and `process` names it in the monitor's task (GraphTransformer.java:73).
  it.each([
    [DIRECTION_PREPROCESSOR, 'Graph transformation (TO_INPUT_DIRECTION)'],
    [DIRECTION_POSTPROCESSOR, 'Graph transformation (TO_INTERNAL_LTR)'],
  ])('%s creates a GraphTransformer with the Java mode', (name, task) => {
    const created = IntermediateProcessorStrategy.valueOf(name).create();
    expect(created).toBeInstanceOf(GraphTransformer);
    const monitor = new BasicProgressMonitor();
    created.process(new LGraph(), monitor);
    expect(monitor.getTaskName()).toBe(task);
  });
});
