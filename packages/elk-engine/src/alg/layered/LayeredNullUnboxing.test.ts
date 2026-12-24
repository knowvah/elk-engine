// SPDX-License-Identifier: EPL-2.0
// Layout runs in which ELK Layered unboxes a null `Integer` or `Double`, or compares with one (mission
// layered-null-unboxing, issue #205). Expected values come from layout runs on the oracle jars (`8bca22f4` + patches
// 0001-0004, JDK 21.0.1, the same output without and with `-ea`): the graphs and the probe are in
// `plans/layered-null-unboxing/probes/`, the messages in `plans/layered-null-unboxing/sites.md`. A
// `NullPointerException` is a `TypeError` in the port (elkgraph-model D10).
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../test/helpers/layered-framework-replay.js';
import {
  DOUBLE_VALUE,
  ELK_NODE,
  errorOf,
  INT_VALUE,
  LGRAPH,
  LNODE,
  nullPropertyMessage,
  PORT_ADAPTER,
  PROPERTY_HOLDER,
  rootOf,
} from '../../../test/helpers/null-unboxing.js';
import { withAssertions } from '../../../test/helpers/with-assertions.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { NullElkProgressMonitor } from '../../core/util/NullElkProgressMonitor.js';
import { CoreOptions } from '../../core/options/CoreOptions.js';
import { TopdownSizeApproximator } from '../../core/options/TopdownSizeApproximator.js';
import type { ElkNode } from '../../graph/ElkNode.js';

beforeAll(() => {
  registerLayered();
});

const ASSERTION_MODES = [
  ['without -ea', false],
  ['under -ea', true],
] as const;

function layoutOf(text: string, assertions = false, configure: (root: ElkNode) => void = () => {}): ElkNode {
  const root = rootOf(text);
  configure(root);
  withAssertions(assertions, () => new RecursiveGraphLayoutEngine().layout(root, new NullElkProgressMonitor()));
  return root;
}

const sizeOf = (root: ElkNode): number[] => [root.getWidth(), root.getHeight()];

function expectNullPointerException(text: string, assertions: boolean, message: string): void {
  const thrown = errorOf(() => layoutOf(text, assertions));
  expect(thrown).toBeInstanceOf(TypeError);
  expect((thrown as TypeError).message).toBe(message);
}

/** `median.elkt`, the graph of issue #189, with the two options that decide whether the median reads a null weight. */
const nestedGraph = (strategy: string, hierarchyHandling: string): string => `
algorithm: layered
hierarchyHandling: ${hierarchyHandling}
elk.layered.crossingMinimization.strategy: ${strategy}
node a { layout [ size: 30, 30 ] }
node b { layout [ size: 30, 30 ] }
node d { layout [ size: 30, 30 ] }
node e { layout [ size: 30, 30 ] }
node c {
  elk.layered.crossingMinimization.strategy: ${strategy}
  node c1 { layout [ size: 30, 30 ] }
  node c2 { layout [ size: 30, 30 ] }
}
edge a -> c.c1
edge b -> c.c2
edge c.c1 -> d
edge c.c2 -> e`;

describe('the median heuristic on a nested graph whose start layer holds external port dummies (#189)', () => {
  it.each(ASSERTION_MODES)('throws the NullPointerException of MedianHeuristic.java:158, %s', (_mode, assertions) => {
    expectNullPointerException(
      nestedGraph('MEDIAN_LAYER_SWEEP', 'INCLUDE_CHILDREN'),
      assertions,
      nullPropertyMessage(DOUBLE_VALUE, LNODE),
    );
  });

  it.each([
    ['the barycenter heuristic', 'LAYER_SWEEP', 'INCLUDE_CHILDREN', [188, 128]],
    ['separate layout runs', 'MEDIAN_LAYER_SWEEP', 'SEPARATE_CHILDREN', [154, 178]],
  ])('lays the graph out with %s', (_name, strategy, hierarchyHandling, size) => {
    expect(sizeOf(layoutOf(nestedGraph(strategy, hierarchyHandling)))).toEqual(size);
  });
});

/** The shared head and a 30 x 30 node of the null-valued option graphs. */
const LAYERED = 'algorithm: layered';
const node = (id: string, options = ''): string => `node ${id} { layout [ size: 30, 30 ] ${options} }`;
const partitioned = (id: string, partition: number | null): string =>
  node(id, `partitioning.partition: ${String(partition)}`);

