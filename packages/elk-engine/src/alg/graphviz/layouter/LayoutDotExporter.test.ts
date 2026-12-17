// SPDX-License-Identifier: EPL-2.0
// Unit tests of LayoutDotExporter for what the `layouter-*` rows of graphviz-dot-export.json do not reach: the
// TWOPI packing without separateConnectedComponents, Java int and long numerics at the edges of their ranges, a NaN
// spacing, a negative spacing under FDP, the simplex limit, and the label distance and angle of the generated
// defaults. Expected values follow from the Java source: `createAttribute(String, double)` quotes `Double.toString`,
// the `int` overload quotes `Integer.toString`, `Math.round` saturates at `Long.MAX_VALUE`, `(int)` at
// `Integer.MAX_VALUE` and maps NaN to 0, and `-seed` wraps. The replay of every recorded row is
// LayoutDotExporter.replay.test.ts.
import { describe, expect, it } from 'vitest';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { EdgeLabelPlacement } from '../../../core/options/EdgeLabelPlacement.js';
import type { ElkEdge } from '../../../graph/ElkEdge.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import type { AttributeStatement } from '../dot/dot/AttributeStatement.js';
import { AttributeType } from '../dot/dot/AttributeType.js';
import { DotPackage } from '../dot/dot/DotPackage.js';
import type { EdgeStatement } from '../dot/dot/EdgeStatement.js';
import type { GraphvizModel } from '../dot/dot/GraphvizModel.js';
import type { Statement } from '../dot/dot/Statement.js';
import { Command } from '../dot/transform/Command.js';
import { DotExporter } from '../dot/transform/DotExporter.js';
import { DotTransformationData } from '../dot/transform/DotTransformationData.js';
import { GraphvizMetaDataProvider } from './GraphvizMetaDataProvider.js';
import { LayoutDotExporter } from './LayoutDotExporter.js';

type Pairs = readonly (readonly [string | null, string | null])[];

const INT_MIN = -2147483648;
const LABEL_FONT_SIZE = 10;
const LABEL_DISTANCE = 'labeldistance';
const LABEL_ANGLE = 'labelangle';
const COMMENT = 'comment';

function statementsOf(root: ElkNode, command: Command): readonly Statement[] {
  LayoutMetaDataService.getInstance();
  const data = new DotTransformationData<ElkNode, GraphvizModel>();
  data.setSourceGraph(root);
  data.setProperty(DotExporter.COMMAND, command);
  new LayoutDotExporter().transform(data);
  const model = data.getTargetGraphs()[0];
  if (model === undefined) throw new Error('the exporter made no model');
  return [...model.getGraphs().get(0).getStatements()];
}

function isAttributeStatement(s: Statement): s is AttributeStatement {
  return DotPackage.Literals.ATTRIBUTE_STATEMENT.isInstance(s);
}

function isEdgeStatement(s: Statement): s is EdgeStatement {
  return DotPackage.Literals.EDGE_STATEMENT.isInstance(s);
}

/** The `graph [...]` attributes `setGraphAttributes` wrote, as name/value pairs in order. */
function graphAttrs(root: ElkNode, command: Command): Pairs {
  const statement = statementsOf(root, command)
    .filter(isAttributeStatement)
    .find((s) => s.getType() === AttributeType.GRAPH);
  if (statement === undefined) throw new Error('no graph attribute statement');
  return [...statement.getAttributes()].map((a) => [a.getName(), a.getValue()] as const);
}

function graphAttr(root: ElkNode, command: Command, name: string): string | null | undefined {
  return graphAttrs(root, command).find(([n]) => n === name)?.[1];
}

/**
 * The attributes of the one edge statement of the graph, without the trailing `comment` edge id that DotExporter adds
 * after `setEdgeLabels` (DotExporter.java:294-299, `USE_EDGE_IDS` is set by `transform`).
 */
function edgeAttrs(root: ElkNode): Pairs {
  const statement = statementsOf(root, Command.DOT).find(isEdgeStatement);
  if (statement === undefined) throw new Error('no edge statement');
  const attrs = [...statement.getAttributes()].map((a) => [a.getName(), a.getValue()] as const);
  expect(attrs.at(-1)).toEqual([COMMENT, '"edge1"']);
  return attrs.slice(0, -1);
}

function graphWithOneNode(): ElkNode {
  const root = ElkGraphUtil.createGraph();
  ElkGraphUtil.createNode(root);
  return root;
}

function edgeWithLabel(placement: EdgeLabelPlacement): { root: ElkNode; edge: ElkEdge } {
  const root = ElkGraphUtil.createGraph();
  const edge = ElkGraphUtil.createSimpleEdge(ElkGraphUtil.createNode(root), ElkGraphUtil.createNode(root));
  const label = ElkGraphUtil.createLabelWithText('l', edge);
  label.setProperty(CoreOptions.FONT_SIZE, LABEL_FONT_SIZE);
  label.setProperty(CoreOptions.EDGE_LABELS_PLACEMENT, placement);
  return { root, edge };
}

