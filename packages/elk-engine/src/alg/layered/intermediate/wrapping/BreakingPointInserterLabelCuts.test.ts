// SPDX-License-Identifier: EPL-2.0
// `removeLabelAdjacentCuts` of BreakingPointInserter (BreakingPointInserter.java, eclipse-elk/elk#1245): with `MULTI_EDGE`, manual
// cuts, no improvement and no validation, it is the only step that drops a cut next to a label layer. Expected values are from
// the oracle (`6949e704`, patches 0001-0003), which lays out the same graph object.
import { beforeAll, describe, expect, it } from 'vitest';
import { LayoutMetaDataService } from '../../../../core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../../../core/options/CoreOptions.js';
import { RecursiveGraphLayoutEngine } from '../../../../core/RecursiveGraphLayoutEngine.js';
import { BasicProgressMonitor } from '../../../../core/util/BasicProgressMonitor.js';
import { ElkGraphUtil } from '../../../../graph/util/ElkGraphUtil.js';
import { CuttingStrategy } from '../../options/CuttingStrategy.js';
import { LayeredMetaDataProvider } from '../../options/LayeredMetaDataProvider.js';
import { LayeredOptions } from '../../options/LayeredOptions.js';
import { ValidifyStrategy } from '../../options/ValidifyStrategy.js';
import { WrappingStrategy } from '../../options/WrappingStrategy.js';

const PRECISION = 6;
const NODE_COUNT = 6;
const LABELED_EDGE = 1;

interface Layout {
  readonly size: readonly number[];
  readonly nodes: readonly (readonly number[])[];
}

/** Lays out a chain of six nodes whose second edge has a label (its layer is number 2) with the given manual cuts. */
function layoutWithCuts(cuts: number[]): Layout {
  const root = ElkGraphUtil.createGraph();
  root.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
  root.setProperty(LayeredOptions.WRAPPING_STRATEGY, WrappingStrategy.MULTI_EDGE);
  root.setProperty(LayeredOptions.WRAPPING_CUTTING_STRATEGY, CuttingStrategy.MANUAL);
  root.setProperty(LayeredOptions.WRAPPING_CUTTING_CUTS, cuts);
  root.setProperty(LayeredOptions.WRAPPING_MULTI_EDGE_IMPROVE_CUTS, false);
  root.setProperty(LayeredOptions.WRAPPING_VALIDIFY_STRATEGY, ValidifyStrategy.NO);
  const nodes = Array.from({ length: NODE_COUNT }, () => {
    const node = ElkGraphUtil.createNode(root);
    node.setDimensions(20, 20);
    return node;
  });
  for (let i = 0; i + 1 < NODE_COUNT; i++) {
    const edge = ElkGraphUtil.createSimpleEdge(nodes[i]!, nodes[i + 1]!);
    if (i === LABELED_EDGE) {
      ElkGraphUtil.createLabelWithText('x', edge).setDimensions(30, 10);
    }
  }
  new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
  return { size: [root.getWidth(), root.getHeight()], nodes: nodes.map((node) => [node.getX(), node.getY()]) };
}

function expectLayout(actual: Layout, size: readonly number[], nodes: readonly (readonly number[])[]): void {
  const close = (values: readonly number[]): unknown[] =>
    values.map((value) => expect.closeTo(value, PRECISION) as unknown);
  expect(actual).toEqual({ size: close(size), nodes: nodes.map(close) });
}

beforeAll(() => {
  LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new LayeredMetaDataProvider());
});

describe('BreakingPointInserter: cuts next to a label layer', () => {
  const unwrapped = [12, 52, 142, 182, 222, 262].map((x) => [x, 12]);

  it.each([[[2]], [[3]], [[2, 3]]])('inserts no breaking point for the cuts %j', (cuts) => {
    expectLayout(layoutWithCuts(cuts), [294, 48], unwrapped);
  });

  it.each([[[5]], [[2, 5]], [[3, 5]]])('keeps only cut 5 of the cuts %j', (cuts) => {
    const nodes = [...[42, 82, 172, 212].map((x) => [x, 15]), [42, 76], [82, 76]];
    expectLayout(layoutWithCuts(cuts), [274, 108], nodes);
  });
});
