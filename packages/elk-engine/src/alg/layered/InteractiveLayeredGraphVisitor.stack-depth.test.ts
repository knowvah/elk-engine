// SPDX-License-Identifier: EPL-2.0
// Proof of the depth limit of the explicit-stack `shiftOtherNodes` of `InteractiveLayeredGraphVisitorLayers` (mission
// stack-depth-ruling, #167, D1/D4), called directly as the landed twin test does. Java's `shiftOtherNodes`
// (`InteractiveLayeredGraphVisitor.java:363`) calls itself at `:415` and `:416` for the node it just shifted into the
// next layer; the loop pushes one frame per activation, so the stack length is the Java's depth.
//
// The input is one node with a self-loop edge, in layer 0 of a list of empty layers: each activation shifts the node one
// layer on and recurses into that layer, so `L` layers give `L` activations. A chain of edges would reach the same depth,
// but every activation scans all contained edges of the parent (`collectEdges`), so a chain costs quadratic time:
// measured 1.7 s at 2,000 nodes, 3.5 s at 4,000 and 14 s at 8,000 on the planning machine, about 2,200 s projected at
// `MAX_STACK_DEPTH + 2` (stop 10 of the mission). One edge keeps each activation constant and the case under a second.
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../java/lang/StackDepth.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { shiftOtherNodes } from './InteractiveLayeredGraphVisitorLayers.js';

/** One node with a self-loop edge in layer 0 of `layerCount` layers, the others empty. */
function selfLoopInLayers(layerCount: number): { readonly node: ElkNode; readonly layers: ElkNode[][] } {
  const root = ElkGraphUtil.createGraph();
  const node = ElkGraphUtil.createNode(root);
  ElkGraphUtil.createSimpleEdge(node, node);
  return { node, layers: Array.from({ length: layerCount }, (_, k) => (k === 0 ? [node] : [])) };
}

describe('InteractiveLayeredGraphVisitorLayers.shiftOtherNodes depth limit', () => {
  it("a cascade through MAX_STACK_DEPTH + 2 layers throws the Java's StackOverflowError as a RangeError", () => {
    const { node, layers } = selfLoopInLayers(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => {
        shiftOtherNodes(node, 0, layers, false);
      }),
      'shiftOtherNodes',
    );
  });

  it('a cascade through exactly MAX_STACK_DEPTH layers still moves the node into a new last layer', () => {
    const { node, layers } = selfLoopInLayers(MAX_STACK_DEPTH);
    shiftOtherNodes(node, 0, layers, false);
    expect(layers).toHaveLength(MAX_STACK_DEPTH + 1);
    expect(layers[MAX_STACK_DEPTH]).toEqual([node]);
  });
});

// The Java recursion is bounded: it recurses only when `layer + 1 < layerNodes.size()`, into the next layer, and a
// shifted node leaves its layer before the call, so each level of the recursion is one layer further and the depth is at
// most the layer count, which the first case reaches. The last activation appends a layer instead of recursing.
