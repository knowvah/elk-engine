// SPDX-License-Identifier: EPL-2.0
import { fileURLToPath } from 'node:url';
import { describe, expect, it } from 'vitest';
import { KVector } from '../../src/core/math/KVector.js';
import { KVectorChain } from '../../src/core/math/KVectorChain.js';
import { LayoutOptionProxy } from '../../src/core/util/internal/LayoutOptionProxy.js';
import { Property } from '../../src/graph/properties/Property.js';
import { Random } from '../../src/java/util/Random.js';
import { LGraph } from '../../src/alg/layered/graph/LGraph.js';
import type { LNode } from '../../src/alg/layered/graph/LNode.js';
import { LPort } from '../../src/alg/layered/graph/LPort.js';
import { InternalProperties } from '../../src/alg/layered/options/InternalProperties.js';
import { Spacings } from '../../src/alg/layered/options/Spacings.js';
import { CANONICAL_NAN_HEX, NEGATIVE_NAN } from './double-hex.js';
import { addNode } from './lgraph-builders.js';
import { dumpLGraph, encodeHex } from './layered-framework-replay.js';
import { createLabelManager } from './layered-labels-replay-ops.js';
import { loadRows } from './layered-phase-replay-rows.js';
import { Ctx } from './layered-site-replay-context.js';

const CHAIN_PROPERTY_ID = InternalProperties.ORIGINAL_BENDPOINTS.getId();

/** The properties the dump holds for the only node of a graph whose node carries `chain`. */
function nodeProperties(chain: KVectorChain): Record<string, unknown> {
  const graph = new LGraph();
  const node = addNode(graph);
  node.setProperty(InternalProperties.ORIGINAL_BENDPOINTS, chain);
  return dumpLGraph(graph).graphs[0]?.layerlessNodes[0]?.properties as Record<string, unknown>;
}

describe('dumpLGraph: KVectorChain property values', () => {
  it("encodes a two-point chain as a list of KVector objects, the recorder's shape", () => {
    const chain = new KVectorChain(new KVector(1.5, -2), new KVector(0, 4.25));
    expect(nodeProperties(chain)[CHAIN_PROPERTY_ID]).toEqual({
      t: 'list',
      c: 'KVectorChain',
      items: [
        { t: 'obj', c: 'KVector', fields: { x: { t: 'number', v: 1.5 }, y: { t: 'number', v: -2 } } },
        { t: 'obj', c: 'KVector', fields: { x: { t: 'number', v: 0 }, y: { t: 'number', v: 4.25 } } },
      ],
    });
  });

  it('encodes an empty chain with no items', () => {
    expect(nodeProperties(new KVectorChain())[CHAIN_PROPERTY_ID]).toEqual({ t: 'list', c: 'KVectorChain', items: [] });
  });
});

describe('NaN sign (issue #72)', () => {
  it('encodes both NaN signs as the one canonical NaN', () => {
    expect(encodeHex(NEGATIVE_NAN)).toBe(CANONICAL_NAN_HEX);
    expect(encodeHex(NaN)).toBe(CANONICAL_NAN_HEX);
  });
});

/** The encoding `dumpLGraph` gives `value`, set as a property of the graph it dumps (`g0`). */
function dumpedValue(value: unknown, graph = new LGraph()): unknown {
  const property = new Property<unknown>('opaque');
  graph.setProperty(property, value);
  return dumpLGraph(graph).graphs[0]?.properties[property.getId()];
}

/** `value` as the only item of `levels` nested arrays. */
function nested(value: unknown, levels: number): unknown {
  return levels === 0 ? value : [nested(value, levels - 1)];
}

/** The encoding `levels` lists down in an encoded `nested` value. */
function innermost(encoded: unknown, levels: number): unknown {
  return levels === 0 ? encoded : innermost((encoded as { readonly items: readonly unknown[] }).items[0], levels - 1);
}

/** The graph properties of a recorded whole-graph dump that holds a `Random` and a `Spacings`. */
function recordedGraphProperties(): Readonly<Record<string, unknown>> {
  const file = fileURLToPath(new URL('../golden/refs/java/layered-phases.json', import.meta.url));
  const row = loadRows(file).find(({ id }) => id === 'scenarios/GreedyCycleBreaker/cycle');
  return row?.expected.dump?.graphs[0]?.properties as Readonly<Record<string, unknown>>;
}

