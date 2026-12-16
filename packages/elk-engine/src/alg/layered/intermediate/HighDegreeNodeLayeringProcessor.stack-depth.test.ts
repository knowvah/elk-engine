// SPDX-License-Identifier: EPL-2.0
// Proof of the depth limit of the explicit-stack `isTreeRoot` and `moveTree` of `HighDegreeNodeLayeringProcessor`
// (mission stack-depth-ruling, #167, D1/D4), called directly through their private names as the landed twin test does
// for `moveTree`. A path of nodes is a tree of one branch per node. Java's `isTreeRoot`
// (`HighDegreeNodeLayeringProcessor.java:330`, self-call `:355`) holds one activation per node down to the leaf, before
// any height check runs on the way back; Java's `moveTree` (`:252`, self-call `:263`) holds one activation per node.
import { describe, expect, it } from 'vitest';
import { addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { MAX_VALUE as INTEGER_MAX_VALUE } from '../../../java/lang/JavaInteger.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import type { LEdge } from '../graph/LEdge.js';
import { LGraph } from '../graph/LGraph.js';
import type { LNode } from '../graph/LNode.js';
import { Layer } from '../graph/Layer.js';
import { HighDegreeNodeLayeringProcessor } from './HighDegreeNodeLayeringProcessor.js';

const DEGREE_THRESHOLD = 3;
const NO_HEIGHT_LIMIT = INTEGER_MAX_VALUE;

/** The private members of the processor under proof (test-only access, as the landed twin test reads `moveTree`). */
type Selector = (node: LNode) => Iterable<LEdge>;
interface Internals {
  degreeThreshold: number;
  treeHeightThreshold: number;
  isTreeRoot(root: LNode, ancestorEdges: Selector, descendantEdges: Selector): number;
  moveTree(root: LNode, edgesFun: Selector, layers: readonly Layer[]): void;
}

/** A path `nodes[0] -> nodes[1] -> ... -> nodes[length - 1]` in a graph without layers. */
function path(length: number): { graph: LGraph; nodes: LNode[] } {
  const graph = new LGraph();
  const nodes = Array.from({ length }, () => addNode(graph));
  nodes.slice(1).forEach((node, i) => connect(addPort(nodes[i]!), addPort(node)));
  return { graph, nodes };
}

function processor(): Internals {
  const internals = new HighDegreeNodeLayeringProcessor() as unknown as Internals;
  internals.degreeThreshold = DEGREE_THRESHOLD;
  internals.treeHeightThreshold = NO_HEIGHT_LIMIT;
  return internals;
}

const outgoing: Selector = (n) => n.getOutgoingEdges();
const incoming: Selector = (n) => n.getIncomingEdges();

describe('HighDegreeNodeLayeringProcessor.isTreeRoot depth limit', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    const { nodes } = path(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => processor().isTreeRoot(nodes[MAX_STACK_DEPTH + 1]!, outgoing, incoming)),
      'HighDegreeNodeLayeringProcessor.isTreeRoot',
    );
  });

  it('a path of exactly MAX_STACK_DEPTH nodes still has the height of the path', () => {
    const { nodes } = path(MAX_STACK_DEPTH);
    expect(processor().isTreeRoot(nodes[MAX_STACK_DEPTH - 1]!, outgoing, incoming)).toBe(MAX_STACK_DEPTH);
  });
});

describe('HighDegreeNodeLayeringProcessor.moveTree depth limit', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    const { graph, nodes } = path(MAX_STACK_DEPTH + 2);
    const layers = nodes.map(() => new Layer(graph));
    expectDepthCheck(
      thrownBy(() => {
        processor().moveTree(nodes[0]!, outgoing, layers);
      }),
      'HighDegreeNodeLayeringProcessor.moveTree',
    );
  });

  it('a path of exactly MAX_STACK_DEPTH nodes still moves node i to layer i', () => {
    const { graph, nodes } = path(MAX_STACK_DEPTH);
    const layers = nodes.map(() => new Layer(graph));
    processor().moveTree(nodes[0]!, outgoing, layers);
    expect(nodes[MAX_STACK_DEPTH - 1]!.getLayer()).toBe(layers[MAX_STACK_DEPTH - 1]);
  });
});

// The Java recursions are bounded only by the input. A tree has no cycle, so `moveTree` ends at its leaves, and
// `isTreeRoot` ends at a leaf, a high degree node or a node with more than one parent. A cyclic input would not end in
// either: `moveTree` and `isTreeRoot` keep no visited mark, and the one-parent test of `isTreeRoot` does not exclude a
// ring. On a path the depth is the node count, which the first case of each method reaches. `isTreeRoot` pushes no
// frame for a leaf, so its frame count is one below the Java's activation count.
