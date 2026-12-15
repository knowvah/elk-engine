// SPDX-License-Identifier: EPL-2.0
// Proof of the explicit-stack `recursiveBentlinePlacement` (mission tree-option-recursions, #166, D3/D4) against a verbatim
// transcription of the recursive Java (`RelativeXPlacer.java:295-402`, over the ported step helpers) on seeded trees laid
// out end to end with `layoutStrategy=BEND`, compared at raw bits, outline structures and property-map order, plus a
// depth no recursion survives and a recursion without end. The twin runs over the same ported step helpers as the port, so
// this file proves the loop, not the helpers: those are proven by the vertiflex replays and the oracle sweeps.
import { afterEach, describe, expect, it, vi } from 'vitest';
import { expectDepthCheck } from '../../../../test/helpers/depth-check.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { STACK_OVERFLOW_MESSAGE } from '../../../java/lang/StackDepth.js';
import { canonicalHex } from '../../../../test/helpers/double-hex.js';
import { runOnRaisedStack } from '../../../../test/helpers/raised-stack.js';
import { pathSpec, type TreeSpec } from '../../../../test/helpers/spore-tree-fixtures.js';
import { dumpVertiFlex } from '../../../../test/helpers/vertiflex-replay-dump.js';
import {
  buildBentGraph,
  caterpillarSpec,
  cycleRoot,
  propertyKeys,
  specOf,
  thrown,
} from '../../../../test/helpers/vertiflex-tree-fixtures.js';
import { InternalProperties } from '../InternalProperties.js';
import { VertiFlexLayoutProvider } from '../VertiFlexLayoutProvider.js';
import { NodeYPlacer } from '../p1yplacement/NodeYPlacer.js';
import { RelativeXPlacer } from './RelativeXPlacer.js';
import {
  computeBentRootMove,
  setBendHeightsLeft,
  setBendHeightsRight,
  shiftChildrenAndSetBendHeights,
  updateBentOutlines,
} from './RelativeXPlacerBentSteps.js';
import { bundleChildren } from './RelativeXPlacerBundling.js';
import { castToElkNode } from './RelativeXPlacerChildren.js';
import type { OutlineNode } from './OutlineNode.js';
import { makeSimpleOutlines } from './RelativeXPlacerOutlines.js';
import { updateMinMax } from './RelativeXPlacerStraightSteps.js';

/** The private members of `RelativeXPlacer` the twin and the deep case drive (test-only access). */
interface Internals {
  spacingNodeNode: number;
  considerNodeModelOrder: boolean;
  recursiveBentlinePlacement(graph: ElkNode): void;
}

const TREES = 60;
const MIN_LAID_OUT = 40;
const DEEP_DEPTH = 15_000;
const TIMEOUT = 120_000;

/** Verbatim transcription of the recursive Java `recursiveBentlinePlacement` (RelativeXPlacer.java:295). */
function twinRecursiveBentlinePlacement(self: Internals, graph: ElkNode): void {
  makeSimpleOutlines(graph, self.spacingNodeNode);

  if (!graph.getOutgoingEdges().isEmpty()) {
    const children: ElkNode[] = [];
    for (let i = 0; i < graph.getOutgoingEdges().size(); i++) {
      const child = castToElkNode(graph.getOutgoingEdges().get(i).getTargets().get(0)!);
      twinRecursiveBentlinePlacement(self, child);
      children.push(child);
    }

    const childrenSize = children.length;

    for (let i = 0; i < children.length - 1; i++) {
      bundleChildren(children[0]!, children[i]!, children[i + 1]!);
    }

    const moveRoot = computeBentRootMove(graph, children);
    shiftChildrenAndSetBendHeights(children, moveRoot);

    const globalBendHeight = setBendHeightsRight(graph, children, childrenSize);
    setBendHeightsLeft(graph, children, childrenSize, globalBendHeight);

    updateBentOutlines(graph, children, childrenSize);

    updateMinMax(graph, children);
  }
}

type Impl = typeof twinRecursiveBentlinePlacement;

