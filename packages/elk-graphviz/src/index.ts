// SPDX-License-Identifier: EPL-2.0
import { agseterrf, parse, render } from '@knowvah/dot-engine';
import type { GraphvizRunner } from '@knowvah/elk-engine/graphviz';

/** `-q`: the engine's messages go nowhere. ELK reads Graphviz's error stream only after a failure, which throws here. */
function discard(): void {}

/**
 * A `GraphvizRunner` over `@knowvah/dot-engine` (AD-17 point 3): it answers a request as `dot -q -y -K<command>` does,
 * without a Graphviz program. `yInvert` is `-y`. A request that Graphviz rejects makes `parse` throw, and the layouter
 * turns the throw into a `GraphvizException`.
 *
 * `parse` and `render` both come from the root of the package: with `render` from `/render`, a graph with an edge label
 * fails (knowvah/dot-engine#422).
 */
export const dotEngineRunner: GraphvizRunner = (dot, command) => {
  const previous = agseterrf(discard);
  try {
    return render(parse(dot), 'dot', { engine: command, yInvert: true });
  } finally {
    agseterrf(previous);
  }
};
