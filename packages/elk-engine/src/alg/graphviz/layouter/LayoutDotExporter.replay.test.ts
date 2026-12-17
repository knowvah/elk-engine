// SPDX-License-Identifier: EPL-2.0
// Replays the `layouter-*` rows of test/golden/refs/java/graphviz-dot-export.json (AD-13, D10) through the real
// LayoutDotExporter: the recorder ran them through its LayoutMimic, a copy of LayoutDotExporter with the
// GraphvizMetaDataProvider options re-declared under the same ids and defaults, so every row must match unchanged. The
// comparisons are DotExporter.replay.test.ts's for the same rows.
import { describe, expect, it } from 'vitest';
import { compareSource } from '../../../../test/helpers/dot-export-dump.js';
import {
  type ExportRow,
  REF,
  type TransferRow,
  replayExport,
  replayTransfer,
  thrownDiff,
} from '../../../../test/helpers/dot-export-rows.js';
import { LayoutDotExporter } from './LayoutDotExporter.js';

const LAYOUTER_ID = '/layouter-';
const MIMIC = 'LayoutMimic';
const LAYOUTER_ROWS = REF.rows.filter((r) => r.id.includes(LAYOUTER_ID));
const EXPORT_ROWS = LAYOUTER_ROWS.filter((r): r is ExportRow => r.family === 'export');
const TRANSFER_ROWS = LAYOUTER_ROWS.filter((r): r is TransferRow => r.family === 'transfer');
/** The `layouter-*` rows per family, as the ref has them (counted by script; the hand-back reports these). */
const EXPECTED_EXPORT = 39;
const EXPECTED_TRANSFER = 16;

/** Every row replays through a fresh LayoutDotExporter, whatever the recorder's exporter name. */
const real = (): LayoutDotExporter => new LayoutDotExporter();

function checkExport(row: ExportRow): void {
  const actual = replayExport(row, real);
  expect(thrownDiff(row.throws, actual.throws)).toBeNull();
  expect(compareSource(row.source, actual.source)).toEqual([]);
  if (row.throws !== undefined) return;
  expect(actual.text).toBe(row.text);
  expect(actual.formatted).toBe(row.formatted);
  expect(thrownDiff(row.textThrows, actual.textThrows)).toBeNull();
  expect(thrownDiff(row.formattedThrows, actual.formattedThrows)).toBeNull();
  expect(actual.model).toEqual(row.model);
}

function checkTransfer(row: TransferRow): void {
  const actual = replayTransfer(row, real);
  expect(actual.parseLines).toEqual(row.parseErrors.map((e) => e.line));
  expect(actual.transferred).toBe(row.transferred);
  expect(thrownDiff(row.throws, actual.throws)).toBeNull();
  expect(compareSource(row.source, actual.source)).toEqual([]);
}

describe('LayoutDotExporter: replay of the layouter rows of graphviz-dot-export.json', () => {
  it('replays every layouter row of the ref, which are exactly the LayoutMimic rows', () => {
    expect(EXPORT_ROWS).toHaveLength(EXPECTED_EXPORT);
    expect(TRANSFER_ROWS).toHaveLength(EXPECTED_TRANSFER);
    expect(LAYOUTER_ROWS.every((r) => r.exporter === MIMIC)).toBe(true);
    expect(REF.rows.filter((r) => r.exporter === MIMIC)).toHaveLength(LAYOUTER_ROWS.length);
  });

  it.each(EXPORT_ROWS.map((r) => [r.id, r] as const))('%s', (_id, row) => {
    checkExport(row);
  });

  it.each(TRANSFER_ROWS.map((r) => [r.id, r] as const))('%s', (_id, row) => {
    checkTransfer(row);
  });
});
