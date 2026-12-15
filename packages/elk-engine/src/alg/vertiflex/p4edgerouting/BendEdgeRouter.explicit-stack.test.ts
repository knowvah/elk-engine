// SPDX-License-Identifier: EPL-2.0
// Proof of the explicit-stack `routeEdges` (mission tree-option-recursions, #166, D3/D4) against a verbatim transcription of
// the recursive Java (`BendEdgeRouter.java:56-79`) on seeded trees, laid out end to end with `layoutStrategy=BEND` and
// routed directly (with edges leaving ports and nodes without a bend height), compared at raw bits, property-map order
// and the thrown class and message, plus a depth no recursion survives and a recursion without end.
import { afterEach, describe, expect, it, vi } from 'vitest';
import { expectDepthCheck } from '../../../../test/helpers/depth-check.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { STACK_OVERFLOW_MESSAGE } from '../../../java/lang/StackDepth.js';
import { runOnRaisedStack } from '../../../../test/helpers/raised-stack.js';
import { pathSpec, type TreeSpec } from '../../../../test/helpers/spore-tree-fixtures.js';
import { dumpVertiFlex } from '../../../../test/helpers/vertiflex-replay-dump.js';
import {
  buildBentGraph,
  buildRoutedGraph,
  cycleRoot,
  nodeAndEdgePropertyKeys,
  specOf,
  thrown,
} from '../../../../test/helpers/vertiflex-tree-fixtures.js';
import { InternalProperties } from '../InternalProperties.js';
import { VertiFlexLayoutProvider } from '../VertiFlexLayoutProvider.js';
import { BendEdgeRouter } from './BendEdgeRouter.js';

/** The private method of `BendEdgeRouter` under proof (test-only access). */
interface Internals {
  routeEdges(node: ElkNode): void;
}

const TREES = 60;
const MIN_LAID_OUT = 40;
const MIN_THROWN = 5;
const DEEP_DEPTH = 15_000;
const TIMEOUT = 60_000;

/** Verbatim transcription of the recursive Java `routeEdges` (BendEdgeRouter.java:56), with the port's unboxing check. */
function twinRouteEdges(node: ElkNode): void {
  for (const edge of ElkGraphUtil.allOutgoingEdges(node)) {
    const target = ElkGraphUtil.connectableShapeToNode(edge.getTargets().get(0)!)!;
    const section = ElkGraphUtil.firstEdgeSection(edge, true, true);

    const startX = node.getX() + node.getWidth() / 2;
    const startY = node.getY() + node.getHeight();
    const endX = target.getX() + target.getWidth() / 2;
    const endY = target.getY();

    section.setStartLocation(startX, startY);
    section.setEndLocation(endX, endY);

    const boxedBendHeight = target.getProperty(InternalProperties.EDGE_BEND_HEIGHT) as number | null;
    if (boxedBendHeight === null) {
      throw new TypeError('Cannot unbox a null Double (EDGE_BEND_HEIGHT)');
    }
    // the Java's `bendheight` and `epsilon` (0.0001) locals, inlined for the 30-NLOC limit
    if (
      Math.abs(boxedBendHeight - (endY - target.getParent()!.getProperty(CoreOptions.SPACING_NODE_NODE) / 2)) > 0.0001
    ) {
      ElkGraphUtil.createBendPoint(section, endX, boxedBendHeight);
    }
    twinRouteEdges(target);
  }
}

type Impl = typeof twinRouteEdges;

interface Outcome {
  readonly error: string | null;
  readonly exits: unknown[];
  readonly keys: string[][];
  readonly dump: unknown;
}

const original = (BendEdgeRouter.prototype as unknown as Internals).routeEdges;

const describeError = (e: unknown): string => `${(e as Error).constructor.name}: ${(e as Error).message}`;

/** Lays a spec out with `impl` in place of the method; records the graph at the method's exit, at the end and on a throw. */
function run(spec: TreeSpec, seed: number, impl: Impl): Outcome {
  const graph = buildBentGraph(spec, seed % 4, seed);
  const exits: unknown[] = [];
  let active = false;
  vi.spyOn(BendEdgeRouter.prototype as unknown as Internals, 'routeEdges').mockImplementation(function (
    this: Internals,
    node: ElkNode,
  ) {
    // a recursive port re-enters through the spy: nested activations run the original and record nothing
    if (active) {
      original.call(this, node);
      return;
    }
    active = true;
    impl(node);
    active = false;
    exits.push([nodeAndEdgePropertyKeys(graph), dumpVertiFlex(graph)]);
  });
  let error: string | null = null;
  try {
    new VertiFlexLayoutProvider().layout(graph, new BasicProgressMonitor());
  } catch (e) {
    error = describeError(e);
  }
  vi.restoreAllMocks();
  return { error, exits, keys: nodeAndEdgePropertyKeys(graph), dump: dumpVertiFlex(graph) };
}

