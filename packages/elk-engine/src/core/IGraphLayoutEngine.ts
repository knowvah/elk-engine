// SPDX-License-Identifier: EPL-2.0
import type { ElkNode } from '../graph/ElkNode.js';
import type { IElkProgressMonitor } from './util/IElkProgressMonitor.js';

/**
 * A graph layout engine is able to perform automatic layout on a graph or parts of it.
 *
 * @author swe
 * @see org.eclipse.elk.core/src/org/eclipse/elk/core/IGraphLayoutEngine.java
 */
export interface IGraphLayoutEngine {
  /**
   * Performs layout on the given layout graph.
   *
   * @param layoutGraph the top-level node of the graph to be laid out
   * @param progressMonitor monitor to which progress of the layout algorithms is reported
   * @throws UnsupportedGraphException if the given graph is not supported by this algorithm
   * @throws UnsupportedConfigurationException if the layout configuration included in the graph is
   *     inconsistent or incompatible
   * @throws RangeError in three known cases ([details](https://elk-engine.knowvah.com/conformance#port-range-errors)).
   *     A `randomSeed` set with `setProperty` that is not a safe integer ("Random seed 1.5 is not a safe integer"): Java
   *     cannot hold one, because the option is an `Integer`; set an integer. A graph too deep for the stack ("Maximum
   *     call stack size exceeded"), where Java throws `StackOverflowError`: shorten its longest path or nest fewer
   *     levels. Firefox reports a stack that it exhausts itself as an `InternalError` instead. And `NETWORK_SIMPLEX`
   *     node placement with port offsets above about 2^31 ("Invalid typed array length"), where Java throws
   *     `NegativeArraySizeException`: use smaller coordinates.
   */
  layout(layoutGraph: ElkNode, progressMonitor: IElkProgressMonitor): void;
}
