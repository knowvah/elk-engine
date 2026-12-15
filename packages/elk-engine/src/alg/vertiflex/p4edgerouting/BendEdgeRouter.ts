// SPDX-License-Identifier: EPL-2.0
import type { ILayoutPhase } from '../../../core/alg/ILayoutPhase.js';
import type { LayoutProcessorConfiguration } from '../../../core/alg/LayoutProcessorConfiguration.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import type { IElkProgressMonitor } from '../../../core/util/IElkProgressMonitor.js';
import type { ElkEdge } from '../../../graph/ElkEdge.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { checkStackDepth } from '../../../java/lang/StackDepth.js';
import { InternalProperties } from '../InternalProperties.js';
import type { VertiFlexLayoutPhases } from '../VertiFlexLayoutPhases.js';

/** One suspended `routeEdges` activation (BendEdgeRouter.java:57-77). */
interface RouteFrame {
  readonly node: ElkNode;
  readonly edges: Iterator<ElkEdge>;
}

/**
 * Implements edge routing that includes bendpoints when straight edges would cross nodes.
 *
 * @see org.eclipse.elk.alg.vertiflex/src/org/eclipse/elk/alg/vertiflex/p4edgerouting/BendEdgeRouter.java
 */
export class BendEdgeRouter implements ILayoutPhase<VertiFlexLayoutPhases, ElkNode> {
  process(graph: ElkNode, progressMonitor: IElkProgressMonitor): void {
    progressMonitor.begin('BendEdgeRouter', 1);

    if (!graph.getChildren().isEmpty()) {
      const parent = graph.getProperty(InternalProperties.ROOT_NODE);

      this.routeEdges(parent);
    }

    progressMonitor.done();
  }

  getLayoutProcessorConfiguration(
    _graph: ElkNode,
  ): LayoutProcessorConfiguration<VertiFlexLayoutPhases, ElkNode> | null {
    return null;
  }

  /**
   * Route the edges with bendpoints.
   *
   * The recursive call of BendEdgeRouter.java:77 is a frame push. AC6 (#166): explicit stack, same visit, side-effect and
   * accumulation order. A frame is one suspended Java activation: the node and the live iterator of its for-each over
   * `allOutgoingEdges(node)`, opened at activation entry as the Java loop opens it. The per-edge step (`routeEdge`: the
   * section, the unboxing check, the bend point) runs before the push, in the Java order. The stack is depth-checked
   * after each push (`checkStackDepth` on its length): Java's `StackOverflowError` on a recursion without end.
   * @see BendEdgeRouter.java:56
   */
  private routeEdges(node: ElkNode): void {
    const stack: RouteFrame[] = [{ node, edges: ElkGraphUtil.allOutgoingEdges(node)[Symbol.iterator]() }];
    while (stack.length > 0) {
      const frame = stack[stack.length - 1]!;
      const next = frame.edges.next();
      if (next.done === true) {
        stack.pop();
      } else {
        const target = BendEdgeRouter.routeEdge(frame.node, next.value);
        stack.push({ node: target, edges: ElkGraphUtil.allOutgoingEdges(target)[Symbol.iterator]() });
        checkStackDepth(stack.length);
      }
    }
  }

  /**
   * The loop body of one `routeEdges` activation up to its recursive call (BendEdgeRouter.java:58-76): sets the edge's
   * section and its bend point and returns the target the Java recurses into. It reads no instance state, so it is static.
   *
   * @see BendEdgeRouter.java:58
   */
  private static routeEdge(node: ElkNode, edge: ElkEdge): ElkNode {
    const target = ElkGraphUtil.connectableShapeToNode(edge.getTargets().get(0)!)!;
    const section = ElkGraphUtil.firstEdgeSection(edge, true, true);

    const startX = node.getX() + node.getWidth() / 2;
    const startY = node.getY() + node.getHeight();
    const endX = target.getX() + target.getWidth() / 2;
    const endY = target.getY();

    section.setStartLocation(startX, startY);
    section.setEndLocation(endX, endY);

    // Java auto-unboxes the Double property: a node the placer never visited has none, a NullPointerException
    // (D10: TypeError), where TypeScript arithmetic would treat null as 0.
    const boxedBendHeight = target.getProperty(InternalProperties.EDGE_BEND_HEIGHT) as number | null;
    if (boxedBendHeight === null) {
      throw new TypeError('Cannot unbox a null Double (EDGE_BEND_HEIGHT)');
    }
    const bendheight = boxedBendHeight;
    const epsilon = 0.0001;
    // if the node is low place a bendpoint above it
    if (Math.abs(bendheight - (endY - target.getParent()!.getProperty(CoreOptions.SPACING_NODE_NODE) / 2)) > epsilon) {
      ElkGraphUtil.createBendPoint(section, endX, bendheight);
    }
    return target;
  }
}
