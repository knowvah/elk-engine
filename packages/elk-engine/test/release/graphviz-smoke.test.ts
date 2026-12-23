// SPDX-License-Identifier: EPL-2.0
// graphviz-entry T2 (#247): the pure half of the packed-package test of `@knowvah/elk-engine/graphviz`. The consumer's
// input is the recorder's scenario, a good report has no problem, and each wrong field is named.
import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import { ElkGraphJson } from '../../src/graph/json/ElkGraphJson.js';
import { ElkGraphText } from '../../src/graph/text/ElkGraphText.js';
import {
  FLAT_BASIC,
  graphvizEdgeProblems,
  graphvizProblems,
  IMPORT_ORDERS,
  moduleExample,
  smokeRow,
} from '../../tools/release/graphviz-smoke.js';

const PACKAGE_URL = new URL('../../', import.meta.url);
const read = (file: string): string => readFileSync(new URL(file, PACKAGE_URL), 'utf8');

const row = smokeRow(read('test/golden/refs/java/graphviz-layouter.json'));
const NOT_FOUND = "Layout algorithm 'org.eclipse.elk.graphviz.dot' not found for Root Node root";

/** The report of a working package; values read from the row by hand, so the check is not tested against itself. */
function goodReport() {
  return {
    exportNames: ['GraphvizException', 'GraphvizMetaDataProvider'],
    unregistered: {
      name: 'UnsupportedConfigurationException',
      message: NOT_FOUND,
      causeMessage: null as string | null,
      isGraphvizException: false,
    },
    calls: [{ dot: `${row.calls[0]?.request ?? ''}\n`, command: 'dot' }],
    graph: {
      id: 'root',
      x: 0,
      y: 0,
      width: 96.25,
      height: 180.25,
      layoutOptions: { algorithm: 'org.eclipse.elk.graphviz.dot' },
      children: [
        { id: 'a', x: 42.24988, y: 11.99992, width: 30, height: 20, labels: [{ text: 'Alpha' }] },
        { id: 'b', x: 12, y: 51.99984, width: 40.5, height: 15.25 },
        { id: 'c', x: 44.75008, y: 87.25008, width: 25, height: 25 },
        { id: 'd', x: 30.25, y: 132.25, width: 0, height: 0 },
      ],
      edges: [{ id: 'ab', sections: [] }],
    },
    thrown: {
      name: 'GraphvizException',
      message: 'Graphviz error: boom',
      causeMessage: 'boom',
      isGraphvizException: true,
    },
  };
}

type Report = ReturnType<typeof goodReport>;

/** What `FLAT_BASIC` and the scenario file must share: node ids and sizes, labels, and the edges in order. */
function shapeOf(graph: ElkNode) {
  return {
    nodes: [...graph.getChildren()].map((node) => ({
      id: node.getIdentifier(),
      size: [node.getWidth(), node.getHeight()],
      labels: [...node.getLabels()].map((label) => label.getText()),
    })),
    edges: [...graph.getContainedEdges()].map((edge) =>
      [...edge.getSources(), ...edge.getTargets()].map((end) => end.getIdentifier()),
    ),
  };
}

describe('graphviz-smoke: the consumer input', () => {
  it('is the scenario flat-basic of the recorder', () => {
    const { root } = ElkGraphText.load(read('tools/vectors/dot-export-scenarios/flat-basic.elkt'));
    if (root === null) throw new Error('flat-basic does not load');
    const fromJson = shapeOf(ElkGraphJson.forGraph(JSON.stringify(FLAT_BASIC)).toElk());
    expect(fromJson).toEqual(shapeOf(root));
    expect(fromJson.edges).toEqual([
      ['a', 'b'],
      ['b', 'c'],
      ['a', 'c'],
      ['c', 'd'],
    ]);
  });

  it('is laid out in both import orders', () => {
    expect(IMPORT_ORDERS).toEqual(['root-first', 'graphviz-first']);
  });
});