interface Outcome {
  readonly error: string | null;
  readonly exits: unknown[];
  readonly keys: string[][];
  readonly dump: unknown;
}

const original = (RelativeXPlacer.prototype as unknown as Internals).recursiveBentlinePlacement;

/** Lays a spec out with `impl` in place of the method; records the graph at the method's exit, at the end and on a throw. */
function run(spec: TreeSpec, mode: number, seed: number, impl: Impl): Outcome {
  const graph = buildBentGraph(spec, mode, seed);
  const exits: unknown[] = [];
  let active = false;
  vi.spyOn(RelativeXPlacer.prototype as unknown as Internals, 'recursiveBentlinePlacement').mockImplementation(
    function (this: Internals, node: ElkNode) {
      // a recursive port re-enters through the spy: nested activations run the original and record nothing
      if (active) {
        original.call(this, node);
        return;
      }
      active = true;
      impl(this, node);
      active = false;
      exits.push([propertyKeys(graph), dumpVertiFlex(graph)]);
    },
  );
  let error: string | null = null;
  try {
    new VertiFlexLayoutProvider().layout(graph, new BasicProgressMonitor());
  } catch (e) {
    error = `${(e as Error).constructor.name}: ${(e as Error).message}`;
  }
  vi.restoreAllMocks();
  return { error, exits, keys: propertyKeys(graph), dump: dumpVertiFlex(graph) };
}

const port: Impl = (self, node) => original.call(self, node);

const SEEDS = Array.from({ length: TREES }, (_, i) => i + 1);

/** A deep tree with y levels placed by phase 1, and a placer whose fields are set as `process` sets them. */
function deepCase(spec: TreeSpec): { graph: ElkNode; root: ElkNode; self: Internals } {
  const graph = buildBentGraph(spec, 0, 1);
  const root = graph.getChildren().get(0);
  graph.setProperty(InternalProperties.ROOT_NODE, root);
  // the model order `VertiFlexLayoutProvider.layout` stores before the phases (VertiFlexLayoutProvider.java:84-88)
  let count = 0;
  for (const node of graph.getChildren()) {
    node.setProperty(InternalProperties.NODE_MODEL_ORDER, count);
    count += 1;
  }
  new NodeYPlacer().process(graph, new BasicProgressMonitor());
  const self = new RelativeXPlacer() as unknown as Internals;
  self.spacingNodeNode = graph.getProperty(CoreOptions.SPACING_NODE_NODE);
  self.considerNodeModelOrder = false;
  return { graph, root, self };
}

type DeepShape = 'path' | 'caterpillar';

const DEEP_SPECS: Record<DeepShape, () => TreeSpec> = {
  path: () => pathSpec(DEEP_DEPTH, 20),
  caterpillar: () => caterpillarSpec(DEEP_DEPTH),
};

/** The properties the placement writes per node, compared at raw bits in the deep case. */
const SCALARS = [
  InternalProperties.EDGE_BEND_HEIGHT,
  InternalProperties.MIN_X,
  InternalProperties.MAX_X,
  InternalProperties.MAX_Y,
  InternalProperties.OUTLINE_MAX_DEPTH,
] as const;

/** An outline chain as raw bits, `[relativeX, absoluteY]` per element. */
function outlineBits(head: OutlineNode | null): string[][] {
  const out: string[][] = [];
  for (let node = head; node !== null; node = node.getNext()) {
    out.push([canonicalHex(node.getRelativeX()), canonicalHex(node.getAbsoluteY())]);
  }
  return out;
}

/**
 * The deep case's result, linear in the depth (every node's outlines would be quadratic): per node its x and the written
 * properties at raw bits and its property keys in map order, and the root's outlines.
 */
function deepSummary(graph: ElkNode, root: ElkNode): unknown {
  const nodes = [...graph.getChildren()].map((node) => [
    node.getIdentifier(),
    canonicalHex(node.getX()),
    ...SCALARS.map((p) => (node.hasProperty(p) ? canonicalHex(node.getProperty(p)) : null)),
  ]);
  const left = outlineBits(root.getProperty(InternalProperties.LEFT_OUTLINE));
  const right = outlineBits(root.getProperty(InternalProperties.RIGHT_OUTLINE));
  return { nodes, keys: propertyKeys(graph), left, right };
}

