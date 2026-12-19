// SPDX-License-Identifier: EPL-2.0
import { beforeAll, describe, expect, it } from 'vitest';
import { bkLayoutAfter } from '../../../../../test/helpers/bk-stages.js';
import { DOUBLE_VALUE, errorOf, nullBoxMessage } from '../../../../../test/helpers/null-unboxing.js';
import { LayoutMetaDataService } from '../../../../core/data/LayoutMetaDataService.js';
import { IllegalArgumentException } from '../../../../java/lang/IllegalArgumentException.js';
import { LGraph } from '../../graph/LGraph.js';
import type { LEdge } from '../../graph/LEdge.js';
import { BKAlignedLayout } from './BKAlignedLayout.js';
import { BKAlignedLayoutHDirection as HDirection } from './BKAlignedLayoutHDirection.js';
import { BKAlignedLayoutVDirection as VDirection } from './BKAlignedLayoutVDirection.js';

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

describe('BKAlignedLayout directions', () => {
  it('lists the constants in declaration order', () => {
    expect(VDirection.values().map((d) => d.name())).toEqual(['DOWN', 'UP']);
    expect(HDirection.values().map((d) => d.name())).toEqual(['RIGHT', 'LEFT']);
    expect(VDirection.UP.ordinal()).toBe(1);
    expect(HDirection.LEFT.ordinal()).toBe(1);
    expect(String(VDirection.DOWN)).toBe('DOWN');
    expect(String(HDirection.RIGHT)).toBe('RIGHT');
  });

  it('resolves a name and rejects an unknown one like Enum.valueOf', () => {
    expect(VDirection.valueOf('UP')).toBe(VDirection.UP);
    expect(HDirection.valueOf('RIGHT')).toBe(HDirection.RIGHT);
    expect(() => VDirection.valueOf('SIDEWAYS')).toThrow(IllegalArgumentException);
    expect(() => HDirection.valueOf('DOWN')).toThrow(
      'No enum constant org.eclipse.elk.alg.layered.p4nodes.bk.BKAlignedLayout.HDirection.DOWN',
    );
  });
});

describe('BKAlignedLayout.toString', () => {
  it.each([
    [VDirection.UP, HDirection.LEFT, 'LEFTUP'],
    [VDirection.DOWN, HDirection.LEFT, 'LEFTDOWN'],
    [VDirection.UP, HDirection.RIGHT, 'RIGHTUP'],
    [VDirection.DOWN, HDirection.RIGHT, 'RIGHTDOWN'],
    [null, null, 'BALANCED'],
  ])('prints %s/%s as %s', (vdir, hdir, text) => {
    expect(new BKAlignedLayout(new LGraph(), 0, vdir, hdir).toString()).toBe(text);
  });
});

describe('BKAlignedLayout', () => {
  it('starts with null y and shift, false su and true od', () => {
    const bal = new BKAlignedLayout(new LGraph(), 2, VDirection.UP, HDirection.LEFT);
    expect(bal.y).toEqual([null, null]);
    expect(bal.shift).toEqual([null, null]);
    expect(bal.su).toEqual([false, false]);
    expect(bal.od).toEqual([true, true]);
  });

  it('starts with a null block size', () => {
    expect(new BKAlignedLayout(new LGraph(), 2, VDirection.UP, HDirection.LEFT).blockSize).toEqual([null, null]);
  });

  it('releases its arrays on cleanup', () => {
    const bal = new BKAlignedLayout(new LGraph(), 3, VDirection.DOWN, HDirection.RIGHT);
    bal.cleanup();
    expect([bal.root, bal.blockSize, bal.align, bal.innerShift, bal.sink, bal.shift, bal.y]).toEqual(
      Array.from({ length: 7 }, () => []),
    );
  });
});

