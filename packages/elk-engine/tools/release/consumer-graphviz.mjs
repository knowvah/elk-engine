// SPDX-License-Identifier: EPL-2.0
// Run by tools/release/pack-smoke.ts inside a clean consumer project, never from the repository: it imports only the
// installed package (and node:fs for its inputs). It registers a runner through `@knowvah/elk-engine/graphviz` and lays
// out through `@knowvah/elk-engine`, so it fails when the two built entries do not share one registry. It only reports;
// tools/release/graphviz-smoke.ts says what the report must hold.
// Usage: node consumer-graphviz.mjs <input.json> <answer.dot> <root-first|graphviz-first> <failure message>
//        (a JSON report on stdout)
import { readFileSync } from 'node:fs';

const ROOT_ENTRY = '@knowvah/elk-engine';
const GRAPHVIZ_ENTRY = '@knowvah/elk-engine/graphviz';
// The keys are IMPORT_ORDERS of graphviz-smoke.ts, which this file cannot import: it runs outside the repository.
const IMPORT_ORDERS = {
  'root-first': [ROOT_ENTRY, GRAPHVIZ_ENTRY],
  'graphviz-first': [GRAPHVIZ_ENTRY, ROOT_ENTRY],
};

const [inputFile, answerFile, order, failureMessage] = process.argv.slice(2);
const specifiers = IMPORT_ORDERS[order];
if (specifiers === undefined) throw new Error(`unknown import order '${order}'`);

// One after the other: the order is what is under test.
const modules = {};
for (const specifier of specifiers) modules[specifier] = await import(specifier);
const { layout, LayoutMetaDataService } = modules[ROOT_ENTRY];
const { GraphvizException, GraphvizMetaDataProvider } = modules[GRAPHVIZ_ENTRY];

const input = JSON.parse(readFileSync(inputFile, 'utf8'));
const answer = readFileSync(answerFile, 'utf8');

/** The rejection of a layout of the input, or null when it resolves. */
async function rejection() {
  try {
    await layout(input);
    return null;
  } catch (error) {
    return {
      name: error.name,
      message: error.message,
      causeMessage: error.cause?.message ?? null,
      isGraphvizException: error instanceof GraphvizException,
    };
  }
}

/**
 * Registers `runner` on a fresh service. The `unload()` is needed: a service keeps the algorithm that a layout has
 * already looked up, so a second provider alone would not change the runner (knowvah/elk#71).
 */
function register(runner) {
  LayoutMetaDataService.unload();
  LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner));
}

const unregistered = await rejection();

const calls = [];
register((dot, command) => {
  calls.push({ dot, command });
  return answer;
});
const graph = await layout(input);

register(() => {
  throw new Error(failureMessage);
});
const thrown = await rejection();

const exportNames = Object.keys(modules[GRAPHVIZ_ENTRY]).sort();
process.stdout.write(`${JSON.stringify({ exportNames, unregistered, calls, graph, thrown })}\n`);
