// SPDX-License-Identifier: EPL-2.0
// Proof of the iterative `contractWedge` (mission tree-option-recursions, #166, D4) against a verbatim transcription of the
// recursive Java (`AnnulusWedgeCompaction.java:97-120`) on seeded trees positioned by EadesRadial: locations at raw bits,
// ORDER_IDs and the sequence of `contractLayer`/`moveNode` calls, plus a depth no recursion survives and a successor cycle.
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
import type { ElkNode } from '../../../../graph/ElkNode.js';
import { STACK_OVERFLOW_MESSAGE } from '../../../../java/lang/StackDepth.js';
import { RadialOptions } from '../../options/RadialOptions.js';
import { SortingStrategy } from '../../options/SortingStrategy.js';
import { RadialUtil } from '../../RadialUtil.js';
import type { IRadialSorter } from '../../sorting/IRadialSorter.js';
import { AnnulusWedgeCompaction } from './AnnulusWedgeCompaction.js';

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
/**
 * The `contractLayer` calls a run may make. A level whose node reaches the root's center without overlapping its predecessor
 * or a contour steps across the center and back for ever (a center distance `L` below the step becomes `step - L`, then `L`):
 * the Java `while (!isOverlapping)` of `AnnulusWedgeCompaction.java:102` never ends, inside one activation, in port and twin
 * alike. The cap ends both at the same call, so their effects up to it are compared.
 */
const CALL_CAP = 20_000;
const CAP_MESSAGE = 'contractLayer call cap';

type ContractWedge = (
  wedgeParent: ElkNode,
  predecessors: ElkNode[],
  radialPredecessor: ElkNode,
  radialSuccessor: ElkNode,
  currentRadiusNodes: ElkNode[],
) => void;

/** The state of `AnnulusWedgeCompaction` the twin drives (test-only access to its private members). */
interface Internals {
  sorter: IRadialSorter | null;
  contractWedge: ContractWedge;
  overlapping(
    predecessors: readonly ElkNode[],
    leftParent: ElkNode,
    rightParent: ElkNode,
    layerNodes: ElkNode[],
  ): boolean;
  contractLayer(layerNodes: readonly ElkNode[], isContracting: boolean): void;
  moveNode(node: ElkNode, distance: number): void;
}

/**
 * Verbatim transcription of the recursive Java `contractWedge` (`AnnulusWedgeCompaction.java:97-120`) over the state of `self`;
 * the recursive call goes through `self.contractWedge`, which is this twin once installed.
 */
function twinContractWedgeOf(self: Internals): ContractWedge {
  return (wedgeParent, predecessors, radialPredecessor, radialSuccessor, currentRadiusNodes) => {
    let isOverlapping = self.overlapping(predecessors, radialPredecessor, radialSuccessor, currentRadiusNodes);
    let wasContracted = false;
    while (!isOverlapping) {
      self.contractLayer(currentRadiusNodes, true);
      wasContracted = true;
      isOverlapping = self.overlapping(predecessors, radialPredecessor, radialSuccessor, currentRadiusNodes);
    }
    if (wasContracted) {
      self.contractLayer(currentRadiusNodes, false);
    }
    const nextLevelNodes = RadialUtil.getNextLevelNodes(currentRadiusNodes);
    if (nextLevelNodes.length > 0) {
      if (self.sorter !== null) {
        self.sorter.sort(nextLevelNodes);
      }
      self.contractWedge(wedgeParent, currentRadiusNodes, radialPredecessor, radialSuccessor, nextLevelNodes);
    }
  };
}

/**
 * A compaction, the twin if asked, whose `contractLayer` and `moveNode` calls are recorded by node index in `calls`; the
 * `contractLayer` call past `cap` throws.
 */
function recordingCompaction(
  twin: boolean,
  nodes: readonly ElkNode[],
  calls: string[],
  cap = Number.POSITIVE_INFINITY,
): AnnulusWedgeCompaction {
  const compaction = new AnnulusWedgeCompaction();
  const internals = compaction as unknown as Internals;
  if (twin) {
    // Code review: the twin is installed by plain assignment over a cast private member, so a rename of
    // `contractWedge` would make the port-vs-twin comparison vacuous without any failure. Revisit if
    // `contractWedge` is renamed or the Internals interface drifts from the source.
    internals.contractWedge = twinContractWedgeOf(internals);
  }
  const index = new Map(nodes.map((n, i) => [n, i]));
  const ids = (list: readonly ElkNode[]): string => list.map((n) => String(index.get(n))).join(',');
  const contractLayer = internals.contractLayer.bind(compaction);
  const moveNode = internals.moveNode.bind(compaction);
  internals.contractLayer = (layerNodes, isContracting) => {
    if (calls.length >= cap) {
      throw new Error(CAP_MESSAGE);
    }
    calls.push(`contractLayer ${ids(layerNodes)} ${String(isContracting)}`);
    contractLayer(layerNodes, isContracting);
  };
  internals.moveNode = (node, distance) => {
    calls.push(`moveNode ${ids([node])} ${doubleBits(distance)}`);
    moveNode(node, distance);
  };
  return compaction;
}

/**
 * Every effect of `compact`: the call sequence, how it ended (`ok` or the error's message), then each node's location at raw
 * bits and ORDER_ID.
 */
