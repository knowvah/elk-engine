// SPDX-License-Identifier: EPL-2.0
// Proof of the explicit-stack `getNumberOfLeaves` (mission tree-option-recursions, #166, D4) against a verbatim transcription of
// the recursive Java (`RadialUtil.java:128-139`) on seeded trees, plus a depth no recursion survives and a successor cycle.
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../test/helpers/depth-check.js';
import { randomSpec, seededRandom, SHAPES } from '../../../test/helpers/spore-tree-fixtures.js';
import { buildCaterpillar, buildSpecTree, buildSuccessorCycle } from '../../../test/helpers/radial-tree-fixtures.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { STACK_OVERFLOW_MESSAGE } from '../../java/lang/StackDepth.js';
import { RadialUtil } from './RadialUtil.js';

const TREES = 60;
const MAX_NODES = 40;
/** Inner nodes (a count above 1) the seeded trees must hold, so the sums of several subtrees are compared. */
const MIN_INNER_NODES = 200;
const DEEP_SPINE = 15_000;
const TIMEOUT = { timeout: 120_000 };
const ENDLESS_TIMEOUT = { timeout: 60_000 };

/** Verbatim transcription of the recursive Java `getNumberOfLeaves` (`RadialUtil.java:128-139`). */
function twinGetNumberOfLeaves(node: ElkNode): number {
  let leafs = 0;
  const successors = RadialUtil.getSuccessors(node);
  if (successors.length === 0) {
    return 1;
  } else {
    for (const child of successors) {
      leafs += twinGetNumberOfLeaves(child);
    }
  }
  return leafs;
}

describe('RadialUtil.getNumberOfLeaves: explicit stack equals the verbatim recursion', () => {
  it(`${TREES} seeded trees of every shape: the leaf count of every node equals the twin`, TIMEOUT, () => {
    const rnd = seededRandom(20_261_214);
    const mismatches: string[] = [];
    let inner = 0;
    for (let i = 0; i < TREES; i++) {
      const spec = randomSpec(SHAPES[i % SHAPES.length]!, 1 + Math.floor(rnd() * MAX_NODES), rnd);
      buildSpecTree(spec).nodes.forEach((node, n) => {
        const expected = twinGetNumberOfLeaves(node);
        const actual = RadialUtil.getNumberOfLeaves(node);
        if (actual !== expected) {
          mismatches.push(`tree ${i} node ${n}: ${actual} vs ${expected}`);
        }
        inner += expected > 1 ? 1 : 0;
      });
    }
    expect(mismatches).toEqual([]);
    // the comparison has power: many nodes sum the counts of several subtrees
    expect(inner).toBeGreaterThan(MIN_INNER_NODES);
  });

  it(`a ${DEEP_SPINE}-node caterpillar spine completes without overflow, like the twin`, TIMEOUT, () => {
    const root = buildCaterpillar(DEEP_SPINE).spineNodes[0]!;
    // one leaf per spine node, and the last spine node's only successor is its leaf
    const port = RadialUtil.getNumberOfLeaves(root);
    expect(port).toBe(DEEP_SPINE);
    let twin: number | null = null;
    try {
      twin = twinGetNumberOfLeaves(root);
    } catch (e) {
      expect(e).toBeInstanceOf(RangeError);
    }
    if (twin !== null) {
      expect(twin).toBe(port);
    }
  });

  it('a successor cycle below the root (r→a, a→b, b→a) throws RangeError, like the twin', ENDLESS_TIMEOUT, () => {
    const { r } = buildSuccessorCycle();
    // the Java recursion never ends there and throws StackOverflowError; the port's stack is depth-checked
    expectDepthCheck(
      thrownBy(() => RadialUtil.getNumberOfLeaves(r)),
      'getNumberOfLeaves',
    );
    const twinError = thrownBy(() => twinGetNumberOfLeaves(r));
    expect(twinError).toBeInstanceOf(RangeError);
    expect((twinError as RangeError).message).toBe(STACK_OVERFLOW_MESSAGE);
  });
});
