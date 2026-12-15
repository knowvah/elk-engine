// SPDX-License-Identifier: EPL-2.0
// Proof of the explicit-stack loops of `NodeOrderer.orderLevelFanDescendants` and `orderLevelConstraint` (mission
// tree-option-recursions, #166, D3/D4) against verbatim transcriptions of the recursive Java (`NodeOrderer.java:107-163`
// and `:198-288`), compared through `process` on seeded trees prepared by the real FanProcessor, in each weighting: every
// node's POSITION, FAN, DESCENDANTS, outgoing-edge order and property order, the error, and a recording monitor's
// begin/worked/subTask/done/log sequence with every work value as float bits; a throw injected part-way through the walk;
// plus a depth no recursion survives and the depth limit. The twins call the same private statics as the port
// (`resetOutgoingEdges`, `fillGapsWithLeaves`, the `place*` helpers, through `S`), so this file proves the loops, not those
// statics: they are proven by NodeOrderer.test.ts and the mrtree replays.
import { afterEach, describe, expect, it, vi } from 'vitest';
import { expectDepthCheck } from '../../../../test/helpers/depth-check.js';
import { graphOf, runOn } from '../../../../test/helpers/mrtree-processor-replay.js';
import { specOf } from '../../../../test/helpers/mrtree-tree-fixtures.js';
import { seededRandom } from '../../../../test/helpers/spore-tree-fixtures.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import type { IElkProgressMonitor } from '../../../core/util/IElkProgressMonitor.js';
import type { IProperty } from '../../../graph/properties/IProperty.js';
import { PropertyHolderComparator } from '../../../graph/properties/PropertyHolderComparator.js';
import * as Int32 from '../../../java/lang/Int32.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { LinkedList } from '../../../java/util/LinkedList.js';
import type { TEdge } from '../graph/TEdge.js';
import type { TGraph } from '../graph/TGraph.js';
import type { TNode } from '../graph/TNode.js';
import { FanProcessor } from '../intermediate/FanProcessor.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { MrTreeOptions } from '../options/MrTreeOptions.js';
import { OrderWeighting } from '../options/OrderWeighting.js';
import { NodeOrderer } from './NodeOrderer.js';

/** The private state and methods of `NodeOrderer` under proof (test-only access). */
interface Internals {
  weighting: OrderWeighting | null;
  debug: boolean;
  orderLevelFanDescendants(currentLevel: LinkedList<TNode>, progressMonitor: IElkProgressMonitor): void;
  orderLevelConstraint(currentLevel: LinkedList<TNode>, progressMonitor: IElkProgressMonitor): void;
}

/** The private static helpers both twins call, as the recursive port did. */
interface Statics {
  findFirstLeave(currentLevel: LinkedList<TNode>, sortProperty: IProperty<number>): number;
  resetOutgoingEdges(tPNode: TNode, children: LinkedList<TNode>): void;
  fillGapsWithLeaves(tPNode: TNode, leaves: LinkedList<TNode>, sortProperty: IProperty<number>, pos: number): number;
  placeNonDuplicateConstraints(sortedNodes: (TNode | null)[], inBoundNodes: TNode[]): void;
  placeDuplicateConstraints(sortedNodes: (TNode | null)[], inBoundNodes: TNode[]): void;
  placeOutOfBoundAndUndefined(sortedNodes: (TNode | null)[], outOfBound: TNode[], undefinedNodes: TNode[]): void;
}

type MethodName = 'orderLevelFanDescendants' | 'orderLevelConstraint';
type Twin = (self: Internals, currentLevel: LinkedList<TNode>, progressMonitor: IElkProgressMonitor) => void;

const S = NodeOrderer as unknown as Statics;
const TREES = 60;
const DEEP_DEPTH = 15_000;
const TIMEOUT = 60_000;
const DEBUG_STRIDE = 7;
const CONSTRAINT_PROBABILITY = 0.6;
/** Constraints drawn from -1 (undefined) up to this bound, beyond most levels' size (out of bound). */
const CONSTRAINT_BOUND = 6;
const WEIGHTINGS = [OrderWeighting.FAN, OrderWeighting.DESCENDANTS, OrderWeighting.CONSTRAINT] as const;
/** The injected fault: its message, the stride of the `begin` it fires at, and how many seeded runs it must cut short. */
const FAULT_MESSAGE = 'injected fault';
const FAULT_STRIDE = 5;
const MIN_FAULTED = TREES;

/** A throw at the `at`-th `begin` of a monitor tree (shared by its sub-monitors), counted in `begins`. */
interface Fault {
  readonly at: number;
  begins: number;
}

