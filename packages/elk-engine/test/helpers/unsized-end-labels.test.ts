// SPDX-License-Identifier: EPL-2.0
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { describe, expect, it, vi } from 'vitest';
import { EndLabelPreprocessor } from '../../src/alg/layered/intermediate/EndLabelPreprocessor.js';
import { LayeredOptions } from '../../src/alg/layered/options/LayeredOptions.js';
import type { ILayoutProcessor } from '../../src/core/alg/ILayoutProcessor.js';
import { RecursiveGraphLayoutEngine } from '../../src/core/RecursiveGraphLayoutEngine.js';
import { CoreOptions } from '../../src/core/options/CoreOptions.js';
import { FixedLayouterOptions } from '../../src/core/options/FixedLayouterOptions.js';
import { type ILayoutExecutionListener, TestController } from '../../src/core/testing/TestController.js';
import { BasicProgressMonitor } from '../../src/core/util/BasicProgressMonitor.js';
import { EdgeLabelPlacement } from '../../src/core/options/EdgeLabelPlacement.js';
import { LayoutOptionProxy } from '../../src/core/util/internal/LayoutOptionProxy.js';
import { LayoutMetaDataService } from '../../src/core/data/LayoutMetaDataService.js';
import type { ElkLabel } from '../../src/graph/ElkLabel.js';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import { ElkGraphText } from '../../src/graph/text/ElkGraphText.js';
import { ElkGraphUtil } from '../../src/graph/util/ElkGraphUtil.js';
import { assertionsEnabled } from '../../src/java/lang/DevAssert.js';
import { assertionErrorOf } from './assertion-error-of.js';
import { loadCompoundRows, registerCompoundEnums } from './layered-compound-replay-rows.js';
import { runRow, type RunnableRow } from './layered-compound-replay-run.js';
import { registerLayered } from './layered-framework-replay.js';
import { loadLabelsRows, rowsByGroup } from './layered-labels-replay-rows.js';
import type { Factories } from './layered-phase-replay-ops.js';
import { prepareRoot } from './layered-phase-replay-rows.js';
import { isStopRow, type PipelineStopRow } from './layered-pipeline-replay-rows.js';
import { runRoutingPrefix } from './layered-routing-replay-ops.js';
import type { RoutingRow } from './layered-routing-replay-rows.js';
import {
  endLabelRuleListener,
  hasUnsizedEndLabel,
  layoutWithEndLabelRule,
  withEndLabelProcessorRule,
  withEndLabelRule,
} from './unsized-end-labels.js';
import { withAssertions } from './with-assertions.js';

const LABEL_WIDTH = 20;
const LABEL_HEIGHT = 10;

/** A root with two nodes inside `parent` (the root itself by default) and one edge between them, with one label. */
function labelled(
  placement: EdgeLabelPlacement | null,
  width: number,
  height: number,
  nestIn?: (root: ElkNode) => ElkNode,
): { root: ElkNode; label: ElkLabel } {
  const root = ElkGraphUtil.createGraph();
  const parent = nestIn === undefined ? root : nestIn(root);
  const edge = ElkGraphUtil.createSimpleEdge(ElkGraphUtil.createNode(parent), ElkGraphUtil.createNode(parent));
  const label = ElkGraphUtil.createLabelWithText('label', edge);
  label.setDimensions(width, height);
  if (placement !== null) {
    label.setProperty(CoreOptions.EDGE_LABELS_PLACEMENT, placement);
  }
  return { root, label };
}

