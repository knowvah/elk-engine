// SPDX-License-Identifier: EPL-2.0
// States in which VertiFlex unboxes a null vertical constraint (mission bundle-null-unboxing, issue #220). Expected
// values come from runs on the oracle jars (`8bca22f4` + patches 0001-0004, JDK 21.0.1, the same output without and
// with `-ea`): `plans/layered-null-unboxing/probes/Bundles.java` over `graphs-bundles/vf-*.elkt` for the layouts, and
// `plans/bundle-null-unboxing/probes/YPlacer.java` for the phase. A `NullPointerException` is a `TypeError` in the port
// (elkgraph-model D10).
import { beforeAll, describe, expect, it } from 'vitest';
import { DOUBLE_VALUE, ELK_NODE, errorOf, nullPropertyMessage, rootOf } from '../../../test/helpers/null-unboxing.js';
import { withAssertions } from '../../../test/helpers/with-assertions.js';
import { LayoutMetaDataService } from '../../core/data/LayoutMetaDataService.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { NullElkProgressMonitor } from '../../core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { InternalProperties } from './InternalProperties.js';
import { VertiFlexMetaDataProvider } from './options/VertiFlexMetaDataProvider.js';
import { NodeYPlacer } from './p1yplacement/NodeYPlacer.js';

beforeAll(() => {
  LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new VertiFlexMetaDataProvider());
});

const NULL_CONSTRAINT = nullPropertyMessage(DOUBLE_VALUE, ELK_NODE);

/** `vf-*.elkt`: the edge `r -> c` between two 30 x 30 nodes, each with the given vertical constraint. */
function tree(root?: number | null, child?: number | null): ElkNode {
  const node = (id: string, constraint?: number | null): string =>
    `node ${id} { layout [ size: 30, 30 ]` +
    `${constraint === undefined ? '' : `\n  org.eclipse.elk.vertiflex.verticalConstraint: ${String(constraint)}`}\n}`;
  return rootOf(`algorithm: org.eclipse.elk.vertiflex\n${node('r', root)}\n${node('c', child)}\nedge r -> c`);
}

function expectNullPointerException(step: () => unknown): void {
  const thrown = errorOf(step);
  expect(thrown).toBeInstanceOf(TypeError);
  expect((thrown as TypeError).message).toBe(NULL_CONSTRAINT);
}

describe('a vertical constraint whose value is null', () => {
  const layout = (graph: ElkNode, assertions = false): void =>
    withAssertions(assertions, () => new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor()));

  describe.each([
    ['without -ea', false],
    ['under -ea', true],
  ])('%s', (_mode, assertions) => {
    it('throws the NullPointerException of VertiFlexLayoutProvider.java:138 on the root of the tree', () => {
      const graph = tree(null);
      expectNullPointerException(() => layout(graph, assertions));
      // `NodeYPlacer.java:60` would give the same message, after `VertiFlexLayoutProvider.java:84-88` stored the order
      const ordered = graph.getChildren().toArray();
      expect(ordered.map((node) => node.hasProperty(InternalProperties.NODE_MODEL_ORDER))).toEqual([false, false]);
    });

    it('throws the NullPointerException of VertiFlexLayoutProvider.java:149 on a child', () => {
      expectNullPointerException(() => layout(tree(undefined, null), assertions));
    });
  });

  it('lays out the tree without constraints as the oracle does', () => {
    const graph = tree();
    layout(graph);
    expect([graph.getWidth(), graph.getHeight()]).toEqual([42, 142]);
  });
});

describe('NodeYPlacer.process called without the validity check of the layout provider', () => {
  /** Runs the phase on `graph`, both nodes at y -1 before; the y of the root and of the child after it. */
  function placedYs(graph: ElkNode, run: (step: () => void) => void): number[] {
    const [root, child] = graph.getChildren().toArray() as [ElkNode, ElkNode];
    root.setY(-1);
    child.setY(-1);
    graph.setProperty(InternalProperties.ROOT_NODE, root);
    run(() => new NodeYPlacer().process(graph, new NullElkProgressMonitor()));
    return [root.getY(), child.getY()];
  }

  // Code review: the graphs of these tables are built when the tests are collected, before `beforeAll` registers the
  // options; a value is parsed at the first read. Revisit if a row reads a property while it builds its graph, or if a
  // graph is used by two tests.
  it.each([
    ['root', tree(null), [-1, -1]],
    ['child', tree(undefined, null), [0, -1]],
  ])('throws the NullPointerException of NodeYPlacer.java:60 before it places the %s', (_name, graph, ys) => {
    expect(placedYs(graph, expectNullPointerException)).toEqual(ys);
  });

  it.each([
    ['no constraint', tree(), [0, 100]],
    ['a constraint on the root', tree(7), [7, 107]],
  ])('places both nodes with %s', (_name, graph, ys) => {
    expect(placedYs(graph, (step) => step())).toEqual(ys);
  });
});
