// SPDX-License-Identifier: EPL-2.0
// Port-local (no Java counterpart): the walker and line scan of the citation fitness tests (issues #207, #222).

import { readdirSync, readFileSync } from 'node:fs';
import { join, relative } from 'node:path';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';

/** The recorded refs: data, never scanned for citations. */
export const REFS_DIR: string = join(PACKAGE_ROOT, 'test', 'golden', 'refs');
const SKIP_DIR_NAMES: ReadonlySet<string> = new Set(['node_modules', 'dist', 'coverage']);

/**
 * Every regular file under `dir` (absolute) that `keep` accepts, without the refs, dot directories and the skipped
 * names. A symbolic link is neither followed nor returned: `Dirent` reports it as neither a directory nor a file.
 */
export function collect(dir: string, keep: (file: string) => boolean): string[] {
  return readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    const child = join(dir, entry.name);
    if (entry.isDirectory()) {
      const skipped = entry.name.startsWith('.') || SKIP_DIR_NAMES.has(entry.name) || child === REFS_DIR;
      return skipped ? [] : collect(child, keep);
    }
    return entry.isFile() && keep(child) ? [child] : [];
  });
}

/** `file` relative to `root`, with `/` separators on every platform. */
export const relativePath = (root: string, file: string): string => relative(root, file).split('\\').join('/');

/**
 * `<path>:<line>  <citation>` for every match of `pattern` (global, file name in group 1) in `source` whose file name
 * is in `names`.
 */
export function lineCitations(pattern: RegExp, path: string, source: string, names: ReadonlySet<string>): string[] {
  return source
    .split('\n')
    .flatMap((text, index) =>
      [...text.matchAll(pattern)]
        .filter((match) => names.has(match[1] ?? ''))
        .map((match) => `${path}:${String(index + 1)}  ${match[0]}`),
    );
}

/** The hits `cite` returns for every file under `dir`, given its path relative to `root` and its text. */
export function scanTree(root: string, dir: string, cite: (path: string, source: string) => string[]): string[] {
  return collect(dir, () => true).flatMap((file) => cite(relativePath(root, file), readFileSync(file, 'utf8')));
}