/** `Collections.sort(list, comparator)`, as the port's module-local `sortList`. */
function sortList<E>(list: LinkedList<E>, comparator: (a: E, b: E) => number): void {
  const sorted = list.toArray().sort(comparator);
  list.clear();
  list.addAll(sorted);
}

/** Verbatim transcription of the recursive Java `orderLevelFanDescendants` (NodeOrderer.java:107, call `:154`). */
function twinFanDescendants(
  self: Internals,
  currentLevel: LinkedList<TNode>,
  progressMonitor: IElkProgressMonitor,
): void {
  progressMonitor.begin('Processor arrange level', 1);
  let sortProperty = InternalProperties.FAN;
  if (self.weighting === OrderWeighting.DESCENDANTS) {
    sortProperty = InternalProperties.DESCENDANTS;
  }
  let pos = 0;
  sortList(currentLevel, PropertyHolderComparator.with(sortProperty));
  const firstOcc = S.findFirstLeave(currentLevel, sortProperty);
  const inners = new LinkedList<TNode>(currentLevel.toArray().slice(0, firstOcc));
  const leaves = new LinkedList<TNode>(currentLevel.toArray().slice(firstOcc, currentLevel.size()));
  if (inners.isEmpty()) {
    for (const tENode of leaves) {
      tENode.setProperty(InternalProperties.POSITION, pos++);
    }
  } else {
    const size = inners.size();
    for (const tPNode of inners) {
      tPNode.setProperty(InternalProperties.POSITION, pos++);
      const children = tPNode.getChildrenCopy();
      twinFanDescendants(self, children, progressMonitor.subTask(Int32.div(1, size))!);
      const byPosition = PropertyHolderComparator.with(InternalProperties.POSITION);
      sortList(children, (a, b) => byPosition(b, a));
      S.resetOutgoingEdges(tPNode, children);
      pos = S.fillGapsWithLeaves(tPNode, leaves, sortProperty, pos);
    }
  }
  progressMonitor.done();
}

/** Verbatim transcription of the recursive Java `orderLevelConstraint` (NodeOrderer.java:198, call `:280`). */
function twinConstraint(self: Internals, currentLevel: LinkedList<TNode>, progressMonitor: IElkProgressMonitor): void {
  progressMonitor.begin('Processor arrange level', 1);
  if (self.debug) {
    progressMonitor.log('OrderLevelConstraint!');
  }
  const level = currentLevel.toArray();
  const levelSize = currentLevel.size();
  const constraint = (x: TNode): number => x.getProperty(MrTreeOptions.POSITION_CONSTRAINT);
  const undefinedNodes = level.filter((x) => constraint(x) < 0);
  const inBoundNodes = level.filter((x) => constraint(x) < levelSize && constraint(x) >= 0);
  const outOfBoundNodes = level.filter((x) => constraint(x) >= levelSize);
  const sortedNodes: (TNode | null)[] = new Array<TNode | null>(levelSize).fill(null);
  S.placeNonDuplicateConstraints(sortedNodes, inBoundNodes);
  S.placeDuplicateConstraints(sortedNodes, inBoundNodes);
  S.placeOutOfBoundAndUndefined(sortedNodes, outOfBoundNodes, undefinedNodes);
  for (let i = 0; i < sortedNodes.length; i++) {
    sortedNodes[i]!.setProperty(InternalProperties.POSITION, i);
  }
  const inners = level.filter((x) => x.getProperty(InternalProperties.FAN) !== 0);
  for (const tPNode of inners) {
    const children = tPNode.getChildrenCopy();
    twinConstraint(self, children, progressMonitor.subTask(Int32.div(1, inners.length))!);
    sortList(children, PropertyHolderComparator.with(InternalProperties.POSITION));
    S.resetOutgoingEdges(tPNode, children);
  }
  progressMonitor.done();
}

/** The raw bits of a float value as 8 hex digits. */
function floatBits(value: number): string {
  const view = new DataView(new ArrayBuffer(4));
  view.setFloat32(0, value);
  return view.getUint32(0).toString(16).padStart(8, '0');
}

/**
 * A `BasicProgressMonitor` whose every hook appends to one shared event list, tagged with the monitor's creation index:
 * the full chain (`internalWorked` reaches every ancestor), so the recorded `doWorked` sequence is the real one.
 */
class RecordingMonitor extends BasicProgressMonitor {
  private readonly index: number;

  constructor(
    private readonly events: unknown[][],
    private readonly fault: Fault | null = null,
  ) {
    super();
    this.index = events.filter((e) => e[0] === 'new').length;
    events.push(['new', this.index]);
  }

