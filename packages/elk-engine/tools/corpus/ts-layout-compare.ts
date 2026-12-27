// SPDX-License-Identifier: EPL-2.0
// Local TS-vs-oracle comparison of the corpus sweep (M5, AD-4, AD-5; sharded runner: mission ts-parity-dashboard, TP2).
// Reads the oracle sweep (`results.jsonl`, `run-a/`), lays every case out with the TS engine through the same
// pipeline as the oracle harness (import, overlay, engine, export) and classifies the result. The CLI runs the cases
// in forked shards with a per-case limit; `execute` / `runComparison` stay the in-process, synchronous path. Nothing
// from the sweep is committed; the JSON summary goes to the path given by `--out`.
import { readFileSync, realpathSync, writeFileSync } from 'node:fs';
import { availableParallelism } from 'node:os';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { loadManifest, repoRoot, resolveModelsDir } from '../../test/corpus/corpus.js';
import { REPO_ROOT } from '../repo-root.js';
import { readPinnedCommit } from '../elk-pin.js';
import { COMMITTED_CENSUS_RELATIVE, ORACLE_DIR_ENV, resolveOracleDir } from './census.js';
import {
  ORACLE_BUILD_FILE,
  type OracleIdentity,
  SWEEP_SUMMARY_FILE,
  readCheckedOracle,
  readUtf8,
} from './sweep-oracle.js';
import {
  ASSERTIONS_KEY,
  type CaseOutcome,
  type Summary,
  buildSweepSummary,
  compareCase,
  report,
  selectRows,
  summarize,
} from './ts-layout-classify.js';
import { type Dirs, liveDeps, resolveSweepDir } from './ts-layout-pipeline.js';
import { ASSERTIONS_OFF, ASSERTIONS_ON, WORKER_ASSERTIONS_ENV } from './ts-layout-protocol.js';
import { DEFAULT_TIMEOUT_MS, MAX_DEFAULT_SHARDS, type ShardOptions, runSharded } from './ts-layout-shards.js';

export type {
  AlgorithmSummary,
  CaseDeps,
  CaseOutcome,
  Category,
  InProcessCategory,
  Summary,
  SweepRow,
  TsOutcome,
  TsSweepSummary,
} from './ts-layout-classify.js';
export {
  CATEGORIES,
  SWEEP_CATEGORIES,
  classify,
  compareCase,
  lenientParse,
  neutraliseIdentity,
  overlayAlgorithm,
  report,
  selectRows,
  simpleClassName,
  summarize,
  summarizeSweep,
} from './ts-layout-classify.js';
export type { Dirs } from './ts-layout-pipeline.js';
export {
  inputOf,
  layoutToJson,
  liveDeps,
  loadOverlaid,
  registerTreeAlgorithms,
  resolveSweepDir,
} from './ts-layout-pipeline.js';

/** Every algorithm the oracle sweep lists, by short name. */
export const DEFAULT_ALGORITHMS: readonly string[] = [
  'box',
  'disco',
  'fixed',
  'force',
  'graphviz.circo',
  'graphviz.dot',
  'graphviz.fdp',
  'graphviz.neato',
  'graphviz.twopi',
  'layered',
  'mrtree',
  'radial',
  'random',
  'rectpacking',
  'sporeCompaction',
  'sporeOverlap',
  'stress',
  'topdownpacking',
  'vertiflex',
];

export interface Options {
  readonly out: string | undefined;
  readonly sweepDir: string | undefined;
  readonly algorithms: readonly string[];
  readonly filter: string | undefined;
  /** Present only when `--shards` is given. */
  readonly shards?: number;
  /** Present only when `--timeout-ms` is given. */
  readonly timeoutMs?: number;
  /**
   * Present only when `--assertions on|off` is given (#137). Sharded path only: the workers run the restored Java
   * asserts when true and never otherwise. The in-process `execute` / `runComparison` ignore it, as they ignore
   * `shards` and `timeoutMs`, and run under the caller's switch.
   */
  readonly assertions?: boolean;
}

const RESULTS_FILE = 'results.jsonl';
const FLAG_VALUES: readonly string[] = [
  '--out',
  '--sweep-dir',
  '--algorithms',
  '--filter',
  '--shards',
  '--timeout-ms',
  '--assertions',
];