describe('hasUnsizedEndLabel', () => {
  it('is false for a graph without labels', () => {
    const root = ElkGraphUtil.createGraph();
    ElkGraphUtil.createSimpleEdge(ElkGraphUtil.createNode(root), ElkGraphUtil.createNode(root));
    expect(hasUnsizedEndLabel(root)).toBe(false);
  });

  it('is false for a sized end label, HEAD or TAIL', () => {
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.HEAD, LABEL_WIDTH, LABEL_HEIGHT).root)).toBe(false);
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.TAIL, LABEL_WIDTH, LABEL_HEIGHT).root)).toBe(false);
  });

  it('is true for an end label without a width, without a height, or without both', () => {
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.TAIL, 0, LABEL_HEIGHT).root)).toBe(true);
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.TAIL, LABEL_WIDTH, 0).root)).toBe(true);
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.HEAD, 0, 0).root)).toBe(true);
  });

  it('counts a NaN or negative size as unsized (the negation of `width > 0 && height > 0`)', () => {
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.HEAD, Number.NaN, LABEL_HEIGHT).root)).toBe(true);
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.HEAD, LABEL_WIDTH, -1).root)).toBe(true);
  });

  it('is false for an unsized label that is no end label: CENTER, or no placement (the default is CENTER)', () => {
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.CENTER, 0, 0).root)).toBe(false);
    expect(hasUnsizedEndLabel(labelled(null, 0, 0).root)).toBe(false);
  });

  it('finds an unsized end label on an edge contained in a nested node', () => {
    const nested = (root: ElkNode): ElkNode => ElkGraphUtil.createNode(ElkGraphUtil.createNode(root));
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.HEAD, 0, 0, nested).root)).toBe(true);
    expect(hasUnsizedEndLabel(labelled(EdgeLabelPlacement.HEAD, LABEL_WIDTH, LABEL_HEIGHT, nested).root)).toBe(false);
  });

  it('ignores node and port labels', () => {
    const { root } = labelled(EdgeLabelPlacement.HEAD, LABEL_WIDTH, LABEL_HEIGHT);
    const node = root.getChildren().get(0);
    ElkGraphUtil.createLabelWithText('node', node).setProperty(
      CoreOptions.EDGE_LABELS_PLACEMENT,
      EdgeLabelPlacement.HEAD,
    );
    ElkGraphUtil.createLabelWithText('port', ElkGraphUtil.createPort(node)).setProperty(
      CoreOptions.EDGE_LABELS_PLACEMENT,
      EdgeLabelPlacement.TAIL,
    );
    expect(hasUnsizedEndLabel(root)).toBe(false);
  });

  it('reads a placement that is still an unresolved proxy, and leaves the proxy in place', () => {
    const { root, label } = labelled(null, 0, 0);
    const proxy = new LayoutOptionProxy('TAIL');
    label.getProperties().put(CoreOptions.EDGE_LABELS_PLACEMENT, proxy);
    expect(hasUnsizedEndLabel(root)).toBe(true);
    expect(label.getProperties().get(CoreOptions.EDGE_LABELS_PLACEMENT)).toBe(proxy);
  });
});

describe('withEndLabelRule', () => {
  it('runs the body with assertions off for a graph with an unsized end label, and restores the state', () => {
    const { root } = labelled(EdgeLabelPlacement.HEAD, 0, 0);
    withAssertions(true, () => {
      expect(withEndLabelRule(root, () => assertionsEnabled())).toBe(false);
      expect(assertionsEnabled()).toBe(true);
    });
  });

  it('leaves the switch alone for any other graph, on or off', () => {
    const { root } = labelled(EdgeLabelPlacement.HEAD, LABEL_WIDTH, LABEL_HEIGHT);
    expect(withAssertions(true, () => withEndLabelRule(root, () => assertionsEnabled()))).toBe(true);
    expect(withAssertions(false, () => withEndLabelRule(root, () => assertionsEnabled()))).toBe(false);
  });

  it('restores the state when the body throws', () => {
    const { root } = labelled(EdgeLabelPlacement.TAIL, 0, 0);
    withAssertions(true, () => {
      expect(() =>
        withEndLabelRule(root, () => {
          throw new RangeError('body');
        }),
      ).toThrow(RangeError);
      expect(assertionsEnabled()).toBe(true);
    });
  });
});

/** A vendored model whose unsized tail labels fire `EndLabelPreprocessor.java:377` in its own direction (DOWN). */
const FIRING_FIXTURE = path.join(
  import.meta.dirname,
  '..',
  'golden',
  'inputs',
  'labels',
  'tests',
  'layered',
  'edge_label_placement',
  'labelStacking_down_up.elkt',
);

function loadFiringFixture(): ElkNode {
  registerLayered();
  const { root, errors } = ElkGraphText.load(readFileSync(FIRING_FIXTURE, 'utf8'));
  expect(errors).toEqual([]);
  return root!;
}

/** One `layoutProcessorReady` the probe saw: the processor and the switch at that moment. */
interface ProbeEntry {
  readonly processor: ILayoutProcessor<unknown>;
  readonly enabled: boolean;
}

/** A listener that records the switch in `seen` each time a processor is about to run, and ignores the finish. */
const probeListener = (seen: ProbeEntry[]): ILayoutExecutionListener => ({
  layoutProcessorReady: (processor) => seen.push({ processor, enabled: assertionsEnabled() }),
  layoutProcessorFinished: () => undefined,
});

