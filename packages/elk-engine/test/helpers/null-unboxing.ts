// SPDX-License-Identifier: EPL-2.0
import type { NodeContext } from '../../src/alg/common/nodespacing/internal/NodeContext.js';
import { CoreOptions } from '../../src/core/options/CoreOptions.js';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import type { IProperty } from '../../src/graph/properties/IProperty.js';
import { ElkGraphText } from '../../src/graph/text/ElkGraphText.js';

/** The unboxing methods a message names. */
export const INT_VALUE = 'java.lang.Integer.intValue()';
export const DOUBLE_VALUE = 'java.lang.Double.doubleValue()';
export const BOOLEAN_VALUE = 'java.lang.Boolean.booleanValue()';

/** The declaring types whose `getProperty` a message names. */
export const LGRAPH = 'org.eclipse.elk.alg.layered.graph.LGraph';
export const LNODE = 'org.eclipse.elk.alg.layered.graph.LNode';
export const ELK_NODE = 'org.eclipse.elk.graph.ElkNode';
export const PORT_ADAPTER = 'org.eclipse.elk.core.util.adapters.GraphAdapters$PortAdapter';
export const PROPERTY_HOLDER = 'org.eclipse.elk.graph.properties.IPropertyHolder';

/**
 * The JVM's message for unboxing a null `<holder>.getProperty(IProperty)` with `method`. Written out here on purpose, not
 * taken from `src/java/lang/Unbox.ts`: it is the expected value of the tests.
 */
export const nullPropertyMessage = (method: string, holder: string): string =>
  nullBoxMessage(method, `the return value of "${holder}.getProperty(org.eclipse.elk.graph.properties.IProperty)"`);

/** The JVM's message for unboxing the null that `source` names, such as `"this.y[n.id]"` with its quotes. */
export const nullBoxMessage = (method: string, source: string): string =>
  `Cannot invoke "${method}" because ${source} is null`;

/** The `source` of a missing key of a `java.util.Map`. */
export const MAP_GET = 'the return value of "java.util.Map.get(Object)"';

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

/**
 * Makes each port of `context` answer for `PORT_BORDER_OFFSET` as the `LGraphAdapters` port does for
 * `^port.borderOffset: null`: the key is there and its value is null. `ElkGraphAdapters`, which the fixtures use,
 * answers with the default 0.0 instead. It replaces two methods of the ports in place and returns the same context, so
 * give it a context of its own.
 */
export function withNullBorderOffsets(context: NodeContext): NodeContext {
  for (const { port } of context.portContexts.values()) {
    const hasProperty = port.hasProperty.bind(port);
    const getProperty = port.getProperty.bind(port);
    port.hasProperty = (property) => property === CoreOptions.PORT_BORDER_OFFSET || hasProperty(property);
    port.getProperty = <T>(property: IProperty<T>): T =>
      (property as IProperty<unknown>) === CoreOptions.PORT_BORDER_OFFSET ? (null as T) : getProperty(property);
  }
  return context;
}
