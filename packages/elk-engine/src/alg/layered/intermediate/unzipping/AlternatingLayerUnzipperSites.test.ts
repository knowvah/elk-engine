// SPDX-License-Identifier: EPL-2.0
// Anchored case of AlternatingLayerUnzipper (mission 7f2, T17b) for the branch the oracle replay leaves unreached
// (plans/layered-labels/unreached.md, Sc15): the case replays the `sites/AlternatingLayerUnzipper/mixedSplit` row of
// `layered-labels.json` with the real enums and asserts the field the branch decides, with literals copied from the row
// (`// oracle: <row id>; <Java file:line>`). Expectations come only from the rows (L4, AD-13); layers and edges compare exactly.
// The describe of issue #148 at the end has no rows (the recorder drops a row whose oracle run throws): its graphs are laid out as a
// whole and compared with oracle runs recorded in `plans/unzip-in-layer-edges/diagnosis.md`, at 1e-6.
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../../test/helpers/layered-framework-replay.js';
import { compareLabels, labelsDump } from '../../../../../test/helpers/layered-labels-replay-dump.js';
import { runLabelsRow } from '../../../../../test/helpers/layered-labels-replay-ops.js';
import { loadLabelsRows } from '../../../../../test/helpers/layered-labels-replay-rows.js';
import { isStopRow, registerPipelineEnums } from '../../../../../test/helpers/layered-pipeline-replay-rows.js';
import { ComponentsProcessor } from '../../components/ComponentsProcessor.js';
import { CHECKED_ROUTING_PHASE_FACTORIES } from '../../../../../test/helpers/layered-replay-factories.js';
import { portedNamedTop } from '../../../../../test/helpers/layered-compound-replay-sites.js';
import { RecursiveGraphLayoutEngine } from '../../../../core/RecursiveGraphLayoutEngine.js';
import { BasicProgressMonitor } from '../../../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../../../graph/ElkNode.js';
import { ElkGraphJson } from '../../../../graph/json/ElkGraphJson.js';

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

// ---------------------------------------------------------------------------------------------------------------------
// ELK defects the port copies (issue #148): the unzipper splits a layer without looking at edges inside it
// (`AlternatingLayerUnzipper.java:229-240`, `:264-270`) and without keeping a north/south port dummy with its node (`:119-133`).
// It can also leave a sub-layer of dummies only, in which `PolylineEdgeRouter.java:359-362` sets no bend points. Reports:
// knowvah/elk#55, knowvah/elk#56 and knowvah/elk#57.
// Every value is the oracle's (`8bca22f4`, patches 0001-0004), written down before the port ran: `plans/unzip-in-layer-edges/diagnosis.md`,
// "Values the tests hold".
// They change when a fix reaches the port, and then only under a ruling. The spline case of an in-layer edge is in
// `SplineEdgeRouter.sites.test.ts`.

const ALTERNATING = 'ALTERNATING';
const NONE = 'NONE';
const ORTHOGONAL = 'ORTHOGONAL';
const POLYLINE = 'POLYLINE';
const SPLINES = 'SPLINES';
const AD4 = 1e-6;
const SIZE = 30;

type Options = Readonly<Record<string, string>>;

interface JsonShape {
  readonly id: string;
  readonly width?: number;
  readonly height?: number;
  readonly layoutOptions?: Options;
  readonly ports?: readonly JsonShape[];
}

interface JsonEdge {
  readonly id: string;
  readonly sources: readonly string[];
  readonly targets: readonly string[];
}

interface JsonGraph {
  readonly layoutOptions?: Options;
  readonly children: readonly JsonShape[];
  readonly edges: readonly JsonEdge[];
}

const side = (id: string, value: string): JsonShape => ({ id, layoutOptions: { 'port.side': value } });
const edge = (id: string, source: string, target: string): JsonEdge => ({ id, sources: [source], targets: [target] });
const fixedSides = { layoutOptions: { portConstraints: 'FIXED_SIDE' } };
const box = { width: SIZE, height: SIZE };