/** Routes a spec's graph directly from node 0 with `impl`; the thrown error and the graph's state afterwards. */
function routeDirect(spec: TreeSpec, seed: number, impl: Impl, withHole = true): unknown {
  const graph = buildRoutedGraph(spec, seed, withHole);
  let error: string | null = null;
  try {
    impl(graph.getChildren().get(0));
  } catch (e) {
    error = describeError(e);
  }
  return [error, nodeAndEdgePropertyKeys(graph), dumpVertiFlex(graph)];
}

const portImpl: Impl = (node) => original.call(new BendEdgeRouter(), node);

/**
 * The deep path routed directly by the port or the twin, every bend height present (`raised-stack.ts` calls it on a
 * raised stack, where the twin completes). Exported for that worker only.
 */
export function deepRoute(impl: 'port' | 'twin'): unknown {
  return routeDirect(pathSpec(DEEP_DEPTH, 20), 1, impl === 'port' ? portImpl : twinRouteEdges, false);
}

/** The cycle a→b, b→c, c→b with a bend height on every node, so the routing reaches the recursive call each time. */
function cycleWithBendHeights(): ElkNode {
  const root = cycleRoot();
  for (const node of root.getParent()!.getChildren()) {
    node.setProperty(InternalProperties.EDGE_BEND_HEIGHT, -10);
  }
  return root;
}

const SEEDS = Array.from({ length: TREES }, (_, i) => i + 1);

describe('BendEdgeRouter.routeEdges explicit stack (AC6, #166)', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it.each(SEEDS)('seed %i: every effect of the layout equals the recursive twin', (seed) => {
    const expected = run(specOf(seed), seed, twinRouteEdges);
    expect(run(specOf(seed), seed, portImpl)).toEqual(expected);
  });

  it(`at least ${String(MIN_LAID_OUT)} of the trees reach the method and lay out`, () => {
    const outcomes = SEEDS.map((seed) => run(specOf(seed), seed, portImpl));
    expect(outcomes.filter((o) => o.error === null && o.exits.length === 1).length).toBeGreaterThanOrEqual(
      MIN_LAID_OUT,
    );
  });

  it.each(SEEDS)('seed %i: routing directly, ports and missing bend heights included, equals the twin', (seed) => {
    expect(routeDirect(specOf(seed), seed, portImpl)).toEqual(routeDirect(specOf(seed), seed, twinRouteEdges));
  });

  it(`at least ${String(MIN_THROWN)} direct routings throw the unboxing TypeError mid-walk`, () => {
    const errors = SEEDS.map((seed) => (routeDirect(specOf(seed), seed, portImpl) as [string | null])[0]);
    expect(
      errors.filter((e) => e === 'TypeError: Cannot unbox a null Double (EDGE_BEND_HEIGHT)').length,
    ).toBeGreaterThanOrEqual(MIN_THROWN);
  });

  it(
    `a ${String(DEEP_DEPTH)}-node path equals the twin run on a raised stack`,
    async () => {
      const twin = await runOnRaisedStack<unknown>(import.meta.url, 'deepRoute', ['twin']);
      expect(deepRoute('port')).toEqual(twin);
    },
    TIMEOUT,
  );

  it(
    `a ${String(DEEP_DEPTH)}-node path completes like the twin`,
    () => {
      // under --jitless the recursive twin may overflow the interpreter's stack; the port must not
      const spec = pathSpec(DEEP_DEPTH, 20);
      const port = routeDirect(spec, 1, portImpl, false) as [string | null, string[][], { edges: unknown[] }];
      expect(port[0]).toBeNull();
      expect(port[2].edges).toHaveLength(DEEP_DEPTH - 1);
      // routeDirect records the throw in its outcome: the twin either equals the port or overflowed
      const twin = routeDirect(spec, 1, twinRouteEdges, false) as [string | null];
      if (twin[0] === null) {
        expect(twin).toEqual(port);
      } else {
        expect(twin[0]).toBe(`RangeError: ${STACK_OVERFLOW_MESSAGE}`);
      }
    },
    TIMEOUT,
  );

  it(
    'outgoing edges a→b, b→c, c→b from the root a: a recursion without end throws RangeError like the twin',
    { timeout: 60_000 },
    () => {
      // the Java recursion never ends and throws StackOverflowError; the explicit stack is depth-checked (checkStackDepth)
      const portError = thrown(() => portImpl(cycleWithBendHeights()));
      const twinError = thrown(() => twinRouteEdges(cycleWithBendHeights()));
      expectDepthCheck(portError, 'at BendEdgeRouter.');
      expect(twinError).toBeInstanceOf(RangeError);
      expect(twinError.message).toBe(STACK_OVERFLOW_MESSAGE);
    },
  );
});
