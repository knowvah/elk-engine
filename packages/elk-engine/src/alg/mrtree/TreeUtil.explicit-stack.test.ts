// SPDX-License-Identifier: EPL-2.0
// Proof of the tail-call loop of `TreeUtil.getLeftMost` (mission tree-option-recursions, #166, D3/D4) against a verbatim
// transcription of the recursive Java (`TreeUtil.java:404-447`, tail calls `:423` and `:443`): the returned node for
// every (level, depth) pair of seeded trees, with depths -1, 0, 1, 2 and beyond the tree; plus depths no recursion
// survives, on a path and on the lean shape NodePlacer.apportion reaches, and the depth limit.
import { describe, expect, it } from 'vitest';
import { expectDepthCheck } from '../../../test/helpers/depth-check.js';
import { graphOf } from '../../../test/helpers/mrtree-processor-replay.js';
import { specOf } from '../../../test/helpers/mrtree-tree-fixtures.js';
import { seededRandom } from '../../../test/helpers/spore-tree-fixtures.js';
import * as Iterables from '../../guava/Iterables.js';
import { MAX_STACK_DEPTH } from '../../java/lang/StackDepth.js';
import { LinkedList } from '../../java/util/LinkedList.js';
import type { TNode } from './graph/TNode.js';
import { TreeUtil } from './TreeUtil.js';

const TREES = 60;
const DEEP_DEPTH = 15_000;
const TIMEOUT = 60_000;
/** Depths below -1 and past the tree's height, beside -1, 0, 1, 2, ... */
const EXTRA_DEPTHS = [-7, -2];
const PAST_HEIGHT = 3;

/** Verbatim transcription of the recursive Java `getLeftMost` (TreeUtil.java:404). */
function twinGetLeftMost(currentlevel: Iterable<TNode>, depth = -1): TNode | null {
  if (0 < Iterables.size(currentlevel)) {
    let d = depth;
    if (1 < d) {
      d--;
      let nextLevel: Iterable<TNode> = [];
      for (const cN of currentlevel) {
        nextLevel = Iterables.concat(nextLevel, cN.getChildren());
      }
      return twinGetLeftMost(nextLevel, d);
    }
    if (d < 0) {
      let nextLevel: Iterable<TNode> = [];
      for (const cN of currentlevel) {
        nextLevel = Iterables.concat(nextLevel, cN.getChildren());
      }
      if (0 < Iterables.size(nextLevel)) {
        return twinGetLeftMost(nextLevel, d);
      }
    }
  }
  return Iterables.getFirst(currentlevel, null);
}

/** A seeded tree with its edges inserted in a shuffled order, so each node's children come in varied orders. */
function buildTree(seed: number): TNode[] {
  const spec = specOf(seed);
  const rnd = seededRandom(seed);
  const edges = spec.parents.map((parent, i) => [parent, i + 1] as const);
  for (let i = edges.length - 1; i > 0; i--) {
    const j = Math.floor(rnd() * (i + 1));
    [edges[i], edges[j]] = [edges[j]!, edges[i]!];
  }
  return graphOf(spec.rects.length, edges).nodes;
}

/**
 * The levels the proof starts from: the empty level, each node alone, each node's children (as NodePlacer.apportion and
 * OrderBalance pass them) and every whole level of the tree from the root (node 0), as lists.
 */
function levelsOf(nodes: TNode[]): Iterable<TNode>[] {
  const levels: Iterable<TNode>[] = [new LinkedList<TNode>()];
  for (const node of nodes) {
    levels.push(new LinkedList<TNode>([node]), node.getChildren());
  }
  let level = [nodes[0]!];
  while (level.length > 0) {
    levels.push(new LinkedList<TNode>(level));
    level = level.flatMap((node) => [...node.getChildren()]);
  }
  return levels;
}

/** The returned node of every (level, depth) pair, by id; the depths run from below -1 to past the tree's height. */
function leftMosts(nodes: TNode[], getLeftMost: (level: Iterable<TNode>, depth: number) => TNode | null): unknown {
  const depths = [...EXTRA_DEPTHS, ...Array.from({ length: nodes.length + PAST_HEIGHT + 1 }, (_, i) => i - 1)];
  return levelsOf(nodes).map((level) => depths.map((depth) => getLeftMost(level, depth)?.id ?? null));
}

/** Runs `call`; returns its node's id or the error. */
function attempt(call: () => TNode | null): { id: number | null } | { error: Error } {
  try {
    return { id: call()?.id ?? null };
  } catch (e) {
    return { error: e as Error };
  }
}

const SEEDS = Array.from({ length: TREES }, (_, i) => i + 1);

/** A path of `n` nodes, node `i` the parent of node `i + 1`. */
const pathOf = (n: number): TNode[] =>
  graphOf(
    n,
    Array.from({ length: n - 1 }, (_, i) => [i, i + 1] as const),
  ).nodes;

