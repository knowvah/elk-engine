// SPDX-License-Identifier: EPL-2.0
// Proof of the depth limit of the explicit-stack `promoteNode` of `NodePromotionHeuristic` (mission stack-depth-ruling,
// #167, D1/D4), called directly as the landed twin test does. Java's `promoteNode` (`NodePromotion.java:629`) calls
// itself at `:677` for every preceding node in the layer above; the loop pushes one frame per call, and each call pushes
// exactly one, so the stack length is the Java's depth. Promoting the last node of a chain of one node per layer
// recurses through the whole chain.
import { describe, expect, it } from 'vitest';
import { addLayer, addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { LGraph } from '../graph/LGraph.js';
import type { LNode } from '../graph/LNode.js';
import { NodePromotionStrategy } from '../options/NodePromotionStrategy.js';
import { promoteNode } from './NodePromotionHeuristic.js';
import { precalculateAndSetInformation } from './NodePromotionPrecalculation.js';
import { NodePromotionState } from './NodePromotionState.js';

/** A chain of `nodeCount` nodes, one per layer, each wired to the next. */
function chain(nodeCount: number): LGraph {
  const graph = new LGraph();
  let previous: LNode | null = null;
  for (let i = 0; i < nodeCount; i++) {
    const node = addNode(graph);
    node.setLayer(addLayer(graph));
    graph.getLayerlessNodes().pop();
    if (previous !== null) {
      connect(addPort(previous), addPort(node));
    }
    previous = node;
  }
  return graph;
}

function preparedState(graph: LGraph): NodePromotionState {
  const state = new NodePromotionState();
  state.masterGraph = graph;
  state.promotionStrategy = NodePromotionStrategy.NIKOLOV;
  precalculateAndSetInformation(state);
  return state;
}

describe('NodePromotionHeuristic.promoteNode depth limit', () => {
  it("a chain of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    const state = preparedState(chain(MAX_STACK_DEPTH + 2));
    const last = state.nodes[MAX_STACK_DEPTH + 1]!;
    expectDepthCheck(
      thrownBy(() => promoteNode(state, last)),
      'promoteNode',
    );
  });

  it('a chain of exactly MAX_STACK_DEPTH nodes still promotes its last node', () => {
    const state = preparedState(chain(MAX_STACK_DEPTH));
    const result = promoteNode(state, state.nodes[MAX_STACK_DEPTH - 1]!);
    expect(result.getSecond()).toBeTypeOf('boolean');
  });

  it('a chain of exactly MAX_STACK_DEPTH nodes promotes every node of the chain by one layer', () => {
    // The layer ids are reversed (`NodePromotion.java:280`, `:298`): node i sits at `MAX_STACK_DEPTH - 1 - i`, the last at 0.
    // Every activation sets its node one layer up (`:683`) and adds its out-minus-in degree (`:684`): +1 for the head,
    // -1 for the last node, 0 between, so the sum is 0. Every layer holds one node, so no width exceeds the maximum
    // width 1 (`:663`), and the head's promotion opens one layer above the topmost (`:646`).
    const state = preparedState(chain(MAX_STACK_DEPTH));
    const result = promoteNode(state, state.nodes[MAX_STACK_DEPTH - 1]!);
    expect(result.getFirst()).toBe(0);
    expect(result.getSecond()).toBe(true);
    expect(state.layers.filter((layer, i) => layer !== MAX_STACK_DEPTH - i)).toEqual([]);
    expect(state.maxHeight).toBe(MAX_STACK_DEPTH + 1);
  });
});

// The Java recursion is bounded on an acyclic layering: `promoteNode` recurses only into a preceding node whose layer
// equals the caller's new layer, and each call raises the layer of its node by one, so a call chain climbs the layers
// and ends at the topmost one. The depth is at most the layer count, which a chain of one node per layer reaches.