/** `W.p -> T` with `p` on the WEST side; `q` keeps the edge from being reversed. */
const westOutput: JsonGraph = {
  children: [
    { id: 'W', ...box, ...fixedSides, ports: [side('p', 'WEST'), { id: 'q' }] },
    { id: 'T', ...box },
  ],
  edges: [edge('e', 'p', 'T')],
};

/** `westOutput` with the given number of other nodes above `W` in its layer. */
const westOutputBelow = (others: number): JsonGraph => {
  const ids = Array.from({ length: others }, (_, index) => String(index));
  return {
    layoutOptions: { 'considerModelOrder.strategy': 'NODES_AND_EDGES' },
    children: [...ids.map((id) => ({ id: `V${id}`, ...box })), ...westOutput.children],
    edges: [...ids.map((id) => edge(`v${id}`, `V${id}`, 'T')), ...westOutput.edges],
  };
};

/** `T -> W.p` with `p` on the NORTH side. */
const northInput: JsonGraph = {
  children: [
    { id: 'W', ...box, ...fixedSides, ports: [side('p', 'NORTH')] },
    { id: 'T', ...box },
  ],
  edges: [edge('e', 'T', 'p')],
};

/** Two WEST outputs to `T`, one of them to a port that `V` uses too. */
const twoWestOutputs: JsonGraph = {
  children: [
    { id: 'V' },
    { id: 'W', ...fixedSides, ports: [side('a', 'WEST'), side('b', 'WEST'), { id: 'c' }] },
    { id: 'T', ports: [{ id: 't' }] },
  ],
  edges: [edge('e1', 'a', 't'), edge('e2', 'V', 't'), edge('e3', 'b', 'T')],
};

/** Eight nodes in a chain and one more edge. `MULTI_EDGE` wrapping runs before the unzipper and puts edges inside layers. */
const wrappedChain: JsonGraph = {
  layoutOptions: { 'wrapping.strategy': 'MULTI_EDGE', aspectRatio: '1.0' },
  children: [...'abcdefgh'].map((id) => ({ id, ...box })),
  edges: ['ab', 'bc', 'cd', 'de', 'ef', 'fg', 'gh', 'bg'].map((ends) => edge(ends, ends.charAt(0), ends.charAt(1))),
};

/** A layer `[B, d, W, d]`: the unzipper moves only the two long edge dummies on, into a sub-layer of width 0. */
const dummyOnlyLayer: JsonGraph = {
  children: ['S', 'A', 'B', 'W', 'T'].map((id) => ({ id, ...box })),
  edges: ['ST', 'SA', 'AB', 'AW', 'AT', 'BT'].map((ends, index) =>
    edge(`e${String(index)}`, ends.charAt(0), ends.charAt(1)),
  ),
};

/** The root's size (`root`), the position of `W` and the points of every edge by its id, each as a flat list of numbers. */
type Drawing = Readonly<Record<string, readonly number[]>>;

function importGraph(graph: JsonGraph, strategy: string, edgeRouting: string): ElkNode {
  const layoutOptions = {
    algorithm: 'layered',
    'layerUnzipping.strategy': strategy,
    edgeRouting,
    ...graph.layoutOptions,
  };
  return ElkGraphJson.forGraph(JSON.stringify({ id: 'root', ...graph, layoutOptions })).toElk();
}

const layOut = (root: ElkNode): void => new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());

function draw(graph: JsonGraph, strategy: string, edgeRouting: string): Drawing {
  const root = importGraph(graph, strategy, edgeRouting);
  layOut(root);
  const drawing: Record<string, number[]> = { root: [root.getWidth(), root.getHeight()] };
  for (const node of root.getChildren()) {
    if (node.getIdentifier() === 'W') {
      drawing.W = [node.getX(), node.getY()];
    }
  }
  for (const drawn of root.getContainedEdges()) {
    drawing[String(drawn.getIdentifier())] = [...drawn.getSections()].flatMap((section) => [
      ...[section.getStartX(), section.getStartY()],
      ...[...section.getBendPoints()].flatMap((bend) => [bend.getX(), bend.getY()]),
      ...[section.getEndX(), section.getEndY()],
    ]);
  }
  return drawing;
}

