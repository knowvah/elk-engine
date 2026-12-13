// SPDX-License-Identifier: EPL-2.0
import { defineConfig } from 'vitest/config';

// The workspace root (AD-18): each package and the docs site is a vitest project with its own config; coverage is
// configured here because vitest allows it only at the root. `npm test` and `npm run coverage` run every project.
export default defineConfig({
  test: {
    projects: ['packages/*', 'docs-site'],
    passWithNoTests: true,
    coverage: {
      provider: 'v8',
      include: ['packages/*/src/**', 'packages/elk-engine/tools/melk/**/*.ts'],
      exclude: ['**/*.test.ts'],
      // skipEmpty: the text table prints a file without statements (an interface) as 0%, the other two as 100%.
      reporter: [['text', { skipEmpty: true }], 'json-summary', 'cobertura'],
      thresholds: {
        statements: 90,
        branches: 90,
        functions: 90,
        lines: 90,
      },
    },
  },
});