describe('graphvizProblems', () => {
  it('finds no problem in the report of a working package', () => {
    expect(graphvizProblems(row, goodReport())).toEqual([]);
  });

  it.each<[string, (report: Report) => void, string]>([
    ['a fourth export', (r) => r.exportNames.push('Helper'), 'structure exportNames: expected 2, actual 3'],
    [
      'the class of the rejection before registration',
      (r) => (r.unregistered.name = 'Error'),
      'value unregistered.name: expected "UnsupportedConfigurationException", actual "Error"',
    ],
    [
      'its message',
      (r) => (r.unregistered.message = 'x'),
      `value unregistered.message: expected ${JSON.stringify(NOT_FOUND)}, actual "x"`,
    ],
    [
      'the command',
      (r) => (r.calls = r.calls.map((call) => ({ ...call, command: 'neato' }))),
      'value calls[0].command: expected "dot", actual "neato"',
    ],
    ['a second runner call', (r) => r.calls.push({ dot: '', command: 'dot' }), 'structure calls: expected 1, actual 2'],
    ['the graph size', (r) => (r.graph.width = 96), 'value graph.width: expected 96.25, actual 96'],
    [
      'a node position beyond 1e-6',
      (r) => (r.graph.children = r.graph.children.map((n) => (n.id === 'd' ? { ...n, x: 30.250002 } : n))),
      'value graph.children[id=d].x: expected 30.25, actual 30.250002',
    ],
    [
      'a node size',
      (r) => (r.graph.children = r.graph.children.map((n) => (n.id === 'b' ? { ...n, height: 15 } : n))),
      'value graph.children[id=b].height: expected 15.25, actual 15',
    ],
    [
      'a missing node',
      (r) => r.graph.children.pop(),
      'structure graph.children[id=d]: expected {"id":"d","x":30.25,"y":132.25,"width":0,"height":0}',
    ],
    [
      'the message of the runner failure',
      (r) => (r.thrown.message = 'boom'),
      'value thrown.message: expected "Graphviz error: boom", actual "boom"',
    ],
    ['its cause', (r) => (r.thrown.causeMessage = ''), 'value thrown.causeMessage: expected "boom", actual ""'],
    [
      'an exception of another module graph',
      (r) => (r.thrown.isGraphvizException = false),
      'value thrown.isGraphvizException: expected true, actual false',
    ],
  ])('names %s', (_what, spoil, problem) => {
    const report = goodReport();
    spoil(report);
    expect(graphvizProblems(row, report)).toEqual([problem]);
  });

  it('names a request that lacks the last newline', () => {
    const report = goodReport();
    const request = row.calls[0]?.request ?? '';
    report.calls = [{ dot: request, command: 'dot' }];
    expect(graphvizProblems(row, report)).toEqual([
      `value calls[0].dot: expected ${JSON.stringify(`${request}\n`)}, actual ${JSON.stringify(request)}`,
    ]);
  });

  it.each([
    ['no report', null, 'type : expected'],
    ['no laid-out graph', { ...goodReport(), graph: null }, 'type graph: expected'],
    [
      'a graph without children',
      { ...goodReport(), graph: { x: 0, y: 0, width: 96.25, height: 180.25 } },
      'type graph.children: expected',
    ],
    ['a layout that did not throw', { ...goodReport(), thrown: null }, 'type thrown: expected'],
  ])('names %s', (_what, report, start) => {
    const problems = graphvizProblems(row, report);
    expect(problems).toHaveLength(1);
    expect(problems[0]?.slice(0, start.length)).toBe(start);
  });
});

