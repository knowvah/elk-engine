// SPDX-License-Identifier: EPL-2.0
// Depth limit of the N6 loop of `follow` (`NetworkSimplexPlacer.java:1248`, mission stack-depth-ruling, #167, D3/D4).
// The Java method returns `follow(incident, other, path)` (`:1265`) along a long edge, one activation per edge it walks,
// so a long edge of more dummies than the limit holds is a `StackOverflowError` there (oracle probe P10: it overflows
// at 100,002 dummies). The loop counts one activation per iteration, one per edge added to the path.
import { describe, expect, it } from 'vitest';
import { PortSide } from '../../../core/options/PortSide.js';
import { addLayer, addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { EnumSet } from '../../../java/util/EnumSet.js';
import { LGraph } from '../graph/LGraph.js';
import { GraphProperties } from '../options/GraphProperties.js';
import { InternalProperties } from '../options/InternalProperties.js';
import type { Path } from './NetworkSimplexPlacerPath.js';
import { getNodeState, identifyPaths, markEdgeCrossings } from './NetworkSimplexPlacerPaths.js';
import { NetworkSimplexPlacerState } from './NetworkSimplexPlacerState.js';

/** A chain of `length` nodes, one per layer, each connected to the next; the first and the last are leaves. */
function chain(length: number): LGraph {
  const graph = new LGraph();
  graph.setProperty(InternalProperties.GRAPH_PROPERTIES, EnumSet.noneOf(GraphProperties));
  let previousEast = null;
  for (let i = 0; i < length; i++) {
    const node = addNode(graph);
    node.setLayer(addLayer(graph));
    graph.getLayerlessNodes().pop();
    const west = addPort(node, PortSide.WEST);
    const east = addPort(node, PortSide.EAST);
    if (previousEast !== null) {
      connect(previousEast, west);
    }
    previousEast = east;
  }
  return graph;
}

/** The state `identifyPaths` receives: ids, node states and crossings (the placer's `prepare`). */
function pathState(graph: LGraph): NetworkSimplexPlacerState {
  const s = new NetworkSimplexPlacerState();
  s.lGraph = graph;
  let nodeIdx = 0;
  let edgeIdx = 0;
  for (const layer of graph) {
    for (const node of layer) {
      node.id = nodeIdx++;
      for (const e of node.getOutgoingEdges()) {
        e.id = edgeIdx++;
      }
    }
  }
  s.nodeCount = nodeIdx;
  s.edgeCount = edgeIdx;
  s.nodeState = graph
    .getLayers()
    .flatMap((l) => l.getNodes())
    .map((n) => getNodeState(n));
  markEdgeCrossings(s);
  return s;
}

/** `identifyPaths` over a chain with `dummies` inner nodes: `follow` walks it from the first leaf, one iteration per edge. */
function followLongEdge(dummies: number): Path[] {
  return identifyPaths(pathState(chain(dummies + 2)));
}

describe('NetworkSimplexPlacer.follow depth limit (N6)', () => {
  it("a long edge of MAX_STACK_DEPTH + 2 dummies throws the Java's StackOverflowError as a RangeError", () => {
    expectDepthCheck(
      thrownBy(() => followLongEdge(MAX_STACK_DEPTH + 2)),
      'at follow',
    );
  });

  it("a long edge of MAX_STACK_DEPTH + 1 dummies (MAX_STACK_DEPTH + 2 activations) throws the Java's StackOverflowError as a RangeError", () => {
    // the activation count of every other site's case: one edge more than the dummies, one activation per edge
    expectDepthCheck(
      thrownBy(() => followLongEdge(MAX_STACK_DEPTH + 1)),
      'at follow',
    );
  });

  it('a long edge of MAX_STACK_DEPTH - 1 dummies is walked to its end: the count is one per edge', () => {
    // MAX_STACK_DEPTH edges: the last activation holds the depth MAX_STACK_DEPTH, which is still within the limit
    const paths = followLongEdge(MAX_STACK_DEPTH - 1);
    expect(paths).toHaveLength(1);
    expect(paths[0]!.size()).toBe(MAX_STACK_DEPTH);
  });
});

// The Java recursion is bounded: an activation marks its node VISITED before it recurses (`:1260`) and the next one
// stops at a VISITED node (`:1254`), so a cyclic graph cannot recurse without end. The depth is the number of layers a
// path of long-edge dummies spans, and the limit stops what the recursive Java overflows on first.
