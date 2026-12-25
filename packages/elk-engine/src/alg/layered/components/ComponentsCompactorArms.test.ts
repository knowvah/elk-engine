// SPDX-License-Identifier: EPL-2.0
// Arms of ComponentsCompactor that no layout reaches (issue #248). Expected values come from the Java:
// `ComponentsCompactor.java:125` catches `CyclicConstraintsException` only, and its two `switch` statements over the
// port side (`:258`, `:353`) have no `default`, so a side without a case adds no extension and no displacement.
import { describe, expect, it } from 'vitest';
import { KVector } from '../../../core/math/KVector.js';
import { PortSide } from '../../../core/options/PortSide.js';
import { IllegalStateException } from '../../../java/lang/IllegalStateException.js';
import { OneDimensionalComponentsCompaction } from '../compaction/components/OneDimensionalComponentsCompaction.js';
import { LGraph } from '../graph/LGraph.js';
import { LNode } from '../graph/LNode.js';
import { NodeType } from '../graph/LNodeNodeType.js';
import { LPort } from '../graph/LPort.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { ComponentsCompactor } from './ComponentsCompactor.js';
import { createDummyNode } from './ComponentsCompactorDummyNodes.js';
import { ComponentsCompactorHullpoints } from './ComponentsCompactorHullpoints.js';
import { ComponentsCompactorOuterSegments } from './ComponentsCompactorOuterSegments.js';

const PORT_X = 7;
const PORT_Y = 11;

/** A component of one external port dummy at (7, 11), 3 wide and without height. */
function loneExternalPort(side: PortSide): LGraph {
  const graph = new LGraph();
  const dummy = new LNode(graph);
  dummy.setType(NodeType.EXTERNAL_PORT);
  dummy.setProperty(InternalProperties.EXT_PORT_SIDE, side);
  dummy.getPosition().x = PORT_X;
  dummy.getPosition().y = PORT_Y;
  dummy.getSize().x = 3;
  new LPort().setNode(dummy);
  graph.getLayerlessNodes().push(dummy);
  return graph;
}

/** Runs `body` while the one-dimensional compaction throws `error`. */
function withFailingCompaction(error: Error, body: () => void): void {
  const prototype = OneDimensionalComponentsCompaction.prototype;
  const original = Object.getOwnPropertyDescriptor(prototype, 'compact')!;
  Object.defineProperty(prototype, 'compact', {
    ...original,
    value: () => {
      throw error;
    },
  });
  try {
    body();
  } finally {
    Object.defineProperty(prototype, 'compact', original);
  }
}

describe('ComponentsCompactor: arms without a layout', () => {
  it('passes on an exception other than the cyclic constraints one and keeps the temporary node (Java :125)', () => {
    const graph = loneExternalPort(PortSide.WEST);
    const error = new IllegalStateException('Invalid hitboxes for scanline constraint calculation.');
    withFailingCompaction(error, () => {
      expect(() => new ComponentsCompactor().compact([graph], new KVector(50, 60), 0)).toThrow(error);
    });
    expect(graph.getLayerlessNodes().length).toBe(2);
  });

  it('creates no extension for a side without a case (Java :258)', () => {
    const compactor = new ComponentsCompactor() as unknown as {
      createExtensionRectangles(
        side: PortSide,
        outer: ComponentsCompactorOuterSegments,
        hull: ComponentsCompactorHullpoints,
      ): unknown;
    };
    const hull = new ComponentsCompactorHullpoints();
    expect(
      compactor.createExtensionRectangles(PortSide.UNDEFINED, new ComponentsCompactorOuterSegments(), hull),
    ).toBeNull();
  });

  it.each([
    [PortSide.WEST, PORT_X + 2, PORT_Y],
    [PortSide.NORTH, PORT_X, PORT_Y + 2],
    [PortSide.EAST, PORT_X - 2, PORT_Y],
    [PortSide.SOUTH, PORT_X, PORT_Y - 2],
    [PortSide.UNDEFINED, PORT_X, PORT_Y],
  ])('places the temporary node of an external port on side %s (Java :353)', (side, x, y) => {
    const dummy = createDummyNode(loneExternalPort(side));
    expect([dummy.getPosition().x, dummy.getPosition().y]).toEqual([x, y]);
    // no dimension stays zero
    expect([dummy.getSize().x, dummy.getSize().y]).toEqual([3, 1]);
  });
});
