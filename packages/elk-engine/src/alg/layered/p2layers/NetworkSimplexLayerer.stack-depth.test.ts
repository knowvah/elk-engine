// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { buildPathGraph } from '../../../../test/helpers/path-graphs.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import type { LNode } from '../graph/LNode.js';
import { NetworkSimplexLayerer } from './NetworkSimplexLayerer.js';

/** The private method `connectedComponents` the case reaches into; it runs `connectedComponentsDFS` per component. */
interface NetworkSimplexInternals {
  connectedComponents(nodes: LNode[]): LNode[][];
}

/**
 * Runs the connected-components determination on a path of `nodeCount` nodes, which descends the whole path from its
 * first node. `process` would then run the network simplex on the path, which the case does not need: the depth is
 * reached, or not, inside `connectedComponentsDFS` (Java `NetworkSimplexLayerer.java:153`).
 */
function componentsOfPath(nodeCount: number): LNode[][] {
  const built = buildPathGraph(nodeCount);
  return (new NetworkSimplexLayerer() as unknown as NetworkSimplexInternals).connectedComponents(built.nodes);
}

describe('NetworkSimplexLayerer stack depth (issue #167)', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    // the first node starts `connectedComponentsDFS`, and every unvisited opposite node recurses (Java `:165`)
    expectDepthCheck(
      thrownBy(() => componentsOfPath(MAX_STACK_DEPTH + 2)),
      'NetworkSimplexLayerer.connectedComponentsDFS',
    );
  });

  it('a path of MAX_STACK_DEPTH nodes holds exactly MAX_STACK_DEPTH activations and completes', () => {
    const components = componentsOfPath(MAX_STACK_DEPTH);
    expect(components).toHaveLength(1);
    expect(components[0]).toHaveLength(MAX_STACK_DEPTH);
  });
});

// The Java recursion ends on the `nodeVisited` mark, which `connectedComponentsDFS` sets on entry and tests before
// each recursive call, so every node is entered at most once and the depth is at most the node count, on any input
// (cyclic or not). Only a connected component of more than MAX_STACK_DEPTH nodes whose DFS path is that long reaches
// the limit, as the JVM's StackOverflowError does on the oracle at 100,002 (decision D5, probes P1 and P3b).
