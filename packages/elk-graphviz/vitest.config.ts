// SPDX-License-Identifier: EPL-2.0
import { fileURLToPath } from 'node:url';
import { defineConfig } from 'vitest/config';

const ENGINE = new URL('../elk-engine/src/', import.meta.url);

// A project of the root vitest.config.ts (AD-18). The engine resolves to its source, as tsconfig.json `paths` says, so
// the suite needs no build. The subpath comes first: a string alias also matches `<name>/…`, and the first match wins.
export default defineConfig({
  resolve: {
    alias: {
      '@knowvah/elk-engine/graphviz': fileURLToPath(new URL('graphviz.ts', ENGINE)),
      '@knowvah/elk-engine': fileURLToPath(new URL('index.ts', ENGINE)),
    },
  },
  test: {
    name: 'elk-graphviz',
    include: ['test/**/*.test.ts'],
    testTimeout: 60_000,
  },
});
