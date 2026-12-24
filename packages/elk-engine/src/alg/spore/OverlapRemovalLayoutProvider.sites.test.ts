// SPDX-License-Identifier: EPL-2.0
import { beforeAll, describe, expect, it } from 'vitest';
import { SporeMetaDataProvider } from './options/SporeMetaDataProvider.js';
import { SporeOverlapRemovalOptions } from './options/SporeOverlapRemovalOptions.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { LayoutMetaDataService } from '../../core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../core/options/CoreOptions.js';
import { PortSide } from '../../core/options/PortSide.js';
import { BasicProgressMonitor } from '../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { IllegalStateException } from '../../java/lang/IllegalStateException.js';

const COORDINATE_DIGITS = 6;
const SHAPE_FIELDS = ['x', 'y', 'width', 'height'];

/** A compound node laid out by sporeOverlap itself, with one WEST port at (0, 0) and one empty child. */
function compound(graph: ElkNode, y: number, size: number): ElkNode {
  const node = ElkGraphUtil.createNode(graph);
  node.setProperty(CoreOptions.ALGORITHM, SporeOverlapRemovalOptions.ALGORITHM_ID);
  node.setLocation(0, y);
  node.setDimensions(size, size);
  ElkGraphUtil.createPort(node).setProperty(CoreOptions.PORT_SIDE, PortSide.WEST);
  ElkGraphUtil.createNode(node);
  return node;
}

/** Two compound nodes of the given initial size, one above the other, and two plain nodes on one point. */
function twoCompounds(size: number): ElkNode {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, SporeOverlapRemovalOptions.ALGORITHM_ID);
  compound(graph, 0, size);
  compound(graph, 100, size);
  ElkGraphUtil.createNode(graph);
  ElkGraphUtil.createNode(graph);
  return graph;
}

function layout(graph: ElkNode): void {
  new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
}

/**
 * The scanline's throw from `NaN` ports (knowvah/elk#44, copied from the Java). Expected values: oracle runs of the same
 * graphs, recorded in plans/resize-zero-size-nan/fork-issue.md.
 *
 * @see org.eclipse.elk.alg.spore/src/org/eclipse/elk/alg/spore/OverlapRemovalLayoutProvider.java
 * @see org.eclipse.elk.alg.spore/src/org/eclipse/elk/alg/spore/ElkGraphImporter.java
 * @see org.eclipse.elk.alg.common/src/org/eclipse/elk/alg/common/spore/ScanlineOverlapCheck.java
 * @see org.eclipse.elk.core/src/org/eclipse/elk/core/util/ElkUtil.java
 */
describe('OverlapRemovalLayoutProvider: compound nodes that start at size 0', () => {
  beforeAll(() => {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new SporeMetaDataProvider());
  });

  // ElkUtil.java:306 makes both ports' y NaN; from the second iteration both centres are (x, NaN), which the
  // TreeSet of ScanlineOverlapCheck.java:130-142 takes for one node (:166). This pins the ELK defect: revisit it when the
  // fork fix is carried, and change it only under a ruling (AD-13).
  it('throws when the scanline meets two NaN centres', () => {
    const graph = twoCompounds(0);
    expect(() => layout(graph)).toThrow(
      new IllegalStateException('Invalid hitboxes for scanline overlap calculation.'),
    );
    const ports = [...graph.getChildren()].flatMap((n) => [...n.getPorts()]);
    expect(ports.map((port) => [port.getX(), port.getY()])).toEqual([
      [0, Number.NaN],
      [0, Number.NaN],
    ]);
  });

  // The control: no extent is 0, so it stays valid when the fork fix is carried.
  it('lays the same graph out when both start at size 1', () => {
    const graph = twoCompounds(1);
    layout(graph);
    const actual = [...graph.getChildren()].map((n) => [n.getX(), n.getY(), n.getWidth(), n.getHeight()]);
    const expected = [
      [23.99935841245296, 16.00000000002215, 16, 16],
      [23.99935841245296, 116.00000000002215, 16, 16],
      [8, 8, 0, 0],
      [16, 8.00000000002215, 0, 0],
    ];
    expect(actual).toHaveLength(expected.length);
    expected.forEach((values, i) =>
      values.forEach((value, j) =>
        expect(actual[i][j], `child ${i} ${SHAPE_FIELDS[j]}`).toBeCloseTo(value, COORDINATE_DIGITS),
      ),
    );
    // the two plain nodes start on one point; the second one is shifted by less than COORDINATE_DIGITS can show
    expect(actual[3][1]).toBeGreaterThan(8);
    expect(graph.getWidth()).toBeCloseTo(47.99935841245296, COORDINATE_DIGITS);
    expect(graph.getHeight()).toBeCloseTo(140.00000000002217, COORDINATE_DIGITS);
    const port = graph.getChildren().get(0).getPorts().get(0);
    expect([port.getX(), port.getY()]).toEqual([0, 0]);
  });
});
