// SPDX-License-Identifier: EPL-2.0
// LabelDummySwitcher.assignIdsToLayers (#194; LabelDummySwitcher.java:149-155): every layer gets its index as its id. The
// layerers and crossing minimisers have usually set the same ids before, so no layout shows whether this step runs.
import { describe, expect, it } from 'vitest';
import { addLayer } from '../../../../test/helpers/lgraph-builders.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import { LGraph } from '../graph/LGraph.js';
import { LabelDummySwitcher } from './LabelDummySwitcher.js';

describe('LabelDummySwitcher, layer ids', () => {
  it('numbers the layers from zero, whatever their ids were', () => {
    const graph = new LGraph();
    for (let i = 0; i < 3; i++) {
      addLayer(graph).id = 7;
    }
    new LabelDummySwitcher().process(graph, new BasicProgressMonitor());
    expect(graph.getLayers().map((layer) => layer.id)).toEqual([0, 1, 2]);
  });
});
