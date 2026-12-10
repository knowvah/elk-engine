// SPDX-License-Identifier: EPL-2.0
// Issue #143 review: the arm search patches a scratch copy of the order recorder, whose code moved into helper files
// when the recorder was split. Nothing else runs the patch, so a later edit of the helper could leave it stale unseen.
import { spawnSync } from 'node:child_process';
import { cpSync, mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { afterAll, describe, expect, it } from 'vitest';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';

const VECTORS = path.resolve(PACKAGE_ROOT, 'tools/vectors');
const RECORDER = 'LayeredOrderVectors';
const PATCH = path.resolve(PACKAGE_ROOT, 'tools/arm-search/model-order/order-recorder-candidates.patch');

describe('tools/arm-search/model-order/order-recorder-candidates.patch', () => {
  const scratch = mkdtempSync(path.join(tmpdir(), 'order-recorder-patch-'));
  afterAll(() => rmSync(scratch, { recursive: true, force: true }));

  it('applies to the split order recorder as the README copies it, with no fuzz or offset', () => {
    // The README's copy: the entry file and the helper directory, side by side.
    cpSync(path.join(VECTORS, RECORDER), path.join(scratch, RECORDER), { recursive: true });
    cpSync(path.join(VECTORS, `${RECORDER}.java`), path.join(scratch, `${RECORDER}.java`));
    const run = spawnSync('patch', ['--dry-run', '-p1', '-F', '0', '-d', scratch, '-i', PATCH], {
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'pipe'],
    });
    expect({ status: run.status, stderr: run.stderr }).toEqual({ status: 0, stderr: '' });
    expect(run.stdout).not.toMatch(/fuzz|offset|reject/i);
  });
});
