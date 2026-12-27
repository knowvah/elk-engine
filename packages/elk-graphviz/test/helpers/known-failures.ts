// SPDX-License-Identifier: EPL-2.0
// The recorded calls whose dot-engine answer is outside AD-17's bar, each with its cause (docs/conformance.md, "Graphviz
// end to end"). The bar is not widened for them. A listed call that meets the bar fails the suite: take it off the list.

/**
 * Graphviz measures the label with Pango and the fonts of the machine, dot-engine with built-in metrics. Shown with the
 * real 16.1.2: without its Pango plugin its answers equal dot-engine's (except where DELAUNAY applies too).
 */
export const TEXT_METRICS = 'text metrics: dot-engine measures labels without the fonts of the machine';

/**
 * `overlap=prism` triangulates the nodes. Graphviz 16.1.2 uses GTS, which leaves out some hull edges and picks its own
 * diagonal for points on one circle. dot-engine 2.23.0 ports the exact triangulation that is proposed upstream in its place
 * (graphviz!5266 to !5269). Temporary: when a Graphviz release has it, pin it, capture the fixtures again and shorten the
 * list.
 */
export const DELAUNAY =
  'overlap=prism: dot-engine has the exact Delaunay triangulation proposed upstream, Graphviz 16.1.2 uses GTS';

/** `<fixture file name without extension>` to the causes. */
export const KNOWN_FAILURES: Readonly<Record<string, readonly string[]>> = {
  'edge-labels.layouter-dot': [TEXT_METRICS],
  'edge-labels.layouter-dot-labels': [TEXT_METRICS],
  'edge-labels.layouter-dot-label-distance': [TEXT_METRICS],
  'edge-labels.layouter-dot-label-distance-2': [TEXT_METRICS],
  'edge-labels-right.layouter-dot': [TEXT_METRICS],
  'edge-labels-right.layouter-dot-labels': [TEXT_METRICS],
  'edge-labels.layouter-neato': [TEXT_METRICS, DELAUNAY],
  'edge-labels.layouter-circo': [TEXT_METRICS, DELAUNAY],
  'edge-labels.layouter-twopi': [TEXT_METRICS, DELAUNAY],
  'flat-basic.layouter-neato': [DELAUNAY],
  'flat-basic.layouter-neato-positive-seed': [DELAUNAY],
  'flat-basic.layouter-fdp': [DELAUNAY],
  'flat-basic.layouter-circo': [DELAUNAY],
  'hierarchy.layouter-fdp': [DELAUNAY],
  'hierarchy.layouter-neato-opts': [DELAUNAY],
  'hierarchy.layouter-neato-opts.call3': [DELAUNAY],
  'self-loops.layouter-neato': [DELAUNAY],
};
