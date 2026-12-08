// SPDX-License-Identifier: EPL-2.0

/**
 * Fitness function (AD-15, AD-18): the external-directory defaults (`../elk`, `../elk-oracle`,
 * `../../eclipse-elk/elk-models`) resolve from REPO_ROOT, never from the package root. In shell, a default is written
 * `$REPO_ROOT/../…` (REPO_ROOT from `tools/lib/repo-root.sh`); in TypeScript, `join`/`resolve` of a `'../elk…'`
 * literal or of an AD-15 default constant takes `REPO_ROOT` (from `tools/repo-root.ts`) or a `repoRoot` parameter
 * as its base. Scanned: `.sh`, `.ts`, `.mjs` under `tools/` and `test/`, except the Java reference corpus.
 */

import { describe, it, expect } from 'vitest';
import { readdirSync, readFileSync } from 'node:fs';
import { extname, join, relative } from 'node:path';
import { PACKAGE_ROOT } from '../../tools/repo-root.js';

const SCAN_DIRS = ['tools', 'test'] as const;
const SCAN_EXTENSIONS: ReadonlySet<string> = new Set(['.sh', '.ts', '.mjs']);
const SKIP_DIR_NAMES: ReadonlySet<string> = new Set(['node_modules', 'dist', 'coverage']);
const SKIP_PATH_PREFIXES = ['test/golden/refs/'] as const;
const SELF = 'test/architecture/repo-root.fitness.test.ts';
const SHELL_EXTENSION = '.sh';
const ALLOWED_SHELL_ANCHOR = 'REPO_ROOT';
const ALLOWED_TS_ANCHORS: ReadonlySet<string> = new Set(['REPO_ROOT', 'repoRoot']);

