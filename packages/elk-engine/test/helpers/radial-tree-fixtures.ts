// SPDX-License-Identifier: EPL-2.0
// Fixtures shared by the explicit-stack proofs of the radial phases (mission tree-recursion-depth, #67): the caterpillar tree
// of the depth cases and the raw-bit dump of node locations.
import { KVector } from '../../src/core/math/KVector.js';
import { CoreOptions } from '../../src/core/options/CoreOptions.js';
import { NullElkProgressMonitor } from '../../src/core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import { ElkGraphUtil } from '../../src/graph/util/ElkGraphUtil.js';
import { InternalProperties } from '../../src/alg/radial/InternalProperties.js';
import { AnnulusWedgeCriteria } from '../../src/alg/radial/options/AnnulusWedgeCriteria.js';
import { RadialOptions } from '../../src/alg/radial/options/RadialOptions.js';
import { RadialTranslationStrategy } from '../../src/alg/radial/options/RadialTranslationStrategy.js';
import type { SortingStrategy } from '../../src/alg/radial/options/SortingStrategy.js';
import { EadesRadial } from '../../src/alg/radial/p1position/EadesRadial.js';
import { doubleBits, type TreeSpec } from './spore-tree-fixtures.js';

/** A caterpillar: a spine of `spine` nodes, each with one leaf, every node 3 x 4. */
export function buildCaterpillar(spine: number): { spineNodes: ElkNode[]; leaves: ElkNode[] } {
  const graph = ElkGraphUtil.createGraph();
  const spineNodes: ElkNode[] = [];
  const leaves: ElkNode[] = [];
  for (let i = 0; i < spine; i++) {
    const node = ElkGraphUtil.createNode(graph);
    node.setDimensions(3, 4);
    const leaf = ElkGraphUtil.createNode(graph);
    leaf.setDimensions(3, 4);
    ElkGraphUtil.createSimpleEdge(node, leaf);
    if (i > 0) {
      ElkGraphUtil.createSimpleEdge(spineNodes[i - 1]!, node);
    }
    spineNodes.push(node);
    leaves.push(leaf);
  }
  return { spineNodes, leaves };
}

/** The raw bits of every node's location. */
export const bitsOf = (nodes: readonly ElkNode[]): string[] =>
  nodes.map((n) => `${doubleBits(n.getX())} ${doubleBits(n.getY())}`);

// Builders of the option recursions' proofs (mission tree-option-recursions, #166).

/** Every node of a spec tree with its location and `org.eclipse.elk.position` (both `(x - 50, y - 50)`), all quadrants. */
export function buildSpecTree(spec: TreeSpec): { graph: ElkNode; nodes: ElkNode[] } {
  const graph = ElkGraphUtil.createGraph();
  const nodes = spec.rects.map(([x, y, w, h]) => {
    const node = ElkGraphUtil.createNode(graph);
    node.setDimensions(w + x / 17, h + y / 13);
    node.setLocation(x - 50, y - 50);
    node.setProperty(CoreOptions.POSITION, new KVector(x - 50, y - 50));
    return node;
  });
  spec.parents.forEach((parent, i) => ElkGraphUtil.createSimpleEdge(nodes[parent]!, nodes[i + 1]!));
  return { graph, nodes };
}

/** The radial options a positioned spec tree is laid out with. */
export interface RadialSetup {
  readonly sorter: SortingStrategy;
  readonly radius: number;
  readonly spacing: number;
  readonly step: number;
}

/** A spec tree positioned by EadesRadial (node-size wedges, no optimizer) with the root and options of `setup` set. */
export function buildPositionedGraph(spec: TreeSpec, setup: RadialSetup): { graph: ElkNode; nodes: ElkNode[] } {
  const { graph, nodes } = buildSpecTree(spec);
  graph.setProperty(InternalProperties.ROOT_NODE, nodes[0]!);
  graph.setProperty(RadialOptions.RADIUS, setup.radius);
  graph.setProperty(RadialOptions.SORTER, setup.sorter);
  graph.setProperty(RadialOptions.WEDGE_CRITERIA, AnnulusWedgeCriteria.NODE_SIZE);
  graph.setProperty(RadialOptions.OPTIMIZATION_CRITERIA, RadialTranslationStrategy.NONE);
  graph.setProperty(RadialOptions.COMPACTION_STEP_SIZE, setup.step);
  graph.setProperty(CoreOptions.SPACING_NODE_NODE, setup.spacing);
  new EadesRadial().process(graph, new NullElkProgressMonitor());
  return { graph, nodes };
}

/**
 * A path of `length` nodes 10 x 10 on the diagonal, at `(spacing * i, spacing * i)`, the first one the root. On one horizontal
 * line two nodes never `overlap` (its tests on y are strict), so a contraction would never stop there.
 */
export function buildPath(length: number, spacing: number): ElkNode[] {
  const graph = ElkGraphUtil.createGraph();
  const nodes: ElkNode[] = [];
  for (let i = 0; i < length; i++) {
    const node = ElkGraphUtil.createNode(graph);
    node.setDimensions(10, 10);
    node.setLocation(spacing * i, spacing * i);
    if (i > 0) {
      ElkGraphUtil.createSimpleEdge(nodes[i - 1]!, node);
    }
    nodes.push(node);
  }
  return nodes;
}

/**
 * The `caterpillarpos` shape of the probes: spine node i at `(20i, 0)`, its leaf at `(20i, 20)`, both 10 x 10, location and
 * `org.eclipse.elk.position` alike; the leaf edge of a spine node is created before the edge to the next spine node.
 */
export function buildPositionedCaterpillar(spine: number): { spineNodes: ElkNode[]; leaves: ElkNode[] } {
  const graph = ElkGraphUtil.createGraph();
  const spineNodes: ElkNode[] = [];
  const leaves: ElkNode[] = [];
  const place = (x: number, y: number): ElkNode => {
    const node = ElkGraphUtil.createNode(graph);
    node.setDimensions(10, 10);
    node.setLocation(x, y);
    node.setProperty(CoreOptions.POSITION, new KVector(x, y));
    return node;
  };
  for (let i = 0; i < spine; i++) {
    const node = place(20 * i, 0);
    const leaf = place(20 * i, 20);
    ElkGraphUtil.createSimpleEdge(node, leaf);
    if (i > 0) {
      ElkGraphUtil.createSimpleEdge(spineNodes[i - 1]!, node);
    }
    spineNodes.push(node);
    leaves.push(leaf);
  }
  return { spineNodes, leaves };
}

/**
 * Root r, nodes a and b (10 x 10 at (0, 0), (3, 3), (6, 6): each overlaps the next) with edges r→a, a→b, b→a. It passes
 * `findRoot` (r has no incoming edge), but the successors of a level never run out: [a], [b], [a], ...
 */
export function buildSuccessorCycle(): { graph: ElkNode; r: ElkNode; a: ElkNode; b: ElkNode } {
  const graph = ElkGraphUtil.createGraph();
  const [r, a, b] = [0, 3, 6].map((xy) => {
    const node = ElkGraphUtil.createNode(graph);
    node.setDimensions(10, 10);
    node.setLocation(xy, xy);
    return node;
  }) as [ElkNode, ElkNode, ElkNode];
  ElkGraphUtil.createSimpleEdge(r, a);
  ElkGraphUtil.createSimpleEdge(a, b);
  ElkGraphUtil.createSimpleEdge(b, a);
  return { graph, r, a, b };
}
