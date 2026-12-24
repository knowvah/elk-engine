// SPDX-License-Identifier: EPL-2.0
/*
 * Port of MrTreeEdgeEndRoutingTest: edge approaches, independently of node placement, in all four layout directions.
 * The JUnit `Parameterized` runner is `describe.each`; `initializeLayout()` is the explicit mrtree registration.
 *
 * @see org.eclipse.elk.alg.mrtree.test/src/org/eclipse/elk/alg/mrtree/test/MrTreeEdgeEndRoutingTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { assertEqualsWithin } from '../../../test/helpers/junit-delta.js';
import { registerMrTree } from '../../../test/helpers/mrtree-replay-state.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { ElkMath } from '../../core/math/ElkMath.js';
import { ElkRectangle } from '../../core/math/ElkRectangle.js';
import { KVector } from '../../core/math/KVector.js';
import { CoreOptions } from '../../core/options/CoreOptions.js';
import { Direction } from '../../core/options/Direction.js';
import { BasicProgressMonitor } from '../../core/util/BasicProgressMonitor.js';
import type { ElkConnectableShape } from '../../graph/ElkConnectableShape.js';
import type { ElkEdge } from '../../graph/ElkEdge.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { EdgeRoutingMode } from './options/EdgeRoutingMode.js';
import { MrTreeOptions } from './options/MrTreeOptions.js';
import { OrderWeighting } from './options/OrderWeighting.js';

const EPSILON = 0.0001;

/** direction, flowX, flowY */
const DIRECTIONS: [Direction, number, number][] = [
  [Direction.DOWN, 0, 1],
  [Direction.UP, 0, -1],
  [Direction.RIGHT, 1, 0],
  [Direction.LEFT, -1, 0],
];

/** width, height */
const CLEARANCE_TREE_SIZES = [
  [196, 76],
  [78, 41],
  [177, 164],
  [81, 198],
  [32, 91],
  [154, 73],
  [111, 148],
  [88, 17],
  [46, 128],
  [47, 51],
  [44, 94],
  [83, 153],
] as const;
const CLEARANCE_TREE_PARENTS = [-1, 0, 0, 2, 3, 0, 3, 4, 7, 5, 6, 0] as const;

/** JUnit's `assertEquals(expected, actual, EPSILON)`. */
function assertEquals(expected: number, actual: number, message = ''): void {
  assertEqualsWithin(message, expected, actual, EPSILON);
}

function layout(graph: ElkNode): void {
  new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
}

function points(edge: ElkEdge): KVector[] {
  const section = edge.getSections().get(0);
  const result = [new KVector(section.getStartX(), section.getStartY())];
  for (const bend of section.getBendPoints()) {
    result.push(new KVector(bend.getX(), bend.getY()));
  }
  result.push(new KVector(section.getEndX(), section.getEndY()));
  return result;
}

/** The segments of a route: each point with its successor. */
function segments(route: readonly KVector[]): [KVector, KVector][] {
  return route.slice(1).map((end, i) => [route[i]!, end]);
}

const first = (route: readonly KVector[]): KVector => route[0]!;
const last = (route: readonly KVector[]): KVector => route[route.length - 1]!;

function assertPointEquals(expected: KVector, actual: KVector): void {
  assertEquals(expected.x, actual.x);
  assertEquals(expected.y, actual.y);
}

function assertPlacementEquals(expected: ElkNode, actual: ElkNode): void {
  assertEquals(expected.getWidth(), actual.getWidth());
  assertEquals(expected.getHeight(), actual.getHeight());
  const actualChildren = [...actual.getChildren()];
  expect(actualChildren.length).toBe(expected.getChildren().size());
  [...expected.getChildren()].forEach((before, i) => {
    const after = actualChildren[i]!;
    assertEquals(before.getX(), after.getX());
    assertEquals(before.getY(), after.getY());
    assertEquals(before.getWidth(), after.getWidth());
    assertEquals(before.getHeight(), after.getHeight());
  });
}

function assertRoutesEqual(expected: ElkNode, actual: ElkNode): void {
  const actualEdges = [...actual.getContainedEdges()];
  expect(actualEdges.length).toBe(expected.getContainedEdges().size());
  [...expected.getContainedEdges()].forEach((expectedEdge, i) => {
    const before = points(expectedEdge);
    const after = points(actualEdges[i]!);
    expect(after.length).toBe(before.length);
    before.forEach((point, j) => assertPointEquals(point, after[j]!));
  });
}

