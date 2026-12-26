// SPDX-License-Identifier: EPL-2.0
// DotDebugUtil and JsonDebugUtil on small hand-built graphs (#194): the arms whose mutants survived the recorded `logged`
// rows and `DebugUtilGraphs.test.ts`. The expected text quotes the Java format strings, the expected numbers are the Java
// expressions of `calculateMinMaxPositions` (JsonDebugUtil.java:234-262) with the fixture's values put in.
import { beforeAll, describe, expect, it } from 'vitest';
import { addLayer, addNode, addPort, connect } from '../../../test/helpers/lgraph-builders.js';
import { LayoutMetaDataService } from '../../core/data/LayoutMetaDataService.js';
import { KVector } from '../../core/math/KVector.js';
import { DotDebugUtil } from './DotDebugUtil.js';
import { JsonDebugUtil } from './JsonDebugUtil.js';
import { javaToString } from './JsonDebugUtilJavaString.js';
import { LGraph } from './graph/LGraph.js';
import { NodeType } from './graph/LNodeNodeType.js';
import { InternalProperties } from './options/InternalProperties.js';

beforeAll(() => {
  LayoutMetaDataService.initElkReflect();
});

/** The dot and JSON names of a lone layerless dummy of `type` whose ORIGIN is a node or an edge. */
function dummyNames(type: NodeType, origin: 'node' | 'edge'): { dot: string; json: string; own: string } {
  const graph = new LGraph();
  const other = new LGraph();
  const node = addNode(other);
  const dummy = addNode(graph, type);
  dummy.setProperty(InternalProperties.ORIGIN, origin === 'node' ? node : connect(addPort(node), addPort(node)));
  const name = /"text": "([^"]*)"/.exec(JsonDebugUtil.createDebugGraph(graph))![1]!;
  const dot = /label="([^"]*)"/.exec(DotDebugUtil.createDebugGraph(graph))![1]!;
  return { dot, json: name, own: dummy.getDesignation()! };
}

describe('the origin in the name of a dummy (DotDebugUtil.java:191-196, JsonDebugUtil.java:641-646)', () => {
  it('is left out for a dummy that is no NORTH_SOUTH_PORT', () => {
    const { dot, json, own } = dummyNames(NodeType.LONG_EDGE, 'node');
    expect(dot).toBe(`${own} (-1,0)`);
    expect(json).toBe(`${own} (-1,0) [ DUMMY: LONG_EDGE ]`);
  });

  it('is left out for a NORTH_SOUTH_PORT dummy whose origin is an edge', () => {
    const { dot, json, own } = dummyNames(NodeType.NORTH_SOUTH_PORT, 'edge');
    expect(dot).toBe(`${own} (-1,0)`);
    expect(json).toBe(`${own} (-1,0) [ DUMMY: NORTH_SOUTH_PORT ]`);
  });
});

describe('JsonDebugUtil, layerless nodes and layers (JsonDebugUtil.java:303-323)', () => {
  it('writes one comma between a single layerless node and the first layer', () => {
    const graph = new LGraph();
    addNode(graph);
    const layered = addNode(graph);
    layered.setLayer(addLayer(graph));
    graph.getLayerlessNodes().length = 1;
    const parsed = JSON.parse(JsonDebugUtil.createDebugGraph(graph)) as { children: unknown[] };
    expect(parsed.children).toHaveLength(2);
  });
});

/** The four numbers of the root: `x`, `y`, `width`, `height`. */
function rootBounds(graph: LGraph): number[] {
  const json = JsonDebugUtil.createDebugGraph(graph);
  return ['x', 'y', 'width', 'height'].map((key) => Number(new RegExp(`^  "${key}": (.*),$`, 'm').exec(json)![1]));
}

describe('JsonDebugUtil, the size of the root (JsonDebugUtil.java:234-262)', () => {
  it('counts the margins of a port outwards on every side', () => {
    const graph = new LGraph();
    const port = addPort(addNode(graph));
    port.getSize().x = 2;
    port.getSize().y = 3;
    Object.assign(port.getMargin(), { left: 5, right: 7, top: 11, bottom: 13 });
    // min = 0 - margin, max = size + margin, width and height = max - min
    expect(rootBounds(graph)).toEqual([-5, -11, 2 + 7 + 5, 3 + 13 + 11]);
  });

  it('counts the bend points on every side', () => {
    const graph = new LGraph();
    const edge = connect(addPort(addNode(graph)), addPort(addNode(graph)));
    edge.getBendPoints().add(new KVector(-9, 40));
    edge.getBendPoints().add(new KVector(30, -8));
    expect(rootBounds(graph)).toEqual([-9, -8, 39, 48]);
  });
});

describe('JsonDebugUtilJavaString, doubles inside a container (JsonDebugUtil.java:611)', () => {
  // Double.toString: "computerized scientific notation" below 10^-3 and from 10^7 on
  it('prints them in the Java form, also where the value is no 32-bit integer', () => {
    expect(javaToString([0.00001, 1e10])).toBe('[1.0E-5, 1.0E10]');
  });
});