function positiveInteger(flag: string, value: string): number {
  const parsed = Number(value);
  if (!Number.isInteger(parsed) || parsed < 1) throw new Error(`${flag} requires a positive integer, got ${value}`);
  return parsed;
}

function onOff(flag: string, value: string): boolean {
  if (value !== ASSERTIONS_ON && value !== ASSERTIONS_OFF) throw new Error(`${flag} requires on or off, got ${value}`);
  return value === ASSERTIONS_ON;
}

export function parseArgs(argv: readonly string[]): Options {
  const values = new Map<string, string>();
  for (let i = 0; i < argv.length; i++) {
    const flag = argv[i] as string;
    if (!FLAG_VALUES.includes(flag)) throw new Error(`Unknown argument ${flag}`);
    const value = argv[++i];
    if (value === undefined) throw new Error(`${flag} requires a value`);
    values.set(flag, value);
  }
  const algorithms = values.get('--algorithms')?.split(',') ?? DEFAULT_ALGORITHMS;
  const shards = values.get('--shards');
  const timeoutMs = values.get('--timeout-ms');
  const assertions = values.get('--assertions');
  return {
    out: values.get('--out'),
    sweepDir: values.get('--sweep-dir'),
    algorithms,
    filter: values.get('--filter'),
    ...(shards === undefined ? {} : { shards: positiveInteger('--shards', shards) }),
    ...(timeoutMs === undefined ? {} : { timeoutMs: positiveInteger('--timeout-ms', timeoutMs) }),
    ...(assertions === undefined ? {} : { assertions: onOff('--assertions', assertions) }),
  };
}

/** Compares every selected sweep row of `dirs.sweepDir` and returns the summary. */
export function runComparison(opts: Options, dirs: Dirs): Summary {
  const jsonl = readFileSync(path.join(dirs.sweepDir, RESULTS_FILE), 'utf8');
  const deps = liveDeps(dirs);
  return summarize(selectRows(jsonl, opts.algorithms, opts.filter).map((row) => compareCase(row, deps)));
}

/** What `execute` needs from the process: the models directory, the oracle directory variable and the sinks. */
export interface Io {
  readonly modelsDir: string;
  readonly oracleEnv: string | undefined;
  readonly stdout: (text: string) => void;
  readonly writeFile: (file: string, text: string) => void;
}

/** Runs the comparison for `argv` in this process; the exit code is 0 without findings, 1 with findings. */
export function execute(argv: readonly string[], root: string, io: Io): number {
  const opts = parseArgs(argv);
  const sweepDir = resolveSweepDir(root, opts.sweepDir, io.oracleEnv, REPO_ROOT);
  const summary = runComparison(opts, { root, modelsDir: io.modelsDir, sweepDir });
  if (opts.out !== undefined) io.writeFile(opts.out, `${JSON.stringify(summary, null, 2)}\n`);
  io.stdout(report(summary));
  return summary.findings.length === 0 ? 0 : 1;
}

/** `execute` for the sharded path: the worker script, its Node flags and environment can be overridden (tests). */
export interface ShardedIo extends Io {
  readonly worker?: Pick<ShardOptions, 'workerFile' | 'execArgv' | 'env' | 'startupTimeoutMs'>;
  /** The oracle of the sweep compared with, written to `--out` (#208). The CLI always names it. */
  readonly oracle?: OracleIdentity;
}

export function defaultShards(): number {
  return Math.min(availableParallelism(), MAX_DEFAULT_SHARDS);
}

function runOptions(opts: Options, dirs: Dirs, io: ShardedIo): ShardOptions {
  return {
    shards: opts.shards ?? defaultShards(),
    timeoutMs: opts.timeoutMs ?? DEFAULT_TIMEOUT_MS,
    dirs,
    ...io.worker,
    // Always set, so the flag (default off) wins over the shell and a test's env (#137, D1).
    env: { ...io.worker?.env, [WORKER_ASSERTIONS_ENV]: opts.assertions === true ? ASSERTIONS_ON : ASSERTIONS_OFF },
  };
}

/**
 * Compares the selected rows in forked shards with a per-case time limit (`ts-aborted` past it) and returns the
 * outcomes in row order. Reads the census in the parent only to fail early on a missing one.
 */
