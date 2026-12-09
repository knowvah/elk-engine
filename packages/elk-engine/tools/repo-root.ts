// SPDX-License-Identifier: EPL-2.0
// Port-local (no Java counterpart): the two roots tools and tests resolve paths against.
// PACKAGE_ROOT holds src/, test/ and tools/; REPO_ROOT anchors the AD-15 external-directory defaults
// (../elk, ../elk-oracle, ../../eclipse-elk/elk-models). The package lives at packages/elk-engine/ (AD-18), two levels
// below the repository root.
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

/** The package directory: the one holding `src/`, `test/` and `tools/`. */
export const PACKAGE_ROOT: string = resolve(dirname(fileURLToPath(import.meta.url)), '..');

/** The anchor of the AD-15 defaults; external directories sit beside the repository, not beside the package. */
export const REPO_ROOT: string = resolve(PACKAGE_ROOT, '../..');