  protected override doBegin(name: string, totalWork: number, top: boolean, maxLevels: number): void {
    this.events.push(['begin', this.index, name, floatBits(totalWork), top, maxLevels]);
    if (this.fault !== null && ++this.fault.begins === this.fault.at) {
      throw new Error(FAULT_MESSAGE);
    }
  }

  override worked(work: number): void {
    this.events.push(['worked', this.index, floatBits(work)]);
    super.worked(work);
  }

  protected override doWorked(completedWork: number, totalWork: number, top: boolean): void {
    this.events.push(['doWorked', this.index, floatBits(completedWork), floatBits(totalWork), top]);
  }

  protected override doDone(top: boolean, maxLevels: number): void {
    this.events.push(['done', this.index, top, maxLevels]);
  }

  protected override doSubTask(work: number, maxLevels: number): BasicProgressMonitor {
    this.events.push(['subTask', this.index, floatBits(work), maxLevels]);
    return new RecordingMonitor(this.events, this.fault).withLogging(this.isLoggingEnabled());
  }

  override log(object: unknown): void {
    this.events.push(['log', this.index, String(object)]);
    super.log(object);
  }
}

/**
 * A seeded tree with its edges inserted in a shuffled order (so the child orders vary), node 0 the root, the weighting,
 * debug mode on every seventh seed and, for CONSTRAINT, position constraints on most nodes (undefined, in bound,
 * duplicate and out of bound); FAN and DESCENDANTS from the real FanProcessor.
 */
function buildGraph(seed: number, weighting: OrderWeighting): TGraph {
  const spec = specOf(seed);
  const rnd = seededRandom(seed);
  const edges = spec.parents.map((parent, i) => [parent, i + 1] as const);
  for (let i = edges.length - 1; i > 0; i--) {
    const j = Math.floor(rnd() * (i + 1));
    [edges[i], edges[j]] = [edges[j]!, edges[i]!];
  }
  const { g, nodes } = graphOf(spec.rects.length, edges);
  nodes[0]!.setProperty(InternalProperties.ROOT, true);
  g.setProperty(MrTreeOptions.WEIGHTING, weighting);
  g.setProperty(MrTreeOptions.DEBUG_MODE, seed % DEBUG_STRIDE === 0);
  if (weighting === OrderWeighting.CONSTRAINT) {
    for (const node of nodes) {
      if (rnd() < CONSTRAINT_PROBABILITY) {
        node.setProperty(MrTreeOptions.POSITION_CONSTRAINT, Math.floor(rnd() * (CONSTRAINT_BOUND + 1)) - 1);
      }
    }
  }
  runOn(new FanProcessor(), g);
  return g;
}

/** Every node's ordering properties, outgoing-edge order (as indexes into the graph's edges) and property order. */
function ordering(graph: TGraph): unknown {
  const edgeIndex = new Map<TEdge, number>([...graph.getEdges()].map((e, i) => [e, i]));
  return [...graph.getNodes()].map((node) => [
    node.getProperty(InternalProperties.POSITION),
    node.getProperty(InternalProperties.FAN),
    node.getProperty(InternalProperties.DESCENDANTS),
    [...node.getOutgoingEdges()].map((e) => edgeIndex.get(e)),
    [...node.getChildren()].map((c) => c.id),
    [...node.getAllProperties()].map(([key]) => key.getId()),
  ]);
}

/** Runs `process` with `twin` (or the port, given `null`) in place of `method`; records every effect. */
function run(method: MethodName, twin: Twin | null, graph: TGraph, faultAt: number | null = null): unknown {
  if (twin !== null) {
    vi.spyOn(NodeOrderer.prototype as unknown as Internals, method).mockImplementation(function (
      this: Internals,
      currentLevel: LinkedList<TNode>,
      progressMonitor: IElkProgressMonitor,
    ) {
      twin(this, currentLevel, progressMonitor);
    });
  }
  const events: unknown[][] = [];
  const fault = faultAt === null ? null : { at: faultAt, begins: 0 };
  const monitor = new RecordingMonitor(events, fault).withLogging(true);
  let error: string | null = null;
  try {
    new NodeOrderer().process(graph, monitor);
  } catch (e) {
    error = `${(e as Error).constructor.name}: ${(e as Error).message}`;
  } finally {
    vi.restoreAllMocks();
  }
  return { error, ordering: ordering(graph), events };
}

