// SPDX-License-Identifier: EPL-2.0
// The rule of issue #127 for `EndLabelPreprocessor.java:377` (`assert labelCellRect.height > 0 &&
// labelCellRect.width > 0`): an end label without a size has an empty label cell, so a JVM under `-ea` rejects the
// model, while the recorded rows pin what a JVM without `-ea` lays out. A replay runs such a model with assertions
// off where that assert can fire, and every other model with the suite's setting. Two forms (issue #138):
// - `withEndLabelRule`, the whole body with assertions off: for a replay step that runs that one processor;
// - `withEndLabelProcessorRule` and `layoutWithEndLabelRule`, for a full layout: assertions are off only while
//   `EndLabelPreprocessor` runs (a `TestController` listener), and live for every other processor.
import { EndLabelPreprocessor } from '../../src/alg/layered/intermediate/EndLabelPreprocessor.js';
import { LayeredOptions } from '../../src/alg/layered/options/LayeredOptions.js';
import { RecursiveGraphLayoutEngine } from '../../src/core/RecursiveGraphLayoutEngine.js';
import type { ILayoutProcessor } from '../../src/core/alg/ILayoutProcessor.js';
import { CoreOptions } from '../../src/core/options/CoreOptions.js';
import { EdgeLabelPlacement } from '../../src/core/options/EdgeLabelPlacement.js';
import { type ILayoutExecutionListener, TestController } from '../../src/core/testing/TestController.js';
import { BasicProgressMonitor } from '../../src/core/util/BasicProgressMonitor.js';
import type { ElkLabel } from '../../src/graph/ElkLabel.js';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import { isPropertyValueProxy } from '../../src/graph/properties/IPropertyValueProxy.js';
import { assertionsEnabled, setAssertionsEnabled } from '../../src/java/lang/DevAssert.js';
import { withAssertions } from './with-assertions.js';

/**
 * The label's `EDGE_LABELS_PLACEMENT` is `HEAD` or `TAIL`: what the layered importer treats as an end label
 * (`ElkGraphImporterEdges.ts`, `transformEdgeLabels`). Read from the property map, not through `getProperty`, which
 * would store the resolved value of a proxy on the label.
 */
function isEndLabel(label: ElkLabel): boolean {
  const stored: unknown = label.getProperties().get(CoreOptions.EDGE_LABELS_PLACEMENT);
  const placement = isPropertyValueProxy(stored) ? stored.resolveValue(CoreOptions.EDGE_LABELS_PLACEMENT) : stored;
  return placement === EdgeLabelPlacement.HEAD || placement === EdgeLabelPlacement.TAIL;
}

/** The negation of the Java assert's shape, so a `NaN` size counts as unsized. */
const isUnsized = (label: ElkLabel): boolean => !(label.getWidth() > 0 && label.getHeight() > 0);

/**
 * Whether some label of an edge anywhere in the graph (the edges `root` contains and those every descendant node
 * contains) is an end label without a size. Evaluate it on the root a runner is about to lay out, after the row's
 * options are applied: the placement is a property of the label, and a row's options can set it.
 */
export function hasUnsizedEndLabel(root: ElkNode): boolean {
  const ownEdges = [...root.getContainedEdges()];
  return (
    ownEdges.some((edge) => [...edge.getLabels()].some((label) => isEndLabel(label) && isUnsized(label))) ||
    [...root.getChildren()].some(hasUnsizedEndLabel)
  );
}

/** Runs `body` with assertions off when `root` has an unsized end label, and unchanged otherwise. */
export function withEndLabelRule<T>(root: ElkNode, body: () => T): T {
  return hasUnsizedEndLabel(root) ? withAssertions(false, body) : body();
}

const isEndLabelPreprocessor = (processor: ILayoutProcessor<unknown>): boolean =>
  processor instanceof EndLabelPreprocessor;

/**
 * A listener that switches assertions off when an `EndLabelPreprocessor` is about to run, and puts back the value it
 * saved when that processor finishes. It ignores every other processor. A processor that throws never fires
 * `layoutProcessorFinished`; `withEndLabelProcessorRule` restores the switch in that case.
 */
export function endLabelRuleListener(): ILayoutExecutionListener {
  let saved = assertionsEnabled();
  return {
    layoutProcessorReady: (processor) => {
      if (isEndLabelPreprocessor(processor)) {
        saved = assertionsEnabled();
        setAssertionsEnabled(false);
      }
    },
    layoutProcessorFinished: (processor) => {
      if (isEndLabelPreprocessor(processor)) {
        setAssertionsEnabled(saved);
      }
    },
  };
}

/**
 * Runs `body`, a layout through `controller`, with #127's rule scoped to `EndLabelPreprocessor` when `root` has an
 * unsized end label: the rule's listener joins `controller`, and the switch is restored to its value on entry however
 * `body` ends. Any other root runs `body` with nothing touched. The listener cannot be taken off again (the ported
 * `removeLayoutExecutionListener` adds, an upstream bug kept), so `controller` must serve this one run only.
 */
export function withEndLabelProcessorRule<T>(root: ElkNode, controller: TestController, body: () => T): T {
  if (!hasUnsizedEndLabel(root)) {
    return body();
  }
  // Code review: endLabelRuleListener cannot be removed from a TestController, so reusing one controller stacks
  // listeners and can leave the assert switch off after the processor. Revisit if a caller shares a controller
  // across runs (e.g. env.around invoking layout twice).
  controller.addLayoutExecutionListener(endLabelRuleListener());
  // The switch's value on entry, set again (a no-op) and restored however `body` ends.
  return withAssertions(assertionsEnabled(), body);
}

/**
 * Lays `root` out through `RecursiveGraphLayoutEngine`. A root without an unsized end label runs as before, with no
 * controller. A root with one runs through a fresh layered `TestController` under `withEndLabelProcessorRule`, so only
 * `EndLabelPreprocessor` runs with assertions off. Selection is by `hasUnsizedEndLabel`, effect by algorithm: the
 * engine installs a layered controller only on a layered level, so a selected graph laid out by another algorithm
 * hears no notification and runs under the caller's switch throughout (no other algorithm runs that processor).
 */
export function layoutWithEndLabelRule(root: ElkNode): void {
  // Code review: the assert switch is process-global and this helper flips it mid-layout, so it is only safe for
  // synchronous layouts and is restored in finally on abnormal exit. Revisit if a layout becomes async or tests in
  // one file run concurrently.
  const engine = new RecursiveGraphLayoutEngine();
  if (!hasUnsizedEndLabel(root)) {
    engine.layout(root, new BasicProgressMonitor());
    return;
  }
  const controller = new TestController(LayeredOptions.ALGORITHM_ID);
  withEndLabelProcessorRule(root, controller, () => engine.layout(root, controller, new BasicProgressMonitor()));
}
