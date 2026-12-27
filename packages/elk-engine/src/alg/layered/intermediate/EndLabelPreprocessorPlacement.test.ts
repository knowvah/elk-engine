// SPDX-License-Identifier: EPL-2.0
// EndLabelPreprocessor on hand-built graphs (#194), for what no recorded row can show:
// - the ABOVE arms of `placeLabels` (EndLabelPreprocessor.java:285,305,325,345). In a layout `LABEL_SIDE` is still
//   UNKNOWN when this processor runs (LabelSideSelector comes later in the same slot), so the label sets it itself. The
//   expected numbers are the Java expressions with the values below put in;
// - the assert of `removeLabelOverlaps` (:377), under `-ea`;
// - the origin test of `gatherLabels` (:180).
import { beforeAll, describe, expect, it } from 'vitest';
import { addLayer, addNode, addPort, connect, label } from '../../../../test/helpers/lgraph-builders.js';
import { withAssertions } from '../../../../test/helpers/with-assertions.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { Direction } from '../../../core/options/Direction.js';
import { EdgeLabelPlacement } from '../../../core/options/EdgeLabelPlacement.js';
import { LabelSide } from '../../../core/options/LabelSide.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import { AssertionError } from '../../../java/lang/AssertionError.js';
import { LGraph } from '../graph/LGraph.js';
import type { LLabel } from '../graph/LLabel.js';
import type { LPort } from '../graph/LPort.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { LayeredOptions } from '../options/LayeredOptions.js';
import { EndLabelPreprocessor } from './EndLabelPreprocessor.js';

const NODE = { width: 100, height: 80 };
const PORT = { x: 40, y: 30 };
const THICKNESS = 3;
const EDGE_LABEL_SPACING = 5;

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

function endLabel(width: number, height: number, side: LabelSide): LLabel {
  const result = label('l');
  result.getSize().x = width;
  result.getSize().y = height;
  result.setProperty(LayeredOptions.EDGE_LABELS_PLACEMENT, EdgeLabelPlacement.TAIL);
  result.setProperty(InternalProperties.LABEL_SIDE, side);
  return result;
}

/** A node with one port on `side`, whose edge carries a tail label of the given size; the port. */
function portWithLabel(side: PortSide, tail: LLabel): { graph: LGraph; port: LPort } {
  const graph = new LGraph();
  graph.setProperty(LayeredOptions.DIRECTION, Direction.RIGHT);
  graph.setProperty(LayeredOptions.SPACING_EDGE_LABEL, EDGE_LABEL_SPACING);
  const node = addNode(graph);
  node.getSize().x = NODE.width;
  node.getSize().y = NODE.height;
  const port = addPort(node, side);
  port.getPosition().x = PORT.x;
  port.getPosition().y = PORT.y;
  const target = addNode(graph);
  const edge = connect(port, addPort(target, PortSide.WEST));
  edge.setProperty(LayeredOptions.EDGE_THICKNESS, THICKNESS);
  edge.getLabels().push(tail);
  node.setLayer(addLayer(graph));
  target.setLayer(addLayer(graph));
  graph.getLayerlessNodes().length = 0;
  return { graph, port };
}

function cellRectangle(side: PortSide, tail: LLabel): number[] {
  const { graph, port } = portWithLabel(side, tail);
  new EndLabelPreprocessor().process(graph, new BasicProgressMonitor());
  const rect = port.getNode()!.getProperty(InternalProperties.END_LABELS).get(port)!.getCellRectangle();
  return [rect.x, rect.y, rect.width, rect.height];
}

describe('EndLabelPreprocessor, labels above their edge', () => {
  const [w, h] = [20, 10];
  // the coordinate along the port's side: anchor - thickness - spacing - extent of the cell
  const x = PORT.x - THICKNESS - EDGE_LABEL_SPACING - w;
  const y = PORT.y - THICKNESS - EDGE_LABEL_SPACING - h;
  it.each([
    ['NORTH', ':281-290', PortSide.NORTH, [x, -EDGE_LABEL_SPACING - h, w, h]],
    ['EAST', ':299-310', PortSide.EAST, [NODE.width + EDGE_LABEL_SPACING, y, w, h]],
    ['SOUTH', ':319-330', PortSide.SOUTH, [x, NODE.height + EDGE_LABEL_SPACING, w, h]],
    ['WEST', ':339-350', PortSide.WEST, [-EDGE_LABEL_SPACING - w, y, w, h]],
  ])('%s (EndLabelPreprocessor.java%s): keeps thickness, spacing and extent before the anchor', (...args) => {
    const [, , side, expected] = args;
    expect(cellRectangle(side, endLabel(w, h, LabelSide.ABOVE))).toEqual(expected);
  });
});

describe('EndLabelPreprocessor, the size assert (EndLabelPreprocessor.java:377)', () => {
  it.each([
    ['height', 20, 0],
    ['width', 0, 10],
  ])('rejects a label cell without a %s on a northern port', (_what, width, height) => {
    expect(() =>
      withAssertions(true, () => cellRectangle(PortSide.NORTH, endLabel(width, height, LabelSide.UNKNOWN))),
    ).toThrow(AssertionError);
  });

  it('accepts a cell of half a unit', () => {
    const rect = withAssertions(true, () => cellRectangle(PortSide.NORTH, endLabel(0.5, 0.5, LabelSide.UNKNOWN)));
    expect(rect.slice(2)).toEqual([0.5, 0.5]);
  });
});

describe('EndLabelPreprocessor.gatherLabels, the ports of the port dummy (EndLabelPreprocessor.java:178-186)', () => {
  it('takes the labels of the dummy port created for this port, not those of another port', () => {
    const graph = new LGraph();
    const node = addNode(graph);
    const [port, other] = [addPort(node, PortSide.NORTH), addPort(node, PortSide.NORTH)];
    const dummy = addNode(graph);
    port.setProperty(InternalProperties.PORT_DUMMY, dummy);
    const [own, foreign] = [port, other].map((origin) => {
      const dummyPort = addPort(dummy, PortSide.EAST);
      dummyPort.setProperty(InternalProperties.ORIGIN, origin);
      const tail = endLabel(20, 10, LabelSide.UNKNOWN);
      connect(dummyPort, addPort(addNode(graph), PortSide.WEST))
        .getLabels()
        .push(tail);
      return tail;
    });
    const gathered = EndLabelPreprocessor.gatherLabels(port)!;
    expect(gathered).toHaveLength(1);
    expect(gathered[0]).toBe(own);
    expect(gathered[0]).not.toBe(foreign);
  });
});
