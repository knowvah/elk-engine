// SPDX-License-Identifier: EPL-2.0
// Phases, processors and comparators of ELK Layered that unbox a null the pipeline never gives them: a graph property it
// always sets (T2), or an element of a cut list an API caller passes (T4) (mission layered-null-unboxing, issue #205). They
// are called directly: no layout run of a graph file reaches these states. Expected
// values come from the JVM (`8bca22f4` + patches 0001-0004, JDK 21.0.1, the same output without and with `-ea`):
// `plans/layered-null-unboxing/probes/{Direct,Controls,Forbidden}.java`. Row ids are those of
// `plans/forster-null-barycenter/unboxing-audit.md`. A `NullPointerException` is a `TypeError` in the port
// (elkgraph-model D10).
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../test/helpers/layered-framework-replay.js';
import { addLayer, addNode, addPort, connect } from '../../../test/helpers/lgraph-builders.js';
import { BOOLEAN_VALUE, INT_VALUE, LGRAPH, nullPropertyMessage } from '../../../test/helpers/null-unboxing.js';
import { PortSide } from '../../core/options/PortSide.js';
import { NullElkProgressMonitor } from '../../core/util/NullElkProgressMonitor.js';
import { EnumSet } from '../../java/util/EnumSet.js';
import { Random } from '../../java/util/Random.js';
import type { LEdge } from './graph/LEdge.js';
import { LGraph } from './graph/LGraph.js';
import type { LNode } from './graph/LNode.js';
import { ModelOrderPortComparator } from './intermediate/preserveorder/ModelOrderPortComparator.js';
import { BreakingPointInserter } from './intermediate/wrapping/BreakingPointInserter.js';
import { GraphStats } from './intermediate/wrapping/GraphStats.js';
import { SingleEdgeGraphWrapper } from './intermediate/wrapping/SingleEdgeGraphWrapper.js';
import { CuttingStrategy } from './options/CuttingStrategy.js';
import { GraphProperties } from './options/GraphProperties.js';
import { GroupOrderStrategy } from './options/GroupOrderStrategy.js';
import { InternalProperties } from './options/InternalProperties.js';
import { LayeredOptions } from './options/LayeredOptions.js';
import { OrderingStrategy } from './options/OrderingStrategy.js';
import { Spacings } from './options/Spacings.js';
import { ValidifyStrategy } from './options/ValidifyStrategy.js';
import { BFSNodeOrderCycleBreaker } from './p1cycles/BFSNodeOrderCycleBreaker.js';
import { DFSNodeOrderCycleBreaker } from './p1cycles/DFSNodeOrderCycleBreaker.js';
import { GreedyModelOrderCycleBreaker } from './p1cycles/GreedyModelOrderCycleBreaker.js';
import { SCCNodeTypeCycleBreaker } from './p1cycles/SCCNodeTypeCycleBreaker.js';
import { NetworkSimplexPlacer } from './p4nodes/NetworkSimplexPlacer.js';
import { BKNodePlacer } from './p4nodes/bk/BKNodePlacer.js';

beforeAll(() => {
  registerLayered();
});

const SEED = 1;
const NODE_SIZE = 30;

const NULL_INTEGER = new TypeError(nullPropertyMessage(INT_VALUE, LGRAPH));
const NULL_BOOLEAN = new TypeError(nullPropertyMessage(BOOLEAN_VALUE, LGRAPH));

const monitor = () => new NullElkProgressMonitor();

/** `base()` of the probes: what `GraphConfigurator` and the importer set on every graph, apart from the null ones. */
function baseGraph(): LGraph {
  const graph = new LGraph();
  graph.setProperty(InternalProperties.GRAPH_PROPERTIES, EnumSet.noneOf(GraphProperties));
  graph.setProperty(InternalProperties.RANDOM, new Random(SEED));
  graph.setProperty(InternalProperties.SPACINGS, new Spacings(graph));
  return graph;
}

function orderedNode(graph: LGraph, modelOrder: number): LNode {
  const node = addNode(graph);
  node.setProperty(InternalProperties.MODEL_ORDER, modelOrder);
  return node;
}

const edgeBetween = (source: LNode, target: LNode): LEdge =>
  connect(addPort(source, PortSide.EAST), addPort(target, PortSide.WEST));

interface Maxima {
  /** `MAX_MODEL_ORDER_NODES`, absent when undefined. */
  readonly max?: number;
  /** `CB_NUM_MODEL_ORDER_GROUPS`, absent when undefined. */
  readonly groups?: number;
}

