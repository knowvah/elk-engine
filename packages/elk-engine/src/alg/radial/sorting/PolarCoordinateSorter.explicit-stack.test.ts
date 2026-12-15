// SPDX-License-Identifier: EPL-2.0
// Proof of the explicit-stack `setIDForNodes` (mission tree-option-recursions, #166, D4) against a verbatim transcription of the
// recursive Java (`PolarCoordinateSorter.java:68-91`) on seeded trees: every ORDER_ID written, the return value and the
// exception a node without a position raises, plus a depth no recursion survives and a successor cycle.
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { randomSpec, seededRandom, SHAPES } from '../../../../test/helpers/spore-tree-fixtures.js';
import {
  buildPositionedCaterpillar,
  buildSpecTree,
  buildSuccessorCycle,
} from '../../../../test/helpers/radial-tree-fixtures.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { STACK_OVERFLOW_MESSAGE } from '../../../java/lang/StackDepth.js';
import { RadialOptions } from '../options/RadialOptions.js';
import { RadialUtil } from '../RadialUtil.js';
import { PolarCoordinateSorter } from './PolarCoordinateSorter.js';

const TREES = 64;
const MAX_NODES = 30;
const DEEP_SPINE = 15_000;
const TIMEOUT = { timeout: 120_000 };
const ENDLESS_TIMEOUT = { timeout: 60_000 };
const DEGREE_45 = 0.25 * Math.PI;
const DEGREE_135 = 0.75 * Math.PI;
const DEGREE_225 = 1.25 * Math.PI;
const DEGREE_315 = 1.75 * Math.PI;

type Comparator = (node1: ElkNode, node2: ElkNode) => number;
type SetIDForNodes = (nodes: ElkNode[], idOffset: number) => number;

/** The state of `PolarCoordinateSorter` the twin drives (test-only access to the private comparators). */
interface Internals {
  readonly compRight: Comparator;
  readonly compLeft: Comparator;
  readonly compTop: Comparator;
  readonly compBottom: Comparator;
  setIDForNodes: SetIDForNodes;
}

/**
 * Verbatim transcription of the recursive Java `setIDForNodes` (`PolarCoordinateSorter.java:68-91`) over the comparators of
 * `self`; the recursive call goes through `self.setIDForNodes`, which is this twin once installed.
 */
function twinSetIDForNodesOf(self: Internals): SetIDForNodes {
  return (nodes, idOffset) => {
    let id = idOffset;
    let nextLayerId = 0;
    for (const node of nodes) {
      node.setProperty(RadialOptions.ORDER_ID, id++);
      const nodeSuccessors = RadialUtil.getSuccessors(node);
      let arc = Math.atan2(node.getY() + node.getHeight() / 2, node.getX() + node.getWidth() / 2);
      arc += arc < 0 ? 2 * Math.PI : 0;
      if (arc < DEGREE_45 || arc > DEGREE_315) {
        nodeSuccessors.sort(self.compLeft);
      } else if (arc <= DEGREE_315 && arc > DEGREE_225) {
        nodeSuccessors.sort(self.compTop);
      } else if (arc <= DEGREE_225 && arc > DEGREE_135) {
        nodeSuccessors.sort(self.compRight);
      } else if (arc <= DEGREE_135) {
        nodeSuccessors.sort(self.compBottom);
      }
      nextLayerId = self.setIDForNodes(nodeSuccessors, nextLayerId);
    }
    return id;
  };
}

function twinSorter(): PolarCoordinateSorter {
  const sorter = new PolarCoordinateSorter();
  const internals = sorter as unknown as Internals;
  internals.setIDForNodes = twinSetIDForNodesOf(internals);
  return sorter;
}

/** The ORDER_ID of every node, `-` where none was written. */
const orderIds = (nodes: readonly ElkNode[]): string[] =>
  nodes.map((n) => (n.hasProperty(RadialOptions.ORDER_ID) ? String(n.getProperty(RadialOptions.ORDER_ID)) : '-'));

/**
 * Every effect of `setIDForNodes` on the root's successors at `idOffset` on a fresh build of `spec`: the return value (or the
 * error's class), then every ORDER_ID. `dropPosition` removes the position of that node, which a sort of two or more nodes
 * dereferences (the NullPointerException of `RadialUtil.java:154`, a TypeError here).
 */
