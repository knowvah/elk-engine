// SPDX-License-Identifier: EPL-2.0
// Fitness function (mission graphviz-layouter D5, kept by the ruling on #247): the root entry carries no Graphviz code.
// Graphviz is exported from src/graphviz.ts (`@knowvah/elk-engine/graphviz`) alone, so no module that src/index.ts
// reaches through its static import graph (type-only imports included, the stricter reading) lies under
// src/alg/graphviz/.
import { existsSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { describe, expect, it } from 'vitest';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';
import { extractRelativeSpecifiers, resolveTarget } from '../helpers/import-graph.js';

const INDEX_FILE = 'src/index.ts';
const GRAPHVIZ_DIR = 'src/alg/graphviz/';
/** A module the walk must reach, so an empty walk cannot pass: the engine the index exports. */
const ENGINE_FILE = 'src/core/RecursiveGraphLayoutEngine.ts';

// Code review: the walk sees only static and literal-string dynamic imports,
// so import(variable) from a module reachable from src/index.ts could reach
// src/alg/graphviz/ unseen. Revisit if any non-test module under src/ starts
// using a computed dynamic import.
/** Every repo-relative `.ts` file reachable from `entry` through relative import specifiers, breadth first. */
function reachableFrom(entry: string): Set<string> {
  const seen = new Set<string>([entry]);
  const queue = [entry];
  for (let file = queue.shift(); file !== undefined; file = queue.shift()) {
    const path = join(PACKAGE_ROOT, file);
    if (!existsSync(path)) throw new Error(`${file} is imported but does not exist`);
    for (const specifier of extractRelativeSpecifiers(readFileSync(path, 'utf8'))) {
      const target = resolveTarget(file, specifier);
      if (!seen.has(target)) {
        seen.add(target);
        queue.push(target);
      }
    }
  }
  return seen;
}

describe('Graphviz is unreachable from src/index.ts (D5)', () => {
  const reached = reachableFrom(INDEX_FILE);

  it('walks the import graph of the index into the engine', () => {
    expect(reached.has(ENGINE_FILE)).toBe(true);
    expect(reached.has('src/layout.ts')).toBe(true);
  });

  it('reaches no file under src/alg/graphviz/', () => {
    expect([...reached].filter((file) => file.startsWith(GRAPHVIZ_DIR))).toEqual([]);
  });

  it('would see a Graphviz module that src/alg/graphviz/ itself imports', () => {
    const fromLayouter = reachableFrom('src/alg/graphviz/layouter/GraphvizTool.ts');
    expect(fromLayouter.has('src/alg/graphviz/dot/transform/Command.ts')).toBe(true);
  });
});
