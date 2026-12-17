// SPDX-License-Identifier: EPL-2.0
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { beforeAll, describe, expect, it, vi } from 'vitest';
import { PENDING_TYPES } from '../../tools/melk/config.js';
import { generate } from '../../tools/melk/generate.js';
import type { RegistryCall } from '../../tools/melk/model-value.js';
import { NeatoModel } from '../../src/alg/graphviz/dot/transform/NeatoModel.js';
import { OverlapMode } from '../../src/alg/graphviz/dot/transform/OverlapMode.js';
import { CircoOptions } from '../../src/alg/graphviz/layouter/CircoOptions.js';
import { DotOptions } from '../../src/alg/graphviz/layouter/DotOptions.js';
import { FdpOptions } from '../../src/alg/graphviz/layouter/FdpOptions.js';
import { GraphvizMetaDataProvider } from '../../src/alg/graphviz/layouter/GraphvizMetaDataProvider.js';
import type { GraphvizRunner } from '../../src/alg/graphviz/layouter/GraphvizRunner.js';
import { NeatoOptions } from '../../src/alg/graphviz/layouter/NeatoOptions.js';
import { TwopiOptions } from '../../src/alg/graphviz/layouter/TwopiOptions.js';
import { LayoutMetaDataService } from '../../src/core/data/LayoutMetaDataService.js';
import type { ILayoutMetaDataProvider } from '../../src/core/data/ILayoutMetaDataProvider.js';
import type { IProperty } from '../../src/graph/properties/IProperty.js';
import { Property } from '../../src/graph/properties/Property.js';
import { diffCalls, dumpCalls, OPTION_MODEL_CALLS } from './helpers.js';
import { ALL_CALLS, optionIds, recordProvider } from './treeOptionsHelpers.js';

const OUTPUT_DIR = 'src/alg/graphviz/layouter';
const PACKAGE = 'org.eclipse.elk.alg.graphviz.layouter';
const PROVIDER_CLASS = `${PACKAGE}.GraphvizMetaDataProvider`;
const LAYOUT_PROVIDER_CLASS = `${PACKAGE}.GraphvizLayoutProvider`;
const REPOSITORY_ROOT = join(import.meta.dirname, '../..');
const ID_PREFIX = 'org.eclipse.elk.graphviz.';
const DUMPED_OPTIONS = [
  'adaptPortPositions',
  'concentrate',
  'epsilon',
  'iterationsFactor',
  'labelAngle',
  'labelDistance',
  'layerSpacingFactor',
  'maxiter',
  'neatoModel',
  'overlapMode',
];

interface AlgorithmCase {
  readonly className: string;
  readonly name: string;
  readonly factory: string;
  readonly create: (runner: GraphvizRunner) => ILayoutMetaDataProvider;
  readonly algorithmId: string;
  readonly algorithmClass: object;
}

/** The five algorithm classes in `.melk` order, which is the order `GraphvizMetaDataProvider.apply` applies them in. */
const ALGORITHMS: readonly AlgorithmCase[] = [
  {
    className: 'DotOptions',
    name: 'dot',
    factory: 'DotFactory',
    create: (r) => new DotOptions(r),
    algorithmId: DotOptions.ALGORITHM_ID,
    algorithmClass: DotOptions,
  },
  {
    className: 'NeatoOptions',
    name: 'neato',
    factory: 'NeatoFactory',
    create: (r) => new NeatoOptions(r),
    algorithmId: NeatoOptions.ALGORITHM_ID,
    algorithmClass: NeatoOptions,
  },
  {
    className: 'FdpOptions',
    name: 'fdp',
    factory: 'FdpFactory',
    create: (r) => new FdpOptions(r),
    algorithmId: FdpOptions.ALGORITHM_ID,
    algorithmClass: FdpOptions,
  },
  {
    className: 'TwopiOptions',
    name: 'twopi',
    factory: 'TwopiFactory',
    create: (r) => new TwopiOptions(r),
    algorithmId: TwopiOptions.ALGORITHM_ID,
    algorithmClass: TwopiOptions,
  },
  {
    className: 'CircoOptions',
    name: 'circo',
    factory: 'CircoFactory',
    create: (r) => new CircoOptions(r),
    algorithmId: CircoOptions.ALGORITHM_ID,
    algorithmClass: CircoOptions,
  },
];

