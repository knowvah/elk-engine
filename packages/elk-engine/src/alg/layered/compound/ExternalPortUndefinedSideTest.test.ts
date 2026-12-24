// SPDX-License-Identifier: EPL-2.0
/*
 * Port of ExternalPortUndefinedSideTest: under `INCLUDE_CHILDREN`, a port without a side on a node whose port
 * constraints fix the sides, connected to the node's children, must get a side. The node has no size and no size
 * constraints, so neither the importer nor the port's position gives the port a side before the compound graph
 * preprocessor creates its external port dummy.
 *
 *     algorithm: layered
 *     hierarchyHandling: INCLUDE_CHILDREN
 *     node n {
 *         portConstraints: FIXED_SIDE
 *         port p
 *         node inner
 *         edge n.p -> inner
 *     }
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/compound/ExternalPortUndefinedSideTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { assertEqualsWithin } from '../../../../test/helpers/junit-delta.js';
import { registerLayered } from '../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { HierarchyHandling } from '../../../core/options/HierarchyHandling.js';
import { PortConstraints } from '../../../core/options/PortConstraints.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { LayeredOptions } from '../options/LayeredOptions.js';

/** Lays out the graph, with the edge from `inner` to the port if `reversed`, and returns `n`. */
function layout(reversed: boolean): ElkNode {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
  graph.setProperty(CoreOptions.HIERARCHY_HANDLING, HierarchyHandling.INCLUDE_CHILDREN);
  const n = ElkGraphUtil.createNode(graph);
  n.setProperty(CoreOptions.PORT_CONSTRAINTS, PortConstraints.FIXED_SIDE);
  const p = ElkGraphUtil.createPort(n);
  const inner = ElkGraphUtil.createNode(n);
  if (reversed) {
    ElkGraphUtil.createSimpleEdge(inner, p);
  } else {
    ElkGraphUtil.createSimpleEdge(p, inner);
  }

  new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

  return n;
}

describe('ExternalPortUndefinedSideTest', () => {
  beforeAll(() => {
    registerLayered();
  });

  /** An edge from the port into the children puts the port on the west side. */
  it('testEdgeIntoChildren', () => {
    const n = layout(false);
    const p = n.getPorts().get(0);

    expect(p.getProperty(CoreOptions.PORT_SIDE)).toBe(PortSide.WEST);
    assertEqualsWithin('', 0, p.getX(), 0);
  });

  /** The same graph with `edge inner -> n.p` puts the port on the east side. */
  it('testEdgeOutOfChildren', () => {
    const n = layout(true);
    const p = n.getPorts().get(0);

    expect(p.getProperty(CoreOptions.PORT_SIDE)).toBe(PortSide.EAST);
    assertEqualsWithin('', n.getWidth(), p.getX(), 0);
  });
});