const SEEDS = Array.from({ length: TREES }, (_, i) => i + 1);
const CASES = WEIGHTINGS.flatMap((weighting) =>
  SEEDS.map((seed) => {
    const method: MethodName =
      weighting === OrderWeighting.CONSTRAINT ? 'orderLevelConstraint' : 'orderLevelFanDescendants';
    const twin = weighting === OrderWeighting.CONSTRAINT ? twinConstraint : twinFanDescendants;
    return [weighting.toString(), seed, method, twin, weighting] as const;
  }),
);

describe('NodeOrderer.orderLevel* explicit stack (AC6, #166)', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it.each(CASES)('%s seed %i: every effect of %s equals the recursive twin', (_name, seed, method, twin, weighting) => {
    const expected = run(method, twin, buildGraph(seed, weighting));
    expect(run(method, null, buildGraph(seed, weighting))).toEqual(expected);
  });

  it.each(CASES)(
    '%s seed %i: a throw part-way through %s leaves every effect as the twin leaves it',
    (_name, seed, method, twin, weighting) => {
      // the monitor throws at a seeded `begin`: the levels begun, positioned and left unfinished must match
      const faultAt = 2 + (seed % FAULT_STRIDE);
      const expected = run(method, twin, buildGraph(seed, weighting), faultAt);
      expect(run(method, null, buildGraph(seed, weighting), faultAt)).toEqual(expected);
    },
  );

  it(`at least ${String(MIN_FAULTED)} of the faulted runs throw part-way, after a level began`, () => {
    const outcomes = CASES.map(
      ([, seed, method, , weighting]) =>
        run(method, null, buildGraph(seed, weighting), 2 + (seed % FAULT_STRIDE)) as {
          error: string | null;
          events: unknown[][];
        },
    );
    const faulted = outcomes.filter(
      (o) => o.error === `Error: ${FAULT_MESSAGE}` && o.events.filter((e) => e[0] === 'begin').length > 2,
    );
    expect(faulted.length).toBeGreaterThanOrEqual(MIN_FAULTED);
  });

  it('every weighting records sub-tasks, worked steps and, on the debug seeds, the constraint log', () => {
    const events = WEIGHTINGS.flatMap((w) =>
      SEEDS.flatMap(
        (seed) => (run('orderLevelConstraint', null, buildGraph(seed, w)) as { events: unknown[][] }).events,
      ),
    );
    expect(events.filter((e) => e[0] === 'subTask').length).toBeGreaterThan(TREES * WEIGHTINGS.length);
    expect(events.filter((e) => e[0] === 'doWorked').length).toBeGreaterThan(TREES * WEIGHTINGS.length);
    expect(events.some((e) => e[0] === 'log' && e[2] === 'OrderLevelConstraint!')).toBe(true);
  });
});

/**
 * A caterpillar of `depth` levels: spine node `k` is `n<2k>`, its leaf `n<2k+1>`, the spine edge first. FAN is 1 on the
 * spine nodes that have children and 0 elsewhere, DESCENDANTS the spine node's descendant count, as the zero pattern
 * FanProcessor gives (only zero, non-zero and the order of the values reach the orderer on a caterpillar).
 */
function deepCaterpillar(depth: number, weighting: OrderWeighting): { g: TGraph; nodes: TNode[] } {
  const edges: [number, number][] = [];
  for (let k = 0; k < depth - 1; k++) {
    edges.push([2 * k, 2 * k + 2], [2 * k, 2 * k + 1]);
  }
  const { g, nodes } = graphOf(2 * depth - 1, edges);
  nodes[0]!.setProperty(InternalProperties.ROOT, true);
  g.setProperty(MrTreeOptions.WEIGHTING, weighting);
  nodes.forEach((node, i) => {
    const inner = i % 2 === 0 && i < 2 * (depth - 1);
    node.setProperty(InternalProperties.FAN, inner ? 1 : 0);
    node.setProperty(InternalProperties.DESCENDANTS, inner ? 2 * depth - 2 - i : 0);
  });
  return { g, nodes };
}

/**
 * Runs `process` on a monitor whose sub-tasks report no work upwards (`maxLevels` 1 makes every sub-monitor's 0):
 * the infinite chain of the pipelines makes `BasicProgressMonitor.internalWorked` recurse once per level when the
 * deepest monitor finishes, a separate site (D8), so this keeps the case to the orderer's own recursion.
 */
