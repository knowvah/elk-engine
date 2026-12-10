// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { addLayer, addNode } from '../../../../../test/helpers/lgraph-builders.js';
import { ArrayIndexOutOfBoundsException } from '../../../../java/lang/ArrayIndexOutOfBoundsException.js';
import { LGraph } from '../../graph/LGraph.js';
import { LayeredOptions } from '../../options/LayeredOptions.js';
import { GraphStats } from './GraphStats.js';
import { SingleEdgeGraphWrapper } from './SingleEdgeGraphWrapper.js';

const LAYER_COUNT = 4;
const FORBIDDEN_CUT = 1;

/** A graph of four unconnected one-node layers whose cut before layer 1 is forbidden by the option. */
function layersWithForbiddenCut(): GraphStats {
  const graph = new LGraph();
  for (let i = 0; i < LAYER_COUNT; i++) {
    addNode(graph).setLayer(addLayer(graph));
  }
  graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, [FORBIDDEN_CUT]);
  return new GraphStats(graph);
}

describe('SingleEdgeGraphWrapper.validifyIndexesGreedily (int32 wrap)', () => {
  // SingleEdgeGraphWrapper.java:132: `Integer cut = cutIt.next() + offset` is an `int` addition (JLS 15.18.2)
  it('wraps cut + offset to the low 32 bits when the manual cut passes Integer.MAX_VALUE', () => {
    const gs = layersWithForbiddenCut();

    // cut 1 is forbidden and moves to 2 (offset 1); then 2147483647 + 1 wraps to -2147483648 (JLS 15.18.2), which
    // `isCutAllowed` rejects like the Java `cutsAllowed[-2147483648]`
    expect(() => SingleEdgeGraphWrapper.validifyIndexesGreedily(gs, [FORBIDDEN_CUT, 2147483647])).toThrow(
      ArrayIndexOutOfBoundsException,
    );
  });
});
