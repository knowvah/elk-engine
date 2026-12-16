// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { buildPathGraph } from '../../../../test/helpers/path-graphs.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { DFSNodeOrderCycleBreaker } from './DFSNodeOrderCycleBreaker.js';

describe('DFSNodeOrderCycleBreaker stack depth (issue #167)', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    // the only source starts `dfs` (Java `DFSNodeOrderCycleBreaker.java:146`), and every edge recurses (`:205`)
    const built = buildPathGraph(MAX_STACK_DEPTH + 2);
    expectDepthCheck(
      thrownBy(() => new DFSNodeOrderCycleBreaker().process(built.graph, new NullElkProgressMonitor())),
      'DFSNodeOrderCycleBreaker.dfs',
    );
  });

  it('a path of MAX_STACK_DEPTH nodes holds exactly MAX_STACK_DEPTH activations and completes', () => {
    const built = buildPathGraph(MAX_STACK_DEPTH);
    new DFSNodeOrderCycleBreaker().process(built.graph, new NullElkProgressMonitor());
    expect(built.edges.filter((edge) => edge.getProperty(InternalProperties.REVERSED))).toHaveLength(0);
  });

  it('a cycle of MAX_STACK_DEPTH nodes is walked to its end: only the closing edge is reversed', () => {
    // no source, so `dfs` starts at n0 (`DFSNodeOrderCycleBreaker.java:146`) and recurses along the cycle (`:205`) to the last node, whose edge back
    // to n0 meets an active target (`:202`): the one back edge, found at the depth MAX_STACK_DEPTH
    const built = buildPathGraph(MAX_STACK_DEPTH, true);
    new DFSNodeOrderCycleBreaker().process(built.graph, new NullElkProgressMonitor());
    expect(built.edges.filter((edge) => edge.getProperty(InternalProperties.REVERSED))).toEqual([
      built.edges[MAX_STACK_DEPTH - 1],
    ]);
  });
});

// The Java recursion ends on the `visited` mark: `dfs` is entered for a node only when it is unvisited, so each node is
// entered at most once and the depth is at most the node count. Only a path of more than MAX_STACK_DEPTH nodes is deep
// enough to reach the limit, as the JVM's StackOverflowError does on the oracle at 100,002 (decision D5).