function attempt(graph: TGraph, method: MethodName, twin: Twin | null): { ordering: unknown } | { error: Error } {
  if (twin !== null) {
    vi.spyOn(NodeOrderer.prototype as unknown as Internals, method).mockImplementation(function (
      this: Internals,
      currentLevel: LinkedList<TNode>,
      progressMonitor: IElkProgressMonitor,
    ) {
      twin(this, currentLevel, progressMonitor);
    });
  }
  try {
    new NodeOrderer().process(graph, new BasicProgressMonitor(1));
  } catch (e) {
    return { error: e as Error };
  } finally {
    vi.restoreAllMocks();
  }
  return { ordering: ordering(graph) };
}

/**
 * The expected POSITION and first child of every spine node of the deep caterpillar, from the Java. FAN/DESCENDANTS
 * (`:118`, ascending): a level [spine, leaf] sorts to [leaf, spine], both inner (`:121-129` stops at the spine's non-zero
 * value), so the leaf takes 0 and the spine 1; the last level has two zeros, stays [spine, leaf] and takes 0, 1; the
 * reverse sort (`:157`) leaves each parent's edges [spine, leaf] except the last parent's, [leaf, spine]. CONSTRAINT: no
 * constraint, so each level keeps its edge order (`:255-260`): spine 0, leaf 1, and the ascending sort (`:283`) keeps it.
 */
function expectedOf(depth: number, weighting: OrderWeighting): { positions: number[]; firstChild: number[] } {
  const constraint = weighting === OrderWeighting.CONSTRAINT;
  const positions = Array.from({ length: 2 * depth - 1 }, (_, i) => expectedPosition(i, depth, constraint));
  const firstChild: number[] = [];
  for (let k = 0; k < depth - 1; k++) {
    firstChild.push(!constraint && k === depth - 2 ? 2 * k + 1 : 2 * k + 2);
  }
  return { positions, firstChild };
}

/** Node `i`'s expected POSITION (see {@link expectedOf}): the root, CONSTRAINT and the last level put spines at 0. */
function expectedPosition(i: number, depth: number, constraint: boolean): number {
  const spine = i % 2 === 0;
  if (i === 0 || constraint || i >= 2 * depth - 3) {
    return spine ? 0 : 1;
  }
  return spine ? 1 : 0;
}

const TWINS = [
  [OrderWeighting.FAN, 'orderLevelFanDescendants', twinFanDescendants],
  [OrderWeighting.DESCENDANTS, 'orderLevelFanDescendants', twinFanDescendants],
  [OrderWeighting.CONSTRAINT, 'orderLevelConstraint', twinConstraint],
] as const;

describe.each(TWINS)('NodeOrderer %s deep and limit (AC6, #166)', (weighting, method, twin) => {
  it(
    `a ${String(DEEP_DEPTH)}-level caterpillar completes like the twin`,
    () => {
      const p = deepCaterpillar(DEEP_DEPTH, weighting);
      const port = attempt(p.g, method, null);
      expect(port).toHaveProperty('ordering');
      const expected = expectedOf(DEEP_DEPTH, weighting);
      expect(p.nodes.map((n) => n.getProperty(InternalProperties.POSITION))).toEqual(expected.positions);
      expect(
        p.nodes
          .filter((_n, i) => i % 2 === 0 && i < 2 * (DEEP_DEPTH - 1))
          .map((n) => n.getOutgoingEdges().getFirst().getTarget()!.id),
      ).toEqual(expected.firstChild);
      const twinResult = attempt(deepCaterpillar(DEEP_DEPTH, weighting).g, method, twin);
      if ('error' in twinResult) {
        // the recursive twin may overflow the stack; the port must not
        expect(twinResult.error).toBeInstanceOf(RangeError);
      } else {
        expect(twinResult).toEqual(port);
      }
    },
    TIMEOUT,
  );

  it(
    // After DFSTreeifyer the graph is a tree, so no input makes the recursion endless (D4): the depth check is asserted
    // on a path of MAX_STACK_DEPTH + 2 levels, one activation per level.
    `a path of MAX_STACK_DEPTH + 2 levels: RangeError, as the Java StackOverflowError`,
    () => {
      const n = MAX_STACK_DEPTH + 2;
      const { g, nodes } = graphOf(
        n,
        Array.from({ length: n - 1 }, (_, i) => [i, i + 1] as const),
      );
      nodes[0]!.setProperty(InternalProperties.ROOT, true);
      g.setProperty(MrTreeOptions.WEIGHTING, weighting);
      nodes.forEach((node, i) => {
        node.setProperty(InternalProperties.FAN, i < n - 1 ? 1 : 0);
        node.setProperty(InternalProperties.DESCENDANTS, n - 1 - i);
      });
      const port = attempt(g, method, null) as { error: Error };
      expectDepthCheck(port.error, 'NodeOrderer');
    },
    TIMEOUT,
  );
});
