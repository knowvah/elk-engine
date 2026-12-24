// SPDX-License-Identifier: EPL-2.0
/*
 * Port of TouchingNodesTest: overlap removal with the default `INVERTED_OVERLAP` cost function, whose cost of a pair of
 * nodes that touch on one axis and are apart on the other is the gap between them. `ElkMath.shortestDistance` returned
 * a negative distance for such pairs, which gave them an overlap cost instead.
 *
 * @see org.eclipse.elk.alg.spore.test/src/org/eclipse/elk/alg/spore/test/TouchingNodesTest.java
 */
import { beforeAll, describe, it } from 'vitest';
import { assertEqualsWithin } from '../../../test/helpers/junit-delta.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { LayoutMetaDataService } from '../../core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../core/options/CoreOptions.js';
import { BasicProgressMonitor } from '../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { SporeMetaDataProvider } from './options/SporeMetaDataProvider.js';
import { SporeOverlapRemovalOptions } from './options/SporeOverlapRemovalOptions.js';

const TOLERANCE = 0.01;

function createNode(graph: ElkNode, x: number, y: number, width: number, height: number): ElkNode {
  const node = ElkGraphUtil.createNode(graph);
  node.setLocation(x, y);
  node.setDimensions(width, height);
  return node;
}

describe('TouchingNodesTest', () => {
  beforeAll(() => {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new SporeMetaDataProvider());
  });

  /**
   *     algorithm: sporeOverlap
   *     node a { layout [ position: 60, 10 size: 10, 30 ] }
   *     node b { layout [ position: 40, 30 size: 20, 10 ] }
   *     node c { layout [ position: 30, 20 size: 30, 40 ] }
   */
  it('testThreeNodes', () => {
    const graph = ElkGraphUtil.createGraph();
    graph.setProperty(CoreOptions.ALGORITHM, SporeOverlapRemovalOptions.ALGORITHM_ID);
    const a = createNode(graph, 60, 10, 10, 30);
    const b = createNode(graph, 40, 30, 20, 10);
    const c = createNode(graph, 30, 20, 30, 40);

    new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());

    assertEqualsWithin('', 46, a.getX(), TOLERANCE);
    assertEqualsWithin('', 26, a.getY(), TOLERANCE);
    assertEqualsWithin('', 52.67, b.getX(), TOLERANCE);
    assertEqualsWithin('', 8, b.getY(), TOLERANCE);
    assertEqualsWithin('', 8, c.getX(), TOLERANCE);
    assertEqualsWithin('', 42, c.getY(), TOLERANCE);
  });
});
