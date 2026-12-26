// SPDX-License-Identifier: EPL-2.0
// CommentPreprocessor.removeHierarchicalPortDummyNode on a hand-built graph (#194; CommentPreprocessor.java:224-234): the
// dummy of the opposite port leaves its layer, and only a layer that is empty then leaves its graph. In a layout this needs
// a nested graph (INCLUDE_CHILDREN), which the recorder of `layered-labels.json` does not take.
import { beforeAll, describe, expect, it } from 'vitest';
import { addLayer, addNode, addPort, connect } from '../../../../test/helpers/lgraph-builders.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import { LGraph } from '../graph/LGraph.js';
import type { Layer } from '../graph/Layer.js';
import type { LNode } from '../graph/LNode.js';
import { NodeType } from '../graph/LNodeNodeType.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { LayeredOptions } from '../options/LayeredOptions.js';
import { CommentPreprocessor } from './CommentPreprocessor.js';

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

/** Runs the preprocessor on a box connected to a port whose dummy sits in the first of three layers of a nested graph. */
function process(dummyIsAlone: boolean): { nested: LGraph; layers: Layer[]; dummy: LNode } {
  const nested = new LGraph();
  const layers = [addLayer(nested), addLayer(nested), addLayer(nested)];
  const dummy = addNode(nested, NodeType.EXTERNAL_PORT);
  dummy.setLayer(layers[0]!);
  if (!dummyIsAlone) {
    addNode(nested).setLayer(layers[0]!);
  }
  const graph = new LGraph();
  const port = addPort(addNode(graph));
  port.setProperty(InternalProperties.PORT_DUMMY, dummy);
  const box = addNode(graph);
  box.setProperty(LayeredOptions.COMMENT_BOX, true);
  connect(addPort(box), port);
  new CommentPreprocessor().process(graph, new BasicProgressMonitor());
  return { nested, layers, dummy };
}

describe('CommentPreprocessor, the port dummy of a detached comment', () => {
  it('removes the dummy and its layer, and no other layer, when the dummy was alone', () => {
    const { nested, layers } = process(true);
    expect(nested.getLayers()).toHaveLength(2);
    expect(nested.getLayers()[0]).toBe(layers[1]);
    expect(nested.getLayers()[1]).toBe(layers[2]);
  });

  it('keeps the layer while it holds another node', () => {
    const { nested, layers, dummy } = process(false);
    expect(nested.getLayers()).toHaveLength(3);
    expect(layers[0]!.getNodes()).toHaveLength(1);
    expect(layers[0]!.getNodes()[0]).not.toBe(dummy);
  });
});
