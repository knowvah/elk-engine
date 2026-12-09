// SPDX-License-Identifier: EPL-2.0
import { defineConfig } from 'vitest/config';

// The docs site's tests (AD-18 D3), a project of the root vitest.config.ts.
export default defineConfig({
  test: {
    name: 'docs-site',
    include: ['test/**/*.test.ts'],
    testTimeout: 60_000,
  },
});
