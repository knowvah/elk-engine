// SPDX-License-Identifier: EPL-2.0
// Proof of the iterative `contract` (mission tree-option-recursions, #166, D4) against a verbatim transcription of the recursive
// Java (`RadialCompaction.java:63-83`) on seeded trees positioned by EadesRadial: locations at raw bits, ORDER_IDs, `lastRadius`
// and the sequence of `contractLayer`/`moveNode` calls, plus a depth no recursion survives and a successor cycle.
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../../test/helpers/depth-check.js';
import { doubleBits, randomSpec, seededRandom, SHAPES } from '../../../../../test/helpers/spore-tree-fixtures.js';
import {
  bitsOf,
  buildPath,
  buildPositionedGraph,
  buildSuccessorCycle,
  type RadialSetup,
} from '../../../../../test/helpers/radial-tree-fixtures.js';
import { CoreOptions } from '../../../../core/options/CoreOptions.js';
import type { ElkNode } from '../../../../graph/ElkNode.js';
import { STACK_OVERFLOW_MESSAGE } from '../../../../java/lang/StackDepth.js';
import { InternalProperties } from '../../InternalProperties.js';
import { RadialOptions } from '../../options/RadialOptions.js';
import { SortingStrategy } from '../../options/SortingStrategy.js';
import { RadialUtil } from '../../RadialUtil.js';
import type { IRadialSorter } from '../../sorting/IRadialSorter.js';
import { RadialCompaction } from './RadialCompaction.js';

const TREES = 60;
const MAX_NODES = 30;
const DEEP_PATH = 15_000;
const DEEP_SPACING = 10.5;
const TIMEOUT = { timeout: 120_000 };
const ENDLESS_TIMEOUT = { timeout: 60_000 };
const SORTERS = [SortingStrategy.NONE, SortingStrategy.POLAR_COORDINATE, SortingStrategy.ID] as const;
const RADII = [15, 30, 8] as const;
const SPACINGS = [0, 5, 12.5] as const;
const STEPS = [1, 0.5, 3] as const;

type Contract = (nodes: ElkNode[]) => void;

/** The state of `RadialCompaction` the twin drives (test-only access to its private members). */
interface Internals {
  sorter: IRadialSorter | null;
  lastRadius: number;
  contract: Contract;
  overlapping(nodes: readonly ElkNode[]): boolean;
  calculateRadius(node: ElkNode): number;
  contractLayer(layerNodes: readonly ElkNode[], isContracting: boolean): void;
  moveNode(node: ElkNode, distance: number): void;
}

/**
 * Verbatim transcription of the recursive Java `contract` (`RadialCompaction.java:63-83`) over the state of `self`; the
 * recursive call goes through `self.contract`, which is this twin once installed.
 */
function twinContractOf(self: Internals): Contract {
  return (nodes) => {
    if (nodes.length > 0) {
      let isOverlapping = self.overlapping(nodes);
      let wasContracted = false;
      while (!isOverlapping) {
        self.contractLayer(nodes, true);
        wasContracted = true;
        isOverlapping = self.overlapping(nodes);
      }
      if (wasContracted) {
        self.contractLayer(nodes, false);
      }
      const nextLevelNodes = RadialUtil.getNextLevelNodes(nodes);
      if (self.sorter !== null) {
        self.sorter.sort(nextLevelNodes);
      }
      self.lastRadius = self.calculateRadius(nodes[0]!);
      self.contract(nextLevelNodes);
    }
  };
}

/** A compaction, the twin if asked, whose `contractLayer` and `moveNode` calls are recorded by node index in `calls`. */
function recordingCompaction(twin: boolean, nodes: readonly ElkNode[], calls: string[]): RadialCompaction {
  const compaction = new RadialCompaction();
  const internals = compaction as unknown as Internals;
  if (twin) {
    internals.contract = twinContractOf(internals);
  }
  const index = new Map(nodes.map((n, i) => [n, i]));
  const ids = (list: readonly ElkNode[]): string => list.map((n) => String(index.get(n))).join(',');
  const contractLayer = internals.contractLayer.bind(compaction);
  const moveNode = internals.moveNode.bind(compaction);
  internals.contractLayer = (layerNodes, isContracting) => {
    calls.push(`contractLayer ${ids(layerNodes)} ${String(isContracting)}`);
    contractLayer(layerNodes, isContracting);
  };
  internals.moveNode = (node, distance) => {
    calls.push(`moveNode ${ids([node])} ${doubleBits(distance)}`);
    moveNode(node, distance);
  };
  return compaction;
}

