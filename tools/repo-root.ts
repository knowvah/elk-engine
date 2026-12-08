// SPDX-License-Identifier: EPL-2.0
// Port-local (no Java counterpart): the two roots tools and tests resolve paths against.
// PACKAGE_ROOT holds src/, test/ and tools/; REPO_ROOT anchors the AD-15 external-directory defaults
// (../elk, ../elk-oracle, ../../eclipse-elk/elk-models). They are the same directory until the engine moves into
// packages/elk-engine/ (AD-18, monorepo-layout T5), which sets REPO_ROOT to resolve(PACKAGE_ROOT, '../..').
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

/** The package directory: the one holding `src/`, `test/` and `tools/`. */
export const PACKAGE_ROOT: string = resolve(dirname(fileURLToPath(import.meta.url)), '..');

/** The anchor of the AD-15 defaults; external directories sit beside the repository, not beside the package. */
export const REPO_ROOT: string = PACKAGE_ROOT;
