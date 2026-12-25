// SPDX-License-Identifier: EPL-2.0
/*
 * Port of GraphStatsTest: which cut indices GraphStats allows, with and without `WRAPPING_VALIDIFY_FORBIDDEN_INDICES`, and
 * that a wrapped layout keeps the cuts that are not forbidden. The Java's `PlainJavaInitialization.initializePlainJavaLayout()`
 * is the explicit layered registration; `assertArrayEquals` on `boolean[]` is `toEqual` on arrays.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/intermediate/wrapping/GraphStatsTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../../core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../../../core/options/CoreOptions.js';
import { BasicProgressMonitor } from '../../../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../../graph/util/ElkGraphUtil.js';
import { LEdge } from '../../graph/LEdge.js';
import { LGraph } from '../../graph/LGraph.js';
import { LNode } from '../../graph/LNode.js';
import { LPort } from '../../graph/LPort.js';
import { Layer } from '../../graph/Layer.js';
import { NodeType } from '../../graph/LNodeNodeType.js';
import { CuttingStrategy } from '../../options/CuttingStrategy.js';
import { LayeredOptions } from '../../options/LayeredOptions.js';
import { ValidifyStrategy } from '../../options/ValidifyStrategy.js';
import { WrappingStrategy } from '../../options/WrappingStrategy.js';
import { ARDCutIndexHeuristic } from './ARDCutIndexHeuristic.js';
import { GraphStats } from './GraphStats.js';
import type { ICutIndexCalculator } from './ICutIndexCalculator.js';
import { MSDCutIndexHeuristic } from './MSDCutIndexHeuristic.js';

function layer(graph: LGraph): Layer {
  const result = new Layer(graph);
  graph.getLayers().push(result);
  return result;
}

function node(graph: LGraph, layerOfNode: Layer): LNode {
  const result = new LNode(graph);
  result.setLayer(layerOfNode);
  return result;
}

function edge(source: LNode, target: LNode): void {
  const sourcePort = new LPort();
  sourcePort.setNode(source);
  const targetPort = new LPort();
  targetPort.setNode(target);
  const lEdge = new LEdge();
  lEdge.setSource(sourcePort);
  lEdge.setTarget(targetPort);
}

/** A path `n0 -> n1 -> n2 -> n3 -> n4` with one node per layer: every cut but the first is allowed. */
function pathGraph(): LGraph {
  const graph = new LGraph();
  let previous = node(graph, layer(graph));
  for (let i = 1; i < 5; i++) {
    const next = node(graph, layer(graph));
    edge(previous, next);
    previous = next;
  }
  return graph;
}

/**
 * `a -> b, a -> c, b -> d, c -> d, d -> e, e -> f` in the layers `[a] [b, c] [d] [e] [f]`: the edges into layers 1 and 2
 * have different sources or targets, so only cuts before layers 3 and 4 are allowed.
 */
function diamondGraph(): LGraph {
  const graph = new LGraph();
  const a = node(graph, layer(graph));
  const layer1 = layer(graph);
  const b = node(graph, layer1);
  const c = node(graph, layer1);
  const d = node(graph, layer(graph));
  const e = node(graph, layer(graph));
  const f = node(graph, layer(graph));
  edge(a, b);
  edge(a, c);
  edge(b, d);
  edge(c, d);
  edge(d, e);
  edge(e, f);
  return graph;
}

/** A sized graph with branches at cut indexes 1, 2, and 3. */
function sizedBranchingGraph(strategy: WrappingStrategy): LGraph {
  const graph = new LGraph();
  const a = node(graph, layer(graph));
  const layer1 = layer(graph);
  const b = node(graph, layer1);
  const c = node(graph, layer1);
  const d = node(graph, layer(graph));
  const layer3 = layer(graph);
  const e = node(graph, layer3);
  const f = node(graph, layer3);
  const g = node(graph, layer(graph));
  edge(a, b);
  edge(a, c);
  edge(b, d);
  edge(c, d);
  edge(d, e);
  edge(d, f);
  edge(e, g);
  edge(f, g);

  graph.setProperty(LayeredOptions.WRAPPING_STRATEGY, strategy);
  graph.setProperty(LayeredOptions.ASPECT_RATIO, 1.0);
  graph.getLayers().forEach((graphLayer, i) => {
    for (const lNode of graphLayer.getNodes()) {
      lNode.getSize().x = i < 2 || i === 4 ? 10 : 30;
      lNode.getSize().y = 10;
    }
  });
  return graph;
}