function runSetIDs(
  spec: Parameters<typeof buildSpecTree>[0],
  idOffset: number,
  dropPosition: number | null,
  sorter: PolarCoordinateSorter,
): string[] {
  const { nodes } = buildSpecTree(spec);
  if (dropPosition !== null) {
    nodes[dropPosition]!.setProperty(CoreOptions.POSITION, null);
  }
  let outcome: string;
  try {
    outcome = String((sorter as unknown as Internals).setIDForNodes(RadialUtil.getSuccessors(nodes[0]!), idOffset));
  } catch (e) {
    outcome = (e as Error).constructor.name;
  }
  return [outcome, ...orderIds(nodes)];
}

describe('PolarCoordinateSorter.setIDForNodes: explicit stack equals the verbatim recursion', () => {
  it(`${TREES} seeded trees of every shape: return value, error and every ORDER_ID equal the twin`, TIMEOUT, () => {
    const rnd = seededRandom(20_261_215);
    const mismatches: number[] = [];
    let thrown = 0;
    let distinctIds = 0;
    for (let i = 0; i < TREES; i++) {
      const size = 1 + Math.floor(rnd() * MAX_NODES);
      const spec = randomSpec(SHAPES[i % SHAPES.length]!, size, rnd);
      // every fourth tree loses one node's position: the sort that reads it throws, part-way through the walk
      const dropPosition = i % 4 === 3 ? Math.floor(rnd() * size) : null;
      const idOffset = i * 7;
      const expected = runSetIDs(spec, idOffset, dropPosition, twinSorter());
      const actual = runSetIDs(spec, idOffset, dropPosition, new PolarCoordinateSorter());
      if (actual.join('|') !== expected.join('|')) {
        mismatches.push(i);
      }
      thrown += expected[0] === 'TypeError' ? 1 : 0;
      distinctIds += new Set(expected.slice(1)).size > 3 ? 1 : 0;
    }
    expect(mismatches).toEqual([]);
    // the comparison has power: some walks throw part-way, many write several distinct ids
    expect(thrown).toBeGreaterThan(3);
    expect(distinctIds).toBeGreaterThan(TREES / 3);
  });

  it(
    `initialize on a ${DEEP_SPINE}-node positioned caterpillar completes without overflow, like the twin`,
    TIMEOUT,
    () => {
      const run = (sorter: PolarCoordinateSorter): string[] => {
        const { spineNodes, leaves } = buildPositionedCaterpillar(DEEP_SPINE);
        sorter.initialize(spineNodes[0]!);
        return [...orderIds(spineNodes), ...orderIds(leaves)];
      };
      const port = run(new PolarCoordinateSorter());
      // each level's list is [next spine node, leaf] (the leaf's arc is larger under every comparator used): the spine node gets
      // the list's offset 0, the leaf 1; the last spine node's list is its leaf alone. The root gets none.
      const expected = [
        '-',
        ...Array<string>(DEEP_SPINE - 1).fill('0'),
        ...Array<string>(DEEP_SPINE - 1).fill('1'),
        '0',
      ];
      expect(port).toEqual(expected);
      let twin: string[] | null = null;
      try {
        twin = run(twinSorter());
      } catch (e) {
        expect(e).toBeInstanceOf(RangeError);
      }
      if (twin !== null) {
        expect(twin).toEqual(port);
      }
    },
  );

  it('a successor cycle below the root (r→a, a→b, b→a) throws RangeError, like the twin', ENDLESS_TIMEOUT, () => {
    // one-node lists never call a comparator, so no position is needed; the Java recursion never ends there and throws
    // StackOverflowError, the port's stack is depth-checked
    expectDepthCheck(
      thrownBy(() => new PolarCoordinateSorter().initialize(buildSuccessorCycle().r)),
      'setIDForNodes',
    );
    const twinError = thrownBy(() => twinSorter().initialize(buildSuccessorCycle().r));
    expect(twinError).toBeInstanceOf(RangeError);
    expect((twinError as RangeError).message).toBe(STACK_OVERFLOW_MESSAGE);
  });
});
