// SPDX-License-Identifier: EPL-2.0
// The `Integer` unboxings of InteractiveLayeredGraphVisitor on a choice constraint whose value is null (mission
// forster-null-barycenter, T2, issue #117). An `.elkt` `key: null` leaves the key in the property map with a null value,
// so `hasProperty` is true and `getProperty` answers the null default. Expected values come from a JVM probe on the
// oracle jars (`8bca22f4` + patches 0001-0004, JDK 21.0.1, the same output without and with `-ea`;
// `plans/forster-null-barycenter/decision-journal.md`, T2 `evidence` rows): the graph text is parsed and
// `new InteractiveLayeredGraphVisitor().visit(root)` is called. A `NullPointerException` is a `TypeError` in the port
// (elkgraph-model D10).
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../test/helpers/layered-framework-replay.js';
import { withAssertions } from '../../../test/helpers/with-assertions.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphText } from '../../graph/text/ElkGraphText.js';
import { InteractiveLayeredGraphVisitor } from './InteractiveLayeredGraphVisitor.js';
import { LayeredOptions } from './options/LayeredOptions.js';

beforeAll(() => {
  registerLayered();
});

const JVM_MESSAGE =
  'Cannot invoke "java.lang.Integer.intValue()" because the return value of ' +
  '"org.eclipse.elk.graph.ElkNode.getProperty(org.eclipse.elk.graph.properties.IProperty)" is null';

function rootOf(text: string): ElkNode {
  const { root, errors } = ElkGraphText.load(text);
  if (root === null || errors.length > 0) {
    throw new Error(`cannot load the graph: ${errors[0]?.message ?? 'no root'}`);
  }
  return root;
}

function errorOf(step: () => unknown): unknown {
  try {
    step();
  } catch (error) {
    return error;
  }
  throw new Error('expected an error, but the step returned');
}

/** `[site, graph]`: the Java line that unboxes, and the graph the probe ran. */
const NULL_CHOICES = [
  [
    'InteractiveLayeredGraphVisitor.java:225, the layer choice of a node with a relative constraint',
    'node a { layering.layerChoiceConstraint: null crossingMinimization.inLayerPredOf: "b" }\nnode b',
  ],
  [
    'InteractiveLayeredGraphVisitor.java:322-323, the comparator of the layer choices',
    'node a { layering.layerChoiceConstraint: null }\nnode b { layering.layerChoiceConstraint: 1 }',
  ],
  [
    'InteractiveLayeredGraphVisitor.java:334, the layer choice of the only node with one',
    'node a { layering.layerChoiceConstraint: null }',
  ],
  [
    'InteractiveLayeredGraphVisitor.java:575, the position choice of the target of inLayerPredOf',
    'node n { layering.layerId: 0 crossingMinimization.inLayerPredOf: "t" crossingMinimization.inLayerSuccOf: "s" }\n' +
      'node t { crossingMinimization.positionChoiceConstraint: null }\nnode s',
  ],
  [
    'InteractiveLayeredGraphVisitor.java:622, the position choice of the target of inLayerSuccOf',
    'node n { crossingMinimization.inLayerSuccOf: "t" }\nnode t { crossingMinimization.positionChoiceConstraint: null }',
  ],
  [
    'InteractiveLayeredGraphVisitor.java:642, the position choice of the only node with one',
    'node a { crossingMinimization.positionChoiceConstraint: null }',
  ],
] as const;

describe('InteractiveLayeredGraphVisitor: a null choice constraint (issue #117)', () => {
  it('reads a `key: null` of the graph text as a key that is present with the null default', () => {
    const [a] = rootOf('node a { layering.layerChoiceConstraint: null }').getChildren();
    expect(a!.hasProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)).toBe(true);
    expect(a!.getProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)).toBeNull();
  });

  describe.each([
    ['without -ea', false],
    ['under -ea', true],
  ] as const)('%s', (_mode, assertions) => {
    it.each(NULL_CHOICES)('throws the unboxing NullPointerException of %s', (_site, text) => {
      const root = rootOf(text);
      const thrown = errorOf(() => withAssertions(assertions, () => new InteractiveLayeredGraphVisitor().visit(root)));
      expect(thrown).toBeInstanceOf(TypeError);
      expect((thrown as TypeError).message).toBe(JVM_MESSAGE);
    });
  });

  it('leaves non-null choices alone: the layer and position ids of the control graph', () => {
    const root = rootOf(
      'node a { layering.layerChoiceConstraint: 1 crossingMinimization.positionChoiceConstraint: 0 }\nnode b',
    );
    new InteractiveLayeredGraphVisitor().visit(root);
    expect(
      [...root.getChildren()].map((node) => [
        node.getIdentifier(),
        node.getProperty(LayeredOptions.LAYERING_LAYER_ID),
        node.getProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_ID),
      ]),
    ).toEqual([
      ['a', -1, -1],
      ['b', 0, -1],
    ]);
  });
});
