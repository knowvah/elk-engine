// SPDX-License-Identifier: EPL-2.0
import { DirectionCongruency } from '../../src/alg/layered/options/DirectionCongruency.js';
import { Direction } from '../../src/core/options/Direction.js';
import { HierarchyHandling } from '../../src/core/options/HierarchyHandling.js';

/** One parameter row: direction, direction congruency, hierarchy handling. */
export type CompoundNodeConfiguration = [Direction, DirectionCongruency, HierarchyHandling];

/**
 * `CompoundNodeMinimumSizeTest.configurations()`, which NodeLabelOrderTest uses too: every direction with every
 * congruency and both hierarchy handlings, in the Java's order.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/CompoundNodeMinimumSizeTest.java
 */
export function configurations(): CompoundNodeConfiguration[] {
  const result: CompoundNodeConfiguration[] = [];
  for (const direction of [Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP]) {
    for (const congruency of DirectionCongruency.values()) {
      for (const hierarchy of [HierarchyHandling.INCLUDE_CHILDREN, HierarchyHandling.SEPARATE_CHILDREN]) {
        result.push([direction, congruency, hierarchy]);
      }
    }
  }
  return result;
}
