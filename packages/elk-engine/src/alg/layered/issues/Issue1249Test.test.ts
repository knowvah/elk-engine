// SPDX-License-Identifier: EPL-2.0
/*
 * Port of Issue1249Test: connected-component compaction with fractional dimensions. `assertEquals` on the two
 * `List<KVector>` compares with `KVector.equals`, so exactly; here the lists of coordinate pairs are compared with
 * `toEqual`.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/issues/Issue1249Test.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../../core/RecursiveGraphLayoutEngine.js';
import type { KVector } from '../../../core/math/KVector.js';
import { KVectorChain } from '../../../core/math/KVectorChain.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { Direction } from '../../../core/options/Direction.js';
import { EdgeRouting } from '../../../core/options/EdgeRouting.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { NullElkProgressMonitor } from '../../../core/util/NullElkProgressMonitor.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { EnumSet } from '../../../java/util/EnumSet.js';
import { ComponentOrderingStrategy } from '../components/ComponentOrderingStrategy.js';
import { ComponentsProcessor } from '../components/ComponentsProcessor.js';
import { LEdge } from '../graph/LEdge.js';
import { LGraph } from '../graph/LGraph.js';
import { LLabel } from '../graph/LLabel.js';
import { LNode } from '../graph/LNode.js';
import { LPort } from '../graph/LPort.js';
import { NodeType } from '../graph/LNodeNodeType.js';
import { GraphProperties } from '../options/GraphProperties.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { LayeredOptions } from '../options/LayeredOptions.js';

/** Per component, the width and height of each of its nodes. */
type Components = readonly (readonly (readonly [number, number])[])[];

const EQUAL_CENTERS: Components = [
  [[10, 10]],
  [
    [20.94, 20],
    [20, 10],
  ],
  [[70, 20]],
  [[10, 10]],
];

const CYCLIC_CONSTRAINTS: Components = [
  [
    [14.38317706861866, 54.03191976269657],
    [25.49624675255781, 11.49588730392098],
  ],
  [[62.276245962161184, 15.19235994325777]],
  [
    [39.00503476284017, 49.710960669660196],
    [52.28092115184189, 34.05959462766045],
    [20.233308501364352, 40.747006012818765],
  ],
  [
    [40.64614702791641, 25.012238268772002],
    [49.19205940114004, 49.17566884855343],
    [35.7475344141001, 41.08419263966738],
  ],
];

/** Creates a node in component-local coordinates so the placer's offset puts it at the given diagram position. */
function placedNode(graph: LGraph, x: number, y: number): LNode {
  const node = new LNode(graph);
  node.getPosition().set(x - graph.getOffset().x, y - graph.getOffset().y);
  node.getSize().set(10, 10);
  graph.getLayerlessNodes().push(node);
  return node;
}

const pair = (vector: KVector): [number, number] => [vector.x, vector.y];

function combineGroups(order: ComponentOrderingStrategy, compact: boolean): [number, number][] {
  const a = new LGraph();
  const b = new LGraph();
  const external = new LGraph();
  for (const component of [a, b, external]) {
    component.getSize().set(10, 10);
  }
  a.setProperty(CoreOptions.DIRECTION, Direction.RIGHT);
  a.setProperty(LayeredOptions.EDGE_ROUTING, EdgeRouting.ORTHOGONAL);
  a.setProperty(LayeredOptions.SPACING_COMPONENT_COMPONENT, 20.0);
  a.setProperty(LayeredOptions.COMPACTION_CONNECTED_COMPONENTS, compact);
  a.getOffset().set(17, 23);
  b.getOffset().set(29, 31);
  external.getOffset().set(37, 41);

  // These staggered groups impose opposite horizontal constraints once placed.
  const aTop = placedNode(a, 10, 10);
  placedNode(a, 70, 70);
  placedNode(b, 70, 10);
  placedNode(b, 10, 70);
  const edgePort = new LPort();
  edgePort.setNode(aTop);
  const edge = new LEdge();
  edge.setSource(edgePort);
  edge.setTarget(edgePort);
  edge.getBendPoints().add(aTop.getPosition().clone().add(1, 2));
  const junctions = new KVectorChain();
  junctions.add(aTop.getPosition().clone().add(2, 3));
  edge.setProperty(LayeredOptions.JUNCTION_POINTS, junctions);
  const label = new LLabel();
  label.getPosition().set(aTop.getPosition()).add(3, 4);
  edge.getLabels().push(label);

  const externalNode = placedNode(external, -20, 100);
  externalNode.setType(NodeType.EXTERNAL_PORT);
  externalNode.setProperty(InternalProperties.EXT_PORT_SIDE, PortSide.WEST);
  external.setProperty(InternalProperties.EXT_PORT_CONNECTIONS, EnumSet.of(PortSide.WEST));
  const externalPort = new LPort();
  externalPort.setNode(externalNode);
  externalPort.setSide(PortSide.EAST);

  const target = new LGraph();
  target.setProperty(InternalProperties.GRAPH_PROPERTIES, EnumSet.of(GraphProperties.EXTERNAL_PORTS));
  target.setProperty(LayeredOptions.CONSIDER_MODEL_ORDER_COMPONENTS, order);
  const processor = new ComponentsProcessor();
  processor.split(target);
  processor.combine([a, b, external], target);

  // Only the original nodes and edges should remain after the fallback.
  expect(target.getLayerlessNodes().length).toBe(5);
  expect(externalPort.getOutgoingEdges()).toEqual([]);
  expect(externalPort.getIncomingEdges()).toEqual([]);
  expect(edgePort.getOutgoingEdges().length).toBe(1);
  expect(edgePort.getOutgoingEdges()[0]).toBe(edge);
  expect(edgePort.getIncomingEdges().length).toBe(1);
  expect(edgePort.getIncomingEdges()[0]).toBe(edge);
  const geometry = [pair(target.getSize()), pair(label.getPosition())];
  for (const bend of edge.getBendPoints()) {
    geometry.push(pair(bend));
  }
  for (const junction of junctions) {
    geometry.push(pair(junction));
  }
  target.getLayerlessNodes().forEach((node) => geometry.push(pair(node.getPosition())));
  return geometry;
}

