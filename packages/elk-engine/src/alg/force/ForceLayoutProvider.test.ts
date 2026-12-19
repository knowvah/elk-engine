// SPDX-License-Identifier: EPL-2.0
// Branches of ForceLayoutProvider.java that no recorded row reaches (the recorder never uses randomSeed 0). Each expectation is read off
// the Java, the line is named in the test.
import { afterEach, describe, expect, it, vi } from 'vitest';
import { rootOf } from '../../../test/helpers/null-unboxing.js';
import { LayoutMetaDataService } from '../../core/data/LayoutMetaDataService.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { NullElkProgressMonitor } from '../../core/util/NullElkProgressMonitor.js';
import { Random } from '../../java/util/Random.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ForceLayoutProvider } from './ForceLayoutProvider.js';
import { FGraph } from './graph/FGraph.js';
import { EadesModel } from './model/EadesModel.js';
import { FruchtermanReingoldModel } from './model/FruchtermanReingoldModel.js';
import { ForceMetaDataProvider } from './options/ForceMetaDataProvider.js';
import { ForceModelStrategy } from './options/ForceModelStrategy.js';
import { ForceOptions } from './options/ForceOptions.js';
import { InternalProperties } from './options/InternalProperties.js';

/** `ForceLayoutProvider` with its two private steps made callable. */
interface Steps {
  setOptions(fgraph: FGraph, parent: ElkNode | null): void;
  updateModel(strategy: ForceModelStrategy): void;
  forceModel: unknown;
}
const stepsOf = (provider: ForceLayoutProvider): Steps => provider as unknown as Steps;

afterEach(() => {
  vi.restoreAllMocks();
});

describe('ForceLayoutProvider.setOptions', () => {
  it('seeds the generator with the option value (ForceLayoutProvider.java:93)', () => {
    const graph = new FGraph();
    graph.setProperty(ForceOptions.RANDOM_SEED, 42);
    stepsOf(new ForceLayoutProvider()).setOptions(graph, null);
    expect(graph.getProperty(InternalProperties.RANDOM).nextDouble()).toBe(new Random(42).nextDouble());
  });

  it('uses the default constructor for randomSeed 0 (ForceLayoutProvider.java:91)', () => {
    const SEED = 2 ** 40;
    vi.spyOn(Math, 'random').mockReturnValue(SEED / 2 ** 48);
    const graph = new FGraph();
    graph.setProperty(ForceOptions.RANDOM_SEED, 0);
    stepsOf(new ForceLayoutProvider()).setOptions(graph, null);
    const drawn = graph.getProperty(InternalProperties.RANDOM).nextDouble();
    expect(drawn).toBe(new Random(SEED).nextDouble());
    expect(drawn).not.toBe(new Random(0).nextDouble());
  });
});

describe('ForceLayoutProvider.updateModel', () => {
  it('keeps the model it has while the strategy is unchanged and replaces it otherwise (ForceLayoutProvider.java:108-117)', () => {
    const provider = new ForceLayoutProvider();
    const steps = stepsOf(provider);
    steps.updateModel(ForceModelStrategy.EADES);
    const eades = steps.forceModel;
    expect(eades).toBeInstanceOf(EadesModel);
    steps.updateModel(ForceModelStrategy.EADES);
    expect(steps.forceModel).toBe(eades);
    steps.updateModel(ForceModelStrategy.FRUCHTERMAN_REINGOLD);
    const fr = steps.forceModel;
    expect(fr).toBeInstanceOf(FruchtermanReingoldModel);
    steps.updateModel(ForceModelStrategy.FRUCHTERMAN_REINGOLD);
    expect(steps.forceModel).toBe(fr);
    steps.updateModel(ForceModelStrategy.EADES);
    expect(steps.forceModel).not.toBe(eades);
  });
});

describe('a port border offset whose value is null (#220)', () => {
  // The control of `alg/layered/LayeredNullUnboxing.test.ts`: `ElkGraphAdapters` answers the offset through a proxy
  // with the default 0.0, so the null is never unboxed. JVM run of `port-force.elkt` in
  // `plans/layered-null-unboxing/probes/graphs-bundles/`.
  it('lays the graph out as the oracle does', () => {
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new ForceMetaDataProvider());
    const root = rootOf(`algorithm: force
node a { layout [ size: 30, 30 ]
  portConstraints: FIXED_ORDER
  nodeSize.constraints: "PORTS"
  port p { layout [ size: 5, 5 ] ^port.side: NORTH ^port.borderOffset: null }
}
node b { layout [ size: 30, 30 ] }
edge a.p -> b`);
    new RecursiveGraphLayoutEngine().layout(root, new NullElkProgressMonitor());
    // Code review: exact equality on a force layout double of the oracle; the AD-4 bar is 1e-6. Revisit if this fails
    // on another V8 or platform.
    expect([root.getWidth(), root.getHeight()]).toEqual([179.28106814765405, 130]);
  });
});
