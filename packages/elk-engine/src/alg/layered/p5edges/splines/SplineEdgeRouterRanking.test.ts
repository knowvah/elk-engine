// SPDX-License-Identifier: EPL-2.0
import { beforeAll, describe, expect, it } from 'vitest';
import { LayoutMetaDataService } from '../../../../core/data/LayoutMetaDataService.js';
import { PortSide } from '../../../../core/options/PortSide.js';
import { Random } from '../../../../java/util/Random.js';
import { LEdge } from '../../graph/LEdge.js';
import { LNode } from '../../graph/LNode.js';
import { LPort } from '../../graph/LPort.js';
import { SplineEdgeRouterDependency } from './SplineEdgeRouterDependency.js';
import { breakCycles } from './SplineEdgeRouterRanking.js';
import { SplineEdgeRouterSideToProcess as SideToProcess } from './SplineEdgeRouterSideToProcess.js';
import { SplineSegment } from './SplineSegment.js';

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

const NODE_GAP = 100;
const NODE_SIZE = 20;
const TWO_POW_30 = 1073741824;

/** A single-edge segment between a fresh east port and a fresh west port. */
function singleEdgeSegment(): SplineSegment {
  const sourceNode = new LNode(null);
  sourceNode.getSize().set(NODE_SIZE, NODE_GAP);
  const targetNode = new LNode(null);
  targetNode.getPosition().set(NODE_GAP, 0);
  targetNode.getSize().set(NODE_SIZE, NODE_GAP);
  const source = new LPort();
  source.setNode(sourceNode);
  source.setSide(PortSide.EAST);
  const target = new LPort();
  target.setNode(targetNode);
  target.setSide(PortSide.WEST);
  const edge = new LEdge();
  edge.setSource(source);
  edge.setTarget(target);
  return new SplineSegment(edge, SideToProcess.LEFT, SideToProcess.RIGHT);
}

describe('breakCycles', () => {
  it('wraps the dependency weight sums to the low 32 bits when they pass Integer.MAX_VALUE', () => {
    const a = singleEdgeSegment();
    const b = singleEdgeSegment();
    for (let i = 0; i < 4; i++) {
      new SplineEdgeRouterDependency(a, b, TWO_POW_30);
    }
    breakCycles([a, b], new Random(1));
    // 4 * 2^30 wraps to 0 (JLS 15.18.2): both segments start as sinks, a (listed first) gets mark 1 and b mark 0,
    // and the shift by edges.size() + 1 = 3 gives 4 and 3
    expect([a.mark, b.mark]).toEqual([4, 3]);
  });
});