/** Two nodes with model orders 0 and 1 and an edge each way (`acyclic`: only the forward one). */
function twoNodes({ max, groups }: Maxima, enforced: boolean, acyclic = false): LGraph {
  const graph = baseGraph();
  const [a, b] = [orderedNode(graph, 0), orderedNode(graph, 1)];
  edgeBetween(a, b);
  if (!acyclic) {
    edgeBetween(b, a);
  }
  if (max !== undefined) {
    graph.setProperty(InternalProperties.MAX_MODEL_ORDER_NODES, max);
  }
  if (groups !== undefined) {
    graph.setProperty(InternalProperties.CB_NUM_MODEL_ORDER_GROUPS, groups);
  }
  if (enforced) {
    graph.setProperty(
      LayeredOptions.CONSIDER_MODEL_ORDER_GROUP_MODEL_ORDER_CB_GROUP_ORDER_STRATEGY,
      GroupOrderStrategy.ENFORCED,
    );
  }
  return graph;
}

/** `[source model order, target model order, REVERSED]` of every edge. */
const edgesOf = (graph: LGraph): (number | boolean)[][] =>
  graph
    .getLayerlessNodes()
    .flatMap((node) => [...node.getOutgoingEdges()])
    .map((edge) => [
      edge.getSource()!.getNode()!.getProperty(InternalProperties.MODEL_ORDER),
      edge.getTarget()!.getNode()!.getProperty(InternalProperties.MODEL_ORDER),
      edge.getProperty(InternalProperties.REVERSED),
    ]);

const BREAKERS = {
  greedy: () => new GreedyModelOrderCycleBreaker(),
  scc: () => new SCCNodeTypeCycleBreaker(),
  bfs: () => new BFSNodeOrderCycleBreaker(),
  dfs: () => new DFSNodeOrderCycleBreaker(),
} as const;

describe('cycle breakers on a graph without the model order maxima of the importer (B2-B7)', () => {
  it.each([
    ['B2, GreedyModelOrderCycleBreaker.java:37', 'greedy', {}, false],
    ['B2 before B3, with the number of groups set', 'greedy', { groups: 1 }, false],
    ['B3, GreedyModelOrderCycleBreaker.java:38', 'greedy', { max: 2 }, false],
    ['B4, SCCModelOrderCycleBreaker.java:97', 'scc', {}, false],
    ['B5, SCCModelOrderCycleBreaker.java:110', 'scc', { max: 2 }, false],
    ['B6, BFSNodeOrderCycleBreaker.java:199', 'bfs', {}, true],
    ['B7, DFSNodeOrderCycleBreaker.java:174', 'dfs', {}, true],
  ] as const)('%s: throws the NullPointerException of the JVM', (_row, breaker, maxima, enforced) => {
    const graph = twoNodes(maxima, enforced);
    expect(() => BREAKERS[breaker]().process(graph, monitor())).toThrow(NULL_INTEGER);
  });

  it('B4 throws on an acyclic graph too, B5 is read in the loop over the components only', () => {
    expect(() => BREAKERS.scc().process(twoNodes({}, false, true), monitor())).toThrow(NULL_INTEGER);
    const graph = twoNodes({ max: 2 }, false, true);
    BREAKERS.scc().process(graph, monitor());
    expect(edgesOf(graph)).toEqual([[0, 1, false]]);
    expect(graph.getProperty(InternalProperties.CYCLIC)).toBe(false);
  });

  it.each([
    ['greedy', { max: 2, groups: 1 }, false],
    ['scc', { max: 2, groups: 1 }, false],
    ['bfs', { max: 2 }, true],
    ['dfs', { max: 2 }, true],
  ] as const)('%s reverses the edge against the model order once its maxima are set', (breaker, maxima, enforced) => {
    const graph = twoNodes(maxima, enforced);
    BREAKERS[breaker]().process(graph, monitor());
    expect(edgesOf(graph)).toEqual([
      [0, 1, false],
      [0, 1, true],
    ]);
    expect(graph.getProperty(InternalProperties.CYCLIC)).toBe(true);
  });
});

