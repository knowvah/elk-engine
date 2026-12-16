// SPDX-License-Identifier: EPL-2.0
// Proof of the depth limit of the explicit-stack `stronglyConnected` of `Tarjan` (mission stack-depth-ruling, #167,
// D1/D4). Java's `stronglyConnected` (`Tarjan.java:56`) calls itself at `:76` for every edge to an unvisited node, one
// activation per node of a path; the loop holds one frame per activation, so the frame count is the Java's depth.
import { describe, expect, it } from 'vitest';
import { buildTarjanGraph, chainSpec } from '../../../../test/helpers/tarjan-graphs.js';
import { expectDepthCheck, thrownBy } from '../../../../test/helpers/depth-check.js';
import { MAX_STACK_DEPTH } from '../../../java/lang/StackDepth.js';
import { InternalProperties } from '../options/InternalProperties.js';
import type { LNode } from './LNode.js';
import { Tarjan } from './Tarjan.js';

describe('Tarjan.stronglyConnected depth limit', () => {
  it("a path of MAX_STACK_DEPTH + 2 nodes throws the Java's StackOverflowError as a RangeError", () => {
    const built = buildTarjanGraph(chainSpec(MAX_STACK_DEPTH + 2, false));
    const tarjan = new Tarjan([], [], new Map<LNode, number>());
    expectDepthCheck(
      thrownBy(() => {
        tarjan.tarjan(built.graph);
      }),
      'Tarjan.stronglyConnected',
    );
  });

  it('a path of exactly MAX_STACK_DEPTH nodes still completes', () => {
    const built = buildTarjanGraph(chainSpec(MAX_STACK_DEPTH, false));
    new Tarjan([], [], new Map<LNode, number>()).tarjan(built.graph);
    expect(built.nodes[MAX_STACK_DEPTH - 1]!.getProperty(InternalProperties.TARJAN_ID)).toBe(MAX_STACK_DEPTH - 1);
  });
});

// The Java recursion is bounded on a finite graph: a node gets its Tarjan id on entry, and an edge recurses only to a
// target whose id is still -1, so no node is entered twice and the depth is at most the node count. On a path it is the
// node count, which the first case reaches.
