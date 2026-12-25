// SPDX-License-Identifier: EPL-2.0
/*
 * Port of Issue1230Test: inside self loops must preserve fixed port order under compound layout (issue 1230). The JUnit
 * `Parameterized` runner is `describe.each`. The Java has no `@BeforeClass` registration (an earlier test class of the
 * surefire run registers the algorithms); here layered is registered explicitly.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/issues/Issue1230Test.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { HierarchyHandling } from '../../../core/options/HierarchyHandling.js';
import { PortConstraints } from '../../../core/options/PortConstraints.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import type { ElkPort } from '../../../graph/ElkPort.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { LayeredOptions } from '../options/LayeredOptions.js';

const CONFIGURATIONS: [HierarchyHandling, boolean][] = [
  [HierarchyHandling.INCLUDE_CHILDREN, true],
  [HierarchyHandling.INCLUDE_CHILDREN, false],
  [HierarchyHandling.SEPARATE_CHILDREN, true],
  [HierarchyHandling.SEPARATE_CHILDREN, false],
];

function createPort(node: ElkNode, side: PortSide, index: number): ElkPort {
  const port = ElkGraphUtil.createPort(node);
  port.setDimensions(4, 4);
  port.setProperty(LayeredOptions.PORT_SIDE, side);
  port.setProperty(LayeredOptions.PORT_INDEX, index);
  return port;
}

describe.each(CONFIGURATIONS)('Issue1230Test (%s, inside loop = %s)', (hierarchyHandling, insideLoop) => {
  beforeAll(() => {
    registerLayered();
  });

  it('testFixedPortOrder', () => {
    testFixedPortOrder(true);
  });

  it('testFixedPortOrderWithoutIndices', () => {
    testFixedPortOrder(false);
  });

  function testFixedPortOrder(explicitIndices: boolean): void {
    const graph = ElkGraphUtil.createGraph();
    graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
    graph.setProperty(LayeredOptions.HIERARCHY_HANDLING, hierarchyHandling);
    const closure = ElkGraphUtil.createNode(graph);
    closure.setDimensions(100, 100);
    closure.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
    closure.setProperty(LayeredOptions.PORT_CONSTRAINTS, PortConstraints.FIXED_ORDER);
    closure.setProperty(LayeredOptions.INSIDE_SELF_LOOPS_ACTIVATE, true);

    // Indices run clockwise: WEST ports therefore appear in reverse index order from top to bottom.
    const w3 = createPort(closure, PortSide.WEST, 0);
    const w2 = createPort(closure, PortSide.WEST, 1);
    const w1 = createPort(closure, PortSide.WEST, 2);
    const e1 = createPort(closure, PortSide.EAST, 3);
    const e2 = createPort(closure, PortSide.EAST, 4);
    const e3 = createPort(closure, PortSide.EAST, 5);
    if (!explicitIndices) {
      // Without indices, the initial positions define the order on each side.
      w1.setLocation(-4, 20);
      w2.setLocation(-4, 40);
      w3.setLocation(-4, 60);
      e1.setLocation(100, 20);
      e2.setLocation(100, 40);
      e3.setLocation(100, 60);
      for (const port of closure.getPorts()) {
        port.setProperty(LayeredOptions.PORT_INDEX, null);
      }
    }
    if (insideLoop) {
      const edge = ElkGraphUtil.createSimpleEdge(w1, e3);
      edge.setProperty(LayeredOptions.INSIDE_SELF_LOOPS_YO, true);
    }

    new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

    expect(w1.getY() < w2.getY() && w2.getY() < w3.getY(), 'WEST ports must retain their order').toBe(true);
    expect(e1.getY() < e2.getY() && e2.getY() < e3.getY(), 'EAST ports must retain their order').toBe(true);
    for (const port of [w1, w2, w3]) {
      expect(port.getProperty(LayeredOptions.PORT_SIDE), 'WEST ports must retain their side').toBe(PortSide.WEST);
    }
    for (const port of [e1, e2, e3]) {
      expect(port.getProperty(LayeredOptions.PORT_SIDE), 'EAST ports must retain their side').toBe(PortSide.EAST);
    }
  }
});