export async function runComparisonSharded(opts: Options, dirs: Dirs, io: ShardedIo): Promise<CaseOutcome[]> {
  const jsonl = readFileSync(path.join(dirs.sweepDir, RESULTS_FILE), 'utf8');
  readFileSync(path.join(dirs.root, COMMITTED_CENSUS_RELATIVE), 'utf8');
  return runSharded(selectRows(jsonl, opts.algorithms, opts.filter), runOptions(opts, dirs, io));
}

/** Like `execute`, in shards: `--out` gets the full `TsSweepSummary`, stdout the usual counts. */
export async function executeSharded(argv: readonly string[], root: string, io: ShardedIo): Promise<number> {
  const started = performance.now();
  const opts = parseArgs(argv);
  const dirs = {
    root,
    modelsDir: io.modelsDir,
    sweepDir: resolveSweepDir(root, opts.sweepDir, io.oracleEnv, REPO_ROOT),
  };
  const run = runOptions(opts, dirs, io);
  const outcomes = await runComparisonSharded(opts, dirs, io);
  const summary = buildSweepSummary(outcomes, {
    elkCommit: readPinnedCommit(root),
    modelsCommit: loadManifest().commit,
    ...(io.oracle === undefined ? {} : { oracle: io.oracle }),
    sweepDir: dirs.sweepDir,
    node: process.version,
    shards: run.shards,
    timeoutMs: run.timeoutMs,
    wallMs: Math.round(performance.now() - started),
    ...(opts.assertions === true ? { [ASSERTIONS_KEY]: true as const } : {}),
  });
  if (opts.out !== undefined) io.writeFile(opts.out, `${JSON.stringify(summary, null, 2)}\n`);
  // Code review: stdout of an `--assertions on` run is identical to a parity run; only the `--out` summary carries
  // `assertions: true`. Revisit if on-runs are routinely run without `--out` or their stdout is pasted into issues.
  io.stdout(report(summary));
  return summary.findings.length === 0 ? 0 : 1;
}

/* v8 ignore start -- process wiring: environment, stdio and exit code */
/**
 * #139: refuses a sweep (default or `--sweep-dir`) whose `summary.json` names another oracle than the live one. Returns
 * the identity both name, for the run's own summary (#208).
 */
function checkedSweepOracle(argv: readonly string[], root: string, oracleEnv: string | undefined): OracleIdentity {
  const sweepDir = resolveSweepDir(root, parseArgs(argv).sweepDir, oracleEnv, REPO_ROOT);
  // Code review: checkedSweepOracle resolves the sweep dir from the injected oracleEnv but reads oracle-build.json
  // through resolveOracleDir() (process.env), two routes to the same directory that agree only because main passes
  // process.env. Revisit if checkedSweepOracle or main is called with an oracleEnv other than
  // process.env[ORACLE_DIR_ENV].
  const oracleBuildFile = path.join(resolveOracleDir(), ORACLE_BUILD_FILE);
  return readCheckedOracle(readUtf8, path.join(sweepDir, SWEEP_SUMMARY_FILE), oracleBuildFile);
}

/** The CLI's `io`: `oracle` is required here, so `main` does not compile without naming it (#208). */
type CliIo = ShardedIo & { readonly oracle: OracleIdentity };

async function main(argv: readonly string[]): Promise<number> {
  const resolved = resolveModelsDir();
  if ('skip' in resolved) throw new Error(resolved.skip);
  const oracleEnv = process.env[ORACLE_DIR_ENV];
  // Code review: the oracle identity is read once before the run and stamped into the summary after it, so replacing
  // the sweep or rebuilding the oracle during the run would label mixed rows with the starting identity. Revisit if
  // sweeps or oracle builds can run concurrently with this tool (CI, watch mode).
  const oracle = checkedSweepOracle(argv, repoRoot(), oracleEnv);
  const io: CliIo = {
    modelsDir: resolved.dir,
    oracleEnv,
    stdout: (text) => process.stdout.write(text),
    writeFile: (file, text) => writeFileSync(file, text),
    oracle,
  };
  return executeSharded(argv, repoRoot(), io);
}

const entry = process.argv[1];
if (entry !== undefined && pathToFileURL(realpathSync(entry)).href === import.meta.url) {
  try {
    process.exitCode = await main(process.argv.slice(2));
  } catch (err) {
    process.stderr.write(`ts-layout-compare: ${err instanceof Error ? (err.stack ?? err.message) : String(err)}\n`);
    process.exitCode = 2;
  }
}
/* v8 ignore stop */
