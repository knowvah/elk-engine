// SPDX-License-Identifier: EPL-2.0
// Anchored case of AlternatingLayerUnzipper (mission 7f2, T17b) for the branch the oracle replay leaves unreached
// (plans/layered-labels/unreached.md, Sc15): the case replays the `sites/AlternatingLayerUnzipper/mixedSplit` row of
// `layered-labels.json` with the real enums and asserts the field the branch decides, with literals copied from the row
// (`// oracle: <row id>; <Java file:line>`). Expectations come only from the rows (L4, AD-13); layers and edges compare exactly.
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../../test/helpers/layered-framework-replay.js';
import { compareLabels, labelsDump } from '../../../../../test/helpers/layered-labels-replay-dump.js';
import { runLabelsRow } from '../../../../../test/helpers/layered-labels-replay-ops.js';
import { loadLabelsRows } from '../../../../../test/helpers/layered-labels-replay-rows.js';
import { isStopRow, registerPipelineEnums } from '../../../../../test/helpers/layered-pipeline-replay-rows.js';
import { ComponentsProcessor } from '../../components/ComponentsProcessor.js';
import { CHECKED_ROUTING_PHASE_FACTORIES } from '../../../../../test/helpers/layered-replay-factories.js';

const SITE_MIXED = 'sites/AlternatingLayerUnzipper/mixedSplit';
// Issue #125 (plans/unzipper-mutants/mutants.md): siblings of Sc15 on which one-edit mutants that no recorded row told from the
// Java give other layers. Node paths follow the input order: g0/n0 is s, then a, b, c, ….
const SITE_HEURISTIC_EDGE_NODE = 'sites/AlternatingLayerUnzipper/heuristicEdgeNode';
const SITE_HEURISTIC_SPACINGS = 'sites/AlternatingLayerUnzipper/heuristicSpacings';
const SITE_LAST_NODE = 'sites/AlternatingLayerUnzipper/lastNode';

beforeAll(() => {
  registerLayered();
  registerPipelineEnums();
});

function replay(id: string): { actual: ReturnType<typeof labelsDump>; diffs: unknown[] } {
  const row = loadLabelsRows().find((candidate) => candidate.id === id);
  if (row === undefined || !isStopRow(row)) {
    throw new Error(`no stop row ${id}`);
  }
  const result = runLabelsRow(row, {
    factories: CHECKED_ROUTING_PHASE_FACTORIES,
    components: new ComponentsProcessor(),
  });
  const actual = labelsDump(result, row.expected);
  return { actual, diffs: compareLabels(actual, row.expected) };
}

describe('AlternatingLayerUnzipper, mixed layer split (Sc15)', () => {
  // oracle: sites/AlternatingLayerUnzipper/mixedSplit; AlternatingLayerUnzipper.java:161-172 (the minimum split, 2, wins)
  it('splits the layer of x, y, z (splits 2, 3, 4) in two layers: y moves on, a long edge dummy takes its place', () => {
    const { actual, diffs } = replay(SITE_MIXED);
    expect(actual.layers).toEqual([['g0/n0'], ['g0/n1', 'new/n0', 'g0/n3'], ['g0/n2']]);
    expect(actual.edges.map((edge) => [edge.path, edge.src, edge.tgt])).toEqual([
      ['g0/e0', 'g0/n0/p0', 'g0/n1/p0'],
      ['g0/e1', 'g0/n0/p1', 'new/p0'],
      ['g0/e2', 'g0/n0/p2', 'g0/n3/p0'],
      ['new/e0', 'new/p1', 'g0/n2/p0'],
    ]);
    expect(diffs).toEqual([]);
  });
});

/**
 * The dumped edges by path. The replay dump lists imported edges before new ones (`layered-phase-replay-dump.ts`, `edgeOrder`), the
 * recorder lists them in the order of the layers, and the replay compares them by path (`layered-phase-replay-compare.ts`,
 * `compareEdges`). The literals below keep the row's order; the comparison is by path, as the replay's is.
 */
function edgesByPath(actual: ReturnType<typeof labelsDump>): Record<string, [string | null, string | null]> {
  return Object.fromEntries(actual.edges.map((edge) => [edge.path, [edge.src, edge.tgt]]));
}

describe('AlternatingLayerUnzipper, edge length heuristic at the threshold (#125)', () => {
  // oracle: sites/AlternatingLayerUnzipper/heuristicEdgeNode; AlternatingLayerUnzipper.java:68-100 (2 * edgeNodeBetweenLayers = 80 is
  // the width term; a..d, 30 x 100: 110 / 120 < 4 / 4.0, split; e..h, 30 x 90: 110 / 110 >= 4 / 4.0, skipped) and :199-208 (only the
  // last node of each layer, d and h, sets minimizeEdgeLength)
  it('splits the layer of a..d in two and keeps the layer of e..h, whose ratio equals the threshold', () => {
    const { actual, diffs } = replay(SITE_HEURISTIC_EDGE_NODE);
    expect(actual.layers).toEqual([
      ['g0/n0'],
      ['g0/n1', 'new/n0', 'g0/n3', 'new/n1'],
      ['new/n2', 'g0/n2', 'new/n3', 'g0/n4'],
      ['g0/n5', 'g0/n6', 'g0/n7', 'g0/n8'],
    ]);
    expect(edgesByPath(actual)).toEqual({
      'g0/e0': ['g0/n0/p0', 'g0/n1/p0'],
      'g0/e1': ['g0/n0/p1', 'new/p0'],
      'g0/e2': ['g0/n0/p2', 'g0/n3/p0'],
      'g0/e3': ['g0/n0/p3', 'new/p2'],
      'g0/e4': ['g0/n1/p1', 'new/p4'],
      'new/e0': ['new/p1', 'g0/n2/p0'],
      'g0/e6': ['g0/n3/p1', 'new/p6'],
      'new/e1': ['new/p3', 'g0/n4/p0'],
      'new/e2': ['new/p5', 'g0/n5/p0'],
      'g0/e5': ['g0/n2/p1', 'g0/n6/p0'],
      'new/e3': ['new/p7', 'g0/n7/p0'],
      'g0/e7': ['g0/n4/p1', 'g0/n8/p0'],
    });
    expect(diffs).toEqual([]);
  });
});