/**
 * Lays out a path of six nodes with `SINGLE_EDGE` wrapping and a manual cut before the fourth node, with the given
 * forbidden indices if they are not `null`.
 */
function layoutWrappedPath(forbiddenIndices: number[] | null): ElkNode {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
  graph.setProperty(LayeredOptions.WRAPPING_STRATEGY, WrappingStrategy.SINGLE_EDGE);
  graph.setProperty(LayeredOptions.WRAPPING_CUTTING_STRATEGY, CuttingStrategy.MANUAL);
  graph.setProperty(LayeredOptions.WRAPPING_CUTTING_CUTS, [3]);
  if (forbiddenIndices !== null) {
    graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, forbiddenIndices);
  }

  let previous: ElkNode | null = null;
  for (let i = 0; i < 6; i++) {
    const elkNode = ElkGraphUtil.createNode(graph);
    elkNode.setDimensions(30, 30);
    if (previous !== null) {
      ElkGraphUtil.createSimpleEdge(previous, elkNode);
    }
    previous = elkNode;
  }

  new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
  return graph;
}

/** Lays out a path with a real edge label and wrapping cut validation disabled. */
function layoutLabeledPath(
  wrappingStrategy: WrappingStrategy,
  cuttingStrategy: CuttingStrategy,
  improveCuts: boolean,
): ElkNode {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
  graph.setProperty(LayeredOptions.WRAPPING_STRATEGY, wrappingStrategy);
  graph.setProperty(LayeredOptions.WRAPPING_CUTTING_STRATEGY, cuttingStrategy);
  graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_STRATEGY, ValidifyStrategy.NO);
  graph.setProperty(LayeredOptions.WRAPPING_MULTI_EDGE_IMPROVE_CUTS, improveCuts);
  graph.setProperty(LayeredOptions.WRAPPING_CUTTING_CUTS, [3, 5]);

  let previous: ElkNode | null = null;
  for (let i = 0; i < 8; i++) {
    const elkNode = ElkGraphUtil.createNode(graph);
    elkNode.setDimensions(30, 30);
    if (previous !== null) {
      const elkEdge = ElkGraphUtil.createSimpleEdge(previous, elkNode);
      if (i === 3) {
        const label = ElkGraphUtil.createLabel(elkEdge);
        label.setText('edge label');
        label.setDimensions(24, 12);
      }
    }
    previous = elkNode;
  }

  new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
  return graph;
}

/** Whether the fourth node of a path laid out by `layoutWrappedPath` starts a new chunk. */
function isWrappedBeforeFourthNode(graph: ElkNode): boolean {
  const third = graph.getChildren().get(2);
  const fourth = graph.getChildren().get(3);
  return fourth.getX() < third.getX() && fourth.getY() > third.getY();
}

function assertBranchedCutByStrategy(heuristic: ICutIndexCalculator): void {
  const multiEdgeGraph = sizedBranchingGraph(WrappingStrategy.MULTI_EDGE);
  const multiEdgeCuts = heuristic.getCutIndexes(multiEdgeGraph, new GraphStats(multiEdgeGraph));
  expect(multiEdgeCuts, 'The heuristic should retain a valid multi-edge cut after a branch').toContain(3);

  const singleEdgeGraph = sizedBranchingGraph(WrappingStrategy.SINGLE_EDGE);
  const singleEdgeCuts = heuristic.getCutIndexes(singleEdgeGraph, new GraphStats(singleEdgeGraph));
  expect(singleEdgeCuts, 'The heuristic must keep the single-edge topology restriction').not.toContain(2);
  expect(singleEdgeCuts, 'The heuristic must keep the single-edge topology restriction').not.toContain(3);
}

