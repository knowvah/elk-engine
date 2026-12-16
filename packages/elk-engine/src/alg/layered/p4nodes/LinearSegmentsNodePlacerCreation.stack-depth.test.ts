// SPDX-License-Identifier: EPL-2.0
// Depth limit of the N6 loop of `fillSegment` (`LinearSegmentsNodePlacer.java:466`, mission stack-depth-ruling, #167,
// D3/D4). The Java method recurses once per dummy of a long edge (`:498`), so a long edge of more dummies than the
// limit holds is a `StackOverflowError` there (oracle probe P9: it overflows at 100,002 dummies). The loop counts one
// activation per iteration, one per node added to the segment.
import { describe, expect, it } from 'vitest';
import { addLayer, addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { LGraph } from '../graph/LGraph.js';
import type { LNode } from '../graph/LNode.js';
import { NodeType } from '../graph/LNodeNodeType.js';
import { LinearSegmentsNodePlacerLinearSegment as LinearSegment } from './LinearSegmentsNodePlacerLinearSegment.js';
import { fillSegment } from './LinearSegmentsNodePlacerCreation.js';

/** The first node of a chain of `length` LONG_EDGE dummies, one per layer, each connected to the next. */
function longEdge(length: number): LNode {
  const graph = new LGraph();
  let first: LNode | null = null;
  let previousOut = null;
  for (let i = 0; i < length; i++) {
    const node = addNode(graph, NodeType.LONG_EDGE);
    node.setLayer(addLayer(graph));
    node.id = -1;
    first ??= node;
    const input = addPort(node);
    const output = addPort(node);
    if (previousOut !== null) {
      connect(previousOut, input);
    }
    previousOut = output;
  }
  return first!;
}

describe('LinearSegmentsNodePlacer.fillSegment depth limit (N6)', () => {
  it("a long edge of MAX_STACK_DEPTH + 2 dummies throws the Java's StackOverflowError as a RangeError", () => {
    const first = longEdge(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => fillSegment(first, new LinearSegment())),
      'fillSegment',
    );
  });

  it('a long edge of MAX_STACK_DEPTH dummies still fills one segment: the count is one per node', () => {
    const first = longEdge(MAX_STACK_DEPTH);
    const segment = new LinearSegment();
    expect(fillSegment(first, segment)).toBe(true);
    expect(segment.nodes).toHaveLength(MAX_STACK_DEPTH);
  });
});

// The Java recursion is bounded by the dummies of one long edge: each activation fills one node (`node.id = segment.id`)
// before it recurses, and a node with an id is refused at once (`:471`), so a cyclic graph cannot recurse without end.
// The depth is the layer count a long edge spans, and the limit stops what the recursive Java overflows on first.
