// SPDX-License-Identifier: EPL-2.0
/*
 * Port of NodeLabelOrderTest: the reading order of node labels is independent of edge direction and direction
 * congruency. The parameters are those of CompoundNodeMinimumSizeTest; `assertEquals` on two `EnumSet`s is `equals`,
 * compared here as the lists of their constants.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/NodeLabelOrderTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { configurations } from '../../../test/helpers/compound-node-configurations.js';
import { assertEqualsWithin } from '../../../test/helpers/junit-delta.js';
import { registerLayered } from '../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { ElkPadding } from '../../core/math/ElkPadding.js';
import { KVector } from '../../core/math/KVector.js';
import { CoreOptions } from '../../core/options/CoreOptions.js';
import { Direction } from '../../core/options/Direction.js';
import { NodeLabelPlacement } from '../../core/options/NodeLabelPlacement.js';
import { SizeConstraint } from '../../core/options/SizeConstraint.js';
import { BasicProgressMonitor } from '../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { EnumSet } from '../../java/util/EnumSet.js';
import { LayeredOptions } from './options/LayeredOptions.js';

const EPSILON = 0.001;

function compartment(graph: ElkNode): ElkNode {
  return graph.getChildren().get(0).getChildren().get(0);
}

function assertLabelOrder(node: ElkNode): void {
  let previousBottom = 0;
  for (const label of node.getLabels()) {
    expect(
      label.getY() + EPSILON,
      `Labels must read from email to cancel, but ${label.getText()} is at y=${label.getY()}`,
    ).toBeGreaterThanOrEqual(previousBottom);
    previousBottom = label.getY() + label.getHeight();
  }
}

describe.each(configurations())('NodeLabelOrderTest (%s, %s, %s)', (direction, congruency, hierarchyHandling) => {
  beforeAll(() => {
    registerLayered();
  });

  it('centeredLabelsKeepTheirReadingOrder', () => {
    const graph = createGraph(NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_CENTER);
    layout(graph);
    assertLabelOrder(compartment(graph));
  });

  it('sharedPlacementOptionsAreNotMirroredInPlace', () => {
    const graph = createGraph(NodeLabelPlacement.H_LEFT, NodeLabelPlacement.V_TOP);
    const expected = EnumSet.of(NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_LEFT, NodeLabelPlacement.V_TOP);
    layout(graph);
    for (const label of compartment(graph).getLabels()) {
      expect(
        [...label.getProperty(LayeredOptions.NODE_LABELS_PLACEMENT)],
        'Input placement must survive coordinate transformations',
      ).toEqual([...expected]);
    }
    assertLabelOrder(compartment(graph));
  });

  it('fiveLayoutsKeepLabelsAndDimensionsStable', () => {
    const graph = createGraph(NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_CENTER);
    const container = graph.getChildren().get(0);
    layout(graph);
    const width = container.getWidth();
    const height = container.getHeight();
    for (let iteration = 0; iteration < 5; iteration++) {
      if (iteration > 0) {
        layout(graph);
      }
      assertLabelOrder(compartment(graph));
      assertEqualsWithin('Stable width', width, container.getWidth(), EPSILON);
      assertEqualsWithin('Stable height', height, container.getHeight(), EPSILON);
      expect(
        [...container.getLabels().get(0).getProperty(LayeredOptions.NODE_LABELS_PLACEMENT)],
        'Title placement remains at the top',
      ).toEqual([...EnumSet.of(NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_TOP)]);
    }
  });

  it('edgesStillFollowTheRequestedDirection', () => {
    const graph = createGraph(NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_CENTER);
    const target = graph.getChildren().get(0);
    const source = graph.getChildren().get(1);
    layout(graph);
    const dx = target.getX() + target.getWidth() / 2 - source.getX() - source.getWidth() / 2;
    const dy = target.getY() + target.getHeight() / 2 - source.getY() - source.getHeight() / 2;
    switch (direction) {
      case Direction.UP:
        expect(dy, 'Edge points up').toBeLessThan(0);
        break;
      case Direction.DOWN:
        expect(dy, 'Edge points down').toBeGreaterThan(0);
        break;
      case Direction.LEFT:
        expect(dx, 'Edge points left').toBeLessThan(0);
        break;
      case Direction.RIGHT:
        expect(dx, 'Edge points right').toBeGreaterThan(0);
        break;
      default:
        throw new Error(String(direction));
    }
  });

  function createGraph(horizontal: NodeLabelPlacement, vertical: NodeLabelPlacement): ElkNode {
    const graph = ElkGraphUtil.createGraph();
    configure(graph);
    const container = ElkGraphUtil.createNode(graph);
    configure(container);
    container.setProperty(LayeredOptions.PADDING, new ElkPadding(7, 5, 1, 5));
    container.setProperty(LayeredOptions.NODE_LABELS_PADDING, new ElkPadding(0));
    const title = ElkGraphUtil.createLabel(container);
    title.setText('CreateAccount');
    title.setDimensions(109, 17);
    title.setProperty(
      LayeredOptions.NODE_LABELS_PLACEMENT,
      EnumSet.of(NodeLabelPlacement.INSIDE, NodeLabelPlacement.H_CENTER, NodeLabelPlacement.V_TOP),
    );
    const compartmentNode = ElkGraphUtil.createNode(container);
    compartmentNode.setProperty(
      LayeredOptions.NODE_SIZE_CONSTRAINTS,
      EnumSet.of(SizeConstraint.NODE_LABELS, SizeConstraint.MINIMUM_SIZE),
    );
    compartmentNode.setProperty(LayeredOptions.NODE_SIZE_MINIMUM, new KVector(11, 12));
    compartmentNode.setProperty(LayeredOptions.NODE_LABELS_PADDING, new ElkPadding(0));
    const placement = EnumSet.of(NodeLabelPlacement.INSIDE, horizontal, vertical);
    const names = ['email', 'password', 'name', 'validate', 'cancel'];
    const widths = [44, 66, 45, 57, 50];
    const heights = [14, 16, 14, 15, 15];
    names.forEach((name, index) => {
      const label = ElkGraphUtil.createLabel(compartmentNode);
      label.setText(name);
      label.setDimensions(widths[index]!, heights[index]!);
      label.setProperty(LayeredOptions.NODE_LABELS_PLACEMENT, placement);
    });
    const source = ElkGraphUtil.createNode(graph);
    source.setDimensions(50, 40);
    ElkGraphUtil.createSimpleEdge(source, container);
    return graph;
  }

  function configure(node: ElkNode): void {
    node.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
    node.setProperty(LayeredOptions.DIRECTION, direction);
    node.setProperty(LayeredOptions.DIRECTION_CONGRUENCY, congruency);
    node.setProperty(LayeredOptions.HIERARCHY_HANDLING, hierarchyHandling);
    node.setProperty(
      LayeredOptions.NODE_SIZE_CONSTRAINTS,
      EnumSet.of(SizeConstraint.NODE_LABELS, SizeConstraint.MINIMUM_SIZE),
    );
  }

  function layout(graph: ElkNode): void {
    // Layout output fixes compound sizes. Diagram connectors supply these constraints anew
    // for every invocation; restore them while keeping the previous geometry and label options.
    configure(graph);
    configure(graph.getChildren().get(0));
    compartment(graph).setProperty(
      LayeredOptions.NODE_SIZE_CONSTRAINTS,
      EnumSet.of(SizeConstraint.NODE_LABELS, SizeConstraint.MINIMUM_SIZE),
    );
    new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
  }
});