/** `part*.elkt`: connected nodes, read by `PartitionPreprocessor`. */
const connectedPartitions = (...lines: string[]): string =>
  [LAYERED, 'partitioning.activate: true', ...lines].join('\n');

/** `mid-*.elkt`, `partmid*.elkt`: unconnected nodes in one component, so only `PartitionMidprocessor` compares them. */
const separatePartitions = (...lines: string[]): string =>
  [LAYERED, 'separateConnectedComponents: false', 'partitioning.activate: true', ...lines].join('\n');

/** `portidx-*.elkt`: a child connected to a port of its parent with the null index, on the given side. */
const externalPort = (side: string): string =>
  `${LAYERED}
node p { layout [ size: 30, 30 ]
  algorithm: layered
  portConstraints: FIXED_ORDER
  port q { layout [ size: 4, 4 ] ^port.index: null ^port.side: ${side} }
  ${node('c')}
  edge c -> q
}`;

/** `portidxh-SOUTH.elkt`: the same state under `INCLUDE_CHILDREN`, reached from `CompoundGraphPreprocessor`. */
const HIERARCHICAL_PORT = `${LAYERED}
hierarchyHandling: INCLUDE_CHILDREN
${node('a')}
node p { layout [ size: 30, 30 ]
  portConstraints: FIXED_ORDER
  port q { layout [ size: 4, 4 ] ^port.index: null ^port.side: SOUTH }
  ${node('c')}
  edge c -> q
}
edge p.q -> a`;

const NULL_BASE_VALUE = nullPropertyMessage(DOUBLE_VALUE, LGRAPH);
const NULL_PORT_INDEX = nullPropertyMessage('java.lang.Integer.doubleValue()', PROPERTY_HOLDER);
const NULL_PARTITION = nullPropertyMessage(INT_VALUE, LNODE);
const NULL_SOURCE_PARTITION =
  'Cannot invoke "java.lang.Integer.compareTo(java.lang.Integer)" because "sourcePartition" is null';
const NULL_ARGUMENT = 'Cannot read field "value" because "anotherInteger" is null';

/** `[site, graph of the probe, message of the JVM]`. */
const NULL_OPTIONS: readonly (readonly [string, string, string])[] = [
  [
    'ElkGraphImporter.java:131, a null spacing base value on the root',
    `${LAYERED}\nlayered.spacing.baseValue: null\n${node('a')}\n${node('b')}\nedge a -> b`,
    NULL_BASE_VALUE,
  ],
  [
    'ElkGraphImporter.java:351, a null spacing base value on a nested graph',
    `${LAYERED}\nhierarchyHandling: INCLUDE_CHILDREN\n${node('a')}\n` +
      `node p {\n  layered.spacing.baseValue: null\n  ${node('c')}\n}\nedge a -> p.c`,
    NULL_BASE_VALUE,
  ],
  ['LGraphUtil.java:928, a null port index on the north side', externalPort('NORTH'), NULL_PORT_INDEX],
  ['LGraphUtil.java:928, a null port index on the east side', externalPort('EAST'), NULL_PORT_INDEX],
  ['LGraphUtil.java:933, a null port index on the south side', externalPort('SOUTH'), NULL_PORT_INDEX],
  ['LGraphUtil.java:933, a null port index on the west side', externalPort('WEST'), NULL_PORT_INDEX],
  ['LGraphUtil.java:933, a null port index under INCLUDE_CHILDREN', HIERARCHICAL_PORT, NULL_PORT_INDEX],
  [
    'PartitionPreprocessor.java:99, a null partition of the source',
    connectedPartitions(partitioned('a', null), partitioned('b', 1), 'edge a -> b'),
    NULL_SOURCE_PARTITION,
  ],
  [
    'PartitionPreprocessor.java:99, a null partition of the target',
    connectedPartitions(partitioned('a', 1), partitioned('b', null), 'edge a -> b'),
    NULL_ARGUMENT,
  ],
  [
    'PartitionPreprocessor.java:107, a null partition before an unpartitioned target',
    connectedPartitions(partitioned('a', null), node('b'), 'edge a -> b'),
    NULL_PARTITION,
  ],
  [
    'PartitionPreprocessor.java:110, a null partition among the nodes compared with the source',
    connectedPartitions(partitioned('a', 1), node('b'), partitioned('c', null), 'edge a -> b', 'edge c -> b'),
    NULL_PARTITION,
  ],
  [
    'PartitionMidprocessor.java:80, the null partition first, then 1',
    separatePartitions(partitioned('a', null), partitioned('b', 1)),
    NULL_ARGUMENT,
  ],
  [
    'PartitionMidprocessor.java:80, partition 1 first, then the null one',
    separatePartitions(partitioned('n0', 1), partitioned('n1', null)),
    NULL_ARGUMENT,
  ],
  [
    'PartitionMidprocessor.java:80, the null partition after 2 and 1',
    separatePartitions(partitioned('n0', 2), partitioned('n1', 1), partitioned('n2', null)),
    NULL_ARGUMENT,
  ],
  [
    'PartitionMidprocessor.java:80, the null partition first, then 0',
    separatePartitions(partitioned('n0', null), partitioned('n1', 0)),
    NULL_ARGUMENT,
  ],
];