function runCompaction(spec: Parameters<typeof buildPositionedGraph>[0], setup: RadialSetup, twin: boolean): string[] {
  const { graph, nodes } = buildPositionedGraph(spec, setup);
  const calls: string[] = [];
  let outcome = 'ok';
  try {
    recordingCompaction(twin, nodes, calls, CALL_CAP).compact(graph);
  } catch (e) {
    outcome = (e as Error).message;
  }
  const orderIds = nodes.map((n) => String(n.getProperty(RadialOptions.ORDER_ID)));
  return [...calls, outcome, ...bitsOf(nodes), ...orderIds];
}

/** The sorter, radius, spacing and step of the `i`-th tree. */
const setupOf = (i: number): RadialSetup => ({
  sorter: SORTERS[i % SORTERS.length]!,
  radius: RADII[Math.floor(i / 5) % RADII.length]!,
  spacing: SPACINGS[Math.floor(i / 2) % SPACINGS.length]!,
  step: STEPS[Math.floor(i / 7) % STEPS.length]!,
});

/**
 * `contractWedge` called directly on the first wedge of `nodes` (root `nodes[0]`, wedge parent `nodes[1]`), spacing 0, step 1,
 * no sorter and empty contours, as `compact` would call it (`AnnulusWedgeCompaction.java:83`) without its contour pass.
 */
function contractFirstWedge(nodes: readonly ElkNode[], twin: boolean, calls: string[]): void {
  const compaction = recordingCompaction(twin, nodes, calls);
  compaction.setRoot(nodes[0]!);
  compaction.setSpacing(0);
  compaction.setCompactionStep(1);
  const wedge = nodes[1]!;
  (compaction as unknown as Internals).contractWedge(wedge, [nodes[0]!], wedge, wedge, [wedge]);
}

/** The diagonal `DEEP_PATH` path `DEEP_SPACING` apart per axis: one step of each level overlaps its parent and is undone. */
function deepRun(twin: boolean): { nodes: ElkNode[]; calls: string[] } {
  const nodes = buildPath(DEEP_PATH, DEEP_SPACING);
  const calls: string[] = [];
  contractFirstWedge(nodes, twin, calls);
  return { nodes, calls };
}

describe('AnnulusWedgeCompaction.contractWedge: the loop equals the verbatim recursion', () => {
  it(`${TREES} seeded trees, every sorter: calls, locations and ORDER_IDs equal the twin`, TIMEOUT, () => {
    const rnd = seededRandom(20_261_217);
    const mismatches: number[] = [];
    let contracted = 0;
    let capped = 0;
    for (let i = 0; i < TREES; i++) {
      const spec = randomSpec(SHAPES[i % SHAPES.length]!, 1 + Math.floor(rnd() * MAX_NODES), rnd);
      const setup = setupOf(i);
      const expected = runCompaction(spec, setup, true);
      const actual = runCompaction(spec, setup, false);
      if (actual.join('|') !== expected.join('|')) {
        mismatches.push(i);
      }
      contracted += expected.some((entry) => entry.startsWith('contractLayer') && entry.endsWith(' true')) ? 1 : 0;
      capped += expected.includes(CAP_MESSAGE) ? 1 : 0;
    }
    expect(mismatches).toEqual([]);
    // most runs end on their own; the cap only ends the levels that cross the root's center for ever
    expect(capped).toBeLessThan(TREES / 4);
    // the comparison has power: many trees contract at least one level
    expect(contracted).toBeGreaterThan(TREES / 4);
  });

  it(`a ${DEEP_PATH}-level wedge is contracted without overflow, like the twin`, TIMEOUT, () => {
    const port = deepRun(false);
    // the wedge's levels are nodes 1 .. DEEP_PATH - 1, each contracted once and undone once
    const levels = DEEP_PATH - 1;
    expect(port.calls).toHaveLength(2 * levels);
    expect(port.calls.slice(0, 2)).toEqual(['contractLayer 1 true', 'contractLayer 1 false']);
    expect(port.calls.at(-1)).toBe(`contractLayer ${levels} false`);
    let twin: ReturnType<typeof deepRun> | null = null;
    try {
      twin = deepRun(true);
    } catch (e) {
      expect(e).toBeInstanceOf(RangeError);
    }
    if (twin !== null) {
      expect(twin.calls).toEqual(port.calls);
      expect(bitsOf(twin.nodes)).toEqual(bitsOf(port.nodes));
    }
  });

  it('a successor cycle below the root (r→a, a→b, b→a) throws RangeError, like the twin', ENDLESS_TIMEOUT, () => {
    // `compact` never reaches `contractWedge` on a cycle: its contour pass first loops for ever in the Java `while` of
    // AnnulusWedgeCompaction.java:204 (a loop, not a recursion). Called directly, each level overlaps its predecessor, so none
    // contracts and the levels [a], [b], [a], ... never empty: the Java tail recursion never ends and throws
    // StackOverflowError; the loop counts the levels it enters
    const run = (twin: boolean): void => {
      const { r, a, b } = buildSuccessorCycle();
      contractFirstWedge([r, a, b], twin, []);
    };
    expectDepthCheck(
      thrownBy(() => run(false)),
      'AnnulusWedgeCompaction.contractWedge (',
    );
    const twinError = thrownBy(() => run(true));
    expect(twinError).toBeInstanceOf(RangeError);
    expect((twinError as RangeError).message).toBe(STACK_OVERFLOW_MESSAGE);
  });
});
