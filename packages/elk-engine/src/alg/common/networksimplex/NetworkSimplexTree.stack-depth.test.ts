// SPDX-License-Identifier: EPL-2.0
// Mission stack-depth-ruling (#167, D1, D4): `tightTreeDFS` and `postorderTraversal` stand in for Java's recursive
// `NetworkSimplex.tightTreeDFS` (NetworkSimplex.java:520) and `postorderTraversal` (NetworkSimplex.java:586), so each
// checks the depth after every frame push, as the JVM throws a StackOverflowError.
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { NEdge } from './NEdge.js';
import { NGraph } from './NGraph.js';
import { NNode } from './NNode.js';
import { NetworkSimplexState } from './NetworkSimplexState.js';
import { postorderTraversal, tightTreeDFS } from './NetworkSimplexTree.js';

const PATH_LENGTH = MAX_STACK_DEPTH + 2;

interface Path {
  readonly state: NetworkSimplexState;
  readonly root: NNode;
}

/** A path of `length` nodes on consecutive layers, every edge tight and already a tree edge (so both walks follow it). */
function buildTreePath(length: number): Path {
  const graph = new NGraph();
  const nodes: NNode[] = [];
  for (let i = 0; i < length; i++) {
    const node = NNode.of().id(i).create(graph);
    node.internalId = i;
    node.layer = i;
    nodes.push(node);
  }
  const edges: NEdge[] = [];
  for (let i = 0; i < length - 1; i++) {
    const edge = NEdge.of()
      .source(nodes[i] as NNode)
      .target(nodes[i + 1] as NNode)
      .delta(1)
      .create();
    edge.internalId = i;
    edge.treeEdge = true;
    edges.push(edge);
  }
  const state = new NetworkSimplexState(graph);
  state.edges = edges;
  state.edgeVisited = new Array<boolean>(edges.length).fill(false);
  state.poID = new Array<number>(length).fill(0);
  state.lowestPoID = new Array<number>(length).fill(0);
  state.postOrder = 1;
  return { state, root: nodes[0] as NNode };
}

describe('NetworkSimplexTree: the depth limit of the explicit-stack walks', () => {
  it(`tightTreeDFS: a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError`, () => {
    const { state, root } = buildTreePath(PATH_LENGTH);
    expectDepthCheck(
      thrownBy(() => tightTreeDFS(state, root)),
      'tightTreeDFS',
    );
  });

  it(`postorderTraversal: a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError`, () => {
    const { state, root } = buildTreePath(PATH_LENGTH);
    expectDepthCheck(
      thrownBy(() => postorderTraversal(state, root)),
      'postorderTraversal',
    );
  });

  it('a path of MAX_STACK_DEPTH nodes opens MAX_STACK_DEPTH activations and completes', () => {
    const { state, root } = buildTreePath(MAX_STACK_DEPTH);
    expect(tightTreeDFS(state, root)).toBe(MAX_STACK_DEPTH);
    state.edgeVisited.fill(false);
    expect(postorderTraversal(state, root)).toBe(1);
    expect(state.postOrder).toBe(MAX_STACK_DEPTH + 1);
  });

  // Neither walk can run without end: `tightTreeDFS` marks an edge visited before it follows it and `postorderTraversal`
  // only follows unvisited tree edges, so each edge opens at most one activation and the Java recursion is bounded by
  // the edge count. The port still checks the depth (StackDepth.checkStackDepth, D1).
});