const GENERATED_PATHS = ['GraphvizMetaDataProvider', ...ALGORITHMS.map((a) => a.className)].map(
  (name) => `${OUTPUT_DIR}/${name}.ts`,
);

/** Registering metadata never runs Graphviz. */
const stubRunner: GraphvizRunner = () => {
  throw new Error('the metadata must not call the Graphviz runner');
};

function registeredAlgorithms(calls: readonly RegistryCall[]): { id: string; factoryClass: string | null }[] {
  return calls.flatMap((call) =>
    call.call === 'registerAlgorithm' ? [{ id: call.data.id, factoryClass: call.data.factoryClass }] : [],
  );
}

/** The option supports an algorithm class registers: option id -> the default value it passes. */
function optionSupports(provider: ILayoutMetaDataProvider): Map<string, unknown> {
  const supports = new Map<string, unknown>();
  provider.apply({
    register: () => {},
    addDependency: () => {},
    addOptionSupport: (_algorithm, option, defaultValue) => {
      supports.set(option, defaultValue);
    },
  });
  return supports;
}

/** The static option getters of a generated algorithm class, by name. */
function optionGetters(algorithmClass: object): Map<string, IProperty<unknown>> {
  const getters = new Map<string, IProperty<unknown>>();
  for (const [name, descriptor] of Object.entries(Object.getOwnPropertyDescriptors(algorithmClass))) {
    if (descriptor.get === undefined) continue;
    const value: unknown = descriptor.get.call(algorithmClass);
    if (!(value instanceof Property)) throw new Error(`getter ${name} does not return a Property`);
    getters.set(name, value as IProperty<unknown>);
  }
  return getters;
}

