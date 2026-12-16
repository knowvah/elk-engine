// SPDX-License-Identifier: EPL-2.0
// Proof of the depth limit of the explicit-stack `dfs` of `HyperedgeDummyMerger` (mission stack-depth-ruling, #167,
// D1/D4), driven through `identifyHyperedges` as the landed twin test does. Java's `dfs` (`HyperedgeDummyMerger.java:238`)
// calls itself at `:243` and `:250`, one activation per port of the hyperedge; the loop pushes one frame per port, so
// the stack length is the Java's depth. A chain of long edge dummies, input and output port each, with the outputs wired
// to the next inputs, is one hyperedge of two ports per dummy visited in one descent.
import { describe, expect, it } from 'vitest';
import { addLayer, addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { LGraph } from '../graph/LGraph.js';
import { NodeType } from '../graph/LNodeNodeType.js';
import type { LPort } from '../graph/LPort.js';
import { HyperedgeDummyMerger } from './HyperedgeDummyMerger.js';

const PORTS_PER_DUMMY = 2;

/** The private `identifyHyperedges` of the port (it calls the loop `dfs`), read through a structural cast. */
interface Identifying {
  identifyHyperedges(graph: LGraph): void;
}

/** A chain of `ports / 2` long edge dummies, one per layer, the output of each wired to the input of the next. */
function portChain(ports: number): { graph: LGraph; all: LPort[] } {
  const graph = new LGraph();
  const all: LPort[] = [];
  let previousOut: LPort | null = null;
  for (let i = 0; i < ports / PORTS_PER_DUMMY; i++) {
    const node = addNode(graph, NodeType.LONG_EDGE);
    node.setLayer(addLayer(graph));
    const input = addPort(node, PortSide.WEST);
    const output = addPort(node, PortSide.EAST);
    if (previousOut !== null) {
      connect(previousOut, input);
    }
    previousOut = output;
    all.push(input, output);
  }
  return { graph, all };
}

const identify = (graph: LGraph): void => {
  (new HyperedgeDummyMerger() as unknown as Identifying).identifyHyperedges(graph);
};

describe('HyperedgeDummyMerger.dfs depth limit', () => {
  it("a chain of MAX_STACK_DEPTH + 2 ports throws the Java's StackOverflowError as a RangeError", () => {
    const { graph } = portChain(MAX_STACK_DEPTH + PORTS_PER_DUMMY);
    expectDepthCheck(
      thrownBy(() => {
        identify(graph);
      }),
      'HyperedgeDummyMerger.dfs',
    );
  });

  it('a chain of exactly MAX_STACK_DEPTH ports still marks every port with one index', () => {
    const { graph, all } = portChain(MAX_STACK_DEPTH);
    identify(graph);
    expect(new Set(all.map((p) => p.id))).toEqual(new Set([0]));
  });
});

// The Java recursion is bounded on a finite graph: `dfs` sets `p.id = index` on entry and recurses only into ports
// whose id is still -1, so no port is entered twice and the depth is at most the port count. In the chain it is the
// port count, which the first case reaches.