function assertRoutesDoNotCross(route: readonly KVector[], other: readonly KVector[]): void {
  for (const [start, end] of segments(route)) {
    for (const [otherStart, otherEnd] of segments(other)) {
      expect(ElkMath.intersects(start, end, otherStart, otherEnd), 'Sibling branches cross').toBe(false);
    }
  }
}

function assertRouteAvoidsNode(route: readonly KVector[], node: ElkNode): void {
  const interior = new ElkRectangle(
    node.getX() + EPSILON,
    node.getY() + EPSILON,
    node.getWidth() - 2 * EPSILON,
    node.getHeight() - 2 * EPSILON,
  );
  for (const [start, end] of segments(route)) {
    expect(
      ElkMath.intersects(interior, start, end) || ElkMath.contains(interior, start, end),
      `Edge segment ${start.toString()} -> ${end.toString()} crosses an unrelated node`,
    ).toBe(false);
  }
}

function assertEdgesAvoidUnrelatedNodes(graph: ElkNode): void {
  for (const edge of graph.getContainedEdges()) {
    const incident = new Set<ElkConnectableShape>([...edge.getSources(), ...edge.getTargets()]);
    const route = points(edge);
    for (const node of graph.getChildren()) {
      if (!incident.has(node)) {
        assertRouteAvoidsNode(route, node);
      }
    }
  }
}