function expectDrawing(actual: Drawing, expected: Drawing): void {
  expect(Object.keys(actual).sort()).toEqual(Object.keys(expected).sort());
  for (const [id, values] of Object.entries(expected)) {
    const label = `${id}: [${actual[id].join(', ')}], oracle [${values.join(', ')}]`;
    expect(actual[id], label).toHaveLength(values.length);
    values.forEach((value, index) => {
      expect(Math.abs(actual[id][index] - value), `[${String(index)}] of ${label}`).toBeLessThanOrEqual(AD4);
    });
  }
}

/** Whether the segment from `a` to `b` has a part strictly inside the square node at (`x`, `y`) (clipped side by side). */
function cuts([ax, ay]: readonly number[], [bx, by]: readonly number[], [x, y]: readonly number[]): boolean {
  let [from, to] = [0, 1];
  const [dx, dy] = [bx - ax, by - ay];
  for (const [step, room] of [
    [-dx, ax - x],
    [dx, x + SIZE - ax],
    [-dy, ay - y],
    [dy, y + SIZE - ay],
  ]) {
    if (step === 0 && room <= 0) {
      return false;
    }
    from = step < 0 ? Math.max(from, room / step) : from;
    to = step > 0 ? Math.min(to, room / step) : to;
  }
  return from < to;
}

/** Whether the edge runs through the node `W`. */
function runsThroughW(drawing: Drawing, edgeId: string): boolean {
  const points = drawing[edgeId];
  return points.some(
    (_, index) =>
      index % 2 === 0 &&
      index + 3 < points.length &&
      cuts(points.slice(index, index + 2), points.slice(index + 2, index + 4), drawing.W),
  );
}

/** The `TypeError` that the layout throws for the Java's `NullPointerException`; any other error is not caught. */
function thrownBy(graph: JsonGraph, edgeRouting: string): TypeError {
  const root = importGraph(graph, ALTERNATING, edgeRouting);
  try {
    layOut(root);
  } catch (error) {
    if (error instanceof TypeError) {
      return error;
    }
    throw error;
  }
  throw new Error('the layout did not throw');
}

/** The place is the topmost stack frame in a ported class, below the unboxing shim (see `portedNamedTop`). */
function expectThrownAt(error: TypeError, file: string, fn: string, message: string): void {
  expect(portedNamedTop(error.stack ?? '')).toEqual({
    fn: expect.stringContaining(fn) as string,
    file: expect.stringContaining(file) as string,
  });
  expect(error.message).toContain(message);
}

const SEGMENT_IS_NULL = 'sourcePort';
const SHIFT_IS_NULL = 'Cannot invoke "java.lang.Double.doubleValue()" because "bal.shift[bal.sink[v.id].id]" is null';

