// SPDX-License-Identifier: EPL-2.0
import { execFileSync } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { REPO_ROOT } from '../../tools/repo-root.js';

export const MODELS_REPO_SLUG = 'eclipse-elk/elk-models';
export const MODELS_DIR_ENV = 'ELK_MODELS_DIR';
export const DEFAULT_MODELS_RELATIVE_PATH = '../../eclipse-elk/elk-models';
const MANIFEST_FILE = 'manifest.json';
const VARIANTS_FILE = 'variants.json';

export interface GoldenEntry {
  readonly id: string;
  readonly path: string;
  readonly note: string;
  /** Effective root algorithm, full id (the dashboard row). */
  readonly algorithm: string;
  /** Key in variants.json; "default" applies no overlay. */
  readonly variant: string;
  /** Present only when the oracle must override the algorithm (D2); equals `algorithm`. */
  readonly retarget?: string;
}

export interface CorpusManifest {
  readonly repo: typeof MODELS_REPO_SLUG;
  readonly commit: string;
  readonly golden: readonly GoldenEntry[];
}

export type ModelsDirResult = { dir: string } | { skip: string };

export function repoRoot(): string {
  // test/corpus/corpus.ts -> the package root is two levels up (AD-18; AD-15 defaults resolve from REPO_ROOT).
  const here = path.dirname(fileURLToPath(import.meta.url));
  return path.resolve(here, '..', '..');
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

function isValidRetarget(entry: Record<string, unknown>): boolean {
  const retarget = entry['retarget'];
  return retarget === undefined || retarget === entry['algorithm'];
}

export function isGoldenEntry(value: unknown): value is GoldenEntry {
  return (
    isRecord(value) &&
    typeof value['id'] === 'string' &&
    typeof value['path'] === 'string' &&
    typeof value['note'] === 'string' &&
    typeof value['algorithm'] === 'string' &&
    typeof value['variant'] === 'string' &&
    isValidRetarget(value)
  );
}

/** Variant names defined in test/corpus/variants.json. */
export function loadVariantNames(): readonly string[] {
  const file = path.join(repoRoot(), 'test', 'corpus', VARIANTS_FILE);
  const parsed: unknown = JSON.parse(readFileSync(file, 'utf8'));
  if (!isRecord(parsed)) {
    throw new Error(`Invalid variants file: ${file}`);
  }
  return Object.keys(parsed);
}

function isManifest(value: unknown): value is CorpusManifest {
  return (
    isRecord(value) &&
    value['repo'] === MODELS_REPO_SLUG &&
    typeof value['commit'] === 'string' &&
    Array.isArray(value['golden']) &&
    value['golden'].every(isGoldenEntry)
  );
}

export function loadManifest(): CorpusManifest {
  const file = path.join(repoRoot(), 'test', 'corpus', MANIFEST_FILE);
  const parsed: unknown = JSON.parse(readFileSync(file, 'utf8'));
  if (!isManifest(parsed)) {
    throw new Error(`Invalid corpus manifest: ${file}`);
  }
  const variants = loadVariantNames();
  const unknown = parsed.golden.find((g) => !variants.includes(g.variant));
  if (unknown !== undefined) {
    throw new Error(`Golden ${unknown.id} names unknown variant ${unknown.variant}: ${file}`);
  }
  return parsed;
}

function gitHead(dir: string): string | undefined {
  try {
    return execFileSync('git', ['rev-parse', 'HEAD'], {
      cwd: dir,
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'ignore'],
    }).trim();
  } catch {
    return undefined;
  }
}

/** Resolve a specific directory, checking it is at the pinned commit. */
export function resolveModelsDirFrom(dir: string): ModelsDirResult {
  const expected = loadManifest().commit;
  if (!existsSync(dir)) {
    return { skip: `elk-models not found at ${dir}; run test/corpus/fetch.sh (pinned ${expected})` };
  }
  const actual = gitHead(dir);
  if (actual !== expected) {
    return {
      skip: `elk-models at ${dir} is at ${actual ?? 'unknown (not a git repository)'}, expected pinned ${expected}`,
    };
  }
  return { dir };
}

/** Resolve the models dir from `env` (default: process.env). */
export function resolveModelsDir(
  env: Readonly<Record<string, string | undefined>> = process.env,
): ModelsDirResult {
  const override = env[MODELS_DIR_ENV];
  const dir =
    override !== undefined && override !== ''
      ? path.resolve(override)
      : path.resolve(REPO_ROOT, DEFAULT_MODELS_RELATIVE_PATH);
  return resolveModelsDirFrom(dir);
}
