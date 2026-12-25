// SPDX-License-Identifier: EPL-2.0
import { spawnSync } from 'node:child_process';
import { ELK_ALGORITHM_PREFIX } from './census.js';
import { isStringArray } from './sweep-oracle.js';

const MAX_BUFFER = 64 * 1024 * 1024;
const GRAPHVIZ_ALGORITHM_PREFIX = `${ELK_ALGORITHM_PREFIX}graphviz.`;

/** Covers a cold compile of the harness on a loaded machine; the listing itself takes seconds. */
const LIST_TIMEOUT_MS = 5 * 60_000;

function parseAlgorithms(stdout: string): string[] {
  let parsed: unknown;
  let cause: unknown;
  try {
    parsed = JSON.parse(stdout);
  } catch (err: unknown) {
    cause = err;
  }
  if (!isStringArray(parsed)) throw new Error(`Unexpected --list-algorithms output: ${stdout}`, { cause });
  return parsed;
}

/** The full ids that the oracle lists; `script` is the path of `tools/oracle/run.sh`. */
export function listAlgorithms(script: string, timeoutMs = LIST_TIMEOUT_MS): string[] {
  const run = spawnSync(script, ['--list-algorithms'], {
    encoding: 'utf8',
    maxBuffer: MAX_BUFFER,
    timeout: timeoutMs,
  });
  if (run.error !== undefined) {
    throw new Error(`run.sh --list-algorithms failed: ${run.error.message}`, { cause: run.error });
  }
  // Code review: the error text embeds unbounded child output. Revisit if run.sh prints large diagnostics.
  if (run.status !== 0) {
    throw new Error(`run.sh --list-algorithms failed (${run.status ?? run.signal}): ${run.stderr}`);
  }
  return parseAlgorithms(run.stdout);
}

/**
 * Whether the oracle harness can run a listed algorithm (#256). It lists ELK's Graphviz bridge but cannot run it:
 * `GraphvizLayoutProvider.layout` needs the Eclipse runtime (`Platform.isRunning()`), which the class path of `run.sh`
 * does not have, and it starts the machine's own `dot`, which the oracle does not pin. #254 (Graphviz in the oracle
 * build) removes this exception.
 *
 * Code review: `DEFAULT_ALGORITHMS` in `ts-layout-compare.ts` is a second list of the algorithms that the sweep runs.
 * Revisit if #254 lands: the TS sweep skips an algorithm that is missing there.
 */
export function runsInHarness(algorithm: string): boolean {
  return !algorithm.startsWith(GRAPHVIZ_ALGORITHM_PREFIX);
}
