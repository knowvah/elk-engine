// SPDX-License-Identifier: EPL-2.0
// The static import edges of TypeScript sources, shared by the fitness functions that walk them
// (test/architecture/module-boundaries.fitness.test.ts, test/architecture/graphviz-unreachable.fitness.test.ts).
import { posix } from 'node:path';

const TS_SUFFIX = '.ts';
const JS_SUFFIX = '.js';

const IMPORT_PATTERNS: readonly RegExp[] = [
  /\b(?:import|export)\b[^'";]*?\bfrom\s*['"]([^'"]+)['"]/g,
  /\bimport\s*['"]([^'"]+)['"]/g,
  /\bimport\(\s*['"]([^'"]+)['"]\s*\)/g,
];

/** Relative import specifiers found in TypeScript source text. */
export function extractRelativeSpecifiers(source: string): string[] {
  const found = IMPORT_PATTERNS.flatMap((pattern) => [...source.matchAll(pattern)].map((m) => m[1] ?? ''));
  return found.filter((spec) => spec.startsWith('.'));
}

/** Resolves a relative specifier from a repo-relative file to a repo-relative `.ts` path. */
export function resolveTarget(fromFile: string, specifier: string): string {
  const joined = posix.normalize(posix.join(posix.dirname(fromFile), specifier));
  return joined.endsWith(JS_SUFFIX) ? joined.slice(0, -JS_SUFFIX.length) + TS_SUFFIX : joined;
}
