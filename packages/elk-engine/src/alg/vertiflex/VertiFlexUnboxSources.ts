// SPDX-License-Identifier: EPL-2.0
import { PROPERTY_RETURN_VALUE } from '../../java/lang/Unbox.js';

/**
 * The null expressions that more than one unboxing site of `alg.vertiflex` names, as the JVM's NullPointerException
 * words them. Port-local, like `alg/layered/LayeredUnboxSources.ts`: the Java has no such class. A text that one site
 * uses stays at that site.
 */

/** `ElkNode.getProperty(IProperty)`, the null expression of each vertical constraint that VertiFlex unboxes. */
export const ELK_NODE_PROPERTY = PROPERTY_RETURN_VALUE('org.eclipse.elk.graph.ElkNode');
