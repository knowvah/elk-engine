// SPDX-License-Identifier: EPL-2.0
// Depth limit of the explicit-stack walk of `HyperEdgeSegment.addPortPositions` (`HyperEdgeSegment.java:123`, mission
// stack-depth-ruling, #167, D3/D4). The Java method calls itself for every connected port that has no segment yet
// (`:141`), one activation per port on the path of the walk, so a hyperedge whose walk is deeper than the limit holds
// is a `StackOverflowError` there. The loop holds one iterator per activation: its depth is the length of `pending`.
import { describe, expect, it } from 'vitest';
import { PortSide } from '../../../../core/options/PortSide.js';
import { expectDepthCheck, thrownBy } from '../../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../../java/lang/StackDepth.js';
import { LEdge } from '../../graph/LEdge.js';
import { LGraph } from '../../graph/LGraph.js';
import { LNode } from '../../graph/LNode.js';
import { LPort } from '../../graph/LPort.js';
import { WestToEastRoutingStrategy } from './direction/WestToEastRoutingStrategy.js';
import { HyperEdgeSegment } from './HyperEdgeSegment.js';

function portOn(node: LNode, side: PortSide): LPort {
  const port = new LPort();
  port.setNode(node);
  port.setSide(side);
  return port;
}

/** A path of `length` ports alternating EAST and WEST, each connected to the next: the walk from the first is `length` deep. */
function portPath(length: number): LPort[] {
  const graph = new LGraph();
  const ports: LPort[] = [];
  for (let i = 0; i < length; i++) {
    ports.push(portOn(new LNode(graph), i % 2 === 0 ? PortSide.EAST : PortSide.WEST));
    if (i > 0) {
      const edge = new LEdge();
      edge.setSource(ports[i - 1]!);
      edge.setTarget(ports[i]!);
    }
  }
  return ports;
}

describe('HyperEdgeSegment.addPortPositions depth limit', () => {
  it("a chain of MAX_STACK_DEPTH + 2 connected ports throws the Java's StackOverflowError as a RangeError", () => {
    const ports = portPath(MAX_STACK_DEPTH + 2);
    const segment = new HyperEdgeSegment(new WestToEastRoutingStrategy());
    expectDepthCheck(
      thrownBy(() => {
        segment.addPortPositions(ports[0]!, new Map());
      }),
      'HyperEdgeSegment.addPortPositions',
    );
  });

  it('a chain of MAX_STACK_DEPTH connected ports is walked to its end: the count is one per port', () => {
    const ports = portPath(MAX_STACK_DEPTH);
    const segment = new HyperEdgeSegment(new WestToEastRoutingStrategy());
    segment.addPortPositions(ports[0]!, new Map());
    expect(segment.getPorts()).toHaveLength(MAX_STACK_DEPTH);
  });
});

// The Java recursion is bounded: an activation records its port in `hyperEdgeSegmentMap` (`:124`) before it recurses,
// and a port with an entry is not entered again (`:140`), so a cyclic hyperedge cannot recurse without end. The depth
// is the length of the longest simple path the walk takes through the ports of one hyperedge, and the limit stops what
// the recursive Java overflows on first (in the oracle the hyperedge merger overflows before this walk is reached).