/** A layered controller with a probe listener that records the switch each time a processor is about to run. */
function probedController(): { controller: TestController; seen: ProbeEntry[] } {
  const controller = new TestController(LayeredOptions.ALGORITHM_ID);
  const seen: ProbeEntry[] = [];
  controller.addLayoutExecutionListener(probeListener(seen));
  return { controller, seen };
}

const layoutUnder = (root: ElkNode, controller: TestController): void => {
  new RecursiveGraphLayoutEngine().layout(root, controller, new BasicProgressMonitor());
};

/** A processor that is not `EndLabelPreprocessor`, for the listener's ignore arm. */
const OTHER_PROCESSOR: ILayoutProcessor<unknown> = { process: () => undefined };

/** An `EndLabelPreprocessor` as a listener receives it: `ElkLayered` hands processors over with the same cast. */
const END_LABEL_PREPROCESSOR = new EndLabelPreprocessor() as ILayoutProcessor<unknown>;

const isPreprocessorEntry = (entry: ProbeEntry): boolean => entry.processor instanceof EndLabelPreprocessor;

describe('the processor-scoped end-label rule', () => {
  it('starts from a fixture that a plain layout rejects at EndLabelPreprocessor with assertions on', () => {
    const root = loadFiringFixture();
    expect(hasUnsizedEndLabel(root)).toBe(true);
    const { controller, seen } = probedController();
    const error = assertionErrorOf(() => layoutUnder(root, controller));
    expect(error.message).toBe('');
    expect(seen.length).toBeGreaterThan(0);
    expect(seen.at(-1)?.processor).toBeInstanceOf(EndLabelPreprocessor);
  });

  it('switches assertions off only while EndLabelPreprocessor runs, and restores them after', () => {
    const root = loadFiringFixture();
    const controller = new TestController(LayeredOptions.ALGORITHM_ID);
    const seen: ProbeEntry[] = [];
    withAssertions(true, () => {
      withEndLabelProcessorRule(root, controller, () => {
        // Added after the rule's listener, so it reads the switch the rule left for each processor.
        controller.addLayoutExecutionListener(probeListener(seen));
        layoutUnder(root, controller);
      });
      expect(assertionsEnabled()).toBe(true);
    });
    const preprocessor = seen.filter(isPreprocessorEntry);
    const others = seen.filter((entry) => !isPreprocessorEntry(entry));
    expect(preprocessor.map((entry) => entry.enabled)).toEqual([false]);
    expect(others.length).toBeGreaterThan(0);
    expect(others.every((entry) => entry.enabled)).toBe(true);
  });

  it('lays the fixture out through layoutWithEndLabelRule with assertions on, as the JVM without -ea does', () => {
    const root = loadFiringFixture();
    withAssertions(true, () => {
      layoutWithEndLabelRule(root);
      expect(assertionsEnabled()).toBe(true);
    });
    // `test/golden/refs/java/layered-labels.json`, row `full/labels/edge_label_placement-labelStacking_down_up/default`.
    const [first, second] = [root.getChildren().get(0), root.getChildren().get(1)];
    expect([root.getWidth(), root.getHeight()]).toEqual([28, 68]);
    expect([first.getIdentifier(), first.getX(), first.getY()]).toEqual(['N1', 12, 12]);
    expect([second.getIdentifier(), second.getX(), second.getY()]).toEqual(['N2', 12, 56]);
    const labels = [...root.getContainedEdges().get(0).getLabels()];
    expect(labels.map((label) => [label.getX(), label.getY()])).toEqual([
      ...Array.from({ length: 3 }, () => [15, 34]),
      ...Array.from({ length: 3 }, () => [15, 14]),
      ...Array.from({ length: 3 }, () => [15, 54]),
    ]);
  });

  it('restores the saved value, not true: off stays off after EndLabelPreprocessor finishes', () => {
    const listener = endLabelRuleListener();
    const preprocessor = END_LABEL_PREPROCESSOR;
    withAssertions(false, () => {
      listener.layoutProcessorReady(preprocessor, null, true);
      expect(assertionsEnabled()).toBe(false);
      listener.layoutProcessorFinished(preprocessor, null, true);
      expect(assertionsEnabled()).toBe(false);
    });
    withAssertions(true, () => {
      listener.layoutProcessorReady(preprocessor, null, false);
      expect(assertionsEnabled()).toBe(false);
      listener.layoutProcessorFinished(preprocessor, null, false);
      expect(assertionsEnabled()).toBe(true);
    });
  });

  it('restores the switch on entry when the body throws inside a simulated processor run', () => {
    const { root } = labelled(EdgeLabelPlacement.TAIL, 0, 0);
    const controller = new TestController(LayeredOptions.ALGORITHM_ID);
    const listener = endLabelRuleListener();
    withAssertions(true, () => {
      expect(() =>
        withEndLabelProcessorRule(root, controller, () => {
          listener.layoutProcessorReady(END_LABEL_PREPROCESSOR, null, true);
          expect(assertionsEnabled()).toBe(false);
          throw new RangeError('processor');
        }),
      ).toThrow(RangeError);
      expect(assertionsEnabled()).toBe(true);
    });
  });

  it('restores the switch on entry when EndLabelPreprocessor throws inside a real layout', () => {
    const root = loadFiringFixture();
    const controller = new TestController(LayeredOptions.ALGORITHM_ID);
    const thrown = new RangeError('inside EndLabelPreprocessor');
    const seen: boolean[] = [];
    withAssertions(true, () => {
      expect(() =>
        withEndLabelProcessorRule(root, controller, () => {
          // After the rule's listener: the switch is already off when this throws for the processor.
          controller.addLayoutExecutionListener({
            layoutProcessorReady: (processor) => {
              if (processor instanceof EndLabelPreprocessor) {
                seen.push(assertionsEnabled());
                throw thrown;
              }
            },
            layoutProcessorFinished: () => undefined,
          });
          layoutUnder(root, controller);
        }),
      ).toThrow(thrown);
      expect(assertionsEnabled()).toBe(true);
    });
    expect(seen).toEqual([false]);
  });

  it('adds no listener to any controller and leaves the switch alone for a graph whose end labels are sized', () => {
    const { root } = labelled(EdgeLabelPlacement.HEAD, LABEL_WIDTH, LABEL_HEIGHT);
    const { controller, seen } = probedController();
    registerLayered();
    root.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
    // On the prototype, after the probe joined: sees the given controller and any controller the helpers build.
    const added = vi.spyOn(TestController.prototype, 'addLayoutExecutionListener');
    try {
      withAssertions(true, () => {
        withEndLabelProcessorRule(root, controller, () => layoutUnder(root, controller));
        layoutWithEndLabelRule(root);
      });
      expect(added).not.toHaveBeenCalled();
    } finally {
      added.mockRestore();
    }
    const preprocessor = seen.filter(isPreprocessorEntry);
    expect(preprocessor.map((entry) => entry.enabled)).toEqual([true]);
    expect(seen.every((entry) => entry.enabled)).toBe(true);
  });

  it('selects a non-layered graph but never installs the layered controller, so its asserts stay live', () => {
    const { root } = labelled(EdgeLabelPlacement.TAIL, 0, 0);
    root.setProperty(CoreOptions.ALGORITHM, FixedLayouterOptions.ALGORITHM_ID);
    expect(hasUnsizedEndLabel(root)).toBe(true);
    const added = vi.spyOn(TestController.prototype, 'addLayoutExecutionListener');
    const installed = vi.spyOn(TestController.prototype, 'install');
    try {
      withAssertions(true, () => {
        layoutWithEndLabelRule(root);
        expect(assertionsEnabled()).toBe(true);
      });
      expect(added).toHaveBeenCalledTimes(1);
      expect(installed).not.toHaveBeenCalled();
    } finally {
      added.mockRestore();
      installed.mockRestore();
    }
  });

  it('ignores every processor other than EndLabelPreprocessor', () => {
    const listener = endLabelRuleListener();
    for (const enabled of [true, false]) {
      withAssertions(enabled, () => {
        listener.layoutProcessorReady(OTHER_PROCESSOR, null, true);
        expect(assertionsEnabled()).toBe(enabled);
        listener.layoutProcessorFinished(OTHER_PROCESSOR, null, true);
        expect(assertionsEnabled()).toBe(enabled);
      });
    }
  });
});

