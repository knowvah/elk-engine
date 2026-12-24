// SPDX-License-Identifier: EPL-2.0
// `compactAxis` when a pass gives a position that is not finite: no layout reaches this arm for the second or third pass
// (issue #248), so a compaction algorithm that spoils one pass forces it. Expected values are from a run of the Java method
// on the oracle (`6949e704`, patches 0001-0003) with the same graph and the same algorithm.
import { describe, expect, it } from 'vitest';
import { ElkRectangle } from '../../../../core/math/ElkRectangle.js';
import { Direction } from '../../../../core/options/Direction.js';
import { EnumSet } from '../../../../java/util/EnumSet.js';
import { CGraph } from '../oned/CGraph.js';
import { CGroup } from '../oned/CGroup.js';
import { CNode } from '../oned/CNode.js';
import { OneDimensionalCompactor } from '../oned/OneDimensionalCompactor.js';
import { compactAxis } from './OneDimensionalComponentsCompactionAxis.js';

const SPACING = 5;
type Rect = readonly [number, number, number, number];
const FIRST: Rect = [10, 0, 20, 20];
const SECOND: Rect = [60, 7, 20, 20];

class RectNode extends CNode {
  constructor([x, y, width, height]: Rect) {
    super();
    this.hitbox = new ElkRectangle(x, y, width, height);
  }

  getHorizontalSpacing(): number {
    return SPACING;
  }

  getVerticalSpacing(): number {
    return SPACING;
  }

  applyElementPosition(): void {}

  getElementPosition(): number {
    return this.hitbox.x;
  }
}

const rectOf = ({ hitbox }: CNode): Rect => [hitbox.x, hitbox.y, hitbox.width, hitbox.height];

/** Runs `compactAxis` on two nodes in groups of their own; pass number `spoiled` leaves the second node at infinity. */
function runAxis(
  direction: Direction,
  spoiled: number,
): { passes: Direction[]; nodes: CNode[]; groups: CGroup[]; compactor: OneDimensionalCompactor } {
  const compactionGraph = new CGraph(EnumSet.allOf(Direction));
  const nodes = [new RectNode(FIRST), new RectNode(SECOND)];
  const groups = nodes.map((node) => new CGroup(node));
  groups[1]!.reposition = false;
  compactionGraph.cNodes.push(...nodes);
  compactionGraph.cGroups.push(...groups);

  const passes: Direction[] = [];
  const compactor = new OneDimensionalCompactor(compactionGraph);
  compactor.setLockingStrategy(() => false);
  compactor.setCompactionAlgorithm({
    compact: (current) => {
      passes.push(current.direction);
      OneDimensionalCompactor.LONGEST_PATH_COMPACTION.compact(current);
      if (passes.length === spoiled) {
        nodes[1]!.hitbox.x = Number.POSITIVE_INFINITY;
      }
    },
  });
  compactor.changeDirection(Direction.LEFT);
  compactAxis({ compactor, compactionGraph, spacing: SPACING }, direction, [...nodes]);
  return { passes, nodes, groups, compactor };
}

describe.each([
  ['LEFT', Direction.LEFT, Direction.RIGHT],
  ['UP', Direction.UP, Direction.DOWN],
])('compactAxis, axis %s', (_name, direction, opposite) => {
  it.each([1, 2, 3])('stops after pass %i when it is not finite and restores the axis', (spoiled) => {
    const { passes, nodes, groups, compactor } = runAxis(direction, spoiled);

    expect(passes).toEqual([direction, opposite, direction].slice(0, spoiled));
    expect(nodes.map(rectOf)).toEqual([FIRST, SECOND]);
    expect(groups.map((group) => [group.delta, group.deltaNormalized])).toEqual([
      [0, 0],
      [0, 0],
    ]);
    expect(groups.map((group) => group.reposition)).toEqual([true, false]);
    expect(compactor.direction).toBe(Direction.LEFT);
  });

  it('keeps the result of three finite passes: the reposition flag stays cleared', () => {
    const { passes, nodes, groups, compactor } = runAxis(direction, 0);

    expect(passes).toEqual([direction, opposite, direction]);
    expect(nodes.map(rectOf)).toEqual([FIRST, SECOND]);
    expect(groups.map((group) => group.reposition)).toEqual([false, false]);
    expect(compactor.direction).toBe(Direction.LEFT);
  });
});
