// SPDX-License-Identifier: EPL-2.0
/*
 * Port of Issue1251Test: the spacing between connected components after layered's component compaction.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/issues/Issue1251Test.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { LayeredOptions } from '../options/LayeredOptions.js';

const SPACING = 20;
const EPSILON = 0.000001;

type Dimensions = readonly (readonly [number, number])[];

function layout(dimensions: Dimensions, nodesPerComponent: number, compact: boolean): ElkNode {
  const root = ElkGraphUtil.createGraph();
  root.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
  root.setProperty(CoreOptions.SEPARATE_CONNECTED_COMPONENTS, true);
  root.setProperty(CoreOptions.SPACING_COMPONENT_COMPONENT, SPACING);
  root.setProperty(LayeredOptions.COMPACTION_CONNECTED_COMPONENTS, compact);

  dimensions.forEach(([width, height], i) => {
    const node = ElkGraphUtil.createNode(root);
    node.setDimensions(width, height);
    if (i % nodesPerComponent !== 0) {
      ElkGraphUtil.createSimpleEdge(root.getChildren().get(i - 1), node);
    }
  });

  new RecursiveGraphLayoutEngine().layout(root, new NullElkProgressMonitor());
  return root;
}

/**
 * Checks every pair of nodes in different components. Each component occupies a consecutive block in the child list.
 * For example, with components `A -> B` and `C -> D`, we compare C and D with both A and B. Each pair needs a gap of at
 * least `SPACING` along either the horizontal or vertical axis.
 */
function assertComponentSpacing(root: ElkNode, nodesPerComponent: number): void {
  expect(Number.isFinite(root.getWidth()) && Number.isFinite(root.getHeight())).toBe(true);
  const nodes = [...root.getChildren()];
  nodes.forEach((a, i) => {
    expect(Number.isFinite(a.getX()) && Number.isFinite(a.getY())).toBe(true);
    const componentStart = i - (i % nodesPerComponent);
    nodes.slice(0, componentStart).forEach((b, j) => {
      const xGap = Math.max(a.getX() - (b.getX() + b.getWidth()), b.getX() - (a.getX() + a.getWidth()));
      const yGap = Math.max(a.getY() - (b.getY() + b.getHeight()), b.getY() - (a.getY() + a.getHeight()));
      expect(Math.max(xGap, yGap), `Nodes ${i} and ${j} are too close`).toBeGreaterThanOrEqual(SPACING - EPSILON);
    });
  });
}

describe('Issue1251Test', () => {
  beforeAll(() => {
    registerLayered();
  });

  it('preservesSpacingBetweenIsolatedNodes', () => {
    // [A]    [B]    [C]
    const dimensions: Dimensions = [
      [10, 10],
      [20, 50],
      [30, 50],
    ];
    assertComponentSpacing(layout(dimensions, 1, true), 1);
  });

  it('preservesSpacingBetweenComponentsWithEdges', () => {
    // [A] --> [B]    [C] --> [D]
    const dimensions: Dimensions = [
      [70, 100],
      [80, 30],
      [60, 70],
      [80, 80],
    ];
    assertComponentSpacing(layout(dimensions, 2, true), 2);
  });

  it('keepsCoordinatesFiniteForMultiRectangleHulls', () => {
    // [A] --> [B]
    // [C] --> [D]
    // Keep the dimensions of the reproducer. Inflating these hulls for the constraint scanline creates a cycle.
    const dimensions: Dimensions = [
      [83, 1],
      [84, 28],
      [35, 4],
      [72, 58],
    ];
    assertComponentSpacing(layout(dimensions, 2, true), 2);
  });

  it('stillCompactsWhenSpacingIsPreserved', () => {
    // [A]    [B]    [C]    [D]
    const dimensions: Dimensions = [
      [10, 40],
      [40, 10],
      [20, 20],
      [40, 80],
    ];
    const initial = layout(dimensions, 1, false);
    const compacted = layout(dimensions, 1, true);
    assertComponentSpacing(compacted, 1);
    expect(compacted.getWidth() * compacted.getHeight(), 'Compaction should reduce the layout area').toBeLessThan(
      initial.getWidth() * initial.getHeight(),
    );
  });
});
