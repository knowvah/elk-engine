// SPDX-License-Identifier: EPL-2.0
import { PROPERTY_RETURN_VALUE } from '../../java/lang/Unbox.js';

/**
 * The null expressions that more than one unboxing site of `alg.layered` names, as the JVM's NullPointerException words
 * them. Port-local: the Java has no such class, HotSpot builds the text from the byte code. A text that one site uses
 * stays at that site.
 */

/** `LGraph.getProperty(IProperty)`. */
export const LGRAPH_PROPERTY = PROPERTY_RETURN_VALUE('org.eclipse.elk.alg.layered.graph.LGraph');

/** `LNode.getProperty(IProperty)`. */
export const LNODE_PROPERTY = PROPERTY_RETURN_VALUE('org.eclipse.elk.alg.layered.graph.LNode');

/** `Iterator.next()`, of the cut lists of the graph wrapping. */
export const ITERATOR_NEXT = 'the return value of "java.util.Iterator.next()"';
