// SPDX-License-Identifier: EPL-2.0
// Depth limit of the explicit-stack loop of `BarycenterHeuristic.calculateBarycenter` (`BarycenterHeuristic.java:218`,
// mission stack-depth-ruling, #167, D3/D4). The Java method calls itself for a fixed node in its own layer (`:243`) and
// for a barycenter associate (`:264`), one activation per node of a chain of in-layer dependencies, so a chain longer
// than the limit holds is a `StackOverflowError` there. The loop holds one frame per activation: its depth is the length
// of the stack.
import { describe, expect, it } from 'vitest';
import { addLayer, addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { Random } from '../../../java/util/Random.js';
import { LGraph } from '../graph/LGraph.js';
import type { LNode } from '../graph/LNode.js';
import { PortType } from '../options/PortType.js';
import { BarycenterHeuristic } from './BarycenterHeuristic.js';
import type { BarycenterHeuristicBarycenterState } from './BarycenterHeuristicBarycenterState.js';
import { ForsterConstraintResolver } from './ForsterConstraintResolver.js';
import { init } from './counting/IInitializable.js';
import { NodeRelativePortDistributor } from './NodeRelativePortDistributor.js';

const SEED = 1;
/** Half of Java's `RANDOM_AMOUNT` (`BarycenterHeuristic.java:204`, `0.07f`): the bound of the perturbation of `:275`. */
const HALF_RANDOM_AMOUNT = Math.fround(0.07) / 2;

/** Exposes the protected members under test. */
class Probe extends BarycenterHeuristic {
  states(node: LNode): BarycenterHeuristicBarycenterState {
    return this.stateOf(node);
  }

  calculate(nodes: LNode[], forward: boolean): void {
    this.calculateBarycenters(nodes, forward);
  }
}

/** Layer one holds `source`; layer two holds a chain n0 -> n1 -> ... -> n(count-1) of in-layer edges, n0 fed by it. */
function chainOfInLayerEdges(count: number): { chain: LNode[]; heuristic: Probe; rank: number } {
  const graph = new LGraph();
  const fixed = addLayer(graph);
  const free = addLayer(graph);
  const source = addNode(graph);
  source.setLayer(fixed);
  const sourcePort = addPort(source, PortSide.EAST);
  let previousEast = sourcePort;
  for (let i = 0; i < count; i++) {
    const node = addNode(graph);
    node.setLayer(free);
    connect(previousEast, addPort(node, PortSide.WEST));
    previousEast = addPort(node, PortSide.EAST);
  }
  const order = graph.toNodeArray();
  const distributor = new NodeRelativePortDistributor(order.length);
  const resolver = new ForsterConstraintResolver(order);
  const heuristic = new Probe(resolver, new Random(SEED), distributor, order);
  init([distributor, resolver, heuristic], order);
  distributor.calculatePortRanks(order[0]!, PortType.OUTPUT);
  return { chain: order[1]!, heuristic, rank: distributor.getPortRanks()[sourcePort.id]! };
}

/** Calculates the barycenters from the last node of the chain: the Java recursion runs `count` deep at once. */
function calculateFromLastNode(count: number): { chain: LNode[]; heuristic: Probe; rank: number } {
  const setup = chainOfInLayerEdges(count);
  setup.heuristic.calculate([...setup.chain].reverse(), true);
  return setup;
}

describe('BarycenterHeuristic.calculateBarycenter depth limit (C7)', () => {
  it("a chain of MAX_STACK_DEPTH + 2 in-layer dependencies throws the Java's StackOverflowError as a RangeError", () => {
    expectDepthCheck(
      thrownBy(() => calculateFromLastNode(MAX_STACK_DEPTH + 2)),
      'calculateBarycenter',
    );
  });

  it('a chain of MAX_STACK_DEPTH in-layer dependencies is calculated: the count is one per frame', () => {
    const { chain, heuristic } = calculateFromLastNode(MAX_STACK_DEPTH);
    // every node collected the rank of the one fixed port of the chain's head, through its predecessors
    expect(heuristic.states(chain[MAX_STACK_DEPTH - 1]!).degree).toBe(1);
    expect(heuristic.states(chain[0]!).barycenter).not.toBeNull();
  });

  it("a chain of MAX_STACK_DEPTH in-layer dependencies gives the head its fixed port's rank, perturbed", () => {
    // The head's one fixed port is the source's (`:250`, degree 1); `:275` adds `nextFloat() * 0.07f - 0.035f`, so the
    // barycenter (`:276`) lies within half of RANDOM_AMOUNT of the rank
    const { chain, heuristic, rank } = calculateFromLastNode(MAX_STACK_DEPTH);
    const head = heuristic.states(chain[0]!);
    expect(head.degree).toBe(1);
    expect(Math.abs(head.barycenter! - rank)).toBeLessThanOrEqual(HALF_RANDOM_AMOUNT);
  });
});

// The Java recursion is bounded: an activation sets `visited` (`:225`) before it recurses and a visited node returns at
// once, so a cyclic dependency cannot recurse without end. The depth is the longest chain of nodes in one layer, each a
// fixed node or barycenter associate of the next, and the limit stops what the recursive Java overflows on first (the
// frame bound; no oracle layout reached it).