/**
 * The subtree under `b` of D1's lean shape of depth `depth`, as NodePlacer.apportion meets it: node 0 is `b`, its children
 * in this order `c1` (node 1) and `d1`; `c1 … c(depth - 3)` and `d1 … d(depth - 2)` are paths, so `d` is one level deeper.
 */
function leanSubtree(depth: number): TNode[] {
  const cs = depth - 3;
  const ds = depth - 2;
  const edges: [number, number][] = [
    [0, 1],
    [0, cs + 1],
  ];
  for (let i = 1; i < cs; i++) {
    edges.push([i, i + 1]);
  }
  for (let j = 1; j < ds; j++) {
    edges.push([cs + j, cs + j + 1]);
  }
  return graphOf(1 + cs + ds, edges).nodes;
}

describe('TreeUtil.getLeftMost tail-call loop (AC6, #166)', () => {
  it.each(SEEDS)('seed %i: every (level, depth) pair returns the node of the recursive twin', (seed) => {
    const nodes = buildTree(seed);
    expect(leftMosts(nodes, (level, depth) => TreeUtil.getLeftMost(level, depth))).toEqual(
      leftMosts(nodes, twinGetLeftMost),
    );
  });

  it('the omitted depth is -1, the leftmost node of the deepest level', () => {
    for (const seed of SEEDS) {
      const nodes = buildTree(seed);
      expect(TreeUtil.getLeftMost([nodes[0]!])).toBe(twinGetLeftMost([nodes[0]!], -1));
    }
  });

  it(
    `a ${String(DEEP_DEPTH)}-node path: the deepest node and the node at a given depth, like the twin`,
    () => {
      const nodes = pathOf(DEEP_DEPTH);
      // TreeUtil.java:435-443: the level below the leaf is empty, so the walk returns the leaf
      expect(attempt(() => TreeUtil.getLeftMost([nodes[0]!]))).toEqual({ id: DEEP_DEPTH - 1 });
      // TreeUtil.java:413-423: depth d stops d - 1 levels down
      expect(attempt(() => TreeUtil.getLeftMost([nodes[0]!], DEEP_DEPTH / 2))).toEqual({ id: DEEP_DEPTH / 2 - 1 });
      // past the leaf the level is empty: getFirst's default, null
      expect(attempt(() => TreeUtil.getLeftMost([nodes[0]!], DEEP_DEPTH + 2))).toEqual({ id: null });
      for (const depth of [-1, DEEP_DEPTH / 2, DEEP_DEPTH + 2]) {
        const twin = attempt(() => twinGetLeftMost([nodes[0]!], depth));
        if ('error' in twin) {
          // the recursive twin may overflow the stack; the port must not
          expect(twin.error).toBeInstanceOf(RangeError);
        } else {
          expect(twin).toEqual(attempt(() => TreeUtil.getLeftMost([nodes[0]!], depth)));
        }
      }
    },
    TIMEOUT,
  );

  it(
    `the lean shape at ${String(DEEP_DEPTH)}: b's children reach d(D - 2), one level past the c path, like the twin`,
    () => {
      const nodes = leanSubtree(DEEP_DEPTH);
      const dLast = nodes.length - 1;
      const cLast = DEEP_DEPTH - 3;
      // NodePlacer.apportion calls getLeftMost(b.getChildren(), compareDepth); level k of the walk holds c(k+1), d(k+1)
      expect(attempt(() => TreeUtil.getLeftMost(nodes[0]!.getChildren(), DEEP_DEPTH - 3))).toEqual({ id: cLast });
      expect(attempt(() => TreeUtil.getLeftMost(nodes[0]!.getChildren(), DEEP_DEPTH - 2))).toEqual({ id: dLast });
      expect(attempt(() => TreeUtil.getLeftMost(nodes[0]!.getChildren()))).toEqual({ id: dLast });
      const twin = attempt(() => twinGetLeftMost(nodes[0]!.getChildren(), DEEP_DEPTH - 2));
      if ('error' in twin) {
        // the recursive twin may overflow the stack; the port must not
        expect(twin.error).toBeInstanceOf(RangeError);
      } else {
        expect(twin).toEqual({ id: dLast });
      }
    },
    TIMEOUT,
  );

  it(
    // The levels of a tree end, so no input makes the walk endless (D4): the depth check is asserted on a path of
    // MAX_STACK_DEPTH + 2 levels, one Java activation per level.
    'a path of MAX_STACK_DEPTH + 2 levels: RangeError, as the Java StackOverflowError',
    () => {
      const nodes = pathOf(MAX_STACK_DEPTH + 2);
      for (const depth of [-1, MAX_STACK_DEPTH + 2]) {
        const port = attempt(() => TreeUtil.getLeftMost([nodes[0]!], depth)) as { error: Error };
        expectDepthCheck(port.error, 'TreeUtil');
      }
    },
    TIMEOUT,
  );
});