/** The `INCLUDE_CHILDREN` compound row whose model has unsized end labels on several levels. */
const COMPOUND_UNSIZED_ROW = 'full/include-children/edge_label_placement-hierarchy01/default';
/** The labels model row that runs `END_LABEL_PREPROCESSOR` on the firing fixture (its recorded prefix ends there). */
const ROUTING_UNSIZED_ROW = 'models/edge_label_placement-labelStacking_down_up/root/END_LABEL_PREPROCESSOR/default';
const PRE_ENTRY = 'END_LABEL_PREPROCESSOR';

/**
 * Runs `row` through `runRow` and records the switch inside every `EndLabelPreprocessor.process` call and at every
 * hierarchical stop the recorder takes (those stops are other processors: `CompoundGraphPreprocessor` and the like).
 */
function switchInRun(row: RunnableRow): { preprocessor: boolean[]; stops: boolean[] } {
  const preprocessor: boolean[] = [];
  const stops: boolean[] = [];
  const process = EndLabelPreprocessor.prototype.process;
  const spy = vi.spyOn(EndLabelPreprocessor.prototype, 'process').mockImplementation(function (
    this: EndLabelPreprocessor,
    graph,
    monitor,
  ) {
    preprocessor.push(assertionsEnabled());
    process.call(this, graph, monitor);
  });
  try {
    runRow(row, {
      wantTree: () => {
        stops.push(assertionsEnabled());
        return false;
      },
    });
  } finally {
    spy.mockRestore();
  }
  return { preprocessor, stops };
}