const HASH_MAP_FORM = { class: 'java.util.HashMap' };
const RANDOM_FORM = { class: 'java.util.Random' };
/** Not recorded: no ref holds a proxy. From `Encoder.object` on the one field of `LayoutOptionProxy.java:30`. */
const proxyForm = (value: unknown): unknown => ({ t: 'obj', c: 'LayoutOptionProxy', fields: { value } });
const PROXY_FORM = proxyForm({ t: 'string', v: '2.5' });
const NULL_PROXY_FORM = proxyForm(null);
const LABEL_MANAGER_FORM = { class: 'LayeredLabelsVectors$ShrinkWidthManager' };
const SPACING_TABLE_FORM = { class: '[[Lorg.eclipse.elk.graph.properties.IProperty;' };
const SPACINGS_FORM = {
  t: 'obj',
  c: 'Spacings',
  fields: {
    graph: { ref: 'g0' },
    nodeTypeSpacingOptionsHorizontal: SPACING_TABLE_FORM,
    nodeTypeSpacingOptionsVertical: SPACING_TABLE_FORM,
  },
};

describe('dumpLGraph: values without a structural encoding (issues #144, #158)', () => {
  it('names a Map by the HashMap it stands for (AD-10)', () => {
    const graph = new LGraph();
    const node = addNode(graph);
    node.setProperty(InternalProperties.TARGET_NODE_MODEL_ORDER, new Map<LNode, number>([[node, 1]]));
    const properties = dumpLGraph(graph).graphs[0]?.layerlessNodes[0]?.properties;
    expect(properties?.[InternalProperties.TARGET_NODE_MODEL_ORDER.getId()]).toEqual(HASH_MAP_FORM);
  });

  it('names a Random by its Java class, as recorded', () => {
    expect(recordedGraphProperties()[InternalProperties.RANDOM.getId()]).toEqual(RANDOM_FORM);
    expect(dumpedValue(new Random(1))).toEqual(RANDOM_FORM);
  });

  it('encodes a Spacings by its three fields, as recorded', () => {
    const graph = new LGraph();
    expect(recordedGraphProperties()[InternalProperties.SPACINGS.getId()]).toEqual(SPACINGS_FORM);
    expect(dumpedValue(new Spacings(graph), graph)).toEqual(SPACINGS_FORM);
  });

  it('encodes a LayoutOptionProxy by its serialized value', () => {
    expect(dumpedValue(new LayoutOptionProxy('2.5'))).toEqual(PROXY_FORM);
    expect(dumpedValue(new LayoutOptionProxy(null))).toEqual(NULL_PROXY_FORM);
  });

  it('names a port outside the dumped graph by its simple class name', () => {
    expect(dumpedValue(new LPort())).toEqual({ class: 'LPort' });
  });

  it("names the labels vectors' label manager by the recorder's class name", () => {
    expect(dumpedValue(createLabelManager('shrink-width'))).toEqual(LABEL_MANAGER_FORM);
  });

  it('names a value past the depth bound of 8 by its class only', () => {
    expect(innermost(dumpedValue(nested(new LayoutOptionProxy('2.5'), 7)), 7)).toEqual(PROXY_FORM);
    expect(innermost(dumpedValue(nested(new LayoutOptionProxy('2.5'), 9)), 9)).toEqual({ class: 'LayoutOptionProxy' });
    expect(innermost(dumpedValue(nested(new Map(), 9)), 9)).toEqual(HASH_MAP_FORM);
  });
});

// `changed` compares an import dump (dumpLGraph) with Ctx.encode by JSON text: both must name a value alike.
describe('Ctx.encode: the same forms as dumpLGraph', () => {
  it.each([
    ['Map', new Map([['key', 1]]), HASH_MAP_FORM],
    ['Random', new Random(1), RANDOM_FORM],
    ['LayoutOptionProxy', new LayoutOptionProxy('2.5'), PROXY_FORM],
    ['LayoutOptionProxy without a value', new LayoutOptionProxy(null), NULL_PROXY_FORM],
    ['label manager', createLabelManager('shrink-width'), LABEL_MANAGER_FORM],
  ])('%s', (_name, value, form) => {
    expect(new Ctx({}).encode(value, 0)).toEqual(form);
    expect(JSON.stringify(new Ctx({}).encode(value, 0))).toBe(JSON.stringify(dumpedValue(value)));
  });

  it('names a value past the depth bound of 8 by its class only', () => {
    expect(new Ctx({}).encode(new LayoutOptionProxy('2.5'), 7)).toEqual(PROXY_FORM);
    expect(new Ctx({}).encode(new LayoutOptionProxy('2.5'), 9)).toEqual({ class: 'LayoutOptionProxy' });
    expect(new Ctx({}).encode(new Map(), 9)).toEqual(HASH_MAP_FORM);
  });

  it('Spacings', () => {
    const graph = new LGraph();
    const ctx = new Ctx({});
    ctx.bind(graph, 'g0');
    const spacings = new Spacings(graph);
    expect(ctx.encode(spacings, 0)).toEqual(SPACINGS_FORM);
    expect(JSON.stringify(ctx.encode(spacings, 0))).toBe(JSON.stringify(dumpedValue(spacings, graph)));
  });
});
