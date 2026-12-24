// SPDX-License-Identifier: EPL-2.0
/*
 * Port of GraphWrappingCutIndexTest: the wrapping heuristics avoid cuts next to edge label dummies. The Java extends
 * `TestGraphCreator`; here each graph comes from its own creator, whose graph is the test's.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/intermediate/wrapping/GraphWrappingCutIndexTest.java
 */
import { describe, expect, it } from 'vitest';
import { TestGraphCreator } from '../../../../../test/helpers/TestGraphCreator.js';
import type { LGraph } from '../../graph/LGraph.js';
import { NodeType } from '../../graph/LNodeNodeType.js';
import { LayeredOptions } from '../../options/LayeredOptions.js';
import { WrappingStrategy } from '../../options/WrappingStrategy.js';
import { ARDCutIndexHeuristic } from './ARDCutIndexHeuristic.js';
import { GraphStats } from './GraphStats.js';
import type { ICutIndexCalculator } from './ICutIndexCalculator.js';
import { MSDCutIndexHeuristic } from './MSDCutIndexHeuristic.js';

function graphWithLabel(layerCount: number, strategy: WrappingStrategy): LGraph {
  const creator = new TestGraphCreator();
  const layers = creator.makeLayers(layerCount);
  for (const layer of layers) {
    const node = creator.addNodeToLayer(layer);
    node.getSize().x = 10;
    node.getSize().y = 10;
  }
  const label = creator.addNodeToLayer(layers[2]!);
  label.setType(NodeType.LABEL);
  label.getSize().x = 2;
  label.getSize().y = 2;
  const graph = creator.getGraph();
  graph.setProperty(LayeredOptions.ASPECT_RATIO, 0.1);
  graph.setProperty(LayeredOptions.WRAPPING_STRATEGY, strategy);
  return graph;
}

function assertHeuristicAvoidsEdgeLabelCut(
  heuristic: ICutIndexCalculator,
  strategy: WrappingStrategy,
  heuristicName: string,
): void {
  const graph = graphWithLabel(8, strategy);
  const stats = new GraphStats(graph);

  const cuts = heuristic.getCutIndexes(graph, stats);

  expect(cuts.length).toBeGreaterThan(0);
  for (const cut of cuts) {
    expect(
      stats.isCutAllowedForWrapping(cut!),
      `${heuristicName} returned forbidden cut ${cut} for ${String(strategy)}`,
    ).toBe(true);
  }
}

describe('GraphWrappingCutIndexTest', () => {
  it('testArdAvoidsEdgeLabelCut', () => {
    assertHeuristicAvoidsEdgeLabelCut(new ARDCutIndexHeuristic(), WrappingStrategy.SINGLE_EDGE, 'ARD');
  });

  it('testArdAvoidsEdgeLabelCutForMultiEdgeWrapping', () => {
    assertHeuristicAvoidsEdgeLabelCut(new ARDCutIndexHeuristic(), WrappingStrategy.MULTI_EDGE, 'ARD');
  });

  it('testMsdAvoidsEdgeLabelCut', () => {
    assertHeuristicAvoidsEdgeLabelCut(new MSDCutIndexHeuristic(), WrappingStrategy.SINGLE_EDGE, 'MSD');
  });

  it('testMsdAvoidsEdgeLabelCutForMultiEdgeWrapping', () => {
    assertHeuristicAvoidsEdgeLabelCut(new MSDCutIndexHeuristic(), WrappingStrategy.MULTI_EDGE, 'MSD');
  });

  it('testCutsAdjacentToLabelAreForbidden', () => {
    const stats = new GraphStats(graphWithLabel(5, WrappingStrategy.SINGLE_EDGE));

    expect(stats.isCutAllowedForWrapping(2)).toBe(false);
    expect(stats.isCutAllowedForWrapping(3)).toBe(false);
  });

  it('testMultiEdgeCutsAdjacentToLabelAreForbidden', () => {
    const stats = new GraphStats(graphWithLabel(5, WrappingStrategy.MULTI_EDGE));

    expect(stats.isCutAllowedForWrapping(2)).toBe(false);
    expect(stats.isCutAllowedForWrapping(3)).toBe(false);
  });
});