describe('AlternatingLayerUnzipper, the spacing terms of the edge length heuristic (#125)', () => {
  // oracle: sites/AlternatingLayerUnzipper/heuristicSpacings; AlternatingLayerUnzipper.java:81-88 (nodeNodeBetweenLayers = 100 is the
  // width term, edgeNode = 60 > nodeNode the height term; a..d, 30 x 30: 130 / 90 >= 4 / 4.0, skipped; e..h, 30 x 90: 130 / 150, split)
  it('keeps the layer of a..d and splits the layer of e..h in two', () => {
    const { actual, diffs } = replay(SITE_HEURISTIC_SPACINGS);
    expect(actual.layers).toEqual([
      ['g0/n0'],
      ['g0/n1', 'g0/n2', 'g0/n3', 'g0/n4'],
      ['g0/n5', 'new/n0', 'g0/n7', 'new/n1'],
      ['g0/n6', 'g0/n8'],
    ]);
    expect(edgesByPath(actual)).toEqual({
      'g0/e0': ['g0/n0/p0', 'g0/n1/p0'],
      'g0/e1': ['g0/n0/p1', 'g0/n2/p0'],
      'g0/e2': ['g0/n0/p2', 'g0/n3/p0'],
      'g0/e3': ['g0/n0/p3', 'g0/n4/p0'],
      'g0/e4': ['g0/n1/p1', 'g0/n5/p0'],
      'g0/e5': ['g0/n2/p1', 'new/p0'],
      'g0/e6': ['g0/n3/p1', 'g0/n7/p0'],
      'g0/e7': ['g0/n4/p1', 'new/p2'],
      'new/e0': ['new/p1', 'g0/n6/p0'],
      'new/e1': ['new/p3', 'g0/n8/p0'],
    });
    expect(diffs).toEqual([]);
  });
});

describe('AlternatingLayerUnzipper, options on the last node of a layer and the placeholder of a second edge (#125)', () => {
  // oracle: sites/AlternatingLayerUnzipper/lastNode; AlternatingLayerUnzipper.java:160-172 and :182-191 (the layer is a, the dummy of
  // s>t, b, c; only c sets layerSplit 3 and resetOnLongEdges false, so a stays, the dummy moves on once, b twice, c stays) and
  // :234-238, :272-288 (a's second edge leaves a placeholder, so b's dummy new/n5 follows the moved dummy new/n4 in the second sub-layer)
  it('splits the layer in three without a reset: sub-layers [a, 2 dummies, c], [4 dummies], [3 dummies, b]', () => {
    const { actual, diffs } = replay(SITE_LAST_NODE);
    expect(actual.layers).toEqual([
      ['g0/n0'],
      ['g0/n1', 'new/n0', 'new/n1', 'g0/n3'],
      ['new/n2', 'new/n3', 'new/n4', 'new/n5'],
      ['new/n6', 'new/n7', 'new/n8', 'g0/n2'],
      ['g0/n4', 'new/n9', 'g0/n6'],
      ['g0/n5'],
    ]);
    expect(edgesByPath(actual)).toEqual({
      'g0/e0': ['g0/n0/p0', 'g0/n1/p0'],
      'g0/e1': ['g0/n0/p1', 'new/p0'],
      'g0/e2': ['g0/n0/p2', 'new/p2'],
      'g0/e3': ['g0/n0/p3', 'g0/n3/p0'],
      'g0/e4': ['g0/n1/p1', 'new/p4'],
      'g0/e5': ['g0/n1/p2', 'new/p6'],
      'new/e0': ['new/p1', 'new/p9'],
      'new/e1': ['new/p3', 'new/p10'],
      'new/e2': ['new/p5', 'new/p12'],
      'new/e3': ['new/p7', 'new/p14'],
      'new/e4': ['new/p8', 'new/p16'],
      'new/e5': ['new/p11', 'g0/n2/p0'],
      'new/e6': ['new/p13', 'g0/n4/p0'],
      'new/e7': ['new/p15', 'new/p18'],
      'new/e8': ['new/p17', 'g0/n6/p0'],
      'g0/e6': ['g0/n2/p1', 'g0/n6/p1'],
      'new/e9': ['new/p19', 'g0/n5/p0'],
    });
    expect(diffs).toEqual([]);
  });
});