/** `$X/../elk…`, `${X}/../../eclipse-elk…` or `${X}/${DEFAULT_…}`; group 1 is the variable. */
const SHELL_DEFAULT = /\$\{?(\w+)\}?\/(?:\.\.\/(?:elk\b|\.\.\/eclipse-elk)|\$\{?DEFAULT_\w+)/g;

/** `join(X, …'../elk…'…)` or `resolve(X, …DEFAULT_…)` on one line; group 1 is the base expression. */
const TS_DEFAULT =
  /\b(?:join|resolve)\(\s*([\w.]+(?:\(\))?)\s*,[^;\n]*?(?:'\.\.\/(?:elk\b|\.\.\/eclipse-elk)|\bDEFAULT_(?:ORACLE_RELATIVE|MODELS_RELATIVE_PATH|ELK_SOURCE_DIR)\b)/g;

/** True when the path is a file kind this rule applies to. */
function isScanned(relPath: string): boolean {
  if (relPath === SELF || SKIP_PATH_PREFIXES.some((p) => relPath.startsWith(p))) return false;
  return SCAN_EXTENSIONS.has(extname(relPath));
}

/** Returns `relPath:line` for every AD-15 default anchored on something other than REPO_ROOT. */
function findPackageAnchoredDefaults(relPath: string, source: string): string[] {
  if (!isScanned(relPath)) return [];
  const shell = extname(relPath) === SHELL_EXTENSION;
  const pattern = shell ? SHELL_DEFAULT : TS_DEFAULT;
  const allowed = (anchor: string): boolean =>
    shell ? anchor === ALLOWED_SHELL_ANCHOR : ALLOWED_TS_ANCHORS.has(anchor);
  return source
    .split('\n')
    .flatMap((line, index) =>
      [...line.matchAll(pattern)]
        .filter((match) => !allowed(match[1] ?? ''))
        .map(() => `${relPath}:${String(index + 1)}`),
    );
}

/** Recursively collect file paths (posix, relative to PACKAGE_ROOT) under dir. */
function walk(dir: string): string[] {
  const out: string[] = [];
  for (const ent of readdirSync(dir, { withFileTypes: true })) {
    const full = join(dir, ent.name);
    if (ent.isDirectory()) {
      if (!SKIP_DIR_NAMES.has(ent.name)) out.push(...walk(full));
    } else {
      out.push(relative(PACKAGE_ROOT, full).split('\\').join('/'));
    }
  }
  return out;
}

function scanTree(): string[] {
  return SCAN_DIRS.flatMap((d) => walk(join(PACKAGE_ROOT, d))).flatMap((rel) =>
    isScanned(rel) ? findPackageAnchoredDefaults(rel, readFileSync(join(PACKAGE_ROOT, rel), 'utf8')) : [],
  );
}

describe('fitness: AD-15 defaults resolve from REPO_ROOT', () => {
  it('flags shell defaults anchored on the package ROOT', () => {
    expect(findPackageAnchoredDefaults('tools/x.sh', 'E="${ELK_SOURCE_DIR:-$ROOT/../elk}"')).toEqual(['tools/x.sh:1']);
    expect(findPackageAnchoredDefaults('tools/x.sh', 'a\nO="${ELK_ORACLE_DIR:-$ROOT/../elk-oracle}"')).toEqual([
      'tools/x.sh:2',
    ]);
    expect(
      findPackageAnchoredDefaults('test/x.sh', 'M="${ELK_MODELS_DIR:-${ROOT}/../../eclipse-elk/elk-models}"'),
    ).toEqual(['test/x.sh:1']);
    expect(
      findPackageAnchoredDefaults('test/x.sh', 'm="${ELK_MODELS_DIR:-${repo_root}/${DEFAULT_MODELS_RELATIVE_PATH}}"'),
    ).toEqual(['test/x.sh:1']);
  });

  it('accepts shell defaults anchored on REPO_ROOT and comments without a variable', () => {
    expect(findPackageAnchoredDefaults('tools/x.sh', 'E="${ELK_SOURCE_DIR:-$REPO_ROOT/../elk}"')).toEqual([]);
    expect(
      findPackageAnchoredDefaults('tools/x.sh', 'm="${ELK_MODELS_DIR:-${REPO_ROOT}/${DEFAULT_MODELS_RELATIVE_PATH}}"'),
    ).toEqual([]);
    expect(
      findPackageAnchoredDefaults('tools/x.sh', '# Honours ELK_ORACLE_DIR (default <repo>/../elk-oracle)'),
    ).toEqual([]);
    expect(findPackageAnchoredDefaults('tools/x.sh', 'DEST="$ROOT/tools/melk/sources"')).toEqual([]);
  });

  it('flags TypeScript defaults built on a base other than REPO_ROOT', () => {
    expect(findPackageAnchoredDefaults('test/x.ts', "const O = join(REPOSITORY_ROOT, '../elk-oracle');")).toEqual([
      'test/x.ts:1',
    ]);
    expect(
      findPackageAnchoredDefaults('tools/x.ts', 'const o = path.resolve(repoRoot(), DEFAULT_ORACLE_RELATIVE);'),
    ).toEqual(['tools/x.ts:1']);
    expect(findPackageAnchoredDefaults('tools/x.ts', '  : path.resolve(root, DEFAULT_MODELS_RELATIVE_PATH);')).toEqual([
      'tools/x.ts:1',
    ]);
    expect(
      findPackageAnchoredDefaults('tools/x.mjs', "resolve(PACKAGE_ROOT, arg ?? '../../eclipse-elk/elk-models')"),
    ).toEqual(['tools/x.mjs:1']);
  });

  it('accepts TypeScript defaults built on REPO_ROOT or a repoRoot parameter', () => {
    expect(findPackageAnchoredDefaults('test/x.ts', "const O = join(REPO_ROOT, '../elk-oracle');")).toEqual([]);
    expect(
      findPackageAnchoredDefaults('tools/x.ts', 'resolve(repoRoot, arg ?? env[E] ?? DEFAULT_ELK_SOURCE_DIR);'),
    ).toEqual([]);
    expect(findPackageAnchoredDefaults('tools/x.ts', "path.join(root, 'tools', 'oracle', 'ELK_COMMIT')")).toEqual([]);
  });

  it('skips files outside the rule: the Java corpus, other extensions and this file', () => {
    const planted = 'E="${ELK_SOURCE_DIR:-$ROOT/../elk}"';
    expect(findPackageAnchoredDefaults('test/golden/refs/x.sh', planted)).toEqual([]);
    expect(findPackageAnchoredDefaults('tools/x.java', planted)).toEqual([]);
    expect(findPackageAnchoredDefaults(SELF, planted)).toEqual([]);
  });

  it('finds no package-anchored AD-15 default under tools/ and test/', () => {
    expect(scanTree()).toEqual([]);
  });
});