/** Every effect of `compact`: the call sequence, `lastRadius` at raw bits, then each node's location at raw bits and ORDER_ID. */
function runCompaction(spec: Parameters<typeof buildPositionedGraph>[0], setup: RadialSetup, twin: boolean): string[] {
  const { graph, nodes } = buildPositionedGraph(spec, setup);
  const calls: string[] = [];
  const compaction = recordingCompaction(twin, nodes, calls);
  compaction.compact(graph);
  const lastRadius = (compaction as unknown as Internals).lastRadius;
  const orderIds = nodes.map((n) => String(n.getProperty(RadialOptions.ORDER_ID)));
  return [...calls, doubleBits(lastRadius), ...bitsOf(nodes), ...orderIds];
}

/** The sorter, radius, spacing and step of the `i`-th tree. */
const setupOf = (i: number): RadialSetup => ({
  sorter: SORTERS[i % SORTERS.length]!,
  radius: RADII[Math.floor(i / 5) % RADII.length]!,
  spacing: SPACINGS[Math.floor(i / 2) % SPACINGS.length]!,
  step: STEPS[Math.floor(i / 7) % STEPS.length]!,
});

/**
 * `compact` on a diagonal `DEEP_PATH` path `DEEP_SPACING` apart per axis, node spacing 0: one step of each level makes it
 * overlap its parent and is undone.
 */
function deepRun(twin: boolean): { nodes: ElkNode[]; calls: string[]; lastRadius: number } {
  const nodes = buildPath(DEEP_PATH, DEEP_SPACING);
  const graph = nodes[0]!.getParent()!;
  graph.setProperty(InternalProperties.ROOT_NODE, nodes[0]!);
  graph.setProperty(CoreOptions.SPACING_NODE_NODE, 0);
  const calls: string[] = [];
  const compaction = recordingCompaction(twin, nodes, calls);
  compaction.compact(graph);
  return { nodes, calls, lastRadius: (compaction as unknown as Internals).lastRadius };
}

describe('RadialCompaction.contract: the loop equals the verbatim recursion', () => {
  it(`${TREES} seeded trees, every sorter: calls, lastRadius, locations and ORDER_IDs equal the twin`, TIMEOUT, () => {
    const rnd = seededRandom(20_261_216);
    const mismatches: number[] = [];
    let contracted = 0;
    for (let i = 0; i < TREES; i++) {
      const spec = randomSpec(SHAPES[i % SHAPES.length]!, 1 + Math.floor(rnd() * MAX_NODES), rnd);
      const setup = setupOf(i);
      const expected = runCompaction(spec, setup, true);
      const actual = runCompaction(spec, setup, false);
      if (actual.join('|') !== expected.join('|')) {
        mismatches.push(i);
      }
      contracted += expected.some((entry) => entry.startsWith('contractLayer') && entry.endsWith(' true')) ? 1 : 0;
    }
    expect(mismatches).toEqual([]);
    // the comparison has power: many trees contract at least one level
    expect(contracted).toBeGreaterThan(TREES / 4);
  });

  it(`a ${DEEP_PATH}-level path is contracted without overflow, like the twin`, TIMEOUT, () => {
    const port = deepRun(false);
    // the levels start at the root's successors (RadialCompaction.java:48-51): DEEP_PATH - 1 of them, each contracted once and
    // undone once, as the first step makes the node overlap its parent
    const levels = DEEP_PATH - 1;
    expect(port.calls).toHaveLength(2 * levels);
    expect(port.calls.slice(0, 2)).toEqual(['contractLayer 1 true', 'contractLayer 1 false']);
    expect(port.calls.at(-1)).toBe(`contractLayer ${levels} false`);
    expect(port.lastRadius).toBeCloseTo(levels * DEEP_SPACING * Math.SQRT2, 6);
    let twin: ReturnType<typeof deepRun> | null = null;
    try {
      twin = deepRun(true);
    } catch (e) {
      expect(e).toBeInstanceOf(RangeError);
    }
    if (twin !== null) {
      expect(twin.calls).toEqual(port.calls);
      expect(doubleBits(twin.lastRadius)).toBe(doubleBits(port.lastRadius));
      expect(bitsOf(twin.nodes)).toEqual(bitsOf(port.nodes));
    }
  });

  it('a successor cycle below the root (r→a, a→b, b→a) throws RangeError, like the twin', ENDLESS_TIMEOUT, () => {
    // each node overlaps its tree parent, so no level contracts and the levels [a], [b], [a], ... never empty: the Java tail
    // recursion never ends and throws StackOverflowError; the loop counts the levels it enters
    const run = (twin: boolean): void => {
      const { graph, r, a, b } = buildSuccessorCycle();
      graph.setProperty(InternalProperties.ROOT_NODE, r);
      recordingCompaction(twin, [r, a, b], []).compact(graph);
    };
    expectDepthCheck(
      thrownBy(() => run(false)),
      'RadialCompaction.contract (',
    );
    const twinError = thrownBy(() => run(true));
    expect(twinError).toBeInstanceOf(RangeError);
    expect((twinError as RangeError).message).toBe(STACK_OVERFLOW_MESSAGE);
  });
});
