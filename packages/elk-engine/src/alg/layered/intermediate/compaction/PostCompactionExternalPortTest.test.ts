// SPDX-License-Identifier: EPL-2.0
/*
 * Port of PostCompactionExternalPortTest: post-compaction of a graph whose compaction graph holds only external port
 * dummies. A hierarchical node with one port connected inside and one port without an edge gives the unconnected port's
 * dummy a component of its own. The minimum spacing over that component must not be infinite, or the enlarged and
 * restored hitboxes become NaN and the NaN spreads to the coordinates.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/intermediate/compaction/PostCompactionExternalPortTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../../core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../../../core/options/CoreOptions.js';
import { EdgeRouting } from '../../../../core/options/EdgeRouting.js';
import { NullElkProgressMonitor } from '../../../../core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../../graph/util/ElkGraphUtil.js';
import { GraphCompactionStrategy } from '../../options/GraphCompactionStrategy.js';
import { LayeredOptions } from '../../options/LayeredOptions.js';

function newGraph(): ElkNode {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
  return graph;
}

/** Adds `N78` of `testOrthogonal` to the graph. */
function compound(graph: ElkNode, edgeRouting: EdgeRouting | null): ElkNode {
  const n78 = ElkGraphUtil.createNode(graph);
  n78.setProperty(LayeredOptions.COMPACTION_POST_COMPACTION_STRATEGY, GraphCompactionStrategy.LEFT);
  if (edgeRouting !== null) {
    n78.setProperty(CoreOptions.EDGE_ROUTING, edgeRouting);
  }
  const p170 = ElkGraphUtil.createPort(n78);
  ElkGraphUtil.createPort(n78); // P173, without an edge
  const n79 = ElkGraphUtil.createNode(n78);
  ElkGraphUtil.createSimpleEdge(ElkGraphUtil.createPort(n79), p170);
  return n78;
}

function check(nan: string[], what: string, value: number): void {
  if (Number.isNaN(value)) {
    nan.push(what);
  }
}

function collectNaN(node: ElkNode, name: string, nan: string[]): void {
  check(nan, `${name}.x`, node.getX());
  check(nan, `${name}.y`, node.getY());
  check(nan, `${name}.width`, node.getWidth());
  check(nan, `${name}.height`, node.getHeight());
  [...node.getPorts()].forEach((port, i) => {
    check(nan, `${name}.port${i}.x`, port.getX());
    check(nan, `${name}.port${i}.y`, port.getY());
  });
  [...node.getContainedEdges()].forEach((edge, i) => {
    for (const section of edge.getSections()) {
      const edgeName = `${name}.edge${i}`;
      check(nan, `${edgeName}.start`, section.getStartX() + section.getStartY());
      check(nan, `${edgeName}.end`, section.getEndX() + section.getEndY());
      for (const bend of section.getBendPoints()) {
        check(nan, `${edgeName}.bend`, bend.getX() + bend.getY());
      }
    }
  });
  [...node.getChildren()].forEach((child, i) => {
    collectNaN(child, `${name}.child${i}`, nan);
  });
}

/** Asserts that no coordinate or size in the graph is NaN, listing the ones that are. */
function assertNoNaN(graph: ElkNode): void {
  const nan: string[] = [];
  collectNaN(graph, 'root', nan);
  expect(nan, 'NaN coordinates').toEqual([]);
}

describe('PostCompactionExternalPortTest', () => {
  beforeAll(() => {
    registerLayered();
  });

  /**
   *     node N78 {
   *         elk.layered.compaction.postCompaction.strategy: LEFT
   *         port P170
   *         port P173
   *         node N79 {
   *             port P178
   *         }
   *         edge N79.P178 -> P170
   *     }
   */
  it('testOrthogonal', () => {
    const graph = newGraph();
    compound(graph, null);

    new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

    assertNoNaN(graph);
  });

  /**
   * The graph of `testOrthogonal` with `elk.edgeRouting: SPLINES` on `N78` and a size for `N79`:
   * `node N79 { layout [ size: 20, 20 ] port P178 }`. Without a size, `N79` and the external port dummy of `P170` get
   * the same hitbox in the spline compaction graph, which the scanline rejects for another reason.
   */
  it('testSplines', () => {
    const graph = newGraph();
    compound(graph, EdgeRouting.SPLINES).getChildren().get(0).setDimensions(20, 20);

    new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

    assertNoNaN(graph);
  });

  /**
   * The NaN reaches BK node placement in the parent graph, whose threshold strategy asserts non-negative space.
   *
   *     node N78 {
   *         elk.layered.compaction.postCompaction.strategy: LEFT
   *         port P169
   *         port P170
   *         port P171
   *         port P173
   *         node N79 {
   *             port P178
   *         }
   *         edge N79.P178 -> P170
   *     }
   *     node N169 {
   *         port P379
   *         port P380
   *         port P381
   *     }
   *     node N174 {
   *         port P402
   *         port P404
   *         port P405
   *         port P406
   *         node N176 {
   *             port P412
   *         }
   *         edge P402 -> N176.P412
   *     }
   *     edge N78.P170 -> N169.P379
   *     edge N78.P171 -> N169.P381
   *     edge N78.P173 -> N174.P404
   *     edge N169.P380 -> N174.P406
   *     edge N174.P405 -> N78.P169
   */
  it('testBkThresholdAssertion', () => {
    const graph = newGraph();

    const n78 = ElkGraphUtil.createNode(graph);
    n78.setProperty(LayeredOptions.COMPACTION_POST_COMPACTION_STRATEGY, GraphCompactionStrategy.LEFT);
    const p169 = ElkGraphUtil.createPort(n78);
    const p170 = ElkGraphUtil.createPort(n78);
    const p171 = ElkGraphUtil.createPort(n78);
    const p173 = ElkGraphUtil.createPort(n78);
    const n79 = ElkGraphUtil.createNode(n78);
    ElkGraphUtil.createSimpleEdge(ElkGraphUtil.createPort(n79), p170);

    const n169 = ElkGraphUtil.createNode(graph);
    const p379 = ElkGraphUtil.createPort(n169);
    const p380 = ElkGraphUtil.createPort(n169);
    const p381 = ElkGraphUtil.createPort(n169);

    const n174 = ElkGraphUtil.createNode(graph);
    const p402 = ElkGraphUtil.createPort(n174);
    const p404 = ElkGraphUtil.createPort(n174);
    const p405 = ElkGraphUtil.createPort(n174);
    const p406 = ElkGraphUtil.createPort(n174);
    const n176 = ElkGraphUtil.createNode(n174);
    ElkGraphUtil.createSimpleEdge(p402, ElkGraphUtil.createPort(n176));

    ElkGraphUtil.createSimpleEdge(p170, p379);
    ElkGraphUtil.createSimpleEdge(p171, p381);
    ElkGraphUtil.createSimpleEdge(p173, p404);
    ElkGraphUtil.createSimpleEdge(p380, p406);
    ElkGraphUtil.createSimpleEdge(p405, p169);

    new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

    assertNoNaN(graph);
  });
});