describe('ModelOrderPortComparator by the order of the target nodes (B10, java:245)', () => {
  /** Two output ports of one node, with long-edge targets of model orders 1 and 2, compared under `PREFER_NODES`. */
  function compareTargets(max?: number): number {
    const graph = baseGraph();
    if (max !== undefined) {
      graph.setProperty(InternalProperties.MAX_MODEL_ORDER_NODES, max);
    }
    const node = orderedNode(graph, 0);
    const ports = [1, 2].map((modelOrder) => {
      const target = orderedNode(graph, modelOrder);
      const edge = edgeBetween(node, target);
      edge.setProperty(InternalProperties.MODEL_ORDER, modelOrder - 1);
      const port = edge.getSource()!;
      port.setProperty(InternalProperties.LONG_EDGE_TARGET_NODE, target);
      return port;
    });
    return new ModelOrderPortComparator(graph, [], OrderingStrategy.PREFER_NODES, null, false).compare(
      ports[0]!,
      ports[1]!,
    );
  }

  it('throws the NullPointerException of the JVM without MAX_MODEL_ORDER_NODES', () => {
    expect(() => compareTargets()).toThrow(NULL_INTEGER);
  });

  it('answers -1 with MAX_MODEL_ORDER_NODES', () => {
    expect(compareTargets(2)).toBe(-1);
  });
});

describe('node placers on a graph without NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES (B28, B29)', () => {
  /** Two 30 x 30 nodes in two layers, with one edge. */
  function layeredGraph(favorStraightEdges?: boolean): LGraph {
    const graph = baseGraph();
    const nodes = [0, 1].map(() => {
      const node = addNode(graph);
      node.getSize().x = NODE_SIZE;
      node.getSize().y = NODE_SIZE;
      node.setLayer(addLayer(graph));
      return node;
    });
    edgeBetween(nodes[0]!, nodes[1]!);
    if (favorStraightEdges !== undefined) {
      graph.setProperty(LayeredOptions.NODE_PLACEMENT_FAVOR_STRAIGHT_EDGES, favorStraightEdges);
    }
    return graph;
  }

  describe.each([
    ['B28, BKNodePlacer.java:161', () => new BKNodePlacer()],
    ['B29, NetworkSimplexPlacer.java:237', () => new NetworkSimplexPlacer()],
  ])('%s', (_row, create) => {
    it('throws the NullPointerException of the JVM', () => {
      expect(() => create().process(layeredGraph(), monitor())).toThrow(NULL_BOOLEAN);
    });

    // a control of the read only: two nodes in a row are at 0 whatever the option says (its effect: `layered-placement.json`)
    it.each([true, false])(
      'does not throw once the option is set to %s, and places both nodes at 0',
      (favorStraightEdges) => {
        const graph = layeredGraph(favorStraightEdges);
        create().process(graph, monitor());
        expect(graph.getLayers().flatMap((layer) => layer.getNodes().map((node) => node.getPosition().y))).toEqual([
          0, 0,
        ]);
      },
    );
  });
});

describe('GraphStats with a null in the forbidden cut indexes (java:311)', () => {
  const CHAIN_LENGTH = 5;
  const NULL_ELEMENT = new TypeError(
    'Cannot invoke "java.lang.Integer.intValue()" because the return value of "java.util.Iterator.next()" is null',
  );

  /** A chain of nodes, with the forbidden indexes (`plans/layered-null-unboxing/probes/Forbidden.java`). */
  function statsOf(forbidden: readonly (number | null)[]): GraphStats {
    const graph = baseGraph();
    const nodes = Array.from({ length: CHAIN_LENGTH }, () => {
      const node = addNode(graph);
      node.setLayer(addLayer(graph));
      return node;
    });
    nodes.slice(1).forEach((node, i) => edgeBetween(nodes[i]!, node));
    // the port types the list as `number[]`; a Java `List<Integer>` holds a null
    graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, forbidden as number[]);
    return new GraphStats(graph);
  }

  it.each([
    ['the only element', [null], [false, true, true, true, true]],
    ['after an index, which stays forbidden', [2, null], [false, true, false, true, true]],
  ])('throws the NullPointerException of the JVM: %s', (_name, forbidden, cutsAllowed) => {
    const stats = statsOf(forbidden);
    expect(() => stats.getCutsAllowed()).toThrow(NULL_ELEMENT);
    // the array exists by then, so a second call answers it as far as it got
    expect(stats.getCutsAllowed()).toEqual(cutsAllowed);
  });

  it('forbids the listed index without a null', () => {
    expect(statsOf([2]).getCutsAllowed()).toEqual([false, true, false, true, true]);
  });
});

/**
 * A null element of `WRAPPING_CUTTING_CUTS` (row C7). The option has no text parser, so only an API caller can build the
 * list. Every case is a chain of eight 30 x 30 nodes under `MANUAL`, and the place in its title is the JVM's.
 */
