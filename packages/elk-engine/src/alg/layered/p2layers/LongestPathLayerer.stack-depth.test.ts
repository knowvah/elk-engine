// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { buildPathGraph } from '../../../../test/helpers/path-graphs.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { LongestPathLayerer } from './LongestPathLayerer.js';

describe('LongestPathLayerer stack depth (issue #167)', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    // the first node starts `visit` (Java `LongestPathLayerer.java:99`), and every edge recurses (`:112`)
    const built = buildPathGraph(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => new LongestPathLayerer().process(built.graph, new NullElkProgressMonitor())),
      'LongestPathLayerer.visit',
    );
  });

  it('a path of MAX_STACK_DEPTH nodes holds exactly MAX_STACK_DEPTH activations and completes', () => {
    const built = buildPathGraph(MAX_STACK_DEPTH);
    new LongestPathLayerer().process(built.graph, new NullElkProgressMonitor());
    expect(built.graph.getLayers()).toHaveLength(MAX_STACK_DEPTH);
  });
});

// The Java recursion ends on the height mark: `visit` returns at once for a node whose height is set, and it sets a
// node's height only after the recursion into its targets returned. On a cyclic graph the recursion would never end,
// but the layerer runs after the cycle breaker, so its input is acyclic and the depth is at most the longest path. Only
// a path of more than MAX_STACK_DEPTH nodes reaches the limit, as the JVM's StackOverflowError does on the oracle at
// 100,002 (decision D5).