describe.each(DIRECTIONS)('MrTreeEdgeEndRoutingTest (%s)', (direction, flowX, flowY) => {
  beforeAll(() => {
    registerMrTree();
  });

  it('edgeEndsFollowLayoutDirection', () => {
    const graph = createTree(60, 20, EdgeRoutingMode.AVOID_OVERLAP, true);
    layout(graph);
    for (const edge of graph.getContainedEdges()) {
      const route = points(edge);
      assertSegment(route[0]!, route[1]!, 20);
      assertSegment(route[route.length - 2]!, last(route), 20);
    }
  });

  it('approachDoesNotChangePlacementOrAnchors', () => {
    const control = createTree(60, 0, EdgeRoutingMode.AVOID_OVERLAP, true);
    const graph = createTree(60, 20, EdgeRoutingMode.AVOID_OVERLAP, true);
    layout(control);
    layout(graph);
    assertPlacementEquals(control, graph);
    [...graph.getContainedEdges()].forEach((edge, i) => {
      const before = points(control.getContainedEdges().get(i));
      const after = points(edge);
      assertPointEquals(first(before), first(after));
      assertPointEquals(last(before), last(after));
    });
  });

  it('approachIsShortenedWhenSpaceIsInsufficient', () => {
    const graph = createTree(30, 20, EdgeRoutingMode.AVOID_OVERLAP, false);
    const control = createTree(30, 0, EdgeRoutingMode.AVOID_OVERLAP, false);
    layout(graph);
    layout(control);
    assertPlacementEquals(control, graph);
    for (const edge of graph.getContainedEdges()) {
      const route = points(edge);
      assertSegment(route[0]!, route[1]!, 20);
      assertSegment(route[route.length - 2]!, last(route), 10);
    }
  });

  it('repeatedLayoutsKeepPlacementAndRoutes', () => {
    const graph = createTree(60, 20, EdgeRoutingMode.AVOID_OVERLAP, true);
    const reference = createTree(60, 20, EdgeRoutingMode.AVOID_OVERLAP, true);
    layout(reference);
    for (let iteration = 0; iteration < 5; iteration++) {
      layout(graph);
      assertPlacementEquals(reference, graph);
      assertRoutesEqual(reference, graph);
    }
  });

  it('middleToMiddleIgnoresApproachLength', () => {
    const control = createTree(60, 0, EdgeRoutingMode.MIDDLE_TO_MIDDLE, true);
    const graph = createTree(60, 20, EdgeRoutingMode.MIDDLE_TO_MIDDLE, true);
    layout(control);
    layout(graph);
    assertPlacementEquals(control, graph);
    assertRoutesEqual(control, graph);
  });

  it('approachPreservesTargetLevelClearance', () => {
    const graph = createTargetLevelClearanceTree(20);
    const control = createTargetLevelClearanceTree(0);
    layout(graph);
    layout(control);
    assertPlacementEquals(control, graph);
    const route = points(graph.getContainedEdges().get(0));
    assertSegment(route[route.length - 2]!, last(route), 20);
    // Node 1 is inset from the front of its level; the diagonal must clear node 2.
    assertRouteAvoidsNode(route, graph.getChildren().get(2));
  });

  it('adjacentBranchesRemainSeparated', () => {
    for (const endLength of [20, 10]) {
      for (const startLength of [20, 10]) {
        assertClearanceTreeRouting(startLength, endLength);
      }
    }
  });

  it('clearanceDetourDoesNotReverseLayoutDirection', () => {
    const graph = createTargetLevelClearanceTree(20);
    graph.setProperty(CoreOptions.SPACING_NODE_NODE, 30);
    layout(graph);
    for (const edge of graph.getContainedEdges()) {
      for (const [start, end] of segments(points(edge))) {
        const distance = (end.x - start.x) * flowX + (end.y - start.y) * flowY;
        expect(distance, 'Clearance detour reverses the layout direction').toBeGreaterThanOrEqual(-EPSILON);
      }
    }
    assertEdgesAvoidUnrelatedNodes(graph);
  });

  function assertClearanceTreeRouting(startLength: number, endLength: number): void {
    const graph = createTargetLevelClearanceTree(endLength);
    const control = createTargetLevelClearanceTree(0);
    graph.setProperty(CoreOptions.SPACING_EDGE_NODE, startLength);
    control.setProperty(CoreOptions.SPACING_EDGE_NODE, startLength);
    layout(graph);
    layout(control);
    assertPlacementEquals(control, graph);
    [...graph.getContainedEdges()].forEach((edge, i) => {
      const route = points(edge);
      const before = points(control.getContainedEdges().get(i));
      assertPointEquals(first(before), first(route));
      assertPointEquals(last(before), last(route));
      assertSegment(route[route.length - 2]!, last(route), endLength);
    });
    const branches = [...graph.getChildren().get(0).getOutgoingEdges()].map(points);
    branches.forEach((route, i) => {
      assertSegment(route[0]!, route[1]!, startLength);
      for (const other of branches.slice(i + 1)) {
        assertRoutesDoNotCross(route, other);
      }
    });
    assertEdgesAvoidUnrelatedNodes(graph);
  }

  function createTargetLevelClearanceTree(endLength: number): ElkNode {
    const graph = createGraph(41, endLength, EdgeRoutingMode.AVOID_OVERLAP);
    const nodes = CLEARANCE_TREE_SIZES.map(([width, height]) => {
      const node = ElkGraphUtil.createNode(graph);
      // Transpose sizes so the horizontal cases exercise the same geometry.
      node.setDimensions(direction.isHorizontal() ? height : width, direction.isHorizontal() ? width : height);
      return node;
    });
    for (let i = 1; i < CLEARANCE_TREE_PARENTS.length; i++) {
      ElkGraphUtil.createSimpleEdge(nodes[CLEARANCE_TREE_PARENTS[i]!]!, nodes[i]!);
    }
    return graph;
  }

  function createTree(nodeGap: number, endLength: number, mode: EdgeRoutingMode, mixedSizes: boolean): ElkNode {
    const graph = createGraph(nodeGap, endLength, mode);
    const root = ElkGraphUtil.createNode(graph);
    root.setDimensions(150, 70);
    for (let index = 0; index < 4; index++) {
      const child = ElkGraphUtil.createNode(graph);
      child.setDimensions(mixedSizes && index === 0 ? 37 : 150, mixedSizes && index === 0 ? 57 : 70);
      ElkGraphUtil.createSimpleEdge(root, child);
    }
    return graph;
  }

  function createGraph(nodeGap: number, endLength: number, mode: EdgeRoutingMode): ElkNode {
    const graph = ElkGraphUtil.createGraph();
    graph.setProperty(CoreOptions.ALGORITHM, MrTreeOptions.ALGORITHM_ID);
    graph.setProperty(CoreOptions.DIRECTION, direction);
    graph.setProperty(CoreOptions.SPACING_NODE_NODE, nodeGap);
    graph.setProperty(CoreOptions.SPACING_EDGE_NODE, 20);
    graph.setProperty(MrTreeOptions.EDGE_END_TEXTURE_LENGTH, endLength);
    graph.setProperty(MrTreeOptions.EDGE_ROUTING_MODE, mode);
    graph.setProperty(MrTreeOptions.WEIGHTING, OrderWeighting.MODEL_ORDER);
    return graph;
  }

  function assertSegment(start: KVector, end: KVector, length: number): void {
    assertEquals(flowX * length, end.x - start.x, 'Segment X');
    assertEquals(flowY * length, end.y - start.y, 'Segment Y');
  }
});
