// SPDX-License-Identifier: EPL-2.0
// Sanity checks of the radial builders the option-recursion proofs share (mission tree-option-recursions, code review):
// each builder makes the shape its documentation states.
import { describe, expect, it } from 'vitest';
import { KVector } from '../../src/core/math/KVector.js';
import { CoreOptions } from '../../src/core/options/CoreOptions.js';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import { ElkGraphUtil } from '../../src/graph/util/ElkGraphUtil.js';
import { InternalProperties } from '../../src/alg/radial/InternalProperties.js';
import { AnnulusWedgeCriteria } from '../../src/alg/radial/options/AnnulusWedgeCriteria.js';
import { RadialOptions } from '../../src/alg/radial/options/RadialOptions.js';
import { RadialTranslationStrategy } from '../../src/alg/radial/options/RadialTranslationStrategy.js';
import { SortingStrategy } from '../../src/alg/radial/options/SortingStrategy.js';
import {
  bitsOf,
  buildPath,
  buildPositionedCaterpillar,
  buildPositionedGraph,
  buildSpecTree,
  buildSuccessorCycle,
  type RadialSetup,
} from './radial-tree-fixtures.js';
import type { TreeSpec } from './spore-tree-fixtures.js';

const SPEC: TreeSpec = {
  shape: 'star',
  rects: [
    [17, 13, 10, 20],
    [34, 26, 30, 10],
    [51, 39, 20, 20],
  ],
  parents: [0, 0],
};

const SETUP: RadialSetup = { sorter: SortingStrategy.POLAR_COORDINATE, radius: 25, spacing: 7, step: 3 };

/** The targets of a node's outgoing edges, in edge order. */
const targetsOf = (node: ElkNode): (ElkNode | null)[] =>
  [...ElkGraphUtil.allOutgoingEdges(node)].map((edge) => ElkGraphUtil.connectableShapeToNode(edge.getTargets().get(0)));

describe('buildSpecTree', () => {
  it('places every node at (x - 50, y - 50) with a matching position and a size grown by x / 17 and y / 13', () => {
    const { graph, nodes } = buildSpecTree(SPEC);
    expect(graph.getChildren().size()).toBe(3);
    expect(nodes.map((n) => [n.getX(), n.getY(), n.getWidth(), n.getHeight()])).toEqual([
      [-33, -37, 11, 21],
      [-16, -24, 32, 12],
      [1, -11, 23, 23],
    ]);
    expect(nodes.map((n) => n.getProperty(CoreOptions.POSITION))).toEqual([
      new KVector(-33, -37),
      new KVector(-16, -24),
      new KVector(1, -11),
    ]);
    expect(targetsOf(nodes[0]!)).toEqual([nodes[1], nodes[2]]);
  });
});

describe('buildPositionedGraph', () => {
  it('sets the root and the options of the setup, and positions the tree deterministically', () => {
    const { graph, nodes } = buildPositionedGraph(SPEC, SETUP);
    expect(graph.getProperty(InternalProperties.ROOT_NODE)).toBe(nodes[0]);
    expect(graph.getProperty(RadialOptions.RADIUS)).toBe(25);
    expect(graph.getProperty(RadialOptions.SORTER)).toBe(SortingStrategy.POLAR_COORDINATE);
    expect(graph.getProperty(RadialOptions.WEDGE_CRITERIA)).toBe(AnnulusWedgeCriteria.NODE_SIZE);
    expect(graph.getProperty(RadialOptions.OPTIMIZATION_CRITERIA)).toBe(RadialTranslationStrategy.NONE);
    expect(graph.getProperty(RadialOptions.COMPACTION_STEP_SIZE)).toBe(3);
    expect(graph.getProperty(CoreOptions.SPACING_NODE_NODE)).toBe(7);
    expect(bitsOf(nodes)).not.toEqual(bitsOf(buildSpecTree(SPEC).nodes));
    expect(bitsOf(nodes)).toEqual(bitsOf(buildPositionedGraph(SPEC, SETUP).nodes));
  });
});

describe('buildPath', () => {
  it('chains 10 x 10 nodes on the diagonal', () => {
    const nodes = buildPath(4, 6);
    expect(nodes.map((n) => [n.getX(), n.getY(), n.getWidth(), n.getHeight()])).toEqual([
      [0, 0, 10, 10],
      [6, 6, 10, 10],
      [12, 12, 10, 10],
      [18, 18, 10, 10],
    ]);
    expect(nodes.map(targetsOf)).toEqual([[nodes[1]], [nodes[2]], [nodes[3]], []]);
  });
});

describe('buildPositionedCaterpillar', () => {
  it('puts spine node i at (20i, 0) and its leaf at (20i, 20), the leaf edge first', () => {
    const { spineNodes, leaves } = buildPositionedCaterpillar(3);
    expect(spineNodes.map((n) => [n.getX(), n.getY()])).toEqual([
      [0, 0],
      [20, 0],
      [40, 0],
    ]);
    expect(leaves.map((n) => n.getProperty(CoreOptions.POSITION))).toEqual([
      new KVector(0, 20),
      new KVector(20, 20),
      new KVector(40, 20),
    ]);
    expect(spineNodes.map(targetsOf)).toEqual([[leaves[0], spineNodes[1]], [leaves[1], spineNodes[2]], [leaves[2]]]);
  });
});

describe('buildSuccessorCycle', () => {
  it('builds r → a → b → a over overlapping 10 x 10 nodes, with no edge into r', () => {
    const { graph, r, a, b } = buildSuccessorCycle();
    expect(graph.getChildren().size()).toBe(3);
    expect([r, a, b].map((n) => [n.getX(), n.getY(), n.getWidth()])).toEqual([
      [0, 0, 10],
      [3, 3, 10],
      [6, 6, 10],
    ]);
    expect([r, a, b].map(targetsOf)).toEqual([[a], [b], [a]]);
    expect(r.getIncomingEdges().size()).toBe(0);
  });
});
