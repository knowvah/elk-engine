// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { NEdge } from '../../common/networksimplex/NEdge.js';
import { NNode } from '../../common/networksimplex/NNode.js';
import { LEdge } from '../graph/LEdge.js';
import { EdgeRep } from './NetworkSimplexPlacerEdgeRep.js';

const INT_MAX = 2147483647;

/** A left or right auxiliary edge whose target sits at `targetLayer` and whose `delta` is `delta`. */
function auxEdge(targetLayer: number, delta: number): NEdge {
  const target = new NNode();
  target.layer = targetLayer;
  return NEdge.of().source(new NNode()).target(target).delta(delta).create();
}

describe('EdgeRep.notStraightBy', () => {
  it('subtracts the left and right target layers after their deltas', () => {
    const rep = new EdgeRep(new LEdge(), new NNode(), auxEdge(10, 3), auxEdge(4, 1));
    expect(rep.notStraightBy()).toBe(4);
  });

  it('wraps the left term to the low 32 bits when it passes Integer.MAX_VALUE', () => {
    const rep = new EdgeRep(new LEdge(), new NNode(), auxEdge(INT_MAX, -1), auxEdge(0, 0));
    // 2147483647 - (-1) wraps to -2147483648 (JLS 15.18.2); minus 0 stays
    expect(rep.notStraightBy()).toBe(-2147483648);
  });

  it('wraps the difference of the two terms to the low 32 bits when it passes Integer.MIN_VALUE', () => {
    const rep = new EdgeRep(new LEdge(), new NNode(), auxEdge(-2147483648, 0), auxEdge(1, 0));
    // -2147483648 - 1 wraps to 2147483647 (JLS 15.18.2)
    expect(rep.notStraightBy()).toBe(INT_MAX);
  });
});
