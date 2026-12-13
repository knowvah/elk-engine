// SPDX-License-Identifier: EPL-2.0
// The committed baseline. It holds no count of the entries: the list shrinks as the follow-ups add tests.
import { existsSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import type { ViteUserConfig } from 'vitest/config';
import { describe, expect, it } from 'vitest';
import { BAR, METRICS, baselineProblems, parseBaseline } from '../../tools/coverage-gate/check.js';
import { PACKAGE_ROOT, REPO_ROOT } from '../../tools/repo-root.js';

// Throws with every defect of the shape, so a malformed file fails here with its messages.
const entries = parseBaseline(
  JSON.parse(readFileSync(path.join(PACKAGE_ROOT, 'tools/coverage-gate/baseline.json'), 'utf8')),
);
const files = entries.map((e) => e.file);

describe('tools/coverage-gate/baseline.json', () => {
  it('has no defect: every entry is below 90, with a reason, a note, and an issue where one is due', () => {
    expect(baselineProblems(entries)).toEqual([]);
  });

  it('names files that exist', () => {
    expect(files.filter((file) => !existsSync(path.join(REPO_ROOT, file)))).toEqual([]);
  });

  it('is sorted by file', () => {
    expect(files).toEqual([...files].sort());
  });
});

describe('the bar', () => {
  it('is the same per file and for the totals of vitest.config.ts', async () => {
    // A computed path: the root config is outside this package's rootDir, so tsc rejects a static import of it.
    const url = pathToFileURL(path.join(REPO_ROOT, 'vitest.config.ts')).href;
    const { default: config } = (await import(url)) as { readonly default: ViteUserConfig };
    const thresholds = config.test?.coverage?.thresholds;
    expect(METRICS.map((m) => [m, thresholds?.[m]])).toEqual(METRICS.map((m) => [m, BAR]));
  });
});