describe('AlternatingLayerUnzipper on a layer whose nodes belong together (issue #148)', () => {
  it('draws an edge from a WEST port through its node', () => {
    const unzipped = draw(westOutput, ALTERNATING, ORTHOGONAL);
    expectDrawing(unzipped, { root: [124, 79], W: [12, 12], e: [12, 32, 72, 32, 72, 52, 82, 52] });
    expect(runsThroughW(unzipped, 'e')).toBe(true);
    const whole = draw(westOutput, NONE, ORTHOGONAL);
    expectDrawing(whole, { root: [114, 79], W: [22, 12], e: [22, 32, 12, 32, 12, 52, 72, 52] });
    expect(runsThroughW(whole, 'e')).toBe(false);
  });

  it('draws the same edge around its node when one other node lies above it', () => {
    const unzipped = draw(westOutputBelow(1), ALTERNATING, ORTHOGONAL);
    expectDrawing(unzipped, {
      ...{ root: [154, 95], W: [62, 42], v0: [42, 27, 112, 27] },
      e: [62, 52, 52, 52, 52, 82, 102, 82, 102, 37, 112, 37],
    });
    expect(runsThroughW(unzipped, 'e')).toBe(false);
  });

  it('throws with splines or not, by the number of other nodes above the node', () => {
    for (const others of [0, 2]) {
      const error = thrownBy(westOutputBelow(others), SPLINES);
      expectThrownAt(error, 'SplineEdgeRouter.ts', 'getSplinePath', SEGMENT_IS_NULL);
    }
    const { root, W } = draw(westOutputBelow(1), ALTERNATING, SPLINES);
    expectDrawing({ root, W }, { root: [154, 95], W: [62, 42] });
  });

  it.each([ORTHOGONAL, POLYLINE])('draws an edge to a NORTH port through its node (%s)', (edgeRouting) => {
    const unzipped = draw(northInput, ALTERNATING, edgeRouting);
    expectDrawing(unzipped, { root: [124, 54], W: [82, 12], e: [42, 27, 97, 27, 97, 12] });
    expect(runsThroughW(unzipped, 'e')).toBe(true);
    const whole = draw(northInput, NONE, edgeRouting);
    expectDrawing(whole, { root: [104, 79], W: [62, 37], e: [42, 27, 77, 27, 77, 37] });
    expect(runsThroughW(whole, 'e')).toBe(false);
  });

  it('throws for the NORTH port with splines, where the Java throws at SplineEdgeRouter.java:956', () => {
    expectThrownAt(thrownBy(northInput, SPLINES), 'SplineEdgeRouter.ts', 'getSplinePath', SEGMENT_IS_NULL);
    expectDrawing(draw(northInput, NONE, SPLINES), {
      ...{ root: [104, 79], W: [62, 37] },
      e: [42, 27, 52, 27, 77, 27, 77, 37],
    });
  });

  it('throws with orthogonal routing too, where the Java throws at BKCompactor.java:142', () => {
    expectThrownAt(thrownBy(twoWestOutputs, ORTHOGONAL), 'BKCompactor.ts', 'applyFinalCoordinates', SHIFT_IS_NULL);
    expectDrawing(draw(twoWestOutputs, NONE, ORTHOGONAL), {
      ...{ root: [74, 54], W: [32, 22], e1: [32, 22, 22, 22, 22, 32, 62, 32], e2: [32, 42, 42, 42, 42, 32, 62, 32] },
      e3: [32, 22, 12, 22, 12, 12, 52, 12, 52, 32, 62, 32],
    });
  });

  it.each([ORTHOGONAL, POLYLINE, SPLINES])('throws at the same place for a wrapped graph (%s)', (edgeRouting) => {
    expectThrownAt(thrownBy(wrappedChain, edgeRouting), 'BKCompactor.ts', 'applyFinalCoordinates', SHIFT_IS_NULL);
  });

  it('draws a polyline edge through a node when a sub-layer holds only dummies', () => {
    const unzipped = draw(dummyOnlyLayer, ALTERNATING, POLYLINE);
    expectDrawing(unzipped, {
      ...{ root: [260.5, 116], W: [139.8, 63], e0: [42, 82.5, 66.1, 103, 218.5, 59.5], e1: [42, 72.5, 66.1, 52] },
      ...{ e2: [96.1, 44.5, 139.8, 27], e3: [96.1, 59.5, 139.8, 78], e4: [96.1, 52, 218.5, 52] },
      e5: [169.8, 27, 218.5, 44.5],
    });
    expect(runsThroughW(unzipped, 'e0')).toBe(true);
    const whole = draw(dummyOnlyLayer, NONE, POLYLINE);
    expectDrawing(whole, {
      ...{ root: [220.5, 116], W: [119.8, 63], e0: [42, 82.5, 66.1, 103, 149.8, 103, 178.5, 59.5] },
      ...{ e1: [42, 72.5, 66.1, 52], e2: [96.1, 44.5, 119.8, 27], e3: [96.1, 59.5, 119.8, 78] },
      ...{ e4: [96.1, 52, 178.5, 52], e5: [149.8, 27, 178.5, 44.5] },
    });
    expect(runsThroughW(whole, 'e0')).toBe(false);
  });
});
