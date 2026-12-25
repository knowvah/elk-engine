// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { MAP_GET, errorOf, nullBoxMessage } from '../../../test/helpers/null-unboxing.js';
import { KVector } from '../../core/math/KVector.js';
import type { ICostFunction } from './ICostFunction.js';
import { NaiveMinST } from './NaiveMinST.js';
import { TEdge } from './TEdge.js';
import type { Tree } from './Tree.js';

const A = new KVector(0, 0);
const B = new KVector(10, 0);
const C = new KVector(0, 3);
const D = new KVector(20, 0);
const EUCLIDEAN: ICostFunction = { cost: (e) => e.u.distance(e.v) };
const CONSTANT: ICostFunction = { cost: () => 1 };

const shape = (t: Tree<KVector>): unknown[] => [t.node, ...t.children.map(shape)];

describe('NaiveMinST.createSpanningTree', () => {
  it('picks the cheapest edge that reaches a new vertex', () => {
    const edges = [new TEdge(A, B), new TEdge(A, C), new TEdge(B, C), new TEdge(B, D)];
    expect(shape(NaiveMinST.createSpanningTree(edges, A, EUCLIDEAN))).toEqual([A, [C], [B, [D]]]);
  });

  it('keeps the input order among equal weights (stable sort)', () => {
    const forward = [new TEdge(A, B), new TEdge(A, C)];
    expect(shape(NaiveMinST.createSpanningTree(forward, A, CONSTANT))).toEqual([A, [B], [C]]);
    expect(shape(NaiveMinST.createSpanningTree([...forward].reverse(), A, CONSTANT))).toEqual([A, [C], [B]]);
  });

  it('attaches a vertex reached through the second endpoint of an edge', () => {
    expect(shape(NaiveMinST.createSpanningTree([new TEdge(B, A)], A, CONSTANT))).toEqual([A, [B]]);
  });

  it('stops when no edge reaches a new vertex', () => {
    expect(shape(NaiveMinST.createSpanningTree([new TEdge(B, D)], A, CONSTANT))).toEqual([A]);
  });

  it('runs the debug sections with an output file name', () => {
    const tree = NaiveMinST.createSpanningTree([new TEdge(A, B)], A, CONSTANT, 'minst-test-never-written');
    expect(shape(tree)).toEqual([A, [B]]);
  });
});

// JVM: plans/bundle-null-unboxing/probes/Weights.java. A `TEdge` hashes its vectors, so the weight of an edge is lost
// when the cost call of a later edge moves a vector they share. With two and three edges V8 and the JVM call the
// comparator with the same arguments, so the two texts agree.
describe('NaiveMinST with a cost function that moves the edge it measures', () => {
  const MOVES: ICostFunction = {
    cost: (e) => {
      e.u.x++;
      return 1;
    },
  };
  /** A path of `edges` edges from its first vertex, each vertex shared by two edges. */
  const treeOfPath = (edges: number, cost = MOVES): unknown => {
    const path = [new KVector(0, 0), new KVector(3, 4), new KVector(1, 9), new KVector(7, 7)];
    const tEdges = path.slice(0, edges).map((u, i) => new TEdge(u, path[i + 1]!));
    return shape(NaiveMinST.createSpanningTree(tEdges, path[0]!, cost));
  };

  it('throws for the null argument of Double.compareTo: two edges, the weight of the first one lost', () => {
    expect(errorOf(() => treeOfPath(2))).toEqual(
      new TypeError('Cannot read field "value" because "anotherDouble" is null'),
    );
  });

  it('throws for the null receiver of Double.compareTo: three edges, the weights of the first two lost', () => {
    expect(errorOf(() => treeOfPath(3))).toEqual(
      new TypeError(nullBoxMessage('java.lang.Double.compareTo(java.lang.Double)', MAP_GET)),
    );
  });

  it('finds the weight of a single edge, which is stored after the cost call', () => {
    expect(treeOfPath(1)).toEqual([new KVector(1, 0), [new KVector(3, 4)]]);
  });

  it('finds both weights when only the vector of the first edge moves, which no other edge shares', () => {
    const movesFirst: ICostFunction = {
      cost: (e) => {
        if (e.u.y === 0) {
          e.u.x++;
        }
        return 1;
      },
    };
    expect(treeOfPath(2, movesFirst)).toEqual([new KVector(1, 0), [new KVector(3, 4), [new KVector(1, 9)]]]);
  });
});