// JVM: plans/bundle-null-unboxing/probes/Lookups.java, K3; a slot of `Double[]` that no stage has set yet is null
describe('BKAlignedLayout before its stages', () => {
  const FRESH = {};
  const ALIGNED = { aligned: true };
  const SHIFTED = { aligned: true, shifted: true };
  const COMPACTED = { aligned: true, compacted: true };
  const ALL = { aligned: true, shifted: true, compacted: true };
  const SLOT_OF_PORT = '"this.y[org.eclipse.elk.alg.layered.graph.LPort.getNode().id]"';
  const delta = (bal: BKAlignedLayout, edge: LEdge): number => bal.calculateDelta(edge.getSource()!, edge.getTarget()!);

  it.each([
    ['fresh', FRESH],
    ['aligned', ALIGNED],
    ['aligned and shifted', SHIFTED],
  ])('throws for the null y of a layout that is %s', (_name, stages) => {
    const { bal, nodes, edges } = bkLayoutAfter(stages);
    const layoutSize = errorOf(() => bal.layoutSize());
    expect(layoutSize).toEqual(new TypeError(nullBoxMessage(DOUBLE_VALUE, '"this.y[n.id]"')));
    const source = errorOf(() => delta(bal, edges[0]));
    expect(source).toEqual(new TypeError(nullBoxMessage(DOUBLE_VALUE, SLOT_OF_PORT)));
    const block = errorOf(() => {
      bal.shiftBlock(nodes[0], 5);
    });
    expect(block).toEqual(new TypeError(nullBoxMessage(DOUBLE_VALUE, '"this.y[current.id]"')));
    expect(bal.y).toEqual([null, null, null, null]);
  });

  it.each([
    ['aligned', ALIGNED],
    ['aligned and shifted', SHIFTED],
  ])('throws for the null y of the root of a layout that is %s', (_name, stages) => {
    const { bal, ni, nodes } = bkLayoutAfter(stages);
    const expected = new TypeError(nullBoxMessage(DOUBLE_VALUE, '"this.y[rootNode.id]"'));
    expect(errorOf(() => bal.getMinY(nodes[0]))).toEqual(expected);
    expect(errorOf(() => bal.getMaxY(nodes[0]))).toEqual(expected);
    expect(errorOf(() => bal.checkSpaceAbove(nodes[0], 5, ni))).toEqual(expected);
    expect(errorOf(() => bal.checkSpaceBelow(nodes[0], 5, ni))).toEqual(expected);
  });

  it('throws for the null block size of a layout that is compacted but not shifted', () => {
    const { bal, nodes, edges } = bkLayoutAfter(COMPACTED);
    expect(errorOf(() => bal.layoutSize())).toEqual(
      new TypeError(nullBoxMessage(DOUBLE_VALUE, '"this.blockSize[this.root[n.id].id]"')),
    );
    expect([delta(bal, edges[0]), bal.getMinY(nodes[0]), bal.getMaxY(nodes[0])]).toEqual([0, 0, 10]);
  });

  it('throws for the null y of a target or a source that is in no layer', () => {
    const { bal, edges } = bkLayoutAfter(ALL);
    const expected = new TypeError(nullBoxMessage(DOUBLE_VALUE, SLOT_OF_PORT));
    expect(errorOf(() => delta(bal, edges[2]))).toEqual(expected);
    expect(errorOf(() => bal.calculateDelta(edges[2].getTarget()!, edges[2].getSource()!))).toEqual(expected);
  });

  it('answers after all stages', () => {
    const { bal, ni, nodes, edges } = bkLayoutAfter(ALL);
    expect([bal.layoutSize(), delta(bal, edges[0]), bal.getMinY(nodes[0]), bal.getMaxY(nodes[0])]).toEqual([
      10, 0, 0, 10,
    ]);
    expect([bal.checkSpaceAbove(nodes[0], 5, ni), bal.checkSpaceBelow(nodes[0], 5, ni)]).toEqual([5, 5]);
    bal.shiftBlock(nodes[0], 5);
    expect(bal.layoutSize()).toBe(15);
  });
});
