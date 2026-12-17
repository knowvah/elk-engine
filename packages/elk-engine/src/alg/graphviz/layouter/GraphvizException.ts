// SPDX-License-Identifier: EPL-2.0
import { RuntimeException } from '../../../java/lang/RuntimeException.js';

/**
 * Represents errors that occurs while calling the Graphviz command-line tool for automatic layout.
 *
 * The two Java constructors `(String)` and `(String, Throwable)` are told apart by argument count (translation-rules
 * 6.5), so `(message, null)` keeps a `null` cause as Java's `getCause()` does. `serialVersionUID` is dropped. The
 * Javadoc's doubled period ("layout..") is upstream prose, not reproduced.
 *
 * @author msp
 * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/GraphvizException.java
 */
export class GraphvizException extends RuntimeException {
  /** Create a Graphviz exception with a message. */
  constructor(message: string);
  /** Create a Graphviz exception with a message and a cause. */
  constructor(message: string, cause: unknown);
  constructor(...args: [string] | [string, unknown]) {
    super(args[0], args.length === 2 ? { cause: args[1] } : undefined);
    this.name = 'GraphvizException';
  }
}
