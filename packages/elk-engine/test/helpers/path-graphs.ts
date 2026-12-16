// SPDX-License-Identifier: EPL-2.0
// Path graphs for the depth-limit tests of the layered cycle breakers and layerers (mission stack-depth-ruling, code
// review): the shapes come from `tarjan-graphs.ts`, under names that do not tie those tests to `Tarjan`.
import { type BuiltTarjanGraph, buildTarjanGraph, chainSpec } from './tarjan-graphs.js';

/** A built path graph; `node.id` holds the node's index on the path. */
export type BuiltPathGraph = BuiltTarjanGraph;

/** The path n0 -> n1 -> ... -> n(nodeCount - 1), closed into a cycle by the edge n(nodeCount - 1) -> n0 when `closed`. */
export function buildPathGraph(nodeCount: number, closed = false): BuiltPathGraph {
  return buildTarjanGraph(chainSpec(nodeCount, closed));
}

/** The reversed path n(nodeCount - 1) -> ... -> n1 -> n0: edge i runs from n(i + 1) to n(i). */
export function buildReversedPathGraph(nodeCount: number): BuiltPathGraph {
  const edges: [number, number][] = [];
  for (let i = 0; i + 1 < nodeCount; i++) {
    edges.push([i + 1, i]);
  }
  return buildTarjanGraph({ nodeCount, edges, reversed: [] });
}
