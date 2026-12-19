// SPDX-License-Identifier: EPL-2.0
import { beforeAll, describe, expect, it } from 'vitest';
import { bkLayoutAfter } from '../../../../../test/helpers/bk-stages.js';
import { DOUBLE_VALUE, errorOf, nullBoxMessage } from '../../../../../test/helpers/null-unboxing.js';
import { addNode, addPort, connect } from '../../../../../test/helpers/lgraph-builders.js';
import { LayoutMetaDataService } from '../../../../core/data/LayoutMetaDataService.js';
import { IllegalArgumentException } from '../../../../java/lang/IllegalArgumentException.js';
import type { LEdge } from '../../graph/LEdge.js';
import { LGraph } from '../../graph/LGraph.js';
import type { LNode } from '../../graph/LNode.js';
import { BKAlignedLayout } from './BKAlignedLayout.js';
import { BKAlignedLayoutHDirection as HDirection } from './BKAlignedLayoutHDirection.js';
import { BKAlignedLayoutVDirection as VDirection } from './BKAlignedLayoutVDirection.js';
import { ThresholdStrategyNullThresholdStrategy } from './ThresholdStrategyNullThresholdStrategy.js';
import { ThresholdStrategySimpleThresholdStrategy } from './ThresholdStrategySimpleThresholdStrategy.js';

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

/** Exposes the protected `getOther` and the state of the base class. */
class ProbeStrategy extends ThresholdStrategyNullThresholdStrategy {
  other(edge: LEdge, node: LNode): LNode {
    return this.getOther(edge, node);
  }
}

function layout(vdir: VDirection, hdir: HDirection): BKAlignedLayout {
  return new BKAlignedLayout(new LGraph(), 0, vdir, hdir);
}

describe('ThresholdStrategy', () => {
  it('getOther rejects a node that is neither source nor target', () => {
    const graph = new LGraph();
    const [a, b, c] = [addNode(graph), addNode(graph), addNode(graph)] as [LNode, LNode, LNode];
    const edge = connect(addPort(a), addPort(b));
    expect(() => new ProbeStrategy().other(edge, c)).toThrow(IllegalArgumentException);
    expect(() => new ProbeStrategy().other(edge, c)).toThrow(/is neither source nor target of edge/u);
  });
});

describe('NullThresholdStrategy', () => {
  it('returns +infinity going up and -infinity going down, whatever it is given', () => {
    const node = addNode(new LGraph());
    const strategy = new ThresholdStrategyNullThresholdStrategy();
    strategy.init(layout(VDirection.UP, HDirection.LEFT), null as never);
    expect(strategy.calculateThreshold(5, node, node)).toBe(Number.POSITIVE_INFINITY);
    strategy.init(layout(VDirection.DOWN, HDirection.LEFT), null as never);
    expect(strategy.calculateThreshold(5, node, node)).toBe(Number.NEGATIVE_INFINITY);
    expect(() => {
      strategy.postProcess();
    }).not.toThrow();
  });
});

// JVM: plans/bundle-null-unboxing/probes/Lookups.java, "K3 threshold root" and "K3 threshold last"
describe('SimpleThresholdStrategy on a finished block that was never placed', () => {
  // the root takes its threshold from the block it has an incoming edge to, the last node from its outgoing edge
  const thresholdOf = (compacted: boolean, finished: number, root: number, free: number): number => {
    const { bal, ni, nodes } = bkLayoutAfter({ aligned: true, shifted: true, compacted });
    const strategy = new ThresholdStrategySimpleThresholdStrategy();
    strategy.init(bal, ni);
    strategy.finishBlock(nodes[finished]!);
    return strategy.calculateThreshold(Number.NEGATIVE_INFINITY, nodes[root]!, nodes[free]!);
  };

  it.each([
    ['root', '"this.bal.y[otherRoot.id]"', 0, 2, 2],
    ['last', '"this.bal.y[this.bal.root[org.eclipse.elk.alg.layered.graph.LPort.getNode().id].id]"', 2, 0, 1],
  ])('throws for the null y at the %s of the block', (_name, source, finished, root, free) => {
    expect(errorOf(() => thresholdOf(false, finished, root, free))).toEqual(
      new TypeError(nullBoxMessage(DOUBLE_VALUE, source)),
    );
    expect(thresholdOf(true, finished, root, free)).toBe(Number.NEGATIVE_INFINITY);
  });
});
