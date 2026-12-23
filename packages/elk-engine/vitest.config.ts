// SPDX-License-Identifier: EPL-2.0
import { fileURLToPath } from 'node:url';
import { defineConfig } from 'vitest/config';

// The package name and its subpath resolve to the entry modules, as tsconfig.json `paths` does, so tests and examples
// import them the way a consumer does. The subpath comes first: a string alias also matches `<name>/…`, and the first
// match wins.
const PACKAGE_ENTRY = fileURLToPath(new URL('./src/index.ts', import.meta.url));
const GRAPHVIZ_ENTRY = fileURLToPath(new URL('./src/graphviz.ts', import.meta.url));

// A project of the root vitest.config.ts (AD-18): coverage is configured there, as vitest allows it only at the root.
export default defineConfig({
  resolve: {
    alias: { '@knowvah/elk-engine/graphviz': GRAPHVIZ_ENTRY, '@knowvah/elk-engine': PACKAGE_ENTRY },
  },
  test: {
    name: 'elk-engine',
    include: ['src/**/*.test.ts', 'test/**/*.test.ts'],
    passWithNoTests: true,
    // Ported JUnit tests have no timeout (plain `@Test`), and some run seconds under coverage, so vitest's 5 s default
    // fails them as the suite grows (`NetworkSimplexTest.testDeltas`, 4.2 s on CI before; #164). 60 s is the explicit
    // timeout the suite's slow tests already pass, and still stops a hang.
    testTimeout: 60_000,
    // Java `assert` statements are enabled for the suite, as in ELK's Tycho build (dev-assert D4).
    setupFiles: ['test/setup/dev-assertions.ts'],
  },
});