describe('Graphviz options and GraphvizMetaDataProvider', () => {
  beforeAll(() => {
    LayoutMetaDataService.getInstance();
  });

  it('match what the generator emits for Graphviz (freshness)', async () => {
    const output = await generate({ bundles: ['Graphviz'], write: false });
    expect([...output.keys()].sort()).toEqual([...GENERATED_PATHS].sort());
    for (const path of GENERATED_PATHS) {
      expect(output.get(path)).toBe(readFileSync(join(REPOSITORY_ROOT, path), 'utf8'));
    }
  });

  it('records five algorithms in the dump, with the factory classes of the generated Java', () => {
    expect(registeredAlgorithms(dumpCalls(PROVIDER_CLASS, ALL_CALLS))).toEqual(
      ALGORITHMS.map((a) => ({
        id: `${ID_PREFIX}${a.name}`,
        factoryClass: `${PACKAGE}.${a.className}$${a.factory}`,
      })),
    );
  });

  it('registers the option model of the oracle dump: every id, default, bound, target and group', () => {
    const expected = dumpCalls(PROVIDER_CLASS, OPTION_MODEL_CALLS);
    expect(optionIds(expected)).toEqual(DUMPED_OPTIONS.map((name) => `${ID_PREFIX}${name}`));
    expect(expected.filter((call) => call.call !== 'registerOption')).toEqual([]);
    const optionCalls = recordProvider(new GraphvizMetaDataProvider(stubRunner)).filter((call) =>
      OPTION_MODEL_CALLS.includes(call.call),
    );
    expect(diffCalls(optionCalls, expected)).toBeNull();
  });

  it('no longer holds GraphvizLayoutProvider back (T7 ported it)', () => {
    expect(PENDING_TYPES).not.toContain(LAYOUT_PROVIDER_CLASS);
  });

  it('records the calls of GraphvizMetaDataProvider as (i) of metadata.json', () => {
    const expected = dumpCalls(PROVIDER_CLASS, ALL_CALLS);
    const calls = recordProvider(new GraphvizMetaDataProvider(stubRunner));
    expect(diffCalls(calls, expected)).toBeNull();
    expect(calls).toHaveLength(expected.length);
  });

  it.each(ALGORITHMS)('records the calls of $className as (i) of metadata.json', (algorithm) => {
    const dump = dumpCalls(`${PACKAGE}.${algorithm.className}`, ALL_CALLS);
    expect(registeredAlgorithms(dump).map((a) => a.id)).toEqual([`${ID_PREFIX}${algorithm.name}`]);
    const expected = dump;
    const calls = recordProvider(algorithm.create(stubRunner), new GraphvizMetaDataProvider(stubRunner));
    expect(diffCalls(calls, expected)).toBeNull();
    expect(calls).toHaveLength(expected.length);
    expect(algorithm.algorithmId).toBe(`${ID_PREFIX}${algorithm.name}`);
  });

  it('exposes the option constants with the dump ids, defaults and bounds', () => {
    const p = GraphvizMetaDataProvider;
    expect(p.ADAPT_PORT_POSITIONS.getId()).toBe(`${ID_PREFIX}adaptPortPositions`);
    expect(p.ADAPT_PORT_POSITIONS.getDefault()).toBe(true);
    expect(p.CONCENTRATE.getDefault()).toBe(false);
    expect(p.LABEL_ANGLE.getDefault()).toBe(-25);
    expect(p.LABEL_DISTANCE.getDefault()).toBe(1);
    expect(p.LABEL_DISTANCE.getLowerBound().compareTo(0)).toBe(0);
    expect(p.LAYER_SPACING_FACTOR.getDefault()).toBe(1);
    expect(p.MAXITER.getLowerBound().compareTo(1)).toBe(0);
    expect(p.NEATO_MODEL.getDefault()).toBe(NeatoModel.SHORTPATH);
    expect(p.OVERLAP_MODE.getDefault()).toBe(OverlapMode.PRISM);
    for (const bounded of [p.EPSILON, p.ITERATIONS_FACTOR, p.LAYER_SPACING_FACTOR]) {
      // ExclusiveBounds.greaterThan(0): 0 is not above the bound, any positive value is.
      expect(bounded.getLowerBound().compareTo(0)).toBeGreaterThan(0);
      expect(bounded.getLowerBound().compareTo(Number.MIN_VALUE)).toBeLessThan(0);
    }
  });

  it('exposes the per-algorithm defaults, the float epsilon of Neato included', () => {
    // NeatoOptions.java: `private static final double EPSILON_DEFAULT = 0.0001f;` (dump: 9.999999747378752E-5).
    expect(NeatoOptions.EPSILON.getDefault()).toBe(9.999999747378752e-5);
    expect(NeatoOptions.MAXITER.getDefault()).toBe(200);
    expect(FdpOptions.MAXITER.getDefault()).toBe(600);
    expect(DotOptions.ITERATIONS_FACTOR.getDefault()).toBe(1);
    expect(TwopiOptions.OVERLAP_MODE.getDefault()).toBe(OverlapMode.PRISM);
    expect(CircoOptions.CONCENTRATE.getDefault()).toBe(false);
  });

  it.each(ALGORITHMS)('exposes one $className getter per option support of the dump, with its default', (a) => {
    const dumped = dumpCalls(`${PACKAGE}.${a.className}`, ['addOptionSupport']).flatMap((call) =>
      call.call === 'addOptionSupport' ? [call.option] : [],
    );
    const getters = [...optionGetters(a.algorithmClass).values()];
    expect(getters.map((p) => p.getId()).sort()).toEqual([...dumped].sort());
    const supports = optionSupports(a.create(stubRunner));
    for (const property of getters) {
      expect(property.getDefault()).toEqual(supports.get(property.getId()));
    }
  });

  it('loads without a TDZ error when imported before CoreOptions', async () => {
    vi.resetModules();
    const module = await import('../../src/alg/graphviz/layouter/DotOptions.js');
    expect(module.DotOptions.ITERATIONS_FACTOR.getId()).toBe(`${ID_PREFIX}iterationsFactor`);
    const core = await import('../../src/core/options/CoreOptions.js');
    expect(core.CoreOptions).toBeDefined();
  });
});