/**
 * The deep case run by the port or the twin (`raised-stack.ts` calls it on a raised stack, where the twin completes).
 * Exported for that worker only.
 */
export function deepRun(shape: DeepShape, impl: 'port' | 'twin'): unknown {
  const { graph, root, self } = deepCase(DEEP_SPECS[shape]());
  if (impl === 'port') {
    self.recursiveBentlinePlacement(root);
  } else {
    twinRecursiveBentlinePlacement(self, root);
  }
  return deepSummary(graph, root);
}

/** Nodes a, b, c with edges a→b, b→c, c→b: a cycle reachable from the root a, so the Java recursion never ends. */
function cycleCase(): { root: ElkNode; self: Internals } {
  const root = cycleRoot();
  const self = new RelativeXPlacer() as unknown as Internals;
  self.spacingNodeNode = 20;
  self.considerNodeModelOrder = false;
  return { root, self };
}

describe('RelativeXPlacer.recursiveBentlinePlacement explicit stack (AC6, #166)', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it.each(SEEDS)('seed %i: every effect equals the recursive twin', (seed) => {
    const expected = run(specOf(seed), seed % 4, seed, twinRecursiveBentlinePlacement);
    expect(run(specOf(seed), seed % 4, seed, port)).toEqual(expected);
  });

  it(`at least ${String(MIN_LAID_OUT)} of the trees reach the method and lay out`, () => {
    const outcomes = SEEDS.map((seed) => run(specOf(seed), seed % 4, seed, port));
    expect(outcomes.filter((o) => o.error === null && o.exits.length === 1).length).toBeGreaterThanOrEqual(
      MIN_LAID_OUT,
    );
  });

  it.each(['path', 'caterpillar'] as const)(
    `a ${String(DEEP_DEPTH)}-deep %s equals the twin run on a raised stack`,
    async (shape) => {
      const twin = await runOnRaisedStack<unknown>(import.meta.url, 'deepRun', [shape, 'twin']);
      expect(deepRun(shape, 'port')).toEqual(twin);
    },
    TIMEOUT,
  );

  it.each([
    ['path', pathSpec(DEEP_DEPTH, 20)],
    ['caterpillar', caterpillarSpec(DEEP_DEPTH)],
  ] as const)(
    `a ${String(DEEP_DEPTH)}-deep %s completes like the twin`,
    (_name, spec) => {
      // under --jitless the recursive twin may overflow the interpreter's stack; the port must not
      const portCase = deepCase(spec);
      portCase.self.recursiveBentlinePlacement(portCase.root);
      expect(portCase.root.hasProperty(InternalProperties.MAX_Y)).toBe(true);
      const twinCase = deepCase(spec);
      let twinDone = false;
      try {
        twinRecursiveBentlinePlacement(twinCase.self, twinCase.root);
        twinDone = true;
      } catch (e) {
        expect(e).toBeInstanceOf(RangeError);
      }
      if (twinDone) {
        expect(dumpVertiFlex(twinCase.graph)).toEqual(dumpVertiFlex(portCase.graph));
        expect(propertyKeys(twinCase.graph)).toEqual(propertyKeys(portCase.graph));
      }
    },
    TIMEOUT,
  );

  it(
    'outgoing edges a→b, b→c, c→b from the root a: a recursion without end throws RangeError like the twin',
    { timeout: 60_000 },
    () => {
      // the Java recursion never ends and throws StackOverflowError; the explicit stack is depth-checked (checkStackDepth)
      const portCase = cycleCase();
      const portError = thrown(() => portCase.self.recursiveBentlinePlacement(portCase.root));
      const twinCase = cycleCase();
      const twinError = thrown(() => twinRecursiveBentlinePlacement(twinCase.self, twinCase.root));
      expectDepthCheck(portError, 'at RelativeXPlacer.');
      expect(twinError).toBeInstanceOf(RangeError);
      expect(twinError.message).toBe(STACK_OVERFLOW_MESSAGE);
    },
  );
});
