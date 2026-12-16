// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { buildReversedPathGraph } from '../../../../test/helpers/path-graphs.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { LongestPathSourceLayerer } from './LongestPathSourceLayerer.js';

// A reversed path n(count - 1) -> ... -> n(0) (`buildReversedPathGraph`). The Java `visit` recurses over the incoming
// edges and the nodes are visited in model order, so the first node `n(0)` has the whole path behind it; a forward path
// would stay at depth 2.

describe('LongestPathSourceLayerer stack depth (issue #167)', () => {
  it("a reversed path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    // the first node starts `visit` (Java `LongestPathSourceLayerer.java:102`), and every edge recurses (`:115`)
    const built = buildReversedPathGraph(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => new LongestPathSourceLayerer().process(built.graph, new NullElkProgressMonitor())),
      'LongestPathSourceLayerer.visit',
    );
  });

  it('a reversed path of MAX_STACK_DEPTH nodes holds exactly MAX_STACK_DEPTH activations and completes', () => {
    const built = buildReversedPathGraph(MAX_STACK_DEPTH);
    new LongestPathSourceLayerer().process(built.graph, new NullElkProgressMonitor());
    expect(built.graph.getLayers()).toHaveLength(MAX_STACK_DEPTH);
  });
});

// The Java recursion ends on the height mark: `visit` returns at once for a node whose height is set, and it sets a
// node's height only after the recursion into its sources returned. On a cyclic graph the recursion would never end,
// but the layerer runs after the cycle breaker, so its input is acyclic and the depth is at most the longest path. Only
// a path of more than MAX_STACK_DEPTH nodes reaches the limit, as the JVM's StackOverflowError does on the oracle at
// 100,002 (decision D5, the reversed path P6r).
