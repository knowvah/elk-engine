// SPDX-License-Identifier: EPL-2.0
import { PortSide } from '../../../core/options/PortSide.js';
import { devAssert } from '../../../java/lang/DevAssert.js';
import { LEdge } from '../graph/LEdge.js';
import type { LGraph } from '../graph/LGraph.js';
import { LNode } from '../graph/LNode.js';
import { LPort } from '../graph/LPort.js';
import { InternalProperties } from '../options/InternalProperties.js';

/*
 * The temporary nodes of `ComponentsCompactor`: a component of a single external port gets a small node, so that it has
 * a hull. Split out for the file-length limit.
 */

/** @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/components/ComponentsCompactor.java:331 */
export function createDummyNode(graph: LGraph): LNode {
  // this can only be the case if there's a single external port
  //  to handle it properly, we give it a tiny little dummy rectangle
  devAssert(() => graph.getLayerlessNodes().length === 1);

  const extPortDummy = graph.getLayerlessNodes()[0];

  // create a small dummy node for the external port dummy
  const dummy = new LNode(graph);
  graph.getLayerlessNodes().push(dummy);
  // reassemble the size of the external dummy but assure
  //  that no dimension is zero. Otherwise we may end up
  //  with dimension-less hull rectangles which causes
  //  the scanline to fail
  dummy.getSize().x = Math.max(1, extPortDummy.getSize().x);
  dummy.getSize().y = Math.max(1, extPortDummy.getSize().y);

  // set the position such that it is on the proper side
  // with respect to the dummy port
  dummy.getPosition().x = extPortDummy.getPosition().x;
  dummy.getPosition().y = extPortDummy.getPosition().y;
  const side = extPortDummy.getProperty(InternalProperties.EXT_PORT_SIDE);
  if (side === PortSide.WEST) {
    dummy.getPosition().x += 2;
  } else if (side === PortSide.NORTH) {
    dummy.getPosition().y += 2;
  } else if (side === PortSide.EAST) {
    dummy.getPosition().x -= 2;
  } else if (side === PortSide.SOUTH) {
    dummy.getPosition().y -= 2;
  }

  // give the dummy a port and create an edge for it
  const dummyPort = new LPort();
  dummyPort.setNode(dummy);
  const dummyEdge = new LEdge();
  const extPortDummyPort = extPortDummy.getPorts()[0];
  dummyEdge.setSource(extPortDummyPort);
  dummyEdge.setTarget(dummyPort);
  // position the dummy port such that the edge will be straight
  dummyPort.getPosition().reset().add(extPortDummyPort.getPosition());
  dummyPort.getAnchor().reset().add(extPortDummyPort.getAnchor());

  return dummy;
}

/**
 * The cleanup loop of the `catch` in `compact`.
 *
 * @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/components/ComponentsCompactor.java:128
 */
export function removeDummyNodes(dummyNodes: readonly LNode[]): void {
  // Different scanline intervals can require a pair of components to lie on opposite sides of each other.
  // If that creates a cycle, remove the temporary nodes and edges and keep the placers' layout.
  for (const dummy of dummyNodes) {
    const edge = dummy.getPorts()[0]!.getIncomingEdges()[0]!;
    edge.setSource(null);
    edge.setTarget(null);
    const layerlessNodes = dummy.getGraph()!.getLayerlessNodes();
    // the dummy is in the list: `createDummyNode` added it
    layerlessNodes.splice(layerlessNodes.indexOf(dummy), 1);
  }
}
