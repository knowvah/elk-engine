// SPDX-License-Identifier: EPL-2.0
/*
 * Port of Issue1250Test: outside labels with the same right border on fixed-position ports.
 *
 *     Horizontal label spans relative to the first label's left edge:
 *
 *     offset:      0       20      40      60
 *     P1 label:    [-----------------------]
 *     P2 label:            [---------------]
 *     P3 label:                    [-------]
 *
 * The ports are placed on either the north or the south side. All three labels overlap along the horizontal axis, so
 * the layout must separate them vertically.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/issues/Issue1250Test.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { PortConstraints } from '../../../core/options/PortConstraints.js';
import { PortLabelPlacement } from '../../../core/options/PortLabelPlacement.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import type { ElkLabel } from '../../../graph/ElkLabel.js';
import type { ElkPort } from '../../../graph/ElkPort.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { EnumSet } from '../../../java/util/EnumSet.js';
import { LayeredOptions } from '../options/LayeredOptions.js';

const LABEL_COUNT = 3;

function assertPortLabelsAreSeparated(side: PortSide, portY: number): void {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);

  const node = ElkGraphUtil.createNode(graph);
  node.setDimensions(100, 100);
  node.setProperty(CoreOptions.PORT_CONSTRAINTS, PortConstraints.FIXED_POS);
  node.setProperty(CoreOptions.PORT_LABELS_PLACEMENT, EnumSet.of(PortLabelPlacement.OUTSIDE));

  // Each label starts at a different x coordinate but ends at the same right border.
  const labels: ElkLabel[] = [];
  const ports: ElkPort[] = [];
  for (let i = 0; i < LABEL_COUNT; i++) {
    const port = ElkGraphUtil.createPort(node);
    ports.push(port);
    port.setProperty(CoreOptions.PORT_SIDE, side);
    port.setLocation(10 + 20 * i, portY);
    port.setDimensions(10, 10);
    const label = ElkGraphUtil.createLabelWithText(`Label ${i + 1}`, port);
    label.setDimensions(60 - 20 * i, 10);
    labels.push(label);
  }

  new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

  for (let i = 0; i < LABEL_COUNT; i++) {
    for (let j = i + 1; j < LABEL_COUNT; j++) {
      const first = labels[i]!;
      const second = labels[j]!;
      const firstY = ports[i]!.getY() + first.getY();
      const secondY = ports[j]!.getY() + second.getY();
      expect(
        firstY + first.getHeight() <= secondY || secondY + second.getHeight() <= firstY,
        `${String(side)} port labels overlap: ${first.getText()} and ${second.getText()}`,
      ).toBe(true);
    }
  }
}

describe('Issue1250Test', () => {
  beforeAll(() => {
    registerLayered();
  });

  it('testNorthPortLabels', () => {
    assertPortLabelsAreSeparated(PortSide.NORTH, -10);
  });

  it('testSouthPortLabels', () => {
    assertPortLabelsAreSeparated(PortSide.SOUTH, 100);
  });
});
