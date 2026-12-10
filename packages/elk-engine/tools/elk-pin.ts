// SPDX-License-Identifier: EPL-2.0
import { readFileSync } from 'node:fs';
import { join } from 'node:path';

/** The pin file (AD-2), relative to the package root (AD-18). */
export const PINNED_COMMIT_RELATIVE = 'tools/oracle/ELK_COMMIT';

/** The pinned ELK commit (AD-2): the trimmed content of `PINNED_COMMIT_RELATIVE` under `packageRoot`. */
export function readPinnedCommit(packageRoot: string): string {
  return readFileSync(join(packageRoot, PINNED_COMMIT_RELATIVE), 'utf8').trim();
}
