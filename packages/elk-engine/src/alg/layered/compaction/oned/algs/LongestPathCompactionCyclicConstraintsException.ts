// SPDX-License-Identifier: EPL-2.0
import { IllegalStateException } from '../../../../../java/lang/IllegalStateException.js';

/**
 * The group constraints cannot be processed by the sink traversal. Java's nested class
 * `LongestPathCompaction.CyclicConstraintsException`, split into its own file.
 *
 * @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/oned/algs/LongestPathCompaction.java
 */
export class LongestPathCompactionCyclicConstraintsException extends IllegalStateException {
  constructor() {
    super('Cycle in one-dimensional compaction constraints.');
    this.name = 'CyclicConstraintsException';
  }
}