describe('an option whose value is null in the graph text (#190)', () => {
  describe.each(ASSERTION_MODES)('%s', (_mode, assertions) => {
    it.each(NULL_OPTIONS)('throws the NullPointerException of %s', (_site, text, message) => {
      expectNullPointerException(text, assertions, message);
    });
  });

  // `:107` and `:110` give one message, and in the two rows above the other read would throw it too. These two cases tell
  // the places apart (`plans/layered-null-unboxing/probes/graphs-review/`; the frames of the JVM are in the journal).
  it('throws at PartitionPreprocessor.java:110 for a null partition that is no source', () => {
    // without the unboxing at `:110` the edge `a -> b` is reversed and the partition sort throws NULL_ARGUMENT instead
    const text = connectedPartitions(
      partitioned('a', 1),
      node('b'),
      partitioned('c', null),
      'edge a -> b',
      'edge b -> c',
    );
    expect(() => layoutOf(text)).toThrow(new TypeError(NULL_PARTITION));
  });

  it('throws at PartitionPreprocessor.java:107 before the filter of :110 reads the same null', () => {
    const thrown = errorOf(() =>
      layoutOf(connectedPartitions(partitioned('a', null), node('b'), 'edge a -> b')),
    ) as TypeError;
    expect(thrown.message).toBe(NULL_PARTITION);
    // the source is one of the nodes `:110` reads, so only the caller of the read shows the place
    const frames = thrown.stack!.split('\n');
    const reader = frames.findIndex((frame) => frame.includes('partitionOf'));
    expect(frames[reader + 1]).toContain('PartitionPreprocessor.mustBeReversed');
  });

  // When 0, 16 or -1 comes before the null ID in the JVM's hash order, the null is the receiver of the JDK comparator and
  // the message names its local: `Cannot invoke "java.lang.Comparable.compareTo(Object)" because "c1" is null`. The port
  // throws the same class at the same place with the argument's text (decision D4, docs/conformance.md).
  it.each([0, 16, -1])(
    'throws on the null partition after %i, where only the message of the JVM differs',
    (partition) => {
      const text = separatePartitions(partitioned('n0', partition), partitioned('n1', null));
      expect(() => layoutOf(text)).toThrow(new TypeError(NULL_ARGUMENT));
    },
  );

  it.each([
    ['a null partition compared with no other', separatePartitions(partitioned('a', null), node('b')), [54, 104]],
    [
      'a null port index on a port that is not external',
      `${LAYERED}\nnode p { layout [ size: 30, 30 ]\n  portConstraints: FIXED_ORDER\n` +
        '  port q { layout [ size: 4, 4 ] ^port.index: null ^port.side: WEST }\n}',
      [58, 54],
    ],
    ['two partitions without a null', separatePartitions(partitioned('n0', 1), partitioned('n1', 2)), [104, 54]],
  ])('lays out %s as the oracle does', (_name, text, size) => {
    expect(sizeOf(layoutOf(text))).toEqual(size);
  });
});

/** `port-*.elkt`: a 30 x 30 node `a` with a port on `side` whose border offset is null, connected to `b`. */
const borderOffsetPort = (algorithm: string, portConstraints: string, side: string): string => `algorithm: ${algorithm}
node a { layout [ size: 30, 30 ]
  portConstraints: ${portConstraints}
  nodeSize.constraints: "PORTS"
  port p { layout [ size: 5, 5 ] ^port.side: ${side} ^port.borderOffset: null }
}
${node('b')}
edge a.p -> b`;