describe('graph wrapping with a null in the manual cut list (C7)', () => {
  const CHAIN_LENGTH = 8;
  const ONLY_NULL = [null];
  const NULL_AFTER_A_CUT = [2, null];
  const nullInteger = (source: string): TypeError =>
    new TypeError(`Cannot invoke "java.lang.Integer.intValue()" because ${source} is null`);
  const NEXT = nullInteger('the return value of "java.util.Iterator.next()"');
  const GET = nullInteger('the return value of "java.util.List.get(int)"');
  const CUT_IDX = nullInteger('"cutIdx"');

  function chain(cuts: readonly (number | null)[], validify: ValidifyStrategy, improveCuts: boolean): LGraph {
    const graph = baseGraph();
    const nodes = Array.from({ length: CHAIN_LENGTH }, () => {
      const node = addNode(graph);
      node.getSize().x = NODE_SIZE;
      node.getSize().y = NODE_SIZE;
      node.setLayer(addLayer(graph));
      return node;
    });
    nodes.slice(1).forEach((node, i) => edgeBetween(nodes[i]!, node));
    graph.setProperty(LayeredOptions.WRAPPING_CUTTING_STRATEGY, CuttingStrategy.MANUAL);
    // the port types the list as `number[]`; a Java `List<Integer>` holds a null
    graph.setProperty(LayeredOptions.WRAPPING_CUTTING_CUTS, cuts as number[]);
    graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_STRATEGY, validify);
    graph.setProperty(LayeredOptions.WRAPPING_MULTI_EDGE_IMPROVE_CUTS, improveCuts);
    return graph;
  }

  it.each([
    ['SingleEdgeGraphWrapper.java:234', ONLY_NULL, ValidifyStrategy.NO, NEXT],
    ['SingleEdgeGraphWrapper.java:243', NULL_AFTER_A_CUT, ValidifyStrategy.NO, NEXT],
    ['SingleEdgeGraphWrapper.java:132', ONLY_NULL, ValidifyStrategy.GREEDY, NEXT],
    ['SingleEdgeGraphWrapper.java:132', NULL_AFTER_A_CUT, ValidifyStrategy.GREEDY, NEXT],
    ['SingleEdgeGraphWrapper.java:187', ONLY_NULL, ValidifyStrategy.LOOK_BACK, GET],
    ['SingleEdgeGraphWrapper.java:206', NULL_AFTER_A_CUT, ValidifyStrategy.LOOK_BACK, GET],
  ] as const)('SingleEdgeGraphWrapper throws at %s for %j, %s', (_site, cuts, validify, error) => {
    expect(() => new SingleEdgeGraphWrapper().process(chain(cuts, validify, false), monitor())).toThrow(error);
  });

  it.each([
    ['BreakingPointInserter.java:131', ONLY_NULL, ValidifyStrategy.NO, false, NEXT],
    ['BreakingPointInserter.java:234', NULL_AFTER_A_CUT, ValidifyStrategy.NO, false, NEXT],
    ['SingleEdgeGraphWrapper.java:132', ONLY_NULL, ValidifyStrategy.GREEDY, false, NEXT],
    ['SingleEdgeGraphWrapper.java:132', NULL_AFTER_A_CUT, ValidifyStrategy.GREEDY, false, NEXT],
    ['SingleEdgeGraphWrapper.java:187', ONLY_NULL, ValidifyStrategy.LOOK_BACK, false, GET],
    ['SingleEdgeGraphWrapper.java:206', NULL_AFTER_A_CUT, ValidifyStrategy.LOOK_BACK, false, GET],
    ['BreakingPointInserter.java:256', ONLY_NULL, ValidifyStrategy.NO, true, CUT_IDX],
    ['BreakingPointInserter.java:256', NULL_AFTER_A_CUT, ValidifyStrategy.NO, true, CUT_IDX],
    ['BreakingPointInserter.java:256', ONLY_NULL, ValidifyStrategy.GREEDY, true, CUT_IDX],
    ['BreakingPointInserter.java:256', NULL_AFTER_A_CUT, ValidifyStrategy.GREEDY, true, CUT_IDX],
    ['BreakingPointInserter.java:256', ONLY_NULL, ValidifyStrategy.LOOK_BACK, true, CUT_IDX],
    ['BreakingPointInserter.java:256', NULL_AFTER_A_CUT, ValidifyStrategy.LOOK_BACK, true, CUT_IDX],
  ] as const)(
    'BreakingPointInserter throws at %s for %j, %s, improve cuts %s',
    (_site, cuts, validify, improveCuts, error) => {
      expect(() => new BreakingPointInserter().process(chain(cuts, validify, improveCuts), monitor())).toThrow(error);
    },
  );
});
