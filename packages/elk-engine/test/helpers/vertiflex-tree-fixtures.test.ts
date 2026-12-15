// SPDX-License-Identifier: EPL-2.0
// Sanity checks of the vertiflex builders the option-recursion proofs share (mission tree-option-recursions, code
// review): each builder makes the shape its documentation states.
import { describe, expect, it } from 'vitest';
import { ElkGraphUtil } from '../../src/graph/util/ElkGraphUtil.js';
import { isElkPort } from '../../src/graph/ElkPort.js';
import { EdgeRoutingStrategy } from '../../src/alg/vertiflex/EdgeRoutingStrategy.js';
import { InternalProperties } from '../../src/alg/vertiflex/InternalProperties.js';
import { VertiFlexOptions } from '../../src/alg/vertiflex/options/VertiFlexOptions.js';
import {
  buildBentGraph,
  buildGraph,
  buildRoutedGraph,
  caterpillarSpec,
  depths,
  nodeAndEdgePropertyKeys,
  specOf,
} from './vertiflex-tree-fixtures.js';

/** The seed `buildRoutedGraph` leaves a hole at (a multiple of its stride, 5). */
const HOLE_SEED = 5;
const NO_HOLE_SEED = 6;

describe('buildBentGraph', () => {
  it('is buildGraph with the bend layout strategy', () => {
    const spec = specOf(3);
    const bent = buildBentGraph(spec, 1, 3);
    expect(bent.getProperty(VertiFlexOptions.LAYOUT_STRATEGY)).toBe(EdgeRoutingStrategy.BEND);
    expect(buildGraph(spec, 1, 3).getProperty(VertiFlexOptions.LAYOUT_STRATEGY)).not.toBe(EdgeRoutingStrategy.BEND);
    expect(bent.getChildren().size()).toBe(spec.rects.length);
  });
});

describe('caterpillarSpec', () => {
  it('alternates spine nodes and their leaves, each spine node the child of the one before', () => {
    const spec = caterpillarSpec(3);
    expect(spec.shape).toBe('caterpillar');
    expect(spec.rects).toHaveLength(6);
    expect(spec.parents).toEqual([0, 0, 2, 2, 4]);
    expect(depths(spec)).toEqual([0, 1, 1, 2, 2, 3]);
  });
});

describe('buildRoutedGraph', () => {
  it('names nodes and edges, and starts every third edge at a fresh port of its source', () => {
    const spec = specOf(NO_HOLE_SEED);
    const graph = buildRoutedGraph(spec, NO_HOLE_SEED);
    const edges = [...graph.getContainedEdges()];
    expect([...graph.getChildren()].map((n) => n.getIdentifier())).toEqual(spec.rects.map((_, i) => `n${String(i)}`));
    expect(edges.map((e) => e.getIdentifier())).toEqual(spec.parents.map((_, i) => `e${String(i + 1)}`));
    edges.forEach((edge, i) => {
      const source = edge.getSources().get(0);
      expect(isElkPort(source)).toBe(i % 3 === 0);
      expect(ElkGraphUtil.connectableShapeToNode(source)?.getIdentifier()).toBe(`n${String(spec.parents[i]!)}`);
    });
  });

  it('leaves exactly one non-root node without a bend height on a hole seed, and none without the hole', () => {
    const spec = specOf(HOLE_SEED);
    const missing = (withHole: boolean): number[] =>
      [...buildRoutedGraph(spec, HOLE_SEED, withHole).getChildren()].flatMap((n, i) =>
        n.hasProperty(InternalProperties.EDGE_BEND_HEIGHT) ? [] : [i],
      );
    const holes = missing(true);
    expect(holes).toHaveLength(1);
    expect(holes[0]).toBeGreaterThan(0);
    expect(missing(false)).toEqual([]);
  });
});

describe('nodeAndEdgePropertyKeys', () => {
  it('lists the keys of every node, then of every edge', () => {
    const graph = buildRoutedGraph(caterpillarSpec(2), NO_HOLE_SEED);
    const keys = nodeAndEdgePropertyKeys(graph);
    expect(keys).toHaveLength(4 + 3);
    expect(keys.slice(0, 4)).toEqual(Array(4).fill([InternalProperties.EDGE_BEND_HEIGHT.getId()]));
    expect(keys.slice(4)).toEqual(Array(3).fill([]));
  });
});
