// SPDX-License-Identifier: EPL-2.0
import { PortSide } from '../../src/core/options/PortSide.js';
import type { LEdge } from '../../src/alg/layered/graph/LEdge.js';
import { LGraph } from '../../src/alg/layered/graph/LGraph.js';
import type { LNode } from '../../src/alg/layered/graph/LNode.js';
import { InternalProperties } from '../../src/alg/layered/options/InternalProperties.js';
import { Spacings } from '../../src/alg/layered/options/Spacings.js';
import { BKAlignedLayout } from '../../src/alg/layered/p4nodes/bk/BKAlignedLayout.js';
import { BKAlignedLayoutHDirection } from '../../src/alg/layered/p4nodes/bk/BKAlignedLayoutHDirection.js';
import { BKAlignedLayoutVDirection } from '../../src/alg/layered/p4nodes/bk/BKAlignedLayoutVDirection.js';
import { BKAligner } from '../../src/alg/layered/p4nodes/bk/BKAligner.js';
import { BKCompactor } from '../../src/alg/layered/p4nodes/bk/BKCompactor.js';
import { NeighborhoodInformation } from '../../src/alg/layered/p4nodes/bk/NeighborhoodInformation.js';
import { addLayer, addNode, addPort, connect } from './lgraph-builders.js';

const NODE_HEIGHT = 10;

/** The stages of `BKNodePlacer.process` that a layout went through, in Java's order. */
export interface BkStages {
  readonly aligned?: boolean;
  readonly shifted?: boolean;
  readonly compacted?: boolean;
}

export interface BkFixture {
  readonly bal: BKAlignedLayout;
  readonly ni: NeighborhoodInformation;
  /** `a`, `b`, `c` in a layer each, and `x` in none. */
  readonly nodes: readonly [LNode, LNode, LNode, LNode];
  /** `a` to `b` (aligned), `b` to `c` (marked, so never aligned) and `c` to `x`. */
  readonly edges: readonly [LEdge, LEdge, LEdge];
}

/**
 * The graph of `plans/bundle-null-unboxing/probes/Lookups.java`, K3, after the given stages: an alignment that public
 * calls can leave with null slots.
 */
export function bkLayoutAfter(stages: BkStages): BkFixture {
  const graph = new LGraph();
  graph.setProperty(InternalProperties.SPACINGS, new Spacings(graph));
  const node = (id: number, inLayer: boolean): LNode => {
    const created = addNode(graph);
    created.id = id;
    created.getSize().y = NODE_HEIGHT;
    if (inLayer) {
      created.setLayer(addLayer(graph));
    }
    return created;
  };
  const nodes = [node(0, true), node(1, true), node(2, true), node(3, false)] as const;
  const edge = (from: LNode, to: LNode): LEdge => connect(addPort(from, PortSide.EAST), addPort(to, PortSide.WEST));
  const edges = [edge(nodes[0], nodes[1]), edge(nodes[1], nodes[2]), edge(nodes[2], nodes[3])] as const;

  const ni = NeighborhoodInformation.buildFor(graph);
  const bal = new BKAlignedLayout(graph, nodes.length, BKAlignedLayoutVDirection.DOWN, BKAlignedLayoutHDirection.RIGHT);
  const aligner = new BKAligner(graph, ni);
  if (stages.aligned === true) {
    aligner.verticalAlignment(bal, new Set([edges[1]]));
  }
  if (stages.shifted === true) {
    aligner.insideBlockShift(bal);
  }
  if (stages.compacted === true) {
    new BKCompactor(graph, ni).horizontalCompaction(bal);
  }
  return { bal, ni, nodes, edges };
}
