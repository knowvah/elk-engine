// SPDX-License-Identifier: EPL-2.0
// Proof of LabelDummySwitcher (mission 7f2, T4b): every `scenarios/LabelDummySwitcher/*` row and every `models` row that
// stops at `LABEL_DUMMY_SWITCHER` of `layered-labels.json`, replayed with the plan built from the real enums.
// Expectations come only from the rows (L4, AD-13).
import { beforeAll, describe, expect, it } from 'vitest';
import {
  isStopRow,
  rowsByClass,
  rowsByLastPrefixEntry,
  type PipelineStopRow,
} from '../../../../test/helpers/layered-labels-replay-rows.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { replayDifferences, withProcessor } from './LabelDummyInserterReplay.test.js';
import { LabelDummySwitcher } from './LabelDummySwitcher.js';

const PROCESSOR = 'LABEL_DUMMY_SWITCHER';
const INCLUDE_LABEL_ID = 'edgelabelcenterednessanalysis.includelabel'; // LabelDummySwitcher.java:60

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

const rows: PipelineStopRow[] = [
  ...rowsByClass('scenarios/LabelDummySwitcher'),
  ...rowsByLastPrefixEntry(PROCESSOR).filter((row) => row.group === 'models'),
].filter(isStopRow);

describe('LabelDummySwitcher (oracle rows)', () => {
  it('finds the recorded rows: 17 scenarios and 68 models stops', () => {
    expect(rows.filter((row) => row.group === 'scenarios')).toHaveLength(17);
    expect(rows.filter((row) => row.group === 'models')).toHaveLength(68);
  });

  for (const row of rows) {
    it(`replays ${row.id}`, () => {
      expect(replayDifferences(row)).toEqual([]);
    });
  }
});

describe('LabelDummySwitcher (the rows are not vacuous)', () => {
  const idle = withProcessor(PROCESSOR, { process: (): void => undefined });

  it('the state with the processor idle differs from the recorded state after it', () => {
    expect(rows.length).toBeGreaterThan(0);
    const changed = rows.filter((row) => replayDifferences(row, idle).length > 0);
    expect(changed.length).toBeGreaterThan(0);
  });
});

describe('LabelDummySwitcher.INCLUDE_LABEL', () => {
  it('keeps the Java id and default false (LabelDummySwitcher.java:59-60)', () => {
    expect(LabelDummySwitcher.INCLUDE_LABEL.getId()).toBe(INCLUDE_LABEL_ID);
    expect(LabelDummySwitcher.INCLUDE_LABEL.getDefault()).toBe(false);
  });
});
