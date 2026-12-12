// SPDX-License-Identifier: EPL-2.0
import type { ElkNode } from '../../src/graph/ElkNode.js';
import { ElkGraphText } from '../../src/graph/text/ElkGraphText.js';

/** The unboxing methods a message names. */
export const INT_VALUE = 'java.lang.Integer.intValue()';
export const DOUBLE_VALUE = 'java.lang.Double.doubleValue()';
export const BOOLEAN_VALUE = 'java.lang.Boolean.booleanValue()';

/** The declaring types whose `getProperty` a message names. */
export const LGRAPH = 'org.eclipse.elk.alg.layered.graph.LGraph';
export const LNODE = 'org.eclipse.elk.alg.layered.graph.LNode';
export const ELK_NODE = 'org.eclipse.elk.graph.ElkNode';
export const PROPERTY_HOLDER = 'org.eclipse.elk.graph.properties.IPropertyHolder';

/**
 * The JVM's message for unboxing a null `<holder>.getProperty(IProperty)` with `method`. Written out here on purpose, not
 * taken from `src/java/lang/Unbox.ts`: it is the expected value of the tests.
 */
export const nullPropertyMessage = (method: string, holder: string): string =>
  `Cannot invoke "${method}" because the return value of ` +
  `"${holder}.getProperty(org.eclipse.elk.graph.properties.IProperty)" is null`;

/** The root of an ELK text graph; a syntax or linking error fails the test. */
export function rootOf(text: string): ElkNode {
  const { root, errors } = ElkGraphText.load(text);
  if (root === null || errors.length > 0) {
    throw new Error(`cannot load the graph: ${errors[0]?.message ?? 'no root'}`);
  }
  return root;
}

/** What `step` throws; a `step` that returns fails the test. */
export function errorOf(step: () => unknown): unknown {
  try {
    step();
  } catch (error) {
    return error;
  }
  throw new Error('expected an error, but the step returned');
}
