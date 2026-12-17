// SPDX-License-Identifier: EPL-2.0
// Depth limit of the explicit-stack loop of `BKCompactor.placeBlock` (`BKCompactor.java:167`, mission
// stack-depth-ruling, #167, D3/D4). The Java method calls itself for the root of the neighbouring block (`:208`), one
// activation per block of a chain of blocks that each wait for the next, so a chain longer than the limit holds is a
// `StackOverflowError` there. The loop holds one frame per activation: its depth is the length of the stack.
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../../java/lang/StackDepth.js';
import { LGraph } from '../../graph/LGraph.js';
import { LNode } from '../../graph/LNode.js';
import { Layer } from '../../graph/Layer.js';
import { InternalProperties } from '../../options/InternalProperties.js';
import { Spacings } from '../../options/Spacings.js';
import { BKAlignedLayout } from './BKAlignedLayout.js';
import { BKAlignedLayoutHDirection as HDirection } from './BKAlignedLayoutHDirection.js';
import { BKAlignedLayoutVDirection as VDirection } from './BKAlignedLayoutVDirection.js';
import { BKCompactor } from './BKCompactor.js';
import { NeighborhoodInformation } from './NeighborhoodInformation.js';

const NODE_HEIGHT = 10;

/**
 * Layers 0..n each hold a top node x_i and a bottom node y_i. The blocks are B_i = {x_i, y_(i+1)} for i < n, and every
 * other node is a block of its own. Placing B_0 needs y_1 below x_1, the root of B_1, which waits for B_2, and so on:
 * the walk holds n + 1 activations, one per block of the chain and one for the block of x_n.
 */
function compactChain(n: number): { bal: BKAlignedLayout; rootY: number } {
  const graph = new LGraph();
  graph.setProperty(InternalProperties.SPACINGS, new Spacings(graph));
  const xs: LNode[] = [];
  const ys: LNode[] = [];
  for (let i = 0; i <= n; i++) {
    const layer = new Layer(graph);
    graph.getLayers().push(layer);
    for (const target of [xs, ys]) {
      const node = new LNode(graph);
      node.setLayer(layer);
      node.getSize().y = NODE_HEIGHT;
      target.push(node);
    }
  }
  const ni = NeighborhoodInformation.buildFor(graph);
  const bal = new BKAlignedLayout(graph, ni.nodeCount, VDirection.DOWN, HDirection.RIGHT);
  for (const node of [...xs, ...ys]) {
    bal.root[node.id] = node;
    bal.align[node.id] = node;
    bal.blockSize[node.id] = NODE_HEIGHT;
  }
  for (let i = 0; i < n; i++) {
    const x = xs[i]!;
    const y = ys[i + 1]!;
    bal.align[x.id] = y;
    bal.root[y.id] = x;
    bal.align[y.id] = x;
  }
  new BKCompactor(graph, ni).horizontalCompaction(bal);
  // the position of B_0 is n steps, one step being a node height plus the vertical spacing
  const step = NODE_HEIGHT + bal.spacings.getVerticalSpacing(xs[0]!, ys[0]!);
  return { bal, rootY: n * step };
}

describe('BKCompactor.placeBlock depth limit', () => {
  it("a chain of MAX_STACK_DEPTH + 2 waiting blocks throws the Java's StackOverflowError as a RangeError", () => {
    // n blocks wait for each other: the walk holds n + 1 activations, which is MAX_STACK_DEPTH + 2 here
    expectDepthCheck(
      thrownBy(() => compactChain(MAX_STACK_DEPTH + 1)),
      'BKCompactor.placeBlock',
    );
  });

  it('a chain of waiting blocks that holds MAX_STACK_DEPTH activations is placed: the count is one per frame', () => {
    const { bal, rootY } = compactChain(MAX_STACK_DEPTH - 1);
    expect(bal.y[bal.root[0]!.id]).toBe(rootY);
  });
});

// The Java recursion is bounded: an activation sets the block's position (`bal.y[root] = 0.0`, `:177`) before it
// recurses, and a block with a position is skipped (`:174`), so a cyclic alignment cannot recurse without end. The depth
// is the longest chain of blocks, each the in-layer neighbour of the next unplaced one; oracle probes on paths, ladders
// and zigzags never drove it past depth 1, so the limit rests on the frame bound of the recursive Java.
