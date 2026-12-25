// SPDX-License-Identifier: EPL-2.0
/*
 * Port of LookBackValidifyTest: `LOOK_BACK` validification must not select the -inf sentinel when a desired cut lies
 * before the first allowed cut, and must select the first unused allowed cut when the offset of an earlier cut moves a
 * target below it. The suite setup runs these tests with assertions enabled, as Tycho does.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/intermediate/wrapping/LookBackValidifyTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { assertEqualsWithin } from '../../../../../test/helpers/junit-delta.js';
import { registerLayered } from '../../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../../core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../../../core/options/CoreOptions.js';
import { NullElkProgressMonitor } from '../../../../core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../../graph/util/ElkGraphUtil.js';
import { CuttingStrategy } from '../../options/CuttingStrategy.js';
import { LayeredOptions } from '../../options/LayeredOptions.js';
import { ValidifyStrategy } from '../../options/ValidifyStrategy.js';
import { WrappingStrategy } from '../../options/WrappingStrategy.js';

const TOLERANCE = 1e-9;

function chain(graph: ElkNode, length: number): ElkNode[] {
  const nodes: ElkNode[] = [];
  for (let i = 0; i < length; i++) {
    nodes.push(ElkGraphUtil.createNode(graph));
    if (i > 0) {
      ElkGraphUtil.createSimpleEdge(nodes[i - 1]!, nodes[i]!);
    }
  }
  return nodes;
}

describe.each([[WrappingStrategy.SINGLE_EDGE], [WrappingStrategy.MULTI_EDGE]])(
  'LookBackValidifyTest (%s)',
  (strategy) => {
    beforeAll(() => {
      registerLayered();
    });

    /**
     * Two parallel paths of four nodes merge into a chain of nine. No cut is allowed while the paths run in parallel or
     * where they merge into `c0`, so the first allowed cut is the one before `c1`. The default MSD cut index heuristic
     * wants a cut before that, which must move to the first allowed cut. The graph is then wrapped into three rows: the
     * paths and `c0`, `c1` to `c5`, `c6` to `c8`.
     *
     *     algorithm: layered
     *     elk.layered.wrapping.strategy: SINGLE_EDGE
     *     elk.layered.wrapping.validify.strategy: LOOK_BACK
     *     node p0 ... node p3
     *     node q0 ... node q3
     *     node c0 ... node c8
     *     edge p0 -> p1  edge p1 -> p2  edge p2 -> p3
     *     edge q0 -> q1  edge q1 -> q2  edge q2 -> q3
     *     edge p3 -> c0  edge q3 -> c0
     *     edge c0 -> c1 ... edge c7 -> c8
     */
    it('testDesiredCutBeforeFirstAllowedCut', () => {
      const graph = ElkGraphUtil.createGraph();
      graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
      graph.setProperty(LayeredOptions.WRAPPING_STRATEGY, strategy);
      graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_STRATEGY, ValidifyStrategy.LOOK_BACK);

      const p = chain(graph, 4);
      const q = chain(graph, 4);
      const c = chain(graph, 9);
      ElkGraphUtil.createSimpleEdge(p[p.length - 1]!, c[0]!);
      ElkGraphUtil.createSimpleEdge(q[q.length - 1]!, c[0]!);

      new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

      const row2 = c[1]!.getY();
      const row3 = c[6]!.getY();
      expect(c[0]!.getY(), 'the second row lies below the first').toBeLessThan(row2);
      expect(row2, 'the third row lies below the second').toBeLessThan(row3);
      for (const node of p) {
        expect(node.getY(), 'p nodes are in the first row').toBeLessThan(row2);
      }
      for (const node of q) {
        expect(node.getY(), 'q nodes are in the first row').toBeLessThan(row2);
      }
      for (let i = 1; i <= 5; i++) {
        assertEqualsWithin(`c${i} is in the second row`, row2, c[i]!.getY(), TOLERANCE);
      }
      for (let i = 6; i < c.length; i++) {
        assertEqualsWithin(`c${i} is in the third row`, row3, c[i]!.getY(), TOLERANCE);
      }
    });

    /**
     * A chain of nine nodes with the desired cuts 1 and 2, of which only 4 and 8 are allowed. The first cut moves from
     * 1 to 4, which moves the target of the second to 5. That target lies below 8, the first allowed cut not yet used,
     * which must then be selected. The chain is wrapped into three rows: `c0` to `c3`, `c4` to `c7`, and `c8`. Cut
     * improvement is off, so that `MULTI_EDGE` keeps the validified cuts.
     *
     *     algorithm: layered
     *     elk.layered.wrapping.strategy: SINGLE_EDGE
     *     elk.layered.wrapping.cutting.strategy: MANUAL
     *     elk.layered.wrapping.cutting.cuts: "[1, 2]"
     *     elk.layered.wrapping.validify.strategy: LOOK_BACK
     *     elk.layered.wrapping.validify.forbiddenIndices: "[1, 2, 3, 5, 6, 7]"
     *     elk.layered.wrapping.multiEdge.improveCuts: false
     *     node c0 ... node c8
     *     edge c0 -> c1 ... edge c7 -> c8
     */
    it('testTargetBelowFirstUnusedCut', () => {
      const graph = ElkGraphUtil.createGraph();
      graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
      graph.setProperty(LayeredOptions.WRAPPING_STRATEGY, strategy);
      graph.setProperty(LayeredOptions.WRAPPING_CUTTING_STRATEGY, CuttingStrategy.MANUAL);
      graph.setProperty(LayeredOptions.WRAPPING_CUTTING_CUTS, [1, 2]);
      graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_STRATEGY, ValidifyStrategy.LOOK_BACK);
      graph.setProperty(LayeredOptions.WRAPPING_VALIDIFY_FORBIDDEN_INDICES, [1, 2, 3, 5, 6, 7]);
      graph.setProperty(LayeredOptions.WRAPPING_MULTI_EDGE_IMPROVE_CUTS, false);

      const c = chain(graph, 9);

      new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

      const row1 = c[0]!.getY();
      const row2 = c[4]!.getY();
      const row3 = c[8]!.getY();
      expect(row1, 'the second row lies below the first').toBeLessThan(row2);
      expect(row2, 'the third row lies below the second').toBeLessThan(row3);
      for (let i = 1; i < 4; i++) {
        assertEqualsWithin(`c${i} is in the first row`, row1, c[i]!.getY(), TOLERANCE);
      }
      for (let i = 5; i < 8; i++) {
        assertEqualsWithin(`c${i} is in the second row`, row2, c[i]!.getY(), TOLERANCE);
      }
    });
  },
);
