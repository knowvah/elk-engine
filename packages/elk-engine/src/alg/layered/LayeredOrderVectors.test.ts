// SPDX-License-Identifier: EPL-2.0
// Replays every row of test/golden/refs/java/layered-order.json (mission 7c, T8; recorded by
// tools/vectors/LayeredOrderVectors.java from the source-built oracle) through the whole 7c set the way the pipeline
// uses it: processors by `IntermediateProcessorStrategy` name, phases by `CycleBreakingStrategy` / `LayeringStrategy` /
// `CrossingMinimizationStrategy`. Model rows replay their recorded `prefix`; step rows interpret their `steps`. Numbers
// within 1e-6 (AD-4), everything else exactly (the comparators of test/helpers/layered-order-replay-compare.ts).
// Arm reach (issue #59): test/helpers/layered-order-search-arms.json names, per arm search row, the TS arms (file,
// line, v8 arm) the row exists to reach; `node tools/vectors/compound-site-arms.mjs --table ... --test ... --title ...`
// (its header has the command) replays each row alone under v8 coverage and fails when a named arm is not taken. The
// structural tests here pin that table to the ref, to the search's candidates and to the sources, as those of
// LayeredCompoundSites.test.ts pin theirs.
import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';
import { repoRoot } from '../../../test/corpus/corpus.js';
import { dumpLGraph } from '../../../test/helpers/layered-framework-replay.js';
import { compareOrder, compareOrderFullDump } from '../../../test/helpers/layered-order-replay-compare.js';
import { orderDump } from '../../../test/helpers/layered-order-replay-dump.js';
import { runOrderPrefix } from '../../../test/helpers/layered-order-replay-ops.js';
import { loadOrderRows, type OrderRow } from '../../../test/helpers/layered-order-replay-rows.js';
import { runSteps } from '../../../test/helpers/layered-phase-replay-ops.js';
import { importRow, ROW_GROUPS } from '../../../test/helpers/layered-phase-replay-rows.js';
import { STRICT_ORDER_PHASE_FACTORIES } from '../../../test/helpers/layered-replay-factories.js';
import { ARM_FORM, armSearchIds, missingArms, movedArmHelp, readArmTable } from '../../../test/helpers/source-arms.js';

const ROWS_FILE = `${repoRoot()}/test/golden/refs/java/layered-order.json`;
const ARMS_FILE = 'test/helpers/layered-order-search-arms.json';
// Code review: the --title suffix in ARMS_COMMAND duplicates the it.each title below, coupled only by a string. Revisit
// if the replay test title ('<id>: replays the recorded result') is renamed, or share one constant.
const ARMS_COMMAND =
  `node tools/vectors/compound-site-arms.mjs --table ${ARMS_FILE} --test src/alg/layered/LayeredOrderVectors.test.ts ` +
  `--title ': replays the recorded result$'`;
const ARMS_TOOL = `this command (seconds per row); it must print "every named arm is taken":\n${ARMS_COMMAND}`;

const rows = loadOrderRows(ROWS_FILE);
const rowCounts = (JSON.parse(readFileSync(ROWS_FILE, 'utf8')) as { rowCounts: Record<string, number> }).rowCounts;
const arms = readArmTable(ARMS_FILE);

function replay(row: OrderRow): ReturnType<typeof orderDump> {
  const graph =
    row.steps === null
      ? runOrderPrefix(row, STRICT_ORDER_PHASE_FACTORIES)
      : runSteps(row, STRICT_ORDER_PHASE_FACTORIES);
  const actual = orderDump(graph, importRow(row).importDump);
  return row.expected.dump === undefined ? actual : { ...actual, dump: dumpLGraph(graph) };
}

describe('layered-order.json replay', () => {
  it('has unique row ids', () => {
    expect(new Set(rows.map((row) => row.id)).size).toBe(rows.length);
  });

  it('has the recorded total row count', () => {
    expect(rows.length).toBe(Object.values(rowCounts).reduce((sum, n) => sum + n, 0));
  });

  it.each(ROW_GROUPS)('has the recorded %s row count', (group) => {
    expect(rows.filter((row) => row.group === group).length).toBe(rowCounts[group] ?? 0);
  });

  // Code review: this table pins that a named arm exists on its line, not that the row takes it; only
  // tools/vectors/compound-site-arms.mjs (by hand, not in CI) checks that. Revisit if the tool can run in CI.
  it('names the arms of step rows that exist, in the v8 arm forms', () => {
    const stepRowIds = new Set(rows.filter((row) => row.steps !== null).map((row) => row.id));
    const unknownIds = Object.keys(arms).filter((id) => !stepRowIds.has(id));
    expect(unknownIds, `${ARMS_FILE} names ids that are no step row of layered-order.json`).toEqual([]);
    const specs = Object.values(arms).flat();
    const unknownForms = specs.filter((spec) => !ARM_FORM.test(spec.arm));
    expect(unknownForms, `${ARMS_FILE} holds arms outside the v8 arm forms`).toEqual([]);
  });

  it('names the arms of every order row of the arm search', () => {
    const withoutArms = armSearchIds('order').filter((id) => (arms[id] ?? []).length === 0);
    expect(withoutArms, `${ARMS_FILE} has no entry for candidates of tools/arm-search`).toEqual([]);
  });

  it('names lines on which a branch of the named arm form starts', () => {
    expect(Object.values(arms).flat().length, `${ARMS_FILE} holds no entry`).toBeGreaterThan(0);
    expect(missingArms(arms), movedArmHelp(ARMS_FILE, ARMS_TOOL)).toEqual([]);
  });

  it.each(rows.map((row) => [row.id, row] as const))('%s: replays the recorded result', (_id, row) => {
    const actual = replay(row);
    expect(compareOrder(actual, row.expected)).toEqual([]);
    if (row.expected.dump !== undefined) {
      expect(compareOrderFullDump(actual, row.expected)).toEqual([]);
    }
  });
});
