// SPDX-License-Identifier: EPL-2.0
/*
 * Port of CompoundNodeMinimumSizeTest: minimum dimensions stay in the same coordinate system as compound node
 * dimensions. The JUnit `Parameterized` runner is `describe.each` over `configurations()`, which NodeLabelOrderTest
 * shares through `test/helpers/compound-node-configurations.ts`; `initializeLayout()` is the explicit layered
 * registration.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/CompoundNodeMinimumSizeTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { configurations } from '../../../test/helpers/compound-node-configurations.js';
import { registerLayered } from '../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { ElkPadding } from '../../core/math/ElkPadding.js';
import { KVector } from '../../core/math/KVector.js';
import { CoreOptions } from '../../core/options/CoreOptions.js';
import { NodeLabelPlacement } from '../../core/options/NodeLabelPlacement.js';
import { SizeConstraint } from '../../core/options/SizeConstraint.js';
import { BasicProgressMonitor } from '../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { EnumSet } from '../../java/util/EnumSet.js';
import { LayeredOptions } from './options/LayeredOptions.js';

const EPSILON = 0.001;

describe.each(configurations())(
  'CompoundNodeMinimumSizeTest (%s, %s, %s)',
  (direction, congruency, hierarchyHandling) => {
    beforeAll(() => {
      registerLayered();
    });

    it('compoundNodeContainsItsWideTitle', () => {
      const graph = createGraph();
      const container = graph.getChildren().get(0);
      const title = ElkGraphUtil.createLabel(container);
      title.setText('CreateAccount');
      title.setDimensions(109, 17);
      title.setProperty(
        LayeredOptions.NODE_LABELS_PLACEMENT,
        EnumSet.of(NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_TOP),
      );

      layout(graph);

      expect(
        container.getWidth() + EPSILON,
        'Compound node must reserve the title width and padding',
      ).toBeGreaterThanOrEqual(119);
      expect(title.getX(), 'Title must not extend past the left border').toBeGreaterThanOrEqual(-EPSILON);
      expect(title.getX() + title.getWidth(), 'Title must not extend past the right border').toBeLessThanOrEqual(
        container.getWidth() + EPSILON,
      );
    });

    it('compoundNodeRespectsAsymmetricMinimumSize', () => {
      const graph = createGraph();
      const container = graph.getChildren().get(0);
      container.setProperty(LayeredOptions.NODE_SIZE_MINIMUM, new KVector(300, 160));

      layout(graph);

      expect(container.getWidth() + EPSILON, 'Minimum width must not be used as minimum height').toBeGreaterThanOrEqual(
        300,
      );
      expect(
        container.getHeight() + EPSILON,
        'Minimum height must not be used as minimum width',
      ).toBeGreaterThanOrEqual(160);
    });

    it('rootGraphRespectsAsymmetricMinimumSize', () => {
      const graph = createGraph();
      graph.setProperty(LayeredOptions.NODE_SIZE_MINIMUM, new KVector(400, 200));

      layout(graph);

      expect(graph.getWidth() + EPSILON, 'Root minimum width').toBeGreaterThanOrEqual(400);
      expect(graph.getHeight() + EPSILON, 'Root minimum height').toBeGreaterThanOrEqual(200);
    });

    function createGraph(): ElkNode {
      const graph = ElkGraphUtil.createGraph();
      configure(graph);
      const container = ElkGraphUtil.createNode(graph);
      configure(container);
      container.setProperty(LayeredOptions.PADDING, new ElkPadding(7, 5, 1, 5));
      container.setProperty(LayeredOptions.NODE_LABELS_PADDING, new ElkPadding(0));
      const child = ElkGraphUtil.createNode(container);
      child.setDimensions(66, 74);
      return graph;
    }

    function configure(graph: ElkNode): void {
      graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
      graph.setProperty(LayeredOptions.DIRECTION, direction);
      graph.setProperty(LayeredOptions.DIRECTION_CONGRUENCY, congruency);
      graph.setProperty(LayeredOptions.HIERARCHY_HANDLING, hierarchyHandling);
      graph.setProperty(
        LayeredOptions.NODE_SIZE_CONSTRAINTS,
        EnumSet.of(SizeConstraint.NODE_LABELS, SizeConstraint.MINIMUM_SIZE),
      );
    }

    function layout(graph: ElkNode): void {
      new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
    }
  },
);
