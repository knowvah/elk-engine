// SPDX-License-Identifier: EPL-2.0
// Pack-and-install rehearsal (docs-publish-prep DP8). Publishes nothing and contacts no registry.
//
//   tsx tools/release/pack-smoke.ts
//       build, `npm pack`, check the file list, install the tarball offline into a clean project, import it, then
//       `layout` the first documentation example's input there and compare the output with its oracle ref at 1e-6
//       (AD-4). Then, in both import orders, register a Graphviz runner through `@knowvah/elk-engine/graphviz`, lay out
//       through the root and check the report (`graphviz-smoke.ts`): the two entries must share one registry (#247).
//       Last, type-check the example of `src/graphviz.ts` against the installed declarations of both entries.
//
// Everything is written under os.tmpdir(), apart from dist/ by the build. The scratch directory is removed on success
// and kept, with its path printed, on failure.
import { execFileSync } from 'node:child_process';
import { copyFileSync, mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { compareLayout, formatDiffs } from '../../test/golden/compare-json.js';
import { REPO_ROOT } from '../repo-root.js';
import {
  FLAT_BASIC,
  graphvizEdgeProblems,
  graphvizProblems,
  IMPORT_ORDERS,
  moduleExample,
  RUNNER_FAILURE,
  SMOKE_ROW_ID,
  smokeRow,
  type RecordedRow,
} from './graphviz-smoke.js';
import { checkPackContents, isRecord, missingExportTargets, parsePackJson } from './pack-contents.js';

const ROOT = path.resolve(import.meta.dirname, '..', '..');
const PACKAGE_NAME = '@knowvah/elk-engine';
const BUILD_TIMEOUT_MS = 120_000;
const NPM_TIMEOUT_MS = 60_000;
const NODE_TIMEOUT_MS = 30_000;
const MAX_BUFFER = 64 * 1024 * 1024;
const CONSUMER_SCRIPT = 'consumer-layout.mjs';
const GRAPHVIZ_CONSUMER_SCRIPT = 'consumer-graphviz.mjs';
const GRAPHVIZ_INPUT = 'flat-basic.json';
const GRAPHVIZ_REF = path.join('test', 'golden', 'refs', 'java', 'graphviz-layouter.json');
const GRAPHVIZ_ENTRY = path.join('src', 'graphviz.ts');
const EXAMPLE_FILE = 'graphviz-example.ts';
/** The module resolutions under which TypeScript reads `exports`; `node10` does not, and cannot see the subpath. */
const RESOLUTIONS = [
  { module: 'nodenext', moduleResolution: 'nodenext' },
  { module: 'esnext', moduleResolution: 'bundler' },
] as const;
const VECTORS_DIR = path.join('tools', 'vectors');
const EXAMPLES_MANIFEST = path.join('test', 'golden', 'examples.json');
const EXAMPLES_INPUTS = path.join('test', 'golden', 'examples-inputs');
const EXAMPLES_REFS = path.join('test', 'golden', 'refs', 'elk-examples');
const IMPORT_PROBE = `const m = await import('${PACKAGE_NAME}'); console.log(JSON.stringify(Object.keys(m).sort()));`;

class SmokeFailure extends Error {}

/** Runs a child process with a timeout and returns its stdout; stderr is inherited so npm's notices stay visible. */
function run(command: string, args: readonly string[], cwd: string, timeout: number): string {
  return execFileSync(command, args, {
    cwd,
    timeout,
    encoding: 'utf8',
    maxBuffer: MAX_BUFFER,
    stdio: ['ignore', 'pipe', 'inherit'],
  });
}

function step(message: string): void {
  console.error(`pack-smoke: ${message}`);
}

function readText(relative: string): string {
  return readFileSync(path.join(ROOT, relative), 'utf8');
}

function readJson(relative: string): unknown {
  try {
    return JSON.parse(readText(relative));
  } catch (error) {
    throw new SmokeFailure(`${relative}: ${error instanceof Error ? error.message : String(error)}`, { cause: error });
  }
}

/** `npm pack` of the package into `destination`, with its file list checked. Returns the tarball. */
function packAndCheck(destination: string): string {
  mkdirSync(destination, { recursive: true });
  const pack = parsePackJson(run('npm', ['pack', '--json', '--pack-destination', destination], ROOT, NPM_TIMEOUT_MS));
  const manifest = readJson('package.json');
  const exportsMap = isRecord(manifest) ? manifest['exports'] : undefined;
  const problems = [...checkPackContents(pack.files), ...missingExportTargets(exportsMap, pack.files)];
  if (problems.length > 0) {
    throw new SmokeFailure(`tarball contents (${String(pack.files.length)} files):\n  ${problems.join('\n  ')}`);
  }
  step(`packed ${pack.filename}: ${String(pack.files.length)} files, contents ok`);
  return path.join(destination, pack.filename);
}

/** A fresh project with nothing but the tarball installed, offline (the package has no runtime dependencies). */
function installInCleanProject(tarball: string, consumerDir: string): void {
  mkdirSync(consumerDir, { recursive: true });
  const manifest = { name: 'pack-smoke-consumer', private: true, type: 'module' };
  writeFileSync(path.join(consumerDir, 'package.json'), `${JSON.stringify(manifest, null, 2)}\n`);
  run('npm', ['install', '--offline', '--no-audit', '--no-fund', tarball], consumerDir, NPM_TIMEOUT_MS);
  step(`installed into a clean project: ${consumerDir}`);
}

/** Imports the package by name in a fresh Node process of the consumer project; returns its export names. */
function importInCleanProcess(consumerDir: string): readonly string[] {
  const stdout = run('node', ['--input-type=module', '-e', IMPORT_PROBE], consumerDir, NODE_TIMEOUT_MS);
  const names = JSON.parse(stdout) as string[];
  step(`import('${PACKAGE_NAME}') ok: ${String(names.length)} exports`);
  return names;
}

/** The first documentation example: its input twin and its oracle ref. */
function firstExample(): { id: string; input: string; ref: unknown } {
  const manifest = readJson(EXAMPLES_MANIFEST) as { golden: { id: string; path: string }[] };
  const first = manifest.golden[0];
  if (first === undefined) throw new SmokeFailure(`${EXAMPLES_MANIFEST} lists no example`);
  const ref = readJson(path.join(EXAMPLES_REFS, `${first.id}.json`));
  return { id: first.id, input: path.join(ROOT, EXAMPLES_INPUTS, first.path), ref };
}

/** Lays out the first example's input with the installed package in a fresh process and compares with the ref. */
function layoutInCleanProcess(consumerDir: string): void {
  const example = firstExample();
  copyFileSync(path.join(import.meta.dirname, CONSUMER_SCRIPT), path.join(consumerDir, CONSUMER_SCRIPT));
  const stdout = run('node', [CONSUMER_SCRIPT, example.input], consumerDir, NODE_TIMEOUT_MS);
  const result = compareLayout(example.ref, JSON.parse(stdout));
  if (!result.ok) {
    throw new SmokeFailure(`layout of ${example.id} differs from its oracle ref:\n${formatDiffs(result.diffs)}`);
  }
  step(`laid out ${example.id} in a clean process: equals the oracle ref at 1e-6`);
}

/** The recorded row that the Graphviz consumer replays, with the file of Graphviz's answer. */
function recordedRow(): { row: RecordedRow; answer: string } {
  const row = smokeRow(readText(GRAPHVIZ_REF));
  const file = row.calls[0]?.fixture?.file;
  if (typeof file !== 'string') throw new SmokeFailure(`${GRAPHVIZ_REF} has no replay ${SMOKE_ROW_ID}`);
  return { row, answer: path.join(ROOT, VECTORS_DIR, file) };
}

/** Registers a runner through `/graphviz` and lays out through the root, in a fresh process per import order. */
function graphvizInCleanProcess(consumerDir: string): void {
  const { row, answer } = recordedRow();
  copyFileSync(
    path.join(import.meta.dirname, GRAPHVIZ_CONSUMER_SCRIPT),
    path.join(consumerDir, GRAPHVIZ_CONSUMER_SCRIPT),
  );
  writeFileSync(path.join(consumerDir, GRAPHVIZ_INPUT), JSON.stringify(FLAT_BASIC));
  for (const order of IMPORT_ORDERS) {
    step(`checking ${PACKAGE_NAME}/graphviz against ${PACKAGE_NAME} (${order})`);
    const args = [GRAPHVIZ_CONSUMER_SCRIPT, GRAPHVIZ_INPUT, answer, order, RUNNER_FAILURE];
    const stdout = run('node', args, consumerDir, NODE_TIMEOUT_MS);
    const reportFile = path.join(consumerDir, `graphviz-report-${order}.json`);
    writeFileSync(reportFile, stdout);
    const report: unknown = JSON.parse(stdout);
    const graph = isRecord(report) ? report['graph'] : undefined;
    const problems = [...graphvizProblems(row, report), ...graphvizEdgeProblems(row, graph)];
    if (problems.length > 0) {
      const lines = [...problems, `the whole report: ${reportFile}`];
      throw new SmokeFailure(`${PACKAGE_NAME}/graphviz (${order}):\n  ${lines.join('\n  ')}`);
    }
    step(`one registry, one GraphvizException; the layout equals ${SMOKE_ROW_ID} at 1e-6`);
  }
}

/** Type-checks the published example of the Graphviz entry against the installed declarations, those included. */
function typeCheckInCleanProject(consumerDir: string): void {
  writeFileSync(path.join(consumerDir, EXAMPLE_FILE), moduleExample(readText(GRAPHVIZ_ENTRY)));
  const modules = path.join(REPO_ROOT, 'node_modules');
  const common = ['--noEmit', '--strict', '--target', 'es2023', '--typeRoots', path.join(modules, '@types')];
  for (const { module, moduleResolution } of RESOLUTIONS) {
    const args = [...common, '--types', 'node', '--module', module, '--moduleResolution', moduleResolution];
    try {
      run(path.join(modules, '.bin', 'tsc'), [...args, EXAMPLE_FILE], consumerDir, BUILD_TIMEOUT_MS);
    } catch (error) {
      const output = isRecord(error) ? String(error['stdout'] ?? '') : '';
      throw new SmokeFailure(`the example of ${GRAPHVIZ_ENTRY} (${moduleResolution}):\n${output}`, { cause: error });
    }
    step(`type-checked the example of ${GRAPHVIZ_ENTRY} against the tarball (${moduleResolution})`);
  }
}

function rehearse(scratch: string): void {
  step('npm run build');
  run('npm', ['run', 'build'], ROOT, BUILD_TIMEOUT_MS);
  const tarball = packAndCheck(path.join(scratch, 'packed'));
  const consumerDir = path.join(scratch, 'consumer');
  installInCleanProject(tarball, consumerDir);
  importInCleanProcess(consumerDir);
  layoutInCleanProcess(consumerDir);
  graphvizInCleanProcess(consumerDir);
  typeCheckInCleanProject(consumerDir);
}

function main(): void {
  const [unknownArgument] = process.argv.slice(2);
  if (unknownArgument !== undefined) {
    console.error(`pack-smoke: unknown argument '${unknownArgument}' (it takes none)`);
    process.exitCode = 2;
    return;
  }
  const scratch = mkdtempSync(path.join(os.tmpdir(), 'elk-engine-pack-smoke-'));
  try {
    rehearse(scratch);
  } catch (error) {
    console.error(`pack-smoke: FAILED; files kept in ${scratch}`);
    // A failed check says what is wrong; anything else is unexpected, so its stack and cause are printed too.
    console.error(error instanceof SmokeFailure ? error.message : error);
    process.exitCode = 1;
    return;
  }
  rmSync(scratch, { recursive: true, force: true });
  step('ok');
}

main();
