// SPDX-License-Identifier: EPL-2.0
// The pure half of the packed-package test of `@knowvah/elk-engine/graphviz` (#247): the graph that
// `consumer-graphviz.mjs` lays out in the clean project, and what its report must hold. The expected request, sizes,
// positions and edge sections are the JVM's, from the row `layout/flat-basic/layouter-dot` of
// test/golden/refs/java/graphviz-layouter.json. No I/O; `pack-smoke.ts` is the shell around it.
import { compareLayout, formatDiffs } from '../../test/golden/compare-json.js';
import { isRecord } from './pack-contents.js';

/**
 * The orders in which a consumer can load the two entries; the first load evaluates the shared modules. They are the
 * keys of `IMPORT_ORDERS` in `consumer-graphviz.mjs`, which cannot import this file and stops at an unknown order.
 */
export const IMPORT_ORDERS = ['root-first', 'graphviz-first'] as const;

/** The recorded row that the consumer replays. */
export const SMOKE_ROW_ID = 'layout/flat-basic/layouter-dot';

/** The message with which the consumer's failing runner throws; `pack-smoke.ts` hands it over. */
export const RUNNER_FAILURE = 'boom';

/** The algorithm of the recorded row. */
export const DOT_ALGORITHM = 'org.eclipse.elk.graphviz.dot';

/**
 * `tools/vectors/dot-export-scenarios/flat-basic.elkt` as ELK JSON; edge ids are free, the request does not hold them.
 */
export const FLAT_BASIC = {
  id: 'root',
  layoutOptions: { 'elk.algorithm': DOT_ALGORITHM },
  children: [
    { id: 'a', width: 30, height: 20, labels: [{ text: 'Alpha' }] },
    { id: 'b', width: 40.5, height: 15.25, labels: [{ text: 'Beta' }] },
    { id: 'c', width: 25, height: 25 },
    { id: 'd', width: 0, height: 0 },
  ],
  edges: [
    { id: 'ab', sources: ['a'], targets: ['b'] },
    { id: 'bc', sources: ['b'], targets: ['c'] },
    { id: 'ac', sources: ['a'], targets: ['c'] },
    { id: 'cd', sources: ['c'], targets: ['d'] },
  ],
} as const;

/** A shape of the ref: its numbers are decimal strings. */
interface RecordedShape {
  readonly x: string;
  readonly y: string;
  readonly width: string;
  readonly height: string;
}

/** A point of the ref. */
interface RecordedPoint {
  readonly x: string;
  readonly y: string;
}

/** An edge section of the ref. */
interface RecordedSection {
  readonly startX: string;
  readonly startY: string;
  readonly endX: string;
  readonly endY: string;
  readonly bendPoints: readonly RecordedPoint[];
}

/** The part of a row of `graphviz-layouter.json` that the check reads. */
export interface RecordedRow {
  readonly id: string;
  /** `fixture` names the recorded answer; its `file` is null in a row whose Graphviz answered nothing. */
  readonly calls: readonly { readonly request: string; readonly fixture?: { readonly file: string | null } }[];
  readonly result: RecordedShape & {
    readonly children: readonly (RecordedShape & { readonly identifier: string })[];
    readonly edges: readonly { readonly sections: readonly RecordedSection[] }[];
  };
}

/** The row {@link SMOKE_ROW_ID} of the text of `graphviz-layouter.json`. */
export function smokeRow(refText: string): RecordedRow {
  const ref = JSON.parse(refText) as { rows: readonly RecordedRow[] };
  const row = ref.rows.find((candidate) => candidate.id === SMOKE_ROW_ID);
  if (row === undefined) throw new Error(`graphviz-layouter.json has no row ${SMOKE_ROW_ID}`);
  return row;
}

const SHAPE_KEYS = ['x', 'y', 'width', 'height'] as const;
type Placement = Partial<Record<(typeof SHAPE_KEYS)[number], unknown>>;

function recordedPlacement(shape: RecordedShape): Placement {
  return Object.fromEntries(SHAPE_KEYS.map((key) => [key, Number(shape[key])]));
}