/** The edges of the recorded row as ELK JSON; values read from the row by hand, as in `goodReport`. */
function goodEdges() {
  const route = (points: readonly (readonly [number, number])[]) => {
    const [start, ...rest] = points.map(([x, y]) => ({ x, y }));
    return { id: 'free', startPoint: start, bendPoints: rest.slice(0, -1), endPoint: rest.at(-1) };
  };
  return [
    {
      id: 'ab',
      sections: [
        route([
          [50.682, 32.36],
          [46.399, 38.462],
          [40.908, 46.287],
          [37.037, 51.804],
        ]),
      ],
    },
    {
      id: 'bc',
      sections: [
        route([
          [36.835, 67.618],
          [40.388, 73.035],
          [45.389, 80.661],
          [49.552, 87.01],
        ]),
      ],
    },
    {
      id: 'ac',
      sections: [
        route([
          [59.28, 32.351],
          [60.403, 38.008],
          [61.684, 45.382],
          [62.25, 52],
          [63.266, 63.874],
          [61.497, 77.41],
          [59.789, 86.85],
        ]),
      ],
    },
    {
      id: 'cd',
      sections: [
        route([
          [57.25, 112.49],
          [57.25, 118.32],
          [57.25, 125.48],
          [57.25, 131.93],
        ]),
      ],
    },
  ];
}

describe('graphvizEdgeProblems', () => {
  it('finds no problem in the recorded routes', () => {
    expect(graphvizEdgeProblems(row, { edges: goodEdges() })).toEqual([]);
  });

  it('names a point that is off by more than 1e-6', () => {
    const edges = goodEdges();
    const [first] = edges;
    if (first?.sections[0]?.endPoint === undefined) throw new Error('no first section');
    first.sections[0].endPoint.x = 37.03701;
    expect(graphvizEdgeProblems(row, { edges })).toEqual([
      'value edges[0].sections[0].endPoint.x: expected 37.037, actual 37.03701',
    ]);
  });

  it('names an edge without a section, and a missing edge', () => {
    const edges = goodEdges();
    expect(graphvizEdgeProblems(row, { edges: edges.map((e, i) => (i === 3 ? { ...e, sections: [] } : e)) })).toEqual([
      'structure edges[3].sections: expected 1, actual 0',
    ]);
    expect(graphvizEdgeProblems(row, { edges: edges.slice(1) })[0]).toBe('structure edges: expected 4, actual 3');
  });

  it.each([
    ['no graph', undefined],
    ['a graph without edges', { id: 'root' }],
  ])('names %s', (_what, graph) => {
    const problems = graphvizEdgeProblems(row, graph);
    expect(problems).toHaveLength(1);
    expect(problems[0]?.slice(0, 'type edges: expected'.length)).toBe('type edges: expected');
  });
});

describe('smokeRow and moduleExample', () => {
  it('stops when the ref has no such row', () => {
    expect(() => smokeRow('{"rows":[]}')).toThrow(
      new Error('graphviz-layouter.json has no row layout/flat-basic/layouter-dot'),
    );
  });

  it('takes the first ts example of a module comment, without the comment prefix', () => {
    const source = [
      '/**',
      ' * Text.',
      ' *',
      ' * ```ts',
      " * import 'a';",
      ' *',
      ' * f({',
      ' *   b: 1,',
      ' * });',
      ' * ```',
    ];
    expect(moduleExample([...source, ' * ```ts', ' * second();', ' * ```', ' */'].join('\n'))).toBe(
      "import 'a';\n\nf({\n  b: 1,\n});\n",
    );
    expect(() => moduleExample('/** no example */')).toThrow(new Error('the module comment has no ts example'));
  });

  it('finds in src/graphviz.ts the runner example, which imports both entries', () => {
    const imports = moduleExample(read('src/graphviz.ts'))
      .split('\n')
      .filter((line) => line.startsWith('import'));
    expect(imports).toEqual([
      "import { spawnSync } from 'node:child_process';",
      "import { layout, LayoutMetaDataService } from '@knowvah/elk-engine';",
      "import { GraphvizMetaDataProvider } from '@knowvah/elk-engine/graphviz';",
      "import type { GraphvizRunner } from '@knowvah/elk-engine/graphviz';",
    ]);
  });
});
