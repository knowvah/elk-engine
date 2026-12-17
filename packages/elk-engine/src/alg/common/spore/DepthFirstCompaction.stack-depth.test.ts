// SPDX-License-Identifier: EPL-2.0
// Mission stack-depth-ruling (#167, D1, D4): `compactTree` stands in for Java's recursive `DepthFirstCompaction.compactTree`
// (DepthFirstCompaction.java:68, the self-call of :70 through `tree.children.forEach`), so it checks the depth after
// every frame push, as the JVM throws a StackOverflowError.
import { describe, expect, it, vi } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import type { Tree } from '../Tree.js';
import { SVGImage } from '../utils/SVGImage.js';
import { type BuiltTree, buildTree, pathSpec } from '../../../../test/helpers/spore-tree-fixtures.js';
import { DepthFirstCompaction } from './DepthFirstCompaction.js';
import type { Node } from './Node.js';

/** The private statics of `DepthFirstCompaction` the case drives (test-only access to a hidden-constructor class). */
interface Internals {
  root: Tree<Node>;
  orthogonalCompaction: boolean;
  svg: SVGImage;
  compactTree(tree: Tree<Node>): void;
  getMinUnderlap(tree: Tree<Node>, child: Tree<Node>, current: number, v: unknown): number;
  translateSubtree(tree: Tree<Node>, v: unknown): void;
  debugOut(tree: Tree<Node>, mark: Tree<Node> | null): void;
}

// Justification: the class has a private constructor and private statics; the cast is the only access to them.
const internals = DepthFirstCompaction as unknown as Internals;

const SPACING = 20;

/**
 * Runs `compactTree` on a path of `length` nodes; the cubic work and the other walks are stubbed (only the traversal
 * runs). Returns the path and the child subtrees `translateSubtree` received, in call order.
 */
function compactPath(length: number): { built: BuiltTree; translated: Tree<Node>[] } {
  const built = buildTree(pathSpec(length, SPACING));
  internals.svg = new SVGImage(null);
  internals.orthogonalCompaction = false;
  internals.root = built.root;
  const underlap = vi.spyOn(internals, 'getMinUnderlap').mockReturnValue(0);
  const translate = vi.spyOn(internals, 'translateSubtree').mockImplementation(() => {});
  const debug = vi.spyOn(internals, 'debugOut').mockImplementation(() => {});
  try {
    internals.compactTree(built.root);
    return { built, translated: translate.mock.calls.map(([child]) => child) };
  } finally {
    underlap.mockRestore();
    translate.mockRestore();
    debug.mockRestore();
  }
}

describe('DepthFirstCompaction.compactTree: the depth limit of the explicit stack', () => {
  it(`a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError`, () => {
    expectDepthCheck(
      thrownBy(() => compactPath(MAX_STACK_DEPTH + 2)),
      'compactTree',
    );
  });

  it('a path of MAX_STACK_DEPTH nodes opens MAX_STACK_DEPTH activations and completes', () => {
    expect(() => compactPath(MAX_STACK_DEPTH)).not.toThrow();
  });

  it('a path of MAX_STACK_DEPTH nodes is walked to its leaf: every child is translated once, the deepest first', () => {
    // Java `compactTree` compacts the children (`:70`) before its own loop over them, so the deepest activation's child,
    // the leaf, is translated first and the root's child last: one call per edge of the path
    const { built, translated } = compactPath(MAX_STACK_DEPTH);
    expect(translated).toHaveLength(MAX_STACK_DEPTH - 1);
    expect(translated[0]).toBe(built.trees[MAX_STACK_DEPTH - 1]);
    expect(translated[MAX_STACK_DEPTH - 2]).toBe(built.trees[1]);
  });

  // No endless case: `Tree.children` is acyclic (`addNode` builds the spore trees from `NaiveMinST`'s output), so each
  // node opens at most one activation and the Java recursion is bounded by the node count. The port still checks the
  // depth (StackDepth.checkStackDepth, D1).
});
