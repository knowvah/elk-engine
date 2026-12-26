// SPDX-License-Identifier: EPL-2.0
// Reads a Graphviz answer as ELK's layouter does (`GraphvizDot.load`) and compares the layout attributes of two answers.
import type { Attribute } from '../../../elk-engine/src/alg/graphviz/dot/dot/Attribute.js';
import { AttributeStatementImpl } from '../../../elk-engine/src/alg/graphviz/dot/dot/AttributeStatement.js';
import { EdgeStatementImpl } from '../../../elk-engine/src/alg/graphviz/dot/dot/EdgeStatement.js';
import { NodeStatementImpl } from '../../../elk-engine/src/alg/graphviz/dot/dot/NodeStatement.js';
import type { Statement } from '../../../elk-engine/src/alg/graphviz/dot/dot/Statement.js';
import { SubgraphImpl } from '../../../elk-engine/src/alg/graphviz/dot/dot/Subgraph.js';
import { GraphvizDot } from '../../../elk-engine/src/alg/graphviz/dot/GraphvizDot.js';

/** The attributes that hold the layout, in points except `width` and `height`, which are in inches. */
const LAYOUT_ATTRIBUTES: ReadonlySet<string> = new Set(['bb', 'pos', 'lp', 'head_lp', 'tail_lp', 'width', 'height']);
const INCH_ATTRIBUTES: ReadonlySet<string> = new Set(['width', 'height']);
const POINTS_PER_INCH = 72;
const NUMBER = /[-+]?(?:\d+\.?\d*|\.\d+)(?:e[-+]?\d+)?/gi;
/** `\`-newline inside a quoted string, which `GraphvizTool.GraphvizStream` removes before the parse. */
const CONTINUATION = /\\\r?\n/g;

/** `<element>.<attribute>` to its numbers, in points. */
export type Layout = ReadonlyMap<string, readonly number[]>;

function collect(owner: string, attributes: Iterable<Attribute>, out: Map<string, readonly number[]>): void {
  for (const attribute of attributes) {
    const name = attribute.getName() ?? '';
    if (!LAYOUT_ATTRIBUTES.has(name)) continue;
    const scale = INCH_ATTRIBUTES.has(name) ? POINTS_PER_INCH : 1;
    out.set(
      `${owner}.${name}`,
      [...(attribute.getValue() ?? '').matchAll(NUMBER)].map((m) => Number(m[0]) * scale),
    );
  }
}

/** The exporter names each edge in its `comment`, which Graphviz copies to its answer. */
function edgeName(edge: EdgeStatementImpl): string {
  const comment = [...edge.getAttributes()].find((a) => a.getName() === 'comment');
  return comment?.getValue() ?? '';
}

function walk(owner: string, statements: Iterable<Statement>, out: Map<string, readonly number[]>): void {
  for (const statement of statements) {
    if (statement instanceof NodeStatementImpl) {
      collect(statement.getNode()?.getName() ?? '', statement.getAttributes(), out);
    } else if (statement instanceof EdgeStatementImpl) {
      collect(edgeName(statement), statement.getAttributes(), out);
    } else if (statement instanceof AttributeStatementImpl) {
      collect(owner, statement.getAttributes(), out);
    } else if (statement instanceof SubgraphImpl) {
      walk(statement.getName() ?? '', statement.getStatements(), out);
    }
  }
}

export function layoutOf(answer: string): Layout {
  const loaded = GraphvizDot.load(answer.replace(CONTINUATION, ''));
  if (loaded.errors.length > 0) throw new Error(`the answer is not DOT: ${loaded.errors[0]?.message ?? ''}`);
  const out = new Map<string, readonly number[]>();
  for (const graph of loaded.model?.getGraphs() ?? []) walk('graph', graph.getStatements(), out);
  return out;
}

/**
 * The largest difference between two layouts, in points; `Infinity` when they do not hold the same elements and
 * attributes with the same number of coordinates each.
 */
export function largestDifference(actual: Layout, expected: Layout): number {
  if (actual.size !== expected.size) return Infinity;
  let largest = 0;
  for (const [key, numbers] of expected) {
    const others = actual.get(key);
    if (others?.length !== numbers.length) return Infinity;
    numbers.forEach((n, i) => (largest = Math.max(largest, Math.abs(n - (others[i] as number)))));
  }
  return largest;
}
