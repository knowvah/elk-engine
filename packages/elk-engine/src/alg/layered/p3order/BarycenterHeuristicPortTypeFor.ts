// SPDX-License-Identifier: EPL-2.0
import { PortType } from '../options/PortType.js';

/**
 * The private Java method `BarycenterHeuristic.portTypeFor`, moved out of `BarycenterHeuristic` to keep that file under
 * the 500-line limit (mission stack-depth-ruling, D9); a function of its argument alone, so it is no method here.
 *
 * @see BarycenterHeuristic.java:383
 */
export function portTypeFor(direction: boolean): PortType {
  return direction ? PortType.OUTPUT : PortType.INPUT;
}
