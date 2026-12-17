// SPDX-License-Identifier: EPL-2.0
// Proof of the depth limit of the explicit-stack `dfs` of the layered `ComponentsProcessor` (mission
// stack-depth-ruling, #167, D1/D4), driven through `split` as the landed twin test does. Java's `dfs`
// (`ComponentsProcessor.java:185`) calls itself at `:212` for every connected port whose node is unvisited, one
// activation per node of a path; the loop pushes one port iterator per entered node, so the stack length is the depth.
import { describe, expect, it } from 'vitest';
import { addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { LGraph } from '../graph/LGraph.js';
import { ComponentsProcessor } from './ComponentsProcessor.js';

/** A path of `length` nodes, each connected to the next by one edge. */
function path(length: number): LGraph {
  const graph = new LGraph();
  let previous = addPort(addNode(graph));
  for (let i = 1; i < length; i++) {
    const node = addNode(graph);
    connect(previous, addPort(node));
    previous = addPort(node);
  }
  return graph;
}

describe('ComponentsProcessor.dfs depth limit', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    const graph = path(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => new ComponentsProcessor().split(graph)),
      'ComponentsProcessor.dfs',
    );
  });

  it('a path of exactly MAX_STACK_DEPTH nodes still splits into one component', () => {
    const result = new ComponentsProcessor().split(path(MAX_STACK_DEPTH));
    expect(result).toHaveLength(1);
    expect(result[0]!.getLayerlessNodes()).toHaveLength(MAX_STACK_DEPTH);
  });
});

// The Java recursion is bounded on a finite graph: `dfs` returns at once for a node whose `id` is not 0 and sets
// `id = 1` on entry, so no node is entered twice and the depth is at most the node count. On a path it is the node
// count, which the first case reaches.