function overlaps(a: ElkNode, b: ElkNode): boolean {
  return (
    a.getX() < b.getX() + b.getWidth() &&
    b.getX() < a.getX() + a.getWidth() &&
    a.getY() < b.getY() + b.getHeight() &&
    b.getY() < a.getY() + a.getHeight()
  );
}

/** Adds one connected path of nodes per component to the graph and returns the nodes of each component. */
function createComponents(graph: ElkNode, dimensions: Components): ElkNode[][] {
  return dimensions.map((componentDimensions) => {
    const component: ElkNode[] = [];
    for (const [width, height] of componentDimensions) {
      const node = ElkGraphUtil.createNode(graph);
      node.setDimensions(width, height);
      const previous = component[component.length - 1];
      if (previous !== undefined) {
        ElkGraphUtil.createSimpleEdge(previous, node);
      }
      component.push(node);
    }
    return component;
  });
}

function collectGeometry(graph: ElkNode): number[] {
  const geometry = [graph.getWidth(), graph.getHeight()];
  for (const node of graph.getChildren()) {
    geometry.push(node.getX(), node.getY(), node.getWidth(), node.getHeight());
  }
  for (const edge of graph.getContainedEdges()) {
    expect(edge.getSections().isEmpty(), 'Expected a routed edge').toBe(false);
    for (const section of edge.getSections()) {
      geometry.push(section.getStartX(), section.getStartY(), section.getEndX(), section.getEndY());
      for (const bend of section.getBendPoints()) {
        geometry.push(bend.getX(), bend.getY());
      }
    }
  }
  return geometry;
}

function assertFiniteAndDisjointLayout(dimensions: Components): void {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, 'org.eclipse.elk.layered');
  graph.setProperty(LayeredOptions.COMPACTION_CONNECTED_COMPONENTS, true);
  const components = createComponents(graph, dimensions);

  new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

  components.forEach((component, i) => {
    for (const other of components.slice(i + 1)) {
      for (const a of component) {
        for (const b of other) {
          expect(overlaps(a, b), 'Nodes from different components overlap').toBe(false);
        }
      }
    }
  });

  expect(
    collectGeometry(graph).filter((value) => !Number.isFinite(value)),
    'Expected all layout coordinates to be finite',
  ).toEqual([]);
}

describe('Issue1249Test', () => {
  beforeAll(() => {
    registerLayered();
  });

  /**
   * The fractional dimensions make two compaction hitboxes share a scanline center.
   * Each row below is a disconnected component before layout.
   *
   *     [a]
   *     [b] --> [c]
   *     [d]
   *     [e]
   */
  it('layoutsWithEqualScanlineCentersAreFiniteAndDisjoint', () => {
    assertFiniteAndDisjointLayout(EQUAL_CENTERS);
  });

  /**
   * These four components produce a cycle in the constraints for compaction.
   * Each row below is a disconnected component before layout.
   *
   *     [a] --> [b]
   *     [c]
   *     [d] --> [e] --> [f]
   *     [g] --> [h] --> [i]
   */
  it('fractionalComponentsWithCyclicConstraintsAreFiniteAndDisjoint', () => {
    assertFiniteAndDisjointLayout(CYCLIC_CONSTRAINTS);
  });

  /**
   * Compare the fallback on a constraint cycle to placement with compaction disabled.
   * The staggered nodes constrain A to B's left at the top and B to A's left at the bottom.
   * The external-port-only component E exercises cleanup of temporary geometry.
   *
   *             x=10        x=70
   *     y=10    [A top]     [B top]
   *     y=70    [B bottom]  [A bottom]
   *     y=100   E at x=-20
   */
  it('groupedPlacersPreserveOffsetsAndRemoveTemporaryGeometry', () => {
    for (const order of [ComponentOrderingStrategy.NONE, ComponentOrderingStrategy.GROUP_MODEL_ORDER]) {
      expect(combineGroups(order, true), String(order)).toEqual(combineGroups(order, false));
    }
  });
});