const compoundUnsizedRow = (): RunnableRow => {
  registerLayered();
  registerCompoundEnums();
  return loadCompoundRows().find((candidate) => candidate.id === COMPOUND_UNSIZED_ROW) as unknown as RunnableRow;
};

/** Factories whose every processor and phase only records its prefix entry and the switch at that moment. */
function probeFactories(seen: [string, boolean][]): Factories {
  const probe = (entry: string): ILayoutProcessor<never> => ({
    process: () => {
      seen.push([entry, assertionsEnabled()]);
    },
  });
  return { createProcessor: probe, createPhase: (phase, strategy) => probe(`${phase}/${strategy}`) };
}

const routingRows = (): PipelineStopRow[] =>
  rowsByGroup('models', loadLabelsRows())
    .filter(isStopRow)
    .filter((row) => (row.prefix ?? []).includes(PRE_ENTRY));

describe("the runners' wiring of the processor-scoped end-label rule", () => {
  it('runRow switches assertions off only inside EndLabelPreprocessor, on every level of a compound row', () => {
    const row = compoundUnsizedRow();
    const { preprocessor, stops } = withAssertions(true, () => {
      const result = switchInRun(row);
      expect(assertionsEnabled()).toBe(true);
      return result;
    });
    expect(preprocessor.length).toBeGreaterThan(1);
    expect(preprocessor.every((enabled) => !enabled)).toBe(true);
    expect(stops.length).toBeGreaterThan(0);
    expect(stops.every((enabled) => enabled)).toBe(true);
  });

  it('runRow restores the switch and propagates the error when EndLabelPreprocessor throws', () => {
    const row = compoundUnsizedRow();
    const thrown = new RangeError('inside EndLabelPreprocessor');
    const seen: boolean[] = [];
    const spy = vi.spyOn(EndLabelPreprocessor.prototype, 'process').mockImplementation(() => {
      seen.push(assertionsEnabled());
      throw thrown;
    });
    try {
      withAssertions(true, () => {
        expect(() => runRow(row)).toThrow(thrown);
        expect(assertionsEnabled()).toBe(true);
      });
    } finally {
      spy.mockRestore();
    }
    expect(seen).toEqual([false]);
  });

  it('runRoutingPrefix runs only the END_LABEL_PREPROCESSOR entry with assertions off', () => {
    LayoutMetaDataService.initElkReflect();
    const row = routingRows().find((candidate) => candidate.id === ROUTING_UNSIZED_ROW)!;
    expect(row.prefix!.length).toBeGreaterThan(1);
    const seen: [string, boolean][] = [];
    withAssertions(true, () => {
      runRoutingPrefix(row as unknown as RoutingRow, probeFactories(seen));
      expect(assertionsEnabled()).toBe(true);
    });
    expect(seen.map(([entry]) => entry)).toEqual(row.prefix);
    expect(seen.map(([entry, enabled]) => enabled === (entry !== PRE_ENTRY))).toEqual(seen.map(() => true));
  });

  it('runRoutingPrefix runs every entry with the suite setting for a model whose end labels are sized', () => {
    LayoutMetaDataService.initElkReflect();
    const row = routingRows().find((candidate) => !hasUnsizedEndLabel(prepareRoot(candidate)))!;
    const seen: [string, boolean][] = [];
    withAssertions(true, () => runRoutingPrefix(row as unknown as RoutingRow, probeFactories(seen)));
    expect(seen.map(([entry]) => entry)).toContain(PRE_ENTRY);
    expect(seen.every(([, enabled]) => enabled)).toBe(true);
  });
});