/** The report of a consumer whose two entries share one registry. */
function expectedReport(row: RecordedRow): Record<string, unknown> {
  return {
    exportNames: ['GraphvizException', 'GraphvizMetaDataProvider'],
    unregistered: {
      name: 'UnsupportedConfigurationException',
      message: `Layout algorithm '${DOT_ALGORITHM}' not found for Root Node root`,
      causeMessage: null,
      isGraphvizException: false,
    },
    // ELK writes one more '\n' than the recorder captured (#249).
    calls: row.calls.map((call) => ({ dot: `${call.request}\n`, command: 'dot' })),
    graph: {
      ...recordedPlacement(row.result),
      children: row.result.children.map((node) => ({ id: node.identifier, ...recordedPlacement(node) })),
    },
    thrown: {
      name: 'GraphvizException',
      message: `Graphviz error: ${RUNNER_FAILURE}`,
      causeMessage: RUNNER_FAILURE,
      isGraphvizException: true,
    },
  };
}

/** The entries of `shape` under `keys`. */
function pick(shape: Record<string, unknown>, keys: readonly string[]): Record<string, unknown> {
  return Object.fromEntries(Object.entries(shape).filter(([key]) => keys.includes(key)));
}

/** `graph` cut down to what the check compares: ids, positions and sizes. Anything else passes through unchanged. */
function placementOf(graph: unknown): unknown {
  if (!isRecord(graph)) return graph;
  const children = Array.isArray(graph['children'])
    ? graph['children'].map((node: unknown) => (isRecord(node) ? pick(node, ['id', ...SHAPE_KEYS]) : node))
    : graph['children'];
  return { ...pick(graph, SHAPE_KEYS), children };
}

/**
 * The problems of a consumer's report, one line each: every field that differs from the recorded row, numbers within
 * the 1e-6 of AD-4. An empty result means that the two entries work together.
 */
export function graphvizProblems(row: RecordedRow, report: unknown): string[] {
  const actual = isRecord(report) ? { ...report, graph: placementOf(report['graph']) } : report;
  const { diffs } = compareLayout(expectedReport(row), actual);
  return diffs.map((diff) => formatDiffs([diff]));
}

const SECTION_KEYS = ['startPoint', 'endPoint', 'bendPoints'] as const;

function recordedRoute(section: RecordedSection): Record<(typeof SECTION_KEYS)[number], unknown> {
  const point = (x: string, y: string): { x: number; y: number } => ({ x: Number(x), y: Number(y) });
  return {
    startPoint: point(section.startX, section.startY),
    endPoint: point(section.endX, section.endY),
    bendPoints: section.bendPoints.map((bend) => point(bend.x, bend.y)),
  };
}

/** The route of an ELK JSON edge: its sections, each cut down to its points. */
function routeOf(edge: unknown): unknown {
  if (!isRecord(edge) || !Array.isArray(edge['sections'])) return edge;
  const sections = edge['sections'].map((section: unknown) =>
    isRecord(section) ? pick(section, SECTION_KEYS) : section,
  );
  return { sections };
}

/**
 * The problems of the edges of a laid-out `flat-basic`, one line each: every section point that differs from the
 * recorded row, edge by edge in the order of the graph.
 */
export function graphvizEdgeProblems(row: RecordedRow, graph: unknown): string[] {
  const edges = isRecord(graph) && Array.isArray(graph['edges']) ? graph['edges'].map(routeOf) : null;
  const expected = row.result.edges.map((edge) => ({ sections: edge.sections.map(recordedRoute) }));
  const { diffs } = compareLayout({ edges: expected }, { edges });
  return diffs.map((diff) => formatDiffs([diff]));
}

const FENCE = '```';
const COMMENT_PREFIX = /^ \* ?/;

/** The first `ts` example of a module comment as source text, for a type check against the packed package. */
export function moduleExample(source: string): string {
  const lines = source.split('\n').map((line) => line.replace(COMMENT_PREFIX, ''));
  const start = lines.indexOf(`${FENCE}ts`);
  const end = lines.indexOf(FENCE, start);
  if (start === -1 || end === -1) throw new Error('the module comment has no ts example');
  return `${lines.slice(start + 1, end).join('\n')}\n`;
}
