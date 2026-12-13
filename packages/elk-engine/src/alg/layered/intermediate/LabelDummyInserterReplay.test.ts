// SPDX-License-Identifier: EPL-2.0
// Test support shared by the LabelDummyInserter, LabelDummyRemover and LabelDummySwitcher row proofs (mission 7f2,
// T4a): the replay of one labels row with the plan built from the real enums, and the factories with one processor
// replaced. It is a `.test.ts` file because it imports test helpers (the bundle-boundary fitness test exempts only that
// suffix from the import rule).
import { describe, expect, it } from 'vitest';
import { compareLabels, labelsDump, type LabelsExpected } from '../../../../test/helpers/layered-labels-replay-dump.js';
import {
  runLabelsRow,
  type LabelsEnvironment,
  type LabelsStepsResult,
} from '../../../../test/helpers/layered-labels-replay-ops.js';
import type { Factories } from '../../../../test/helpers/layered-phase-replay-ops.js';
import type { PipelineStopRow } from '../../../../test/helpers/layered-pipeline-replay-rows.js';
import { STRICT_ROUTING_PHASE_FACTORIES } from '../../../../test/helpers/layered-replay-factories.js';
import { runRoutingPrefix } from '../../../../test/helpers/layered-routing-replay-ops.js';
import type { ILayoutProcessor } from '../../../core/alg/ILayoutProcessor.js';
import type { LGraph } from '../graph/LGraph.js';
import { LabelDummyInserter } from './LabelDummyInserter.js';
import { LabelDummyRemover } from './LabelDummyRemover.js';

const environmentOf = (using: Factories): LabelsEnvironment => ({
  factories: using,
  components: {
    split: () => {
      throw new Error('a label dummy row has no components op');
    },
    combine: () => {
      throw new Error('a label dummy row has no components op');
    },
  },
});

function resultOf(row: PipelineStopRow, using: Factories): LabelsStepsResult {
  if (row.steps !== null) {
    return runLabelsRow(row, environmentOf(using));
  }
  return { graph: runRoutingPrefix(row, using), components: null, terminal: null };
}

/** Replays one row with the factories `using` and returns the labels dump of the result. */
function replayedDump(row: PipelineStopRow, using: Factories): LabelsExpected {
  return labelsDump(resultOf(row, using), row.expected as unknown as LabelsExpected);
}

/** The enum-driven factories with one processor member replaced (the non-vacuity checks run a plan with it idle). */
export function withProcessor(name: string, replacement: ILayoutProcessor<LGraph>): Factories {
  const base = STRICT_ROUTING_PHASE_FACTORIES;
  return { ...base, createProcessor: (n) => (n === name ? replacement : base.createProcessor(n)) };
}

/** The differences between the replay of a row and its recorded expectations (`[]`: equal, AD-4). */
export function replayDifferences(
  row: PipelineStopRow,
  using: Factories = STRICT_ROUTING_PHASE_FACTORIES,
): ReturnType<typeof compareLabels> {
  return compareLabels(replayedDump(row, using), row.expected as unknown as LabelsExpected);
}

describe('LabelDummyInserterReplay (the factories)', () => {
  it('builds the two classes under test from their enum arms', () => {
    expect(STRICT_ROUTING_PHASE_FACTORIES.createProcessor('LABEL_DUMMY_INSERTER')).toBeInstanceOf(LabelDummyInserter);
    expect(STRICT_ROUTING_PHASE_FACTORIES.createProcessor('LABEL_DUMMY_REMOVER')).toBeInstanceOf(LabelDummyRemover);
  });

  it('replaces one member and leaves the others to the enum', () => {
    const idle = { process: (): void => undefined };
    const using = withProcessor('LABEL_DUMMY_INSERTER', idle);
    expect(using.createProcessor('LABEL_DUMMY_INSERTER')).toBe(idle);
    expect(using.createProcessor('LABEL_DUMMY_REMOVER')).toBeInstanceOf(LabelDummyRemover);
  });
});
