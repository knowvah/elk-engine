// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { buildPathGraph } from '../../../../test/helpers/path-graphs.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import type { LNode } from '../graph/LNode.js';
import { CoffmanGrahamLayerer } from './CoffmanGrahamLayerer.js';

/** The private state and the method `dfs` the case reaches into, as the landed twin test of this layerer does. */
interface CoffmanGrahamInternals {
  dfs(start: LNode, v: LNode): void;
  nodeMark: boolean[];
  edgeMark: boolean[];
}

/**
 * Runs `dfs(n0, n1)` on a path of `nodeCount` nodes, which descends the whole path. `process` would do the same from
 * its first start node, but its `transitiveReduction` starts one `dfs` per node and is quadratic on a path, so the
 * deep call is made directly, as the landed 5,000-node case does.
 */
function dfsDownPath(nodeCount: number): boolean[] {
  const built = buildPathGraph(nodeCount);
  built.edges.forEach((edge, i) => (edge.id = i));
  const internals = new CoffmanGrahamLayerer() as unknown as CoffmanGrahamInternals;
  internals.nodeMark = new Array<boolean>(nodeCount).fill(false);
  internals.edgeMark = new Array<boolean>(built.edges.length).fill(false);
  internals.dfs(built.nodes[0]!, built.nodes[1]!);
  return internals.nodeMark;
}

describe('CoffmanGrahamLayerer stack depth (issue #167)', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    // `dfs(n0, n1)` (Java `CoffmanGrahamLayerer.java:279`) recurses into every target (`:291`): n1 .. n(MAX + 1)
    expectDepthCheck(
      thrownBy(() => dfsDownPath(MAX_STACK_DEPTH + 2)),
      'CoffmanGrahamLayerer.dfs',
    );
  });

  it('a path of MAX_STACK_DEPTH + 1 nodes holds exactly MAX_STACK_DEPTH activations and completes', () => {
    const nodeMark = dfsDownPath(MAX_STACK_DEPTH + 1);
    expect(nodeMark.slice(1).every(Boolean)).toBe(true);
    expect(nodeMark[0]).toBe(false);
  });
});

// The Java recursion ends on the `nodeMark` of the entry check, which is set only after the loop over the targets. On a
// cyclic graph the recursion would not end, but the layerer runs after the cycle breaker, so its input is acyclic and the
// depth is at most the longest path from a start node. Only a path of more than MAX_STACK_DEPTH nodes below the start
// node reaches the limit, as the JVM's StackOverflowError does on the oracle at 100,002 (decision D5, probe P7).
