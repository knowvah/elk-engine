// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { type BuiltPathGraph, buildPathGraph } from '../../../../test/helpers/path-graphs.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { InteractiveCycleBreaker } from './InteractiveCycleBreaker.js';

/** A path of `nodeCount` nodes with equal horizontal positions: no edge points the wrong way, so `findCycles` does it all. */
function equalPositionPath(nodeCount: number, closed = false): BuiltPathGraph {
  const built = buildPathGraph(nodeCount, closed);
  for (const node of built.nodes) {
    node.getPosition().x = 0;
  }
  return built;
}

describe('InteractiveCycleBreaker stack depth (issue #167)', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    // the first node starts `findCycles` (Java `InteractiveCycleBreaker.java:107`), and every edge recurses (`:119`)
    const built = equalPositionPath(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => new InteractiveCycleBreaker().process(built.graph, new NullElkProgressMonitor())),
      'InteractiveCycleBreaker.findCycles',
    );
  });

  it('a path of MAX_STACK_DEPTH nodes holds exactly MAX_STACK_DEPTH activations and completes', () => {
    const built = equalPositionPath(MAX_STACK_DEPTH);
    new InteractiveCycleBreaker().process(built.graph, new NullElkProgressMonitor());
    expect(built.edges.filter((edge) => edge.getProperty(InternalProperties.REVERSED))).toHaveLength(0);
  });

  it('a cycle of MAX_STACK_DEPTH nodes is walked to its end: only the closing edge is reversed', () => {
    // equal positions reverse nothing in the first pass (`InteractiveCycleBreaker.java:71`); `findCycles` starts at n0
    // (`:107`) and recurses along the cycle (`:119`) to the last node, whose edge back to n0 meets a node of the current
    // path (`:114`): the one cycle edge, found at the depth MAX_STACK_DEPTH
    const built = equalPositionPath(MAX_STACK_DEPTH, true);
    new InteractiveCycleBreaker().process(built.graph, new NullElkProgressMonitor());
    expect(built.edges.filter((edge) => edge.getProperty(InternalProperties.REVERSED))).toEqual([
      built.edges[MAX_STACK_DEPTH - 1],
    ]);
  });
});

// The Java recursion ends on the node ids: a node of the current path has id -1, a finished node id 0, and `findCycles`
// recurses only into a node with a positive id, so each node is entered at most once and the depth is at most the node
// count. Only a path of more than MAX_STACK_DEPTH nodes reaches the limit, as the JVM's StackOverflowError does on the
// oracle at 100,002 (decision D5).
