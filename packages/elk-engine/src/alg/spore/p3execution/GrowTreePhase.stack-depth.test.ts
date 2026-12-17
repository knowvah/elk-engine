// SPDX-License-Identifier: EPL-2.0
// Mission stack-depth-ruling (#167, D1, D4): `growAt` stands in for Java's recursive `GrowTreePhase.growAt`
// (GrowTreePhase.java:68, the self-call of :86), so it checks the depth after every frame push, as the JVM throws a
// StackOverflowError.
import { describe, expect, it, vi } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import type { Tree } from '../../common/Tree.js';
import type { Node } from '../../common/spore/Node.js';
import { SVGImage } from '../../common/utils/SVGImage.js';
import { type BuiltTree, buildTree, pathSpec } from '../../../../test/helpers/spore-tree-fixtures.js';
import { GrowTreePhase } from './GrowTreePhase.js';

/** The private members of `GrowTreePhase` the case drives (test-only access). */
interface Internals {
  svg: SVGImage;
  root: Tree<Node>;
  overlapsExisted: boolean;
  growAt(r: Tree<Node>): void;
  debugOut(c?: Tree<Node> | null): void;
}

const SPACING = 20;

/**
 * Runs `growAt` on a path of `length` nodes; the whole-tree debug drawing of every step is stubbed (only the traversal
 * runs). Returns the path and the parents `debugOut` received, in call order.
 */
function growPath(length: number): { built: BuiltTree; grown: (Tree<Node> | null | undefined)[] } {
  const built = buildTree(pathSpec(length, SPACING));
  // Justification: `svg`, `root` and `growAt` are private; the cast is the only access to them.
  const internals = new GrowTreePhase() as unknown as Internals;
  internals.svg = new SVGImage(null);
  internals.root = built.root;
  internals.overlapsExisted = false;
  const debug = vi.spyOn(internals, 'debugOut').mockImplementation(() => {});
  try {
    internals.growAt(built.root);
    return { built, grown: debug.mock.calls.map(([parent]) => parent) };
  } finally {
    debug.mockRestore();
  }
}

describe('GrowTreePhase.growAt: the depth limit of the explicit stack', () => {
  it(`a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError`, () => {
    expectDepthCheck(
      thrownBy(() => growPath(MAX_STACK_DEPTH + 2)),
      'GrowTreePhase.growAt',
    );
  });

  it('a path of MAX_STACK_DEPTH nodes opens MAX_STACK_DEPTH activations and completes', () => {
    expect(() => growPath(MAX_STACK_DEPTH)).not.toThrow();
  });

  it('a path of MAX_STACK_DEPTH nodes is walked to its leaf: every parent grows its child once, the root first', () => {
    // Java `growAt` updates a child and calls `debugOut(r)` before it recurses into the child (`:86`), so the parents
    // come in path order, from the root to the leaf's parent: one call per edge of the path
    const { built, grown } = growPath(MAX_STACK_DEPTH);
    expect(grown).toHaveLength(MAX_STACK_DEPTH - 1);
    expect(grown[0]).toBe(built.root);
    expect(grown[MAX_STACK_DEPTH - 2]).toBe(built.trees[MAX_STACK_DEPTH - 2]);
  });

  // No endless case: `Tree.children` is acyclic (`addNode` builds the spore trees from `NaiveMinST`'s output), so each
  // node opens at most one activation and the Java recursion is bounded by the node count. The port still checks the
  // depth (StackDepth.checkStackDepth, D1).
});
