// SPDX-License-Identifier: EPL-2.0
// monorepo-layout D6 (AD-18): npm packs LICENSE and NOTICE.md from the package directory, so the package holds copies
// of the repository's files. Each copy must stay byte-identical to the repository file it was copied from.
import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { describe, expect, it } from 'vitest';
import { PACKAGE_ROOT, REPO_ROOT } from '../../tools/repo-root.js';

const COPIED_FILES: readonly string[] = ['LICENSE', 'NOTICE.md'];

describe('LICENSE and NOTICE.md copies in the package (D6)', () => {
  it('lives two levels below the repository root', () => {
    expect(join(PACKAGE_ROOT, '..', '..')).toBe(REPO_ROOT);
  });

  it.each(COPIED_FILES)('%s is byte-identical to the repository file', (file) => {
    const copy = readFileSync(join(PACKAGE_ROOT, file));
    const original = readFileSync(join(REPO_ROOT, file));
    expect(copy.equals(original)).toBe(true);
    expect(copy.length).toBe(original.length);
  });
});