/** `port-hier.elkt`: the port belongs to a compound node under `INCLUDE_CHILDREN`. */
const HIERARCHICAL_BORDER_OFFSET = `${LAYERED}
hierarchyHandling: INCLUDE_CHILDREN
node a { layout [ size: 60, 60 ]
  portConstraints: FIXED_ORDER
  port p { layout [ size: 5, 5 ] ^port.side: EAST ^port.borderOffset: null }
  node a1 { layout [ size: 20, 20 ] }
  edge a1 -> a.p
}
${node('b')}
edge a.p -> b`;

// Graphs and runners: `plans/layered-null-unboxing/probes/` (`Bundles.java`, `graphs-bundles/port-*.elkt`).
describe('a port border offset whose value is null (#220)', () => {
  describe.each(ASSERTION_MODES)('%s', (_mode, assertions) => {
    it.each([
      ['a free port', borderOffsetPort('layered', 'FREE', 'NORTH')],
      ['a port of fixed order on the north side', borderOffsetPort('layered', 'FIXED_ORDER', 'NORTH')],
      ['a port of fixed order on the east side', borderOffsetPort('layered', 'FIXED_ORDER', 'EAST')],
      ['a port of a compound node', HIERARCHICAL_BORDER_OFFSET],
    ])('throws the NullPointerException of NodeLabelAndSizeUtilities.java:69 for %s', (_name, text) => {
      expectNullPointerException(text, assertions, nullPropertyMessage(DOUBLE_VALUE, PORT_ADAPTER));
    });
  });
});

/** `tl-*.elkt`: a top-down node of two children, with one child area option set or none. */
const topdownGraph = (nodeType: string, childArea: string): string => `topdownLayout: true
topdown.nodeType: ROOT_NODE
${LAYERED}
node p {
  ${LAYERED}
  topdownLayout: true
  topdown.nodeType: ${nodeType}
  topdown.hierarchicalNodeWidth: 100
  topdown.hierarchicalNodeAspectRatio: 1.5
  ${childArea}
  node x { layout [ size: 20, 20 ] }
  node y { layout [ size: 20, 20 ] }
}`;

// Graphs and runners: `plans/layered-null-unboxing/probes/` (`Bundles.java`, `graphs-bundles/tl-*.elkt`).
describe('LOOKAHEAD_LAYOUT with one of the two child area options (#220)', () => {
  /** The text format rejects the option, so it is set on the model, as `Bundles.java` does. */
  const lookahead = (root: ElkNode): void => {
    root
      .getChildren()
      .get(0)!
      .setProperty(CoreOptions.TOPDOWN_SIZE_APPROXIMATOR, TopdownSizeApproximator.LOOKAHEAD_LAYOUT);
  };

  describe.each(ASSERTION_MODES)('%s', (_mode, assertions) => {
    it.each([
      ['TopdownSizeApproximator.java:112, no width', topdownGraph('HIERARCHICAL_NODE', 'childAreaHeight: 100')],
      [
        'TopdownSizeApproximator.java:112, no width of a parallel node',
        topdownGraph('PARALLEL_NODE', 'childAreaHeight: 100'),
      ],
      ['TopdownSizeApproximator.java:113, no height', topdownGraph('HIERARCHICAL_NODE', 'childAreaWidth: 100')],
    ])('throws the NullPointerException of %s', (_site, text) => {
      const thrown = errorOf(() => layoutOf(text, assertions, lookahead));
      expect(thrown).toBeInstanceOf(TypeError);
      expect((thrown as TypeError).message).toBe(nullPropertyMessage(DOUBLE_VALUE, ELK_NODE));
      // `RecursiveGraphLayoutEngine.java:328` gives the same message for the same option
      expect((thrown as TypeError).stack).toContain('lookaheadLayoutSize');
    });
  });

  it('lays out the node with neither option as the oracle does', () => {
    expect(sizeOf(layoutOf(topdownGraph('HIERARCHICAL_NODE', ''), false, lookahead))).toEqual([
      189.4213562373095, 472.26406871192853,
    ]);
  });
});