describe('LayoutDotExporter.setGraphAttributes: arms no recorded row reaches', () => {
  it('packs a TWOPI graph with separateConnectedComponents unset (the || short-circuits on TWOPI)', () => {
    const root = graphWithOneNode();
    expect(root.hasProperty(CoreOptions.SEPARATE_CONNECTED_COMPONENTS)).toBe(false);
    // spacing: the CoreOptions default 20.0; 20.0 / 72.0f = 0.2777777777777778; Math.round(10.0) = 10
    expect(graphAttrs(root, Command.TWOPI)).toEqual([
      ['ranksep', '"0.2777777777777778"'],
      ['overlap', 'prism'],
      ['sep', '"+10"'],
      ['pack', '"20"'],
      ['splines', 'spline'],
    ]);
  });

  it('packs a TWOPI graph even with separateConnectedComponents false', () => {
    const root = graphWithOneNode();
    root.setProperty(CoreOptions.SEPARATE_CONNECTED_COMPONENTS, false);
    expect(graphAttr(root, Command.TWOPI, 'pack')).toBe('"20"');
  });

  it('negates a negative random seed with int wrap-around: -Integer.MIN_VALUE is Integer.MIN_VALUE', () => {
    const root = graphWithOneNode();
    root.setProperty(CoreOptions.RANDOM_SEED, INT_MIN);
    expect(graphAttr(root, Command.NEATO, 'start')).toBe('random-2147483648');
  });

  it('saturates Math.round(spacing / 2) at Long.MAX_VALUE and spacing.intValue() at Integer.MAX_VALUE', () => {
    const root = graphWithOneNode();
    root.setProperty(CoreOptions.SPACING_NODE_NODE, 1e300);
    root.setProperty(CoreOptions.SEPARATE_CONNECTED_COMPONENTS, true);
    expect(graphAttr(root, Command.CIRCO, 'sep')).toBe('"+9223372036854775807"');
    expect(graphAttr(root, Command.CIRCO, 'pack')).toBe('"2147483647"');
  });

  it('keeps a NaN spacing (NaN < 0 is false): Math.round(NaN) and (int) NaN are 0', () => {
    const root = graphWithOneNode();
    root.setProperty(CoreOptions.SPACING_NODE_NODE, Number.NaN);
    root.setProperty(CoreOptions.SEPARATE_CONNECTED_COMPONENTS, true);
    expect(graphAttrs(root, Command.FDP)).toEqual([
      ['K', '"NaN"'],
      ['overlap', 'prism'],
      ['sep', '"+0"'],
      ['pack', '"0"'],
      ['splines', 'spline'],
    ]);
  });

  it('replaces a negative FDP spacing with DEF_SPACING_LARGE (40.0 / 72.0f = 0.5555555555555556)', () => {
    const root = graphWithOneNode();
    root.setProperty(CoreOptions.SPACING_NODE_NODE, -3);
    expect(graphAttr(root, Command.FDP, 'K')).toBe('"0.5555555555555556"');
    expect(graphAttr(root, Command.FDP, 'sep')).toBe('"+20"');
  });

  it('sets the simplex limit to iterationsFactor * 100.0f below 1', () => {
    const root = graphWithOneNode();
    root.setProperty(GraphvizMetaDataProvider.ITERATIONS_FACTOR, 0.25);
    expect(graphAttr(root, Command.DOT, 'mclimit')).toBe('"0.25"');
    expect(graphAttr(root, Command.DOT, 'nslimit')).toBe('"25.0"');
  });
});

describe('LayoutDotExporter.setEdgeLabels', () => {
  it('appends the generated label distance and angle defaults for a TAIL label', () => {
    const { root } = edgeWithLabel(EdgeLabelPlacement.TAIL);
    expect(edgeAttrs(root).slice(-2)).toEqual([
      [LABEL_DISTANCE, '"1.0"'],
      [LABEL_ANGLE, '"-25.0"'],
    ]);
  });

  it('skips a negative label distance but keeps the angle', () => {
    const { root, edge } = edgeWithLabel(EdgeLabelPlacement.HEAD);
    edge.setProperty(GraphvizMetaDataProvider.LABEL_DISTANCE, -0.5);
    edge.setProperty(GraphvizMetaDataProvider.LABEL_ANGLE, 12.5);
    const attrs = edgeAttrs(root);
    expect(attrs.some(([n]) => n === LABEL_DISTANCE)).toBe(false);
    expect(attrs.at(-1)).toEqual([LABEL_ANGLE, '"12.5"']);
  });

  it('adds neither for an edge whose labels are not HEAD or TAIL', () => {
    const { root } = edgeWithLabel(EdgeLabelPlacement.CENTER);
    expect(edgeAttrs(root).filter(([n]) => n === LABEL_DISTANCE || n === LABEL_ANGLE)).toEqual([]);
  });
});
