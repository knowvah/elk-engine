// SPDX-License-Identifier: EPL-2.0
// Proof of DotDebugUtil / JsonDebugUtil / DebugUtil (mission 7f2, T9): the `logged` rows of layered-labels.json
// (`full/logged/*` and `scenarios/Layout/logging/*`) replayed through `monitor.logGraph` and compared with the recorded
// DOT and JSON strings by `compareLogged` (G3, G3a: DOT exact, JSON exact except the order inside property lists,
// identity-hash tokens normalised). The whole recording is compared. Expectations come only from the rows (L4, AD-13).
import { describe, expect, it } from 'vitest';
import { importRow } from '../../../test/helpers/layered-phase-replay-rows.js';
import { applyOptions, loadInput } from '../../../test/helpers/layered-phase-replay-rows.js';
import { rowsByGroup } from '../../../test/helpers/layered-labels-replay-rows.js';
import { compareLogged, type Logged } from '../../../test/helpers/layered-labels-replay-logged.js';
import { capturedLogged } from '../../../test/helpers/layered-labels-replay-ops.js';
import type { FullRow } from '../../../test/helpers/layered-pipeline-replay-rows.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { BasicProgressMonitor } from '../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import type { LGraph } from './graph/LGraph.js';
import { InternalProperties } from './options/InternalProperties.js';
import { LayeredLayoutProvider } from './LayeredLayoutProvider.js';

const loggedRows = (group: 'full' | 'scenarios'): FullRow[] =>
  (rowsByGroup(group) as unknown as FullRow[]).filter(
    (row) => (row.expected as { logged?: Logged }).logged !== undefined,
  );

const expectedOf = (row: FullRow): Logged => (row.expected as unknown as { logged: Logged }).logged;

/** Runs a layout on a logging monitor and returns what was logged. */
function logOf(layout: (monitor: BasicProgressMonitor) => void): Logged {
  const monitor = new BasicProgressMonitor().withLogging(true);
  layout(monitor);
  return capturedLogged(monitor);
}

const originOf = (graph: LGraph): ElkNode => graph.getProperty(InternalProperties.ORIGIN) as ElkNode;

describe('DebugUtil logged rows', () => {
  const full = loggedRows('full');
  const scenarios = loggedRows('scenarios');

  it('finds the recorded logged rows', () => {
    expect([full.length, scenarios.length]).toEqual([3, 4]);
  });

  it.each(full.map((row) => [row.id, row] as const))('%s: the logged strings equal the recording', (_id, row) => {
    const root = loadInput(row.input);
    applyOptions(root, row.options);
    const logged = logOf((monitor) => new RecursiveGraphLayoutEngine().layout(root, monitor));
    expect(logged.tags.length).toBeGreaterThan(0);
    expect(compareLogged(logged, expectedOf(row))).toEqual([]);
  });

  it.each(scenarios.map((row) => [row.id, row] as const))('%s: the logged strings equal the recording', (_id, row) => {
    const node = originOf(importRow(row as never).graph);
    const logged = logOf((monitor) => new LayeredLayoutProvider().layout(node, monitor));
    expect(logged.tags.length).toBeGreaterThan(0);
    expect(compareLogged(logged, expectedOf(row))).toEqual([]);
  });
});