describe('GraphStatsTest', () => {
  beforeAll(() => {
    registerLayered();
  });

  it('testCutsAllowedWithoutForbiddenIndices', () => {
    expect(new GraphStats(pathGraph()).getCutsAllowed()).toEqual([false, true, true, true, true]);
    expect(new GraphStats(diamondGraph()).getCutsAllowed()).toEqual([false, false, false, true, true]);
  });

  it('testForbiddenIndicesForbidOnlyTheListedCuts', () => {
    const graph = pathGraph();
    graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, [2, 4]);
    expect(new GraphStats(graph).getCutsAllowed()).toEqual([false, true, false, true, false]);
  });

  it('testForbiddenIndicesKeepCutsForbiddenByTheGraph', () => {
    const graph = diamondGraph();
    graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, [3]);
    expect(new GraphStats(graph).getCutsAllowed()).toEqual([false, false, false, false, true]);
  });

  it('testForbiddenIndicesOutsideTheLayeringAreIgnored', () => {
    const graph = pathGraph();
    graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, [-1, 0, 5]);
    expect(new GraphStats(graph).getCutsAllowed()).toEqual([false, true, true, true, true]);
  });

  it('testMultiEdgeCutsAvoidLabelDummyLayers', () => {
    const graph = pathGraph();
    const labelDummy = node(graph, graph.getLayers()[2]!);
    labelDummy.setType(NodeType.LABEL);
    const stats = new GraphStats(graph);

    expect(stats.isCutAllowedForMultiEdge(1)).toBe(true);
    expect(stats.isCutAllowedForMultiEdge(2)).toBe(false);
    expect(stats.isCutAllowedForMultiEdge(3)).toBe(false);
    expect(stats.isCutAllowedForMultiEdge(4)).toBe(true);
  });

  it('testArdAllowsBranchedCutOnlyForMultiEdgeWrapping', () => {
    assertBranchedCutByStrategy(new ARDCutIndexHeuristic());
  });

  it('testMsdAllowsBranchedCutOnlyForMultiEdgeWrapping', () => {
    assertBranchedCutByStrategy(new MSDCutIndexHeuristic());
  });

  // The two Java tests assert only that the layout does not throw; the node count makes the port's assertion explicit.
  it('testSingleEdgeWrappingWithActualEdgeLabelAndValidationDisabled', () => {
    const graph = layoutLabeledPath(WrappingStrategy.SINGLE_EDGE, CuttingStrategy.ARD, false);
    expect(graph.getChildren().size()).toBe(8);
  });

  it('testMultiEdgeWrappingWithActualEdgeLabelAndCutImprovement', () => {
    const graph = layoutLabeledPath(WrappingStrategy.MULTI_EDGE, CuttingStrategy.MANUAL, true);
    expect(graph.getChildren().size()).toBe(8);
  });

  it('testManualCutWithoutForbiddenIndices', () => {
    expect(isWrappedBeforeFourthNode(layoutWrappedPath(null))).toBe(true);
  });

  it('testManualCutAllowedNextToForbiddenIndex', () => {
    expect(isWrappedBeforeFourthNode(layoutWrappedPath([1]))).toBe(true);
  });

  it('testManualCutAtForbiddenIndexIsMoved', () => {
    // The greedy validify strategy moves the cut to the next allowed index
    const graph = layoutWrappedPath([3]);
    expect(isWrappedBeforeFourthNode(graph)).toBe(false);
    const fourth = graph.getChildren().get(3);
    const fifth = graph.getChildren().get(4);
    expect(fifth.getX() < fourth.getX() && fifth.getY() > fourth.getY()).toBe(true);
  });
});
