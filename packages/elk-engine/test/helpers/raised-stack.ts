// SPDX-License-Identifier: EPL-2.0
// Runs an export of a test module on a raised stack (mission tree-option-recursions, code review): a worker thread with
// `resourceLimits.stackSizeMb`, so a verbatim recursive twin completes at a depth Node's default stack overflows at, and
// a deep case can compare port and twin on every run instead of only when the twin happens to fit. The worker loads the
// module through tsx (registered in the worker), with the suite's setup file, and resolves `vitest` to a stub whose
// `describe`, `it` and hooks register nothing: the module's top level runs, its tests do not, and its twin stays
// test-local (D4 of the mission).
import { createRequire } from 'node:module';
import { pathToFileURL } from 'node:url';
import { Worker } from 'node:worker_threads';

/** The worker's stack: room for a 15,000-deep recursion of a twin with large frames, many times over. */
export const RAISED_STACK_MB = 256;

/** The `vitest` stand-in inside the worker. `expect` and `vi` throw: a twin export must not call them. */
const VITEST_STUB = [
  'const none = () => {};',
  'const outside = () => { throw new Error("vitest is not available on the raised stack"); };',
  'const each = () => none;',
  'export const describe = Object.assign(none, { each, skip: none, only: none });',
  'export const it = Object.assign(none, { each, skip: none, only: none });',
  'export const test = it;',
  'export const afterEach = none, beforeEach = none, afterAll = none, beforeAll = none;',
  'export const expect = outside;',
  'export const vi = new Proxy({}, { get: () => outside });',
].join('\n');

const dataUrl = (source: string): string => `data:text/javascript,${encodeURIComponent(source)}`;

/** The stub as a module URL; the worker's resolve hook (`module.registerHooks`, in-thread) maps `vitest` to it. */
const STUB = dataUrl(VITEST_STUB);

/** tsx's API: a worker's `execArgv` does not apply `--import`, so the worker registers tsx itself. */
const TSX_API = pathToFileURL(createRequire(import.meta.url).resolve('tsx/esm/api')).href;

const SETUP = new URL('../setup/dev-assertions.ts', import.meta.url).href;

/** The worker's body: the suite's setup, then the module, then the export, whose result or error goes back. */
const WORKER = `
const { parentPort, workerData } = require('node:worker_threads');
(async () => {
  (await import(workerData.tsx)).register();
  require('node:module').registerHooks({
    resolve: (specifier, context, next) =>
      specifier === 'vitest' ? { url: workerData.stub, shortCircuit: true } : next(specifier, context),
  });
  await import(workerData.setup);
  const module = await import(workerData.module);
  return module[workerData.name](...workerData.args);
})().then(
  (value) => parentPort.postMessage({ value }),
  (error) => parentPort.postMessage({ error: String((error && error.stack) || error) }),
);`;

/**
 * Calls `name` of the module at `moduleUrl` with `args` on a raised stack and resolves to its return value, which must
 * survive a structured clone; rejects with the worker's error.
 */
export async function runOnRaisedStack<T>(moduleUrl: string, name: string, args: readonly unknown[]): Promise<T> {
  const worker = new Worker(WORKER, {
    eval: true,
    resourceLimits: { stackSizeMb: RAISED_STACK_MB },
    workerData: { tsx: TSX_API, stub: STUB, setup: SETUP, module: moduleUrl, name, args },
  });
  try {
    const message = await new Promise<{ value?: T; error?: string }>((resolve, reject) => {
      worker.once('message', resolve);
      worker.once('error', reject);
    });
    if (message.error !== undefined) {
      throw new Error(`raised-stack run of ${name} failed: ${message.error}`);
    }
    return message.value as T;
  } finally {
    await worker.terminate();
  }
}
