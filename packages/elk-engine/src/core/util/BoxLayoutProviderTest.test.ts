// SPDX-License-Identifier: EPL-2.0
/*
 * Port of BoxLayoutProviderTest: the grouping packing modes of {@link BoxLayoutProvider} with `expandNodes`. Expanding
 * a box to the size it already has is a no-op and must not trip the assertions in `Group.setWidth` and
 * `Group.setHeight` (Tycho runs the tests with assertions enabled, as the suite setup does here).
 *
 * @see org.eclipse.elk.core.test/src/org/eclipse/elk/core/util/BoxLayoutProviderTest.java
 */
import { beforeAll, describe, it } from 'vitest';
import { assertEqualsWithin } from '../../../test/helpers/junit-delta.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { LayoutMetaDataService } from '../data/LayoutMetaDataService.js';
import { KVector } from '../math/KVector.js';
import { BoxLayouterOptions } from '../options/BoxLayouterOptions.js';
import { BasicProgressMonitor } from './BasicProgressMonitor.js';
import { BoxLayoutProvider } from './BoxLayoutProvider.js';
import { PackingMode } from './PackingMode.js';

const TOLERANCE = 1e-9;
/** The box algorithm's default padding. */
const PADDING = 15;
const NODE_WIDTH = 60;
const NODE_HEIGHT = 40;

function createGraph(mode: PackingMode): ElkNode {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(BoxLayouterOptions.BOX_PACKING_MODE, mode);
  graph.setProperty(BoxLayouterOptions.EXPAND_NODES, true);
  const node = ElkGraphUtil.createNode(graph);
  node.setDimensions(NODE_WIDTH, NODE_HEIGHT);
  return graph;
}

describe('BoxLayoutProviderTest', () => {
  beforeAll(() => {
    // registers the option types with ElkReflect, so that default values such as the padding can be cloned
    LayoutMetaDataService.getInstance();
  });

  /**
   * The tallest box of a row already has the row's height.
   *
   *     algorithm: box
   *     elk.box.packingMode: GROUP_INC
   *     expandNodes: true
   *     node a { layout [ size: 60, 40 ] }
   */
  it('testExpandToCurrentHeight', () => {
    for (const mode of [PackingMode.GROUP_INC, PackingMode.GROUP_DEC, PackingMode.GROUP_MIXED]) {
      const graph = createGraph(mode);
      const node = graph.getChildren().get(0);

      new BoxLayoutProvider().layout(graph, new BasicProgressMonitor());

      assertEqualsWithin(String(mode), PADDING, node.getX(), TOLERANCE);
      assertEqualsWithin(String(mode), PADDING, node.getY(), TOLERANCE);
      assertEqualsWithin(String(mode), NODE_WIDTH, node.getWidth(), TOLERANCE);
      assertEqualsWithin(String(mode), NODE_HEIGHT, node.getHeight(), TOLERANCE);
      assertEqualsWithin(String(mode), NODE_WIDTH + 2 * PADDING, graph.getWidth(), TOLERANCE);
      assertEqualsWithin(String(mode), NODE_HEIGHT + 2 * PADDING, graph.getHeight(), TOLERANCE);
    }
  });

  /**
   * The last box of a row already fills the row's width; a minimum height makes the row taller than the box.
   *
   *     algorithm: box
   *     elk.box.packingMode: GROUP_DEC
   *     expandNodes: true
   *     nodeSize.minimum: "(0, 500)"
   *     node a { layout [ size: 60, 40 ] }
   */
  it('testExpandToCurrentWidth', () => {
    const graph = createGraph(PackingMode.GROUP_DEC);
    graph.setProperty(BoxLayouterOptions.NODE_SIZE_MINIMUM, new KVector(0, 500));
    const node = graph.getChildren().get(0);

    new BoxLayoutProvider().layout(graph, new BasicProgressMonitor());

    // The minimum height minus the padding is the minimum height of the content including the padding, so the
    // node grows to 500 - 2 * 15 - 2 * 15 = 440 and the graph to 470.
    assertEqualsWithin('', PADDING, node.getX(), TOLERANCE);
    assertEqualsWithin('', PADDING, node.getY(), TOLERANCE);
    assertEqualsWithin('', NODE_WIDTH, node.getWidth(), TOLERANCE);
    assertEqualsWithin('', 440, node.getHeight(), TOLERANCE);
    assertEqualsWithin('', NODE_WIDTH + 2 * PADDING, graph.getWidth(), TOLERANCE);
    assertEqualsWithin('', 470, graph.getHeight(), TOLERANCE);
  });
});
