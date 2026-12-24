// SPDX-License-Identifier: EPL-2.0
import { ElkMath } from '../../../core/math/ElkMath.js';
import { ElkRectangle } from '../../../core/math/ElkRectangle.js';
import { KVector } from '../../../core/math/KVector.js';
import type { KVectorChain } from '../../../core/math/KVectorChain.js';
import { Direction } from '../../../core/options/Direction.js';
import type { TEdge } from '../graph/TEdge.js';
import type { TGraph } from '../graph/TGraph.js';
import type { TNode } from '../graph/TNode.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { MrTreeOptions } from '../options/MrTreeOptions.js';
import { labelEquals, SUPER_ROOT_LABEL } from './EdgeRouterShared.js';

/** The parameters of `routeEdgeBetweenAdjacentLevels`, named as in Java and bundled for the five-parameter limit. */
export interface AdjacentLevelsArgs {
  readonly graph: TGraph;
  readonly edge: TEdge;
  readonly target: TNode;
  readonly direction: Direction;
  readonly interpolation: number;
  readonly requestedLength: number;
  readonly nodeBendpointPadding: number;
}

/** The end point on the target's border and the unit vector of the layout direction. */
interface TargetEnd {
  readonly targetPoint: KVector;
  readonly flow: KVector;
}

/**
 * Adds an approach parallel to the layout direction without changing node placement.
 * Special edges keep their existing routing. Shorten the requested approach when there
 * is insufficient space after the previous bend, rather than routing back into the source layer.
 *
 * @returns whether the edge end was routed
 * @see org.eclipse.elk.alg.mrtree/src/org/eclipse/elk/alg/mrtree/p4route/EdgeRouter.java:610
 */
export function routeEdgeBetweenAdjacentLevels(args: AdjacentLevelsArgs): boolean {
  const { edge, target, requestedLength } = args;
  const bends = edge.getBendPoints();
  const sourceLevel = edge.getSource()!.getProperty(MrTreeOptions.TREE_LEVEL);
  const targetLevel = target.getProperty(MrTreeOptions.TREE_LEVEL);
  if (requestedLength <= 0 || targetLevel !== sourceLevel + 1 || bends.isEmpty()) {
    return false;
  }

  const end = targetEndOf(args);
  if (end === null) {
    return false;
  }
  const { targetPoint, flow } = end;

  const previousBend = bends.getLast();
  const availableDistance = (targetPoint.x - previousBend.x) * flow.x + (targetPoint.y - previousBend.y) * flow.y;
  if (availableDistance <= 0) {
    return false;
  }

  addApproach(args, end, bends, availableDistance);
  bends.add(targetPoint);
  return true;
}

/** The `switch` on the direction (Java `:620-643`), split for the NLOC limit; `null` where the Java returns `false`. */
function targetEndOf({ target, direction, interpolation }: AdjacentLevelsArgs): TargetEnd | null {
  const targetPoint = target.getPosition().clone();
  const flow = new KVector();
  switch (direction) {
    case Direction.DOWN:
      targetPoint.x += target.getSize().x * interpolation;
      flow.y = 1;
      break;
    case Direction.UP:
      targetPoint.x += target.getSize().x * interpolation;
      targetPoint.y += target.getSize().y;
      flow.y = -1;
      break;
    case Direction.RIGHT:
      targetPoint.y += target.getSize().y * interpolation;
      flow.x = 1;
      break;
    case Direction.LEFT:
      targetPoint.x += target.getSize().x;
      targetPoint.y += target.getSize().y * interpolation;
      flow.x = -1;
      break;
    default:
      return null;
  }
  return { targetPoint, flow };
}

/** The bend points in front of the target point (Java `:652-672`), split for the NLOC and CCN limits. */
function addApproach(
  args: AdjacentLevelsArgs,
  { targetPoint, flow }: TargetEnd,
  bends: KVectorChain,
  availableDistance: number,
): void {
  const approachLength = Math.min(args.requestedLength, availableDistance);
  const approachX = targetPoint.x - flow.x * approachLength;
  const approachY = targetPoint.y - flow.y * approachLength;
  const targetInset = targetInsetOf(args, { targetPoint, flow });
  const clearanceLength = Math.min(availableDistance, targetInset + args.nodeBendpointPadding);
  let previousBend = bends.getLast();
  if (
    clearanceLength > approachLength &&
    approachCrossesNode(args, previousBend, new KVector(approachX, approachY), args.nodeBendpointPadding)
  ) {
    // Keep the level clearance only when a direct approach would enter another node's margin.
    const levelBend = new KVector(targetPoint.x - flow.x * clearanceLength, targetPoint.y - flow.y * clearanceLength);
    if (!previousBend.equals(levelBend)) {
      bends.add(levelBend);
      previousBend = levelBend;
    }
  }
  if (previousBend.x !== approachX || previousBend.y !== approachY) {
    bends.add(approachX, approachY);
  }
}

/** `targetInset`: how far the target's border lies behind the start of its level (Java `:655-658`). */
function targetInsetOf({ target, direction }: AdjacentLevelsArgs, { targetPoint, flow }: TargetEnd): number {
  const levelStart = target.getProperty(
    direction === Direction.DOWN || direction === Direction.RIGHT
      ? InternalProperties.LEVELMIN
      : InternalProperties.LEVELMAX,
  );
  return direction.isHorizontal() ? (targetPoint.x - levelStart) * flow.x : (targetPoint.y - levelStart) * flow.y;
}

/**
 * Check whether the direct approach would enter the clearance around another node.
 *
 * @see org.eclipse.elk.alg.mrtree/src/org/eclipse/elk/alg/mrtree/p4route/EdgeRouter.java:678
 */
function approachCrossesNode(
  { graph, edge }: Pick<AdjacentLevelsArgs, 'graph' | 'edge'>,
  start: KVector,
  end: KVector,
  padding: number,
): boolean {
  for (const node of graph.getNodes()) {
    if (node === edge.getSource() || node === edge.getTarget() || labelEquals(node, SUPER_ROOT_LABEL)) {
      continue;
    }
    const obstacle = new ElkRectangle(
      node.getPosition().x - padding,
      node.getPosition().y - padding,
      node.getSize().x + 2 * padding,
      node.getSize().y + 2 * padding,
    );
    if (
      ElkMath.intersects(obstacle, start, end) ||
      ElkMath.contains(obstacle, start) ||
      ElkMath.contains(obstacle, end)
    ) {
      return true;
    }
  }
  return false;
}
